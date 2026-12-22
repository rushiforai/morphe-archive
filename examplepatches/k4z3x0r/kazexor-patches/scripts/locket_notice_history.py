"""Đối chiếu NOTICE và vị trí ghi công Locket trong từng cây mã đã phát hành."""
import argparse
import csv
import io
import json
import re
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "engineering"
TARGET = DATA / "locket-notice-history.tsv"
PINS = (
    ("a7308337aebbad53b70b13a27d61db529e434d58", "d7bef8e20202db7e930a3a9f2de481f7b140a549"),
    ("2c28e4fa54dd8df24e840990ef5a2adf3e2fd33e", "e06358319609defb765e98fba2b85e7d6976c00c"),
)
NAME = re.compile(rb"toidicakhia|ryuuseiakira", re.I)


def normalized(data):
    return b" ".join(data.split())


def reference(repos):
    pairs = set()
    for repo, revisions in zip(repos, PINS, strict=True):
        for rev in revisions:
            def read(path):
                return normalized(subprocess.check_output(["git", "-C", repo, "show", f"{rev}:{path}"]))
            notice = read("NOTICE")
            end = b"product or project name."
            pairs.add((read("LICENSE"), notice[:notice.index(end) + len(end)]))
    if len(pairs) != 1:
        raise ValueError("Văn bản tham chiếu không đồng nhất")
    return pairs.pop()


def rows(name):
    with (DATA / name).open(encoding="utf8") as src:
        return list(csv.DictReader(src, delimiter="\t"))


def inspect(read, license_text, clause):
    dest = io.StringIO()
    writer = csv.writer(dest, delimiter="\t", lineterminator="\n")
    writer.writerow(["tag", "commit", "sameLicense", "sameMorpheClause", "bothNamesInNotice",
                     "fileCount", "headerNames", "bodyNames", "modifiedBy", "headerUrl",
                     "headerDate", "headerCopyright", "headerSPDX"])
    apps = json.loads((ROOT / "docs/provenance-registry.json").read_text("utf8"))["applications"]
    app = next(a for a in apps if a["slug"] == "locket")
    paths = [item["path"] for item in app["historicalAttribution"]["files"]]
    sources = rows("release-source-inventory.tsv")
    expected = {r["tag"]: r for r in rows("locket-release-review.tsv")}
    if len(sources) != len(expected) or {r["tag"] for r in sources} != set(expected):
        raise ValueError("Danh sách thẻ không khớp")
    for row in sources:
        tag, rev = row["tag"], row["commit"]
        notice = normalized(read(rev + ":NOTICE"))
        license_match = normalized(read(rev + ":LICENSE")) == license_text
        both = all(name in notice.lower() for name in (b"toidicakhia", b"ryuuseiakira"))
        files, headers, bodies = set(), [], []
        counts = [0] * 5
        for path in paths:
            data = read(rev + ":" + path, optional=True)
            if data is None:
                continue
            name = Path(path).name
            files.add(name)
            head, body = re.split(rb"(?m)^\s*package\s+", data.lower(), maxsplit=1)
            if NAME.search(head):
                headers.append(name)
            if NAME.search(body):
                bodies.append(name)
            for index, pattern in enumerate((rb"modified by https://github\.com/k4z3x0r/kazexor-patches",
                                             rb"github\.com/(toidicakhia|ryuuseiakira)/",
                                             rb"20\d\d[-/.]\d{1,2}[-/.]\d{1,2}", rb"copyright",
                                             rb"spdx-license-identifier")):
                counts[index] += int(bool(re.search(pattern, head)))
        prior = expected[tag]
        if rev != prior["commit"] or files != set(prior["filesPresent"].split("|")) - {"-"}:
            raise ValueError(f"Cây nguồn không khớp tại {tag}")
        writer.writerow([tag, rev, int(license_match), int(clause in notice), int(both), len(files),
                         "|".join(headers) or "-", "|".join(bodies) or "-", *counts])
    return dest.getvalue().encode("utf8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("toidicakhia", type=Path)
    parser.add_argument("ryuuseiakira", type=Path)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    refs = reference((args.toidicakhia, args.ryuuseiakira))
    with subprocess.Popen(["git", "cat-file", "--batch"], cwd=ROOT,
                          stdin=subprocess.PIPE, stdout=subprocess.PIPE) as proc:
        def read(spec, optional=False):
            proc.stdin.write(spec.encode() + b"\n")
            proc.stdin.flush()
            meta = proc.stdout.readline().split()
            if optional and meta[-1:] == [b"missing"]:
                return None
            if len(meta) != 3 or meta[1] != b"blob":
                raise ValueError(spec)
            data = proc.stdout.read(int(meta[2]))
            if proc.stdout.read(1) != b"\n":
                raise ValueError(spec)
            return data
        result = inspect(read, *refs)
        proc.stdin.close()
        if proc.wait():
            raise RuntimeError("git cat-file")
    if args.check:
        if TARGET.read_bytes().replace(b"\r\n", b"\n") != result:
            raise SystemExit("Kết quả khác bảng đã lưu")
    else:
        TARGET.write_bytes(result)
    print(f"{TARGET.name}: {len(result.splitlines()) - 1}")


if __name__ == "__main__":
    main()
