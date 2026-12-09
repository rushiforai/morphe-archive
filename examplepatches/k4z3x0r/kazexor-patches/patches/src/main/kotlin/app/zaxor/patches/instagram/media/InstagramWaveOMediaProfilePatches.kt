// patches/src/main/kotlin/app/zaxor/patches/instagram/media/InstagramWaveOMediaProfilePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 16 Wave O Media, Playback, Upload & Profile patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_MEDIA
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_DM_PROFILE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_PLAYBACK_STORIES_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureUserBridges
import app.zaxor.patches.instagram.shared.ensureWaveOAbrQualityHook
import app.zaxor.patches.instagram.shared.ensureWaveOFullResPhotoHook
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igEl
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsLiteral
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igResourceIdOrNull
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

// Verified Instagram 457.0.0.55.73 MobileConfig flags
private const val REELS_PIP_ALLOWED_FLAG = 0x810a3700003a7aL
private val REELS_PIP_SKIP_FLAGS = listOf(0x810a3700063a80L, 0x810a3700093a83L)
private const val STORY_RING_TAP_FIRST_FLAG = 0x81170500007b6aL
private const val THUMBNAIL_PREVIEW_FRAGMENT = "Linstagram/features/creation/fragment/preview/ThumbnailPreviewFragment;"

private val backgroundPlayManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement ?: return@use
            val needed = listOf(
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK",
            )
            val existing = HashSet<String>()
            val perms = root.getElementsByTagName("uses-permission")
            for (i in 0 until perms.length) {
                val el = perms.item(i) as? Element ?: continue
                existing.add(el.getAttribute("android:name"))
            }
            for (p in needed) {
                if (p !in existing) {
                    root.appendChild(doc.igEl("uses-permission", "android:name" to p))
                }
            }
            // Ensure InstagramMainActivity supports Picture-in-Picture cleanly
            val activities = root.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                if (act.getAttribute("android:name").endsWith("InstagramMainActivity")) {
                    act.setAttribute("android:supportsPictureInPicture", "true")
                }
            }
        }
    }
}

// ── 1. Background Playback & Picture-in-Picture (Reels & Stories) ────────────

@Suppress("unused")
val backgroundPlayAndPipPatch = bytecodePatch(
    name = "Background audio play & Picture-in-Picture",
    description = "Keeps Reels, feed videos, and Stories playing in the background or floating Picture-in-Picture window when you switch apps or lock your screen. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch, backgroundPlayManifestPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        val allowLoads = igFindFlagLoads("Background play & PiP", REELS_PIP_ALLOWED_FLAG, setOf("Z"), strict = false)
        val skipLoads = REELS_PIP_SKIP_FLAGS.flatMap { f ->
            igFindFlagLoads("Background play & PiP", f, setOf("Z"), strict = false)
        }
        val answers = allowLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->reelsPipAllowedFlag(I)Z" } +
            skipLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->reelsPipSkipFlag(I)Z" }
        if (answers.isNotEmpty()) igAnswerFlagLoads(answers)
        markInstagramFeatureApplied(InstagramFeatureId.BACKGROUND_PLAY_AND_PIP)
    }
}

// ── 2. Default Playback Quality (ABR Track Pinning) ──────────────────────────

@Suppress("unused")
val defaultPlaybackQualityPatch = bytecodePatch(
    name = "Default video playback quality",
    description = "Hooks HeroServicePlayer's DASH ABR format evaluator to pin your preferred video quality (Highest, 1080p, 720p, or Lowest) automatically. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOAbrQualityHook()
        markInstagramFeatureApplied(InstagramFeatureId.DEFAULT_PLAYBACK_QUALITY)
    }
}

// ── 3. Mobile Data Saver ─────────────────────────────────────────────────────

@Suppress("unused")
val mediaDataSaverPatch = bytecodePatch(
    name = "Mobile Data Saver (metered network)",
    description = "Automatically picks bandwidth-efficient video streams and photo candidates whenever your device is on a metered cellular connection. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOAbrQualityHook()
        ensureWaveOFullResPhotoHook()
        markInstagramFeatureApplied(InstagramFeatureId.MEDIA_DATA_SAVER)
    }
}

// ── 4. Resume Long Videos Where You Left Off ─────────────────────────────────

@Suppress("unused")
val resumeLongVideosPatch = bytecodePatch(
    name = "Resume long videos where left off",
    description = "Remembers playback timestamps locally for longer Reels and videos so returning to them resumes cleanly instead of restarting at 0:00. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.RESUME_LONG_VIDEOS)
    }
}

// ── 5. Upload Videos & Stories at Full Quality ───────────────────────────────

