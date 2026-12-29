/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.morphe.patches.tiktok.misc.absettings

import app.morphe.patches.tiktok.shared.discovery.TikTokFingerprint as Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// Identifies a group in the patch table, never an APK class name.
internal const val APP_AB_DESCRIPTOR = "app-ab"
internal const val APP_AB_INT_METHOD = "LJFF"
internal const val APP_AB_INT_KEY_REGISTER = "p3"
internal val APP_AB_INT_PARAMETERS = listOf("I", "I", "Ljava/lang/String;", "Z")

/**
 * TikTok obfuscates the App-AB implementation class and method names between
 * releases. The typed getter family is much more stable than those names, so
 * identify the class by the complete group of primitive/string getter
 * signatures instead of relying on the descriptor alone.
 */
private fun ClassDef.hasAppAbTypedGetterFamily(): Boolean {
    fun has(returnType: String, parameters: List<String>) = methods.count { method ->
        method.returnType == returnType && method.parameterTypes == parameters &&
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null
    } == 1

    return has("D", listOf("D", "I", "Ljava/lang/String;", "Z")) &&
        has("Z", listOf("I", "Ljava/lang/String;", "Z", "Z")) &&
        has("F", listOf("I", "Ljava/lang/String;", "Z", "F")) &&
        has("I", APP_AB_INT_PARAMETERS) &&
        has("J", listOf("I", "J", "Ljava/lang/String;", "Z")) &&
        has("Ljava/lang/String;", listOf("I", "Ljava/lang/String;", "Ljava/lang/String;", "Z"))
}

internal fun Method.isRawAbGetter() = returnType == "Ljava/lang/Object;" &&
    parameterTypes == listOf("Ljava/lang/String;", "Z") &&
    !AccessFlags.STATIC.isSet(accessFlags) && implementation != null

/** Since 47.x the second reader has the same six typed getters, without a raw getter. */
internal fun BytecodePatchContext.appAbOwners(): List<String> {
    val main = AppAbIntBoundaryFingerprint.method.definingClass
    val owners = mutableListOf(main)
    classDefForEach { owner ->
        if (owner.type != main && owner.hasAppAbTypedGetterFamily()) {
            if (owner.methods.any { it.isRawAbGetter() }) {
                throw PatchException("App AB: two primary owners $main and ${owner.type}")
            }
            owners.add(owner.type)
        }
    }
    app.morphe.patches.tiktok.shared.discovery.blueItInfo("[BlueIT AB] typed readers: $owners")
    return owners
}

/** Use low locals only when the key or value would overflow a 4-bit invoke operand. */
internal fun Method.keyedReturnCall(key: String, result: Int, call: String): String {
    val localCount = implementation!!.registerCount - numberOfParameterRegisters
    val keyIndex = localCount + key.removePrefix("p").toInt()
    val wide = returnType == "J" || returnType == "D"
    val last = if (wide) result + 1 else result
    if (keyIndex in result..last) throw PatchException("App AB: return overwrites key in $this")
    if (keyIndex <= 15 && last <= 15) {
        val resultArgs = if (wide) "v$result, v$last" else "v$result"
        return "invoke-static {$key, $resultArgs}, $call"
    }
    val move = when {
        wide -> "move-wide"
        returnType.startsWith("L") || returnType.startsWith("[") -> "move-object"
        else -> "move"
    }
    val size = if (wide) 3 else 2
    val base = (0..minOf(localCount - size, 15 - size + 1)).firstOrNull {
        it + size <= result || it > last
    } ?: throw PatchException("App AB: no free return locals in $this")
    return """
        move-object/from16 v$base, $key
        $move/from16 v${base + 1}, v$result
        invoke-static/range {v$base .. v${base + size - 1}}, $call
    """.trimIndent()
}

internal object AppAbIntBoundaryFingerprint : Fingerprint(
    returnType = "I",
    parameters = APP_AB_INT_PARAMETERS,
    custom = { method, classDef ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null &&
            classDef.hasAppAbTypedGetterFamily() && classDef.methods.any { it.isRawAbGetter() }
    },
)

internal fun BytecodePatchContext.hookAppAbIntBoundary(
    extensionDescriptor: String,
    extensionMethod: String,
) {
    for (owner in appAbOwners()) {
        val getter = mutableClassDefBy(owner).methods.single {
            it.returnType == "I" && it.parameterTypes == APP_AB_INT_PARAMETERS &&
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        }
        val returns = getter.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .map { it.index }
        if (returns.isEmpty()) throw PatchException("App AB: no int returns on $owner")
        for (index in returns.asReversed()) {
            val register = getter.getInstruction<OneRegisterInstruction>(index).registerA
            val call = getter.keyedReturnCall(
                APP_AB_INT_KEY_REGISTER,
                register,
                "$extensionDescriptor->$extensionMethod(Ljava/lang/String;I)I",
            )
            getter.addInstructionsAtControlFlowLabel(index, "$call\nmove-result v$register")
        }
    }
}
