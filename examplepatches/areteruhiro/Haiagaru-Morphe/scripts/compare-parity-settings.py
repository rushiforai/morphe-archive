"""Compare settings view trees captured by audit-parity-runtime.py."""
import collections
import argparse
import json
from pathlib import Path


def catalog(version):
    path = Path("build", f"parity-runtime-{version}-settings-catalog.json")
    record = json.loads(path.read_text(encoding="utf-8"))[0]
    if record["status"] != "passed":
        raise RuntimeError(f"{version}: settings capture failed")
    return record["result"]["catalog"]


def classification(category, row):
    label = row.get("label", "")
    if category == "ADVANCED_controls" and row.get("items") == ["変更しない", "30s", "60s", "120s"]:
        return "legacy_transport"
    if category == "DISPLAY_controls" and row.get("type") == "input" and not row.get("hint"):
        # The catalog does not include the adjacent label; confirm against the UI.
        return "unclassified"
    if label.startswith("HOMEの複数選択ボタンを下部に表示"):
        return "requested_version_exception"
    if label.startswith("191の") or label.startswith("191用の"):
        return "legacy_transport"
    if "191用の画像判定修正が必要" in label or label == "ChMate標準のImage NGをスレ一覧の画像にも適用する":
        return "native_image_ng_prerequisite"
    if label == "フィルター・人気レスでスレ情報の取得経路を再利用":
        return "native_model_difference"
    if label.startswith(("自動スクロールの長押し", "自動リロードの新着時", "自動リロードで新着", "通知音を選択")):
        return "auto_reload_settings_to_review"
    return "unclassified"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--report", type=Path, help="Write the differences and their review status as JSON")
    parser.add_argument("--strict", action="store_true", help="Fail on gaps or unclassified differences")
    args = parser.parse_args()
    report = []
    baseline = catalog(191)
    for version in (226, 242):
        other = catalog(version)
        print(f"191 / {version}")
        for category, rows in baseline.items():
            def count(items):
                return collections.Counter(json.dumps(r, ensure_ascii=False, sort_keys=True)
                                           for r in items)
            left, right = count(rows), count(other[category])
            for sign, difference in (("191", left - right), (str(version), right - left)):
                for row, number in difference.items():
                    value = json.loads(row)
                    status = classification(category, value)
                    report.append({"comparison": [191, version], "category": category, "side": sign,
                                   "count": number, "row": value, "status": status})
                    print(category, sign, number, status, row)
    if args.report:
        args.report.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    if args.strict and any(r["status"] in ("unclassified", "auto_reload_settings_to_review") for r in report):
        raise SystemExit(1)


if __name__ == "__main__":
    main()
