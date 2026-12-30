# Sample data for the documentation's screenshots

The documentation site shows what every setting does with screenshots taken in a made-up Reddit:
invented subreddits, users, posts, and comments, and pictures drawn on the fly. Nothing real
appears in them, and taking them needs no internet at all.

Three pieces make that work:

| Piece | What it does |
| --- | --- |
| `patches/` | A tiny patch bundle of its own, never released, with one patch: **Trust the sample data proxy**. It puts the proxy's certificate inside Sync, since Android ignores a certificate a user installs for an app like Sync. |
| `proxy/sample_reddit.py` | A [mitmproxy](https://mitmproxy.org/) script that answers every request Sync makes as Reddit would, from `world/world.yml`, and refuses the rest. It never opens a connection to a real server: mitmproxy sends on a request whose script raised an error, so any error is answered with a 500 instead. It also stands in for the outside services a few patches use: Google Cloud Translation, a Shitter instance at `mirror.example`, and a Kittygram instance at `kitty.example`. |
| `capture.py` | Writes each shot's settings into the copy, opens the screen, and keeps the crop in `docs/site/shots/`. |

## Setting it up once

1. **Run mitmproxy once**, so it writes its certificate to `~/.mitmproxy`:
   `uv run --with mitmproxy mitmdump` (then stop it). Its private key never leaves your machine;
   the patch only copies the certificate.
2. **Build both bundles.** `./gradlew buildAndroid` at the top of the repository, and
   `./gradlew :patches:build` in this folder, with the same environment the main build needs
   (see the main README's *Building locally*).
3. **Make an options file with both bundles loaded**, with morphe-desktop's `options-create`,
   passing both `.mpp` files. In it:
   - enable *Clone Sync app*, with `packageName` `com.laurencedawson.reddit_sync.docs` and
     `appName` `Sync Docs`, so it installs beside your own copy and never touches its account;
   - enable *Enable Android debugging*, so the capture can write the copy's settings;
   - give *Spoof client* any 22-character client ID: the proxy never checks it;
   - enable *Trust the sample data proxy*.
4. **Patch and install** on the emulator (`emulator-5554`, the Android 17 AVD):
   `java -jar morphe-desktop.jar patch -p <main .mpp> -p <this .mpp> --options-file <file>
   -o sync-docs.apk <Sync's APK>`, then `adb install sync-docs.apk`.

## Taking shots

    uv run docs/sample-data/capture.py                 # every shot
    uv run docs/sample-data/capture.py --page glass-look
    uv run docs/sample-data/capture.py --only glass-feed-on

It starts the proxy, points the emulator at it, takes the shots, and puts the emulator back on
the internet afterwards. A shot is described in its page's front matter:

```yaml
capture:
  glass-feed-on:
    settings: {sync_up_style: glass, sync_up_look_feed: true}   # written before it opens
    open: https://www.reddit.com/r/SampleTrails/   # or feed, or sync-settings://<n>-<key>
    crop: [0, 0.08, 1, 0.62]       # left, top, right, bottom, as fractions of the screen
    dark: false
    tablet: false
    then: ["input swipe 600 1500 600 700"]   # optional steps after it opens
    wait: 8                        # seconds to wait before the capture
shots:
  sync_up_look_feed: {On: glass-feed-on.webp, Off: glass-feed-off.webp}
```

Every shot is taken signed in, as `sample_reader`: the capture writes the account's name and a
refresh token into the copy's settings, and the proxy answers for it (`/api/v1/me`, an empty
inbox, every sample subreddit joined). Sync hides *Join* and *Flairs* over a subreddit, and
more, from anyone signed out. A shot with `signed_out: true` is taken signed out.

A step is a shell command run on the emulator, or `tap: <words>`, which taps whatever on the
screen says those words, scrolling down until it finds them. That is how a settings row is
opened: `open: sync-settings://8-sync_up_post_menu_rows`, then `tap: Choose what the post menu
shows`. A long press on a post (`input swipe 624 820 624 820 800`) opens its menu.

To work a shot out by hand, start the proxy yourself (the `mitmdump` line in `capture.py`) and
point the emulator at it with `settings put global http_proxy 10.0.2.2:8080`. `capture.py`
then uses that proxy and leaves it running, so `--spec try.yml --out <scratch folder>` can be
run as often as it takes. Set `http_proxy :0` again when done.

## Growing the world

Add subreddits, users, posts, and comments to `world/world.yml`. Every name must be invented.
A video post's `video: {scene, seed, seconds}` is made with `ffmpeg` the first time it is
asked for, as the picture panned across its length, and served as Reddit serves one: a DASH
manifest and an HLS playlist, with byte ranges. A picture is `{scene: mountains, seed: 11}`: the
scenes are `mountains`, `bread`, `garden`, and `circuit`, each a folder of real photos in
`media/`, and the seed picks one. Every photo is public domain or CC0, from Wikimedia Commons,
and `media/CREDITS.md` names each one's source. A new photo goes in with its row there, scaled
to 1024 pixels; a scene with no folder is drawn by the proxy instead. A folder of PNGs (`engraving`,
`icon`) holds pictures with see-through parts, served whole as PNGs so the transparency
survives. `generated` holds a picture made
with an image generator, for the AI label to be shown over: the label must never be shown over
somebody's real photo. Wikimedia refuses an
automated download that does not name a contact in its User-Agent.

The proxy writes every request it could not answer to `build/unanswered.log`. A screen that
shows *Error loading page* has asked for something the world does not cover yet: read that log,
and answer it in `answer_reddit`.

## Things that cost a round

- **A shot waits for the screen, not the clock.** After opening, it captures until three in a
  row match (at least 5 seconds, at most `wait` plus 4), so a page still loading is not kept.
  A screen that never stops moving takes the longest wait. It does not make a run much faster
  here: Sync settles 8 to 10 seconds after a cold start on this emulator, and the log says how
  long each shot waited. A full run of about 150 shots takes 30 to 35 minutes.
- **Each shot starts with Sync's cache emptied** as well as its settings cleared: a comment one
  shot filtered was otherwise drawn as *[filtered]* in every later shot of that thread.
- **Each shot also empties the app's own caches**, ExoPlayer's included: a video player that
  kept a wrong answer plays it again rather than asking. So a video in a comment, which is
  drawn in place only once a still of it has been fetched, needs its thread opened twice in
  one shot (back, then the same address again).
- **A comment can carry a `gif:` or a `video:`**, written as Reddit writes them: the GIF's
  address with its MP4 beside the comment, and a video as a link to its player page.
- **Tap a button by its words, not its place** (`tap: Next`, `tap: Accept`), wherever a page
  has to load first: a tap by place can land before the page and skip it.

- **Aim a shot with a subreddit of its own, not a scroll.** Where a post lands in a scrolled
  feed changes from one run to the next, and a crop then catches the wrong post. r/SampleClips
  exists only to put a video and a gallery at the top of a feed.
- **A bare `https://www.reddit.com/` is not an address Sync claims**, so Android hands it to the
  browser. Use `open: feed` for Sync's own front page.
- **Sync keeps its floating button hidden until the feed scrolls** while *Autohide FAB* is on:
  set `main_fab_hide: false` in a shot that needs the button.
- **NSFW posts are filtered out** until `new_filters_content_nsfw: true`, and a hidden preview
  is only drawn covered where it is drawn large; the List view simply leaves it out.
- **A spoiler's picture is drawn blurred by Reddit in its thread**, and Sync draws no picture for
  a spoiler in the Small cards view at all, so the spoiler cover has no shot yet.
- **Some keys mean something by being absent.** With no `show___onboarding`, Sync shows its
  setup as on a first start, so the slate writes it false (`RESTING` in `capture.py`) rather than
  taking it out. Add any other such key there.
- **A setting Sync reads as text is written as text**: `comment_sort_preference: "6"`, not `6`,
  or the app will not start (`ui_mode_new` is the opposite, a number).
- **A GIF plays in the Cards view**, and a playing GIF has no badge.
