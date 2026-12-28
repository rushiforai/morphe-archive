/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Launcher manifest logic adapted from https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/patches/src/main/kotlin/app/template/patches/zalo/CustomAppIconPatch.kt
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/system/PhotosSystemAndCoexistPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Pixel Profile Engine, MicroG-RE + Account Fix, Clone, 6 Real Vector Adaptive Icons & Play Update Guard

package app.zaxor.patches.photos.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.photos.feed.wirePhotosOptionalBooleanSupplier
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.GuardOutcome
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SYSTEM
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.GOOGLE_PHOTOS_LEGACY_SHA1
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosConstants.PACKAGE_NAME
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.PhotosPatchKernel.MicroGRouteTable
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.currentPhotosState
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosContainsIntLiteral
import app.zaxor.patches.photos.shared.photosEl
import app.zaxor.patches.photos.shared.photosFieldRef
import app.zaxor.patches.photos.shared.photosHasString
import app.zaxor.patches.photos.shared.photosIntLiteral
import app.zaxor.patches.photos.shared.photosLocalRegisterCount
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosMutable
import app.zaxor.patches.photos.shared.photosStringRef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File

private const val DEFAULT_CLONE_PKG = "com.google.android.apps.photos.x0r"
private const val DEFAULT_APP_LABEL = "Photos Aurora"
private const val ICON_ALIAS_PREFIX = "com.google.android.apps.photos.zaxor.icon."
private const val ACTION_MAIN = "android.intent.action.MAIN"
private const val CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER"
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun Document.allElements(tag: String): List<Element> {
    val nl = getElementsByTagName(tag)
    return (0 until nl.length).mapNotNull { nl.item(it) as? Element }
}

private fun Element.directChildren(tag: String): List<Element> {
    val nl = childNodes
    return (0 until nl.length).mapNotNull { nl.item(it) as? Element }.filter { it.tagName == tag }
}

private fun relocateIdentifier(name: String, newPkg: String): String = when {
    name == PACKAGE_NAME -> newPkg
    name.startsWith("$PACKAGE_NAME.") -> newPkg + name.substring(PACKAGE_NAME.length)
    name.startsWith("com.google.android.") -> "$newPkg." + name.removePrefix("com.google.android.")
    else -> "$newPkg.$name"
}

private fun qualifyClassName(raw: String): String = when {
    raw.startsWith(".") -> "$PACKAGE_NAME$raw"
    !raw.contains('.') -> "$PACKAGE_NAME.$raw"
    else -> raw
}

// ---------------------------------------------------------------------------
// 1. Generation-Isolated Pixel Device Profile Engine
// ---------------------------------------------------------------------------
private val photosDeviceProfileOption = stringOption(
    key = "deviceProfile",
    default = "auto",
    values = mapOf(
        "Auto — Pixel XL 4K Unlimited Original (Recommended)" to "auto",
        "Hybrid — Pixel XL 4K Unlimited + Pixel 10 Pro XL AI (1 App)" to "hybrid_4k_ai",
        "Pixel XL (4K Unlimited Original Quality)" to "pixel_xl",
        "Pixel 5 (Unlimited Storage Saver)" to "pixel_5",
        "Pixel 9 Pro XL (Modern Pixel Editor & AI)" to "pixel_9_pro_xl",
        "Pixel 10 Pro XL (Max AI 2025-2027 Studio — Keep Backup OFF)" to "pixel_10_pro_xl",
        "Stock (Real Device — Passthrough)" to "stock",
    ),
    title = "Initial Pixel device profile",
    description = "Auto-locks to generation-isolated Pixel XL 4K Unlimited Original Quality by default, or use Hybrid (4K Unlimited + Pixel 10 AI in 1 app; switchable live in Photos Aurora).",
    required = true,
) { it in setOf("auto", "hybrid_4k_ai", "pixel_xl", "pixel_5", "pixel_9_pro_xl", "pixel_10_pro_xl", "stock") }

private val PACKAGE_MANAGER_CAPABILITY_REDIRECTS = listOf(
    PhotosPatchKernel.VirtualCallRedirect(
        superClass = "Landroid/content/pm/PackageManager;",
        methodName = "hasSystemFeature",
        parameterTypes = listOf("Ljava/lang/String;"),
        returnType = "Z",
        staticBridge = "$HOOKS_CLASS->evaluateSystemFeature(Landroid/content/pm/PackageManager;Ljava/lang/String;)Z",
    ),
    PhotosPatchKernel.VirtualCallRedirect(
        superClass = "Landroid/content/pm/PackageManager;",
        methodName = "hasSystemFeature",
        parameterTypes = listOf("Ljava/lang/String;", "I"),
        returnType = "Z",
        staticBridge = "$HOOKS_CLASS->evaluateSystemFeature(Landroid/content/pm/PackageManager;Ljava/lang/String;I)Z",
    ),
    PhotosPatchKernel.VirtualCallRedirect(
        superClass = "Landroid/content/pm/PackageManager;",
        methodName = "getSystemAvailableFeatures",
        parameterTypes = emptyList(),
        returnType = "[Landroid/content/pm/FeatureInfo;",
        staticBridge = "$HOOKS_CLASS->filterAvailableSystemFeatures(Landroid/content/pm/PackageManager;)[Landroid/content/pm/FeatureInfo;",
    ),
)

private val BUILD_IDENTITY_BRIDGES = mapOf(
    "MANUFACTURER" to "$HOOKS_CLASS->resolveDeviceManufacturer(Ljava/lang/String;)Ljava/lang/String;",
    "BRAND" to "$HOOKS_CLASS->resolveDeviceBrand(Ljava/lang/String;)Ljava/lang/String;",
    "MODEL" to "$HOOKS_CLASS->resolveDeviceModel(Ljava/lang/String;)Ljava/lang/String;",
    "DEVICE" to "$HOOKS_CLASS->resolveDeviceCodename(Ljava/lang/String;)Ljava/lang/String;",
    "PRODUCT" to "$HOOKS_CLASS->resolveDeviceProduct(Ljava/lang/String;)Ljava/lang/String;",
    "FINGERPRINT" to "$HOOKS_CLASS->resolveDeviceFingerprint(Ljava/lang/String;)Ljava/lang/String;",
    "ID" to "$HOOKS_CLASS->resolveDeviceBuildId(Ljava/lang/String;)Ljava/lang/String;",
    "TAGS" to "$HOOKS_CLASS->resolveDeviceBuildTags(Ljava/lang/String;)Ljava/lang/String;",
    "TYPE" to "$HOOKS_CLASS->resolveDeviceBuildType(Ljava/lang/String;)Ljava/lang/String;",
)

private val AI_BUILD_IDENTITY_BRIDGES = BUILD_IDENTITY_BRIDGES + mapOf(
    "MODEL" to "$HOOKS_CLASS->resolveAiDeviceModel(Ljava/lang/String;)Ljava/lang/String;",
    "DEVICE" to "$HOOKS_CLASS->resolveAiDeviceCodename(Ljava/lang/String;)Ljava/lang/String;",
)

// Strict negative exclusion list: NEVER upgrade any Backup, Storage, Quota, Offer, or Google One class.
private val HYBRID_BACKUP_EXCLUSION_MARKERS = listOf(
    "PixelOffer",
    "PixelExpirationData",
    "freestorage",
    "pixel_offer",
    "Quota unlimited",
    "unlimited storage",
    "Storage quota",
    "picker_backup_promo",
    "bestByDefaultViewModel",
    "backupSettingsDataViewModel",
    "AB_OFF_HEADER",
    "SELECTIVE_BACKUP_PROMO",
    "XRAY_LUMOS",
    "MgBannerTypeProvider",
    "POPEligProvLogger",
    "BackupSession",
    "Account not found when loading G1",
)

