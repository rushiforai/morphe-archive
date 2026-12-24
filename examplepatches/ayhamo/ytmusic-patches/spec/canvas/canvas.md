# Canvas: the moving art behind a song

How the apps find a song's canvas, pick and judge it, and draw what sits around it.

Cases: `canvas-cases.json` (inputs and expected outputs, synthetic, no media). The PC runs them with
`node scripts/canvas_cases_tests.mjs`; the phone and MusicFork read the same file from their JVM
tests (`CanvasCasesTest`).

## How to read this

- **[both]** is a rule for the phone and the PC. MusicFork follows it too, except where §12 says
  otherwise. **[phone only]** gives the reason where it isn't plain.
- Each section names its reference code. Where an app differs from the rule, §12 says so.
- Reference paths:
  - Metrolist (v14.0.1): `ML/` = `Metrolist/shared/src/`.
  - Prism: `PR/` = `Prism/app/src/main/java/com/prism/music/data/`.
- Times are in ms unless they say otherwise.

## 1. Source order

Reference: `ML/commonMain/kotlin/com/metrolist/shared/api/artwork/AnimatedCoverSelection.kt`.

1. **[both]** The sources are tried in this order: the song's music video, Spotify's Canvas, Apple's
   motion art. The first one that has a clip wins.
2. **[both]** A source still loading holds the ones after it: nothing is shown from a later source
   until it answers. A clip that failed to play is skipped.
3. **[both]** The music video and Spotify are Canvas; Apple's is an animated cover, with its own
   switch.
4. **[both]** A listener's own order and set of sources may replace the default; sources left out of
   a custom order follow in the default order.
5. **[phone only: the PC has no downloaded songs]** A downloaded song's saved clips (the music
   video's loop, Spotify's canvas, Apple's art clip, in the listener's source order) come first, by
   video id, so they play offline. A song whose own video or Use (§15) names the music video is
   looked up online.
6. **[phone only: settle time for a touch UI]** A lookup starts 700 ms after the song shows, so
   skipping through songs looks nothing up.
7. **[PC: YouTube Music's web page can hold such an upload on Video, its Song/Video toggle disabled;
   the phone plays the song itself in Song mode]** An audio upload is a song, not a music video:
   while the playing item's title (the player bar's) has a bracket, round or square, holding the
   word `audio` and otherwise only YouTube's tag words of §3 rule 12 ("(Audio)",
   "[Official Audio]"), its canvas is looked up and shown over it as for a song, even though YouTube
   calls it a video. Its picture is the cover held still, so nothing is hidden: while the canvas is
   in the art, the page's art (`#song-image`, which it hides on Video) is shown in the still video's
   place, as for a song. Every other video stays free of a canvas.

Cases: `sourceOrder`; rule 7 in `scripts/canvas_cases_tests.mjs` (`audioUpload`, PC only).

## 2. Cache

