#!/usr/bin/env python3
"""Build a gated R8 SDK integration candidate from the exact reviewed dev.2 MPP.

Keep existing application entrypoints and resources, relocate the official donor
using the established private namespace, verify external ABI and type closure.
The final APK still needs Morphe and real Cast receiver validation.
"""
import collections
import importlib.util
import io
import json
import re
import subprocess
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

ROOT=Path(__file__).resolve().parents[1]
p=ROOT/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast_optimize",p)
mod=importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)
require=mod.require
BASE_SHA="fe0d984761342c5ef54b15daa2553f77b7eefaf0eb2dd94265db1092b71964cb"
SDK="nicoid/cast-sdk.zip"
RES="nicoid/resources.zip"
PARTS=mod.PARTS
PRIVATE=("Landroidx/","Landroid/support/","Lkotlin/","Lkotlinx/")
VENDOR=mod.VENDOR
SHARED="Lcom/google/common/util/concurrent/ListenableFuture;"
SCOPES=("Lcom/google/android/gms/","Lapp/nicoid/castmigration/",VENDOR,*PRIVATE)
TYPE=re.compile(r"L[^;<> \t\r\n,\"{}]+;")
QUOTED=re.compile(r'"(?:[^"\\]|\\.)*"')
WORDS=re.compile(r"[A-Za-z_$][A-Za-z0-9_$/.$-]{2,}")
MEMBER=re.compile(r"(L[^;\s,{}]+;)->([^\s,]+)")
JUMBO=mod.JUMBO
R_CLASS=re.compile(r"/R(?:\$[^/;]+)?;$")
ENTRYPOINTS={"Lcom/sauzask/nicoid/NicoidChormecastSenderService;",
             "Lcom/sauzask/nicoid/NicoidChormecastSenderService$a;",
             "Lcom/sauzask/nicoid/NicoidChromecastReceiverSelect;"}

def original(name):
    return "L"+name[len(VENDOR):] if name.startswith(VENDOR) else name

def relocated(name):
    return VENDOR+name[1:] if name.startswith(PRIVATE) else name

def dotted(name):
    return name[1:-1].replace("/",".")

def inputs(base):
    require(mod.sha(base.read_bytes())==BASE_SHA,"Wrong reviewed dev.2 MPP")
    with ZipFile(base) as z:
        require(z.testzip() is None,"Corrupt baseline MPP")
        with ZipFile(io.BytesIO(z.read(SDK))) as s:
            require(s.namelist()==PARTS and s.testzip() is None,"Invalid SDK inventory")
            parts={n:s.read(n) for n in PARTS}
        other={n:z.read(n) for n in ("nicoid/helpers.mpe","nicoid/method-delta.dex")}
        res=z.read(RES)
    return parts,other,res

def inventory(parts):
    result=set()
    for data in parts.values():
        info=mod.dex_inventory(data)
        require(not result&info["names"],"Duplicate class")
        result.update(info["names"])
    return result

def apk_parts(apk):
    with ZipFile(apk) as z:
        require(z.testzip() is None,"Invalid donor APK")
        parts={n:z.read(n) for n in z.namelist() if re.fullmatch(r"classes(?:[0-9]+)?\.dex",n)}
    require(parts,"No donor DEX")
    return parts

def names_from_text(text,lookup):
    out=set()
    for word in WORDS.findall(text):
        # Dotted names and slash-form binary names; no short-name guesses.
        out.update(lookup.get(word,()))
        if word.startswith("L"):
            out.update(lookup.get(word[1:],()))
    return out

