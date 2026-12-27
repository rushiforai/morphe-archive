#!/usr/bin/env python3
"""Type-local MyPage Material payload and exact dual-loader digest update."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import struct
import subprocess
import tempfile
from zipfile import ZipFile
import zlib
from edit_smali import TYPES,apply as edit
BASE="fa4c6717d4cfacb886ba06e43d6856cfb0d165a23b6b7bf6481c5b7947e03f19"
MATERIAL="nicoid/material-slider.mpe"
ROOT="classes.dex"
OWNER="app/nicoid/patches/MaterialPilotExtension"
HOST=OWNER+".class"
OLD={
    MATERIAL:"ae923dc6b4ffb36d661c097e790d62ff943805f5225143da4070d544b1c452e6",
    ROOT:"c460f74ec7ebfd0f524c4aaf4254a9766bc2101992ed451d7ebc23d5308d24ac",
    HOST:"99fdc2d34f24ca2a21bb8b441a18edd4e51a69616de6d4c4358575c64166f89d",
}
HERE=Path(__file__).resolve().parent
def need(x,msg):
    if not x:raise ValueError(msg)
def sha(b):return hashlib.sha256(b).hexdigest()
def digest(path):return sha(path.read_bytes())
def run(*a):subprocess.run([str(x) for x in a],check=True)
def java(heap,*a):run("java","-XX:ActiveProcessorCount=1","-XX:+UseSerialGC","-Xmx"+str(heap)+"m",*a)
def once(s,a,b):
    need(s.count(a)==1,"unexpected loader anchor "+a)
    return s.replace(a,b)

def desktop(b,old,new,oldcap,newcap):
    # Exact constant-pool entries only; unchanged class version and executable methods.
    b=bytearray(b);need(b[:4]==bytes.fromhex("cafebabe"),"not Java class")
    n=struct.unpack_from(">H",b,8)[0];i=1;p=10;nh=nc=0
    while i<n:
        k=b[p];p+=1
        if k==1:
            l=struct.unpack_from(">H",b,p)[0];p+=2
            if b[p:p+l]==old.encode():
                need(len(new)==len(old)==l==64,"invalid digest length");b[p:p+l]=new.encode();nh+=1
            p+=l
        elif k in (3,4,9,10,11,12,17,18):
            if k==3 and struct.unpack_from(">i",b,p)[0]==oldcap:
                struct.pack_into(">i",b,p,newcap);nc+=1
            p+=4
        elif k in (5,6):p+=8;i+=1
        elif k in (7,8,16,19,20):p+=2
        elif k==15:p+=3
        else:raise ValueError("unexpected class constant "+str(k))
        i+=1
    need((nh,nc)==(1,1),"unexpected desktop hash/cap constants")
    return bytes(b)

def dex_inventory(d,magic,count):
    need(d[:8]==magic and hashlib.sha1(d[32:]).digest()==d[12:32] and zlib.adler32(d[12:])==int.from_bytes(d[8:12],"little"),"DEX magic/integrity")
    def u(i):return struct.unpack_from("<I",d,i)[0]
    need(u(96)==count and u(32)==len(d) and u(40)==0x12345678 and u(88)<=65536,"DEX bounds")
    strings,types,classes=u(60),u(68),u(100);out=set()
    for i in range(u(96)):
        p=u(strings+4*u(types+4*u(classes+32*i)))
        while d[p]&128:p+=1
        p+=1;out.add(d[p:d.index(0,p)].decode("ascii"))
    need(len(out)==count,"duplicate DEX class")
    return out

def apply(base,cache,out,revisions):
    need(digest(base)==BASE,"unrecognized dev.5 parent bytes")
    pins=json.loads((revisions/"v2.6.3-dev.4/inputs.json").read_text())
    pins={k:v["sha256"] for k,v in pins.items() if k.startswith("new/") or k=="deps/ecj.jar"}
    for n,h in pins.items():need(digest(cache/n)==h,"unrecognized pinned build tool "+n)
    cp=os.pathsep.join(str(cache/n) for n in pins if n.startswith("new/"))
    with tempfile.TemporaryDirectory() as wd,ZipFile(base) as z:
        t=Path(wd)
        original={n:z.read(n) for n in OLD}
        need({k:sha(v) for k,v in original.items()}==OLD,"old payload/loader bytes")
        m=t/"mat.dex";m.write_bytes(original[MATERIAL])
        root=t/"root.dex";root.write_bytes(original[ROOT])
        klass=t/"classes";klass.mkdir()
        java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none","-cp",cp,"-d",klass,revisions/"v2.6.3-dev.9/OverlayDex9.java")
        sm=t/"smali";types={"Le/e/a/"+n+";" for n in TYPES}
        java(240,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes",",".join(sorted(types)),m,"-o",sm)
        need({p.relative_to(sm).as_posix() for p in sm.rglob("*.smali")}=={s[1:-1]+".smali" for s in types},"exact selected material types")
        edit(sm/"e/e/a")
        def overlay(api,source,tree,selected,label,heap):
            donor=t/(label+"-delta.dex");dest=t/(label+"-final.dex")
            java(240,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a",str(api),"-j","1",tree,"-o",donor)
            plan=t/(label+".tsv");plan.write_text("".join(x+"\treplace\n" for x in sorted(selected)))
            java(heap,"-cp",str(klass)+os.pathsep+cp,"OverlayDex9",str(api),source,donor,plan,dest)
            return dest.read_bytes()
        material=overlay(28,m,sm,types,"material",330)
        need(dex_inventory(material,b"dex\n039\0",659)==dex_inventory(original[MATERIAL],b"dex\n039\0",659),"material class inventory")
        rm=t/"manager";root_type="L"+OWNER+";"
        java(240,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","26","-j","1","--classes",root_type,root,"-o",rm)
        f=rm/(OWNER+".smali")
        need(set(rm.rglob("*.smali"))=={f},"one exact Manager loader type")
        before=f.read_text();oldsha=OLD[MATERIAL];newsha=sha(material)
        oldcap=len(original[MATERIAL])+1;newcap=len(material)+1
        need(newsha!=oldsha and 0<newcap<2**31,"new payload contract")
        after=once(before,'const-string v0, "'+oldsha+'"','const-string v0, "'+newsha+'"')
        after=once(after,"const v8, "+hex(oldcap),"const v8, "+hex(newcap))
        f.write_text(after)
        manager=overlay(26,root,rm,{root_type},"manager",320)
        need(dex_inventory(manager,b"dex\n038\0",31)==dex_inventory(original[ROOT],b"dex\n038\0",31),"Manager class inventory")
        jvm=desktop(original[HOST],oldsha,newsha,oldcap,newcap)
        actual={MATERIAL:material,ROOT:manager,HOST:jvm}
        hashes={n:sha(v) for n,v in sorted(actual.items())}
        fixed=json.loads((HERE/"outputs.sha256.json").read_text())
        need(hashes==fixed,"unreviewed output bytes")
        # No files emitted until all three reviewed outputs are complete.
        out.mkdir(parents=True,exist_ok=True)
        for n,b in actual.items():
            p=out/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
        print(json.dumps(hashes,indent=2),flush=True)

if __name__=="__main__":
    p=argparse.ArgumentParser(description=__doc__);p.add_argument("base",type=Path);p.add_argument("cache",type=Path);p.add_argument("output",type=Path)
    p.add_argument("--revisions",type=Path,default=HERE.parents[1])
    a=p.parse_args()
    apply(a.base.resolve(),a.cache.resolve(),a.output.resolve(),a.revisions.resolve())
