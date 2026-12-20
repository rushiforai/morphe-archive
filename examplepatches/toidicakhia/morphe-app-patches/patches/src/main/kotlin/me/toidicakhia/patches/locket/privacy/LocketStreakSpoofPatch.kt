package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.captions.locketCaptionSheetShortcutsPatch
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

// PastMomentStreak deserializer (field names "count" / "last_updated_yyyymmdd").
private object PastMomentStreakSerializerFingerprint : Fingerprint(
    definingClass = "Ll7b;",
    name = "c",
    parameters = listOf("Lwz3;"),
    returnType = "Ljava/lang/Object;"
)

private const val SPOOFS = "Lme/toidicakhia/extension/locket/spoof/LocketSpoofs;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

@Suppress("unused")
val locketStreakSpoofPatch = bytecodePatch(
    name = "Spoof streak",
    description = "Shows a custom streak day count instead of the real one, wherever streaks " +
        "are fetched. Set the count in Locket Extra. Display only; the server streak is unchanged.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketCaptionSheetShortcutsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markStreakSpoofPatchApplied()V")
        }

        val method = PastMomentStreakSerializerFingerprint.matchSingle().method
        val body = method.instructions.toList()
        val ctorIndex = body.indices.firstOrNull { index ->
            (body[index] as? ReferenceInstruction)?.reference?.toString()
                ?.contains("Ln7b;-><init>(IDD)V") == true
        } ?: throw PatchException("Could not locate PastMomentStreak construction.")
        val ctorInvoke = body[ctorIndex] as? RegisterRangeInstruction
            ?: throw PatchException("PastMomentStreak construction is not a range invoke.")
        // Range layout: {this, flags, countLo, countHi, dateLo, dateHi}.
        val countRegister = ctorInvoke.startRegister + 2
        method.addInstructions(
            ctorIndex,
            """
                invoke-static/range {v$countRegister .. v${countRegister + 1}}, $SPOOFS->spoofStreakCount(D)D
                move-result-wide v$countRegister
            """.trimIndent()
        )
    }
}
