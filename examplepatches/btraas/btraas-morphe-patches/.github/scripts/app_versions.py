"""
Release dates of the supported app versions and of the latest release on Google Play,
and how the README shows them. Used by generate_patches_readme.py and check_play_dates.py.
"""

import datetime
import json
from pathlib import Path

GITHUB_DIR = Path(__file__).resolve().parent.parent
RELEASE_DATES_PATH = GITHUB_DIR / "readme/release-dates.json"
PLAY_DATES_PATH = GITHUB_DIR / "readme/play-dates.json"


def _load(path):
    """A dates file without its NOTE."""
    data = json.loads(path.read_text(encoding="utf-8"))
    data.pop("NOTE", None)
    return data


def release_dates():
    """Release date of each supported version: {package: {version: date}}."""
    return _load(RELEASE_DATES_PATH)


def play_dates():
    """Date of each app's latest release on Google Play: {package: date}."""
    return _load(PLAY_DATES_PATH)


def date_label(iso_date):
    """A date such as "Nov 7, 2026"."""
    date = datetime.date.fromisoformat(iso_date)
    return f"{date.strftime('%b')} {date.day}, {date.year}"


def latest_label(package_name, versions):
    """If the supported versions include the latest release on Google Play, for the README.

    APKMirror posts a release a few days after Google Play does, so the latest release is
    supported if it is not newer than the newest supported version.
    """
    play_date = play_dates().get(package_name)
    supported = [release_dates().get(package_name, {}).get(version) for version in versions]
    supported = [date for date in supported if date]
    if not play_date or not supported:
        return "—"
    if play_date <= max(supported):
        return "✅ Yes"
    return f"⚠️ Newer release on {date_label(play_date)}"
