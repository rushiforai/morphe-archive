#!/usr/bin/env python3
"""
Generates the patches section of a README from patches-list.json
and injects it between <!-- PATCHES_START --> / <!-- PATCHES_END --> markers.

Spoilers are expanded (open by default) if:
  1. Total patch count <= AUTO_EXPAND_THRESHOLD.
  2. The README marker explicitly says: <!-- PATCHES_START EXPANDED -->

python3 generate_patches_readme.py <owner/repo> <branch> [patches-list.json] [README.md] [ja|en]

Language defaults to `ja` for `*.ja.md` files and `en` otherwise.
"""

import json
import re
import sys
import os
from pathlib import Path


if len(sys.argv) < 3:
    print("Usage: generate_patches_readme.py <owner/repo> <branch> [json] [readme]")
    sys.exit(1)

repo_full   = sys.argv[1]
branch      = sys.argv[2]
json_path   = Path(sys.argv[3]) if len(sys.argv) > 3 else Path("patches-list.json")
readme_path = Path(sys.argv[4]) if len(sys.argv) > 4 else Path("README.md")
lang        = sys.argv[5] if len(sys.argv) > 5 else ("ja" if ".ja." in readme_path.name else "en")


if "/" not in repo_full:
    raise ValueError(f"Invalid repo format: {repo_full} (expected owner/repo)")

owner, repo = repo_full.split("/", 1)


with open(json_path, encoding="utf-8") as f:
    data = json.load(f)


# Emoji and label suffix for each form factor. Mobile and unspecified use no suffix.
FORM_FACTORS = {
    "TV":         ("📺", "Android TV"),
    "WEARABLE":   ("⌚", "Wear OS"),
    "AUTOMOTIVE": ("🚗", "Android Automotive"),
}


def pkg_emoji(form_factor):
    """Return the emoji for a form factor, or a standard package emoji."""
    return FORM_FACTORS.get(form_factor, ("📦", None))[0]


def pkg_label(name, form_factor):
    """Return the app name, with the form factor appended if it is not mobile."""
    suffix = FORM_FACTORS.get(form_factor, (None, None))[1]
    return f"{name} ({suffix})" if suffix else name


# Group patches by package and form factor; patches with no compatiblePackages are universal.
# The same package name can be used by different apps for each form factor.
# JSON structure: compatiblePackages is a list of objects with
# { packageName, name, formFactor, targets: [{ version, isExperimental, description }] }
by_pkg = {}   # (packageName, formFactor) -> { name, package, emoji, patches, targets }
universal = {}

for patch in data["patches"]:
    cp = patch.get("compatiblePackages")
    if not cp:
        # Deduplicate universal patches by name
        if patch["name"] not in universal:
            universal[patch["name"]] = patch
        continue
    for pkg_entry in cp:
        pkg  = pkg_entry["packageName"]
        name = pkg_entry.get("name") or pkg  # fall back to package name if no label
        form_factor = pkg_entry.get("formFactor")
        key  = (pkg, form_factor)
        if key not in by_pkg:
            by_pkg[key] = {
                "name":    pkg_label(name, form_factor),
                "package": pkg,
                "emoji":   pkg_emoji(form_factor),
                "patches": {},
                "targets": pkg_entry.get("targets", []),
            }
        # Deduplicate patches that appear across multiple packages
        if patch["name"] not in by_pkg[key]["patches"]:
            by_pkg[key]["patches"][patch["name"]] = patch


def anchor(name):
    """Convert a patch name to a GitHub-compatible anchor slug."""
    return re.sub(r"-+", "-", re.sub(r"[^a-z0-9]+", "-", name.lower())).strip("-")


