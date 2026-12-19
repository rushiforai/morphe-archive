package app.template.patches.sofascore.layout.glass

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// The floating bottom bar is a Compose pill (the content of DynamicBottomNavigation). Both composables
// are found by a string literal only R8 cannot rename; their class and method names rotate.

/** The pill: shadow, `surface_P` background, clip, then the tab row ("tab_bar_favorites" is a test tag). */
internal object GlassPillFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(string("tab_bar_favorites")),
)

/** The round first-tab button next to the pill ("specialHighlight" is the tag of its 2dp indicator). */
internal object GlassButtonFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(string("specialHighlight")),
)

// "Frosted glass" option. Compose's own classes are obfuscated, so they are found by a kept runtime
// string, by a kept Android return type and by exact method shape; the drawBehind element and its
// factory are then located from the node at patch time (frostedGlassAnchors, exactly one match each).

/** LayoutNodeDrawScope.drawContent(); its first instructions read the DrawScope's Compose canvas. */
internal object ComposeDrawContentFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("Attempting to drawContent for a", StringComparisonType.STARTS_WITH)),
)

/**
 * Canvas.nativeCanvas: the only static app method that maps one object to an android.graphics.Canvas
 * (FrostedGlass.nativeCanvas, the stub that ends up calling it, has the same shape and is skipped).
 */
internal object ComposeNativeCanvasFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Landroid/graphics/Canvas;",
    parameters = listOf("L"),
    custom = { _, classDef -> !classDef.type.startsWith(EXTENSION_PACKAGE) },
)

/**
 * The drawBehind node's draw(ContentDrawScope): exactly `onDraw(this); drawContent()`. drawWithContent
 * leaves drawContent to its lambda and drawWithCache calls a cached block, so neither has this shape.
 */
internal object DrawBehindNodeFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("L"),
    custom = { method, classDef -> method.isDrawBehindNodeDraw(classDef.type) },
)

/** The bar's kept setup method: the ViewPager2 is the page that scrolls under the bar. */
internal object SetupWithViewPagerFingerprint : Fingerprint(
    definingClass = "Lcom/sofascore/results/main/navigation/DynamicBottomNavigation;",
    name = "setupWithViewPager",
    returnType = "V",
    parameters = listOf("Landroidx/viewpager2/widget/ViewPager2;"),
)

private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val EXTENSION_PACKAGE = "Lapp/template/extension/"

/** The drawBehind node's draw shape (see [DrawBehindNodeFingerprint]); [owner] is the declaring class. */
internal fun Method.isDrawBehindNodeDraw(owner: String): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "V") return false
    val scope = parameterTypes.singleOrNull()?.toString() ?: return false
    val insns = implementation?.instructions?.toList() ?: return false
    if (insns.size != 4) return false
    val field = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    val invoke = (insns[1] as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    val drawContent = (insns[2] as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return insns[0].opcode == Opcode.IGET_OBJECT && field.definingClass == owner && field.type == FUNCTION1 &&
        insns[1].opcode == Opcode.INVOKE_INTERFACE && invoke.definingClass == FUNCTION1 && invoke.name == "invoke" &&
        insns[2].opcode == Opcode.INVOKE_VIRTUAL && drawContent.definingClass == scope &&
        drawContent.parameterTypes.isEmpty() && drawContent.returnType == "V" &&
        insns[3].opcode == Opcode.RETURN_VOID
}

/** The drawBehind element's create(): a no-argument app method whose only allocation is a [node]. */
internal fun Method.isDrawBehindElementCreate(node: String, owner: String): Boolean =
    !owner.startsWith(EXTENSION_PACKAGE) && parameterTypes.isEmpty() && returnType.startsWith("L") &&
        newInstances() == listOf(node)

/** Modifier.drawBehind(onDraw): a static (Modifier, Function1) app factory whose only allocation is an [element]. */
internal fun Method.isDrawBehindFactory(element: String, owner: String): Boolean =
    !owner.startsWith(EXTENSION_PACKAGE) && AccessFlags.STATIC.isSet(accessFlags) && returnType.startsWith("L") &&
        parameterTypes.size == 2 && parameterTypes[0].startsWith("L") && parameterTypes[1].toString() == FUNCTION1 &&
        newInstances() == listOf(element)

/**
 * The one method in the app that satisfies [predicate] (called with the method and its class type).
 * Unlike `methodOrNull`, which takes the first match, any other count throws, so an ambiguous anchor is
 * never picked by chance (the caller's guard then leaves the option out).
 */
internal fun BytecodePatchContext.singleMethod(what: String, predicate: (Method, String) -> Boolean): Method {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        classDef.methods.filterTo(found) { predicate(it, classDef.type) }
    }
    if (found.size != 1) {
        throw PatchException("$what: expected one match, found ${found.size} ${found.take(3).map { "${it.definingClass}->${it.name}" }}")
    }
    return found.single()
}

private fun Method.newInstances(): List<String> = implementation?.instructions
    ?.filter { it.opcode == Opcode.NEW_INSTANCE }
    ?.mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }
    .orEmpty()
