"""Markdown rows (profile | games | win % ±95% | ms/decision) for result CSVs.
Usage: python3 ai-lab/table.py ai-lab/result_cloud_*.csv"""
import csv, math, re, sys
for fn in sys.argv[1:]:
    rows = list(csv.DictReader(open(fn)))
    w = sum(int(r['test_wins']) for r in rows); l = sum(int(r['ref_wins']) for r in rows)
    n = w + l; p = w / n if n else 0
    st = {}
    for r in rows:
        for k, v in re.findall(r"(\w+)=(\d+)", r['info']):
            st[k] = st.get(k, 0) + int(v)
    d = st.get('decisions', 0) + st.get('blockDecisions', 0) + st.get('spellDecisions', 0)
    ms = f"{st['ms'] / d:.0f}" if d else "-"
    name = re.sub(r".*result_cloud_|\.csv", "", fn)
    print(f"| {name} | {n} | {p:.0%} ±{1.96 * math.sqrt(p * (1 - p) / max(n, 1)):.0%} | {ms} |")
