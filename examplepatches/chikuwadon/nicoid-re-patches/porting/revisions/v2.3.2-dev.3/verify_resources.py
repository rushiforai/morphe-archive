#!/usr/bin/env python3
"""Compare AAPT2 resource IDs against the unchanged reviewed merged payload."""
import io
import json
import re
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile

def ids(aapt,apk):
    raw=subprocess.check_output([str(aapt),"dump","resources",str(apk)],text=True)
    result={}
    for number,name in re.findall(r"(?m)^\s*resource (0x[0-9a-fA-F]+) (\S+)",raw):
        # Package prefix may be emitted by different AAPT2 versions.
        key=name.split(":",1)[-1]
        value=int(number,16)
        if key in result and result[key]!=value:
            raise ValueError("Ambiguous resource ID: "+key)
        result[key]=value
    if not result:
        raise ValueError("No AAPT2 resource IDs: "+str(apk))
    return result

def audit(aapt,base,d8,r8,out):
    with tempfile.TemporaryDirectory() as tmp,ZipFile(base) as z:
        merged=Path(tmp)/"merged.apk"
        merged.write_bytes(z.read("nicoid/resources.zip"))
        original=ids(aapt,merged)
        before=ids(aapt,d8)
        after=ids(aapt,r8)
    if before!=after:
        raise ValueError("R8 changed donor resource IDs: "+str(sorted(set(before)^set(after))[:35]))
    missing=sorted(set(after)-set(original))
    mismatched={k:[hex(original[k]),hex(after[k])] for k in after.keys()&original.keys() if original[k]!=after[k]}
    result={"merged_resource_ids":len(original),"donor_resource_ids":len(after),
            "missing_in_merged":missing,"mismatched_ids":mismatched,
            "donor_ids_identical":before==after}
    out.write_text(json.dumps(result,indent=2)+"\n")
    if missing or mismatched:
        raise ValueError("Donor resource IDs do not match installed overlay: "+str(result)[:4500])
    print("PASS donor and merged resource ID mapping:",len(after),"IDs",flush=True)
if __name__=="__main__":
    if len(sys.argv)!=6:raise SystemExit("Usage: verify_resources.py AAPT2 BASE_MPP D8_APK R8_APK REPORT")
    audit(*map(Path,sys.argv[1:]))
