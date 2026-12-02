package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationPlan
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationState
import dev.jason.gboardpatches.patches.gboard.shared.applyVerified
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * Strips tracking parameters from URLs before a clip row is written to Gboard's clipboard history.
 * The runtime mutates the ContentValues in place, so the stock insert body stays untouched.
 */
internal val gboardClipboardUrlCleanerPatch = bytecodePatch(
    description = "在 ClipboardContentProvider.insert() 寫入前移除 URL 追蹤參數。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        findMutableMethodOrThrow(
            classType = CLIPBOARD_PROVIDER_CLASS,
            name = "insert",
            returnType = "Landroid/net/Uri;",
            parameterTypes = listOf("Landroid/net/Uri;", "Landroid/content/ContentValues;"),
        ).applyClipboardUrlCleanerHook()
    }
}

internal fun MutableMethod.applyClipboardUrlCleanerHook(): MutableMethod = applyVerified(
    VerifiedTransformationPlan(
        targetName = "$CLIPBOARD_PROVIDER_CLASS->insert",
        classify = { method ->
            val hooks = method.implementation?.instructions
                ?.count { it.isMethodReference(URL_CLEANER_ABI.reference) }
                ?: error("No instructions in $CLIPBOARD_PROVIDER_CLASS->insert")
            when (hooks) {
                0 -> VerifiedTransformationState.STOCK
                1 -> VerifiedTransformationState.PATCHED
                else -> VerifiedTransformationState.MALFORMED
            }
        },
        mutate = { method ->
            // Entry hook: p0/p2 still hold the provider and the caller's ContentValues here.
            method.addInstructions(
                0,
                RuntimeCallEmitter.invoke(RuntimeCallId.CLIPBOARD_RUNTIME_BEFORE_PROVIDER_INSERT, "p0, p2"),
            )
            method
        },
    ),
)

private const val CLIPBOARD_PROVIDER_CLASS =
    "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardContentProvider;"
private val URL_CLEANER_ABI = RuntimeAbiCatalog.abi(RuntimeCallId.CLIPBOARD_RUNTIME_BEFORE_PROVIDER_INSERT)