def keep_roots(parts,other,res):
    sdk=inventory({n:parts[n] for n in PARTS[1:]})
    lookup=collections.defaultdict(set)
    for name in sdk:
        for value in (name,original(name)):
            for k in (dotted(value),value[1:-1]):
                lookup[k].add(name)
    roots=set()
    external=set()
    for data in [parts[PARTS[0]],*other.values()]:
        info=mod.dex_inventory(data)
        external|={t.lstrip("[") for t in info["types"]}&sdk
        for s in info["strings"]:
            external|=names_from_text(s,lookup)
    roots|=external
    # Preserve exact SDK class names used through string-based reflection,
    # including both relocated and original spelling. Avoid treating ordinary
    # DEX type descriptors as reflection roots.
    reflected=set()
    for n in PARTS[1:]:
        info=mod.dex_inventory(parts[n])
        for s in info["strings"]:
            if s not in info["types"] and ("." in s or "/" in s):
                reflected|=names_from_text(s,lookup)
    roots|=reflected
    resource=set()
    with ZipFile(io.BytesIO(res)) as z:
        require(z.testzip() is None,"Bad merged resources")
        for n in z.namelist():
            if n=="AndroidManifest.xml" or n=="resources.arsc" or n.endswith((".xml",".properties",".json")):
                data=z.read(n)
                for enc,blob in (("utf-8",data),("utf-16le",data),("utf-16le",data[1:])):
                    resource|=names_from_text(blob.decode(enc,errors="ignore"),lookup)
    roots|=resource
    rtypes={n for n in sdk if R_CLASS.search(n)}
    roots|=rtypes
    # All GMS/bridge named classes are protected by the donor's base R8 rules.
    # Additional roots are generated only from exact baseline class identities.
    return roots,{"external":sorted(external),"reflection":sorted(reflected),
                  "resources":sorted(resource),"resource_id_classes":sorted(rtypes)}

def write_rules(base,rules,report):
    parts,other,res=inputs(base)
    roots,why=keep_roots(parts,other,res)
    source=[]
    skipped=[]
    for n in sorted(roots):
        value=dotted(original(n))
        # Desugared '-IA' and similar helpers are not source-level class names.
        # They must still pass the final external ABI check if actually referenced.
        if not re.fullmatch(r"[A-Za-z_$][A-Za-z0-9_$.]*",value):
            skipped.append(n)
            continue
        source.append("-keep class "+value+" { *; }")
    rules.write_text("# Exact external/resource/reflection roots from reviewed dev.2\n"+"\n".join(source)+"\n")
    report.write_text(json.dumps({"root_count":len(roots),"rules":len(source),
                                  "non_source_names":skipped,"reasons":why},indent=2)+"\n")
    print("R8 integration roots:",len(roots),"rules:",len(source),flush=True)

def disasm(parts,root,cp):
    root.mkdir(parents=True,exist_ok=True)
    result={}
    for n,data in parts.items():
        items=mod.disassemble(data,root/n.removesuffix(".dex"),cp)
        require(not result.keys()&items.keys(),"Duplicate disassembled type")
        result.update({k:v[1] for k,v in items.items()})
    return result

def move_donor(classes):
    moved={n:relocated(n) for n in classes}
    names={dotted(n):dotted(v) for n,v in moved.items() if n!=v}
    out={}
    for n,raw in classes.items():
        if n==SHARED:
            continue
        raw=TYPE.sub(lambda m:moved.get(m[0],m[0]),raw)
        raw=QUOTED.sub(lambda m:'"'+names.get(m[0][1:-1],m[0][1:-1])+'"',raw)
        require(moved[n] not in out,"Relocation collision")
        out[moved[n]]=raw
    return out

def abi(raw):
    parents=[]
    members={}
    flags={}
    for line in raw.splitlines():
        if line.startswith((".super ",".implements ")):
            parents.append(line.split()[-1])
        elif line.startswith((".method ",".field ")):
            decl=line.split(" = ",1)[0].split()
            key=decl[-1]
            require(key not in members,"Duplicate member declaration "+key)
            # Preserve visibility, invocation mode, abstractness, native and
            # volatile semantics. Debug metadata and synthetic flags may differ.
            members[key]=set(decl[1:-1])&{"public","protected","private","static","abstract","native","volatile","synchronized"}
            if line.startswith(".field ") and " = " in line:
                flags[key]=line.split(" = ",1)[1]
    return parents,members,flags

