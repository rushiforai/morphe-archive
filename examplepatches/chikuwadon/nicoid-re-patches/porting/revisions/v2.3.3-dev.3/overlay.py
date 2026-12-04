#!/usr/bin/env python3
import copy, importlib.util, json, re, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
from menu_resources import update, attr_ids
from like_hook import add_like_feedback
root=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(root/"v2.3.3-dev.2"))
spec=importlib.util.spec_from_file_location("previous",root/"v2.3.3-dev.2/overlay.py")
p=importlib.util.module_from_spec(spec);spec.loader.exec_module(p)
m=p.m;prev=p.prev;OWNER=p.OWNER
BASE="0b39f059ab233e22d2792022a57ae28209f65106a33507e57cbdf0a55a6f6907"
OLD="2.3.3-dev.2";NEW="2.3.3-dev.3";DONOR="Le/e/a/Polish233;"
SIGS={"popupColor233(Landroid/content/Context;)I","time233(Landroid/content/Context;I)I","round233(Landroid/view/View;II)Landroid/graphics/drawable/GradientDrawable;","menu233(Landroid/widget/PopupWindow;)V","indicator233(Landroid/view/View;I)V","thumbnail233(Landroid/widget/ImageView;Landroid/graphics/Bitmap;)V","like233(Landroid/view/View;)V","popupDrawable233(Landroid/content/Context;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;","spinner233(Landroid/widget/Spinner;Landroid/graphics/drawable/Drawable;)V","suggestion233(Landroid/widget/AutoCompleteTextView;Landroid/graphics/drawable/Drawable;)V","seekThumb233(Landroid/widget/SeekBar;Landroid/graphics/drawable/Drawable;)V"}
def call_replace(raw,method_prefix,callee,hook,n=1):
    pattern=re.compile(r"(?m)^([ \t]+)invoke-virtual(/range)? (\{[^}]+\}), "+re.escape(callee)+r"$")
    count=0
    for sig,body in prev.methods(raw).items():
        if not sig.startswith(method_prefix):continue
        def repl(match):
            nonlocal count
            count+=1
            return match[1]+"invoke-static"+(match[2] or "")+" "+match[3]+", "+OWNER+"->"+hook
        changed=pattern.sub(repl,body)
        raw=raw.replace(body,changed,1)
    m.require(count==n,"Unexpected call inventory "+method_prefix+" "+callee+": "+str(count))
    return raw
def changes(old,donor):
    dm=prev.methods(donor);m.require(set(dm)==SIGS|{"<init>()V"},"Unexpected donor inventory")
    m.require(not re.search(r"(?m)^\.field ",donor),"Unexpected donor fields")
    new={OWNER:old[OWNER][1]}
    for sig in sorted(SIGS):
        m.require(sig not in prev.methods(new[OWNER]),"Existing motion method")
        new[OWNER]=new[OWNER].rstrip()+"\n\n"+dm[sig].replace(DONOR,OWNER)
    # Existing dev.2 popup hook retains its row feedback; add the rounded surface
    # before existing transition selection. It is safe to call this once before show.
    sig="popup233(Landroid/widget/PopupWindow;)V"
    body=prev.methods(new[OWNER])[sig]
    # Run the new method on entry; both methods validate null, attachment/show state.
    marker=re.search(r"(?m)^    \.(?:registers|locals) \d+$",body)
    m.require(marker is not None,"Missing popup register declaration")
    new[OWNER]=new[OWNER].replace(body,body[:marker.end()]+"\n\n    invoke-static/range {p0 .. p0}, "+OWNER+"->menu233(Landroid/widget/PopupWindow;)V"+body[marker.end():],1)
    area="Le/e/a/TapRegionSettings141$Editor;"
    new[area],_=p.hook_calls(old[area][1],lambda s:s.startswith("showAreas("),"Landroid/widget/PopupWindow;->showAsDropDown(","popup233(Landroid/widget/PopupWindow;)V",1,1)
    for name,method in [("Le/e/a/MultiTabs227$Host;","refreshSelected("),("Le/e/a/Ui110$Tabs;","select("),("Le/e/a/PlayerButtonTabs221;","tabState(")]:
        new[name]=call_replace(old[name][1],method,"Landroid/view/View;->setBackgroundColor(I)V","indicator233(Landroid/view/View;I)V")
    for name,method in [("Le/e/a/ShortImages$Job;","lambda$0$e-e-a-ShortImages$Job("),("Le/e/a/NicoliveBrowser;","lambda$9$e-e-a-NicoliveBrowser(")]:
        new[name]=call_replace(old[name][1],method,"Landroid/widget/ImageView;->setImageBitmap(Landroid/graphics/Bitmap;)V","thumbnail233(Landroid/widget/ImageView;Landroid/graphics/Bitmap;)V")
    name="Le/e/a/Ui110;";raw=old[name][1];sig="like(Landroid/widget/Button;Z)V";body=prev.methods(raw)[sig]
    new[name]=raw.replace(body,add_like_feedback(body),1)
    for name,method,callee,hook in [
        ("Le/e/a/ThemeChoice;","spinner(","Landroid/widget/Spinner;->setPopupBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V","spinner233(Landroid/widget/Spinner;Landroid/graphics/drawable/Drawable;)V"),
        ("Le/e/a/SearchSuggestions$Candidates;","<init>(","Landroid/widget/AutoCompleteTextView;->setDropDownBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V","suggestion233(Landroid/widget/AutoCompleteTextView;Landroid/graphics/drawable/Drawable;)V"),
        ("Le/e/a/Media3ControlStyle;","apply(","Landroid/widget/SeekBar;->setThumb(Landroid/graphics/drawable/Drawable;)V","seekThumb233(Landroid/widget/SeekBar;Landroid/graphics/drawable/Drawable;)V")]:
        new[name]=call_replace(old[name][1],method,callee,hook)
    # Typed bridge keeps the exact existing SwipeRefreshLayout call and ABI.
    bridge=Path(__file__).with_name("refresh233.smali").read_text(encoding="utf-8")
    m.require(set(prev.methods(bridge))=={"refreshColor233(Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;I)V"},"Invalid refresh bridge")
    new[OWNER]=new[OWNER].rstrip()+"\n\n"+bridge
    for name in ("Le/e/a/FeedRefresh209;","Le/e/a/SearchSwipe;"):
        new[name]=call_replace(old[name][1],"<init>(","Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->setProgressBackgroundColorSchemeColor(I)V","refreshColor233(Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;I)V")
    return new
