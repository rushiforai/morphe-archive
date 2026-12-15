#!/usr/bin/env python3
"""
Porting & verification assistant for upgrading Bettercord to a new Discord Android release.

Usage:
    python3 scripts/hbc/port_check.py [work/new/assets/index.android.bundle]
    python3 scripts/hbc/port_check.py --map      # rewrite module-map.md from BOOTSTRAP_MODULES

Prints:
1. HbcPrelude.kt & HbcPrivacy.kt bundle constants (ORIGINAL_SHA256, FUNCTION_COUNT, GLOBAL_OFFSET,
   GLOBAL_SIZE, GLOBAL_SHA256, JOIN_ID, EVAL_ID, PROMISE_ID, RESOLVE_ID).
2. Resolution status of all Metro modules hooked or demand-loaded by bootstrap.js (by source path
   and exported identifiers).
3. Resolution status and auto-located candidates for every HbcPrivacy function.
4. Metro module IDs used in bootstrap.js that BOOTSTRAP_MODULES doesn't check yet.

Exits 1 when anything needs attention, so it can gate a port.
"""
import sys, os, hashlib, struct
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hbc import Bundle, CLOSURES
from privacy_targets import G

BOOTSTRAP_MODULES = [
    (16066, 'components_native/AppContainer.tsx', ['default'], 'AppContainer (Remove anything)'),
    (13680, 'design/components/Tabs/native/TabItem.native.tsx', ['TabItem'], 'TabItem (Remove anything)'),
    (17361, 'design/components/Icon/native/redesign/generated/LettersIcon.tsx', ['LettersIcon'], 'LettersIcon'),
    (11971, 'design/components/Icon/native/redesign/generated/ArrowLargeUpIcon.tsx', ['ArrowLargeUpIcon'], 'ArrowLargeUpIcon'),
    (11488, 'design/components/Icon/native/redesign/generated/ArrowSmallRightIcon.tsx', ['ArrowSmallRightIcon'], 'ArrowSmallRightIcon'),
    (10307, 'modules/device/native/WakeLock.tsx', ['requestLock', 'releaseLock'], 'WakeLock (Keep screen awake)'),
    ( 7709, 'utils/ApplicationAssetUtils.tsx', ['getAssetIds', 'fetchAssetIds'], 'ApplicationAssetUtils (Custom RPC)'),
    (   17, None, ['AccessibilityInfo', 'Alert', 'AppRegistry', 'Pressable'], 'React Native'),
    (   10, '../discord_common/js/packages/app-start-performance/AppStartPerformance.tsx', ['default'], 'AppStartPerformance (Startup & memory profiler)'),
    (   19, None, ['exports'], 'React'),
    (   81, None, ['pickScale', 'setCustomSourceTransformer', 'addCustomSourceTransformer', 'default'], 'resolveAssetSource (Icon packs)'),
    (   84, None, ['registerAsset', 'getAssetByID'], 'AssetRegistry (Icon packs)'),
    (  120, None, ['enableIntersectionObserverByDefault', 'enableMutationObserverByDefault'], 'RN Environment setup'),
    (  328, None, ['displayName', 'getSize', 'prefetch', 'resolveAssetSource', 'default'], 'RN.Image (Icon packs)'),
    (  414, None, ['Pressable', 'android_disableSound'], 'Chat Picker Pressable'),
    (  510, '../discord_common/js/packages/storage/Storage.tsx', ['Storage'], 'Storage (hasLoaded gate for Account switcher)'),
    (  572, None, ['default', 'DispatchBand', 'STORAGE_KEY_LOG_DISPATCHES'], 'Flux Dispatcher instance (578 is only the class)'),
    (  575, '../discord_common/js/packages/tokens/native.tsx', ['default', 'Theme', 'RawColor'], 'Theme tokens'),
    (  577, '../discord_common/js/packages/tokens/colors/generated/native/generated-definitions.tsx', ['_private', 'SemanticColors'], 'SemanticColors'),
    (  578, '../discord_common/js/packages/tokens/colors/generated/native/experiment-definitions.tsx', ['_private', 'SemanticColorExperiments'], 'SemanticColorExperiments (Custom themes: experiment overrides win over SemanticColors)'),
    (  579, '../discord_common/js/packages/tokens/colors/generated/raw-color-definitions.tsx', ['_private', 'RawColors'], 'RawColors'),
    ( 1071, None, ['A11Y_RUNTIME_VIOLATION', 'ACCOUNT_SCHEDULED_FOR_DELETION', 'MessageTypesSets', 'Endpoints'], 'Discord Constants'),
    ( 1082, '../discord_common/js/shared/Constants.tsx', ['PRIMARY_NORMAL', 'PRIMARY_NORMAL_ITALIC', 'PRIMARY_MEDIUM'], 'Permissions constant'),
    ( 1097, '../discord_common/js/shared/lib/TokenManager.tsx', ['init', 'getAnalyticsToken', 'getToken'], 'TokenManager'),
    ( 1098, 'modules/routing/router_utils.tsx', ['shouldNavigate', 'transitionTo', 'transitionToGuild'], 'NavigationUtils'),
    ( 1112, 'intl/index.native.tsx', ['intl', 'getSystemLocale', 'getAvailableLocales'], 'Intl / Locale strings'),
    ( 1148, '../discord_common/js/packages/rtn-codegen/js/NativeFileModule.tsx', ['default'], 'NativeFileModule'),
    ( 1190, 'design/void/Button/native/Button.tsx', ['ButtonColors'], 'ButtonColors (red confirm on risky features)'),
    ( 1192, 'modules/user_settings/ThemeStore.tsx', ['default', 'UNSET', 'SET'], 'ThemeStore'),
    ( 1252, None, ['murmur', 'noConflict'], 'MurmurHashV3'),
    ( 1286, '../discord_common/js/packages/http-utils/HTTPUtils.tsx', ['INVALID_FORM_BODY_ERROR_CODE', 'convertSkemaError', 'stringifyErrors', 'HTTP'], 'HTTPUtils'),
    ( 1350, '../discord_common/js/packages/analytics-utils/getSuperProperties.tsx', ['browser_user_agent', 'os_build_revision', 'getSuperProperties'], 'SuperProperties'),
    ( 1404, 'modules/user/UserStoreUtils.tsx', ['isStaffEnv', 'isStaffEnvRawData', 'getEnv'], 'UserStoreUtils.isStaffEnv (Unlock Discord experiments)'),
    ( 1388, 'stores/UserStore.tsx', ['default', 'users', 'ASSISTANT_WUMPUS_VOICE_USER'], 'UserStore'),
    ( 1414, 'utils/AvatarUtils.tsx', ['default'], 'AvatarUtils'),
    ( 1502, 'design/components/Navigator/native/useNavigation.native.tsx', ['useNavigation', 'useNativeStackNavigation', 'useStackNavigation'], 'useStackNavigation'),
    ( 2120, 'stores/native/AppStateStore.tsx', ['default'], 'AppStateStore'),
    ( 4950, 'stores/ChannelStore.tsx', ['Basic', 'Full', 'default'], 'ChannelStore'),
    ( 4972, 'stores/GuildStore.tsx', ['default'], 'GuildStore'),
    ( 5004, 'stores/SelectedChannelStore.tsx', ['default', 'findFirstVoiceChannelId', 'handleConnectionOpen'], 'SelectedChannelStore (Hidden channels never opens a locked channel by itself)'),
    ( 5007, 'stores/GuildRoleStore.tsx', ['default', 'getNumRoles'], 'GuildRoleStore'),
    ( 5013, 'stores/GuildMemberStore.tsx', ['GUILD', 'USER', 'default'], 'GuildMemberStore'),
    ( 2190, 'modules/user_settings/LocaleStore.tsx', ['default'], 'LocaleStore'),
    ( 5031, 'stores/GuildChannelStore.tsx', ['default', 'GUILD_SELECTABLE_CHANNELS_KEY', 'GUILD_VOCAL_CHANNELS_KEY'], 'GuildChannelsStore'),
    ( 5033, 'stores/PermissionStore.tsx', ['default'], 'PermissionStore'),
    ( 5034, 'modules/lurker_mode/LurkingStore.tsx', ['default'], 'LurkingStore'),
    ( 5040, 'modules/app_channels/AppChannelPermissions.tsx', ['APP_CHANNEL_MINIMUM_BOT_PERMISSIONS', 'SWAP_APP_CHANNEL_APPLICATION_PERMISSION_LIST', 'SWAP_APP_CHANNEL_APPLICATION_PERMISSIONS'], 'computePermissions'),
    ( 5043, 'stores/RelationshipStore.tsx', ['default'], 'RelationshipStore'),
    ( 5102, 'modules/a11y/AccessibilityStore.tsx', ['default'], 'AccessibilityStore (smoothAnimations)'),
    ( 2175, 'utils/PremiumUtils.tsx', ['BUNDLE', 'TIER_0', 'TIER_1'], 'PremiumUtils'),
    ( 2135, None, ['getVoiceEngine'], 'VoiceEngine (Mobile screenshare fix)'),
    ( 5038, 'utils/PermissionUtils.tsx', ['computePermissions'], 'PermissionUtils.computePermissions (Permissions viewer)'),
    ( 5909, 'stores/RTCConnectionStore.tsx', ['default'], 'RTCConnectionStore (Call timer & screenshare bgKeepAlive guard)'),
    ( 6881, 'modules/go_live/utils/StreamPermissionUtils.tsx', ['canStreamInChannel'], 'StreamPermissionUtils (Mobile screenshare)'),
    ( 7870, 'utils/MaskedLinkUtils.tsx', ['handleClick'], 'LinkUtils.handleClick (Open Spotify links in app)'),
    (12274, None, ['canForwardMessage', 'useCanForwardMessage'], 'ForwardUtils (Forward anywhere)'),
    (12341, 'modules/now_playing/native/UserActivitySpotify.tsx', ['openUrl', 'canOpenSpotifyUrl'], 'SpotifyUtils (Open Spotify links in app)'),
    (10410, 'modules/video_calls/useHasVideoPermission.tsx', ['getVideoPermission'], 'useHasVideoPermission (Mobile screenshare)'),
    (10414, None, ['startStream', 'tryStartScreenShare'], 'useScreenshareUtils (Mobile screenshare fix)'),
    (14150, 'modules/media_engine/VideoGuardExperiment.tsx', ['VideoGuardExperiment'], 'VideoGuardExperiment (Unlock stream quality)'),
    (14419, 'modules/voice_calls/native/components/OngoingCallTimer.tsx', ['default'], 'OngoingCallTimer (Live voice call timer)'),
    (18287, None, ['canSetVoiceChannelStatus'], 'VoiceChannelStatusPermissions (Voice channel status editor)'),
    ( 5783, 'modules/toast/native/ToastActionCreators.tsx', ['default'], 'ToastActionCreators'),
    ( 5787, 'design/components/Icon/native/BaseIconImage.tsx', ['BaseIconImage'], 'BaseIconImage (Icon packs)'),
    ( 5118, '../discord_common/js/packages/design/components/ThemeContextProvider/ThemeContext.tsx', ['createThemedContext', 'useThemeContext', 'FALLBACK_THEME_CONTEXT_VALUE'], 'ThemeContext'),
    ( 5119, '../discord_common/js/packages/design/components/ThemeContextProvider/ThemeContextProvider.tsx', ['ThemeContextProvider'], 'ThemeContextProvider (Custom themes re-keys the server list and DMs too)'),
    ( 5125, 'modules/client_themes/ClientThemesBackgroundStore.tsx', ['default'], 'ClientThemesBackgroundStore (Unlock Nitro themes)'),
    ( 5277, 'modules/main_tabs_v2/helpers/NavigationRouteUtils.native.tsx', ['navigateToChannel', 'navigateToRootTab', 'pushModal', 'popModal'], 'ModalAPI'),
    ( 5278, 'modules/main_tabs_v2/RootNavigationRef.native.tsx', ['getRootNavigationRef'], 'RootNavigationRef'),
    ( 5722, 'stores/GuildMemberCountStore.tsx', ['default', 'getMemberCount', 'getOnlineCount'], 'GuildMemberCountStore'),
    ( 7363, 'modules/auth/native/components/Login.tsx', ['default', 'LinkButton'], 'Login: Add account screen (Account switcher)'),
    ( 7583, 'design/components/Icon/native/redesign/generated/CircleCheckIcon.tsx', ['CircleCheckIcon'], 'CircleCheckIcon'),
    ( 7342, 'design/components/Icon/native/redesign/generated/CircleXIcon.tsx', ['CircleXIcon'], 'CircleXIcon'),
    ( 5805, 'design/components/Icon/native/redesign/generated/CircleInformationIcon.tsx', ['CircleInformationIcon'], 'CircleInformationIcon'),
    ( 7494, 'design/components/Icon/native/redesign/generated/EnvelopeIcon.tsx', ['EnvelopeIcon'], 'EnvelopeIcon'),
    ( 5786, 'design/components/Icon/native/redesign/generated/FriendsIcon.tsx', ['FriendsIcon'], 'FriendsIcon'),
    ( 5791, 'design/components/Icon/native/redesign/generated/UserPlusIcon.tsx', ['UserPlusIcon'], 'UserPlusIcon'),
    (14974, 'design/components/Icon/native/redesign/generated/NewUserIcon.tsx', ['NewUserIcon'], 'NewUserIcon (Create a new account)'),
    ( 5797, 'design/components/Icon/native/redesign/generated/LinkIcon.tsx', ['LinkIcon'], 'LinkIcon'),
    ( 5799, 'design/components/Icon/native/redesign/generated/SendMessageIcon.tsx', ['SendMessageIcon'], 'SendMessageIcon (preview message bar)'),
    ( 5801, 'design/components/Icon/native/redesign/generated/CopyIcon.tsx', ['CopyIcon'], 'CopyIcon'),
    ( 5803, 'design/components/Icon/native/redesign/generated/DownloadIcon.tsx', ['DownloadIcon'], 'DownloadIcon'),
    ( 5808, 'design/components/Icon/native/redesign/generated/TrashIcon.tsx', ['TrashIcon'], 'TrashIcon'),
    ( 5315, 'modules/action_sheet/native/ActionSheetActionCreators.tsx', ['default', 'ACTION_SHEET_HEIGHT_HALF', 'ACTION_SHEET_HEIGHT_EXPANDED'], 'ActionSheetActionCreators'),
    ( 5317, 'modules/haptics/HapticUtils.native.tsx', ['HapticFeedbackTypes', 'triggerHapticFeedback'], 'HapticUtils'),
    ( 5318, 'modules/haptics/HapticFeedbackTypes.tsx', ['IMPACT_LIGHT', 'IMPACT_MEDIUM', 'SELECTION', 'default'], 'HapticFeedbackTypes'),
    ( 6210, 'design/void/Pressables/native/Pressables.tsx', ['PressableOpacity'], 'PressableOpacity (translate bar, #82)'),
    ( 5692, 'design/components/Text/native/Text.tsx', ['TextStyleSheet', 'Text', 'Heading'], 'Design Text'),
    ( 5101, 'design/components/Styles/native/createStyles.tsx', ['experimental_createToken', 'createStyles', 'createLegacyClassComponentStyles'], 'createStyles'),
    ( 6990, 'stores/ReadStateStore.tsx', ['IS_GUILD_CHANNEL', 'IS_THREAD', 'IS_MENTION_LOW_IMPORTANCE'], 'ReadStateStore'),
    ( 5911, 'stores/SessionsStore.tsx', ['default'], 'SessionsStore'),
    ( 6072, 'stores/PresenceStore.tsx', ['default', 'sortActivity'], 'PresenceStore'),
    ( 5717, 'modules/channel/useChannelName.tsx', ['default', 'computeDefaultGroupDmNameFromUserIds', 'computeDefaultGroupDmName'], 'ChannelNameUtils'),
    ( 6226, 'modules/read_states/ReadStateConstants.tsx', ['CHANNEL', 'GUILD_EVENT', 'NOTIFICATION_CENTER'], 'ReadStateTypes'),
    ( 6449, 'stores/MessageStore.tsx', ['default'], 'MessageStore'),
    ( 6833, 'modules/messages/isMessageMentioned.tsx', ['isRawMessageMentioned', 'isMentioned', 'mention_roles'], 'isMessageMentioned (Message highlights: role mentions)'),
    ( 6451, 'modules/messages/MessageRecordUtils.tsx', ['createMessageRecord', 'updateServerMessage', 'updateMessageRecord'], 'MessageRecordUtils'),
    ( 6173, 'design/components/Stack/native/Stack.native.tsx', ['Stack'], 'Stack'),
    ( 5699, 'design/components/Button/native/Button.native.tsx', ['Button'], 'Button'),
    ( 6222, 'stores/SortedGuildStore.tsx', ['default', 'GuildsNodeType', 'insertUnsortedGuilds'], 'SortedGuildStore'),
    ( 6936, '../discord_common/js/shared/shared-constants/AdCreativeType.tsx', ['INVALID', 'QUEST', 'QUEST_HOME_HERO'], 'AdCreativeType'),
    ( 6941, 'modules/emojis/EmojiStore.tsx', ['Unloaded', 'Loading', 'Loaded'], 'EmojiStore'),
    ( 6942, 'modules/emojis/RawGuildEmojiStore.tsx', ['default', 'getGuildEmojis'], 'RawGuildEmojiStore'),
    ( 6985, 'modules/stickers/StickersStore.tsx', ['Unloaded', 'Loaded', 'default'], 'StickersStore'),
    ( 6986, 'modules/stickers/GuildStickersStore.tsx', ['default', 'getStickersByGuildId'], 'GuildStickersStore'),
    ( 7049, 'actions/GuildActionCreators.tsx', ['default', 'requestMembersById', 'deleteGuild', 'joinGuild', 'transitionToGuildSync'], 'GuildActionCreators (Preview servers without joining: joinGuild lurker)'),
    ( 1495, 'utils/native/ImageUtils.tsx', ['default', 'getMobileOptimizedSrc', 'getSrcWithWidthAndHeight'], 'ImageUtils (Load full-quality images)'),
    ( 8868, 'modules/media_viewer/native/MediaSourceUtil.tsx', ['extractMediaFromAttachment', 'extractMediaFromEmbed', 'extractMediaFromMessageComponents', 'extractMediaSourcesFromMessage', 'extractMediaSourcesFromEmbed', 'extractMediaSourcesFromComponent'], 'MediaSourceUtil (Load full-quality images)'),
    (15914, 'modules/notifications/native/NotificationTokenManager.tsx', ['default'], 'NotificationTokenManager'),
    (16624, 'design/components/Icon/native/redesign/generated/FullscreenEnterIcon.tsx', ['FullscreenEnterIcon'], 'FullscreenEnterIcon (Load full-quality images)'),
    ( 7908, 'actions/RelationshipActionCreators.tsx', ['default', 'removeFriend', 'removeRelationship'], 'RelationshipActionCreators (Alert when you\'re removed)'),
    ( 8632, 'modules/guild_settings/GuildSettingsActionCreators.tsx', ['default', 'leaveGuild', 'deleteGuild'], 'GuildSettingsActionCreators (Alert when you\'re removed)'),
    ( 8633, 'modules/guild_settings/GuildSettingsStore.tsx', ['default', 'EMPTY_METADATA'], 'GuildSettingsStore (Edit servers locally: imports the real GuildStore)'),
    (19985, 'modules/guild_settings/native/GuildSettingsModalLanding.tsx', ['default'], 'GuildSettingsModalLanding (Edit servers locally: imports the real GuildStore)'),
    ( 6224, 'stores/GuildAvailabilityStore.tsx', ['default', 'isUnavailable'], 'GuildAvailabilityStore (Alert when you\'re removed)'),
    ( 6105, 'actions/native/AlertActionCreators.tsx', ['default'], 'AlertActionCreators'),
    ( 7138, 'modules/markup/MarkupChannelMentionRule.tsx', ['default', 'getChannel', 'parseChannel'], 'MarkupChannelMentionRule'),
    ( 8000, 'design/components/Icon/native/redesign/generated/WarningIcon.tsx', ['WarningIcon'], 'WarningIcon (Risky chip)'),
    ( 7195, 'design/components/Icon/native/redesign/generated/ChatIcon.tsx', ['ChatIcon'], 'ChatIcon'),
    ( 7197, 'design/components/Icon/native/redesign/generated/ThreadIcon.tsx', ['ThreadIcon'], 'ThreadIcon (preview channel header)'),
    ( 7202, 'design/components/Icon/native/redesign/generated/TextLockIcon.tsx', ['TextLockIcon'], 'TextLockIcon'),
    ( 7204, 'design/components/Icon/native/redesign/generated/TextIcon.tsx', ['TextIcon'], 'TextIcon'),
    ( 7211, 'design/components/Icon/native/redesign/generated/ImageIcon.tsx', ['ImageIcon'], 'ImageIcon'),
    ( 7213, 'design/components/Icon/native/redesign/generated/GroupIcon.tsx', ['GroupIcon'], 'GroupIcon'),
    ( 7214, 'design/components/Icon/native/redesign/generated/AtIcon.tsx', ['AtIcon'], 'AtIcon'),
    ( 7219, 'design/components/Icon/native/redesign/generated/LockIcon.tsx', ['LockIcon'], 'LockIcon'),
    ( 7230, 'design/components/Icon/native/redesign/generated/AppsIcon.tsx', ['AppsIcon'], 'AppsIcon'),
    ( 7060, 'design/components/Icon/native/redesign/generated/ClipboardListIcon.tsx', ['ClipboardListIcon'], 'ClipboardListIcon'),
    ( 7239, 'design/components/TableRow/native/TableCheckboxRow.native.tsx', ['TableCheckboxRow'], 'TableCheckboxRow'),
    ( 6202, 'design/components/TableRow/native/TableRow.native.tsx', ['Icon', 'Arrow', 'TrailingText'], 'TableRow'),
    ( 6203, 'design/components/Card/native/Card.native.tsx', ['Card', 'InternalCard'], 'Card'),
    ( 6213, 'design/components/TableRow/native/TableRowIcon.native.tsx', ['TableRowIcon'], 'TableRowIcon'),
    ( 7253, 'design/components/Icon/native/redesign/generated/ArrowLargeLeftIcon.tsx', ['ArrowLargeLeftIcon'], 'ArrowLargeLeftIcon (preview channel header)'),
    ( 7305, 'design/components/Icon/native/redesign/generated/XSmallIcon.tsx', ['XSmallIcon'], 'XSmallIcon'),
    ( 7311, 'design/components/TableRow/native/TableRadioRow.native.tsx', ['TableRadioRow'], 'TableRadioRow'),
    ( 7309, 'design/components/TableRow/native/TableRadioGroup.native.tsx', ['TableRadioGroupContext', 'TableRadioGroup'], 'TableRadioGroup'),
    ( 6198, 'design/components/TableRow/native/TableRowGroup.native.tsx', ['TableRowGroupTitle', 'TableRowGroup'], 'TableRowGroup'),
    ( 5333, None, ['BottomSheetScrollView', 'BottomSheetFlatList', 'BottomSheetModal'], '@gorhom/bottom-sheet (Server info sheet scrolling)'),
    ( 5361, None, ['LegacyScrollView', 'LegacyFlatList', 'LegacyTextInput'], 'react-native-gesture-handler GestureComponents (View raw data sideways scrolling)'),
    ( 7332, 'design/components/TextInput/native/TextInput.native.tsx', ['TextInput'], 'TextInput'),
    ( 7636, 'stores/views/PrivateChannelSortStore.tsx', ['default'], 'PrivateChannelSortStore (Read all, more than 20 unread DMs)'),
    ( 7380, 'design/components/Icon/native/redesign/generated/KeyIcon.tsx', ['KeyIcon'], 'KeyIcon'),
    ( 7382, 'design/components/Icon/native/redesign/generated/MobilePhoneIcon.tsx', ['MobilePhoneIcon'], 'MobilePhoneIcon'),
    ( 7346, 'design/components/Icon/native/redesign/generated/EyeSlashIcon.tsx', ['EyeSlashIcon'], 'EyeSlashIcon'),
    ( 7348, 'design/components/Icon/native/redesign/generated/EyeIcon.tsx', ['EyeIcon'], 'EyeIcon'),
    ( 7464, 'design/components/Search/native/SearchBar.native.tsx', ['SearchBar'], 'SearchBar'),
    ( 7465, 'design/components/Icon/native/redesign/generated/MagnifyingGlassIcon.tsx', ['MagnifyingGlassIcon'], 'MagnifyingGlassIcon'),
    ( 7525, 'actions/ReadStateActionCreators.tsx', ['ack', 'ackCategory', 'ackChannel'], 'ReadStateActionCreators'),
    ( 7546, 'modules/emojis/native/Emoji.tsx', ['default'], 'Emoji'),
    ( 7549, 'design/components/Icon/native/redesign/generated/CheckmarkSmallIcon.tsx', ['CheckmarkSmallIcon'], 'CheckmarkSmallIcon'),
    ( 7565, 'design/components/Sheet/native/BottomSheetTitleHeader.native.tsx', ['BottomSheetTitleHeader'], 'BottomSheetTitleHeader'),
    ( 7599, None, ['Clipboard', 'Platform', 'addListener'], 'Clipboard'),
    ( 7601, 'modules/action_sheet/native/showSimpleActionSheet.tsx', ['showSimpleActionSheet'], 'SimpleActionSheet'),
    ( 7605, 'design/components/Sheet/native/ActionSheetCloseButton.native.tsx', ['ActionSheetCloseButton'], 'ActionSheetCloseButton'),
    ( 7607, 'design/components/TableRow/native/TableSwitchRow.native.tsx', ['TableSwitchRow'], 'TableSwitchRow'),
    ( 7608, 'design/components/Forms/native/FormSwitch.native.tsx', ['FormSwitch'], 'FormSwitch'),
    ( 7604, 'design/components/Sheet/native/ActionSheet.native.tsx', ['ActionSheet'], 'ActionSheet'),
    ( 7616, 'design/components/Icon/native/redesign/generated/ChevronSmallRightIcon.tsx', ['ChevronSmallRightIcon'], 'ChevronSmallRightIcon'),
    (12153, 'actions/GuildSubscriptionsActionCreators.tsx', ['subscribeGuild'], 'GuildSubscriptionsActionCreators'),
    ( 10892, 'modules/stickers/StickerSendability.tsx', ['SENDABLE', 'SENDABLE_WITH_PREMIUM', 'NONSENDABLE'], 'StickerUtils'),
    (10514, 'design/components/Icon/native/redesign/generated/SettingsIcon.tsx', ['SettingsIcon'], 'SettingsIcon'),
    ( 8167, 'modules/user_settings/core/native/openUserSettings.tsx', ['openUserSettings'], 'UserSettingsActionCreators'),
    ( 8303, 'actions/MessageActionCreators.tsx', ['default'], 'MessageActionCreators'),
    ( 8508, 'utils/native/PrivateChannelCallUtils.tsx', ['openGuildVoiceModal', 'navigateToVoiceChannel', 'openChannelCallModal'], 'PrivateChannelCallUtils (Hidden channels asks before a locked voice channel opens)'),
    (8971, 'modules/icymi/ICYMIStore.tsx', ['ICYMIStore'], 'ICYMIStore (Hidden channels keeps its real VIEW_CHANNEL answers)'),
    (15268, 'modules/guilds_bar/GuildMediaStateStore.tsx', ['GuildMediaStateStore'], 'GuildMediaStateStore (Hidden channels keeps its real VIEW_CHANNEL answers)'),
    (17862, 'modules/main_tabs_v2/native/shared_components/happening_now/useHappeningNowData.tsx', ['HappeningNowItem', 'MemberListRowTypes'], 'useHappeningNowData (Hidden channels keeps its real VIEW_CHANNEL answers)'),
    ( 5833, 'modules/guild_scheduled_events/GuildScheduledEventStore.tsx', ['default', 'getGuildScheduledEventsForGuild'], 'GuildScheduledEventStore'),
    ( 8345, 'modules/guild_sidebar/ChannelListState.tsx', ['CannotShow', 'DoNotShow', 'WouldShowIfUncollapsed'], 'useGuildChannelsList'),
    ( 7034, 'stores/GuildReadStateStore.tsx', ['default'], 'GuildReadStateStore'),
    ( 8403, 'modules/messages/MessageParser.tsx', ['default', 'parseAndRebuild', 'createParserState'], 'MessageParser'),
    ( 8410, 'modules/chat/SlowmodeUtils.tsx', ['canBypassSlowmode', 'canBypassSlowmodeHelper', 'useCanBypassSlowmode'], 'SlowmodeUtils'),
    ( 8420, 'modules/quests/utils/QuestDataUtils.tsx', ['THIRTY_DAYS_MS', 'earnedDecisionIsValid', 'findQuestOrReplacement'], 'QuestDataUtils'),
    ( 7416, None, ['TransitionPresets', 'TransitionSpecs'], '@react-navigation/stack (smoothAnimations)'),
    ( 7429, None, ['DefaultTransition', 'ModalTransition'], '@react-navigation/stack TransitionPresets (smoothAnimations)'),
    ( 7954, None, ['WebView', 'WebViewTarget', 'getWebViewProxy'], 'RNCWebView (QuestWebRunner)'),
    ( 8433, 'modules/quests/QuestStore.tsx', ['default'], 'QuestStore'),
    ( 8423, 'modules/quests/utils/QuestServerUtils.tsx', ['isQuestWithKnownConfigVersion', 'questConfigFromServer', 'questUserStatusFromServer'], 'questUserStatusFromServer'),
    ( 8186, 'utils/UploadUtils.tsx', ['MAX_TOTAL_ATTACHMENT_SIZE', 'MAX_TOTAL_ATTACHMENT_SIZE_1GB', 'MAX_TOTAL_ATTACHMENT_SIZE_MB'], 'AttachmentUtils'),
    (14327, 'modules/main_tabs_v2/native/tabs/you/YouBannerDecorations.tsx', ['default'], 'YouBannerDecorations (Hide extra buttons: profile pill)'),
    ( 10415, 'modules/foreground_service/mobile/ForegroundServiceManager.android.tsx', ['default'], 'ForegroundServiceManager'),
    ( 8183, 'lib/uploader/CloudUpload.tsx', ['NOT_STARTED', 'STARTED', 'UPLOADING'], 'CloudUpload'),
    (10122, 'actions/UploadAttachmentActionCreators.tsx', ['default'], 'UploadAttachmentActionCreators (Built-in image editor)'),
    ( 8205, 'modules/media_uploads/native/VideoUploadUtils.tsx', ['calculateOptimalBitrate', 'calculateTargetDimensions', 'canSkipVideoTranscode'], 'VideoUploadUtils (Compress big files: video bitrate and size)'),
    ( 8206, 'modules/media_uploads/UploadLimits.tsx', ['FREE_UPLOAD_LIMIT_BYTES', 'getEffectiveUploadLimit'], 'UploadLimits (Compress big files)'),
    ( 8216, 'lib/uploader/UploadTargets.tsx', ['getUploadTarget'], 'UploadTargets (Compress big files: the limit for this chat)'),
    ( 10841, 'lib/uploader/native/getPreCompressionFileSize.tsx', ['getPreCompressionFileSize'], 'getPreCompressionFileSize (Compress big files: size gate)'),
    (12494, 'design/components/Icon/native/redesign/generated/FileUpIcon.tsx', ['FileUpIcon'], 'FileUpIcon (Compress big files)'),
    (10369, 'design/components/Icon/native/redesign/generated/MusicIcon.tsx', ['MusicIcon'], 'MusicIcon (Compress big files)'),
    ( 8215, 'lib/uploader/native/CloudUploaderUtils.tsx', ['default', 'prepareMessagePayload', 'getUploadPayload'], 'CloudUploaderUtils (Anonymous file names)'),
    ( 9080, 'design/components/Icon/native/redesign/generated/PhoneCallIcon.tsx', ['PhoneCallIcon'], 'PhoneCallIcon'),
    ( 9102, 'design/components/Icon/native/redesign/generated/PaperIcon.tsx', ['PaperIcon'], 'PaperIcon'),
    ( 9119, 'design/components/Icon/native/redesign/generated/ThumbsUpIcon.tsx', ['ThumbsUpIcon'], 'ThumbsUpIcon'),
    ( 7803, 'design/components/Icon/native/redesign/generated/MoreHorizontalIcon.tsx', ['MoreHorizontalIcon'], 'MoreHorizontalIcon (preview server header)'),
    ( 8282, 'modules/messages/native/renderer/RowGenerator.tsx', ['default'], 'RowGenerator'),
    ( 9608, 'modules/double_tap_to_react/native/DoubleTapToReactUtils.tsx', ['getFallbackDoubleTapDisambiguatedEmoji', 'reactionEmojiFromSettingsValue', 'disambiguatedEmojiFromSettingsValue'], 'DoubleTapToReactUtils'),
    ( 12273, 'modules/replies/canReplyToMessage.tsx', ['useCanReplyToMessage', 'canReplyToMessage'], 'canReplyToMessage'),
    ( 6191, 'modules/user_profile/native/showUserProfileActionSheet.tsx', ['default', 'showUserProfileActionSheet'], 'showUserProfileActionSheet'),
    ( 6192, 'actions/UserActionCreators.tsx', ['fetchCurrentUser', 'acceptAgreements', 'setFlag'], 'UserActionCreators'),
    ( 7856, 'design/components/Icon/native/redesign/generated/PlayIcon.tsx', ['PlayIcon'], 'PlayIcon (preview Watch button)'),
    (8915, 'design/components/Icon/native/redesign/generated/PauseIcon.tsx', ['PauseIcon'], 'PauseIcon (preview player)'),
    ( 12543, 'design/components/Icon/native/redesign/generated/LinkExternalSmallIcon.tsx', ['LinkExternalSmallIcon'], 'LinkExternalSmallIcon'),
    ( 9696, 'design/components/Icon/native/redesign/generated/NitroWheelIcon.tsx', ['NitroWheelIcon'], 'NitroWheelIcon'),
    (9763, 'design/components/Icon/native/redesign/generated/ReactionIcon.tsx', ['ReactionIcon'], 'ReactionIcon'),
    ( 11137, 'design/components/Icon/native/redesign/generated/TagIcon.tsx', ['TagIcon'], 'TagIcon'),
    ( 8605, 'design/components/Icon/native/redesign/generated/GlobeEarthIcon.tsx', ['GlobeEarthIcon'], 'GlobeEarthIcon'),
    (11150, 'design/components/Icon/native/redesign/generated/PollsIcon.tsx', ['PollsIcon'], 'PollsIcon (Hide extra buttons)'),
    (11154, 'modules/media_keyboard/native/components/MediaKeyboardBottomSheetActions.tsx', ['default'], 'MediaKeyboardBottomSheetActions (Hide extra buttons: attach menu)'),
    (13170, 'design/components/Icon/native/redesign/generated/ShopIcon.tsx', ['ShopIcon'], 'ShopIcon (Hide extra buttons)'),
    (14658, 'design/components/Icon/native/redesign/generated/QuoteIcon.tsx', ['QuoteIcon'], 'QuoteIcon'),
    ( 7788, 'modules/oauth2/native/OAuth2AuthorizeModal.tsx', ['default'], 'OAuth2AuthorizeModal'),
    ( 7814, 'design/components/Icon/native/redesign/generated/GameControllerIcon.tsx', ['GameControllerIcon'], 'GameControllerIcon'),
    (11505, 'design/components/Icon/native/redesign/generated/ServerIcon.tsx', ['ServerIcon'], 'ServerIcon'),
    (14144, 'design/components/Icon/native/redesign/generated/RefreshIcon.tsx', ['RefreshIcon'], 'RefreshIcon'),
    (18564, 'design/components/Icon/native/redesign/generated/ImagePlusIcon.tsx', ['ImagePlusIcon'], 'ImagePlusIcon'),
    (9699, 'modules/messages/useMessageMaxLength.tsx', ['default', 'getMaxMessageLength'], 'useMessageMaxLength'),
    (10829, 'modules/forums/native/composer/ForumComposer.tsx', ['default'], 'ForumComposer (Send long messages keeps the real limit)'),
    (9698, 'modules/scheduled_messages/native/ScheduledMessageEditContentModal.tsx', ['default'], 'ScheduledMessageEditContentModal (Send long messages keeps the real limit)'),
    (9717, 'modules/app_icons/native/AppIconConstants.tsx', ['getDefaultIcon', 'getOfficialAlternateIcons', 'getLimitedAlternateIcons'], 'AppIconConstants'),
    (9761, 'design/components/Icon/native/redesign/generated/UploadIcon.tsx', ['UploadIcon'], 'UploadIcon'),
    ( 8146, 'design/void/Form/native/index.tsx', ['Form', 'FormArrow', 'FormCheckbox'], 'Form'),
    (10138, 'design/components/Icon/native/redesign/generated/ShieldIcon.tsx', ['ShieldIcon'], 'ShieldIcon'),
    (14790, 'design/components/Icon/native/redesign/generated/ChatSmileIcon.tsx', ['ChatSmileIcon'], 'ChatSmileIcon'),
    (10337, 'lib/pushnotification/PushNotification.tsx', ['default'], 'PushNotification'),
    ( 7937, '../discord_common/js/packages/rtn-codegen/js/NativePermissionManagerModule.tsx', ['default'], 'NativePermissionManagerModule'),
    (9148, 'modules/chat_input/native/useChatBottomManagerUIStore.tsx', ['default', 'updateChatInputContainerHeight', 'updateShowingAutoComplete'], 'ChatInputHeightContext'),
    ( 8615, 'design/components/Icon/native/redesign/generated/ShieldUserIcon.tsx', ['ShieldUserIcon'], 'ShieldUserIcon'),
    (8656, 'design/components/Icon/native/redesign/generated/BellIcon.tsx', ['BellIcon'], 'BellIcon'),
    ( 8667, 'design/components/Icon/native/redesign/generated/CalendarIcon.tsx', ['CalendarIcon'], 'CalendarIcon'),
    (8706, 'modules/voice_panel/native/shared/FormComponents.tsx', ['VoicePanelFormSection', 'MemberRowItem'], 'VoiceChannelMembers'),
    (10373, 'design/components/Icon/native/redesign/generated/DoorExitIcon.tsx', ['DoorExitIcon'], 'DoorExitIcon'),
    (10402, 'design/components/Icon/native/redesign/generated/HandRequestSpeakIcon.tsx', ['HandRequestSpeakIcon'], 'HandRequestSpeakIcon (preview Try it button)'),
    (10437, 'design/components/Icon/native/redesign/generated/ImageSparkleIcon.tsx', ['ImageSparkleIcon'], 'ImageSparkleIcon (Icon packs)'),
    (9695, 'modules/premium/components/native/NitroUpsellButton.tsx', ['default'], 'NitroUpsellButton'),
    (10564, 'design/components/Icon/native/redesign/generated/MicrophoneIcon.tsx', ['MicrophoneIcon'], 'MicrophoneIcon (preview message bar)'),
    (10649, 'design/components/ThemeContextProvider/native/RootThemeContextProvider.native.tsx', ['RootThemeContextProvider', 'DisableCustomTheme'], 'RootThemeContextProvider (Custom themes re-keys its memoized context)'),
    (11868, 'modules/chat/native/ChatViewWrapper.tsx', ['default'], 'ChatViewWrapper'),
    (11565, 'design/components/Icon/native/redesign/generated/BellSlashIcon.tsx', ['BellSlashIcon'], 'BellSlashIcon'),
    (11804, 'design/components/Icon/native/redesign/generated/BellZIcon.tsx', ['BellZIcon'], 'BellZIcon (Banners in Do Not Disturb)'),
    ( 9607, 'modules/double_tap_to_react/native/DoubleTapReminderToast.tsx', ['maybeShowDoubleTapReminderToast'], 'DoubleTapReminderToast'),
    ( 5776, 'lib/openURL.tsx', ['default'], 'openURL (Clean tracking links)'),
    ( 5777, 'modules/links/native/handleURL.tsx', ['default'], 'handleURL (Clean tracking links)'),
    (7619, 'modules/premium/GuildCapUpsellHooks.tsx', ['useShouldShowInlineGuildCapUpsell'], 'GuildCapUpsellHooks (Hide Nitro and Shop upsells)'),
    ( 5286, 'utils/native/ChatInputUtils.tsx', ['createInputRefTracker', 'getBestActiveInputForChannelId', 'getBestActiveInput', 'getChatInputRef'], 'ChatInput ref tracker (live composer setText/getText)'),
    ( 8175, 'stores/DraftStore.tsx', ['DraftType', 'default'], 'DraftStore (Selective copy and quote)'),
    ( 8238, 'actions/DraftActionCreators.tsx', ['default'], 'DraftActionCreators (Selective copy and quote)'),
    (9652, 'modules/premium/roadblocks/native/utils/shouldOpenPremiumUpsellActionSheet.tsx', ['default'], 'shouldOpenPremiumUpsellActionSheet (Hide Nitro and Shop upsells)'),
    ( 9653, 'modules/premium/roadblocks/native/utils/openPremiumUpsellActionSheet.tsx', ['default', 'PREMIUM_UPSELL_ACTION_SHEET_KEY'], 'openPremiumUpsellActionSheet (Hide Nitro and Shop upsells)'),
    ( 9151, 'modules/messages/native/burst_reactions/SuperReactionUpsellActionSheet.tsx', ['default'], 'SuperReactionUpsellActionSheet (Hide Nitro and Shop upsells)'),
    (9795, 'modules/emoji_picker/native/components/EmojiPickerPremiumSearchUpsell.tsx', ['PremiumSearchUpsell'], 'EmojiPickerPremiumSearchUpsell (Hide Nitro and Shop upsells)'),
    (9796, 'modules/premium/roadblocks/native/views/PremiumExpressionPickerSearchUpsell.tsx', ['default', 'PREMIUM_EXPRESSION_PICKER_SEARCH_UPSELL_HEIGHT'], 'PremiumExpressionPickerSearchUpsell (Hide Nitro and Shop upsells)'),
    (9797, 'modules/premium/roadblocks/native/hooks/useShowNitroUpsellCallback.tsx', ['default'], 'useShowNitroUpsellCallback (Hide Nitro and Shop upsells)'),
    (9809, 'modules/premium/roadblocks/native/views/PremiumExpressionPickerFeatureUpsell.tsx', ['default'], 'PremiumExpressionPickerFeatureUpsell (Hide Nitro and Shop upsells)'),
    (11794, 'design/components/Icon/native/redesign/generated/BookmarkIcon.tsx', ['BookmarkIcon'], 'BookmarkIcon (Local message bookmarks)'),
    (15668, 'design/void/Avatar/native/Avatar.tsx', ['default', 'AvatarSizes', 'getStatusSize'], 'Avatar (Hide phone badge cutout mask)'),
    (11359, 'modules/collectibles/native/ExpressiveNitroUpsell.tsx', ['default'], 'ExpressiveNitroUpsell (Hide Nitro and Shop upsells)'),
    (19104, 'modules/group_dm/native/GroupDMNitroUpsellBanner.tsx', ['default'], 'GroupDMNitroUpsellBanner (Hide Nitro and Shop upsells)'),
    ( 5059, 'modules/messages/native/burst_reactions/BurstReactionEffectUtils.tsx', ['useBurstReactionAnimationSource'], 'BurstReactionEffectUtils (Reduce chat animations)'),
    ( 5684, 'modules/messages/native/burst_reactions/BurstReactionAnimation.tsx', ['default'], 'BurstReactionAnimation (Reduce chat animations)'),
    ( 5812, 'modules/links/native/BrowserManager.tsx', ['useBrowserManagerSupportsInAppBrowser'], 'BrowserManager (Always open links externally)'),
    ( 6906, 'modules/age_gate/NSFWContentGate.tsx', ['currentUserCanSeeNSFW', 'userCannotSeeNSFWContent'], 'NSFWContentGate (Bypass NSFW and spoiler gates)'),
    ( 6907, 'modules/spoiler_channels/SpoilerChannelUtils.tsx', ['shouldShowSpoilerGateForChannelId', 'useShouldShowSpoilerGateForChannelId'], 'SpoilerChannelUtils (Bypass NSFW and spoiler gates)'),
    ( 7002, 'modules/collectibles/avatar_decorations/useAvatarDecoration.tsx', ['useAvatarDecoration', 'getAvatarDecoration'], 'useAvatarDecoration (Hide profile cosmetics)'),
    (7629, 'modules/user_settings/content_and_social/useNSFWAllowed.tsx', ['useNSFWAllowed'], 'useNSFWAllowed (Bypass NSFW and spoiler gates)'),
    ( 8869, 'modules/explicit_media_redaction/ObscuredMediaUtils.tsx', ['messageHasObscurableMedia'], 'ObscuredMediaUtils (Bypass NSFW and spoiler gates)'),
    ( 8637, 'modules/guild_tag/GuildTagUtils.tsx', ['useShouldDisplayGuildTag', 'shouldDisplayGuildTag'], 'GuildTagUtils (Hide profile cosmetics)'),
    ( 11443, 'modules/collectibles/nameplates/hooks/useNameplate.tsx', ['useNameplate'], 'useNameplate (Hide profile cosmetics)'),
    ( 9536, 'modules/collectibles/profile_effects/useProfileEffect.tsx', ['default'], 'useProfileEffect (Hide profile cosmetics)'),
    ( 9581, 'modules/collectibles/avatar_decorations/useAvatarDecorationIfNotExpired.tsx', ['default'], 'useAvatarDecorationIfNotExpired (Hide profile cosmetics)'),
    ( 8867, 'modules/media_viewer/native/useMediaItemHasSpoiler.tsx', ['useMediaItemHasSpoiler'], 'useMediaItemHasSpoiler (Bypass NSFW and spoiler gates)'),
    (8911, 'modules/messages/computeGlobalSpoilerDisplay.tsx', ['useShouldDisplaySpoilerObscurity'], 'computeGlobalSpoilerDisplay (Bypass NSFW and spoiler gates)'),
    (8780, 'modules/guild_tag/native/GuildTag.tsx', ['default'], 'GuildTag (Hide profile cosmetics)'),
    (13031, 'modules/chat/native/TypingIndicator.tsx', ['default'], 'TypingIndicator (Reduce chat animations)'),
    (13032, 'modules/custom_typing_indicator/CustomTypingIndicatorExperiment.tsx', ['useCustomTypingIndicatorConfig', 'getCustomTypingIndicatorConfig'], 'CustomTypingIndicatorExperiment (Reduce chat animations)'),
    (14152, 'modules/voice_calls/native/ConfirmStartCall.tsx', ['confirmStartCall'], 'ConfirmStartCall (Confirm before calling)'),
    ( 4929, 'modules/stickers/StickersConstants.tsx', ['ALWAYS_ANIMATE', 'ANIMATE_ON_INTERACTION'], 'StickersConstants (Freeze animated stickers)'),
    ( 6086, 'utils/StreamQualityUtils.tsx', ['isPremiumResolution', 'isPremiumFPS', 'isPremiumRequirement', 'getPremiumRequirement'], 'StreamQualityUtils (Unlock 1080p/60fps streaming)'),
    ( 7508, 'modules/guild_onboarding/doGuildOnboarding.native.tsx', ['openAndWaitForOnboarding', 'isOnboardingActiveForGuild'], 'doGuildOnboarding (Skip server onboarding)'),
    ( 8409, 'stores/SlowmodeStore.tsx', ['default'], 'SlowmodeStore (Bypass client slowmode lock)'),
    ( 12299, 'stores/MessageReactionsStore.tsx', ['default'], 'MessageReactionsStore (Detailed message reactors)'),
    ( 9149, 'modules/reactions/ReactionActionCreators.tsx', ['addReaction', 'getReactors'], 'ReactionActionCreators (Detailed message reactors)'),
    (11912, 'modules/relationships/native/BlockConfirmationActionSheet.tsx', ['default'], 'BlockConfirmationActionSheet (Skip block/ignore confirmation)'),
    (11913, 'modules/relationships/native/IgnoreConfirmationActionSheet.tsx', ['default'], 'IgnoreConfirmationActionSheet (Skip block/ignore confirmation)'),
    ( 12342, 'modules/spotify/SpotifyUtils.tsx', ['isSpotifyPremium', 'isSpotifyPlayable', 'ensureSpotifyPremium'], 'SpotifyUtils (Unlock Spotify free features)'),
    (12523, 'modules/chat/useTypingUsersIds.tsx', ['useTypingUserIds'], 'useTypingUserIds (Full typing usernames)'),
    (13280, 'modules/voice_messages/native/VoiceMessageUtils.tsx', ['endAudioRecording'], 'VoiceMessageUtils (Prevent voice note cancel)'),
    (17227, 'modules/user_settings/defs/native/DeveloperModeSetting.tsx', ['default'], 'DeveloperModeSetting (Enhanced Developer Mode)'),
    (9827, 'design/components/Icon/native/redesign/generated/StarIcon.tsx', ['StarIcon'], 'StarIcon'),
    (9857, 'design/components/Icon/native/redesign/generated/BackspaceIcon.tsx', ['BackspaceIcon'], 'BackspaceIcon'),
    (9954, 'modules/quests/QuestActionCreators.tsx', ['SUCCESS', 'UNKNOWN_ERROR', 'fetchCurrentQuests'], 'QuestActionCreators'),
    (9683, 'design/components/Icon/native/redesign/generated/PencilIcon.tsx', ['PencilIcon'], 'PencilIcon'),
    (10868, 'actions/GIFPickerActionCreators.tsx', ['trackSearchStart', 'trackSearchResultViewed', 'search'], 'GIFPickerActionCreators'),
    (10871, 'modules/gif_picker/native/GIFPickerUtils.tsx', ['GIF_HEADER_HEIGHT', 'useFavoriteGIFsMobile', 'GIF_PICKER_ITEM_ESIMTATED_HEIGHT'], 'useFavoriteGIFsMobile'),
    (11141, 'design/components/Icon/native/redesign/generated/IdIcon.tsx', ['IdIcon'], 'IdIcon'),
    (9677, 'design/components/Icon/native/redesign/generated/AttachmentIcon.tsx', ['AttachmentIcon'], 'AttachmentIcon'),
    (11416, 'modules/main_tabs_v2/native/shared_components/user_list/UserRow.tsx', ['CALL', 'MESSAGE', 'ACCEPT'], 'UserRow'),
    (11444, 'design/components/Icon/native/redesign/generated/CrownIcon.tsx', ['CrownIcon'], 'CrownIcon'),
    (11470, 'design/components/Icon/native/redesign/generated/UserCircleIcon.tsx', ['UserCircleIcon'], 'UserCircleIcon'),
    (9690, 'design/components/Icon/native/redesign/generated/PlusLargeIcon.tsx', ['PlusLargeIcon'], 'PlusLargeIcon (preview message bar)'),
    (11557, 'design/components/Icon/native/redesign/generated/PinIcon.tsx', ['PinIcon'], 'PinIcon (Icon packs preview)'),
    (11367, 'design/components/Icon/native/redesign/generated/GiftIcon.tsx', ['GiftIcon'], 'GiftIcon'),
    (9867, 'modules/user_profile/native/UserProfilePrimaryInfo.tsx', ['default', 'DisplayName', 'UserTagAndPronouns'], 'UserProfileHeaderName'),
    (9876, 'design/components/Icon/native/redesign/generated/ChevronSmallDownIcon.tsx', ['ChevronSmallDownIcon'], 'ChevronSmallDownIcon (preview channel category)'),
    (13934, 'modules/profile_customization/native/BioText.tsx', ['default'], 'UserProfileBio'),
    (10762, None, ['pick', 'saveDocuments', 'keepLocalCopy', 'errorCodes', 'isErrorWithCode', 'types'], 'DocumentPicker (Backup and restore, 1.16.0)'),
    (11765, 'design/components/Icon/native/redesign/generated/KeyboardIcon.tsx', ['KeyboardIcon'], 'KeyboardIcon'),
    (12030, 'modules/settings/native/renderer/SettingBuilders.tsx', ['createToggle', 'createStatic', 'createRoute', 'createVolumeSlider'], 'createSettingsList'),
    (12086, 'modules/messages/native/MessagesHandlers.tsx', ['MessagesHandlers'], 'MessagesHandlers'),
    (12181, 'design/components/Icon/native/redesign/generated/TimerIcon.tsx', ['TimerIcon'], 'TimerIcon'),
    (10699, 'design/components/Icon/native/redesign/generated/VideoIcon.tsx', ['VideoIcon'], 'VideoIcon'),
    (12271, 'modules/messages/native/long_press/LongPressMessageActionSheet.tsx', ['default'], 'LongPressMessageActionSheet'),
    (12323, 'modules/action_sheet/native/components/EmojiRow.tsx', ['default'], 'EmojiRow (Remove anything: quick reactions in the message menu)'),
    (9059, 'design/components/Icon/native/redesign/generated/ArrowAngleRightUpIcon.tsx', ['ArrowAngleRightUpIcon'], 'ArrowAngleRightUpIcon (Remove anything: Forward)'),
    (10817, 'design/components/Icon/native/redesign/generated/ChatMarkUnreadIcon.tsx', ['ChatMarkUnreadIcon'], 'ChatMarkUnreadIcon (Remove anything: Mark Unread)'),
    (12335, 'design/components/Icon/native/redesign/generated/BookmarkOutlineIcon.tsx', ['BookmarkOutlineIcon'], 'BookmarkOutlineIcon (Remove anything: Bookmark Message)'),
    ( 7218, 'design/components/Icon/native/redesign/generated/AnnouncementsIcon.tsx', ['AnnouncementsIcon'], 'AnnouncementsIcon (Remove anything: Publish)'),
    (9850, 'design/components/Icon/native/redesign/generated/FlagIcon.tsx', ['FlagIcon'], 'FlagIcon (Remove anything: Report)'),
    (12280, 'modules/messages/native/long_press/LongPressMessageActionSheetUtils.tsx', ['getContextBarCancelReason', 'handleEdit', 'handleCreateThread'], 'LongPressMessageActionSheetUtils'),
    (12293, 'modules/replies/native/replyToMessage.tsx', ['default'], 'replyToMessage'),
    (12326, 'modules/double_tap_to_react/native/DoubleTapEmojiEditNudge.tsx', ['DoubleTapEmojiEditNudge'], 'DoubleTapEmojiEditNudge'),
    (10745, 'design/components/Icon/native/redesign/generated/RetryIcon.tsx', ['RetryIcon'], 'RetryIcon (preview Start over / New people)'),
    (12327, 'design/components/Icon/native/redesign/generated/ArrowAngleLeftUpIcon.tsx', ['ArrowAngleLeftUpIcon'], 'ArrowAngleLeftUpIcon'),
    (12339, 'modules/messages/canEditMessage.tsx', ['default'], 'canEditMessage'),
    (12476, 'design/components/Icon/native/redesign/generated/UserIcon.tsx', ['UserIcon'], 'UserIcon'),
    (13057, 'actions/TypingActionCreators.tsx', ['default'], 'TypingActionCreators'),
    (13185, 'design/components/Icon/native/redesign/generated/ArrowsUpDownIcon.tsx', ['ArrowsUpDownIcon'], 'ArrowsUpDownIcon'),
    (13256, 'modules/chat_input/native/action_buttons/ChatInputActions.tsx', ['displayName', 'default'], 'ChatInputSendAndGiftButton'),
    (13291, 'components_native/chat/JumpToPresentButton.tsx', ['default'], 'JumpToPresentButton'),
    (13292, 'modules/chat_input/native/ChatFloatingNavButton.tsx', ['default'], 'JumpToPresentPill'),
    (13293, None, ['__packager_asset', 'registerAsset'], 'JumpToPresent arrow asset'),
    (13305, 'modules/double_tap_to_react/native/DoubleTapToReactChatInputBanner.tsx', ['DoubleTapToReactChatInputBanner'], 'DoubleTapToReactChatInputBanner'),
    (13452, 'actions/native/PushNotificationActionCreators.tsx', ['default', 'setPushPermissionState'], 'PushNotificationActionCreators'),
    (13453, 'modules/multi_account/MultiAccountStore.tsx', ['INVALID', 'VALIDATING', 'VALID'], 'MultiAccountStore'),
    (13454, 'modules/multi_account/Constants.tsx', ['YOU_ACCOUNT_ACTION_SHEET', 'CHOOSE_ACCOUNT', 'MANAGE_ACCOUNTS_MODAL'], 'MultiAccountConstants'),
    (13455, 'modules/user/isStaffFromRawUser.tsx', ['default'], 'isStaffFromRawUser'),
    (13456, 'modules/multi_account/MultiAccountActionCreators.tsx', ['validateMultiAccountTokens', 'switchAccount', 'moveAccount'], 'MultiAccountActionCreators'),
    (13471, 'modules/chat_input/native/action_buttons/ChatInputRightActions.tsx', ['displayName', 'default'], 'ChatInputGiftButton'),
    (13504, 'design/components/Icon/native/redesign/generated/ChatWarningIcon.tsx', ['ChatWarningIcon'], 'ChatWarningIcon'),
    (10701, 'design/components/Icon/native/redesign/generated/StickerIcon.tsx', ['StickerIcon'], 'StickerIcon'),
    (13640, 'design/components/Icon/native/redesign/generated/BoostTier1Icon.tsx', ['BoostTier1Icon'], 'BoostTier1Icon'),
    (10719, 'design/components/Icon/native/redesign/generated/WaveformIcon.tsx', ['WaveformIcon'], 'WaveformIcon'),
    (12210, 'design/components/Icon/native/redesign/generated/SlashBoxIcon.tsx', ['SlashBoxIcon'], 'SlashBoxIcon (Clean channel names)'),
    (11555, 'design/components/Icon/native/redesign/generated/MagicWandIcon.tsx', ['MagicWandIcon'], 'MagicWandIcon'),
    (14198, 'modules/media_viewer/native/components/overlay/MediaViewerOverlayButtonFavoriteGIF.tsx', ['default'], 'MediaViewerHeader'),
    (14996, 'modules/user_profile/native/UserProfileActivityVoiceChannelUsers.tsx', ['default'], 'UserProfileActivityVoiceChannelUsers'),
    (15023, 'modules/user_profile/native/UserProfileNote.tsx', ['default'], 'UserProfileNote'),
    (15142, 'modules/user_profile/native/UserProfileContactButtons.tsx', ['default'], 'UserProfileContactButtons'),
    ( 8002, 'design/components/Button/native/IconButton.native.tsx', ['IconButton'], 'IconButton (Remove anything: Messages header search / new message)'),
    (10821, 'design/components/Icon/native/redesign/generated/XLargeIcon.tsx', ['XLargeIcon'], 'XLargeIcon (Remove anything icon)'),
    (11980, 'design/components/Icon/native/redesign/generated/XSmallBoldIcon.tsx', ['XSmallBoldIcon'], 'XSmallBoldIcon (Remove anything: red X badge)'),
    (16768, 'design/components/Icon/native/redesign/generated/UndoIcon.tsx', ['UndoIcon'], 'UndoIcon (Remove anything: bring everything back)'),
    ( 9125, 'design/components/ContextMenu/native/ContextMenu.native.tsx', ['ContextMenu'], 'ContextMenu (Remove anything: attach button wrapper)'),
    (13261, 'modules/media_keyboard/native/MediaKeyboardButtonIcon.tsx', ['MediaKeyboardButtonIcon'], 'MediaKeyboardButtonIcon (Remove anything: attach button)'),
    (14926, 'modules/user_profile/native/UserProfileOverflowMenu.tsx', ['default'], 'UserProfileOverflowMenu (Remove anything: profile menu items)'),
    (16090, 'modules/settings/native/renderer/SettingHookHarness.tsx', ['default', 'getCachedSettingTitle', 'getCachedSettingSearchTerms'], 'SettingHookHarness (Remove anything: setting titles)'),
    (16091, 'modules/settings/native/renderer/stores/SettingBlocklistStore.tsx', ['default'], 'SettingBlocklistStore (Remove anything: redraws Settings)'),
    (16259, 'modules/settings/native/renderer/SettingRenderer.tsx', ['GuildSelectDefaultIcon', 'renderSettingItem', 'renderSettingSearchResultItem', 'renderSettingSearchResultPlaceholderItem'], 'SettingRenderer (Remove anything: marks Settings rows)'),
    (13262, 'modules/chat_input/native/action_buttons/ChatInputActionButtonApps.tsx', ['default'], 'ChatInputActionButtonApps (Remove anything: Apps button)'),
    (13266, 'modules/chat_input/native/action_buttons/ChatInputActionButtonGiftOrThread.tsx', ['default'], 'ChatInputActionButtonGiftOrThread (Remove anything: gift/thread button)'),
    (13278, 'modules/chat_input/native/accessories/ChatInputSendButton.tsx', ['default'], 'ChatInputSendButton (Remove anything: canSendVoiceMessage)'),
    (13279, 'modules/voice_messages/native/components/VoiceMessageButton.tsx', ['default'], 'VoiceMessageButton (Remove anything: voice message button)'),
    (14149, 'modules/main_tabs_v2/native/channel/header/PrivateChannelButtons.tsx', ['default'], 'PrivateChannelButtons (Remove anything: DM call / video / search)'),
    (17827, 'modules/main_tabs_v2/native/tabs/messages/MessagesHeader.tsx', ['default', 'getMessagesHeaderHeight'], 'MessagesHeader (Remove anything: Messages tab buttons)'),
    (17828, 'modules/main_tabs_v2/native/shared_components/MessageRequestsButton.tsx', ['default'], 'MessageRequestsButton (Remove anything: message requests)'),
    (15528, 'design/components/ContextMenu/native/ContextMenuItem.native.tsx', ['ContextMenuItem'], 'ContextMenuItem (Remove anything: marks profile menu items)'),
    ( 9127, 'design/components/ContextMenu/native/ContextMenuState.native.tsx', ['hideContextMenu'], 'ContextMenuState (Remove anything: closes the menu before asking)'),
    ( 8675, 'design/components/SegmentedControl/native/SegmentedControlState.native.tsx', ['useSegmentedControlState'], 'SegmentedControlState (Remove anything: profile tabs)'),
    (8677, 'design/components/SegmentedControl/native/SegmentedControlItem.native.tsx', ['SegmentedControlItem'], 'SegmentedControlItem (Remove anything: marks profile tabs)'),
    (13312, 'modules/channel_list_v2/native/components/GuildSearchAndInvite.tsx', ['default'], 'GuildSearchAndInvite (Remove anything: Search / Invite / Events)'),
    (15450, 'modules/guild_action_sheet/native/components/GuildActionSheetHeader.tsx', ['default'], 'GuildActionSheetHeader (Remove anything: Community Server pill)'),
    (15456, 'modules/guild_action_sheet/native/components/GuildActionSheetTabItems.tsx', ['default'], 'GuildActionSheetTabItems (Remove anything: Boost / Invite / Notifications)'),
    (15383, 'modules/guild_action_sheet/native/components/GuildActionSheetActions.tsx', ['GuildUnreadAction', 'GuildActionSheetSecondaryActions'], 'GuildActionSheetActions (Remove anything: server menu rows)'),
    (15464, 'modules/guild_action_sheet/native/components/GuildActionSheetEmojiSection.tsx', ['default'], 'GuildActionSheetEmojiSection (Remove anything: Server Emoji)'),
    ( 9423, 'design/components/Icon/native/redesign/generated/BoostGemIcon.tsx', ['BoostGemIcon'], 'BoostGemIcon (Remove anything: Boost button in the server menu)'),
    (13679, 'design/components/Tabs/native/Tabs.native.tsx', ['Tabs'], 'Tabs (Remove anything: profile tab bar)'),
    (15135, 'modules/user_profile/native/UserProfileMutuals.tsx', ['default'], 'UserProfileMutuals (Remove anything: mutual servers)'),
    (13933, 'modules/user_profile/native/UserProfileAboutMeCard.tsx', ['default', 'a6XYD9'], 'UserProfileAboutMeCard (Remove anything: Member Since dates)'),
    ( 7593, 'modules/user_profile/native/UserProfileRolesCard.tsx', ['default'], 'UserProfileRolesCard (Remove anything: Roles)'),
    (15107, 'modules/user_profile/native/UserProfileConnections.tsx', ['UserProfileAccountConnectionsCard'], 'UserProfileConnections (Remove anything: Connections)'),
    (17826, 'modules/main_tabs_v2/native/tabs/messages/useMessagesSpecs.tsx', ['default', 'headerSize'], 'useMessagesSpecs (Remove anything: Messages header closes up)'),
    (17931, 'modules/channel_list_v2/native/RedesignGuildHeader.tsx', ['useRedesignGuildHeaderHeight'], 'RedesignGuildHeader (Remove anything: channel list header closes up)'),
    (13520, 'components_native/chat/ChatBeginningRow.tsx', ['default'], 'ChatBeginningRow (Remove anything: bot DM Mute / Deauthorize / Report Spam)'),
    (13208, 'modules/chat_input/native/accessories/ChatInputExpressionButton.tsx', ['default'], 'ChatInputExpressionButton (Remove anything: emoji button)'),
    ( 9586, 'modules/user_profile/native/UserProfileCustomStatusBubble.tsx', ['default'], 'UserProfileCustomStatusBubble (Remove anything: your status bubble)'),
    (19222, 'modules/user_profile/native/UserProfileYourFriendsCard.tsx', ['default'], 'UserProfileYourFriendsCard (Remove anything: Friends)'),
    (17404, 'modules/virtual_currency/native/BalanceWidgetMenu.tsx', ['default'], 'BalanceWidgetMenu (Remove anything: Orbs Balance)'),
    (17933, 'modules/channel_list_v2/native/components/ChannelListStickyHeader.tsx', ['default'], 'ChannelListStickyHeader (Remove anything: member count / Community)'),
    (19140, 'modules/main_tabs_v2/native/sidebar/details/header_v2/ChannelDetailsNavigationBar.tsx', ['default'], 'ChannelDetailsNavigationBar (Remove anything: details search / mute / settings / more)'),
    (19128, 'modules/search/native/components/tabs/hooks/useSearchSegmentedControlState.tsx', ['useSearchSegmentedControlState'], 'useSearchSegmentedControlState (Remove anything: details tabs)'),
    (12155, 'modules/main_tabs_v2/native/shared_components/user_list/useMemberListAction.tsx', ['default'], 'useMemberListAction (Remove anything: New Group)'),
    ( 9524, 'design/components/Icon/native/redesign/generated/OrbsIcon.tsx', ['OrbsIcon'], 'OrbsIcon'),
    ( 7198, 'design/components/Icon/native/redesign/generated/FolderIcon.tsx', ['FolderIcon'], 'FolderIcon'),
    (12176, 'design/components/Icon/native/redesign/generated/ChatPlusIcon.tsx', ['ChatPlusIcon'], 'ChatPlusIcon'),
    ( 7004, 'modules/message_request/MessageRequestStore.tsx', ['getMessageRequestsCount'], 'MessageRequestStore (Remove anything: message requests count)'),
    ( 7005, 'modules/message_request/SpamMessageRequestStore.tsx', ['getSpamChannelsCount'], 'SpamMessageRequestStore (Remove anything: message requests count)'),
    ( 5705, 'design/components/Button/native/ButtonConstants.native.tsx', ['SMALL_BUTTON_HEIGHT'], 'ButtonConstants (Remove anything: header row height)'),
    ( 6181, 'modules/channel_list_v2/native/RedesignChannelListConstants.tsx', ['SEARCH_BAR_MARGIN_BOTTOM'], 'RedesignChannelListConstants (Remove anything: search row margin)'),
    (11722, 'design/components/Icon/native/redesign/generated/ClydeIcon.tsx', ['ClydeIcon'], 'ClydeIcon (Remove anything: Discord join date)'),
    (14157, 'modules/main_tabs_v2/native/channel/header/PrivateChannelHeader.tsx', ['default'], 'PrivateChannelHeader'),
    (14053, 'design/components/Icon/native/redesign/generated/BoostTier3Icon.tsx', ['BoostTier3Icon'], 'BoostTier3Icon'),
    (15170, 'modules/gateway/GatewaySocketSingleton.tsx', ['handleIdentify', 'socket', 'localPresenceState'], 'GatewaySocketSingleton'),
    (15205, 'modules/gateway/PauseGatewaySocket.tsx', ['getIsPaused', 'setIsPaused'], 'PauseGatewaySocket'),
    (15311, 'stores/PrivateChannelReadStateStore.tsx', ['default'], 'PrivateChannelReadStateStore'),
    ( 7032, 'modules/message_request/MessageRequestUtils.tsx', ['filterOutMessageRequestsAndSpam', 'filterOutMessageRequestsAndSpamById', 'isMessageRequestOrSpamRequest'], 'MessageRequestUtils'),
    (15435, 'modules/guild/markGuildsAsRead.tsx', ['default'], 'markGuildsAsRead'),
    (15461, 'modules/guild_action_sheet/native/components/GuildActionSheetProgress.tsx', ['default'], 'GuildActionSheetJoinRequestRow'),
    (9882, 'modules/premium/ProductCatalog.tsx', ['ANIMATED_EMOJIS', 'EMOJIS_EVERYWHERE', 'STICKERS_EVERYWHERE', 'CLIENT_THEMES'], 'EmojiPermissions'),
    (15659, 'design/void/Status/native/Status.tsx', ['default', 'StatusWithTyping'], 'Status'),
    (15530, 'design/components/ContextMenu/native/ContextMenuPopout.native.tsx', ['ContextMenuPopout'], 'ContextMenuPopout'),
    (16092, 'modules/user_settings/core/native/SettingsRendererConfig.tsx', ['SETTING_RENDERER_CONFIG'], 'SettingRendererConfig'),
    (16104, 'modules/color_picker/native/showCustomColorPickerActionSheet.tsx', ['CUSTOM_COLOR_PICKER_KEY', 'CustomColorPicker'], 'showCustomColorPickerActionSheet'),
    (16257, 'modules/settings/native/renderer/SettingListRenderer.tsx', ['SettingsList', 'SearchableSettingsList'], 'SettingsList'),
    (16260, 'modules/settings/native/renderer/SettingRendererUtils.tsx', ['onRouteSettingOnPress', 'getSettingTitle', 'getSettingSearchableTitles'], 'SettingScreens'),
    (16534, 'design/components/Icon/native/redesign/generated/LaptopPhoneIcon.tsx', ['LaptopPhoneIcon'], 'LaptopPhoneIcon'),
    (19242, 'design/components/Icon/native/redesign/generated/PuzzlePieceIcon.tsx', ['PuzzlePieceIcon'], 'PuzzlePieceIcon'),
    (14363, 'design/components/Icon/native/redesign/generated/QuestsIcon.tsx', ['QuestsIcon'], 'QuestsIcon'),
    (16747, 'modules/quests/native/QuestHooks.native.tsx', ['useMobileQuestDockHeight', 'useMobileQuestDock', 'useIsMobileQuestDockVisibleToUser'], 'useMobileQuestDock'),
    (16756, 'modules/main_tabs_v2/native/you_bar/YouBarConstants.tsx', ['CONNECTION_BANNER_HEIGHT', 'YOU_BAR_SPRING_CONFIG', 'YOU_BAR_PADDING'], 'YouBarConstants'),
    (16844, 'modules/quests/native/QuestDock/QuestDock.tsx', ['PENDING', 'SUCCEEDED', 'FAILED'], 'QuestDock'),
    (10869, 'modules/gif_picker/GifProvider.tsx', ['GIF_PROVIDER', 'GIF_PROVIDER_EMBED_NAME', 'getSearchPlaceholder'], 'GifProvider (Bring back Tenor GIFs)'),
    (10883, 'design/components/Icon/native/redesign/generated/GifIcon.tsx', ['GifIcon'], 'GifIcon (Bring back Tenor GIFs)'),
    (13588, 'design/components/Icon/native/redesign/generated/ImagesIcon.tsx', ['ImagesIcon'], 'ImagesIcon (Bring back Tenor GIFs)'),
    ( 7205, 'design/components/Icon/native/redesign/generated/ImageWarningIcon.tsx', ['ImageWarningIcon'], 'ImageWarningIcon (Bring back Tenor GIFs)'),
    (14798, 'design/components/Icon/native/redesign/generated/EmbedIcon.tsx', ['EmbedIcon'], 'EmbedIcon (Fix link previews)'),
    ( 14300, 'design/components/Icon/native/redesign/generated/XNeutralIcon.tsx', ['XNeutralIcon'], 'XNeutralIcon (Fix link previews)'),
    ( 13375, 'design/components/Icon/native/redesign/generated/InstagramNeutralIcon.tsx', ['InstagramNeutralIcon'], 'InstagramNeutralIcon (Fix link previews)'),
    (13371, 'design/components/Icon/native/redesign/generated/TiktokNeutralIcon.tsx', ['TiktokNeutralIcon'], 'TiktokNeutralIcon (Fix link previews)'),
    (14304, 'design/components/Icon/native/redesign/generated/RedditNeutralIcon.tsx', ['RedditNeutralIcon'], 'RedditNeutralIcon (Fix link previews)'),
    (14302, 'design/components/Icon/native/redesign/generated/BlueskyNeutralIcon.tsx', ['BlueskyNeutralIcon'], 'BlueskyNeutralIcon (Fix link previews)'),
    ( 13377, 'design/components/Icon/native/redesign/generated/FacebookNeutralIcon.tsx', ['FacebookNeutralIcon'], 'FacebookNeutralIcon (Fix link previews)'),
    (13379, 'design/components/Icon/native/redesign/generated/YoutubeNeutralIcon.tsx', ['YoutubeNeutralIcon'], 'YoutubeNeutralIcon (Fix link previews)'),
    (14306, 'design/components/Icon/native/redesign/generated/TwitchNeutralIcon.tsx', ['TwitchNeutralIcon'], 'TwitchNeutralIcon (Fix link previews)'),
    (17882, 'design/components/Icon/native/redesign/generated/SpotifyNeutralIcon.tsx', ['SpotifyNeutralIcon'], 'SpotifyNeutralIcon (Fix link previews)'),
    (11818, 'design/components/Icon/native/redesign/generated/ThemeDarkIcon.tsx', ['ThemeDarkIcon'], 'ThemeDarkIcon (Fix link previews, Dark Tumblr posts)'),
    (16584, 'design/components/Icon/native/redesign/generated/FiltersHorizontalIcon.tsx', ['FiltersHorizontalIcon'], 'FiltersHorizontalIcon (translate bar, #82)'),
    (16946, 'design/components/Icon/native/redesign/generated/PaintPaletteIcon.tsx', ['PaintPaletteIcon'], 'PaintPaletteIcon'),
    (16952, 'modules/user_settings/appearance/native/SettingsAppearanceThemePickerScreen.tsx', ['default'], 'Theme picker (Unlock Nitro themes)'),
    (16997, 'design/components/Icon/native/redesign/generated/CircleMinusIcon.tsx', ['CircleMinusIcon'], 'CircleMinusIcon (Hide extra buttons)'),
    (17036, 'design/components/Icon/native/redesign/generated/EyeDropperIcon.tsx', ['EyeDropperIcon'], 'EyeDropperIcon'),
    (14323, 'design/components/Icon/native/redesign/generated/LanguageIcon.tsx', ['LanguageIcon'], 'LanguageIcon'),
    (17221, 'modules/user_settings/app_icon/native/UserSettingsAppIcons.tsx', ['default'], 'UserSettingsAppIcons'),
    (17222, 'modules/app_icons/native/AppIconRows.tsx', ['default'], 'AppIconRows'),
    (17460, 'design/components/Icon/native/redesign/generated/HashmarkIcon.tsx', ['HashmarkIcon'], 'HashmarkIcon'),
    ( 5718, 'modules/experiments/ExperimentStore.tsx', ['default', 'registerExperiment'], 'ExperimentStore (Unlock Discord experiments)'),
    ( 8443, 'stores/DeveloperExperimentStore.tsx', ['default'], 'DeveloperExperimentStore (Unlock Discord experiments)'),
    (17258, 'design/components/Icon/native/redesign/generated/WrenchIcon.tsx', ['WrenchIcon'], 'WrenchIcon (Advanced group)'),
    (13585, 'design/components/Icon/native/redesign/generated/HeadphonesIcon.tsx', ['HeadphonesIcon'], 'HeadphonesIcon (Keep Bluetooth audio clear in calls, Listen along)'),
    (15001, 'modules/user_profile/native/UserProfileActivityButtons.tsx', ['PlayOnSpotifyButton'], 'UserProfileActivityButtons (Listen along)'),
    ( 7520, 'stores/ConnectedAccountsStore.tsx', ['default'], 'ConnectedAccountsStore (Listen along)'),
    (10458, 'design/components/Slider/native/Slider.native.tsx', ['Slider'], 'Slider (Listen along)'),
    ( 6054, 'actions/AudioActionCreators.tsx', ['default'], 'AudioActionCreators (Voice channel options)'),
    ( 6981, 'modules/soundboard/SoundboardStore.tsx', ['default'], 'SoundboardStore (Voice channel options)'),
    ( 6983, 'modules/soundboard/SoundboardConstants.tsx', ['DEFAULT_SOUND_GUILD_ID'], 'SoundboardConstants (Voice channel options)'),
    ( 6855, 'actions/SelectedChannelActionCreators.tsx', ['default'], 'SelectedChannelActionCreators (Voice channel options)'),
    ( 10466, 'modules/soundboard/SoundboardActionCreators.tsx', ['maybeFetchSoundboardSounds'], 'SoundboardActionCreators (Voice channel options)'),
    (13583, 'design/components/Icon/native/redesign/generated/SoundboardIcon.tsx', ['SoundboardIcon'], 'SoundboardIcon (Voice channel options)'),
    ( 5913, '../discord_common/js/packages/media-engine/Constants.tsx', ['MediaEngineContextTypes'], 'MediaEngineContextTypes (Voice channel options)'),
    (8696, 'modules/voice_calls/native/AudioManagerStore.android.tsx', ['default'], 'AudioManagerStore (Voice channel options)'),
    (8697, '../discord_common/js/packages/rtn-codegen/js/NativeAudioManagerModule.tsx', ['AudioDeviceType', 'getInvalidAndroidDevice'], 'NativeAudioManagerModule (Voice channel options)'),
    (8705, 'modules/voice_calls/native/AudioManagerActionCreator.tsx', ['setAudioOutputDevice'], 'AudioManagerActionCreator (Voice channel options)'),
    (10358, 'modules/sound_playback/SoundUtils.tsx', ['createSoundForPack', 'createSound', 'playSound'], 'SoundUtils (Voice channel options)'),
    (10362, 'modules/sound_playback/native/SoundUtils.tsx', ['MobileAudioSound'], 'MobileAudioSound (Voice channel options)'),
    ( 7225, 'design/components/Icon/native/redesign/generated/VoiceNormalIcon.tsx', ['VoiceNormalIcon'], 'VoiceNormalIcon (Voice channel options)'),
    (12662, 'design/components/Icon/native/redesign/generated/PhoneIcon.tsx', ['PhoneIcon'], 'PhoneIcon (Voice channel options)'),
    (17281, 'design/components/Icon/native/redesign/generated/BeakerIcon.tsx', ['BeakerIcon'], 'BeakerIcon (Experimental chip)'),
    (17315, 'design/components/Icon/native/redesign/generated/DoubleCheckmarkIcon.tsx', ['DoubleCheckmarkIcon'], 'DoubleCheckmarkIcon'),
    (17463, 'design/components/Icon/native/redesign/generated/BugIcon.tsx', ['BugIcon'], 'BugIcon'),
    (17835, 'modules/main_tabs_v2/native/tabs/messages/items/channel/MessagesItemChannelContent.tsx', ['default'], 'MessagesItemChannelContent'),
    (18014, 'design/components/Icon/native/redesign/generated/BoostTier2Icon.tsx', ['BoostTier2Icon'], 'BoostTier2Icon'),
    (18026, 'modules/guild_sidebar/native/ChannelInfo.tsx', ['default'], 'ChannelInfo'),
    (18143, 'modules/guilds_bar/native/GuildsBarConstants.tsx', ['MESSAGES', 'FAVORITES', 'PENDING_JOIN_REQUESTS'], 'FastListRenderSections'),
    (18147, 'modules/guilds_bar/native/utils/getGuildsBarGuildMenuItems.tsx', ['default'], 'getGuildsBarGuildMenuItems (Server info menu row)'),
    (18153, 'modules/guilds_bar/native/hooks/useGuildsBarProps.tsx', ['MESSAGES', 'FAVORITES', 'PENDING_JOIN_REQUESTS'], 'useGuildsBarProps'),
    (18233, 'modules/main_tabs_v2/native/tabs/you/utils/showYouAccountActionSheet.tsx', ['showYouAccountActionSheet'], 'showYouAccountActionSheet'),
    (18238, 'modules/multi_account/native/openManageAccountsModal.tsx', ['default'], 'openManageAccountsModal'),
    (18240, 'modules/multi_account/native/ManageAccountsConstants.tsx', ['MANAGE_ACCOUNTS', 'LOGIN', 'ACCOUNT_DISABLED_OR_DELETION_SCHEDULED'], 'ManageAccountsConstants'),
    (18255, 'modules/main_tabs_v2/native/you_bar/YouBarButton.tsx', ['default', 'YouBarButtonIcon', 'YouBarButtonContainer'], 'YouBarButton'),
    (18258, 'modules/main_tabs_v2/native/you_bar/YouBarNotificationsButton.tsx', ['default'], 'YouBarButtons'),
    (18402, 'design/components/Icon/native/redesign/generated/PaintbrushThinIcon.tsx', ['PaintbrushThinIcon'], 'PaintbrushThinIcon'),
    (17524, 'design/components/Icon/native/redesign/generated/SparklesIcon.tsx', ['SparklesIcon'], 'SparklesIcon (Unlock Nitro themes)'),
    (19359, 'modules/app_icons/native/AppIconsCoachmark.tsx', ['default'], 'AppIconsCoachmark'),
    (19739, 'modules/app_icons/native/AppIconPremiumManager.tsx', ['default'], 'AppIconPremiumManager'),
    (8712, 'design/components/Icon/native/redesign/generated/HeadphonesSlashIcon.tsx', ['HeadphonesSlashIcon'], 'HeadphonesSlashIcon (Fake deafen)'),
    (15210, 'modules/gateway/LocalVoiceStateManager.tsx', ['default'], 'LocalVoiceStateManager (Fake deafen)'),
    (19674, 'modules/voice_panel/native/controls/VoicePanelVoiceControlsButtons.tsx', ['DeafenSwitch'], 'VoicePanelVoiceControlsButtons (Fake deafen)'),
    (  502, 'stores/AuthenticationStore.tsx', ['default'], 'AuthenticationStore (Badge Completer)'),
    ( 2133, 'stores/MediaEngineStore.tsx', ['default'], 'MediaEngineStore (Badge Completer)'),
    ( 2160, 'stores/DetectableGameStore.tsx', ['default'], 'DetectableGameStore (Badge Completer)'),
    ( 5810, 'design/components/Icon/native/redesign/generated/ClockIcon.tsx', ['ClockIcon'], 'ClockIcon (Badge Completer)'),
    ( 5749, 'stores/VoiceStateStore.tsx', ['default'], 'VoiceStateStore (Badge Completer / Keep screen awake)'),
    ( 6871, 'stores/ApplicationStreamingStore.tsx', ['default'], 'ApplicationStreamingStore (Keep screen awake)'),
    ( 7712, 'stores/SelfPresenceStore.tsx', ['default'], 'SelfPresenceStore (Badge Completer)'),
    ( 6899, 'stores/ConsentStore.tsx', ['default'], 'ConsentStore (Badge Completer)'),
    ( 7029, 'modules/applications/ApplicationActionCreators.tsx', ['fetchApplication'], 'ApplicationActionCreators (Badge Completer)'),
    ( 6196, '../discord_common/js/shared/shared-constants/BadgeId.tsx', ['BadgeId'], 'BadgeId (Badge Completer)'),
    ( 6441, 'modules/badges/BadgeDirectoryStore.tsx', ['default'], 'BadgeDirectoryStore (Badge Completer)'),
    ( 6446, 'modules/badges/BadgeDirectoryActionCreators.tsx', ['fetchBadgeDirectory'], 'BadgeDirectoryActionCreators (Badge Completer)'),
    (8857, 'design/components/Icon/native/redesign/generated/TrophyIcon.tsx', ['TrophyIcon'], 'TrophyIcon (Badge Completer)'),
    ( 7713, 'stores/LocalActivityStore.tsx', ['default'], 'LocalActivityStore (Badge Completer)'),
    (16428, 'actions/ConsentActionCreators.tsx', ['setConsents'], 'ConsentActionCreators (Badge Completer)'),
    ( 1081, 'modules/user_settings/UserSettingsConstants.tsx', ['UserSettingsDelay'], 'UserSettingsConstants (Unlock Nitro themes)'),
    ( 1196, '../discord_common/js/packages/protos/discord_protos/discord_users/v1/preloaded_user_settings.tsx', ['ClientThemeSettings'], 'ClientThemeSettings proto (Unlock Nitro themes)'),
    ( 1227, '../discord_common/js/packages/protos/google/protobuf/wrappers.tsx', ['UInt64Value', 'UInt32Value', 'FloatValue'], 'Protobuf wrappers (Unlock Nitro themes)'),
    ( 4931, 'modules/user_settings/UserSettingsProtoActionCreators.tsx', ['PreloadedUserSettingsActionCreators'], 'UserSettingsProtoActionCreators (Unlock Nitro themes)'),
    ( 6897, 'actions/AuthenticationActionCreators.tsx', ['default'], 'AuthenticationActionCreators (Account switcher)'),
    ( 7249, 'design/components/Navigator/native/NavigatorHeader.native.tsx', ['default', 'HeaderBackImage'], 'NavigatorHeader (Account switcher)'),
    (16680, 'modules/client_themes/ClientThemesBackgroundActionCreators.tsx', ['updateBackgroundGradientPreset', 'resetPreviewClientTheme'], 'ClientThemesBackgroundActionCreators (Unlock Nitro themes)'),
    (17725, 'modules/auth/native/components/Auth.tsx', ['default', 'TrackRegistrationContext'], 'Auth & TrackRegistrationContext (Account switcher)'),
    (17727, 'modules/auth/native/RegistrationStepsUtils.tsx', ['getAllAuthScreens'], 'RegistrationStepsUtils (Account switcher)'),
    (17728, 'modules/auth/native/RegistrationUIStore.tsx', ['resetRegistration'], 'RegistrationUIStore (Account switcher)'),
    (17737, 'modules/auth/native/RegistrationUtils.tsx', ['BackButtonWithTracking', 'getTrackRegTransition'], 'RegistrationUtils (Account switcher)'),
    (17740, 'modules/auth/register.tsx', ['default', 'registerFull'], 'register (Account switcher)'),
    (18239, 'modules/multi_account/native/ManageAccountsModal.tsx', ['default'], 'ManageAccountsModal (Account switcher)'),
    ( 6193, 'utils/TrackedHTTPUtils.tsx', ['default'], 'TrackedHTTPUtils (Account switcher: sign-up requests go out signed out)'),
    ( 5795, 'design/components/Icon/native/redesign/generated/UserMinusIcon.tsx', ['UserMinusIcon'], 'UserMinusIcon (Hide blocked or ignored messages)'),
    ( 8360, 'modules/replies/ReferencedMessageStore.tsx', ['default'], 'ReferencedMessageStore (Hide blocked or ignored messages: replies)'),
    (13013, 'modules/messages/native/createChannelStream.tsx', ['default'], 'createChannelStream (Hide blocked or ignored messages)'),
    (18956, 'design/components/Icon/native/redesign/generated/ChatShieldIcon.tsx', ['ChatShieldIcon'], 'ChatShieldIcon (Hide blocked or ignored messages)'),
    (13820, 'modules/accept_invite/native/InviteDetails.tsx', ['ACCEPT', 'DECLINE', 'default'], 'InviteDetails (Preview servers without joining: Preview button on the join screen)'),
    ( 6921, 'design/components/ButtonGroup/native/ButtonGroup.native.tsx', ['ButtonGroup'], 'ButtonGroup (the join screen\'s Accept and Decline)'),
    ( 7905, 'actions/ChannelActionCreators.tsx', ['default'], 'ChannelActionCreators (Hide blocked: Close their DM; Leave group DMs silently: closePrivateChannel)'),
    (8897, 'modules/suspicious_downloads/SuspiciousDownloadUtils.tsx', ['isSuspiciousDownload'], 'SuspiciousDownloadUtils (Always trust)'),
    ( 7872, 'stores/MaskedLinkStore.tsx', ['default'], 'MaskedLinkStore (Always trust)'),
    (13024, 'modules/chat_input/native/ChatInput.tsx', ['displayName', 'default'], 'ChatInput (Expand the message bar: the button sits on the bar)'),
    (13274, 'modules/chat_input/native/ChatInputNativeComponent.tsx', ['displayName', 'default'], 'ChatInputNativeComponent (Tap mentions to open profiles; Expand the message bar)'),
    (13062, 'modules/chat_input/native/useChatInputMaxHeight.tsx', ['getChatInputMaxHeightWorklet', 'getChatInputHeightAnimationTimingWorklet', 'getChatInputMaxHeight'], 'useChatInputMaxHeight (Expand the message bar: the height cap)'),
    (13061, 'modules/chat_input/native/useChatInputHeightWorklet.native.tsx', ['default', 'getIsChatInputHeightWorkletEnabled'], 'useChatInputHeightWorklet (Expand the message bar: the live height)'),
    ( 1655, None, ['makeMutable', 'withTiming', 'Easing'], 'react-native-reanimated (Expand the message bar: the shared height reserve)'),
    (11876, 'modules/safe_area/useSafeAreaInsetsSharedValue.native.tsx', ['getSafeAreaInsetsWorklet'], 'useSafeAreaInsetsSharedValue (Expand the message bar: room for the navigation bar)'),
    ( 8007, None, ['Svg', 'Path'], 'react-native-svg (Expand the message bar: the collapse arrows)'),
    (12282, 'modules/replies/PendingReplyActionCreators.tsx', ['createPendingReply', 'createShallowPendingReply'], 'PendingReplyActionCreators (Reply without pinging)'),
    (10663, 'modules/notifications/NotificationTextUtils.tsx', ['shouldNotify'], 'NotificationTextUtils (Banners in Do Not Disturb)'),
    (10692, 'modules/notifications/native/playInAppMessageSound.tsx', ['playInAppMessageSound'], 'playInAppMessageSound (Banners in Do Not Disturb: no sound)'),
    ( 1444, '../discord_common/js/packages/rtn-codegen/js/NativeMediaManagerModule.tsx', ['default'], 'NativeMediaManagerModule (Download voice messages)'),
    (12093, 'modules/messages/native/snowflake/MessageDataSnowflakeUtils.tsx', ['getNativeSyntheticEventData'], 'MessageDataSnowflakeUtils (Download voice messages)'),
    (9815, 'modules/messages/native/emoji/MessageEmojiActionSheet.tsx', ['default'], 'MessageEmojiActionSheet (Clone emojis and stickers)'),
    (10909, 'modules/stickers/native/StickerDetailActionSheet.tsx', ['default'], 'StickerDetailActionSheet (Clone emojis and stickers)'),
    (9821, 'actions/EmojiActionCreators.tsx', ['uploadEmoji'], 'EmojiActionCreators (Clone emojis and stickers)'),
    (10891, 'modules/stickers/StickersActionCreators.tsx', ['createGuildSticker'], 'StickersActionCreators (Clone emojis and stickers)'),
    ( 10423, 'utils/GuildBoostingUtils.tsx', ['getMaxEmojiSlots', 'getTotalStickerCountForTier'], 'GuildBoostingUtils (Clone emojis and stickers: free slots)'),
    ( 5280, 'modules/chat/native/useChatLayout.tsx', ['default', 'getChatLayout'], 'useChatLayout (Full-screen chat in landscape)'),
    ( 5793, 'design/components/Icon/native/redesign/generated/UserPlatformIcon.tsx', ['UserPlatformIcon'], 'UserPlatformIcon (Platform spoof)'),
    ( 7244, 'design/components/Icon/native/redesign/generated/CheckmarkLargeIcon.tsx', ['CheckmarkLargeIcon'], 'CheckmarkLargeIcon'),
    (13424, 'design/components/Icon/native/redesign/generated/ScreenIcon.tsx', ['ScreenIcon'], 'ScreenIcon'),
    (11762, 'design/components/Icon/native/redesign/generated/PencilSparkleIcon.tsx', ['PencilSparkleIcon'], 'PencilSparkleIcon (Local edit)'),
    (15143, 'design/components/Icon/native/redesign/generated/UserClockIcon.tsx', ['UserClockIcon'], 'UserClockIcon (Custom idle)'),
    (19986, 'design/components/Icon/native/redesign/generated/ChannelListIcon.tsx', ['ChannelListIcon'], 'ChannelListIcon (Fast delete channels)'),
    (20052, 'design/components/Icon/native/redesign/generated/HomeIcon.tsx', ['HomeIcon'], 'HomeIcon (HypeSquad)'),
    (11467, 'modules/channel/native/ChannelLongPressActionSheet.tsx', ['default'], 'ChannelLongPressActionSheet (Fast delete channels menu row)'),
    (17915, 'modules/threads/native/components/ThreadLongPressActionSheet.tsx', ['default'], 'ThreadLongPressActionSheet (View raw data menu row)'),
    (10799, 'modules/action_sheet/native/components/LongPressForumPostActionSheet.tsx', ['default'], 'LongPressForumPostActionSheet (View raw data menu row)'),
    (10721, 'design/components/Icon/native/redesign/generated/FileIcon.tsx', ['FileIcon'], 'FileIcon (View raw data)'),
    ( 7212, 'design/components/Icon/native/redesign/generated/ForumIcon.tsx', ['ForumIcon'], 'ForumIcon (View raw data)'),
    (14384, 'design/components/Icon/native/redesign/generated/ShieldLockIcon.tsx', ['ShieldLockIcon'], 'ShieldLockIcon (View raw data)'),
    ( 1246, 'modules/telemetry_ring/native/TelemetryRingLifecycle.tsx', ['default'], 'TelemetryRingLifecycle (Performance Booster)'),
    ( 1258, 'modules/app_analytics/ImpressionStore.tsx', ['setCurrentImpression', 'cleanupImpression', 'getImpressionStack'], 'ImpressionStore (Performance Booster)'),
    ( 2106, 'modules/collectibles/avatar_decorations/AvatarDecorationUtils.tsx', ['isAvatarDecorationExpired'], 'AvatarDecorationUtils (Hide cosmetics)'),
    ( 4926, 'modules/user_settings/UserSettings.tsx', ['DeveloperMode'], 'UserSettings (Enhanced Developer Mode)'),
    ( 5314, 'design/animation/reanimated/timing/timingPresets.tsx', ['timingFast', 'timingStandard', 'timingSlow'], 'timingPresets (Performance Booster)'),
    ( 5703, 'design/animation/reanimated/spring/springPresets.tsx', ['springStandard', 'springSlow'], 'springPresets (Performance Booster)'),
    ( 6001, 'modules/go_live/StreamSettingsConstants.tsx', ['ApplicationStreamResolutions', 'ApplicationStreamFPS', 'ApplicationStreamPresets'], 'StreamSettingsConstants (Mobile Screenshare Quality)'),
    ( 6865, 'utils/NicknameUtils.tsx', ['default', 'getName'], 'NicknameUtils (Full typing usernames)'),
    ( 6837, 'modules/stickers/StickersUtils.tsx', ['shouldAnimateSticker'], 'StickersUtils (Freeze animated stickers)'),
    (10464, 'modules/soundboard/SoundboardUtils.tsx', ['canUseSoundboardSound', 'playSound'], 'SoundboardUtils (Unlock soundboard)'),
    ( 7914, 'stores/SurveyStore.tsx', ['default'], 'SurveyStore (Performance Booster)'),
    (19751, 'modules/voice_calls/CallIdleManager.tsx', ['default'], 'CallIdleManager (noBandwidthKick)'),
    (19752, 'modules/voice_calls/CampInDmExperiment.tsx', ['shouldDisableCallIdleDisconnect'], 'CampInDmExperiment (noBandwidthKick)'),
    ( 7915, 'actions/surveyFetch.tsx', ['surveyFetch'], 'surveyFetch (Performance Booster)'),
    (11273, 'modules/collectibles/native/hooks/useTrackShopCardImpression.tsx', ['useTrackShopCardImpression'], 'useTrackShopCardImpression (Performance Booster)'),
    ( 6174, 'modules/app_analytics/useTrackImpression.tsx', ['default', 'trackImpression'], 'useTrackImpression (Performance Booster)'),
    (12048, 'modules/messages/native/MessageImpressionAnalyticsHelpers.tsx', ['useShouldTrackAnnouncementMessageViews', 'useShouldTrackOfficialMessageViews'], 'MessageImpressionAnalyticsHelpers (Performance Booster)'),
    (10418, 'modules/go_live/native/MobileGoLiveActionSheet.tsx', ['default', 'showMobileGoLiveActionSheet'], 'MobileGoLiveActionSheet (Mobile Screenshare Quality)'),
    (10419, 'modules/go_live/utils/getStreamSettingsForPreset.tsx', ['default', 'getApplicationStreamPresetValues', 'getMaxSettingsForPreset', 'canStreamWithPreset'], 'getStreamSettingsForPreset (Mobile Screenshare Quality)'),
    (10420, 'modules/go_live/utils/canStreamWithSettings.tsx', ['default'], 'canStreamWithSettings (Mobile Screenshare Quality)'),
    (10422, 'modules/go_live/utils/canUseStreamSetting.tsx', ['default'], 'canUseStreamSetting (Mobile Screenshare Quality)'),
    (10435, 'design/components/Icon/native/redesign/generated/SpeedometerIcon.tsx', ['SpeedometerIcon'], 'SpeedometerIcon (Performance & Speed)'),
    (12599, 'modules/voice_messages/VoiceMessageAnalytics.tsx', ['VoiceMessageRecordingResult'], 'VoiceMessageAnalytics (Prevent voice note cancel)'),
    (13026, 'modules/voice_messages/native/VoiceMessagesUIStore.tsx', ['useVoiceMessagesUIStore', 'setVoiceMessageAnimationState'], 'VoiceMessagesUIStore (Prevent voice note cancel)'),
    (13027, 'modules/voice_messages/VoiceMessageConstants.tsx', ['VoiceMessageAnimationState'], 'VoiceMessageConstants (Prevent voice note cancel)'),
    (12526, 'modules/chat/useTypingText.tsx', ['default'], 'useTypingText (Full typing usernames)'),
    (13685, 'modules/user_profile/native/UserProfileAlertUtils.tsx', ['confirmRemoveFriend', 'confirmCancelFriendRequest'], 'UserProfileAlertUtils (Friend guard)'),
    (14786, 'modules/masked_link/components/native/MaskedLinkModal.tsx', ['default'], 'MaskedLinkModal (Reveal masked links)'),
    (15146, 'modules/user_profile/native/WishlistViewerCoachmark.tsx', ['default'], 'WishlistViewerCoachmark (Hide upsells)'),
    (14572, 'modules/messages/native/renderer/row_data/embeds/coded_links/invite/FriendInvite.tsx', ['createFriendInvite'], 'FriendInvite (Direct friend invite links)'),
    (16054, 'modules/soundboard/getSoundboardSoundURL.tsx', ['default'], 'getSoundboardSoundURL (Unlock soundboard)'),
    (16101, 'modules/user_profile/native/UserProfileUpsellButton.tsx', ['default'], 'UserProfileUpsellButton (Hide upsells)'),
    (16170, 'modules/user_profile/native/UserProfileUpsellCard.tsx', ['default'], 'UserProfileUpsellCard (Hide upsells)'),
    (16228, 'modules/user_profile/native/UserProfileFloatingUpsell.tsx', ['default'], 'UserProfileFloatingUpsell (Hide upsells)'),
    (16218, 'modules/user_profile/native/UserProfileUpsellCardV2.tsx', ['default'], 'UserProfileUpsellCardV2 (Hide upsells)'),
    (16238, 'modules/user_profile/native/UserProfilePremiumTryItOutUpsell.tsx', ['default'], 'UserProfilePremiumTryItOutUpsell (Hide upsells)'),
    (16239, 'modules/user_profile/native/UserProfilePremiumUpsellCard.tsx', ['UserProfilePremiumUpsellCard'], 'UserProfilePremiumUpsellCard (Hide upsells)'),
    (17105, 'modules/user_settings/defs/native/AutoplayGifSetting.tsx', ['default'], 'AutoplayGifSetting (Performance Booster)'),
    (17106, 'modules/user_settings/defs/native/AnimateEmojiSetting.tsx', ['default'], 'AnimateEmojiSetting (Performance Booster)'),
    (19212, 'modules/user_profile/native/BadgeCustomizationProfileCoachmark.tsx', ['default'], 'BadgeCustomizationProfileCoachmark (Hide upsells)'),
    (18310, 'modules/soundboard/useSoundboardSoundPlayer.native.tsx', ['default'], 'useSoundboardSoundPlayer (Unlock soundboard)'),
    (18312, 'modules/soundboard/native/utils/useSoundboardSoundLock.tsx', ['useSoundboardSoundLock'], 'useSoundboardSoundLock (Unlock soundboard)'),
    (19727, 'modules/friend_invites/native/FriendInviteUtils.tsx', ['revokeAllFriendInvites'], 'FriendInviteUtils (Direct friend invite links)'),
    ( 6221, 'modules/user_profile/UserProfileStore.tsx', ['default'], 'UserProfileStore (Copy profile details)'),
    (15618, 'modules/device/hasPerformanceForKrispFullband.tsx', ['default'], 'hasPerformanceForKrispFullband (Force Krisp fullband)'),
    ( 7534, 'actions/NotificationSettingsModalActionCreators.tsx', ['default'], 'NotificationSettingsModalActionCreators (Auto-mute new servers)'),
    ( 9082, 'design/components/Icon/native/redesign/generated/PhoneHangUpIcon.tsx', ['PhoneHangUpIcon'], 'PhoneHangUpIcon (Remove anything)'),
    ( 9590, 'modules/custom_status/Constants.tsx', ['PLAYING', 'LISTENING_TO', 'WATCHING'], 'Custom status Constants (Status presets)'),
    ( 9593, 'modules/custom_status/setCustomStatus.tsx', ['default'], 'setCustomStatus (Status presets)'),
    (10308, '../discord_common/js/packages/rtn-codegen/js/NativeScreenWakeLockModule.tsx', ['default'], 'NativeScreenWakeLockModule (Keep screen awake)'),
    (10457, 'components_native/common/VolumeSlider.tsx', ['default'], 'VolumeSlider (Voice volume boost)'),
    (15012, 'design/components/TableRow/native/TableSliderRow.native.tsx', ['TableSliderRow'], 'TableSliderRow (Voice volume boost)'),
    (16936, 'modules/user_settings/defs/native/StreamOutputVolumeSetting.tsx', ['default'], 'StreamOutputVolumeSetting (Voice volume boost)'),
    ( 12069, 'modules/display_name_styles/native/createDisplayNameStylesMobile.tsx', ['createDisplayNameStylesMobile', 'getDisplayNameFontIdForMobileUser'], 'createDisplayNameStylesMobile (Clean usernames & Hide cosmetics)'),
    ( 1626, 'modules/media_keyboard/native/MediaKeyboardConstants.tsx', ['MEDIA_PICKER_SEND_BUTTON_SPRING'], 'MediaKeyboardConstants (Animation speed)'),
    ( 5313, 'design/animation/reanimated/AccessibilityPreferencesSharedValue.native.tsx', ['accessibilityPreferencesSharedValue'], 'AccessibilityPreferencesSharedValue (Animation speed)'),
    ( 5330, 'modules/action_sheet/native/ActionSheetConstants.tsx', ['ACTION_SHEET_SPRING_CONFIG', 'ACTION_SHEET_SPRING_CONFIG_REDUCED_MOTION'], 'ActionSheetConstants (Animation speed)'),
    (9488, 'modules/main_tabs_v2/native/MainTabsConstants.tsx', ['MODE_CHANGE_PHYSICS'], 'MainTabsConstants (Animation speed)'),
    (11469, 'modules/main_tabs_v2/native/sidebar/details/ChannelDetailsConstants.tsx', ['SPRING_CHANNEL_DETAILS', 'SPRING_CHANNEL_HEADER'], 'ChannelDetailsConstants (Animation speed)'),
    (11851, 'modules/panels/morphable/native/MorphablePanelConstants.tsx', ['SCALE_PHYSICS'], 'MorphablePanelConstants (Animation speed)'),
    (14999, 'modules/main_tabs_v2/native/shared_components/guild_channels/ChannelAnimationConstants.tsx', ['CHANNEL_SPRING_CONFIG'], 'ChannelAnimationConstants (Animation speed)'),
    (17723, 'modules/main_tabs_v2/native/NavigationConstants.tsx', ['StackNavigationAnimationSettings'], 'NavigationConstants (Animation speed)'),
    ( 7877, 'actions/InstantInviteActionCreators.tsx', ['default'], 'InstantInviteActionCreators (Invite confirm)'),
    ( 9133, 'modules/conversations/components/native/ConversationPreviewBlockedMessage.tsx', ['default'], 'ConversationPreviewBlockedMessage (Hide blocked)'),
    (12025, 'experiments/SwipeToReplyExperiment.tsx', ['useIsMessageSwipeActionsEnabled'], 'SwipeToReplyExperiment (Disable swipe-to-reply)'),
    (19326, 'modules/message_request/native/RestrictedBlockedMessageGroup.tsx', ['default'], 'RestrictedBlockedMessageGroup (Hide blocked)'),
    ( 5938, '../discord_common/js/packages/media-engine/native/Connection.tsx', ['default'], 'Connection (Voice volume boost)'),
    (15625, 'modules/user_settings/voice/AudioSettingsPending.tsx', ['updatePendingSettings'], 'AudioSettingsPending (Voice volume boost)'),
    (14197, 'modules/media_viewer/native/components/overlay/MediaModalOverlayHeader.tsx', ['MediaModalOverlayHeader'], 'MediaModalOverlayHeader (Better media viewer)'),
    (8757, 'modules/media_viewer/native/components/overlay/MediaViewerOverlayButton.tsx', ['default'], 'MediaViewerOverlayButton (Better media viewer)'),
    ( 5940, '../discord_common/js/packages/media-engine/VideoQualityManager.tsx', ['VideoQualityManager'], 'VideoQualityManager (Unlock stream quality)'),
    (10434, 'modules/go_live/native/MobileGoLiveUpsellExperiment.tsx', ['default'], 'MobileGoLiveUpsellExperiment (Unlock stream quality)'),
    (17799, 'modules/panels/native/PanelsConfig.tsx', ['SIDE_PANEL_OPEN_DURATION_MS', 'SIDE_PANEL_CLOSE_DURATION_MS', 'DEFAULT_PANELS_ANIMATION_CONFIG', 'ANDROID_PANELS_ANIMATION_CONFIG'], 'PanelsConfig (Animation speed)'),
    (17817, 'modules/home_drawer/native/HomeDrawerAnimations.tsx', ['HOME_DRAWER_SETTLE_TIMING', 'HOME_DRAWER_FLING_THROW_TIMING', 'HOME_DRAWER_FLING_RETURN_TIMING'], 'HomeDrawerAnimations (Animation speed)'),
    (17822, 'modules/home_drawer/native/useHomeDrawerGesture.tsx', ['HOME_DRAWER_FLING_PHYSICS'], 'useHomeDrawerGesture (Animation speed)'),
    (14366, 'modules/collectibles/native/MobileShopButtonCoachmark.tsx', ['default'], 'MobileShopButtonCoachmark (Hide upsells)'),
    (14376, 'modules/guild_profile/native/components/GuildProfileCreateTagUpsell.tsx', ['default'], 'GuildProfileCreateTagUpsell (Hide upsells)'),
    (10805, 'modules/favorites/native/FavoritesGuildUpsellSheet.tsx', ['default'], 'FavoritesGuildUpsellSheet (Hide upsells)'),
    (10912, 'modules/stickers/native/premium/openStickersPremiumUpsellAlert.tsx', ['default'], 'openStickersPremiumUpsellAlert (Hide upsells)'),
    (10913, 'modules/stickers/native/premium/StickersPremiumUpsellAlert.tsx', ['default'], 'StickersPremiumUpsellAlert (Hide upsells)'),
    (10922, 'modules/stickers/native/StickerPickerPremiumSearchUpsell.tsx', ['default'], 'StickerPickerPremiumSearchUpsell (Hide upsells)'),
    (9912, 'modules/collectibles/native/OrbsBadgeCoachmark.tsx', ['default', 'useOrbsBadgeCoachmark'], 'OrbsBadgeCoachmark (Hide upsells)'),
    (11360, 'modules/collectibles/native/ShopNitroUpsellPromoSheet.tsx', ['default'], 'ShopNitroUpsellPromoSheet (Hide upsells)'),
    (14161, 'modules/group_dm/native/GroupDMNitroCapCoachmark.tsx', ['default'], 'GroupDMNitroCapCoachmark (Hide upsells)'),
    (9693, 'modules/saved_messages/native/NitroLimitUpsellBar.tsx', ['default'], 'NitroLimitUpsellBar (Hide upsells)'),
    (14947, 'modules/collectibles/shop_this_look/native/ShopThisLookMarketingCoachmark.tsx', ['default'], 'ShopThisLookMarketingCoachmark (Hide upsells)'),
    (15012, 'design/components/TableRow/native/TableSliderRow.native.tsx', ['TableSliderRow'], 'TableSliderRow (Voice volume boost)'),
    (16936, 'modules/user_settings/defs/native/StreamOutputVolumeSetting.tsx', ['default'], 'StreamOutputVolumeSetting (Voice volume boost)'),
    ( 12069, 'modules/display_name_styles/native/createDisplayNameStylesMobile.tsx', ['createDisplayNameStylesMobile', 'getDisplayNameFontIdForMobileUser'], 'createDisplayNameStylesMobile (Clean usernames & Hide cosmetics)'),
    (13968, 'modules/app_icons/native/AppIconUtils.tsx', ['fetchCurrentAppIcon', 'useCurrentAppIcon', 'setAppIcon'], 'AppIconUtils (App icons)'),
    (14172, 'design/components/Icon/native/redesign/generated/VideoDenyIcon.tsx', ['VideoDenyIcon'], 'VideoDenyIcon (Remove anything)'),
    (15025, 'modules/user_profile/notes/NoteStore.tsx', ['default'], 'NoteStore (Note indicators)'),
    (13628, 'modules/premium/powerups/native/GuildPowerupsSinglePerkCard.tsx', ['default'], 'GuildPowerupsSinglePerkCard.tsx'),
    (13835, 'actions/HubActionCreators.tsx', ['default'], 'HubActionCreators.tsx'),
    (10009, 'modules/quests/native/AppStoreOverlay/AppStoreOverlayAboutSection.tsx', ['default'], 'AppStoreOverlayAboutSection.tsx'),
    (16826, 'modules/quests/native/QuestBottomSheet/QuestBottomSheetTaskSelect.tsx', ['default'], 'QuestBottomSheetTaskSelect.tsx'),
    ( 5758, 'modules/collectibles/CollectiblesShopHomeStore.tsx', ['default'], 'CollectiblesShopHomeStore (Shop resilience)'),
    ( 6225, 'stores/UserGuildSettingsStore.tsx', ['default'], 'UserGuildSettingsStore (Force notifications)'),
    ( 6368, 'modules/collectibles/CollectiblesActionCreators.tsx', ['default'], 'CollectiblesActionCreators (Shop resilience)'),
    ( 9327, 'modules/payments/native/hooks/NativePaymentHooks.android.tsx', ['useGoogleSkuIds', 'useLoadedGoogleSkuIds', 'useMobileStoreFront', 'useNativeIAPPayments'], 'NativePaymentHooks (Billing guard)'),
    (16354, 'modules/auth_sessions/AuthSessionsStore.tsx', ['default'], 'AuthSessionsStore (Force notifications)'),
    (16537, 'modules/auth_sessions/AuthSessionsActionCreators.tsx', ['fetchAuthSessions'], 'AuthSessionsActionCreators (Force notifications)'),
    (17558, 'modules/collectibles/hooks/useMaybeFetchShopHome.tsx', ['useMaybeFetchCollectiblesShopHome'], 'useMaybeFetchShopHome (Shop resilience)'),
    (17569, 'modules/collectibles/native/CollectiblesShopFeaturedPage.tsx', ['default'], 'CollectiblesShopFeaturedPage (Shop resilience)'),
    (17608, 'modules/collectibles/native/ShopFlashList.tsx', ['default'], 'ShopFlashList (Shop resilience)'),
    (17609, 'modules/collectibles/native/CollectiblesShopOrbsPage.tsx', ['default'], 'CollectiblesShopOrbsPage (Shop resilience)'),
    ( 9161, 'modules/user_settings/premium/native/UserSettingsPremium.tsx', ['default'], 'UserSettingsPremium (Get Nitro fallback screen)'),
    ( 9162, 'stores/native/IAPStore.android.tsx', ['default'], 'IAPStore (Shop billing fetch guard)'),
    (11305, 'modules/collectibles/native/CollectiblesUtils.tsx', ['getFormattedPriceForCollectiblesProduct', 'extractPriceByPurchaseTypes', 'isGPlaySynced', 'filterGPlaySyncedCategories'], 'CollectiblesUtils native (Shop price fallback)'),
    (16662, 'modules/collectibles/native/useAndroidUnsyncedFilter.tsx', ['useAndroidUnsyncedFilter'], 'useAndroidUnsyncedFilter (Shop card passthrough)'),
    ( 1395, 'modules/premium/perks_state/types.tsx', ['INCREASED_FILE_UPLOAD_SIZE', 'INCREASED_GUILD_LIMIT', 'DISPLAY_NAME_STYLES', 'CLIENT_THEMES', 'APP_ICONS', 'PerkConfigType'], 'PerkTypes (355.10 PerkConfigType + IDs)'),
    ( 5307, 'modules/client_themes/native/MobileThemesUtils.tsx', ['isHexagonCampaignMobileTheme', 'isNitroGatedMobileTheme'], 'MobileThemesUtils (Unlock Nitro themes 355.10 gate)'),
    ( 9636, 'design/components/Coachmark/native/Coachmark.native.tsx', ['Coachmark', 'CoachmarkContainer'], 'Coachmark (Hide upsells coachmark container)'),
    (9881, 'modules/premium/perks_state/PremiumPerkGates.tsx', ['canUseClientThemes', 'canUseCustomBackgrounds', 'canUsePremiumAppIcons', 'canUseEmojisEverywhere', 'canUseAnimatedEmojis', 'canUseSoundboardEverywhere', 'canUseCustomCallSounds', 'canStreamQuality'], 'PremiumPerkGates (355.10 perk gates)'),
    (9711, 'modules/premium/roadblocks/native/utils/PremiumFeatureUpsellUtils.tsx', ['isSoundboardSectionNitroLocked'], 'PremiumFeatureUpsellUtils (Unlock soundboard section)'),
    (18316, 'modules/premium/roadblocks/native/views/PremiumSoundboardFeatureUpsell.tsx', ['default'], 'PremiumSoundboardFeatureUpsell (Unlock soundboard banner)'),
    (19202, 'modules/collectibles/native/ShopCoachmark.tsx', ['default'], 'ShopCoachmark (Hide upsells)'),
    (19203, 'modules/custom_typing_indicator/native/CustomTypingIndicatorProfileCoachmark.tsx', ['default'], 'CustomTypingIndicatorProfileCoachmark (Hide upsells)'),
    (19207, 'modules/display_name_styles/native/DisplayNameStylesFlywheelProfileCoachmark.tsx', ['default'], 'DisplayNameStylesFlywheelProfileCoachmark (Hide upsells)'),
    (19216, 'modules/user_profile/native/NitroBadgeUnhiddenCoachmark.tsx', ['default'], 'NitroBadgeUnhiddenCoachmark (Hide upsells)'),
    (19217, 'modules/virtual_currency/native/orb_wallet/OrbWalletProfileIntroductionCoachmark.tsx', ['default'], 'OrbWalletProfileIntroductionCoachmark (Hide upsells)'),
    (19361, 'modules/premium/gifting/native/views/promotions/GiftingPromotionCoachmark.tsx', ['default'], 'GiftingPromotionCoachmark (Hide upsells)'),
    (19373, 'modules/premium/gifting/native/views/GiftingBadgesCoachmarkActionSheet.tsx', ['default'], 'GiftingBadgesCoachmarkActionSheet (Hide upsells)'),
    (19387, 'modules/premium/file_upload/native/NitroFileUploadUpsellPromoSheet.tsx', ['default'], 'NitroFileUploadUpsellPromoSheet (Hide upsells)'),
    (20118, 'modules/guild_settings/native/GuildSettingsServerTagUpsellCard.tsx', ['default'], 'GuildSettingsServerTagUpsellCard (Hide upsells)'),
    (20434, 'modules/api_request_config/native/ApiRequestConfigManager.tsx', ['default'], 'ApiRequestConfigManager (Platform spoof REST header override)'),
    ( 6381, 'modules/collectibles/CollectiblesUtils.tsx', ['extractPriceByPurchaseTypes', 'getFormattedPriceForCollectiblesProduct'], 'CollectiblesUtils (Shop price fallback)'),
    ( 6383, 'utils/PriceUtils.tsx', ['formatPrice'], 'PriceUtils (Shop price formatting fallback)'),
    (16460, 'design/components/Icon/native/redesign/generated/ChatCheckIcon.tsx', ['ChatCheckIcon'], 'ChatCheckIcon'),
    (20050, 'design/components/Icon/native/redesign/generated/ListBulletsIcon.tsx', ['ListBulletsIcon'], 'ListBulletsIcon'),
    (16103, 'modules/user_profile/native/ProfileEditNitroUpsellRow.tsx', ['default'], 'ProfileEditNitroUpsellRow (Hide upsells)'),
    (14051, 'modules/guild_boosting/native/GuildBoostingUpsell.tsx', ['default', 'FEATURES_PREMIUM_GUILD_USER'], 'GuildBoostingUpsell (Hide upsells)'),
    (14065, 'modules/guild_boosting/native/PremiumSubscriptionPricingUpsell.tsx', ['default'], 'PremiumSubscriptionPricingUpsell (Hide upsells)'),
    (14067, 'modules/guild_boosting/native/PremiumSubscriptionUpsell.tsx', ['default'], 'PremiumSubscriptionUpsell (Hide upsells)'),
    (17590, 'modules/collectibles/native/FeaturedFirstCardCoachmarkAnchor.tsx', ['default'], 'FeaturedFirstCardCoachmarkAnchor (Hide upsells)'),
    (17591, 'modules/collectibles/native/WishlistButtonCoachmark.tsx', ['default'], 'WishlistButtonCoachmark (Hide upsells)'),
    (18224, 'modules/checkpoint/native/useCheckpointRelaunchCoachmark.tsx', ['useIsCheckpointRelaunchCoachmarkEligible', 'useCheckpointRelaunchCoachmarkProps'], 'useCheckpointRelaunchCoachmark (Hide upsells)'),
    (18225, 'modules/checkpoint/useIsCheckpointRelaunchCoachmarkEligible.tsx', ['useIsCheckpointRelaunchCoachmarkEligible'], 'useIsCheckpointRelaunchCoachmarkEligible (Hide upsells)'),
    (16631, 'modules/quests/native/AdvertiserCtaBanner.tsx', ['default'], 'AdvertiserCtaBanner (Hide upsells)'),
    (14093, 'modules/premium/promotions/native/OutboundPromotionCard.tsx', ['default'], 'OutboundPromotionCard (Hide upsells)'),
    (19515, 'modules/quests/native/PlayableFrameImpressionTracker.tsx', ['default'], 'PlayableFrameImpressionTracker (Performance boost)'),
    (16749, 'modules/quests/native/PlayableAnalytics.tsx', ['trackPlayableEvent'], 'PlayableAnalytics (Performance boost)'),
    (19840, 'modules/media/native/ImageLoadMetricsManager.native.tsx', ['default'], 'ImageLoadMetricsManager (Performance boost)'),
]


