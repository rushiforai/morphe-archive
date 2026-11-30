"""CD step "static": checks that need no build and no device (about 5 seconds).

    python scripts/cd/static_checks.py

1. js2java: every src/main/js/*.js matches the SCRIPT string of its Java file (an edited .js
   that was not converted, or a SCRIPT hand-edited in Java, ships something else than the source).
2. JS syntax of every script as it ships (the SCRIPT strings of the Java files, after Java
   unescaping): `node --check`, or the Python package esprima when there is no node; skipped
   (warning) locally without either, never skipped on CI.
3. App modules: every __htcR('name') of the scripts is in the module table of each supported app
   version in AppInfo.java (a missing or renamed module makes a script log "modules not found" and
   do nothing, silently, as happened when the app went to 3.0.0); no hard-coded __r(<id>).
"""
import json
import os
import re
import shutil
import sys
import tempfile

sys.dont_write_bytecode = True  # no scripts/__pycache__ from importing js2java
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
from common import BUILD, IS_CI, JAVA_DIR, JS_DIR, ROOT, Step, run  # noqa: E402
import js2java  # noqa: E402  (scripts/js2java.py)

APP_INFO = os.path.join(JAVA_DIR, "app", "hoitruyenchu", "extension", "itruyenchu", "patches", "shared",
                        "AppInfo.java")
# Modules that exist only in some app versions; scripts must check for null before using them.
VERSION_ONLY = {"s3": "getDataFromS3, app 3.0.0 only (TitlesScript checks it)"}


def java_scripts():
    """{java relative path: shipped JS} for every Java file with a SCRIPT block."""
    out = {}
    for base, _, files in os.walk(JAVA_DIR):
        for f in files:
            if not f.endswith(".java"):
                continue
            path = os.path.join(base, f)
            src = open(path, encoding="utf-8").read()
            m = js2java.BLOCK.search(src)
            if m:
                parts = re.findall(r'\+ "(.*)"', m.group(2) + m.group(3))
                out[os.path.relpath(path, JAVA_DIR).replace(os.sep, "/")] = "".join(
                    js2java.unescape(p) for p in parts)
    return out


def check_js2java(step):
    os.makedirs(BUILD, exist_ok=True)
    tmp = tempfile.mkdtemp(prefix="js2java-", dir=BUILD)  # same drive as ROOT (js2java prints relpaths)
    try:
        copy = os.path.join(tmp, "java")
        shutil.copytree(JAVA_DIR, copy)
        js2java.JAVA_DIR = copy
        sources = sorted(f for f in os.listdir(JS_DIR) if f.endswith(".js"))
        for name in sources:
            js_path = os.path.join(JS_DIR, name)
            first = open(js_path, encoding="utf-8").readline()
            rel = first[len("// java: "):].strip() if first.startswith("// java: ") else None
            if not rel:
                step.fail(f"js2java {name}", "first line must be '// java: <path of the Java file>'")
                continue
            try:
                devnull = open(os.devnull, "w")
                saved, sys.stdout = sys.stdout, devnull
                try:
                    js2java.generate(js_path)
                finally:
                    sys.stdout = saved
                    devnull.close()
            except SystemExit as e:
                step.fail(f"js2java {name}", str(e))
                continue
            before = open(os.path.join(JAVA_DIR, rel), encoding="utf-8").read()
            after = open(os.path.join(copy, rel), encoding="utf-8").read()
            step.check(before == after, f"js2java {name}",
                       "matches " + os.path.basename(rel) if before == after else
                       f"{os.path.basename(rel)} differs from {name}: run `python scripts/js2java.py` "
                       "(or the Java SCRIPT was edited by hand: edit the .js instead)")
    finally:
        js2java.JAVA_DIR = os.path.join(ROOT, "extensions", "itruyenchu", "src", "main", "java")
        shutil.rmtree(tmp, ignore_errors=True)


def syntax_checker():
    node = shutil.which("node")
    if node:
        return "node", lambda path: run([node, "--check", path])
    try:
        import esprima  # noqa: F401

        def check(path):
            try:
                esprima.parseScript(open(path, encoding="utf-8").read())
                return 0, ""
            except Exception as e:  # esprima.Error
                return 1, str(e)
        return "esprima", check
    except ImportError:
        return None, None


def check_syntax(step, scripts):
    name, checker = syntax_checker()
    if not checker:
        step.add("fail" if IS_CI else "warn", "JS syntax", "no node and no esprima (pip install esprima): not checked")
        return
    out_dir = os.path.join(BUILD, "js")
    os.makedirs(out_dir, exist_ok=True)
    for rel, js in sorted(scripts.items()):
        path = os.path.join(out_dir, os.path.basename(rel)[:-5] + ".js")
        with open(path, "w", encoding="utf-8", newline="\n") as f:
            f.write(js)
        code, log = checker(path)
        log = re.sub(r"\s+", " ", log.replace(path, os.path.basename(path))).strip()
        step.check(code == 0, f"JS syntax {os.path.basename(rel)}", f"{name}: ok" if code == 0 else log[:600])


def module_tables():
    src = open(APP_INFO, encoding="utf-8").read()
    tables = {}
    for m in re.finditer(r'private static final String MODULES_(\w+)\s*=\s*((?:"(?:[^"\\]|\\.)*"\s*\+?\s*)+);', src):
        literal = "".join(js2java.unescape(p) for p in re.findall(r'"((?:[^"\\]|\\.)*)"', m.group(2)))
        tables[m.group(1)] = json.loads(literal)
    return tables


def check_modules(step, scripts):
    tables = module_tables()
    if not step.check(len(tables) >= 2, "module tables in AppInfo.java", ", ".join(
            f"{k}: {len(v)} modules" for k, v in tables.items()) or "none found"):
        return
    keys = {k: set(v) for k, v in tables.items()}
    common = set.intersection(*keys.values())
    for version, names in keys.items():
        extra = sorted(names - common - set(VERSION_ONLY))
        step.check(not extra, f"module table {version}",
                   "same names as the other versions" if not extra else
                   f"only in {version}: {', '.join(extra)} (add them to every version, or to VERSION_ONLY "
                   "in scripts/cd/static_checks.py if the module really exists in one app version only)")
    used = {}
    for rel, js in scripts.items():
        for name in re.findall(r"__htcR\(\s*['\"]([\w$]+)['\"]\s*\)", js):
            used.setdefault(name, set()).add(os.path.basename(rel))
        hard = re.findall(r"(?<![\w.])__r\(\s*\d+\s*\)", js)
        step.check(not hard, f"no hard-coded module id in {os.path.basename(rel)}",
                   "" if not hard else f"{', '.join(sorted(set(hard)))}: use __htcR('<name>') (ids change per app version)")
    missing = []
    for name, files in sorted(used.items()):
        absent = [v for v, n in keys.items() if name not in n]
        if absent and not (name in VERSION_ONLY and len(absent) < len(keys)):
            missing.append(f"'{name}' ({', '.join(sorted(files))}) not in MODULES_{'/'.join(absent)}")
    step.check(not missing, "every __htcR name is in the module tables",
               f"{len(used)} names: {', '.join(sorted(used))}" if not missing else "; ".join(missing))


def main():
    step = Step("static", "Static checks")
    check_js2java(step)
    scripts = java_scripts()
    step.check(len(scripts) >= 7, "scripts found", f"{len(scripts)} SCRIPT blocks: "
               + ", ".join(sorted(os.path.basename(k)[:-5] for k in scripts)))
    check_syntax(step, scripts)
    check_modules(step, scripts)
    step.finish({"scripts": sorted(scripts)})


if __name__ == "__main__":
    main()
