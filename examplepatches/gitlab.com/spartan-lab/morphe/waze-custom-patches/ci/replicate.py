"""Copy a verified release to the gitlab.com mirror.

The push mirror already carries commits and tags; GitLab never mirrors
releases or packages. This recreates the release there with the small files
(the Morphe bundle and the metadata, about 2 MB) uploaded to gitlab.com's own
package registry, so a Morphe source on gitlab.com works without the
self-hosted server. The two large packages (patched APK and original split
package, about 260 MB together) stay linked to the self-hosted server to keep
gitlab.com storage small.

Idempotent: a release that is already complete on the mirror is left alone,
and an incomplete one (interrupted run) is finished.
"""
import hashlib
import os
import re
import tempfile
from pathlib import Path

import gitlab_api

LARGE = re.compile(r"waze-.+-(original|patched)-arm64\.apkm?$")


def plan_links(release, mirror):
    """(name, url) for every asset: small ones on the mirror, large ones on the primary."""
    links = []
    for asset in release["assets"]:
        if LARGE.fullmatch(asset["name"]):
            links.append((asset["name"], asset["browser_download_url"], False))
        else:
            links.append((asset["name"], mirror.package_url(gitlab_api.RELEASE_PACKAGE, release["tag_name"],
                                                            asset["name"], public=True), True))
    return links


def link_type(name):
    return "package" if name.endswith((".apk", ".apkm", ".mpp")) else "other"


def main():
    tag = os.environ["RELEASE_TAG"]
    primary, mirror = gitlab_api.primary(), gitlab_api.mirror()
    release = primary.release(tag)
    if release is None:
        raise ValueError(f"Release {tag} does not exist on the primary")
    if not release["assets"] or any(a["state"] != "uploaded" for a in release["assets"]):
        raise ValueError("Primary release is incomplete; refusing to replicate it")
    if not any(a["name"].endswith(".mpp") for a in release["assets"]):
        raise ValueError("Primary release has no Morphe bundle")

    stored = mirror.package_files(gitlab_api.RELEASE_PACKAGE, tag)
    links = plan_links(release, mirror)
    with tempfile.TemporaryDirectory() as directory:
        for asset in release["assets"]:
            if LARGE.fullmatch(asset["name"]):
                continue
            digest = asset["digest"].removeprefix("sha256:")
            if stored.get(asset["name"], {}).get("sha256") == digest:
                print(f"Already on the mirror: {asset['name']}", flush=True)
                continue
            data = primary.download(asset)
            if hashlib.sha256(data).hexdigest() != digest:
                raise ValueError(f"Primary download does not match its digest: {asset['name']}")
            path = Path(directory) / asset["name"]
            path.write_bytes(data)
            print(f"Uploading {asset['name']} ({len(data):,} bytes) to the mirror", flush=True)
            if mirror.upload(gitlab_api.RELEASE_PACKAGE, tag, path) != digest:
                raise ValueError(f"Mirror package checksum mismatch: {asset['name']}")

    existing = mirror.release(tag)
    wanted = [{"name": name, "url": url, "direct_asset_path": "/" + name, "link_type": link_type(name)}
              for name, url, _ in links]
    if existing is None:
        if not release["commit"]:
            raise ValueError("Primary release has no commit")
        # Creates the tag on gitlab.com if the push mirror has not carried it yet;
        # the mirror later pushes the same tag at the same commit, a no-op.
        mirror.create_release(tag, release["commit"], release["name"], release["description"], wanted,
                              released_at=release["published_at"])
        print(f"Created {tag} on the mirror")
    else:
        present = {asset["name"]: asset["url"] for asset in existing["assets"]}
        for link in wanted:
            if link["name"] not in present:
                mirror.add_link(tag, link)
                print(f"Linked {link['name']} on the mirror")
            elif present[link["name"]] != link["url"]:
                raise ValueError(f"Mirror release links {link['name']} somewhere else: {present[link['name']]}")
        print(f"{tag} is complete on the mirror")

    final = mirror.release(tag)
    names = {asset["name"] for asset in release["assets"]}
    if {asset["name"] for asset in final["assets"]} != names:
        raise ValueError("Mirror release does not list the same files as the primary")
    for asset in final["assets"]:
        if not LARGE.fullmatch(asset["name"]) and asset["state"] != "uploaded":
            raise ValueError(f"Mirror is missing {asset['name']}")
    print(f"Mirror release: {final['html_url']}")


if __name__ == "__main__":
    main()
