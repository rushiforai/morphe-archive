// patches/src/main/kotlin/app/zaxor/patches/netflixtv/NetflixTvPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 7 Non-Root Policy-Clean Patches for Netflix (Android TV) X0R
// GPL-3.0 credits: ajstrick81/morphe-androidtv-patches (580fc72), ineednotitle/Proteus-Patches (9d5c9a1), MorpheApp
// Policy note: Widevine DRM, DexGuard CertCheck, and account-sharing Household checks are strictly untouched.

package app.zaxor.patches.netflixtv

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.netflixtv.shared.NetflixTvConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflixtv.shared.NetflixTvConstants.CATEGORY_SETTINGS
import app.zaxor.patches.netflixtv.shared.NetflixTvConstants.CATEGORY_SYSTEM
import app.zaxor.patches.netflixtv.shared.NetflixTvConstants.CATEGORY_UI
import app.zaxor.patches.netflixtv.shared.NetflixTvConstants.COMPATIBILITY_NETFLIX_TV
import app.zaxor.patches.netflixtv.shared.NetflixTvConstants.CORE_CLASS
import app.zaxor.patches.netflixtv.shared.NetflixTvConstants.EXTENSION_FILE
import app.zaxor.patches.netflixtv.shared.NetflixTvConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.netflixtv.shared.NetflixTvFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val NFTV_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private const val NFTV_APP_CLASS = "Lcom/netflix/ninja/NetflixApplication;"

private fun resolveNetflixTvAppOnCreate(): MutableMethod {
    if (classDefByOrNull(NFTV_APP_CLASS) != null) {
        val mut = mutableClassDefBy(NFTV_APP_CLASS)
        mut.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() }?.let { return it }
    }
    var fallback: String? = null
    classDefForEach { cls ->
        if (fallback == null &&
            (cls.superclass == "Landroid/app/Application;" || cls.type.contains("NetflixApplication")) &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() }
        ) {
            fallback = cls.type
        }
    }
    val chosen = fallback ?: throw PatchException("Netflix TV X0R: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen).methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() }
}

