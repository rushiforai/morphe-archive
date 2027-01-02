package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.util.MethodUtil

private const val FEED_UNIT_EDGE = "Lcom/facebook/graphql/model/GraphQLFeedUnitEdge;"
private const val FEED_STORY_CATEGORY =
    "Lcom/crossapp/graphql/facebook/enums/GraphQLFeedStoryCategory;"
private const val IMMUTABLE_LIST_BUILDER = "Lcom/google/common/collect/ImmutableList\$Builder;"
private const val HIDES_EDGE_HELPER = "aquaHidesEdge"
private const val HIDES_EDGE_SIG = "$FEED_UNIT_EDGE->$HIDES_EDGE_HELPER($FEED_UNIT_EDGE)Z"
private const val POOL_NO_AD = "-WVCDF-NO-AD"
private const val FB_SHORTS_POOL = "FBShortsSponsoredPool."
private const val HIDE_FEED_ADS = "$FB_FEED->shouldHideFeedAds()Z"
private const val HIDE_PROFILE_ADS = "$FB_FEED->shouldHideProfileAds()Z"
private const val HIDE_STORY_ADS = "$FB_FEED->shouldHideStoryAds()Z"
private const val HIDE_REELS_ADS = "$FB_FEED->shouldHideReelsAds()Z"
private const val HIDE_WATCH_ADS = "$FB_FEED->shouldHideWatchAds()Z"
private const val HIDE_BREAK_ADS = "$FB_FEED->shouldHideBreakAds()Z"

internal object FbAddNewEdgeToCollectionFingerprint : Fingerprint(
    name = "addNewEdgeToCollection",
    returnType = "Z",
    parameters = listOf(IMMUTABLE_LIST_BUILDER, FEED_UNIT_EDGE, "L"),
)

private fun CharSequence.regWidth(): Int =
    if (toString() == "J" || toString() == "D") 2 else 1

