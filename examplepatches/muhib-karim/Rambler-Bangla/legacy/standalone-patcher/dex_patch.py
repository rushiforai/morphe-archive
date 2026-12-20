#!/usr/bin/env python3
"""Fail-closed, fingerprint-guarded smali patcher for Gboard Rambler Lite Bengali script patch. GPL-3.0."""
import argparse, hashlib, json, os, re, shutil, subprocess, sys, zipfile

EXT_DEFAULT = "Lcom/akshaykadam/pixelboard/extension/ramblerlite/GboardRamblerLiteScriptRuntime;"
RULE_HOOK, PROMPT_HOOK = "selectHinglishOverrideRule", "rewriteCleanupPromptScriptGate"
STRING_REPLACE = "Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;"
DEX_MAGIC = b"dex\n"
REPO_ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SIG_ENTRY_RE = re.compile(r"^META-INF/(MANIFEST\.MF|[^/]+\.(SF|RSA|DSA|EC))$", re.IGNORECASE)
UNICODE_ESC_RE = re.compile(r"[0-9a-fA-F]{4}")
CONST_RE = re.compile(r'^(?P<indent>\s*)const-string(?:/jumbo)?\s+(?P<reg>[vp]\d+),\s*"(?P<body>(?:[^"\\]|\\.)*)"\s*$')
INVOKE_RE = re.compile(r'^\s*invoke-\w+(?:/range)?\s*\{(?P<regs>[^}]*)\},\s*(?P<ref>\S+)\s*$')
RANGE_RE = re.compile(r'^\s*(?P<p0>[vp])(?P<n0>\d+)\s*\.\.\s*(?P<p1>[vp])(?P<n1>\d+)\s*$')
_SMALI_ESC = {"n": "\n", "r": "\r", "t": "\t", "b": "\b", "f": "\f", "\\": "\\", '"': '"', "'": "'"}

class PatchError(Exception):
    pass

def _dex_index(name):
    m = re.fullmatch(r"classes(\d*)\.dex", name)
    return 0 if not m else int(m.group(1) or 1)

def run(cmd):
    proc = subprocess.run(cmd, capture_output=True, text=True)
    if proc.returncode != 0: raise PatchError("command failed: %s\n%s%s" % (" ".join(cmd), proc.stdout, proc.stderr))
    return proc.stdout

def smali_prefix(kind, jar):
    java = os.path.join(os.environ["JAVA_HOME"], "bin", "java") if os.environ.get("JAVA_HOME") else "java"
    cp = os.environ.get("SMALI_CP")
    main = "org.jf.baksmali.Main" if kind == "baksmali" else "org.jf.smali.Main"
    return [java, "-cp", cp, main] if cp else [java, "-jar", jar]

def smali_class_path(class_type):
    return class_type.strip()[1:-1] + ".smali"

def smali_unescape(s):
    out, i = [], 0
    while i < len(s):
        c = s[i]; i += 1
        if c != "\\": out.append(c); continue
        if i >= len(s): raise PatchError("trailing backslash in smali string")
        e = s[i]; i += 1
        if e == "u":
            digits = s[i:i + 4]
            if not UNICODE_ESC_RE.fullmatch(digits): raise PatchError("malformed \\u escape: \\u%s" % digits)
            out.append(chr(int(digits, 16))); i += 4
        elif e in _SMALI_ESC: out.append(_SMALI_ESC[e])
        else: raise PatchError("unsupported smali escape: \\%s" % e)
    return "".join(out)

def parse_const_string(line):
    m = CONST_RE.match(line)
    return (m.group("reg"), smali_unescape(m.group("body"))) if m else None

def parse_invoke(line):
    m = INVOKE_RE.match(line)
    if not m: return None
    body = m.group("regs")
    if ".." in body:
        r = RANGE_RE.match(body)
        if not r: raise PatchError("malformed register range {%s}" % body.strip())
        if r.group("p0") != r.group("p1"): raise PatchError("mixed v/p register range {%s}" % body.strip())
        n0, n1 = int(r.group("n0")), int(r.group("n1"))
        if n1 < n0: raise PatchError("descending register range {%s}" % body.strip())
        regs = ["%s%d" % (r.group("p0"), n) for n in range(n0, n1 + 1)]
    else:
        regs = [x.strip() for x in body.split(",") if x.strip()]
    return regs, m.group("ref")

def sha256_text(s):
    return hashlib.sha256(s.encode("utf-8")).hexdigest()

