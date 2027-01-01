/*
 * Copyright 2026 Save Instants contributors
 *
 * Resolves the viewer's own current-Instant read for the toolbar download action.
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.shared.compat.AppCompatibilities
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

/** The Instants viewer's view model. It sits in a package Instagram keeps the names of. */
internal const val VIEWER_MODEL = "Lcom/instagram/quicksnap/viewer/viewmodel/QuickSnapConsumptionViewModel;"

/** The extension's side of the viewer hooks. */
internal const val VIEWER = "$EXTENSION_PACKAGE/Viewer;"
internal const val VIEWER_STUB_CURRENT_ITEM = "currentItem"
internal const val VIEWER_STUB_AVAILABLE = "available"
internal const val VIEWER_STUB_MEDIA_CLASS = "mediaClass"

@Suppress("unused")
val instantsDownloadButtonPatch = bytecodePatch(
    name = "Instants Download Button",
    description = "Adds a button to the Instants viewer to download the Instant on screen to your gallery.",
    default = true,
) {
    category("Downloads")
    dependsOn(instantsSettingsPatch, instantsMediaPatch, instantsToolbarPatch)
    compatibleWith(*AppCompatibilities.instagram())

    execute {
        val media = mediaModel(NAMED_MEDIA, "XDTMediaDict")
        val readItem = findViewerItemReader(findInstantItemType(media))
            ?: throw PatchException("Could not uniquely resolve the viewer's current Instant")
        val writeViewerModel = viewerModelHook()
        hookViewer(readItem, media)
        writeViewerModel()
    }
}

private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

private fun BytecodePatchContext.findViewerItemReader(itemType: String): String? {
    val model = classDefByOrNull(VIEWER_MODEL) ?: return null
    return viewerItemReader(model.methods, model.fields, itemType)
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
    val actionReads = ArrayList<String>()
    for (method in methods) {
        val parameters = method.parameterTypes.map(Any::toString)
        val viewerIndex = if (method.isStatic()) parameters.indexOf(VIEWER_MODEL) else 0
        if (viewerIndex < 0 || parameters.take(viewerIndex).any { it == "D" || it == "J" }) continue
        val code = method.implementation?.instructions?.toList() ?: continue
        val returnsString = method.returnType == "Ljava/lang/String;"
        val comparesWithItem = method.isStatic() && parameters.size == 2 && itemType in parameters
        val readsItemId = returnsString && method.parameterTypes.size == (if (method.isStatic()) 1 else 0) &&
            code.any { it.opcode == Opcode.CHECK_CAST && (it as ReferenceInstruction).reference.toString() == itemType }
        for (at in 0..code.size - 4) {
            val access = stateRead(code, at, method.p0Register + viewerIndex, fields) ?: continue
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
            ) {
                val read = access.readItem(called, invoke)
                nativeReads += read
                // The viewer's reply routing compares the front item to its explicit item argument.
                if (returnsString && comparesWithItem) {
                    actionReads += read
                }
            }

            if (readsItemId) {
                val getter = getters.singleOrNull() ?: continue
                val itemInvoke = if (AccessFlags.INTERFACE.isSet(state.accessFlags)) "invoke-interface" else "invoke-virtual"
                idReads += access.readItem(getter, itemInvoke)
            }
        }
    }
    return actionReads.distinct().singleOrNull()
        ?: nativeReads.distinct().singleOrNull()
        ?: idReads.distinct().singleOrNull()
}

private fun BytecodePatchContext.hookViewer(readItem: String, media: String) {
    val stubs = mutableClassDefBy(VIEWER).methods
    stubs.single {
        it.isStatic() && it.name == VIEWER_STUB_CURRENT_ITEM && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;")
    }.addInstructions(
        0,
        """
            check-cast p0, $VIEWER_MODEL
            $readItem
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
