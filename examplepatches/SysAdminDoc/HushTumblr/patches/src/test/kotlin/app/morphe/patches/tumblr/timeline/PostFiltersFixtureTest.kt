/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.stringRef
import app.morphe.patches.tumblr.ads.hideAdsPatch
import app.morphe.patches.tumblr.misc.extension.SETTINGS_STATUS
import app.morphe.patches.tumblr.rootmute.DASHBOARD_TAB
import app.morphe.patches.tumblr.rootmute.FRAGMENT
import app.morphe.patches.tumblr.rootmute.dashboardPagePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * The post bridge in each declared build: Tumblr's Post, ReblogTrail and TextBlock each implement
 * their extension interface, and every interface method calls the getter the model's Moshi adapter
 * writes under its key, one the model declares with the same return type. Each post patch then
 * turns its switch and its rule on. What the rules take out is PostRulesTest's.
 */
@Category(FixtureTests::class)
class PostFiltersFixtureTest {
    @Test
    fun `Hide ads reads structured header icons and account ownership with a null-safe bridge`() {
        for (build in Fixtures.declaredBuilds()) {
            val types = setOf(POST, "$POST_HEADER_CONTEXT", POST.removeSuffix(";") + "JsonAdapter;",
                POST_HEADER_CONTEXT.removeSuffix(";") + "JsonAdapter;", "Lcom/tumblr/rumblr/model/post/PostHeaderContext\$ContextIcon;")
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: placement models, adapters and icon enum", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            postJsonPresencePatch.execute(context)
            paidPostBridgePatch.execute(context)
            hideAdsPatch.execute(context)
            val post = context.mutableClassDefBy(POST)
            assertTrue(HUSH_PAID_POST in post.interfaces)
            val icon = post.methods.single { it.name == "hushHeaderIcon" }
            val body = icon.instructionList()
            assertEquals(listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ,
                Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT),
                body.map { it.opcode })
            assertEquals("$POST->e0()$POST_HEADER_CONTEXT", body[0].methodRef().toString())
            assertEquals("$POST_HEADER_CONTEXT->c()Ljava/lang/String;", body[3].methodRef().toString())
            assertEquals(body.take(6).sumOf { it.codeUnits }, body.take(2).sumOf { it.codeUnits } +
                (body[2] as OffsetInstruction).codeOffset)
            assertEquals(0, (body[6] as NarrowLiteralInstruction).narrowLiteral)
            for ((name, target) in mapOf("hushFollowed" to "B1", "hushCanEdit" to "Q")) {
                val direct = post.methods.single { it.name == name }.instructionList()
                assertEquals(listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN), direct.map { it.opcode })
                assertEquals("$POST->$target()Z", direct[0].methodRef().toString())
            }
            val known = post.methods.single { it.name == "hushPaidContextKnown" }.instructionList()
            assertEquals(listOf(Opcode.IGET_BOOLEAN, Opcode.RETURN), known.map { it.opcode })
            assertEquals(POST_PAID_KNOWN, known[0].fieldRef().toString())
            val parser = context.mutableClassDefBy(POST.removeSuffix(";") + "JsonAdapter;")
                .methods.single { it.name == "fromJson" && it.parameterTypes.size == 1 }.instructionList()
            assertEquals(1, parser.count { it.methodRef().toString() == POST_JSON_SET })
            val enum = classes.getValue("Lcom/tumblr/rumblr/model/post/PostHeaderContext\$ContextIcon;")
                .methods.single { it.name == "<clinit>" }.instructionList()
            assertTrue(enum.any { it.stringRef() == "blaze" })
            assertTrue(enum.any { it.stringRef() == "money-alt" })
            assertTrue(enum.any { it.stringRef() == "SPONSORED" })
            for (flag in listOf("hideAds", "timelineAds", "paidPostHeader")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    @Test
    fun `tags belong to the current post field and are absent from the reblog trail adapter`() {
        for (build in Fixtures.declaredBuilds()) {
            val types = POST_BRIDGES.flatMap { listOf(it.model, it.adapter) }.toSet()
            val classes = FixtureDex.classes(build, types)
            val postWriter = classes.getValue(POST.removeSuffix(";") + "JsonAdapter;")
                .methods.single { it.name == "toJson" && it.parameterTypes.size == 2 }.instructionList()
            val tagKey = postWriter.indexOfFirst { it.stringRef() == "tags" }
            assertTrue("${build.name}: current-post tags key", tagKey >= 0)
            val getter = postWriter.drop(tagKey + 1).first { it.methodRef()?.definingClass == POST }.methodRef()!!
            assertEquals("$POST->n1()Ljava/util/List;", getter.toString())
            val tagField = classes.getValue(POST).methods.single { it.name == getter.name && it.parameterTypes.isEmpty() }
                .instructionList().first().fieldRef()!!
            assertEquals(POST, tagField.definingClass)
            assertEquals("f", tagField.name)
            val trailWriter = classes.getValue(REBLOG_TRAIL.removeSuffix(";") + "JsonAdapter;")
                .methods.single { it.name == "toJson" && it.parameterTypes.size == 2 }.instructionList()
            assertTrue("${build.name}: trail has no inherited tags list", trailWriter.none { it.stringRef() == "tags" })
        }
    }

    /**
     * Hide Featured posts reads the header icon through the paid-post bridge without Hide ads: it
     * turns on its own switch and leaves Hide ads' off. The icon it looks for, sparkle, is one the
     * server's header icon enum names.
     */
    @Test
    fun `Hide Featured posts bridges the header icon and turns its switch on`() {
        for (build in Fixtures.declaredBuilds()) {
            val icons = "Lcom/tumblr/rumblr/model/post/PostHeaderContext\$ContextIcon;"
            val types = setOf(POST, POST_HEADER_CONTEXT, POST.removeSuffix(";") + "JsonAdapter;",
                POST_HEADER_CONTEXT.removeSuffix(";") + "JsonAdapter;", icons)
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: the models, their adapters and the icon enum", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            postJsonPresencePatch.execute(context)
            paidPostBridgePatch.execute(context)
            hideFeaturedPostsPatch.execute(context)

            val post = context.mutableClassDefBy(POST)
            assertTrue("${build.name}: Post is a HushPaidPost", HUSH_PAID_POST in post.interfaces)
            assertTrue("${build.name}: Post has the header icon getter", post.methods.any {
                it.name == "hushHeaderIcon" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
            })
            val names = classes.getValue(icons).methods.single { it.name == "<clinit>" }.instructionList()
            assertTrue("${build.name}: the header icons include sparkle", names.any { it.stringRef() == "sparkle" })
            for ((flag, on) in mapOf("hideFeaturedPosts" to 1, "featuredPosts" to 1, "hideAds" to 0, "paidPostHeader" to 0)) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", on, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    @Test
    fun `Hide reblogs bridges the post model and turns its switch on`() =
        check(hideReblogsPatch, "hideReblogs", "reblogPosts")

    /**
     * Hide your own reblogs needs both bridges: the post one to tell a reblog, and the paid one for
     * Tumblr's can_edit. It turns on its own switch and leaves Hide ads' off.
     */
    @Test
    fun `Hide your own reblogs bridges the post and its can_edit and turns its switch on`() {
        for (build in Fixtures.declaredBuilds()) {
            val types = POST_BRIDGES.flatMap { listOf(it.model, it.adapter) }.toSet() + setOf(POST_HEADER_CONTEXT,
                POST_HEADER_CONTEXT.removeSuffix(";") + "JsonAdapter;", "Lcom/tumblr/rumblr/model/post/PostHeaderContext\$ContextIcon;")
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: the models and their adapters", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            postBridgePatch.execute(context)
            postJsonPresencePatch.execute(context)
            paidPostBridgePatch.execute(context)
            hideOwnReblogsPatch.execute(context)

            val post = context.mutableClassDefBy(POST)
            assertTrue("${build.name}: Post is a HushPost", HUSH_POST in post.interfaces)
            assertTrue("${build.name}: Post is a HushPaidPost", HUSH_PAID_POST in post.interfaces)
            val canEdit = post.methods.single { it.name == "hushCanEdit" }.instructionList()
            assertEquals(listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN), canEdit.map { it.opcode })
            assertEquals("$POST->Q()Z", canEdit[0].methodRef().toString())
            for ((flag, on) in mapOf("hideOwnReblogs" to 1, "ownReblogPosts" to 1, "hideAds" to 0, "paidPostHeader" to 0)) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", on, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    @Test
    fun `Hide video posts bridges the post model and turns its switch on`() =
        check(hideVideoPostsPatch, "hideVideoPosts", "videoPosts")

    @Test
    fun `Hide photo posts bridges the post model and turns its switch on`() =
        check(hidePhotoPostsPatch, "hidePhotoPosts", "photoPosts")

    @Test
    fun `Hide text posts bridges the post model and turns its switch on`() =
        check(hideTextPostsPatch, "hideTextPosts", "textPosts")

    @Test
    fun `Hide posts with these words bridges the post model and turns its switch on`() =
        check(hidePostsWithWordsPatch, "hidePostsWithWords", "postWords", "tagPress")

    @Test
    fun `Hide filtered posts bridges the post's filtered note and turns its switch on`() {
        for (build in Fixtures.declaredBuilds()) {
            val types = FILTERED_POST_BRIDGES.flatMap { listOf(it.model, it.adapter) }.toSet()
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: the models and their adapters", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            filteredPostBridgePatch.execute(context)
            hideFilteredPostsPatch.execute(context)

            // The getters each adapter writes under "filtered", "tags" and "content".
            val calls = mapOf(
                "hushFiltered" to "$POST->d0()$FILTERED",
                "hushFilteredTags" to "$FILTERED->b()Ljava/util/List;",
                "hushFilteredContent" to "$FILTERED->a()Ljava/util/List;",
            )
            for (bridge in FILTERED_POST_BRIDGES) {
                val model = context.mutableClassDefBy(bridge.model)
                assertTrue("${build.name}: ${bridge.model} implements ${bridge.bridge}", bridge.bridge in model.interfaces)
                for (getter in bridge.getters) {
                    val added = model.methods.single { it.name == getter.name && it.parameterTypes.isEmpty() }
                    val where = "${build.name}: ${bridge.model}->${getter.name}"
                    assertEquals(where, getter.returnType, added.returnType)
                    assertTrue("$where is public", AccessFlags.PUBLIC.isSet(added.accessFlags))
                    val body = added.instructionList()
                    assertEquals("$where: call, result, return",
                        listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), body.map { it.opcode })
                    assertEquals(where, calls.getValue(getter.name), body[0].methodRef().toString())
                }
            }
            for (flag in listOf("hideFilteredPosts", "filteredPosts")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    /** #18: Keep reblogs in communities reads the getter Post's adapter writes under "community". */
    @Test
    fun `Hide reblogs bridges the community a post was shared to`() {
        assertTrue("Hide reblogs brings the bridge", communityPostBridgePatch in hideReblogsPatch.dependencies)
        for (build in Fixtures.declaredBuilds()) {
            val types = setOf(COMMUNITY_POST_BRIDGE.model, COMMUNITY_POST_BRIDGE.adapter)
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: Post and its adapter", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            communityPostBridgePatch.execute(context)

            val post = context.mutableClassDefBy(POST)
            assertTrue("${build.name}: Post is a HushCommunityPost", HUSH_COMMUNITY_POST in post.interfaces)
            val community = post.methods.single { it.name == "hushCommunity" && it.parameterTypes.isEmpty() }
            assertEquals("${build.name}: hushCommunity returns an object", "Ljava/lang/Object;", community.returnType)
            assertTrue("${build.name}: hushCommunity is public", AccessFlags.PUBLIC.isSet(community.accessFlags))
            val body = community.instructionList()
            assertEquals(listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), body.map { it.opcode })
            assertEquals("${build.name}: the community getter", "$POST->Y0()$SHORT_COMMUNITY_INFO", body[0].methodRef().toString())
        }
    }

    /**
     * #24: the community post switches of Hide suggested communities and Hide text posts tell a
     * community you joined by the getter ShortCommunityInfo's adapter writes under "is_member", and
     * act through the dashboard page hook.
     */
    @Test
    fun `The community switches bridge whether you're a member of a post's community`() {
        for ((name, patch) in listOf("Hide suggested communities" to hideSuggestedCommunitiesPatch,
            "Hide text posts" to hideTextPostsPatch)) {
            assertTrue("$name brings the member bridge", communityMemberBridgePatch in patch.dependencies)
            assertTrue("$name filters the dashboard's pages", dashboardPagePatch in patch.dependencies)
        }
        assertTrue("the member bridge brings the community one", communityPostBridgePatch in communityMemberBridgePatch.dependencies)
        for (build in Fixtures.declaredBuilds()) {
            val types = setOf(COMMUNITY_INFO_BRIDGE.model, COMMUNITY_INFO_BRIDGE.adapter)
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: ShortCommunityInfo and its adapter", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            communityMemberBridgePatch.execute(context)

            val community = context.mutableClassDefBy(SHORT_COMMUNITY_INFO)
            assertTrue("${build.name}: ShortCommunityInfo is a HushCommunityInfo", HUSH_COMMUNITY_INFO in community.interfaces)
            val member = community.methods.single { it.name == "hushCommunityMember" && it.parameterTypes.isEmpty() }
            assertEquals("${build.name}: hushCommunityMember returns a boolean", "Z", member.returnType)
            assertTrue("${build.name}: hushCommunityMember is public", AccessFlags.PUBLIC.isSet(member.accessFlags))
            val body = member.instructionList()
            assertEquals(listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN), body.map { it.opcode })
            assertEquals("${build.name}: the is_member getter", "$SHORT_COMMUNITY_INFO->i()Z", body[0].methodRef().toString())
        }
    }

    /** Hide liked posts bridges the getter Post's adapter writes under "liked" and turns its switch on. */
    @Test
    fun `Hide liked posts bridges the post's liked state and turns its switch on`() {
        for (build in Fixtures.declaredBuilds()) {
            val types = setOf(LIKED_POST_BRIDGE.model, LIKED_POST_BRIDGE.adapter)
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: Post and its adapter", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            likedPostBridgePatch.execute(context)
            hideLikedPostsPatch.execute(context)

            val post = context.mutableClassDefBy(POST)
            assertTrue("${build.name}: Post is a HushLikedPost", HUSH_LIKED_POST in post.interfaces)
            val liked = post.methods.single { it.name == "hushLiked" && it.parameterTypes.isEmpty() }
            assertEquals("${build.name}: hushLiked returns a boolean", "Z", liked.returnType)
            assertTrue("${build.name}: hushLiked is public", AccessFlags.PUBLIC.isSet(liked.accessFlags))
            val body = liked.instructionList()
            assertEquals(listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN), body.map { it.opcode })
            assertEquals("${build.name}: the liked getter", "$POST->C1()Z", body[0].methodRef().toString())
            for (flag in listOf("hideLikedPosts", "likedPosts")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    /**
     * Hide followed blogs in For you adds nothing of its own: the paid post bridge already reads
     * "followed". It checks that a dashboard tab still takes its id and address as arguments and
     * that a fragment still hands its arguments over by name, then turns its switch on.
     */
    @Test
    fun `Hide followed blogs in For you checks the tab's arguments and turns its switch on`() {
        for (build in Fixtures.declaredBuilds()) {
            val types = setOf(DASHBOARD_TAB, FRAGMENT)
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: the tab fragment and Fragment", types, classes.keys)
            val created = classes.getValue(DASHBOARD_TAB).methods.single { it.name == "onCreate" }
            assertTrue("${build.name}: the tab reads both arguments",
                created.instructionList().mapNotNull { it.stringRef() }.containsAll(listOf(TAB_LOGGING_ID, TAB_TIMELINE_URI)))
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            hideFollowedInForYouPatch.execute(context)

            for (flag in listOf("hideFollowedInForYou", "followedInForYou")) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }

    /** Without a tab fragment to read, or a fragment that hands over arguments, the switch stays off. */
    @Test
    fun `Hide followed blogs in For you refuses when the tab can't be told apart`() {
        for (build in Fixtures.declaredBuilds()) {
            for (missing in listOf(DASHBOARD_TAB, FRAGMENT)) {
                val classes = FixtureDex.classes(build, setOf(DASHBOARD_TAB, FRAGMENT) - missing)
                val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
                assertThrows("${build.name}: without $missing", PatchException::class.java) {
                    hideFollowedInForYouPatch.execute(context)
                }
                for (flag in listOf("hideFollowedInForYou", "followedInForYou")) {
                    val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                        .implementation!!.instructions.first()
                    assertEquals("${build.name}: $flag without $missing", 0, (first as NarrowLiteralInstruction).narrowLiteral)
                }
            }
        }
    }

    private fun check(patch: BytecodePatch, status: String, vararg capabilities: String) {
        for (build in Fixtures.declaredBuilds()) {
            val types = POST_BRIDGES.flatMap { listOf(it.model, it.adapter) }.toSet()
            val classes = FixtureDex.classes(build, types)
            assertEquals("${build.name}: the models and their adapters", types, classes.keys)
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)

            postBridgePatch.execute(context)
            postStateBridgePatch.execute(context)
            patch.execute(context)

            for (bridge in POST_BRIDGES + POST_STATE_BRIDGE) {
                val model = context.mutableClassDefBy(bridge.model)
                val original = classes.getValue(bridge.model)
                assertTrue("${build.name}: ${bridge.model} implements ${bridge.bridge}", bridge.bridge in model.interfaces)
                for (getter in bridge.getters) {
                    val added = model.methods.single { it.name == getter.name && it.parameterTypes.isEmpty() }
                    val where = "${build.name}: ${bridge.model}->${getter.name}"
                    assertEquals(where, getter.returnType, added.returnType)
                    assertTrue("$where is public", AccessFlags.PUBLIC.isSet(added.accessFlags))
                    val body = added.instructionList()
                    assertEquals("$where: call, result, return",
                        listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), body.map { it.opcode })
                    val call = body[0].methodRef()!!
                    assertEquals(where, bridge.model, call.definingClass)
                    assertTrue("$where calls ${call.name}, a getter of ${getter.nativeType} the model declares",
                        original.methods.any {
                            it.name == call.name && it.parameterTypes.isEmpty() && it.returnType == getter.nativeType &&
                                call.name !in setOf("hashCode", "toString")
                        })
                }
            }
            for (flag in listOf(status, *capabilities)) {
                val first = context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == flag }
                    .implementation!!.instructions.first()
                assertEquals("${build.name}: $flag", 1, (first as NarrowLiteralInstruction).narrowLiteral)
            }
        }
    }
}