def abi_differences(old,new,name,optimized=False):
    a,am,af=abi(old)
    b,bm,bf=abi(new)
    errors=[]
    if a!=b:
        errors.append("Protected inheritance changed: "+name)
    # <clinit> is invoked by the VM, never an external callable ABI member.
    # R8 may replace its body with encoded static field values, or remove an
    # empty initializer. Only the optimized donor gets this exception.
    # Retain exact R/styleable initialization checks below.
    for key,flags in am.items():
        if optimized and key=="<clinit>()V" and not R_CLASS.search(name):
            continue
        if key not in bm or flags!=bm[key]:
            errors.append("Protected member ABI changed: "+name+"->"+key+
                          " old="+str(sorted(flags))+" new="+str(sorted(bm[key]) if key in bm else None))
    if R_CLASS.search(name):
        if af!=bf:
            errors.append("Resource ID constants changed: "+name)
        clinit=re.compile(r"(?ms)^\.method [^\n]* <clinit>\(\)V\n.*?^\.end method$")
        a_init=clinit.search(old)
        b_init=clinit.search(new)
        if bool(a_init)!=bool(b_init) or (a_init and b_init and
            JUMBO.sub(rb"\1const-string",a_init[0].encode())!=JUMBO.sub(rb"\1const-string",b_init[0].encode())):
            errors.append("Resource initializer instructions changed: "+name)
    # Class access/type flags are part of linkage, not implementation details.
    def class_flags(raw):
        m=mod.CLASS.search(raw)
        require(m,"Missing class declaration")
        return set((m[1] or "").split())&{"public","protected","private","interface","annotation","enum","abstract","final"}
    if class_flags(old)!=class_flags(new):
        errors.append("Protected class flags changed: "+name)
    return errors

def assert_abi(old,new,name,optimized=False):
    errors=abi_differences(old,new,name,optimized)
    require(not errors,"\n".join(errors))

def refs(raw):
    # Only actual instruction references, not comments or quoted strings.
    for line in raw.splitlines():
        if line.strip().startswith(("invoke-","iget","iput","sget","sput")):
            line=QUOTED.sub('""',line)
            yield from MEMBER.findall(line)

def resolve(infos,name,member):
    pending=[name]
    seen=set()
    unknown=False
    while pending:
        t=pending.pop()
        if t in seen:
            continue
        seen.add(t)
        if t not in infos:
            if t!="Ljava/lang/Object;":
                unknown=True
            continue
        parents,members,_=infos[t]
        if member in members:
            return True
        if not member.startswith("<init>("):
            pending.extend(parents)
    return None if unknown else False

def check_members(before,after,external):
    ei={n:abi(raw) for n,raw in external.items()}
    ai={**ei,**{n:abi(raw) for n,raw in before.items()}}
    bi={**ei,**{n:abi(raw) for n,raw in after.items()}}
    def missing(classes,infos):
        out=set()
        for caller,raw in classes.items():
            for owner,member in refs(raw):
                if owner in before or owner in after or (caller in before or caller in after) and owner in external:
                    if owner not in infos or resolve(infos,owner,member) is False:
                        out.add((caller,owner,member))
        return out
    old=missing({**before,**external},ai)
    new=missing({**after,**external},bi)
    require(not new-old,"New unresolved internal member references: "+str(sorted(new-old)[:35]))
    for caller,raw in external.items():
        for owner,member in refs(raw):
            if owner in before:
                require(owner in after,"External owner removed: "+owner)
                require(resolve(bi,owner,member) is not False or (caller,owner,member) in old,
                        "External member lost: "+owner+"->"+member)
    return len(old),len(new)

