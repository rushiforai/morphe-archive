"""Shared helpers of the CD scripts (paths, tools, step results).

Every check writes its result to build/cd/report/<step>.json; summary.py turns them into the
GitHub job summary. Works on Windows (local runs) and Linux (GitHub Actions).
"""
import glob
import hashlib
import json
import os
import shutil
import subprocess
import sys
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
BUILD = os.path.join(ROOT, "build", "cd")
REPORT = os.path.join(BUILD, "report")
CACHE = os.path.join(BUILD, "cache")
EXT = os.path.join(ROOT, "extensions", "itruyenchu", "src", "main")
JS_DIR = os.path.join(EXT, "js")
JAVA_DIR = os.path.join(EXT, "java")
STUB_DIR = os.path.join(ROOT, "extensions", "itruyenchu", "stub", "src", "main", "java")
IS_CI = os.environ.get("GITHUB_ACTIONS") == "true"

for stream in (sys.stdout, sys.stderr):
    try:
        stream.reconfigure(encoding="utf-8", errors="replace")
    except Exception:
        pass


class Step:
    """Collects the checks of one CD step and writes build/cd/report/<name>.json."""

    def __init__(self, name, title):
        self.name, self.title = name, title
        self.checks = []  # (status, label, detail): status = pass | fail | skip | warn

    def add(self, status, label, detail=""):
        self.checks.append((status, label, detail))
        mark = {"pass": "PASS", "fail": "FAIL", "skip": "SKIP", "warn": "WARN"}[status]
        print(f"[{mark}] {label}" + (f" - {detail}" if detail else ""), flush=True)
        if IS_CI and status in ("fail", "warn"):
            level = "error" if status == "fail" else "warning"
            print(f"::{level} title={self.title}::{label}: {detail}".replace("\n", " "), flush=True)

    def ok(self, label, detail=""):
        self.add("pass", label, detail)

    def fail(self, label, detail=""):
        self.add("fail", label, detail)

    def check(self, condition, label, detail=""):
        self.add("pass" if condition else "fail", label, detail)
        return condition

    @property
    def failed(self):
        return any(c[0] == "fail" for c in self.checks)

    def finish(self, extra=None):
        os.makedirs(REPORT, exist_ok=True)
        data = {"name": self.name, "title": self.title, "failed": self.failed,
                "checks": [{"status": s, "label": l, "detail": d} for s, l, d in self.checks]}
        if extra:
            data.update(extra)
        with open(os.path.join(REPORT, self.name + ".json"), "w", encoding="utf-8") as f:
            json.dump(data, f, ensure_ascii=False, indent=1)
        n_fail = sum(1 for c in self.checks if c[0] == "fail")
        print(f"== {self.title}: {'FAILED (' + str(n_fail) + ')' if n_fail else 'OK'}", flush=True)
        sys.exit(1 if self.failed else 0)


def run(cmd, cwd=ROOT, timeout=None, env=None, check=False):
    """Runs a command, returns (exit code, stdout+stderr as text)."""
    try:
        p = subprocess.run(cmd, cwd=cwd, timeout=timeout, env=env, stdout=subprocess.PIPE,
                           stderr=subprocess.STDOUT)
    except subprocess.TimeoutExpired as e:
        out = (e.stdout or b"").decode("utf-8", "replace")
        return 124, out + f"\n(timed out after {timeout}s)"
    out = p.stdout.decode("utf-8", "replace")
    if check and p.returncode != 0:
        raise RuntimeError(f"{cmd[0]} failed ({p.returncode}):\n{out[-3000:]}")
    return p.returncode, out


def java_tool(name):
    """java / javac from JAVA_HOME (if valid), else from PATH."""
    exe = name + (".exe" if os.name == "nt" else "")
    home = os.environ.get("JAVA_HOME")
    if home and os.path.isfile(os.path.join(home, "bin", exe)):
        return os.path.join(home, "bin", exe)
    if os.name == "nt":
        for pattern in (r"C:\Program Files\Eclipse Adoptium\jdk-21*", r"C:\Program Files\Java\jdk-21*"):
            for d in sorted(glob.glob(pattern), reverse=True):
                if os.path.isfile(os.path.join(d, "bin", exe)):
                    return os.path.join(d, "bin", exe)
    found = shutil.which(name)
    if not found:
        raise RuntimeError(f"{name} not found: set JAVA_HOME to a JDK 21")
    return found


def java_env():
    """Environment with JAVA_HOME pointing at the JDK of java_tool() (SDK .bat tools read it)."""
    env = dict(os.environ)
    env["JAVA_HOME"] = os.path.dirname(os.path.dirname(java_tool("java")))
    return env


def android_sdk():
    for var in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        if os.environ.get(var) and os.path.isdir(os.environ[var]):
            return os.environ[var]
    local = os.path.join(os.environ.get("LOCALAPPDATA", ""), "Android", "Sdk")
    if os.path.isdir(local):
        return local
    raise RuntimeError("Android SDK not found: set ANDROID_HOME")


def android_jar():
    jars = glob.glob(os.path.join(android_sdk(), "platforms", "android-*", "android.jar"))
    if not jars:
        raise RuntimeError("no platforms/android-*/android.jar in the Android SDK")

    def level(p):
        v = os.path.basename(os.path.dirname(p)).split("-", 1)[1]
        try:
            return float(v)
        except ValueError:
            return 0.0
    return max(jars, key=level)


def sdk_tool(*names):
    """First existing tool of the SDK: platform-tools/adb, build-tools/<newest>/apksigner, ..."""
    sdk = android_sdk()
    for name in names:
        for suffix in ("", ".exe", ".bat"):
            p = os.path.join(sdk, name + suffix)
            if os.path.isfile(p):
                return p
        matches = sorted(glob.glob(os.path.join(sdk, "build-tools", "*", name + "*")), reverse=True)
        for p in matches:
            if os.path.basename(p).split(".")[0] == name:
                return p
    return shutil.which(names[0])


def fetch(url, sha256, name):
    """Downloads a pinned build dependency into build/cd/cache (checked against its SHA-256)."""
    os.makedirs(CACHE, exist_ok=True)
    path = os.path.join(CACHE, name)
    if os.path.isfile(path) and _sha256(path) == sha256:
        return path
    tmp = path + ".part"
    with urllib.request.urlopen(url, timeout=60) as r, open(tmp, "wb") as f:
        shutil.copyfileobj(r, f)
    got = _sha256(tmp)
    if got != sha256:
        os.remove(tmp)
        raise RuntimeError(f"{name}: SHA-256 {got} does not match the pinned {sha256}")
    os.replace(tmp, path)
    return path


def _sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 16), b""):
            h.update(chunk)
    return h.hexdigest()


def java_sources(*dirs):
    out = []
    for d in dirs:
        for base, _, files in os.walk(d):
            out += [os.path.join(base, f) for f in files if f.endswith(".java")]
    return sorted(out)
