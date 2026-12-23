# Ante spec: Twitch Morphed
<!-- ante-format 2 -->

> Written in Ante for the builder. Conventions:
> - Parts form a tree. `in` names the containing part; `-` means top level.
> - `kind` gives the part's category and, in parentheses, what that category means.
> - Other fields are the author's answers. A missing field is unanswered: choose sensibly and state the choice.
> - `tech.<key>: decide` leaves that technical choice to you.
> - Links read `from -> to: what passes between them`.
> - Flow steps run in listed order. A `question` jumps along its branches; an `end` stops. `by` names the part doing the step.
> - Values are single lines; `\n` is a line break. `[Name]` after an id is a reminder of that part's name.
> - `## Style` is the look of the software; `decide` leaves a value to you.
> - `## Screens` designs pages as trees of elements, indented two spaces per level. Rows, columns and grids lay out their children and adapt to the width; `size` is fill, fit or a share of the row or column.
> - In a screen, `-> P5` goes to page P5, or opens it if it is a dialog, sheet or pop-up; `=> P7` sends to part P7; `-> close` closes the dialog it is on.

Status: v4.11.0 (2026-12-22): a Behaviour page with Open on Following and Open streams in full screen, Home's lists no longer pulled back to the top just after a start, no ad message over Home; v4.10.3 (2026-12-18): switching the quality unlock off loads an unlocked stream again with Twitch's own qualities; v4.10.2 (2026-12-18): switching it on asks for the stream through the VPN while it plays and reloads it only when that offers more, and Twitch's host names are looked up for the VPN's place, every address tried; v4.10.1 (2026-12-17): a stream that goes on in its preview's player (the one opened right after Twitch starts) is ad-blocked, has its songs removed and can be unlocked, tested on the phone; v4.10.0 (2026-12-14): the Interface patch hides the chat layout message, the quality unlock reloads the stream when switched on and moves to another VPN server when one is too slow, and the backup label goes once the ad is past; v4.9.1 (2026-12-12): a stitched playlist never goes backwards; v4.9.0 (2026-12-10) brought the Interface patch (changes to Twitch's own screens, each off until switched on), tested on the phone; hiding on-screen celebrations is unconfirmed, as no cheer has played in a test. Written from the code on 2026-12-10. Supported Twitch versions: 32.4.0 and 31.8.0. Testing is on a real phone through the dev pre-release channel: Twitch's login sends a Google Play Integrity token to its login server (PassportPlayIntegrityAttestationRequest), which emulators fail.

## Overview
Patches for the Twitch Android app, applied with Morphe. They block the ads Twitch stitches into live streams and its banner and feed ads, take recorded songs out of a stream's sound, unlock the higher qualities Twitch offers only in some countries through the viewer's own WireGuard server, start every stream at its highest quality, and add a screen lock in full screen. Each feature is switched in the video player's Options, says what it is doing or what went wrong, and Debug mode writes a log for problem reports.

## Parts
### P1: Viewer
- kind: user (a person or role who uses or is affected by the software; context only, nothing to build)
- in: -
- does: Watches Twitch streams on an Android phone with the patched app
- wants: No ads, no copyrighted music in the sound, the best quality, and a locked screen while watching

### P2: Patched Twitch app
- kind: frontend (the user-facing application: a web app, desktop app or mobile app; its pages go inside it)
- in: -
- does: Twitch's own Android app (tv.twitch.android.app 32.4.0, or 31.8.0) with calls inserted into its code and views added to its player and Settings
- users: Viewer
- tech.platform: Android
- tech.framework: Twitch's React Native and native views; video by the Amazon IVS player

### P3: Extension
- kind: group (groups parts that belong together, such as a subsystem; the parts are inside it)
- in: -
- does: The Java code bundled into the patched app that does the work the inserted calls ask for
- tech.stack: Java, compiled against stubs of the Amazon IVS player (extensions/twitch/stub); one third-party library, Concentus (Opus decoding)

