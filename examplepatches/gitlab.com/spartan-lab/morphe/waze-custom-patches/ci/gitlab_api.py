"""Minimal GitLab REST client for the nightly release jobs.

Releases on GitLab have no drafts and no stored asset digests, so this module
presents them in the shape the release gates already check: each release has
"tag_name", "draft", "prerelease", "published_at", "html_url" and "assets",
and each asset has "name", "state", "digest" and "browser_download_url".
Asset bytes live in the project's generic package registry; a release links
to them only after every upload has been verified, which is what made a GitHub
draft safe to expose.

Two instances are involved: the self-hosted GitLab that runs the pipeline
(primary(), configured from the CI environment) and the gitlab.com mirror
(mirror(), configured from MIRROR_* variables). The module-level functions act
on the primary.
"""
import base64
import json
import os
import re
import time
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.parse import quote
from urllib.request import Request, urlopen

RELEASE_PACKAGE = "waze-release"
USER_AGENT = "waze-custom-patches-ci"
TRANSIENT = {429, 500, 502, 503, 504}


class Instance:
    def __init__(self, api_url, public_api_url, project, auth, project_url):
        self.api_url = api_url.rstrip("/")
        self.public_api_url = public_api_url.rstrip("/")
        self.project = quote(str(project), safe="")
        self.auth = auth
        self.project_url = project_url.rstrip("/")

    def request(self, path, method="GET", data=None, raw=False, retries=3):
        """Call /projects/:id<path>. Transient failures retry; 4xx errors raise HTTPError."""
        url = f"{self.api_url}/projects/{self.project}{path}"
        body = None if data is None else json.dumps(data).encode()
        headers = {**self.auth, "Accept": "application/json", "User-Agent": USER_AGENT}
        if body is not None:
            headers["Content-Type"] = "application/json"
        for attempt in range(1, retries + 1):
            try:
                with urlopen(Request(url, data=body, method=method, headers=headers), timeout=120) as response:
                    payload = response.read()
                    links = response.headers.get("Link", "")
                if raw:
                    return payload
                result = json.loads(payload) if payload else None
                return (result, links) if method == "GET" and isinstance(result, list) else result
            except HTTPError as error:
                if error.code not in TRANSIENT or attempt == retries:
                    raise
            except (URLError, TimeoutError, ConnectionError):
                if attempt == retries:
                    raise
            time.sleep(2 ** attempt)

    def paginate(self, path):
        page = 1
        separator = "&" if "?" in path else "?"
        while True:
            batch, links = self.request(f"{path}{separator}per_page=100&page={page}")
            yield from batch
            if 'rel="next"' not in links:
                return
            page += 1

    def package_url(self, package, version, name, public=False):
        base = self.public_api_url if public else self.api_url
        return f"{base}/projects/{self.project}/packages/generic/{package}/{quote(version, safe='')}/{quote(name, safe='')}"

    def package_files(self, package, version):
        """Newest file per name for one generic package version: {name: {"sha256", "size"}}."""
        found = {}
        for item in self.paginate(f"/packages?package_type=generic&package_name={quote(package)}"):
            if item["name"] != package or item["version"] != version:
                continue
            for entry in self.paginate(f"/packages/{item['id']}/package_files"):
                previous = found.get(entry["file_name"])
                if previous is None or entry["id"] > previous["id"]:
                    found[entry["file_name"]] = {"id": entry["id"], "sha256": entry.get("file_sha256"),
                                                 "size": entry["size"]}
        return found

    def upload(self, package, version, path):
        """PUT one file into the generic package registry and return its stored SHA-256."""
        path = Path(path)
        size = path.stat().st_size
        for attempt in range(1, 4):
            try:
                with path.open("rb") as source:
                    request_ = Request(self.package_url(package, version, path.name) + "?select=package_file",
                                       data=source, method="PUT",
                                       headers={**self.auth, "Content-Length": str(size), "User-Agent": USER_AGENT,
                                                "Content-Type": "application/octet-stream"})
                    with urlopen(request_, timeout=900) as response:
                        return json.load(response)["file_sha256"]
            except HTTPError as error:
                if error.code not in TRANSIENT or attempt == 3:
                    raise
            except (URLError, TimeoutError, ConnectionError):
                if attempt == 3:
                    raise
            time.sleep(2 ** attempt)

    def normalise(self, release, digests=None):
        tag = release["tag_name"]
        assets = []
        for link in release.get("assets", {}).get("links", []):
            stored = (digests or {}).get(link["name"])
            assets.append({"name": link["name"], "id": link["id"],
                           "state": "uploaded" if stored and stored.get("sha256") else "missing",
                           "digest": "sha256:" + stored["sha256"] if stored and stored.get("sha256") else None,
                           "browser_download_url": link["url"], "url": link["url"]})
        return {"tag_name": tag, "name": release.get("name"), "description": release.get("description") or "",
                "commit": (release.get("commit") or {}).get("id"),
                # A future released_at is GitLab's "upcoming release", the nearest thing to a draft.
                "draft": bool(release.get("upcoming_release")), "prerelease": False,
                "published_at": release.get("released_at"),
                "html_url": release.get("_links", {}).get("self") or f"{self.project_url}/-/releases/{quote(tag, safe='')}",
                "assets": assets}

    def releases(self):
        return [self.normalise(release) for release in self.paginate("/releases?order_by=released_at&sort=desc")]

    def release(self, tag):
        """One release, with each asset's digest taken from this instance's package registry."""
        try:
            data = self.request(f"/releases/{quote(tag, safe='')}")
        except HTTPError as error:
            if error.code == 404:
                return None
            raise
        return self.normalise(data, self.package_files(RELEASE_PACKAGE, tag))

    def download(self, asset):
        """Bytes of a release asset that lives in this project's package registry."""
        match = re.search(r"/packages/generic/([^/]+)/([^/]+)/([^/?#]+)$", asset["url"])
        if not match or not asset["url"].startswith(self.public_api_url + "/projects/"):
            raise ValueError(f"Release asset is not in this project's package registry: {asset['name']}")
        url = f"{self.api_url}/projects/{self.project}/packages/generic/{match[1]}/{match[2]}/{match[3]}"
        with urlopen(Request(url, headers={**self.auth, "User-Agent": USER_AGENT}), timeout=300) as response:
            return response.read()

    def create_release(self, tag, ref, title, notes, links, released_at=None):
        data = {"tag_name": tag, "ref": ref, "name": title, "description": notes, "assets": {"links": links}}
        if released_at:
            data["released_at"] = released_at
        return self.request("/releases", "POST", data)

    def add_link(self, tag, link):
        return self.request(f"/releases/{quote(tag, safe='')}/assets/links", "POST", link)

    def file_at(self, branch, path):
        """(text, last_commit_id) for a file on a branch, or ("", None) if it does not exist."""
        try:
            meta = self.request(f"/repository/files/{quote(path, safe='')}?ref={quote(branch, safe='')}")
        except HTTPError as error:
            if error.code == 404:
                return "", None
            raise
        return base64.b64decode(meta["content"]).decode(), meta["last_commit_id"]

    def commit(self, branch, message, files):
        """Commit {path: (text, last_commit_id)}; GitLab rejects it if any file moved meanwhile."""
        actions = []
        for path, (text, last_commit_id) in files.items():
            action = {"action": "update" if last_commit_id else "create", "file_path": path, "content": text}
            if last_commit_id:
                action["last_commit_id"] = last_commit_id
            actions.append(action)
        return self.request("/repository/commits", "POST", {"branch": branch, "commit_message": message,
                                                             "actions": actions})


