package app.aqua.patches.messenger

// Smali descriptors of the Messenger extension classes (package app.aqua.extension.messenger).
private const val EXTENSION = "Lapp/aqua/extension/messenger"

internal const val MESSENGER_ENV = "$EXTENSION/shared/MessengerEnv;"
internal const val MESSENGER_SETTINGS = "$EXTENSION/settings/MessengerSettings;"
internal const val MESSENGER_PRIVACY = "$EXTENSION/privacy/MessengerPrivacy;"
internal const val MESSENGER_KEEP_UNSENT = "$EXTENSION/privacy/MessengerKeepUnsent;"
internal const val MESSENGER_SCREENSHOTS = "$EXTENSION/privacy/MessengerScreenshots;"
internal const val MESSENGER_CLEAN_UI = "$EXTENSION/ui/MessengerCleanUi;"
internal const val MESSENGER_LIQUID_GLASS = "$EXTENSION/ui/MessengerLiquidGlassNavBar;"
internal const val MESSENGER_CHAT_PREVIEW = "$EXTENSION/chat/MessengerChatPreview;"
internal const val MESSENGER_CALL_CONFIRM = "$EXTENSION/chat/MessengerCallConfirm;"
internal const val MESSENGER_EXTERNAL_BROWSER = "$EXTENSION/browser/MessengerExternalBrowser;"
internal const val MESSENGER_UPDATE_CHECKER = "$EXTENSION/update/MessengerPatchUpdateChecker;"
