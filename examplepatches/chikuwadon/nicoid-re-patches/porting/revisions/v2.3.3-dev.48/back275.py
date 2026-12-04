"""Enable live Back after adding lifecycle-scoped callback; preserve other activity scopes."""
import copy,struct,sys
from hashlib import sha256
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.25"))
import back252 as b
require=b.require
MANIFEST="f9fd559f1db79317e88a185e5309fb08ca3368fba8951c353def40e471640968"
RESOURCE="16a719d140596eddfbf1b94d1dda320d224ae7ca1bbeb0c12f4af7df65e52145"
PREFIX="com.sauzask.nicoid."
OLD={PREFIX+"NicoidTopActivity",PREFIX+"NicoidLogger",PREFIX+"ModernLoginActivity",PREFIX+"NicoidSetting"}
OLD |= {PREFIX+n for n in ("NicoidPopupViewActivity","intent.NicoidPopupViewActivityIntent","intent.NicoidIntentSelect","intent.NicoidTextShareIntentActivity","NicoidDownloadCacheCancel","NicoidActivityFinish","NicoidPopupViewLockActivity")}
ADDED={"e.e.a.NicoliveActivity","e.e.a.StartupRouter"}
def patch_manifest(data):
    require(sha256(data).hexdigest()==MANIFEST,"Wrong reviewed dev.47 manifest")
    original=b.chunks(data)
    names,_,_=b.strings(next(x for t,x in original if t==1))
    i=names.index(b.ATTR);ns=names.index(b.ANDROID)
    ids=next(x for t,x in original if t==0x180)
    require(b.u32(ids,8+4*i)==b.ATTR_ID,"Wrong Back attribute ID")
    attr=(ns,i,0xffffffff,8,0,0x12,0xffffffff)
    enabled=set();changed=set();out=[]
    for t,raw in original:
        if t==0x102:
            tag,attrs,indexes=b.element(raw,names)
            name=next((names[a[6]] for a in attrs if names[a[1]]=="name" and a[5]==3),None)
            existing=[a for a in attrs if a[1]==i]
            if existing:
                require(tag=="activity" and existing==[attr] and name not in enabled,"Unexpected Back declaration")
                enabled.add(name)
            if tag=="activity" and name in ADDED:
                require(name not in changed and not existing and all(x<=len(attrs) for x in indexes),"Unexpected target activity")
                require(all(8+4*(a[1]+1)<=len(ids) and b.u32(ids,8+4*a[1])<b.ATTR_ID for a in attrs),"Attribute ordering")
                buf=bytearray(raw);struct.pack_into("<I",buf,4,len(raw)+20);struct.pack_into("<H",buf,28,len(attrs)+1)
                after=bytes(buf)+struct.pack("<IIIHBBI",*attr)
                t2,a2,i2=b.element(after,names)
                require(t2==tag and a2==attrs+[attr] and indexes==i2 and raw[:4]==after[:4] and raw[8:28]==after[8:28] and raw[30:]==after[30:-20],"Unrelated activity changed")
                raw=after;changed.add(name)
        out.append(raw)
    require(enabled==OLD and changed==ADDED,"Unexpected activity scope")
    payload=b"".join(out);result=struct.pack("<HHI",3,8,len(payload)+8)+payload
    require(len(b.chunks(result))==len(original),"Chunk inventory changed")
    return result
def patch_resources(data):
    require(sha256(data).hexdigest()==RESOURCE,"Wrong reviewed resource ZIP")
    dest=BytesIO()
    with ZipFile(BytesIO(data)) as a,ZipFile(dest,"w") as z:
        names=a.namelist();require(a.testzip() is None and len(names)==len(set(names))==1503,"Resource inventory")
        manifest=patch_manifest(a.read("AndroidManifest.xml"))
        for info in a.infolist():z.writestr(copy.copy(info),manifest if info.filename=="AndroidManifest.xml" else a.read(info.filename),compresslevel=9)
    result=dest.getvalue()
    with ZipFile(BytesIO(data)) as a,ZipFile(BytesIO(result)) as z:
        require(z.testzip() is None and z.namelist()==names,"Changed resource inventory")
        for name in names:require(z.read(name)==(manifest if name=="AndroidManifest.xml" else a.read(name)),"Unrelated resource "+name)
    return result
