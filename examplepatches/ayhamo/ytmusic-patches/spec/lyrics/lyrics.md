# Lyrics: timing, layout and sources

What a lyrics display does with a song's lyrics once they are found, and where they are found. The
PC extension's lyrics panel follows these rules. The phone's lyrics are Morphe's and MusicFork's are
SimpMusic's: there a base app's feature wins (`spec/README.md`), and §12 lists what is ours.

Cases: `lyrics-cases.json` (inputs and expected outputs, synthetic).
`node scripts/lyrics_cases_tests.mjs` checks them against a port of Metrolist's functions kept in
that script, and against the PC's own code.

## How to read this

- The rules are for a full lyrics view, many lines on screen (the PC's panel).
- The original is Metrolist, unless a rule is marked **(ours)**. Where an app differs, §12 says so.
- Paths: `ML/` = `Metrolist/shared/src/commonMain/kotlin/com/metrolist/shared/` (v14.0.1).
- Times are in ms. "The position" is the player's position plus the offset (§3).

## 1. The clock

1. The lyrics run on a smooth clock, not on the player's raw position: between two
   readings of the player it runs on at the playback speed, and it never goes backwards except on a
   seek. `ML/ui/components/lyrics/LyricsDeadlinePosition.kt:133-139`,
   `ML/ui/components/lyrics/LyricsSmoothPosition.kt:81, 203-245, 290-297`.
2. A seek: a reading more than 80 ms behind the clock, or more than 300 ms away
   from where the clock expected it (1500 ms while casting). The clock jumps to it and every line
   state is rebuilt. A reading 1 to 250 ms behind that isn't a seek is jitter: the clock keeps its
   value. `LyricsDeadlinePosition.kt:101-120`, `LyricsSmoothPosition.kt:299-312`.
3. Paused or buffering: no running on, the readings as they come. The playback
   speed comes from the player (casting: 1.0). `LyricsDeadlinePosition.kt:80, 83, 130`.
4. Hidden: the clock stops (no work while nothing is shown).
   `LyricsDeadlinePosition.kt:85-95`.
5. Drawn ahead of the sound. A frame reaches the screen about two refresh intervals after
   it is drawn, so playing lyrics (the line change and the word sweep) are drawn for the position
   plus 2 refresh intervals, kept to 8-40 ms (60 Hz: 33 ms), times the playback speed. Paused,
   loading, seeking or scrubbing: the exact position. A view without a refresh rate takes 60 Hz. It
   isn't one of §2's leads: "lyrics by real timing" keeps it. Mornye (`lyricsDisplayLead`).

## 2. Early highlight

The lines change ahead of the voice, so the change has finished when the line is sung.

1. A line becomes active when the position plus 660 ms reaches its start
   (`DEFAULT_SUGGESTED_LINE_OFFSET_MS` = −(500 + 160)). It stops being active at its end; when the
   next line is already active by the same rule, it stops then.
   `ML/ui/components/lyrics/LyricsRetiming.kt:31, 397-452`.
2. A line that starts while another is still active (a duet, §5) uses a shorter lead: the
   position plus max(250, 660 − 150) for word-synced lyrics, max(250, 660 − 250) for line-synced.
   Both lines are active together. An overlap under 250 ms is timing noise, not two voices: it is
   trimmed. `LyricsRetiming.kt:39, 164-165, 401-403`.
3. The word sweep (the fill across each word) runs on the clock with no lead. Only
   line changes lead.
4. Seeking by lyrics (a tap on a line) and "which line is now" outside the view use Metrolist's
   100 ms: line i is current while the next line's start is at or after the position
   plus 100. `ML/api/lyrics/LyricsUtils.kt:111-121`.
5. The scroll to the next line starts ahead of it too: clamp(the next line's start − this
   line's end, 350, 500) ms, never more than 450 ms of animation. `LyricsRetiming.kt:15-17`,
   `ML/ui/components/lyrics/LyricsView.kt` (scroll).
6. A setting "lyrics by real timing" turns all leads off (default off).
   `ML/settings/Settings.kt:469`, `LyricsRetiming.kt:330-331`.
7. Which lines are active is a function of the position alone (`activeLines`):
   Metrolist's engine also remembers the lines active a moment ago (it keeps one through a short
   blank and keeps a duet line it already lit), which a port may add; the cases hold the stateless
   reading. `LyricsRetiming.kt:362-460`.

Cases: `currentLine`, `activeLines`.

## 3. Offsets

1. Two offsets, added: a global one (default 0) and one per song (default 0).
   `ML/api/lyrics/LyricsUtils.kt:94-97`, `ML/settings/Settings.kt:460`.
2. Sign: the lyrics position is the player's position plus the offset, so a
   positive offset shows the lyrics earlier. Seeking by lyrics goes the other way: the player is
   sent to the lyric's time minus the offset, never below 0. `LyricsUtils.kt:99-107`. (MusicFork's
   offsets have the opposite sign, §12.)
