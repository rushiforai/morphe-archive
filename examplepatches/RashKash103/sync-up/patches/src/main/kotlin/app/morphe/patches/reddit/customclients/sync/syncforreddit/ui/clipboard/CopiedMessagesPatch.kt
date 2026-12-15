package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.clipboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/clipboard/CopiedMessages;"

/** Sync's helper for saying something in passing, and the three ways it is called. */
private const val MESSAGES = "Lgb/p;"

private val SAYINGS = mapOf(
    "c" to "(Landroid/content/Context;Ljava/lang/String;)V",
    "d" to "(Ljava/lang/String;)V",
    "e" to "(Ljava/lang/String;Landroid/content/Context;)V",
)

@Suppress("unused")
val copiedMessagesPatch = bytecodePatch(
    name = "Let Android say what was copied",
    description = "Drops Sync's own message after copying something on Android 13 and later, " +
            "which show their own.",
    default = true,
) {
    category("5. Interface")

    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(*SAYINGS.map { (name, shape) ->
            "$EXTENSION_CLASS_DESCRIPTOR->$name$shape"
        }.toTypedArray())
        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // Every method that tells the reader it copied something. Found by what it says rather
        // than by name, since the names are the minifier's and there are several of them.
        val copying = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val says = method.implementation?.instructions?.any {
                    it.opcode == Opcode.CONST_STRING &&
                        it.getReference<StringReference>()?.string?.lowercase()?.let { words ->
                            words.contains("copied to clipboard") || words.startsWith("text copied")
                        } == true
                } == true
                if (says) copying += classDef.type to method.name + method.parameterTypes.joinToString("", "(", ")") + method.returnType
            }
        }
        if (copying.isEmpty()) {
            throw PatchException("Sync no longer says it copied something")
        }

        var replaced = 0
        copying.forEach { (type, signature) ->
            val classDef = mutableClassDefBy(type)
            val method = classDef.methods.first {
                it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType == signature
            }
            method.implementation!!.instructions.toList().withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.let { called ->
                        called.definingClass == MESSAGES && SAYINGS[called.name] ==
                            called.parameterTypes.joinToString("", "(", ")") + called.returnType
                    } == true
            }.forEach { (at, instruction) ->
                val call = instruction as FiveRegisterInstruction
                val called = instruction.getReference<MethodReference>()!!
                val registers = listOf(call.registerC, call.registerD).take(call.registerCount)
                    .joinToString(", ") { "v$it" }
                method.replaceInstruction(
                    at,
                    "invoke-static { $registers }, " +
                        "$EXTENSION_CLASS_DESCRIPTOR->${called.name}${SAYINGS[called.name]}",
                )
                replaced++
            }
        }
        if (replaced == 0) {
            throw PatchException("Sync no longer says it copied something through its own helper")
        }
    }
}
