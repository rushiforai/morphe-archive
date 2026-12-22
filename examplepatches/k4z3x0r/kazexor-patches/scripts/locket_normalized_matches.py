"""Đối chiếu toàn tệp theo mốc commit. Chỉ dùng để ưu tiên rà soát thủ công."""
import argparse
import csv
import hashlib
import io
import subprocess
import zipfile
from collections import defaultdict
from functools import lru_cache
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SNAPSHOTS = {
    "toidicakhia": "d7bef8e20202db7e930a3a9f2de481f7b140a549",
    "RyuuseiAkira": "e06358319609defb765e98fba2b85e7d6976c00c",
}
PATHS = ("extensions/locket/src/main", "patches/src/main/kotlin/app/zaxor/patches/locket")
OUTPUT = ROOT / "engineering/locket-normalized-matches.tsv"


def git(repo, *args):
    return subprocess.check_output(["git", "-C", str(repo), *args])


def fingerprint(data):
    lines = [line.strip() for line in data.decode("utf-8-sig").splitlines()]
    lines = [s for s in lines if s and not s.startswith(("package ", "import ", "//"))]
    return len(lines), hashlib.sha256("\n".join(lines).encode()).hexdigest()


@lru_cache(maxsize=80)
def upstream(repo, revision):
    matches = defaultdict(list)
    with zipfile.ZipFile(io.BytesIO(git(repo, "archive", "--format=zip", revision))) as archive:
        for name in archive.namelist():
            if "/locket/" in name and "/src/main/" in name and name.endswith((".java", ".kt")):
                matches[fingerprint(archive.read(name))].append(name)
    if not matches:
        raise ValueError(f"Thiếu nguồn Locket tại {revision}")
    return matches


def history(repo, tip):
    log = git(repo, "log", "--first-parent", "--format=%ct %H", tip)
    return sorted(((int(t), sha) for t, sha in (line.split() for line in log.decode().splitlines())),
                  reverse=True)


def compare(repos):
    with (ROOT / "engineering/locket-release-review.tsv").open(encoding="utf8") as src:
        releases = list(csv.DictReader(src, delimiter="\t"))
    if len({r["tag"] for r in releases}) != len(releases):
        raise ValueError("Trùng thẻ")
    timelines = {key: history(repos[key], tip) for key, tip in SNAPSHOTS.items()}
    times = dict(line.split() for line in git(ROOT, "log", "--all", "--format=%H %ct").decode().splitlines())
    matches = defaultdict(list)
    blobs = {}
    count = 0
    for row in releases:
        commit = row["commit"]
        stamp = int(times[commit])
        refs = {k: next(sha for t, sha in timeline if t <= stamp) for k, timeline in timelines.items()}
        tree = git(ROOT, "ls-tree", "-r", commit, *PATHS).decode().splitlines()
        if not tree:
            raise ValueError(f"Thiếu cây nguồn tại {commit}")
        for entry in tree:
            meta, path = entry.split("\t", 1)
            if not path.endswith((".java", ".kt")):
                continue
            count += 1
            blob = meta.split()[-1]
            if blob not in blobs:
                blobs[blob] = fingerprint(git(ROOT, "cat-file", "blob", blob))
            key = blobs[blob]
            if key[0] < 20:
                continue
            for author, ref in refs.items():
                for candidate in upstream(repos[author], ref).get(key, ()):
                    matches[path, author, ref, candidate, *key].append(row["tag"])
    print(f"releases={len(releases)} files={count} pairs={sum(map(len, matches.values()))}")
    return matches


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for name in SNAPSHOTS:
        parser.add_argument(name, type=Path)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    matches = compare(vars(args))
    output = io.StringIO()
    writer = csv.writer(output, delimiter="\t", lineterminator="\n")
    writer.writerow(["path", "upstream", "reference", "candidate", "lines", "normalizedSHA256", "tags"])
    for key, tags in sorted(matches.items()):
        writer.writerow([*key, ",".join(tags)])
    if args.check:
        if OUTPUT.read_text(encoding="utf8") != output.getvalue():
            raise SystemExit("Sai khác bảng đối chiếu")
    else:
        OUTPUT.write_text(output.getvalue(), encoding="utf8", newline="\n")


if __name__ == "__main__":
    main()