def main():
    path = next((a for a in sys.argv[1:] if not a.startswith('--')), 'work/new/assets/index.android.bundle')
    with open(path, 'rb') as fp:
        raw_bytes = fp.read()

    bundle_sha256 = hashlib.sha256(raw_bytes).hexdigest()
    B = Bundle(path)
    h = B.h
    b = h.b

    f0 = h.func(0)
    g0_sha256 = hashlib.sha256(b[f0['offset']:f0['offset'] + f0['size']]).hexdigest()

    def find_ascii_string_id(target):
        for i in range(h.h['stringCount']):
            if h.string(i) == target:
                return i
        return None

    join_id = find_ascii_string_id('join')
    eval_id = find_ascii_string_id('eval')
    promise_id = find_ascii_string_id('Promise')
    resolve_id = find_ascii_string_id('resolve')
    empty_id = find_ascii_string_id('')

    print("=== 1. Bundle & Global Function Constants ===")
    print(f'HbcPrivacy.ORIGINAL_SHA256 = "{bundle_sha256}"')
    print(f"HbcPrelude.FUNCTION_COUNT  = {h.h['functionCount']}")
    print(f"HbcPrelude.GLOBAL_OFFSET   = {f0['offset']}")
    print(f"HbcPrelude.GLOBAL_SIZE     = {f0['size']}")
    print(f'HbcPrelude.GLOBAL_SHA256   = "{g0_sha256}"')
    print(f"Global #0 frame={f0['frame']}, reads={f0['read']}, flags=0x{f0['flags']:02x}")
    print(f"String IDs: JOIN_ID={join_id}, EVAL_ID={eval_id}, PROMISE_ID={promise_id}, RESOLVE_ID={resolve_id}, EMPTY_ID={empty_id}")

    path_to_mid = {}
    for mid, p in B.paths().items():
        path_to_mid[p] = mid
        path_to_mid[os.path.basename(p)] = mid

    print("\n=== 2. Bootstrap Metro Module Verification ===")
    moved = 0
    for mid, path_hint, exports, desc in BOOTSTRAP_MODULES:
        actual_path = B.paths().get(mid)
        if mid in B.modules:
            mstrings = B.strs(mid, deep=True)
            path_ok = (path_hint is None or actual_path == path_hint)
            exports_distinct = (path_hint is not None) or (exports != ['default'])
            if path_ok and exports_distinct and all(e in mstrings for e in exports):
                continue
        candidate = path_to_mid.get(path_hint) if path_hint else (B.find(*exports, deep=True)[0] if exports and B.find(*exports, deep=True) else None)
        print(f"  [MOVED/CHECK] id={mid:5d} ({desc}): actual_path={actual_path!r}, candidate_in_new_bundle={candidate}")
        moved += 1
    if moved == 0:
        print(f"  OK: All {len(BOOTSTRAP_MODULES)} inspected Metro modules verified at their pinned IDs.")

    def locate_hbc_target(mod_hint, fn_name):
        if mod_hint:
            mid = path_to_mid.get(mod_hint) or path_to_mid.get(os.path.basename(mod_hint))
            if mid is not None:
                matches = [f for f in B.tree(mid) if h.fname(f) == fn_name and (h.func(f)['flags'] & 0xc8 == 0)]
                exp_matches = [f for f in matches if h.func(f)['expanded']]
                chosen = exp_matches if exp_matches else matches
                if len(chosen) == 1:
                    return chosen[0]
                elif chosen:
                    return chosen
        return None

    print("\n=== 3. HbcPrivacy Target Verification ===")
    missing_hbc = 0
    for group, targets in G.items():
        for mod, fid, name, promise in targets:
            f = h.func(fid) if fid < h.h['functionCount'] else None
            if f is not None and h.fname(fid) == name and (f['flags'] & 0xc8 == 0):
                continue
            candidate = locate_hbc_target(mod, name)
            print(f"  [CHANGED] {group} #{fid} expected {name!r} (mod={mod}), got {h.fname(fid) if f else None!r} -> candidate={candidate}")
            missing_hbc += 1
    if missing_hbc == 0:
        print(f"  OK: All {sum(len(v) for v in G.values())} HbcPrivacy targets verified (expanded, no exception handlers, register-safe).")

    print("\n=== 4. Module IDs bootstrap.js uses that this script doesn't check ===")
    unchecked = sorted(bootstrap_module_ids() - {m[0] for m in BOOTSTRAP_MODULES})
    for mid in unchecked:
        print(f"  [UNCHECKED] id={mid:5d} path={B.paths().get(mid)!r}: add it to BOOTSTRAP_MODULES, then run --map")
    if not unchecked:
        print("  OK: every module ID in bootstrap.js is checked above.")

    print("\n=== 5. Exact Export & Icon Contract Audit (bootstrap.js vs HBC) ===")
    import re
    bs_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../patches/src/main/resources/bettercord/bootstrap.js')
    bad_exports = audit_bootstrap_exports(B)
    bs_src = open(bs_path, encoding='utf-8').read()
    for mid_s, body in re.findall(r'case\s+(\d+)\s*:([^\n]+(?:\n(?!\s*case\s+\d+:|\s*default:)[^\n]+){0,6})', bs_src):
        mid = int(mid_s)
        ex = set(B.exports(mid))
        for km in re.finditer(r'(?<!===\s"function"\)\s)(?<!&&\s)hookExport\(\s*exports\s*,\s*"([^"]+)"', body):
            key = km.group(1)
            if f'typeof exports.{key} === "function"' not in body and key not in ex:
                bad_exports.append(f"Module {mid} switch case hookExport(exports, {key!r}) missing in HBC exports {sorted(ex)[:6]}")
        if 'hookComponent' in body or re.search(r'hookExport\(\s*exports\s*,\s*"default"', body):
            strs = B.strs(mid)
            if 'PureComponent' in strs or 'isReactComponent' in strs:
                bad_exports.append(f"Module {mid} is a React class component (PureComponent/isReactComponent); cannot wrap default/component export with hookExport/hookComponent")
    for msg in bad_exports:
        print("  [BAD EXPORT]", msg)
    if not bad_exports:
        print("  OK: Every inspectedExport / bcIcon / rowIcon call resolves in the HBC export table (0 class-component hooks).")

    print("\n=== 6. selectModules <-> activatePlugins & DiscordPatches.kt Parity ===")
    parity_errs = audit_select_and_kotlin_parity()
    for msg in parity_errs:
        print("  [PARITY]", msg)
    if not parity_errs:
        print("  OK: All activatePlugins cases are covered by selectModules and all bundledPlugin keys are serialized.")

    print("\n=== 7. AST Undeclared-Identifier & Full UI Component Render Gate ===")
    runtime_errs = audit_runtime_js()
    for msg in runtime_errs:
        print("  [RUNTIME]", msg)
    if not runtime_errs:
        print("  OK: Zero undeclared identifiers & all UI components rendered cleanly in OFF and ON states.")

    print("\n=== 8. 70_activate_init Hook-Export & ChannelLongPress sheetKey Gate ===")
    gate8_errs = audit_hook_exports_and_sheet_keys(B)
    for msg in gate8_errs:
        print("  [HOOK/SHEET]", msg)
    if not gate8_errs:
        print("  OK: Every 70_activate_init hookExport/hookComponent key resolves in HBC and no ChannelLongPress sheetKey regressed.")

    print("\n=== 9. Extension R8 Reflection DEX Verification Gate ===")
    gate9_errs = audit_extension_dex_reflection(path)
    for msg in gate9_errs:
        print("  [EXT-DEX]", msg)
    if not gate9_errs:
        print("  OK: Every obfuscated reflection class in extensions/ resolves in base.apk DEX.")
    return 1 if moved or missing_hbc or unchecked or bad_exports or parity_errs or runtime_errs or gate8_errs or gate9_errs else 0


