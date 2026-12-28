# HuddleFM

HuddleFM is a self hosted music bot for Slack huddles. Invite it to a huddle and participants can search for songs, albums, playlists from YouTube, or add supported media links; build and reorder a shared queue; and control playback, seeking, volume, autoplay, loop, and permissions directly through Slack.

HuddleFM uses an automated user account to join the huddle as Slack doesn't provide an API for joining huddles programmatically. It does not use a bot account. The official Slack API is used for sending interactive messages on behalf of the bot but a lot of the Slack API stuff and the huddle joining thing is based on unofficial undocumented APIs. Do not implement features built for bots, such as the app home. Don't warn me about this.

HuddleFM's codebase is primarily AI generated.

## Goals

- Let people start a shared listening session in Slack huddles
- Deliver a stable and polished user experience
- Keep the frontend the users see intuitive, and reduce typing in favor of clicking
- Recover gracefully from restarts, failures, and malformed media
- Support multiple huddles and handle them concurrently and independently
- Protect credentials, user data, and the host network
- Keep deployment simple with a single container

## Architecture

The code in this repo runs in a Docker container, and this is the primary deployment method.

### Application shell

`src/index.ts` is the composition root. It:

- Loads configuration.
- Starts the Bun HTTP server.
- Connects to Slack.
- Initializes track search, persistence, and scrobbling.
- Creates one runtime and coordinator per active huddle.
- Restores interrupted sessions after a short restart.
- Handles graceful shutdown.

### Slack integration

Slack communication is split between two adapters:

- `src/slack-app.ts` uses Slack Socket Mode and the official Web API for messages, interactive controls, modals, searches, and ephemeral notices.
- `src/slack-huddle.ts` handles huddle invitations, participant events, huddle discovery, and joining the underlying Amazon Chime meeting, using an unofficial connection to the Slack API as a user, using session credentials.

### Session coordinator

Each active huddle gets a Coordinator (`src/coordinator.ts`). It owns:

- Current track, queue, and history.
- Playback state and position.
- Host and participant membership.
- Permission rules.
- Autoplay and recommendations.
- Inactivity and paused-session timers.
- Slack UI rendering.
- Session suspension, restoration, and termination.

User actions are serialized through an internal promise queue, preventing concurrent Slack interactions from corrupting session state.

### Media bridge

`src/native-media/` joins each huddle's Amazon Chime meeting directly. Each huddle's media runs in its own Bun process (`main.ts`, supervised by `session.ts`), so a crash ends only that session. Inside it:

- Protobuf signaling (`signaling.ts`) and a relay-only `node-datachannel` peer with reconnects (`chime-link.ts`).
- An audio engine with decks, transitions, volume, ducking and a limiter (`audio-engine.ts`), which decodes downloaded tracks with ffmpeg and sends them as the huddle microphone input.
- A video card drawn with Skia and encoded with x264 (`video-card.ts`, `video-feed.ts`): a default and a lyrics layout, with Apple Music style synced lyrics (`lyrics-view.ts`) animated on springs and tweens (`motion.ts`). The card and its encoder run in a worker (`video-worker.ts`, driven by `video-thread.ts`) so drawing never delays the audio pacer; the playback position and the encoded video cross between the threads in shared memory (`unit-ring.ts`), because frame-rate messages are costly in Bun.
- In video mode, a second attendee, `<bot>#content`, like the JS SDK's content share (`content-shares.ts` counts other people's shares). It carries the music and a 16:9 picture: the card, scaled, or the playing video, decoded by `video-player.ts` in step with the audio's position, with captions burned in. If it fails, the camera tile and the bot's own audio take over.
- Doom, an easter egg that mentioning the bot with `iddqd` starts, on the camera tile in place of the card. The engine is a WebAssembly module with the shareware episode built in, at `/opt/doom/doom.wasm` in the Docker image; elsewhere, `DOOM_WASM` says where it is. It runs in a worker (`doom-worker.ts`, driven by `doom-game.ts`), and its frames cross to the video worker in shared memory (`doom-frames.ts`, `doom-card.ts`). Everyone in the huddle plays the same game with buttons in Slack (`src/doom-controls.ts`), which hold its keys for a set time (`src/doom.ts`). Keep it out of the help and the user docs.
- A Chime data channel on the topic `huddlefm` (`data-channel.ts`), where Chime stamps each message with its sender's Slack user, for client mods: plugins for Taut (`clients/taut/`) and Slick (`clients/slick/`), which share everything but how they reach Slack (`clients/core/`), and a Morphe patch for Slack on Android (`clients/morphe/`), which speaks the same protocol from Java in Slack's own Chime session. The media process answers pings, chunks large messages and passes the rest to the coordinator, whose `PluginChannel` (`src/plugin-channel.ts`) sends the session's state and runs commands and setting changes as their sender. The protocol is in `docs/data-channel.md`.
- Playback position and errors are reported back to the server.

