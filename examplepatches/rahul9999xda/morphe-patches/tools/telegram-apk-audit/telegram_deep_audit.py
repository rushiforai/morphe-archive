#!/usr/bin/env python3
"""Deep source + clean-DEX audit for Morphe patches. Python stdlib; no patched APK required."""
from __future__ import annotations
import argparse, hashlib, importlib.util, json, re, sys
from pathlib import Path

def balanced(text, start):
    depth=0; quote=None; escaped=False
    for i in range(start,len(text)):
        c=text[i]
        if quote:
            if escaped: escaped=False
            elif c=="\\": escaped=True
            elif c==quote: quote=None
        elif c in "\"'": quote=c
        elif c=="(": depth+=1
        elif c==")":
            depth-=1
            if depth==0: return i
    return -1

def quoted(expr): return re.findall(r'"((?:\\.|[^"\\])*)"',expr)

def inventory(root):
    files=list(root.rglob("*.kt"))+list(root.rglob("*.java"))
    decl=[]; names={}; unresolved=[]
    for f in files:
        try: src=f.read_text(encoding="utf-8")
        except (OSError,UnicodeError): continue
        for m in re.finditer(r"\b(?:val|var)\s+([A-Za-z_]\w*Fingerprint)\s*=\s*Fingerprint\s*\(",src):
            op=src.find("(",m.start()); end=balanced(src,op)
            if end<0:
                decl.append({"name":m.group(1),"file":str(f),"line":src.count("\n",0,m.start())+1,"parse_error":True}); continue
            body=src[op+1:end]
            def arg(k):
                x=re.search(r"\b"+k+r"\s*=\s*([^,\n]+)",body)
                return x.group(1).strip() if x else None
            owner,name,ret=(arg(k) for k in ("definingClass","name","returnType"))
            pm=re.search(r"\bparameters\s*=\s*listOf\s*\((.*?)\)",body,re.S)
            params=quoted(pm.group(1)) if pm else ([] if "emptyList()" in body else None)
            desc=None
            if owner and name and ret and params is not None:
                o,n,r=quoted(owner),quoted(name),quoted(ret)
                if len(o)==len(n)==len(r)==1: desc=f"{o[0]}->{n[0]}({''.join(params)}){r[0]}"
            prior=src[max(0,m.start()-450):m.start()].lower()
            nm=m.group(1)
            generation="legacy" if "legacy" in nm.lower() or "legacy" in prior[-250:] else ("current" if re.search(r"13[._]?\d|current|r8",nm.lower()) else "unclassified")
            decl.append({"name":nm,"file":str(f),"line":src.count("\n",0,m.start())+1,"generation":generation,
                         "descriptor":desc,"filters_or_custom":("filters" in body or "custom" in body)})
            names.setdefault(nm,[]).append(str(f))
    duplicates={k:v for k,v in names.items() if len(v)>1}
    declared=set(names)
    for f in files:
        if not f.name.endswith("Patch.kt"): continue
        try: src=f.read_text(encoding="utf-8")
        except (OSError,UnicodeError): continue
        imports=set(re.findall(r"^\s*import\s+[\w.]+\.([A-Za-z_]\w*Fingerprint)\s*$",src,re.M))
        refs=set(re.findall(r"\b([A-Za-z_]\w*Fingerprint)\b",src))
        for n in sorted(refs-declared-imports): unresolved.append({"file":str(f),"name":n,"kind":"unresolved-reference"})
        for n in sorted(imports-declared): unresolved.append({"file":str(f),"name":n,"kind":"import-not-declared-in-tree"})
    sigs={}
    for d in decl:
        if d.get("descriptor"): sigs.setdefault(d["descriptor"],[]).append(d["name"])
    return {"files_scanned":len(files),"fingerprints":decl,"duplicate_names":duplicates,
            "duplicate_signatures":{k:v for k,v in sigs.items() if len(v)>1},"unresolved_references":unresolved}

def dex_module():
    p=Path(__file__).resolve().parent/"telegram_dex_audit.py"
    spec=importlib.util.spec_from_file_location("telegram_dex_audit",p)
    if not spec or not spec.loader: raise RuntimeError("Cannot load telegram_dex_audit.py")
    mod=importlib.util.module_from_spec(spec); spec.loader.exec_module(mod); return mod

def words(desc):
    n=i=0
    while i<len(desc):
        while i<len(desc) and desc[i]=="[": i+=1
        if i>=len(desc): break
        if desc[i]=="L":
            e=desc.find(";",i)
            if e<0: raise ValueError("invalid object descriptor")
            n+=1; i=e+1
        elif desc[i] in "JD": n+=2; i+=1
        else: n+=1; i+=1
    return n

