"""Sort what breaks when the patches meet a new app version. bin/bump runs it; run with python3 -I.

    python3 -I bin/lib/bump.py <app> <version> --result result.json --input <new apk>
        [--expected <number of patches the bundle has for the app>] [--patched <patched apk>]
        [--current <apk of the version the patches target> --current-version <it>]
        [--hermes-kt Hermes.kt] [--tests tests/<app>] [--scripts bin] [--stages <file>]

Patch failures from Morphe's result file are sorted by cause:

  SHA gate      the React Native bundle isn't the one Hermes.kt pins, so every Hermes edit stops there
  Hermes        a Hermes edit found its pattern no times or more than once
  Fingerprint   a fingerprint, class lookup or one of the apps' match helpers found nothing or too much
  Other         anything else, with its message

With --expected, a run that tried another number of patches than the bundle has for the app fails: a
patch that wasn't tried says nothing about the new version.

Names the probes pin to R8's output are found without a device, in tests/<app>/*.java, *.kt and *.py and
in the class stubs the bin/test-<app>* scripts write:

  - a class named where only a class can be: Class.forName("r69"), loadClass, allocate("x"), a smali
    descriptor ("LKe/l;" or "LKe/l;->a(I)V"), a stub source (stub-src/jb3.java). It is gone when the new
    version doesn't define it. One that is still defined may be another class now, so the short names
    (R8's) are listed to look at.
  - the fallback of a locator lookup, type("twitch.match.x", "yn6"): used only when the patched APK's
    assets/lurk/locators.json has no such key, so it counts only then, and the key is reported.
  - any other class-like string: told from an ordinary string only by comparing versions, so it is
    reported when the current version defines it and the new one doesn't, and only with --current.

Exits 1 when a patch failed, patches weren't tried, or a pinned name is gone. --stages gets one
"<stage>\t<ok|FAIL|check>\t<detail>" line for "patches" and one for "probes".
"""

import argparse
import json
import re
import sys
import zipfile
from collections import defaultdict
from pathlib import Path

sys.dont_write_bytecode = True  # no __pycache__ next to the scripts
sys.path.insert(0, str(Path(__file__).resolve().parent))
import apk  # noqa: E402

CAUSES = [
    ("sha", "SHA gate: the Hermes bundle is not the pinned one"),
    ("hermes", "Hermes pattern"),
    ("fingerprint", "Fingerprint, class or bytecode match"),
    ("other", "Other"),
]
FRAME = re.compile(r"^\s+at |^\s*\.\.\. \d+ (more|common frames omitted)")
EXCEPTION_PREFIX = re.compile(r"^(?:Caused by: )?(?:[\w$]+\.)+[\w$]*(?:Exception|Error|Throwable)(?:: |$)")
STRING = re.compile(r'"((?:[^"\\\n]|\\.)*)"')
# A Java class name, with or without a package: "t1.o", "tv.twitch.android.models.Tuid", "r69".
CLASS_NAME = re.compile(r"[A-Za-z_$][\w$]*(?:\.[A-Za-z_$][\w$]*)*")
# A smali type, or a member reference that starts with one: "LKe/l;", "LKe/l;->a(I)V", "LUg/s;->x:LUg/h;".
DESCRIPTOR = re.compile(r"L((?:[\w$]+/)*[\w$]+);(?:->.*)?", re.S)
CALL_BEFORE = re.compile(r"([A-Za-z_]\w*)\s*\(\s*$")
STUB_SOURCE = re.compile(r"stub-src/((?:[\w$]+/)*[\w$]+)\.java")
# Calls whose string argument can only be a class name.
LOADERS = {"forName", "loadClass", "findClass", "allocate"}
# Locator lookups whose fallback is a class name (the others fall back to a method or field name).
CLASS_FALLBACKS = {".java": {"type", "fieldType", "locate", "locateKey"}, ".kt": {"type", "fieldType"},
                   ".py": {"type", "method"}}
