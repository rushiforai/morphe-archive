// patches/src/main/kotlin/app/zaxor/patches/whatsapp/media/WhatsAppMediaAndUiPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / WhatsApp Media, Meta AI, Software Expired & Vault patches (5 patches)

package app.zaxor.patches.whatsapp.media

import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.whatsapp.settings.whatsappSettingsMenuPatch
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.CATEGORY_MEDIA_UI
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.COMPATIBILITY_WHATSAPP
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.EXTENSION_PREFIX
import app.zaxor.patches.whatsapp.shared.WhatsAppFeatureId
import app.zaxor.patches.whatsapp.shared.findWaClassesByString
import app.zaxor.patches.whatsapp.shared.hookWaEarlyReturnBool
import app.zaxor.patches.whatsapp.shared.hookWaEarlyReturnVoid
import app.zaxor.patches.whatsapp.shared.markWhatsAppFeatureApplied
import app.zaxor.patches.whatsapp.shared.waContainsString
import app.zaxor.patches.whatsapp.shared.waLocalRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags

// 1. Remove Meta AI Entry Points (live-toggleable)
@Suppress("unused")
val whatsappRemoveMetaAiPatch = patch(
    name = "Remove Meta AI entry points",
    description = "Live-toggleable suppression of Meta AI FAB/pill entry points and bonsai_meta_ai show-gates without deleting existing Meta AI chats (GPL-3.0 credit: mich111discord/MightyMichs-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_MEDIA_UI)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.REMOVE_META_AI)
        val anchors = listOf(
            "bonsai_meta_ai_button_setting_enabled",
            "Ask Meta AI",
            "meta_ai",
            "Meta AI",
        )
        val seen = mutableSetOf<String>()
        for (anchor in anchors) {
            for (def in findWaClassesByString(anchor)) {
                if (AccessFlags.INTERFACE.isSet(def.accessFlags)) continue
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Landroidx") || t.startsWith("Ljava") || t.startsWith("Lkotlin") || t.startsWith("Lcom/google")) continue
                if (!seen.add(t)) continue
                val mut = mutableClassDefBy(t)
                var local = 0
                for (m in mut.methods) {
                    if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                    val impl = m.implementation ?: continue
                    val count = impl.instructions.count()
                    if (m.returnType == "Z" && m.parameterTypes.isEmpty() && count in 1..50 && m.waLocalRegisterCount() >= 1) {
                        val nl = m.name.lowercase()
                        if (nl.contains("meta") || nl.contains("bonsai") || nl.contains("ai") || nl.startsWith("is") || nl.startsWith("should")) {
                            hookWaEarlyReturnBool(m, "isRemoveMetaAiActive", false)
                            local++
                            if (local >= 6) break
                        }
                    }
                }
            }
        }
    }
}

// 2. HD Media Upload Quality (live-toggleable)
@Suppress("unused")
val whatsappHdMediaQualityPatch = patch(
    name = "HD media quality",
    description = "Live-toggleable preference for high-definition outgoing photo and video processing via ProcessVideoQuality anchor (GPL-3.0 credit: BOPBOP-glitch/WhatsApp-share).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_MEDIA_UI)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.HD_MEDIA_QUALITY)
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val target = cls.methods.firstOrNull { m ->
                m.returnType == "Z" && m.waContainsString("ProcessVideoQuality(videoLimitMb=")
            } ?: return@classDefForEach
            val mut = mutableClassDefBy(cls.type).methods.single {
                it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == "Z"
            }
            if (mut.waLocalRegisterCount() >= 1) {
                hookWaEarlyReturnBool(mut, "isHdMediaQualityActive", true)
            }
        }
    }
}

// 3. Suppress Software Expired / Force-Upgrade Dialog (live-toggleable)
@Suppress("unused")
val whatsappSuppressSoftwareExpiredPatch = patch(
    name = "Suppress software expired dialog",
    description = "Live-toggleable suppression of client-side software-expired and force-upgrade nags (GPL-3.0 credit: mich111discord/MightyMichs-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_MEDIA_UI)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.SUPPRESS_SOFTWARE_EXPIRED)
        val markers = listOf(
            "software_expired",
            "SoftwareExpiredDialog",
            "CustomForceUpgradeDialog",
            "software/expiration/suppress/24h",
        )
        val falseNames = setOf(
            "isSoftwareExpired", "isExpired", "isClientExpired", "isForceUpgrade",
            "isForceUpdate", "shouldForceUpgrade", "mustUpgrade", "isSoftExpired", "isHardExpired",
        )
        val seen = mutableSetOf<String>()
        for (marker in markers) {
            for (def in findWaClassesByString(marker)) {
                if (AccessFlags.INTERFACE.isSet(def.accessFlags)) continue
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Landroidx") || t.startsWith("Ljava") || t.startsWith("Lkotlin") || t.startsWith("Lcom/google")) continue
                val mut = mutableClassDefBy(t)
                for (m in mut.methods) {
                    if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                    if (m.parameterTypes.size > 1 || m.waLocalRegisterCount() < 1) continue
                    val key = "${mut.type}->${m.name}${m.parameterTypes}${m.returnType}"
                    if (!seen.add(key)) continue
                    val nl = m.name.lowercase()
                    if (m.returnType == "Z" && (m.name in falseNames || nl.contains("softwareexpired") || nl.contains("forceupgrade"))) {
                        hookWaEarlyReturnBool(m, "isSuppressSoftwareExpiredActive", false)
                    } else if (m.returnType == "V" && m.parameterTypes.isEmpty() && nl.startsWith("show") && (nl.contains("expired") || nl.contains("upgrade"))) {
                        hookWaEarlyReturnVoid(m, "isSuppressSoftwareExpiredActive")
                    }
                }
            }
        }
    }
}

// 4. Quick Reply Templates (offline vault inside Aurora Hub)
@Suppress("unused")
val whatsappQuickReplyTemplatesPatch = patch(
    name = "Quick reply templates",
    description = "Enables the 100% offline Quick Reply Templates studio inside the WhatsApp X0R Aurora Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_MEDIA_UI)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.QUICK_REPLY_TEMPLATES)
    }
}

// 5. Private Contact Notes Vault (offline vault inside Aurora Hub)
@Suppress("unused")
val whatsappContactNotesVaultPatch = patch(
    name = "Private contact notes vault",
    description = "Enables the 100% offline Private Contact Notes Vault inside the WhatsApp X0R Aurora Hub (zero cloud sync).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_MEDIA_UI)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.CONTACT_NOTES_VAULT)
    }
}
