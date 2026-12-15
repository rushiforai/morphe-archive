/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.RETURN_TO_REPOSITORY
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val REPOSITORY_BACK_STACK = "Lapp/fakh/extension/github/RepositoryBackStack;"

private const val CONTENT_WARNING_GATE =
    "Lcom/github/android/repository/contentwarning/navigation/RepositoryContentWarningGateRoute;"

/** Deep-link helper `(owner, repo, routes) -> routes` that wraps repository routes before `MainActivity` launches them. */
internal object DeepLinkRouteListFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/List;"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.definingClass == CONTENT_WARNING_GATE && ref.name == "<init>"
            } == true
        } == true
    },
)

@Suppress("unused")
val returnToRepositoryPatch = patch(
    name = "Return to repository from links",
    description = "Opens the repository instead of Home when pressing Back from a deep-linked release, issue, pull request, or other repository tab.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Links and notifications")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(RETURN_TO_REPOSITORY)

        val routeList = DeepLinkRouteListFingerprint.matchAll().singleOrNull()?.method
            ?: throw PatchException("GitHub: deep-link route list helper not found")
        routeList.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p2 }, $REPOSITORY_BACK_STACK->prepend(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)Ljava/util/List;
                move-result-object p2
            """,
        )
    }
}
