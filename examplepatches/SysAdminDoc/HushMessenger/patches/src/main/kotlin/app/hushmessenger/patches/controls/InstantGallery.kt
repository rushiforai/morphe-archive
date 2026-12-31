package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val INSTANT_GALLERY = "instant_gallery"
internal const val INSTANT_PICK_ACTIVITY = "app.hushmessenger.extension.InstantPickActivity"

/** What the capture helper logs when copying the photo runs out of memory. Nothing else in Messenger logs it. */
internal const val INSTANT_PHOTO_COPY = "photo_copy"

private const val INSTANT_BITMAP = "Landroid/graphics/Bitmap;"
private const val INSTANT_EXCEPTION = "Ljava/lang/Exception;"
private const val INSTANT_SHUTTER_CALL = "Lapp/hushmessenger/extension/InstantGallery;->shutter(Ljava/lang/Object;Ljava/lang/Object;)I"
private const val INSTANT_ANSWER_CALL = "Lapp/hushmessenger/extension/InstantGallery;->answer(Ljava/lang/Object;)I"
private const val INSTANT_FRAME_CALL = "Lapp/hushmessenger/extension/InstantGallery;->frame(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;"
private const val INSTANT_RING_CALL = "Lapp/hushmessenger/extension/InstantGalleryButton;->ring(Landroid/view/View;)V"

/** #427: the Instants shutter, a FrameLayout that keeps its real name in every 591 build. */
internal const val INSTANT_RING = "Lcom/facebook/messaging/quicksnap/creation/ui/ImmersiveCenterRing;"
private val INSTANT_STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val INSTANT_INSTANCE_CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)
private val INSTANT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

private fun instantChanged(detail: String): Nothing =
    throw PatchException("Messenger controls: the Instants camera moved ($detail)")

private fun Instruction.instantArguments(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private fun Method.instantParams() = parameterTypes.map { it.toString() }

/**
 * The capture callback's call into its helper. 589's Instants camera hands its result to an instance method, void and
 * taking that one object, which hands the result and itself on to a static helper of its own class, (result, owner,
 * boolean). 590 drops the boolean. The callback's class is the capture listener the shutter and the sender build.
 */
internal fun Method.instantHelperCall(): MethodReference? {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "V" || parameterTypes.size != 1) return null
    val resultType = instantParams().single()
    if (!resultType.startsWith("L")) return null
    val code = implementation?.instructions ?: return null
    val handed = listOf(parameterRegister(1), parameterRegister(0))
    return code.mapNotNull { call ->
        val method = (call as? ReferenceInstruction)?.reference as? MethodReference
        method?.takeIf {
            call.opcode in INSTANT_STATIC_CALLS && it.definingClass == definingClass &&
                it.parameterTypes.map { type -> type.toString() }.let { types -> types == listOf(resultType, definingClass, "Z") || types == listOf(resultType, definingClass) } &&
                call.instantArguments().take(2) == handed
        }
    }.distinctBy { it.toString() }.singleOrNull()
}

/**
 * The helper's call into the frame builder. The helper is static, logs "photo_copy" when copying the photo runs out of
 * memory, and hands the result, first, to one static method returning an object, inside a try whose handler takes an
 * Exception: Messenger's own drop of a capture it couldn't use, where a gallery back-out lands from the builder's read.
 */
internal fun Method.instantBuilderCall(): MethodReference? {
    val params = instantParams()
    if (!AccessFlags.STATIC.isSet(accessFlags) || params.size !in 2..3 || params[1] != definingClass || params.getOrNull(2).let { it != null && it != "Z" }) return null
    val code = implementation?.instructions?.toList() ?: return null
    if (code.none { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == INSTANT_PHOTO_COPY }) return null
    val result = parameterRegister(0)
    val addresses = IntArray(code.size + 1).also { for (i in code.indices) it[i + 1] = it[i] + code[i].codeUnits }
    return code.indices.mapNotNull { at ->
        val call = code[at]
        val method = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (call.opcode !in INSTANT_STATIC_CALLS || method == null || !method.returnType.startsWith("L") ||
            method.parameterTypes.firstOrNull()?.toString() != params[0]) return@mapNotNull null
        val first = call.instantArguments().firstOrNull() ?: return@mapNotNull null
        // Redex copies the result into the call's range on the instruction before it.
        val previous = code.getOrNull(at - 1)
        val handed = first == result || (previous != null && previous.opcode in INSTANT_MOVES &&
            (previous as TwoRegisterInstruction).registerA == first && previous.registerB == result)
        val caught = implementation!!.tryBlocks.any { block ->
            addresses[at] in block.startCodeAddress until block.startCodeAddress + block.codeUnitCount &&
                block.exceptionHandlers.any { it.exceptionType == INSTANT_EXCEPTION || it.exceptionType == null }
        }
        method.takeIf { handed && caught }
    }.distinctBy { it.toString() }.singleOrNull()
}

