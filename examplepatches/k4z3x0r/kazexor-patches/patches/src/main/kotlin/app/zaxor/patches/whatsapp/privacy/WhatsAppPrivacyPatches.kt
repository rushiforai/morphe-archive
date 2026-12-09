// patches/src/main/kotlin/app/zaxor/patches/whatsapp/privacy/WhatsAppPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / WhatsApp Privacy & Stealth patches (7 live-toggleable patches)

package app.zaxor.patches.whatsapp.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.whatsapp.settings.whatsappSettingsMenuPatch
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.CATEGORY_PRIVACY
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.COMPATIBILITY_WHATSAPP
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.EXTENSION_PREFIX
import app.zaxor.patches.whatsapp.shared.WhatsAppConstants.HOOKS_CLASS
import app.zaxor.patches.whatsapp.shared.WhatsAppFeatureId
import app.zaxor.patches.whatsapp.shared.findWaClassesByString
import app.zaxor.patches.whatsapp.shared.hookWaEarlyReturnVoid
import app.zaxor.patches.whatsapp.shared.isWaAssignable
import app.zaxor.patches.whatsapp.shared.markWhatsAppFeatureApplied
import app.zaxor.patches.whatsapp.shared.waContainsString
import app.zaxor.patches.whatsapp.shared.waFieldRef
import app.zaxor.patches.whatsapp.shared.waLocalRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val READ_RECEIPTS_ANCHOR = "ReadReceipts/sendReceiptForIncomingMessage ignoring key="
private const val SEND_READ_RECEIPT_JOB = "Lcom/whatsapp/messaging/receipts/jobqueue/job/SendReadReceiptJob;"
private const val REVOKE_STORE_ANCHOR = "msgstore/revoke: Failed to re-insert revoked message:"
private const val FALCO_LOGGER = "Lcom/whatsapp/infra/analytics/WAFalcoLoggerImpl;"

// 1. Hide Read Receipts (Blue Ticks) — live runtime toggle on both single-message & SendReadReceiptJob paths!
@Suppress("unused")
val whatsappHideReadReceiptsPatch = patch(
    name = "Hide read receipts (Blue ticks)",
    description = "Live-toggleable suppression of outgoing read receipts (blue ticks) while keeping local chat read state intact (GPL-3.0 credit: mich111discord/MightyMichs-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_PRIVACY)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.HIDE_READ_RECEIPTS)
        var hooked = 0

        // (a) Hook SendReadReceiptJob execution method(s) (0-arg void job runner, e.g. onRun / A0B)
        classDefByOrNull(SEND_READ_RECEIPT_JOB)?.let { jobDef ->
            val mutJob = mutableClassDefBy(jobDef.type)
            for (m in mutJob.methods) {
                if (m.name == "<init>" || m.name == "<clinit>") continue
                if (m.returnType == "V" && m.parameterTypes.isEmpty() && m.waLocalRegisterCount() >= 1 &&
                    (m.implementation?.instructions?.count() ?: 0) >= 8
                ) {
                    hookWaEarlyReturnVoid(m, "isHideReadReceiptsActive")
                    hooked++
                }
            }
        }

        // (b) Hook ReadReceipts single-message send helper(Message, ReadReceipts)V
        for (def in findWaClassesByString(READ_RECEIPTS_ANCHOR)) {
            val mut = mutableClassDefBy(def.type)
            for (m in mut.methods) {
                if (m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Message;", mut.type) &&
                    m.waLocalRegisterCount() >= 1
                ) {
                    hookWaEarlyReturnVoid(m, "isHideReadReceiptsActive")
                    hooked++
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("WhatsApp: Could not locate ReadReceipts send methods.")
        }
    }
}

// 2. Hide Typing Indicator — live runtime toggle on HandleMeComposing/sendComposing
@Suppress("unused")
val whatsappHideTypingIndicatorPatch = patch(
    name = "Hide typing indicator",
    description = "Live-toggleable suppression of outgoing 'typing...' presence broadcasts (GPL-3.0 credit: BOPBOP-glitch/WhatsApp-share, mich111discord/MightyMichs-Patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_PRIVACY)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.HIDE_TYPING_INDICATOR)
        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val target = cls.methods.firstOrNull { m ->
                m.returnType == "V" && m.waContainsString("HandleMeComposing/sendComposing; toJid=")
            } ?: return@classDefForEach
            val mut = mutableClassDefBy(cls.type).methods.single {
                it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == "V"
            }
            if (mut.waLocalRegisterCount() >= 1) {
                hookWaEarlyReturnVoid(mut, "isHideTypingActive")
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("WhatsApp: Could not locate HandleMeComposing/sendComposing method.")
        }
    }
}

