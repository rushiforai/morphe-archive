package app.template.patches.adguard.filters

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.Fingerprint
import app.template.patches.adguard.debug.FLM_ADAPTER_IMPL
import app.template.patches.adguard.debug.ForceUpdateFiltersByIdsFingerprint
import app.template.patches.adguard.debug.UPDATE_RESULT
import app.template.patches.adguard.debug.UpdateFiltersByIdsFingerprint
import app.template.patches.shared.Constants.COMPATIBILITY_ADGUARD
import app.template.patches.shared.Constants.COMPATIBILITY_ADGUARD_TV
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION = "Lapp/template/extension/adguard/FilterUpdateRetry;"
private const val PULL_METADATA_RESULT = "Lcom/adguard/flm/protobuf/PullMetadataResult;"

/** FlmAdapterImpl.pullMetadata(): the filter metadata download; null when it failed. */
internal val PullMetadataFingerprint = Fingerprint(
    definingClass = FLM_ADAPTER_IMPL,
    name = "pullMetadata",
    returnType = PULL_METADATA_RESULT,
    parameters = listOf(),
)

/**
 * Issue #221: on some networks a filter download breaks off partway ("error decoding response body"
 * in the update result's HTTP client error) and the update shows Error, while the same download works
 * a few seconds later. The two by-ids update calls of FlmAdapterImpl (the library is not obfuscated)
 * hand their arguments to the extension at the start, before the method reuses the parameter
 * registers, and their result to FilterUpdateRetry.finish right before every return-object, which
 * returns the result to use: the same one, or merged with a retry of the filters whose download failed.
 * pullMetadata's result goes to FilterUpdateRetry.finishMetadata the same way, which retries a failed
 * (null) metadata download; without the metadata the app reports the update as still pending.
 */
@Suppress("unused")
val adGuardRetryFilterDownloadsPatch = bytecodePatch(
    name = "Retry failed filter downloads",
    description = "Retries filter downloads that break off partway.",
) {
    compatibleWith(COMPATIBILITY_ADGUARD, COMPATIBILITY_ADGUARD_TV)

    extendWith("extensions/adguard.mpe")

    execute {
        mapOf(
            UpdateFiltersByIdsFingerprint to listOf("Ljava/util/List;", "Z", "I", "Z"),
            ForceUpdateFiltersByIdsFingerprint to listOf("Ljava/util/List;", "I"),
        ).forEach { (fingerprint, parameters) ->
            val method = fingerprint.method
            val label = "${method.definingClass}->${method.name}"
            if (method.parameterTypes.map(CharSequence::toString) != parameters || method.returnType != UPDATE_RESULT) {
                throw PatchException("Retry failed filter downloads: $label is no longer ($parameters)$UPDATE_RESULT")
            }
            val returns = method.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
            if (returns.isEmpty()) throw PatchException("Retry failed filter downloads: $label has no return-object")
            // The returns first (last first, so earlier indexes stay valid): p0 is `this`.
            returns.reversed().forEach { (index, instruction) ->
                val result = (instruction as OneRegisterInstruction).registerA
                if (result >= 16) throw PatchException("Retry failed filter downloads: $label returns v$result")
                method.addInstructionsAtControlFlowLabelChecked(
                    index,
                    """
                        invoke-static { v$result, p0 }, $EXTENSION->finish(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$result
                        check-cast v$result, $UPDATE_RESULT
                    """,
                )
            }
            // Then the arguments, at the very start (the body overwrites p1 and p2 before it returns).
            method.requireNoBranchTargetAt(0, "Retry failed filter downloads")
            val begin = if (parameters.size == 4) {
                "invoke-static { p1, p2, p3, p4 }, $EXTENSION->beginByIds(Ljava/util/List;ZIZ)V"
            } else {
                "invoke-static { p1, p2 }, $EXTENSION->beginForce(Ljava/util/List;I)V"
            }
            method.addInstructionsChecked(0, begin)
        }

        PullMetadataFingerprint.method.apply {
            val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
            if (returns.isEmpty()) throw PatchException("Retry failed filter downloads: pullMetadata has no return-object")
            returns.reversed().forEach { (index, instruction) ->
                val result = (instruction as OneRegisterInstruction).registerA
                if (result >= 16) throw PatchException("Retry failed filter downloads: pullMetadata returns v$result")
                addInstructionsAtControlFlowLabelChecked(
                    index,
                    """
                        invoke-static { v$result, p0 }, $EXTENSION->finishMetadata(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$result
                        check-cast v$result, $PULL_METADATA_RESULT
                    """,
                )
            }
        }
    }
}
