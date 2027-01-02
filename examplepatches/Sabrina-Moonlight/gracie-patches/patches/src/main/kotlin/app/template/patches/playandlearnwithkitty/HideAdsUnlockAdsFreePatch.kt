package app.template.patches.playandlearnwithkitty

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.inputStreamFromBundledResource
import java.util.logging.Logger

/**
 * Play and Learn with Kitty 13.4 (vc 134) — v6
 *
 * Aligns with gracie-patches patterns (foldy/ntiles/kidslearning):
 * - custom = { method, classDef -> } for inner LuaLoader$ classes
 * - returnEarly(0) for int JNI invoke methods
 * - rawResourcePatch + inputStreamFromBundledResource for assets
 * - resource.car same-length module path renames (Corona require fails)
 *
 * Ads: IronSource required; SuperAwesome/Kidoz/Firebase optional (runCatching).
 * UI: blank MoreApps/shop PNGs + break crossselling module requires.
 */

private val PLAY_AND_LEARN_WITH_KITTY = Compatibility(
    name = "Play and Learn with Kitty",
    packageName = "com.taptaptales.playandlearnwithkitty",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xE91E63,
    targets = listOf(
        AppTarget(version = "13.4", versionCode = 134),
        AppTarget(version = null),
    ),
)

private object IronSourceShowFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    strings = listOf("rewardedVideo", "offerwall", "position"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/ironSource/LuaLoader\$show;" && method.name == "invoke"
    },
)

private object IronSourceLoadFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    strings = listOf("tablet", "placement"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/ironSource/LuaLoader\$load;" && method.name == "invoke"
    },
)

private object IronSourceIsLoadedFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    strings = listOf("rewardedVideo", "offerwall", "interstitial"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/ironSource/LuaLoader\$isLoaded;" && method.name == "invoke"
    },
)

private object SuperAwesomeShowFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/superawesome/LuaLoader\$Show;" && method.name == "invoke"
    },
)

private object SuperAwesomeLoadFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/superawesome/LuaLoader\$Load;" && method.name == "invoke"
    },
)

private object SuperAwesomeIsLoadedFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/superawesome/LuaLoader\$IsLoaded;" && method.name == "invoke"
    },
)

private object KidozShowFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/kidoz/LuaLoader\$Show;" && method.name == "invoke"
    },
)

private object KidozLoadFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/kidoz/LuaLoader\$Load;" && method.name == "invoke"
    },
)

private object KidozIsLoadedFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/kidoz/LuaLoader\$IsLoaded;" && method.name == "invoke"
    },
)

private object FirebaseLogEventFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Lcom/naef/jnlua/LuaState;"),
    custom = { method, classDef ->
        classDef.type == "Lplugin/firebaseAnalytics/LuaLoader\$logEvent;" && method.name == "invoke"
    },
)

private val UI_ASSET_REPLACEMENTS = listOf(
    "assets/resource/common/moreappsframe.png" to "moreappsframe.png",
    "assets/resource/common/moreappsmask.png" to "moreappsmask.png",
    "assets/resource/common/shopbutton.png" to "shopbutton.png",
    "assets/resource/parentsarea/moreappsbutton.png" to "moreappsbutton.png",
    "assets/resource/parentsarea/moreappsbutton_tap.png" to "moreappsbutton_tap.png",
    "assets/resource/marketingpopups/moreappbg.png" to "moreappbg.png",
)

/** Same-length renames so Corona require of promo modules fails (no button/hitbox). */
private val CAR_MODULE_RENAMES = listOf(
    "core.libs.crossselling.moreappsbutton" to "core.libs.crossselling.xoreappsbutton",
    "core.libs.crossselling.moreappspopup" to "core.libs.crossselling.xoreappspopup",
    "core.libs.crossselling.storebutton" to "core.libs.crossselling.xtorebutton",
    "core.libs.crossselling.crosspromotionbanner" to "core.libs.crossselling.xrosspromotionbanner",
    "scenes.lib.moreappsbutton" to "scenes.lib.xoreappsbutton",
    "scenes.lib.moreappspopup" to "scenes.lib.xoreappspopup",
    "scenes.lib.storebutton" to "scenes.lib.xtorebutton",
)

