/*
 * Copyright 2026 Save Instants contributors
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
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
private const val ALIGNMENT = "Landroidx/compose/ui/Alignment;"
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

/** Inserts a native AndroidView child in the shared Instants toolbar box. */
internal fun BytecodePatchContext.instantsControlsHook(): () -> Unit {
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

    // The toolbar's last Box property setter comes before the branch that draws the
    // first viewer-only child. Match that call structure across changed Compose group keys.
    val code = toolbar.code()
    val child = (1 until code.size - 4).filter { index ->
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
    }.only("toolbar box children")
    val setter = code[child - 1]
    val setterMethod = setter.call()
    if (setter.opcode != Opcode.INVOKE_STATIC || setter !is FiveRegisterInstruction ||
        setterMethod?.types()?.take(2) != listOf(composer, OBJECT) || setterMethod.returnType != "V" ||
        types.take(routeIndex + 1).any { it == "D" || it == "J" }
    ) throw PatchException("$WHAT: toolbar box layout changed")
    val composeRegister = setter.registerC
    val align = code.mapNotNull { it.call() }.filter { it.types() == listOf(ALIGNMENT, modifier) && it.returnType == modifier }
        .distinct().only("BoxScope.align")
    val scope = code.mapNotNull { it.field() }.filter { it.type == align.definingClass && it.definingClass == it.type }
        .distinct().only("BoxScope instance")
    val empty = code.mapNotNull { it.field() }.filter { it.definingClass == modifier }.distinct().only("empty Modifier")
    val alignments = code.mapNotNull { it.field() }.filter { it.type == ALIGNMENT }.map { it.definingClass }
        .distinct().only("standard Compose alignments")
    val alignmentFields = classDefByOrNull(alignments)?.methods?.singleOrNull { it.name == "<clinit>" }
        ?.code().orEmpty().filter { it.opcode == Opcode.SPUT_OBJECT }.mapNotNull { it.field() }
        .filter { it.type == ALIGNMENT }
    // BiasAlignment's nine constants are made in row-major order, from TopStart to BottomEnd.
    if (alignmentFields.size != 9) throw PatchException("$WHAT: standard Compose alignments changed")
    val centerEnd = alignmentFields[5]

    val factoryClass = classesHolding("AndroidView has not created a container for ").only("AndroidView fragment factory")
    val androidView = classesCreating(factoryClass.type).flatMap { it.methods }.filter { method ->
        method.code().any { it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == factoryClass.type }
    }.flatMap { it.code().mapNotNull { instruction -> instruction.call() } }
        .filter { it.types() == listOf(composer, modifier, FUNCTION, FUNCTION, "I", "I") && it.returnType == "V" }
        .distinct().only("AndroidView interop")

    val fragment = classesHolding("quicksnap_voice_reply").filter { owner ->
        owner.methods.any { it.name == "onViewCreated" && it.types() == listOf(VIEW, "Landroid/os/Bundle;") } &&
            owner.methods.any { it.returnType == VIEWER_MODEL && it.types() == listOf(owner.type) }
    }.only("Instants host fragment")
    val fragmentClass = mutableClassDefBy(fragment.type)
    val bind = fragmentClass.methods.filter { it.name == "onViewCreated" && it.types() == listOf(VIEW, "Landroid/os/Bundle;") }
        .only("Instants fragment view registration")
    val viewer = fragment.methods.filter { it.isPublicStatic() && it.returnType == VIEWER_MODEL && it.types() == listOf(fragment.type) }
        .only("viewer model accessor")
    val camera = fragment.fields.filter { it.type == CAMERA && AccessFlags.PUBLIC.isSet(it.accessFlags) }
        .only("camera model field")

    val toolbarClass = mutableClassDefBy(toolbar.definingClass)
    val oldToolbar = toolbarClass.methods.filter { it.name == toolbar.name && it.types() == types }.only("mutable toolbar")
    val scratch = toolbar.implementation!!.registerCount
    val firstArg = toolbar.p0Register
    val firstInstruction = toolbar.numberOfParameterRegistersLogical
    val hookedToolbar = toolbar.cloneMutable(additionalRegisters = 2).apply {
        addInstructions(firstInstruction + child, """
            move-object/from16 v$scratch, v$composeRegister
            invoke-static/range {v$scratch .. v${scratch + 1}}, $CONTROLS->compose(Ljava/lang/Object;Ljava/lang/Object;)V
        """.trimIndent())
        addInstructions(firstInstruction, "move-object/from16 v${scratch + 1}, v${firstArg + routeIndex}")
    }

    val extension = mutableClassDefBy(CONTROLS)
    val oldCompose = extension.methods.filter { it.name == "compose" }.only("Compose adapter")
    val compose = oldCompose.cloneMutable(additionalRegisters = 6).apply {
        addInstructions(0, """
            move-object v0, p0
            check-cast v0, $composer
            sget-object v1, $empty
            sget-object v2, $scope
            sget-object v3, $centerEnd
            invoke-virtual {v2, v3, v1}, $align
            move-result-object v1
            invoke-static {}, $CONTROLS->factory()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $FUNCTION
            invoke-static {p1}, $CONTROLS->updater(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v3
            check-cast v3, $FUNCTION
            const/4 v4, 0
            const/4 v5, 0
            invoke-static/range {v0 .. v5}, $androidView
            return-void
        """.trimIndent())
    }
    val viewerStub = extension.methods.filter { it.name == "viewerModel" }.only("viewer model stub")
    val resumedStub = extension.methods.filter { it.name == "resumed" }.only("fragment lifecycle stub")
    val cameraStub = extension.methods.filter { it.name == "cameraModel" }.only("camera model stub")

    return {
        toolbarClass.methods.remove(oldToolbar)
        toolbarClass.methods.add(hookedToolbar)
        extension.methods.remove(oldCompose)
        extension.methods.add(compose)
        bind.addInstructions(0, "invoke-static/range {p0 .. p1}, $CONTROLS->bind(Ljava/lang/Object;Landroid/view/View;)V")
        viewerStub.addInstructions(0, """
            check-cast p0, ${fragment.type}
            invoke-static {p0}, $viewer
            move-result-object p0
            return-object p0
        """.trimIndent())
        resumedStub.addInstructions(0, """
            check-cast p0, Landroidx/fragment/app/Fragment;
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isResumed()Z
            move-result p0
            return p0
        """.trimIndent())
        cameraStub.addInstructions(0, """
            check-cast p0, ${fragment.type}
            iget-object p0, p0, $camera
            return-object p0
        """.trimIndent())
    }
}