# Reflection calls whose string argument is a member name: "b" there is not the class b.
MEMBER_CALLS = {"getMethod", "getDeclaredMethod", "getField", "getDeclaredField", "method", "field", "fieldName"}
# Not classes of the app: the platform's, and Lurk's extension (which the patched APK has, the stock one doesn't).
NOT_IN_THE_APP = ("java.", "javax.", "android.", "dalvik.", "libcore.", "sun.", "com.android.", "kotlin.",
                  "org.json.", "io.github.jordanwoodson.")


class Failure:
    """One failed patch. A patch that failed because a patch it depends on did is traced to that root."""

    def __init__(self, name, reason):
        self.name = name
        reason = reason or ""
        chain = re.findall(r'depends on "([^"]+)"', reason)
        earlier = re.search(r"The patch '([^']+)' failed previously", reason)
        self.root = earlier.group(1) if earlier else (chain[-1] if chain else name)
        lines = [line for line in reason.splitlines() if line.strip() and not FRAME.match(line)]
        messages = [EXCEPTION_PREFIX.sub("", line).strip() for line in lines]
        messages = [m for m in messages if m and "depends on" not in m and "failed previously" not in m]
        # The deepest cause comes last in a stack trace and says the most. None: only the root knows.
        self.message = messages[-1] if messages else (None if earlier else "(no message)")
        self.cause = classify(messages) if self.message else None

    @property
    def via(self):
        if self.root == self.name:
            return ""
        # Patches without a name (shared helpers) show up as "<file>.<property>": TwitchHermesPatch.twitchHermesPatch.
        return f" (in {self.root})"


def classify(messages):
    text = "\n".join(messages)
    if re.search(r"Hermes: unrecognized .*bundle", text):
        return "sha"
    if "Failed to match the fingerprint" in text or "Could not find class" in text:
        return "fingerprint"
    if re.search(r"hermes", text, re.I):
        return "hermes"
    # The apps' own match helpers (shared/Bytecode.kt and the patches) prefix their messages with the app.
    if re.search(r"^(?:Twitch|Kick|Rumble)\b[^:\n]*: ", text, re.M) or "expected exactly one" in text:
        return "fingerprint"
    return "other"


def failures(result):
    # Morphe Desktop's FailedPatch(name, error). Not read with get(): when the format changes, stop here instead of
    # listing failures without a message.
    found = [Failure(entry["name"], entry["error"]) for entry in result["failedPatches"]]
    # "failed previously" carries no message: take it from a failure that reached the same root first.
    known = {f.root: (f.cause, f.message) for f in found if f.message}
    for failure in found:
        if failure.message is None:
            failure.cause, failure.message = known.get(failure.root, ("other", f"{failure.root} failed"))
    return found


# region Names the probes pin


class Pins:
    """What the probes of one app take from R8's output, each with the files that do."""

    def __init__(self):
        self.direct = defaultdict(set)  # class name: named where only a class can be
        self.fallbacks = []  # (file, locator key, class the fallback names or None for a member name)
        self.loose = defaultdict(set)  # class-like strings anywhere else


def without_comments(text):
    """Java or Kotlin source with its comments blanked out: a name in a comment ("Lpkg/A;") pins nothing."""
    kept, i, size = [], 0, len(text)
    while i < size:
        c = text[i]
        if c == '"' or c == "'":  # a string or character literal: copied whole, so "//" inside it stays
            end = i + 1
            while end < size and text[end] != c and text[end] != "\n":
                end += 2 if text[end] == "\\" else 1
            kept.append(text[i:end + 1])
            i = end + 1
        elif text.startswith("//", i):
            i = text.find("\n", i) if "\n" in text[i:] else size
        elif text.startswith("/*", i):
            end = text.find("*/", i + 2)
            i = size if end < 0 else end + 2
            kept.append(" ")
        else:
            kept.append(c)
            i += 1
    return "".join(kept)


