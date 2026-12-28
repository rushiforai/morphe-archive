"""Extend only the exact dev.14 mandatory app-class registry in both loaders."""
import hashlib, importlib.util, os, re
from pathlib import Path
REG='app/nicoid/patches/LegacyOkHttpPrune262'
SET='a2d7012eab16f7bcbcbda95af330b5d41e934771d1c15134cb294dfb0fde776c'
BASE_HOST='ac4c3cd55fbf38f7b9199bde400db1593cb84f254e5bb421ebd9481f3ccc92a4'
BASE_ROOT='2edfdf75a33c11f700a299cd4adf83032ed5890bb8cd26da37c836610eddcefa'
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
    need(len(names)==len(arr)==1362 and len(ops)==169,'unrecognized initial registry')
    for n,op in ops:
        need((n not in names)==(op=='add'),'invalid prior registry operation');getattr(names,op)(n)
    need(len(names)==1435 and hashset(names)==SET and names.isdisjoint(add),'wrong mandatory set')
    wrap='    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L'+REG+';->ADDED221:Ljava/util/Set;'
    need(s.count(wrap)==1,'ambiguous mandatory registry')
    file.write_text(s.replace(wrap,''.join('    const-string v3, "'+n+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for n in sorted(add))+wrap))
    rev=Path(__file__).resolve().parent.parent
    spec=importlib.util.spec_from_file_location('asm265',rev/'v2.6.4-dev.20/registry_asm.py');asm=importlib.util.module_from_spec(spec);spec.loader.exec_module(asm)
    tool=asm.compile_tool(rev/'v2.6.4-dev.10/RegistryEditor.java',cache,cls,lambda *args:run('java',*args))
    before=tmp/'old.class';after=tmp/'new.class';items=tmp/'added.txt'
    before.write_bytes(host);items.write_text('\n'.join(sorted(add))+'\n')
    run('java','-Xmx240m','-cp',tool,'RegistryEditor',before,after,items,hashset(names|set(add)),'1435','169',SET)
    donor=tmp/'root-donor.dex';out=tmp/'root-updated.dex';plan=tmp/'root-plan.tsv';plan.write_text(typ+'\treplace\n')
    run('java','-Xmx320m','-cp',cp,smali,'a','-a','26','-j','1',tree,'-o',donor)
    run('java','-Xmx384m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','26',src,donor,plan,out)
    data=out.read_bytes();need(data[:8]==b'dex\n038\0' and int.from_bytes(data[96:100],'little')==43,'root format/inventory')
    return {'classes.dex':data,REG+'.class':after.read_bytes()}
