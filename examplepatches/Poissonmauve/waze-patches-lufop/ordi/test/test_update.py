import json, os, pathlib, sys, tempfile, time, unittest, zipfile
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).parent.parent))
import update

SOURCE = "https://github.com/poissonmauve/waze-patches-lufop"


class Words(unittest.TestCase):
    def test_phones(self):
        self.assertEqual(update.phones("List of devices attached\nA1\tdevice\nB2\toffline\n\n"), ["A1"])
        for listing in ("List of devices attached\n\n", "List\nA1\tunauthorized\n"):
            with self.assertRaises(update.Stop):
                update.phones(listing)

    def test_installed(self):
        packages = "package:com.google.android.apps.maps\npackage:org.ungoogled.android.apps.maps\npackage:com.waze\n"
        self.assertEqual([update.installed(packages, a[3]) for a in update.APPS], ["com.waze", "org.ungoogled.android.apps.maps"])
        self.assertIsNone(update.installed("package:com.google.android.apps.maps\n", update.APPS[1][3]))

    def test_original(self):
        with tempfile.TemporaryDirectory() as d:
            d = pathlib.Path(d)
            for n in ("com.waze_5.30.0.0-1030761_1arch_apkmirror.com.apkm", "com.waze_5.30.0.01-1.apkm", "com.waze_5.30.0.0-x.zip"):
                (d / n).touch()
            self.assertEqual(update.original("com.waze", ["5.31.0.0", "5.30.0.0"], d).name[:20], "com.waze_5.30.0.0-10")
            self.assertIsNone(update.original("com.waze", ["5.3"], d))

    def test_selection(self):
        one = lambda source, app, *names: {"bundleSource": source, "selections": {app: list(names)}, "options": {app: {names[0]: {"k": "v"}}}}
        maps = "https://raw.githubusercontent.com/poissonmauve/waze-patches-lufop/main/maps/patches-bundle.json"
        export = {"bundles": [one("https://github.com/forsigh/waze-patches", "com.waze", "No"), one(SOURCE, "com.waze", "A", "B"), one(maps, "m", "C")]}
        for given in (export, {"version": 1, "settings": {}, "selections": export}):
            self.assertEqual(update.selection(given, "patches-bundle.json", "com.waze"), (["A", "B"], {"A": {"k": "v"}}))
            self.assertEqual(update.selection(given, "maps/patches-bundle.json", "m")[0], ["C"])
        self.assertIsNone(update.selection(export, "maps/patches-bundle.json", "com.waze"))
        self.assertEqual(update.patch_flags(["A", "B"], {"A": {"k": "v"}}), ["--exclusive", "-e", "A", "-Ok=v", "-e", "B"])

    def test_lufop_zip(self):
        with tempfile.TemporaryDirectory() as d:
            d = pathlib.Path(d)
            for age, (name, inside) in enumerate((("a.zip", "FRFixeFR50.asc"), ("old.zip", "FRFixeFR50.asc"), ("b.zip", "photo.jpg"))):
                with zipfile.ZipFile(d / name, "w") as z:
                    z.writestr(zipfile.ZipInfo(inside, (2026, 12 - age, 1, 0, 0, 0)), "x")
                os.utime(d / name, (1000 + age, 1000 + age))
            (d / "c.zip").write_text("not a zip")
            file, made = update.lufop_zip(d)  # the newest data, not the newest download
            self.assertEqual((file.name, made[:3]), ("a.zip", (2026, 12, 1)))
            self.assertEqual(update.lufop_zip(d / "nowhere"), (None, None))


