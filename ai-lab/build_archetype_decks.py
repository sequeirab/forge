"""Build Forge decks from archetype templates (ai-lab/archetypes/<SET>/*.txt) and check the rules.

Template: header lines (Name, Plan, Signature, Colors: Beginner | Amateur | Intermediate, Lands: ...),
then one [Level] section per level with "N Card Name" lines; "*" marks the signature card.
Rules checked per level: only cards of the set, at most 4 copies, the level's colors (Beginner mono),
60 cards, rarity budget for non-land cards (Beginner: <=4 uncommon copies, exactly 1 rare, no mythic;
Amateur: <=2 rare copies, no mythic; Intermediate: <=4 rare, <=1 mythic; Advanced: <=8 rare, <=2 mythic;
Expert: <=12 rare, <=3 mythic; Champion: no limit). Non-basic lands may be listed with the spells;
"Lands:" is the number of basic lands, split by the colored mana symbols of the spells.

Usage: python3 ai-lab/build_archetype_decks.py [SET=M11] [EDITION_FILE="Magic 2011"]
"""
import collections, glob, os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SET = sys.argv[1] if len(sys.argv) > 1 else "M11"
EDITION = sys.argv[2] if len(sys.argv) > 2 else "Magic 2011"
LEVELS = ["Beginner", "Amateur", "Intermediate", "Advanced", "Expert", "Champion"]
BASIC = {"W": "Plains", "U": "Island", "B": "Swamp", "R": "Mountain", "G": "Forest"}
BUDGET = {  # level: (max uncommon copies, (min rare, max rare), max mythic)
    "Beginner": (4, (1, 1), 0),
    "Amateur": (None, (0, 2), 0),
    "Intermediate": (None, (0, 4), 1),
    "Advanced": (None, (0, 8), 2),
    "Expert": (None, (0, 12), 3),
    "Champion": (None, (0, 99), 99),
}


def norm(n):
    return n.replace("Æ", "Ae").replace("æ", "ae").lower()


def load_set():
    cards, sec = {}, None
    for line in open(os.path.join(ROOT, "forge-gui/res/editions", EDITION + ".txt"), encoding="utf-8"):
        line = line.strip()
        if line.startswith("["):
            sec = line
            continue
        m = re.match(r"\S+\s+(\S)\s+(.+?)(\s+@.*)?$", line) if sec == "[cards]" and line else None
        if not m or norm(m.group(2)) in cards:
            continue
        name = m.group(2).strip()
        fn = re.sub(r"[^a-z0-9 _]", "", norm(name)).replace(" ", "_")
        s = open(os.path.join(ROOT, "forge-gui/res/cardsfolder", fn[0], fn + ".txt"), encoding="utf-8").read()
        cost = (re.search(r"^ManaCost:(.*)$", s, re.M) or [None, ""])[1].strip()
        types = re.search(r"^Types:(.*)$", s, re.M).group(1)
        cmc = sum(int(t) for t in cost.split() if t.isdigit()) + sum(1 for t in cost.split() if t in BASIC)
        pips = collections.Counter(t for t in cost.split() if t in BASIC)
        cards[norm(name)] = dict(name=name, rarity=m.group(1), types=types, cmc=cmc, pips=pips)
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
    out_root = os.path.join(ROOT, "ai-lab/npc-decks", SET + "-archetypes")
    problems, rows = [], []
    for path in sorted(glob.glob(os.path.join(ROOT, "ai-lab/archetypes", SET, "*.txt"))):
        head, lists = parse(path)
        colors = [c.strip() for c in head["Colors"].split("|")]
        lands = [int(x) for x in head["Lands"].split("|")]
        for li, level in enumerate(LEVELS):
            if level not in lists:
                continue
            tag = f"{head['Name']} / {level}"
            deck, pips, rar = [], collections.Counter(), collections.Counter()
            creatures = spells = cmc_sum = sig = nonbasic = 0
            curve = collections.Counter()
            for n, name, star in lists[level]:
                c = db.get(norm(name))
                if not c:
                    problems.append(f"{tag}: {name} is not in {SET}")
                    continue
                if n > 4:
                    problems.append(f"{tag}: {n} copies of {name}")
                off = set(c["pips"]) - set(colors[li])
                if off:
                    problems.append(f"{tag}: {name} is off-color ({''.join(off)})")
                if "Land" not in c["types"]:
                    rar[c["rarity"]] += n
                else:
                    nonbasic += n
                sig += star
                for col, k in c["pips"].items():
                    pips[col] += k * n
                if "Land" not in c["types"]:
                    spells += n
                    cmc_sum += c["cmc"] * n
                    curve[min(c["cmc"], 6)] += n
                    creatures += n if "Creature" in c["types"] else 0
                deck.append((n, c["name"]))
            names = [nm for _, nm in deck]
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
            for c, k in split.items():
                if k:
                    deck.append((k, BASIC[c]))
            d = os.path.join(out_root, f"{li + 1}-{level}")
            os.makedirs(d, exist_ok=True)
            title = f"{SET} {level} {head['Name']}"
            with open(os.path.join(d, title + ".dck"), "w") as f:
                f.write(f"[metadata]\nName={title}\nDescription={head['Plan']}\n[Main]\n")
                for n, nm in deck:
                    f.write(f"{n} {nm}|{SET}\n")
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
