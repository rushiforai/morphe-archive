/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.Label
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31t
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.WeakHashMap

// Build-time registry behind the bug log's patch attribution. Each patch records, from its execute
// block, that it was applied (with its option values) and which Zalo methods it modified. When the
// Bug log patch is applied, its finalize block bakes all of it into the extension: the applied-patch
// manifest for the session header, the modified-method list for crash attribution, and a hook
// breadcrumb at the start of every hooked method. Without the Bug log patch nothing is baked and the
// registration calls cost nothing at runtime.

/** Bug-log patch ids: the patch name in kebab-case. Each must have a constant in the extension enum `buglog/Patch`. */
internal object PatchId {
    const val CORE = "core"
    const val AMOLED_DARK_THEME = "amoled-dark-theme"
    const val BUG_LOG = "bug-log"
    const val CALL_RECORDING = "call-recording"
    const val CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES = "chat-heads-instead-of-android-bubbles"
    const val CLONE_PACKAGE = "clone-package"
    const val CUSTOM_ACCENT_COLOR = "custom-accent-color"
    const val CUSTOM_APP_ICON = "custom-app-icon"
    const val CUSTOM_FONT = "custom-font"
    const val CUSTOM_SOUNDS = "custom-sounds"
    const val CUSTOMIZE_NAVIGATION_TABS = "customize-navigation-tabs"
    const val DRIVE_BACKUP_VIA_MICROG = "drive-backup-via-microg"
    const val GOOGLE_MAPS_VIA_MICROG = "google-maps-via-microg"
    const val FIX_VIDEO_CALL_VOLUME = "fix-video-call-volume"
    const val HIDE_BUSINESS_BOX_IN_MESSAGES = "hide-business-box-in-messages"
    const val HIDE_MEDIA_BOX_IN_MESSAGES = "hide-media-box-in-messages"
    const val HIDE_OA_ACCOUNTS_IN_MESSAGES = "hide-oa-accounts-in-messages"
    const val HIDE_ADS_IN_MESSAGES = "hide-ads-in-messages"
    const val HIDE_DELIVERY_RECEIPTS = "hide-delivery-receipts"
    const val HIDE_FEED_ADS = "hide-feed-ads"
    const val HIDE_READ_RECEIPTS = "hide-read-receipts"
    const val HIDE_TEXT_TYPING = "hide-text-typing"
    const val HIDE_ZALO_VIDEO_ADS = "hide-zalo-video-ads"
    const val LIQUID_GLASS_NAVIGATION_BAR = "liquid-glass-navigation-bar"
    const val MARK_AS_READ_FROM_NOTIFICATIONS = "mark-as-read-from-notifications"
    const val MESSAGE_INPUT_LINES = "message-input-lines"
    const val MUTE_ALL_NOTIFICATIONS = "mute-all-notifications"
    const val NATIVE_SIGNATURE_FIX = "native-signature-fix"
    const val OPEN_LINKS_IN_EXTERNAL_BROWSER = "open-links-in-external-browser"
    const val PASSCODE_RELOCK_GRACE = "passcode-relock-grace"
    const val RICH_TEXT_FORMATTING = "rich-text-formatting"
    const val SAVE_MEDIA = "save-media"
    const val SEND_PHOTOS_IN_ORIGINAL_QUALITY = "send-photos-in-original-quality"
    const val UNLIMITED_QUICK_MESSAGES = "unlimited-quick-messages"
    const val VIEW_ONLINE_STATUS_PRIVATELY = "view-online-status-privately"
    const val CHAT_FILE_KEEPER = "chat-file-keeper"
    const val HIDE_STORY_VIEWS = "hide-story-views"
    const val FORCE_HIGHEST_VIDEO_QUALITY = "force-highest-video-quality"
    const val HIDE_CALL_ENDED_TOAST = "hide-call-ended-toast"
    const val KEEP_EXPIRED_MEDIA_ACCESSIBLE = "keep-expired-media-accessible"
    const val REMOVE_MEDIA_BACKUP_AGE_LIMIT = "remove-media-backup-age-limit"
    const val FILTER_PROMO_NOTIFICATIONS = "filter-promo-notifications"
    const val DISABLE_TELEMETRY_AD_ID = "disable-telemetry-ad-id"
    const val CHANGE_PHOTOS_PICKER_PACKAGE = "change-photos-picker-package"
    const val ENABLE_STRANGER_NOTIFICATIONS = "enable-stranger-notifications"
    const val HIDE_ZSTYLE_AND_ZBUSINESS = "hide-zstyle-and-zbusiness"
    const val DISABLE_SPONSORED_AND_OFFLINE_ADS = "disable-sponsored-and-offline-ads"
    const val BYPASS_DRIVE_CONTACTS_PERMISSION = "bypass-drive-contacts-permission"
    const val CONFIGURABLE_BACKUP_INTERVAL = "configurable-backup-interval"
    const val CHAT_AVATAR_COMET = "chat-avatar-comet"
    const val CONVERSATION_GLASS_MENU = "conversation-glass-menu"
    const val SEARCH_RECENT_CONTACTS_GRID = "search-recent-contacts-grid"
    const val READ_ONLY_CHATS = "read-only-chats"
    const val INBOX_FILTER_CHIPS = "inbox-filter-chips"
    const val HIDE_ZALO_UPDATE_PROMPTS = "hide-zalo-update-prompts"
    const val CONFIRM_BEFORE_CALL = "confirm-before-call"
    const val NOTIFICATION_HISTORY = "notification-history"
    const val MESSAGE_SHIELD = "message-shield"
    const val EXACT_MESSAGE_TIMESTAMPS = "exact-message-timestamps"
    const val KEEP_SCREEN_ON_IN_CHAT = "keep-screen-on-in-chat"
    const val CONFIRM_BEFORE_SENDING_STICKERS = "confirm-before-sending-stickers"
    const val HIDE_FRIEND_SUGGESTIONS_IN_MESSAGES = "hide-friend-suggestions-in-messages"
    const val HIDE_STICKER_SUGGESTIONS = "hide-sticker-suggestions"
    const val HIDE_VIDEO_SECTION_IN_TIMELINE = "hide-video-section-in-timeline"
    const val NOTIFICATION_BURST_COOLDOWN = "notification-burst-cooldown"
    const val AUTO_HIDE_KEYBOARD_ON_SCROLL = "auto-hide-keyboard-on-scroll"
    const val HIDE_PREVIEW_IN_RECENTS = "hide-preview-in-recents"
    const val SELECTABLE_PARTIAL_TEXT_COPY = "selectable-partial-text-copy"
    const val DISABLE_TIMELINE_VIDEO_AUTOPLAY = "disable-timeline-video-autoplay"
    const val DISABLE_ANIMATED_STICKER_AUTOPLAY = "disable-animated-sticker-autoplay"
    const val HIDE_STORIES_BAR = "hide-stories-bar"
    const val HIDE_BIRTHDAY_HUB = "hide-birthday-hub"
    const val HIDE_CHAT_TOOLTIPS = "hide-chat-tooltips"
    const val BLOCK_RATING_PROMPTS = "block-rating-prompts"
    const val CLEAN_GLOBAL_SEARCH = "clean-global-search"
    const val HIDE_ZCLOUD_PROMPTS = "hide-zcloud-prompts"
    const val DISABLE_CHAT_EFFECTS = "disable-chat-effects"
    const val HIDE_TIMELINE_ZVIDEO_TAB = "hide-timeline-zvideo-tab"
    const val HIDE_CHAT_LIST_CALL_BUTTON = "hide-chat-list-call-button"
    const val EXPAND_MULTI_SELECT_LIMIT = "expand-multi-select-limit"
    const val BOOST_CALL_VOLUME = "boost-call-volume"
    const val CUSTOM_CHAT_TEXT_COLOR = "custom-chat-text-color"
    const val HIGH_QUALITY_VOICE_MESSAGES = "high-quality-voice-messages"
    const val DISABLE_BUILT_IN_DOH = "disable-built-in-doh"
    const val UNLOCK_CHAT_LABELS = "unlock-chat-labels"
    const val ENABLE_GROUP_NICKNAMES = "enable-group-nicknames"
    const val RESTORE_PROFILE_MUSIC = "restore-profile-music"
    const val CUSTOM_APP_FONT_SCALE = "custom-app-font-scale"
    const val BLOCK_BACKGROUND_TRACKERS = "block-background-trackers"
    const val DISABLE_AUTO_SHARE_PROFILE_UPDATES = "disable-auto-share-profile-updates"
    const val DISABLE_TIMELINE_PRECACHE_AND_RELOAD = "disable-timeline-precache-and-reload"
    const val ENHANCE_VIDEO_CALLS = "enhance-video-calls"
    const val UNLOCK_MY_CLOUD_HIDE_AND_PINNING = "unlock-my-cloud-hide-and-pinning"
    const val ENABLE_E2EE_EVERYWHERE = "enable-e2ee-everywhere"
    const val SHARE_HIDDEN_STICKER_PACKS = "share-hidden-sticker-packs"
    const val ONE_TAP_GHOST_MODE = "one-tap-ghost-mode"
    const val FORCE_HIGH_REFRESH_RATE = "force-high-refresh-rate"
    const val NOTIFICATION_PRIVACY_SHIELD = "notification-privacy-shield"
    const val CUSTOM_CHAT_WALLPAPER = "custom-chat-wallpaper"
    const val BLOCK_ZALO_TRACKING_ENDPOINTS = "block-zalo-tracking-endpoints"
    const val HOLD_STORIES_AT_END = "hold-stories-at-end"
    const val RESTORE_DEV_TOOLS_MENU = "restore-dev-tools-menu"
    const val HIDE_DISCOVERY_RED_DOTS = "hide-discovery-red-dots"
    const val HIDE_ONLINE_DOTS = "hide-online-dots"
    const val QUICK_RENAME_IN_CHAT_HEADER = "quick-rename-in-chat-header"
    const val MINIMAL_TOP_BAR = "minimal-top-bar"
    const val BIOMETRIC_APP_LOCK = "biometric-app-lock"
    const val NOTIFICATION_RULES = "notification-rules"
    const val CLEAN_CHAT_LIST = "clean-chat-list"
    const val INSTANT_DELETE_EFFECT = "instant-delete-effect"
    const val CHAT_SCREEN_GLASS = "chat-screen-glass"
    const val REACTION_CONTROLS = "reaction-controls"
    const val RESTORE_GOOGLE_DRIVE_BACKUP = "restore-google-drive-backup"
    const val CUSTOM_DISAPPEARING_TTL = "custom-disappearing-ttl"
    const val CHANGE_APP_NAME = "change-app-name"
    const val PERSONAL_MAPS_SDK_CREDENTIAL = "personal-maps-sdk-credential"
    const val VISIBLE_PROFILE_IMAGE_EXPORT = "visible-profile-image-export"
    const val FAST_NOTIFICATIONS = "fast-notifications"
    const val STRIP_PHOTO_EXIF = "strip-photo-exif"
    const val INLINE_MESSAGE_TRANSLATOR = "inline-message-translator"
    const val CUSTOM_LOCATION_PICKER = "custom-location-picker"
    const val CUSTOM_SYSTEM_MESSAGE_PILL = "custom-system-message-pill"
    const val GROUP_NOTIFICATIONS_BY_CONVERSATION = "group-notifications-by-conversation"
    const val INBOX_TYPING_INDICATOR = "inbox-typing-indicator"
    const val CALL_AUDIO_ROUTE_GUARD = "call-audio-route-guard"
    const val SMARTWATCH_CALL_NOTICE = "smartwatch-call-notice"
    const val VOICE_NOTE_TOOLS = "voice-note-tools"
    const val MESSAGE_BOOKMARKS = "message-bookmarks"
    const val CONTACT_NOTES = "contact-notes"
    const val SAVE_STICKER_GIF = "save-sticker-gif"
    const val SMART_AUTO_REPLY = "smart-auto-reply"
    const val OFFLINE_CHAT_EXPORTER = "offline-chat-exporter"
    const val CONFIRM_SEND_GUARD = "confirm-send-guard"
    const val PER_CONTACT_SOUNDS = "per-contact-sounds"
    const val LOCAL_MESSAGE_REMINDERS = "local-message-reminders"
    const val MEDIA_INFO = "media-info"
    const val CHAT_FOCUS_READER = "chat-focus-reader"
    const val WALL_COMMENT_GOOGLE_PHOTOS_PICKER = "wall-comment-google-photos-picker"
    const val CONFIRM_UNFRIEND_LEAVE_GROUP = "confirm-unfriend-leave-group"
    const val AUTO_SAVE_CHAT_DRAFTS = "auto-save-chat-drafts"
    const val CLEAN_TEXT_QUICK_COPY = "clean-text-quick-copy"
    const val QUICK_JUMP_PINNED_MESSAGES = "quick-jump-pinned-messages"
    const val COMPACT_STICKER_PICKER_BAR = "compact-sticker-picker-bar"
    const val CALL_NETWORK_QUALITY_HUD = "call-network-quality-hud"
    const val CHAT_MEDIA_CACHE_BREAKDOWN = "chat-media-cache-breakdown"
    const val HIGH_CONTRAST_CHAT_TIMESTAMPS = "high-contrast-chat-timestamps"
    const val MINI_CHAT_BOUNDS_ROTATION_GUARD = "mini-chat-bounds-rotation-guard"
    const val PHISHING_AND_PUNYCODE_LINK_GUARD = "phishing-and-punycode-link-guard"
    const val CHAT_ENTITY_EXTRACTOR = "chat-entity-extractor"
    const val ON_DEVICE_IMAGE_OCR = "on-device-image-ocr"
    const val OLED_NIGHT_DIMMER = "oled-night-dimmer"
    const val RECALLED_MESSAGE_VAULT = "recalled-message-vault"
    const val CHAT_PEEK_PREVIEW = "chat-peek-preview"
    const val PROTECTED_CHAT_FREEDOM = "protected-chat-freedom"
    const val SHARE_SHEET_PINNED_CHATS = "share-sheet-pinned-chats"
    const val DUAL_PANE_FOLDABLE_LAYOUT = "dual-pane-foldable-layout"
    const val COMPACT_INBOX_LAYOUT = "compact-inbox-layout"
    const val HIGHLIGHTED_CHAT_FILTER = "highlighted-chat-filter"
    const val LOCAL_OA_TIMED_MUTE = "local-oa-timed-mute"
    const val HIDE_QUICK_MEDIA_BUTTONS = "hide-quick-media-buttons"
    const val COMPOSER_ICON_ARRANGER = "composer-icon-arranger"
    const val HIDDEN_ZALO_FEATURES = "hidden-zalo-features"
    const val IMPROVE_CAMERA_CAPTURE_QUALITY = "improve-camera-capture-quality"
    const val DELETE_ALL_CHAT_MEDIA = "delete-all-chat-media"
    const val SCHEDULED_MESSAGES = "scheduled-messages"
    const val CALL_AUTOMATION = "call-automation"
    const val VOICE_NOTE_DSP = "voice-note-dsp"
    const val MEDIA_AUTO_PURGE = "media-auto-purge"
    const val HIDDEN_CHAT_SHIELD = "hidden-chat-shield"
    const val ACCESSIBLE_SHARE_ACTIONS = "accessible-share-actions"
    const val COMPACT_CLOSE_FRIEND_BIRTHDAY_CARDS = "compact-close-friend-birthday-cards"
    const val QUIET_REACTION_PICKER = "quiet-reaction-picker"
    const val READABLE_CHAT_RESUME_BUTTON = "readable-chat-resume-button"
    const val READABLE_MENTION_JUMP_BUTTONS = "readable-mention-jump-buttons"
    const val READABLE_PHOTO_SELECTION_COUNT = "readable-photo-selection-count"
    const val INSTALL_APK_FILES_FROM_CHATS = "install-apk-files-from-chats"
    const val OPEN_DOCUMENTS_IN_APP = "open-documents-in-app"
    const val SEND_LONG_TEXT_AS_FILE = "send-long-text-as-file"
    const val HIGHLIGHT_CHATS = "highlight-chats"
    const val FAKE_GROUP_ROLE = "fake-group-role"
}

