import csv,collections,math,re,sys
for fn in sys.argv[1:]:
    rows=list(csv.DictReader(open(fn)))
    agg=collections.defaultdict(lambda:[0,0]); st=collections.Counter(); errs=0; secs=0
    for r in rows:
        if r['info'].startswith(('noresult','timeout')): errs+=1
        for k in [r['deck'][:12], 'seat'+r['test_seat'], 'ALL']:
            agg[k][0]+=int(r['test_wins']); agg[k][1]+=int(r['ref_wins'])
        for kv in re.findall(r"(\w+)=(\d+)", r['info']): st[kv[0]]+=int(kv[1])
        secs+=float(r['secs'])
    decided=sum(int(r['test_wins'])+int(r['ref_wins']) for r in rows)
    print("==",fn, "errors",errs, "undecided games",5*len(rows)-decided)
    for k,(w,l) in agg.items():
        n=w+l; p=w/n if n else 0; print(f"  {k:14} {w}-{l} {p:.0%} ±{1.96*math.sqrt(p*(1-p)/max(n,1)):.0%}")
    d=st['decisions']+st['blockDecisions']+st['spellDecisions']
    print("  ",dict(st)); print(f"   ms/decision {st['ms']/max(d,1):.0f}")
