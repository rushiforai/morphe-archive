#!/usr/bin/env python3
"""Reproduce the private dev.9 from exact dev.8 inputs, never publish."""
import argparse,copy,importlib.util,json,os,re,shutil,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
from concurrent.futures import ThreadPoolExecutor
from registry import loader

HERE=Path(__file__).resolve().parent
SPEC=importlib.util.spec_from_file_location("rev8",HERE.parent/"v2.6.4-dev.8/reproduce.py")
# Import chain v8 loader resides in its own directory. Keep local registry imported first.
sys.path.insert(0,str(SPEC.origin and Path(SPEC.origin).parent))
prev=importlib.util.module_from_spec(SPEC);SPEC.loader.exec_module(prev)
sys.path.pop(0)
tools=prev.tools
need,sha,run,java=prev.need,prev.sha,prev.run,prev.java
PARENT="bd6338dec934ae885a9b3e2ccca6f0e5bfd13aaa1bfea5f87a95a80f76270282"
VERSION="2.6.4-dev.9"
H="nicoid/helpers.mpe";M="nicoid/material-slider.mpe";MANIFEST="META-INF/MANIFEST.MF"
DISPLAY="Le/e/a/PatchVersion237;"
LANES=("shared","player","navigation","controls","advanced")
DIRS={(H,"add"):("additions",".smali"),(H,"replace"):("deltas",".json"),
      (M,"add"):("material-additions",".smali"),(M,"replace"):("material-deltas",".json")}
def verified_parent(cache):
    p=cache/"verified-2.6.4-dev.8.mpp"
    if p.is_file() and sha(p)==PARENT:return p
    cache.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=cache) as d:
        out=Path(d)/"parent.mpp";run(sys.executable,"-B",SPEC.origin,"--cache",cache,"--output",out)
        need(sha(out)==PARENT,"wrong parent digest");os.replace(out,p)
    return p
def overlay_plan():
    plan=json.loads((HERE/"overlays.json").read_text())
    types=set();files=set()
    for it in plan:
        need(set(it)=={"payload","type","kind","path","sha256","definition_sha256","parent_sha256"},"invalid scope")
        typ=it["type"];p=Path(it["path"]);kind=it["kind"];payload=it["payload"]
        need(typ not in types and typ!=DISPLAY and re.fullmatch(r"Le/e/a/[A-Za-z0-9_$]+;",typ),"duplicate/invalid type")
        d,ext=DIRS[payload,kind]
        need(p.parts[0] in LANES and p.parts[1]==d and tuple(p.parts[2:])==("e","e","a",typ[7:-1]+ext),"path/type mismatch")
        need(sha(HERE/p)==it["sha256"] and re.fullmatch("[a-f0-9]{64}",it["definition_sha256"]),"unreviewed donor")
        old=it["parent_sha256"]
        need(old is None if kind=="add" else bool(re.fullmatch("[a-f0-9]{64}",old)),"missing parent hash")
        files.add(p);types.add(typ)
    real={p.relative_to(HERE) for lane in LANES for folder,ext in DIRS.values() for p in (HERE/lane/folder).rglob("*"+ext)}
    need(files==real and plan,"unreviewed overlay files")
    return sorted(plan,key=lambda x:x["type"])
