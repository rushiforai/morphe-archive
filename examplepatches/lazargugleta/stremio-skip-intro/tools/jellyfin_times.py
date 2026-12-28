"""Copy published Jellyfin segments to a local Stremio timing file. Read only."""
import argparse
import getpass
import http.client
import json
import os
from pathlib import Path
from urllib.parse import urlencode, urlsplit


def client(server, token):
    url = urlsplit(server)
    if url.username or url.password or url.query or url.fragment or not url.hostname:
        raise ValueError("Use the server base URL without credentials, query or fragment.")
    if url.scheme == "https":
        connection = http.client.HTTPSConnection
    elif url.scheme == "http" and url.hostname in ("localhost", "127.0.0.1", "::1"):
        connection = http.client.HTTPConnection
    else:
        raise ValueError("Use HTTPS or a loopback connection to Jellyfin.")
    if not token or any(c in token for c in '"\r\n'):
        raise ValueError("Invalid Jellyfin token.")
    auth = 'MediaBrowser Client="Skip Intro", Device="Local export", DeviceId="skip-intro-export", Version="1", Token="' + token + '"'
    conn = connection(url.hostname, url.port, timeout=30)

    def get(path, **params):
        target = url.path.rstrip("/") + "/" + path
        if params:
            target += "?" + urlencode(params)
        conn.request("GET", target, headers={"Authorization": auth, "Accept": "application/json"})
        response = conn.getresponse()
        if response.status != 200:
            raise ValueError(f"Jellyfin returned HTTP {response.status} for {path.split('/')[0]}.")
        return json.load(response)

    return get


def items(get, kinds):
    start = 0
    while True:
        page = get("Items", recursive="true", includeItemTypes=kinds, fields="ProviderIds",
                   enableImages="false", startIndex=start, limit=200)
        rows = page["Items"]
        yield from rows
        start += len(rows)
        if not rows or start >= page["TotalRecordCount"]:
            break


def provider(item):
    ids = item.get("ProviderIds") or {}
    imdb = ids.get("Imdb", "")
    if imdb.startswith("tt") and imdb[2:].isdigit():
        return imdb
    if ids.get("Tmdb", "").isdigit():
        return "tmdb:" + ids["Tmdb"]


def normalize_segments(rows, runtime):
    types = {"Intro", "Outro", "Recap", "Commercial", "Preview"}
    segments = []
    ends = {}
    for row in sorted(rows, key=lambda r: r["StartTicks"]):
        kind = row["Type"]
        start = row["StartTicks"] / 1e7
        end = min(runtime, row["EndTicks"] / 1e7)
        if kind in types and start >= ends.get(kind, 0) and end - start >= 3:
            segments.append(dict(type=kind.lower(), start=start, end=end))
            ends[kind] = end
    return segments


def export(get):
    shows = {show["Id"]: provider(show) for show in items(get, "Series")}
    for item in items(get, "Episode,Movie"):
        runtime = (item.get("RunTimeTicks") or 0) / 1e7
        if runtime <= 0:
            continue
        if item["Type"] == "Episode":
            show = shows.get(item.get("SeriesId"))
            if not show or item.get("IndexNumber") is None or item.get("ParentIndexNumber") is None:
                continue
            video = f"{show}:{item['ParentIndexNumber']}:{item['IndexNumber']}"
        else:
            video = provider(item)
        if not video:
            continue
        data = get("MediaSegments/" + item["Id"])["Items"]
        segments = normalize_segments(data, runtime)
        if segments:
            yield dict(id=video, duration=runtime, segments=segments)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("server", help="HTTPS base URL or http://127.0.0.1:8096")
    parser.add_argument("-o", "--output", type=Path, default=Path("jellyfin-times.json"))
    args = parser.parse_args()
    try:
        token = os.environ.get("JELLYFIN_TOKEN") or getpass.getpass("Jellyfin token: ")
        records = list(export(client(args.server, token)))
        if not records:
            parser.error("No matched items with segments. Check the library scan and provider IDs.")
        with args.output.open("x", encoding="utf-8") as file:
            json.dump(records, file, separators=(",", ":"))
        print(f"Saved {len(records)} videos in {args.output}. Import this file in Skip settings.")
    except (OSError, ValueError, KeyError, http.client.HTTPException) as exc:
        parser.error(str(exc))


if __name__ == "__main__":
    main()
