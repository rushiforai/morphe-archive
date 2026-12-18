#!/usr/bin/env python3
"""Pin the supported Discord build: DiscordBuild.kt, the Metro module table in bootstrap.js, module-map.md and the
version in bootstrap.js and README.md.

    python3 scripts/hbc/pin_build.py [bundle]          # default work/new/assets/index.android.bundle
    python3 scripts/hbc/pin_build.py --check [bundle]  # exit 1 if anything would change

The version comes from the header of discord.tiny (UpdateNames writes it), everything else from the bundle: its
SHA-256, the global function the prelude goes into, the string IDs the prelude and the privacy stubs use, every
privacy target (found by source path and function name) and every Metro module bootstrap.js names as M.<name>. A
target or module that is missing or not unique stops the run, and so does a target with an exception handler or a body
shared with another function: fix TARGETS or MODULES below, never the generated files.
"""
import hashlib, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hbc import Bundle

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'patches/src/main/kotlin/app/neptune/patches/DiscordBuild.kt')
TINY = os.path.join(ROOT, 'patches/src/main/resources/venus/discord.tiny')
BOOTSTRAP = os.path.join(ROOT, 'patches/src/main/resources/venus/bootstrap.js')
README = os.path.join(ROOT, 'README.md')
MODULE_MAP = os.path.join(ROOT, 'scripts/hbc/module-map.md')
PREVIEW = [os.path.join(ROOT, 'tests/ui', f) for f in ('entry.jsx', 'scenes.jsx')]
DEFAULT_BUNDLE = os.path.join(ROOT, 'work/new/assets/index.android.bundle')