def payload(src,items,name,cp,classes,tmp):
    if not items and name!=H:return src.read(name)
    directory=tmp/("helper" if name==H else "material");directory.mkdir()
    types={x["type"] for x in items if x["kind"]=="replace"}
    if name==H:types.add(DISPLAY)
    original=directory/"before.dex";old=src.read(name);original.write_bytes(old);tree=directory/"tree"
    if types:
        java(260,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes",",".join(sorted(types)),original,"-o",tree)
        need(tools.inventory(tree)==types,"parent type scope")
    for it in items:
        p=tools.smali_path(tree,it["type"])
        if it["kind"]=="replace":
            need(p.is_file() and sha(p)==it["parent_sha256"],"parent type mismatch "+it["type"])
            prev.apply_splices(p,HERE/it["path"])
        else:
            need(not p.exists(),"donor collision")
            p.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(HERE/it["path"],p)
        need(sha(p)==it["definition_sha256"],"incorrect restored donor "+it["type"])
    if name==H:
        p=tools.smali_path(tree,DISPLAY);s=p.read_text();literal='"'+prev.VERSION+'"'
        need(s.count(literal)==1,"version display")
        p.write_text(s.replace(literal,'"'+VERSION+'"'))
    donor=directory/"donor.dex";after=directory/"after.dex";tsv=directory/"plan.tsv"
    expected={x["type"] for x in items};entries=[(x["type"],x["kind"]) for x in items]
    if name==H:expected.add(DISPLAY);entries.append((DISPLAY,"replace"))
    need(tools.inventory(tree)==expected,"donor type scope")
    tsv.write_text("".join(t+"\t"+mode+"\n" for t,mode in sorted(entries)))
    java(280,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","28","-j","1",tree,"-o",donor)
    java(530 if name==H else 330,"-cp",str(classes)+os.pathsep+cp,"OverlayDex9","28",original,donor,tsv,after)
    data=after.read_bytes()
    need(data[:8]==b"dex\n039\0" and int.from_bytes(data[88:92],"little")<=65536-8192,"DEX reserve")
    need(int.from_bytes(data[96:100],"little")==int.from_bytes(old[96:100],"little")+sum(x["kind"]=="add" for x in items),"DEX class count")
    return data

def assemble(base,cache,tmp,out):
    need(sha(base)==PARENT,"parent digest")
    plan=overlay_plan()
    pins=json.loads((HERE.parent/"v2.6.3-dev.4/inputs.json").read_text())
    pins={k:v for k,v in pins.items() if k.startswith("new/") or k=="deps/ecj.jar"}
    with ThreadPoolExecutor(max_workers=4) as pool:list(pool.map(tools.previous.fetch,[(cache/k,v) for k,v in pins.items()]))
    cp=os.pathsep.join(str(cache/k) for k in pins if k.startswith("new/"))
    classes=tmp/"classes";classes.mkdir()
    java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none","-cp",cp,"-d",classes,HERE.parent/"v2.6.3-dev.9/OverlayDex9.java")
    with ZipFile(base) as src:
        need(src.testzip() is None and len(src.namelist())==len(set(src.namelist()))==140,"parent archive")
        m=src.read(MANIFEST);old=b"\r\nVersion: "+prev.VERSION.encode()+b"\r\n"
        need(m.count(old)==1,"manifest version")
        helper=payload(src,[x for x in plan if x["payload"]==H],H,cp,classes,tmp)
        material=payload(src,[x for x in plan if x["payload"]==M],M,cp,classes,tmp)
        changed={MANIFEST:m.replace(old,b"\r\nVersion: "+VERSION.encode()+b"\r\n"),H:helper}
        if material!=src.read(M):changed[M]=material
        roots=loader.build(src,material,[x["type"] for x in plan if x["kind"]=="add"],cache,tmp,cp,classes,java)
        changed.update(roots)
        with ZipFile(out,"w") as dest:
            for info in src.infolist():dest.writestr(copy.copy(info),changed[info.filename] if info.filename in changed else src.read(info),compresslevel=9)
        with ZipFile(out) as dest:
            need(dest.namelist()==src.namelist() and dest.testzip() is None and
                 {n for n in src.namelist() if src.read(n)!=dest.read(n)}==set(changed),"unexpected archive diff")
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--cache",required=True,type=Path);p.add_argument("--output",required=True,type=Path);p.add_argument("--base",type=Path)
    a=p.parse_args();cache=a.cache.resolve();out=a.output.resolve();base=a.base.resolve() if a.base else verified_parent(cache)
    need(base!=out,"refusing to overwrite parent");out.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        tmp=Path(d);candidate=tmp/"candidate.mpp";assemble(base,cache,tmp,candidate)
        digest=sha(candidate);need(digest==(HERE/"candidate.sha256").read_text().split()[0],"candidate digest")
        os.replace(candidate,out)
    print("Built",VERSION,digest,out.stat().st_size)
if __name__=="__main__":main()
