#!/usr/bin/env python3
"""Conservative Cast DEX inventory and compiler-lambda pruning, no ABI rewriting."""
import collections
import hashlib
import io
import json
import re
import struct
import subprocess
import tempfile
import zipfile
import zlib
from pathlib import Path

PARTS = ["entrypoints.dex", "sdk-1.dex", "sdk-2.dex", "sdk-3.dex"]
VENDOR = "Lapp/nicoid/castvendor/"
TYPE = re.compile(r"L[^;\s<>\"{},]+;")
CLASS = re.compile(r"(?m)^\.class(?: ([^\n]+))? (L[^;\s]+;)$")
LAMBDA = re.compile(r"\$\$ExternalSyntheticLambda\d+$")
# Only generated Java/D8 callback classes. Never select public SDK, Kotlin metadata,
# R classes, native methods, Parcelable components, named classes, or entire packages.
TOKEN = re.compile(r"(?<![\w$])[\w$]*\$\$ExternalSyntheticLambda\d+")
JUMBO = re.compile(rb"(?m)^([ \t]+)const-string/jumbo(?=[ \t]+[vp][0-9]+,)")


def require(ok, message):
    if not ok:
        raise ValueError(message)


def sha(data):
    return hashlib.sha256(data).hexdigest()


def dex_inventory(data):
    require(len(data) >= 112 and data[:4] == b"dex\n", "Invalid DEX header")
    u = lambda off: struct.unpack_from("<I", data, off)[0]
    require(u(32) == len(data) and u(8) == zlib.adler32(data[12:]) and
            data[12:32] == hashlib.sha1(data[32:]).digest(), "Invalid DEX checksums")
    count, offset = u(56), u(60)
    strings = []
    for i in range(count):
        start = u(offset + 4*i)
        while data[start] & 128:
            start += 1
        start += 1
        strings.append(data[start:data.index(0, start)].decode("utf-8", errors="surrogateescape"))
    types = [strings[u(u(68)+4*i)] for i in range(u(64))]
    names = {types[u(u(100)+32*i)] for i in range(u(96))}
    require(len(names) == u(96), "Duplicate DEX class definitions")
    return {"names": names, "types": set(types), "strings": strings, "methods": u(88),
            "fields": u(80), "bytes": len(data)}


def disassemble(data, work, cp):
    target = work.with_suffix(".dex")
    target.write_bytes(data)
    subprocess.run(["java", "-Xmx900m", "-cp", cp, "org.jf.baksmali.Main",
                    "disassemble", "--sequential-labels", "-a", "28", "-o", str(work), str(target)], check=True)
    result = {}
    for path in work.rglob("*.smali"):
        raw = path.read_text(encoding="utf-8")
        match = CLASS.search(raw)
        require(match and match[2] not in result, "Invalid/duplicate smali class: "+str(path))
        result[match[2]] = (path, raw)
    require(result.keys() == dex_inventory(data)["names"], "Disassembled class inventory differs")
    return result


def simple(name):
    return name.rsplit("/", 1)[-1].rstrip(";")


def eligible(name, raw):
    m = CLASS.search(raw)
    return bool(name.startswith(VENDOR+"androidx/") and LAMBDA.search(name[:-1]) and
                m and "synthetic" in (m[1] or "").split() and "final" in (m[1] or "").split() and
                ".super Ljava/lang/Object;" in raw and "\n.implements " in raw and
                not re.search(r"(?m)^\s*\.annotation |^\.method .* native |^\.method native ", raw) and
                "Ljava/io/Serializable;" not in raw and "Landroid/os/Parcelable;" not in raw)


def referenced_tokens(text):
    return set(TOKEN.findall(text))


def resource_tokens(data):
    # Check both Android binary XML/resource-table string encodings and plain text.
    return (referenced_tokens(data.decode("utf-8", errors="ignore")) |
            referenced_tokens(data.decode("utf-16le", errors="ignore")) |
            referenced_tokens(data[1:].decode("utf-16le", errors="ignore")))


def graph_candidates(classes, external_tokens):
    candidates = {n for n, (_, raw) in classes.items() if eligible(n, raw)}
    by_simple = collections.defaultdict(set)
    for n in candidates:
        by_simple[simple(n)].add(n)
    blocked = set()
    for name, (_, raw) in classes.items():
        # Include all descriptors, annotations, reflection strings and names;
        # even an incoming reference from another candidate blocks deletion.
        for token in referenced_tokens(raw):
            blocked.update(n for n in by_simple.get(token, ()) if n != name)
        # A nested/compiler name can be looked up from a sibling's signature.
        for token in TYPE.findall(raw):
            if token in candidates and token != name:
                blocked.add(token)
    for token in external_tokens:
        blocked.update(by_simple.get(token, ()))
    # Ambiguous simple names are not removed.
    for names in by_simple.values():
        if len(names) > 1:
            blocked.update(names)
    return candidates, candidates - blocked


