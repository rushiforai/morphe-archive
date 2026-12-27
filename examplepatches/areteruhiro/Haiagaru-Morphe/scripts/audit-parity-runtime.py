"""Run synthetic feature checks against isolated parityaudit APKs only.

Requires the final parity-fixed APKs, adb and a Frida server on the device.
No production package is selected. Run from the repository root.
"""
import argparse
import json
import pathlib
import subprocess
import sys
import time

import frida
import frida_tools

CHECKS = (
    "red-id-ng", "red-id-menu-settings", "thread-search-options", "chain-abone",
    "native-thread-context", "native-reader-ui", "viewer-filter-toolbar",
    "archive-date-control", "imgur-album-order", "optimization-shared",
    "version-parity", "response-menu-saved-order",
    "bottom-filter-resize", "existing-ng-actions", "optimization-model",
    "post-mail-input", "poster-highlight-preview", "red-id-menu", "release-settings",
    "search-result-indices", "shared-ng-display",
    "shared-ng-events", "shared-ng-exceptions-search", "shared-ng-native-scope",
    "shared-ng-rule-choice-model", "shared-ng-v8-index",
    "thread-visibility",
    "shared-ng-receive", "shared-ng-parent-receive", "shared-ng-regex-receive",
    "portable-backup-settings", "optional-features", "visibility-projection", "home-tab-sort", "auto-reload-native-parity",
    "settings-catalog",
    "viewer-posting-parity", "bottom-filter-background", "bakusai-timeout-policy",
    "ua-android14", "site-card-id", "thread-navigation-parity",
)
DEFAULT_CHECKS = tuple(name for name in CHECKS if name not in
        ("chain-abone", "native-thread-context", "bottom-filter-resize", "release-settings",
                        "red-id-menu", "thread-visibility", "viewer-filter-toolbar",
                        "shared-ng-receive", "optional-features", "visibility-projection", "home-tab-sort", "auto-reload-native-parity"))
