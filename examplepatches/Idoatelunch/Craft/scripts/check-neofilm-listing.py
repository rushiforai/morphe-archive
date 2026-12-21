"""Report a Play listing change without editing compatibility metadata."""
import os
import re
from pathlib import Path

from google_play_scraper import app

source = Path("patches/src/main/kotlin/dev/filmcraft/patches/shared/Constants.kt")
supported = re.search(r'const val NEOFILM_VERSION = "([^"]+)"', source.read_text())[1]
version = app("com.zerodev.neofilm", lang="en", country="us").get("version")
if not version or not re.fullmatch(r"[0-9]+(?:\.[0-9]+)+", version):
    raise SystemExit("Play did not report a specific version. Inspect the official listing manually.")
status = "matches reviewed target" if version == supported else "requires original APK review"
message = f"US Google Play lists NeoFilm {version} ({status}). Reviewed target: {supported}."
print(message)
if summary := os.getenv("GITHUB_STEP_SUMMARY"):
    with open(summary, "a") as report:
        print(message, file=report)
if version != supported:
    raise SystemExit("New listing detected. See docs/COMPATIBILITY.md.")