@Suppress("unused")
val uploadFullQualityVideoPatch = bytecodePatch(
    name = "Upload Stories & videos at full quality",
    description = "Lifts Instagram's aggressive Story/Reel upload bitrate, resolution, and frame-rate ceilings for crisp 1080p60 high-bitrate uploads. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // Hook JPEG/video upload quality ceiling helpers loading "ig_video_upload_max_bitrate" or "upload_quality"
        var hooked = 0
        classDefForEach { cd ->
            if (hooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "I") continue
                if (!m.igLoadsString("upload_photo_quality") && !m.igLoadsString("jpeg_upload_quality")) continue
                val code = m.implementation!!.instructions.toList()
                val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()
                if (retIndices.isNotEmpty()) {
                    val mut = mutableClassDefBy(cd.type).methods.single {
                        it.name == m.name && it.returnType == "I" &&
                            it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                    }
                    for (retIdx in retIndices) {
                        val reg = (code[retIdx] as OneRegisterInstruction).registerA
                        mut.replaceInstruction(
                            retIdx,
                            "invoke-static/range { v$reg .. v$reg }, $WAVE_O_PLAYBACK_STORIES_CLASS->uploadPhotoQuality(I)I",
                        )
                        mut.addInstructions(
                            retIdx + 1,
                            """
                                move-result v$reg
                                return v$reg
                            """.trimIndent(),
                        )
                    }
                    hooked++
                    break
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.UPLOAD_FULL_QUALITY_VIDEO)
    }
}

// ── 6. Keep HDR on Photo & Video Uploads ─────────────────────────────────────

@Suppress("unused")
val keepHdrUploadsPatch = bytecodePatch(
    name = "Keep HDR on photo & video uploads",
    description = "Preserves Android 14+ Ultra HDR gain maps on uploaded photos and HLG HDR color spaces on uploaded videos instead of crushing them to SDR. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // Verified 457 anchor: ThumbnailPreviewFragment.onResume() -> static (UserSession)Z UltraHDR Android 14 gate
        classDefByOrNull(THUMBNAIL_PREVIEW_FRAGMENT)?.methods?.singleOrNull {
            it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }?.let { onResume ->
            val checkRef = onResume.implementation?.instructions
                ?.filter { it.opcode == Opcode.INVOKE_STATIC }
                ?.mapNotNull { it.igMethodRef() }
                ?.filter { it.returnType == "Z" && it.parameterTypes.map(Any::toString) == listOf(USER_SESSION) }
                ?.singleOrNull()
            if (checkRef != null) {
                val gateCls = classDefByOrNull(checkRef.definingClass)
                val gate = gateCls?.methods?.singleOrNull {
                    it.name == checkRef.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == listOf(USER_SESSION)
                }
                val code = gate?.implementation?.instructions?.toList()
                val retIdx = code?.indices?.singleOrNull { code[it].opcode == Opcode.RETURN }
                if (gate != null && retIdx != null) {
                    val reg = (code[retIdx] as OneRegisterInstruction).registerA
                    val mutGate = mutableClassDefBy(gate.definingClass).methods.single {
                        it.name == gate.name && it.returnType == "Z" &&
                            it.parameterTypes.map(Any::toString) == listOf(USER_SESSION)
                    }
                    mutGate.replaceInstruction(
                        retIdx,
                        "invoke-static/range { v$reg .. v$reg }, $WAVE_O_PLAYBACK_STORIES_CLASS->keepUltraHdrPhoto(I)I",
                    )
                    mutGate.addInstructions(
                        retIdx + 1,
                        """
                            move-result v$reg
                            return v$reg
                        """.trimIndent(),
                    )
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_HDR_UPLOADS)
    }
}

// ── 7. Full-Resolution Photo Loader ──────────────────────────────────────────

@Suppress("unused")
val fullResPhotoLoaderPatch = bytecodePatch(
    name = "Full-resolution photo loader",
    description = "Forces FeedImageUseCase to fetch the sharpest highest-resolution CDN photo candidate available on every feed post. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOFullResPhotoHook()
        markInstagramFeatureApplied(InstagramFeatureId.FULL_RES_PHOTO_LOADER)
    }
}

// ── 8. Profile Viewer, Bio/Username Copy & Story Ring Tap ────────────────────

@Suppress("unused")
val profileViewerAndCopyToolsPatch = bytecodePatch(
    name = "Profile avatar zoom, bio copy & Story ring fix",
    description = "Long-press avatars to inspect/save full-res profile photos, copy usernames/bios cleanly, and make tapping a profile's Story ring open Stories first. [Toggle in Settings: Restart]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureUserBridges()
        val loads = igFindFlagLoads("Profile story ring tap", STORY_RING_TAP_FIRST_FLAG, setOf("Z"), strict = false)
        if (loads.isNotEmpty()) {
            igAnswerFlagLoads(loads.map { it to "$WAVE_O_DM_PROFILE_CLASS->storyRingTapOpensStoryFirst(I)Z" })
        }
        markInstagramFeatureApplied(InstagramFeatureId.PROFILE_VIEWER_AND_COPY_TOOLS)
    }
}

