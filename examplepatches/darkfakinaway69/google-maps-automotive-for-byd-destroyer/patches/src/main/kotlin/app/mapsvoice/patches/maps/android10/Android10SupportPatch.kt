package app.mapsvoice.patches.maps.android10

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.isFramework
import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.registerList
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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

// The map's own text (street names, route-time pills, road shields) is drawn by the Impress renderer, which picks a
// glyph source by GlyphSource.Method { AUTO, PATH, SHAPER }. AUTO means SHAPER: TextRunShaper, PositionedGlyphs,
// Font.getGlyphBounds and Canvas.drawGlyphs, all API 31. On Android 10 the mapscompat stand-ins shape every run to zero
// glyphs, so the pills and shields are drawn empty. PATH measures and draws with Paint (getTextBounds, drawText), which
// Android 10 has. Below API 31 the glyph source factory is handed PATH, whatever Maps asked for.

private const val GLYPH_METHOD = "Lcom/google/ar/imp/core/glyph/GlyphSource\$Method;"
private const val GLYPH_PATH_ORDINAL = 1 // AUTO, PATH, SHAPER

private fun drawMapTextWithPaint() {
    val factories = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (AccessFlags.STATIC.isSet(method.accessFlags) && method.name != "<clinit>" &&
                method.returnType.startsWith("L") &&
                method.parameterTypes.map(CharSequence::toString) == listOf(GLYPH_METHOD, "I") &&
                method.implementation?.instructions?.any {
                    it.methodRef()?.let { r -> r.definingClass == GLYPH_METHOD && r.name == "ordinal" } == true
                } == true
            ) factories += classDef to method
        }
    }
    val (classDef, method) = factories.singleOrNull()
        ?: throw PatchException("Map text: expected one glyph source factory, found ${factories.size}")
    mutable(classDef, method).apply {
        // p0 is the requested Method, p1 the int; registerCount includes the two parameters.
        val local = implementation!!.registerCount - 3
        if (local < 0) throw PatchException("Map text: no free register in $definingClass->$name")
        addInstructionsWithLabels(
            0,
            """
                sget v$local, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                add-int/lit8 v$local, v$local, -0x1f
                if-gez v$local, :requested
                invoke-static { }, $GLYPH_METHOD->values()[$GLYPH_METHOD
                move-result-object v$local
                const/4 p0, $GLYPH_PATH_ORDINAL
                aget-object p0, v$local, p0
            """,
            ExternalLabel("requested", getInstruction(0)),
        )
        logger.info("Map text: glyph source factory $definingClass->$name uses PATH below Android 12")
    }
}

