package app.mightymorphing.patches.joey

import app.mightymorphing.patches.shared.Constants.JOEY
import app.mightymorphing.patches.shared.insertAt
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val LIMIT = "Lapp/mightymorphing/extension/joey/RateLimit;"
private const val DEFER = "Lapp/mightymorphing/extension/joey/CommentDefer;"
private const val SETTINGS = "Lapp/mightymorphing/extension/joey/MorpheSettings;"

/** No name, so it is not listed in Morphe. Pulled in by Comment loading fixes. */
internal val rateLimitHooksPatch = bytecodePatch {
    compatibleWith(JOEY)

    // Brings in the extension.
    dependsOn(problemReportPatch)

    execute {
        // Every reply Joey builds. Remember when a 429 says the limit resets.
        // The constructor has .locals 0, so p3 is the headers and p4 the status code.
        ResponseBuildFingerprint.method.insertAt(
            1,
            "invoke-static {p4, p3}, $LIMIT->reply(ILjava/lang/Object;)V",
        )

        // Joey's request entry. Refuse requests until the limit resets.
        ClientExecuteFingerprint.method.insertAt(
            0,
            "invoke-static {p1}, $LIMIT->gate(Ljava/lang/Object;)V",
        )

        // Joey's own pacing drops to one request a minute as the limit runs low. Keep a floor.
        RequestPaceFingerprint.method.insertAt(
            0,
            """
            invoke-static {p1}, $LIMIT->pace(I)I
            move-result p1
            """,
        )

        // Joey's error card. Every branch ends by setting the retry button's listener; put the wait time on
        // the card right after. v1 is the title and v2 the message throughout.
        val card = ErrorCardFingerprint.method
        val listeners = card.instructions.withIndex().filter { (_, instruction) ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("setOnClickListener")
        }.map { it.index }
        for (index in listeners.sortedDescending()) {
            card.insertAt(index + 1, "invoke-static {v1, v2}, $LIMIT->decorate(Ljava/lang/Object;Ljava/lang/Object;)V")
        }

        // Joey's full-page error view, used when a feed fails to load. Both builders end by returning the view.
        for (view in listOf(ErrorViewFingerprint.method, ErrorViewForTypeFingerprint.method)) {
            val last = view.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val reg = (view.instructions[last] as OneRegisterInstruction).registerA
            view.insertAt(last, "invoke-static {v$reg}, $LIMIT->decorateView(Ljava/lang/Object;)V")
        }

        // Joey's post pager builds the posts either side of the open one, and each loads its comments at
        // once: three requests to open one post. A page that is not on screen now holds its load until it is.
        // j1 has .locals 2, so v0 is free at the top; T() ends with a single return-void.
        CommentPageLoadFingerprint.method.insertAt(
            0,
            """
            invoke-static {p0}, $DEFER->skip(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :morphe_load_now
            return-void
            :morphe_load_now
            nop
            """,
        )
        val shown = CommentPageShownFingerprint.method
        val shownEnd = shown.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        shown.insertAt(shownEnd, "invoke-static {p0}, $DEFER->visible(Ljava/lang/Object;)V")

        // The setting that turns it off, in Morphe Settings.
        SettingsHookFingerprint.method.insertAt(
            0,
            """
            invoke-static {}, $SETTINGS->enableRateLimit()V
            invoke-static {p0}, $SETTINGS->attach(Landroid/app/Activity;)V
            """,
        )
    }
}
