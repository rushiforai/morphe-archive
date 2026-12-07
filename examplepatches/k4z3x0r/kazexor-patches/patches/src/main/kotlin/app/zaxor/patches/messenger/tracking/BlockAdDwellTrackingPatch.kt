// patches/src/main/kotlin/app/zaxor/patches/messenger/tracking/BlockAdDwellTrackingPatch.kt
// Kotlin / Morphe Patcher 2.7 / Split Ad Events (inbox2_vr + click entry) & Fine-Grained Dwell Tracking blockers

package app.zaxor.patches.messenger.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.branchTarget
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectRuntimeGuard
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val INBOX_IMPRESSION_TRACKER = "InboxCustomizedImpressionTracker"
private const val INBOX_VISIBILITY_EVENT = "inbox2_vr"
private const val DWELL_EVENT = "fb_ads_fine_grained_dwell"
private const val DWELL_TIMESTAMPS = "fine_grained_dwell_timestamps"

@Suppress("unused")
val stopAdEventsPatch = bytecodePatch(
    name = "Stop ad impression & click events",
    description = "Stops inbox visibility impression events (inbox2_vr) and click-to-message ad entry reporting. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.STOP_AD_EVENTS)
        val adEntryTargets = mutableListOf<Pair<String, String>>()
        val inboxVisTargets = mutableListOf<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V") continue
                val params = m.parameterTypes.map { it.toString() }
                val strs = m.stringConstants()

                if (AccessFlags.STATIC.isSet(m.accessFlags) && params.size == 6 &&
                    params[1] == FB_USER_SESSION && params.drop(2).all { it == "Ljava/lang/String;" } &&
                    "ad_id" in strs && ("page_id" in strs || "ad_impression_client_token" in strs) &&
                    m.localRegisterCount() >= 1
                ) {
                    adEntryTargets.add(cls.type to m.hookId())
                }

                if (!AccessFlags.STATIC.isSet(m.accessFlags) && params.size == 2 && params[1] == "Z" &&
                    INBOX_VISIBILITY_EVENT in strs && INBOX_IMPRESSION_TRACKER in strs
                ) {
                    inboxVisTargets.add(cls.type to m.hookId())
                }
            }
        }

        var hooked = 0
        for ((clsType, methodId) in adEntryTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.injectRuntimeGuard("shouldBlockAdEvents", "return-void")
            hooked++
        }

        for ((clsType, methodId) in inboxVisTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val nameIdx = code.indices.singleOrNull {
                ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == INBOX_VISIBILITY_EVENT
            } ?: continue
            val create = code.getOrNull(nameIdx + 1) ?: continue
            if (create.opcode != Opcode.NEW_INSTANCE) continue
            val eventReg = (create as OneRegisterInstruction).registerA
            val eventType = ((create as ReferenceInstruction).reference as TypeReference).type
            val submitIdx = (nameIdx + 3 until code.size).firstOrNull { i ->
                val call = code[i] as? FiveRegisterInstruction ?: return@firstOrNull false
                val ref = (call as ReferenceInstruction).reference as? MethodReference ?: return@firstOrNull false
                call.opcode == Opcode.INVOKE_VIRTUAL && ref.returnType == "V" &&
                    ref.parameterTypes.map { it.toString() } == listOf(eventType) &&
                    call.registerCount == 2 && call.registerD == eventReg
            } ?: continue
            if (eventReg <= 15 && submitIdx + 1 < code.size && (nameIdx + 1..submitIdx).none { it in m.jumpTargets() }) {
                m.addInstructionsWithLabels(
                    nameIdx + 1,
                    """
                        invoke-static {}, $RUNTIME_CLASS->shouldBlockAdEvents()Z
                        move-result v$eventReg
                        if-nez v$eventReg, :skip_inbox_vr
                    """.trimIndent(),
                    ExternalLabel("skip_inbox_vr", m.getInstruction(submitIdx + 1)),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger stopAdEvents: Could not match ad impression or click entry hooks")
        }
    }
}

@Suppress("unused")
val stopDwellTrackingPatch = bytecodePatch(
    name = "Stop attention dwell tracking",
    description = "Stops Messenger from logging fine-grained attention dwell timestamps (fb_ads_fine_grained_dwell). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.STOP_DWELL_TRACKING)
        val dwellTargets = mutableListOf<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V") continue
                val params = m.parameterTypes.map { it.toString() }
                val strs = m.stringConstants()
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    params == listOf(cls.type, "Ljava/lang/String;", "J") &&
                    DWELL_EVENT in strs && DWELL_TIMESTAMPS in strs
                ) {
                    dwellTargets.add(cls.type to m.hookId())
                }
            }
        }

        var hooked = 0
        for ((clsType, methodId) in dwellTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val targets = m.jumpTargets()
            val namedIdx = code.indices.singleOrNull {
                ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == DWELL_EVENT
            } ?: continue
            val tsIdx = code.indices.singleOrNull {
                ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == DWELL_TIMESTAMPS
            } ?: continue
            val gateIdx = (namedIdx + 1 until tsIdx).firstOrNull { i ->
                code[i].opcode == Opcode.MOVE_RESULT && i + 1 < code.size &&
                    ((code[i - 1] as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == "Z" &&
                    code[i + 1].opcode == Opcode.IF_EQZ &&
                    (code[i + 1] as OneRegisterInstruction).registerA == (code[i] as OneRegisterInstruction).registerA &&
                    i !in targets && (i + 1) !in targets &&
                    code.branchTarget(i + 1) > tsIdx
            } ?: continue
            val ansReg = (code[gateIdx] as OneRegisterInstruction).registerA
            m.addInstructions(
                gateIdx + 1,
                """
                    invoke-static/range {v$ansReg .. v$ansReg}, $RUNTIME_CLASS->dwellLogged(Z)Z
                    move-result v$ansReg
                """.trimIndent(),
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Messenger stopDwellTracking: Could not match dwell tracking hook")
        }
    }
}
