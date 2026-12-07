#!/usr/bin/env python3
"""
Gets the date of each app's latest release on Google Play, saves it to
readme/play-dates.json, and updates the Latest column of the README's "All apps" table.

Google Play does not show the version of most apps, only the date of the latest release,
so the latest release is supported if it is not newer than the newest supported version
(see app_versions.latest_label).

python3 check_play_dates.py [README.md]

Exits with an error if the date of an app could not be read. The other apps are still updated.
"""

import datetime
import json
import re
import sys
import time
import urllib.request
from pathlib import Path

from app_versions import PLAY_DATES_PATH, latest_label, play_dates, release_dates

readme_path = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("README.md")

PLAY_URL = "https://play.google.com/store/apps/details?id={}&hl=en&gl=US"

# The latest release date in the page data, as the text Google Play shows and a Unix time:
# [["Nov 24, 2026",[1795567735,438000000]]]
UPDATED_PATTERN = re.compile(r'\[\["([A-Z][a-z]{2} \d{1,2}, \d{4})",\[\d{9,11},\d+\]\]\]')


def fetch_play_date(package_name):
    """Date of the app's latest release on Google Play, as YYYY-MM-DD."""
    request = urllib.request.Request(
        PLAY_URL.format(package_name),
        headers={"User-Agent": "Mozilla/5.0", "Accept-Language": "en-US"},
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        page = response.read().decode("utf-8")
    found = set(UPDATED_PATTERN.findall(page))
    if len(found) != 1:
        raise ValueError(f"expected one release date, found {len(found)}")
    return datetime.datetime.strptime(found.pop(), "%b %d, %Y").date().isoformat()


def split_row(line):
    """Cells of a markdown table row. A | escaped as \\| stays in its cell."""
    return [cell.strip() for cell in re.split(r"(?<!\\)\|", line.strip())[1:-1]]


def update_readme():
    """Rewrites the Latest cell of each row of the "All apps" table."""
    lines = readme_path.read_text(encoding="utf-8").split("\n")
    header = next((i for i, line in enumerate(lines) if line.startswith("| # | App |")), None)
    if header is None:
        print(f'No "All apps" table in {readme_path}')
        return
    columns = split_row(lines[header])
    latest_column = columns.index("Latest")
    version_column = columns.index("Version")

    for i in range(header + 2, len(lines)):
        if not lines[i].startswith("|"):
            break
        cells = split_row(lines[i])
        package = re.search(r"play\.google\.com/store/apps/details\?id=([\w.]+)", cells[-1])
        if not package:
            continue
        versions = re.findall(r"`([^`]+)`", cells[version_column])
        cells[latest_column] = latest_label(package.group(1), versions)
        lines[i] = "| " + " | ".join(cells) + " |"

    readme_path.write_text("\n".join(lines), encoding="utf-8")


dates = play_dates()
failed = []
for package_name in release_dates():
    try:
        dates[package_name] = fetch_play_date(package_name)
        print(f"{package_name}: {dates[package_name]}")
    except Exception as ex:
        failed.append(package_name)
        sys.stderr.write(f"{package_name}: could not read the release date: {ex}\n")
    time.sleep(2)

data = json.loads(PLAY_DATES_PATH.read_text(encoding="utf-8"))
note = data.get("NOTE")
PLAY_DATES_PATH.write_text(
    json.dumps({"NOTE": note, **dict(sorted(dates.items()))}, indent=2, ensure_ascii=False) + "\n",
    encoding="utf-8",
)
update_readme()

if failed:
    sys.exit(1)
