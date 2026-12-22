"""Đối chiếu bản phát hành công khai, thẻ Git, mã nguồn và thông báo trong MPP."""
import argparse
import csv
import hashlib
import io
import json
from pathlib import Path
import subprocess
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
REPO = "k4z3x0r/kazexor-patches"
BUILD = ("gradlew", "gradle/wrapper/gradle-wrapper.jar", "gradle/wrapper/gradle-wrapper.properties",
         "settings.gradle.kts", "build.gradle.kts", "patches/build.gradle.kts", "gradle/libs.versions.toml")


def run(*args):
    return subprocess.check_output(args, cwd=ROOT).decode("utf8")


def review(cache):
    pages = json.loads(run("gh", "api", "--paginate", "--slurp", f"repos/{REPO}/releases?per_page=100"))
    releases = {item["tag_name"]: item for page in pages for item in page if not item["draft"]}
    remote = dict()
    for line in run("git", "ls-remote", "--tags", f"https://github.com/{REPO}.git").splitlines():
        sha, ref = line.split()
        remote[ref.removeprefix("refs/tags/")] = sha
    with (ROOT / "engineering/locket-credits.tsv").open(encoding="utf8") as src:
        rows = list(csv.DictReader(src, delimiter="\t"))
    expected = {r["tag"] for r in rows if r["releaseId"] != "-"}
    if set(releases) != expected:
        raise ValueError(f"Cần cập nhật sổ phát hành: {sorted(set(releases) ^ expected)}")
    for r in rows:
        tag, rev = r["tag"], r["commit"]
        if remote.get(tag + "^{}", remote.get(tag)) != rev:
            raise ValueError(f"Thẻ từ xa khác sổ kiểm kê: {tag}")
        if tag not in expected:
            continue
        release = releases[tag]
        assets = [a for a in release["assets"] if a["name"].endswith(".mpp")]
        if str(release["id"]) != r["releaseId"] or len(assets) != 1:
            raise ValueError(f"Thay đổi bản phát hành: {tag}")
        asset = assets[0]
        name = f"patches-{tag.removeprefix('v')}.mpp"
        if asset["name"] != name or asset["digest"] != "sha256:" + r["assetSha256"]:
            raise ValueError(f"Tên hoặc mã băm trên GitHub đã đổi: {tag}")
        path = next((p / name for p in cache if (p / name).is_file()), None)
        if path is None or hashlib.sha256(path.read_bytes()).hexdigest() != r["assetSha256"]:
            raise ValueError(f"Thiếu hoặc sai tệp cục bộ: {tag}")
        with ZipFile(path) as bundle:
            notices = sorted(n for n in bundle.namelist() if not n.endswith("/") and
                             Path(n).name.lower().startswith(("license", "notice", "third_party_notices", "copying")))
        tree = set(run("git", "ls-tree", "-r", "--name-only", rev, "--", *BUILD,
                       "LICENSE", "NOTICE", "THIRD_PARTY_NOTICES.md").splitlines())
        body = release["body"] or ""
        yield [tag, rev, f"https://github.com/{REPO}/tree/{rev}", r["assetSha256"],
               int("LICENSE" in tree), int("NOTICE" in tree), int("THIRD_PARTY_NOTICES.md" in tree),
               "|".join(p for p in BUILD if p not in tree) or "-", "|".join(notices) or "-",
               int(f"/tree/{rev}" in body), int("toidicakhia" in body and "RyuuseiAkira" in body)]


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--cache", type=Path, nargs="+", required=True)
    dest = io.StringIO()
    out = csv.writer(dest, delimiter="\t", lineterminator="\n")
    out.writerow(["tag", "commit", "sourceTree", "mppSha256", "license", "notice", "thirdParty",
                  "missingBuildInputs", "noticeEntries", "sourceTreeInNotes", "bothNamesInNotes"])
    out.writerows(review(parser.parse_args().cache))
    (ROOT / "engineering/release-source-inventory.tsv").write_bytes(dest.getvalue().encode("utf8"))
