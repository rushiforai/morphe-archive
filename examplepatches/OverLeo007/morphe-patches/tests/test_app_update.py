import json
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / ".github/scripts"))
import app_update as update

OZON = update.load_app("ozon")


class UpdateTests(unittest.TestCase):
    def test_only_upgrades(self):
        old = ("19.48.1", 2738)
        self.assertFalse(update.newer(old, old))
        self.assertTrue(update.newer(old, ("19.48.1", 2739)))
        self.assertTrue(update.newer(old, ("19.49.0", 2740)))
        self.assertTrue(update.newer(("19.9.9", 10), ("19.10.0", 11)))
        for candidate in [("19.48.0", 2740), ("19.49.0", 2738), ("19.48.1", 2737)]:
            with self.assertRaises(ValueError):
                update.newer(old, candidate)

    def test_invalid_inputs(self):
        for version, code in [("1.2.3\nx=y", "123"), ("1.2.3", "0"), ("1.2.3", "2147483648"),
                              ("1.2.beta", "123"), ("1.2.3", "-1"), ("1.2.3", "2\nx=y")]:
            with self.assertRaises(ValueError):
                update.details(OZON, version, code)

    def test_target_round_trip(self):
        with tempfile.TemporaryDirectory() as work, patch.dict(OZON, target=Path(work) / "Target.kt"):
            OZON["target"].write_text(update.render(OZON, "19.48.2", 2739))
            self.assertEqual(update.current(OZON), ("19.48.2", 2739))
            OZON["target"].write_text("custom target\n")
            with self.assertRaises(ValueError):
                update.current(OZON)

    def test_identity(self):
        signer = f"Signer #1 certificate SHA-256 digest: {OZON['signerSha256']}\n"
        info = "package: name='ru.ozon.app.android' versionCode='2738' versionName='19.48.1'\nminSdkVersion:'26'\n"
        def inspect(cert, manifest):
            with patch.object(update, "tool_output", side_effect=[cert, manifest]):
                return update.inspect_apk(OZON, Path("test.apk"), Path("tools"), True)
        self.assertEqual(inspect(signer, info), ("19.48.1", 2738))
        for cert, manifest in [(signer.replace(OZON["signerSha256"], "0"*64), info), (signer * 2, info),
                               (signer, info.replace("ozon", "other")), (signer, info.replace("26", "28")),
                               (signer, info.replace("'\nmin", "' split='config.en'\nmin"))]:
            with self.assertRaises(ValueError):
                inspect(cert, manifest)

    def test_one_installable_bundle(self):
        with tempfile.TemporaryDirectory() as work:
            folder = Path(work)
            for suffix in ("-javadoc", "-sources"):
                (folder / f"patches-1.0.0{suffix}.mpp").touch()
            with self.assertRaises(ValueError):
                update.android_bundle(folder)
            expected = folder / "patches-1.0.0.mpp"
            expected.touch()
            self.assertEqual(update.android_bundle(folder), expected)
            (folder / "patches-2.0.0.mpp").touch()
            with self.assertRaises(ValueError):
                update.android_bundle(folder)

    def test_manager_catalog(self):
        def entry(name):
            target = dict(version="19.48.2", minSdk=26, isExperimental=False,
                          versionCodes=dict(ARM64_V8A=2739, X86=2739))
            app = dict(packageName=OZON["package"], apkFileType="APK", targets=[target])
            return dict(name=name, compatiblePackages=[app])

        patches = [entry(name) for name in sorted(OZON["patches"])]
        candidate = ("19.48.2", 2739)
        update.check_catalog(OZON, {"patches": patches}, candidate)
        with self.assertRaises(ValueError):
            update.check_catalog(OZON, {"patches": patches[:-1]}, candidate)
        unrelated = dict(name="Other", compatiblePackages=[dict(packageName="example.other")])
        universal = dict(name="Universal", compatiblePackages=None)
        mixed = patches + [unrelated, universal]
        patches[0]["compatiblePackages"].insert(0, dict(packageName="example.other"))
        update.check_catalog(OZON, {"patches": mixed}, candidate)
        with self.assertRaises(ValueError):
            update.check_catalog(OZON, {"patches": mixed + [patches[1]]}, candidate)
        stale = patches[-1]["compatiblePackages"][0]["targets"][0]
        stale["versionCodes"]["X86"] = 2738
        with self.assertRaises(ValueError):
            update.check_catalog(OZON, {"patches": patches}, candidate)

    def test_incomplete_or_wrong_report(self):
        report = dict(success=True, packageName=OZON["package"], packageVersion="19.48.1",
                      appliedPatches=sorted(OZON["patches"]), failedPatches=[],
                      stepResults=[dict(step=s, success=True) for s in ["PATCHING", "REBUILDING"]])
        update.check_report(OZON, report, "19.48.1")
        for change in [dict(success=False), dict(packageName="other"), dict(packageVersion="19.47.0"),
                       dict(failedPatches=["x"]), dict(appliedPatches=sorted(OZON["patches"])[:-1]),
                       dict(appliedPatches=sorted(OZON["patches"]) + ["extra"]),
                       dict(stepResults=report["stepResults"][:1]),
                       dict(stepResults=report["stepResults"] + [dict(step="OTHER", success=False)])]:
            with self.assertRaises(ValueError):
                update.check_report(OZON, {**report, **change}, "19.48.1")


