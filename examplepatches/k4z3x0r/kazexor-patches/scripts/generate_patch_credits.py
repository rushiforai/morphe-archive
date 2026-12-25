"""Generate the bilingual documentation index from the catalog and provenance registry."""

import argparse
from collections import Counter
from functools import cache
import json
import posixpath
from pathlib import Path
from urllib.parse import quote, urlsplit

ROOT = Path(__file__).resolve().parents[1]
OUTPUTS = {True: ROOT / "docs/PATCH_CREDITS.md", False: ROOT / "docs/PATCH_CREDITS.en.md"}
PATCH_GROUPS = (
    ("UPSTREAM_PERMITTED", "Thành phần dùng từ nguồn khác", "Credited upstream components"),
    ("UPSTREAM_SUBSTANTIALLY_MODIFIED", "Thành phần KazeXor phát triển thêm từ mã có sẵn", "Upstream code extended by KazeXor"),
)


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def cell(value):
    return str(value).replace("|", "&#124;").replace("\n", " ")


def file_link(path, label=None, line=None):
    target = quote(posixpath.relpath(path, "docs"), safe="/")
    if line is not None:
        target += f"#L{line}"
    return f"[{label or Path(path).name}]({target})"


def source_link(url, repository_only=False):
    parts = urlsplit(url).path.strip("/").split("/")
    label = "/".join(parts[:2]) if len(parts) >= 2 else urlsplit(url).netloc
    if repository_only:
        url = f"https://github.com/{label}"
    elif len(parts) > 4 and parts[2] == "blob":
        label = f"{label} · {parts[-1]}"
    elif len(parts) > 3 and parts[2] == "tree":
        label = f"{label} @ {parts[3][:8]}"
    return f"[{label}]({url})"


def table(headers, rows):
    return [
        "| " + " | ".join(headers) + " |",
        "| " + " | ".join("---" for _ in headers) + " |",
        *("| " + " | ".join(map(cell, row)) + " |" for row in rows),
        "",
    ]


@cache
def source_lines(path):
    return (ROOT / path).read_text(encoding="utf-8").splitlines()


def site_link(site):
    path = site["path"]
    line = site["line"]
    if not (ROOT / path).is_file():
        return f"`{path}:{line}`"
    lines = source_lines(path)
    anchor = site["anchor"]
    if not 1 <= line <= len(lines) or anchor not in lines[line - 1]:
        matches = [index for index, text in enumerate(lines, 1) if anchor in text]
        if len(matches) != 1:
            return f"{file_link(path)} ({line}, registry)"
        line = matches[0]
    return file_link(path, f"{Path(path).name}:{line}", line)


def comparison_note(comparison, vi):
    revision, compared_pairs, matches = comparison
    if not compared_pairs:
        return (
            "Chưa ghép được cặp tệp upstream để đối chiếu theo dòng."
            if vi else "No upstream file pair was established for line comparison."
        )
    if not matches:
        return (
            "Chưa xác định đoạn trùng đủ dài trong các tệp được xét."
            if vi else "No qualifying matching span within the files compared."
        )
    notes = []
    label = "dòng chuẩn hóa trùng" if vi else "matching normalized lines"
    for match in matches:
        start, end = match["localStart"], match["localEnd"]
        local_path = match["localPath"]
        local_url = f"https://github.com/k4z3x0r/kazexor-patches/blob/{revision}/{local_path}#L{start}-L{end}"
        source_start, source_end = match["upstreamStart"], match["upstreamEnd"]
        source_url = f"{match['upstream']}#L{source_start}-L{source_end}"
        local_link = f"[{Path(local_path).name}:{start}–{end}]({local_url})"
        notes.append(f"{match['normalizedLineCount']} {label} · {local_link} ↔ {source_link(source_url)}")
    return "<br>".join(notes)