private fun Method.localRegisterCount(): Int {
    val paramRegs = (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.sumOf { it.regWidth() }
    return (implementation?.registerCount ?: paramRegs) - paramRegs
}

private fun Method.parameterRegister(paramIndex: Int): String {
    val base = localRegisterCount() + (if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1) +
        parameterTypes.take(paramIndex).sumOf { it.regWidth() }
    return "v$base"
}

private fun argumentRegisters(invoke: Instruction): List<Int> = when (invoke) {
    is RegisterRangeInstruction -> (invoke.startRegister until invoke.startRegister + invoke.registerCount).toList()
    is FiveRegisterInstruction -> listOf(
        invoke.registerC,
        invoke.registerD,
        invoke.registerE,
        invoke.registerF,
        invoke.registerG,
    ).take(invoke.registerCount)
    else -> emptyList()
}

/**
 * Resolves the real feed-collection insertion method.
 * Facebook 583+ turned `addNewEdgeToCollection` into a thin wrapper delegating to a same-class
 * helper (static on 583, private instance on 585) which batch-add also calls directly.
 */
private fun resolveFeedFunnelBody(funnel: MutableMethod): MutableMethod {
    val code = funnel.implementation?.instructions?.toList() ?: return funnel
    val instance = !AccessFlags.STATIC.isSet(funnel.accessFlags)
    val delegates = code.withIndex().mapNotNull { (idx, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
        val isStatic = ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE
        val isDirect = instance && (ins.opcode == Opcode.INVOKE_DIRECT || ins.opcode == Opcode.INVOKE_DIRECT_RANGE)
        if ((isStatic || isDirect) &&
            ref.definingClass == funnel.definingClass &&
            ref.returnType == "Z" &&
            ref.parameterTypes.any { it.toString() == FEED_UNIT_EDGE }
        ) {
            idx to ref
        } else {
            null
        }
    }
    val (at, call) = delegates.singleOrNull() ?: return funnel
    val moveRes = code.getOrNull(at + 1)
    val ret = code.getOrNull(at + 2)
    if (moveRes?.opcode != Opcode.MOVE_RESULT || ret?.opcode != Opcode.RETURN || at + 2 != code.lastIndex) {
        return funnel
    }
    if ((moveRes as OneRegisterInstruction).registerA != (ret as OneRegisterInstruction).registerA) {
        return funnel
    }
    val receiver = if (code[at].opcode == Opcode.INVOKE_STATIC || code[at].opcode == Opcode.INVOKE_STATIC_RANGE) 0 else 1
    val passedRegs = argumentRegisters(code[at])
    if (receiver == 1 && passedRegs.firstOrNull() != funnel.localRegisterCount()) return funnel

    return mutableClassDefBy(call.definingClass).methods.singleOrNull {
        it.name == call.name &&
            it.returnType == call.returnType &&
            it.parameterTypes.map(CharSequence::toString) == call.parameterTypes.map(CharSequence::toString)
    } ?: funnel
}

private fun addHidesEdgeHelper(edgeClass: MutableClass, categoryGetter: String?, feedUnit: Method?) {
    if (edgeClass.methods.any { it.name == HIDES_EDGE_HELPER }) return
    val impl = if (categoryGetter != null && feedUnit != null) {
        MutableMethodImplementation(3)
    } else {
        MutableMethodImplementation(2)
    }
    val helper = ImmutableMethod(
        FEED_UNIT_EDGE,
        HIDES_EDGE_HELPER,
        listOf(ImmutableMethodParameter(FEED_UNIT_EDGE, null, null)),
        "Z",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        impl,
    ).toMutable()

    if (categoryGetter != null && feedUnit != null) {
        helper.addInstructions(
            0,
            """
                invoke-virtual {p0}, $FEED_UNIT_EDGE->$categoryGetter()$FEED_STORY_CATEGORY
                move-result-object v0
                invoke-virtual {p0}, $FEED_UNIT_EDGE->${feedUnit.name}()${feedUnit.returnType}
                move-result-object v1
                invoke-static {v0, v1, p0}, $FB_FEED->shouldDropFeedEdge(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                return v0
            """.trimIndent(),
        )
    } else {
        helper.addInstructions(
            0,
            """
                invoke-static {p0}, $FB_FEED->shouldDropFeedEdge(Ljava/lang/Object;)Z
                move-result v0
                return v0
            """.trimIndent(),
        )
    }
    edgeClass.methods.add(helper)
}

internal fun ensureFacebookFeedEdgeFilterHook() {
    check(FbAddNewEdgeToCollectionFingerprint.matchAll(1..1).size == 1)
    val funnel = FbAddNewEdgeToCollectionFingerprint.method
    val target = resolveFeedFunnelBody(funnel)

    if (target.implementation?.instructions?.any {
            (it as? ReferenceInstruction)?.reference?.toString() == HIDES_EDGE_SIG ||
                (it as? ReferenceInstruction)?.reference?.toString() ==
                "$FB_FEED->shouldDropFeedEdge(Ljava/lang/Object;)Z"
        } == true
    ) return

    val edgeClass = mutableClassDefBy(FEED_UNIT_EDGE)
    val categoryGetter = edgeClass.methods
        .filter { it.returnType == FEED_STORY_CATEGORY && it.parameterTypes.isEmpty() }
        .singleOrNull()?.name
    val feedUnit = edgeClass.methods
        .filter { m ->
            m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "inflateFeedUnit"
                } == true
        }
        .singleOrNull()

    addHidesEdgeHelper(edgeClass, categoryGetter, feedUnit)

    val edgeIndex = target.parameterTypes.indexOfFirst { it.toString() == FEED_UNIT_EDGE }
    check(edgeIndex >= 0) { "${target.definingClass}->${target.name} has no GraphQLFeedUnitEdge parameter" }
    val edgeReg = target.parameterRegister(edgeIndex)

    target.addInstructions(
        0,
        """
            invoke-static/range {$edgeReg .. $edgeReg}, $HIDES_EDGE_SIG
            move-result v0
            if-eqz v0, :keep
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("keep", target.getInstruction(0)),
    )
}

private fun MutableMethod.skipAdWhenEnabled(gate: String, result: String = "const/4 v0, 0x0\nreturn-object v0") {
    if (implementation?.instructions?.any {
            (it as? ReferenceInstruction)?.reference?.toString() == gate
        } == true
    ) return
    if (localRegisterCount() < 1) {
        println("Aqua Facebook: skipped $definingClass->$name (no free local)")
        return
    }
    addInstructions(
        0,
        """
            invoke-static {}, $gate
            move-result v0
            if-eqz v0, :pool_keep
            $result
        """.trimIndent(),
        ExternalLabel("pool_keep", getInstruction(0)),
    )
}

private fun hookReelsAndVideoAdPools() {
    val videoMethods = mutableListOf<MutableMethod>()
    // Watch and promotion slots have separate selectors from VideoHome.
    // Never hook the base pool: it also serves organic Reels.
    val markers = listOf(
        POOL_NO_AD, FB_SHORTS_POOL, "FriendlyFeedSponsoredPool",
        "WatchAdStoryPool", "FBShortsPromotionPool",
    )
    for (marker in markers) {
        runCatching {
            val pools = classDefByStrings(marker, StringComparisonType.EQUALS)
                .filterNot { it.type.startsWith("Lapp/aqua/") }.toList()
            if (pools.isEmpty()) println("Aqua Facebook: no pool for $marker")
            val gate = when (marker) {
                FB_SHORTS_POOL, "FBShortsPromotionPool" -> HIDE_REELS_ADS
                "FriendlyFeedSponsoredPool" -> HIDE_FEED_ADS
                else -> HIDE_WATCH_ADS
            }
            var matched = 0
            for (pool in pools) {
                val candidates = mutableClassDefBy(pool.type).methods.filter { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.returnType.startsWith("L") && m.implementation != null
                }
                val direct = candidates.filter { m ->
                    m.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == POOL_NO_AD
                    } == true
                }
                if (marker == POOL_NO_AD) videoMethods.addAll(direct)
                val targets = candidates.filter { m ->
                    m in direct || videoMethods.any { MethodUtil.methodSignaturesMatch(m, it) } ||
                        (marker == FB_SHORTS_POOL && AccessFlags.PRIVATE.isSet(m.accessFlags) &&
                            m.parameterTypes.size == 5 &&
                            m.parameterTypes.takeLast(3).map { it.toString() } == listOf("Ljava/util/List;", "I", "Z") &&
                            videoMethods.any { it.returnType == m.returnType })
                }
                for (target in targets) {
                    target.skipAdWhenEnabled(gate)
                    matched++
                }
            }
            println("Aqua Facebook: $matched selectors for $marker")
        }.onFailure { println("Aqua Facebook: $marker hook failed: $it") }
    }
}

// Story interstitials are inserted after the feed filter. Preserve the caller's
// original buckets even when the ad data source has already cached a response.
private fun hookStoryAndVideoBreaks() {
    val source = "AdPaginatingBucketStaticInsertionDataSource."
    val buckets = source + "getBuckets"
    val cached = "FBStoriesAdsCachingAdDataSource"
    val parser = "AdBucketParser.parse construct AdBucket"
    val cachedFetch = "AdsPaginatingNetworkAdBucketFetcher"
    val immutableList = "Lcom/google/common/collect/ImmutableList;"
    val adBreak = "Fetch adbreak when already fetching"
    val markers = listOf(buckets, cached, parser, cachedFetch, source + "fetchAds", source + "fetchMoreAds", adBreak)
    for (marker in markers) {
        var matched = 0
        for (owner in classDefByStrings(marker, StringComparisonType.EQUALS).toList()) {
            for (method in mutableClassDefBy(owner.type).methods) {
                if (method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == marker
                    } != true || method.localRegisterCount() < 1
                ) continue
                val params = method.parameterTypes.map { it.toString() }
                val session = "Lcom/facebook/auth/usersession/FbUserSession;"
                when (marker) {
                    buckets, cached -> {
                        // Both providers implement the same organic-list transform.
                        if (AccessFlags.STATIC.isSet(method.accessFlags) || params.size != 3 ||
                            params.first() != session || !params[1].startsWith("L") ||
                            params.last() != immutableList || method.returnType != immutableList
                        ) continue
                        method.skipAdWhenEnabled(HIDE_STORY_ADS, "return-object p3")
                    }
                    parser -> {
                        // The disk reader and all three network callbacks explicitly
                        // skip null (the native invalid-ad result) before inserting.
                        if (params.size != 4 || params.last() != session ||
                            classDefByOrNull(method.returnType)?.superclass != "Lcom/facebook/stories/model/StoryBucket;"
                        ) continue
                        method.skipAdWhenEnabled(HIDE_STORY_ADS)
                    }
                    else -> {
                        if (method.returnType != "V") continue
                        if (marker == adBreak && params.firstOrNull() != session) continue
                        if (marker != adBreak && immutableList !in params) continue
                        if (marker == cachedFetch &&
                            params != listOf(immutableList, "Ljava/lang/Boolean;", "Ljava/lang/Boolean;", "I")
                        ) continue
                        method.skipAdWhenEnabled(if (marker == adBreak) HIDE_BREAK_ADS else HIDE_STORY_ADS, "return-void")
                    }
                }
                matched++
            }
        }
        println("Aqua Facebook: $matched hooks for $marker")
    }
}

// Profile timelines render units directly, without the home feed edge collector.
// Match the getter that selects Facebook's sponsored vs ordinary timeline key.
private fun hookProfileTimelineAds() {
    val marker = "sponsored_timeline_stories_test_key"
    val story = "Lcom/facebook/graphql/model/GraphQLStory;"
    val fanHub = "Lcom/facebook/graphql/model/GraphQLFanHubReelsUnitFeedObject;"
    for (owner in classDefByStrings(marker, StringComparisonType.EQUALS).toList()) {
        val render = mutableClassDefBy(owner.type).methods.singleOrNull {
            it.name == "render" && it.parameterTypes.size == 1 && it.returnType.startsWith("L")
        } ?: continue
        val code = render.implementation?.instructions?.toList() ?: continue
        fun ref(i: Int) = (code.getOrNull(i) as? ReferenceInstruction)?.reference?.toString()
        val ordinary = code.indices.singleOrNull { ref(it) == "timeline_stories_test_key" } ?: continue
        if (ordinary < 3 || code[ordinary - 1].opcode != Opcode.IF_NEZ ||
            code[ordinary - 2].opcode != Opcode.MOVE_RESULT_OBJECT ||
            code[ordinary - 3].opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
        ) continue
        val getter = ref(ordinary - 3) ?: continue
        if (!getter.startsWith("$story->") || !getter.contains("()L")) continue

        // Match the first unit dispatch, not the nested FanHub renderer. Reuse
        // the null component exit after the invalid-story reporter. The type
        // test overwrites its destination on every path that keeps the unit.
        val i = code.indices.singleOrNull {
            it >= 2 && it + 15 < code.size && code[it].opcode == Opcode.INSTANCE_OF &&
                ref(it) == fanHub && code[it - 2].opcode == Opcode.IGET_OBJECT &&
                code[it + 3].opcode == Opcode.CONST_4 && code[it + 4].opcode == Opcode.IF_NEZ &&
                code[it + 6].opcode == Opcode.INVOKE_STATIC && code[it + 7].opcode == Opcode.MOVE_OBJECT &&
                code[it + 14].opcode == Opcode.IF_NEZ && code[it + 15].opcode == Opcode.RETURN_OBJECT
        } ?: continue
        val test = code[i] as TwoRegisterInstruction
        val scratch = test.registerA
        val unit = test.registerB
        val empty = (code[i + 3] as OneRegisterInstruction).registerA
        val copy = code[i + 7] as TwoRegisterInstruction
        if (setOf(scratch, unit, empty).size != 3 ||
            (code[i - 2] as OneRegisterInstruction).registerA != unit ||
            copy.registerB != empty || (code[i + 14] as OneRegisterInstruction).registerA != empty ||
            (code[i + 15] as OneRegisterInstruction).registerA != copy.registerA
        ) continue
        render.addInstructions(
            i,
            """
                instance-of v$scratch, v$unit, $story
                if-eqz v$scratch, :resume_profile
                invoke-static {}, $HIDE_PROFILE_ADS
                move-result v$scratch
                if-eqz v$scratch, :resume_profile
                move-object v$scratch, v$unit
                check-cast v$scratch, $story
                invoke-virtual {v$scratch}, $getter
                move-result-object v$scratch
                if-eqz v$scratch, :resume_profile
                const/4 v$empty, 0x0
                goto/16 :empty_profile
            """.trimIndent(),
            ExternalLabel("resume_profile", render.getInstruction(i)),
            ExternalLabel("empty_profile", render.getInstruction(i + 7)),
        )
        println("Aqua Facebook: profile timeline filter installed in ${owner.type}")
        return
    }
    println("Aqua Facebook: profile timeline layout not recognized")
}

@Suppress("unused")
val facebookHideAdsPatch = patch(
    name = "Hide Facebook ads, suggestions & Reels",
    description = "Filters sponsored posts in News Feed and profile timelines, Story interstitials, Reels/Watch video ad pools and ad breaks, Multi-Ads, People You May Know, Suggested Pages, Feed Reels/Stories, and provides Friends-only Focus Mode in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("hideAdsRegistered")
        ensureFacebookFeedEdgeFilterHook()
        hookReelsAndVideoAdPools()
        hookStoryAndVideoBreaks()
        hookProfileTimelineAds()
    }
}
