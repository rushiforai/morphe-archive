#!/usr/bin/env python3
"""Rebuild the private dev.7 from the pinned input chain without publication."""
import argparse, copy, importlib.util, json, os, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
from concurrent.futures import ThreadPoolExecutor

HERE=Path(__file__).resolve().parent
SPEC=importlib.util.spec_from_file_location("rev6",HERE.parent/"v2.6.4-dev.6/reproduce.py")
prev=importlib.util.module_from_spec(SPEC); SPEC.loader.exec_module(prev)
base_tools=prev.old.old
need, sha, run, java=prev.need,prev.sha,prev.run,prev.java
PARENT="357b93e19893b4297fed7555ef5da51c54df3fa20529d9808b597e4aaf63d9d3"
VERSION="2.6.4-dev.7"
GLASS="Le/e/a/PageGlass257;"
DISPLAY=prev.DISPLAY


def verified_parent(cache):
    p=cache/"verified-2.6.4-dev.6.mpp"
    if p.is_file() and sha(p)==PARENT: return p
    cache.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=cache) as d:
        tmp=Path(d)/"parent.mpp"; run(sys.executable,"-B",SPEC.origin,"--cache",cache,"--output",tmp)
        need(sha(tmp)==PARENT,"parent digest"); os.replace(tmp,p)
    return p


def helper(src,cache,tmp):
    pins=json.loads((HERE.parent/"v2.6.3-dev.4/inputs.json").read_text())
    pins={k:v for k,v in pins.items() if k.startswith("new/") or k=="deps/ecj.jar"}
    with ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(base_tools.previous.fetch,[(cache/k,v) for k,v in pins.items()]))
    cp=os.pathsep.join(str(cache/k) for k in pins if k.startswith("new/"))
    types={DISPLAY,GLASS}
    original,tree=tmp/"before.dex",tmp/"tree"
    original.write_bytes(src.read(prev.HELPER))
    java(260,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes",",".join(sorted(types)),original,"-o",tree)
    need(base_tools.inventory(tree)==types,"input type scope")
    run(sys.executable,"-B",HERE/"glass/edit.py",tree)
    ver=base_tools.smali_path(tree,DISPLAY); s=ver.read_text(); v='"'+prev.VERSION+'"'
    need(s.count(v)==1,"version literal"); ver.write_text(s.replace(v,'"'+VERSION+'"'))
    donor,final,classes,plan=tmp/"donor.dex",tmp/"after.dex",tmp/"classes",tmp/"types.tsv"
    java(280,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","28","-j","1",tree,"-o",donor)
    classes.mkdir()
    java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none","-cp",cp,"-d",classes,HERE.parent/"v2.6.3-dev.9/OverlayDex9.java")
    plan.write_text("".join(t+"\treplace\n" for t in sorted(types)))
    java(530,"-cp",str(classes)+os.pathsep+cp,"OverlayDex9","28",original,donor,plan,final)
    data=final.read_bytes()
    need(data[:8]==b"dex\n039\0" and int.from_bytes(data[88:92],"little")<=65536-8192,"helper DEX reserve")
    return data


def assemble(p,cache,tmp,out):
    from package_resources import repack
    need(sha(p)==PARENT,"parent digest")
    with ZipFile(p) as src:
        need(src.testzip() is None and len(src.namelist())==len(set(src.namelist()))==140,"archive")
        m=src.read(prev.MANIFEST); old=b"\r\nVersion: "+prev.VERSION.encode()+b"\r\n"
        need(m.count(old)==1,"manifest version")
        changed={prev.MANIFEST:m.replace(old,b"\r\nVersion: "+VERSION.encode()+b"\r\n"),
                 prev.HELPER:helper(src,cache,tmp),"nicoid/resources.zip":repack(src.read("nicoid/resources.zip"))}
        with ZipFile(out,"w") as dest:
            for i in src.infolist():
                dest.writestr(copy.copy(i),changed[i.filename] if i.filename in changed else src.read(i),compresslevel=9)
        with ZipFile(out) as dest:
            need(dest.namelist()==src.namelist() and dest.testzip() is None and
                 {n for n in src.namelist() if src.read(n)!=dest.read(n)}==set(changed),"unexpected archive diff")


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--cache",type=Path,required=True); p.add_argument("--output",type=Path,required=True)
    p.add_argument("--base",type=Path)
    a=p.parse_args(); cache=a.cache.resolve(); out=a.output.resolve()
    base=a.base.resolve() if a.base else verified_parent(cache)
    need(base!=out,"refusing to overwrite parent"); out.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        tmp=Path(d); candidate=tmp/"candidate.mpp"; assemble(base,cache,tmp,candidate)
        digest=sha(candidate); need(digest==(HERE/"candidate.sha256").read_text().split()[0],"candidate digest")
        os.replace(candidate,out)
    print("Built",VERSION,digest,out.stat().st_size)

if __name__=="__main__": main()
