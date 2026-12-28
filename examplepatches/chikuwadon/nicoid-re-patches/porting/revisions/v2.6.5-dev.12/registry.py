"""Extend only the exact dev.11 mandatory app-class registry in both loaders."""
import hashlib, importlib.util, os, re
from pathlib import Path
REG='app/nicoid/patches/LegacyOkHttpPrune262'
SET='ea920999ef7ab66094cdac03c105bed12c39b66b91b697dae7337c3c16df2ec9'
BASE_HOST='b78676a4b37a3f07426a613cce3e42d6739394483b0c66bc4f5b62d91f7059dc'
BASE_ROOT='158b2e527d202a54a137b523f4036d65392ea81abf12ec476717ca739921724e'
def need(ok,msg):
    if not ok: raise ValueError(msg)
def sha(b):return hashlib.sha256(b).hexdigest()
def hashset(s):return sha(('\n'.join(sorted(s))+'\n').encode())
def registry(z,add,cache,tmp,cp,cls,run):
    root=z.read('classes.dex');host=z.read(REG+'.class')
    need(sha(root)==BASE_ROOT and sha(host)==BASE_HOST and add,'unexpected registry input')
    src=tmp/'root.dex';src.write_bytes(root); tree=tmp/'root-tree';typ='L'+REG+';'
    bak='com.android.tools.smali.baksmali.Main'; smali='com.android.tools.smali.smali.Main'
    run('java','-Xmx320m','-cp',cp,bak,'d','-a','26','-j','1','--classes',typ,src,'-o',tree)
    file=tree/(REG+'.smali');s=file.read_text();i=s.index('.method static constructor <clinit>()V');j=s.index('->ADDED221:Ljava/util/Set;',i)
    a,b=s[i:j].split('invoke-direct {v0, v2}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V')
    arr=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v\d+, "(L[^;]+;)"',a);names=set(arr)
    ops=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->(add|remove)\(Ljava/lang/Object;\)Z',b)
    need(len(names)==len(arr)==1362 and len(ops)==102,'unrecognized initial registry')
    for n,op in ops:
        need((n not in names)==(op=='add'),'invalid prior registry operation');getattr(names,op)(n)
    need(len(names)==1368 and hashset(names)==SET and names.isdisjoint(add),'wrong mandatory set')
    wrap='    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L'+REG+';->ADDED221:Ljava/util/Set;'
    need(s.count(wrap)==1,'ambiguous mandatory registry')
    file.write_text(s.replace(wrap,''.join('    const-string v3, "'+n+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for n in sorted(add))+wrap))
    rev=Path(__file__).resolve().parent.parent
    spec=importlib.util.spec_from_file_location('asm265',rev/'v2.6.4-dev.20/registry_asm.py');asm=importlib.util.module_from_spec(spec);spec.loader.exec_module(asm)
    tool=asm.compile_tool(rev/'v2.6.4-dev.10/RegistryEditor.java',cache,cls,lambda *args:run('java',*args))
    before=tmp/'old.class';after=tmp/'new.class';items=tmp/'added.txt'
    before.write_bytes(host);items.write_text('\n'.join(sorted(add))+'\n')
    run('java','-Xmx240m','-cp',tool,'RegistryEditor',before,after,items,hashset(names|set(add)),'1368','102',SET)
    donor=tmp/'root-donor.dex';out=tmp/'root-updated.dex';plan=tmp/'root-plan.tsv';plan.write_text(typ+'\treplace\n')
    run('java','-Xmx320m','-cp',cp,smali,'a','-a','26','-j','1',tree,'-o',donor)
    run('java','-Xmx384m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','26',src,donor,plan,out)
    data=out.read_bytes();need(data[:8]==b'dex\n038\0' and int.from_bytes(data[96:100],'little')==43,'root format/inventory')
    return {'classes.dex':data,REG+'.class':after.read_bytes()}
