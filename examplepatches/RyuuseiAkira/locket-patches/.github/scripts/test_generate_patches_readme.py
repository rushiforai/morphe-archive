import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


SCRIPT_PATH = Path(__file__).resolve().parent / "generate_patches_readme.py"


class GeneratePatchesReadmeTest(unittest.TestCase):
    def test_generates_readme_index_and_patches_markdown(self):
        with tempfile.TemporaryDirectory() as tmpdir:
            tmp = Path(tmpdir)
            json_path = tmp / "patches-list.json"
            readme_path = tmp / "README.md"
            patches_path = tmp / "PATCHES.md"

            patches_payload = {
                "version": "v1.6.0",
                "patches": [
                    {
                        "name": "Bookmark moments",
                        "description": "Save moments with captions locally.",
                        "compatiblePackages": [
                            {
                                "packageName": "com.locket.Locket",
                                "name": "Locket",
                                "targets": [
                                    {"version": "1.247.3", "isExperimental": False},
                                    {"version": "1.247.2", "isExperimental": False},
                                ],
                            }
                        ],
                        "options": [
                            {"title": "Show pill", "key": "showPill"},
                            {"title": "Auto save", "key": "autoSave"},
                            {"title": "Max cache", "key": "maxCache"},
                            {"title": "Extra flag", "key": "extraFlag"},
                        ],
                    },
                    {
                        "name": "Universal Signature Fix",
                        "description": "Common signature helper.",
                        "compatiblePackages": [],
                        "options": [],
                    },
                ]
            }
            json_path.write_text(json.dumps(patches_payload), encoding="utf-8")
            readme_path.write_text(
                "# Repo\n\n<!-- PATCHES_START -->\nstale\n<!-- PATCHES_END -->\n\nFooter\n",
                encoding="utf-8",
            )

            proc = subprocess.run(
                [
                    sys.executable,
                    str(SCRIPT_PATH),
                    "ryuuseiakira/locket-patches",
                    "dev",
                    str(json_path),
                    str(readme_path),
                    str(patches_path),
                ],
                capture_output=True,
                text=True,
            )
            self.assertEqual(proc.returncode, 0, msg=proc.stdout + proc.stderr)

            readme_out = readme_path.read_text(encoding="utf-8")
            self.assertIn("<!-- PATCHES_START -->", readme_out)
            self.assertIn("<!-- PATCHES_END -->", readme_out)
            self.assertNotIn("\nstale\n", readme_out)
            self.assertIn("Locket", readme_out)
            self.assertIn("`com.locket.Locket`", readme_out)
            self.assertIn("`1.247.3`", readme_out)
            self.assertIn("Footer", readme_out)

            patches_out = patches_path.read_text(encoding="utf-8")
            self.assertIn("## Locket (com.locket.Locket)", patches_out)
            self.assertIn("Bookmark moments", patches_out)
            self.assertIn("+1 more", patches_out)
            self.assertIn("Universal Signature Fix", patches_out)


if __name__ == "__main__":
    unittest.main()
