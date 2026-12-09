"""Build the landscape divider overlay on the exact verified dev.1 bundle."""
from copy import copy
from pathlib import Path
import runpy
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
PREVIOUS = runpy.run_path(str(HERE.parent / "v2.4.4-dev.1/build_candidate.py"))
api, assemble, replace = (PREVIOUS[key] for key in ("api", "assemble", "replace"))
OLD, NEW = "2.4.4-dev.1", "2.4.4-dev.2"
BASE_SHA = "2c21d4d564aa6d2ce94d846c9872b49f1b3353d54153567b72760528a6f07d4c"
ACTIVITY = "Lcom/sauzask/nicoid/NicoidVideoActivity;"
FRAGMENT = "Lcom/sauzask/nicoid/NicoidVideoFragment;"
DIVIDER = "Le/e/a/LandscapeDivider;"


def patch_fragment(raw):
    start = raw.index(".method public final i(I)V")
    end = raw.index(".end method", start)
    method = replace(raw[start:end], "    return-void", f"""    iget-object v0, p0, {FRAGMENT}->x1:Landroid/view/View;
    invoke-static {{v0}}, {DIVIDER}->install(Landroid/view/View;)V

    return-void""")
    return raw[:start] + method + raw[end:]


def patch_activity(raw):
    old = "    invoke-static {p0, p1}, Le/e/a/PlayerGestures;->touch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z"
    return replace(raw, old, f"""    invoke-static {{p0, p1}}, {DIVIDER}->route(Landroid/app/Activity;Landroid/view/MotionEvent;)Z
    move-result v0
    if-eqz v0, :ordinary_touch
    return v0

    :ordinary_touch
{old}""")


def build(base, smali, divider_dex, output):
    api.require(api.sha(base.read_bytes()) == BASE_SHA, "Expected verified dev.1")
    cp = ":".join(str(p.resolve()) for p in sorted(smali.rglob("*.jar")))
    api.require(bool(cp), "Missing pinned smali")
    helpers, delta = "nicoid/helpers.mpe", "nicoid/method-delta.dex"
    sdk, manifest = "nicoid/cast-sdk.zip", "META-INF/MANIFEST.MF"
    with TemporaryDirectory() as tmp, ZipFile(base) as original:
        work = Path(tmp)
        h = work / "helpers"
        d = work / "delta"
        helper_classes = api.disassemble(original.read(helpers), h, cp)
        delta_classes = api.disassemble(original.read(delta), d, cp)
        versions = PREVIOUS["PREVIOUS"]["DEV1"]["base"]["base_tools"]["previous"].VERSIONS
        version_changes = {}
        for owner in versions:
            old_class = helper_classes[owner][1]
            api.require(OLD in old_class, "Missing original version")
            version_changes[owner] = old_class.replace(OLD, NEW)

        def install_divider(data):
            late = work / "sdk3"
            classes = api.disassemble(data, late, cp)
            added = api.disassemble(divider_dex.read_bytes(), work / "new-helpers", cp)
            api.require(set(added) == {DIVIDER} and DIVIDER not in classes, "Unexpected divider class list")
            return assemble(classes, late, cp, {}, added)

        updates = {
            helpers: assemble(helper_classes, h, cp, version_changes),
            delta: assemble(delta_classes, d, cp, {
                ACTIVITY: patch_activity(delta_classes[ACTIVITY][1]),
                FRAGMENT: patch_fragment(delta_classes[FRAGMENT][1]),
            }),
            sdk: PREVIOUS["PREVIOUS"]["patch_zip"](original.read(sdk), "sdk-3.dex", install_divider),
            manifest: replace(original.read(manifest), f"Version: {OLD}\r\n".encode(),
                              f"Version: {NEW}\r\n".encode()),
        }
        with ZipFile(output, "x") as candidate:
            for info in original.infolist():
                candidate.writestr(copy(info), updates.get(info.filename, original.read(info.filename)), compresslevel=9)
        with ZipFile(output) as candidate:
            api.require(candidate.testzip() is None and candidate.namelist() == original.namelist(),
                        "Invalid candidate layout")
            for name in candidate.namelist():
                api.require(candidate.read(name) == updates.get(name, original.read(name)), "MPP member " + name)
    print(NEW, api.sha(output.read_bytes()))


if __name__ == "__main__":
    build(*map(Path, sys.argv[1:]))
