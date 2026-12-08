import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import generate_patches_readme as gen


class GeneratePatchesReadmeTests(unittest.TestCase):
    def test_splits_maintained_as_is_and_universal_and_generates_patches_md(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            patches_json = root / "patches-list.json"
            readme = root / "README.md"
            patches_md = root / "PATCHES.md"
            metadata = root / "apps-metadata.json"

            patches_json.write_text(
                json.dumps(
                    {
                        "version": "1.12.0",
                        "patches": [
                            {
                                "name": "Unlock Pro features",
                                "description": "Unlocks Pro license.",
                                "compatiblePackages": [
                                    {
                                        "name": "New Star Soccer",
                                        "packageName": "com.newstargames.newstarsoccer",
                                        "targets": [{"version": "4.35", "isExperimental": False}],
                                    }
                                ],
                            },
                            {
                                "name": "Unlock premium",
                                "description": "Unlocks Daylio premium.",
                                "compatiblePackages": [
                                    {
                                        "name": "Daylio",
                                        "packageName": "net.daylio",
                                        "targets": [{"version": "1.72.0", "isExperimental": False}],
                                    }
                                ],
                            },
                            {
                                "name": "Spoof install source",
                                "description": "Spoofs installer as Google Play.",
                                "compatiblePackages": None,
                            },
                        ],
                    }
                ),
                encoding="utf-8",
            )
            metadata.write_text(
                json.dumps(
                    {
                        "maintained": ["com.newstargames.newstarsoccer"],
                        "iconOverrides": {},
                    }
                ),
                encoding="utf-8",
            )
            readme.write_text("# Test\n<!-- PATCHES_START -->\nold\n<!-- PATCHES_END -->\n", encoding="utf-8")

            gen.generate(
                "rimixyz/morphe-patches",
                "main",
                patches_json,
                readme,
                patches_md,
                metadata_path=metadata,
                repo_root=gen.REPO_ROOT,
            )

            readme_out = readme.read_text(encoding="utf-8")
            self.assertIn("### ⭐ Actively Maintained", readme_out)
            self.assertIn("### 📦 One-off / As-is", readme_out)
            self.assertIn("### 🌐 Universal", readme_out)
            self.assertIn("https://publicmetadata.co.uk/com.newstargames.newstarsoccer", readme_out)
            self.assertIn("PATCHES.md#new-star-soccer-comnewstargamesnewstarsoccer", readme_out)
            self.assertIn("PATCHES.md#daylio-netdaylio", readme_out)
            self.assertIn("Open an issue", readme_out)
            # Ensure New Star Soccer is before One-off heading and Daylio is after it
            self.assertLess(
                readme_out.index("New Star Soccer"),
                readme_out.index("### 📦 One-off / As-is"),
            )
            self.assertGreater(
                readme_out.index("Daylio"),
                readme_out.index("### 📦 One-off / As-is"),
            )

            patches_out = patches_md.read_text(encoding="utf-8")
            self.assertIn("## New Star Soccer (com.newstargames.newstarsoccer)", patches_out)
            self.assertIn("⭐ Actively Maintained", patches_out)
            self.assertIn("📦 One-off / As-is", patches_out)
            self.assertIn("patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/UnlockProPatch.kt", patches_out)
            self.assertIn("## Universal", patches_out)


if __name__ == "__main__":
    unittest.main()
