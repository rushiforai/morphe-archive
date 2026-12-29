package app.vibegram.patches.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

/**
 * Adds a native-styled VibeGram Settings section to Telegram Settings (Lh7a)
 * and opens a UniversalFragment-based screen (Ls4c) that inherits Telegram's
 * native Settings appearance and active theme.
 *
 * Verified against Telegram Android org.telegram.messenger 13.4.6 (build 74211).
 */
@Suppress("unused")
val vibeGramSettingsPatch = patch(
    name = "VibeGram Settings",
    description = "Adds a native VibeGram settings section to Telegram settings that follows the active Telegram theme.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Telegram Android",
            packageName = "org.telegram.messenger",
            targets = listOf(AppTarget(version = "13.4.6"))
        )
    )

    extendWith("extensions/extension.mpe")

    execute {
        val rowsMatch = settingsRowsFingerprint.matchAll(1..1).single()
        // Insert immediately after `iget-object v0, p0, Lh7a;->N:Landroid/widget/TextView;`
        // so branches jumping to the version-footer load always fall through into our hook,
        // and the VibeGram section appears above the version footer.
        // Lh7a.b0 has 24 registers (p0=v22, p1=v23), so invoke-static/range is required.
        val rowsInsertionIndex = rowsMatch.instructionMatches.first().index + 1
        rowsMatch.method.addInstructions(
            rowsInsertionIndex,
            """
                invoke-static/range {p0 .. p1}, LVibeGramSettingsBridge;->appendSettingsEntry(Lorg/telegram/ui/ActionBar/e;Ljava/util/ArrayList;)V
            """
        )

        val clickMatch = settingsClickFingerprint.matchAll(1..1).single()
        // Lh7a.i0 has 8 registers (2 parameters: p0=v6, p1=v7); v0 is immediately overwritten
        // by the original first instruction (`iget-object v0, p1, Lh3c;->H`), so v0 is safe here.
        clickMatch.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, LVibeGramSettingsBridge;->handleSettingsClick(Lorg/telegram/ui/ActionBar/e;Lh3c;)Z
                move-result v0
                if-eqz v0, :vg_continue
                return-void
                :vg_continue
            """
        )
    }
}

private val settingsRowsFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lh7a;",
            name = "N",
            type = "Landroid/widget/TextView;"
        ),
        methodCall(
            definingClass = "Lh3c;",
            name = "m",
            parameters = listOf("Landroid/view/View;"),
            returnType = "Lh3c;",
            location = InstructionLocation.MatchAfterImmediately()
        ),
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "add",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Z",
            location = InstructionLocation.MatchAfterWithin(2)
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lh7a;" &&
            method.name == "b0" &&
            method.parameterTypes.map { it.toString() } == listOf("Ljava/util/ArrayList;") &&
            method.returnType == "V"
    }
)

private val settingsClickFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "Lh3c;",
            name = "H",
            type = "Ljava/lang/Object;"
        )
    ),
    custom = { method, classDef ->
        classDef.type == "Lh7a;" &&
            method.name == "i0" &&
            method.parameterTypes.map { it.toString() } == listOf("Lh3c;") &&
            method.returnType == "V"
    }
)
