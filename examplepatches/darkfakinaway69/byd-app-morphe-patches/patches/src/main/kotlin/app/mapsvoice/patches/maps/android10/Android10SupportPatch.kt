package app.mapsvoice.patches.maps.android10

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.arguments
import app.mapsvoice.patches.maps.callInstead
import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.isFramework
import app.mapsvoice.patches.maps.forEachMapsClass
import app.mapsvoice.patches.maps.key
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.named
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.util.logging.Logger

// Google Maps Automotive on Android 10 (BYD DiLink 3). Maps 26.11 is built for Android 12L and up, so its compiler
// dropped every "is this Android 11 or 12?" check: Maps calls Android 11/12 members directly, and uses classes that
// Android 10 does not have.
//
// The mapscompat extension (prebuilt/mapscompat, generated from what Maps 26.11 uses) brings
// - a shim in Api for every such member of a class Android 10 has (Owner_member, Owner_get_FIELD, Owner_new), which
//   uses the member where Android has it and an Android 10 fallback below its API level, and
// - stand-ins for the classes Android 10 lacks (android.view.WindowMetrics, android.util.CloseGuard, ...), with the
//   members Maps uses. Newer Android ignores them and uses its own.
// This patch points each such call or field read in Maps at its shim, whatever the call site, so no Maps update
// needs new hand-picked fixes for members the shims already cover. Calls without a shim are listed in the patch log.

private const val API = "Lapp/mapsvoice/mapscompat/Api;"
private const val CRONET_METADATA_HOLDER = "android.net.http.MetaDataHolder"
private const val CRONET_TELEMETRY = "android.net.http.EnableTelemetry"
private const val MIN_SDK = 29

/** Share their shim's name with a newer overload, but exist on Android 10 themselves: they need no shim. */
private val ON_ANDROID_10 = setOf(
    "EdgeEffect_new(Landroid/content/Context;)Landroid/widget/EdgeEffect;",
    "Font_Builder_new(Landroid/content/res/Resources;I)Landroid/graphics/fonts/Font\$Builder;",
)

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.android10.Android10SupportPatch")

@Suppress("unused")
val android10SupportPatch = patch(
    name = "Android 10 support",
    description = "Lets Google Maps Automotive 26.11 run on Android 10 (BYD DiLink 3) and up. Maps calls Android 11 " +
        "and 12 features without checking; on Android 10 each gets a replacement. Newer Android is unchanged.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/mapscompat.mpe")

    execute {
        patchManifest()
        val (calls, missing) = redirectToShims()
        logger.info("Android 10 support: $calls calls and field reads now go through mapscompat's shims")
        if (missing.isNotEmpty()) {
            logger.warning("Android 10 support: no shim for ${missing.size} members: ${missing.sorted().joinToString()}")
        }
        drawMapTextWithPaint()
    }
}

// ---- Map text ----

// Street names, times on a route and road shields are drawn by the renderer of the map itself. It can do that in two
// ways: with Android 12's text shaper, which it prefers, or from the outlines Paint gives. Below Android 12 there is no
// shaper, only mapscompat's stand-in, which knows no letters, and all of these would stay empty. So where the renderer
// looks at the way it was asked for, mapscompat answers instead (MapText.way).

private const val TEXT_WAYS = "Lcom/google/ar/imp/core/glyph/GlyphSource\$Method;"
private const val MAP_TEXT = "Lapp/mapsvoice/mapscompat/MapText;->way(Ljava/lang/Enum;)I"