def evidence_status(record, decision, comparison, vi):
    labels = []
    research = decision and any(
        item.get("kind") == "own_analysis" and item.get("note")
        for item in decision[1].get("inspiration", [])
    )
    if research:
        labels.append(("Có hồ sơ tự nghiên cứu", "KazeXor research record"))
    if record["classification"] == "ORIGINAL":
        labels.append(("Có vị trí mã KazeXor", "KazeXor source location"))
    if record.get("comparisonOnly"):
        labels.append(("Có nguồn đối chiếu", "Comparison reference"))
    if record.get("sharedLookup"):
        labels.append(("Ghi công mã dùng chung", "Shared-code credit"))
    if comparison and comparison[2]:
        labels.append(("Có đoạn trùng đã ghim dòng", "Matching lines pinned"))
    elif any("/blob/" in url for url in record.get("upstream", [])):
        labels.append(("Ghi công đến tệp", "File-level credit"))
    elif record.get("upstream"):
        labels.append(("Ghi công ở cấp kho", "Repository-level credit"))
    return "<br>".join(label[not vi] for label in labels) or "—"


def patch_row(record, description, decision, historical_finding, implementation_note, comparison, vi):
    classification = record["classification"]
    statuses = {
        "ORIGINAL": ("KazeXor tự triển khai", "KazeXor implementation"),
        "UPSTREAM_PERMITTED": ("Dùng mã nguồn khác", "Credited upstream use"),
        "UPSTREAM_SUBSTANTIALLY_MODIFIED": ("KazeXor mở rộng mã nguồn khác", "Upstream code extended by KazeXor"),
    }
    status = statuses[classification][not vi]
    sources = []
    for url in record.get("upstream", []):
        at_file_level = "/blob/" in url
        labels = ("Nguồn đến tệp", "File-level source") if at_file_level else ("Nguồn ở cấp kho", "Repository-level source")
        sources.append(f"{labels[not vi]} · {source_link(url)}")
    if record.get("sharedLookup"):
        label = "Bảng tra dùng chung" if vi else "Shared feature lookup"
        sources.append(f"{label} ({source_link(record['sharedLookup'])})")
    if record.get("comparisonOnly"):
        label = "Nguồn đối chiếu" if vi else "Comparison reference"
        sources.append(f"{label} ({source_link(record['comparisonOnly'])})")
    if record.get("permission"):
        label = "Giấy phép ghi trong hồ sơ" if vi else "License recorded"
        sources.append(f"{label} — {record['permission']}")
    if record.get("sharedDependencies"):
        label = "Phụ thuộc nội bộ" if vi else "Internal dependencies"
        sources.append(f"{label} — {', '.join(record['sharedDependencies'])}")

    changes = [record[key] for key in ("modification", "kazexorChanges", "scope") if record.get(key)]
    if decision:
        decision_path, record_of_decision = decision
        if not changes and record_of_decision.get("implementation", {}).get("basis"):
            changes.append(record_of_decision["implementation"]["basis"])
        changes.append(file_link(decision_path, "Hồ sơ nghiên cứu và quyết định" if vi else "Research and decision record"))
    if classification == "ORIGINAL":
        changes.insert(0, description or ("Hồ sơ triển khai ở cột kế bên." if vi else "See the implementation evidence."))
    if historical_finding:
        label = "Đối chiếu lịch sử" if vi else "Historical comparison"
        history = file_link("engineering/catalog-review.json", label)
        changes.append(f"{history} — {historical_finding}")
    if implementation_note:
        changes.append(implementation_note[not vi])
    if not changes:
        changes.append("Phần khác với upstream chưa được tách riêng trong hồ sơ." if vi else "Upstream-specific changes remain unresolved.")
    if classification != "ORIGINAL" and description:
        label = "Hành vi trong danh mục" if vi else "Catalog behavior"
        changes.append(f"**{label}** · {description}")

    if comparison is not None:
        sources.append(comparison_note(comparison, vi))

    decl = "Khai báo" if vi else "Declaration"
    impl = "Triển khai" if vi else "Implementation"
    implementation_sites = dict.fromkeys(site_link(entry) for entry in record["implementation"])
    evidence = f"**{decl}** · {site_link(record['declaration'])}<br>**{impl}** · {', '.join(implementation_sites)}"
    return (
        record["name"], status, evidence_status(record, decision, comparison, vi),
        "<br>".join(sources) or "—", "<br>".join(changes), evidence,
    )


