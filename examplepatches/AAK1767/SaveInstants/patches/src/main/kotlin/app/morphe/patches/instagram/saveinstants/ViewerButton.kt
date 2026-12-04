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
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val WHAT = "Save Instants viewer button"

/** The Instants viewer's view model. It sits in a package Instagram keeps the names of. */
internal const val VIEWER_MODEL = "Lcom/instagram/quicksnap/viewer/viewmodel/QuickSnapConsumptionViewModel;"

/** The extension's side of it: the two calls the hooks make, and the two stubs the patch writes. */
internal const val VIEWER = "$EXTENSION_PACKAGE/Viewer;"
internal const val VIEWER_OPENED_HOOK = "$EXTENSION_PACKAGE/Viewer;->onOpened(Ljava/lang/Object;)V"
internal const val VIEWER_CLOSED_HOOK = "$EXTENSION_PACKAGE/Viewer;->onClosed(Ljava/lang/Object;)V"
internal const val VIEWER_STUB_CURRENT_ITEM = "currentItem"
internal const val VIEWER_STUB_AVAILABLE = "available"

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
    if (!hasCurrentItem || !hasAvailable) {
        return ViewerSearch.Missing("the extension's Viewer class lacks its $VIEWER_STUB_CURRENT_ITEM or $VIEWER_STUB_AVAILABLE stub")
    }

    return ViewerSearch.Found(ViewerAnchors(returns, cleared.single().name, readItem))
}

/** Instagram 457 reads the front item from the same state flow that supplies its viewer UI. */
private fun BytecodePatchContext.viewerItemReader(
    methods: Iterable<Method>,
    fields: Iterable<FieldReference>,
    itemType: String,
): String? {
    val direct = methods.filter {
        it.isStatic() && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.returnType == itemType &&
            it.parameterTypes.map(Any::toString) == listOf(VIEWER_MODEL)
    }
    if (direct.isNotEmpty()) {
        val accessor = direct.singleOrNull() ?: return null
        return "invoke-static { p0 }, $accessor\nmove-result-object p0"
    }

    // The viewer's instance method that extracts an Instant ID reads the live state and casts
    // one of its items to the same Instant type that the capture hook found.
    val readers = methods.filter {
        !it.isStatic() && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }.flatMap { method ->
        val code = method.implementation?.instructions?.toList() ?: return@flatMap emptyList()
        if (code.none { it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == itemType }) {
            return@flatMap emptyList()
        }
        code.windowed(4).mapNotNull { steps ->
            if (steps.map { it.opcode } != listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST)) {
                return@mapNotNull null
            }
            val read = steps[0] as TwoRegisterInstruction
            val receiver = (steps[1] as FiveRegisterInstruction).registerC
            val result = (steps[2] as OneRegisterInstruction).registerA
            if (read.registerB != method.implementation!!.registerCount - 1 ||
                read.registerA != receiver || result != (steps[3] as OneRegisterInstruction).registerA
            ) return@mapNotNull null

            val field = (read as ReferenceInstruction).reference as FieldReference
            val value = (steps[1] as ReferenceInstruction).reference as MethodReference
            if (field.definingClass != VIEWER_MODEL || value.definingClass != field.type ||
                value.name != "getValue" || value.parameterTypes.isNotEmpty() || value.returnType != "Ljava/lang/Object;" ||
                fields.none { it.name == field.name && it.type == field.type }
            ) return@mapNotNull null

            val state = (steps[3] as ReferenceInstruction).reference.toString()
            Triple(field, value, state)
        }
    }.distinct()
    val (field, value, state) = readers.singleOrNull() ?: return null
    val stateClass = classDefByOrNull(state) ?: return null
    if (!AccessFlags.PUBLIC.isSet(stateClass.accessFlags)) return null
    val item = stateClass.methods.singleOrNull {
        !it.isStatic() && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            it.parameterTypes.isEmpty() && it.returnType == itemType
    } ?: return null

    return """
        iget-object p0, p0, $field
        invoke-interface { p0 }, $value
        move-result-object p0
        check-cast p0, $state
        if-eqz p0, :no_item
        invoke-virtual { p0 }, $item
        move-result-object p0
        :no_item
    """.trimIndent()
}

/** Writes the hooks [findViewerAnchors] found. Everything it needs was found there, so it can't stop half way. */
internal fun BytecodePatchContext.hookViewer(anchors: ViewerAnchors) {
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

    // The extension's two stubs: which Instant is on top, and that all of this is here.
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
        it.isStatic() && it.name == VIEWER_STUB_AVAILABLE && it.parameterTypes.isEmpty()
    }.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """,
    )
}