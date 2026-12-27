"""Probe dev11/dev12 real request path, using targeted host doubles for UI and network."""
import argparse, os, re, subprocess, sys, tempfile, zipfile
from pathlib import Path

parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument("input",type=Path)
parser.add_argument("--cache",type=Path,required=True)
parser.add_argument("--enjarify",type=Path,required=True)
parser.add_argument("--old",action="store_true")
args=parser.parse_args()
sys.path.insert(0,str(args.enjarify))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options

V="VideoTabInlineController248"
N="NavigationEntrance264"
C="Le/e/a/"+V+";"
R=C[:-1]+"$Request;"
P=C[:-1]+"$Parked;"
A="Landroid/app/Activity;"
W="Landroid/view/View;"
def run(*argv):
    subprocess.run(argv,check=True)
def need(ok,why):
    if not ok: raise RuntimeError(why)
def method(s,name):
    m=re.findall(r"^\.method [^\n]* "+re.escape(name)+r"\([^\n]*\n.*?^\.end method\n",s,re.M|re.S)
    need(len(m)==1,name)
    return m[0]
def ordered(s,*parts):
    pos=0
    for p in parts:
        pos=s.index(p,pos)+len(p)
def stub(sig,body):
    return ".method "+sig+"\n    .locals 1\n"+body+"\n.end method\n"
def init():
    return stub("public constructor <init>()V","invoke-direct {p0}, Ljava/lang/Object;-><init>()V\nreturn-void")
def fake(path,name,fields,extra=""):
    (path/(name.replace("/",".")+".smali")).write_text(".class public L"+name+";\n.super Ljava/lang/Object;\n"+
        "".join(".field public "+field+"\n" for field in fields)+init()+extra)