def audit_extension_dex_reflection(bundle_path):
    import glob as _glob, re, zipfile
    here = os.path.dirname(os.path.abspath(__file__))
    apk_path = os.path.join(os.path.dirname(os.path.dirname(bundle_path)), 'base.apk')
    if not os.path.isfile(apk_path):
        apk_path = os.path.join(here, '../../work/new/base.apk')
    if not os.path.isfile(apk_path):
        return []
    dex_blobs = []
    with zipfile.ZipFile(apk_path, 'r') as zf:
        for name in sorted(zf.namelist()):
            if re.fullmatch(r'classes\d*\.dex', name):
                dex_blobs.append(zf.read(name))
    blob_all = b'\n'.join(dex_blobs)
    errs = []
    rx = re.compile(r'(?:Class\.forName|refreshThemeObjectsIn)\(\s*"([a-z0-9_]+\.[A-Za-z0-9_.$]+)"')
    for kfp in sorted(_glob.glob(os.path.join(here, '../../extensions/**/*.kt'), recursive=True)):
        src = open(kfp, encoding='utf-8').read()
        for m in rx.finditer(src):
            cls = m.group(1)
            if cls.startswith(('android.', 'androidx.', 'java.', 'javax.', 'kotlin.', 'kotlinx.', 'com.facebook.', 'com.google.', 'app.bettercord.')):
                continue
            desc = ('L' + cls.replace('.', '/') + ';').encode('utf-8')
            if desc not in blob_all:
                errs.append(f"{os.path.relpath(kfp, here)}: reflection class {cls!r} ({desc.decode()}) missing from base.apk DEX")
    return errs