def primary():
    # GITLAB_API_URL is the LAN address on the self-hosted instance: uploads
    # through Cloudflare stop at 100 MB. Public links still use CI_API_V4_URL.
    token = os.environ.get("WAZE_CI_TOKEN") or os.environ.get("GITLAB_TOKEN")
    auth = {"PRIVATE-TOKEN": token} if token else {"JOB-TOKEN": os.environ["CI_JOB_TOKEN"]}
    public = os.environ["CI_API_V4_URL"]
    return Instance(os.environ.get("GITLAB_API_URL") or public, public, os.environ["CI_PROJECT_ID"], auth,
                    os.environ.get("CI_PROJECT_URL", ""))


def mirror():
    """The gitlab.com copy. It receives git refs from the push mirror; releases are added here."""
    api = os.environ.get("MIRROR_API_URL", "https://gitlab.com/api/v4")
    project = os.environ.get("MIRROR_PROJECT") or os.environ["CI_PROJECT_PATH"]
    web = api.rsplit("/api/", 1)[0]
    return Instance(api, api, project, {"PRIVATE-TOKEN": os.environ["MIRROR_TOKEN"]}, f"{web}/{project}")


# Module-level helpers act on the self-hosted instance.
def releases():
    return primary().releases()


def release(tag):
    return primary().release(tag)


def package_files(package, version):
    return primary().package_files(package, version)


def package_url(package, version, name, public=False):
    return primary().package_url(package, version, name, public)


def upload(package, version, path):
    return primary().upload(package, version, path)


def download(asset):
    return primary().download(asset)


def create_release(tag, ref, title, notes, links):
    return primary().create_release(tag, ref, title, notes, links)


def file_at(branch, path):
    return primary().file_at(branch, path)


def commit(branch, message, files):
    return primary().commit(branch, message, files)
