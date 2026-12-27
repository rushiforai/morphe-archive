"""Compare effective parent and candidate settings classifier DEX code on the JVM, not Android UI."""
from pathlib import Path
import os,re,argparse,subprocess,tempfile,sys,zipfile
p=argparse.ArgumentParser()
for opt in ('before','after','cache','enjarify'): p.add_argument(opt,type=Path)
a=p.parse_args();sys.path.insert(0,str(a.enjarify))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
ref='SettingsCategories241'
methods=['<clinit>','appendActions','appendDisplayMode','appendLength','appendLiveCategory','appendLiveItems','appendRow','glassRank15','locate','matches','normalized','indexTitles312']
common={'LocalePatch215':['pair','lookup'], 'VideoTags224':['categoryItems'],'FlatUi191':['seekCategory240'],'TemporaryCache221':['category','categoryItems'],'PopupCorners221':['appendItem'],'PlaybackDisplayOptions':['category']}
def select(t,patterns):
    return re.sub(r'^\.method [^\n]* ([^ (]+)\([^\n]*\n.*?^\.end method(\n|$)',lambda m:m.group() if m[1] in patterns else '',t,flags=re.M|re.S)
def cmd(*x): subprocess.run(x,check=True)
cp=os.pathsep.join(map(str,sorted((a.cache/'new').glob('*.jar'))))
with tempfile.TemporaryDirectory() as d:
    w=Path(d); src=w/'src'; src.mkdir(); out=w/'class'; out.mkdir()
    for n,fi in [('Base',a.before),('Next',a.after)]:
        seq=[ref]+([] if n=='Next' else ['UiStrings',*common]); dex=w/(n+'.dex')
        if fi.suffix=='.dex': data=fi.read_bytes()
        else:
            with zipfile.ZipFile(fi) as z:data=z.read('nicoid/helpers.mpe')
        dex.write_bytes(data); tree=w/n;cmd('java','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',','.join('Le/e/a/'+c+';' for c in seq),dex,'-o',tree)
        for c in seq:
            t=(tree/'e/e/a'/(c+'.smali')).read_text()
            if c==ref:
                t=select(t,methods).replace('Le/e/a/'+ref+';','Le/e/a/'+n+';')
                t=t.replace('.field private static final ITEMS:', '.field static final ITEMS:').replace('.field private static final KEY_ALIASES:','.field static final KEY_ALIASES:').replace('.method private static locate(','.method static locate(')
                c=n
            elif c in common:
                t=select(t,common[c]); t=re.sub(r'^\.field [^\n]*(?:\n    \.annotation.*?\.end field)?\n','',t,flags=re.M|re.S)
                t=re.sub(r"^\.super [^\n]+",".super Ljava/lang/Object;",t,flags=re.M); t=re.sub(r"^\.implements [^\n]+","",t,flags=re.M)
            (src/(c+'.smali')).write_text(t)
    (src/'Preference.smali').write_text('''.class public Landroid/preference/Preference;
.super Ljava/lang/Object;
.field public key:Ljava/lang/String;
.field public title:Ljava/lang/CharSequence;
.method public constructor <init>()V
.registers 1
invoke-direct {p0}, Ljava/lang/Object;-><init>()V
return-void
.end method
.method public getKey()Ljava/lang/String;
.registers 2
iget-object v0,p0,Landroid/preference/Preference;->key:Ljava/lang/String;
return-object v0
.end method
.method public getTitle()Ljava/lang/CharSequence;
.registers 2
iget-object v0,p0,Landroid/preference/Preference;->title:Ljava/lang/CharSequence;
return-object v0
.end method
''')
    code=w/'probe.dex';cmd('java','-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','2',src,'-o',code)
    for c in DexFile(code.read_bytes()).classes:
        c.parseData(); f=out/(decode(c.name)+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE))
    cmd('java','-jar',a.cache/'deps/ecj.jar','-8','-nowarn','-cp',out,'-d',out,Path(__file__).with_name('SettingsProbe312.java'))
    cmd('java','-Xverify:all','-Xms64m','-Xmx256m','-cp',out,'e.e.a.SettingsProbe312')
