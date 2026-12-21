/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.layout.filter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import app.morphe.patches.reddit.misc.settings.morpheSettingsPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val LISTING_CLASS = "Lcom/reddit/domain/model/listing/Listing;"
internal const val FEED_SUBREDDIT_FILTER = "Lapp/morphe/extension/reddit/FeedSubredditFilter;"
internal val LISTING_CTOR_PARAMS = listOf(
    "Ljava/util/List;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
    "Z", "Ljava/util/List;",
)

private fun Method.isListingConstructor() =
    name == "<init>" && parameterTypes.map(CharSequence::toString) == LISTING_CTOR_PARAMS

/**
 * The full Listing(children, after, before, adDistance, geoFilter, hasRecommendations, uxExperiences) constructor.
 * Reddit builds a Listing for each page of posts it loads, so filtering `children` here filters the page.
 */
internal fun resolveListingConstructor(classes: Collection<ClassDef>): Method {
    val cls = classes.firstOrNull { it.type == LISTING_CLASS } ?: throw PatchException("Missing $LISTING_CLASS")
    val ctor = cls.methods.singleOrNull { it.isListingConstructor() }
        ?: throw PatchException("Expected unique Listing(List, String x4, Z, List) constructor")
    val first = ctor.instructions.firstOrNull()
    val superCall = (first as? ReferenceInstruction)?.reference as? MethodReference
    if (first?.opcode != Opcode.INVOKE_DIRECT || superCall?.name != "<init>") {
        throw PatchException("Listing constructor does not start with the super() call")
    }
    return ctor
}

@Suppress("unused")
val mainFeedSubredditFilterPatch = patch(
    name = "Filter subreddits in Home and Popular",
    description = "Hides posts from the subreddits on your filter list (the same list r/all uses) in Reddit's own " +
        "feeds. A feed where every post is from one subreddit is left alone, so you can still open a filtered " +
        "subreddit. Can be switched off in redditpatch settings.",
    default = true,
) {
    category("Feed")
    compatibleWith(AppCompatibility.Reddit)
    // The settings patch loads the saved filter list at startup and holds the list editor.
    dependsOn(redditExtensionPatch, morpheSettingsPatch)

    execute {
        val listing = mutableClassDefBy(LISTING_CLASS)
        resolveListingConstructor(listOf(listing))
        // Insert right after the super() call, before `children` is stored.
        listing.methods.single { it.isListingConstructor() }.addInstructions(
            1,
            """
                invoke-static { p1 }, $FEED_SUBREDDIT_FILTER->filterLinks(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """.trimIndent(),
        )
    }
}
