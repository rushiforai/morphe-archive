#!/usr/bin/env python3
"""NetMonster patch fingerprint validator — replays the patcher's predicates at smali level.

Usage: validate_fingerprints.py <disasm_root>   (root containing smali*/ dirs from `apktool d`)
Mirrors patches/netmonster predicates: premium emit (Adapty dual-check + exactly-one Boolean boxing),
premium card composable (OffsetDateTime-first param + toInstant + SimpleDateFormat ctor),
PairIP LicenseClient stub targets, and the repo-ctor anchors (msfType/premiumField/paid-flag/return).
Reports ALL candidates with the discriminating counts, so decoys are visible, not hidden.
"""
import re
import sys
import pathlib

SUB = "Lcom/adapty/models/AdaptyProfile$Subscription;"


def parse_params(desc):
    """Split a smali method descriptor's param part into type tokens."""
    inner = desc[desc.index("(") + 1: desc.index(")")]
    types, i = [], 0
    prim = {"V", "Z", "B", "S", "I", "J", "F", "D", "C"}
    while i < len(inner):
        arr = 0
        while inner.startswith("[", i):
            arr += 1
            i += 1
        if i < len(inner) and inner[i] == "L":
            j = inner.index(";", i)
            t = inner[i: j + 1]
            i = j + 1
        else:
            t = inner[i]
            i += 1
        types.append(("[" * arr) + t)
    ret = desc[desc.index(")") + 1:]
    return types, ret


def methods_of(root):
    """Yield (class_type, smali_path, name, param_types, ret, registers, body_lines) for every method."""
    for sm in root.glob("smali*/*.smali") if False else sorted(root.glob("smali*")):
        pass
    for sdir in sorted(p for p in root.iterdir() if p.is_dir() and p.name.startswith("smali")):
        for path in sdir.rglob("*.smali"):
            cls = "L" + str(path.relative_to(sdir)).replace("\\", "/")[:-6] + ";"
            name = desc = None
            regs = None
            body = []
            in_method = False
            for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
                s = line.strip()
                if not in_method and s.startswith(".method"):
                    m = re.search(r"\.method\s+.*?([A-Za-z0-9_$<>]+)\(", s)
                    if m:
                        name = m.group(1)
                        desc = s[s.index("("):]
                        params, ret = parse_params(desc)
                        in_method = True
                        regs = None
                        body = []
                elif in_method:
                    if s.startswith(".registers") or s.startswith(".locals"):
                        regs = int(s.split()[-1])
                    elif s == ".end method":
                        yield cls, str(path), name, params, ret, regs, body
                        in_method = False
                    else:
                        body.append(s)


