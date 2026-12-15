/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.OPEN_PULL_REQUEST_FROM_REVIEW
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private const val REPOSITORY_BACK_STACK = "Lapp/fakh/extension/github/RepositoryBackStack;"

@Suppress("unused")
val openPullRequestFromReviewPatch = patch(
    name = "Open pull request from review links",
    description = "Opens the pull request instead of a screen with only the review when a review notification or link is opened.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Links and notifications")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(OPEN_PULL_REQUEST_FROM_REVIEW)

        // The router builds the pull request and its review as one route list and passes it through this helper.
        val routeList = DeepLinkRouteListFingerprint.matchAll().singleOrNull()?.method
            ?: throw PatchException("GitHub: deep-link route list helper not found")
        routeList.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $REPOSITORY_BACK_STACK->dropReview(Ljava/util/List;)Ljava/util/List;
                move-result-object p2
            """,
        )
    }
}