def dependency_inventory(classes, helper_names, delta_names):
    all_names = helper_names | delta_names
    shared = sorted(name for name in classes if name in all_names)
    overlaps = []
    groups = collections.Counter()
    for name in classes:
        if name.startswith(VENDOR):
            original = "L"+name[len(VENDOR):]
            parts = original[1:].split("/")
            group = "/".join(parts[:2]) if parts[0]=="androidx" else parts[0]
            groups[group] += 1
            if original in all_names:
                overlaps.append({"cast": name, "existing": original, "group": group})
    return {"same_descriptor_in_helper_or_delta": shared,
            "relocated_classes_by_namespace": dict(sorted(groups.items())),
            "unrelocated_counterparts": sorted(overlaps, key=lambda x:x["cast"]),
            "note": "Relocated types have distinct identities; overlap is not proof of ABI or implementation equivalence."}


def optimize(archive, resources, helpers, delta, cp, report):
    with zipfile.ZipFile(archive) as z:
        require(z.namelist()==PARTS and z.testzip() is None, "Invalid Cast payload")
        parts = {n:z.read(n) for n in PARTS}
    initial_zip = archive.read_bytes()
    h, d = (dex_inventory(p.read_bytes()) for p in (helpers,delta))
    tokens=set()
    for source in (h,d):
        for s in source["strings"]:
            tokens.update(referenced_tokens(s))
    with zipfile.ZipFile(resources) as z:
        require(z.testzip() is None, "Resource archive CRC failure")
        for name in z.namelist():
            tokens.update(referenced_tokens(name))
            tokens.update(resource_tokens(z.read(name)))
    with tempfile.TemporaryDirectory() as tmp:
        work = Path(tmp)
        classes, owner = {}, {}
        for n, data in parts.items():
            indexed = disassemble(data, work/n.removesuffix(".dex"), cp)
            require(not classes.keys() & indexed.keys(), "Duplicate SDK class")
            classes.update(indexed)
            owner.update({k:n for k in indexed})
        candidates, remove = graph_candidates(classes, tokens)
        require(all(owner[n] != PARTS[0] for n in remove), "Entry point selected for pruning")
        duplicates = dependency_inventory(classes, h["names"], d["names"])
        # Stock APK predates the private castvendor namespace. No arbitrary class
        # deletion is allowed; only synthetic lambdas with zero incoming references.
        for name in sorted(remove):
            classes[name][0].unlink()
        result = dict(parts)
        for n in PARTS[1:]:
            removed = {k for k in remove if owner[k]==n}
            if not removed:
                continue
            dest = work/("pruned-"+n)
            subprocess.run(["java","-Xmx900m","-cp",cp,"org.jf.smali.Main","assemble",
                            "-a","28","-j","1","-o",str(dest),str(work/n.removesuffix(".dex"))],check=True)
            result[n]=dest.read_bytes()
            emitted=disassemble(result[n], work/("check-"+n.removesuffix(".dex")), cp)
            expected={k for k in classes if owner[k]==n} - removed
            require(emitted.keys()==expected, "Unexpected emitted class changes: "+n)
            for k in sorted(expected):
                a=JUMBO.sub(rb"\1const-string",classes[k][1].encode())
                b=JUMBO.sub(rb"\1const-string",emitted[k][1].encode())
                require(a==b, "Unintended retained SDK code change: "+k)
        for n,data in result.items():
            info=dex_inventory(data)
            require(not ({t.lstrip("[") for t in info["types"]} & remove), "Removed class type remains: "+n)
            require(not (info["names"] & remove), "Removed class remains: "+n)
        require(result[PARTS[0]]==parts[PARTS[0]], "Cast entrypoint changed")
        if remove:
            output = io.BytesIO()
            with zipfile.ZipFile(output,"w") as z:
                for n in PARTS:
                    item=zipfile.ZipInfo(n,(2026,12,2,0,0,0))
                    item.compress_type=zipfile.ZIP_DEFLATED
                    item.external_attr=0o100644<<16
                    z.writestr(item,result[n],compresslevel=9)
            candidate_zip=output.getvalue()
            # Compression differences can outweigh a tiny change; retain original
            # if there is no actual archive size improvement.
            if len(candidate_zip)<len(initial_zip):
                archive.write_bytes(candidate_zip)
            else:
                result=dict(parts)
                remove=set()
        final = archive.read_bytes()
        before = {n:dex_inventory(b) for n,b in parts.items()}
        after = {n:dex_inventory(b) for n,b in result.items()}
        summary={"baseline_sdk_sha256":sha(initial_zip),"candidate_sdk_sha256":sha(final),
                 "before_zip_bytes":len(initial_zip),"after_zip_bytes":len(final),
                 "bytes_saved":len(initial_zip)-len(final),
                 "before_classes":sum(len(x["names"]) for x in before.values()),
                 "after_classes":sum(len(x["names"]) for x in after.values()),
                 "before_dex_bytes":sum(x["bytes"] for x in before.values()),
                 "after_dex_bytes":sum(x["bytes"] for x in after.values()),
                 "eligible_generated_classes":len(candidates),
                 "removed_classes":sorted(remove),"dependencies":duplicates,
                 "entrypoint_sha256":sha(parts[PARTS[0]]),
                 "part_sha256_before":{n:sha(b) for n,b in parts.items()},
                 "part_sha256_after":{n:sha(b) for n,b in result.items()},
                 "runtime_verified":False}
        report.write_text(json.dumps(summary,indent=2)+"\n",encoding="utf-8")
        print("Cast SDK audit:",json.dumps({k:v for k,v in summary.items() if k!="dependencies"},ensure_ascii=False),flush=True)
        print("Relocated counterpart inventory:",len(duplicates["unrelocated_counterparts"]),flush=True)
