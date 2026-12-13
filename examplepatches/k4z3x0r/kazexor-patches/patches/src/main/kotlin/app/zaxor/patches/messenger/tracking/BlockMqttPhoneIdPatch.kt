/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/tracking/BlockMqttPhoneIdPatch.kt
// Kotlin / Morphe Patcher 2.7 / Split MQTT telemetry topic blocker & Meta PhoneID cross-app sync blocker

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
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.branchTarget
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val HEALTH_STATS_TOPIC = "/mqtt_health_stats"
private const val PUBLISH_FAILED = "exception/publish"
private const val NOT_CONNECTED = "not_connected"
private const val KEEPALIVE_FAILED = "exception/send_keepalive"
private const val PHONE_ID_PROVIDER = ".provider.phoneid"
private const val GET_PHONE_ID = "com.facebook.GET_PHONE_ID"
private val PUBLISH_TAIL = listOf("Ljava/lang/Integer;", "Ljava/lang/String;", "Ljava/lang/String;", "[B", "I", "J")

@Suppress("unused")
val stopMqttTelemetryPatch = bytecodePatch(
    name = "Stop MQTT telemetry",
    description = "Drops MQTT telemetry topics (/mqtt_health_stats, /fbns_exp_logging, /t_rtc_log) and switches health keepalives to plain pings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.STOP_MQTT_TELEMETRY)
        var mqttPublish: Pair<String, String>? = null
        var mqttKeepalive: Pair<String, String>? = null

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null) continue
                val params = m.parameterTypes.map { it.toString() }
                val strs = m.stringConstants()

                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType.startsWith("L") &&
                    params.size == 8 && params.take(2).all { it.startsWith("L") } && params.drop(2) == PUBLISH_TAIL &&
                    PUBLISH_FAILED in strs && NOT_CONNECTED in strs && HEALTH_STATS_TOPIC in strs
                ) {
                    mqttPublish = cls.type to m.hookId()
                }
                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    params == listOf("Ljava/lang/String;") &&
                    KEEPALIVE_FAILED in strs && HEALTH_STATS_TOPIC in strs
                ) {
                    mqttKeepalive = cls.type to m.hookId()
                }
            }
        }

        val pub = mqttPublish
        val ka = mqttKeepalive
        if (pub == null || ka == null || pub.first != ka.first) {
            throw PatchException("Messenger stopMqttTelemetry: Could not match MQTT publish/keepalive pair")
        }

        val pubMethod = mutableClassDefBy(pub.first).methods.first { it.hookId() == pub.second }
        val kaMethod = mutableClassDefBy(ka.first).methods.first { it.hookId() == ka.second }

        val pubCode = pubMethod.implementation!!.instructions.toList()
        val notConnIdx = pubCode.indices.singleOrNull {
            ((pubCode[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == NOT_CONNECTED
        }
        val notSentField = if (notConnIdx != null) {
            (notConnIdx + 1 until pubCode.size - 1).firstOrNull { pubCode[it].opcode == Opcode.SGET_OBJECT }?.let { idx ->
                val f = (pubCode[idx] as ReferenceInstruction).reference as? FieldReference
                val back = pubCode[idx + 1]
                if (f != null && f.type == f.definingClass && back.opcode == Opcode.RETURN_OBJECT &&
                    (back as OneRegisterInstruction).registerA == (pubCode[idx] as OneRegisterInstruction).registerA
                ) f else null
            }
        } else null

        val kaCode = kaMethod.implementation!!.instructions.toList()
        val topicIdx = kaCode.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == HEALTH_STATS_TOPIC
        }
        val flagIdx = if (topicIdx > 0) {
            (0 until topicIdx).singleOrNull { at ->
                val read = kaCode[at] as? TwoRegisterInstruction
                val test = kaCode.getOrNull(at + 1) as? OneRegisterInstruction
                val ping = kaCode.getOrNull(kaCode.branchTarget(at + 1))
                val call = (ping as? ReferenceInstruction)?.reference as? MethodReference
                read?.opcode == Opcode.IGET_BOOLEAN && test?.opcode == Opcode.IF_EQZ &&
                    test.registerA == read.registerA && ping?.opcode == Opcode.INVOKE_STATIC &&
                    call != null && call.definingClass == ka.first && call.returnType == "V" &&
                    call.parameterTypes.size == 2 && call.parameterTypes[0].toString() == ka.first &&
                    (at + 1) !in kaMethod.jumpTargets()
            }
        } else null

        if (notSentField == null || flagIdx == null || pubMethod.localRegisterCount() < 1) {
            throw PatchException("Messenger stopMqttTelemetry: MQTT client layout did not match expected shape")
        }

        val topicReg = pubMethod.parameterRegister(4)
        pubMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {v$topicReg .. v$topicReg}, $RUNTIME_CLASS->shouldDropMqttTopic(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :stock_mqtt_publish
                sget-object v0, $notSentField
                return-object v0
            """.trimIndent(),
            ExternalLabel("stock_mqtt_publish", pubMethod.getInstruction(0)),
        )
        val flagReg = (kaCode[flagIdx] as TwoRegisterInstruction).registerA
        kaMethod.addInstructions(
            flagIdx + 1,
            """
                invoke-static/range {v$flagReg .. v$flagReg}, $RUNTIME_CLASS->mqttHealthKeepalive(Z)Z
                move-result v$flagReg
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val stopPhoneIdSyncPatch = bytecodePatch(
    name = "Stop Meta PhoneID sync",
    description = "Stops cross-app Meta PhoneID package enumeration and ordered broadcasts between Meta apps. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.STOP_PHONEID_SYNC)
        val phoneIdAppLists = mutableListOf<Pair<String, String>>()
        val phoneIdBroadcasts = mutableListOf<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isPhoneIdRequester = cls.methods.any { PHONE_ID_PROVIDER in it.stringConstants() }
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val params = m.parameterTypes.map { it.toString() }
                val strs = m.stringConstants()

                if (isPhoneIdRequester && AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Ljava/util/ArrayList;" && params == listOf(cls.type) &&
                    impl.instructions.any {
                        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.name == "getInstalledPackages"
                    } && m.localRegisterCount() >= 1
                ) {
                    phoneIdAppLists.add(cls.type to m.hookId())
                }
                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    params == listOf("Ljava/lang/String;") && GET_PHONE_ID in strs &&
                    impl.instructions.any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "sendOrderedBroadcast"
                    } && m.localRegisterCount() >= 1
                ) {
                    phoneIdBroadcasts.add(cls.type to m.hookId())
                }
            }
        }

        var hooked = 0
        for ((clsType, methodId) in phoneIdAppLists) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $RUNTIME_CLASS->shouldBlockPhoneIdSync()Z
                    move-result v0
                    if-eqz v0, :stock_phoneid_list
                    new-instance v0, Ljava/util/ArrayList;
                    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                    return-object v0
                """.trimIndent(),
                ExternalLabel("stock_phoneid_list", m.getInstruction(0)),
            )
            hooked++
        }
        for ((clsType, methodId) in phoneIdBroadcasts) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $RUNTIME_CLASS->shouldBlockPhoneIdSync()Z
                    move-result v0
                    if-eqz v0, :stock_phoneid_bcast
                    return-void
                """.trimIndent(),
                ExternalLabel("stock_phoneid_bcast", m.getInstruction(0)),
            )
            hooked++
        }
        if (hooked == 0) {
            throw PatchException("Messenger stopPhoneIdSync: Could not match PhoneID sync sites")
        }
    }
}
