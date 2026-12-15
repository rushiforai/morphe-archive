/*
 * Copyright 2026 Save Instants contributors
 *
 * The hooks for the download button over Instagram's Instants viewer.
 *
 * Instagram calls Instants "quicksnap". Its viewer is drawn in Jetpack Compose, so there is no view
 * to add a button to; what the patch can reach is the viewer's view model, which holds the state of
 * the screen. Three things are taken from it:
 *
 *  - its constructor, which means the viewer has been opened;
 *  - its onCleared(), which means it has been closed;
 *  - how it reads the Instant now on top, either directly or through the viewer state.
 *
 * Only the view model's class name is a fixed string, and it is in a package Instagram keeps. The
 * other two are found by their shape, so a release that renames its members doesn't matter.
 *
 * This feature is OPTIONAL. If the anchors can't be found in a build the patch still applies, warns
 * in the patch log, and goes without the button: a change in the viewer must never cost anyone the
 * capture and the vault. [findViewerAnchors] finds everything before [hookViewer] writes anything,
 * so a miss never leaves the viewer half hooked.
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.instagram.misc.extension.requireThisIntact
import app.morphe.util.p0Register
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val WHAT = "Save Instants viewer button"

/** The Instants viewer's view model. It sits in a package Instagram keeps the names of. */
internal const val VIEWER_MODEL = "Lcom/instagram/quicksnap/viewer/viewmodel/QuickSnapConsumptionViewModel;"

/** The extension's side of the viewer hooks. */
internal const val VIEWER = "$EXTENSION_PACKAGE/Viewer;"
internal const val VIEWER_OPENED_HOOK = "$EXTENSION_PACKAGE/Viewer;->onOpened(Ljava/lang/Object;)V"
internal const val VIEWER_CLOSED_HOOK = "$EXTENSION_PACKAGE/Viewer;->onClosed(Ljava/lang/Object;)V"
internal const val VIEWER_STUB_CURRENT_ITEM = "currentItem"
internal const val VIEWER_STUB_AVAILABLE = "available"
internal const val VIEWER_STUB_MEDIA_CLASS = "mediaClass"

/** What [findViewerAnchors] found, by the names this build gives them. */
internal class ViewerAnchors(
    /** The constructor's `return-void`s, which is where "opened" is reported from. */
    val constructorReturns: List<Int>,
    /** The view model's `onCleared()` override. */
    val clearedName: String,
    /** Instructions that read the front item and leave it in p0. */
    val readItem: String,
)

internal sealed interface ViewerSearch {
    class Found(val anchors: ViewerAnchors) : ViewerSearch

    /** [reason] says what wasn't there, for the patch log. */
    class Missing(val reason: String) : ViewerSearch
}

private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

/**
 * Finds what the viewer button hooks, without changing anything. [itemType] is the Instant item
 * class the capture hook already found, so both features use the same item type.
 */
