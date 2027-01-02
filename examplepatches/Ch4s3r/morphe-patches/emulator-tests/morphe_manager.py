from emulator import adb, screen_nodes, shell, tap, wait_until


def add_patches(manager_package, patches):
    device_directory = "/data/local/tmp/patches"
    shell(f"rm -rf {device_directory} && mkdir -p {device_directory} && chmod 755 {device_directory}")
    adb("push", patches, f"{device_directory}/{patches.name}")
    shell(f"chmod 644 {device_directory}/{patches.name}")
    shell(f"am start -a android.intent.action.VIEW -d file://{device_directory}/{patches.name}"
          f" -t application/octet-stream -p {manager_package}")
    tap("Add")


def patch_dialog_title():
    texts = [node.get("text") for node in screen_nodes()]
    return next((text for text in texts if text.startswith("To patch ")), None)


def open_app_to_patch(app_name):
    def dialog_of_app():
        tap(app_name)
        if wait_until(patch_dialog_title, "the patch dialog").startswith(f"To patch {app_name},"):
            return True
        shell("input keyevent BACK")

    wait_until(dialog_of_app, f"Morphe to open {app_name}")


def patch_and_root_mount(app_name, app_package, stock_bundle):
    adb("push", stock_bundle, f"/sdcard/Download/{stock_bundle.name}")
    open_app_to_patch(app_name)
    tap("No, I already have it")
    tap("Show roots")
    tap("Downloads")
    tap(stock_bundle.name)
    tap("Root mount mode")
    tap("Mount")
    module_log = f"/data/adb/modules/{app_package}-morphe/log.txt"
    wait_until(
        lambda: "Watching for framework restarts" in shell(f"cat {module_log}", check=False), "Morphe to mount the app",
    )


def mounted_apks(app_package):
    mounts = shell(f"cat /proc/$(pidof zygote64)/mountinfo | grep -F '/{app_package}-' | cut -d' ' -f5", check=False)
    return sorted(path.rpartition("/")[2] for path in mounts.splitlines() if path.endswith(".apk"))