private class BugLogRegistry {
    /** Patch id to its build-time option values, in registration order. */
    val applied = LinkedHashMap<String, Map<String, String>>()
    /** Patches that log their own breadcrumb instead of getting an injected one. */
    val selfReportedHooks = LinkedHashSet<String>()
    /** Method descriptor ("Lcls;->name(args)R") to the patches that modified it. */
    val touched = LinkedHashMap<String, LinkedHashSet<String>>()
    /** Method descriptor to the method and the patches whose breadcrumb goes at its start. */
    val hits = LinkedHashMap<String, Pair<MutableMethod, LinkedHashSet<String>>>()
}

// Keyed by patcher run so a second run in the same JVM (Manager, desktop) starts clean. Each run has
// its own PackageMetadata instance (identity equality), so it stands in for the run.
private val registries = WeakHashMap<PackageMetadata, BugLogRegistry>()

private val bugLogRegistry: BugLogRegistry
    get() = synchronized(registries) { registries.getOrPut(packageMetadata) { BugLogRegistry() } }

private fun Method.descriptor() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Method.isExtensionCode() = definingClass.startsWith(EXTENSION_DESCRIPTOR_PREFIX)

/**
 * Records that [patchId] is applied, with its build-time [options]. Call once from the patch's
 * execute block. [selfReportedHook] marks a patch whose extension logs its own breadcrumb.
 */
