"""Build the landscape divider overlay on the exact verified dev.2 bundle."""
from copy import copy
from pathlib import Path
import runpy
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
PREVIOUS = runpy.run_path(str(HERE.parent / "v2.4.4-dev.2/build_candidate.py"))
api, assemble, replace = (PREVIOUS[key] for key in ("api", "assemble", "replace"))
OLD, NEW = "2.4.4-dev.2", "2.4.4-dev.3"
BASE_SHA = "6b3f38743af86f1b7add2b423241bd17159286395d143a7ce6be6d96c6d02099"
FRAGMENT = PREVIOUS["FRAGMENT"]
DIVIDER = PREVIOUS["DIVIDER"]
LAYER = "Le/e/a/AmbientLight$Layer;"
GLOW = "Le/e/a/AmbientLight$Glow;"
ADAPTER = "Le/e/a/r;"


def patch_fragment(raw):
    return replace(raw, f"    invoke-static {{v0}}, {DIVIDER}->install(Landroid/view/View;)V",
                   f"""    iget v1, p0, {FRAGMENT}->e0:I
    iget v2, p0, {FRAGMENT}->d0:I
    invoke-static {{v0, v1, v2}}, {DIVIDER}->install(Landroid/view/View;II)V""")


def patch_layer(raw):
    raw = replace(raw, f"    :goto_0\n    iget-object v1, v0, {LAYER}->root:Landroid/view/View;\n\n    .line 742",
                  f"""    :goto_0
    iget-object v1, v0, {LAYER}->root:Landroid/view/View;
    invoke-static {{v1, v15}}, {DIVIDER}->split(Landroid/view/View;Z)Z
    move-result v15

    .line 742""")
    return replace(raw, f"    .line 1147\n    invoke-virtual {{p0, v0}}, {LAYER}->install(Landroid/view/View;)V",
                   f"""    invoke-static {{v0, v1}}, {DIVIDER}->split(Landroid/view/View;Z)Z
    move-result v3
    iput-boolean v3, v2, {GLOW}->splitBackdrop:Z
    .line 1147
    invoke-virtual {{p0, v0}}, {LAYER}->install(Landroid/view/View;)V""")


def patch_glow(raw):
    raw = replace(raw, ".field softness:I", ".field softness:I\n\n.field splitBackdrop:Z")
    return replace(raw, "    .line 1265\n    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I",
                   f"""    iget-boolean v1, p0, {GLOW}->splitBackdrop:Z
    if-eqz v1, :default_background
    invoke-virtual {{p0}}, {GLOW}->getBounds()Landroid/graphics/Rect;
    move-result-object v1
    iget-object v2, p0, {GLOW}->colors:[I
    invoke-static {{p1, v1, v2, v0}}, {DIVIDER}->ambientBase(Landroid/graphics/Canvas;Landroid/graphics/Rect;[II)V

    :default_background
    .line 1265
    invoke-virtual {{p1}}, Landroid/graphics/Canvas;->save()I""")


def patch_adapter(raw):
    raw = replace(raw, "    iget-object v0, p0, Le/e/a/r;->b:Ljava/util/ArrayList;",
                  f"""    const/4 v4, 0x0
    invoke-static {{p3, v4}}, {DIVIDER}->split(Landroid/view/View;Z)Z
    move-result v4
    iget-object v0, p0, {ADAPTER}->b:Ljava/util/ArrayList;""")
    return replace(raw, "    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setSingleLine(Z)V",
                   f"    invoke-static {{v1, v4}}, {DIVIDER}->commentLine(Landroid/widget/TextView;Z)V")


def build(base, smali, divider_dex, output):
    api.require(api.sha(base.read_bytes()) == BASE_SHA, "Expected verified dev.2")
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
        versions = PREVIOUS["PREVIOUS"]["PREVIOUS"]["DEV1"]["base"]["base_tools"]["previous"].VERSIONS
        version_changes = {}
        for owner in versions:
            old_class = helper_classes[owner][1]
            api.require(OLD in old_class, "Missing original version")
            version_changes[owner] = old_class.replace(OLD, NEW)

        version_changes[LAYER] = patch_layer(helper_classes[LAYER][1])
        version_changes[GLOW] = patch_glow(helper_classes[GLOW][1])

        def install_divider(data):
            late = work / "sdk3"
            classes = api.disassemble(data, late, cp)
            added = api.disassemble(divider_dex.read_bytes(), work / "new-helpers", cp)
            api.require(set(added) == {DIVIDER} and DIVIDER in classes, "Unexpected divider class list")
            return assemble(classes, late, cp, {DIVIDER: added[DIVIDER][1]})

        updates = {
            helpers: assemble(helper_classes, h, cp, version_changes),
            delta: assemble(delta_classes, d, cp, {
                ADAPTER: patch_adapter(delta_classes[ADAPTER][1]),
                FRAGMENT: patch_fragment(delta_classes[FRAGMENT][1]),
            }),
            sdk: PREVIOUS["PREVIOUS"]["PREVIOUS"]["patch_zip"](original.read(sdk), "sdk-3.dex", install_divider),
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
