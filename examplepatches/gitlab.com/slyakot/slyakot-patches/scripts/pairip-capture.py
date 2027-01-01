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
  scripts/pairip-capture.py --package tunein.player --activity tunein.player/.HomeActivity \\
      --apktool-dir dist/tunein/decompiled/43.0.1/apktool \\
      --output dist/tunein/43.0.1-capture/fields_tunein43.json
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import time
from datetime import datetime, timezone
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import pairip_common  # noqa: E402

TOOLS = Path(os.environ.get("ANDROID_TOOLS_HOME", Path.home() / ".local/share/android-tools"))
PYTOOLS = TOOLS / "pytools"
if PYTOOLS.is_dir():
    sys.path.insert(0, str(PYTOOLS))

SCRIPT_VERSION = "1"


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


def adb_text(serial: str, *args: str, timeout: int = 45) -> str:
    result = adb(serial, *args, timeout=timeout)
    return (result.stdout or "").strip()


def resolve_serial(explicit: str | None) -> str:
    cfg = Path.home() / ".config/strawdroid-adb"
    cfg_addr = cfg.read_text(encoding="utf-8").strip() if cfg.is_file() else ""
    devices_out = adb_text(None, "devices").splitlines()[1:]
    connected = {
        line.split()[0]
        for line in devices_out
        if len(line.split()) >= 2 and line.split()[1] == "device"
    }
    if explicit:
        if explicit not in connected and ":" in explicit:
            adb(None, "connect", explicit, timeout=15)
        return explicit
    if cfg_addr:
        if cfg_addr not in connected:
            adb(None, "connect", cfg_addr, timeout=15)
        if cfg_addr in connected or cfg_addr in adb_text(None, "devices"):
            return cfg_addr
    if len(connected) == 1:
        return next(iter(connected))
    if not connected:
        raise RuntimeError(
            "No adb device connected. Start StrawDroid (ssh strawdroid-ctl start) or pass --serial."
        )
    raise RuntimeError("Multiple adb devices connected; pass --serial. Devices: " + ", ".join(sorted(connected)))


def ensure_frida_server(serial: str, port: int, server_path: str) -> None:
    pid = adb_text(serial, "shell", "pidof", "frida-server")
    if not pid:
        uid = adb_text(serial, "shell", "id", "-u")
        addr = serial
        if uid != "0":
            root = adb(serial, "root")
            time.sleep(1.0)
            if ":" in addr:
                adb(None, "connect", addr, timeout=15)
                time.sleep(0.5)
        exists = adb_text(serial, "shell", "ls", server_path)
        if "No such file" in exists or not exists:
            raise RuntimeError(
                f"frida-server not running and {server_path} missing on device. "
                "Install frida-server matching the host frida version in /data/local/tmp/."
            )
        # Try the normal root/shell background start; fall back to su if it is available.
        start_cmd = f"nohup {server_path} >/data/local/tmp/frida-server.log 2>&1 &"
        adb(serial, "shell", start_cmd)
        for _ in range(20):
            time.sleep(0.25)
            if adb_text(serial, "shell", "pidof", "frida-server"):
                break
        else:
            adb(serial, "shell", f"su 0 sh -c '{start_cmd}'")
            for _ in range(20):
                time.sleep(0.25)
                if adb_text(serial, "shell", "pidof", "frida-server"):
                    break
        if not adb_text(serial, "shell", "pidof", "frida-server"):
            raise RuntimeError(
                "Could not start frida-server on the device. Check "
                "/data/local/tmp/frida-server and `adb shell id`."
            )
    adb(serial, "forward", f"tcp:{port}", f"tcp:{port}")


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
    parser.add_argument("--package", help="Android package name (e.g. tunein.player)")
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
    parser.add_argument("--serial", help="adb serial (default: ~/.config/strawdroid-adb or only device)")
    parser.add_argument("--activity", help="launch component for `am start -n` (default: launcher via monkey)")
    parser.add_argument("--wait", type=float, default=4.0, help="seconds after launch before Frida attach (default 4)")
    parser.add_argument("--frida-port", type=int, default=27042)
    parser.add_argument("--frida-server", default="/data/local/tmp/frida-server")
    parser.add_argument("--timeout", type=float, default=30.0, help="seconds to wait for the dump")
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
    if not args.package or not args.output:
        parser.error("--package and --output are required unless using --discover")
    output = Path(args.output).expanduser()
    if output.exists() and not args.force:
        print(f"ERROR: output exists: {output} (use --force to overwrite)", file=sys.stderr)
        return 2

    classes_dotted = sorted({pairip_common.descriptor_to_name(d) for d in descriptors})
    bridge = load_frida_bridge()
    try:
        import frida  # type: ignore
    except ImportError as exc:
        print(
            "ERROR: frida Python module missing. Run scripts/setup-dev-env.sh.",
            file=sys.stderr,
        )
        return 2

    try:
        serial = resolve_serial(args.serial)
        print(f"==> device {serial}; package {args.package}; {len(classes_dotted)} classes", flush=True)
        version_out = adb_text(serial, "shell", "dumpsys", "package", args.package)
        version_match = re.search(r"versionName=(\S+)", version_out)
        installed_version = version_match.group(1) if version_match else "?"
        print(f"==> installed versionName={installed_version}", flush=True)
        ensure_frida_server(serial, args.frida_port, args.frida_server)

        adb(serial, "shell", "am", "force-stop", args.package)
        time.sleep(0.4)
        adb(serial, "logcat", "-c")
        if args.activity:
            launch = adb(serial, "shell", "am", "start", "-W", "-n", args.activity)
        else:
            launch = adb(
                serial, "shell", "monkey", "-p", args.package, "-c",
                "android.intent.category.LAUNCHER", "1",
            )
        if launch.returncode != 0:
            print("ERROR: launch failed:", (launch.stdout + launch.stderr).strip(), file=sys.stderr)
            return 3
        pid = wait_for_pid(serial, args.package, 20.0)
        if not pid:
            print("ERROR: app process did not start; recent logcat:", file=sys.stderr)
            print(adb_text(serial, "logcat", "-d", "-t", "80"), file=sys.stderr)
            return 3
        print(f"==> launched pid={pid}; waiting {args.wait:g}s for PairIP startup", flush=True)
        time.sleep(args.wait)
        alive = wait_for_pid(serial, args.package, 0.5)
        if not alive:
            print("ERROR: app died before capture; recent crash log:", file=sys.stderr)
            logcat = adb_text(serial, "logcat", "-d", "-t", "400")
            interesting = [
                line
                for line in logcat.splitlines()
                if any(k in line for k in ("FATAL EXCEPTION", "Fatal signal", "pairip", "PairIP", "Sending non-protected", "tunein"))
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

        script = session.create_script(build_js(classes_dotted, bridge))
        script.on("message", on_message)
        script.load()
        deadline = time.time() + args.timeout
        while "dump" not in result and not script_errors and time.time() < deadline:
            time.sleep(0.1)
        try:
            session.detach()
        except Exception:
            pass
        if not args.keep_running:
            adb(serial, "shell", "am", "force-stop", args.package)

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
            "package": args.package,
            "installed_version": installed_version,
            "device_serial": serial,
            "output": str(output),
            "sha256": digest,
            "classes": n_classes,
            "nonnull_fields": n_nonnull,
            "null_fields": n_nulls,
            "class_list": classes_dotted,
            "wait_seconds": args.wait,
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
