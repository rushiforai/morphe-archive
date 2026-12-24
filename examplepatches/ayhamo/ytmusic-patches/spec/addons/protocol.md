# Addon protocol

What the apps send to and expect from a music addon. It is the protocol existing addons already
speak, so they, including our three TorBox addons, work unchanged. Where our apps do something the
protocol doesn't ask for, it is marked **(ours)**.

Tags: **[all]** is all three apps, **[phone only]** is Morph, **[PC only]** is the extension. "The
phone" is Morph and "the PC" is the extension; MusicFork, which runs on the phone and on the PC, is
named where a rule holds for it or where it differs.

An addon is an HTTP(S) server with three GET endpoints that return JSON. Parse leniently: ignore
unknown keys, allow nulls, coerce values.

Regular expressions here are JavaScript's: `\s` matches Unicode white space, while `\w`, `\d` and
`\b` are ASCII only. A port in another language must match that. In Java/Kotlin, `\s` is ASCII
unless `UNICODE_CHARACTER_CLASS` is on, and that flag also widens `\w`, `\d` and `\b`; so spell out
the Unicode spaces in place of `\s` instead.

## 1. Requests, all endpoints

Headers:
- `Accept: application/json`
- A browser User-Agent, never a music app's **(ours)**. Some addons refuse requests by the app name
  in the User-Agent; a browser's is accepted everywhere. On PC nothing is overridden and there is no
  setting for it: the extension's background fetch sends Firefox's own UA. Where a client must set
  one (the phone, MusicFork), use a browser's, e.g. Firefox
  `Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:159.0) Gecko/20100101 Firefox/159.0`, Edge
  `Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36 Edg/157.0.0.0`.
  Cloudflare may still refuse node by its TLS/HTTP2 fingerprint, so judge an addon from the browser,
  not node.
- Nothing else: no Origin, no Referer, no cookies (`credentials: omit`), no app's own sign-in
  headers.
