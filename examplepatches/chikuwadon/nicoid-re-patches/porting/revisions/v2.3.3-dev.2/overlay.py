#!/usr/bin/env python3
"""Cumulative dev.2 overlay; preserve the exact dev.1 ABI and non-UI content."""
import copy, difflib, importlib.util, json, re, subprocess, sys, tempfile
from encoding import canonical_method
from pathlib import Path
from zipfile import ZipFile
root=Path(__file__).resolve().parents[1]
spec=importlib.util.spec_from_file_location("prev",root/"v2.3.3-dev.1/overlay.py")
prev=importlib.util.module_from_spec(spec);spec.loader.exec_module(prev)
m=prev.m
BASE="d28123674b55125bd8f6a0467d5bc02db5376d00f6d0fa224862001794dc1742"
OLD="2.3.3-dev.1"
NEW="2.3.3-dev.2"
OWNER="Le/e/a/FlatUi191;"
DONOR="Le/e/a/Motion233;"
UI="Le/e/a/UiDialogs;"
THEME="Le/e/a/ThemeChoice;"
SWIPE="Le/e/a/Ui110$Swipe;"
LIST="Le/e/a/ListActions;"
PAGE="Le/e/a/LocalPlaylists$Page;"
METHODS={"duration233(FI)I","scaleColor233(I)I","scale233(Landroid/content/Context;)F",
         "hasMedia233(Landroid/view/View;)Z","dialog233(Landroid/app/Dialog;)V",
         "button233(Landroid/widget/Button;)V","popupRows233(Landroid/view/View;)V",
         "popup233(Landroid/widget/PopupWindow;)V","tab233(Landroid/view/ViewPropertyAnimator;)V"}
VERSIONS=prev.VERSIONS

def wrap(raw,sig,renamed,hook):
    methods=prev.methods(raw);m.require(sig in methods and renamed not in methods,"Missing wrapper target "+sig)
    body=methods[sig];head=body.splitlines()[0]
    m.require(head in (".method public static "+sig,".method static "+sig),"Unexpected static ABI "+head)
    m.require(".annotation " not in body and "->"+sig not in body,"Unexpected annotation or recursion "+sig)
    name=prev.m.CLASS.search(raw)[2]
    original=body.replace(head,".method private static "+renamed,1)
    wrapper=head+"\n    .registers 1\n\n    invoke-static {p0}, "+name+"->"+renamed+"\n\n    invoke-static {p0}, "+OWNER+"->"+hook+"\n\n    return-void\n.end method\n"
    return raw.replace(body,original,1).rstrip()+"\n\n"+wrapper

def hook_calls(raw,method_pred,callee,hook,min_count,max_count):
    pattern=re.compile(r"(?m)^([ \t]+)invoke-virtual(?:/range)? \{([vp]\d+)(?:[^}]+)?\}, "+re.escape(callee)+r"[^\n]*$")
    count=0
    for sig,body in prev.methods(raw).items():
        if not method_pred(sig):continue
        def insert(match):
            nonlocal count
            count+=1;reg=match.group(2)
            return match.group(1)+"invoke-static/range {"+reg+" .. "+reg+"}, "+OWNER+"->"+hook+"\n\n"+match.group(0)
        result=pattern.sub(insert,body)
        if result!=body:raw=raw.replace(body,result,1)
    m.require(min_count<=count<=max_count,"Unexpected call-site inventory: "+callee+" = "+str(count))
    return raw,count

def compare_class(expected,actual,name,relocations):
    a,b=prev.methods(expected),prev.methods(actual)
    m.require(a.keys()==b.keys(),"Method inventory differs: "+name)
    def header(raw):
        return "\n".join(l for l in prev.class_header(raw).splitlines() if not l.startswith("# "))
    m.require(header(expected)==header(actual),"Class header differs: "+name)
    for sig in a:
        if prev.norm(a[sig])==prev.norm(b[sig]):
            continue
        left,right=canonical_method(a[sig]),canonical_method(b[sig])
        if left!=right:
            diff=list(difflib.unified_diff(left.splitlines(),right.splitlines(),fromfile="expected",tofile="emitted",n=3))
            print("Unexpected canonical method difference: "+name+"->"+sig+"\n"+"\n".join(diff[:100]),flush=True)
            raise ValueError("Unexpected method change: "+name+"->"+sig)
        relocations.append(name+"->"+sig)


