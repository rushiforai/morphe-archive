"""Lập chỉ mục các đường dẫn Locket lịch sử trong các thẻ đã phát hành."""
import argparse
import csv
import hashlib
import io
from zipfile import ZipFile
import json
import subprocess
from pathlib import Path

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--cache", type=Path, nargs="+", help="Thư mục chứa các MPP gốc")
args = parser.parse_args()
root = Path(__file__).resolve().parents[1]
apps = json.loads((root / "docs/provenance-registry.json").read_text("utf8"))["applications"]
files = next(a for a in apps if a["slug"] == "locket")["historicalAttribution"]["files"]
paths = [f["path"] for f in files]
cache = {}
dest = io.StringIO()
with (root / "engineering/locket-credits.tsv").open(encoding="utf8") as src:
    out = csv.writer(dest, delimiter="\t", lineterminator="\n")
    out.writerow(["tag", "commit", "noticeMentionsProject", "filesPresent", "filesMentioningProject",
                  "filesWithCopyrightForProject", "sourceReview", "releaseReview"])
    for row in csv.DictReader(src, delimiter="\t"):
        if row["releaseId"] == "-":
            continue
        rev = row["commit"]
        if args.cache:
            name = "patches-" + row["tag"].removeprefix("v") + ".mpp"
            package = next((d / name for d in args.cache if (d / name).is_file()), None)
            if package is None or hashlib.sha256(package.read_bytes()).hexdigest() != row["assetSha256"]:
                raise ValueError(f"Thiếu hoặc sai mã băm {name}")
            with ZipFile(package) as archive:
                key = "extensions/locket.mpe"
                if archive.namelist().count(key) != 1:
                    raise ValueError(f"Thiếu hoặc trùng MPE trong {name}")
                data = archive.read(key)
                if hashlib.sha256(data).hexdigest() != row["locketMpeSha256"]:
                    raise ValueError(f"Sai mã băm MPE trong {name}")
                for column, token in (("nameInMpe", b"toidicakhia"),
                                      ("urlInMpe", b"https://github.com/toidicakhia/morphe-app-patches")):
                    if int(row[column]) != int(token in data.lower()):
                        raise ValueError(f"Sai dấu vết {column} trong {name}")
        tree = subprocess.check_output(["git", "ls-tree", "-r", rev, "--", *paths], cwd=root)
        present, mentions, copyright_lines = [], [], []
        for entry in tree.decode().splitlines():
            meta, path = entry.split("\t")
            oid = meta.split()[2]
            if oid not in cache:
                cache[oid] = subprocess.check_output(["git", "cat-file", "blob", oid], cwd=root).lower()
            raw = cache[oid]
            name = Path(path).name
            present.append(name)
            if b"toidicakhia" in raw:
                mentions.append(name)
            if any(b"copyright" in line and b"toidicakhia" in line for line in raw.splitlines()):
                copyright_lines.append(name)
        out.writerow([row["tag"], rev, int("NOTICE" in row["docs"].split("|")),
                      *("|".join(xs) or "-" for xs in (present, mentions, copyright_lines)),
                      "UNVERIFIED", "MANUAL_TEST_REQUIRED"])

(root / "engineering/locket-release-review.tsv").write_bytes(dest.getvalue().encode("utf8"))
