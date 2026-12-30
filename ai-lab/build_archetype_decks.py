"""Build Forge decks from archetype templates (ai-lab/archetypes/<SET>/*.txt) and check the rules.

Template: header lines (Name, Plan, Signature, Colors: Beginner | Amateur | Intermediate, Lands: ...),
then one [Level] section per level with "N Card Name" lines; "*" marks the signature card.
Rules checked per level: only cards of the set, at most 4 copies, the level's colors (Beginner mono),
no card that Forge marks AI:RemoveDeck:All (its AI never casts them) unless the ladder profiles list it in
EXP_PLAY_FLAGGED_CARDS,
60 cards, rarity budget for non-land cards (Beginner: <=4 uncommon copies, exactly 1 rare, no mythic;
Amateur: <=2 rare copies, no mythic; Intermediate: <=4 rare, <=1 mythic; Advanced: <=6 rare, <=1 mythic;
Expert: <=9 rare, <=2 mythic; Champion: no limit). Non-basic lands may be listed with the spells;
"Lands:" is the number of basic lands, split by the colored mana symbols of the spells (MIN_SOURCES can
guarantee the second color a minimum number of lands).

Usage: python3 ai-lab/build_archetype_decks.py [STAGE]   (STAGE = M11, ZEN-M11, WWK, ROE or SOM, see STAGES)
A stage reads ai-lab/archetypes/<STAGE>/*.txt and writes ai-lab/npc-decks/<STAGE>-archetypes/.
Multi-set stages print each card from the first set that has it and require a minimum share of
non-land card copies from the stage's new set.
"""
import collections, glob, os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
STAGES = {  # stage: ([(set code, edition file), ...] in printing priority, (new set, minimum share))
    "M11": ([("M11", "Magic 2011")], None),
    "ZEN-M11": ([("ZEN", "Zendikar"), ("M11", "Magic 2011")], ("ZEN", 0.5)),
    "WWK": ([("WWK", "Worldwake"), ("ZEN", "Zendikar"), ("M11", "Magic 2011")], ("WWK", 1 / 3)),
    "ROE": ([("ROE", "Rise of the Eldrazi"), ("WWK", "Worldwake"), ("ZEN", "Zendikar"), ("M11", "Magic 2011")], ("ROE", 0.5)),
    "SOM": ([("SOM", "Scars of Mirrodin"), ("ROE", "Rise of the Eldrazi"), ("WWK", "Worldwake"), ("ZEN", "Zendikar"),
             ("M11", "Magic 2011")], ("SOM", 0.5)),
}
STAGE = sys.argv[1] if len(sys.argv) > 1 else "M11"
SETS, SHARE = STAGES[STAGE]
AI_PLAYABLE = set(re.search(r"^EXP_PLAY_FLAGGED_CARDS=(.*)$", open(os.path.join(  # flagged cards the ladder AIs do play
    ROOT, "forge-gui/res/ai/LadderAmateur.ai"), encoding="utf-8").read(), re.M).group(1).strip().split(";"))
LEVELS = ["Beginner", "Amateur", "Intermediate", "Advanced", "Expert", "Champion"]
BASIC_SET = {"WWK": "ZEN"}  # Worldwake has no basic lands
BASIC = {"W": "Plains", "U": "Island", "B": "Swamp", "R": "Mountain", "G": "Forest"}
MIN_SOURCES = {"ROE": 7, "SOM": 7}  # stage: lands (basic or not) that must make each color of a two-color deck
BUDGET = {  # level: (max uncommon copies, (min rare, max rare), max mythic)
    "Beginner": (4, (1, 1), 0),
    "Amateur": (None, (0, 2), 0),
    "Intermediate": (None, (0, 4), 1),
    "Advanced": (None, (0, 6), 1),
    "Expert": (None, (0, 9), 2),
    "Champion": (None, (0, 99), 99),
}


def norm(n):
    return n.replace("Æ", "Ae").replace("æ", "ae").lower()


