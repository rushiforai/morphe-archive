package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.ResourcePatchBuilder
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import dev.jason.gboardpatches.patches.gboard.features.about.gboardAboutPageResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardSelectAllPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardAdapterTrimPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardColumnCountPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardItemBindPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardLoaderPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboard.gboardClipboardPrunePatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.clipboardcontentlimit.gboardClipboardContentLimitFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.cursortrackpad.gboardCursorTrackpadFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardImageStickersManifestPatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardPanelHeightPatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardStickerButtonPatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardTextShortcutsPatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardVietExtrasFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardVietExtrasKeyboardPatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardVietExtrasSettingsPatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardKeyEventPatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardLanguageKeySoftKeyPatch
import dev.jason.gboardpatches.patches.gboard.features.keypresshaptics.gboardKeypressHapticsFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.keypresshaptics.gboardKeypressHapticsFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardTouchFilterPatch
import dev.jason.gboardpatches.patches.gboard.features.vietextras.gboardVietnameseTelexSwipePatch
import dev.jason.gboardpatches.patches.gboard.features.packagerename.applyGboardApplicationDisplayName
import dev.jason.gboardpatches.patches.gboard.features.packagerename.gboardPackageRenameResourcePatch
import dev.jason.gboardpatches.patches.gboard.features.packagerename.isValidGboardPackageName
import dev.jason.gboardpatches.patches.gboard.features.packagerename.isValidGboardAppDisplayName
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardAccessPointPatch
import dev.jason.gboardpatches.patches.gboard.features.splitkeyboard.gboardSplitKeyboardModePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.accesspoint.gboardAccessPointContributionsPatch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_DEFAULT_PATCHED_PACKAGE_NAME
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PACKAGE_NAME

/** Only the patches in this file are published. The others stay out of the keyboard. */
private fun gboardPublicResourcePatch(
    featureId: String,
    name: String,
    description: String,
    default: Boolean,
    block: ResourcePatchBuilder.() -> Unit,
) = GboardTargetAdmission.admittedContributions(featureId).let { admitted ->
    resourcePatch(
        name = name.takeIf { admitted.isNotEmpty() },
        description = description,
        default = default,
    ) {
        if (admitted.isNotEmpty()) {
            block()
            GboardContributionWiring.wireAdmitted(featureId, admitted, this)
        }
    }
}

@Suppress("unused")
val gboardCursorTrackpadPatch = gboardPublicResourcePatch(
    featureId = "enable_cursor_trackpad_mode",
    name = "Enable cursor trackpad mode",
    description = "Giữ phím cách để di con trỏ như iPhone, hoặc để đổi ngôn ngữ, tuỳ chọn.\n" +
        "Hold the space bar to move the cursor or to switch languages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardCursorTrackpadFeatureMarkerPatch,
        gboardCursorTrackpadFlagValuePatch,
        gboardVietExtrasSettingsPatch,
        gboardTouchFilterPatch,
        gboardKeyEventPatch,
    )
}

@Suppress("unused")
val gboardSplitKeyboardPatch = gboardPublicResourcePatch(
    featureId = "enable_split_keyboard",
    name = "Enable split keyboard",
    description = "Bàn phím chia đôi.\nEnable the split keyboard layout.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardSplitKeyboardFeatureMarkerPatch,
        gboardSplitKeyboardAccessPointPatch,
        gboardSplitKeyboardModePatch,
    )
}

@Suppress("unused")
val gboardKeypressHapticsPatch = gboardPublicResourcePatch(
    featureId = "keypress_haptics",
    name = "Keypress Vibration Intensity Control",
    description = "Rung phím: chỉnh theo độ mạnh thay vì rung dài hay ngắn.\n" +
        "Control keypress vibration intensity instead of duration.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardVietExtrasSettingsPatch,
        gboardKeypressHapticsFeatureMarkerPatch,
        gboardKeypressHapticsFlagValuePatch,
    )
}

@Suppress("unused")
val gboardClipboardEnhancementsPatch = gboardPublicResourcePatch(
    featureId = "clipboard_enhancements",
    name = "Clipboard Enhancements",
    description = "Bảng nhớ tạm: giữ lâu hơn, lưu nhiều hơn, chọn tất cả để xoá, số cột, số dòng xem trước.\n" +
        "Clipboard retention time, item limit, select all, preview lines, labels and columns.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardAboutPageResourcePatch,
        gboardPatchesSettingsPatch,
        gboardClipboardFeatureMarkerPatch,
        gboardClipboardLoaderPatch,
        gboardClipboardPrunePatch,
        gboardClipboardColumnCountPatch,
        gboardClipboardAdapterTrimPatch,
        gboardClipboardItemBindPatch,
        gboardClipboardSelectAllPatch
    )
}