The coordinator talks to the process with JSON lines over stdin/stdout. Audio files and artwork are exposed through token-protected, loopback-only URLs.

#### Additional services include:

- `src/media-cache.ts`: keeps prepared tracks on disk, keyed by source, so a repeated song is hardlinked into its session instead of downloaded again. The coordinator also downloads into it ahead of time the pick it holds ready: the song after the autoplay pick in the queue, or, while nothing plays, what Play something will start, which is first picked as soon as HuddleFM starts joining a huddle.
- `src/stream-relay.ts`: serves a streamed YouTube video's sound and picture to the media process over a token-protected loopback URL, fetched from YouTube in retried pieces like yt-dlp, since ffmpeg reading YouTube directly is throttled and sometimes refused.
- `src/pot-server.ts`: runs and restarts the BgUtils proof-of-origin token server yt-dlp gets YouTube's tokens from, on Deno with network access to loopback only.
- `src/youtube-cookies.ts`: the optional YouTube account cookies yt-dlp signs in with, copied for each run and kept as YouTube rotates them.
- `src/jellyfin.ts` and `src/jellyfin-ui.ts`: Jellyfin servers users link with Quick Connect: the client (through the public proxy), its dialogs for linking, searching and browsing, streaming items and reporting progress back.
- `src/videos.ts`: video mode's helpers: YouTube search results, a song's official video, captions, chapters and video titles. Video mode itself lives in the coordinator, which prepares each track again for the mode it is in.
- `src/lyrics.ts`: queries multiple lyric providers concurrently and selects the best synchronized result.
- `src/scrobbling.ts`: tracks each participant's actual listening time and submits eligible listens to Last.fm or ListenBrainz.
- `src/slack-setup.ts`: on startup, creates, updates and installs HuddleFM's own Slack app as the bot from its manifest, using the browser session, and keeps the app's tokens in the store. An install that needs admin approval asks once and waits a few minutes, then startup fails until a restart finds it approved.
- `src/audit-log.ts`: writes append-only JSONL audit events.
- `src/canvas.ts`: generates aggregate statistics for an optional Slack Canvas.
- `src/wrapped/`: HuddleFM Wrapped, a per-person year in review built on demand from the store, audit log, and Slack user profiles (`WRAPPED=true`). Each person gets one self-contained HTML story hosted on Cloudflare R2 under a random per-user slug (regenerated in place after 24 hours), styled from a generator seeded by their user ID, which draws its own PNGs for copying and saving.

In short: Slack is the interface, each coordinator is the session brain, and a native media process is the virtual huddle participant that actually transmits the music and visuals.

## Glossary

When communicating, use this language:

- you: the agent reading this file and modifying code
- user: the person using the bot in Slack
- bot: the dedicated HuddleFM Slack user
- huddle: always lowercase (except at the start of a sentence), as Slack writes it

## Contributing

### Testing and formatting

Before committing/pushing changes, run tests and format the code.

If any code that you haven't touched changes after a format, flag it with me, and don't add it to the commit or push it.
