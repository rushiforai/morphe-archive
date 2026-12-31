"""Every bug ViolaTV fixed, and the test that keeps it fixed (gates/regressions/*.json, one file per area).

Each entry undoes its fix in a copy of the code (a find-and-replace on today's source) and runs the guarding tests,
which must fail. A guard that still passes with the fix undone guards nothing.

  python -I gates/regressions.py check            the entries still fit today's code (gates/tests runs this)
  python -I gates/regressions.py run [-j N] [ID…]  undo each fix and run its guards; exit 1 if one still passes
  python -I gates/regressions.py table OUT.md      write the regression map from the last run

Java fixes are undone in a scratch copy: only the changed files are compiled, in front of the extension's classes,
and JUnit runs the guards there, so runs go side by side and never touch the worktree. Python fixes run the gate
tests in a copy of gates/. Kotlin fixes (patches, registry) are undone in place, one at a time, and put back after
Gradle runs the guards. Run `./gradlew :extensions:extension:testDebugUnitTest` first: the Java runs use its classes.
"""
import argparse
import ast
import concurrent.futures
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile
import threading
import time

ROOT = pathlib.Path(__file__).resolve().parents[1]
SPECS = ROOT / "gates" / "regressions"
OUT = ROOT / "build" / "regressions"
EXT = ROOT / "extensions" / "extension"
JAVA_MAIN = EXT / "src" / "main" / "java"
JAVA_TEST = EXT / "src" / "test" / "java"
KOTLIN_TESTS = {"patches": ROOT / "patches" / "src" / "test" / "kotlin", "registry": ROOT / "registry" / "src" / "test" / "kotlin"}
GUARDS = {"unit", "gate-test", "kotlin"}
UNGUARDED = {"device", "not-run"}
KOTLIN_LOCK = threading.Lock()


def load(folder=SPECS):
    specs = []
    for file in sorted(folder.glob("*.json")):
        specs += json.loads(file.read_text(encoding="utf-8"))
    return specs


def problems(specs, root=ROOT):
    """What no longer fits: an undo whose text is not in the file exactly once, a guard test that does not exist,
    an entry without what the map needs. Empty when every entry still undoes its fix in today's code."""
    found, ids, methods = [], set(), {}
    for spec in specs:
        sid = spec.get("id", "?")
        if sid in ids:
            found.append(f"{sid}: the id is used twice")
        ids.add(sid)
        for field in ("bug", "source", "kind"):
            if not spec.get(field):
                found.append(f"{sid}: no {field}")
        kind = spec.get("kind")
        if kind in UNGUARDED:
            if not spec.get("reason"):
                found.append(f"{sid}: {kind} needs a reason")
            continue
        if kind not in GUARDS:
            found.append(f"{sid}: kind {kind!r} is not one of {sorted(GUARDS | UNGUARDED)}")
            continue
        if not spec.get("undo"):
            found.append(f"{sid}: a guarded entry needs an undo")
        if not spec.get("guards"):
            found.append(f"{sid}: a guarded entry needs guards")
        for change in spec.get("undo", []):
            file = root / change["file"]
            if not file.is_file():
                found.append(f"{sid}: {change['file']} does not exist")
                continue
            count = file.read_text(encoding="utf-8").count(change["find"])
            if count != 1:
                found.append(f"{sid}: the undo's text is in {change['file']} {count} times, not once")
            if change["find"] == change["replace"]:
                found.append(f"{sid}: the undo changes nothing in {change['file']}")
        for guard in spec.get("guards", []):
            file = guard_file(kind, guard, root)
            name, separator, method = guard.partition("#")
            if not file.is_file():
                found.append(f"{sid}: no test {guard}")
            elif separator:
                if file not in methods:
                    methods[file] = test_methods(file)
                if kind == "gate-test" and "." in name:
                    method = f"{name.partition('.')[2]}.{method}"
                if method not in methods[file]:
                    found.append(f"{sid}: no test {guard}")
    return found


def guard_file(kind, guard, root=ROOT):
    name = guard.split("#")[0]
    if kind == "unit":
        return root / "extensions/extension/src/test/java" / (name.replace(".", "/") + ".java")
    if kind == "gate-test":
        return root / "gates" / "tests" / (name.split(".")[0] + ".py")
    module, cls = name.split(":", 1)
    base = {"patches": "patches/src/test/kotlin", "registry": "registry/src/test/kotlin"}[module]
    return root / base / (cls.replace(".", "/") + ".kt")


