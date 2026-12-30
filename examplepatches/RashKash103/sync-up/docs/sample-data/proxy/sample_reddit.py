"""Answers Sync as Reddit would, from the sample world, and never reaches the internet.

    uv run --with mitmproxy --with pillow --with pyyaml mitmdump -p 8080 \
        -s docs/sample-data/proxy/sample_reddit.py \
        --set connection_strategy=lazy --set upstream_cert=false

The world is docs/sample-data/world/world.yml: invented subreddits, users, posts, and comments.
Every request is answered here: what the world covers, with JSON shaped as Reddit's, and
everything else with a 404 that is logged, so a screen that asks for something new says so.
`connection_strategy=lazy` and `upstream_cert=false` keep mitmproxy from opening a connection to
the real host, even to copy its certificate.

Pictures are drawn rather than stored: an address such as
`https://i.redd.it/sample-mountains-11-1600x1200.png` names a scene, a seed, and a size, and the
same address always draws the same picture.
"""

from __future__ import annotations

import html
import io
import json
import logging
import random
import re
import subprocess
import asyncio
import os
import time
from pathlib import Path

import yaml
from mitmproxy import http
from PIL import Image, ImageDraw, ImageFilter

WORLD = Path(__file__).resolve().parents[1] / "world" / "world.yml"
#: Every request nothing here answered, one per line, for a capture run to report.
UNANSWERED = Path(__file__).resolve().parents[1] / "build" / "unanswered.log"

#: Touched on every request, so capture.py can tell when Sync has stopped asking for things: a
#: screen still loading is still asking, and a shot taken then shows a spinner or a blank.
ASKED = Path(__file__).resolve().parents[1] / "build" / "last-request"
NOW = time.time()


def world() -> dict:
    return yaml.safe_load(WORLD.read_text(encoding="utf-8"))


# Pictures ------------------------------------------------------------------------------------

def picture_url(spec: dict, width: int = 1600, height: int = 1200,
                host: str = "i.redd.it", kind: str = "png") -> str:
    return f"https://{host}/sample-{spec['scene']}-{spec['seed']}-{width}x{height}.{kind}"


def _sky(draw: ImageDraw.ImageDraw, w: int, h: int, top: tuple, bottom: tuple) -> None:
    for y in range(h):
        t = y / max(h - 1, 1)
        draw.line([(0, y), (w, y)], fill=tuple(int(a + (b - a) * t) for a, b in zip(top, bottom)))


#: Real photos, in the public domain or under CC0, one folder per scene: see media/CREDITS.md.
MEDIA = Path(__file__).resolve().parents[1] / "media"


def photo(scene: str, seed: int, w: int, h: int) -> Image.Image | None:
    """The scene's photo the seed picks, cropped to fill w by h, or nothing where the scene has
    no photos."""
    photos = sorted((MEDIA / scene).glob("*.jpg"))
    clip = MEDIA / "video" / f"{scene}.mp4"
    if not photos and clip.is_file():
        # A video's own picture is a frame from its clip, a second in.
        frame = DRAWN / f"frame-{scene}.jpg"
        if not frame.is_file():
            frame.parent.mkdir(parents=True, exist_ok=True)
            subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-ss", "1", "-i", str(clip),
                            "-frames:v", "1", "-q:v", "3", str(frame)], check=True)
        photos = [frame]
    if not photos:
        return None
    image = Image.open(photos[seed % len(photos)]).convert("RGB")
    scale = max(w / image.width, h / image.height)
    image = image.resize((max(w, round(image.width * scale)), max(h, round(image.height * scale))),
                         Image.LANCZOS)
    left, top = (image.width - w) // 2, (image.height - h) // 2
    return image.crop((left, top, left + w, top + h))


