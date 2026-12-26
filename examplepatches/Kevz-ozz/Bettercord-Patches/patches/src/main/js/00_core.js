/* Bettercord: bundled, offline runtime. No remote code or full client mod required. */
(function (global) {
    "use strict";
    if (global.__bettercordPatches) return;
    const features = /*__FEATURES__*/{};
    // Inspected Metro IDs for the SHA-256-pinned 355.10 bundle; never scan or eagerly require modules.
    // Metro IDs Bettercord wraps, as a dense table: decorateDefine checks it for all ~17.7k modules at startup, and an
    // indexed read is ~3x cheaper than Set.has on Hermes. 120 is RN's initializer.
    // IDs past the end read as undefined, so a module added in a later bundle is simply left alone.
    const targetModules = new Uint8Array(32768);
    function selectModules(ids) { for (let i = 0; i < ids.length; i++) targetModules[ids[i]] = 1; }
    selectModules([17, 19, 120, 1149, 2196, 8027, 11077, 11884, 12316, 16567, 16752, 17957, 17958, 17959, 17960, 17961, 17962]);
    if (features.picker) targetModules[414] = 1;
    if (features.voice) selectModules([1287, 6568, 6571]);
    if (features.anonFiles) selectModules([6571, 6617]);
    if (features.copyBios) targetModules[14848] = 1;
    if (features.cleanChannels) selectModules([5093, 5858, 6737, 8650]);
    if (features.favouriteAnything) selectModules([14789, 11202, 11207]);
    if (features.freeNitro) selectModules([1389, 5093, 6118, 6159, 2180, 12183, 12184, 1396, 11227, 6063]);
    if (features.noTyping) targetModules[13014] = 1;
    if (features.fakeDeafen) selectModules([15621, 20271]);
    if (features.quickDelete) selectModules([5670, 1113]);
    if (features.noDelete) selectModules([572, 6168, 6170, 1389, 5093, 6063, 8416, 12091, 11945]);
    if (features.jumpToTop) selectModules([13266, 13267, 13153, 9944, 6063, 6168]);
    if (features.hiddenChannels) selectModules([1071, 1082, 1099, 5093, 5147, 5174, 9796, 5176, 5858, 6063, 572, 1389, 18531, 5432, 9092, 15443, 9129, 15684, 18365, 8986]);
    if (features.pastelize) selectModules([8416, 1253, 5156, 12974]);
    if (features.platformIndicators) selectModules([5623, 5444, 1389, 5093, 14837, 10624, 14748, 18338, 9316, 16132, 16141, 15844]);
    if (features.reviewDB) selectModules([15866, 15471, 15541, 7898, 6948, 7712, 1389, 572]);
    if (features.readAll) targetModules[18676] = 1;
    if (features.quests) selectModules([572, 9702, 11077, 15583, 15616]);
    if (features.badges) selectModules([572, 1389, 7802, 8907, 11077, 15583, 15616]);
    if (features.systemEmoji) targetModules[7633] = 1;
    if (features.gestures) selectModules([5827, 8480, 11555, 12133, 13280, 1389, 11945]);
    if (features.validUser) selectModules([572, 1389]);
    if (features.youBarSettings) targetModules[18783] = 1;
    if (features.splitMessages) selectModules([1071, 1389, 5093, 6063, 9984, 11067, 10080]);
    if (features.translate) selectModules([572, 1389, 6168, 8416, 12091, 11710]);
    if (features.userNotif) selectModules([572, 1389, 5093, 5115, 5147, 5156, 5186, 5623, 11077, 15583, 15616]);
    if (features.accountSwitcher) selectModules([572, 1389, 5073, 5914, 7323, 13428, 13429, 13430, 13431, 13433, 18244, 18764, 18783]);
    if (features.appIcons) selectModules([1389, 2180, 10100, 12183, 12184, 1396, 14107, 17727, 17728, 19948, 20338]);
    if (features.nitroThemes) selectModules([572, 1389, 5073, 2180, 5268, 5273, 16009, 12183, 12184, 1396, 17335, 17451]);
    if (features.customThemes) selectModules([577, 578, 579, 1193, 5261, 5262, 5665, 14588, 11710]);
    if (features.materialYou) selectModules([577, 578, 579, 1193, 5261, 5262, 5665, 14588]);
    if (features.iconPacks) selectModules([81, 84, 328, 1193, 5957, 5261, 5262, 14588]);
    if (features.messageHighlight) selectModules([572, 1389, 6168, 8416]);
    if (features.serverInfo) selectModules([1389, 18670]);
    if (features.serverEdit) selectModules([1416, 5115, 18670, 9251, 9252, 20587]);
    if (features.fixEmbeds) selectModules([1389, 6063]);
    if (features.tenorGifs) selectModules([1287, 11203]);
    if (features.hideBlocked) selectModules([572, 5093, 5147, 5186, 6168, 8017, 8439, 12011, 12974, 19905]);
    if (features.staffTag) selectModules([8416, 12974]);
    if (features.fullImages) selectModules([1416, 1499, 8921]);
    if (features.alwaysTrust) selectModules([8699, 7982]);
    if (features.noConfirmPin) selectModules([5670, 1113]);
    if (features.listenAlong) targetModules[15845] = 1;
    if (features.clickableMentions) selectModules([1389, 5093, 5147, 13248]);
    if (features.expandBar) selectModules([572, 1389, 5093, 5147, 13248, 13019, 13018, 12983]);
    if (features.silentLeave) selectModules([5093, 8017]);
    if (features.silentEdit || features.silentDelete) selectModules([572, 1389, 5093, 6168, 6063]);
    if (features.localEdit) selectModules([572, 1389, 6168, 8416, 12091]);
    if (features.customIdle) selectModules([1071, 1082]);
    if (features.pauseInvites) selectModules([18670, 5115, 5176, 1071]);
    if (features.fastDeleteChannels) selectModules([10683, 5670, 1113, 5093, 5176, 1071]);
    if (features.mutualGroupDMs) selectModules([15980, 5093, 1389, 1099]);
    if (features.platformSpoof) selectModules([1351, 15583, 21039]);
    if (features.guildLurk) targetModules[13799] = 1;
    if (features.quietReplies) selectModules([1389, 6168, 12100]);
    if (features.viewRaw) selectModules([12091, 10683, 18418, 11060, 18670, 15773, 7697, 7706]);
    if (features.compressUploads) selectModules([6568, 6605, 11082]);
    if (features.timeoutDuration) selectModules([5147, 5156, 8416, 12974]);
    if (features.dndBanners) selectModules([7802, 10929, 10948]);
    if (features.landscapeFull) targetModules[5418] = 1;
    if (features.voiceDownload) selectModules([6168, 8416, 11945]);
    if (features.cloneExpressions) selectModules([11162, 11244]);
    if (features.removedAlerts) selectModules([572, 1389, 6635, 8020, 9251, 11077, 15583, 15616]);
    if (features.bulkDelete) selectModules([572, 1071, 1082, 1389, 5093, 5147, 5176, 6168, 6063, 8416, 9944, 12091, 11710, 11945]);
    if (features.experiments) selectModules([572, 1389, 1405]);
    if (features.hideAnything) selectModules([15773, 16754, 16755, 9632, 11401, 17236, 17340, 13230, 13236, 13240, 13253, 13254, 14738, 15987, 15951, 18330, 15539, 9286, 9288, 14837, 13287, 15460, 15466, 15389, 15474, 13653, 13654, 15980, 14847, 7697, 16541, 15866, 18329, 18434, 13497, 13067, 14824, 19798, 17911, 18436, 19717, 19703, 12169, 12091, 12130, 9086, 10908, 12142, 6819, 11192]);
    if (features.voiceOptions) { targetModules[572] = 1; targetModules[10950] = 1; targetModules[6074] = 1; }
    if (features.cleanLinks) selectModules([5946, 5947, 7704, 6063]);
    if (features.hideUpsells) selectModules([11561, 7723, 8027, 8028, 10030, 10031, 11443, 10079, 14659, 14670, 10806, 11142, 11143, 11144, 11156, 11247, 11248, 11257, 14840, 14862, 14752, 10077, 15799, 15991, 16576, 16647, 16682, 16683, 16732, 16734, 14861, 18874, 19677, 19778, 19779, 19783, 19788, 19792, 19793, 19950, 19962, 19976, 20719, 14201, 14215, 14217, 14243, 16578, 17150, 18096, 18097, 18749, 18750]);
    if (features.localBookmarks) selectModules([5093, 5115, 12091, 1099]);
    if (features.partialCopy) selectModules([5827, 8282, 8305, 12091]);
    if (features.callConfirm) selectModules([9129, 14741]);
    if (features.silentMessages) selectModules([6063]);
    if (features.messageTimestamps) selectModules([6168, 8416, 12974]);
    if (features.bypassGates) selectModules([6168, 5932, 5933, 7732, 8667, 8416, 8920, 8927, 12974]);
    if (features.textTransforms) selectModules([5827, 6063, 8282, 8305, 12091]);
    if (features.hideCosmetics) selectModules([2110, 6168, 9939, 8416, 8722, 10655, 8839, 8903, 8475, 9382, 12974]);
    if (features.saveMediaAssets) selectModules([1389, 1416, 5115, 15773, 18670]);
    if (features.roleMembers) selectModules([1389, 5156, 7697]);
    if (features.reduceAnimations) selectModules([5202, 11475, 12989, 13002]);
    if (features.externalBrowser) selectModules([5946, 5947, 5982]);
    if (features.unlockStreamQuality) selectModules([2180, 12183, 12184, 1396, 5486, 5640, 12316, 12318, 12319, 12321, 12322, 14739]);
    if (features.unlockSpotifyFree) selectModules([12258, 15845]);
    if (features.noVoiceCancel) selectModules([12985, 13255]);
    if (features.unlockSoundboard) selectModules([2180, 12183, 12184, 1396, 10095, 14484, 18870, 18874]);
    if (features.whoReacted) selectModules([1389, 8456, 8457, 12091]);
    if (features.bypassSlowmode) selectModules([6063, 9986, 9048]);
    if (features.typingNames) selectModules([1389, 12989, 12487]);
    if (features.hideSystemMessages) selectModules([1071, 6168, 12974]);
    if (features.quickBlockIgnore) selectModules([8020, 11765, 11768]);
    if (features.skipOnboarding) selectModules([7465]);
    if (features.alwaysDeveloperMode) selectModules([5068, 12091, 10683, 15773, 17733]);
    if (features.disableStickerAutopreview) selectModules([6168, 6555, 12974]);
    if (features.performanceBoost) selectModules([9, 673, 1247, 1259, 1287, 5068, 6168, 6555, 8027, 8028, 5769, 11587, 12974, 9476, 17238, 19921, 20443]);
    if (features.pinDMs) selectModules([5093, 5429, 10683, 15773]);
    if (features.creationDate) selectModules([15980, 18670]);
    if (features.copyEmbeds) selectModules([12091]);
    if (features.revealMaskedLinks) selectModules([6168, 8416, 12974]);
    if (features.confirmReactions) selectModules([8457]);
    if (features.keywordAlerts) selectModules([572, 1389, 5093, 6168, 8416, 12974]);
    if (features.cleanComposer) selectModules([13230, 13236, 13240, 13253]);
    if (features.quoteForward) selectModules([5093, 5115, 5429, 6063, 12091]);
    if (features.copyProfileDetails) selectModules([1389, 7852, 15773]);
    if (features.friendConfirm) selectModules([13662]);
    if (features.showMeYourName) selectModules([8416, 12974]);
    if (features.permissionsViewer) selectModules([1082, 1389, 5093, 5115, 5156, 5176, 10683, 15773, 18670]);
    if (features.reverseImageSearch) selectModules([1416, 12091, 15773, 18670]);
    if (features.callTimer) selectModules([572, 14714]);
    if (features.memberCount) selectModules([5115, 18670]);
    if (features.voiceChannelStatus) selectModules([1082, 5093, 5176, 10683, 18820]);
    if (features.openSpotifyInApp) selectModules([5982, 7980, 12257]);
    if (features.startupTimings) selectModules([10]);
    if (features.customRPC) selectModules([572, 5068]);
    if (features.textMacros) selectModules([6063]);
    if (features.autoVoiceMute) selectModules([572, 1389, 2137, 5093, 5147, 5602]);
    if (features.voiceLogger) selectModules([572, 1389, 5093, 5147, 5445]);
    if (features.forceKrisp) selectModules([16091]);
    if (features.inAppBranding) selectModules([11884, 13248]);
    if (features.statusPresets) selectModules([5068, 14827, 14830]);
    if (features.keepScreenAwake) selectModules([572, 2124, 5147, 5445, 5822, 13692]);
    if (features.autoMuteNewGuilds) selectModules([572, 5115, 7621]);
    if (features.translateOutgoing) selectModules([6063]);
    if (features.saveExpressions) selectModules([1416, 6118, 6159, 8921, 11162, 11244]);
    if (features.spotifyShare) selectModules([1389, 5623, 8921, 15773]);
    if (features.expandBios) selectModules([14848]);
    if (features.autoSpoilerUploads) selectModules([5093, 5147, 6571, 6617]);
    if (features.noteIndicators) selectModules([8416, 12091, 12974, 15728]);
    if (features.recentChannels) selectModules([572, 1099, 5093, 5115, 5147, 10683]);
    if (features.callVibration) selectModules([572, 1071, 1389, 5147, 5445]);
    if (features.charCounter) selectModules([572, 1389, 5147, 5827, 8282, 13248, 12983]);
    if (features.persistentDrafts) selectModules([572, 1099, 1389, 5093, 5115, 5147, 5827, 8282, 8305]);
    if (features.privacyQuickPanel) selectModules([5068, 13014]);
    if (features.achievements) selectModules([572]);
    if (features.wordFilter) selectModules([12974]);
    if (features.unreadJump) selectModules([1099, 5093, 5115, 5432]);
    if (features.quickReplies) selectModules([5827, 6063, 8305, 12091]);
    if (features.invitePreview) selectModules([1287, 12091]);
    if (features.amoledPreset) selectModules([577, 578, 579, 1193, 5261, 5262, 5665, 14588]);
    if (features.quietHours) selectModules([10929, 10948]);
    if (features.shareAsQuote) selectModules([12091]);
    if (features.voiceVolumeBoost) selectModules([2137, 5484, 5602, 11884, 14479, 15533, 16098, 17435]);
    if (features.voiceSleepTimer) selectModules([572, 5147, 6074]);
    if (features.copyCodeBlocks) selectModules([12091]);
    if (features.messageLinkPreview) selectModules([1099, 1287, 1389, 5093, 6168, 12091]);
    if (features.favoriteChannels) selectModules([1099, 5093, 5115, 10683]);
    if (features.serverEmojiBrowser) selectModules([6119, 6160, 8921, 18670]);
    if (features.quests) selectModules([572, 8056, 9746, 9702, 9738, 11077, 15583, 15616]);
    if (features.creationDate) selectModules([5186, 15980, 18670]);
    if (features.customRPC) selectModules([572, 1389, 5068, 5093, 5115, 5147, 5186, 5623]);
    if (features.smoothAnimations) selectModules([17, 1630, 1659, 5245, 5775, 6696, 7654, 6996, 5779, 7372, 7385, 10440, 10685, 11692, 15557, 17245, 18229, 18302, 18320, 18325]);
    if (features.chatExport) selectModules([10683, 6168, 1149]);
    if (features.cleanUsernames) selectModules([8722, 10655, 8416, 8475, 12974, 14837]);
    if (features.localNicknames) selectModules([1389, 5093, 5186, 8416, 12974, 12091, 15773]);
    if (features.userTimezones) selectModules([1389, 5093, 5186, 8416, 12974, 12091, 15773, 15980]);
    if (features.guardLeaveGroup) selectModules([5093, 8017]);
    if (features.noBandwidthKick) selectModules([20350, 20351]);
    if (features.messageReminders) selectModules([572, 1099, 12091]);
    if (features.timestampBuilder) selectModules([5827, 8305]);
    if (features.customWallpaper) selectModules([572, 577, 578, 579, 1193, 1389, 5093, 5115, 5147, 5261, 5262, 10683, 11025, 11710, 14588, 16541, 18670]);
    if (features.customAddons) selectModules([572, 1149, 11025]);
    if (features.linkShortener) selectModules([6063, 12091]);
    if (features.questRewardsBadge) selectModules([572, 9702, 18783]);
    if (features.stickerConfirm) selectModules([6063]);
    if (features.inviteConfirm) selectModules([7988]);
    if (features.noSwipeToReply) selectModules([11879]);
    if (features.noAutoEmoji) selectModules([5068]);
    if (features.imageEditor) selectModules([9988, 6568, 11025, 12091]);
    if (features.betterMessageMenu) selectModules([12091]);
    if (features.betterMediaViewer) selectModules([14788, 9022, 8921]);
    if (features.betterComposer) selectModules([12983, 13248, 5827, 8305, 8282, 5147, 11025]);
    if (features.betterProfile) selectModules([15980, 1389, 1416, 9476, 15773]);
    if (features.betterVoicePanel) selectModules([20271, 15621, 5147, 5093, 6074]);
    if (features.betterChannelMenu) selectModules([10683]);
    if (features.betterServerMenu) selectModules([18670]);
    if (features.betterSettingsNav) selectModules([18783, 18780, 10750, 17245, 8274]);
    if (features.forceMobileNotifications) selectModules([502, 572, 1389, 5068, 5093, 5115, 5186, 5444, 6100, 7802, 10929, 16850, 17048]);
    if (features.aiReply) selectModules([1149, 1389, 5093, 5115, 5147, 5156, 5186, 5827, 6168, 8282, 8305, 12091, 12983]);
    if (features.voiceSpeed) selectModules([11935]);
    if (features.channelSummaries) selectModules([11708]);
    if (features.losslessUploadV2) selectModules([6609]);
    if (features.soundmojiUnlock) selectModules([6743, 6748]);
    if (features.superReactionsUx) selectModules([5243, 11541]);
    if (features.betterForwards) selectModules([12093]);
    if (features.mediaVoiceExperiments) selectModules([6079, 8929]);
    if (features.quickEditLast) selectModules([8416]);
    if (features.readMoreCollapse) selectModules([8416]);
    if (features.betterPolls) selectModules([8416]);
    if (features.showPronouns) selectModules([14837]);
    if (features.autoReact) selectModules([8457]);
    if (features.typingSpoofer) selectModules([13014]);
    if (features.alwaysOnline) selectModules([1071, 1082]);
    if (features.autoRetrySend) selectModules([6063]);
    if (features.undoSend) selectModules([6063]);
    if (features.scamLinkWarnings) selectModules([6063]);
    if (features.sendGuards) selectModules([6063]);
    if (features.stripHiddenChars) selectModules([6063]);
    // Core Shop & Nitro stability & billing resilience (#40) for re-signed / community builds.
    selectModules([10254, 18084, 18115, 8351, 8394, 10132, 6040, 9552, 17181, 8364, 6030]);
    const revision = "0.0.14";
    // The Discord build these patches are pinned to (DiscordPatches.kt compatibleWith); shown on the About page.
    const DISCORD_VERSION = "359.24";
    // Module 120 owns setUpDefaltReactNativeEnvironment in this exact asset.
    // Defer every feature hook until that initializer returns successfully.
    let environmentReady = false;
    const deferred = new Map();
    // Every feature starts off: nothing changes in Discord until you turn it on. Options inside a feature keep
    // their own defaults, so turning a feature on does what it says straight away.
    const settings = { debugLog: false, reportDevice: true, reportMemory: true, reportSettings: true, reportDebugLog: true, reportThreads: true, reportLogcat: true, reportLogcatBettercordOnly: false, reportLogcatFilterNoise: true, crashScreen: true, masterPause: false, privacyShield: false, voiceSpeed: false, voiceSpeedDefault: "1.0", voiceChanger: false, voiceChangerPreset: "off", undoSend: false, undoSendDelaySec: 5, exifStrip: false, exifStripGps: true, exifStripCamera: true, exifStripMeta: true, exifStripToast: true, bettercordLock: false, bettercordLockTimeoutSec: 60, netInspector: false, storageManager: false, dynamicPill: false, dynamicPillVoice: true, dynamicPillTyping: true, dynamicPillOnline: true, dynamicPillStyle: "compact", dynamicPillTap: "hub", autoRetrySend: false, autoRetryMax: 3, autoRetryDelaySec: 5, autoRetryNotify: true, quickEditLast: false, channelSummaries: false, losslessUploadV2: false, soundmojiUnlock: false, superReactionsUx: false, mediaVoiceExperiments: false, scamLinkWarnings: false, scamLinkLookalikes: true, scamLinkPunycode: true, scamLinkGift: true, sendGuards: false, sendGuardsTokens: true, sendGuardsApiKeys: true, sendGuardsPrivateKeys: true, sendGuardsMode: "warn", stripHiddenChars: false, stripHiddenZeroWidth: true, stripHiddenBidi: true, stripHiddenEdits: true, stripHiddenToast: false, chatMicroTools: false, toneIndicators: false, readMoreCollapse: false, readMoreCollapseLimit: 650, readMoreCollapseLines: 14, readMoreCollapseStyle: "snippet", betterForwards: false, betterSessions: false, betterSessionsLabels: "", showPronouns: false, betterPolls: false, betterPollsFormat: "full", betterPollsMinVotes: 1, typingSpoofer: false, typingSpooferMinutes: 5, alwaysOnline: false, autoReact: false, autoReactEmoji: "\u2764\ufe0f", autoReactChannels: "", autoReactCooldownSec: 4, autoReactSkipBots: true, betaFeatures: false, picker: false, voice: false, copyBios: false, favouriteAnything: false, freeNitro: false, emojis: true, stickers: true, hyperlinks: true,
        noTyping: false, quickDelete: false, noDelete: false, noDeleteSave: false, noDeleteLimit: 0, noDeleteEdits: true, noDeleteColor: "default", noDeleteBrightness: 50, noDeleteLogDeleted: true, noDeleteLogEdits: true, noDeleteLogOwn: false, noDeleteLogBots: false,
        jumpToTop: false, hiddenChannels: false, hiddenChannelsMenu: true, pastelize:false, pastelAll:false, pastelContent:false, platformIndicators:false, piDmHeader:true, piUserList:true, piProfile:true, piHideMobile:true, reviewDB:false, reviewWarning:true, readAll:false, readAllMode:"guilds",
        quests:false, questsSafeMode:true, questsVideo:true, questsPlay:false, questsActivity:false, questsEnroll:true, questsEnrollScope:"eligible", questsAutoClaim:false, questsPriority:"expiring", questsNotifyDone:true, questsSkippedIds:"", questsWebSimultaneous:true, questsWebAutoEnroll:false, questsHumanMode:true, questsHumanBreakPreset:"short", questsHumanBreakMinSec:20, questsHumanBreakMaxSec:60, questsHumanBreakEvery:"normal", questsHumanPacing:"balanced",
        badges:false, badgesGameTime:true, badgesUniqueGames:true, badgesCycleMinutes:15, badgesGamesAtOnce:2, badgesHideNsfw:true, badgesPinnedGame:"", badgesExcludedGames:"", systemFont:false, systemFontSource:"phone",
        systemEmoji:false, systemEmojiSource:"phone", gestures:false, gestureOwn:"edit", gestureOther:"reply", gestureTripleDelete:true, gestureHaptic:true,
        validUser:false, youBarSettings:false, splitMessages:false,
        translate:false, translateTarget:"discord", translateLanguage:"en", translateMode:"auto", translateAsk:"both", translateNote:true, translateOriginal:false, translateSkip:"",
        userNotif:false, userNotifFriends:true, userNotifStatus:true, userNotifMessages:true, userNotifTyping:true, userNotifPush:false, userNotifLogStatus:true, userNotifLogMessages:true, userNotifLogTyping:false,
        accountSwitcher:false, accountSwitcherYouBar:true, accountSwitcherShare:false, accountSwitcherNotify:true, appIcons:false, nitroThemes:false, customThemes:false, customThemesBackground:true, materialYou:false, materialYouColor:"wallpaper", materialYouTint:"balanced",
        iconPacks:false, iconPacksTheme:true,
        messageHighlight:false, messageHighlightThickness:2, messageHighlightBrightness:50, messageHighlightPingColor:"default", messageHighlightStyle:"bar", serverInfo:false, serverInfoFriends:true, serverEdit:false,
        fixEmbeds:false, fixEmbedsSites:"", fixEmbedsOptions:"", tenorGifs:false, tenorGifsSource:"both", hideBlocked:false, hideBlockedBlocked:true, hideBlockedIgnored:true, hideBlockedReplies:false, hideBlockedCloseDms:false, bulkDelete:false, bulkDeleteConfirm:true, bulkDeleteIncludeCached:true, experiments:false, noHandsfree:false, voiceOptions:false, voiceOptionsVolume:false, voiceOptionsVolumeLevel:50, voiceOptionsOutput:"default", voiceOptionsJoinSound:true, voiceOptionsLeaveSound:true, voiceOptionsSoundVolume:100, voiceOptionsExit:false, voiceOptionsExitSound:"", cleanChannels:false, cleanChannelsEmoji:true, cleanChannelsSymbols:true, cleanChannelsFonts:true, cleanChannelsSpaces:false, anonFiles:false, staffTag:false, staffTagOwner:true, staffTagAdmin:true, staffTagManager:true, staffTagMod:true, staffTagCrown:true, removedAlerts:false, removedAlertsFriends:true, removedAlertsServers:true, removedAlertsClosed:true, removedAlertsPush:false, fullImages:false, fullImagesChat:true, fullImagesViewer:true, fullImagesGifs:false, fullImagesAvatars:true, alwaysTrust:false, alwaysTrustLinks:true, alwaysTrustFiles:true, noConfirmPin:false, clickableMentions:false, expandBar:false, expandBarSending:true, expandBarChats:true, silentLeave:false, silentEdit:false, silentEditNotice:true, silentDelete:false, localEdit:false, localEditMark:true, guildLurk:false, guildLurkIds:"", quietReplies:false, viewRaw:false, viewRawMessages:true, viewRawChannels:true, viewRawServers:true, viewRawPeople:true, viewRawRoles:true, viewRawHideContact:true, viewRawWrap:true, timeoutDuration:false, dndBanners:false, voiceDownload:false, cloneExpressions:false, listenAlong:false, listenAlongOffset:0, backgroundMedia:false, backgroundMediaAudio:true, backgroundMediaVideo:true, backgroundMediaSkip:10, landscapeFull:false, quietRepliesGuilds:true, quietRepliesGroups:true, quietRepliesMentioned:false, compressUploads:false, compressUploadsPhotos:true, compressUploadsVideos:true, compressUploadsAudio:true, hideAnything:false, hideAnythingSpots:"", fakeDeafen:false, fakeDeafenMuteMic:true, language:"auto", hiddenFeatures:"",
        hypeSquad:false, customIdle:false, customIdleMinutes:10, pauseInvites:false, fastDeleteChannels:false, fastDeleteChannelsConfirm:true, fastDeleteChannelsMenu:true, mutualGroupDMs:false, platformSpoof:false, platformSpoofDevice:"desktop", platformSpoofCustomJson:"",
        silentDeleteDms:false, cleanLinks:false, cleanLinksSend:true, cleanLinksCopy:true, cleanLinksOpen:true, hideUpsells:false, hideUpsellsPopups:true, hideUpsellsShop:true, hideUpsellsProfile:true, hideUpsellsKeepGetNitro:true, hideUpsellsCoachmarks:true, localBookmarks:false, partialCopy:false,
        callConfirm:false, callConfirmMode:"ask", silentMessages:false, messageTimestamps:false, messageTimestampsEdit:true, messageTimestamps24h:true,
        bypassGates:false, bypassGatesNsfw:true, bypassGatesSpoilers:true, textTransforms:false, textTransformsAuto:"none",
        hideCosmetics:false, hideCosmeticsDecorations:true, hideCosmeticsEffects:true, hideCosmeticsNameplates:true, hideCosmeticsTags:true, hideCosmeticsDisplayNameFonts:false,
        saveMediaAssets:false, roleMembers:false,
        reduceAnimations:false, reduceAnimationsBurst:true, reduceAnimationsTyping:true, externalBrowser:false,
        pinnedFeatures:"", recentFeatures:"",
        unlockStreamQuality:false, unlockStreamQualityPreset:"1080p60", unlockStreamQualityFps:60, unlockStreamQualityBypassUpsell:true, unlockSpotifyFree:false, noVoiceCancel:false, unlockSoundboard:false,
        whoReacted:false, bypassSlowmode:false, bypassSlowmodeQueue:true, typingNames:false,
        hideSystemMessages:false, hideSystemMessagesJoin:true, hideSystemMessagesBoost:true, hideSystemMessagesPin:true, hideSystemMessagesThread:false, hideSystemMessagesPoll:false,
        quickBlockIgnore:false, skipOnboarding:false, alwaysDeveloperMode:false, disableStickerAutopreview:false,
        performanceBoost:false, perfStopTrackers:true, perfFreezeMedia:false, perfPauseScrollGifs:true, perfAutoTrimBg:true, perfNetworkSaver:true, perfBatterySaver:true,
        pinDMs:false, pinDMsList:"", creationDate:false, creationDateFriendSince:true, creationDateRelative:true, copyEmbeds:false, revealMaskedLinks:false,
        confirmReactions:false, confirmReactionsMode:"old",
        keywordAlerts:false, keywordAlertsWords:"", keywordAlertsToast:true,
        cleanComposer:false, cleanComposerGift:true, cleanComposerApps:false, cleanComposerVoice:false,
        friendInvites:false, quoteForward:false, copyProfileDetails:false,
        friendConfirm:false, friendConfirmMode:"ask",
        showMeYourName:false, showMeYourNameSame:false,
        permissionsViewer:false,
        reverseImageSearch:false, reverseImageEngine:"ask",
        callTimer:false, memberCount:false, voiceChannelStatus:false,
        openSpotifyInApp:false, startupTimings:false,
        customRPC:false, customRPCType:0, customRPCName:"Bettercord", customRPCDetails:"", customRPCState:"", customRPCTimer:true,
        customRPCTimerMode:"elapsed", customRPCCountdownMins:30, customRPCElapsedOffsetHours:0, customRPCElapsedOffsetMins:0, customRPCLargeImg:"", customRPCLargeText:"", customRPCSmallImg:"", customRPCSmallText:"",
        customRPCBtn1Label:"", customRPCBtn1Url:"", customRPCBtn2Label:"", customRPCBtn2Url:"", customRPCPartyCur:0, customRPCPartyMax:0, customRPCStreamUrl:"", customRPCAppId:"", customRPCProfiles:"", customRPCYieldReal:false,
        customRPCCondMode:"always", customRPCCondStartHour:9, customRPCCondEndHour:23, customRPCCondStatusMask:"online,idle,dnd", customRPCAutoMedia:false,
        textMacros:false, textMacrosBuiltin:true, textMacrosTimestamps:true, textMacrosCustom:"",
        autoVoiceMute:false, autoVoiceMuteMic:true, autoVoiceMuteDeaf:false, autoVoiceMuteServersOnly:false,
        voiceLogger:false, voiceLoggerToast:true,
        forceKrisp:false,
        inAppBranding:false, inAppBrandingName:"Bettercord", inAppBrandingSub:"", inAppBrandingComposer:"",
        statusPresets:false, statusPresetsList:"",
        keepScreenAwake:false, keepScreenAwakeVoice:true, keepScreenAwakeVideo:true,
        autoMuteNewGuilds:false, autoMuteNewGuildsMute:true, autoMuteNewGuildsEveryone:true, autoMuteNewGuildsRoles:true, autoMuteNewGuildsPush:true, autoMuteNewGuildsEvents:true, autoMuteNewGuildsHideMuted:false,
        translateOutgoing:false, translateOutgoingLang:"es", translateOutgoingMode:"prefix",
        saveExpressions:false, spotifyShare:false, expandBios:false,
        autoSpoilerUploads:false, autoSpoilerUploadsScope:"all", autoSpoilerUploadsMediaOnly:true,
        noteIndicators:false, noteIndicatorsPreview:true,
        recentChannels:false,
        callVibration:false, callVibrationConnect:true, callVibrationDisconnect:true, callVibrationJoinEmpty:true,
        charCounter:false, charCounterThreshold:0,
        persistentDrafts:false,
        privacyQuickPanel:false,
        amoledPreset:false, amoledPresetPalette:"amoled", amoledPresetAccent:"blurple", amoledPresetCustomHex:"#5865F2", amoledPresetElevation:"flat", amoledPresetStatusStyle:"standard",
        quietHours:false, quietHoursStart:23, quietHoursEnd:7, quietHoursMode:"both",
        shareAsQuote:false, shareAsQuoteMeta:true,
        voiceVolumeBoost:false, voiceVolumeBoostMax:400, voiceVolumeBoostDefault:100,
        voiceSleepTimer:false, voiceSleepTimerMinutes:30,
        copyCodeBlocks:false,
        messageLinkPreview:false,
        favoriteChannels:false, favoriteChannelsList:"",
        serverEmojiBrowser:false, achievements:false,
        wordFilter:false, wordFilterWords:"", wordFilterMode:"spoiler",
        unreadJump:false,
        quickReplies:false, quickRepliesList:"On my way!::On my way!\nThanks!::Thanks, appreciate it!\nBusy right now::In a bit, busy right now.", quickRepliesSend:false, quickRepliesAction:"draft",
        invitePreview:false,
        smoothAnimations:false, smoothAnimationsScale:"0.5", smoothAnimationsLayout:true, smoothAnimationsFeel:"spring",
        chatExport:false, chatExportFormat:"txt", chatExportScope:"cached", chatExportFrom:"", chatExportTo:"",
        cleanUsernames:false, cleanUsernamesTags:true, cleanUsernamesFlair:true,
        localNicknames:false, localNicknamesMap:"",
        userTimezones:false, userTimezonesMap:"", userTimezones24h:true, userTimezonesShowDiff:true, userTimezonesChatDiff:false,
        guardLeaveGroup:false,
        noBandwidthKick:false,
        messageReminders:false, messageRemindersList:"",
        timestampBuilder:false, timestampBuilderStyle:"R",
        customWallpaper:false, customWallpaperUri:"", customWallpaperScope:"chat", customWallpaperScale:"cover", customWallpaperPos:"center", customWallpaperBlur:0, customWallpaperBrightness:70, customWallpaperTint:"none", customWallpaperTintHex:"#5865F2", customWallpaperChannels:"", customWallpaperGuilds:"",
        customAddons:false,
        linkShortener:false, linkShortenerProvider:"tinyurl", questRewardsBadge:false, stickerConfirm:false, inviteConfirm:false, noSwipeToReply:false, noAutoEmoji:false,
        imageEditor:false, imageEditorBeforeUpload:true, imageEditorMessageMenu:true,
        betterMessageMenu:false, betterMessageMenuPinCount:2,
        betterMediaViewer:false, betterMediaViewerPencil:true, betterMediaViewerCopy:false,
        betterComposer:false, betterComposerTimestamps:true, betterComposerSilent:true, betterComposerShorten:true, betterComposerSpoiler:true, betterComposerCode:true, betterComposerQuote:true, betterComposerClear:false, betterComposerEditor:true, betterComposerAi:true, betterComposerStartCollapsed:false,
        betterProfile:false, betterProfileLayout:"classic", betterProfileShowAge:true, betterProfileShowFriends:true, betterProfileShowBadges:true, betterProfileShowActions:true, betterProfileShowMutuals:true, betterVoicePanel:false, betterVoicePanelShowDeafen:true, betterVoicePanelShowSleep:true, betterVoicePanelShowVolume:true, betterVoicePanelShowJump:true,
        betterChannelMenu:false, betterChannelMenuPinCount:2,
        betterServerMenu:false, betterServerMenuPinCount:2,
        betterSettingsNav:false,
        backgroundMediaVideoMode:"pip",
        forceMobileNotifications:false, forceNotifyMessages:true, forceNotifyCalls:true, forceNotifyForeground:false, forceNotifyShortIdle:false, forceNotifyScope:"dms_mentions", forceNotifyDisabledDevices:"", forceNotifyThisDevice:true,
        aiReply:false, aiReplyProvider:"nano", aiReplyModel:"", aiReplyApiKey:"", aiReplyApiKeyMap:"", aiReplyModelMap:"", aiReplyEndpoint:"", aiReplyLocalUrl:"http://127.0.0.1:11434", aiReplyContextCount:8, aiReplySystemPrompt:"Reply concisely in a natural casual tone matching the conversation.", aiReplyTone:"natural", aiReplyScope:"dms", aiReplyPrefix:true, aiReplySmartSearch:true, aiReplyAutoFallback:true, aiReplyTemp:"balanced", aiReplyMaxTokens:240, aiReplyLearnStyle:false, aiReplyStyleIncludeSamples:false, aiReplyStyleProfile:"", aiReplyLang:"match", aiReplyMuteChannels:"", aiReplyBetaIdentity:true, aiReplyIncludeDraft:true,
        customPresets:"" };
    // The settings every feature starts from, for Reset to defaults on the Backup page.
    let DEFAULT_SETTINGS = null;
    function defaultSettings() {
        return DEFAULT_SETTINGS || (DEFAULT_SETTINGS = Object.freeze({
            debugLog: false, reportDevice: true, reportMemory: true, reportSettings: true, reportDebugLog: true, reportThreads: true, reportLogcat: true, reportLogcatBettercordOnly: false, reportLogcatFilterNoise: true, crashScreen: true, masterPause: false, privacyShield: false, voiceSpeed: false, voiceSpeedDefault: "1.0", voiceChanger: false, voiceChangerPreset: "off", undoSend: false, undoSendDelaySec: 5, exifStrip: false, exifStripGps: true, exifStripCamera: true, exifStripMeta: true, exifStripToast: true, bettercordLock: false, bettercordLockTimeoutSec: 60, netInspector: false, storageManager: false, dynamicPill: false, dynamicPillVoice: true, dynamicPillTyping: true, dynamicPillOnline: true, dynamicPillStyle: "compact", dynamicPillTap: "hub", autoRetrySend: false, autoRetryMax: 3, autoRetryDelaySec: 5, autoRetryNotify: true, quickEditLast: false, channelSummaries: false, losslessUploadV2: false, soundmojiUnlock: false, superReactionsUx: false, mediaVoiceExperiments: false, scamLinkWarnings: false, scamLinkLookalikes: true, scamLinkPunycode: true, scamLinkGift: true, sendGuards: false, sendGuardsTokens: true, sendGuardsApiKeys: true, sendGuardsPrivateKeys: true, sendGuardsMode: "warn", stripHiddenChars: false, stripHiddenZeroWidth: true, stripHiddenBidi: true, stripHiddenEdits: true, stripHiddenToast: false, chatMicroTools: false, toneIndicators: false, readMoreCollapse: false, readMoreCollapseLimit: 650, readMoreCollapseLines: 14, readMoreCollapseStyle: "snippet", betterForwards: false, betterSessions: false, betterSessionsLabels: "", showPronouns: false, betterPolls: false, betterPollsFormat: "full", betterPollsMinVotes: 1, typingSpoofer: false, typingSpooferMinutes: 5, alwaysOnline: false, autoReact: false, autoReactEmoji: "\u2764\ufe0f", autoReactChannels: "", autoReactCooldownSec: 4, autoReactSkipBots: true, betaFeatures: false, picker: false, voice: false, copyBios: false, favouriteAnything: false, freeNitro: false, emojis: true, stickers: true, hyperlinks: true,
            noTyping: false, quickDelete: false, noDelete: false, noDeleteSave: false, noDeleteLimit: 0, noDeleteEdits: true, noDeleteColor: "default", noDeleteBrightness: 50, noDeleteLogDeleted: true, noDeleteLogEdits: true, noDeleteLogOwn: false, noDeleteLogBots: false,
            jumpToTop: false, hiddenChannels: false, hiddenChannelsMenu: true, pastelize: false, pastelAll: false, pastelContent: false, platformIndicators: false, piDmHeader: true, piUserList: true, piProfile: true, piHideMobile: true, reviewDB: false, reviewWarning: true, readAll: false, readAllMode: "guilds",
            quests: false, questsSafeMode: true, questsVideo: true, questsPlay:false, questsActivity: false, questsEnroll: true, questsEnrollScope: "eligible", questsAutoClaim: false, questsPriority: "expiring", questsNotifyDone: true, questsSkippedIds: "", questsWebSimultaneous: true, questsWebAutoEnroll: false, questsHumanMode: true, questsHumanBreakPreset: "short", questsHumanBreakMinSec: 20, questsHumanBreakMaxSec: 60, questsHumanBreakEvery: "normal", questsHumanPacing: "balanced",
            badges: false, badgesGameTime: true, badgesUniqueGames: true, badgesCycleMinutes: 15, badgesGamesAtOnce: 2, badgesHideNsfw: true, badgesPinnedGame: "", badgesExcludedGames: "", systemFont: false, systemFontSource: "phone",
            systemEmoji: false, systemEmojiSource: "phone", gestures: false, gestureOwn: "edit", gestureOther: "reply", gestureTripleDelete: true, gestureHaptic: true,
            validUser: false, youBarSettings: false, splitMessages: false,
            translate: false, translateTarget: "discord", translateLanguage: "en", translateMode: "auto", translateAsk: "both", translateNote: true, translateOriginal: false, translateSkip: "",
            userNotif: false, userNotifFriends: true, userNotifStatus: true, userNotifMessages: true, userNotifTyping: true, userNotifPush: false, userNotifLogStatus: true, userNotifLogMessages: true, userNotifLogTyping: false,
            accountSwitcher: false, accountSwitcherYouBar: true, accountSwitcherShare: false, accountSwitcherNotify: true, appIcons: false, nitroThemes: false, customThemes: false, customThemesBackground: true, materialYou: false, materialYouColor: "wallpaper", materialYouTint: "balanced",
            iconPacks: false, iconPacksTheme: true,
            messageHighlight: false, messageHighlightThickness: 2, messageHighlightBrightness: 50, messageHighlightPingColor: "default", messageHighlightStyle: "bar", serverInfo: false, serverInfoFriends: true, serverEdit: false,
            fixEmbeds: false, fixEmbedsSites: "", fixEmbedsOptions: "", tenorGifs: false, tenorGifsSource: "both", hideBlocked: false, hideBlockedBlocked: true, hideBlockedIgnored: true, hideBlockedReplies: false, hideBlockedCloseDms: false, bulkDelete: false, bulkDeleteConfirm: true, bulkDeleteIncludeCached: true, experiments: false, noHandsfree: false, voiceOptions: false, voiceOptionsVolume: false, voiceOptionsVolumeLevel: 50, voiceOptionsOutput: "default", voiceOptionsJoinSound: true, voiceOptionsLeaveSound: true, voiceOptionsSoundVolume: 100, voiceOptionsExit: false, voiceOptionsExitSound: "", cleanChannels: false, cleanChannelsEmoji: true, cleanChannelsSymbols: true, cleanChannelsFonts: true, cleanChannelsSpaces: false, anonFiles: false, staffTag: false, staffTagOwner: true, staffTagAdmin: true, staffTagManager: true, staffTagMod: true, staffTagCrown: true, removedAlerts: false, removedAlertsFriends: true, removedAlertsServers: true, removedAlertsClosed: true, removedAlertsPush: false, fullImages: false, fullImagesChat: true, fullImagesViewer: true, fullImagesGifs: false, fullImagesAvatars: true, alwaysTrust: false, alwaysTrustLinks: true, alwaysTrustFiles: true, noConfirmPin: false, clickableMentions: false, expandBar: false, expandBarSending: true, expandBarChats: true, silentLeave: false, silentEdit: false, silentEditNotice: true, silentDelete: false, localEdit: false, localEditMark: true, guildLurk: false, guildLurkIds: "", quietReplies: false, viewRaw: false, viewRawMessages: true, viewRawChannels: true, viewRawServers: true, viewRawPeople: true, viewRawRoles: true, viewRawHideContact: true, viewRawWrap: true, timeoutDuration: false, dndBanners: false, voiceDownload: false, cloneExpressions: false, listenAlong: false, listenAlongOffset: 0, backgroundMedia: false, backgroundMediaAudio: true, backgroundMediaVideo: true, backgroundMediaSkip: 10, landscapeFull: false, quietRepliesGuilds: true, quietRepliesGroups: true, quietRepliesMentioned: false, compressUploads: false, compressUploadsPhotos: true, compressUploadsVideos: true, compressUploadsAudio: true, hideAnything: false, hideAnythingSpots: "", fakeDeafen: false, fakeDeafenMuteMic: true, language: "auto", hiddenFeatures: "",
            hypeSquad: false, customIdle: false, customIdleMinutes: 10, pauseInvites: false, fastDeleteChannels: false, fastDeleteChannelsConfirm: true, fastDeleteChannelsMenu: true, mutualGroupDMs: false, platformSpoof: false, platformSpoofDevice: "desktop", platformSpoofCustomJson: "",
            silentDeleteDms: false, cleanLinks: false, cleanLinksSend: true, cleanLinksCopy: true, cleanLinksOpen: true, hideUpsells: false, hideUpsellsPopups: true, hideUpsellsShop: true, hideUpsellsProfile: true, hideUpsellsKeepGetNitro: true, hideUpsellsCoachmarks: true, localBookmarks: false, partialCopy: false,
            callConfirm: false, callConfirmMode: "ask", silentMessages: false, messageTimestamps: false, messageTimestampsEdit: true, messageTimestamps24h: true,
            bypassGates: false, bypassGatesNsfw: true, bypassGatesSpoilers: true, textTransforms: false, textTransformsAuto: "none",
            hideCosmetics: false, hideCosmeticsDecorations: true, hideCosmeticsEffects: true, hideCosmeticsNameplates: true, hideCosmeticsTags: true, hideCosmeticsDisplayNameFonts: false,
            saveMediaAssets: false, roleMembers: false,
            reduceAnimations: false, reduceAnimationsBurst: true, reduceAnimationsTyping: true, externalBrowser: false,
            pinnedFeatures: "", recentFeatures: "",
            unlockStreamQuality: false, unlockStreamQualityPreset: "1080p60", unlockStreamQualityFps: 60, unlockStreamQualityBypassUpsell: true, unlockSpotifyFree: false, noVoiceCancel: false, unlockSoundboard: false,
            whoReacted: false, bypassSlowmode: false, bypassSlowmodeQueue: true, typingNames: false,
            hideSystemMessages: false, hideSystemMessagesJoin: true, hideSystemMessagesBoost: true, hideSystemMessagesPin: true, hideSystemMessagesThread: false, hideSystemMessagesPoll: false,
            quickBlockIgnore: false, skipOnboarding: false, alwaysDeveloperMode: false, disableStickerAutopreview: false,
            performanceBoost: false, perfStopTrackers: true, perfFreezeMedia: false, perfPauseScrollGifs: true, perfAutoTrimBg: true, perfNetworkSaver: true, perfBatterySaver: true,
            pinDMs: false, pinDMsList: "", creationDate: false, creationDateFriendSince: true, creationDateRelative: true, copyEmbeds: false, revealMaskedLinks: false,
            confirmReactions: false, confirmReactionsMode: "old",
            keywordAlerts: false, keywordAlertsWords: "", keywordAlertsToast: true,
            cleanComposer: false, cleanComposerGift: true, cleanComposerApps: false, cleanComposerVoice: false,
            friendInvites: false, quoteForward: false, copyProfileDetails: false,
            friendConfirm: false, friendConfirmMode: "ask",
            showMeYourName: false, showMeYourNameSame: false,
            permissionsViewer: false,
            reverseImageSearch: false, reverseImageEngine: "ask",
            callTimer: false, memberCount: false, voiceChannelStatus: false,
            openSpotifyInApp: false, startupTimings: false,
            customRPC: false, customRPCType: 0, customRPCName: "Bettercord", customRPCDetails: "", customRPCState: "", customRPCTimer: true,
            customRPCTimerMode: "elapsed", customRPCCountdownMins: 30, customRPCElapsedOffsetHours: 0, customRPCElapsedOffsetMins: 0, customRPCLargeImg: "", customRPCLargeText: "", customRPCSmallImg: "", customRPCSmallText: "",
            customRPCBtn1Label: "", customRPCBtn1Url: "", customRPCBtn2Label: "", customRPCBtn2Url: "", customRPCPartyCur: 0, customRPCPartyMax: 0, customRPCStreamUrl: "", customRPCAppId: "", customRPCProfiles: "", customRPCYieldReal: false,
            customRPCCondMode: "always", customRPCCondStartHour: 9, customRPCCondEndHour: 23, customRPCCondStatusMask: "online,idle,dnd", customRPCAutoMedia: false,
            textMacros: false, textMacrosBuiltin: true, textMacrosTimestamps: true, textMacrosCustom: "",
            autoVoiceMute: false, autoVoiceMuteMic: true, autoVoiceMuteDeaf: false, autoVoiceMuteServersOnly: false,
            voiceLogger: false, voiceLoggerToast: true,
            forceKrisp: false,
            inAppBranding: false, inAppBrandingName: "Bettercord", inAppBrandingSub: "", inAppBrandingComposer: "",
            statusPresets: false, statusPresetsList: "",
            keepScreenAwake: false, keepScreenAwakeVoice: true, keepScreenAwakeVideo: true,
            autoMuteNewGuilds: false, autoMuteNewGuildsMute: true, autoMuteNewGuildsEveryone: true, autoMuteNewGuildsRoles: true, autoMuteNewGuildsPush: true, autoMuteNewGuildsEvents: true, autoMuteNewGuildsHideMuted: false,
            translateOutgoing: false, translateOutgoingLang: "es", translateOutgoingMode: "prefix",
            saveExpressions: false, spotifyShare: false, expandBios: false,
            autoSpoilerUploads: false, autoSpoilerUploadsScope: "all", autoSpoilerUploadsMediaOnly: true,
            noteIndicators: false, noteIndicatorsPreview: true,
            recentChannels: false,
            callVibration: false, callVibrationConnect: true, callVibrationDisconnect: true, callVibrationJoinEmpty: true,
            charCounter: false, charCounterThreshold: 0,
            persistentDrafts: false,
            privacyQuickPanel: false,
            amoledPreset: false, amoledPresetPalette: "amoled", amoledPresetAccent: "blurple", amoledPresetCustomHex: "#5865F2", amoledPresetElevation: "flat", amoledPresetStatusStyle: "standard",
            quietHours: false, quietHoursStart: 23, quietHoursEnd: 7, quietHoursMode: "both",
            shareAsQuote: false, shareAsQuoteMeta: true,
            voiceVolumeBoost: false, voiceVolumeBoostMax: 400, voiceVolumeBoostDefault: 100,
            voiceSleepTimer: false, voiceSleepTimerMinutes: 30,
            copyCodeBlocks: false,
            messageLinkPreview: false,
            favoriteChannels: false, favoriteChannelsList: "",
            serverEmojiBrowser: false, achievements: false,
            wordFilter: false, wordFilterWords: "", wordFilterMode: "spoiler",
            unreadJump: false,
            quickReplies: false, quickRepliesList: "On my way!::On my way!\nThanks!::Thanks, appreciate it!\nBusy right now::In a bit, busy right now.", quickRepliesSend: false, quickRepliesAction: "draft",
            invitePreview: false,
            smoothAnimations: false, smoothAnimationsScale: "0.5", smoothAnimationsLayout: true, smoothAnimationsFeel: "spring",
            chatExport: false, chatExportFormat: "txt", chatExportScope: "cached", chatExportFrom: "", chatExportTo: "",
            cleanUsernames: false, cleanUsernamesTags: true, cleanUsernamesFlair: true,
            localNicknames: false, localNicknamesMap: "",
            userTimezones: false, userTimezonesMap: "", userTimezones24h: true, userTimezonesShowDiff: true, userTimezonesChatDiff: false,
            guardLeaveGroup: false,
            noBandwidthKick: false,
            messageReminders: false, messageRemindersList: "",
            timestampBuilder: false, timestampBuilderStyle: "R",
            customWallpaper: false, customWallpaperUri: "", customWallpaperScope: "chat", customWallpaperScale: "cover", customWallpaperPos: "center", customWallpaperBlur: 0, customWallpaperBrightness: 70, customWallpaperTint: "none", customWallpaperTintHex: "#5865F2", customWallpaperChannels: "", customWallpaperGuilds: "",
            customAddons: false,
            linkShortener: false, linkShortenerProvider: "tinyurl", questRewardsBadge: false, stickerConfirm: false, inviteConfirm: false, noSwipeToReply: false, noAutoEmoji: false,
            imageEditor: false, imageEditorBeforeUpload: true, imageEditorMessageMenu: true,
            betterMessageMenu: false, betterMessageMenuPinCount: 2,
            betterMediaViewer: false, betterMediaViewerPencil: true, betterMediaViewerCopy: false,
            betterComposer: false, betterComposerTimestamps: true, betterComposerSilent: true, betterComposerShorten: true, betterComposerSpoiler: true, betterComposerCode: true, betterComposerQuote: true, betterComposerClear: false, betterComposerEditor: true, betterComposerAi: true, betterComposerStartCollapsed: false,
            betterProfile: false, betterProfileLayout: "classic", betterProfileShowAge: true, betterProfileShowFriends: true, betterProfileShowBadges: true, betterProfileShowActions: true, betterProfileShowMutuals: true, betterVoicePanel: false, betterVoicePanelShowDeafen: true, betterVoicePanelShowSleep: true, betterVoicePanelShowVolume: true, betterVoicePanelShowJump: true,
            betterChannelMenu: false, betterChannelMenuPinCount: 2,
            betterServerMenu: false, betterServerMenuPinCount: 2,
            betterSettingsNav: false,
            backgroundMediaVideoMode: "pip",
            forceMobileNotifications: false, forceNotifyMessages: true, forceNotifyCalls: true, forceNotifyForeground: false, forceNotifyShortIdle: false, forceNotifyScope: "dms_mentions", forceNotifyDisabledDevices: "", forceNotifyThisDevice: true,
            aiReply: false, aiReplyProvider: "nano", aiReplyModel: "", aiReplyApiKey: "", aiReplyApiKeyMap: "", aiReplyModelMap: "", aiReplyEndpoint: "", aiReplyLocalUrl: "http://127.0.0.1:11434", aiReplyContextCount: 8, aiReplySystemPrompt: "Reply concisely in a natural casual tone matching the conversation.", aiReplyTone: "natural", aiReplyScope: "dms", aiReplyPrefix: true, aiReplySmartSearch: true, aiReplyAutoFallback: true, aiReplyTemp: "balanced", aiReplyMaxTokens: 240, aiReplyLearnStyle: false, aiReplyStyleIncludeSamples: false, aiReplyStyleProfile: "", aiReplyLang: "match", aiReplyMuteChannels: "", aiReplyBetaIdentity: true, aiReplyIncludeDraft: true,
            customPresets: ""
        }));
    }
    // Backup and restore (#68): when you last saved a backup, and whether a restore is being applied right now.
    const backup = {last:0, busy:"", restoring:false};
    // First-run setup on the Features list: done once any feature has been on, or after Not now. justOn is this session's
    // one-tap result (the keys it switched on), so Undo can put exactly those back.
    const starter = {done:false, justOn:null};
    // What you typed in the Features list's search bar (#68).
    const featureSearch = {query:"", rows:[], listeners:new Set(), cache:null};
    // Editing the Features list: edit shows every feature with an eye to hide or show it and a star to pin it;
    // open is whether the Hidden features row at the bottom is expanded; status ("all"|"on"|"pinned"|"off") and
    // category ("all"|groupKey) filter the Features list live.
    const NEW_FEATURES = new Set(["forceMobileNotifications", "aiReply", "customAddons", "customWallpaper", "chatExport", "cleanUsernames", "localNicknames", "userTimezones", "guardLeaveGroup", "noBandwidthKick", "messageReminders", "timestampBuilder", "achievements", "wordFilter", "unreadJump", "quickReplies", "invitePreview", "smoothAnimations", "amoledPreset", "linkShortener", "questRewardsBadge", "stickerConfirm", "inviteConfirm", "noSwipeToReply", "noAutoEmoji", "imageEditor", "betterMessageMenu", "betterMediaViewer", "betterComposer", "betterProfile", "betterVoicePanel", "betterChannelMenu", "betterServerMenu", "betterSettingsNav"]);
    const BETA_FEATURES = new Set(["aiReply"]);
    const featureList = {edit:false, open:false, status:"all", category:"all", expanded:new Set()};
    const status = { picker: false, attachment: false, request: false, menu: false, conversion: false, audioError: "", storage: "waiting" };
    // Live hook invocation counters & pending reload tracker inside $core scope (zero hardcoded status).
    const patchHits = Object.create(null);
    function patchHit(key) { patchHits[key] = (patchHits[key] || 0) + 1; }
    function patchHitOnce(key) { if (!patchHits[key]) patchHits[key] = 1; }
    const wiredFeatures = new Set();
    function wireFeature(feat) {
        wiredFeatures.add(feat);
        if (status.storage === "ready" && enabled(feat)) patchHit(feat);
    }
    const pendingReload = { needed: false, reasons: new Set() };
    let chatStreamVersion = 0;
    const listeners = new Set();
    const dirty = new Set();
    const sizeCache = new Map();
    const sizeQueue = [];
    const pendingVoice = new Map();
    const markedPayloads = new WeakMap();
    const wrapped = new WeakMap();
    // React Native installs Promise during its polyfill phase; no Promise use in this prelude.
    let React, RN, files, activeReads = 0, writePending = false, nextSave, writePromise = null, initFilesPromise = null;
    const conversions = new WeakMap();
    const readyUploads = new WeakMap();
    const compressJobs = new WeakMap();
    let compressCounter = 0;
    const activeJobs = new Map();
    let jobCounter = 0;
    const PREFS = "bettercord-settings.json";
    const PREFS_BAK = "bettercord-settings.bak.json";
    // Keep up to takes any number up to MAX_DELETED, or 0 for No limit; the saved file keeps the newest ARCHIVE_BYTES of it.
    const MAX_DELETED = 999999, ARCHIVE_BYTES = 64 * 1024 * 1024;
    // What the Read all button clears: servers, DMs, or both.
    const READ_ALL_MODES = ["guilds", "dms", "both"];
    // The devices Platform spoof can show, and Discord's own time before it sets you to Idle (minutes).
    const SPOOF_DEVICES = ["desktop", "web", "console", "s24", "pixel", "ios", "custom"], CUSTOM_IDLE_DEFAULT = 10;
    // What double-tapping your own message does: edit it, or reply like anyone else's.
    const GESTURE_OWN_MODES = ["edit", "reply"];
    // Which language Translate messages translates into: Discord's own language, the phone's, or one you pick (#79).
    const TRANSLATE_TARGETS = ["discord", "phone", "custom"];
    // Fix link previews: how a site's posts look (the full post, only its media, only its text, or the file itself).
    const FIX_STYLES = ["full", "gallery", "text", "media"];
    // The languages you can pick for "Another language", as Google Translate codes (#79). Chinese comes in both scripts.
    const TRANSLATE_LANGUAGES = ["af", "ar", "bg", "bn", "ca", "cs", "cy", "da", "de", "el", "en", "eo", "es", "et", "fa", "fi", "fil", "fr",
        "ga", "gl", "gu", "he", "hi", "hr", "hu", "hy", "id", "is", "it", "ja", "jv", "ka", "kk", "km", "ko", "la", "lt", "lv", "mk", "ml", "mn",
        "mr", "ms", "my", "ne", "nl", "no", "pa", "pl", "pt", "ro", "ru", "sk", "sl", "sq", "sr", "sv", "sw", "ta", "te", "th", "tr", "uk", "ur",
        "uz", "vi", "zh-CN", "zh-TW"];
    // Each language in its own words, like the Language page lists Bettercord's languages (#82): you find yours whatever
    // language Bettercord is shown in. The name in Bettercord's language goes under it.
    const TRANSLATE_NATIVE = {
        af:"Afrikaans", ar:"\u0627\u0644\u0639\u0631\u0628\u064a\u0629", bg:"\u0411\u044a\u043b\u0433\u0430\u0440\u0441\u043a\u0438",
        bn:"\u09ac\u09be\u0982\u09b2\u09be", ca:"Catal\u00e0", cs:"\u010ce\u0161tina", cy:"Cymraeg", da:"Dansk", de:"Deutsch",
        el:"\u0395\u03bb\u03bb\u03b7\u03bd\u03b9\u03ba\u03ac", en:"English", eo:"Esperanto", es:"Espa\u00f1ol", et:"Eesti",
        fa:"\u0641\u0627\u0631\u0633\u06cc", fi:"Suomi", fil:"Filipino", fr:"Fran\u00e7ais", ga:"Gaeilge", gl:"Galego",
        gu:"\u0a97\u0ac1\u0a9c\u0ab0\u0abe\u0aa4\u0ac0", he:"\u05e2\u05d1\u05e8\u05d9\u05ea", hi:"\u0939\u093f\u0928\u094d\u0926\u0940",
        hr:"Hrvatski", hu:"Magyar", hy:"\u0540\u0561\u0575\u0565\u0580\u0565\u0576", id:"Bahasa Indonesia", is:"\u00cdslenska",
        it:"Italiano", ja:"\u65e5\u672c\u8a9e", jv:"Basa Jawa", ka:"\u10e5\u10d0\u10e0\u10d7\u10e3\u10da\u10d8",
        kk:"\u049a\u0430\u0437\u0430\u049b \u0442\u0456\u043b\u0456", km:"\u1781\u17d2\u1798\u17c2\u179a", ko:"\ud55c\uad6d\uc5b4",
        la:"Latina", lt:"Lietuvi\u0173", lv:"Latvie\u0161u", mk:"\u041c\u0430\u043a\u0435\u0434\u043e\u043d\u0441\u043a\u0438",
        ml:"\u0d2e\u0d32\u0d2f\u0d3e\u0d33\u0d02", mn:"\u041c\u043e\u043d\u0433\u043e\u043b", mr:"\u092e\u0930\u093e\u0920\u0940",
        ms:"Bahasa Melayu", my:"\u1019\u103c\u1014\u103a\u1019\u102c", ne:"\u0928\u0947\u092a\u093e\u0932\u0940", nl:"Nederlands",
        no:"Norsk", pa:"\u0a2a\u0a70\u0a1c\u0a3e\u0a2c\u0a40", pl:"Polski", pt:"Portugu\u00eas", ro:"Rom\u00e2n\u0103",
        ru:"\u0420\u0443\u0441\u0441\u043a\u0438\u0439", sk:"Sloven\u010dina", sl:"Sloven\u0161\u010dina", sq:"Shqip",
        sr:"\u0421\u0440\u043f\u0441\u043a\u0438", sv:"Svenska", sw:"Kiswahili", ta:"\u0ba4\u0bae\u0bbf\u0bb4\u0bcd",
        te:"\u0c24\u0c46\u0c32\u0c41\u0c17\u0c41", th:"\u0e44\u0e17\u0e22", tr:"T\u00fcrk\u00e7e",
        uk:"\u0423\u043a\u0440\u0430\u0457\u043d\u0441\u044c\u043a\u0430", ur:"\u0627\u0631\u062f\u0648", uz:"O\u02bbzbekcha",
        vi:"Ti\u1ebfng Vi\u1ec7t", "zh-CN":"\u7b80\u4f53\u4e2d\u6587", "zh-TW":"\u7e41\u9ad4\u4e2d\u6587"};
    // When Translate messages translates: everything on screen, or only messages you pick from the hold menu.
    const TRANSLATE_MODES = ["auto", "manual"];
    // How you ask in "Only when you ask" (#82): the bar at the top of a chat, Translate in a message's menu, or both.
    // One choice instead of two switches, so there's always a way to translate.
    const TRANSLATE_ASKS = ["both", "bar", "menu"];
    // Where the GIF picker's GIFs come from with Bring back Tenor GIFs on: Tenor first with Discord's own mixed in, or only Tenor.
    const TENOR_SOURCES = ["both", "tenor"];
    // Where Use your phone's font / emojis get their look: the phone's own, or a font file you imported.
    const FONT_SOURCES = ["phone", "file"];
    // Left bar thickness multiplier (0 = None / 0dp, 1x = 2dp default, 2x = 4dp, 3x = 6dp, 4x = 8dp) and highlight color presets (#60).
    const HIGHLIGHT_THICKNESSES = [0, 1, 2, 3, 4];
    // How strongly a highlighted row is tinted behind its text, 0 to 100 %. 50 is Discord's own tint (alpha 1a, about
    // 10%); 0 leaves only the bar and 100 is about 40%, still light enough to read on. The pills are these steps.
    const BRIGHTNESS_STEPS = [0, 25, 50, 75, 100];
    const BADGE_CYCLE_MIN = 5, BADGE_CYCLE_MAX = 240, BADGE_CYCLE_PRESETS = [10, 15, 30];
    // Running games counted at the same time for Game time; 1 is one game, like before.
    const BADGE_AT_ONCE = [1, 2, 3];
    function badgeAtOnce(value) { const n = Math.floor(Number(value)); return BADGE_AT_ONCE.includes(n) ? n : 2; }
    function badgeCycleMinutes(value) { const n = Math.floor(Number(value)); return Number.isFinite(n) ? Math.max(BADGE_CYCLE_MIN, Math.min(BADGE_CYCLE_MAX, n)) : 30; }
    function listenAlongOffsetValue(value) { const n = Math.round(Number(value)); return Number.isFinite(n) ? Math.max(-10, Math.min(10, n)) : 0; }
    function brightness(value) { const n = Math.round(Number(value)); return Number.isFinite(n) ? Math.max(0, Math.min(100, n)) : 50; }
    function highlightAlpha(level) {
        const n = brightness(level), a = n <= 50 ? Math.round(n * 26 / 50) : Math.round(26 + (n - 50) * 76 / 50);
        return (a < 16 ? "0" : "") + a.toString(16);
    }
    const HIGHLIGHT_COLOR_MAP = {default:"", yellow:"#f0b232", blurple:"#5865f2", green:"#23a55a", cyan:"#00a8fc", pink:"#eb459e", purple:"#9b59b6", orange:"#e67e22", red:"#f23f43"};
    function isHighlightColor(value) {
        return typeof value === "string" && (owns(HIGHLIGHT_COLOR_MAP, value) || /^#[0-9a-fA-F]{6}$/.test(value.trim()));
    }
    function normalizeHighlightColor(value) {
        if (typeof value !== "string") return "default";
        const trimmed = value.trim().toLowerCase();
        return owns(HIGHLIGHT_COLOR_MAP, trimmed) || /^#[0-9a-f]{6}$/.test(trimmed) ? trimmed : "default";
    }
    // The language of Bettercord settings. English is built in; every other one is a file in the patched APK
    // (assets/bettercord/i18n), read once when it's first needed, so none of them slows down Discord's start.
    const UI_LANGUAGES = [["en","English","English"],["bg","\u0411\u044a\u043b\u0433\u0430\u0440\u0441\u043a\u0438","Bulgarian"],["cs","\u010ce\u0161tina","Czech"],
        ["da","Dansk","Danish"],["de","Deutsch","German"],["el","\u0395\u03bb\u03bb\u03b7\u03bd\u03b9\u03ba\u03ac","Greek"],["es","Espa\u00f1ol","Spanish"],
        ["fi","Suomi","Finnish"],["fr","Fran\u00e7ais","French"],["hi","\u0939\u093f\u0928\u094d\u0926\u0940","Hindi"],["hr","Hrvatski","Croatian"],
        ["hu","Magyar","Hungarian"],["id","Bahasa Indonesia","Indonesian"],["it","Italiano","Italian"],["ja","\u65e5\u672c\u8a9e","Japanese"],
        ["ko","\ud55c\uad6d\uc5b4","Korean"],["lt","Lietuvi\u0173","Lithuanian"],["nl","Nederlands","Dutch"],["no","Norsk","Norwegian"],
        ["pl","Polski","Polish"],["pt-BR","Portugu\u00eas do Brasil","Portuguese (Brazil)"],["ro","Rom\u00e2n\u0103","Romanian"],
        ["ru","\u0420\u0443\u0441\u0441\u043a\u0438\u0439","Russian"],["sv","Svenska","Swedish"],["th","\u0e44\u0e17\u0e22","Thai"],
        ["tr","T\u00fcrk\u00e7e","Turkish"],["uk","\u0423\u043a\u0440\u0430\u0457\u043d\u0441\u044c\u043a\u0430","Ukrainian"],
        ["vi","Ti\u1ebfng Vi\u1ec7t","Vietnamese"],["zh-CN","\u7b80\u4f53\u4e2d\u6587","Chinese (Simplified)"],["zh-TW","\u7e41\u9ad4\u4e2d\u6587","Chinese (Traditional)"]];
    const UI_CODES = new Set(UI_LANGUAGES.map(entry => entry[0]));
    const isLanguage = value => value === "auto" || UI_CODES.has(value);
    const I18N_PREFIX = "bettercord-i18n-v1:";
    const i18n = {packs:new Map(), loading:new Set(), version:0, shownIn:null};
    // A language file that couldn't be read: English is shown instead.
    const EMPTY_PACK = Object.freeze({});
    let localeStore = null, cachedLocale = undefined, cachedLocaleCode = "en";
    // Discord's language as one of Bettercord's: "pt-BR" and "pt-PT" both read Portuguese, "es-419" Spanish.
    function languageFor(locale) {
        if (typeof locale !== "string") return "en";
        const parts = locale.replace("_", "-").split("-"), base = parts[0].toLowerCase(), region = (parts[1] || "").toUpperCase();
        if (base === "zh") return /^(TW|HK|MO|HANT)$/.test(region) ? "zh-TW" : "zh-CN";
        if (base === "pt") return "pt-BR";
        if (base === "nb" || base === "nn") return "no";
        return UI_CODES.has(base) ? base : "en";
    }
    function uiLanguage() {
        const lang = settings.language;
        if (lang !== "auto") return UI_CODES.has(lang) ? lang : "en";
        let locale = null;
        try { locale = localeStore && localeStore.locale; } catch (_) { void _; }
        if (locale === cachedLocale) return cachedLocaleCode;
        cachedLocale = locale;
        return cachedLocaleCode = languageFor(locale);
    }
    // Every Bettercord text goes through here: the chosen language's wording, or the English one until it has loaded
    // (or when it has no wording for it). {name} parts are filled in afterwards, so numbers are never translated.
    function tr(text, vars) {
        let out = text;
        const code = uiLanguage();
        if (code !== "en") {
            const pack = i18n.packs.get(code);
            if (pack) { const found = pack[text]; if (typeof found === "string" && found) out = found; }
            else loadLanguage(code);
        }
        return vars ? out.replace(/\{(\w+)\}/g, (match, name) => vars[name] != null ? String(vars[name]) : match) : out;
    }
    // Which plural form a whole number takes in each Bettercord language (CLDR's rules). Discord's Hermes has no
    // Intl.PluralRules, so these are built in: Russian needs "21 перевод" and "22 перевода", French "0 traduction".
    function pluralKind(code, n) {
        n = Math.abs(Math.floor(n));
        const d = n % 10, h = n % 100, teen = h >= 11 && h <= 19, few = d >= 2 && d <= 4 && !(h >= 12 && h <= 14);
        switch (code) {
            case "ja": case "ko": case "zh-CN": case "zh-TW": case "th": case "vi": case "id": return "other";
            case "fr": case "pt-BR": case "hi": return n <= 1 ? "one" : "other";
            case "ru": case "uk": return d === 1 && h !== 11 ? "one" : few ? "few" : "many";
            case "hr": return d === 1 && h !== 11 ? "one" : few ? "few" : "other";
            case "pl": return n === 1 ? "one" : few ? "few" : "many";
            case "cs": return n === 1 ? "one" : n >= 2 && n <= 4 ? "few" : "other";
            case "lt": return d === 1 && !teen ? "one" : d >= 2 && !teen ? "few" : "other";
            case "ro": return n === 1 ? "one" : n === 0 || h >= 1 && h <= 19 ? "few" : "other";
            default: return n === 1 ? "one" : "other";
        }
    }
    // "1 translation" / "3 translations". A language file can give every plural form its language has,
    // as {"one":..., "few":..., "many":..., "other":...}.
    function pl(n, one, other, vars) {
        const code = uiLanguage(), pack = code !== "en" && i18n.packs.get(code), forms = pack && pack[other];
        const kind = pack ? pluralKind(code, n) : n === 1 ? "one" : "other";
        let text;
        if (forms && typeof forms === "object") text = typeof forms[kind] === "string" ? forms[kind] : typeof forms.other === "string" ? forms.other : tr(kind === "one" ? one : other);
        else text = tr(kind === "one" ? one : other);
        const out = text.replace(/\{n\}/g, String(n));
        return vars ? out.replace(/\{(\w+)\}/g, (match, name) => vars[name] != null ? String(vars[name]) : match) : out;
    }
    function loadLanguage(code) {
        if (code === "en" || i18n.packs.has(code) || i18n.loading.has(code) || !files || typeof files.readAsset !== "function") return;
        i18n.loading.add(code);
        Promise.resolve().then(() => files.readAsset(I18N_PREFIX + code, "utf8")).then(text => {
            const pack = safeJsonParse(text, null), strings = pack && pack.strings;
            if (!strings || typeof strings !== "object" || Array.isArray(strings)) throw new Error("Invalid language file");
            i18n.packs.set(code, strings);
        }).catch(() => { i18n.packs.set(code, EMPTY_PACK); }).then(() => { i18n.loading.delete(code); languageChanged(); });
    }
    function languageChanged() {
        i18n.version++; i18n.shownIn = uiLanguage();
        diagSendStrings();
        if (features.backgroundMedia) backgroundMediaLabels();
        notify("*");
        // Only the "Translated from ..." line under a translation is in Bettercord's language: redraw just those rows,
        // not every message on screen, and nothing while the feature is off or that line isn't shown.
        if (features.translate && enabled("translate") && (settings.translateNote || settings.translateOriginal)) translateRelabel();
        // The timeout tag and the voice message Download button are drawn by Discord's native rows too.
        if ((features.timeoutDuration && enabled("timeoutDuration")) || (features.voiceDownload && enabled("voiceDownload"))) chatAdditionsRelabel();
    }
    // A sub-option (piProfile, reviewWarning, pastelAll...) must also wake components that
    // subscribed to its plugin: those pages and badges read several of its settings at once.
    // Counts every notify, so a component that rendered before it subscribed can tell it missed one (useSettings).
    let notifyCount = 0;
    const notify = key => {
        notifyCount++;
        const owner = key && key !== "*" ? featureFor(key) : null;
        listeners.forEach(entry => {
            const ek = entry.key;
            if (!ek || key === "*" || key === "language") { entry.fn(); return; }
            if (Array.isArray(ek)) {
                if (ek.includes(key) || (owner && ek.includes(owner))) entry.fn();
            } else if (ek === key || (owner && ek === owner)) {
                entry.fn();
            }
        });
    };
    const data = (obj, key) => {
        const descriptor = obj && Object.getOwnPropertyDescriptor(obj, key);
        return descriptor && "value" in descriptor ? descriptor.value : undefined;
    };
    const owns = (obj, key) => obj != null && Object.prototype.hasOwnProperty.call(obj, key);
    function safeDefineProperty(obj, key, desc) {
        if (!obj || (typeof obj !== "object" && typeof obj !== "function")) return false;
        try {
            const cur = Object.getOwnPropertyDescriptor(obj, key);
            if (cur && cur.configurable === false) return false;
            Object.defineProperty(obj, key, desc);
            return true;
        } catch (_) { return false; }
    }
    const safeJsonParse = (text, fallback) => {
        if (typeof text !== "string" || !text) return fallback;
        try { return JSON.parse(text); } catch (_) { return fallback; }
    };
    // enabled() runs inside nearly every hook: resolve setting -> feature once, not per call.
    // Off settings (most of them) return before any lookup, and a plain object beats Map.get on Hermes
    // (1.23x on Hermes).
    const safeModeState = {active:false, checked:false};
    const featureTable = Object.create(null);
    const enabled = key => {
        if (safeModeState.active || settings.masterPause) return false;
        if (!settings[key]) return false;
        const feature = featureTable[key] || featureFor(key);
        // An option only counts while its main switch is on too. Only FreeNitro checked that, so
        // "Removing link previews" kept skipping the question after QuickDelete itself was turned off.
        return feature === key ? !!features[key] : !!(features[feature] && settings[feature]);
    };

    // The font Discord started with; the native side reads the same saved setting at launch.
    let fontInUse = false;
    // Emojis are the same: the native side reads the saved setting once at launch, and so does this.
    let emojiInUse = false;
    // Which look each one started with: the phone's, or the imported file (the native side reads the same settings).
    let fontSourceInUse = "phone", emojiSourceInUse = "phone";
    function settingsSnapshot() {
        const extra = {};
        if (features.reviewDB && reviewToken && reviewAccount) extra.reviewAuth = {account:reviewAccount, token:reviewToken};
        if (features.userNotif && userNotif.ids.size) extra.userNotifIds = Array.from(userNotif.ids);
        if (features.removedAlerts && settings.removedAlerts) { const seen = removedSeenData(); if (seen) extra.removedSeen = seen; }
        if (features.badges) {
            const played = {};
            Object.keys(badges.playedAll).forEach(id => { if (badges.playedAll[id].size) played[id] = Array.from(badges.playedAll[id]); });
            if (Object.keys(played).length) extra.badgesPlayed = played;
            if (badges.legacyPlayed) extra.badgesPlayedIds = badges.legacyPlayed;
            if (!badges.legacyOn) extra.badgesAccounts = Array.from(badges.accounts);
        }
        if (features.badges && Object.keys(badges.grants).length) extra.badgesGrants = badges.grants;
        // Kept until someone signs in to take it over, so a save before that doesn't lose it.
        else if (features.badges && badges.legacyGrant) extra.badgesGrant = badges.legacyGrant;
        if (backup.last) extra.lastBackup = backup.last;
        if (starter.done) extra.setupDone = true;
        extra.debugLogDefaultOn = true;
        if (features.hideAnything && settings.hideAnythingSpots) { const labels = hideRowLabels(); if (labels) extra.hideAnythingLabels = labels; }
        if (features.materialYou && materialYou.system) extra.materialYouSystem = materialYou.system;
        if (features.serverEdit && serverEdits.size) extra.serverEdits = serverEditData(false);
        if (features.localEdit && localEdits.size) extra.localEdits = localEditData();
        if (features.localBookmarks && localBookmarksMap.size) extra.localBookmarks = localBookmarksData();
        if (features.achievements && achievementsHasData()) extra.achievementsData = achievementsExport();
        // Saved themes get their own key: "nitroThemes" is the on/off switch, and writing the theme data there overwrote it.
        if ((features.nitroThemes || features.accountSwitcher) && nitroThemeHasAny()) extra.nitroThemeData = nitroThemeData();
        extra.lastRevision = revision;
        return JSON.stringify(Object.keys(extra).length ? cloneRecord(settings, extra) : settings);
    }
    let saveTimer = undefined;
    function saveNow() {
        if (saveTimer !== undefined && global.clearTimeout) { global.clearTimeout(saveTimer); saveTimer = undefined; }
        ensureFiles();
        if (!files || status.storage === "loading" || (status.storage === "read failed (defaults)" && !dirty.size)) return;
        // Keep only the newest waiting snapshot, not one Promise/string per toggle.
        nextSave = settingsSnapshot();
        if (writePending) return writePromise;
        writePending = true;
        function persist() {
            const snapshot = nextSave;
            nextSave = undefined;
            return Promise.resolve().then(() => files.writeFile("documents", PREFS, snapshot, "utf8")).then(() => {
                status.storage = "saved";
                return Promise.resolve(files.writeFile("documents", PREFS_BAK, snapshot, "utf8")).catch(() => {});
            }, error => { status.storage = "save failed (session only)"; dlog("E", "settings", "couldn't save the settings file: " + dlogText(error)); }).then(() => {
                notify();
                if (nextSave !== undefined && nextSave !== snapshot) return persist();
                nextSave = undefined;
                writePending = false;
                writePromise = null;
            });
        }
        writePromise = Promise.resolve().then(persist);
        return writePromise;
    }
    function save() {
        ensureFiles();
        if (!files || status.storage === "loading" || (status.storage === "read failed (defaults)" && !dirty.size)) return;
        if (typeof global.setTimeout !== "function") return saveNow();
        if (saveTimer !== undefined && global.clearTimeout) global.clearTimeout(saveTimer);
        saveTimer = global.setTimeout(() => { saveTimer = undefined; saveNow(); }, 150);
    }
    function flushSave() {
        ensureFiles();
        if (!files) return Promise.resolve(false);
        if (saveTimer !== undefined && global.clearTimeout) { global.clearTimeout(saveTimer); saveTimer = undefined; }
        const waitInit = status.storage === "loading" && initFilesPromise ? initFilesPromise.catch(() => {}) : Promise.resolve();
        return waitInit.then(() => {
            if (!files) return false;
            const p = saveNow();
            return (p ? p : Promise.resolve()).then(() => status.storage !== "save failed (session only)");
        });
    }
    // Typing 0 in the maximum box used to jump it to 512; anything below 1 now means the lowest, 1.
    function deleteLimit(value) { const n = Math.floor(Number(value)); return n === 0 ? 0 : Number.isFinite(n) ? Math.max(1, Math.min(MAX_DELETED, n)) : 0; }
    // How many deleted messages stay in chat: the Keep up to number, or all of them with No limit (0).
    function keepCap() { return settings.noDeleteLimit > 0 ? settings.noDeleteLimit : Infinity; }
    // 1.18.0 moved the deleted messages color from Message highlights to Keep deleted messages: a settings file or
    // backup from before keeps the color you picked.
    // 1.20.0 folded Spaces in channel names into Clean channel names: someone who only had spaces on keeps exactly that
    // (cleaning on, with only its Spaces option), and someone who had both keeps both.
    function migrateSettings(raw) {
        // 1.20.0 folded Hide the gift button, Hide the call button, Hide extra buttons and Hide the Quests banner into Remove
        // anything: whatever they hid stays removed, as Remove anything spots.
        if (raw && typeof raw === "object" && (raw.hideGift === true || raw.hideCall === true || raw.hideButtons === true || raw.hideQuestDock === true)) {
            const spots = typeof raw.hideAnythingSpots === "string" && raw.hideAnythingSpots ? raw.hideAnythingSpots.split(",") : [];
            const add = key => { if (spots.indexOf(key) < 0) spots.push(key); };
            const option = (key, fallback) => raw[key] === undefined ? fallback : raw[key] === true;
            if (raw.hideGift === true) add("chat.gift");
            if (raw.hideCall === true) add("profile.call");
            if (raw.hideQuestDock === true) add("you.questBanner");
            if (raw.hideButtons === true) {
                if (option("hideButtonsQuests", true)) add("you.quests");
                if (option("hideButtonsShop", true)) add("you.shop");
                if (option("hideButtonsNitro", true)) add("you.nitro");
                if (option("hideButtonsApps", true)) add("attach.apps");
                if (option("hideButtonsPolls", false)) add("attach.polls");
                if (option("hideButtonsPhotos", false)) add("attach.photos");
            }
            raw.hideAnythingSpots = spots.join(",");
            raw.hideAnything = true;
        }
        // 1.21.0 moved Fix link previews' Post style, Translate posts, Dark Tumblr posts and Remove tracking from the page into
        // each site's own settings: every site that can use an old choice keeps it.
        if (raw && typeof raw === "object" && raw.fixEmbedsOptions === undefined && (raw.fixEmbedsClean === false || raw.fixEmbedsDark === false ||
            typeof raw.fixEmbedsStyle === "string" && raw.fixEmbedsStyle !== "full" || typeof raw.fixEmbedsTranslate === "string" && raw.fixEmbedsTranslate !== "off"))
            raw.fixEmbedsOptions = fixOptionsFromGlobal(raw);
        if (raw && typeof raw === "object" && raw.noDeleteColor === undefined && typeof raw.messageHighlightDeletedColor === "string")
            raw.noDeleteColor = raw.messageHighlightDeletedColor;
        if (raw && typeof raw === "object" && raw.dashless === true && raw.cleanChannelsSpaces === undefined) {
            raw.cleanChannelsSpaces = true;
            if (raw.cleanChannels !== true) {
                raw.cleanChannels = true;
                raw.cleanChannelsEmoji = false; raw.cleanChannelsSymbols = false; raw.cleanChannelsFonts = false;
            }
        }
        return raw;
    }
    // A saved or imported value for one setting, cleaned up, or undefined when it can't be used. Shared by the settings
    // file and by restoring a backup, so a hand-edited backup can never put a setting in a state the pages can't show.
    function acceptedSetting(key, value) {
        if (!owns(settings, key) || typeof value !== typeof settings[key]) return undefined;
        if (key === "readAllMode" && !READ_ALL_MODES.includes(value) || key === "gestureOwn" && !GESTURE_OWN_MODES.includes(value) ||
            key === "translateTarget" && !TRANSLATE_TARGETS.includes(value) || key === "translateLanguage" && !TRANSLATE_LANGUAGES.includes(value) || key === "translateMode" && !TRANSLATE_MODES.includes(value) || key === "translateAsk" && !TRANSLATE_ASKS.includes(value) || key === "tenorGifsSource" && !TENOR_SOURCES.includes(value) || key === "voiceOptionsOutput" && !VOICE_OUTPUTS.includes(value) || key === "voiceOptionsExitSound" && !(value === "" || typeof value === "string" && VOICE_SOUND_ID.test(value)) ||
            (key === "systemFontSource" || key === "systemEmojiSource") && !FONT_SOURCES.includes(value) ||
            key === "messageHighlightThickness" && !HIGHLIGHT_THICKNESSES.includes(value) || key === "language" && !isLanguage(value)) return undefined;
        if (key === "messageHighlightPingColor" || key === "noDeleteColor") return isHighlightColor(value) ? normalizeHighlightColor(value) : undefined;
        if (key === "messageHighlightBrightness" || key === "noDeleteBrightness") return brightness(value);
        if (key === "noDeleteLimit") return deleteLimit(value);
        if (key === "voiceOptionsVolumeLevel" || key === "voiceOptionsSoundVolume") return brightness(value);
        if (key === "listenAlongOffset") return listenAlongOffsetValue(value);
        if (key === "badgesCycleMinutes") return badgeCycleMinutes(value);
        if (key === "badgesGamesAtOnce") return badgeAtOnce(value);
        if (key === "fixEmbedsSites") return fixSitesText(value);
        if (key === "fixEmbedsOptions") return fixOptionsClean(value);
        if (key === "translateSkip") return translateSkipText(value);
        if (key === "guildLurkIds") return guildLurkText(value);
        if (key === "customIdleMinutes") return customIdleValue(value);
        if (key === "platformSpoofDevice") return SPOOF_DEVICES.includes(value) ? value : undefined;
        if (key === "backgroundMediaSkip") return [5, 10, 15, 30].includes(value) ? value : undefined;
        if (key === "hiddenFeatures" || key === "pinnedFeatures" || key === "recentFeatures") return hiddenFeaturesText(value);
        if (key === "hideAnythingSpots") return hideSpotsText(value);
        if (key === "materialYouColor") return myIsColor(value) ? value.toLowerCase() : undefined;
        if (key === "materialYouTint") return MY_TINTS.includes(value) ? value : undefined;
        if (key === "callConfirmMode" || key === "friendConfirmMode") return value === "ask" || value === "skip" ? value : undefined;
        if (key === "textTransformsAuto") return ["none", "mock", "leet", "upper"].includes(value) ? value : undefined;
        if (key === "unlockStreamQualityPreset") return ["1080p60", "1440p60", "source60"].includes(value) ? value : undefined;
        if (key === "unlockStreamQualityFps") { const n = Math.floor(Number(value)); return n === 30 || n === 60 ? n : undefined; }
        if (key === "confirmReactionsMode") return value === "old" || value === "all" ? value : undefined;
        if (key === "reverseImageEngine") return ["ask", "lens", "saucenao", "tineye", "iqdb", "yandex"].includes(value) ? value : undefined;
        if (key === "pinDMsList") return typeof value === "string" ? value.split(",").map(s => s.trim()).filter(s => /^\d{15,21}$/.test(s)).slice(0, 50).join(",") : undefined;
        if (key === "keywordAlertsWords") return typeof value === "string" ? value.slice(0, 2000) : undefined;
        if (key === "customRPCType") return [0, 1, 2, 3, 5].includes(Number(value)) ? Number(value) : undefined;
        if (key === "customRPCTimerMode") return ["off", "elapsed", "countdown"].includes(value) ? value : undefined;
        if (key === "customRPCCountdownMins") { const n = Math.floor(Number(value)); return Number.isFinite(n) ? Math.max(1, Math.min(1440, n)) : undefined; }
        if (key === "customRPCPartyCur" || key === "customRPCPartyMax") { const n = Math.floor(Number(value)); return Number.isFinite(n) ? Math.max(0, Math.min(999, n)) : undefined; }
        if (key === "customRPCName" || key === "customRPCDetails" || key === "customRPCState" || key === "customRPCLargeText" || key === "customRPCSmallText") return typeof value === "string" ? value.slice(0, 128) : undefined;
        if (key === "customRPCBtn1Label" || key === "customRPCBtn2Label") return typeof value === "string" ? value.slice(0, 32) : undefined;
        if (key === "customRPCLargeImg" || key === "customRPCSmallImg" || key === "customRPCBtn1Url" || key === "customRPCBtn2Url" || key === "customRPCStreamUrl") return typeof value === "string" ? value.slice(0, 512) : undefined;
        if (key === "customRPCAppId") return typeof value === "string" ? value.trim().slice(0, 24) : undefined;
        if (key === "customRPCProfiles" || key === "statusPresetsList") return typeof value === "string" ? value.slice(0, 12000) : undefined;
        if (key === "inAppBrandingName") return typeof value === "string" ? value.slice(0, 40) : undefined;
        if (key === "inAppBrandingSub" || key === "inAppBrandingComposer") return typeof value === "string" ? value.slice(0, 80) : undefined;
        if (key === "translateOutgoingLang") return TRANSLATE_LANGUAGES.includes(value) ? value : undefined;
        if (key === "translateOutgoingMode") return value === "prefix" || value === "auto" ? value : undefined;
        if (key === "autoSpoilerUploadsScope") return ["all", "servers", "nsfw"].includes(value) ? value : undefined;
        if (key === "textMacrosCustom") return typeof value === "string" ? value.slice(0, 4000) : undefined;
        if (key === "charCounterThreshold") return [0, 100, 500, 1500].includes(Number(value)) ? Number(value) : undefined;
        if (key === "amoledPresetPalette") return ["amoled", "catppuccin", "dracula", "nord", "midnight", "rosepine"].includes(value) ? value : undefined;
        if (key === "amoledPresetAccent") return ["blurple", "emerald", "crimson", "mono", "custom"].includes(value) ? value : undefined;
        if (key === "amoledPresetCustomHex" || key === "customWallpaperTintHex") { const s = typeof value === "string" ? value.trim() : ""; return /^#?[0-9a-fA-F]{6}$/.test(s) ? (s[0] === "#" ? s : "#" + s).toUpperCase() : undefined; }
        if (key === "amoledPresetElevation") return ["flat", "subtle", "elevated"].includes(value) ? value : undefined;
        if (key === "amoledPresetStatusStyle") return ["standard", "pastel", "accent"].includes(value) ? value : undefined;
        if (key === "messageHighlightStyle") return ["bar", "row"].includes(value) ? value : undefined;
        if (key === "backgroundMediaVideoMode") return value === "pip" || value === "audio" ? value : undefined;
        if (key === "customRPCElapsedOffsetHours") { const h = Math.floor(Number(value)); return Number.isFinite(h) && h >= 0 && h <= 999 ? h : undefined; }
        if (key === "customRPCElapsedOffsetMins") { const m = Math.floor(Number(value)); return Number.isFinite(m) && m >= 0 && m <= 59 ? m : undefined; }
        if (key === "customRPCCondMode") return ["always", "schedule", "status"].includes(value) ? value : undefined;
        if (key === "customRPCCondStartHour" || key === "customRPCCondEndHour") { const h = Math.floor(Number(value)); return Number.isFinite(h) && h >= 0 && h <= 23 ? h : undefined; }
        if (key === "customRPCCondStatusMask") return typeof value === "string" ? value.split(",").map(s => s.trim()).filter(s => ["online", "idle", "dnd", "invisible"].includes(s)).slice(0, 4).join(",") : undefined;
        if (key === "forceNotifyScope") return value === "dms_mentions" || value === "all_unmuted" ? value : undefined;
        if (key === "forceNotifyDisabledDevices") return typeof value === "string" ? value.slice(0, 4000) : undefined;
        if (key === "aiReplyProvider") return ["nano", "local", "gemini", "groq", "openai", "deepseek", "custom"].includes(value) ? value : undefined;
        if (key === "aiReplyModel") return typeof value === "string" ? value.trim().slice(0, 80) : undefined;
        if (key === "aiReplyApiKey") return typeof value === "string" ? value.trim().slice(0, 256) : undefined;
        if (key === "aiReplyApiKeyMap") return typeof value === "string" ? value.slice(0, 2000) : undefined;
        if (key === "aiReplyModelMap") return typeof value === "string" ? value.slice(0, 1500) : undefined;
        if (key === "aiReplyStyleProfile") return typeof value === "string" ? value.slice(0, 4000) : undefined;
        if (key === "aiReplyLang") return typeof value === "string" ? value.trim().slice(0, 16) : undefined;
        if (key === "aiReplyMuteChannels") return typeof value === "string" ? value.split(",").map(s => s.trim()).filter(s => /^\d{15,21}$/.test(s)).slice(0, 100).join(",") : undefined;
        if (key === "aiReplyEndpoint") return typeof value === "string" ? value.trim().slice(0, 512) : undefined;
        if (key === "aiReplyLocalUrl") return typeof value === "string" ? value.trim().slice(0, 256) : undefined;
        if (key === "aiReplyTone") return ["natural", "casual", "funny", "formal", "concise", "hype", "supportive"].includes(value) ? value : undefined;
        if (key === "aiReplyScope") return ["dms", "all"].includes(value) ? value : undefined;
        if (key === "aiReplyTemp") return ["precise", "balanced", "creative"].includes(value) ? value : undefined;
        if (key === "aiReplyMaxTokens") { const t = Math.floor(Number(value)); return [120, 240, 400].includes(t) ? t : undefined; }
        if (key === "quickRepliesAction") return ["draft", "send", "ask"].includes(value) ? value : undefined;
        if (key === "aiReplyContextCount") { const n = Math.floor(Number(value)); return Number.isFinite(n) && n >= 2 && n <= 20 ? n : undefined; }
        if (key === "aiReplySystemPrompt") return typeof value === "string" ? value.slice(0, 1000) : undefined;
        if (key === "badgesPinnedGame") return value === "" || typeof value === "string" && /^\d{17,20}$/.test(value) ? value : undefined;
        if (key === "badgesExcludedGames") return typeof value === "string" ? value.split(",").map(s => s.trim()).filter(s => /^\d{15,21}$/.test(s)).slice(0, 200).join(",") : undefined;
        if (key === "quietHoursStart" || key === "quietHoursEnd") { const h = Math.floor(Number(value)); return Number.isFinite(h) && h >= 0 && h <= 23 ? h : undefined; }
        if (key === "quietHoursMode") return value === "both" || value === "sound" ? value : undefined;
        if (key === "voiceVolumeBoostMax") return [300, 400, 500].includes(Number(value)) ? Number(value) : undefined;
        if (key === "voiceVolumeBoostDefault") return [100, 150, 200].includes(Number(value)) ? Number(value) : undefined;
        if (key === "voiceSpeedDefault") return ["1.0", "1.25", "1.5", "2.0"].includes(String(value)) ? String(value) : undefined;
        if (key === "voiceChangerPreset") return ["off", "deep", "chipmunk", "robot", "radio", "studio"].includes(String(value)) ? String(value) : undefined;
        if (key === "undoSendDelaySec") return [3, 5, 10].includes(Number(value)) ? Number(value) : undefined;
        if (key === "bettercordLockTimeoutSec") return [0, 30, 60, 300].includes(Number(value)) ? Number(value) : undefined;
        if (key === "questsPriority") return ["expiring", "fastest", "rewards"].includes(value) ? value : undefined;
        if (key === "questsEnrollScope") return value === "eligible" || value === "all" ? value : undefined;
        if (key === "questsHumanPacing") return ["cautious", "balanced", "brisk"].includes(value) ? value : undefined;
        if (key === "questsSkippedIds") return typeof value === "string" ? value.split(",").map(s => s.trim()).filter(s => /^\d{15,21}$/.test(s)).slice(0, 100).join(",") : undefined;
        if (key === "questsHumanBreakPreset") return ["short", "medium", "long", "custom"].includes(value) ? value : undefined;
        if (key === "questsHumanBreakEvery") return ["frequent", "normal", "rare"].includes(value) ? value : undefined;
        if (key === "questsHumanBreakMinSec") { const s = Math.floor(Number(value)); return Number.isFinite(s) && s >= 5 && s <= 1800 ? s : undefined; }
        if (key === "questsHumanBreakMaxSec") { const s = Math.floor(Number(value)); return Number.isFinite(s) && s >= 10 && s <= 3600 ? s : undefined; }
        if (key === "linkShortenerProvider") return ["tinyurl", "isgd", "vgd"].includes(value) ? value : undefined;
        if (key === "betterMessageMenuPinCount" || key === "betterChannelMenuPinCount" || key === "betterServerMenuPinCount") { const n = Math.floor(Number(value)); return [0, 2, 3].includes(n) ? n : undefined; }
        if (key === "dynamicPillStyle") return ["compact", "detailed"].includes(value) ? value : undefined;
        if (key === "dynamicPillTap") return ["hub", "copy", "controls"].includes(value) ? value : undefined;
        if (key === "autoRetryMax") { const n = Number(value); return [1, 3, 5].includes(n) ? n : undefined; }
        if (key === "autoRetryDelaySec") { const n = Number(value); return [2, 5, 10].includes(n) ? n : undefined; }
        if (key === "sendGuardsMode") return ["warn", "block"].includes(value) ? value : undefined;
        if (key === "readMoreCollapseLimit") { const n = Number(value); return [350, 650, 1200].includes(n) ? n : undefined; }
        if (key === "readMoreCollapseLines") { const n = Number(value); return [8, 14, 25].includes(n) ? n : undefined; }
        if (key === "readMoreCollapseStyle") return ["snippet", "oneline"].includes(value) ? value : undefined;
        if (key === "betterSessionsLabels") return typeof value === "string" ? value.slice(0, 1000) : undefined;
        if (key === "betterPollsFormat") return ["full", "votes", "leader"].includes(value) ? value : undefined;
        if (key === "betterPollsMinVotes") { const n = Number(value); return [1, 5, 10].includes(n) ? n : undefined; }
        if (key === "typingSpooferMinutes") { const n = Number(value); return [1, 5, 15].includes(n) ? n : undefined; }
        if (key === "autoReactEmoji") return typeof value === "string" && value.length > 0 && value.length <= 16 ? value : undefined;
        if (key === "autoReactChannels") return typeof value === "string" ? value.slice(0, 1000) : undefined;
        if (key === "autoReactCooldownSec") { const n = Number(value); return [4, 6, 10].includes(n) ? n : undefined; }
        if (key === "gestureOther") return ["reply", "quote", "bookmark", "copy", "translate", "copyLink"].includes(value) ? value : undefined;
        if (key === "voiceSleepTimerMinutes") return [15, 30, 45, 60, 90, 120].includes(Number(value)) ? Number(value) : undefined;
        if (key === "favoriteChannelsList") return typeof value === "string" ? value.split(",").map(s => s.trim()).filter(s => /^\d{15,21}$/.test(s)).slice(0, 50).join(",") : undefined;
        if (key === "wordFilterWords") return typeof value === "string" ? value.slice(0, 2000) : undefined;
        if (key === "wordFilterMode") return value === "hide" || value === "spoiler" ? value : undefined;
        if (key === "quickRepliesList") return typeof value === "string" ? value.slice(0, 4000) : undefined;
        if (key === "smoothAnimationsScale") return value === "0" || value === "0.25" || value === "0.5" || value === "0.75" || value === "1" || value === "1.25" || value === "1.5" ? value : undefined;
        if (key === "smoothAnimationsFeel") return value === "spring" || value === "crisp" ? value : undefined;
        if (key === "betterProfileLayout") return value === "classic" || value === "compact" || value === "showcase" ? value : undefined;
        if (key === "chatExportFormat") return value === "txt" || value === "html" ? value : undefined;
        if (key === "chatExportScope") return value === "cached" || value === "full" || value === "range" ? value : undefined;
        if (key === "chatExportFrom" || key === "chatExportTo") return typeof value === "string" ? value.trim().slice(0, 16) : undefined;
        if (key === "timestampBuilderStyle") return ["t", "T", "d", "D", "f", "F", "R"].includes(value) ? value : undefined;
        if (key === "localNicknamesMap" || key === "userTimezonesMap" || key === "messageRemindersList" || key === "customWallpaperChannels" || key === "customWallpaperGuilds") return typeof value === "string" ? value.slice(0, 12000) : undefined;
        if (key === "customWallpaperUri") return typeof value === "string" ? value.slice(0, 1024) : undefined;
        if (key === "customWallpaperScope") return value === "chat" || value === "all" ? value : undefined;
        if (key === "customWallpaperScale") return ["cover", "contain", "stretch", "center"].includes(value) ? value : undefined;
        if (key === "customWallpaperPos") return ["center", "top", "bottom", "left", "right"].includes(value) ? value : undefined;
        if (key === "customWallpaperBlur") { const n = Math.floor(Number(value)); return Number.isFinite(n) && n >= 0 && n <= 24 ? n : undefined; }
        if (key === "customWallpaperBrightness") { const n = Math.floor(Number(value)); return Number.isFinite(n) && n >= 10 && n <= 100 ? n : undefined; }
        if (key === "customWallpaperTint") return ["none", "blurple", "midnight", "emerald", "crimson", "rose", "custom"].includes(value) ? value : undefined;
        if (key === "customPresets") return typeof value === "string" ? value.slice(0, 8000) : undefined;
        if (key === "platformSpoofCustomJson") return typeof value === "string" ? value.slice(0, 2000) : undefined;
        return typeof value === "number" && !Number.isFinite(value) ? undefined : value;
    }
    const REDACTED_SETTING_KEYS = new Set(["aiReplyApiKey", "aiReplyApiKeyMap", "aiReplyStyleProfile", "forceNotifyDisabledDevices"]);
    function setSetting(key, value) {
        ensureFiles();
        if (settings.debugLog || debugLog.early) dlog("I", "settings", key + " = " + (REDACTED_SETTING_KEYS.has(key) ? "[redacted]" : dlogText(value)));
        // The settings language isn't a feature: it's always there.
        if (key === "language") {
            if (!isLanguage(value)) return false;
            if (settings.language === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.language = value; dirty.add(key); save(); loadLanguage(uiLanguage()); languageChanged(); return true;
        }
        // Which features the Features list hides. Like the language, it's about Bettercord's own list, not a feature.
        if (key === "hiddenFeatures" || key === "pinnedFeatures" || key === "recentFeatures") {
            const clean = hiddenFeaturesText(value);
            if (clean === undefined) return false;
            if (settings[key] === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings[key] = clean; dirty.add(key); save(); notify(key); return true;
        }
        // Troubleshooting (About): Debug logging, crash screen, and master pause belong to Bettercord itself, not to a feature.
        if (key === "debugLog" || key === "crashScreen" || key === "masterPause" || key === "privacyShield" || key.startsWith("report")) {
            if (key === "privacyShield" && typeof debugLog !== "undefined") debugLog.privacyShield = !!value;
            if (typeof value !== "boolean") return false;
            if (settings[key] === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings[key] = value; dirty.add(key); save(); notify(key);
            if (key === "masterPause") {
                notify("*");
                if (features.customThemes || features.amoledPreset || features.materialYou) customThemesApply();
                if (features.customAddons) customAddonsSyncLifecycle();
            } else if (key === "debugLog") { if (value) debugLogStart(); else debugLogStop(); }
            else if (key === "crashScreen") diagCall(value ? "screen:on" : "screen:off").catch(() => {});
            return true;
        }
        if (!owns(settings, key) || !features[featureFor(key)]) return false;
        // Remove anything: which buttons you removed, as a comma-separated list of spots.
        if (key === "hideAnythingSpots") {
            const clean = hideSpotsText(value);
            if (clean === undefined) return false;
            if (settings.hideAnythingSpots === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.hideAnythingSpots = clean; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "readAllMode") {
            if (!READ_ALL_MODES.includes(value)) return false;
            if (settings.readAllMode === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.readAllMode = value; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "gestureOwn") {
            if (!GESTURE_OWN_MODES.includes(value)) return false;
            if (settings.gestureOwn === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.gestureOwn = value; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "translateTarget" || key === "translateMode" || key === "translateLanguage" || key === "translateAsk") {
            if (!(key === "translateMode" ? TRANSLATE_MODES : key === "translateLanguage" ? TRANSLATE_LANGUAGES : key === "translateAsk" ? TRANSLATE_ASKS : TRANSLATE_TARGETS).includes(value)) return false;
            if (settings[key] === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings[key] = value; dirty.add(key); save(); notify(key); translateChanged(); return true;
        }
        if (key === "systemFontSource" || key === "systemEmojiSource") {
            if (!FONT_SOURCES.includes(value)) return false;
            if (settings[key] === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings[key] = value; dirty.add(key); save(); notify(key);
            // Like the main switch, a new source applies from the next start: ask to reopen when it differs from what's drawn.
            const font = key === "systemFontSource";
            if (features[font ? "systemFont" : "systemEmoji"] && settings[font ? "systemFont" : "systemEmoji"] && !backup.restoring &&
                status.storage !== "loading" && status.storage !== "waiting" && value !== (font ? fontSourceInUse : emojiSourceInUse)) later(() => askRestart(font ? "font" : "emoji"), 0);
            return true;
        }
        if (key === "voiceOptionsOutput") {
            if (!VOICE_OUTPUTS.includes(value)) return false;
            if (settings.voiceOptionsOutput === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.voiceOptionsOutput = value; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "voiceOptionsExitSound") {
            if (!(value === "" || typeof value === "string" && VOICE_SOUND_ID.test(value))) return false;
            if (settings.voiceOptionsExitSound === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.voiceOptionsExitSound = value; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "listenAlongOffset") {
            if (typeof value !== "number" || !Number.isFinite(value)) return false;
            const level = listenAlongOffsetValue(value);
            if (settings[key] === level && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings[key] = level; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "voiceOptionsVolumeLevel" || key === "voiceOptionsSoundVolume") {
            if (typeof value !== "number" || !Number.isFinite(value)) return false;
            const level = brightness(value);
            if (settings[key] === level && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings[key] = level; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "tenorGifsSource") {
            if (!TENOR_SOURCES.includes(value)) return false;
            if (settings.tenorGifsSource === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.tenorGifsSource = value; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "fixEmbedsOptions") {
            const clean = fixOptionsClean(value);
            if (clean === undefined) return false;
            if (settings.fixEmbedsOptions === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.fixEmbedsOptions = clean; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "translateSkip") {
            const clean = translateSkipText(value);
            if (clean === undefined) return false;
            if (settings.translateSkip === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.translateSkip = clean; dirty.add(key); save(); notify(key); translateChanged(); return true;
        }
        if (key === "guildLurkIds") {
            const clean = guildLurkText(value);
            if (clean === undefined) return false;
            if (settings.guildLurkIds === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.guildLurkIds = clean; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "fixEmbedsSites") {
            const clean = fixSitesText(value);
            if (clean === undefined) return false;
            if (settings.fixEmbedsSites === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.fixEmbedsSites = clean; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "materialYouColor" || key === "materialYouTint") {
            if (key === "materialYouColor" ? !myIsColor(value) : !MY_TINTS.includes(value)) return false;
            const clean = key === "materialYouColor" ? value.toLowerCase() : value;
            if (settings[key] === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            // notify(key) already wakes everything listening to materialYou (featureFor), so the page draws once.
            settings[key] = clean; dirty.add(key); save(); notify(key);
            if (clean === "wallpaper" && enabled("materialYou")) myReadSystem();
            customThemesApply(); return true;
        }
        if (key === "noDeleteLimit") {
            const limit = deleteLimit(value);
            // Leaving the box without changing it no longer rewrites your settings.
            if (limit === settings.noDeleteLimit && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.noDeleteLimit = limit; dirty.add(key); trimDeleted(); save(); notify(key); return true;
        }
        if (key === "customIdleMinutes") {
            const mins = customIdleValue(value);
            if (mins === settings.customIdleMinutes && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.customIdleMinutes = mins; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "platformSpoofDevice") {
            if (!SPOOF_DEVICES.includes(value)) return false;
            if (settings.platformSpoofDevice === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.platformSpoofDevice = value; dirty.add(key); save(); notify(key);
            if (features.platformSpoof && !backup.restoring && status.storage !== "loading" && status.storage !== "waiting") {
                later(platformSpoofSyncRest, 0);
                later(platformSpoofAsk, 0);
            }
            return true;
        }
        // Keep media playing's skip length is a number: without its own branch it fell through to the switches below and
        // was saved as true, so no pill showed as chosen and a restart went back to 10 s (#145).
        if (key === "backgroundMediaSkip") {
            if (![5, 10, 15, 30].includes(value)) return false;
            if (settings.backgroundMediaSkip === value && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.backgroundMediaSkip = value; dirty.add(key); save(); notify(key); return true;
        }
        if (key === "badgesCycleMinutes") {
            const mins = badgeCycleMinutes(value);
            if (mins === settings.badgesCycleMinutes && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.badgesCycleMinutes = mins; dirty.add(key); save();
            if (features.badges) badgesSettingChanged(key, mins);
            notify(key); return true;
        }
        if (key === "badgesGamesAtOnce") {
            const n = badgeAtOnce(value);
            if (n === settings.badgesGamesAtOnce && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.badgesGamesAtOnce = n; dirty.add(key); save();
            if (features.badges) badgesSettingChanged(key, n);
            notify(key); return true;
        }
        if (key === "messageHighlightThickness") {
            const mult = Number(value);
            if (!HIGHLIGHT_THICKNESSES.includes(mult)) return false;
            if (settings.messageHighlightThickness === mult && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.messageHighlightThickness = mult; dirty.add(key); save(); notify(key); later(() => { messageHighlightRedraw(); refreshOpenChats(); }, 0); return true;
        }
        if (key === "messageHighlightBrightness" || key === "noDeleteBrightness") {
            if (typeof value !== "number" || !Number.isFinite(value)) return false;
            const level = brightness(value);
            if (settings[key] === level && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings[key] = level; dirty.add(key); save(); notify(key); later(() => { if (key === "noDeleteBrightness") deletedRedraw(); else messageHighlightRedraw(); refreshOpenChats(); }, 0); return true;
        }
        if (key === "noDeleteColor") {
            if (!isHighlightColor(value)) return false;
            const clean = normalizeHighlightColor(value);
            if (settings.noDeleteColor === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings.noDeleteColor = clean; dirty.add(key); save(); notify(key); later(() => { deletedRedraw(); refreshOpenChats(); }, 0); return true;
        }
        if (key === "messageHighlightPingColor") {
            if (!isHighlightColor(value)) return false;
            const clean = normalizeHighlightColor(value);
            if (settings[key] === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings[key] = clean; dirty.add(key); save(); notify(key); later(() => { messageHighlightRedraw(); refreshOpenChats(); }, 0); return true;
        }
        if (key === "callConfirmMode" || key === "friendConfirmMode" || key === "textTransformsAuto" ||
            key === "unlockStreamQualityPreset" || key === "unlockStreamQualityFps" || key === "confirmReactionsMode" || key === "pinDMsList" || key === "keywordAlertsWords" || key === "reverseImageEngine" ||
            key === "customRPCType" || key === "customRPCName" || key === "customRPCDetails" || key === "customRPCState" ||
            key === "customRPCTimerMode" || key === "customRPCCountdownMins" || key === "customRPCElapsedOffsetHours" || key === "customRPCElapsedOffsetMins" || key === "customRPCLargeImg" || key === "customRPCLargeText" ||
            key === "customRPCSmallImg" || key === "customRPCSmallText" || key === "customRPCBtn1Label" || key === "customRPCBtn1Url" ||
            key === "customRPCBtn2Label" || key === "customRPCBtn2Url" || key === "customRPCPartyCur" || key === "customRPCPartyMax" ||
            key === "customRPCStreamUrl" || key === "customRPCAppId" || key === "customRPCProfiles" ||
            key === "customRPCCondMode" || key === "customRPCCondStartHour" || key === "customRPCCondEndHour" || key === "customRPCCondStatusMask" ||
            key === "inAppBrandingName" || key === "inAppBrandingSub" || key === "inAppBrandingComposer" ||
            key === "statusPresetsList" || key === "translateOutgoingLang" || key === "translateOutgoingMode" ||
            key === "autoSpoilerUploadsScope" || key === "textMacrosCustom" ||
            key === "charCounterThreshold" || key === "amoledPresetPalette" || key === "amoledPresetAccent" || key === "amoledPresetCustomHex" || key === "amoledPresetElevation" || key === "amoledPresetStatusStyle" || key === "messageHighlightStyle" || key === "badgesPinnedGame" || key === "badgesExcludedGames" ||
            key === "backgroundMediaVideoMode" ||
            key === "forceNotifyScope" || key === "forceNotifyDisabledDevices" ||
            key === "aiReplyProvider" || key === "aiReplyModel" || key === "aiReplyApiKey" || key === "aiReplyApiKeyMap" || key === "aiReplyModelMap" || key === "aiReplyEndpoint" || key === "aiReplyLocalUrl" || key === "aiReplyTone" || key === "aiReplyScope" || key === "aiReplyContextCount" || key === "aiReplySystemPrompt" || key === "aiReplyTemp" || key === "aiReplyMaxTokens" || key === "aiReplyStyleProfile" || key === "aiReplyLang" || key === "aiReplyMuteChannels" ||
            key === "quietHoursStart" || key === "quietHoursEnd" || key === "quietHoursMode" ||
            key === "voiceVolumeBoostMax" || key === "voiceVolumeBoostDefault" || key === "voiceSpeedDefault" || key === "voiceChangerPreset" || key === "undoSendDelaySec" || key === "bettercordLockTimeoutSec" || key === "questsPriority" || key === "questsEnrollScope" || key === "questsHumanPacing" || key === "questsSkippedIds" ||
            key === "questsHumanBreakPreset" || key === "questsHumanBreakMinSec" || key === "questsHumanBreakMaxSec" || key === "questsHumanBreakEvery" || key === "linkShortenerProvider" ||
            key === "betterMessageMenuPinCount" || key === "betterChannelMenuPinCount" || key === "betterServerMenuPinCount" ||
            key === "dynamicPillStyle" || key === "dynamicPillTap" || key === "autoRetryMax" || key === "autoRetryDelaySec" ||
            key === "sendGuardsMode" || key === "readMoreCollapseLimit" || key === "readMoreCollapseLines" || key === "readMoreCollapseStyle" ||
            key === "betterSessionsLabels" || key === "betterPollsFormat" || key === "betterPollsMinVotes" ||
            key === "typingSpooferMinutes" || key === "autoReactEmoji" || key === "autoReactChannels" || key === "autoReactCooldownSec" ||
            key === "gestureOther" || key === "voiceSleepTimerMinutes" || key === "favoriteChannelsList" ||
            key === "wordFilterWords" || key === "wordFilterMode" || key === "quickRepliesList" || key === "quickRepliesAction" ||
            key === "smoothAnimationsScale" || key === "smoothAnimationsFeel" || key === "betterProfileLayout" || key === "chatExportFormat" || key === "chatExportScope" || key === "chatExportFrom" || key === "chatExportTo" || key === "timestampBuilderStyle" ||
            key === "localNicknamesMap" || key === "userTimezonesMap" || key === "messageRemindersList" ||
            key === "customWallpaperUri" || key === "customWallpaperScope" || key === "customWallpaperScale" ||
            key === "customWallpaperPos" || key === "customWallpaperBlur" || key === "customWallpaperBrightness" ||
            key === "customWallpaperTint" || key === "customWallpaperTintHex" || key === "customWallpaperChannels" || key === "customWallpaperGuilds" || key === "platformSpoofCustomJson" || key === "customPresets") {
            const clean = acceptedSetting(key, value);
            if (clean === undefined) return false;
            if (settings[key] === clean && status.storage !== "loading" && status.storage !== "waiting") return true;
            settings[key] = clean; dirty.add(key); save(); notify(key);
            if (key === "pinDMsList") pinDMsChanged();
            if (key === "keywordAlertsWords" || key === "wordFilterWords" || key === "wordFilterMode" || key === "localNicknamesMap" || key === "userTimezonesMap") refreshOpenChats();
            if (key === "smoothAnimationsScale") later(smoothAnimSync, 0);
            if (key === "amoledPresetPalette" || key === "amoledPresetAccent" || key === "amoledPresetCustomHex" || key === "amoledPresetElevation" || key === "amoledPresetStatusStyle" || key === "customWallpaperTintHex") { if (features.amoledPreset || features.customWallpaper) customThemesApply(); }
            if (key === "badgesExcludedGames" && features.badges) badgesSettingChanged(key, clean);
            if (key === "messageHighlightStyle") later(messageHighlightRedraw, 0);
            if (key === "quickRepliesAction") {
                settings.quickRepliesSend = clean === "send";
                dirty.add("quickRepliesSend");
                notify("quickRepliesSend");
            }
            if (key === "aiReplyProvider" && status.storage !== "loading" && status.storage !== "waiting") {
                aiReplyState.pingMs = 0;
                aiReplyState.lastError = "";
                const modMap = safeJsonParse(settings.aiReplyModelMap || "{}", {}) || {};
                const savedProvModel = typeof modMap[clean] === "string" ? modMap[clean].trim() : "";
                const nextModel = savedProvModel || "";
                if (settings.aiReplyModel !== nextModel) {
                    settings.aiReplyModel = nextModel;
                    dirty.add("aiReplyModel");
                    save();
                    notify("aiReplyModel");
                }
            }
            if (key === "aiReplyModel" && status.storage !== "loading" && status.storage !== "waiting" && clean && clean !== "Gemini Nano (On-Device)") {
                const prov = settings.aiReplyProvider || "nano";
                if (prov !== "nano") {
                    const modMap = Object.assign({}, safeJsonParse(settings.aiReplyModelMap || "{}", {}) || {}, {[prov]:clean});
                    settings.aiReplyModelMap = JSON.stringify(modMap).slice(0, 1500);
                    dirty.add("aiReplyModelMap");
                    save();
                }
            }
            if (featureFor(key) === "forceMobileNotifications" && features.forceMobileNotifications) forceNotifySync();
            if (featureFor(key) === "customWallpaper" && features.customWallpaper) customThemesApply();
            if (key === "badgesPinnedGame" && features.badges) badgesSettingChanged(key, clean);
            if (features.customRPC && featureFor(key) === "customRPC") customRPCQueue(key === "customRPCLargeImg" || key === "customRPCSmallImg" ? 300 : 0);
            if (features.platformSpoof && key === "platformSpoofCustomJson") later(platformSpoofSyncRest, 0);
            return true;
        }
        if (settings[key] === !!value && status.storage !== "loading" && status.storage !== "waiting") return true;
        value = !!value;
        if (key === "reviewDB" && !value) { reviewAuthAttempt++; reviewCache.clear(); }
        if (key === "voice" && !value) activeJobs.forEach(job => {
            job.cancelled = true;
            nativeVoice("cancel", job.id).catch(() => {});
        });
        // Switching NoDelete off hides kept messages but must not erase the saved archive:
        // it used to write an empty file, so turning it back on lost every saved message.
        if (key === "noDelete" && !value) { clearDeleted(true, settings.noDeleteSave); archiveRestored = false; }
        if (key === "hiddenChannels") {hiddenViews.clear();}
        if ((key === "hiddenChannels" || featureFor(key) === "cleanChannels") && channelStore && typeof channelStore.emitChange === "function")
            try { channelStore.emitChange(); } catch (_) { void _; }
        if (key === "gestures" && !value && features.gestures) gestureCancel();
        if (key === "splitMessages" && !value && features.splitMessages) split.generation++;
        if ((key === "noDeleteEdits" || key === "noDelete") && !value && edits.size) { edits.clear(); persistDeleted(); }
        settings[key] = value;
        if (value && !starter.done && owns(FEATURE_ICONS, key)) starter.done = true;
        if (key === "noDeleteSave") { if (value) restoreDeleted(); else archiveRestored = false; persistDeleted(); }
        if (key === "noDelete" && value) restoreDeleted();
        dirty.add(key);
        if (key === "picker" && !value) {
            clearSizes();
        }
        if (features.quests && featureFor(key) === "quests") questsSettingChanged(key, value);
        if (features.badges && featureFor(key) === "badges") badgesSettingChanged(key, value);
        if (key === "platformSpoof" && features.platformSpoof && !backup.restoring && status.storage !== "loading" && status.storage !== "waiting") {
            later(platformSpoofSyncRest, 0);
            later(platformSpoofAsk, 0);
        }
        if (key === "systemFont" && features.systemFont && !backup.restoring && status.storage !== "loading" && status.storage !== "waiting" && value !== fontInUse) later(() => askRestart("font"), 0);
        if (key === "systemEmoji" && features.systemEmoji && !backup.restoring && status.storage !== "loading" && status.storage !== "waiting" && value !== emojiInUse) later(() => askRestart("emoji"), 0);
        save();
        notify(key);
        if (features.translate && key === "translate" && value) translateRestore();
        if (features.translate && featureFor(key) === "translate") later(translateChanged, 0);
        if (features.userNotif && key === "userNotifPush" && value && status.storage !== "loading" && status.storage !== "waiting") later(() => userNotifRequestPermissions(false), 0);
        if (features.userNotif && featureFor(key) === "userNotif") userNotifSync();
        if (features.removedAlerts && key === "removedAlertsPush" && value && status.storage !== "loading" && status.storage !== "waiting") later(() => userNotifRequestPermissions(false), 0);
        if (features.removedAlerts && key === "removedAlerts" && value && status.storage !== "loading" && status.storage !== "waiting") removedTurnedOn();
        if (features.removedAlerts && featureFor(key) === "removedAlerts") removedSync();
        if (features.accountSwitcher && featureFor(key) === "accountSwitcher") accountSwitcherSync();
        if (features.customRPC && featureFor(key) === "customRPC") {
            if (key === "customRPC" && value) customRPCState.startedAt = Date.now();
            customRPCQueue(0);
        }
        if (features.keepScreenAwake && featureFor(key) === "keepScreenAwake") keepScreenAwakeSync();
        if (key === "masterPause" && value) { try { typingSpooferStop(); } catch (_) { void _; } }
        if (features.typingSpoofer && key === "typingSpoofer" && !value) { try { typingSpooferStop(); } catch (_) { void _; } }
        if (features.autoReact && featureFor(key) === "autoReact") { try { autoReactSync(); } catch (_) { void _; } }
        if (features.voiceLogger && key === "voiceLogger" && value) {
            const selStore = inspectedExport(5147, "default");
            const curCh = selStore && typeof selStore.getVoiceChannelId === "function" ? selStore.getVoiceChannelId() : null;
            voiceLoggerSeed(curCh || null);
        }
        if (features.customThemes && key === "customThemes") { if (value) customThemesRestore(); customThemesApply(); if (features.iconPacks) iconPacksApply(); }
        if (features.customThemes && key === "customThemesBackground") customThemesApply();
        if (features.amoledPreset && key === "amoledPreset") { customThemesApply(); if (features.iconPacks) iconPacksApply(); }
        if (features.customWallpaper && key === "customWallpaper") customThemesApply();
        if (features.persistentDrafts && key === "persistentDrafts" && value) persistentDraftsLoad();
        if (features.nitroThemes && key === "nitroThemes") { if (!value) nitroThemeTurnedOff(); nitroThemeRecheck(); }
        if (features.accountSwitcher && key === "accountSwitcherShare") nitroThemeShareChanged(value);
        if (features.accountSwitcher && (key === "accountSwitcherNotify" || key === "accountSwitcher")) later(accountSwitcherPushResync, 0);
        if (features.materialYou && key === "materialYou") { if (value) myStart(); customThemesApply(); if (features.iconPacks) iconPacksApply(); }
        if (features.iconPacks && key === "iconPacks") { if (value) iconPacksRestore(); iconPacksApply(); }
        if (features.iconPacks && key === "iconPacksTheme") iconPacksApply();
        if (features.messageHighlight && key === "messageHighlight") later(messageHighlightRedraw, 0);
        if (features.hideBlocked && featureFor(key) === "hideBlocked") hideBlockedChanged();
        if (features.staffTag && featureFor(key) === "staffTag") later(staffTagChanged, 0);
        if (features.bulkDelete && key === "bulkDelete" && !value) bulkDeleteCancel();
        if (features.bulkDelete && (key === "bulkDeleteIncludeCached" || key === "noDelete") && bulkDelete.active) { bulkDeletePruneKept(); bulkDeleteRedrawAll(); }
        if (features.experiments && key === "experiments") { if (value) experimentsEnable(); else if (experiments.unlocked && !backup.restoring) later(experimentsAskReopen, 0); }
        if (features.quests || features.badges || features.userNotif || features.removedAlerts) backgroundSync();
        if (CHAT_REFRESH_FEATURES.has(featureFor(key))) later(refreshOpenChats, 0);
        if (featureFor(key) === "pinDMs") later(pinDMsChanged, 0);
        if (featureFor(key) === "performanceBoost") later(performanceSync, 0);
        if (featureFor(key) === "smoothAnimations") later(smoothAnimSync, 0);
        if (key === "quickRepliesSend") { settings.quickRepliesAction = value ? "send" : "draft"; dirty.add("quickRepliesAction"); notify("quickRepliesAction"); }
        if (features.customAddons && key === "customAddons") customAddonsSyncLifecycle();
        if (features.achievements && key === "achievements" && value) later(() => achievementsEvaluate(), 0);
        if (typeof value === "boolean" && features[key] && key === featureFor(key) && !backup.restoring && status.storage !== "loading" && status.storage !== "waiting") {
            const rec = (settings.recentFeatures ? settings.recentFeatures.split(",") : []).filter(k => k && k !== key && features[k]);
            rec.unshift(key);
            settings.recentFeatures = rec.slice(0, 10).join(",");
            dirty.add("recentFeatures");
            save();
        }
        if (RELOAD_REQUIRED_KEYS.has(featureFor(key)) && !backup.restoring && status.storage !== "loading" && status.storage !== "waiting") {
            pendingReload.needed = true;
            pendingReload.reasons.add(featureFor(key));
            notify("reload");
            if (key !== "systemFont" && key !== "systemEmoji" && key !== "experiments" && key !== "platformSpoof") later(() => askReloadGeneral(key), 0);
        }
        return true;
    }
    function ensureFiles() {
        if (files) return true;
        try {
            const nf = inspectedExport(1149, "default");
            if (nf && typeof nf.readFile === "function" && typeof nf.writeFile === "function") { initFiles(nf); return true; }
        } catch (_) { void _; }
        return false;
    }
    const bootStartedAt = Date.now();
    let jsCrashHooked = false;
    function hookStartupJsCrash() {
        if (jsCrashHooked) return;
        jsCrashHooked = true;
        try {
            const eu = global.ErrorUtils;
            if (eu && typeof eu.getGlobalHandler === "function" && typeof eu.setGlobalHandler === "function") {
                const prev = eu.getGlobalHandler();
                eu.setGlobalHandler((err, isFatal) => {
                    if (isFatal && Date.now() - bootStartedAt < 20000) {
                        try {
                            const st = err && err.stack ? String(err.stack).split("\n").slice(0, 6).join(" | ") : "";
                            const summary = String((err && err.message) || err) + (st ? " | " + st : "");
                            saveLastBoundary(summary.slice(0, 1200));
                            dlog("E", "boot.fatal", summary);
                        } catch (_) { void _; }
                        try { diagCall("safemode:bootcrash").catch(() => {}); } catch (_) { void _; }
                    }
                    if (typeof prev === "function") prev(err, isFatal);
                });
            }
        } catch (_) { void _; }
        try { later(installLazyBoundaryLogger, 2500, false); } catch (_) { void _; }
    }
    let lazyBoundaryInstalled = false, inBoundaryLog = false;
    function installLazyBoundaryLogger() {
        if (lazyBoundaryInstalled) return;
        lazyBoundaryInstalled = true;
        try {
            const origErr = console && typeof console.error === "function" ? console.error : null;
            if (!origErr) return;
            console.error = function () {
                if (inBoundaryLog) return origErr.apply(this, arguments);
                inBoundaryLog = true;
                try {
                    const parts = [];
                    let interesting = false;
                    const limit = Math.min(arguments.length, 6);
                    for (let i = 0; i < limit; i++) {
                        const a = arguments[i];
                        if (a && typeof a === "object" && (a.stack || a instanceof Error)) {
                            interesting = true;
                            const msg = String(a.message || a);
                            const st = a.stack ? String(a.stack).split("\n").slice(0, 12).join(" | ") : "";
                            parts.push(msg + (st ? " | " + st : ""));
                        } else if (typeof a === "string" && a.length) {
                            if (/undefined is not a function|The above error occurred|ErrorBoundary|component stack|TypeError:|ReferenceError:|RangeError:|React/i.test(a)) {
                                interesting = true;
                            }
                            parts.push(a.slice(0, 400));
                        }
                    }
                    if (interesting && parts.length) {
                        const out = parts.join(" || ").slice(0, 1200);
                        saveLastBoundary(out);
                        dlog("E", "react.boundary", out);
                        later(() => { try { debugLogFlush(); } catch (_) { void _; } }, 50, false);
                    }
                } catch (_) { void _; }
                finally { inBoundaryLog = false; }
                return origErr.apply(this, arguments);
            };
        } catch (_) { void _; }
    }
    function initFiles(module) {
        if (files) return;
        files = module;
        hookStartupJsCrash();
        status.storage = "loading";
        // Size metadata does not depend on the preferences directory being available.
        drainSizes();
        // Check native crash-loop Safe Mode flag early so repeated boot crashes pause all feature hooks.
        safeModeState.promise = diagCall("safemode").then(raw => {
            safeModeState.checked = true;
            try {
                const parsed = raw ? JSON.parse(raw) : null;
                if (parsed && parsed.active) {
                    safeModeState.active = true;
                    dlog("W", "safemode", "Safe Mode active after repeated startup crashes — all feature hooks paused");
                    notify("safemode");
                    notify("*");
                }
            } catch (_) { void _; }
        }).catch(() => { safeModeState.checked = true; });
        let constants;
        try { constants = typeof files.getConstants === "function" ? files.getConstants() : files; }
        catch (_) { constants = {}; }
        const directory = constants && constants.DocumentsDirPath;
        if (typeof directory !== "string") { status.storage = "unavailable (session only)"; notify(); return; }
        const path = directory.replace(/\/$/, "") + "/" + PREFS;
        const bakPath = directory.replace(/\/$/, "") + "/" + PREFS_BAK;
        const readJson = p => Promise.resolve().then(() => files.fileExists(p)).then(ex => ex ? files.readFile(p, "utf8") : null).then(txt => {
            if (!txt) return null;
            const obj = safeJsonParse(txt, null);
            if (!obj || typeof obj !== "object" || Array.isArray(obj)) throw new Error("Invalid preferences");
            return {text:txt, loaded:obj};
        });
        initFilesPromise = readJson(path).catch(err => {
            dlog("W", "settings", "primary settings unreadable, trying backup: " + dlogText(err));
            return null;
        }).then(res => res || readJson(bakPath).catch(() => null)).then(res => {
            if (!res) dlog("I", "settings", "no settings file yet (first launch, or it was cleared): using defaults");
            if (res) {
                const text = res.text, loaded = res.loaded;
                if (loaded.lastRevision && loaded.lastRevision !== revision) {
                    safeModeState.active = false;
                    diagCall("safemode:clear").catch(() => {});
                    if (loaded.debugLog === true) { loaded.debugLog = false; dirty.add("debugLog"); }
                    dlog("I", "settings", "updated from " + loaded.lastRevision + " to " + revision + "; cleared safe mode");
                }
                migrateSettings(loaded);
                for (const key of Object.keys(settings)) {
                    const value = dirty.has(key) ? undefined : acceptedSetting(key, loaded[key]);
                    if (value !== undefined) settings[key] = value;
                }
                if (settings.debugLog) try {
                    const rejected = Object.keys(settings).filter(key => loaded[key] !== undefined && !dirty.has(key) && acceptedSetting(key, loaded[key]) === undefined);
                    const unknown = Object.keys(loaded).filter(key => !owns(settings, key));
                    dlog("I", "settings", "read the settings file: " + dlogBytes(text.length) + ", " + Object.keys(loaded).length + " entries" +
                        (rejected.length ? "; ignored values that aren't valid for " + rejected.join(", ") : "") +
                        (unknown.length ? "; kept alongside: " + unknown.slice(0, 25).join(", ") : ""));
                } catch (_) { void _; }
                if (typeof loaded.lastBackup === "number" && Number.isFinite(loaded.lastBackup) && !backup.last) backup.last = loaded.lastBackup;
                if (loaded.setupDone === true) starter.done = true;
                if (loaded.hideAnythingLabels && typeof loaded.hideAnythingLabels === "object") Object.keys(loaded.hideAnythingLabels).forEach(key => {
                    const label = loaded.hideAnythingLabels[key];
                    if (/^[A-Za-z0-9]{2,60}$/.test(key) && typeof label === "string" && label.length < 200 && !rowLabels.has(key)) rowLabels.set(key, label);
                });
                const savedPalette = loaded.materialYouSystem;
                if (features.materialYou && !materialYou.system && savedPalette && typeof savedPalette === "object" &&
                    ["accent1", "accent2", "accent3", "neutral1", "neutral2"].every(k => Array.isArray(savedPalette[k]) && savedPalette[k].length === 13 && savedPalette[k].every(v => /^#[0-9a-f]{6}$/i.test(v))))
                    materialYou.system = savedPalette;
                if ((features.nitroThemes || features.accountSwitcher) && !nitroThemeHasAny()) nitroThemeLoad(loaded);
                const auth = loaded.reviewAuth;
                // Restore a saved ReviewDB sign-in (a ReviewDB token, never the Discord token).
                if (features.reviewDB && !reviewToken && auth && typeof auth.token === "string" && auth.token.length <= 8192 &&
                    typeof auth.account === "string" && /^\d{17,20}$/.test(auth.account)) { reviewToken = auth.token; reviewAccount = auth.account; }
                if (features.userNotif && !userNotif.dirty && Array.isArray(loaded.userNotifIds)) {
                    userNotif.ids.clear();
                    loaded.userNotifIds.slice(0, USER_NOTIF_MAX_IDS).forEach(id => { if (typeof id === "string" && /^\d{17,20}$/.test(id)) userNotif.ids.add(id); });
                }
                if (features.removedAlerts) removedLoad(loaded.removedSeen);
                if (features.serverEdit && !serverEdit.dirty) serverEditLoad(serverEditClean(loaded.serverEdits, false));
                if (features.localEdit) localEditLoad(loaded.localEdits);
                if (features.localBookmarks) localBookmarksLoad(loaded.localBookmarks);
                if (features.achievements) achievementsLoad(loaded.achievementsData);
                if (features.badges) {
                    const accounts = loaded.badgesAccounts, played = loaded.badgesPlayed, snowflake = id => typeof id === "string" && /^\d{17,20}$/.test(id);
                    if (Array.isArray(accounts)) accounts.slice(0, 50).forEach(id => { if (snowflake(id)) badges.accounts.add(id); });
                    badges.legacyOn = !Array.isArray(accounts);
                    if (played && typeof played === "object" && !Array.isArray(played))
                        Object.keys(played).slice(0, 20).forEach(uid => {
                            if (!snowflake(uid) || !Array.isArray(played[uid])) return;
                            const set = badgePlayedSet(uid);
                            played[uid].slice(0, BADGES_MAX_PLAYED).forEach(id => { if (snowflake(id)) set.add(id); });
                        });
                    else if (Array.isArray(loaded.badgesPlayedIds)) badges.legacyPlayed = loaded.badgesPlayedIds.slice(0, BADGES_MAX_PLAYED).filter(snowflake);
                    if (badges.user) badges.played = badgePlayedSet(badges.user);
                    badges.grants = badgeGrantsLoad(loaded.badgesGrants);
                    // The first test build kept one grant for every account: {at, hours}. It's given to whoever is signed in.
                    const legacy = loaded.badgesGrant;
                    badges.legacyGrant = !loaded.badgesGrants && legacy && Number.isFinite(legacy.at) && Number.isFinite(legacy.hours) && legacy.hours >= 1 ?
                        {at:Math.min(legacy.at, Date.now()), hours:Math.max(0, Math.min(BADGE_TIME_TOP, Math.floor(legacy.hours)))} : null;
                }
            }
            status.storage = "ready";
            wiredFeatures.forEach(feat => { if (enabled(feat)) patchHit(feat); });
            if (features.systemFont && enabled("systemFont")) patchHit("systemFont");
            if (features.noHandsfree && enabled("noHandsfree")) patchHit("noHandsfree");
            if (features.hypeSquad && enabled("hypeSquad")) patchHit("hypeSquad");
            debugLogReady();
            if (features.backgroundMedia) { backgroundMediaStart(); if (enabled("backgroundMedia")) patchHit("backgroundMedia"); }
            if (features.nitroThemes && settings.nitroThemes) { nitroThemeRecheck(); patchHit("nitroThemes"); }
            if ((features.nitroThemes || features.accountSwitcher) && nitroThemeHasAny()) later(nitroThemeReapply, 0);
            if (!starter.done && Object.keys(FEATURE_ICONS).some(key => features[key] && settings[key])) starter.done = true;
            fontInUse = settings.systemFont;
            fontSourceInUse = settings.systemFontSource; emojiSourceInUse = settings.systemEmojiSource;
            emojiInUse = settings.systemEmoji;
            if (!enabled("picker")) clearSizes();
            // Persist edits made while the asynchronous restore was in flight.
            if (dirty.size || features.userNotif && userNotif.dirty) save();
            const tryInit = (label, fn) => { try { fn(); } catch (e) { dlog("W", "init:" + label, e); } };
            tryInit("deleted", restoreDeleted);
            if (features.quests) tryInit("quests", () => { if (!enabled("quests")) questsStop(); else { questsLoaded(); patchHit("quests"); } });
            if (features.badges) tryInit("badges", () => { badgeSetUser(badges.user || currentId() || null); if (!enabled("badges")) badgesStop(); else { badgesLoaded(); patchHit("badges"); } });
            if (features.userNotif) tryInit("userNotif", () => {
                userNotifSync();
                if (enabled("userNotif")) { patchHit("userNotif"); if (settings.userNotifPush) userNotifCheckPermissions(); }
            });
            if (features.removedAlerts) tryInit("removedAlerts", () => {
                removedSync();
                if (enabled("removedAlerts")) { patchHit("removedAlerts"); if (settings.removedAlertsPush) userNotifCheckPermissions(); }
            });
            if (features.accountSwitcher) tryInit("accountSwitcher", () => { accountSwitcherSync(); if (enabled("accountSwitcher")) { patchHit("accountSwitcher"); later(accountSwitcherPushResync, 0); } });
            if (features.customThemes && enabled("customThemes")) tryInit("customThemes", () => { customThemesRestore(); patchHit("customThemes"); });
            if (features.amoledPreset && enabled("amoledPreset")) tryInit("amoledPreset", () => { customThemesApply(); patchHit("amoledPreset"); });
            if (features.customWallpaper && enabled("customWallpaper")) tryInit("customWallpaper", () => { customThemesApply(); patchHit("customWallpaper"); });
            if (features.customAddons && enabled("customAddons")) tryInit("customAddons", () => { customAddonsRestore(); patchHit("customAddons"); });
            if (features.materialYou && enabled("materialYou")) tryInit("materialYou", () => { myStart(); customThemesApply(); patchHit("materialYou"); });
            if (features.iconPacks && enabled("iconPacks")) tryInit("iconPacks", () => { iconPacksRestore(); iconPacksApply(); patchHit("iconPacks"); });
            if (features.hideBlocked && enabled("hideBlocked")) tryInit("hideBlocked", () => { hideBlockedChanged(); patchHit("hideBlocked"); });
            if (features.experiments && enabled("experiments")) tryInit("experiments", () => { experimentsEnable(); patchHit("experiments"); });
            if (features.performanceBoost && enabled("performanceBoost")) tryInit("performanceBoost", () => { performanceSync(); patchHit("performanceBoost"); });
            if (features.persistentDrafts && enabled("persistentDrafts")) tryInit("persistentDrafts", () => { persistentDraftsLoad(); patchHit("persistentDrafts"); });
            if (features.keepScreenAwake && enabled("keepScreenAwake")) tryInit("keepScreenAwake", () => { keepScreenAwakeSync(); patchHit("keepScreenAwake"); });
            try { const defs = defaultSettings(), hKeys = ["dynamicPillStyle","dynamicPillTap","autoRetryMax","autoRetryDelaySec","sendGuardsMode","readMoreCollapseLimit","readMoreCollapseLines","readMoreCollapseStyle","betterSessionsLabels","betterPollsFormat","betterPollsMinVotes","typingSpooferMinutes","autoReactEmoji","autoReactChannels","autoReactCooldownSec"]; for (let i = 0; i < hKeys.length; i++) { const hk = hKeys[i]; if (typeof settings[hk] === "boolean") { settings[hk] = defs[hk]; dirty.add(hk); } } } catch (_) { void _; }
            if (features.bettercordLock && enabled("bettercordLock")) tryInit("bettercordLock", () => { bettercordLockSync(false); patchHit("bettercordLock"); });
            if (features.voiceChanger && enabled("voiceChanger") && settings.voiceChangerPreset !== "off") tryInit("voiceChanger", () => { diagCall("dsp:set", String(settings.voiceChangerPreset)).catch(() => {}); });
            if (features.pinDMs && enabled("pinDMs")) tryInit("pinDMs", () => { pinDMsChanged(); patchHit("pinDMs"); });
            if (features.staffTag && enabled("staffTag")) tryInit("staffTag", () => { later(staffTagChanged, 0); patchHit("staffTag"); });
            if (features.messageHighlight && enabled("messageHighlight")) tryInit("messageHighlight", () => { later(messageHighlightRedraw, 0); patchHit("messageHighlight"); });
            if (features.customRPC && enabled("customRPC")) tryInit("customRPC", () => customRPCQueue(1500));
            if (features.smoothAnimations && enabled("smoothAnimations")) tryInit("smoothAnimations", () => { smoothAnimSync(); patchHit("smoothAnimations"); });
            if (features.forceMobileNotifications && enabled("forceMobileNotifications")) tryInit("forceMobileNotifications", () => { forceNotifySync(); patchHit("forceMobileNotifications"); });
            if (features.quests || features.badges || features.userNotif || features.removedAlerts) tryInit("backgroundSync", backgroundSync);
            // Saved translations are read as soon as Discord starts, so the first chat you open already has them.
            if (enabled("translate")) tryInit("translate", () => { translateRestore(); patchHit("translate"); });
            i18n.shownIn = uiLanguage(); loadLanguage(i18n.shownIn);
            notify("*");
        }).catch(error => {
            dlog("E", "settings", "couldn't read the settings file, so everything is at its defaults for now: " + dlogText(error));
            // The native side reads the same file at launch and falls back to Discord's font and emojis when it
            // can't. Assuming the phone's emojis here drew React Native emojis one way and chat the other.
            status.storage = "read failed (defaults)"; fontInUse = false; emojiInUse = false;
            if (dirty.size) save(); notify("*");
        });
    }

    function formatSize(bytes) {
        if (!Number.isFinite(bytes) || bytes < 0) return "";
        if (bytes === 0) return "0 B";
        // Binary units, labelled the way Android and Discord show them. Promote a value that
        // would round to "1024 KB" (log rounding just below a boundary) to "1 MB".
        const units = ["B", "KB", "MB", "GB", "TB"];
        let unit = Math.max(0, Math.min(Math.floor(Math.log(bytes) / Math.log(1024)), units.length - 1));
        let value = Number((bytes / Math.pow(1024, unit)).toFixed(unit ? 2 : 0));
        if (value >= 1024 && unit < units.length - 1) { unit++; value = Number((bytes / Math.pow(1024, unit)).toFixed(2)); }
        return value + " " + units[unit];
    }
    // Hermes's native eval configuration can lower loop-local const/let to var.
    // Give asynchronous callbacks an invocation scope, not a loop capture.
    function readSize(entry) {
        activeReads++;
        Promise.resolve().then(() => files.getSize(entry.uri)).then(value => {
            const bytes = typeof value === "number" || typeof value === "string" && value.trim() ? Number(value) : NaN;
            entry.value = Number.isSafeInteger(bytes) && bytes >= 0 ? bytes : null;
        }, () => { entry.value = null; }).then(() => {
            entry.expires = Date.now() + (entry.value === null ? 30000 : 300000);
            entry.done = true;
            entry.resolve(entry.value);
            activeReads--;
            drainSizes();
        });
    }
    function clearSizes() {
        sizeCache.clear();
        sizeQueue.splice(0).forEach(entry => entry.resolve(null));
    }
    function drainSizes() {
        if (!files || !enabled("picker")) return;
        while (activeReads < 4 && sizeQueue.length) readSize(sizeQueue.shift());
    }
    function getSize(uri) {
        if (!enabled("picker") || typeof uri !== "string" || !/^(content|file):\/\//.test(uri))
            return Promise.resolve(null);
        patchHit("picker");
        const existing = sizeCache.get(uri);
        if (existing && (!existing.done || existing.expires > Date.now())) {
            if (existing.done) { sizeCache.delete(uri); sizeCache.set(uri, existing); }
            return existing.promise;
        }
        if (existing) sizeCache.delete(uri);
        if (sizeCache.size >= 256) {
            let removable;
            for (const [key, cached] of sizeCache) if (cached.done) { removable = key; break; }
            if (removable === undefined) return Promise.resolve(null);
            sizeCache.delete(removable);
        }
        const entry = { uri, done: false };
        entry.promise = new Promise(resolve => { entry.resolve = resolve; });
        sizeCache.set(uri, entry);
        sizeQueue.push(entry);
        drainSizes();
        return entry.promise;
    }
    // Every element Bettercord draws goes through here with two to four arguments: those skip the arguments object and apply, and
    // keep the same argument count for createElement (Hermes HBC98: 15.6 -> 11.7 us per 100 el(type, props) calls, 1.33x;
    // 16.1 -> 12.7 us with one child, 1.23x; 16.4 -> 14.2 us with two, 1.10x).
    function el(type, props, a, b) {
        const n = arguments.length;
        return n === 2 ? React.createElement(type, props) : n === 3 ? React.createElement(type, props, a) :
            n === 4 ? React.createElement(type, props, a, b) : React.createElement.apply(React, arguments);
    }
    // React subscribes only after the first commit, so a change between rendering and subscribing was lost. On a cold
    // start Discord reopens the last chat while the saved theme is still being read, and its "loaded" notify landed in
    // that gap: chat stayed without the theme background until something else redrew it (#84).
    function useSettings(key) {
        const keys = arguments.length > 1 ? Array.from(arguments) : null;
        const [, update] = React.useState(0);
        const seen = notifyCount;
        const dep = keys ? keys.join(",") : key;
        React.useEffect(() => {
            const entry = {key:keys || key, fn:() => update(n => n + 1)};
            listeners.add(entry);
            if (notifyCount !== seen) entry.fn();
            return () => listeners.delete(entry);
        }, [dep]);
    }
    // A size already read and still fresh, without starting a read.
    function knownSize(uri) {
        const entry = typeof uri === "string" && sizeCache.get(uri);
        return entry && entry.done && entry.expires > Date.now() ? entry.value : null;
    }
    // One style object for every badge, not two per photo tile per render.
    const BADGE_STYLE = { position: "absolute", top: 3, left: 3, borderRadius: 4, backgroundColor: "#17181ccc", paddingHorizontal: 4, paddingVertical: 2 };
    const BADGE_TEXT = { color: "white", fontSize:12, fontWeight: "700", includeFontPadding: false };
    const PICKER_WRAP = { position: "relative" };
    function SizeBadge(props) {
        useSettings("picker");
        // The picker recycles tiles while scrolling: a size it already knows shows straight away, with no blank first frame.
        const [state, update] = React.useState(() => ({uri:props.uri, bytes:knownSize(props.uri)}));
        const bytes = state && state.uri === props.uri ? state.bytes : knownSize(props.uri);
        React.useEffect(() => {
            let live = true;
            const uri = props.uri;
            if (enabled("picker")) getSize(uri).then(value => { if (live) update(old => old && old.uri === uri && old.bytes === value ? old : {uri, bytes:value}); });
            return () => { live = false; };
        }, [props.uri, settings.picker]);
        if (!enabled("picker") || bytes === null || !RN) return null;
        return el(RN.View, { pointerEvents: "none", style: BADGE_STYLE }, el(RN.Text, { style: BADGE_TEXT }, formatSize(bytes)));
    }
    function pickerProps(props) {
        if (!enabled("picker") || !React || !RN || !props) return props;
        const first = Array.isArray(props.children) ? props.children[0] : props.children;
        const uri = first && first.props && first.props.localImageSource && first.props.localImageSource.uri;
        if (typeof uri !== "string") return props;
        return cloneRecord(props, { children: el(RN.View, {
            style: PICKER_WRAP, pointerEvents: "box-none"
        }, props.children, el(SizeBadge, { uri })) });
    }
    function pickerComponent(component) {
        if (!component || wrapped.has(component)) return wrapped.get(component) || component;
        if (typeof component === "function" && (component.displayName || component.name) === "Pressable") {
            const orig = component;
            const result = function (props, second) {
                const next = pickerProps(props), n = arguments.length;
                if (n <= 1) return orig.call(this, next);
                if (n === 2) return orig.call(this, next, second);
                const args = Array.from(arguments);
                args[0] = next;
                return orig.apply(this, args);
            };
            result.displayName = "Pressable";
            wrapped.set(component, result);
            status.picker = true;
            return result;
        }
        if (typeof component === "object") {
            for (const key of ["type", "render"]) {
                const orig = data(component, key);
                if (!orig) continue;
                const patched = pickerComponent(orig);
                if (patched !== orig) {
                    const result = cloneWith(component, key, patched);
                    wrapped.set(component, result);
                    return result;
                }
            }
        }
        return component;
    }

    function nativeVoice(action, id, uri) {
        if (!files) return Promise.reject(new Error("Discord file bridge has not loaded"));
        return files.getSize("bettercord-voice-v1:" + JSON.stringify({ action, id, uri }));
    }
    // Decoded byte count of a validated base64 string; Discord accepts at most 256 waveform levels.
    function waveformLength(text) { return text.length / 4 * 3 - (text.endsWith("==") ? 2 : text.endsWith("=") ? 1 : 0); }
    const audioName = /\.(mp3|mp2|mpga|m4a|m4b|aac|wav|wave|flac|ogg|oga|opus|amr|awb|3ga|3gp|3gpp|aif|aiff|aifc|wma|ac3|eac3|caf|weba|alac)$/i;
    // Audio-only extensions: some providers label these voice notes video/mp4, video/3gpp or video/webm.
    const audioOnlyName = /\.(mp3|m4a|m4b|aac|wav|flac|oga|opus|amr|awb|3ga|weba|aif|aiff|aifc|caf)$/i;
    const AUDIO_APPLICATION_TYPES = new Set(["application/ogg","application/x-ogg","application/x-flac","application/x-wav","application/x-opus"]);
    function isAudio(upload) {
        if (!upload || upload.spoiler) return false;
        const item = upload.item || {};
        const mime = String(upload.mimeType || item.mimeType || "").toLowerCase().split(";")[0].trim();
        const name = String(upload.filename || item.filename || "");
        if (mime.startsWith("audio/") || AUDIO_APPLICATION_TYPES.has(mime)) return true;
        if (mime.startsWith("video/")) return audioOnlyName.test(name);
        if (mime && mime !== "application/octet-stream" && mime !== "binary/octet-stream") return false;
        return audioName.test(name);
    }
    function prepareUpload(orig, upload, args) {
        if (!enabled("voice") || !isAudio(upload)) return orig.apply(upload, args);
        patchHit("voice");
        const old = conversions.get(upload);
        if (old) return old.promise;
        const item = upload.item || {};
        const uri = item.uri || upload.uri;
        if (typeof uri !== "string" || !/^(content|file):\/\//.test(uri)) return orig.apply(upload, args);
        const job = { id: Date.now().toString(36) + "-" + (++jobCounter), cancelled: false };
        activeJobs.set(upload, job);
        const promise = Promise.resolve().then(() => {
            if (job.cancelled || !enabled("voice") || typeof upload.isCancelled === "function" && upload.isCancelled())
                throw new Error("Audio upload cancelled before conversion");
            return nativeVoice("prepare", job.id, uri);
        }).then(text => {
            const result = safeJsonParse(text, null);
            if (!result || typeof result.uri !== "string" || !result.uri.startsWith("file://") ||
                result.mimeType !== "audio/ogg" || !Number.isFinite(result.durationSecs) || !(result.durationSecs > 0) || result.durationSecs > 1200 ||
                !Number.isSafeInteger(result.size) || !(result.size > 0) || typeof result.waveform !== "string" || !/^(?:[A-Za-z0-9+/]{4})*(?:[A-Za-z0-9+/]{2}==|[A-Za-z0-9+/]{3}=)?$/.test(result.waveform) || !result.waveform || waveformLength(result.waveform) > 256)
                throw new Error("Native audio conversion returned invalid metadata");
            if (job.cancelled || !enabled("voice") || (typeof upload.isCancelled === "function" && upload.isCancelled())) {
                nativeVoice("release", job.id).catch(() => {});
                if (typeof upload.isCancelled === "function" && upload.isCancelled()) throw new Error("Audio upload cancelled");
                return orig.apply(upload, args);
            }
            // This async pre-upload boundary is awaited by CloudUpload.upload in the inspected build.
            // Both native upload paths consume item.uri; no Blob/base64 full-file buffering in JS.
            upload.item = Object.assign({}, item, result);
            upload.uri = result.uri;
            upload.mimeType = result.mimeType;
            upload.filename = result.filename;
            upload.currentSize = result.size;
            upload.postCompressionSize = result.size;
            if (upload.uploadAnalytics && typeof upload.uploadAnalytics === "object")
                upload.uploadAnalytics.convertedMimeType = result.mimeType;
            upload.durationSecs = result.durationSecs;
            upload.waveform = result.waveform;
            upload.reactNativeFilePrepped = true;
            readyUploads.set(upload, result);
            status.audioError = "";
            notify();
            return upload;
        }).catch(error => {
            if (typeof upload.isCancelled === "function" && upload.isCancelled()) throw error;
            // Unsupported codecs/devices remain ordinary orig attachments, never spoofed voice files.
            status.audioError = String(error && error.message || error);
            notify();
            if (!job.cancelled) showProblem("Couldn't make a voice message", status.audioError + "\n\n" + tr("It will be sent as a normal file instead."));
            return orig.apply(upload, args);
        }).finally(() => { activeJobs.delete(upload); });
        job.promise = promise;
        conversions.set(upload, job);
        return promise;
    }
    function releaseJob(upload, cancelInflight) {
        const job = conversions.get(upload);
        if (!job) return;
        if (cancelInflight && !job.cancelled) {
            job.cancelled = true;
            nativeVoice("cancel", job.id).catch(() => {});
        }
        if (readyUploads.has(upload) && !job.released) {
            job.released = true;
            nativeVoice("release", job.id).catch(() => {});
        }
    }
    function instrumentCloudUpload(CloudUpload) {
        if (!features.voice || typeof CloudUpload !== "function" || !CloudUpload.prototype) return;
        const prototype = CloudUpload.prototype;
        const orig = prototype.reactNativeCompressAndExtractData;
        if (typeof orig !== "function" || wrapped.has(orig)) return;
        const patched = function () { return prepareUpload(orig, this, arguments); };
        prototype.reactNativeCompressAndExtractData = patched;
        wrapped.set(orig, patched);
        wrapped.set(patched, patched);
        // One function scope per method: Hermes's native eval can lower loop-local const to var (see readSize),
        // and then both wrappers called the last method, so cancelling an upload deleted it instead.
        function stopFirst(key, cancelInflight) {
            const method = prototype[key];
            if (typeof method !== "function") return;
            prototype[key] = function () {
                releaseJob(this, cancelInflight);
                return method.apply(this, arguments);
            };
        }
        stopFirst("_cancel", true); stopFirst("cancel", true); stopFirst("removeFromMsgDraft", true);
        stopFirst("delete", true); stopFirst("handleComplete", false); stopFirst("handleError", false);
        status.conversion = true;
    }
    // Anonymous file names (#100, based on Anonymous File Names by k1ng_op): every file you send gets a random name,
    // so the name on your phone ("IMG_20261027_142233.jpg", "Bank statement March.pdf") never reaches Discord.
    // The name is swapped in the two payloads that carry it: the upload request (CloudUploaderUtils.getUploadPayload,
    // 8056, which names the CDN file) and the message's attachment list (UploadUtils.getAttachmentPayload, 8026), so the
    // link and the name people see match. The upload object itself is never changed: Discord keeps reading the real file.
    // Nothing to choose: spoilers on mobile are their own is_spoiler flag (Upload.spoiler), not the name, so they stay
    // spoilers either way; a SPOILER_ name from elsewhere keeps its prefix all the same. The extension stays so previews
    // and players work. Alt text and clip titles are the user's own words and are left alone.
    const ANON_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ", ANON_LENGTH = 10;
    const anonNames = new WeakMap();
    // Crypto-quality bytes when the runtime has them, Math.random otherwise (Hermes on Android has no crypto).
    function anonBytes(n) {
        const out = new Uint8Array(n), c = global.crypto;
        try { if (c && typeof c.getRandomValues === "function") { c.getRandomValues(out); return out; } } catch (_) { void _; }
        for (let i = 0; i < n; i++) out[i] = Math.floor(Math.random() * 256);
        return out;
    }
    // [SPOILER_] + 10 random letters and digits + the real extension (lowercased, letters and digits only, at most 10).
    function anonFileName(name) {
        const text = typeof name === "string" ? name : "";
        const dot = text.lastIndexOf(".");
        const ext = dot > 0 && dot < text.length - 1 ? text.slice(dot + 1).toLowerCase() : "";
        let stem = "";
        // 248 = 62 * 4: bytes from 248 up are drawn again, so every character is equally likely.
        while (stem.length < ANON_LENGTH) {
            const bytes = anonBytes(ANON_LENGTH);
            for (let i = 0; i < bytes.length && stem.length < ANON_LENGTH; i++) if (bytes[i] < 248) stem += ANON_CHARS[bytes[i] % 62];
        }
        return (/^SPOILER_/i.test(text) ? "SPOILER_" : "") + stem + (/^[a-z0-9]{1,10}$/.test(ext) ? "." + ext : "");
    }
    function anonNameFor(upload) {
        if (!upload || typeof upload !== "object") return null;
        const real = typeof upload.filename === "string" ? upload.filename : null;
        if (!real) return null;
        const known = anonNames.get(upload);
        // A converted file (HEIC to JPEG, audio to a voice message) changes its extension: give it a fresh name.
        if (known && known.from === real) return known.name;
        const name = anonFileName(real);
        anonNames.set(upload, {from:real, name});
        return name;
    }
    function anonPayload(orig, self, args) {
        const result = orig.apply(self, args);
        if (!enabled("anonFiles") || !result || typeof result !== "object" || typeof result.filename !== "string") return result;
        const name = anonNameFor(args[0]);
        if (name && name !== result.filename) { patchHit("anonFiles"); return cloneRecord(result, {filename:name}); }
        return result;
    }
    anonPayload.call1 = (orig, self, upload) => {
        const result = orig.call(self, upload);
        if (!enabled("anonFiles") || !result || typeof result !== "object" || typeof result.filename !== "string") return result;
        const name = anonNameFor(upload);
        if (name && name !== result.filename) { patchHit("anonFiles"); return cloneRecord(result, {filename:name}); }
        return result;
    };
    function attachmentPayload(orig, self, args) {
        const result = orig.apply(self, args);
        const metadata = readyUploads.get(args[0]);
        if (!metadata || !result || typeof result !== "object") return result;
        if (!enabled("voice")) {
            if (!("duration_secs" in result) && !("waveform" in result)) return result;
            const clean = Object.assign({}, result);
            delete clean.duration_secs;
            delete clean.waveform;
            return clean;
        }
        const payload = cloneRecord(result, { duration_secs: metadata.durationSecs, waveform: metadata.waveform });
        // These fields are real, but still belong only to custom voice conversion when the flag is off.
        const marker = { duration: true, waveform: true };
        markedPayloads.set(payload, marker);
        if (typeof payload.uploaded_filename === "string") {
            if (pendingVoice.size >= 128) pendingVoice.delete(pendingVoice.keys().next().value);
            pendingVoice.set(payload.uploaded_filename, marker);
        }
        return payload;
    }
    function postRequest(orig, self, args) {
        const request = args[0];
        // Fast path for all other API traffic; no fetch/XMLHttpRequest interception.
        if (!request || typeof request.url !== "string" ||
            !/^(?:\/channels\/\d+\/messages(?:\/announcement)?|\/users\/@me\/scheduled-messages)$/.test(request.url))
            return orig.apply(self, args);
        const body = request.body;
        if (!body || !Array.isArray(body.attachments) || ((Number(body.flags) || 0) & 8192))
            return orig.apply(self, args);
        const markers = body.attachments.map(attachment => attachment &&
            (markedPayloads.get(attachment) || pendingVoice.get(attachment.uploaded_filename)));
        if (!markers.some(Boolean)) return orig.apply(self, args);
        const eligible = enabled("voice") && body.attachments.length === 1 && markers[0] &&
            !body.content && !(body.sticker_ids && body.sticker_ids.length) &&
            !(body.embeds && body.embeds.length) && !(body.components && body.components.length) &&
            !body.poll && !body.activity && !body.shared_client_theme && !body.content_inventory_entry &&
            !(body.message_reference && body.message_reference.type === 1);
        const nextBody = Object.assign({}, body);
        if (eligible) nextBody.flags = ((Number(body.flags) || 0) | 8192) >>> 0;
        else nextBody.attachments = body.attachments.map((attachment, index) => {
            if (!markers[index]) return attachment;
            const clean = Object.assign({}, attachment);
            if (markers[index].duration) delete clean.duration_secs;
            if (markers[index].waveform) delete clean.waveform;
            return clean;
        });
        const nextArgs = Array.from(args);
        nextArgs[0] = cloneRecord(request, { body: nextBody });
        return orig.apply(self, nextArgs);
    }

    // Native setting nodes use Discord's own themed rows, navigation and back stack.
    let SettingsList;
    const featureFor = key => {
        const cached = featureTable[key];
        if (cached !== undefined) return cached;
        return featureTable[key] = key === "reviewWarning" ? "reviewDB" : key === "emojis" || key === "stickers" || key === "hyperlinks" ? "freeNitro" : /^noDelete[A-Z]/.test(key) ? "noDelete" : /^pi[A-Z]/.test(key) ? "platformIndicators" : key === "pastelAll" || key === "pastelContent" ? "pastelize" : key === "readAllMode" ? "readAll" : /^compressUploads[A-Z]/.test(key) ? "compressUploads" : /^quests[A-Z]/.test(key) ? "quests" : /^badges[A-Z]/.test(key) ? "badges" : /^gesture[A-Z]/.test(key) ? "gestures" : /^translateOutgoing(?:[A-Z]|$)/.test(key) ? "translateOutgoing" : /^translate[A-Z]/.test(key) ? "translate" : /^removedAlerts[A-Z]/.test(key) ? "removedAlerts" : /^userNotif[A-Z]/.test(key) ? "userNotif" : /^accountSwitcher[A-Z]/.test(key) ? "accountSwitcher" : /^hiddenChannels[A-Z]/.test(key) ? "hiddenChannels" : /^customThemes[A-Z]/.test(key) ? "customThemes" : /^materialYou[A-Z]/.test(key) ? "materialYou" : /^iconPacks[A-Z]/.test(key) ? "iconPacks" : /^messageHighlight[A-Z]/.test(key) ? "messageHighlight" : /^serverInfo[A-Z]/.test(key) ? "serverInfo" : /^fixEmbeds[A-Z]/.test(key) ? "fixEmbeds" : /^tenorGifs[A-Z]/.test(key) ? "tenorGifs" : /^hideBlocked[A-Z]/.test(key) ? "hideBlocked" : /^bulkDelete[A-Z]/.test(key) ? "bulkDelete" : /^expandBar[A-Z]/.test(key) ? "expandBar" : key === "systemFontSource" ? "systemFont" : key === "systemEmojiSource" ? "systemEmoji" : /^cleanChannels[A-Z]/.test(key) ? "cleanChannels" : /^voiceOptions[A-Z]/.test(key) ? "voiceOptions" : /^anonFiles[A-Z]/.test(key) ? "anonFiles" : /^staffTag[A-Z]/.test(key) ? "staffTag" : /^fullImages[A-Z]/.test(key) ? "fullImages" : /^alwaysTrust[A-Z]/.test(key) ? "alwaysTrust" : /^quietReplies[A-Z]/.test(key) ? "quietReplies" : /^viewRaw[A-Z]/.test(key) ? "viewRaw" : /^hideAnything[A-Z]/.test(key) ? "hideAnything" : /^guildLurk[A-Z]/.test(key) ? "guildLurk" : /^customIdle[A-Z]/.test(key) ? "customIdle" : /^fastDeleteChannels[A-Z]/.test(key) ? "fastDeleteChannels" : /^platformSpoof[A-Z]/.test(key) ? "platformSpoof" : /^silentEdit[A-Z]/.test(key) ? "silentEdit" : /^silentDelete[A-Z]/.test(key) ? "silentDelete" : /^localEdit[A-Z]/.test(key) ? "localEdit" : /^localBookmarks[A-Z]/.test(key) ? "localBookmarks" : /^cleanLinks[A-Z]/.test(key) ? "cleanLinks" : /^hideUpsells[A-Z]/.test(key) ? "hideUpsells" : /^callConfirm[A-Z]/.test(key) ? "callConfirm" : /^messageTimestamps[A-Z0-9]/.test(key) ? "messageTimestamps" : /^bypassGates[A-Z]/.test(key) ? "bypassGates" : /^textTransforms[A-Z]/.test(key) ? "textTransforms" : /^hideCosmetics[A-Z]/.test(key) ? "hideCosmetics" : /^reduceAnimations[A-Z]/.test(key) ? "reduceAnimations" : /^hideSystemMessages[A-Z]/.test(key) ? "hideSystemMessages" : /^listenAlong[A-Z]/.test(key) ? "listenAlong" : /^backgroundMedia[A-Z]/.test(key) ? "backgroundMedia" : /^fakeDeafen[A-Z]/.test(key) ? "fakeDeafen" : /^unlockStreamQuality[A-Z]/.test(key) ? "unlockStreamQuality" : /^bypassSlowmode[A-Z]/.test(key) ? "bypassSlowmode" : /^perf[A-Z]/.test(key) ? "performanceBoost" : /^pinDMs[A-Z]/.test(key) ? "pinDMs" : /^creationDate[A-Z]/.test(key) ? "creationDate" : /^confirmReactions[A-Z]/.test(key) ? "confirmReactions" : /^keywordAlerts[A-Z]/.test(key) ? "keywordAlerts" : /^cleanComposer[A-Z]/.test(key) ? "cleanComposer" : /^friendConfirm[A-Z]/.test(key) ? "friendConfirm" : /^showMeYourName[A-Z]/.test(key) ? "showMeYourName" : /^reverseImage[A-Z]/.test(key) ? "reverseImageSearch" : /^customRPC[A-Z]/.test(key) ? "customRPC" : /^textMacros[A-Z]/.test(key) ? "textMacros" : /^autoVoiceMute[A-Z]/.test(key) ? "autoVoiceMute" : /^voiceLogger[A-Z]/.test(key) ? "voiceLogger" : /^inAppBranding[A-Z]/.test(key) ? "inAppBranding" : /^statusPresets[A-Z]/.test(key) ? "statusPresets" : /^keepScreenAwake[A-Z]/.test(key) ? "keepScreenAwake" : /^autoMuteNewGuilds[A-Z]/.test(key) ? "autoMuteNewGuilds" : /^autoSpoilerUploads[A-Z]/.test(key) ? "autoSpoilerUploads" : /^noteIndicators[A-Z]/.test(key) ? "noteIndicators" : /^recentChannels[A-Z]/.test(key) ? "recentChannels" : /^callVibration[A-Z]/.test(key) ? "callVibration" : /^charCounter[A-Z]/.test(key) ? "charCounter" : /^persistentDrafts[A-Z]/.test(key) ? "persistentDrafts" : /^privacyQuickPanel[A-Z]/.test(key) ? "privacyQuickPanel" : /^amoledPreset[A-Z]/.test(key) ? "amoledPreset" : /^quietHours[A-Z]/.test(key) ? "quietHours" : /^shareAsQuote[A-Z]/.test(key) ? "shareAsQuote" : /^voiceVolumeBoost[A-Z]/.test(key) ? "voiceVolumeBoost" : /^voiceSleepTimer[A-Z]/.test(key) ? "voiceSleepTimer" : /^favoriteChannels[A-Z]/.test(key) ? "favoriteChannels" : /^wordFilter[A-Z]/.test(key) ? "wordFilter" : /^quickReplies[A-Z]/.test(key) ? "quickReplies" : /^smoothAnimations[A-Z]/.test(key) ? "smoothAnimations" : /^chatExport[A-Z]/.test(key) ? "chatExport" : /^cleanUsernames[A-Z]/.test(key) ? "cleanUsernames" : /^localNicknames[A-Z]/.test(key) ? "localNicknames" : /^userTimezones[A-Z0-9]/.test(key) ? "userTimezones" : /^messageReminders[A-Z]/.test(key) ? "messageReminders" : /^timestampBuilder[A-Z]/.test(key) ? "timestampBuilder" : /^customWallpaper[A-Z]/.test(key) ? "customWallpaper" : /^linkShortener[A-Z]/.test(key) ? "linkShortener" : /^imageEditor[A-Z]/.test(key) ? "imageEditor" : /^betterMessageMenu[A-Z]/.test(key) ? "betterMessageMenu" : /^betterMediaViewer[A-Z]/.test(key) ? "betterMediaViewer" : /^betterComposer[A-Z]/.test(key) ? "betterComposer" : /^betterProfile[A-Z]/.test(key) ? "betterProfile" : /^betterVoicePanel[A-Z]/.test(key) ? "betterVoicePanel" : /^betterChannelMenu[A-Z]/.test(key) ? "betterChannelMenu" : /^betterServerMenu[A-Z]/.test(key) ? "betterServerMenu" : /^(?:forceMobileNotifications|forceNotify)[A-Z]/.test(key) ? "forceMobileNotifications" : /^aiReply[A-Z]/.test(key) ? "aiReply" : /^voiceSpeed[A-Z]/.test(key) ? "voiceSpeed" : /^voiceChanger[A-Z]/.test(key) ? "voiceChanger" : /^undoSend[A-Z]/.test(key) ? "undoSend" : /^bettercordLock[A-Z]/.test(key) ? "bettercordLock" : /^typingSpoofer[A-Z]/.test(key) ? "typingSpoofer" : /^autoReact[A-Z]/.test(key) ? "autoReact" : /^exifStrip[A-Z]/.test(key) ? "exifStrip" : /^dynamicPill[A-Z]/.test(key) ? "dynamicPill" : /^autoRetry[A-Z]/.test(key) ? "autoRetrySend" : /^scamLink[A-Z]/.test(key) ? "scamLinkWarnings" : /^sendGuards[A-Z]/.test(key) ? "sendGuards" : /^stripHidden[A-Z]/.test(key) ? "stripHiddenChars" : /^readMoreCollapse[A-Z]/.test(key) ? "readMoreCollapse" : /^betterSessions[A-Z]/.test(key) ? "betterSessions" : /^betterPolls[A-Z]/.test(key) ? "betterPolls" : key;
    };
    // Section titles are read whenever Discord draws the list, so they follow the language too. "Bettercord" is a name.
    function section(label, keys) {
        const entry = { settings: keys };
        Object.defineProperty(entry, "label", { enumerable: true, configurable: true, get: () => label === "Bettercord" ? label : tr(label) });
        return entry;
    }
    // Rows Discord draws from a hook (useTitle, useDescription) redraw when the language changes. Called outside
    // a render (search, tests) the hook throws before registering anything, so it's simply skipped there.
    function useLanguage() { try { if (React) useSettings("language"); } catch (_) { void _; } }
    // Plain-language status for General -> About; the raw values stay in status for diagnostics.
    function aboutText() {
        const storage = status.storage;
        const lines = [tr(storage === "ready" || storage === "saved" ? "Your settings are saved on this phone." :
            storage === "waiting" || storage === "loading" ? "Loading your settings…" :
            /^read failed/.test(storage) ? "Your saved settings couldn't be read, so the defaults are in use." :
            "Your settings can't be saved right now. Changes last until Discord restarts.")];
        // Settings and kept messages both saved: one line, not the same sentence twice.
        if (status.archive === "saved locally" && (storage === "ready" || storage === "saved")) lines[0] = tr("Your settings and kept deleted messages are saved on this phone.");
        const archive = {"save failed":"Kept deleted messages couldn't be saved.", "restore failed":"Saved deleted messages couldn't be loaded."}[status.archive];
        if (archive) lines.push(tr(archive));
        if (status.audioError) lines.push(tr("Last problem: {problem}", {problem:status.audioError}));
        return lines.join("\n");
    }
    // Discord's own icon for each feature row, from its design system. Resolved when a row first draws, never
    // while Discord builds its settings, and the Account icon stands in if one ever goes missing.
    const FEATURE_ICONS = {noDelete:[5978, "TrashIcon"], fakeDeafen:[9322, "HeadphonesSlashIcon"], translate:[9628, "LanguageIcon"], gestures:[9528, "ReactionIcon"],
        quickDelete:[6980, "CircleXIcon"], jumpToTop:[11828, "ArrowLargeUpIcon"], favouriteAnything:[9891, "StarIcon"],
        freeNitro:[8765, "NitroWheelIcon"], voice:[10982, "WaveformIcon"], splitMessages:[14719, "PaperIcon"], noTyping:[11534, "KeyboardIcon"],
        picker:[10064, "AttachmentIcon"], anonFiles:[6984, "EyeSlashIcon"], pastelize:[17445, "PaintPaletteIcon"], platformIndicators:[17045, "LaptopPhoneIcon"],
        validUser:[6815, "AtIcon"], copyBios:[5971, "CopyIcon"], reviewDB:[12004, "ThumbsUpIcon"], readAll:[17821, "DoubleCheckmarkIcon"],
        hiddenChannels:[6820, "LockIcon"], systemFont:[17868, "LettersIcon"], systemEmoji:[15177, "ChatSmileIcon"],
        youBarSettings:[10750, "SettingsIcon"], quests:[14656, "QuestsIcon"],
        badges:[9451, "TrophyIcon"], userNotif:[9269, "BellIcon"], accountSwitcher:[6814, "GroupIcon"], appIcons:[6831, "AppsIcon"],
        compressUploads:[12454, "FileUpIcon"], customThemes:[17540, "EyeDropperIcon"], iconPacks:[12325, "ImageSparkleIcon"], messageHighlight:[18966, "PaintbrushThinIcon"], serverInfo:[5975, "CircleInformationIcon"], serverEdit:[10051, "PencilIcon"], fixEmbeds:[15185, "EmbedIcon"], tenorGifs:[11219, "GifIcon"], nitroThemes:[18032, "SparklesIcon"], materialYou:[17445, "PaintPaletteIcon"], hideBlocked:[10895, "ShieldIcon"], bulkDelete:[7683, "CircleCheckIcon"], experiments:[17787, "BeakerIcon"], cleanChannels:[10892, "MagicWandIcon"], noHandsfree:[13561, "HeadphonesIcon"], voiceOptions:[6826, "VoiceNormalIcon"], staffTag:[10656, "CrownIcon"], removedAlerts:[5965, "UserMinusIcon"], hideAnything:[10653, "XLargeIcon"], fullImages:[13564, "ImagesIcon"], alwaysTrust:[10895, "ShieldIcon"], noConfirmPin:[10899, "PinIcon"], clickableMentions:[6815, "AtIcon"], expandBar:[17143, "FullscreenEnterIcon"], quietReplies:[10912, "BellSlashIcon"], viewRaw:[10984, "FileIcon"], timeoutDuration:[5980, "ClockIcon"], dndBanners:[11631, "BellZIcon"], voiceDownload:[5973, "DownloadIcon"], cloneExpressions:[19129, "ImagePlusIcon"], listenAlong:[13561, "HeadphonesIcon"], backgroundMedia:[7966, "PlayIcon"], landscapeFull:[17143, "FullscreenEnterIcon"], silentLeave:[13872, "DoorExitIcon"], guildLurk:[6986, "EyeIcon"], silentEdit:[11526, "PencilSparkleIcon"], silentDelete:[5978, "TrashIcon"], localEdit:[10051, "PencilIcon"],
        hypeSquad:[14746, "HomeIcon"], customIdle:[15988, "UserClockIcon"], pauseInvites:[8931, "PauseIcon"], fastDeleteChannels:[20588, "ChannelListIcon"], mutualGroupDMs:[6814, "GroupIcon"], platformSpoof:[5963, "UserPlatformIcon"],
        cleanLinks:[5967, "LinkIcon"], hideUpsells:[18032, "SparklesIcon"], localBookmarks:[11621, "BookmarkIcon"], partialCopy:[15023, "QuoteIcon"],
        callConfirm:[9115, "PhoneCallIcon"], silentMessages:[10912, "BellSlashIcon"], messageTimestamps:[5980, "ClockIcon"], bypassGates:[6986, "EyeIcon"],
        textTransforms:[17868, "LettersIcon"], hideCosmetics:[6984, "EyeSlashIcon"], saveMediaAssets:[5973, "DownloadIcon"], roleMembers:[6814, "GroupIcon"],
        reduceAnimations:[9528, "ReactionIcon"], externalBrowser:[12505, "LinkExternalSmallIcon"],
        unlockStreamQuality:[9590, "ScreenIcon"], unlockSpotifyFree:[18385, "SpotifyNeutralIcon"], noVoiceCancel:[12665, "MicrophoneIcon"], unlockSoundboard:[13559, "SoundboardIcon"],
        whoReacted:[9528, "ReactionIcon"], bypassSlowmode:[12198, "TimerIcon"], typingNames:[11534, "KeyboardIcon"], hideSystemMessages:[10895, "ShieldIcon"],
        quickBlockIgnore:[6980, "CircleXIcon"], skipOnboarding:[7683, "CircleCheckIcon"], alwaysDeveloperMode:[11485, "IdIcon"], disableStickerAutopreview:[10965, "StickerIcon"],
        performanceBoost:[12323, "SpeedometerIcon"], pinDMs:[10899, "PinIcon"], creationDate:[5980, "ClockIcon"], copyEmbeds:[15185, "EmbedIcon"],
        revealMaskedLinks:[5967, "LinkIcon"], confirmReactions:[9528, "ReactionIcon"], keywordAlerts:[9269, "BellIcon"], cleanComposer:[11534, "KeyboardIcon"],
        friendInvites:[5961, "UserPlusIcon"], quoteForward:[5969, "SendMessageIcon"], copyProfileDetails:[10686, "UserCircleIcon"], friendConfirm:[10895, "ShieldIcon"],
        showMeYourName:[6815, "AtIcon"], permissionsViewer:[10895, "ShieldIcon"], reverseImageSearch:[7422, "MagnifyingGlassIcon"],
        callTimer:[5980, "ClockIcon"], memberCount:[6814, "GroupIcon"], voiceChannelStatus:[6826, "VoiceNormalIcon"], openSpotifyInApp:[18385, "SpotifyNeutralIcon"],
        startupTimings:[12323, "SpeedometerIcon"],
        customRPC:[7924, "GameControllerIcon"], textMacros:[11534, "KeyboardIcon"], autoVoiceMute:[12665, "MicrophoneIcon"],
        voiceLogger:[6826, "VoiceNormalIcon"], forceKrisp:[10982, "WaveformIcon"],
        inAppBranding:[17445, "PaintPaletteIcon"], statusPresets:[15177, "ChatSmileIcon"], keepScreenAwake:[9590, "ScreenIcon"],
        autoMuteNewGuilds:[10912, "BellSlashIcon"], translateOutgoing:[9628, "LanguageIcon"], saveExpressions:[5973, "DownloadIcon"],
        spotifyShare:[18385, "SpotifyNeutralIcon"], expandBios:[17143, "FullscreenEnterIcon"], autoSpoilerUploads:[6984, "EyeSlashIcon"],
        noteIndicators:[10984, "FileIcon"], recentChannels:[5980, "ClockIcon"], callVibration:[9269, "BellIcon"],
        charCounter:[17868, "LettersIcon"], persistentDrafts:[10051, "PencilIcon"], privacyQuickPanel:[10895, "ShieldIcon"],
        amoledPreset:[17540, "EyeDropperIcon"], quietHours:[11631, "BellZIcon"], shareAsQuote:[15023, "QuoteIcon"],
        voiceVolumeBoost:[6826, "VoiceNormalIcon"],
        voiceSleepTimer:[5980, "ClockIcon"], copyCodeBlocks:[10984, "FileIcon"],
        messageLinkPreview:[5967, "LinkIcon"], favoriteChannels:[9891, "StarIcon"], serverEmojiBrowser:[15177, "ChatSmileIcon"], achievements:[9451, "TrophyIcon"],
        wordFilter:[10895, "ShieldIcon"], unreadJump:[9269, "BellIcon"], quickReplies:[6796, "ChatIcon"], invitePreview:[5975, "CircleInformationIcon"], smoothAnimations:[18032, "SparklesIcon"],
        chatExport:[5973, "DownloadIcon"], cleanUsernames:[12436, "UserIcon"], localNicknames:[10051, "PencilIcon"], userTimezones:[5980, "ClockIcon"],
        guardLeaveGroup:[10895, "ShieldIcon"], noBandwidthKick:[6826, "VoiceNormalIcon"], messageReminders:[9269, "BellIcon"], timestampBuilder:[5980, "ClockIcon"],
        customWallpaper:[6812, "ImageIcon"], customAddons:[19818, "PuzzlePieceIcon"],
        linkShortener:[5967, "LinkIcon"], questRewardsBadge:[12617, "GiftIcon"], stickerConfirm:[10965, "StickerIcon"],
        inviteConfirm:[10895, "ShieldIcon"], noSwipeToReply:[6796, "ChatIcon"], noAutoEmoji:[15177, "ChatSmileIcon"],
        imageEditor:[6812, "ImageIcon"],
        betterMessageMenu:[18032, "SparklesIcon"], betterMediaViewer:[6812, "ImageIcon"],
        betterComposer:[11534, "KeyboardIcon"], betterProfile:[10686, "UserCircleIcon"], betterVoicePanel:[6826, "VoiceNormalIcon"],
        betterChannelMenu:[20588, "ChannelListIcon"], betterServerMenu:[14746, "HomeIcon"], betterSettingsNav:[18032, "SparklesIcon"],
        forceMobileNotifications:[9269, "BellIcon"], aiReply:[18032, "SparklesIcon"],
        voiceSpeed:[6826, "VoiceNormalIcon"], voiceChanger:[18032, "SparklesIcon"],
        undoSend:[5980, "ClockIcon"], exifStrip:[6812, "ImageIcon"],
        bettercordLock:[10895, "ShieldIcon"], dynamicPill:[18032, "SparklesIcon"],
        netInspector:[19818, "PuzzlePieceIcon"], storageManager:[10984, "FileIcon"],
        autoRetrySend:[13157, "ArrowsUpDownIcon"], quickEditLast:[10051, "PencilIcon"],
        channelSummaries:[18032, "SparklesIcon"], losslessUploadV2:[6812, "ImageIcon"],
        soundmojiUnlock:[9269, "BellIcon"], superReactionsUx:[18032, "SparklesIcon"],
        mediaVoiceExperiments:[12323, "SpeedometerIcon"], scamLinkWarnings:[10895, "ShieldIcon"],
        sendGuards:[10895, "ShieldIcon"], stripHiddenChars:[17764, "WrenchIcon"],
        chatMicroTools:[17764, "WrenchIcon"], toneIndicators:[11534, "KeyboardIcon"],
        readMoreCollapse:[5975, "CircleInformationIcon"], betterForwards:[13157, "ArrowsUpDownIcon"],
        betterSessions:[17045, "LaptopPhoneIcon"], showPronouns:[12436, "UserIcon"],
        betterPolls:[19818, "PuzzlePieceIcon"], typingSpoofer:[8104, "WarningIcon"],
        alwaysOnline:[8104, "WarningIcon"], autoReact:[8104, "WarningIcon"]};
    const bcIcons = new Map();
    function bcIcon(id, name, fallback) {
        const slot = id + ":" + name;
        if (bcIcons.has(slot)) return bcIcons.get(slot);
        let found;
        function BettercordIcon(props) {
            const Icon = found || (found = inspectedExport(id, name)) || fallback;
            return Icon ? el(Icon, props) : null;
        }
        bcIcons.set(slot, BettercordIcon);
        return BettercordIcon;
    }
    const REPO = "https://github.com/Kevz-ozz/Bettercord-Patches";
    function openLink(url) {
        try { if (RN && RN.Linking && typeof RN.Linking.openURL === "function") RN.Linking.openURL(url).catch(() => {}); } catch (_) { void _; }
    }
    // "5 of 26 features on": main switches only, and only the features that were patched in.
    function featureSummary() {
        const keys = Object.keys(FEATURE_ICONS).filter(key => features[key]);
        const on = keys.filter(key => settings[key]).length;
        return keys.length ? tr("{on} of {total} features on. Turn them on or off in Features.", {on, total:keys.length}) : tr("No features were patched in.");
    }
    function safeRequire(id) {
        try { return typeof global.__r === "function" ? global.__r(id) : null; } catch (_) { return null; }
    }
    function isClassComponent(fn) {
        if (typeof fn !== "function") return false;
        try {
            if (fn.prototype && fn.prototype.isReactComponent) return true;
            return /^\s*class\b/.test(Function.prototype.toString.call(fn));
        } catch (_) { return false; }
    }
    // Read-only passive cache lookup: returns exports ONLY for modules already initialized via Bettercord's
    // define wrapper. Never invoke Metro's clear() hook (which wipes all registered modules) or require().
    const capturedModules = new Map();
    function initializedModule(id) {
        try {
            const m = capturedModules.get(id);
            if (!m) return null;
            const desc = Object.getOwnPropertyDescriptor(m, "exports");
            if (desc && desc.get) return null;
            return m.exports || null;
        } catch (_) { return null; }
    }
    // #55 Project Phoenix bridge (opt-in via settings.betaFeatures, off by default on 357.17).
    // Strictly read-only: NEVER calls global.__r, require, safeRequire, or inspectedExport.
    const phoenixBridge = {
        launchStateMod: null,
        phoenixActive: false,
        fallbackActive: false,
        lastProbe: null,
        _probing: false,
        probe(force) {
            if (this._probing) return this.lastProbe;
            if (!force && this.lastProbe && Date.now() - this.lastProbe.ts < 5000) return this.lastProbe;
            this._probing = true;
            recordBreadcrumb("lastModuleProbe", force ? "phoenix:force" : "phoenix:cache");
            try {
                let nativeState = null;
                const mod = this.launchStateMod || (this.launchStateMod = initializedModule(17960));
                if (mod && typeof mod.getPhoenixLaunchNativeState === "function") {
                    try { nativeState = mod.getPhoenixLaunchNativeState(); } catch (_) { void _; }
                }
                const cfgMod = initializedModule(16567);
                const cfg = cfgMod && cfgMod.SETTING_RENDERER_CONFIG || null;
                const listMod = !SettingsList ? initializedModule(16752) : null;
                const list = SettingsList || (listMod && (listMod.SettingsList || listMod.SearchableSettingsList || listMod.default)) || null;
                if (!SettingsList && list) SettingsList = list;
                const builders = initializedModule(11884);
                this.phoenixActive = !!(nativeState && (nativeState.shouldLaunchPhoenix || nativeState.isPhoenixInstalled));
                this.fallbackActive = !(cfg && cfg.ACCOUNT && list && builders && typeof builders.createList === "function");
                const launchStateKeys = mod && typeof mod === "object" ? Object.keys(mod).slice(0, 30) : [];
                let nativePhoenixMod = null;
                try {
                    if (RN && RN.NativeModules && RN.NativeModules.NativePhoenixLaunchModule) {
                        nativePhoenixMod = RN.NativeModules.NativePhoenixLaunchModule;
                    } else if (RN && RN.TurboModuleRegistry && typeof RN.TurboModuleRegistry.get === "function") {
                        nativePhoenixMod = RN.TurboModuleRegistry.get("NativePhoenixLaunchModule");
                    }
                } catch (_) { void _; }
                let nativeConstants = null;
                try {
                    if (nativePhoenixMod && typeof nativePhoenixMod.getConstants === "function") {
                        const rawC = nativePhoenixMod.getConstants();
                        if (rawC && typeof rawC === "object") {
                            nativeConstants = {};
                            const ck = Object.keys(rawC).slice(0, 20);
                            for (let i = 0; i < ck.length; i++) {
                                const k = ck[i], v = rawC[k];
                                if (typeof v === "boolean" || typeof v === "number" || typeof v === "string") {
                                    nativeConstants[k] = typeof v === "string" ? v.slice(0, 80) : v;
                                }
                            }
                        }
                    }
                } catch (_) { void _; }
                let isLibdiscoreInit = null;
                const phoenixModules = [];
                if (force) {
                    try {
                        if (typeof global.isLibdiscoreInitialized === "boolean") isLibdiscoreInit = global.isLibdiscoreInitialized;
                        for (const [id, m] of capturedModules) {
                            if (phoenixModules.length >= 25) break;
                            if (!m) continue;
                            const mDesc = Object.getOwnPropertyDescriptor(m, "exports");
                            if (mDesc && mDesc.get) continue;
                            const exp = m.exports;
                                if (!exp || (typeof exp !== "object" && typeof exp !== "function")) continue;
                                let ek;
                                try { ek = Object.getOwnPropertyNames(exp); } catch (_) { continue; }
                                const hits = [];
                                for (let j = 0; j < ek.length && hits.length < 6; j++) {
                                    const propName = ek[j];
                                    if (!/phoenix|libdiscore|nativechat/i.test(propName)) continue;
                                    try {
                                        const desc = Object.getOwnPropertyDescriptor(exp, propName);
                                        if (desc && desc.get) { hits.push(propName + "(getter)"); continue; }
                                        hits.push(propName);
                                    } catch (_) { void _; }
                                }
                            if (hits.length) phoenixModules.push(id + ":" + hits.join(","));
                        }
                    } catch (_) { void _; }
                }
                this.lastProbe = {
                    ts: Date.now(),
                    version: DISCORD_VERSION,
                    revision,
                    phoenixActive: this.phoenixActive,
                    fallbackActive: this.fallbackActive,
                    hasConfig: !!(cfg && cfg.ACCOUNT),
                    hasSettingsList: !!list,
                    hasCreateList: !!(builders && typeof builders.createList === "function"),
                    hasLaunchState: !!nativeState,
                    hasNativePhoenixModule: !!nativePhoenixMod,
                    nativeConstants: nativeConstants,
                    launchStateKeys: launchStateKeys,
                    isLibdiscoreInitialized: isLibdiscoreInit,
                    phoenixModules: phoenixModules,
                    nativeState: nativeState || null
                };
                return this.lastProbe;
            } catch (e) {
                dlog("W", "phoenix", e);
                return this.lastProbe;
            } finally {
                this._probing = false;
            }
        },
        runtimeKind() {
            const p = this.lastProbe || this.probe(false);
            if (!p) return "unknown";
            if (p.phoenixActive) return "phoenix";
            if (p.hasConfig && p.hasSettingsList && p.hasCreateList) return "classic";
            if (p.fallbackActive) return "classic-fallback";
            return "unknown";
        },
        capabilities() {
            const p = this.lastProbe || this.probe(false);
            return {
                kind: this.runtimeKind(),
                phoenixActive: !!(p && p.phoenixActive),
                fallbackActive: !!(p && p.fallbackActive),
                hasSettingsConfig: !!(p && p.hasConfig),
                hasSettingsList: !!(p && p.hasSettingsList),
                hasCreateList: !!(p && p.hasCreateList),
                hasLaunchState: !!(p && p.hasLaunchState),
                hasNativePhoenixModule: !!(p && p.hasNativePhoenixModule),
                isLibdiscoreInitialized: p ? p.isLibdiscoreInitialized : null,
                phoenixSwitchReady: !!(p && p.nativeConstants && (p.nativeConstants.isPhoenixSwitchReady || p.nativeConstants.AUTO_UPDATER_PHOENIX_SWITCH_READY)),
                phoenixSessionImport: !!(p && p.nativeConstants && p.nativeConstants.PHOENIX_SESSION_IMPORT_STATE),
                phoenixRolloutForced: !!(p && p.nativeConstants && p.nativeConstants.useIsPhoenixRolloutForced)
            };
        },
        phoenixNoticeText() {
            const c = this.capabilities();
            if (!c.phoenixActive) return "";
            const parts = ["Project Phoenix UI is active — classic React Native Bettercord screens cannot mount in this mode."];
            if (c.phoenixSwitchReady) parts.push("Switch flag detected.");
            parts.push("Share phoenix_diag.txt from Troubleshooting to help map Phoenix support.");
            return parts.join(" ");
        },
        logSnapshot(reason) {
            try {
                const p = this.probe(true);
                if (!p) return null;
                dlog("I", "phoenix", (reason || "snapshot") + " " + JSON.stringify({
                    caps: this.capabilities(),
                    nativeConstants: p.nativeConstants,
                    launchStateKeys: p.launchStateKeys,
                    phoenixModules: p.phoenixModules
                }));
                return p;
            } catch (e) {
                dlog("W", "phoenix", "logSnapshot: " + dlogText(e));
                return null;
            }
        },
        findByProps(reqProps, rejectProps) {
            if (!Array.isArray(reqProps) || !reqProps.length) return null;
            const rejected = Array.isArray(rejectProps) ? rejectProps : [];
            const matches = obj => {
                if (!obj || (typeof obj !== "object" && typeof obj !== "function")) return false;
                for (let i = 0; i < rejected.length; i++) if (rejected[i] in obj) return false;
                for (let i = 0; i < reqProps.length; i++) if (!(reqProps[i] in obj)) return false;
                return true;
            };
            const check = exp => {
                if (matches(exp)) return exp;
                if (exp && matches(exp.default)) return exp.default;
                return null;
            };
            try {
                for (const [, mod] of capturedModules) {
                    if (!mod) continue;
                    const mDesc = Object.getOwnPropertyDescriptor(mod, "exports");
                    if (mDesc && mDesc.get) continue;
                    const hit = check(mod.exports);
                    if (hit) return hit;
                }
            } catch (e) { dlog("W", "phoenix", "findByProps cache: " + dlogText(e)); }
            return null;
        }
    };
    function resolveSettingsList() {
        let list = inspectedExport(16752, "SettingsList");
        if (!list) {
            const mod = safeRequire(16752);
            if (mod) list = mod.SettingsList || mod.SearchableSettingsList || mod.default || null;
        }
        return list || null;
    }
    function resolveSettingsConfig(exports) {
        if (!exports || typeof exports !== "object") return null;
        if (exports.SETTING_RENDERER_CONFIG && exports.SETTING_RENDERER_CONFIG.ACCOUNT) return exports.SETTING_RENDERER_CONFIG;
        if (exports.default && exports.default.ACCOUNT) return exports.default;
        return exports.SETTING_RENDERER_CONFIG || null;
    }
    function settingsPage(sections) {
        const node = { type: "list", sections };
        return function BettercordSettingsPage() {
            const List = SettingsList || (SettingsList = resolveSettingsList());
            return React && List ? el(List, { node }) : null;
        };
    }
    // Features list search (#68): every row is found by its title, its description, its page's title, its group and the
    // names of the options on its page, in the language Bettercord is shown in and in English, ignoring case and accents.
    const FEATURE_KEYWORDS = {hideAnything:["Removal mode", "Message menu", "Quick reactions", "Voice message button", "Video call button", "Message requests", "Add Friends button", "New message button", "Quests banner", "Attach menu", "Polls", "Photos"], systemFont:["Import a font", "Font file"], systemEmoji:["Import an emoji font", "Emoji font"], noDelete:["Show edit history", "Keep after restarting", "Color", "Brightness", "Keep up to", "No limit", "Message log", "What to log", "Dismiss message", "Remove edit history"], translate:["Show the original language", "Show the original text", "Another language", "How you ask", "Top bar", "Message menu", "Don't translate"],
        freeNitro:["Emojis", "Stickers", "Short links"], pastelize:["Replace role colors", "Color message text"],
        platformIndicators:["In DMs", "In lists", "On profiles", "Hide the phone badge"], reviewDB:["Show the be-respectful note"],
        userNotif:["Change status", "Start typing", "Send a message", "Phone notifications", "Activity log", "What to log"], accountSwitcher:["Button on the profile bar", "Add account", "Create a new account", "Export accounts", "Import accounts", "Notifications from every account", "Same theme on every account"],
        hiddenChannels:["Show its details"], serverEdit:["Edit locally", "Name", "Icon", "Server icon", "Choose from your phone", "Use a link"], serverInfo:["Look up friends in the server", "Boosts", "Owner", "Server ID"], customThemes:["Show theme background image", "Browse Revenge themes"],
        messageHighlight:["Brightness", "Left bar width"], iconPacks:["Rosiecord", "Plumpy", "Iconsax", "Material", "MD3", "Solar", "Deco", "Themes+", "Follow theme's icon pack"],
        fixEmbeds:["Remove tracking from links", "X (Twitter)", "Twitter", "Instagram", "TikTok", "Reddit", "Bluesky", "Threads", "Tumblr", "Facebook", "Mastodon", "YouTube", "Twitch", "Spotify", "pixiv", "Bilibili", "DeviantArt", "Fur Affinity", "Pinterest", "PTT",
            "FxTwitter", "vxTwitter", "fxtumblr", "Dark Tumblr posts", "embed", "Imgur", "Newgrounds",
            "Post style", "Translate posts", "Full post", "Media", "Text", "File", "Translate", "Gallery", "Service", "Settings", "Dark posts"], tenorGifs:["Tenor", "GIF", "GIFs", "Klipy", "GIFs from", "Only Tenor"],
        hideBlocked:["Blocked messages", "Ignored messages", "Replies to them", "Remove blocked users", "RemoveBlockedUsers", "Close their DM", "blocked", "ignored", "replies"],
        anonFiles:["File names", "Random name", "Privacy", "Rename"],
        staffTag:["Owner", "Admin", "Manager", "Mod", "Crown", "Staff", "Moderator", "Tags", "Staff tags", "StaffTag", "Label", "Badge"],
        alwaysTrust:["AlwaysTrust", "Always Trust", "Leaving Discord", "Untrusted domain", "Suspicious file", "Dangerous download", "Links", "Downloads"],
        noConfirmPin:["NoConfirmPin", "Pin", "Unpin", "Pinned messages"],
        listenAlong:["Listen along", "Spotify", "Music", "Friends", "Profile", "Sync"],
        clickableMentions:["ClickableMentions", "Mentions", "Profile", "Message bar"],
        expandBar:["Expand", "Collapse", "Message bar", "Composer", "Text box", "Text field", "Tall", "Bigger", "Resize", "Long message", "Arrows"],
        silentLeave:["SilentLeave", "Silent leave", "Group DM", "Leave group"],
        silentEdit:["Silent edit", "Edited", "(edited)", "Edit message", "No edit mark"],
        silentDelete:["Silent delete", "Anti log", "Message logger", "Delete without logs"],
        localEdit:["Local edit", "Edit locally", "Fake message", "Edit other people's messages"],
        hypeSquad:["HypeSquad", "House", "Bravery", "Brilliance", "Balance", "Badge"],
        customIdle:["Custom idle", "Idle", "AFK", "Away", "Idle timeout", "Status"],
        pauseInvites:["Pause invites", "Invites", "Lock invites", "Raid", "Security"],
        fastDeleteChannels:["Delete channel", "Fast delete", "Remove channel", "Skip confirmation"],
        mutualGroupDMs:["Mutual group DMs", "Shared groups", "Mutual groups", "Group chats"],
        backgroundMedia:["Background", "Picture in picture", "PiP", "Voice messages", "Audio", "Videos", "Lock screen", "Notification", "Screen off", "Skip buttons", "Bluetooth"],
        platformSpoof:["Platform spoof", "Device", "Mobile", "Desktop", "Web", "Console", "Fake platform"],
        guildLurk:["GuildLurk", "Guild lurk", "Lurk", "Lurker", "Preview", "Invite link", "Server ID"],
        timeoutDuration:["Timeout", "Timed out", "Muted", "Mute", "Communication disabled", "Moderation", "ShowTimeoutDuration"],
        cloneExpressions:["Clone", "Copy", "Steal", "Emoji", "Emojis", "Sticker", "Stickers", "Expressions", "ExpressionCloner", "Add to a server"],
        voiceDownload:["Voice message", "Voice messages", "Download", "Save", "Audio", "Recording", "VoiceDownload"],
        dndBanners:["Do Not Disturb", "DND", "Banner", "Banners", "In-app notifications", "Pop-up", "Focus"],
        landscapeFull:["Landscape", "Sideways", "Rotate", "Full screen", "Sidebar", "Channel list"],
        compressUploads:["Compress", "Compression", "Shrink", "Smaller", "Resize", "File size", "Too big", "Too large", "Upload limit", "Size limit", "Nitro", "Video", "Photo", "Audio", "Attachments"],
        viewRaw:["Raw", "JSON", "Data", "Developer", "Inspect", "Debug", "ID", "IDs", "Message", "Channel", "Thread", "Forum", "Server", "User", "Role", "Copy", "ViewRaw"],
        quietReplies:["Ping", "Pings", "Mention", "Mentions", "Reply", "Replies", "@ ON", "@ OFF", "Notification", "Servers", "Group DMs", "When they mentioned you", "Silent replies", "No ping"],
        fullImages:["High-res profile pictures", "HighResProfileImages", "Avatars", "Profile pictures", "Banners", "Uncompressed", "Uncompressed images", "Original", "Full quality", "Lossless", "Compression", "Blurry", "Thumbnail", "Resolution", "Pictures", "Photos"],
        removedAlerts:["Removed", "Unfriend", "Friend", "Kicked", "Banned", "Server", "Left", "Alert", "Notifier", "Relationship", "Connection", "Removed connection alerts", "Relationship notifier", "Notify"],
        cleanChannels:["Emoji", "Symbols and dividers", "Fancy letters", "Spaces instead of dashes", "Spaces in channel names", "general chat", "Categories", "Channel names", "Decorations"],
        experiments:["Dev Tools", "Experiments", "Experiment", "Developer", "Staff"],
        noHandsfree:["Bluetooth", "Headphones", "Hands-free", "Calls", "Voice channels", "Microphone"],
        voiceOptions:["Soundboard", "Goodbye sound", "Call volume", "Chime volume", "Mute everyone", "Speaker", "Earpiece", "Bluetooth", "Wired headset", "Headphones", "Output", "Join chime", "Leave chime", "Voice channels", "Notification", "Mute"],
        fakeDeafen:["Deafen", "Fake deafen", "Headphones", "Calls", "Voice channels", "Microphone"],
        bulkDelete:["Select Messages", "Select all", "Delete", "Clear kept deleted messages", "Include kept deleted messages", "Ask before deleting"],
        badges:["Game time", "Unique games", "Switch games every", "Games at once", "Add hours now", "Advanced", "Hours Played", "Unique Games Played", "Years Active", "Personalization"],
        cleanLinks:["Tracking", "Clean links", "utm_source", "fbclid", "gclid", "si", "igsh", "Privacy", "Clipboard", "URL"],
        hideUpsells:["Nitro", "Upsell", "Shop", "Super reaction", "Server cap", "Ad", "Promo", "Banner"],
        localBookmarks:["Bookmark", "Bookmarks", "Saved messages", "Save message", "For later", "Jump to message"],
        partialCopy:["Copy part", "Quote", "Selective copy", "Partial copy", "Markdown quote", "Draft"],
        callConfirm:["Call", "Confirm call", "Voice call", "Video call", "Accidental call"],
        silentMessages:["Silent", "@silent", "No notification", "Quiet message", "Suppress notifications"],
        messageTimestamps:["Timestamps", "Seconds", "Exact time", "Edited time", "Clock"],
        bypassGates:["NSFW", "Age gate", "Spoiler", "Unblur", "Reveal spoilers", "Sensitive media"],
        textTransforms:["Mock", "Spongebob", "Leet", "Spoiler text", "Transform", "Uppercase"],
        hideCosmetics:["Avatar decoration", "Profile effect", "Nameplate", "Clan tag", "Server tag", "Declutter"],
        saveMediaAssets:["Save avatar", "Download banner", "Server icon", "Profile picture", "High res"],
        roleMembers:["Roles", "Role members", "Role color", "Copy role ID", "Hex color"],
        reduceAnimations:["Burst reactions", "Super reactions", "Lottie", "Typing animation", "Performance", "Lag"],
        externalBrowser:["External browser", "Chrome", "Custom tabs", "In-app browser", "Open links"],
        unlockStreamQuality:["1080p", "60fps", "Source", "Stream", "Screen share", "Cant stream", "Screenshare", "Nitro stream"],
        unlockSpotifyFree:["Spotify", "Listen along", "Free Spotify", "Premium"],
        noVoiceCancel:["Voice note", "Voice message", "Cancel", "Lock recording", "Microphone"],
        unlockSoundboard:["Soundboard", "Sounds", "Cross server", "Voice channel"],
        whoReacted:["Reactions", "Reactors", "Who reacted", "Emoji reactions"],
        bypassSlowmode:["Slowmode", "Cooldown", "Timer", "Composer"],
        typingNames:["Typing", "Several people", "Typing indicator", "Usernames"],
        hideSystemMessages:["System messages", "Welcome", "Boost", "Pin", "Thread", "Poll"],
        quickBlockIgnore:["Block", "Ignore", "Skip confirmation", "Instant block"],
        skipOnboarding:["Onboarding", "Quiz", "Community", "Channels and roles"],
        alwaysDeveloperMode:["Developer Mode", "Copy ID", "Mention", "Message link"],
        disableStickerAutopreview:["Stickers", "Freeze", "Lottie", "Animation", "Battery"],
        performanceBoost:["Lag", "Speed", "FPS", "RAM", "Memory", "Cache", "Slow", "Performance"],
        showMeYourName:["Username", "Nickname", "Display name", "Handle", "Chat name"],
        permissionsViewer:["Permissions", "Roles", "Admin", "Mod", "Bitflags", "Access"],
        reverseImageSearch:["Reverse image", "Google Lens", "SauceNAO", "TinEye", "IQDB", "Yandex", "Source"],
        callTimer:["Call timer", "Duration", "Voice timer", "Elapsed", "Call length"],
        memberCount:["Members", "Online count", "Server members", "Member count"],
        voiceChannelStatus:["Voice status", "Channel status", "VC status", "Voice panel"],
        openSpotifyInApp:["Spotify", "Spotify app", "Spotify link", "Open in Spotify"],
        startupTimings:["Startup", "Cold start", "Benchmark", "Profiler", "Hermes", "Heap", "GC", "RAM"],
        customRPC:["RPC", "Rich Presence", "Custom status", "Playing", "Streaming", "Listening", "Watching", "Competing", "Activity", "Buttons", "Images", "Party", "Profiles"],
        textMacros:["Macros", "Shortcuts", "Shrug", "Tableflip", "Lenny", "Timestamps", "/ts", "Emoticons", "Snippets"],
        autoVoiceMute:["Auto mute", "Auto deafen", "Voice join", "Mic", "Microphone", "Voice channel"],
        voiceLogger:["Voice logger", "Join", "Leave", "Voice alerts", "Voice activity", "Call log"],
        forceKrisp:["Krisp", "Fullband", "Noise cancellation", "Voice quality", "Microphone", "Audio"],
        inAppBranding:["Branding", "Custom name", "Wordmark", "Hub title", "Composer placeholder", "Settings label"],
        statusPresets:["Custom status", "Status presets", "Online", "Idle", "DND", "Invisible", "Quick status"],
        keepScreenAwake:["Wake lock", "Screen on", "Keep awake", "Voice call", "Stream", "Timeout"],
        autoMuteNewGuilds:["Auto mute", "New server", "Suppress everyone", "Role pings", "Guild notifications"],
        translateOutgoing:["Translate", "Send translated", "Outgoing", "/tr", "Language", "Google Translate"],
        saveExpressions:["Save emoji", "Save sticker", "Download emoji", "Download sticker", "CDN link"],
        spotifyShare:["Spotify", "Album cover", "Track link", "Song", "Artist", "Listening"],
        expandBios:["Bio", "About me", "Expand bio", "View full bio", "Profile bio"],
        autoSpoilerUploads:["Spoiler", "Auto spoiler", "NSFW upload", "Blur attachments", "Media uploads"],
        noteIndicators:["Notes", "User note", "Note badge", "Personal note", "Profile note"],
        recentChannels:["Recent chats", "Recent channels", "Quick switcher", "Previous chat", "History"],
        callVibration:["Vibrate", "Haptics", "Call connect", "Voice vibration", "Join alert"],
        charCounter:["Character counter", "Length", "2000", "4000", "Limit", "Word count", "Composer"],
        persistentDrafts:["Drafts", "Unsent", "Save draft", "Restore draft", "Restart", "Persistent"],
        privacyQuickPanel:["Privacy", "Stealth", "Invisible", "Activity status", "Hide typing", "Quick toggles"],
        amoledPreset:["AMOLED", "OLED", "Pitch black", "Pure black", "Dark theme", "#000000"],
        quietHours:["Quiet hours", "Schedule", "Night mode", "Silence", "Mute notifications", "Do not disturb"],
        shareAsQuote:["Share quote", "Share message", "Android share", "Quote", "Export message"],
        voiceVolumeBoost:["Volume boost", "400%", "500%", "Loud", "Gain", "Voice slider", "User volume"],
        voiceSleepTimer:["Sleep timer", "Auto disconnect", "Bedtime", "Call timer", "Voice leave"],
        copyCodeBlocks:["Code block", "Snippet", "Markdown", "Copy code", "Syntax"],
        messageLinkPreview:["Message link", "Jump link", "Link preview", "Channel link", "Quoted link"],
        favoriteChannels:["Favorite channels", "Star channel", "Quick channel", "Bookmarks", "Jump"],
        achievements:["Achievements", "Achivement", "Achivements", "Trophy", "Stats", "Milestones", "Revenge", "ilickft", "Badges"],
        wordFilter:["Word filter", "Spoiler", "Spam", "Block words", "Regex", "Mute words", "Filter"],
        unreadJump:["Unread", "Mentions", "Inbox", "Notifications", "Jump", "Pings"],
        quickReplies:["Quick reply", "Snippets", "Templates", "Macros", "Reply", "Saved replies"],
        invitePreview:["Invite", "Inspect invite", "discord.gg", "Server preview", "Member count"],
        smoothAnimations:["Animations", "Smooth", "Snappy", "Speed", "FPS", "Transitions", "Spring", "Duration"],
        serverEmojiBrowser:["Server emojis", "Server stickers", "Emoji browser", "Save all emojis", "Guild emojis"],
        chatExport:["Export", "Transcript", "Save chat", "HTML", "TXT", "Backup", "Download"],
        cleanUsernames:["Clean usernames", "Clan tag", "Server tag", "Flair", "Badge", "Nameplate"],
        localNicknames:["Nickname", "Alias", "Rename", "Local name", "Contact name"],
        userTimezones:["Timezone", "Local time", "UTC", "Clock", "Time zone"],
        guardLeaveGroup:["Leave group", "Confirm", "Group DM", "Accidental leave"],
        noBandwidthKick:["Idle", "AFK", "Bandwidth", "Voice kick", "Stay connected", "Disconnect"],
        messageReminders:["Reminder", "Remind me", "Snooze", "Schedule", "Later", "Alarm"],
        timestampBuilder:["Timestamp", "Dynamic time", "Unix", "<t:", "Countdown", "Relative time"],
        customWallpaper:["Wallpaper", "Background", "Image", "Photo", "Blur", "Brightness", "Channel wallpaper", "Chat background"],
        customAddons:["Add-ons", "Plugins", "External", "Custom script", "JS", "Import plugin", "Community"],
        linkShortener:["Shorten", "Link shortener", "TinyURL", "is.gd", "v.gd", "Bitly", "Short URL"],
        questRewardsBadge:["Quest", "Quests", "Rewards", "Orbs", "Decorations", "Badge", "Active quests"],
        stickerConfirm:["Sticker", "Confirm sticker", "Accidental sticker", "Send sticker"],
        inviteConfirm:["Invite", "Confirm invite", "Join server", "Accidental join"],
        noSwipeToReply:["Swipe", "Swipe to reply", "Gesture", "Swipe left", "Reply swipe"],
        noAutoEmoji:["Emoji", "Auto emoji", "Emoticon", "Smiley", ":)", "Convert emoji"],
        imageEditor:["Image editor", "Crop", "Rotate", "Draw", "Blur", "Censor", "Pixelate", "Sticker", "Redact", "Filter", "Contrast", "Saturation"],
        betterMessageMenu:["Message menu", "Context menu", "Action sheet", "Hold message", "Better menu", "Quick actions"],
        betterMediaViewer:["Media viewer", "Photo viewer", "Video viewer", "Save media", "Download", "Inspect image"],
        betterComposer:["Composer", "Quick bar", "Formatting", "Bold", "Italic", "Spoiler", "Toolbar", "Undo draft"],
        betterProfile:["Profile", "User profile", "Badges", "Copy ID", "Mutuals", "Better profile"],
        betterVoicePanel:["Voice panel", "Call controls", "Bitrate", "Speaker", "Voice chat"],
        betterChannelMenu:["Channel menu", "Channel tools", "Jump to top", "Channel ID"],
        betterServerMenu:["Server menu", "Guild menu", "Server ID", "Server icon", "Invite"],
        betterSettingsNav:["Settings", "Tabs", "Categories", "Hub", "Quick jump", "Navigation", "Search"],
        forceMobileNotifications:["Notifications", "Push", "Local push", "Alerts", "Devices", "Session", "Keepalive", "Cooldown"],
        aiReply:["AI", "Gemini", "Nano", "Gemini Nano", "On-device AI", "Ollama", "Local AI", "Draft", "Reply", "Summarize", "TL;DR", "Translate", "Rewrite", "Polish", "Assistant", "Smart search", "Beta Identity", "Speaker", "Context"],
        voiceSpeed:["Voice speed", "Playback speed", "1.5x", "2x", "Voice note", "Audio speed", "Fast forward"],
        voiceChanger:["Voice changer", "Pitch", "Deep voice", "Chipmunk", "Robot", "Radio", "Studio", "DSP", "EQ", "Mic"],
        undoSend:["Undo send", "Delay send", "Cancel send", "Countdown", "Hold message", "Oops"],
        exifStrip:["EXIF", "Metadata", "GPS", "Privacy", "Strip", "JPEG", "Camera", "Location"],
        bettercordLock:["Lock", "Biometric", "Fingerprint", "PIN", "Passcode", "Security", "App lock", "Face unlock"],
        dynamicPill:["Dynamic island", "Status pill", "Floating pill", "Call pill", "Overlay", "Timer"],
        netInspector:["Network", "HTTP", "Request", "Inspector", "API", "Socket", "Debug", "Status code", "JSON"],
        storageManager:["Storage", "Cache", "Size", "Clean", "Clear", "Buffer", "Disk", "Space", "Memory"],
        autoRetrySend:["Retry", "Queue", "Offline", "429", "Failed send", "Resend", "Backoff"],
        quickEditLast:["Edit last", "Quick edit", "Composer", "Up arrow", "Previous message"],
        channelSummaries:["Summary", "Digest", "Recap", "AI summary", "Catch up"],
        losslessUploadV2:["Lossless", "Full quality", "Photo", "PNG", "Upload"],
        soundmojiUnlock:["Soundmoji", "Soundpack", "Holiday", "Notification sound", "Audio"],
        superReactionsUx:["Super reaction", "Burst", "Reaction", "Nag", "Upsell"],
        mediaVoiceExperiments:["AV1", "Voice in threads", "Stage video", "Video perf"],
        scamLinkWarnings:["Phishing", "Scam", "Fake link", "dlscord", "Safety", "Punycode"],
        sendGuards:["Token", "Secret", "API key", "Leak", "JWT", "Password"],
        stripHiddenChars:["Zero width", "Invisible", "Unicode", "Bidi", "Hidden char"],
        chatMicroTools:["Calculator", "Dice", "Base64", "Hex", "ROT13", "Convert", "Units"],
        toneIndicators:["Tone", "/s", "/j", "/hj", "/gen", "/srs", "Sarcasm"],
        readMoreCollapse:["Collapse", "Wall of text", "Read more", "Long message", "Fold"],
        betterForwards:["Forward", "Origin", "Source", "Share"],
        betterSessions:["Devices", "Sessions", "Label", "Nickname", "Signed in"],
        showPronouns:["Pronouns", "He", "She", "They", "Profile"],
        betterPolls:["Poll", "Votes", "Leader", "Countdown", "Percent"],
        typingSpoofer:["Typing", "Spoof", "Fake typing", "Risk", "Test"],
        alwaysOnline:["Online", "Anti idle", "Presence", "Risk", "Test"],
        autoReact:["Auto react", "Emoji", "Rule", "Cooldown", "Risk", "Test"],
        appIcons:["App icon", "Logo", "Launcher", "Nitro"],
        cleanComposer:["Composer", "Clean", "Gift button", "Apps button", "Toolbar"],
        confirmReactions:["Reaction", "Confirm", "Accidental", "Emoji"],
        copyBios:["Bio", "Copy", "Profile", "About me"],
        copyEmbeds:["Embed", "Copy", "Bot", "Webhook"],
        copyProfileDetails:["Profile", "Copy", "ID", "Username", "Connections"],
        creationDate:["Created", "Account age", "Join date", "Friend since"],
        favouriteAnything:["Favourite", "Favorite", "Star", "GIF", "Image", "Video"],
        friendConfirm:["Friend", "Confirm", "Request", "Accidental"],
        friendInvites:["Friend invite", "Link", "Add friend"],
        gestures:["Gesture", "Double tap", "Swipe", "Reply", "Edit"],
        jumpToTop:["Jump", "Top", "First message", "Scroll"],
        keywordAlerts:["Keyword", "Alert", "Ping", "Highlight", "Watch"],
        materialYou:["Material You", "Dynamic color", "Wallpaper", "Monet", "Theme"],
        nitroThemes:["Nitro theme", "Gradient", "Color theme", "Appearance"],
        noTyping:["Hide typing", "Invisible typing", "Silent typing", "Privacy"],
        picker:["File size", "Picker", "Attach", "Photo", "Video", "MB"],
        pinDMs:["Pin DM", "Favorite DM", "Direct message", "Top"],
        quests:["Quest", "Reward", "Orbs", "Video quest", "Play quest"],
        quickDelete:["Quick delete", "Skip confirm", "Delete fast"],
        quoteForward:["Quote", "Forward", "Share", "Copy"],
        readAll:["Read all", "Mark read", "Clear pings", "Unread"],
        revealMaskedLinks:["Masked link", "Real link", "Domain", "Phishing", "URL"],
        splitMessages:["Split", "Long message", "Character limit", "Parts"],
        validUser:["Unknown user", "Mention", "Resolve", "Name"],
        voice:["Voice message", "Audio file", "Send audio", "OGG"],
        youBarSettings:["You bar", "Shortcut", "Top bar", "Profile bar", "Button"]};
    function searchFold(text) {
        let out = String(text || "").toLowerCase();
        // Hermes has normalize only with Intl; without it, accents simply have to match.
        try { if (typeof out.normalize === "function") out = out.normalize("NFD").replace(/[\u0300-\u036f]/g, ""); } catch (_) { void _; }
        return out;
    }
    const aiSearchState = {query:"", running:false, keys:null, reasons:{}, error:""};
    function runAiFeatureSearch(rawQuery) {
        const q = String(rawQuery || featureSearch.query || "").trim();
        if (!q || aiSearchState.running) return Promise.resolve(false);
        const qWords = searchFold(q).split(/\s+/).filter(Boolean);
        const isLocalProv = (settings.aiReplyProvider || "nano") === "local";
        const scored = [], seen = new Set();
        featureSearch.rows.forEach(row => {
            if (!row || !row.key || seen.has(row.key)) return;
            seen.add(row.key);
            const kws = (FEATURE_KEYWORDS[row.key] || []).slice(0, 4).join(", ");
            const titleStr = tr(row.title || row.key);
            const blob = searchFold(row.key + " " + titleStr + " " + kws + " " + (row.hint || ""));
            let score = 0;
            for (let i = 0; i < qWords.length; i++) {
                const w = qWords[i];
                if (w.length >= 2 && blob.indexOf(w) >= 0) score += 4;
                else if (w.length >= 4 && blob.indexOf(w.slice(0, 3)) >= 0) score += 1;
            }
            scored.push({key:row.key, score, line:row.key + "|" + titleStr + (kws ? "|" + kws.slice(0, 26) : "")});
        });
        if (!scored.length) return Promise.resolve(false);
        scored.sort((a, b) => b.score - a.score);
        // Fit compact candidate catalog safely under on-device Gemini Nano prompt budget (~2100 chars) or full catalog on Cloud/Local.
        const picked = [];
        const isCloud = !isLocalProv && (settings.aiReplyProvider || "nano") !== "nano";
        let budget = isCloud ? 6500 : 2100;
        const maxRows = isCloud ? scored.length : 110;
        for (let i = 0; i < scored.length && picked.length < maxRows; i++) {
            const ln = scored[i].line.slice(0, scored[i].score > 0 ? 64 : 44);
            if (budget - ln.length < 0 && picked.length >= 24) break;
            picked.push(ln);
            budget -= ln.length + 1;
        }
        aiSearchState.query = q;
        aiSearchState.running = true;
        aiSearchState.error = "";
        featureSearch.cache = null;
        featureListChanged();
        const sysPrompt = "You find Bettercord Android Discord mod settings from queries.\n" +
            "Return up to 5 best matching keys from the list ONLY, one per line as: key | 2-5 word reason\n" +
            "No markdown or keys outside the list.";
        const userPrompt = "Query: " + q + "\n\nFeatures:\n" + picked.join("\n");
        return aiReplyInvokeEngine(sysPrompt, userPrompt, {temperature:0.2, maxTokens:160}).then(res => {
            const keys = new Set(), reasons = {}, byLower = new Map();
            seen.forEach(k => byLower.set(k.toLowerCase(), k));
            String(res && res.text || "").split(/\r?\n/).forEach(line => {
                const clean = line.replace(/^[\s*\-\d.)]+/, "").trim();
                if (!clean) return;
                const sep = clean.indexOf("|") >= 0 ? "|" : clean.indexOf(":") >= 0 ? ":" : "";
                const rawKey = (sep ? clean.slice(0, clean.indexOf(sep)) : clean.split(/\s+/)[0]).trim().replace(/[`"']/g, "");
                const matchedKey = byLower.get(rawKey.toLowerCase());
                if (!matchedKey) return;
                keys.add(matchedKey);
                if (sep) {
                    const reason = clean.slice(clean.indexOf(sep) + 1).trim().slice(0, 48);
                    if (reason) reasons[matchedKey] = reason;
                }
            });
            aiSearchState.query = q;
            aiSearchState.keys = keys;
            aiSearchState.reasons = reasons;
            aiSearchState.running = false;
            aiSearchState.error = keys.size ? "" : tr("No matching features found by AI.");
            featureSearch.cache = null;
            featureListChanged();
            return keys.size > 0;
        }).catch(err => {
            aiSearchState.running = false;
            aiSearchState.error = String(err && err.message || err).slice(0, 120);
            featureSearch.cache = null;
            featureListChanged();
            return false;
        });
    }
    function featureMatches(query) {
        const aiActive = !!(aiSearchState.query && searchFold(aiSearchState.query) === searchFold(query) && aiSearchState.keys && aiSearchState.keys.size);
        const key = query + "\u0000" + uiLanguage() + "\u0000" + i18n.version + (aiActive ? "\u0000ai:" + Array.from(aiSearchState.keys).join(",") : ""), cached = featureSearch.cache;
        if (cached && cached.key === key) return cached.ids;
        const words = searchFold(query).split(/\s+/).filter(Boolean), ids = new Set();
        const haystacks = [];
        featureSearch.rows.forEach(row => {
            if (aiActive && aiSearchState.keys.has(row.key)) { ids.add(row.id); return; }
            const texts = [row.key, row.title, row.hint, row.page, row.group].concat(FEATURE_KEYWORDS[row.key] || []).filter(Boolean);
            const haystack = searchFold(texts.map(text => tr(text) + " " + text).join(" "));
            haystacks.push({id:row.id, h:haystack});
            if (words.every(word => haystack.indexOf(word) >= 0)) ids.add(row.id);
        });
        if (ids.size === 0 && words.length > 0) {
            const subseq = (needle, hay) => {
                let ni = 0;
                for (let hi = 0; hi < hay.length && ni < needle.length; hi++) {
                    if (hay.charCodeAt(hi) === needle.charCodeAt(ni)) ni++;
                }
                return ni === needle.length;
            };
            const oneTypo = (word, tok) => {
                if (Math.abs(word.length - tok.length) > 1 || word.length < 3) return false;
                let wi = 0, ti = 0, diff = 0;
                while (wi < word.length && ti < tok.length) {
                    if (word.charCodeAt(wi) === tok.charCodeAt(ti)) { wi++; ti++; continue; }
                    if (++diff > 1) return false;
                    if (word.length > tok.length) wi++;
                    else if (tok.length > word.length) ti++;
                    else { wi++; ti++; }
                }
                return diff + (word.length - wi) + (tok.length - ti) <= 1;
            };
            haystacks.forEach(item => {
                const toks = item.h.split(/[^a-z0-9]+/).filter(Boolean);
                const ok = words.every(w => {
                    if (item.h.indexOf(w) >= 0) return true;
                    if (w.length >= 3 && subseq(w, item.h)) return toks.some(t => subseq(w, t));
                    return toks.some(t => oneTypo(w, t));
                });
                if (ok) ids.add(item.id);
            });
        }
        featureSearch.cache = {key, ids};
        return ids;
    }
    function clearAiFeatureSearch() {
        aiSearchState.query = "";
        aiSearchState.keys = null;
        aiSearchState.reasons = {};
        aiSearchState.error = "";
        featureSearch.cache = null;
        featureListChanged();
    }
    function setFeatureSearch(text) {
        const next = String(text == null ? "" : text);
        if (next === featureSearch.query) return;
        featureSearch.query = next;
        if (next.trim().length < 2 && (aiSearchState.keys || aiSearchState.error || aiSearchState.query)) {
            aiSearchState.query = "";
            aiSearchState.keys = null;
            aiSearchState.reasons = {};
            aiSearchState.error = "";
            featureSearch.cache = null;
        }
        featureSearch.listeners.forEach(fn => fn());
    }
    // Typing only redraws the Features page and its search bar, never the rest of Discord's settings.
    function useFeatureSearch() {
        const [, update] = React.useState(0);
        React.useEffect(() => {
            const fn = () => update(n => n + 1);
            featureSearch.listeners.add(fn);
            return () => featureSearch.listeners.delete(fn);
        }, []);
    }
    const SEARCH_EMPTY_DARK = {badge:{width:56, height:56, borderRadius:28, alignItems:"center", justifyContent:"center", backgroundColor:"#4e50584d"}};
    // Discord's own search field (SearchField 7016, the one its settings and friends lists use) above the Features list.
    // It is one stable element in the list's header, so the keyboard stays up while the rows below it filter.
    function FeatureSearchBar() {
        useFeatureSearch(); useSettings();
        const ui = reviewUI(), SearchField = inspectedExport(7421, "SearchBar"), Text = inspectedExport(5762, "Text");
        const s = useThemed("featureSearch", c => ({badge:cloneRecord(SEARCH_EMPTY_DARK.badge, {backgroundColor:c.BACKGROUND_MOD_SUBTLE})}), SEARCH_EMPTY_DARK);
        const setup = starterCard();
        if (!React || !RN) return null;
        const query = featureSearch.query, label = tr("Search features");
        const canAiSearch = !!(features.aiReply && enabled("aiReply") && settings.aiReplySmartSearch !== false && query.trim().length >= 3);
        const matches = query.trim() ? featureMatches(query) : null;
        const none = !!matches && !matches.size;
        const props = {placeholder:label, accessibilityLabel:label, value:query, onChange:setFeatureSearch,
            onSubmitEditing:() => { if (canAiSearch && (none || !aiSearchState.running)) runAiFeatureSearch(query); },
            autoCorrect:false, autoCapitalize:"none", returnKeyType:"search"};
        const field = SearchField ? el(SearchField, props) : ui.TextInput ? el(ui.TextInput, props) :
            el(RN.TextInput, cloneRecord(props, {onChangeText:setFeatureSearch, style:{fontSize:16, padding:12}}));
        const aiMatchedForQ = !!(aiSearchState.query && searchFold(aiSearchState.query) === searchFold(query) && aiSearchState.keys && aiSearchState.keys.size);
        const text = (value, variant, color, fallback) => Text ? el(Text, {variant, color, style:{textAlign:"center"}}, value) : el(RN.Text, {style:[fallback, {textAlign:"center"}]}, value);
        // Called directly (not as its own component), so the header keeps the same hooks whether the card shows or not.
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const aiReasonChips = aiMatchedForQ ? Object.keys(aiSearchState.reasons).slice(0, 6).map(k => {
            const rowMeta = featureSearch.rows.find(r => r && r.key === k);
            const dispTitle = rowMeta && rowMeta.title ? tr(rowMeta.title) : k;
            return el(Press, {
                key:"ai-r-" + k,
                accessibilityRole:"button",
                onPress:() => {
                    haptic("SELECTION");
                    if (FEATURE_PAGE_ROUTES.has(k)) { openSettings(FEATURE_PAGE_ROUTES.get(k)); return; }
                    if (WRAPPED_FEATURE_PAGES.has(k)) { openSettings("BETTERCORD_" + k.toUpperCase()); return; }
                    setFeatureSearch(dispTitle);
                },
                style:{flexDirection:"row", alignItems:"center", gap:5, paddingHorizontal:9, paddingVertical:4, borderRadius:12, backgroundColor:"rgba(88,101,242,0.16)", borderWidth:1, borderColor:"rgba(88,101,242,0.4)"}
            },
                el(bcIcon(18032, "SparklesIcon"), {size:"xs", color:"#949cf7"}),
                el(RN.Text, {numberOfLines:1, style:{color:"#dbdee1", fontSize:12, fontWeight:"600"}}, dispTitle + ": " + aiSearchState.reasons[k]));
        }) : null;
        const askAiButton = canAiSearch ? el(Press, {
            key:"ask-ai",
            accessibilityRole:"button",
            disabled:aiSearchState.running,
            onPress:() => runAiFeatureSearch(query),
            style:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:12, paddingVertical:6, borderRadius:14,
                backgroundColor:aiSearchState.running ? "rgba(88,101,242,0.35)" : "#5865f2"}
        },
            el(bcIcon(18032, "SparklesIcon"), {size:"xs", color:"#ffffff"}),
            el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}},
                aiSearchState.running ? tr("Searching with AI\u2026") : (settings.aiReplyProvider === "nano" ? tr("Ask Gemini Nano") : tr("Ask AI Search")))) : null;
        return el(RN.View, {style:{paddingTop:12, paddingBottom:4}},
            query.trim() ? null : setup,
            field,
            matches && matches.size ? el(RN.View, {key:"matchbar", style:{paddingHorizontal:6, paddingTop:8, gap:6}},
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between", gap:8}},
                    Text ? el(Text, {variant:"text-xs/semibold", color:"text-muted"}, pl(matches.size, "{n} match found", "{n} matches found")) :
                        el(RN.Text, {style:{color:"#949ba4", fontSize:12, fontWeight:"600"}}, pl(matches.size, "{n} match found", "{n} matches found")),
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:12}},
                        aiMatchedForQ ? el(Press, {onPress:clearAiFeatureSearch, accessibilityRole:"button"},
                            el(RN.Text, {style:{color:"#c9cdfb", fontSize:12, fontWeight:"600"}}, tr("Clear AI Filter"))) : null,
                        el(Press, {onPress:() => setFeatureSearch(""), accessibilityRole:"button"},
                            Text ? el(Text, {variant:"text-xs/semibold", color:"text-brand"}, tr("Clear")) :
                                el(RN.Text, {style:{color:"#5865f2", fontSize:12, fontWeight:"600"}}, tr("Clear"))))),
                askAiButton && !aiMatchedForQ ? el(RN.View, {style:{flexDirection:"row"}}, askAiButton) : null) : null,
            aiReasonChips && aiReasonChips.length ? el(RN.View, {key:"ai-reasons", style:{flexDirection:"row", flexWrap:"wrap", gap:6, paddingHorizontal:6, paddingTop:6}}, aiReasonChips) : null,
            aiSearchState.error && query.trim() === aiSearchState.query ? el(RN.Text, {key:"ai-err", style:{color:"#f2a93b", fontSize:12, paddingHorizontal:6, paddingTop:4}}, aiSearchState.error) : null,
            none ? el(RN.View, {key:"none", style:{alignItems:"center", gap:6, paddingTop:40, paddingBottom:24}, accessibilityLiveRegion:"polite"},
                popIn("none", el(RN.View, {style:[s.badge, {marginBottom:6}]}, el(bcIcon(7422, "MagnifyingGlassIcon"), {size:"md"}))),
                text(tr("No features found"), "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}),
                text(tr("Try a different word."), "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:14}),
                askAiButton ? el(RN.View, {style:{marginTop:8}}, askAiButton) : null) : null);
    }
    // First-run setup. Every feature starts off, so a fresh install opens on a long list of switches. Until you've turned
    // anything on, the top of the list offers a short, safe set in one tap: nothing to sign in to, no outside service,
    // no restart. Undo switches back exactly what it turned on; Not now (or turning on anything yourself) hides it for good.
    const STARTER_FEATURES = ["noDelete", "freeNitro", "platformIndicators", "readAll", "jumpToTop", "validUser", "copyBios", "picker"];
    function starterKeys() { return STARTER_FEATURES.filter(key => features[key]); }
    function starterVisible() {
        if (featureList.edit) return false;
        if (starter.justOn) return true;
        if (starter.done || status.storage === "waiting" || status.storage === "loading") return false;
        return starterKeys().length >= 3 && !Object.keys(FEATURE_ICONS).some(key => features[key] && settings[key]);
    }
    function starterTurnOn() {
        const keys = starterKeys().filter(key => !settings[key]);
        if (!keys.length) return;
        animateLayout();
        keys.forEach(key => setSetting(key, true));
        starter.done = true; starter.justOn = keys; save(); notify("*");
    }
    function starterUndo() {
        const keys = starter.justOn || [];
        animateLayout();
        starter.justOn = null; starter.done = false;
        keys.forEach(key => setSetting(key, false));
        save(); notify("*");
    }
    function starterClose() { animateLayout(); starter.done = true; starter.justOn = null; save(); notify("*"); }
    const STARTER_DARK = {card:{backgroundColor:"#2b2d31", borderRadius:16, padding:16, gap:14, marginBottom:12},
        badge:{width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f2"},
        done:{width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center", backgroundColor:"#23a55a"},
        chip:{width:34, height:34, borderRadius:17, alignItems:"center", justifyContent:"center", backgroundColor:"#4e50584d"},
        button:{flex:1, height:40, borderRadius:20, alignItems:"center", justifyContent:"center"}};
    function starterCard() {
        const s = useThemed("starter", c => ({card:cloneRecord(STARTER_DARK.card, {backgroundColor:c.CARD_BACKGROUND_DEFAULT}),
            badge:cloneRecord(STARTER_DARK.badge, {backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}),
            done:cloneRecord(STARTER_DARK.done, {backgroundColor:c.STATUS_POSITIVE || c.TEXT_POSITIVE || "#23a55a"}),
            chip:cloneRecord(STARTER_DARK.chip, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}), button:STARTER_DARK.button}), STARTER_DARK);
        if (!RN || !starterVisible()) return null;
        const Text = inspectedExport(5762, "Text"), Button = inspectedExport(5776, "Button"), Press = RN.Pressable || RN.View;
        const line = (value, variant, color, fallback, extra) => Text ? el(Text, Object.assign({variant, color}, extra), value) : el(RN.Text, Object.assign({style:fallback}, extra), value);
        const done = !!starter.justOn, keys = done ? starter.justOn : starterKeys();
        const title = done ? pl(keys.length, "{n} feature turned on", "{n} features turned on") : tr("Start with the essentials");
        const titleOf = key => { const row = featureSearch.rows.find(entry => entry.key === key); return row ? tr(row.title) : key; };
        const starterAction = (key, label, variant, onPress) => Button ? el(RN.View, {key, style:{flex:1}}, el(Button, {text:label, size:"md", variant, grow:true, onPress})) :
            el(Press, {key, onPress, accessibilityRole:"button", accessibilityLabel:label,
                style:[s.button, {backgroundColor:variant === "primary" ? "#5865f2" : "#4e505899"}]},
                el(RN.Text, {style:{color:"#ffffff", fontWeight:"600", fontSize:14}}, label));
        return el(RN.View, {key:"starter", style:s.card},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:14}},
                // The badge pops when the card turns into its done state.
                popIn(done ? "starter:done" : "starter:offer", el(RN.View, {style:done ? s.done : s.badge},
                    el(done ? bcIcon(7636, "CheckmarkSmallIcon") : bcIcon(18032, "SparklesIcon"), {size:"md", color:"#ffffff"}))),
                el(RN.View, {style:{flex:1, gap:2}},
                    line(title, "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}, {accessibilityRole:"header"}),
                    line(tr(done ? "They're switched on below. Open any of them to fine-tune it." :
                        "Popular features that work on their own: nothing to sign in to, no outside services and no restart. Change any of them later."),
                        "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:14}))),
            // What you get, shown as the features' own icons rather than a list of names.
            el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:8}, accessible:true, accessibilityLabel:joinAnd(keys.map(titleOf))},
                keys.map(key => { const found = FEATURE_ICONS[key]; return el(RN.View, {key, style:s.chip}, found ? el(bcIcon(found[0], found[1]), {size:"sm"}) : null); })),
            el(RN.View, {style:{flexDirection:"row", gap:10}},
                done ? [starterAction("undo", tr("Undo"), "secondary", starterUndo), starterAction("ok", tr("Done"), "primary", starterClose)] :
                    [starterAction("later", tr("Not now"), "secondary", starterClose), starterAction("on", tr("Turn them on"), "primary", starterTurnOn)]));
    }
    // Hiding features (the Features list's Edit list): which patched features you've hidden. Only the list changes:
    // a hidden feature that's on keeps working, and search still finds it.
    const HIDDEN_MAX = 2000;
    function hiddenFeaturesText(raw) {
        if (typeof raw !== "string" || raw.length > HIDDEN_MAX) return undefined;
        const keys = [];
        raw.split(",").forEach(part => { const key = part.trim(); if (owns(FEATURE_ICONS, key) && keys.indexOf(key) < 0) keys.push(key); });
        return keys.join(",");
    }
    let hiddenCache = null;
    function hiddenFeatureKeys() {
        const text = settings.hiddenFeatures || "";
        if (!hiddenCache || hiddenCache.text !== text) hiddenCache = {text, keys:text ? text.split(",").filter(key => features[key]) : []};
        return hiddenCache.keys;
    }
    function featureHidden(key) { return !!settings.hiddenFeatures && hiddenFeatureKeys().indexOf(key) >= 0; }
    function setFeatureHidden(key, hide) {
        const keys = (settings.hiddenFeatures ? settings.hiddenFeatures.split(",") : []).filter(entry => entry !== key);
        if (hide) keys.push(key);
        animateLayout(); haptic("SELECTION");
        setSetting("hiddenFeatures", keys.join(","));
    }
    function showAllFeatures() {
        animateLayout(); haptic("SELECTION");
        featureList.open = false;
        setSetting("hiddenFeatures", "");
        featureListChanged();
    }
    // Pinned / starred favorite features + Quick presets + Category & Status filtering on the Features page.
    let pinnedCache = null;
    function pinnedFeatureKeys() {
        const text = settings.pinnedFeatures || "";
        if (!pinnedCache || pinnedCache.text !== text) pinnedCache = {text, keys:text ? text.split(",").filter(key => features[key]) : []};
        return pinnedCache.keys;
    }
    function featurePinned(key) { return !!settings.pinnedFeatures && pinnedFeatureKeys().indexOf(key) >= 0; }
    function setFeaturePinned(key, pin) {
        const keys = (settings.pinnedFeatures ? settings.pinnedFeatures.split(",") : []).filter(entry => entry !== key);
        if (pin) keys.push(key);
        animateLayout(); haptic("SELECTION");
        setSetting("pinnedFeatures", keys.join(","));
        featureListChanged();
    }
    function recentFeatureKeys() {
        const text = settings.recentFeatures || "";
        return text ? text.split(",").filter(k => features[k] && owns(FEATURE_ICONS, k)) : [];
    }
    function toggleFeatureCategoryExpand(group) {
        animateLayout(); haptic("SELECTION");
        if (featureList.expanded.has(group)) featureList.expanded.delete(group);
        else featureList.expanded.add(group);
        featureListChanged();
    }
    function toggleAllFeatureCategories() {
        animateLayout(); haptic("SELECTION");
        const allOpen = FEATURE_GROUPS.every(([g]) => featureList.expanded.has(g));
        if (allOpen) featureList.expanded.clear();
        else FEATURE_GROUPS.forEach(([g]) => featureList.expanded.add(g));
        featureListChanged();
    }
    function setFeatureFilterStatus(status) {
        if (featureList.status === status) return;
        animateLayout(); haptic("SELECTION");
        featureList.status = status;
        featureListChanged();
    }
    function setFeatureFilterCategory(category) {
        if (featureList.category === category) return;
        animateLayout(); haptic("SELECTION");
        featureList.category = category;
        featureListChanged();
    }
    const RISK_FEATURE_KEYS = new Set(["badges", "quests", "platformSpoof", "silentDelete", "silentEdit", "fastDeleteChannels"]);
    const PRESET_PROFILES = {
        essentials:["noDelete", "freeNitro", "platformIndicators", "readAll", "jumpToTop", "validUser", "copyBios", "picker", "cleanLinks", "hideUpsells", "unlockStreamQuality", "youBarSettings", "amoledPreset", "quickReplies", "unreadJump", "timestampBuilder", "guardLeaveGroup", "noBandwidthKick"],
        turbo:["performanceBoost", "reduceAnimations", "smoothAnimations", "hideCosmetics", "disableStickerAutopreview", "hideUpsells", "cleanChannels"],
        clean:["hideUpsells", "hideCosmetics", "reduceAnimations", "cleanChannels", "cleanLinks", "hideBlocked", "quietReplies", "hideSystemMessages", "disableStickerAutopreview", "cleanComposer", "cleanUsernames"],
        power:["viewRaw", "localBookmarks", "partialCopy", "messageTimestamps", "roleMembers", "saveMediaAssets", "serverInfo", "expandBar", "voiceDownload", "whoReacted", "alwaysDeveloperMode", "copyEmbeds", "creationDate", "pinDMs", "revealMaskedLinks", "chatExport", "customRPC", "messageReminders", "favoriteChannels", "copyCodeBlocks", "invitePreview"],
        privacy:["noDelete", "cleanLinks", "anonFiles", "alwaysTrust", "hideUpsells", "guildLurk", "quietReplies", "silentLeave", "guardLeaveGroup", "cleanUsernames", "privacyQuickPanel"],
        voice:["voiceOptions", "voiceVolumeBoost", "callVibration", "keepScreenAwake", "autoVoiceMute", "voiceSleepTimer", "backgroundMedia", "noBandwidthKick", "voiceChannelStatus", "callTimer", "forceKrisp"],
        battery:["performanceBoost", "reduceAnimations", "smoothAnimations", "disableStickerAutopreview", "hideCosmetics", "amoledPreset"],
        minimal:["cleanChannels", "cleanComposer", "hideSystemMessages", "hideBlocked", "hideUpsells", "cleanLinks"],
        reader:["messageTimestamps", "revealMaskedLinks", "expandBios", "localBookmarks", "unreadJump", "wordFilter", "favoriteChannels", "messageLinkPreview", "copyCodeBlocks"]
    };
    const PRESET_OPTIONS = {
        turbo:{smoothAnimationsScale:"0.5"},
        battery:{smoothAnimationsScale:"0", amoledPresetPalette:"amoled"}
    };
    const PRESET_META = [
        ["essentials", "Essentials", "Everyday QoL: Keep deleted, Free Nitro links, AMOLED theme, Quick replies, and Hub.", 18032, "SparklesIcon"],
        ["turbo", "Turbo Performance", "Snappy 0.5x animations across all layers, freeze idle GIFs, and stop telemetry.", 12323, "SpeedometerIcon"],
        ["clean", "Clean & Declutter", "Hides Nitro upsells, cosmetics, username flair, system clutter, and blocked spam.", 6984, "EyeSlashIcon"],
        ["power", "Power User", "Chat exporter, Custom RPC, Reminders, View raw JSON, bookmarks, and dev tools.", 17764, "WrenchIcon"],
        ["privacy", "Privacy & Stealth", "Clean links, anonymous files, Privacy panel, leave guard, lurk, silent leave.", 10895, "ShieldIcon"],
        ["voice", "Voice & Gaming", "Volume boost, AFK kick guard, call vibration/timer, Krisp, and sleep timer.", 13561, "HeadphonesIcon"],
        ["battery", "Battery Saver", "Pitch-black AMOLED, instant 0x animations, stops background telemetry & media.", 12323, "SpeedometerIcon"],
        ["minimal", "Minimal Chat", "Strips composer buttons, weird fonts/emojis, and extra noise.", 6796, "ChatIcon"],
        ["reader", "Reader Comfort", "Timestamps, expanded bios, bookmarks, unread inbox, favorites, word filter.", 11621, "BookmarkIcon"]
    ];
    function availablePresetMeta() {
        return PRESET_META.filter(([key]) => (PRESET_PROFILES[key] || []).some(k => features[k] && !RISK_FEATURE_KEYS.has(k)));
    }
    let presetUndoSnapshot = null;
    const RELOAD_REQUIRED_KEYS = new Set(["systemFont", "systemEmoji", "platformSpoof", "experiments", "landscapeFull", "performanceBoost", "appIcons", "iconPacks", "materialYou", "customThemes", "nitroThemes", "noHandsfree", "inAppBranding"]);
    const CHAT_REFRESH_FEATURES = new Set(["hideCosmetics", "bypassGates", "hideSystemMessages", "messageTimestamps", "disableStickerAutopreview", "revealMaskedLinks", "keywordAlerts", "pastelize", "staffTag", "timeoutDuration", "performanceBoost", "showMeYourName", "noteIndicators", "wordFilter", "messageHighlight", "cleanUsernames", "localNicknames", "userTimezones"]);
    function refreshOpenChats() {
        chatStreamVersion++;
        try {
            const store = msgStore || inspectedExport(6168, "default");
            if (store && typeof store.emitChange === "function") store.emitChange();
        } catch (e) { dlog("W", "refresh", e); }
    }
    function reopenDiscord() {
        if (reopenDiscord.busy) return Promise.resolve(false);
        reopenDiscord.busy = true;
        ensureFiles();
        const runRestart = snapshot => diagCall("restart", snapshot).then(() => {
            later(() => { reopenDiscord.busy = false; }, 1500);
            return true;
        }).catch(err => {
            reopenDiscord.busy = false;
            try {
                const native = RN && RN.NativeModules && RN.NativeModules.BundleUpdaterManager;
                if (native && typeof native.reload === "function") { native.reload(); return true; }
            } catch (_) { void _; }
            showProblem("Couldn't restart Discord", String(err && err.message || tr("Close Discord from Recents and open it again.")));
            return false;
        });
        if (!files) return runRestart(settingsSnapshot());
        return flushSave().then(savedOk => {
            if (!savedOk) {
                reopenDiscord.busy = false;
                status.storage = "save failed (session only)"; notify();
                showProblem("Couldn't save the setting", tr("Discord didn't reopen, so nothing changed. Try again in a moment."));
                return false;
            }
            const snap = settingsSnapshot();
            if (typeof global.setTimeout === "function") {
                return new Promise(resolve => { global.setTimeout(() => resolve(runRestart(snap)), 80); });
            }
            return runRestart(snap);
        }, () => {
            reopenDiscord.busy = false;
            showProblem("Couldn't save the setting", tr("Discord didn't reopen, so nothing changed. Try again in a moment."));
            return false;
        });
    }
    function askReloadGeneral(key) {
        if (!RN) return;
        const ui = reviewUI();
        const title = tr("Restart Discord to apply?");
        const body = tr("Some changes take full effect after Discord restarts. You can restart now or keep toggling features first.");
        if (ui.alerts && typeof ui.alerts.show === "function") try {
            ui.alerts.show({title, body, confirmText:tr("Restart now"), cancelText:tr("Later"), onConfirm:reopenDiscord}); return;
        } catch (e) { dlog("W", "reload", e); }
        if (RN.Alert) RN.Alert.alert(title, body, [{text:tr("Later"), style:"cancel"}, {text:tr("Restart now"), onPress:reopenDiscord}]);
    }
    function ReloadBanner() {
        useSettings("reload");
        useLanguage();
        const s = useThemed("reloadBanner", c => ({
            wrap:{flexDirection:"row", alignItems:"center", gap:10, marginTop:10, marginHorizontal:4, paddingHorizontal:14, paddingVertical:10, borderRadius:14,
                backgroundColor:c.BACKGROUND_FEEDBACK_WARNING || "#f0b23222", borderWidth:1, borderColor:c.BORDER_FEEDBACK_WARNING || "#f0b23266"},
            btn:{paddingHorizontal:12, paddingVertical:7, borderRadius:12, backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}
        }), {wrap:{flexDirection:"row", alignItems:"center", gap:10, marginTop:10, marginHorizontal:4, paddingHorizontal:14, paddingVertical:10, borderRadius:14, backgroundColor:"#f0b23222", borderWidth:1, borderColor:"#f0b23266"}, btn:{paddingHorizontal:12, paddingVertical:7, borderRadius:12, backgroundColor:"#5865f2"}});
        if (!pendingReload.needed || !RN) return null;
        const Text = inspectedExport(5762, "Text"), Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        return el(RN.View, {key:"reload-banner", style:s.wrap},
            el(bcIcon(8104, "WarningIcon"), {size:"sm", color:"#f0b232"}),
            el(RN.View, {style:{flex:1}},
                Text ? el(Text, {variant:"text-sm/semibold", color:"text-strong"}, tr("Restart needed to apply changes")) :
                    el(RN.Text, {style:{color:"#f2f3f5", fontSize:13, fontWeight:"600"}}, tr("Restart needed to apply changes")),
                Text ? el(Text, {variant:"text-xs/medium", color:"text-muted"}, pl(pendingReload.reasons.size, "{n} change pending reload", "{n} changes pending reload")) :
                    el(RN.Text, {style:{color:"#949ba4", fontSize:12}}, pl(pendingReload.reasons.size, "{n} change pending reload", "{n} changes pending reload"))),
            el(Press, {onPress:reopenDiscord, accessibilityRole:"button", style:s.btn},
                Text ? el(Text, {variant:"text-xs/semibold", color:"always-white", style:{color:"#ffffff"}}, tr("Restart now")) :
                    el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, tr("Restart now"))));
    }
    function exitSafeMode(disableAll) {
        const keys = disableAll ? Object.keys(FEATURE_ICONS).filter(k => features[k] && settings[k]) : [];
        keys.forEach(k => setSetting(k, false));
        const clearDone = () => {
            safeModeState.active = false;
            notify("safemode");
            notify("*");
            if (disableAll) {
                reopenDiscord();
            } else {
                if (features.customThemes || features.amoledPreset || features.materialYou) customThemesApply();
                if (features.customAddons) customAddonsSyncLifecycle();
                refreshOpenChats();
                reviewToast(reviewUI(), "Safe Mode exited", bcIcon(7683, "CircleCheckIcon"));
            }
        };
        diagCall("safemode:clear").then(clearDone, clearDone);
    }
    function SafeModeBanner() {
        useSettings("safemode");
        useLanguage();
        const s = useThemed("safeModeBanner", c => ({
            wrap:{gap:10, marginTop:10, marginHorizontal:4, paddingHorizontal:14, paddingVertical:12, borderRadius:14,
                backgroundColor:c.BACKGROUND_FEEDBACK_CRITICAL || "#da373c22", borderWidth:1, borderColor:c.BORDER_FEEDBACK_CRITICAL || "#da373c88"},
            row:{flexDirection:"row", alignItems:"center", gap:10},
            actions:{flexDirection:"row", flexWrap:"wrap", gap:8},
            danger:{paddingHorizontal:12, paddingVertical:7, borderRadius:12, backgroundColor:"#da373c"},
            btn:{paddingHorizontal:12, paddingVertical:7, borderRadius:12, backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}
        }), {wrap:{gap:10, marginTop:10, marginHorizontal:4, paddingHorizontal:14, paddingVertical:12, borderRadius:14, backgroundColor:"#da373c22", borderWidth:1, borderColor:"#da373c88"}, row:{flexDirection:"row", alignItems:"center", gap:10}, actions:{flexDirection:"row", flexWrap:"wrap", gap:8}, danger:{paddingHorizontal:12, paddingVertical:7, borderRadius:12, backgroundColor:"#da373c"}, btn:{paddingHorizontal:12, paddingVertical:7, borderRadius:12, backgroundColor:"#5865f2"}});
        if (!safeModeState.active || !RN) return null;
        const Text = inspectedExport(5762, "Text"), Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        return el(RN.View, {key:"safemode-banner", style:s.wrap},
            el(RN.View, {style:s.row},
                el(bcIcon(8104, "WarningIcon"), {size:"sm", color:"#f23f43"}),
                el(RN.View, {style:{flex:1, gap:2}},
                    Text ? el(Text, {variant:"text-sm/bold", color:"text-strong"}, tr("Safe Mode active")) :
                        el(RN.Text, {style:{color:"#f2f3f5", fontSize:14, fontWeight:"700"}}, tr("Safe Mode active")),
                    Text ? el(Text, {variant:"text-xs/medium", color:"text-muted"}, tr("Discord crashed twice during startup, so all Bettercord hooks are paused while settings stay open.")) :
                        el(RN.Text, {style:{color:"#b5bac1", fontSize:12}}, tr("Discord crashed twice during startup, so all Bettercord hooks are paused while settings stay open.")))),
            el(RN.View, {style:s.actions},
                el(Press, {onPress:() => exitSafeMode(true), accessibilityRole:"button", style:s.danger},
                    Text ? el(Text, {variant:"text-xs/semibold", color:"always-white", style:{color:"#ffffff"}}, tr("Turn off all features & restart")) :
                        el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, tr("Turn off all features & restart"))),
                el(Press, {onPress:() => exitSafeMode(false), accessibilityRole:"button", style:s.btn},
                    Text ? el(Text, {variant:"text-xs/semibold", color:"always-white", style:{color:"#ffffff"}}, tr("Exit Safe Mode")) :
                        el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, tr("Exit Safe Mode")))));
    }
    function customPresetsParse() {
        try {
            const arr = settings.customPresets ? JSON.parse(settings.customPresets) : [];
            return Array.isArray(arr) ? arr.filter(p => p && typeof p.name === "string" && Array.isArray(p.keys)) : [];
        } catch (_) { return []; }
    }
    function customPresetsSave(name) {
        const clean = String(name || "").trim().slice(0, 32);
        if (!clean) return false;
        const active = Object.keys(FEATURE_ICONS).filter(k => features[k] && settings[k] && !RISK_FEATURE_KEYS.has(k));
        const list = customPresetsParse().filter(p => p.name !== clean);
        list.unshift({name:clean, keys:active, at:Date.now()});
        setSetting("customPresets", JSON.stringify(list.slice(0, 12)));
        return true;
    }
    function customPresetsDelete(name) {
        const list = customPresetsParse().filter(p => p.name !== name);
        setSetting("customPresets", JSON.stringify(list));
    }
    function presetCaptureUndo() {
        const snap = {};
        Object.keys(FEATURE_ICONS).forEach(k => { if (features[k]) snap[k] = !!settings[k]; });
        presetUndoSnapshot = snap;
    }
    function undoLastPreset() {
        if (!presetUndoSnapshot) return false;
        const snap = presetUndoSnapshot;
        presetUndoSnapshot = null;
        animateLayout(); haptic("IMPACT_MEDIUM");
        Object.keys(snap).forEach(k => { if (!!settings[k] !== snap[k]) setSetting(k, snap[k]); });
        save(); notify("*");
        reviewToast(reviewUI(), "Reverted last preset", bcIcon(7683, "CircleCheckIcon"));
        return true;
    }
    function applyPresetKeys(rawKeys, label, confirmFirst) {
        const safeKeys = (rawKeys || []).filter(k => features[k] && !RISK_FEATURE_KEYS.has(k));
        if (!safeKeys.length) return;
        const toEnable = safeKeys.filter(k => !settings[k]);
        const alreadyOn = safeKeys.length - toEnable.length;
        const needsReload = toEnable.filter(k => RELOAD_REQUIRED_KEYS.has(k)).length;
        const run = () => {
            presetCaptureUndo();
            animateLayout(); haptic("IMPACT_MEDIUM");
            toEnable.forEach(k => setSetting(k, true));
            starter.done = true; save(); notify("*");
            reviewToast(reviewUI(), label, bcIcon(7683, "CircleCheckIcon"));
        };
        if (!confirmFirst) { run(); return; }
        const msg = tr("Turns on {on} patches ({already} already on, 0 Account-Risk, {reload} need restart).",
            {on:toEnable.length, already:alreadyOn, reload:needsReload});
        confirmAction(tr("Apply {name}?", {name:tr(label)}), msg, tr("Apply preset"), run);
    }
    function applyPresetProfile(name, label) {
        const opts = PRESET_OPTIONS[name];
        if (opts && typeof opts === "object") {
            for (const k of Object.keys(opts)) setSetting(k, opts[k]);
        }
        applyPresetKeys(PRESET_PROFILES[name] || [], label, false);
    }
    function disableAllFeatures() {
        const keys = Object.keys(FEATURE_ICONS).filter(key => features[key] && settings[key]);
        if (!keys.length) return;
        confirmAction("Turn off all features?", "Switches off every active Bettercord feature without deleting your saved settings, themes or accounts.", "Turn off all", () => {
            animateLayout(); haptic("IMPACT_MEDIUM");
            keys.forEach(key => setSetting(key, false));
            save(); notify("*");
            reviewToast(reviewUI(), "All features turned off", bcIcon(7683, "CircleCheckIcon"));
        });
    }
    function openSimpleSheet(key, title, options) {
        const ui = reviewUI();
        if (!Array.isArray(options) || !options.length) return false;
        const sheetKey = key || "BettercordSimpleSheet";
        const mapped = options.map(o => ({
            label: o.label,
            IconComponent: o.IconComponent,
            isDestructive: !!o.isDestructive,
            onPress: typeof o.onPress === "function" ? () => {
                try { return o.onPress(); } catch (e) { dlog("W", "simpleSheet", e); }
            } : () => {}
        }));
        if (typeof ui.simpleSheet === "function") {
            try {
                ui.simpleSheet({
                    key: sheetKey,
                    header: {
                        title: String(title || ""),
                        onClose: () => hideReviewSheet(ui, sheetKey)
                    },
                    options: mapped
                });
                return true;
            } catch (e) { dlog("W", "simpleSheet", e); }
        }
        if (typeof ui.openAlert === "function" && React && RN && RN.View) {
            try {
                const Press = RN.Pressable || RN.TouchableOpacity || RN.View, Text = inspectedExport(5762, "Text") || RN.Text;
                ui.openAlert(sheetKey, {
                    title: String(title || ""),
                    children: el(RN.View, {style:{gap:6, paddingTop:4}}, mapped.map((o, idx) =>
                        el(Press, {key:idx, onPress:() => { try { hideReviewSheet(ui, sheetKey); } catch (_) { void _; } o.onPress(); },
                            style:{flexDirection:"row", alignItems:"center", gap:12, paddingVertical:11, paddingHorizontal:12, borderRadius:14, backgroundColor:"#4e50582e"}},
                            o.IconComponent ? el(o.IconComponent, {size:"sm", color:o.isDestructive ? "#f23f43" : undefined}) : null,
                            el(Text, {style:{fontSize:15, fontWeight:"500", color:o.isDestructive ? "#f23f43" : "#f2f3f5"}}, String(o.label || ""))))),
                    confirmText: tr("Close")
                });
                return true;
            } catch (e) { dlog("W", "simpleSheet.fallback", e); }
        }
        return false;
    }
    function openPresetsSheet() {
        const avail = new Set(availablePresetMeta().map(entry => entry[0]));
        const hasAny = Object.keys(FEATURE_ICONS).some(k => features[k]);
        haptic("SELECTION");
        openSimpleSheet("BettercordPresetsSheet", tr("Quick presets & actions"), [
            avail.has("essentials") ? {label:tr("Essentials preset"), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:() => applyPresetProfile("essentials", "Essentials preset enabled")} : null,
            avail.has("turbo") ? {label:tr("Turbo Performance preset"), IconComponent:bcIcon(12323, "SpeedometerIcon"), onPress:() => applyPresetProfile("turbo", "Turbo Performance preset enabled")} : null,
            avail.has("privacy") ? {label:tr("Privacy & Stealth preset"), IconComponent:bcIcon(10895, "ShieldIcon"), onPress:() => applyPresetProfile("privacy", "Privacy & Stealth preset enabled")} : null,
            avail.has("clean") ? {label:tr("Clean & Declutter preset"), IconComponent:bcIcon(6984, "EyeSlashIcon"), onPress:() => applyPresetProfile("clean", "Clean & Declutter preset enabled")} : null,
            avail.has("power") ? {label:tr("Power User preset"), IconComponent:bcIcon(17764, "WrenchIcon"), onPress:() => applyPresetProfile("power", "Power User preset enabled")} : null,
            {label:tr("Restart Discord now"), IconComponent:bcIcon(13157, "ArrowsUpDownIcon"), onPress:reopenDiscord},
            hasAny ? {label:tr("Turn off all active features"), isDestructive:true, IconComponent:bcIcon(6980, "CircleXIcon"), onPress:disableAllFeatures} : null
        ].filter(Boolean));
    }
    // Edit list and the Hidden features row aren't settings: they wake the page, its header and the rows that show them.
    function featureListChanged() { featureSearch.listeners.forEach(fn => fn()); notify("hiddenFeatures"); }
    function setFeatureEdit(on) {
        if (featureList.edit === !!on) return;
        animateLayout(); haptic("IMPACT_LIGHT");
        featureList.edit = !!on;
        featureListChanged();
    }
    function toggleHiddenOpen() {
        animateLayout(); haptic("SELECTION");
        featureList.open = !featureList.open;
        featureListChanged();
    }
    const FEATURE_BAR_DARK = {bar:{flexDirection:"row", alignItems:"center", gap:8, paddingTop:10, paddingHorizontal:4},
        pill:{flexDirection:"row", alignItems:"center", gap:6, minHeight:36, paddingLeft:12, paddingRight:14, paddingVertical:6, borderRadius:18, backgroundColor:"#4e50584d"},
        done:{flexDirection:"row", alignItems:"center", gap:6, minHeight:36, paddingLeft:12, paddingRight:14, paddingVertical:6, borderRadius:18, backgroundColor:"#5865f2"},
        actionRow:{flexDirection:"row", alignItems:"center", justifyContent:"space-between", flexWrap:"wrap", gap:8, paddingTop:8, paddingHorizontal:2, paddingBottom:2},
        countPill:{flexDirection:"row", alignItems:"center", gap:5, minHeight:30, paddingHorizontal:10, paddingVertical:4, borderRadius:15, backgroundColor:"#23a55a26"},
        countText:{color:"#45d483", fontSize:12, fontWeight:"700"},
        chipRow:{flexDirection:"row", gap:8, paddingTop:6, paddingHorizontal:2, paddingBottom:4, alignItems:"center"},
        filterChip:{flexDirection:"row", alignItems:"center", gap:5, minHeight:36, paddingHorizontal:12, paddingVertical:6, borderRadius:18, flexShrink:0, backgroundColor:"#4e50584d"},
        filterActive:{flexDirection:"row", alignItems:"center", gap:5, minHeight:36, paddingHorizontal:12, paddingVertical:6, borderRadius:18, flexShrink:0, backgroundColor:"#5865f2"},
        chipText:{color:"#f2f3f5", fontSize:12, fontWeight:"600"},
        eye:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f229"},
        eyeOff:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", borderWidth:1.5, borderColor:"#4e5058", backgroundColor:"transparent"},
        starOn:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#faa61a29"},
        eyeIcon:{color:"#949cf7"}, eyeOffIcon:{color:"#80848e"}, starIcon:{color:"#faa61a"}};
    function useFeatureBarStyles() {
        return useThemed("featureBar", c => ({bar:FEATURE_BAR_DARK.bar,
            pill:cloneRecord(FEATURE_BAR_DARK.pill, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#4e50584d"}),
            done:cloneRecord(FEATURE_BAR_DARK.done, {backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}),
            actionRow:FEATURE_BAR_DARK.actionRow,
            countPill:cloneRecord(FEATURE_BAR_DARK.countPill, {backgroundColor:c.BACKGROUND_FEEDBACK_POSITIVE || c.BACKGROUND_MOD_SUBTLE || "#23a55a26"}),
            countText:cloneRecord(FEATURE_BAR_DARK.countText, {color:c.TEXT_POSITIVE || "#23a55a"}),
            chipRow:FEATURE_BAR_DARK.chipRow,
            filterChip:cloneRecord(FEATURE_BAR_DARK.filterChip, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#4e50584d"}),
            filterActive:cloneRecord(FEATURE_BAR_DARK.filterActive, {backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}),
            chipText:cloneRecord(FEATURE_BAR_DARK.chipText, {color:c.TEXT_STRONG || "#f2f3f5"}),
            eye:cloneRecord(FEATURE_BAR_DARK.eye, {backgroundColor:c.TOGGLEBUTTON_BACKGROUND_SELECTED || c.MENTION_BACKGROUND || "#5865f229"}),
            eyeOff:cloneRecord(FEATURE_BAR_DARK.eyeOff, {borderColor:c.BORDER_STRONG || c.BACKGROUND_MOD_STRONG || "#4e5058"}),
            starOn:FEATURE_BAR_DARK.starOn,
            eyeIcon:{color:c.ICON_BRAND || c.TEXT_BRAND || "#949cf7"}, eyeOffIcon:{color:c.ICON_MUTED || c.TEXT_MUTED || "#80848e"}, starIcon:FEATURE_BAR_DARK.starIcon}), FEATURE_BAR_DARK);
    }
    // 2-row toolbar under the search bar: always-visible action row + horizontal filter strip.
    function FeatureFilterBar() {
        useFeatureSearch(); useSettings();
        const s = useFeatureBarStyles();
        const [catsOpen, setCatsOpen] = React.useState(false);
        if (!RN) return null;
        const Text = inspectedExport(5762, "Text"), Press = RN.Pressable || RN.TouchableOpacity || RN.View, Scroll = RN.ScrollView || RN.View;
        const edit = featureList.edit;
        const keys = Object.keys(FEATURE_ICONS).filter(key => features[key]);
        const onCount = keys.filter(key => settings[key]).length;
        const defMap = defaultSettings();
        const modCount = keys.filter(key => Boolean(settings[key]) !== Boolean(defMap[key])).length;
        const pinCount = pinnedFeatureKeys().length;
        const recentCount = recentFeatureKeys().length;
        const newCount = keys.filter(key => NEW_FEATURES.has(key)).length;
        const betaCount = keys.filter(key => BETA_FEATURES.has(key)).length;
        const betterCount = keys.filter(key => /^better[A-Z]/.test(key)).length;
        const riskyCount = keys.filter(key => !!RISKY_FEATURES[key]).length;
        const cautionCount = keys.filter(key => !RISKY_FEATURES[key] && !!CAUTION_FEATURES[key]).length;
        const localCount = keys.filter(key => !RISKY_FEATURES[key] && !CAUTION_FEATURES[key]).length;
        const allExpanded = FEATURE_GROUPS.every(([g]) => featureList.expanded.has(g));
        const chip = (key, label, active, onPress, Icon, tint) => {
            const baseStyle = active
                ? (tint ? cloneRecord(s.filterActive, {backgroundColor:tint}) : s.filterActive)
                : (tint ? cloneRecord(s.filterChip, {backgroundColor:tint + "20", borderWidth:1, borderColor:tint + "48"}) : s.filterChip);
            const fg = active ? "#ffffff" : (tint || (s.chipText && s.chipText.color) || "#f2f3f5");
            return el(Press, {key, onPress, hitSlop:{top:6, bottom:6, left:4, right:4}, accessibilityRole:"button", accessibilityLabel:label, accessibilityState:{selected:active}, style:baseStyle},
                Icon ? el(Icon, {size:"xxs", color:fg}) : null,
                Text ? el(Text, {variant:"text-xs/semibold", color:active ? "always-white" : "text-strong", style:{color:fg, fontSize:12}}, label) :
                    el(RN.Text, {style:{color:fg, fontSize:12, fontWeight:"600"}}, label));
        };
        const hasFilter = featureList.status !== "all" || featureList.category !== "all" || !!featureSearch.query.trim();
        const showCats = catsOpen || featureList.category !== "all";
        const activeCatMeta = featureList.category !== "all" ? FEATURE_GROUPS.find(g => g[0] === featureList.category) : null;
        const catBtnLbl = activeCatMeta ? tr(activeCatMeta[1]) : tr("Categories");
        const pills = [
            chip("st-all", tr("All ({n})", {n:keys.length}), featureList.status === "all" && featureList.category === "all", () => { featureList.category = "all"; setFeatureFilterStatus("all"); }),
            chip("st-on", tr("On ({n})", {n:onCount}), featureList.status === "on", () => setFeatureFilterStatus(featureList.status === "on" ? "all" : "on"), bcIcon(7636, "CheckmarkSmallIcon"), "#23a55a"),
            modCount > 0 ? chip("st-mod", tr("Modified ({n})", {n:modCount}), featureList.status === "modified", () => setFeatureFilterStatus(featureList.status === "modified" ? "all" : "modified"), bcIcon(10750, "SettingsIcon"), "#6366f1") : null,
            chip("act-cats", catBtnLbl, showCats, () => setCatsOpen(v => !v), bcIcon(12956, "ChevronSmallDownIcon")),
            betterCount > 0 ? chip("st-better", tr("Better X ({n})", {n:betterCount}), featureList.status === "better", () => setFeatureFilterStatus(featureList.status === "better" ? "all" : "better"), bcIcon(18032, "SparklesIcon"), "#5865f2") : null,
            betaCount > 0 ? chip("st-beta", tr("Beta ({n})", {n:betaCount}), featureList.status === "beta", () => setFeatureFilterStatus(featureList.status === "beta" ? "all" : "beta"), bcIcon(18032, "SparklesIcon"), "#9b84ff") : null,
            newCount > 0 ? chip("st-new", tr("New ({n})", {n:newCount}), featureList.status === "new", () => setFeatureFilterStatus(featureList.status === "new" ? "all" : "new"), bcIcon(18032, "SparklesIcon"), "#38bdf8") : null,
            pinCount > 0 ? chip("st-pin", tr("Starred ({n})", {n:pinCount}), featureList.status === "pinned", () => setFeatureFilterStatus(featureList.status === "pinned" ? "all" : "pinned"), bcIcon(9891, "StarIcon"), "#f0b232") : null,
            recentCount > 0 ? chip("st-rec", tr("Recent ({n})", {n:recentCount}), featureList.status === "recent", () => setFeatureFilterStatus(featureList.status === "recent" ? "all" : "recent"), bcIcon(5980, "ClockIcon")) : null,
            riskyCount > 0 ? chip("st-risk", tr("Account Risk ({n})", {n:riskyCount}), featureList.status === "risky", () => setFeatureFilterStatus(featureList.status === "risky" ? "all" : "risky"), bcIcon(8104, "WarningIcon"), "#f23f43") : null,
            cautionCount > 0 ? chip("st-caution", tr("Caution ({n})", {n:cautionCount}), featureList.status === "caution", () => setFeatureFilterStatus(featureList.status === "caution" ? "all" : "caution"), bcIcon(8104, "WarningIcon"), "#f5a623") : null,
            localCount > 0 ? chip("st-local", tr("Local ({n})", {n:localCount}), featureList.status === "local", () => setFeatureFilterStatus(featureList.status === "local" ? "all" : "local"), bcIcon(5975, "CircleInformationIcon"), "#22c55e") : null,
            hasFilter ? chip("act-reset", tr("Reset"), false, () => { featureList.category = "all"; featureList.status = "all"; featureSearch.query = ""; featureListChanged(); }, bcIcon(17257, "UndoIcon")) : null
        ];
        const catPills = showCats ? FEATURE_GROUPS.map(([group, label, iconId, iconName]) => {
            const list = featureGroups && featureGroups[group] || [];
            if (!list.length) return null;
            const cOn = list.filter(k => settings[k]).length;
            const active = featureList.category === group;
            return chip("cat-" + group, cOn ? tr(label) + " (" + cOn + ")" : tr(label), active, () => setFeatureFilterCategory(active ? "all" : group), bcIcon(iconId, iconName));
        }) : null;
        return el(RN.View, {key:"filters"},
            el(RN.View, {key:"act-row", style:s.actionRow},
                el(RN.View, {style:s.countPill},
                    el(RN.Text, {style:s.countText}, tr("{on}/{total} active", {on:onCount, total:keys.length}))),
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6, flexWrap:"wrap", justifyContent:"flex-end", flex:1}},
                    chip("act-jump", tr("Quick Jump"), false, () => openBettercordQuickJump(null), bcIcon(18032, "SparklesIcon")),
                    featureList.status === "all" && featureList.category === "all" && !featureSearch.query.trim() ?
                        chip("act-exp", tr(allExpanded ? "Collapse all" : "Expand all"), allExpanded, toggleAllFeatureCategories, bcIcon(12956, "ChevronSmallDownIcon")) : null,
                    chip("act-edit", tr(edit ? "Done" : "Edit"), edit, () => setFeatureEdit(!edit), edit ? bcIcon(7636, "CheckmarkSmallIcon") : bcIcon(10051, "PencilIcon")))),
            el(Scroll, {horizontal:true, showsHorizontalScrollIndicator:false, contentContainerStyle:[s.chipRow, {paddingBottom:showCats ? 2 : 6}]}, pills.filter(Boolean)),
            showCats ? el(Scroll, {horizontal:true, showsHorizontalScrollIndicator:false, contentContainerStyle:[s.chipRow, {paddingTop:4, paddingBottom:6}]}, catPills.filter(Boolean)) : null);
    }
    function FeatureListBar() { return null; }
    // A row's star (pin) and eye (hide) controls while editing.
    function FeatureEye(props) {
        useSettings("hiddenFeatures"); useSettings("pinnedFeatures");
        const s = useFeatureBarStyles();
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View, hidden = featureHidden(props.feature), pinned = featurePinned(props.feature);
        const EyeIcon = hidden ? bcIcon(6984, "EyeSlashIcon") : bcIcon(6986, "EyeIcon");
        const StarIcon = bcIcon(9891, "StarIcon");
        return el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8}},
            el(Press, {onPress:() => setFeaturePinned(props.feature, !pinned), style:pinned ? s.starOn : s.eyeOff, hitSlop:{top:6, bottom:6, left:6, right:6},
                accessibilityRole:"switch", accessibilityState:{checked:pinned}, accessibilityLabel:tr(pinned ? "Unpin" : "Pin") + ": " + props.label},
                el(StarIcon, {size:"sm", color:pinned ? s.starIcon.color : s.eyeOffIcon.color})),
            el(Press, {onPress:() => setFeatureHidden(props.feature, !hidden), style:hidden ? s.eyeOff : s.eye, hitSlop:{top:6, bottom:6, left:6, right:6},
                accessibilityRole:"switch", accessibilityState:{checked:!hidden}, accessibilityLabel:tr(hidden ? "Show" : "Hide") + ": " + props.label},
                popIn(hidden ? "eye:off" : "eye:on", el(EyeIcon, {size:"sm", color:hidden ? s.eyeOffIcon.color : s.eyeIcon.color}))));
    }
    // The Hidden features row's arrow, pointing down while closed and up while open.
    function HiddenChevron() {
        useSettings("hiddenFeatures");
        const Chevron = bcIcon(12956, "ChevronSmallDownIcon");
        return el(RN.View, {style:{transform:[{rotate:featureList.open ? "180deg" : "0deg"}]}}, el(Chevron, {size:"sm"}));
    }
    // The Features list: search bar + status/category filter pills + pinned favorites + collapsible hidden features.
    function featuresPage(groups, keyOf) {
        let header = null, built = null;
        return function BettercordFeaturesPage() {
            useFeatureSearch(); useSettings(); useLanguage();
            React.useEffect(() => () => { featureSearch.query = ""; featureSearch.cache = null; featureList.edit = false; featureList.open = false; featureList.status = "all"; featureList.category = "all"; }, []);
            const List = SettingsList || (SettingsList = inspectedExport(16752, "SettingsList"));
            if (!React || !List) return null;
            if (!header) header = el(RN.View, {key:"bettercord-header"}, el(SafeModeBanner, {key:"safemode"}), el(ReloadBanner, {key:"reload"}), el(FeatureSearchBar, {key:"search"}), el(FeatureFilterBar, {key:"filters"}), el(FeatureListBar, {key:"bar"}));
            const query = featureSearch.query.trim(), ids = query ? featureMatches(query) : null, edit = featureList.edit;
            const hidden = hiddenFeatureKeys(), pinned = pinnedFeatureKeys(), recent = recentFeatureKeys(), open = featureList.open;
            const st = featureList.status, cat = featureList.category;
            const useAccordion = !edit && !ids && st === "all" && cat === "all";
            const expSig = useAccordion ? Array.from(featureList.expanded).sort().join(",") : "*";
            const defMap = defaultSettings(), onSig = st === "on" || st === "off" || st === "modified" || (useAccordion && featureList.expanded.size > 0) ? Object.keys(FEATURE_ICONS).filter(k => settings[k]).join(",") : "";
            const signature = (edit ? "e" : "v") + "|" + (query ? "q" : "") + "|" + st + "|" + cat + "|" + expSig + "|" + hidden.join(",") + "|" + pinned.join(",") + "|" + (st === "recent" ? recent.join(",") : "") + "|" + (open ? 1 : 0) + "|" + onSig;
            if (built && built.signature === signature && built.ids === ids) return el(List, {node:built.node});
            const matchesFilter = id => {
                const k = keyOf[id];
                if (ids && !ids.has(id)) return false;
                if (st === "on" && !settings[k]) return false;
                if (st === "off" && settings[k]) return false;
                if (st === "modified" && Boolean(settings[k]) === Boolean(defMap[k])) return false;
                if (st === "better" && !/^better[A-Z]/.test(k)) return false;
                if (st === "beta" && !BETA_FEATURES.has(k)) return false;
                if (st === "recent" && recent.indexOf(k) < 0) return false;
                if (st === "new" && !NEW_FEATURES.has(k)) return false;
                if (st === "pinned" && pinned.indexOf(k) < 0) return false;
                if (st === "risky" && !RISKY_FEATURES[k]) return false;
                if (st === "caution" && (RISKY_FEATURES[k] || !CAUTION_FEATURES[k])) return false;
                if (st === "local" && (RISKY_FEATURES[k] || CAUTION_FEATURES[k])) return false;
                return true;
            };
            const sections = [];
            if (!edit && !ids && st === "all" && cat === "all" && pinned.length) {
                const pinIds = [];
                groups.forEach(([, list]) => list.forEach(id => { if (pinned.indexOf(keyOf[id]) >= 0) pinIds.push(id); }));
                if (pinIds.length) sections.push(section("Favorites", pinIds));
            }
            const groupKeyByLabel = {Messages:"messages", Sending:"sending", People:"people", Servers:"servers", Appearance:"appearance", Quests:"quests", Advanced:"advanced"};
            if (useAccordion) {
                const catRows = [];
                groups.forEach(([label, list]) => {
                    const gKey = groupKeyByLabel[label];
                    const visible = hidden.length ? list.filter(id => hidden.indexOf(keyOf[id]) < 0) : list;
                    if (!visible.length) return;
                    if (featureList.expanded.has(gKey)) {
                        sections.push(section(label, ["BETTERCORD_CAT_" + gKey].concat(visible)));
                    } else {
                        catRows.push("BETTERCORD_CAT_" + gKey);
                    }
                });
                if (catRows.length) sections.push(section("Categories", catRows));
            } else {
                groups.forEach(([label, list]) => {
                    if (cat !== "all" && groupKeyByLabel[label] !== cat) return;
                    let shown = list.filter(matchesFilter);
                    if (edit) shown = shown.map(id => "BETTERCORD_EDIT_" + keyOf[id]);
                    if (shown.length) sections.push(section(label, shown));
                });
            }
            if (!edit && !ids && st === "all" && cat === "all" && hidden.length) {
                const rows = ["BETTERCORD_HIDDEN_TOGGLE"];
                if (open) {
                    groups.forEach(([, list]) => list.forEach(id => { if (hidden.indexOf(keyOf[id]) >= 0) rows.push(id); }));
                    rows.push("BETTERCORD_HIDDEN_SHOWALL");
                }
                sections.push(section("Hidden features", rows));
            }
            built = {signature, ids, node:{type:"list", ListHeaderComponent:header, sections}};
            return el(List, {node:built.node});
        };
    }
    function settingNode(key, title, description, parent) {
        const node = { type: "toggle", parent, useTitle: () => { useLanguage(); return tr(title); },
            useValue: function () { useSettings(key); return settings[key]; },
            onValueChange: value => turnOnAsking(key, value) };
        // No description, no empty second line under the title.
        if (description) node.useDescription = () => tr(description);
        return node;
    }
    // Force system font applies from the next start: React Native measures text once but re-reads the
    // font on every draw, so switching mid-session would draw the new font in space sized for the old one.
    // Force system emojis is the same: Discord's native chat draws each emoji once and keeps it.
    // Each one reopens Discord through its own native method, so no method carries two Bettercord guards.
    function askRestart(kind) {
        const font = kind === "font";
        if (!features[font ? "systemFont" : "systemEmoji"] || !RN) return;
        const on = settings[font ? "systemFont" : "systemEmoji"];
        const fromFile = on && settings[font ? "systemFontSource" : "systemEmojiSource"] === "file";
        const title = tr(font ? (fromFile ? "Use your imported font" : on ? "Use your phone's font" : "Use Discord's font") :
            (fromFile ? "Use your imported emojis" : on ? "Use your phone's emojis" : "Use Discord's emojis"));
        const body = tr(font ? "Discord needs to reopen to change the font everywhere." : "Discord needs to reopen to change the emojis everywhere.");
        const reopen = () => { reopenDiscord(); };
        // Discord's own dialog, like every other Bettercord question; Android's plain alert only if it isn't there.
        const ui = reviewUI();
        if (ui.alerts && typeof ui.alerts.show === "function") try {
            ui.alerts.show({title, body, confirmText:tr("Reopen now"), cancelText:tr("Later"), onConfirm:reopen}); return;
        } catch (_) { void _; }
        if (RN.Alert) RN.Alert.alert(title, body, [{text:tr("Later"), style:"cancel"}, {text:tr("Reopen now"), onPress:reopen}]);
    }
    // A main-list row with its own switch and a small arrow to its page. Tapping anywhere else on the row opens the page too,
    // so the arrow only has to say "there's more": no divider and no filled circle, which used to take a third of the row
    // and squeeze the title and description into a narrow column.
    // Three-tier risk classification:
    // 1. Account Risk (RISKY_FEATURES): red warning chip, warning card on page, and confirmation dialog before turning ON.
    // 2. Client-Only (CLIENT_ONLY_FEATURES): blue info chip clarifying local/client-side scope vs server checks.
    // 3. Safe (everything else): local UI, QoL, or privacy enhancements.
    const RISKY_FEATURES = {
        badges:() => tr("Plays simulated desktop PC game heartbeats toward Discord badges. This violates Discord's Terms of Service and could get your account flagged or suspended."),
        quests:() => tr("Auto-completes Quests in the background using desktop heartbeats. Discord may pause Quests or restrict accounts that automate them."),
        platformSpoof:() => tr("Spoofs your Gateway identify payload (desktop, web, or console) from Android. Discord does not allow this and it could put your account at risk."),
        silentDelete:() => tr("Edits your message to blank before deleting it, creating extra rapid API calls for every delete."),
        silentEdit:() => tr("Re-sends your edited text as a brand-new message and deletes the original, changing the message ID and making extra API calls."),
        fastDeleteChannels:() => tr("Deletes channels immediately with no confirmation prompt. Channel deletion is permanent and cannot be undone."),
        typingSpoofer:() => tr("Sends repeated typing indicator events to Discord servers for testing. Includes a mandatory auto-stop timer."),
        alwaysOnline:() => tr("Sends presence keep-alive updates to resist going Idle. Discord may flag automated presence activity."),
        autoReact:() => tr("Automatically reacts to messages matching your chosen channel rule (3s+ cooldown). Automating reactions violates Discord's ToS.")
    };
    const CLIENT_ONLY_FEATURES = {nitroThemes:1, appIcons:1, forceKrisp:1, channelSummaries:1, losslessUploadV2:1, soundmojiUnlock:1, superReactionsUx:1, mediaVoiceExperiments:1, betterForwards:1};
    // #69 starter: compact non-blocking risk metadata distinguishing local/cosmetic tweaks from server-touching toggles.
    const CAUTION_FEATURES = {
        accountSwitcher: "Stores multi-account session tokens locally and switches active accounts with Discord servers.",
        hypeSquad: "Sends an API request to Discord servers to change or clear your HypeSquad house.",
        fakeDeafen: "Sends spoofed voice mute/deafen state to Discord voice servers while keeping audio open locally.",
        customRPC: "Publishes custom Rich Presence activity data to Discord Gateway servers.",
        unlockStreamQuality: "Overrides client-side Nitro stream quality caps and sends higher-bitrate params to voice servers.",
        unlockSoundboard: "Attempts cross-server soundboard playback checks that Discord servers may still reject.",
        unlockSpotifyFree: "Bypasses client-side Spotify Premium checks; Spotify API limits still apply.",
        freeNitro: "Sends fake-Nitro emojis and stickers as image links to Discord servers; repeated sticker links can trigger spam strikes (one user reported a 1-day mute/strike)."
    };
    const RISK_CHIP_CAUTION_DARK = {row:{flexDirection:"row", flexWrap:"wrap", gap:6, marginTop:4, marginBottom:4},
        chip:{flexDirection:"row", alignItems:"center", gap:4, minHeight:22, paddingVertical:2, paddingLeft:6, paddingRight:8, borderRadius:11,
            backgroundColor:"#f0b23229"}, text:{color:"#f0b232", fontSize:12, fontWeight:"600"}};
    const RISK_CHIP_CLIENT_DARK = {row:{flexDirection:"row", flexWrap:"wrap", gap:6, marginTop:4, marginBottom:4},
        chip:{flexDirection:"row", alignItems:"center", gap:4, minHeight:22, paddingVertical:2, paddingLeft:6, paddingRight:8, borderRadius:11,
            backgroundColor:"#5865f224"}, text:{color:"#8ea1ff", fontSize:12, fontWeight:"600"}};
    function featureRiskMeta(key) {
        if (!key || typeof key !== "string") return {level:"local", label:"Local Only", scope:"Local · Stays on this device"};
        if (RISKY_FEATURES[key]) return {level:"account-risk", label:"Account Risk", scope:"Account Risk · Talks to Discord API"};
        if (CAUTION_FEATURES[key]) return {level:"caution", label:"Server Caution", scope:"Caution · Touches Discord servers or spoofs state"};
        if (CLIENT_ONLY_FEATURES[key]) return {level:"client", label:"Client-Only", scope:"Client-Only · Local to this device"};
        return {level:"local", label:"Local Only", scope:"Safe · Local to this device"};
    }
    function CapabilityDescription(props) {
        useLanguage();
        const Text = inspectedExport(5762, "Text");
        const isCaution = !!(props && props.caution);
        const s = isCaution
            ? useThemed("riskChipCaution", c => ({row:RISK_CHIP_CAUTION_DARK.row,
                chip:cloneRecord(RISK_CHIP_CAUTION_DARK.chip, {backgroundColor:c.BACKGROUND_FEEDBACK_WARNING || "#f0b23229"}),
                text:cloneRecord(RISK_CHIP_CAUTION_DARK.text, {color:c.TEXT_FEEDBACK_WARNING || "#f0b232"})}), RISK_CHIP_CAUTION_DARK)
            : useThemed("riskChipClient", c => ({row:RISK_CHIP_CLIENT_DARK.row,
                chip:cloneRecord(RISK_CHIP_CLIENT_DARK.chip, {backgroundColor:c.TOGGLEBUTTON_BACKGROUND_SELECTED || c.MENTION_BACKGROUND || "#5865f224"}),
                text:cloneRecord(RISK_CHIP_CLIENT_DARK.text, {color:c.TEXT_LINK || "#8ea1ff"})}), RISK_CHIP_CLIENT_DARK);
        const label = tr(isCaution ? "Server Caution" : "Client-Only");
        const Icon = isCaution ? bcIcon(8104, "WarningIcon") : bcIcon(5975, "CircleInformationIcon");
        const hintText = props && props.hint ? tr(props.hint) : "";
        return el(RN.View, {accessible:true, accessibilityLabel:label + (hintText ? ". " + hintText : "")},
            el(RN.View, {style:s.row},
                el(RN.View, {style:s.chip},
                    el(Icon, {size:"xxs", color:s.text.color}),
                    el(RN.Text, {numberOfLines:1, style:s.text}, label))),
            Text ? el(Text, {variant:"text-sm/medium", color:"text-muted"}, hintText) : el(RN.Text, {style:{color:"#949ba4", fontSize:14}}, hintText));
    }
    function featureActiveNote(key) {
        if (!settings[key]) return "";
        if (key === "voiceVolumeBoost") return tr("Active: {n}% max", {n:settings.voiceVolumeBoostMax || 400});
        if (key === "voiceSleepTimer") return tr("Active: {n} min", {n:settings.voiceSleepTimerMinutes || 30});
        if (key === "quietHours") return tr("Active: {start}-{end}", {start:quietHoursFormat(settings.quietHoursStart), end:quietHoursFormat(settings.quietHoursEnd)});
        if (key === "amoledPreset") return tr("{palette} \u00B7 {accent}", {palette:settings.amoledPresetPalette || "amoled", accent:settings.amoledPresetAccent === "custom" ? (settings.amoledPresetCustomHex || "#5865F2") : (settings.amoledPresetAccent || "blurple")});
        if (key === "aiReply") return settings.aiReplyProvider === "nano" ? "Gemini Nano" : settings.aiReplyProvider === "local" ? tr("Local AI") : (settings.aiReplyModel || settings.aiReplyProvider || "gemini");
        if (key === "forceMobileNotifications") return settings.forceNotifyThisDevice ? tr("Active") : tr("This device muted");
        if (key === "customThemes") { const cur = customThemesActiveEntry(); return cur ? tr("Theme: {name}", {name:cur.name}) : ""; }
        if (key === "quests") return quest.running ? tr("Running: {name}", {name:quest.running.name}) : "";
        if (key === "noDelete") return pl(deleted.size, "{n} kept", "{n} kept");
        if (key === "cleanLinks") return cleanLinksState.count ? pl(cleanLinksState.count, "{n} cleaned", "{n} cleaned") : "";
        if (key === "autoMuteNewGuilds") return autoMuteGuildState.mutedCount ? pl(autoMuteGuildState.mutedCount, "{n} muted", "{n} muted") : "";
        if (key === "translate") return tr("Language: {lang}", {lang:settings.translateLanguage || "en"});
        if (key === "translateOutgoing") return tr("Target: {lang}", {lang:settings.translateOutgoingLang || "es"});
        if (key === "customRPC") return settings.customRPCName || "Bettercord";
        if (key === "customIdle") return tr("{n} min", {n:settings.customIdleMinutes || 10});
        if (key === "platformSpoof") return settings.platformSpoofDevice || "desktop";
        if (key === "messageHighlight") return settings.messageHighlightThickness === 0 ? tr("Bar: None") : tr("Bar: {n} dp", {n:(settings.messageHighlightThickness || 2) * 2});
        if (key === "materialYou") return settings.materialYouTint || "balanced";
        if (key === "iconPacks") return settings.iconPacksTheme ? tr("Themed") : tr("Custom");
        if (key === "fakeDeafen") return settings.fakeDeafenMuteMic ? tr("Mic muted") : tr("Mic open");
        if (key === "unlockStreamQuality") return settings.unlockStreamQualityPreset || "1080p60";
        if (key === "pinDMs") return pl(pinDMsIds().length, "{n} pinned", "{n} pinned");
        if (key === "favoriteChannels") return pl(favoriteChannelsParse().length, "{n} starred", "{n} starred");
        if (key === "localBookmarks") return pl(localBookmarksMap.size, "{n} saved", "{n} saved");
        if (key === "achievements") return tr("{done} / {total} unlocked", {done:Object.keys(achievementsBucket().unlocked).length, total:ACHIEVEMENTS_LIST.length});
        if (key === "performanceBoost") return dlogHeap();
        if (key === "voiceOptions") return settings.voiceOptionsVolume ? tr("Vol {n}%", {n:settings.voiceOptionsVolumeLevel}) : "";
        if (key === "callConfirm") return settings.callConfirmMode === "always" ? tr("Always ask") : tr("Confirm");
        return "";
    }
    const FEATURE_SCOPE_NOTES = {
        smoothAnimations: "Natively scales Reanimated 4 UI-thread worklets (sheets, drawers, modals, springs), CSS transitions, RN Animated, and screen push/pop transitions live; Android system dialogs & IME follow OS Animator scale",
        customAddons: "Experimental (untested on-device) · Local JS sandbox paused automatically in Safe Mode",
        customWallpaper: "Local to this device · Renders behind chats/DMs or Discord UI; cleans replaced local files",
        nitroThemes: "Client-only · Local gradient themes visible only on your device",
        appIcons: "Client-only · Launcher icon unlock on this device only",
        localEdit: "Client-only · Edits appear only on your device",
        serverEdit: "Client-only · Server names/icons change only on your device",
        localNicknames: "Client-only · Private nicknames visible only on your device",
        hiddenChannels: "Shows locked channel names/topics only — message history stays server-restricted",
        noDelete: "Local only · Logs deletions/edits received while Discord is open on this phone",
        fakeDeafen: "Keeps voice audio active locally while appearing muted/deafened to others",
        performanceBoost: "Blocks JS trackers & /science beacons and trims caches; native C++ renderer is unchanged"
    };
    function featureHonestScope(key) {
        const note = key && FEATURE_SCOPE_NOTES[key] ? tr(FEATURE_SCOPE_NOTES[key]) : "";
        const caution = key && CAUTION_FEATURES[key] ? tr(CAUTION_FEATURES[key]) : "";
        if (caution && note) return caution + " \u00b7 " + note;
        if (note) return note;
        if (caution) return caution;
        const meta = featureRiskMeta(key);
        const tags = [tr(meta.scope)];
        if (key && RELOAD_REQUIRED_KEYS.has(key)) tags.push(tr("Requires restart"));
        return tags.join(" \u00b7 ");
    }
    function descriptionHookFor(key, hint) {
        if (!hint) return undefined;
        if (key && RISKY_FEATURES[key]) return () => el(RiskyDescription, {hint});
        if (key && CAUTION_FEATURES[key]) return () => el(CapabilityDescription, {hint, caution:true});
        if (key && CLIENT_ONLY_FEATURES[key]) return () => el(CapabilityDescription, {hint});
        return () => {
            useSettings(key);
            const extra = featureActiveNote(key);
            const scope = featureHonestScope(key);
            return tr(hint) + (extra ? " (" + extra + ")" : "") + " — " + scope;
        };
    }
    function resetFeatureRow(ui, defaults) {
        if (!defaults || typeof defaults !== "object") return null;
        return actionRow(ui, "reset-feat", "Reset this feature to defaults", "Restores only this page's options without touching other Bettercord settings.", () => {
            Object.keys(defaults).forEach(k => setSetting(k, defaults[k]));
            haptic("IMPACT_LIGHT");
            reviewToast(ui, "Options reset", bcIcon(7683, "CircleCheckIcon"));
        }, false);
    }
    // Cancelling remounts the switch (riskCancels is in its key), so a native switch that already slid on slides back.
    let riskCancels = 0;
    function turnOnAsking(key, value) {
        if (!value || !RISKY_FEATURES[key] || settings[key]) { setSetting(key, value); return; }
        const cancel = () => { riskCancels++; notify(key); };
        const title = tr("Account Risk — Enable anyway?"), body = RISKY_FEATURES[key](), yes = tr("Turn on"), ui = reviewUI();
        const confirm = () => { animateLayout(); setSetting(key, true); };
        if (ui.alerts && typeof ui.alerts.show === "function") try {
            ui.alerts.show({title, body, confirmText:yes, cancelText:tr("Cancel"), confirmColor:(inspectedExport(1191, "ButtonColors") || {}).RED, onConfirm:confirm, onCancel:cancel}); return;
        } catch (_) { void _; }
        if (RN && RN.Alert) RN.Alert.alert(title, body, [{text:tr("Cancel"), style:"cancel", onPress:cancel}, {text:yes, style:"destructive", onPress:confirm}],
            {cancelable:true, onDismiss:cancel});
        else cancel();
    }
    // Soft tinted pills in sentence case: they flag the risk without shouting over the rest of the list.
    const RISK_CHIP_DARK = {row:{flexDirection:"row", flexWrap:"wrap", gap:6, marginTop:4, marginBottom:4},
        chip:{flexDirection:"row", alignItems:"center", gap:4, minHeight:22, paddingVertical:2, paddingLeft:6, paddingRight:8, borderRadius:11,
            backgroundColor:"#f23f431f"}, text:{color:"#f57376", fontSize:12, fontWeight:"600"}};
    // The row's description with the Account Risk chip above it, tinted in Discord's danger red.
    function RiskyDescription(props) {
        useLanguage();
        const s = useRiskChips();
        const Text = inspectedExport(5762, "Text");
        return el(RN.View, {accessible:true, accessibilityLabel:tr("Account Risk") + ". " + tr(props.hint)},
            riskChips(s),
            Text ? el(Text, {variant:"text-sm/medium", color:"text-muted"}, tr(props.hint)) : el(RN.Text, {style:{color:"#949ba4", fontSize:14}}, tr(props.hint)));
    }
    function riskChips(s, flush) {
        const chip = (key, Icon, label) => el(RN.View, {key, style:s.chip},
            el(Icon, {size:"xxs", color:s.text.color}),
            el(RN.Text, {numberOfLines:1, style:s.text}, tr(label)));
        return el(RN.View, {style:flush ? [s.row, {marginTop:0, marginBottom:0}] : s.row}, chip("risky", bcIcon(8104, "WarningIcon"), "Account Risk"));
    }
    function useRiskChips() {
        return useThemed("riskChips", c => ({row:RISK_CHIP_DARK.row,
            chip:cloneRecord(RISK_CHIP_DARK.chip, {backgroundColor:c.BACKGROUND_FEEDBACK_CRITICAL}),
            text:cloneRecord(RISK_CHIP_DARK.text, {color:c.TEXT_FEEDBACK_CRITICAL})}), RISK_CHIP_DARK);
    }
    // The top of an Account Risk feature's page: a red-tinted card that names the risk clearly.
    const RISK_CARD_DARK = {card:{borderRadius:16, borderWidth:1, borderColor:"#f23f4355", backgroundColor:"#f23f4318", paddingHorizontal:16, paddingVertical:14, gap:8,
        flexDirection:"row", alignItems:"flex-start"}, badge:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#f23f4329"},
        accent:{color:"#f23f43"}};
    function BettercordRiskCard(props) {
        const s = useRiskChips(), c = useThemed("riskCard", t => {
            const critText = t.TEXT_FEEDBACK_CRITICAL || t.TEXT_DANGER || "#f23f43";
            const critBg = t.BACKGROUND_FEEDBACK_CRITICAL || "#f23f4318";
            return {
                card:cloneRecord(RISK_CARD_DARK.card, {borderColor:t.BORDER_FEEDBACK_CRITICAL || critText, backgroundColor:critBg}),
                badge:cloneRecord(RISK_CARD_DARK.badge, {backgroundColor:critBg}),
                accent:{color:critText}
            };
        }, RISK_CARD_DARK);
        const Warn = bcIcon(8104, "WarningIcon");
        return el(RN.View, {key:props.key, style:[c.card, {gap:12}], accessible:true, accessibilityLabel:tr("Account Risk") + ". " + tr(props.body)},
            el(RN.View, {style:c.badge}, el(Warn, {size:"sm", color:c.accent.color})),
            el(RN.View, {style:{flex:1, gap:4}},
                el(RN.Text, {style:[s.text, {fontSize:14, fontWeight:"700", color:c.accent.color}]}, tr("Account Risk")),
                badgeText(tr(props.body), "text-sm/medium", "text-default", {fontSize:14})));
    }
    function riskCard(key, body) {
        return el(BettercordRiskCard, {key, body});
    }
    function clientOnlyCard(key, body) {
        return statusCard(key, tr(body), {title:tr("Client-Only"), IconComponent:bcIcon(5975, "CircleInformationIcon"), accent:true});
    }
    let stackNavigation, trailingSwitch, trailingChevron;
    function SubpageTrailing(props) {
        useSettings(props.setting);
        // Kept once found; a missing one is looked up again next render, in case its module loads later.
        const FormSwitch = trailingSwitch || (trailingSwitch = inspectedExport(7713, "FormSwitch"));
        const Chevron = trailingChevron || (trailingChevron = inspectedExport(7720, "ChevronSmallRightIcon"));
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const on = !!settings[props.setting];
        return el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:2}},
            FormSwitch ? el(FormSwitch, {key:"switch:" + riskCancels, value:on, accessibilityLabel:props.label, onValueChange:value => turnOnAsking(props.setting, value)}) : null,
            // A 24 dp arrow with a full 44 dp touch target, the same arrow Discord puts on rows that open a page.
            el(Press, {style:{width:24, height:24, alignItems:"center", justifyContent:"center", marginRight:-4}, onPress:props.open,
                accessibilityRole:"button", accessibilityLabel:tr("More options"), hitSlop:{top:10, bottom:10, left:8, right:10}},
                Chevron ? el(Chevron, {size:"sm"}) : el(RN.Text, {style:{fontSize:18, color:"#b5bac1"}}, "\u203A")));
    }
    const WRAPPED_FEATURE_PAGES = new Set();
    const FEATURE_PAGE_ROUTES = new Map();
    function featureRouteId(key) { return FEATURE_PAGE_ROUTES.get(key) || ("BETTERCORD_" + String(key || "").toUpperCase()); }
    const FEATURE_SUB_DEFAULTS = new Map();
    function featureSubDefaults(key) {
        if (!key) return null;
        if (FEATURE_SUB_DEFAULTS.has(key)) return FEATURE_SUB_DEFAULTS.get(key);
        const defs = defaultSettings(), out = {};
        let count = 0;
        Object.keys(defs).forEach(k => {
            if (k !== key && featureFor(k) === key) { out[k] = defs[k]; count++; }
        });
        const res = count > 0 ? out : null;
        FEATURE_SUB_DEFAULTS.set(key, res);
        return res;
    }
    const FEATURE_SHELL_DARK = {
        bar:{backgroundColor:"#232428", borderRadius:18, borderWidth:1, borderColor:"rgba(255,255,255,0.08)", marginHorizontal:12, marginTop:10, marginBottom:4, paddingHorizontal:14, paddingVertical:13, gap:10},
        icon:{width:42, height:42, borderRadius:13, alignItems:"center", justifyContent:"center", backgroundColor:"#4e50584d"},
        iconOn:{width:42, height:42, borderRadius:13, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f22e"},
        tag:{paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#4e50584d"},
        tagOn:{paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#23a55a26"},
        tagRisk:{paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#f23f4329"},
        tagClient:{paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#5865f226"},
        tagBeta:{paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#9b84ff2c"},
        tagWarn:{paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#f0b23229"},
        btn:{width:44, height:44, borderRadius:14, alignItems:"center", justifyContent:"center", backgroundColor:"#4e505840"},
        btnPin:{width:44, height:44, borderRadius:14, alignItems:"center", justifyContent:"center", backgroundColor:"#f0b23229"}
    };
    const HONEST_STATUS_TAGS = {
        voiceChanger:["EQ PRESET", "warn"],
        dynamicPill:["BETA PILL", "warn"],
        quickEditLast:["LIVE HELPER", "ok"],
        betterSessions:["LOCAL LABEL", "warn"]
    };
    function FeaturePageShell(props) {
        const key = props.featureKey;
        useSettings(key);
        useSettings("pinnedFeatures");
        useLanguage();
        const ui = reviewUI();
        const s = useThemed("featureShell", c => ({
            bar:cloneRecord(FEATURE_SHELL_DARK.bar, {backgroundColor:c.CARD_BACKGROUND_DEFAULT || "#232428", borderColor:c.BORDER_SUBTLE || "rgba(255,255,255,0.08)"}),
            icon:cloneRecord(FEATURE_SHELL_DARK.icon, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#4e50584d"}),
            iconOn:cloneRecord(FEATURE_SHELL_DARK.iconOn, {backgroundColor:c.TOGGLEBUTTON_BACKGROUND_SELECTED || c.MENTION_BACKGROUND || "#5865f22e"}),
            tag:cloneRecord(FEATURE_SHELL_DARK.tag, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#4e50584d"}),
            tagOn:cloneRecord(FEATURE_SHELL_DARK.tagOn, {backgroundColor:c.BACKGROUND_FEEDBACK_POSITIVE || "#23a55a26"}),
            tagRisk:cloneRecord(FEATURE_SHELL_DARK.tagRisk, {backgroundColor:c.BACKGROUND_FEEDBACK_CRITICAL || "#f23f4329"}),
            tagClient:cloneRecord(FEATURE_SHELL_DARK.tagClient, {backgroundColor:c.TOGGLEBUTTON_BACKGROUND_SELECTED || c.MENTION_BACKGROUND || "#5865f226"}),
            tagBeta:cloneRecord(FEATURE_SHELL_DARK.tagBeta, {backgroundColor:c.MENTION_BACKGROUND || c.BACKGROUND_MOD_SUBTLE || "#9b84ff2c"}),
            tagWarn:cloneRecord(FEATURE_SHELL_DARK.tagWarn, {backgroundColor:c.BACKGROUND_FEEDBACK_WARNING || "#f0b23229"}),
            btn:cloneRecord(FEATURE_SHELL_DARK.btn, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#4e505840"}),
            btnPin:cloneRecord(FEATURE_SHELL_DARK.btnPin, {backgroundColor:c.BACKGROUND_FEEDBACK_WARNING || "#f0b23229"}),
            fgStrong:{color:c.TEXT_STRONG || "#f2f3f5"},
            fgMuted:{color:c.TEXT_MUTED || "#949ba4"},
            fgOn:{color:c.TEXT_POSITIVE || "#45d483"},
            fgRisk:{color:c.TEXT_FEEDBACK_CRITICAL || c.TEXT_DANGER || "#f57376"},
            fgClient:{color:c.TEXT_LINK || "#94a8ff"},
            fgBeta:{color:c.TEXT_BRAND || "#c4b5fd"},
            fgWarn:{color:c.TEXT_FEEDBACK_WARNING || c.TEXT_WARNING || "#f0b232"}
        }), cloneRecord(FEATURE_SHELL_DARK, {fgStrong:{color:"#f2f3f5"}, fgMuted:{color:"#949ba4"}, fgOn:{color:"#45d483"}, fgRisk:{color:"#f57376"}, fgClient:{color:"#94a8ff"}, fgBeta:{color:"#c4b5fd"}, fgWarn:{color:"#f0b232"}}));
        if (!React || !RN) return null;
        const InnerPage = props.InnerPage;
        const Text = inspectedExport(5762, "Text");
        const FormSwitch = features[key] ? inspectedExport(7713, "FormSwitch") : null;
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const on = !!settings[key], pinned = featurePinned(key), subDefs = featureSubDefaults(key);
        const scope = featureHonestScope(key);
        const riskMeta = featureRiskMeta(key);
        const tier = riskMeta.level === "account-risk" ? [riskMeta.label, s.tagRisk, s.fgRisk.color] :
            riskMeta.level === "caution" ? [riskMeta.label, s.tagWarn, s.fgWarn.color] :
            riskMeta.level === "client" ? [riskMeta.label, s.tagClient, s.fgClient.color] :
            [riskMeta.label, s.tagOn, s.fgOn.color];
        const borderTint = !on ? null :
            riskMeta.level === "account-risk" ? {borderColor:s.fgRisk.color + "55"} :
            riskMeta.level === "caution" ? {borderColor:s.fgWarn.color + "55"} :
            {borderColor:s.fgOn.color + "4d"};
        const honestTag = HONEST_STATUS_TAGS[key] || null;
        const chipTag = (ck, lbl, st, clr) => el(RN.View, {key:ck, style:st},
            el(RN.Text, {style:{color:clr, fontSize:11, fontWeight:"700"}}, tr(lbl)));
        const doReset = () => {
            if (!subDefs) return;
            const applyReset = () => {
                Object.keys(subDefs).forEach(k => setSetting(k, subDefs[k]));
                haptic("IMPACT_LIGHT");
                reviewToast(ui, "Options reset", bcIcon(7683, "CircleCheckIcon"));
            };
            if (RN.Alert && typeof RN.Alert.alert === "function") {
                RN.Alert.alert(tr("Reset {name}?", {name:tr(props.title)}), tr("Restores all options on this page to their default values."), [
                    {text:tr("Cancel"), style:"cancel"},
                    {text:tr("Reset"), style:"destructive", onPress:applyReset}
                ]);
            } else applyReset();
        };
        const foundIcon = FEATURE_ICONS[key];
        const iconEl = foundIcon ? el(bcIcon(foundIcon[0], foundIcon[1]), on ? {size:"sm", color:s.fgClient.color} : {size:"sm"}) : null;
        const descLine = props.hint ? tr(props.hint) : (scope || "");
        return el(RN.View, {style:{flex:1}},
            el(RN.View, {key:"shell-bar", style:[s.bar, borderTint]},
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:12}},
                    iconEl ? el(RN.View, {style:on ? s.iconOn : s.icon}, iconEl) : null,
                    el(RN.View, {style:{flex:1, gap:2}},
                        Text ? el(Text, {variant:"text-md/bold", color:"text-strong", numberOfLines:2}, tr(props.title)) :
                            el(RN.Text, {style:{color:"#f2f3f5", fontSize:16, fontWeight:"700"}, numberOfLines:2}, tr(props.title)),
                        descLine ? (Text ? el(Text, {variant:"text-xs/medium", color:"text-muted", numberOfLines:3, style:{lineHeight:16}}, descLine) :
                            el(RN.Text, {style:{color:"#949ba4", fontSize:12, lineHeight:16}, numberOfLines:3}, descLine)) : null),
                    FormSwitch ? el(FormSwitch, {key:"sw:" + riskCancels, value:on, accessibilityLabel:tr(props.title),
                        onValueChange:value => { if (RISKY_FEATURES[key]) { turnOnAsking(key, value); return; } animateLayout(); setSetting(key, value); }}) : null),
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between", gap:8}},
                    el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6, flex:1}},
                        chipTag("st", on ? "Active" : "Off", on ? s.tagOn : s.tag, on ? s.fgOn.color : s.fgMuted.color),
                        chipTag("tier", tier[0], tier[1], tier[2]),
                        BETA_FEATURES.has(key) ? chipTag("beta", "BETA", s.tagBeta, s.fgBeta.color) : null,
                        honestTag ? chipTag("hstat", honestTag[0], s.tagWarn, s.fgWarn.color) : null,
                        RELOAD_REQUIRED_KEYS.has(key) ? chipTag("rel", "Restart needed", s.tagWarn, s.fgWarn.color) : null),
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                        el(Press, {key:"pin", onPress:() => setFeaturePinned(key, !pinned), style:pinned ? s.btnPin : s.btn,
                            accessibilityRole:"button", accessibilityLabel:tr(pinned ? "Unpin from Hub" : "Pin to Hub"), hitSlop:{top:8, bottom:8, left:8, right:8}},
                            el(bcIcon(9891, "StarIcon"), {size:"xs", color:pinned ? s.fgWarn.color : s.fgMuted.color})),
                        subDefs ? el(Press, {key:"rst", onPress:doReset, style:s.btn,
                            accessibilityRole:"button", accessibilityLabel:tr("Reset options"), hitSlop:{top:8, bottom:8, left:8, right:8}},
                            el(bcIcon(13933, "RefreshIcon"), {size:"xs", color:s.fgMuted.color})) : null)),
                (props.hint && scope) ? (Text ? el(Text, {variant:"text-xs/medium", color:"text-muted", style:{opacity:0.85}}, scope) :
                    el(RN.Text, {style:{color:"#949ba4", fontSize:11, opacity:0.85}}, scope)) : null,
                honestTag ? (Text ? el(Text, {variant:"text-xs/medium", color:"text-muted", style:{opacity:0.85, fontStyle:"italic"}},
                    tr(honestTag[0] === "LOCAL LABEL" ? "Stored only on this phone — Discord's servers never see these labels." :
                       honestTag[0] === "BETA PILL" ? "Shows inside Bettercord Hub only — never draws over other apps." :
                       honestTag[0] === "EQ PRESET" ? "Uses Android AudioEffect EQ/BassBoost presets on this device." :
                       "Runs locally on your phone with instant restore when turned off.")) : null) : null),
            el(RN.View, {style:{flex:1}}, el(InnerPage, props.innerProps || {})));
    }
    function nativeRegistry(registry) {
        if (!registry || !registry.ACCOUNT || registry.BETTERCORD_GENERAL) return registry;
        const next = Object.assign({}, registry);
        const icon = registry.ACCOUNT.IconComponent;
        function route(key, title, sections, parent, IconComponent) {
            const page = settingsPage(sections);
            next[key] = { type: "route", parent, useTitle: () => { useLanguage(); return tr(title); }, IconComponent: IconComponent || icon,
                screen: { route: key, getComponent: () => page } };
        }
        // About: the version and how many features are on, whether settings are saved, and where to get help.
        next.BETTERCORD_VERSION = { type: "static", parent: "BETTERCORD_GENERAL", IconComponent: bcIcon(8875, "TagIcon", icon),
            useTitle: () => "Bettercord " + revision, useDescription: function () { useSettings(); return featureSummary(); } };
        next.BETTERCORD_STATUS = { type: "static", parent: "BETTERCORD_GENERAL", IconComponent: bcIcon(5975, "CircleInformationIcon", icon),
            useTitle: () => { useLanguage(); return tr("Status"); }, useDescription: function () { useSettings(); return aboutText(); } };
        const links = [];
        function link(id, title, hint, url, iconId, iconName) {
            links.push(id);
            next[id] = { type: "pressable", parent: "BETTERCORD_GENERAL", unsearchable: true, withArrow: true, useTitle: () => { useLanguage(); return tr(title); },
                useDescription: () => tr(hint), onPress: () => openLink(url), IconComponent: bcIcon(iconId, iconName, icon) };
        }
        link("BETTERCORD_LINK_CHANGES", "What's new", "Changes in each release.", REPO + "/blob/main/CHANGELOG.md", 18032, "SparklesIcon");
        link("BETTERCORD_LINK_ISSUES", "Report a problem", "Opens a new issue on GitHub.", REPO + "/issues/new/choose", 17971, "BugIcon");
        link("BETTERCORD_LINK_SOURCE", "Source code", "Bettercord on GitHub. Free and open source (GPL-3.0).", REPO, 12505, "LinkExternalSmallIcon");
        next.BETTERCORD_BETA_FEATURES = { type: "toggle", parent: "BETTERCORD_GENERAL", useTitle: () => { useLanguage(); return tr("Beta features (Project Phoenix)"); }, useDescription: () => tr("Opt-in diagnostic bridge and lazy Settings fallback for Project Phoenix UI experiments."), useValue: function () { useSettings("betaFeatures"); return settings.betaFeatures; }, onValueChange: value => { setSetting("betaFeatures", value); if (value) phoenixBridge.probe(); } };
        next.BETTERCORD_BETA_FEATURES.IconComponent = bcIcon(18032, "SparklesIcon", icon);
        route("BETTERCORD_GENERAL", "About", [section("Bettercord", ["BETTERCORD_VERSION", "BETTERCORD_STATUS", "BETTERCORD_BETA_FEATURES"]), section("Links", links)], undefined,
            bcIcon(5975, "CircleInformationIcon", icon));
        // The nodes above stay for Discord's settings search; the page itself is the designed About page.
        next.BETTERCORD_GENERAL.screen.getComponent = () => AboutSettings;
        // The features list: each row says what it does, grouped by where you'll notice it.
        const P = "BETTERCORD_PLUGINS";
        const groups = {messages:[], sending:[], people:[], servers:[], appearance:[], quests:[], advanced:[]};
        const iconFor = key => { if (key === "listenAlong" && typeof ListenAlongRowIcon === "function") return ListenAlongRowIcon; const found = FEATURE_ICONS[key]; return found ? bcIcon(found[0], found[1], icon) : icon; };
        featureGroups = groups.keys = {messages:[], sending:[], people:[], servers:[], appearance:[], quests:[], advanced:[]};
        featureSearch.rows = []; featureSearch.cache = null;
        const groupLabel = group => (FEATURE_GROUPS.find(entry => entry[0] === group) || [])[1];
        function toggle(group, key, title, hint) {
            if (!features[key]) return;
            groups.keys[group].push(key);
            const id = "BETTERCORD_" + key.toUpperCase(); groups[group].push(id);
            featureSearch.rows.push({id, key, title, hint, group:groupLabel(group)});
            next[id] = settingNode(key, title, hint, P);
            if (hint) next[id].useDescription = descriptionHookFor(key, hint);
            next[id].IconComponent = iconFor(key);
        }
        // A switch plus a button to its own page. Tapping the row opens the page too; the page keeps
        // a short title in Discord's header, read from its route node like any Discord settings page.
        const navigators = new Map();
        function withOptions(group, key, id, title, hint, pageTitle, page) {
            if (!features[key]) return;
            groups.keys[group].push(key);
            // Option pages are built only for patched settings, so unpatched ones leave no nodes behind.
            if (typeof page === "function" && !page.prototype) page = page();
            if (page && page.sections && page.page) { route(id, pageTitle, page.sections, P, iconFor(key)); const Page = page.page; next[id].screen.getComponent = () => Page; }
            else if (Array.isArray(page)) route(id, pageTitle, page, P, iconFor(key));
            else { route(id, pageTitle, [], P, iconFor(key)); next[id].screen.getComponent = () => page; }
            WRAPPED_FEATURE_PAGES.add(key);
            FEATURE_PAGE_ROUTES.set(key, id);
            const innerGetComp = next[id].screen.getComponent;
            const WrappedFeaturePage = innerProps => el(FeaturePageShell, {featureKey:key, title, hint, InnerPage:innerGetComp(), innerProps});
            next[id].screen.getComponent = () => WrappedFeaturePage;
            const screen = next[id].screen, rowId = id + "_ROW";
            const open = () => {
                const navigation = navigators.get(rowId);
                if (!navigation) {
                    if (settings.debugLog) try { dlog("W", "nav", "withOptions missing navigation for " + String(screen.route)); } catch (_) { void _; }
                    return;
                }
                try {
                    const navMod = safeRequire(16755);
                    if (navMod && typeof navMod.onRouteSettingOnPress === "function") {
                        navMod.onRouteSettingOnPress({navigation, screen});
                        return;
                    }
                } catch (_) { void _; }
                try {
                    if (typeof navigation.navigate === "function") navigation.navigate(screen.route);
                } catch (err) {
                    if (settings.debugLog) try { dlog("W", "nav", "withOptions navigate failed for " + String(screen.route) + ": " + err); } catch (_) { void _; }
                }
            };
            groups[group].push(rowId);
            featureSearch.rows.push({id:rowId, key, title, hint, page:pageTitle, group:groupLabel(group)});
            next[rowId] = { type: "pressable", parent: P, unsearchable: true, useTitle: () => { useLanguage(); return tr(title); }, onPress: open, IconComponent: iconFor(key),
                useTrailing: function () {
                    // Called as a hook by Discord's row, so it can read the settings stack it's in.
                    // Resolved once, so the row always calls the same number of hooks.
                    if (stackNavigation === undefined) stackNavigation = inspectedExport(1506, "useStackNavigation") || null;
                    navigators.set(rowId, stackNavigation ? stackNavigation() : null);
                    return el(SubpageTrailing, {setting:key, label:tr(title), open});
                } };
            if (hint) next[rowId].useDescription = descriptionHookFor(key, hint);
        }
        // Option IDs are the ones earlier releases used, so nothing that points at them moves.
        const OPTION_IDS = {emojis:"BETTERCORD_EMOJIS", stickers:"BETTERCORD_STICKERS", hyperlinks:"BETTERCORD_HYPERLINKS", pastelAll:"BETTERCORD_PASTELALL", pastelContent:"BETTERCORD_PASTELCONTENT", piDmHeader:"BETTERCORD_PI_DM", piUserList:"BETTERCORD_PI_LIST", piProfile:"BETTERCORD_PI_PROFILE", piHideMobile:"BETTERCORD_PI_MOBILE"};
        const option = (key, title, hint, parent) => {
            const id = OPTION_IDS[key], owner = featureFor(key), node = settingNode(key, title, hint, parent);
            // Greyed out while the main switch on the features list is off.
            node.useIsDisabled = function () { useSettings(owner); return !settings[owner]; };
            next[id] = node; return id;
        };
        // Messages
        withOptions("messages", "noDelete", "BETTERCORD_NODELETE", "Keep deleted messages", "Deleted messages stay in chat, and edits keep their history.", "Deleted messages", NoDeleteSettings);
        withOptions("messages", "bulkDelete", "BETTERCORD_BULKDELETE", "Bulk delete messages", "Select multiple messages in chat and delete them all at once.", "Bulk delete", BulkDeleteSettings);
        withOptions("people", "staffTag", "BETTERCORD_STAFFTAG", "Show owner and mod tags", "Shows an Owner, Admin, Manager or Mod tag next to people's names in chat.", "Show owner and mod tags", StaffTagSettings);
        withOptions("messages", "fullImages", "BETTERCORD_FULLIMAGES", "Load full-quality images", "Pictures in chat and full screen load as uploaded, not as Discord's smaller, compressed copy.", "Load full-quality images", FullImagesSettings);
        withOptions("people", "listenAlong", "BETTERCORD_LISTENALONG", "Listen along", "Play what a friend is listening to on Spotify, from their profile. Needs Spotify Premium.", "Listen along", ListenAlongSettings);
        withOptions("people", "removedAlerts", "BETTERCORD_REMOVEDALERTS", "Alert when you're removed", "Get a heads-up when a friend unfriends you, or a server kicks or bans you.", "Alert when you're removed", RemovedAlertsSettings);
        withOptions("messages", "hideBlocked", "BETTERCORD_HIDEBLOCKED", "Hide blocked or ignored messages", "Removes the \"blocked messages\" and \"ignored messages\" rows from chat.", "Blocked and ignored", HideBlockedSettings);
        withOptions("messages", "messageHighlight", "BETTERCORD_MESSAGEHIGHLIGHT", "Message highlights", "Pick bar width and colors for replies, mentions and deleted messages.", "Message highlights", MessageHighlightSettings);
        withOptions("messages", "translate", "BETTERCORD_TRANSLATE", "Translate messages", "Shows messages in your language, using Google Translate.", "Translate messages", TranslateSettings);
        withOptions("messages", "gestures", "BETTERCORD_GESTURES", "Double-tap to reply", "Double-tap to reply, or to edit your own message.", "Tap gestures", GestureSettings);
        toggle("messages", "quickDelete", "Skip delete confirmation", "Deletes messages without asking first. Can't be undone.");
        toggle("messages", "noConfirmPin", "Skip pin confirmation", "Pins and unpins messages without asking first.");
        withOptions("messages", "alwaysTrust", "BETTERCORD_ALWAYSTRUST", "Always trust links and files", "Opens links and files without Discord's \"Are you sure?\" warnings.", "Always trust", AlwaysTrustSettings);
        toggle("messages", "jumpToTop", "Jump to first message", "A button to jump to the start of any chat.");
        toggle("messages", "favouriteAnything", "Favourite any image or video", "Star any image or video to keep it in your GIF favourites.");
        // Sending
        withOptions("sending", "freeNitro", "BETTERCORD_FREENITRO", "Send Nitro stickers and emojis as links", "Sends Nitro emojis and stickers as links that show as the image.", "Nitro stickers and emojis",
            () => ({page:FreeNitroSettings, sections:[section("Send as links", [option("emojis", "Emojis", "Emojis from other servers, and animated emojis.", "BETTERCORD_FREENITRO"),
                option("stickers", "Stickers", "Stickers from other servers. Animated ones may not move.", "BETTERCORD_FREENITRO")]),
             section("Link style", [option("hyperlinks", "Short links", "In chat it looks the same either way. Short links only change what's copied or quoted.", "BETTERCORD_FREENITRO")])]}));
        withOptions("sending", "tenorGifs", "BETTERCORD_TENORGIFS", "Bring back Tenor GIFs", "Tenor GIFs show in Discord's GIF picker again.", "Tenor GIFs", TenorSettings);
        withOptions("sending", "fixEmbeds", "BETTERCORD_FIXEMBEDS", "Fix link previews", "Links to X, Instagram, TikTok, Tumblr and more show the post.", "Link previews", FixEmbedsSettings);
        toggle("sending", "voice", "Send audio as voice messages", "Audio files are sent as voice messages. Android 10 or newer.");
        toggle("sending", "splitMessages", "Send long messages", "Type past the limit. Long messages are sent in parts.");
        toggle("sending", "noTyping", "Hide typing indicator", "Others won't see when you're typing.");
        toggle("sending", "picker", "Show file sizes when attaching", "Photos and videos in the picker show their size.");
        toggle("sending", "anonFiles", "Anonymous file names", "Files you send get a random name instead of the one on your phone.");
        withOptions("sending", "compressUploads", "BETTERCORD_COMPRESSUPLOADS", "Compress big files", "Photos, videos and audio over Discord's file size limit are made smaller to fit as you send them, instead of being refused.", "Compress big files", CompressUploadsSettings);
        withOptions("sending", "quietReplies", "BETTERCORD_QUIETREPLIES", "Reply without pinging", "Replies start with the ping off, so nobody gets pinged unless you turn it on.", "Reply without pinging", QuietRepliesSettings);
        toggle("messages", "voiceDownload", "Download voice messages", "A Download button under each voice message saves it to your phone.");
        withOptions("messages", "backgroundMedia", "BETTERCORD_BACKGROUNDMEDIA", "Keep media playing", "Voice messages and audio keep playing when you leave Discord or turn off the screen, and videos pop out into a small window.", "Keep media playing", BackgroundMediaSettings);
        toggle("messages", "dndBanners", "Banners in Do Not Disturb", "New messages still pop up at the top while you're on Do Not Disturb, without a sound.");
        toggle("sending", "clickableMentions", "Tap mentions to open profiles", "Tap an @mention in the message bar to see who it is.");
        withOptions("sending", "expandBar", "BETTERCORD_EXPANDBAR", "Expand the message bar", "A button in the corner of the message bar opens it up tall, so you can see more of what you type.", "Expand message bar", ExpandBarSettings);
        // People
        withOptions("people", "pastelize", "BETTERCORD_PASTELIZE", "Pastel name colors", "Names without a role color get a soft pastel one.", "Pastel names",
            () => ({page:PastelSettings, sections:[section("Colors", [option("pastelAll", "Replace role colors", "Every name uses its pastel color, even with a role color.", "BETTERCORD_PASTELIZE"),
                option("pastelContent", "Color message text", "What people write is colored too, in a lighter shade of their name.", "BETTERCORD_PASTELIZE")])]}));
        withOptions("people", "platformIndicators", "BETTERCORD_PLATFORMINDICATORS", "Show device indicators", "Shows which devices people are on, next to their names.", "Device indicators",
            () => ({page:PlatformSettings, sections:[section("Show icons", [option("piDmHeader", "In DMs", "Next to the name at the top of a DM.", "BETTERCORD_PLATFORMINDICATORS"),
                option("piUserList", "In lists", "Member list, friends, DM list and voice channels.", "BETTERCORD_PLATFORMINDICATORS"),
                option("piProfile", "On profiles", "Next to the name on a profile.", "BETTERCORD_PLATFORMINDICATORS")]),
             section("Avatars", [option("piHideMobile", "Hide the phone badge", "Avatars show a plain status dot, since the icons already show mobile.", "BETTERCORD_PLATFORMINDICATORS")])]}));
        toggle("people", "validUser", "Fix unknown mentions", "Shows names instead of @unknown-user.");
        toggle("people", "copyBios", "Copy profile bios", "Hold a bio to select and copy it.");
        toggle("servers", "cloneExpressions", "Clone emojis and stickers", "Tap a custom emoji or sticker in chat to add it to one of your servers.");
        toggle("people", "timeoutDuration", "Show timeout duration", "A tag next to timed-out people says how long until they can talk again.");
        withOptions("people", "hypeSquad", "BETTERCORD_HYPESQUAD", "HypeSquad house", "Join or leave a HypeSquad house from here.", "HypeSquad", HypeSquadSettings);
        withOptions("people", "customIdle", "BETTERCORD_CUSTOMIDLE", "Custom idle time", "Choose when Discord sets you to Idle, or never.", "Idle time", CustomIdleSettings);
        withOptions("people", "platformSpoof", "BETTERCORD_PLATFORMSPOOF", "Platform & device spoof", "Spoof your device preset or custom JSON in Gateway IDENTIFY and X-Super-Properties. Discord doesn't allow this.", "Platform spoof", PlatformSpoofSettings);
        toggle("people", "mutualGroupDMs", "Mutual group DMs", "Profiles show the group DMs you share with that person.");
        toggle("people", "silentLeave", "Leave group DMs silently", "Leave group DMs without the \"left the group\" message.");
        withOptions("messages", "silentEdit", "BETTERCORD_SILENTEDIT", "Edit without the (edited) mark", "Only works when your message is the latest in the chat. Others see a new message, not an edit.", "Silent edit", SilentEditSettings);
        withOptions("messages", "silentDelete", "BETTERCORD_SILENTDELETE", "Delete without a trace", "Blanks your message before deleting it, so message loggers have nothing to keep.", "Delete without a trace", SilentDeleteSettings);
        withOptions("messages", "localEdit", "BETTERCORD_LOCALEDIT", "Edit messages locally", "Change how any message reads on this phone. Only you see it.", "Edit locally", LocalEditSettings);
        withOptions("messages", "localBookmarks", "BETTERCORD_LOCALBOOKMARKS", "Local message bookmarks", "Save unlimited messages on this phone and jump back to them anytime without Nitro.", "Local bookmarks", LocalBookmarksSettings);
        if (features.localBookmarks) { route("BETTERCORD_BOOKMARKS_LIST", "Saved bookmarks", [], "BETTERCORD_LOCALBOOKMARKS", bcIcon(11621, "BookmarkIcon")); next.BETTERCORD_BOOKMARKS_LIST.screen.getComponent = () => BookmarksListPage; logScreens.bookmarks = next.BETTERCORD_BOOKMARKS_LIST.screen; }
        toggle("messages", "partialCopy", "Selective copy and quote", "Select and copy any part of a message, or copy and insert a Markdown quote.");
        withOptions("sending", "cleanLinks", "BETTERCORD_CLEANLINKS", "Clean tracking links", "Strips tracking parameters like utm_*, fbclid, igsh and si= from links you send, copy or open.", "Clean tracking links", CleanLinksSettings);
        withOptions("appearance", "hideUpsells", "BETTERCORD_HIDEUPSELLS", "Hide Nitro and Shop upsells", "Hides Nitro promo popups, Shop promo banners and Super Reaction prompts while optionally keeping Get Nitro.", "Hide Nitro & Shop upsells", HideUpsellsSettings);
        withOptions("messages", "callConfirm", "BETTERCORD_CALLCONFIRM", "Confirm before calling", "Asks before starting voice or video calls, or skips Discord's call prompt.", "Call confirmation", CallConfirmSettings);
        toggle("sending", "silentMessages", "Send silent messages", "Sends messages silently without push notifications (@silent).");
        withOptions("messages", "messageTimestamps", "BETTERCORD_MESSAGETIMESTAMPS", "Exact message timestamps", "Shows seconds in message timestamps and exact edit times.", "Exact timestamps", MessageTimestampsSettings);
        withOptions("messages", "bypassGates", "BETTERCORD_BYPASSGATES", "Bypass NSFW and spoiler gates", "Auto-reveals spoilers and bypasses client-side NSFW channel and media gates.", "NSFW and spoilers", BypassGatesSettings);
        withOptions("sending", "textTransforms", "BETTERCORD_TEXTTRANSFORMS", "Quick text transforms", "Transform messages into mock case, letter spoilers, l33tspeak or code blocks.", "Text transforms", TextTransformsSettings);
        withOptions("appearance", "hideCosmetics", "BETTERCORD_HIDECOSMETICS", "Hide profile cosmetics", "Hide avatar decorations, profile effects, nameplates and server tags.", "Profile cosmetics", HideCosmeticsSettings);
        toggle("people", "saveMediaAssets", "Save avatars and server icons", "Download or copy full-resolution avatars, banners and server icons from menus.");
        toggle("people", "roleMembers", "Role info and member viewer", "Tap any role on a profile to see its color hex, ID and cached members.");
        withOptions("appearance", "reduceAnimations", "BETTERCORD_REDUCEANIMATIONS", "Reduce chat animations", "Disables heavy super reaction burst animations and custom typing animations.", "Reduce animations", ReduceAnimationsSettings);
        toggle("advanced", "externalBrowser", "Always open links externally", "Opens all web links directly in your default browser instead of Discord's in-app browser.");
        withOptions("advanced", "unlockStreamQuality", "BETTERCORD_STREAMQUALITY", "Unlock 1080p/60fps streaming", "Unlocks Nitro-gated High Quality mobile screen sharing (1080p, 1440p or Source at 60 FPS).", "Screen share quality", StreamQualitySettings);
        toggle("people", "unlockSpotifyFree", "Unlock Spotify free features", "Bypasses Spotify Premium checks inside Discord and launches tracks in Spotify on fallback.");
        toggle("sending", "noVoiceCancel", "Prevent voice note cancel", "Stops accidental gesture slips or app switches from cancelling voice recordings.");
        toggle("advanced", "unlockSoundboard", "Unlock soundboard sounds", "Unlocks cross-server soundboard buttons & previews with local audio fallback.");
        toggle("messages", "whoReacted", "Detailed message reactors", "Auto-loads every reaction and reactor with one-tap ID copying from a message's hold menu.");
        withOptions("sending", "bypassSlowmode", "BETTERCORD_BYPASSSLOWMODE", "Bypass client slowmode lock", "Unlocks the composer during slowmode and auto-queues early messages to send when slowmode ends.", "Slowmode bypass", BypassSlowmodeSettings);
        toggle("messages", "typingNames", "Full typing usernames", "Shows full usernames instead of \"Several people are typing...\" in the typing bar.");
        withOptions("messages", "hideSystemMessages", "BETTERCORD_HIDESYSTEMMESSAGES", "Hide system messages", "Filters noisy join, boost, pin, thread creation and poll result notices from chat.", "System messages", HideSystemMessagesSettings);
        toggle("people", "quickBlockIgnore", "Skip block/ignore confirmation", "Skips Discord's multi-step confirmation sheets for instant one-tap blocking and ignoring.");
        toggle("servers", "skipOnboarding", "Skip server onboarding", "Automatically dismisses mandatory multi-page server onboarding quizzes.");
        toggle("advanced", "alwaysDeveloperMode", "Enhanced Developer Mode", "Keeps Developer Mode enabled everywhere and adds quick Copy Mention and Copy Link + ID actions.");
        toggle("appearance", "disableStickerAutopreview", "Freeze animated stickers", "Stops looping animated stickers in chat until you tap them.");
        withOptions("advanced", "performanceBoost", "BETTERCORD_PERFORMANCE_FEAT", "Performance & Speed Booster", "Stops scroll-time impression/telemetry trackers, pauses idle media, trims image cache, and suppresses nag surveys.", "Performance & Speed", PerformanceSettings);
        withOptions("messages", "pinDMs", "BETTERCORD_PINDMS", "Pin DMs to top", "Pin favorite direct messages and group DMs to the top of your Direct Messages list.", "Pinned DMs", PinDMsSettings);
        withOptions("people", "creationDate", "BETTERCORD_CREATIONDATE", "Account & server creation dates", "Shows account/server creation dates and Friends Since duration on profiles.", "Creation dates", CreationDateSettings);
        toggle("messages", "copyEmbeds", "Copy bot & webhook embeds", "Copies formatted embed titles, fields, descriptions, and media links from message hold menus.");
        toggle("messages", "revealMaskedLinks", "Reveal masked links", "Shows the real destination domain next to disguised Markdown links in chat.");
        withOptions("messages", "confirmReactions", "BETTERCORD_CONFIRMREACTIONS", "Confirm before reacting", "Asks before adding reactions on older messages or all messages to prevent mis-taps.", "Confirm reactions", ConfirmReactionsSettings);
        withOptions("messages", "keywordAlerts", "BETTERCORD_KEYWORDALERTS", "Local keyword highlights", "Highlights messages matching your custom keywords and notifies you locally.", "Keyword highlights", KeywordAlertsSettings);
        withOptions("appearance", "cleanComposer", "BETTERCORD_CLEANCOMPOSER", "Clean chat input buttons", "Individually hide the Gift Nitro, Apps/Commands, or Voice Message buttons in chat.", "Clean composer", CleanComposerSettings);
        withOptions("people", "friendInvites", "BETTERCORD_FRIENDINVITES", "Direct friend invite links", "Create, copy, share, and revoke direct discord.gg friend invite links.", "Friend invites", FriendInvitesSettings);
        toggle("sending", "quoteForward", "Quote & forward anywhere", "Forward any message (text, attachments, embeds) to any DM or chat, bypassing forward limits.");
        toggle("people", "copyProfileDetails", "Copy profile info & connections", "One-tap copy sheet on profiles for username, display name, bio, pronouns, ID, creation date, and linked accounts.");
        withOptions("people", "friendConfirm", "BETTERCORD_FRIENDCONFIRM", "Unfriend & request guard", "Configure extra confirmation before removing friends or enable one-tap cleanup.", "Friend guard", FriendConfirmSettings);
        withOptions("messages", "showMeYourName", "BETTERCORD_SHOWMEYOURNAME", "Show me your name", "Displays @username next to display names and server nicknames in chat.", "Show me your name", ShowMeYourNameSettings);
        toggle("servers", "permissionsViewer", "Permissions viewer", "Hold any server, channel, or user profile to inspect all resolved Discord permissions.");
        withOptions("messages", "reverseImageSearch", "BETTERCORD_REVERSEIMAGE", "Reverse image search", "Hold any image, sticker, or avatar to search it in Google Lens, SauceNAO, TinEye, IQDB, or Yandex.", "Reverse image search", ReverseImageSearchSettings);
        toggle("advanced", "callTimer", "Live voice call timer", "Shows an always-visible live elapsed call duration timer in voice calls and headers.");
        toggle("servers", "memberCount", "Server member & online count", "Shows live online and total member counts in server hold menus using GuildMemberCountStore.");
        toggle("servers", "voiceChannelStatus", "Voice channel status editor", "View, set, or clear Voice Channel Status text from voice channel hold menus.");
        toggle("advanced", "openSpotifyInApp", "Open Spotify links in app", "Opens open.spotify.com links directly in your native Spotify Android app.");
        withOptions("advanced", "startupTimings", "BETTERCORD_STARTUPTIMINGS", "Startup & memory profiler", "View real Discord cold-start timings, Hermes JS heap stats, and trim memory.", "Startup profiler", StartupTimingsSettings);
        withOptions("people", "customRPC", "BETTERCORD_CUSTOMRPC", "Custom Rich Presence", "Rich Presence Studio with images, clickable buttons, party size, timers, and saved profiles.", "Rich Presence Studio", CustomRPCSettings);
        withOptions("people", "statusPresets", "BETTERCORD_STATUSPRESETS", "Custom status presets", "Save unlimited custom Discord statuses and switch presence in one tap.", "Status presets", StatusPresetsSettings);
        withOptions("sending", "textMacros", "BETTERCORD_TEXTMACROS", "Quick text macros & timestamps", "Expand /shrug, /tableflip, /lenny, dynamic /ts Discord timestamps and custom macros.", "Text macros", TextMacrosSettings);
        withOptions("sending", "translateOutgoing", "BETTERCORD_TRANSLATEOUT", "Translate outgoing messages", "Translate messages you send via /tr <lang> or auto-translate mode via Google Translate.", "Translate outgoing", TranslateOutgoingSettings);
        withOptions("sending", "autoSpoilerUploads", "BETTERCORD_AUTOSPOILER", "Auto-spoiler media uploads", "Automatically mark uploaded photos, videos, or all files as spoilers.", "Auto-spoiler uploads", AutoSpoilerUploadsSettings);
        withOptions("servers", "autoVoiceMute", "BETTERCORD_AUTOVOICEMUTE", "Auto-mute / deafen on voice join", "Automatically mute your mic or deafen when joining a voice channel without fighting manual unmuting.", "Auto-mute on join", AutoVoiceMuteSettings);
        withOptions("servers", "voiceLogger", "BETTERCORD_VOICELOGGER", "Voice channel join & leave alerts", "Shows an in-app toast when someone joins or leaves your current voice call and keeps a recent activity log.", "Voice alerts", VoiceLoggerSettings);
        withOptions("servers", "keepScreenAwake", "BETTERCORD_KEEPSCREENAWAKE", "Keep screen awake in calls", "Keeps your screen awake during active voice/video calls and streams.", "Keep screen awake", KeepScreenAwakeSettings);
        withOptions("servers", "callVibration", "BETTERCORD_CALLVIBRATION", "Call connect & join vibration", "Haptic feedback when a call connects, disconnects, or someone joins your empty VC.", "Call vibration", CallVibrationSettings);
        withOptions("servers", "autoMuteNewGuilds", "BETTERCORD_AUTOMUTEGUILDS", "Auto-mute new servers", "Automatically mutes and suppresses @everyone/role pings on newly joined servers.", "Auto-mute servers", AutoMuteNewGuildsSettings);
        withOptions("servers", "recentChannels", "BETTERCORD_RECENTCHANNELS", "Recent channels & DMs switcher", "Search and jump back to your last 20 visited channels, threads, and DMs.", "Recent chats", RecentChannelsSettings);
        toggle("servers", "forceKrisp", "Force Krisp fullband noise cancellation", "Unlocks Discord's highest-quality Krisp fullband voice noise cancellation on all Android phones.");
        toggle("servers", "saveExpressions", "Save emojis & stickers", "Download custom emojis and stickers to your phone or copy their full-res CDN links.");
        toggle("people", "spotifyShare", "Copy Spotify track & cover art", "Copy song/artist, track URL, or download 640px album cover art from any profile listening to Spotify.");
        toggle("people", "expandBios", "Always expand profile bios", "Shows full user profile bios immediately without tapping View Full Bio.");
        withOptions("messages", "noteIndicators", "BETTERCORD_NOTEINDICATORS", "Personal note badges", "Shows a badge on messages from people you've saved a personal Discord note on.", "Note badges", NoteIndicatorsSettings);
        withOptions("sending", "charCounter", "BETTERCORD_CHARCOUNTER", "Live character counter", "Shows a live character count and limit badge (2000/4000) in the chat composer.", "Character counter", CharCounterSettings);
        withOptions("sending", "persistentDrafts", "BETTERCORD_PERSISTENTDRAFTS", "Persistent message drafts", "Saves unsent drafts locally so they survive Discord restarts and restores them automatically.", "Persistent drafts", PersistentDraftsSettings);
        withOptions("people", "privacyQuickPanel", "BETTERCORD_PRIVACYPANEL", "Quick privacy toggles", "One-tap controls for Online/Idle/DND/Invisible status, Activity Sharing, Hide Typing, and Stealth mode.", "Privacy controls", PrivacyQuickPanelSettings);
        withOptions("appearance", "amoledPreset", "BETTERCORD_AMOLEDPRESET", "Pitch-black AMOLED theme", "Built-in pure #000000 OLED dark theme across React Native and native chat surfaces.", "AMOLED theme", AmoledPresetSettings);
        withOptions("messages", "quietHours", "BETTERCORD_QUIETHOURS", "Scheduled quiet hours", "Automatically silences in-app message banners and sounds during a daily schedule.", "Quiet hours", QuietHoursSettings);
        withOptions("messages", "shareAsQuote", "BETTERCORD_SHAREASQUOTE", "Share message as quote", "Adds a Share as quote action to message hold menus using Android's system share sheet.", "Share as quote", ShareAsQuoteSettings);
        withOptions("servers", "voiceVolumeBoost", "BETTERCORD_VOICEVOLUMEBOOST", "Voice volume boost (up to 400%)", "Raises per-user and stream voice volume sliders above Discord's 200% cap.", "Volume boost", VoiceVolumeBoostSettings);
        withOptions("servers", "voiceSleepTimer", "BETTERCORD_VOICESLEEPTIMER", "Voice call sleep timer", "Automatically disconnects from voice calls after a chosen countdown.", "Voice sleep timer", VoiceSleepTimerSettings);
        toggle("messages", "copyCodeBlocks", "Copy code blocks", "Adds a Copy code block row to message hold menus when a message has code blocks.");
        toggle("messages", "messageLinkPreview", "Preview Discord message links", "Hold messages with discord.com/channels/... links to read the linked message or jump to it.");
        withOptions("servers", "favoriteChannels", "BETTERCORD_FAVORITECHANNELS", "Pinned favorite channels", "Star any channel from its hold menu into a 1-tap Favorite Channels list.", "Favorite channels", FavoriteChannelsSettings);
        withOptions("servers", "achievements", "BETTERCORD_ACHIEVEMENTS", "Discord Achievements", "Client-side milestones and unlock toasts as you chat, react, and use Bettercord. Inspired by ilickft (Revenge).", "Achievements", AchievementsSettings);
        withOptions("messages", "wordFilter", "BETTERCORD_WORDFILTER", "Spoiler & spam word filter", "Automatically hides or spoiler-blurs incoming messages matching your filter words.", "Word filter", WordFilterSettings);
        withOptions("servers", "unreadJump", "BETTERCORD_UNREADJUMP", "Unread & mentions inbox", "Browse all channels and DMs with unread mentions or messages and jump in one tap.", "Unread inbox", UnreadJumpSettings);
        withOptions("messages", "quickReplies", "BETTERCORD_QUICKREPLIES", "Quick reply snippets", "Save reusable reply templates and send or insert them from any message hold menu.", "Quick replies", QuickRepliesSettings);
        toggle("servers", "invitePreview", "Invite link inspector", "Hold any message with a discord.gg invite link to inspect server details before joining.");
        withOptions("appearance", "smoothAnimations", "BETTERCORD_SMOOTHANIMATIONS", "Animation speed & smoothness", "Scale Reanimated 4 worklets, CSS transitions, RN Animated, and screen push/pop transitions live.", "Animation speed", SmoothAnimationsSettings);
        withOptions("messages", "chatExport", "BETTERCORD_CHATEXPORT", "Chat & channel exporter", "Export cached messages from any channel or DM to a clean TXT or HTML transcript.", "Chat exporter", ChatExportSettings);
        withOptions("people", "cleanUsernames", "BETTERCORD_CLEANUSERNAMES", "Clean username display", "Hide noisy server tags, clan badges, and decorative username flair in chat and profiles.", "Clean usernames", CleanUsernamesSettings);
        withOptions("people", "localNicknames", "BETTERCORD_LOCALNICKNAMES", "Local friend nicknames", "Set private local nicknames for anyone on your device across chat and profile menus.", "Local nicknames", LocalNicknamesSettings);
        withOptions("people", "userTimezones", "BETTERCORD_USERTIMEZONES", "User local timezones", "Save a contact's timezone locally and display their current local time beside their name.", "User timezones", UserTimezonesSettings);
        toggle("servers", "guardLeaveGroup", "Confirm leaving group DMs", "Always show Discord's confirmation alert before leaving a group DM.");
        toggle("servers", "noBandwidthKick", "Prevent AFK voice disconnect", "Keep your voice call connected instead of automatically disconnecting when idle.");
        withOptions("messages", "messageReminders", "BETTERCORD_MESSAGEREMINDERS", "Message reminders", "Schedule local reminders on any message from the hold menu and jump straight back when due.", "Message reminders", MessageRemindersSettings);
        withOptions("sending", "timestampBuilder", "BETTERCORD_TIMESTAMPBUILDER", "Discord timestamp builder", "Build and copy or insert <t:unix:style> Discord dynamic timestamps with live preview.", "Timestamp builder", TimestampBuilderSettings);
        withOptions("appearance", "customWallpaper", "BETTERCORD_CUSTOMWALLPAPER", "Custom wallpapers", "Upload a custom wallpaper from your device or URL with blur, brightness, scaling, position, and per-channel or full-UI scope.", "Custom wallpapers", CustomWallpaperSettings);
        withOptions("advanced", "customAddons", "BETTERCORD_CUSTOMADDONS", "Custom & local add-ons", "Opt-in, Safe-Mode-guarded loader to import and run local .js add-ons in an isolated sandbox.", "Custom add-ons", CustomAddonsSettings);
        withOptions("sending", "linkShortener", "BETTERCORD_LINKSHORTENER", "Built-in link shortener", "Shorten URLs in chat with /shorten: <url> or from any message's hold menu.", "Link shortener", LinkShortenerSettings);
        toggle("quests", "questRewardsBadge", "Quest rewards claim badge", "Show a live counter badge on Bettercord Hub for ready-to-claim Quest rewards & Orbs.");
        toggle("sending", "stickerConfirm", "Confirm before sending stickers", "Ask for confirmation before sending a sticker from the picker.");
        toggle("servers", "inviteConfirm", "Confirm before joining servers", "Ask for confirmation before accepting a server invite.");
        toggle("messages", "noSwipeToReply", "Disable swipe-to-reply", "Turn off Discord's swipe-to-reply gesture on chat messages.");
        toggle("sending", "noAutoEmoji", "Disable auto-emoji conversion", "Stop Discord from automatically converting typed emoticons like :) into emojis.");
        withOptions("sending", "imageEditor", "BETTERCORD_IMAGEEDITOR", "Built-in image editor", "Crop, rotate, draw, blur, add text, and adjust images before sending or from chat.", "Image editor", ImageEditorSettings);
        withOptions("messages", "betterMessageMenu", "BETTERCORD_BETTERMESSAGEMENU", "Better message menu", "Collapses Bettercord message actions into one categorized Bettercord Tools sheet.", "Better message menu", BetterMessageMenuSettings);
        withOptions("appearance", "betterMediaViewer", "BETTERCORD_BETTERMEDIAVIEWER", "Better media viewer", "Adds an Edit (pencil) button and Better Media Tools menu to the full-screen media viewer.", "Better media viewer", BetterMediaViewerSettings);
        withOptions("sending", "betterComposer", "BETTERCORD_BETTERCOMPOSER", "Better chat composer", "Adds a collapsible Bettercord Quick Bar above the chat input with 1-tap sending tools.", "Better composer", BetterComposerSettings);
        withOptions("people", "betterProfile", "BETTERCORD_BETTERPROFILE", "Better user profile card", "Adds a compact Better Profile card showing Snowflake age, timezone, nickname, and Copy ID/Avatar.", "Better profile card", BetterProfileSettings);
        withOptions("servers", "betterVoicePanel", "BETTERCORD_BETTERVOICEPANEL", "Better voice control bar", "Adds a Better Voice quick sheet button inside calls for Fake Deafen, Sleep Timer, and Volume Cap.", "Better voice panel", BetterVoicePanelSettings);
        withOptions("messages", "betterChannelMenu", "BETTERCORD_BETTERCHANNELMENU", "Better channel menu", "Groups overflow Bettercord channel hold-menu actions into one Bettercord Channel Tools sheet.", "Better channel menu", BetterChannelMenuSettings);
        withOptions("servers", "betterServerMenu", "BETTERCORD_BETTERSERVERMENU", "Better server menu", "Groups overflow Bettercord server hold-menu actions into one Bettercord Server Tools sheet.", "Better server menu", BetterServerMenuSettings);
        withOptions("appearance", "betterSettingsNav", "BETTERCORD_BETTERSETTINGSNAV", "Better settings quick jump", "Adds a 1-tap Bettercord Quick Jump button on the YouBar to reach any patch, studio, or log fast.", "Quick jump", BetterSettingsNavSettings);
        withOptions("messages", "forceMobileNotifications", "BETTERCORD_FORCEMOBILENOTIFICATIONS", "Force mobile notifications", "Forces local Android alerts for chosen accounts and devices while connected, keeping device lists private.", "Force notifications", ForceNotifySettings);
        withOptions("sending", "aiReply", "BETTERCORD_AIREPLY", "AI DM draft reply (Beta)", "Beta: 1-tap Gemini Nano, local AI, or BYOK draft replies, summaries, rewrites, and Ask AI tools without auto-sending.", "AI Companion Studio (Beta)", AiReplySettings);
        toggle("servers", "serverEmojiBrowser", "Browse & save server emojis", "Adds Browse emojis & stickers to any server hold menu with search and download.");
        withOptions("appearance", "inAppBranding", "BETTERCORD_INAPPBRANDING", "Custom in-app branding", "Customize Bettercord's Settings title, Hub wordmark, and optional chat input placeholder.", "In-app branding", InAppBrandingSettings);
        withOptions("people", "reviewDB", "BETTERCORD_REVIEWDB", "User and server reviews", "Read and write ReviewDB reviews on profiles and servers.", "Reviews", ReviewSettings);
        withOptions("people", "userNotif", "BETTERCORD_USERNOTIF", "User activity notifications", "Get notified when chosen people change status, type or message.", "Activity notifications", UserNotifSettings);
        // The two logs open from their feature's page, one level below it, like Discord's own nested settings.
        if (features.noDelete) { route("BETTERCORD_NODELETE_LOG", "Message log", [], "BETTERCORD_NODELETE", iconFor("noDelete")); next.BETTERCORD_NODELETE_LOG.screen.getComponent = () => MessageLogPage; logScreens.messages = next.BETTERCORD_NODELETE_LOG.screen; }
        if (features.userNotif) { route("BETTERCORD_USERNOTIF_LOG", "Activity log", [], "BETTERCORD_USERNOTIF", iconFor("userNotif")); next.BETTERCORD_USERNOTIF_LOG.screen.getComponent = () => ActivityLogPage; logScreens.activity = next.BETTERCORD_USERNOTIF_LOG.screen; }
        withOptions("people", "accountSwitcher", "BETTERCORD_ACCOUNTSWITCHER", "Account switcher", "Switch between Discord accounts in one tap.", "Account switcher", AccountSwitcherSettings);
        // Servers
        withOptions("servers", "readAll", "BETTERCORD_READALL", "Read all button", "A button that marks servers and DMs as read.", "Read all", ReadAllSettings);
        withOptions("servers", "hiddenChannels", "BETTERCORD_HIDDENCHANNELS", "Show hidden channels", "Channels you can't open show with a lock. Messages stay hidden.", "Hidden channels", HiddenChannelsSettings);
        withOptions("advanced", "viewRaw", "BETTERCORD_VIEWRAW", "View raw data", "Hold a message, channel, server, person or role to see its raw data and copy it.", "View raw data", ViewRawSettings);
        withOptions("servers", "serverInfo", "BETTERCORD_SERVERINFO", "Server info", "Hold a server's icon to see its details, boosts and friends there.", "Server info", ServerInfoSettings);
        withOptions("servers", "serverEdit", "BETTERCORD_SERVEREDIT", "Edit servers locally", "Give any server your own name and icon. Only you see them.", "Edit servers", ServerEditSettings);
        withOptions("servers", "cleanChannels", "BETTERCORD_CLEANCHANNELS", "Clean channel names", "Removes emoji and symbols from channel names, and can show spaces instead of dashes.", "Clean names", CleanChannelsSettings);
        toggle("servers", "pauseInvites", "Pause invites", "Hold a server's icon to pause or resume its invites. Needs Manage Server.");
        withOptions("servers", "fastDeleteChannels", "BETTERCORD_FASTDELETECHANNELS", "Fast delete channels", "Delete channels without the confirmation, or from the channel menu. There is no undo.", "Fast delete", FastDeleteChannelsSettings);
        withOptions("servers", "guildLurk", "BETTERCORD_GUILDLURK", "Preview servers without joining", "Open a server from its ID or invite link and read it without joining.", "Preview servers", GuildLurkSettings);
        // Appearance
        withOptions("appearance", "systemFont", "BETTERCORD_SYSTEMFONT", "Use your phone's font", "Replaces Discord's font everywhere with your phone's or one you import. Android 9 or newer.", "Font", SystemFontSettings);
        withOptions("appearance", "systemEmoji", "BETTERCORD_SYSTEMEMOJI", "Use your phone's emojis", "In chat, reactions and the emoji picker, or from an emoji font you import.", "Emojis", SystemEmojiSettings);
        withOptions("appearance", "hideAnything", "BETTERCORD_HIDEANYTHING", "Remove anything", "Tap a button you never use to remove it, right where it is.", "Remove anything", HideAnythingSettings);
        toggle("appearance", "youBarSettings", "Bettercord button on profile bar", "A shortcut to Bettercord next to the notifications bell.");
        toggle("appearance", "appIcons", "Unlock app icons", "Use any Discord app icon without Nitro.");
        toggle("appearance", "landscapeFull", "Full-screen chat in landscape", "Chat fills the screen sideways. Swipe from the left for servers and channels.");
        toggle("appearance", "nitroThemes", "Unlock Nitro themes", "Use Discord's gradient themes without Nitro, on this phone.");
        withOptions("appearance", "materialYou", "BETTERCORD_MATERIALYOU", "Material You colors", "Colors Discord to match your wallpaper, in light and dark.", "Material You", MaterialYouSettings);
        withOptions("appearance", "customThemes", "BETTERCORD_CUSTOMTHEMES", "Custom themes", "Install Revenge and Vendetta color themes from a link.", "Custom themes", CustomThemesSettings);
        withOptions("appearance", "iconPacks", "BETTERCORD_ICONPACKS", "Icon packs", "Replace Discord's icons with community icon packs or a custom pack.", "Icon packs", IconPacksSettings);
        // Quests
        withOptions("quests", "quests", "BETTERCORD_QUESTS", "Complete Quests automatically", "Finishes video, Play and Activity Quests in the background.", "Quests", QuestSettings);
        // Advanced
        toggle("advanced", "experiments", "Unlock Discord experiments", "Adds Dev Tools to Settings, to try features Discord is still testing.");
        withOptions("advanced", "voiceOptions", "BETTERCORD_VOICEOPTIONS", "Voice channel options", "Choose the volume, audio output and sounds for voice channels.", "Voice channel options", VoiceOptionsSettings);
        toggle("advanced", "noHandsfree", "Keep Bluetooth audio clear in calls", "Headphones stay in music quality in calls. Your phone's mic picks up your voice.");
        withOptions("advanced", "fakeDeafen", "BETTERCORD_FAKEDEAFEN", "Fake deafen", "Look deafened in a call while you can still hear. Choose whether your mic stays muted.", "Fake deafen", FakeDeafenSettings);
        withOptions("quests", "badges", "BETTERCORD_BADGES", "Complete badges automatically", "Plays real PC games in the background for game time and unique games.", "Badges", BadgeSettings);
        // Lab73 promoted features & dedicated settings pages (each is also a selectable Morphe patch in DiscordPatches.kt).
        withOptions("messages", "voiceSpeed", "BETTERCORD_VOICESPEED", "Voice-message speed pill", "Choose default voice-message playback speed (1.0x / 1.25x / 1.5x / 2.0x).", "Voice speed", VoiceSpeedSettings);
        withOptions("servers", "voiceChanger", "BETTERCORD_VOICECHANGER", "Voice changer preset (Beta)", "Applies Android audio EQ and bass-boost presets on this phone.", "Voice changer", VoiceChangerSettings);
        withOptions("sending", "undoSend", "BETTERCORD_UNDOSEND", "Undo Send delay", "Hold outgoing messages for 3, 5, or 10 seconds so you can cancel them.", "Undo Send", UndoSendSettings);
        withOptions("sending", "exifStrip", "BETTERCORD_EXIFSTRIP", "Strip JPEG EXIF metadata", "Removes GPS location, camera model, XMP, and IPTC tags on your phone before JPEG upload.", "EXIF strip", ExifStripSettings);
        withOptions("advanced", "bettercordLock", "BETTERCORD_BETTERCORDLOCK", "App biometric lock (Beta)", "Lock Discord behind your phone's fingerprint or PIN. Stays local on this device.", "Biometric lock", BettercordLockSettings);
        withOptions("appearance", "dynamicPill", "BETTERCORD_DYNAMICPILL", "Live Status Pill", "Customizable in-app status pill in Bettercord Hub showing active voice speed, typing timer, and online lock.", "Status pill", DynamicPillSettings);
        withOptions("advanced", "netInspector", "BETTERCORD_NETINSPECTOR", "Request Inspector", "View, copy, and clear redacted HTTP requests captured locally by Bettercord.", "Request Inspector", NetInspectorSettings);
        withOptions("advanced", "storageManager", "BETTERCORD_STORAGEMANAGER", "Storage Manager", "Inspect Bettercord's local footprint and clear diagnostic buffers.", "Storage Manager", StorageManagerSettings);
        withOptions("sending", "autoRetrySend", "BETTERCORD_AUTORETRYSEND", "Auto-retry failed sends", "Queues failed outgoing messages (offline, rate-limited, or server error) and retries automatically.", "Auto-retry sends", AutoRetrySendSettings);
        withOptions("messages", "quickEditLast", "BETTERCORD_QUICKEDITLAST", "Quick edit last message", "Caches your latest sent message per channel so you can copy and edit it in one tap.", "Quick edit last", QuickEditLastSettings);
        // Verified Discord 359.24 native unlocks (plain-English descriptions, zero internal IDs)
        toggle("messages", "channelSummaries", "Channel Summaries (Unlock)", "Unlocks Discord's hidden native Channel Summaries digest view on mobile. Availability still depends on the server.");
        toggle("sending", "losslessUploadV2", "Lossless image upload V2", "Turns on Discord's built-in lossless image upload option on mobile for sharper photos.");
        toggle("messages", "soundmojiUnlock", "Soundmoji & soundpacks", "Unlocks hidden Soundmoji rendering and seasonal notification soundpacks on this phone.");
        toggle("messages", "superReactionsUx", "Skip Super Reaction prompts", "Hides the First Send nag and local out-of-super-reactions alerts. Server quota still applies.");
        toggle("advanced", "mediaVoiceExperiments", "Media & Voice experiments", "Unlocks hidden mobile flags: Voice in Threads, Media Viewer Video Perf, AV1, and Stage Video.");
        // Safe / offline QoL with full user controls
        withOptions("messages", "scamLinkWarnings", "BETTERCORD_SCAMLINKWARNINGS", "Scam & phishing link warnings", "Offline detector for lookalike links, punycode domains, and fake Nitro offers before you send.", "Scam link guard", ScamLinkWarningsSettings);
        withOptions("sending", "sendGuards", "BETTERCORD_SENDGUARDS", "Pre-send secret & token guard", "Warns before accidentally sending a Discord token, API key, JWT, or private key.", "Secret guard", SendGuardsSettings);
        withOptions("sending", "stripHiddenChars", "BETTERCORD_STRIPHIDDENCHARS", "Strip hidden zero-width chars", "Removes invisible zero-width Unicode characters and text-direction overrides from messages you send.", "Hidden chars", StripHiddenCharsSettings);
        withOptions("messages", "chatMicroTools", "BETTERCORD_CHATMICROTOOLS", "Offline chat micro-tools", "Built-in calculator, dice roller, Base64/Hex/ROT13 encoder, and unit converter.", "Micro-tools", ChatMicroToolsSettings);
        withOptions("sending", "toneIndicators", "BETTERCORD_TONEINDICATORS", "Tone indicators helper", "Quick meaning guide and 1-tap copy for /s, /j, /hj, /gen, /srs, /lh, /pos, /neg, /nm.", "Tone indicators", ToneIndicatorsSettings);
        withOptions("messages", "readMoreCollapse", "BETTERCORD_READMORECOLLAPSE", "Collapse long messages", "Shortens giant walls of text into a compact preview on this phone so long posts don't flood chat.", "Collapse long", ReadMoreCollapseSettings);
        toggle("messages", "betterForwards", "Better message forwards", "Unlocks client-side Forward eligibility checks on this phone. Server rules still apply.");
        withOptions("people", "betterSessions", "BETTERCORD_BETTERSESSIONS", "Better device sessions", "Add local custom labels for your signed-in Discord devices so you can tell them apart easily.", "Device labels", BetterSessionsSettings);
        toggle("people", "showPronouns", "Show pronouns helper", "Helps surface Discord's built-in pronoun display cleanly on user profiles.");
        withOptions("messages", "betterPolls", "BETTERCORD_BETTERPOLLS", "Better poll details", "Adds total vote counts and the leading option percentage directly below polls with results.", "Poll details", BetterPollsSettings);
        // Opt-in Account Risk / testing (OFF by default, coral warning modal)
        withOptions("advanced", "typingSpoofer", "BETTERCORD_TYPINGSPOOFER", "Typing indicator spoofer (Risk)", "Account Risk: keeps the typing indicator alive for testing with a mandatory auto-stop timer.", "Typing spoofer", TypingSpooferSettings);
        withOptions("advanced", "alwaysOnline", "BETTERCORD_ALWAYSONLINE", "Always online keeper (Risk)", "Account Risk: resists Discord's automatic Idle switch while enabled. Pairs with Custom idle time.", "Always online", AlwaysOnlineSettings);
        withOptions("advanced", "autoReact", "BETTERCORD_AUTOREACT", "Rule-based auto-react (Risk)", "Account Risk: single-emoji auto-reaction for chosen channels with a configurable 3.5s+ cooldown.", "Auto-react", AutoReactSettings);
        const listed = [["Messages", groups.messages], ["Sending", groups.sending], ["People", groups.people],
            ["Servers", groups.servers], ["Appearance", groups.appearance], ["Quests", groups.quests], ["Advanced", groups.advanced]];
        const sections = listed.map(([label, ids]) => section(label, ids)).filter(entry => entry.settings.length);
        const keyOf = {};
        const patchedKeys = Object.keys(FEATURE_ICONS).filter(key => features[key]);
        if (patchedKeys.length > 0) {
            route(P, "Features", sections, undefined, bcIcon(19818, "PuzzlePieceIcon", icon));
            // Edit list: each feature again, with an eye instead of its switch; tapping the row hides or shows it too.
            FEATURE_GROUPS.forEach(([gKey, gLabel, gIconId, gIconName]) => {
                if (!(groups.keys[gKey] && groups.keys[gKey].length)) return;
                next["BETTERCORD_CAT_" + gKey] = { type: "pressable", parent: P, unsearchable: true, IconComponent: bcIcon(gIconId, gIconName, icon),
                    useTitle: () => { useLanguage(); return tr(gLabel); },
                    useDescription: () => {
                        useSettings();
                        const gList = featureGroups && featureGroups[gKey] || [];
                        const gOn = gList.filter(k => settings[k]).length;
                        return tr("{on} of {total} active", {on:gOn, total:gList.length});
                    },
                    onPress: () => toggleFeatureCategoryExpand(gKey),
                    useTrailing: () => {
                        useFeatureSearch();
                        const Chevron = bcIcon(12956, "ChevronSmallDownIcon");
                        return el(RN.View, {style:{transform:[{rotate:featureList.expanded.has(gKey) ? "180deg" : "0deg"}]}}, el(Chevron, {size:"sm"}));
                    } };
            });
            featureSearch.rows.forEach(row => {
                keyOf[row.id] = row.key;
                const key = row.key, title = row.title, hint = row.hint;
                next["BETTERCORD_EDIT_" + key] = { type: "pressable", parent: P, unsearchable: true, IconComponent: iconFor(key),
                    useTitle: () => { useLanguage(); return tr(title); },
                    onPress: () => setFeatureHidden(key, !featureHidden(key)),
                    useTrailing: () => el(FeatureEye, {feature:key, label:tr(title)}) };
                if (hint) next["BETTERCORD_EDIT_" + key].useDescription = () => tr(hint);
            });
            // The bottom of the list: one row that opens to show the hidden features, and Show all to bring them all back.
            next.BETTERCORD_HIDDEN_TOGGLE = { type: "pressable", parent: P, unsearchable: true, IconComponent: bcIcon(6984, "EyeSlashIcon", icon),
                useTitle: function () { useSettings("hiddenFeatures"); const n = hiddenFeatureKeys().length; return pl(n, "{n} feature hidden", "{n} features hidden"); },
                useDescription: function () { useSettings("hiddenFeatures"); return tr(featureList.open ? "Tap to fold them away again." : "They keep working. Tap to see them."); },
                onPress: toggleHiddenOpen, useTrailing: () => el(HiddenChevron, null) };
            next.BETTERCORD_HIDDEN_SHOWALL = { type: "pressable", parent: P, unsearchable: true, IconComponent: bcIcon(6986, "EyeIcon", icon),
                useTitle: () => { useLanguage(); return tr("Show all"); },
                useDescription: () => tr("Puts every hidden feature back in its group."), onPress: showAllFeatures };
            // The nodes above stay for Discord's settings search; the page itself adds the Features search bar.
            const FeaturesPage = featuresPage(listed, keyOf);
            next[P].screen.getComponent = () => FeaturesPage;
            // "5 of 26 on", right on the entry, so you see at a glance what Bettercord is doing before opening it.
            next[P].useDescription = function () {
                useSettings();
                const keys = Object.keys(FEATURE_ICONS).filter(key => features[key]);
                return tr("{on} of {total} turned on", {on:keys.filter(key => settings[key]).length, total:keys.length});
            };
        }
        // Top-level Bettercord Hub, Extensions & Styling Studio, Performance & Speed, and Presets routes.
        route("BETTERCORD_HUB", "Bettercord Hub", [], undefined, bcIcon(18032, "SparklesIcon", icon));
        next.BETTERCORD_HUB.screen.getComponent = () => BettercordHubPage;
        next.BETTERCORD_HUB.useDescription = function () {
            useSettings(); useSettings("reload");
            if (pendingReload.needed) return tr("Restart needed to apply changes");
            const qReady = features.questRewardsBadge && enabled("questRewardsBadge") ? questClaimableList().length : 0;
            if (qReady > 0) return pl(qReady, "{n} Quest reward ready to claim", "{n} Quest rewards ready to claim");
            return patchedKeys.length ? tr("Presets, saved bookmarks, message logs & quick controls") : tr("About, Language & Backup");
        };
        if (hasExtensionsFeatures()) {
            route("BETTERCORD_EXTENSIONS", "Extensions & Styling", [], undefined, bcIcon(17445, "PaintPaletteIcon", icon));
            next.BETTERCORD_EXTENSIONS.screen.getComponent = () => ExtensionsStudioPage;
            next.BETTERCORD_EXTENSIONS.useDescription = function () { useSettings(); return extensionsSummary(); };
        }
        if (features.performanceBoost) {
            route("BETTERCORD_PERFORMANCE", "Performance & Speed", [], undefined, bcIcon(12323, "SpeedometerIcon", icon));
            next.BETTERCORD_PERFORMANCE.screen.getComponent = () => PerformanceSettings;
            next.BETTERCORD_PERFORMANCE.useDescription = function () {
                useSettings("performanceBoost");
                return (enabled("performanceBoost") ? tr("Booster ON") + " \u00b7 " : "") + dlogHeap();
            };
        }
        if (availablePresetMeta().length > 0) {
            route("BETTERCORD_PRESETS", "Presets & Quick Setup", [], "BETTERCORD_GENERAL", bcIcon(18032, "SparklesIcon", icon));
            next.BETTERCORD_PRESETS.screen.getComponent = () => PresetsSettings;
        }
        next.BETTERCORD_GENERAL.useTitle = () => { useLanguage(); return tr("About & Troubleshooting"); };
        next.BETTERCORD_GENERAL.useDescription = function () {
            useSettings();
            const keys = Object.keys(FEATURE_ICONS).filter(k => features[k]);
            return keys.length ? tr("{on} of {total} turned on", {on:keys.filter(k => settings[k]).length, total:keys.length}) : tr("No features were patched in.");
        };
        // Language & Backup stay registered for Discord's settings search and sub-navigation from Hub/About.
        route("BETTERCORD_LANGUAGE", "Language", [], "BETTERCORD_GENERAL", bcIcon(9628, "LanguageIcon", icon));
        next.BETTERCORD_LANGUAGE.screen.getComponent = () => LanguageSettings;
        next.BETTERCORD_LANGUAGE.useDescription = function () { useLanguage(); return languageLabel(settings.language); };
        route("BETTERCORD_BACKUP", "Backup and restore", [], "BETTERCORD_GENERAL", bcIcon(13157, "ArrowsUpDownIcon", icon));
        next.BETTERCORD_BACKUP.screen.getComponent = () => BackupSettings;
        next.BETTERCORD_BACKUP.useDescription = function () { useSettings(); return backup.last ? backupAgo() : tr("Save your settings or bring them back."); };
        status.menu = true;
        return next;
    }
    // Which patched features sit in which group of the Features list, for the About page.
    let featureGroups = null;
    const FEATURE_GROUPS = [["messages", "Messages", 6796, "ChatIcon"], ["sending", "Sending", 5969, "SendMessageIcon"], ["people", "People", 5956, "FriendsIcon"],
        ["servers", "Servers", 10799, "ServerIcon"], ["appearance", "Appearance", 17445, "PaintPaletteIcon"], ["quests", "Quests", 14656, "QuestsIcon"],
        ["advanced", "Advanced", 17764, "WrenchIcon"]];
    // Is Bettercord working? One word and a colored dot, the way Discord shows a status.
    function aboutHealth() {
        const storage = status.storage;
        if (storage === "ready" || storage === "saved") return status.archive === "save failed" || status.archive === "restore failed" || status.audioError ? "idle" : "online";
        if (storage === "waiting" || storage === "loading") return "idle";
        return "dnd";
    }
    // Troubleshooting (About): the crash screen and Debug logging. Neither is a feature: Debug logging is on by default, so a
    // problem someone reports already has a log behind it, and records only on this phone. The crash catcher and the screen itself are
    // native (extensions/diag, Diagnostics.kt), reached through FileModule.clearFolder with a private prefix.
    const DIAG_PREFIX = "bettercord-diag-v1:", DEBUG_LOG_FILE = "bettercord-log.txt", LAST_BOUNDARY_FILE = "bettercord-last-boundary.txt", LAST_AUTH_FILE = "bettercord-last-auth.txt", BREADCRUMBS_FILE = "bettercord-breadcrumbs.json", DEBUG_LOG_MAX = 4000, DEBUG_LOG_EARLY = 400;
    const labBuild = "lab85";
    const bcWarned = {};
    const authEvents = [];
    function bcWarnOnce(tag, err) {
        try {
            if (!tag || bcWarned[tag]) return;
            bcWarned[tag] = true;
            dlog("W", tag, dlogText(err));
        } catch (_) { void _; }
    }
    function recordAuthEvent(kind, detail) {
        try {
            if (!kind) return;
            const clean = String(detail || "").replace(/[A-Za-z0-9_-]{24,}\.[A-Za-z0-9_-]{6,}\.[A-Za-z0-9_-]{24,}/g, "[redacted]").replace(/\s+/g, " ").trim().slice(0, 160);
            const ts = new Date().toISOString();
            const line = ts + " [" + labBuild + "] " + String(kind).slice(0, 32) + (clean ? ": " + clean : "");
            authEvents.push(line);
            if (authEvents.length > 8) authEvents.splice(0, authEvents.length - 8);
            if (files && typeof files.writeFile === "function") {
                Promise.resolve().then(() => files.writeFile("documents", LAST_AUTH_FILE, authEvents.join("\n") + "\n", "utf8")).catch(() => {});
            }
        } catch (_) { void _; }
    }
    const breadcrumbs = {labBuild, lastAction:"", lastTimer:"", lastModuleProbe:"", lastPatchCallback:"", at:0};
    let bcWriteTimer = undefined;
    function recordBreadcrumb(kind, label) {
        try {
            if (typeof kind !== "string" || !kind) return;
            const val = String(label || "").slice(0, 120);
            if (kind in breadcrumbs) breadcrumbs[kind] = val;
            breadcrumbs.at = Date.now();
            if (bcWriteTimer || !files || typeof files.writeFile !== "function") return;
            bcWriteTimer = later(() => {
                bcWriteTimer = undefined;
                try {
                    Promise.resolve().then(() => files.writeFile("documents", BREADCRUMBS_FILE, JSON.stringify(breadcrumbs), "utf8")).catch(() => {});
                } catch (_) { void _; }
            }, 400, false);
        } catch (_) { void _; }
    }
    // early: lines from Discord's start, kept in memory only until the settings are read, then kept or thrown away.
    const debugLog = {lines:[], early:[], dropped:0, dirty:false, timer:undefined, timerMs:0, installed:false, started:0,
        console:null, consoleHooks:null, fetch:null, fetchHook:null, xhr:null, xhrHooks:null, errors:null, errorHook:null, flux:false, appState:null, dimensions:null,
        // How many lines of each level, every Discord module Bettercord changes that has loaded (and any that failed), the Discord
        // parts Bettercord looked for and didn't find, the once-a-second actions counted instead of written, and the JS thread watch.
        counts:{E:0, W:0, I:0, D:0}, hooked:new Set(), hookFailed:new Map(), runtimeErrors:new Map(), missing:new Set(), quiet:{count:0, since:0},
        health:null, healthTimer:undefined, state:"", stateAt:0, memory:null, summaryTimer:undefined,
        netRing:[], netRingMax:60, privacyShield:false};
    const HOOK_BREAKER_LIMIT = 5;
    function errorStackHint(err) {
        try {
            if (err && err.stack) {
                const frames = String(err.stack).split("\n").slice(1, 3).map(s => s.trim()).filter(Boolean).join(" | ");
                if (frames) return " @ " + frames.slice(0, 160);
            }
        } catch (_) { void _; }
        return "";
    }
    function recordRuntimeError(tag, err) {
        let entry = debugLog.runtimeErrors.get(tag);
        const msg = err && err.message ? String(err.name || "Error") + ": " + err.message : String(err);
        const stackHint = errorStackHint(err);
        if (!entry) {
            entry = {count:0, first:msg + stackHint, last:msg, lastStack:stackHint, at:Date.now(), tripped:false};
            debugLog.runtimeErrors.set(tag, entry);
        }
        entry.count++;
        recordBreadcrumb("lastPatchCallback", String(tag || "").slice(0, 80));
        entry.last = msg;
        entry.lastStack = stackHint;
        entry.at = Date.now();
        if (entry.count === 1) {
            dlog("E", "guard", tag + " threw: " + msg + stackHint);
            notify("diag");
        } else if (entry.count === HOOK_BREAKER_LIMIT && !entry.tripped) {
            entry.tripped = true;
            const detail = entry.first ? " | first: " + entry.first : "";
            const tail = entry.last && (!entry.first || entry.first.indexOf(entry.last) !== 0) ? " | last: " + entry.last + (entry.lastStack || "") : "";
            dlog("E", "guard", tag + " circuit breaker tripped after " + HOOK_BREAKER_LIMIT + " errors (bypassing to stock Discord)" + detail + tail);
            notify("diag");
        }
        return entry;
    }
    function resetRuntimeErrors() {
        debugLog.runtimeErrors.clear();
        notify("diag");
    }
    const diag = {last:null, busy:"", sentStrings:""};
    // Sent every second during calls and voice previews: 146 of a reporter's 550 lines, pushing out everything that mattered.
    const DLOG_TOAST_TEXT = new Set(["bettercord-toast", "bettercord-clone", "bettercord-voice-download"]);
    const DLOG_QUIET_ACTIONS = new Set(["MEDIA_ENGINE_CONNECTION_STATS"]);
    // Small values from Discord's actions that say what happened without saying what anyone wrote: which settings page, which
    // app state, which reason. Every key ending in Id with a Discord id (snowflake) is logged too. Never text, names or queries.
    const DLOG_ACTION_VALUES = new Set(["section", "subsection", "state", "status", "theme", "systemTheme", "reason", "source", "context", "location",
        "connectionState", "idle", "afk", "optimistic", "isPushNotification", "authorizationStatus", "feedId", "enabled", "platform", "appState",
        "isBackground", "code", "errorCode", "readStateType", "mode", "kind", "count", "index", "version", "force", "silent", "local"]);
    const DLOG_HIDDEN = /token|authori[sz]ation|password|secret|cookie|session|fingerprint|email|phone|ticket|nonce|captcha|mfa|api_?key|^content$|^message$/i;
    // JSON.stringify calls this for every key of every logged object, and the same few dozen key names repeat, so each
    // name is tested against DLOG_HIDDEN once (5.54x faster on Hermes for a channel-sized object). Capped so odd keys can't grow it.
    const dlogHiddenKeys = Object.create(null);
    let dlogHiddenKeyCount = 0;
    function dlogReplacer(key, value) {
        if (key) {
            let hidden = dlogHiddenKeys[key];
            if (hidden === undefined) {
                hidden = DLOG_HIDDEN.test(key);
                if (dlogHiddenKeyCount < 2000) { dlogHiddenKeys[key] = hidden; dlogHiddenKeyCount++; }
            }
            if (hidden) return "[hidden]";
        }
        return typeof value === "string" && value.length > 300 ? value.slice(0, 300) + "..." : value;
    }
    function dlogScrubSecrets(text) {
        return String(text)
            .replace(/([?&](?:api[_-]?key|key|token|secret|auth|signature)=)[^&\s"'`]+/gi, "$1[redacted]")
            .replace(/(Bearer\s+)[A-Za-z0-9._~+/=-]{8,}/gi, "$1[redacted]")
            .replace(/\b(?:sk-[A-Za-z0-9_-]{12,}|AIza[0-9A-Za-z_-]{20,}|gsk_[A-Za-z0-9]{16,})\b/g, "[redacted]");
    }
    function dlogText(value) {
        if (value == null) return String(value);
        if (typeof value === "string") {
            const clipped = value.length > 2000 ? value.slice(0, 2000) + "..." : value;
            return dlogScrubSecrets(clipped);
        }
        if (typeof value === "object" && typeof value.message === "string") {
            const msg = String(value.name || "Error") + ": " + value.message + (typeof value.stack === "string" ? "\n" + value.stack.slice(0, 4000) : "");
            return dlogScrubSecrets(msg);
        }
        if (typeof value === "object") {
            try { const text = JSON.stringify(value, dlogReplacer); return text && text.length > 2000 ? text.slice(0, 2000) + "..." : String(text); }
            catch (_) { return Object.prototype.toString.call(value); }
        }
        return String(value);
    }
    // Query strings carry signatures and tokens; webhook and interaction links carry a token in the path.
    function dlogUrl(url) {
        let text = String(url == null ? "" : url);
        const query = text.indexOf("?");
        if (query >= 0) text = text.slice(0, query) + "?...";
        return text.replace(/\/(webhooks|interactions)\/(\d+)\/[^\/?#]+/g, "/$1/$2/[hidden]").slice(0, 300);
    }
    function dlogBytes(n) {
        n = Number(n);
        if (!Number.isFinite(n)) return "?";
        return n < 1024 ? n + " B" : n < 1048576 ? (n / 1024).toFixed(1) + " KB" : (n / 1048576).toFixed(1) + " MB";
    }
    function dlogDuration(ms) {
        ms = Math.max(0, Math.round(ms));
        if (ms < 1000) return ms + " ms";
        if (ms < 60000) return (ms / 1000).toFixed(1) + " s";
        const min = Math.floor(ms / 60000);
        return min < 60 ? min + " min " + Math.round(ms % 60000 / 1000) + " s" : Math.floor(min / 60) + " h " + (min % 60) + " min";
    }
    // Hermes's own numbers: how much of the JS heap is used, how often it collected garbage and how long that took.
    function dlogHeap() {
        try {
            const H = global.HermesInternal, s = H && typeof H.getInstrumentedStats === "function" ? H.getInstrumentedStats() : null;
            if (!s) return "JS heap unknown";
            return "JS heap " + dlogBytes(s.js_allocatedBytes) + " used of " + dlogBytes(s.js_heapSize) +
                (s.js_numGCs != null ? ", " + s.js_numGCs + " garbage collections (" + dlogDuration((s.js_gcTime || 0) * 1000) + ")" : "") +
                (s.js_mallocSizeEstimate ? ", native " + dlogBytes(s.js_mallocSizeEstimate) : "");
        } catch (_) { return "JS heap unknown"; }
    }
    // Discord's API explains a refusal in the body ({"message":"Missing Access","code":50001}); never the request's contents.
    function dlogApiError(body) {
        try {
            if (typeof body === "string") body = body.length < 8000 ? JSON.parse(body) : null;
            if (!body || typeof body !== "object") return "";
            const bits = [];
            if (body.code != null) bits.push("code " + body.code);
            if (typeof body.message === "string") bits.push("\"" + body.message.slice(0, 160) + "\"");
            if (typeof body.retry_after === "number") bits.push("retry after " + body.retry_after + " s");
            if (body.global === true) bits.push("global rate limit");
            if (body.errors && typeof body.errors === "object") bits.push("problem with " + Object.keys(body.errors).slice(0, 6).join(", "));
            return bits.length ? "; Discord says " + bits.join(", ") : "";
        } catch (_) { return ""; }
    }
    // Every log line starts with this. The "hh:mm:ss." part only changes once a second, so it is built once per second
    // and a line adds just its milliseconds (4.38x faster on Hermes than building a Date and padding four numbers).
    const DLOG_TWO_DIGITS = [];
    for (let i = 0; i < 60; i++) DLOG_TWO_DIGITS.push(i < 10 ? "0" + i : "" + i);
    let dlogStampSecond = -1, dlogStampPrefix = "";
    function dlogStamp(ms) {
        const second = Math.floor(ms / 1000), milli = ms - second * 1000;
        if (second !== dlogStampSecond) {
            const d = new Date(ms);
            dlogStampSecond = second;
            dlogStampPrefix = DLOG_TWO_DIGITS[d.getHours()] + ":" + DLOG_TWO_DIGITS[d.getMinutes()] + ":" + DLOG_TWO_DIGITS[d.getSeconds()] + ".";
        }
        return dlogStampPrefix + (milli < 10 ? "00" : milli < 100 ? "0" : "") + milli;
    }
    function fetchWithTimeout(url, options, timeoutMs, timeoutMessage) {
        const fetchFn = typeof global.fetch === "function" ? global.fetch : typeof fetch === "function" ? fetch : null;
        if (!fetchFn) return Promise.reject(new Error("Network fetch unavailable"));
        const ms = typeof timeoutMs === "number" && timeoutMs > 0 ? timeoutMs : 15000;
        const controller = typeof global.AbortController === "function" ? new global.AbortController() : null;
        const reqOpts = controller ? Object.assign({}, options || {}, {signal:controller.signal}) : (options || undefined);
        let timer;
        const clearTimer = () => { if (timer !== undefined && typeof global.clearTimeout === "function") { global.clearTimeout(timer); timer = undefined; } };
        const task = Promise.resolve().then(() => reqOpts ? fetchFn(url, reqOpts) : fetchFn(url));
        const timeout = new Promise((_, reject) => {
            if (typeof global.setTimeout === "function") {
                timer = global.setTimeout(() => {
                    if (controller) try { controller.abort(); } catch (_) { void _; }
                    reject(new Error(timeoutMessage || "Request timed out"));
                }, ms);
            }
        });
        return Promise.race([task, timeout]).then(res => { clearTimer(); return res; }, err => { clearTimer(); throw err; });
    }
    // One line: time, level (E error, W warning, I info, D detail), where it came from and what happened.
    function dlog(level, tag) {
        if (!settings.debugLog && !debugLog.early) return;
        let text = "";
        for (let i = 2; i < arguments.length; i++) text += (i > 2 ? " " : "") + dlogText(arguments[i]);
        const body = (level + " [" + tag + "] " + text).slice(0, 2360);
        const line = (dlogStamp(Date.now()) + " " + body).slice(0, 2400);
        if (!settings.debugLog) {
            if (debugLog.early.length && debugLog.lastEarlyKey === body && debugLog.lastEarlyCount < 500) {
                debugLog.lastEarlyCount++;
                debugLog.early[debugLog.early.length - 1] = (line + " (x" + debugLog.lastEarlyCount + ")").slice(0, 2400);
                return;
            }
            debugLog.lastEarlyKey = body;
            debugLog.lastEarlyCount = 1;
            if (debugLog.early.length < DEBUG_LOG_EARLY) debugLog.early.push(line);
            return;
        }
        if (debugLog.lines.length && debugLog.lastKey === body && debugLog.lastCount < 500) {
            debugLog.lastCount++;
            debugLog.lines[debugLog.lines.length - 1] = (line + " (x" + debugLog.lastCount + ")").slice(0, 2400);
            debugLogSchedule(level === "E" ? 400 : 5000);
            return;
        }
        debugLog.lastKey = body;
        debugLog.lastCount = 1;
        debugLog.lines.push(line);
        if (debugLog.counts[level] !== undefined) debugLog.counts[level]++;
        if (debugLog.lines.length > DEBUG_LOG_MAX + 200) { const extra = debugLog.lines.length - DEBUG_LOG_MAX; debugLog.lines.splice(0, extra); debugLog.dropped += extra; }
        debugLogSchedule(level === "E" ? 400 : 5000);
    }
    function debugLogSchedule(ms) {
        debugLog.dirty = true;
        if (debugLog.timer !== undefined) {
            if (ms >= debugLog.timerMs) return;
            if (global.clearTimeout) global.clearTimeout(debugLog.timer);
        }
        debugLog.timerMs = ms;
        debugLog.timer = later(() => { debugLog.timer = undefined; debugLogFlush(); }, ms, false);
    }
    // The whole log as one file next to Bettercord's settings, so a crash report (written natively) can include it.
    function saveLastBoundary(text) {
        try {
            const out = String(text || "").slice(0, 1200);
            if (!out) return;
            if (typeof debugLog === "object" && debugLog) debugLog.lastBoundary = out;
            recordBreadcrumb("lastAction", "boundary:" + out.slice(0, 80));
            if (files && typeof files.writeFile === "function") {
                Promise.resolve().then(() => files.writeFile("documents", LAST_BOUNDARY_FILE, out, "utf8")).catch(() => {});
            }
        } catch (_) { void _; }
    }
    function loadLastBoundary() {
        try {
            if (!files || typeof files.readFile !== "function") return;
            if (typeof debugLog === "object" && debugLog && debugLog.lastBoundary) return;
            Promise.resolve().then(() => files.readFile("documents", LAST_BOUNDARY_FILE, "utf8")).then(text => {
                const val = typeof text === "string" ? text.trim() : "";
                if (val && typeof debugLog === "object" && debugLog && !debugLog.lastBoundary) {
                    debugLog.lastBoundary = val.slice(0, 1200);
                }
            }).catch(() => {});
        } catch (_) { void _; }
    }
    function debugLogFlush(force) {
        const hasEarly = Array.isArray(debugLog.early) && debugLog.early.length > 0;
        const canForce = !!force && (!!settings.debugLog || hasEarly);
        if (!files || typeof files.writeFile !== "function" || (!canForce && (!debugLog.dirty || status.storage === "waiting" || status.storage === "loading"))) return Promise.resolve();
        debugLog.dirty = false;
        const lines = Array.isArray(debugLog.early) && debugLog.early.length ? debugLog.early.concat(debugLog.lines) : debugLog.lines;
        const head = "Bettercord " + revision + "+" + labBuild + " for Discord " + DISCORD_VERSION + ", recording since " + (debugLog.started ? new Date(debugLog.started).toString() : "-") +
            (debugLog.dropped ? ", " + debugLog.dropped + " older lines left out" : "") +
            ", " + debugLog.counts.E + " errors and " + debugLog.counts.W + " warnings so far" + "\n" +
            (debugLog.lastBoundary ? "Last ErrorBoundary: " + debugLog.lastBoundary + "\n" : "") +
            (debugLog.privacyShield ? "Privacy Shield: ON\n" : "") +
            (Array.isArray(debugLog.netRing) && debugLog.netRing.length
                ? "Recent HTTP (" + debugLog.netRing.length + "): " + debugLog.netRing.slice(-8).map(e => e.method + " " + e.url + "->" + e.status + "(" + e.ms + "ms" + (e.rl ? ",rl=" + e.rl : "") + ")").join(" | ") + "\n"
                : "") +
            "Levels: E error, W warning, I what happened, D detail. Times are this phone's clock.\n";
        const text = head + lines.join("\n") + "\n";
        return Promise.resolve().then(() => files.writeFile("documents", DEBUG_LOG_FILE, text, "utf8")).catch(() => { debugLog.dirty = true; });
    }
    function refreshBootBreadcrumb() {
        try {
            if (!files || typeof files.writeFile !== "function") return;
            const writeFresh = () => {
                if (breadcrumbs.lastAction && breadcrumbs.lastAction.indexOf("boundary:") === 0) return;
                breadcrumbs.labBuild = labBuild;
                breadcrumbs.lastAction = "boot:" + labBuild;
                breadcrumbs.at = Date.now();
                Promise.resolve().then(() => files.writeFile("documents", BREADCRUMBS_FILE, JSON.stringify(breadcrumbs), "utf8")).catch(() => {});
            };
            if (typeof files.readFile === "function") {
                Promise.resolve().then(() => files.readFile("documents", BREADCRUMBS_FILE, "utf8")).then(text => {
                    try {
                        const prev = typeof text === "string" && text ? JSON.parse(text) : null;
                        if (prev && typeof prev.lastAction === "string" && prev.lastAction.indexOf("boundary:") === 0) return;
                    } catch (_) { void _; }
                    writeFresh();
                }).catch(() => writeFresh());
            } else {
                writeFresh();
            }
        } catch (_) { void _; }
    }
    function debugLogReady() {
        loadLastBoundary();
        refreshBootBreadcrumb();
        if (settings.debugLog) { debugLog.lines = debugLog.early.concat(debugLog.lines); debugLog.early = null; debugLogStart(); }
        else { debugLog.early = null; debugLog.lines = []; debugLog.dirty = false; }
        diagSendStrings();
    }
    function dlogEnvironment() {
        const on = Object.keys(settings).filter(key => settings[key] === true);
        const patched = Object.keys(features).filter(key => features[key]);
        const logChunked = (label, list, emptyText) => {
            if (!list.length) { dlog("I", "bettercord", label + ": " + emptyText); return; }
            const chunks = []; let cur = "";
            for (let i = 0; i < list.length; i++) {
                const item = list[i], add = cur ? ", " + item : item;
                if (cur && cur.length + add.length > 220) { chunks.push(cur); cur = item; }
                else { cur += add; }
            }
            if (cur) chunks.push(cur);
            if (chunks.length === 1) dlog("I", "bettercord", label + ": " + chunks[0]);
            else { for (let i = 0; i < chunks.length; i++) dlog("I", "bettercord", label + " (" + (i + 1) + "/" + chunks.length + "): " + chunks[i]); }
        };
        dlog("I", "bettercord", "Bettercord " + revision + "+" + labBuild + " for Discord " + DISCORD_VERSION + ", settings " + status.storage + ", language " + uiLanguage() + " (" + settings.language + ")");
        logChunked("patched in", patched, "none");
        logChunked("turned on", on, "nothing");
        try {
            const c = RN && RN.Platform && RN.Platform.constants || {};
            dlog("I", "device", (c.Manufacturer || "") + " " + (c.Model || "") + " (" + (c.Brand || "") + "), Android " + (c.Release || "?") + " API " + (RN.Platform.Version || "?") +
                (c.reactNativeVersion ? ", React Native " + [c.reactNativeVersion.major, c.reactNativeVersion.minor, c.reactNativeVersion.patch].join(".") : ""));
            if (RN.PixelRatio) dlog("I", "device", "density " + RN.PixelRatio.get() + (RN.PixelRatio.get() % 1 ? " (not a whole number)" : "") + ", font scale " + RN.PixelRatio.getFontScale());
            if (RN.Dimensions) { const w = RN.Dimensions.get("window"), sc = RN.Dimensions.get("screen"); dlog("I", "device", "window " + w.width + "x" + w.height + " dp, screen " + sc.width + "x" + sc.height + " dp"); }
            if (RN.Appearance && typeof RN.Appearance.getColorScheme === "function") dlog("I", "device", "system appearance " + RN.Appearance.getColorScheme());
        } catch (error) { dlog("W", "device", dlogText(error)); }
        try { const h = global.HermesInternal; if (h && typeof h.getRuntimeProperties === "function") dlog("I", "device", "Hermes " + dlogText(h.getRuntimeProperties())); } catch (_) { void _; }
        try {
            const o = Intl.DateTimeFormat().resolvedOptions(), offset = -new Date().getTimezoneOffset() / 60;
            dlog("I", "device", "time zone " + o.timeZone + " (UTC" + (offset >= 0 ? "+" : "") + offset + "), locale " + o.locale + ", calendar " + o.calendar);
        } catch (_) { void _; }
        try {
            const c = RN && RN.Platform && RN.Platform.constants || {};
            const bits = [];
            if (c.Fingerprint) bits.push("build " + c.Fingerprint);
            if (c.ServerHost) bits.push("dev server " + c.ServerHost);
            if (c.uiMode) bits.push("ui mode " + c.uiMode);
            if (c.isTesting) bits.push("testing");
            if (bits.length) dlog("I", "device", bits.join(", "));
        } catch (_) { void _; }
        try {
            // performance.now() counts from when the phone booted, not from when Discord started, so on its own it said
            // "34 h after Discord's JavaScript started" in a report taken 13 s after opening Discord. Metro records the
            // bundle's start on the same clock in __BUNDLE_START_TIME__; without it the line leaves the time out.
            const perf = global.performance, start = global.__BUNDLE_START_TIME__;
            if (perf && typeof perf.now === "function") {
                const now = perf.now(), known = typeof start === "number" && start > 0 && start <= now;
                dlog("I", "bettercord", "logging started " + (known ? dlogDuration(now - start) + " after Discord's JavaScript started; " :
                    "(Discord's start time unknown); ") + dlogHeap());
            }
        } catch (_) { void _; }
        try { dlog("I", "device", "Remove animations " + (reduceMotion ? "on" : "off") + (reduceMotionAsked ? "" : " (not asked yet)")); } catch (_) { void _; }
        try {
            const info = RN && RN.AccessibilityInfo;
            if (info && typeof info.isScreenReaderEnabled === "function")
                Promise.resolve(info.isScreenReaderEnabled()).then(on => dlog("I", "device", "screen reader " + (on ? "on" : "off")), () => {});
        } catch (_) { void _; }
        try {
            const themes = inspectedExport(1193, "default");
            if (themes && typeof themes.theme === "string") dlog("I", "device", "Discord theme " + themes.theme + (themes.systemTheme ? ", system " + themes.systemTheme : ""));
        } catch (_) { void _; }
    }
    // What's loaded and what isn't, written 30 s after logging starts and again with every export.
    function dlogSummary() {
        try {
            const wanted = [];
            for (let i = 0; i < targetModules.length; i++) if (targetModules[i] === 1) wanted.push(i);
            const waiting = wanted.filter(id => !debugLog.hooked.has(id));
            dlog("I", "hooks", debugLog.hooked.size + " of the " + wanted.length + " Discord modules Bettercord changes have loaded" +
                (waiting.length ? "; not loaded yet (normal for screens you haven't opened): " + waiting.join(",") : ""));
            if (debugLog.hookFailed.size) dlog("E", "hooks", "couldn't change " + Array.from(debugLog.hookFailed).map(entry => "module " + entry[0] + " (" + entry[1].slice(0, 300) + ")").join("; "));
            if (debugLog.missing.size) dlog("I", "hooks", "Discord parts Bettercord looked for and didn't find (some are fallbacks Bettercord tries first, so not all are problems): " + Array.from(debugLog.missing).slice(0, 80).join(", "));
            const c = debugLog.counts;
            dlog("I", "bettercord", "so far: " + c.E + " errors, " + c.W + " warnings, " + (c.I + c.D) + " other lines; " + dlogHeap() + "; settings " + status.storage +
                "; app " + (debugLog.state || "?") + (debugLog.stateAt ? " for " + dlogDuration(Date.now() - debugLog.stateAt) : ""));
        } catch (error) { dlog("W", "bettercord", "summary failed: " + dlogText(error)); }
    }
    // The JS thread, once a second while Discord is in front: a tick that comes late means something kept the thread busy
    // (a stall users feel as a freeze). A long stall is written straight away; every minute gets one line with the worst.
    function dlogHealthStart() {
        if (debugLog.healthTimer !== undefined || !settings.debugLog || typeof global.setInterval !== "function") return;
        let last = Date.now();
        debugLog.health = {ticks:0, worst:0, stalls:0};
        debugLog.healthTimer = global.setInterval(() => {
            const now = Date.now(), late = now - last - 1000, h = debugLog.health;
            last = now;
            if (!h) return;
            if (late > h.worst) h.worst = late;
            if (late >= 250) h.stalls++;
            if (late >= 1500) dlog("W", "perf", "the JS thread was busy for about " + dlogDuration(late) + " (Discord froze for that long)");
            if (++h.ticks >= 60) {
                dlog("D", "perf", "last minute: longest JS stall " + Math.max(0, h.worst) + " ms, " + h.stalls + " over 250 ms; " + dlogHeap());
                h.ticks = 0; h.worst = 0; h.stalls = 0;
            }
        }, 1000);
    }
    function dlogHealthStop() {
        if (debugLog.healthTimer !== undefined && typeof global.clearInterval === "function") global.clearInterval(debugLog.healthTimer);
        debugLog.healthTimer = undefined; debugLog.health = null;
    }
    // Runs for every Flux action while the log is on (the default). What a key may show depends only on its name, so that is
    // decided once per key name (0 = never, 1 = a Discord id, 2 = a small value, 3 = either) instead of a Set lookup and the
    // privacy regex per key per action, and the line is built by concatenation. 2.38x faster on Hermes than the per-key tests.
    const dlogKeyKinds = Object.create(null);
    function dlogKeyKind(key) {
        let kind = dlogKeyKinds[key];
        if (kind === undefined) dlogKeyKinds[key] = kind = DLOG_HIDDEN.test(key) ? 0 : (/Id$/.test(key) ? 1 : 0) | (DLOG_ACTION_VALUES.has(key) ? 2 : 0);
        return kind;
    }
    function dlogAction(action) {
        let text = action.type, rest = "", restCount = 0, shown = 1;
        const keys = Object.keys(action);
        for (let i = 0; i < keys.length; i++) {
            const key = keys[i];
            if (key === "type") continue;
            const value = action[key], kind = dlogKeyKind(key), type = typeof value;
            if (shown < 9 && kind !== 0 && (kind & 1 && type === "string" && /^\d{15,21}$/.test(value) ||
                kind & 2 && (type === "boolean" || type === "number" || type === "string" && value.length <= 40))) {
                text += " " + key + "=" + value; shown++;
            } else if (restCount++ < 12) rest += (restCount > 1 ? "," : "") + key + (Array.isArray(value) ? "[" + value.length + "]" : "");
        }
        if (restCount) text += " {" + rest + (restCount > 12 ? ",+" + (restCount - 12) : "") + "}";
        return text;
    }
    // Everything Discord does that Bettercord can see: console output, JavaScript errors, every request and how it ended,
    // every Flux action (types and ids, never their contents), the app going to the background, screen size changes.
    function debugLogStart() {
        if (!settings.debugLog || debugLog.installed) return;
        debugLog.installed = true;
        if (!debugLog.started) debugLog.started = Date.now();
        dlog("I", "bettercord", "Debug logging on");
        dlogEnvironment();
        const c = global.console;
        if (c && !debugLog.consoleHooks) {
            debugLog.console = {}; debugLog.consoleHooks = {};
            ["log", "info", "warn", "error", "debug", "trace"].forEach(name => {
                const original = c[name];
                if (typeof original !== "function") return;
                const level = name === "error" ? "E" : name === "warn" ? "W" : name === "debug" || name === "trace" ? "D" : "I", tag = "console." + name;
                const hook = function () {
                    // One or two arguments (nearly every call) go straight to dlog: no array, concat or apply (1.25x on Hermes).
                    try {
                        if (settings.debugLog) {
                            const count = arguments.length;
                            if (count === 1) dlog(level, tag, arguments[0]);
                            else if (count === 2) dlog(level, tag, arguments[0], arguments[1]);
                            else dlog.apply(null, [level, tag].concat(Array.prototype.slice.call(arguments)));
                        }
                    } catch (_) { void _; }
                    return original.apply(this, arguments);
                };
                debugLog.console[name] = original; debugLog.consoleHooks[name] = hook; c[name] = hook;
            });
        }
        const errors = global.ErrorUtils;
        if (errors && typeof errors.getGlobalHandler === "function" && typeof errors.setGlobalHandler === "function" && !debugLog.errorHook) {
            const previous = errors.getGlobalHandler();
            const hook = function (error, isFatal) {
                try {
                    dlog("E", "js-error", (isFatal ? "FATAL (Discord closes) " : "not fatal: ") + dlogText(error) +
                        (error && typeof error.componentStack === "string" ? "\nin components:" + error.componentStack.slice(0, 2000) : "") + "\n" + dlogHeap());
                    debugLogFlush();
                } catch (_) { void _; }
                return typeof previous === "function" ? previous.apply(this, arguments) : undefined;
            };
            debugLog.errors = previous; debugLog.errorHook = hook;
            try { errors.setGlobalHandler(hook); } catch (_) { debugLog.errorHook = null; }
        }
        if (typeof global.fetch === "function" && !debugLog.fetchHook) {
            const original = global.fetch;
            const hook = function (input, init) {
                const started = Date.now(), method = String(init && init.method || input && input.method || "GET").toUpperCase();
                const url = dlogUrl(typeof input === "string" ? input : input && input.url);
                let result;
                try { result = original.apply(this, arguments); } catch (error) { dlog("E", "net", "fetch " + method + " " + url + " threw " + dlogText(error)); throw error; }
                if (settings.debugLog && result && typeof result.then === "function")
                    result.then(r => {
                        const ms = Date.now() - started, ok = r && r.ok;
                        let size = "", type = "";
                        try { const n = r.headers && r.headers.get("content-length"); if (n) size = ", " + dlogBytes(n); type = r.headers && r.headers.get("content-type") || ""; } catch (_) { void _; }
                        const st = r && r.status;
                        try {
                            let rl = "";
                            if (r && r.headers && typeof r.headers.get === "function") rl = String(r.headers.get("x-ratelimit-remaining") || "");
                            debugLog.netRing.push({method, url, status:st || 0, ms, at:Date.now(), rl});
                            if (debugLog.netRing.length > debugLog.netRingMax) debugLog.netRing.shift();
                        } catch (_) { void _; }
                        if (st === 401 || st === 403) recordAuthEvent("fetch-" + st, method + " " + url);
                        const line = "fetch " + method + " " + url + " -> " + st + " in " + ms + " ms" + size + (type ? " (" + String(type).split(";")[0] + ")" : "") + (ms > 5000 ? ", slow" : "");
                        if (ok || !r || typeof r.clone !== "function" || !/json/.test(type)) { dlog(ok ? (ms > 5000 ? "W" : "D") : "W", "net", line); return; }
                        r.clone().text().then(body => dlog("W", "net", line + dlogApiError(body)), () => dlog("W", "net", line));
                    }, error => dlog("W", "net", "fetch " + method + " " + url + " failed after " + (Date.now() - started) + " ms: " + dlogText(error)));
                return result;
            };
            debugLog.fetch = original; debugLog.fetchHook = hook; global.fetch = hook;
        }
        const X = global.XMLHttpRequest, proto = X && X.prototype;
        if (proto && typeof proto.open === "function" && typeof proto.send === "function" && !debugLog.xhrHooks) {
            const open = proto.open, send = proto.send, xhrLogs = new WeakMap();
            const hooks = {
                open: function (method, url) { try { xhrLogs.set(this, {method:String(method || "GET").toUpperCase(), url:dlogUrl(url), at:0}); } catch (_) { void _; } return open.apply(this, arguments); },
                send: function () {
                    const info = xhrLogs.get(this), xhr = this;
                    if (info && settings.debugLog) try {
                        info.at = Date.now();
                        xhr.addEventListener("readystatechange", () => {
                            if (xhr.readyState !== 4) return;
                            const ms = Date.now() - info.at, ok = xhr.status >= 200 && xhr.status < 400;
                            if (xhr.status === 401 || xhr.status === 403) recordAuthEvent("xhr-" + xhr.status, info.method + " " + info.url);
                            let extra = "";
                            try {
                                const size = xhr.getResponseHeader("content-length");
                                if (size) extra += ", " + dlogBytes(size);
                                if (xhr.status === 429) extra += ", rate limited" + (xhr.getResponseHeader("x-ratelimit-scope") ? " (" + xhr.getResponseHeader("x-ratelimit-scope") + ")" : "") +
                                    (xhr.getResponseHeader("retry-after") ? ", retry after " + xhr.getResponseHeader("retry-after") + " s" : "");
                                if (!ok && xhr.status) extra += dlogApiError(xhr.responseType === "json" ? xhr.response : xhr.responseType === "" || xhr.responseType === "text" ? xhr.responseText : null);
                            } catch (_) { void _; }
                            if (info.ended) extra += ", " + info.ended;
                            if (ms > 5000) extra += ", slow";
                            dlog(ok ? (ms > 5000 ? "W" : "D") : "W", "net", info.method + " " + info.url + " -> " + (xhr.status || "no answer") + " in " + ms + " ms" + extra);
                        });
                        xhr.addEventListener("timeout", () => { info.ended = "timed out after " + (xhr.timeout || "?") + " ms"; });
                        xhr.addEventListener("abort", () => { info.ended = "cancelled"; });
                        xhr.addEventListener("error", () => { info.ended = "network error (no connection, DNS, TLS or a blocked host)"; });
                    } catch (_) { void _; }
                    return send.apply(this, arguments);
                }};
            debugLog.xhr = {open, send}; debugLog.xhrHooks = hooks; proto.open = hooks.open; proto.send = hooks.send;
        }
        // Discord's Dispatcher (584) has no way to remove an interceptor: once added, it only reads the switch.
        if (!debugLog.flux) {
            const dispatcher = inspectedExport(572, "default");
            if (dispatcher && typeof dispatcher.addInterceptor === "function") try {
                dispatcher.addInterceptor(action => {
                    if (!action || !action.type) return false;
                    if (action.type === "LOGOUT") recordAuthEvent("flux-logout", action.isSwitchingAccount ? "account-switch" : "session-logout");
                    if (!settings.debugLog) return false;
                    if (DLOG_QUIET_ACTIONS.has(action.type)) {
                        const q = debugLog.quiet, now = Date.now();
                        if (!q.count) q.since = now;
                        if (++q.count >= 2 && now - q.since >= 60000) { dlog("D", "flux", action.type + " x" + q.count + " in the last " + dlogDuration(now - q.since) + " (counted, not written each time)"); q.count = 0; }
                        return false;
                    }
                    dlog("D", "flux", dlogAction(action));
                    return false;
                });
                debugLog.flux = true;
            } catch (error) { dlog("W", "flux", "couldn't watch Discord's actions: " + dlogText(error)); }
        }
        try {
            if (RN && RN.AppState && typeof RN.AppState.addEventListener === "function" && !debugLog.appState) {
                debugLog.state = RN.AppState.currentState || ""; debugLog.stateAt = Date.now();
                if (debugLog.state === "active") dlogHealthStart();
                debugLog.appState = RN.AppState.addEventListener("change", state => {
                    const now = Date.now(), was = debugLog.state, since = debugLog.stateAt;
                    debugLog.state = state; debugLog.stateAt = now;
                    dlog("I", "app", "now " + state + (was && since && was !== state ? " after " + dlogDuration(now - since) + " " + was : "") + "; " + dlogHeap());
                    if (state === "active") dlogHealthStart(); else { dlogHealthStop(); debugLogFlush(); }
                });
            }
            if (RN && RN.AppState && typeof RN.AppState.addEventListener === "function" && !debugLog.memory)
                debugLog.memory = RN.AppState.addEventListener("memoryWarning", () => dlog("W", "app", "Android says memory is running low; " + dlogHeap()));
            if (RN && RN.Dimensions && typeof RN.Dimensions.addEventListener === "function" && !debugLog.dimensions)
                debugLog.dimensions = RN.Dimensions.addEventListener("change", sizes => {
                    const w = sizes && sizes.window, sc = sizes && sizes.screen;
                    dlog("I", "app", "screen size changed: window " + (w ? Math.round(w.width) + "x" + Math.round(w.height) : "?") + " dp, screen " +
                        (sc ? Math.round(sc.width) + "x" + Math.round(sc.height) : "?") + " dp, density " + (w && w.scale) + ", font scale " + (w && w.fontScale) +
                        (w ? ", " + (w.width > w.height ? "landscape" : "portrait") : ""));
                });
        } catch (_) { void _; }
        if (debugLog.summaryTimer === undefined) debugLog.summaryTimer = later(() => { if (settings.debugLog) dlogSummary(); }, 30000, false);
        debugLogFlush();
    }
    // Puts Discord back the way it was. What was recorded stays, so it can still be exported.
    function debugLogStop() {
        if (!debugLog.installed) return;
        debugLog.installed = false;
        const c = global.console;
        if (c && debugLog.consoleHooks) Object.keys(debugLog.consoleHooks).forEach(name => { if (c[name] === debugLog.consoleHooks[name]) c[name] = debugLog.console[name]; });
        debugLog.consoleHooks = null;
        const errors = global.ErrorUtils;
        if (errors && debugLog.errorHook) try { if (errors.getGlobalHandler() === debugLog.errorHook) errors.setGlobalHandler(debugLog.errors); } catch (_) { void _; }
        debugLog.errorHook = null;
        if (debugLog.fetchHook && global.fetch === debugLog.fetchHook) global.fetch = debugLog.fetch;
        debugLog.fetchHook = null;
        const proto = global.XMLHttpRequest && global.XMLHttpRequest.prototype;
        if (proto && debugLog.xhrHooks) { if (proto.open === debugLog.xhrHooks.open) proto.open = debugLog.xhr.open; if (proto.send === debugLog.xhrHooks.send) proto.send = debugLog.xhr.send; }
        debugLog.xhrHooks = null;
        try { if (debugLog.appState && typeof debugLog.appState.remove === "function") debugLog.appState.remove(); } catch (_) { void _; }
        try { if (debugLog.dimensions && typeof debugLog.dimensions.remove === "function") debugLog.dimensions.remove(); } catch (_) { void _; }
        try { if (debugLog.memory && typeof debugLog.memory.remove === "function") debugLog.memory.remove(); } catch (_) { void _; }
        debugLog.appState = null; debugLog.dimensions = null; debugLog.memory = null;
        dlogHealthStop();
        debugLog.lines.push(dlogStamp(Date.now()) + " I [bettercord] Debug logging off");
        debugLog.dirty = true; debugLogFlush();
    }
    // Read all on a phone where the pill's room is there but nothing is drawn in it (Poco F3, Display size larger at 461 dpi,
    // Discord running 32-bit). The label lays out fine (39.91 x 14.92 dp), so the log follows the whole pill: when it mounts
    // and unmounts, the row and pill sizes and where they are on screen, the colors they resolved to, and then what Android
    // really has there (Diagnostics.views: exists, visible, alpha, bounds, clipping parents).
    const readAllTrace = {mounts:0, layouts:0, rendered:false, viewsTimer:undefined};
    function readAllColor(value) {
        let text = dlogText(value);
        try { const n = RN.processColor ? RN.processColor(value) : null; if (typeof n === "number") text += " = #" + (n >>> 0).toString(16); } catch (_) { void _; }
        return text;
    }
    function readAllTraceLayout(what) {
        return event => {
            if (!settings.debugLog || readAllTrace.layouts >= 40) return;
            readAllTrace.layouts++;
            try {
                const box = event && event.nativeEvent && event.nativeEvent.layout, target = event && (event.currentTarget || event.target);
                dlog("I", "readAll", what + " laid out " + (box ? box.width.toFixed(2) + " x " + box.height.toFixed(2) + " dp at " + box.x.toFixed(2) + "," + box.y.toFixed(2) : "?"));
                if (target && typeof target.measureInWindow === "function")
                    target.measureInWindow((x, y, width, height) => dlog("I", "readAll", what + " in the window at " + [x, y, width, height].map(n => Number(n).toFixed(1)).join(", ") + " dp (x, y, width, height)"));
            } catch (error) { dlog("W", "readAll", what + " layout: " + dlogText(error)); }
            if (what === "pill") readAllViewsSoon();
        };
    }
    const readAllRowLayout = readAllTraceLayout("row"), readAllPillLayout = readAllTraceLayout("pill");
    function readAllViewsSoon() {
        if (readAllTrace.viewsTimer !== undefined) return;
        readAllTrace.viewsTimer = later(() => {
            readAllTrace.viewsTimer = undefined;
            diagCall("views", tr("Read all")).then(text => dlog("I", "readAll", "on Android: " + text), error => dlog("W", "readAll", "couldn't look at Android's views: " + dlogText(error)));
        }, 1500, false);
    }
    // The Read all pill's label as laid out, and the numbers that decide it (a blank pill at density 2.75).
    // Shares the row and pill layouts' cap: the server bar is a recycled list, so the label is laid out again on every
    // scroll past it and every redraw, and with Debug logging on by default this used to add a line each time until it
    // pushed everything else out of the log.
    function readAllLayoutLog(event) {
        if (!settings.debugLog || readAllTrace.layouts >= 40) return;
        readAllTrace.layouts++;
        try {
            const box = event && event.nativeEvent && event.nativeEvent.layout, label = tr("Read all");
            dlog("I", "readAll", "label \"" + label + "\" at " + readAllTextSize(label).fontSize + " sp laid out " + (box ? box.width.toFixed(2) + " x " + box.height.toFixed(2) + " dp" : "?") +
                ", density " + (RN.PixelRatio ? RN.PixelRatio.get() : "?") + ", font scale " + (RN.PixelRatio ? RN.PixelRatio.getFontScale() : "?"));
        } catch (_) { void _; }
    }
    function diagCall(action, argument) {
        if (!files || typeof files.clearFolder !== "function") return Promise.reject(new Error("unavailable"));
        return Promise.resolve().then(() => files.clearFolder(DIAG_PREFIX + action, argument == null ? "" : String(argument)));
    }
    // The crash screen is drawn natively before Bettercord runs, so it gets its texts in Bettercord's language ahead of time.
    function diagSendStrings() {
        if (!files || status.storage === "waiting" || status.storage === "loading") return;
        const text = JSON.stringify({crashed:tr("Discord crashed"), anr:tr("Discord stopped responding"),
            intro:tr("Here's what happened. Copy or export it and include it when you report the problem."), what:tr("What went wrong"),
            report:tr("Full report"), copy:tr("Copy"), share:tr("Share"), export:tr("Export"), close:tr("Close"), copied:tr("Crash report copied"),
            saved:tr("Saved to Downloads as {name}"), failed:tr("Couldn't save the file. Try Share instead."),
            partial:tr("Showing part of a long report. Export saves all of it."), preview:tr("Preview")});
        if (text === diag.sentStrings) return;
        diag.sentStrings = text;
        diagCall("strings", text).catch(() => { diag.sentStrings = ""; });
    }
    function diagLoadLast() {
        diagCall("last").then(text => { diag.last = typeof text === "string" ? text : ""; notify("diag"); }, () => { diag.last = ""; notify("diag"); });
    }
    // "java.lang.NullPointerException: ... · 2026-10-31 14:02:11", from the report's own lines.
    function diagSummary(report) {
        const at = report.indexOf("--- What went wrong ---\n"), when = /\nWhen: ([^\n(]*)/.exec(report);
        let what = at >= 0 ? report.slice(at + 24).split("\n")[0] : "";
        if (what.length > 90) what = what.slice(0, 90) + "...";
        return [what, when ? when[1].trim() : ""].filter(Boolean).join(" \u00b7 ");
    }
    function diagShow() {
        diagCall("show").catch(() => showProblem("Couldn't open the crash screen", tr("Try again in a moment.")));
    }
    function diagBusy(kind) { diag.busy = kind; notify("diag"); }
    // Export logs / Copy logs: Bettercord's log, the last crash, the phone and Discord, and Discord's own log (logcat),
    // put together natively (Diagnostics.troubleshootingReport). Works with Debug logging off too, just with less in it.
    function debugLogExport(toClipboard) {
        if (diag.busy) return;
        diagBusy(toClipboard ? "copy" : "export");
        dlog("I", "bettercord", toClipboard ? "logs copied" : "logs exported");
        recordBreadcrumb("lastAction", toClipboard ? "report:copy" : "report:export");
        try { phoenixBridge.logSnapshot("report"); } catch (_) { void _; }
        if (settings.debugLog) dlogSummary();
        debugLog.dirty = debugLog.dirty || !!settings.debugLog;
        debugLogFlush(!!settings.debugLog).catch(() => {}).then(() => diagCall("report", JSON.stringify({device:settings.reportDevice!==false,memory:settings.reportMemory!==false,settings:settings.reportSettings!==false,debugLog:settings.reportDebugLog!==false,threads:settings.reportThreads!==false,logcat:settings.reportLogcat!==false,logcatBettercordOnly:!!settings.reportLogcatBettercordOnly,logcatFilterNoise:settings.reportLogcatFilterNoise!==false}))).then(text => {
            if (typeof text !== "string" || !text) throw new Error("empty report");
            const copy = () => {
                (reviewUI().clipboard || RN.Clipboard).setString(text);
                diagBusy("");
                reviewToast(reviewUI(), "Logs copied", bcIcon(5971, "CopyIcon"));
            };
            const saveDocuments = inspectedExport(11025, "saveDocuments"), dir = cacheDir();
            if (toClipboard || !files || typeof saveDocuments !== "function" || !dir) { copy(); return undefined; }
            const name = "bettercord-logs-" + backupDate(Date.now()) + ".txt";
            return Promise.resolve().then(() => files.writeFile("cache", name, text, "utf8"))
                .then(() => saveDocuments({sourceUris:["file://" + dir + "/" + name], fileName:name, mimeType:"text/plain"}))
                .then(result => {
                    const first = Array.isArray(result) ? result[0] : result;
                    if (first && first.error) throw new Error(String(first.error));
                    diagBusy("");
                    reviewToast(reviewUI(), "Logs saved", bcIcon(7683, "CircleCheckIcon"));
                }, error => {
                    diagBusy("");
                    if (!pickerCancelled(error)) showProblem("Couldn't export the logs", tr("Try Copy logs instead."));
                });
        }).catch(() => { diagBusy(""); showProblem("Couldn't export the logs", tr("Try again in a moment.")); });
    }
    function debugLogClear() {
        confirmAction("Clear the logs?", "The recorded logs and the last crash are removed from this phone. This can't be undone.", "Clear", () => {
            debugLog.lines = []; debugLog.dropped = 0; debugLog.started = settings.debugLog ? Date.now() : 0; debugLog.dirty = true;
            debugLogFlush();
            diagCall("forget").catch(() => {});
            diag.last = ""; notify("diag");
            reviewToast(reviewUI(), "Logs cleared", bcIcon(5978, "TrashIcon"));
        });
    }
    function troubleshootingGroup(ui) {
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Switch = ui.TableSwitchRow, busy = diag.busy;
        if (!Row && !Switch) return null;
        return el(Group, {key:"troubleshooting", title:tr("Troubleshooting")},
            Switch ? el(Switch, {key:"debugLog", label:tr("Debug logging"),
                subLabel:tr("Records what Discord and Bettercord do, so a problem can be tracked down. Discord runs a little slower while it's on."),
                icon:rowIcon(6652, "ClipboardListIcon"), value:!!settings.debugLog, onValueChange:value => { animateLayout(); setSetting("debugLog", value); }}) : null,
            Switch ? el(Switch, {key:"crashScreen", label:tr("Crash screen"), subLabel:tr("After Discord crashes, shows what went wrong, with Copy, Share and Export."),
                icon:rowIcon(6980, "CircleXIcon"), value:!!settings.crashScreen, onValueChange:value => setSetting("crashScreen", value)}) : null,
            Row ? el(Row, {key:"crash", label:diag.last ? tr("View last crash") : tr("Preview crash screen"),
                subLabel:diag.last ? diagSummary(diag.last) : tr("See what it looks like. Nothing crashes."),
                icon:rowIcon(5975, "CircleInformationIcon"), arrow:true, onPress:diagShow}) : null,
            Row ? el(Row, {key:"export", label:busy === "export" ? tr("Saving…") : tr("Export logs"),
                subLabel:tr("A text file with the logs, your phone's details and which features are on. Sign-ins are left out."),
                icon:rowIcon(5973, "DownloadIcon"), disabled:!!busy, onPress:() => debugLogExport(false)}) : null,
            Row ? el(Row, {key:"copy", label:busy === "copy" ? tr("Copying…") : tr("Copy diagnostic report"), subLabel:tr("Paste into a message or GitHub issue. Sign-ins and passwords are left out."),
                icon:rowIcon(5971, "CopyIcon"), disabled:!!busy, onPress:() => debugLogExport(true)}) : null,
            Row ? el(Row, {key:"clear", label:tr("Clear logs"), subLabel:tr("Removes the recorded logs and the last crash."),
                icon:rowIcon(5978, "TrashIcon"), onPress:debugLogClear}) : null,
            Switch ? el(Switch, {key:"privacyShield", label:tr("Privacy Shield"), subLabel:tr("Marks screenshots and diagnostics while sharing your screen."),
                icon:rowIcon(10895, "ShieldIcon"), value:!!settings.privacyShield, onValueChange:value => setSetting("privacyShield", value)}) : null,
            Row ? el(Row, {key:"net-ring", label:tr("Recent HTTP Inspector"),
                subLabel:(() => { const ring = Array.isArray(debugLog.netRing) ? debugLog.netRing : []; if (!ring.length) return tr("No HTTP calls recorded yet. Turn on Debug logging to capture redacted requests."); const last = ring[ring.length - 1]; return tr("{n} redacted calls \u00b7 last {m} {s} ({ms}ms)", {n:ring.length, m:last.method, s:last.status, ms:last.ms}); })(),
                icon:rowIcon(19818, "PuzzlePieceIcon"),
                onPress:() => { haptic("SELECTION"); const ring = Array.isArray(debugLog.netRing) ? debugLog.netRing : []; const txt = ring.length ? ring.slice(-15).map(e => e.method + " " + e.url + " -> " + e.status + " (" + e.ms + "ms" + (e.rl ? ", rl=" + e.rl : "") + ")").join("\n") : tr("No HTTP calls recorded yet."); try { if (RN.Clipboard && typeof RN.Clipboard.setString === "function") RN.Clipboard.setString(txt); } catch (_) { void _; } reviewToast(ui, ring.length ? tr("Copied {n} redacted HTTP entries", {n:Math.min(15, ring.length)}) : tr("No HTTP calls recorded yet."), bcIcon(5971, "CopyIcon")); }}) : null,
            Row ? el(Row, {key:"phoenix-probe", label:tr("Settings engine health"),
                subLabel:(() => { const p = phoenixBridge.lastProbe; if (!p) return tr("Tap to check Phoenix vs. Stock Settings state."); const parts = [p.phoenixActive ? tr("Phoenix active") : tr("Stock Settings")]; parts.push(p.hasConfig ? tr("Config OK") : tr("Config fallback")); parts.push(p.hasSettingsList ? tr("List OK") : tr("List missing")); return parts.join(" \u00b7 "); })(),
                icon:rowIcon(18032, "SparklesIcon"),
                onPress:() => { haptic("SELECTION"); const p = phoenixBridge.probe(); reviewToast(ui, p && p.phoenixActive ? tr("Phoenix active") : tr("Settings health refreshed"), bcIcon(18032, "SparklesIcon")); }}) : null,
            Row && debugLog.runtimeErrors.size > 0 ? el(Row, {key:"guard-reset", label:tr("Reset Hook Guards"),
                subLabel:tr("Clears tripped circuit breakers and re-enables guarded hooks."),
                icon:rowIcon(13157, "ArrowsUpDownIcon"),
                onPress:() => { haptic("IMPACT_LIGHT"); resetRuntimeErrors(); reviewToast(ui, tr("Hook guards reset"), bcIcon(7683, "CircleCheckIcon")); }}) : null);
    }
    function reportSectionsGroup(ui) {
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        if (!Switch) return null;
        const tog = (k, label, sub) => el(Switch, {key:k, label:tr(label), subLabel:sub ? tr(sub) : undefined, value:!!settings[k], onValueChange:v => setSetting(k, v)});
        return el(Group, {key:"report-sections", title:tr("Report sections & logcat filters")},
            tog("reportDevice", "Device & Display", "Phone model, Android build, screen metrics."),
            tog("reportMemory", "Memory & Storage", "RAM, heap, storage, battery & data saver."),
            tog("reportSettings", "Bettercord Settings", "Active Bettercord toggles & options."),
            tog("reportDebugLog", "Bettercord Debug Log", "Recorded Bettercord events & Web Runner errors."),
            tog("reportThreads", "Threads", "Active JVM thread stack traces."),
            tog("reportLogcat", "System Logcat", "Android process log output."),
            tog("reportLogcatFilterNoise", "Strip Logcat driver spam", "Hides repetitive Kumiho, AdrenoVK, CCodec, VRI & PlayCore lines."),
            tog("reportLogcatBettercordOnly", "Bettercord-only Logcat", "Keep only Bettercord, Hermes, ReactNativeJS & crash lines."));
    }
    // Pure-JS JPEG APP1 (EXIF/XMP/GPS) & APP13 (IPTC) segment stripper; safe pass-through on non-JPEG or error.
    function stripJpegExifBytes(bytes) {
        try {
            if (!bytes || bytes.length < 4 || bytes[0] !== 0xFF || bytes[1] !== 0xD8) return bytes;
            const out = [0xFF, 0xD8];
            let i = 2;
            while (i + 3 < bytes.length && bytes[i] === 0xFF) {
                const marker = bytes[i + 1];
                if (marker === 0xDA || marker === 0xD9) {
                    for (let j = i; j < bytes.length; j++) out.push(bytes[j]);
                    return new Uint8Array(out);
                }
                const len = (bytes[i + 2] << 8) | bytes[i + 3];
                if (len < 2 || i + 2 + len > bytes.length) return bytes;
                if (marker !== 0xE1 && marker !== 0xED) {
                    for (let j = i; j < i + 2 + len; j++) out.push(bytes[j]);
                }
                i += 2 + len;
            }
            return bytes;
        } catch (_) { return bytes; }
    }
    // Live CloudUpload hook for exifStrip: strips JPEG APP1/APP13 bytes when present and leaves PNG/GIF/WebP untouched.
    const exifStripInstrumented = new WeakSet();
    function instrumentExifStripUpload(CloudUpload) {
        if (!CloudUpload || !CloudUpload.prototype || exifStripInstrumented.has(CloudUpload)) return;
        exifStripInstrumented.add(CloudUpload);
        const origUpload = CloudUpload.prototype.upload;
        if (typeof origUpload !== "function") return;
        CloudUpload.prototype.upload = function () {
            try {
                if (enabled("exifStrip") && this && this.file && this.file.bytes instanceof Uint8Array) {
                    this.file.bytes = stripJpegExifBytes(this.file.bytes);
                }
            } catch (_) { void _; }
            return origUpload.apply(this, arguments);
        };
    }
    // Undo Send delayed queue: holds outgoing messages for undoSendDelaySec so they can be cancelled.
    const undoSendState = { pending: new Map(), seq: 0 };
    function cancelLastUndoSend() {
        const keys = Array.from(undoSendState.pending.keys());
        if (!keys.length) return false;
        const lastKey = keys[keys.length - 1];
        const entry = undoSendState.pending.get(lastKey);
        if (!entry) return false;
        clearTimeout(entry.timer);
        undoSendState.pending.delete(lastKey);
        if (settings.debugLog) dlog("I", "undoSend", "Cancelled pending send #" + lastKey);
        return true;
    }
    function undoSendHook(orig, self, args) {
        if (!enabled("undoSend") || !args || !args[1] || typeof args[1].content !== "string") return orig.apply(self, args);
        const delayMs = Math.max(1, Number(settings.undoSendDelaySec || 5)) * 1000;
        const id = ++undoSendState.seq;
        const snap = Array.prototype.slice.call(args);
        if (settings.debugLog) dlog("I", "undoSend", "Holding send #" + id + " for " + (delayMs / 1000) + "s");
        return new Promise((resolve, reject) => {
            const timer = setTimeout(() => {
                undoSendState.pending.delete(id);
                try { Promise.resolve(orig.apply(self, snap)).then(resolve, reject); }
                catch (err) { reject(err); }
            }, delayMs);
            undoSendState.pending.set(id, {timer, resolve, channelId:snap[0]});
        });
    }
    // Auto-retry failed sends (offline / 429 / 5xx) with one automatic backoff retry.
    function autoRetrySendHook(orig, self, args) {
        if (!enabled("autoRetrySend")) return orig.apply(self, args);
        const snap = Array.prototype.slice.call(args);
        try {
            return Promise.resolve(orig.apply(self, snap)).catch(err => {
                const status = err && (err.status || (err.body && err.body.status)) || 0;
                const retryable = status === 0 || status === 429 || status >= 500;
                if (!retryable) throw err;
                const waitMs = status === 429 ? 2000 : 1200;
                if (settings.debugLog) dlog("I", "autoRetrySend", "Retrying failed send (status=" + status + ") in " + waitMs + "ms");
                return new Promise((res, rej) => setTimeout(() => {
                    try { Promise.resolve(orig.apply(self, snap)).then(res, rej); } catch (e2) { rej(e2); }
                }, waitMs));
            });
        } catch (err) { throw err; }
    }
    function VoiceSpeedSettings() {
        useSettings("voiceSpeed"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const items = [
            {value:"1.0", label:tr("1.0x")},
            {value:"1.25", label:tr("1.25x")},
            {value:"1.5", label:tr("1.5x")},
            {value:"2.0", label:tr("2.0x")}
        ];
        return settingsBody(ui, [
            BettercordStatusCard({key:"vs-hero", title:tr("Playback speed: {s}x", {s:settings.voiceSpeedDefault}),
                body:tr("Default speed for voice messages across chats and DMs."),
                IconComponent:bcIcon(6826, "VoiceNormalIcon"), accent:!!settings.voiceSpeed}),
            el(RN.View, {key:"vs-seg", style:{paddingHorizontal:16, paddingVertical:8}},
                el(BettercordSegmented, {value:String(settings.voiceSpeedDefault || "1.0"), items,
                    onChange:v => { haptic("SELECTION"); setSetting("voiceSpeedDefault", v); }}))]);
    }
    function VoiceChangerSettings() {
        useSettings("voiceChanger"); useSettings("voiceChangerPreset"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const presets = [
            {value:"off", label:tr("Natural")},
            {value:"deep", label:tr("Deep")},
            {value:"chipmunk", label:tr("High")},
            {value:"robot", label:tr("Robot")},
            {value:"radio", label:tr("Radio")},
            {value:"studio", label:tr("Studio")}
        ];
        return settingsBody(ui, [
            BettercordStatusCard({key:"vc-hero", title:tr("Preset: {p}", {p:String(settings.voiceChangerPreset || "off").toUpperCase()}),
                body:tr("Applies Android audio EQ and bass-boost presets on this phone."),
                IconComponent:bcIcon(18032, "SparklesIcon"), accent:settings.voiceChangerPreset !== "off"}),
            el(RN.View, {key:"vc-seg", style:{paddingHorizontal:16, paddingVertical:8}},
                el(BettercordSegmented, {value:String(settings.voiceChangerPreset || "off"), items:presets, wrap:true,
                    onChange:v => {
                        haptic("SELECTION");
                        setSetting("voiceChangerPreset", v);
                        diagCall(!enabled("voiceChanger") || v === "off" ? "dsp:clear" : "dsp:set", v).catch(() => {});
                    }})),
            footnote("vc-note", "Beta: live WebRTC microphone pitch shifting requires a native audio hook.")]);
    }
    function UndoSendSettings() {
        useSettings("undoSend"); useSettings("undoSendDelaySec"); useLanguage();
        const [, setTick] = React.useState(0);
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const items = [
            {value:3, label:tr("3 sec")},
            {value:5, label:tr("5 sec")},
            {value:10, label:tr("10 sec")}
        ];
        return settingsBody(ui, [
            BettercordStatusCard({key:"us-hero", title:tr("Delay: {s} seconds", {s:settings.undoSendDelaySec}),
                body:undoSendState.pending.size > 0
                    ? tr("{n} message(s) waiting to send right now.", {n:undoSendState.pending.size})
                    : tr("Outgoing messages wait before sending so you can cancel mistakes."),
                IconComponent:bcIcon(5980, "ClockIcon"), accent:!!settings.undoSend}),
            el(RN.View, {key:"us-seg", style:{paddingHorizontal:16, paddingVertical:8}},
                el(BettercordSegmented, {value:Number(settings.undoSendDelaySec || 5), items,
                    onChange:v => { haptic("SELECTION"); setSetting("undoSendDelaySec", Number(v)); }})),
            Row && undoSendState.pending.size > 0 ? el(Group, {key:"us-act", title:tr("Pending queue")},
                el(Row, {key:"us-cancel", label:tr("Cancel last pending send"), subLabel:tr("{n} queued", {n:undoSendState.pending.size}),
                    icon:rowIcon(5978, "TrashIcon"),
                    onPress:() => { haptic("IMPACT_LIGHT"); cancelLastUndoSend(); setTick(n => n + 1); reviewToast(ui, tr("Pending send cancelled"), bcIcon(7683, "CircleCheckIcon")); }})) : null]);
    }
    const bettercordLockState = { sub: null, lastPromptAt: 0, booted: false };
    function bettercordLockPromptCheck(reason) {
        if (!features.bettercordLock || !enabled("bettercordLock")) return;
        const now = Date.now();
        if (now - bettercordLockState.lastPromptAt < 1500) return;
        bettercordLockState.lastPromptAt = now;
        try { if (settings.debugLog) dlog("I", "lock", "check (" + reason + ")"); } catch (_) { void _; }
        diagCall("lock:check").then(res => {
            const out = String(res || "");
            try { if (settings.debugLog) dlog("I", "lock", "result: " + out); } catch (_) { void _; }
            if (out.indexOf("denied:") === 0 && out !== "denied:in_flight" && RN && RN.Alert && typeof RN.Alert.alert === "function") {
                RN.Alert.alert(tr("Bettercord is locked"), tr("Verify with fingerprint or device PIN to continue."), [
                    {text:tr("Turn off lock"), style:"destructive", onPress:() => setSetting("bettercordLock", false)},
                    {text:tr("Retry"), onPress:() => { bettercordLockState.lastPromptAt = 0; bettercordLockPromptCheck("retry"); }}
                ]);
            }
        }).catch(() => {});
    }
    function bettercordLockSync(promptOnEnable) {
        if (!features.bettercordLock) return;
        const on = enabled("bettercordLock");
        const sec = Math.max(0, Math.min(3600, Number(settings.bettercordLockTimeoutSec || 0)));
        diagCall(on ? "lock:on" : "lock:off").catch(() => {});
        diagCall("lock:timeout", String(sec)).catch(() => {});
        if (!bettercordLockState.sub && RN && RN.AppState && typeof RN.AppState.addEventListener === "function") {
            try {
                bettercordLockState.sub = RN.AppState.addEventListener("change", next => {
                    if (next === "background") {
                        diagCall("lock:background").catch(() => {});
                    } else if (next === "active") {
                        bettercordLockPromptCheck("resume");
                    }
                });
            } catch (_) { void _; }
        }
        if (on && !bettercordLockState.booted && !promptOnEnable) {
            bettercordLockState.booted = true;
            later(() => bettercordLockPromptCheck("boot"), 800);
        }
    }
    function BettercordLockSettings() {
        useSettings("bettercordLock"); useSettings("bettercordLockTimeoutSec"); useLanguage();
        const [lockInfo, setLockInfo] = React.useState(null);
        React.useEffect(() => {
            let alive = true;
            try { bettercordLockSync(false); } catch (_) { void _; }
            diagCall("lock:status").then(raw => {
                if (!alive) return;
                try { setLockInfo(JSON.parse(raw)); } catch (_) { void _; }
            }).catch(() => {});
            return () => { alive = false; };
        }, [settings.bettercordLock, settings.bettercordLockTimeoutSec]);
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const items = [
            {value:0, label:tr("Always")},
            {value:30, label:tr("30s")},
            {value:60, label:tr("1m")},
            {value:300, label:tr("5m")}
        ];
        const secNow = Number(settings.bettercordLockTimeoutSec || 0);
        const permOk = lockInfo ? !!lockInfo.perm : true;
        const secOk = lockInfo ? !!lockInfo.secure : true;
        const statusParts = [];
        if (lockInfo) {
            statusParts.push(permOk ? tr("Permission OK") : tr("Permission missing (PIN fallback)"));
            statusParts.push(secOk ? tr("Screen lock ready") : tr("No device lock set"));
        }
        return settingsBody(ui, [
            BettercordStatusCard({key:"bl-hero", title:settings.bettercordLock ? tr("Biometric lock ready") : tr("Lock is off"),
                body:(secNow === 0
                    ? tr("Prompts fingerprint or device PIN every launch and resume.")
                    : tr("Prompts after {s}s in background.", {s:secNow})) +
                    (statusParts.length ? " \u00b7 " + statusParts.join(" \u00b7 ") : ""),
                IconComponent:bcIcon(10895, "ShieldIcon"), accent:!!settings.bettercordLock && permOk}),
            el(RN.View, {key:"bl-seg", style:{paddingHorizontal:16, paddingVertical:8}},
                el(BettercordSegmented, {value:secNow, items,
                    onChange:v => {
                        const sec = Number(v);
                        haptic("SELECTION");
                        setSetting("bettercordLockTimeoutSec", sec);
                        diagCall(enabled("bettercordLock") ? "lock:on" : "lock:off").catch(() => {});
                        diagCall("lock:timeout", String(sec)).catch(() => {});
                    }})),
            lockInfo && Row ? el(Group, {key:"bl-diag", title:tr("Device status")},
                el(Row, {key:"bl-perm", label:tr("Biometric permission"),
                    subLabel:permOk ? tr("USE_BIOMETRIC granted") : tr("Missing in manifest \u2014 PIN fallback active"),
                    icon:rowIcon(permOk ? 7636 : 8104, permOk ? "CheckmarkSmallIcon" : "WarningIcon")}),
                el(Row, {key:"bl-sec", label:tr("Device screen lock"),
                    subLabel:secOk ? tr("PIN, pattern, password, or biometric enrolled") : tr("Set a screen lock in Android Settings"),
                    icon:rowIcon(secOk ? 7636 : 8104, secOk ? "CheckmarkSmallIcon" : "WarningIcon")})) : null,
            el(Group, {key:"bl-act", title:tr("Verify")},
                Row ? el(Row, {key:"bl-test", label:tr("Test biometric prompt now"), subLabel:tr("Opens native Android BiometricPrompt / PIN."),
                    icon:rowIcon(10895, "ShieldIcon"), arrow:true,
                    onPress:() => {
                        haptic("SELECTION");
                        diagCall("lock:prompt").then(res => reviewToast(ui, res === "ok" ? tr("Unlocked!") : String(res), bcIcon(10895, "ShieldIcon"))).catch(() => {});
                    }}) : null)]);
    }
    function NetInspectorSettings() {
        useSettings("netInspector"); useLanguage();
        const [flt, setFlt] = React.useState("ALL");
        const [, setTick] = React.useState(0);
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const ring = Array.isArray(debugLog.netRing) ? debugLog.netRing : [];
        const errs = ring.filter(e => (e.status || 0) >= 400).length;
        const shown = ring.filter(e => flt === "ALL" ? true : flt === "ERR" ? (e.status || 0) >= 400 : e.method === flt);
        const items = [
            {value:"ALL", label:tr("All ({n})", {n:ring.length})},
            {value:"GET", label:tr("GET")},
            {value:"POST", label:tr("POST")},
            {value:"ERR", label:tr("Errors ({n})", {n:errs})}
        ];
        const methodPillColor = (method, status) => {
            if ((status || 0) >= 400) return "#f57376";
            const m = String(method || "").toUpperCase();
            if (m === "GET") return "#45d483";
            if (m === "POST" || m === "PUT" || m === "PATCH") return "#8ea1e1";
            if (m === "DELETE") return "#f0b232";
            return "#949ba4";
        };
        return settingsBody(ui, [
            BettercordStatusCard({key:"ni-hero", title:tr("{n} redacted requests", {n:ring.length}),
                body:errs > 0
                    ? tr("{e} failed (4xx/5xx). Auth tokens and cookies are never stored.", {e:errs})
                    : tr("Zero HTTP errors captured. Turn on Debug logging to record live traffic."),
                IconComponent:bcIcon(19818, "PuzzlePieceIcon"), accent:errs === 0 && ring.length > 0}),
            el(RN.View, {key:"ni-seg", style:{paddingHorizontal:16, paddingVertical:8}},
                el(BettercordSegmented, {value:flt, items, onChange:v => { haptic("SELECTION"); setFlt(v); }})),
            el(Group, {key:"ni-summary", title:tr("Actions")},
                Row ? el(Row, {key:"ni-copy", label:tr("Copy filtered JSON"), subLabel:tr("Copies {n} matching entries to clipboard.", {n:shown.length}),
                    icon:rowIcon(5971, "CopyIcon"),
                    onPress:() => { haptic("SELECTION"); try { if (RN.Clipboard && typeof RN.Clipboard.setString === "function") RN.Clipboard.setString(JSON.stringify(shown, null, 2)); } catch (_) { void _; } reviewToast(ui, tr("Copied {n} HTTP entries", {n:shown.length}), bcIcon(5971, "CopyIcon")); }}) : null,
                Row ? el(Row, {key:"ni-clear", label:tr("Clear HTTP ring buffer"), subLabel:tr("Empties captured requests from memory."),
                    icon:rowIcon(5978, "TrashIcon"),
                    onPress:() => { haptic("IMPACT_LIGHT"); if (Array.isArray(debugLog.netRing)) debugLog.netRing.length = 0; setTick(n => n + 1); reviewToast(ui, tr("Network ring cleared"), bcIcon(5978, "TrashIcon")); }}) : null),
            shown.length ? el(Group, {key:"ni-recent", title:tr("Recent traffic")},
                ...shown.slice(-15).reverse().map((e, idx) => {
                    const mc = methodPillColor(e.method, e.status);
                    const urlStr = String(e.url || "");
                    return Row ? el(Row, {key:"r" + idx, label:String(e.method || "REQ") + " \u00b7 " + String(e.status || 0) + " (" + String(e.ms || 0) + " ms)",
                        subLabel:urlStr,
                        onPress:() => { haptic("SELECTION"); try { if (RN.Clipboard && typeof RN.Clipboard.setString === "function") RN.Clipboard.setString(urlStr); } catch (_) { void _; } reviewToast(ui, tr("Copied URL"), bcIcon(5971, "CopyIcon")); },
                        trailing:el(RN.View, {style:{paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:mc + "24"}},
                            el(RN.Text, {style:{color:mc, fontSize:11, fontWeight:"700"}}, String((e.status || 0) >= 400 ? "ERR" : (e.method || "OK")).toUpperCase()))}) : null;
                })) : null]);
    }
    function StorageManagerSettings() {
        useSettings("storageManager"); useLanguage();
        const [, setTick] = React.useState(0);
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const ring = Array.isArray(debugLog.netRing) ? debugLog.netRing : [];
        const sBytes = (() => { try { return JSON.stringify(settings).length; } catch (_) { return 0; } })();
        const lBytes = (() => { try { return debugLog.lines.reduce((a, b) => a + String(b).length, 0); } catch (_) { return 0; } })();
        const totalKb = ((sBytes + lBytes) / 1024).toFixed(1);
        const probe = stripJpegExifBytes(new Uint8Array([0xFF, 0xD8, 0xFF, 0xE1, 0x00, 0x04, 0x45, 0x78, 0xFF, 0xD9]));
        const statTile = (key, label, value, accent) => el(RN.View, {key, style:{flex:1, minWidth:130, borderRadius:14, padding:12, gap:2, backgroundColor:"#4e505824", borderWidth:1, borderColor:accent + "44"}},
            el(RN.Text, {style:{color:accent, fontSize:16, fontWeight:"700"}}, value),
            el(RN.Text, {style:{color:"#949ba4", fontSize:12, fontWeight:"500"}}, label));
        return settingsBody(ui, [
            BettercordStatusCard({key:"sm-hero", title:tr("{kb} KB local footprint", {kb:totalKb}),
                body:tr("Settings, debug log, and {n} redacted HTTP entries stored on device.", {n:ring.length}),
                IconComponent:bcIcon(10984, "FileIcon"), accent:true}),
            el(RN.View, {key:"sm-tiles", style:{flexDirection:"row", flexWrap:"wrap", gap:8, paddingHorizontal:16, paddingBottom:4}},
                statTile("t-set", tr("Settings"), (sBytes / 1024).toFixed(1) + " KB", "#5865f2"),
                statTile("t-log", tr("Log buffer"), debugLog.lines.length + " lines", "#45d483"),
                statTile("t-net", tr("HTTP ring"), ring.length + " reqs", "#38bdf8"),
                statTile("t-exif", tr("EXIF probe"), probe.length + " B clean", "#a855f7")),
            el(Group, {key:"sm-stats", title:tr("Breakdown")},
                Row ? el(Row, {key:"sm-s", label:tr("Settings file"), subLabel:(sBytes / 1024).toFixed(1) + " KB"}) : null,
                Row ? el(Row, {key:"sm-l", label:tr("Debug log buffer"), subLabel:(lBytes / 1024).toFixed(1) + " KB (" + debugLog.lines.length + " lines)"}) : null,
                Row ? el(Row, {key:"sm-n", label:tr("Network ring buffer"), subLabel:ring.length + " entries"}) : null,
                Row ? el(Row, {key:"sm-exif", label:tr("EXIF stripper self-test"), subLabel:tr("Ready ({b} bytes after strip)", {b:probe.length})}) : null),
            el(Group, {key:"sm-act", title:tr("Cleanup")},
                Row ? el(Row, {key:"sm-clear", label:tr("Clear diagnostic buffers"), subLabel:tr("Frees in-memory debug log & HTTP ring without touching settings."),
                    icon:rowIcon(5978, "TrashIcon"),
                    onPress:() => { haptic("IMPACT_LIGHT"); if (Array.isArray(debugLog.netRing)) debugLog.netRing.length = 0; debugLog.lines.length = 0; setTick(n => n + 1); reviewToast(ui, tr("Cleared diagnostic buffers"), bcIcon(5978, "TrashIcon")); }}) : null)]);
    }
    // --- Live send/edit hooks (all throw-isolated, OFF passthrough, user-configurable) ---
    const HIDDEN_ZW_RE = /[\u200B-\u200F\u2060-\u2064\uFEFF]/g;
    const HIDDEN_BIDI_RE = /[\u202A-\u202E]/g;
    function stripHiddenApply(text) {
        let out = text;
        if (settings.stripHiddenZeroWidth !== false) out = out.replace(HIDDEN_ZW_RE, "");
        if (settings.stripHiddenBidi !== false) out = out.replace(HIDDEN_BIDI_RE, "");
        return out;
    }
    function stripHiddenCharsSend(orig, self, args) {
        if (!enabled("stripHiddenChars")) return orig.apply(self, args);
        try {
            const msg = args && args[1];
            if (msg && typeof msg.content === "string") {
                const cleaned = stripHiddenApply(msg.content);
                if (cleaned !== msg.content) {
                    if (settings.stripHiddenToast) {
                        const diff = msg.content.length - cleaned.length;
                        reviewToast(reviewUI(), tr("Stripped {n} hidden char(s)", {n:diff}), bcIcon(10895, "ShieldIcon"));
                    }
                    const next = Array.prototype.slice.call(args);
                    next[1] = cloneRecord(msg, {content:cleaned});
                    return orig.apply(self, next);
                }
            }
        } catch (_) { void _; }
        return orig.apply(self, args);
    }
    function stripHiddenCharsEdit(orig, self, args) {
        if (!enabled("stripHiddenChars") || settings.stripHiddenEdits === false) return orig.apply(self, args);
        try {
            const msg = args && args[2];
            if (msg && typeof msg.content === "string") {
                const cleaned = stripHiddenApply(msg.content);
                if (cleaned !== msg.content) {
                    const next = Array.prototype.slice.call(args);
                    next[2] = cloneRecord(msg, {content:cleaned});
                    return orig.apply(self, next);
                }
            }
        } catch (_) { void _; }
        return orig.apply(self, args);
    }
    const SCAM_LOOKALIKE_RE = /\b(dlscord|discrod|disc0rd|discorcl|dicsord|stearncommunity|steamcommunlty)\b/i;
    const SCAM_GIFT_RE = /\b(nitro-?gift|free-?nitro)\b/i;
    const SCAM_PUNY_RE = /xn--/i;
    function scamLinkMatch(txt) {
        if (settings.scamLinkLookalikes !== false) { const m = txt.match(SCAM_LOOKALIKE_RE); if (m) return m[0]; }
        if (settings.scamLinkPunycode !== false) { const m = txt.match(SCAM_PUNY_RE); if (m) return m[0]; }
        if (settings.scamLinkGift !== false) { const m = txt.match(SCAM_GIFT_RE); if (m) return m[0]; }
        return null;
    }
    function scamLinkWarningsSend(orig, self, args) {
        if (!enabled("scamLinkWarnings")) return orig.apply(self, args);
        try {
            const msg = args && args[1];
            const txt = msg && typeof msg.content === "string" ? msg.content : "";
            const hit = txt ? scamLinkMatch(txt) : null;
            if (hit && RN && RN.Alert && typeof RN.Alert.alert === "function") {
                return new Promise(resolve => {
                    try {
                        RN.Alert.alert(tr("Possible scam link detected"), tr("Matched suspicious pattern \"{p}\". Send anyway?", {p:hit}), [
                            {text:tr("Cancel"), style:"cancel", onPress:() => resolve(undefined)},
                            {text:tr("Send anyway"), style:"destructive", onPress:() => resolve(orig.apply(self, args))}
                        ]);
                    } catch (_) { resolve(orig.apply(self, args)); }
                });
            }
        } catch (_) { void _; }
        return orig.apply(self, args);
    }
    const SECRET_DISCORD_RE = /\b[MN][A-Za-z\d]{23,28}\.[A-Za-z\d_\-]{6}\.[A-Za-z\d_\-]{27,}\b/;
    const SECRET_API_RE = /\b(AIza[0-9A-Za-z_\-]{25,}|sk-[0-9A-Za-z]{20,}|ghp_[0-9A-Za-z]{25,}|eyJ[A-Za-z0-9_\-]{12,}\.[A-Za-z0-9_\-]{12,}\.[A-Za-z0-9_\-]{10,})\b/;
    const SECRET_KEY_RE = /-----BEGIN [A-Z ]*PRIVATE KEY-----/;
    function sendGuardsMatch(txt) {
        if (settings.sendGuardsTokens !== false && SECRET_DISCORD_RE.test(txt)) return "Discord token";
        if (settings.sendGuardsApiKeys !== false && SECRET_API_RE.test(txt)) return "API key or JWT";
        if (settings.sendGuardsPrivateKeys !== false && SECRET_KEY_RE.test(txt)) return "private key";
        return "";
    }
    function sendGuardsHook(orig, self, args) {
        if (!enabled("sendGuards")) return orig.apply(self, args);
        try {
            const msg = args && args[1];
            const txt = msg && typeof msg.content === "string" ? msg.content : "";
            const kind = txt ? sendGuardsMatch(txt) : "";
            if (kind) {
                if (settings.sendGuardsMode === "block") {
                    reviewToast(reviewUI(), tr("Blocked sending possible {k}", {k:kind}), bcIcon(10895, "ShieldIcon"));
                    return undefined;
                }
                if (RN && RN.Alert && typeof RN.Alert.alert === "function") {
                    return new Promise(resolve => {
                        try {
                            RN.Alert.alert(tr("Possible secret detected"), tr("This message looks like it contains a {k}. Send anyway?", {k:kind}), [
                                {text:tr("Cancel"), style:"cancel", onPress:() => resolve(undefined)},
                                {text:tr("Send anyway"), style:"destructive", onPress:() => resolve(orig.apply(self, args))}
                            ]);
                        } catch (_) { resolve(orig.apply(self, args)); }
                    });
                }
            }
        } catch (_) { void _; }
        return orig.apply(self, args);
    }
    function ChatMicroToolsSettings() {
        useSettings("chatMicroTools"); useLanguage();
        const [tool, setTool] = React.useState("calc");
        const [result, setResult] = React.useState("");
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const items = [
            {value:"calc", label:tr("Calc")},
            {value:"dice", label:tr("Dice")},
            {value:"b64", label:tr("Base64")},
            {value:"units", label:tr("Units")}
        ];
        const runDemo = (label, val) => {
            haptic("SELECTION");
            setResult(val);
            try { if (RN.Clipboard && typeof RN.Clipboard.setString === "function") RN.Clipboard.setString(String(val)); } catch (_) { void _; }
            reviewToast(ui, label + ": " + String(val), bcIcon(5971, "CopyIcon"));
        };
        return settingsBody(ui, [
            BettercordStatusCard({key:"mt-hero", title:tr("Offline chat micro-tools"),
                body:result ? tr("Last copied: {r}", {r:result}) : tr("100% offline utilities. Tap any action to compute and copy."),
                IconComponent:bcIcon(17764, "WrenchIcon"), accent:!!settings.chatMicroTools}),
            el(RN.View, {key:"mt-seg", style:{paddingHorizontal:16, paddingVertical:8}},
                el(BettercordSegmented, {value:tool, items, onChange:v => { haptic("SELECTION"); setTool(v); }})),
            el(Group, {key:"mt-act", title:tr("Quick tools")},
                tool === "dice" && Row ? el(Row, {key:"d20", label:tr("Roll d20"), subLabel:tr("Random 1\u201320, copies result"), onPress:() => runDemo("d20", Math.floor(Math.random() * 20) + 1)}) : null,
                tool === "dice" && Row ? el(Row, {key:"d6", label:tr("Roll 2d6"), subLabel:tr("Random 2\u201312, copies result"), onPress:() => runDemo("2d6", (Math.floor(Math.random() * 6) + 1) + (Math.floor(Math.random() * 6) + 1))}) : null,
                tool === "calc" && Row ? el(Row, {key:"unix", label:tr("Copy Unix timestamp"), subLabel:tr("Seconds since epoch for Discord <t:...> tags"), onPress:() => runDemo("Unix", Math.floor(Date.now() / 1000))}) : null,
                tool === "b64" && Row ? el(Row, {key:"rot", label:tr("Copy ROT13 sample"), subLabel:tr("Offline text encoding helper"), onPress:() => runDemo("ROT13", "Bettercord".replace(/[A-Za-z]/g, c => String.fromCharCode(c.charCodeAt(0) + (c.toLowerCase() < "n" ? 13 : -13))))}) : null,
                tool === "units" && Row ? el(Row, {key:"km", label:tr("100 mi \u2192 km"), subLabel:tr("160.93 km"), onPress:() => runDemo("km", "160.93 km")}) : null,
                tool === "units" && Row ? el(Row, {key:"cf", label:tr("20 \u00b0C \u2192 \u00b0F"), subLabel:tr("68.0 \u00b0F"), onPress:() => runDemo("\u00b0F", "68.0 \u00b0F")}) : null,
                Row ? el(Row, {key:"qel", label:tr("Copy last sent message"), subLabel:tr("Quick-edit helper for current channel"), onPress:() => quickEditLastRun(ui)}) : null)]);
    }
    const TONE_TAGS = [
        ["/s", "Sarcastic"], ["/j", "Joking"], ["/hj", "Half-joking"], ["/gen", "Genuine"],
        ["/srs", "Serious"], ["/lh", "Light-hearted"], ["/pos", "Positive"], ["/neg", "Negative"], ["/nm", "Not mad"]
    ];
    function ToneIndicatorsSettings() {
        useSettings("toneIndicators"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        return settingsBody(ui, [
            BettercordStatusCard({key:"ti-hero", title:tr("Tone indicators helper"),
                body:tr("Tap any tag below to copy it straight to your clipboard."),
                IconComponent:bcIcon(11534, "KeyboardIcon"), accent:!!settings.toneIndicators}),
            el(Group, {key:"ti-list", title:tr("Common tags")},
                ...TONE_TAGS.map(([tag, meaning]) => Row ? el(Row, {key:tag, label:tag, subLabel:tr(meaning),
                    icon:rowIcon(5971, "CopyIcon"),
                    onPress:() => { haptic("SELECTION"); try { if (RN.Clipboard && typeof RN.Clipboard.setString === "function") RN.Clipboard.setString(tag); } catch (_) { void _; } reviewToast(ui, tr("Copied {t}", {t:tag}), bcIcon(5971, "CopyIcon")); }}) : null))]);
    }
    function readMoreCollapseRow(message, source) {
        if (!message || !Array.isArray(message.content)) return message;
        const raw = source && typeof source.content === "string" ? source.content : "";
        const lim = Math.max(200, Number(settings.readMoreCollapseLimit || 650));
        const maxLines = Math.max(4, Number(settings.readMoreCollapseLines || 14));
        if (!raw || (raw.length <= lim && raw.split("\n").length <= maxLines)) return message;
        const oneLine = settings.readMoreCollapseStyle === "oneline";
        const preview = oneLine
            ? raw.replace(/\s+/g, " ").slice(0, 140).trimEnd()
            : raw.slice(0, Math.min(360, lim)).split("\n").slice(0, Math.min(8, maxLines)).join("\n").trimEnd();
        patchHit("readMoreCollapse");
        return cloneRecord(message, {content:[{type:"text", content:preview + "\n\u2026 [Collapsed " + raw.length + " chars]"}]});
    }
    function betterPollsRow(message, source) {
        if (!message || !Array.isArray(message.content)) return message;
        const poll = source && source.poll;
        const counts = poll && poll.results && Array.isArray(poll.results.answer_counts) ? poll.results.answer_counts : null;
        if (!counts || !counts.length) return message;
        let total = 0, best = 0;
        for (let i = 0; i < counts.length; i++) {
            const c = Number(counts[i] && counts[i].count) || 0;
            total += c;
            if (c > best) best = c;
        }
        const minV = Math.max(1, Number(settings.betterPollsMinVotes || 1));
        if (total < minV) return message;
        const pct = Math.round((best / total) * 100);
        const fmt = String(settings.betterPollsFormat || "full");
        const tag = fmt === "votes" ? " \u00b7 Poll: " + total + " votes" :
            fmt === "leader" ? " \u00b7 Poll lead: " + pct + "%" :
            " \u00b7 Poll: " + total + " votes (lead " + pct + "%)";
        const last = message.content[message.content.length - 1];
        if (last && typeof last.content === "string" && (last.content.indexOf(" \u00b7 Poll: ") >= 0 || last.content.indexOf(" \u00b7 Poll lead: ") >= 0)) return message;
        patchHit("betterPolls");
        return cloneRecord(message, {content:message.content.concat([{type:"text", content:tag}])});
    }
    const quickEditState = { lastByChannel: Object.create(null), lastChannel: "" };
    function quickEditRemember(msg) {
        if (!msg || !msg.channel_id && !msg.channelId) return;
        const ch = String(msg.channel_id || msg.channelId);
        const meUser = typeof userStore === "object" && userStore && typeof userStore.getCurrentUser === "function" ? userStore.getCurrentUser() : null;
        const me = meUser && meUser.id;
        const authorId = msg.author && msg.author.id;
        if (!me || !authorId || String(authorId) !== String(me)) return;
        const text = typeof msg.content === "string" ? msg.content : "";
        if (!text) return;
        quickEditState.lastByChannel[ch] = { id: String(msg.id || ""), content: text };
        quickEditState.lastChannel = ch;
    }
    function quickEditLastRun(ui) {
        const ch = quickEditState.lastChannel;
        const rec = ch ? quickEditState.lastByChannel[ch] : null;
        if (!rec || !rec.content) { reviewToast(ui, tr("No recent sent message cached yet"), bcIcon(10051, "PencilIcon")); return; }
        try { if (RN && RN.Clipboard && typeof RN.Clipboard.setString === "function") RN.Clipboard.setString(rec.content); } catch (_) { void _; }
        patchHit("quickEditLast");
        reviewToast(ui, tr("Copied last message for quick edit"), bcIcon(10051, "PencilIcon"));
    }
    const typingSpooferState = { mod: null, timer: null, stopAt: 0, channelId: "" };
    function typingSpooferStop() {
        if (typingSpooferState.timer) { try { clearInterval(typingSpooferState.timer); } catch (_) { void _; } typingSpooferState.timer = null; }
        typingSpooferState.stopAt = 0;
        typingSpooferState.channelId = "";
    }
    function typingSpooferStart(ui) {
        typingSpooferStop();
        if (!enabled("typingSpoofer") || settings.masterPause) { reviewToast(ui, tr("Enable Typing indicator spoofer first"), bcIcon(8104, "WarningIcon")); return; }
        const sel = inspectedExport(5147, "default");
        const ch = (sel && typeof sel.getChannelId === "function" ? String(sel.getChannelId() || "") : "") || quickEditState.lastChannel;
        const mod = typingSpooferState.mod || inspectedExport(13014, "default");
        if (!ch || !mod || typeof mod.startTyping !== "function") { reviewToast(ui, tr("Open a text channel first"), bcIcon(8104, "WarningIcon")); return; }
        const mins = Math.max(1, Math.min(15, Number(settings.typingSpooferMinutes || 5)));
        typingSpooferState.channelId = ch;
        typingSpooferState.stopAt = Date.now() + mins * 60000;
        const tick = () => {
            if (!enabled("typingSpoofer") || settings.masterPause || Date.now() >= typingSpooferState.stopAt) { typingSpooferStop(); return; }
            try { mod.startTyping(typingSpooferState.channelId); patchHit("typingSpoofer"); } catch (_) { typingSpooferStop(); }
        };
        tick();
        typingSpooferState.timer = setInterval(tick, 8000);
        reviewToast(ui, tr("Typing spoofer running ({m}m max)", {m:mins}), bcIcon(8104, "WarningIcon"));
    }
    const autoReactState = { mod: null, sub: false, lastAt: 0 };
    function autoReactSync() {
        if (autoReactState.sub || !enabled("autoReact")) return;
        const d = dispatcher || inspectedExport(14088, "default");
        if (!d || typeof d.subscribe !== "function") return;
        autoReactState.sub = true;
        try {
            d.subscribe("MESSAGE_CREATE", ev => {
                if (!enabled("autoReact") || settings.masterPause || !ev || ev.optimistic) return;
                const msg = ev.message;
                if (!msg || !msg.id || !ev.channelId) return;
                if (settings.autoReactSkipBots !== false && msg.author && msg.author.bot) return;
                const allow = String(settings.autoReactChannels || "").trim();
                if (allow && allow.split(",").map(s => s.trim()).filter(Boolean).indexOf(String(ev.channelId)) < 0) return;
                const me = typeof userStore === "object" && userStore && typeof userStore.getCurrentUser === "function" ? userStore.getCurrentUser() : null;
                if (me && msg.author && String(msg.author.id) === String(me.id)) return;
                const minMs = Math.max(3500, Number(settings.autoReactCooldownSec || 4) * 1000);
                const now = Date.now();
                if (now - autoReactState.lastAt < minMs) return;
                const mod = autoReactState.mod || safeRequire(8457);
                if (!mod || typeof mod.addReaction !== "function") return;
                autoReactState.lastAt = now;
                const emoji = String(settings.autoReactEmoji || "\u2764\ufe0f");
                try { mod.addReaction(ev.channelId, msg.id, { name: emoji }); patchHit("autoReact"); } catch (_) { void _; }
            });
        } catch (_) { autoReactState.sub = false; }
    }
    function dynamicPillSummary() {
        if (!enabled("dynamicPill")) return "";
        const detailed = settings.dynamicPillStyle === "detailed";
        const parts = [];
        if (settings.dynamicPillVoice !== false && enabled("voiceSpeed")) {
            const spd = String(settings.voiceSpeedDefault || "1.0");
            parts.push(detailed ? "Voice speed " + spd + "\u00d7" : spd + "\u00d7");
        }
        if (settings.dynamicPillTyping !== false && typingSpooferState.timer && typingSpooferState.stopAt > Date.now()) {
            const rem = Math.ceil((typingSpooferState.stopAt - Date.now()) / 60000);
            parts.push(detailed ? "Typing spoofer " + rem + "m left" : "Typing " + rem + "m");
        }
        if (settings.dynamicPillOnline !== false && enabled("alwaysOnline")) {
            parts.push(detailed ? "Always online active" : "Online lock");
        }
        return parts.join(" \u00b7 ");
    }
    function DynamicPillSettings() {
        useSettings("dynamicPill"); useSettings("dynamicPillVoice"); useSettings("dynamicPillTyping");
        useSettings("dynamicPillOnline"); useSettings("dynamicPillStyle"); useSettings("dynamicPillTap"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const pill = dynamicPillSummary();
        const styleVal = String(settings.dynamicPillStyle || "compact");
        const tapVal = String(settings.dynamicPillTap || "hub");
        return settingsBody(ui, [
            BettercordStatusCard({key:"dp-hero", title:pill ? pill : tr("Live Status Pill preview"),
                body:pill ? tr("Shown right inside Bettercord Hub when tracked features are active. Never draws over other apps.") :
                    tr("Turn on Voice speed, Always online, or Typing spoofer to see live chips appear here and in Bettercord Hub."),
                IconComponent:bcIcon(18032, "SparklesIcon"), accent:!!settings.dynamicPill}),
            el(Group, {key:"dp-chips", title:tr("Visible chips")},
                switchRow(Switch, "dynamicPillVoice", "Voice speed", "Shows your active voice-message playback speed.", rowIcon(10982, "WaveformIcon")),
                switchRow(Switch, "dynamicPillTyping", "Typing timer", "Shows remaining auto-stop minutes while Typing spoofer runs.", rowIcon(11534, "KeyboardIcon")),
                switchRow(Switch, "dynamicPillOnline", "Online lock", "Shows when Always online keeper is holding you active.", rowIcon(15988, "UserClockIcon"))),
            el(RN.View, {key:"dp-style", style:{paddingHorizontal:16, paddingVertical:8, gap:8}},
                el(BettercordSegmented, {segKey:"dp-style", value:styleVal, items:[{value:"compact", label:tr("Compact")}, {value:"detailed", label:tr("Detailed")}],
                    onChange:v => { haptic("SELECTION"); setSetting("dynamicPillStyle", String(v)); }}),
                el(BettercordSegmented, {segKey:"dp-tap", value:tapVal, items:[{value:"hub", label:tr("Tap: Hub")}, {value:"copy", label:tr("Tap: Copy")}, {value:"controls", label:tr("Tap: Options")}],
                    onChange:v => { haptic("SELECTION"); setSetting("dynamicPillTap", String(v)); }}))]);
    }
    function ReadMoreCollapseSettings() {
        useSettings("readMoreCollapse"); useSettings("readMoreCollapseLimit"); useSettings("readMoreCollapseLines"); useSettings("readMoreCollapseStyle"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const lim = Number(settings.readMoreCollapseLimit || 650);
        const lines = Number(settings.readMoreCollapseLines || 14);
        const styleVal = String(settings.readMoreCollapseStyle || "snippet");
        return settingsBody(ui, [
            BettercordStatusCard({key:"rm-hero", title:tr("Collapse threshold"),
                body:tr("Messages longer than {c} characters or {l} lines are folded into a compact preview on this phone.", {c:lim, l:lines}),
                IconComponent:bcIcon(5975, "CircleInformationIcon"), accent:!!settings.readMoreCollapse}),
            el(RN.View, {key:"rm-seg", style:{paddingHorizontal:16, paddingVertical:8, gap:8}},
                el(BettercordSegmented, {segKey:"rm-lim", value:lim, items:[{value:350, label:tr("350 chars")}, {value:650, label:tr("650 chars")}, {value:1200, label:tr("1200 chars")}],
                    onChange:v => { haptic("SELECTION"); setSetting("readMoreCollapseLimit", Number(v)); }}),
                el(BettercordSegmented, {segKey:"rm-lines", value:lines, items:[{value:8, label:tr("8 lines")}, {value:14, label:tr("14 lines")}, {value:25, label:tr("25 lines")}],
                    onChange:v => { haptic("SELECTION"); setSetting("readMoreCollapseLines", Number(v)); }}),
                el(BettercordSegmented, {segKey:"rm-style", value:styleVal, items:[{value:"snippet", label:tr("Snippet")}, {value:"oneline", label:tr("One line")}],
                    onChange:v => { haptic("SELECTION"); setSetting("readMoreCollapseStyle", String(v)); }}))]);
    }
    function BetterPollsSettings() {
        useSettings("betterPolls"); useSettings("betterPollsFormat"); useSettings("betterPollsMinVotes"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const fmt = String(settings.betterPollsFormat || "full");
        const minV = Number(settings.betterPollsMinVotes || 1);
        const sample = fmt === "votes" ? "Poll: 42 votes" : fmt === "leader" ? "Poll lead: 64%" : "Poll: 42 votes (lead 64%)";
        return settingsBody(ui, [
            BettercordStatusCard({key:"bp-hero", title:tr("Summary preview"),
                body:sample, IconComponent:bcIcon(19818, "PuzzlePieceIcon"), accent:!!settings.betterPolls}),
            el(RN.View, {key:"bp-seg", style:{paddingHorizontal:16, paddingVertical:8, gap:8}},
                el(BettercordSegmented, {segKey:"bp-fmt", value:fmt, items:[{value:"full", label:tr("Total + %")}, {value:"votes", label:tr("Votes")}, {value:"leader", label:tr("Lead %")}],
                    onChange:v => { haptic("SELECTION"); setSetting("betterPollsFormat", String(v)); }}),
                el(BettercordSegmented, {segKey:"bp-min", value:minV, items:[{value:1, label:tr("1+ votes")}, {value:5, label:tr("5+ votes")}, {value:10, label:tr("10+ votes")}],
                    onChange:v => { haptic("SELECTION"); setSetting("betterPollsMinVotes", Number(v)); }}))]);
    }
    function BetterSessionsSettings() {
        useSettings("betterSessions"); useSettings("betterSessionsLabels"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const raw = String(settings.betterSessionsLabels || "").trim();
        const items = raw ? raw.split(",").map(s => s.trim()).filter(Boolean) : [];
        return settingsBody(ui, [
            BettercordStatusCard({key:"bs-hero", title:tr("Local device labels"),
                body:items.length ? tr("{n} saved label(s) stored only on this phone.", {n:items.length}) :
                    tr("Add friendly names so you can tell your phone, PC, and tablet apart. Labels never leave this device."),
                IconComponent:bcIcon(17045, "LaptopPhoneIcon"), accent:!!settings.betterSessions}),
            el(Group, {key:"bs-list", title:tr("Manage labels")},
                Row ? el(Row, {key:"bs-add", label:tr("Add current phone label"), subLabel:tr("Saves \"Primary phone\" locally"),
                    icon:rowIcon(17045, "LaptopPhoneIcon"),
                    onPress:() => { haptic("SELECTION"); if (items.indexOf("Primary phone") >= 0) { reviewToast(ui, tr("Label already saved"), bcIcon(5975, "CircleInformationIcon")); return; } setSetting("betterSessionsLabels", items.concat(["Primary phone"]).join(", ")); reviewToast(ui, tr("Saved local label"), bcIcon(7683, "CircleCheckIcon")); }}) : null,
                Row ? el(Row, {key:"bs-copy", label:tr("Copy saved labels"), subLabel:items.length ? items.join(", ") : tr("Nothing saved yet"),
                    icon:rowIcon(5971, "CopyIcon"),
                    onPress:() => { haptic("SELECTION"); try { if (RN.Clipboard && typeof RN.Clipboard.setString === "function") RN.Clipboard.setString(items.join(", ")); } catch (_) { void _; } reviewToast(ui, tr("Copied labels"), bcIcon(5971, "CopyIcon")); }}) : null,
                items.length && Row ? el(Row, {key:"bs-clr", label:tr("Clear all labels"), subLabel:tr("Removes all saved device names"),
                    icon:rowIcon(5978, "TrashIcon"),
                    onPress:() => { haptic("IMPACT_LIGHT"); setSetting("betterSessionsLabels", ""); reviewToast(ui, tr("Cleared device labels"), bcIcon(5978, "TrashIcon")); }}) : null)]);
    }
    function ScamLinkWarningsSettings() {
        useSettings("scamLinkWarnings"); useSettings("scamLinkLookalikes"); useSettings("scamLinkPunycode"); useSettings("scamLinkGift"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            BettercordStatusCard({key:"sl-hero", title:tr("Offline link scanner"),
                body:tr("Checks outgoing messages on your phone for phishing lookalikes before sending. Zero network calls."),
                IconComponent:bcIcon(10895, "ShieldIcon"), accent:!!settings.scamLinkWarnings}),
            el(Group, {key:"sl-opts", title:tr("Detection rules")},
                switchRow(Switch, "scamLinkLookalikes", "Lookalike domains", "Flags typos like dlscord, discrod, and stearncommunity.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "scamLinkPunycode", "Punycode domains", "Flags xn-- internationalized domains used in spoofing.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "scamLinkGift", "Fake Nitro / gift offers", "Flags nitro-gift and free-nitro phishing phrases.", rowIcon(10895, "ShieldIcon")))]);
    }
    function SendGuardsSettings() {
        useSettings("sendGuards"); useSettings("sendGuardsTokens"); useSettings("sendGuardsApiKeys"); useSettings("sendGuardsPrivateKeys"); useSettings("sendGuardsMode"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const mode = String(settings.sendGuardsMode || "warn");
        return settingsBody(ui, [
            BettercordStatusCard({key:"sg-hero", title:tr("Pre-send secret guard"),
                body:mode === "block" ? tr("Silently blocks sending messages that match enabled secret patterns.") :
                    tr("Pops up a confirmation alert before sending a possible secret or token."),
                IconComponent:bcIcon(10895, "ShieldIcon"), accent:!!settings.sendGuards}),
            el(Group, {key:"sg-opts", title:tr("Patterns to watch")},
                switchRow(Switch, "sendGuardsTokens", "Discord tokens", "Catches accidentally pasted account or bot tokens.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "sendGuardsApiKeys", "API keys & JWTs", "Catches sk-, ghp_, AIza, and JWT strings.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "sendGuardsPrivateKeys", "Private keys", "Catches PEM BEGIN PRIVATE KEY blocks.", rowIcon(10895, "ShieldIcon"))),
            el(RN.View, {key:"sg-mode", style:{paddingHorizontal:16, paddingVertical:8}},
                el(BettercordSegmented, {segKey:"sg-mode", value:mode, items:[{value:"warn", label:tr("Warn & ask")}, {value:"block", label:tr("Block send")}],
                    onChange:v => { haptic("SELECTION"); setSetting("sendGuardsMode", String(v)); }}))]);
    }
    function StripHiddenCharsSettings() {
        useSettings("stripHiddenChars"); useSettings("stripHiddenZeroWidth"); useSettings("stripHiddenBidi"); useSettings("stripHiddenEdits"); useSettings("stripHiddenToast"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            BettercordStatusCard({key:"sh-hero", title:tr("Hidden character cleaner"),
                body:tr("Scrubs invisible Unicode characters before your message leaves this phone."),
                IconComponent:bcIcon(10895, "ShieldIcon"), accent:!!settings.stripHiddenChars}),
            el(Group, {key:"sh-opts", title:tr("What to strip")},
                switchRow(Switch, "stripHiddenZeroWidth", "Zero-width spaces", "Removes invisible ZWSP/ZWNJ/BOM characters.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "stripHiddenBidi", "Direction overrides", "Removes hidden text-reversal control marks.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "stripHiddenEdits", "Also clean edits", "Runs the same cleaner when you edit a message.", rowIcon(10051, "PencilIcon")),
                switchRow(Switch, "stripHiddenToast", "Notify when cleaned", "Shows a brief toast with how many chars were removed.", rowIcon(5975, "CircleInformationIcon")))]);
    }
    function QuickEditLastSettings() {
        useSettings("quickEditLast"); useLanguage();
        const [, setTick] = React.useState(0);
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const ch = quickEditState.lastChannel;
        const rec = ch ? quickEditState.lastByChannel[ch] : null;
        return settingsBody(ui, [
            BettercordStatusCard({key:"qe-hero", title:rec ? tr("Cached message ready") : tr("No cached message yet"),
                body:rec ? rec.content.slice(0, 120) : tr("Send or view your latest message in a channel to cache it locally."),
                IconComponent:bcIcon(10051, "PencilIcon"), accent:!!settings.quickEditLast}),
            el(Group, {key:"qe-act", title:tr("Actions")},
                Row ? el(Row, {key:"qe-copy", label:tr("Copy last sent message"), subLabel:tr("Ready to paste into edit box"),
                    icon:rowIcon(5971, "CopyIcon"), onPress:() => quickEditLastRun(ui)}) : null,
                Row && rec ? el(Row, {key:"qe-clr", label:tr("Clear cached messages"), subLabel:tr("Empties local quick-edit cache"),
                    icon:rowIcon(5978, "TrashIcon"),
                    onPress:() => { haptic("IMPACT_LIGHT"); quickEditState.lastChannel = ""; quickEditState.lastByChannel = Object.create(null); setTick(n => n + 1); reviewToast(ui, tr("Cleared quick-edit cache"), bcIcon(5978, "TrashIcon")); }}) : null)]);
    }
    function AutoRetrySendSettings() {
        useSettings("autoRetrySend"); useSettings("autoRetryMax"); useSettings("autoRetryDelaySec"); useSettings("autoRetryNotify"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const maxR = Number(settings.autoRetryMax || 3);
        const delay = Number(settings.autoRetryDelaySec || 5);
        return settingsBody(ui, [
            BettercordStatusCard({key:"ar2-hero", title:tr("Auto-retry policy"),
                body:tr("Retries failed sends up to {n} times with a {d}s starting delay.", {n:maxR, d:delay}),
                IconComponent:bcIcon(13157, "ArrowsUpDownIcon"), accent:!!settings.autoRetrySend}),
            el(RN.View, {key:"ar2-seg", style:{paddingHorizontal:16, paddingVertical:8, gap:8}},
                el(BettercordSegmented, {segKey:"ar-max", value:maxR, items:[{value:1, label:tr("1 retry")}, {value:3, label:tr("3 retries")}, {value:5, label:tr("5 retries")}],
                    onChange:v => { haptic("SELECTION"); setSetting("autoRetryMax", Number(v)); }}),
                el(BettercordSegmented, {segKey:"ar-delay", value:delay, items:[{value:2, label:tr("2s delay")}, {value:5, label:tr("5s delay")}, {value:10, label:tr("10s delay")}],
                    onChange:v => { haptic("SELECTION"); setSetting("autoRetryDelaySec", Number(v)); }})),
            el(Group, {key:"ar2-opts", title:tr("Feedback")},
                switchRow(Switch, "autoRetryNotify", "Notify on retry", "Shows a brief toast when a queued message retries.", rowIcon(5975, "CircleInformationIcon")))]);
    }
    function ExifStripSettings() {
        useSettings("exifStrip"); useSettings("exifStripGps"); useSettings("exifStripCamera"); useSettings("exifStripMeta"); useSettings("exifStripToast"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            BettercordStatusCard({key:"ex-hero", title:tr("Photo privacy cleaner"),
                body:tr("Strips hidden metadata segments from JPEGs right on your phone before upload."),
                IconComponent:bcIcon(10895, "ShieldIcon"), accent:!!settings.exifStrip}),
            el(Group, {key:"ex-opts", title:tr("Metadata to remove")},
                switchRow(Switch, "exifStripGps", "GPS location", "Removes latitude, longitude, and altitude tags.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "exifStripCamera", "Camera & device info", "Removes phone model, lens, and software tags.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "exifStripMeta", "XMP / IPTC tags", "Removes editing history and embedded author tags.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "exifStripToast", "Show toast summary", "Reports how many bytes were stripped.", rowIcon(5975, "CircleInformationIcon")))]);
    }
    function AlwaysOnlineSettings() {
        useSettings("alwaysOnline"); useSettings("customIdle"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View;
        return settingsBody(ui, [
            BettercordStatusCard({key:"ao-hero", title:settings.alwaysOnline ? tr("Online lock active (Risk)") : tr("Always online is off"),
                body:tr("Overrides Discord's idle timeout so you stay Online automatically. Turns off cleanly whenever toggled off."),
                IconComponent:bcIcon(8104, "WarningIcon"), accent:false}),
            el(Group, {key:"ao-link", title:tr("Related setting")},
                switchRow(ui.TableSwitchRow, "customIdle", "Custom idle time", "Pairs cleanly when Always online is turned off.", rowIcon(15988, "UserClockIcon")))]);
    }
    function TypingSpooferSettings() {
        useSettings("typingSpoofer"); useSettings("typingSpooferMinutes"); useSettings("dynamicPill"); useLanguage();
        const [, setTick] = React.useState(0);
        const ui = reviewUI(); if (!React || !RN) return null;
        const mins = Number(settings.typingSpooferMinutes || 5);
        const items = [{value:1, label:tr("1m")}, {value:5, label:tr("5m")}, {value:15, label:tr("15m")}];
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const running = !!typingSpooferState.timer && typingSpooferState.stopAt > Date.now();
        const pill = dynamicPillSummary();
        return settingsBody(ui, [
            BettercordStatusCard({key:"ts-hero", title:running ? tr("Typing spoofer active") : settings.typingSpoofer ? tr("Typing spoofer ready (Risk)") : tr("Typing spoofer is off"),
                body:pill ? pill : tr("Mandatory auto-stop after {m}m so testing never runs indefinitely.", {m:mins}),
                IconComponent:bcIcon(8104, "WarningIcon"), accent:false}),
            el(RN.View, {key:"ts-seg", style:{paddingHorizontal:16, paddingVertical:8}},
                el(BettercordSegmented, {segKey:"ts-mins", value:mins, items, onChange:v => { haptic("SELECTION"); setSetting("typingSpooferMinutes", Number(v)); }})),
            el(Group, {key:"ts-ctrl", title:tr("Controls")},
                Row ? el(Row, {key:"ts-btn", label:running ? tr("Stop typing spoofer") : tr("Start in current channel"),
                    subLabel:running ? tr("Tap to stop immediately") : tr("Sends typing every 8s with auto-stop"),
                    icon:rowIcon(8104, "WarningIcon"),
                    onPress:() => { haptic("SELECTION"); if (running) { typingSpooferStop(); reviewToast(ui, tr("Stopped typing spoofer"), bcIcon(8104, "WarningIcon")); } else { typingSpooferStart(ui); } setTick(n => n + 1); }}) : null)]);
    }
    function AutoReactSettings() {
        useSettings("autoReact"); useSettings("autoReactEmoji"); useSettings("autoReactChannels"); useSettings("autoReactCooldownSec"); useSettings("autoReactSkipBots"); useLanguage();
        const ui = reviewUI(); if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Switch = ui.TableSwitchRow;
        const cur = typeof settings.autoReactEmoji === "string" && settings.autoReactEmoji ? settings.autoReactEmoji : "\u2764\ufe0f";
        const cd = Math.max(4, Number(settings.autoReactCooldownSec || 4));
        const allow = String(settings.autoReactChannels || "").trim();
        const chList = allow ? allow.split(",").map(s => s.trim()).filter(Boolean) : [];
        const items = [{value:"\u2764\ufe0f", label:"\u2764\ufe0f"}, {value:"\ud83d\udc4d", label:"\ud83d\udc4d"}, {value:"\ud83d\udd25", label:"\ud83d\udd25"}, {value:"\u2705", label:"\u2705"}];
        return settingsBody(ui, [
            BettercordStatusCard({key:"ar-hero", title:settings.autoReact ? tr("Auto-react enabled (Risk)") : tr("Auto-react is off"),
                body:tr("Single-emoji rule ({e}) \u00b7 {c}s minimum cooldown \u00b7 {s}", {e:cur, c:cd, s:chList.length ? chList.length + " channel(s)" : "all channels"}),
                IconComponent:bcIcon(8104, "WarningIcon"), accent:false}),
            el(RN.View, {key:"ar-seg", style:{paddingHorizontal:16, paddingVertical:8, gap:8}},
                el(BettercordSegmented, {segKey:"ar-emoji", value:cur, items, onChange:v => { haptic("SELECTION"); setSetting("autoReactEmoji", String(v)); }}),
                el(BettercordSegmented, {segKey:"ar-cd", value:cd, items:[{value:4, label:tr("4s")}, {value:6, label:tr("6s")}, {value:10, label:tr("10s")}],
                    onChange:v => { haptic("SELECTION"); setSetting("autoReactCooldownSec", Number(v)); }})),
            el(Group, {key:"ar-opts", title:tr("Safety & allowlist")},
                switchRow(Switch, "autoReactSkipBots", "Ignore bot messages", "Never auto-reacts to bots or webhooks.", rowIcon(10895, "ShieldIcon")),
                Row ? el(Row, {key:"ar-add", label:tr("Restrict to current channel"), subLabel:quickEditState.lastChannel ? tr("Add channel {c}", {c:quickEditState.lastChannel}) : tr("Open a text channel first"),
                    icon:rowIcon(10895, "ShieldIcon"),
                    onPress:() => { haptic("SELECTION"); const c = quickEditState.lastChannel; if (!c) { reviewToast(ui, tr("No recent channel cached yet"), bcIcon(8104, "WarningIcon")); return; } const next = chList.indexOf(c) >= 0 ? chList : chList.concat([c]); setSetting("autoReactChannels", next.join(", ")); reviewToast(ui, tr("Added channel to allowlist"), bcIcon(7683, "CircleCheckIcon")); }}) : null,
                chList.length && Row ? el(Row, {key:"ar-clr", label:tr("Clear channel allowlist"), subLabel:chList.join(", "),
                    icon:rowIcon(5978, "TrashIcon"),
                    onPress:() => { haptic("IMPACT_LIGHT"); setSetting("autoReactChannels", ""); reviewToast(ui, tr("Cleared allowlist"), bcIcon(5978, "TrashIcon")); }}) : null)]);
    }
    const ABOUT_DARK = {hero:{backgroundColor:"#2b2d31", borderRadius:16, padding:20, alignItems:"center", gap:6},
        logo:{width:64, height:64, borderRadius:32, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f2", marginBottom:6},
        chip:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10, paddingVertical:6, borderRadius:14, backgroundColor:"#4e50584d"},
        card:{backgroundColor:"#2b2d31", borderRadius:16, paddingHorizontal:16, paddingVertical:14, gap:10}};
    // About: who you're running, how much of it is on, whether it's healthy, and where to go next.
    function AboutSettings() {
        useSettings();
        useLanguage();
        React.useEffect(() => { diagLoadLast(); }, []);
        const ui = reviewUI();
        const s = useThemed("about", c => ({hero:cloneRecord(ABOUT_DARK.hero, {backgroundColor:c.CARD_BACKGROUND_DEFAULT}),
            logo:cloneRecord(ABOUT_DARK.logo, {backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}),
            chip:cloneRecord(ABOUT_DARK.chip, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            card:cloneRecord(ABOUT_DARK.card, {backgroundColor:c.CARD_BACKGROUND_DEFAULT})}), ABOUT_DARK);
        if (stackNavigation === undefined) stackNavigation = inspectedExport(1506, "useStackNavigation") || null;
        const nav = stackNavigation ? stackNavigation() : null;
        if (!React || !RN) return null;
        const Text = inspectedExport(5762, "Text"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const text = (value, variant, color, fallback) => Text ? el(Text, {variant, color}, value) : el(RN.Text, {style:fallback}, value);
        const keys = Object.keys(FEATURE_ICONS).filter(key => features[key]), on = keys.filter(key => settings[key]).length;
        const health = aboutHealth(), Sparkles = bcIcon(18032, "SparklesIcon");
        const linkRow = (key, label, sub, url, id, name) => Row ? el(Row, {key, label:tr(label), subLabel:tr(sub), icon:rowIcon(id, name), arrow:true, onPress:() => openLink(url)}) : null;
        const navRow = (key, label, sub, screen, id, name) => Row ? el(Row, {key, label:tr(label), subLabel:sub, icon:rowIcon(id, name), arrow:true,
            onPress:() => { try { if (nav && typeof nav.navigate === "function") nav.navigate(screen); } catch (e) { dlog("W", "nav", e); } }}) : null;
        const groups = [
            el(SafeModeBanner, {key:"safemode"}),
            el(ReloadBanner, {key:"reload"}),
            el(RN.View, {key:"hero", style:s.hero},
                el(RN.View, {style:{alignItems:"center", gap:6}, accessible:true},
                    popIn("logo", el(RN.View, {style:s.logo}, el(Sparkles, {size:"lg", color:"#ffffff"}))),
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8}},
                        text("Bettercord " + revision, "heading-lg/bold", "text-strong", {color:"#f2f3f5", fontSize:20, fontWeight:"700"}),
                        /-beta/i.test(revision) ? el(RN.View, {style:{paddingHorizontal:8, paddingVertical:2, borderRadius:8, backgroundColor:"#c59bff26"}},
                            el(RN.Text, {style:{color:"#c59bff", fontSize:12, fontWeight:"700"}}, "BETA")) : null),
                    text(tr("For Discord {version}", {version:DISCORD_VERSION}) + (settings.betaFeatures ? " \u00b7 Phoenix Bridge" : ""), "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:14})),
                el(RN.View, {style:{alignSelf:"stretch", gap:8, marginTop:12}},
                    text(keys.length ? tr("{on} of {total} turned on", {on, total:keys.length}) : tr("No features were patched in."), "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:15, fontWeight:"600"}),
                    keys.length ? el(BettercordProgress, {key:"bar", value:on / keys.length}) : null)),
            health === "online" ? null : el(RN.View, {key:"status", style:[s.card, {flexDirection:"row", alignItems:"center", gap:14}]},
                el(RN.View, {style:{width:12, height:12, borderRadius:6, backgroundColor:STATUS_HEX[health]}}),
                el(RN.View, {style:{flex:1, gap:2}},
                    text(tr(health === "idle" ? (status.storage === "waiting" || status.storage === "loading" ? "Loading your settings" : "Working, with a note below") : "Something went wrong"),
                        "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}),
                    text(aboutText(), "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:14}))),
            el(Group, {key:"tools", title:tr("Tools & Settings")},
                keys.length > 0 ? navRow("search-all", tr("Search all features ({n})", {n:keys.length}), tr("Filter by keyword, category, or modified toggles."), "BETTERCORD_PLUGINS", 7422, "MagnifyingGlassIcon") : null,
                navRow("lang", "Language", languageLabel(settings.language), "BETTERCORD_LANGUAGE", 9628, "LanguageIcon"),
                navRow("backup", "Backup and restore", backup.last ? backupAgo() : tr("Save your settings or bring them back."), "BETTERCORD_BACKUP", 13157, "ArrowsUpDownIcon"),
                Row ? el(Row, {key:"restart", label:tr("Restart Discord now"), subLabel:tr("Saves settings and cleanly reloads Bettercord."), icon:rowIcon(13157, "ArrowsUpDownIcon"), onPress:reopenDiscord}) : null),
            el(Group, {key:"links", title:tr("Links")},
                linkRow("changes", "What's new", "Changes in each release.", REPO + "/blob/main/CHANGELOG.md", 18032, "SparklesIcon"),
                linkRow("issues", "Report a problem", "Opens a new issue on GitHub.", REPO + "/issues/new/choose", 17971, "BugIcon"),
                linkRow("source", "Source code", "Bettercord on GitHub. Free and open source (GPL-3.0).", REPO, 12505, "LinkExternalSmallIcon"),
                linkRow("support", "Support Bettercord", "Voluntary tips on Ko-fi (0% fee) — everything stays free.", "https://ko-fi.com/kpatch", 9891, "StarIcon")),
            troubleshootingGroup(ui),
            reportSectionsGroup(ui),
            footnote("note", "Nothing is tracked, and everything works offline except the features that say they use a service.")];
        return settingsBody(ui, groups);
    }
    function languageLabel(code) {
        if (code === "auto") { const shown = UI_LANGUAGES.find(entry => entry[0] === uiLanguage()); return tr("Same as Discord ({language})", {language:shown ? shown[1] : "English"}); }
        const found = UI_LANGUAGES.find(entry => entry[0] === code);
        return found ? found[1] : code;
    }
    // Each language is listed in its own words, with its English name under it, so you can find yours in any language.
    function LanguageSettings() {
        useSettings("language");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const choices = [["auto", tr("Same as Discord"), tr("Follows Discord's Language setting.")]].concat(UI_LANGUAGES.map(([code, name, english]) => [code, name, english === name ? null : english]));
        const groups = [
            radioGroup(ui, "language", "Show Bettercord settings in", "language", true, choices, true),
            footnote("note", i18n.loading.has(uiLanguage()) ? "Loading the language…" : "Only Bettercord's own settings and messages change. Discord's language is set in Discord's Language settings."),
            footnote("mt", "Translations other than English are machine-translated; corrections are welcome on GitHub.")];
        return settingsBody(ui, groups);
    }
    // Backup and restore (#68): every Bettercord setting in one small JSON file, so patching again or a new phone doesn't
    // mean setting everything up again. Never includes the ReviewDB sign-in, saved accounts or kept deleted messages.
    const BACKUP_APP = "Bettercord", BACKUP_FORMAT = 1, BACKUP_MAX_BYTES = 1024 * 1024;
    function backupDate(ms) {
        const d = new Date(ms), pad = n => (n < 10 ? "0" : "") + n;
        return d.getFullYear() + "-" + pad(d.getMonth() + 1) + "-" + pad(d.getDate());
    }
    // "Last backup 3 days ago", from the plural forms every language already has.
    function backupAgo() {
        const diff = Math.max(0, Date.now() - backup.last), minute = 60000, hour = 60 * minute, day = 24 * hour;
        const time = diff < minute ? tr("just now") : tr("{time} ago", {time:diff < hour ? pl(Math.floor(diff / minute), "{n} minute", "{n} minutes") :
            diff < day ? pl(Math.floor(diff / hour), "{n} hour", "{n} hours") : pl(Math.floor(diff / day), "{n} day", "{n} days")});
        return tr("Last backup {time}", {time});
    }
    // What a backup holds right now, for the page's summary: features on, options changed, people watched, themes, icon packs.
    function backupContents() {
        const defaults = defaultSettings();
        const keys = Object.keys(FEATURE_ICONS).filter(key => features[key]);
        const changed = Object.keys(defaults).filter(key => key !== "language" && !owns(FEATURE_ICONS, key) && features[featureFor(key)] &&
            settings[key] !== defaults[key]).length;
        return {on:keys.filter(key => settings[key]).length, total:keys.length, changed, people:features.userNotif ? userNotif.ids.size : 0,
            themes:features.customThemes ? customThemes.list.length : 0, servers:features.serverEdit ? serverEdits.size : 0,
            iconPacks:features.iconPacks ? (iconPacks.active ? 1 : 0) + iconPacks.custom.length : 0,
            language:settings.language !== "auto", hidden:hiddenFeatureKeys().length};
    }
    function backupIsDefault() {
        const defaults = defaultSettings();
        return Object.keys(defaults).every(key => !features[featureFor(key)] && key !== "language" || settings[key] === defaults[key]);
    }
    function backupText() {
        const cleanSettings = Object.assign({}, settings);
        REDACTED_SETTING_KEYS.forEach(k => { delete cleanSettings[k]; });
        const out = {app:BACKUP_APP, format:BACKUP_FORMAT, version:revision, created:new Date().toISOString(), settings:cleanSettings};
        if (features.userNotif && userNotif.ids.size) out.people = Array.from(userNotif.ids);
        if (features.customThemes && customThemes.list.length) out.themes = {active:customThemes.active || "", list:customThemes.list.slice(0, THEMES_MAX)};
        if (features.iconPacks && (iconPacks.active || iconPacks.custom.length))
            out.iconPacks = {active:iconPacks.active || "", custom:iconPacks.custom.slice(0, ICONPACKS_MAX_CUSTOM)};
        // Pictures from this phone stay on it: a backup keeps the names and the icons that are links.
        if (features.serverEdit && serverEdits.size) { const servers = serverEditData(true); if (Object.keys(servers).length) out.servers = servers; }
        if (features.localEdit && localEdits.size) out.localEdits = localEditData();
        if (features.localBookmarks && localBookmarksMap.size) out.localBookmarks = localBookmarksData();
        return JSON.stringify(out, null, 1);
    }
    // A backup, or a plain bettercord-settings.json settings file, read back. Throws a message you can show when it isn't one.
    function backupParse(text) {
        if (typeof text !== "string" || !text.trim()) throw new Error(tr("That isn't a Bettercord backup."));
        if (text.length > BACKUP_MAX_BYTES) throw new Error(tr("That backup is too large."));
        let data;
        try { data = JSON.parse(text.trim()); } catch (_) { throw new Error(tr("That isn't a Bettercord backup.")); }
        if (!data || typeof data !== "object" || Array.isArray(data)) throw new Error(tr("That isn't a Bettercord backup."));
        const wrapped = (data.app === BACKUP_APP || data.app === "Bettercord") && data.settings && typeof data.settings === "object" && !Array.isArray(data.settings);
        if (wrapped && typeof data.format === "number" && data.format > BACKUP_FORMAT) throw new Error(tr("This backup is from a newer Bettercord. Update Bettercord to restore it."));
        const raw = migrateSettings(Object.assign({}, wrapped ? data.settings : data)), values = {}, defaults = defaultSettings();
        Object.keys(defaults).forEach(key => { const value = acceptedSetting(key, raw[key]); if (value !== undefined) values[key] = value; });
        if (!Object.keys(values).length) throw new Error(tr("That isn't a Bettercord backup."));
        const people = Array.isArray(wrapped ? data.people : data.userNotifIds) ? (wrapped ? data.people : data.userNotifIds)
            .filter(id => typeof id === "string" && /^\d{17,20}$/.test(id)).slice(0, USER_NOTIF_MAX_IDS) : null;
        let themes = null;
        if (wrapped && data.themes && Array.isArray(data.themes.list)) {
            const list = [];
            data.themes.list.slice(0, THEMES_MAX).forEach(item => {
                try {
                    const clean = sanitizeThemeSpec(item, item && typeof item.url === "string" ? item.url : item && typeof item.id === "string" ? item.id : "");
                    if (item && typeof item.id === "string" && item.id) clean.id = item.id;
                    if (!list.some(x => x.id === clean.id)) list.push(clean);
                } catch (_) { void _; }
            });
            themes = {list, active:typeof data.themes.active === "string" && list.some(t => t.id === data.themes.active) ? data.themes.active : ""};
        }
        let packs = null;
        if (wrapped && data.iconPacks && typeof data.iconPacks === "object" && !Array.isArray(data.iconPacks)) {
            const custom = [];
            if (Array.isArray(data.iconPacks.custom)) {
                data.iconPacks.custom.slice(0, ICONPACKS_MAX_CUSTOM).forEach(item => {
                    const clean = sanitizeCustomIconPack(item);
                    if (clean && !custom.some(x => x.id === clean.id)) custom.push(clean);
                });
            }
            const act = typeof data.iconPacks.active === "string" ? normalizeIconPackId(data.iconPacks.active) : "";
            packs = {custom, active:act};
        }
        const created = wrapped && typeof data.created === "string" ? Date.parse(data.created) : NaN;
        const servers = wrapped && data.servers ? serverEditClean(data.servers, true) : null;
        let edited = null;
        if (wrapped && data.localEdits && typeof data.localEdits === "object" && !Array.isArray(data.localEdits)) {
            edited = new Map();
            Object.keys(data.localEdits).slice(-LOCAL_EDIT_MAX).forEach(key => {
                const text = data.localEdits[key];
                if (/^\d{17,20}:\d{17,20}$/.test(key) && typeof text === "string" && text.length <= LOCAL_EDIT_TEXT) edited.set(key, text);
            });
        }
        let bookmarked = null;
        if (wrapped && Array.isArray(data.localBookmarks)) bookmarked = localBookmarksSanitize(data.localBookmarks);
        return {values, people, themes, iconPacks:packs, servers, localEdits:edited, localBookmarks:bookmarked, version:wrapped && typeof data.version === "string" ? data.version.slice(0, 24) : "", created:Number.isFinite(created) ? created : 0};
    }
    // Puts a backup in place: every setting it has, the rest back to how Bettercord starts. Switches go through setSetting,
    // so everything they start or stop (Quests, themes, kept messages) happens as if you'd flipped them yourself.
    function backupApply(parsed, reset) {
        const fontWas = fontInUse, emojiWas = emojiInUse, fontSourceWas = fontSourceInUse, emojiSourceWas = emojiSourceInUse, defaults = defaultSettings();
        backup.restoring = true;
        try {
            animateLayout();
            Object.keys(defaults).forEach(key => {
                if (key !== "language" && key !== "hiddenFeatures" && !features[featureFor(key)]) return;
                setSetting(key, owns(parsed.values, key) ? parsed.values[key] : defaults[key]);
            });
            // Reset turns Complete badges off on every account, not only the signed-in one.
            if (reset && features.badges) { badges.accounts.clear(); badges.legacyOn = false; save(); }
            if (features.userNotif && parsed.people) {
                userNotif.ids.clear(); parsed.people.forEach(id => userNotif.ids.add(id));
                userNotif.dirty = true; save(); userNotifSync(); notify("userNotif");
            }
            if (features.customThemes && parsed.themes) {
                customThemes.loaded = true; customThemes.list = parsed.themes.list; customThemes.active = parsed.themes.active; customThemes.error = "";
                customThemesPersist(); customThemesApply(); notify("customThemes");
            }
            if (features.serverEdit && parsed.servers) {
                // Pictures picked on this phone aren't in a backup, so a server keeps its own picture unless the backup gives it a link.
                const next = new Map();
                serverEdits.forEach((edit, id) => { if (serverEditFile(edit.icon) && !parsed.servers.has(id)) next.set(id, edit); });
                parsed.servers.forEach((edit, id) => { const old = serverEdits.get(id); next.set(id, old && serverEditFile(old.icon) && !edit.icon ? {name:edit.name, icon:old.icon} : edit); });
                serverEditLoad(next); serverEdit.dirty = true; serverEditChanged();
            }
            if (features.localEdit && parsed.localEdits) {
                const before = Array.from(localEdits.keys());
                localEdits.clear(); parsed.localEdits.forEach((text, key) => localEdits.set(key, text));
                save(); notify("localEdit");
                before.concat(Array.from(localEdits.keys())).forEach(key => { const at = key.indexOf(":"); localEditRedraw(key.slice(0, at), key.slice(at + 1)); });
            }
            if (features.localBookmarks && parsed.localBookmarks) {
                localBookmarksMap.clear();
                parsed.localBookmarks.forEach(item => localBookmarksMap.set(item.key, item));
                save(); notify("localBookmarks");
            }
            if (features.iconPacks && parsed.iconPacks) {
                iconPacks.loaded = true; iconPacks.custom = parsed.iconPacks.custom; iconPacks.active = parsed.iconPacks.active; iconPacks.error = "";
                iconPacksPersist(); iconPacksApply(); notify("iconPacks");
            }
        } finally { backup.restoring = false; }
        notify("*");
        reviewToast(reviewUI(), reset ? "Settings reset to defaults" : "Settings restored", bcIcon(7683, "CircleCheckIcon"));
        // One question to reopen, only when the font or emojis actually changed.
        if (features.systemFont && (settings.systemFont !== fontWas || settings.systemFont && settings.systemFontSource !== fontSourceWas)) later(() => askRestart("font"), 0);
        else if (features.systemEmoji && (settings.systemEmoji !== emojiWas || settings.systemEmoji && settings.systemEmojiSource !== emojiSourceWas)) later(() => askRestart("emoji"), 0);
    }
    function backupConfirm(text) {
        let parsed;
        try { parsed = backupParse(text); }
        catch (error) { showProblem("Couldn't restore", String(error && error.message || error)); return; }
        const on = Object.keys(FEATURE_ICONS).filter(key => features[key] && parsed.values[key] === true).length;
        const from = parsed.created ? (parsed.version ? tr("Made with Bettercord {version} on {date}.", {version:parsed.version, date:backupDate(parsed.created)}) :
            tr("Made on {date}.", {date:backupDate(parsed.created)})) + " " : "";
        confirmAction("Restore this backup?", from + pl(on, "{n} feature will be on.", "{n} features will be on.") + " " + tr("Your current Bettercord settings will be replaced."),
            "Restore", () => backupApply(parsed));
    }
    // A short alert that something didn't work, with the reason.
    function showProblem(title, body) {
        dlog("W", "shown", "alert \"" + title + "\"" + (body ? ": " + dlogText(body).slice(0, 300) : ""));
        const ui = reviewUI();
        if (ui.alerts && typeof ui.alerts.show === "function") try { ui.alerts.show({title:tr(title), body, confirmText:tr("OK")}); return; } catch (_) { void _; }
        try { RN.Alert.alert(tr(title), body); } catch (_) { void _; }
    }
    function backupBusy(kind) { backup.busy = kind; notify("*"); }
    function backupSaved() {
        backup.last = Date.now(); save(); backupBusy("");
    }
    const pickerCancelled = error => {
        const codes = inspectedExport(11025, "errorCodes"), is = inspectedExport(11025, "isErrorWithCode");
        try { if (codes && typeof is === "function" && is(error) && error.code === codes.OPERATION_CANCELED) return true; } catch (_) { void _; }
        return /cancel/i.test(String(error && (error.code || error.message) || ""));
    };
    function cacheDir() {
        let constants = null;
        try { constants = files && (typeof files.getConstants === "function" ? files.getConstants() : files); } catch (_) { void _; }
        const dir = constants && constants.CacheDirPath;
        return typeof dir === "string" ? dir.replace(/\/$/, "") : null;
    }
    // Save to a file: written to Discord's cache first, then Android's own "Save to" screen (Discord's document picker
    // 11600, saveDocuments) copies it wherever you choose: Downloads, Drive, a USB stick.
    function backupToFile() {
        const saveDocuments = inspectedExport(11025, "saveDocuments"), dir = cacheDir();
        if (!files || typeof saveDocuments !== "function" || !dir) { backupToClipboard(); return; }
        const name = "bettercord-backup-" + backupDate(Date.now()) + ".json";
        backupBusy("save");
        Promise.resolve().then(() => files.writeFile("cache", name, backupText(), "utf8"))
            .then(() => saveDocuments({sourceUris:["file://" + dir + "/" + name], fileName:name, mimeType:"application/json"}))
            .then(result => {
                const first = Array.isArray(result) ? result[0] : result;
                if (first && first.error) throw new Error(String(first.error));
                backupSaved();
                reviewToast(reviewUI(), "Backup saved", bcIcon(7683, "CircleCheckIcon"));
            }).catch(error => {
                backupBusy("");
                if (!pickerCancelled(error)) showProblem("Couldn't save the backup", tr("Try Copy to clipboard instead."));
            });
    }
    function backupToClipboard() {
        const clip = reviewUI().clipboard || RN && RN.Clipboard;
        try { clip.setString(backupText()); } catch (_) { showProblem("Couldn't save the backup", tr("Try again in a moment.")); return; }
        backupSaved();
        reviewToast(reviewUI(), "Backup copied", bcIcon(5971, "CopyIcon"));
    }
    // Restore from a file: Android's file picker, then a local copy Discord can read (keepLocalCopy), then the backup.
    function backupFromFile() {
        const pick = inspectedExport(11025, "pick"), keep = inspectedExport(11025, "keepLocalCopy"), types = inspectedExport(11025, "types");
        if (!files || typeof pick !== "function" || typeof keep !== "function") { backupFromClipboard(); return; }
        backupBusy("restore");
        Promise.resolve().then(() => pick({type:[types && types.allFiles || "*/*"], allowMultiSelection:false, mode:"import"})).then(picked => {
            const file = Array.isArray(picked) ? picked[0] : picked;
            if (!file || typeof file.uri !== "string") throw new Error("cancel");
            if (typeof file.size === "number" && file.size > BACKUP_MAX_BYTES) throw new Error(tr("That backup is too large."));
            return Promise.resolve(keep({files:[{uri:file.uri, fileName:"bettercord-restore.json"}], destination:"cachesDirectory"})).then(copies => {
                const copy = Array.isArray(copies) ? copies[0] : copies;
                if (!copy || copy.status !== "success" || typeof copy.localUri !== "string") throw new Error(tr("That file couldn't be opened."));
                return files.readFile(decodeURIComponent(copy.localUri.replace(/^file:\/\//, "")), "utf8");
            });
        }).then(text => { backupBusy(""); backupConfirm(text); }).catch(error => {
            backupBusy("");
            if (!pickerCancelled(error)) showProblem("Couldn't restore", String(error && error.message && !/^[A-Z_]+$/.test(error.message) ? error.message : tr("That file couldn't be opened.")));
        });
    }
    function backupFromClipboard() {
        const clip = reviewUI().clipboard || RN && RN.Clipboard;
        if (!clip || typeof clip.getString !== "function") return;
        Promise.resolve().then(() => clip.getString()).then(text => {
            if (typeof text !== "string" || !text.trim()) showProblem("Couldn't restore", tr("Your clipboard is empty. Copy a Bettercord backup first."));
            else backupConfirm(text);
        }).catch(() => showProblem("Couldn't restore", tr("Your clipboard is empty. Copy a Bettercord backup first.")));
    }
    function backupReset() {
        confirmAction("Reset to defaults?", "Every feature turns off and every option goes back to how Bettercord starts. Your themes, people and server edits stay.", "Reset",
            () => backupApply({values:cloneRecord(defaultSettings(), {language:settings.language, hiddenFeatures:settings.hiddenFeatures}), people:null, themes:null}, true));
    }
    const BACKUP_DARK = {chip:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10, paddingVertical:6, borderRadius:14, backgroundColor:"#4e50584d"}};
    // Backup and restore: what a backup holds right now, two ways to save it, two ways to bring one back.
    function BackupSettings() {
        useSettings(); useLanguage();
        const ui = reviewUI();
        const s = useThemed("backup", c => ({chip:cloneRecord(BACKUP_DARK.chip, {backgroundColor:c.BACKGROUND_MOD_SUBTLE})}), BACKUP_DARK);
        if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Text = inspectedExport(5762, "Text");
        const what = backupContents(), busy = backup.busy, canFile = !!inspectedExport(11025, "saveDocuments") && !!cacheDir();
        const chip = (key, id, name, label) => el(RN.View, {key, style:s.chip, accessible:true, accessibilityLabel:label},
            el(bcIcon(id, name), {size:"xs"}), Text ? el(Text, {variant:"text-xs/semibold", color:"text-strong"}, label) : el(RN.Text, {style:{color:"#dbdee1", fontSize:12}}, label));
        const chips = [chip("features", 19818, "PuzzlePieceIcon", tr("{on} of {total} turned on", {on:what.on, total:what.total})),
            what.changed ? chip("options", 10750, "SettingsIcon", pl(what.changed, "{n} option changed", "{n} options changed")) : null,
            what.people ? chip("people", 5956, "FriendsIcon", pl(what.people, "{n} person watched", "{n} people watched")) : null,
            what.themes ? chip("themes", 17540, "EyeDropperIcon", pl(what.themes, "{n} theme", "{n} themes")) : null,
            what.servers ? chip("servers", 10051, "PencilIcon", pl(what.servers, "{n} server edited", "{n} servers edited")) : null,
            what.iconPacks ? chip("iconPacks", 12325, "ImageSparkleIcon", pl(what.iconPacks, "{n} icon pack", "{n} icon packs")) : null,
            what.hidden ? chip("hidden", 6984, "EyeSlashIcon", pl(what.hidden, "{n} feature hidden", "{n} features hidden")) : null,
            what.language ? chip("language", 9628, "LanguageIcon", languageLabel(settings.language)) : null];
        const backupRow = (key, label, sub, id, name, onPress, disabled) => Row ? el(Row, {key, label:tr(label), subLabel:tr(sub), icon:rowIcon(id, name), arrow:true,
            onPress, disabled:!!busy || !!disabled}) : null;
        const groups = [
            statusCard("status", backup.last ? "Everything below goes into a backup." : "Save one now, so patching again or a new phone takes one tap to set up.",
                {title:backup.last ? backupAgo() : tr("No backup yet"), IconComponent:bcIcon(13157, "ArrowsUpDownIcon"),
                 footer:el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:8, marginTop:10}}, chips)}),
            el(Group, {key:"save", title:tr("Back up")},
                canFile ? backupRow("file", busy === "save" ? "Saving…" : "Save to a file", "Choose where to keep it, like Downloads or Drive.", 5973, "DownloadIcon", backupToFile) : null,
                backupRow("copy", "Copy to clipboard", "Paste it into a note or a message to yourself.", 5971, "CopyIcon", backupToClipboard)),
            el(Group, {key:"restore", title:tr("Restore")},
                canFile ? backupRow("open", busy === "restore" ? "Opening…" : "Restore from a file", "Pick a Bettercord backup you saved before.", 10140, "UploadIcon", backupFromFile) : null,
                backupRow("paste", "Paste from clipboard", "Restore a backup you copied.", 6652, "ClipboardListIcon", backupFromClipboard)),
            backupIsDefault() ? null : el(Group, {key:"manage", title:tr("Manage")},
                actionRow(ui, "reset", "Reset to defaults", "Turns every feature off and puts every option back.", backupReset, !!busy, true)),
            footnote("note", "Restoring replaces your Bettercord settings. Your ReviewDB sign-in, saved accounts and kept deleted messages are never included.")];
        return settingsBody(ui, groups);
    }
    function hasExtensionsFeatures() {
        return !!(features.customThemes || features.amoledPreset || features.customWallpaper || features.materialYou || features.nitroThemes || features.iconPacks ||
            features.appIcons || features.inAppBranding || features.systemFont || features.systemEmoji || features.smoothAnimations || features.reduceAnimations ||
            features.hideUpsells || features.hideCosmetics || features.cleanComposer || features.hideAnything);
    }
    function inAppBrandLabel() {
        if (features.inAppBranding && enabled("inAppBranding")) {
            const custom = (settings.inAppBrandingName || "").trim();
            if (custom) return custom;
        }
        return "Bettercord";
    }
    function settingsSections(orig, self, args) {
        const config = args[0];
        if (!status.menu || !config || !Array.isArray(config.sections)) return orig.apply(self, args);
        const index = config.sections.findIndex(s => s && Array.isArray(s.settings) && s.settings.includes("ACCOUNT"));
        if (index < 0 || config.sections.some(s => s && Array.isArray(s.settings) && s.settings.includes("BETTERCORD_HUB"))) return orig.apply(self, args);
        const sections = config.sections.slice();
        const entries = ["BETTERCORD_HUB"];
        if (Object.keys(FEATURE_ICONS).some(k => features[k])) entries.push("BETTERCORD_PLUGINS");
        if (hasExtensionsFeatures()) entries.push("BETTERCORD_EXTENSIONS");
        if (features.performanceBoost) entries.push("BETTERCORD_PERFORMANCE");
        entries.push("BETTERCORD_GENERAL");
        const brandEntry = { settings: entries };
        Object.defineProperty(brandEntry, "label", { enumerable: true, configurable: true, get: inAppBrandLabel });
        sections.splice(index + 1, 0, brandEntry);
        const next = Array.from(args); next[0] = cloneRecord(config, { sections });
        return orig.apply(self, next);
    }