class MultiAppTests(unittest.TestCase):
    def setUp(self):
        work = tempfile.TemporaryDirectory()
        self.addCleanup(work.cleanup)
        base = Path(work.name)
        cfg = base / "apps"
        cfg.mkdir()
        roots = patch.multiple(update, APPS=cfg, SOURCES=base / "src")
        roots.start()
        self.addCleanup(roots.stop)
        self.records = []
        for slug, version in (("alpha", "1.2.3"), ("beta", "9.2")):
            config = dict(name=slug.title(), package="example." + slug,
                          apkUrl=f"https://example.org/{slug}.apk", signerSha256="a"*64,
                          minSdk=26, versionParts=len(version.split(".")), patches=[slug])
            (cfg / f"{slug}.json").write_text(json.dumps(config))
            app = update.load_app(slug)
            app["target"].parent.mkdir(parents=True)
            app["target"].write_text(update.render(app, version, 1))
            self.records.append(dict(app=slug, commit="commit", sha256="d"*64, version=version, code=2))

    def test_select_one_or_all(self):
        self.assertEqual(update.discover(), ["alpha", "beta"])
        self.assertEqual(update.discover("beta"), ["beta"])
        for slug in ["../alpha", "alpha/../beta", "a\nb", "unknown"]:
            with self.assertRaises(ValueError):
                update.discover(slug)
        with self.assertRaises(ValueError):
            update.load_app("../alpha")

    def test_only_successful_app_changes(self):
        with patch.object(update.subprocess, "run") as git:
            update.stage(update.checked_updates(self.records[:1], "commit"))
        git.assert_called_once()
        self.assertEqual(update.current(update.load_app("alpha")), ("1.2.3", 2))
        self.assertEqual(update.current(update.load_app("beta")), ("9.2", 1))
        self.assertEqual(git.call_args.args[0][-1], str(update.load_app("alpha")["target"]))

    def test_one_commit_for_two_validated_updates(self):
        with patch.object(update.subprocess, "run") as git:
            update.stage(update.checked_updates(self.records, "commit"))
        git.assert_called_once()
        self.assertEqual(update.current(update.load_app("alpha")), ("1.2.3", 2))
        self.assertEqual(update.current(update.load_app("beta")), ("9.2", 2))
        with self.assertRaises(ValueError):
            update.checked_updates(self.records, "commit")

    def test_reject_stale_duplicate_or_malformed_results(self):
        self.assertEqual(update.checked_updates([], "commit"), [])
        for change in [dict(commit="old"), dict(sha256="bad"), dict(app="../alpha"),
                       dict(version="2.1.0"), dict(code=1), dict(code="2\\nfoo")]:
            with self.assertRaises(ValueError):
                update.checked_updates([self.records[0], {**self.records[1], **change}], "commit")
        with self.assertRaises(ValueError):
            update.checked_updates(self.records * 2, "commit")
        self.assertEqual(update.current(update.load_app("alpha")), ("1.2.3", 1))


if __name__ == "__main__":
    unittest.main()