internal fun registerApplied(
    patchId: String,
    options: Map<String, Any?> = emptyMap(),
    selfReportedHook: Boolean = false,
) {
    val registry = bugLogRegistry
    registry.applied[patchId] = options.mapValues { (_, value) -> value?.toString() ?: "null" }
    if (selfReportedHook) registry.selfReportedHooks += patchId
}

/** Records that [patchId] modified the Zalo [method], for crash attribution. Extension methods are ignored. */
internal fun registerTouched(patchId: String, method: Method) {
    if (method.isExtensionCode()) return
    bugLogRegistry.touched.getOrPut(method.descriptor()) { LinkedHashSet() } += patchId
}

/**
 * Queues the [patchId] hook breadcrumb (`Hits.<camelCaseId>()`, no arguments, so no register is
 * touched) for the start of [method]. Inserted by the Bug log patch's finalize block, after every
 * patch has finished editing, so no patch's instruction indexes shift under it.
 */
internal fun injectHit(method: MutableMethod, patchId: String) {
    if (method.isExtensionCode() || method.implementation == null) return
    bugLogRegistry.hits.getOrPut(method.descriptor()) { method to LinkedHashSet() }.second += patchId
}

/** [registerTouched] plus [injectHit] for each runtime hook [methods] of [patchId]. */
internal fun registerHooks(patchId: String, vararg methods: MutableMethod) {
    methods.forEach { method ->
        registerTouched(patchId, method)
        injectHit(method, patchId)
    }
}