def main():
    root = pathlib.Path(sys.argv[1])
    report = {"emit_candidates": [], "card_candidates": [], "license_client": None}
    all_methods = list(methods_of(root))

    # 1) premium emit: name emit (Object[;Continuation])Object + both Adapty checks + boxing count
    emits = []
    for cls, path, name, params, ret, regs, body in all_methods:
        if name != "emit" or ret != "Ljava/lang/Object;" or not params or params[0] != "Ljava/lang/Object;":
            continue
        if len(params) not in (1, 2):
            continue
        text = "\n".join(body)
        if SUB + "->isActive" not in text and SUB + ";\n" not in text:
            pass
        has_active = re.search(re.escape(SUB[:-1]) + r";?->isActive", text) or \
                     re.search(r"AdaptyProfile\$Subscription;->isActive", text)
        has_grace = re.search(r"AdaptyProfile\$Subscription;->isInGracePeriod", text)
        if not (has_active and has_grace):
            continue
        box = text.count("Ljava/lang/Boolean;->valueOf(Z)")
        emits.append({"cls": cls, "path": path, "boxing": box})
    report["emit_candidates"] = emits
    chosen = [e for e in emits if e["boxing"] == 1]
    if not emits:
        print("EMIT candidates: NONE")
    else:
        for e in emits:
            tag = " <== SELECTED" if e["boxing"] == 1 else ""
            print(f"EMIT candidate: {e['cls']} boxing={e['boxing']}{tag}")

    # 2) derive repo anchors from the chosen emit
    if chosen:
        e = chosen[0]
        epath = pathlib.Path(e["path"])
        body = []
        # re-read the chosen emit body
        for cls, path, name, params, ret, regs, b in all_methods:
            if path == e["path"] and name == "emit" and b:
                body = b
        text = "\n".join(body)
        m = re.search(r"L([^;]+);->compareAndSet\(Ljava/lang/Object;Ljava/lang/Object;\)Z", text)
        if m:
            msf = "L" + m.group(1) + ";"
            route = "compareAndSet"
        else:
            m2 = [r"L([^;]+);->\w+\(Ljava/lang/Object;\)V" for _ in [0]]
            found = None
            for mm in re.finditer(r"(L[^;]+);->\w+\(Ljava/lang/Object;\)V", text):
                clsref = mm.group(1)
                if clsref != "Ljava/lang/Boolean;":
                    found = mm.group(0)
                    msf = clsref
                    break
            route = "value-setter fallback" if found else "FAILED"
            m = found
        print(f"MSF route: {route} -> msfType={msf if m else 'UNRESOLVED'}")
        fld = re.search(r"iget-object\s+v\d+,\s*[vp]\d+,\s*(L[^;]+);->(\w+):" + re.escape(msf if m else "@NOMATCH@"), text)
        if fld:
            repo, field = fld.group(1), fld.group(2)
            print(f"PREMIUM FIELD: {repo}->{field}:{msf}")
            # repo ctor anchors
            repo_methods = [x for x in all_methods if x[0] == repo]
            ctor = next((x for x in repo_methods if x[2] == "<init>" and
                         any("setOnProfileUpdatedListener" in l for l in x[6])), None) or \
                   next((x for x in repo_methods if x[2] == "<init>" and x[6]), None)
            if ctor:
                ctext = "\n".join(ctor[6])
                nflags = ctext.count("iget-boolean ")
                nret = ctext.count("\nreturn-void") + (1 if ctext.endswith("return-void") else 0)
                setter = re.search(r"(L[^;]+);->(\w+)\(Ljava/lang/Object;\)V", text)
                print(f"REPO CTOR: found in {ctor[1]} iget-boolean count={nflags} (need 1) return-void present={nret >= 1}")
            else:
                print("REPO CTOR: NOT FOUND")
        else:
            print(f"PREMIUM FIELD: NOT FOUND via iget-object against {msf if m else '?'}")

    # 3) card composable candidates
    for cls, path, name, params, ret, regs, body in all_methods:
        if ret != "V" or not params or params[0] != "Ljava/time/OffsetDateTime;":
            continue
        text = "\n".join(body)
        if "OffsetDateTime;->toInstant" in text and "SimpleDateFormat;-><init>" in text:
            nparams = len(params)
            scratch = (regs or 0) - nparams
            report["card_candidates"].append({"cls": cls, "name": name, "regs": regs,
                                              "params": nparams, "scratch": scratch})
    print(f"CARD candidates: {len(report['card_candidates'])} -> " +
          "; ".join(f"{c['cls']}->{c['name']} scratch={c['scratch']}" for c in report["card_candidates"]))

    # 4) PairIP LicenseClient
    lc = list(root.glob("smali*/com/pairip/licensecheck/LicenseClient.smali"))
    if lc:
        text = pathlib.Path(lc[0]).read_text(errors="replace")
        pw = "startPaywallActivity(Landroid/app/PendingIntent;)V" in text
        ed = "startErrorDialogActivity()V" in text
        print(f"LICENSE CLIENT: present, startPaywallActivity={pw}, startErrorDialogActivity={ed}")
    else:
        print("LICENSE CLIENT: ABSENT (patch is a no-op here)")


if __name__ == "__main__":
    main()