with tempfile.TemporaryDirectory() as t:
    w=Path(t)
    cp=os.pathsep.join(str(p) for p in sorted((args.cache/"new").glob("*.jar")))
    src=w/"src"; src.mkdir()
    out=w/"out"; out.mkdir()
    names=["e/e/a/"+x for x in [V,V+"$3",N]]
    with zipfile.ZipFile(args.input) as z:
        for item in z.namelist():
            if item!="nicoid/helpers.mpe" and not re.fullmatch(r"classes\d*\.dex",item): continue
            data=z.read(item)
            if C.encode() not in data: continue
            types=[decode(c.name) for c in DexFile(data).classes if decode(c.name) in names]
            if not types: continue
            need(set(types)==set(names) and not (w/"src.dex").exists(),"unexpected class partition")
            (w/"src.dex").write_bytes(data)
            run("java","-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes",
                ",".join("L"+x+";" for x in names),w/"src.dex","-o",w/"before")
    read=lambda x:(w/"before/e/e/a"/(x+".smali")).read_text()
    v=read(V); nav=read(N)
    ordered(method(v,"queueRequest248"),"->cancel(","->pending:","->post(","->cancel(","->create:","->page:","->myLooper(","->getMainLooper(","->pending:","->showLoading311(")
    ordered(method(v,"dispatchInfo311"),"->loading:","->THREAD_POOL_EXECUTOR:","->execute(")
    if args.old:
        ordered(method(v,"install"),"->hideInfoLoading266(","->getParent(","->current(","->showVideo(")
    else:
        ordered(method(v,"install"),"->getParent(","->current(","->showVideo(","->hideInfoLoading266(")
        ordered(method(v,"loadInfo"),"->showLoading311(","->dispatchInfo311(","->prune248(","->current(")
        ordered(method(v,"showLoading311"),"->pending:","->current(","->page:","InfoPending312;->show(","->infoLoading266:","SelectionSurface263;->refresh(")
        ordered(method(v,"hideInfoLoading266"),"->infoLoading266:","->infoLoading266:","->release(","SelectionSurface263;->refresh(")
        ordered(method(v,"pendingInfo312"),"->of(","->pending:","->current(","->visible312(")
    ordered(method(v,"cancel"),"->hideInfoLoading266(","->removeCallbacks(","->cancelFetch248(")
    ordered(method(v,"failed"),"->pending:","->cancel(")
    (src/"task.smali").write_text(read(V+"$3"))
    actual="".join(method(v,k) for k in ["reusable248","loadInfo","showLoading311"]+["access$"+str(i) for i in range(18,26)])
    def spy(sig,call,tail="return-void"):
        return stub("private "+sig,"invoke-static "+call+"\n"+tail)
    probe="Le/e/a/Probe;"
    actual+=spy("prune248()V","{}, "+probe+"->prune()V")
    actual+=spy("dispatchInfo311("+R+")V","{p0}, "+probe+"->dispatch("+C+")V")
    actual+=spy("static showInfoLoading266("+A+")"+W,"{}, "+probe+"->show()"+W,"move-result-object v0\nreturn-object v0")
    actual+=spy("current("+R+")Z","{p0,p1}, "+probe+"->current("+C+R+")Z","move-result v0\nreturn v0")
    for sig,key in [("discard("+R+")V","discard"),("install("+R+"Landroid/os/Bundle;)V","install"),("failed("+R+"Ljava/lang/Throwable;)V","failed")]:
        actual+=spy(sig,"{}, "+probe+"->"+key+"()V")
    H="Le/e/a/MultiTabs227$Host;"
    CA="Le/e/a/VideoTabContentArea248;"
    if not args.old:
        actual+=method(v,"hideInfoLoading266")+method(v,"pendingInfo312")
        actual+=spy("static of("+A+"Z)"+C,"{}, "+probe+"->host()"+C,"move-result-object v0\nreturn-object v0")
        actual+=spy("static removeInfoLoading266("+W+")V","{}, "+probe+"->remove()V")
    fake(src,"e/e/a/"+V,["parked:Ljava/util/LinkedHashMap;","pending:"+R,"infoLoading266:"+W,"owner:"+A,"postedRequest248:Ljava/lang/Runnable;","host:"+H,"area:"+CA],actual)
    fake(src,"e/e/a/"+V+"$Request",["create:Z","selectionOnly:Z","page:I","id:Ljava/lang/String;","title:Ljava/lang/String;","tab:Le/e/a/SavedTabs227$Tab;","warm:"+P])
    fake(src,"e/e/a/"+V+"$Parked",["tab:Le/e/a/SavedTabs227$Tab;","entry:Le/e/a/VideoTabHistory248$Entry;"])
    fake(src,"e/e/a/SavedTabs227$Tab",["id:Ljava/lang/String;"])
    fake(src,"e/e/a/VideoTabHistory248$Entry",["page:I","videoId:Ljava/lang/String;"])
    fake(src,"e/e/a/MultiTabs227$Host",["body:"+W,"bar:"+W])
    fake(src,"e/e/a/VideoTabContentArea248",["slot:Landroid/view/ViewGroup;"],stub("public slot()Landroid/view/ViewGroup;","iget-object v0,p0,"+CA+"->slot:Landroid/view/ViewGroup;\nreturn-object v0"))
    fake(src,"android/app/Activity",[])
    fake(src,"android/os/Bundle",[])
    fake(src,"android/view/View",[],stub("public isShown()Z","const/4 v0,0x1\nreturn v0"))
    def sub(name,base,extra):
        (src/(name.replace("/",".")+".smali")).write_text(".class public L"+name+";\n.super L"+base+";\n"+stub("public constructor <init>()V","invoke-direct {p0}, L"+base+";-><init>()V\nreturn-void")+extra)
    sub("android/view/ViewGroup","android/view/View","")
    sub("e/e/a/InfoPending312","android/view/View",stub("public static show("+A+W+W+"Ljava/lang/String;Ljava/lang/String;)"+W,"invoke-static {p1,p2}, "+probe+"->surface("+W+W+")"+W+"\nmove-result-object v0\nreturn-object v0")+stub("public visible312()Z","invoke-static {}, "+probe+"->visible()Z\nmove-result v0\nreturn v0")+stub("public release()V","invoke-static {}, "+probe+"->release()V\nreturn-void"))
    fake(src,"e/e/a/SelectionSurface263",[],stub("public static refresh("+W+")V","invoke-static {}, "+probe+"->dirty()V\nreturn-void"))
    run("java","-cp",cp,"com.android.tools.smali.smali.Main","a","-a","28","-j","1",src,"-o",w/"test.dex")
    for c in DexFile((w/"test.dex").read_bytes()).classes:
        c.parseData(); p=out/(decode(c.name)+".class");p.parent.mkdir(parents=True,exist_ok=True)
        p.write_bytes(writeclass.toClassFile(c,options.NONE))
    run("java","-jar",args.cache/"deps/ecj.jar","-8","-nowarn","-proc:none","-cp",out,"-d",out,Path(__file__).with_name("Probe.java"))
    run("java","-Xverify:all","-cp",out,"e.e.a.Probe",*["old"] if args.old else [])
