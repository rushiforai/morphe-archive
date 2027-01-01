package app.mmukhil.patches.reddit.swipe

import app.mmukhil.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.mmukhil.patches.shared.addField
import app.mmukhil.patches.shared.addStaticMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val STRING_CLASS = "Ljava/lang/String;"
private const val MAP_CLASS = "Ljava/util/Map;"

/**
 * The screen that swipes between posts only looks up pages that the feed has saved, and never asks for new ones.
 * Swiping ends at the last post the feed has loaded.
 *
 * All open feeds are remembered. If a page is not saved yet and it is the next page of one of them,
 * that feed loads it the same way as when scrolling near its end. The page is looked up again on the next swipe.
 * The feed itself ignores requests while a page is loading and at the end of the feed.
 * If loading fails, the next change of post tries again.
 */
@Suppress("unused")
val loadMorePostsPatch = patch(
    name = "Load more posts while swiping",
    description = "Loads the next posts of the feed when swiping between opened posts gets near the last loaded post.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keepSwipingPatch)

    execute {
        val providerClass = NextPagerPageFingerprint.classDef
        val providerType = providerClass.type
        val cursorField = NextPagerPageFingerprint.instructionMatches[1]
            .getInstruction<ReferenceInstruction>().reference as FieldReference

        // region Remember the open feeds.

        // Interface of all feed pagers.
        val loadNextPageMethod = ScrollFeedFingerprint.instructionMatches[0]
            .getInstruction<ReferenceInstruction>().reference as MethodReference
        val pagerType = loadNextPageMethod.definingClass

        // More than one, because opened posts have a feed of their own below the comments.
        // Weak keys, so closed feeds are not kept in memory.
        val feedPagersField = providerClass.addField(
            "feedPagers", MAP_CLASS, AccessFlags.STATIC.value or AccessFlags.FINAL.value
        )

        if (providerClass.methods.any { it.name == "<clinit>" }) {
            throw PatchException("The class that loads pages already has a static initializer")
        }
        providerClass.addStaticMethod(
            "<clinit>", emptyList(), "V", 1,
            """
                new-instance v0, Ljava/util/WeakHashMap;
                invoke-direct { v0 }, Ljava/util/WeakHashMap;-><init>()V
                invoke-static { v0 }, Ljava/util/Collections;->synchronizedMap($MAP_CLASS)$MAP_CLASS
                move-result-object v0
                sput-object v0, $feedPagersField
                return-void
            """,
            AccessFlags.CONSTRUCTOR.value
        )

        val rememberFeedMethod = providerClass.addStaticMethod(
            "rememberFeed", listOf(pagerType), "V", 2,
            """
                sget-object v0, $feedPagersField
                sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface { v0, p0, v1 }, $MAP_CLASS->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                return-void
            """
        )

        ScrollFeedFingerprint.method.apply {
            val index = instructions.indexOfFirst {
                it.opcode == Opcode.IGET_OBJECT &&
                        ((it as ReferenceInstruction).reference as FieldReference).type == pagerType
            }
            if (index < 0) throw PatchException("Scrolling a feed does not use its pager")
            val register = (instructions[index] as TwoRegisterInstruction).registerA

            addInstructions(index + 1, "invoke-static { v$register }, $rememberFeedMethod")
        }

        // endregion

        // region Get the cursor of the next page of a feed.

        val getCursorMethod = LoadFeedPageJobFingerprint.instructionMatches[0]
            .getInstruction<ReferenceInstruction>().reference as MethodReference
        val feedPagerType = getCursorMethod.definingClass

        val cachedMatches = CachedFeedPageLoadedFingerprint.instructionMatches
        fun cachedReference(index: Int) =
            cachedMatches[index].getInstruction<ReferenceInstruction>().reference

        val loadedPagesField = cachedReference(0) as FieldReference
        val cachedFeedPagerType = loadedPagesField.definingClass

        listOf(feedPagerType, cachedFeedPagerType).forEach {
            if (pagerType !in classDefBy(it).interfaces) throw PatchException("Not a feed pager: $it")
        }

        val nextCursorMethod = providerClass.addStaticMethod(
            "nextCursor", listOf(pagerType), STRING_CLASS, 2,
            """
                instance-of v0, p0, $feedPagerType
                if-eqz v0, :check_cached
                check-cast p0, $feedPagerType
                invoke-static { p0 }, $getCursorMethod
                move-result-object v0
                return-object v0

                :check_cached
                instance-of v0, p0, $cachedFeedPagerType
                if-eqz v0, :no_cursor
                check-cast p0, $cachedFeedPagerType
                iget-object v0, p0, $loadedPagesField
                invoke-virtual { v0 }, ${cachedReference(1)}
                move-result-object v0
                check-cast v0, ${cachedReference(2)}
                invoke-virtual { v0 }, ${cachedReference(7)}
                move-result-object v1
                if-eqz v1, :use_cached_page
                iget-object v1, v1, ${cachedReference(8)}
                if-nez v1, :found
                :use_cached_page
                invoke-virtual { v0 }, ${cachedReference(5)}
                move-result-object v1
                if-eqz v1, :no_cursor
                iget-object v1, v1, ${cachedReference(6)}
                :found
                return-object v1

                :no_cursor
                const/4 v0, 0x0
                return-object v0
            """
        )

        val findFeedMethod = providerClass.addStaticMethod(
            "findFeed", listOf(STRING_CLASS), pagerType, 5,
            """
                sget-object v0, $feedPagersField
                invoke-interface { v0 }, $MAP_CLASS->keySet()Ljava/util/Set;
                move-result-object v0
                invoke-interface { v0 }, Ljava/util/Set;->toArray()[Ljava/lang/Object;
                move-result-object v0
                array-length v1, v0
                const/4 v2, 0x0

                :check_feed
                if-ge v2, v1, :not_found
                aget-object v3, v0, v2
                check-cast v3, $pagerType
                invoke-static { v3 }, $nextCursorMethod
                move-result-object v4
                invoke-virtual { p0, v4 }, $STRING_CLASS->equals(Ljava/lang/Object;)Z
                move-result v4
                if-nez v4, :found
                add-int/lit8 v2, v2, 0x1
                goto :check_feed

                :found
                return-object v3

                :not_found
                const/4 v3, 0x0
                return-object v3
            """
        )

        // endregion

        // region Load the page if it is not saved yet.

        // The feed has the next cursor a moment before the page is saved.
        // Without this the cursor is cleared if the page is looked up in between, and swiping ends.
        val requestedCursorField = providerClass.addField("requestedCursor", STRING_CLASS)

        val loadMissingPageMethod = providerClass.addStaticMethod(
            "loadMissingPage", listOf(providerType), STRING_CLASS, 2,
            """
                iget-object v0, p0, $cursorField
                if-eqz v0, :not_loading

                invoke-static { v0 }, $findFeedMethod
                move-result-object v1
                if-eqz v1, :check_requested

                iput-object v0, p0, $requestedCursorField
                invoke-interface { v1 }, $loadNextPageMethod
                return-object v0

                :check_requested
                iget-object v1, p0, $requestedCursorField
                invoke-virtual { v0, v1 }, $STRING_CLASS->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :not_loading
                return-object v0

                :not_loading
                const/4 v0, 0x0
                return-object v0
            """
        )

        // The last place first, to keep the index of the other one.
        listOf(5, 3).forEach { matchIndex ->
            val clearCursorMatch = NextPagerPageFingerprint.instructionMatches[matchIndex]
            val register = clearCursorMatch.getInstruction<TwoRegisterInstruction>().registerA
            val providerRegister = clearCursorMatch.getInstruction<TwoRegisterInstruction>().registerB
            val clearRegister = NextPagerPageFingerprint.instructionMatches[matchIndex - 1]
                .getInstruction<OneRegisterInstruction>().registerA
            if (register != clearRegister) throw PatchException("Unexpected code for a page that is not saved")

            // Only runs if the page was not found. Otherwise the code jumps to the instruction after it.
            NextPagerPageFingerprint.method.addInstructions(
                clearCursorMatch.index,
                """
                    invoke-static { v$providerRegister }, $loadMissingPageMethod
                    move-result-object v$register
                """
            )
        }

        // endregion
    }
}
