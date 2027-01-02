import argparse
import hashlib
import json
import sqlite3
import subprocess
import tempfile
import uuid
import zipfile
from pathlib import Path

from apatch import apatch_apk, install as install_apatch, install_with_root, patched_kernel
from emulator import (
    SYSTEM_IMAGE, adb, create_avd_if_missing, current_activity, find_node, has_label, is_running, is_visible,
    load_snapshot, save_snapshot, screen_nodes, shell, snapshot_names, start, stop, tap, tap_node, wait_until,
)
from morphe_manager import add_patches, mounted_apks, patch_and_root_mount

PACKAGE = "com.tudorspan.recipekeeper"
SPLASH_ACTIVITY = f"{PACKAGE}/crc6494081064acdf378e.SplashScreenPage"
DATABASE = f"/data/data/{PACKAGE}/databases/RecipeKeeper.db"
PATCH_NAME = "Unlock Recipe Keeper Pro"
PAYWALL_TITLE = "Upgrade to Recipe Keeper Pro"
FREE_RECIPE_LIMIT = 20
SNAPSHOT_VERSION = 1
RECIPE_OVER_LIMIT = "RecipeOverTheFreeLimit"


def launch():
    shell(f"am force-stop {PACKAGE}")
    shell(f"am start -n {SPLASH_ACTIVITY}")


def finish_onboarding():
    launch()
    wait_until(lambda: "OnboardingPage" in current_activity(), "the onboarding page")

    def start_button_on_last_page():
        shell("for page in 1 2 3; do input swipe 900 1200 150 1200 200; sleep 0.5; done")
        return find_node("Let's get started")

    tap_node(wait_until(start_button_on_last_page, "the last onboarding page"))
    wait_until(lambda: "HomePage" in current_activity(), "the home page")


def read_recipe_titles(local_database):
    adb("pull", DATABASE, local_database)
    with sqlite3.connect(local_database) as connection:
        return [title for (title,) in connection.execute("SELECT Title FROM Recipes WHERE IsDeleted = 0")]


def fill_up_to_free_limit(local_database):
    shell(f"am force-stop {PACKAGE}")
    existing_recipes = len(read_recipe_titles(local_database))
    added_date = 639343702173070010
    with sqlite3.connect(local_database) as connection:
        connection.executemany(
            "INSERT INTO Recipes (Id, IsDeleted, IsDirty, VersionNo, LastModified, Title, Course, Source, ServingSize,"
            " PreparationTime, CookingTime, Ingredients, Directions, Notes, Rating, IsFavourite, AddedDate)"
            " VALUES (?, 0, 0, 0, ?, ?, '', '', '', 0, 0, '1 egg', 'Boil', '', 0, 0, ?)",
            [(str(uuid.uuid4()), added_date, f"Test recipe {number}", added_date)
             for number in range(existing_recipes, FREE_RECIPE_LIMIT)],
        )
    adb("push", local_database, "/data/local/tmp/recipes.db")
    shell(f"cat /data/local/tmp/recipes.db > {DATABASE} && rm -f {DATABASE}-journal {DATABASE}-wal {DATABASE}-shm")


def new_recipe_button_at_free_limit():
    nodes = screen_nodes()
    if any(has_label(node, f"All recipes ({FREE_RECIPE_LIMIT})") for node in nodes):
        return next((node for node in nodes if node.get("content-desc") == "New recipe"), None)


def new_recipe_menu_item():
    return next((node for node in screen_nodes() if node.get("text") == "New recipe"), None)


def title_field_or_paywall():
    nodes = screen_nodes()
    if any(has_label(node, PAYWALL_TITLE) for node in nodes):
        return "paywall"
    if "RecipeEditPage" in current_activity():
        return next((node for node in nodes if node.get("class") == "android.widget.EditText"), None)


def try_to_add_recipe_over_limit(local_database):
    launch()
    tap_node(wait_until(new_recipe_button_at_free_limit, f"{FREE_RECIPE_LIMIT} recipes on the home page"))
    tap_node(wait_until(new_recipe_menu_item, "the new recipe menu"))
    title_field = wait_until(title_field_or_paywall, "the paywall or editor")
    if title_field == "paywall":
        return "paywall"
    tap_node(title_field)
    shell(f"input text {RECIPE_OVER_LIMIT}")
    tap("Save")
    wait_until(lambda: "RecipeEditPage" not in current_activity() or is_visible(PAYWALL_TITLE), "the recipe to save")
    if RECIPE_OVER_LIMIT in read_recipe_titles(local_database):
        return "saved"
    return "paywall" if is_visible(PAYWALL_TITLE) else "not saved"


