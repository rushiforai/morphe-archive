// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.links.sharelinks

import app.edbfi.behaviour.rifisfun.app.RifMembers
import app.edbfi.patches.rifisfun.Catalog
import app.edbfi.patches.rifisfun.RIF_IS_FUN
import app.edbfi.patches.rifisfun.extensionPatch
import app.edbfi.patches.rifisfun.facade
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.returnIf
import app.edbfi.patches.shared.smali
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode

private val SHARE_LINKS = facade("ShareLinks")

/**
 * Hands share links to the extension's `ShareLinks` at each place a link comes in: the in-app link opener, and the two
 * activities whose intent filters take `/r/` and `/u/` links from other apps. They pass it to
 * `RedditMailClickDummyActivity`, the invisible activity that routes a Reddit URL by its type, which stays open while
 * the extension resolves the redirect, then routes the result.
 */
@Suppress("unused")
val fixSLinksPatch =
    catalogPatch(Catalog.SHARELINKS) {
        compatibleWith(RIF_IS_FUN)
        dependsOn(extensionPatch)

        execute {
            val forward = "invoke-static/range { p0 .. p0 }, ${SHARE_LINKS["forward"]}"
            // The URL is p0 and the context p8; both may be above v15, so they go through v0 and v1.
            RifMembers.OPEN_LINK.mutable().returnIf(
                0,
                locals = 2,
                """
                    move-object/from16 v0, p0
                    move-object/from16 v1, p8
                    invoke-static { v0, v1 }, ${SHARE_LINKS["open"]}
                """,
            )
            RifMembers.OPEN_INTENT.mutable().returnIf(0, locals = 1, forward)
            RifMembers.USER_LINK_CREATED.mutable().run { returnIf(afterSuperOnCreate(), locals = 1, forward) }
            // The redirect is resolved with the User-Agent the app sends Reddit, Spoof client's when applied.
            RifMembers.ROUTER_CREATED.mutable().run {
                returnIf(
                    afterSuperOnCreate(),
                    locals = 1,
                    """
                        invoke-static { }, ${RifMembers.USER_AGENT.smali()}
                        move-result-object v0
                        invoke-static { p0, v0 }, ${SHARE_LINKS["resolve"]}
                    """,
                )
            }
        }
    }

private fun MutableMethod.afterSuperOnCreate() = only("super.onCreate", methodCall(name = "onCreate", opcode = Opcode.INVOKE_SUPER)) + 1
