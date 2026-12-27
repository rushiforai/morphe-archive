package io.github.slyakotdev.patches.childgrowthtracker.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * The app is R8-obfuscated, so class and field names change with every release. The names stored on
 * the device (DataStore preference keys) cannot change, so everything here is located through them.
 */

/** Smali reference of every preference constant, by its DataStore key (e.g. `purch_adfree`). */
private fun preferenceFields(): Map<String, FieldReference> {
    val preferencesClass = classDefByStrings("purch_adfree").single()
    val fields = mutableMapOf<String, FieldReference>()
    var key: String? = null

    preferencesClass.methods.single { it.name == "<clinit>" }.implementation!!.instructions.forEach { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        when {
            reference is StringReference -> key = reference.string
            instruction.opcode == Opcode.SPUT_OBJECT && reference is FieldReference ->
                key?.let { fields[it] = reference }
        }
    }
    return fields
}

/**
 * Reader for a DataStore preference, `static Object c(Preferences, PreferenceKey)`.
 *
 * Every preference flow and one-shot read in the app ends up here, which makes it the single point
 * where a stored value can be overridden without touching storage.
 */
private fun preferenceReader(keyType: String): MutableMethod {
    fun isReader(method: Method, classDef: ClassDef) =
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType == "Ljava/lang/Object;" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[1].toString() == keyType &&
            classDef.type != keyType

    val readerClass = classDefBy { classDef -> classDef.methods.any { isReader(it, classDef) } }
    return mutableClassDefBy(readerClass).methods.single { isReader(it, readerClass) }
}

/** Runs [returnValue] (which must return an object) whenever one of the preferences [keys] is read. */
internal fun overridePreferences(keys: List<String>, returnValue: String) {
    val fields = preferenceFields()
    val references = keys.map { key ->
        fields[key] ?: error("Preference '$key' was not found")
    }

    // Built as one compare per key, so that several patches can each prepend their own block.
    val branches = references.joinToString("\n") { field ->
        """
            sget-object t0, ${field.definingClass}->${field.name}:${field.type}
            if-eq p1, t0, :override
        """.trimIndent()
    }

    preferenceReader(references.first().type).addInstructions(
        0,
        """
            $branches
            goto :not_overridden
            :override
            $returnValue
            :not_overridden
            nop
        """,
    )
}

/** Makes every read of the boolean preferences [keys] return [value]. */
internal fun overrideBooleanPreferences(value: Boolean, vararg keys: String) = overridePreferences(
    keys.toList(),
    """
        sget-object p0, Ljava/lang/Boolean;->${if (value) "TRUE" else "FALSE"}:Ljava/lang/Boolean;
        return-object p0
    """,
)