def file_evidence_note(path, revision, evidence, vi):
    labels = {
        "matching-lines": ("Có đoạn trùng đã ghim dòng", "Pinned matching lines"),
        "candidate-files": ("Có tệp ứng viên, chưa xác nhận đoạn dùng lại", "Candidate files, reused span unresolved"),
        "repository-credit": ("Chưa ghép được tệp upstream tại các mốc đã xét", "Upstream file unresolved at the reviewed revisions"),
        "local-file-unavailable": ("Tệp KazeXor không có ở mốc đối chiếu", "KazeXor file unavailable at the comparison baseline"),
    }
    notes = [labels[evidence["status"]][not vi]]
    for source in evidence["sources"]:
        upstream = source["url"]
        if "normalizedLineCount" in source:
            start, end = source["localStart"], source["localEnd"]
            local_url = f"https://github.com/k4z3x0r/kazexor-patches/blob/{revision}/{quote(path, safe='/')}#L{start}-L{end}"
            upstream += f"#L{source['upstreamStart']}-L{source['upstreamEnd']}"
            label = ("Trùng khác tên tệp · " if vi else "Different filenames · ") if source["basis"] == "different-filename" else ""
            notes.append(f"{label}[KazeXor {start}–{end}]({local_url}) ↔ {source_link(upstream)}")
        else:
            label = ("Tệp đã ghi trong hồ sơ", "Recorded file") if source["basis"] == "recorded-path" else ("Ứng viên cùng tên", "Same-name candidate")
            notes.append(f"{label[not vi]} · {source_link(upstream)}")
    return "<br>".join(notes)


def file_row(record, revision, evidence, vi):
    path = record["path"]
    repos = record["upstreamRepos"]
    sources = [source_link(url, repository_only=True) for url in repos]
    revision = record.get("upstreamRevision")
    upstream_path = record.get("upstreamPath")
    if len(repos) == 1 and revision and upstream_path:
        url = f"{repos[0].rstrip('/')}/blob/{revision}/{quote(upstream_path, safe='/')}"
        sources.append(f"[`{upstream_path}` @ `{revision[:12]}`]({url})")
    for key in ("requiredCopyright", "upstreamBlob"):
        if record.get(key):
            sources.append(record[key])
    note = record.get("evidence") or record.get("kazexorChanges")
    if not note:
        note = "Hồ sơ ghi nguồn ở cấp tệp." if vi else "The registry credits the source at file level."
    local_file = file_link(path, path) if (ROOT / path).is_file() else f"`{path}`"
    return local_file, "<br>".join(sources), record["license"], note, file_evidence_note(path, revision, evidence, vi)


def research_rows(apps, decisions, registry, vi):
    patches = {(p["packageName"], p["name"]): p for p in registry["patches"]}
    app_names = {app["packageName"]: app["appName"] for app in apps}
    for key, (path, decision) in sorted(decisions.items(), key=lambda item: (app_names.get(item[0][0], ""), item[0][1])):
        if key not in patches:
            continue
        findings = []
        for item in decision.get("inspiration", []):
            note = item.get("note")
            if not note:
                continue
            label = "KazeXor tự đối chiếu" if vi else "KazeXor analysis"
            if item.get("kind") != "own_analysis":
                label = "Tham khảo" if vi else "Reference"
            findings.append(f"**{label}** · {note}")
            if item.get("url"):
                findings.append(source_link(item["url"]))
        if not findings:
            continue
        implementation = decision.get("implementation", {})
        contribution = "<br>".join(item for item in (implementation.get("author"), implementation.get("basis")) if item)
        evidence = file_link(path, "Hồ sơ quyết định" if vi else "Decision record")
        yield app_names[key[0]], key[1], "<br>".join(findings), contribution, evidence


