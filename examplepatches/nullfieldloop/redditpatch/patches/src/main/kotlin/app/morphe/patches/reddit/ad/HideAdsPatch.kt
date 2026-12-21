/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.ad

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val FEED_AD_CONVERTER_A = "Lcom/reddit/ads/impl/feeds/converters/a;"
internal const val FEED_AD_CONVERTER_B = "Lcom/reddit/ads/impl/feeds/converters/b;"
internal const val COMMENT_AD_VIEW_MODEL = "Lcom/reddit/comments/elements/commentad/CommentAdViewModel;"

internal data class HideAdsTargets(
    val feedConverters: List<Method>,
    val commentAdLoad: Method,
)

internal fun resolveHideAdsTargets(classes: Collection<ClassDef>): HideAdsTargets {
    val byType = classes.associateBy { it.type }
    val feedConverters = listOf(FEED_AD_CONVERTER_A, FEED_AD_CONVERTER_B).map { type ->
        val cls = byType[type] ?: throw PatchException("Missing feed ad converter class: $type")
        cls.methods.singleOrNull {
            it.name == "a" && it.parameterTypes.size == 2 && it.returnType != "V"
        } ?: throw PatchException("Expected unique feed ad converter method 'a' in $type")
    }
    val commentAdCls = byType[COMMENT_AD_VIEW_MODEL]
        ?: throw PatchException("Missing comment ad ViewModel class: $COMMENT_AD_VIEW_MODEL")
    val commentAdLoad = commentAdCls.methods.singleOrNull {
        it.parameterTypes.size == 1 && it.returnType == "Ljava/lang/Object;"
    } ?: throw PatchException("Expected unique comment ad load method in $COMMENT_AD_VIEW_MODEL")

    return HideAdsTargets(feedConverters, commentAdLoad)
}

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Hides promoted posts in feeds and ads between comments. Off by default because " +
        "MorpheApp/morphe-patches has its own version.",
    default = false,
) {
    category("Privacy and ads")
    compatibleWith(AppCompatibility.Reddit)

    execute {
        // Short-circuit feed ad converters so promoted posts are never converted into feed items.
        for (converterType in listOf(FEED_AD_CONVERTER_A, FEED_AD_CONVERTER_B)) {
            val converterClass = mutableClassDefBy(converterType)
            val convertMethod = converterClass.methods.firstOrNull {
                it.name == "a" && it.parameterTypes.size == 2 && it.returnType != "V"
            } ?: throw PatchException("Could not find feed ad converter method in $converterType")

            convertMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
            )
        }
    }
}
