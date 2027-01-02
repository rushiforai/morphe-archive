#!/usr/bin/env python3
"""Dump PairIP-hidden static String fields from a running original app.

This is the reusable version of the capture that recovered 1,462 / 1,464 strings
for The Weather Network and 1,495 strings for TuneIn 43.0.1:

  * install/keep the ORIGINAL (Play-signed) APK on the test device,
  * launch it normally (e.g. launcher intent / monkey),
  * wait a few seconds for the PairIP startup VM to finish,
  * attach Frida (never Frida spawn - PairIP rejects early injection),
  * reflectively read every static String field in the holder classes,
  * write the same JSON map shape as fields_tunein43.json.

The holder classes are auto-discovered from an apktool output tree (strict
holder classes have only static String fields, no methods and no assignments),
or loaded from a JSON list/dict.  Use --include-class for extra app classes whose
static strings you also want in the dump.

Examples:
  scripts/pairip-capture.py --discover --apktool-dir dist/tunein/decompiled/43.0.1/apktool
  scripts/pairip-capture.py --install dist/tunein/43.0.1-capture/x86_64_bundle \\
      --apktool-dir dist/tunein/decompiled/43.0.1/apktool \\
      --output dist/tunein/43.0.1-capture/fields_tunein43.json
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import shlex
import shutil
import subprocess
import sys
import tempfile
import time
import zipfile
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import pairip_common  # noqa: E402

TOOLS = Path(os.environ.get("ANDROID_TOOLS_HOME", Path.home() / ".local/share/android-tools"))
PYTOOLS = TOOLS / "pytools"
if PYTOOLS.is_dir():
    sys.path.insert(0, str(PYTOOLS))

SCRIPT_VERSION = "2"
_ABI_SPLIT_RE = re.compile(
    r"(?:^|[._-])(x86_64|arm64[-_]v8a|armeabi[-_]v7a|armeabi|x86|mips64|mips)(?:[._-]|$)",
    re.IGNORECASE,
)


def adb(serial: str | None, *args: str, timeout: int = 45, binary: bool = False):
    cmd = ["adb"]
    if serial:
        cmd += ["-s", serial]
    cmd += list(args)
    try:
        if binary:
            return subprocess.run(cmd, capture_output=True, timeout=timeout, check=False)
        return subprocess.run(
            cmd, capture_output=True, text=True, timeout=timeout, check=False
        )
    except subprocess.TimeoutExpired as exc:
        raise RuntimeError(f"adb command timed out: {' '.join(cmd)}") from exc


def adb_text(serial: str | None, *args: str, timeout: int = 45) -> str:
    result = adb(serial, *args, timeout=timeout)
    return (result.stdout or "").strip()


def _device_states() -> dict[str, str]:
    states: dict[str, str] = {}
    for line in adb_text(None, "devices").splitlines()[1:]:
        parts = line.split()
        if len(parts) >= 2:
            states[parts[0]] = parts[1]
    return states


def resolve_serial(explicit: str | None) -> str:
    cfg = Path.home() / ".config/strawdroid-adb"
    cfg_addr = cfg.read_text(encoding="utf-8").strip() if cfg.is_file() else ""
    states = _device_states()

    def ensure_ready(target: str) -> str:
        if states.get(target) != "device" and ":" in target:
            adb(None, "connect", target, timeout=15)
            states.update(_device_states())
        state = states.get(target)
        if state == "device":
            return target
        if state:
            raise RuntimeError(
                f"adb device {target} is '{state}' (expected 'device'). "
                "Check StrawDroid (`ssh strawdroid-ctl status`) or reconnect ADB."
            )
        raise RuntimeError(
            f"adb device {target} is not connected. Start StrawDroid (`ssh strawdroid-ctl start`) or pass --serial."
        )

    if explicit:
        return ensure_ready(explicit)
    if cfg_addr:
        return ensure_ready(cfg_addr)
    ready = sorted(dev for dev, st in states.items() if st == "device")
    if len(ready) == 1:
        return ready[0]
    if not ready:
        raise RuntimeError(
            "No adb device in 'device' state. Start StrawDroid (ssh strawdroid-ctl start) or pass --serial."
        )
    raise RuntimeError(
        "Multiple adb devices connected; pass --serial. Devices: " + ", ".join(ready)
    )


def _cached_frida_server(version: str, abi: str) -> Path | None:
    candidates = [
        TOOLS / "frida" / f"frida-server-{version}-android-{abi}",
        TOOLS / "frida" / f"frida-server-android-{abi}",
    ]
    for path in candidates:
        if path.is_file():
            return path
    return None


def _ensure_adb_root(serial: str) -> bool:
    if adb_text(serial, "shell", "id", "-u") == "0":
        return True
    adb(serial, "root", timeout=15)
    time.sleep(1.0)
    if ":" in serial:
        adb(None, "connect", serial, timeout=15)
        time.sleep(0.5)
    return adb_text(serial, "shell", "id", "-u") == "0"


def ensure_frida_server(
    serial: str,
    port: int,
    server_path: str,
    host_version: str,
    explicit_binary: str | None = None,
) -> None:
    quoted_path = shlex.quote(server_path)
    device_abi = adb_text(serial, "shell", "getprop", "ro.product.cpu.abi") or "x86_64"
    device_ver = adb_text(serial, "shell", f"{quoted_path} --version 2>/dev/null").splitlines()
    device_version = device_ver[0].strip() if device_ver else ""
    version_matches = bool(device_version and device_version == host_version)

    if not version_matches:
        local_bin = Path(explicit_binary).expanduser() if explicit_binary else _cached_frida_server(host_version, device_abi)
        if local_bin and local_bin.is_file():
            print(
                f"==> pushing {local_bin.name} to {server_path} "
                f"(device had {device_version or 'missing'}, host frida={host_version})",
                flush=True,
            )
            _ensure_adb_root(serial)
            adb(serial, "shell", "pkill -f frida-server >/dev/null 2>&1 || true")
            push = adb(serial, "push", str(local_bin), server_path, timeout=60)
            if push.returncode != 0:
                raise RuntimeError(
                    f"Failed to push {local_bin} to {server_path}: {(push.stdout + push.stderr).strip()}"
                )
            adb(serial, "shell", f"chmod 755 {quoted_path}")
            device_ver = adb_text(serial, "shell", f"{quoted_path} --version 2>/dev/null").splitlines()
            device_version = device_ver[0].strip() if device_ver else ""
            if device_version != host_version:
                raise RuntimeError(
                    f"Pushed {local_bin} but {server_path} --version reported '{device_version}' (expected {host_version})"
                )
        elif not device_version:
            raise RuntimeError(
                f"{server_path} is missing on device ({device_abi}) and no cached binary was found under {TOOLS / 'frida'}. "
                "Run scripts/setup-dev-env.sh (for x86_64) or pass --frida-binary."
            )
        else:
            raise RuntimeError(
                f"frida version mismatch: device {server_path} is {device_version}, host Python frida is {host_version}. "
                "Run scripts/setup-dev-env.sh (for x86_64) or pass --frida-binary matching the host version."
            )

    # Check if frida-server is already running on the requested port.
    pid = adb_text(serial, "shell", "pidof", "frida-server")
    if pid and port != 27042:
        cmdline = adb_text(serial, "shell", f"tr '\\0' ' ' </proc/{pid.split()[0]}/cmdline 2>/dev/null")
        if f":{port}" not in cmdline:
            _ensure_adb_root(serial)
            adb(serial, "shell", "pkill -f frida-server >/dev/null 2>&1 || true")
            time.sleep(0.3)
            pid = ""

    if not pid:
        _ensure_adb_root(serial)
        listen_args = f"-l 127.0.0.1:{port}"
        start_cmd = f"nohup {quoted_path} {listen_args} </dev/null >/data/local/tmp/frida-server.log 2>&1 &"
        adb(serial, "shell", start_cmd, timeout=15)
        for _ in range(20):
            time.sleep(0.25)
            if adb_text(serial, "shell", "pidof", "frida-server"):
                break
        else:
            adb(serial, "shell", f"su 0 sh -c {shlex.quote(start_cmd)}", timeout=15)
            for _ in range(20):
                time.sleep(0.25)
                if adb_text(serial, "shell", "pidof", "frida-server"):
                    break
        if not adb_text(serial, "shell", "pidof", "frida-server"):
            raise RuntimeError(
                "Could not start frida-server on the device. Check "
                "/data/local/tmp/frida-server.log and `adb shell id`."
            )

    fwd = adb(serial, "forward", f"tcp:{port}", f"tcp:{port}")
    if fwd.returncode != 0:
        raise RuntimeError(
            f"adb forward tcp:{port} tcp:{port} failed: {(fwd.stdout + fwd.stderr).strip()}"
        )


def _select_bundle_apks(apk_paths: list[Path]) -> list[Path]:
    """Select one ABI slice (preferring x86_64, else arm64-v8a) plus non-ABI splits."""
    abis_found: dict[Path, str] = {}
    for p in apk_paths:
        stem = p.stem
        m = _ABI_SPLIT_RE.search(stem)
        if m:
            abi = m.group(1).lower().replace("-", "_")
            abis_found[p] = abi

    pref_abi = None
    if "x86_64" in abis_found.values():
        pref_abi = "x86_64"
    elif "arm64_v8a" in abis_found.values():
        pref_abi = "arm64_v8a"

    selected: list[Path] = []
    for p in sorted(apk_paths):
        abi = abis_found.get(p)
        if abi and pref_abi and abi != pref_abi:
            continue
        selected.append(p)
    return selected


def _detect_package_from_apks(apks: list[Path]) -> tuple[str | None, Path | None]:
    aapt2 = shutil.which("aapt2")
    base_apk: Path | None = None
    pkg: str | None = None
    if aapt2:
        for p in apks:
            proc = subprocess.run(
                [aapt2, "dump", "badging", str(p)],
                capture_output=True,
                text=True,
                timeout=30,
                check=False,
            )
            if proc.returncode != 0:
                continue
            m = re.search(r"^package: name='([^']*)'", proc.stdout, re.M)
            if m and "split='" not in proc.stdout.splitlines()[0]:
                return m.group(1), p
            if m and pkg is None:
                pkg = m.group(1)
                base_apk = p
    return pkg, base_apk or (apks[0] if apks else None)


def install_original_bundle(
    serial: str,
    bundle_path: Path,
    package_hint: str | None,
    uninstall_first: bool,
    allow_patched: bool,
) -> str | None:
    """Install an APK, split bundle (.xapk/.apkm/.apks), or split directory."""
    tmp_dir: tempfile.TemporaryDirectory[str] | None = None
    try:
        if bundle_path.is_dir():
            raw_apks = sorted(
                p for p in bundle_path.iterdir() if p.is_file() and p.suffix.lower() == ".apk"
            )
            if not raw_apks:
                raise RuntimeError(f"No .apk files found in {bundle_path}")
            apks = _select_bundle_apks(raw_apks)
        elif bundle_path.suffix.lower() in (".xapk", ".apkm", ".apks"):
            tmp_dir = tempfile.TemporaryDirectory(prefix="pairip-install-")
            with zipfile.ZipFile(bundle_path) as zf:
                inner = [
                    n for n in zf.namelist() if not n.endswith("/") and n.lower().endswith(".apk")
                ]
                if not inner:
                    raise RuntimeError(f"No .apk files found inside {bundle_path}")
                extracted: list[Path] = []
                for idx, name in enumerate(sorted(inner)):
                    dest = Path(tmp_dir.name) / f"{idx:03d}_{Path(name).name}"
                    dest.write_bytes(zf.read(name))
                    extracted.append(dest)
            apks = _select_bundle_apks(extracted)
        else:
            apks = [bundle_path]

        detected_pkg, base_apk = _detect_package_from_apks(apks)
        pkg = package_hint or detected_pkg
        if not allow_patched and base_apk and pairip_common.is_morphe_signed_apk(base_apk):
            raise RuntimeError(
                f"{bundle_path} appears to be Morphe-patched (signed by CN=Morphe). "
                "PairIP capture requires the ORIGINAL Play-signed APK/bundle (or pass --allow-patched)."
            )

        if uninstall_first and pkg:
            adb(serial, "uninstall", pkg, timeout=30)

        print(f"==> installing {len(apks)} APK(s) from {bundle_path.name}", flush=True)
        if len(apks) == 1:
            res = adb(serial, "install", "-r", str(apks[0]), timeout=120)
        else:
            res = adb(serial, "install-multiple", "-r", *[str(p) for p in apks], timeout=180)
        if res.returncode != 0:
            out = (res.stdout + "\n" + res.stderr).strip()
            hint = " (signature mismatch? try --uninstall-first)" if "INSTALL_FAILED_UPDATE_INCOMPATIBLE" in out else ""
            raise RuntimeError(f"Install failed{hint}: {out}")
        return pkg
    finally:
        if tmp_dir is not None:
            tmp_dir.cleanup()


def check_installed_package(serial: str, package: str, allow_patched: bool) -> None:
    """Verify the package is installed and not signed by CN=Morphe."""
    pm_paths = adb_text(serial, "shell", "pm", "path", package)
    base_remote = None
    for line in pm_paths.splitlines():
        if line.startswith("package:"):
            p = line[len("package:") :].strip()
            if p.endswith("base.apk") or base_remote is None:
                base_remote = p
    if not base_remote:
        raise RuntimeError(
            f"Package {package} is not installed on {serial}. "
            "Install the original signed bundle first or pass --install <bundle>."
        )
    if allow_patched:
        return

    unverified = RuntimeError(
        f"Could not read the signature of installed {package} ({base_remote}), so it may be a "
        "patched build. Pass --install <original-bundle> --uninstall-first "
        "(or --allow-patched to skip this check)."
    )
    quoted = shlex.quote(base_remote)
    # adb joins its arguments with spaces, so the command has to be one string:
    # `exec-out sh -c "tail -c 4096 X"` would run a bare `tail` on the device.
    tail = adb(serial, "exec-out", f"tail -c 4096 {quoted}", timeout=20, binary=True)
    cd_off = pairip_common.find_eocd_cd_offset(tail.stdout)
    if not cd_off:
        raise unverified
    skip_blocks = max(0, cd_off - 65536) // 4096
    read_blocks = (cd_off + 4095) // 4096 - skip_blocks
    sig = adb(
        serial,
        "exec-out",
        f"dd if={quoted} bs=4096 skip={skip_blocks} count={read_blocks} 2>/dev/null",
        timeout=20,
        binary=True,
    )
    if b"APK Sig Block 42" not in sig.stdout:
        raise unverified
    if pairip_common.has_morphe_signer_block(sig.stdout):
        raise RuntimeError(
            f"Installed {package} ({base_remote}) is signed by CN=Morphe (a patched build). "
            "PairIP capture requires the ORIGINAL Play-signed APK. "
            "Pass --install <original-bundle> --uninstall-first (or --allow-patched to override)."
        )
    print("==> installed APK signature checked: not a Morphe build", flush=True)


def load_frida_bridge() -> str:
    try:
        import frida_tools  # type: ignore
    except ImportError as exc:
        raise RuntimeError(
            "Frida Python bindings / frida-tools are not installed. "
            "Run scripts/setup-dev-env.sh (installs frida + frida-tools into "
            f"{PYTOOLS})."
        ) from exc
    bridge = Path(frida_tools.__file__).resolve().parent / "bridges" / "java.js"
    if not bridge.is_file():
        raise RuntimeError(f"Frida Java bridge not found at {bridge}")
    return bridge.read_text(encoding="utf-8")


def build_js(classes_dotted: list[str], bridge: str) -> str:
    js_core = r"""