/** Zero-scratch synthetic bootstrap safe for 0-local Application.onCreate(). */
private fun resolveNetflixTvBootstrap(): MutableMethod {
    val onCreate = resolveNetflixTvAppOnCreate()
    val mut = mutableClassDefBy(onCreate.definingClass)
    mut.methods.firstOrNull { it.name == "zaxor_bootstrap" }?.let { return it }
    val boot = ImmutableMethod(
        mut.type,
        "zaxor_bootstrap",
        listOf(ImmutableMethodParameter("Landroid/app/Application;", null, null)),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V
                return-void
            """.trimIndent(),
        )
    }
    mut.methods.add(boot)
    onCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, ${mut.type}->zaxor_bootstrap(Landroid/app/Application;)V",
    )
    return mut.methods.first { it.name == "zaxor_bootstrap" }
}

private fun markNetflixTvFeatureApplied(featureId: String) {
    val boot = resolveNetflixTvBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// 1. Settings Hub
@Suppress("unused")
val netflixTvSettingsMenuPatch = patch(
    name = "Netflix TV X0R Settings Hub",
    description = "Embeds the D-pad friendly Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, OLED TV Night Dimmer & Sleep Timer) with zaxor-netflixtv://settings deep link. Widevine DRM & CertCheck remain untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NETFLIX_TV)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveNetflixTvBootstrap()
        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-netflixtv", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Minimize Network Telemetry & AD_ID
@Suppress("unused")
val netflixTvMinimizeTelemetryPatch = patch(
    name = "Minimize network telemetry & AD_ID",
    description = "Removes AD_ID and AdServices tracking permissions, disables AppMeasurement services, and configures Firebase/GAID opt-out metadata without altering DRM or playback verification.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NETFLIX_TV)
    category(CATEGORY_PRIVACY)
    dependsOn(netflixTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixTvFeatureApplied(NetflixTvFeatureId.MINIMIZE_TELEMETRY)
        val dropPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
        )
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") in dropPerms) drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }

            for (tag in listOf("receiver", "service")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as Element
                    if (el.getAttribute("android:name").contains("AppMeasurement")) {
                        el.setAttribute("android:enabled", "false")
                    }
                }
            }

            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                val appEl = apps.item(0) as Element
                val overrides = mapOf(
                    "firebase_analytics_collection_enabled" to "false",
                    "firebase_analytics_collection_deactivated" to "true",
                    "google_analytics_adid_collection_enabled" to "false",
                    "google_analytics_ssaid_collection_enabled" to "false",
                )
                for ((k, v) in overrides) {
                    var found = false
                    val metas = appEl.getElementsByTagName("meta-data")
                    for (j in 0 until metas.length) {
                        val el = metas.item(j) as Element
                        if (el.getAttribute("android:name") == k) {
                            el.setAttribute("android:value", v)
                            found = true
                        }
                    }
                    if (!found) {
                        appEl.appendChild(doc.createElement("meta-data").apply {
                            setAttribute("android:name", k)
                            setAttribute("android:value", v)
                        })
                    }
                }
            }
        }
    }
}

// 3–5. OLED Night Dimmer, Keep Awake, Sleep Timer
@Suppress("unused")
val netflixTvOledNightDimmerPatch = patch(
    name = "OLED TV Night Dimmer",
    description = "Adds an adjustable warm ambient screen dimmer (0–65%) inside the Netflix TV X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NETFLIX_TV)
    category(CATEGORY_UI)
    dependsOn(netflixTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markNetflixTvFeatureApplied(NetflixTvFeatureId.OLED_NIGHT_DIMMER) }
}

@Suppress("unused")
val netflixTvKeepScreenAwakePatch = patch(
    name = "Keep TV screen awake",
    description = "Prevents premature Android TV screensaver activation while browsing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NETFLIX_TV)
    category(CATEGORY_UI)
    dependsOn(netflixTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markNetflixTvFeatureApplied(NetflixTvFeatureId.KEEP_SCREEN_AWAKE) }
}

@Suppress("unused")
val netflixTvSleepTimerPatch = patch(
    name = "Sleep timer (Auto-standby)",
    description = "Adds a 15 / 30 / 60 / 120-minute auto-standby sleep timer inside the Netflix TV X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NETFLIX_TV)
    category(CATEGORY_UI)
    dependsOn(netflixTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markNetflixTvFeatureApplied(NetflixTvFeatureId.SLEEP_TIMER) }
}

// 7. Custom App Name
@Suppress("unused")
val netflixTvCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of Netflix (Android TV).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NETFLIX_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(netflixTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "Netflix TV X0R",
        title = "Custom app name",
        description = "Launcher display name (default: Netflix TV X0R).",
    )

    execute {
        markNetflixTvFeatureApplied(NetflixTvFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Netflix TV X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 8. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val netflixTvChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs Netflix TV X0R alongside official Netflix Android TV by rewriting package name, authorities, and custom permissions (zero signature borrowing).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NETFLIX_TV)
    category(CATEGORY_SYSTEM)
    dependsOn(netflixTvSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.netflix.ninja.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.netflix.ninja.x0r).",
    )

    execute {
        markNetflixTvFeatureApplied(NetflixTvFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.netflix.ninja.x0r"
        if (!NFTV_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val origPkg = manifest.getAttribute("package")
            if (origPkg.isNullOrEmpty() || origPkg == target) return@use
            manifest.setAttribute("package", target)
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val list = doc.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as Element
                    val n = el.getAttribute("android:name")
                    if (n.startsWith(".")) el.setAttribute("android:name", origPkg + n)
                    val ta = el.getAttribute("android:targetActivity")
                    if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                }
            }
            val suffix = target.substringAfterLast('.')
            fun rewriteAttrs(el: Element) {
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i) as Attr
                    val name = attr.name
                    val value = attr.value
                    if (name == "android:authorities") {
                        attr.value = value.split(";").joinToString(";") { part ->
                            when {
                                part.contains(origPkg) -> part.replace(origPkg, target)
                                !part.endsWith(".$suffix") -> "$part.$suffix"
                                else -> part
                            }
                        }
                    } else if ((name == "android:name" || name == "android:permission" || name == "android:readPermission" || name == "android:writePermission") &&
                        (value.startsWith("$origPkg.permission.") || value.startsWith("$origPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
                    ) {
                        attr.value = value.replaceFirst(origPkg, target)
                    }
                }
                val children = el.childNodes
                for (i in 0 until children.length) {
                    val c = children.item(i)
                    if (c is Element) rewriteAttrs(c)
                }
            }
            rewriteAttrs(manifest)
        }
    }
}