def audit_apk(arg, inv):
    label,path_s=arg.split("=",1) if "=" in arg else (Path(arg).name,arg)
    path=Path(path_s); mod=dex_module(); dexes=mod.load(path)
    methods=[m for d in dexes for m in d.methods]; defs={}
    for m in methods: defs.setdefault(m[0],[]).append(m)
    resolution=[]
    for fp in inv["fingerprints"]:
        desc=fp.get("descriptor")
        if not desc: continue
        try: target=mod.parse_method(desc)
        except Exception: continue
        hits=[d.label for d in dexes for m in d.methods if m[0]==target]
        resolution.append({"fingerprint":fp["name"],"generation":fp["generation"],"descriptor":desc,"matches":len(hits),"dex":hits})
    input_errors=[]; invoke_errors=[]
    for dex in dexes:
        for method,flags,code in dex.methods:
            if code is None: continue
            expected=words("".join(method[3]))+(0 if flags&0x8 else 1)
            if code["ins"]!=expected:
                input_errors.append({"method":f"{method[0]}->{method[1]}","actual":code["ins"],"expected":expected})
            try:
                for off,op,target,regs in dex.invokes(code):
                    bad=[r for r in regs if r<0 or r>=code["registers"]]
                    if bad: invoke_errors.append({"method":f"{method[0]}->{method[1]}","offset":off,"issue":"register-range","bad":bad})
                    td=defs.get(target,[])
                    if len(td)==1:
                        need=words("".join(target[3]))+(0 if td[0][1]&0x8 else 1)
                        if op not in (0xfa,0xfb,0xfc,0xfd) and len(regs)!=need:
                            invoke_errors.append({"method":f"{method[0]}->{method[1]}","offset":off,
                                "target":f"{target[0]}->{target[1]}","issue":"argument-word-count","actual":len(regs),"expected":need})
                        if op not in (0xfa,0xfb,0xfc,0xfd):
                            pos=0 if td[0][1]&0x8 else 1
                            for parameter in target[3]:
                                if parameter in ("J","D"):
                                    if pos+1>=len(regs) or regs[pos+1]!=regs[pos]+1:
                                        invoke_errors.append({"method":f"{method[0]}->{method[1]}","offset":off,
                                            "target":f"{target[0]}->{target[1]}","issue":"wide-argument-pair",
                                            "registers":regs[pos:pos+2]})
                                    pos+=2
                                else: pos+=1
            except Exception as e:
                invoke_errors.append({"method":f"{method[0]}->{method[1]}","issue":"decode","detail":str(e)})
    return {"variant":label,"apk":str(path),"sha256":hashlib.sha256(path.read_bytes()).hexdigest(),
            "dex_count":len(dexes),"fingerprint_resolution":resolution,
            "missing_or_ambiguous":[x for x in resolution if x["matches"]!=1],
            "method_input_word_errors":input_errors,"invoke_register_errors":invoke_errors}

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("--source-root",type=Path,required=True)
    p.add_argument("--apk",action="append",default=[],metavar="[VARIANT=]APK")
    p.add_argument("--json",type=Path)
    p.add_argument("--strict",action="store_true")
    a=p.parse_args(); inv=inventory(a.source_root)
    report={"source":inv,"dex":[],"manual_review_required":[
        "Validate fingerprint filters/custom predicates against semantic method bodies and callers.",
        "Review instruction order, branch/payload offsets, try/catch ranges, register types and wide pairs.",
        "Review move-result adjacency, invoke receiver/argument meaning, and return type/control flow.",
        "Static matching does not prove patch semantics or runtime correctness."]}
    for item in a.apk: report["dex"].append(audit_apk(item,inv))
    print(f"Source files={inv['files_scanned']} fingerprints={len(inv['fingerprints'])}")
    print(f"Duplicate names={len(inv['duplicate_names'])}; duplicate signatures={len(inv['duplicate_signatures'])}; unresolved refs={len(inv['unresolved_references'])}")
    for d in report["dex"]:
        print(f"{d['variant']}: DEX={d['dex_count']} SHA256={d['sha256']} fingerprints={len(d['fingerprint_resolution'])} missing/ambiguous={len(d['missing_or_ambiguous'])} input-word-errors={len(d['method_input_word_errors'])} invoke-errors={len(d['invoke_register_errors'])}")
        for x in d["missing_or_ambiguous"]: print(f"  {x['matches']} matches: {x['fingerprint']} {x['descriptor']}")
    if inv["duplicate_names"]: print("DUPLICATE NAMES",json.dumps(inv["duplicate_names"],sort_keys=True))
    if inv["duplicate_signatures"]: print("DUPLICATE SIGNATURES",json.dumps(inv["duplicate_signatures"],sort_keys=True))
    if inv["unresolved_references"]: print("UNRESOLVED REFERENCES",json.dumps(inv["unresolved_references"],sort_keys=True))
    if a.json: a.json.parent.mkdir(parents=True,exist_ok=True); a.json.write_text(json.dumps(report,indent=2),encoding="utf-8")
    bad=bool(inv["duplicate_names"] or inv["duplicate_signatures"] or inv["unresolved_references"])
    bad=bad or any(d["missing_or_ambiguous"] or d["method_input_word_errors"] or d["invoke_register_errors"] for d in report["dex"])
    return 1 if a.strict and bad else 0
if __name__=="__main__": sys.exit(main())
