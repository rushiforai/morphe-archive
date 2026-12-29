package app.sjshb57.patches.tieba.forum

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val restoreNativeSignInPatch = patch(
    name = "Restore Native One-Click Sign-In",
    description = "Opens the original native one-click sign-in page instead of the web promotion page.",
    default = false
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Forum")

    execute {
        val url = "https://tieba.baidu.com/mo/q/hybrid-business-vip/oneClickSign?nonavigationbar=1&customfullscreen=1&loadingSignal=1"
        val owners = setOf(
            "Lcom/baidu/tbadk/dispatcher/OneKeySignDispatcher;",
            "Lcom/baidu/tieba/homepage/personalize/view/HomePageRecentForumLayout;"
        )
        val matched = mutableSetOf<String>()
        replaceStrings(string(url)) { method, _, _ ->
            val owner = method.definingClass
            if (owner !in owners) return@replaceStrings null
            check(matched.add(owner)) { "Duplicate one-click sign-in URL in $owner" }
            "onekeysign:"
        }
        check(matched == owners) { "Missing one-click sign-in URL in ${owners - matched}" }
    }
}
