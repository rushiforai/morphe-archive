// patches/src/main/kotlin/app/zaxor/patches/reddit/feed/RedditFeedAndFilterPatches.kt
// Kotlin / Morphe Patcher 2.7 / AutoMod Comments, Keyword/Subreddit Filter, NSFW Blocker, Related Posts, Videos For You & View Counts
// Portions derived from bin0culars/bin0culars-patches, bryceaspringfield/morphe, warleysr/reddit-nsfw-blocker & jkennethcarino/adobo (GPL-3.0).

package app.zaxor.patches.reddit.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.zaxor.patches.reddit.settings.redditSettingsMenuPatch
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_FEED
import app.zaxor.patches.reddit.shared.RedditConstants.COMPATIBILITY_REDDIT
import app.zaxor.patches.reddit.shared.RedditConstants.HOOKS_CLASS
import app.zaxor.patches.reddit.shared.RedditFeatureId
import app.zaxor.patches.reddit.shared.RedditLinkToStringFingerprint
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnBool
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnNull
import app.zaxor.patches.reddit.shared.hookRedditEarlyReturnVoid
import app.zaxor.patches.reddit.shared.markRedditFeatureApplied
import app.zaxor.patches.reddit.shared.overrideRedditFieldLive
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val ACCOUNT_PREFS = "Lcom/reddit/domain/model/AccountPreferences;"
private const val SAFE_SEARCH = "Lcom/reddit/domain/SafeSearch;"

// Shared feed-list hook so Keyword Filter and NSFW Blocker never duplicate hooks
private val redditFeedListHookPatch = patch(
    description = "Internal shared feed-list filtering hook for Keyword Filter and NSFW Blocker.",
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(redditSettingsMenuPatch)

    execute {
        var hooked = 0

        // (a) Compose FeedData constructor
        val feedDataToStr = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            filters = listOf(string("FeedData(items=")),
        )
        Fingerprint(
            classFingerprint = feedDataToStr,
            name = "<init>",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
            returnType = "V",
            filters = listOf(methodCall(opcode = Opcode.INVOKE_DIRECT, smali = "Ljava/lang/Object;-><init>()V")),
        ).methodOrNull?.let { ctor ->
            if (ctor.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;") {
                ctor.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->filterFeedList(Ljava/util/List;)Ljava/util/List;
                        move-result-object p1
                    """.trimIndent(),
                )
                hooked++
            }
        }

        // (b) Legacy Listing.<init> children store
        val listingFp = Fingerprint(
            definingClass = "Lcom/reddit/domain/model/listing/Listing;",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
            filters = listOf(
                fieldAccess(
                    opcode = Opcode.IPUT_OBJECT,
                    smali = "Lcom/reddit/domain/model/listing/Listing;->children:Ljava/util/List;",
                ),
            ),
        )
        listingFp.matchOrNull()?.let { m ->
            val idx = m.instructionMatches.first().index
            val reg = (m.method.getInstruction(idx) as TwoRegisterInstruction).registerA
            if (reg < 16) {
                m.method.addInstructions(
                    idx,
                    """
                        invoke-static { v$reg }, $HOOKS_CLASS->filterFeedList(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$reg
                    """.trimIndent(),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Reddit: Could not locate FeedData/Listing constructors for content filtering.")
        }
    }
}

// 1. AutoModerator & Bot Comment Filter (Collapse / Hide / Show live in Aurora Hub)
@Suppress("unused")
val redditAutoModCommentsPatch = patch(
    name = "Collapse or hide AutoModerator & bot comments",
    description = "Live-configurable collapse or hide for u/AutoModerator, App-badged bots, and stickied mod notices across comment threads (GPL-3.0 credit: bin0culars/bin0culars-patches, henr1klmb/henr1k-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_FEED)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.AUTOMOD_COMMENTS)

        fun fillBridge(name: String, smali: String) {
            val m = mutableClassDefByOrNull(HOOKS_CLASS)?.methods?.firstOrNull { it.name == name }
                ?: throw PatchException("Reddit: Bridge method $name missing on $HOOKS_CLASS.")
            m.addInstructions(0, smali)
        }

        fun hookListCtor(marker: String, extMethod: String): Boolean {
            val match = Fingerprint(
                name = "toString",
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                strings = listOf(marker),
            ).matchOrNull() ?: return false
            val ctor = match.classDef.methods.firstOrNull {
                it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;" && it.implementation != null
            } ?: return false
            ctor.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->$extMethod(Ljava/util/List;)Ljava/util/List;
                    move-result-object p1
                """.trimIndent(),
            )
            return true
        }

        var hooked = 0
        if (hookListCtor("SetComments(comments=", "filterComments")) hooked++
        if (hookListCtor("SetCommentTrees(commentTrees=", "filterTrees")) hooked++
        if (hookListCtor("AppendCommentTrees(commentTrees=", "filterTrees")) hooked++
        if (hooked == 0) {
            throw PatchException("Reddit: Could not locate comment-list constructors for AutoMod filtering.")
        }

        val commentClass = mutableClassDefByOrNull("Lcom/reddit/domain/model/Comment;")
            ?: throw PatchException("Reddit: Lcom/reddit/domain/model/Comment; not found.")
        val collapsedField = commentClass.fields.firstOrNull { it.name == "collapsed" && it.type == "Z" }
            ?: throw PatchException("Reddit: collapsed:Z field not found on Comment.")
        collapsedField.accessFlags =
            (collapsedField.accessFlags and AccessFlags.FINAL.value.inv() and AccessFlags.PRIVATE.value.inv()) or
                AccessFlags.PUBLIC.value

        fillBridge("isComment", "instance-of p0, p0, Lcom/reddit/domain/model/Comment;\nreturn p0")
        fillBridge("authorOf", "check-cast p0, Lcom/reddit/domain/model/Comment;\ninvoke-virtual { p0 }, Lcom/reddit/domain/model/Comment;->getAuthor()Ljava/lang/String;\nmove-result-object p0\nreturn-object p0")
        fillBridge("depthOf", "check-cast p0, Lcom/reddit/domain/model/IComment;\ninvoke-virtual { p0 }, Lcom/reddit/domain/model/IComment;->getDepth()I\nmove-result p0\nreturn p0")
        fillBridge("collapse", "check-cast p0, Lcom/reddit/domain/model/Comment;\niput-boolean p1, p0, Lcom/reddit/domain/model/Comment;->collapsed:Z\nreturn-void")
        fillBridge("accountTypeOf", "check-cast p0, Lcom/reddit/domain/model/Comment;\ninvoke-virtual { p0 }, Lcom/reddit/domain/model/Comment;->getAccountType()Lcom/reddit/domain/model/AccountType;\nmove-result-object p0\nreturn-object p0")
        fillBridge("appAccountType", "sget-object v0, Lcom/reddit/domain/model/AccountType;->APP:Lcom/reddit/domain/model/AccountType;\nreturn-object v0")
        fillBridge("isStickied", "check-cast p0, Lcom/reddit/domain/model/Comment;\ninvoke-virtual { p0 }, Lcom/reddit/domain/model/Comment;->getStickied()Z\nmove-result p0\nreturn p0")

        val treeMatch = Fingerprint(
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf("CommentTree(rootCommentId="),
        ).matchOrNull()
        val treeArrField = treeMatch?.classDef?.fields?.firstOrNull { it.type == "Ljava/util/ArrayList;" }
        if (treeMatch != null && treeArrField != null) {
            val tType = treeMatch.classDef.type
            fillBridge(
                "treeComments",
                "check-cast p0, $tType\niget-object p0, p0, $tType->${treeArrField.name}:Ljava/util/ArrayList;\nreturn-object p0",
            )
        }
    }
}

