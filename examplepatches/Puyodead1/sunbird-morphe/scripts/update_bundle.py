import json
import os
import urllib.request
from pathlib import Path

REPO = "sunbird-tools/morphe-patches"
API_URL = f"https://api.github.com/repos/{REPO}/releases/latest"
OUTPUT = Path(__file__).resolve().parent.parent / "patches-bundle.json"


def main():
    headers = {
        "Accept": "application/vnd.github+json",
        "User-Agent": "morphe-bundle-sync"
    }

    if token := os.getenv("GH_TOKEN"):
        headers["Authorization"] = f"Bearer {token}"

    request = urllib.request.Request(API_URL, headers=headers)

    with urllib.request.urlopen(request, timeout=30) as response:
        release = json.load(response)

    assets = {
        asset["name"]: asset["browser_download_url"]
        for asset in release["assets"]
    }

    mpp_name = next(
        (name for name in assets if name.endswith(".mpp")),
        None
    )

    if not mpp_name:
        raise RuntimeError("No .mpp asset found in the latest release.")

    version = release["tag_name"].removeprefix("v")

    bundle = {
        "created_at": release["published_at"].removesuffix("Z"),
        "description": release["body"] or f"Release {version}",
        "download_url": assets[mpp_name],
        "signature_download_url": assets.get(f"{mpp_name}.asc", ""),
        "version": version
    }

    OUTPUT.write_text(
        json.dumps(bundle, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8"
    )

    print(f"Generated bundle for version {version}")


if __name__ == "__main__":
    main()