def changes(old,donor):
    dm=prev.methods(donor)
    m.require(set(dm)==METHODS|{"<init>()V"},"Unexpected motion donor method set")
    m.require(not re.search(r"(?m)^\.field ",donor),"Donor must not have fields")
    new={}
    new[OWNER]=wrap(old[OWNER][1],"window(Landroid/app/Dialog;)V","window233Base(Landroid/app/Dialog;)V","dialog233(Landroid/app/Dialog;)V")
    for sig in sorted(METHODS):
        m.require(sig not in prev.methods(new[OWNER]),"Motion method collision")
        new[OWNER]=new[OWNER].rstrip()+"\n\n"+dm[sig].replace(DONOR,OWNER)
    new[UI]=wrap(old[UI][1],"secondaryButton(Landroid/widget/Button;)V","secondaryButton233Base(Landroid/widget/Button;)V","button233(Landroid/widget/Button;)V")
    new[THEME]=wrap(old[THEME][1],"button(Landroid/widget/Button;)V","button233Base(Landroid/widget/Button;)V","button233(Landroid/widget/Button;)V")
    new[LIST],hold=hook_calls(old[LIST][1],lambda s:s.startswith("heldPopup("),
         "Landroid/widget/PopupWindow;->showAtLocation(","popup233(Landroid/widget/PopupWindow;)V",1,1)
    new[PAGE],menu=hook_calls(old[PAGE][1],lambda s:s.startswith("createMenu("),
         "Landroid/widget/PopupWindow;->showAtLocation(","popup233(Landroid/widget/PopupWindow;)V",1,1)
    new[SWIPE],tabs=hook_calls(old[SWIPE][1],lambda s:True,
         "Landroid/view/ViewPropertyAnimator;->setDuration(J)","tab233(Landroid/view/ViewPropertyAnimator;)V",2,4)
    return new,{"held_menu":hold,"playlist_menu":menu,"custom_tab_animation":tabs}

def build(base,donor,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not the exact device-reviewed dev.1")
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned smali tools")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline MPP")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        targets={OWNER,UI,THEME,SWIPE,LIST,PAGE}
        m.require(len(old)==8908 and (targets|VERSIONS)<=old.keys(),"Unexpected helper inventory")
        delta=m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"]
        m.require(not targets&delta,"A motion target is overridden by method delta")
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(set(compiled)=={DONOR},"Motion donor contains unexpected classes")
        new,hooks=changes(old,compiled[DONOR][1])
        for name,raw in new.items():old[name][0].write_text(raw,encoding="utf-8")
        for name in VERSIONS:
            path,raw=old[name];m.require(OLD in raw,"Missing version marker")
            path.write_text(raw.replace(OLD,NEW),encoding="utf-8")
        dest=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28",
                        "-o",str(dest),str(w/"before")],check=True)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp)
        m.require(old.keys()==emitted.keys(),"Helper inventory changed")
        relocations=[]
        for name,(_,actual) in sorted(emitted.items()):
            expected=new[name] if name in new else old[name][1].replace(OLD,NEW) if name in VERSIONS else old[name][1]
            if name in new or prev.norm(expected)!=prev.norm(actual):
                compare_class(expected,actual,name,relocations)
        print("PASS encoding-equivalent methods:",json.dumps(relocations),flush=True)
        manifest=a.read(prev.MANIFEST);old_version=("Version: "+OLD+"\r\n").encode()
        m.require(manifest.count(old_version)==1,"Unexpected manifest")
        updates={prev.HELPERS:dest.read_bytes(),prev.MANIFEST:manifest.replace(old_version,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():
                z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==names,"Archive inventory changed")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unrelated MPP member changed: "+name)
        data={"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"candidate_bytes":out.stat().st_size,
              "helper_classes":len(old),"identical_members":len(names)-2,"runtime_classes":sorted(new),
              "hook_counts":hooks,"encoding_equivalent_methods":relocations,"checkboxes_unchanged":True,"device_verified":False}
    report.write_text(json.dumps(data,indent=2)+"\n",encoding="utf-8")
    print("PASS cumulative dev.2 motion overlay:",json.dumps(data),flush=True)
if __name__=="__main__":
    if len(sys.argv)!=6:raise SystemExit("Usage: overlay.py BASE DONOR_DEX TOOLS CANDIDATE REPORT")
    build(*map(Path,sys.argv[1:]))
