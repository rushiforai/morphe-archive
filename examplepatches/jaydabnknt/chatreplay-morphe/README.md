# ChatReplay for YouTube (Morphe patch)

Adds a **chat replay** button to the YouTube player for videos supported by
[ChatReplay](https://chatreplay.stream). The Twitch chat from the original stream plays in sync
with the video, with Twitch usernames, colours, badges and BTTV / FFZ / 7TV emotes.

- The button sits with YouTube's own player buttons (captions, cast, settings) and fades with them.
  It only appears when ChatReplay has a chat log for the video.
- Portrait: the chat opens in a live-chat style panel under the video.
- Fullscreen / landscape: see-through chat overlay on the right.
- Tap a timestamp in the chat to jump there. Back or ✕ closes the chat.

## Install

1. In Morphe Manager, add this patch source:
   `https://morphe.software/add-source?github=jaydabnknt/chatreplay-morphe`
2. Patch YouTube with the **official Morphe patches plus "ChatReplay"**.
   The official patches are required: ChatReplay uses their video information (current video,
   time, seeking).

## How it works

Only `MainActivity.onCreate` is hooked, so the patch does not depend on obfuscated YouTube code.
At runtime it reads the video ID and time from the official Morphe extension, adds the button to
the player's button container, and hosts ChatReplay's own chat page (the same one its browser
extension embeds) in a WebView. A small wrapper page speaks the extension's message protocol with
it (`init`, `getTime`, `seek`, play/pause, dark mode).

Chat replays are only available on videos of channels that take part in ChatReplay.
If you enjoy it, consider supporting ChatReplay: https://ko-fi.com/chatreplay

## Development

Every push to `main` builds the bundle in GitHub Actions and publishes a release (use `feat:` /
`fix:` commit messages). `./gradlew :patches:buildAndroid` builds `patches/build/libs/patches-*.mpp`.
