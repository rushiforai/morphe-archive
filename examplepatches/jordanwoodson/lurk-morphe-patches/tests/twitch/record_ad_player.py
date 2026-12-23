"""Records a public live channel for bin/test-twitch-ad-player: its stream at two sizes, its picture-by-picture
stream and the ads Twitch put at the start of a new session, as segments with their times. Signed out, a few dozen
requests, nothing about the user. SECONDS is how much of the stream itself every track gets: ads don't count, and the
probe's longest scenario needs about 90. Usage: python3 -I record_ad_player.py OUT_DIR [SECONDS]"""
import json
import pathlib
import re
import sys
import threading
import time
import urllib.parse
import urllib.request
import uuid

CLIENT_ID = "kd1unb4b3q4t58fwlpcbzcbnm76a8fp"
AGENT = "Dalvik/2.1.0 (Linux; U; Android 16)"


def http(url, body=None):
    headers = {"User-Agent": AGENT}
    if body is not None:
        headers.update({"Client-ID": CLIENT_ID, "Content-Type": "application/json"})
        body = json.dumps(body).encode()
    with urllib.request.urlopen(urllib.request.Request(url, data=body, headers=headers), timeout=10) as answer:
        return answer.read()


def gql(query, variables=None):
    return json.loads(http("https://gql.twitch.tv/gql", {"query": query, "variables": variables or {}}))["data"]


def renditions(channel, player):
    """A new session's renditions: height to playlist URL."""
    token = gql("query($c: String!, $p: PlaybackAccessTokenParams!) { streamPlaybackAccessToken(channelName: $c, "
                "params: $p) { signature value } }",
                {"c": channel, "p": {"platform": "android", "playerType": player}})["streamPlaybackAccessToken"]
    master = http("https://usher.ttvnw.net/api/channel/hls/%s.m3u8?" % channel + urllib.parse.urlencode({
        "token": token["value"], "sig": token["signature"], "player_backend": "Core", "allow_source": "true",
        "fast_bread": "true", "play_session_id": uuid.uuid4().hex, "transcode_mode": "cbr_v1"})).decode()
    found = {}
    for info, url in re.findall(r"#EXT-X-STREAM-INF:([^\n]*)\n(\S+)", master):
        size = re.search(r"RESOLUTION=\d+x(\d+)", info)
        if size and "avc1" in info:
            found.setdefault(int(size.group(1)), (info, url))
    return found


def segments(playlist):
    """Every listed segment: its start time, length, title, initialization section and URL."""
    found, tags, init = [], [], None
    for line in playlist.splitlines():
        if line.startswith("#EXT-X-MAP"):
            init = re.search(r'URI="([^"]*)"', line).group(1)
        elif line.startswith("#"):
            tags.append(line)
        elif line:
            info = next(tag for tag in tags if tag.startswith("#EXTINF"))
            length, _, title = info[8:].partition(",")
            time_tag = next(tag for tag in tags if tag.startswith("#EXT-X-PROGRAM-DATE-TIME"))
            found.append({"time": time_tag.split(":", 1)[1], "length": float(length), "title": title, "init": init,
                          "url": line, "cues": [tag for tag in tags if tag.startswith("#EXT-X-DATERANGE")]})
            tags = []
    return found


def candidates():
    """Top channels whose new session starts with ads the probe can use: name, sizes and playlist URLs."""
    channels = [edge["node"]["broadcaster"]["login"] for edge in gql(
        "query { streams(first: 30) { edges { node { broadcaster { login } } } } }")["streams"]["edges"]
        if edge["node"].get("broadcaster")]
    for channel in channels:
        try:
            sizes = renditions(channel, "mobile_player")
            small = renditions(channel, "picture-by-picture")
            low = min((size for size in sizes if size >= 160), default=None)
            high = next((size for size in sorted(sizes) if size >= 480), None)
            backup = max(small, default=None)
            if not low or not high or not backup or low >= high:
                continue
            urls = {"main": sizes[high][1], "low": sizes[low][1], "backup": small[backup][1]}
            first = segments(http(urls["main"]).decode())
            if not first or first[0]["title"] == "live" or first[0]["length"] < 1.5:
                continue  # No ads at the start: another channel shows what they look like.
            if any("#EXT-X-MAP" in http(url).decode() for url in urls.values()):
                continue  # Fragmented MP4, of which the probe's player shows no picture, with Lurk off too.
            cue = next((tag for tag in first[0]["cues"] if "twitch-stitched-ad" in tag), "")
            if float((re.search(r"DURATION=([\d.]+)", cue) or [0, 0])[1]) < 14:
                continue  # Too short for the breaks the probe plays.
        except OSError as error:
            print(channel, error)
            continue
        yield channel, {"main": high, "low": low, "backup": backup}, urls


def record(urls, seconds):
    """Every track's segments with their bodies, or None when a break of the channel's own cut into the stream."""
    seen = {name: {} for name in urls}
    end = time.time() + 2 * seconds + 60
    broken = threading.Event()

    def live(track):
        return [segment for segment in list(track.values()) if segment["title"] == "live"]

    def enough():
        """Whether every track has its seconds of the stream, from where the last of them starts."""
        if not all(live(track) for track in seen.values()):
            return False
        start = max(min(segment["time"] for segment in live(track)) for track in seen.values())
        return all(sum(s["length"] for s in live(track) if s["time"] >= start) >= seconds for track in seen.values())

    def poll(name):
        track = seen[name]
        while not broken.is_set() and not enough():
            if time.time() > end:
                broken.set()
            try:
                for segment in segments(http(urls[name]).decode()):
                    if segment["time"] in track:
                        continue
                    if segment["title"] != "live" and live(track):
                        broken.set()
                        break
                    # At once: Twitch deletes a segment soon after it left the playlist.
                    track[segment["time"]] = {**segment, "body": http(segment["url"])}
            except OSError as error:
                print(name, error)
            time.sleep(1)

    threads = [threading.Thread(target=poll, args=(name,)) for name in urls]
    for thread in threads:
        thread.start()
    for thread in threads:
        thread.join()
    return None if broken.is_set() else seen


def main():
    out = pathlib.Path(sys.argv[1])
    out.mkdir(parents=True, exist_ok=True)
    seconds = int(sys.argv[2]) if len(sys.argv) > 2 else 100
    for channel, sizes, urls in candidates():
        print("recording", channel, "for", seconds, "s:", sizes, flush=True)
        seen = record(urls, seconds)
        if seen:
            break
        print("ads cut into the stream, or it was too slow: another channel", flush=True)
    else:
        raise SystemExit("None of the top channels started a new session with ads and then went on without; run this again later")
    files, manifest = 0, {"channel": channel, "sizes": sizes, "tracks": {}}
    for name, track in seen.items():
        for kind in ("ads", "live"):
            manifest["tracks"][name + "-" + kind] = listed = []
            for key in sorted(track):
                segment = track[key]
                if (segment["title"] == "live") != (kind == "live"):
                    continue
                file = "%03d.bin" % files
                files += 1
                (out / file).write_bytes(segment["body"])
                listed.append({**{field: segment[field] for field in ("time", "length", "title", "cues", "init")}, "file": file})
    (out / "manifest.json").write_text(json.dumps(manifest))
    print({name: len(track) for name, track in manifest["tracks"].items()}, files, "files")


main()