3. The editor: steps of 50 ms, a slider over ±3000 ms, a field for any value, and
   a reset to 0. `ML/ui/components/lyrics/LyricsOffsetEditor.kt:80-81, 119-122, 137, 272-281`.
4. The song's offset is saved by video id (Metrolist: the song's row,
   `ML/db/entities/SongEntity.kt:49`), the global one as a setting. **(ours)** Both apply as they
   are changed, with no Save step.
5. An LRC file's own offset. The last `[offset:N]` tag on a line of its own (N in
   ms, an optional sign) is taken from every line and word time of that file, none below 0, when it
   is parsed. **(ours)** The LRC standard: a positive N shows the lyrics earlier, as Morphe's parser
   reads it (`LRCParser.java`, `-N`). This is the reverse of Metrolist on purpose
   (`ML/api/lyrics/LrcTiming.kt:25-30` adds N): the files are written to the standard. The
   listener's offsets (rule 1) come on top. Cases: `lrcOffset`.
6. A file that carries its own translation or romanization lines (Metrolist's
   lyrics files: a `translatedlyrics` or `romanlyrics` section) pairs them with the main lines
   **before** the file's offset is applied, by the file's own timestamps. Exact timestamps first,
   each used once; then, for a main line whose time no auxiliary line has, the auxiliary line at the
   same position if no exact match took it. Metrolist `MlxParser.matchAuxiliaryLyrics`.

Cases: `offset`.

## 4. Auto-scroll

1. On by default (`lyricsAutoScroll`), with a setting. The active line is centred in the
   view. `ML/settings/Settings.kt:475`, `LyricsView.kt:156, 682`.
2. A drag (a touch or mouse drag, a wheel or a trackpad scroll) of more than 0.5 px stops
   following. The view then stays where the listener left it while the song plays on.
   `LyricsView.kt:614-640`.
3. Following comes back on a "follow lyrics" button shown while it is off, on a tap on a
   line (which seeks there), or when the lyrics are shown again. Not on a timer.
   `LyricsView.kt:278-284, 1460-1463, 1666-1680`.
4. Removed.

## 5. Duets

1. TTML's singers: `head/metadata/ttm:agent` (`xml:id`, `type`), inherited from a
   `div`, overridden on a `p`. `role="x-bg"` on a `p` or a span is a background vocal. Spans with
   `x-translation` or `x-roman` are not sung text.
   `ML/api/lyrics/BetterLyricsProvider.kt:133-135, 462, 496-521`.
2. Sides (`ML/api/lyrics/LyricsUtils.kt:160-235`):
   - an agent's type is its `type`; without one, `v1000` and ids starting with `g` are a group,
     `v2000` and ids starting with `o` are "other", the rest a person;
   - a group's line is centred;
   - a person or other: the first such line goes left (right if its singer is "other"); after that
     the side changes each time the singer changes;
   - a line with no singer keeps the view's alignment (centre by default);
   - when 85% or more of the sided lines are on the right, all sides are swapped;
   - a setting turns sides off (default on), `Settings.kt:551`.
3. Lines that overlap are active together (§2.2), each on its side.
4. Background vocals: smaller and dimmer, under their line (23 sp at alpha 0.72; open 250
   ms before the first word, over 400 ms; close over 450 ms).
5. Removed.
6. Enhanced LRC writes a line's background vocal inline, at the line's end:
   `[bg: <mm:ss.xx>word <mm:ss.xx>word]`. Its words are background words of that line, with their
   own leading text (as rule 4 shows them). Metrolist
   `EnhancedLrcPrefixTest.inlineBackgroundKeepsItsOwnLeadingText`. Cases: `parse`.

Cases: `sides`.

## 6. Instrumental gaps

