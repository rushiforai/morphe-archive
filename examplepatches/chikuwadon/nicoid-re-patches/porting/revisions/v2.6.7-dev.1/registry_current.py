"""Extend the exact public baseline's immutable mandatory-class registry."""
from pathlib import Path
import hashlib
import importlib.util
import os
import re
REG='app/nicoid/patches/LegacyOkHttpPrune262'
SET='ec06c2b66cfc6c23d5f9b07b644d4b489e85cd0912fd624200283e3466e1450b'
BASE_HOST='f51a97693fdbc4b18ee50a919a4c48bb1aa2b4534034b1d43688e1b101f6eba6'
BASE_ROOT='9f22145fc681cebdaa7b9176ba653af06ca1c5406d9eb793c7974fef2102dda1'
BAK='com.android.tools.smali.baksmali.Main'
SM='com.android.tools.smali.smali.Main'

def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(b):return hashlib.sha256(b).hexdigest()
def hashset(s):return sha(('\n'.join(sorted(s))+'\n').encode())
def extract(body):
    a,b=body.split('.method static constructor <clinit>()V',1)[1].split('->ADDED221:Ljava/util/Set;',1)[0].split(
        'invoke-direct {v0, v2}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V')
    arr=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v\d+, "(L[^;]+;)"',a)
    names=set(arr);ops=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->(add|remove)\(Ljava/lang/Object;\)Z',b)
    need(len(arr)==len(names)==1362,'original array drift')
    for item,op in ops:
        need((item not in names)==(op=='add'),'invalid registry operation')
        getattr(names,op)(item)
    return names,len(ops)

def edit(z,add,cache,work,cp,cls,run):
    data=z.read('classes.dex');host=z.read(REG+'.class')
    need(sha(data)==BASE_ROOT and sha(host)==BASE_HOST and add,'wrong registry parent')
    source=work/'root.dex';source.write_bytes(data)
    tree=work/'registry-donor';typ='L'+REG+';'
    run('java','-Xmx320m','-cp',cp,BAK,'d','-a','26','-j','1','--classes',typ,source,'-o',tree)
    f=tree/(REG+'.smali');s=f.read_text()
    names,ops=extract(s)
    need(len(names)==1480 and ops==214 and hashset(names)==SET and names.isdisjoint(add),'registry input set drift')
    wrap='    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L'+REG+';->ADDED221:Ljava/util/Set;'
    need(s.count(wrap)==1,'ambiguous registry anchor')
    edited=s.replace(wrap,''.join('    const-string v3, "'+n+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n' for n in sorted(add))+wrap)
    target=names|set(add)
    need(extract(edited)==(target,ops+len(add)),'reviewed registry target')
    f.write_text(edited)
    rev=Path(__file__).resolve().parent.parent
    spec=importlib.util.spec_from_file_location('asm267',rev/'v2.6.4-dev.20/registry_asm.py')
    asm=importlib.util.module_from_spec(spec);spec.loader.exec_module(asm)
    tool=asm.compile_tool(rev/'v2.6.4-dev.10/RegistryEditor.java',cache,cls,lambda *args:run('java',*args))
    before=work/'registry-old.class';after=work/'registry-new.class';lst=work/'registry-additions.txt'
    before.write_bytes(host);lst.write_text('\n'.join(sorted(add))+'\n')
    run('java','-Xmx240m','-cp',tool,'RegistryEditor',before,after,lst,hashset(target),'1480','214',SET)
    donor=work/'registry-donor.dex';output=work/'registry-output.dex';plan=work/'registry.tsv'
    plan.write_text(typ+'\treplace\n')
    run('java','-Xmx320m','-cp',cp,SM,'a','-a','26','-j','1',tree,'-o',donor)
    run('java','-Xmx384m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','26',source,donor,plan,output)
    root=output.read_bytes();need(root[:8]==b'dex\n038\0' and int.from_bytes(root[96:100],'little')==43,'manager format/inventory')
    decoded=work/'registry-verified'
    run('java','-Xmx320m','-cp',cp,BAK,'d','-a','26','-j','1','--classes',typ,output,'-o',decoded)
    need(extract((decoded/(REG+'.smali')).read_text())==(target,ops+len(add)),'actual manager registry drift')
    return {'classes.dex':root,REG+'.class':after.read_bytes()}