/**
 * Smali added with plain `addInstructions(index, smali)` keeps its own branch labels attached to the
 * inline compiler's scratch method. Their offsets are only right while nothing is inserted above the
 * snippet, and the breadcrumb is inserted at index 0, so the branch would land a few code units short
 * and ART rejects the class. Re-point every such branch at the same instruction in this method first.
 */
private fun MutableMethod.rebindScratchLabels() {
    val implementation = implementation ?: return
    val instructions = implementation.instructions
    instructions.toList().forEachIndexed { index, instruction ->
        if (instruction is BuilderSwitchPayload) {
            check(instruction.switchElements.none { it.target.isScratch() }) {
                "Bug log: switch in ${descriptor()} targets a scratch label; add that smali with addInstructionsWithLabels"
            }
            return@forEachIndexed
        }
        if (instruction !is BuilderOffsetInstruction) return@forEachIndexed
        if (!instruction.target.isScratch()) return@forEachIndexed
        val target = instruction.target.location.instruction
        val targetIndex = if (target == null) -1 else instructions.indexOfFirst { it === target }
        check(targetIndex >= 0) {
            "Bug log: branch at $index in ${descriptor()} targets a label outside the method; add that smali with addInstructionsWithLabels"
        }
        val label = implementation.newLabelForIndex(targetIndex)
        val rebound = when (instruction) {
            is BuilderInstruction10t -> BuilderInstruction10t(instruction.opcode, label)
            is BuilderInstruction20t -> BuilderInstruction20t(instruction.opcode, label)
            is BuilderInstruction30t -> BuilderInstruction30t(instruction.opcode, label)
            is BuilderInstruction21t -> BuilderInstruction21t(instruction.opcode, instruction.registerA, label)
            is BuilderInstruction22t -> BuilderInstruction22t(instruction.opcode, instruction.registerA, instruction.registerB, label)
            is BuilderInstruction31t -> BuilderInstruction31t(instruction.opcode, instruction.registerA, label)
            else -> error("Bug log: cannot rebind ${instruction.opcode} in ${descriptor()}")
        }
        implementation.replaceInstruction(index, rebound)
    }
}

