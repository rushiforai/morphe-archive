/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/feed/PhotosWave25EcosystemApexPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Wave 25 Apex Photos Patches

package app.zaxor.patches.photos.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_CLEAN_AI
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_MEDIA_DCIM
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_PRIVACY
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SYSTEM
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_VIEWER
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosIndexAfterSuperCall
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import app.zaxor.patches.photos.shared.photosMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val FLOATING_TAB_BAR_DESC = "Lcom/google/android/apps/photos/tabbar/FloatingTabBarLayout;"
private const val STORY_VIEW_ACTIVITY_DESC = "Lcom/google/android/apps/photos/stories/StoryViewActivity;"

private val MFY_CREATIONS_RESTORE_FLAGS = listOf(
    "debug.photos.enable_made_for_you",
    "debug.photos.enable_made_for_you_carousel",
    "debug.photos.enable_made_for_you_card_sync",
    "debug.photos.enable_made_for_you_assistant_card_backfill",
    "debug.photos.enable_saved_creations_button",
    "debug.photos.enable_link_back_sender_saved_creations",
    "debug.photos.enable_eoy_raw_stream_download",
    "debug.photos.enable_omakase_collage_carousel",
    "debug.photos.enable_remix_creations_in_mfy_carousel",
)

private val AI_MODEL_PREFETCH_ENABLE_FLAGS = listOf(
    "debug.photos.enable_10x_autodownload",
    "debug.photos.enable_async_auto_download_prepare",
    "debug.photos.enable_sequential_editor_effect_model_downloads",
    "debug.photos.force_download_segmentation_model",
    "debug.photos.filoli_model_downloading",
    "debug.photos.filoli_hdrify_model_download",
    "debug.photos.enable_magic_eraser_v3_models",
    "debug.photos.enable_model_v3",
    "debug.photos.enable_unblur_triggering",
    "debug.photos.enable_video_unblur",
    "debug.photos.enable_varenyky_audio_magic_eraser",
    "debug.photos.enable_background_blur",
)

private val AI_MODEL_PREFETCH_SUPPRESS_FLAGS = listOf(
    "debug.photos.delay_mdd_schedule_task",
    "debug.photos.enable_device_tier_based_model_deletion",
)

private val STORY_TYPOGRAPHY_FLAGS = listOf(
    "debug.photos.enable_varenyky_fonts_v2",
    "debug.photos.markup_font_select",
    "debug.photos.enable_gsf_in_font_prefetch_pbj",
    "debug.photos.enable_memory_cache_for_fonts",
    "debug.photos.enable_memories_carousel_subtitles",
    "debug.photos.enable_memories_carousel_mixin_vm",
)

@Suppress("unused")
val photosRestoreCreationsArchivePatch = bytecodePatch(
    name = "Restore Creations & Made-for-You archive",
    description = "Re-enables classic Made-for-You Creations cards, saved creations buttons, and raw creation downloads, paired with an offline Creations Archive exporter inside Aurora Hub. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_CLEAN_AI)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.RESTORE_MADE_FOR_YOU_CREATIONS)
        var wired = 0
        for (flagKey in MFY_CREATIONS_RESTORE_FLAGS) {
            if (wirePhotosOptionalBooleanSupplier(flagKey, "RESTORE_MFY_CREATIONS_SUPPLIER")) {
                wired++
            }
        }
        if (wired == 0) {
            throw PatchException("Photos: No Made-for-You / Creations Phenotype BooleanSupplier anchors found.")
        }
    }
}

@Suppress("unused")
val photosProactiveAiModelPrefetchPatch = bytecodePatch(
    name = "Proactive on-device AI & MDD prefetcher",
    description = "Enables eager background pre-fetching of on-device AI editor models (Magic Eraser v3, Unblur, HDRify, Audio Eraser, Segmentation) while suppressing MDD schedule delays and low-tier model pruning. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PROACTIVE_AI_MODEL_PREFETCH)
        var wired = 0
        for (flagKey in AI_MODEL_PREFETCH_ENABLE_FLAGS) {
            if (wirePhotosOptionalBooleanSupplier(flagKey, "PROACTIVE_AI_PREFETCH_ON_SUPPLIER")) {
                wired++
            }
        }
        for (flagKey in AI_MODEL_PREFETCH_SUPPRESS_FLAGS) {
            if (wirePhotosOptionalBooleanSupplier(flagKey, "PROACTIVE_AI_PREFETCH_OFF_SUPPLIER")) {
                wired++
            }
        }
        if (wired == 0) {
            throw PatchException("Photos: No proactive AI / MDD prefetch Phenotype anchors found.")
        }
    }
}

