#!/usr/bin/env python3
"""Bundle audited runtime improvements without changing class inventories."""
import copy,importlib.util,json,re,subprocess,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/".github/scripts"))
from verify_runtime_inventory import verify_bundle
TAB="Le/e/a/TabMotion241;"
UI="Le/e/a/FlatUi191;"
LOGIN="Lcom/sauzask/nicoid/ModernLoginActivity;"
TAB_DONOR="Le/e/a/BatchTab267;"
UI_DONOR="Le/e/a/BatchUi267;"
LOGIN_DONOR="Le/e/a/Login267;"
CHANGES={
 TAB:{"touch248(Landroid/app/Activity;Landroid/view/MotionEvent;)Landroid/widget/ListView;","onAnimationUpdate(Landroid/animation/ValueAnimator;)V"},
 UI:{"playerBackground236(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V","legacyButton(Landroid/widget/Button;)V","menu233(Landroid/widget/PopupWindow;)V"},
}
DONORS={TAB:TAB_DONOR,UI:UI_DONOR}
KEEP={
 TAB:{"touchNeedsScan261(IZZ)Z","verticalIntent249(FFF)Z","finish()V"},
 UI:{"restorePadding260(Landroid/view/View;ZIIII)V","restoreMinimum262(Landroid/view/View;II)V","ink237(Landroid/view/View;II)I","popupColor233(Landroid/content/Context;)I","time233(Landroid/content/Context;I)I","round233(Landroid/view/View;II)Landroid/graphics/drawable/GradientDrawable;","replaceBackground(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V"},
}
LOGIN_NEW={"onStart()V","onStop()V","invoke(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;"}
from back267 import patch_resources
root=Path(__file__).resolve().parents[1]
saved=sys.path[:]
try:
    sys.path.insert(0,str(root/"v2.3.3-dev.11"))
    spec=importlib.util.spec_from_file_location("base_overlay",root/"v2.3.3-dev.11/overlay.py")
    v11=importlib.util.module_from_spec(spec);spec.loader.exec_module(v11)
finally:sys.path[:]=saved
m=v11.m;prev=v11.prev;p=v11.p
spec=importlib.util.spec_from_file_location("startup250",root/"v2.3.3-dev.23/startup250.py")
st=importlib.util.module_from_spec(spec);spec.loader.exec_module(st)
spec=importlib.util.spec_from_file_location("prune_scope244",root/"v2.3.3-dev.17/prune_scope244.py")
scope=importlib.util.module_from_spec(spec);spec.loader.exec_module(scope)
BASE="65b5dde2e9e25c168d3e69ab5b02b84a7095eaf5138a1de13b321e529598e30b"
OLD="2.3.3-dev.39";NEW="2.3.3-dev.40"
def compare(want,actual,name,relocations):
    st.compare_meter(want,actual,name,relocations,prev.methods,v11.v10.normalized_debug_positions,p.compare_class)
