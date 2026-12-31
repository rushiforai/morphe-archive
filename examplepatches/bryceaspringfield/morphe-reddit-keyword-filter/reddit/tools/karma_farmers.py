#!/usr/bin/env python3
import argparse
import concurrent.futures
import gzip
import json
import sys
import time
import urllib.parse
import urllib.request

STALE_DAYS = 5
ALERT_WEEKDAY = 0
API = "https://arctic-shift.photon-reddit.com/api/posts/search"
AGENT = "reddit-keyword-filter-list/1.0 (+https://github.com/bryceaspringfield/morphe)"
PREFIX = "Overview for "


def fetch(after, before=None):
    params = {"subreddit": "BotBouncer", "after": after, "sort": "asc", "limit": "auto",
              "fields": "title,link_flair_text,created_utc"}
    if before:
        params["before"] = before
    query = urllib.parse.urlencode(params)
    last = None
    for attempt in range(30):
        try:
            request = urllib.request.Request(API + "?" + query, headers={"User-Agent": AGENT})
            with urllib.request.urlopen(request, timeout=120) as answer:
                data = json.load(answer)
            if data.get("error"):
                raise RuntimeError(data["error"])
            return data.get("data") or []
        except Exception as ex:
            last = ex
            wait = min(60, 10 * (attempt + 1))
            print(f"retry after {wait} s: {ex}", flush=True)
            time.sleep(wait)
    raise ArchiveDown(f"the archive did not answer: {last}")


class ArchiveDown(RuntimeError):
    pass


def read_range(after, before, label):
    names, pages, last_seen = set(), 0, after
    while True:
        posts = fetch(after, before)
        if not posts:
            break
        pages += 1
        for post in posts:
            title = post.get("title") or ""
            if title.startswith(PREFIX) and (post.get("link_flair_text") or "").lower() == "banned":
                names.add(title[len(PREFIX):].strip().lower())
        last = max(int(p["created_utc"]) for p in posts)
        if last <= after:
            break
        after = last_seen = last
        if pages % 50 == 0:
            print(f"{label}: {pages} pages, {len(names)} names, at {time.strftime('%Y-%m-%d %H:%M', time.gmtime(after))} UTC", flush=True)
        time.sleep(1)
    return names, last_seen


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("out")
    parser.add_argument("--previous")
    parser.add_argument("--days", type=int, default=365)
    parser.add_argument("--workers", type=int, default=1)
    args = parser.parse_args()

    names, after = set(), int(time.time()) - args.days * 86400
    if args.previous:
        with gzip.open(args.previous, "rt") as f:
            first = f.readline().split()
            if first[:2] == ["#", "after"]:
                after = int(first[2])
            names.update(line.strip() for line in f if line.strip())
    start, now = len(names), int(time.time())
    edges = [after + (now - after) * i // args.workers for i in range(args.workers)] + [None]
    try:
        with concurrent.futures.ThreadPoolExecutor(args.workers) as pool:
            results = list(pool.map(lambda i: read_range(edges[i], edges[i + 1], f"range {i + 1}"), range(args.workers)))
    except ArchiveDown as ex:
        age = (now - after) / 86400
        print(f"::warning::{ex}; the list stays as it was, {age:.1f} days behind")
        sys.exit(1 if age >= STALE_DAYS and time.gmtime().tm_wday == ALERT_WEEKDAY else 0)
    for found, _ in results:
        names |= found
    resume = max(after, results[-1][1])
    with gzip.open(args.out, "wt") as f:
        f.write(f"# after {resume}\n")
        f.writelines(n + "\n" for n in sorted(names))
    print(f"{len(names)} names ({len(names) - start} new)")


if __name__ == "__main__":
    main()
