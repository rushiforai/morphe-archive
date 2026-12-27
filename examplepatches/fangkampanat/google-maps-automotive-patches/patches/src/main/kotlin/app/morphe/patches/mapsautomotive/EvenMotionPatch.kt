package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

// Even map motion (EvenMotion has the why and the rules). In 26.11.300005.E:
// - ukl is a map's frame timer, a Choreographer callback on the main thread with the trace section
//   "ActiveFrameRateRegulator.doFrame()". Its doFrame starts with EvenMotion.frame(frame time in ns, ms between two frames);
//   the latter is the field that the timer's dump prints as "targetFrameTimeMs".
// - doFrame ends by asking the map view for a frame: its one interface call without a result (vrh.i). Both views, the
//   SurfaceView (vre) and the TextureView (vrf), pass that on to vrn.i, which starts with EvenMotion.requested(vrn). The
//   TextureView's starts with EvenMotion.textureView() before: that view ignores the times, and Maps picks one as it runs.
// - vrk is the drawing thread, the app's one caller of EGL10.eglSwapBuffers. EvenMotion.drawing(vrn) goes right after it marks
//   itself busy (AtomicBoolean.set(true), read by doFrame before it asks for another frame), EvenMotion.swap(vrn) right
//   before the swap.
// Every member is found by its shape and must be the only match; no jump may lead to an inserted call.

private const val EVEN_MOTION = "Lapp/morphe/extension/mapsautomotive/patches/EvenMotion;"
private const val TIMER_SECTION = "ActiveFrameRateRegulator.doFrame()"
private const val TIMER_INTERVAL = "  targetFrameTimeMs: "
private const val SWAP_BUFFERS = "Ljavax/microedition/khronos/egl/EGL10;->eglSwapBuffers(" +
    "Ljavax/microedition/khronos/egl/EGLDisplay;Ljavax/microedition/khronos/egl/EGLSurface;)Z"
private const val ATOMIC_BOOLEAN = "Ljava/util/concurrent/atomic/AtomicBoolean;"
private const val ANY_OBJECT = "Ljava/lang/Object;"
private val evenMotionLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.EvenMotionPatch")

@Suppress("unused")
val evenMotionPatch = bytecodePatch(
    name = "Even map motion",
    description = "Shows the map's frames at even intervals, so the map and the floating window move with fewer small jerks. " +
        "A frame may come up to 0.03 s later.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(EVEN_MOTION, "frame", listOf("J", "J"), "V")
        requireExtensionMethod(EVEN_MOTION, "textureView", emptyList(), "V")
        requireExtensionMethod(EVEN_MOTION, "requested", listOf(ANY_OBJECT), "V")
        requireExtensionMethod(EVEN_MOTION, "drawing", listOf(ANY_OBJECT), "V")
        requireExtensionMethod(EVEN_MOTION, "swap", listOf(ANY_OBJECT), "V")
        val timers = mutableListOf<Method>()
        val swaps = mutableListOf<Method>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            classDef.methods.forEach { method ->
                val code = method.steps()
                if (method.isDoFrame() && code.any { it.text() == TIMER_SECTION }) timers += method
                if (code.any { memberKey(it) == SWAP_BUFFERS }) swaps += method
            }
        }
        val timer = timers.singleOrNull() ?: uneven("expected one frame timer, found ${timers.joinToString()}")
        val run = swaps.singleOrNull() ?: uneven("expected one method that swaps buffers, found ${swaps.joinToString()}")
        val (request, textureView) = drawRequest(timer)
        hookTimer(timer)
        requireNoJump(textureView, 0)
        mutableMethodOf(textureView).addInstructions(0, "invoke-static { }, $EVEN_MOTION->textureView()V")
        hookRequest(request)
        hookDrawing(run, request.definingClass)
        IncludedFeatures.features += "even_motion"
        evenMotionLogger.info("Even map motion: timer ${timer.definingClass}, request ${request.definingClass}->${request.name}, thread ${run.definingClass}")
    }
}

private fun uneven(message: String): Nothing = throw PatchException("Even map motion: $message")
private fun Method.steps() = implementation?.instructions?.toList() ?: emptyList()
private fun Method.isDoFrame() = name == "doFrame" && returnType == "V" && parameterTypes.map { it.toString() } == listOf("J")
private fun Instruction.text() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.member() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.target() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun MethodReference.takesNothing() = returnType == "V" && parameterTypes.isEmpty()

/** The registers [this] writes. */
private fun Instruction.written(): Set<Int> {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return emptySet()
    return if (opcode.setsWideRegister()) setOf(registerA, registerA + 1) else setOf(registerA)
}