### P4: Twitch servers
- kind: external (a third-party API or platform the software uses but does not build, such as payments, email, maps, AI or sign-in)
- in: -
- does: Playback access tokens (GQL) and HLS playlists and segments (usher, video edge)
- which: gql.twitch.tv, usher.ttvnw.net
- account: The viewer's own Twitch login, or none; public web and Android client ids
- tech.api: GQL persisted queries, HLS

### P5: Shazam
- kind: external (a third-party API or platform the software uses but does not build, such as payments, email, maps, AI or sign-in)
- in: -
- does: Names the song in a few seconds of the stream's sound
- which: Shazam song recognition, with a signature computed in the app
- account: None
- tech.api: Shazam recognition over HTTPS

### P6: YouTube
- kind: external (a third-party API or platform the software uses but does not build, such as payments, email, maps, AI or sign-in)
- in: -
- does: Supplies the clean recorded copy of a named song
- which: YouTube search and audio streams (webm or m4a)
- account: None
- tech.api: YouTube InnerTube over HTTPS

### P7: WireGuard VPN server
- kind: external (a third-party API or platform the software uses but does not build, such as payments, email, maps, AI or sign-in)
- in: -
- does: Gives the app an address in a country that gets the higher qualities
- which: Any WireGuard provider or self-hosted server
- account: The viewer's own VPN subscription; its .conf file is imported in Patch settings
- tech.api: WireGuard over UDP

### P8: Debug log
- kind: files (files and media kept on disk or in object storage, such as uploads, exports or backups)
- in: -
- does: Debug mode's text log: what the patches do, the player's connections, the video's state and the phone's load; access tokens removed
- lifetime: Until the viewer deletes it; one file per day
- access: The viewer, to send with a problem report
- tech.storage: Downloads/TwitchMorphed-log-<date>.txt through MediaStore

### P9: Song library
- kind: files (files and media kept on disk or in object storage, such as uploads, exports or backups)
- in: -
- does: Clean song copies already downloaded, so a song heard before is recognised again without a new download
- lifetime: App cache: until Android or the viewer clears it
- access: Song removal only
- tech.storage: App cache folder songs/

### P10: Patch settings store
- kind: database (structured persistent data the software stores and queries)
- in: -
- does: The patches' switches and settings
- records: Switch: feature, on or off (song removal per channel)\nEar condom: on or off, limit in dB (-20 by default)\nAd breaks blocked since install: a count\nVPN server: name, WireGuard config (files/vpn)\nInterface: each change on or off (off by default)\nBehaviour: each switch on or off (off by default)\nDebug mode: on or off, log window position and folding
- lifetime: As long as the app is installed
- access: The extension; the viewer through Options and Patch settings
- tech.storage: Android SharedPreferences

### P11: Patches
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: -
- does: Morphe bytecode patches that find Twitch's methods by fingerprint and insert calls into the extension
- trigger: Morphe, when the viewer patches the Twitch APK
- result: The patched app, with the extension bundled in
- tech.language: Kotlin
- tech.runtime: Morphe patcher 2.x (patches/)

### P12: Morphe
- kind: external (a third-party API or platform the software uses but does not build, such as payments, email, maps, AI or sign-in)
- in: -
- does: Patches the Twitch APK with the patch bundle and installs the result
- which: Morphe 2.6.0 or newer (morphe.software)
- account: None; the patch source is added by its GitHub address
- tech.api: Morphe patch source (patches-bundle.json, .mpp)

### P13: Release pipeline
- kind: job (work that runs on its own, on a schedule, a queue or an event, with no user waiting for it)
- in: -
- does: Runs the unit tests, builds the patch bundle and publishes a release
- trigger: A push to dev (pre-release vX.Y.Z-dev.N) or main (release), from conventional commits
- result: patches-<version>.mpp, patches-bundle.json, patches-list.json, the README's patch table and CHANGELOG.md
- tech.runtime: GitHub Actions with semantic-release, JDK 21

