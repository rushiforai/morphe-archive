// patches/src/main/kotlin/app/zaxor/patches/whatsapp/system/WhatsAppSystemPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / WhatsApp Display, MicroG, Local Backup & Cloning patches (11 patches)

package app.zaxor.patches.whatsapp.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.whatsapp.settings.whatsappSettingsMenuPatch
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.CATEGORY_SYSTEM
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.COMPATIBILITY_WHATSAPP
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.HOME_ACTIVITY_NAME
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.PACKAGE_NAME
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.WINDOW_CONTROLLER_CLASS
import app.zaxor.patches.whatsapp.shared.WhatsAppFeatureId
import app.zaxor.patches.whatsapp.shared.findWaClassesByString
import app.zaxor.patches.whatsapp.shared.hookWaEarlyReturnBool
import app.zaxor.patches.whatsapp.shared.hookWaEarlyReturnIntZero
import app.zaxor.patches.whatsapp.shared.markWhatsAppFeatureApplied
import app.zaxor.patches.whatsapp.shared.waLocalRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

// ---- Appearance & Display (4) ----

@Suppress("unused")
val whatsappAmoledThemePatch = patch(
    name = "Pure AMOLED black surface",
    description = "Forces pure #000000 status bar, navigation bar, and window background when dark mode is active.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)
    execute { markWhatsAppFeatureApplied(WhatsAppFeatureId.AMOLED_THEME) }
}

@Suppress("unused")
val whatsappScreenComfortDimmerPatch = patch(
    name = "OLED screen comfort dimmer",
    description = "Adds an adjustable warm amber or neutral night dimmer overlay (0–65%) across WhatsApp chats.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)
    execute { markWhatsAppFeatureApplied(WhatsAppFeatureId.SCREEN_COMFORT_DIMMER) }
}

@Suppress("unused")
val whatsappHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate mode across WhatsApp windows.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)
    execute { markWhatsAppFeatureApplied(WhatsAppFeatureId.HIGH_REFRESH_RATE) }
}

@Suppress("unused")
val whatsappKeepScreenOnPatch = patch(
    name = "Keep screen awake",
    description = "Opt-in FLAG_KEEP_SCREEN_ON toggle preventing display sleep during long chat sessions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)
    execute { markWhatsAppFeatureApplied(WhatsAppFeatureId.KEEP_SCREEN_ON) }
}

// ---- System, Compatibility & Cloning (7) ----

