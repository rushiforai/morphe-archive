import hashlib
import io
import sys
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import gitlab_api
import replicate

TAG = "waze-5.25.0.0-1030800-patches-1.19"
FILES = {"waze-5.25.0.0-original-arm64.apkm": b"original", "waze-5.25.0.0-patched-arm64.apk": b"patched",
         "waze-theme-selector-1.19.1030800.mpp": b"bundle", "SHA256SUMS.txt": b"sums",
         "build-info.json": b"{}", "patch-report.json": b"{}", "native-profile.json": b"{}"}
PRIMARY = "https://primary.example/api/v4"
MIRROR = "https://gitlab.com/api/v4"


def digest(data):
    return "sha256:" + hashlib.sha256(data).hexdigest()


class FakeInstance(gitlab_api.Instance):
    """Package registry and releases held in memory."""

    def __init__(self, api, project_url):
        super().__init__(api, api, "7", {}, project_url)
        self.packages, self.releases_, self.created, self.linked = {}, {}, [], []

    def package_files(self, package, version):
        return {name: {"sha256": hashlib.sha256(data).hexdigest()} for name, data in self.packages.items()}

    def upload(self, package, version, path):
        self.packages[Path(path).name] = Path(path).read_bytes()
        return hashlib.sha256(self.packages[Path(path).name]).hexdigest()

    def download(self, asset):
        return self.packages[asset["name"]]

    def release(self, tag):
        data = self.releases_.get(tag)
        return None if data is None else self.normalise(data, self.package_files(None, tag))

    def create_release(self, tag, ref, title, notes, links, released_at=None):
        self.created.append((tag, ref, title, released_at))
        self.releases_[tag] = {"tag_name": tag, "name": title, "description": notes, "released_at": released_at,
                               "commit": {"id": ref}, "assets": {"links": [{**l, "id": i} for i, l in enumerate(links)]}}

    def add_link(self, tag, link):
        self.linked.append(link["name"])
        self.releases_[tag]["assets"]["links"].append({**link, "id": 99})


def primary_with_release():
    primary = FakeInstance(PRIMARY, "https://primary.example/group/repo")
    primary.packages = dict(FILES)
    primary.releases_[TAG] = {"tag_name": TAG, "name": "Waze 5.25.0.0 - Morphe patches", "description": "notes",
                              "released_at": "2026-12-02T00:20:00.000Z", "commit": {"id": "abc123"},
                              "assets": {"links": [{"id": i, "name": n, "url": primary.package_url("waze-release", TAG, n, True)}
                                                   for i, n in enumerate(FILES)]}}
    return primary


class ReplicateTests(unittest.TestCase):
    def run_replicate(self, primary, mirror):
        with patch.dict(replicate.os.environ, RELEASE_TAG=TAG), patch.object(gitlab_api, "primary", return_value=primary), \
                patch.object(gitlab_api, "mirror", return_value=mirror), patch("sys.stdout", new_callable=io.StringIO):
            replicate.main()

    def test_copies_small_files_and_links_large_ones_back(self):
        primary, mirror = primary_with_release(), FakeInstance(MIRROR, "https://gitlab.com/group/repo")
        self.run_replicate(primary, mirror)
        self.assertEqual(set(mirror.packages), {n for n in FILES if not replicate.LARGE.fullmatch(n)})
        links = {l["name"]: l["url"] for l in mirror.releases_[TAG]["assets"]["links"]}
        self.assertEqual(set(links), set(FILES))
        self.assertTrue(links["waze-5.25.0.0-patched-arm64.apk"].startswith(PRIMARY))
        self.assertTrue(links["waze-theme-selector-1.19.1030800.mpp"].startswith(MIRROR))
        self.assertEqual(mirror.created, [(TAG, "abc123", "Waze 5.25.0.0 - Morphe patches", "2026-12-02T00:20:00.000Z")])

    def test_second_run_changes_nothing(self):
        primary, mirror = primary_with_release(), FakeInstance(MIRROR, "https://gitlab.com/group/repo")
        self.run_replicate(primary, mirror)
        with patch.object(mirror, "upload") as upload:
            self.run_replicate(primary, mirror)
        upload.assert_not_called()
        self.assertEqual(len(mirror.created), 1)
        self.assertEqual(mirror.linked, [])

    def test_finishes_an_interrupted_release(self):
        primary, mirror = primary_with_release(), FakeInstance(MIRROR, "https://gitlab.com/group/repo")
        self.run_replicate(primary, mirror)
        mirror.releases_[TAG]["assets"]["links"] = [l for l in mirror.releases_[TAG]["assets"]["links"]
                                                    if l["name"] != "SHA256SUMS.txt"]
        self.run_replicate(primary, mirror)
        self.assertEqual(mirror.linked, ["SHA256SUMS.txt"])

    def test_refuses_incomplete_or_corrupted_primary(self):
        primary, mirror = primary_with_release(), FakeInstance(MIRROR, "https://gitlab.com/group/repo")
        del primary.packages["SHA256SUMS.txt"]
        with self.assertRaisesRegex(ValueError, "incomplete"):
            self.run_replicate(primary, mirror)
        primary = primary_with_release()
        primary.download = lambda asset: b"tampered"
        with self.assertRaisesRegex(ValueError, "does not match"):
            self.run_replicate(primary, mirror)
        self.assertEqual(mirror.created, [])


if __name__ == "__main__":
    unittest.main()
