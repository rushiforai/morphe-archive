"""Đối chiếu dòng mã Locket với bản lưu Git của upstream. Chỉ phục vụ rà soát thủ công."""
import argparse
import collections
import csv
import json
from pathlib import Path
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[1]


def lines(raw):
    for line in raw.decode("utf-8-sig").splitlines():
        line = line.strip()
        if len(line) >= 40 and not line.startswith(("//", "/*", "*", "import ", "package ")):
            yield line


def compare(archive):
    registry = json.loads((ROOT / "docs/provenance-registry.json").read_text("utf8"))
    history = next(a for a in registry["applications"] if a["slug"] == "locket")["historicalAttribution"]
    index = collections.defaultdict(set)
    with zipfile.ZipFile(archive) as z:
        if z.comment.decode() != history["comparisonRevision"]:
            raise ValueError("Sai mốc so sánh upstream")
        for name in z.namelist():
            if "/locket/" in name and name.endswith((".kt", ".java")):
                for line in lines(z.read(name)):
                    index[line].add(name)
    if not index:
        raise ValueError("Thiếu mã Locket upstream")
    for item in history["files"]:
        path = item["path"]
        raw = subprocess.check_output(["git", "show", item["revision"] + ":" + path], cwd=ROOT)
        yield item["revision"], path, raw, index
    for base in ("extensions/locket/src/main", "patches/src/main/kotlin/app/zaxor/patches/locket"):
        for path in sorted((ROOT / base).rglob("*")):
            if path.suffix in (".kt", ".java"):
                yield "working-tree", path.relative_to(ROOT).as_posix(), path.read_bytes(), index


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("archive", type=Path)
    args = parser.parse_args()
    with (ROOT / "engineering/locket-source-review.tsv").open("w", encoding="utf8", newline="") as f:
        out = csv.writer(f, delimiter="\t", lineterminator="\n")
        out.writerow(["revision", "path", "distinctLines", "matchingLines", "upstreamCandidates"])
        for rev, path, raw, index in compare(args.archive):
            code = set(lines(raw))
            matches = code.intersection(index)
            names = sorted({name for line in matches for name in index[line]})
            out.writerow([rev, path, len(code), len(matches), "|".join(names) or "-"])


if __name__ == "__main__":
    main()