def build(base,donor,tools,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact accepted dev.39")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned tools")

    with tempfile.TemporaryDirectory() as temp,ZipFile(base) as a:
        w=Path(temp);names=a.namelist();verify_bundle(a,OLD)
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp)
        m.require(len(old)==8909 and set(compiled)=={TAB_DONOR,UI_DONOR,LOGIN_DONOR},"Unexpected helper/donor inventory")
        changed={}
        for owner in (TAB,UI):
            donor=DONORS[owner]
            old_owner=old[owner][1];new_owner=compiled[donor][1].replace(donor,owner)
            old_methods=prev.methods(old_owner);new_methods=prev.methods(new_owner)
            m.require(set(new_methods)==CHANGES[owner]|KEEP[owner]|{"<init>()V"} and CHANGES[owner]|KEEP[owner]<=set(old_methods),"Unexpected method inventory "+owner)
            # The donor fields must already exist in the actual owner.
            field=lambda body:set(re.findall(r"(?m)^\.field [^\n]*?\b([A-Za-z0-9_]+):([^\s=]+)",body))
            m.require(field(new_owner)<=field(old_owner),"Unexpected donor field "+owner)
            expected=old_owner
            for sig in sorted(CHANGES[owner]):
                m.require(old_methods[sig].splitlines()[0]==new_methods[sig].splitlines()[0],"Method access changed "+sig)
                m.require(prev.norm(old_methods[sig])!=prev.norm(new_methods[sig]),"Missing intended change "+sig)
                if sig.startswith("legacyButton("):
                    m.require("Le/e/a/UiDialogs;->accent" in old_methods[sig] and "Le/e/a/FlatUi191;->replaceBackground" in old_methods[sig],"Legacy button path drift")
                expected=expected.replace(old_methods[sig],new_methods[sig],1)
            changed[owner]=expected
        # Keep the original login WebView history handler byte-for-byte.
        old_login=old[LOGIN][1];new_login=compiled[LOGIN_DONOR][1].replace(LOGIN_DONOR,LOGIN)
        lm=prev.methods(old_login);dm=prev.methods(new_login)
        m.require(".super Landroid/app/Activity;" in old_login and "onBackPressed()V" in lm and "Landroid/webkit/WebView;->canGoBack()Z" in lm["onBackPressed()V"] and "Landroid/webkit/WebView;->goBack()V" in lm["onBackPressed()V"],"Login history handler drift")
        m.require(not LOGIN_NEW&set(lm) and set(dm)==LOGIN_NEW|{"<init>()V"},"Unexpected login lifecycle")
        m.require("Ljava/lang/reflect/InvocationHandler;" not in old_login and "backRegistration267" not in old_login,"Existing login bridge")
        m.require(".implements Ljava/lang/reflect/InvocationHandler;" in new_login and ".field private backRegistration267:[Ljava/lang/Object;" in new_login,"Invalid login donor")
        # Match the disassembler section order; retain existing source and annotations.
        header_end=re.search(r"(?m)^\.source [^\n]+$",old_login)
        if header_end is None:header_end=re.search(r"(?m)^\.super [^\n]+$",old_login)
        m.require(header_end is not None,"Login class header")
        pos=header_end.end()
        expected=old_login[:pos]+"\n\n# interfaces\n.implements Ljava/lang/reflect/InvocationHandler;"+old_login[pos:]
        field=re.search(r"(?m)^\.field [^\n]+$",expected)
        m.require(field is not None,"Login browser field absent")
        # backRegistration267 sorts before browser in the DEX field table.
        pos=field.start()
        expected=expected[:pos]+".field private backRegistration267:[Ljava/lang/Object;\n\n"+expected[pos:]
        for sig in sorted(LOGIN_NEW):expected=expected.rstrip()+"\n\n"+dm[sig]
        changed[LOGIN]=expected
        m.require(not set(changed)&m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Helper overrides protected delta")
        for name in prev.VERSIONS:
            raw=old[name][1];m.require(OLD in raw,"Missing existing version");changed[name]=raw.replace(OLD,NEW)
        for name,raw in changed.items():old[name][0].write_text(raw,encoding="utf-8")
        dest=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"before")],check=True,timeout=150)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp)
        m.require(set(emitted)==set(old),"Class inventory changed")
        relocations=[]
        for name,(_,actual) in sorted(emitted.items()):
            want=changed.get(name,old[name][1])
            if prev.norm(want)!=prev.norm(actual):
                if name in changed:compare(want,actual,name,relocations)
                else:p.compare_class(want,actual,name,relocations)
        for owner,sigs in CHANGES.items():
            m.require(sigs<=set(prev.methods(emitted[owner][1])),"Missing updated methods "+owner)
        m.require(LOGIN_NEW<=set(prev.methods(emitted[LOGIN][1])),"Missing login bridge")
        m.require(prev.norm(prev.methods(emitted[LOGIN][1])["onBackPressed()V"])==prev.norm(prev.methods(old_login)["onBackPressed()V"]),"Login history handler changed")
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode()
        m.require(manifest.count(needle)==1,"Manifest version")
        updates={prev.HELPERS:dest.read_bytes(),"nicoid/resources.zip":patch_resources(a.read("nicoid/resources.zip")),prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            verify_bundle(b,NEW)
            m.require(b.testzip() is None and b.namelist()==names,"MPP inventory")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP member "+name)
        result={"version":NEW,"baseline_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,
                "classes":len(emitted),"changed_classes":sorted(changed),"unchanged_members":len(names)-len(updates),
                "encoding_equivalent":relocations,"changes":"login API33 bridge; tracked-only restore touch scans; detach animation cleanup; neutral legacy feedback and geometry","device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.40 bundled runtime improvements",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
