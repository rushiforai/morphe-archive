package app.morphe.patches.vkvideo.ad

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO_TV
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// VideoAdvertisementsRepositoryImpl
internal object VideoAdvertisementsRepoGFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "VideoAdvertisementsRepositoryImpl.kt" },
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/vk/dto/common/InstreamAd;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J"
    )
)

internal object VideoAdvertisementsRepoBFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "VideoAdvertisementsRepositoryImpl.kt" },
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/vk/dto/common/AdSection;")
)

internal object VideoAdvertisementsRepoCFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "VideoAdvertisementsRepositoryImpl.kt" },
    returnType = "V",
    parameters = listOf("Lcom/vk/libvideo/api/ad/VideoAdvertisementsRepository\$AdType;")
)

internal object VideoAdvertisementsRepoDFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "VideoAdvertisementsRepositoryImpl.kt" && !classDef.type.contains("\$") },
    returnType = "V",
    parameters = listOf("J")
)

// VideoAdLayout (com.vk.libvideo.design.view.ad.VideoAdLayout)
internal object VideoAdLayoutAFingerprint : Fingerprint(
    definingClass = "Lcom/vk/libvideo/design/view/ad/VideoAdLayout;",
    returnType = "V",
    custom = { method, _ ->
        method.name == "bind" || (
            method.name != "<init>" &&
                method.parameterTypes.lastOrNull()?.toString() == "Lkotlin/Lazy;"
            )
    }
)

// VideoFileOld (com.vk.dto.common.VideoFileOld): ad getters
internal object VideoFileOldInstreamAdFingerprint : Fingerprint(
    definingClass = "Lcom/vk/dto/common/VideoFileOld;",
    returnType = "Lcom/vk/dto/common/InstreamAd;",
    parameters = emptyList()
)

internal object VideoFileOldVideoAdInfoFingerprint : Fingerprint(
    definingClass = "Lcom/vk/dto/common/VideoFileOld;",
    returnType = "Lcom/vk/dto/common/VideoAdInfo;",
    parameters = emptyList()
)

internal object VideoFileOldOrdAdInfoFingerprint : Fingerprint(
    definingClass = "Lcom/vk/dto/common/VideoFileOld;",
    returnType = "Lcom/vk/dto/common/OrdAdInfo;",
    parameters = emptyList()
)

// VideoAttachment (com.vkontakte.android.attachments.VideoAttachment)
internal object VideoAttachmentBcFingerprint : Fingerprint(
    definingClass = "Lcom/vkontakte/android/attachments/VideoAttachment;",
    returnType = "Lcom/vkontakte/android/attachments/ShitAttachment;",
    parameters = emptyList()
)

internal object VideoAttachmentGcFingerprint : Fingerprint(
    definingClass = "Lcom/vkontakte/android/attachments/VideoAttachment;",
    returnType = "V",
    parameters = listOf("Lcom/vkontakte/android/attachments/ShitAttachment;")
)

// VideoGrowthTrapsManagerImpl
internal object VideoGrowthTrapsManagerAFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "VideoGrowthTrapsManagerImpl.kt" && !classDef.type.contains("\$") },
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L", "Z", "L")
)

internal object VideoGrowthTrapsManagerBFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "VideoGrowthTrapsManagerImpl.kt" && !classDef.type.contains("\$") },
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "L", "J", "Lcom/vk/video/growth/api/data/VideoGrowthCommunitySource;")
)

internal object VideoGrowthTrapsManagerCFingerprint : Fingerprint(
    custom = { _, classDef -> classDef.sourceFile == "VideoGrowthTrapsManagerImpl.kt" && !classDef.type.contains("\$") },
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "J", "Lcom/vk/video/growth/api/data/VideoStandaloneUploadSource;")
)

internal object VideoGrowthTrapLauncherAFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "VideoGrowthTrapLauncherImpl.kt" &&
            !classDef.type.contains("\$") &&
            method.name != "<init>" &&
            method.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Context;"
    },
    returnType = "V"
)

