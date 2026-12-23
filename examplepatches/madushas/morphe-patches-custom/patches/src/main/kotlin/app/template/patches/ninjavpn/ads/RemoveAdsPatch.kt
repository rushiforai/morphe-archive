package app.template.patches.ninjavpn.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.ninjavpn.NinjaAdPreload
import app.template.patches.ninjavpn.NinjaAdRewardGate
import app.template.patches.ninjavpn.callsMethod
import app.template.patches.ninjavpn.forceMoveResultAfter
import app.template.patches.ninjavpn.requireUniqueMethod
import app.template.patches.shared.Constants.NINJAVPN_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.ensureRegisters
import app.template.patches.shared.patchLog
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * AdMob components declared by Ninja VPN 1.4.8. They only exist to auto-initialise
 * and host the rewarded ad shown before a free connect.
 */
internal val NINJA_AD_COMPONENTS = listOf(
    "com.google.android.gms.ads.AdActivity",
    "com.google.android.gms.ads.OutOfContextTestingActivity",
    "com.google.android.gms.ads.NotificationHandlerActivity",
    "com.google.android.gms.ads.AdService",
    "com.google.android.gms.ads.MobileAdsInitProvider",
)

/** Advertising-ID / AdServices permissions that exist only for AdMob. */
internal val NINJA_AD_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

/** AdMob initialisation meta-data removed with the ad SDK. */
internal val NINJA_AD_METADATA = setOf(
    "com.google.android.gms.ads.APPLICATION_ID",
    "com.google.android.gms.ads.flag.OPTIMIZE_AD_LOADING",
    "com.google.android.gms.ads.flag.OPTIMIZE_INITIALIZATION",
)

/**
 * Removes Ninja VPN's rewarded ad.
 *
 * ## Recon (1.4.8)
 * The only ad placement is a **rewarded** AdMob unit
 * (`ca-app-pub-1492605840403052/9382968948`, area `CONNECT`) created in
 * `Lj13;-><init>(Dashboard)` and served through `Lm11;` / `Ld3;`:
 *
 *  - `Lm11;->a()Z` decides whether the connect flow must show an ad first
 *    (it reads the reward timestamps from `Config$Tag.REWARDS`).
 *  - `Ld3;->b()V` preloads the ad when `Toggle.ADMOB.enable()` is true.
 *  - `Lh;->a(Lxs0;)V` only asks for the ad when `m11.a()` is true and the user
 *    is not Premium.
 *
 * The patch forces `m11.a()` to false (no ad gate) and the `Toggle.ADMOB`
 * result in `d3.b()` to false (no preload), then disables the AdMob manifest
 * components and strips the advertising permissions. No entitlement is
 * claimed by this patch.
 */
@Suppress("unused")
val ninjaRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the rewarded ad shown before a free VPN connect: disables the " +
        "ad gate and preload, turns off AdMob's manifest components and strips the " +
        "advertising-ID / AdServices permissions. Does not change any premium entitlement.",
    default = true,
) {
    category("Ads")
    compatibleWith(NINJAVPN_COMPATIBILITY)

    execute {
        NinjaAdRewardGate.requireUniqueMethod("m11.a() ad gate").apply {
            clearBody()
            ensureRegisters(1)
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }

        NinjaAdPreload
            .requireUniqueMethod("d3.b() ad preload")
            .forceMoveResultAfter(
                "d3.b() Toggle.ADMOB result",
                callsMethod("Lapp/ninjavpn/android/app/enums/Toggle;", "enable", "Z"),
                0,
            )

        document("AndroidManifest.xml").use(::applyNinjaAdManifest)
        patchLog("Ninja VPN rewarded ad removed")
    }
}

/** Manifest cleanup shared with the unit tests (single pass: removing a permission twice is a fail-closed error). */
internal fun applyNinjaAdManifest(document: Document) {
    val elements = document.getElementsByTagName("*")
    val disabled = mutableSetOf<String>()
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        val name = element.getAttribute("android:name")
        if (name !in NINJA_AD_COMPONENTS) continue
        element.setAttribute("android:enabled", "false")
        if (element.getAttribute("android:exported").isNotEmpty()) {
            element.setAttribute("android:exported", "false")
        }
        disabled += name
    }
    val missingComponents = NINJA_AD_COMPONENTS.filterNot { it in disabled }
    if (missingComponents.isNotEmpty()) {
        throw PatchException(
            "Remove ads: AdMob manifest components not found: " +
                missingComponents.joinToString(", "),
        )
    }

    val removedPermissions = mutableSetOf<String>()
    for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
        val permissions = document.getElementsByTagName(tag)
        for (i in permissions.length - 1 downTo 0) {
            val element = permissions.item(i) as? Element ?: continue
            val name = element.getAttribute("android:name")
            if (name in NINJA_AD_PERMISSIONS) {
                removedPermissions += name
                element.parentNode.removeChild(element)
            }
        }
    }
    val missingPermissions = NINJA_AD_PERMISSIONS.filterNot { it in removedPermissions }
    if (missingPermissions.isNotEmpty()) {
        throw PatchException(
            "Remove ads: advertising permissions not found: " +
                missingPermissions.joinToString(", "),
        )
    }

    val metadata = document.getElementsByTagName("meta-data")
    for (i in metadata.length - 1 downTo 0) {
        val element = metadata.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in NINJA_AD_METADATA) {
            element.parentNode.removeChild(element)
        }
    }
}
