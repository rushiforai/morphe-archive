package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Position priority: Maps' location threads ("Location", "Sensors") and guidance threads ("NavInternal",
// "NavState") start with a higher priority. Maps starts each named thread with a runnable that reads the
// thread's priority from Maps' thread table and calls Process.setThreadPriority, logging "Hey, you don't
// have permission to set thread ..." when that fails. The priority passes through PipelinePriority just
// before that call; the runnable runs on the new thread, so the extension knows the thread by its name.
// "Sensors" is a looper thread instead (a HandlerThread subclass whose constructor passes the table's name and
// priority to HandlerThread(String, int)); there the priority passes through PipelinePriority with the name.

private const val PIPELINE_PRIORITY = "Lapp/morphe/extension/mapsautomotive/patches/PipelinePriority;"
private const val SET_THREAD_PRIORITY = "Landroid/os/Process;->setThreadPriority(I)V"
private const val NO_PERMISSION = "Hey, you don't have permission to set thread "
private const val HANDLER_THREAD = "Landroid/os/HandlerThread;"
private const val HANDLER_THREAD_INIT = "Landroid/os/HandlerThread;-><init>(Ljava/lang/String;I)V"

@Suppress("unused")
val pipelinePriorityPatch = bytecodePatch(
    name = "Position priority",
    description = "Starts Maps' position and guidance threads at a higher CPU priority, so the arrow doesn't fall behind " +
        "while another app keeps the head unit busy. A switch in the Position and arrow row in Settings.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(PIPELINE_PRIORITY, "priority", listOf("I"), "I")
        requireExtensionMethod(PIPELINE_PRIORITY, "priority", listOf("Ljava/lang/String;", "I"), "I")
        val (method, index) = threadPriorityCall()
        val register = (method.implementation!!.instructions.elementAt(index) as FiveRegisterInstruction).registerC
        mutableMethodOf(method).addInstructions(
            index,
            """
                invoke-static/range { v$register .. v$register }, $PIPELINE_PRIORITY->priority(I)I
                move-result v$register
            """,
        )
        val (looper, superCall) = looperThreadConstructor()
        val init = looper.implementation!!.instructions.elementAt(superCall) as FiveRegisterInstruction
        val name = init.registerD
        val priority = init.registerE
        if (name > 15 || priority > 15) throw PatchException("Looper thread registers too high in ${looper.definingClass}")
        mutableMethodOf(looper).addInstructions(
            superCall,
            """
                invoke-static { v$name, v$priority }, $PIPELINE_PRIORITY->priority(Ljava/lang/String;I)I
                move-result v$priority
            """,
        )
        IncludedFeatures.features += "pipeline_priority"
        addPositionArrowRow()
    }
}

private fun MethodReference.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

// Maps' thread table: the enum class that holds the thread names "LocFresh" and "NavInternal".
private fun BytecodePatchContext.threadTableClass(): String {
    val found = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        val strings = classDef.methods.flatMap { m ->
            m.implementation?.instructions?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string } ?: emptyList()
        }.toSet()
        if ("LocFresh" in strings && "NavInternal" in strings && "Location" in strings) found += classDef.type
    }
    return found.singleOrNull() ?: throw PatchException("Expected one thread table, found $found")
}

// The constructor of the HandlerThread subclass that reads its priority from the thread table (int d() of that
// class) and passes it to HandlerThread(String, int); returns it and the index of that super call.
private fun BytecodePatchContext.looperThreadConstructor(): Pair<Method, Int> {
    val table = threadTableClass()
    val found = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (classDef.superclass != HANDLER_THREAD || classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.filter { it.name == "<init>" }.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            val readsTable = code.any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                it.opcode == Opcode.INVOKE_VIRTUAL && ref != null && ref.definingClass == table && ref.returnType == "I" &&
                    ref.parameterTypes.isEmpty()
            }
            if (!readsTable) return@forEach
            val superCall = code.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT && ((it as ReferenceInstruction).reference as? MethodReference)?.signature() == HANDLER_THREAD_INIT
            }
            if (superCall >= 0) found += method to superCall
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one looper thread constructor, found ${found.joinToString { it.first.definingClass }}")
}

// The one setThreadPriority(int) call in a method that also holds Maps' "no permission" text, right after the
// move-result of the priority it sets.
private fun BytecodePatchContext.threadPriorityCall(): Pair<Method, Int> {
    val found = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            if (code.none { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == NO_PERMISSION }) return@forEach
            code.forEachIndexed { i, instruction ->
                if (instruction.opcode != Opcode.INVOKE_STATIC) return@forEachIndexed
                val ref = (instruction as ReferenceInstruction).reference as? MethodReference ?: return@forEachIndexed
                if ("${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}" != SET_THREAD_PRIORITY) return@forEachIndexed
                val register = (instruction as FiveRegisterInstruction).registerC
                val previous = code.getOrNull(i - 1) ?: return@forEachIndexed
                if (previous.opcode == Opcode.MOVE_RESULT && (previous as OneRegisterInstruction).registerA == register) {
                    found += method to i
                }
            }
        }
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one thread priority call, found ${found.joinToString { it.first.definingClass }}")
}