private fun ByteArray.indexOfSlice(needle: ByteArray, from: Int = 0): Int {
    outer@ for (i in from..size - needle.size) {
        for (j in needle.indices) {
            if (this[i + j] != needle[j]) continue@outer
        }
        return i
    }
    return -1
}

private fun pushFalseAndReturn1(): String =
    """
        const/4 v0, 0x0
        invoke-virtual {p1, v0}, Lcom/naef/jnlua/LuaState;->pushBoolean(Z)V
        const/4 v0, 0x1
        return v0
    """

private val hidePromoUiAndCarPatch = rawResourcePatch {
    execute {
        val log = Logger.getLogger("playandlearnwithkitty.ui")

        for ((apkPath, bundledName) in UI_ASSET_REPLACEMENTS) {
            val target = get(apkPath, true)
            if (!target.exists()) {
                log.warning("skip missing $apkPath")
                continue
            }
            val stream = inputStreamFromBundledResource("playandlearnwithkitty", bundledName)
                ?: throw PatchException("bundled resource missing: $bundledName")
            stream.use { input -> target.outputStream().use { out -> input.copyTo(out) } }
            log.info("blanked $apkPath")
        }

        val car = get("assets/resource.car", true)
        if (!car.exists()) {
            throw PatchException("assets/resource.car missing")
        }

        val bytes = car.readBytes()
        var changed = 0
        for ((old, new) in CAR_MODULE_RENAMES) {
            require(old.length == new.length)
            val oldB = old.toByteArray(Charsets.ISO_8859_1)
            val newB = new.toByteArray(Charsets.ISO_8859_1)
            var idx = 0
            var n = 0
            while (true) {
                val at = bytes.indexOfSlice(oldB, idx)
                if (at < 0) break
                for (k in newB.indices) bytes[at + k] = newB[k]
                n++
                idx = at + oldB.size
            }
            if (n > 0) {
                log.info("resource.car: $old ($n)")
                changed += n
            } else {
                log.warning("resource.car: no hit $old")
            }
        }
        if (changed == 0) {
            throw PatchException("resource.car: zero module path replacements")
        }
        car.writeBytes(bytes)
        log.info("resource.car replacements: $changed")
    }
}

@Suppress("unused")
val hideAdsUnlockAdsFreePatch = bytecodePatch(
    name = "Hide ads and unlock ads-free",
    description = "Blocks IronSource, SuperAwesome and Kidoz ads; blanks MoreApps and shop button art; renames crossselling module paths in resource.car so promo UI is not created.",
    default = true,
) {
    compatibleWith(PLAY_AND_LEARN_WITH_KITTY)
    dependsOn(hidePromoUiAndCarPatch)

    execute {
        // IronSource (primary) — required match
        IronSourceShowFingerprint.method.returnEarly(0)
        IronSourceLoadFingerprint.method.returnEarly(0)
        IronSourceIsLoadedFingerprint.method.addInstructions(0, pushFalseAndReturn1())

        // Optional mediators
        runCatching {
            SuperAwesomeShowFingerprint.method.returnEarly(0)
            SuperAwesomeLoadFingerprint.method.returnEarly(0)
            SuperAwesomeIsLoadedFingerprint.method.addInstructions(0, pushFalseAndReturn1())
        }
        runCatching {
            KidozShowFingerprint.method.returnEarly(0)
            KidozLoadFingerprint.method.returnEarly(0)
            KidozIsLoadedFingerprint.method.addInstructions(0, pushFalseAndReturn1())
        }
        runCatching {
            FirebaseLogEventFingerprint.method.returnEarly(0)
        }
    }
}