def load_set():
    """All cards of the stage's sets; each card keeps the first set (and that printing's rarity) that has it."""
    cards = {}
    for code, edition in SETS:
        sec = None
        for line in open(os.path.join(ROOT, "forge-gui/res/editions", edition + ".txt"), encoding="utf-8"):
            line = line.strip()
            if line.startswith("["):
                sec = line
                continue
            m = re.match(r"\S+\s+(\S)\s+(.+?)(\s+@.*)?$", line) if sec == "[cards]" and line else None
            if not m:
                continue
            name = m.group(2).strip()
            if norm(name) in cards:
                cards[norm(name)]["sets"].add(code)
                continue
            fn = re.sub(r"[^a-z0-9 _]", "", norm(name).replace("-", " ")).replace(" ", "_")
            s = open(os.path.join(ROOT, "forge-gui/res/cardsfolder", fn[0], fn + ".txt"), encoding="utf-8").read()
            cost = (re.search(r"^ManaCost:(.*)$", s, re.M) or [None, ""])[1].strip()
            types = re.search(r"^Types:(.*)$", s, re.M).group(1)
            cmc = sum(int(t) for t in cost.split() if t.isdigit()) + sum(1 for t in cost.split() if t in BASIC)
            pips = collections.Counter(t for t in cost.split() if t in BASIC)
            makes = set()  # colors a land makes or fetches
            if "Land" in types:
                for p in re.findall(r"Produced\$ (?:Combo )?([WUBRG ]+)", s):
                    makes |= set(p) & set(BASIC)
                for t in re.findall(r"ChangeType\$ ([A-Za-z,]+)", s):
                    makes |= {k for k, v in BASIC.items() if v in t.split(",")}
            # Forge's AI never casts cards marked AI:RemoveDeck:All, except those a profile lists
            ai_bad = ("AI:RemoveDeck:All" in s or "RemAIDeck" in s) and name not in AI_PLAYABLE
            cards[norm(name)] = dict(name=name, rarity=m.group(1), types=types, cmc=cmc, pips=pips, set=code,
                                     sets={code}, ai_bad=ai_bad, makes=makes)
    return cards


def parse(path):
    head, lists, cur = {}, collections.defaultdict(list), None
    for line in open(path, encoding="utf-8"):
        raw = line.rstrip("\n")
        if raw.startswith("["):
            cur = raw.strip("[] ")
        elif cur and raw.strip():
            m = re.match(r"(\d+)\s+(.+?)\s*(\*)?$", raw.strip())
            lists[cur].append((int(m.group(1)), m.group(2), bool(m.group(3))))
        elif not cur and ":" in raw and not raw.startswith(" "):
            k, v = raw.split(":", 1)
            head[k.strip()] = v.strip()
        elif not cur and raw.startswith(" ") and head:
            last = list(head)[-1]
            head[last] += " " + raw.strip()
    return head, lists