/** True when the label's location belongs to another method (its instruction has moved on). */
private fun Label.isScratch(): Boolean {
    val target = location.instruction as? BuilderInstruction
    return target == null || target.location !== location
}

/** `hide-read-receipts` to `hideReadReceipts`, the breadcrumb method in `buglog/Hits`. */
internal fun hitMethodName(patchId: String): String {
    val parts = patchId.split('-')
    return parts.first() + parts.drop(1).joinToString("") { part -> part.replaceFirstChar(Char::uppercaseChar) }
}

/** `hide-read-receipts` to `HIDE_READ_RECEIPTS`, the constant in `buglog/Patch`. */
private fun enumConstantName(patchId: String) = patchId.uppercase().replace('-', '_')

/** Escapes [value] for a smali string literal; non-ASCII as \u escapes. */
private fun smaliString(value: String) = buildString {
    value.forEach { char ->
        when {
            char == '\\' -> append("\\\\")
            char == '"' -> append("\\\"")
            char == '\n' -> append("\\n")
            char.code < 0x20 || char.code > 0x7e -> append("\\u%04x".format(char.code))
            else -> append(char)
        }
    }
}

/** Replaces the body of the static `String name()` stub in [classType] with `return value`. */
internal fun bakeStringStub(classType: String, name: String, value: String) {
    val stub = mutableClassDefBy(classType).methods.single {
        it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }
    val implementation = stub.implementation!!
    check(implementation.registerCount >= 1) { "$classType->$name has no register for the baked value" }
    repeat(implementation.instructions.size) { implementation.removeInstruction(0) }
    stub.addInstructions(0, "const-string v0, \"${smaliString(value)}\"\nreturn-object v0")
}