private fun patchManifest() = resourceXml("AndroidManifest.xml").use { xml ->
    val usesSdk = xml.elements("uses-sdk").firstOrNull() ?: throw PatchException("No uses-sdk in the manifest")
    val minSdk = usesSdk.attribute("android:minSdkVersion")?.toIntOrNull() ?: throw PatchException("No minSdkVersion")
    if (minSdk > MIN_SDK) usesSdk.setAttribute("android:minSdkVersion", MIN_SDK.toString())
    // Maps turns Cronet's telemetry on. Its logger writes android.util.StatsEvent (Android 11 system API) when a
    // Cronet engine is built, which throws on Android 10. Cronet's opt-out makes it use its no-op logger.
    val application = xml.elements("application").single()
    val holder = application.children("service").firstOrNull { it.attribute("android:name") == CRONET_METADATA_HOLDER }
        ?: application.appendChild("service") {
            setAttribute("android:name", CRONET_METADATA_HOLDER)
            setAttribute("android:enabled", "false")
            setAttribute("android:exported", "false")
        }
    val telemetry = holder.children("meta-data").firstOrNull { it.attribute("android:name") == CRONET_TELEMETRY }
        ?: holder.appendChild("meta-data") { setAttribute("android:name", CRONET_TELEMETRY) }
    telemetry.setAttribute("android:value", "false")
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
private val staticGets = mapOf(
    Opcode.SGET to Opcode.MOVE_RESULT, Opcode.SGET_BOOLEAN to Opcode.MOVE_RESULT, Opcode.SGET_BYTE to Opcode.MOVE_RESULT,
    Opcode.SGET_CHAR to Opcode.MOVE_RESULT, Opcode.SGET_SHORT to Opcode.MOVE_RESULT,
    Opcode.SGET_WIDE to Opcode.MOVE_RESULT_WIDE, Opcode.SGET_OBJECT to Opcode.MOVE_RESULT_OBJECT,
)
private val instanceGets = mapOf(
    Opcode.IGET to Opcode.MOVE_RESULT, Opcode.IGET_BOOLEAN to Opcode.MOVE_RESULT, Opcode.IGET_BYTE to Opcode.MOVE_RESULT,
    Opcode.IGET_CHAR to Opcode.MOVE_RESULT, Opcode.IGET_SHORT to Opcode.MOVE_RESULT,
    Opcode.IGET_WIDE to Opcode.MOVE_RESULT_WIDE, Opcode.IGET_OBJECT to Opcode.MOVE_RESULT_OBJECT,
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
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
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
    when (val op = instruction.opcode) {
        in invokeOpcodes -> method.replaceInstruction(index, staticCall(instruction, shim, drop = 0))
        in staticGets -> {
            val target = (instruction as OneRegisterInstruction).registerA
            method.replaceInstruction(index, BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, shim))
            method.addInstruction(index + 1, BuilderInstruction11x(staticGets.getValue(op), target))
        }
        in instanceGets -> {
            val target = (instruction as TwoRegisterInstruction).registerA
            val self = instruction.registerB
            method.replaceInstruction(index, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, self, 0, 0, 0, 0, shim))
            method.addInstruction(index + 1, BuilderInstruction11x(instanceGets.getValue(op), target))
        }
        in directOpcodes -> return redirectConstructor(method, index, instruction, shim)
        else -> return false
    }
    return true
}

/**
 * new-instance vX, T ... invoke-direct {vX, args}, T-><init>(args) becomes nop ... invoke-static {args}, Api.T_new;
 * move-result-object vX. Only when the new-instance is the last write of vX before the call and nothing reads vX in
 * between (as the compiler emits it); otherwise the constructor call is left and logged.
 */
private fun redirectConstructor(method: MutableMethod, index: Int, call: Instruction, shim: ImmutableMethodReference): Boolean {
    val registers = call.registerList()
    val self = registers.firstOrNull() ?: return false
    val type = (call.methodRef() as MethodReference).definingClass
    val code = method.implementation!!.instructions
    val creation = (index - 1 downTo 0).firstOrNull { i ->
        val c = code[i]
        c.opcode == Opcode.NEW_INSTANCE && (c as OneRegisterInstruction).registerA == self
    } ?: return false.also { logger.warning("Constructor of $type in ${method.definingClass}->${method.name}: no new-instance") }
    val between = (creation + 1 until index).map { code[it] }
    if (between.any { self in it.registerList() || (it as? OneRegisterInstruction)?.registerA == self } ||
        between.any { it.opcode.name.startsWith("IF_") || it.opcode.name.startsWith("GOTO") } ||
        (creation + 1..index).any { code[it].location.labels.isNotEmpty() }
    ) {
        logger.warning("Constructor of $type in ${method.definingClass}->${method.name}: unusual shape, left as is")
        return false
    }
    method.replaceInstruction(index, staticCall(call, shim, drop = 1))
    method.addInstruction(index + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, self))
    method.replaceInstruction(creation, BuilderInstruction10x(Opcode.NOP))
    return true
}

/** invoke-static of [shim] with the registers of [call], less its first [drop]. */
private fun staticCall(call: Instruction, shim: ImmutableMethodReference, drop: Int): BuilderInstruction = when (call) {
    is RegisterRangeInstruction ->
        BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, call.startRegister + drop, call.registerCount - drop, shim)

    is FiveRegisterInstruction -> {
        val r = call.registerList().drop(drop) + listOf(0, 0, 0, 0, 0)
        BuilderInstruction35c(Opcode.INVOKE_STATIC, call.registerCount - drop, r[0], r[1], r[2], r[3], r[4], shim)
    }

    else -> throw PatchException("Not an invoke: ${call.opcode}")
}
