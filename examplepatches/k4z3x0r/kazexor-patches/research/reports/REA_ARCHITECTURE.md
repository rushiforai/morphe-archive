# KazeXor REA Cross-App Architecture Baseline

Generated: 2026-12-15 20:07 UTC

## Per-App Entry Points & Module Overview

| # | App | Application Class | Launchable Activity | Top Package Modules |
|---:|---|---|---|---|
| 1 | **1.1.1.1 WARP** | `com.cloudflare.app.App` | `com.cloudflare.app.presentation.main.SplashActivity` | `com.google.android` (3821), `com.cloudflare.app` (2793), `com.google.common` (1944) |
| 2 | **Booking** | `com.booking.BookingApplication` | `com.booking.startup.HomeActivity` | `com.google.android` (14523), `com.booking.apollo` (10756), `com.stripe.android` (8708) |
| 3 | **CapCut** | `com.vega.launcher.ScaffoldApplication` | `com.vega.main.MainActivity` | `X` (60488), `com.vega.edit` (27176), `com.xt.retouch` (21345) |
| 4 | **Duolingo** | `com.duolingo.core.DuoApp` | `n/a` | `defpackage` (52011), `com.google.android` (7925), `com.facebook.ads` (3739) |
| 5 | **Facebook** | `com.facebook.katana.app.FacebookApplication` | `n/a` | `X` (259169), `com.meta.hatch` (2062), `com.facebook.messaging` (1605) |
| 6 | **Facebook Lite** | `com.facebook.lite.ClientApplicationSplittedShell` | `com.facebook.lite.MainActivity` | `X` (706), `com.facebook.lite` (30), `com.facebook.errorreporting` (10) |
| 7 | **Google Maps** | `com.google.android.apps.gmm.base.app.GoogleMapsApplication` | `com.google.android.maps.MapsActivity` | `defpackage` (68941), `com.google.android` (1788), `j$.util.stream` (303) |
| 8 | **Google Photos** | `com.google.android.apps.photos.PhotosRoot_Application` | `com.google.android.apps.photos.home.HomeActivity` | `defpackage` (71177), `com.google.android` (1469), `j$.util.stream` (202) |
| 9 | **Instagram** | `com.instagram.app.InstagramAppShell` | `n/a` | `X` (235435), `com.instagram.api` (2586), `com.meta.hatch` (2139) |
| 10 | **Locket Widget** | `com.locket.app.LocketApplication` | `n/a` | `defpackage` (17296), `com.google.android` (4770), `com.appsflyer.internal` (367) |
| 11 | **Messenger** | `com.facebook.messenger.app.MessengerApplication` | `n/a` | `X` (155468), `com.facebook.messaging` (6785), `com.meta.hatch` (2071) |
| 12 | **Netflix** | `o.ApplicationC17538htV` | `com.netflix.mediaclient.ui.launch.UIWebViewActivity` | `o` (48789), `com.google.mediapipe` (1055), `com.google.protobuf` (736) |
| 13 | **Reddit** | `com.reddit.frontpage.FrontpageApplication` | `n/a` | `defpackage` (62314), `com.reddit.mod` (3377), `com.reddit.data` (2561) |
| 14 | **SoundCloud** | `com.soundcloud.android.app.RealSoundCloudApplication` | `com.soundcloud.android.launcher.LauncherActivity` | `com.soundcloud.android` (29043), `com.google.android` (17471), `com.facebook.ads` (3454) |
| 15 | **Spotify** | `com.spotify.music.SpotifyApplication` | `n/a` | `p` (98775), `com.google.android` (1347), `io.reactivex.rxjava3` (1225) |
| 16 | **Threads** | `com.instagram.barcelona.app.BarcelonaAppShell` | `com.instagram.barcelona.mainactivity.BarcelonaActivity` | `X` (133628), `com.instagram.api` (2519), `com.meta.hatch` (2143) |
| 17 | **Tinder** | `com.tinder.application.ReleaseTinderApplication` | `n/a` | `defpackage` (51295), `com.google.android` (3677), `com.facebook.ads` (3445) |
| 18 | **Waze** | `com.waze.mobile.WazeMobileApplication` | `n/a` | `androidx.compose.foundation` (3979), `com.waze.jni` (3834), `androidx.compose.material3` (3428) |
| 19 | **Zalo** | `com.zing.zalo.MainApplication` | `n/a` | `defpackage` (37845), `com.zing.zalo` (5814), `org.bouncycastle.jcajce` (2026) |

## Storage Boundary (Private vs Public)

- **Private Local REA (`rea/`, gitignored):** Full SQLite symbol indexes, priority decompiled Java sources, Smali disassemblies, decoded `AndroidManifest.xml`, and extracted `resources/`.
- **Public Permanent Research (`research/`, tracked in Git):** Clean-room architecture summaries, version metadata, compatibility reports, fingerprints metadata, and cumulative changelogs — zero copyrighted APK binaries or proprietary decompiled code.
