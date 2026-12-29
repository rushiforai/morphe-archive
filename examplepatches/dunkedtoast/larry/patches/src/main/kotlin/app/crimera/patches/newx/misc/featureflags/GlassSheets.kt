package app.crimera.patches.newx.misc.featureflags

import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.models.replaceBridge
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val SHEET = "$EXTENSION_PACKAGE/misc/GlassSheet;"
private const val SHEET_GONE = "$EXTENSION_PACKAGE/misc/GlassSheetGone;"
private const val ANY = "Ljava/lang/Object;"
private const val MODIFIER_TYPE = "Landroidx/compose/ui/Modifier;"
private const val COMPOSER_TYPE = "Landroidx/compose/runtime/Composer;"
private const val BLUR_LIBRARY = "Ldev/chrisbanes/haze/"
private const val SHAPES = "Landroidx/compose/foundation/shape/"

private object TrayConfigFingerprint : Fingerprint(
    definingClass = "Lcom/x/xds/tray/",
    name = "toString",
    filters = listOf(string("TrayConfig(toolbarStyle=")),
)

private fun Method.parameters() = parameterTypes.map(CharSequence::toString)

private fun findStatic(label: String, scope: String, accept: (Method) -> Boolean): Pair<String, Method> {
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(scope)) {
            classDef.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null && accept(it) }
                .forEach { found += classDef.type to it }
        }
    }
    return requireExactlyOne(label, found)
}

private fun Pair<String, Method>.reference() =
    methodReference("$first->${second.name}(${second.parameters().joinToString("")})${second.returnType}")

/** Paints bottom sheets with the glass that X uses for its bottom bar. */
internal fun patchGlassSheets(effectResult: String) {
    // Every blur source goes through this one modifier: what to draw it into, and its place in the stack.
    val source = findStatic("NewX blur source", BLUR_LIBRARY) { method ->
        val types = method.parameters()
        method.returnType == MODIFIER_TYPE && types.size == 4 && types[0] == MODIFIER_TYPE &&
            types[1].startsWith(BLUR_LIBRARY) && types[2] == "F" && types[3] == ANY
    }
    val state = source.second.parameters()[1]
    val glass = findStatic("NewX glass surface", "Lcom/x/ui/common/glass/") { method ->
        val types = method.parameters()
        method.returnType == MODIFIER_TYPE && types.size == 6 && types[0] == MODIFIER_TYPE && types[1] == "Z" &&
            types[2] == state && types[3].startsWith(SHAPES) && types[4] == COMPOSER_TYPE && types[5] == "I"
    }
    val shape = glass.second.parameters()[3]

    val extension = mutableClassDefBy(SHEET)
    extension.replaceBridge("newSource", "", ANY, additionalRegisters = 1) {
        newInstance(0, state)
        invokeDirect(methodReference("$state-><init>()V"), 0)
        returnObject(0)
    }
    val content = requireExactlyOne(
        "NewX blur source content",
        classDefBy(state).fields.filter { field ->
            field.type.startsWith("Landroidx/compose/runtime/snapshots/") && "Ljava/util/List;" in classDefBy(field.type).interfaces
        },
    )
    extension.replaceBridge("content", ANY, "Ljava/util/List;") { bridge ->
        checkCast(bridge.p0Register, state)
        iget(bridge.p0Register, bridge.p0Register, content)
        returnObject(bridge.p0Register)
    }
    extension.replaceBridge("markSource", "$ANY${ANY}F", ANY, additionalRegisters = 1) { bridge ->
        val modifier = bridge.p0Register
        checkCast(modifier, MODIFIER_TYPE)
        checkCast(modifier + 1, state)
        constInt(0, 0)
        invokeStatic(source.reference(), modifier, modifier + 1, modifier + 2, 0)
        moveResult(modifier, MODIFIER_TYPE)
        returnObject(modifier)
    }
    extension.replaceBridge("glass", "$ANY$ANY$ANY$ANY", ANY, additionalRegisters = 6) { bridge ->
        val modifier = bridge.p0Register
        move(0, modifier, ANY)
        checkCast(0, MODIFIER_TYPE)
        constInt(1, 1)
        move(2, modifier + 1, ANY)
        checkCast(2, state)
        move(3, modifier + 2, ANY)
        checkCast(3, shape)
        move(4, modifier + 3, ANY)
        checkCast(4, COMPOSER_TYPE)
        constInt(5, 0)
        invokeStatic(glass.reference(), 0, 1, 2, 3, 4, 5)
        moveResult(0, MODIFIER_TYPE)
        returnObject(0)
    }
    mutableClassDefBy(SHEET_GONE).interfaces.add(effectResult)

    val sourceMethod = mutableClassDefBy(source.first).methods.single { MethodUtil.methodSignaturesMatch(it, source.second) }
    val first = sourceMethod.p0Register
    sourceMethod.insertHook(index = 0, relocateBranchTargets = false) {
        invokeStatic(methodReference("$SHEET->addSource($ANY${ANY}F)$ANY"), first, first + 1, first + 2)
        moveResult(first, ANY)
        checkCast(first, MODIFIER_TYPE)
    }

    // The glass surface starts with the opacity of its tint, applied to the background color.
    val surface = mutableClassDefBy(glass.first).methods.single { MethodUtil.methodSignaturesMatch(it, glass.second) }
    val body = surface.instructions.toList()
    val tint = body.indices.firstOrNull { index ->
        (body[index] as? NarrowLiteralInstruction)?.narrowLiteral?.let { Float.fromBits(it) in 0.5f..0.99f } == true &&
            body.getOrNull(index + 1)?.getReference<MethodReference>()?.parameterTypes?.joinToString("") == "FJ"
    } ?: throw PatchException("NewX glass surface no longer tints its background")
    val opacity = (body[tint] as OneRegisterInstruction).registerA
    surface.insertHook(index = tint + 1, relocateBranchTargets = false) {
        invokeStatic(methodReference("$SHEET->tint(F)F"), opacity)
        moveResult(opacity, "F")
    }

    extension.replaceBridge("isRounded", ANY, "Z", additionalRegisters = 1) { bridge ->
        instanceOf(0, bridge.p0Register, shape)
        returnValue(0)
    }

    patchTraySurface()
}

