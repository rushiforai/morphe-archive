# Configuration

Every option HuddleFM reads from `.env`. Only the Slack credentials are required; [`.env.example`](../.env.example) has the rest as commented defaults. See the [README](../README.md#self-hosting) to get started.

## Required

| Variable                | Purpose                                                                         |
| ----------------------- | ------------------------------------------------------------------------------- |
| `SLACK_WORKSPACE_URL`   | Workspace URL, e.g. `https://example.slack.com`                                 |
| `SLACK_XOXC`            | Client token from the bot user's browser session; sets up HuddleFM's Slack app  |
| `SLACK_ENTERPRISE_XOXC` | Enterprise Grid client token; used instead of `SLACK_XOXC` for huddles when set |
| `SLACK_XOXD`            | `d` cookie from the same browser session                                        |

## Your own Slack app

HuddleFM makes and installs its own Slack app unless both of these are set, for an app you made yourself. Set both or neither: startup fails if only one is set. It needs the user scopes in [`src/slack-setup.ts`](../src/slack-setup.ts), Socket Mode and interactivity.

| Variable     | Purpose                                        |
| ------------ | ---------------------------------------------- |
| `SLACK_XOXP` | The app's user token, for the bot's Slack user |
| `SLACK_XAPP` | The app's app-level token, for Socket Mode     |

## Optional Slack behavior

| Variable                      | Default | Purpose                                                                                                                                                                                      |
| ----------------------------- | ------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `MANAGER_USER_ID`             | unset   | User who is always treated as a host                                                                                                                                                         |
| `CHANNEL_MANAGER_PERMISSIONS` | `end`   | What managers of a huddle's channel may do without joining: `none`, `end` the session, or everything a `host` can. Anything but `none` also lets them turn HuddleFM off in the channel       |
| `WORKSPACE_ADMIN_PERMISSIONS` | `end`   | The same for Slack workspace admins and owners, including turning HuddleFM off in a channel. Replaces `WORKSPACE_ADMINS_AS_MANAGERS=true`, which still means `host` until it is set          |
| `EXCLUDED_USER_IDS`           | unset   | Comma/space-separated users ignored for participation, hosting, permissions, and scrobbling; their huddle invitations are declined                                                           |
| `FORCE_COMPANION_CHANNEL_IDS` | unset   | Channels that always get a separate HuddleFM controls channel                                                                                                                                |
| `SLACK_TEAM_ID`               | unset   | Workspace for companion channel creation; required for Enterprise Grid credentials                                                                                                           |
| `SLACK_CANVAS_ID`             | unset   | Canvas updated with live sessions and all-time listening stats                                                                                                                               |
| `CANVAS_SECTIONS`             | all     | Comma-separated canvas sections to show, in order: `summary`, `active sessions`, `top artists`, `top tracks`, `top videos`, `top video channels`, `top channels`, `controls`, `integrations` |
| `FOOTER`                      | unset   | Optional mrkdwn footer under the queue controls                                                                                                                                              |

## Optional features

| Variable                                                    | Default                    | Purpose                                                                                                                               |
| ----------------------------------------------------------- | -------------------------- | ------------------------------------------------------------------------------------------------------------------------------------- |
| `LASTFM_API_KEY` / `LASTFM_SHARED_SECRET`                   | unset                      | Enables Last.fm account linking for scrobbling                                                                                        |
| `OPENROUTER_API_KEY`                                        | unset                      | Enables @mention AI controls via OpenRouter                                                                                           |
| `AGENT_USER_LIMIT_PER_MINUTE` / `AGENT_USER_LIMIT_PER_HOUR` | `3` / `20`                 | AI requests each person may make; mention commands like `skip` don't count                                                            |
| `AGENT_LIMIT_PER_HOUR`                                      | `100`                      | AI requests the whole bot may make an hour                                                                                            |
| `POSTHOG_API_KEY`                                           | unset                      | Enables PostHog analytics and error tracking                                                                                          |
| `POSTHOG_HOST`                                              | `https://us.i.posthog.com` | PostHog ingestion host. Agent traces go to its origin, so a proxy path is ignored for them                                            |
| `POSTHOG_LLM_CONTENT`                                       | `false`                    | `true` also sends what people ask the AI agent, its replies, and its tool calls' arguments and results with its traces, for debugging |
| `LOCAL_CONTROL_TOKEN`                                       | unset                      | Bearer token for local `/join`, `/leave`, `/tone`, and `/data-message` routes; leave unset for typical Docker deploys                 |

## Playback and limits

| Variable                        | Default          | Purpose                                                                                   |
| ------------------------------- | ---------------- | ----------------------------------------------------------------------------------------- |
| `QUEUE_LIMIT`                   | `50`             | Maximum tracks in the queue                                                               |
| `TRACK_DURATION_LIMIT_SECONDS`  | `1200`           | Maximum track duration                                                                    |
| `TRACK_DOWNLOAD_LIMIT_BYTES`    | `100000000`      | Maximum download size                                                                     |
| `INITIAL_VOLUME`                | `0.35`           | Starting volume as a fraction of max                                                      |
| `DUCKING_MODE`                  | `gentle`         | Auto-duck default: `off`, `gentle`, `strong`                                              |
| `LYRICS_OFFSET_MS`              | `0`              | Shift the lyrics' timing; positive shows them later, for when they run ahead of the audio |
| `LOUDNESS_NORMALIZATION`        | `false`          | Set to `true` to level songs and videos to -14 LUFS                                       |
| `TRACK_PREPARATION_CONCURRENCY` | `2`              | Tracks downloaded and analysed at once, across all huddles                                |
| `MEDIA_CACHE_LIMIT_BYTES`       | `1000000000`     | Disk kept for prepared tracks under `data/cache/media`; `0` disables and clears the cache |
| `MEDIA_CACHE_MAX_AGE_DAYS`      | `30`             | Re-download cached tracks older than this; `0` keeps them until evicted for space         |
| `ALONE_TIMEOUT_MS`              | `120000`         | Leave when alone for this long                                                            |
| `IDLE_TIMEOUT_MS`               | `600000`         | Leave when idle for this long                                                             |
| `PAUSED_TIMEOUT_MS`             | `600000`         | Leave when paused for this long                                                           |
| `CHIME_MEDIA_REGION`            | `ap-southeast-2` | AWS region for Chime media                                                                |

## Video mode

| Variable                       | Default      | Purpose                                                                                                       |
| ------------------------------ | ------------ | ------------------------------------------------------------------------------------------------------------- |
| `VIDEO_DURATION_LIMIT_SECONDS` | `3600`       | Longest video allowed                                                                                         |
| `VIDEO_DOWNLOAD_LIMIT_BYTES`   | `1500000000` | Largest video download                                                                                        |
| `VIDEO_MAX_HEIGHT`             | `720`        | Height videos are downloaded and shared at, from `240` to `1080`; the share is 16:9                           |
| `VIDEO_MAX_FPS`                | `30`         | Frame rate videos are downloaded and shared at, up to `30`                                                    |
| `VIDEO_SESSION_LIMIT`          | `2`          | Huddles that may be in video mode at once; each takes about a CPU core. `0` turns it off                      |
| `VIDEO_CACHE_LIMIT_BYTES`      | `5000000000` | Disk kept for prepared videos under `data/cache/video`, apart from the song cache; `0` disables and clears it |
| `JELLYFIN_ENABLED`             | `true`       | Lets users link their own Jellyfin servers; `false` turns it off                                              |

## Wrapped

Set `WRAPPED=true` to show a Wrapped card on active huddle players so listeners can generate their own year-in-review story, hosted on Cloudflare R2 (or any S3-compatible bucket) under a random per-user slug. Clicking the button again returns the same link right away and refreshes it in place after 24 hours. Deleting all user data removes the hosted page too.

| Variable                       | Default      | Purpose                                                                |
| ------------------------------ | ------------ | ---------------------------------------------------------------------- |
| `WRAPPED`                      | `false`      | `true` enables Wrapped on active players and lets users generate it    |
| `WRAPPED_PUBLIC_URL`           | required\*   | Public base URL for the bucket (e.g. `https://wrapped.example.com`)    |
| `WRAPPED_R2_ENDPOINT`          | required\*   | S3 API endpoint (e.g. `https://<account-id>.r2.cloudflarestorage.com`) |
| `WRAPPED_R2_BUCKET`            | required\*   | Bucket name                                                            |
| `WRAPPED_R2_ACCESS_KEY_ID`     | required\*   | Bucket read/write access key ID                                        |
| `WRAPPED_R2_SECRET_ACCESS_KEY` | required\*   | Corresponding secret access key                                        |
| `WRAPPED_YEAR`                 | current year | Pins the year label and data window (e.g. `2026`)                      |

\*Required when `WRAPPED=true`.

## Runtime and logging

| Variable         | Default                    | Purpose                                                              |
| ---------------- | -------------------------- | -------------------------------------------------------------------- |
| `BIND_ADDRESS`   | `127.0.0.1`                | HTTP bind address (loopback is fine; Compose does not publish ports) |
| `PORT`           | `3210`                     | HTTP port                                                            |
| `LOG_LEVEL`      | `info`                     | Minimum operational log level (`debug`, `trace`, …)                  |
| `LOG_FILE`       | `data/logs/huddlefm.jsonl` | Rotated JSON log path; set empty to disable file logging             |
| `LOG_FILE_SIZE`  | `10m`                      | Maximum size of each log file                                        |
| `LOG_FILE_COUNT` | `7`                        | Rotated files retained in addition to the active file                |

## Media

Chime media needs outbound UDP 3478 or TLS on port 443 to `*.chime.aws`.

Each huddle's media runs in its own process, so a crash ends only that session. Live streams, YouTube videos in video mode and Jellyfin items stream as they play rather than downloading first; a YouTube video also downloads into the video cache behind it.

The Compose file runs those processes in a second container, `media`, so the music keeps playing while `huddlefm` restarts. The player says HuddleFM is updating, and its controls come back once `huddlefm` attaches to the music again. A streamed item picks up again from where it was. `huddlefm` reaches `media` through sockets in `MEDIA_HOST_DIR` (`data/run`), which both containers mount. Without `MEDIA_HOST_DIR`, the media runs inside `huddlefm` and stops whenever it restarts. If nothing attaches within `MEDIA_HOST_ORPHAN_MINUTES` (10, set on the `media` service), the media host leaves the huddle. After a crash or power cut, which saves nothing, `huddlefm` rejoins the huddles it was in if it comes back within 30 minutes; it waits for the network and Slack to come back first, however long they take, and only then starts counting down how long it keeps trying.

`huddlefm` logs `media_host_outdated` when the `media` container runs other media code than its own image. Restarting `media` does stop the music: each session gets the restart notice, and `huddlefm` rejoins the huddle and picks the song up where it was once `media` is back. It waits for `media` for as long as the session would keep (10 minutes) rather than giving up. Both services use the same image, so after pulling a new one, a plain `docker compose up -d` restarts both, which restores the same way; name a service to restart only that one.

With `LOUDNESS_NORMALIZATION` on, songs are re-encoded at -14 LUFS as they download. Videos are measured instead and turned to the same level as they play (lifting a quiet one by at most 6 dB); each measurement is kept, so a video is levelled from its first second every time after.

## YouTube

YouTube sometimes stops downloads with "Sign in to confirm you're not a bot", more often from datacenter addresses. The image includes the [BgUtils](https://github.com/Brainicism/bgutil-ytdlp-pot-provider) proof-of-origin token server, which the bot starts once and keeps running, so yt-dlp's requests carry the tokens a browser's would. It reaches YouTube only through the bot's public-network proxy. Set `BGUTIL_SERVER_HOME` empty to turn it off.

If the bot check keeps coming back, sign yt-dlp in to a YouTube account with its cookies:

1. Use a separate Google account made for the bot, not your own: Google can lock accounts used for automated downloads.
2. In a private browser window, sign in to that account on youtube.com, then open `https://www.youtube.com/robots.txt` in the same tab.
3. Export the window's `youtube.com` cookies in Netscape format, with an extension like [Get cookies.txt LOCALLY](https://github.com/kairi003/Get-cookies.txt-LOCALLY), to `data/youtube-cookies.txt`.
4. Close the private window without signing out, so the browser never rotates those cookies.
5. Set `YOUTUBE_COOKIES_FILE=data/youtube-cookies.txt` and restart.

The bot keeps only the file's YouTube and Google cookies, and writes the ones YouTube rotates back to it, so it stays signed in. If YouTube rejects the cookies, the log says so; export them again.

| Variable               | Default              | Purpose                                                      |
| ---------------------- | -------------------- | ------------------------------------------------------------ |
| `BGUTIL_SERVER_HOME`   | `/opt/bgutil/server` | BgUtils token server to run; empty turns tokens off          |
| `YOUTUBE_COOKIES_FILE` | unset                | Netscape cookies file of the YouTube account to sign in with |

## Logs

HuddleFM writes structured JSON logs to stdout and, by default, rotated files under `data/logs`. Those files survive container recreation because `data` is bind-mounted from the host. Use `LOG_LEVEL=debug` for detailed API and queue activity, or `trace` for playback-position events.

Logs can include Slack user, channel, session, and track identifiers. Credentials and known token fields are redacted. Rotation keeps the active file plus `LOG_FILE_COUNT` older files.

## Analytics

Set `POSTHOG_API_KEY` to send product events and sanitized errors to PostHog. Events use Slack user IDs as distinct IDs and never include Slack names, messages, search text, lyrics, audio, credentials, or raw API payloads. Active users get current-state person properties for their Last.fm and ListenBrainz connections, enabled settings, and scrobbling mode. With `OPENROUTER_API_KEY` set, each AI agent run is also sent to PostHog's LLM analytics as a trace of its model and tool calls, with their timing, token counts, cost and errors, credited to the user who mentioned the bot. The prompt, replies and tool arguments and results are left out unless `POSTHOG_LLM_CONTENT=true`; with it, PostHog keeps what people asked the agent and what it answered, as written, without the redaction product events get. HuddleFM keeps a random system identity in `data/posthog-installation-id`. Analytics is best-effort and disabled when the key is absent.