# (where, function name, returns a Promise). `where` is a module source path (or its end), or "has:<string>" for
# a module without one, found by a string only it contains.
TARGETS = {
    'analytics': [
        ('MonitoringAgent.tsx', 'increment', False),
        ('MonitoringAgent.tsx', 'distribution', False),
        ('MonitoringAgent.tsx', '_flush', False),
        ('utils/AnalyticsUtils.tsx', 'track', True),
        ('../discord_common/js/packages/analytics-utils/AnalyticsUtils.tsx', 'track', True),
        ('AnalyticsTrackingStore.tsx', 'drainEventsQueue', True),
        ('AnalyticsTrackingStore.tsx', 'submitEventsImmediately', True),
        ('AnalyticsTrackingStore.tsx', 'flushQueuedEvents', True),
        ('AnalyticsTrackingStore.tsx', 'sendTelemetryEvent', True),
        ('AnalyticsTrackingStore.tsx', 'scheduleDrain', False),
        ('utils/AnalyticsUtils.tsx', 'startRecordingAnalyticsEvents', False),
        ('utils/AnalyticsUtils.tsx', 'addBreadcrumb', False),
        ('utils/AnalyticsUtils.tsx', 'expandEventProperties', False),
        ('utils/AnalyticsUtils.tsx', 'debugLogEvent', False),
        ('utils/AnalyticsUtils.tsx', 'trackNetworkAction', False),
        ('ImpressionStore.tsx', 'setCurrentImpression', False),
        ('ImpressionStore.tsx', 'cleanupImpression', False),
        ('ImpressionStore.tsx', 'setDebugTrackedData', False),
        ('ImpressionStore.tsx', 'getLocation', False),
        ('SessionHeartbeatScheduler.tsx', '_trackHeartbeat', False),
        ('Clickstream.tsx', 'isClickstreamEnabled', False),
        ('ClickstreamExperiment.tsx', 'clickstreamExperimentEnabled', False),
        ('useTrackImpression.tsx', 'trackImpression', False),
        # The hook's effects are anonymous closures created only inside it, so this stub covers them too.
        ('useTrackImpression.tsx', 'useTrackImpression', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchOpened', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchStarted', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchResultClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchResultReturned', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchEmptyResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchEmptyMessageResult', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchClosed', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchIndexing', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchHistoryClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSuggestedSearchClicked', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchFilterAdd', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchFilterRemove', False),
        ('modules/search/native/tracking/Tracking.tsx', 'trackSearchTabSelected', False),
        ('GatewaySocketAnalytics.tsx', 'logReadyPayloadReceived', False),
        ('GatewaySocketAnalytics.tsx', 'getReadyPayloadByteSizeAnalytics', False),
        ('GatewaySocketAnalytics.tsx', 'logGatewayConnected', False),
        ('GatewaySocketAnalytics.tsx', 'logResumeAnalytics', False),
        ('AutoAnalytics.tsx', 'componentDidMount', False),
        ('AutoAnalytics.tsx', 'componentDidUpdate', False),
        ('AutoAnalytics.tsx', '_trackWithMetadata', False),
        ('AppAnalyticsManager.tsx', '_initialize', False),
        ('AppAnalyticsManager.tsx', '_trackStartSpeaking', False),
        ('AppAnalyticsManager.tsx', '_trackStartListening', False),
    ],
    'telemetry': [
        ('libdiscoreExperiments.tsx', 'shouldCollectMetrics', False),
        ('websocketTelemetryHook.android.tsx', 'installWebsocketTelemetryHook', False),
        ('BaseTelemetryChannel.tsx', 'append', False),
        ('TelemetryRingNative.android.tsx', 'append', False),
        ('AppStartPerformance.tsx', 'isTracing', False),
        ('TelemetryRingLifecycle.tsx', '_initialize', False),
        ('ZoomedInTelemetry.tsx', 'shouldRun', False),
        ('ZoomedInAnalyticsExperiment.tsx', 'isZoomedExperimentEnabled', False),
        ('BaseTelemetryExportChannel.tsx', 'start', False),
        ('BaseTelemetryExportChannel.tsx', '_kick', True),
        ('TTIAnalyticsUtils.tsx', '_trackAppUIViewed', False),
        ('TTIAnalyticsUtils.tsx', 'trackAppOpened', False),
        ('TTIAnalyticsUtils.tsx', 'trackAppUIViewed', False),
        ('TTIAnalyticsUtils.tsx', 'trackAppLaunchCompleted', False),
        ('timeRequire.native.tsx', 'timeRequire', False),
        ('PerformanceAnalyticsActionCreators.tsx', 'ttiRecorded', False),
        ('ArtProfileAnalytics.android.tsx', 'trackAndroidArtProfileSnapshot', False),
        ('TouchEventAnalyticsManager.android.tsx', '_initialize', False),
        ('isJankScreenReportingEnabled.tsx', 'isJankScreenReportingEnabled', False),
        ('navigationTTIEnabled.tsx', 'isNavigationTTIEnabled', False),
        ('NavigationSpanTracker.tsx', 'beginNavigation', False),
        ('NavigationSpanTracker.tsx', 'recordComponentSpan', False),
        ('NavigationSpanTracker.tsx', 'recordLateComponentLayout', False),
        ('NavigationSpanTracker.tsx', 'flush', False),
        ('trackHttpRequest.tsx', 'trackHttpRequest', False),
        ('JankSessionManager.android.tsx', '_initialize', False),
        ('JankSessionManager.android.tsx', 'deliverPendingSessions', False),
        ('JankNavigationReporter.native.tsx', 'attach', False),
        ('JankNavigationReporter.native.tsx', 'handleDispatch', False),
        ('JankNavigationReporter.native.tsx', 'handleStateSettled', False),
        ('JankStatsManager.android.tsx', 'handleAppStateUpdate', False),
        ('JankStatsManager.android.tsx', 'handleConnectionOpenSupplemental', False),
        ('JankStatsManager.android.tsx', 'scheduleReport', False),
        ('JankStatsManager.android.tsx', 'sendReport', False),
        ('NavigationTTIDispatcherManager.tsx', 'handleChannelSelect', False),
        ('modules/libdiscore/timerUtils.tsx', 'flushDelayLogs', False),
        ('modules/libdiscore/timerUtils.tsx', 'onTimersDelayCallback', False),
        ('modules/libdiscore/timerUtils.tsx', 'setupLibdiscoreTimersMonitor', False),
    ],
    'crash': [
        # @sentry/core createTransport().send and @sentry/react-native NativeTransport.send, which
        # does this._buffer.add(() => NATIVE.sendEnvelope(...)).
        ('has:Sentry responded with status code ', 'send', True),
        ('has:sendEnvelope', 'send', True),
        ('SentryInitUtils.tsx', 'initSentry', False),
        ('addSentryBreadcrumb.native.tsx', 'addSentryBreadcrumb', False),
        ('SentryUtils.native.tsx', 'setUser', False),
        ('SentryUtils.native.tsx', 'clearUser', False),
        ('SentryUtils.native.tsx', 'setTags', False),
        ('SentryUtils.native.tsx', 'setExtra', False),
        ('SentryUtils.native.tsx', 'captureException', False),
        ('SentryUtils.native.tsx', 'captureCrash', False),
        ('SentryUtils.native.tsx', 'captureMessage', False),
        ('SentryUtils.native.tsx', 'addFeatureFlag', False),
        ('SentryUtils.native.tsx', 'addBreadcrumb', False),
        ('SentryUtils.native.tsx', 'getLastCrashReport', True),
        ('SentryInitUtils.tsx', 'trackCrash', False),
        ('AppCrashedFatalReport.android.tsx', 'init', False),
    ],
}


# Every Metro module bootstrap.js uses, as M.<name>: (name, source path or None, strings its code must contain, what
# Neptune uses it for). A module is found by its exact path, or by those strings when it has none; when several match,
# the ID already in bootstrap.js's table wins.
MODULES = [
    ('ActionSheet', 'design/components/Sheet/native/ActionSheet.native.tsx', ['ActionSheet'], ''),
    ('ActionSheetActionCreators', 'modules/action_sheet/native/ActionSheetActionCreators.tsx', ['default', 'ACTION_SHEET_HEIGHT_HALF', 'ACTION_SHEET_HEIGHT_EXPANDED'], ''),
    ('ActionSheetCloseButton', 'design/components/Sheet/native/ActionSheetCloseButton.native.tsx', ['ActionSheetCloseButton'], ''),
    ('AdCreativeType', '../discord_common/js/shared/shared-constants/AdCreativeType.tsx', ['INVALID', 'QUEST', 'QUEST_HOME_HERO'], ''),
    ('AlertActionCreators', 'actions/native/AlertActionCreators.tsx', ['default'], ''),
    ('AnnouncementsIcon', 'design/components/Icon/native/redesign/generated/AnnouncementsIcon.tsx', ['AnnouncementsIcon'], 'Remove anything: Publish'),
    ('AppContainer', 'components_native/AppContainer.tsx', ['default'], 'Remove anything: removal mode bar'),
    ('AppIconConstants', 'modules/app_icons/native/AppIconConstants.tsx', ['getDefaultIcon', 'getOfficialAlternateIcons', 'getLimitedAlternateIcons'], ''),
    ('AppIconPremiumManager', 'modules/app_icons/native/AppIconPremiumManager.tsx', ['default'], ''),
    ('AppIconRows', 'modules/app_icons/native/AppIconRows.tsx', ['default'], ''),
    ('AppIconsCoachmark', 'modules/app_icons/native/AppIconsCoachmark.tsx', ['default'], ''),
    ('ApplicationActionCreators', 'modules/applications/ApplicationActionCreators.tsx', ['fetchApplication'], 'Badge Completer'),
    ('AppsIcon', 'design/components/Icon/native/redesign/generated/AppsIcon.tsx', ['AppsIcon'], ''),
    ('AppStateStore', 'stores/native/AppStateStore.tsx', ['default'], ''),
    ('ArrowAngleLeftUpIcon', 'design/components/Icon/native/redesign/generated/ArrowAngleLeftUpIcon.tsx', ['ArrowAngleLeftUpIcon'], ''),
    ('ArrowAngleRightUpIcon', 'design/components/Icon/native/redesign/generated/ArrowAngleRightUpIcon.tsx', ['ArrowAngleRightUpIcon'], 'Remove anything: Forward'),
    ('ArrowLargeLeftIcon', 'design/components/Icon/native/redesign/generated/ArrowLargeLeftIcon.tsx', ['ArrowLargeLeftIcon'], 'preview channel header'),
    ('ArrowLargeUpIcon', 'design/components/Icon/native/redesign/generated/ArrowLargeUpIcon.tsx', ['ArrowLargeUpIcon'], ''),
    ('ArrowSmallRightIcon', 'design/components/Icon/native/redesign/generated/ArrowSmallRightIcon.tsx', ['ArrowSmallRightIcon'], ''),
    ('ArrowsUpDownIcon', 'design/components/Icon/native/redesign/generated/ArrowsUpDownIcon.tsx', ['ArrowsUpDownIcon'], ''),
    ('AssetRegistry', None, ['registerAsset', 'getAssetByID'], 'Icon packs'),
    ('AtIcon', 'design/components/Icon/native/redesign/generated/AtIcon.tsx', ['AtIcon'], ''),
    ('AttachmentIcon', 'design/components/Icon/native/redesign/generated/AttachmentIcon.tsx', ['AttachmentIcon'], ''),
    ('AttachmentUtils', 'utils/UploadUtils.tsx', ['MAX_TOTAL_ATTACHMENT_SIZE', 'MAX_TOTAL_ATTACHMENT_SIZE_1GB', 'MAX_TOTAL_ATTACHMENT_SIZE_MB'], ''),
    ('AudioActionCreators', 'actions/AudioActionCreators.tsx', ['default'], 'Voice channel options'),
    ('AudioManagerActionCreator', 'modules/voice_calls/native/AudioManagerActionCreator.tsx', ['setAudioOutputDevice'], 'Voice channel options'),
    ('AudioManagerStore', 'modules/voice_calls/native/AudioManagerStore.android.tsx', ['default'], 'Voice channel options'),
    ('Auth', 'modules/auth/native/components/Auth.tsx', ['default', 'TrackRegistrationContext'], 'Auth & TrackRegistrationContext (Account switcher)'),
    ('AuthenticationActionCreators', 'actions/AuthenticationActionCreators.tsx', ['default'], 'Account switcher'),
    ('AuthenticationStore', 'stores/AuthenticationStore.tsx', ['default'], 'Badge Completer'),
    ('AvatarUtils', 'utils/AvatarUtils.tsx', ['default'], ''),
    ('BackspaceIcon', 'design/components/Icon/native/redesign/generated/BackspaceIcon.tsx', ['BackspaceIcon'], ''),
    ('BadgeDirectoryActionCreators', 'modules/badges/BadgeDirectoryActionCreators.tsx', ['fetchBadgeDirectory'], 'Badge Completer'),
    ('BadgeDirectoryStore', 'modules/badges/BadgeDirectoryStore.tsx', ['default'], 'Badge Completer'),
    ('BadgeId', '../discord_common/js/shared/shared-constants/BadgeId.tsx', ['BadgeId'], 'Badge Completer'),
    ('BalanceWidgetMenu', 'modules/virtual_currency/native/BalanceWidgetMenu.tsx', ['default'], 'Remove anything: Orbs Balance'),
    ('BaseIconImage', 'design/components/Icon/native/BaseIconImage.tsx', ['BaseIconImage'], 'Icon packs'),
    ('BeakerIcon', 'design/components/Icon/native/redesign/generated/BeakerIcon.tsx', ['BeakerIcon'], 'Experimental chip'),
    ('BellIcon', 'design/components/Icon/native/redesign/generated/BellIcon.tsx', ['BellIcon'], ''),
    ('BellSlashIcon', 'design/components/Icon/native/redesign/generated/BellSlashIcon.tsx', ['BellSlashIcon'], ''),
    ('BellZIcon', 'design/components/Icon/native/redesign/generated/BellZIcon.tsx', ['BellZIcon'], 'Banners in Do Not Disturb'),
    ('BlueskyNeutralIcon', 'design/components/Icon/native/redesign/generated/BlueskyNeutralIcon.tsx', ['BlueskyNeutralIcon'], 'Fix link previews'),
    ('BookmarkIcon', 'design/components/Icon/native/redesign/generated/BookmarkIcon.tsx', ['BookmarkIcon'], 'Local bookmarks'),
    ('BookmarkOutlineIcon', 'design/components/Icon/native/redesign/generated/BookmarkOutlineIcon.tsx', ['BookmarkOutlineIcon'], 'Remove anything: Bookmark Message'),
    ('BoostGemIcon', 'design/components/Icon/native/redesign/generated/BoostGemIcon.tsx', ['BoostGemIcon'], 'Remove anything: Boost button in the server menu'),
    ('BoostTier1Icon', 'design/components/Icon/native/redesign/generated/BoostTier1Icon.tsx', ['BoostTier1Icon'], ''),
    ('BoostTier2Icon', 'design/components/Icon/native/redesign/generated/BoostTier2Icon.tsx', ['BoostTier2Icon'], ''),
    ('BoostTier3Icon', 'design/components/Icon/native/redesign/generated/BoostTier3Icon.tsx', ['BoostTier3Icon'], ''),
    ('BottomSheetTitleHeader', 'design/components/Sheet/native/BottomSheetTitleHeader.native.tsx', ['BottomSheetTitleHeader'], ''),
    ('BugIcon', 'design/components/Icon/native/redesign/generated/BugIcon.tsx', ['BugIcon'], ''),
    ('Button', 'design/components/Button/native/Button.native.tsx', ['Button'], ''),
    ('ButtonColors', 'design/void/Button/native/Button.tsx', ['ButtonColors'], 'red confirm on risky features'),
    ('ButtonConstants', 'design/components/Button/native/ButtonConstants.native.tsx', ['SMALL_BUTTON_HEIGHT'], 'Remove anything: header row height'),
    ('ButtonGroup', 'design/components/ButtonGroup/native/ButtonGroup.native.tsx', ['ButtonGroup'], "the join screen's Accept and Decline"),
    ('CalendarIcon', 'design/components/Icon/native/redesign/generated/CalendarIcon.tsx', ['CalendarIcon'], ''),
    ('CallStore', 'stores/CallStore.tsx', ['default'], 'Voice channel options: rejoin the call'),
    ('canEditMessage', 'modules/messages/canEditMessage.tsx', ['default'], ''),
    ('canReplyToMessage', 'modules/replies/canReplyToMessage.tsx', ['useCanReplyToMessage', 'canReplyToMessage'], ''),
    ('Card', 'design/components/Card/native/Card.native.tsx', ['Card', 'InternalCard'], ''),
    ('ChannelActionCreators', 'actions/ChannelActionCreators.tsx', ['default'], 'Hide blocked: Close their DM; Leave group DMs silently: closePrivateChannel'),
    ('ChannelDetailsNavigationBar', 'modules/main_tabs_v2/native/sidebar/details/header_v2/ChannelDetailsNavigationBar.tsx', ['default'], 'Remove anything: details search / mute / settings / more'),
    ('ChannelInfo', 'modules/guild_sidebar/native/ChannelInfo.tsx', ['default'], ''),
    ('ChannelListIcon', 'design/components/Icon/native/redesign/generated/ChannelListIcon.tsx', ['ChannelListIcon'], 'Fast delete channels'),
    ('ChannelListStickyHeader', 'modules/channel_list_v2/native/components/ChannelListStickyHeader.tsx', ['default'], 'Remove anything: member count / Community'),
    ('ChannelLongPressActionSheet', 'modules/channel/native/ChannelLongPressActionSheet.tsx', ['default'], 'Fast delete channels menu row'),
    ('ChannelNameUtils', 'modules/channel/useChannelName.tsx', ['default', 'computeDefaultGroupDmNameFromUserIds', 'computeDefaultGroupDmName'], ''),
    ('ChannelStore', 'stores/ChannelStore.tsx', ['Basic', 'Full', 'default'], ''),
    ('ChatBeginningRow', 'components_native/chat/ChatBeginningRow.tsx', ['default'], 'Remove anything: bot DM Mute / Deauthorize / Report Spam'),
    ('ChatIcon', 'design/components/Icon/native/redesign/generated/ChatIcon.tsx', ['ChatIcon'], ''),
    ('ChatInput', 'modules/chat_input/native/ChatInput.tsx', ['displayName', 'default'], 'Expand the message bar: the button sits on the bar'),
    ('ChatInputActionButtonApps', 'modules/chat_input/native/action_buttons/ChatInputActionButtonApps.tsx', ['default'], 'Remove anything: Apps button'),
    ('ChatInputActionButtonGiftOrThread', 'modules/chat_input/native/action_buttons/ChatInputActionButtonGiftOrThread.tsx', ['default'], 'Remove anything: gift/thread button'),
    ('ChatInputExpressionButton', 'modules/chat_input/native/accessories/ChatInputExpressionButton.tsx', ['default'], 'Remove anything: emoji button'),
    ('ChatInputHeightContext', 'modules/chat_input/native/useChatBottomManagerUIStore.tsx', ['default', 'updateChatInputContainerHeight', 'updateShowingAutoComplete'], ''),
    ('ChatInputNativeComponent', 'modules/chat_input/native/ChatInputNativeComponent.tsx', ['displayName', 'default'], 'Tap mentions to open profiles; Expand the message bar'),
    ('ChatInputSendAndGiftButton', 'modules/chat_input/native/action_buttons/ChatInputActions.tsx', ['displayName', 'default'], ''),
    ('ChatInputSendButton', 'modules/chat_input/native/accessories/ChatInputSendButton.tsx', ['default'], 'Remove anything: canSendVoiceMessage'),
    ('ChatMarkUnreadIcon', 'design/components/Icon/native/redesign/generated/ChatMarkUnreadIcon.tsx', ['ChatMarkUnreadIcon'], 'Remove anything: Mark Unread'),
    ('ChatPickerPressable', None, ['Pressable', 'android_disableSound'], ''),
    ('ChatCheckIcon', 'design/components/Icon/native/redesign/generated/ChatCheckIcon.tsx', ['ChatCheckIcon'], ''),
    ('ChatPlusIcon', 'design/components/Icon/native/redesign/generated/ChatPlusIcon.tsx', ['ChatPlusIcon'], ''),
    ('ChatShieldIcon', 'design/components/Icon/native/redesign/generated/ChatShieldIcon.tsx', ['ChatShieldIcon'], 'Hide blocked or ignored messages'),
    ('ChatSmileIcon', 'design/components/Icon/native/redesign/generated/ChatSmileIcon.tsx', ['ChatSmileIcon'], ''),
    ('ChatViewWrapper', 'modules/chat/native/ChatViewWrapper.tsx', ['default'], 'Expand the message bar: where the chat and its sticky header start'),
    ('ChatWarningIcon', 'design/components/Icon/native/redesign/generated/ChatWarningIcon.tsx', ['ChatWarningIcon'], ''),
    ('CheckmarkLargeIcon', 'design/components/Icon/native/redesign/generated/CheckmarkLargeIcon.tsx', ['CheckmarkLargeIcon'], ''),
    ('CheckmarkSmallIcon', 'design/components/Icon/native/redesign/generated/CheckmarkSmallIcon.tsx', ['CheckmarkSmallIcon'], ''),
    ('ChevronSmallDownIcon', 'design/components/Icon/native/redesign/generated/ChevronSmallDownIcon.tsx', ['ChevronSmallDownIcon'], 'preview channel category'),
    ('ChevronSmallRightIcon', 'design/components/Icon/native/redesign/generated/ChevronSmallRightIcon.tsx', ['ChevronSmallRightIcon'], ''),
    ('CircleCheckIcon', 'design/components/Icon/native/redesign/generated/CircleCheckIcon.tsx', ['CircleCheckIcon'], ''),
    ('CircleInformationIcon', 'design/components/Icon/native/redesign/generated/CircleInformationIcon.tsx', ['CircleInformationIcon'], ''),
    ('CircleXIcon', 'design/components/Icon/native/redesign/generated/CircleXIcon.tsx', ['CircleXIcon'], ''),
    ('ClientThemesBackgroundActionCreators', 'modules/client_themes/ClientThemesBackgroundActionCreators.tsx', ['updateBackgroundGradientPreset', 'resetPreviewClientTheme'], 'Unlock Nitro themes'),
    ('HexagonCampaignConstants', 'modules/hexagon_campaign/HexagonCampaignConstants.tsx', ['HexagonCampaignPerk', 'HexagonCampaignPerkAvailability'], 'Unlock Nitro themes and app icons: campaign perks'),
    ('HexagonCampaignPerkAvailability', 'modules/hexagon_campaign/HexagonCampaignPerkAvailability.tsx', ['getHexagonCampaignPerkAvailabilityForCurrentUser'], 'Unlock Nitro themes and app icons: campaign perks'),
    ('HexagonCampaignUtils', 'modules/hexagon_campaign/HexagonCampaignUtils.tsx', ['isHexagonCampaignClientThemePreset', 'isHexagonCampaignAppIcon'], 'Unlock Nitro themes and app icons: campaign perks'),
    ('SaveClientTheme', 'actions/UserSettingsActionCreators.tsx', ['saveClientTheme'], 'Unlock Nitro themes: keep a picked gradient'),
    ('ClientThemesBackgroundStore', 'modules/client_themes/ClientThemesBackgroundStore.tsx', ['default'], 'Unlock Nitro themes'),
    ('Clipboard', None, ['Clipboard', 'Platform', 'addListener'], ''),
    ('ClipboardListIcon', 'design/components/Icon/native/redesign/generated/ClipboardListIcon.tsx', ['ClipboardListIcon'], ''),
    ('ClockIcon', 'design/components/Icon/native/redesign/generated/ClockIcon.tsx', ['ClockIcon'], 'Badge Completer'),
    ('CloudUpload', 'lib/uploader/CloudUpload.tsx', ['NOT_STARTED', 'STARTED', 'UPLOADING'], ''),
    ('CloudUploaderUtils', 'lib/uploader/native/CloudUploaderUtils.tsx', ['default', 'prepareMessagePayload', 'getUploadPayload'], 'Anonymous file names'),
    ('ClydeIcon', 'design/components/Icon/native/redesign/generated/ClydeIcon.tsx', ['ClydeIcon'], 'Remove anything: Discord join date'),
    ('ConnectedAccountsStore', 'stores/ConnectedAccountsStore.tsx', ['default'], 'Listen along'),
    ('ConsentActionCreators', 'actions/ConsentActionCreators.tsx', ['setConsents'], 'Badge Completer'),
    ('ConsentStore', 'stores/ConsentStore.tsx', ['default'], 'Badge Completer'),
    ('ContextMenu', 'design/components/ContextMenu/native/ContextMenu.native.tsx', ['ContextMenu'], 'Remove anything: attach button wrapper'),
    ('ContextMenuItem', 'design/components/ContextMenu/native/ContextMenuItem.native.tsx', ['ContextMenuItem'], 'Remove anything: marks profile menu items'),
    ('ContextMenuPopout', 'design/components/ContextMenu/native/ContextMenuPopout.native.tsx', ['ContextMenuPopout'], ''),
    ('ContextMenuState', 'design/components/ContextMenu/native/ContextMenuState.native.tsx', ['hideContextMenu'], 'Remove anything: closes the menu before asking'),
    ('CopyIcon', 'design/components/Icon/native/redesign/generated/CopyIcon.tsx', ['CopyIcon'], ''),
    ('createChannelStream', 'modules/messages/native/createChannelStream.tsx', ['default'], 'Hide blocked or ignored messages'),
    ('createSettingsList', 'modules/settings/native/renderer/SettingBuilders.tsx', ['createToggle', 'createStatic', 'createRoute'], ''),
    ('createStyles', 'design/components/Styles/native/createStyles.tsx', ['experimental_createToken', 'createStyles', 'createLegacyClassComponentStyles'], ''),
    ('CrownIcon', 'design/components/Icon/native/redesign/generated/CrownIcon.tsx', ['CrownIcon'], ''),
    ('CustomEmojiContent', 'modules/messages/native/emoji/CustomEmojiContent.tsx', ['default'], 'Remove anything: Get Nitro button'),
    ('DesignText', 'design/components/Text/native/Text.tsx', ['TextStyleSheet', 'Text', 'Heading'], ''),
    ('DesignVoid', 'design/void/native.tsx', ['Button', 'NitroWheel'], 'Remove anything: NitroWheel icon'),
    ('DeveloperExperimentStore', 'stores/DeveloperExperimentStore.tsx', ['default'], 'Unlock Discord experiments'),
    ('DiscordConstants', None, ['A11Y_RUNTIME_VIOLATION', 'ACCOUNT_SCHEDULED_FOR_DELETION', 'MessageTypesSets', 'Endpoints'], ''),
    ('Dispatcher', None, ['default', 'DispatchBand', 'STORAGE_KEY_LOG_DISPATCHES'], 'Flux Dispatcher instance (578 is only the class)'),
    ('DocumentPicker', None, ['pick', 'saveDocuments', 'keepLocalCopy', 'errorCodes', 'isErrorWithCode', 'types'], 'Backup and restore, 1.16.0'),
    ('DoorExitIcon', 'design/components/Icon/native/redesign/generated/DoorExitIcon.tsx', ['DoorExitIcon'], ''),
    ('DoubleCheckmarkIcon', 'design/components/Icon/native/redesign/generated/DoubleCheckmarkIcon.tsx', ['DoubleCheckmarkIcon'], ''),
    ('DoubleTapEmojiEditNudge', 'modules/double_tap_to_react/native/DoubleTapEmojiEditNudge.tsx', ['DoubleTapEmojiEditNudge'], ''),
    ('DoubleTapReminderToast', 'modules/double_tap_to_react/native/DoubleTapReminderToast.tsx', ['maybeShowDoubleTapReminderToast'], ''),
    ('DoubleTapToReactChatInputBanner', 'modules/double_tap_to_react/native/DoubleTapToReactChatInputBanner.tsx', ['DoubleTapToReactChatInputBanner'], ''),
    ('DoubleTapToReactUtils', 'modules/double_tap_to_react/native/DoubleTapToReactUtils.tsx', ['getFallbackDoubleTapDisambiguatedEmoji', 'reactionEmojiFromSettingsValue', 'disambiguatedEmojiFromSettingsValue'], ''),
    ('DownloadIcon', 'design/components/Icon/native/redesign/generated/DownloadIcon.tsx', ['DownloadIcon'], ''),
    ('EmbedIcon', 'design/components/Icon/native/redesign/generated/EmbedIcon.tsx', ['EmbedIcon'], 'Fix link previews'),
    ('Emoji', 'modules/emojis/native/Emoji.tsx', ['default'], ''),
    ('EmojiActionCreators', 'actions/EmojiActionCreators.tsx', ['uploadEmoji'], 'Clone emojis and stickers'),
    ('EmojiPermissions', 'modules/premium/ProductCatalog.tsx', ['ANIMATED_EMOJIS', 'EMOJIS_EVERYWHERE', 'STICKERS_EVERYWHERE', 'CLIENT_THEMES'], ''),
    ('EmojiRow', 'modules/action_sheet/native/components/EmojiRow.tsx', ['default'], 'Remove anything: quick reactions in the message menu'),
    ('EmojiStore', 'modules/emojis/EmojiStore.tsx', ['Unloaded', 'Loading', 'Loaded'], ''),
    ('EnvelopeIcon', 'design/components/Icon/native/redesign/generated/EnvelopeIcon.tsx', ['EnvelopeIcon'], ''),
    ('ExperimentStore', 'modules/experiments/ExperimentStore.tsx', ['default', 'registerExperiment'], 'Unlock Discord experiments'),
    ('EyeDropperIcon', 'design/components/Icon/native/redesign/generated/EyeDropperIcon.tsx', ['EyeDropperIcon'], ''),
    ('EyeIcon', 'design/components/Icon/native/redesign/generated/EyeIcon.tsx', ['EyeIcon'], ''),
    ('EyeSlashIcon', 'design/components/Icon/native/redesign/generated/EyeSlashIcon.tsx', ['EyeSlashIcon'], ''),
    ('FacebookNeutralIcon', 'design/components/Icon/native/redesign/generated/FacebookNeutralIcon.tsx', ['FacebookNeutralIcon'], 'Fix link previews'),
    ('FastListRenderSections', 'modules/guilds_bar/native/GuildsBarConstants.tsx', ['MESSAGES', 'FAVORITES', 'PENDING_JOIN_REQUESTS'], ''),
    ('FileIcon', 'design/components/Icon/native/redesign/generated/FileIcon.tsx', ['FileIcon'], 'View raw data'),
    ('FileUpIcon', 'design/components/Icon/native/redesign/generated/FileUpIcon.tsx', ['FileUpIcon'], 'Compress big files'),
    ('FiltersHorizontalIcon', 'design/components/Icon/native/redesign/generated/FiltersHorizontalIcon.tsx', ['FiltersHorizontalIcon'], 'translate bar, #82'),
    ('FlagIcon', 'design/components/Icon/native/redesign/generated/FlagIcon.tsx', ['FlagIcon'], 'Remove anything: Report'),
    ('FolderIcon', 'design/components/Icon/native/redesign/generated/FolderIcon.tsx', ['FolderIcon'], ''),
    ('ForegroundServiceManager', 'modules/foreground_service/mobile/ForegroundServiceManager.android.tsx', ['default'], ''),
    ('Form', 'design/void/Form/native/index.tsx', ['Form', 'FormArrow', 'FormCheckbox'], ''),
    ('FormSwitch', 'design/components/Forms/native/FormSwitch.native.tsx', ['FormSwitch'], ''),
    ('ForumComposer', 'modules/forums/native/composer/ForumComposer.tsx', ['default'], 'Send long messages keeps the real limit'),
    ('ForumIcon', 'design/components/Icon/native/redesign/generated/ForumIcon.tsx', ['ForumIcon'], 'View raw data'),
    ('FriendsIcon', 'design/components/Icon/native/redesign/generated/FriendsIcon.tsx', ['FriendsIcon'], ''),
    ('FullscreenEnterIcon', 'design/components/Icon/native/redesign/generated/FullscreenEnterIcon.tsx', ['FullscreenEnterIcon'], 'Load full-quality images'),
    ('GameControllerIcon', 'design/components/Icon/native/redesign/generated/GameControllerIcon.tsx', ['GameControllerIcon'], ''),
    ('GatewaySocketSingleton', 'modules/gateway/GatewaySocketSingleton.tsx', ['handleIdentify', 'socket', 'localPresenceState'], ''),
    ('GestureComponents', None, ['LegacyScrollView', 'LegacyFlatList', 'LegacyTextInput', 'shouldCancelWhenOutside'], 'react-native-gesture-handler GestureComponents (View raw data sideways scrolling)'),
    ('getGuildsBarGuildMenuItems', 'modules/guilds_bar/native/utils/getGuildsBarGuildMenuItems.tsx', ['default'], 'Server info menu row'),
    ('getPreCompressionFileSize', 'lib/uploader/native/getPreCompressionFileSize.tsx', ['getPreCompressionFileSize'], 'Compress big files: size gate'),
    ('GifIcon', 'design/components/Icon/native/redesign/generated/GifIcon.tsx', ['GifIcon'], 'Bring back Tenor GIFs'),
    ('GIFPickerActionCreators', 'actions/GIFPickerActionCreators.tsx', ['trackSearchStart', 'trackSearchResultViewed', 'search'], ''),
    ('GIFPickerHeader', 'modules/gif_picker/native/GIFPickerHeader.tsx', ['default'], 'Bring back Tenor GIFs: provider menu'),
    ('GIFPickerViewStore', 'stores/views/GIFPickerViewStore.tsx', ['default'], 'Bring back Tenor GIFs: current search'),
    ('GifProvider', 'modules/gif_picker/GifProvider.tsx', ['GIF_PROVIDER', 'GIF_PROVIDER_EMBED_NAME', 'getSearchPlaceholder'], 'Bring back Tenor GIFs'),
    ('GiftIcon', 'design/components/Icon/native/redesign/generated/GiftIcon.tsx', ['GiftIcon'], ''),
    ('GlobeEarthIcon', 'design/components/Icon/native/redesign/generated/GlobeEarthIcon.tsx', ['GlobeEarthIcon'], ''),
    ('GorhomBottomSheet', None, ['BottomSheetScrollView', 'BottomSheetFlatList', 'BottomSheetModal'], 'Server info sheet scrolling'),
    ('GroupIcon', 'design/components/Icon/native/redesign/generated/GroupIcon.tsx', ['GroupIcon'], ''),
    ('GuildActionCreators', 'actions/GuildActionCreators.tsx', ['default', 'requestMembersById', 'deleteGuild', 'joinGuild', 'transitionToGuildSync'], 'Preview servers without joining: joinGuild lurker'),
    ('GuildActionSheetActions', 'modules/guild_action_sheet/native/components/GuildActionSheetActions.tsx', ['GuildUnreadAction', 'GuildActionSheetSecondaryActions'], 'Remove anything: server menu rows'),
    ('GuildActionSheetEmojiSection', 'modules/guild_action_sheet/native/components/GuildActionSheetEmojiSection.tsx', ['default'], 'Remove anything: Server Emoji'),
    ('GuildActionSheetHeader', 'modules/guild_action_sheet/native/components/GuildActionSheetHeader.tsx', ['default'], 'Remove anything: Community Server pill'),
    ('GuildActionSheetJoinRequestRow', 'modules/guild_action_sheet/native/components/GuildActionSheetProgress.tsx', ['default'], ''),
    ('GuildActionSheetTabItems', 'modules/guild_action_sheet/native/components/GuildActionSheetTabItems.tsx', ['default'], 'Remove anything: Boost / Invite / Notifications'),
    ('GuildAvailabilityStore', 'stores/GuildAvailabilityStore.tsx', ['default', 'isUnavailable'], "Alert when you're removed"),
    ('GuildBoostingUtils', 'utils/GuildBoostingUtils.tsx', ['getMaxEmojiSlots', 'getTotalStickerCountForTier'], 'Clone emojis and stickers: free slots'),
    ('GuildChannelsStore', 'stores/GuildChannelStore.tsx', ['default', 'GUILD_SELECTABLE_CHANNELS_KEY', 'GUILD_VOCAL_CHANNELS_KEY'], ''),
    ('GuildMediaStateStore', 'modules/guilds_bar/GuildMediaStateStore.tsx', ['GuildMediaStateStore'], 'Hidden channels keeps its real VIEW_CHANNEL answers'),
    ('GuildMemberCountStore', 'stores/GuildMemberCountStore.tsx', ['default', 'getMemberCount', 'getOnlineCount'], ''),
    ('GuildMemberStore', 'stores/GuildMemberStore.tsx', ['GUILD', 'USER', 'default'], ''),
    ('GuildReadStateStore', 'stores/GuildReadStateStore.tsx', ['default'], ''),
    ('GuildRoleStore', 'stores/GuildRoleStore.tsx', ['default', 'getNumRoles'], ''),
    ('GuildsBarFolderMenuItems', 'modules/guilds_bar/native/GuildsBarFolderMenuItems.tsx', ['getGuildFolderMenuItems'], 'exceptions folder menu row'),
    ('GuildScheduledEventStore', 'modules/guild_scheduled_events/GuildScheduledEventStore.tsx', ['default', 'getGuildScheduledEventsForGuild'], ''),
    ('GuildSearchAndInvite', 'modules/channel_list_v2/native/components/GuildSearchAndInvite.tsx', ['default'], 'Remove anything: Search / Invite / Events'),
    ('GuildSettingsActionCreators', 'modules/guild_settings/GuildSettingsActionCreators.tsx', ['default', 'leaveGuild', 'deleteGuild'], "Alert when you're removed"),
    ('GuildSettingsModalLanding', 'modules/guild_settings/native/GuildSettingsModalLanding.tsx', ['default'], 'Edit servers locally: imports the real GuildStore'),
    ('GuildSettingsStore', 'modules/guild_settings/GuildSettingsStore.tsx', ['default', 'EMPTY_METADATA'], 'Edit servers locally: imports the real GuildStore'),
    ('GuildStickersStore', 'modules/stickers/GuildStickersStore.tsx', ['default', 'getStickersByGuildId'], ''),
    ('GuildStore', 'stores/GuildStore.tsx', ['default'], ''),
    ('GuildSubscriptionsActionCreators', 'actions/GuildSubscriptionsActionCreators.tsx', ['subscribeGuild'], ''),
    ('HapticFeedbackTypes', 'modules/haptics/HapticFeedbackTypes.tsx', ['IMPACT_LIGHT', 'IMPACT_MEDIUM', 'SELECTION', 'default'], ''),
    ('HapticUtils', 'modules/haptics/HapticUtils.native.tsx', ['HapticFeedbackTypes', 'triggerHapticFeedback'], ''),
    ('HashmarkIcon', 'design/components/Icon/native/redesign/generated/HashmarkIcon.tsx', ['HashmarkIcon'], ''),
    ('HeadphonesIcon', 'design/components/Icon/native/redesign/generated/HeadphonesIcon.tsx', ['HeadphonesIcon'], 'Keep Bluetooth audio clear in calls, Listen along'),
    ('HeadphonesSlashIcon', 'design/components/Icon/native/redesign/generated/HeadphonesSlashIcon.tsx', ['HeadphonesSlashIcon'], 'Fake deafen'),
    ('HTTPUtils', '../discord_common/js/packages/http-utils/HTTPUtils.tsx', ['INVALID_FORM_BODY_ERROR_CODE', 'convertSkemaError', 'stringifyErrors', 'HTTP'], ''),
    ('IconButton', 'design/components/Button/native/IconButton.native.tsx', ['IconButton'], 'Remove anything: Messages header search / new message'),
    ('ICYMIStore', 'modules/icymi/ICYMIStore.tsx', ['ICYMIStore'], 'Hidden channels keeps its real VIEW_CHANNEL answers'),
    ('IdIcon', 'design/components/Icon/native/redesign/generated/IdIcon.tsx', ['IdIcon'], ''),
    ('ImageIcon', 'design/components/Icon/native/redesign/generated/ImageIcon.tsx', ['ImageIcon'], ''),
    ('ImagePlusIcon', 'design/components/Icon/native/redesign/generated/ImagePlusIcon.tsx', ['ImagePlusIcon'], ''),
    ('ImagesIcon', 'design/components/Icon/native/redesign/generated/ImagesIcon.tsx', ['ImagesIcon'], 'Bring back Tenor GIFs'),
    ('ImageSparkleIcon', 'design/components/Icon/native/redesign/generated/ImageSparkleIcon.tsx', ['ImageSparkleIcon'], 'Icon packs'),
    ('ImageUtils', 'utils/native/ImageUtils.tsx', ['default', 'getMobileOptimizedSrc', 'getSrcWithWidthAndHeight'], 'Load full-quality images'),
    ('ImageWarningIcon', 'design/components/Icon/native/redesign/generated/ImageWarningIcon.tsx', ['ImageWarningIcon'], 'Bring back Tenor GIFs'),
    ('InstagramNeutralIcon', 'design/components/Icon/native/redesign/generated/InstagramNeutralIcon.tsx', ['InstagramNeutralIcon'], 'Fix link previews'),
    ('Intl', 'intl/index.native.tsx', ['intl', 'getSystemLocale', 'getAvailableLocales'], 'Intl / Locale strings'),
    ('InviteDetails', 'modules/accept_invite/native/InviteDetails.tsx', ['ACCEPT', 'DECLINE', 'default'], 'Preview servers without joining: Preview button on the join screen'),
    ('isMessageMentioned', 'modules/messages/isMessageMentioned.tsx', ['isRawMessageMentioned', 'isMentioned', 'mention_roles'], 'Message highlights: role mentions'),
    ('isStaffFromRawUser', 'modules/user/isStaffFromRawUser.tsx', ['default'], ''),
    ('JumpToPresentArrowAsset', None, ['__packager_asset', 'registerAsset'], ''),
    ('JumpToPresentButton', 'components_native/chat/JumpToPresentButton.tsx', ['default'], ''),
    ('JumpToPresentPill', 'modules/chat_input/native/ChatFloatingNavButton.tsx', ['default'], ''),
    ('KeyboardIcon', 'design/components/Icon/native/redesign/generated/KeyboardIcon.tsx', ['KeyboardIcon'], ''),
    ('KeyIcon', 'design/components/Icon/native/redesign/generated/KeyIcon.tsx', ['KeyIcon'], ''),
    ('LanguageIcon', 'design/components/Icon/native/redesign/generated/LanguageIcon.tsx', ['LanguageIcon'], ''),
    ('LaptopPhoneIcon', 'design/components/Icon/native/redesign/generated/LaptopPhoneIcon.tsx', ['LaptopPhoneIcon'], ''),
    ('LettersIcon', 'design/components/Icon/native/redesign/generated/LettersIcon.tsx', ['LettersIcon'], ''),
    ('LinkExternalSmallIcon', 'design/components/Icon/native/redesign/generated/LinkExternalSmallIcon.tsx', ['LinkExternalSmallIcon'], ''),
    ('LinkIcon', 'design/components/Icon/native/redesign/generated/LinkIcon.tsx', ['LinkIcon'], ''),
    ('ListBulletsIcon', 'design/components/Icon/native/redesign/generated/ListBulletsIcon.tsx', ['ListBulletsIcon'], ''),
    ('LocaleStore', 'modules/user_settings/LocaleStore.tsx', ['default'], ''),
    ('LocalVoiceStateManager', 'modules/gateway/LocalVoiceStateManager.tsx', ['default'], 'Fake deafen'),
    ('LockIcon', 'design/components/Icon/native/redesign/generated/LockIcon.tsx', ['LockIcon'], ''),
    ('Login', 'modules/auth/native/components/Login.tsx', ['default', 'LinkButton'], 'Login: Add account screen (Account switcher)'),
    ('LongPressForumPostActionSheet', 'modules/action_sheet/native/components/LongPressForumPostActionSheet.tsx', ['default'], 'View raw data menu row'),
    ('LongPressMessageActionSheet', 'modules/messages/native/long_press/LongPressMessageActionSheet.tsx', ['default'], ''),
    ('LongPressMessageActionSheetUtils', 'modules/messages/native/long_press/LongPressMessageActionSheetUtils.tsx', ['getContextBarCancelReason', 'handleEdit', 'handleCreateThread'], ''),
    ('LurkingStore', 'modules/lurker_mode/LurkingStore.tsx', ['default'], ''),
    ('MagicWandIcon', 'design/components/Icon/native/redesign/generated/MagicWandIcon.tsx', ['MagicWandIcon'], ''),
    ('MagnifyingGlassIcon', 'design/components/Icon/native/redesign/generated/MagnifyingGlassIcon.tsx', ['MagnifyingGlassIcon'], ''),
    ('ManageAccountsConstants', 'modules/multi_account/native/ManageAccountsConstants.tsx', ['MANAGE_ACCOUNTS', 'LOGIN', 'ACCOUNT_DISABLED_OR_DELETION_SCHEDULED'], ''),
    ('ManageAccountsModal', 'modules/multi_account/native/ManageAccountsModal.tsx', ['default'], 'Account switcher'),
    ('markGuildsAsRead', 'modules/guild/markGuildsAsRead.tsx', ['default'], ''),
    ('MarkupChannelMentionRule', 'modules/markup/MarkupChannelMentionRule.tsx', ['default', 'getChannel', 'parseChannel'], ''),
    ('MaskedLinkStore', 'stores/MaskedLinkStore.tsx', ['default'], 'Always trust'),
    ('MediaEngineContextTypes', '../discord_common/js/packages/media-engine/Constants.tsx', ['MediaEngineContextTypes'], 'Voice channel options'),
    ('MediaEngineStore', 'stores/MediaEngineStore.tsx', ['default'], 'Badge Completer'),
    ('MediaKeyboardBottomSheetActions', 'modules/media_keyboard/native/components/MediaKeyboardBottomSheetActions.tsx', ['default'], 'Hide extra buttons: attach menu'),
    ('MediaKeyboardButtonIcon', 'modules/media_keyboard/native/MediaKeyboardButtonIcon.tsx', ['MediaKeyboardButtonIcon'], 'Remove anything: attach button'),
    ('MediaSourceUtil', 'modules/media_viewer/native/MediaSourceUtil.tsx', ['extractMediaFromAttachment', 'extractMediaFromEmbed', 'extractMediaFromMessageComponents', 'extractMediaSourcesFromMessage', 'extractMediaSourcesFromEmbed', 'extractMediaSourcesFromComponent'], 'Load full-quality images'),
    ('MediaViewerHeader', 'modules/media_viewer/native/components/overlay/MediaViewerOverlayButtonFavoriteGIF.tsx', ['default'], ''),
    ('MessageActionCreators', 'actions/MessageActionCreators.tsx', ['default'], ''),
    ('MessageDataSnowflakeUtils', 'modules/messages/native/snowflake/MessageDataSnowflakeUtils.tsx', ['getNativeSyntheticEventData'], 'Download voice messages'),
    ('MessageEmojiActionSheet', 'modules/messages/native/emoji/MessageEmojiActionSheet.tsx', ['default'], 'Clone emojis and stickers'),
    ('MessageParser', 'modules/messages/MessageParser.tsx', ['default', 'parseAndRebuild', 'createParserState'], ''),
    ('MessageRecordUtils', 'modules/messages/MessageRecordUtils.tsx', ['createMessageRecord', 'updateServerMessage', 'updateMessageRecord'], ''),
    ('MessageRequestsButton', 'modules/main_tabs_v2/native/shared_components/MessageRequestsButton.tsx', ['default'], 'Remove anything: message requests'),
    ('MessageRequestStore', 'modules/message_request/MessageRequestStore.tsx', ['getMessageRequestsCount'], 'Remove anything: message requests count'),
    ('MessageRequestUtils', 'modules/message_request/MessageRequestUtils.tsx', ['filterOutMessageRequestsAndSpam', 'filterOutMessageRequestsAndSpamById', 'isMessageRequestOrSpamRequest'], ''),
    ('MessagesHandlers', 'modules/messages/native/MessagesHandlers.tsx', ['MessagesHandlers'], ''),
    ('MessagesHeader', 'modules/main_tabs_v2/native/tabs/messages/MessagesHeader.tsx', ['default', 'getMessagesHeaderHeight'], 'Remove anything: Messages tab buttons'),
    ('MessagesItemChannelContent', 'modules/main_tabs_v2/native/tabs/messages/items/channel/MessagesItemChannelContent.tsx', ['default'], ''),
    ('MessageStore', 'stores/MessageStore.tsx', ['default'], ''),
    ('MicrophoneIcon', 'design/components/Icon/native/redesign/generated/MicrophoneIcon.tsx', ['MicrophoneIcon'], 'preview message bar'),
    ('MobileAudioSound', 'modules/sound_playback/native/SoundUtils.tsx', ['MobileAudioSound'], 'Voice channel options'),
    ('MobilePhoneIcon', 'design/components/Icon/native/redesign/generated/MobilePhoneIcon.tsx', ['MobilePhoneIcon'], ''),
    ('ModalAPI', 'modules/main_tabs_v2/helpers/NavigationRouteUtils.native.tsx', ['navigateToChannel', 'navigateToRootTab', 'pushModal', 'popModal'], ''),
    ('MoreHorizontalIcon', 'design/components/Icon/native/redesign/generated/MoreHorizontalIcon.tsx', ['MoreHorizontalIcon'], 'preview server header'),
    ('MultiAccountActionCreators', 'modules/multi_account/MultiAccountActionCreators.tsx', ['validateMultiAccountTokens', 'switchAccount', 'moveAccount'], ''),
    ('MultiAccountConstants', 'modules/multi_account/Constants.tsx', ['YOU_ACCOUNT_ACTION_SHEET', 'CHOOSE_ACCOUNT', 'MANAGE_ACCOUNTS_MODAL'], ''),
    ('MultiAccountStore', 'modules/multi_account/MultiAccountStore.tsx', ['INVALID', 'VALIDATING', 'VALID'], ''),
    ('MurmurHashV3', None, ['murmur', 'noConflict'], ''),
    ('MusicIcon', 'design/components/Icon/native/redesign/generated/MusicIcon.tsx', ['MusicIcon'], 'Compress big files'),
    ('NativeAudioManagerModule', '../discord_common/js/packages/rtn-codegen/js/NativeAudioManagerModule.tsx', ['AudioDeviceType', 'getInvalidAndroidDevice'], 'Voice channel options'),
    ('NativeFileModule', '../discord_common/js/packages/rtn-codegen/js/NativeFileModule.tsx', ['default'], ''),
    ('NativeMediaManagerModule', '../discord_common/js/packages/rtn-codegen/js/NativeMediaManagerModule.tsx', ['default'], 'Download voice messages'),
    ('NativePermissionManagerModule', '../discord_common/js/packages/rtn-codegen/js/NativePermissionManagerModule.tsx', ['default'], ''),
    ('NavigationUtils', 'modules/routing/router_utils.tsx', ['shouldNavigate', 'transitionTo', 'transitionToGuild'], ''),
    ('NavigatorHeader', 'design/components/Navigator/native/NavigatorHeader.native.tsx', ['default', 'HeaderBackImage'], 'Account switcher'),
    ('NitroUpsellButton', 'modules/premium/components/native/NitroUpsellButton.tsx', ['default'], ''),
    ('NitroWheelIcon', 'design/components/Icon/native/redesign/generated/NitroWheelIcon.tsx', ['NitroWheelIcon'], ''),
    ('NotificationTextUtils', 'modules/notifications/NotificationTextUtils.tsx', ['shouldNotify'], 'Banners in Do Not Disturb'),
    ('NotificationTokenManager', 'modules/notifications/native/NotificationTokenManager.tsx', ['default'], ''),
    ('OAuth2AuthorizeModal', 'modules/oauth2/native/OAuth2AuthorizeModal.tsx', ['default'], ''),
    ('openManageAccountsModal', 'modules/multi_account/native/openManageAccountsModal.tsx', ['default'], ''),
    ('openMediaModal', 'modules/media_viewer/native/components/openMediaModal.tsx', ['openMediaModal'], 'Download profile pictures and banners'),
    ('OrbsIcon', 'design/components/Icon/native/redesign/generated/OrbsIcon.tsx', ['OrbsIcon'], ''),
    ('PaintbrushThinIcon', 'design/components/Icon/native/redesign/generated/PaintbrushThinIcon.tsx', ['PaintbrushThinIcon'], ''),
    ('PaintPaletteIcon', 'design/components/Icon/native/redesign/generated/PaintPaletteIcon.tsx', ['PaintPaletteIcon'], ''),
    ('PaperIcon', 'design/components/Icon/native/redesign/generated/PaperIcon.tsx', ['PaperIcon'], ''),
    ('PauseGatewaySocket', 'modules/gateway/PauseGatewaySocket.tsx', ['getIsPaused', 'setIsPaused'], ''),
    ('PauseIcon', 'design/components/Icon/native/redesign/generated/PauseIcon.tsx', ['PauseIcon'], 'preview player'),
    ('PencilIcon', 'design/components/Icon/native/redesign/generated/PencilIcon.tsx', ['PencilIcon'], ''),
    ('PencilSparkleIcon', 'design/components/Icon/native/redesign/generated/PencilSparkleIcon.tsx', ['PencilSparkleIcon'], 'Local edit'),
    ('PendingReplyActionCreators', 'modules/replies/PendingReplyActionCreators.tsx', ['createPendingReply', 'createShallowPendingReply'], 'Reply without pinging'),
    ('PermissionStore', 'stores/PermissionStore.tsx', ['default'], ''),
    ('PhoneHangUpIcon', 'design/components/Icon/native/redesign/generated/PhoneHangUpIcon.tsx', ['PhoneHangUpIcon'], ''),
    ('PhoneCallIcon', 'design/components/Icon/native/redesign/generated/PhoneCallIcon.tsx', ['PhoneCallIcon'], ''),
    ('PhoneIcon', 'design/components/Icon/native/redesign/generated/PhoneIcon.tsx', ['PhoneIcon'], 'Voice channel options'),
    ('PinIcon', 'design/components/Icon/native/redesign/generated/PinIcon.tsx', ['PinIcon'], 'Icon packs preview'),
    ('PlayIcon', 'design/components/Icon/native/redesign/generated/PlayIcon.tsx', ['PlayIcon'], 'preview Watch button'),
    ('playInAppMessageSound', 'modules/notifications/native/playInAppMessageSound.tsx', ['playInAppMessageSound'], 'Banners in Do Not Disturb: no sound'),
    ('PlusLargeIcon', 'design/components/Icon/native/redesign/generated/PlusLargeIcon.tsx', ['PlusLargeIcon'], 'preview message bar'),
    ('PollsIcon', 'design/components/Icon/native/redesign/generated/PollsIcon.tsx', ['PollsIcon'], 'Hide extra buttons'),
    ('PreloadedUserSettingsProto', '../discord_common/js/packages/protos/discord_protos/discord_users/v1/preloaded_user_settings.tsx', ['ClientThemeSettings'], 'ClientThemeSettings proto (Unlock Nitro themes)'),
    ('PremiumUtils', 'utils/PremiumUtils.tsx', ['BUNDLE', 'TIER_0', 'TIER_1'], ''),
    ('PresenceStore', 'stores/PresenceStore.tsx', ['default', 'sortActivity'], ''),
    ('PressableOpacity', 'design/void/Pressables/native/Pressables.tsx', ['PressableOpacity'], 'translate bar, #82'),
    ('PrivateChannelButtons', 'modules/main_tabs_v2/native/channel/header/PrivateChannelButtons.tsx', ['default'], 'Remove anything: DM call / video / search'),
    ('PrivateChannelCallUtils', 'utils/native/PrivateChannelCallUtils.tsx', ['openGuildVoiceModal', 'navigateToVoiceChannel', 'openChannelCallModal'], 'Hidden channels asks before a locked voice channel opens'),
    ('PrivateChannelHeader', 'modules/main_tabs_v2/native/channel/header/PrivateChannelHeader.tsx', ['default'], ''),
    ('PrivateChannelReadStateStore', 'stores/PrivateChannelReadStateStore.tsx', ['default'], ''),
    ('PrivateChannelSortStore', 'stores/views/PrivateChannelSortStore.tsx', ['default'], 'Read all, more than 20 unread DMs'),
    ('ProtobufWrappers', '../discord_common/js/packages/protos/google/protobuf/wrappers.tsx', ['UInt64Value', 'UInt32Value', 'FloatValue'], 'Unlock Nitro themes'),
    ('PushNotification', 'lib/pushnotification/PushNotification.tsx', ['default'], ''),
    ('PushNotificationActionCreators', 'actions/native/PushNotificationActionCreators.tsx', ['default', 'setPushPermissionState'], ''),
    ('PuzzlePieceIcon', 'design/components/Icon/native/redesign/generated/PuzzlePieceIcon.tsx', ['PuzzlePieceIcon'], ''),
    ('QuestActionCreators', 'modules/quests/QuestActionCreators.tsx', ['SUCCESS', 'UNKNOWN_ERROR', 'fetchCurrentQuests'], ''),
    ('QuestDataUtils', 'modules/quests/utils/QuestDataUtils.tsx', ['THIRTY_DAYS_MS', 'earnedDecisionIsValid', 'findQuestOrReplacement'], ''),
    ('QuestDock', 'modules/quests/native/QuestDock/QuestDock.tsx', ['PENDING', 'SUCCEEDED', 'FAILED'], ''),
    ('QuestsIcon', 'design/components/Icon/native/redesign/generated/QuestsIcon.tsx', ['QuestsIcon'], ''),
    ('QuestStore', 'modules/quests/QuestStore.tsx', ['default'], ''),
    ('questUserStatusFromServer', 'modules/quests/utils/QuestServerUtils.tsx', ['isQuestWithKnownConfigVersion', 'questConfigFromServer', 'questUserStatusFromServer'], ''),
    ('QuoteIcon', 'design/components/Icon/native/redesign/generated/QuoteIcon.tsx', ['QuoteIcon'], ''),
    ('RawColors', '../discord_common/js/packages/tokens/colors/generated/raw-color-definitions.tsx', ['_private', 'RawColors'], ''),
    ('RawGuildEmojiStore', 'modules/emojis/RawGuildEmojiStore.tsx', ['default', 'getGuildEmojis'], ''),
    ('React', None, ['exports'], ''),
    ('ReactionIcon', 'design/components/Icon/native/redesign/generated/ReactionIcon.tsx', ['ReactionIcon'], ''),
    ('ReactNative', None, ['AccessibilityInfo', 'Alert', 'AppRegistry', 'Pressable'], ''),
    ('ReadStateActionCreators', 'actions/ReadStateActionCreators.tsx', ['ack', 'ackCategory', 'ackChannel'], ''),
    ('ReadStateStore', 'stores/ReadStateStore.tsx', ['IS_GUILD_CHANNEL', 'IS_THREAD', 'IS_MENTION_LOW_IMPORTANCE'], ''),
    ('ReadStateTypes', 'modules/read_states/ReadStateConstants.tsx', ['CHANNEL', 'GUILD_EVENT', 'NOTIFICATION_CENTER'], ''),
    ('Reanimated', None, ['makeMutable', 'withTiming', 'Easing', 'FlipInEasyX'], 'react-native-reanimated (Expand the message bar: the shared height reserve)'),
    ('RedditNeutralIcon', 'design/components/Icon/native/redesign/generated/RedditNeutralIcon.tsx', ['RedditNeutralIcon'], 'Fix link previews'),
    ('RedesignChannelListConstants', 'modules/channel_list_v2/native/RedesignChannelListConstants.tsx', ['SEARCH_BAR_MARGIN_BOTTOM'], 'Remove anything: search row margin'),
    ('RedesignGuildHeader', 'modules/channel_list_v2/native/RedesignGuildHeader.tsx', ['useRedesignGuildHeaderHeight'], 'Remove anything: channel list header closes up'),
    ('ReferencedMessageStore', 'modules/replies/ReferencedMessageStore.tsx', ['default'], 'Hide blocked or ignored messages: replies'),
    ('RefreshIcon', 'design/components/Icon/native/redesign/generated/RefreshIcon.tsx', ['RefreshIcon'], ''),
    ('register', 'modules/auth/register.tsx', ['default', 'registerFull'], 'Account switcher'),
    ('RegistrationStepsUtils', 'modules/auth/native/RegistrationStepsUtils.tsx', ['getAllAuthScreens'], 'Account switcher'),
    ('RegistrationUIStore', 'modules/auth/native/RegistrationUIStore.tsx', ['resetRegistration'], 'Account switcher'),
    ('RegistrationUtils', 'modules/auth/native/RegistrationUtils.tsx', ['BackButtonWithTracking', 'getTrackRegTransition'], 'Account switcher'),
    ('RelationshipActionCreators', 'actions/RelationshipActionCreators.tsx', ['default', 'removeFriend', 'removeRelationship'], "Alert when you're removed"),
    ('RelationshipStore', 'stores/RelationshipStore.tsx', ['default'], ''),
    ('replyToMessage', 'modules/replies/native/replyToMessage.tsx', ['default'], ''),
    ('resolveAssetSource', None, ['pickScale', 'setCustomSourceTransformer', 'addCustomSourceTransformer', 'default'], 'Icon packs'),
    ('RetryIcon', 'design/components/Icon/native/redesign/generated/RetryIcon.tsx', ['RetryIcon'], 'preview Start over / New people'),
    ('RNEnvironment', None, ['enableIntersectionObserverByDefault', 'enableMutationObserverByDefault'], 'RN Environment setup'),
    ('RNImage', None, ['displayName', 'getSize', 'prefetch', 'resolveAssetSource', 'default'], 'Icon packs'),
    ('RootNavigationRef', 'modules/main_tabs_v2/RootNavigationRef.native.tsx', ['getRootNavigationRef'], ''),
    ('RootThemeContextProvider', 'design/components/ThemeContextProvider/native/RootThemeContextProvider.native.tsx', ['RootThemeContextProvider', 'DisableCustomTheme'], 'Custom themes re-keys its memoized context'),
    ('RowGenerator', 'modules/messages/native/renderer/RowGenerator.tsx', ['default'], ''),
    ('SavedMessagesActions', 'modules/saved_messages/SavedMessagesActions.tsx', ['upsertSavedMessage', 'deleteSavedMessage', 'fetchAndUpdateSavedMessages', 'fetchBookmarks'], 'Local bookmarks'),
    ('SavedMessagesStore', 'modules/saved_messages/SavedMessagesStore.tsx', ['default', 'getComparator'], 'Local bookmarks'),
    ('ScheduledMessageEditContentModal', 'modules/scheduled_messages/native/ScheduledMessageEditContentModal.tsx', ['default'], 'Send long messages keeps the real limit'),
    ('ScreenIcon', 'design/components/Icon/native/redesign/generated/ScreenIcon.tsx', ['ScreenIcon'], ''),
    ('SearchBar', 'design/components/Search/native/SearchBar.native.tsx', ['SearchBar'], 'Venus search fields'),
    ('SegmentedControlItem', 'design/components/SegmentedControl/native/SegmentedControlItem.native.tsx', ['SegmentedControlItem'], 'Remove anything: marks profile tabs'),
    ('SegmentedControlState', 'design/components/SegmentedControl/native/SegmentedControlState.native.tsx', ['useSegmentedControlState'], 'Remove anything: profile tabs'),
    ('SelectedChannelActionCreators', 'actions/SelectedChannelActionCreators.tsx', ['default'], 'Voice channel options'),
    ('SelectedChannelStore', 'stores/SelectedChannelStore.tsx', ['default', 'findFirstVoiceChannelId', 'handleConnectionOpen'], 'Hidden channels never opens a locked channel by itself'),
    ('SelfPresenceStore', 'stores/SelfPresenceStore.tsx', ['default'], 'Badge Completer'),
    ('SemanticColorExperiments', '../discord_common/js/packages/tokens/colors/generated/native/experiment-definitions.tsx', ['_private', 'SemanticColorExperiments'], 'Custom themes: experiment overrides win over SemanticColors'),
    ('SemanticColors', '../discord_common/js/packages/tokens/colors/generated/native/generated-definitions.tsx', ['_private', 'SemanticColors'], ''),
    ('SendMessageIcon', 'design/components/Icon/native/redesign/generated/SendMessageIcon.tsx', ['SendMessageIcon'], 'preview message bar'),
    ('ServerIcon', 'design/components/Icon/native/redesign/generated/ServerIcon.tsx', ['ServerIcon'], ''),
    ('SessionsStore', 'stores/SessionsStore.tsx', ['default'], ''),
    ('SettingBlocklistStore', 'modules/settings/native/renderer/stores/SettingBlocklistStore.tsx', ['default'], 'Remove anything: redraws Settings'),
    ('SettingHookHarness', 'modules/settings/native/renderer/SettingHookHarness.tsx', ['default', 'getCachedSettingTitle', 'getCachedSettingSearchTerms'], 'Remove anything: setting titles'),
    ('SettingRenderer', 'modules/settings/native/renderer/SettingRenderer.tsx', ['GuildSelectDefaultIcon', 'renderSettingItem', 'renderSettingSearchResultItem', 'renderSettingSearchResultPlaceholderItem'], 'Remove anything: marks Settings rows'),
    ('SettingRendererConfig', 'modules/user_settings/core/native/SettingsRendererConfig.tsx', ['SETTING_RENDERER_CONFIG'], ''),
    ('SettingsAppearanceThemePickerScreen', 'modules/user_settings/appearance/native/SettingsAppearanceThemePickerScreen.tsx', ['default'], 'Theme picker (Unlock Nitro themes)'),
    ('SettingScreens', 'modules/settings/native/renderer/SettingRendererUtils.tsx', ['onRouteSettingOnPress', 'getSettingTitle', 'getSettingSearchableTitles'], ''),
    ('SettingsIcon', 'design/components/Icon/native/redesign/generated/SettingsIcon.tsx', ['SettingsIcon'], ''),
    ('SettingsList', 'modules/settings/native/renderer/SettingListRenderer.tsx', ['SettingsList', 'SearchableSettingsList'], ''),
    ('SharedConstants', '../discord_common/js/shared/Constants.tsx', ['PRIMARY_NORMAL', 'PRIMARY_NORMAL_ITALIC', 'PRIMARY_MEDIUM'], 'Permissions constant'),
    ('ShieldIcon', 'design/components/Icon/native/redesign/generated/ShieldIcon.tsx', ['ShieldIcon'], ''),
    ('ShieldLockIcon', 'design/components/Icon/native/redesign/generated/ShieldLockIcon.tsx', ['ShieldLockIcon'], 'View raw data'),
    ('ShieldUserIcon', 'design/components/Icon/native/redesign/generated/ShieldUserIcon.tsx', ['ShieldUserIcon'], ''),
    ('ShopIcon', 'design/components/Icon/native/redesign/generated/ShopIcon.tsx', ['ShopIcon'], 'Hide extra buttons'),
    ('showCustomColorPickerActionSheet', 'modules/color_picker/native/showCustomColorPickerActionSheet.tsx', ['CUSTOM_COLOR_PICKER_KEY', 'CustomColorPicker'], ''),
    ('showForLaterModal', 'modules/saved_messages/native/showForLaterModal.tsx', ['showForLaterModal'], 'Local bookmarks'),
    ('showUserProfileActionSheet', 'modules/user_profile/native/showUserProfileActionSheet.tsx', ['default', 'showUserProfileActionSheet'], ''),
    ('showYouAccountActionSheet', 'modules/main_tabs_v2/native/tabs/you/utils/showYouAccountActionSheet.tsx', ['showYouAccountActionSheet'], ''),
    ('SimpleActionSheet', 'modules/action_sheet/native/showSimpleActionSheet.tsx', ['showSimpleActionSheet'], ''),
    ('SlashBoxIcon', 'design/components/Icon/native/redesign/generated/SlashBoxIcon.tsx', ['SlashBoxIcon'], 'Clean channel names'),
    ('Slider', 'design/components/Slider/native/Slider.native.tsx', ['Slider'], 'Listen along'),
    ('SlowmodeUtils', 'modules/chat/SlowmodeUtils.tsx', ['canBypassSlowmode', 'canBypassSlowmodeHelper', 'useCanBypassSlowmode'], ''),
    ('SortedGuildStore', 'stores/SortedGuildStore.tsx', ['default', 'GuildsNodeType', 'insertUnsortedGuilds'], ''),
    ('SoundboardActionCreators', 'modules/soundboard/SoundboardActionCreators.tsx', ['maybeFetchSoundboardSounds'], 'Voice channel options'),
    ('SoundboardConstants', 'modules/soundboard/SoundboardConstants.tsx', ['DEFAULT_SOUND_GUILD_ID'], 'Voice channel options'),
    ('SoundboardIcon', 'design/components/Icon/native/redesign/generated/SoundboardIcon.tsx', ['SoundboardIcon'], 'Voice channel options'),
    ('SoundboardStore', 'modules/soundboard/SoundboardStore.tsx', ['default'], 'Voice channel options'),
    ('SoundUtils', 'modules/sound_playback/SoundUtils.tsx', ['createSoundForPack', 'createSound', 'playSound'], 'Voice channel options'),
    ('SpamMessageRequestStore', 'modules/message_request/SpamMessageRequestStore.tsx', ['getSpamChannelsCount'], 'Remove anything: message requests count'),
    ('SparklesIcon', 'design/components/Icon/native/redesign/generated/SparklesIcon.tsx', ['SparklesIcon'], 'Unlock Nitro themes'),
    ('SpotifyNeutralIcon', 'design/components/Icon/native/redesign/generated/SpotifyNeutralIcon.tsx', ['SpotifyNeutralIcon'], 'Fix link previews'),
    ('Stack', 'design/components/Stack/native/Stack.native.tsx', ['Stack'], ''),
    ('StandardEmojiContent', 'modules/messages/native/emoji/StandardEmojiContent.tsx', ['default'], "Use your phone's emojis: emoji sheet"),
    ('StarIcon', 'design/components/Icon/native/redesign/generated/StarIcon.tsx', ['StarIcon'], ''),
    ('Status', 'design/void/Status/native/Status.tsx', ['default', 'StatusWithTyping'], ''),
    ('Avatar', 'design/void/Avatar/native/Avatar.tsx', ['AvatarSizes', 'getStatusSize'], 'Show device indicators: plain avatar cutout'),
    ('StickerDetailActionSheet', 'modules/stickers/native/StickerDetailActionSheet.tsx', ['default'], 'Clone emojis and stickers'),
    ('StickerIcon', 'design/components/Icon/native/redesign/generated/StickerIcon.tsx', ['StickerIcon'], ''),
    ('StickersActionCreators', 'modules/stickers/StickersActionCreators.tsx', ['createGuildSticker'], 'Clone emojis and stickers'),
    ('StickersStore', 'modules/stickers/StickersStore.tsx', ['Unloaded', 'Loaded', 'default'], ''),
    ('StickerUtils', 'modules/stickers/StickerSendability.tsx', ['SENDABLE', 'SENDABLE_WITH_PREMIUM', 'NONSENDABLE'], ''),
    ('Storage', '../discord_common/js/packages/storage/Storage.tsx', ['Storage'], 'hasLoaded gate for Account switcher'),
    ('SuperProperties', '../discord_common/js/packages/analytics-utils/getSuperProperties.tsx', ['browser_user_agent', 'browser_version', 'getSuperProperties'], ''),
    ('SuspiciousDownloadUtils', 'modules/suspicious_downloads/SuspiciousDownloadUtils.tsx', ['isSuspiciousDownload'], 'Always trust'),
    ('Svg', None, ['Svg', 'Path'], 'react-native-svg (Expand the message bar: the collapse arrows)'),
    ('TabItem', 'design/components/Tabs/native/TabItem.native.tsx', ['TabItem'], 'Remove anything: marks Activity / Wishlist'),
    ('TableCheckboxRow', 'design/components/TableRow/native/TableCheckboxRow.native.tsx', ['TableCheckboxRow'], ''),
    ('TableRadioGroup', 'design/components/TableRow/native/TableRadioGroup.native.tsx', ['TableRadioGroupContext', 'TableRadioGroup'], ''),
    ('TableRadioRow', 'design/components/TableRow/native/TableRadioRow.native.tsx', ['TableRadioRow'], ''),
    ('TableRow', 'design/components/TableRow/native/TableRow.native.tsx', ['Icon', 'Arrow', 'TrailingText'], ''),
    ('TableRowGroup', 'design/components/TableRow/native/TableRowGroup.native.tsx', ['TableRowGroupTitle', 'TableRowGroup'], ''),
    ('TableRowIcon', 'design/components/TableRow/native/TableRowIcon.native.tsx', ['TableRowIcon'], ''),
    ('TableSwitchRow', 'design/components/TableRow/native/TableSwitchRow.native.tsx', ['TableSwitchRow'], ''),
    ('Tabs', 'design/components/Tabs/native/Tabs.native.tsx', ['Tabs'], 'Remove anything: profile tab bar'),
    ('TagIcon', 'design/components/Icon/native/redesign/generated/TagIcon.tsx', ['TagIcon'], ''),
    ('TextIcon', 'design/components/Icon/native/redesign/generated/TextIcon.tsx', ['TextIcon'], ''),
    ('TextInput', 'design/components/TextInput/native/TextInput.native.tsx', ['TextInput'], ''),
    ('TextLockIcon', 'design/components/Icon/native/redesign/generated/TextLockIcon.tsx', ['TextLockIcon'], ''),
    ('ThemeContext', '../discord_common/js/packages/design/components/ThemeContextProvider/ThemeContext.tsx', ['createThemedContext', 'useThemeContext', 'FALLBACK_THEME_CONTEXT_VALUE'], ''),
    ('ThemeContextProvider', '../discord_common/js/packages/design/components/ThemeContextProvider/ThemeContextProvider.tsx', ['ThemeContextProvider'], 'Custom themes re-keys the server list and DMs too'),
    ('ThemeDarkIcon', 'design/components/Icon/native/redesign/generated/ThemeDarkIcon.tsx', ['ThemeDarkIcon'], 'Fix link previews, Dark Tumblr posts'),
    ('ThemeStore', 'modules/user_settings/ThemeStore.tsx', ['default', 'UNSET', 'SET'], ''),
    ('ThemeTokens', '../discord_common/js/packages/tokens/native.tsx', ['default', 'Theme', 'RawColor'], ''),
    ('ThreadIcon', 'design/components/Icon/native/redesign/generated/ThreadIcon.tsx', ['ThreadIcon'], 'preview channel header'),
    ('ThreadLongPressActionSheet', 'modules/threads/native/components/ThreadLongPressActionSheet.tsx', ['default'], 'View raw data menu row'),
    ('ThumbsUpIcon', 'design/components/Icon/native/redesign/generated/ThumbsUpIcon.tsx', ['ThumbsUpIcon'], ''),
    ('TiktokNeutralIcon', 'design/components/Icon/native/redesign/generated/TiktokNeutralIcon.tsx', ['TiktokNeutralIcon'], 'Fix link previews'),
    ('TimerIcon', 'design/components/Icon/native/redesign/generated/TimerIcon.tsx', ['TimerIcon'], ''),
    ('TimeZones', None, ['timezones'], 'Intl time zone list (Time zones picker)'),
    ('ToastActionCreators', 'modules/toast/native/ToastActionCreators.tsx', ['default'], ''),
    ('TokenManager', '../discord_common/js/shared/lib/TokenManager.tsx', ['init', 'getAnalyticsToken', 'getToken'], ''),
    ('TrackedHTTPUtils', 'utils/TrackedHTTPUtils.tsx', ['default'], 'Account switcher: sign-up requests go out signed out'),
    ('TrashIcon', 'design/components/Icon/native/redesign/generated/TrashIcon.tsx', ['TrashIcon'], ''),
    ('TrophyIcon', 'design/components/Icon/native/redesign/generated/TrophyIcon.tsx', ['TrophyIcon'], 'Badge Completer'),
    ('TwitchNeutralIcon', 'design/components/Icon/native/redesign/generated/TwitchNeutralIcon.tsx', ['TwitchNeutralIcon'], 'Fix link previews'),
    ('TypingActionCreators', 'actions/TypingActionCreators.tsx', ['default'], ''),
    ('UndoIcon', 'design/components/Icon/native/redesign/generated/UndoIcon.tsx', ['UndoIcon'], 'Remove anything: bring everything back'),
    ('UploadIcon', 'design/components/Icon/native/redesign/generated/UploadIcon.tsx', ['UploadIcon'], ''),
    ('UploadLimits', 'modules/media_uploads/UploadLimits.tsx', ['FREE_UPLOAD_LIMIT_BYTES', 'getEffectiveUploadLimit'], 'Compress big files'),
    ('UploadPreviewActionSheet', 'modules/media_uploads/native/UploadPreviewActionSheet.tsx', ['default'], 'Anonymous file names per-file choice'),
    ('UploadTargets', 'lib/uploader/UploadTargets.tsx', ['getUploadTarget'], 'Compress big files: the limit for this chat'),
    ('useChatInputHeightWorklet', 'modules/chat_input/native/useChatInputHeightWorklet.native.tsx', ['default', 'getIsChatInputHeightWorkletEnabled'], 'Expand the message bar: the live height'),
    ('useChatInputMaxHeight', 'modules/chat_input/native/useChatInputMaxHeight.tsx', ['getChatInputMaxHeightWorklet', 'getChatInputHeightAnimationTimingWorklet', 'getChatInputMaxHeight'], 'Expand the message bar: the height cap'),
    ('useChatLayout', 'modules/chat/native/useChatLayout.tsx', ['default', 'getChatLayout'], 'Full-screen chat in landscape'),
    ('useFavoriteGIFsMobile', 'modules/gif_picker/native/GIFPickerUtils.tsx', ['GIF_HEADER_HEIGHT', 'useFavoriteGIFsMobile', 'GIF_PICKER_ITEM_ESIMTATED_HEIGHT'], ''),
    ('useGuildChannelsList', 'modules/guild_sidebar/ChannelListState.tsx', ['CannotShow', 'DoNotShow', 'WouldShowIfUncollapsed'], ''),
    ('useGuildsBarProps', 'modules/guilds_bar/native/hooks/useGuildsBarProps.tsx', ['MESSAGES', 'FAVORITES', 'PENDING_JOIN_REQUESTS'], ''),
    ('useHappeningNowData', 'modules/main_tabs_v2/native/shared_components/happening_now/useHappeningNowData.tsx', ['HappeningNowItem', 'MemberListRowTypes'], 'Hidden channels keeps its real VIEW_CHANNEL answers'),
    ('useMemberListAction', 'modules/main_tabs_v2/native/shared_components/user_list/useMemberListAction.tsx', ['default'], 'Remove anything: New Group'),
    ('useMessageMaxLength', 'modules/messages/useMessageMaxLength.tsx', ['default', 'getMaxMessageLength'], ''),
    ('useMessagesSpecs', 'modules/main_tabs_v2/native/tabs/messages/useMessagesSpecs.tsx', ['default', 'headerSize'], 'Remove anything: Messages header closes up'),
    ('useMobileQuestDock', 'modules/quests/native/QuestHooks.native.tsx', ['useMobileQuestDockHeight', 'useMobileQuestDock', 'useIsMobileQuestDockVisibleToUser'], ''),
    ('UserActionCreators', 'actions/UserActionCreators.tsx', ['fetchCurrentUser', 'acceptAgreements', 'setFlag'], ''),
    ('UserCircleIcon', 'design/components/Icon/native/redesign/generated/UserCircleIcon.tsx', ['UserCircleIcon'], ''),
    ('UserClockIcon', 'design/components/Icon/native/redesign/generated/UserClockIcon.tsx', ['UserClockIcon'], 'Custom idle'),
    ('UserIcon', 'design/components/Icon/native/redesign/generated/UserIcon.tsx', ['UserIcon'], ''),
    ('UserMinusIcon', 'design/components/Icon/native/redesign/generated/UserMinusIcon.tsx', ['UserMinusIcon'], 'Hide blocked or ignored messages'),
    ('UserPlatformIcon', 'design/components/Icon/native/redesign/generated/UserPlatformIcon.tsx', ['UserPlatformIcon'], 'Platform spoof'),
    ('UserPlusIcon', 'design/components/Icon/native/redesign/generated/UserPlusIcon.tsx', ['UserPlusIcon'], ''),
    ('UserProfileAboutMeCard', 'modules/user_profile/native/UserProfileAboutMeCard.tsx', ['default', 'a6XYD9'], 'Remove anything: Member Since dates'),
    ('UserProfileActivityButtons', 'modules/user_profile/native/UserProfileActivityButtons.tsx', ['PlayOnSpotifyButton'], 'Listen along'),
    ('UserProfileActivityVoiceChannelUsers', 'modules/user_profile/native/UserProfileActivityVoiceChannelUsers.tsx', ['default'], ''),
    ('UserProfileBanner', 'modules/user_profile/native/UserProfileBanner.tsx', ['default'], 'Download profile pictures and banners'),
    ('UserProfileBio', 'modules/profile_customization/native/BioText.tsx', ['default'], ''),
    ('UserProfileConnections', 'modules/user_profile/native/UserProfileConnections.tsx', ['UserProfileAccountConnectionsCard'], 'Remove anything: Connections'),
    ('UserProfileContactButtons', 'modules/user_profile/native/UserProfileContactButtons.tsx', ['default'], ''),
    ('UserProfileCustomStatusBubble', 'modules/user_profile/native/UserProfileCustomStatusBubble.tsx', ['default'], 'Remove anything: your status bubble'),
    ('UserProfileHeaderName', 'modules/user_profile/native/UserProfilePrimaryInfo.tsx', ['default', 'DisplayName', 'UserTagAndPronouns'], ''),
    ('UserProfileMutuals', 'modules/user_profile/native/UserProfileMutuals.tsx', ['default'], 'Remove anything: mutual servers'),
    ('UserProfileNote', 'modules/user_profile/native/UserProfileNote.tsx', ['default'], ''),
    ('UserProfileOverflowMenu', 'modules/user_profile/native/UserProfileOverflowMenu.tsx', ['default'], 'Remove anything: profile menu items'),
    ('UserProfileRolesCard', 'modules/user_profile/native/UserProfileRolesCard.tsx', ['default'], 'Remove anything: Roles'),
    ('UserProfileStore', 'modules/user_profile/UserProfileStore.tsx', ['default'], 'Download profile pictures and banners'),
    ('UserProfileYourFriendsCard', 'modules/user_profile/native/UserProfileYourFriendsCard.tsx', ['default'], 'Remove anything: Friends'),
    ('UserRow', 'modules/main_tabs_v2/native/shared_components/user_list/UserRow.tsx', ['CALL', 'MESSAGE', 'ACCEPT'], ''),
    ('UserSettings', 'modules/user_settings/UserSettings.tsx', ['TimestampHourCycle'], 'Time zones: 12 or 24-hour like Discord'),
    ('UserSettingsActionCreators', 'modules/user_settings/core/native/openUserSettings.tsx', ['openUserSettings'], ''),
    ('UserSettingsAppIcons', 'modules/user_settings/app_icon/native/UserSettingsAppIcons.tsx', ['default'], ''),
    ('UserSettingsConstants', 'modules/user_settings/UserSettingsConstants.tsx', ['UserSettingsDelay'], 'Unlock Nitro themes'),
    ('UserSettingsProtoActionCreators', 'modules/user_settings/UserSettingsProtoActionCreators.tsx', ['PreloadedUserSettingsActionCreators'], 'Unlock Nitro themes'),
    ('UserStore', 'stores/UserStore.tsx', ['default', 'users', 'ASSISTANT_WUMPUS_VOICE_USER'], ''),
    ('UserStoreUtils', 'modules/user/UserStoreUtils.tsx', ['isStaffEnv', 'isStaffEnvRawData', 'getEnv'], 'UserStoreUtils.isStaffEnv (Unlock Discord experiments)'),
    ('useSafeAreaInsetsSharedValue', 'modules/safe_area/useSafeAreaInsetsSharedValue.native.tsx', ['getSafeAreaInsetsWorklet'], 'Expand the message bar: room for the navigation bar'),
    ('useSearchSegmentedControlState', 'modules/search/native/components/tabs/hooks/useSearchSegmentedControlState.tsx', ['useSearchSegmentedControlState'], 'Remove anything: details tabs'),
    ('useSharedMessageEmojiStyles', 'modules/messages/native/emoji/useSharedMessageEmojiStyles.tsx', ['useSharedMessageEmojiStyles'], "Use your phone's emojis: emoji sheet"),
    ('useStackNavigation', 'design/components/Navigator/native/useNavigation.native.tsx', ['useNavigation', 'useNativeStackNavigation', 'useStackNavigation'], ''),
    ('useWindowSizeClassifier', 'modules/screen/native/useWindowSizeClassifier.tsx', ['default', 'getWindowSizeClassifier', 'WindowSizeClassifier'], 'Full-screen chat in landscape'),
    ('VideoDenyIcon', 'design/components/Icon/native/redesign/generated/VideoDenyIcon.tsx', ['VideoDenyIcon'], ''),
    ('VideoIcon', 'design/components/Icon/native/redesign/generated/VideoIcon.tsx', ['VideoIcon'], ''),
    ('VideoUploadUtils', 'modules/media_uploads/native/VideoUploadUtils.tsx', ['calculateOptimalBitrate', 'calculateTargetDimensions', 'canSkipVideoTranscode'], 'Compress big files: video bitrate and size'),
    ('VoiceChannelMembers', 'modules/voice_panel/native/shared/FormComponents.tsx', ['VoicePanelFormSection', 'MemberRowItem'], ''),
    ('VoiceMessageButton', 'modules/voice_messages/native/components/VoiceMessageButton.tsx', ['default'], 'Remove anything: voice message button'),
    ('VoiceNormalIcon', 'design/components/Icon/native/redesign/generated/VoiceNormalIcon.tsx', ['VoiceNormalIcon'], 'Voice channel options'),
    ('VoicePanelVoiceControlsButtons', 'modules/voice_panel/native/controls/VoicePanelVoiceControlsButtons.tsx', ['DeafenSwitch'], 'Fake deafen'),
    ('WarningIcon', 'design/components/Icon/native/redesign/generated/WarningIcon.tsx', ['WarningIcon'], 'Risky chip'),
    ('WaveformIcon', 'design/components/Icon/native/redesign/generated/WaveformIcon.tsx', ['WaveformIcon'], ''),
    ('WrenchIcon', 'design/components/Icon/native/redesign/generated/WrenchIcon.tsx', ['WrenchIcon'], 'Advanced group'),
    ('XLargeIcon', 'design/components/Icon/native/redesign/generated/XLargeIcon.tsx', ['XLargeIcon'], 'Remove anything icon'),
    ('XNeutralIcon', 'design/components/Icon/native/redesign/generated/XNeutralIcon.tsx', ['XNeutralIcon'], 'Fix link previews'),
    ('XSmallBoldIcon', 'design/components/Icon/native/redesign/generated/XSmallBoldIcon.tsx', ['XSmallBoldIcon'], 'Remove anything: red X badge'),
    ('XSmallIcon', 'design/components/Icon/native/redesign/generated/XSmallIcon.tsx', ['XSmallIcon'], ''),
    ('YouBannerDecorations', 'modules/main_tabs_v2/native/tabs/you/YouBannerDecorations.tsx', ['default'], 'Hide extra buttons: profile pill'),
    ('YouBarButton', 'modules/main_tabs_v2/native/you_bar/YouBarButton.tsx', ['default', 'YouBarButtonIcon', 'YouBarButtonContainer'], ''),
    ('YouBarButtons', 'modules/main_tabs_v2/native/you_bar/YouBarNotificationsButton.tsx', ['default'], ''),
    ('YouBarConstants', 'modules/main_tabs_v2/native/you_bar/YouBarConstants.tsx', ['CONNECTION_BANNER_HEIGHT', 'YOU_BAR_SPRING_CONFIG', 'YOU_BAR_PADDING'], ''),
    ('YoutubeNeutralIcon', 'design/components/Icon/native/redesign/generated/YoutubeNeutralIcon.tsx', ['YoutubeNeutralIcon'], 'Fix link previews'),
]


# The table bootstrap.js reads; the build turns each M.<name> back into its number (scripts/compact_runtime.cjs).
TABLE = re.compile(r'^( *)// Metro modules by name[^\n]*\n(?:\1//[^\n]*\n)*\1const M = \{\n(.*?)\n\1\};\n', re.M | re.S)
USED = re.compile(r'(?<![\w$.])M\.([A-Za-z_$][\w$]*)')


def module_ids(B, previous):
    """Each MODULES name's ID in this bundle, and what stopped any of them."""
    by_path = {p: m for m, p in B.paths().items()}
    ids, problems = {}, []
    for name, where, needs, _ in MODULES:
        moved = where and where not in by_path
        found = [by_path[where]] if where and not moved else B.find(*needs, deep=True)
        found = [m for m in found if all(s in B.strs(m, deep=True) for s in needs)]
        if len(found) > 1 and previous.get(name) in found:
            found = [previous[name]]
        if len(found) != 1:
            problems.append(f"{name}: {len(found)} modules match {where or needs} {found[:5]}")
        else:
            ids[name] = found[0]
            if moved: problems.append(f"{name}: {where} is gone; module {found[0]} ({B.paths().get(found[0])}) has its strings")
    if ids and max(ids.values()) >= 32768:
        problems.append("a module ID passed 32767: grow targetModules in bootstrap.js")
    return ids, problems


def module_table(ids, indent):
    lines = [f"{indent}// Metro modules by name for the pinned Discord build, written by scripts/hbc/pin_build.py. The build",
             f"{indent}// turns each M.<name> into its number, so the shipped runtime reads plain IDs.",
             f"{indent}const M = {{"]
    lines += [f"{indent}    {name}: {ids[name]}," for name in sorted(ids, key=str.lower)]
    return "\n".join(lines + [f"{indent}}};"]) + "\n"


def module_map(ids):
    lines = ['# Metro modules Neptune uses', '',
             'Generated by `scripts/hbc/pin_build.py` from `MODULES`; edit that list, not this file. `bootstrap.js` reads',
             'them as `M.<name>`.', '',
             '| Name | ID | Source path | Strings checked | Used for |', '|---|---|---|---|---|']
    lines += [f"| {name} | {ids[name]} | {('`' + where + '`') if where else '-'} | {', '.join(needs)} | {purpose} |"
              for name, where, needs, purpose in sorted(MODULES, key=lambda m: m[0].lower())]
    return '\n'.join(lines) + '\n'


def tiny_version():
    header = {}
    with open(TINY, encoding='utf-8') as f:
        for line in f:
            if line.startswith('c\t'): break
            parts = line.strip().split('\t')
            if len(parts) == 2: header[parts[0]] = parts[1]
    return header['discord_release'], int(header['discord_version'])


def locate(B, where, name):
    h = B.h
    if where.startswith('has:'):
        mids = [m for m in B.find(where[4:], deep=True)]
    else:
        mids = [m for m, p in B.paths().items() if p == where or p.endswith('/' + where)]
    found = sorted({f for m in mids for f in B.tree(m) if h.fname(f) == name and h.func(f)["flags"] & 0xc8 == 0})
    if len(found) != 1:
        raise SystemExit(f"{where} {name}: {len(found)} functions found ({found[:5]}); make the entry in TARGETS more specific")
    return found[0]


def render(B, raw, version, code):
    h, b = B.h, B.h.b
    strings = {}
    wanted = {'join', 'eval', 'Promise', 'resolve', ''}
    for i in range(h.h['stringCount']):
        s = h.string(i)
        if s in wanted and s not in strings: strings[s] = i
    missing = wanted - strings.keys()
    if missing: raise SystemExit(f"strings missing from the bundle: {sorted(missing)}")
    f0 = h.func(0)
    if f0['flags'] & 8 or f0['frame'] < 4:
        raise SystemExit(f"global #0 can't take the prelude: flags 0x{f0['flags']:02x}, frame {f0['frame']}")

    # Hermes shares one body between functions with identical bytecode; a stub on a shared body would also replace
    # the other functions (#93), so every target must own its body.
    owners = {}
    for fid in range(h.h['functionCount']):
        o = h.func(fid)['offset']; owners[o] = owners.get(o, 0) + 1

    out = [
        f"// Generated by scripts/hbc/pin_build.py from Discord {version}. Don't edit: change TARGETS there and rerun it.",
        "package app.neptune.patches", "", "import app.venus.patches.HbcPrivacy.Target", "",
        "internal object DiscordBuild {",
        f'    const val VERSION = "{version}"',
        f"    const val VERSION_CODE = {code}",
        f'    const val BUNDLE_SHA256 = "{hashlib.sha256(raw).hexdigest()}"',
        f"    const val FUNCTION_COUNT = {h.h['functionCount']}",
        "    /** Global function #0, where the prelude goes. */",
        f"    const val GLOBAL_OFFSET = {f0['offset']}",
        f"    const val GLOBAL_SIZE = {f0['size']}",
        f'    const val GLOBAL_SHA256 = "{hashlib.sha256(b[f0["offset"]:f0["offset"] + f0["size"]]).hexdigest()}"',
        "    /** String table IDs. */",
        f"    const val JOIN_ID = {strings['join']}",
        f"    const val EVAL_ID = {strings['eval']}",
        f"    const val PROMISE_ID = {strings['Promise']}",
        f"    const val RESOLVE_ID = {strings['resolve']}",
        f"    const val EMPTY_STRING_ID = {strings['']}",
    ]
    for group, targets in TARGETS.items():
        out += ["", f"    val {group} = listOf("]
        for where, name, promise in targets:
            i = locate(B, where, name)
            f = h.func(i)
            if f['flags'] & 0xc8: raise SystemExit(f"#{i} {where} {name}: exception handler or unusual flags 0x{f['flags']:02x}")
            if owners[f['offset']] != 1:
                raise SystemExit(f"#{i} {where} {name}: shares its body with {owners[f['offset']] - 1} other function(s)")
            body = hashlib.sha256(b[f['offset']:f['offset'] + f['size']]).hexdigest()
            # Compact (12-byte) headers are pinned whole through the header hex; only expanded ones point to 40 bytes.
            expanded = hashlib.sha256(b[f['header']:f['header'] + 40]).hexdigest() if f['expanded'] else ''
            out.append(f'        Target({i}, "{name}", {f["offset"]}, {f["size"]}, "{b[128 + i * 12:140 + i * 12].hex()}", '
                       f'"{body}", {"true" if promise else "false"}, "{expanded}"),')
        out.append("    )")
    out.append("}")
    return "\n".join(out) + "\n"


def pin(path, write):
    """Returns the pinned version and the files that differ from it (written when write is set)."""
    version, code = tiny_version()
    short = version.split(' ')[0]
    with open(path, 'rb') as f: raw = f.read()
    B = Bundle(path)
    files = {OUT: render(B, raw, version, code)}
    with open(BOOTSTRAP, encoding='utf-8', newline='') as f: js = f.read()
    table = TABLE.search(js)
    if not table: raise SystemExit("bootstrap.js has lost its Metro module table (// Metro modules by name ... const M = {...};)")
    previous = {k: int(v) for k, v in re.findall(r'^\s*([\w$]+): (\d+),$', table.group(2), re.M)}
    ids, problems = module_ids(B, previous)
    used = set(USED.findall(js))
    unknown = sorted(used - {m[0] for m in MODULES})
    raw = sorted(set(re.findall(r'[\[(,]\s*(\d{2,5}),\s*"([A-Z]\w*Icon)"', js)))
    if raw: problems.append("bootstrap.js names an icon's module by number: " + ", ".join(f"{n} ({i})" for n, i in raw) + "; use M.<name>")
    if unknown: problems.append(f"bootstrap.js uses names MODULES doesn't have: {', '.join(unknown)}")
    for preview in PREVIEW:
        with open(preview, encoding='utf-8') as f: used |= set(USED.findall(f.read()))
    unused = sorted({m[0] for m in MODULES} - used)
    if unused: problems.append(f"MODULES has names neither bootstrap.js nor the UI preview uses: {', '.join(unused)}")
    if problems: raise SystemExit("Metro modules:\n  " + "\n  ".join(problems))
    js = js[:table.start()] + module_table(ids, table.group(1)) + js[table.end():]
    files[MODULE_MAP] = module_map(ids)
    # The version people read: bootstrap.js shows it in Neptune's settings, the README in its install steps.
    files[BOOTSTRAP] = re.sub(r'const DISCORD_VERSION = "[^"]*";', f'const DISCORD_VERSION = "{short}";', js, count=1)
    with open(README, encoding='utf-8', newline='') as f: md = f.read()
    md = re.sub(r'Discord \*\*\d+\.\d+ - Stable\*\*', f'Discord **{version}**', md)
    files[README] = re.sub(r'original\*\* Discord \d+\.\d+ APKM', f'original** Discord {short} APKM', md)
    changed = []
    for name, text in files.items():
        old = open(name, encoding='utf-8', newline='').read() if os.path.exists(name) else None
        if old == text: continue
        changed.append(os.path.relpath(name, ROOT).replace(os.sep, '/'))
        if write:
            with open(name, 'w', encoding='utf-8', newline='\n') as f: f.write(text)
    return version, changed


def main():
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    check = '--check' in sys.argv
    version, changed = pin(args[0] if args else DEFAULT_BUNDLE, write=not check)
    if check:
        if changed: raise SystemExit(f"Not pinned to Discord {version}: {', '.join(changed)} (run scripts/hbc/pin_build.py)")
        print(f"Pinned to Discord {version}")
    else:
        print(f"Discord {version}: " + (f"updated {', '.join(changed)}" if changed else "nothing changed"))


if __name__ == '__main__':
    main()