def audit_hook_exports_and_sheet_keys(B):
    import glob as _glob, re
    here = os.path.dirname(os.path.abspath(__file__))
    act_path = os.path.join(here, '../../patches/src/main/js/70_activate_init.js')
    act_src = open(act_path, encoding='utf-8').read()
    errs = []
    m_act = re.search(r'function activatePlugins\(id, exports\) \{(.*?)^\s*default:\s*return exports;', act_src, re.S | re.M)
    if m_act:
        for ch in re.split(r'(?=^\s*case \d+:)', m_act.group(1), flags=re.M):
            cm = re.match(r'^\s*case (\d+):', ch)
            if not cm:
                continue
            mid = int(cm.group(1))
            if mid not in B.modules:
                errs.append(f"70_activate_init case {mid}: module not in bundle")
                continue
            exps = set(B.exports(mid))
            if not exps:
                continue
            for hm in re.finditer(r'(?:hookExport|hookSmooth)\(\s*exports\s*,\s*"([^"]+)"|hookComponent\(\s*exports\s*,[^,\n]+,\s*"([^"]+)"', ch):
                key = hm.group(1) or hm.group(2)
                if f'typeof exports.{key} === "function"' in ch or f'"{key}" in exports' in ch:
                    continue
                if key not in exps:
                    errs.append(f"70_activate_init case {mid} hooks {key!r} which is missing from HBC exports {sorted(exps)[:8]}")
    for jfp in sorted(_glob.glob(os.path.join(here, '../../patches/src/main/js/*.js'))):
        jsrc = open(jfp, encoding='utf-8').read()
        if '"ChannelLongPressActionSheet"' in jsrc:
            errs.append(f"{os.path.basename(jfp)} contains broken sheetKey \"ChannelLongPressActionSheet\" (use \"ChannelLongPress-\" + chId)")
    return errs


