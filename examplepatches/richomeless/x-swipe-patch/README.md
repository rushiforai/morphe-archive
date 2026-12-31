<div align="center">

<img src=".github/assets/banner.svg" alt="X Swipe Patches" width="100%">

**Morphe patches for X — the things X doesn't give you.**
*Designed to be applied together with the [Piko patches](https://github.com/crimera/piko).*

**Always kept in sync with Piko patch pre-release — patch them together
with confidence. ☄️**

<a href="https://morphe.software/add-source?github=richomeless/x-swipe-patch">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

</div>

This bundle started with swipe-to-dismiss in X's video viewer. **X 12.53
shipped it natively** — **Mission accomplished**, swipe patches retired. What
stayed is everything else X still doesn't give you.

## 🚀 How to use

Add this repo as a patch source in Morphe Manager
(`https://github.com/richomeless/x-swipe-patch`), patch X
**12.53.0-prod.01**, and pick your patches — each is independent.
Settings live in-app under **Piko settings → Swipe Patches**.

**Works with Piko:** add both sources and select patches from both bundles
for the same APK. Include Piko's **NewX settings** + this bundle's
**Patch settings** for the in-app section, and use a Piko build that
supports the same X version (currently its development builds).
Experimental changes land in this source's **pre-release** channel first.

<div align="center">
  <img src=".github/assets/ambient.svg" alt="Ambient mode" width="31%">
  <img src=".github/assets/audio.svg" alt="Duck other audio" width="31%">
  <img src=".github/assets/spaces.svg" alt="Spaces patches" width="31%">
</div>

## 🎬 Video & audio

- **Ambient mode** — soft glow around the player following the video's
  colours, with Reach & Blur settings. Back by request (issue #7).
- **Duck other audio** — other apps get quieter instead of stopping when a
  video plays with sound.
- **Swipe video to dismiss** — grab the video and throw it any way; it
  follows your finger. X is rolling this gesture out per account — this
  turns it on for everyone.

## 🧭 Interface

- **Modern side menu** — page slides aside; only a nearly horizontal swipe
  (or your profile pic) opens it, no more accidental diagonal opens.
- **Translate in text selection** — Translate button next to Copy / Ask Grok.
- **Unlock app icons** — Premium icons without a subscription, no reset,
  no analytics event. Pick yours in Piko settings → Swipe Patches →
  Video viewer → App icon.
- **Frosted glass navigation bar** — X's frosted glass bottom navigation
  bar and header, with the minimized Spaces bar glassed too, for accounts
  where X has not enabled them yet.
- **Patch settings** — this bundle's in-app settings section.

## 🔑 Account & access

- **Import/Export login token** — move your account to another
  profile/device, e.g. where Play Integrity blocks sign-in.
  ⚠️ Treat the exported token **like a password**.
- **Bypass country withheld restrictions** — see withheld content via your
  own proxy or serverless relay (tutorial below). Nothing routes through
  anyone else's server by default. *(Off by default.)*

## 🎙️ Spaces *(experimental)*

**Open mics first** · **Smooth Spaces movement** ·
**Sync Spaces mic with audio** — speakers sorted by who's talking, avatars
that slide instead of jump, mic states in sync with what you hear.

<img src=".github/assets/divider.svg" alt="" width="100%">

## 🌍 Tutorial: your own serverless withheld bypass

Route X's API traffic through a tiny relay **you own** — no VPN, no
third-party server. Three modes: **fallback only** (default, zero setup,
withheld posts fetched via FxTwitter), **serverless relay** (the full fix,
below), or your own **SOCKS5/HTTP proxy**.

**1. Deploy the relay — AWS Lambda** *(recommended: you pick the region)*

Create a Node.js 20.x function in a region where the content isn't withheld
(e.g. `eu-west-1`), paste this, deploy, then add a **Function URL**
(auth: NONE) and copy it:

```js
export const handler = async (event) => {
  const qs = event.rawQueryString ? `?${event.rawQueryString}` : "";
  const headers = { ...event.headers };
  delete headers.host; delete headers["content-length"];
  const method = event.requestContext.http.method;
  const res = await fetch(`https://api.x.com${event.rawPath}${qs}`, {
    method, headers, redirect: "manual",
    body: ["GET", "HEAD"].includes(method) ? undefined
      : Buffer.from(event.body || "", event.isBase64Encoded ? "base64" : "utf8"),
  });
  const out = {};
  res.headers.forEach((v, k) => { if (k !== "content-encoding") out[k] = v; });
  return { statusCode: res.status, headers: out,
           body: Buffer.from(await res.arrayBuffer()).toString("base64"),
           isBase64Encoded: true };
};
```

*Deno Deploy / Cloudflare Workers work too with the same forward-to-
`api.x.com` idea — but edge platforms may serve you from a nearby
datacenter, so Lambda's fixed region is more reliable.*

**2. Point the patch at it** — in Morphe, open the options of
**Bypass country withheld restrictions**, set **Serverless API relay URL**
to your function URL, keep the fallback on as a safety net, patch, done.

**Good to know:** traffic goes phone → your function → X, and the relay
only ever talks to `api.x.com`. Keep the URL private (anyone with it can
use your relay), media still loads directly so video stays fast, and a
personal relay costs effectively nothing on the free tier.

<img src=".github/assets/divider.svg" alt="" width="100%">

## 📦 Patches list

<!-- PATCHES_START -->
> **[v1.14.0](https://github.com/richomeless/x-swipe-patch/releases/tag/v1.14.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**21 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Twitter**](PATCHES.md#twitter-comtwitterandroid) | 21 | `12.54.3-prod.01`, `12.53.0-prod.01` | [`com.twitter.android`](https://play.google.com/store/apps/details?id=com.twitter.android) |
<!-- PATCHES_END -->

**Build locally:** `./gradlew buildAndroid` → `patches/build/libs/patches-*.mpp`,
patch with [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop).

**License:** [GPL-3.0](LICENSE). **Credits:** *Bypass country withheld
restrictions* is from the *X Withheld Bypass Patches* bundle by
**MrTheenD** (GPLv3), kept as published. Built for
[Morphe](https://morphe.software), alongside Piko.
*Not affiliated with X Corp.*
