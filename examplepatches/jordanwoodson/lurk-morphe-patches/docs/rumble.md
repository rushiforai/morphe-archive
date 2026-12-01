# Rumble

## Playback and Premium

**Block ads** blocks video and feed ads and filters boosted videos, including when signed out.
**Local Premium features** removes ads and Premium offers after the app refreshes your signed-in profile.
Rumble still checks your subscription for Premium-only videos, streams and downloads.

**Remote control** lets you pause with OK, Enter or Space, skip with the arrow keys and leave with Back.

## Privacy

- **Disable analytics** blocks search, click and playback reports to `e.rumble.com`. Allow watch progress if you use signed-in watch history.
- **Hide cookie notice** disables the Ketch consent prompt and consent-based tracking. Push notifications use Airship with its analytics off.
- **Guest chat** opens the live chat connection without your session cookie. Video details and emote requests still use your account.
- **Clean share links** strips the whole query string from shared Rumble links.

## Development

Rumble uses Android bytecode and Compose. Match methods by strings, signatures and instructions.
The playback patches share a speed store. The chat patches share message and filter hooks.
The profile patch matches the field read for `isPremium`. The profile hook was inspired by the
[profile-entry approach](https://github.com/arandomhooman/hoomans-morphe-patches/blob/018277825a611ad61f3a16a70e562291c06f4081/patches/src/main/kotlin/hooman/morphe/patches/rumble/premium/UnlockPremiumPatch.kt).

The 3.24.0 checks covered all patches, extension hooks, the Rumble probes and emulator startup.

[Patch sources and fingerprints](../patches/src/main/kotlin/io/github/jordanwoodson/patches/rumble) · [Tests](../tests/rumble) · [Earlier implementation notes](https://github.com/jordanwoodson/lurk-morphe-patches/blob/88637d06c9e562c9a6f6659cae3396b5f22261a6/docs/rumble.md)
