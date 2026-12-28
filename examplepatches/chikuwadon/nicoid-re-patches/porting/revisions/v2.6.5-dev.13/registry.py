"""Extend only the exact dev.12 mandatory app-class registry in both loaders."""
import hashlib, importlib.util, os, re
from pathlib import Path
REG='app/nicoid/patches/LegacyOkHttpPrune262'
SET='ffeb47977baa637f709245284de0dc3adbc6d13dd57468dfbfa8e8be877d3106'
BASE_HOST='f1fa464388de70ceb7115c4df2007830f9420fcfcec1fefb444cd39cbe374d04'
BASE_ROOT='bf9c3758a098859d9805ee2fecf12fbd7039b4e4113cd85a7d0c9b4d4a9a3660'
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
    need(len(names)==len(arr)==1362 and len(ops)==150,'unrecognized initial registry')
    for n,op in ops:
        need((n not in names)==(op=='add'),'invalid prior registry operation');getattr(names,op)(n)
    need(len(names)==1416 and hashset(names)==SET and names.isdisjoint(add),'wrong mandatory set')
    wrap='    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L'+REG+';->ADDED221:Ljava/util/Set;'
    need(s.count(wrap)==1,'ambiguous mandatory registry')
    file.write_text(s.replace(wrap,''.join('    const-string v3, "'+n+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for n in sorted(add))+wrap))
    rev=Path(__file__).resolve().parent.parent
    spec=importlib.util.spec_from_file_location('asm265',rev/'v2.6.4-dev.20/registry_asm.py');asm=importlib.util.module_from_spec(spec);spec.loader.exec_module(asm)
    tool=asm.compile_tool(rev/'v2.6.4-dev.10/RegistryEditor.java',cache,cls,lambda *args:run('java',*args))
    before=tmp/'old.class';after=tmp/'new.class';items=tmp/'added.txt'
    before.write_bytes(host);items.write_text('\n'.join(sorted(add))+'\n')
    run('java','-Xmx240m','-cp',tool,'RegistryEditor',before,after,items,hashset(names|set(add)),'1416','150',SET)
    donor=tmp/'root-donor.dex';out=tmp/'root-updated.dex';plan=tmp/'root-plan.tsv';plan.write_text(typ+'\treplace\n')
    run('java','-Xmx320m','-cp',cp,smali,'a','-a','26','-j','1',tree,'-o',donor)
    run('java','-Xmx384m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','26',src,donor,plan,out)
    data=out.read_bytes();need(data[:8]==b'dex\n038\0' and int.from_bytes(data[96:100],'little')==43,'root format/inventory')
    return {'classes.dex':data,REG+'.class':after.read_bytes()}
