"""Add a main-screen-only Predictive Back trial after stock navigation review."""
import copy
import json
import struct
import sys
from hashlib import sha256
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / ".github/scripts"))
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "v2.3.3-dev.25"))
import back252 as previous
from audit_predictive_back import Dex

BASE = "c0474a67dc96521dc3f97ce7d205bfa815406221c92c29816febc127288dd63d"
OLD = "2.3.3-dev.36"
NEW = "2.3.3-dev.37"
TOP = "com.sauzask.nicoid.NicoidTopActivity"
LOGGER = "com.sauzask.nicoid.NicoidLogger"
DESCRIPTOR = "Lcom/sauzask/nicoid/NicoidTopActivity;"
STOCK_APK_SHA256 = "17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce"
require = previous.require


def patch_manifest(data):
    original = previous.chunks(data)
    names, _, _ = previous.strings(next(b for t,b in original if t == 1))
    require(names.count(previous.ATTR) == names.count(previous.ANDROID) == 1, "Missing prior Back opt-in")
    i = names.index(previous.ATTR)
    ns = names.index(previous.ANDROID)
    ids = next(b for t,b in original if t == 0x180)
    require(len(ids) >= 8+4*(i+1) and previous.u32(ids, 8+4*i) == previous.ATTR_ID, "Wrong Back resource ID")
    attribute = (ns,i,0xffffffff,8,0,0x12,0xffffffff)
    out = []
    enabled = []
    changed = 0
    for t,b in original:
        if t == 0x102:
            tag, attrs, indexes = previous.element(b,names)
            name = next((names[a[6]] for a in attrs if names[a[1]] == "name" and a[5] == 3), None)
            back = [a for a in attrs if a[1] == i]
            if back:
                require(tag == "activity" and back == [attribute], "Unexpected existing Back scope")
                enabled.append(name)
            if tag == "activity" and name == TOP:
                require(not back and all(x <= len(attrs) for x in indexes), "Unexpected top attributes")
                require(all(8+4*(a[1]+1) <= len(ids) and previous.u32(ids,8+4*a[1]) < previous.ATTR_ID for a in attrs), "Cannot safely append ordered framework attr")
                buf = bytearray(b)
                struct.pack_into("<I",buf,4,len(b)+20)
                struct.pack_into("<H",buf,28,len(attrs)+1)
                b = bytes(buf)+struct.pack("<IIIHBBI",*attribute)
                tag2,attrs2,indexes2 = previous.element(b,names)
                require(tag2 == tag and attrs2 == attrs+[attribute] and indexes2 == indexes, "Unexpected top change")
                changed += 1
        out.append(b)
    require(len(enabled) == 2 and set(enabled) == {previous.ACTIVITY, LOGGER} and changed == 1, "Unexpected activity scope")
    body = b"".join(out)
    result = struct.pack("<HHI",3,8,len(body)+8)+body
    after = previous.chunks(result)
    require(len(after) == len(original), "Chunk count changed")
    diffs = [(a,b) for a,b in zip(original,after) if a != b]
    require(len(diffs) == 1 and diffs[0][0][0] == 0x102, "Unrelated XML changed")
    before,after_bytes = diffs[0][0][1],diffs[0][1][1]
    require(before[:4] == after_bytes[:4] and before[8:28] == after_bytes[8:28] and before[30:] == after_bytes[30:-20], "Unrelated activity bytes changed")
    return result


def patch_resources(data):
    dest = BytesIO()
    with ZipFile(BytesIO(data)) as a, ZipFile(dest,"w") as b:
        names = a.namelist()
        require(a.testzip() is None and len(names) == len(set(names)) == 1503, "Resource inventory")
        manifest = patch_manifest(a.read("AndroidManifest.xml"))
        for info in a.infolist():
            b.writestr(copy.copy(info),manifest if info.filename=="AndroidManifest.xml" else a.read(info.filename),compresslevel=9)
    result = dest.getvalue()
    with ZipFile(BytesIO(data)) as a, ZipFile(BytesIO(result)) as b:
        require(b.testzip() is None and a.namelist() == b.namelist(), "Resource inventory changed")
        for name in a.namelist():
            require(b.read(name) == (manifest if name=="AndroidManifest.xml" else a.read(name)), "Unexpected resource change")
    return result


def check_top_delta(bundle):
    # Actual shipped DEX must not replace the stock Top key override or add
    # another app-level Back hook. Stock Top derives from AppCompatActivity,
    # not the shared NicoidActivity with long-press Back and drawer handling.
    # This does not prove AndroidX callback behavior at runtime.
    found = {}
    for name in ("nicoid/helpers.mpe","nicoid/method-delta.dex"):
        entries = dict(Dex(bundle.read(name)).classes())
        if DESCRIPTOR in entries:
            top = entries[DESCRIPTOR]
            require(top["super"] == "Landroidx/appcompat/app/AppCompatActivity;", "Top superclass drift")
            require(not top["hooks"], "Top has delivered Back/key override; review before enabling")
        found[name] = {key: value for key,value in entries.items()
                       if key.startswith("Lcom/sauzask/nicoid/") and value["hooks"]}
    return found


def build(base,out,report):
    require(sha256(base.read_bytes()).hexdigest() == BASE, "Not exact device-approved dev.36 MPP")
    with ZipFile(base) as a:
        names = a.namelist()
        require(a.testzip() is None and len(names) == len(set(names)) == 87, "Invalid baseline MPP")
        hooks = check_top_delta(a)
        previous.OLD,previous.NEW = OLD,NEW
        manifest = a.read("META-INF/MANIFEST.MF")
        needle = ("Version: "+OLD+"\r\n").encode()
        require(manifest.count(needle)==1, "Version metadata mismatch")
        updates = {"nicoid/resources.zip":patch_resources(a.read("nicoid/resources.zip")),
                   "nicoid/helpers.mpe":previous.version_dex(a.read("nicoid/helpers.mpe")),
                   "META-INF/MANIFEST.MF":manifest.replace(needle,("Version: "+NEW+"\r\n").encode())}
        with ZipFile(out,"x") as z:
            for info in a.infolist():
                z.writestr(copy.copy(info),updates.get(info.filename,a.read(info.filename)),compresslevel=9)
        with ZipFile(out) as b:
            require(b.testzip() is None and b.namelist()==names, "MPP inventory changed")
            for name in names:
                require(b.read(name)==updates.get(name,a.read(name)), "Unexpected MPP change "+name)
            require(check_top_delta(b)==hooks, "Delivered Back hooks changed")
    result = {"version":NEW,"baseline_sha256":BASE,"candidate_sha256":sha256(out.read_bytes()).hexdigest(),
              "bytes":out.stat().st_size,"enabled_activities":[previous.ACTIVITY,LOGGER,TOP],
              "stock_apk_sha256":STOCK_APK_SHA256,"top_no_delivered_key_override":True,"delivered_app_hooks":hooks,"unchanged_members":84,"device_verified":False}
    report.write_text(json.dumps(result,indent=2)+"\n")
    print("PASS scoped main-screen Predictive Back",json.dumps(result),flush=True)


if __name__=="__main__":
    build(*map(Path,sys.argv[1:]))
