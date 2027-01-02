Warning: AI generated almost all of this code. Most of it hasn’t been reviewed. Use at your own risk.

# HuddleFM

A self-hosted music bot for Slack huddles.

## Features

- Search YouTube for songs, albums and playlists, or paste links from YouTube, SoundCloud and more
- Reorder, shuffle or loop a shared queue
- Control playback, volume and permissions in Slack
- See album art, progress and synced lyrics on the bot’s video tile
- Autoplay related songs from YouTube or mix the group’s favourites. Tap 💖 to hear a song more often
- Watch YouTube or Jellyfin together with captions and chapters
- Stream live from YouTube and Twitch
- Scrobble to Last.fm and ListenBrainz
- Lower the music automatically when someone speaks
- Run multiple huddles at once, with recaps and a stats canvas
- Reconnect without losing the queue
- Self-host with Docker Compose

## Client plugins

[Taut](clients/taut/) and [Slick](clients/slick/) put the player, queue and settings in the huddle toolbar. [Download the plugins](https://ingoau.github.io/huddlefm/#plugins).

On Android, the [Morphe patch](clients/morphe/) adds a now playing card above the huddle buttons and controls under **More Options**. It works with or without [Slick Android](https://github.com/3kh0/slick-morphe).

## Usage

Invite HuddleFM to your huddle or mention it in the thread. You become the host and the bot posts the player there. Send `@HuddleFM` on its own to repost the player.

- **Settings** controls permissions, autoplay and video mode. Channel managers can save defaults and have HuddleFM join every new huddle automatically.
- **DM the bot** to manage scrobbling, your contributions to the huddle mix and Jellyfin. Open **Your data** to see or delete your history and saves.
- In DM settings, open **Channels** to manage sessions, auto join, defaults and saves for channels you manage. Channel managers and workspace admins can end a session or turn HuddleFM off for the channel. Turning it off ends the session and blocks new ones.
- **Watch one video** by mentioning `@HuddleFM` with a YouTube video link in the huddle thread before the bot joins. It shares the video and leaves when it ends. Choose **Continue as session** to keep watching and open the full player and queue.
- **Video mode** uses one of the huddle’s two screen shares.
- **Jellyfin** requires a server reachable from the internet. Paste a link from its web app into **Add to queue** and approve the Quick Connect code. Only you can use your linked servers.
- **Mention the bot** with a command or link. Try `@HuddleFM skip`, `@HuddleFM volume up` or `@HuddleFM help` for the list. Commands run immediately and tolerate small typos. With `OPENROUTER_API_KEY` set, other requests like `@HuddleFM add three songs by Radiohead` go to a rate-limited AI agent. Both use your permissions and reply privately.

## Self hosting

Use a dedicated Slack account for HuddleFM. You’ll need its browser session credentials.

1. Download `compose.yaml`.

```sh
curl -fsSL -o compose.yaml https://raw.githubusercontent.com/ingoau/huddlefm/main/compose.yaml
```

2. Create `.env` next to it.

```sh
SLACK_WORKSPACE_URL=https://example.slack.com
SLACK_XOXC=xoxc-...   # Browser session token
SLACK_XOXD=xoxd-...   # Browser `d` cookie for that session
```

On first start, HuddleFM creates and installs its Slack app as the bot user and stores the tokens in `data/`. If admin approval is required, it asks once and waits up to five minutes. Without approval, it exits and checks again on each restart. For new permissions, HuddleFM updates the app and keeps running with its existing permissions while it waits for approval.

On Enterprise Grid, set `SLACK_ENTERPRISE_XOXC` and `SLACK_TEAM_ID` too. Keep `SLACK_XOXC` for app setup.

To use your own app, set both `SLACK_XOXP` (user token) and `SLACK_XAPP` (app-level token). Startup fails if either is missing or the app belongs to a different Slack user. With your own app on Enterprise Grid, you can omit `SLACK_XOXC`.

3. Create `data/` and give the container user ownership. Otherwise Docker creates it as root on Linux and HuddleFM can’t write to it.

```sh
mkdir -p data && sudo chown 1000:1000 data
```

4. Start HuddleFM.

```sh
docker compose up -d
```

Data and logs live in `./data`. Update with `docker compose pull huddlefm && docker compose up -d huddlefm`. Music keeps playing while the controls restart.

If you see `media_host_outdated` in the logs, run `docker compose up -d media` to update the playback container. Sessions get a restart notice and resume after a short pause. `docker compose up -d` updates both containers.

See [configuration](docs/configuration.md) for scrobbling, playback limits, YouTube sign-in and other options.

## About this project

~~I~~ Codex built this for the Hack Club Slack because we didn't really have any music bots. We did have a bot that could join huddles, but it was more for video, and required one of the two precious screen sharing slots to be used.

I decided to build a bot that was really intuitive for music, and would just work. I started planning it, going back and forth with Codex and making sure it was on the right track. I was happy with the plan and told it to implement it. One hour later I had something that mostly worked!

I worked on it for a few days, fixing bugs, adding lots of features, and I'm mostly happy with the state of it now! I even got Claude to review it and it said it wasn't just classic AI slop so I guess that's good?