internal fun BytecodePatchContext.findViewerAnchors(itemType: String): ViewerSearch {
    val model = classDefByOrNull(VIEWER_MODEL)
        ?: return ViewerSearch.Missing("the Instants viewer's view model ($VIEWER_MODEL) is not in this Instagram build")

    val constructors = model.methods.filter { it.name == "<init>" && it.implementation != null }
    if (constructors.size != 1) {
        return ViewerSearch.Missing("expected one constructor on the viewer's view model, found ${constructors.size}")
    }
    val returns = constructors.single().implementation!!.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
    if (returns.isEmpty()) return ViewerSearch.Missing("the viewer's view model constructor never returns")

    // The hook hands the constructor's `this` to the extension just before each return, so nothing may
    // have overwritten its register by then. Checked here, with the rest of the search, because a
    // failure must leave the viewer unhooked rather than stop the patch half way.
    try {
        constructors.single().requireThisIntact(WHAT, returns)
    } catch (problem: PatchException) {
        return ViewerSearch.Missing(problem.message ?: "the viewer's view model constructor overwrites this")
    }

    // onCleared(): the only instance ()V method of the view model that calls the same-named method
    // of its superclass. A release that renames it is still found.
    val cleared = model.methods.filter { method ->
        !method.isStatic() && method.name != "<init>" && method.name != "<clinit>" &&
            method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.implementation?.instructions?.any { instruction ->
                (instruction.opcode == Opcode.INVOKE_SUPER || instruction.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                    ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { called ->
                        called.name == method.name && called.parameterTypes.isEmpty() && called.returnType == "V"
                    } == true
            } == true
    }
    if (cleared.size != 1) {
        return ViewerSearch.Missing(
            "expected one onCleared() on the viewer's view model, found " +
                if (cleared.isEmpty()) "none" else cleared.joinToString { it.name },
        )
    }

    val readItem = viewerItemReader(model.methods, model.fields, itemType)
        ?: return ViewerSearch.Missing("could not uniquely resolve the viewer's current Instant")

    // The extension's side has to be there too, or the hooks would call into nothing.
    val stubs = classDefByOrNull(VIEWER)?.methods
        ?: return ViewerSearch.Missing("the extension's Viewer class is missing from the bundle")
    val hasCurrentItem = stubs.any {
        it.isStatic() && it.name == VIEWER_STUB_CURRENT_ITEM && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;")
    }
    val hasAvailable = stubs.any { it.isStatic() && it.name == VIEWER_STUB_AVAILABLE && it.parameterTypes.isEmpty() }
    val hasMediaClass = stubs.any { it.isStatic() && it.name == VIEWER_STUB_MEDIA_CLASS && it.parameterTypes.isEmpty() }
    if (!hasCurrentItem || !hasAvailable || !hasMediaClass) {
        return ViewerSearch.Missing("the extension's Viewer class lacks a required viewer stub")
    }

    return ViewerSearch.Found(ViewerAnchors(returns, cleared.single().name, readItem))
}

private data class StateRead(
    val field: FieldReference,
    val getter: MethodReference,
    val invoke: String,
    val state: String,
) {
    fun readItem(accessor: MethodReference, itemInvoke: String) = """
        iget-object p0, p0, $field
        $invoke { p0 }, $getter
        move-result-object p0
        check-cast p0, $state
        if-eqz p0, :no_item
        $itemInvoke { p0 }, $accessor
        move-result-object p0
        :no_item
    """.trimIndent()
}

private fun Instruction.instanceInvoke(): String? = when (opcode) {
    Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE -> "invoke-interface"
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> "invoke-virtual"
    else -> null
}

private fun Instruction.onlyArgument(): Int? = when (this) {
    is FiveRegisterInstruction -> registerC.takeIf { registerCount == 1 }
    is RegisterRangeInstruction -> startRegister.takeIf { registerCount == 1 }
    else -> null
}

private fun stateRead(code: List<Instruction>, at: Int, receiver: Int, fields: Iterable<Field>): StateRead? {
    val read = code[at]
    val get = code[at + 1]
    val result = code[at + 2]
    val cast = code[at + 3]
    if (read.opcode != Opcode.IGET_OBJECT || result.opcode != Opcode.MOVE_RESULT_OBJECT || cast.opcode != Opcode.CHECK_CAST) {
        return null
    }
    val invoke = get.instanceInvoke() ?: return null
    val registers = read as TwoRegisterInstruction
    if (registers.registerB != receiver || registers.registerA != get.onlyArgument() ||
        (result as OneRegisterInstruction).registerA != (cast as OneRegisterInstruction).registerA
    ) return null

    val field = (read as ReferenceInstruction).reference as FieldReference
    val value = (get as ReferenceInstruction).reference as MethodReference
    if (field.definingClass != VIEWER_MODEL || value.name != "getValue" || value.parameterTypes.isNotEmpty() ||
        value.returnType != "Ljava/lang/Object;" || fields.none {
            it.name == field.name && it.type == field.type && AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
    ) return null
    return StateRead(field, value, invoke, (cast as ReferenceInstruction).reference.toString())
}

/** The viewer reads its current Instant either through a static accessor or through its state flow. */
private fun BytecodePatchContext.viewerItemReader(
    methods: Iterable<Method>,
    fields: Iterable<Field>,
    itemType: String,
): String? {
    val direct = methods.filter {
        it.isStatic() && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.returnType == itemType &&
            it.parameterTypes.map(Any::toString) == listOf(VIEWER_MODEL)
    }
    direct.singleOrNull()?.let { accessor ->
        return "invoke-static { p0 }, $accessor\nmove-result-object p0"
    }

    val nativeReads = ArrayList<String>()
    val idReads = ArrayList<String>()
    for (method in methods) {
        if (method.isStatic() && method.parameterTypes.firstOrNull()?.toString() != VIEWER_MODEL) continue
        val code = method.implementation?.instructions?.toList() ?: continue
        val readsItemId = method.returnType == "Ljava/lang/String;" &&
            method.parameterTypes.size == (if (method.isStatic()) 1 else 0) &&
            code.any { it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == itemType }
        for (at in 0..code.size - 4) {
            val access = stateRead(code, at, method.p0Register, fields) ?: continue
            val state = classDefByOrNull(access.state) ?: continue
            if (!AccessFlags.PUBLIC.isSet(state.accessFlags)) continue
            val getters = state.methods.filter {
                !it.isStatic() && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                    it.parameterTypes.isEmpty() && it.returnType == itemType
            }
            // Use the exact getter called by the viewer when it opens the current Instant's
            // actions. This works even when Redex has inlined or removed its ID helper.
            val next = code.getOrNull(at + 4)
            val invoke = next?.instanceInvoke()
            val called = (next as? ReferenceInstruction)?.reference as? MethodReference
            if (invoke != null && next.onlyArgument() == (code[at + 3] as OneRegisterInstruction).registerA &&
                called?.definingClass == access.state && called.returnType == itemType &&
                called.parameterTypes.isEmpty() && getters.any { it.name == called.name }
            ) nativeReads += access.readItem(called, invoke)

            if (readsItemId) {
                val getter = getters.singleOrNull() ?: continue
                val itemInvoke = if (AccessFlags.INTERFACE.isSet(state.accessFlags)) "invoke-interface" else "invoke-virtual"
                idReads += access.readItem(getter, itemInvoke)
            }
        }
    }
    return nativeReads.distinct().singleOrNull() ?: idReads.distinct().singleOrNull()
}

/** Writes the hooks [findViewerAnchors] found. Everything it needs was found there, so it can't stop half way. */
internal fun BytecodePatchContext.hookViewer(anchors: ViewerAnchors, media: String) {
    val model = mutableClassDefBy(VIEWER_MODEL)

    // Opened: before each return of the constructor, with the new view model as the argument. That 	his
    // survives to the returns was checked by findViewerAnchors.
    val constructor = model.methods.single { it.name == "<init>" && it.implementation != null }
    anchors.constructorReturns.asReversed().forEach { index ->
        constructor.addInstruction(index, "invoke-static/range { p0 .. p0 }, $VIEWER_OPENED_HOOK")
    }

    // Closed: at the top of onCleared(), where nothing has yet written the register holding this.
    model.methods.single {
        it.name == anchors.clearedName && it.parameterTypes.isEmpty() && it.returnType == "V" && !it.isStatic()
    }.addInstruction(0, "invoke-static/range { p0 .. p0 }, $VIEWER_CLOSED_HOOK")

    // Tell the extension which Instant is on top and which class holds its media.
    val stubs = mutableClassDefBy(VIEWER).methods
    stubs.single {
        it.isStatic() && it.name == VIEWER_STUB_CURRENT_ITEM && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;")
    }.addInstructions(
        0,
        """
            check-cast p0, $VIEWER_MODEL
            ${anchors.readItem}
            return-object p0
        """,
    )
    stubs.single {
        it.isStatic() && it.name == VIEWER_STUB_MEDIA_CLASS && it.parameterTypes.isEmpty()
    }.addInstructions(
        0,
        """
            const-class v0, $media
            return-object v0
        """,
    )
    stubs.single {
        it.isStatic() && it.name == VIEWER_STUB_AVAILABLE && it.parameterTypes.isEmpty()
    }.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """,
    )
}
