"""Use the approved, cumulative in-app update notes for all release surfaces."""

import argparse
import json
import re
from pathlib import Path
from urllib.parse import quote


SOURCE = (
    Path(__file__).resolve().parents[2]
    / "extensions/extension/src/main/java/app/template/extension/settings/ModWelcome.java"
)
REPOSITORY = "https://github.com/mvaishak/letterboxd-morphe-patches"
RELEASES_URL = f"{REPOSITORY}/releases"
FOOTER_LABEL = "View all releases (Stable & Dev):"
STRING_LITERAL = r'"(?:[^"\\]|\\.)*"'


def declaration(source, name, expression):
    match = re.search(
        rf"private static final String {name}\s*=\s*({expression})\s*;", source
    )
    if match is None:
        raise ValueError(f"Missing {name} in {SOURCE.name}")
    return match.group(1)


def release_notes(source, version, previous_tag):
    body_source = declaration(source, "BODY", rf"{STRING_LITERAL}(?:\s*\+\s*{STRING_LITERAL})*")
    body = "".join(json.loads(part) for part in re.findall(STRING_LITERAL, body_source)).strip()
    url = json.loads(declaration(source, "RELEASES_URL", STRING_LITERAL))
    footer = declaration(source, "FOOTER", rf"{STRING_LITERAL}\s*\+\s*RELEASES_URL")
    label = json.loads(re.match(STRING_LITERAL, footer).group())
    if url != RELEASES_URL or label != FOOTER_LABEL + "\n":
        raise ValueError("What's New must include the general releases footer")
    title, _, details = body.partition("\n")
    if not title.startswith("## ") or not details.strip() or FOOTER_LABEL in body:
        raise ValueError("What's New must have a title and a separate releases footer")

    tag = quote(f"v{version}", safe="")
    url = f"{REPOSITORY}/releases/tag/{tag}"
    if previous_tag:
        url = f"{REPOSITORY}/compare/{quote(previous_tag, safe='')}...{tag}"
    return f"## [{version}]({url})\n\n{details.strip()}\n\n**{FOOTER_LABEL}**\n{RELEASES_URL}"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("version")
    parser.add_argument("previous_tag", nargs="?", default="")
    args = parser.parse_args()
    print(release_notes(SOURCE.read_text(encoding="utf-8"), args.version, args.previous_tag))


if __name__ == "__main__":
    main()
