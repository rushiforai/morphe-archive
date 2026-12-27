#!/usr/bin/env python3
"""Version-pinned cumulative private MPP, with one reviewed per-type overlay."""
import argparse,copy,importlib.util,json,os,re,shutil,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
from concurrent.futures import ThreadPoolExecutor

HERE=Path(__file__).resolve().parent
SPEC=importlib.util.spec_from_file_location("rev7",HERE.parent/"v2.6.4-dev.7/reproduce.py")
prev=importlib.util.module_from_spec(SPEC);SPEC.loader.exec_module(prev)
tools=prev.base_tools
need,sha,run,java=prev.need,prev.sha,prev.run,prev.java
PARENT="846e7be71eeeff8f193bbe9fbd9145f2778fe25f8da103efc141d48fbaca470a"
VERSION="2.6.4-dev.8"
HELPER="nicoid/helpers.mpe";MANIFEST="META-INF/MANIFEST.MF"
DISPLAY="Le/e/a/PatchVersion237;"
LANES=("shared","player","navigation","controls")

def verified_parent(cache):
    base=cache/"verified-2.6.4-dev.7.mpp"
    if base.is_file() and sha(base)==PARENT:return base
    cache.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=cache) as d:
        p=Path(d)/"parent.mpp"
        run(sys.executable,"-B",SPEC.origin,"--cache",cache,"--output",p)
        need(sha(p)==PARENT,"wrong reproduced parent");os.replace(p,base)
    return base

def overlay_plan():
    plan=json.loads((HERE/"overlays.json").read_text())
    seen=set();files=set()
    for item in plan:
        need(set(item)=={"type","kind","path","sha256","parent_sha256","definition_sha256"},"unexpected overlay schema")
        typ=item["type"];p=Path(item["path"]);kind=item["kind"]
        need(typ not in seen and typ!=DISPLAY,"duplicate/owned type")
        need(re.fullmatch(r"Le/e/a/[A-Za-z0-9_$]+;",typ),"invalid overlay type")
        need(kind in ("add","replace"),"invalid kind")
        need(p.parts[0] in LANES and p.parts[1]==("additions" if kind=="add" else "deltas"),"invalid overlay path")
        need(tuple(p.parts[2:])==("e","e","a",typ[7:-1]+(".smali" if kind=="add" else ".json")),"path/type mismatch")
        need(sha(HERE/p)==item["sha256"] and re.fullmatch("[a-f0-9]{64}",item["definition_sha256"]),"unreviewed donor "+typ)
        parent=item["parent_sha256"]
        need(parent is None if kind=="add" else bool(re.fullmatch("[a-f0-9]{64}",parent)),"parent hash missing")
        files.add(p);seen.add(typ)
    allfiles={p.relative_to(HERE) for lane in LANES for kind,ext in (("additions","*.smali"),("deltas","*.json")) for p in (HERE/lane/kind).rglob(ext)}
    need(files==allfiles,"missing or unexpected overlay files")
    need(len(plan)>0,"empty overlay")
    return sorted(plan,key=lambda x:x["type"])

def apply_splices(p,delta):
    """Strict original line indices, no fuzzy search, no external patch program."""
    before=p.read_bytes().decode('utf-8').splitlines(keepends=True)
    changes=json.loads(delta.read_text()); result=[];cursor=0
    for start,stop,lines in changes:
        need(type(start) is int and type(stop) is int and cursor<=start<=stop<=len(before)
             and isinstance(lines,list) and all(isinstance(x,str) for x in lines),"invalid splice")
        result.extend(before[cursor:start]);result.extend(lines);cursor=stop
    result.extend(before[cursor:]);p.write_bytes("".join(result).encode('utf-8'))