- The audio file request sends only the headers the `/stream` answer supplies (§4 `headers`, without
  any `User-Agent`, `Range` or `Accept-Encoding` of the addon's: one fixed UA, and ours), plus our
  `Range` where one is used (the probe; a ranged download), always with `Accept-Encoding: identity`
  (a compressed answer's sizes would be the compressed ones). The Fetch standard adds that header to
  every request with `Range` (browsers and node alike), so on PC nothing sets it by hand; a client
  outside fetch (OkHttp) sends it itself.
- Links hold their owner's token. Wherever a link could show (logs, errors, health, the popup, what
  the page gets, test output), only its host appears.
- `https` only. Plain `http://localhost` and `http://127.0.0.1` links are allowed on PC for the
  local mock server in tests; the phone and release builds accept `https` only.
- **Redirects**: every hop goes to `https` and never to this machine. The phone and MusicFork follow
  them by hand (at most 5) and check each hop before connecting. Firefox checks each hop before its
  request is sent; the Chromium build can't, so its fetch checks the final URL before any of the
  answer is read. A refused hop is the same refusal as a refused final URL: the probe refuses the
  row, the file and HLS/DASH downloads answer `refused` so the next row opens (8.1.4), and the
  search or `/stream` answer counts as an error, not the addon being down. A hop that passes keeps
  the addon's own headers (§4 `headers`), since an addon's CDN may need them; `Authorization` is
  dropped on a cross-origin hop.

Every search and stream request carries these query parameters, percent-encoded, in this order:
1. Each declared setting default, `key=default`.
2. `quality=`:
   - lossless tier (the best): the user's pick if the manifest still lists it, else the first
     option;
   - Hi-Res or CD tier **(ours)**: the first option whose value or label names it (`hi-res`,
     `24-bit`, `192 k`, `96 k`; `CD`, `16-bit`, `44.1`), else (CD) an option called `lossless`, else
     the first option;
   - other tiers: an exact option match, else the first option containing `low|96|128|min` (LOW) or
     `high|320|normal|standard` (HIGH), else the first option (LOW: else the HIGH one, else the last
     option **(ours)**);
   - no quality setting declared: the tier name `LOSSLESS`, `HIGH` or `LOW` (Hi-Res and CD send
     `LOSSLESS`).
   This overrides any declared quality default.
3. `atmos=`: not sent. The apps play stereo **(ours)**. An addon that declares an `atmos` setting
   (NullBeat: a toggle, default true) gets `atmos=false` in its place, overriding the default
   **(ours)**. Morph and MusicFork, on the phone only: with the Dolby Atmos switch on (off by
   default, shown only where the phone lists a Dolby decoder), the search and an Atmos row's
   `/stream` send `atmos=true`; a stereo row's `/stream` still sends `atmos=false`. See §3a. The
   extension never sends `atmos=true`.

Timeout: 45 s for the whole call, connect to last byte. TorBox-backed addons can take 20–32 s on a
cold cache.

## 2. `GET {base}/manifest.json`

| Field | Type | Default | Meaning |
|---|---|---|---|
| `id` | string | required | Blank means "not an addon manifest". |
| `name` | string | `id` | Display name. |
| `version` | string | "" | Shown as "name vX". |
| `resources` | string[] | [] | Case-insensitive. Usable when empty or it contains `search`. Non-empty without `search`: unsupported. |
| `settings` | `[{key, default, options:[{value,label}]}]` | [] | Values are JSON primitives, sent as strings. |
| `settings[key=quality]` | | | Its options are the quality picker, shown only with 2+ options. A pick that is no longer listed falls back to the first option. |
| `allowDownloads` | flag | true | false: never used for downloads (Morph and MusicFork; the extension doesn't download). |
| `limits` | `{streamsPerMinute, uncachedPerHour, cachedMarker}` | 5, 60, `cached` | Optional. See 4a. |
| `checkValidLossless` | flag | false | Ignored **(ours)**: no output-device check, the addon is asked like any other. |
| any key ending in `Auth` | flag | false | **[all]** Unsupported: the addon only works in its own signed app. The rule: a key at the manifest's top level whose name ends in `Auth` (exact case, whatever stands before it), read as a flag like the others (`true`, 1, "1", "true", "yes", "on"); any other value doesn't count. Such an addon can't be added ("only works in its own app"); one already in the list is skipped with that reason, which is not a failure, so there are no retries. |

Flags: a JSON boolean as is; `"1" "true" "yes" "on"` true, `"0" "false" "no" "off"` false; other
numbers true when non-zero; anything else the default.

Base URL: trim, strip a trailing `/`, drop a final `*.json` segment, keep everything else including
token path segments (`https://host/{token}`). Two addons are the same when scheme and host match
case-insensitively and the path matches exactly.

Discovery from a pasted URL: if the path ends in `.json`, try it, then `{base}/manifest.json`;
otherwise `{url}/manifest.json`, then the URL. A body with a `resources` array, or `id` plus
`name`/`version`, is a manifest. Last resort: `GET {base}/search?q=music`; on success use
`{id: base, name: host, resources: [search, stream]}`.

Cache the manifest 10 min and re-read its policy fields before each search and stream.

## 3. `GET {base}/search?{settings}&title=…&artist=…&q={query}`

- `q`: the trimmed query; a blank query sends nothing.
- `title`, `artist`: the queue item's raw title and artist, trimmed, each sent only when known, when
  matching a known song (`q` mixes title and artist, so an addon can't tell two recordings of one
  title apart). Not sent for a typed search. An addon that doesn't read them ignores them.
- Queries, tried in order until one matches (see 7): `"{searchable title} {primary artist}"`, then
  the title alone.
- Response `{"tracks": [ … ]}`, row order kept. Keep the first 15 rows for matching.

| Row field | Notes |
|---|---|
| `id`, `title` | Required. |
| `artist`, `album` | |
| `duration` | Seconds, may be fractional. |
| `artworkURL`, `albumArtworkURL` | |
| `format`, `audioQuality` | Text the tier is read from: FLAC/ALAC/WAV/hi-res/16- or 24-bit → LOSSLESS; low/128/96/64 → LOW; 320/MP3/AAC/Opus → HIGH. |
| `audioMode`, `audioModes[]`, `atmos`, `isAtmos`, `isAtmosOnly` | Atmos when `atmos`, `isAtmos` or `isAtmosOnly` (NullBeat's flags) is true or the text matches `atmos|dolby|eac3[_-]?joc|ec-?3`. We skip Atmos rows **(ours)**: a different mix from YouTube's stereo track breaks the alignment, and Firefox can't decode E-AC-3. |
| `explicit` | Optional; used by matching when present. |
| `isrc` | Optional. When both sides have one, an equal ISRC is the match **(ours)**; see §7, ISRC first. |
| `streamURL` | Optional fallback when `/stream` fails. |

## 3a. Dolby Atmos on the phone (ours)

The extension stays stereo: Firefox can't decode E-AC-3, and nothing in this section applies to it.

On the phone, Morph and MusicFork have a Dolby Atmos switch, off by default. It does anything only
where `MediaCodecList` lists a decoder for `audio/eac3-joc` or `audio/ac4`. With it on:
- Searches send `atmos=true` (§1). Rows read as Atmos (the §3 table) are no longer refused. They go
  through the same §7 rules (ISRC first, the matcher, the length slack, previews) as a list of their
  own, at most 1 per addon (with 3 stereo rows that is 4 `/stream` calls, inside the default 5 a
  minute). The queries go on until the stereo rows match too, so an Atmos row that fails still has a
  stereo fallback.
- Atmos rows go first: every addon's matching Atmos rows in priority order, then every addon's
  stereo rows in priority order as before. A stereo row from the first addon therefore comes after
  an Atmos row from the third.
- An Atmos row's `/stream` sends `atmos=true`. An Atmos answer (the §3 pattern, or a `codec` of
  `eac3` or `ac4` alone) is taken and marked Atmos; the probe treats it as lossy (64 kbps floor). A
  stereo row's `/stream` sends `atmos=false`, and an Atmos answer to it is still a miss.
- Before the probe, the stream's codec is matched to a decoder: `eac3_joc`, `eac3`, `ec-3` →
  `audio/eac3-joc`; `ac4`, `ac-4` → `audio/ac4`; no codec stated → any Atmos decoder. A codec the
  phone can't decode is passed over with "no decoder on this phone", and the next row is tried.
- Playback is the same as for any file (§8). The file is fetched, decoded by the decoder that plays
  it, fitted to YouTube's audio and levelled. The decoder's Atmos render is 2-channel PCM, so the
  fit, the gain and the mix decks read it unchanged.
- An Atmos file is usually its own mix, so its fit to YouTube's audio finds no match. It is not
  refused. Its decode is kept while the stereo rows are tried (one at a time: a later addon's Atmos
  row is passed over while one waits), and the first stereo row that fits places it:
  - The fine fit (the 1 kHz waveform) scans ±0.11 s around the stereo file's offset, in 4 windows of
    20 s spread through the song. Where the 4 agree within 5 ms (MusicFork: each within 2.5 ms of
    their median), their median is the Atmos offset; otherwise the stereo offset is used as it is.
    The envelope's coarse fit is skipped: across two mixes it lands tens of ms off.
  - The Atmos file is still refused for its length (the slack, against the offset it gets), and then
    the stereo file plays.
  - The stereo file is deleted and the Atmos one plays. When no stereo row fits, the Atmos file is
    deleted too.
- **[phone only]** Our player plays our own decode, not the addon's file. The 2-channel render the
  fit read is written as a 16-bit WAV with the gain in its samples, and that WAV is what plays (a
  saved Atmos download is decoded to a WAV in the cache when it loads). YT's player decoding the
  E-AC-3 itself plays it tens of ms ahead of that decode, by a different amount after each seek, and
  quieter, so the hand-overs to the mix decks would jump and step in level. MusicFork plays the
  addon's file in its own player.
- Level: the gain comes from the Atmos file's own loudness. Atmos mixes are mastered far quieter
  than YouTube's audio.
  - **[phone only]** An Atmos file's boost goes up to +14 dB, under a look-ahead limiter, in the
    WAV. MusicFork: up to +14 dB too, under the limiter in its player.
  - **[PC only]** No Atmos plays on the PC. Its boost, for every addon file, is at most +6 dB, kept
    at or under -1 dBTP (offset-map.md, Level).
- The quality badge reads "Dolby Atmos" when the renderer's input format is `audio/eac3-joc` or
  `audio/ac4`, or when it is PCM from our WAV of such a decode. Plain E-AC-3 without objects is not
  Atmos. The badge's icon is `ic_dolby_atmos` (the double-D).
- Switching it off hands Atmos audio back to YouTube's player at once. Prepared Atmos files are
  dropped, and the songs are asked again in stereo. Downloaded Atmos files stay.
- **[phone only]** Downloads: the popup's quality row gains Atmos (only with the switch on). It asks
  for Atmos rows only (`atmos=true`, the addon's best quality) and checks the bytes for an MP4 with
  an `ec-3` or `ac-4` sample entry. When no addon has it in Atmos, it steps down to Best, then
  Hi-Res, then CD. An Atmos file is never reused for a stereo download of the same ISRC, or the
  reverse.

## 4. `GET {base}/stream/{trackId}?{settings}`

`trackId` is percent-encoded as one path segment.

| Field | Notes |
|---|---|
| `url` | `https` only: any other link is a miss (`not https`) and is never probed. (PC tests: plain `http` to 127.0.0.1 or localhost.) |
| `format`; `quality` / `streamQuality` / `audioQuality` | Quality text. |
| `codec` / `fileCodec`; `container` / `containerFormat`; `mimeType` | |
| `manifest` / `mediaType` | `none`, `hls`, `dash`. |
| `encrypted` | Refuse unless false, `"none"` or blank. |
| Atmos | Refuse a stream whose `codec`, `audioMode`, `format` or `quality` reads as Atmos (same pattern as the rows): an addon may answer Atmos for a row that didn't say so **(ours)**. Phone with the Dolby Atmos switch on: an Atmos answer to an Atmos row is taken (§3a). |
| `sampleRate` | Hz; under 1000 means kHz. |
| `bitDepth` | |
| `bitrate` | Over 3000 means bit/s, else kbps. Absent: 320 for HIGH, 128 for LOW. |
| `headers` | Optional object of header name → string (a number is sent as text). Sent with the audio file request (and its probe), and nothing else is. Invalid names, other values, and `User-Agent`, `Range` and `Accept-Encoding` (any case) are dropped. |
| the `cachedMarker` field (default `cached`) | A true flag: the file came from the service's cache and doesn't count against the uncached limit (4a). |
| `error` | Logged; the answer is a miss. |

Transport: from the URL's path extension and the answer's format fields only (`format`, the quality
text, `codec`, `fileCodec`, `container`, `containerFormat`, `mimeType`, `manifest`, `mediaType`),
never from words inside the host, the query or a token. HLS when the path ends in `.m3u8` or a field
has the word `hls` or `m3u8` or contains `mpegurl`; DASH when the path ends in `.mpd` or a field has
the word `dash` or `mpd` or contains `dash+xml`; else a progressive file (so `/Dashboard.flac` and
`?t=…mpd…` are files). Missing numbers are read from the quality text: `([\d.]+)\s*kHz`,
`(\d{1,2})\s*-?bit`, `(\d{2,4})\s*kbps`.

Codec, first that applies: stated codec; container (flac/wav/mp3/aiff); MIME subtype; `flac` if the
text says lossless; the URL's extension when it is an audio one (flac, mp3, m4a, aac, ogg, oga,
opus, wav, aif, aiff, alac).

HLS and DASH: played by all three apps (§8.1.5). Such a row gets no range probe (§7): a playlist's
size says nothing of the song's length.

On a 404, a blank `url` or an `error`: use the row's `streamURL`, else the next source.

## 4a. Stream limits

TorBox-backed addons allow about 5 `/stream` calls a minute and 60 uncached an hour. Per addon, the
client counts its `/stream` calls over the last minute and its uncached answers over the last hour,
against the manifest's `limits` or those defaults. A call over either count is not made: the row is
skipped with "stream limit, free in N s", which is not a failure (health untouched). On the phone
and in MusicFork, a song that gets no file while a limit was hit is tried again after 60 s, not
after the 10 min a failed song waits **(ours)**. A cached `/stream` answer (6) costs nothing.

A 429 on `/stream` is not retried. The client learns from it: from then on the per-minute count is
the number that got through before it (at least 1), and no `/stream` call goes to that addon until
`Retry-After` (default 60 s) has passed.

So `/stream` is never spent on speculation: the look-ahead for the next song is search only (8), and
`/stream` is called just before the song is needed: from 25 s before the transition (§8.1.3).

## 5. Status codes

| Answer | Meaning |
|---|---|
| 2xx with a body | OK. A blank body is an error. |
| 404 | A miss, not a fault. Not logged; next source. (A manifest 404 is an error.) |
| ≥ 500 | Down for now. |
| 429 | Wait `Retry-After` (seconds, may be fractional), else 500 ms << attempt, clamped to 0.5–8 s. After 2 retries give up. Every later request to that addon waits out the same quiet window. On `/stream`: no retry, see 4a. |
| other 4xx | Permanent error. |
| 200 with `error` | A miss. |

## 6. Caching

Identical calls in flight share one request (optional for a client whose cache already covers
repeats). Manifest 10 min, search 10 min (key `query|params`, so title and artist are part of it),
stream URL 5 min. Empty `tracks` are cached; failures, 404s included, are not, nor is a `/stream`
miss (an `error`, a blank or refused `url`): it may be asked again. At most 128 entries. "Upgrade
quality" clears a song's search and `/stream` entries, empty ones included (§8.1.7). The audio
itself goes to the persistent addon cache (§8.1.6).

## 7. Matching a YouTube Music song to addon rows

`spec/addons/matcher-cases.json` holds cases with their answers; every port must reproduce them
(`scripts/addon_matcher_fixtures.mjs`).

Title:
1. NFKC, lowercase, `&` → "and", CJK brackets → `()`.
2. Up to 3 passes over bracketed asides: neutral (`album version`, `original mix`, `radio edit`),
   versions (remix, live, acoustic, instrumental, karaoke, cover, edit, version, mix, sped, slowed,
   part, pt), or context (other words over 2 letters, minus noise: official, video, audio, lyrics,
   remaster(ed), explicit, deluxe…).
3. Up to 3 passes over ` - ` and `|` tails; keep the head unless the head is just the artist.
4. Strip `feat|ft|featuring|with …`. Drop trailing noise words; trailing
   instrumental/karaoke/acapella/remix/rmx/nightcore move into versions.
5. Core: CJK titles without spaces and punctuation; otherwise the words joined and folded (`ı` →
   `i`, NFD, combining marks dropped). Artists are folded the same way.

Score of a row (null = refused):
- Title must match: equal cores, equal romaji, a translation match, or one core containing the other
  when both are over 3 characters.
- Version sets must be equal (album no-vocal markers count: instrumental, karaoke, acapella,
  backing, stems).
- Artist: names split on `, & / ; · | 、 ， ×`, and, x, vs, feat, ft, featuring, with. Two names match
  when one is a contiguous word run of the other. Exact set +25; any shared name +10; none: −30,
  allowed only when the target is not a video and the lengths agree within 2 s.
- Length: within 3 s +40, within 30 s +15. A row with a shared artist may be up to 90 s off at 0
  points (a music video's intro and outro; YouTube doesn't flag videos reliably, so this holds for
  every shared-artist row). Otherwise refused. Unknown length: 0.
- Album equal after normalising: +35. Explicit flags both known: equal +20, unequal refused. A
  shared context word: +20. Base 100.
- Ranking: if any accepted row shares an artist, rows without one are dropped. Sort by score; ties
  keep the addon's order.
- **[all] Mashups (ours).** When the YouTube title is a mashup or medley, the "one core contains the
  other" branch doesn't apply (the cores must match by one of the other ways) and the credit
  override doesn't either (the row must share an artist). A mashup: a `mashup`, `mash-up` or
  `medley` word anywhere in the title, or, in one part of it (bracketed asides and ` - ` parts
  apart, a part that is just the credited artist skipped), two or more pieces joined by ` x `,
  ` × `, ` vs `, ` vs. ` or ` / ` (spaces around), none of them the credited artist. A piece that is
  the credited artist makes it a credit ("Sigala x Ella Eyre - Came Here For Love" by Sigala x Ella
  Eyre), not a mashup. A title taken for a mashup by mistake ("Generation X Anthem" style) only
  makes its match stricter, never lets a wrong row in. (Without this, "LET ME LOVE YOU x GATA ONLY"
  takes "Let Me Love You" by its title alone.) Cases: the three `(ours, mashups)` cases in
  `matcher-cases.json`.
- **[all] Credit versions (ours).** A bracketed aside of a row's title that is "Version" after
  nothing but words of that row's own artist credit (` x `, `and`, `vs`, `the`, `with` and `feat`
  between them allowed; accents aside; none of them a version or noise word, so "(Karaoke Kings
  Version)" stays a karaoke take) names who sings the release and is not a version mark: "Mi Chico
  (Jason Derulo x Melody Version)" by DJ Goja, Jason Derulo & Melody is the song YouTube calls "Mi
  Chico (Official - Jason Derulo x Melody)" by DJ Goja. Each of those names must also be in
  YouTube's title or artist credit: against YouTube's "Dream On Me (Official - Suzy)" by Lumen,
  "(Suzy Version)" is the song and "(Baekhyun Version)" another release, and a YouTube side that
  names no one ("Dream On Me") takes no credit version. Any other word in it keeps it a version ("…
  Version Sped Up", "… Dance Tutorial Version", "Taylor's Version"). Cases: the six
  `(ours, credit versions)` cases in `matcher-cases.json`.

ISRC first **(ours)**:
- **[PC only].** The phone has no ISRC source: its lyrics come from Morphe, so it has no lyrics
  lookup to learn one from, and it sends no request just for one. MusicFork's matcher has the rule,
  but the app hands it no ISRC. Without one the title/artist/length matcher decides.
- **The song's ISRC.** YouTube Music's answers (player, next, browse) carry no ISRC. A client uses
  the ISRC it already learned for that song from its lyrics lookup: a recording match (BiniLyrics
  identify) or an ISRC-filed lyrics document (lrc.red). It keeps them in memory, per video id, for
  at least the last 100 songs. It sends no extra request just to get an ISRC.
- **When ISRC-first applies.** In every match made for a song: the race at the song's start, the
  upgrade pass, a replay and a download. It applies when both the song and the row have an ISRC.
  Both are normalised to 12 characters, upper case, separators dropped. Rows whose ISRC equals the
  song's are opened first, in the addon's order. An ISRC match still answers to the length rule, so
  a wrong-edit lyrics match can't open a file of another length.
- **No ISRC.** If either side has none, the rule is skipped and the title/artist/length matcher
  decides. The race at the song's very start can run before the lyrics lookup has finished; it then
  matches without an ISRC, and the upgrade pass that follows has it.
- An ISRC learned between the look-ahead's search and the `/stream` call is used: the rows are
  matched again with it, from the cached search answers, so no addon is asked twice.

Then, before playing a row **(ours)**:
- Length within the user's slack (default 5 s, 0–10) of the YouTube song for playback, ±2 s for
  downloads. Rows within 3 s are preferred.
- Preview check: refuse a row ≤ 35 s when the song is > 45 s, and probe the stream with
  `Range: bytes=0-0` (4 s timeout; a progressive file only, not an HLS or DASH row, §4). From
  `Content-Range` or `Content-Length`, max length = bytes·8 / (floor·1000), floor = 200 kbps for
  lossless, else min(stated kbps, 64). Refuse when that is shorter than the song minus the slack. An
  unmeasurable file is not refused.
- Open at most 3 rows.

These rules, and the tier, kbps, probe, parameter, stream-answer and base-URL readings, are data in
`spec/addons/pick-cases.json`, which every port's tests read.

## 8. Playback

Each rule says who follows it (the tags above). The PC doesn't stream: it keeps its whole-file deck
(8.6) and takes every rule that doesn't need streaming.

### 8.1 Getting the audio

1. **[phone only]: progressive streaming.** The file is read in 1 MB ranges through the disk cache
   (rule 6), 8 MB ahead of the play position; playback starts once 500 ms is buffered. MusicFork
   streams too, through its own players.
2. **[PC only]: the whole file.** The background fetches the opened row's file (at most 300 MB, 120
   s) and hands the page its bytes; the page decodes it all (Web Audio) for the deck, the full fit
   and the measured level.
3. **[all] Read-ahead: only near the transition.** The next song's addon is searched as soon as it
   is known (FIND: manifest, search, pick; no `/stream`, §4a). Its `/stream`, probe and audio are
   fetched only from 25 s before the transition (the mix-out, or the song's end), never earlier. The
   playing song's are fetched when it starts.
4. **[all] Race the addons.** The ranked addons are asked in parallel, each with its own rows in its
   own order (§7); the first acceptable answer wins, and when two are ready together the
   higher-ranked addon wins. Then the losers stop: an addon still searching sends no `/stream`,
   because each `/stream` can add the song to the user's debrid account (TorBox shows one entry per
   addon). A `/stream` already sent runs out; no app aborts it. **[all] A refusal doesn't end the
   race:** a won answer refused at any later check (the PC's fit, the phone's window check) passes
   to the next ready row or lane, the refused row's addon keeping its other rows; YouTube's audio
   plays only when none passes. "Refused" is per row and per song: that row isn't opened again for
   the song, its cached file included (rule 6), and other songs aren't affected. YouTube's audio
   plays meanwhile, until a copy that passes takes over. A file in the persistent cache (rule 6) is
   ready at once, so it wins even over a higher-ranked addon that isn't cached; when it is below
   what that addon may offer, the upgrade pass (8.2.1) still runs.
5. **[all] HLS and DASH** rows are played. MusicFork plays them as streams. The PC and the phone
   (whose player takes progressive files only) put the stream together into one file and treat it
   like any whole file (rule 2), so the fit and the decks are the same
   (`src/addons/stream-assemble.js`; `addon_stream_tests.mjs`):
   - HLS: from a master playlist, the best audio rendition, else the best variant (audio-only first,
     then by `BANDWIDTH`); then its media playlist. fMP4 segments: the `#EXT-X-MAP` init and the
     segments, joined in order (a fragmented MP4). MPEG-TS segments: the audio stream taken out of
     them, ADTS AAC (`.aac`) or MPEG audio (`.mp3`). Packed ADTS or MP3 segments: joined without
     their ID3 tags. `#EXT-X-BYTERANGE` is read.
   - DASH: the best audio Representation by `bandwidth`; its segments from `SegmentTemplate`
     (`$Number$`, `$Time$`, `$RepresentationID$`, `$Bandwidth$`, with or without `SegmentTimeline`),
     `SegmentList`, or one file (`SegmentBase`, or a `BaseURL` alone); the init and the segments
     joined.
   - Dolby codecs (`ac-3`, `ec-3`, `ac-4`) are passed over: a browser can't decode them.
   - Every request: the stream answer's headers only (§1), no credentials, 30 s each, 4 at a time.
     The whole download keeps rule 2's limits (300 MB over all segments, 120 s).
   - Refused like a bad fit (8.1.4), so the next row opens: encrypted (an `#EXT-X-KEY` or
     `#EXT-X-SESSION-KEY` not `NONE`, SAMPLE-AES, `ContentProtection`), live (no `#EXT-X-ENDLIST`,
     an MPD of type `dynamic`), more than one init segment or `Period`, Dolby only, segments it
     can't read, and a link or a redirect off `https` or to this machine (§1, as the file download).
   - A malformed manifest is refused the same way, never failed (a failure would end the song's
     rows): an empty or backwards byte range (`#EXT-X-BYTERANGE` of length 0, a DASH `range` whose
     end is before its start), an `#EXT-X-MAP` without a `URI`, a `SegmentTemplate` that makes no
     segments, a character reference past Unicode (over U+10FFFF), and any other error thrown while
     reading the manifest.
   - One segment that fails or is refused stops the others still in flight at once, rather than each
     at its own 30 s limit.
6. **[all] A persistent addon cache** of audio across plays, with a size setting (default 512 MB),
   least recently played dropped first. A replay reads it, with no `/stream` call. Its key is the
   addon, the row and the quality, never the file URL (it holds a token). MusicFork has no such
   cache: it keeps only the last few opened files, until it closes, so a later replay asks the
   addons again.
   - **[all] Never a manifest.** An HLS playlist or a DASH manifest never goes through the audio
     cache: it is never kept in it, and nothing in the cache answers a manifest open (a manifest
     read through the song's cache key can come back as the song's cached audio). Two cases, kept
     apart:
     1. **A row announced as HLS or DASH** (§4, its transport) is opened from its own URL, never
        through the cache. A file put together from it (rule 5) is not kept either: such a row is
        fetched from its URL on every play.
     2. **A file answer that is a manifest** (a row announced as a file whose answer's
        `Content-Type` is an `mpegurl` or `dash+xml` one, or whose first bytes are `#EXTM3U` or an
        `<MPD` tag in any case, after an optional BOM, XML header, comments or doctype): **[all]**
        it is refused like a bad fit (8.1.4), never played, never kept, and never replayed from its
        URL as if it were audio; the next ready row or lane opens, and YouTube's audio plays
        meanwhile. The cache drops one it finds instead of serving it.
7. **[all] "Upgrade quality"** (a per-song action) clears that song's cached search and `/stream`
   answers (§6), and its empty answers too, then asks again. Its files in the persistent cache (rule
   6) go too, or the replay would bring the same file back.
8. **[phone only] Network quality.** Two settings, Wi-Fi and mobile data, both default Lossless. A
   tier below Lossless means addons are off on that network (YouTube's audio plays). **PC:** none; a
   browser can't tell mobile data (Firefox has no `navigator.connection`).

### 8.2 Choosing what plays

1. **[all] A lossy floor.** An addon copy replaces YouTube's only when it is lossless (or Atmos,
   phone only), or lossy at 96 kbps or more over what YouTube plays now (160 kbps when that is
   unknown). A lossy copy that plays is followed by a lossless pass: the addons are asked again for
   a lossless row, and a lossless copy found replaces it the same way.
   - **The upgrade pass after a cached copy.** A copy that won because it was cached (8.1.4, 8.1.6)
     and is below the tier asked is followed by the same pass, asking only the addons ranked above
     the one it came from (**PC:** after first looking in its persistent cache at any rank for a
     better kept copy). Quality order: lossy < lossless up to 16-bit/48 kHz < Hi-Res (over 16-bit or
     over 48 kHz); "below the tier asked" means lossy for Lossless/CD, and anything under Hi-Res for
     Best or Hi-Res. A copy found replaces it only when it is higher in that order, through the
     window check; it then goes into the cache under its own key. A cached copy at the tier asked is
     kept, so a replay spends no `/stream` call.
2. **[PC only] ISRC first** (§7) in every match: the race at the song's start, the upgrade pass, a
   replay and a download.
3. **[all] The window check** (`offset-map.md`) before any copy replaces YouTube's: no match, the
   song stays on YouTube; a match, its offset is applied. A full fit counts (the PC).
4. **[all] Level:** `offset-map.md`, Level.

### 8.3 The swap

1. **[phone only]: the audition.** At the current position, the client warms 1 MB of the copy, then
   buffers 12 s and at least 1 MB, and checks the decoder's MIME against the stream's. The 12 s are
   the window the check reads. Then it swaps at the same position, plus the offset, with a short
   cover crossfade; then it watches the copy's length for 10 s: a copy whose length breaks the slack
   (§7) hands back to YouTube. MusicFork: a second, silent player starts the copy, is brought into
   step with the playing one, and the two crossfade in 120 ms; more than 12 ms apart after its
   corrections, YouTube goes on.
2. **[phone only] Mix decks** come from YouTube's copy; after a mix, the hand-over to the streaming
   addon player is 250 ms.
3. **[PC only]: the deck.** 8.6.

### 8.4 The addon list

1. **[all]** Each addon: on/off, reorder, its manifest name and its health. Never its link or token
   (§1).
2. **[all]** A quality picker per addon, from its manifest's `quality` setting (§2), shown when it
   lists 2 or more options.
3. **[phone only] Downloads:** Wi-Fi only by default (a setting); the search asks at the tier that
   will be streamed. Downloads also follow the addon "Off on mobile data" switch, as playback does:
   while it is on, no download goes to the addons over mobile data. MusicFork saves only lossless
   (or Atmos) copies, and asks before it uses mobile data.

### 8.5 By design

A browser User-Agent (§1), Atmos off by default (§3a), and the music-video length slack (§7) stay.

### 8.6 The PC as built

- **[PC only] YouTube first, with a deck.** The `<video>`'s source is never swapped: YouTube's
  player depends on it (MediaSource, seek, next, history). YouTube starts the song as always. The
  addon's file is fetched whole, fitted to YouTube's audio (`offset-map.md`, Full fit) and played by
  a deck on YouTube's clock, with YouTube muted underneath and a short crossfade at the take-over.
  On any failure mid-song the deck hands back to YouTube, which is at the same spot. The fit reads
  YouTube's audio from Automix's download, so on PC addons need Crossfade and Automix on.
- **The take-over from YouTube's sound** happens only where YouTube's output is matched on the file:
  its last 0.25 s against the file, ±0.35 s around YouTube's time. YouTube's time alone can be ~0.1
  s off what is heard, a small cut or repeat that nothing later puts right. A quiet stretch is
  waited out; no match in 20 tries, 0.25 s apart (5 s), leaves the song to YouTube. Only a muted
  YouTube, or no output to read, takes over by YouTube's time.
- **After a pause, a seek or a stall** the sound goes back to YouTube, the deck waits for 0.4 s of
  YouTube's new sound and takes over again by the same rule. Nothing is silent meanwhile.
- **Automix on addon audio.** The analysis and the plans stay on YouTube's audio; every song time is
  mapped through the offset map. The outgoing tail, a blend's incoming deck and both loop decks play
  the addon's file wherever a copy is ready. A take-over started by a mix keeps the mix's schedule:
  until 1.5 s after it, the player's state doesn't move the deck. Filters at rest sit at 0 Hz and
  Nyquist, which pass the samples unchanged; 20 Hz / 20 kHz would still filter every song.
- **A refusal (8.1.4)** is a file that doesn't fit, doesn't decode, is a manifest (8.1.6), or can't
  be put together (8.1.5). At most 4 more files are tried per song (MusicFork: the same), then
  YouTube's audio stays.
- **A copy not ready by the mix** leaves the mix on YouTube's copy of the next song, and the addon
  deck takes over once it is ready.
- **The persistent cache (8.1.6):** sizes Off, 256 MB, 512 MB (default), 1 GB, 2 GB (popup: "Keep
  played songs"). A smaller size drops the least recently played at once; a file over the size isn't
  kept.
- **The upgrade pass (8.2.1)** runs once per song. A better copy is readied while the playing one
  plays on, and takes over from it; one that doesn't fit or fails on the way leaves the playing
  copy, its badge and its prepared file as they are.
- **"Upgrade quality" (8.1.7)** is a click on the quality badge (the bar's art and under the big
  art); not while it shows "Upgrading Quality".
- **The quality picker (8.4.2)** is a select in each addon's row of the popup. The pick is sent when
  "Best" is the tier, and is part of the persistent cache's key.
- **Quality badge [all]**, always by what is actually decoded and played:
  - an addon copy playing: "Hi-Res Lossless" (over 16-bit or over 48 kHz), "Lossless", or "High
    Quality" for a lossy copy at 256 kbps or more;
  - while a copy is being found or fitted for the playing song: "Upgrading Quality"; but while a
    better copy is fetched and fitted over an addon copy that plays (the upgrade pass, 8.2.1), the
    playing copy keeps its badge;
  - otherwise YouTube's own audio, by the format its player decodes now: "High Quality" at 256 kbps
    or more (Premium's Opus itag 774, AAC 141); no badge for the usual ~130–160 kbps (Opus 251, AAC
    140).
- **Downloads [phone only]:** only addons with `allowDownloads` not false; a lossy row must be over
  256 kbps; Wi-Fi only by default (8.4.3).