1. A gap is 7000 ms or more without a line (`LYRICS_GAP_MIN_MS`). The intro
   counts: when the first line starts at 7000 or later, a gap runs from 0 to the first line's start
   − 800. Between lines, a gap runs from the end of the lines so far (the latest end, not the last
   line's) + 310 to the next line's start − 800.
   `ML/ui/components/lyrics/LyricsListIndexing.kt:28-53`.
   - A line's start here is the earlier of its tag and its first timed word's start (a word whose
     end is after its start), so a countdown ends when the voice comes in, not at a later line tag.
     Metrolist `LyricsRetiming.kt` `timelineStartMs`.
2. It is shown while the position plus 190 ms is inside it
   (`HIGHLIGHT_LOOK_AHEAD_MS`). `LyricsView.kt:1353-1357`, `LyricsRetiming.kt:19`.
3. What it shows: an indicator that fills with the gap's progress (Metrolist: a 36 dp
   wavy ring; the PC: 3 dots). It appears 300 ms after the gap starts showing, fading in over 200
   ms, and leaves over 800 ms (grows to 1.2 at 35%, then shrinks away).
   `ML/ui/components/lyrics/IntervalIndicator.kt:37-42, 65-94, 130-149`.
4. Removed.

Cases: `gaps`.

## 7. Music videos

1. Lyrics show on music videos as on songs, with no switch to hide them. A video's
   lyrics can come from sources keyed by the video (SimpMusic, YouTube's captions, §11).
   `ML/repository/LyricsRepository.kt:328, 368`.

## 8. Text size and line spacing

1. Text size: 10 to 40, default 36, steps of 1 (Metrolist's sp; the PC reads it as px at
   the same numbers). `ML/settings/Settings.kt:462`,
   `ML/ui/settings/LyricsSettingsRegistration.kt:158-166`.
2. Line spacing: 1.0 to 2.5 times the text size, default 1.3, steps of 0.1.
   `Settings.kt:463`, `LyricsSettingsRegistration.kt:167-175`.
3. Removed.

## 9. Romanization

1. Off by default. When on, for the languages switched on (Japanese, Korean,
   Chinese, Arabic, Hindi, Punjabi, Thai, Russian, Ukrainian, Serbian, Bulgarian, Belarusian,
   Kyrgyz, Macedonian; all on by default). `ML/settings/Settings.kt:540, 547-549`.
2. Layout: the romanized line sits under the original at 0.64 of its size, 4 dp below it,
   at 0.8 of its opacity. "Romanized as main" swaps the two, with a switch to keep the original
   under it. `ML/ui/components/lyrics/Lines.kt:517-559, 640-659`, `Settings.kt:541-542`.
3. Removed.

## 10. Translation

1. Off by default, a switch in the lyrics menu. `ML/settings/Settings.kt:481`,
   `ML/ui/menu/LyricsMenu.kt:239-244`.
2. Source: Google's keyless endpoint
   (`translate.googleapis.com/translate_a/single`), into the app's language. Metrolist's AI and
   DeepL providers need a key and are not ported.
3. Layout: under the line, at 0.64 of its size, opacity 0.7 on the active line and 0.3 on
   the others. `ML/ui/components/lyrics/Lines.kt:561-583`.
4. Removed.

## 11. Sources

1. **SimpMusic**: `GET https://api-lyrics.simpmusic.org/v1/{videoId}` with
   User-Agent `SimpMusicLyrics/1.0`. Of its tracks, the one closest to the song's length within ±10
   s; its `richSyncLyrics` first, then `syncedLyrics`.
   `ML/api/lyrics/SimpMusicLyricsProvider.kt:22, 35-68`.
2. **YouTube captions**: the player response's
   `captions.playerCaptionsTracklistRenderer.captionTracks`; the track in the app's language first,
   else the first; read with `fmt=json3`; at most 8 tracks looked at. Line-synced only.
   `ML/api/lyrics/YouTubeSubtitleLyricsProvider.kt:36-102, 188, 204-218`.
3. Both come after the listener's ordered providers (Metrolist puts YouTube's
   sources last, `ML/model/Models.kt:510, 522, 595-598`). For a music video, SimpMusic is asked as
   well.
4. Choosing between answers: the listener's own lyrics first; synced over
   unsynced; then the provider order; then the finer timing (word over line). With "prefer
   word-synced" on (default off), the finer timing comes first.
   `ML/repository/LyricsRepository.kt:99-117, 411-459`.
5. An accepted answer's ISRC (lrc.red's document, a BiniLyrics hit) is kept for
   the addon matcher. `spec/addons/protocol.md` §7, ISRC first.
6. **YouTube Music's own lyrics**, line-synced. The song's Lyrics tab: the `MPLY…`
   browse id from `next`, then `browse` with it asked as the Android Music client (`ANDROID_MUSIC`
   7.21.50, client id 21), anonymously: only the mobile clients get `timedLyricsData`, one
   `{ lyricLine, cueRange: { startTimeMilliseconds, endTimeMilliseconds } }` per line; the web
   client gets the untimed description shelf. A line without text or start is dropped. Asked with
   YouTube's sources, before the captions (rule 2).
