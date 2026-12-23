// SPDX-License-Identifier: AGPL-3.0-or-later
// Named like every patch's fingerprint file, however many it holds.
@file:Suppress("ktlint:standard:filename")

package app.edbfi.patches.syncforreddit.layout.hidegfycatpreviews

import app.edbfi.patches.shared.hasFlags
import app.edbfi.patches.shared.isCallTo
import app.edbfi.patches.syncforreddit.declaredIn
import app.edbfi.patches.syncforreddit.misc.extension.EXTENSION
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * `LinkTypeHelper`'s check for a Gfycat link: a host ending in gfycat.com, other than the site's homepage. It is what
 * sends a link to Gfycat's dead hosts and the developer's dead image server, so the patch uses it as its rule.
 */
internal object IsGfycatFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("https://gfycat.com/"),
    custom = declaredIn("LinkTypeHelper.java") { it.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) },
)

/** Whether [method] calls [callee]. */
private fun calls(
    method: Method,
    callee: MethodReference,
) = method.implementation?.instructions?.any { isCallTo(it.getReference<MethodReference>(), callee) } == true

/**
 * The method of `SyncHtmlToSpannedConverter` that adds a preview after a link in comments and posts. A Gfycat link
 * gets one, loaded from the developer's image server, which can only fail now. It calls [isGfycat].
 */
internal class LinkPreviewFingerprint(isGfycat: MethodReference) :
    Fingerprint(
        strings = listOf("tenor.com"),
        custom = declaredIn("SyncHtmlToSpannedConverter.java") { calls(it, isGfycat) },
    )

/**
 * `PostPreviewHelper`'s parser of a post's media, given the post's JSON, its link type and the preview's size. It shows
 * a Gfycat link, type 4, as a video: with a thumbs.gfycat.com poster for a mixed-case link, else with Reddit's preview or
 * the link itself. It calls [isGfycat].
 */
internal class PostMediaFingerprint(isGfycat: MethodReference) :
    Fingerprint(
        parameters = listOf("Lorg/json/JSONObject;", "I", "I", "I"),
        strings = listOf("https://thumbs.gfycat.com/", "-poster.jpg"),
        custom = declaredIn("PostPreviewHelper.java") { it.hasFlags(AccessFlags.PUBLIC, AccessFlags.STATIC) && calls(it, isGfycat) },
    )

/**
 * `PostAdapter`'s choice of a post's holder, from the `sync_type` of the post's saved row. A refresh keeps a saved
 * Gfycat post's type 4 and preview, since the app keeps a row's type when the new one is 3 and its preview when there
 * is no new one.
 */
internal object PostAdapterTypeFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("I"),
    strings = listOf("sync_type", "Unsupported type: "),
    custom = declaredIn("PostAdapter.java") { !it.hasFlags(AccessFlags.STATIC) },
)

/** The post model's `toString`, which names each field after the column it is read from. */
internal object PostModelFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Post{id=", ", sync_type=", ", raw_url=", ", preview_url="),
    custom = { method, _ -> !method.hasFlags(AccessFlags.STATIC) },
)

/** The extension's stand-in for Sync's check. */
internal object ExtensionIsGfycatFingerprint : Fingerprint(
    definingClass = "$EXTENSION/Gfycat;",
    name = "isGfycat",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    custom = { method, _ -> method.hasFlags(AccessFlags.STATIC) },
)
