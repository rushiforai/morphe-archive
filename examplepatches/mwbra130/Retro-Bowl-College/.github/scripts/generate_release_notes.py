#!/usr/bin/env python3
import argparse
import json
import re
import sys
from pathlib import Path

ISSUE_RE = re.compile(r"\b(?:close|closes|closed|fix|fixes|fixed|resolve|resolves|resolved)\s+#(\d+)", re.I)
SUBJECT_RE = re.compile(r"^(fix|feat|support)\((.+)\)(?::\s*(.*))?$")
BULLET_RE = re.compile(r"^Bullet:\s*(fix|feat|support)\((.+)\)(?::\s*(.*))?$", re.I)


def load_patches(path):
    if not path or not Path(path).exists():
        return {}
    data = json.loads(Path(path).read_text())
    out = {}
    for patch in data.get("patches", []):
        cps = patch.get("compatiblePackages") or []
        if not cps:
            out[("", patch["name"])] = ("Universal", patch.get("description") or "", [])
        for cp in cps:
            versions = [t.get("version") for t in cp.get("targets") or []]
            out[(cp["packageName"], patch["name"])] = (
                cp.get("name") or cp["packageName"],
                patch.get("description") or "",
                versions,
            )
    return out


def norm(s):
    return re.sub(r"[^a-z0-9]", "", s.lower())


def parse_commits(path):
    records = []
    if not path or not Path(path).exists():
        return records
    raw = Path(path).read_text(errors="replace")
    for rec in raw.split("\x1e"):
        rec = rec.strip("\n")
        if not rec.strip():
            continue
        parts = rec.split("\x1f")
        if len(parts) < 2:
            continue
        records.append((parts[0].strip(), parts[1].strip(), parts[2] if len(parts) > 2 else ""))
    return records


def issue_numbers(subject, body):
    text = subject + "\n" + "\n".join(
        line for line in body.splitlines() if not BULLET_RE.match(line.strip())
    )
    seen = []
    for n in ISSUE_RE.findall(text):
        if n not in seen:
            seen.append(n)
    return seen


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--new-list", required=True)
    ap.add_argument("--old-list")
    ap.add_argument("--commits")
    ap.add_argument("--patches-dir")
    ap.add_argument("--version", required=True)
    ap.add_argument("--repo", required=True)
    ap.add_argument("--date", required=True)
    ap.add_argument("--head-sha", default="")
    args = ap.parse_args()

    new = load_patches(args.new_list)
    old = load_patches(args.old_list)
    commits = parse_commits(args.commits)
    folders = set()
    if args.patches_dir and Path(args.patches_dir).exists():
        folders = {p.name for p in Path(args.patches_dir).iterdir() if p.is_dir()}
    app_names = {a for a, _, _ in new.values()} | {a for a, _, _ in old.values()}
    patch_names = {name for _, name in new} | {name for _, name in old}

    def display_for(scope):
        if scope in folders:
            for name in app_names:
                n = norm(name)
                if n == scope or scope in n or n in scope:
                    return name
            return scope[:1].upper() + scope[1:]
        for name in app_names:
            if norm(name) == norm(scope):
                return name
        return None

    sections = {"fix": [], "feat": [], "support": []}
    seen = set()
    commit_app_patch = set()
    sync_sha = {}

    def add(kind, app, patch, text, sha, issues):
        key = (kind, norm(app), norm(patch), norm(text) if kind == "support" else "")
        if key in seen:
            return
        seen.add(key)
        commit_app_patch.add((norm(app), norm(patch)))
        sections[kind].append([app.lower(), patch.lower(), app, patch, text if kind == "support" else "", sha, list(issues)])

    def handle(kind, scope, text, sha, issues):
        text = (text or "").strip()
        if " - " in scope:
            app, patch = [s.strip() for s in scope.split(" - ", 1)]
            app = display_for(app) or app
        else:
            app = display_for(scope)
            if app is None:
                return
            if ": " in text:
                patch, text = [s.strip() for s in text.split(": ", 1)]
            elif text in patch_names:
                patch, text = text, ""
            else:
                patch = ""
        if text.lower() == "update patches":
            sync_sha.setdefault(norm(app), sha)
            return
        sup = re.search(r"add support for\s+(\S+)", text, re.I)
        if sup and (kind == "support" or not patch):
            add("support", app, patch, f"add support for {sup.group(1)}", sha, issues)
            return
        add(kind, app, patch, "", sha, issues)

    for sha, subject, body in commits:
        issues = issue_numbers(subject, body)
        bullets = []
        for line in body.splitlines():
            m = BULLET_RE.match(line.strip())
            if m:
                bullets.append(m.groups())
        m = SUBJECT_RE.match(subject)
        if bullets:
            for kind, scope, text in bullets:
                handle(kind.lower(), scope, text, sha, issues)
        elif m:
            handle(m.group(1), m.group(2), m.group(3) or "", sha, issues)
        else:
            m2 = re.match(r"^fix:\s*update (.+) patches$", subject)
            if m2:
                for folder in re.split(r",\s*", m2.group(1)):
                    app = display_for(folder.strip())
                    if app:
                        sync_sha.setdefault(norm(app), sha)

    def attribution(app):
        return sync_sha.get(norm(app), args.head_sha)

    old_packages = {pkg for pkg, _ in old}
    for key, (app, desc, versions) in sorted(new.items()):
        if (norm(app), norm(key[1])) in commit_app_patch:
            continue
        if key not in old:
            add("feat", app, key[1], "", attribution(app), [])
        elif old[key][1] != desc:
            add("fix", app, key[1], "", attribution(app), [])

    old_versions = {}
    for (pkg, _), (_, _, versions) in old.items():
        old_versions.setdefault(pkg, set()).update(v for v in versions if v)
    for (pkg, patch), (app, _, versions) in sorted(new.items()):
        if (pkg, patch) not in old:
            continue
        for v in versions:
            if v and v not in old_versions.get(pkg, set()):
                if any(norm(v) in norm(item[4]) and norm(app) == norm(item[2]) for item in sections["support"]):
                    continue
                add("support", app, patch, f"add support for {v}", attribution(app), [])

    for kind in sections:
        sections[kind].sort(key=lambda item: (item[0], item[1]))
    closes_done = set()
    for kind in ("fix", "feat", "support"):
        for item in sections[kind]:
            keep = []
            for n in item[6]:
                if (item[0], n) not in closes_done:
                    closes_done.add((item[0], n))
                    keep.append(n)
            item[6] = keep

    def render(item):
        _, _, app, patch, text, sha, issues = item
        line = f"* **{app} - {patch}:**" if patch else f"* **{app}:**"
        if text:
            line += f" {text}"
        if sha:
            line += f" ([{sha[:7]}](https://github.com/{args.repo}/commit/{sha}))"
        for n in issues:
            line += f", closes [#{n}](https://github.com/{args.repo}/issues/{n})"
        return line

    out = [f"## [{args.version}](https://github.com/{args.repo}/releases/tag/v{args.version}) ({args.date})", ""]
    wrote = False
    for kind, title in [("fix", "Bug Fixes"), ("feat", "New Features"), ("support", "Updated App Support")]:
        items = sections[kind]
        if not items:
            continue
        wrote = True
        out += [f"### {title}", ""] + [render(item) for item in items] + [""]
    if not wrote:
        out.append("No patch changes in this release.")
    sys.stdout.write("\n".join(out).rstrip() + "\n")


if __name__ == "__main__":
    main()
