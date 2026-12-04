"""Record actual delivered Back overrides, and verify unchanged legacy scope."""
import json,sys
from pathlib import Path
from zipfile import ZipFile
from io import BytesIO
root=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(root/".github/scripts"))
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.25"))
from audit_predictive_back import Dex
import back252 as ax

def require(ok,msg):
    if not ok:raise ValueError(msg)

def inspect(z):
    with ZipFile(BytesIO(z.read("nicoid/resources.zip"))) as res:
        manifest=res.read("AndroidManifest.xml")
    chunks=ax.chunks(manifest)
    names,_,_=ax.strings(next(b for t,b in chunks if t==1))
    enabled=[]
    for t,b in chunks:
        if t!=0x102:continue
        tag,attrs,_=ax.element(b,names)
        back=[a for a in attrs if names[a[1]]==ax.ATTR]
        if not back:continue
        require(tag=="activity" and len(back)==1 and back[0][5]==0x12 and back[0][6]==0xffffffff,"Unexpected Back opt-in")
        name=next((names[a[6]] for a in attrs if names[a[1]]=="name" and a[5]==3),None)
        require(name is not None,"Unnamed opt-in")
        enabled.append(name)
    require(set(enabled)=={"com.sauzask.nicoid.NicoidSetting","com.sauzask.nicoid.NicoidLogger"} and len(enabled)==2,"Back scope drift")
    result={"enabled_activities":sorted(enabled),"delivered_app_hooks":{}}
    for member in ("nicoid/helpers.mpe","nicoid/method-delta.dex"):
        result["delivered_app_hooks"][member]={k:v for k,v in Dex(z.read(member)).classes() if k.startswith("Lcom/sauzask/nicoid/") and v["hooks"]}
    return result

def main():
    with ZipFile(sys.argv[1]) as base,ZipFile(sys.argv[2]) as candidate:
        for member in ("nicoid/resources.zip","nicoid/method-delta.dex"):
            require(base.read(member)==candidate.read(member),"Changed protected navigation payload "+member)
        before,after=inspect(base),inspect(candidate)
        require(before==after,"Back declaration drift")
    after["limitations"]=["Delivered patch payload only; stock-only methods and runtime dispatch need separate review","No expansion of Predictive Back"]
    Path(sys.argv[3]).write_text(json.dumps(after,indent=2)+"\n")
    print("PASS exact Back scope and unchanged delivered hook inventory")
if __name__=="__main__":main()