/** The sheet clips itself to its shape and then fills that with one color. */
private fun patchTraySurface() {
    val config = requireExactlyOne("NewX sheet configuration", TrayConfigFingerprint.scopedMatchAll()).originalClassDef.type

    fun Method.fill(): Int {
        val body = implementation!!.instructions.toList()
        return body.indices.firstOrNull { index ->
            body[index].getReference<MethodReference>()?.let {
                it.definingClass.startsWith("Landroidx/compose/foundation/") && it.returnType == MODIFIER_TYPE &&
                    it.parameterTypes.size == 3 && it.parameterTypes[0].toString() == MODIFIER_TYPE && it.parameterTypes[1].toString() == "J"
            } == true && (index - 4 until index).any { previous ->
                body.getOrNull(previous)?.getReference<MethodReference>()?.let {
                    it.definingClass.startsWith("Landroidx/compose/ui/draw/") && it.returnType == MODIFIER_TYPE && it.parameterTypes.size == 2
                } == true
            }
        } ?: -1
    }
    val surface = findStatic("NewX sheet surface", "Lcom/") { method ->
        val types = method.parameters()
        config in types && COMPOSER_TYPE in types && method.fill() >= 0
    }
    val method = mutableClassDefBy(surface.first).methods.single { MethodUtil.methodSignaturesMatch(it, surface.second) }
    val body = method.instructions.toList()
    val fill = method.fill()
    val clip = (fill - 1 downTo fill - 4).first { body[it].getReference<MethodReference>()?.definingClass?.startsWith("Landroidx/compose/ui/draw/") == true }
    val modifier = (body[clip + 1] as OneRegisterInstruction).registerA
    val shapeRegister = body[clip].registersUsed[1]
    val color = body[fill].registersUsed[1]

    val (check, composer) = method.composeCheck()

    method.paintSurface(clip + 2, modifier, shapeRegister, composer, color)
    method.followSheet(check, composer)
    patchExpandableTray(config, surface.first, body)
}

/**
 * Trays that open to full screen, such as the share sheet, blend from the sheet's color to the page's while they grow,
 * and clip themselves as they are drawn. Only the sheet's color gives way to glass, so an open page stays solid.
 */