def integrate_full_r8(base,d8,r8,tools,output,report):
    parts,other,res=inputs(base)
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    require(cp,"Missing pinned smali tools")
    roots,reasons=keep_roots(parts,other,res)
    with tempfile.TemporaryDirectory() as tmp:
        w=Path(tmp)
        old=disasm({n:parts[n] for n in PARTS[1:]},w/"old",cp)
        # mod.disassemble writes the DEX next to each directory.
        # Its parent is created by the caller below.
        d8raw=disasm(apk_parts(d8),w/"d8",cp)
        r8raw=disasm(apk_parts(r8),w/"r8",cp)
        reference=move_donor(d8raw)
        new=move_donor(r8raw)
        # Exactly one compiler lambda was removed in dev.2; ListenableFuture
        # was already shared with the app when the original SDK was staged.
        expected_extra={VENDOR+"androidx/core/location/LocationManagerCompat$$ExternalSyntheticLambda2;"}
        require(set(reference)-set(old)==expected_extra and not set(old)-set(reference),
                "D8 donor no longer matches reviewed SDK: "+str(sorted(set(old)^set(reference))[:40]))
        if SHARED in r8raw:
            require(SHARED in d8raw,"Unexpected ListenableFuture definition")
            assert_abi(d8raw[SHARED],r8raw[SHARED],SHARED)
        # Check declared public GMS/bridge classes and all external/dynamic
        # roots. Compiler-generated types may change only if not roots.
        protected=set(roots)
        for n in old:
            if n.startswith(("Lcom/google/android/gms/","Lapp/nicoid/castmigration/")):
                if "$$ExternalSynthetic" not in n and not n.endswith("-IA;"):
                    protected.add(n)
        require(protected<=new.keys(),"Missing protected SDK classes: "+str(sorted(protected-new.keys())[:40]))
        # Collect all genuine differences in one run, rather than stopping
        # at the first member and forcing repeated donor rebuilds.
        failures=[]
        for n in sorted(protected):
            failures.extend("D8: "+e for e in abi_differences(old[n],reference[n],n))
            failures.extend("R8: "+e for e in abi_differences(old[n],new[n],n,optimized=True))
        abi_report=report.with_name("protected-abi-differences.json")
        abi_report.write_text(json.dumps({"protected_classes":len(protected),
            "differences":failures},indent=2)+"\n")
        require(not failures,"Protected ABI differences ("+str(len(failures))+"):\n"+"\n".join(failures[:100]))
        print("PASS protected ABI:",len(protected),"classes",flush=True)
        external=disasm({PARTS[0]:parts[PARTS[0]],**{Path(k).name+".dex":v for k,v in other.items()}},w/"external",cp)
        require(ENTRYPOINTS<=external.keys(),"Missing repaired Cast entrypoints")
        require(not new.keys()&external.keys(),"SDK collision with application helpers")
        old_missing,new_missing=check_members(old,new,external)
        removed=set(old)-set(new)
        require(len(new)<len(old),"R8 did not reduce class count")
        # Preserve the exact relocated type scheme and prove no removed type
        # is still referenced by the emitted SDK or the application boundaries.
        old_external=set()
        for n in PARTS[1:]:
            old_external|={t.lstrip("[") for t in mod.dex_inventory(parts[n])["types"]}
        old_external-=old.keys()
        folders=[]
        for i in range(3):
            folder=w/("part-"+str(i))
            folder.mkdir()
            folders.append(folder)
        for i,(n,raw) in enumerate(sorted(new.items())):
            f=folders[i%3]/(n[1:-1]+".smali")
            f.parent.mkdir(parents=True,exist_ok=True)
            f.write_text(raw,encoding="utf-8")
        result={PARTS[0]:parts[PARTS[0]]}
        emitted=set()
        for i,folder in enumerate(folders,1):
            dest=w/("sdk-"+str(i)+".dex")
            subprocess.run(["java","-Xmx1000m","-cp",cp,"org.jf.smali.Main","assemble",
                            "-a","28","-j","1","-o",str(dest),str(folder)],check=True)
            data=dest.read_bytes()
            info=mod.dex_inventory(data)
            types={t.lstrip("[") for t in info["types"]}
            require(not types&removed,"Removed SDK type still referenced")
            require(not {t for t in types if t.startswith(SCOPES) and t not in new and t not in old_external},
                    "New unresolved private SDK type")
            require(not emitted&info["names"],"Duplicate emitted type")
            emitted|=info["names"]
            result[PARTS[i]]=data
        require(emitted==set(new),"Emitted SDK class inventory differs")
        for data in [parts[PARTS[0]],*other.values()]:
            require(not {t.lstrip("[") for t in mod.dex_inventory(data)["types"]}&removed,
                    "Removed type in app boundary")
        with ZipFile(output,"x") as z:
            for n in PARTS:
                item=ZipInfo(n,(2026,12,2,0,0,0))
                item.compress_type=ZIP_DEFLATED
                item.external_attr=0o100644<<16
                z.writestr(item,result[n],compresslevel=9)
        baseline_size=sum(len(x) for x in parts.values())
        candidate_size=sum(len(x) for x in result.values())
        require(candidate_size<baseline_size,"No DEX reduction")
        stats={"baseline_mpp_sha256":BASE_SHA,"candidate_sdk_sha256":mod.sha(output.read_bytes()),
               "baseline_classes":len(old)+3,"candidate_classes":len(new)+3,
               "removed_classes":sorted(removed),"added_classes":sorted(set(new)-set(old)),
               "before_dex_bytes":baseline_size,"after_dex_bytes":candidate_size,
               "protected_classes":len(protected),"root_reasons":reasons,
               "old_unresolved_internal_sites":old_missing,"new_unresolved_internal_sites":new_missing,
               "entrypoint_sha256":mod.sha(parts[PARTS[0]]),"resource_sha256":mod.sha(res),
               "device_verified":False,"stock_apk_verified":False}
        report.write_text(json.dumps(stats,indent=2)+"\n")
        print("PASS R8 relocated Cast integration:",json.dumps({k:v for k,v in stats.items() if k not in {"removed_classes","added_classes","root_reasons"}}),flush=True)

