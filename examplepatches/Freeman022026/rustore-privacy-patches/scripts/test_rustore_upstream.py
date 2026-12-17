"""Run with python3 scripts/test_rustore_upstream.py; no APK or Android SDK needed."""

import argparse
import copy
import importlib.util
import json
import tempfile
from pathlib import Path

from rustore_upstream import APPLICATION_SUPER_ON_CREATE, AUTO_UPDATE_CONTROLLER_DESCRIPTOR, EMPTY_MAP_STUB, FALSE_STUB, TRUE_STUB, inventory_diff, promote, readable_packages, startup_cancellation_blocks, verify_after_super_on_create, verify_auto_update_guard, verify_device_identifier_stub, verify_google_ad_id_stub, verify_instruction_prefix, push_service_cleanup_prefix


def test_release_notes() -> None:
    script = Path(__file__).resolve().parents[1] / ".github" / "scripts" / "generate_release_notes.py"
    spec = importlib.util.spec_from_file_location("generate_release_notes", script)
    assert spec and spec.loader
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)

    commits = [
        ("feat(RuStore): support RuStore 1.117.0.3", "- Support RuStore 1.117.0.3\n- Disable power metrics flag"),
        ("docs: shorten notes", "- Should be ignored"),
        ("build: refresh lockfile", "- Also ignored"),
        ("fix(RuStore): fix Morphe 2.9.0 native extract", "- Support RuStore 1.117.0.3\n- Fix native extract"),
        ("bump(RuStore): support RuStore 1.117.0.4", ""),
        ("build(Needs bump): refresh patcher", ""),
    ]
    assert mod.extract_bullets(commits, "1.6.0") == "\n".join([
        "- Support RuStore 1.117.0.3",
        "- Disable power metrics flag",
        "- Fix native extract",
        "- Support RuStore 1.117.0.4",
        "- Refresh patcher",
    ])
    assert mod.extract_bullets([("chore: noop", "")], "1.6.0") == "- Maintenance release v1.6.0"

    with tempfile.TemporaryDirectory() as directory:
        changelog = Path(directory) / "CHANGELOG.md"
        changelog.write_text("- Bullet one\n\n## [1.5.0] (2026-12-04)\n\n- Old\n", encoding="utf-8")
        mod.prepend_changelog_heading(changelog, "owner/repo", "v1.5.0", "1.6.0", "2026-12-13")
        expected = (
            "## [1.6.0](https://github.com/owner/repo/compare/v1.5.0...v1.6.0) (2026-12-13)\n\n"
            "- Bullet one\n\n## [1.5.0] (2026-12-04)\n\n- Old\n"
        )
        assert changelog.read_text(encoding="utf-8") == expected
        mod.prepend_changelog_heading(changelog, "owner/repo", "v1.5.0", "1.6.0", "2026-12-13")
        assert changelog.read_text(encoding="utf-8") == expected


