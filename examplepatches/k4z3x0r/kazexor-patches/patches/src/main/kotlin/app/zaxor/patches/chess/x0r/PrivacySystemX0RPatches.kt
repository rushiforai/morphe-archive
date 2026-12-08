/*
 * KazeXor Chess X0R — Original Privacy, Security & System Patches (GPL-3.0).
 */
package app.zaxor.patches.chess.x0r

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private const val X0R = "${Constants.EXTENSION_PACKAGE}/x0r"
private const val TELEMETRY = "$X0R/TelemetryBlocker;"
private const val LINK_SANITIZER = "$X0R/LinkSanitizer;"

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private val STRIP_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.DETECT_SCREEN_CAPTURE",
)

private val blockTelemetryResourcePatch = patch(
    description = "Removes invasive ad-tracking and screenshot-detection permissions from AndroidManifest.xml.",
) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name").ifEmpty { el.getAttributeNS(ANDROID_NS, "name") }
                if (name in STRIP_PERMISSIONS) toRemove += el
            }
            toRemove.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

@Suppress("unused")
val blockTelemetryPatch = patch(
    name = "Block telemetry & trackers",
    description = "Blocks AppsFlyer attribution, analytics event beacons, and invasive AD_ID permissions while keeping game sync and history intact.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch, blockTelemetryResourcePatch)

    execute {
        markFeaturePatched("blockTelemetryPatched")

        var analyticsHooked = 0
        var appsFlyerHooked = 0
        // 1. Short-circuit Chess.com's centralized analytics dispatcher (com.chess.analytics.o)
        mutableClassDefByOrNull("Lcom/chess/analytics/o;")?.let { cls ->
            cls.methods.forEach { m ->
                if (!m.hasFreeLocal()) return@forEach
                when {
                    m.returnType == "Ljava/lang/String;" && (m.name == "A0" || m.name == "D" || m.name == "p0") -> {
                        m.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static { }, $TELEMETRY->shouldBlock()Z
                                move-result v0
                                if-eqz v0, :allow_analytics_str
                                const/4 v0, 0x0
                                return-object v0
                            """,
                            ExternalLabel("allow_analytics_str", m.getInstruction(0)),
                        )
                        analyticsHooked++
                    }
                    m.returnType == "V" && (m.name == "b0" || m.name == "o" || m.name == "z0") -> {
                        m.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static { }, $TELEMETRY->shouldBlock()Z
                                move-result v0
                                if-eqz v0, :allow_analytics_void
                                return-void
                            """,
                            ExternalLabel("allow_analytics_void", m.getInstruction(0)),
                        )
                        analyticsHooked++
                    }
                }
            }
        }

        // 2. Short-circuit Chess.com's AppsFlyerManager.initialize() & b(token)
        mutableClassDefByOrNull("Lcom/chess/features/appsflyer/impl/AppsFlyerManager;")?.let { cls ->
            cls.methods.filter { m ->
                m.hasFreeLocal() && m.returnType == "V" && (
                    m.name == "initialize" ||
                        (m.name == "b" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "Ljava/lang/String;")
                    )
            }.forEach { m ->
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $TELEMETRY->shouldBlock()Z
                        move-result v0
                        if-eqz v0, :allow_af
                        return-void
                    """,
                    ExternalLabel("allow_af", m.getInstruction(0)),
                )
                appsFlyerHooked++
            }
        }
        if (analyticsHooked == 0 || appsFlyerHooked == 0) {
            throw PatchException("BlockTelemetry: expected both analytics ($analyticsHooked) and AppsFlyer ($appsFlyerHooked) hooks")
        }
    }
}

@Suppress("unused")
val sanitizeLinksPatch = patch(
    name = "Sanitize shared links",
    description = "Automatically strips utm_*, ref, fbclid, and marketing tracking query parameters from shared Chess.com links.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("sanitizeLinksPatched")

        var shareIntentHooked = 0
        var shareActionHooked = 0
        // Hook com.chess.utils.android.misc.l.a(String extraText, String subject) -> Intent
        mutableClassDefByOrNull("Lcom/chess/utils/android/misc/l;")?.methods?.firstOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.name == "a" &&
                it.returnType == "Landroid/content/Intent;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                it.implementation != null
        }?.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $LINK_SANITIZER->sanitizeShareText(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p0
                """,
            )
            shareIntentHooked++
        }

        // Hook com.chess.utils.android.misc.l.d(Context, String textToShare, String subject, int title)
        mutableClassDefByOrNull("Lcom/chess/utils/android/misc/l;")?.methods?.firstOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.name == "d" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 4 &&
                it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                it.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                it.implementation != null
        }?.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $LINK_SANITIZER->sanitizeShareText(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                """,
            )
            shareActionHooked++
        }
        if (shareIntentHooked == 0 || shareActionHooked == 0) {
            throw PatchException("SanitizeLinks: expected both share intent ($shareIntentHooked) and share action ($shareActionHooked) hooks")
        }
    }
}

@Suppress("unused")
val biometricAppLockPatch = patch(
    name = "Biometric / PIN app lock & Recents shield",
    description = "Protects Chess.com with Biometric/PIN authentication, configurable relock grace delay, and FLAG_SECURE Recents privacy.",
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val perms = manifest.getElementsByTagName("uses-permission")
            val exists = (0 until perms.length).any { i ->
                (perms.item(i) as? org.w3c.dom.Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
            }
            if (!exists) {
                val perm = doc.createElement("uses-permission")
                perm.setAttribute("android:name", "android.permission.USE_BIOMETRIC")
                manifest.appendChild(perm)
            }
        }
        markFeaturePatched("biometricLockPatched")
    }
}

@Suppress("unused")
val customAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes Chess.com's launcher display name (default: Chess X0R).",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    val appName by stringOption(
        key = "appName",
        default = "Chess X0R",
        title = "App name",
        description = "Launcher display name for the patched Chess.com app.",
        required = true,
    )

    finalize {
        val label = appName?.takeIf { it.isNotBlank() } ?: "Chess X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttributeNS(ANDROID_NS, "android:label", label)
        }
    }
}

@Suppress("unused")
val disablePlayStoreAutoUpdatesPatch = patch(
    name = "Disable Play Store auto-updates",
    description = "Bumps AndroidManifest versionCode to 2147483647 so Google Play Store never silently overwrites your patched Chess.com build.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    finalize {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttributeNS(ANDROID_NS, "android:versionCode", "2147483647")
        }
    }
}
