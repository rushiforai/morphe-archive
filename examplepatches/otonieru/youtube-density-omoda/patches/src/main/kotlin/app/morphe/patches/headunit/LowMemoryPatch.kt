package app.morphe.patches.headunit

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.util.logging.Logger

/*
 * YouTube Music on a 3 GB head unit: it reaches ~540 MB next to Maps and the voice engine, and the head unit starts
 * dropping app code and re-reading it from storage (the stutter).
 *
 * Low memory mode: every call of ActivityManager.isLowRamDevice / getMemoryClass / getLargeMemoryClass in YouTube
 * Music's own code goes through LowMemory.java (invoke-virtual -> invoke-static, same registers: the ActivityManager
 * becomes the first argument), which reports a low-memory device and a memory class of at most 128 MB (large 192).
 * In 9.35.54 that is 10 isLowRamDevice and 3 memory-class calls, among them Glide's (album art, thumbnails), whose
 * memory cache and bitmap pool are sized from exactly these. Matched by the framework methods, not YouTube Music's
 * obfuscated names, so it should survive updates. Required: at least one isLowRamDevice call.
 *
 * Normal heap (separate, optional): YouTube Music's manifest asks for largeHeap. Setting it to false caps its Java
 * heap at the head unit's normal limit (dalvik.vm.heapgrowthlimit instead of dalvik.vm.heapsize), so it collects
 * garbage sooner; Runtime.maxMemory() drops too, and the buffers sized from it (incl. Morphe's SABR read-ahead)
 * shrink with it. Bigger saving, but YouTube Music may hit an out-of-memory crash if it really needs more.
 */

private const val LOW_MEMORY_CLASS = "Lapp/morphe/extension/headunit/LowMemory;"
private const val ACTIVITY_MANAGER = "Landroid/app/ActivityManager;"
private val logger = Logger.getLogger("app.morphe.patches.headunit.LowMemoryPatch")

private val REDIRECTED = mapOf("isLowRamDevice" to "Z", "getMemoryClass" to "I", "getLargeMemoryClass" to "I")

@Suppress("unused")
val youtubeMusicLowMemoryPatch = bytecodePatch(
    name = "Low memory mode",
    description = "Tells YouTube Music the head unit is a low-memory device, so it keeps smaller image caches " +
        "(album art, thumbnails) and leaves more memory for Maps and the system. Album art may look slightly softer.",
    default = false,
) {
    compatibleWith(youtubeMusic)
    extendWith("extensions/headunit.mpe")

    execute {
        val sites = mutableListOf<Pair<Method, Int>>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
            classDef.methods.forEach { method ->
                method.implementation?.instructions?.forEachIndexed { index, instruction ->
                    if (instruction.redirectedCall() != null) sites += method to index
                }
            }
        }
        val counts = sites.groupingBy { (m, i) -> m.implementation!!.instructions.elementAt(i).redirectedCall()!!.name }.eachCount()
        if ((counts["isLowRamDevice"] ?: 0) == 0) throw PatchException("No ActivityManager.isLowRamDevice call in YouTube Music: the patch would do nothing")

        sites.groupBy({ it.first }, { it.second }).forEach { (original, indices) ->
            val method = mutableMethodOf(original)
            indices.forEach { index ->
                val call = method.implementation!!.instructions[index]
                val target = call.redirectedCall()!!
                method.replaceInstruction(index, staticCall(call, ImmutableMethodReference(LOW_MEMORY_CLASS, target.name, listOf(ACTIVITY_MANAGER), target.returnType)))
            }
        }
        logger.info("Low memory mode: replaced ${sites.size} calls $counts")
    }
}

private val normalHeapManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val apps = document.getElementsByTagName("application")
            if (apps.length == 0) throw PatchException("No <application> in YouTube Music's manifest")
            val app = apps.item(0) as org.w3c.dom.Element
            logger.info("Normal heap: android:largeHeap was '${app.getAttribute("android:largeHeap")}', now false")
            app.setAttribute("android:largeHeap", "false")
        }
    }
}

@Suppress("unused")
val youtubeMusicNormalHeapPatch = bytecodePatch(
    name = "Normal heap",
    description = "Experimental. Switches off YouTube Music's \"large heap\", so its Java memory is capped at the " +
        "head unit's normal limit and it frees memory sooner. Saves the most, but if YouTube Music needs more it " +
        "can crash with an out-of-memory error: try it yourself before giving it to others.",
    default = false,
) {
    compatibleWith(youtubeMusic)
    dependsOn(normalHeapManifestPatch)
    execute { }
}

// The writable copy of a method found while scanning (same as in the Maps patches).
private fun BytecodePatchContext.mutableMethodOf(method: Method) =
    mutableClassDefBy(method.definingClass).methods.single {
        it.name == method.name && it.returnType == method.returnType && it.parameterTypes == method.parameterTypes
    }

private fun Instruction.redirectedCall(): MethodReference? {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (reference.definingClass != ACTIVITY_MANAGER || reference.parameterTypes.isNotEmpty()) return null
    return reference.takeIf { REDIRECTED[it.name] == it.returnType }
}

private fun staticCall(call: Instruction, reference: MethodReference): BuilderInstruction = when (call) {
    is FiveRegisterInstruction -> BuilderInstruction35c(
        Opcode.INVOKE_STATIC, call.registerCount, call.registerC, call.registerD,
        call.registerE, call.registerF, call.registerG, reference,
    )
    is RegisterRangeInstruction -> BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, call.startRegister, call.registerCount, reference)
    else -> throw PatchException("Unexpected call instruction ${call.opcode}")
}