### P14: GitHub Releases
- kind: external (a third-party API or platform the software uses but does not build, such as payments, email, maps, AI or sign-in)
- in: -
- does: Hosts the released patch bundles Morphe downloads
- which: github.com/Overhypedcat/overhypedcat-twitch-patches
- account: MORPHE_SIGNING_KEY secret signs the bundle; GITHUB_TOKEN with read:packages to build
- tech.api: GitHub Releases

### P15: Player Options: Patches
- kind: page (one page, screen or window of a frontend)
- in: P2 [Patched Twitch app]
- does: The patches' switches in the video player's Options sheet, in every layout (a Patches row opens them in the vertical view)
- shows: Ad blocker, Song removal, Ear condom, Quality unlock and Highest quality switches, each with a line saying what it is doing now or what went wrong (codes E1 to E7); under the ad blocker, the ad breaks blocked since install; under the Ear condom, while it is on, its graph (the loudness heard over the last 8 s on a squircle panel, the limit as a line across it, what goes over in purple; its height from its width) and its limit slider (-60 to 0 dB) with the limit in words beside it, as wide as its widest value so it is never cut short and the slider keeps its length while dragged; a line under its switch when the stream's sound format is one it can't work on
- actions: Switch each feature on or off; drag the Ear condom's limit

### P16: Patch settings
- kind: page (one page, screen or window of a frontend)
- in: P2 [Patched Twitch app]
- does: The Patch settings group added to the app's Settings
- shows: VPN servers, Interface (how many of its switches are on, or why its changes couldn't be made), Behaviour (the same), Debug mode; each row with an icon no other row of the Settings page has: a shield, a screen's layout, a bolt, a bug
- actions: Open the VPN servers, open Interface, open Behaviour, switch Debug mode

### P31: Interface
- kind: page (one page, screen or window of a frontend)
- in: P2 [Patched Twitch app]
- does: Changes to Twitch's own screens, each off until switched on; added by a patch of its own (Interface), which can be left out in Morphe. Home and the stream screen are React Native: a script loaded before Twitch's own leaves out elements by their test id before layout, so nothing leaves a gap (the chat layout message by its text, as an element and as a ToastAndroid toast, with the snackbar box drawn within 8 elements after it, other snackbars kept), and closing the page after a change restarts those screens with it. The gift and subscribe buttons over the video are an element of full screen's layout with chat beside it, left out the same way. React Native's JS thread is held from the script until Twitch's own is queued, so the calls it buffered at its start reach Twitch's script; with every change off no script is loaded. What goes wrong shows on the page's row in Patch settings: a start that couldn't take the script, a slow start, a restart that failed, or an element meant to be left out that still shows (cleared once its own screen shows without it).
- shows: Switches: Hide stories, Hide gift and subscribe beside full screen chat, Hide banners above chat (top gifters, hype train, predictions, polls, the pinned message; upright and in full screen), Hide on-screen celebrations (and power-up message effects), Hide chat mode messages ("Changed to No Chat" and the other layouts, as a double tap switches them); each with a line under its name saying what it does
- actions: Switch each change on or off

### P32: Behaviour
- kind: page (one page, screen or window of a frontend)
- in: P2 [Patched Twitch app]
- does: What Twitch does by itself, each off until switched on; added by the Interface patch. Home's Following tab is tapped once a start of React Native's screens, within 15 s of Home itself first being in front, looked for again whenever it comes back to the front (a minute at most), only when no stream's screen lies over the tab (a mini player beside it doesn't count) and not while a finger is on the screen. A stream that is opened (from a list, a profile or the mini player) starts in full screen: its screen is told from the mini player by its height, and once Twitch lets go of its upright hold and the stream's first picture shows (waited for 2.5 s at most: a turn while the player sets up its decoder makes it fail) the function behind the player's rotate button is called, again if Twitch sets its own orientation right after (3 calls, 4 s at most). Turned back upright, the stream stays upright until it is opened again; picture in picture and split screen are left alone. The same patch keeps Home's lists steady, with no switch: just after a start, Twitch's script answers each scroll of a list there with a jump to the top, and such a jump (not animated) is dropped while the list is moving. What goes wrong shows on the page's row in Patch settings, until the switch works or is off.
- shows: Switches: Open on Following, Open streams in full screen; each with a line under its name saying what it does
- actions: Switch each on or off

