/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/AppearOfflinePatch.kt
// Kotlin / Morphe Patcher 2.7 / 4-surface outbound-only Appear Offline cloak

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.RUNTIME_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PRESENCE_MANAGER = "Lcom/facebook/presence/DefaultPresenceManager;"
private const val FB_SHARED_PREFERENCES = "Lcom/facebook/prefs/shared/FbSharedPreferences;"
private const val REPORT_USER_STATUS = "UnifiedPresenceMailboxImpl.reportUserStatus"
private const val UPDATE_APP_STATE = "updateAppState"
private const val MSYS_PRESENCE_UPDATE = "messaging.presence.msyswritepath.msyspresenceupdate.MsysPresenceUpdateImplementation"
private const val PRESENCE_WRITE_REQUEST = "Lcom/facebook/presence/model/upi/PresenceWriteRequest;"
private const val PRESENCE_STATUS = "Lcom/facebook/presence/model/upi/PresenceStatus;"
private const val FOREGROUND_AVAILABILITY = "make_user_available_when_in_foreground"
private const val CLIENT_SETTINGS_TOPIC = "/set_client_settings"
private const val JSON_PUT_BOOLEAN = "Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;"

@Suppress("unused")
val appearOfflinePatch = bytecodePatch(
    name = "Invisible online presence mode",
    description = "Hides your online presence across MSYS, DGW PresenceWriteRequest, and MQTT /set_client_settings while keeping other people's green active dots visible. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.APPEAR_OFFLINE)

        val boolStatusTargets = mutableListOf<Pair<String, String>>()
        val presenceWriteTargets = mutableListOf<Pair<String, String>>()
        val mqttSettingsTargets = mutableListOf<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (method in cls.methods) {
                if (method.implementation == null || AccessFlags.STATIC.isSet(method.accessFlags)) continue
                val params = method.parameterTypes.map { it.toString() }
                val strings = method.stringConstants()

                // 1) DefaultPresenceManager self-report (Z)V
                if (cls.type == PRESENCE_MANAGER && method.returnType == "V" && params == listOf("Z") &&
                    REPORT_USER_STATUS in strings
                ) {
                    boolStatusTargets.add(cls.type to method.hookId())
                }

                // 2) MsysPresenceUpdateImplementation updateAppState (Z)V
                if (method.returnType == "V" && params == listOf("Z") &&
                    UPDATE_APP_STATE in strings && MSYS_PRESENCE_UPDATE in strings
                ) {
                    boolStatusTargets.add(cls.type to method.hookId())
                }

                // 3) PresenceWriteRequest.<init> carrying PresenceStatus
                if (cls.type == PRESENCE_WRITE_REQUEST && method.name == "<init>" && PRESENCE_STATUS in params) {
                    presenceWriteTargets.add(cls.type to method.hookId())
                }

                // 4) MQTT /set_client_settings publisher putting make_user_available_when_in_foreground
                if (method.returnType == "V" && params.size == 2 && params[0] == FB_SHARED_PREFERENCES &&
                    FOREGROUND_AVAILABILITY in strings && CLIENT_SETTINGS_TOPIC in strings
                ) {
                    mqttSettingsTargets.add(cls.type to method.hookId())
                }
            }
        }

        var hooked = 0

        for ((clsType, methodId) in boolStatusTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val reg = m.parameterRegister(1)
            m.addInstructions(
                0,
                """
                    invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->availableToOthers(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
            hooked++
        }

        for ((clsType, methodId) in presenceWriteTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val statusParamIdx = m.parameterTypes.indexOfFirst { it.toString() == PRESENCE_STATUS }
            if (statusParamIdx >= 0) {
                val reg = m.parameterRegister(statusParamIdx + 1)
                m.addInstructions(
                    0,
                    """
                        invoke-static/range {v$reg .. v$reg}, $RUNTIME_CLASS->presenceToOthers(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$reg
                        check-cast v$reg, $PRESENCE_STATUS
                    """.trimIndent(),
                )
                hooked++
            }
        }

        for ((clsType, methodId) in mqttSettingsTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation?.instructions?.toList().orEmpty()
            val targets = m.jumpTargets()
            val flagIdx = code.indices.singleOrNull {
                ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == FOREGROUND_AVAILABILITY
            } ?: continue
            val putIdx = flagIdx + 1
            val call = code.getOrNull(putIdx) as? FiveRegisterInstruction ?: continue
            if (call.opcode == Opcode.INVOKE_VIRTUAL &&
                (call as ReferenceInstruction).reference.toString() == JSON_PUT_BOOLEAN &&
                call.registerCount == 3 && putIdx !in targets
            ) {
                val valReg = call.registerE
                m.addInstructions(
                    putIdx,
                    """
                        invoke-static/range {v$valReg .. v$valReg}, $RUNTIME_CLASS->availableToOthers(Z)Z
                        move-result v$valReg
                    """.trimIndent(),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger appearOffline: Could not match any outbound presence channel")
        }
    }
}
