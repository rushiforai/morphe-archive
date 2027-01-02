import gzip
import os
import subprocess
import zipfile
from pathlib import Path

import emulator
from emulator import adb, find_node, shell, tap, tap_node, wait_until

APATCH_PACKAGE = "me.bmax.apatch"
DEVICE_DIRECTORY = "/data/local/tmp/apatch"
SUPERUSER_LIST = "/data/adb/ap/package_config"


def apatch_apk():
    return Path(os.environ["APATCH_APK"])


def patched_kernel():
    kernel = Path(os.environ["ANDROID_USER_HOME"]) / f"kernel-{apatch_apk().stem}"
    if not kernel.exists():
        patch_kernel(kernel)
    return kernel


def patch_kernel(output):
    system_image = Path(os.environ["ANDROID_HOME"], *emulator.SYSTEM_IMAGE.split(";"))
    stock_kernel = output.with_suffix(".stock")
    stock_kernel.write_bytes(gzip.decompress((system_image / "kernel-ranchu").read_bytes()))
    emulator.start("-no-snapshot")
    shell(f"mkdir -p {DEVICE_DIRECTORY}")
    adb("push", stock_kernel, f"{DEVICE_DIRECTORY}/kernel")
    with zipfile.ZipFile(apatch_apk()) as archive:
        for entry, name in {"lib/arm64-v8a/libkptools.so": "kptools", "assets/kpimg": "kpimg"}.items():
            local_file = output.with_suffix(f".{name}")
            local_file.write_bytes(archive.read(entry))
            adb("push", local_file, f"{DEVICE_DIRECTORY}/{name}")
            local_file.unlink()
    shell(f"cd {DEVICE_DIRECTORY} && chmod 755 kptools && ./kptools -p -i kernel -k kpimg -o kernel.patched")
    adb("pull", f"{DEVICE_DIRECTORY}/kernel.patched", output)
    stock_kernel.unlink()
    shell(f"rm -r {DEVICE_DIRECTORY}")
    emulator.stop()


def install():
    adb("install", apatch_apk())
    shell(f"am start -n {APATCH_PACKAGE}/.ui.MainActivity")
    tap_node(wait_until(lambda: find_node("Install") or None, "the APatch install button", 60))
    wait_until(lambda: shell("[ -s /data/adb/ap/version ] && echo installed", check=False) == "installed", "APatch", 120)
    shell("sync")
    emulator.reboot()


def install_with_root(apk):
    adb("install", apk)
    package = subprocess.run(
        [next(Path(os.environ["ANDROID_HOME"]).glob("build-tools/*/aapt2")), "dump", "packagename", apk],
        capture_output=True, text=True, check=True,
    ).stdout.strip()
    user_id = shell(f"pm list packages -U {package} | grep '^package:{package} '").rpartition("uid:")[2]
    shell(f"printf 'pkg,exclude,allow,uid,to_uid,sctx\\n{package},0,1,{user_id},0,u:r:magisk:s0\\n' > {SUPERUSER_LIST}")
    adb("install", "-r", apk)
    wait_until(
        lambda: shell(f"/system/xbin/su {user_id} /system/bin/su -c 'id -u'", check=False) == "0",
        f"APatch to grant root to {package}",
    )
    return package
