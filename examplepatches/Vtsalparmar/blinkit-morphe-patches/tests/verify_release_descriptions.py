"""Freeze Alpha 37 behavior; allow only user-facing description edits."""
import json, subprocess, sys, zipfile
from pathlib import Path
approved = "b09593a5459ed544947ad533bc9e2e3cc1f89a88"
changes = {
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/BrandingPatches.kt": [
        [
            "Choose an official or custom launcher icon in Patches Settings. Original Blinkit icon by default.",
            "Choose a launcher icon in Patches Settings. Keeps the original icon by default."
        ],
        [
            "Adds missing monochrome icon layers for supported themed launchers.",
            "Adds support for themed launcher icons."
        ]
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/ComfortPatches.kt": [
        [
            "Reduces vibration from a targeted app feedback helper.",
            "Reduces vibrations from app feedback."
        ],
        [
            "Hides the app-rating prompt without affecting other alerts.",
            "Hides the app rating prompt."
        ]
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/DistrictShortcutPatch.kt": [
        [
            "Optionally hides the promotional shortcut (currently District) in the bottom navigation. Enable in Patches Settings and reopen Blinkit.",
            "Hides the District shortcut in the bottom navigation."
        ]
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/ExperiencePatches.kt": [
        [
            "Requests the highest supported refresh rate up to 120 Hz.",
            "Requests the highest supported refresh rate, up to 120 Hz."
        ],
        [
            "Adds Patches Settings with custom icons and refresh rate and haptic controls.",
            "Adds Patches Settings to your profile to manage supported features."
        ]
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/LiveCartValuePatch.kt": [
        [
            "Shows the product subtotal and soft flowing glow in the floating cart pill, including Order Again and Insights. Checkout charges are excluded.",
            "Shows the cart subtotal and an animated glow on the View cart button across the bottom tabs. Excludes checkout charges."
        ]
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/OptionalUpdatePatch.kt": [
        [
            "Hides optional update prompts. Mandatory updates are unaffected.",
            "Hides optional update reminders. Required updates are unaffected."
        ]
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/OrderHistoryPatch.kt": [
        [
            "Fixes the Order Again tab with native order history and a grocery search hint.",
            "Shows your grocery order history in the Order Again tab."
        ]
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/PrivacyPatches.kt": [
        [
            "Requests advertising identifier opt-out from AppsFlyer. Does not block all tracking.",
            "Requests advertising identifier opt-out from AppsFlyer."
        ],
        [
            "Filters five nonessential AppsFlyer analytics events.",
            "Reduces selected AppsFlyer analytics events."
        ]
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/SpendingDashboardPatch.kt": [
        [
            "Adds Insights and foreground automatic native history sync with encrypted local cache. Loaded order values are partial and refunds are not verified.",
            "Adds an Insights tab to view spending, order trends and shopping habits."
        ]
    ],
    "patches/src/main/kotlin/dev/vtsal/blinkit/patches/SystemAppearancePatch.kt": [
        [
            "Follows the system theme by default. Keeps manual light or dark choices.",
            "Follows your device theme by default and keeps your manual theme choice."
        ]
    ]
}
expected = {
    "Custom app icon": "Choose a launcher icon in Patches Settings. Keeps the original icon by default.",
    "Complete themed app icon support": "Adds support for themed launcher icons.",
    "Reduce app haptic feedback": "Reduces vibrations from app feedback.",
    "Hide app-rating dialog": "Hides the app rating prompt.",
    "Hide District shortcut": "Hides the District shortcut in the bottom navigation.",
    "Force highest refresh rate": "Requests the highest supported refresh rate, up to 120 Hz.",
    "In-app patch settings": "Adds Patches Settings to your profile to manage supported features.",
    "Show live cart value": "Shows the cart subtotal and an animated glow on the View cart button across the bottom tabs. Excludes checkout charges.",
    "Disable optional update reminders": "Hides optional update reminders. Required updates are unaffected.",
    "Fixed Order Again tab": "Shows your grocery order history in the Order Again tab.",
    "AppsFlyer advertising identifier opt-out": "Requests advertising identifier opt-out from AppsFlyer.",
    "Reduce nonessential analytics": "Reduces selected AppsFlyer analytics events.",
    "Show spending dashboard": "Adds an Insights tab to view spending, order trends and shopping habits.",
    "Default to system appearance": "Follows your device theme by default and keeps your manual theme choice."
}
scope = ["patches", "extensions", "gradle", "gradle.properties", "build.gradle.kts", "settings.gradle.kts", "gradlew", "gradlew.bat"]
changed = subprocess.check_output(["git", "diff", "--name-only", approved, "HEAD", "--", *scope], text=True).splitlines()
assert set(changed) == set(changes), changed
for path, pairs in changes.items():
    before = subprocess.check_output(["git", "show", f"{approved}:{path}"], text=True)
    for old, new in pairs:
        old_line = 'description = "' + old + '"'
        new_line = 'description = "' + new + '"'
        assert before.count(old_line) == 1, path
        before = before.replace(old_line, new_line, 1)
    assert Path(path).read_text() == before, path
if len(sys.argv) > 1:
    metadata = json.loads(Path("patches-list.json").read_text())
    actual = {patch["name"]: patch["description"] for patch in metadata["patches"]}
    assert metadata["version"] == "0.0.4" and len(metadata["patches"]) == 14
    assert actual == expected, actual
    with zipfile.ZipFile(sys.argv[1]) as bundle:
        dex = bundle.read("classes.dex")
        for name, description in expected.items():
            assert name.encode() in dex, name
            assert description.encode() in dex, description
        ext = bundle.read("extensions/extension.mpe")
        for marker in (b"Alpha 37", b"Ldev/vtsal/blinkit/extension/CartPillGlow;", b"Ldev/vtsal/blinkit/extension/LocalCartStrip;"):
            assert marker in ext, marker
    print("All 14 names and descriptions match MPP and metadata.")
print("Alpha 37 runtime source frozen; only patch description changes.")
