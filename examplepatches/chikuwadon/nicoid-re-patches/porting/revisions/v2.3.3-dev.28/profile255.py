"""Generate a reviewed implementation fingerprint from the independently pinned Desktop JAR."""
import hashlib,json,sys
from pathlib import Path
from zipfile import ZipFile
PIN="21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628"
PREFIXES=("app/morphe/patcher/","com/android/tools/smali/dexlib2/")
def fingerprint(z,prefix):
    entries=[n for n in z.namelist() if n.startswith(prefix) and n.endswith(".class")]
    if not 0<len(entries)<=5000 or len(entries)!=len(set(entries)):raise ValueError("Ambiguous compiler namespace")
    if any(n.startswith("META-INF/versions/") and "/"+prefix in n for n in z.namelist()):raise ValueError("Versioned compiler classes")
    h=hashlib.sha256();total=0
    for n in sorted(entries):
        data=z.read(n);total+=len(data)
        if len(data)>4194304 or total>134217728:raise ValueError("Compiler inventory limit")
        h.update(n.encode("utf-8")+b"\n"+hashlib.sha256(data).digest())
    return {"classes":len(entries),"sha256":h.hexdigest()}
def main(jar,template,out,report,negative):
    if hashlib.sha256(jar.read_bytes()).hexdigest()!=PIN:raise ValueError("Unreviewed compiler JAR")
    with ZipFile(jar) as z:
        profiles=[fingerprint(z,p) for p in PREFIXES]
        source=template.read_text()
        for marker,profile in zip(("@PATCHER_SHA@","@DEXLIB_SHA@"),profiles):
            if source.count(marker)!=1:raise ValueError("Template marker")
            source=source.replace(marker,profile["sha256"])
        out.write_text(source)
        report.write_text(json.dumps(dict(zip(PREFIXES,profiles)),indent=2)+"\n")
        print("PASS pinned compiler fingerprint",json.dumps(profiles),flush=True)
        # Add an extra, never-loaded class entry. Unknown version must be rejected.
        with ZipFile(negative,"x") as other:
            for info in z.infolist():other.writestr(info,z.read(info.filename))
            other.writestr("app/morphe/patcher/AuditNegative255.class",b"changed namespace")
if __name__=="__main__":main(*map(Path,sys.argv[1:]))
