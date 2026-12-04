package app.template.patches.alza

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_ALZA

@Suppress("unused")
val alzaFxAlzaPatch = bytecodePatch(
    name = "Alza Smart Link Sharing (FxAlza & Clean) (CZ / SK)",
    description = "Enhances shared and copied Alza product links: enables fxalza.cz (or sk.fxalza.cz) domain for rich embeds on Discord and social media, and removes the 'Odesláno z aplikace Alza' promotional text. Configurable in Menu settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ALZA)

    extendWith("extensions/extension.mpe")

    execute {
        with(AlzaHookManager) {
            // 1. Enable patch at app startup and fragment create
            injectApplicationInit(
                """
                    const/4 v0, 1
                    invoke-static {v0}, ${AlzaHookManager.EXTENSION_CLASS}->setFxAlzaPatchEnabled(Z)V
                """
            )
            injectGodFragmentInit(
                """
                    const/4 v0, 1
                    invoke-static {v0}, ${AlzaHookManager.EXTENSION_CLASS}->setFxAlzaPatchEnabled(Z)V
                """
            )

            // 2. Hook native ShareCommand.Companion.share
            try {
                val shareMethod = ShareCommandShareFingerprint.method
                shareMethod.addInstructions(
                    0,
                    """
                        invoke-static {p1}, ${AlzaHookManager.EXTENSION_CLASS}->processSharedText(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object p1
                    """
                )
            } catch (ignored: Throwable) {}

            // 3. AlzaPlus+ referral share dialog (Alza 2026.24.0+), all optional
            try {
                // 3a. Preview + shared link: getShareUrl() -> fxalza link when enabled
                val getShareUrl = ReferralShareParamsGetShareUrlFingerprint.method
                val instrs = getShareUrl.implementation!!.instructions.toList()
                val returnIndex = instrs.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                val reg = getShareUrl.getInstruction<OneRegisterInstruction>(returnIndex).registerA
                getShareUrl.addInstructions(
                    returnIndex,
                    """
                        invoke-static {v$reg}, ${AlzaHookManager.EXTENSION_CLASS}->filterReferralShareUrl(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$reg
                    """
                )
            } catch (ignored: Throwable) {}

            try {
                // 3b. Capture Alza's referral settings store so Menu settings can
                // read/write its own "Příště se neptat" choice.
                val init = ReferralSettingsStoreInitFingerprint.method
                val instrs = init.implementation!!.instructions.toList()
                instrs.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.reversed()
                    .forEach { idx ->
                        init.addInstructions(
                            idx,
                            """
                                invoke-static {p0}, ${AlzaHookManager.EXTENSION_CLASS}->registerReferralSettingsStore(Ljava/lang/Object;)V
                            """
                        )
                    }
            } catch (ignored: Throwable) {}

            try {
                // 3c. Preview label "Odesláno z aplikace Alza:" hidden when clean links are on.
                // Find the strings holder field assigned from that literal, then every read of it.
                val holder = classDefBy { classDef ->
                    classDef.methods.any { m ->
                        m.name == "<clinit>" && m.implementation?.instructions?.any {
                            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Sdílet i svůj kód?"
                        } == true
                    }
                }
                val clinit = holder.methods.first { it.name == "<clinit>" }.implementation!!.instructions.toList()
                val labelIdx = clinit.indexOfFirst {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Odesláno z aplikace Alza:"
                }
                val labelField = (labelIdx until clinit.size).firstNotNullOf { i ->
                    val ref = (clinit[i] as? ReferenceInstruction)?.reference as? FieldReference
                    if (clinit[i].opcode == Opcode.SPUT_OBJECT && ref?.definingClass == holder.type) ref else null
                }
                val fieldId = "${labelField.definingClass}->${labelField.name}:${labelField.type}"

                val targets = mutableListOf<Pair<String, String>>()
                classDefForEach { classDef ->
                    classDef.methods.forEach { m ->
                        if (m.implementation?.instructions?.any {
                                it.opcode == Opcode.SGET_OBJECT &&
                                    ((it as ReferenceInstruction).reference as FieldReference).let { f ->
                                        "${f.definingClass}->${f.name}:${f.type}" == fieldId
                                    }
                            } == true && classDef.type != holder.type
                        ) targets.add(classDef.type to (m.name + m.parameterTypes.joinToString("") + m.returnType))
                    }
                }
                targets.forEach { (type, sig) ->
                    val method = mutableClassDefBy(type).methods.first {
                        it.name + it.parameterTypes.joinToString("") + it.returnType == sig
                    }
                    val list = method.implementation!!.instructions.toList()
                    // Patch from the end so earlier indices stay valid.
                    list.indices.filter { i ->
                        list[i].opcode == Opcode.SGET_OBJECT &&
                            ((list[i] as ReferenceInstruction).reference as FieldReference).let { f ->
                                "${f.definingClass}->${f.name}:${f.type}" == fieldId
                            }
                    }.reversed().forEach { sgetIdx ->
                        // label resolved by the next call: invoke ... ; move-result-object vX
                        val moveIdx = (sgetIdx + 1 until minOf(sgetIdx + 6, list.size)).firstOrNull {
                            list[it].opcode == Opcode.MOVE_RESULT_OBJECT
                        } ?: return@forEach
                        val r = method.getInstruction<OneRegisterInstruction>(moveIdx).registerA
                        method.addInstructions(
                            moveIdx + 1,
                            """
                                invoke-static {v$r}, ${AlzaHookManager.EXTENSION_CLASS}->filterReferralPreviewLabel(Ljava/lang/String;)Ljava/lang/String;
                                move-result-object v$r
                            """
                        )
                    }
                }
            } catch (ignored: Throwable) {}

            // 4. Ensure settings hook
            ensureSettingsHooked()
        }
    }
}
