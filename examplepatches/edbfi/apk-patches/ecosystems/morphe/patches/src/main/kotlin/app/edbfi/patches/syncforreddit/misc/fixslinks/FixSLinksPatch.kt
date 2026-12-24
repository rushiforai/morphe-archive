// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.misc.fixslinks

import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.insert
import app.edbfi.patches.shared.smali
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.api.spoofclient.UserAgentFingerprint
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.edbfi.patches.syncforreddit.misc.volley.volleyPatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle

private const val SHARE_LINKS = "$EXTENSION/ShareLinks;"

@Suppress("unused")
val fixSLinksPatch =
    patch(
        name = "Fix /s/ links",
        description = "Opens Reddit share links (/s/) as the post they point to, from the app and from other apps.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyPatch)

        execute {
            // The redirect is resolved with the User-Agent the app sends to Reddit, Spoof client's if applied.
            val userAgent = UserAgentFingerprint.matchSingle().originalMethod
            val router = LinkRouterFingerprint.matchSingle().method
            val opener = LinkOpenerFingerprint(router).matchSingle().originalMethod

            val edits = listOf(
                // The extension opens the resolved link from the current screen as Sync does.
                fillStandIn(
                    "$SHARE_LINKS->openResolved(Landroid/content/Context;Ljava/lang/String;)V",
                    locals = 0,
                    """
                        invoke-static { p0, p1 }, ${opener.smali()}
                        return-void
                    """,
                ),
                // The context is p0 and the URL p3; both may be above v15, which only move-object/from16 reaches.
                router.insert(
                    0,
                    """
                        move-object/from16 v0, p0
                        move-object/from16 v1, p3
                        invoke-static { }, ${userAgent.smali()}
                        move-result-object v2
                        invoke-static/range { v0 .. v2 }, $SHARE_LINKS->open(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :original
                        return v0
                    """,
                    locals = 3,
                ),
            )
            edits.forEach { it.apply() }
        }
    }