@Suppress("unused")
val gboardClipboardContentLimitPatch = gboardPublicResourcePatch(
    featureId = "clipboard_custom_character_limit",
    name = "Clipboard Custom Character Limit",
    description = "Bảng nhớ tạm: đổi số ký tự tối đa của mỗi mục.\n" +
        "Customize the maximum character count for each text clipboard item.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardClipboardContentLimitFeatureMarkerPatch,
        gboardClipboardContentLimitFlagValuePatch
    )
}

@Suppress("unused")
val gboardVietnameseTelexSwipePublicPatch = gboardPublicResourcePatch(
    featureId = "vietnamese_telex_swipe",
    name = "Vietnamese Telex Swipe",
    description = "Vuốt Telex (nhuw ra như), quen dần với từ bạn hay viết, tự sửa ưo thành ươ.\n" +
        "Swipe Telex spellings, prefer the words you use, complete ươ.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardVietExtrasFeatureMarkerPatch("dev.jason.gboardpatches.feature.vietnamese_telex_swipe"),
        gboardVietExtrasSettingsPatch,
        gboardVietnameseTelexSwipePatch,
        gboardKeyEventPatch,
    )
}

@Suppress("unused")
val gboardLanguageKeyPatch = gboardPublicResourcePatch(
    featureId = "language_key",
    name = "Language Key",
    description = "Giữ phím phẩy cạnh phím cách để đổi ngôn ngữ hoặc mở sticker, tuỳ chọn.\n" +
        "Hold the comma key to switch languages or open your stickers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardVietExtrasFeatureMarkerPatch("dev.jason.gboardpatches.feature.language_key"),
        gboardVietExtrasSettingsPatch,
        gboardLanguageKeySoftKeyPatch,
        gboardKeyEventPatch,
    )
}

@Suppress("unused")
val gboardImageStickersPatch = gboardPublicResourcePatch(
    featureId = "image_stickers",
    name = "Image Stickers",
    description = "Biến ảnh hoặc chữ bạn gõ thành sticker, gắn từ, chia sẻ cả gói.\n" +
        "Turn your own images and words into stickers, and share packs of them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardVietExtrasFeatureMarkerPatch("dev.jason.gboardpatches.feature.image_stickers"),
        gboardVietExtrasSettingsPatch,
        gboardVietExtrasKeyboardPatch,
        gboardImageStickersManifestPatch,
        gboardStickerButtonPatch,
        gboardPanelHeightPatch,
        gboardAccessPointContributionsPatch,
    )
}

@Suppress("unused")
val gboardTextShortcutsPublicPatch = gboardPublicResourcePatch(
    featureId = "text_shortcuts",
    name = "Text Shortcuts",
    description = "Gõ tắt, tính nhẩm 125*3, gợi ý cụm từ hay dùng và sticker theo từ.\n" +
        "Text shortcuts, sums, phrases you use often, and stickers for words.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardVietExtrasFeatureMarkerPatch("dev.jason.gboardpatches.feature.text_shortcuts"),
        gboardVietExtrasSettingsPatch,
        gboardVietExtrasKeyboardPatch,
        gboardTextShortcutsPatch,
    )
}

@Suppress("unused")
val gboardShakeToUndoPatch = gboardPublicResourcePatch(
    featureId = "shake_to_undo",
    name = "Shake to Undo",
    description = "Lắc máy khi đang gõ để hoàn tác hoặc làm lại.\n" +
        "Shake the phone while typing to undo or redo.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(
        gboardPatchesSettingsPatch,
        gboardVietExtrasFeatureMarkerPatch("dev.jason.gboardpatches.feature.shake_to_undo"),
        gboardVietExtrasSettingsPatch,
        gboardVietExtrasKeyboardPatch,
    )
}