// 3. Freeze Last Seen / Online Status — live runtime toggle on presencestatemanager/setAvailable
@Suppress("unused")
val whatsappFreezeLastSeenPatch = patch(
    name = "Freeze last seen",
    description = "Opt-in live-toggleable freeze of online/available presence updates (GPL-3.0 credit: BOPBOP-glitch/WhatsApp-share).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_PRIVACY)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.FREEZE_LAST_SEEN)
        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val target = cls.methods.firstOrNull { m ->
                m.returnType == "V" && m.waContainsString("presencestatemanager/setAvailable/new-state: ")
            } ?: return@classDefForEach
            val mut = mutableClassDefBy(cls.type).methods.single {
                it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == "V"
            }
            if (mut.waLocalRegisterCount() >= 1) {
                hookWaEarlyReturnVoid(mut, "isFreezeLastSeenActive")
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("WhatsApp: Could not locate presencestatemanager/setAvailable method.")
        }
    }
}

// 4. Keep Deleted Messages (Anti-Revoke) — live runtime toggle returning exact no-update ack result!
@Suppress("unused")
val whatsappKeepDeletedMessagesPatch = patch(
    name = "Keep deleted messages (Anti-Revoke)",
    description = "Live-toggleable Anti-Revoke that keeps 'Deleted for everyone' messages visible locally by cleanly returning WhatsApp's no-update ack object (GPL-3.0 credit: mich111discord/MightyMichs-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_PRIVACY)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.KEEP_DELETED_MESSAGES)

        val storeClasses = findWaClassesByString(REVOKE_STORE_ANCHOR)
            .filterNot { AccessFlags.INTERFACE.isSet(it.accessFlags) }
        if (storeClasses.isEmpty()) {
            throw PatchException("WhatsApp: Could not locate revoke store class ($REVOKE_STORE_ANCHOR).")
        }

        val candidates = storeClasses.flatMap { clazz ->
            clazz.methods.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    !AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                    !AccessFlags.NATIVE.isSet(m.accessFlags) &&
                    m.name != "<init>" && m.name != "<clinit>" &&
                    m.implementation != null &&
                    m.parameterTypes.size in 4..5 &&
                    m.parameterTypes.firstOrNull()?.toString() == clazz.type &&
                    m.parameterTypes.getOrNull(2)?.toString() == "I" &&
                    m.parameterTypes.getOrNull(3)?.toString() == "Z"
            }.map { clazz to it }
        }
        val (storeClass, applyMethod) = candidates.singleOrNull()
            ?: throw PatchException("WhatsApp: Expected 1 revoke apply method, found ${candidates.size}.")

        val resultType = applyMethod.returnType
        val resultClass = classDefByOrNull(resultType)
            ?: throw PatchException("WhatsApp: Revoke result class $resultType not found.")
        val resultFields = resultClass.instanceFields.toList()
        val ackFieldDef = resultFields.singleOrNull { it.type != "Z" }
            ?: throw PatchException("WhatsApp: Unexpected revoke result fields in $resultType.")
        val ackType = ackFieldDef.type

        val ctor = resultClass.directMethods.firstOrNull { m ->
            m.name == "<init>" && m.parameterTypes.map(CharSequence::toString) == listOf(ackType, "Z")
        } ?: throw PatchException("WhatsApp: Result class $resultType missing <init>($ackType, Z)V.")

        val ackField = applyMethod.implementation!!.instructions.asSequence()
            .filter { it.opcode == Opcode.SGET_OBJECT }
            .mapNotNull { it.waFieldRef() }
            .firstOrNull { isWaAssignable(it.type, ackType) }
            ?: throw PatchException("WhatsApp: Could not locate $ackType singleton in revoke apply method.")

        val mutableMethod = mutableClassDefBy(storeClass.type).methods.single { m ->
            m.name == applyMethod.name &&
                m.parameterTypes.map(CharSequence::toString) == applyMethod.parameterTypes.map(CharSequence::toString)
        }
        if (mutableMethod.waLocalRegisterCount() < 3) {
            throw PatchException("WhatsApp: Revoke apply method needs >= 3 local registers.")
        }

        val ackFieldRef = "${ackField.definingClass}->${ackField.name}:${ackField.type}"
        val ctorRef = "${ctor.definingClass}-><init>(${ctor.parameterTypes.joinToString("")})V"
        val orig = mutableMethod.getInstruction(0)

        mutableMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->isKeepDeletedMessagesActive()Z
                move-result v0
                if-eqz v0, :wa_revoke_continue
                sget-object v0, $ackFieldRef
                const/4 v1, 0x0
                new-instance v2, $resultType
                invoke-direct { v2, v0, v1 }, $ctorRef
                return-object v2
            """.trimIndent(),
            ExternalLabel("wa_revoke_continue", orig),
        )
    }
}

// 5. Block Falco Usage Telemetry — live runtime toggle on WAFalcoLoggerImpl
@Suppress("unused")
val whatsappBlockFalcoTelemetryPatch = patch(
    name = "Block Falco usage telemetry",
    description = "Live-toggleable block on WAFalcoLoggerImpl analytics logging and uploads while leaving core registration intact (GPL-3.0 credit: mich111discord/MightyMichs-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_PRIVACY)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.BLOCK_FALCO_TELEMETRY)
        val cls = classDefByOrNull(FALCO_LOGGER)
            ?: throw PatchException("WhatsApp: $FALCO_LOGGER not found.")
        val mut = mutableClassDefBy(cls.type)
        var hits = 0
        for (m in mut.methods) {
            if (m.returnType != "V") continue
            if (m.name in setOf("logFalcoEvent", "triggerUpload", "bumpHealthCounter") && m.waLocalRegisterCount() >= 1) {
                hookWaEarlyReturnVoid(m, "isBlockFalcoTelemetryActive")
                hits++
            }
        }
        if (hits == 0) {
            throw PatchException("WhatsApp: No Falco send methods found in $FALCO_LOGGER.")
        }
    }
}

// 6. Sanitize Shared Links (runtime utility + Aurora Hub toggle)
@Suppress("unused")
val whatsappSanitizeSharingLinksPatch = patch(
    name = "Sanitize shared links",
    description = "Strips utm_*, fbclid, igshid, gclid, and referral parameters from shared URLs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_PRIVACY)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.SANITIZE_SHARING_LINKS)
    }
}

// 7. Privacy Recents Shield (FLAG_SECURE, opt-in)
@Suppress("unused")
val whatsappPrivacyRecentsShieldPatch = patch(
    name = "Privacy Recents shield (FLAG_SECURE)",
    description = "Opt-in FLAG_SECURE protection hiding WhatsApp screens in Android Recents and blocking screenshots.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WHATSAPP)
    category(CATEGORY_PRIVACY)
    dependsOn(whatsappSettingsMenuPatch)

    execute {
        markWhatsAppFeatureApplied(WhatsAppFeatureId.PRIVACY_RECENTS_SHIELD)
    }
}
