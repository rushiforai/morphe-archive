package app.mmukhil.patches.reddit.feed

import app.mmukhil.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.mmukhil.patches.shared.addField
import app.mmukhil.patches.shared.addStaticMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MAP_CLASS = "Ljava/util/Map;"
private const val REFRESH_TYPE_CLASS = "Lcom/reddit/feeds/ui/events/FeedRefreshType;"

// Places in the array that is kept for each feed.
private const val LAST_VISIBLE = 0
private const val THRESHOLD = 1
private const val LOADED_IN_A_ROW = 2

/**
 * How many pages in a row are loaded without scrolling. They are loaded one after another.
 */
internal const val MAX_LOADED_IN_A_ROW = 20

/**
 * Reddit only loads the next page of a feed when the visible posts change.
 * Patches that hide posts can leave a page with nothing to show. Then nothing changes,
 * and the feed stays at "Loading" without loading anything.
 *
 * The last scroll position is remembered. After a page has loaded, the same check as for scrolling is done again
 * with the new number of posts, and the next page is loaded if there still are too few.
 */
@Suppress("unused")
val fixStuckFeedPatch = patch(
    name = "Fix feed stuck on loading",
    description = "Fixes feeds that stay at \"Loading\" when hidden posts leave nothing to show, " +
            "such as after a refresh with viewed posts hidden.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        val handlerClass = ScrolledFeedStateFingerprint.classDef
        val matches = ScrolledFeedStateFingerprint.instructionMatches
        fun reference(index: Int) = matches[index].getInstruction<ReferenceInstruction>().reference

        val getStateMethod = reference(0) as MethodReference
        val loadNextPageMethod = reference(7) as MethodReference
        val feedType = getStateMethod.definingClass
        if (loadNextPageMethod.definingClass != feedType) throw PatchException("Scrolling does not load the next page")

        if (handlerClass.methods.any { it.name == "<clinit>" }) {
            throw PatchException("The class that handles scrolling already has a static initializer")
        }

        // Weak keys, so closed feeds are not kept in memory.
        val feedsField = handlerClass.addField(
            "feeds", MAP_CLASS, AccessFlags.STATIC.value or AccessFlags.FINAL.value
        )
        handlerClass.addStaticMethod(
            "<clinit>", emptyList(), "V", 1,
            """
                new-instance v0, Ljava/util/WeakHashMap;
                invoke-direct { v0 }, Ljava/util/WeakHashMap;-><init>()V
                invoke-static { v0 }, Ljava/util/Collections;->synchronizedMap($MAP_CLASS)$MAP_CLASS
                move-result-object v0
                sput-object v0, $feedsField
                return-void
            """,
            AccessFlags.CONSTRUCTOR.value
        )

        val getFeedMethod = handlerClass.addStaticMethod(
            "getFeed", listOf(feedType), "[I", 2,
            """
                sget-object v0, $feedsField
                invoke-interface { v0, p0 }, $MAP_CLASS->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v1
                check-cast v1, [I
                if-nez v1, :found
                const/4 v1, 0x3
                new-array v1, v1, [I
                invoke-interface { v0, p0, v1 }, $MAP_CLASS->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                :found
                return-object v1
            """
        )

        // region Remember the scroll position.

        val onScrolledMethod = handlerClass.addStaticMethod(
            "onScrolled", listOf(feedType, "I", "I"), "V", 2,
            """
                invoke-static { p0 }, $getFeedMethod
                move-result-object v0
                const/4 v1, $LAST_VISIBLE
                aput p1, v0, v1
                const/4 v1, $THRESHOLD
                aput p2, v0, v1
                return-void
            """
        )

        ScrolledFeedStateFingerprint.method.apply {
            // Other patches may have changed the method, so the match is not used for the position.
            val loadIndex = instructions.indexOfFirst {
                it.opcode == Opcode.INVOKE_INTERFACE && (it as ReferenceInstruction).reference == loadNextPageMethod
            }
            val compareInstruction = instructions[loadIndex - 1]
            val subtractInstruction = instructions[loadIndex - 2]
            if (compareInstruction.opcode != Opcode.IF_GT || subtractInstruction.opcode != Opcode.SUB_INT_2ADDR) {
                throw PatchException("Unexpected check for loading the next page")
            }
            val feedRegister = (instructions[loadIndex] as FiveRegisterInstruction).registerC
            val lastVisibleRegister = (subtractInstruction as TwoRegisterInstruction).registerB
            val thresholdRegister = (compareInstruction as TwoRegisterInstruction).registerB

            addInstructions(
                loadIndex - 1,
                "invoke-static { v$feedRegister, v$lastVisibleRegister, v$thresholdRegister }, $onScrolledMethod"
            )
        }

        // endregion

        // region Check again after a page was loaded.

        val stateClass = reference(2)
        val onPageLoadedMethod = handlerClass.addStaticMethod(
            "onPageLoaded", listOf(feedType), "V", 5,
            """
                invoke-interface { p0 }, $getStateMethod
                move-result-object v0
                invoke-virtual { v0 }, ${reference(1)}
                move-result-object v0
                check-cast v0, $stateClass

                iget-object v1, v0, ${reference(5)}
                sget-object v2, ${reference(6)}
                if-ne v1, v2, :done

                iget-object v0, v0, ${reference(3)}
                invoke-interface { v0 }, ${reference(4)}
                move-result v0

                invoke-static { p0 }, $getFeedMethod
                move-result-object v1
                const/4 v2, $LAST_VISIBLE
                aget v2, v1, v2
                const/4 v3, $THRESHOLD
                aget v3, v1, v3
                add-int/2addr v2, v3
                const/4 v3, $LOADED_IN_A_ROW
                if-le v0, v2, :too_few
                const/4 v4, 0x0
                aput v4, v1, v3
                goto :done

                :too_few
                aget v4, v1, v3
                const/16 v2, $MAX_LOADED_IN_A_ROW
                if-ge v4, v2, :done
                add-int/lit8 v4, v4, 0x1
                aput v4, v1, v3
                invoke-interface { p0 }, $loadNextPageMethod

                :done
                return-void
            """
        )

        FeedPageJobFingerprint.let {
            val match = it.instructionMatches[0]
            val feedRegister = match.getInstruction<FiveRegisterInstruction>().registerC

            it.method.addInstructions(match.index + 1, "invoke-static { v$feedRegister }, $onPageLoadedMethod")
        }

        CachedFeedPageJobFingerprint.let {
            val (continueMatch, feedMatch, endMatch) = it.instructionMatches
            val feedInstruction = feedMatch.getInstruction<TwoRegisterInstruction>()
            val feedRegister = feedInstruction.registerA
            val jobRegister = feedInstruction.registerB

            // The register still has the feed if loading the page did not have to wait.
            // The last place first, to keep the index of the other one.
            it.method.addInstructions(endMatch.index + 1, "invoke-static { v$feedRegister }, $onPageLoadedMethod")
            it.method.addInstructions(
                continueMatch.index + 1,
                "iget-object v$feedRegister, v$jobRegister, ${feedMatch.getInstruction<ReferenceInstruction>().reference}"
            )
        }

        // endregion

        // region Start over after a refresh.

        val onRefreshMethod = handlerClass.addStaticMethod(
            "onRefresh", listOf(feedType), "V", 3,
            """
                invoke-static { p0 }, $getFeedMethod
                move-result-object v0
                const/4 v1, 0x0
                const/4 v2, $LAST_VISIBLE
                aput v1, v0, v2
                const/4 v2, $LOADED_IN_A_ROW
                aput v1, v0, v2
                return-void
            """
        )

        listOf(
            (FeedPageJobFingerprint.instructionMatches[0]
                .getInstruction<ReferenceInstruction>().reference as MethodReference).definingClass,
            (CachedFeedPageJobFingerprint.instructionMatches[1]
                .getInstruction<ReferenceInstruction>().reference as FieldReference).type
        ).forEach {
            val feedClass = mutableClassDefBy(it)
            if (feedType !in feedClass.interfaces) throw PatchException("Not a feed: ${feedClass.type}")
            feedClass.methods.single { method ->
                method.returnType == "V" && !AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.parameterTypes.map(CharSequence::toString) == listOf(REFRESH_TYPE_CLASS, "Z")
            }.addInstructions(0, "invoke-static { p0 }, $onRefreshMethod")
        }

        // endregion
    }
}