class WholeRun(unittest.TestCase):
    """A pretend phone, a pretend Morphe: what is asked of them, and what the person reads."""

    def go(self, install="Success", state=None, original=True, key=True, lufop_read=True, lufop=None):
        with tempfile.TemporaryDirectory() as d:
            d = pathlib.Path(d)
            down, here = d / "Downloads", d / "Patchs"
            down.mkdir(), here.mkdir()
            if original:
                (down / "com.waze_5.30.0.0-1_apkmirror.com.apkm").touch()
            if key:
                (down / "Morphe.p12").write_text("k")
            (here / "selection.json").write_text(json.dumps({"bundles": [{"bundleSource": SOURCE, "selections": {"com.waze": ["A"]}}]}))
            if state:
                (here / "state.json").write_text(json.dumps({"S": state}))
            with zipfile.ZipFile(down / "lufop.zip", "w") as z:
                z.writestr(zipfile.ZipInfo("FRFixeFR50.asc", lufop or time.localtime()[:6]), "2,48")
            asked = []

            def run(*args, timeout=0):
                args = [str(a) for a in args]
                asked.append(" ".join(args))
                line = asked[-1]
                if line.endswith("devices"): return 0, "List\nS\tdevice\n"
                if "pm list packages" in line: return 0, "package:com.waze\n"
                if "list-versions" in line: return 0, "INFO: Package name: com.waze\nMost common compatible versions:\n\t5.30.0.0 (24 patches)\n"
                if args[1] == "patch": pathlib.Path(args[args.index("-o") + 1]).touch()
                if "install" in args: return (0 if install == "Success" else 1), install
                if "/files" in line and " ls " in line: return 0, "" if lufop_read else "lufop.zip"
                return 0, ""

            pointer = json.dumps({"version": "1.0.80", "download_url": update.RELEASES + "v1.0.80/w.mpp"}).encode()
            with mock.patch.multiple(update, run=run, fetch=lambda url: pointer, HERE=here, DOWNLOADS=down, find=lambda n, *p: n), \
                    mock.patch("update.shutil.which", return_value="x"), mock.patch("update.time.sleep"), mock.patch("builtins.print"):
                said = update.main()
            saved = json.loads((here / "state.json").read_text())["S"] if (here / "state.json").exists() else {}
            return said, asked, saved, [f.name for f in down.iterdir()], [f.name for f in here.iterdir()]

    def test_all_well(self):
        said, asked, saved, down, here = self.go()
        self.assertEqual(said, ["Waze : mis à jour en 1.0.80", "Lufop dans Waze : zones à jour"])
        self.assertEqual(saved["com.waze"], "1.0.80")
        self.assertTrue(any("patch -p" in a and "--exclusive -e A" in a and "--keystore-password Morphe -o" in a and "Morphe.p12" in a for a in asked))
        self.assertFalse(any("uninstall" in a for a in asked))
        self.assertNotIn("Morphe.p12", down)
        self.assertEqual(sorted(here), ["Morphe.p12", "journal.txt", "selection.json", "state.json"])
        mark = saved["lufop com.waze"]
        said, asked, *_ = self.go(state={"com.waze": "1.0.80", "lufop com.waze": mark})
        self.assertEqual(said, ["Waze : déjà à jour (1.0.80)"])
        self.assertFalse(any("push" in a or "force-stop" in a for a in asked))

    def test_refused(self):
        said, _, saved, *_ = self.go(install="Failure [INSTALL_FAILED_UPDATE_INCOMPATIBLE: signatures do not match]")
        self.assertIn("clé de signature", said[0])
        self.assertNotIn("com.waze", saved)
        self.assertIn("Protection avancée", self.go(install="Failure [INSTALL_FAILED_USER_RESTRICTED]")[0][0])

    def test_missing(self):
        said, asked, *_ = self.go(original=False)
        self.assertIn("fichier d'origine 5.30.0.0", said[0])
        self.assertTrue(any("apkmirror" in a for a in asked))
        self.assertIn("Clé de signature", self.go(key=False)[0][0])

    def test_lufop_old(self):
        said, asked, *_ = self.go(lufop=(2026, 1, 2, 0, 0, 0))
        self.assertIn("datent du 02/01/2026", said[-1])
        self.assertIn("open " + update.LUFOP_PAGE, asked)

    def test_lufop_not_read(self):
        said, asked, saved, *_ = self.go(lufop_read=False)
        self.assertIn("pas importé", said[1])
        self.assertTrue(any("rm -f" in a for a in asked))
        self.assertNotIn("lufop com.waze", saved)


if __name__ == "__main__":
    unittest.main()