internal fun applyPhotosFloatingDockAndStoryTypographyHooks() {
    var hookedAnchors = 0

    for (flagKey in STORY_TYPOGRAPHY_FLAGS) {
        if (wirePhotosOptionalBooleanSupplier(flagKey, "STORY_TYPOGRAPHY_ON_SUPPLIER")) {
            hookedAnchors++
        }
    }

    // 1. Native FloatingTabBarLayout.onLayout(ZIIII)V hook -> PhotosHooks.onFloatingTabBarLaidOut(ViewGroup)
    val tabBarCls = classDefByOrNull(FLOATING_TAB_BAR_DESC)
    if (tabBarCls != null) {
        val mutTabBar = mutableClassDefBy(FLOATING_TAB_BAR_DESC)
        val onLayout = mutTabBar.methods.firstOrNull {
            it.name == "onLayout" && it.returnType == "V" && it.parameterTypes.size == 5
        }
        if (onLayout != null && onLayout.implementation != null) {
            val inserted = insertSafeReturnVoidHook(
                method = onLayout,
                invokeInstruction = "invoke-static {p0}, $HOOKS_CLASS->onFloatingTabBarLaidOut(Landroid/view/ViewGroup;)V",
                patchLabel = "Photos FloatingTabBarLayout.onLayout",
                0,
            )
            if (inserted > 0) {
                hookedAnchors++
            }
        }
    }

    // 2. Native StoryViewActivity.onStart()V hook -> PhotosHooks.onStoryActivityStarted(Activity)
    val storyCls = classDefByOrNull(STORY_VIEW_ACTIVITY_DESC)
    if (storyCls != null) {
        val mutStory = mutableClassDefBy(STORY_VIEW_ACTIVITY_DESC)
        val onStart = mutStory.methods.firstOrNull {
            it.name == "onStart" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        if (onStart != null && onStart.implementation != null) {
            val insertIdx = onStart.photosIndexAfterSuperCall("onStart")
            onStart.addInstruction(
                insertIdx,
                "invoke-static {p0}, $HOOKS_CLASS->onStoryActivityStarted(Landroid/app/Activity;)V",
            )
            hookedAnchors++
        }
    }

    if (hookedAnchors == 0) {
        throw PatchException("Photos: No FloatingTabBarLayout, StoryViewActivity, or Story font anchors found.")
    }
}

internal fun applyPhotosExternalUsbOtgHooks() {
    var hookedSites = 0

    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (AccessFlags.INTERFACE.isSet(cls.accessFlags) || AccessFlags.ABSTRACT.isSet(cls.accessFlags)) {
            return@classDefForEach
        }
        for (m in cls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            val targets = mutableListOf<Pair<Int, Int>>() // (moveIdx, resReg)
            for (i in 0 until insns.size - 1) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = insn.photosMethodRef() ?: continue
                if (ref.definingClass != "Landroid/os/storage/StorageVolume;" ||
                    ref.name != "isRemovable" ||
                    ref.returnType != "Z" ||
                    ref.parameterTypes.isNotEmpty()
                ) {
                    continue
                }
                val next = insns[i + 1]
                if (next.opcode != Opcode.MOVE_RESULT) continue
                val resReg = (next as? OneRegisterInstruction)?.registerA ?: continue
                if (resReg < 16) {
                    targets.add(Pair(i + 1, resReg))
                }
            }
            if (targets.isEmpty()) continue
            val mut = photosMutable(app.zaxor.patches.photos.shared.PhotosMethodHit(cls, m))
            for ((moveIdx, resReg) in targets.asReversed()) {
                mut.addInstructions(
                    moveIdx + 1,
                    """
                        invoke-static {v$resReg}, $HOOKS_CLASS->onStorageVolumeRemovableCheck(Z)Z
                        move-result v$resReg
                    """.trimIndent(),
                )
                hookedSites++
            }
        }
    }

    if (hookedSites == 0) {
        throw PatchException("Photos: No StorageVolume.isRemovable() call sites found for External SD / USB OTG bridge.")
    }
}

