package app.southstar21.patches.instagram.layout.look

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.resource.resourceId
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.isOwnCode
import app.southstar21.util.reportHook
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val REPOST_ICONS = "Lapp/southstar21/extension/instagram/look/RepostIcons;"

/**
 * The feed's repost button is a keyframes animation with its colors baked in, loaded by a static
 * (Context, int) method that returns the drawable. Where the button's light file is picked, the
 * file's raw id goes to RepostIcons.loading wherever it is set, and each such call gets a call to
 * RepostIcons.loadedLast right after it with the drawable, so the extension can tint it once as it
 * is made.
 */
internal val lookRepostPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        // The light files' ids: only the method that picks between them and the dark ones (the
        // feed button's, which follows the app's mode) is hooked.
        val names = listOf("repost_light", "unrepost_light")
        if (!names.all { hasResourceId(ResourceType.RAW, it) }) {
            reportHook(LOOK_PATCH, "repost icon", false, "no raw $names")
            return@execute
        }
        val ids = names.map { resourceId(ResourceType.RAW, it).toInt() }.toSet()
        // Every file the button picks from, light and dark.
        val allIds = ids + listOf("repost_dark", "unrepost_dark")
            .filter { hasResourceId(ResourceType.RAW, it) }
            .map { resourceId(ResourceType.RAW, it).toInt() }
        val hits = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (isOwnCode(classDef.type)) return@classDefForEach
            classDef.methods.forEach { method ->
                val holds = method.implementation?.instructions?.any {
                    it.opcode in NARROW_CONSTS && (it as NarrowLiteralInstruction).narrowLiteral in ids
                } == true
                if (holds) hits += classDef to method
            }
        }
        // The loader returns Instagram's keyframes drawable: a Drawable that also listens to its animator.
        val drawables = mutableMapOf<String, Boolean>()
        fun isKeyframesDrawable(type: String) = drawables.getOrPut(type) {
            val c = classDefByOrNull(type)
            c != null && c.superclass == "Landroid/graphics/drawable/Drawable;" &&
                "Landroid/animation/ValueAnimator\$AnimatorUpdateListener;" in c.interfaces
        }
        var count = 0
        for ((classDef, method) in hits) {
            val mutable = mutableClassDefBy(classDef).methods.first {
                it.name == method.name && it.returnType == method.returnType &&
                    it.parameterTypes == method.parameterTypes
            }
            val list = mutable.instructions
            // Insertions as (index, smali), made from the last index back so each index holds.
            val inserts = mutableListOf<Pair<Int, String>>()
            val idRegisters = mutableSetOf<Int>()
            for (i in list.indices) {
                val ins = list[i]
                if (ins.opcode != Opcode.INVOKE_STATIC) continue
                val ref = (ins as ReferenceInstruction).reference as MethodReference
                if (ref.parameterTypes.map(CharSequence::toString) != listOf("Landroid/content/Context;", "I")) continue
                if (!isKeyframesDrawable(ref.returnType)) continue
                val next = list.getOrNull(i + 1) ?: continue
                if (next.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                val call = ins as FiveRegisterInstruction
                val ctx = call.registerC
                val result = (next as OneRegisterInstruction).registerA
                if (result == ctx || maxOf(ctx, call.registerD, result) > 15) continue
                // The drawable goes into the id's register and the call is a branch target, so the id
                // is handed over where it is set (below) and the drawable right after the call.
                idRegisters += call.registerD
                inserts += i + 2 to "invoke-static { v$ctx, v$result }, " +
                    "$REPOST_ICONS->loadedLast(Landroid/content/Context;Ljava/lang/Object;)V"
                count++
            }
            for (i in list.indices) {
                val ins = list[i]
                if (ins.opcode !in NARROW_CONSTS || (ins as NarrowLiteralInstruction).narrowLiteral !in allIds) continue
                val reg = (ins as OneRegisterInstruction).registerA
                if (reg in idRegisters) inserts += i + 1 to "invoke-static { v$reg }, $REPOST_ICONS->loading(I)V"
            }
            for ((index, smali) in inserts.sortedByDescending { it.first }) mutable.addInstructions(index, smali)
        }
        println("Look: repost icon hooked $count call(s) in ${hits.size} method(s)")
        reportHook(LOOK_PATCH, "repost icon", count > 0, "no loader call in ${hits.size} method(s)")
    }
}
