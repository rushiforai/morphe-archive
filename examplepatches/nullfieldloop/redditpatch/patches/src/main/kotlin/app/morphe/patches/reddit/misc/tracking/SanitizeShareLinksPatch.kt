/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.misc.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val SHARE_LINK_FACTORY = "Lcom/reddit/sharing/custom/url/a;"
internal const val SANITIZER_HELPER = "Lapp/morphe/extension/reddit/ShareLinkSanitizer;"

internal fun resolveShareLinkTarget(classes: Collection<ClassDef>): Method {
    val factoryClass = classes.firstOrNull { it.type == SHARE_LINK_FACTORY }
        ?: throw PatchException("Missing ShareLinkFactory class: $SHARE_LINK_FACTORY")
    return factoryClass.methods.singleOrNull {
        it.name == "c" &&
            it.parameterTypes.size == 3 &&
            it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            it.returnType == "Ljava/lang/Object;"
    } ?: throw PatchException("Expected unique ShareLinkFactory.getShortUrl in $SHARE_LINK_FACTORY")
}

@Suppress("unused")
val sanitizeShareLinksPatch = patch(
    name = "Sanitize share links",
    description = "Shares the full post link with tracking parameters removed, instead of a reddit.com/.../s/ short " +
        "link. Can be switched off in redditpatch settings. Off by default because MorpheApp/morphe-patches has its " +
        "own version.",
    default = false,
) {
    category("Privacy and ads")
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch)

    execute {
        val factoryClass = mutableClassDefBy(SHARE_LINK_FACTORY)
        // ShareLinkFactory.getShortUrl(url: String, ..., continuation: ContinuationImpl): Object
        val getShortUrlMethod = factoryClass.methods.firstOrNull {
            it.name == "c" &&
                it.parameterTypes.size == 3 &&
                it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Could not find ShareLinkFactory.getShortUrl in $SHARE_LINK_FACTORY")

        // v0 is a local here (12 registers, 4 for parameters), so it is free at entry. When the switch is off,
        // the helper returns null and Reddit's own short link is built as usual.
        getShortUrlMethod.addInstructions(
            0,
            """
                invoke-static { p1 }, $SANITIZER_HELPER->sanitizeIfEnabled(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :reddit_short_link
                return-object v0
                :reddit_short_link
                nop
            """.trimIndent(),
        )
    }
}
