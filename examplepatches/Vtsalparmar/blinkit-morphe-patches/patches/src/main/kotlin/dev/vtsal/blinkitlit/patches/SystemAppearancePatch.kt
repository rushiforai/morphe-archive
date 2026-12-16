package dev.vtsal.blinkitlit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private object FollowSystemPreference : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/internal/model/a2;",
    name = "N", parameters = emptyList(), returnType = "Z"
)

@Suppress("unused")
val defaultSystemAppearance = patch(
    name = "Default to system appearance (Lit)",
    description = "Follows your device theme by default and keeps your manual theme choice.",
    default = true
) {
    compatibleWith(Compatibility(
        name = "Blinkit Lit", packageName = "com.grofers.customerapp.lit",
        apkFileType = ApkFileType.APK, appIconColor = 0xF8CB46,
        targets = listOf(AppTarget(version = "18.43.0",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180430), isExperimental = false))
    ))
    execute {
        val m = FollowSystemPreference.method
        check(m.accessFlags == 25 && m.implementation?.registerCount == 3)
        val code = checkNotNull(m.implementation).instructions.toList()
        check(code.map { it.opcode } == listOf(
            Opcode.SGET_OBJECT, Opcode.CONST_STRING, Opcode.CONST_4, Opcode.IF_EQZ,
            Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT, Opcode.SGET_OBJECT, Opcode.IF_EQZ,
            Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT, Opcode.RETURN, Opcode.RETURN
        ))
        val key = (code[1] as ReferenceInstruction).reference as StringReference
        check(key.string == "is_follow_system")
        check((code[2] as OneRegisterInstruction).registerA == 2 &&
            (code[2] as NarrowLiteralInstruction).narrowLiteral == 0)
        listOf(0 to "a", 6 to "b").forEach { (index, name) ->
            val field = (code[index] as ReferenceInstruction).reference as FieldReference
            check(field.definingClass == "Lcom/zomato/commons/helpers/b;" &&
                field.name == name && field.type == "Landroid/content/SharedPreferences;")
        }
        listOf(4, 8).forEach { index ->
            val call = (code[index] as ReferenceInstruction).reference as MethodReference
            val registers = code[index] as FiveRegisterInstruction
            check(call.definingClass == "Landroid/content/SharedPreferences;" &&
                call.name == "getBoolean" && call.parameterTypes.map { it.toString() } ==
                listOf("Ljava/lang/String;", "Z") && call.returnType == "Z" &&
                registers.registerCount == 3 && registers.registerC == 0 &&
                registers.registerD == 1 && registers.registerE == 2)
        }
        // Both stores keep their original priority and explicit user values.
        m.replaceInstruction(2, "const/4 v2, 0x1")
        document("AndroidManifest.xml").use { markInstalled(it, "system_appearance") }
    }
}
