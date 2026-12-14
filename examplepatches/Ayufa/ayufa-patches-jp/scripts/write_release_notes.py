#!/usr/bin/env python3
"""Compose the release notes from build metadata + summary.

The notes are normally Japanese; the v1.9.0 notes are written in
English (the KakaoTalk migration notice had to reach the KakaoTalk
patch users who moved to Ayufa/ayufa-patches).
"""

import argparse
import json
from pathlib import Path


def english_notes_v190(metadata: dict, summary: dict) -> str:
    """Full English release notes for v1.9.0 (KakaoTalk moved out)."""
    version = metadata["version"]
    x_versions = ", ".join(metadata.get("x_supported_versions", []))
    lines = [
        f"X (NewX) and Twitch patches combined into a single `.mpp`: "
        f"the Japanese-localized bundle `patches-{version}.mpp` is now available.",
        "",
        "## Included patches",
        "",
        f"- X: {summary.get('newx_patch_count')} NewX patches "
        f"(supported X versions: {x_versions})",
        f"- Twitch: {summary.get('twitch_patch_count')} patches "
        "(supported Twitch versions: 31.8.0 stable / 31.9.0_BETA experimental)",
        "",
        "## Changes in v1.9.0",
        "",
        "The KakaoTalk patches have moved to Ayufa/ayufa-patches "
        "(https://github.com/Ayufa/ayufa-patches).",
        "",
        "## Build info",
        "",
        f"- Patcher-Version: "
        f"{summary.get('manifest', {}).get('Patcher-Version')} "
        "(Morphe Patcher 2.6.0 or later is required to apply this bundle)",
        "",
        "Add to Morphe: https://morphe.software/add-source?github=Ayufa/ayufa-patches-jp",
        "",
    ]
    return "\n".join(lines)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--metadata", required=True)
    parser.add_argument("--summary", required=True)
    parser.add_argument("--out", required=True)
    args = parser.parse_args()

    metadata = json.loads(Path(args.metadata).read_text(encoding="utf-8"))
    summary = json.loads(Path(args.summary).read_text(encoding="utf-8"))

    version = metadata["version"]
    if version == "1.9.0":
        Path(args.out).write_text(
            english_notes_v190(metadata, summary), encoding="utf-8"
        )
        print(f"release notes written: {args.out}")
        return
    x_versions = "、".join(metadata.get("x_supported_versions", []))
    lurk_versions = metadata.get("lurk_supported_versions", {})
    twitch_versions = "、".join(lurk_versions.get("twitch", []))
    kick_versions = "、".join(lurk_versions.get("kick", []))
    rumble_versions = "、".join(lurk_versions.get("rumble", []))
    lines = [
        f"X (NewX)・Twitch・Kick・Rumble パッチを1つの `.mpp` にまとめた"
        f"日本語化バンドル `patches-{version}.mpp` をリリースします。",
        "",
        "## 収録パッチ",
        "",
        "本家（crimera/piko の NewX、jordanwoodson/lurk-morphe-patches）のパッチを、"
        "翻訳済みソースのコピーからそのまま収録しています。"
        "Morphe のパッチ一覧では機能ごとに選択できます。",
        "",
        f"- X: NewX のパッチ {summary.get('newx_patch_count')} 件"
        f"（対応 X バージョン: {x_versions}）",
        f"- Twitch: Lurk のパッチ {summary.get('twitch_patch_count')} 件"
        f"（対応 Twitch バージョン: {twitch_versions}）",
        f"- Kick: Lurk のパッチ {summary.get('kick_patch_count')} 件"
        f"（対応 Kick バージョン: {kick_versions}）",
        f"- Rumble: Lurk のパッチ {summary.get('rumble_patch_count')} 件"
        f"（対応 Rumble バージョン: {rumble_versions}）",
        "",
    ]
    if version == "1.2.1":
        lines += [
            "## v1.2.1 の変更（パッチ名を本家の英語名に戻しました）",
            "",
            "- **両アプリのパッチ名（タイトル）を本家の英語名に戻しました。**"
            "X 全52件・Twitch 全13件とも、Morphe の一覧に表示される名前は"
            "本家と同一の英語名になります。パッチの説明と、アプリ内の設定 UI は"
            "日本語のままです。",
            "- **理由は実行順序です。** Morphe のパッチャーはパッチを名前の"
            "文字列順に実行するため、名前を日本語化すると実行順序が本家と"
            "入れ替わり、X 12.39.0-prod.01 で「メディアタブのデフォルト」"
            "（Set default media tab）が失敗していました。名前を本家に"
            "戻したことで実行順序が本家と完全一致し、この失敗は解消します"
            "（「正規URLを直接開く」/ Open canonical URLs も、英語名順では"
            "問題なく適用されます）。",
            "- **この方針は今後も維持します。** 本家が新しいパッチを追加した"
            "場合も、名前は本家の英語名のまま収録し、日本語化するのは"
            "説明とアプリ内 UI だけにします。",
            "",
        ]
    if version == "1.2.0":
        lines += [
            "## v1.2.0 の変更（構成の見直し）",
            "",
            "- **構成を「機能ごとのパッチ」に戻しました。** v1.1.x ではアプリ単位の"
            "統合パッチ（傘パッチ）として表示していましたが、その方式では、"
            "内包する機能パッチが1つでも失敗すると残り全部が適用されませんでした。"
            "v1.2.0 からは本家のパッチを個別に収録する方式に戻し、失敗しても"
            "そのパッチだけの問題で済み、Morphe で個別に外すこともできます。",
            "- **X 側のパッチ名と説明が日本語になりました。** これまでは Piko 設定 UI の"
            "文字列だけが日本語で、Morphe の一覧のパッチ名・説明は英語でした。"
            "X 側も Twitch 側と同じく、翻訳済みソースのコピーを保持する方式に"
            "統一したため、一覧の名前と説明（全52件）も日本語になっています。",
            "- **v1.1.x の統合パッチに含まれなかった4機能が、通常のパッチとして"
            "戻りました。** NewX の「クローン」「Twitterブランディングに戻す」"
            "「HLS音声レンディションのログ」と、Twitch の「再生の診断」です。"
            "いずれも本家の初期状態（任意選択・初期値オフ）のまま、個別に選べます。",
            "- **既知の問題: 「正規URLを直接開く」（本家 CanonicalUrls）は、"
            "X 12.39.0-prod.01 では本家側の都合で失敗します。** 本家が 12.39.0-prod.01 対応を"
            "宣言した変更は対応バージョンの追加のみで、この機能の照合は"
            "12.39.0-alpha.03 まででしか検証されていません。v1.2.0 の方式では"
            "このパッチだけが失敗するので、12.39.0-prod.01 では Morphe で"
            "このパッチを外して適用してください（他のパッチはそのまま使えます）。"
            "本家に修正が入れば、日次同期で取り込んで新しい版を出します。",
            "",
        ]
    if version == "1.8.1":
        lines += [
            "## v1.8.1 の変更（KakaoTalk 本家 v1.6.0 を取り込みました）",
            "",
            "- **KakaoTalk パッチを本家 revanced-patches v1.6.0 に更新しました。**"
            "新パッチ3件（Show who hid messages or removed members／"
            "Open chat member memo／Disable SSL pinning）を追加し、"
            "対応 KakaoTalk は 26.10.1 になりました。",
            "- ゴーストモードに既読を付けないオプション群が追加され、"
            "設定 UI の日本語訳も新規36件を追加しています。",
            "- **ビルド基盤の Morphe Patcher を 2.6.0 に引き上げました。**"
            "このバンドルの適用には Morphe Patcher 2.6.0 以上が必要です。",
            "- X、Twitch のパッチに変更はありません。",
            "",
        ]
    if version == "1.8.0":
        lines += [
            "## v1.8.0 の変更（LINE パッチの収録を終了しました）",
            "",
            "- **LINE パッチ（全39件）の収録を終了しました。** 本家"
            " andrewliang25/morphe-patches が v4.0.0 で設定画面"
            "「Andrew's Patch Setting」の公式日本語訳を提供し始めたため、"
            "日本語化を目的とした収録の役割を終えたことによるものです。",
            "- LINE のパッチが必要な方は、本家 andrewliang25/morphe-patches を"
            " Morphe のパッチソースとして直接追加してください"
            "（設定画面は公式の日本語表示になります）。",
            "- X、Twitch、KakaoTalk のパッチに変更はありません。",
            "",
        ]
    lines += [
        "## 日本語化",
        "",
        f"- Piko 設定 UI の日本語訳 {summary.get('ja_overlay_strings')} 件"
        "（X 側ソースコピー内の日本語リソース）",
        f"- Lurk 設定 UI・トースト・ラベルの日本語訳 {summary.get('lurk_ja_strings')} 件"
        "（`lurk/strings/ja.json`）",
        "- パッチの説明（Morphe の一覧）は全アプリとも日本語。"
        "パッチ名は本家の英語名のままです（パッチャーが名前順に実行する"
        "ため、実行順序を本家と一致させる恒久ルール）。"
        "設定キーやブランド名、内部エラー・ログも英語のまま",
        "",
        "## ビルド情報",
        "",
        f"- Piko (crimera/piko x-lite) ベース: {metadata.get('piko_commit')}",
        f"- Lurk (jordanwoodson/lurk-morphe-patches) ベース: "
        f"{metadata.get('lurk_tag')} ({metadata.get('lurk_commit')})",
    ]
    if metadata.get('kakao_base_version'):
        lines.append(
            f"- KakaoTalk (AmpleReVanced/revanced-patches) ベース: "
            f"v{metadata.get('kakao_base_version')}"
        )
    lines += [
        f"- Patcher-Version: {summary.get('manifest', {}).get('Patcher-Version')}",
        "",
        "Morphe への追加: https://morphe.software/add-source?github=Ayufa/ayufa-patches-jp",
        "",
    ]
    Path(args.out).write_text("\n".join(lines), encoding="utf-8")
    print(f"release notes written: {args.out}")


if __name__ == "__main__":
    main()