// 2. Keyword, Subreddit & Author Content Filter
@Suppress("unused")
val redditKeywordFilterPatch = patch(
    name = "Keyword & subreddit content filter",
    description = "Live-configurable filtering of Reddit feed posts by custom blocked keywords, subreddits, and authors configured inside Reddit X0R Control Hub (GPL-3.0 credit: bryceaspringfield/morphe, ineednotitle/Proteus-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_FEED)
    dependsOn(redditFeedListHookPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.KEYWORD_CONTENT_FILTER)
    }
}

// 3. Block NSFW Content (Safe Search + Over-18 Guard + Blur)
@Suppress("unused")
val redditBlockNsfwPatch = patch(
    name = "Block NSFW content",
    description = "Opt-in safe-search enforcement, over-18 lockout, NSFW thumbnail blurring, and mature feed post filtering (GPL-3.0 credit: warleysr/reddit-nsfw-blocker).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_FEED)
    dependsOn(redditFeedListHookPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.BLOCK_NSFW_CONTENT)
        var hooked = 0

        Fingerprint(definingClass = ACCOUNT_PREFS, name = "getOver18", returnType = "Z", parameters = emptyList())
            .methodOrNull?.let { if (hookRedditEarlyReturnBool(it, "isBlockNsfwActive", false)) hooked++ }
        Fingerprint(definingClass = ACCOUNT_PREFS, name = "getSearchIncludeOver18", returnType = "Z", parameters = emptyList())
            .methodOrNull?.let { if (hookRedditEarlyReturnBool(it, "isBlockNsfwActive", false)) hooked++ }

        Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "Z",
            parameters = emptyList(),
            filters = listOf(
                methodCall(opcode = Opcode.INVOKE_INTERFACE, smali = "Lcom/reddit/session/Session;->isIncognito()Z"),
                string("nsfw_over18_enabled"),
                methodCall(opcode = Opcode.INVOKE_VIRTUAL, smali = "$ACCOUNT_PREFS->getOver18()Z"),
            ),
        ).methodOrNull?.let { if (hookRedditEarlyReturnBool(it, "isBlockNsfwActive", false)) hooked++ }

        Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "Z",
            parameters = emptyList(),
            filters = listOf(
                methodCall(opcode = Opcode.INVOKE_INTERFACE, smali = "Lcom/reddit/session/Session;->isIncognito()Z"),
                string("nsfw_blur_enabled"),
                methodCall(opcode = Opcode.INVOKE_VIRTUAL, smali = "$ACCOUNT_PREFS->getNoProfanity()Z"),
            ),
        ).methodOrNull?.let { if (hookRedditEarlyReturnBool(it, "isBlockNsfwActive", true)) hooked++ }

        val safeSearchFp = Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = SAFE_SEARCH,
            parameters = emptyList(),
            filters = listOf(string("com.reddit.search.repository.SAFE_SEARCH_ENUM")),
        )
        safeSearchFp.matchOrNull()?.let {
            Fingerprint(
                classFingerprint = safeSearchFp,
                accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
                returnType = "Z",
                parameters = emptyList(),
                filters = listOf(string("com.reddit.search.repository.SAFE_SEARCH_ENABLED")),
            ).methodOrNull?.let { m -> if (hookRedditEarlyReturnBool(m, "isBlockNsfwActive", true)) hooked++ }
        }

        if (hooked == 0) {
            throw PatchException("Reddit: Could not locate NSFW/SafeSearch targets.")
        }
    }
}