/**
 * Bakes the registry into the extension. Called from the Bug log patch's finalize block, which runs
 * after every patch's execute block. Fails the build when a registered patch id has no constant in
 * the extension enum, so ids cannot silently drift from the Java side.
 */
internal fun bakeBugLogRegistry() {
    val registry = bugLogRegistry

    val enumClass = classDefBy(ZAXOR_LOG_PATCH)
    val constants = enumClass.fields
        .filter { AccessFlags.ENUM.isSet(it.accessFlags) && it.type == ZAXOR_LOG_PATCH }
        .map { it.name }.toSet()
    val enumStrings = enumClass.methods.filter { it.name == "<clinit>" }
        .flatMap { it.implementation?.instructions ?: emptyList() }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
        .toSet()
    val ids = registry.applied.keys + registry.touched.values.flatten() + registry.hits.values.flatMap { it.second }
    ids.distinct().forEach { id ->
        check(enumConstantName(id) in constants && id in enumStrings) {
            "Bug log: patch id \"$id\" has no constant ${enumConstantName(id)}(\"$id\") in $ZAXOR_LOG_PATCH. " +
                "Add it to the extension enum buglog/Patch (and a breadcrumb method to buglog/Hits)."
        }
    }

    val hitsClass = classDefBy(ZAXOR_LOG_HITS)
    registry.hits.values.forEach { (method, patchIds) ->
        method.rebindScratchLabels()
        // Reverse so the breadcrumbs end up in registration order at the top of the method.
        patchIds.toList().asReversed().forEach { id ->
            val name = hitMethodName(id)
            check(hitsClass.methods.any {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == "V" &&
                    AccessFlags.STATIC.isSet(it.accessFlags)
            }) { "Bug log: $ZAXOR_LOG_HITS has no static $name()V breadcrumb for patch id \"$id\"" }
            method.addInstruction(0, "invoke-static {}, $ZAXOR_LOG_HITS->$name()V")
        }
    }

    val hooked = registry.hits.values.flatMap { it.second }.toSet() + registry.selfReportedHooks
    val manifest = registry.applied.entries.joinToString("\n") { (id, options) ->
        buildString {
            append(id).append(if (id in hooked) " [hook]" else " [no-hook]")
            if (options.isNotEmpty()) append(' ').append(options.entries.joinToString(", ") { "${it.key}=${it.value}" })
        }
    }
    bakeStringStub(ZAXOR_LOG, "appliedPatches", manifest)
    bakeStringStub("Lapp/zaxor/extension/zalo/settings/Wave901;", "applied", registry.applied.keys.joinToString(","))

    val touched = registry.touched.entries.flatMap { (descriptor, patchIds) -> patchIds.map { "$descriptor=$it" } }
    bakeStringStub(ZAXOR_LOG, "touchedMethods", touched.joinToString("\n"))
}
