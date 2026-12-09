import json
import subprocess
import sys
import zipfile
from pathlib import Path

# Compare against the published 0.0.2 source. Only these exact text changes are allowed.
approved = "40ab176b6dddb09f46dc206b156c05286db56ef6"
changes = {
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/ExperiencePatches.kt": [
        "name = \"Prefer 120 Hz refresh rate\"",
        "name = \"Force highest refresh rate\""
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/OrderHistoryPatch.kt": [
        "name = \"Order history inside Order Again\"",
        "name = \"Fixed Order Again tab\""
    ],
    "extensions/extension/src/main/java/dev/vtsal/blinkit/extension/PatchSettingsActivity.java": [
        "morphe blinkit 0.0.2",
        "morphe blinkit 0.0.3"
    ],
    "gradle.properties": [
        "version = 0.0.2",
        "version = 0.0.3"
    ]
}
expected = {
    "AppsFlyer advertising identifier opt-out": "Requests advertising identifier opt-out from AppsFlyer. Does not block all tracking.",
    "Complete themed app icon support": "Adds missing monochrome icon layers for supported themed launchers.",
    "Custom app icon": "Choose a seasonal launcher icon or customize its colors.",
    "Default to system appearance": "Follows the system theme by default. Keeps manual light or dark choices.",
    "Disable optional update reminders": "Hides optional update prompts. Mandatory updates are unaffected.",
    "Hide app-rating dialog": "Hides the app-rating prompt without affecting other alerts.",
    "In-app patch settings": "Adds Patches Settings with custom icons and refresh rate and haptic controls.",
    "Fixed Order Again tab": "Fixes the Order Again tab with native order history and a grocery search hint.",
    "Force highest refresh rate": "Requests the highest supported refresh rate up to 120 Hz.",
    "Reduce app haptic feedback": "Reduces vibration from a targeted app feedback helper.",
    "Reduce nonessential analytics": "Filters five nonessential AppsFlyer analytics events."
}
changed = subprocess.check_output(["git", "diff", "--name-only", approved, "HEAD", "--", "patches", "extensions", "gradle", "gradle.properties", "build.gradle.kts", "settings.gradle.kts", "gradlew", "gradlew.bat"], text=True).splitlines()
assert set(changed) == set(changes), changed
for path, (old, new) in changes.items():
    before = subprocess.check_output(["git", "show", f"{approved}:{path}"], text=True)
    assert before.count(old) == 1, path
    assert Path(path).read_text() == before.replace(old, new, 1), path
if len(sys.argv) > 1:
    metadata = json.loads(Path("patches-list.json").read_text())
    actual = {patch["name"]: patch["description"] for patch in metadata["patches"]}
    assert actual == expected, actual
    with zipfile.ZipFile(sys.argv[1]) as bundle:
        dex = bundle.read("classes.dex")
        for name, description in expected.items():
            assert name.encode() in dex, name
            assert description.encode() in dex, description
        for old in ("Prefer 120 Hz refresh rate", "Order history inside Order Again"):
            assert old.encode() not in dex, old
    print("All eleven patch titles and descriptions match Android DEX and metadata.")
print("Only approved titles and version strings differ from 0.0.2.")
