"""CD step "unit": compiles the extension on the JVM and runs every scripts/*Test.java.

    python scripts/cd/unit_tests.py [NameTest ...]

The extension is compiled against the SDK's android.jar (stubs) plus AOSP's org.json, built from
the sources of com.vaadin.external.google:android-json with insertion-ordered keys like the phone.
At run time the classes of scripts/cd/jvm-shadow come first on the class path: android.util.Log,
android.net.Uri and test doubles of HtcSettings (AsyncStorage = a map) and AppInfo (hosts).
A test is a class with a main() that prints "PASS: ..." / "FAIL: ..." lines and exits 1 on failure.
"""
import os
import re
import shutil
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import (BUILD, JAVA_DIR, ROOT, STUB_DIR, Step, android_jar, fetch, java_sources,  # noqa: E402
                    java_tool, run)

# Sources of AOSP's org.json (Apache 2.0). This 2013 copy keeps JSONObject keys in a HashMap; the
# phone's Android keeps insertion order (LinkedHashMap) and the sync code relies on it (the server's
# {slug: chapter} map is oldest first), so it is compiled with a LinkedHashMap.
ANDROID_JSON_SRC = ("https://repo1.maven.org/maven2/com/vaadin/external/google/android-json/"
                    "0.0.20131108.vaadin1/android-json-0.0.20131108.vaadin1-sources.jar",
                    "54c781eea645c450cbbc4a5a1b5a474745465452cec1354cb567b781ea6622c3",
                    "android-json-0.0.20131108.vaadin1-sources.jar")
SHADOW_SRC = os.path.join(ROOT, "scripts", "cd", "jvm-shadow")
TESTS_DIR = os.path.join(ROOT, "scripts")


def main():
    step = Step("unit", "Unit tests (JVM)")
    only = set(a for a in sys.argv[1:] if not a.startswith("-"))
    javac, java = java_tool("javac"), java_tool("java")
    try:
        sdk_jar = android_jar()
        json_src_jar = fetch(*ANDROID_JSON_SRC)
    except Exception as e:
        step.fail("test class path", str(e))
        step.finish()

    out = {k: os.path.join(BUILD, k) for k in ("orgjson", "classes", "shadow", "tests")}
    for d in out.values():
        shutil.rmtree(d, ignore_errors=True)
        os.makedirs(d)
    sep = os.pathsep

    def compile_(label, dest, sources, cp):
        argfile = os.path.join(BUILD, label + ".args")
        with open(argfile, "w", encoding="utf-8") as f:
            f.write("\n".join('"' + s.replace("\\", "/") + '"' for s in sources))
        code, log = run([javac, "-encoding", "UTF-8", "-nowarn", "-Xlint:none", "-proc:none",
                         "-d", dest, "-cp", cp, "@" + argfile])
        errors = [l for l in log.splitlines() if ": error:" in l]
        step.check(code == 0, f"compile {label}", f"{len(sources)} files" if code == 0
                   else "\n".join(errors[:15]) or log[-2000:])
        return code == 0

    json_src = os.path.join(BUILD, "orgjson-src")
    shutil.rmtree(json_src, ignore_errors=True)
    with zipfile.ZipFile(json_src_jar) as z:
        z.extractall(json_src, [n for n in z.namelist() if n.startswith("org/json/") and n.endswith(".java")])
    obj = os.path.join(json_src, "org", "json", "JSONObject.java")
    text = open(obj, encoding="utf-8").read()
    if "new HashMap<String, Object>()" not in text:
        step.fail("org.json with insertion order", "JSONObject.java changed: update scripts/cd/unit_tests.py")
        step.finish()
    with open(obj, "w", encoding="utf-8") as f:
        f.write(text.replace("new HashMap<String, Object>()", "new java.util.LinkedHashMap<String, Object>()"))
    if not compile_("org.json", out["orgjson"], java_sources(json_src), ""):
        step.finish()
    json_jar = out["orgjson"]

    # The stub module's android.* classes are partial copies of android.jar's: use android.jar's.
    stubs = [s for s in java_sources(STUB_DIR)
             if not os.path.relpath(s, STUB_DIR).replace(os.sep, "/").startswith("android/")]
    if not compile_("extension", out["classes"], java_sources(JAVA_DIR) + stubs, sdk_jar + sep + json_jar):
        step.finish()
    if not compile_("shadow", out["shadow"], java_sources(SHADOW_SRC), sdk_jar):
        step.finish()

    tests = sorted(f for f in os.listdir(TESTS_DIR) if f.endswith("Test.java"))
    if only:
        tests = [t for t in tests if t[:-5] in only]
    if not tests:
        step.fail("tests", "no scripts/*Test.java")
        step.finish()
    run_cp = sep.join([out["shadow"], out["tests"], out["classes"], json_jar, sdk_jar])
    if not compile_("tests", out["tests"], [os.path.join(TESTS_DIR, t) for t in tests], run_cp):
        step.finish()

    totals = {}
    for t in tests:
        src = open(os.path.join(TESTS_DIR, t), encoding="utf-8").read()
        pkg = re.search(r"^package\s+([\w.]+)\s*;", src, re.M)
        cls = (pkg.group(1) + "." if pkg else "") + t[:-5]
        code, log = run([java, "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-cp", run_cp, cls],
                        timeout=300)
        fails = [l for l in log.splitlines() if l.startswith("FAIL")]
        passes = sum(1 for l in log.splitlines() if l.startswith("PASS"))
        totals[t[:-5]] = {"passed": passes, "failed": len(fails)}
        detail = f"{passes} passed, {len(fails)} failed"
        if code != 0:
            detail += "\n" + ("\n".join(fails[:20]) if fails else log[-2500:])
        step.check(code == 0 and not fails, t[:-5], detail)
    step.finish({"tests": totals})


if __name__ == "__main__":
    main()
