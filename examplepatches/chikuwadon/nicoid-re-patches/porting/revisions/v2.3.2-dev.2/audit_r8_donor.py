#!/usr/bin/env python3
"""Compare donor D8/R8 APKs and identify duplicate resolved classfiles.
This is deliberately NOT an installer or an optimized application APK.
"""
import collections
import hashlib
import importlib.util
import io
import json
import re
import sys
from pathlib import Path
from zipfile import ZipFile

p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast_optimize",p)
mod=importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)
require=mod.require

def runtime(root):
    artifacts={}
    owners=collections.defaultdict(list)
    seen={}
    for line in sorted((root/"coordinates.tsv").read_text().splitlines()):
        coordinate,name=line.split("\t")
        require(Path(name).name==name,"Invalid runtime artifact filename: "+name)
        data=(root/name).read_bytes()
        record={"file":name,"sha256":mod.sha(data),"bytes":len(data)}
        key=(coordinate,name)
        if key in seen:
            require(seen[key]==record,"Conflicting artifact identity: "+str(key))
            continue
        seen[key]=record
        artifacts.setdefault(coordinate,[]).append(record)
        jars=[]
        if name.endswith(".aar"):
            with ZipFile(io.BytesIO(data)) as z:
                require(z.testzip() is None and len(z.namelist())==len(set(z.namelist())),"Invalid AAR: "+name)
                jars=[(n,z.read(n)) for n in sorted(z.namelist()) if n=="classes.jar" or (n.startswith("libs/") and n.endswith(".jar"))]
        elif name.endswith(".jar"):
            jars=[(name,data)]
        for jar,raw in jars:
            with ZipFile(io.BytesIO(raw)) as z:
                require(z.testzip() is None and len(z.namelist())==len(set(z.namelist())),"Invalid class JAR: "+name+"/"+jar)
                for n in sorted(z.namelist()):
                    if n.endswith(".class") and not n.startswith("META-INF/"):
                        owners[n].append({"coordinate":coordinate,"artifact":name,"jar":jar,"sha256":mod.sha(z.read(n))})
    return artifacts,{n:rows for n,rows in sorted(owners.items()) if len(rows)>1},set(owners)



def apk(path):
    result={"classes":set(),"dex_bytes":0,"methods":0,"fields":0}
    with ZipFile(path) as z:
        require(z.testzip() is None,"Invalid donor APK")
        for n in z.namelist():
            if not re.fullmatch(r"classes(?:[0-9]+)?\.dex",n):
                continue
            x=mod.dex_inventory(z.read(n))
            require(not result["classes"] & x["names"],"Duplicate donor class")
            result["classes"].update(x["names"])
            result["dex_bytes"]+=x["bytes"];result["methods"]+=x["methods"];result["fields"]+=x["fields"]
    require(result["classes"],"Empty donor DEX inventory")
    return result

def protected_types(classes,declared):
    """Preserve declared classes and named bridge types; recognize D8-only helpers."""
    sdk_declared={"L"+n[:-6]+";" for n in declared}
    scoped={n for n in classes if n.startswith(("Lcom/google/android/gms/","Lapp/nicoid/castmigration/"))}
    generated=re.compile(r"\$\$(?:External|Internal)?Synthetic[A-Za-z0-9_$]*;$")
    compiler_only=set()
    for name in scoped:
        if name in sdk_declared:
            continue
        if generated.search(name):
            compiler_only.add(name)
        elif name.endswith("-IA;") and name[:-4]+";" in classes:
            # D8 interface desugaring initialization helper: '-' is not a
            # Java identifier character, and its original owner is retained.
            # Do not exempt any declared AAR type or an arbitrary '-IA' name.
            compiler_only.add(name)
    return scoped-compiler_only,compiler_only


def audit(before,after,runtime_before,runtime_after,mapping,out):
    a,dups,declared=runtime(runtime_before);b,dups2,declared2=runtime(runtime_after)
    require(a==b and dups==dups2 and declared==declared2,"R8 and D8 dependency resolution differs")
    print("Resolved runtime:",len(a),"coordinates,",sum(map(len,a.values())),"distinct files",flush=True)
    lock=json.loads((p.parents[1]/"provenance/sdk-lock-dev24.json").read_text())
    for row in lock:
        key="com.google.android.gms:"+row["module"]+":"+row["version"]
        matches=[v for v in a.get(key,[]) if v["file"].endswith(row["module"]+"-"+row["version"]+".aar")]
        require(matches and all(v["sha256"]==row["downloads"]["aar"]["sha256"] for v in matches),"Official SDK lock mismatch: "+key)
    x,y=apk(before),apk(after)
    protected,compiler_only=protected_types(x["classes"],declared)
    require(protected<=y["classes"],"R8 removed protected GMS/bridge type: "+str(sorted(protected-y["classes"])))
    removed=x["classes"]-y["classes"]
    added=y["classes"]-x["classes"]
    compiler=[line for line in mapping.read_text().splitlines()[:20] if line.startswith("# compiler")]
    result={"scope":"Standalone official CAF donor only; not applied to nicoid MPP",
            "compiler":compiler,"baseline_apk_bytes":before.stat().st_size,"optimized_apk_bytes":after.stat().st_size,
            "before_classes":len(x["classes"]),"after_classes":len(y["classes"]),
            "before_dex_bytes":x["dex_bytes"],"after_dex_bytes":y["dex_bytes"],
            "before_method_ids":x["methods"],"after_method_ids":y["methods"],
            "before_field_ids":x["fields"],"after_field_ids":y["fields"],
            "removed_classes":sorted(removed),"added_classes":sorted(added),"protected_classes":len(protected),"compiler_generated_protected_namespace_classes":sorted(compiler_only),
            "runtime_artifacts":a,"duplicate_classfiles":dups,
            "identical_duplicate_classfiles":sum(len({v["sha256"] for v in rows})==1 for rows in dups.values()),
            "conflicting_duplicate_classfiles":sum(len({v["sha256"] for v in rows})!=1 for rows in dups.values()),
            "runtime_verified":False}
    out.write_text(json.dumps(result,indent=2)+"\n")
    print("R8 donor audit:",json.dumps({k:v for k,v in result.items() if k not in {"removed_classes","added_classes","runtime_artifacts","duplicate_classfiles"}}))
if __name__=="__main__":
    require(len(sys.argv)==7,"Usage: audit_r8_donor.py before.apk after.apk before-runtime after-runtime mapping.txt report.json")
    audit(*map(Path,sys.argv[1:]))
