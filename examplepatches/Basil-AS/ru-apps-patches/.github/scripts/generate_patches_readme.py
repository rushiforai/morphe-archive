#!/usr/bin/env python3
"""Render exact per-patch compatibility; never infer app-wide supported versions."""

import argparse
import json
import re
from collections import defaultdict
from pathlib import Path


START = r"<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->"
END = "<!-- PATCHES_END -->"


def cell(value: object) -> str:
    return str(value).replace("|", "\\|").replace("\n", "<br>")


def identity(patch: dict) -> str:
    if patch.get("id"):
        return patch["id"]
    packages = [entry["packageName"] for entry in patch.get("compatiblePackages") or []]
    scope = packages[0] if len(packages) == 1 else "shared" if packages else "universal"
    slug = re.sub(r"[^a-z0-9]+", "-", patch["name"].lower()).strip("-")
    return f"{scope}:{slug}"


def compatibility(entry: dict | None) -> str:
    if entry is None:
        return "Без ограничений в декларации; фактическая применимость не подтверждена"
    targets = entry.get("targets") or []
    if not targets:
        return "Версия не ограничена; runtime не подтверждён"
    rows = []
    for target in targets:
        version = target.get("version") or "Версия не ограничена"
        codes = target.get("versionCodes") or {}
        values = ", ".join(f"{abi}: {code}" for abi, code in sorted(codes.items()))
        details = f" `{version}`"
        if values:
            details += f" ({values})"
        if target.get("isExperimental"):
            details += " — experimental"
        if target.get("minSdk"):
            details += f"; Android API ≥ {target['minSdk']}"
        rows.append(details.strip())
    return "<br>".join(cell(row) for row in rows)


def render(data: dict, repository: str, branch: str) -> str:
    patches = data["patches"]
    ids = [identity(patch) for patch in patches]
    if len(set(ids)) != len(ids):
        raise ValueError("Duplicate patch identity; separate implementations need distinct names")
    groups = defaultdict(list)
    names = {}
    for patch in patches:
        entries = patch.get("compatiblePackages") or [None]
        for entry in entries:
            package = entry["packageName"] if entry else "universal"
            names[package] = entry.get("name") or package if entry else "Universal"
            groups[package].append((patch, entry))
    memberships = sum(map(len, groups.values()))
    lines = [
        f"**Bundle `{cell(data['version'])}` — beta.** {len(patches)} определений патчей; "
        f"{memberships} строк применения по пакетам. Это не число проверенных APK.",
        "", "Версии ниже — ограничения выбора патча. Они не подтверждают установку, запуск или отсутствие рекламы.",
        "Результаты реальных проверок: [статус beta](docs/ru/beta-status.md).", "",
    ]
    for package in sorted(groups, key=lambda p: (p == "universal", names[p].lower())):
        rows = groups[package]
        lines += [f"<details>\n<summary>{cell(names[package])} — {cell(package)} ({len(rows)})</summary>", "",
                  "| Патч / ID | Включён по умолчанию | Декларированные версии и versionCode | Назначение |",
                  "|---|---|---|---|"]
        for patch, entry in sorted(rows, key=lambda row: identity(row[0])):
            lines.append(
                f"| **{cell(patch['name'])}**<br>`{cell(identity(patch))}` "
                f"| {'Да' if patch.get('default') else 'Нет (opt-in)'} "
                f"| {compatibility(entry)} | {cell(patch.get('description') or '')} |"
            )
        lines += ["", "</details>", ""]
    return "\n".join(lines).rstrip()


def generate(data: dict, readme: str, repository: str, branch: str) -> str:
    if not re.search(START, readme) or END not in readme:
        raise ValueError("README patch section markers are missing")
    generated = render(data, repository, branch)
    return re.sub(rf"{START}.*?{re.escape(END)}",
                  lambda _: "<!-- PATCHES_START -->\n" + generated + "\n" + END,
                  readme, flags=re.DOTALL)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("repository")
    parser.add_argument("branch")
    parser.add_argument("patch_list", nargs="?", type=Path, default=Path("patches-list.json"))
    parser.add_argument("readme", nargs="?", type=Path, default=Path("README.md"))
    args = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", args.repository):
        parser.error("Repository must be owner/name")
    data = json.loads(args.patch_list.read_text(encoding="utf-8"))
    args.readme.write_text(generate(data, args.readme.read_text(encoding="utf-8"),
                                   args.repository, args.branch), encoding="utf-8")
    print(f"Rendered {len(data['patches'])} patch definitions with per-patch compatibility")


if __name__ == "__main__":
    main()
