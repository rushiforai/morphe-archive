"""Finish the ordinary buildAndroid route with the private, byte-pinned cumulative candidate."""
from ci_file_hash import sha256_path
import os
from pathlib import Path
import re
import shutil
import time
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[2]
PRIVATE_VERSION = re.compile(r"2\.6\.4-dev\.([3-9]|[1-9][0-9]+)")

def parent_file(version):
    match = PRIVATE_VERSION.fullmatch(version)
    if not match:
        raise ValueError("unknown private candidate version")
    index = int(match.group(1))
    return "official-v263.mpp" if index == 3 else f"verified-2.6.4-dev.{index - 1}.mpp"

def import_verified_parent(cache, version, source):
    """Optional private local cache; never upload these files to Actions."""
    filename = parent_file(version)
    candidate = source / filename
    if not candidate.is_file():
        return False
    index = int(PRIVATE_VERSION.fullmatch(version).group(1))
    if index == 3:
        expected = "1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69"
    else:
        expected = (ROOT / "porting/revisions" / f"v2.6.4-dev.{index - 1}" /
                    "candidate.sha256").read_text(encoding="ascii").split()[0]
    if not re.fullmatch("[a-f0-9]{64}", expected) or sha256_path(candidate) != expected:
        raise ValueError("external private parent digest mismatch")
    cache.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=cache) as tmp:
        output = Path(tmp) / filename
        shutil.copyfile(candidate, output)
        if sha256_path(output) != expected:
            raise ValueError("copied private parent digest mismatch")
        output.replace(cache / filename)
    print(f"Verified local parent {filename} SHA-256 {expected}", flush=True)
    return True


def candidate_contract(version):
    baseline = parent_file(version)
    revision = ROOT / "porting" / "revisions" / ("v" + version)
    expected = (revision / "candidate.sha256").read_text(encoding="ascii").split()[0]
    if not re.fullmatch("[a-f0-9]{64}", expected):
        raise ValueError("invalid private candidate digest")
    return baseline, revision, expected


def java21_env():
    env = os.environ.copy()
    if env.get("JAVA_HOME_21_X64"):
        env["JAVA_HOME"] = env["JAVA_HOME_21_X64"]
        env["PATH"] = os.path.join(env["JAVA_HOME"], "bin") + os.pathsep + env["PATH"]
    java = subprocess.check_output(["java", "-XshowSettings:properties", "-version"],
                                   stderr=subprocess.STDOUT, text=True, env=env)
    if not re.search(r"(?m)^\s*java\.specification\.version\s*=\s*21\s*$", java):
        raise ValueError("private reproduction requires JDK 21; set JAVA_HOME_21_X64")
    return env


def reproduce(cache, candidate, version, env):
    _, revision, expected = candidate_contract(version)
    private_store = env.get("NICOID_VERIFIED_PARENT_DIR")
    if private_store:
        import_verified_parent(cache, version, Path(private_store).resolve())
    subprocess.run([sys.executable, str(revision / "reproduce.py"), "--cache", str(cache),
                    "--output", str(candidate)], check=True, env=env)
    if sha256_path(candidate) != expected:
        raise ValueError("private candidate differs from reviewed digest")


def prepare(cache, handoff, version):
    """CI worker: reproduce exactly once, then atomically signal completion."""
    if not handoff.is_dir() or any(handoff.iterdir()):
        raise ValueError("fresh private handoff directory required")
    started = time.monotonic()
    with tempfile.TemporaryDirectory(dir=handoff) as tmp:
        candidate = Path(tmp) / "candidate.mpp"
        reproduce(cache, candidate, version, java21_env())
        candidate.replace(handoff / "candidate.mpp")
    print(f"Private parallel reproduction: {time.monotonic() - started:.3f}s", flush=True)


def wait_prepared(handoff, expected, timeout=600):
    """Only the current CI wrapper supplies this fresh local handoff."""
    candidate = handoff / "candidate.mpp"
    deadline = time.monotonic() + timeout
    while not candidate.is_file():
        if time.monotonic() >= deadline:
            raise TimeoutError("private reproduction did not finish")
        time.sleep(0.25)
    if sha256_path(candidate) != expected:
        raise ValueError("parallel candidate differs from reviewed digest")
    return candidate


def finish(raw_output, cache, version="2.6.4-dev.3"):
    started = time.monotonic()
    baseline, revision, expected = candidate_contract(version)
    if not raw_output.is_file():
        raise ValueError("Morphe source compilation/D8 output missing")
    # Do not expose a JVM/legacy payload as the final candidate when reproduction fails.
    raw_output.unlink()
    env = java21_env()
    with tempfile.TemporaryDirectory(dir=raw_output.parent) as tmp:
        candidate = Path(tmp) / "candidate.mpp"
        handoff = env.get("NICOID_PRIVATE_BUILD_HANDOFF")
        if handoff:
            # This is a freshly reproduced, same-job output, never a public CI cache.
            directory = Path(handoff).resolve()
            if (env.get("GITHUB_ACTIONS") != "true" or
                    directory.parent != Path(env["RUNNER_TEMP"]).resolve() or
                    not directory.name.startswith("nicoid-private-handoff-")):
                raise ValueError("private handoff is not a current CI workspace")
            prepared = wait_prepared(directory, expected)
            shutil.copyfile(prepared, candidate)
        else:
            reproduce(cache, candidate, version, env)
        if sha256_path(candidate) != expected:
            raise ValueError("private candidate differs from reviewed digest")
        subprocess.run([sys.executable, str(ROOT / ".github/scripts/verify_android_mpp.py"),
                        str(candidate), version], check=True)
        subprocess.run([sys.executable, str(revision / "qa/verify.py"),
                        str(cache / baseline), str(candidate)], check=True)
        candidate.replace(raw_output)
    elapsed = time.monotonic() - started
    print(f"PASS: private build {version} SHA-256 {expected}", flush=True)
    print(f"Private candidate finalization and verification: {elapsed:.3f}s", flush=True)


if __name__ == "__main__":
    if len(sys.argv) == 5 and sys.argv[1] == "--prepare":
        prepare(Path(sys.argv[2]).resolve(), Path(sys.argv[3]).resolve(), sys.argv[4])
        raise SystemExit(0)
    if len(sys.argv) not in (3, 4):
        raise SystemExit("Usage: finalize-private-mpp.py <compiled-mpp> <input-cache> [version]")
    finish(Path(sys.argv[1]).resolve(), Path(sys.argv[2]).resolve(), *sys.argv[3:])
