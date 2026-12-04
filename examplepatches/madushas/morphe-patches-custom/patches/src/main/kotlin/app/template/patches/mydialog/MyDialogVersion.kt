package app.template.patches.mydialog

import app.morphe.patcher.patch.BytecodePatchContext

/**
 * MyDialog ships two different native layouts under the same package:
 *
 *  - **18.6.5** — R8 with short main-dex names kept (`MainActivity.A1/B1/Z1/a2/c2`,
 *    `SecurityManager`, `CustomCertificatePinner`, `CtApi`, `AppEventQueue`).
 *  - **18.7.0** — rebuilt with a different R8 configuration: 2 dexes instead of 6,
 *    the security flow moved into a lambda (`a/bs0`), CleverTap init into
 *    `a/qw.m(Context)`, the whole Facebook app-event uploader stripped out,
 *    PairIP removed, and `OkHttpUtils` inlined into `RNSslPinningModule.fetch`.
 *
 * Every bytecode patch branches on this gate and anchors the layout it found,
 * so the bundle keeps supporting both targets from one Compatibility entry.
 * Discriminator: the Facebook app-event queue exists ONLY in 18.6.5 — 18.7.0
 * stripped `com.facebook.appevents` entirely (verified in both apktool trees).
 *
 * Naming warning (cost a failed build): jadx renames short obfuscated class
 * names (`qw` -> `C4230qw`, `vF` -> `C4946vF`) when --deobf-min 3 is set. All
 * anchors must come from the apktool smali tree, never from jadx names.
 */
internal fun BytecodePatchContext.isRebuiltNative(): Boolean =
    mutableClassDefByOrNull("Lcom/facebook/appevents/AppEventQueue;") == null