def render_language(registry, catalog, decisions, historical_findings, implementation_notes, comparisons, file_revision, file_evidence, vi):
    heading = "Tiếng Việt" if vi else "English"
    lines = [f"## {heading}", ""]
    if vi:
        lines.extend([
            "Bản vá, nguồn mã dùng lại, phần KazeXor tự triển khai, phần sửa trên mã có sẵn và hồ sơ nghiên cứu. Tên bản vá, tên tệp và trích yếu kỹ thuật giữ theo hồ sơ gốc để tra cứu.",
            "",
            "Nhãn tự triển khai áp dụng cho phần triển khai ghi trong hàng. Mỗi bản vá dẫn tới dòng khai báo và các vị trí triển khai. Cột bằng chứng cho biết hồ sơ đã tới cấp kho, cấp tệp hay đã ghim dòng ở hai phía. Đoạn trùng là kết quả đối chiếu văn bản; nguồn tham khảo và mã dùng chung được ghi riêng.",
            "",
            "[Phạm vi và phương pháp đối chiếu mã](../engineering/patch-credit-code-review.md)",
        ])
    else:
        lines.extend([
            "Patch-by-patch upstream, KazeXor implementation and modification records, including linked research where the registry identifies it.",
            "",
            "The KazeXor implementation label applies to the implementation documented in that row. Each patch links its declaration and implementation lines. The evidence column identifies repository-level credits, file-level credits and pinned matching lines. Each text match records an observed span. Comparison references and shared code have distinct labels.",
            "",
            "[Code review method and coverage](../engineering/patch-credit-code-review.md)",
        ])
    lines.append("")
    counts = Counter(p["classification"] for p in registry["patches"])
    totals = (
        f"**{sum(counts.values())} bản vá** · {counts['ORIGINAL']} bản tự triển khai · "
        f"{counts['UPSTREAM_PERMITTED']} bản ghi nhận dùng mã nguồn khác · "
        f"{counts['UPSTREAM_SUBSTANTIALLY_MODIFIED']} bản mở rộng mã nguồn khác."
        if vi else
        f"**{sum(counts.values())} patches** · {counts['ORIGINAL']} KazeXor implementations · "
        f"{counts['UPSTREAM_PERMITTED']} with credited upstream use · "
        f"{counts['UPSTREAM_SUBSTANTIALLY_MODIFIED']} with documented upstream extensions."
    )
    lines.extend([totals, ""])
    apps = sorted(registry["applications"], key=lambda app: app["appName"].casefold())
    research_nav = "KazeXor tự nghiên cứu" if vi else "KazeXor research"
    own_nav = "KazeXor tự phát triển" if vi else "KazeXor implementations"
    source_nav = "Ghi công theo ứng dụng" if vi else "Upstream credits by app"
    lines.extend([
        f"[{own_nav}](#own-implementations) · [{research_nav}](#own-research) · [{source_nav}](#upstream-credits)",
        "",
    ])
    files = registry["upstreamDerivedFiles"]
    counts = Counter(row["status"] for row in file_evidence.values())
    lines.extend([
        f"**{len(files)} tệp ghi công** · {counts['matching-lines']} tệp có đoạn trùng đã ghim dòng · {counts['candidate-files']} tệp có ứng viên chưa xác nhận đoạn dùng lại · {counts['repository-credit'] + counts['local-file-unavailable']} tệp còn thiếu đối chiếu ở cấp tệp."
        if vi else
        f"**{len(files)} credited files** · {counts['matching-lines']} with pinned matching lines · {counts['candidate-files']} with candidates and unresolved spans · {counts['repository-credit'] + counts['local-file-unavailable']} without a file-level comparison.",
        "",
    ])
    mapped_files = set()
    patch_headers = (
        ["Bản vá", "Phần triển khai", "Bằng chứng", "Nguồn và phụ thuộc", "KazeXor làm gì / hồ sơ", "Mã trong dự án"]
        if vi else
        ["Patch", "Implementation", "Evidence", "Sources and dependencies", "KazeXor work / evidence", "Project source"]
    )
    file_headers = ["Tệp", "Nguồn ghi công", "Giấy phép", "Phạm vi ghi nhận", "Đối chiếu mã"] if vi else ["File", "Credited sources", "License", "Recorded scope", "Code comparison"]
    patches_by_package = {
        app["packageName"]: sorted(
            (p for p in registry["patches"] if p["packageName"] == app["packageName"]),
            key=lambda patch: patch["name"].casefold(),
        )
        for app in apps
    }

    files_by_app = {app["slug"]: [f for f in files if f"/{app['slug']}/" in f"/{f['path']}"] for app in apps}
    credited_apps = [app for app in apps if (
        files_by_app[app["slug"]] or app.get("upstreamRepos") or app.get("historicalAttribution")
        or any(patch["classification"] != "ORIGINAL" for patch in patches_by_package[app["packageName"]])
    )]

    def patch_rows(patches):
        for patch in patches:
            package, name = patch["packageName"], patch["name"]
            key = package, name
            yield patch_row(
                patch, catalog[key], decisions.get(key), historical_findings.get(key),
                implementation_notes.get(package, {}).get(name), comparisons.get(key), vi,
            )

    lines.extend(['<a id="own-implementations"></a>', "", f"### {own_nav}", ""])
    for app in apps:
        package = app["packageName"]
        group = [patch for patch in patches_by_package[package] if patch["classification"] == "ORIGINAL"]
        if group:
            if app not in credited_apps:
                lines.extend([f'<a id="{app["slug"]}"></a>', ""])
            lines.extend([f"#### {app['appName']} · {len(group)}", ""])
            lines.extend(table(patch_headers, patch_rows(group)))
    lines.extend(['<a id="own-research"></a>', "", f"#### {research_nav}", ""])
    lines.extend([
        "Bảng này ghi các bản vá có hồ sơ nghiên cứu riêng. Hồ sơ ghi rõ đầu vào là APK gốc, phiên bản dự án trước đó hoặc yêu cầu cũ, và phần mã KazeXor triển khai từ kết quả đối chiếu. Các bản vá tự triển khai khác có liên kết mã trong bảng tự phát triển phía trên. Tên và trích yếu kỹ thuật giữ theo hồ sơ quyết định."
        if vi else
        "This table lists patches with dedicated research records. Each record identifies the input, such as the stock app, earlier project code or an earlier requirement, and links the KazeXor implementation informed by that work. Other KazeXor implementations link to source in the implementation tables above.",
        "",
    ])
    research_headers = ["Ứng dụng", "Bản vá", "Đầu vào và kết quả đối chiếu", "Phần KazeXor viết", "Hồ sơ"] if vi else ["App", "Patch", "Inputs and findings", "KazeXor implementation", "Record"]
    lines.extend(table(research_headers, research_rows(apps, decisions, registry, vi)))
    lines.extend(['<a id="upstream-credits"></a>', "", f"### {source_nav}", ""])
    app_links = [f"[{app['appName']}](#{app['slug']})" for app in credited_apps]
    lines.extend([" · ".join(app_links), ""])
    for app in credited_apps:
        package = app["packageName"]
        patches = patches_by_package[package]
        files_for_app = files_by_app[app["slug"]]
        lines.extend([f'<a id="{app["slug"]}"></a>', "", f"#### {app['appName']} (`{package}`)", ""])
        for classification, title_vi, title_en in PATCH_GROUPS:
            group = [patch for patch in patches if patch["classification"] == classification]
            if group:
                title = title_vi if vi else title_en
                lines.extend([f"##### {title} ({len(group)})", ""])
                lines.extend(table(patch_headers, patch_rows(group)))
        if app.get("upstreamRepos"):
            label = "Danh sách nguồn ghi công ở cấp ứng dụng" if vi else "App-level source credits"
            lines.extend(["<details>", f"<summary>{label}</summary>", ""])
            lines.extend(f"- {source_link(url)}" for url in app["upstreamRepos"])
            lines.extend(["", "</details>", ""])
        if files_for_app:
            title = "Nguồn ghi theo tệp" if vi else "File-level source credits"
            lines.extend(["<details>", f"<summary>{title} ({len(files_for_app)})</summary>", ""])
            lines.extend(table(file_headers, (file_row(f, file_revision, file_evidence[f["path"]], vi) for f in sorted(files_for_app, key=lambda f: f["path"]))))
            lines.extend(["</details>", ""])
            mapped_files.update(f["path"] for f in files_for_app)
        historical = app.get("historicalAttribution")
        if historical:
            label = "Ghi công trong các bản cũ" if vi else "Historical source credits"
            historical_headers = ["Tệp", "Nguồn", "Mốc trong KazeXor", "Loại ghi công"] if vi else ["File", "Source", "KazeXor revision", "Credit type"]
            types = {"source credit": "Ghi nguồn trong tệp", "inspiration comment": "Ghi nguồn cảm hứng"}
            lines.extend(["<details>", f"<summary>{label}</summary>", ""])
            lines.extend(table(historical_headers, (
                (f"`{f['path']}`", source_link(historical["repository"]),
                 f"[{f['revision'][:8]}]({registry['repository']}/blob/{f['revision']}/{f['path']})",
                 types.get(f["evidence"], f["evidence"]) if vi else f["evidence"])
                for f in historical["files"]
            )))
            lines.extend(["</details>", ""])
    other_files = [f for f in files if f["path"] not in mapped_files]
    if other_files:
        title = "Tệp dùng chung và tệp ngoài danh mục" if vi else "Shared files and files outside the catalog"
        lines.extend([f"### {title}", ""])
        lines.extend(table(file_headers, (file_row(f, file_revision, file_evidence[f["path"]], vi) for f in sorted(other_files, key=lambda f: f["path"]))))
    return lines