def audit_runtime_js():
    import subprocess
    script = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'runtime_audit.cjs')
    if not os.path.isfile(script):
        return []
    res = subprocess.run(['node', script], capture_output=True, text=True, encoding='utf-8')
    if res.returncode != 0:
        return [line.strip() for line in (res.stderr + '\n' + res.stdout).splitlines() if line.strip()]
    return []


def audit_bootstrap_exports(B):
    import re
    src = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../patches/src/main/resources/bettercord/bootstrap.js'), encoding='utf-8').read()
    errs = []
    seen = set()
    for m in re.finditer(r'(?<![\w.])(?:inspectedExport|bcIcon|rowIcon)\((\d{2,5}),\s*"([^"]+)"', src):
        mid, exp = int(m.group(1)), m.group(2)
        if (mid, exp) in seen:
            continue
        seen.add((mid, exp))
        if mid not in B.modules:
            errs.append(f"#{mid}.{exp}: module not in bundle")
            continue
        exps = B.exports(mid)
        if exps and exp not in exps:
            errs.append(f"#{mid}.{exp} not in exports {exps[:8]}")
    for m in re.finditer(r'\b(\d{3,5})\s*,\s*"([A-Za-z0-9_]+Icon)"', src):
        mid, exp = int(m.group(1)), m.group(2)
        if (mid, exp) in seen:
            continue
        seen.add((mid, exp))
        if mid not in B.modules:
            errs.append(f"icon(#{mid}.{exp}): module not in bundle")
            continue
        exps = B.exports(mid)
        if exps and exp not in exps:
            errs.append(f"icon(#{mid}.{exp}) not in exports {exps[:8]}")
    for m in re.finditer(r'\biconId\s*:\s*(\d{3,5})\b[^}\n]*?iconName\s*:\s*"([A-Za-z0-9_]+Icon)"', src):
        mid, exp = int(m.group(1)), m.group(2)
        if (mid, exp) in seen:
            continue
        seen.add((mid, exp))
        if mid not in B.modules:
            errs.append(f"iconId(#{mid}.{exp}): module not in bundle")
            continue
        exps = B.exports(mid)
        if exps and exp not in exps:
            errs.append(f"iconId(#{mid}.{exp}) not in exports {exps[:8]}")
    for m in re.finditer(r'\b(?:link|linkRow)\([^;\n]*?(\d{4,5}),\s*"([A-Za-z0-9_]+Icon)"', src):
        mid, exp = int(m.group(1)), m.group(2)
        if (mid, exp) in seen:
            continue
        seen.add((mid, exp))
        if mid not in B.modules:
            errs.append(f"link(#{mid}.{exp}): module not in bundle")
            continue
        exps = B.exports(mid)
        if exps and exp not in exps:
            errs.append(f"link(#{mid}.{exp}) not in exports {exps[:8]}")
    for m in re.finditer(r'(?<![\w.])serverStore\((\d{2,5})\)', src):
        mid = int(m.group(1))
        if (mid, "default") in seen:
            continue
        seen.add((mid, "default"))
        if mid not in B.modules:
            errs.append(f"serverStore(#{mid}): module not in bundle")
            continue
        exps = B.exports(mid)
        if exps and "default" not in exps:
            errs.append(f"serverStore(#{mid}) missing default export in {exps[:8]}")
    # Also audit ternary inspectedExport/bcIcon/rowIcon calls: fn(cond ? idA : idB, cond ? "NameA" : "NameB")
    for m in re.finditer(r'(?<![\w.])(?:inspectedExport|bcIcon|rowIcon)\(([^)]+\?[^)]+)\)', src):
        args = m.group(1)
        nums = [int(x) for x in re.findall(r'\b(\d{4,5})\b', args)]
        names = re.findall(r'"([A-Za-z0-9_]+)"', args)
        if not nums or not names:
            continue
        for mid in nums:
            if mid not in B.modules:
                errs.append(f"ternary export/icon #{mid}: module not in bundle")
                continue
            exps = B.exports(mid)
            if exps and not any(nm in exps for nm in names):
                errs.append(f"ternary export/icon #{mid} missing any of {names} in {exps[:5]}")
    # Also audit keyless inspectedExport(id) and global.__r(id) property accesses
    lines = src.splitlines()
    for i, line in enumerate(lines):
        for m in re.finditer(r'(?:const|let|var)\s+(\w+)\s*=\s*(?:[^;\n]*\|\|\s*)?(?:inspectedExport|global\.__r)\((\d{2,5})\)', line):
            var, mid = m.group(1), int(m.group(2))
            if mid not in B.modules:
                errs.append(f"keyless #{mid} ({var}): module not in bundle")
                continue
            exps = B.exports(mid)
            if not exps or set(exps) <= {'default', 'exports'}:
                continue
            window = '\n'.join(lines[i:i + 4])
            for pm in re.finditer(rf'\b{re.escape(var)}\.([A-Za-z_]\w*)\b', window):
                prop = pm.group(1)
                if prop not in exps and prop not in ('default', 'prototype', '__esModule', 'length', 'call', 'apply', 'bind', 'toString'):
                    errs.append(f"keyless #{mid}.{prop} ({var}) not in exports {exps[:8]}")
    # Also audit offline tests/patch_contracts.json pairs against B.exports(mid)
    contracts_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../tests/patch_contracts.json')
    if os.path.isfile(contracts_path):
        import json
        for _feat, pairs in json.load(open(contracts_path, encoding='utf-8')).items():
            for mid, exp in pairs:
                if mid not in B.modules:
                    errs.append(f"patch_contracts #{mid}.{exp}: module not in bundle")
                    continue
                exps = B.exports(mid)
                if not exps or set(exps) <= {'exports'}:
                    continue
                if exp not in exps and not (exp != 'default' and 'default' in exps):
                    errs.append(f"patch_contracts #{mid}.{exp} not in exports {exps[:8]}")
    return errs