def method_bounds(lines, name, proto):
    start, target = None, name + proto
    for i, line in enumerate(lines):
        if line.startswith(".method") and line.split()[-1] == target:
            if start is not None: raise PatchError("duplicate method %s" % target)
            start = i
        elif start is not None and line.strip() == ".end method":
            return start, i
    raise PatchError("method %s not found" % target)

def param_slots(proto, is_static):
    params, slots, i = proto[1:proto.index(")")], (0 if is_static else 1), 0
    while i < len(params):
        c = params[i]
        if c == "[":
            while params[i] == "[": i += 1
            i = params.index(";", i) + 1 if params[i] == "L" else i + 1; slots += 1
        elif c == "L": i = params.index(";", i) + 1; slots += 1
        else: slots += 2 if c in "JD" else 1; i += 1
    return slots

def bump_locals(lines, mstart, extra, proto, is_static):
    """Raise the method's local register window; returns first temp vN."""
    for i in range(mstart, len(lines)):
        s = lines[i].strip()
        if s.startswith((".locals", ".registers")):
            n = int(s.split()[1])
            base = n if s.startswith(".locals") else n - param_slots(proto, is_static)
            lines[i] = "%s.locals %d" % (lines[i][:len(lines[i]) - len(lines[i].lstrip())], base + extra)
            return base
        if s.startswith(".end method"): break
    raise PatchError("no .locals/.registers in method")

class Profile:
    def __init__(self, path):
        with open(path, encoding="utf-8") as fh: self.raw = json.load(fh)
        self.methods, self.fingerprints, self.anchors = self.raw["methods"], self.raw["fingerprints"], self.raw["anchors"]
        self.ext_class = self.raw.get("extension_class", EXT_DEFAULT)

    def method(self, key):
        m = self.methods[key]
        return m["class"], m["name"], m["signature"]

def disassemble_all(apk, workdir, baksmali_jar):
    dexes = []
    with zipfile.ZipFile(apk) as zf:
        for name in sorted((n for n in zf.namelist() if re.fullmatch(r"classes(\d*)\.dex", n)), key=lambda n: (len(n), n)):
            out, tmp = os.path.join(workdir, name.replace(".dex", "")), os.path.join(workdir, name)
            with open(tmp, "wb") as fh: fh.write(zf.read(name))
            run(smali_prefix("baksmali", baksmali_jar) + ["d", tmp, "-o", out])
            dexes.append((name, out))
    if not dexes: raise PatchError("no classes*.dex entries in %s" % apk)
    return dexes

def scan_fingerprints(dexes, fingerprints):
    """Locate every const-string whose sha256 matches a known fingerprint."""
    hits = {k: [] for k in fingerprints}
    for dex_name, ddir in dexes:
        for root, _dirs, files in os.walk(ddir):
            for fn in files:
                if not fn.endswith(".smali"): continue
                path = os.path.join(root, fn)
                with open(path, encoding="utf-8") as fh: lines = fh.read().splitlines()
                mstart = msig = None
                for idx, line in enumerate(lines):
                    if line.startswith(".method"): mstart, msig = idx, line.split(None, 1)[1].strip()
                    elif line.strip() == ".end method": mstart = None
                    parsed = parse_const_string(line)
                    if not parsed: continue
                    try: digest = sha256_text(parsed[1])
                    except UnicodeEncodeError as exc: raise PatchError("surrogate escape at %s:%d" % (path, idx + 1)) from exc
                    for key, fp in fingerprints.items():
                        if digest == fp["sha256"]:
                            hits[key].append({"dex": dex_name, "file": path, "line": idx + 1, "method": msig, "method_line": mstart})
    return hits

def _find_method(dexes, cls, name, proto):
    for dex_name, ddir in dexes:
        path = os.path.join(ddir, smali_class_path(cls))
        if not os.path.exists(path): continue
        with open(path, encoding="utf-8") as fh: lines = fh.read().splitlines()
        try: return (dex_name, ddir, path, lines, *method_bounds(lines, name, proto))
        except PatchError: continue
    return None

def analyze(apk, profile, workdir, baksmali_jar):
    dexes = disassemble_all(apk, workdir, baksmali_jar)
    report = {"apk": apk, "dexes": [d for d, _ in dexes], "fingerprint_hits": scan_fingerprints(dexes, profile.fingerprints), "methods": {}}
    for key in profile.methods:
        found = _find_method(dexes, *profile.method(key))
        if not found: report["methods"][key] = {"error": "not found"}; continue
        dex_name, _ddir, path, lines, start, end = found
        consts = [{"line": i + 1, "reg": p[0], "sha256": sha256_text(p[1]), "preview": p[1][:60]}
                  for i in range(start, end + 1) if (p := parse_const_string(lines[i]))]
        report["methods"][key] = {"dex": dex_name, "file": path, "lines": [start + 1, end + 1], "const_strings": consts}
    return report