# Japanese descriptions for Japanese README (keeps Morphe patches-list.json in English).
JA_DESCRIPTIONS = {
    ("tv.twitch.android.app", "7TV emotes"): "7TV のグローバルエモートと視聴中チャンネルのエモート名を、ライブチャット内で画像に置き換えて表示します。",
    ("tv.twitch.android.app", "Auto fallback relay"): "プライマリのプロキシサーバーが使えないとき、端末内の予備リレーへ自動で切り替えます。サーバーが復旧すると自動で戻ります。",
    ("tv.twitch.android.app", "Auto-claim Drops"): "チャンネル通知に受け取り可能な Drops が表示されたら自動で受け取ります。",
    ("tv.twitch.android.app", "Auto-claim channel points"): "チャットにボーナス宝箱が表示されたら、チャンネルポイントを自動で受け取ります。",
    ("tv.twitch.android.app", "Ayufa Twitch settings"): "Twitch の設定画面に「Ayufa設定」を追加します。各機能のオン／オフや広告回避の状態確認、サーバーURLの変更をアプリ内から行え、表示言語は端末に合わせて自動で切り替わります（10言語・手動切替も可）。",
    ("tv.twitch.android.app", "Background audio"): "配信を離れたときのバックグラウンド音声再生の設定（常に再生／ヘッドホン・スピーカー接続時／オフ）を変更します。",
    ("tv.twitch.android.app", "Block display & tracker ads"): "ディスプレイ広告・フィード広告・音声広告・トラッカーなどの広告リクエストをブロックします。",
    ("tv.twitch.android.app", "Block update prompts"): "アプリの更新通知ダイアログを非表示にします。",
    ("tv.twitch.android.app", "Chat restriction notices"): "フォロワー限定・サブスク限定・エモート限定・スローモードなどのチャット制限を、チャット入力欄の上に通知として表示します。情報アイコンから詳細を確認できます。",
    ("tv.twitch.android.app", "Chat timestamps"): "ライブチャットの各メッセージの前に送信時刻を表示します。",
    ("tv.twitch.android.app", "Decline client-side ads"): "クライアント側の動画広告リクエストを拒否して、Twitch が広告を挿入しないようにします。",
    ("tv.twitch.android.app", "Hide Bits buttons"): "チャットの「ビッツを購入」ボタンを非表示にします。",
    ("tv.twitch.android.app", "Hide Cast button"): "プレイヤー画面のキャストボタンを非表示にします。",
    ("tv.twitch.android.app", "Hide Clip button"): "ライブ配信・VOD／クリップ・縦画面のクリップボタンを非表示にします。",
    ("tv.twitch.android.app", "Hide Share button"): "ライブ配信・VOD／クリップ・縦画面の共有ボタンを非表示にします。",
    ("tv.twitch.android.app", "Hide content classification notices"): "コンテンツ分類ラベル（「一部の視聴者向け」など）や、成熟したコンテンツの警告を非表示にします。",
    ("tv.twitch.android.app", "Hide empty chat header band"): "ランキング欄などに表示する内容がないとき、チャット上部に出る空のグレーの帯を非表示にします。",
    ("tv.twitch.android.app", "Hide gift & Turbo promotions"): "配信画面のギフト・アップグレード・Turbo などの案内を非表示にします（Subscribe ボタンは残ります）。",
    ("tv.twitch.android.app", "Hide home create button"): "ホーム画面の下部中央にある「＋」ボタンを非表示にします。",
    ("tv.twitch.android.app", "Hide leaderboards"): "チャット上のギフト・チア・クリップのランキングを非表示にします。",
    ("tv.twitch.android.app", "Highlight deleted messages"): "「削除されたメッセージを表示」で残したコメントに、薄い赤の背景を付けて目立たせます。",
    ("tv.twitch.android.app", "Hold for 2x speed"): "アーカイブ動画（VOD）やクリップを長押ししている間だけ 2 倍速で再生します。指を離すと元の速度に戻ります。",
    ("tv.twitch.android.app", "Ignore chat clears"): "チャットが一括で消去されても、表示中の履歴を残します。",
    ("tv.twitch.android.app", "Native player for live streams"): "ライブ配信を Twitch のネイティブプレイヤーで再生するようにします。ネイティブの操作や他のパッチがライブ配信でも使えるようになります。",
    ("tv.twitch.android.app", "Reveal censored messages"): "Twitch のチャットフィルターで伏字にされたメッセージの元の文字を表示します。",
    ("tv.twitch.android.app", "Show deleted messages"): "削除されたチャットメッセージを、取り消し線付きで残します。",
    ("tv.twitch.android.app", "Show exact counts"): "視聴者数・フォロワー数を「24.2K」ではなく「24,213」のように省略せず表示します。",
    ("tv.twitch.android.app", "Show reload stream button"): "プレイヤーのミュートボタンの横にリロードボタンを追加し、ワンタップで配信や VOD を再読み込みできるようにします。",
    ("tv.twitch.android.app", "Startup tab"): "Twitch を起動したときに最初に開く画面（ホーム／ブラウズ／フォロー中／アクティビティ）を選べます。",
    ("tv.twitch.android.app", "Suppress player tooltips"): "プレイヤーをタップしたときに出るツールチップやヒントを非表示にします。",
    ("tv.twitch.android.app", "Turbo playlist proxy"): "端末内だけでライブ配信の広告を回避します。通常は画質を落とさずに広告部分だけ差し替え、うまくいかないときは 360p の予備リレーに切り替えます。自前のプロキシサーバーを使う設定も可能です。",
}


def patches_table(patches, package_name=None):
    """Render a sorted markdown table of patches with name, description, and options."""
    rows = [
        "| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |",
        "|----------|----------------|-----------|",
    ]
    for p in sorted(patches, key=lambda x: x["name"]):
        a = anchor(p["name"])
        options = p.get("options") or []
        if options:
            # Show only option titles as a bullet list
            parts = [opt.get("title") or opt.get("key") or "" for opt in options]
            opts_cell = "<br>".join(f"• {t}" for t in parts)
        else:
            opts_cell = ""
        raw_desc = (JA_DESCRIPTIONS.get((package_name, p["name"])) if lang == "ja" else None) or p.get("description") or ""
        desc = raw_desc.replace("\n", "<br>")
        rows.append(f"| [{p['name']}](#{a}) | {desc} | {opts_cell} |")
    return "\n".join(rows)