def test_methods(file):
    """Read the test declarations used here without importing modules or running a build."""
    source = file.read_text(encoding="utf-8")
    if file.suffix == ".py":
        names = set()
        for cls in ast.parse(source, filename=str(file)).body:
            if not isinstance(cls, ast.ClassDef) or not any(ast.unparse(b) in ("TestCase", "unittest.TestCase") for b in cls.bases):
                continue
            for fn in cls.body:
                if isinstance(fn, ast.FunctionDef) and fn.name.startswith("test"):
                    names.update((fn.name, f"{cls.name}.{fn.name}"))
        return names

    # Ignore commented-out tests and examples in string literals. Only count the named class's own @Test methods.
    literals = r'//[^\n]*|/\*.*?\*/|""".*?"""|"(?:\\.|[^"\\])*"' + r"|'(?:\\.|[^'\\\n])'"
    source = re.sub(literals, " ", source, flags=re.S)
    cls = re.search(r"\bclass\s+" + re.escape(file.stem) + r"\b[^{]*\{", source)
    if not cls:
        return set()
    signature = r"public\s+void\s+(\w+)" if file.suffix == ".java" else r"fun\s+(`[^`]+`|\w+)"
    depth, names = 1, set()
    for token in re.finditer(r"[{}]|@Test\s*(?:\([^)]*\)\s*)?" + signature + r"\s*\(\s*\)", source[cls.end():]):
        if token[0] == "{":
            depth += 1
        elif token[0] == "}":
            depth -= 1
            if not depth:
                break
        elif depth == 1:
            names.add(token[1].strip("`"))
    return names


def undone(text, change):
    if text.count(change["find"]) != 1:
        raise ValueError(f"the undo's text is not in {change['file']} exactly once")
    return text.replace(change["find"], change["replace"])


def classpath():
    """The extension's unit test classpath, as Gradle last ran it (an init script writes it at test time)."""
    file = OUT / "classpath.txt"
    if not file.exists():
        raise SystemExit(f"no {file}: run gates/regressions.py classpath first")
    return file.read_text(encoding="utf-8").strip()


