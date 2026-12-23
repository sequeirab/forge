"""Which cards carry a deck and which drag it down, from the .cards.tsv files of rate_decks.py.

Usage: python3 ai-lab/card_report.py FILE.cards.tsv... [--deck TEXT]
Files are pooled. For each card: how often it was drawn, the deck's win % in those games compared with the deck's average
(over games, cards drawn), and how often a drawn card was played. With 80 games a card needs roughly 10 points
to stand out; expensive cards look worse than they are when a deck loses early.
"""
import collections, csv, sys

args, want = sys.argv[1:], ""
if "--deck" in args:
    i = args.index("--deck"); want = args[i + 1]; del args[i:i + 2]
decks = collections.defaultdict(lambda: collections.defaultdict(lambda: [0, 0, 0, 0]))
for path in args:
    for r in csv.DictReader(open(path), delimiter="\t"):
        if want in r["deck"]:
            for k, f in enumerate(("drawn", "drawn_wins", "played", "played_wins")):
                decks[r["deck"]][r["card"]][k] += int(r[f])
for d, cards in sorted(decks.items()):
    n = sum(c[0] for c in cards.values()); avg = sum(c[1] for c in cards.values()) / max(n, 1)
    print(f"\n{d[:-4]} (average with a card drawn: {avg:.0%})")
    for name, c in sorted(cards.items(), key=lambda x: -(x[1][1] / x[1][0] if x[1][0] else 0)):
        if c[0]:
            print(f"  {name:30} drawn {c[0]:3}  win {c[1] / c[0]:4.0%} ({c[1] / c[0] - avg:+4.0%})  played in {c[2] / c[0]:4.0%}")