# R8's rewritten donor is not directly compatible with the reviewed DEX.
# Use its class liveness inventory only. Retain original executable code.
DESCRIPTOR=re.compile(r'L[^;\s<>"{},():=\[\]]+;')
NATIVE=re.compile(r"(?m)^\.method\b[^\n]*\bnative\b")
DYNAMIC_CLASS=re.compile(r"(?m)^\.class\b[^\n]*\b(?:annotation|enum)\b")
DYNAMIC_SUPERS=("Landroid/os/Parcelable;","Ljava/io/Serializable;",
                "Landroid/app/Service;","Landroid/app/Activity;",
                "Landroid/content/BroadcastReceiver;","Landroid/content/ContentProvider;",
                "Landroid/app/Application;","Landroidx/startup/Initializer;",
                VENDOR+"androidx/startup/Initializer;")

def alias_index(names):
    index=collections.defaultdict(set)
    simple=collections.defaultdict(set)
    for n in names:
        for v in (n,original(n)):
            index[dotted(v)].add(n)
            index[v[1:-1]].add(n)
        simple[n.rsplit("/",1)[-1][:-1]].add(n)
    return index,simple

def text_references(text,index,simple):
    result=names_from_text(text,index)
    for descriptor in DESCRIPTOR.findall(text):
        result.update(index.get(descriptor[1:-1],()))
    for quoted in QUOTED.findall(text):
        value=quoted[1:-1]
        result.update(simple.get(value,()))
        result.update(names_from_text(value,index))
    return result

def select_closed_removals(classes,r8_types,roots):
    names=set(classes)
    require(roots<=names,"Unknown root type")
    index,simple=alias_index(names)
    eligible={n for n in names-r8_types if n.startswith(VENDOR)}
    dynamic=set()
    for n in eligible:
        raw=classes[n]
        if NATIVE.search(raw) or DYNAMIC_CLASS.search(raw) or R_CLASS.search(n):
            dynamic.add(n)
        elif any(line.startswith((".super ",".implements ")) and
                 line.split()[-1] in DYNAMIC_SUPERS for line in raw.splitlines()):
            dynamic.add(n)
    initial=names-eligible | roots | dynamic
    kept=set(initial)
    pending=list(sorted(kept))
    while pending:
        name=pending.pop()
        needed=text_references(classes[name],index,simple)-kept
        kept.update(needed)
        pending.extend(sorted(needed))
    removed=names-kept
    require(removed<=eligible and not removed&roots,"Pruning escaped audited private class set")
    return removed,{"r8_missing_private_classes":len(eligible),"explicit_roots":len(roots),
                   "dynamic_roots":sorted(dynamic),"restored_by_baseline_closure":len(kept-initial),
                   "initial_kept":len(initial),"retained":len(kept)}

