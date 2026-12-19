"""A/B test an AI profile against a reference profile in mirror matches (same deck in both seats),
with the profile under test in seat 1 for half the games and seat 2 for the other half.

Usage (from the repository root, after building):
    python3 ai-lab/ab_test.py <test_profile> <ref_profile> <games_per_deck> <workers> <out.csv> [--decks a,b,c]
        [--boss-life N] [--boss-hand N] [-- java flags]
--boss-life / --boss-hand give the profile under test that starting life / opening hand size (sim -life / -hand).

Decks come from ai-lab/decks and are copied into Forge's constructed-deck folder
(FORGE_DECK_DIR, default ~/.forge/decks/constructed, which is where Forge looks on Linux).
FORGE_JAR / FORGE_CWD point at a frozen snapshot (see ai-lab/snapshot.sh) so the tree can be rebuilt mid-run.
Each worker is one JVM playing CHUNK games; the last "Match Result" line of its output is the tally.
Lookahead profiles print a ROLLOUT-STATS line at exit, recorded in the info column.
"""
import csv, glob, os, re, shutil, subprocess, sys, time
from concurrent.futures import ThreadPoolExecutor

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAR = os.environ.get("FORGE_JAR", os.path.join(ROOT, "forge-gui-desktop", "target", "forge.jar"))
CWD = os.environ.get("FORGE_CWD", os.path.join(ROOT, "forge-gui"))
DECK_DIR = os.environ.get("FORGE_DECK_DIR", os.path.expanduser("~/.forge/decks/constructed"))
DEFAULT_DECKS = ["WAR 12 Samut Tyrant Smasher", "WAR 31 Sorin Vengeful", "WAR 24 Gideon Blackblade"]
CHUNK = 5

args = sys.argv[1:]
jflags = []
if "--" in args:
    jflags = args[args.index("--") + 1:]
    args = args[:args.index("--")]
decks = DEFAULT_DECKS
# boss handicaps for the profile under test (the reference always gets 20 life / 7 cards)
boss = {}
for flag, key, normal in (("--boss-life", "life", "20"), ("--boss-hand", "hand", "7")):
    if flag in args:
        i = args.index(flag)
        boss[key] = (args[i + 1], normal)
        del args[i:i + 2]
if "--decks" in args:
    i = args.index("--decks")
    decks = args[i + 1].split(",")
    del args[i:i + 2]
TEST, REF, N, WORKERS, OUT = args[0], args[1], int(args[2]), int(args[3]), args[4]

os.makedirs(DECK_DIR, exist_ok=True)
for f in glob.glob(os.path.join(ROOT, "ai-lab", "decks", "*.dck")):
    shutil.copy(f, DECK_DIR)


def run(job):
    deck, test_seat, n = job
    profs = [TEST, REF] if test_seat == 1 else [REF, TEST]
    extra = []
    for key, (val, normal) in boss.items():
        extra += ["-" + key, *((val, normal) if test_seat == 1 else (normal, val))]
    cmd = ["java", "-Djava.awt.headless=true", *jflags, "-Xmx3g", "-jar", JAR, "sim",
           "-d", deck + ".dck", deck + ".dck", *extra, "-a", *profs, "-n", str(n), "-c", "1800", "-q"]  # -c: sim stops a game after 120 s by default and scores it a draw
    t = time.time()
    try:
        p = subprocess.run(cmd, cwd=CWD, capture_output=True, text=True, timeout=3600)
        out = p.stdout + "\nSTDERR:" + p.stderr[-400:]
    except subprocess.TimeoutExpired:
        return (deck, test_seat, 0, 0, 0, time.time() - t, "timeout")
    m = re.findall(r"Match Result: Ai\(1\)-.*?: (\d+) Ai\(2\)-.*?: (\d+)", out)
    stats = re.findall(r"ROLLOUT-STATS (.*)", out)
    if not m:
        return (deck, test_seat, 0, 0, 0, time.time() - t, "noresult:" + out[-400:].replace("\n", " "))
    a, b = map(int, m[-1])
    tw, rw = (a, b) if test_seat == 1 else (b, a)
    turns = [int(x) for x in re.findall(r"Game Outcome: Turn (\d+)", out)]
    return (deck, test_seat, tw, rw, sum(turns) / max(len(turns), 1), time.time() - t, stats[-1] if stats else "")


jobs = []
for deck in decks:
    for k in range(max(1, N // CHUNK)):
        jobs.append((deck, 1 + k % 2, CHUNK))

with open(OUT, "w", newline="") as f:
    w = csv.writer(f)
    w.writerow(["deck", "test_seat", "test_wins", "ref_wins", "avg_turn", "secs", "info"])
    with ThreadPoolExecutor(WORKERS) as ex:
        for r in ex.map(run, jobs):
            w.writerow(r)
            f.flush()
            print(r, flush=True)
