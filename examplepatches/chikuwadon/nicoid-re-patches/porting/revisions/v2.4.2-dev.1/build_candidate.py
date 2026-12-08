#!/usr/bin/env python3
"""Apply the Cast and account settings changes to the pinned v2.4.1 release."""
import copy
import io
import runpy
import sys
import tempfile
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
base_tools = runpy.run_path(str(ROOT / "v2.4.1-dev.1/build_candidate.py"))
api = base_tools["m"]
assemble = base_tools["assemble"]
replace = base_tools["replace"]
BASE_VERSION = "2.4.2-dev.1"
BASE_SHA256 = "28f7fdf06165b6e06393bf74be2dc12a5063379fabd7c5063062ed5f0ea2ca4f"
ACTIONS = "Le/e/a/SettingsCastActions;"


def edit(classes, owner, before, after):
    return {owner: replace(classes[owner][1], before, after)}


def folded_actions(helpers):
    adapter = "Le/e/a/SettingsFold119;"
    raw = helpers[adapter][1]
    bind = "    const p3, 0x1020016"
    raw = replace(raw, bind,
        f"    invoke-static {{p2, p1}}, {ACTIONS}->bindRow(Landroid/view/View;Ljava/lang/Object;)V\n\n" + bind)
    before = """    if-nez v0, :cond_0

    iget-object v0, p0, Le/e/a/SettingsFold119;->original:Landroid/widget/ListAdapter;"""
    enabled_start = raw.index(".method public isEnabled(I)Z")
    enabled_end = raw.index(".end method", enabled_start)
    is_enabled = raw[enabled_start:enabled_end]
    raw = replace(raw, is_enabled, replace(is_enabled, before,
        f"""    if-nez v0, :cond_0

    invoke-virtual {{p0, p1}}, Le/e/a/SettingsFold119;->getItem(I)Ljava/lang/Object;
    move-result-object v0
    invoke-static {{v0}}, {ACTIONS}->isActionUnavailable(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :check_original
    const/4 v0, 0x0
    return v0

    :check_original
    iget-object v0, p0, Le/e/a/SettingsFold119;->original:Landroid/widget/ListAdapter;"""))
    click = """    :cond_1
    iget-object v0, p0, Le/e/a/SettingsFold119;->root:Landroid/preference/PreferenceScreen;"""
    raw = replace(raw, click, f"""    :cond_1
    invoke-static {{v0}}, {ACTIONS}->isActionUnavailable(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :cond_2

    iget-object v0, p0, Le/e/a/SettingsFold119;->root:Landroid/preference/PreferenceScreen;""")
    return {adapter: raw}