Java.perform(function () {
  var CLASSES = __CLASSES__;
  var out = 0, nulls = 0, root = {};
  CLASSES.forEach(function(cn) {
    try {
      var C = Java.use(cn).class;
      var fields = C.getDeclaredFields();
      var vals = {};
      var n = 0, nn = 0;
      for (var i = 0; i < fields.length; i++) {
        var f = fields[i];
        try {
          if (f.getType().getName() !== 'java.lang.String') continue;
          if ((f.getModifiers() & 8) === 0) continue;
          f.setAccessible(true);
          var v = f.get(null);
          n++;
          if (v === null) {
            nn++;
            vals[f.getName()] = null;
          } else {
            vals[f.getName()] = String(v);
            out++;
          }
        } catch (e2) {
          send({type: 'field_err', cls: cn, field: String(f.getName()), err: String(e2)});
        }
      }
      root[cn] = {count: n, nulls: nn, fields: vals};
      nulls += nn;
      send({type: 'class_done', cls: cn, count: n, nulls: nn});
    } catch (e) {
      send({type: 'class_err', cls: cn, err: String(e)});
    }
  });
  send({type: 'dump', classes: Object.keys(root).length, nonnull: out, nulls: nulls, data: root});
});
"""
    return bridge.strip() + "\nvar Java = bridge;\n" + js_core.replace(
        "__CLASSES__", json.dumps(classes_dotted)
    )


def wait_for_pid(serial: str, package: str, timeout: float) -> int | None:
    deadline = time.time() + timeout
    while time.time() < deadline:
        out = adb_text(serial, "shell", "pidof", package)
        if out:
            try:
                return int(out.split()[0])
            except ValueError:
                pass
        time.sleep(0.1)
    return None


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Dump PairIP-hidden static Strings from the original running app via Frida attach."
    )
    parser.add_argument("--package", help="Android package name (auto-detected if --install is given)")
    parser.add_argument("--output", help="Output JSON path (fields map compatible with existing restorers)")
    parser.add_argument("--apktool-dir", help="apktool output dir for auto-discovering strict holder classes")
    parser.add_argument("--classes-json", help="JSON list/dict of holder class descriptors or dotted names")
    parser.add_argument(
        "--include-class",
        action="append",
        default=[],
        help="extra class (descriptor or dotted name) to dump; repeatable",
    )
    parser.add_argument("--discover", action="store_true", help="only list auto-discovered holders and exit")
    parser.add_argument("--install", help="original APK, XAPK/APKM/APKS, or split dir to install before capture")
    parser.add_argument("--uninstall-first", action="store_true", help="uninstall existing package before --install")
    parser.add_argument("--allow-patched", action="store_true", help="skip the CN=Morphe original-APK check")
    parser.add_argument("--serial", help="adb serial (default: ~/.config/strawdroid-adb or only device)")
    parser.add_argument("--activity", help="launch component for `am start -n` (default: launcher via monkey)")
    parser.add_argument("--wait", type=float, default=4.0, help="seconds after launch before Frida attach (default 4)")
    parser.add_argument("--frida-port", type=int, default=27042)
    parser.add_argument("--frida-server", default="/data/local/tmp/frida-server")
    parser.add_argument("--frida-binary", help="local frida-server binary to push if missing/mismatched")
    parser.add_argument("--timeout", type=float, default=30.0, help="seconds to keep retrying for a complete dump (default 30)")
    parser.add_argument("--force", action="store_true", help="overwrite an existing output file")
    parser.add_argument("--allow-nulls", action="store_true", help="accept null fields instead of failing")
    parser.add_argument("--expect-min-classes", type=int, default=1)
    parser.add_argument("--expect-min-fields", type=int, default=1)
    parser.add_argument("--keep-running", action="store_true", help="do not force-stop the app after capture")
    args = parser.parse_args()

    descriptors: list[str] = []
    if args.apktool_dir:
        holders = pairip_common.find_holder_classes(args.apktool_dir)
        descriptors.extend(holders.keys())
        if args.discover:
            print(
                json.dumps(
                    {
                        "holder_classes": len(holders),
                        "holder_fields": sum(len(v) for v in holders.values()),
                        "classes": {k: v for k, v in holders.items()},
                    },
                    indent=2,
                )
            )
            return 0
        if not holders:
            print(
                "ERROR: no strict PairIP holder classes found in "
                f"{args.apktool_dir}; check the path or pass --classes-json.",
                file=sys.stderr,
            )
            return 2
    elif args.discover:
        parser.error("--discover needs --apktool-dir")
    if args.classes_json:
        descriptors.extend(pairip_common.read_class_spec(args.classes_json))
    for extra in args.include_class:
        descriptors.append(pairip_common.dotted_to_descriptor(extra))
    descriptors = sorted(set(descriptors))
    if not descriptors:
        parser.error("provide --apktool-dir or --classes-json (or --discover --apktool-dir)")
    if not args.output:
        parser.error("--output is required unless using --discover")
    if not args.package and not args.install:
        parser.error("--package is required unless --install is provided")
    output = Path(args.output).expanduser()
    if output.exists() and not args.force:
        print(f"ERROR: output exists: {output} (use --force to overwrite)", file=sys.stderr)
        return 2

    classes_dotted = sorted({pairip_common.descriptor_to_name(d) for d in descriptors})
    bridge = load_frida_bridge()
    try:
        import frida  # type: ignore
    except ImportError:
        print(
            "ERROR: frida Python module missing. Run scripts/setup-dev-env.sh.",
            file=sys.stderr,
        )
        return 2
    host_frida_version = str(getattr(frida, "__version__", ""))

    try:
        serial = resolve_serial(args.serial)
        package = args.package
        if args.install:
            install_path = Path(args.install).expanduser()
            if not install_path.exists():
                raise RuntimeError(f"--install path not found: {install_path}")
            package = install_original_bundle(
                serial,
                install_path,
                package,
                args.uninstall_first,
                args.allow_patched,
            )
            if not package:
                raise RuntimeError("Could not auto-detect package name from --install; pass --package.")

        assert package is not None
        print(f"==> device {serial}; package {package}; {len(classes_dotted)} classes", flush=True)
        check_installed_package(serial, package, args.allow_patched)
        version_out = adb_text(serial, "shell", "dumpsys", "package", package)
        version_match = re.search(r"versionName=(\S+)", version_out)
        installed_version = version_match.group(1) if version_match else "?"
        code_match = re.search(r"versionCode=(\d+)", version_out)
        installed = (installed_version, code_match.group(1) if code_match else "?")
        print(f"==> installed version {installed[0]} ({installed[1]})", flush=True)
        expected = pairip_common.apktool_version(args.apktool_dir) if args.apktool_dir else None
        if expected and expected != installed:
            raise RuntimeError(
                f"Installed {package} is {installed[0]} ({installed[1]}) but {args.apktool_dir} is "
                f"{expected[0]} ({expected[1]}). Holder names change between versions; install or "
                "decompile the matching build."
            )
        ensure_frida_server(
            serial,
            args.frida_port,
            args.frida_server,
            host_frida_version,
            args.frida_binary,
        )

        adb(serial, "shell", "am", "force-stop", package)
        time.sleep(0.4)
        adb(serial, "logcat", "-c")
        if args.activity:
            launch = adb(serial, "shell", "am", "start", "-W", "-n", args.activity)
            launch_out = (launch.stdout + "\n" + launch.stderr).strip()
            if launch.returncode != 0 or "Error:" in launch_out:
                print("ERROR: launch failed:", launch_out, file=sys.stderr)
                return 3
        else:
            launch = adb(
                serial,
                "shell",
                "monkey",
                "-p",
                package,
                "-c",
                "android.intent.category.LAUNCHER",
                "1",
            )
            launch_out = (launch.stdout + "\n" + launch.stderr).strip()
            if launch.returncode != 0 or any(
                err in launch_out
                for err in ("No activities found to run", "monkey aborted", "Error:")
            ):
                print("ERROR: launch failed:", launch_out, file=sys.stderr)
                return 3
        pid = wait_for_pid(serial, package, 20.0)
        if not pid:
            print("ERROR: app process did not start; recent logcat:", file=sys.stderr)
            print(adb_text(serial, "logcat", "-d", "-t", "80"), file=sys.stderr)
            return 3
        print(f"==> launched pid={pid}; waiting {args.wait:g}s for PairIP startup", flush=True)
        time.sleep(args.wait)
        alive = wait_for_pid(serial, package, 0.5)
        if not alive:
            print("ERROR: app died before capture; recent crash log:", file=sys.stderr)
            logcat = adb_text(serial, "logcat", "-d", "-t", "400")
            pkg_tokens = [package]
            first_seg = package.split(".")[0]
            if len(first_seg) > 3 and first_seg not in ("com", "org", "net", "app"):
                pkg_tokens.append(first_seg)
            keywords = ("FATAL EXCEPTION", "Fatal signal", "pairip", "PairIP", "Sending non-protected", *pkg_tokens)
            interesting = [
                line
                for line in logcat.splitlines()
                if any(k in line for k in keywords)
            ]
            print("\n".join(interesting[-40:]) or logcat[-2000:], file=sys.stderr)
            return 3
        pid = alive

        dev = frida.get_device_manager().add_remote_device(f"127.0.0.1:{args.frida_port}")
        session = dev.attach(pid)
        result: dict = {}
        errors: list[dict] = []
        script_errors: list[str] = []

        def on_message(message, data):
            if message.get("type") == "error":
                script_errors.append(str(message.get("stack") or message.get("description") or message))
                return
            if message.get("type") != "send":
                return
            payload = message.get("payload")
            if not isinstance(payload, dict):
                return
            kind = payload.get("type")
            if kind == "dump":
                result["dump"] = payload
            elif kind == "class_err":
                errors.append(payload)
                print(f"    class ERR {payload.get('cls')}: {payload.get('err')}", flush=True)
            elif kind == "field_err":
                errors.append(payload)
                print(f"    field ERR {payload.get('cls')}.{payload.get('field')}: {payload.get('err')}", flush=True)
            elif kind == "class_done":
                if payload.get("nulls") or payload.get("count") == 0:
                    print(
                        f"    class {payload.get('cls')}: {payload.get('count')} fields, "
                        f"{payload.get('nulls')} nulls",
                        flush=True,
                    )

        # PairIP may still be filling the fields, so read again until nothing is missing.
        source = build_js(classes_dotted, bridge)
        deadline = time.time() + args.timeout
        attempts = 0
        while True:
            attempts += 1
            result.clear()
            errors.clear()
            script = session.create_script(source)
            script.on("message", on_message)
            script.load()
            while "dump" not in result and not script_errors and time.time() < deadline:
                time.sleep(0.1)
            if script_errors or "dump" not in result:
                break
            incomplete = bool(errors) or (result["dump"].get("nulls") and not args.allow_nulls)
            if not incomplete or time.time() + 2 >= deadline:
                break
            print(f"==> attempt {attempts} incomplete; reading again in 2s", flush=True)
            script.unload()
            time.sleep(2)
        try:
            session.detach()
        except Exception:
            pass
        if not args.keep_running:
            adb(serial, "shell", "am", "force-stop", package)

        if script_errors:
            print("ERROR: Frida script failed:\n" + "\n".join(script_errors), file=sys.stderr)
            return 4
        if "dump" not in result:
            print(
                f"ERROR: no dump after {args.timeout:g}s (is PairIP still initialising? "
                "increase --wait, or check logcat for a PairIP crash)",
                file=sys.stderr,
            )
            return 4
        dump = result["dump"]
        data = dump.get("data") or {}
        n_classes = int(dump.get("classes", len(data)))
        n_nonnull = int(dump.get("nonnull", 0))
        n_nulls = int(dump.get("nulls", 0))
        print(f"==> DUMP classes={n_classes} nonnull={n_nonnull} nulls={n_nulls}", flush=True)
        if errors:
            print(
                f"ERROR: {len(errors)} class/field read errors (see above); fix class list/loader before using the dump.",
                file=sys.stderr,
            )
            return 5
        if n_classes < args.expect_min_classes or n_nonnull < args.expect_min_fields:
            print(
                "ERROR: dump is empty/incomplete "
                f"(need >= {args.expect_min_classes} classes and >= {args.expect_min_fields} non-null strings). "
                "Do NOT conclude PairIP blocked you: check that the original APK is installed, the app "
                "finished starting, the class names have the right descriptor slice (L...; not om/...), "
                "and increase --wait.",
                file=sys.stderr,
            )
            return 5
        if n_nulls and not args.allow_nulls:
            print(
                f"ERROR: {n_nulls} null fields - PairIP likely has not finished initialising. "
                "Increase --wait, make sure you launched the original signed app, or pass --allow-nulls.",
                file=sys.stderr,
            )
            return 5

        output.parent.mkdir(parents=True, exist_ok=True)
        output.write_text(json.dumps(data, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")
        digest = hashlib.sha256(output.read_bytes()).hexdigest()
        meta = {
            "script_version": SCRIPT_VERSION,
            "captured_at": datetime.now(timezone.utc).isoformat(),
            "package": package,
            "installed_version": installed_version,
            "installed_version_code": installed[1],
            "device_serial": serial,
            "output": str(output),
            "sha256": digest,
            "classes": n_classes,
            "nonnull_fields": n_nonnull,
            "null_fields": n_nulls,
            "class_list": classes_dotted,
            "wait_seconds": args.wait,
            "attempts": attempts,
        }
        meta_path = output.parent / (output.stem + ".meta.json")
        meta_path.write_text(json.dumps(meta, indent=2) + "\n", encoding="utf-8")
        print(f"==> wrote {output} ({digest[:16]}...)")
        print(f"==> wrote {meta_path}")
        return 0
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
