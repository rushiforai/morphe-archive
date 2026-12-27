"""Reproduce stable v2.6.4 exclusively from the user-verified dev.21 binary."""
import importlib.util, argparse, os,sys,tempfile
from pathlib import Path
from types import SimpleNamespace
HERE=Path(__file__).resolve().parent
VERSION="2.6.4"
OLD="2.6.4-dev.21"
PARENT="b7c7514c408e79ccd9916838dcf347ec03eb3afc76dc08930e0bbbafd8e3f461"
def load(folder):
    spec=importlib.util.spec_from_file_location("release_repro_"+folder.name.replace(".","_"),folder/"reproduce.py")
    module=importlib.util.module_from_spec(spec);sys.path.insert(0,str(folder))
    try:spec.loader.exec_module(module)
    finally:sys.path.pop(0)
    return module
def engine(repo):
    rev=repo/"porting/revisions"
    b=load(rev/"v2.6.4-dev.10")
    b.need(b.VERSION=="2.6.4-dev.10","wrong shared assembler")
    b.prev=SimpleNamespace(VERSION=OLD,prev=b.prev.prev)
    b.HERE,b.VERSION,b.PARENT=rev/HERE.name,VERSION,PARENT
    b.overlay_plan=lambda:[]
    def registry(src,material,additions,*unused):
        b.need(not additions and material==src.read(b.M),"unexpected registry/material mutation")
        return {}
    b.build_registry=registry
    return b
def raw(repo,cache,base,out):
    b=engine(repo)
    with tempfile.TemporaryDirectory(dir=out.parent) as t:
        b.assemble(base,cache,Path(t),out)
    return b.sha(out)
def compress(repo,cache,base,source,out,*,reference=False):
    pin=(HERE/"raw.sha256").read_text().split()[0]
    q=repo/"porting/revisions/v2.6.4-dev.19"
    kwargs={} if reference else {"parent":base,"parent_sha":PARENT,"output_sha":(HERE/"stable.sha256").read_text().split()[0]}
    load(q).pack(q,cache,source,pin,out,**kwargs)
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--repo",type=Path,default=HERE.parents[2]);p.add_argument("--cache",required=True,type=Path)
    p.add_argument("--output",required=True,type=Path);p.add_argument("--base-dev21",type=Path)
    a=p.parse_args();repo=a.repo.resolve();cache=a.cache.resolve();out=a.output.resolve()
    out.parent.mkdir(parents=True,exist_ok=True);cache.mkdir(parents=True,exist_ok=True)
    b=engine(repo);base=a.base_dev21.resolve() if a.base_dev21 else cache/("verified-"+OLD+".mpp")
    if not base.is_file() or b.sha(base)!=PARENT:
        if a.base_dev21:raise ValueError("wrong input MPP")
        with tempfile.TemporaryDirectory(dir=cache) as t:
            staged=Path(t)/"parent.mpp"
            b.run(sys.executable,"-B",repo/"porting/revisions"/("v"+OLD)/"reproduce.py","--cache",cache,"--output",staged)
            b.need(b.sha(staged)==PARENT,"wrong parent replay");os.replace(staged,base)
    b.need(out!=base and not out.exists(),"refusing to overwrite a file")
    with tempfile.TemporaryDirectory(dir=out.parent) as t:
        source=Path(t)/"raw.mpp";target=Path(t)/"stable.mpp"
        b.need(raw(repo,cache,base,source)==(HERE/"raw.sha256").read_text().split()[0],"unreviewed raw output")
        compress(repo,cache,base,source,target)
        b.need(b.sha(target)==(HERE/"stable.sha256").read_text().split()[0],"unreviewed stable output")
        os.replace(target,out)
    print("Verified stable",VERSION,b.sha(out),out.stat().st_size)
if __name__=="__main__":main()