def build(base, tools, compiled, output, version):
    api.require(version in {BASE_VERSION, "2.4.2-dev.2", "2.4.2-dev.3"}, "Unexpected candidate version")
    api.require(api.sha(base.read_bytes()) == BASE_SHA256, "Unexpected v2.4.1 MPP")
    cp = ":".join(str(jar.resolve()) for jar in sorted(tools.rglob("*.jar")))
    with tempfile.TemporaryDirectory() as tmp, ZipFile(base) as original:
        work = Path(tmp)
        helper_file = "nicoid/helpers.mpe"
        delta_file = "nicoid/method-delta.dex"
        sdk_file = "nicoid/cast-sdk.zip"
        manifest_file = "META-INF/MANIFEST.MF"
        helpers = api.disassemble(original.read(helper_file), work / "helpers", cp)
        delta = api.disassemble(original.read(delta_file), work / "delta", cp)
        settings = "Lcom/sauzask/nicoid/NicoidSetting;"
        changes = edit(delta, settings,
            "    invoke-static/range {p0 .. p0}, Le/e/a/TemporaryCache221;->refreshLabels(Landroid/preference/PreferenceActivity;)V",
            "    invoke-static/range {p0 .. p0}, Le/e/a/TemporaryCache221;->refreshLabels(Landroid/preference/PreferenceActivity;)V\n"
            f"    invoke-static {{p0}}, {ACTIONS}->resume(Landroid/preference/PreferenceActivity;)V")
        integrity = "Le/e/a/SettingsIntegrity;"
        current = helpers[integrity][1]
        start = current.index("    new-instance p1, Landroid/content/Intent;")
        end = current.index("    .line 24", start)
        helper_changes = edit(helpers, integrity, current[start:end],
            f"    invoke-static {{p0, v0}}, {ACTIONS}->bindConnect(Landroid/preference/PreferenceActivity;Landroid/preference/Preference;)V\n\n")
        logout = "    invoke-static {p0}, Le/e/a/LoginSupport;->logout(Landroid/app/Activity;)V"
        helper_changes.update(edit(helpers, "Le/e/a/LoginSupport;", logout, logout +
            f"\n    invoke-static {{p0}}, {ACTIONS}->refreshLogout(Landroid/preference/PreferenceActivity;)V"))
        if version != BASE_VERSION:
            helper_changes.update(folded_actions(helpers))
        for owner in base_tools["previous"].VERSIONS:
            raw = helpers[owner][1]
            api.require("2.4.1" in raw, "Missing runtime version")
            helper_changes[owner] = raw.replace("2.4.1", version)
        added = api.disassemble(compiled.read_bytes(), work / "new-helpers", cp)
        api.require(set(added) == {ACTIONS, "Le/e/a/SettingsCastActions$1;"}, "Unexpected compiled classes")
        sdk_buffer = io.BytesIO()
        with ZipFile(io.BytesIO(original.read(sdk_file))) as sdk, ZipFile(sdk_buffer, "w") as rebuilt:
            for info in sdk.infolist():
                data = sdk.read(info)
                if info.filename == "sdk-3.dex":
                    path = work / "sdk3"
                    classes = api.disassemble(data, path, cp)
                    route = "Lapp/nicoid/castmigration/NicoidCastRoutes;"
                    route_needle = "    const/4 v3, 0x4\n\n    invoke-virtual {v0, v1, v2, v3}, "
                    active = edit(classes, route, route_needle, route_needle.replace("0x4", "0x5"))
                    picker = "Le/e/a/PlayerActions281$OpenPicker;"
                    raw = classes[picker][1]
                    start = raw.index("    const-wide/16 v1, 0xc80")
                    end = raw.index("    :try_end_0", start)
                    raw = replace(raw, raw[start:end], f"    invoke-static {{p0}}, {ACTIONS}->postSearchTimeout(Ljava/lang/Runnable;)V\n")
                    raw = replace(raw,
                        "    invoke-virtual {p1, p0}, Landroid/widget/ProgressBar;->removeCallbacks(Ljava/lang/Runnable;)Z",
                        f"    invoke-static {{p0}}, {ACTIONS}->cancelSearchTimeout(Ljava/lang/Runnable;)V")
                    if version == "2.4.2-dev.3":
                        raw = replace(raw, "    const/16 v4, 0x34", "    const/16 v4, 0x38")
                        row = "Le/e/a/PlayerActions281$DeviceRows;"
                        row_code = classes[row][1]
                        # A single-line TextView resets line-based height constraints.
                        row_code = replace(row_code, "    const/16 v0, 0x34", "    const/16 v0, 0x38")
                        row_code = replace(row_code, "->setMinHeight(I)V", "->setMinimumHeight(I)V")
                        row_code = replace(row_code, "    const/4 v0, 0x4", "    const/16 v0, 0xc")
                        active[row] = row_code
                    active[picker] = raw
                    data = assemble(classes, path, cp, active, added)
                rebuilt.writestr(copy.copy(info), data, compresslevel=9)
        updates = {
            helper_file: assemble(helpers, work / "helpers", cp, helper_changes),
            delta_file: assemble(delta, work / "delta", cp, changes),
            sdk_file: sdk_buffer.getvalue(),
            manifest_file: replace(original.read(manifest_file), b"Version: 2.4.1\r\n",
                                   f"Version: {version}\r\n".encode()),
        }
        with ZipFile(output, "x") as bundle:
            for info in original.infolist():
                bundle.writestr(copy.copy(info), updates.get(info.filename, original.read(info)), compresslevel=9)
    print(f"{version} {api.sha(output.read_bytes())}")


if __name__ == "__main__":
    build(*map(Path, sys.argv[1:5]), sys.argv[5] if len(sys.argv) > 5 else BASE_VERSION)
