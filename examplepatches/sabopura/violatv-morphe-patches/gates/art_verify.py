"""Gate G2 (R2): ART's verifier finds nothing worse in the patched code than in the original.

It runs `dex2oat --compiler-filter=verify` on a device for both inputs and compares:
  * the verifier's messages: hard failures and methods with soft failures (which run slowly or throw later),
  * each class's status from `oatdump` of the verify-only odex.
`-j1` makes the verifier's output the same on every run (with -j4 it varies).

usage: python -I gates/art_verify.py <serial> <original.apk|.dex> <patched.apk|.dex> <out-dir>
       python -I gates/art_verify.py logs <original-log> <patched-log>   (compare two saved logs)
Exit code 1 when the patched input is worse, and 2 when nothing could be verified (no device, a missing input):
not a verdict, so a gate that expects a rejection does not count it as one. The verdict is also written to
<out-dir>/art_verify.json.
"""
import hashlib
import json
import os
import pathlib
import re
import subprocess
import sys
import time

SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
RANK = {"Verified": 0, "VerifiedNeedsAccessChecks": 1, "Resolved": 2, "NotReady": 3}
STATUS = re.compile(r"^\d+: (L[^ ]+;) \(offset=0x[0-9a-f]+\) \(type_idx=\d+\) \((\w+)\)", re.M)
MESSAGE = re.compile(r"dex2oat\d*\s*: (.*)$")
REMOTE = "/data/local/tmp/violatv-art"
ISAS = {"x86_64": "x86_64", "arm64-v8a": "arm64"}
SETUP = 2  # the exit code when nothing was verified


def setup_failed(message):
    """Stops without a verdict: nothing was verified."""
    print(message, file=sys.stderr, flush=True)
    sys.exit(SETUP)


def adb(serial, *args, timeout=600):
    r = subprocess.run([ADB, "-s", serial, *args], capture_output=True, text=True, encoding="utf-8",
                       errors="replace", timeout=timeout)
    return r.stdout + r.stderr


def verify_on_device(serial, path, label, out):
    """Returns (verifier log, oatdump class list) for one input."""
    if not pathlib.Path(path).is_file():
        setup_failed(f"{label}: {path} does not exist, so there is nothing to verify")
    suffix = pathlib.Path(path).suffix
    remote_dir = f"{REMOTE}-{os.getpid()}"
    remote = f"{remote_dir}/{label}"
    adb(serial, "shell", f"rm -rf {remote_dir}; mkdir -p {remote_dir}")
    adb(serial, "push", str(path), remote + suffix)
    abi = adb(serial, "shell", "getprop ro.product.cpu.abi").strip()
    if abi not in ISAS:
        setup_failed(f"{label}: no device to verify on ({abi[:200]})")
    isa = ISAS[abi]
    adb(serial, "logcat", "-G", "64M")
    adb(serial, "logcat", "-c")
    started = time.time()
    result = adb(serial, "shell",
                 f"cd {remote_dir}; /apex/com.android.art/bin/dex2oat64 --dex-file={label}{suffix} "
                 f"--dex-location={label}{suffix} --oat-file={label}.odex --compiler-filter=verify "
                 f"--instruction-set={isa} '--class-loader-context=PCL[]' --runtime-arg -verbose:verifier -j1; "
                 f"echo dex2oat-exit $?")
    seconds = time.time() - started
    log = adb(serial, "logcat", "-d", "-s", "dex2oat64:*", "dex2oat:*")
    adb(serial, "shell", f"cd {remote_dir}; /apex/com.android.art/bin/oatdump --oat-file={label}.odex "
                         f"--dex-file={label}{suffix} --no-disassemble --no-dump:vmap --method-filter=__none__ "
                         f"--output={label}.status.txt")
    adb(serial, "pull", f"{remote}.status.txt", str(out / f"{label}.status.txt"))
    adb(serial, "shell", f"rm -rf {remote_dir}")
    (out / f"{label}.log").write_text(log, encoding="utf-8")
    if "dex2oat-exit 0" not in result or "dex2oat took" not in log:
        setup_failed(f"{label}: dex2oat did not run\n{result[-500:]}")
    if "Skipping non-existent dex file" in log:  # dex2oat succeeds on a file it never read
        setup_failed(f"{label}: the dex file did not reach the device, so nothing was verified")
    print(f"{label}: verified in {seconds:.1f}s")
    return log, (out / f"{label}.status.txt").read_text(encoding="utf-8", errors="replace")


