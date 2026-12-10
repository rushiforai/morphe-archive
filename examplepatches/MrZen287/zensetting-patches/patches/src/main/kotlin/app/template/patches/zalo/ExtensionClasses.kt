package app.template.patches.zalo

// Smali descriptors of the extension classes (extensions/extension, package app.template.extension.zalo).
// Keep these in sync when an extension class moves.
private const val EXTENSION = "Lapp/template/extension/zalo"

internal const val ZEN_SETTINGS = "$EXTENSION/settings/ZenSettings;"
internal const val CHAT_OPTIONS = "$EXTENSION/chat/ChatOptions;"
internal const val CHAT_HEAD_ACTION = "$EXTENSION/chat/ChatHeadAction;"
internal const val MARK_AS_READ = "$EXTENSION/chat/MarkAsRead;"
internal const val NOTIFICATION_MARK_AS_READ = "$EXTENSION/chat/NotificationMarkAsRead;"
internal const val ONLINE_STATUS = "$EXTENSION/chat/OnlineStatus;"
internal const val RECALLED_MESSAGES = "$EXTENSION/chat/RecalledMessages;"
internal const val EXTERNAL_LINKS = "$EXTENSION/chat/ExternalLinks;"
internal const val RICH_TEXT_SEND = "$EXTENSION/chat/richtext/RichTextSend;"
internal const val RICH_TEXT_CONFIG = "$EXTENSION/chat/richtext/RichTextConfig;"
internal const val RICH_TEXT_TOOLBAR = "$EXTENSION/chat/richtext/RichTextToolbar;"
internal const val RICH_TEXT_CLIPBOARD = "$EXTENSION/chat/richtext/RichTextClipboard;"
internal const val MESSAGES_TAB = "$EXTENSION/messages/MessagesTab;"
internal const val OFFICIAL_ACCOUNTS = "$EXTENSION/messages/OfficialAccounts;"
internal const val FEED_ADS = "$EXTENSION/feed/FeedAds;"
internal const val DISCOVERY_TAB = "$EXTENSION/navigation/DiscoveryTab;"
internal const val ZEN_NAVIGATION_BAR = "$EXTENSION/navigation/ZenNavigationBar;"
internal const val LIQUID_GLASS_NAV = "$EXTENSION/navigation/LiquidGlassNav;"
internal const val CUSTOM_FONT = "$EXTENSION/appearance/CustomFont;"
internal const val AMOLED_THEME = "$EXTENSION/appearance/AmoledTheme;"
internal const val CUSTOM_ICON = "$EXTENSION/appearance/CustomIcon;"
internal const val CUSTOM_SOUNDS = "$EXTENSION/sound/CustomSounds;"
internal const val CALL_RECORDER = "$EXTENSION/call/CallRecorder;"
internal const val CALL_RECORDING_UI = "$EXTENSION/call/CallRecordingUi;"
// [Antigravity 2026-12-06] Group call recorder & message input lines extension classes
internal const val GROUP_CALL_RECORDER = "$EXTENSION/call/GroupCallRecorder;"
internal const val MESSAGE_INPUT_LINES = "$EXTENSION/chat/MessageInputLines;"
internal const val SAVE_MEDIA = "$EXTENSION/media/SaveMedia;"
internal const val ZALO_VIDEO_SAVE = "$EXTENSION/media/ZaloVideoSave;"
internal const val POST_VIDEO_SAVE = "$EXTENSION/media/PostVideoSave;"
internal const val LOCAL_QUICK_MESSAGES = "$EXTENSION/quickmessage/LocalQuickMessages;"
internal const val MICROG_SUPPORT = "$EXTENSION/backup/ZaloMicroGSupport;"
internal const val DRIVE_TOKEN_RECOVERY = "$EXTENSION/backup/DriveTokenRecovery;"
internal const val MAPS_MICROG = "$EXTENSION/backup/MapsMicroG;"
internal const val MAPS_LOCATION_SOURCE = "$EXTENSION/backup/MapsLocationSource;"
internal const val ZEN_LOG = "$EXTENSION/buglog/ZenLog;"
internal const val ZEN_LOG_HITS = "$EXTENSION/buglog/Hits;"
internal const val ZEN_LOG_PATCH = "$EXTENSION/buglog/Patch;"

/** Descriptor prefix of every extension class; methods under it are Zen code, not Zalo code. */
internal const val EXTENSION_DESCRIPTOR_PREFIX = "$EXTENSION/"

/** Class name (not descriptor) used where Android needs a component name, e.g. the manifest. */
internal const val SOUND_PROVIDER_CLASS = "app.template.extension.zalo.sound.SoundProvider"

internal const val MUTE_MENTION_ALL = "$EXTENSION/chat/MuteMentionAll;"
internal const val NOTIFICATION_COOLDOWN = "$EXTENSION/messages/NotificationCooldown;"
internal const val VIDEO_ADS = "$EXTENSION/video/VideoAds;"
// [Antigravity 2026-12-06] Ported from kazexor-patches
internal const val CHAT_QUICK_RENAME = "$EXTENSION/chat/ChatQuickRename;"
internal const val ZEN_EXTRAS = "$EXTENSION/extras/ZenExtras;"
