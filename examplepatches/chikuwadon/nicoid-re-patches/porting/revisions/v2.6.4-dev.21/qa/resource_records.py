"""Check all resource bytes, metadata, reversal, and representative invalid inputs."""
import io, importlib.util, random, sys, warnings, zipfile
from pathlib import Path
root=Path(__file__).resolve().parents[1]
spec=importlib.util.spec_from_file_location("resource_order",root/"resource_order.py")
g=importlib.util.module_from_spec(spec);spec.loader.exec_module(g)
member="nicoid/resources.zip"
with zipfile.ZipFile(sys.argv[1]) as old,zipfile.ZipFile(sys.argv[2]) as new:
    a,b=old.read(member),new.read(member)
assert g.reorder(a)==b and len(a)==len(b)==1960537
before,end=g.records(a); after,tail=g.records(b)
assert len(before)==len(after)==1773 and len({val[2] for val in before.values()})==1608
assert all(before[k][0]==after[k][0] for k in before) and g.serialize(after,tail,list(before))==a
other=list(before);random.Random(264).shuffle(other);third,footer=g.records(g.serialize(after,tail,other))
assert g.serialize(third,footer,list(before))==a
def reject(fn):
    try:fn()
    except (ValueError,zipfile.BadZipFile):pass
    else:raise AssertionError("accepted malformed or out-of-scope input")
reject(lambda:g.reorder(a[:-1]));reject(lambda:g.reorder(b))
bad=io.BytesIO()
with warnings.catch_warnings():
    warnings.simplefilter("ignore",UserWarning)
    with zipfile.ZipFile(bad,"w") as z:z.writestr("same","a");z.writestr("same","b")
reject(lambda:g.records(bad.getvalue()))
print("PASS all 1773 complete local records, forward/reverse order, randomized roundtrip, 3 rejection modes")
