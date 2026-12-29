#!/usr/bin/env python3
"""Stop the daily Piko sync once upstream ships Japanese patch text.

ayufa-patches-jp exists because upstream crimera/piko does not provide
Japanese for the NewX settings / patch list. When upstream patches-list.json
starts carrying Japanese text (patch names, descriptions or options), the
Japanese bundle is no longer needed, so the scheduled sync stops itself.
"""
from __future__ import annotations

import argparse
import json
import os
import re
import sys
import urllib.request

UPSTREAM_PATCH_LIST_URL = (
    "https://raw.githubusercontent.com/crimera/piko/main/patches-list.json"
)
JAPANESE_PATTERN = re.compile(r"[\u3040-\u30ff\u3400-\u4dbf\u4e00-\u9fff\uff66-\uff9f]")


def iter_strings(value):
    if isinstance(value, str):
        yield value
    elif isinstance(value, dict):
        for item in value.values():
            yield from iter_strings(item)
    elif isinstance(value, list):
        for item in value:
            yield from iter_strings(item)


def find_japanese_entries(raw: str) -> list[dict]:
    data = json.loads(raw)
    patches = data.get("patches") if isinstance(data, dict) else data
    if not isinstance(patches, list):
        raise ValueError("Upstream patches-list.json has no patches array")
    hits: list[dict] = []
    for patch in patches:
        if not isinstance(patch, dict):
            continue
        texts = [text for text in iter_strings(patch) if JAPANESE_PATTERN.search(text)]
        if texts:
            hits.append({"name": str(patch.get("name", "")), "samples": texts[:3]})
    return hits


def fetch(url: str) -> str:
    request = urllib.request.Request(url, headers={"User-Agent": "ayufa-patches-jp-sync"})
    with urllib.request.urlopen(request, timeout=60) as response:
        return response.read().decode("utf-8")


def write_output(stop: bool, count: int) -> None:
    output_path = os.environ.get("GITHUB_OUTPUT")
    if output_path:
        with open(output_path, "a", encoding="utf-8") as stream:
            stream.write(f"stop={'true' if stop else 'false'}\n")
            stream.write(f"count={count}\n")


def write_summary(markdown: str) -> None:
    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with open(summary_path, "a", encoding="utf-8") as stream:
            stream.write(markdown.rstrip() + "\n")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--url", default=UPSTREAM_PATCH_LIST_URL)
    parser.add_argument("--file", help="Read patches-list.json from a local file instead of the network")
    args = parser.parse_args()
    raw = open(args.file, encoding="utf-8").read() if args.file else fetch(args.url)
    hits = find_japanese_entries(raw)
    write_output(bool(hits), len(hits))
    if hits:
        lines = [
            "## 上流Pikoに日本語が追加されました",
            "",
            "上流 `crimera/piko` の `patches-list.json` に日本語のパッチ名・説明が入ったため、"
            "毎日の同期を停止しました。`ayufa-patches-jp` の運用を終えるか、範囲を縮小するか確認してください。",
            "",
            f"検出件数: {len(hits)}",
            "",
            *(f"- `{hit['name']}`" for hit in hits[:30]),
        ]
        write_summary("\n".join(lines))
        print("\n".join(lines))
    else:
        write_summary("## 上流Pikoの日本語確認\n\n上流 `patches-list.json` に日本語はまだありません。同期を続けます。")
        print("Upstream patches-list.json has no Japanese text yet; continue syncing.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (OSError, ValueError, json.JSONDecodeError) as error:
        print(f"Japanese availability check failed: {error}", file=sys.stderr)
        raise SystemExit(1)
