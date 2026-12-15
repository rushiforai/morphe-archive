#!/usr/bin/env python3
"""Compose Japanese release notes from the bundle build metadata and checks."""
import argparse
import json
from pathlib import Path


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--metadata", required=True)
    parser.add_argument("--summary", required=True)
    parser.add_argument("--out", required=True)
    args = parser.parse_args()

    metadata = json.loads(Path(args.metadata).read_text(encoding="utf-8"))
    summary = json.loads(Path(args.summary).read_text(encoding="utf-8"))
    version = metadata["version"]
    piko_branch = metadata.get("piko_branch", "dev")
    targets = "、".join(metadata.get("x_targets_declared_by_upstream", [])) or "記録なし"
    manifest = summary.get("manifest", {})
    translatable = summary.get("japanese_settings_translatable", 0)
    untranslated = summary.get("japanese_settings_untranslated", [])
    translated = max(0, translatable - len(untranslated))
    total_patches = summary.get("listed_patch_count", summary.get("newx_patch_count", 0))
    newx_count = summary.get("newx_patch_count", 0)
    twitter_count = summary.get("twitter_patch_count", 0)
    instagram_count = summary.get("instagram_patch_count", 0)
    shared_count = summary.get("shared_patch_count", 0)

    lines = [
        f"Piko（X / NewX・旧Twitter・Instagram・共通）の全パッチを収録した日本語設定UIバンドル `patches-{version}.mpp` を公開します。",
        "",
        "## 収録パッチ",
        "",
        f"- 合計: {total_patches}件（NewX: {newx_count}件、旧Twitter: {twitter_count}件、Instagram: {instagram_count}件、共通: {shared_count}件）。パッチコード・名前・説明文は上流Pikoのままです。",
        f"- NewXのX対象版として上流コードに宣言されている値: {targets}。この値は上流の宣言で、実機での適用確認を示すものではありません。",
        "",
        "## 日本語化",
        "",
        f"- Piko NewX設定画面の日本語文字列: {translated}/{translatable}件。",
        "- 旧Twitter・Instagram・共通の設定画面には上流Pikoの日本語リソースをそのまま収録しています。",
        "- 日本語化の対象は設定画面の文字列だけです。パッチ本体、一覧の説明文、オプションは上流のままです。",
    ]
    if untranslated:
        lines.append("- 上流にも訳がない設定文字列は英語表示です: " + "、".join(untranslated))
    lines += [
        "",
        "## ビルド情報",
        "",
        f"- Piko: `{piko_branch}` v{metadata.get('piko_version')}（`{metadata.get('piko_commit')}`）",
        f"- Patcher-Version: {manifest.get('Patcher-Version', '記録なし')}",
        "",
        "Morpheへの追加: https://morphe.software/add-source?github=Ayufa/ayufa-patches-jp",
        "",
    ]
    Path(args.out).write_text("\n".join(lines), encoding="utf-8")
    print(f"release notes written: {args.out}")


if __name__ == "__main__":
    main()
