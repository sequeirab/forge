"""Summarize rate_decks.py output: win % per deck and per group (folder or name prefix).
Usage: python3 ai-lab/deck_report.py RATINGS.csv"""
import collections, csv, math, re, sys
rows = list(csv.DictReader(open(sys.argv[1])))
deck = collections.defaultdict(lambda: [0, 0])
for r in rows:
    deck[r["deck"]][0] += int(r["wins"]); deck[r["deck"]][1] += int(r["losses"])
def group(name):
    m = re.search(r"\b(Beginner|Amateur|Intermediate|Advanced|Expert|Champion)\b", name)
    return m.group(1) if m else "Intro packs"
grp = collections.defaultdict(lambda: [0, 0])
for d, (w, l) in deck.items():
    grp[group(d)][0] += w; grp[group(d)][1] += l
def pct(w, l):
    n = w + l; p = w / n if n else 0
    return f"{p:.0%} ±{1.96 * math.sqrt(p * (1 - p) / max(n, 1)):.0%} ({w}-{l})"
print("By level (win % vs the gauntlet decks):")
for g in ["Beginner", "Amateur", "Intermediate", "Advanced", "Expert", "Champion", "Intro packs"]:
    if g in grp:
        print(f"  {g:13} {pct(*grp[g])}")
print("By deck:")
for d, (w, l) in sorted(deck.items(), key=lambda kv: (group(kv[0]), -kv[1][0] / max(1, sum(kv[1])))):
    print(f"  {d[:-4]:36} {pct(w, l)}")
