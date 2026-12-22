"""Rate decks against a gauntlet: every deck plays every gauntlet deck, G games in each seat, with the
same AI profile on both sides. Uses `forge.jar decklab rate`, split over W JVMs.

Usage: python3 ai-lab/rate_decks.py GAMES_PER_SEAT WORKERS GAUNTLET_DIR OUT.csv DECK_DIR_OR_FILE... [--ai Default]
--ai CANDIDATE_AI:GAUNTLET_AI gives the two sides different AI profiles (e.g. --ai RolloutBoth:Default).
Prints and writes one row per (deck, opponent); summarize with ai-lab/deck_report.py.
"""
import csv, glob, os, subprocess, sys
from concurrent.futures import ThreadPoolExecutor

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAR = os.environ.get("FORGE_JAR", os.path.join(ROOT, "forge-gui-desktop", "target", "forge.jar"))
CWD = os.environ.get("FORGE_CWD", os.path.join(ROOT, "forge-gui"))
args = sys.argv[1:]
ai = "Default"
if "--ai" in args:
    i = args.index("--ai"); ai = args[i + 1]; del args[i:i + 2]
games, workers, gauntlet, out = args[0], int(args[1]), os.path.abspath(args[2]), args[3]
decks = []
for p in args[4:]:
    decks += sorted(glob.glob(os.path.join(p, "*.dck"))) if os.path.isdir(p) else [p]
decks = [os.path.abspath(d) for d in decks]


def run(chunk):
    cmd = ["java", "-Djava.awt.headless=true", "-Xmx3g", "-jar", JAR, "decklab", "rate", games, gauntlet, ai, *chunk]
    p = subprocess.run(cmd, cwd=CWD, capture_output=True, text=True)
    return [l.split("\t")[1:] for l in p.stdout.splitlines() if l.startswith("RATE\t")]


chunks = [decks[i::workers] for i in range(workers)]
part = out + ".part"  # results go here while the run lasts; the real file is replaced only at the end
with open(part, "w", newline="") as f:
    w = csv.writer(f)
    w.writerow(["deck", "opponent", "wins", "losses"])
    with ThreadPoolExecutor(workers) as ex:
        for rows in ex.map(run, chunks):
            for r in rows:
                w.writerow(r)
            f.flush()
os.replace(part, out)
print("wrote", out, len(decks), "decks")
