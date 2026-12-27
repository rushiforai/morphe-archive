"""Add only registered helper descriptors to both executable registries in a fixed parent."""
from pathlib import Path
import os,hashlib,re

OWNER="app/nicoid/patches/LegacyOkHttpPrune262"
REG="8b1fbe3e8473ae6086f5a5e3f8cd29c6e473712698b4742b587bcea6169f47c7"
BASE_ROOT="1d9393f41cac1be115f0270bde3a8468839236f4079ef6eff3270cdb132b7678"
BASE_HOST="b7e2e39245b0430662eb5eb9f48cafe95bf9583bb5309cd229de881f3d3bf362"
HERE=Path(__file__).resolve().parent
def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(data):return hashlib.sha256(data).hexdigest()
def names_sha(names):return sha(("\n".join(sorted(names))+"\n").encode())
def build_registry(src,material,additions,cache,tmp,cp,classes,java):
    need(material==src.read("nicoid/material-slider.mpe"),"Material loader contract must not change")
    if not additions:return {}
    add=sorted(additions);need(len(add)==len(set(add)) and all(re.fullmatch(r"Le/e/a/[A-Za-z0-9_$]+;",k) for k in add),"unexpected registration")
    root=src.read("classes.dex");host=src.read(OWNER+".class")
    need((sha(root),sha(host))==(BASE_ROOT,BASE_HOST),"unreviewed loader baseline")
    typ="L"+OWNER+";"; original=tmp/"root-before.dex";original.write_bytes(root);tree=tmp/"loader-tree"
    java(240,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","26","-j","1","--classes",typ,original,"-o",tree)
    f=tree/(OWNER+".smali");s=f.read_text();start=s.index(".method static constructor <clinit>()V")
    end=s.index("->ADDED221:Ljava/util/Set;",start);split=s.index("invoke-direct {v0, v2}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V",start,end)
    array=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v\d+, "(L[^;]+;)"',s[start:split])
    names=set(array);need(len(array)==len(names)==1362,"unexpected original registry")
    delta=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->(add|remove)\(Ljava/lang/Object;\)Z',s[split:end])
    need(len(delta)==98,"unexpected previous edit count")
    for n,op in delta:
        need((n not in names) if op=="add" else (n in names),"unexpected old descriptor edit")
        getattr(names,op)(n)
    need(len(names)==1364 and names_sha(names)==REG and not names.intersection(add),"old registry scope")
    wrap="    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L"+OWNER+";->ADDED221:Ljava/util/Set;"
    need(s.count(wrap)==1,"unexpected registry anchor")
    f.write_text(s.replace(wrap,"".join('    const-string v3, "'+n+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for n in add)+wrap))
    source=HERE.parent/"v2.6.4-dev.10"/"RegistryEditor.java"
    exports=["--add-exports","java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED","--add-exports","java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED"]
    java(170,"-jar",cache/"deps/ecj.jar","-17","-nowarn","-proc:none",*exports,"-cp",cp,"-d",classes,source)
    before=tmp/"before.class";after=tmp/"after.class";before.write_bytes(host);items=tmp/"registry-add.txt";items.write_text("\n".join(add)+"\n")
    java(250,*exports,"-cp",classes,"RegistryEditor",before,after,items,names_sha(names.union(add)),"1364","98",REG)
    donor=tmp/"loader-donor.dex";out=tmp/"loader-after.dex";plan=tmp/"loader.tsv";plan.write_text(typ+"\treplace\n")
    java(240,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","26","-j","1",tree,"-o",donor)
    java(320,"-cp",str(classes)+os.pathsep+cp,"OverlayDex9","26",original,donor,plan,out)
    data=out.read_bytes();need(data[:8]==b"dex\n038\0" and int.from_bytes(data[96:100],"little")==31,"root types/format")
    return {"classes.dex":data,OWNER+".class":after.read_bytes()}