def literals(text):
    """(value, callee, earlier) for each string literal: the call it is an argument of, when only string
    literals come before it in that call, and those literals."""
    callee, earlier, last = None, (), None
    for match in STRING.finditer(text):
        if last is not None and re.fullmatch(r"\s*,\s*", text[last.end():match.start()]):
            earlier += (last.group(1),)
        else:
            call = CALL_BEFORE.search(text, max(0, match.start() - 120), match.start())
            callee, earlier = (call.group(1) if call else None), ()
        yield match.group(1), callee, earlier
        last = match


def in_the_app(name):
    return not name.startswith(NOT_IN_THE_APP)


def probe_pins(tests, app, scripts=()):
    """The Pins of the probes in [tests] (tests/<app>) and of the class stubs in the [scripts]."""
    pins = Pins()
    files = [p for p in sorted(Path(tests).glob("*")) if p.suffix in CLASS_FALLBACKS]
    own = {p.stem for p in files}  # a probe naming itself or its nested classes pins nothing
    key = re.compile(re.escape(app) + r"(?:\.[a-z0-9_]+){2,}")  # <app>.<patch>.<what>
    for path in files:
        text = path.read_text(encoding="utf-8", errors="replace")
        for value, callee, earlier in literals(text if path.suffix == ".py" else without_comments(text)):
            described = DESCRIPTOR.fullmatch(value)
            name = described.group(1).replace("/", ".") if described else value
            if earlier and key.fullmatch(earlier[-1]):
                if path.suffix == ".py":
                    name = name.replace("/", ".")  # the Python verifiers write classes as smali paths
                is_class = described or (callee in CLASS_FALLBACKS[path.suffix] and CLASS_NAME.fullmatch(name))
                pins.fallbacks.append((path.name, earlier[-1], name if is_class and in_the_app(name) else None))
            elif path.suffix == ".py" or not CLASS_NAME.fullmatch(name) or not in_the_app(name):
                continue  # the Python verifiers only pin through locator fallbacks
            elif name.split("$")[0] in own or key.fullmatch(value):
                continue
            elif described or (callee in LOADERS and not earlier):
                pins.direct[name].add(path.name)
            elif callee not in MEMBER_CALLS:
                pins.loose[name].add(path.name)
    for script in scripts:
        for stub in STUB_SOURCE.findall(Path(script).read_text(encoding="utf-8", errors="replace")):
            # stub-src/$callback.java: the script read the name from the locators, so nothing is pinned.
            if "$" in stub.split("/")[-1][:1]:
                continue
            if in_the_app(stub.replace("/", ".")):
                pins.direct[stub.replace("/", ".")].add(f"bin/{Path(script).name}")
    return pins


def renamed_by_r8(name):
    """Whether a class name looks like one R8 made up: no package, or a simple name of up to three
    characters ("r69", "Ke.l", "io.reactivex.internal.operators.observable.x0")."""
    return "." not in name or len(name.rsplit(".", 1)[1].split("$")[0]) <= 3


def by_file(names):
    """Report lines "  - <file>: a, b" for {name: files}."""
    grouped = defaultdict(list)
    for name, files in names.items():
        for file in files:
            grouped[file].append(name)
    return [f"  - {file}: {', '.join(sorted(grouped[file]))}" for file in sorted(grouped)]