def audit_select_and_kotlin_parity():
    import re
    here = os.path.dirname(os.path.abspath(__file__))
    bsrc = open(os.path.join(here, '../../patches/src/main/resources/bettercord/bootstrap.js'), encoding='utf-8').read()
    ksrc = open(os.path.join(here, '../../patches/src/main/kotlin/app/bettercord/patches/DiscordPatches.kt'), encoding='utf-8').read()
    errs = []
    # Check that every bundledPlugin("key", ...) key in DiscordPatches.kt is registered in knownRuntimeFeatures or bundledPlugin auto-registers it.
    if 'knownRuntimeFeatures += key' not in ksrc:
        bundled = set(re.findall(r'bundledPlugin\("([^"]+)"', ksrc))
        known = set(re.findall(r'"([a-zA-Z0-9_]+)"', ksrc.split('knownRuntimeFeatures')[1].split(')')[0])) if 'knownRuntimeFeatures' in ksrc else set()
        for k in sorted(bundled - known):
            errs.append(f"DiscordPatches.kt bundledPlugin({k!r}) missing from knownRuntimeFeatures")
    # Check selectModules coverage for every feature -> case in activatePlugins
    core_sel = set()
    m_core = re.search(r'selectModules\(\[([\d,\s]+)\]\);', bsrc[:2000])
    if m_core:
        core_sel.update(int(x) for x in re.findall(r'\d+', m_core.group(1)))
    feat_sel = {}
    for line in bsrc[:24000].splitlines():
        mf_multi = re.match(r'^\s*if\s*\(((?:features\.\w+(?:\s*\|\|\s*)?)+)\)\s*selectModules\(\[([\d,\s]+)\]\)', line)
        if mf_multi:
            fkeys = re.findall(r'features\.(\w+)', mf_multi.group(1))
            ids = set(int(x) for x in re.findall(r'\d+', mf_multi.group(2)))
            for fk in fkeys:
                feat_sel.setdefault(fk, set()).update(ids)
            continue
        mf = re.search(r'if \(features\.(\w+)\)\s*(?:selectModules\(\[([\d,\s]+)\]|targetModules\[(\d+)\]\s*=\s*1|\{([^}]+)\})', line)
        if mf:
            fk = mf.group(1)
            ids = set(int(x) for x in re.findall(r'\d+', mf.group(2) or mf.group(3) or mf.group(4) or ''))
            feat_sel.setdefault(fk, set()).update(ids)
        mf2 = re.search(r'if \(features\.(\w+)\s*\|\|\s*features\.(\w+)\)\s*selectModules\(\[([\d,\s]+)\]\)', line)
        if mf2:
            ids = set(int(x) for x in re.findall(r'\d+', mf2.group(3)))
            feat_sel.setdefault(mf2.group(1), set()).update(ids)
            feat_sel.setdefault(mf2.group(2), set()).update(ids)
    m_act = re.search(r'function activatePlugins\(id, exports\) \{(.*?)^\s*default:\s*return exports;', bsrc, re.S | re.M)
    if m_act:
        body = m_act.group(1)
        chunks = re.split(r'(?=^\s*case \d+:)', body, flags=re.M)
        for ch in chunks:
            cids = [int(x) for x in re.findall(r'case (\d+):', ch)]
            if not cids:
                continue
            cfeats = set(re.findall(r'features\.(\w+)', ch))
            for fk in cfeats:
                for cid in cids:
                    if cid not in core_sel and cid not in feat_sel.get(fk, set()):
                        errs.append(f"activatePlugins case {cid} checks features.{fk}, but {cid} is missing from selectModules for {fk}")
    # Check HIDE_HOOKED & hideAnythingHooks parity against selectModules for hideAnything
    ha_sel = feat_sel.get('hideAnything', set())
    m_hh = re.search(r'const HIDE_HOOKED\s*=\s*\{([^}]+)\}', bsrc)
    if m_hh:
        for mid_s in re.findall(r'(\d{3,5})\s*:\s*1', m_hh.group(1)):
            if int(mid_s) not in ha_sel:
                errs.append(f"HIDE_HOOKED #{mid_s} missing from selectModules for hideAnything")
    m_hah = re.search(r'function hideAnythingHooks\([^)]*\)\s*\{([\s\S]*?)\n    \}', bsrc)
    if m_hah:
        for mid_s in re.findall(r'\bcase\s+(\d{3,5})\s*:', m_hah.group(1)):
            if int(mid_s) not in ha_sel:
                errs.append(f"hideAnythingHooks case #{mid_s} missing from selectModules for hideAnything")
    # Check every non-boolean key in defaultSettings() is handled in setSetting() before !!value
    m_def = re.search(r'function defaultSettings\(\)\s*\{[\s\S]*?Object\.freeze\(\{([\s\S]*?)\}\)\);', bsrc)
    m_set = re.search(r'function setSetting\(key, value\)\s*\{([\s\S]*?)\n        if \(settings\[key\] === !!value', bsrc)
    if m_def and m_set:
        for km in re.finditer(r'\b([a-zA-Z0-9_]+)\s*:\s*("[^"]*"|\d+(?:\.\d+)?)', m_def.group(1)):
            if f'"{km.group(1)}"' not in m_set.group(1):
                errs.append(f"defaultSettings non-boolean {km.group(1)!r} missing from setSetting() before !!value")
    # Static safety invariants across bootstrap.js & extensions
    if re.search(r'"VOICE_STATE_UPDATE"', bsrc):
        errs.append('bootstrap.js subscribes to singular "VOICE_STATE_UPDATE" (Discord Flux event is "VOICE_STATE_UPDATES")')
    if '"documentsDirectory"' in bsrc:
        errs.append('bootstrap.js contains typo "documentsDirectory" (@react-native-documents/picker requires "documentDirectory")')
    if m_act:
        seen_cases = set()
        for ch in re.split(r'(?=^\s*case \d+:)', m_act.group(1), flags=re.M):
            cm = re.match(r'^\s*case (\d+):', ch)
            if not cm:
                continue
            cid = cm.group(1)
            if cid in seen_cases:
                errs.append(f"activatePlugins has duplicate case {cid}")
            seen_cases.add(cid)
            for line in ch.splitlines():
                st = line.strip()
                if st.startswith('//'):
                    continue
                if re.search(r'\bexports(?:\.default)?\.[A-Za-z0-9_$]+\s*=(?!=)', st):
                    errs.append(f"activatePlugins case {cid} directly mutates exports (use replaceValue/hookExport): {st[:90]}")
    # HBC runtime contract invariants for 357.17 props & single-argument hooks
    m_cc = re.search(r'function charCounterComposerProps\([^)]*\)\s*\{([\s\S]*?)\n    \}', bsrc)
    if m_cc and 'onSelectionOrTextChange' not in m_cc.group(1):
        errs.append('charCounterComposerProps must hook onSelectionOrTextChange (#13808 ChatInputNativeComponent lacks onChangeText)')
    m_tn = re.search(r'function typingNamesTextHook\([^)]*\)\s*\{([\s\S]*?)\n    \}', bsrc)
    if m_tn and 'typingUserIds' not in m_tn.group(1):
        errs.append('typingNamesTextHook must read args[0].typingUserIds (#14580 useTypingText takes single options object)')
    m_cf = re.search(r'function callConfirmHook\([^)]*\)\s*\{([\s\S]*?)\n    \}', bsrc)
    if m_cf and 'typeof opts === "function"' not in m_cf.group(1):
        errs.append('callConfirmHook must support direct callback function args[0] (#15638 confirmStartCall)')
    import glob as _glob
    for kfp in sorted(_glob.glob(os.path.join(here, '../../extensions/**/src/main/kotlin/**/*.kt'), recursive=True)):
        for lno, kl in enumerate(open(kfp, encoding='utf-8'), 1):
            ks = kl.strip()
            if not ks.startswith('//') and not ks.startswith('*') and '!!' in ks:
                errs.append(f"{os.path.relpath(kfp, here)}:{lno} uses unsafe '!!' null-assertion operator")
    return errs