/** The drawing thread manager's method that both map views call when the timer asks for a frame, and the TextureView's. */
private fun BytecodePatchContext.drawRequest(timer: Method): Pair<Method, Method> {
    val asks = timer.steps().filter { it.opcode == Opcode.INVOKE_INTERFACE && it.target()?.takesNothing() == true }
    val ask = asks.singleOrNull()?.target() ?: uneven("expected one request in ${timer.definingClass}, found ${asks.size}")
    val views = mutableListOf<ClassDef>()
    classDefForEach { classDef -> if (ask.definingClass in classDef.interfaces) views += classDef }
    if (views.map { it.superclass }.toSet() != setOf("Landroid/view/SurfaceView;", "Landroid/view/TextureView;") || views.size != 2) {
        uneven("the map views are ${views.joinToString { "${it.type} (${it.superclass})" }}")
    }
    val requests = views.associateWith { view ->
        view.methods.singleOrNull { it.name == ask.name && it.returnType == "V" && it.parameterTypes.isEmpty() }
            ?: uneven("${view.type} has no ${ask.name}()V")
    }
    val passedTo = requests.values.map { method ->
        val calls = method.steps().filter { it.opcode == Opcode.INVOKE_VIRTUAL }
        val call = calls.singleOrNull()?.target()?.takeIf { it.takesNothing() }
            ?: uneven("$method calls ${calls.size} methods")
        call.definingClass to call.name
    }.toSet()
    val (type, name) = passedTo.singleOrNull() ?: uneven("the map views ask $passedTo")
    val request = classDefBy(type).methods.singleOrNull { it.name == name && it.returnType == "V" && it.parameterTypes.isEmpty() }
        ?: uneven("$type has no $name()V")
    return request to requests.entries.single { it.key.superclass == "Landroid/view/TextureView;" }.value
}

private fun BytecodePatchContext.hookTimer(timer: Method) {
    // The interval: the last long read from the timer before its dump prints the label.
    val intervals = classDefBy(timer.definingClass).methods.mapNotNull { method ->
        val code = method.steps()
        val label = code.indexOfFirst { it.text() == TIMER_INTERVAL }
        if (label < 0) null else code.take(label).lastOrNull { it.opcode == Opcode.IGET_WIDE }?.member()
    }
    val interval = intervals.singleOrNull()?.takeIf { it.definingClass == timer.definingClass && it.type == "J" }
        ?: uneven("expected one frame interval in ${timer.definingClass}, found $intervals")
    // p0 to p2 and two free registers below them, all within a four-bit register.
    val registers = timer.implementation!!.registerCount
    if (registers !in 5..16 || AccessFlags.STATIC.isSet(timer.accessFlags)) uneven("$timer has $registers registers")
    requireNoJump(timer, 0)
    mutableMethodOf(timer).addInstructions(
        0,
        """
            iget-wide v0, p0, ${interval.definingClass}->${interval.name}:J
            invoke-static { p1, p2, v0, v1 }, $EVEN_MOTION->frame(JJ)V
        """,
    )
}

private fun BytecodePatchContext.hookRequest(request: Method) {
    if (AccessFlags.STATIC.isSet(request.accessFlags)) uneven("$request is static")
    requireNoJump(request, 0)
    mutableMethodOf(request).addInstructions(0, "invoke-static/range { p0 .. p0 }, $EVEN_MOTION->requested($ANY_OBJECT)V")
}

/** [manager]: the class of the drawing thread's manager, whose instance the thread keeps in one register. */
private fun BytecodePatchContext.hookDrawing(run: Method, manager: String) {
    if (run.name != "run" || classDefBy(run.definingClass).superclass != "Ljava/lang/Thread;") uneven("$run is not a thread's")
    val code = run.steps()
    val swaps = code.indices.filter { memberKey(code[it]) == SWAP_BUFFERS }
    val swap = swaps.singleOrNull() ?: uneven("expected one swap in $run, found ${swaps.size}")
    val busy = (0 until swap).lastOrNull { memberKey(code[it]) == "$ATOMIC_BOOLEAN->set(Z)V" } ?: uneven("no busy mark before the swap")
    val mark = code[busy] as? FiveRegisterInstruction ?: uneven("the busy mark is not a plain call")
    val value = (0 until busy).last { mark.registerD in code[it].written() }
    val flag = (0 until busy).last { mark.registerC in code[it].written() }
    val field = code[flag].member()
    if (code[value].opcode != Opcode.CONST_4 || (code[value] as NarrowLiteralInstruction).narrowLiteral != 1 ||
        code[flag].opcode != Opcode.IGET_OBJECT || field?.definingClass != manager || field.type != ATOMIC_BOOLEAN
    ) {
        uneven("the call before the swap does not mark $manager as busy")
    }
    // doFrame asks the view, which reads the same mark: no request comes while a frame is drawn.
    val marked = "$manager->${field.name}:$ATOMIC_BOOLEAN"
    val readers = classDefBy(manager).methods.filter { method ->
        method.returnType == "Z" && method.steps().let { steps ->
            steps.any { memberKey(it) == marked } && steps.any { memberKey(it) == "$ATOMIC_BOOLEAN->get()Z" }
        }
    }
    if (readers.size != 1) uneven("expected one reader of the busy mark in $manager, found ${readers.map { it.name }}")
    val register = (code[flag] as TwoRegisterInstruction).registerB
    val between = busy + 1..swap
    if (between.any { register in code[it].written() }) uneven("v$register changes before the swap")
    val sources = between.filter { code[it].opcode == Opcode.IGET_OBJECT && code[it].member()?.definingClass == manager }
    if (sources.isEmpty() || sources.any { (code[it] as TwoRegisterInstruction).registerB != register }) {
        uneven("the swap's surface is not read from v$register")
    }
    requireNoJump(run, busy + 1)
    requireNoJump(run, swap)
    val mutable = mutableMethodOf(run)
    mutable.addInstructions(swap, "invoke-static/range { v$register .. v$register }, $EVEN_MOTION->swap($ANY_OBJECT)V")
    mutable.addInstructions(busy + 1, "invoke-static/range { v$register .. v$register }, $EVEN_MOTION->drawing($ANY_OBJECT)V")
}

private fun requireNoJump(method: Method, index: Int) {
    if (index in jumpTargets(method, method.steps())) uneven("a jump leads to index $index in $method")
}
