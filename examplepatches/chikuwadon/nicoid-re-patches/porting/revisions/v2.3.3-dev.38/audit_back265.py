"""Conservative effective Back declarations from reviewed stock and actual MPP.

No stock APK or executable content is embedded. Method-delta overrides replace
individual signatures, not whole stock classes (NicoidModPatch.kt).
"""
import json,sys
from pathlib import Path
from io import BytesIO
from zipfile import ZipFile
from hashlib import sha256

ROOT=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(ROOT/".github/scripts"))
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.25"))
from audit_predictive_back import Dex
import back252 as ax

STOCK_APK="17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce"
STOCK_DEX="0424f25b75e2857b7db7318aa268da57c85454a42ecbe67f113743d117af6cff"
PREFIX="com.sauzask.nicoid."
APP="Lcom/sauzask/nicoid/"
COMPAT="Landroidx/appcompat/app/AppCompatActivity;"
ACTIVITY="Landroid/app/Activity;"
PREF="Landroid/preference/PreferenceActivity;"
COMMON=APP+"NicoidActivity;"
KEY="onKeyDown(ILandroid/view/KeyEvent;)Z"
LONG="onKeyLongPress(ILandroid/view/KeyEvent;)Z"
DISPATCH="dispatchKeyEvent(Landroid/view/KeyEvent;)Z"
SCOPE={PREFIX+x for x in ("NicoidSetting","NicoidLogger","NicoidTopActivity")}
def desc(name):
    return "L"+name.replace(".","/")+";"
def own(parent,*hooks):
    return {"super":parent,"hooks":set(hooks)}
# Stock metadata extracted from the supplied, hash-pinned 6.49 APK.
STOCK={
    COMMON:own(COMPAT,KEY,LONG),
    APP+"NicoidVideoActivity;":own(COMPAT,KEY,LONG),
    APP+"intent/NicoidVideoActivityIntent;":own(APP+"NicoidVideoActivity;"),
    APP+"NicoidVideoInfoActivity;":own(COMMON),
    APP+"intent/NicoidVideoInfoActivityIntent;":own(APP+"NicoidVideoInfoActivity;"),
    APP+"NicoidPopupViewActivity;":own(ACTIVITY),
    APP+"intent/NicoidPopupViewActivityIntent;":own(APP+"NicoidPopupViewActivity;"),
    APP+"intent/NicoidIntentSelect;":own(ACTIVITY),
    APP+"intent/NicoidTextShareIntentActivity;":own(ACTIVITY),
    APP+"NicoidTopActivity;":own(COMPAT,KEY),
    APP+"NicoidVideoListActivity;":own(COMMON,DISPATCH),
    APP+"NicoidMylistGroupActivity;":own(COMMON),
    APP+"NicoidRankingActivity;":own(COMMON),
    APP+"NicoidNicorepoActivity;":own(COMMON),
    APP+"NicoidCacheManagerActivity;":own(COMMON,DISPATCH),
    APP+"NicoidFavUserActivity;":own(COMMON),
    APP+"NicoidUserVideoListActivity;":own(COMMON),
    APP+"NicoidSetting;":own(PREF),
    APP+"NicoidDownloadCacheCancel;":own(ACTIVITY),
    APP+"NicoidActivityFinish;":own(ACTIVITY),
    APP+"NicoidLogger;":own(ACTIVITY),
    APP+"NicoidChromecastReceiverSelect;":own(COMMON),
    APP+"NicoidInAppBillingActivity;":own(COMMON),
    APP+"NicoidPopupViewLockActivity;":own(ACTIVITY),
}
def require(ok,msg):
    if not ok:raise ValueError(msg)

def app_rows(data):
    return {k:own(v["super"],*(h["name"]+h["signature"] for h in v["hooks"]))
            for k,v in Dex(data).classes() if k.startswith(APP)}

def effective(stock,helpers,delta):
    # A helper may introduce a new Activity; an unexpected duplicate is
    # ambiguous for this audit and cannot be silently treated as a replacement.
    rows={k:own(v["super"],*v["hooks"]) for k,v in stock.items()}
    for k,v in helpers.items():
        require(k not in rows,"Helper/stock collision: "+k)
        rows[k]=own(v["super"],*v["hooks"])
    for k,v in delta.items():
        if k in rows:
            require(rows[k]["super"]==v["super"],"Delta superclass mismatch: "+k)
            rows[k]["hooks"].update(v["hooks"])
        else:
            # Unknown stock classes are not inferred safe from a partial delta.
            rows[k]=own(v["super"],*v["hooks"])
    return rows

