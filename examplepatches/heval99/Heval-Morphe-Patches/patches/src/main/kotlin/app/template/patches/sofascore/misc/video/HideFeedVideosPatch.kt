package app.template.patches.sofascore.misc.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.sofascore.controls.SOFASCORE_FEED_VIDEOS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.details.enumWith
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val MEDIA_TYPE = "Lcom/sofascore/model/newNetwork/mediaposts/MediaType;"

/** The feed's post groups (their enum is R8-renamed, its constant names are not). */
internal val FEED_GROUP_NAMES = listOf("NEWS_GROUP", "VIDEO_GROUP", "INFLUENCER_VIDEO_GROUP", "SHORTS_GROUP")

/** On as soon as the patch is picked; the ids are FeedVideos.HIDE_SHORTS and HIDE_INFLUENCERS. */
internal val FEED_VIDEO_FEATURES = listOf("shorts" to "shorts", "influencers" to "influencer videos").map { (key, title) ->
    HevalFeature(
        id = "sofascore.hide_feed_$key",
        name = "Hide $title",
        description = "Hides $title in the Never Miss tab.",
        category = SofascoreControlsCategory.FEED,
        icon = "eye_off",
    )
}

/**
 * The feed repository's page loader (26.12.07: ps9.e(Set, Continuation)Object): it sorts shorts,
 * external videos, influencer videos and articles out of the normal posts. Its class also has the method
 * that puts them back as groups, which has no stable name or string of its own.
 */
internal object FeedPageLoaderFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/util/Set;", "L"),
    filters = listOf(
        fieldAccess(definingClass = MEDIA_TYPE, name = "YTShortVideo", opcode = Opcode.SGET_OBJECT),
        fieldAccess(definingClass = MEDIA_TYPE, name = "InfluencerVideo", opcode = Opcode.SGET_OBJECT),
    ),
)

// The group method walks the posts and, at fixed places, picks a group (vG = one of the enum constants, or
// null), then tests it: `if-eqz vG` takes the next normal post. FeedVideos.group runs in front of that test
// and answers null for a hidden group, so its place gets a normal post and no request is made for it.
@Suppress("unused")
val hideFeedVideosPatch = bytecodePatch(
    name = "Hide shorts and influencer videos",
    description = "Hides shorts and influencer videos in the Never Miss tab.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        val groupEnum = enumWith("INFLUENCER_VIDEO_GROUP", FEED_GROUP_NAMES, "feed group").type
        val grouping = FeedPageLoaderFingerprint.classDef.methods.filter { method ->
            method.returnType == "Ljava/lang/Object;" && method.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;" &&
                method.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == groupEnum } == true
        }.let { found -> found.singleOrNull() ?: throw PatchException("Expected one feed group method, found ${found.map { it.name }}") }
        val label = "${grouping.definingClass}->${grouping.name}"

        val insns = grouping.instructions.toList()
        val picks = insns.indices.filter {
            insns[it].opcode == Opcode.SGET_OBJECT && ((insns[it] as ReferenceInstruction).reference as FieldReference).type == groupEnum
        }
        if (picks.size != FEED_GROUP_NAMES.size) throw PatchException("$label picks ${picks.size} groups, expected ${FEED_GROUP_NAMES.size}")
        val register = (insns[picks.first()] as OneRegisterInstruction).registerA
        // Every pick goes straight to the null test, by a goto or by falling into it.
        val tests = picks.map { pick ->
            val next = insns[pick + 1]
            if (next.opcode in GOTOS) (next as BuilderOffsetInstruction).target.location.index else pick + 1
        }.distinct()
        val test = tests.singleOrNull() ?: throw PatchException("$label tests its groups at $tests, expected one place")
        if (insns[test].opcode != Opcode.IF_EQZ || (insns[test] as OneRegisterInstruction).registerA != register ||
            picks.any { (insns[it] as OneRegisterInstruction).registerA != register }
        ) {
            throw PatchException("$label no longer null-checks the picked group in v$register")
        }

        grouping.addInstructionsAtControlFlowLabelChecked(
            test,
            """
                invoke-static/range { v$register .. v$register }, $SOFASCORE_FEED_VIDEOS->group(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v$register
                check-cast v$register, $groupEnum
            """.trimIndent(),
        )

        FEED_VIDEO_FEATURES.forEach { sofascoreControls.register(it) }
    }
}

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
