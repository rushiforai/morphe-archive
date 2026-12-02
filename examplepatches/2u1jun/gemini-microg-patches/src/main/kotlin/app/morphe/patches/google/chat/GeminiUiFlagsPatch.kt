package app.morphe.patches.google.chat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Restores official Gemini UI and server-capability Mendel/Phenotype flags when running with microG.
 *
 * Real GMS Phenotype denies non-Google signatures and microG's Phenotype service is a stub, so all
 * Mendel flags fall back to compile-time defaults (false). This hooks the centralized Mendel reader
 * (Lgbqe;->a(String, String)Lgbpc;) to return the official boolean singletons for verified Gemini UI
 * and capability flags, and preserves the NonPinned ListConversations fallback in Laoem;->g so full
 * conversation history loads even without GMS Phenotype server experiment tokens.
 */
val geminiUiFlagsPatch = bytecodePatch(
    name = "Restore Gemini UI Flags (microG)",
    description = "Restores official Gemini UI and media features (thinking level selector, locked upsell indicators, Chat/Task toggle, @-mention hint, profile avatar, left drawer layout/Customize/Skills, generated GIF/video rendering, and conversation history fallback) that default off without GMS Phenotype sync.",
    default = true
) {
    compatibleWith("com.google.android.googlequicksearchbox")
    extendWith(java.util.function.Supplier {
        checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream("extensions/mendel-flag-overrides.bin")) {
            "Missing Mendel flag override runtime extension"
        }
    })

    execute {
        val profile = VersionHookRegistry.requireProfile(packageMetadata)
        val spec = profile.hooks[HookId.GEMINI_MENDEL_FLAGS] ?: run {
            println("[RestoreGeminiUiFlags] Not configured for ${profile.versionName}; skipping")
            return@execute
        }

        val clazz = getAllClassesWithString(spec.anchorStrings.single()).single()
        check(clazz.type == spec.className) { "Unexpected Mendel reader class: ${clazz.type}" }
        val method = mutableClassDefBy(clazz).methods.single { spec.matches(it) }
        val impl = checkNotNull(method.implementation) { "Mendel reader method has no implementation" }
        check(impl.registerCount in 4..15) { "Unexpected Mendel reader register count: ${impl.registerCount}" }

        val flagValueClass = spec.value("flagValueClass")
        val trueField = spec.value("trueField")
        val falseField = spec.value("falseField")

        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1, p2}, Lapp/geminipatch/extension/MendelFlagOverrides;->getBooleanOverride(Ljava/lang/String;Ljava/lang/String;)I
                move-result v0
                if-ltz v0, :original
                if-eqz v0, :ret_false
                sget-object v0, $flagValueClass->$trueField:$flagValueClass
                return-object v0
                :ret_false
                sget-object v0, $flagValueClass->$falseField:$flagValueClass
                return-object v0
            """,
            ExternalLabel("original", method.getInstruction(0))
        )

        VersionHookRegistry.logHook(
            HookId.GEMINI_MENDEL_FLAGS,
            "Bytecode",
            "SUCCESS",
            "Hooked ${clazz.type}->${method.name}${spec.methodDescriptor} with MendelFlagOverrides"
        )

        val historySpec = profile.hooks[HookId.CONVERSATION_HISTORY_FALLBACK]
        if (historySpec != null && historySpec.enabled) {
            val anchor = historySpec.anchorStrings.single()
            val fetcherClass = getAllClassesWithString(anchor).single()
            check(fetcherClass.type == historySpec.className) {
                "Unexpected ConversationThreadsFetcher class: ${fetcherClass.type}"
            }
            val fetcherMethod = mutableClassDefBy(fetcherClass).methods.single { m ->
                historySpec.matches(m) && (m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == anchor
                } == true)
            }
            val ins = fetcherMethod.instructions.toList()
            var patched = 0
            for ((index, instruction) in ins.withIndex()) {
                val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (instruction.opcode == Opcode.IGET_BOOLEAN &&
                    field.definingClass == fetcherClass.type &&
                    field.name == historySpec.fieldName &&
                    field.type == historySpec.fieldType
                ) {
                    val register = (instruction as OneRegisterInstruction).registerA
                    // Same width (2 code units) as iget-boolean, preserving all code offsets and try ranges.
                    fetcherMethod.replaceInstruction(index, "const/16 v$register, 0x0")
                    patched++
                }
            }
            check(patched == historySpec.expectedMatches) {
                "Expected ${historySpec.expectedMatches} Laoem.h read(s) in ${fetcherClass.type}->${fetcherMethod.name}; found $patched"
            }
            VersionHookRegistry.logHook(
                HookId.CONVERSATION_HISTORY_FALLBACK,
                "Bytecode",
                "SUCCESS",
                "Patched ${fetcherClass.type}->${fetcherMethod.name} (${historySpec.fieldName}) to preserve NonPinned fallback"
            )
        }
    }
}