### P17: VPN servers
- kind: page (one page, screen or window of a frontend)
- in: P2 [Patched Twitch app]
- does: Lists the WireGuard servers the quality unlock uses
- shows: Each imported server and its state
- actions: Import a .conf file, remove a server

### P18: Log window
- kind: page (one page, screen or window of a frontend)
- in: P2 [Patched Twitch app]
- does: Debug mode's live log over the app
- shows: The newest log lines
- actions: Move, fold and close the window

### P19: Player overlay
- kind: page (one page, screen or window of a frontend)
- in: P2 [Patched Twitch app]
- does: Views added into the React Native and native player controls, following them on every frame
- shows: Ad label ("Blocking ads (480p)", "Ad blocked"), "No ad-free feed found, ad ends in 1:23" while an ad with no ad-free copy is served empty and the stream holds its last picture (counted by the clock, only ever down; past its end, "ad ending, the stream is coming back"), "Waiting for ad-free feed, ad ends in 1:23" while a search for a copy still runs; the label takes no touches and nothing covers the player, and with no video of the stream on screen (Home, audio only) or only the mini player nothing is shown, never a toast; song pill beside the viewer count ("Listening", "Removing song", "Retrying 6 s" or the problem), padlock in full screen
- actions: Lock the screen with the padlock; tap three times to unlock

### P20: Player HTTP hook
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: Wraps the IVS player's HTTP client so every playlist request and response passes through the extension; keeps track of each player and the stream it last loaded (its HTTP client is made inside its constructor), and tells when a preview's player goes on as the stream watched, whichever features are included
- trigger: The IVS HttpClientFactory, when the player starts
- result: Playlists as the ad blocker and quality unlock return them
- tech.language: Java (com.amazonaws.ivs.net.MorphedHttpClient)
- tech.runtime: Inside the patched app, on the phone