def failures(log):
    """({hard failure messages}, {method with soft failures: {reasons}}) from a dex2oat log."""
    hard, soft = set(), {}
    current = None
    for line in log.splitlines():
        m = MESSAGE.search(line)
        if not m:
            continue
        message = m.group(1)
        if message.startswith("Soft verification failures in "):
            current = message[len("Soft verification failures in "):]
            soft.setdefault(current, set())
            continue
        if message.startswith("Rejecting class "):
            hard.add(re.sub(r" in \S+$", "", message))  # the dex path differs between inputs
        elif " failed to verify: " in message:
            hard.add(re.sub(r"\[0x[0-9A-F]+\] ", "", message))
        if current and (message.startswith(current + ":") or not message.startswith(("VerifyClass", "Also unlocking"))):
            reason = re.sub(r"^.*?: \[0x[0-9A-F]+\] ?", "", message)
            if reason and not message.startswith("Soft"):
                soft[current].add(reason)
        if message.startswith("VerifyClass took"):
            current = None
    return hard, soft


def compare(original_log, patched_log, original_status=None, patched_status=None):
    """Prints what got worse and returns the verdict as a dict."""
    h0, s0 = failures(original_log)
    h1, s1 = failures(patched_log)
    new_hard = sorted(h1 - h0)
    new_soft = sorted(set(s1) - set(s0))
    print(f"hard failures: original {len(h0)}, patched {len(h1)}, new {len(new_hard)}")
    for x in new_hard[:30]:
        print("  HARD", x[:300])
    print(f"methods with soft failures: original {len(s0)}, patched {len(s1)}, new {len(new_soft)}")
    for x in new_soft[:30]:
        print("  SOFT", x[:200], "|", "; ".join(sorted(s1[x]))[:300])
    worse_classes = []
    if original_status is not None:
        a, b = dict(STATUS.findall(original_status)), dict(STATUS.findall(patched_status))
        if not a or not b:
            setup_failed(f"oatdump listed {len(a)} original and {len(b)} patched classes, so nothing was verified")
        worse_classes = sorted((c, a.get(c, "new"), s) for c, s in b.items()
                               if RANK.get(s, 9) > RANK.get(a.get(c, "Verified"), 9))
        print(f"classes: original {len(a)}, patched {len(b)}, worse {len(worse_classes)}")
        for c, before, after in worse_classes[:40]:
            print(f"  CLASS {c} {before} -> {after}")
    worse = len(new_hard) + len(new_soft) + len(worse_classes)
    print("G2", "FAIL" if worse else "PASS", worse)
    return {"passed": worse == 0, "newHard": new_hard, "newSoft": new_soft,
            "worseClasses": [list(x) for x in worse_classes]}


