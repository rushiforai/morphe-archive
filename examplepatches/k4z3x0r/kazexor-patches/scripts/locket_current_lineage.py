"""Đối chiếu cây 2.6.2 đã nhập với lịch sử Locket trước lần viết lại."""
import argparse
import csv
import difflib
import io
import json
import re
import subprocess
from collections import defaultdict
from pathlib import Path

from locket_normalized_matches import PATHS, ROOT, SNAPSHOTS, git

BASE = "ca4077e65d509c2c41ef38a82f0c00c0990e3aad"
BEFORE = "717b29236e0f70c3a203f7ac9ff4efd3efd23888"
IMPORT = "efc20d2cc676d002cdfe096ace9eda07d65f0579"
OUTPUT = ROOT / "engineering/locket-current-lineage.tsv"


def lines(data):
    for number, line in enumerate(data.decode("utf-8-sig").splitlines(), 1):
        text = line.strip()
        if len(text) >= 12 and not text.startswith(("//", "/*", "*", "package ", "import ", "@Override")):
            yield number, re.sub(r"\s+", " ", text)


def pairs(rows):
    for index in range(len(rows) - 1):
        yield index, (rows[index][1], rows[index + 1][1])


def scan(repo, ref, current):
    paths = {}
    for row in git(repo, "rev-list", "--objects", ref, "--", "extensions", "patches").decode().splitlines():
        sha, _, path = row.partition(" ")
        if "/src/main/" in path and "/locket/" in path and path.endswith((".java", ".kt")):
            paths[sha] = path
    if not paths or git(repo, "rev-parse", "--is-shallow-repository").strip() != b"false":
        raise ValueError(f"Thiếu lịch sử tại {ref}")
    wanted = {pair for rows in current.values() for _, pair in pairs(rows)}
    index = defaultdict(list)
    raw = subprocess.check_output(["git", "-C", str(repo), "cat-file", "--batch"],
                                  input="".join(h + "\n" for h in sorted(paths)).encode())
    stream = io.BytesIO(raw)
    for sha in sorted(paths):
        actual, kind, size = stream.readline().split()
        if actual.decode() != sha or kind != b"blob":
            raise ValueError(sha)
        candidate = list(lines(stream.read(int(size))))
        if stream.read(1) != b"\n":
            raise ValueError(sha)
        for j, pair in pairs(candidate):
            if pair in wanted:
                index[pair].append((sha, candidate, j))
    for path, rows in current.items():
        best = (0, 0, "", "", 0)
        for i, pair in pairs(rows):
            for sha, other, j in index[pair]:
                n = 2
                while i + n < len(rows) and j + n < len(other) and rows[i + n][1] == other[j + n][1]:
                    n += 1
                if n > best[0]:
                    best = (n, rows[i][0], paths[sha], sha, other[j][0])
        yield path, ref, len(paths), *best


def verify_lookup(repo):
    registry = json.loads((ROOT / "docs/provenance-registry.json").read_text("utf8"))
    entry, = [e for e in registry["upstreamDerivedFiles"] if e["path"].endswith("/LocketPatchFeature.java")]
    ref, path = entry["upstreamRevision"], entry["path"]
    source = ref + ":" + entry["upstreamPath"]
    if git(repo, "rev-parse", source).decode().strip() != entry["upstreamBlob"]:
        raise ValueError(source)
    upstream = git(repo, "show", source).decode().splitlines()
    imported = git(ROOT, "show", IMPORT + ":" + path).decode().splitlines()
    matches = difflib.SequenceMatcher(None, upstream, imported, autojunk=False).get_matching_blocks()
    print("matched/upstream/import:", sum(m.size for m in matches), len(upstream), len(imported))
    start = upstream.index("    private static final Map<String, LocketPatchFeature> BY_ID;")
    end = upstream.index("    }", start) + 1
    lookup = "\n".join(upstream[start:end])
    for rev in (IMPORT, BEFORE, "7fc19aeb239cb7d7224d3ad7b6d86c1eec8a5e11", BASE):
        text = git(ROOT, "show", rev + ":" + path).decode()
        if lookup not in text or "return id == null ? null : BY_ID.get(id);" not in text:
            raise ValueError(rev)
    current = (ROOT / path).read_text("utf8")
    if lookup not in current or "return id == null ? null : BY_ID.get(id);" not in current:
        raise ValueError(path)
    if git(repo, "show", ref + ":LICENSE") != git(ROOT, "show", BASE + ":LICENSE"):
        raise ValueError("LICENSE")
    if git(repo, "show", ref + ":NOTICE").decode().strip() not in (ROOT / "NOTICE").read_text("utf8"):
        raise ValueError("NOTICE")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for name in SNAPSHOTS:
        parser.add_argument(name, type=Path)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    verify_lookup(args.RyuuseiAkira)
    current = {p: list(lines(git(ROOT, "show", BASE + ":" + p)))
               for p in git(ROOT, "ls-tree", "-r", "--name-only", BASE, "--", *PATHS).decode().splitlines()
               if p.endswith((".java", ".kt"))}
    out = io.StringIO()
    writer = csv.writer(out, delimiter="\t", lineterminator="\n")
    writer.writerow(["source", "path", "reference", "blobs", "run", "line", "candidate", "blob", "sourceLine"])
    for name, ref in {**SNAPSHOTS, "KazeXor": BEFORE}.items():
        for row in scan(getattr(args, name, ROOT), ref, current):
            writer.writerow([name, *row])
    if args.check:
        if OUTPUT.read_text("utf8") != out.getvalue():
            raise SystemExit("Bảng đối chiếu không khớp")
    else:
        OUTPUT.write_text(out.getvalue(), encoding="utf8", newline="\n")


if __name__ == "__main__":
    main()