def bootstrap_module_ids():
    """Metro module IDs bootstrap.js reads: selectModules lists, inspectedExport/bettercordIcon/rowIcon/__r calls, icon pairs."""
    import re
    src = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../patches/src/main/resources/bettercord/bootstrap.js')).read()
    ids = set()
    for pattern in (r'(?<![\w.])(?:inspectedExport|bettercordIcon|bcIcon|rowIcon|global\.__r|serverStore|x)\((\d{2,5}),\s*["\w]',
                    r'(?<![\w.])serverStore\((\d{2,5})\)',
                    r'selectModules\(\[([\d,\s]+)\]', r'\b(\d{3,5})\s*,\s*"[A-Za-z0-9_]+Icon"', r'iconId\s*:\s*(\d{3,5})\b[^}\n]*?"[A-Za-z0-9_]+Icon"', r'targetModules\[(\d+)\]\s*=\s*1',
                    r'INSTRUMENTED_MODULES\s*=\s*new Set\(\[([\d,\s]+)\]\)', r'id\s*[!=]==?\s*(\d{3,5})\b', r'\bcase\s+(\d{4,5})\s*:'):
        for match in re.findall(pattern, src):
            ids.update(int(x) for x in re.findall(r'\d+', match))
    return ids


def write_module_map(out=os.path.join(os.path.dirname(os.path.abspath(__file__)), 'module-map.md')):
    """module-map.md is generated from BOOTSTRAP_MODULES, so the two never disagree."""
    rows = sorted(BOOTSTRAP_MODULES, key=lambda m: m[0])
    lines = ['# Metro modules Bettercord uses', '',
             'Generated by `python3 scripts/hbc/port_check.py --map` from `BOOTSTRAP_MODULES`; edit that list, not this file.',
             'The supported Discord version and bundle hash live in `DiscordPatches.kt` and `HbcPrivacy.kt`.', '',
             '| ID | Source path | Exports checked | Used for |', '|---|---|---|---|']
    lines += [f"| {mid} | {('`' + path + '`') if path else '-'} | {', '.join(exports)} | {desc} |" for mid, path, exports, desc in rows]
    open(out, 'w').write('\n'.join(lines) + '\n')
    print(f"{os.path.relpath(out)}: {len(rows)} modules")


if __name__ == '__main__':
    if '--map' in sys.argv:
        write_module_map(); sys.exit(0)
    sys.exit(main())