def chain(rows,start):
    lineage=[];seen=set();hooks={}
    while start in rows:
        require(start not in seen,"Superclass cycle: "+start)
        seen.add(start);lineage.append(start)
        row=rows[start]
        if row["hooks"]:hooks[start]=sorted(row["hooks"])
        start=row["super"]
    return lineage,start,hooks

def manifest_activities(data):
    parts=ax.chunks(data)
    names,_,_=ax.strings(next(b for t,b in parts if t==1))
    require(names.count(ax.ATTR)==names.count(ax.ANDROID)==1,"Missing Back attribute")
    i=names.index(ax.ATTR);ns=names.index(ax.ANDROID)
    ids=next(b for t,b in parts if t==0x180)
    require(len(ids)>=8+4*(i+1) and ax.u32(ids,8+4*i)==ax.ATTR_ID,"Wrong framework ID")
    opt=(ns,i,0xffffffff,8,0,0x12,0xffffffff)
    found={};enabled=set()
    for t,b in parts:
        if t!=0x102:continue
        tag,attrs,_=ax.element(b,names)
        flags=[a for a in attrs if a[1]==i]
        require(not flags or (tag=="activity" and flags==[opt]),"Unexpected Back attribute")
        if tag not in ("activity","activity-alias"):continue
        name=next((names[a[6]] for a in attrs if names[a[1]]=="name" and a[5]==3),None)
        require(name is not None,"Unnamed activity")
        if name.startswith("."):name=PREFIX[:-1]+name
        require(name not in found,"Duplicate activity: "+name)
        found[name]=tag
        if flags:enabled.add(name)
    require(enabled==SCOPE,"Unexpected Back scope: "+str(sorted(enabled)))
    return found,enabled

def classify(name,lineage,hooks,rows,enabled,tag):
    signatures={h for values in hooks.values() for h in values}
    if name in enabled:
        require(name in SCOPE and tag=="activity","Unreviewed opt-in")
        if name==PREFIX+"NicoidTopActivity":
            require(signatures=={KEY} and len(lineage)==1 and rows[lineage[0]]["super"]==COMPAT,
                    "Top key behavior drift")
        else:
            require(not signatures and len(lineage)==1 and rows[lineage[0]]["super"] in (ACTIVITY,PREF),
                    "Settings/logger Back behavior drift")
        return "reviewed-opt-in"
    if LONG in signatures:return "preserve-legacy-long-press"
    if signatures:return "custom-key-or-back-review"
    if not lineage or tag=="activity-alias":return "unresolved"
    return "lifecycle-review-required"

def audit(z):
    with ZipFile(BytesIO(z.read("nicoid/resources.zip"))) as resources:
        names,enabled=manifest_activities(resources.read("AndroidManifest.xml"))
    helper=app_rows(z.read("nicoid/helpers.mpe"))
    delta=app_rows(z.read("nicoid/method-delta.dex"))
    rows=effective(STOCK,helper,delta)
    report={}
    for name,tag in sorted(names.items()):
        lineage,external,hooks=chain(rows,desc(name))
        report[name]={"opt_in":name in enabled,"lineage":lineage,"external_super":external,
                      "effective_app_hooks":hooks,
                      "decision":classify(name,lineage,hooks,rows,enabled,tag)}
    return {"stock_apk_sha256":STOCK_APK,"stock_dex_sha256":STOCK_DEX,
            "stock_app_activity_count":len(STOCK)-1,"enabled_activities":sorted(enabled),
            "activities":report,"limitations":["Static app declarations only; AndroidX/framework callback behavior requires device verification",
            "Stock snapshot is pinned to 6.49; new stock APK requires re-extraction",
            "Other patch-time instruction edits and dynamic registrations are not inferred",
            "No expansion while legacy Back long press is required"]}

def verify_stock(path):
    require(sha256(path.read_bytes()).hexdigest()==STOCK_APK,"Unexpected stock APK")
    with ZipFile(path) as z:
        data=z.read("classes.dex")
        require(sha256(data).hexdigest()==STOCK_DEX,"Unexpected stock DEX")
        entries=app_rows(data)
        for k,v in STOCK.items():
            require(entries.get(k)==v,"Stock snapshot mismatch: "+k)
    print("PASS stock activity and shared hook snapshot")

if __name__=="__main__":
    if len(sys.argv)==3 and sys.argv[1]=="--stock":
        verify_stock(Path(sys.argv[2]))
    else:
        with ZipFile(sys.argv[1]) as z:result=audit(z)
        Path(sys.argv[2]).write_text(json.dumps(result,indent=2)+"\n")
        print("PASS effective Back inventory:",len(result["activities"]),"manifest entries")