def draw_sketch(seed: int, w: int, h: int) -> bytes:
    """A line drawing in dark ink on a transparent background, as a PNG keeping its alpha: a
    small house on a hill, with a sun and a tree."""
    image = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(image)
    ink = (28, 28, 32, 255)
    line = max(3, w // 160)
    d.arc([-w * .2, h * .62, w * 1.2, h * 1.4], 200, 340, fill=ink, width=line)
    x, y, s = w * .38, h * .44, min(w, h) * .22
    d.rectangle([x, y, x + s, y + s * .8], outline=ink, width=line)
    d.line([(x - s * .1, y), (x + s / 2, y - s * .55), (x + s * 1.1, y)], fill=ink, width=line)
    d.rectangle([x + s * .4, y + s * .4, x + s * .6, y + s * .8], outline=ink, width=line)
    d.ellipse([w * .74, h * .12, w * .84, h * .12 + w * .1], outline=ink, width=line)
    tx = w * .2
    d.line([(tx, h * .66), (tx, h * .48)], fill=ink, width=line)
    d.ellipse([tx - w * .06, h * .32, tx + w * .06, h * .5], outline=ink, width=line)
    out = io.BytesIO()
    image.save(out, "PNG", optimize=True)
    return out.getvalue()


def draw_scene(scene: str, seed: int, w: int, h: int) -> bytes:
    if scene == "sketch":
        return draw_sketch(seed, w, h)
    # A scene of PNGs is pictures with see-through parts, served whole and as PNGs so the
    # transparency survives: fitted inside the size asked for, never cropped.
    drawings = sorted((MEDIA / scene).glob("*.png"))
    if drawings:
        drawing = Image.open(drawings[seed % len(drawings)]).convert("RGBA")
        drawing.thumbnail((w, h), Image.LANCZOS)
        out = io.BytesIO()
        drawing.save(out, "PNG")
        return out.getvalue()
    real = photo(scene, seed, w, h)
    if real is not None:
        out = io.BytesIO()
        real.save(out, "JPEG", quality=86)
        return out.getvalue()
    rng = random.Random(seed * 7919 + hash(scene) % 1000)
    image = Image.new("RGB", (w, h))
    d = ImageDraw.Draw(image)
    if scene == "mountains":
        _sky(d, w, h, (rng.randint(40, 90), rng.randint(70, 120), 170), (250, 190, 140))
        d.ellipse([w * .62, h * .18, w * .72, h * .18 + w * .1], fill=(255, 236, 190))
        for layer, shade in enumerate([(70, 80, 110), (50, 62, 88), (34, 44, 62)]):
            base = h * (.55 + layer * .13)
            points = [(0, h)]
            x = 0
            while x < w:
                points.append((x, base - rng.uniform(.05, .3) * h * (1 - layer * .2)))
                x += rng.uniform(.08, .2) * w
            points += [(w, base), (w, h)]
            d.polygon(points, fill=shade)
    elif scene == "bread":
        _sky(d, w, h, (92, 64, 44), (58, 38, 26))
        cx, cy, r = w / 2, h * .55, min(w, h) * .34
        d.ellipse([cx - r * 1.2, cy - r * .8, cx + r * 1.2, cy + r * .8], fill=(196, 132, 68))
        d.ellipse([cx - r * 1.05, cy - r * .7, cx + r * 1.05, cy + r * .62], fill=(222, 166, 96))
        for _ in range(4):
            x = cx + rng.uniform(-.6, .6) * r
            d.arc([x - r * .5, cy - r * .6, x + r * .5, cy + r * .2], 200, 340,
                  fill=(245, 214, 160), width=max(4, int(r * .05)))
    elif scene == "garden":
        _sky(d, w, h, (170, 210, 235), (235, 245, 220))
        d.rectangle([0, h * .7, w, h], fill=(110, 78, 52))
        for _ in range(9):
            x = rng.uniform(.05, .95) * w
            top = h * rng.uniform(.25, .55)
            d.line([(x, h * .7), (x, top)], fill=(70, 120, 50), width=max(3, w // 160))
            for _ in range(5):
                lx, ly = x + rng.uniform(-.06, .06) * w, rng.uniform(top, h * .68)
                d.ellipse([lx - w * .03, ly - h * .02, lx + w * .03, ly + h * .02],
                          fill=(rng.randint(60, 110), rng.randint(140, 190), 60))
            if rng.random() < .6:
                d.ellipse([x - w * .025, top - w * .025, x + w * .025, top + w * .025],
                          fill=(220, rng.randint(40, 90), 50))
    else:  # circuit
        _sky(d, w, h, (16, 72, 58), (10, 44, 36))
        for _ in range(40):
            x, y = rng.uniform(0, w), rng.uniform(0, h)
            x2 = x + rng.choice([-1, 1]) * rng.uniform(.05, .25) * w
            d.line([(x, y), (x2, y)], fill=(200, 170, 80), width=max(2, w // 300))
            d.line([(x2, y), (x2, y + rng.uniform(-.2, .2) * h)], fill=(200, 170, 80),
                   width=max(2, w // 300))
        for _ in range(6):
            x, y = rng.uniform(.1, .8) * w, rng.uniform(.1, .8) * h
            d.rectangle([x, y, x + w * .12, y + h * .1], fill=(28, 28, 32))
    image = image.filter(ImageFilter.GaussianBlur(radius=max(1, w // 800)))
    out = io.BytesIO()
    image.save(out, "PNG", optimize=True)
    return out.getvalue()


def draw_gif(scene: str, seed: int, w: int, h: int) -> bytes:
    """A short animated picture: the scene's photo slowly zooming in and out again."""
    still = Image.open(io.BytesIO(draw_scene(scene, seed, w, h))).convert("RGB")
    frames = []
    # Few frames and one small palette, so a photo's GIF stays near a megabyte.
    for i in list(range(5)) + list(range(3, 0, -1)):
        zoom = 1 + 0.12 * i / 4
        cw, ch = round(w / zoom), round(h / zoom)
        left, top = (w - cw) // 2, (h - ch) // 2
        frames.append(still.crop((left, top, left + cw, top + ch)).resize((w, h)))
    palette = frames[0].quantize(colors=96)
    frames = [frame.quantize(palette=palette, dither=Image.Dither.NONE) for frame in frames]
    out = io.BytesIO()
    frames[0].save(out, "GIF", save_all=True, append_images=frames[1:], duration=160, loop=0)
    return out.getvalue()


_drawn: dict[str, bytes] = {}
#: Pictures already drawn, kept between runs: drawing a large one takes long enough that an app
#: measuring it with a short timeout gives up before the first answer arrives.
DRAWN = Path(__file__).resolve().parents[1] / "build" / "pictures"


def serve_picture(flow: http.HTTPFlow) -> bool:
    # A mirror's own address for a picture carries it escaped, with %2F for each slash.
    path = flow.request.path.replace("%2F", "/").replace("%2f", "/")
    match = re.search(r"/sample-([a-z]+)-(\d+)-(\d+)x(\d+)\.(png|gif)", path)
    if not match:
        return False
    key = match.group(0)
    kind = match.group(5)
    if match.group(1) == "gone":
        # A picture Reddit has deleted: a 404 with a small PNG, as i.redd.it answers.
        flow.response = http.Response.make(404, draw_sketch(0, 32, 32),
                                           {"Content-Type": "image/png"})
        return True
    kept = DRAWN / key.lstrip("/")
    if key not in _drawn and kept.is_file():
        _drawn[key] = kept.read_bytes()
    if key not in _drawn:
        scene, seed, w, h = match.group(1), int(match.group(2)), int(match.group(3)), int(
            match.group(4))
        draw = draw_gif if kind == "gif" else draw_scene
        _drawn[key] = draw(scene, seed, min(w, 2400), min(h, 2400))
        kept.parent.mkdir(parents=True, exist_ok=True)
        kept.write_bytes(_drawn[key])
    # A photo is served as a JPEG whatever the address ends in, as Reddit's previews are.
    served = "image/jpeg" if _drawn[key][:2] == b"\xff\xd8" else f"image/{kind}"
    flow.response = http.Response.make(200, _drawn[key], {"Content-Type": served,
                                                          "Cache-Control": "max-age=86400"})
    return True


def serve_avatar(flow: http.HTTPFlow, color: str) -> bool:
    image = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    d = ImageDraw.Draw(image)
    d.ellipse([0, 0, 255, 255], fill=color)
    d.ellipse([88, 60, 168, 140], fill="white")
    d.ellipse([56, 150, 200, 280], fill="white")
    out = io.BytesIO()
    image.save(out, "PNG")
    flow.response = http.Response.make(200, out.getvalue(), {"Content-Type": "image/png"})
    return True


# Reddit's shapes ----------------------------------------------------------------------------

def created(hours: float) -> float:
    return float(int(NOW - hours * 3600))


def subreddit_data(name: str, sub: dict) -> dict:
    return {
        "display_name": name, "display_name_prefixed": f"r/{name}", "name": f"t5_{name.lower()}",
        "id": name.lower(), "title": sub["title"], "public_description": sub["description"],
        "description": sub["description"], "subscribers": sub["subscribers"],
        "active_user_count": None, "accounts_active": None, "over18": False,
        "subreddit_type": "public", "url": f"/r/{name}/", "created_utc": created(24 * 2000),
        "key_color": sub["color"], "primary_color": sub["color"], "banner_background_color": sub["color"],
        "icon_img": picture_url(sub["icon"], 256, 256, "styles.redditmedia.com"),
        "community_icon": picture_url(sub["icon"], 256, 256, "styles.redditmedia.com"),
        "banner_img": picture_url(sub["banner"], 1600, 400, "styles.redditmedia.com"),
        "banner_background_image": picture_url(sub["banner"], 1600, 400, "styles.redditmedia.com"),
        "mobile_banner_image": picture_url(sub["banner"], 1600, 400, "styles.redditmedia.com"),
        "user_is_subscriber": False, "user_is_moderator": False, "user_has_favorited": False,
        "suggested_comment_sort": None, "lang": "en", "wiki_enabled": False,
        "submission_type": "any", "allow_images": True, "allow_videos": True,
        "spoilers_enabled": True, "link_flair_enabled": True, "user_flair_enabled_in_sr": False,
    }


def post_data(post: dict, worlds: dict) -> dict:
    sub = post["subreddit"]
    pid = post["id"]
    permalink = f"/r/{sub}/comments/{pid}/{re.sub(r'[^a-z0-9]+', '_', post['title'].lower())[:40].strip('_')}/"
    data = {
        "id": pid, "name": f"t3_{pid}", "title": post["title"], "author": post["author"],
        "author_fullname": f"t2_{post['author']}", "subreddit": sub,
        "subreddit_name_prefixed": f"r/{sub}", "subreddit_id": f"t5_{sub.lower()}",
        "subreddit_type": "public", "subreddit_subscribers": worlds["subreddits"][sub]["subscribers"],
        "score": post["score"], "ups": post["score"], "downs": 0, "upvote_ratio": 0.97,
        "num_comments": count_comments(post.get("comments", [])), "created_utc": created(post["hours"]),
        "created": created(post["hours"]), "permalink": permalink, "edited": False,
        "over_18": False, "spoiler": False, "stickied": False, "locked": False, "archived": False,
        "hidden": False, "saved": False, "clicked": False, "visited": False, "likes": None,
        "is_video": False, "is_gallery": False, "is_self": False, "is_original_content": False,
        "is_meta": False, "is_crosspostable": True, "pinned": False, "quarantine": False,
        "distinguished": None, "gilded": 0, "total_awards_received": 0, "all_awardings": [],
        "awarders": [], "media": None, "secure_media": None, "media_embed": {},
        "secure_media_embed": {}, "selftext": "", "selftext_html": None,
        "link_flair_text": post.get("flair"), "link_flair_type": "text",
        "link_flair_richtext": [], "link_flair_background_color": "",
        "link_flair_text_color": "dark", "author_flair_text": None, "author_flair_richtext": [],
        "author_flair_type": "text", "author_premium": False, "num_crossposts": 0,
        "suggested_sort": post.get("suggested_sort"), "thumbnail_height": None, "thumbnail_width": None,
        "send_replies": True, "contest_mode": False, "whitelist_status": "all_ads",
    }
    if "picture" in post:
        url = picture_url(post["picture"])
        data.update({
            "url": url, "url_overridden_by_dest": url, "domain": "i.redd.it", "post_hint": "image",
            "thumbnail": picture_url(post["picture"], 140, 105),
            "thumbnail_width": 140, "thumbnail_height": 105,
            "preview": {"enabled": True, "images": [{
                "id": pid, "variants": {},
                "source": {"url": url, "width": 1600, "height": 1200},
                "resolutions": [{"url": picture_url(post["picture"], w, w * 3 // 4),
                                 "width": w, "height": w * 3 // 4} for w in (108, 216, 320, 640, 960)],
            }]},
        })
    elif "gallery" in post:
        items = post["gallery"]
        data.update({
            "url": f"https://www.reddit.com/gallery/{pid}", "domain": "reddit.com",
            "is_gallery": True, "post_hint": None,
            "thumbnail": picture_url(items[0], 140, 105), "thumbnail_width": 140,
            "thumbnail_height": 105,
            "gallery_data": {"items": [{"media_id": f"{pid}m{i}", "id": i}
                                       for i in range(len(items))]},
            "media_metadata": {f"{pid}m{i}": {
                "status": "valid", "e": "Image", "m": "image/png", "id": f"{pid}m{i}",
                "s": {"u": picture_url(item), "x": 1600, "y": 1200},
                "p": [{"u": picture_url(item, w, w * 3 // 4), "x": w, "y": w * 3 // 4}
                      for w in (108, 216, 320, 640, 960)],
            } for i, item in enumerate(items)},
        })
    elif "gif" in post:
        url = picture_url(post["gif"], 800, 600, kind="gif")
        still = picture_url(post["gif"], 800, 600)
        data.update({
            "url": url, "url_overridden_by_dest": url, "domain": "i.redd.it",
            "post_hint": "image", "thumbnail": picture_url(post["gif"], 140, 105),
            "preview": {"enabled": True, "images": [{
                "id": pid, "source": {"url": still, "width": 800, "height": 600},
                "resolutions": [], "variants": {"gif": {"source": {"url": url, "width": 800,
                                                                   "height": 600},
                                                        "resolutions": []}}}]},
        })
    elif "video" in post:
        vid = f"sample{pid}"
        still = picture_url(post["video"])
        seconds = post["video"].get("seconds", 30)
        data.update({
            "url": f"https://v.redd.it/{vid}", "url_overridden_by_dest": f"https://v.redd.it/{vid}",
            "domain": "v.redd.it", "is_video": True, "post_hint": "hosted:video",
            "thumbnail": picture_url(post["video"], 140, 105),
            "media": {"reddit_video": {
                "fallback_url": f"https://v.redd.it/{vid}/CMAF_720.mp4",
                "hls_url": f"https://v.redd.it/{vid}/HLSPlaylist.m3u8",
                "dash_url": f"https://v.redd.it/{vid}/DASHPlaylist.mpd",
                "duration": seconds, "height": 720, "width": 960, "is_gif": False,
                "has_audio": True, "transcoding_status": "completed"}},
            "preview": {"enabled": False, "images": [{
                "id": pid, "source": {"url": still, "width": 1600, "height": 1200},
                "resolutions": [], "variants": {}}]},
        })
        data["secure_media"] = data["media"]
    elif "link" in post:
        domain = re.sub(r"^https?://([^/]+).*$", r"\1", post["link"])
        data.update({"url": post["link"], "url_overridden_by_dest": post["link"],
                     "domain": domain, "post_hint": "link", "thumbnail": "default"})
        if "thumb" in post:
            # Reddit's preview of the page the link leads to, as it sends with a link post.
            source = picture_url(post["thumb"], 1200, 630)
            data.update({"thumbnail": picture_url(post["thumb"], 140, 74),
                         "thumbnail_width": 140, "thumbnail_height": 74,
                         "preview": {"enabled": False, "images": [{
                             "id": pid, "source": {"url": source, "width": 1200, "height": 630},
                             "resolutions": [{"url": picture_url(post["thumb"], w, w * 63 // 120),
                                              "width": w, "height": w * 63 // 120}
                                             for w in (108, 216, 320, 640, 960)]}]}})
    else:
        data.update({"url": f"https://www.reddit.com{permalink}", "domain": f"self.{sub}",
                     "is_self": True, "selftext": post.get("text", ""), "thumbnail": "self",
                     "post_hint": "self"})
    if "crosspost_of" in post:
        # As Reddit sends a crosspost of a gallery: the gallery's address and no pictures of
        # its own, with the original whole inside crosspost_parent_list.
        original = next(p for p in worlds["posts"] if p["id"] == post["crosspost_of"])
        parent = post_data(original, worlds)
        data.update({"url": parent["url"], "domain": parent.get("domain", "reddit.com"),
                     "thumbnail": "default", "is_gallery": False, "post_hint": None,
                     "crosspost_parent": parent["name"], "crosspost_parent_list": [parent],
                     "num_crossposts": 0, "is_self": False, "selftext": ""})
        for key in ("gallery_data", "media_metadata", "preview"):
            data.pop(key, None)
    # A post of any kind can carry words of its own, as a link post with a note under it does.
    if post.get("text") and not data.get("selftext"):
        data["selftext"] = post["text"]
    # Reddit sends the words "nsfw" and "spoiler" where the thumbnail would be, and Sync then
    # draws nothing at all; the sample world keeps the picture, so that what a patch does to
    # it can be shown.
    if post.get("nsfw"):
        data["over_18"] = True
    if post.get("spoiler"):
        data["spoiler"] = True
    if "poll" in post:
        poll = post["poll"]
        data["poll_data"] = {
            "options": [{"id": str(i), "text": text, "vote_count": votes}
                        for i, (text, votes) in enumerate(zip(poll["options"], poll["votes"]))],
            "total_vote_count": sum(poll["votes"]), "user_selection": None,
            "voting_end_timestamp": int((NOW + poll["closes_in_hours"] * 3600) * 1000),
            "prediction_status": None, "tournament_id": None, "is_prediction": False,
        }
    return data


def count_comments(comments: list) -> int:
    return sum(1 + count_comments(c.get("replies", [])) for c in comments)


def comment_data(comment: dict, post: dict, parent: str, depth: int) -> dict:
    replies = [comment_data(r, post, f"t1_{comment['id']}", depth + 1)
               for r in comment.get("replies", [])]
    body = comment["body"]
    extra = {}
    if "picture" in comment:
        # As Reddit writes a picture put in a comment: its preview address in the words, and
        # its size beside the comment, keyed by the id in that address.
        spec = comment["picture"]
        media = f"sample-{spec['scene']}-{spec['seed']}-1600x1200"
        address = f"https://preview.redd.it/{media}.png?width=1600&format=png&auto=webp&s=sample"
        body = f"{body}\n\n{address}"
        extra["media_metadata"] = {media: {
            "status": "valid", "e": "Image", "m": "image/png", "id": media,
            "s": {"x": 1600, "y": 1200, "u": address},
            "p": [{"x": w, "y": w * 3 // 4, "u": address} for w in (108, 216, 320, 640, 960)]}}
    if "gif" in comment:
        # As Reddit writes a GIF put in a comment: the GIF's address in the words, and beside
        # the comment the MP4 it keeps of it, at a signed preview address.
        spec = comment["gif"]
        media = f"sample-{spec['scene']}-{spec['seed']}-800x600"
        gif = f"https://i.redd.it/{media}.gif"
        mp4 = f"https://preview.redd.it/{media}.gif?format=mp4&s=sample"
        body = f"{body}\n\n{gif}"
        extra["media_metadata"] = {media: {
            "status": "valid", "e": "AnimatedImage", "m": "image/gif", "id": media,
            "s": {"x": 800, "y": 600, "gif": gif, "mp4": mp4}}}
    if "video" in comment:
        # As Reddit writes a video put in a comment: a link to its player page on the site.
        body = (f"{body}\n\nhttps://www.reddit.com/link/{post['id']}/video/"
                f"sampleclip{comment['video']}/player")
    author = comment["author"]
    if comment.get("removed"):
        # As Reddit answers for a comment a moderator removed: the words and the name gone.
        body, author = "[removed]", "[deleted]"
    return {"kind": "t1", "data": {
        "id": comment["id"], "name": f"t1_{comment['id']}", "author": author,
        "author_fullname": f"t2_{comment['author']}", "body": body,
        "body_html": None, "score": comment["score"], "ups": comment["score"], "downs": 0,
        "created_utc": created(comment["hours"]), "created": created(comment["hours"]),
        "parent_id": parent, "link_id": f"t3_{post['id']}", "subreddit": post["subreddit"],
        "subreddit_id": f"t5_{post['subreddit'].lower()}", "depth": depth,
        "permalink": f"/r/{post['subreddit']}/comments/{post['id']}/_/{comment['id']}/",
        "score_hidden": False, "stickied": False, "edited": False, "likes": None,
        "saved": False, "collapsed": False, "is_submitter": comment["author"] == post["author"],
        "distinguished": None, "gilded": 0, "all_awardings": [], "total_awards_received": 0,
        "author_flair_text": None, "author_flair_richtext": [], "author_flair_type": "text",
        "send_replies": True, "controversiality": 0,
        "replies": listing(replies) if replies else "", **extra,
    }}


def walk(comments: list):
    for comment in comments:
        yield comment
        yield from walk(comment.get("replies", []))


def user_comment(comment: dict, post: dict) -> dict:
    """A comment as a profile lists it: with the post it was left on."""
    child = comment_data({**comment, "replies": []}, post, f"t3_{post['id']}", 0)
    child["data"].update({"link_title": post["title"], "link_author": post["author"],
                          "link_permalink": f"https://www.reddit.com/r/{post['subreddit']}/comments/{post['id']}/",
                          "subreddit_name_prefixed": f"r/{post['subreddit']}",
                          "num_comments": count_comments(post.get("comments", []))})
    return child


def listing(children: list, after: str | None = None) -> dict:
    return {"kind": "Listing", "data": {"after": after, "before": None, "dist": len(children),
                                        "modhash": "", "geo_filter": "", "children": children}}


def posts_listing(worlds: dict, subreddit: str | None) -> dict:
    posts = [p for p in worlds["posts"] if subreddit in (None, p["subreddit"])]
    posts.sort(key=lambda p: p["hours"])
    return listing([{"kind": "t3", "data": post_data(p, worlds)} for p in posts])


def user_data(name: str, user: dict) -> dict:
    return {"name": name, "id": name, "link_karma": user["karma"] // 3,
            "comment_karma": user["karma"] - user["karma"] // 3, "total_karma": user["karma"],
            "created_utc": created(24 * user["age_days"]), "is_gold": False, "is_mod": False,
            "has_verified_email": True, "icon_img": "", "is_employee": False,
            "subreddit": {"display_name_prefixed": f"u/{name}", "public_description": "",
                          "banner_img": "", "icon_img": "", "title": name}}


# Answering ----------------------------------------------------------------------------------

def answer(flow: http.HTTPFlow, body, status: int = 200) -> None:
    flow.response = http.Response.make(status, json.dumps(body).encode(),
                                       {"Content-Type": "application/json; charset=UTF-8"})


SORTS = r"(?:hot|new|top|rising|controversial|best)"


def answer_reddit(flow: http.HTTPFlow) -> bool:
    worlds = world()
    path = flow.request.path.split("?")[0].rstrip("/")
    path = re.sub(r"\.json$", "", path)
    subs = worlds["subreddits"]
    # Reddit names a subreddit in any case; the world names each once.
    by_lower = {name.lower(): name for name in subs}

    # What a tap in a recording does to the world: voting, saving, and hiding are taken and
    # forgotten, so the next run starts from the same world.
    if path in ("/api/vote", "/api/save", "/api/unsave", "/api/hide", "/api/unhide",
                "/api/read_message", "/api/subscribe"):
        answer(flow, {})
        return True
    if path == "/api/v1/access_token":
        answer(flow, {"access_token": "sample-token", "refresh_token": "sample-refresh-token",
                      "token_type": "bearer", "expires_in": 86400, "scope": "*"})
        return True
    # The account the copy is signed in as, which capture.py names in the settings: an
    # ordinary reader with an empty inbox, nothing saved, and every subreddit joined.
    reader = "sample_reader"
    if path == "/api/v1/me":
        answer(flow, {**user_data(reader, worlds["users"][reader]), "inbox_count": 0,
                      "has_mail": False, "has_mod_mail": False, "over_18": False,
                      "pref_nightmode": False, "coins": 0})
        return True
    if path == "/api/v1/me/prefs":
        answer(flow, {"over_18": False, "search_include_over_18": False, "label_nsfw": True,
                      "show_flair": True, "show_link_flair": True})
        return True
    if path == "/api/v1/me/karma":
        answer(flow, {"kind": "KarmaList", "data": []})
        return True
    if path == "/api/v1/me/trophies" or re.fullmatch(r"/api/v1/user/[^/]+/trophies", path):
        answer(flow, {"kind": "TrophyList", "data": {"trophies": []}})
        return True
    if path in ("/api/multi/mine", "/api/v1/me/friends", "/prefs/friends", "/prefs/blocked"):
        answer(flow, [])
        return True
    if re.fullmatch(r"/message/\w+(?:/unread)?|/subreddits/mine/(?:moderator|contributor)", path):
        answer(flow, listing([]))
        return True
    if re.fullmatch(rf"/(?:user|u)/{reader}/(?:saved|hidden|upvoted|downvoted|gilded)", path, re.I):
        answer(flow, listing([]))
        return True
    if re.fullmatch(rf"(?:/{SORTS})?|/r/(?:frontpage|all|popular)(?:/{SORTS})?", path, re.I):
        answer(flow, posts_listing(worlds, None))
        return True
    match = re.fullmatch(rf"/r/([^/]+)(?:/{SORTS})?", path, re.I)
    if match and match.group(1).lower() in by_lower:
        answer(flow, posts_listing(worlds, by_lower[match.group(1).lower()]))
        return True
    match = re.fullmatch(r"/r/([^/]+)/wiki/([^/]+)", path, re.I)
    if match:
        sub = subs.get(by_lower.get(match.group(1).lower(), ""), {})
        page = (sub.get("wiki") or {}).get(match.group(2).lower())
        if page is None:
            answer(flow, {"reason": "PAGE_NOT_FOUND", "message": "Not Found", "error": 404}, 404)
            return True
        answer(flow, {"kind": "wikipage", "data": {
            "content_md": page, "may_revise": False, "revision_date": int(created(24)),
            "revision_by": {"kind": "t2", "data": user_data(
                "sample_hiker", worlds["users"]["sample_hiker"])}}})
        return True
    match = re.fullmatch(r"/r/([^/]+)/about/rules", path, re.I)
    if match:
        sub = subs.get(by_lower.get(match.group(1).lower(), ""), {})
        answer(flow, {"rules": [{"short_name": rule, "kind": "all", "description": "",
                                 "violation_reason": rule, "priority": at}
                                for at, rule in enumerate(sub.get("rules") or [])],
                      "site_rules": []})
        return True
    match = re.fullmatch(r"/r/([^/]+)/about", path, re.I)
    if match:
        name = by_lower.get(match.group(1).lower())
        if name:
            answer(flow, {"kind": "t5", "data": subreddit_data(name, subs[name])})
            return True
    match = re.fullmatch(r"/r/(\w+)/api/link_flair(?:_v2)?(?:\.json)?", path, re.I)
    if match and match.group(1).lower() in by_lower:
        # A subreddit's post flairs, as Reddit writes them: emoji as codes in the words, and in
        # the richtext beside them the picture each code stands for.
        sub = worlds["subreddits"][by_lower[match.group(1).lower()]]
        flairs = []
        for i, flair in enumerate(sub.get("flairs", [])):
            richtext = []
            for word in re.split(r"(:\w+:)", flair):
                if re.fullmatch(r":\w+:", word):
                    richtext.append({"e": "emoji", "a": word,
                                     "u": f"https://emoji.redditmedia.com/sample/{word[1:-1]}.png"})
                elif word:
                    richtext.append({"e": "text", "t": word})
            text = flair.replace("&", "&amp;")
            flairs.append({"id": f"flair{i}", "text": text, "richtext": richtext,
                           "type": "richtext", "text_editable": False})
        answer(flow, flairs)
        return True
    if re.fullmatch(r"/r/\w+/api/user_flair(?:_v2)?", path, re.I):
        # The flairs a reader may give themselves: none, in every sample subreddit.
        answer(flow, [])
        return True
    if path == "/api/search_subreddits":
        # The suggestions under the search field, from the sample subreddits whose names hold
        # what was typed.
        typed = (flow.request.urlencoded_form.get("query")
                 or flow.request.query.get("query") or "").lower()
        answer(flow, {"subreddits": [
            {"name": name, "subscriber_count": sub.get("subscribers", 0), "active_user_count": None,
             "icon_img": "", "key_color": sub.get("color", ""), "allow_images": True,
             "is_chat_post_feature_enabled": False}
            for name, sub in subs.items() if typed and typed in name.lower()]})
        return True
    if path in ("/subreddits/default", "/subreddits/popular", "/subreddits/mine/subscriber"):
        answer(flow, listing([{"kind": "t5", "data": subreddit_data(n, s)} for n, s in subs.items()]))
        return True
    match = re.fullmatch(r"(?:/r/[^/]+)?/comments/([a-z0-9]+)(?:/[^/]*)?(?:/[a-z0-9]+)?", path, re.I)
    if match:
        post = next((p for p in worlds["posts"] if p["id"] == match.group(1)), None)
        if post:
            answer(flow, [listing([{"kind": "t3", "data": post_data(post, worlds)}]),
                          listing([comment_data(c, post, f"t3_{post['id']}", 0)
                                   for c in post.get("comments", [])])])
            return True
    match = re.fullmatch(r"/(?:user|u)/([^/]+)/(overview|submitted|comments)", path, re.I)
    if match and match.group(1) in worlds["users"]:
        name, what = match.group(1), match.group(2).lower()
        children = []
        if worlds["users"][name].get("hidden"):
            # An account that has hidden its profile: Reddit lists nothing at all.
            answer(flow, listing([]))
            return True
        if what in ("overview", "submitted"):
            children += [{"kind": "t3", "data": post_data(p, worlds)}
                         for p in worlds["posts"] if p["author"] == name]
        if what in ("overview", "comments"):
            children += [user_comment(c, p) for p in worlds["posts"]
                         for c in walk(p.get("comments", [])) if c["author"] == name]
        children.sort(key=lambda child: -child["data"]["created_utc"])
        answer(flow, listing(children))
        return True
    match = re.fullmatch(r"/(?:user|u)/([^/]+)/about", path, re.I)
    if match and match.group(1) in worlds["users"]:
        answer(flow, {"kind": "t2", "data": user_data(match.group(1), worlds["users"][match.group(1)])})
        return True
    return False


#: Videos are made once, from a post's own picture panned across its length, and kept here as
#: Reddit serves them: a DASH manifest and an HLS playlist over the same files.
VIDEOS = Path(__file__).resolve().parents[1] / "build" / "videos"


def make_video(vid: str) -> Path | None:
    folder = VIDEOS / vid
    if (folder / "DASHPlaylist.mpd").is_file():
        return folder
    if vid.startswith("sampleclip"):
        # A video put in a comment, named by its clip.
        spec = {"clip": vid[len("sampleclip"):], "seconds": 600}
    else:
        worlds = world()
        post = next((p for p in worlds["posts"] if f"sample{p['id']}" == vid and "video" in p),
                    None)
        if not post:
            return None
        spec = post["video"]
    seconds = int(spec.get("seconds", 30))
    folder.mkdir(parents=True, exist_ok=True)
    whole = folder / "whole.mp4"
    clip = MEDIA / "video" / f"{spec['clip']}.mp4" if spec.get("clip") else None
    if clip and clip.is_file():
        # A real clip from media/video, given the silent sound track Reddit's videos carry.
        subprocess.run(
            ["ffmpeg", "-y", "-loglevel", "error", "-t", str(spec.get("seconds", 600)),
             "-i", str(clip), "-f", "lavfi",
             "-i", "anullsrc=r=44100:cl=stereo", "-map", "0:v", "-map", "1:a", "-c:v", "libx264",
             "-preset", "veryfast", "-g", "60", "-c:a", "aac", "-shortest", str(whole)],
            check=True)
    else:
        still = folder / "still.png"
        still.write_bytes(draw_scene(spec["scene"], int(spec.get("seed", 1)), 1600, 1200))
        subprocess.run(
            ["ffmpeg", "-y", "-loglevel", "error", "-loop", "1", "-framerate", "30",
             "-i", str(still), "-f", "lavfi", "-i", "anullsrc=r=44100:cl=stereo",
             "-t", str(seconds),
             "-vf", f"crop=960:720:x='640*t/{seconds}':y='480*t/{seconds}',format=yuv420p",
             "-c:v", "libx264", "-preset", "veryfast", "-g", "60", "-c:a", "aac", "-shortest",
             str(whole)], check=True)
    subprocess.run(
        ["ffmpeg", "-y", "-loglevel", "error", "-i", str(whole), "-map", "0:v", "-map", "0:a",
         "-c", "copy", "-f", "dash", "-single_file", "1", "-use_template", "0",
         "-use_timeline", "0", "-adaptation_sets", "id=0,streams=v id=1,streams=a",
         str(folder / "DASHPlaylist.mpd")], check=True)
    subprocess.run(
        ["ffmpeg", "-y", "-loglevel", "error", "-i", str(whole), "-c", "copy", "-f", "hls",
         "-hls_time", "4", "-hls_playlist_type", "vod", "-hls_flags", "single_file",
         str(folder / "HLSPlaylist.m3u8")], check=True)
    return folder


def serve_gif_video(flow: http.HTTPFlow) -> bool:
    """The MP4 Reddit keeps of a GIF, made once from the GIF this proxy draws."""
    match = re.search(r"/(sample-([a-z]+)-(\d+)-(\d+)x(\d+))\.gif", flow.request.path)
    if not match:
        return False
    out = VIDEOS / f"{match.group(1)}.mp4"
    if not out.is_file():
        out.parent.mkdir(parents=True, exist_ok=True)
        gif = out.with_suffix(".gif")
        gif.write_bytes(draw_gif(match.group(2), int(match.group(3)), int(match.group(4)),
                                 int(match.group(5))))
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-stream_loop", "3", "-i", str(gif),
                        "-vf", "format=yuv420p,scale=trunc(iw/2)*2:trunc(ih/2)*2",
                        "-c:v", "libx264", "-movflags", "+faststart", str(out)], check=True)
    flow.response = http.Response.make(200, out.read_bytes(), {"Content-Type": "video/mp4"})
    return True


def serve_video(flow: http.HTTPFlow) -> bool:
    match = re.fullmatch(r"/(sample\w+)/([\w.-]+)", flow.request.path.split("?")[0])
    if not match:
        return False
    folder = make_video(match.group(1))
    name = match.group(2)
    if name.startswith("CMAF_") or name.startswith("DASH_"):
        name = "whole.mp4"
    if not folder or not (folder / name).is_file():
        return False
    data = (folder / name).read_bytes()
    kind = {"mpd": "application/dash+xml", "m3u8": "application/vnd.apple.mpegurl",
            "ts": "video/mp2t"}.get(name.rsplit(".", 1)[-1], "video/mp4")
    wanted = re.fullmatch(r"bytes=(\d+)-(\d*)", flow.request.headers.get("Range", ""))
    if wanted:
        start = int(wanted.group(1))
        end = int(wanted.group(2)) if wanted.group(2) else len(data) - 1
        flow.response = http.Response.make(206, data[start:end + 1], {
            "Content-Type": kind, "Accept-Ranges": "bytes",
            "Content-Range": f"bytes {start}-{end}/{len(data)}"})
    else:
        flow.response = http.Response.make(200, data, {"Content-Type": kind,
                                                       "Accept-Ranges": "bytes"})
    return True


def make_every_video() -> None:
    """Every video the world holds, made as the proxy starts: a video is measured as its thread
    arrives, with a bounded wait, and making one on the first ask can take longer than that."""
    worlds = world()
    names = [f"sample{post['id']}" for post in worlds["posts"] if "video" in post]
    for post in worlds["posts"]:
        for comment in walk(post.get("comments", [])):
            if "video" in comment:
                names.append(f"sampleclip{comment['video']}")
    for name in names:
        try:
            make_video(name)
        except Exception as error:
            logging.warning(f"could not make {name}: {error}")


def load(loader) -> None:
    import threading
    threading.Thread(target=make_every_video, daemon=True).start()



# An X mirror (Shitter) ---------------------------------------------------------------------

X_HOST = "mirror.example"


def x_date(hours: float) -> tuple[str, str]:
    """The two ways Shitter writes when a post was made: the full title and the short label."""
    at = time.gmtime(created(hours))
    return (time.strftime("%b %-d, %Y · %-I:%M %p UTC", at), time.strftime("%-d %b %Y", at))


def x_item(handle: str, entry: dict, status: str, extra_class: str = "") -> str:
    """One post in Shitter's markup: its header, its words, its picture, and its counts."""
    account = world()["x"]["accounts"].get(handle, {})
    name = html.escape(account.get("name", handle))
    full, short = x_date(entry.get("hours", 1))
    words = html.escape(entry.get("text", "")).replace("\n", "<br>")
    media = ""
    picture = entry.get("picture")
    if picture:
        drawn = f"sample-{picture['scene']}-{picture['seed']}-1600x1200.png"
        media = (f'<div class="attachments"><div class="gallery-row" style=""><div class="attachment">'
                 f'<a class="still-image" href="/pic/orig/media%2F{drawn}" target="_blank">'
                 f'<img src="/pic/media%2F{drawn}%3Fname%3Dsmall" alt="" loading="lazy" /></a>'
                 f'</div></div></div>')

    def stat(icon: str, count) -> str:
        said = f" {count:,}" if count else ""
        return (f'<span class="tweet-stat"><div class="icon-container"><span class="icon-{icon}" '
                f'title=""></span>{said}</div></span>')

    return (f'<div class="timeline-item {extra_class}" data-username="{handle}">'
            f'<a class="tweet-link" href="/{handle}/status/{status}#m"></a><div class="tweet-body">'
            f'<div><div class="tweet-header"><a class="tweet-avatar" href="/{handle}">'
            f'<img class="avatar round" src="/pic/profile_images%2F{handle}.png" alt="" '
            f'loading="lazy" /></a><div class="tweet-name-row"><div class="fullname-and-username">'
            f'<a class="fullname" href="/{handle}" title="{name}">{name}</a>'
            f'<a class="username" href="/{handle}" title="@{handle}">@{handle}</a></div>'
            f'<span class="tweet-date"><a href="/{handle}/status/{status}#m" title="{full}">{short}'
            f'</a></span></div></div></div><div class="tweet-content media-body" dir="auto">{words}'
            f'</div>{media}<p class="tweet-published">{full}</p><div class="tweet-stats">'
            f'{stat("comment", entry.get("replies"))}{stat("retweet", entry.get("reposts"))}'
            f'{stat("heart", entry.get("likes"))}{stat("views", entry.get("views"))}'
            f'</div></div></div>')


def answer_x(flow: http.HTTPFlow) -> bool:
    path = flow.request.path.split("?", 1)[0]
    worlds = world().get("x") or {}
    if path.startswith("/pic/profile_images"):
        handle = re.search(r"profile_images(?:/|%2F)([A-Za-z0-9_]+)", path)
        color = (worlds.get("accounts") or {}).get(handle.group(1) if handle else "", {})
        return serve_avatar(flow, color.get("color", "#607D8B"))
    if path.startswith("/pic/"):
        return serve_picture(flow)
    if path == "/about" or path == "/":
        flow.response = http.Response.make(200, b"<html><title>shitter</title></html>",
                                           {"Content-Type": "text/html"})
        return True
    status = re.fullmatch(r"/([A-Za-z0-9_]+)/status/(\d+)", path)
    if not status or status.group(2) not in (worlds.get("posts") or {}):
        return False
    post = worlds["posts"][status.group(2)]
    replies = "".join(
        f'<div class="reply thread thread-line">'
        f'{x_item(reply["author"], reply, str(int(status.group(2)) + at + 1), "thread-last")}</div>'
        for at, reply in enumerate(post.get("thread") or []))
    page = (f'<!DOCTYPE html><html lang="en"><head><title>{post["author"]} | shitter</title>'
            f'</head><body class="fixed-nav"><div class="container"><div class="conversation">'
            f'<div class="main-thread"><div id="m" class="main-tweet">'
            f'{x_item(post["author"], post, status.group(2))}</div></div>'
            f'<div id="r" class="replies">{replies}</div></div></div></body></html>')
    flow.response = http.Response.make(200, page.encode(), {"Content-Type": "text/html; charset=utf-8"})
    return True


# An Instagram mirror (Kittygram) ------------------------------------------------------------

INSTAGRAM_HOST = "kitty.example"


def answer_instagram(flow: http.HTTPFlow) -> bool:
    path = flow.request.path.split("?", 1)[0]
    worlds = world().get("instagram") or {}
    if path == "/mediaproxy":
        avatar = re.search(r"avatar-([A-Za-z0-9_]+)", flow.request.query.get("url", ""))
        if avatar:
            account = (worlds.get("accounts") or {}).get(avatar.group(1), {})
            return serve_avatar(flow, account.get("color", "#607D8B"))
        return serve_picture(flow)
    if path in ("/", "/api/info", "/api/status"):
        answer(flow, {"version": "sample"})
        return True
    shortcode = re.fullmatch(r"/p/([A-Za-z0-9_-]+)/?", path)
    if not shortcode or shortcode.group(1) not in (worlds.get("posts") or {}):
        return False
    post = worlds["posts"][shortcode.group(1)]

    def user(handle: str) -> dict:
        return {"username": handle,
                "profile_picture": f"https://scontent.cdninstagram.com/v/avatar-{handle}.jpg"}

    picture = post["picture"]
    drawn = (f"https://scontent.cdninstagram.com/v/"
             f"sample-{picture['scene']}-{picture['seed']}-1600x1200.png")
    comments = [{"user": user(c["author"]), "text": c["text"], "likes": str(c.get("likes", 0)),
                 "timestamp": str(int(created(c.get("hours", 1))))}
                for c in post.get("comments") or []]
    answer(flow, [{"id": "3300000000000000001", "shortcode": shortcode.group(1),
                   "caption": post["caption"], "user": user(post["author"]),
                   "image_url": drawn, "thumbnail": drawn, "likes": str(post.get("likes", 0)),
                   "comment_count": str(len(comments)),
                   "timestamp": str(int(created(post.get("hours", 1))))},
                  {"items": comments, "end_cursor": ""}])
    return True

def language_of(text: str) -> str:
    """The language a sample line is in, as near as its letters say; English otherwise."""
    if re.search(r"[¿¡ñ]", text):
        return "es"
    if re.search(r"[äöüß]", text, re.I):
        return "de"
    return "en"


def answer_translation(flow: http.HTTPFlow) -> bool:
    try:
        asked = json.loads(flow.request.get_text() or "{}")
    except ValueError:
        return False
    lines = asked.get("q") or []
    if isinstance(lines, str):
        lines = [lines]
    known = world().get("translations") or {}
    answer(flow, {"data": {"translations": [
        {"translatedText": known.get(line, line), "detectedSourceLanguage": language_of(line)}
        for line in lines]}})
    return True


async def request(flow: http.HTTPFlow) -> None:
    """Answers every request, and never lets one through: where answering it goes wrong, the
    request is refused here, since mitmproxy otherwise sends a request the script failed on to
    the real server."""
    try:
        ASKED.parent.mkdir(parents=True, exist_ok=True)
        ASKED.touch()
    except OSError:
        pass
    # SAMPLE_PROXY_DELAY slows every answer by that many seconds, to try the shots against a
    # world as slow as CI's emulator makes it.
    delay = float(os.environ.get("SAMPLE_PROXY_DELAY") or 0)
    if delay:
        await asyncio.sleep(delay)
    try:
        answer_any(flow)
    except Exception:
        logging.exception("could not answer %s", flow.request.pretty_url)
        answer(flow, {"message": "The sample proxy failed", "error": 500}, status=500)


def answer_any(flow: http.HTTPFlow) -> None:
    host = flow.request.pretty_host
    handled = False
    if host in ("oauth.reddit.com", "www.reddit.com", "reddit.com", "api.reddit.com"):
        handled = answer_reddit(flow)
    elif host == "preview.redd.it" and "format=mp4" in flow.request.path:
        # A GIF's MP4 is at a preview address that otherwise names the GIF, so it goes first.
        handled = serve_gif_video(flow)
    elif host in ("i.redd.it", "preview.redd.it", "styles.redditmedia.com", "b.thumbs.redditmedia.com"):
        handled = serve_picture(flow)
    elif host == "v.redd.it":
        handled = serve_video(flow)
    elif host == "emoji.redditmedia.com":
        # A flair's emoji: a small round picture in the color its name suggests.
        name = flow.request.path.rsplit("/", 1)[-1].removesuffix(".png")
        color = {"seedling": "#4caf50", "sun": "#fbc02d", "drop": "#2196f3",
                 "tomato": "#e53935"}.get(name, "#9e9e9e")
        image = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        ImageDraw.Draw(image).ellipse([4, 4, 60, 60], fill=color)
        out = io.BytesIO()
        image.save(out, "PNG")
        flow.response = http.Response.make(200, out.getvalue(), {"Content-Type": "image/png"})
        handled = True
    elif host == "www.redditstatic.com" and flow.request.path.endswith(".png"):
        # Reddit's stock avatar, drawn as a plain circle in the color its name gives.
        color = re.search(r"_([0-9A-Fa-f]{6})\.png$", flow.request.path)
        handled = serve_avatar(flow, "#" + (color.group(1) if color else "FF8717"))
    elif host == "arctic-shift.photon-reddit.com" and "/comments/ids" in flow.request.path:
        # The archive kept the comments a moderator later removed, as they were written.
        wanted = set(flow.request.query.get("ids", "").split(","))
        kept = []
        for post in world()["posts"]:
            for comment in walk(post.get("comments", [])):
                if comment.get("removed") and comment["id"] in wanted:
                    kept.append({"id": comment["id"], "author": comment["author"],
                                 "body": comment["body"], "score": comment["score"],
                                 "created_utc": int(created(comment["hours"])),
                                 "link_id": f"t3_{post['id']}", "subreddit": post["subreddit"]})
        answer(flow, {"data": kept})
        handled = True
    elif host == "arctic-shift.photon-reddit.com" and "/posts/search" in flow.request.path:
        # A hidden profile's posts, newest first, as the archive recorded them.
        author = flow.request.query.get("author", "").lower()
        before = float(flow.request.query.get("before") or 0)
        kept = [post_data(p, world()) for p in world().get("archive") or []
                if p["author"].lower() == author]
        kept = [p for p in kept if not before or p["created_utc"] < before]
        kept.sort(key=lambda p: -p["created_utc"])
        answer(flow, {"data": kept})
        handled = True
    elif host in ("arctic-shift.photon-reddit.com", "web.archive.org", "archive.org"):
        # Nothing else is archived about a world that never was.
        answer(flow, {"data": []})
        handled = True
    elif host in ("example.com", "example.org", "www.example.com"):
        # A website a sample comment links to, with the picture a preview shows.
        seed = sum(map(ord, flow.request.path)) % 97
        page = (f'<html><head><title>Sample page</title><meta property="og:image" '
                f'content="{picture_url({"scene": "mountains", "seed": seed}, 1200, 630)}">'
                f'</head><body>A sample page.</body></html>')
        flow.response = http.Response.make(200, page.encode(), {"Content-Type": "text/html"})
        handled = True
    elif host == "firebaseinstallations.googleapis.com":
        # Firebase asks for an installation over and over until it is given one.
        answer(flow, {"name": "projects/sample/installations/sample", "fid": "sample",
                      "refreshToken": "sample", "authToken": {"token": "sample",
                                                              "expiresIn": "604800s"}})
        handled = True
    elif host == INSTAGRAM_HOST:
        handled = answer_instagram(flow)
    elif host == X_HOST:
        handled = answer_x(flow)
    elif host == "api.openai.com" and flow.request.path.startswith("/v1/content_provenance_checks"):
        # OpenAI's provenance check, with whatever key the shot set: every picture asked about
        # carries OpenAI's watermark, since a shot only ever asks about the one it shows.
        answer(flow, {"results": [{"type": "synthid", "outcome": "detected"},
                                  {"type": "c2pa", "outcome": "not_detected"}]})
        handled = True
    elif host == "translation.googleapis.com" and flow.request.method == "POST":
        # Google Cloud Translation, with whatever key the shot set: each line from the world's
        # list of translations, and the language it was in told from its letters.
        handled = answer_translation(flow)
    elif host == "reddit.statuspage.io":
        answer(flow, {"incidents": []})
        handled = True
    if not handled:
        answer(flow, {"message": "Not Found", "error": 404}, status=404)
    line = f"{flow.response.status_code} {flow.request.method} {host}{flow.request.path[:200]}"
    # mitmproxy prints the root logger's records, not a named logger's.
    logging.log(logging.INFO if handled else logging.WARNING, line)
    if not handled:
        UNANSWERED.parent.mkdir(parents=True, exist_ok=True)
        with UNANSWERED.open("a", encoding="utf-8") as out:
            out.write(line + "\n")
