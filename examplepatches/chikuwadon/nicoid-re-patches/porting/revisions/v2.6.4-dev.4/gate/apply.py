#!/usr/bin/env python3
"""Patch only the previously reviewed mandatory-extension registry in the two loaders."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
from zipfile import ZipFile
import zlib

BASE="800dc7b2afba1991e844eeb8de6a51fc27600a25a2e5aa954b0ffb9c24b7e2b1"
ROOT_SHA="adec4c7588772129a3b8daf59912038ec455b10edf05a31cccfa3b6d534cccd1"
HOST_SHA="14aaeaffd51850f5bd6b6ebe25197d4c87ef798faa624c2e49605ffb3719ba7c"
OLD_REG="3aa32037ebf2ed98a6bb194e1292cb4640436fa9e7306c9257d2a139e782e4d1"
NEW_REG="d5d5274b44f7a75bba6c3eacee30725644ad3afc737394cd7f578cc37cbbbaa7"
OWNER="app/nicoid/patches/LegacyOkHttpPrune262"
TYPE="L"+OWNER+";"
HOST=OWNER+".class"
ADD=tuple("Le/e/a/"+n+";" for n in ("DialogEntrance264","ExpressiveControl264","ExpressiveMotion264$Track","ExpressiveMotion264","MorphCommand264"))
HERE=Path(__file__).resolve().parent
EXPORTS=["--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED","--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"]

def need(x,message):
    if not x: raise ValueError(message)
def sha_bytes(b):return hashlib.sha256(b).hexdigest()
def digest(p):return sha_bytes(p.read_bytes())
def names_sha(names):return sha_bytes(("\n".join(sorted(names))+"\n").encode("utf-8"))
def run(*args):subprocess.run([str(x) for x in args],check=True)
def java(heap,*args):run("java","-XX:ActiveProcessorCount=1","-XX:+UseSerialGC","-Xmx"+str(heap)+"m",*args)

def smali_edit(text):
    start=text.index(".method static constructor <clinit>()V")
    end=text.index("->ADDED221:Ljava/util/Set;",start)
    split=text.index("invoke-direct {v0, v2}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V",start,end)
    array=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v\d+, "(L[^;]+;)"',text[start:split])
    need(len(array)==len(set(array))==1362,"old registry array")
    names=set(array)
    delta=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->(add|remove)\(Ljava/lang/Object;\)Z',text[split:end])
    need(len(delta)==81,"old registry delta")
    for n,op in delta:
        if op=="add":
            need(n not in names,"duplicate historic addition");names.add(n)
        else:
            need(n in names,"historic removal not present");names.remove(n)
    need(len(names)==1347 and names_sha(names)==OLD_REG,"old exact registry")
    need(len(ADD)==5 and not names.intersection(ADD),"addition collision")
    need(names_sha(names.union(ADD))==NEW_REG,"new exact registry")
    anchor="    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L"+OWNER+";->ADDED221:Ljava/util/Set;"
    need(text.count(anchor)==1,"unexpected registry seal")
    insert="".join(f'    const-string v3, "{n}"\n\n    invoke-virtual {{v0, v3}}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for n in ADD)
    return text.replace(anchor,insert+anchor)

def apply(base,cache,out,revisions):
    need(digest(base)==BASE,"wrong dev.3 base")
    pins=json.loads((revisions/"v2.6.3-dev.4/inputs.json").read_text())
    pins={n:v["sha256"] for n,v in pins.items() if n.startswith("new/") or n=="deps/ecj.jar"}
    for n,expected in pins.items():need(digest(cache/n)==expected,"invalid pinned tool "+n)
    # Preserve the same tool ordering as a canonical parent build.
    cp=os.pathsep.join(str(cache/k) for k in pins if k.startswith("new/"))
    need(out!=base and out!=cache,"unexpected output")
    with tempfile.TemporaryDirectory() as wd, ZipFile(base) as z:
        t=Path(wd); root=z.read("classes.dex"); host=z.read(HOST)
        need(sha_bytes(root)==ROOT_SHA and sha_bytes(host)==HOST_SHA,"old loader bytes")
        (t/"old.dex").write_bytes(root);(t/"old.class").write_bytes(host)
        sm=t/"smali"
        java(240,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","26","-j","1","--classes",TYPE,t/"old.dex","-o",sm)
        f=sm/(OWNER+".smali")
        need(set(sm.rglob("*.smali"))=={f},"old loader single type")
        f.write_text(smali_edit(f.read_text()))
        java(240,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","26","-j","1",sm,"-o",t/"donor.dex")
        classes=t/"classes";classes.mkdir()
        java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none",*EXPORTS,"-cp",cp,"-d",classes,HERE/"Registry264.java",revisions/"v2.6.3-dev.9/OverlayDex9.java")
        (t/"plan.tsv").write_text(TYPE+"\treplace\n")
        java(320,"-cp",str(classes)+os.pathsep+cp,"OverlayDex9","26",t/"old.dex",t/"donor.dex",t/"plan.tsv",t/"new.dex")
        java(250,*EXPORTS,"-cp",classes,"Registry264",t/"old.class",t/"new.class")
        newroot=(t/"new.dex").read_bytes();newhost=(t/"new.class").read_bytes()
        need(newroot[:8]==b"dex\n038\0","Android 8 root DEX 038")
        need(int.from_bytes(newroot[96:100],"little")==int.from_bytes(root[96:100],"little")==31,"root class count")
        need(hashlib.sha1(newroot[32:]).digest()==newroot[12:32] and zlib.adler32(newroot[12:])==int.from_bytes(newroot[8:12],"little"),"DEX integrity")
        need(all(n.encode() in newroot and n.encode() in newhost for n in ADD),"new mandatory registry")
        out.mkdir(parents=True,exist_ok=True);(out/HOST).parent.mkdir(parents=True,exist_ok=True)
        (out/"classes.dex").write_bytes(newroot);(out/HOST).write_bytes(newhost)
        print("Android mandatory registry 1347 -> 1352, "+NEW_REG)
        print("classes.dex",sha_bytes(newroot),len(newroot))
        print(HOST,sha_bytes(newhost),len(newhost))

if __name__=="__main__":
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("base",type=Path);p.add_argument("cache",type=Path);p.add_argument("output",type=Path)
    p.add_argument("--revisions",type=Path,default=HERE.parents[1])
    a=p.parse_args()
    apply(a.base.resolve(),a.cache.resolve(),a.output.resolve(),a.revisions.resolve())