private val PRO_VIDEO_BOOST_RELIGHTING_FLAGS = listOf(
    "debug.photos.enable_snapper_video_boost",
    "debug.photos.enable_video_boost_sync_processor",
    "debug.photos.enable_epi_resolution_for_relighting_effect",
    "debug.photos.enable_hdrnet_spotlight",
    "debug.photos.enable_spotlight_kalman_smoothing",
    "debug.photos.enable_spotlight_slomo_preset_without_slowpoke",
    "debug.photos.enable_stabilize_frame_analyzer",
    "debug.photos.enable_cancellable_stabilize_precompute",
    "debug.photos.enable_sky_decrypt_native",
    "debug.photos.fondue",
    "debug.photos.fondue_skip_face_count_check",
)

private val LOCAL_FACE_CLUSTERING_FLAGS = listOf(
    "debug.photos.local_face_cluster",
    "debug.photos.enable_private_album_face_filtering",
    "debug.photos.enable_shared_album_face_filtering",
    "debug.photos.shared_album_face_filter_union_clusters",
    "debug.photos.enable_new_face_grouping_ui",
    "debug.photos.enable_face_detector_for_auto_crop",
    "debug.photos.face_ssd_v5",
)

private val RAW_LOCKED_FOLDER_ENABLE_FLAGS = listOf(
    "debug.photos.blanford_retain_rawish",
    "debug.photos.force_mars_ready",
    "debug.photos.mars_force_on",
    "debug.photos.memory_slideshow_settings",
)

private val RAW_LOCKED_FOLDER_SUPPRESS_FLAGS = listOf(
    "debug.photos.blanford_delete_rawish_post_upload",
    "debug.photos.skip_raw_images",
    "debug.photos.trash_time_reduction_for_non_default_gallery_devices",
)

@Suppress("unused")
val photosProVideoBoostRelightingPatch = bytecodePatch(
    name = "Pro AI video boost, stabilization & relighting",
    description = "Unlocks hidden Pro editor pipelines including Video Boost, Spotlight HDRNet/Kalman smoothing, Portrait Relighting high-res EPI, Sky native decrypt, Best Take face-count bypass, and cancellable video stabilization. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PRO_VIDEO_BOOST_RELIGHTING)
        var wired = 0
        for (flagKey in PRO_VIDEO_BOOST_RELIGHTING_FLAGS) {
            if (wirePhotosOptionalBooleanSupplier(flagKey, "PRO_VIDEO_BOOST_SUPPLIER")) {
                wired++
            }
        }
        if (wired == 0) {
            throw PatchException("Photos: No Pro Video Boost / Relighting Phenotype anchors found.")
        }
    }
}

@Suppress("unused")
val photosLocalFaceClusteringFiltersPatch = bytecodePatch(
    name = "Local face clustering & private album filters",
    description = "Enables on-device local face clustering, private & shared album face filtering, union cluster filters, and auto-crop face detection directly on device. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.LOCAL_FACE_CLUSTERING_FILTERS)
        var wired = 0
        for (flagKey in LOCAL_FACE_CLUSTERING_FLAGS) {
            if (wirePhotosOptionalBooleanSupplier(flagKey, "LOCAL_FACE_CLUSTERING_SUPPLIER")) {
                wired++
            }
        }
        if (wired == 0) {
            throw PatchException("Photos: No Local Face Clustering / Album Filter Phenotype anchors found.")
        }
    }
}

@Suppress("unused")
val photosRawRetentionLockedFolderGuardPatch = bytecodePatch(
    name = "RAW retention & Locked Folder readiness",
    description = "Preserves local RAW/DNG copies after upload (blocks post-upload RAW deletion & skip-RAW), enforces Locked Folder readiness flags, enables Memory slideshow controls, and stops shortened Trash retention on non-default gallery devices. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.RAW_RETENTION_LOCKED_FOLDER_GUARD)
        var wired = 0
        for (flagKey in RAW_LOCKED_FOLDER_ENABLE_FLAGS) {
            if (wirePhotosOptionalBooleanSupplier(flagKey, "RAW_LOCKED_FOLDER_ON_SUPPLIER")) {
                wired++
            }
        }
        for (flagKey in RAW_LOCKED_FOLDER_SUPPRESS_FLAGS) {
            if (wirePhotosOptionalBooleanSupplier(flagKey, "RAW_LOCKED_FOLDER_OFF_SUPPLIER")) {
                wired++
            }
        }
        if (wired == 0) {
            throw PatchException("Photos: No RAW Retention / Locked Folder Phenotype anchors found.")
        }
    }
}
