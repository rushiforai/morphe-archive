"""Đối chiếu 11 tệp trong nhóm thiếu ghi công với các mốc lưu trong sổ nguồn gốc."""
import csv
import io
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]
BUILD_FILES = ("gradlew", "settings.gradle.kts", "patches/build.gradle.kts")


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT).decode("utf8")


def body(text):
    text = text.replace("\r\n", "\n")
    return text[text.index("package "):].strip()


def main():
    registry = json.loads((ROOT / "docs/provenance-registry.json").read_text("utf8"))
    app = next(a for a in registry["applications"] if a["slug"] == "locket")
    paths = {a["path"]: body(git("show", a["revision"] + ":" + a["path"]))
             for a in app["historicalAttribution"]["files"]}
    output = io.StringIO()
    out = csv.writer(output, delimiter="\t", lineterminator="\n")
    out.writerow(["tag", "commit", "sourceURL", "referenceMatches", "otherFiles",
                  "notice", "license", "buildFiles"])
    cache = {}
    with (ROOT / "engineering/locket-release-review.tsv").open(encoding="utf8") as src:
        for row in csv.DictReader(src, delimiter="\t"):
            if (row["filesPresent"] == "-" or row["noticeMentionsProject"] != "0"
                    or row["filesMentioningProject"] != "-"):
                continue
            rev = row["commit"]
            if git("rev-list", "-n", "1", "refs/tags/" + row["tag"]).strip() != rev:
                raise ValueError(row["tag"])
            listing = git("ls-tree", "-r", rev, "--", *paths, "NOTICE", "LICENSE", *BUILD_FILES)
            tree = {}
            for entry in listing.splitlines():
                meta, path = entry.split("\t")
                tree[path] = meta.split()[2]
            different = []
            for path, ref in paths.items():
                oid = tree[path]
                if oid not in cache:
                    cache[oid] = body(git("cat-file", "blob", oid))
                if cache[oid] != ref:
                    different.append(Path(path).name)
            out.writerow([row["tag"], rev, registry["repository"] + "/tree/" + rev,
                          len(paths) - len(different), "|".join(different) or "-",
                          tree.get("NOTICE", "-"), tree.get("LICENSE", "-"),
                          sum(p in tree for p in BUILD_FILES)])
    (ROOT / "engineering/locket-priority.tsv").write_bytes(output.getvalue().encode("utf8"))


if __name__ == "__main__":
    main()