def install_with_full_free_version(apks, local_database):
    adb("uninstall", PACKAGE, check=False)
    adb("install-multiple", *apks)
    finish_onboarding()
    fill_up_to_free_limit(local_database)


def outcome_of(steps):
    try:
        return steps()
    except TimeoutError as timeout:
        return f"{timeout} (stuck at {current_activity()})"


def prepare_snapshot(stock_bundle, stock_apks, local_database):
    digest = hashlib.sha256(f"{SNAPSHOT_VERSION} {SYSTEM_IMAGE} {apatch_apk()}".encode() + stock_bundle.read_bytes())
    snapshot = f"ready-{digest.hexdigest()[:16]}"
    create_avd_if_missing()
    kernel = patched_kernel()
    if snapshot in snapshot_names():
        if is_running():
            load_snapshot(snapshot)
        else:
            start("-snapshot", snapshot, "-kernel", kernel)
        return snapshot
    if is_running():
        stop()
    start("-no-snapshot-load", "-wipe-data", "-kernel", kernel)
    for animation in ["window_animation_scale", "transition_animation_scale", "animator_duration_scale"]:
        shell(f"settings put global {animation} 0")
    install_apatch()
    install_with_full_free_version(stock_apks, local_database)
    shell(f"am force-stop {PACKAGE}; input keyevent HOME")
    save_snapshot(snapshot)
    return snapshot


def patch(stock_bundle, patches, working_directory):
    patched_apk = working_directory / "patched.apk"
    report = working_directory / "report.json"
    subprocess.run(
        ["morphe-desktop", "patch", "--patches", patches, "--exclusive", "--enable", PATCH_NAME,
         "--result-file", report, "--out", patched_apk, "--temporary-files-path", working_directory / "patching",
         stock_bundle],
        check=True,
    )
    applied_patches = json.loads(report.read_text())["appliedPatches"]
    if applied_patches != [PATCH_NAME]:
        raise RuntimeError(f"Expected only '{PATCH_NAME}' to be applied, got {applied_patches}")
    return patched_apk


def expect(description, actual, expected):
    passed = actual == expected
    outcome = f"PASS: {description}: {actual}" if passed else f"FAIL: {description}: {actual}, expected {expected}"
    print(outcome, flush=True)
    return passed


def main():
    parser = argparse.ArgumentParser(description="Checks in an emulator that the Recipe Keeper patch unlocks Pro.")
    parser.add_argument("stock_bundle", type=Path, help="unpatched Recipe Keeper as .apks, .apkm or .xapk")
    parser.add_argument("patches", type=Path, help="patch bundle to test, an .mpp file")
    parser.add_argument("--root-mount-with", type=Path, metavar="MANAGER_APK",
                        help="also patch and root mount the app with this Morphe Manager")
    parser.add_argument("--keep-emulator", action="store_true", help="leave the emulator running afterwards")
    arguments = parser.parse_args()

    with tempfile.TemporaryDirectory() as directory:
        working_directory = Path(directory)
        local_database = working_directory / "recipes.db"
        patched_apk = patch(arguments.stock_bundle, arguments.patches, working_directory)
        with zipfile.ZipFile(arguments.stock_bundle) as bundle:
            stock_apks = [bundle.extract(name, working_directory / "stock")
                          for name in bundle.namelist() if name.endswith(".apk")]

        def add_to_normal_install():
            install_with_full_free_version([patched_apk], local_database)
            return try_to_add_recipe_over_limit(local_database)

        def add_to_root_mounted_app():
            manager_package = install_with_root(arguments.root_mount_with)
            add_patches(manager_package, arguments.patches)
            patch_and_root_mount("Recipe Keeper", PACKAGE, arguments.stock_bundle)
            print(f"Morphe mounted the patched app over: {', '.join(mounted_apks(PACKAGE))}", flush=True)
            return try_to_add_recipe_over_limit(local_database)

        try:
            snapshot = prepare_snapshot(arguments.stock_bundle, stock_apks, local_database)
            results = [expect("unpatched app blocks recipe 21",
                              outcome_of(lambda: try_to_add_recipe_over_limit(local_database)), "paywall")]
            if arguments.root_mount_with:
                load_snapshot(snapshot)
                results.append(expect("root mounted app saves recipe 21", outcome_of(add_to_root_mounted_app), "saved"))
            results.append(expect("normally installed app saves recipe 21", outcome_of(add_to_normal_install), "saved"))
        finally:
            if not arguments.keep_emulator:
                stop()
    raise SystemExit(0 if all(results) else 1)


if __name__ == "__main__":
    main()
