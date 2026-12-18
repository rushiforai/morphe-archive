package com.abadi718.morphe.patches.teams.silence

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.abadi718.morphe.patches.teams.integrity.teamsIntegrityBypassPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val EXTENSION_CLASS = "Lcom/abadi718/morphe/extension/teams/TeamsSilenceFix;"
private const val TELECOM_CONNECTION_CLASS = "Lcom/microsoft/skype/teams/calling/telecom/TelecomConnection;"
private const val PRECALL_SERVICE_CLASS = "Lcom/microsoft/skype/teams/calling/notification/PreCallForegroundService;"
private const val SOUND_HANDLER_CLASS = "Lcom/microsoft/skype/teams/util/SoundPlayingHandler;"

private val SUPPORTED_VIBRATE_PARAMS = setOf(
    listOf("J"),
    listOf("J", "Landroid/media/AudioAttributes;"),
    listOf("[J", "I"),
    listOf("[J", "I", "Landroid/media/AudioAttributes;"),
    listOf("Landroid/os/VibrationEffect;"),
    listOf("Landroid/os/VibrationEffect;", "Landroid/media/AudioAttributes;"),
    listOf("Landroid/os/VibrationEffect;", "Landroid/os/VibrationAttributes;"),
)

@Suppress("unused")
val teamsSilenceFixPatch = bytecodePatch(
    name = "Teams incoming call silence fix",
    description = "Stops Microsoft Teams incoming call vibration when silenced via Volume/Power buttons on Samsung One UI.",
) {
    extendWith("extensions/extension.mpe")

    dependsOn(teamsIntegrityBypassPatch)

    compatibleWith(
        Compatibility(
            packageName = "com.microsoft.teams",
            name = "Microsoft Teams",
        )
    )

    execute {
        // 1. Hook TelecomConnection lifecycle & add onSilence() override.
        val telecomConnection = mutableClassDefBy(TELECOM_CONNECTION_CLASS)

        telecomConnection.methods.firstOrNull { it.name == "onShowIncomingCallUi" }?.let { method ->
            method.addInstructions(
                0,
                """
                    iget-object v0, p0, ${TELECOM_CONNECTION_CLASS}->mContext:Landroid/content/Context;
                    invoke-static {v0}, $EXTENSION_CLASS->setContext(Landroid/content/Context;)V
                """.trimIndent()
            )
        }

        val clearMethodNames = setOf("onAnswer", "onReject", "onDisconnect", "onAbort")
        telecomConnection.methods
            .filter { it.name in clearMethodNames }
            .forEach { method ->
                method.addInstruction(0, "invoke-static {}, $EXTENSION_CLASS->clearSilenced()V")
            }

        val existingOnSilence = telecomConnection.methods.firstOrNull {
            it.name == "onSilence" && it.parameters.isEmpty()
        }
        if (existingOnSilence != null) {
            existingOnSilence.addInstruction(0, "invoke-static {}, $EXTENSION_CLASS->onSilence()V")
        } else {
            val onSilenceMethod = ImmutableMethod(
                telecomConnection.type,
                "onSilence",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(1),
            ).toMutable()
            onSilenceMethod.addInstructions(
                0,
                """
                    invoke-static {}, $EXTENSION_CLASS->onSilence()V
                    invoke-super {p0}, Landroid/telecom/Connection;->onSilence()V
                    return-void
                """.trimIndent()
            )
            telecomConnection.methods.add(onSilenceMethod)
        }

        // 2. Add FLAG_ONLY_ALERT_ONCE in PreCallForegroundService when call is silenced.
        mutableClassDefByOrNull(PRECALL_SERVICE_CLASS)?.let { serviceClass ->
            serviceClass.methods
                .firstOrNull { it.name == "onStartCommand" }
                ?.let { method ->
                    val instructions = method.implementation?.instructions ?: return@let
                    for (i in instructions.indices) {
                        val insn = instructions[i]
                        if (insn.opcode != Opcode.INVOKE_VIRTUAL) continue
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (ref.name == "getNotification" && ref.returnType == "Landroid/app/Notification;") {
                            val next = instructions.getOrNull(i + 1)
                            if (next?.opcode == Opcode.MOVE_RESULT_OBJECT && next is OneRegisterInstruction) {
                                val reg = next.registerA
                                method.addInstruction(
                                    i + 2,
                                    "invoke-static {v$reg}, $EXTENSION_CLASS->onNotification(Landroid/app/Notification;)V"
                                )
                                break
                            }
                        }
                    }
                }
        }

        // 2b. Hook SoundPlayingHandler.play(...) to register handler & block new ringtone playback while silenced.
        mutableClassDefByOrNull(SOUND_HANDLER_CLASS)?.let { handlerClass ->
            handlerClass.methods
                .firstOrNull { it.name == "play" }
                ?.addInstructions(
                    0,
                    """
                        invoke-static {p0}, $EXTENSION_CLASS->registerSoundHandler(Ljava/lang/Object;)V
                        invoke-static {}, $EXTENSION_CLASS->isCallSilenced()Z
                        move-result v0
                        if-eqz v0, :cond_allow_play
                        return-void
                        :cond_allow_play
                    """.trimIndent(),
                )
        }

        // 3. Redirect Vibrator.vibrate(...) call sites in Teams through TeamsSilenceFix.vibrate(...).
        val classesToPatch = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcom/abadi718/morphe/extension/")) return@classDefForEach
            val hasVibrateCall = classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL) return@any false
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    ref.definingClass == "Landroid/os/Vibrator;" &&
                        ref.name == "vibrate" &&
                        ref.returnType == "V" &&
                        ref.parameterTypes.map { it.toString() } in SUPPORTED_VIBRATE_PARAMS
                } == true
            }
            if (hasVibrateCall) {
                classesToPatch += classDef.type
            }
        }

        classesToPatch.forEach { classType ->
            val mutableClass = mutableClassDefBy(classType)
            mutableClass.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val instructions = impl.instructions
                for (i in instructions.indices) {
                    val insn = instructions[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL || insn !is FiveRegisterInstruction) continue
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val paramTypes = ref.parameterTypes.map { it.toString() }
                    if (ref.definingClass == "Landroid/os/Vibrator;" &&
                        ref.name == "vibrate" &&
                        ref.returnType == "V" &&
                        paramTypes in SUPPORTED_VIBRATE_PARAMS
                    ) {
                        val replacementRef = ImmutableMethodReference(
                            EXTENSION_CLASS,
                            "vibrate",
                            listOf("Landroid/os/Vibrator;") + paramTypes,
                            "V",
                        )
                        impl.replaceInstruction(
                            i,
                            BuilderInstruction35c(
                                Opcode.INVOKE_STATIC,
                                insn.registerCount,
                                insn.registerC,
                                insn.registerD,
                                insn.registerE,
                                insn.registerF,
                                insn.registerG,
                                replacementRef,
                            )
                        )
                    }
                }
            }
        }
    }
}