private fun drawMapTextWithPaint() {
    // The place in the list that MapText relies on.
    val names = classDefBy(TEXT_WAYS).methods.first { it.name == "<clinit>" }.implementation!!.instructions.mapNotNull { it.stringRef() }
    if (names.indexOf("PATH") != 1) throw PatchException("Map text: the ways to draw it are $names now")
    val asks = mapsMethodsWhere { i -> i.methodRef()?.let { it.definingClass == TEXT_WAYS && it.name == "ordinal" } == true }
    if (asks.isEmpty()) throw PatchException("Map text: nothing looks at the way to draw it")
    for ((owner, method) in asks) {
        val open = mutable(owner, method)
        method.implementation!!.instructions.forEachIndexed { index, call ->
            if (call.methodRef()?.let { it.definingClass == TEXT_WAYS && it.name == "ordinal" } == true) {
                open.replaceInstruction(index, callInstead(call, MAP_TEXT))
            }
        }
        logger.info("Map text: ${owner.type}->${method.name} draws with Paint below Android 12")
    }
}

private fun patchManifest() = resourceXml("AndroidManifest.xml").use { xml ->
    val usesSdk = xml.elements("uses-sdk").firstOrNull() ?: throw PatchException("No uses-sdk in the manifest")
    val minSdk = usesSdk.attribute("android:minSdkVersion")?.toIntOrNull() ?: throw PatchException("No minSdkVersion")
    if (minSdk > MIN_SDK) usesSdk.setAttribute("android:minSdkVersion", MIN_SDK.toString())
    // Cronet, Maps' network library, reports statistics through a class that came with Android 11, and Maps has that turned on:
    // on Android 10 no connection could be set up. This is Cronet's own setting for it, kept at a service that never runs.
    val settings = xml.elements("application").single().named("service", CRONET_METADATA_HOLDER)
    for (attribute in listOf("android:enabled", "android:exported")) {
        if (!settings.hasAttribute(attribute)) settings.setAttribute(attribute, "false")
    }
    settings.named("meta-data", CRONET_TELEMETRY).setAttribute("android:value", "false")
    logger.info("Manifest: minSdk $minSdk -> ${minOf(minSdk, MIN_SDK)}, Cronet telemetry off")
}

// ---- Shims ----

/** "name(params)return" of every shim in Api. */
private fun shimKeys(): Set<String> = classDefBy(API).methods
    .filter { AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) }
    .map { m -> m.name + "(" + m.parameterTypes.joinToString("") + ")" + m.returnType }
    .toSet()

private fun simpleName(type: String) = type.substring(type.lastIndexOf('/') + 1, type.length - 1).replace('$', '_')

private val invokeOpcodes = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE,
    Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE,
)
private val directOpcodes = setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)
private val staticGets = setOf(
    Opcode.SGET, Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE, Opcode.SGET_CHAR, Opcode.SGET_SHORT, Opcode.SGET_WIDE, Opcode.SGET_OBJECT,
)
private val instanceGets = setOf(
    Opcode.IGET, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT, Opcode.IGET_WIDE, Opcode.IGET_OBJECT,
)

/** The shim [instruction] goes to, as "name(params)return", or null if it is not a framework member access. */
private fun shimFor(instruction: Instruction): String? {
    val op = instruction.opcode
    instruction.methodRef()?.let { ref ->
        if (!isFramework(ref.definingClass)) return null
        val params = ref.parameterTypes.joinToString("")
        return when (op) {
            in invokeOpcodes -> {
                val self = if (op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE) "" else ref.definingClass
                "${simpleName(ref.definingClass)}_${ref.name}($self$params)${ref.returnType}"
            }
            in directOpcodes -> if (ref.name == "<init>") {
                "${simpleName(ref.definingClass)}_new($params)${ref.definingClass}"
            } else null
            else -> null
        }
    }
    instruction.fieldRef()?.let { ref ->
        if (!isFramework(ref.definingClass)) return null
        val name = "${simpleName(ref.definingClass)}_get_${ref.name}"
        return when (op) {
            in staticGets -> "$name()${ref.type}"
            in instanceGets -> "$name(${ref.definingClass})${ref.type}"
            else -> null
        }
    }
    return null
}

private fun shimReference(key: String): ImmutableMethodReference {
    val name = key.substringBefore('(')
    val params = key.substringAfter('(').substringBefore(')')
    return ImmutableMethodReference(API, name, splitTypes(params), key.substringAfter(')'))
}