def integrate(base,d8,r8,tools,output,report):
    parts,other,res=inputs(base)
    cp=":".join(str(p) for p in sorted(tools.rglob("*.jar")))
    require(cp,"Missing pinned smali tools")
    roots,reasons=keep_roots(parts,other,res)
    sdk_names=inventory({n:parts[n] for n in PARTS[1:]})
    d8_names={relocated(n) for n in inventory(apk_parts(d8)) if n!=SHARED}
    r8_names={relocated(n) for n in inventory(apk_parts(r8)) if n!=SHARED}
    expected_extra={VENDOR+"androidx/core/location/LocationManagerCompat$$ExternalSyntheticLambda2;"}
    require(d8_names-sdk_names==expected_extra and not sdk_names-d8_names,
            "D8 donor inventory differs from reviewed SDK")
    index,simple=alias_index(sdk_names)
    extra_roots=set()
    for data in [parts[PARTS[0]],*other.values()]:
        info=mod.dex_inventory(data)
        for value in info["strings"]:
            extra_roots.update(simple.get(value,()))
            extra_roots.update(names_from_text(value,index))
        extra_roots.update({t.lstrip("[") for t in info["types"]}&sdk_names)
    with ZipFile(io.BytesIO(res)) as z:
        for n in z.namelist():
            extra_roots.update(names_from_text(n,index))
            if n=="resources.arsc" or n=="AndroidManifest.xml" or n.endswith((".xml",".properties",".json",".txt",".html",".js")):
                data=z.read(n)
                for enc,blob in (("utf-8",data),("utf-16le",data),("utf-16le",data[1:])):
                    extra_roots.update(names_from_text(blob.decode(enc,errors="ignore"),index))
    for n in PARTS[1:]:
        info=mod.dex_inventory(parts[n])
        for value in info["strings"]:
            extra_roots.update(simple.get(value,()))
    roots|=extra_roots
    reasons["additional_external_and_literal_roots"]=sorted(extra_roots)
    with tempfile.TemporaryDirectory() as tmp:
        w=Path(tmp)
        classes={}
        owner={}
        folders={}
        for n in PARTS[1:]:
            folder=w/n.removesuffix(".dex")
            folders[n]=folder
            indexed=mod.disassemble(parts[n],folder,cp)
            require(not classes.keys()&indexed.keys(),"Duplicate reviewed SDK class")
            classes.update(indexed)
            owner.update({k:n for k in indexed})
        require(set(classes)==sdk_names,"Reviewed SDK inventory changed")
        original_text={n:v[1] for n,v in classes.items()}
        removed,selection=select_closed_removals(original_text,r8_names,roots)
        selection_report=report.with_name("r8-pruning-selection.json")
        selection_report.write_text(json.dumps({**selection,"removed_classes":sorted(removed),
            "root_reasons":reasons,"scope":"R8-guided class pruning; original instructions retained"},indent=2)+"\n")
        print("R8-guided selection:",json.dumps({k:v for k,v in selection.items() if k!="dynamic_roots"}),
              "removal candidates:",len(removed),flush=True)
        require(removed,"No R8-guided deletion proved safe by original-code closure")
        for n in sorted(removed):
            classes[n][0].unlink()
        result=dict(parts)
        for n in PARTS[1:]:
            deleted={k for k in removed if owner[k]==n}
            if not deleted:
                continue
            target=w/("pruned-"+n)
            subprocess.run(["java","-Xmx1000m","-cp",cp,"org.jf.smali.Main","assemble",
                            "-a","28","-j","1","-o",str(target),str(folders[n])],check=True)
            result[n]=target.read_bytes()
            emitted=mod.disassemble(result[n],w/("check-"+n.removesuffix(".dex")),cp)
            expected={k for k in classes if owner[k]==n}-removed
            require(emitted.keys()==expected,"Unexpected emitted SDK class delta")
            changed=[]
            for k in sorted(expected):
                a=JUMBO.sub(rb"\1const-string",classes[k][1].encode())
                b=JUMBO.sub(rb"\1const-string",emitted[k][1].encode())
                if a!=b:
                    changed.append(k)
            require(not changed,"Retained SDK code differs: "+str(changed[:50]))
        all_final=inventory(result)
        require(all_final==(sdk_names-removed)|ENTRYPOINTS,"Final Cast class inventory differs")
        for n,data in {**result,**other}.items():
            info=mod.dex_inventory(data)
            dangling={t.lstrip("[") for t in info["types"]}&removed
            require(not dangling,"Removed DEX type IDs in "+n+": "+str(sorted(dangling)[:50]))
            found=set()
            for value in info["strings"]:
                found.update(names_from_text(value,index)&removed)
                found.update(simple.get(value,set())&removed)
            require(not found,"Removed class name still appears in "+n+": "+str(sorted(found)[:50]))
        require(result[PARTS[0]]==parts[PARTS[0]],"Repaired entrypoints changed")
        before_size=sum(map(len,parts.values()))
        after_size=sum(map(len,result.values()))
        require(after_size<before_size,"No DEX reduction")
        with ZipFile(output,"x") as z:
            for n in PARTS:
                item=ZipInfo(n,(2026,12,2,0,0,0))
                item.compress_type=ZIP_DEFLATED
                item.external_attr=0o100644<<16
                z.writestr(item,result[n],compresslevel=9)
        with ZipFile(base) as z:
            old_zip_size=len(z.read(SDK))
        require(output.stat().st_size<old_zip_size,"No compressed SDK size reduction")
        h,d=(mod.dex_inventory(v)["names"] for v in other.values())
        duplicates_before=mod.dependency_inventory(original_text,h,d)
        duplicates_after=mod.dependency_inventory({n:v for n,v in original_text.items() if n not in removed},h,d)
        stats={"mode":"R8-guided original DEX class pruning; no optimized code transplant",
               "baseline_mpp_sha256":BASE_SHA,"candidate_sdk_sha256":mod.sha(output.read_bytes()),
               "baseline_classes":len(sdk_names)+3,"candidate_classes":len(all_final),
               "removed_classes":sorted(removed),"added_classes":[],
               "before_dex_bytes":before_size,"after_dex_bytes":after_size,
               "before_sdk_zip_bytes":old_zip_size,"after_sdk_zip_bytes":output.stat().st_size,
               "protected_classes":len(roots),"root_reasons":reasons,"selection":selection,
               "retained_code_verified":True,"entrypoint_sha256":mod.sha(parts[PARTS[0]]),
               "resource_sha256":mod.sha(res),"dependency_inventory_before":duplicates_before,
               "dependency_inventory_after":duplicates_after,"device_verified":False,"stock_apk_verified":False}
        report.write_text(json.dumps(stats,indent=2)+"\n")
        print("PASS R8-guided Cast SDK pruning:",json.dumps({k:v for k,v in stats.items()
            if k not in {"removed_classes","added_classes","root_reasons","selection","dependency_inventory_before","dependency_inventory_after"}}),flush=True)

if __name__=="__main__":
    args=sys.argv[1:]
    if args[0]=="rules" and len(args)==4:
        write_rules(*map(Path,args[1:]))
    elif args[0]=="integrate" and len(args)==7:
        integrate(*map(Path,args[1:]))
    elif args[0]=="strict-r8-audit" and len(args)==7:
        integrate_full_r8(*map(Path,args[1:]))
    else:
        raise SystemExit("Usage: integrate_cast.py rules BASE RULES REPORT | integrate BASE D8 R8 TOOLS SDK_ZIP REPORT")