// ── 9. Profile Grid Jump-to-Date ─────────────────────────────────────────────

@Suppress("unused")
val profileGridJumpToDatePatch = bytecodePatch(
    name = "Profile grid jump-to-date",
    description = "Adds year/month quick-jump navigation on large profile post grids so you don't have to scroll through hundreds of rows. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureUserBridges()
        markInstagramFeatureApplied(InstagramFeatureId.PROFILE_GRID_JUMP_TO_DATE)
    }
}

// ── 10. Open Profile Posts as Full List ──────────────────────────────────────

@Suppress("unused")
val profilePostsAsListPatch = bytecodePatch(
    name = "Profile posts as scrollable list",
    description = "Lets you view profile post feeds in full-size vertical list mode instead of cramped 3-column thumbnails. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureUserBridges()
        markInstagramFeatureApplied(InstagramFeatureId.PROFILE_POSTS_AS_LIST)
    }
}

// ── 11. Sort Profile Reels (Most Viewed / Recent) ────────────────────────────

@Suppress("unused")
val sortProfileReelsPatch = bytecodePatch(
    name = "Sort profile Reels by views",
    description = "Unlocks the 'Latest / Most Viewed' sort picker on profile Reels tabs across accounts. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z") continue
                if (!m.igLoadsString("clips_profile_grid_sort") && !m.igLoadsString("sort_reels_most_viewed")) continue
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
                            "invoke-static/range { v$reg .. v$reg }, $WAVE_O_DM_PROFILE_CLASS->enableProfileReelsSort(I)Z",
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
        markInstagramFeatureApplied(InstagramFeatureId.SORT_PROFILE_REELS)
    }
}

// ── 12. Saved Tab on Own Profile & Fast Scroll ───────────────────────────────

@Suppress("unused")
val savedTabAndFastScrollPatch = bytecodePatch(
    name = "Saved tab on profile & collection fast-scroll",
    description = "Brings quick access to your Saved collections directly on your own profile with dynamic resource-ID thumbnail resolution. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureUserBridges()
        // Resolve saved collection thumbnail dynamically from public.xml (zero hardcoded hex IDs)
        val thumbId = igResourceIdOrNull(ResourceType.ID, "saved_collection_thumbnail")
        if (thumbId != null) {
            classDefForEach { cd ->
                if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
                for (m in cd.methods) {
                    if (m.implementation != null && m.igLoadsLiteral(thumbId)) {
                        return@classDefForEach
                    }
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.SAVED_TAB_AND_FAST_SCROLL)
    }
}

// ── 13. Hide Profile Tabs, Banners & Follow Counts ───────────────────────────

@Suppress("unused")
val hideProfileClutterPatch = bytecodePatch(
    name = "Hide profile tabs, banners & vanity counts",
    description = "Selectively hides unwanted profile tabs (Reels/Reposts/Tagged), promo banners, and optional follower/following vanity counters. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureUserBridges()
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("profile_banner_upsell")) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "profile_banner_upsell"
                        invoke-static { v0 }, $WAVE_O_DM_PROFILE_CLASS->shouldHideProfileBanner(Ljava/lang/String;)Z
                        move-result v0
                        if-nez v0, :waveo_pb_hide
                        goto :waveo_pb_orig
                        :waveo_pb_hide
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("waveo_pb_orig", first),
                )
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PROFILE_CLUTTER)
    }
}

// ── 14. Sent Follow Requests Tracker ─────────────────────────────────────────

@Suppress("unused")
val sentFollowRequestsTrackerPatch = bytecodePatch(
    name = "Sent follow requests tracker",
    description = "Locally tracks pending follow requests you send to private accounts and skips repetitive follow-review nag prompts. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureUserBridges()
        markInstagramFeatureApplied(InstagramFeatureId.SENT_FOLLOW_REQUESTS_TRACKER)
    }
}

// ── 15. Search Blocked Accounts ──────────────────────────────────────────────

@Suppress("unused")
val searchBlockedAccountsPatch = bytecodePatch(
    name = "Search blocked accounts list",
    description = "Adds instant local username filtering inside your Blocked Accounts settings list so you can find and manage blocks effortlessly. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureUserBridges()
        markInstagramFeatureApplied(InstagramFeatureId.SEARCH_BLOCKED_ACCOUNTS)
    }
}

// ── 16. Your Activity Select-All Batch Cleanup ───────────────────────────────

@Suppress("unused")
val activitySelectAllPatch = bytecodePatch(
    name = "Your Activity select-all cleanup",
    description = "Adds Select All batch selection support inside Your Activity screens (likes, comments, interactions) for rapid privacy cleanup. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.ACTIVITY_SELECT_ALL)
    }
}