private fun splitTypes(descriptors: String): List<String> {
    val out = mutableListOf<String>()
    var i = 0
    while (i < descriptors.length) {
        val start = i
        while (descriptors[i] == '[') i++
        if (descriptors[i] == 'L') i = descriptors.indexOf(';', i)
        i++
        out += descriptors.substring(start, i)
    }
    return out
}

private fun redirectToShims(): Pair<Int, Set<String>> {
    val shims = shimKeys()
    // Shim names, to skip quickly what can never match.
    val prefixes = shims.map { it.substringBefore('(') }.toSet()
    val targets = mutableListOf<Pair<ClassDef, Method>>()
    forEachMapsClass { classDef ->
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            if (code.any { i -> shimFor(i)?.let { it in shims } == true }) targets += classDef to method
        }
    }
    var count = 0
    val missing = mutableSetOf<String>()
    targets.forEach { (classDef, method) ->
        val mutableMethod = mutable(classDef, method)
        // From the end, so the indexes still to visit stay valid when an instruction becomes two.
        val code = mutableMethod.implementation!!.instructions.toList()
        for (index in code.indices.reversed()) {
            val instruction = code[index]
            val key = shimFor(instruction) ?: continue
            if (key !in shims) {
                if (key.substringBefore('(') in prefixes && key !in ON_ANDROID_10) missing += key
                continue
            }
            if (redirect(mutableMethod, index, instruction, shimReference(key))) count++
        }
    }
    return count to missing
}

private fun redirect(method: MutableMethod, index: Int, instruction: Instruction, shim: ImmutableMethodReference): Boolean {
    if (instruction.opcode in directOpcodes) return redirectConstructor(method, index, instruction, shim)
    if (instruction.methodRef() != null) {
        method.replaceInstruction(index, callInstead(instruction, shim))
        return true
    }
    // A field: the shim takes the object it is read from, if any, and its result goes where the field's value went.
    val (value, from) = when (instruction) {
        is TwoRegisterInstruction -> instruction.registerA to "v${instruction.registerB}"
        else -> (instruction as OneRegisterInstruction).registerA to ""
    }
    val move = when (shim.returnType.first()) {
        'L', '[' -> "move-result-object"
        'J', 'D' -> "move-result-wide"
        else -> "move-result"
    }
    method.addInstructions(index + 1, "invoke-static { $from }, ${shim.key()}\n$move v$value")
    method.removeInstruction(index)
    return true
}

/**
 * new-instance vX, T ... invoke-direct {vX, args}, T-><init>(args) becomes nop ... invoke-static {args}, Api.T_new;
 * move-result-object vX. Only when the new-instance is the last write of vX before the call and nothing reads vX in
 * between (as the compiler emits it); otherwise the constructor call is left and logged.
 */
private fun redirectConstructor(method: MutableMethod, index: Int, call: Instruction, shim: ImmutableMethodReference): Boolean {
    val registers = call.arguments
    val self = registers.firstOrNull() ?: return false
    val type = (call.methodRef() as MethodReference).definingClass
    val code = method.implementation!!.instructions
    val creation = (index - 1 downTo 0).firstOrNull { i ->
        val c = code[i]
        c.opcode == Opcode.NEW_INSTANCE && (c as OneRegisterInstruction).registerA == self
    } ?: return false.also { logger.warning("Constructor of $type in ${method.definingClass}->${method.name}: no new-instance") }
    val between = (creation + 1 until index).map { code[it] }
    if (between.any { self in it.arguments || (it as? OneRegisterInstruction)?.registerA == self } ||
        (creation + 1..index).any { code[it].location.labels.isNotEmpty() }
    ) {
        logger.warning("Constructor of $type in ${method.definingClass}->${method.name}: unusual shape, left as is")
        return false
    }
    method.replaceInstruction(index, callInstead(call, shim, skip = 1))
    method.addInstruction(index + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, self))
    method.replaceInstruction(creation, BuilderInstruction10x(Opcode.NOP))
    return true
}