def verify_original_cached(serial, original, out, cache_dir):
    """Reuses original dex2oat log + oatdump status keyed by sha256(original) + device ABI when [cache_dir] is given."""
    if not cache_dir:
        return verify_on_device(serial, original, "original", out)
    abi = adb(serial, "shell", "getprop ro.product.cpu.abi").strip()
    if abi not in ISAS:
        setup_failed(f"original: no device to verify on ({abi[:200]})")
    digest = hashlib.sha256(pathlib.Path(original).read_bytes()).hexdigest()[:16]
    cache = pathlib.Path(cache_dir)
    cache.mkdir(parents=True, exist_ok=True)
    log_file, status_file = cache / f"{digest}-{abi}.log", cache / f"{digest}-{abi}.status.txt"
    if log_file.is_file() and status_file.is_file() and status_file.stat().st_size > 0:
        log = log_file.read_text(encoding="utf-8", errors="replace")
        status = status_file.read_text(encoding="utf-8", errors="replace")
        (out / "original.log").write_text(log, encoding="utf-8")
        (out / "original.status.txt").write_text(status, encoding="utf-8")
        print(f"original: reused cached verification ({digest}-{abi})")
        return log, status
    log, status = verify_on_device(serial, original, "original", out)
    for dst, content in ((log_file, log), (status_file, status)):
        tmp = cache / f".{dst.name}.{os.getpid()}"
        tmp.write_text(content, encoding="utf-8")
        try:
            os.replace(tmp, dst)
        except OSError:
            tmp.unlink(missing_ok=True)
    return log, status


def main(argv):
    if len(argv) == 4 and argv[1] == "logs":
        read = lambda p: pathlib.Path(p).read_text(encoding="utf-8-sig", errors="replace")
        return 0 if compare(read(argv[2]), read(argv[3]))["passed"] else 1
    args = list(argv[1:])
    cache_dir = None
    if "--original-cache" in args:
        i = args.index("--original-cache")
        cache_dir = args[i + 1]
        del args[i:i + 2]
    if len(args) != 4:
        setup_failed(__doc__)
    serial, original, patched, out = args
    out = pathlib.Path(out)
    out.mkdir(parents=True, exist_ok=True)
    original_log, original_status = verify_original_cached(serial, original, out, cache_dir) if cache_dir else verify_on_device(serial, original, "original", out)
    patched_log, patched_status = verify_on_device(serial, patched, "patched", out)
    verdict = compare(original_log, patched_log, original_status, patched_status)
    if verdict["newSoft"] and not verdict["newHard"] and not verdict["worseClasses"]:
        verdict = confirm_soft(serial, original, patched, out, original_log, patched_log, verdict)
    (out / "art_verify.json").write_text(json.dumps(verdict, indent=2) + "\n", encoding="utf-8")
    return 0 if verdict["passed"] else 1


def confirm_soft(serial, original, patched, out, original_log, patched_log, verdict):
    """logd can drop some of dex2oat's thousands of verifier lines, so a soft failure missing from the
    original's log may be a lost line. Both sides run up to twice more; a method counts only when it fails
    in every patched run and in no original run. Class states come from oatdump and lose nothing."""
    seen_original = set(failures(original_log)[1])
    in_every_patched = set(failures(patched_log)[1])
    confirmed = sorted(in_every_patched - seen_original)
    # Lines are lost more often while the emulator is busy, so a failure gets up to two more chances.
    for again in (2, 3):
        print(f"new soft failures: verifying both once more ({again}) to rule out lost log lines")
        original_again, _ = verify_on_device(serial, original, f"original-{again}", out)
        patched_again, _ = verify_on_device(serial, patched, f"patched-{again}", out)
        seen_original |= set(failures(original_again)[1])
        in_every_patched &= set(failures(patched_again)[1])
        confirmed = sorted(in_every_patched - seen_original)
        if not confirmed:
            break
    print(f"confirmed new soft failures: {len(confirmed)} of {len(verdict['newSoft'])}")
    for x in confirmed[:30]:
        print("  SOFT", x[:200])
    print("G2", "FAIL" if confirmed else "PASS", len(confirmed))
    return dict(verdict, newSoft=confirmed, passed=not confirmed, unconfirmed=sorted(set(verdict["newSoft"]) - set(confirmed)))


if __name__ == "__main__":
    try:
        code = main(sys.argv)
    except Exception:  # a crash is not a verdict either
        import traceback
        traceback.print_exc()
        code = SETUP
    sys.exit(code)
