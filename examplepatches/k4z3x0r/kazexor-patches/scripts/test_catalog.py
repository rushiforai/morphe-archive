"""Regression tests for the release catalog, issue forms and offline Markdown checks."""
import base64
import gzip
import re
import hashlib
import importlib.util
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
from xml.etree import ElementTree

from check_docs import problems

ROOT = Path(__file__).resolve().parents[1]
GENERATOR = ROOT / ".github/scripts/generate_patches_readme.py"
REPO = "k4z3x0r/kazexor-patches"


def load_zalo_preview_verifier():
    spec = importlib.util.spec_from_file_location(
        "zalo_preview_verifier", ROOT / "engineering/zalo-901-preview/verify.py")
    verifier = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(verifier)
    return verifier


class CatalogTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name).resolve()
        for name in ("README.md", "PATCHES.md", "patches-list.json", "patches-bundle.json"):
            shutil.copyfile(ROOT / name, self.root / name)
        for name in (".github/assets", ".github/ISSUE_TEMPLATE"):
            shutil.copytree(ROOT / name, self.root / name)
        self.readme = self.root / "README.md"
        self.catalog = self.root / "patches-list.json"
        self.form = self.root / ".github/ISSUE_TEMPLATE/bug_report.yml"

    def generate(self, *args, success=True):
        run = subprocess.run(
            [sys.executable, "-X", "utf8", str(GENERATOR), *args], cwd=self.root,
            capture_output=True, encoding="utf-8", timeout=30,
        )
        self.assertEqual(run.returncode == 0, success, run.stderr or run.stdout)
        return run.stderr

    def test_candidate_catalog_and_baseline(self):
        data = json.loads(self.catalog.read_text(encoding="utf-8"))
        self.assert_candidate_catalog_and_baseline(data)

    def assert_candidate_catalog_and_baseline(self, data):
        expected = {'com.locket.Locket': 150, 'com.google.android.apps.photos': 36,
                    'com.netflix.mediaclient': 50, 'com.zing.zalo': 89,
                    'com.facebook.orca': 203, 'com.booking': 9, 'com.instagram.android': 116,
                    'com.facebook.lite': 50, 'com.google.android.apps.maps': 50,
                    'com.spotify.music': 49, 'com.soundcloud.android': 11,
                    'com.google.android.gm': 20}
        names = set()
        counts = {}
        preview_contract = load_zalo_preview_verifier()
        preview_contract.verify_catalog(data, require_preview=True)
        preview_zalo = set()
        for patch in data["patches"]:
            self.assertTrue(patch["description"].strip())
            name = patch["name"].strip().casefold()
            self.assertTrue(name and not name.startswith("x0r"))
            package, = patch["compatiblePackages"]
            key = package["packageName"]
            self.assertNotIn((key, name), names)
            names.add((key, name))
            if key == "com.booking":
                target, = package["targets"]
                self.assertEqual((target["version"], target["versionCodes"], target["minSdk"], target["isExperimental"]),
                                 ("71.8.1", {"ARM64_V8A": 32257}, 32, False))
                self.assertEqual(package["apkFileType"], "APKS")
                self.assertEqual(patch["default"], patch["name"] != "Booking Isolated Travel Profile")
                inventory = json.loads((ROOT / "research/apps/booking/versions/71.8.1/inventory.json").read_bytes())
                self.assertEqual(package["signatures"], [inventory["signerSha256"]])
            if key == "com.zing.zalo":
                old, *extra = package["targets"]
                self.assertEqual((old["version"], old["minSdk"], old["isExperimental"]),
                                 ("26.12.01", 32, False))
                if extra:
                    self.assertIn(patch["name"], preview_contract.PREVIEW_SELECTIONS)
                    self.assertEqual(patch["default"], patch["name"] in preview_contract.DEFAULT_PREVIEW_SELECTIONS)
                    preview = extra[0]
                    self.assertEqual((preview["version"], preview["minSdk"], preview["isExperimental"]),
                                     ("26.12.02", 29, True))
                    self.assertEqual(preview["versionCodes"], {"ARM64_V8A": 261202903})
                    if len(extra) > 1:
                        self.assertEqual(len(extra), 2)
                        r1 = extra[1]
                        self.assertEqual((r1["version"], r1["minSdk"], r1["isExperimental"]),
                                         ("26.12.02.r1", 24, True))
                        self.assertEqual(r1["versionCodes"], {"ARM64_V8A": 261202911})
                    preview_zalo.add(patch["name"])
            if patch["name"] in {"Locket Widget Image Styling", "Locket Camera Zoom Stops", "Locket Profile Contact Mask",
                                 "Locket Camera JPEG Size Limit", "Locket Pocket Shutter Protection", "Locket Video Upload Size", "Locket Photo Upload Size",
                                 "Locket Hardware Button Zoom",
                                 "Locket Camera Torch Hold",
                                 "Locket Viewfinder Tools",
                                 "Locket Square Video Import",
                                 "Locket Motion Photo Still",
                                 "Locket Double Tap Like",
                                 "Locket History Search and Bookmarks",
                                 "Locket Widget Double Tap Like",
                                 "Locket Widget Friend Filter"}:
                target, = package["targets"]
                self.assertEqual(target["version"], "2.6.2")
                self.assertEqual(target["versionCodes"], {"ARM64_V8A": 688})
                self.assertEqual(target["minSdk"], 32)
            counts[key] = counts.get(key, 0) + 1
        self.assertEqual(counts, expected)
        guard = (ROOT / "patches/src/test/kotlin/app/zaxor/patches/PatchNameOriginalityTest.kt").read_text(encoding="utf8")
        self.assertIn(f'"booking" to {counts["com.booking"]}', guard)
        self.assertEqual(preview_zalo, preview_contract.PREVIEW_SELECTIONS)
        baseline = json.loads((ROOT / "docs/compatibility/app-baseline.json").read_bytes())
        self.assertEqual({a["packageName"]: a["patchRegistry"]["patchCount"]
                          for a in baseline["apps"] if "patchRegistry" in a}, expected)
        zalo = next(a for a in baseline["apps"] if a["slug"] == "zalo")
        self.assertEqual(zalo["patchRegistry"]["declaredExperimentalVersions"],
                         [preview_contract.PREVIEW_TARGET[0], preview_contract.R1_PREVIEW_TARGET[0]])
        registry = json.loads((ROOT / "docs/provenance-registry.json").read_bytes())
        self.assertEqual({a["packageName"]: a["patchCount"] for a in registry["applications"]}, expected)

    def test_booking_offline_pack_and_evidence(self):
        from build_all_apps_l10n import CORE_CODES, extract_app_strings
        ext = ROOT / "extensions/booking"
        keys = extract_app_strings(ext)
        self.assertEqual(len(keys), 18)
        generated = (ext / "src/main/java/app/zaxor/aurora/AuroraAppL10nGenerated.java").read_text(encoding="utf8")
        key_block, packed = generated.split("PACKED_CHUNKS = new String[] {", 1)
        self.assertEqual(re.findall(r'"([^"\n]+)"', key_block.split("KEYS = new String[] {")[1]), keys)
        raw = gzip.decompress(base64.b64decode("".join(re.findall(r'"([A-Za-z0-9+/=]+)"', packed)))).decode()
        rows = [line.split("\t") for line in raw.splitlines()]
        self.assertEqual(len(rows), len({row[0] for row in rows}))
        labels = json.loads((ROOT / "research/apps/booking/versions/71.8.1/labels.json").read_bytes())
        self.assertTrue(CORE_CODES <= labels.keys())
        table = {row[0]: row[1:] for row in rows}
        for code, values in labels.items():
            self.assertEqual(set(values), set(keys))
            self.assertEqual(table[code], [values[key] for key in keys])
            self.assertTrue(all(value.strip() for value in table[code]))
        baseline = json.loads((ROOT / "docs/compatibility/app-baseline.json").read_bytes())
        app, = (a for a in baseline["apps"] if a["slug"] == "booking")
        stock = app["activeBaseline"]
        inventory = json.loads((ROOT / "research/apps/booking/versions/71.8.1/inventory.json").read_bytes())
        self.assertEqual({f["file"]: f["sha256"] for f in inventory["files"]},
                         {"base.apk": stock["baseApkSha256"], **stock["splitSha256"]})
        for path in (ROOT / "engineering/provenance-decisions").glob("booking-*.json"):
            decision = json.loads(path.read_bytes())
            self.assertEqual(decision["target"], {k: stock[k] for k in ("versionName", "versionCode", "baseApkSha256")})
            self.assertTrue(all((ROOT / file).is_file() for file in decision["evidence"]))

    def test_zalo_bundle_preview_verifier(self):
        verifier = load_zalo_preview_verifier()
        catalog = json.loads(self.catalog.read_bytes())
        candidates = []
        for patch in catalog["patches"]:
            for package in patch["compatiblePackages"]:
                if package["packageName"] != "com.zing.zalo":
                    continue
                del package["targets"][1:]
                if patch["name"] in verifier.PREVIEW_SELECTIONS:
                    candidates.append(package)
        verifier.verify_catalog(catalog)
        with self.assertRaisesRegex(ValueError, "Missing preview targets"):
            verifier.verify_catalog(catalog, require_preview=True)
        for package in candidates:
            package["targets"].append({"version": "26.12.02", "minSdk": 29, "isExperimental": True,
                                       "versionCodes": {"ARM64_V8A": 261202903}})
        verifier.verify_catalog(catalog, require_preview=True)
        self.assert_candidate_catalog_and_baseline(catalog)
        quiet_reaction, = (p["compatiblePackages"][0] for p in catalog["patches"]
                           if p["name"] == "Quiet Reaction Picker")
        preview = quiet_reaction["targets"].pop()
        with self.assertRaisesRegex(ValueError, "Missing preview targets.*Quiet Reaction Picker"):
            self.assert_candidate_catalog_and_baseline(catalog)
        quiet_reaction["targets"].append(preview)
        candidates[0]["targets"][1]["versionCodes"]["ARM64_V8A"] += 1
        with self.assertRaisesRegex(ValueError, "Invalid preview target"):
            verifier.verify_catalog(catalog, require_preview=True)

        nodes = {str(i): (name, [], [], "fixture.kt")
                 for i, name in enumerate(sorted(verifier.PREVIEW_SELECTIONS))}
        targets = {symbol: ["ZALO_AUDITED_RESOURCE_COMPATIBILITY"] for symbol in nodes}
        self.assertEqual(verifier.verify_preview_source(nodes, targets), verifier.PREVIEW_SELECTIONS)
        targets["0"] = ["ZALO_LEGACY_COMPATIBILITY"]
        with self.assertRaisesRegex(ValueError, "Preview source mismatch"):
            verifier.verify_preview_source(nodes, targets)
        targets["0"] = ["ZALO_AUDITED_RESOURCE_COMPATIBILITY"]
        nodes["unexpected"] = ("Unreviewed selection", [], [], "fixture.kt")
        targets["unexpected"] = ["ZALO_AUDITED_RESOURCE_COMPATIBILITY"]
        with self.assertRaisesRegex(ValueError, "unexpected=.*Unreviewed selection"):
            verifier.verify_preview_source(nodes, targets)
        del nodes["unexpected"]
        nodes["0"][1].append("shared")
        with self.assertRaisesRegex(ValueError, "Unresolved preview dependency"):
            verifier.verify_preview_dependencies(nodes, targets)
        nodes["shared"] = (None, [], [], "fixture.kt")
        targets["shared"] = ["ZALO_LEGACY_COMPATIBILITY"]
        with self.assertRaisesRegex(ValueError, "Non-preview dependency.*0 -> shared"):
            verifier.verify_preview_dependencies(nodes, targets)
        targets["shared"] = ["ZALO_AUDITED_RESOURCE_COMPATIBILITY"]
        nodes["shared"][1].clear()
        verifier.verify_preview_dependencies(nodes, targets)

    def test_review_decisions_match_generated_catalog(self):
        review = json.loads((ROOT / "engineering/catalog-review.json").read_bytes())
        restored_now = set()
        for row in review["entries"]:
            if row["decision"] == "RESTORED":
                self.assertEqual(row.pop("restorationCommit"), "23c3a2822ba87dd1a6c69d8ac3a863d1efc0475c")
                self.assertEqual(row["reviewDecision"], "QUARANTINED")
                restored_now.add((row["packageName"], row["name"]))
                row["decision"] = row.pop("reviewDecision")
        # Reconstruct the complete original ledger including every historical hold and rationale.
        historic = (json.dumps(review, indent=2, ensure_ascii=False) + "\n").encode()
        self.assertEqual(hashlib.sha256(historic).hexdigest(), "3931183b7ac4fc5e9c12872c4da092ffa014d13434bf140c01711d507cddeba9")
        entries = review["entries"]
        self.assertEqual(len(entries), 200)
        self.assertEqual(len({(e["packageName"], e["name"]) for e in entries}), 200)
        self.assertEqual(sum(e["baselineClass"] == "UPSTREAM_PERMITTED" for e in entries), 62)
        for index in (104, 198):
            held = entries[index]
            self.assertEqual(held["baselineClass"], "ORIGINAL")
            self.assertEqual(held["decision"], "QUARANTINED")
            self.assertIn("Nezumi-2711/morphe-patches/blob/", held["upstream"][0])
            self.assertNotIn("compiledDependencyClosure", held)
        allowed = set()
        for entry in entries:
            self.assertIn(entry["decision"], {"CANDIDATE", "QUARANTINED", "REMOVED"})
            if entry["decision"] == "CANDIDATE":
                self.assertNotEqual(entry["baselineClass"], "UPSTREAM_PERMITTED")
                self.assertNotEqual(entry["packageName"], "com.netflix.mediaclient")
                allowed.add((entry["packageName"], entry.get("candidateName", entry["name"])))
            else:
                self.assertTrue(entry["rationale"].strip())
        catalog = json.loads(self.catalog.read_bytes())["patches"]
        self.assertEqual(len(allowed), 85)  # Historical candidate, before restoration.
        restored = {(e["packageName"], e["name"]) for e in entries
                    if e["decision"] == "QUARANTINED" and e["name"] != "Locket TLS Pinning & Integrity Guard"}
        self.assertEqual(restored_now, restored)
        additions = json.loads((ROOT / "engineering/zalo-901-preview/selections.json").read_bytes())
        research = {("com.zing.zalo", name) for name in additions}
        self.assertEqual(len(research), 14)
        self.assertFalse(research & (allowed | restored))
        locket_additions = set()
        for slug in ("locket-widget-image-styling", "locket-camera-zoom-stops",
                     "locket-film-strip-poster", "locket-studio-share-sheet",
                     "locket-monthly-media-zip", "locket-profile-contact-mask",
                     "locket-camera-jpeg-size-limit", "locket-offline-caption-phrases", "locket-pocket-shutter-protection", "locket-camera-model-for-jpeg-copies", "locket-video-upload-size", "locket-photo-upload-size", "locket-hardware-button-zoom", "locket-full-photo-fit", "locket-extended-captions", "locket-auto-save-moments", "locket-chat-peek", "locket-friend-nicknames", "locket-history-video-sound", "locket-gallery-video-upload", "locket-private-upload", "locket-custom-accent-colour", "locket-local-streak-number", "locket-upload-failure-notice", "locket-default-back-camera", "locket-battery-time-caption", "locket-time-caption-offset", "locket-weather-location-override",
                     "locket-camera-torch-hold",
                     "locket-viewfinder-tools",
                     "locket-square-video-import",
                     "locket-motion-photo-still",
                     "locket-double-tap-like",
                     "locket-history-search-and-bookmarks",
                     "locket-widget-double-tap-like",
                     "locket-widget-friend-filter",
                     "locket-fix-history-reactions",
                     "locket-fix-history-swipe-stall",
                     "locket-streak-silencer",
                     "locket-camera-quality-setting",
                     "locket-selfie-camera-setting",
                     "locket-haptic-feedback-flag",
                     "locket-history-friend-cards",
                     "locket-qr-discovery-tooltips",
                     "locket-seasonal-widget-frame",
                     "locket-year-of-the-horse-icon",
                     "locket-privacy-choices-setting",
                     "locket-username-suggestions",
                     "locket-username-tip-banner",
                     "locket-history-ads-blocker",
                     "locket-gold-subscribe-button-hider",
                     "locket-promotional-popups-blocker",
                     "locket-store-review-prompts-blocker",
                     "locket-fresher-friend-cache",
                     "locket-larger-history-pages",
                     "locket-high-quality-jpeg-thumbnails",
                     "locket-groups-heartbeat-data-saver",
                     "locket-qr-code-scanner",
                     "locket-all-history-share-destinations",
                     "locket-full-screen-brightness",
                     "locket-auto-save-sent-photos",
                     "locket-birthday-prompt-hider",
                     "locket-caption-tips-hider",
                     "locket-gold-badge-display",
                     "locket-gold-entitlements-unlock",
                     "locket-upsell-features-blocker",
                     "locket-paywall-v2-blocker",
                     "locket-caption-overlays-unlock",
                     "locket-rollcall-groups-unlock",
                     "locket-longer-video-recording",
                     "locket-raise-friend-limit",
                     "locket-daily-reminders-blocker",
                     "locket-early-history-ads-blocker",
                     "locket-ad-reporting-blocker",
                     "locket-referral-popups-blocker",
                     "locket-high-refresh-rate-120hz",
                     "locket-keep-screen-awake",
                     "locket-mute-touch-haptics",
                     "locket-screenshot-privacy",
                     "locket-notification-privacy-shield",
                     "locket-ghost-mode-moment-views",
                     "locket-ghost-mode-chat-receipts",
                     "locket-camera-grid-overlay",
                     "locket-camera-level-line",
                     "locket-appsflyer-analytics-blocker",
                     "locket-sentry-crash-telemetry-blocker",
                     "locket-ssl-pinning-bypass",
                     "locket-recaptcha-gates-bypass",
                     "locket-status-bar-pure-black",
                     "locket-navigation-bar-pure-black",
                     "locket-volume-up-self-timer",
                     "locket-volume-down-self-timer",
                     "locket-pocket-touch-lock",
                     "locket-landscape-orientation-lock",
                     "locket-widget-refresh-guard",
                     "locket-widget-battery-guard",
                     "locket-widget-rounded-corners",
                     "locket-widget-night-dimmer",
                     "locket-quick-settings-tile",
                     "locket-launcher-settings-shortcut",
                     "locket-profile-discovery-popups-blocker",
                     "locket-history-cache-window",
                     "locket-profile-cache-stale-limit"):
            addition = json.loads((ROOT / f"engineering/provenance-decisions/{slug}.json").read_bytes())
            self.assertEqual(addition["classification"], "ORIGINAL")
            locket_additions.add((addition["package"], addition["patch"]))
        zalo_ui = set()
        for slug in ("accessible-share-actions", "compact-close-friend-birthday-cards",
                     "quiet-reaction-picker", "readable-chat-resume-button",
                     "readable-mention-jump-buttons", "readable-photo-selection-count"):
            addition = json.loads((ROOT / f"engineering/provenance-decisions/{slug}.json").read_bytes())
            self.assertEqual((addition["package"], addition["classification"]), ("com.zing.zalo", "ORIGINAL"))
            zalo_ui.add((addition["package"], addition["patch"]))
        self.assertEqual(len(zalo_ui), 6)
        for patch in catalog:
            if (patch["compatiblePackages"][0]["packageName"], patch["name"]) in zalo_ui:
                self.assertFalse(patch["default"])
        registry = json.loads((ROOT / "docs/provenance-registry.json").read_bytes())
        # These apps record origin per registry row rather than one decision file per patch.
        recorded = {(p["packageName"], p["name"]) for p in registry["patches"] if p["packageName"] in {
            "com.facebook.orca", "com.instagram.android", "com.facebook.lite",
            "com.google.android.apps.maps", "com.spotify.music", "com.soundcloud.android",
            "com.google.android.gm"}}
        self.assertEqual(len(recorded), 499)
        zalo_registered = {(p["packageName"], p["name"]) for p in registry["patches"] if p["name"] in {
            "Custom Location Picker (Map, Search & Coordinates)", "Custom System Message Pill",
            "Per-Conversation Notifications & Inbox Typing",
            "Smartwatch Call Notice & Bluetooth Audio Guard"} and p["classification"] == "ORIGINAL"}
        self.assertEqual(len(zalo_registered), 4)
        photos = json.loads((ROOT / "engineering/provenance-decisions/photos-stability-fixes.json").read_bytes())
        self.assertEqual((photos["package"], photos["classification"]), ("com.google.android.apps.photos", "ORIGINAL"))
        photos_registered = {(photos["package"], photos["patch"])}
        decisions = [json.loads(p.read_bytes()) for p in (ROOT / "engineering/provenance-decisions").glob("booking-*.json")]
        booking = {(d["package"], d["patch"]) for d in decisions if d["classification"] == "ORIGINAL"}
        self.assertEqual(len(booking), 9)
        self.assertEqual(booking | allowed | restored | research | locket_additions | zalo_ui | zalo_registered | recorded | photos_registered,
                         {(p["compatiblePackages"][0]["packageName"], p["name"]) for p in catalog})
        for patch in catalog:
            package, = patch["compatiblePackages"]
            if package["packageName"] == "com.google.android.apps.photos":
                stable = [t for t in package["targets"] if not t["isExperimental"]]
                self.assertEqual([(t["version"], t["minSdk"]) for t in stable], [("8.4.0.1038368332", 32)])

    def test_historical_offline_validation_matches_reviewed_candidate(self):
        evidence = json.loads((ROOT / "engineering/physical-review.json").read_bytes())["offlineCandidate"]
        entries = json.loads((ROOT / "engineering/catalog-review.json").read_bytes())["entries"]
        public = {}
        for entry in entries:
            if entry["decision"] == "CANDIDATE":
                public.setdefault(entry["packageName"], set()).add(entry.get("candidateName", entry["name"]))
        self.assertEqual(set(evidence["apps"]), set(public))
        for package, names in public.items():
            app = evidence["apps"][package]
            self.assertTrue(app["passed"])
            self.assertFalse(app["failed"])
            self.assertEqual(len(names), app["expected"])
            self.assertCountEqual(names, app["applied"])
            self.assertEqual({step["step"] for step in app["steps"] if step["success"]},
                             {"PATCHING", "REBUILDING"})
        self.assertEqual(len(evidence["defaultAndAll"]), 2 * len(public))
        for result in evidence["defaultAndAll"].values():
            self.assertGreater(result["directCallSites"], 0)
            self.assertEqual(result["unresolved"], 0)

    def test_source_review_coverage(self):
        ledger = json.loads((ROOT / "engineering/catalog-review.json").read_bytes())
        reviewed = [e for e in ledger["entries"] if e["baselineClass"] != "UPSTREAM_PERMITTED"]
        self.assertEqual(len(reviewed), 138)
        self.assertEqual(sum(e["baselineClass"] == "ORIGINAL" for e in reviewed), 127)
        self.assertEqual(sum(len(e["implementation"]) for e in reviewed), 204)
        pins = {f"https://github.com/{repo}/blob/{sha}/" for repo, sha in ledger["pins"].items()}
        for entry in reviewed:
            self.assertTrue(entry["sourceFinding"].strip())
            self.assertTrue(entry["implementation"])
            for site in entry["implementation"]:
                region = site["methodComparison"]
                self.assertLessEqual(region["start"], site["line"])
                self.assertLessEqual(site["line"], region["end"])
                self.assertRegex(region["sha256"], r"^[0-9a-f]{64}$")
                for match in region["matches"]:
                    self.assertTrue(match["source"].startswith(tuple(pins)))
                    self.assertLessEqual(match["windows"], region["windows"])

    def test_update_all_outputs(self):
        data = json.loads(self.catalog.read_text(encoding="utf-8"))
        patch = next(p for p in data["patches"] if len(p.get("compatiblePackages") or []) == 1)
        package = patch["compatiblePackages"][0]["packageName"]
        # Use existing icons only. One patch shared across two apps must count once.
        other = next(p["compatiblePackages"][0] for p in data["patches"]
                     if p.get("compatiblePackages") and p["compatiblePackages"][0]["packageName"] != package)
        patch["compatiblePackages"].append(other)
        data["patches"] = [patch]
        self.catalog.write_text(json.dumps(data), encoding="utf-8")
        self.generate(REPO, "dev" if "-dev." in data["version"] else "main")
        self.generate("--check")
        self.assertIn("1 patch · 2 apps", self.readme.read_text(encoding="utf-8"))
        self.assertIn("**1 patch** across **2 apps**", (self.root / "PATCHES.md").read_text(encoding="utf-8"))
        for svg in (self.root / ".github/assets").glob("kazexor-banner-*.svg"):
            text = ElementTree.parse(svg).find(".//*[@data-catalog='total']")
            self.assertEqual(text.text, "2 Apps · 1 Patch")
        for name in ("bug_report.yml", "feature_request.yml", "apk_update.yml"):
            form = self.form.parent / name
            options = form.read_text(encoding="utf-8").split("# catalog:start")[1].split("# catalog:end")[0]
            self.assertEqual(options.count("        - "), 2)
        self.assertIn("Khác / Other", self.form.read_text(encoding="utf-8"))

    def test_drift_is_reported_without_rewriting(self):
        modified = self.form.read_text(encoding="utf-8").replace("# catalog:start", '# catalog:start\n        - "Old"')
        self.form.write_text(modified, encoding="utf-8")
        self.assertIn("bug_report.yml", self.generate("--check", success=False))
        self.assertEqual(self.form.read_text(encoding="utf-8"), modified)

    def test_missing_marker_and_manifest_mismatch(self):
        self.readme.write_text("<!-- PATCHES_START -->", encoding="utf-8")
        self.assertIn("marker pair", self.generate("--check", success=False))
        bundle = self.root / "patches-bundle.json"
        bundle.write_text('{"version":"wrong"}', encoding="utf-8")
        self.assertIn("versions differ", self.generate("--check", success=False))

    def test_relative_links_and_anchors(self):
        self.readme.write_text(
            '# Example heading\n<a id="custom"></a>\n[ok](#custom) [ok](#example-heading)\n'
            '[missing](gone.md) [bad](#unknown)\n~~~\n[example](missing.md)\n~~~\n',
            encoding="utf-8",
        )
        errors = list(problems(self.readme, self.root))
        self.assertEqual(len(errors), 2)
        self.assertIn("gone.md", errors[0])
        self.assertIn("#unknown", errors[1])


if __name__ == "__main__":
    unittest.main()