def main():
    db = load_set()
    out_root = os.path.join(ROOT, "ai-lab/npc-decks", STAGE + "-archetypes")
    problems, rows = [], []
    for path in sorted(glob.glob(os.path.join(ROOT, "ai-lab/archetypes", STAGE, "*.txt"))):
        head, lists = parse(path)
        colors = [c.strip() for c in head["Colors"].split("|")]
        lands = [int(x) for x in head["Lands"].split("|")]
        for li, level in enumerate(LEVELS):
            if level not in lists:
                continue
            tag = f"{head['Name']} / {level}"
            deck, pips, rar = [], collections.Counter(), collections.Counter()
            creatures = spells = cmc_sum = sig = nonbasic = newset = 0
            curve, sources = collections.Counter(), collections.Counter()
            for n, name, star in lists[level]:
                c = db.get(norm(name))
                if not c:
                    problems.append(f"{tag}: {name} is not in {STAGE}")
                    continue
                if n > 4:
                    problems.append(f"{tag}: {n} copies of {name}")
                if c["ai_bad"]:
                    problems.append(f"{tag}: {name} is marked AI:RemoveDeck:All (Forge's AI never casts it)")
                off = set(c["pips"]) - set(colors[li])
                if off:
                    problems.append(f"{tag}: {name} is off-color ({''.join(off)})")
                if "Land" not in c["types"]:
                    rar[c["rarity"]] += n
                else:
                    nonbasic += n
                    for col in c["makes"]:
                        sources[col] += n
                sig += star
                for col, k in c["pips"].items():
                    pips[col] += k * n
                if "Land" not in c["types"]:
                    spells += n
                    cmc_sum += c["cmc"] * n
                    curve[min(c["cmc"], 6)] += n
                    creatures += n if "Creature" in c["types"] else 0
                if SHARE and "Land" not in c["types"] and SHARE[0] in c["sets"]:
                    newset += n
                deck.append((n, c["name"], c["set"]))
            names = [nm for _, nm, _ in deck]
            if SHARE and spells and newset / spells < SHARE[1]:
                problems.append(f"{tag}: only {newset}/{spells} non-land cards from {SHARE[0]} (need {SHARE[1]:.0%})")
            if len(set(names)) != len(names):
                problems.append(f"{tag}: a card is listed twice")
            if level == "Beginner" and len(colors[li]) != 1:
                problems.append(f"{tag}: Beginner must be mono-color")
            if spells + nonbasic + lands[li] != 60:
                problems.append(f"{tag}: {spells} spells + {nonbasic} non-basic + {lands[li]} basic lands = {spells + nonbasic + lands[li]}")
            maxu, (minr, maxr), maxm = BUDGET[level]
            if maxu is not None and rar["U"] > maxu:
                problems.append(f"{tag}: {rar['U']} uncommon copies (max {maxu})")
            if not minr <= rar["R"] <= maxr:
                problems.append(f"{tag}: {rar['R']} rare copies (allowed {minr}-{maxr})")
            if rar["M"] > maxm:
                problems.append(f"{tag}: {rar['M']} mythic copies (max {maxm})")
            if sig != 1:
                problems.append(f"{tag}: {sig} signature cards marked (want 1)")
            # basic lands by colored mana symbols
            total = sum(pips[c] for c in colors[li]) or 1
            split = {c: round(lands[li] * pips[c] / total) for c in colors[li]}
            split[max(split, key=split.get)] += lands[li] - sum(split.values())
            if len(split) == 2:
                low = min(split, key=lambda c: split[c] + sources[c])
                move = max(0, MIN_SOURCES.get(STAGE, 0) - split[low] - sources[low])
                split[low] += move
                split[max(split, key=split.get)] -= move
            for c, k in split.items():
                if k:
                    deck.append((k, BASIC[c], BASIC_SET.get(STAGE, SETS[0][0])))
            d = os.path.join(out_root, f"{li + 1}-{level}")
            os.makedirs(d, exist_ok=True)
            title = f"{STAGE} {level} {head['Name']}"
            text = f"[metadata]\nName={title}\nDescription={head['Plan']}\n[Main]\n"
            text += "".join(f"{n} {nm}|{code}\n" for n, nm, code in deck)
            path_out = os.path.join(d, title + ".dck")
            # only rewrite changed decks, so rebuilding never touches files a running rating is reading
            if not os.path.exists(path_out) or open(path_out).read() != text:
                with open(path_out, "w") as f:
                    f.write(text)
            rows.append((level, head["Name"], colors[li], creatures, spells - creatures, lands[li] + nonbasic,
                         cmc_sum / max(spells, 1), [curve[i] for i in range(1, 7)], rar["U"], rar["R"], rar["M"],
                         next(nm for n, nm, s in lists[level] if s) if sig else "-"))
    print(f"{'level':12} {'archetype':18} col  cre spl lnd avgCMC curve(1..6+)        U  R M  signature")
    for r in sorted(rows, key=lambda r: (LEVELS.index(r[0]), r[1])):
        print(f"{r[0]:12} {r[1]:18} {r[2]:4} {r[3]:3} {r[4]:3} {r[5]:3} {r[6]:5.2f}  {str(r[7]):20} {r[8]:2} {r[9]:2} {r[10]}  {r[11]}")
    print("\nPROBLEMS:" if problems else "\nAll rules OK.")
    for p in problems:
        print("  " + p)


main()
