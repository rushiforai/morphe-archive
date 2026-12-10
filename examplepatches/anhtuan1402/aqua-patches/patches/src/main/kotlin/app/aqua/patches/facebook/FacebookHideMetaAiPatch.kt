package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private object FbMetaAiSuggestionPillsFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/feedback/comments/plugins/commentcomposerpreinput/metaaisuggestionpills/MetaAISuggestionPillsPlugin;",
    returnType = "Z",
)

private object FbMetaAiMentionNuxBannerFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/feedback/comments/plugins/commentcomposerbanner/metaainux/MetaAIMentionNuxBannerPlugin;",
    returnType = "Z",
)

@Suppress("unused")
val facebookHideMetaAiPatch = patch(
    name = "Hide Meta AI",
    description = "Hides Meta AI comment suggestion pills, NUX banners, search prompts, and floating AI buttons. Configurable in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("hideMetaAiRegistered")

        val guardSmali = """
            invoke-static {}, $FB_CLEAN_UI->shouldHideMetaAi()Z
            move-result v0
            if-eqz v0, :aqua_keep_ai
            const/4 v0, 0x0
            return v0
            :aqua_keep_ai
            nop
        """.trimIndent()

        check(FbMetaAiSuggestionPillsFingerprint.matchAll(1..1).size == 1)
        FbMetaAiSuggestionPillsFingerprint.method.addInstructions(0, guardSmali)

        check(FbMetaAiMentionNuxBannerFingerprint.matchAll(1..1).size == 1)
        FbMetaAiMentionNuxBannerFingerprint.method.addInstructions(0, guardSmali)
    }
}