def probe_report(version, pins, new_classes, current_classes=None, current=None, locators=None):
    """Report lines about the pinned names, and the stage's (status, detail). [locators] is the patched
    APK's assets/lurk/locators.json as a dict, None when there is no such file to read. [current] names
    the version the patches target, for the lines about comparing with it."""
    lines = []
    used = defaultdict(set)  # fallback classes of keys the APK doesn't record: pinned like the direct ones
    unrecorded = defaultdict(set)
    for file, key, name in pins.fallbacks:
        if locators is not None and key in locators:
            continue
        unrecorded[file].add(key if name is None else f"{key} (falls back to {name})")
        if name is not None:
            used[name].add(file)
    direct = defaultdict(set)
    for source in (pins.direct, used):
        for name, files in source.items():
            direct[name] |= files
    gone = {name: files for name, files in direct.items() if name not in new_classes}
    kept = {name: files for name, files in direct.items() if name in new_classes and renamed_by_r8(name)}
    loose = {name: files for name, files in pins.loose.items() if name not in direct}
    if current_classes is not None:
        for name, files in loose.items():
            if name in current_classes and name not in new_classes:
                gone[name] = files

    if gone:
        lines += ["", f"Probes: {len(gone)} pinned class names are gone from {version}, so the probes can't load them"]
        lines += by_file(gone)
    if locators is None and pins.fallbacks:
        lines += ["", "Probes: no assets/lurk/locators.json to read (no patched APK, or the settings patch "
                      "didn't apply), so every locator lookup counts as using the name the probe was written with"]
    elif unrecorded:
        count = sum(len(keys) for keys in unrecorded.values())
        lines += ["", f"Probes: {count} locator keys the patched APK doesn't record, so the lookup uses the name "
                      "the probe was written with (a mistyped key, or a patch that stopped recording it)"]
        lines += [f"  - {file}: {', '.join(sorted(unrecorded[file]))}" for file in sorted(unrecorded)]
    if kept:
        lines += ["", f"Probes: {len(kept)} pinned R8 names are still defined in {version}, but R8 hands names out "
                      "anew for each version: check each is still the class the probe means"]
        lines += by_file(kept)
    if current_classes is None and loose:
        other = current or "an earlier version"
        lines += ["", f"Probes: not compared with {other}, which isn't stored. A class name that a probe passes to "
                      f"a helper of its own reads like any other string: it shows only as a class {other} defines "
                      f"and {version} doesn't. Store that version (bin/apk-add) to have those checked too."]

    if gone:
        return lines, ("FAIL", f"{len(gone)} pinned class names are gone from {version}")
    notes = []
    if unrecorded and locators is not None:
        notes.append(f"{sum(len(keys) for keys in unrecorded.values())} locator keys aren't recorded")
    if kept:
        notes.append(f"{len(kept)} pinned R8 names to look at")
    if current_classes is None and loose:
        notes.append(f"not compared with {current or 'an earlier version'} (not stored)")
    if notes:
        return lines, ("check", "; ".join(notes))
    return lines, ("ok", "no pinned name is gone")


def read_locators(patched):
    """assets/lurk/locators.json of a patched APK as a dict, or None when there is none to read."""
    if not patched or not Path(patched).is_file():
        return None
    try:
        with zipfile.ZipFile(patched) as archive:
            return json.loads(archive.read("assets/lurk/locators.json"))
    except (KeyError, ValueError, zipfile.BadZipFile):
        return None


# endregion


