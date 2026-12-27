"""The only added descriptor is the app-owned shared-thumbnail animation."""
from pathlib import Path
import re,os,hashlib
from registry_asm import compile_tool
HERE=Path(__file__).resolve().parent
OWNER='app/nicoid/patches/LegacyOkHttpPrune262'
OLD_ROOT='b2512a84e78f7f27929b48c2f1a62c2588944cd123e113487e693916dac5b20b'
OLD_HOST='c6295dbe6b60dd515d8502e332009568458bbc6e0ab888913a0c241d4a4c7a0e'
OLD_SET='b4d140bd5e2f6a6443fa1308761691bbb7aaa50f5101d516e13bcda18ad64d82'
NEW_SET='ea920999ef7ab66094cdac03c105bed12c39b66b91b697dae7337c3c16df2ec9'
ADD='Le/e/a/SharedThumbnail319;'
def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(b):return hashlib.sha256(b).hexdigest()
def names_sha(names):return sha(("\n".join(sorted(names))+"\n").encode())
def build_registry(src,material,additions,cache,tmp,cp,classes,java):
    need(additions==[ADD] and material==src.read('nicoid/material-slider.mpe'),'unexpected registry mutation')
    root=src.read('classes.dex');host=src.read(OWNER+'.class')
    need((sha(root),sha(host))==(OLD_ROOT,OLD_HOST),'wrong registry baseline')
    original=tmp/'root-before.dex';original.write_bytes(root);tree=tmp/'root-tree';typ='L'+OWNER+';'
    java(240,'-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','26','-j','1','--classes',typ,original,'-o',tree)
    f=tree/(OWNER+'.smali');s=f.read_text();start=s.index('.method static constructor <clinit>()V');end=s.index('->ADDED221:Ljava/util/Set;',start);split=s.index('invoke-direct {v0, v2}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V',start,end)
    arr=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v\d+, "(L[^;]+;)"',s[start:split]);names=set(arr);need(len(arr)==len(names)==1362,'base registry')
    delta=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v3, "(L[^;]+;)"\s*invoke-virtual \{v0, v3\}, Ljava/util/TreeSet;->(add|remove)\(Ljava/lang/Object;\)Z',s[split:end])
    need(len(delta)==101,'delta registry')
    for n,op in delta:
        need((n not in names) if op=='add' else (n in names),'unexpected prior descriptor mutation')
        getattr(names,op)(n)
    need(len(names)==1367 and names_sha(names)==OLD_SET and ADD not in names,'old mandatory set')
    need(names_sha(names|{ADD})==NEW_SET,'new mandatory set')
    wrap='    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;\n\n    move-result-object v0\n\n    sput-object v0, L'+OWNER+';->ADDED221:Ljava/util/Set;'
    need(s.count(wrap)==1,'native registry anchor')
    f.write_text(s.replace(wrap,'    const-string v3, "'+ADD+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z\n\n'+wrap))
    toolcp=compile_tool(HERE.parent/'v2.6.4-dev.10'/'RegistryEditor.java',cache,classes,lambda *args:java(170,*args))
    before=tmp/'before.class';after=tmp/'after.class';before.write_bytes(host);items=tmp/'registry-add.txt';items.write_text(ADD+'\n')
    java(250,'-cp',toolcp,'RegistryEditor',before,after,items,NEW_SET,'1367','101',OLD_SET)
    donor=tmp/'root-donor.dex';out=tmp/'root-after.dex';plan=tmp/'root-plan.tsv';plan.write_text(typ+'\treplace\n')
    java(240,'-cp',cp,'com.android.tools.smali.smali.Main','a','-a','26','-j','1',tree,'-o',donor)
    java(320,'-cp',str(classes)+os.pathsep+cp,'OverlayDex9','26',original,donor,plan,out)
    data=out.read_bytes();need(data[:8]==b'dex\n038\0' and int.from_bytes(data[96:100],'little')==31,'root inventory/format')
    return {'classes.dex':data, OWNER+'.class':after.read_bytes()}