def render():
    registry = read(ROOT / "docs/provenance-registry.json")
    published = read(ROOT / "patches-list.json")
    catalog = {
        (app["packageName"], patch["name"]): patch.get("description")
        for patch in published["patches"] for app in patch["compatiblePackages"]
    }
    registered = Counter((p["packageName"], p["name"]) for p in registry["patches"])
    if registered != Counter(catalog.keys()):
        raise SystemExit("Catalog and registry patch identities differ.")
    decisions = {}
    for path in sorted((ROOT / "engineering/provenance-decisions").glob("*.json")):
        decision = read(path)
        identity = decision["package"], decision["patch"]
        if identity in decisions:
            raise SystemExit(f"Multiple provenance decisions for {identity}.")
        decisions[identity] = path.relative_to(ROOT).as_posix(), decision
    history = ROOT / "engineering/catalog-review.json"
    historical_findings = {
        (entry["packageName"], entry["name"]): entry["sourceFinding"]
        for entry in read(history)["entries"] if entry.get("priorImport") and entry.get("sourceFinding")
    } if history.is_file() else {}
    implementation_notes = read(ROOT / "engineering/patch-credit-implementation-notes.json")
    comparison_data = read(ROOT / "engineering/patch-credit-source-comparison.json")
    comparisons = {
        (row["packageName"], row["name"]): (comparison_data["baseline"], row["comparedPairs"], row["matches"])
        for row in comparison_data["rows"]
    }
    file_data = read(ROOT / "engineering/patch-credit-file-evidence.json")
    file_evidence = {row["path"]: row for row in file_data["rows"]}
    credited = {row["path"]: row for row in registry["upstreamDerivedFiles"]}
    if Counter(row["path"] for row in file_data["rows"]) != Counter(credited.keys()):
        raise SystemExit("File comparison and credited-file registry paths differ.")
    for path, row in file_evidence.items():
        repos = credited[path]["upstreamRepos"]
        if any(not any(source["url"].startswith(f"{repo}/blob/") for repo in repos) for source in row["sources"]):
            raise SystemExit(f"Unexpected comparison repository for {path}.")
    return {
        output: "\n".join([
            "# Nguồn mã theo từng bản vá" if vi else "# Patch-by-patch credits",
            "",
            "<!-- Generated by scripts/generate_patch_credits.py. -->",
            "",
            "[Tiếng Việt](PATCH_CREDITS.md) · [English](PATCH_CREDITS.en.md) · [README](../README.md) · [NOTICE](../NOTICE) · [Registry](provenance-registry.json)",
            "",
            *render_language(
                registry, catalog, decisions, historical_findings, implementation_notes, comparisons,
                file_data["baseline"], file_evidence, vi,
            ),
        ])
        for vi, output in OUTPUTS.items()
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Verify the saved Markdown matches the registry.")
    args = parser.parse_args()
    for output, content in render().items():
        if args.check:
            if not output.is_file() or output.read_text(encoding="utf-8") != content:
                raise SystemExit(f"{output.name} is stale. Run python scripts/generate_patch_credits.py.")
        else:
            output.write_text(content, encoding="utf-8", newline="\n")


if __name__ == "__main__":
    main()