def refresh_classpath(gradlew_env=None):
    OUT.mkdir(parents=True, exist_ok=True)
    init = OUT / "classpath.gradle"
    init.write_text("""allprojects {
  tasks.matching { it.name == "testDebugUnitTest" }.configureEach { t ->
    t.doFirst { new File(System.getenv("VIOLATV_CLASSPATH_OUT")).text = t.classpath.files.join(File.pathSeparator) }
  }
}
""", encoding="utf-8")
    env = dict(os.environ if gradlew_env is None else gradlew_env)
    env["VIOLATV_CLASSPATH_OUT"] = str(OUT / "classpath.txt")
    gradlew = str(ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew"))
    subprocess.run([gradlew, "-q", "-I", str(init), ":extensions:extension:testDebugUnitTest", "--rerun"],
                   cwd=ROOT, env=env, check=True)


def java_tool(name):
    home = os.environ.get("JAVA_HOME")
    if home:
        exe = pathlib.Path(home) / "bin" / (name + (".exe" if os.name == "nt" else ""))
        if exe.exists():
            return str(exe)
    return name


def test_sources(spec):
    """The guards' test files and the other tests of their packages (helpers they share), compiled fresh with
    each run so a test just written needs no Gradle run first."""
    folders = {guard_file("unit", guard).parent for guard in spec["guards"]}
    return [str(f) for folder in sorted(folders) for f in sorted(folder.glob("*.java"))]


def run_unit(spec, work, undo=True):
    src, classes = work / "src", work / "classes"
    classes.mkdir(parents=True)
    files = test_sources(spec)
    for change in spec["undo"] if undo else []:
        path = ROOT / change["file"]
        target = src / path.relative_to(ROOT)
        target.parent.mkdir(parents=True, exist_ok=True)
        # A second undo in the same file works on the first one's result, not on the worktree's file again.
        text = target.read_text(encoding="utf-8") if target.exists() else path.read_text(encoding="utf-8")
        target.write_text(undone(text, change), encoding="utf-8")
        if str(target) not in files:
            files.append(str(target))
    cp = classpath()
    compiled = subprocess.run([java_tool("javac"), "-nowarn", "-encoding", "UTF-8", "--release", "17", "-proc:none",
                               "-d", str(classes), "-cp", cp] + files, capture_output=True, text=True)
    if compiled.returncode != 0:
        return ("undo-does-not-compile" if undo else "guard-does-not-compile"), compiled.stdout + compiled.stderr
    tests = sorted({guard.split("#")[0] for guard in spec["guards"]})
    ran = subprocess.run([java_tool("java"), "-XX:+EnableDynamicAgentLoading", "-Xshare:off", "-cp",
                          str(classes) + os.pathsep + cp, "org.junit.runner.JUnitCore"] + tests,
                         capture_output=True, text=True, encoding="utf-8", errors="replace")
    return verdict(ran.returncode, ran.stdout + ran.stderr, undo)


# What the gate tests read beside gates/ (test_tour: the features' titles in the registry), copied with it (Q12-new-2).
BESIDE_GATES = ("registry/src/main/kotlin/io/github/sabopura/violatv/registry/Registry.kt",)


def copy_gates(work):
    """A copy of gates/ in [work], with what its tests read beside it; the copy's gates/ folder."""
    copy = work / "gates"
    shutil.copytree(ROOT / "gates", copy, ignore=shutil.ignore_patterns("__pycache__", "local.env"))
    for beside in BESIDE_GATES:
        (work / beside).parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(ROOT / beside, work / beside)
    return copy


def run_gate_test(spec, work, undo=True):
    copy = copy_gates(work)
    for change in spec["undo"] if undo else []:
        path = ROOT / change["file"]
        target = copy / path.relative_to(ROOT / "gates")
        target.write_text(undone(target.read_text(encoding="utf-8"), change), encoding="utf-8")
    code, output = 0, ""
    for module in sorted({guard.split("#")[0].split(".")[0] for guard in spec["guards"]}):
        # -I leaves the current folder off the path, so the module is found by discover, as gates/run.py does.
        ran = subprocess.run([sys.executable, "-I", "-m", "unittest", "discover", "-s", str(copy / "tests"),
                              "-p", module + ".py"], capture_output=True, text=True, encoding="utf-8", errors="replace",
                             env={**os.environ, "VIOLATV_REPO": str(ROOT)})
        code, output = code or ran.returncode, output + ran.stdout + ran.stderr
    return verdict(code, output, undo)


def run_kotlin(spec, work, undo=True):
    with KOTLIN_LOCK:
        originals = {}
        try:
            for change in spec["undo"] if undo else []:
                path = ROOT / change["file"]
                originals.setdefault(path, path.read_bytes())
                path.write_text(undone(path.read_text(encoding="utf-8"), change), encoding="utf-8")
            gradlew = str(ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew"))
            command = [gradlew, "-q", "--offline"]
            # One test task per module, with each of its guards as a filter of that task.
            modules = {}
            for guard in spec["guards"]:
                module, name = guard.split(":", 1)
                modules.setdefault(module, []).append(name.replace("#", "."))
            for module, names in sorted(modules.items()):
                command += [f":{module}:test"] + [arg for name in sorted(set(names)) for arg in ("--tests", name)]
            ran = subprocess.run(command, cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace")
            output = ran.stdout + ran.stderr
            if ran.returncode != 0 and re.search(r"^e: ", output, re.M):
                return ("undo-does-not-compile" if undo else "guard-does-not-compile"), output
            return verdict(ran.returncode, output, undo)
        finally:
            for path, data in originals.items():
                path.write_bytes(data)


def verdict(code, output, undo):
    if not undo:
        return ("passes" if code == 0 else "guard-fails-with-the-fix"), output
    return ("caught" if code != 0 else "still-passes"), output


RUNNERS = {"unit": run_unit, "gate-test": run_gate_test, "kotlin": run_kotlin}


def run_one(spec, passed_with_the_fix=False):
    """Runs the guards twice: with the fix they must pass, with the fix undone they must fail. [passed_with_the_fix]
    says the first was already done for this entry, with others' (see run)."""
    runner = RUNNERS[spec["kind"]]
    try:
        if not passed_with_the_fix:
            with tempfile.TemporaryDirectory(prefix="regress-", dir=os.environ.get("BUILD_TEMP")) as work:
                result, output = runner(spec, pathlib.Path(work), undo=False)
            if result != "passes":
                return spec["id"], result, output
        with tempfile.TemporaryDirectory(prefix="regress-", dir=os.environ.get("BUILD_TEMP")) as work:
            result, output = runner(spec, pathlib.Path(work))
    except Exception as error:  # a broken entry is reported, not fatal to the others
        result, output = "error", repr(error)
    return spec["id"], result, output


def run(specs, jobs, only):
    chosen = [s for s in specs if s["kind"] in GUARDS and (not only or s["id"] in only)]
    OUT.mkdir(parents=True, exist_ok=True)
    # Gradle compiles the patches anew for every change to them, which is most of a Kotlin entry's time. One run with
    # every fix in place checks all the Kotlin guards at once, so each entry then needs only its run with the fix
    # undone. When that run fails, each entry checks its own guards with the fix, to say which.
    kotlin = [s for s in chosen if s["kind"] == "kotlin"]
    together = set()
    if len(kotlin) > 1:
        result, _ = run_kotlin({"guards": [g for s in kotlin for g in s["guards"]], "undo": []}, None, undo=False)
        if result == "passes":
            together = {s["id"] for s in kotlin}
    bad = 0
    with concurrent.futures.ThreadPoolExecutor(max_workers=jobs) as pool:
        for sid, result, output in pool.map(lambda spec: run_one(spec, spec["id"] in together), chosen):
            (OUT / f"{sid}.log").write_text(output, encoding="utf-8")
            record(sid, result)
            mark = "ok  " if result == "caught" else "FAIL"
            bad += result != "caught"
            print(f"{mark} {sid}: {result}", flush=True)
    print(f"{len(chosen) - bad} of {len(chosen)} undone fixes were caught by their guards")
    return 1 if bad else 0


def record(sid, result, wait=120):
    """Writes one result into build/regressions/results.json as it comes. Runs of other areas go on at the same time,
    so the file is read again under a lock each time: a run that wrote back what it read at its start would put back
    the results others wrote meanwhile."""
    results_file, lock = OUT / "results.json", OUT / "results.lock"
    deadline = time.time() + wait
    while True:
        try:
            handle = os.open(lock, os.O_CREAT | os.O_EXCL | os.O_WRONLY)
            break
        except FileExistsError:
            if time.time() > deadline:  # left by a run that was stopped while it wrote
                lock.unlink(missing_ok=True)
                deadline = time.time() + wait
            time.sleep(0.1)
    try:
        results = json.loads(results_file.read_text(encoding="utf-8")) if results_file.exists() else {}
        results[sid] = result
        temp = results_file.with_suffix(".tmp")
        temp.write_text(json.dumps(results, indent=1, sort_keys=True), encoding="utf-8")
        os.replace(temp, results_file)
    finally:
        os.close(handle)
        lock.unlink(missing_ok=True)


def table(specs, out):
    results_file = OUT / "results.json"
    results = json.loads(results_file.read_text(encoding="utf-8")) if results_file.exists() else {}
    shown = {"caught": "落ちた", "still-passes": "落ちない", "undo-does-not-compile": "取り消しがビルドできない",
             "guard-fails-with-the-fix": "直した状態でも落ちる", "guard-does-not-compile": "守りがビルドできない",
             "error": "道具の失敗"}
    lines = ["| ID | 何が起きたか | 直したコミット | 守り | 取り消したら |", "| --- | --- | --- | --- | --- |"]
    for spec in specs:
        guards = "<br>".join(spec.get("guards", [])) or {"device": "端末でしか確かめられない（巡回に足す）",
                                                         "not-run": "回せなかった"}.get(spec["kind"], "")
        if spec["kind"] in UNGUARDED:
            after = spec["reason"]
        else:
            after = shown.get(results.get(spec["id"]), "まだ回していない")
        cells = [spec["id"], spec["bug"], spec.get("commit", ""), guards, after]
        lines.append("| " + " | ".join(c.replace("|", "\\|").replace("\n", " ") for c in cells) + " |")
    pathlib.Path(out).write_text("\n".join(lines) + "\n", encoding="utf-8")


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)
    sub.add_parser("check")
    sub.add_parser("classpath")
    runner = sub.add_parser("run")
    runner.add_argument("-j", "--jobs", type=int, default=4)
    runner.add_argument("ids", nargs="*")
    writer = sub.add_parser("table")
    writer.add_argument("out")
    args = parser.parse_args(argv)
    specs = load()
    if args.command == "check":
        found = problems(specs)
        for line in found:
            print(line)
        print(f"{len(specs)} entries, {len(found)} problems")
        return 1 if found else 0
    if args.command == "classpath":
        refresh_classpath()
        return 0
    if args.command == "run":
        found = problems([s for s in specs if not args.ids or s["id"] in args.ids])
        if found:
            print("\n".join(found))
            return 2
        return run(specs, args.jobs, set(args.ids))
    table(specs, args.out)
    return 0


if __name__ == "__main__":
    sys.exit(main())
