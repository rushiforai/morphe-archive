// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.misc.fixslinks

import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.matchUserAgent
import app.edbfi.patches.rifisfun.misc.extension.EXTENSION
import app.edbfi.patches.rifisfun.misc.extension.extensionPatch
import app.edbfi.patches.shared.Edit
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.smali
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val SHARE_LINKS = "$EXTENSION/ShareLinks;"

/**
 * Hands share links to the extension's `ShareLinks` at each place a link comes in: the in-app link opener, and the two
 * activities whose intent filters take `/r/` and `/u/` links from other apps. They pass it to
 * `RedditMailClickDummyActivity`, the invisible activity that routes a Reddit URL by its type, which stays open while
 * the extension resolves the redirect, then routes the result.
 */
@Suppress("unused")
val fixSLinksPatch =
    patch(
        name = "Fix /s/ links",
        description = "Opens Reddit share links (/s/) as the post they point to, from the app and from other apps.",
        default = true,
    ) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            // The extension opens these by name.
            for (activity in listOf(MAIN_ACTIVITY, MAIL_CLICK_ACTIVITY)) {
                if (classDefByOrNull(activity) == null) throw PatchException("The app has no $activity")
            }
            val opener = LinkOpenerFingerprint.matchSingle().method
            val main = MainIntentFingerprint.matchSingle().method
            val userPath = OnCreateFingerprint(USER_PATH_ACTIVITY).matchSingle().method
            val router = OnCreateFingerprint(MAIL_CLICK_ACTIVITY).matchSingle().method

            // The redirect is resolved with the User-Agent the app sends Reddit, Spoof client's when applied.
            val userAgent = matchUserAgent().originalMethod
            val forward = "invoke-static/range { p0 .. p0 }, $SHARE_LINKS->forward(Landroid/app/Activity;)Z"
            val edits =
                listOf(
                    // The URL is p0 and the context p8; both may be above v15, so they go through v0 and v1.
                    opener.returnIfTrue(
                        0,
                        locals = 2,
                        """
                            move-object/from16 v0, p0
                            move-object/from16 v1, p8
                            invoke-static { v0, v1 }, $SHARE_LINKS->open(Ljava/lang/String;Landroid/content/Context;)Z
                        """,
                    ),
                    main.returnIfTrue(0, locals = 1, forward),
                    userPath.returnIfTrue(userPath.afterSuperOnCreate(), locals = 1, forward),
                    router.returnIfTrue(
                        router.afterSuperOnCreate(),
                        locals = 1,
                        """
                            invoke-static { }, ${userAgent.smali()}
                            move-result-object v0
                            invoke-static { p0, v0 }, $SHARE_LINKS->resolve(Landroid/app/Activity;Ljava/lang/String;)Z
                        """,
                    ),
                )
            edits.forEach { it.apply() }
        }
    }

/**
 * An edit that inserts [call], which leaves a boolean result, at [index], and returns from the method when it is true.
 * The result goes in v0; [call] uses the method's first [locals] registers.
 */
private fun MutableMethod.returnIfTrue(
    index: Int,
    locals: Int,
    call: String,
): Edit {
    if (returnType != "V") throw PatchException("$definingClass->$name doesn't return void")
    return insert(index, "$call\nmove-result v0\nif-eqz v0, :original\nreturn-void", locals)
}
