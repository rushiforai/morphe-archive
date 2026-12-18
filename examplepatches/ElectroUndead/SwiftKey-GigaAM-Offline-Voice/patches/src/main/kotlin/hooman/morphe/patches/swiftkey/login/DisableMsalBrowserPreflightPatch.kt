package hooman.morphe.patches.swiftkey.login

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// Stock SwiftKey first runs its own MSAL pre-flight: it resolves the default
// browser and only continues when that browser is on the MSAL safelist
// (original package names such as Edge/Chrome). Any other default browser
// (e.g. Jelly) aborts sign-in locally, before Microsoft is ever contacted.
// The decision joins at a single `instance-of Lx30/b;` (failure descriptor)
// followed by `if-eqz` to the real SignInParameters builder, which does not
// use the descriptor at all. Force that check to false so the sign-in attempt
// always reaches MSAL; Microsoft servers still decide the final result.
// The descriptor type is R8-renamed per release (Lx30/b; in 9.13.19.3,
// Ly30/b; in 9.13.21.4), so derive it from the NEW_INSTANCE types built right
// after the MSAL log string and match the instance-of against those.
@Suppress("unused")
val disableMsalBrowserPreflightPatch = bytecodePatch(
    name = "Вход в Microsoft без проверки браузера",
    description = "Пропускает собственную проверку SwiftKey на браузер из белого списка MSAL, из-за которой вход в аккаунт Microsoft обрывался до обращения к Microsoft. Дальше решает уже сервер Microsoft.",
) {
    compatibleWith(hooman.morphe.patches.swiftkey.swiftKeyCompatibility)

    execute {
        val method = MsalBrowserPreflightFingerprint.method
        val instructions = method.instructions.toList()
        val stringIndex = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                "MSAL browser selector threw; blocking sign-in"
        }
        if (stringIndex < 0) throw PatchException("SwiftKey: MSAL pre-flight log string not found")
        val windowTypes = (stringIndex until minOf(stringIndex + 20, instructions.size))
            .mapNotNull { i ->
                if (instructions[i].opcode != Opcode.NEW_INSTANCE) null
                else ((instructions[i] as? ReferenceInstruction)?.reference as? TypeReference)?.type
            }.toSet()
        val matches = mutableListOf<Pair<Int, Int>>()
        instructions.forEachIndexed { index, instruction ->
            if (index !in stringIndex until minOf(stringIndex + 25, instructions.size)) return@forEachIndexed
            if (instruction.opcode != Opcode.INSTANCE_OF) return@forEachIndexed
            val typeName = ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type
            if (typeName == null || typeName !in windowTypes) return@forEachIndexed
            if (instructions.getOrNull(index + 1)?.opcode != Opcode.IF_EQZ) return@forEachIndexed
            val register = (instruction as? TwoRegisterInstruction)?.registerA
                ?: throw PatchException("SwiftKey: unsupported instance-of instruction in sign-in pre-flight")
            matches += index to register
        }
        if (matches.size != 1) throw PatchException(
            "SwiftKey: expected one MSAL pre-flight instance-of check; found ${matches.size}",
        )
        val (index, register) = matches.single()
        method.replaceInstruction(index, "const/4 v$register, 0x0")
    }
}
