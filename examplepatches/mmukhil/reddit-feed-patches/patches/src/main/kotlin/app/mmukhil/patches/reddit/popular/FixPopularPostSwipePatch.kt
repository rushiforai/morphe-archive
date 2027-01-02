package app.mmukhil.patches.reddit.popular

import app.mmukhil.patches.reddit.feed.MAX_LOADED_IN_A_ROW
import app.mmukhil.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LISTING_CLASS = "Lcom/reddit/domain/model/listing/Listing;"

/**
 * How many pages without posts are skipped in a row. Feeds can load this many without showing a post.
 */
private const val MAX_SKIPPED_PAGES = MAX_LOADED_IN_A_ROW

/**
 * Opened posts find their neighbours in the saved pages of the feed they came from.
 * Removing ads from listings breaks this in two ways.
 *
 * Reddit saves each promoted post it has not cached as a page of its own, with no sort and no cursor.
 * Without the ad that page is empty. The popular feed has no sort either,
 * so the empty page replaces the first page of the feed and opened posts have nothing to swipe to.
 *
 * A page with no posts and no next page has nothing worth saving, so it is not saved.
 *
 * Pages of the feed can also have nothing but ads. Swiping stops at a page without posts,
 * so the page after it is loaded instead.
 *
 * Reddit does not save a page if nothing is left of it, such as when all its posts are hidden because they were viewed.
 * Then the pages after it can not be found in any feed, so such a page is saved without posts.
 */
@Suppress("unused")
val fixPopularPostSwipePatch = patch(
    name = "Fix swiping between Popular posts",
    description = "Fixes swiping to the next post not working or stopping early for posts opened from Popular " +
            "when ads are hidden, and in any feed when viewed posts are hidden.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        SaveFeedPageFingerprint.let {
            val (sortMatch, unitMatch) = it.instructionMatches
            val sortInstruction = sortMatch.getInstruction<TwoRegisterInstruction>()
            // Overwritten by the matched instruction, so it is free to use before it.
            val freeRegister = sortInstruction.registerA
            val thisRegister = sortInstruction.registerB
            val unitReference = unitMatch.getInstruction<ReferenceInstruction>().reference
            val linksField = "${it.originalClassDef.type}->\$links:$LISTING_CLASS"

            it.method.addInstructions(
                sortMatch.index,
                """
                    iget-object v$freeRegister, v$thisRegister, $linksField
                    invoke-virtual { v$freeRegister }, $LISTING_CLASS->getChildren()Ljava/util/List;
                    move-result-object v$freeRegister
                    invoke-interface { v$freeRegister }, Ljava/util/List;->isEmpty()Z
                    move-result v$freeRegister
                    if-eqz v$freeRegister, :save
                    iget-object v$freeRegister, v$thisRegister, $linksField
                    invoke-virtual { v$freeRegister }, $LISTING_CLASS->getAfter()Ljava/lang/String;
                    move-result-object v$freeRegister
                    if-nez v$freeRegister, :save
                    sget-object v$freeRegister, $unitReference
                    return-object v$freeRegister
                    :save
                    nop
                """
            )
        }

        // Save pages without posts. The check above still skips those that have no next page.
        listOf(
            SaveLoadedPageFingerprint,
            SaveLoadedCachedPageFingerprint,
            CreateSavedPageFingerprint
        ).forEach {
            val checkMatch = it.instructionMatches.last()
            val isEmptyRegister = checkMatch.getInstruction<OneRegisterInstruction>().registerA

            it.method.addInstructions(checkMatch.index, "const/16 v$isEmptyRegister, 0x0")
        }

        LoadFeedPageFingerprint.let {
            val matches = it.instructionMatches
            val databaseInstruction = matches[0].getInstruction<TwoRegisterInstruction>()
            val databaseField = matches[0].getInstruction<ReferenceInstruction>().reference
            val queryClass = matches[1].getInstruction<ReferenceInstruction>().reference
            val queryConstructor = matches[2].getInstruction<ReferenceInstruction>().reference as MethodReference
            val queryRegisters = matches[2].getInstruction<RegisterRangeInstruction>()
            val runQueryMethod = matches[3].getInstruction<ReferenceInstruction>().reference
            val resultClass = matches[5].getInstruction<ReferenceInstruction>().reference
            val getPostsMethod = matches[6].getInstruction<ReferenceInstruction>().reference
            val getPageMethod = matches[7].getInstruction<ReferenceInstruction>().reference
            val nextCursorField = matches[9].getInstruction<ReferenceInstruction>().reference

            // The constructor arguments are still in these registers after the query.
            val queryRegister = queryRegisters.startRegister
            val lastQueryRegister = queryRegister + queryRegisters.registerCount - 1
            val cursorRegister = queryRegister + 1 +
                    queryConstructor.parameterTypes.indexOfFirst { type -> type.toString() == "Ljava/lang/String;" }
            val databaseOwnerRegister = databaseInstruction.registerB

            // The result is in p0, and the other parameters are not used after the query is created.
            it.method.addInstructions(
                matches[5].index + 1,
                """
                    const/16 p3, $MAX_SKIPPED_PAGES
                    :check_page
                    if-eqz p0, :use_page
                    if-eqz p3, :use_page
                    invoke-virtual { p0 }, $getPostsMethod
                    move-result-object p1
                    invoke-interface { p1 }, Ljava/util/List;->isEmpty()Z
                    move-result p1
                    if-eqz p1, :use_page
                    invoke-virtual { p0 }, $getPageMethod
                    move-result-object p1
                    iget-object v$cursorRegister, p1, $nextCursorField
                    invoke-virtual { v$cursorRegister }, Ljava/lang/String;->length()I
                    move-result p1
                    if-eqz p1, :use_page
                    new-instance v$queryRegister, $queryClass
                    invoke-direct/range { v$queryRegister .. v$lastQueryRegister }, $queryConstructor
                    iget-object p1, v$databaseOwnerRegister, $databaseField
                    const/4 p2, 0x0
                    const/4 p4, 0x1
                    invoke-static { p1, p2, p4, v$queryRegister }, $runQueryMethod
                    move-result-object p1
                    if-eqz p1, :use_page
                    check-cast p1, $resultClass
                    move-object p0, p1
                    add-int/lit8 p3, p3, -0x1
                    goto :check_page
                    :use_page
                    nop
                """
            )
        }
    }
}