// 4. Hide Related Posts
@Suppress("unused")
val redditHideRelatedPostsPatch = patch(
    name = "Hide related posts",
    description = "Live-toggleable removal of the Related Posts recommendation section at the bottom of posts (GPL-3.0 credit: jkennethcarino/adobo).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_FEED)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_RELATED_POSTS)
        val toStr = Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            filters = listOf(string("RelatedPostLazyListSection(id=")),
        )
        val m = Fingerprint(
            classFingerprint = toStr,
            returnType = "V",
            filters = listOf(string("related_posts_label", StringComparisonType.STARTS_WITH)),
        ).methodOrNull ?: throw PatchException("Reddit: RelatedPostLazyListSection renderer not found.")
        if (!hookRedditEarlyReturnVoid(m, "isHideRelatedPostsActive")) {
            throw PatchException("Reddit: RelatedPostLazyListSection lacks local register.")
        }
    }
}

// 5. Hide Videos For You Carousel
@Suppress("unused")
val redditHideVideosForYouPatch = patch(
    name = "Hide videos for you carousel",
    description = "Live-toggleable removal of the Videos For You recommendation carousel between feed posts (GPL-3.0 credit: jkennethcarino/adobo).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_FEED)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_VIDEOS_FOR_YOU)
        val m = Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "L",
            parameters = listOf("L", "L"),
            filters = listOf(
                checkCast("/VideoCarouselVariant;"),
                fieldAccess(definingClass = "/VideoCarouselVariant;", name = "LIST"),
                fieldAccess(definingClass = "/VideoCarouselLayout;", name = "LIST"),
                fieldAccess(definingClass = "/VideoCarouselLayout;", name = "PAGER"),
            ),
        ).methodOrNull ?: throw PatchException("Reddit: VideoCarouselConverter not found.")
        if (!hookRedditEarlyReturnNull(m, "isHideVideosForYouActive")) {
            throw PatchException("Reddit: VideoCarouselConverter lacks local register.")
        }
    }
}

// 6. Hide Post View Counts
@Suppress("unused")
val redditHideViewCountsPatch = patch(
    name = "Hide post view counts",
    description = "Live-toggleable removal of view count indicators from post headers (GPL-3.0 credit: jkennethcarino/adobo).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    category(CATEGORY_FEED)
    dependsOn(redditSettingsMenuPatch)

    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_VIEW_COUNTS)
        var hooked = 0
        setOf(
            "ActionCellFragment(id=" to ", viewCount=",
            "MetadataCellFragment(id=" to ", viewCount=",
            "MetadataHeaderElement(linkId=" to ", viewsCount=",
        ).forEach { (clsMarker, fieldMarker) ->
            val fp = Fingerprint(
                returnType = "Ljava/lang/String;",
                parameters = emptyList(),
                filters = listOf(
                    string(clsMarker),
                    string(fieldMarker),
                    opcode(Opcode.INVOKE_VIRTUAL, MatchAfterImmediately()),
                    opcode(Opcode.IGET_OBJECT, MatchAfterImmediately()),
                ),
            )
            if (fp.overrideRedditFieldLive("filterHideViewCountsObj", false)) hooked++
        }
        Fingerprint(
            classFingerprint = RedditLinkToStringFingerprint,
            name = "getViewCount",
            returnType = "Ljava/lang/Long;",
            parameters = emptyList(),
        ).methodOrNull?.let { if (hookRedditEarlyReturnNull(it, "isHideViewCountsActive")) hooked++ }

        if (hooked == 0) {
            throw PatchException("Reddit: Could not locate post view-count targets.")
        }
    }
}