def patch_report(app, version, result, expected=None, pinned_sha=None, new_sha=None):
    """Report lines about the patches, and the stage's (status, detail)."""
    if result is None:
        return [f"{app} {version}: Morphe wrote no result file, so patching stopped before the patches "
                "ran. See patch.log."], ("FAIL", "Morphe wrote no result file")
    lines, broken = [], False
    failed = failures(result)
    applied = len(result["appliedPatches"])
    tried = applied + len(failed)
    headline = f"{applied} of {tried} patches applied, {len(failed)} failed"
    lines.append(f"{app} {version}: {headline}")
    if expected is not None and tried != expected:
        broken = True
        headline += f", but the bundle has {expected} for {app}"
        lines.append(f"  the bundle has {expected} patches for {app} and Morphe tried {tried}: the others weren't "
                     "enabled or weren't reached, so this run says nothing about them (see patch.log)")
    # A failed patch fails the PATCHING step too: that one is listed below.
    steps = [s for s in result["stepResults"] if not s["success"] and not (failed and s["step"] == "PATCHING")]
    for step in steps:
        broken = True
        lines.append(f"  failed step: {step['step']}" + (f": {shorten(step['error'])}" if step.get("error") else ""))
    if pinned_sha and new_sha and pinned_sha != new_sha:
        lines.append(f"  the bundle changed: Hermes.kt pins {pinned_sha[:12]}..., {version} has {new_sha[:12]}...")
    by_cause = defaultdict(list)
    for failure in failed:
        by_cause[failure.cause].append(failure)
    for cause, title in CAUSES:
        if not by_cause[cause]:
            continue
        broken = True
        lines += ["", f"{title} ({len(by_cause[cause])})"]
        # Failures with the same root and message are one problem: list it once with every patch it stops.
        problems = defaultdict(list)
        for failure in by_cause[cause]:
            problems[(failure.message, failure.via)].append(failure.name)
        for (message, via), names in sorted(problems.items(), key=lambda item: (-len(item[1]), item[0])):
            lines.append(f"  - {shorten(message)}{via}")
            lines.append(f"    {', '.join(sorted(names, key=str.casefold))}")
    return lines, ("FAIL" if broken else "ok", headline)


def shorten(text, limit=180):
    text = " ".join(text.split())
    return text if len(text) <= limit else text[:limit - 3] + "..."


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("app")
    parser.add_argument("version")
    parser.add_argument("--result", required=True)
    parser.add_argument("--input", required=True, help="the stored file of the new version")
    parser.add_argument("--expected", type=int, help="how many patches the bundle has for the app")
    parser.add_argument("--patched", help="the patched APK, for its assets/lurk/locators.json")
    parser.add_argument("--current", help="the stored file of the version the patches target now")
    parser.add_argument("--current-version", help="that version, for the report")
    parser.add_argument("--hermes-kt", help="the app's shared/Hermes.kt, for React Native apps")
    parser.add_argument("--tests", help="tests/<app>, whose probes may pin R8 class names")
    parser.add_argument("--scripts", help="bin/, whose test-<app>* scripts may write stubs of app classes")
    parser.add_argument("--stages", help="file to write the stage results to")
    args = parser.parse_args()

    result_path = Path(args.result)
    result = json.loads(result_path.read_text(encoding="utf-8")) if result_path.is_file() else None
    pinned_sha = new_sha = None
    if args.hermes_kt and Path(args.hermes_kt).is_file():
        found = re.search(r'const val SOURCE_SHA256 = "([0-9a-f]{64})"', Path(args.hermes_kt).read_text(encoding="utf-8"))
        pinned_sha = found.group(1) if found else None
        bundle = apk.hermes_bundle(args.input)
        new_sha = apk.hashlib.sha256(bundle).hexdigest() if bundle else None
    lines, patches = patch_report(args.app, args.version, result, args.expected, pinned_sha, new_sha)
    stages = [("patches", *patches)]
    if args.tests and Path(args.tests).is_dir():
        scripts = sorted(Path(args.scripts).glob(f"test-{args.app}*")) if args.scripts else ()
        pins = probe_pins(args.tests, args.app, scripts)
        current_classes = apk.class_names(args.current) if args.current else None
        probe_lines, probes = probe_report(args.version, pins, apk.class_names(args.input), current_classes,
                                           args.current_version, read_locators(args.patched))
        lines += probe_lines
        stages.append(("probes", *probes))
    if all(status == "ok" for _, status, _ in stages):
        lines += ["", "Everything applied and no pinned probe name is gone."]
    print("\n".join(lines))
    if args.stages:
        Path(args.stages).write_text("".join(f"{name}\t{status}\t{detail}\n" for name, status, detail in stages),
                                     encoding="utf-8")
    sys.exit(1 if any(status == "FAIL" for _, status, _ in stages) else 0)


if __name__ == "__main__":
    main()