def find_enabled_languages_site(lines, mstart, mend, placeholder):
    """Locate .replace("{ENABLED_LANGUAGES}", langs) -> (langs_reg, result_reg, insert_idx)."""
    hit = next(((i, p[0]) for i in range(mstart, mend + 1) if (p := parse_const_string(lines[i])) and p[1] == placeholder), None)
    if not hit: raise PatchError("placeholder const-string %r not found in method" % placeholder)
    const_idx, const_reg = hit
    for i in range(const_idx + 1, mend + 1):
        inv = parse_invoke(lines[i])
        if inv and inv[1] == STRING_REPLACE and len(inv[0]) == 3 and inv[0][1] == const_reg:
            for j in range(i + 1, min(i + 4, mend + 1)):
                if (m := re.match(r"^\s*move-result-object\s+([vp]\d+)\s*$", lines[j])): return inv[0][2], m.group(1), j
            raise PatchError("no move-result-object after String.replace")
    raise PatchError("no String.replace using %s after placeholder load" % const_reg)

def hook_snippet(temp0, src_reg, langs_reg, ext, hook):
    temp1 = "v%d" % (int(temp0[1:]) + 1)
    return ["    move-object/from16 %s, %s" % (temp0, src_reg), "    move-object/from16 %s, %s" % (temp1, langs_reg),
            "    invoke-static/range {%s .. %s}, %s->%s(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;" % (temp0, temp1, ext, hook),
            "    move-result-object %s" % temp0, "    move-object/from16 %s, %s" % (src_reg, temp0)]

def patch_method(lines, profile, fingerprints_ok):
    _cls, name, proto = profile.method("cleanup_builder")
    mstart, mend = method_bounds(lines, name, proto)
    is_static, ext = bool(re.search(r"\bstatic\b", lines[mstart])), profile.ext_class
    if any(ext in l for l in lines[mstart:mend + 1]): raise PatchError("method already references the extension runtime (already patched?)")
    langs_reg, result_reg, replace_end = find_enabled_languages_site(lines, mstart, mend, profile.anchors["enabled_languages_placeholder"])
    if result_reg == langs_reg: raise PatchError("String.replace result register %s is also the enabled-languages register; aborting fail-closed." % result_reg)
    rule_fp = profile.fingerprints["hinglish_override_rule"]["sha256"]
    rule_hit = next(((i, p[0]) for i in range(mstart, mend + 1) if (p := parse_const_string(lines[i])) and sha256_text(p[1]) == rule_fp), None)
    if rule_hit is None: raise PatchError("stock Hinglish override const-string not found (fingerprint %s)" % rule_fp)
    rule_idx, rule_reg = rule_hit
    if rule_idx < replace_end: raise PatchError("stock override rule loads BEFORE {ENABLED_LANGUAGES}; aborting fail-closed.")
    base = bump_locals(lines, mstart, 3, proto, is_static)
    if base + 2 > 255: raise PatchError("method uses too many registers for 8-bit temps")
    saved_langs, temp0 = "v%d" % base, "v%d" % (base + 1)
    # Insert Hook B first so Hook A's earlier line index stays valid.
    lines[rule_idx + 1:rule_idx + 1] = hook_snippet(temp0, rule_reg, saved_langs, ext, RULE_HOOK)
    lines[replace_end + 1:replace_end + 1] = ["    move-object/from16 %s, %s" % (saved_langs, langs_reg)] + hook_snippet(temp0, result_reg, langs_reg, ext, PROMPT_HOOK)
    return lines

def verify_prompt_owner(lines_by_class, profile):
    cls, name, proto = profile.method("prompt_owner")
    path_lines = lines_by_class.get(cls)
    if path_lines is None: raise PatchError("prompt owner class %s not found" % cls)
    mstart, mend = method_bounds(path_lines, name, proto)
    fp = profile.fingerprints["lite_cleanup_prompt"]["sha256"]
    if any((p := parse_const_string(path_lines[i])) and sha256_text(p[1]) == fp for i in range(mstart, mend + 1)): return True
    raise PatchError("Lite cleanup prompt fingerprint %s not found in %s->%s" % (fp, cls, name))