EXTENDED_CHECKS = ("thread-search-header-native", "ua-template-restoration", "edge-level", "refresh-targets",
                   "auto-reload-minimum")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("version", choices=("191", "226", "242"))
    parser.add_argument("--checks", nargs="+", choices=CHECKS + EXTENDED_CHECKS, default=DEFAULT_CHECKS)
    parser.add_argument("--keep-screen", action="store_true",
                        help="Use the already open isolated activity (for thread checks)")
    parser.add_argument("--worker", action="store_true", help=argparse.SUPPRESS)
    args = parser.parse_args()
    package = "app.haiagaru.verify.parityaudit" + args.version
    adb = ["adb", "-s", args.serial]
    def command(*parts):
        return subprocess.check_output(adb + list(parts), text=True).strip()
    if command("shell", "pm", "path", package).find("package:") < 0:
        raise RuntimeError("Isolated package is not installed: " + package)
    if not args.worker:
        results = []
        for name in args.checks:
            argv = [sys.executable, __file__, args.serial, args.version,
                    "--worker", "--checks", name]
            if args.keep_screen:
                argv.append("--keep-screen")
            output = pathlib.Path("build", f"parity-runtime-{args.version}-{name}.json")
            output.unlink(missing_ok=True)
            try:
                subprocess.run(argv, timeout=50, check=False)
                # A failed Frida attach can exit before a result is written.
                # Retry only that infrastructure failure, never a failed assertion.
                if not output.exists():
                    command("shell", "am", "force-stop", package)
                    subprocess.run(argv, timeout=50, check=False)
                record = json.loads(output.read_text(encoding="utf-8"))[0] if output.exists() else {
                    "check": name, "status": "failed", "error": "worker exited without a result"}
            except subprocess.TimeoutExpired:
                command("shell", "am", "force-stop", package)
                record = {"check": name, "status": "failed", "error": "worker timed out"}
            results.append(record)
        pathlib.Path("build", "parity-runtime-" + args.version + ".json").write_text(
            json.dumps(results, ensure_ascii=False, indent=2), encoding="utf-8")
        if any(item["status"] == "failed" for item in results):
            raise SystemExit(1)
        return
    if not args.keep_screen:
        command("shell", "am", "force-stop", package)
        command("shell", "am", "start", "-n",
                package + "/jp.syoboi.a2chMate.activity.HomeActivity")
    pid = ""
    for _ in range(30):
        try:
            pid = command("shell", "pidof", package).split()[0]
            break
        except (subprocess.CalledProcessError, IndexError):
            time.sleep(0.5)
    if not pid:
        raise RuntimeError("Isolated process did not start")
    if not args.keep_screen:
        # Let native application initialization finish before attaching ART.
        time.sleep(2)
    bridge = (pathlib.Path(frida_tools.__file__).parent / "bridges" / "java.js").read_text(encoding="utf-8")
    device = frida.get_device(args.serial, timeout=15)
    session = device.attach(int(pid))
    results = []
    try:
        for name in args.checks:
            if name in ("release-settings", "settings-catalog", "viewer-posting-parity") and not args.keep_screen:
                launch = session.create_script(bridge + """
const Java=bridge;
rpc.exports={launch(){return new Promise((resolve,reject)=>Java.perform(()=>Java.scheduleOnMainThread(()=>{
  try {
    const app=Java.use('android.app.ActivityThread').currentApplication();
    const Intent=Java.use('android.content.Intent');
    const intent=Intent.$new().setClassName(String(app.getPackageName()),'app.morphe.extension.chmate.HaiagaruSettingsActivity');
    intent.addFlags(0x10000000); app.startActivity(intent); resolve(true);
  } catch(e) { reject(Error(String(e.stack||e))); }
})));}};
""")
                launch.load()
                try:
                    launch.exports_sync.launch()
                    time.sleep(2)
                finally:
                    launch.unload()
            source = pathlib.Path("scripts", name + "-runtime.js").read_text(encoding="utf-8-sig")
            # Adapt verification package guards to this runner's isolated package.
            source = source.replace(
                r"^jp\.co\.airfront\.android\.a2chMate\.haiagaru\.bindings(191|226|242)$",
                r"^app\.haiagaru\.verify\.parityaudit(191|226|242)$")
            source = source.replace(
                r"\.haiagaru\.(settingsfix191|resumefix226|resumefix242)$",
                r"^app\.haiagaru\.verify\.parityaudit(191|226|242)$")
            source = source.replace(r"\.haiagaru\.\(settingsfix191|resumefix226|resumefix242\)$",
                                    r"^app\.haiagaru\.verify\.parityaudit(191|226|242)$")
            source = source.replace("pkg.includes('.haiagaru.')", "pkg.startsWith('app.haiagaru.verify.parityaudit')")
            source = source.replace(r"\.haiagaru\.bindings(191|226|242)$",
                                    r"^app\.haiagaru\.verify\.parityaudit(191|226|242)$")
            source = source.replace(r"\.bindings(191|226|242)$",
                                    r"\.parityaudit(191|226|242)$")
            source = source.replace(r"\.bindings(191|226|242)$",
                                    r"^app\.haiagaru\.verify\.parityaudit(191|226|242)$")
            source = source.replace(r"[.]reporter(191|226|242)$", r"[.]parityaudit(191|226|242)$")
            source = source.replace(
                r"^jp[.]co[.]airfront[.]android[.]a2chMate[.]haiagaru[.](settingsfix191|resumefix226|resumefix242)$",
                r"^app[.]haiagaru[.]verify[.]parityaudit(191|226|242)$")
            script = session.create_script(bridge + "\nconst Java=bridge;\n" + source)
            try:
                script.load()
                result = script.exports_sync.test()
                record = {"check": name, "status": "passed", "result": result}
            except Exception as error:
                record = {"check": name, "status": "failed", "error": str(error)}
            finally:
                try:
                    script.unload()
                except frida.InvalidOperationError:
                    pass
            results.append(record)
            print(args.version, name, record["status"], flush=True)
            pathlib.Path("build", f"parity-runtime-{args.version}-{name}.json").write_text(
                json.dumps(results, ensure_ascii=False, indent=2), encoding="utf-8")
            if session.is_detached:
                raise RuntimeError("Isolated process exited during " + name)
    finally:
        session.detach()
    if any(item["status"] == "failed" for item in results):
        raise SystemExit(1)


if __name__ == "__main__":
    main()
