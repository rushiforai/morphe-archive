package app.x70ny0.patches.pressreader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.firstMethod
import app.x70ny0.patches.shared.method

// The server config sends channel_feed_article_access_mode (0 = Free, 1 = RequiresLogin,
// 2 = RequiresSubscription) and the app looks the number up in an enum. Returning 0 from the
// enum's getValue makes no number match an entry (Free is 0, RequiresLogin 1,
// RequiresSubscription 2), and the parser falls back to Free. With Free the article view skips the
// sign-in prompt, the paywall button and the line limit, and renders the whole article.
//
// The enum is obfuscated per version line: zl.a$g (TSF 7.4), am.a$g (Jornal de Notícias and
// O Jogo 7.3). Whichever is present is resolved.
@Suppress("unused")
val localAccessPatch = patch(
    name = "Local access",
    description = "Makes every article open in full, with no sign-in prompt.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_PRESSREADER)

    execute {
        firstMethod(
            { method("Lzl/a\$g;", "getValue", "I") },
            { method("Lam/a\$g;", "getValue", "I") },
        ).addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}
