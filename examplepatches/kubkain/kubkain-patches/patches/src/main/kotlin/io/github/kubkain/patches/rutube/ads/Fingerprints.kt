package io.github.kubkain.patches.rutube.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * `ru.rutube.adsdk.AdSdk#initialize` - the one way into RuTube's own ad SDK. This
 * call assembles the SDK kernel, and both the banner side (`adsdk/banner/.../BannerApi`,
 * `BannerRulesApi`) and the VAST pre-roll side (`adsdk/video/backend/service/vast`)
 * get their dependencies from it.
 *
 * In 31.14.2 the class name is in the clear, so it is matched by name. The parameter
 * types are all obfuscated, so they are listed as plain objects; that also lets the
 * match survive those types being renamed in a future build.
 *
 * The two string filters are the Kotlin parameter-name null checks generated at the
 * start of the method. They nail down the method without leaning on the obfuscated
 * types, and would break noisily if the argument order ever changed.
 */
object AdSdkInitializeFingerprint : Fingerprint(
    definingClass = "Lru/rutube/adsdk/AdSdk;",
    name = "initialize",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "L", "L"),
    filters = listOf(
        string("appType"),
        string("initBlock"),
    ),
)
