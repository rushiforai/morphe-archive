/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.fixes

import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.settings.references
import app.mix.patches.reddit.sync.settings.strings
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val FRAGMENT = "Landroidx/fragment/app/Fragment;"
private const val COMMENTS_FRAGMENT = "Lcom/laurencedawson/reddit_sync/ui/fragments/CommentsFragment;"
private const val SPEECH_VIEW = "Lcom/laurencedawson/reddit_sync/ui/views/TTSView;"
private const val SPEECH = "Landroid/speech/tts/TextToSpeech;"

/** Every thread starts a speech engine, which keeps the thread in memory until it is shut down. */
@Suppress("unused")
val fixTextToSpeechLeakPatch = patch(
    name = "Fix text-to-speech memory leak",
    description = "Fixes text-to-speech keeping closed threads in memory.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val view = mutableClassDefBy(SPEECH_VIEW)
        val engine = view.fields.single { it.type == SPEECH }
        view.define("shutDownSpeech", emptyList(), "V", """
            iget-object v0, p0, $SPEECH_VIEW->${engine.name}:$SPEECH
            if-eqz v0, :none
            invoke-virtual {v0}, $SPEECH->shutdown()V
            :none
            return-void
        """.trimIndent())

        // Fragment.onDestroyView is renamed in Sync, so it is found through the step that calls it.
        val onDestroyView = classDefBy(FRAGMENT).methods.single {
            it.strings().contains(" did not call through to super.onDestroyView()")
        }.references().single { it.definingClass == FRAGMENT && it.parameterTypes.isEmpty() && it.returnType == "V" }.name
        val thread = mutableClassDefBy(COMMENTS_FRAGMENT)
        check(thread.methods.none { it.name == onDestroyView && it.parameterTypes.isEmpty() })
        val speechView = thread.fields.single { it.type == SPEECH_VIEW }
        thread.define(onDestroyView, emptyList(), "V", """
            iget-object v0, p0, $COMMENTS_FRAGMENT->${speechView.name}:$SPEECH_VIEW
            if-eqz v0, :none
            invoke-virtual {v0}, $SPEECH_VIEW->shutDownSpeech()V
            :none
            invoke-super {p0}, ${thread.superclass}->$onDestroyView()V
            return-void
        """.trimIndent())
    }
}
