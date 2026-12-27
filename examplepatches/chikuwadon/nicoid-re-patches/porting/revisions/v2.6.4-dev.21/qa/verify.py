"""Gate the precise runtime scope, canonical DEX and stock-applied APK."""
import argparse
import copy
import hashlib
import io
import tempfile
import zipfile
import importlib.util
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[3]

def load(name, path):
    spec = importlib.util.spec_from_file_location(name,path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod

r = load("runtime321_recipe", HERE.parent/"reproduce.py")
v = load("q316", HERE.parents[1]/"v2.6.4-dev.16/qa/verify.py")
q, v14, need = v.q, v.v14, v.need
v14.BASE_MPP = r.PARENT
v14.BASE_APK = "410981441af98874e3c22df181b10c57bbc96d7afa81d9520f030208c5667fe2"
v17=load("qa17_nested",HERE.parents[1]/"v2.6.4-dev.17/qa/verify.py")
resources=load("resources321_gate",HERE.parent/"resource_order.py")
old, new = [b"\r\nVersion: " + x.encode() + b"\r\n" for x in (r.OLD,r.VERSION)]
v14.manifest = lambda a,b,n: n(a.count(old) == 1 and a.replace(old,new) == b, "manifest changed outside version")
scope = {p: set(ts) for p, ts in r.SCOPE.items()}
scope[r.H].add("Le/e/a/PatchVersion237;")
def lock_checks(d):
    need(set(d)=={"mpp","apk","encoding","changed_entries","payloads","apk_scope"} and not d["encoding"],"result pin schema")
    need(d["mpp"]==(HERE.parent/"candidate.sha256").read_text().split()[0],"candidate pin")
    need(set(d["changed_entries"]) == set(scope)|{r.C,r.Z} and set(d["payloads"]) == set(scope), "payload scope")
    for p, expected in list(scope.items()) + [("apk",set.union(*scope.values()))]:
        row = d["apk_scope"] if p=="apk" else d["payloads"][p]
        v.v9.scope(row)
        need(not row["added"] and set(row["changed"]) == expected, "wrong canonical classes in "+p)

def canonical(file, key, cache):
    if key == r.K: return v17.descriptors(file,key,cache)
    return v14.canonical(file,v14.PAYLOADS[key] if key in v14.PAYLOADS else key,REPO,cache)

def archive(a, d):
    # Validate the actual candidate against its fixed digest and validate the
    # full resource reordering before projecting that single member back onto
    # the historical validator (which requires identical nested ZIP order).
    need(q.file_sha(a.candidate)==d["mpp"] and q.file_sha(a.baseline)==r.PARENT,"unreviewed input")
    from types import SimpleNamespace
    with tempfile.TemporaryDirectory() as t,zipfile.ZipFile(a.baseline) as old,zipfile.ZipFile(a.candidate) as new:
        q.same_layout(old.namelist(),new.namelist())
        need(new.testzip() is None and old.comment==new.comment,"candidate CRC or comment")
        raw=old.read(r.Z); reordered=new.read(r.Z)
        need(resources.reorder(raw)==reordered and q.sha(reordered)==d["changed_entries"][r.Z],"unexpected compiled resource bytes/order")
        fields=("filename","date_time","compress_type","extra","comment","create_system","create_version","extract_version","reserved","flag_bits","volume","internal_attr","external_attr")
        need(all(all(getattr(i,k)==getattr(j,k) for k in fields) for i,j in zip(old.infolist(),new.infolist())),"outer member metadata")
        candidate=Path(t)/"projected.mpp"
        with zipfile.ZipFile(candidate,"w") as dest:
            dest.comment=new.comment
            for i in new.infolist():
                dest.writestr(copy.copy(i),raw if i.filename==r.Z else new.read(i),compresslevel=1)
        lock=dict(d,mpp=q.file_sha(candidate),changed_entries={k:v for k,v in d["changed_entries"].items() if k!=r.Z})
        v14.verify_archive(SimpleNamespace(baseline=a.baseline,candidate=candidate),lock,q)
    print("PASS all 1773 retained resources; per-record bytes, CRC, metadata and inverse verified")

def main():
    arg = argparse.ArgumentParser(description=__doc__)
    arg.add_argument("baseline",type=Path);arg.add_argument("candidate",type=Path)
    arg.add_argument("--cache",type=Path);arg.add_argument("--applied",nargs=2,type=Path)
    a=arg.parse_args(); a.cache=(a.cache or a.baseline.parent).resolve(); a.repo=REPO
    d=json.loads((HERE/"reviewed.json").read_text());lock_checks(d)
    archive(a,d);cp=v.v15.pin_tools(a.cache);v.gates(a,cp)
    for p,row in d["payloads"].items():
        x,y=[canonical(f,p,a.cache) for f in (a.baseline,a.candidate)]
        v14.same_scope(x,y,row,need)
    if a.applied: v14.verify_apk(a,d,q)
    v.v9.negatives()
    print("PASS exact runtime scope, stock Watch and common loading invariants")
if __name__=="__main__":
    main()
