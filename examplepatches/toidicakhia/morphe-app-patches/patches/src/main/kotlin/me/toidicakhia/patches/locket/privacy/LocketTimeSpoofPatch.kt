package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

// Every `System.currentTimeMillis` callable-reference singleton. The
// descriptor string lives in <clinit>; the boxed-millis invoke() is the
// sibling method we rewrite. The app's injected clocks are all built
// from these, so rewriting their result freezes app-level time.
private object CurrentTimeMillisReferenceFingerprint : Fingerprint(
    name = "<clinit>",
    parameters = listOf(),
    returnType = "V",
    filters = listOf(string("currentTimeMillis()J"))
)

private const val SPOOFS = "Lme/toidicakhia/extension/locket/spoof/LocketSpoofs;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketTimeSpoofPatch = bytecodePatch(
    name = "[Indev] Spoof time",
    description = "[Indev] Freezes the app-level clock (time overlay, weather timestamps, caches) " +
        "at a custom date/time set in Locket Extra. Display/data only; the device clock " +
        "and server time are unchanged.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markTimeSpoofPatchApplied()V")
        }

        var hooked = 0
        for (match in CurrentTimeMillisReferenceFingerprint.matchAll()) {
            val method = match.classDef.methods.firstOrNull { candidate ->
                candidate.name == "invoke" && candidate.parameterTypes.isEmpty()
            } ?: continue
            val body = method.instructions.toList()
            val millisIndex = body.indices.firstOrNull { index ->
                (body[index] as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ljava/lang/System;->currentTimeMillis()J") == true
            } ?: continue
            val moveIndex = (millisIndex + 1..minOf(body.lastIndex, millisIndex + 3))
                .firstOrNull { candidate -> body[candidate].opcode == Opcode.MOVE_RESULT_WIDE }
                ?: continue
            val register = (body[moveIndex] as OneRegisterInstruction).registerA
            method.addInstructions(
                moveIndex + 1,
                """
                    invoke-static {}, $SPOOFS->nowMillis()J
                    move-result-wide v$register
                """.trimIndent()
            )
            hooked++
        }
        check(hooked > 0) { "No currentTimeMillis clock references found." }
    }
}
