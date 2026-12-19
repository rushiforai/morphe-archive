package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference

internal object PremiumEdits {
    data class Symbols(
        val settingsType: String,
        val tier: String,
        val proType: String,
        val continuation: String,
        val tierGetter: String,
        val purchaseGetter: String,
        val writers: List<Pair<String, String>>,
    )

    fun apply(classBy: (String) -> MutableClass, symbols: Symbols) {
        val settingsType = symbols.settingsType
        val tier = symbols.tier
        val proType = symbols.proType
        val settings = classBy(settingsType)
        val getters = listOf(Triple(symbols.tierGetter, "g1", tier), Triple(symbols.purchaseGetter, "h1", proType)).map { (name, field, type) ->
            val method = settings.exactMethod(name, emptyList(), type)
            val body = method.implementation ?: throw PatchException("Missing StepsApp tier getter body.")
            val references = body.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            if (body.registerCount != 2 || body.instructions.size != 17 ||
                body.instructions.first().opcode != Opcode.IGET ||
                references.firstOrNull()?.toString() != "$settingsType->$field:I" ||
                references.drop(1).map { it.toString() } != listOf("e", "v", "i", "e", "w").map { "$type->$it:$type" }) {
                throw PatchException("StepsApp $name getter differs from the analyzed tier conversion.")
            }
            method to type
        }
        // Preserve coroutine bodies and billing refresh completion while normalizing incoming state.
        val writers = symbols.writers.map { (type, name) ->
            val owner = classBy(type)
            val method = owner.exactMethod(name, listOf(tier, proType, symbols.continuation), "Ljava/lang/Object;")
            val body = method.implementation ?: throw PatchException("Missing StepsApp entitlement writer body.")
            if (body.registerCount !in 4..255 || body.instructions.firstOrNull()?.opcode == Opcode.SGET_OBJECT) {
                throw PatchException("StepsApp entitlement writer is already modified or has an unexpected body.")
            }
            method
        }
        getters.forEach { (method, type) ->
            val body = MutableMethodImplementation(1)
            body.addInstruction(BuilderInstruction21c(Opcode.SGET_OBJECT, 0, ImmutableFieldReference(type, "v", type)))
            body.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
            settings.replaceBody(method, body)
        }
        writers.forEach { method ->
            val body = method.implementation!!
            body.addInstruction(0, BuilderInstruction21c(Opcode.SGET_OBJECT, body.registerCount - 3,
                ImmutableFieldReference(tier, "v", tier)))
            body.addInstruction(1, BuilderInstruction21c(Opcode.SGET_OBJECT, body.registerCount - 2,
                ImmutableFieldReference(proType, "v", proType)))
        }
    }
}
