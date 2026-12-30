package app.southstar21.patches.reddit.layout.navbar

import app.morphe.patcher.patch.BytecodePatchContext
import app.southstar21.patches.reddit.shared.FUNCTION1
import app.southstar21.patches.reddit.shared.OBJECT
import app.southstar21.patches.reddit.shared.call
import app.southstar21.patches.reddit.shared.classOf
import app.southstar21.patches.reddit.shared.code
import app.southstar21.patches.reddit.shared.field
import app.southstar21.patches.reddit.shared.hasString
import app.southstar21.patches.reddit.shared.isStatic
import app.southstar21.patches.reddit.shared.made
import app.southstar21.patches.reddit.shared.makes
import app.southstar21.patches.reddit.shared.method
import app.southstar21.patches.reddit.shared.orChanged
import app.southstar21.patches.reddit.shared.parameters1
import app.southstar21.patches.reddit.shared.takes
import app.southstar21.patches.reddit.shared.theOnly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The few parts of Compose the bar needs, as Reddit's build has renamed them. */
internal class ComposeParts(
    /** Makes a mutable state, whose type is what this returns. */
    val newState: Method,
    val setValue: Method,
    val emptyModifier: FieldReference,
    val then: Method,
    /** Modifier.onGloballyPositioned */
    val positioned: Method,
    /** Modifier.graphicsLayer with a block */
    val layer: Method,
    val setAlpha: MethodReference,
    val setTranslationY: MethodReference,
    val coordinates: Coordinates,
)

/** LayoutCoordinates */
internal class Coordinates(val type: String, val isAttached: Method, val size: Method, val toRoot: Method)

private const val STATE = "Landroidx/compose/runtime/ParcelableSnapshotMutableState;"
private const val LAYER_BLOCK = "Landroidx/compose/ui/graphics/SimpleGraphicsLayerModifier\$layerBlock\$1;"
private const val NOT_ATTACHED = "LayoutCoordinate operations are only valid when isAttached is true"

context(patchContext: BytecodePatchContext)
internal fun findComposeParts(modifier: String): ComposeParts {
    val states = mutableListOf<Method>()
    val modifiers = mutableListOf<Method>()
    patchContext.classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/")) return@classDefForEach
        for (method in classDef.methods) {
            if (!method.isStatic) continue
            if (method.returnType == modifier && method.takes(modifier, FUNCTION1)) modifiers += method
            if (method.returnType.startsWith("L") && method.takes(OBJECT) &&
                classDef.type.startsWith("Landroidx/compose/runtime/") && method.makes(STATE)
            ) {
                states += method
            }
        }
    }
    val newState = states.theOnly("function that makes a state")
    val coordinates = findCoordinates()
    val then = classOf(modifier).method("then") { it.takes(modifier) && it.returnType == modifier }
    val setters = classOf(LAYER_BLOCK).method("layer block") { it.returnType == "V" && it.parameters1.size == 1 && it.name != "<init>" }
        .code.filter { it.call?.let { call -> call.returnType == "V" && call.parameterTypes.map(Any::toString) == listOf("F") } == true }
    // As Compose sets them: scale x and y, alpha, translation x and y, elevation. Nothing in Reddit
    // moves a layer this way, so its build has the two translations as the same constant.
    val moves = setters.getOrNull(3) to setters.getOrNull(4)
    if (setters.size != 10 || (moves.first as FiveRegisterInstruction).registerD != (moves.second as FiveRegisterInstruction).registerD) {
        null.orChanged("the order a layer is set up in")
    }
    return ComposeParts(
        newState = newState,
        setValue = classOf(newState.returnType).method("setValue") { it.name == "setValue" && it.takes(OBJECT) },
        emptyModifier = then.code.mapNotNull { it.field }.theOnly("empty modifier"),
        then = then,
        positioned = modifiers.filter { listensToPosition(it, coordinates.type) }.theOnly("onGloballyPositioned"),
        layer = modifiers.filter { method ->
            method.implementation != null &&
                method.code.any { it.made?.startsWith("Landroidx/compose/ui/graphics/") == true }
        }.theOnly("graphicsLayer"),
        setAlpha = setters[2].call.orChanged("alpha"),
        setTranslationY = setters[4].call.orChanged("translation"),
        coordinates = coordinates,
    )
}

context(patchContext: BytecodePatchContext)
private fun findCoordinates(): Coordinates {
    val holders = patchContext.classDefByStrings(NOT_ATTACHED, app.morphe.patcher.StringComparisonType.EQUALS)
        .distinctBy { it.type }
    val type = holders.flatMap { it.methods }
        .filter { it.parameterTypes.isEmpty() && it.returnType.startsWith("L") && it.hasString(NOT_ATTACHED) }
        .map { it.returnType }.distinct().theOnly("type of coordinates")
    val coordinates = classOf(type)
    val places = coordinates.methods.filter { it.takes("J") && it.returnType == "J" }.map { it.name }
    // localToWindow is localToRoot moved by the window's matrix, and the only one without the check.
    val node = holders.filter { it.type.startsWith("Landroidx/compose/ui/node/") }.theOnly("node with coordinates")
    val toWindow = node.method("localToWindow") {
        it.name in places && it.takes("J") && it.returnType == "J" && !it.hasString(NOT_ATTACHED)
    }
    val toRoot = toWindow.code.mapNotNull { it.call }
        .filter { it.name in places && it.returnType == "J" && it.parameterTypes.map(Any::toString) == listOf("J") }
        .theOnly("localToRoot")
    return Coordinates(
        type = type,
        isAttached = coordinates.method("isAttached") { it.returnType == "Z" && it.parameterTypes.isEmpty() },
        size = coordinates.method("size") { it.returnType == "J" && it.parameterTypes.isEmpty() },
        toRoot = coordinates.method("localToRoot") { it.name == toRoot.name && it.takes("J") },
    )
}

/** Whether the modifier [make] returns has a node that must be told its coordinates: its interface has that and no default for it. */
context(patchContext: BytecodePatchContext)
private fun listensToPosition(make: Method, coordinates: String): Boolean {
    if (make.implementation == null) return false
    val element = make.code.mapNotNull { it.made }.singleOrNull()?.let(patchContext::classDefByOrNull) ?: return false
    return element.methods.filter { it.parameterTypes.isEmpty() && it.implementation != null }
        .flatMap { method -> method.code.mapNotNull { it.made } }
        .mapNotNull(patchContext::classDefByOrNull)
        .flatMap { it.interfaces }
        .mapNotNull(patchContext::classDefByOrNull)
        .any { node ->
            node.methods.any { AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.takes(coordinates) && it.returnType == "V" }
        }
}

internal val Opcode.writesField get() = name.startsWith("iput")