@Suppress("unused")
val gboardPackageRenamePatch = gboardPublicResourcePatch(
    featureId = "package_rename",
    name = "Package Rename",
    description = "Đổi tên gói và tên app để cài song song với Gboard gốc.\n" +
        "Rename the package to a configurable name (default dev.jason.com...latin) and allow a " +
        "custom app name so it can be installed alongside the official Gboard.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    val appDisplayName = stringOption(
        key = "app_display_name",
        default = "Gboard Việt+",
        values = linkedMapOf(
            "Gboard" to "Gboard",
            "Gboard Dev" to "Gboard Dev",
            "Gboard Patches" to "Gboard Patches",
            "Gboard Mod" to "Gboard Mod",
            "GboardWu" to "GboardWu",
            "Gboard Việt+" to "Gboard Việt+",
        ),
        title = "Tên app / App name",
        description = "",
        required = true,
    ) { value ->
        isValidGboardAppDisplayName(value)
    }

    val packageName = stringOption(
        key = "package_name",
        default = GBOARD_DEFAULT_PATCHED_PACKAGE_NAME,
        values = linkedMapOf(
            GBOARD_DEFAULT_PATCHED_PACKAGE_NAME to GBOARD_DEFAULT_PATCHED_PACKAGE_NAME,
            GBOARD_PACKAGE_NAME to GBOARD_PACKAGE_NAME,
        ),
        title = "Tên gói / Package name",
        description = "Để mặc định là được. Chọn com.google.android.inputmethod.latin thì không cài " +
            "song song với Gboard gốc được.\n" +
            "Must be a valid Android package name. Choosing the official package " +
            "com.google.android.inputmethod.latin changes only the app name and keeps the " +
            "package, so it cannot be installed alongside the official Gboard. " +
            "Packages renamed by other tools are not supported.",
        required = true,
    ) { value ->
        isValidGboardPackageName(value)
    }

    dependsOn(
        gboardPackageRenameResourcePatch { checkNotNull(packageName.value) }
    )

    finalize {
        applyGboardApplicationDisplayName(displayName = checkNotNull(appDisplayName.value))
    }
}

@Suppress("unused")
val gboardSignatureBypassPatch = gboardPublicResourcePatch(
    featureId = "add_gboard_signature_bypass",
    name = "Add Gboard Signature Bypass",
    description = "Bắt buộc phải có để Gboard đã vá chạy được.\n" +
        "Bypass Gboard signature whitelist checks and force them to pass.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)
}

object GboardPublishedPatchCatalog {
    /** Clipboard, cursor and split keyboard by jasonwu1994, and what FINN added. */
    internal val publishedFeatures = setOf(
        "add_gboard_signature_bypass",
        "package_rename",
        "clipboard_enhancements",
        "clipboard_custom_character_limit",
        "enable_cursor_trackpad_mode",
        "enable_split_keyboard",
        "keypress_haptics",
        "vietnamese_telex_swipe",
        "language_key",
        "image_stickers",
        "text_shortcuts",
        "shake_to_undo",
    )

    val morpheRegistrations: Set<Patch> = linkedSetOf(
        gboardCursorTrackpadPatch,
        gboardSplitKeyboardPatch,
        gboardKeypressHapticsPatch,
        gboardClipboardEnhancementsPatch,
        gboardClipboardContentLimitPatch,
        gboardVietnameseTelexSwipePublicPatch,
        gboardLanguageKeyPatch,
        gboardImageStickersPatch,
        gboardTextShortcutsPublicPatch,
        gboardShakeToUndoPatch,
        gboardPackageRenamePatch,
        gboardSignatureBypassPatch,
    ).filterTo(linkedSetOf()) { patch -> patch.name != null }

    fun publishedInventory(version: String): String {
        val publishedPatches = morpheRegistrations.sortedBy { patch -> patch.name }.map { patch ->
            PublishedPatch(
                name = patch.name!!,
                description = patch.description,
                use = patch.default,
                dependencies = patch.dependencies.mapNotNull { dependency -> dependency.name }.sorted(),
                compatiblePackages = patch.compatibility?.mapNotNull { compatibility ->
                    compatibility.publishedPackageVersions()
                }?.toMap(),
                options = patch.options.values.map { option ->
                    PublishedPatch.Option(
                        key = option.key,
                        title = option.title,
                        description = option.description,
                        required = option.required,
                        type = option.type.toString(),
                        default = option.default,
                        values = option.values,
                    )
                },
            )
        }
        val gson = GsonBuilder()
            .serializeNulls()
            .disableHtmlEscaping()
            .setPrettyPrinting()
            .create()
        val inventory = JsonObject().apply {
            addProperty("version", version)
            add("patches", gson.toJsonTree(publishedPatches))
        }

        return gson.toJson(inventory) + "\n"
    }

    // Keeps the published package-to-versions shape that patcher 2.x no longer exposes:
    // stable targets win over experimental ones, and any version-less target means all versions.
    private fun Compatibility.publishedPackageVersions(): Pair<String, Set<String>?>? {
        val packageName = packageName ?: return null
        val listedTargets = targets.filter { target -> !target.isExperimental }.ifEmpty { targets }
        if (listedTargets.isEmpty() || listedTargets.any { target -> target.version == null }) {
            return packageName to null
        }
        return packageName to listedTargets.mapTo(linkedSetOf()) { target -> target.version!! }
    }

    private class PublishedPatch(
        val name: String,
        val description: String?,
        val use: Boolean,
        val dependencies: List<String>,
        val compatiblePackages: Map<String, Set<String>?>?,
        val options: List<Option>,
    ) {
        class Option(
            val key: String,
            val title: String?,
            val description: String?,
            val required: Boolean,
            val type: String,
            val default: Any?,
            val values: Map<String, Any?>?,
        )
    }
}
