/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.restore

import app.mix.patches.reddit.sync.cosmetics.removalIndicatorPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val FILTER_CHIPS = "Lapp/mix/extension/syncforreddit/restore/UndeleteFilterChips;"
private const val FILTER_TAG = "mix_undelete_filter"

private val undeleteFilterResourcePatch = patch {
    execute {
        addPostMenuRows("more_filter", Triple("mix_restore_filter", "Restore filter", "@drawable/ic_filter_list_black_24dp"))
        listOf(
            "res/layout/view_chip_group_plain_subreddit.xml",
            "res/layout/view_chip_group_profile.xml",
        ).forEach { path ->
            document(path).use { document ->
                val merge = document.getElementsByTagName("merge").item(0)
                val chip = document.createElement(
                    "com.laurencedawson.reddit_sync.ui.views.responsive.chips.ContentChip",
                )
                chip.setAttribute("android:layout_width", "wrap_content")
                chip.setAttribute("android:layout_height", "wrap_content")
                chip.setAttribute("android:text", "Filter")
                chip.setAttribute("android:tag", FILTER_TAG)
                chip.setAttribute("app:chipIcon", "@drawable/ic_filter_list_black_24dp")
                merge.appendChild(chip)
            }
        }
    }
}

@Suppress("unused")
val undeleteFilter = patch(default = false) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(removalIndicatorPatch, undeleteFilterResourcePatch)

    execute {
        mutableClassDefBy { it.sourceFile == "ProfileChipGroup.java" }
            .methods.single { it.name == "y" && it.parameterTypes.size == 3 }
            .addInstructions(
                0,
                """
                invoke-static/range {p0 .. p1}, $FILTER_CHIPS->installProfile(Ljava/lang/Object;Ljava/lang/String;)V
                """.trimIndent(),
            )
        mutableClassDefBy { it.sourceFile == "PlainSubredditChipGroup.java" }
            .methods.single { it.name == "y" && it.parameterTypes.size == 3 }
            .addInstructions(
                0,
                """
                invoke-static/range {p0 .. p1}, $FILTER_CHIPS->installSubreddit(Ljava/lang/Object;Ljava/lang/String;)V
                """.trimIndent(),
            )
        onPostMenuShown("$FILTER_CHIPS->attachThreadFilter")
    }
}