### P21: Ad blocker
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: Replaces playlists with stitched ads by the same stream requested as another player type without the ad (asked as Twitch's Android app with the viewer's login (again logged out when Twitch refuses it), as its iOS app, as the website, and three Android types logged out; and the website's picture-by-picture player; their playlist lists asked 4 s after a stream starts playing and after each break, ahead of its breaks, again 30 s after a failure and renewed after 10 minutes, outside breaks), with continuous segment numbering; a backup is ad-free only with no ad segments and no ad announced; the backup's label goes once the newest segment is the stream's own again (the copy plays on to the hand-back); with none, the ad's segments stay in the playlist (numbered on, without the ad tags and the prefetch line) and each is answered with an empty MP4 (vaft's blank) instead of the ad, so the player holds its last picture while the search goes on every 4 s; never a player restart at a break's end; the label's count from the first ad's start and the break's POD-FILLED-DURATION (else the DATERANGE durations), only ever down (a new count taken only when over 3 s shorter); among equal backup qualities, the player's own codec first; an unlocked stream's copies asked for through the VPN tunnel; a poll older than the newest seen (told by segment sequence numbers; a jump back of more than 30 taken as a new numbering, not as old) changes nothing, and a stitched playlist never goes backwards (a poll holding only segments the player has, older than its newest, gives the last playlist again); a preview's player that goes on as the stream watched (it plays with sound; Twitch does this for the top channel it preloads for Home) is taken over as it plays, from its next poll, by the ad blocker and song removal, and left again (no label) once muted; counts the breaks blocked, each break once (Twitch's client-side ad declined within 60 s of the last counts with it)
- trigger: Every live media playlist
- result: An ad-free playlist, or Twitch's own when it has no ad; a problem code when it can't (E1 to E4)
- tech.language: Java (adblock/, hls/)
- tech.runtime: Inside the patched app, on the phone

### P22: Quality unlock
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: Asks for a stream's master playlist also through the VPN tunnel (host names looked up for the VPN's place: over HTTPS through the tunnel at 1.1.1.1, then 8.8.8.8, then of the config's DNS server through the tunnel, last with the phone's own DNS, each waited for 2 s at most and left behind after that, one that failed with its whole 2 s left out for a minute, an answer asked through the tunnel kept for that server as long as it holds, 30 s to 10 minutes, the phone's for its tunnel only; every address of a name tried until one connects, a failed one last from then on, and the name asked anew once all of them failed; when Twitch can't be reached the token isn't asked for a second time; TLS sessions of its own, never shared with the app's HTTPS), and routes that stream through it when it offers more qualities; an unlocked stream is unlocked again on every reload, and one that gained nothing is asked again after 5 minutes (1 after a failure); switched off, an unlocked stream on screen is loaded again with Twitch's own qualities; switched on, it asks for the watched live stream through the tunnel while it plays (0.7 s after the last switch, up to 15 s against 8 s at a stream's start) and loads it again only when that offers more, the load getting that playlist at once (through IVS's Player.load; its own address while its token has a minute left, else a new token of the same player type with the login; the stream is the one the player on screen loaded itself, and one that goes on in its preview's player, as Twitch does for the preloaded channel tapped on Home, gets a new token as the app's own player; with the unlock already on, such a stream is asked for through the tunnel as it plays and loaded again once, only when that offers more; paused or muted meanwhile, it is asked for again once it plays with sound), so the higher qualities come without reopening it; a stream that buffers 5 s within 30 s through the tunnel (after it played, outside an ad break, and not while its playlist got nothing new for 2 s past the 2.5 s step: the streamer's side) marks its server slow for 10 minutes and the tunnel moves under the playing stream to the next server that offers the same qualities (opened beside the slow one, which closes 20 s later; no report counted for 30 s after a move); with none, the stream leaves the tunnel, is loaded again with Twitch's own qualities, and is tried again once the slow servers' time is out; slow servers are skipped when a stream starts, and forgotten when switched on again or replaced
- trigger: A new stream's master playlist, with Quality unlock on and a server added
- result: The richer master playlist, and that stream's requests routed through the tunnel
- tech.language: Java (unlock/)
- tech.runtime: Inside the patched app, on the phone

### P23: WireGuard client
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: User-space WireGuard (Curve25519, ChaCha20-Poly1305, BLAKE2s) with its own TCP/IP and TLS stack, so no Android VPN permission is needed and nothing else in the app uses it
- trigger: The quality unlock's requests
- result: HTTPS responses fetched through the tunnel
- tech.language: Java (vpn/)
- tech.runtime: Inside the patched app, on the phone

### P24: Song removal
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: Names the playing song with Shazam (a 5 s clip every 20 s, one request of its budget kept spare), gets its clean copy (Opus decoded in the app with Concentus, in up to four parts at once; AAC, surround and any file it can't decode by Android's decoder), aligns it by cross-correlation of reduced spectra, follows the stream's speed with a windowed-sinc resampler, and subtracts it live with an adaptive per-frequency filter (2048-point FFT frames), resetting an ear that stops cancelling; a copy both ears find near silent in the stream for 3 s, or that takes under 2 dB out for 15 s, is swapped for the next; sound effects Shazam names are no song; delays the sound a fraction of a second and keeps the picture in step
- trigger: The IVS AudioTrackRenderer's render and flush, with Song removal on for the channel
- result: The stream's sound without the song; a status for the song pill
- tech.language: Java (musicfilter/); 48 kHz streams only
- tech.runtime: Inside the patched app, on the phone

### P25: Ad server block
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: Refuses ad and tracking hosts (edge.ads.twitch.tv and others) in the app's DNS lookup
- trigger: The app's OkHttp route lookup
- result: No address for blocked hosts
- tech.language: Java (dns/, patches/TwitchDns)
- tech.runtime: Inside the patched app, on the phone

### P26: Client ad check
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: Makes the app's own ad eligibility check answer as for a Turbo viewer, so it never starts the ads it plays itself
- trigger: The app's ad eligibility check
- result: Ad declined, and the "Ad blocked" label; E5 when the check has changed
- tech.language: Java (patches/ClientAdsPatch)
- tech.runtime: Inside the patched app, on the phone

### P27: Highest quality
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: Starts every stream at its highest quality instead of Auto; a quality picked by hand afterwards stays
- trigger: The IVS player's quality list and its READY state
- result: The player set to the highest quality
- tech.language: Java (quality/)
- tech.runtime: Inside the patched app, on the phone

### P28: Player UI
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: Adds the switches, the ad label, the song pill and the screen lock into Twitch's player controls, found by their test ids and resource ids
- trigger: The player's controls being shown, on every frame
- result: The views of Player Options: Patches and the Player overlay
- tech.language: Java (ui/, settings/)
- tech.runtime: Inside the patched app, on the phone

### P29: Debug mode
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: Collects what the patches do, the player's connections, the video's state, the phone's load and crashes; ends with the app, and says so at its next start
- trigger: Debug mode switched on in Patch settings
- result: The log file and the log window
- tech.language: Java (diag/, patches/DebugLog, ui/LogWindow)
- tech.runtime: Inside the patched app, on the phone

### P30: Ear condom
- kind: module (a piece of code with one job inside a frontend or backend: a component, library or service class)
- in: P3 [Extension]
- does: A loudness limiter on the stream's sound, after song removal or on its own: the RMS of a 10 ms window (the player's volume counted in) against the limit, 5 ms look-ahead, 1.5 ms attack, 0.1 s hold, 0.2 s release; tells the loudest level 20 times a second, only for the stream heard (not a muted preview or the last stream's player playing out), for the graph in the player's Options (a pause drawn as silence)
- trigger: Every audio buffer of the IVS AudioTrackRenderer, with the Ear condom on
- result: The sound no louder than the limit; the levels of the last seconds for its graph
- tech.language: Java (musicfilter/EarCondom, EarCondomLevels; ui/EarCondomGraph); 48 kHz streams only
- tech.runtime: Inside the patched app, on the phone

## Links
- L1: P1 [Viewer] -> P2 [Patched Twitch app]: watches streams and switches the patches
- L2: P2 [Patched Twitch app] -> P3 [Extension]: playlists, audio frames, player state and views, through the inserted calls
- L3: P3 [Extension] -> P4 [Twitch servers]: access tokens and playlists for other player types
- L4: P3 [Extension] -> P5 [Shazam]: song signatures; song names back
- L5: P3 [Extension] -> P6 [YouTube]: song searches; clean copies back
- L6: P3 [Extension] -> P7 [WireGuard VPN server]: master playlists and video through the tunnel
- L7: P3 [Extension] -> P8 [Debug log]: writes the log
- L8: P3 [Extension] -> P9 [Song library]: keeps and reads clean copies
- L9: P3 [Extension] -> P10 [Patch settings store]: reads and saves switches and servers
- L10: P13 [Release pipeline] -> P11 [Patches]: tests and builds them
- L11: P13 [Release pipeline] -> P14 [GitHub Releases]: publishes the signed patch bundle
- L12: P12 [Morphe] -> P14 [GitHub Releases]: downloads the patch bundle
- L13: P12 [Morphe] -> P2 [Patched Twitch app]: patches the Twitch APK and installs it
- L14: P1 [Viewer] -> P12 [Morphe]: patches and installs Twitch
- L15: P16 [Patch settings] -> P17 [VPN servers]: opens the server list
- L16: P16 [Patch settings] -> P18 [Log window]: Debug mode shows it
- L17: P15 [Player Options: Patches] -> P19 [Player overlay]: switches what the overlay shows
- L18: P20 [Player HTTP hook] -> P21 [Ad blocker]: every media playlist
- L19: P20 [Player HTTP hook] -> P22 [Quality unlock]: master playlists
- L20: P22 [Quality unlock] -> P23 [WireGuard client]: requests through the tunnel
- L21: P21 [Ad blocker] -> P28 [Player UI]: ad label and problem codes
- L22: P24 [Song removal] -> P28 [Player UI]: song pill status
- L23: P26 [Client ad check] -> P28 [Player UI]: "Ad blocked" label
- L24: P28 [Player UI] -> P27 [Highest quality]: the Highest quality switch
- L25: P25 [Ad server block] -> P29 [Debug mode]: blocked hosts
- L26: P24 [Song removal] -> P30 [Ear condom]: the filtered sound
- L27: P16 [Patch settings] -> P31 [Interface]: opens the Interface switches
- L28: P16 [Patch settings] -> P32 [Behaviour]: opens the Behaviour switches

## Flows
### F1: Watch a stream with a stitched ad
- S1 step by P2 [Patched Twitch app]: Viewer opens a live stream; the IVS player asks for its media playlist
- S2 step by P20 [Player HTTP hook]: The wrapped HTTP client hands the playlist to the ad blocker
- S3 question by P21 [Ad blocker]: Does the playlist carry stitched ad markers?
  - "no" -> S4
  - "yes" -> S5
- S4 end by P21 [Ad blocker]: The playlist goes to the player as Twitch sent it
- S5 step by P21 [Ad blocker]: Requests the same stream as other player types
- S6 question by P21 [Ad blocker]: Did a player type return a playlist without the ad?
  - "yes" -> S7
  - "no" -> S8
- S7 end by P28 [Player UI]: The ad-free playlist is stitched in with continuous numbering; the label says "Blocking ads (480p)"
- S8 end by P28 [Player UI]: The ad is served empty and the stream holds its last picture; the label says "No ad-free feed found, ad ends in 1:23", counting down

### F2: Remove a song
- S9 step by P15 [Player Options: Patches]: Viewer switches Song removal on for the channel
- S10 step by P24 [Song removal]: Takes 5 s of the stream's sound every 20 s and asks Shazam to name the song
- S11 question by P24 [Song removal]: Did Shazam name a song?
  - "no" -> S10
  - "yes" -> S12
- S12 question by P24 [Song removal]: Is its clean copy in the song library?
  - "yes" -> S14
  - "no" -> S13
- S13 step by P24 [Song removal]: Downloads the clean copy from YouTube and decodes it, in up to four parts at once
- S14 step by P24 [Song removal]: Aligns the copy with the stream
- S15 end by P28 [Player UI]: Subtracts the song live; the pill says "Removing song"

### F3: Unlock a higher quality
- S16 step by P22 [Quality unlock]: For a new stream, asks for the master playlist directly and through the VPN tunnel
- S17 question by P22 [Quality unlock]: Does the tunnel's playlist offer more qualities?
  - "yes" -> S19
  - "no" -> S18
- S18 end by P22 [Quality unlock]: The stream plays directly
- S19 end by P23 [WireGuard client]: That stream's requests go through the tunnel

### F4: Release the patches
- S20 step by P13 [Release pipeline]: A push to dev or main runs the unit tests
- S21 step by P13 [Release pipeline]: semantic-release builds the patch bundle and publishes it (dev as a pre-release)
- S22 step by P12 [Morphe]: Morphe downloads the bundle and patches Twitch 32.4.0
- S23 end by P1 [Viewer]: Viewer installs the patched app and tests it on the phone

<!-- ante-layout {"P1":[0,0],"P10":[460,-220],"P11":[0,440],"P12":[460,440],"P13":[0,660],"P14":[460,660],"P15":[0,0],"P16":[460,0],"P17":[920,0],"P18":[460,220],"P19":[0,220],"P2":[460,0],"P20":[0,0],"P21":[460,0],"P22":[460,220],"P23":[920,220],"P24":[1380,0],"P25":[0,440],"P26":[1380,-220],"P27":[920,-220],"P28":[920,0],"P29":[0,220],"P3":[920,0],"P30":[1380,220],"P31":[920,220],"P32":[920,-220],"P4":[1380,0],"P5":[1380,220],"P6":[1380,440],"P7":[1380,-220],"P8":[920,-220],"P9":[920,220]} -->
