# dashhook sources

Kotlin patches in this repository ship a prebuilt `dashhook.dex` at
`patches/src/main/resources/moviebox/dashhook.dex`. The `Playback` patch copies it
into the patched APK as an extra dex and registers `hx.AppPatch` as the app hook, so
everything in this directory runs inside MovieBox at runtime.

The sources are derived from
[hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches)
(`extensions/moviebox/src/main/java/hx`, GPL-3.0-only, Copyright (C) 2026 hxreborn)
and carry the following additions:

| File | Change |
| --- | --- |
| `hx/ads/CommerceRewriter.java` | New. Removes product entries (`price`, `originalPrice`, `imageUrl`, `discount`, `productItems`) and invite/premium members (`inviteH5Url`, `inviteRewardDays`, `inviteBannerEnabled`, `remindData`) from API responses. |
| `hx/ads/PromotionRewriter.java` | Drops shop sections by section type and by product payload, and extends the promotion targets with `/invite`, `/fission`, `/task`, `/welfare`, `/lottery`, `/shop`, `/mall`, `/product`, `/sku`. |
| `hx/rewrite/DashInterceptor.java` | Scrubs every `/wefeed-mobile-bff/` response through `CommerceRewriter` before the endpoint specific rewrites, gated by two marker assets. |
| `hx/platform/MarkerAsset.java` | New. Generic marker asset reader (`hx_hide_shopping`, `hx_hide_premium_offers`). |
| `hx/AppPatch.java` | Reads both markers and passes them to `DashInterceptor`. |

Rebuild after any change:

```bash
ANDROID_HOME=/path/to/sdk R8_JAR=/path/to/r8.jar ./hook/build.sh
```

`D8=/path/to/d8` works too when build-tools are installed. The script writes
`patches/src/main/resources/moviebox/dashhook.dex`.