def build_helper(src,cache,tmp):
    plan=overlay_plan()
    pins=json.loads((HERE.parent/"v2.6.3-dev.4/inputs.json").read_text())
    pins={k:v for k,v in pins.items() if k.startswith("new/") or k=="deps/ecj.jar"}
    with ThreadPoolExecutor(max_workers=4) as pool:
        list(pool.map(tools.previous.fetch,[(cache/k,v) for k,v in pins.items()]))
    cp=os.pathsep.join(str(cache/k) for k in pins if k.startswith("new/"))
    types={DISPLAY}|{x["type"] for x in plan if x["kind"]=="replace"}
    original,tree=tmp/"before.dex",tmp/"tree"
    original.write_bytes(src.read(HELPER))
    java(260,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes",",".join(sorted(types)),original,"-o",tree)
    need(tools.inventory(tree)==types,"parent inventory mismatch")
    for item in plan:
        p=tools.smali_path(tree,item["type"])
        if item["kind"]=="replace":
            need(p.is_file() and sha(p)==item["parent_sha256"],"unexpected parent: "+item["type"])
        else:
            need(not p.exists(),"collision: "+item["type"])
        p.parent.mkdir(parents=True,exist_ok=True)
        if item["kind"]=="replace":
            apply_splices(p,HERE/item["path"])
        else:shutil.copyfile(HERE/item["path"],p)
        need(sha(p)==item["definition_sha256"],"definition hash mismatch: "+item["type"])
    ver=tools.smali_path(tree,DISPLAY);s=ver.read_text();v='"'+prev.VERSION+'"'
    need(s.count(v)==1,"version literal");ver.write_text(s.replace(v,'"'+VERSION+'"'))
    expected={DISPLAY}|{x["type"] for x in plan}
    need(tools.inventory(tree)==expected,"donor inventory")
    donor,final,classes,tsv=tmp/"donor.dex",tmp/"after.dex",tmp/"classes",tmp/"types.tsv"
    java(280,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","28","-j","1",tree,"-o",donor)
    classes.mkdir()
    java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none","-cp",cp,"-d",classes,HERE.parent/"v2.6.3-dev.9/OverlayDex9.java")
    tsv.write_text(DISPLAY+"\treplace\n"+"".join(x["type"]+"\t"+x["kind"]+"\n" for x in plan))
    java(530,"-cp",str(classes)+os.pathsep+cp,"OverlayDex9","28",original,donor,tsv,final)
    data=final.read_bytes()
    need(data[:8]==b"dex\n039\0" and int.from_bytes(data[88:92],"little")<=65536-8192,"helper DEX reserve")
    return data

def assemble(base,cache,tmp,out):
    need(sha(base)==PARENT,"parent hash")
    with ZipFile(base) as src:
        need(src.testzip() is None and len(src.namelist())==len(set(src.namelist()))==140,"parent archive")
        m=src.read(MANIFEST);old=b"\r\nVersion: "+prev.VERSION.encode()+b"\r\n"
        need(m.count(old)==1,"manifest version")
        changed={MANIFEST:m.replace(old,b"\r\nVersion: "+VERSION.encode()+b"\r\n"),HELPER:build_helper(src,cache,tmp)}
        gate=tmp/"registry"
        run(sys.executable,"-B",HERE/"registry/apply.py",base,cache,gate)
        registry_members={"classes.dex","app/nicoid/patches/LegacyOkHttpPrune262.class"}
        need({p.relative_to(gate).as_posix() for p in gate.rglob("*") if p.is_file()}==registry_members,"registry member scope")
        for name in registry_members: changed[name]=(gate/name).read_bytes()
        with ZipFile(out,"w") as dest:
            for i in src.infolist():dest.writestr(copy.copy(i),changed[i.filename] if i.filename in changed else src.read(i),compresslevel=9)
        with ZipFile(out) as dest:
            need(dest.namelist()==src.namelist() and dest.testzip() is None and
                 {n for n in src.namelist() if src.read(n)!=dest.read(n)}==set(changed),"unexpected archive diff")

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--cache",type=Path,required=True);p.add_argument("--output",type=Path,required=True);p.add_argument("--base",type=Path)
    a=p.parse_args();cache=a.cache.resolve();out=a.output.resolve();base=a.base.resolve() if a.base else verified_parent(cache)
    need(base!=out,"refusing to overwrite parent");out.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        tmp=Path(d);candidate=tmp/"candidate.mpp";assemble(base,cache,tmp,candidate)
        digest=sha(candidate);need(digest==(HERE/"candidate.sha256").read_text().split()[0],"candidate digest")
        os.replace(candidate,out)
    print("Built",VERSION,digest,out.stat().st_size)
if __name__=="__main__":main()