def main() -> None:
    unit_stub = ["sget-object v0, Lkp0/e0;->a:Lkp0/e0;", "return-object v0"]
    for expected in (unit_stub, EMPTY_MAP_STUB, FALSE_STUB, TRUE_STUB, ["return-void"], push_service_cleanup_prefix()):
        code = (".method public test\n.registers 4\n"
                ".annotation system Ldalvik/annotation/Signature;\n"
                'value = { "Ljava/util/List;" }\n.end annotation\n' + "\n".join(expected))
        verify_instruction_prefix(code, expected, "telemetry")
        for broken in ("invoke-static {}, Lsdk;->send()V\n" + code, "return-object v1",
                       code.replace(expected[0], "return-void", 1) if len(expected) > 1 else "nop"):
            try:
                verify_instruction_prefix(broken, expected, "telemetry")
            except RuntimeError:
                pass
            else:
                raise AssertionError("Active or invalid telemetry stub passed")
    info = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient$Info;"
    stub = f'''\n.method public static getAdvertisingIdInfo
    .registers 17
    new-instance v0, {info}
    const-string v1, "00000000-0000-0000-0000-000000000000"
    const/4 v2, 0x1
    invoke-direct {{v0, v1, v2}}, {info}-><init>(Ljava/lang/String;Z)V
    return-object v0
    '''
    verify_google_ad_id_stub(stub)
    for broken in (stub.replace("0x1", "0x0"), "invoke-static {}, Lsdk;->init()V\n" + stub):
        try:
            verify_google_ad_id_stub(broken)
        except RuntimeError:
            pass
        else:
            raise AssertionError("Invalid or late advertising-ID stub passed")
    device_stub = ('\n.method public static a\n    .registers 3\n'
                   '    const-string v0, "00000000-0000-0000-0000-000000000000"\n'
                   '    return-object v0\n')
    verify_device_identifier_stub(device_stub, "device identifier")
    for broken in ("invoke-static {}, Lsdk;->read()Ljava/lang/String;\n" + device_stub,
                   device_stub.replace("00000000-0000-0000", "11111111-1111-1111")):
        try:
            verify_device_identifier_stub(broken, "device identifier")
        except RuntimeError:
            pass
        else:
            raise AssertionError("Invalid device-identifier stub passed")
    policy_stub = ["const/4 v0, 0x0", "return-object v0"]
    # The official loader already contains a null return on its failure path.
    original_loader = ('invoke-static {}, Lhttp;->fetch()V\n'
                       'const/4 v0, 0x0\nreturn-object v0')
    try:
        verify_instruction_prefix(original_loader, policy_stub, "network policy")
    except RuntimeError:
        pass
    else:
        raise AssertionError("Active network policy loader passed")
    controller = AUTO_UPDATE_CONTROLLER_DESCRIPTOR
    guard = f'''invoke-static {{p1}}, {controller}->a(Lnh1/c;)Z
move-result v0
if-eqz v0, :blocked
iget-boolean v0, p1, Lnh1/c;->f:Z
if-eqz v0, :blocked
iget-boolean p1, p1, Lnh1/c;->g:Z
if-eqz p1, :blocked
iget-object p1, p0, {controller}->v:Ldu2/c;
const/4 p1, 0x0
if-nez p1, :blocked
const/4 p1, 0x1
return p1
:blocked
const/4 p1, 0x0
return p1'''
    verify_auto_update_guard(guard)
    for broken in ("const/4 v0, 0x0\nreturn v0\n" + guard,
                   guard.replace("const/4 p1, 0x0", "iget-boolean p1, p1, Ldu2/c;->c:Z", 1),
                   guard.replace("iget-boolean p1, p1, Lnh1/c;->g:Z", "const/4 p1, 0x1")):
        try:
            verify_auto_update_guard(broken)
        except RuntimeError:
            pass
        else:
            raise AssertionError("Broken auto-update gate passed")
    work, job = startup_cancellation_blocks()
    head = "move-object/from16 v6, p0\n" + APPLICATION_SUPER_ON_CREATE + "\n"
    tail = "\nsget v0, Landroid/os/Build$VERSION;->SDK_INT:I"
    joined = "\n".join
    for first, second in ((work, job), (job, work)):
        verify_after_super_on_create(head + joined(first + second) + tail, [work, job])
    for broken in (head + joined(work) + tail,
                   head + "nop\n" + joined(work + job) + tail,
                   head + joined(work[:-1] + job) + tail,
                   joined(work + job) + "\n" + APPLICATION_SUPER_ON_CREATE):
        try:
            verify_after_super_on_create(broken, [work, job])
        except RuntimeError:
            pass
        else:
            raise AssertionError("Incomplete startup cancellation passed")
    baseline = {
        "apk_sha256": "audited-apk",
        "native_libraries": {
            "lib/arm64-v8a/libbridge_helper.so": "reviewed-code",
            "lib/arm64-v8a/libplain.so": "other-library",
        },
        "manifest_components": ["service:com.vk.push.ExistingService"],
        "readable_packages": ["com.vk.push"],
    }
    assert not inventory_diff(baseline, copy.deepcopy(baseline))["review_required"]
    for field, addition in (
        ("manifest_components", "service:com.vk.push.VkpnsWorkerService"),
        ("readable_packages", "com.newvendor.tracker"),
    ):
        changed = copy.deepcopy(baseline)
        changed[field].append(addition)
        assert inventory_diff(baseline, changed)["review_required"], field
    for name in baseline["native_libraries"]:
        changed = copy.deepcopy(baseline)
        del changed["native_libraries"][name]
        assert inventory_diff(baseline, changed)["review_required"], name
    changed = copy.deepcopy(baseline)
    changed["native_libraries"]["lib/x86_64/libbridge_helper.so"] = "new-abi"
    assert inventory_diff(baseline, changed)["review_required"]
    changed = copy.deepcopy(baseline)
    changed["native_libraries"]["lib/arm64-v8a/libbridge_helper.so"] = "changed-outside-patch"
    assert inventory_diff(baseline, changed)["review_required"]
    changed = copy.deepcopy(baseline)
    changed["native_libraries"]["lib/arm64-v8a/libplain.so"] = "ordinary-rebuild"
    diff = inventory_diff(baseline, changed)
    assert not diff["review_required"]
    assert diff["native_libraries"]["changed"] == ["lib/arm64-v8a/libplain.so"]
    assert readable_packages(
        "P d 1\t2\t3\tcom.vk\nP d 1 2 3 a42\nC d 1 2 3 com.vk.Class\n"
        "P d 4 5 6 com.vk\nP d 1 2 3 io.newvendor\n"
    ) == ["com.vk", "io.newvendor"]
    try:
        readable_packages("changed tool output")
    except RuntimeError:
        pass
    else:
        raise AssertionError("Unparseable package output must fail closed")

    # A valid inventory from another APK must not authorize promotion.
    with tempfile.TemporaryDirectory() as directory:
        root = Path(directory)
        data = {
            "metadata": {}, "inspection": {"sha256": "different-apk"},
            "state": {}, "baseline": baseline, "inventory": baseline,
        }
        for name, value in data.items():
            (root / name).write_text(json.dumps(value), encoding="utf-8")
        constants = root / "constants"
        constants.write_text('const val AUDITED_VERSION = "old"', encoding="utf-8")
        args = argparse.Namespace(
            **{name: root / name for name in data}, constants=constants, github_output=None,
        )
        try:
            promote(args)
        except RuntimeError as error:
            assert "different APKs" in str(error)
        else:
            raise AssertionError("Mismatched inventory authorized promotion")
        assert constants.read_text() == 'const val AUDITED_VERSION = "old"'
        assert (root / "state").read_text() == "{}"
        (root / "inspection").write_text(json.dumps({
            "sha256": "audited-apk", "version_name": "new",
        }))
        unreviewed = copy.deepcopy(baseline)
        unreviewed["manifest_components"].append("service:com.vk.push.NewService")
        (root / "inventory").write_text(json.dumps(unreviewed))
        try:
            promote(args)
        except RuntimeError as error:
            assert "unreviewed inventory" in str(error)
        else:
            raise AssertionError("Unreviewed component authorized promotion")
        assert constants.read_text() == 'const val AUDITED_VERSION = "old"'
        assert (root / "state").read_text() == "{}"
        (root / "inventory").write_text(json.dumps(baseline))
        (root / "metadata").write_text(json.dumps({
            "url": "https://example.invalid/app.apk", "content_length": 1,
            "etag": "reviewed", "last_modified": "reviewed",
        }))
        promote(args)
        assert constants.read_text() == 'const val AUDITED_VERSION = "new"'
        assert json.loads((root / "state").read_text())["apk"]["sha256"] == "audited-apk"
        assert json.loads((root / "baseline").read_text()) == baseline
    test_release_notes()
    print("Inventory review gates passed")


if __name__ == "__main__":
    main()
