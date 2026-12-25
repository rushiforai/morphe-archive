#!/usr/bin/env python3
"""
Porting & verification assistant for upgrading Fifix to a new Discord Android release.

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
import sys, os, hashlib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hbc import Bundle
from privacy_targets import G

BOOTSTRAP_MODULES = [
    (   17, None, ['AccessibilityInfo', 'Alert', 'AppRegistry', 'Pressable'], 'React Native'),
    (   10, None, ['default'], 'AppStartPerformance (Startup & memory profiler)'),
    (   19, None, ['exports'], 'React'),
    (   81, None, ['pickScale', 'setCustomSourceTransformer', 'addCustomSourceTransformer', 'default'], 'resolveAssetSource (Icon packs)'),
    (1119, None, ['registerAsset', 'getAssetByID'], 'AssetRegistry (Icon packs)'),
    (11307, None, ["default"], "CustomEmojiContent (Sharp emoji corners)"),
    (1630, None, ['default'], 'useSafeAreaInsets (Image zoom)'),
    (5887, None, ['default'], 'ActionSheetContext (Image zoom)'),
    ( 27, None, ['enableIntersectionObserverByDefault', 'enableMutationObserverByDefault'], 'RN Environment setup'),
    (  328, None, ['displayName', 'getSize', 'prefetch', 'resolveAssetSource', 'default'], 'RN.Image (Icon packs)'),
    (  414, None, ['Pressable', 'android_disableSound'], 'Chat Picker Pressable'),
    (  510, '../discord_common/js/packages/storage/Storage.tsx', ['Storage'], 'Storage (hasLoaded gate for Account switcher)'),
    (  572, None, ['default', 'DispatchBand', 'STORAGE_KEY_LOG_DISPATCHES'], 'Flux Dispatcher instance (578 is only the class)'),
    (  575, '../discord_common/js/packages/tokens/native.tsx', ['default', 'Theme', 'RawColor'], 'Theme tokens'),
    (  577, '../discord_common/js/packages/tokens/colors/generated/native/generated-definitions.tsx', ['_private', 'SemanticColors'], 'SemanticColors'),
    (578, '../discord_common/js/packages/tokens/colors/generated/native/experiment-definitions.tsx', ['_private', 'SemanticColorExperiments'], 'SemanticColorExperiments (Custom themes: experiment overrides win over SemanticColors)'),
    (579, '../discord_common/js/packages/tokens/colors/generated/raw-color-definitions.tsx', ['_private', 'RawColors'], 'RawColors'),
    (1072, None, ['A11Y_RUNTIME_VIOLATION', 'ACCOUNT_SCHEDULED_FOR_DELETION', 'MessageTypesSets', 'Endpoints'], 'Discord Constants'),
    ( 1083, '../discord_common/js/shared/Constants.tsx', ['PRIMARY_NORMAL', 'PRIMARY_NORMAL_ITALIC', 'PRIMARY_MEDIUM'], 'Permissions constant'),
    (1098, '../discord_common/js/shared/lib/TokenManager.tsx', ['init', 'getAnalyticsToken', 'getToken'], 'TokenManager'),
    (1099, 'modules/routing/router_utils.tsx', ['shouldNavigate', 'transitionTo', 'transitionToGuild'], 'NavigationUtils'),
    ( 1113, 'intl/index.native.tsx', ['intl', 'getSystemLocale', 'getAvailableLocales'], 'Intl / Locale strings'),
    (1149, '../discord_common/js/packages/rtn-codegen/js/NativeFileModule.tsx', ['default'], 'NativeFileModule'),
    (1190, 'design/void/Button/native/Button.tsx', ['ButtonColors'], 'ButtonColors (red confirm on risky features)'),
    (1192, 'modules/user_settings/ThemeStore.tsx', ['default', 'UNSET', 'SET'], 'ThemeStore'),
    (1251, None, ['murmur', 'noConflict'], 'MurmurHashV3'),
    (1285, '../discord_common/js/packages/http-utils/HTTPUtils.tsx', ['INVALID_FORM_BODY_ERROR_CODE', 'convertSkemaError', 'stringifyErrors', 'HTTP'], 'HTTPUtils'),
    (1350, '../discord_common/js/packages/analytics-utils/getSuperProperties.tsx', ['browser_user_agent', 'browser_version', 'os_version'], 'SuperProperties'),
    (1353, '../discord_common/js/packages/analytics-utils/getOSVersionProperties.tsx', ['getNativeOSVersionProperties', 'os_sdk_version'], 'OSVersionProperties'),
    (1404, 'modules/user/UserStoreUtils.tsx', ['isStaffEnv', 'isStaffEnvRawData', 'getEnv'], 'UserStoreUtils.isStaffEnv (Unlock Discord experiments)'),
    (1388, 'stores/UserStore.tsx', ['default', 'users', 'ASSISTANT_WUMPUS_VOICE_USER'], 'UserStore'),
    ( 1414, 'utils/AvatarUtils.tsx', ['default'], 'AvatarUtils'),
    (1502, 'design/components/Navigator/native/useNavigation.native.tsx', ['useNavigation', 'useNativeStackNavigation', 'useStackNavigation'], 'useStackNavigation'),
    (2120, 'stores/native/AppStateStore.tsx', ['default'], 'AppStateStore'),
    (5155, 'stores/ChannelStore.tsx', ['Basic', 'Full', 'default'], 'ChannelStore'),
    (5177, 'stores/GuildStore.tsx', ['default'], 'GuildStore'),
    (5209, 'stores/SelectedChannelStore.tsx', ['default', 'findFirstVoiceChannelId', 'handleConnectionOpen'], 'SelectedChannelStore (Hidden channels never opens a locked channel by itself)'),
    (5212, 'stores/GuildRoleStore.tsx', ['default', 'getNumRoles'], 'GuildRoleStore'),
    (5218, 'stores/GuildMemberStore.tsx', ['GUILD', 'USER', 'default'], 'GuildMemberStore'),
    (2189, 'modules/user_settings/LocaleStore.tsx', ['default'], 'LocaleStore'),
    (5236, 'stores/GuildChannelStore.tsx', ['default', 'GUILD_SELECTABLE_CHANNELS_KEY', 'GUILD_VOCAL_CHANNELS_KEY'], 'GuildChannelsStore'),
    (5238, 'stores/PermissionStore.tsx', ['default'], 'PermissionStore'),
    (5239, 'modules/lurker_mode/LurkingStore.tsx', ['default'], 'LurkingStore'),
    (5245, 'modules/app_channels/AppChannelPermissions.tsx', ['APP_CHANNEL_MINIMUM_BOT_PERMISSIONS', 'SWAP_APP_CHANNEL_APPLICATION_PERMISSION_LIST', 'SWAP_APP_CHANNEL_APPLICATION_PERMISSIONS'], 'computePermissions'),
    (5248, 'stores/RelationshipStore.tsx', ['default'], 'RelationshipStore'),
    (2174, 'utils/PremiumUtils.tsx', ['BUNDLE', 'TIER_0', 'TIER_1'], 'PremiumUtils'),
    (2135, None, ['getVoiceEngine'], 'VoiceEngine (Mobile screenshare fix)'),
    (5243, None, ['computePermissions'], 'PermissionUtils.computePermissions (Permissions viewer)'),
    ( 6061, None, ['default'], 'RTCConnectionStore (Call timer & screenshare bgKeepAlive guard)'),
    (6817, None, ['canStreamInChannel'], 'StreamPermissionUtils (Mobile screenshare)'),
    (8085, None, ['ImageIcon'], 'ImageIcon'),
    (7653, None, ['handleClick'], 'LinkUtils.handleClick (Open Spotify links in app)'),
    (12635, None, ['canForwardMessage', 'useCanForwardMessage'], 'ForwardUtils (Forward anywhere)'),
    (12578, None, ['SlashBoxIcon'], 'SlashBoxIcon (Clean channels)'),
    (12688, None, ['openUrl', 'canOpenSpotifyUrl'], 'SpotifyUtils (Open Spotify links in app)'),
    (12979, None, ['getVideoPermission'], 'useHasVideoPermission (Mobile screenshare)'),
    (12983, None, ['startStream', 'tryStartScreenShare'], 'useScreenshareUtils (Mobile screenshare fix)'),
    (15636, None, ['VideoGuardExperiment'], 'VideoGuardExperiment (Unlock stream quality)'),
    (16103, None, ['VoiceChannelHeader'], 'VoiceChannelHeader (Live voice call timer)'),
    (14665, None, ['default'], 'OnGoingCallTimer (Live voice call timer)'),
    (19201, None, ['canSetVoiceChannelStatus'], 'VoiceChannelStatusPermissions (Voice channel status editor)'),
    (6005, 'modules/toast/native/ToastActionCreators.tsx', ['default'], 'ToastActionCreators'),
    (6009, 'design/components/Icon/native/BaseIconImage.tsx', ['BaseIconImage'], 'BaseIconImage (Icon packs)'),
    (5323, '../discord_common/js/packages/design/components/ThemeContextProvider/ThemeContext.tsx', ['createThemedContext', 'useThemeContext', 'FALLBACK_THEME_CONTEXT_VALUE'], 'ThemeContext'),
    (5324, '../discord_common/js/packages/design/components/ThemeContextProvider/ThemeContextProvider.tsx', ['ThemeContextProvider'], 'ThemeContextProvider (Custom themes re-keys the server list and DMs too)'),
    (5330, 'modules/client_themes/ClientThemesBackgroundStore.tsx', ['default'], 'ClientThemesBackgroundStore (Unlock Nitro themes)'),
    (5482, 'modules/main_tabs_v2/helpers/NavigationRouteUtils.native.tsx', ['navigateToChannel', 'navigateToRootTab', 'pushModal', 'popModal'], 'ModalAPI'),
    (5483, 'modules/main_tabs_v2/RootNavigationRef.native.tsx', ['getRootNavigationRef'], 'RootNavigationRef'),
    (5526, 'stores/GuildMemberCountStore.tsx', ['default', 'getMemberCount', 'getOnlineCount'], 'GuildMemberCountStore'),
    (7767, 'modules/auth/native/components/Login.tsx', ['default', 'LinkButton'], 'Login: Add account screen (Account switcher)'),
    (7930, 'design/components/Icon/native/redesign/generated/CircleCheckIcon.tsx', ['CircleCheckIcon'], 'CircleCheckIcon'),
    (7629, 'design/components/Icon/native/redesign/generated/CircleXIcon.tsx', ['CircleXIcon'], 'CircleXIcon'),
    (6027, 'design/components/Icon/native/redesign/generated/CircleInformationIcon.tsx', ['CircleInformationIcon'], 'CircleInformationIcon'),
    (7855, 'design/components/Icon/native/redesign/generated/EnvelopeIcon.tsx', ['EnvelopeIcon'], 'EnvelopeIcon'),
    (6008, 'design/components/Icon/native/redesign/generated/FriendsIcon.tsx', ['FriendsIcon'], 'FriendsIcon'),
    (6013, 'design/components/Icon/native/redesign/generated/UserPlusIcon.tsx', ['UserPlusIcon'], 'UserPlusIcon'),
    (15723, 'design/components/Icon/native/redesign/generated/NewUserIcon.tsx', ['NewUserIcon'], 'NewUserIcon (Create a new account)'),
    (6019, 'design/components/Icon/native/redesign/generated/LinkIcon.tsx', ['LinkIcon'], 'LinkIcon'),
    (6021, 'design/components/Icon/native/redesign/generated/SendMessageIcon.tsx', ['SendMessageIcon'], 'SendMessageIcon (preview message bar)'),
    (6023, 'design/components/Icon/native/redesign/generated/CopyIcon.tsx', ['CopyIcon'], 'CopyIcon'),
    (6025, 'design/components/Icon/native/redesign/generated/DownloadIcon.tsx', ['DownloadIcon'], 'DownloadIcon'),
    (6030, 'design/components/Icon/native/redesign/generated/TrashIcon.tsx', ['TrashIcon'], 'TrashIcon'),
    (5542, 'modules/action_sheet/native/ActionSheetActionCreators.tsx', ['default', 'ACTION_SHEET_HEIGHT_HALF', 'ACTION_SHEET_HEIGHT_EXPANDED'], 'ActionSheetActionCreators'),
    (5544, 'modules/haptics/HapticUtils.native.tsx', ['HapticFeedbackTypes', 'triggerHapticFeedback'], 'HapticUtils'),
    (5545, 'modules/haptics/HapticFeedbackTypes.tsx', ['IMPACT_LIGHT', 'IMPACT_MEDIUM', 'SELECTION', 'default'], 'HapticFeedbackTypes'),
    (7428, 'design/void/Pressables/native/Pressables.tsx', ['PressableOpacity'], 'PressableOpacity (translate bar, #82)'),
    (5919, 'design/components/Text/native/Text.tsx', ['TextStyleSheet', 'Text', 'Heading'], 'Design Text'),
    (5306, 'design/components/Styles/native/createStyles.tsx', ['experimental_createToken', 'createStyles', 'createLegacyClassComponentStyles'], 'createStyles'),
    (7015, 'stores/ReadStateStore.tsx', ['IS_GUILD_CHANNEL', 'IS_THREAD', 'IS_MENTION_LOW_IMPORTANCE'], 'ReadStateStore'),
    (6063, 'stores/SessionsStore.tsx', ['default'], 'SessionsStore'),
    (6058, 'stores/PresenceStore.tsx', ['default', 'sortActivity'], 'PresenceStore'),
    (5944, 'modules/channel/useChannelName.tsx', ['default', 'computeDefaultGroupDmNameFromUserIds', 'computeDefaultGroupDmName'], 'ChannelNameUtils'),
    (6949, 'modules/read_states/ReadStateConstants.tsx', ['CHANNEL', 'GUILD_EVENT', 'NOTIFICATION_CENTER'], 'ReadStateTypes'),
    (6362, 'stores/MessageStore.tsx', ['default'], 'MessageStore'),
    (6744, 'modules/messages/isMessageMentioned.tsx', ['isRawMessageMentioned', 'isMentioned', 'mention_roles'], 'isMessageMentioned (Message highlights: role mentions)'),
    (6364, 'modules/messages/MessageRecordUtils.tsx', ['createMessageRecord', 'updateServerMessage', 'updateMessageRecord'], 'MessageRecordUtils'),
    (6327, 'design/components/Stack/native/Stack.native.tsx', ['Stack'], 'Stack'),
    (5926, 'design/components/Button/native/Button.native.tsx', ['Button'], 'Button'),
    (6946, 'stores/SortedGuildStore.tsx', ['default', 'GuildsNodeType', 'insertUnsortedGuilds'], 'SortedGuildStore'),
    (6961, '../discord_common/js/shared/shared-constants/AdCreativeType.tsx', ['INVALID', 'QUEST', 'QUEST_HOME_HERO'], 'AdCreativeType'),
    (6969, 'modules/emojis/EmojiStore.tsx', ['Unloaded', 'Loading', 'Loaded'], 'EmojiStore'),
    (6970, 'modules/emojis/RawGuildEmojiStore.tsx', ['default', 'getGuildEmojis'], 'RawGuildEmojiStore'),
    (7010, 'modules/stickers/StickersStore.tsx', ['Unloaded', 'Loaded', 'default'], 'StickersStore'),
    (7011, 'modules/stickers/GuildStickersStore.tsx', ['default', 'getStickersByGuildId'], 'GuildStickersStore'),
    ( 6907, 'actions/GuildActionCreators.tsx', ['default', 'requestMembersById', 'deleteGuild', 'joinGuild', 'transitionToGuildSync'], 'GuildActionCreators (Preview servers without joining: joinGuild lurker)'),
    ( 1495, 'utils/native/ImageUtils.tsx', ['default', 'getMobileOptimizedSrc', 'getSrcWithWidthAndHeight'], 'ImageUtils (Load full-quality images)'),
    (8633, 'modules/media_viewer/native/MediaSourceUtil.tsx', ['extractMediaFromAttachment', 'extractMediaFromEmbed', 'extractMediaFromMessageComponents', 'extractMediaSourcesFromMessage', 'extractMediaSourcesFromEmbed', 'extractMediaSourcesFromComponent'], 'MediaSourceUtil (Load full-quality images)'),
    (16899, 'modules/notifications/native/NotificationTokenManager.tsx', ['default'], 'NotificationTokenManager'),
    (17581, 'design/components/Icon/native/redesign/generated/FullscreenEnterIcon.tsx', ['FullscreenEnterIcon'], 'FullscreenEnterIcon (Load full-quality images)'),
    (8137, 'actions/RelationshipActionCreators.tsx', ['default', 'removeFriend', 'removeRelationship'], 'RelationshipActionCreators (Alert when you\'re removed)'),
    (8404, 'modules/guild_settings/GuildSettingsActionCreators.tsx', ['default', 'leaveGuild', 'deleteGuild'], 'GuildSettingsActionCreators (Alert when you\'re removed)'),
    (8405, 'modules/guild_settings/GuildSettingsStore.tsx', ['default', 'EMPTY_METADATA'], 'GuildSettingsStore (Edit servers locally: imports the real GuildStore)'),
    (20437, 'modules/guild_settings/native/GuildSettingsModal.tsx', ['default'], 'Native settings modal (experimental server viewer lifecycle)'),
    (20438, 'modules/guild_settings/native/GuildSettingsModalLanding.tsx', ['default'], 'GuildSettingsModalLanding (Edit servers locally: imports the real GuildStore)'),
    (6947, 'stores/GuildAvailabilityStore.tsx', ['default', 'isUnavailable'], 'GuildAvailabilityStore (Alert when you\'re removed)'),
    ( 6259, 'actions/native/AlertActionCreators.tsx', ['default'], 'AlertActionCreators'),
    (6344, 'modules/markup/MarkupChannelMentionRule.tsx', ['default', 'getChannel', 'parseChannel'], 'MarkupChannelMentionRule'),
    (8160, 'design/components/Icon/native/redesign/generated/WarningIcon.tsx', ['WarningIcon'], 'WarningIcon (Risky chip)'),
    (8069, 'design/components/Icon/native/redesign/generated/ChatIcon.tsx', ['ChatIcon'], 'ChatIcon'),
    (8071, 'design/components/Icon/native/redesign/generated/ThreadIcon.tsx', ['ThreadIcon'], 'ThreadIcon (preview channel header)'),
    (8076, 'design/components/Icon/native/redesign/generated/TextLockIcon.tsx', ['TextLockIcon'], 'TextLockIcon'),
    (8078, 'design/components/Icon/native/redesign/generated/TextIcon.tsx', ['TextIcon'], 'TextIcon'),
    (8085, 'design/components/Icon/native/redesign/generated/ImageIcon.tsx', ['ImageIcon'], 'ImageIcon'),
    (7436, 'design/components/Icon/native/redesign/generated/GroupIcon.tsx', ['GroupIcon'], 'GroupIcon'),
    (8087, 'design/components/Icon/native/redesign/generated/AtIcon.tsx', ['AtIcon'], 'AtIcon'),
    (8092, 'design/components/Icon/native/redesign/generated/LockIcon.tsx', ['LockIcon'], 'LockIcon'),
    (8101, 'design/components/Icon/native/redesign/generated/AppsIcon.tsx', ['AppsIcon'], 'AppsIcon'),
    (6919, 'design/components/Icon/native/redesign/generated/ClipboardListIcon.tsx', ['ClipboardListIcon'], 'ClipboardListIcon'),
    (7733, 'design/components/TableRow/native/TableCheckboxRow.native.tsx', ['TableCheckboxRow'], 'TableCheckboxRow'),
    (7443, 'design/components/TableRow/native/TableRow.native.tsx', ['Icon', 'Arrow', 'TrailingText'], 'TableRow'),
    (7445, 'design/components/Card/native/Card.native.tsx', ['Card', 'InternalCard'], 'Card'),
    (7455, 'design/components/TableRow/native/TableRowIcon.native.tsx', ['TableRowIcon'], 'TableRowIcon'),
    (7497, 'design/components/Icon/native/redesign/generated/ArrowLargeLeftIcon.tsx', ['ArrowLargeLeftIcon'], 'ArrowLargeLeftIcon (preview channel header)'),
    (7549, 'design/components/Icon/native/redesign/generated/XSmallIcon.tsx', ['XSmallIcon'], 'XSmallIcon'),
    (7747, 'design/components/TableRow/native/TableRadioRow.native.tsx', ['TableRadioRow'], 'TableRadioRow'),
    (7745, 'design/components/TableRow/native/TableRadioGroup.native.tsx', ['TableRadioGroupContext', 'TableRadioGroup'], 'TableRadioGroup'),
    (7746, 'design/components/TableRow/native/TableRowGroup.native.tsx', ['TableRowGroupTitle', 'TableRowGroup'], 'TableRowGroup'),
    (5560, None, ['BottomSheetScrollView', 'BottomSheetFlatList', 'BottomSheetModal'], '@gorhom/bottom-sheet (Server info sheet scrolling)'),
    ( 5588, None, ['LegacyScrollView', 'LegacyFlatList', 'LegacyTextInput'], 'react-native-gesture-handler GestureComponents (View raw data sideways scrolling)'),
    (7619, 'design/components/TextInput/native/TextInput.native.tsx', ['TextInput'], 'TextInput'),
    (7240, 'stores/views/PrivateChannelSortStore.tsx', ['default'], 'PrivateChannelSortStore (Read all, more than 20 unread DMs)'),
    (7784, 'design/components/Icon/native/redesign/generated/KeyIcon.tsx', ['KeyIcon'], 'KeyIcon'),
    (7786, 'design/components/Icon/native/redesign/generated/MobilePhoneIcon.tsx', ['MobilePhoneIcon'], 'MobilePhoneIcon'),
    (7633, 'design/components/Icon/native/redesign/generated/EyeSlashIcon.tsx', ['EyeSlashIcon'], 'EyeSlashIcon'),
    (7635, 'design/components/Icon/native/redesign/generated/EyeIcon.tsx', ['EyeIcon'], 'EyeIcon'),
    (7825, 'design/components/Search/native/SearchBar.native.tsx', ['SearchBar'], 'SearchBar'),
    (7826, 'design/components/Icon/native/redesign/generated/MagnifyingGlassIcon.tsx', ['MagnifyingGlassIcon'], 'MagnifyingGlassIcon'),
    (7874, 'actions/ReadStateActionCreators.tsx', ['ack', 'ackCategory', 'ackChannel'], 'ReadStateActionCreators'),
    (7893, 'modules/guild_settings/GuildRoleMemberActionCreators.tsx', ['fetchMemberCounts', 'requestMembersForRole'], 'Read-only role member request (server settings viewer)'),
    (7894, 'modules/emojis/native/Emoji.tsx', ['default'], 'Emoji'),
    (7897, 'design/components/Icon/native/redesign/generated/CheckmarkSmallIcon.tsx', ['CheckmarkSmallIcon'], 'CheckmarkSmallIcon'),
    (7913, 'design/components/Sheet/native/BottomSheetTitleHeader.native.tsx', ['BottomSheetTitleHeader'], 'BottomSheetTitleHeader'),
    ( 7946, None, ['Clipboard', 'Platform', 'addListener'], 'Clipboard'),
    (7948, 'modules/action_sheet/native/showSimpleActionSheet.tsx', ['showSimpleActionSheet'], 'SimpleActionSheet'),
    (7952, 'design/components/Sheet/native/ActionSheetCloseButton.native.tsx', ['ActionSheetCloseButton'], 'ActionSheetCloseButton'),
    (7954, 'design/components/TableRow/native/TableSwitchRow.native.tsx', ['TableSwitchRow'], 'TableSwitchRow'),
    (7955, 'design/components/Forms/native/FormSwitch.native.tsx', ['FormSwitch'], 'FormSwitch'),
    (7951, 'design/components/Sheet/native/ActionSheet.native.tsx', ['ActionSheet'], 'ActionSheet'),
    (7963, 'design/components/Icon/native/redesign/generated/ChevronSmallRightIcon.tsx', ['ChevronSmallRightIcon'], 'ChevronSmallRightIcon'),
    (12528, 'actions/GuildSubscriptionsActionCreators.tsx', ['subscribeGuild'], 'GuildSubscriptionsActionCreators'),
    (7225, 'modules/stickers/StickerSendability.tsx', ['SENDABLE', 'SENDABLE_WITH_PREMIUM', 'NONSENDABLE'], 'StickerUtils'),
    (10569, 'design/components/Icon/native/redesign/generated/SettingsIcon.tsx', ['SettingsIcon'], 'SettingsIcon'),
    (8604, 'modules/user_settings/core/native/openUserSettings.tsx', ['openUserSettings'], 'UserSettingsActionCreators'),
    (8660, 'actions/MessageActionCreators.tsx', ['default'], 'MessageActionCreators'),
    (6890, 'utils/native/PrivateChannelCallUtils.tsx', ['openGuildVoiceModal', 'navigateToVoiceChannel', 'openChannelCallModal'], 'PrivateChannelCallUtils (Hidden channels asks before a locked voice channel opens)'),
    (10205, 'modules/icymi/ICYMIStore.tsx', ['ICYMIStore'], 'ICYMIStore (Hidden channels keeps its real VIEW_CHANNEL answers)'),
    (10234, 'modules/media_viewer/native/MobileMediaViewerShareExperiment.tsx', ['getMobileMediaViewerShareExperimentEnabled', 'useMobileMediaViewerShareExperimentEnabled'], 'MobileMediaViewerShareExperiment (Share media as file)'),
    (16215, 'modules/guilds_bar/GuildMediaStateStore.tsx', ['GuildMediaStateStore'], 'GuildMediaStateStore (Hidden channels keeps its real VIEW_CHANNEL answers)'),
    (18786, 'modules/main_tabs_v2/native/shared_components/happening_now/useHappeningNowData.tsx', ['HappeningNowItem', 'MemberListRowTypes'], 'useHappeningNowData (Hidden channels keeps its real VIEW_CHANNEL answers)'),
    (7029, 'modules/guild_scheduled_events/GuildScheduledEventStore.tsx', ['default', 'getGuildScheduledEventsForGuild'], 'GuildScheduledEventStore'),
    (8731, 'modules/guild_sidebar/ChannelListState.tsx', ['CannotShow', 'DoNotShow', 'WouldShowIfUncollapsed'], 'useGuildChannelsList'),
    (7060, 'stores/GuildReadStateStore.tsx', ['default'], 'GuildReadStateStore'),
    (8786, 'modules/messages/MessageParser.tsx', ['default', 'parseAndRebuild', 'createParserState'], 'MessageParser'),
    (8793, 'modules/chat/SlowmodeUtils.tsx', ['canBypassSlowmode', 'canBypassSlowmodeHelper', 'useCanBypassSlowmode'], 'SlowmodeUtils'),
    (8804, 'modules/quests/utils/QuestDataUtils.tsx', ['THIRTY_DAYS_MS', 'earnedDecisionIsValid', 'findQuestOrReplacement'], 'QuestDataUtils'),
    (8808, 'modules/quests/QuestStore.tsx', ['default'], 'QuestStore'),
    (8817, 'modules/quests/utils/QuestServerUtils.tsx', ['isQuestWithKnownConfigVersion', 'questConfigFromServer', 'questUserStatusFromServer'], 'questUserStatusFromServer'),
    ( 8846, 'utils/UploadUtils.tsx', ['MAX_TOTAL_ATTACHMENT_SIZE', 'MAX_TOTAL_ATTACHMENT_SIZE_1GB', 'MAX_TOTAL_ATTACHMENT_SIZE_MB'], 'AttachmentUtils'),
    (10509, 'modules/main_tabs_v2/native/tabs/you/YouBannerDecorations.tsx', ['default'], 'YouBannerDecorations (Hide extra buttons: profile pill)'),
    ( 8857, 'modules/foreground_service/mobile/ForegroundServiceManager.android.tsx', ['default'], 'ForegroundServiceManager'),
    (8873, 'lib/uploader/CloudUpload.tsx', ['NOT_STARTED', 'STARTED', 'UPLOADING'], 'CloudUpload'),
    (8889, 'modules/media_uploads/native/VideoUploadUtils.tsx', ['calculateOptimalBitrate', 'calculateTargetDimensions', 'canSkipVideoTranscode'], 'VideoUploadUtils (Compress big files: video bitrate and size)'),
    (8890, 'modules/media_uploads/UploadLimits.tsx', ['FREE_UPLOAD_LIMIT_BYTES', 'getEffectiveUploadLimit'], 'UploadLimits (Compress big files)'),
    (8892, 'modules/media_uploads/ImageEncodingLadder.tsx', ['getAdaptiveImageCompressionQuality'], 'ImageEncodingLadder (Send original quality: HEIC quality)'),
    (8900, 'lib/uploader/UploadTargets.tsx', ['getUploadTarget'], 'UploadTargets (Compress big files: the limit for this chat)'),
    ( 9025, 'lib/uploader/native/getPreCompressionFileSize.tsx', ['getPreCompressionFileSize'], 'getPreCompressionFileSize (Compress big files: size gate)'),
    (13319, 'design/components/Icon/native/redesign/generated/FileUpIcon.tsx', ['FileUpIcon'], 'FileUpIcon (Compress big files)'),
    (10856, 'design/components/Icon/native/redesign/generated/MusicIcon.tsx', ['MusicIcon'], 'MusicIcon (Compress big files)'),
    (8899, 'lib/uploader/native/CloudUploaderUtils.tsx', ['default', 'prepareMessagePayload', 'getUploadPayload'], 'CloudUploaderUtils (Anonymous file names)'),
    (9102, 'design/components/Icon/native/redesign/generated/PhoneCallIcon.tsx', ['PhoneCallIcon'], 'PhoneCallIcon'),
    (9125, 'design/components/Icon/native/redesign/generated/PaperIcon.tsx', ['PaperIcon'], 'PaperIcon'),
    (9142, 'design/components/Icon/native/redesign/generated/ThumbsUpIcon.tsx', ['ThumbsUpIcon'], 'ThumbsUpIcon'),
    (7420, 'design/components/Icon/native/redesign/generated/MoreHorizontalIcon.tsx', ['MoreHorizontalIcon'], 'MoreHorizontalIcon (preview server header)'),
    (9159, 'modules/messages/native/renderer/RowGenerator.tsx', ['default'], 'RowGenerator'),
    (9196, 'modules/double_tap_to_react/native/DoubleTapToReactUtils.tsx', ['getFallbackDoubleTapDisambiguatedEmoji', 'reactionEmojiFromSettingsValue', 'disambiguatedEmojiFromSettingsValue'], 'DoubleTapToReactUtils'),
    (9203, 'modules/replies/canReplyToMessage.tsx', ['useCanReplyToMessage', 'canReplyToMessage'], 'canReplyToMessage'),
    (8476, 'modules/user_profile/native/showUserProfileActionSheet.tsx', ['default', 'showUserProfileActionSheet'], 'showUserProfileActionSheet'),
    (7350, 'actions/UserActionCreators.tsx', ['fetchCurrentUser', 'acceptAgreements', 'setFlag'], 'UserActionCreators'),
    (7606, 'design/components/Icon/native/redesign/generated/PlayIcon.tsx', ['PlayIcon'], 'PlayIcon (preview Watch button)'),
    (12318, 'design/components/Icon/native/redesign/generated/PauseIcon.tsx', ['PauseIcon'], 'PauseIcon (preview player)'),
    (8393, 'design/components/Icon/native/redesign/generated/LinkExternalSmallIcon.tsx', ['LinkExternalSmallIcon'], 'LinkExternalSmallIcon'),
    (9436, 'design/components/Icon/native/redesign/generated/NitroWheelIcon.tsx', ['NitroWheelIcon'], 'NitroWheelIcon'),
    (10409, 'design/components/Icon/native/redesign/generated/ReactionIcon.tsx', ['ReactionIcon'], 'ReactionIcon'),
    (9521, 'design/components/Icon/native/redesign/generated/TagIcon.tsx', ['TagIcon'], 'TagIcon'),
    (8163, 'design/components/Icon/native/redesign/generated/GlobeEarthIcon.tsx', ['GlobeEarthIcon'], 'GlobeEarthIcon'),
    (11638, 'design/components/Icon/native/redesign/generated/PollsIcon.tsx', ['PollsIcon'], 'PollsIcon (Hide extra buttons)'),
    (11642, 'modules/media_keyboard/native/components/MediaKeyboardBottomSheetActions.tsx', ['default'], 'MediaKeyboardBottomSheetActions (Hide extra buttons: attach menu)'),
    (10565, 'design/components/Icon/native/redesign/generated/ShopIcon.tsx', ['ShopIcon'], 'ShopIcon (Hide extra buttons)'),
    (12116, 'design/components/Icon/native/redesign/generated/QuoteIcon.tsx', ['QuoteIcon'], 'QuoteIcon'),
    (12289, 'design/components/Icon/native/redesign/generated/ShareIcon.tsx', ['ShareIcon'], 'ShareIcon (Share media as file)'),
    ( 7399, 'modules/oauth2/native/OAuth2AuthorizeModal.tsx', ['default'], 'OAuth2AuthorizeModal'),
    (7438, 'design/components/Icon/native/redesign/generated/GameControllerIcon.tsx', ['GameControllerIcon'], 'GameControllerIcon'),
    (10939, 'design/components/Icon/native/redesign/generated/ServerIcon.tsx', ['ServerIcon'], 'ServerIcon'),
    (13310, 'design/components/Icon/native/redesign/generated/RefreshIcon.tsx', ['RefreshIcon'], 'RefreshIcon'),
    (13188, 'design/components/Icon/native/redesign/generated/ImagePlusIcon.tsx', ['ImagePlusIcon'], 'ImagePlusIcon'),
    (10920, 'design/components/Icon/native/redesign/generated/ArrowSmallRightIcon.tsx', ['ArrowSmallRightIcon'], 'ArrowSmallRightIcon'),
    (11157, 'modules/messages/useMessageMaxLength.tsx', ['default', 'getMaxMessageLength'], 'useMessageMaxLength'),
    (11156, 'modules/forums/native/composer/ForumComposer.tsx', ['default'], 'ForumComposer (Send long messages keeps the real limit)'),
    (15662, 'modules/scheduled_messages/native/ScheduledMessageEditContentModal.tsx', ['default'], 'ScheduledMessageEditContentModal (Send long messages keeps the real limit)'),
    (11179, 'modules/app_icons/native/AppIconConstants.tsx', ['getDefaultIcon', 'getOfficialAlternateIcons', 'getLimitedAlternateIcons'], 'AppIconConstants'),
    (10733, 'design/components/Icon/native/redesign/generated/UploadIcon.tsx', ['UploadIcon'], 'UploadIcon'),
    ( 8106, 'design/void/Form/native/index.tsx', ['Form', 'FormArrow', 'FormCheckbox'], 'Form'),
    (11224, 'design/components/Icon/native/redesign/generated/ShieldIcon.tsx', ['ShieldIcon'], 'ShieldIcon'),
    (15961, 'design/components/Icon/native/redesign/generated/ChatSmileIcon.tsx', ['ChatSmileIcon'], 'ChatSmileIcon'),
    (12922, 'lib/pushnotification/PushNotification.tsx', ['default'], 'PushNotification'),
    (8199, '../discord_common/js/packages/rtn-codegen/js/NativePermissionManagerModule.tsx', ['default'], 'NativePermissionManagerModule'),
    (11865, 'modules/chat_input/native/useChatBottomManagerUIStore.tsx', ['default', 'updateChatInputContainerHeight', 'updateShowingAutoComplete'], 'ChatInputHeightContext'),
    (8173, 'design/components/Icon/native/redesign/generated/ShieldUserIcon.tsx', ['ShieldUserIcon'], 'ShieldUserIcon'),
    (10996, 'design/components/Icon/native/redesign/generated/BellIcon.tsx', ['BellIcon'], 'BellIcon'),
    (8457, 'design/components/Icon/native/redesign/generated/CalendarIcon.tsx', ['CalendarIcon'], 'CalendarIcon'),
    (10594, 'modules/voice_panel/native/shared/FormComponents.tsx', ['VoicePanelFormSection', 'MemberRowItem'], 'VoiceChannelMembers'),
    (12295, 'design/components/Icon/native/redesign/generated/DoorExitIcon.tsx', ['DoorExitIcon'], 'DoorExitIcon'),
    (11952, 'design/components/Icon/native/redesign/generated/HandRequestSpeakIcon.tsx', ['HandRequestSpeakIcon'], 'HandRequestSpeakIcon (preview Try it button)'),
    (12992, 'design/components/Icon/native/redesign/generated/ImageSparkleIcon.tsx', ['ImageSparkleIcon'], 'ImageSparkleIcon (Icon packs)'),
    (10074, 'modules/premium/components/native/NitroUpsellButton.tsx', ['default'], 'NitroUpsellButton'),
    (13050, 'design/components/Icon/native/redesign/generated/MicrophoneIcon.tsx', ['MicrophoneIcon'], 'MicrophoneIcon (preview message bar)'),
    (13114, 'design/components/ThemeContextProvider/native/RootThemeContextProvider.native.tsx', ['RootThemeContextProvider', 'DisableCustomTheme'], 'RootThemeContextProvider (Custom themes re-keys its memoized context)'),
    (12004, 'modules/chat/native/ChatViewWrapper.tsx', ['default'], 'ChatViewWrapper'),
    (10994, 'design/components/Icon/native/redesign/generated/BellSlashIcon.tsx', ['BellSlashIcon'], 'BellSlashIcon'),
    (11928, 'design/components/Icon/native/redesign/generated/BellZIcon.tsx', ['BellZIcon'], 'BellZIcon (Banners in Do Not Disturb)'),
    (9554, 'modules/double_tap_to_react/native/DoubleTapReminderToast.tsx', ['maybeShowDoubleTapReminderToast'], 'DoubleTapReminderToast'),
    (5998, 'lib/openURL.tsx', ['default'], 'openURL (Clean tracking links)'),
    (5999, 'modules/links/native/handleURL.tsx', ['default'], 'handleURL (Clean tracking links)'),
    (14114, 'modules/premium/GuildCapUpsellHooks.tsx', ['useShouldShowInlineGuildCapUpsell'], 'GuildCapUpsellHooks (Hide Nitro and Shop upsells)'),
    (8725, 'stores/DraftStore.tsx', ['DraftType', 'default'], 'DraftStore (Selective copy and quote)'),
    (9004, 'actions/DraftActionCreators.tsx', ['default'], 'DraftActionCreators (Selective copy and quote)'),
    (11177, 'modules/premium/roadblocks/native/utils/shouldOpenPremiumUpsellActionSheet.tsx', ['default'], 'shouldOpenPremiumUpsellActionSheet (Hide Nitro and Shop upsells)'),
    (9035, 'modules/premium/roadblocks/native/utils/openPremiumUpsellActionSheet.tsx', ['default', 'PREMIUM_UPSELL_ACTION_SHEET_KEY'], 'openPremiumUpsellActionSheet (Hide Nitro and Shop upsells)'),
    (9571, 'modules/messages/native/burst_reactions/SuperReactionUpsellActionSheet.tsx', ['default'], 'SuperReactionUpsellActionSheet (Hide Nitro and Shop upsells)'),
    (11278, 'modules/emoji_picker/native/components/EmojiPickerPremiumSearchUpsell.tsx', ['PremiumSearchUpsell'], 'EmojiPickerPremiumSearchUpsell (Hide Nitro and Shop upsells)'),
    (11280, 'modules/premium/roadblocks/native/views/PremiumExpressionPickerSearchUpsell.tsx', ['default', 'PREMIUM_EXPRESSION_PICKER_SEARCH_UPSELL_HEIGHT'], 'PremiumExpressionPickerSearchUpsell (Hide Nitro and Shop upsells)'),
    (11281, 'modules/premium/roadblocks/native/hooks/useShowNitroUpsellCallback.tsx', ['default'], 'useShowNitroUpsellCallback (Hide Nitro and Shop upsells)'),
    (11293, 'modules/premium/roadblocks/native/views/PremiumExpressionPickerFeatureUpsell.tsx', ['default'], 'PremiumExpressionPickerFeatureUpsell (Hide Nitro and Shop upsells)'),
    (11917, 'design/components/Icon/native/redesign/generated/BookmarkIcon.tsx', ['BookmarkIcon'], 'BookmarkIcon (Local message bookmarks)'),
    (16619, 'design/void/Avatar/native/Avatar.tsx', ['default', 'AvatarSizes', 'getStatusSize'], 'Avatar (Hide phone badge cutout mask)'),
    (18492, 'modules/collectibles/native/ShopNitroUpsellBanner.tsx', ['default', 'ShopNitroUpsellBanner'], 'ShopNitroUpsellBanner (Hide Nitro and Shop upsells)'),
    (19541, 'modules/group_dm/native/GroupDMNitroUpsellBanner.tsx', ['default'], 'GroupDMNitroUpsellBanner (Hide Nitro and Shop upsells)'),
    ( 5264, 'modules/messages/native/burst_reactions/BurstReactionEffectUtils.tsx', ['useBurstReactionAnimationSource'], 'BurstReactionEffectUtils (Reduce chat animations)'),
    (5911, 'modules/messages/native/burst_reactions/BurstReactionAnimation.tsx', ['default'], 'BurstReactionAnimation (Reduce chat animations)'),
    (6034, 'modules/links/native/BrowserManager.tsx', ['useBrowserManagerSupportsInAppBrowser'], 'BrowserManager (Always open links externally)'),
    (6847, 'modules/age_gate/NSFWContentGate.tsx', ['currentUserCanSeeNSFW', 'userCannotSeeNSFWContent'], 'NSFWContentGate (Bypass NSFW and spoiler gates)'),
    (6848, 'modules/spoiler_channels/SpoilerChannelUtils.tsx', ['shouldShowSpoilerGateForChannelId', 'useShouldShowSpoilerGateForChannelId'], 'SpoilerChannelUtils (Bypass NSFW and spoiler gates)'),
    (7027, 'modules/collectibles/avatar_decorations/useAvatarDecoration.tsx', ['useAvatarDecoration', 'getAvatarDecoration'], 'useAvatarDecoration (Hide profile cosmetics)'),
    (10809, 'modules/user_settings/content_and_social/useNSFWAllowed.tsx', ['useNSFWAllowed'], 'useNSFWAllowed (Bypass NSFW and spoiler gates)'),
    (8634, 'modules/explicit_media_redaction/ObscuredMediaUtils.tsx', ['messageHasObscurableMedia'], 'ObscuredMediaUtils (Bypass NSFW and spoiler gates)'),
    (8409, 'modules/guild_tag/GuildTagUtils.tsx', ['useShouldDisplayGuildTag', 'shouldDisplayGuildTag'], 'GuildTagUtils (Hide profile cosmetics)'),
    (8576, 'modules/collectibles/nameplates/hooks/useNameplate.tsx', ['useNameplate'], 'useNameplate (Hide profile cosmetics)'),
    (8589, 'modules/collectibles/profile_effects/useProfileEffect.tsx', ['default'], 'useProfileEffect (Hide profile cosmetics)'),
    (8624, 'modules/collectibles/avatar_decorations/useAvatarDecorationIfNotExpired.tsx', ['default'], 'useAvatarDecorationIfNotExpired (Hide profile cosmetics)'),
    (8632, 'modules/media_viewer/native/useMediaItemHasSpoiler.tsx', ['useMediaItemHasSpoiler'], 'useMediaItemHasSpoiler (Bypass NSFW and spoiler gates)'),
    (12422, 'modules/messages/computeGlobalSpoilerDisplay.tsx', ['useShouldDisplaySpoilerObscurity'], 'computeGlobalSpoilerDisplay (Bypass NSFW and spoiler gates)'),
    (10654, 'modules/guild_tag/native/GuildTag.tsx', ['default'], 'GuildTag (Hide profile cosmetics)'),
    (14576, 'modules/chat/native/TypingIndicator.tsx', ['default'], 'TypingIndicator (Reduce chat animations)'),
    (14579, 'modules/custom_typing_indicator/CustomTypingIndicatorExperiment.tsx', ['useCustomTypingIndicatorConfig', 'getCustomTypingIndicatorConfig'], 'CustomTypingIndicatorExperiment (Reduce chat animations)'),
    (15638, 'modules/voice_calls/native/ConfirmStartCall.tsx', ['confirmStartCall'], 'ConfirmStartCall (Confirm before calling)'),
    (5134, 'modules/stickers/StickersConstants.tsx', ['ALWAYS_ANIMATE', 'ANIMATE_ON_INTERACTION'], 'StickersConstants (Freeze animated stickers)'),
    (6242, 'utils/StreamQualityUtils.tsx', ['isPremiumResolution', 'isPremiumFPS', 'isPremiumRequirement', 'getPremiumRequirement'], 'StreamQualityUtils (Unlock 1080p/60fps streaming)'),
    (7865, 'modules/guild_onboarding/doGuildOnboarding.native.tsx', ['openAndWaitForOnboarding', 'isOnboardingActiveForGuild'], 'doGuildOnboarding (Skip server onboarding)'),
    (8792, 'stores/SlowmodeStore.tsx', ['default'], 'SlowmodeStore (Bypass client slowmode lock)'),
    (8862, 'stores/MessageReactionsStore.tsx', ['default'], 'MessageReactionsStore (Detailed message reactors)'),
    (8863, 'modules/reactions/ReactionActionCreators.tsx', ['addReaction', 'getReactors'], 'ReactionActionCreators (Detailed message reactors)'),
    (12055, 'modules/relationships/native/BlockConfirmationActionSheet.tsx', ['default'], 'BlockConfirmationActionSheet (Skip block/ignore confirmation)'),
    (12056, 'modules/relationships/native/IgnoreConfirmationActionSheet.tsx', ['default'], 'IgnoreConfirmationActionSheet (Skip block/ignore confirmation)'),
    ( 7311, 'modules/spotify/SpotifyUtils.tsx', ['isSpotifyPremium', 'isSpotifyPlayable', 'ensureSpotifyPremium'], 'SpotifyUtils (Unlock Spotify free features)'),
    (14578, 'modules/chat/useTypingUsersIds.tsx', ['useTypingUserIds'], 'useTypingUserIds (Full typing usernames)'),
    (14664, 'modules/voice_messages/native/VoiceMessageUtils.tsx', ['endAudioRecording'], 'VoiceMessageUtils (Prevent voice note cancel)'),
    (18167, 'modules/user_settings/defs/native/DeveloperModeSetting.tsx', ['default'], 'DeveloperModeSetting (Enhanced Developer Mode)'),
    (10183, 'design/components/Icon/native/redesign/generated/StarIcon.tsx', ['StarIcon'], 'StarIcon'),
    (11335, 'design/components/Icon/native/redesign/generated/BackspaceIcon.tsx', ['BackspaceIcon'], 'BackspaceIcon'),
    (10133, 'modules/quests/QuestActionCreators.tsx', ['SUCCESS', 'UNKNOWN_ERROR', 'fetchCurrentQuests'], 'QuestActionCreators'),
    (10901, 'design/components/Icon/native/redesign/generated/PencilIcon.tsx', ['PencilIcon'], 'PencilIcon'),
    (11339, 'actions/GIFPickerActionCreators.tsx', ['trackSearchStart', 'trackSearchResultViewed', 'search'], 'GIFPickerActionCreators'),
    (11342, 'modules/gif_picker/native/GIFPickerUtils.tsx', ['GIF_HEADER_HEIGHT', 'useFavoriteGIFsMobile', 'GIF_PICKER_ITEM_ESIMTATED_HEIGHT'], 'useFavoriteGIFsMobile'),
    (11344, 'modules/gif_picker/GifPickerUtils.tsx', ['filterFavoriteGIFsByQuery'], 'Favorite GIF search'),
    (11348, 'modules/gif_picker/native/GIFPickerNoResults.tsx', ['default'], 'GIF search empty and failure state'),
    (11351, 'modules/gif_picker/native/GIFPickerItemActionSheet.tsx', ['default'], 'GIF tag editor'),
    (11629, 'design/components/Icon/native/redesign/generated/IdIcon.tsx', ['IdIcon'], 'IdIcon'),
    (11048, 'design/components/Icon/native/redesign/generated/AttachmentIcon.tsx', ['AttachmentIcon'], 'AttachmentIcon'),
    (10581, 'modules/main_tabs_v2/native/shared_components/user_list/UserRow.tsx', ['CALL', 'MESSAGE', 'ACCEPT'], 'UserRow'),
    (10868, 'design/components/Icon/native/redesign/generated/CrownIcon.tsx', ['CrownIcon'], 'CrownIcon'),
    (10898, 'design/components/Icon/native/redesign/generated/UserCircleIcon.tsx', ['UserCircleIcon'], 'UserCircleIcon'),
    (10941, 'design/components/Icon/native/redesign/generated/PlusLargeIcon.tsx', ['PlusLargeIcon'], 'PlusLargeIcon (preview message bar)'),
    (10539, 'design/components/Icon/native/redesign/generated/PinIcon.tsx', ['PinIcon'], 'PinIcon (Icon packs preview)'),
    (11817, 'design/components/Icon/native/redesign/generated/GiftIcon.tsx', ['GiftIcon'], 'GiftIcon'),
    (15469, 'modules/user_profile/native/UserProfilePrimaryInfo.tsx', ['default', 'DisplayName', 'UserTagAndPronouns'], 'UserProfileHeaderName'),
    (10560, 'design/components/Icon/native/redesign/generated/ChevronSmallDownIcon.tsx', ['ChevronSmallDownIcon'], 'ChevronSmallDownIcon (preview channel category)'),
    (15481, 'modules/profile_customization/native/BioText.tsx', ['default'], 'UserProfileBio'),
    (11113, None, ['pick', 'saveDocuments', 'keepLocalCopy', 'errorCodes', 'isErrorWithCode', 'types'], 'DocumentPicker (Backup and restore, 1.16.0)'),
    (11858, 'design/components/Icon/native/redesign/generated/KeyboardIcon.tsx', ['KeyboardIcon'], 'KeyboardIcon'),
    (12356, 'design/components/Icon/native/redesign/generated/ArrowLargeUpIcon.tsx', ['ArrowLargeUpIcon'], 'ArrowLargeUpIcon'),
    (12408, 'modules/settings/native/renderer/SettingBuilders.tsx', ['createToggle', 'createStatic', 'createRoute'], 'createSettingsList'),
    (12461, 'modules/messages/native/MessagesHandlers.tsx', ['MessagesHandlers'], 'MessagesHandlers'),
    (12557, 'design/components/Icon/native/redesign/generated/TimerIcon.tsx', ['TimerIcon'], 'TimerIcon'),
    (11046, 'design/components/Icon/native/redesign/generated/VideoIcon.tsx', ['VideoIcon'], 'VideoIcon'),
    (12633, 'modules/messages/native/long_press/LongPressMessageActionSheet.tsx', ['default'], 'LongPressMessageActionSheet'),
    (12670, 'modules/action_sheet/native/components/EmojiRow.tsx', ['default'], 'EmojiRow (Remove anything: quick reactions in the message menu)'),
    (10268, 'design/components/Icon/native/redesign/generated/ArrowAngleRightUpIcon.tsx', ['ArrowAngleRightUpIcon'], 'ArrowAngleRightUpIcon (Remove anything: Forward)'),
    (10990, 'design/components/Icon/native/redesign/generated/ChatMarkUnreadIcon.tsx', ['ChatMarkUnreadIcon'], 'ChatMarkUnreadIcon (Remove anything: Mark Unread)'),
    (12682, 'design/components/Icon/native/redesign/generated/BookmarkOutlineIcon.tsx', ['BookmarkOutlineIcon'], 'BookmarkOutlineIcon (Remove anything: Bookmark Message)'),
    (8091, 'design/components/Icon/native/redesign/generated/AnnouncementsIcon.tsx', ['AnnouncementsIcon'], 'AnnouncementsIcon (Remove anything: Publish)'),
    (11328, 'design/components/Icon/native/redesign/generated/FlagIcon.tsx', ['FlagIcon'], 'FlagIcon (Remove anything: Report)'),
    (12641, 'modules/messages/native/long_press/LongPressMessageActionSheetUtils.tsx', ['getContextBarCancelReason', 'handleEdit', 'handleCreateThread'], 'LongPressMessageActionSheetUtils'),
    (12654, 'modules/replies/native/replyToMessage.tsx', ['default'], 'replyToMessage'),
    (12673, 'modules/double_tap_to_react/native/DoubleTapEmojiEditNudge.tsx', ['DoubleTapEmojiEditNudge'], 'DoubleTapEmojiEditNudge'),
    (11095, 'design/components/Icon/native/redesign/generated/RetryIcon.tsx', ['RetryIcon'], 'RetryIcon (preview Start over / New people)'),
    (12674, 'design/components/Icon/native/redesign/generated/ArrowAngleLeftUpIcon.tsx', ['ArrowAngleLeftUpIcon'], 'ArrowAngleLeftUpIcon'),
    (12686, 'modules/messages/canEditMessage.tsx', ['default'], 'canEditMessage'),
    (10553, 'design/components/Icon/native/redesign/generated/UserIcon.tsx', ['UserIcon'], 'UserIcon'),
    (14602, 'modules/chat_input/native/useChatInputRefs.tsx', ['default'], 'useChatInputRefs (AI text helper: the open message bar)'),
    (14603, 'actions/TypingActionCreators.tsx', ['default'], 'TypingActionCreators'),
    (12100, 'design/components/Icon/native/redesign/generated/ArrowsUpDownIcon.tsx', ['ArrowsUpDownIcon'], 'ArrowsUpDownIcon'),
    (14646, 'modules/chat_input/native/action_buttons/ChatInputActions.tsx', ['displayName', 'default'], 'ChatInputSendAndGiftButton'),
    (14675, 'components_native/chat/JumpToPresentButton.tsx', ['default'], 'JumpToPresentButton'),
    (14676, 'modules/chat_input/native/ChatFloatingNavButton.tsx', ['default'], 'JumpToPresentPill'),
    (14677, None, ['__packager_asset', 'registerAsset'], 'JumpToPresent arrow asset'),
    (14689, 'modules/double_tap_to_react/native/DoubleTapToReactChatInputBanner.tsx', ['DoubleTapToReactChatInputBanner'], 'DoubleTapToReactChatInputBanner'),
    (14830, 'actions/native/PushNotificationActionCreators.tsx', ['default', 'setPushPermissionState'], 'PushNotificationActionCreators'),
    (14831, 'modules/multi_account/MultiAccountStore.tsx', ['INVALID', 'VALIDATING', 'VALID'], 'MultiAccountStore'),
    (14832, 'modules/multi_account/Constants.tsx', ['YOU_ACCOUNT_ACTION_SHEET', 'CHOOSE_ACCOUNT', 'MANAGE_ACCOUNTS_MODAL'], 'MultiAccountConstants'),
    (14833, 'modules/user/isStaffFromRawUser.tsx', ['default'], 'isStaffFromRawUser'),
    (14835, 'modules/multi_account/MultiAccountActionCreators.tsx', ['validateMultiAccountTokens', 'switchAccount', 'moveAccount'], 'MultiAccountActionCreators'),
    (14849, 'modules/chat_input/native/action_buttons/ChatInputRightActions.tsx', ['displayName', 'default'], 'ChatInputGiftButton'),
    (14885, 'design/components/Icon/native/redesign/generated/ChatWarningIcon.tsx', ['ChatWarningIcon'], 'ChatWarningIcon'),
    (10737, 'design/components/Icon/native/redesign/generated/StickerIcon.tsx', ['StickerIcon'], 'StickerIcon'),
    (10793, 'design/components/Icon/native/redesign/generated/BoostTier1Icon.tsx', ['BoostTier1Icon'], 'BoostTier1Icon'),
    (11071, 'design/components/Icon/native/redesign/generated/WaveformIcon.tsx', ['WaveformIcon'], 'WaveformIcon'),
    (12578, 'design/components/Icon/native/redesign/generated/SlashBoxIcon.tsx', ['SlashBoxIcon'], 'SlashBoxIcon (Clean channel names)'),
    (10528, 'design/components/Icon/native/redesign/generated/MagicWandIcon.tsx', ['MagicWandIcon'], 'MagicWandIcon'),
    (15207, 'modules/media_viewer/native/components/overlay/MediaViewerOverlayButtonFavoriteGIF.tsx', ['default'], 'MediaViewerHeader'),
    (15746, 'modules/user_profile/native/UserProfileActivityVoiceChannelUsers.tsx', ['default'], 'UserProfileActivityVoiceChannelUsers'),
    (15774, 'modules/user_profile/native/UserProfileNote.tsx', ['default'], 'UserProfileNote'),
    (15879, 'modules/user_profile/native/UserProfileContactButtons.tsx', ['default'], 'UserProfileContactButtons'),
    (7988, 'design/components/Button/native/IconButton.native.tsx', ['IconButton'], 'IconButton (Remove anything: Messages header search / new message)'),
    (10866, 'design/components/Icon/native/redesign/generated/XLargeIcon.tsx', ['XLargeIcon'], 'XLargeIcon (Remove anything icon)'),
    (12365, 'design/components/Icon/native/redesign/generated/XSmallBoldIcon.tsx', ['XSmallBoldIcon'], 'XSmallBoldIcon (Remove anything: red X badge)'),
    (13271, 'design/components/Icon/native/redesign/generated/UndoIcon.tsx', ['UndoIcon'], 'UndoIcon (Remove anything: bring everything back)'),
    (9148, 'design/components/ContextMenu/native/ContextMenu.native.tsx', ['ContextMenu'], 'ContextMenu (Remove anything: attach button wrapper)'),
    (14649, 'modules/media_keyboard/native/MediaKeyboardButtonIcon.tsx', ['MediaKeyboardButtonIcon'], 'MediaKeyboardButtonIcon (Remove anything: attach button)'),
    (15675, 'modules/user_profile/native/UserProfileOverflowMenu.tsx', ['default'], 'UserProfileOverflowMenu (Remove anything: profile menu items)'),
    (17060, 'modules/settings/native/renderer/SettingHookHarness.tsx', ['default', 'getCachedSettingTitle', 'getCachedSettingSearchTerms'], 'SettingHookHarness (Remove anything: setting titles)'),
    (17061, 'modules/settings/native/renderer/stores/SettingBlocklistStore.tsx', ['default'], 'SettingBlocklistStore (Remove anything: redraws Settings)'),
    (17218, 'modules/settings/native/renderer/SettingRenderer.tsx', ['GuildSelectDefaultIcon', 'renderSettingItem', 'renderSettingSearchResultItem', 'renderSettingSearchResultPlaceholderItem'], 'SettingRenderer (Remove anything: marks Settings rows)'),
    (14650, 'modules/chat_input/native/action_buttons/ChatInputActionButtonApps.tsx', ['default'], 'ChatInputActionButtonApps (Remove anything: Apps button)'),
    (14654, 'modules/chat_input/native/action_buttons/ChatInputActionButtonGiftOrThread.tsx', ['default'], 'ChatInputActionButtonGiftOrThread (Remove anything: gift/thread button)'),
    (14662, 'modules/chat_input/native/accessories/ChatInputSendButton.tsx', ['default'], 'ChatInputSendButton (Remove anything: canSendVoiceMessage)'),
    (14663, 'modules/voice_messages/native/components/VoiceMessageButton.tsx', ['default'], 'VoiceMessageButton (Remove anything: voice message button)'),
    (15635, 'modules/main_tabs_v2/native/channel/header/PrivateChannelButtons.tsx', ['default'], 'PrivateChannelButtons (Remove anything: DM call / video / search)'),
    (17038, 'components_native/AppContainer.tsx', ['default'], 'AppContainer (Remove anything: removal mode bar)'),
    (18751, 'modules/main_tabs_v2/native/tabs/messages/MessagesHeader.tsx', ['default', 'getMessagesHeaderHeight'], 'MessagesHeader (Remove anything: Messages tab buttons)'),
    (18752, 'modules/main_tabs_v2/native/shared_components/MessageRequestsButton.tsx', ['default'], 'MessageRequestsButton (Remove anything: message requests)'),
    (16479, 'design/components/ContextMenu/native/ContextMenuItem.native.tsx', ['ContextMenuItem'], 'ContextMenuItem (Remove anything: marks profile menu items)'),
    (9149, 'design/components/ContextMenu/native/ContextMenuState.native.tsx', ['hideContextMenu'], 'ContextMenuState (Remove anything: closes the menu before asking)'),
    (7983, 'design/components/SegmentedControl/native/SegmentedControlState.native.tsx', ['useSegmentedControlState'], 'SegmentedControlState (Remove anything: profile tabs)'),
    (11252, 'design/components/SegmentedControl/native/SegmentedControlItem.native.tsx', ['SegmentedControlItem'], 'SegmentedControlItem (Remove anything: marks profile tabs)'),
    (14696, 'modules/channel_list_v2/native/components/GuildSearchAndInvite.tsx', ['default'], 'GuildSearchAndInvite (Remove anything: Search / Invite / Events)'),
    (16417, 'modules/guild_action_sheet/native/components/GuildActionSheetHeader.tsx', ['default'], 'GuildActionSheetHeader (Remove anything: Community Server pill)'),
    (16423, 'modules/guild_action_sheet/native/components/GuildActionSheetTabItems.tsx', ['default'], 'GuildActionSheetTabItems (Remove anything: Boost / Invite / Notifications)'),
    (16350, 'modules/guild_action_sheet/native/components/GuildActionSheetActions.tsx', ['GuildUnreadAction', 'GuildActionSheetSecondaryActions'], 'GuildActionSheetActions (Remove anything: server menu rows)'),
    (16431, 'modules/guild_action_sheet/native/components/GuildActionSheetEmojiSection.tsx', ['default'], 'GuildActionSheetEmojiSection (Remove anything: Server Emoji)'),
    (9981, 'design/components/Icon/native/redesign/generated/BoostGemIcon.tsx', ['BoostGemIcon'], 'BoostGemIcon (Remove anything: Boost button in the server menu)'),
    (13264, 'design/components/Tabs/native/Tabs.native.tsx', ['Tabs'], 'Tabs (Remove anything: profile tab bar)'),
    (13265, 'design/components/Tabs/native/TabItem.native.tsx', ['TabItem'], 'TabItem (Remove anything: marks Activity / Wishlist)'),
    (15872, 'modules/user_profile/native/UserProfileMutuals.tsx', ['default'], 'UserProfileMutuals (Remove anything: mutual servers)'),
    (15480, 'modules/user_profile/native/UserProfileAboutMeCard.tsx', ['default', 'a6XYD9'], 'UserProfileAboutMeCard (Remove anything: Member Since dates)'),
    (7940, 'modules/user_profile/native/UserProfileRolesCard.tsx', ['default'], 'UserProfileRolesCard (Remove anything: Roles)'),
    (15853, 'modules/user_profile/native/UserProfileConnections.tsx', ['UserProfileAccountConnectionsCard'], 'UserProfileConnections (Remove anything: Connections)'),
    (18750, 'modules/main_tabs_v2/native/tabs/messages/useMessagesSpecs.tsx', ['default', 'headerSize'], 'useMessagesSpecs (Remove anything: Messages header closes up)'),
    (18855, 'modules/channel_list_v2/native/RedesignGuildHeader.tsx', ['useRedesignGuildHeaderHeight'], 'RedesignGuildHeader (Remove anything: channel list header closes up)'),
    (14901, 'components_native/chat/ChatBeginningRow.tsx', ['default'], 'ChatBeginningRow (Remove anything: bot DM Mute / Deauthorize / Report Spam)'),
    (13511, 'modules/chat_input/native/accessories/ChatInputExpressionButton.tsx', ['default'], 'ChatInputExpressionButton (Remove anything: emoji button)'),
    ( 9531, 'modules/user_profile/native/UserProfileCustomStatusBubble.tsx', ['default'], 'UserProfileCustomStatusBubble (Remove anything: your status bubble)'),
    (19664, 'modules/user_profile/native/UserProfileYourFriendsCard.tsx', ['default'], 'UserProfileYourFriendsCard (Remove anything: Friends)'),
    (18343, 'modules/virtual_currency/native/BalanceWidgetMenu.tsx', ['default'], 'BalanceWidgetMenu (Remove anything: Orbs Balance)'),
    (18857, 'modules/channel_list_v2/native/components/ChannelListStickyHeader.tsx', ['default'], 'ChannelListStickyHeader (Remove anything: member count / Community)'),
    (19577, 'modules/main_tabs_v2/native/sidebar/details/header_v2/ChannelDetailsNavigationBar.tsx', ['default'], 'ChannelDetailsNavigationBar (Remove anything: details search / mute / settings / more)'),
    (19565, 'modules/search/native/components/tabs/hooks/useSearchSegmentedControlState.tsx', ['useSearchSegmentedControlState'], 'useSearchSegmentedControlState (Remove anything: details tabs)'),
    (12530, 'modules/main_tabs_v2/native/shared_components/user_list/useMemberListAction.tsx', ['default'], 'useMemberListAction (Remove anything: New Group)'),
    (9442, 'design/components/Icon/native/redesign/generated/OrbsIcon.tsx', ['OrbsIcon'], 'OrbsIcon'),
    (8072, 'design/components/Icon/native/redesign/generated/FolderIcon.tsx', ['FolderIcon'], 'FolderIcon'),
    (12552, 'design/components/Icon/native/redesign/generated/ChatPlusIcon.tsx', ['ChatPlusIcon'], 'ChatPlusIcon'),
    (7030, 'modules/message_request/MessageRequestStore.tsx', ['getMessageRequestsCount'], 'MessageRequestStore (Remove anything: message requests count)'),
    (7031, 'modules/message_request/SpamMessageRequestStore.tsx', ['getSpamChannelsCount'], 'SpamMessageRequestStore (Remove anything: message requests count)'),
    (5932, 'design/components/Button/native/ButtonConstants.native.tsx', ['SMALL_BUTTON_HEIGHT'], 'ButtonConstants (Remove anything: header row height)'),
    ( 6050, 'modules/channel_list_v2/native/RedesignChannelListConstants.tsx', ['SEARCH_BAR_MARGIN_BOTTOM'], 'RedesignChannelListConstants (Remove anything: search row margin)'),
    (11739, 'design/components/Icon/native/redesign/generated/ClydeIcon.tsx', ['ClydeIcon'], 'ClydeIcon (Remove anything: Discord join date)'),
    (15643, 'modules/main_tabs_v2/native/channel/header/PrivateChannelHeader.tsx', ['default'], 'PrivateChannelHeader'),
    (15400, 'design/components/Icon/native/redesign/generated/BoostTier3Icon.tsx', ['BoostTier3Icon'], 'BoostTier3Icon'),
    (16119, 'modules/gateway/GatewaySocketSingleton.tsx', ['handleIdentify', 'socket', 'localPresenceState'], 'GatewaySocketSingleton'),
    (16154, 'modules/gateway/PauseGatewaySocket.tsx', ['getIsPaused', 'setIsPaused'], 'PauseGatewaySocket'),
    (16258, 'stores/PrivateChannelReadStateStore.tsx', ['default'], 'PrivateChannelReadStateStore'),
    (7058, 'modules/message_request/MessageRequestUtils.tsx', ['filterOutMessageRequestsAndSpam', 'filterOutMessageRequestsAndSpamById', 'isMessageRequestOrSpamRequest'], 'MessageRequestUtils'),
    (16402, 'modules/guild/markGuildsAsRead.tsx', ['default'], 'markGuildsAsRead'),
    (16428, 'modules/guild_action_sheet/native/components/GuildActionSheetProgress.tsx', ['default'], 'GuildActionSheetJoinRequestRow'),
    (10082, 'modules/premium/ProductCatalog.tsx', ['ANIMATED_EMOJIS', 'EMOJIS_EVERYWHERE', 'STICKERS_EVERYWHERE', 'CLIENT_THEMES'], 'EmojiPermissions'),
    (16610, 'design/void/Status/native/Status.tsx', ['default', 'StatusWithTyping'], 'Status'),
    (16481, 'design/components/ContextMenu/native/ContextMenuPopout.native.tsx', ['ContextMenuPopout'], 'ContextMenuPopout'),
    (17062, 'modules/user_settings/core/native/SettingsRendererConfig.tsx', ['SETTING_RENDERER_CONFIG'], 'SettingRendererConfig'),
    (17073, 'modules/color_picker/native/showCustomColorPickerActionSheet.tsx', ['CUSTOM_COLOR_PICKER_KEY', 'CustomColorPicker'], 'showCustomColorPickerActionSheet'),
    (17216, 'modules/settings/native/renderer/SettingListRenderer.tsx', ['SettingsList', 'SearchableSettingsList'], 'SettingsList'),
    (17219, 'modules/settings/native/renderer/SettingRendererUtils.tsx', ['onRouteSettingOnPress', 'getSettingTitle', 'getSettingSearchableTitles'], 'SettingScreens'),
    (17493, 'design/components/Icon/native/redesign/generated/LaptopPhoneIcon.tsx', ['LaptopPhoneIcon'], 'LaptopPhoneIcon'),
    (19684, 'design/components/Icon/native/redesign/generated/PuzzlePieceIcon.tsx', ['PuzzlePieceIcon'], 'PuzzlePieceIcon'),
    (10562, 'design/components/Icon/native/redesign/generated/QuestsIcon.tsx', ['QuestsIcon'], 'QuestsIcon'),
    (17695, 'modules/quests/native/QuestHooks.native.tsx', ['useMobileQuestDockHeight', 'useMobileQuestDock', 'useIsMobileQuestDockVisibleToUser'], 'useMobileQuestDock'),
    (17703, 'modules/main_tabs_v2/native/you_bar/YouBarConstants.tsx', ['CONNECTION_BANNER_HEIGHT', 'YOU_BAR_SPRING_CONFIG', 'YOU_BAR_PADDING'], 'YouBarConstants'),
    (17786, 'modules/quests/native/QuestDock/QuestDock.tsx', ['PENDING', 'SUCCEEDED', 'FAILED'], 'QuestDock'),
    (11340, 'modules/gif_picker/GifProvider.tsx', ['GIF_PROVIDER', 'GIF_PROVIDER_EMBED_NAME', 'getSearchPlaceholder'], 'GifProvider (Bring back Tenor GIFs)'),
    (10728, 'design/components/Icon/native/redesign/generated/GifIcon.tsx', ['GifIcon'], 'GifIcon (Bring back Tenor GIFs)'),
    (10735, 'design/components/Icon/native/redesign/generated/ImagesIcon.tsx', ['ImagesIcon'], 'ImagesIcon (Bring back Tenor GIFs)'),
    (8079, 'design/components/Icon/native/redesign/generated/ImageWarningIcon.tsx', ['ImageWarningIcon'], 'ImageWarningIcon (Bring back Tenor GIFs)'),
    (15970, 'design/components/Icon/native/redesign/generated/EmbedIcon.tsx', ['EmbedIcon'], 'EmbedIcon (Fix link previews)'),
    (9359, 'design/components/Icon/native/redesign/generated/XNeutralIcon.tsx', ['XNeutralIcon'], 'XNeutralIcon (Fix link previews)'),
    (9363, 'design/components/Icon/native/redesign/generated/InstagramNeutralIcon.tsx', ['InstagramNeutralIcon'], 'InstagramNeutralIcon (Fix link previews)'),
    (14759, 'design/components/Icon/native/redesign/generated/TiktokNeutralIcon.tsx', ['TiktokNeutralIcon'], 'TiktokNeutralIcon (Fix link previews)'),
    (10480, 'design/components/Icon/native/redesign/generated/RedditNeutralIcon.tsx', ['RedditNeutralIcon'], 'RedditNeutralIcon (Fix link previews)'),
    (10478, 'design/components/Icon/native/redesign/generated/BlueskyNeutralIcon.tsx', ['BlueskyNeutralIcon'], 'BlueskyNeutralIcon (Fix link previews)'),
    (9361, 'design/components/Icon/native/redesign/generated/FacebookNeutralIcon.tsx', ['FacebookNeutralIcon'], 'FacebookNeutralIcon (Fix link previews)'),
    (10476, 'design/components/Icon/native/redesign/generated/YoutubeNeutralIcon.tsx', ['YoutubeNeutralIcon'], 'YoutubeNeutralIcon (Fix link previews)'),
    (10482, 'design/components/Icon/native/redesign/generated/TwitchNeutralIcon.tsx', ['TwitchNeutralIcon'], 'TwitchNeutralIcon (Fix link previews)'),
    (18806, 'design/components/Icon/native/redesign/generated/SpotifyNeutralIcon.tsx', ['SpotifyNeutralIcon'], 'SpotifyNeutralIcon (Fix link previews)'),
    (11945, 'design/components/Icon/native/redesign/generated/ThemeDarkIcon.tsx', ['ThemeDarkIcon'], 'ThemeDarkIcon (Fix link previews, Dark Tumblr posts)'),
    (13803, 'design/components/Icon/native/redesign/generated/FiltersHorizontalIcon.tsx', ['FiltersHorizontalIcon'], 'FiltersHorizontalIcon (translate bar, #82)'),
    (17885, 'design/components/Icon/native/redesign/generated/PaintPaletteIcon.tsx', ['PaintPaletteIcon'], 'PaintPaletteIcon'),
    (17891, 'modules/user_settings/appearance/native/SettingsAppearanceThemePickerScreen.tsx', ['default'], 'Theme picker (Unlock Nitro themes)'),
    (17937, 'design/components/Icon/native/redesign/generated/CircleMinusIcon.tsx', ['CircleMinusIcon'], 'CircleMinusIcon (Hide extra buttons)'),
    (17976, 'design/components/Icon/native/redesign/generated/EyeDropperIcon.tsx', ['EyeDropperIcon'], 'EyeDropperIcon'),
    (10505, 'design/components/Icon/native/redesign/generated/LanguageIcon.tsx', ['LanguageIcon'], 'LanguageIcon'),
    (18161, 'modules/user_settings/app_icon/native/UserSettingsAppIcons.tsx', ['default'], 'UserSettingsAppIcons'),
    (18162, 'modules/app_icons/native/AppIconRows.tsx', ['default'], 'AppIconRows'),
    (18396, 'design/components/Icon/native/redesign/generated/HashmarkIcon.tsx', ['HashmarkIcon'], 'HashmarkIcon'),
    (5522, 'modules/experiments/ExperimentStore.tsx', ['default', 'registerExperiment'], 'ExperimentStore (Unlock Discord experiments)'),
    (8827, 'stores/DeveloperExperimentStore.tsx', ['default'], 'DeveloperExperimentStore (Unlock Discord experiments)'),
    (18198, 'design/components/Icon/native/redesign/generated/WrenchIcon.tsx', ['WrenchIcon'], 'WrenchIcon (Advanced group)'),
    (10729, 'design/components/Icon/native/redesign/generated/HeadphonesIcon.tsx', ['HeadphonesIcon'], 'HeadphonesIcon (Keep Bluetooth audio clear in calls, Listen along)'),
    (15751, 'modules/user_profile/native/UserProfileActivityButtons.tsx', ['PlayOnSpotifyButton'], 'UserProfileActivityButtons (Listen along)'),
    (7085, 'stores/ConnectedAccountsStore.tsx', ['default'], 'ConnectedAccountsStore (Listen along)'),
    (15763, 'design/components/Slider/native/Slider.native.tsx', ['Slider'], 'Slider (Listen along)'),
    (6215, 'actions/AudioActionCreators.tsx', ['default'], 'AudioActionCreators (Voice channel options)'),
    (6359, 'modules/soundboard/SoundboardStore.tsx', ['default'], 'SoundboardStore (Voice channel options)'),
    (6361, 'modules/soundboard/SoundboardConstants.tsx', ['DEFAULT_SOUND_GUILD_ID'], 'SoundboardConstants (Voice channel options)'),
    (6925, 'actions/SelectedChannelActionCreators.tsx', ['default'], 'SelectedChannelActionCreators (Voice channel options)'),
    ( 7226, 'modules/soundboard/SoundboardActionCreators.tsx', ['maybeFetchSoundboardSounds'], 'SoundboardActionCreators (Voice channel options)'),
    (10726, 'design/components/Icon/native/redesign/generated/SoundboardIcon.tsx', ['SoundboardIcon'], 'SoundboardIcon (Voice channel options)'),
    ( 6065, '../discord_common/js/packages/media-engine/Constants.tsx', ['MediaEngineContextTypes'], 'MediaEngineContextTypes (Voice channel options)'),
    (10584, 'modules/voice_calls/native/AudioManagerStore.android.tsx', ['default'], 'AudioManagerStore (Voice channel options)'),
    (10585, '../discord_common/js/packages/rtn-codegen/js/NativeAudioManagerModule.tsx', ['AudioDeviceType', 'getInvalidAndroidDevice'], 'NativeAudioManagerModule (Voice channel options)'),
    (10593, 'modules/voice_calls/native/AudioManagerActionCreator.tsx', ['setAudioOutputDevice'], 'AudioManagerActionCreator (Voice channel options)'),
    (11033, 'modules/sound_playback/SoundUtils.tsx', ['createSoundForPack', 'createSound', 'playSound'], 'SoundUtils (Voice channel options)'),
    (11037, 'modules/sound_playback/native/SoundUtils.tsx', ['MobileAudioSound'], 'MobileAudioSound (Voice channel options)'),
    (7432, 'design/components/Icon/native/redesign/generated/VoiceNormalIcon.tsx', ['VoiceNormalIcon'], 'VoiceNormalIcon (Voice channel options)'),
    (14230, 'design/components/Icon/native/redesign/generated/PhoneIcon.tsx', ['PhoneIcon'], 'PhoneIcon (Voice channel options)'),
    (13316, 'design/components/Icon/native/redesign/generated/BeakerIcon.tsx', ['BeakerIcon'], 'BeakerIcon (Experimental chip)'),
    (18253, 'design/components/Icon/native/redesign/generated/DoubleCheckmarkIcon.tsx', ['DoubleCheckmarkIcon'], 'DoubleCheckmarkIcon'),
    (18299, 'design/components/Icon/native/redesign/generated/LettersIcon.tsx', ['LettersIcon'], 'LettersIcon'),
    (13324, 'design/components/Icon/native/redesign/generated/BugIcon.tsx', ['BugIcon'], 'BugIcon'),
    (18759, 'modules/main_tabs_v2/native/tabs/messages/items/channel/MessagesItemChannelContent.tsx', ['default'], 'MessagesItemChannelContent'),
    (18940, 'design/components/Icon/native/redesign/generated/BoostTier2Icon.tsx', ['BoostTier2Icon'], 'BoostTier2Icon'),
    (18951, 'modules/guild_sidebar/native/ChannelInfo.tsx', ['default'], 'ChannelInfo'),
    (19064, 'modules/guilds_bar/native/GuildsBarConstants.tsx', ['MESSAGES', 'FAVORITES', 'PENDING_JOIN_REQUESTS'], 'FastListRenderSections'),
    (19068, 'modules/guilds_bar/native/utils/getGuildsBarGuildMenuItems.tsx', ['default'], 'getGuildsBarGuildMenuItems (Server info menu row)'),
    (19074, 'modules/guilds_bar/native/hooks/useGuildsBarProps.tsx', ['MESSAGES', 'FAVORITES', 'PENDING_JOIN_REQUESTS'], 'useGuildsBarProps'),
    (19149, 'modules/main_tabs_v2/native/tabs/you/utils/showYouAccountActionSheet.tsx', ['showYouAccountActionSheet'], 'showYouAccountActionSheet'),
    (19154, 'modules/multi_account/native/openManageAccountsModal.tsx', ['default'], 'openManageAccountsModal'),
    (19156, 'modules/multi_account/native/ManageAccountsConstants.tsx', ['MANAGE_ACCOUNTS', 'LOGIN', 'ACCOUNT_DISABLED_OR_DELETION_SCHEDULED'], 'ManageAccountsConstants'),
    (19171, 'modules/main_tabs_v2/native/you_bar/YouBarButton.tsx', ['default', 'YouBarButtonIcon', 'YouBarButtonContainer'], 'YouBarButton'),
    (19174, 'modules/main_tabs_v2/native/you_bar/YouBarNotificationsButton.tsx', ['default'], 'YouBarButtons'),
    (19179, 'design/components/Icon/native/redesign/generated/ConnectionFineIcon.tsx', ['ConnectionFineIcon'], 'ConnectionFineIcon (Wi-Fi-only HD / original uploads)'),
    (19316, 'design/components/Icon/native/redesign/generated/PaintbrushThinIcon.tsx', ['PaintbrushThinIcon'], 'PaintbrushThinIcon'),
    (13355, 'design/components/Icon/native/redesign/generated/SparklesIcon.tsx', ['SparklesIcon'], 'SparklesIcon (Unlock Nitro themes)'),
    (19806, 'modules/app_icons/native/AppIconsCoachmark.tsx', ['default'], 'AppIconsCoachmark'),
    (20182, 'modules/app_icons/native/AppIconPremiumManager.tsx', ['default'], 'AppIconPremiumManager'),
    (10600, 'design/components/Icon/native/redesign/generated/HeadphonesSlashIcon.tsx', ['HeadphonesSlashIcon'], 'HeadphonesSlashIcon (Fake deafen)'),
    (16161, 'modules/gateway/LocalVoiceStateManager.tsx', ['default'], 'LocalVoiceStateManager (Fake deafen)'),
    (20117, 'modules/voice_panel/native/controls/VoicePanelVoiceControlsButtons.tsx', ['DeafenSwitch'], 'VoicePanelVoiceControlsButtons (Fake deafen)'),
    (  502, 'stores/AuthenticationStore.tsx', ['default'], 'AuthenticationStore (Badge Completer)'),
    (2133, 'stores/MediaEngineStore.tsx', ['default'], 'MediaEngineStore (Badge Completer)'),
    (2159, 'stores/DetectableGameStore.tsx', ['default'], 'DetectableGameStore (Badge Completer)'),
    (6032, 'design/components/Icon/native/redesign/generated/ClockIcon.tsx', ['ClockIcon'], 'ClockIcon (Badge Completer)'),
    (5971, 'stores/VoiceStateStore.tsx', ['default'], 'VoiceStateStore (Badge Completer)'),
    (7316, 'stores/SelfPresenceStore.tsx', ['default'], 'SelfPresenceStore (Badge Completer)'),
    (6836, 'stores/ConsentStore.tsx', ['default'], 'ConsentStore (Badge Completer)'),
    (7055, 'modules/applications/ApplicationActionCreators.tsx', ['fetchApplication'], 'ApplicationActionCreators (Badge Completer)'),
    (8480, '../discord_common/js/shared/shared-constants/BadgeId.tsx', ['BadgeId'], 'BadgeId (Badge Completer)'),
    (8547, 'modules/badges/BadgeDirectoryStore.tsx', ['default'], 'BadgeDirectoryStore (Badge Completer)'),
    (8552, 'modules/badges/BadgeDirectoryActionCreators.tsx', ['fetchBadgeDirectory'], 'BadgeDirectoryActionCreators (Badge Completer)'),
    (10324, 'design/components/Icon/native/redesign/generated/TrophyIcon.tsx', ['TrophyIcon'], 'TrophyIcon (Badge Completer)'),
    ( 7317, 'stores/LocalActivityStore.tsx', ['default'], 'LocalActivityStore (Badge Completer)'),
    (17387, 'actions/ConsentActionCreators.tsx', ['setConsents'], 'ConsentActionCreators (Badge Completer)'),
    (1082, 'modules/user_settings/UserSettingsConstants.tsx', ['UserSettingsDelay'], 'UserSettingsConstants (Unlock Nitro themes)'),
    (1196, '../discord_common/js/packages/protos/discord_protos/discord_users/v1/preloaded_user_settings.tsx', ['ClientThemeSettings'], 'ClientThemeSettings proto (Unlock Nitro themes)'),
    (1227, '../discord_common/js/packages/protos/google/protobuf/wrappers.tsx', ['UInt64Value', 'UInt32Value', 'FloatValue'], 'Protobuf wrappers (Unlock Nitro themes)'),
    (5136, 'modules/user_settings/UserSettingsProtoActionCreators.tsx', ['PreloadedUserSettingsActionCreators'], 'UserSettingsProtoActionCreators (Unlock Nitro themes)'),
    (6834, 'actions/AuthenticationActionCreators.tsx', ['default'], 'AuthenticationActionCreators (Account switcher)'),
    (7493, 'design/components/Navigator/native/NavigatorHeader.native.tsx', ['default', 'HeaderBackImage'], 'NavigatorHeader (Account switcher)'),
    (17634, 'modules/client_themes/ClientThemesBackgroundActionCreators.tsx', ['updateBackgroundGradientPreset', 'resetPreviewClientTheme'], 'ClientThemesBackgroundActionCreators (Unlock Nitro themes)'),
    (18649, 'modules/auth/native/components/Auth.tsx', ['default', 'TrackRegistrationContext'], 'Auth & TrackRegistrationContext (Account switcher)'),
    (18651, 'modules/auth/native/RegistrationStepsUtils.tsx', ['getAllAuthScreens'], 'RegistrationStepsUtils (Account switcher)'),
    (18652, 'modules/auth/native/RegistrationUIStore.tsx', ['resetRegistration'], 'RegistrationUIStore (Account switcher)'),
    (18661, 'modules/auth/native/RegistrationUtils.tsx', ['BackButtonWithTracking', 'getTrackRegTransition'], 'RegistrationUtils (Account switcher)'),
    (18664, 'modules/auth/register.tsx', ['default', 'registerFull'], 'register (Account switcher)'),
    (19155, 'modules/multi_account/native/ManageAccountsModal.tsx', ['default'], 'ManageAccountsModal (Account switcher)'),
    (6841, 'utils/TrackedHTTPUtils.tsx', ['default'], 'TrackedHTTPUtils (Account switcher: sign-up requests go out signed out)'),
    (6017, 'design/components/Icon/native/redesign/generated/UserMinusIcon.tsx', ['UserMinusIcon'], 'UserMinusIcon (Hide blocked or ignored messages)'),
    (8744, 'modules/replies/ReferencedMessageStore.tsx', ['default'], 'ReferencedMessageStore (Hide blocked or ignored messages: replies)'),
    (14561, 'modules/messages/native/createChannelStream.tsx', ['default'], 'createChannelStream (Hide blocked or ignored messages)'),
    (13991, 'design/components/Icon/native/redesign/generated/ChatShieldIcon.tsx', ['ChatShieldIcon'], 'ChatShieldIcon (Hide blocked or ignored messages)'),
    (15081, 'modules/accept_invite/native/InviteDetails.tsx', ['ACCEPT', 'DECLINE', 'default'], 'InviteDetails (Preview servers without joining: Preview button on the join screen)'),
    (6941, 'design/components/ButtonGroup/native/ButtonGroup.native.tsx', ['ButtonGroup'], 'ButtonGroup (the join screen\'s Accept and Decline)'),
    (8134, 'actions/ChannelActionCreators.tsx', ['default'], 'ChannelActionCreators (Hide blocked: Close their DM; Leave group DMs silently: closePrivateChannel)'),
    (12511, 'modules/suspicious_downloads/SuspiciousDownloadUtils.tsx', ['isSuspiciousDownload'], 'SuspiciousDownloadUtils (Always trust)'),
    (7655, 'stores/MaskedLinkStore.tsx', ['default'], 'MaskedLinkStore (Always trust)'),
    (14570, 'modules/chat_input/native/ChatInput.tsx', ['displayName', 'default'], 'ChatInput (Expand the message bar: the button sits on the bar)'),
    (13808, 'modules/chat_input/native/ChatInputNativeComponent.tsx', ['displayName', 'default'], 'ChatInputNativeComponent (Tap mentions to open profiles; Expand the message bar)'),
    (13809, 'modules/chat_input/native/useChatInputMaxHeight.tsx', ['getChatInputMaxHeightWorklet', 'getChatInputHeightAnimationTimingWorklet', 'getChatInputMaxHeight'], 'useChatInputMaxHeight (Expand the message bar: the height cap)'),
    (14641, 'modules/chat_input/native/useChatInputHeightWorklet.native.tsx', ['default', 'getIsChatInputHeightWorkletEnabled'], 'useChatInputHeightWorklet (Expand the message bar: the live height)'),
    (1655, None, ['makeMutable', 'withTiming', 'Easing'], 'react-native-reanimated (Expand the message bar: the shared height reserve)'),
    (12012, 'modules/safe_area/useSafeAreaInsetsSharedValue.native.tsx', ['getSafeAreaInsetsWorklet'], 'useSafeAreaInsetsSharedValue (Expand the message bar: room for the navigation bar)'),
    (8266, None, ['Svg', 'Path'], 'react-native-svg (Expand the message bar: the collapse arrows)'),
    (12643, 'modules/replies/PendingReplyActionCreators.tsx', ['createPendingReply', 'createShallowPendingReply'], 'PendingReplyActionCreators (Reply without pinging)'),
    (11018, 'modules/notifications/NotificationTextUtils.tsx', ['shouldNotify'], 'NotificationTextUtils (Banners in Do Not Disturb)'),
    (11031, 'modules/notifications/native/playInAppMessageSound.tsx', ['playInAppMessageSound'], 'playInAppMessageSound (Banners in Do Not Disturb: no sound)'),
    (1444, '../discord_common/js/packages/rtn-codegen/js/NativeMediaManagerModule.tsx', ['default'], 'NativeMediaManagerModule (Download voice messages)'),
    (12465, 'modules/messages/native/snowflake/MessageDataSnowflakeUtils.tsx', ['getNativeSyntheticEventData'], 'MessageDataSnowflakeUtils (Download voice messages)'),
    (11299, 'modules/messages/native/emoji/MessageEmojiActionSheet.tsx', ['default'], 'MessageEmojiActionSheet (Clone emojis and stickers)'),
    (11375, 'modules/stickers/native/StickerDetailActionSheet.tsx', ['default'], 'StickerDetailActionSheet (Clone emojis and stickers)'),
    ( 11305, 'actions/EmojiActionCreators.tsx', ['uploadEmoji'], 'EmojiActionCreators (Clone emojis and stickers)'),
    (11358, 'modules/stickers/StickersActionCreators.tsx', ['createGuildSticker'], 'StickersActionCreators (Clone emojis and stickers)'),
    (9235, 'utils/GuildBoostingUtils.tsx', ['getMaxEmojiSlots', 'getTotalStickerCountForTier'], 'GuildBoostingUtils (Clone emojis and stickers: free slots)'),
    (5485, 'modules/chat/native/useChatLayout.tsx', ['default', 'getChatLayout'], 'useChatLayout (Full-screen chat in landscape)'),
    (6015, 'design/components/Icon/native/redesign/generated/UserPlatformIcon.tsx', ['UserPlatformIcon'], 'UserPlatformIcon (Platform spoof)'),
    (7738, 'design/components/Icon/native/redesign/generated/CheckmarkLargeIcon.tsx', ['CheckmarkLargeIcon'], 'CheckmarkLargeIcon'),
    (10467, 'design/components/Icon/native/redesign/generated/ScreenIcon.tsx', ['ScreenIcon'], 'ScreenIcon'),
    (11855, 'design/components/Icon/native/redesign/generated/PencilSparkleIcon.tsx', ['PencilSparkleIcon'], 'PencilSparkleIcon (Local edit)'),
    (15880, 'design/components/Icon/native/redesign/generated/UserClockIcon.tsx', ['UserClockIcon'], 'UserClockIcon (Custom idle)'),
    (20439, 'design/components/Icon/native/redesign/generated/ChannelListIcon.tsx', ['ChannelListIcon'], 'ChannelListIcon (Fast delete channels)'),
    (20505, 'design/components/Icon/native/redesign/generated/HomeIcon.tsx', ['HomeIcon'], 'HomeIcon (HypeSquad)'),
    (10895, 'modules/channel/native/ChannelLongPressActionSheet.tsx', ['default'], 'ChannelLongPressActionSheet (Fast delete channels menu row)'),
    (18839, 'modules/threads/native/components/ThreadLongPressActionSheet.tsx', ['default'], 'ThreadLongPressActionSheet (View raw data menu row)'),
    (11148, 'modules/action_sheet/native/components/LongPressForumPostActionSheet.tsx', ['default'], 'LongPressForumPostActionSheet (View raw data menu row)'),
    (11073, 'design/components/Icon/native/redesign/generated/FileIcon.tsx', ['FileIcon'], 'FileIcon (View raw data)'),
    (8086, 'design/components/Icon/native/redesign/generated/ForumIcon.tsx', ['ForumIcon'], 'ForumIcon (View raw data)'),
    (10815, 'design/components/Icon/native/redesign/generated/ShieldLockIcon.tsx', ['ShieldLockIcon'], 'ShieldLockIcon (View raw data)'),
    (1245, 'modules/telemetry_ring/native/TelemetryRingLifecycle.tsx', ['default'], 'TelemetryRingLifecycle (Performance Booster)'),
    (1257, 'modules/app_analytics/ImpressionStore.tsx', ['setCurrentImpression', 'cleanupImpression', 'getImpressionStack'], 'ImpressionStore (Performance Booster)'),
    ( 2106, 'modules/collectibles/avatar_decorations/AvatarDecorationUtils.tsx', ['isAvatarDecorationExpired'], 'AvatarDecorationUtils (Hide cosmetics)'),
    (5131, 'modules/user_settings/UserSettings.tsx', ['DeveloperMode'], 'UserSettings (Enhanced Developer Mode)'),
    (5541, 'design/animation/reanimated/timing/timingPresets.tsx', ['timingFast', 'timingStandard', 'timingSlow'], 'timingPresets (Performance Booster)'),
    (5930, 'design/animation/reanimated/spring/springPresets.tsx', ['springStandard', 'springSlow'], 'springPresets (Performance Booster)'),
    (6161, 'modules/go_live/StreamSettingsConstants.tsx', ['ApplicationStreamResolutions', 'ApplicationStreamFPS', 'ApplicationStreamPresets'], 'StreamSettingsConstants (Mobile Screenshare Quality)'),
    (6341, 'utils/NicknameUtils.tsx', ['default', 'getName'], 'NicknameUtils (Full typing usernames)'),
    ( 6782, 'modules/stickers/StickersUtils.tsx', ['shouldAnimateSticker'], 'StickersUtils (Freeze animated stickers)'),
    (13023, 'modules/soundboard/SoundboardUtils.tsx', ['canUseSoundboardSound', 'playSound'], 'SoundboardUtils (Unlock soundboard)'),
    (6880, 'stores/SurveyStore.tsx', ['default'], 'SurveyStore (Performance Booster)'),
    (6881, 'actions/surveyFetch.tsx', ['surveyFetch'], 'surveyFetch (Performance Booster)'),
    (10418, 'modules/collectibles/native/hooks/useTrackShopCardImpression.tsx', ['useTrackShopCardImpression'], 'useTrackShopCardImpression (Performance Booster)'),
    (6328, 'modules/app_analytics/useTrackImpression.tsx', ['default', 'trackImpression'], 'useTrackImpression (Performance Booster)'),
    (11886, 'modules/messages/native/MessageImpressionAnalyticsHelpers.tsx', ['useShouldTrackAnnouncementMessageViews', 'useShouldTrackOfficialMessageViews'], 'MessageImpressionAnalyticsHelpers (Performance Booster)'),
    (12984, 'modules/go_live/native/MobileGoLiveActionSheet.tsx', ['default', 'showMobileGoLiveActionSheet'], 'MobileGoLiveActionSheet (Mobile Screenshare Quality)'),
    (12985, 'modules/go_live/utils/getStreamSettingsForPreset.tsx', ['default', 'getApplicationStreamPresetValues', 'getMaxSettingsForPreset', 'canStreamWithPreset'], 'getStreamSettingsForPreset (Mobile Screenshare Quality)'),
    (12986, 'modules/go_live/utils/canStreamWithSettings.tsx', ['default'], 'canStreamWithSettings (Mobile Screenshare Quality)'),
    (12988, 'modules/go_live/utils/canUseStreamSetting.tsx', ['default'], 'canUseStreamSetting (Mobile Screenshare Quality)'),
    (12990, 'design/components/Icon/native/redesign/generated/SpeedometerIcon.tsx', ['SpeedometerIcon'], 'SpeedometerIcon (Performance & Speed)'),
    (14178, 'modules/voice_messages/VoiceMessageAnalytics.tsx', ['VoiceMessageRecordingResult'], 'VoiceMessageAnalytics (Prevent voice note cancel)'),
    (14572, 'modules/voice_messages/native/VoiceMessagesUIStore.tsx', ['useVoiceMessagesUIStore', 'setVoiceMessageAnimationState'], 'VoiceMessagesUIStore (Prevent voice note cancel)'),
    (14573, 'modules/voice_messages/VoiceMessageConstants.tsx', ['VoiceMessageAnimationState'], 'VoiceMessageConstants (Prevent voice note cancel)'),
    (14580, 'modules/chat/useTypingText.tsx', ['default'], 'useTypingText (Full typing usernames)'),
    (12123, 'modules/user_profile/native/UserProfileAlertUtils.tsx', ['confirmRemoveFriend', 'confirmCancelFriendRequest'], 'UserProfileAlertUtils (Friend guard)'),
    (15957, 'modules/masked_link/components/native/MaskedLinkModal.tsx', ['default'], 'MaskedLinkModal (Reveal masked links)'),
    (15883, 'modules/user_profile/native/WishlistViewerCoachmark.tsx', ['default'], 'WishlistViewerCoachmark (Hide upsells)'),
    (15564, 'modules/messages/native/renderer/row_data/embeds/coded_links/invite/FriendInvite.tsx', ['createFriendInvite'], 'FriendInvite (Direct friend invite links)'),
    (17026, 'modules/soundboard/getSoundboardSoundURL.tsx', ['default'], 'getSoundboardSoundURL (Unlock soundboard)'),
    (17072, 'modules/user_profile/native/UserProfileUpsellButton.tsx', ['default'], 'UserProfileUpsellButton (Hide upsells)'),
    (17116, 'modules/user_profile/native/UserProfileUpsellCard.tsx', ['default'], 'UserProfileUpsellCard (Hide upsells)'),
    (17176, 'modules/user_profile/native/UserProfileFloatingUpsell.tsx', ['default'], 'UserProfileFloatingUpsell (Hide upsells)'),
    (17164, 'modules/user_profile/native/UserProfileUpsellCardV2.tsx', ['default'], 'UserProfileUpsellCardV2 (Hide upsells)'),
    (17187, 'modules/user_profile/native/UserProfilePremiumTryItOutUpsell.tsx', ['default'], 'UserProfilePremiumTryItOutUpsell (Hide upsells)'),
    (17188, 'modules/user_profile/native/UserProfilePremiumUpsellCard.tsx', ['UserProfilePremiumUpsellCard'], 'UserProfilePremiumUpsellCard (Hide upsells)'),
    (18045, 'modules/user_settings/defs/native/AutoplayGifSetting.tsx', ['default'], 'AutoplayGifSetting (Performance Booster)'),
    (18046, 'modules/user_settings/defs/native/AnimateEmojiSetting.tsx', ['default'], 'AnimateEmojiSetting (Performance Booster)'),
    (19649, 'modules/user_profile/native/BadgeCustomizationProfileCoachmark.tsx', ['default'], 'BadgeCustomizationProfileCoachmark (Hide upsells)'),
    (19224, 'modules/soundboard/useSoundboardSoundPlayer.native.tsx', ['default'], 'useSoundboardSoundPlayer (Unlock soundboard)'),
    (19226, 'modules/soundboard/native/utils/useSoundboardSoundLock.tsx', ['useSoundboardSoundLock'], 'useSoundboardSoundLock (Unlock soundboard)'),
    (20170, 'modules/friend_invites/native/FriendInviteUtils.tsx', ['revokeAllFriendInvites'], 'FriendInviteUtils (Direct friend invite links)'),
    (7352, 'modules/user_profile/UserProfileStore.tsx', ['default'], 'UserProfileStore (Copy profile details)'),
    (16569, 'modules/device/hasPerformanceForKrispFullband.tsx', ['default'], 'hasPerformanceForKrispFullband (Force Krisp fullband)'),
    (120, None, ['default'], 'React Native initializeEnvironment'),
    (504, '../discord_common/js/packages/flux/index.tsx', ['Dispatcher', 'Store'], 'Flux classes'),
    (1394, 'modules/premium/perks_state/PerksStateUtils.tsx', ['hasPerk', 'hasUnrestrictedPerk'], 'PerksStateUtils'),
    (1401, '../discord_common/js/packages/protos/discord_protos/users/v1/user.tsx', ['AGE_ASSURANCE_GROUP_13'], 'User proto enums'),
    (2110, 'utils/PremiumTypeUtils.tsx', ['isPremium', 'isPremiumAtLeast'], 'PremiumTypeUtils'),
    (5713, None, ['LegacyFlatList', 'LegacyScrollView'], 'react-native-gesture-handler Legacy components'),
    (6086, '../discord_common/js/packages/media-engine/index.tsx', ['BaseConnectionEvent'], 'MediaEngine'),
    (6200, 'stores/NetworkStore.tsx', ['NetworkStore', 'NetworkConnectionTypes'], 'NetworkStore (Wi-Fi-only HD images / original uploads)'),
    (6340, 'modules/premium/powerups/hooks/useHasEnhancedRoleColors.tsx', ['getHasEnhancedRoleColors', 'useHasEnhancedRoleColorsForRole'], 'useHasEnhancedRoleColors'),
    (6810, 'stores/ApplicationStreamingStore.tsx', ['ApplicationStreamingStore'], 'ApplicationStreamingStore'),
    (6909, 'stores/ExpandedGuildFolderStore.tsx', ['ExpandedGuildFolderStore'], 'ExpandedGuildFolderStore'),
    (6948, 'stores/UserGuildSettingsStore.tsx', ['UserGuildSettingsStore', 'getGuildDefaults'], 'UserGuildSettingsStore'),
    (7880, 'modules/user_settings/UserGuildSettingsManager.tsx', ['default'], 'UserGuildSettingsManager (Collapse categories)'),
    (7881, 'stores/CategoryCollapseStore.tsx', ['CategoryCollapseStore', 'CATEGORY_COLLAPSE_ALL'], 'CategoryCollapseStore (Collapse categories)'),
    (7883, 'actions/NotificationSettingsModalActionCreators.tsx', ['ChannelNotificationSettingsFlags'], 'NotificationSettingsModalActionCreators'),
    (8558, 'modules/user_profile/native/UserProfileActionSheet.tsx', ['UserProfileActionSheet'], 'UserProfileActionSheet'),
    (8732, 'modules/channel/ChannelStatusStore.tsx', ['ChannelStatusStore'], 'ChannelStatusStore'),
    (9184, 'modules/messages/native/renderer/transformReactions.tsx', ['animateEmoji'], 'transformReactions'),
    (9189, 'modules/premium/enhanced_role_colors/native/EnhancedRoleColorUtils.tsx', ['isNativeMessageEligibleForEnhancedRoleColors'], 'EnhancedRoleColorUtils'),
    (9191, 'modules/display_name_styles/native/createDisplayNameStylesMobile.tsx', ['createDisplayNameStylesMobile'], 'createDisplayNameStylesMobile'),
    (9496, 'modules/collectibles/profile_effects/native/ProfileEffectUtils.tsx', ['shouldAnimate'], 'ProfileEffectUtils'),
    (9537, 'modules/custom_status/Constants.tsx', ['ADD_STATUS'], 'Custom status Constants'),
    (9540, 'modules/custom_status/setCustomStatus.tsx', ['CUSTOM_STATUS_UPDATED'], 'setCustomStatus'),
    (10044, 'modules/virtual_currency/native/BalanceWidgetPill.tsx', ['BalanceWidgetPill'], 'BalanceWidgetPill (Hide Orbs upsells)'),
    (10081, 'modules/premium/perks_state/PremiumPerkGates.tsx', ['StreamQuality', 'canEditDiscriminator'], 'PremiumPerkGates'),
    (10708, 'modules/premium/powerups/hooks/useGuildPowerupsNewBadge.tsx', ['useAutoDismissGuildPowerupsNewBadge'], 'useGuildPowerupsNewBadge'),
    (11341, 'utils/GIFPickerUtils.tsx', ['shouldUseAnimatedWebPThumbnail'], 'GIFPickerUtils'),
    (11357, 'modules/stickers/StickersHooks.tsx', ['useFavoriteStickers'], 'StickersHooks'),
    (12403, 'experiments/SwipeToReplyExperiment.tsx', ['useIsMessageSwipeActionsEnabled'], 'SwipeToReplyExperiment'),
    (12406, 'modules/main_tabs_v2/native/sidebar/member_list/SwipeToMemberListUtils.tsx', ['isSwipeToMemberListEnabled'], 'SwipeToMemberListUtils'),
    (12589, 'modules/messages/native/openPinnedMessages.tsx', ['PINNED_MESSAGES'], 'openPinnedMessages (Quick pins)'),
    (12649, 'stores/ChannelPinsStore.tsx', ['ChannelPinsStore'], 'ChannelPinsStore (Quick pins)'),
    (12897, '../discord_common/js/packages/rtn-codegen/js/NativeScreenWakeLockModule.tsx', ['NativeScreenWakeLockModule'], 'NativeScreenWakeLockModule'),
    (13019, 'components_native/common/VolumeSlider.tsx', ['MAX_EMBEDDED_VOLUME_PERCEPTUAL'], 'VolumeSlider'),
    (14581, 'modules/custom_typing_indicator/CustomTypingIndicatorUtils.tsx', ['NEW_TYPING_SUGGESTION_PRESETS'], 'CustomTypingIndicatorUtils'),
    (14584, 'modules/custom_typing_indicator/native/CustomTypingIndicatorAnnounceActionSheet.tsx', ['default'], 'CustomTypingIndicatorAnnounceActionSheet'),
    (14596, 'modules/custom_typing_indicator/native/useCanPlayAnimatedEmoji.tsx', ['default'], 'useCanPlayAnimatedEmoji'),
    (14601, 'modules/scheduled_messages/ScheduledMessageDraftCoachmarkHooks.tsx', ['useScheduledMessageDraftCoachmarkState'], 'ScheduledMessageDraftCoachmarkHooks (Hide upsells)'),
    (15186, 'modules/messages/MosaicMediaType.tsx', ['isVisualMedia'], 'MosaicMediaType'),
    (15316, 'modules/app_icons/native/AppIconUtils.tsx', ['setAppIcon', 'isAppIconsSupported'], 'AppIconUtils'),
    (15640, 'modules/main_tabs_v2/native/channel/header/ChannelHeader.tsx', ['navigateToChannelDetails'], 'ChannelHeader (Quick pins button)'),
    (15776, 'modules/user_profile/notes/NoteStore.tsx', ['NoteStore'], 'NoteStore'),
    (16106, 'modules/voice_calls/native/components/OngoingCallTimer.tsx', ['default'], 'OngoingCallTimer'),
    (17136, 'modules/custom_typing_indicator/native/UserProfileTypingIndicatorEditButton.tsx', ['default'], 'UserProfileTypingIndicatorEditButton'),
    (17250, 'modules/user_settings/defs/native/DismissiblePremiumNewBadge.tsx', ['default'], 'DismissiblePremiumNewBadge'),
    (17528, 'modules/virtual_currency/native/useOrbBalanceEntrypoint.tsx', ['useIsOrbWalletEntrypointEnabled'], 'useOrbBalanceEntrypoint (Hide Orbs upsells)'),
    (17541, 'modules/virtual_currency/experiments/OrbchievementsExperiment.tsx', ['useIsOrbchievementsEnabled'], 'OrbchievementsExperiment (Hide Orbs upsells)'),
    (17981, 'modules/user_settings/defs/native/TypingIndicatorSetting.tsx', ['default'], 'TypingIndicatorSetting'),
    (17982, 'modules/custom_typing_indicator/CustomTypingIndicatorNewPresetsExperiment.tsx', ['useCustomTypingIndicatorNewPresetsConfig'], 'CustomTypingIndicatorNewPresetsExperiment'),
    (17985, 'modules/custom_typing_indicator/native/CustomTypingIndicatorEditScreen.tsx', ['default'], 'CustomTypingIndicatorEditScreen'),
    (17986, 'modules/custom_typing_indicator/native/CustomTypingIndicatorTypingSuggestionPickerSheet.tsx', ['default'], 'CustomTypingIndicatorTypingSuggestionPickerSheet'),
    (17987, 'modules/custom_typing_indicator/native/CustomTypingIndicatorAnimationPickerSheet.tsx', ['default'], 'CustomTypingIndicatorAnimationPickerSheet'),
    (17988, 'modules/custom_typing_indicator/native/CustomTypingIndicatorEmojiSlots.tsx', ['default'], 'CustomTypingIndicatorEmojiSlots'),
    (18033, 'modules/custom_typing_indicator/native/FloatingApplyButton.tsx', ['default'], 'FloatingApplyButton'),
    (18344, 'modules/virtual_currency/native/OrbOnboardingPill.tsx', ['OrbOnboardingPill'], 'OrbOnboardingPill (Hide Orbs upsells)'),
    (18345, 'modules/virtual_currency/native/OrbWalletEntryRow.tsx', ['OrbWalletEntryRow'], 'OrbWalletEntryRow (Hide Orbs upsells)'),
    (18888, 'modules/premium/powerups/native/BoostProgressBarCoachmark.tsx', ['default'], 'BoostProgressBarCoachmark (Hide Nitro upsells)'),
    (18889, 'modules/premium/powerups/native/GuildThemeMemberCoachmark.tsx', ['default'], 'GuildThemeMemberCoachmark (Hide Nitro upsells)'),
    (18891, 'modules/premium/powerups/native/GuildPowerupsBoostToUnlockCoachmark.tsx', ['default'], 'GuildPowerupsBoostToUnlockCoachmark (Hide Nitro upsells)'),
    (19230, 'modules/premium/roadblocks/native/views/PremiumSoundboardFeatureUpsell.tsx', ['default'], 'PremiumSoundboardFeatureUpsell (Hide Nitro upsells)'),
    (19639, 'modules/collectibles/native/ShopCoachmark.tsx', ['default'], 'ShopCoachmark (Hide Shop upsells)'),
    (19653, 'modules/user_profile/native/NitroBadgeUnhiddenCoachmark.tsx', ['default'], 'NitroBadgeUnhiddenCoachmark (Hide Nitro upsells)'),
    (19654, 'modules/virtual_currency/native/orb_wallet/OrbWalletProfileIntroductionCoachmark.tsx', ['default'], 'OrbWalletProfileIntroductionCoachmark (Hide Orbs upsells)'),
    (19829, 'modules/premium/file_upload/native/NitroFileUploadAnnouncementPromoSheet.tsx', ['default'], 'NitroFileUploadAnnouncementPromoSheet (Hide Nitro upsells)'),
    (19834, 'modules/premium/file_upload/native/NitroFileUploadUpsellPromoSheet.tsx', ['default'], 'NitroFileUploadUpsellPromoSheet (Hide Nitro upsells)'),
    (20541, 'modules/guild_settings/native/GuildSettingsServerTagUpsellCard.tsx', ['default'], 'GuildSettingsServerTagUpsellCard (Hide Nitro upsells)'),
    ( 6100, '../discord_common/js/packages/media-engine/VideoQualityManager.tsx', ['VideoQualityManager', 'setGoliveQuality'], 'VideoQualityManager (Codec & voice quality control)'),
    ( 6147, '../discord_common/js/packages/media-engine/utils/VideoCodecUtils.tsx', ['getExperimentCodecs', 'filterVideoCodecs', 'filterParsedVideoCodecs'], 'VideoCodecUtils (Codec & voice quality control)'),
    ( 6849, 'modules/spoiler_channels/ChannelSpoilerAgreeStore.tsx', ['ChannelSpoilerAgreeStore', 'didAgree'], 'ChannelSpoilerAgreeStore (Bypass spoiler gates)'),
    ( 8861, 'modules/polls/PollsUtils.tsx', ['getTotalVotes'], 'PollsUtils (Poll power tools)'),
    ( 9301, 'modules/premium/experiments/PremiumOfferReminderExperiment.tsx', ['isPremiumOfferReminderExperimentEnabled'], 'PremiumOfferReminderExperiment (Hide upsells)'),
    (10220, 'modules/icymi/ICYMIExperiment.tsx', ['getICYMIEnabled', 'useICYMIEnabled', 'icymiEnabled'], 'ICYMIExperiment (Hide ICYMI tab & feeds)'),
    (10987, 'modules/message_request/MessageRequestActionCreators.tsx', ['acceptMessageRequest', 'rejectMessageRequest', 'rejectMessageRequestBatch'], 'MessageRequestActionCreators (Message request tools)'),
    (13034, 'modules/user_settings/voice/native/UserSettingsVoiceUtils.tsx', ['KRISP', 'getSelectedNoiseSuppressionOption', 'useSelectedNoiseSuppressionOption'], 'UserSettingsVoiceUtils (Force Krisp)'),
    (13035, 'modules/noise_cancellation/NoiseCancellationUtils.tsx', ['getNoiseCancellationDeferredToSystem', 'useNoiseCancellationDeferredToSystem'], 'NoiseCancellationUtils (Force Krisp)'),
    (13539, 'modules/polls/native/PollCreationModalActionCreators.tsx', ['openCreatePollModal', 'closeCreatePollModal'], 'PollCreationModalActionCreators (Poll power tools)'),
    (15661, 'modules/saved_messages/native/NitroLimitUpsellBar.tsx', ['default'], 'NitroLimitUpsellBar (Hide upsells)'),
    (16849, 'stores/PermissionVADStore.tsx', ['PermissionVADStore', 'canUseVoiceActivity'], 'PermissionVADStore (Codec & voice quality control)'),
    (17027, 'modules/voice_messages/native/VoiceMessagesPlaybackManager.tsx', ['default', 'pauseCurrentAudioPlayer'], 'VoiceMessagesPlaybackManager (Voice note background play)'),
    (17028, '../discord_common/js/packages/rtn-codegen/js/NativeAudioPlayerModule.tsx', ['NativeAudioPlayerModule'], 'NativeAudioPlayerModule (Voice note background play)'),
    ( 5224, 'modules/guild_member/GuildMemberConstants.tsx', ['DID_REJOIN', 'COMPLETED_ONBOARDING', 'BYPASSES_VERIFICATION', 'GuildMemberFlags'], 'GuildMemberConstants (Mod View)'),
    ( 5225, 'modules/guild_communication_disabled/CommunicationDisabledUtils.tsx', ['isCommunicationDisabled', 'isMemberCommunicationDisabled'], 'CommunicationDisabledUtils (Mod View)'),
    ( 6838, 'actions/ModalActionCreators.tsx', ['default'], 'ModalActionCreators (Mod View)'),
    ( 8697, 'modules/guild_mod_dash_member_safety/MemberSafetyStore.tsx', ['default'], 'MemberSafetyStore (Mod View)'),
    ( 8704, 'modules/guild_mod_dash_member_safety/MemberSafetyStoreSupplemental.tsx', ['hasMemberSupplemental', 'getMemberSupplementalByGuildId', 'syncMemberSupplemental'], 'MemberSafetyStoreSupplemental (Mod View)'),
    ( 8705, 'modules/guild_mod_dash_member_safety/MemberSafetySupplementalUtils.tsx', ['fetchMemberSupplemental', 'getJoinSourceTypeLabel'], 'MemberSafetySupplementalUtils (Mod View)'),
    (11418, 'modules/guild_communication_disabled/useCanToggleCommunicationDisableOnUser.tsx', ['default', 'canToggleCommunicationDisableOnUser'], 'canToggleCommunicationDisableOnUser (Mod View)'),
    (14137, 'modules/guild_member/GuildMemberUtils.tsx', ['canKickMember', 'canBanMember'], 'GuildMemberUtils (Mod View)'),
    (14138, 'modules/guild_settings/native/GuildSettingsModalMemberEdit.tsx', ['default', 'GuildSettingsModalMemberEditScene'], 'GuildSettingsModalMemberEdit (Mod View)'),
    (14142, 'modules/guild_communication_disabled/GuildDisableCommunicationActionCreators.native.tsx', ['openDisableCommunication', 'openEnableCommunication'], 'GuildDisableCommunicationActionCreators (Mod View)'),
    (14159, 'design/components/Icon/native/redesign/generated/ClockWarningIcon.tsx', ['ClockWarningIcon'], 'ClockWarningIcon (Mod View)'),
    (13993, 'design/components/Icon/native/redesign/generated/HammerIcon.tsx', ['HammerIcon'], 'HammerIcon (Mod View)'),
    (14161, 'modules/guild_moderation/native/showKickConfirmModal.tsx', ['default'], 'showKickConfirmModal (Mod View)'),
    (14163, 'modules/guild_moderation/native/showBanConfirmModal.tsx', ['default'], 'showBanConfirmModal (Mod View)'),
    (15771, 'modules/user_profile/native/UserProfileModeratorActions.tsx', ['default'], 'UserProfileModeratorActions (Mod View)'),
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
            if all(e in mstrings for e in exports) and (path_hint is None or actual_path == path_hint):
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
                matches = [f for f in B.tree(mid) if h.fname(f) == fn_name and h.func(f)['expanded'] and (h.func(f)['flags'] & 0xc8 == 0)]
                if len(matches) == 1:
                    return matches[0]
                elif matches:
                    return matches
        return None

    print("\n=== 3. HbcPrivacy Target Verification ===")
    missing_hbc = 0
    for group, targets in G.items():
        for mod, fid, name, promise in targets:
            f = h.func(fid) if fid < h.h['functionCount'] else None
            if f is not None and h.fname(fid) == name and f['expanded'] and (f['flags'] & 0xc8 == 0):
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
    bad_exports = audit_bootstrap_exports(B)
    for msg in bad_exports:
        print("  [BAD EXPORT]", msg)
    if not bad_exports:
        print("  OK: Every inspectedExport / bcIcon / rowIcon call resolves in the HBC export table.")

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
    return 1 if moved or missing_hbc or unchecked or bad_exports or parity_errs or runtime_errs else 0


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
    src = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../patches/src/main/resources/fifix/bootstrap.js'), encoding='utf-8').read()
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
    return errs


def audit_select_and_kotlin_parity():
    import re
    here = os.path.dirname(os.path.abspath(__file__))
    bsrc = open(os.path.join(here, '../../patches/src/main/resources/fifix/bootstrap.js'), encoding='utf-8').read()
    ksrc = open(os.path.join(here, '../../patches/src/main/kotlin/app/fifix/patches/DiscordPatches.kt'), encoding='utf-8').read()
    errs = []
    # Check that every bundledPlugin("key", ...) key in DiscordPatches.kt is registered in knownRuntimeFeatures or bundledPlugin auto-registers it.
    if 'knownRuntimeFeatures += key' not in ksrc:
        bundled = set(re.findall(r'bundledPlugin\("([^"]+)"', ksrc))
        known = set(re.findall(r'"([a-zA-Z0-9_]+)"', ksrc.split('knownRuntimeFeatures')[1].split(')')[0])) if 'knownRuntimeFeatures' in ksrc else set()
        for k in sorted(bundled - known):
            errs.append(f"DiscordPatches.kt bundledPlugin({k!r}) missing from knownRuntimeFeatures")
    # Check selectModules coverage for every feature -> case in activatePlugins
    # Reads every line that selects modules, wherever it sits in the file. A line with no condition selects for every
    # build, and one under `if (features.a || features.b ...)` selects for each feature it names.
    core_sel = set()
    feat_sel = {}
    for line in bsrc.splitlines():
        lists = re.findall(r'selectModules\(\[([\d,\s]+)\]\)', line)
        single = re.findall(r'targetModules\[(\d+)\]\s*=\s*1', line)
        if not lists and not single:
            continue
        ids = set(int(x) for group in lists for x in re.findall(r'\d+', group)) | set(int(x) for x in single)
        condition = re.match(r'\s*if \(([^)]*)\)', line)
        if condition:
            for fk in re.findall(r'features\.(\w+)', condition.group(1)):
                feat_sel.setdefault(fk, set()).update(ids)
        else:
            core_sel.update(ids)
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
    return errs


def bootstrap_module_ids():
    """Metro module IDs bootstrap.js reads: selectModules lists, inspectedExport/fifixIcon/rowIcon/__r calls, icon pairs."""
    import re
    src = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../patches/src/main/resources/fifix/bootstrap.js')).read()
    ids = set()
    for pattern in (r'(?<![\w.])(?:inspectedExport|fifixIcon|bcIcon|rowIcon|global\.__r|serverStore|x)\((\d{2,5}),\s*["\w]',
                    r'selectModules\(\[([\d,\s]+)\]', r'\[(\d{3,5}),\s*"[A-Z]\w*Icon"\]', r'targetModules\[(\d+)\]\s*=\s*1'):
        for match in re.findall(pattern, src):
            ids.update(int(x) for x in re.findall(r'\d+', match))
    return ids


def write_module_map(out=os.path.join(os.path.dirname(os.path.abspath(__file__)), 'module-map.md')):
    """module-map.md is generated from BOOTSTRAP_MODULES, so the two never disagree."""
    rows = sorted(BOOTSTRAP_MODULES, key=lambda m: m[0])
    lines = ['# Metro modules Fifix uses', '',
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
