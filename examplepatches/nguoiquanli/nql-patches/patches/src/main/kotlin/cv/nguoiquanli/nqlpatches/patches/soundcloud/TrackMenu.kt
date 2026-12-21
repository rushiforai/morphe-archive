package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TRACK_BASE = "Lcom/soundcloud/android/features/bottomsheet/track/TrackMenuItem;"

// Resolve once per patch session. Both custom menu rows call the same superclass.
internal val menuAbiPatch = bytecodePatch {
    dependsOn(soundCloudExtension)
    execute {
        val constructors = classDefBy(TRACK_BASE).methods.filter { it.name == "<init>" }
            .map { it.parameterTypes.joinToString("") }
        if ("IIZLjava/lang/Integer;Ljava/lang/Integer;I" in constructors) return@execute
        if ("IIIZ" !in constructors) throw PatchException("Unknown TrackMenuItem constructor")
        for (row in listOf("SleepTimerMenuItem", "AdvancedAudioMenuItem")) {
            val method = mutableClassDefBy("Lcv/nguoiquanli/nqlpatches/extension/soundcloud/$row;").methods.single { it.name == "<init>" }
            val insns = method.instructions.toList()
            val index = insns.indices.single { i ->
                val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == TRACK_BASE && ref.name == "<init>"
            }
            val call = insns[index] as? RegisterRangeInstruction
                ?: throw PatchException("Expected a range invocation in $row")
            val first = call.startRegister
            require(call.registerCount == 7 && first + 4 < 256)
            // Old ABI: receiver, title, icon, default mask, boolean. Reuse outgoing registers.
            method.replaceInstruction(index, "invoke-direct/range {v$first .. v${first+4}}, $TRACK_BASE-><init>(IIIZ)V")
            method.addInstructions(index, "const/16 v${first+3}, 0xc\nconst/16 v${first+4}, 0x0")
        }
    }
}


internal fun BytecodePatchContext.trackMapper(): app.morphe.patcher.util.proxy.mutableTypes.MutableMethod {
    val prefix = "Lcom/soundcloud/android/features/bottomsheet/track/TrackBottomSheetDataMapper"
    val known = "$prefix\$from\$1\$3;"
    fun resolve(type: String) = mutableClassDefBy(type).methods.singleOrNull { method ->
        method.returnType == "Ljava/lang/Object;" && method.implementation != null &&
            method.instructions.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    (it as? ReferenceInstruction)?.reference.toString().endsWith("TrackMenuItem\$AddToPlaylist;")
            }
    }
    if (classDefByOrNull(known) != null) resolve(known)?.let { return it }
    // Kotlin lambda numbering changes independently of the menu logic.
    val candidates = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(prefix) && cls.type != known) candidates.add(cls.type)
    }
    return candidates.mapNotNull(::resolve).singleOrNull()
        ?: throw PatchException("Expected one track menu mapper")
}

internal data class MenuAppend(val index: Int, val list: Int, val itemFirst: Boolean) {
    fun args(item: Int) = if (itemFirst) "v$item, v$list" else "v$list, v$item"
}

internal fun findMenuAppend(code: List<Instruction>, anchor: Int, item: Int): MenuAppend {
    val obj = "Ljava/lang/Object;"
    val collection = "Ljava/util/Collection;"
    for (i in anchor + 1..minOf(anchor + 16, code.lastIndex)) {
        val call = code[i] as? FiveRegisterInstruction ?: continue
        if (call.opcode != Opcode.INVOKE_STATIC || call.registerCount != 2) continue
        val ref = (call as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (!ref.definingClass.startsWith("Lkotlin/collections/CollectionsKt")) continue
        val first = when (ref.parameterTypes.map { it.toString() }) {
            listOf(obj, collection) -> true
            listOf(collection, obj) -> false
            else -> continue
        }
        if ((if (first) call.registerC else call.registerD) != item) continue
        val list = if (first) call.registerD else call.registerC
        val result = code.getOrNull(i + 1) as? OneRegisterInstruction ?: continue
        if (list != item && result.opcode == Opcode.MOVE_RESULT_OBJECT && result.registerA == list)
            return MenuAppend(i, list, first)
    }
    throw PatchException("Cannot identify track menu append registers")
}

internal data class MenuClick(val owner: String, val item: Int, val haptic: Int, val fragment: Int)

// R8 may load captures before the branch, or interleave each cast with an iget.
internal fun BytecodePatchContext.menuClick(): MenuClick {
    val fragment = "Lcom/soundcloud/android/features/bottomsheet/track/TrackBottomSheetFragment;"
    val haptic = "Landroidx/compose/ui/hapticfeedback/HapticFeedback;"
    val matches = mutableListOf<MenuClick>()
    classDefForEach { cls ->
        for (method in cls.methods) {
            if (method.name != "invoke" || method.parameterTypes.isNotEmpty() ||
                method.returnType != "Ljava/lang/Object;") continue
            val code = method.implementation?.instructions?.toList() ?: continue
            fun cast(i: Int) = (code.getOrNull(i) as? ReferenceInstruction)
                ?.takeIf { it.opcode == Opcode.CHECK_CAST }?.reference?.toString()
            for (i in code.indices) {
                if (cast(i) != TRACK_BASE) continue
                if (cast(i+1) == fragment && cast(i+2) == haptic) {
                    matches += MenuClick(cls.type, i, i+2, i+1)
                } else if (cast(i+2) == haptic && cast(i+4) == fragment &&
                    code[i+1].opcode == Opcode.IGET_OBJECT && code[i+3].opcode == Opcode.IGET_OBJECT) {
                    matches += MenuClick(cls.type, i, i+2, i+4)
                }
            }
        }
    }
    return matches.singleOrNull() ?: throw PatchException("Expected one track menu handler, found ${matches.size}")
}
