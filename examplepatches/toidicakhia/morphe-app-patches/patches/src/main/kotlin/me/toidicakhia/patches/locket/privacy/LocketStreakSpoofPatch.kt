package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.captions.locketCaptionSheetShortcutsPatch
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

// PastMomentStreak deserializer (field names "count" / "last_updated_yyyymmdd").
private object PastMomentStreakSerializerFingerprint : Fingerprint(definingClass = "Ll7b;", name = "c",
    parameters = listOf("Lwz3;"), returnType = "Ljava/lang/Object;")

// Journal decorations streak query: yk8.a(LocalDate) returns the displayed streak count.
private object LocalStreakQueryFingerprint : Fingerprint(definingClass = "Lyk8;", name = "a",
    parameters = listOf("Ljava/time/LocalDate;"), returnType = "J")

// Boxed streak count path used by the profile/streak display state.
private object BoxedStreakFingerprint : Fingerprint(definingClass = "Lf8;", name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;")

// Widget view construction: zug.g builds iwg with the displayed streak count.
private object WidgetViewFingerprint : Fingerprint(definingClass = "Lzug;", name = "g",
    parameters = listOf("Lfm3;", "Ljava/util/Set;", "Z"), returnType = "Ljava/lang/Object;")

private const val SPOOFS = "Lme/toidicakhia/extension/locket/spoof/LocketSpoofs;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val LONG_BOX_INIT = "Ljava/lang/Long;-><init>(J)V"
private const val WIDGET_VIEW_INIT =
    "Liwg;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;" +
        "Ljava/lang/String;Ln5a;ZIIILjava/lang/Long;)V"

@Suppress("unused")
val locketStreakSpoofPatch = patch(
    name = "Spoof streak",
    description = "Shows a custom streak day count instead of the real one on the widget, " +
        "profile/journal and streak ring, including offline. Set the count in Locket Extra. " +
        "Display only; the server streak is unchanged.",
    default = true,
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
            """.trimIndent(),
        )

        // Display-layer hook: yk8.a(LocalDate) returns the streak count for the
        // profile/journal and streak ring. Return the configured count from method
        // entry so every path (including missing/offline vf2) shows the spoof;
        // fall through to the stock body when no positive spoof is configured.
        val streakQuery = LocalStreakQueryFingerprint.matchSingle().method
        streakQuery.addInstructions(
            0,
            """
                const-wide/16 v0, 0x0
                invoke-static {v0, v1}, $SPOOFS->spoofStreakCount(J)J
                move-result-wide v0
                const-wide/16 v2, 0x0
                cmp-long v4, v0, v2
                if-lez v4, :stock_streak_query
                return-wide v0
                :stock_streak_query
                nop
            """.trimIndent(),
        )

        // Display-layer hook: box the spoofed streak count on the default/case-1
        // result path of f8.invokeSuspend, after :cond_4e/:goto_4e merge.
        val boxedStreak = BoxedStreakFingerprint.matchSingle().method
        val boxedBody = boxedStreak.instructions.toList()
        val boxIndex = boxedBody.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == LONG_BOX_INIT
        }
        if (boxIndex < 0) {
            throw PatchException("Could not locate Long boxing in Lf8;->invokeSuspend.")
        }
        boxedStreak.addInstructions(
            boxIndex,
            """
                invoke-static {v1, v2}, $SPOOFS->spoofStreakCount(J)J
                move-result-wide v1
            """.trimIndent(),
        )

        // Display-layer hook: widget view construction in zug.g, before the iwg
        // constructor range invoke so both online and missing/offline vf2 paths
        // replace the count register.
        val widget = WidgetViewFingerprint.matchSingle().method
        val widgetBody = widget.instructions.toList()
        val widgetCtorIndex = widgetBody.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == WIDGET_VIEW_INIT
        }
        if (widgetCtorIndex < 0) {
            throw PatchException("Could not locate WidgetView construction in Lzug;->g.")
        }
        val widgetCtorInvoke = widgetBody[widgetCtorIndex] as? RegisterRangeInstruction
            ?: throw PatchException("WidgetView construction is not a range invoke.")
        // Range layout: {view, a, b, c, d, e, n5a, z, h, streakCount, dateInt, timestamp}.
        val widgetCountRegister = widgetCtorInvoke.startRegister + 9
        if (widgetCountRegister != 18) {
            throw PatchException("Unexpected WidgetView streak count register v$widgetCountRegister.")
        }
        widget.addInstructions(
            widgetCtorIndex,
            """
                move/from16 v5, v18
                int-to-long v5, v5
                invoke-static {v5, v6}, $SPOOFS->spoofStreakCount(J)J
                move-result-wide v5
                long-to-int v5, v5
                move/from16 v18, v5
            """.trimIndent(),
        )
    }
}