def check_extension_dex(path):
    if path is None: return
    if not os.path.isfile(path): raise PatchError("--extension-dex %s is not a file" % path)
    try:
        with open(path, "rb") as fh: magic = fh.read(len(DEX_MAGIC))
    except OSError as exc: raise PatchError("--extension-dex %s cannot be read: %s" % (path, exc))
    if magic != DEX_MAGIC: raise PatchError("--extension-dex %s is not a DEX file" % path)

def check_workdir(workdir):
    """Refuse a scratch directory whose deletion would destroy cwd, repo, or HOME."""
    wd = os.path.realpath(workdir)
    prefix = wd.rstrip(os.sep) + os.sep
    for label, path in (("current directory", os.getcwd()), ("repository root", REPO_ROOT), ("home directory", os.path.expanduser("~"))):
        real = os.path.realpath(path)
        if real == wd or real.startswith(prefix): raise PatchError("--workdir %s is or contains the %s (%s)" % (workdir, label, real))

def write_output_apk(apk, out_apk, dex_name, new_dex, extension_dex=None, extension_name=None):
    tmp_out = "%s.partial-%d" % (out_apk, os.getpid())
    try:
        with zipfile.ZipFile(apk) as zin, zipfile.ZipFile(tmp_out, "w", zipfile.ZIP_DEFLATED) as zout:
            for item in zin.infolist():
                if SIG_ENTRY_RE.match(item.filename): continue
                if item.filename == dex_name:
                    with open(new_dex, "rb") as fh: zout.writestr(item.filename, fh.read())
                else: zout.writestr(item, zin.read(item.filename))
            if extension_dex is not None:
                with open(extension_dex, "rb") as fh: zout.writestr(extension_name, fh.read())
        os.replace(tmp_out, out_apk)
    except BaseException:
        try: os.unlink(tmp_out)
        except OSError: pass
        raise

def patch(apk, out_apk, profile, workdir, baksmali_jar, smali_jar, extension_dex=None):
    check_extension_dex(extension_dex)
    dexes = disassemble_all(apk, workdir, baksmali_jar)
    hits = scan_fingerprints(dexes, profile.fingerprints)
    for key, fp in profile.fingerprints.items():
        if not hits[key]: raise PatchError("fingerprint %s (%s) not found in APK" % (fp["sha256"], key))
    cls, name, proto = profile.method("cleanup_builder")
    target = _find_method(dexes, cls, name, proto)
    if target is None: raise PatchError("cleanup builder %s->%s%s not found" % (cls, name, proto))
    dex_name, ddir, path, lines, _s, _e = target
    pcls, pname, pproto = profile.method("prompt_owner")
    owner = _find_method(dexes, pcls, pname, pproto)
    verify_prompt_owner({pcls: owner[3]} if owner else {}, profile)
    with open(path, "w", encoding="utf-8") as fh: fh.write("\n".join(patch_method(lines, profile, hits)) + "\n")
    new_dex = os.path.join(workdir, "patched-" + dex_name)
    run(smali_prefix("smali", smali_jar) + ["a", ddir, "-o", new_dex])
    write_output_apk(apk, out_apk, dex_name, new_dex, extension_dex, "classes%d.dex" % (max((_dex_index(d) for d, _ in dexes), default=1) + 1))
    return {"patched_dex": dex_name, "out": out_apk, "extension_dex": extension_dex}

def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("command", choices=["analyze", "patch"])
    ap.add_argument("--apk", required=True); ap.add_argument("--out"); ap.add_argument("--profile", required=True)
    ap.add_argument("--workdir", default="/tmp/dex-patch-work")
    ap.add_argument("--baksmali-jar", default=os.environ.get("BAKSMALI_JAR", "tools/baksmali-2.5.2.jar"))
    ap.add_argument("--smali-jar", default=os.environ.get("SMALI_JAR", "tools/smali-2.5.2.jar"))
    ap.add_argument("--extension-dex")
    args = ap.parse_args(argv)
    try:
        if args.command == "patch":
            if not args.out: ap.error("patch requires --out")
            check_extension_dex(args.extension_dex)
        check_workdir(args.workdir)
        profile = Profile(args.profile)
        if os.path.isdir(args.workdir): shutil.rmtree(args.workdir)
        os.makedirs(args.workdir)
        res = analyze(args.apk, profile, args.workdir, args.baksmali_jar) if args.command == "analyze" else patch(
            args.apk, args.out, profile, args.workdir, args.baksmali_jar, args.smali_jar, args.extension_dex)
        print(json.dumps(res, indent=2, ensure_ascii=args.command != "analyze"))
        return 0
    except PatchError as exc:
        print("FAIL-CLOSED ABORT: %s" % exc, file=sys.stderr); return 2

if __name__ == "__main__":
    sys.exit(main())
