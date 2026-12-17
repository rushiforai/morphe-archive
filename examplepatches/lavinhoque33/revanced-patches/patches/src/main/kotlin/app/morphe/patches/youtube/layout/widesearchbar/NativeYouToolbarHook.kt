/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.layout.widesearchbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.youtube.utils.playservice.is_20_31_or_greater
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val TOOLBAR_TYPE = "Landroid/support/v7/widget/Toolbar;"

context(_: BytecodePatchContext)
internal fun hookNativeYouToolbar(extensionClass: String) {
    val bind = NativeYouToolbarBindFingerprint.method
    val controller = NativeYouToolbarBindFingerprint.classDef
    val toolbar = controller.fields.single { it.type == TOOLBAR_TYPE }
    val library = resolveLibraryEndpoint()

    val paneGetterOpcode = if (is_20_31_or_greater) Opcode.INVOKE_INTERFACE else Opcode.INVOKE_VIRTUAL
    val refresh = controller.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.calls(paneGetterOpcode).any { it.readsPane(library.paneEndpoint.definingClass) } &&
                (!is_20_31_or_greater || library.paneEndpoint in method.calls(Opcode.INVOKE_VIRTUAL))
    }
    val currentPane = refresh.calls(paneGetterOpcode).single { it.readsPane(library.paneEndpoint.definingClass) }
    val navigator = controller.fields.single { it.type == currentPane.definingClass }
    val getCurrentPane = if (is_20_31_or_greater) "invoke-interface" else "invoke-virtual"

    val notify = controller.addNativeToolbarCallback(
        """
            iget-object v0, p0, $navigator
            $getCurrentPane { v0 }, $currentPane
            move-result-object v0
            if-eqz v0, :not_you

            invoke-virtual { v0 }, ${library.paneEndpoint}
            move-result-object v0
            if-eqz v0, :not_you
            ${library.isYou}
            goto :report

            :not_you
            const/4 v0, 0x0

            :report
            iget-object v1, p0, $toolbar
            invoke-static { v1, v0 }, $extensionClass->onYouToolbarBound(Landroid/view/View;Z)V
            return-void
        """.trimIndent()
    )

    // A model bind can reuse an unchanged model, and pane refresh can run without binding one at all.
    // Read the active pane at both exits rather than caching the last selected navigation button.
    bind.notifyAfterToolbarUpdate(notify)
    refresh.notifyAfterToolbarUpdate(notify)
}

private data class LibraryEndpoint(val paneEndpoint: MethodReference, val isYou: String)

context(_: BytecodePatchContext)
private fun resolveLibraryEndpoint(): LibraryEndpoint {
    if (!is_20_31_or_greater) {
        val endpoint = LegacyPaneEndpointFingerprint.originalMethod
        val isLibrary = legacyLibraryPredicateFingerprint(endpoint.returnType).originalMethod

        return LibraryEndpoint(endpoint, """
            invoke-static { v0 }, $isLibrary
            move-result v0
        """.trimIndent())
    }

    val stockGate = LibraryBrowseIdReaderFingerprint.originalMethod
    val paneType = stockGate.parameterTypes.single()
    val endpoint = stockGate.calls(Opcode.INVOKE_VIRTUAL).single {
        it.definingClass == paneType && it.parameterTypes.isEmpty() && it.returnType.startsWith('L')
    }
    val browseId = stockGate.calls(Opcode.INVOKE_STATIC).single {
        it.parameterTypes.singleOrNull() == endpoint.returnType && it.returnType == "Ljava/lang/String;"
    }

    return LibraryEndpoint(endpoint, """
        invoke-static { v0 }, $browseId
        move-result-object v0
        const-string v1, "$YOU_BROWSE_ID"
        invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
    """.trimIndent())
}

private fun MethodReference.readsPane(paneType: String) =
    parameterTypes.isEmpty() && returnType == paneType

private fun Method.calls(opcode: Opcode): Sequence<MethodReference> =
    implementation?.instructions?.asSequence()?.mapNotNull {
        if (it.opcode == opcode) it.getReference<MethodReference>() else null
    } ?: emptySequence()

private fun MutableClass.addNativeToolbarCallback(code: String) = ImmutableMethod(
    type,
    "patch_notifyNativeYouToolbar",
    emptyList(),
    "V",
    AccessFlags.PRIVATE.value,
    null,
    null,
    MutableMethodImplementation(3),
).toMutable().also {
    it.addInstructionsWithLabels(0, code)
    methods.add(it)
}

private fun MutableMethod.notifyAfterToolbarUpdate(notify: MethodReference) {
    val instructions = implementation!!.instructions
    for (index in instructions.indices.reversed()) {
        if (instructions[index].opcode == Opcode.RETURN_VOID) {
            addInstructionsAtControlFlowLabel(index, "invoke-direct/range { p0 .. p0 }, $notify")
        }
    }
}