/** The frame builder's shape: static, handed an object first, returning one. */
private fun Method.isInstantFrameBuilder() = AccessFlags.STATIC.isSet(accessFlags) && implementation != null &&
    returnType.startsWith("L") && instantParams().firstOrNull()?.startsWith("L") == true

/** Where a frame read ends, so the swap goes in at [at], and the register the frame is in there. */
internal data class InstantFrameRead(val at: Int, val register: Int)

/**
 * Each place the frame builder reads the camera's photo out of the result it was handed. Every 589 build calls the
 * result's own no-argument getter and casts what it hands back to a Bitmap; 588's arm64 builds called a static getter
 * handed only the result that returns a Bitmap, which Redex may bring back.
 */
internal fun Method.instantFrameReads(): List<InstantFrameRead> {
    if (!isInstantFrameBuilder()) return emptyList()
    val code = implementation!!.instructions.toList()
    val result = parameterRegister(0)
    val resultType = instantParams().first()
    val reads = mutableListOf<InstantFrameRead>()
    for ((index, call) in code.withIndex()) {
        val method = (call as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (call.instantArguments() != listOf(result)) continue
        val moved = code.getOrNull(index + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction ?: continue
        val register = moved.registerA
        val getter = call.opcode in INSTANT_STATIC_CALLS && method.returnType == INSTANT_BITMAP &&
            method.parameterTypes.map { it.toString() } == listOf(resultType)
        if (getter) {
            reads += InstantFrameRead(index + 2, register)
            continue
        }
        if (call.opcode !in INSTANT_INSTANCE_CALLS || method.definingClass != resultType || method.parameterTypes.isNotEmpty() ||
            method.returnType != "Ljava/lang/Object;") continue
        val cast = code.getOrNull(index + 2)
        if (cast?.opcode == Opcode.CHECK_CAST && (cast as OneRegisterInstruction).registerA == register &&
            (cast as ReferenceInstruction).reference.toString() == INSTANT_BITMAP) reads += InstantFrameRead(index + 3, register)
    }
    return reads
}

/** The capture callbacks whose own class holds the helper they call. */
internal val instantCaptures = methodCheck { cls, method ->
    method.instantHelperCall()?.toString()?.let { helper -> cls.methods.any { it.hookId() == helper && it.instantBuilderCall() != null } } == true
}

/** Instance methods shaped like the Instants sender, (Bitmap, object) answering a boolean. Read only by their shape here. */
internal val instantSenderShapes = methodCheck { _, method ->
    !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" && method.implementation != null &&
        method.instantParams().let { it.size == 2 && it[0] == INSTANT_BITMAP && it[1].startsWith("L") }
}

private fun Method.buildsInstantListener(listener: String) = implementation?.instructions?.any {
    it.opcode == Opcode.NEW_INSTANCE && (it as ReferenceInstruction).reference.toString() == listener
} == true

private fun Method.callsInstantHelper(helper: String) = implementation?.instructions?.any {
    it.opcode in INSTANT_STATIC_CALLS && ((it as ReferenceInstruction).reference as? MethodReference)?.toString() == helper
} == true

/**
 * #375: the sender, the one method that builds a capture listener and hands a Bitmap and a photo operation straight to
 * the listener's helper. Messenger runs it to answer a waiting photo with a frame of the camera's preview when the camera
 * closes, and the extension runs it with the pick. The shutter is the one other method of its class that builds a
 * listener, takes that operation and returns nothing: it starts the camera's capture, and never calls the helper itself.
 */
internal fun findInstantSites(classes: Iterable<ClassDef>, listener: String, helper: String): Pair<Method, Method>? {
    val sender = instantSenderShapes.sites(classes).map { it.second }
        .filter { it.definingClass != listener && it.buildsInstantListener(listener) && it.callsInstantHelper(helper) }.singleOrNull() ?: return null
    val operation = sender.instantParams()[1]
    val shutter = classes.classesByType()[sender.definingClass]?.methods?.toList().orEmpty().filter {
        it !== sender && !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && operation in it.instantParams() &&
            it.buildsInstantListener(listener) && !it.callsInstantHelper(helper)
    }.singleOrNull() ?: return null
    return shutter to sender
}

/**
 * #427: the shutter ring's onLayout, the framework's override: an instance method with code taking (ZIIII) and
 * returning nothing. The gallery button is put beside the ring from here.
 */
internal fun Method.isInstantRingLayout() = definingClass == INSTANT_RING && name == "onLayout" &&
    instantParams() == listOf("Z", "I", "I", "I", "I") && returnType == "V" && !AccessFlags.STATIC.isSet(accessFlags) &&
    !AccessFlags.ABSTRACT.isSet(accessFlags) && implementation != null

/**
 * The shutter, the sender, the frame builder their listener's helper calls, and the shutter ring's onLayout. Nothing
 * unless every capture callback names one listener and all four are in [classes]: the gallery needs the hold at the
 * shutter, the gate at the sender and the drop at the photo read, and its button needs the ring.
 */
internal fun findInstantGallery(classes: Iterable<ClassDef>): List<Method> {
    val captures = instantCaptures.sites(classes)
    if (captures.isEmpty()) return emptyList()
    val (listener, helper) = captures.map { (cls, capture) -> cls.type to capture.instantHelperCall().toString() }.distinct().singleOrNull()
        ?: return emptyList()
    val builder = captures.first().first.methods.first { it.hookId() == helper }.instantBuilderCall().toString()
    val types = classes.classesByType()
    val frame = types[builder.substringBefore("->")]?.methods?.singleOrNull { it.hookId() == builder }
        ?: return emptyList()
    val (shutter, sender) = findInstantSites(classes, listener, helper) ?: return emptyList()
    val ring = types[INSTANT_RING]?.methods?.singleOrNull { it.isInstantRingLayout() } ?: return emptyList()
    return listOf(shutter, sender, frame, ring)
}

/** The sender's shape: an instance method taking a Bitmap and the photo operation and answering a boolean. */
private fun Method.isInstantSender() = !AccessFlags.STATIC.isSet(accessFlags) && returnType == "Z" &&
    instantParams().let { it.size == 2 && it[0] == INSTANT_BITMAP && it[1].startsWith("L") }

/** The register word of the first parameter of type [type], counting `this` as p0, or null when there's none. */
private fun Method.instantParameterWord(type: String): Int? {
    var word = 1
    for (param in instantParams()) {
        if (param == type) return word
        word += if (param == "J" || param == "D") 2 else 1
    }
    return null
}

/**
 * The shutter and the sender take an entry check: two locals neither has used yet when it starts, and nothing landing
 * on its first instruction. The frame builder takes a check after each of its 1 to 4 photo reads, none of them a
 * landing. Each read is a frame builder's (the static hook) and is returned. The other two return none. The ring's
 * onLayout takes a call at its start, which needs no local, and returns none either.
 */
internal fun MutableMethod.validateInstantGallery(): List<InstantFrameRead> {
    if (definingClass == INSTANT_RING) {
        if (!isInstantRingLayout()) instantChanged("${hookId()} isn't the shutter ring's onLayout")
        if (0 in jumpTargets()) instantChanged("a branch to the start of ${hookId()}")
        return emptyList()
    }
    if (AccessFlags.STATIC.isSet(accessFlags)) {
        val reads = instantFrameReads()
        if (reads.isEmpty() || reads.size > 4) instantChanged("${reads.size} photo reads in ${hookId()}")
        val size = implementation!!.instructions.count()
        val landings = jumpTargets()
        for (read in reads) if (read.at in landings || read.at >= size) instantChanged("a branch to a photo read in ${hookId()}")
        return reads
    }
    if (!isInstantSender() && (returnType != "V" || instantParams().none { it.startsWith("L") })) instantChanged("${hookId()} isn't the shutter or the sender")
    validateScratch()
    val words = instantParams().sumOf { if (it == "J" || it == "D") 2 else 1 } + 1
    // Two locals for the entry check, which runs before the method has put anything in them.
    if (implementation!!.registerCount - words < 2) instantChanged("too few registers in ${hookId()}")
    if (0 in jumpTargets()) instantChanged("a branch to the start of ${hookId()}")
    return emptyList()
}

/**
 * With the switch on, the shutter first asks the extension, which holds the photo operation and opens the gallery
 * before the camera takes anything, then hands the pick to the sender. The sender first asks the extension too, which
 * keeps the held operation from the frame of the camera's preview Messenger answers it with as the camera closes. Each
 * photo read in the frame builder goes through the extension, which throws on a back-out, into the helper's own drop.
 * Off, Pause, safe mode and every other operation run as Messenger wrote them. [siblings] are the control's other hooks,
 * where the shutter finds the sender's operation type. The ring hands itself to the extension each time it's laid out,
 * before its own layout, for the gallery button beside it (#427).
 */
internal fun MutableMethod.injectInstantGallery(siblings: List<Method>) {
    val reads = validateInstantGallery()
    if (definingClass == INSTANT_RING) {
        addInstructions(0, "invoke-static/range {p0 .. p0}, $INSTANT_RING_CALL")
        return
    }
    if (AccessFlags.STATIC.isSet(accessFlags)) {
        // Bottom up, so the earlier indexes stay where they were read.
        for (read in reads.sortedByDescending { it.at }) {
            addInstructions(read.at, """
                invoke-static/range {v${read.register} .. v${read.register}}, $INSTANT_FRAME_CALL
                move-result-object v${read.register}
            """.trimIndent())
        }
        return
    }
    if (isInstantSender()) {
        addInstructionsWithLabels(0, """
            move-object/from16 v0, p${instantParameterWord(instantParams()[1])}
            invoke-static {v0}, $INSTANT_ANSWER_CALL
            move-result v0
            if-eqz v0, :stock_send
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("stock_send", getInstruction(0)))
        return
    }
    val operation = siblings.singleOrNull { it.isInstantSender() }?.instantParams()?.get(1)
    val word = operation?.let { instantParameterWord(it) } ?: instantChanged("${hookId()} takes no photo operation")
    addInstructionsWithLabels(0, """
        move-object/from16 v0, p0
        move-object/from16 v1, p$word
        invoke-static {v0, v1}, $INSTANT_SHUTTER_CALL
        move-result v0
        if-eqz v0, :stock_capture
        return-void
    """.trimIndent(), ExternalLabel("stock_capture", getInstruction(0)))
}

/**
 * Declares the pick screen, since Messenger's launcher only starts Messenger's own screens, and a photo pick among what
 * Messenger looks for in other apps: Android hides them from Messenger unless its manifest names one.
 */
internal fun Document.addInstantGallery() {
    val root = documentElement ?: throw PatchException("Messenger controls: the manifest has no root")
    val application = getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Messenger controls: expected one application")
    application.appendChild(createElement("activity").also { screen ->
        listOf("name" to INSTANT_PICK_ACTIVITY, "exported" to "false", "excludeFromRecents" to "true",
            "theme" to "@android:style/Theme.Translucent.NoTitleBar",
            "configChanges" to "orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden")
            .forEach { (name, value) -> screen.setAttribute("android:$name", value) }
    })
    val children = root.childNodes
    val queries = (0 until children.length).map { children.item(it) }.filterIsInstance<Element>().firstOrNull { it.tagName == "queries" }
        ?: createElement("queries").also { root.appendChild(it) }
    val intent = createElement("intent")
    intent.appendChild(createElement("action").also { it.setAttribute("android:name", "android.intent.action.PICK") })
    intent.appendChild(createElement("data").also { it.setAttribute("android:mimeType", "image/*") })
    queries.appendChild(intent)
}