def versions_table(targets):
    """Render a markdown table of supported versions.
    Experimental versions get a 🧪 prefix.
    Versions with a description get it shown in a second row below.
    """
    if not targets:
        return ""

    cells = []
    for t in targets:
        ver   = t["version"]
        if ver is None:
            continue
        label = f"🧪&nbsp;{ver}" if t.get("isExperimental") else ver
        cells.append(label)

    if not cells:
        return ""

    header = "| " + " | ".join(cells) + " |"
    sep = "| " + " | ".join(":---:" for _ in cells) + " |"
    rows = [header, sep]

    # Optional description row — only rendered if at least one target has one
    descs = [(t.get("description") or "").replace("\n", "<br>") for t in targets]
    if any(descs):
        rows.append("| " + " | ".join(descs) + " |")

    return "\n".join(rows)


def spoiler(label, package, count, targets, tbl, expanded=False):
    """Wrap a patches table in a <details> spoiler with a versions sub-table.
    If expanded=True, the spoiler is open by default (for repos with few patches).
    """
    noun = "patch" if count == 1 else "patches"
    vtbl = versions_table(targets)
    package_line = f"**Package name:** `{package}`\n\n"
    versions_section = f"**🎯 Supported versions:**\n\n{vtbl}\n\n" if vtbl else ""
    tag = "<details open>" if expanded else "<details>"
    return f"""{tag}
<summary>{label}&nbsp;&nbsp;•&nbsp;&nbsp;{count} {noun}</summary>
<br>

{package_line}{versions_section}{tbl}

</details>"""


def build_content(expanded=False):
    """Build the full generated patches section."""
    lines = [
        f"> **[v{ver}](https://github.com/{owner}/{repo}/releases/tag/v{ver})**"
        f"&nbsp;&nbsp;•&nbsp;&nbsp;`{branch}`&nbsp;&nbsp;•&nbsp;&nbsp;"
        f"{total} patches total"
    ]

    # One spoiler per app, in the order they appear in the JSON
    for entry in by_pkg.values():
        patches = list(entry["patches"].values())
        label   = f"{entry['emoji']} {entry['name']}"
        lines.append(spoiler(label, entry["package"], len(patches), entry["targets"], patches_table(patches, entry["package"]), expanded))
        lines.append("")

    # Universal patches (no specific app)
    if universal:
        uni_patches = list(universal.values())
        noun = "patch" if len(uni_patches) == 1 else "patches"
        tag  = "<details open>" if expanded else "<details>"
        lines.append(f"""{tag}
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;{len(uni_patches)} {noun}</summary>
<br>

{patches_table(uni_patches)}

</details>""")
        lines.append("")

    return "\n".join(lines)


# Build and inject
raw_ver = data["version"]
# Strip leading "v" if present
ver   = raw_ver.lstrip("v")
total = sum(len(e["patches"]) for e in by_pkg.values()) + len(universal)

readme = readme_path.read_text(encoding="utf-8")

# Marker pattern — matches both <!-- PATCHES_START --> and <!-- PATCHES_START EXPANDED -->
START_PATTERN = r"<!-- PATCHES_START(?:\s+EXPANDED)?\s*-->"
END_MARKER    = "<!-- PATCHES_END -->"

marker_match = re.search(START_PATTERN, readme)

if not marker_match or END_MARKER not in readme:
    # Fallback: print to stdout so CI can catch the issue
    print(build_content(expanded=False))
    sys.stderr.write(
        f"⚠️  Markers <!-- PATCHES_START [EXPANDED] --> / {END_MARKER} not found in {readme_path}. "
        "Printed to stdout instead.\n"
    )
    sys.exit(1)

actual_start = marker_match.group(0)

# Spoilers always start closed so readers can open/close the list
# (owner request, 2026-11-06).
expanded = False

generated  = build_content(expanded=expanded)

# Replace template links if present
readme = readme.replace("https://morphe.software/add-source?github=xyz-user/xyz-patches", f"https://morphe.software/add-source?github={repo_full}")
readme = readme.replace("https://github.com/xyz-user/xyz-patches", f"https://github.com/{repo_full}")

new_readme = re.sub(
    rf"{START_PATTERN}.*?{re.escape(END_MARKER)}",
    f"{actual_start}\n{generated}\n{END_MARKER}",
    readme,
    flags=re.DOTALL,
)
readme_path.write_text(new_readme, encoding="utf-8")
print(f"✅ Injected patches section into {readme_path} (v{ver}, branch={branch}, {total} patches, expanded={expanded})")