private fun patchExpandableTray(config: String, tray: String, resting: List<Instruction>) {
    fun Instruction.calls(accept: (MethodReference) -> Boolean) = getReference<MethodReference>()?.let(accept) == true

    val isCorners = { it: MethodReference ->
        it.definingClass == tray && it.returnType == "Lkotlin/Pair;" && it.parameterTypes.joinToString("") == COMPOSER_TYPE
    }
    val corners = resting.indexOfFirst { it.calls(isCorners) }
    val shape = resting.firstNotNullOfOrNull { instruction ->
        instruction.getReference<MethodReference>()?.takeIf { it.definingClass == tray && it.returnType.startsWith(SHAPES) }
    }
    if (corners < 0 || shape?.parameterTypes?.joinToString("") != "FFFFF") throw PatchException("NewX sheet no longer builds its shape")
    val size = resting.drop(corners).firstNotNullOf { it.getReference<FieldReference>()?.takeIf { field -> field.type == "F" } }

    mutableClassDefBy(SHEET).replaceBridge("trayShape", ANY, ANY, additionalRegisters = 5) { bridge ->
        val pair = bridge.p0Register
        checkCast(pair, "Lkotlin/Pair;")
        listOf("component1", "component2").forEachIndexed { index, component ->
            invokeVirtual(methodReference("Lkotlin/Pair;->$component()$ANY"), pair)
            moveResult(index, ANY)
            checkCast(index, size.definingClass)
            iget(index, index, size)
        }
        // The margin around a sheet at rest, then nothing hidden and nothing opened yet.
        constInt(2, 8f.toRawBits())
        constInt(3, 0)
        constInt(4, 0)
        invokeStatic(shape!!, 0, 1, 2, 3, 4)
        moveResult(0, ANY)
        returnObject(0)
    }

    fun Method.blend() = implementation!!.instructions.indexOfFirst { instruction ->
        instruction.calls { it.name == "<init>" && it.parameterTypes.joinToString("") == "JJLkotlin/jvm/functions/Function0;" }
    }
    val expandable = findStatic("NewX expandable sheet", "Lcom/") { method ->
        val types = method.parameters()
        config in types && COMPOSER_TYPE in types && method.blend() >= 0 &&
            method.implementation!!.instructions.any { it.calls(isCorners) }
    }
    val method = mutableClassDefBy(expandable.first).methods.single { MethodUtil.methodSignaturesMatch(it, expandable.second) }
    val body = method.instructions.toList()
    val blend = method.blend()
    val color = body[blend].registersUsed[1]
    // The first thing done with the color is to compare it with the last one drawn, right after the sheet's own clip.
    val compare = body.indices.first { index ->
        body[index].calls { it.returnType == "Z" && it.parameterTypes.joinToString("") == "J" } && body[index].registersUsed[1] == color
    }
    val clip = (compare - 1 downTo 0).firstOrNull { index ->
        body[index].calls { it.returnType == MODIFIER_TYPE && it.parameterTypes.joinToString("") == "${MODIFIER_TYPE}Lkotlin/jvm/functions/Function1;" }
    }
    if (clip == null || compare - clip > 4 || compare > blend) throw PatchException("NewX expandable sheet no longer clips before it fills")
    val (check, composer) = method.composeCheck()
    val shapeRegister = body[clip].registersUsed[1]
    val pairCall = body.indexOfFirst { it.calls(isCorners) }

    method.paintSurface(compare, (body[clip + 1] as OneRegisterInstruction).registerA, shapeRegister, composer, color)
    method.insertHook(index = compare, relocateBranchTargets = false) {
        invokeStatic(methodReference("$SHEET->restingShape()$ANY"))
        moveResult(shapeRegister, ANY)
    }
    method.insertHook(index = pairCall + 2, relocateBranchTargets = false) {
        invokeStatic(methodReference("$SHEET->keepCorners($ANY)V"), (body[pairCall + 1] as OneRegisterInstruction).registerA)
    }
    method.followSheet(check, composer)
}

/** Where a composable decides whether to run, and the register that holds its composer there. */
private fun Method.composeCheck(): Pair<Int, Int> {
    val body = implementation!!.instructions.toList()
    val check = body.indexOfFirst { instruction ->
        instruction.getReference<MethodReference>()?.let {
            it.definingClass.startsWith("Landroidx/compose/runtime/") && it.returnType == "Z" && it.parameterTypes.joinToString("") == "IZ"
        } == true
    }
    if (check < 0 || body[check + 2].opcode != Opcode.IF_EQZ) throw PatchException("NewX sheet no longer checks whether to compose")
    return check to body[check].registersUsed.first()
}

private fun MutableMethod.paintSurface(index: Int, modifier: Int, shape: Int, composer: Int, color: Int) =
    insertHook(index = index, relocateBranchTargets = false) {
        invokeStatic(methodReference("$SHEET->paint($ANY$ANY${ANY}J)$ANY"), modifier, shape, composer, color, color + 1)
        moveResult(modifier, ANY)
        checkCast(modifier, MODIFIER_TYPE)
        invokeStatic(methodReference("$SHEET->color(${ANY}J)J"), shape, color, color + 1)
        moveResult(color, "J")
    }

private fun MutableMethod.followSheet(check: Int, composer: Int) =
    insertHook(index = check + 3, relocateBranchTargets = false) {
        invokeStatic(methodReference("$SHEET->followSheet($ANY)V"), composer)
    }