1. **[both]** A found clip is kept and plays at any age, also offline. A miss is kept for 24 h
   (under 24 h: still a miss; at 24 h: look again). A failed lookup (network, token, a server error
   (5xx), an answer that can't be read) is never saved as a miss.
2. **[both]** A damaged entry reads as unknown (look it up again), never as an error.
3. **[both]** A saved clip whose file is gone is looked up again.
4. **[both]** What each answer is keyed on: the music video by the song's id; Spotify by title and
   artist; Apple by title and artist, and whether the tall (3:4) clip was asked for.
5. **[phone only: offline downloads]** `mvid:<id>`, `spid:<id>` and `id:<id>` keys for a downloaded
   song's loop, Spotify canvas and art clip.

Cases: `cache`.

## 3. Apple motion art

Reference: phone `AppleCanvas.java`; PC `src/apple-canvas.js` with `src/plus/bg-plus.js` (the
"apple-canvas.js" part).

1. **[both]** Token: the web player's own anonymous JWT, scraped from `music.apple.com/us/browse`
   and its `/assets/index…js` bundles. The first unexpired one whose header `kid` says `WebPlayKid`
   or payload `iss` says `AMPWebPlay`; else the first unexpired one. A token that got a 401 is never
   picked again. Kept until 60 s before it expires. A scrape that finds none waits 30 min.
2. **[both]** Search: `types=songs`, `limit=10`, `extend=editorialVideo`, `include=albums`. The term
   is the artist (unless the title holds it), the title, and the album (unless the title holds it).
3. **[both]** Normalising: accents removed, lower case, anything but a-z and 0-9 becomes a space,
   spaces collapsed. Brackets are kept.
4. **[both]** Artists split on `,` `&` ` × ` ` x ` `feat.` `ft.` `featuring` `with` (not "and").
5. **[both]** Score of a hit:
   - rejected if its name or album holds `playlist`, `set list`, `essentials`, `dj mix`, `mixed`,
     `apple music`, `today's hits` or `session`;
   - rejected unless every wanted artist is among the hit's artists;
   - start at 10;
   - title: equal +15, one contains the other +7, else −10;
   - album, when both sides have one: equal +20, one contains the other +10;
   - each edition word (`deluxe`, `expanded`, `remastered`, `remix`, `version`, `edit`, `mix`,
     `bonus`) as plain substrings: in both +5, only in the hit −3.
6. **[both]** Hits are ranked by score, ties in Apple's order. A hit under 12 ends the search.
7. **[both]** For each hit from the top: its inline motion art if it has some; else its album (from
   `relationships`, else the number at the end of its `/album/` URL; not a `pl.` id), read with
   `extend=editorialVideo`, skipped if the album is a compilation.
8. **[both]** Motion URLs: an asset's `video`, else `videoUrl`, `hlsUrl`, `url`. Primary: the square
   clip (`motionDetailSquare`, else `motionSquareVideo1x1`), else `motionDetailRaw`, else the tall
   one. Alternate: the next of square, raw, tall that differs. Tall (3:4, for a portrait player):
   `motionDetailTall`, else `motionTallVideo3x4`, else none. A static still is not motion art.
9. **[both]** Storefronts: the device's country, else `us`; on a miss, `us` too (once, when the
   device's is `us`), as some motion art is only in the US catalog.
10. **[both]** Length: a hit whose `durationInMillis` is more than 5000 ms off the playing song's
    length is skipped, like a rejected hit in rule 5 (a live take, remix or edit of the same title
    would win otherwise). An unknown length on either side never rejects. The playing length is the
    player's, by the song's id (not a `<video>` that may still hold the last song).
11. **[both]** Album retry: with an album, each storefront is searched with the album in the term
    first, then once without it (the album as a term can push the right song out of the top 10); the
    album still scores (rule 5). An album already read in this storefront is not read again. Order:
    device + album, device, `us` + album, `us`: up to 4 searches on a miss.
12. **[all]** YouTube's tags are not part of the song's name: a bracket, round or square, holding
    only the words `official`, `audio`, `video`, `music`, `videoclip`, `clip`, `lyric`, `lyrics`,
    `visualizer`, `visualiser`, `hd`, `hq`, `4k`, `mv`, `m/v` (any case) is taken out of the title
    before the search and the score (rules 2, 5); every other bracket stays (rule 3: "(Remix)",
    "(feat. X)", "(Live)"). A title that would be left empty is searched as it is. Apple's search
    finds nothing for a term with "(Audio)".

Cases: `appleScore`, `appleRank`, `appleToken`, `appleMotion`; rules 9-12 in
`scripts/canvas_cases_tests.mjs` (`appleLength`, `appleTitle`, `appleMissAge`; PC only).

## 4. Spotify Canvas

Reference: `ML/jvmSharedMain/kotlin/com/metrolist/shared/api/artwork/DirectCanvasProvider.kt`.
Phone: `SpotifyCanvas.java`. PC: `src/plus/bg-canvas.js`, with upstream's signed-in lookup in
`src/spotify.js`.

0. **[both]** The order (the anonymous canvas answers `null` for every track today):
   1. **The listener's own Spotify sign-in**, when there is one: the web player's token from their
      `sp_dc` session, the canvas asked for the matched track. A canvas found this way still has to
      pass rule 6.
   2. **Without a sign-in**, or when the signed-in lookup finds nothing or fails: the anonymous
      lookup of rules 1-7. It is cheap and may answer again.
   3. Else no Spotify canvas (the next source in §1).
   - **[PC]** The signed-in lookup is upstream's own (the canvas over spclient `canvaz-cache` in
     protobuf); its track match needs the artist to fit and, when known, the length to 10 s.
     **[phone only]** The phone asks pathfinder `canvas` (rule 5) with the signed-in token, after
     the match of rules 2-4.
   - **[both]** The session is the listener's: they sign in on Spotify's own page (PC:
     open.spotify.com in the browser; phone: a sign-in screen, §13 rule 9). The `sp_dc` cookie is
     never printed, logged, shown (not even in part) or put in a URL; it is sent only to Spotify, in
     the cookie header.
   - **[both]** After Sign out the session is forgotten by the app and not picked up again (PC: the
     browser's own Spotify login is left alone, and not read until Sign in).
   - **[PC]** The cookie is read from the browser's default cookie store only, each time it is
     needed, and never copied into the extension's storage: a Firefox container's or a private
     window's Spotify login is never read. In Firefox, it is added to this extension's own requests
     to open.spotify.com only (never another extension's, never after Sign out).
1. **[both]** The anonymous lookup: the web player's token by TOTP (spotlib's secret, version 61, 30
   s steps, 6 digits), then a client token. No account.
2. **[both]** Search: pathfinder `searchTopResultsList`, query `title artist`, 10 results.
3. **[both]** The first Track among the top 10 that matches and has a canvas wins.
4. **[both]** Match:
   - words: NFKD, marks removed, lower case, split on anything but letters and digits, without
     `feat`, `ft`, `featuring`, `official`, `video`, `audio`;
   - the artist words equal, or the primary artist's words equal (when given);
   - title: shared words over the larger set, at least 0.75;
   - length: within 10 000 ms when both are known;
   - album: at least 0.5 the same way, when both are known.
5. **[both]** The canvas comes from Spotify itself, still anonymous: pathfinder
   (`POST https://api-partner.spotify.com/pathfinder/v2/query`) with the same access token and
   client token as the search (rule 1), `operationName` `canvas`, `variables`
   `{trackUri: "spotify:track:<id>"}` for a 22-character id, `extensions.persistedQuery`
   `{version: 1, sha256Hash: "575138ab27cd5c1b3e54da54d0a7cc8d85485402de26340c2145f0f6bb5e7a9f"}`.
   The canvas is `data.trackUnion.canvas.url`, taken only when rule 6 trusts it; a `null` canvas is
   "no canvas" for that track.
   - **An expired session** (HTTP 401) drops the access token and the client token once and asks
     again. A second 401 is a failed lookup.
   - **A rate limit** (HTTP 429) is not retried: the lookup fails (never saved as a miss, §2 rule
     1).
   - GraphQL `errors` in the answer (a non-empty list), or any other HTTP error, is a failed lookup.
6. **[both]** Media is taken only from https, port 443, no user or password, host `scdn.co` or under
   it. This holds for a saved canvas URL too: one that fails it is dropped, not shown.
7. **[both]** Each request times out at 8000 ms; an answer is read up to 256 KB.

Cases: `spotifyMatch`, `spotifyMedia`, `spotifyTotp`, `spotifyCanvas` (rule 5: a pathfinder answer
to the canvas URL). Not cased: the signed-in lookup (it needs a live session).

## 5. Finding the music video

Reference: Prism `PR/innertube/MusicVideoMatch.kt`, `PR/innertube/YouTubeMusic.kt`,
`PR/canvas/ClipFinder.kt`. Phone: `VideoCanvas.java`, `ClipGate.java`. PC:
`src/plus/video-canvas-page.js`. MusicFork: `fork/canvas` (`VideoMatch`, `VideoGate`, `ClipFinder`).

1. **[both]** A video search for `title artist`, then once more for `title artist official video`
   when nothing passes. The first passing result wins.
2. **[both]** Its title must be the song's: brackets, a `|` or `//` tail, a `ft.`/`feat.` credit,
   the words `official music video videoclip clip hd 4k hq remastered remaster visualizer mv m/v`
   and the artists' and channel's names (and their "official" forms) all taken out.
3. **[both]** Never: a title (or, for a channel not the artist's, a channel name) with `lyric(s)`,
   `letra(s)`, `paroles`, `testo`, `traducida`, `traducción`, `sub español`, `subtitulad`,
   `перевод`, `текст`, `karaoke`, `instrumental`, `reaction`, `tutorial`, `lesson`, `guitar`,
   `piano`, `drum`, `bass`, `slowed`, `sped up`, `nightcore`, `8d`, `fan made`, `fanmade`, `remix`,
   `highlights`, `edit audio`, `official audio`, `audio oficial`, `audio only`, `rebassed`,
   `bass boosted`, `bassboosted`, `boosted`, `reverb`, `daycore`, `speed up`, `1 hour`, `10 hours`,
   `loop`, `mashup`, `parody`, `ai cover`, or a frequency like `432hz`; unless the song's own title
   has the word.
4. **[both]** First choice: posted by the artist (their channel id, their channel name or its
   VEVO/"Official" form, or a record label naming them), within 150 s of the song's length, and not
   another take (`cover`, `acoustic`, `acústic`, `unplugged`, `live`, `en vivo`, `ao vivo`,
   `concert`, `session`) unless the song is that take.
5. **[both]** A song naming a source in brackets ("SiriusXM Session"): that recording by whoever
   posted it, within 4 s, naming the artist. A studio song takes nobody else's upload.
6. **[both]** YouTube's own song-to-video pairing is not used: signed out, YouTube no longer pairs,
   so the apps search.
7. **[both]** Not a song: podcasts and their episodes, the listener's uploads, files on the device
   and live streams are never looked up (why `NOT_A_SONG`, no search).
8. **[both]** The gate, in this order, for the video found: its type as YouTube Music says it (the
   `WEB_REMIX` player answer's `videoDetails.musicVideoType`) must be `MUSIC_VIDEO_TYPE_OMV`, else
   `NOT_OFFICIAL`; its title must not say it is something else (rule 9), else `TITLE`; it must be
   playable, else `RESTRICTED`; then §6-7 (a still upload: `STILL`).
9. **[both]** A title says it is something else when, as a whole word not also in the song's own
   title, it has `audio`, `karaoke`, `chords`, `performance`, `live`, `stage`, `cover`, `fancam`,
   `fan cam`, `recording`, `jukebox`, `bgm`, `en vivo`, `ao vivo`, `en directo`, or `lyric`,
   `lyrics`, `lyrical`, `letra`, `letras`, `paroles`, `testo`; or `full song` without the word
   `video` (unless the song's title has `full song`); or anywhere in it, when not in the song's
   title: `직캠`, `무대`, `가사`, `라이브`, `推しカメラ`, `歌詞`, `ライブ`, `歌ってみた`, `歌词`, `现场`, `翻唱`. Case is ignored.
   `Visualizer` is allowed (the still check decides).
10. **[both]** A first video refused for `TITLE` or `NOT_OFFICIAL` is not the last word: one more
    search, `title artist official video`, leaving out that video and any whose title says (rule 9),
    picked by rules 2-5; up to 2 of its videos go through the gate. The first that passes wins.
11. **[both]** None of those passed: the first video as it is (`own`): its type and title are not
    held against it, only what can't make a loop (not playable, no stream, a still) refuses it. So
    an official lyric video, a live take or an unmarked upload is the canvas when the song has
    nothing better: a song that has a video should have a canvas.
12. **[both]** No result of either search passes rules 2-5: a lyric video by the artist is taken as
    it is (rule 11): the results of both searches again, by rules 2-4 with the lyric words
    (`lyric(s)`, `letra(s)`, `paroles`, `testo`) allowed; the first, if any, goes through the gate
    as the song's own.
13. **[both]** The artists of the song (rules 2 and 4) are its artist line split on `,` `&` ` × `
    ` x ` `feat.` `ft.` `featuring` `with`, as §3 rule 4, never on "and": "The Head and the Heart"
    is one artist. A part left empty is dropped.

Cases: `videoArtists`, `videoMatch`, `titleGate`, `clipFind` (on a fake network: `first` is what the
search finds, `others` what the second search gives, each video's type, title, status and whether it
is still).

## 6. The part: BestPart

Reference: Prism `PR/BestPart.kt`, used by `PR/canvas/ClipFinder.kt`. Phone: `VideoCanvas.java`. PC:
`src/plus/video-canvas-page.js` (`heatmapOf`, `partStart`). MusicFork: `BestPart.kt` in
`fork/canvas`.

1. **[both]** The curve: YouTube's "Most replayed" markers (`MARKER_TYPE_HEATMAP`), 10 or more; the
   segment length is the median marker length.
2. **[both]** None for a song under 60 000 ms or a curve under 10 segments.
3. **[both]** Smoothing: the mean over `round(4500 / segment)` segments either side (at least 1).
4. **[both]** Trend: the median of the smoothed curve over `round(45 000 / segment)` segments either
   side (at least 3), leaving out segment 0.
5. **[both]** Rise of a segment: smoothed / max(trend, 0.05) − 1.
6. **[both]** Candidates start at max(5000, 2 segments) and end 30 000 before the song's end. The
   largest rise wins; on a tie, the earlier.
7. **[both]** None when the rise is under 0.08 or the smoothed value is under 0.03 above the trend.
8. **[both]** The start is pulled back over candidates whose rise is at least half the peak's, then
   forward to the first raw segment that reaches that half.
9. **[both]** With no curve, the loop's window is chosen from the frames alone (§7 rule 6). With no
   frames either: the middle 8000 ms of the video.
10. **[both]** The loop is 8 s at first (`CLIP_SEC`, `WINDOW_MS`).
11. **[both]** The chorus (for §7 rule 6), from the song's time-synced lyrics (Prism's `chorusMs`).
    None for a song under 60 000 ms or fewer than 4 timed lines (gaps and blank lines left out). A
    line's key is its text in lower case, letters and digits only; keys of 4 or more characters are
    counted. None when no key comes twice. The first line holding the most counted key, at 5000 or
    later and not in the last 30 000, starts the chorus; it is pulled back over up to 4 lines before
    it that come at least twice and at least (most − 1) times, at 5000 or later. The answer is that
    line's start. Prism doesn't pass it to its canvas; ours do, on purpose. The lyrics are whatever
    the app already fetched for the song; the canvas never fetches lyrics itself.

Cases: `bestPart`, `noFrames`, `chorus`.

## 7. Judging the clip: ClipJudge

Reference: Prism `PR/canvas/FrameJudge.kt` (storyboard frames), `PR/canvas/ClipRefine.kt` (the real
frames) and `PR/canvas/ClipRepository.kt`. Phone: `ClipJudge.java`. PC:
`src/plus/video-canvas-page.js` (`grid`, `bars`, `windows`, `judge`, `cropX`, `cuts`). MusicFork:
`StoryboardJudge`, `LoopEnd` in `fork/canvas`.

Frames are 32 × 18 grids of grey values.

1. **[both]** Black bars: a cell at or under 24 is black; a frame is lit when a cell reaches 48. A
   row or column is a bar when it is black (90% of its cells) in 90% of the lit frames. Bars run in
   from each edge. Fewer than 3 lit frames: no bars. A pair of sides over half the picture: no bars
   on that axis.
2. **[both]** A still upload: in the middle 60% of the picture inside the bars, a step under 3
   counts as still; 60% or more still steps is a still upload, never shown.
3. **[both]** Windows: one per storyboard frame, `round(8000 / interval)` steps long. In a video of
   at least 51 000 ms, windows starting in the first 12 000 or ending in the last 15 000 are left
   out; in a shorter one they count at half score. A window with 75% or more still steps is left
   out.
4. **[both]** Window score = movement × brightness × (1 − dark share) × (0.5 near an end):
   - movement (mean step inside the bars): m / 18 up to 18, then falling to 0.5 at 60 and above;
   - brightness: (mean − 16) / (64 − 16), clamped to 0..1;
   - dark share: frames under 16.
5. **[both]** When every window is left out, the video is a still upload.
6. **[both]** The window:
   - the best within −4000..+8000 of the "most replayed" peak, if the peak is at 12 000 or later;
   - else the best within 10 000 of the chorus (from synced lyrics);
   - else the best in the middle third;
   - each of these only from windows scoring above 0 and at least 0.3 of the best;
   - else the best anywhere, even at 0;
   - ties go to the earlier start.
7. **[both]** Runners-up: up to 4 other starts, 15 000 apart.
8. **[both]** Crop: the band of the picture holding the most detail and movement, 0.32 of the width
   inside the bars; the centre unless the best leads it by 1.15×; ties go to the band nearer the
   centre. 0 left, 0.5 centred, 1 right. Prism's face-based crop is not used.
9. **[both]** Cut: a step whose mean change is 22 or more and at least 3 × the steps before and
   after (and 3 × 2).
10. **[both]** The loop ends on the last cut 5000 to 9000 in; else at 8000 or where the frames end.
11. **[both]** Flashing (WCAG 2.3.1): a step that moves 25% of the cells by 26 or more is a flash; 7
    changes of direction within 1000 ms is flashing. While the loop flashes, it ends on an earlier
    cut (5000 or more); if it still flashes, another part is tried once; if that flashes too, no
    canvas.
12. **[both]** The loop starts on the key frame at or before its start.

Cases: `bars`, `still`, `windows`, `choose`, `cropX`, `loopEnd`, `judge`.

## 8. Display

1. **[both]** A video that is not tall fills the player. Only a tall clip (height / width over 1.2
   and under 1.45: Apple's 3:4) stops at its own edge and fades into the backdrop.
2. **[both]** The clip's fade: the banner height × 0.42 over where the clip ends, clamped to 0..1 (0
   when it has no end).
3. **[both]** A clip's black bars are zoomed out of view. Phone, on the playing frame: rows under
   grey 24 from the top and bottom, each at least 1/16 of the height, the picture at least half the
   height; zoom at most 1.6.
4. **[all] Readable over any art.** White text and controls stay readable over the canvas, the
   motion art and the cover backdrop, however light: every backdrop we draw has a scrim, and a light
   one is darkened until its bright tenth (90th-percentile luma) is at most 128 of 255. A near-white
   cover makes white text unreadable otherwise.
   - **Phone:** a scrim over every backdrop, plus extra darkening from the cover's 90th-percentile
     luma above 128, brought down to 128.
   - **PC:** our one backdrop layer, the music video behind the lyrics, is drawn at
     `brightness(0.5)`, so no pixel goes over 128 even on a white frame. The full-page cover
     backdrop and the pill player are upstream's, their files not edited; the pill's backing is
     darkened by an override in `src/plus/plus.css` (backdrop `brightness(0.75)` under a 40% black
     tint, a faint sheen kept, the shape, rim and shadows upstream's; upstream's opaque pill kept
     for reduced transparency). Even over white it stays near 0.45 sRGB, about 5:1.

Cases: `display`.

## 9. Backdrop: the colour mesh

Phone: `ArtMesh.java`, `ArtBackdrop.java`, `FullArt.java`.

1. **[phone only: the PC draws YouTube Music's own page]** A 6 × 6 grid of the cover's colours
   (`GRID`), read about every 1/96 of the shorter side, smoothly resampled to 32 × 32 texels
   (`TEX`), blurred by 3 box passes of radius 1.
2. **[phone only]** Each texel's colour is lifted after the blur: saturation × 1.12 (at most 1),
   lightness at least 0.045.
3. **[phone only]** Rows below the seam are the cover flipped and turned one column sideways per
   row.
4. **[phone only]** A clip's mesh is read again every 3000 ms; a new mesh, and the next song's,
   fades in over 350 ms.
5. **[phone only]** The cover's lowest quarter fades into the mesh: full down to 0.74 of its height,
   0.8 at 0.84, 0.4 at 0.92, gone at its end.

Cases: `backdrop` (`meshLift`).

## 10. Backdrop: Metrolist bleed

Reference: `ML/commonMain/kotlin/com/metrolist/shared/ui/player/FullscreenArtworkBleed.kt`. Phone:
`ArtBleed.java`.

No app draws the bleed today: the phone draws the mesh (§9) and takes only rule 1's size, until the
title's place is known. The rules stand for a player that draws it.

1. **[phone only]** The cover reaches 0.6 of the player's height, zoom 1 to 1.6, sides cropped.
2. **[phone only]** Below the cover: its bottom 18% (at least 2 rows), flipped and stretched
   (Catmull-Rom).
3. **[phone only]** Blur by depth (rows over the container width): 0 down to 0.70, then 250 × ((r −
   0.70) / 0.85)^1.8 px at 1080 wide, full at 1.55; blended between the two nearest of {0, 1, 2,
   3.5, 5.5, 8, 11, 15, 20, 27, 36, 48, 63, 82, 105, 135, 170, 210, 250}; 3 passes.
4. **[phone only]** Detail rows start at min(0.70 × width, art height − 48), on a multiple of 4;
   0.40 of the width below that is drawn at full size, the rest at quarter size. Half size from
   sigma 4, quarter from sigma 8.
5. **[phone only]** Tone: from the 10%-45% darkest pixels, saturation at most 0.5, lightness × 1.15
   within 0.07..0.30; mixed in by 0.90 × smootherstep((r − 0.90) / 0.95).
6. **[phone only]** The first 48 rows fade in; grain: a 64 px tile at alpha 3.
7. **[phone only]** Canvas crossfade 300 ms; the blurred art's scrim 0.12; full-screen blur 48 dp,
   clip bleed 24 dp.

Cases: `backdrop` (`blurRadius`, `bleedRows`, `coverZoom`, `stripRows`).

## 11. Quality badge shimmer

Phone: `PlayerScreen.java`. PC: `src/plus/plus.css` ("Addon quality badge").

1. **[both]** A confirmed lossless badge shimmers: the text at white 0.55; a band 0.6 × the text
   width each side of its centre, full white at the centre, moving left to right; the centre goes
   from −band to width + band. Painted SrcIn over the glyphs, so the band takes the glyphs' own
   alpha: with rule 2 that alpha is 0.73, and the text comes out at 0.292 at rest and 0.533 at the
   band's peak. One gradient, flat outside the band: nothing but the band changes the text. The band
   sweeps in 3000 ms, linear, restarting, with no rest. The glyph holds at white 0.7 (0.55 with rule
   2; the phone's: rule 3). Reduced motion stops only the Upgrading pulse, never the shimmer. To
   check: over #101010 the text is 90 at rest and 152 at the peak, the glyph 157.
2. **[both]** Additive chrome, one rule for all of the player's chrome (the `chromeWhite` cases):
   every white is 0.15 lower, full white is 0.73, and the row is added onto the backdrop
   (BlendMode.Plus; the PC: `mix-blend-mode: plus-lighter`, the lossless badge only).
3. **[phone only: phone layout]** The icon shimmers too, peaking at full white, under one band as
   wide as glyph, gap and text; the row sits 16 dp below the bar's middle and a third of the glyph's
   width left of centre.

Cases: `badge`.

## 12. Where the apps differ

What an app does differently from the rules above and below, beyond the [phone] and [PC] parts
there.

### Phone against its original

- Apple: normalising (§3 rule 3) keeps letters of every script, so non-Latin names compare. At most
  3 albums are read per search. Without a token or a passing hit, the album's public iTunes page is
  read instead.
- YouTube's player gives no album, so the album parts of §3 and §4 rule 4 don't apply. Spotify's
  primary artist is cut from the artist line.
- The next two songs' loops are made ahead, on an unmetered network only.
- The clip's fade (§8 rule 2) runs from above the title to the artist line, as Metrolist's.

### PC against the original

- Apple: the album is left out of the term when the whole term holds it, not only the title.
- Spotify: a miss is kept 24 h in memory only, keyed `artist—title` plus the length to 10 s when
  known; a hit is stored with no expiry.
- Music video: the song's length and whether it is a song come from the player, so lookups run for
  the playing song only, never ahead. The chorus (§6 rule 11) counts only when the lyrics view
  fetched the lyrics before the storyboard was judged.
- Display: bars are zoomed out by the storyboard's bars (keep share 0.5 to 0.98, no 1.6 cap). No
  tall-clip rule or fade.
- No mesh, no bleed. Badge states other than lossless keep plain whites (0.45).
- Settings (§13): the quality isn't in Apple's cache key; it picks the variant at play time. Auto
  (rule 6) is 720p. A full video over 40 MB is kept in memory only. Artist art (rule 8) uses the
  browser's region and language, is kept 30 days, a miss 7.
- Best part (§14): no beat grid, so the snap has no bar step. Curves are kept in memory only (20
  songs), and the next song's is not fetched ahead. The button sits above the player bar; a
  right-click on the seek-bar mark opens Your best part too. Your best part is kept for 500 songs.
  No Play from the best part (rule 6).
- One song's canvas (§15): the rows are behind a Canvas button on the player page's art. The Spotify
  canvas and Animated cover switches show while their source is on, and Use shows when the song has
  a loop and another source is on: the PC doesn't know what a song has before it asks. A part shows
  its time, no still. Pick another video shows for any song (the lookup still refuses what isn't
  one). Choices are kept for 2000 songs.

### MusicFork

- The default order is music video, Apple, Spotify, as SimpMusic asks Apple before Spotify.
- Each source has one switch and there are no master switches. The music video and Best part are off
  by default, as both ask YouTube. §13 rules 4 to 8 (mobile data, qualities, mode, artist art) are
  not there; the next two songs' loops are made ahead on an unmetered network only.
- Apple: SimpMusic's own album and song search, with §3 rule 10's length check on songs.
- Spotify: only with the listener's sign-in, no anonymous lookup; the match and the media check are
  §4 rules 4 and 6.
- The players draw their own backdrops, and the badge is plain text (§8 rules 1 and 2, §9 to §11
  don't apply).
- Best part: no beat grid; with no synced lyrics the part isn't snapped. The button always reads
  "Best part"; Your best part opens from the song's menu. Curves are kept in memory only. No Play
  from the best part.
- One song's canvas: a sheet, "Canvas on this song", with a switch for every source that is on
  ("Off hides it for this song only") and no Use row. A part shows its time.
- iOS makes no loops, so it has no music video canvas.

## 13. Settings

Reference: Metrolist's Artwork page,
`ML/commonMain/kotlin/com/metrolist/shared/ui/settings/AppearanceSettingsRegistration.kt`, with
`Settings.kt`, `SettingEnums.kt` and `SettingsFeatureControls.kt` (the source list). PC:
`src/plus/canvas-settings.js`. Phone: `CanvasSettings.java`. Where a setting is shown is each app's
own; what it does is the rule.

1. **[both]** Two master switches: **Canvas** (the music video and Spotify) and **Animated covers**
   (Apple). A source whose master switch is off is greyed out in the list and never looked up. The
   music video also needs music-video playback on, where an app has that switch. Both are on by
   default (Metrolist ships them off), on purpose.
2. **[both]** **Sources:** one row per source in the current order (music video, Spotify, Apple by
   default; §1), each with up and down to swap it with its neighbour and its own on/off switch.
   Turning a source off keeps its place in the order.
3. **[both]** How the two lists are stored and read:
   - the order: source names joined by commas; unknown names are dropped, a repeat counts once, and
     sources missing from it follow in the default order;
   - the sources on: empty means all on; all off is stored as `NONE` (read as none on), never as
     empty;
   - the ids are ours: `video`, `spotify`, `apple` (Metrolist: `YOUTUBE_MUSIC_VIDEO`,
     `SPOTIFY_CANVAS`, `APPLE_MUSIC`).
4. **[phone only: a browser can't tell mobile data reliably (Firefox has no
   `navigator.connection`)]** **Off on mobile data**, default off. When on and the network is mobile
   data, no canvas or animated cover is looked up or played, artist videos included.
5. **[both]** **Animated cover quality:** 360p, 720p (default), 1080p or Original; disabled while
   animated covers are off. Apple's HLS master list is read and the variant picked is the one with
   the most pixels (ties: the higher `BANDWIDTH`) whose shorter side is at most the cap (Original:
   no cap); when none fits, the one with the fewest pixels. Only trusted `.m3u8` variants count. The
   quality is part of the cache key (with `:tall` for the 3:4 clip).
6. **[both]** **YouTube canvas quality:** Auto, 2160p, 1440p, 1080p, 720p or 480p (default); the
   music video's stream is asked for at that height, Auto leaves it to the player. Changing it looks
   the song's video canvas up again.
7. **[both]** **YouTube canvas mode:** Clips (default) or Full video. Full video plays the whole
   music video, muted. Clips plays the part picked by §6-7, in place of Metrolist's 4 random 3000 ms
   parts.
8. **[both]** **Artist images** and **Artist videos** from Apple Music, for the artist page's
   header: two switches, both off by default (videos follow images until set), and an artist video
   quality with the same choices as rule 5, default 720p. Keyed by the storefront country and
   language, the artist's name, both switches and the quality.
9. **[both]** **Spotify sign-in:** one row under the Canvas switch: Sign in while signed out, and
   while signed in "Spotify connected" with Sign out (§4 rule 0). No password or cookie is typed
   into the app.
   - **[PC]** Connect opens open.spotify.com (or brings forward an open Spotify tab that is not in a
     container or a private window) and waits up to 2 minutes for the listener to sign in there.
     Upstream's pasted-cookie field is hidden, and the row shows no part of the cookie. Sign in and
     Sign out answer the add-on's own pages only, never a content script.
   - **[phone only]** A sign-in screen with Spotify's own login page (a web view); the `sp_dc`
     cookie is read from it once the listener is signed in, and kept in the app's private storage.
10. **[both]** A change to the order, the sources on, the mode, either quality or a master switch
    clears the "failed" marks, so the new choice is tried at once.
11. **[phone only]** Morphe's own Apple Music lookup is the phone's Apple source for the square art,
    where the Morphe build has one that takes the song's length (2.6.0 on); the phone's own lookup
    (§3) stays for the tall 3:4 clip and for a Morphe without it. Our source order and switches
    (rules 1-3) still decide when Apple shows; Morphe's own overlay is left out of our builds. (A
    base app's feature wins: `spec/README.md`.)

Cases: `settings` (`settingsOrder`, `settingsEnabled`, `appleVariant`).

## 14. Best part (Most replayed)

Reference: Prism `PR/BestParts.kt`, `PR/BestPart.kt` and its player (`PlayerControls.kt`,
`PlayerSheets.kt`). The same curve and chorus as the canvas (§6), used to jump in the song itself.

1. **[both]** The playing song's best part, in ms of the song: the listener's own (rule 5) if set;
   else the start of its most replayed stretch (§6 rules 1-8, the song's own curve); else its chorus
   (§6 rule 11); then snapped (rule 2). None for live streams, podcast episodes and local files.
2. **[both]** Snap: the lyric line starting within 4000 before to 1500 after the target that is
   nearest, a line after counting 1500 farther; the answer is that line's start − 250 (at least 0).
   Without such a line: the bar line before the target on the song's beat grid (first beat + whole
   bars of 4 beats) when its tempo is steady; else 1000 before the target (at least 0). An app
   without a beat grid for the song skips the bar step.
3. **[both]** The **Best part** button, under the seek bar: up while the best part is at least 3000
   ahead and the song is before min(max(30 000, the moment it became known + 15 000), 45 000). A
   click seeks to it; holding it (the PC: a right-click) opens Your best part. It reads **Your best
   part** with a filled flame when the listener set it.
4. **[both]** A mark on the seek bar at the best part, when it lies between 1% and 99% of the song.
5. **[both]** **Your best part**, per song and kept: it opens at the listener's own, else the
   automatic best part, else where the song is now; a bar to pick a moment, −5 s and +5 s, Now,
   Listen from here, Save; with one saved, Forget (worded "Back to the part people replay" when an
   automatic one exists). The saved one wins everywhere a best part is used.
6. **[both]** **Play from the best part** in a song's menu (not for episodes or live): plays the
   song from its best part, allowing 5000 to find it; without one, from the start, saying so.
7. **[both]** Curves are kept 30 days, a song without one 7 days; the next song's curve is fetched
   while one plays.
8. **[both]** A setting, **Best part button**, on by default: off, the button (rule 3) is not shown;
   the mark, Your best part and Play from the best part stay.

Cases: `snap`, `bestPartButton`.

## 15. One song's canvas (the song's menu)

Reference: Prism `PlayerOptions.kt`, `CanvasControls.kt`, `CanvasSongSheets.kt`,
`PR/canvas/ClipRepository.kt`, `PR/canvas/ClipFinder.kt`. PC: `src/plus/canvas-menu.js`. Phone:
`CanvasSongMenu.java`. What the listener says about one song's canvas, from the player's song menu.
Every choice is kept per song and makes the player look at the song's canvas again at once (as §13
rule 10).

1. **[both]** **Canvas** for this song (the loop from the music video), a switch: shown while Canvas
   and its music video source are on, for a song (§5 rule 7) that has a loop, and it stays after it
   was switched off for the song (the only way back). Off: no music video is looked up or shown for
   the song; the next source in the order shows.
2. **[both]** The same switch for **Spotify canvas** and **Animated cover** (Apple), each shown
   while its source is on, for a song that has one, and kept after it was switched off. With
   Spotify's canvas and the loop both there, only the one that shows is checked; turning the other
   on makes it the song's choice (rule 7).
3. **[both]** **Pick another part**: shown while the song's loop from the music video shows. It
   offers the part playing (marked) and up to 4 others: the runners-up of §7 rule 7 at least 15 000
   from the loop's start, each as a still (the storyboard frame nearest its start) or its time
   ("1:04").
4. **[both]** A part picked: the loop becomes 8000 from its start, in the same video, cut to the
   real frames when it is next made (§7 rules 9-11). It is the listener's: a new lookup never moves
   it while its video still passes. The part it was takes the picked one's place among the others;
   picking the part already playing only marks it as the listener's.
5. **[both]** **Pick another video**: shown for a song while Canvas and its music video source are
   on and the loop isn't switched off for the song, also when the song has no loop yet. It offers up
   to 10 videos: YouTube's own pairing first (none signed out, §5 rule 6), then what a video search
   for `title artist` finds, in its order, nothing judged, none the listener turned away (rule 8).
   Each shows its picture (`https://i.ytimg.com/vi/<id>/mqdefault.jpg`), title and who posted it;
   the one in use is marked. None: "No videos found for this song".
6. **[both]** A video picked goes through the gate as the song's own (§5 rule 11): only what can't
   make a loop refuses it (not playable, no stream, a still), and then the song keeps what it had
   and the listener is told "That video can't make a loop". Taken, it is the listener's: every later
   lookup asks it first, as it is, and the song uses its music video even where another source comes
   first.
7. **[both]** **Use** (the song's source): for a song with both a loop and an animated cover (or
   Spotify canvas), neither switched off for it: which of them it shows, kept for the song over the
   order of §13 rule 1.
8. **[both]** **Not this video**: shown while the song's loop from the music video shows. That video
   goes on the song's list of turned-away videos for good: no lookup takes it again and Pick another
   video leaves it out; the loop and the files kept of it go; the song shows the next source. The
   lookup that follows leaves the turned-away videos out of the results and may find another.
9. **[both]** What is kept for a song: its switches (rules 1-2), its picked part and picked video,
   its turned-away videos and its Use. A song nobody chose anything for keeps nothing. The loop made
   for a choice is its own cache entry, so going back to an earlier choice finds that loop again.
10. **[both]** **Reset this song's canvas**: shown only while the song has any choice of rule 9 (a
    switch off, a Use, a picked part, a picked video or a turned-away video). It forgets them all at
    once: the song keeps nothing, and its canvas is looked up again as for a song nobody chose
    anything for (the official video and its default part come back), and the row goes away. Without
    it, Not this video and a song's picks have no way back.
11. **[all]** The wording: a lone switch would read like a copy of the menu's switch for all songs.
    The dialog's title is **This song only**. Each switch of rules 1-2 reads "<source> on this song"
    (Music video, Spotify canvas, Animated cover), with the line under it
    "Off hides it for this song only. <the switch for all songs> in the menu is for all songs." Each
    app names its own switch and place: the phone's menu switches ("Animated covers" for the
    animated cover); the PC's panel ("Canvas" for the music video and Spotify canvas,
    "Apple Music Animated Artwork" for the animated cover, and "in the panel" for "in the menu").

Cases: `songMenu` (which rows show), `pickPart` (the parts after a pick), `videoChoices` (the list
offered), `songReset` (when Reset shows).
