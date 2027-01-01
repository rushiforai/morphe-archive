/*
 * Copyright 2026 Save Instants contributors
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.instagram.misc.extension.classesCreating
import app.morphe.patches.instagram.misc.extension.classesHolding
import app.morphe.util.cloneMutable
import app.morphe.util.numberOfParameterRegistersLogical
import app.morphe.util.p0Register
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val WHAT = "Save Instants toolbar"
private const val CONTROLS = "Lapp/saveinstants/extension/InstantsControls;"
private const val ROW = "Landroidx/compose/foundation/layout/RowKt;"
private const val INT_STATE = "Landroidx/compose/runtime/ParcelableSnapshotMutableIntState;"
private const val FUNCTION = "Lkotlin/jvm/functions/Function1;"
private const val OBJECT = "Ljava/lang/Object;"
private const val VIEW = "Landroid/view/View;"

private fun MethodReference.types() = parameterTypes.map(Any::toString)
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Method.isPublicStatic() = AccessFlags.PUBLIC.isSet(accessFlags) && AccessFlags.STATIC.isSet(accessFlags)
private fun <T> Iterable<T>.only(anchor: String): T = singleOrNull()
    ?: throw PatchException("$WHAT: couldn't uniquely resolve $anchor")

internal val instantsToolbarPatch = bytecodePatch {
    dependsOn(saveInstantsExtensionPatch)

    execute { hookInstantsToolbar() }
}

private fun BytecodePatchContext.instantsHostFragment() = classesHolding("quicksnap_voice_reply").filter { owner ->
    owner.methods.any { it.name == "onViewCreated" && it.types() == listOf(VIEW, "Landroid/os/Bundle;") } &&
        (owner.methods.any { it.returnType == VIEWER_MODEL && it.types() == listOf(owner.type) } ||
            owner.fields.any { it.type == CAMERA })
}.only("Instants host fragment")

internal fun BytecodePatchContext.viewerModelHook(): () -> Unit {
    val fragment = instantsHostFragment()
    val viewer = fragment.methods.filter { it.isPublicStatic() && it.returnType == VIEWER_MODEL && it.types() == listOf(fragment.type) }
        .only("viewer model accessor")
    val stub = mutableClassDefBy(CONTROLS).methods.filter { it.name == "viewerModel" }.only("viewer model stub")
    return {
        stub.addInstructions(0, """
            check-cast p0, ${fragment.type}
            invoke-static {p0}, $viewer
            move-result-object p0
            return-object p0
        """.trimIndent())
    }
}

internal fun BytecodePatchContext.cameraModelHook(): () -> Unit {
    val fragment = instantsHostFragment()
    val camera = fragment.fields.filter { it.type == CAMERA && AccessFlags.PUBLIC.isSet(it.accessFlags) }
        .only("camera model field")
    val stub = mutableClassDefBy(CONTROLS).methods.filter { it.name == "cameraModel" }.only("camera model stub")
    return {
        stub.addInstructions(0, """
            check-cast p0, ${fragment.type}
            iget-object p0, p0, $camera
            return-object p0
        """.trimIndent())
    }
}

/** Adds a child to the end-aligned action row, so Compose lays it out with the host buttons. */
private fun BytecodePatchContext.hookInstantsToolbar() {
    val cameraToggle = "quick_snap_toggle_to_camera"
    val archive = "quick_snap_archive_button"
    val toolbar = classesHolding(cameraToggle, archive).flatMap { it.methods }.filter { method ->
        val strings = method.code().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        cameraToggle in strings && archive in strings && method.isPublicStatic()
    }.only("toolbar composable")
    val types = toolbar.types()
    val composer = types[0]
    val modifier = types[1]
    val routes = classesHolding("CAMERA", "CONSUMPTION").filter { it.superclass == "Ljava/lang/Enum;" }
    val routeIndex = types.indices.filter { index ->
        routes.any { it.type == types[index] }
    }.only("Camera/Consumption route")

    val code = toolbar.code()
    val row = code.indices.filter { index ->
        val call = code[index].call() ?: return@filter false
        code[index].opcode == Opcode.INVOKE_STATIC && composer in call.types() &&
            (call.definingClass == ROW || call.types().size == 3 &&
                classDefByOrNull(call.definingClass)?.methods?.singleOrNull { it.name == call.name && it.types() == call.types() }
                    ?.code()?.any { it.call()?.definingClass == ROW } == true)
    }.only("toolbar action row")
    val child = (row + 1 until minOf(row + 25, code.size - 3)).filter { index ->
        val setter = code[index - 1].call()
        val next = code[index].call()
        setter?.types()?.take(2) == listOf(composer, OBJECT) && setter.returnType == "V" &&
            code[index - 1].opcode == Opcode.INVOKE_STATIC && code[index - 1] is FiveRegisterInstruction &&
            next?.types() == listOf("I") && next.returnType == "Z" && code[index + 1].opcode == Opcode.MOVE_RESULT &&
            code[index + 2].call()?.let { it.definingClass == composer && it.types().isEmpty() && it.returnType == OBJECT } == true
    }.only("toolbar action row children")
    val composeRegister = (code[child - 1] as FiveRegisterInstruction).registerC

    // Borrow the replaceable group operations around the existing viewer-only child. An empty
    // group keeps the slot table balanced when the control is disabled or the route changes.
    val viewerChild = (child until code.size - 4).filter { index ->
        code[index].opcode == Opcode.IF_EQZ && code[index + 1].opcode == Opcode.IF_EQZ &&
            code[index + 2].opcode == Opcode.CONST &&
            code[index + 3].call()?.let { it.definingClass == composer && it.types() == listOf("I") } == true &&
            code.drop(index + 4).take(10).firstNotNullOfOrNull {
                it.call().takeIf { _ -> it.opcode == Opcode.INVOKE_STATIC }
            }?.let {
                val parameters = it.types()
                it.definingClass == toolbar.definingClass && it.returnType == "V" &&
                    parameters.size == 5 && parameters.take(2) == listOf(composer, modifier) &&
                    parameters.takeLast(2) == listOf("I", "I")
            } == true
    }.only("viewer action group")
    val startGroup = code[viewerChild + 3].call()!!
    val groupContent = (viewerChild + 4 until minOf(viewerChild + 14, code.lastIndex))
        .first { code[it].opcode == Opcode.INVOKE_STATIC && code[it].call() != null }
    val endGroup = code[groupContent + 1].call()?.takeIf {
        code[groupContent + 1].opcode == Opcode.INVOKE_STATIC && it.types().size == 2 &&
            it.types()[1] == "Z" && it.returnType == "V"
    } ?: throw PatchException("$WHAT: viewer action group close changed")
    val composerImpl = endGroup.types()[0]
    val empty = code.mapNotNull { it.field() }.filter { it.definingClass == modifier }.distinct().only("empty Modifier")

    val factoryClass = classesHolding("AndroidView has not created a container for ").only("AndroidView fragment factory")
    val androidView = classesCreating(factoryClass.type).flatMap { it.methods }.filter { method ->
        method.code().any { it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == factoryClass.type }
    }.flatMap { it.code().mapNotNull { instruction -> instruction.call() } }
        .filter { it.types() == listOf(composer, modifier, FUNCTION, FUNCTION, "I", "I") && it.returnType == "V" }
        .distinct().only("AndroidView interop")

    val fragment = instantsHostFragment()
    val fragmentClass = mutableClassDefBy(fragment.type)
    val bind = fragmentClass.methods.filter { it.name == "onViewCreated" && it.types() == listOf(VIEW, "Landroid/os/Bundle;") }
        .only("Instants fragment view registration")

    val toolbarClass = mutableClassDefBy(toolbar.definingClass)
    val oldToolbar = toolbarClass.methods.filter { it.name == toolbar.name && it.types() == types }.only("mutable toolbar")
    val scratch = toolbar.implementation!!.registerCount
    val firstArg = toolbar.p0Register
    val routeRegister = firstArg + routeIndex + types.take(routeIndex).count { it == "D" || it == "J" }
    val firstInstruction = toolbar.numberOfParameterRegistersLogical
    val hookedToolbar = toolbar.cloneMutable(additionalRegisters = 2).apply {
        addInstructions(firstInstruction + child, """
            move-object/from16 v$scratch, v$composeRegister
            invoke-static/range {v$scratch .. v${scratch + 1}}, $CONTROLS->compose(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())
        addInstructions(firstInstruction, "move-object/from16 v${scratch + 1}, v$routeRegister")
    }

    val extension = mutableClassDefBy(CONTROLS)
    val oldCompose = extension.methods.filter { it.name == "compose" }.only("Compose adapter")
    val compose = oldCompose.cloneMutable(additionalRegisters = 6).apply {
        addInstructions(0, """
            move-object v0, p0
            check-cast v0, $composer
            const v1, 0x41b9f4c7
            invoke-interface {v0, v1}, $startGroup
            invoke-static {p1}, $CONTROLS->visible(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :end_group
            sget-object v1, $empty
            invoke-static {}, $CONTROLS->factory()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $FUNCTION
            invoke-static {p1}, $CONTROLS->updater(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v3
            check-cast v3, $FUNCTION
            const/4 v4, 0
            const/4 v5, 0
            invoke-static/range {v0 .. v5}, $androidView
            :end_group
            check-cast v0, $composerImpl
            const/4 v1, 0
            invoke-static {v0, v1}, $endGroup
            return-void
        """.trimIndent())
    }
    val resumedStub = extension.methods.filter { it.name == "resumed" }.only("fragment lifecycle stub")
    val stateMethods = classDefBy(INT_STATE).methods
    val stateConstructor = stateMethods.filter { it.name == "<init>" && it.types() == listOf("I") }
        .only("Compose integer state constructor")
    val readState = stateMethods.filter { it.types().isEmpty() && it.returnType == "I" && it.name != "describeContents" }
        .only("Compose integer state reader")
    val writeState = stateMethods.filter { it.name != "<init>" && it.types() == listOf("I") && it.returnType == "V" }
        .only("Compose integer state writer")
    val newStateStub = extension.methods.filter { it.name == "newVisibilityState" }.only("toolbar state constructor stub")
    val readStateStub = extension.methods.filter { it.name == "readVisibilityState" }.only("toolbar state reader stub")
    val writeStateStub = extension.methods.filter { it.name == "writeVisibilityState" }.only("toolbar state writer stub")

    toolbarClass.methods.remove(oldToolbar)
    toolbarClass.methods.add(hookedToolbar)
    extension.methods.remove(oldCompose)
    extension.methods.add(compose)
    bind.addInstructions(0, "invoke-static/range {p0 .. p1}, $CONTROLS->bind(Ljava/lang/Object;Landroid/view/View;)V")
    resumedStub.addInstructions(0, """
        check-cast p0, Landroidx/fragment/app/Fragment;
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isResumed()Z
        move-result p0
        return p0
    """.trimIndent())
    val newState = newStateStub.cloneMutable(additionalRegisters = 1).apply {
        addInstructions(0, """
            new-instance v0, $INT_STATE
            invoke-direct {v0, p0}, $stateConstructor
            return-object v0
        """.trimIndent())
    }
    extension.methods.remove(newStateStub)
    extension.methods.add(newState)
    readStateStub.addInstructions(0, """
        check-cast p0, $INT_STATE
        invoke-virtual {p0}, $readState
        move-result p0
        return p0
    """.trimIndent())
    writeStateStub.addInstructions(0, """
        check-cast p0, $INT_STATE
        invoke-virtual {p0, p1}, $writeState
        return-void
    """.trimIndent())
}
