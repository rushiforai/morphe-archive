"""Only login manifest changes; retain all pre-existing opt-in declarations."""
import copy,struct,sys
from io import BytesIO
from pathlib import Path
from zipfile import ZipFile
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.25"))
import back252 as previous
require=previous.require
TOP="com.sauzask.nicoid.NicoidTopActivity"
LOGGER="com.sauzask.nicoid.NicoidLogger"
LOGIN="com.sauzask.nicoid.ModernLoginActivity"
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
            if tag == "activity" and name == LOGIN:
                require(not back and all(x <= len(attrs) for x in indexes), "Unexpected login attributes")
                require(all(8+4*(a[1]+1) <= len(ids) and previous.u32(ids,8+4*a[1]) < previous.ATTR_ID for a in attrs), "Cannot safely append ordered framework attr")
                buf = bytearray(b)
                struct.pack_into("<I",buf,4,len(b)+20)
                struct.pack_into("<H",buf,28,len(attrs)+1)
                b = bytes(buf)+struct.pack("<IIIHBBI",*attribute)
                tag2,attrs2,indexes2 = previous.element(b,names)
                require(tag2 == tag and attrs2 == attrs+[attribute] and indexes2 == indexes, "Unexpected login change")
                changed += 1
        out.append(b)
    require(len(enabled) == 3 and set(enabled) == {previous.ACTIVITY, LOGGER, TOP} and changed == 1, "Unexpected activity scope")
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

