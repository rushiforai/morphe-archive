"""Every app target records the version code of the APK that was tested.

A target may leave it out only with a "// No version code: <reason>" comment
directly above it.
"""

import re
import unittest
from pathlib import Path

import auto_bump
import issue_triage

ROOT = Path(__file__).resolve().parents[2]
PATCHES = ROOT / "patches/src/main/kotlin/semicoloncolonel/mobilestream/patches"


def targets_without_code():
    """{(app folder, version)} of the targets with no code and no comment."""
    missing = set()
    for path in PATCHES.rglob("*.kt"):
        if path.name == "DevTarget.kt":
            continue
        text = path.read_text()
        consts = dict(re.findall(r'\bva[lr]\s+(\w+)\s*(?::\s*\w+)?\s*=\s*"?([^"\n]*)', text))
        for call in re.finditer(r"\b(?:AppTarget|devTarget)\(", text):
            line = text[text.rfind("\n", 0, call.start()) + 1:call.start()]
            if line.lstrip().startswith(("//", "*")):
                continue
            target = issue_triage.parse_target(issue_triage.call_text(text, call.end() - 1), consts)
            # A null version means any version, which cannot name a code.
            if target["version"] in (None, "null") or target["codes"]:
                continue
            if not auto_bump.no_code_comment(text, call.start()):
                missing.add((path.relative_to(PATCHES).parts[0], target["version"]))
    return missing


class VersionCodeTest(unittest.TestCase):
    def test_targets_record_a_version_code_or_say_why_not(self):
        self.assertEqual(sorted(targets_without_code()), [],
                         'Add versionCode, or a "// No version code: <reason>" comment above the target.')


if __name__ == "__main__":
    unittest.main()