def build(base,donor,tools,android,out,report):
    m.require(m.sha(base.read_bytes())==BASE,"Not exact verified dev.2")
    cp=":".join(str(f) for f in sorted(tools.rglob("*.jar")));m.require(cp,"Missing pinned tools")
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as a:
        w=Path(tmp);names=a.namelist()
        m.require(a.testzip() is None and len(names)==len(set(names))==87,"Invalid baseline MPP")
        old=m.disassemble(a.read(prev.HELPERS),w/"before",cp)
        compiled=m.disassemble(donor.read_bytes(),w/"donor",cp);m.require(set(compiled)=={DONOR},"Unexpected compiled classes")
        new=changes(old,compiled[DONOR][1])
        m.require(len(old)==8908 and not set(new)&m.dex_inventory(a.read("nicoid/method-delta.dex"))["names"],"Helper inventory/override")
        for name,raw in new.items():old[name][0].write_text(raw,encoding="utf-8")
        for name in prev.VERSIONS:
            path,raw=old[name];m.require(OLD in raw,"Missing version marker");path.write_text(raw.replace(OLD,NEW),encoding="utf-8")
        dest=w/"candidate.dex"
        subprocess.run(["java","-Xmx1300m","-cp",cp,"org.jf.smali.Main","assemble","-j","1","-a","28","-o",str(dest),str(w/"before")],check=True,timeout=150)
        emitted=m.disassemble(dest.read_bytes(),w/"after",cp);m.require(old.keys()==emitted.keys(),"Helper class inventory")
        relocations=[]
        for name,(_,actual) in sorted(emitted.items()):
            want=new[name] if name in new else old[name][1].replace(OLD,NEW) if name in prev.VERSIONS else old[name][1]
            if prev.norm(want)!=prev.norm(actual):p.compare_class(want,actual,name,relocations)
        resources,resource_report=update(a.read("nicoid/resources.zip"),attr_ids(android))
        manifest=a.read(prev.MANIFEST);needle=("Version: "+OLD+"\r\n").encode();m.require(manifest.count(needle)==1,"Manifest version")
        updates={prev.HELPERS:dest.read_bytes(),"nicoid/resources.zip":resources,prev.MANIFEST:manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            m.require(b.testzip() is None and b.namelist()==names,"Candidate ZIP inventory")
            for name in names:m.require(b.read(name)==updates.get(name,a.read(name)),"Unexpected MPP member "+name)
        result={"base_sha256":BASE,"candidate_sha256":m.sha(out.read_bytes()),"bytes":out.stat().st_size,"classes":len(old),"changed_classes":sorted(new),"unchanged_members":len(names)-3,"encoding_equivalent":relocations,"resources":resource_report,"device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n");print("PASS dev.3 overlay",json.dumps(result),flush=True)
if __name__=="__main__":build(*map(Path,sys.argv[1:]))