// Strict positive allowlist of structural AI Editor / On-Device ML / Pixel Pro markers.
private val HYBRID_AI_ALLOWLIST_MARKERS = listOf(
    "debug.DEV_ONLY_DISABLE_ON_EDITOR_OPEN_MODEL_DOWNLOAD",
    "Magic eraser",
    "Fondue",
    "BestTake",
    "NixieModelUtils",
    "DeepRestore",
    "Unblur model",
    "cpe_relighting",
    "enable_groundhog",
    "swissnet",
    "FramerCalculator",
    "Cinematic model",
    "FaceNeXt",
    "enable_sky_full_trigger",
    "enable_phoenix",
    "enable_snapper_video_boost",
    "TFLITE_DYNAMITE",
    "debug.photos.lens.non_pixel",
    "preprocessing.cache",
    "ExportFrameHintCtrlr",
    "debug.photos.try_8k_dec",
    "ASTRO",
    "relighting_tool",
    "eraser_tool",
    "kepler_cache",
    "device_demo_mode",
)

@Suppress("unused")
val photosDeviceProfileSpoofPatch = patch(
    name = "Spoof Pixel device profile",
    description = "[3 Features] • Generation-Isolated Pixel XL (4K Unlimited Original Quality) default across Build & all 3 PackageManager APIs • Single-App Hybrid 4K + Pixel 10 AI split-identity routing • Strict Media3/ExoPlayer/CameraX/WorkManager exclusion for native 4K speed",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosDeviceProfileOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DEVICE_PROFILE_SPOOF)
        applyPhotosDefault("photos_device_profile", photosDeviceProfileOption.value ?: "auto")
        app.zaxor.patches.photos.shared.ensurePhotosPlayProtectGuardInstalled()
        // Zoom Enhance (kepler) stays at Google's value.
        // Forced on, the photo editor closes itself right after opening on a non-Pixel phone.
        listOf(
            "debug.photos.fondue",
            "debug.photos.fondue_triggering",
            "debug.photos.fondue_skip_face_count_check",
        ).forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "LAB_FONDUE_KEPLER_SUPPLIER")
        }
        listOf(
            "debug.photos.enable_video_unblur",
            "debug.photos.enable_varenyky_audio_magic_eraser",
            "debug.photos.spotlight",
            "debug.photos.spotlight_zoom",
            "debug.photos.spotlight_slomo",
            "debug.photos.unblur_2024_trigger",
            "debug.photos.unblur_g6_v2_model",
            "debug.photos.unblur_embedded",
            "debug.photos.unblur_litert_gpu",
            "debug.photos.enable_on_device_mi_prototype_features",
        ).forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "LAB_VIDEO_AUDIO_SUPPLIER")
        }
        listOf(
            "debug.photos.avoid_bitmap_recompress",
            "debug.photos.enable_hdrnet_spotlight",
            "debug.photos.enable_hdr_adjustment_slider",
            "debug.photos.enable_epi_resolution_for_denoise_deblur_effect",
            "debug.photos.enable_epi_resolution_for_unblur_effect",
            "debug.photos.enchilada_hdr_slider",
            "debug.photos.enchilada_magic_enhance_recipes_enabled",
            "debug.photos.hdrify_for_sdr_images",
            "debug.photos.hdrify_for_exported_motion_photo_frames",
            "debug.photos.enable_pano_detailed_viewer",
            "debug.photos.enable_background_blur",
            "debug.photos.enable_magic_enhance_pregeneration",
            "debug.photos.enchilada_magic_enhance_lite_recipes_enabled",
            "debug.photos.enchilada_magic_enhance_lite_crop_and_rotate_enabled",
            "debug.photos.hdrify_on_save",
            "debug.photos.enable_eoy_raw_stream_download",
            "debug.photos.filoli_hdrify_model_download",
            "debug.photos.enable_extended_processing_api",
        ).forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "AVOID_RECOMPRESS_SUPPLIER")
        }
        listOf(
            "debug.photos.enable_face_retouch",
            "debug.photos.enable_face_retouch_br",
            "debug.photos.enable_face_detector_for_auto_crop",
            "debug.photos.enable_auto_crop",
            "debug.photos.enable_multi_asset_crop",
            "debug.photos.enable_on_device_saliency_crop",
        ).forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "LAB_FACE_RETOUCH_CROP_SUPPLIER")
        }
        listOf(
            "debug.photos.enable_snapper_ui_for_pro_zoom",
            "debug.photos.enable_snapper_video_boost",
            "debug.photos.enable_skip_1080p_transcode_for_1080p_videos",
            "debug.photos.enable_direct_local_video_uri_resolution",
            "debug.photos.enable_eager_video_load",
            "debug.photos.enable_precomputed_audio_waveforms",
            "debug.photos.enable_editing_shared_album_videos",
            "debug.photos.enable_separate_image_and_video_editing",
        ).forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "LAB_VIDEO_PRO_BOOST_SUPPLIER")
        }
        listOf(
            "debug.photos.enable_adaptive_initial_timeline_zoom",
            "debug.photos.enable_double_tap_zoom_reconfiguration",
            "debug.photos.enable_private_album_face_filtering",
            "debug.photos.enable_shared_album_face_filtering",
            "debug.photos.enable_new_face_grouping_ui",
        ).forEach { flagKey ->
            wirePhotosOptionalBooleanSupplier(flagKey, "LAB_TIMELINE_FACE_UI_SUPPLIER")
        }

        // 1a. Structurally discover PixelGeneration enum, its unlimitedStorage/modernAi booleans,
        //     its provider interface, and Pixel Pro AI model-check classes (zero hardcoded obfuscation).
        var pixelGenType: String? = null
        var unlimitedStorageField: String? = null
        var modernAiField: String? = null
        classDefForEach { cls ->
            if (pixelGenType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!AccessFlags.ENUM.isSet(cls.accessFlags)) return@classDefForEach
            if (!cls.photosHasString("com.google.android.apps.photos.NEXUS_PRELOAD") ||
                !cls.photosHasString("com.google.android.feature.PIXEL_2025_EXPERIENCE")
            ) {
                return@classDefForEach
            }
            pixelGenType = cls.type
            val ctor = cls.methods.firstOrNull { m ->
                m.name == "<init>" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf(
                        "Ljava/lang/String;", "I", "Ljava/lang/String;", "Z", "Z", "Z",
                    )
            }
            val boolFields = ctor?.implementation?.instructions
                ?.filter { it.opcode == Opcode.IPUT_BOOLEAN }
                ?.mapNotNull { it.photosFieldRef()?.name }
                .orEmpty()
            if (boolFields.size >= 3) {
                unlimitedStorageField = boolFields[1]
                modernAiField = boolFields[2]
            }
        }

        var pixelProviderType: String? = null
        var pixelProviderGetGenMethod: String? = null
        if (pixelGenType != null) {
            classDefForEach { cls ->
                if (pixelProviderType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                if (!AccessFlags.INTERFACE.isSet(cls.accessFlags)) return@classDefForEach
                val getGen = cls.methods.firstOrNull { it.parameterTypes.isEmpty() && it.returnType == pixelGenType }
                val hasBool = cls.methods.any { it.parameterTypes.isEmpty() && it.returnType == "Z" }
                if (getGen != null && hasBool) {
                    pixelProviderType = cls.type
                    pixelProviderGetGenMethod = getGen.name
                }
            }
        }

        val aiBuildOverrideClasses = mutableSetOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isPixelProAiChecker = cls.photosHasString("device_demo_mode") &&
                cls.photosHasString("com.google.android.apps.photos.retaildemo.is_pixel_retail_mode") &&
                pixelGenType != null &&
                cls.methods.any { m ->
                    m.returnType == "Z" &&
                        m.parameterTypes.map(CharSequence::toString) == listOf(pixelGenType, pixelGenType)
                }
            val isPixel9FeatureGate = cls.photosHasString("Pixel 9 Pro XL") &&
                cls.photosHasString("photos.fus_filter_out_screenshots")
            if (isPixelProAiChecker || isPixel9FeatureGate) {
                aiBuildOverrideClasses += cls.type
            }
        }

        // 1b. PackageManager capability matrix & Build.* split-identity wrapping
        PhotosPatchKernel.redirectVirtualCallsToStatic(PACKAGE_MANAGER_CAPABILITY_REDIRECTS)
        PhotosPatchKernel.wrapStaticStringFieldReads(
            definingClass = "Landroid/os/Build;",
            fieldToStaticBridge = BUILD_IDENTITY_BRIDGES,
            excludePredicate = { PhotosPatchKernel.isBuildSpoofExcludedClass(it) || it in aiBuildOverrideClasses },
        )
        if (aiBuildOverrideClasses.isNotEmpty()) {
            PhotosPatchKernel.wrapStaticStringFieldReads(
                definingClass = "Landroid/os/Build;",
                fieldToStaticBridge = AI_BUILD_IDENTITY_BRIDGES,
                excludePredicate = { it !in aiBuildOverrideClasses },
            )
        }

        // 1c. Single-App Hybrid AI-only PixelGeneration post-hook (allowlisted AI/ML classes only;
        //     Backup/Storage/Quota/Offer classes are strictly untouched and keep PIXEL_2016 4K Unlimited).
        val genType = pixelGenType
            ?: throw PatchException("Photos: PixelGeneration enum not found for Hybrid 4K+AI profile engine.")
        val provType = pixelProviderType
            ?: throw PatchException("Photos: PixelGeneration provider interface not found for Hybrid 4K+AI.")
        val getGenName = pixelProviderGetGenMethod
            ?: throw PatchException("Photos: PixelGeneration provider getter method not found.")
        if (aiBuildOverrideClasses.isEmpty()) {
            throw PatchException("Photos: Pixel Pro AI Build override checker classes not found.")
        }
        run {
            val aiGenClasses = mutableListOf<String>()
            classDefForEach { cls ->
                if (PhotosPatchKernel.isInternalKazeXorClass(cls.type)) return@classDefForEach
                if (cls.interfaces.any { it == provType }) return@classDefForEach

                var callsGetGen = false
                var callsOrdinal = false
                var readsUnlimitedStorage = false
                var readsModernAi = false
                var hitsBackupExclusion = false
                var hitsAiAllowlist = cls.type in aiBuildOverrideClasses

                for (m in cls.methods) {
                    val insns = m.implementation?.instructions ?: continue
                    for (insn in insns) {
                        val mRef = insn.photosMethodRef()
                        if (mRef != null) {
                            if (mRef.definingClass == provType && mRef.name == getGenName &&
                                mRef.parameterTypes.isEmpty() && mRef.returnType == genType
                            ) {
                                callsGetGen = true
                            } else if (mRef.definingClass == genType && mRef.name == "ordinal" &&
                                mRef.parameterTypes.isEmpty() && mRef.returnType == "I"
                            ) {
                                callsOrdinal = true
                            }
                        }
                        val fRef = insn.photosFieldRef()
                        if (fRef != null && fRef.definingClass == genType && fRef.type == "Z") {
                            if (unlimitedStorageField != null && fRef.name == unlimitedStorageField) {
                                readsUnlimitedStorage = true
                            }
                            if (modernAiField != null && fRef.name == modernAiField) {
                                readsModernAi = true
                            }
                        }
                        val s = insn.photosStringRef()
                        if (s != null) {
                            if (!hitsBackupExclusion && HYBRID_BACKUP_EXCLUSION_MARKERS.any { s.contains(it) }) {
                                hitsBackupExclusion = true
                            }
                            if (!hitsAiAllowlist && HYBRID_AI_ALLOWLIST_MARKERS.any { s.contains(it) }) {
                                hitsAiAllowlist = true
                            }
                        }
                    }
                }

                if (callsGetGen && !readsUnlimitedStorage && !hitsBackupExclusion &&
                    (callsOrdinal || readsModernAi || hitsAiAllowlist)
                ) {
                    aiGenClasses += cls.type
                }
            }

            for (clsType in aiGenClasses) {
                val mutCls = mutableClassDefBy(clsType)
                for (mutMethod in mutCls.methods) {
                    val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                    for (i in insns.indices.reversed()) {
                        val insn = insns[i]
                        if (insn.opcode != Opcode.INVOKE_INTERFACE && insn.opcode != Opcode.INVOKE_INTERFACE_RANGE) continue
                        val ref = insn.photosMethodRef() ?: continue
                        if (ref.definingClass != provType || ref.name != getGenName ||
                            ref.parameterTypes.isNotEmpty() || ref.returnType != genType
                        ) {
                            continue
                        }
                        val next = insns.getOrNull(i + 1) ?: continue
                        if (next.opcode != Opcode.MOVE_RESULT_OBJECT) continue
                        val reg = (next as? OneRegisterInstruction)?.registerA ?: continue
                        mutMethod.addInstructions(
                            i + 2,
                            """
                                invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->resolveAiPixelGeneration(Ljava/lang/Object;)Ljava/lang/Object;
                                move-result-object v$reg
                                check-cast v$reg, $genType
                            """.trimIndent(),
                        )
                    }
                }
            }
        }

        // 1d. Native OneGoogle Bento "Unlimited storage" pill in Account Menu:
        //     Structurally locate StorageInfo (toString contains "StorageInfo{state=") FIRST, then
        //     resolve its exact StorageState enum from its <init> fields (avoiding duplicate enums
        //     in other packages that also declare UNLIMITED/OUT_OF_STORAGE) and look up UNLIMITED
        //     in that exact enum's <clinit>. Injects a register-safe hook before return-void so the
        //     Account Menu renders the native Google Cloud "Unlimited storage" pill (localized by
        //     Google Photos, zero progress bar / upsell) whenever an Unlimited Pixel profile is active.
        run {
            // Map every candidate StorageState enum type -> its static UNLIMITED field name.
            val unlimitedFieldByEnum = HashMap<String, String>()
            classDefForEach { cls ->
                if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                if (!AccessFlags.ENUM.isSet(cls.accessFlags)) return@classDefForEach
                if (!cls.photosHasString("UNLIMITED") || !cls.photosHasString("OUT_OF_STORAGE")) {
                    return@classDefForEach
                }
                val clinit = cls.methods.firstOrNull { it.name == "<clinit>" } ?: return@classDefForEach
                val insns = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
                for (i in insns.indices) {
                    if (insns[i].photosStringRef() == "UNLIMITED") {
                        for (j in (i + 1) until minOf(insns.size, i + 8)) {
                            if (insns[j].opcode == Opcode.SPUT_OBJECT) {
                                val fRef = insns[j].photosFieldRef()
                                if (fRef != null && fRef.definingClass == cls.type && fRef.type == cls.type) {
                                    unlimitedFieldByEnum[cls.type] = fRef.name
                                    break
                                }
                            }
                        }
                        if (cls.type in unlimitedFieldByEnum) break
                    }
                }
            }

            if (unlimitedFieldByEnum.isNotEmpty()) {
                var hookedStorageInfo = false
                classDefForEach { cls ->
                    if (hookedStorageInfo || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                    val looksLikeStorageInfo = cls.photosHasString("StorageInfo{state=") ||
                        (cls.photosHasString("StorageInfo") && cls.fields.any { it.type in unlimitedFieldByEnum })
                    if (!looksLikeStorageInfo) return@classDefForEach

                    for (ctor in cls.methods) {
                        if (ctor.name != "<init>" || ctor.parameterTypes.isEmpty()) continue
                        val insns = ctor.implementation?.instructions?.toList() ?: continue
                        val statePut = insns.firstOrNull { insn ->
                            if (insn.opcode != Opcode.IPUT_OBJECT) return@firstOrNull false
                            val fRef = insn.photosFieldRef() ?: return@firstOrNull false
                            fRef.definingClass == cls.type && fRef.type in unlimitedFieldByEnum
                        }?.photosFieldRef() ?: continue

                        val stateEnum = statePut.type
                        val stateField = statePut.name
                        val unlField = unlimitedFieldByEnum[stateEnum] ?: continue
                        val returnIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                        if (returnIdx < 1) continue

                        val ctorParams = ctor.parameterTypes.map(CharSequence::toString)
                        val mutCtor = mutableClassDefBy(cls.type).methods.single {
                            it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == ctorParams
                        }
                        val mutImpl = mutCtor.implementation ?: continue
                        val localCount = mutCtor.photosLocalRegisterCount()
                        val regCount = mutImpl.registerCount
                        // Ensure both p0 and scratchReg are valid 4-bit registers (< 16) for iput-object.
                        val scratchReg = when {
                            localCount >= 1 && localCount <= 15 -> "v0"
                            regCount <= 15 -> "p1"
                            else -> continue
                        }
                        val returnInsn = mutImpl.instructions[returnIdx]
                        mutCtor.addInstructionsWithLabels(
                            returnIdx,
                            """
                                invoke-static {}, $HOOKS_CLASS->shouldShowUnlimitedStorageCard()Z
                                move-result $scratchReg
                                if-eqz $scratchReg, :kazexor_keep_storage_state
                                sget-object $scratchReg, $stateEnum->$unlField:$stateEnum
                                iput-object $scratchReg, p0, ${cls.type}->$stateField:$stateEnum
                            """.trimIndent(),
                            ExternalLabel("kazexor_keep_storage_state", returnInsn),
                        )
                        hookedStorageInfo = true
                        break
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Unified GmsCore / MicroG-RE Support (+ Built-in Account Persistence Fix)
// ---------------------------------------------------------------------------
private val photosMicrogVariantOption = stringOption(
    key = "microgVariant",
    default = "morphe_gms",
    values = mapOf(
        "Legacy ReVanced GmsCore (fallback)" to "microg_re",
        "MicroG-RE 8.0+ (app.morphe.android.gms)" to "morphe_gms",
        "Original MicroG ROM (Signature-Spoofing ROMs)" to "original_microg",
    ),
    title = "MicroG runtime variant",
    description = "Choose MicroG-RE 8.0+ (app.morphe.android.gms) or legacy ReVanced (app.revanced.android.gms) for non-root phones, or Original MicroG on signature-spoofing custom ROMs.",
    required = true,
) { it in setOf("microg_re", "morphe_gms", "original_microg") }

@Suppress("unused")
val photosGmsCoreSupportPatch = patch(
    name = "GmsCore / MicroG-RE support",
    description = "[2 Features] • Routes Google Play Services accounts, auth, Phenotype/MDD, push actions & signature checks through MicroG-RE / Morphe GmsCore for non-root sign-in • Preserves active MicroG account across cold restarts & guards Android 16–17 Dynamite certificate crashes",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosMicrogVariantOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.GMSCORE_SUPPORT)
        markPhotosFeatureApplied(PhotosFeatureId.FIX_SELECTED_ACCOUNT)

        val variant = photosMicrogVariantOption.value ?: "morphe_gms"
        val originalRomMode = variant == "original_microg"
        val routeTable = if (originalRomMode) {
            null
        } else {
            val vendor = if (variant == "morphe_gms") {
                MicroGRouteTable.MORPHE_VENDOR_NAMESPACE
            } else {
                MicroGRouteTable.LEGACY_VENDOR_NAMESPACE
            }
            MicroGRouteTable(vendor)
        }
        currentPhotosState().microgRouteTable = routeTable
        applyPhotosDefault("photos_microg_pkg", routeTable?.gmsPackage ?: "com.google.android.gms")
        PhotosPatchKernel.ensurePhotosGoogleCertificatesDynamiteGuarded()
        app.zaxor.patches.photos.shared.ensurePhotosPlayProtectGuardInstalled()

        // 2a. Preserve active MicroG account across cold restarts (AccountValidityMonitor + FrictionlessEligibility)
        var monitorHooked = false
        classDefForEach { cls ->
            if (monitorHooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.photosHasString("AccountValidityMonitor") ||
                !cls.photosHasString("com.google.android.apps.photos.login.AccountValidityMonitor.CheckAccountTask")
            ) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (!AccessFlags.PUBLIC.isSet(m.accessFlags) || !AccessFlags.FINAL.isSet(m.accessFlags)) continue
                if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) continue
                val insns = m.implementation?.instructions ?: continue
                val hasIntField = insns.any { it.photosFieldRef()?.type == "I" }
                val refsCheckTask = insns.any { insn ->
                    val s = insn.photosStringRef()
                    val r = insn.photosMethodRef()
                    (s != null && s.contains("CheckAccountTask")) ||
                        (r != null && r.definingClass.contains("CheckAccountTask"))
                }
                val invokesVoidSingleObj = insns.any { insn ->
                    val r = insn.photosMethodRef()
                    r != null && r.returnType == "V" && r.parameterTypes.size == 1 && r.parameterTypes[0].startsWith("L")
                }
                if (hasIntField && invokesVoidSingleObj && refsCheckTask) {
                    val mut = mutableClassDefBy(cls.type).methods.single {
                        it.name == m.name && it.parameterTypes.isEmpty() && it.returnType == "V"
                    }
                    if (PhotosPatchKernel.prependFeatureGuard(
                            mut,
                            "shouldFixSelectedAccount",
                            GuardOutcome.RETURN_VOID,
                            "kazexor_photos_allow_acct_check",
                        )
                    ) {
                        monitorHooked = true
                        break
                    }
                }
            }
        }

        var frctHooked = false
        classDefForEach { cls ->
            if (frctHooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.photosHasString("checkPlayServices") || !cls.photosHasString("ProvideFrctAccountTask")) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (!AccessFlags.PUBLIC.isSet(m.accessFlags) || !AccessFlags.FINAL.isSet(m.accessFlags)) continue
                if (m.returnType != "Z" || m.parameterTypes.isNotEmpty()) continue
                if (!m.photosContainsIntLiteral(-1)) continue
                val insns = m.implementation?.instructions ?: continue
                val clearsIntAccount = insns.any { insn ->
                    val r = insn.photosMethodRef()
                    r != null && r.returnType == "V" && r.parameterTypes.map(CharSequence::toString) == listOf("I")
                }
                if (clearsIntAccount) {
                    val mut = mutableClassDefBy(cls.type).methods.single {
                        it.name == m.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
                    }
                    if (PhotosPatchKernel.prependFeatureGuard(
                            mut,
                            "shouldFixSelectedAccount",
                            GuardOutcome.RETURN_TRUE,
                            "kazexor_photos_stock_frct",
                        )
                    ) {
                        frctHooked = true
                        break
                    }
                }
            }
        }
        if (!monitorHooked && !frctHooked) {
            throw PatchException("Photos: AccountValidityMonitor and FrictionlessEligibility hooks not found.")
        }

        // 2b. MicroG-RE / Morphe GmsCore manifest permissions, queries & spoof metadata
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val app = manifest.allElements("application").single()

            if (routeTable != null) {
                for (el in manifest.allElements("*")) {
                    val attrs = when (el.tagName) {
                        "permission", "uses-permission", "uses-permission-sdk-23" -> listOf("android:name")
                        else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                    }
                    for (attr in attrs) {
                        val cur = el.getAttribute(attr)
                        if (el.tagName == "receiver" && attr == "android:permission" &&
                            cur == "com.google.android.gms.permission.PHENOTYPE_UPDATE_BROADCAST"
                        ) {
                            el.removeAttribute(attr)
                            continue
                        }
                        val routed = routeTable.permissionMap[cur] ?: continue
                        el.setAttribute(attr, routed)
                    }
                }
                for (act in manifest.allElements("action")) {
                    val routed = routeTable.actionMap[act.getAttribute("android:name")] ?: continue
                    act.setAttribute("android:name", routed)
                }
            }

            val queries = manifest.allElements("queries").firstOrNull { it.parentNode == root }
                ?: manifest.createElement("queries").also { root.insertBefore(it, root.firstChild) }
            val existingQueries = queries.directChildren("package")
                .map { it.getAttribute("android:name") }
                .toMutableSet()
            val queryTargets = if (originalRomMode) {
                listOf("com.google.android.gms")
            } else {
                listOf(MicroGRouteTable.GMS_PACKAGE, MicroGRouteTable.LEGACY_GMS_PACKAGE)
            }
            for (pkg in queryTargets) {
                if (existingQueries.add(pkg)) {
                    queries.appendChild(manifest.photosEl("package", "android:name" to pkg))
                }
            }

            fun upsertMeta(key: String, value: String) {
                val existing = manifest.allElements("meta-data").firstOrNull { it.getAttribute("android:name") == key }
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                } else {
                    app.appendChild(manifest.photosEl("meta-data", "android:name" to key, "android:value" to value))
                }
            }
            if (routeTable != null) {
                upsertMeta("${routeTable.gmsPackage}.SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
                upsertMeta("${routeTable.gmsPackage}.SPOOFED_PACKAGE_SIGNATURE", GOOGLE_PHOTOS_LEGACY_SHA1)
                upsertMeta("${routeTable.vendorNamespace}.MICROG_PACKAGE_NAME", routeTable.gmsPackage)
                upsertMeta("${routeTable.gmsPackage}.MICROG_PACKAGE_NAME", routeTable.gmsPackage)
            } else {
                upsertMeta("org.microg.gms.SPOOF_SIGNATURE", "true")
            }
        }

        val index = photosMethodsUsing(setOf("Unable to obtain package certificate history.", "com.google.android.gms.version"))
        val sigVerifier = index["Unable to obtain package certificate history."]?.singleOrNull()
        if (sigVerifier != null && sigVerifier.method.returnType == "Z" &&
            sigVerifier.method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/pm/PackageInfo;", "Z")
        ) {
            val mut = photosMutable(sigVerifier)
            if (mut.photosLocalRegisterCount() >= 1) {
                mut.addInstructionsWithLabels(0, "const/4 v0, 0x1\nreturn v0")
            }
        }
        val gmsAvail = index["com.google.android.gms.version"].orEmpty().singleOrNull {
            it.method.returnType == "I" &&
                it.method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
        }
        if (gmsAvail != null) {
            val mut = photosMutable(gmsAvail)
            if (mut.photosLocalRegisterCount() >= 1) {
                mut.addInstructionsWithLabels(0, "const/4 v0, 0x0\nreturn v0")
            }
        }

        // 2c. Non-root MicroG-RE Phenotype provider compatibility:
        //     Google's PhenotypeClientHelper rejects any Phenotype ContentProvider whose owning GMS
        //     package lacks ApplicationInfo.FLAG_SYSTEM (0x81). Because MicroG-RE is a user-installed
        //     non-root app, PhenotypeFileGroupPopulator silently receives empty defaults and MDD stays
        //     empty (Portrait blur 0 MB loop). Relax only the FLAG_SYSTEM mask once provider ownership
        //     and getApplicationInfo() have already succeeded.
        var phenotypeSystemFlagRelaxed = 0
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.photosHasString("Must call PhenotypeFlagInitializer.maybeInit() first") ||
                !cls.photosHasString("com.google.android.gms.phenotype")
            ) {
                return@classDefForEach
            }
            val mutCls = mutableClassDefBy(cls.type)
            for (mutMethod in mutCls.methods) {
                val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                val hasInitMsg = insns.any { it.photosStringRef() == "Must call PhenotypeFlagInitializer.maybeInit() first" }
                val hasResolveProvider = insns.any {
                    val r = it.photosMethodRef()
                    r != null && r.definingClass == "Landroid/content/pm/PackageManager;" && r.name == "resolveContentProvider"
                }
                if (!hasInitMsg || !hasResolveProvider) continue
                for (i in 1 until insns.size) {
                    val insn = insns[i]
                    val prev = insns[i - 1]
                    if ((insn.opcode == Opcode.AND_INT_LIT16 || insn.opcode == Opcode.AND_INT_LIT8) &&
                        insn.photosIntLiteral() in setOf(0x81, 0x1) &&
                        prev.opcode == Opcode.IGET &&
                        prev.photosFieldRef()?.definingClass == "Landroid/content/pm/ApplicationInfo;" &&
                        prev.photosFieldRef()?.name == "flags"
                    ) {
                        val reg = (insn as? TwoRegisterInstruction)?.registerA ?: continue
                        val constOp = if (reg < 16) "const/4 v$reg, 0x1" else "const/16 v$reg, 0x1"
                        mutMethod.replaceInstruction(i, constOp)
                        phenotypeSystemFlagRelaxed++
                    }
                }
            }
        }
        if (phenotypeSystemFlagRelaxed == 0) {
            throw PatchException("Photos: Phenotype ContentProvider FLAG_SYSTEM validation site not found.")
        }

        // 2d. compiled-in MDD model manifest observer & Phenotype content-loader fallback:
        //     Captures Google Photos' own compiled-in DataFileGroup defaults from its flag registry
        //     <clinit> and augments MicroG-RE's Phenotype map when Heterodyne omits device-targeted
        //     universal on-device models (Portrait blur, Portrait light, Sky, HDR, Magic Eraser).
        var compiledMddRegistryHooked = 0
        var compiledMddRegistryType: String? = null
        var compiledMddStaticFieldName: String? = null
        var compiledMddStaticFieldType: String? = null
        classDefForEach { cls ->
            if (compiledMddRegistryType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val clinit = cls.methods.firstOrNull { it.name == "<clinit>" && it.parameterTypes.isEmpty() } ?: return@classDefForEach
            val insns = clinit.implementation?.instructions ?: return@classDefForEach
            var hasPhenotypePrefs = false
            var has3015 = false
            var has3016 = false
            var has3019 = false
            for (insn in insns) {
                when (insn.photosStringRef()) {
                    "$PACKAGE_NAME.phenotype" -> hasPhenotypePrefs = true
                    "3015" -> has3015 = true
                    "3016" -> has3016 = true
                    "3019" -> has3019 = true
                }
            }
            if (!hasPhenotypePrefs || !has3015 || !has3016 || !has3019) return@classDefForEach
            val triggerField = cls.staticFields.firstOrNull {
                AccessFlags.PUBLIC.isSet(it.accessFlags) && it.type.startsWith("L")
            } ?: return@classDefForEach
            val mutClinit = mutableClassDefBy(cls.type).methods.single { it.name == "<clinit>" && it.parameterTypes.isEmpty() }
            val mutInsns = mutClinit.implementation?.instructions?.toList() ?: return@classDefForEach
            for (i in mutInsns.indices.reversed()) {
                val insn = mutInsns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL || insn !is FiveRegisterInstruction || insn.registerCount != 4) {
                    continue
                }
                val ref = insn.photosMethodRef() ?: continue
                val params = ref.parameterTypes.map(CharSequence::toString)
                if (params.size == 3 && params[0] == "Ljava/lang/String;" && params[2] == "Ljava/lang/String;" &&
                    params[1].startsWith("L") && ref.returnType.startsWith("L")
                ) {
                    val flagReg = insn.registerD
                    val b64Reg = insn.registerF
                    if (flagReg < 16 && b64Reg < 16) {
                        mutClinit.addInstruction(
                            i,
                            "invoke-static { v$flagReg, v$b64Reg }, $HOOKS_CLASS->registerCompiledModelFlag(Ljava/lang/String;Ljava/lang/String;)V",
                        )
                        compiledMddRegistryHooked++
                    }
                }
            }
            if (compiledMddRegistryHooked > 0) {
                compiledMddRegistryType = cls.type
                compiledMddStaticFieldName = triggerField.name
                compiledMddStaticFieldType = triggerField.type
            }
        }
        val registryType = compiledMddRegistryType
            ?: throw PatchException("Photos: Compiled-in MDD model flag registry class not found.")
        val registryTriggerField = checkNotNull(compiledMddStaticFieldName)
        val registryTriggerFieldType = checkNotNull(compiledMddStaticFieldType)

        var contentLoaderHooked = false
        classDefForEach { cls ->
            if (contentLoaderHooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val clinit = cls.methods.firstOrNull { it.name == "<clinit>" && it.parameterTypes.isEmpty() } ?: return@classDefForEach
            val clinitStrings = clinit.implementation?.instructions?.mapNotNull { it.photosStringRef() }?.toSet().orEmpty()
            if ("key" !in clinitStrings || "value" !in clinitStrings) return@classDefForEach
            val uriField = cls.instanceFields.firstOrNull { it.type == "Landroid/net/Uri;" } ?: return@classDefForEach
            val mapField = cls.instanceFields.firstOrNull { it.type == "Ljava/util/Map;" } ?: return@classDefForEach
            val hasResolver = cls.instanceFields.any { it.type == "Landroid/content/ContentResolver;" }
            val hasObserver = cls.instanceFields.any { it.type == "Landroid/database/ContentObserver;" }
            if (!hasResolver || !hasObserver) return@classDefForEach

            val mutCls = mutableClassDefBy(cls.type)
            for (mutMethod in mutCls.methods) {
                if (mutMethod.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;")) continue
                val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                val hasDiskReads = insns.any {
                    val r = it.photosMethodRef()
                    r != null && r.definingClass == "Landroid/os/StrictMode;" && r.name == "allowThreadDiskReads"
                }
                if (!hasDiskReads) continue
                for (i in 1 until insns.size) {
                    val insn = insns[i]
                    val prev = insns[i - 1]
                    if (insn.opcode == Opcode.IPUT_OBJECT && insn is TwoRegisterInstruction) {
                        val fRef = insn.photosFieldRef() ?: continue
                        if (fRef.definingClass != cls.type || fRef.name != mapField.name || fRef.type != "Ljava/util/Map;") {
                            continue
                        }
                        val prevRef = prev.photosMethodRef()
                        if (prev.opcode == Opcode.INVOKE_STATIC && prev is FiveRegisterInstruction &&
                            prevRef?.definingClass == "Landroid/os/StrictMode;" && prevRef.name == "setThreadPolicy"
                        ) {
                            val mapReg = insn.registerA
                            val thisReg = insn.registerB
                            val scratchReg = prev.registerC
                            if (mapReg < 16 && thisReg < 16 && scratchReg < 16 &&
                                scratchReg != mapReg && scratchReg != thisReg
                            ) {
                                // Zero-reflection trigger: sget-object guarantees registry <clinit> has populated
                                // PhotosMicroGMddBridge before augmenting the freshly loaded Phenotype map.
                                mutMethod.addInstructions(
                                    i,
                                    """
                                        sget-object v$scratchReg, $registryType->$registryTriggerField:$registryTriggerFieldType
                                        iget-object v$scratchReg, v$thisReg, ${cls.type}->${uriField.name}:Landroid/net/Uri;
                                        invoke-static { v$scratchReg, v$mapReg }, $HOOKS_CLASS->augmentMicrogPhenotypeMap(Landroid/net/Uri;Ljava/util/Map;)Ljava/util/Map;
                                        move-result-object v$mapReg
                                    """.trimIndent(),
                                )
                                contentLoaderHooked = true
                                break
                            }
                        }
                    }
                }
                if (contentLoaderHooked) break
            }
        }
        if (!contentLoaderHooked) {
            throw PatchException("Photos: Phenotype ConfigurationContentLoader map hook site not found.")
        }
    }

    finalize {
        val routeTable = currentPhotosState().microgRouteTable ?: return@finalize
        val rewritten = PhotosPatchKernel.rewriteDexStringLiterals(mapper = routeTable::mapDexString)
        if (rewritten < 30) {
            throw PatchException("Photos: MicroG-RE DEX router rewrote only $rewritten literals (expected >= 30).")
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Install beside stock Google Photos (Side-by-Side Clone, Opt-In)
// ---------------------------------------------------------------------------
private val photosClonePackageOption = stringOption(
    key = "clonePackageName",
    default = DEFAULT_CLONE_PKG,
    title = "Clone package name",
    description = "Target Android package name for side-by-side install alongside preinstalled stock Google Photos.",
    required = true,
) { it != null && it != PACKAGE_NAME && PKG_REGEX.matches(it) }

@Suppress("unused")
val photosChangePackageNamePatch = patch(
    name = "Install beside stock Photos (Clone)",
    description = "[Opt-In] • Renames package, all provider authorities (Samsung media-sync, Locked Folder, CleanShare), permissions, task affinities & DEX literals for side-by-side install (requires GmsCore / MicroG-RE support)",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch, photosGmsCoreSupportPatch)
    extendWith(EXTENSION_FILE)
    photosClonePackageOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CHANGE_PACKAGE_NAME)
        val runState = currentPhotosState()
        val targetPkg = (photosClonePackageOption.value ?: DEFAULT_CLONE_PKG).trim()
        if (targetPkg == PACKAGE_NAME || !PKG_REGEX.matches(targetPkg)) {
            throw PatchException("Photos: Invalid clone package name '$targetPkg'.")
        }
        runState.cloneTargetPkg = targetPkg
        val renamedMap = runState.cloneRenamedMap
        renamedMap.clear()
        renamedMap[PACKAGE_NAME] = targetPkg

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            root.setAttribute("package", targetPkg)

            val declaredPerms = (manifest.allElements("permission") +
                manifest.allElements("permission-group") +
                manifest.allElements("permission-tree")).mapNotNull { el ->
                el.getAttribute("android:name").takeIf { it.isNotEmpty() }
            }.toSet()
            for (p in declaredPerms) {
                renamedMap[p] = relocateIdentifier(p, targetPkg)
            }

            val compTags = setOf("application", "activity", "activity-alias", "service", "receiver", "provider")
            for (el in manifest.allElements("*")) {
                val attrs = when (el.tagName) {
                    "permission", "permission-group", "permission-tree", "uses-permission", "uses-permission-sdk-23" ->
                        listOf("android:name", "android:permissionGroup")
                    else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                }
                for (attr in attrs) {
                    val mapped = renamedMap[el.getAttribute(attr)] ?: continue
                    el.setAttribute(attr, mapped)
                }
                val affinity = el.getAttribute("android:taskAffinity")
                if (affinity.startsWith("com.google.android.")) {
                    el.setAttribute("android:taskAffinity", relocateIdentifier(affinity, targetPkg))
                }
                val cname = el.getAttribute("android:name")
                if (el.tagName in compTags && cname.isNotEmpty()) {
                    if (cname.startsWith(".")) {
                        el.setAttribute("android:name", "$PACKAGE_NAME$cname")
                    } else if (!cname.contains('.')) {
                        el.setAttribute("android:name", "$PACKAGE_NAME.$cname")
                    }
                }
                val targetAct = el.getAttribute("android:targetActivity")
                if (targetAct.isNotEmpty()) {
                    if (targetAct.startsWith(".")) {
                        el.setAttribute("android:targetActivity", "$PACKAGE_NAME$targetAct")
                    } else if (!targetAct.contains('.')) {
                        el.setAttribute("android:targetActivity", "$PACKAGE_NAME.$targetAct")
                    }
                }
            }

            val application = manifest.allElements("application").single()
            for (provider in manifest.allElements("provider").filter { it.parentNode == application }) {
                val rawAuths = provider.getAttribute("android:authorities")
                if (rawAuths.isEmpty()) continue
                val updated = rawAuths.split(';').map { raw ->
                    val auth = raw.trim()
                    if (auth.isEmpty() || auth.startsWith("@")) {
                        auth
                    } else {
                        val moved = relocateIdentifier(auth, targetPkg)
                        renamedMap[auth] = moved
                        moved
                    }
                }
                provider.setAttribute("android:authorities", updated.joinToString(";"))
            }
        }

        // 3a. Enable Google Photos' built-in alternate-package MDD compatibility flag so every
        //     PhenotypeFileGroupPopulator queries com.google.android.apps.photos and rewrites each
        //     DataFileGroup.owner_package to the clone package name instead of rejecting groups.
        var mddConfigClass: String? = null
        classDefForEach { cls ->
            if (mddConfigClass != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.photosHasString("debug.photos.enable_mlookup") &&
                cls.photosHasString("debug.photos.cache_phenotype_config") &&
                cls.photosHasString("debug.photos.enable_mdd_encryption_at_rest")
            ) {
                mddConfigClass = cls.type
            }
        }
        var altPkgGetterName: String? = null
        val cfgCls = mddConfigClass
        if (cfgCls != null) {
            classDefForEach { cls ->
                if (altPkgGetterName != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                if (!cls.photosHasString("3015") ||
                    !cls.photosHasString(PACKAGE_NAME) ||
                    !cls.photosHasString("com.google.android.apps.photos.retaildemo.is_pixel_retail_mode")
                ) {
                    return@classDefForEach
                }
                for (m in cls.methods) {
                    val insns = m.implementation?.instructions?.toList() ?: continue
                    if (insns.none { it.photosStringRef() == "3015" }) continue
                    for (i in insns.indices) {
                        val ref = insns[i].photosMethodRef() ?: continue
                        if (ref.definingClass == cfgCls && ref.parameterTypes.isEmpty() && ref.returnType == "Z") {
                            val nearPhotosLiteral = (i + 1..minOf(i + 6, insns.lastIndex))
                                .any { insns[it].photosStringRef() == PACKAGE_NAME }
                            if (nearPhotosLiteral) {
                                altPkgGetterName = ref.name
                                break
                            }
                        }
                    }
                    if (altPkgGetterName != null) break
                }
            }
        }
        if (cfgCls == null || altPkgGetterName == null) {
            throw PatchException("Photos: Alternate-package MDD compatibility getter not found.")
        }
        val mutAltPkgGetter = mutableClassDefBy(cfgCls).methods.single {
            it.name == altPkgGetterName && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val retReg = if (mutAltPkgGetter.photosLocalRegisterCount() >= 1) "v0" else "p0"
        mutAltPkgGetter.addInstructions(
            0,
            """
                const/4 $retReg, 0x1
                return $retReg
            """.trimIndent(),
        )
        runState.cloneAltPkgClass = cfgCls
        runState.cloneAltPkgMethod = altPkgGetterName
    }

    finalize {
        val runState = currentPhotosState()
        val renamedMap = runState.cloneRenamedMap
        val targetPkg = runState.cloneTargetPkg
        val altPkgCls = runState.cloneAltPkgClass
        val altPkgMethod = runState.cloneAltPkgMethod
        PhotosPatchKernel.rewriteDexStringLiterals(
            skipMethod = { m ->
                val insns = m.implementation?.instructions
                if (insns == null) {
                    false
                } else {
                    var hasPhenotypePrefs = false
                    var hasPhotosLiteral = false
                    var callsGetPackageName = false
                    var callsAltPkgGetter = false
                    for (insn in insns) {
                        val s = insn.photosStringRef()
                        if (s == "$PACKAGE_NAME.phenotype") hasPhenotypePrefs = true
                        if (s == PACKAGE_NAME) hasPhotosLiteral = true
                        val ref = insn.photosMethodRef()
                        if (ref != null) {
                            if (ref.definingClass == "Landroid/content/Context;" && ref.name == "getPackageName") {
                                callsGetPackageName = true
                            }
                            if (altPkgCls != null && altPkgMethod != null &&
                                ref.definingClass == altPkgCls && ref.name == altPkgMethod &&
                                ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                            ) {
                                callsAltPkgGetter = true
                            }
                        }
                    }
                    hasPhenotypePrefs || callsAltPkgGetter || (m.parameterTypes.isEmpty() && hasPhotosLiteral && callsGetPackageName)
                }
            },
        ) { value ->
            renamedMap[value]?.let { return@rewriteDexStringLiterals it }
            if (value.startsWith("content://")) {
                val rest = value.removePrefix("content://")
                val auth = rest.substringBefore('/')
                renamedMap[auth]?.let { moved ->
                    return@rewriteDexStringLiterals "content://$moved" + rest.substring(auth.length)
                }
                if (auth == PACKAGE_NAME || auth.startsWith("$PACKAGE_NAME.")) {
                    return@rewriteDexStringLiterals "content://" + relocateIdentifier(auth, targetPkg) + rest.substring(auth.length)
                }
            }
            null
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Custom App Name & 6 Real Vector Adaptive Launcher Icons (Opt-In)
// ---------------------------------------------------------------------------
private data class VectorIconPreset(
    val key: String,
    val alias: String,
    val bgColor: String,
    val ringColor: String,
    val bladeA: String,
    val bladeB: String,
    val bladeC: String,
    val bladeD: String,
    val coreColor: String,
)

private val CUSTOM_VECTOR_PRESETS = listOf(
    // Order: bladeA=Top(Red/Coral), bladeB=Right(Blue), bladeC=Bottom(Green), bladeD=Left(Yellow/Amber)
    VectorIconPreset("prism", "Prism", "#FF0B1020", "#FF38BDF8", "#FFFF4D6D", "#FF3B82F6", "#FF10B981", "#FFFBBF24", "#FFFFFFFF"),
    VectorIconPreset("amoled", "Amoled", "#FF000000", "#FF38BDF8", "#FFF8FAFC", "#FF38BDF8", "#FFCBD5E1", "#FF60A5FA", "#FFFFFFFF"),
    VectorIconPreset("emerald", "Emerald", "#FF051F19", "#FF34D399", "#FF6EE7B7", "#FF10B981", "#FF059669", "#FF34D399", "#FFECFDF5"),
    VectorIconPreset("indigo", "Indigo", "#FF110D29", "#FF818CF8", "#FFF472B6", "#FF6366F1", "#FF38BDF8", "#FFA78BFA", "#FFF8FAFC"),
    VectorIconPreset("stealth", "Stealth", "#FF18181B", "#FF71717A", "#FFFAFAFA", "#FFD4D4D8", "#FFA1A1AA", "#FFE4E4E7", "#FFFFFFFF"),
)

private val photosAppNameOption = stringOption(
    key = "appName",
    default = DEFAULT_APP_LABEL,
    title = "Custom application label",
    description = "Display name shown on the launcher and Android Recents.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

private val photosIconPresetOption = stringOption(
    key = "iconPreset",
    default = "stock",
    values = mapOf(
        "Stock Pinwheel (Default)" to "stock",
        "KazeXor Prism Aperture" to "prism",
        "AMOLED Pure Black" to "amoled",
        "Emerald Optical" to "emerald",
        "Cyber Indigo" to "indigo",
        "Stealth Gallery" to "stealth",
    ),
    title = "Initial launcher icon preset",
    description = "Uses the official Google Photos logo by default, plus 5 sleek rounded-pinwheel adaptive presets switchable live inside Photos Aurora.",
    required = true,
) { it in setOf("stock", "prism", "amoled", "emerald", "indigo", "stealth") }

private fun buildVectorBgXml(color: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path android:fillColor="$color" android:pathData="M0,0h108v108h-108z" />
    </vector>
""".trimIndent() + "\n"

private fun buildVectorFgXml(p: VectorIconPreset) = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path android:fillColor="${p.ringColor}" android:fillAlpha="0.14"
            android:pathData="M54,20A34,34 0 1,0 54,88A34,34 0 1,0 54,20Z" />
        <path android:fillColor="${p.bladeA}"
            android:pathData="M54,54L54,25A14.5,14.5 0 0,1 68.5,39.5A14.5,14.5 0 0,1 54,54Z" />
        <path android:fillColor="${p.bladeB}"
            android:pathData="M54,54L83,54A14.5,14.5 0 0,1 68.5,68.5A14.5,14.5 0 0,1 54,54Z" />
        <path android:fillColor="${p.bladeC}"
            android:pathData="M54,54L54,83A14.5,14.5 0 0,1 39.5,68.5A14.5,14.5 0 0,1 54,54Z" />
        <path android:fillColor="${p.bladeD}"
            android:pathData="M54,54L25,54A14.5,14.5 0 0,1 39.5,39.5A14.5,14.5 0 0,1 54,54Z" />
        <path android:fillColor="${p.coreColor}" android:fillAlpha="0.22"
            android:pathData="M54,50.5A3.5,3.5 0 1,0 54,57.5A3.5,3.5 0 1,0 54,50.5Z" />
    </vector>
""".trimIndent() + "\n"

private fun buildVectorMonoXml() = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector xmlns:android="http://schemas.android.com/apk/res/android"
        android:width="108dp"
        android:height="108dp"
        android:viewportWidth="108"
        android:viewportHeight="108">
        <path android:fillColor="#FFFFFFFF"
            android:pathData="M54,54L54,25A14.5,14.5 0 0,1 68.5,39.5A14.5,14.5 0 0,1 54,54Z M54,54L83,54A14.5,14.5 0 0,1 68.5,68.5A14.5,14.5 0 0,1 54,54Z M54,54L54,83A14.5,14.5 0 0,1 39.5,68.5A14.5,14.5 0 0,1 54,54Z M54,54L25,54A14.5,14.5 0 0,1 39.5,39.5A14.5,14.5 0 0,1 54,54Z" />
    </vector>
""".trimIndent() + "\n"

private fun buildAdaptiveIconXml(base: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
        <background android:drawable="@drawable/${base}_bg" />
        <foreground android:drawable="@drawable/${base}_fg" />
        <monochrome android:drawable="@drawable/${base}_mono" />
    </adaptive-icon>
""".trimIndent() + "\n"

private fun buildLegacyIconXml(base: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
        <item android:drawable="@drawable/${base}_bg" />
        <item android:drawable="@drawable/${base}_fg" />
    </layer-list>
""".trimIndent() + "\n"

@Suppress("unused")
val photosCustomAppNameAndIconsPatch = patch(
    name = "Custom app name & launcher icons",
    description = "[Opt-In • 6 Icons] • Custom Launcher Display Label (default: Photos Aurora) • 6 Vector Adaptive Icons (Stock, Prism, AMOLED Black, Emerald, Cyber Indigo, Stealth) with Material You monochrome & live switching",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosAppNameOption()
    photosIconPresetOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CUSTOM_APP_NAME)
        val presetKey = photosIconPresetOption.value ?: "stock"
        applyPhotosDefault("photos_icon_preset", presetKey)

        // 4a. Write vector adaptive icon resources (zero binary bloat, crisp at all DPIs)
        val resRoot = resourceFile("res")
        val drawableDir = File(resRoot, "drawable").also { it.mkdirs() }
        val adaptiveDir = File(resRoot, "drawable-anydpi-v26").also { it.mkdirs() }

        for (p in CUSTOM_VECTOR_PRESETS) {
            val base = "zaxor_photos_icon_${p.key}"
            File(drawableDir, "${base}_bg.xml").writeText(buildVectorBgXml(p.bgColor))
            File(drawableDir, "${base}_fg.xml").writeText(buildVectorFgXml(p))
            File(drawableDir, "${base}_mono.xml").writeText(buildVectorMonoXml())
            File(drawableDir, "$base.xml").writeText(buildLegacyIconXml(base))
            File(adaptiveDir, "$base.xml").writeText(buildAdaptiveIconXml(base))
        }

        // 4b. Rewrite app label & declare 6 live-switchable MAIN/LAUNCHER activity-aliases
        val label = (photosAppNameOption.value ?: DEFAULT_APP_LABEL).trim()
        val stockLabels = setOf("@string/photos_launchericon_label", "@string/photos_theme_google_photos")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.allElements("application").single()
            for (el in manifest.allElements("*")) {
                if (el.getAttribute("android:label") in stockLabels) {
                    el.setAttribute("android:label", label)
                }
            }

            // Preserve the genuine official Google Photos icon refs BEFORE applying any custom preset to <application>
            val origAppIcon = application.getAttribute("android:icon")
            val origAppRoundIcon = application.getAttribute("android:roundIcon").ifEmpty { origAppIcon }

            if (presetKey != "stock") {
                val chosenDrawable = "@drawable/zaxor_photos_icon_$presetKey"
                if (application.hasAttribute("android:icon")) {
                    application.setAttribute("android:icon", chosenDrawable)
                }
                if (application.hasAttribute("android:roundIcon")) {
                    application.setAttribute("android:roundIcon", chosenDrawable)
                }
            }

            // Dynamically locate the existing MAIN + LAUNCHER component (works for both <activity> and <activity-alias>)
            val candidates = application.directChildren("activity-alias") + application.directChildren("activity")
            var stockLauncherEl: Element? = null
            var launcherCategoryNode: Element? = null
            for (el in candidates) {
                for (filter in el.directChildren("intent-filter")) {
                    val hasMain = filter.directChildren("action").any { it.getAttribute("android:name") == ACTION_MAIN }
                    val catLauncher = filter.directChildren("category").firstOrNull { it.getAttribute("android:name") == CATEGORY_LAUNCHER }
                    if (hasMain && catLauncher != null) {
                        stockLauncherEl = el
                        launcherCategoryNode = catLauncher
                        break
                    }
                }
                if (stockLauncherEl != null) break
            }

            if (stockLauncherEl != null && launcherCategoryNode != null) {
                launcherCategoryNode.parentNode?.removeChild(launcherCategoryNode)

                val targetActivity = if (stockLauncherEl.tagName == "activity-alias") {
                    qualifyClassName(stockLauncherEl.getAttribute("android:targetActivity"))
                } else {
                    qualifyClassName(stockLauncherEl.getAttribute("android:name"))
                }
                val stockIcon = stockLauncherEl.getAttribute("android:icon")
                    .ifEmpty { origAppIcon }
                val stockRoundIcon = stockLauncherEl.getAttribute("android:roundIcon")
                    .ifEmpty { origAppRoundIcon.ifEmpty { stockIcon } }
                val shortcutsMeta = stockLauncherEl.directChildren("meta-data")
                    .firstOrNull { it.getAttribute("android:name") == "android.app.shortcuts" }

                val allPresets = buildList {
                    add(Triple("stock", "Stock", stockIcon to stockRoundIcon))
                    for (p in CUSTOM_VECTOR_PRESETS) {
                        val ref = "@drawable/zaxor_photos_icon_${p.key}"
                        add(Triple(p.key, p.alias, ref to ref))
                    }
                }

                var anchor: org.w3c.dom.Node = stockLauncherEl
                for ((key, aliasSuffix, icons) in allPresets) {
                    val aliasEl = manifest.createElement("activity-alias")
                    aliasEl.setAttribute("android:name", ICON_ALIAS_PREFIX + aliasSuffix)
                    aliasEl.setAttribute("android:targetActivity", targetActivity)
                    aliasEl.setAttribute("android:enabled", (key == presetKey).toString())
                    aliasEl.setAttribute("android:exported", "true")
                    aliasEl.setAttribute("android:label", label)
                    if (icons.first.isNotEmpty()) aliasEl.setAttribute("android:icon", icons.first)
                    if (icons.second.isNotEmpty()) aliasEl.setAttribute("android:roundIcon", icons.second)

                    val filter = manifest.photosEl(
                        "intent-filter",
                        children = listOf(
                            manifest.photosEl("action", "android:name" to ACTION_MAIN),
                            manifest.photosEl("category", "android:name" to CATEGORY_LAUNCHER),
                        ),
                    )
                    aliasEl.appendChild(filter)
                    if (shortcutsMeta != null) {
                        aliasEl.appendChild(shortcutsMeta.cloneNode(true))
                    }
                    application.insertBefore(aliasEl, anchor.nextSibling)
                    anchor = aliasEl
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Disable Play Store Auto-Updates (Opt-In — for non-Clone installs)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDisablePlayAutoUpdatesPatch = patch(
    name = "Photos Play Store update shield",
    description = "[Opt-In] • Sets versionCode to Int.MAX_VALUE so Google Play never overwrites non-Clone patched Photos Aurora builds",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DISABLE_PLAY_AUTO_UPDATES)
        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }
    }
}