@Suppress("unused")
val videoAdsPatch = bytecodePatch(
    name = "Video ad-blocker",
    description = "Removes video ads (pre-rolls, mid-rolls, post-rolls, and overlay ad controls), suppresses promo recommendation snippets, and disables promo popups.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)
    compatibleWith(COMPATIBILITY_VK_VIDEO_TV)

    execute {
        // Prevent VideoAdvertisementsRepositoryImpl from loading ads
        VideoAdvertisementsRepoGFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        VideoAdvertisementsRepoBFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        VideoAdvertisementsRepoCFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        VideoAdvertisementsRepoDFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        // Prevent VideoAdLayout from showing ad overlays in video player
        val adLayoutPatched = VideoAdLayoutAFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        } != null

        // Return null for video file ad getters so player sees no attached ad streams
        VideoFileOldInstreamAdFingerprint.methodOrNull?.apply {
            addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        }

        VideoFileOldVideoAdInfoFingerprint.methodOrNull?.apply {
            addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        }

        VideoFileOldOrdAdInfoFingerprint.methodOrNull?.apply {
            addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        }

        // Prevent VideoAttachment from returning or holding attached promo cards (ShitAttachment)
        VideoAttachmentBcFingerprint.methodOrNull?.apply {
            addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
        }

        VideoAttachmentGcFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        // Neutralize VideoGrowth traps
        VideoGrowthTrapsManagerAFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        VideoGrowthTrapsManagerBFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        VideoGrowthTrapsManagerCFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        val trapLauncherPatched = VideoGrowthTrapLauncherAFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        } != null

        println("VideoAdsPatch: VideoAdLayout=${if (adLayoutPatched) "matched" else "MISS"}, VideoGrowthTrapLauncher=${if (trapLauncherPatched) "matched" else "MISS"}")

        // Android TV (com.vk.tv) ad hooks
        var tvAdsGates = 0
        var tvAdsStarts = 0
        var tvAdsRequests = 0
        var tvVitrinaHooks = 0
        var tvPauseBannerHooks = 0
        var tvAdsFreeSnackbarHooks = 0

        fun hasAnyString(method: com.android.tools.smali.dexlib2.iface.Method, needles: Set<String>): Boolean {
            val instructions = method.implementation?.instructions ?: return false
            return instructions.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? StringReference
                ref != null && ref.string in needles
            }
        }

        classDefForEach { classDef ->
            val src = classDef.sourceFile ?: return@classDefForEach
            val type = classDef.type
            when (src) {
                "TvPlayerAdsDelegate.kt" -> {
                    val isTvAdsDelegate = type.startsWith("Lcom/vk/tv/features/player/presentation/ads/") ||
                        type.startsWith("Lcom/vk/tv/features/redesign/player/ads/")
                    if (!isTvAdsDelegate) return@classDefForEach
                    for (method in mutableClassDefBy(classDef).methods) {
                        val params = method.parameterTypes.map(CharSequence::toString)
                        if (method.returnType == "Z" &&
                            params == listOf("Lcom/vk/dto/common/AdSection;", "Ljava/lang/Float;")
                        ) {
                            method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                            tvAdsGates++
                        } else if (method.returnType == "V" && hasAnyString(method, setOf("fullscreenOn"))) {
                            method.addInstructions(0, "return-void")
                            tvAdsStarts++
                        } else if (method.returnType == "V" &&
                            hasAnyString(method, setOf("request_preroll", "request_midroll", "request_postroll"))
                        ) {
                            method.addInstructions(0, "return-void")
                            tvAdsRequests++
                        }
                    }
                }
                "AdsCoordinator.kt" -> {
                    if (type.contains("$")) return@classDefForEach
                    for (method in mutableClassDefBy(classDef).methods) {
                        val params = method.parameterTypes.map(CharSequence::toString)
                        if (method.returnType == "V" &&
                            (params == listOf("Ljava/util/List;") || params == listOf("J"))
                        ) {
                            method.addInstructions(0, "return-void")
                            tvVitrinaHooks++
                        }
                    }
                }
                "TvVitrinaAdsActor.kt" -> {
                    if (type.contains("$")) return@classDefForEach
                    for (method in mutableClassDefBy(classDef).methods) {
                        val params = method.parameterTypes.map(CharSequence::toString)
                        if (method.returnType == "V" &&
                            params.size == 1 &&
                            params[0].startsWith("Lcom/vk/tv/features/player/presentation/ads/vitrina/")
                        ) {
                            method.addInstructions(0, "return-void")
                            tvVitrinaHooks++
                        }
                    }
                }
                "TvPauseAdBannerInteractorImpl.kt" -> {
                    if (type.contains("$")) return@classDefForEach
                    for (method in mutableClassDefBy(classDef).methods) {
                        val params = method.parameterTypes.map(CharSequence::toString)
                        if (method.returnType == "Z" && params.size == 1) {
                            method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                            tvPauseBannerHooks++
                        } else if (method.returnType == "V" &&
                            params == listOf("Ljava/lang/String;", "Ljava/lang/Long;", "J")
                        ) {
                            method.addInstructions(0, "return-void")
                            tvPauseBannerHooks++
                        }
                    }
                }
                "TvAdsFreeSubscriptionInteractorImpl.kt" -> {
                    if (type.contains("$")) return@classDefForEach
                    for (method in mutableClassDefBy(classDef).methods) {
                        if (method.returnType == "Z" &&
                            method.parameterTypes.isEmpty() &&
                            hasAnyString(method, setOf("pref_key_ads_free_snackbar_show"))
                        ) {
                            method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                            tvAdsFreeSnackbarHooks++
                        }
                    }
                }
            }
        }

        if (tvAdsGates + tvAdsStarts + tvAdsRequests + tvVitrinaHooks + tvPauseBannerHooks + tvAdsFreeSnackbarHooks > 0) {
            println(
                "VideoAdsPatch (TV): gates=$tvAdsGates, starts=$tvAdsStarts, requests=$tvAdsRequests, " +
                    "vitrina=$tvVitrinaHooks, pauseBanner=$tvPauseBannerHooks, adsFreeSnackbar=$tvAdsFreeSnackbarHooks"
            )
        }
    }
}
