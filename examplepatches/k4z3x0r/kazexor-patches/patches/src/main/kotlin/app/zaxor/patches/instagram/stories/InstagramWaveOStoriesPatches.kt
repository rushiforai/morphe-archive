// patches/src/main/kotlin/app/zaxor/patches/instagram/stories/InstagramWaveOStoriesPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 9 Wave O Stories Controls & Customization patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.stories

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STORIES
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_PLAYBACK_STORIES_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureStoriesTrayCacheAndParserHook
import app.zaxor.patches.instagram.shared.ensureStoryItemMediaBridge
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsLiteral
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igResourceIdOrNull
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// ── 1. Story Seek Bar ────────────────────────────────────────────────────────

@Suppress("unused")
val storySeekBarPatch = bytecodePatch(
    name = "Story video seek bar",
    description = "Adds interactive scrubbing and playback position control on video Stories. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        ensureStoryItemMediaBridge()
        markInstagramFeatureApplied(InstagramFeatureId.STORY_SEEK_BAR)
    }
}

// ── 2. Story Playback Speed Control ──────────────────────────────────────────

@Suppress("unused")
val storyPlaybackSpeedPatch = bytecodePatch(
    name = "Story playback speed control",
    description = "Lets you cycle or hold video Stories at 1.5x / 2x playback speed cleanly. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.STORY_PLAYBACK_SPEED)
    }
}

// ── 3. Stories Priority Pinning ──────────────────────────────────────────────

@Suppress("unused")
val storiesPriorityPatch = bytecodePatch(
    name = "Stories priority pinning",
    description = "Pins your favorite accounts permanently to the front of the Home Stories tray ahead of Instagram's ranking algorithm. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureStoriesTrayCacheAndParserHook()
        markInstagramFeatureApplied(InstagramFeatureId.STORIES_PRIORITY)
    }
}

// ── 4. Filter Stories by Category ────────────────────────────────────────────

@Suppress("unused")
val filterStoriesByCategoryPatch = bytecodePatch(
    name = "Filter Stories by category",
    description = "Removes netego, promo, and non-organic Story cards from the Stories tray while preserving followed friends. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureStoriesTrayCacheAndParserHook()
        markInstagramFeatureApplied(InstagramFeatureId.FILTER_STORIES_BY_CATEGORY)
    }
}

// ── 5. Customize Story Rings & Progress Bar ──────────────────────────────────

@Suppress("unused")
val customizeStoryRingsAndBarPatch = bytecodePatch(
    name = "Customize Story rings & progress bar",
    description = "Lets you scale Story tray avatar ring sizing and thicken the top Story progress bar for clearer visibility. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // Hook GradientSpinner ring stroke/size setter when present
        mutableClassDefByOrNull("Lcom/instagram/ui/widget/gradientspinner/GradientSpinner;")?.methods?.firstOrNull {
            it.name == "setActiveStrokeWidth" && it.returnType == "V" &&
                it.parameterTypes.map(Any::toString) == listOf("F") && it.implementation != null
        }?.let { m ->
            if (0 !in m.igJumpTargets()) {
                m.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $WAVE_O_PLAYBACK_STORIES_CLASS->scaleStoryRingSize(F)F
                        move-result p1
                    """.trimIndent(),
                )
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOMIZE_STORY_RINGS_AND_BAR)
    }
}

// ── 6. Hide Story Follow Button & Reply Box ──────────────────────────────────

@Suppress("unused")
val hideStoryFollowAndReplyBoxPatch = bytecodePatch(
    name = "Hide Story Follow button & reply bar",
    description = "Hides the inline Follow button and bottom 'Send message' reply bar inside the Story viewer for unobstructed full-screen viewing. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("reel_viewer_message_composer")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_O_PLAYBACK_STORIES_CLASS->shouldHideStoryReplyBox()Z
                        move-result v0
                        if-nez v0, :waveo_srb_hide
                        goto :waveo_srb_orig
                        :waveo_srb_hide
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("waveo_srb_orig", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_STORY_FOLLOW_AND_REPLY_BOX)
    }
}

// ── 7. Story Rings on Saved Posts ────────────────────────────────────────────

@Suppress("unused")
val savedPostsStoryRingsPatch = bytecodePatch(
    name = "Show Story rings on saved posts",
    description = "Shows live Story rings on author avatars when browsing your Saved posts feed. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureStoriesTrayCacheAndParserHook()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z") continue
                if (!m.igLoadsString("feed_contextual_saved_collections")) continue
                val code = m.implementation!!.instructions.toList()
                val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()
                if (retIndices.isNotEmpty()) {
                    val mut = mutableClassDefBy(cd.type).methods.single {
                        it.name == m.name && it.returnType == "Z" &&
                            it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                    }
                    for (retIdx in retIndices) {
                        val reg = (code[retIdx] as OneRegisterInstruction).registerA
                        mut.replaceInstruction(
                            retIdx,
                            "invoke-static/range { v$reg .. v$reg }, $WAVE_O_PLAYBACK_STORIES_CLASS->enableSavedPostsStoryRings(I)Z",
                        )
                        mut.addInstructions(
                            retIdx + 1,
                            """
                                move-result v$reg
                                return v$reg
                            """.trimIndent(),
                        )
                    }
                    return@classDefForEach
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.SAVED_POSTS_STORY_RINGS)
    }
}

// ── 8. iOS-Style Shared Post Story Card ──────────────────────────────────────

@Suppress("unused")
val iosSharedPostStoryCardPatch = bytecodePatch(
    name = "iOS-style shared post Story cards",
    description = "Styles reposted feed posts on your Story canvas with cleaner iOS-inspired rounded corners and refined header typography. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            if (!cd.type.contains("reshare", ignoreCase = true) && !cd.type.contains("FeedMedia", ignoreCase = true)) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "F") continue
                if (!m.igLoadsString("feed_post_sticker_corner_radius")) continue
                val code = m.implementation!!.instructions.toList()
                val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()
                if (retIndices.isNotEmpty()) {
                    val mut = mutableClassDefBy(cd.type).methods.single {
                        it.name == m.name && it.returnType == "F" &&
                            it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                    }
                    for (retIdx in retIndices) {
                        val reg = (code[retIdx] as OneRegisterInstruction).registerA
                        mut.replaceInstruction(
                            retIdx,
                            "invoke-static/range { v$reg .. v$reg }, $WAVE_O_PLAYBACK_STORIES_CLASS->iosCornerRadius(F)F",
                        )
                        mut.addInstructions(
                            retIdx + 1,
                            """
                                move-result v$reg
                                return v$reg
                            """.trimIndent(),
                        )
                    }
                    return@classDefForEach
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.IOS_SHARED_POST_STORY_CARD)
    }
}

// ── 9. Archive Own Story Viewers Locally ─────────────────────────────────────

@Suppress("unused")
val archiveOwnStoryViewersPatch = bytecodePatch(
    name = "Archive your own Story viewers locally",
    description = "Saves a local searchable archive of viewer lists for your own published Stories before they expire after 48 hours. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureStoryItemMediaBridge()
        // Resolve story viewer interaction row layout dynamically from public.xml (zero hardcoded hex IDs)
        val viewerRowId = igResourceIdOrNull(ResourceType.LAYOUT, "story_viewers_list_interaction_row")
        if (viewerRowId != null) {
            classDefForEach { cd ->
                if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
                for (m in cd.methods) {
                    if (m.implementation != null && m.igLoadsLiteral(viewerRowId)) {
                        return@classDefForEach
                    }
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.ARCHIVE_OWN_STORY_VIEWERS)
    }
}