@Suppress("unused")
val whatsappMicrogCompatPatch = patch(
    name = "MicroG compatibility",
    description = "Live-toggleable MicroG friendliness treating Google Play Services availability checks as SUCCESS (GPL-3.0 credit: mich111discord/MightyMichs-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.MICROG_COMPATIBILITY)
        val anchors = listOf("GoogleApiAvailability", "isGooglePlayServicesAvailable", "GooglePlayServicesUtil")
        val seen = mutableSetOf<String>()
        for (anchor in anchors) {
            for (def in findWaClassesByString(anchor)) {
                if (AccessFlags.INTERFACE.isSet(def.accessFlags) || !seen.add(def.type)) continue
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Ljava") || t.startsWith("Lkotlin")) continue
                val mut = mutableClassDefBy(t)
                for (m in mut.methods) {
                    if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                    if (m.parameterTypes.size > 2 || m.waLocalRegisterCount() < 1) continue
                    val nl = m.name.lowercase()
                    if ((m.name == "isGooglePlayServicesAvailable" || nl.contains("playservicesavailable")) && m.returnType == "I") {
                        hookWaEarlyReturnIntZero(m, "isMicrogCompatActive")
                    } else if (m.name == "isUserResolvableError" && m.returnType == "Z") {
                        hookWaEarlyReturnBool(m, "isMicrogCompatActive", false)
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val whatsappEnableLocalBackupPatch = patch(
    name = "Enable local backup friendliness",
    description = "Sets android:allowBackup=true, fullBackupOnly=false, and relaxes client-side local backup gates for offline/degoogled backups (GPL-3.0 credit: mich111discord/MightyMichs-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.ENABLE_LOCAL_BACKUP)
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:allowBackup", "true")
            if (app.hasAttribute("android:fullBackupOnly")) {
                app.setAttribute("android:fullBackupOnly", "false")
            }
        }
    }
}

@Suppress("unused")
val whatsappDoubleBackExitPatch = patch(
    name = "Double-back to exit",
    description = "Requires pressing Back twice within 2 seconds on HomeActivity to prevent accidental app exits.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.DOUBLE_BACK_EXIT)
        val homeDesc = "L${HOME_ACTIVITY_NAME.replace('.', '/')};"
        classDefByOrNull(homeDesc)?.let { def ->
            val mut = mutableClassDefBy(def.type)
            mut.methods.firstOrNull {
                it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.waLocalRegisterCount() >= 1
            }?.let { m ->
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $WINDOW_CONTROLLER_CLASS->shouldInterceptHomeBackPress(Landroid/app/Activity;)Z
                        move-result v0
                        if-eqz v0, :wa_back_continue
                        return-void
                    """.trimIndent(),
                    ExternalLabel("wa_back_continue", orig),
                )
            }
        }
    }
}

@Suppress("unused")
val whatsappFloatingSettingsPillPatch = patch(
    name = "Floating X0R settings pill",
    description = "Displays a draggable in-window X0R quick-access pill on HomeActivity (zero overlay permission).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)
    execute { markWhatsAppFeatureApplied(WhatsAppFeatureId.FLOATING_SETTINGS_PILL) }
}

@Suppress("unused")
val whatsappCrashHandlerLogsPatch = patch(
    name = "Crash handler and Safe Mode",
    description = "Captures redacted uncaught exceptions locally and engages Safe Mode after repeated crashes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)
    execute { markWhatsAppFeatureApplied(WhatsAppFeatureId.CRASH_HANDLER_LOGS) }
}

private val waCustomAppNameOption = stringOption(
    key = "appName",
    default = "WhatsApp X0R",
    title = "Custom app name",
    description = "Custom display label shown in the Android launcher.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

@Suppress("unused")
val whatsappCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Renames WhatsApp's launcher label (e.g. WhatsApp X0R).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)
    waCustomAppNameOption()

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.CUSTOM_APP_NAME)
        val label = waCustomAppNameOption.value?.trim().takeIf { !it.isNullOrEmpty() } ?: "WhatsApp X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("WhatsApp: AndroidManifest.xml missing <application>.")
            app.setAttribute("android:label", label)
        }
    }
}

private val waClonePackageOption = stringOption(
    key = "packageName",
    default = "com.whatsapp.x0r",
    title = "Clone package name",
    description = "Unique Android package name for side-by-side installation next to stock WhatsApp.",
    required = true,
) { pkg -> !pkg.isNullOrBlank() && pkg != PACKAGE_NAME && Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$").matches(pkg) }

@Suppress("unused")
val whatsappChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Renames WhatsApp's package, ContentProvider authorities, custom permissions, and relative components for side-by-side installation.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_SYSTEM)
    dependsOn(whatsappSettingsMenuPatch)
    waClonePackageOption()

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.CHANGE_PACKAGE_NAME)
        val newPkg = waClonePackageOption.value?.trim() ?: "com.whatsapp.x0r"
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("package", newPkg)

            val providers = doc.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val p = providers.item(i) as? Element ?: continue
                val auth = p.getAttribute("android:authorities")
                if (auth.contains(PACKAGE_NAME)) p.setAttribute("android:authorities", auth.replace(PACKAGE_NAME, newPkg))
            }

            for (tag in listOf("permission", "permission-group", "permission-tree", "uses-permission")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("android:name")
                    if (name.startsWith(PACKAGE_NAME)) el.setAttribute("android:name", name.replaceFirst(PACKAGE_NAME, newPkg))
                }
            }

            for (tag in listOf("activity", "activity-alias", "service", "receiver", "provider")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("android:name")
                    if (name.startsWith(".")) el.setAttribute("android:name", PACKAGE_NAME + name)
                    if (el.hasAttribute("android:targetActivity")) {
                        val t = el.getAttribute("android:targetActivity")
                        if (t.startsWith(".")) el.setAttribute("android:targetActivity", PACKAGE_NAME + t)
                    }
                    val proc = el.getAttribute("android:process")
                    if (proc.startsWith(PACKAGE_NAME)) el.setAttribute("android:process", proc.replaceFirst(PACKAGE_NAME, newPkg))
                    val perm = el.getAttribute("android:permission")
                    if (perm.startsWith(PACKAGE_NAME)) el.setAttribute("android:permission", perm.replaceFirst(PACKAGE_NAME, newPkg))
                }
            }
        }
    }
}
