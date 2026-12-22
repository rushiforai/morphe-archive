"""Sàng lọc phạm vi cần đọc thủ công, không tự phân loại bản quyền."""
import argparse
from collections import Counter, defaultdict
import csv
import hashlib
import io
import json
from pathlib import Path
import zipfile
from urllib.parse import quote

from compare_locket_sources import lines

ROOT = Path(__file__).resolve().parents[1]
PINS = {
    "Nezumi-2711/morphe-patches": ["10a2e2032c0407a5118af7db40b1a570fe12828f", "8b5a37aa6c43b665c11714dd3f717542e7c5755a"],
    "RyuuseiAkira/locket-patches": ["e06358319609defb765e98fba2b85e7d6976c00c"],
    "toidicakhia/morphe-app-patches": ["d7bef8e20202db7e930a3a9f2de481f7b140a549"],
    "QWEA0/Liquid-Glass-Android": ["09006632f03cd07eb5341a27b16175eee0fcd1ab"],
    "zeldrisho/morphe-patches": ["7503e6fe0ae1147cbefa50466392f2f57f3c4a87"],
    "PATCoder97/morphe-zalo-tp75": ["27aada726a963fc931f56eafc78bc26f3f3ebaab"],
    "segfawlt/morphe-patches-zalo": ["066754009e4ef8971b6cd2d437a26b5bdcc38499"],
    "MrZen287/zensetting-patches": ["07e7ec56a8036da55f96fc87238fa1e0a8eac4f6"],
    "rustybrozen/anhpan-patches": ["6682552142777a4ebebed26b54cfab9ccd0c3dd2"],
    "mnhqngl/quang-patches": ["596c0b30ec08223b4d445ecedfc8e18e080c95a2"],
    "ElectroHeavenVN/morphe-patches": ["c30a474bc9e8aa95386844b72c221685970b2eec"],
}


def scan(cache):
    registry = json.loads((ROOT / "docs/provenance-registry.json").read_text("utf8"))
    registered = {e["path"]: e["upstreamRepos"] for e in registry["upstreamDerivedFiles"]}
    index = defaultdict(set)
    for repo, revisions in PINS.items():
        for revision in revisions:
            name = "nezumi-before-import" if revision.startswith("10a2e203") else repo.split("/")[0]
            with zipfile.ZipFile(cache / f"{name}-{revision}.zip") as archive:
                if archive.comment != revision.encode():
                    raise ValueError(f"Sai mốc Git: {name}")
                found = False
                for member in archive.namelist():
                    if not member.endswith((".kt", ".java")):
                        continue
                    found = True
                    path = member.removeprefix(repo.split("/")[1] + "-" + revision + "/")
                    for line in lines(archive.read(member)):
                        index[line].add((repo, revision, path))
                if not found:
                    raise ValueError(f"Không có tệp Java/Kotlin: {name}")
    for app in ("locket", "zalo"):
        for base in (f"extensions/{app}/src/main", f"patches/src/main/kotlin/app/zaxor/patches/{app}"):
            for path in sorted((ROOT / base).rglob("*")):
                if path.suffix not in (".kt", ".java"):
                    continue
                raw = path.read_bytes().replace(b"\r\n", b"\n")
                code = set(lines(raw))
                hits = Counter(key for line in code for key in index.get(line, ()))
                relative = path.relative_to(ROOT).as_posix()
                declared = [u.removeprefix("https://github.com/") for u in registered.get(relative, [])]
                best = sorted(hits, key=lambda k: (-hits[k], k))
                def link(key):
                    repo, revision, source = key
                    return f"https://github.com/{repo}/blob/{revision}/{quote(source)}"
                other = next((key for key in best if key[0] not in declared), None)
                yield [app, relative, hashlib.sha256(raw).hexdigest(), "|".join(declared) or "-", len(code),
                       hits[best[0]] if best else 0, link(best[0]) if best else "-",
                       hits[other] if other else 0, link(other) if other else "-"]


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("cache", type=Path)
    output = io.StringIO()
    writer = csv.writer(output, delimiter="\t", lineterminator="\n")
    writer.writerow(["app", "path", "sha256LF", "declared", "distinctLines", "bestLines", "candidate",
                     "otherLines", "otherCandidate"])
    writer.writerows(scan(parser.parse_args().cache))
    (ROOT / "engineering/source-candidates.tsv").write_bytes(output.getvalue().encode("utf8"))