7. **Offline**, no provider request and no translation request is made, and no
   miss is kept: the lyrics saved for the song (if any) show, and the next lookup online asks the
   providers again. A translation endpoint on the listener's own machine (Metrolist's local AI) is
   still asked.
8. **Clear fetched lyrics**, an action in the lyrics settings with a confirmation:
   drops every fetched lyrics document and its translation and cached miss, so they are fetched
   again. It keeps the listener's own lyrics (imported, edited or drafts), their picks of a provider
   and their offsets (a song with an offset keeps it, with no lyrics, until the next fetch).
   Metrolist `CacheDao.clearFetchedLyrics`.

Cases: `parse` (text before the first word tag, a BOM before the first tag, background vocals in
enhanced LRC), `lrcOffset`.

## 12. Where the apps differ

### PC against the original

- Early highlight: the stateless reading (§2.7). The scroll follows the active line, without §2.5's
  look-ahead; the Fluid style scrolls 540 ms early.
- Duets: both voices are active together (§2.2), but only the first active line's words fill; the
  other is lit as a whole. Only TTML names singers, so a song from an LRC source has no sides.
  Background vocals are read but not drawn smaller or dimmer (§5.4).
- Offset: the editor sits in the lyrics panel's "i", a row each for "This song" and "All songs". The
  last 3000 songs' offsets are kept. A song with no offset under its video id still reads the older
  per-provider one (artist, title, provider).
- The file's offset: §3.6 doesn't apply, as no PC source carries translation or romanization lines.
- Auto-scroll: a mouse press-and-move on the text doesn't stop following (it selects text on the
  PC); a wheel or trackpad scroll, a touch drag or a scrollbar drag does. The Fluid style parks the
  line at 37% of the panel, not the centre.
- Gaps: the 3 dots fill in thirds of the gap, in a small row of their own before the line after it,
  aligned as that line. The row is there whether the mark shows or not.
- Music videos: on by default, but upstream's switch "Show lyrics for video songs" stays (the rule
  has none).
- Text size and spacing: the default is the style's own sizes (22-36 px), not 36 and 1.3. A set size
  applies to every line, so the styles' larger active line is lost.
- Romanization: off / only / both, the romanized line under the original at 0.62 em; a language
  picker.
- Translation: a popup switch, not a lyrics-menu one, into the browser's language. Kept in memory
  for the last 20 songs, not on disk.
- Drawn ahead (§1.5): the refresh interval is measured from the panel's own frames (an average of
  the intervals of 4-34 ms), 60 Hz until then.
- Enhanced LRC: a row without a line tag (`First <00:01.50>word`) is skipped (Metrolist reads it as
  a line at its first word). Text before the first word tag starts at the line tag, or at that first
  tag when the line tag is later. A word with no end tag runs to the next word of its own voice
  (main or background), else to the line's end.
- Sources: SimpMusic joins the race of the ordered providers, not after it. YouTube Music's own
  lyrics (§11.6) are asked after every other source, then YouTube's captions, read from the track's
  own www.youtube.com URL (music.youtube.com's `/api/timedtext` answers with the app's page), ♪
  marks taken out. All three are popup provider switches, on by default.
- Offline (§11.7): no miss is kept in any case.
- Clear fetched lyrics (§11.8): not needed. Fetched lyrics are kept in memory for the page only (60
  songs, an hour), and there are no lyrics of the listener's own.

### Phone strip

- The lyrics are Morphe's: parsing, cache, full view, offsets, and the live strip's timing, gaps and
  look. §1-§10 and §11.8 don't apply to them.
- Place: the strip sits between the title and the seek bar, and goes back where Morphe had it when
  our player screen is switched off.
- The clock during a mix is ours. While a loop mix holds the lines, it stays at Morphe's own time
  where the hold began (YouTube's player runs on while the loop repeats; the PC holds as well). Then
  it is the incoming song's time on our deck until the hand-over, when Morphe's lyrics are that
  song's (or carry no video id). Outside a mix, and for another song's lyrics, it is Morphe's own
  clock.
- Switch: Morphe's "live lyrics in the player" is switched on once, unless our lyric line was off
  before; after that it is the listener's.

### MusicFork

- The lyrics view, its timing, gaps, sources, romanization and translation are SimpMusic's.
- Offsets: all songs, this song and the sound output in use (Bluetooth; on a computer any named
  output), added together, in steps of 100 ms. A positive offset shows the lyrics later, the reverse
  of §3.2.
- Duet sides follow §5.2, from TTML agents and from `v1:` marks in enhanced LRC, only when lines
  stand on both the left and the right.
