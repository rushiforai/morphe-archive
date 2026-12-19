# Adblockify Android Port & Ad Slot Request Blocking

This fork adds two coordinated ad-blocking layers on top of `spicetify/morphe-patches` for Spotify Android (`9.2.4.2644`, ARM64):

1. **`adblockify` (inside `Spicetify extensions`)** — Android port registered under `rxri/spicetify-extensions/adblock/adblock.js` so it appears as enabled/ported in the **Spicetify Marketplace → Extensions** tab:
   - **Audio ad auto-mute**: watches `ContextPlayer/GetState` (`is_advertisement`) via `PlayerBridge` and mutes `AudioManager.STREAM_MUSIC` while an ad plays, restoring media sound as soon as music returns (without overriding a phone that the user already muted).
   - **Cosmos adblock requests**: sends `POST sp://ads/v1/testing/playtime` (`{"value":-100000000000}`) and `GET sp://ads/v1/slots` through `PlayerBridge` / `NativeRouter`, reporting the live router response in the extension's status line.
   - **Optional single-shot ad skip**: opt-in toggle (`Try skipping ads`) that sends `SkipNext` once per ad UID.

2. **`Block ad slot requests` (`AdSlotsPatch`)** — Experimental bytecode patch (derived from upstream PR #47) that hooks Spotify's ad-slot dispatcher and suppresses `now` and `fetch` requests on `app-open`, `preroll`, and `marquee` slots while letting `clear`, `clear_all`, and all other slots run unchanged.

## Relation to Desktop `adblockify`

Desktop `adblockify` (`rxri/spicetify-extensions/adblock/adblock.ts`) runs inside Spotify Desktop's CEF/Chromium web layer (`Spicetify.Platform`, webpack/rspack module scanning, DOM/CSS, `RemoteConfigDebugAPI`). None of that web layer exists on Android.

| Desktop `adblockify` feature | Android status in this fork |
| --- | --- |
| Audio ad silencing / interruption removal | Auto-mutes media audio on `is_advertisement` + `Block ad slot requests` (`preroll`, `app-open`, `marquee`) + Cosmos `sp://ads/v1/*` requests |
| Home / Browse / Now Playing UI ad hiding (CSS) | Native bytecode patches: **Hide Home and Browse ads** (`BrandAdsPatch`) and **Hide player ad cards** (`PlayerAdCardsPatch`) |
| Hide Premium upgrade tab | Native bytecode patch: **Hide Premium tab** (`PremiumTabPatch`) |
| Unlock forced shuffle / repeat / modifiable queue on Free | **Not possible client-side** on modern Spotify Android due to Play Integrity attestation & server/core `Restrictions` enforcement (`FORBIDDEN` / `noSeeking` / `noPlayNext`) |

## How `Block ad slot requests` works

All ad slot requests in Spotify `9.2.4.2644` pass through one static method, `Lp/e5d1;->a(Lp/e5d1;, Lp/hx0;, Lp/v3d1;, Ljava/util/Map;, Lp/gnn;, I)Ljava/lang/Object;`.

| Class | Role | Checked in the dex |
| --- | --- | --- |
| `Lp/hx0;` | A slot (`a: String`): `preroll`, `stream`, `marquee`, `sponsored-playlist`, `app-open`, `embedded-npv`, `now-playing-bar`, etc. | yes |
| `Lp/v3d1;` | The action (`a: String`): `now`, `fetch`, `clear`, or `clear_all`. | yes |
| `Lp/kdr0;` | The job that sends the request to Spotify's native `Slots` Esperanto RPC. | yes |
| `Lp/x3d1;` | The "no ad" singleton (`a`), implementing `Lp/y3d1;`. | yes |

The hook reads slot ID and action string and calls `AdSlots.suppress(slot, action)`. When true (`now` or `fetch` on `app-open`, `preroll`, or `marquee`), the dispatcher immediately returns `x3d1.a`. Other slots and `clear` / `clear_all` run unchanged. The switch in **Spicetify → Ads → Block ad slot requests** takes effect immediately without restarting Spotify.

## Structural checks (`verify_ad_slots.py`)

```sh
pip install androguard
unzip Spotify.apkm -d apkm && unzip apkm/base.apk 'classes*.dex' -d dex
python3 -I scripts/verify_ad_slots.py dex 9.2.4.2644
```

For `9.2.8.2982` (standalone **Block ad slot requests (no settings)** only):

```sh
python3 -I scripts/verify_ad_slots.py dex 9.2.8.2982
```

## Limitations

- Blocking ads violates Spotify's Terms of Service. Use at your own risk.
- Audio/in-stream ads decided natively or server-side may still play as an ad slot; **Mute audio ads** in `adblockify` silences them automatically while they play.
- `Block ad slot requests` has not yet been runtime-verified on a physical Android device with a live Free account; turn it off in **Spicetify → Ads** if playback misbehaves.
