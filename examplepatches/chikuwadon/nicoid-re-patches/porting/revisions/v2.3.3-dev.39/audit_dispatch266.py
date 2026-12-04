"""Inspect actual shipped AndroidX class declarations and DEX method references.

Method IDs are references, not proof of invocation or callback registration.
The independent effective app Back inventory remains enforced.
"""
import sys,json
from pathlib import Path
from zipfile import ZipFile
from struct import unpack_from
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.38"))
from audit_back265 import Dex,audit,require

DISPATCHER="Landroidx/activity/OnBackPressedDispatcher;"
CALLBACK="Landroidx/activity/OnBackPressedCallback;"
COMPONENT="Landroidx/activity/ComponentActivity;"
COMPAT="Landroidx/appcompat/app/AppCompatActivity;"
PLATFORM="Landroid/window/OnBackInvokedDispatcher;"
ANIMATION="Landroid/window/OnBackAnimationCallback;"
TRACKED={DISPATCHER,CALLBACK,COMPONENT,COMPAT,PLATFORM,ANIMATION}
HOOK_NAMES={"getOnBackPressedDispatcher","getOnBackInvokedDispatcher","onBackPressed",
            "addCallback","setOnBackInvokedDispatcher","registerOnBackInvokedCallback",
            "unregisterOnBackInvokedCallback","handleOnBackPressed","handleOnBackStarted",
            "handleOnBackProgressed","handleOnBackCancelled"}

def inspect(data):
    dex=Dex(data)
    classes=dict(dex.classes())
    declarations={}
    for owner in sorted(TRACKED & classes.keys()):
        declarations[owner]=classes[owner]
    refs=set()
    for i in range(dex.nm):
        cls,_,name=unpack_from("<HHI",data,dex.mo+8*i)
        owner=dex.typ(cls)
        method=dex.string(name)
        # Include obfuscated method names on the known dispatcher/callback
        # types; never conclude absence of support from name obfuscation.
        if owner in TRACKED or (method in HOOK_NAMES and owner.startswith(("Landroidx/","Landroid/window/","Lcom/sauzask/nicoid/"))):
            refs.add("".join(dex.method(i)[:1])+"->"+method+dex.method(i)[2])
    return {"declared_classes":declarations,"method_references":sorted(refs)}

def summarize(payloads):
    declared={k for v in payloads.values() for k in v["declared_classes"]}
    refs={r for v in payloads.values() for r in v["method_references"]}
    return {"component_activity_declared":COMPONENT in declared,
            "dispatcher_declared":DISPATCHER in declared,
            "callback_declared":CALLBACK in declared,
            "platform_dispatcher_referenced":any(r.startswith(PLATFORM+"->") for r in refs),
            "platform_animation_callback_referenced":any(r.startswith(ANIMATION+"->") for r in refs),
            "migration_proven":False}

def report(bundle):
    effective=audit(bundle)
    payloads={p:inspect(bundle.read(p)) for p in ("nicoid/helpers.mpe","nicoid/method-delta.dex")}
    return {"effective_app_back":effective,"androidx_summary":summarize(payloads),
            "payloads":payloads,"limitations":["Method-reference inventory, not invocation/registration proof",
            "Obfuscated class names and stock-only AndroidX classes can be absent from the staged MPP",
            "No conclusion of runtime migration from the presence or absence of these symbols",
            "Legacy long-press and existing three-screen scope retained"]}
if __name__=="__main__":
    with ZipFile(sys.argv[1]) as z: result=report(z)
    Path(sys.argv[2]).write_text(json.dumps(result,indent=2)+"\n")
    print("AndroidX Back inventory:",json.dumps(result["androidx_summary"],sort_keys=True))
