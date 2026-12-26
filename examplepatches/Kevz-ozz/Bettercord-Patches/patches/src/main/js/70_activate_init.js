    function activatePlugins(id, exports) {
        switch (id) {
            case 2196:
                if (exports && exports.default && !localeStore) {
                    localeStore = exports.default;
                    // Following Discord's language: switching it there switches Bettercord too.
                    try { if (typeof localeStore.addChangeListener === "function") localeStore.addChangeListener(() => {
                        if (settings.language === "auto" && uiLanguage() !== i18n.shownIn) { loadLanguage(uiLanguage()); languageChanged(); }
                        if (enabled("translate") && settings.translateTarget === "discord") translateChanged();
                    }); } catch (_) { void _; }
                }
                return exports;
            case 81:
                if (!features.iconPacks) return exports;
                if (exports && typeof exports.default === "function") iconPacks.resolveOriginal = exports.default;
                return hookExport(exports, "default", resolveAssetSourceHook);
            case 84: return features.iconPacks ? hookAssetRegistryModule(exports) : exports;
            case 328: return features.iconPacks ? hookImageModule(exports) : exports;
            case 5957: return features.iconPacks ? hookExport(exports, "BaseIconImage", baseIconImageHook) : exports;
            case 10100: return features.appIcons ? hookAppIconConstants(exports) : exports;
            case 20338: return features.appIcons ? hookAppIconPremiumManager(exports) : exports;
            case 17727: case 17728: case 19948: return features.appIcons ? hookComponent(exports, appIconsScreen) : exports;
            case 5268: return features.nitroThemes ? hookThemeBackgroundStore(exports) : exports;
            case 5273: return features.nitroThemes ? hookHexagonCampaignTheme(exports) : exports;
            case 16009: return features.nitroThemes ? hookExport(exports, "isNitroGatedMobileTheme", nitroThemeGatedFalse) : exports;
            case 5073: {
                const creators = (features.nitroThemes || features.accountSwitcher) && exports && exports.PreloadedUserSettingsActionCreators;
                if (creators && typeof creators.updateAsync === "function") hookExport(creators, "updateAsync", nitroThemeUpdateAsync);
                return exports;
            }
            case 17451: return features.nitroThemes ? hookComponent(exports, nitroThemePicker) : exports;
            case 577: return features.customThemes || features.amoledPreset || features.materialYou || features.customWallpaper ? hookSemanticColorsModule(exports) : exports;
            case 579: return features.customThemes || features.amoledPreset || features.materialYou || features.customWallpaper ? hookRawColorsModule(exports) : exports;
            case 578: return features.customThemes || features.amoledPreset || features.materialYou || features.customWallpaper ? hookExperimentColorsModule(exports) : exports;
            case 14588: return (features.customThemes || features.amoledPreset || features.materialYou || features.iconPacks || features.customWallpaper) ? hookComponent(exports, rootThemeContextProvider, "RootThemeContextProvider") : exports;
            case 1193: if ((features.customThemes || features.amoledPreset || features.materialYou || features.iconPacks || features.customWallpaper) && exports && exports.default) customThemes.themeStore = exports.default; return exports;
            case 5261: return (features.customThemes || features.amoledPreset || features.materialYou || features.iconPacks || features.customWallpaper) ? hookCreateThemedContext(exports) : exports;
            case 5262: return (features.customThemes || features.amoledPreset || features.materialYou || features.iconPacks || features.customWallpaper) ? hookComponent(exports, nestedThemeContextProvider, "ThemeContextProvider") : exports;
            case 5665: return (features.customThemes || features.amoledPreset || features.materialYou) ? hookUseTokenSwatchGuard(exports) : exports;
            case 11710: {
                // ChatViewWrapper {channelId, stickyHeader, children}: the theme background behind chat, and the translate bar (#82)
                // in the sticky header slot above the messages, where Discord shows its own New messages bar.
                const ops = [];
                if (features.translate) ops.push(translateBarHeader);
                if (features.bulkDelete) ops.push(bulkDeleteChatFooter);
                if (features.customThemes || features.customWallpaper) ops.push(chatViewWrapperThemeBackground);
                return ops.length ? hookComponent(exports, composeMethodPipeline("ChatViewWrapper", ops)) : exports;
            }
            case 13429: return features.accountSwitcher ? hookMultiAccountStore(exports) : exports;
            case 13428: return features.accountSwitcher ? hookPushNotificationActions(exports) : exports;
            case 13433: return features.accountSwitcher ? hookMultiAccountActions(exports) : exports;
            case 7323: return features.accountSwitcher ? hookComponent(exports, addAccountLogin) : exports;
            case 18764: return features.accountSwitcher ? hookComponent(exports, manageAccountsModalWithRegister) : exports;
            case 18244: return features.accountSwitcher ? hookRegisterForMultiAccount(exports) : exports;
            case 5914: return features.accountSwitcher ? hookTrackedHttpForSignUp(exports) : exports;
            case 13431: return features.accountSwitcher ? hookIsStaffForMultiAccount(exports) : exports;
            case 5186:
                if (features.hideBlocked && exports && exports.default) hideBlocked.relationships = exports.default;
                if (features.userNotif && exports && exports.default) { userNotif.relationships = exports.default; userNotifSeedStatuses(); }
                return exports;
            case 1405: return features.experiments ? hookStaffEnv(exports) : exports;
            case 8439: if (features.hideBlocked && exports && exports.default) hideBlocked.references = exports.default; return exports;
            case 12011:
            case 19905:
                return features.hideBlocked ? hookExport(exports, "default", (orig, self, args) => {
                    if (enabled("hideBlocked") && (settings.hideBlockedBlocked || settings.hideBlockedIgnored)) { patchHit("hideBlocked"); return null; }
                    return orig.apply(self, args);
                }) : exports;
            case 12974: return (features.hideBlocked || features.hideSystemMessages || features.messageTimestamps || features.hideCosmetics || features.bypassGates || features.revealMaskedLinks || features.keywordAlerts || features.disableStickerAutopreview || features.performanceBoost || features.showMeYourName || features.pastelize || features.staffTag || features.timeoutDuration || features.wordFilter || features.cleanUsernames || features.localNicknames || features.userTimezones) && exports && typeof exports.default === "function" ? hookExport(exports, "default", hideBlockedChannelStream) : exports;
            case 5115:
                if (features.serverEdit && exports && exports.default) exports = serverEditHookStore(exports);
                if (features.userNotif && exports && exports.default) { userNotif.guilds = exports.default; userNotifSubscribeGuilds(); }
                return exports;
            case 1416:
                if (features.serverEdit) exports = serverEditHookAvatars(exports);
                if (features.fullImages) exports = hookFullAvatars(exports);
                return exports;
            case 11077: if ((features.quests || features.badges || features.userNotif || features.removedAlerts) && exports && exports.default) { bgKeepAlive.fg = exports.default; backgroundSync(); } return exports;
            case 15583:
                if (features.platformSpoof) exports = platformSpoofHook(exports);
                return (features.quests || features.badges || features.userNotif || features.removedAlerts) ? hookGatewaySocket(exports) : exports;
            case 1351: return features.platformSpoof ? platformSpoofSuperHook(exports) : exports;
            case 21039: return features.platformSpoof ? platformSpoofApiCfgHook(exports) : exports;
            case 15616: return (features.quests || features.badges || features.userNotif || features.removedAlerts) ? hookPauseGateway(exports) : exports;
            case 7802: if (features.dndBanners && exports && exports.default) dndBanners.presence = exports.default; return features.badges ? hookSelfPresenceStore(exports) : exports;
            case 11162: return (features.cloneExpressions || features.saveExpressions) ? hookComponent(exports, cloneEmojiSheet) : exports;
            case 11244: return (features.cloneExpressions || features.saveExpressions) ? hookComponent(exports, cloneStickerSheet) : exports;
            case 10929:
                if (features.forceMobileNotifications) exports = hookExport(exports, "shouldNotify", (orig, self, args) => {
                    if (enabled("forceMobileNotifications") && forceNotifyShouldFireThisDevice() && forceNotifyMessageEligible(args && args[0], args && args[1])) return true;
                    return (features.dndBanners || features.quietHours) ? dndShouldNotify(orig, self, args) : orig.apply(self, args);
                });
                else if (features.dndBanners || features.quietHours) exports = hookExport(exports, "shouldNotify", dndShouldNotify);
                return exports;
            case 502: if (features.forceMobileNotifications && exports && exports.default) forceNotifyState.authStore = exports.default; return exports;
            case 16850: if (features.forceMobileNotifications && exports && exports.default) forceNotifyState.authSessionsStore = exports.default; return exports;
            case 17048: if (features.forceMobileNotifications) forceNotifyState.authActions = exports; return exports;
            case 10948: return (features.dndBanners || features.quietHours) ? hookExport(exports, "playInAppMessageSound", dndBannerSound) : exports;
            case 5418: return features.landscapeFull ? hookExport(hookExport(exports, "default", landscapeChatLayoutHook), "getChatLayout", landscapeChatLayout) : exports;
            case 8907: if (features.badges && exports && exports.default) badgesAttachStore(exports.default); return exports;
            case 12091: {
                const ops = [];
                if (features.translate) ops.push(translateSheet);
                if (features.noDelete) ops.push(noDeleteSheet);
                if (features.localEdit) ops.push(localEditSheet);
                if (features.localBookmarks) ops.push(localBookmarksSheet);
                if (features.partialCopy) ops.push(partialCopySheet);
                if (features.textTransforms) ops.push(textTransformsSheet);
                if (features.whoReacted) ops.push(whoReactedSheet);
                if (features.copyEmbeds) ops.push(copyEmbedsSheet);
                if (features.quoteForward) ops.push(quoteForwardSheet);
                if (features.reverseImageSearch) ops.push(reverseImageMessageSheet);
                if (features.localNicknames) ops.push(localNicknamesMsgSheet);
                if (features.userTimezones) ops.push(userTimezonesMsgSheet);
                if (features.messageReminders) ops.push(messageRemindersMsgSheet);
                if (features.alwaysDeveloperMode) ops.push(devModeMessageSheet);
                if (features.noteIndicators) ops.push(noteIndicatorsSheet);
                if (features.shareAsQuote) ops.push(shareAsQuoteSheet);
                if (features.copyCodeBlocks) ops.push(copyCodeBlocksSheet);
                if (features.messageLinkPreview) ops.push(messageLinkPreviewSheet);
                if (features.quickReplies) ops.push(quickRepliesSheet);
                if (features.invitePreview) ops.push(invitePreviewSheet);
                if (features.linkShortener) ops.push(linkShortenerSheet);
                if (features.imageEditor) ops.push(imageEditorSheet);
                if (features.aiReply) ops.push(aiReplyMsgSheet);
                if (features.viewRaw) ops.push(viewRawMessageSheet);
                if (features.bulkDelete) ops.push(bulkDeleteSheet);
                if (features.betterMessageMenu) ops.push(betterMessageMenuSheet);
                return ops.length ? hookComponent(exports, composeAfterHooks(ops)) : exports;
            }
            case 9984: return features.splitMessages ? maxLengthModule(exports) : exports;
            case 18783: return (features.youBarSettings || features.accountSwitcher || features.betterSettingsNav || features.questRewardsBadge) ? hookComponent(exports, youBarButtons) : exports;
            // MurmurHashV3 is CommonJS (module.exports=function), not an ES default export.
            case 1253: if (features.pastelize) pastelHash = typeof exports === "function" ? exports : exports.default; return exports;
            case 5156: if (features.pastelize || features.roleMembers) guildMembers = exports.default; if (features.timeoutDuration && exports && exports.default) timeoutTag.members = exports.default; return exports;
            case 8416:
                if ((features.pastelize || features.noDelete || features.translate || features.messageHighlight || features.bulkDelete || features.staffTag || features.timeoutDuration || features.voiceDownload || features.localEdit || features.messageTimestamps || features.hideCosmetics || features.cleanUsernames || features.bypassGates || features.revealMaskedLinks || features.keywordAlerts || features.showMeYourName || features.localNicknames || features.userTimezones || features.noteIndicators || features.readMoreCollapse || features.betterPolls || features.quickEditLast) && exports.default && exports.default.prototype)
                    hookExport(exports.default.prototype, "generate", messageRow);
                return exports;
            case 5623: if (features.platformIndicators || features.userNotif || features.spotifyShare) { presenceStore = exports.default; if (features.userNotif) userNotifSeedStatuses(); } return exports;
            case 5444: if (features.platformIndicators) sessionsStore = exports.default; return exports;
            case 14837:
                if (features.showPronouns) exports = hookComponent(exports, (orig, self, args) => { if (enabled("showPronouns")) patchHit("showPronouns"); return orig.apply(self, args); });
                if (features.cleanUsernames) exports = hookComponent(exports, cleanUsernamesPrimaryInfo);
                if (!features.platformIndicators) return exports;
                displayNameType = exports.DisplayName;
                exports = hookExport(exports, "DisplayName", platformName);
                return hookComponent(exports, (orig, self, args) => wrapProfileTree(orig.apply(self, args), displayNameType, platformName, platformWrappers));
            case 14748: return features.platformIndicators ? hookComponent(exports, platformHeader) : exports;
            case 18338: return features.platformIndicators ? hookComponent(exports, platformDmRow) : exports;
            // User list rows (UserRow, default export) and voice panel rows (FormComponents' named MemberRowItem).
            case 10624: return features.platformIndicators ? hookComponent(exports, platformPlacementHook("piUserList")) : exports;
            case 9316: return features.platformIndicators ? hookComponent(exports, platformPlacementHook("piUserList"), "MemberRowItem") : exports;
            // Profile "in voice" users (UserProfileActivityVoiceChannelUsers): private UserRow rows.
            case 15844:
                return features.platformIndicators ? hookComponent(exports, (orig, self, args) => {
                    const tree = orig.apply(self, args);
                    if (!enabled("platformIndicators") || !settings.piUserList || !React || !tree) return tree;
                    return cloneTree(tree, (node, p) => {
                        if (typeof p.renderItem !== "function" || platformWrappedFns.has(p.renderItem)) return p;
                        const render = p.renderItem;
                        // Same wrapper for the same renderItem, so the list doesn't redraw every row.
                        let renderItem = platformRenderers.get(render);
                        if (!renderItem) {
                            renderItem = function () { return platformRow(render.apply(this, arguments)); };
                            platformRenderers.set(render, renderItem);
                            platformWrappedFns.add(renderItem);
                        }
                        return cloneRecord(p, {renderItem});
                    }, 0);
                }) : exports;
            // Plain status dot on avatars: avatar Status (design/void/Status,
            // 15185) draws a phone badge when isMobileOnline; show the plain dot instead.
            case 16132: {
                if (!features.platformIndicators) return exports;
                const plain = (orig, self, args) => {
                    const props = args[0];
                    if (!enabled("platformIndicators") || !settings.piHideMobile || !props || !props.isMobileOnline) return orig.apply(self, args);
                    const next = Array.from(args); next[0] = cloneRecord(props, {isMobileOnline:false}); return orig.apply(self, next);
                };
                plain.call1 = (orig, self, props) => !enabled("platformIndicators") || !settings.piHideMobile || !props || !props.isMobileOnline ?
                    orig.call(self, props) : orig.call(self, cloneRecord(props, {isMobileOnline:false}));
                return hookExport(hookExport(exports, "default", plain), "StatusWithTyping", plain);
            }
            case 16141: {
                if (!features.platformIndicators) return exports;
                const plainAvatar = (orig, self, args) => {
                    const props = args[0];
                    if (!enabled("platformIndicators") || !settings.piHideMobile || !props || !props.isMobileOnline) return orig.apply(self, args);
                    const next = Array.from(args); next[0] = cloneRecord(props, {isMobileOnline:false}); return orig.apply(self, next);
                };
                plainAvatar.call1 = (orig, self, props) => !enabled("platformIndicators") || !settings.piHideMobile || !props || !props.isMobileOnline ?
                    orig.call(self, props) : orig.call(self, cloneRecord(props, {isMobileOnline:false}));
                return exports && typeof exports.default === "function" ? hookExport(exports, "default", plainAvatar) : exports;
            }
            case 7704:
                if (!features.cleanLinks || !exports || !exports.Clipboard) return exports;
                return replaceValue(exports, "Clipboard", hookExport(exports.Clipboard, "setString", cleanLinksCopyHook));
            case 5946: case 5947:
                return features.cleanLinks ? hookExport(exports, "default", cleanLinksOpenUrl) : exports;
            case 5982:
                if (features.externalBrowser) {
                    exports = hookExport(exports, "browserManagerOpenUrl", externalBrowserOpenUrl);
                    exports = hookExport(exports, "useBrowserManagerSupportsInAppBrowser", externalBrowserSupportsInApp);
                }
                if (features.openSpotifyInApp) exports = hookExport(exports, "browserManagerOpenUrl", openSpotifyHandleClick);
                return exports;
            case 7980:
                return features.openSpotifyInApp ? hookExport(exports, "handleClick", openSpotifyHandleClick) : exports;
            case 12257:
                return features.openSpotifyInApp ? hookExport(exports, "openUrl", openSpotifyHandleClick) : exports;
            case 14714:
                return features.callTimer ? hookComponent(exports, callTimerOngoingHook) : exports;
            case 18820:
                if (!features.voiceChannelStatus) return exports;
                exports = hookExport(exports, "canSetVoiceChannelStatus", voiceStatusCanHook);
                return hookExport(exports, "_canSetVoiceChannelStatus", voiceStatusCanHook);
            case 10:
                if (!features.startupTimings || !exports || !exports.default) return exports;
                return replaceValue(exports, "default", hookExport(hookExport(exports.default, "mark", startupMarkHook), "markAndLog", startupMarkHook));
            case 14741: return features.callConfirm ? hookExport(exports, "confirmStartCall", callConfirmHook) : exports;
            case 5932:
                if (!features.bypassGates) return exports;
                exports = hookExport(exports, "currentUserCanSeeNSFW", bypassNsfwTrue);
                exports = hookExport(exports, "userCannotSeeNSFWContent", bypassNsfwFalse);
                exports = hookExport(exports, "isNSFWActivityVisible", bypassNsfwTrue);
                return exports;
            case 5933:
                if (!features.bypassGates) return exports;
                exports = hookExport(exports, "shouldShowSpoilerGateForChannelId", bypassSpoilerFalse);
                exports = hookExport(exports, "useShouldShowSpoilerGateForChannelId", bypassSpoilerFalse);
                exports = hookExport(exports, "isChannelSpoilerGated", bypassSpoilerFalse);
                exports = hookExport(exports, "useIsChannelSpoilerGated", bypassSpoilerFalse);
                return exports;
            case 7732: return features.bypassGates ? hookExport(exports, "useNSFWAllowed", bypassNsfwTrue) : exports;
            case 8667:
                if (!features.bypassGates) return exports;
                exports = hookExport(exports, "messageHasObscurableMedia", bypassNsfwFalse);
                return hookExport(exports, "isMediaObscuredForHarmTypes", bypassNsfwFalse);
            case 8920: return features.bypassGates ? hookExport(exports, "useMediaItemHasSpoiler", bypassSpoilerFalse) : exports;
            case 8927:
                if (!features.bypassGates) return exports;
                exports = hookExport(exports, "default", bypassSpoilerFalse);
                return hookExport(exports, "useShouldDisplaySpoilerObscurity", bypassSpoilerFalse);
            case 2110: return features.hideCosmetics ? hookExport(exports, "isAvatarDecorationExpired", hideCosmeticsReturnTrue("hideCosmeticsDecorations")) : exports;
            case 9939:
                if (!features.hideCosmetics) return exports;
                exports = hookExport(exports, "useAvatarDecoration", hideCosmeticsReturnNull("hideCosmeticsDecorations"));
                return hookExport(exports, "getAvatarDecoration", hideCosmeticsReturnNull("hideCosmeticsDecorations"));
            case 8903: return features.hideCosmetics ? hookExport(exports, "default", hideCosmeticsReturnNull("hideCosmeticsDecorations")) : exports;
            case 8839: return features.hideCosmetics ? hookExport(exports, "default", hideCosmeticsReturnNull("hideCosmeticsEffects")) : exports;
            case 10655: return (features.hideCosmetics || features.cleanUsernames) ? hookExport(exports, "useNameplate", hideCosmeticsReturnNull("hideCosmeticsNameplates", () => hideFlairStripEnabled(true))) : exports;
            case 8722:
                if (!features.hideCosmetics && !features.cleanUsernames) return exports;
                exports = hookExport(exports, "useShouldDisplayGuildTag", hideCosmeticsReturnFalse("hideCosmeticsTags", hideTagStripEnabled));
                return hookExport(exports, "shouldDisplayGuildTag", hideCosmeticsReturnFalse("hideCosmeticsTags", hideTagStripEnabled));
            case 8475: {
                if (!features.hideCosmetics && !features.cleanUsernames) return exports;
                const hideStyle = (orig, self, args) => {
                    const res = orig.apply(self, args);
                    if (hideFlairStripEnabled(false)) {
                        patchHit(enabled("cleanUsernames") && settings.cleanUsernamesFlair ? "cleanUsernames" : "hideCosmetics");
                        return undefined;
                    }
                    return res;
                };
                const hideFont = (orig, self, args) => {
                    const res = orig.apply(self, args);
                    if (enabled("hideCosmetics") && settings.hideCosmeticsDisplayNameFonts) {
                        patchHit("hideCosmetics");
                        return undefined;
                    }
                    return res;
                };
                exports = hookExport(exports, "createDisplayNameStylesMobile", hideStyle);
                return hookExport(exports, "getDisplayNameFontIdForMobileUser", hideFont);
            }
            case 9382: {
                if (!features.hideCosmetics) return exports;
                const hideTag = hideCosmeticsReturnNull("hideCosmeticsTags");
                exports = hookComponent(exports, hideTag);
                exports = hookComponent(exports, hideTag, "GuildTagBadge");
                return hookComponent(exports, hideTag, "BaseGuildTagChiplet");
            }
            case 11475: return features.reduceAnimations ? hookComponent(exports, reduceBurstAnim) : exports;
            case 5202: return features.reduceAnimations ? hookExport(exports, "useBurstReactionAnimationSource", reduceBurstAnim) : exports;
            case 13002: return features.reduceAnimations ? hookComponent(exports, reduceTypingAnim) : exports;
            case 5486: return features.unlockStreamQuality ? unlockStreamVideoQuality(exports) : exports;
            case 5640:
                if (!features.unlockStreamQuality) return exports;
                exports = hookExport(exports, "isPremiumResolution", unlockStreamFalse);
                exports = hookExport(exports, "isPremiumFPS", unlockStreamFalse);
                exports = hookExport(exports, "isPremiumRequirement", unlockStreamFalse);
                exports = hookExport(exports, "getMaxQuality", unlockStreamMaxQuality);
                exports = hookExport(exports, "useMaxQuality", unlockStreamMaxQuality);
                return hookExport(exports, "getPremiumRequirement", unlockStreamNull);
            case 12316:
                exports = hookExport(exports, "startStream", screenshareStartStreamHook);
                return hookExport(exports, "tryStartScreenShare", screenshareTryStartHook);
            case 14739:
                if (!features.unlockStreamQuality || !exports || !exports.VideoGuardExperiment) return exports;
                return replaceValue(exports, "VideoGuardExperiment", hookExport(hookExport(exports.VideoGuardExperiment, "useConfig", (orig, self, args) => {
                    const cfg = orig.apply(self, args);
                    if (enabled("unlockStreamQuality") && cfg && typeof cfg === "object") { patchHit("unlockStreamQuality"); return cloneRecord(cfg, {videoEnabled:true}); }
                    return cfg;
                }), "getConfig", (orig, self, args) => {
                    const cfg = orig.apply(self, args);
                    if (enabled("unlockStreamQuality") && cfg && typeof cfg === "object") { patchHit("unlockStreamQuality"); return cloneRecord(cfg, {videoEnabled:true}); }
                    return cfg;
                }));
            case 12318:
                if (!features.unlockStreamQuality) return exports;
                exports = hookExport(exports, "default", unlockStreamSettingsForPreset);
                exports = hookExport(exports, "canStreamWithPreset", unlockStreamTrue);
                exports = hookExport(exports, "getApplicationStreamPresetValues", unlockStreamPresetValues);
                exports = hookExport(exports, "getMaxSettingsForPreset", unlockStreamMaxSettings);
                return exports;
            case 12319: return features.unlockStreamQuality ? hookExport(exports, "default", unlockStreamTrue) : exports;
            case 12321: return features.unlockStreamQuality ? hookExport(exports, "default", unlockStreamTrue) : exports;
            case 12322:
                if (!features.unlockStreamQuality || !exports || !exports.default) return exports;
                return replaceValue(exports, "default", hookExport(hookExport(exports.default, "useConfig", (orig, self, args) => {
                    const cfg = orig.apply(self, args);
                    if (enabled("unlockStreamQuality") && settings.unlockStreamQualityBypassUpsell !== false && cfg && typeof cfg === "object") { patchHit("unlockStreamQuality"); return cloneRecord(cfg, {showMobileGoLiveUpsell:false}); }
                    return cfg;
                }), "getConfig", (orig, self, args) => {
                    const cfg = orig.apply(self, args);
                    if (enabled("unlockStreamQuality") && settings.unlockStreamQualityBypassUpsell !== false && cfg && typeof cfg === "object") { patchHit("unlockStreamQuality"); return cloneRecord(cfg, {showMobileGoLiveUpsell:false}); }
                    return cfg;
                }));
            case 12258:
                if (!features.unlockSpotifyFree) return exports;
                exports = hookExport(exports, "isSpotifyPremium", unlockSpotifyTrue);
                exports = hookExport(exports, "isSpotifyPlayable", unlockSpotifyTrue);
                exports = hookExport(exports, "ensureSpotifyPlayable", unlockSpotifyResolve);
                return hookExport(exports, "ensureSpotifyPremium", unlockSpotifyResolve);
            case 12985: return features.noVoiceCancel ? hookExport(exports, "setVoiceMessageAnimationState", noVoiceCancelState) : exports;
            case 13255: return features.noVoiceCancel ? hookExport(exports, "endAudioRecording", noVoiceCancelEndHook) : exports;
            case 14484:
                if (!features.unlockSoundboard) return exports;
                exports = hookExport(exports, "canUseSoundboardSound", unlockSoundboardCanUse);
                return hookExport(exports, "playSound", unlockSoundboardPlay);
            case 10095: return features.unlockSoundboard ? hookExport(exports, "isSoundboardSectionNitroLocked", unlockSoundboardSectionFalse) : exports;
            case 18874: return (features.unlockSoundboard || features.hideUpsells) ? hookComponent(exports, (orig, self, args) => {
                if (features.unlockSoundboard && enabled("unlockSoundboard")) { patchHit("unlockSoundboard"); return null; }
                return features.hideUpsells ? hideUpsellsBanner(orig, self, args) : orig.apply(self, args);
            }) : exports;
            case 18870: return features.unlockSoundboard ? hookExport(exports, "useSoundboardSoundLock", unlockSoundboardLockHook) : exports;
            case 9986:
                if (!features.bypassSlowmode || !exports || !exports.default) return exports;
                if (typeof exports.default.getSlowmodeCooldownGuess === "function")
                    slowmodeCooldownOrig = exports.default.getSlowmodeCooldownGuess.bind(exports.default);
                return replaceValue(exports, "default", hookExport(hookExport(exports.default, "getSlowmodeCooldownGuess", bypassSlowmodeZero), "isChannelOnCooldown", bypassSlowmodeFalse));
            case 9048:
                if (!features.bypassSlowmode) return exports;
                exports = hookExport(exports, "canBypassSlowmode", bypassSlowmodeTrue);
                exports = hookExport(exports, "canBypassSlowmodeHelper", bypassSlowmodeTrue);
                return hookExport(exports, "useCanBypassSlowmode", bypassSlowmodeTrue);
            case 12989: return features.typingNames ? hookExport(exports, "useTypingUserIdsForDisplay", typingNamesDisplay) : exports;
            case 12487: return features.typingNames ? hookExport(exports, "default", typingNamesTextHook) : exports;
            case 11765: return features.quickBlockIgnore ? hookComponent(exports, quickBlockSheet("block")) : exports;
            case 11768: return features.quickBlockIgnore ? hookComponent(exports, quickBlockSheet("ignore")) : exports;
            case 7465:
                if (!features.skipOnboarding) return exports;
                exports = hookExport(exports, "default", skipOnboardingNoop);
                exports = hookExport(exports, "openAndWaitForOnboarding", skipOnboardingNoop);
                return hookExport(exports, "isOnboardingActiveForGuild", skipOnboardingFalse);
            case 5068:
                if (!exports) return exports;
                if (features.alwaysDeveloperMode && exports.DeveloperMode) {
                    exports = replaceValue(exports, "DeveloperMode", hookExport(hookExport(exports.DeveloperMode, "useSetting", (orig, self, args) => {
                        const res = orig.apply(self, args);
                        if (enabled("alwaysDeveloperMode")) { patchHit("alwaysDeveloperMode"); return true; }
                        return res;
                    }), "getSetting", (orig, self, args) => {
                        const res = orig.apply(self, args);
                        if (enabled("alwaysDeveloperMode")) { patchHit("alwaysDeveloperMode"); return true; }
                        return res;
                    }));
                }
                if (features.performanceBoost) {
                    if (exports.GifAutoPlay) {
                        exports = replaceValue(exports, "GifAutoPlay", hookExport(hookExport(exports.GifAutoPlay, "useSetting", perfFreezeMediaFalse), "getSetting", perfFreezeMediaFalse));
                    }
                    if (exports.AnimateEmoji) {
                        exports = replaceValue(exports, "AnimateEmoji", hookExport(hookExport(exports.AnimateEmoji, "useSetting", perfFreezeMediaFalse), "getSetting", perfFreezeMediaFalse));
                    }
                }
                if (features.noAutoEmoji) {
                    if (exports.InlineEmojiSuggestionsEnabled) {
                        exports = replaceValue(exports, "InlineEmojiSuggestionsEnabled", hookExport(hookExport(exports.InlineEmojiSuggestionsEnabled, "useSetting", noAutoEmojiFalse), "getSetting", noAutoEmojiFalse));
                    }
                    if (exports.ConvertEmoticons) {
                        exports = replaceValue(exports, "ConvertEmoticons", hookExport(hookExport(exports.ConvertEmoticons, "useSetting", noAutoEmojiFalse), "getSetting", noAutoEmojiFalse));
                    }
                }
                return exports;
            case 11879:
                return features.noSwipeToReply ? hookExport(exports, "useIsMessageSwipeActionsEnabled", noSwipeToReplyHook) : exports;
            case 7988:
                if (!features.inviteConfirm || !exports || !exports.default) return exports;
                {
                    let inv = hookExport(exports.default, "acceptInvite", inviteConfirmAccept);
                    inv = hookExport(inv, "acceptInviteAndTransitionToInviteChannel", inviteConfirmAccept);
                    return replaceValue(exports, "default", inv);
                }
            case 17733:
                if (!features.alwaysDeveloperMode || !exports || !exports.default) return exports;
                return replaceValue(exports, "default", hookExport(exports.default, "useValue", (orig, self, args) => {
                    const res = orig.apply(self, args);
                    return enabled("alwaysDeveloperMode") ? true : res;
                }));
            case 9: return features.performanceBoost ? hookTTITracker(exports) : exports;
            case 673: return features.performanceBoost ? hookExport(exports, "default", perfNoop) : exports;
            case 9476: return (features.betterProfile || features.performanceBoost) && exports && typeof exports.default === "function" ? hookExport(exports, "default", shopAvatarDecorationHook) : exports;
            case 6555: return (features.disableStickerAutopreview || features.performanceBoost) ? hookExport(exports, "shouldAnimateSticker", shouldAnimateStickerHook) : exports;
            case 1247:
                if (!features.performanceBoost || !exports || !exports.default) return exports;
                {
                    let d = exports.default;
                    if (typeof d._initialize === "function") d = hookExport(d, "_initialize", perfNoop);
                    if (typeof d.initialize === "function") d = hookExport(d, "initialize", perfNoop);
                    return d !== exports.default ? replaceValue(exports, "default", d) : exports;
                }
            case 1259:
                if (!features.performanceBoost) return exports;
                exports = hookExport(exports, "setCurrentImpression", perfNoop);
                exports = hookExport(exports, "cleanupImpression", perfNoop);
                return hookExport(exports, "getImpressionStack", perfEmptyArr);
            case 5769:
                return features.performanceBoost ? hookExport(exports, "trackImpression", perfNoop) : exports;
            case 11587:
                if (!features.performanceBoost) return exports;
                exports = hookExport(exports, "useShouldTrackAnnouncementMessageViews", perfFalse);
                exports = hookExport(exports, "useShouldTrackRichPresenceInviteEmbedViews", perfFalse);
                exports = hookExport(exports, "useShouldTrackOfficialMessageViews", perfFalse);
                return hookExport(exports, "useShouldTrackVoiceInviteEmbedViews", perfFalse);
            case 8027: return (features.performanceBoost || features.hideUpsells) && exports && exports.default ? replaceValue(exports, "default", hookExport(exports.default, "getCurrentSurvey", surveyGuardHook)) : exports;
            case 8028: return (features.performanceBoost || features.hideUpsells) ? hookExport(exports, "surveyFetch", perfPromiseNull) : exports;
            case 19921: return features.performanceBoost ? hookComponent(exports, perfChildrenPassthrough) : exports;
            case 17238: return features.performanceBoost ? hookExport(exports, "trackPlayableEvent", perfNoop) : exports;
            case 20443: {
                if (!features.performanceBoost || !exports || !exports.default) return exports;
                let mgr = exports.default;
                if (typeof mgr.trackImageLoadMetric === "function") mgr = hookExport(mgr, "trackImageLoadMetric", perfNoop);
                if (typeof mgr.handleImageLoadMetricsBatch === "function") mgr = hookExport(mgr, "handleImageLoadMetricsBatch", perfNoop);
                return mgr !== exports.default ? replaceValue(exports, "default", mgr) : exports;
            }
            case 5429:
                if (!exports || !exports.default) return exports;
                privateSortStore = exports.default;
                if (!features.pinDMs) return exports;
                return replaceValue(exports, "default", hookExport(hookExport(exports.default, "getPrivateChannelIds", pinDMsReorderIds), "getSortedChannels", pinDMsReorderSorted));
            case 8457:
                if (features.autoReact && exports) autoReactState.mod = exports;
                return features.confirmReactions ? hookExport(exports, "addReaction", confirmReactionsHook) : exports;
            case 13230: return features.cleanComposer ? hookComponent(exports, cleanComposerActionsHook) : exports;
            case 13236: return features.cleanComposer ? hookComponent(exports, cleanComposerAppsButtonHook) : exports;
            case 13240: return features.cleanComposer ? hookComponent(exports, cleanComposerGiftButtonHook) : exports;
            case 13253: return features.cleanComposer ? hookComponent(exports, cleanComposerSendHook) : exports;
            case 13662:
                if (!features.friendConfirm) return exports;
                exports = hookExport(exports, "confirmRemoveFriend", friendConfirmHook);
                exports = hookExport(exports, "confirmRemoveGameFriend", friendConfirmHook);
                return hookExport(exports, "confirmCancelFriendRequest", friendConfirmHook);
            case 8282: if ((features.partialCopy || features.charCounter || features.persistentDrafts || features.aiReply || features.betterComposer) && exports && exports.default) cleanLinksState.draftStore = exports.default; return exports;
            case 8305: if ((features.partialCopy || features.persistentDrafts || features.aiReply || features.betterComposer) && exports && exports.default) cleanLinksState.draftActions = exports.default; return exports;
            case 7723: return features.hideUpsells ? hookExport(exports, "useShouldShowInlineGuildCapUpsell", hideUpsellsFalseHook) : exports;
            case 10030: return features.hideUpsells && exports && typeof exports.default === "function" ? hookExport(exports, "default", hideUpsellsFalseHook) : exports;
            case 10031: case 11247: return features.hideUpsells && exports && typeof exports.default === "function" ? hookExport(exports, "default", hideUpsellsNoop) : exports;
            case 11561: return features.hideUpsells ? hookComponent(exports, hideUpsellsCoachmark, "Coachmark") : exports;
            case 11443: case 14659: case 14670: case 10806: case 11143: case 11156: case 11248: case 11257: case 14840: case 14752: case 10077: case 15799: case 15991: case 19677: case 19788: case 19976: case 20719: return features.hideUpsells ? hookComponent(exports, hideUpsellsBanner) : exports;
            case 19778: case 19779: case 19783: case 19792: case 19793: case 19950: case 19962: return features.hideUpsells ? hookComponent(exports, hideUpsellsCoachmark) : exports;
            case 10079: return features.hideUpsells ? hookComponent(exports, hideUpsellsNitroButtonHook) : exports;
            case 16576: case 16647: case 16682: case 16683: case 16732: return features.hideUpsells ? hookComponent(exports, hideUpsellsProfileBanner) : exports;
            case 16734: return features.hideUpsells ? hookComponent(exports, hideUpsellsProfileBanner, "UserProfilePremiumUpsellCard") : exports;
            case 11142: return features.hideUpsells ? hookComponent(exports, hideUpsellsBanner, "PremiumSearchUpsell") : exports;
            case 11144: return features.hideUpsells && exports && typeof exports.default === "function" ? hookExport(exports, "default", hideUpsellsShowCallback) : exports;
            case 14862: return features.hideUpsells ? hookComponent(exports, hideUpsellsShopBanner) : exports;
            case 14861: return features.hideUpsells ? hookComponent(exports, hideUpsellsShopBanner, exports && typeof exports.ShopNitroUpsellBanner === "function" ? "ShopNitroUpsellBanner" : "default") : exports;
            case 16578: return features.hideUpsells ? hookComponent(exports, hideUpsellsProfileBanner) : exports;
            case 14201: case 14215: case 14217: case 14243: case 17150: return features.hideUpsells ? hookComponent(exports, hideUpsellsBanner) : exports;
            case 18096: return features.hideUpsells ? hookComponent(exports, hideUpsellsCoachmarkAnchor) : exports;
            case 18097: return features.hideUpsells ? hookComponent(exports, hideUpsellsCoachmark) : exports;
            case 18749: case 18750: return features.hideUpsells ? hookExport(exports, "useIsCheckpointRelaunchCoachmarkEligible", hideUpsellsCoachmarkFalse) : exports;
            case 8394: if (exports && exports.default) shopState.homeStore = exports.default; return exports;
            case 8351: shopState.actions = exports; return exports;
            case 10254: return hookComponent(exports, nitroScreenFallbackHook);
            case 6040:
                if (exports && exports.default) {
                    shopState.iapStore = exports.default;
                    const patchedIap = hookExport(hookExport(exports.default, "isFetchingGoogleSkus", shopIapFetchingFix), "isFetchingProducts", shopIapFetchingFix);
                    return replaceValue(exports, "default", patchedIap);
                }
                return exports;
            case 9552:
                exports = hookExport(exports, "getFormattedPriceForCollectiblesProduct", shopPriceFallbackHook);
                exports = hookExport(exports, "extractPriceByPurchaseTypes", shopExtractPriceFallbackHook);
                exports = hookExport(exports, "isGPlaySynced", shopGPlaySyncedHook);
                return hookExport(exports, "filterGPlaySyncedCategories", shopFilterCategoriesHook);
            case 17181: return hookExport(exports, "useAndroidUnsyncedFilter", shopUnsyncedFilterHook);
            case 18084: case 18115: return hookComponent(exports, shopPageResilienceHook);
            case 10132:
                exports = hookExport(exports, "useGoogleSkuIds", shopBillingSafeObj);
                exports = hookExport(exports, "useLoadedGoogleSkuIds", shopBillingSafeSet);
                exports = hookExport(exports, "useMobileStoreFront", shopBillingSafeStoreFront);
                return hookExport(exports, "useNativeIAPPayments", shopBillingSafeNativePayments);
            case 18676: return features.readAll && exports && typeof exports.default === "function" ? hookExport(exports, "default", readAllBarProps) : exports;
            case 18670: {
                const ops = [];
                if (features.betterServerMenu) ops.push(betterServerMenuBase);
                if (features.serverEdit) ops.push(serverEditMenu);
                if (features.pauseInvites) ops.push(pauseInvitesMenu);
                if (features.serverInfo) ops.push(serverInfoMenu);
                if (features.memberCount) ops.push(memberCountServerMenu);
                if (features.serverEmojiBrowser) ops.push(serverEmojiBrowserMenu);
                if (features.customWallpaper) ops.push(customWallpaperServerMenu);
                if (features.permissionsViewer) ops.push(permissionsServerMenu);
                if (features.saveMediaAssets) ops.push(saveMediaServerMenu);
                if (features.reverseImageSearch) ops.push(reverseImageServerSheet);
                if (features.creationDate) ops.push(creationDateServerMenu);
                if (features.viewRaw) ops.push(viewRawServerMenu);
                if (features.betterServerMenu) ops.push(betterServerMenuWrap);
                return ops.length ? hookExport(exports, "default", composeAfterHooks(ops)) : exports;
            }
            case 7898: if (features.reviewDB) oauthModal = exports.default; return exports;
            case 6948: if (features.reviewDB) nativeRowGroup = exports.TableRowGroup; return exports;
            case 7712: if (features.reviewDB) nativeSwitchRow = exports.TableSwitchRow; return exports;
            case 18531:
                return features.hiddenChannels ? hookComponent(exports, hiddenInfo) : exports;
            case 15866: return features.reviewDB ? hookComponent(exports, reviewNote) : exports;
            case 15541: return features.reviewDB ? hookExport(exports, "ContextMenuPopout", reviewMenu) : exports;
            case 15471: return features.reviewDB ? hookComponent(exports, reviewGuild) : exports;
            case 7633: return features.systemEmoji && exports && exports.default ? replaceValue(exports, "default", propsComponent(exports.default, systemEmojiProps)) : exports;
            case 17960:
                try { phoenixBridge.launchStateMod = exports; } catch (_) { void _; }
                return exports;
            case 16567: {
                const cfg = resolveSettingsConfig(exports);
                if (!cfg) return exports;
                const key = exports.SETTING_RENDERER_CONFIG ? "SETTING_RENDERER_CONFIG" : "default";
                return replaceValue(exports, key, nativeRegistry(cfg));
            }
            case 11884:
                if (features.voiceVolumeBoost) exports = hookExport(exports, "createVolumeSlider", voiceVolumeBoostBuilder);
                return (exports && typeof exports.createList === "function") ? hookExport(exports, "createList", settingsSections) : exports;
            case 16752: SettingsList = (exports && (exports.SettingsList || exports.SearchableSettingsList || exports.default)) || SettingsList; return exports;
            case 14848: return (features.copyBios || features.expandBios) ? hookComponent(exports, copyBio) : exports;
            case 5858:
                if (!features.hiddenChannels && !features.cleanChannels) return exports;
                exports = hookExport(exports, "computeChannelName", channelLabel);
                return hookExport(exports, "default", useChannelLabel);
            case 6737: return features.cleanChannels ? hookExport(exports, "getChannel", mentionChannelInfo) : exports;
            case 8650:
                if (!features.cleanChannels || !exports) return exports;
                if (typeof exports.createParserState === "function") exports = hookExport(exports, "createParserState", parserStateChannels);
                if (exports.default && typeof exports.default.createParserState === "function") exports = replaceValue(exports, "default", hookExport(exports.default, "createParserState", parserStateChannels));
                return exports;
            case 14789: return features.favouriteAnything ? hookComponent(exports, favouriteButton) : exports;
            case 1287:
                if (exports && exports.HTTP) {
                    let http = exports.HTTP;
                    if (features.tenorGifs) http = hookExport(hookExport(http, "get", tenorGet), "post", tenorPost);
                    if (features.performanceBoost) http = hookExport(http, "post", perfNetworkPost);
                    if (http !== exports.HTTP) exports = replaceValue(exports, "HTTP", http);
                }
                return exports;
            case 6074: if (features.voiceOptions && exports && exports.default) exports = replaceValue(exports, "default", hookExport(exports.default, "disconnect", voiceLeave)); return exports;
            case 10950: return features.voiceOptions ? hookExport(exports, "playSound", voiceSoundPlay) : exports;
            case 11203: return features.tenorGifs ? hookExport(exports, "getSearchPlaceholder", tenorPlaceholder) : exports;
            case 11202: return features.favouriteAnything ? hookExport(exports, "addFavoriteGIF", favouriteAdd) : exports;
            case 11207: return features.favouriteAnything ? hookExport(exports, "useFavoriteGIFsMobile", favouriteList) : exports;
            case 15980: {
                const ops = [];
                if (features.mutualGroupDMs) ops.push(mutualGroupsRow);
                if (features.creationDate) ops.push(creationDateProfileRow);
                if (features.userTimezones) ops.push(userTimezonesProfileRow);
                if (features.betterProfile) ops.push(betterProfileCard);
                return ops.length ? hookComponent(exports, composeAfterHooks(ops)) : exports;
            }
            case 5093: channelStore = exports.default; return exports;
            case 13014:
                if (features.typingSpoofer && exports && exports.default) typingSpooferState.mod = exports.default;
                return (features.noTyping || features.privacyQuickPanel) ? replaceValue(exports, "default", hookExport(hookExport(exports.default, "startTyping", (orig, self, args) => privacyPanelState.localHideTyping ? undefined : typing(orig, self, args)), "stopTyping", (orig, self, args) => privacyPanelState.localHideTyping ? undefined : typing(orig, self, args))) : exports;
            case 10683: {
                const ops = [];
                if (features.fastDeleteChannels) ops.push(fastDeleteSheet);
                if (features.pinDMs) ops.push(pinDMsChannelSheet);
                if (features.permissionsViewer) ops.push(permissionsChannelMenu);
                if (features.voiceChannelStatus) ops.push(voiceStatusChannelMenu);
                if (features.recentChannels) ops.push(recentChannelsChannelSheet);
                if (features.favoriteChannels) ops.push(favoriteChannelsChannelSheet);
                if (features.chatExport) ops.push(chatExportChannelSheet);
                if (features.customWallpaper) ops.push(customWallpaperChannelSheet);
                if (features.alwaysDeveloperMode) ops.push(devModeChannelSheet);
                if (features.viewRaw) ops.push(viewRawChannelMenu);
                if (features.betterChannelMenu) ops.push(betterChannelMenuSheet);
                return ops.length ? hookComponent(exports, sheetInnerPipeline(ops)) : exports;
            }
            case 18418: return features.viewRaw ? hookComponent(exports, viewRawThreadMenu) : exports;
            case 11060: return features.viewRaw ? hookComponent(exports, viewRawPostMenu) : exports;
            case 15773: {
                const ops = [];
                if (features.saveMediaAssets) ops.push(saveMediaProfileMenu);
                if (features.spotifyShare) ops.push(spotifyShareMenu);
                if (features.reverseImageSearch) ops.push(reverseImageProfileSheet);
                if (features.permissionsViewer) ops.push(permissionsProfileMenu);
                if (features.copyProfileDetails) ops.push(copyProfileDetailsMenu);
                if (features.localNicknames) ops.push(localNicknamesProfileMenu);
                if (features.userTimezones) ops.push(userTimezonesProfileMenu);
                if (features.alwaysDeveloperMode) ops.push(devModeProfileSheet);
                if (features.viewRaw) ops.push(viewRawProfileMenu);
                return ops.length ? hookComponent(exports, composeAfterHooks(ops)) : exports;
            }
            case 7697:
                if (features.roleMembers) exports = hookComponent(exports, roleMembersCardHook);
                return features.viewRaw ? hookComponent(exports, viewRawRolesCard) : exports;
            case 7706: return features.viewRaw ? hookExport(exports, "showSimpleActionSheet", viewRawSimpleSheet) : exports;
            case 1113: if (features.quickDelete || features.noConfirmPin || features.fastDeleteChannels) locale = exports; return exports;
            case 15845:
                if (features.listenAlong) exports = hookComponent(exports, listenAlongButton, "PlayOnSpotifyButton");
                return features.unlockSpotifyFree ? hookComponent(exports, unlockSpotifyButtonFallback, "PlayOnSpotifyButton") : exports;
            case 12100: return features.quietReplies ? hookExport(hookExport(exports, "createPendingReply", quietReplyCreate), "createShallowPendingReply", quietReplyCreate) : exports;
            case 5670: return features.quickDelete || features.noConfirmPin || features.fastDeleteChannels ? replaceValue(exports, "default", hookExport(exports.default, "show", quickConfirm)) : exports;
            case 6170: if (features.noDelete) { messageRecords = exports; restoreDeleted(); } return exports;
            case 15621: return features.fakeDeafen && exports && exports.default ? fakeDeafAttach(exports) : exports;
            case 20271:
                if (features.fakeDeafen) exports = hookComponent(exports, fakeDeafSwitch, "DeafenSwitch");
                return features.betterVoicePanel ? hookComponent(exports, betterVoiceControl, "DeafenSwitch") : exports;
            case 1389:
                if (exports && exports.default) userStore = exports.default;
                if (features.noDelete || features.reviewDB || features.platformIndicators || features.hiddenChannels) restoreDeleted();
                return exports;
            case 6168:
                if (exports && exports.default) msgStore = exports.default;
                if (features.noDelete && msgStore) {
                    exports = replaceValue(exports, "default", hookExport(hookExport(msgStore, "getMessage", retainedMessage), "getMessages", retainedMessages));
                    restoreDeleted();
                }
                return exports;
            case 9702: if (features.quests) questAttach(exports.default); return exports;
            case 1499: return features.fullImages ? hookExport(exports, "getMobileOptimizedSrc", fullImagesSrc) : exports;
            case 8921: return features.fullImages ? hookFullImagesViewer(exports) : exports;
            case 7982: return features.alwaysTrust && exports && exports.default ? replaceValue(exports, "default", hookExport(exports.default, "isTrustedDomain", alwaysTrustDomain)) : exports;
            case 8699: return features.alwaysTrust ? hookExport(exports, "isSuspiciousDownload", alwaysTrustFile) : exports;
            case 6605: return features.compressUploads ? hookCompressVideo(exports) : exports;
            case 11082: return features.compressUploads ? hookExport(exports, "getPreCompressionFileSize", compressPreSize) : exports;
            case 13799: return features.guildLurk ? hookComponent(exports, invitePreviewDetails) : exports;
            case 16541: return features.customWallpaper ? hookComponent(exports, appWithCustomWallpaper) : exports;
            case 5245: return features.smoothAnimations ? hookSmoothA11yModule(exports) : exports;
            case 5775: return features.smoothAnimations ? hookSmoothA11ySharedValue(exports) : exports;
            case 6696: case 1630: case 5779: case 10440: case 10685: case 11692: case 15557: case 17245: case 18229: case 18302: case 18320: case 18325: case 7654: return features.smoothAnimations ? hookSmoothConfigModule(exports) : exports;
            case 6996: return features.smoothAnimations ? hookSmoothBottomSheetModule(exports) : exports;
            case 7372:
            case 7385: return features.smoothAnimations ? hookSmoothTransitionModule(exports) : exports;
            case 1659: return features.smoothAnimations ? hookSmoothReanimModule(exports) : exports;
            case 20350: return features.noBandwidthKick ? noBandwidthKickHook(exports) : exports;
            case 20351: return features.noBandwidthKick ? noBandwidthKickExpHook(exports) : exports;
            case 8017: {
                if (features.silentLeave && exports && exports.default) exports = replaceValue(exports, "default", hookExport(exports.default, "closePrivateChannel", silentLeaveClose));
                if (features.guardLeaveGroup && exports && exports.default) exports = replaceValue(exports, "default", hookExport(exports.default, "closePrivateChannel", guardLeaveGroupClose));
                return exports;
            }
            case 13248: {
                if (features.inAppBranding && exports && exports.default) exports = replaceValue(exports, "default", propsComponent(exports.default, inAppBrandingComposerProps));
                if (features.charCounter && exports && exports.default) exports = replaceValue(exports, "default", propsComponent(exports.default, charCounterComposerProps));
                if (features.clickableMentions && exports && exports.default) exports = replaceValue(exports, "default", propsComponent(exports.default, clickableMentionsProps));
                return features.expandBar && exports && typeof exports.default === "function" ? replaceValue(exports, "default", expandBarWrap(exports.default)) : exports;
            }
            case 13019: return features.expandBar ? expandBarHeights(exports) : exports;
            case 13018: return features.expandBar ? hookExport(exports, "default", expandBarHeightHook) : exports;
            case 12983: {
                const ops = [];
                if (features.expandBar) ops.push(expandBarPill);
                if (features.charCounter) ops.push(charCounterPill);
                if (features.betterComposer) ops.push(betterComposerBar);
                if (features.aiReply) ops.push(aiReplyComposerBarHook);
                return ops.length ? hookComponent(exports, composeAfterHooks(ops)) : exports;
            }
            case 8020: return features.removedAlerts ? hookRemovedMine(exports, ["removeFriend", "removeRelationship"]) : exports;
            case 6635: return features.removedAlerts ? hookRemovedMine(exports, ["deleteGuild"]) : exports;
            case 9251: return features.removedAlerts ? hookRemovedMine(exports, ["leaveGuild", "deleteGuild"]) : exports;
            case 572: {
                const rawD = exports && exports.default;
                if (rawD) {
                    const safeD = (typeof rawD.subscribe === "function") ? Object.create(rawD, {
                        subscribe: {
                            value: function (event, fn) {
                                if (typeof fn !== "function") return rawD.subscribe(event, fn);
                                const tag = "flux:" + String(event) + ":" + (fn.name || "sub");
                                return rawD.subscribe(event, function (ev) {
                                    const ent = debugLog.runtimeErrors.get(tag);
                                    if (ent && ent.tripped) return;
                                    try { return fn.call(this, ev); }
                                    catch (err) { recordRuntimeError(tag, err); }
                                });
                            }
                        }
                    }) : rawD;
                    const initFlux = (on, fn) => { if (on) try { fn(safeD); } catch (err) { recordRuntimeError("init:" + (fn.name || "flux"), err); } };
                    initFlux(features.userNotif, userNotifInit);
                    initFlux(features.removedAlerts, removedInit);
                    initFlux(features.hideBlocked, hideBlockedInit);
                    initFlux(features.translate, translateInit);
                    initFlux(features.validUser, validInit);
                    initFlux(features.quests, questsInit);
                    initFlux(features.badges, badgesInit);
                    initFlux(features.nitroThemes || features.accountSwitcher, nitroThemeAttach);
                    initFlux(features.bulkDelete, bulkDeleteInit);
                    initFlux(features.expandBar, expandBarInit);
                    initFlux(features.experiments, experimentsInit);
                    initFlux(features.voiceOptions, voiceOptionsInit);
                    initFlux(features.keywordAlerts, keywordAlertsInit);
                    initFlux(features.callTimer, callTimerInit);
                    initFlux(features.customRPC, customRPCInit);
                    initFlux(features.autoVoiceMute, autoVoiceMuteInit);
                    initFlux(features.voiceLogger, voiceLoggerInit);
                    initFlux(features.keepScreenAwake, keepScreenAwakeInit);
                    initFlux(features.autoMuteNewGuilds, autoMuteNewGuildsInit);
                    initFlux(features.recentChannels, recentChannelsInit);
                    initFlux(features.callVibration, callVibrationInit);
                    initFlux(features.charCounter, charCounterInit);
                    initFlux(features.persistentDrafts, persistentDraftsInit);
                    initFlux(features.messageReminders, messageRemindersInit);
                    initFlux(features.voiceSleepTimer, voiceSleepInit);
                    initFlux(features.achievements, achievementsInit);
                    initFlux(features.forceMobileNotifications, forceNotifyInit);
                    initFlux(features.customWallpaper, customWallpaperInit);
                }
                if ((features.messageHighlight || features.bulkDelete || features.localEdit) && rawD && !dispatcher)
                    dispatcher = rawD.dispatch.bind(rawD);
                if ((features.noDelete || features.reviewDB || features.hiddenChannels) && id === 572 && rawD) {
                    dispatcher = rawD.dispatch.bind(rawD);
                    return replaceValue(exports, "default", hookExport(rawD, "dispatch", dispatchEvent));
                }
                return exports;
            }
            case 1071: case 1082:
                if (id === 1071 && (features.customIdle || features.alwaysOnline)) exports = customIdleApply(exports);
                if (features.hiddenChannels && exports.Permissions) viewPermission = exports.Permissions.VIEW_CHANNEL;
                if (features.bulkDelete && exports.Permissions && bulkDelete.managePermission === undefined)
                    bulkDelete.managePermission = exports.Permissions.MANAGE_MESSAGES;
                return exports;
            case 9129:
                if (features.callConfirm) exports = hookExport(exports, "guardPrivateCallForChannel", callConfirmGuardPrivate);
                if (!features.hiddenChannels) return exports;
                exports = hookExport(exports, "openGuildVoiceModal", hiddenVoicePanel);
                return hookExport(exports, "navigateToVoiceChannel", hiddenVoicePanel);
            case 1099:
                if (!features.hiddenChannels) return exports;
                exports = hookExport(exports, "transitionTo", hiddenNavigation);
                exports = hookExport(exports, "replaceWith", hiddenNavigation);
                return hookExport(exports, "transitionToGuild", hiddenGuildNavigation);
            case 5176: {
                const candidate = exports && exports.default && typeof exports.default.can === "function" ? exports.default :
                    exports && typeof exports.can === "function" ? exports : null;
                if (candidate) permissions = candidate;
                if (!features.hiddenChannels) return exports;
                // Lioncat6 finds permissions via findByProps("getChannelPermissions","can");
                // In 352.17 PermissionStore (4845) is the only module exporting both.
                // Candidate may be default export or the exports object itself.
                // Globally reveal VIEW_CHANNEL so Discord builds
                // real channel records (names) instead of obfuscated "hidden" stubs.
                // Message/voice access stays blocked via hiddenFetch/hiddenNavigation guards.
                // Use hookExport so frozen/sealed singletons are still patched via clone.
                try {
                    if (candidate && !permissionsCanOrig) {
                        permissionsCanOrig = candidate.can.bind(candidate);
                        if (typeof candidate.canBasicChannel === "function") permissionsBasicOrig = candidate.canBasicChannel.bind(candidate);
                        if (typeof candidate.getChannelsVersion === "function") permissionsVersion = candidate.getChannelsVersion.bind(candidate);
                        permissions = hookExport(hookExport(candidate, "can", hiddenCan), "canBasicChannel", hiddenCan);
                        return candidate === exports ? permissions : replaceValue(exports, "default", permissions);
                    }
                } catch (_) { void _; }
                return exports;
            }
            case 5174: {
                if (!features.hiddenChannels) return exports;
                if (exports.default && typeof exports.default.getChannels === "function" && !guildChannelsGetOrig)
                    guildChannelsGetOrig = exports.default.getChannels.bind(exports.default);
                const store = hookExport(hookExport(exports.default, "getChannels", hiddenDirectory), "getFirstChannel", hiddenFirstChannel);
                guildChannels = store;
                return replaceValue(exports, "default", store);
            }
            case 5147: return features.hiddenChannels && exports && exports.default ? replaceValue(exports, "default", hookExport(exports.default, "getChannelId", hiddenSelectedChannel)) : exports;
            case 9944: if (features.jumpToTop || features.bulkDelete) chatHeight = exports; return exports;
            case 13267: if (features.jumpToTop) jumpPill = exports.default; return exports;
            // 352.17's arrow is a registered image asset: Metro exports the asset id itself, not a default.
            case 13153: if (features.jumpToTop) jumpIcon = exports && typeof exports === "object" && "default" in exports ? exports.default : exports; return exports;
            case 13266: return features.jumpToTop ? hookComponent(exports, jumpButton) : exports;
            case 8480: return features.gestures ? hookExport(exports, "handleAddDefaultDoubleTapReaction", doubleTapMessage) : exports;
            // Discord's "double-tap to react" tips, reminders and banners would point at a gesture that now replies.
            case 12133: return features.gestures ? hookExport(exports, "DoubleTapEmojiEditNudge", hideWhenGestures) : exports;
            case 11555: return features.gestures ? hookExport(exports, "maybeShowDoubleTapReminderToast", (orig, self, args) => enabled("gestures") ? undefined : orig.apply(self, args)) : exports;
            case 13280: return features.gestures ? hookExport(exports, "DoubleTapToReactChatInputBanner", hideWhenGestures) : exports;
            case 11945: return (features.gestures || features.bulkDelete || features.noDelete || features.voiceDownload) ? hookTapHandlers(exports) : exports;
            case 6063: {
                let actions = exports.default;
                if (!actions) return exports;
                const delOps = [], sendOps = [], editOps = [], stickerOps = [];
                if (features.noDelete) delOps.push(deleteMessage);
                if (features.silentDelete) delOps.push(silentDelete);
                if (features.hiddenChannels) actions = hookExport(actions, "fetchMessages", hiddenFetch);
                if (features.textMacros) sendOps.push(textMacrosSend);
                if (features.translateOutgoing) sendOps.push(translateOutgoingSend);
                if (features.textTransforms) sendOps.push(textTransformsSend);
                if (features.cleanLinks) { sendOps.push(cleanLinksSend); editOps.push(cleanLinksEdit); }
                if (features.fixEmbeds) { sendOps.push(fixEmbedsSend); editOps.push(fixEmbedsEdit); }
                if (features.linkShortener) sendOps.push(linkShortenerSend);
                if (features.freeNitro) {
                    sendOps.push(sendMessage);
                    stickerOps.push(sendStickers);
                }
                if (features.splitMessages) {
                    sendOps.push(splitSend);
                    editOps.push(splitEdit);
                    stickerOps.push(splitStickers);
                }
                if (features.silentMessages) sendOps.push(silentMessagesSend);
                if (features.silentEdit) editOps.push(silentEdit);
                if (features.stickerConfirm) stickerOps.push(stickerConfirmSend);
                if (features.bypassSlowmode) sendOps.push(bypassSlowmodeSend);
                if (features.undoSend) sendOps.push(undoSendHook);
                if (features.autoRetrySend) sendOps.push(autoRetrySendHook);
                if (features.stripHiddenChars) { sendOps.push(stripHiddenCharsSend); editOps.push(stripHiddenCharsEdit); }
                if (features.scamLinkWarnings) sendOps.push(scamLinkWarningsSend);
                if (features.sendGuards) sendOps.push(sendGuardsHook);
                if (delOps.length) actions = hookExport(actions, "deleteMessage", composeMethodPipeline("deleteMessage", delOps));
                if (sendOps.length) actions = hookExport(actions, "sendMessage", composeMethodPipeline("sendMessage", sendOps));
                if (editOps.length) actions = hookExport(actions, "editMessage", composeMethodPipeline("editMessage", editOps));
                if (stickerOps.length) actions = hookExport(actions, "sendStickers", composeMethodPipeline("sendStickers", stickerOps));
                msgActions = actions;
                return replaceValue(exports, "default", actions);
            }
            case 11935: {
                if (!features.voiceSpeed) return exports;
                exports = hookExport(exports, "getIsVoiceMessagePlaybackSpeedEnabled", (orig, self, args) => { const res = orig.apply(self, args); return enabled("voiceSpeed") ? true : res; });
                exports = hookExport(exports, "useIsVoiceMessagePlaybackSpeedEnabled", (orig, self, args) => { const res = orig.apply(self, args); return enabled("voiceSpeed") ? true : res; });
                return exports;
            }
            case 11708: {
                if (!features.channelSummaries) return exports;
                exports = hookExport(exports, "canSeeChannelSummaries", (orig, self, args) => { const res = orig.apply(self, args); return enabled("channelSummaries") ? true : res; });
                exports = hookExport(exports, "useChannelSummariesExperiment", (orig, self, args) => { const res = orig.apply(self, args); return enabled("channelSummaries") ? true : res; });
                return exports;
            }
            case 6609: {
                if (!features.losslessUploadV2) return exports;
                return hookExport(exports, "useMobileLosslessImageUploadV2Experiment", (orig, self, args) => { const res = orig.apply(self, args); return enabled("losslessUploadV2") ? true : res; });
            }
            case 6743: {
                if (!features.soundmojiUnlock) return exports;
                exports = hookExport(exports, "getSoundmojiRenderingExperiment", (orig, self, args) => { const res = orig.apply(self, args); return enabled("soundmojiUnlock") ? true : res; });
                exports = hookExport(exports, "useSoundmojiRenderingExperiment", (orig, self, args) => { const res = orig.apply(self, args); return enabled("soundmojiUnlock") ? true : res; });
                return exports;
            }
            case 6748: {
                if (!features.soundmojiUnlock) return exports;
                return hookExport(exports, "isNitroPremiumSoundPack", (orig, self, args) => { const res = orig.apply(self, args); return enabled("soundmojiUnlock") ? false : res; });
            }
            case 5243: {
                if (!features.superReactionsUx) return exports;
                return hookExport(exports, "openBurstReactionFirstSendActionSheet", (orig, self, args) => enabled("superReactionsUx") ? undefined : orig.apply(self, args));
            }
            case 11541: {
                if (!features.superReactionsUx) return exports;
                return hookExport(exports, "handleOutOfSuperReactions", (orig, self, args) => enabled("superReactionsUx") ? undefined : orig.apply(self, args));
            }
            case 12093: {
                if (!features.betterForwards) return exports;
                exports = hookExport(exports, "canForwardMessage", (orig, self, args) => { const res = orig.apply(self, args); return enabled("betterForwards") ? true : res; });
                exports = hookExport(exports, "useCanForwardMessage", (orig, self, args) => { const res = orig.apply(self, args); return enabled("betterForwards") ? true : res; });
                return exports;
            }
            case 6079: {
                if (!features.mediaVoiceExperiments) return exports;
                return hookExport(exports, "useIsStageVideoEnabled", (orig, self, args) => { const res = orig.apply(self, args); return enabled("mediaVoiceExperiments") ? true : res; });
            }
            case 8929: {
                if (!features.mediaVoiceExperiments) return exports;
                return hookExport(exports, "useIsMediaViewerVideoPerfEnabled", (orig, self, args) => { const res = orig.apply(self, args); return enabled("mediaVoiceExperiments") ? true : res; });
            }
            case 12183: {
                if (!features.freeNitro && !features.appIcons && !features.nitroThemes && !features.unlockStreamQuality && !features.unlockSoundboard) return exports;
                if (features.freeNitro) {
                    exports = hookExport(exports, "canUseEmojisEverywhere", premiumOverride("canUseEmojisEverywhere", "emojis", "freeNitro"));
                    exports = hookExport(exports, "canUseAnimatedEmojis", premiumOverride("canUseAnimatedEmojis", "emojis", "freeNitro"));
                }
                if (features.appIcons) exports = hookExport(exports, "canUsePremiumAppIcons", premiumOverride("canUsePremiumAppIcons", "appIcons"));
                if (features.nitroThemes) {
                    exports = hookExport(exports, "canUseClientThemes", premiumOverride("canUseClientThemes", "nitroThemes"));
                    exports = hookExport(exports, "canUseCustomBackgrounds", premiumOverride("canUseCustomBackgrounds", "nitroThemes"));
                    nitroThemeRecheck();
                }
                if (features.unlockStreamQuality) exports = hookExport(exports, "canStreamQuality", premiumOverride("canStreamQuality", "unlockStreamQuality"));
                if (features.unlockSoundboard) {
                    exports = hookExport(exports, "canUseSoundboardEverywhere", premiumOverride("canUseSoundboardEverywhere", "unlockSoundboard"));
                    exports = hookExport(exports, "canUseCustomCallSounds", premiumOverride("canUseCustomCallSounds", "unlockSoundboard"));
                }
                return exports;
            }
            case 12184:
                if (!features.freeNitro && !features.appIcons && !features.nitroThemes && !features.unlockSoundboard && !features.unlockStreamQuality) return exports;
                return hookExport(exports, "canUserUse", catalogEligibility);
            case 6118: if (features.freeNitro) emojiStore = exports.default; return exports;
            case 6159: if (features.freeNitro) stickerStore = exports.default; return exports;
            case 2180: {
                if (!features.freeNitro && !features.appIcons && !features.nitroThemes && !features.unlockStreamQuality && !features.unlockSoundboard) return exports;
                let capabilities = exports.default || exports;
                function patchCapability(key, setting, hitKey) {
                    premiumOriginal[key] = typeof capabilities[key] === "function" ? capabilities[key].bind(capabilities) : undefined;
                    capabilities = hookExport(capabilities, key, premiumOverride(key, setting, hitKey));
                }
                if (features.freeNitro) {
                    patchCapability("canUseEmojisEverywhere", "emojis", "freeNitro");
                    patchCapability("canUseAnimatedEmojis", "emojis", "freeNitro");
                    // Keep sticker eligibility stock: only the inspected premium-only sendability result is relaxed.
                    premiumOriginal.canUseCustomStickersEverywhere = typeof capabilities.canUseCustomStickersEverywhere === "function" ? capabilities.canUseCustomStickersEverywhere.bind(capabilities) : undefined;
                }
                if (features.nitroThemes) patchCapability("canUseClientThemes", "nitroThemes");
                if (features.appIcons) patchCapability("canUsePremiumAppIcons", "appIcons");
                if (features.unlockStreamQuality && typeof capabilities.canStreamQuality === "function") {
                    capabilities = hookExport(capabilities, "canStreamQuality", unlockStreamTrue);
                }
                if (features.unlockSoundboard && typeof capabilities.canUseSoundboardEverywhere === "function") {
                    capabilities = hookExport(capabilities, "canUseSoundboardEverywhere", unlockSoundboardCanUse);
                }
                return exports.default ? replaceValue(exports, "default", capabilities) : capabilities;
            }
            case 6617:
                if (features.anonFiles) exports = hookExport(exports, "getUploadPayload", anonPayload);
                if (features.autoSpoilerUploads) exports = hookExport(exports, "getUploadPayload", autoSpoilerPayload);
                return exports;
            case 6571:
                if (features.anonFiles) exports = hookExport(exports, "getAttachmentPayload", anonPayload);
                if (features.autoSpoilerUploads) exports = hookExport(exports, "getAttachmentPayload", autoSpoilerPayload);
                return exports;
            case 9988:
                return features.imageEditor ? imageEditorWrapCreators(exports) : exports;
            case 11227:
                if (!features.freeNitro) return exports;
                stickerRules = exports;
                exports = hookExport(exports, "getStickerSendability", sendability);
                exports = hookExport(exports, "isSendableSticker", sendableSticker);
                stickerRules = exports;
                return exports;
            case 16091:
                return features.forceKrisp ? hookExport(exports, "default", forceKrispHook) : exports;
            case 14479:
                return features.voiceVolumeBoost && exports && exports.default ? replaceValue(exports, "default", propsComponent(exports.default, voiceVolumeBoostProps)) : exports;
            case 15533:
                return features.voiceVolumeBoost && exports && exports.TableSliderRow ? replaceValue(exports, "TableSliderRow", propsComponent(exports.TableSliderRow, voiceVolumeBoostSliderProps)) : exports;
            case 17435:
                return features.voiceVolumeBoost && exports && exports.default ? replaceValue(exports, "default", voiceVolumeBoostPatchSliderObj(exports.default)) : exports;
            case 16098:
                return features.voiceVolumeBoost ? hookExport(exports, "updatePendingSettings", voiceBoostUpdatePending) : exports;
            case 5602:
                return features.voiceVolumeBoost && exports && exports.default ? replaceValue(exports, "default", hookExport(exports.default, "setLocalVolume", voiceBoostSetLocalVolume)) : exports;
            case 2137:
                return features.voiceVolumeBoost && exports && exports.default ? replaceValue(exports, "default", hookExport(exports.default, "getLocalVolume", voiceBoostMediaEngineGet)) : exports;
            case 5484:
                return features.voiceVolumeBoost ? voiceBoostConnHook(exports) : exports;
            case 14788:
                return features.betterMediaViewer ? hookComponent(exports, betterMediaViewerHeader, "MediaModalOverlayHeader") : exports;
            default:
                return exports;
        }
    }

    const INSTRUMENT_HOOK_KEYS = ["getAttachmentPayload", "post"];
    const INSTRUMENT_SUB_KEYS = ["default", "HTTP"];
    function instrument(exports, depth) {
        if (!exports || (typeof exports !== "object" && typeof exports !== "function")) return exports;
        if (owns(exports, "createElement") && owns(exports, "useState")) React = exports;
        if (owns(exports, "View") && owns(exports, "Text") && owns(exports, "Modal")) { RN = exports; instrumentSmoothAnimations(exports); }
        if (typeof data(exports, "getSize") === "function" && typeof data(exports, "readFile") === "function" &&
            typeof data(exports, "writeFile") === "function") initFiles(exports);
        if (features.voice && owns(exports, "CloudUpload")) instrumentCloudUpload(exports.CloudUpload);
        if (features.compressUploads && owns(exports, "CloudUpload")) instrumentCompressUpload(exports.CloudUpload);
        if (features.imageEditor && owns(exports, "CloudUpload")) instrumentImageEditorUpload(exports.CloudUpload);
        if (features.exifStrip && owns(exports, "CloudUpload")) instrumentExifStripUpload(exports.CloudUpload);
        if (features.picker) {
            const patched = pickerComponent(exports);
            if (patched !== exports) { wireFeature("picker"); return patched; }
        }
        let changes = null;
        let proxy = exports;
        // Preserve module identity and cached aliases wherever descriptors allow it,
        // only allocating a Map for non-configurable/accessor exports that require a Proxy.
        function applyOrDefer(key, patched) {
            const descriptor = Object.getOwnPropertyDescriptor(exports, key);
            if (descriptor && descriptor.configurable) {
                Object.defineProperty(exports, key, { value: patched, writable: true,
                    configurable: true, enumerable: descriptor.enumerable });
            } else if (descriptor && "value" in descriptor && descriptor.writable) {
                exports[key] = patched;
            } else if (!descriptor || descriptor.configurable || !("value" in descriptor) || descriptor.writable) {
                if (!changes) changes = new Map();
                changes.set(key, patched);
            }
        }
        // Invocation-scoped captures also work when Hermes eval disables block scoping.
        // The binding check fails fast at hook time (caught as "Hook unavailable",
        // leaving the module stock) instead of crashing the app at call time.
        function replacementFor(operation, orig) {
            if (typeof operation !== "function" || typeof orig !== "function")
                throw new Error("Bettercord: unusable export binding for hook");
            return function () { return operation(orig, this === proxy ? exports : this, arguments); };
        }
        // Only read explicitly identified export keys, never enumerate or invoke unrelated getters.
        if (features.voice) {
            for (let i = 0; i < INSTRUMENT_HOOK_KEYS.length; i++) {
                const key = INSTRUMENT_HOOK_KEYS[i];
                if (!owns(exports, key)) continue;
                if (key === "post" && (!owns(exports, "get") || !owns(exports, "put"))) continue;
                let orig;
                try { orig = exports[key]; } catch (_) { continue; }
                if (typeof orig !== "function") continue;
                const operation = key === "post" ? postRequest : attachmentPayload;
                const patched = replacementFor(operation, orig);
                applyOrDefer(key, patched);
                if (key === "post") status.request = true;
                else status.attachment = true;
            }
        }
        if (depth < 2) {
            for (let i = 0; i < INSTRUMENT_SUB_KEYS.length; i++) {
                // Data exports only: default getters can be cyclic during module initialization.
                const key = INSTRUMENT_SUB_KEYS[i];
                const candidate = data(exports, key);
                if (!candidate || candidate === exports) continue;
                const patched = instrument(candidate, depth + 1);
                if (patched !== candidate) applyOrDefer(key, patched);
            }
        }
        if (!changes || !changes.size) return exports;
        // Only immutable accessor exports need a proxy; never inspect them during RN initialization.
        proxy = new Proxy(exports, { get(target, key, self) {
            return changes.has(key) ? changes.get(key) : Reflect.get(target, key, self);
        } });
        return proxy;
    }
    const MODULE_TELEMETRY = {
        572:["validUser"], 1071:["customIdle"], 1113:["noConfirmPin", "quickDelete"], 1287:["tenorGifs"],
        1416:["fullImages"], 5115:["serverEdit"], 5418:["landscapeFull"], 5858:["cleanChannels"],
        5623:["platformIndicators"], 7802:["dndBanners"], 6074:["voiceOptions"], 7633:["systemEmoji"],
        7704:["cleanLinks"], 8017:["silentLeave"], 6063:["fixEmbeds", "silentDelete", "silentEdit"],
        8416:["messageHighlight", "voice", "voiceDownload"], 6605:["compressUploads"], 6617:["anonFiles"],
        8480:["gestures"], 7982:["alwaysTrust"], 9984:["splitMessages"], 9944:["jumpToTop"],
        11162:["cloneExpressions"], 12091:["localBookmarks", "localEdit", "noDelete", "partialCopy", "viewRaw"],
        12100:["quietReplies"], 10683:["fastDeleteChannels"], 7898:["reviewDB"], 11710:["bulkDelete"],
        14848:["copyBios"], 13248:["clickableMentions", "expandBar"],
        12974:["disableStickerAutopreview", "pastelize", "staffTag", "timeoutDuration"], 13014:["noTyping"],
        13799:["guildLurk"], 14789:["favouriteAnything"], 15845:["listenAlong"], 15980:["mutualGroupDMs"],
        15583:["platformSpoof"], 15621:["fakeDeafen"], 18531:["hiddenChannels"],
        18670:["pauseInvites", "serverInfo"], 18676:["readAll"], 18783:["youBarSettings"]
    };
    const INSTRUMENTED_MODULES = new Set([17, 19, 414, 1149, 1287, 6571, 6568]);
    function activateModule(id, module) {
        try { debugLog.hooked.add(id); } catch (_) { void _; }
        try { if (module) capturedModules.set(id, module); } catch (_) { void _; }
        try {
            if (id === 1149) {
                const nativeFiles = module.exports.default;
                if (nativeFiles && typeof nativeFiles.getSize === "function" &&
                    typeof nativeFiles.readFile === "function" && typeof nativeFiles.writeFile === "function")
                    initFiles(nativeFiles);
            }
            module.exports = activatePlugins(id, module.exports);
            const wired = MODULE_TELEMETRY[id];
            if (wired) for (let i = 0; i < wired.length; i++) if (features[wired[i]]) wireFeature(wired[i]);
            if (features.hideAnything && HIDE_HOOKED[id]) { module.exports = hideAnythingHooks(id, module.exports); wireFeature("hideAnything"); }
            if (INSTRUMENTED_MODULES.has(id)) module.exports = instrument(module.exports, 0);
        } catch (error) {
            status.audioError = "Hook unavailable: " + String(error);
            dlog("E", "hooks", "module " + id + ": " + dlogText(error));
            try { debugLog.hookFailed.set(id, String(error && error.message || error)); } catch (_) { void _; }
        }
    }
    function decorateDefine(define) {
        if (typeof define !== "function") return define;
        return function (factory, id, dependencies) {
            // Runs for all ~17.7k modules at startup: call define(factory, id, dependencies) directly
            // without checking arguments.length or going through Function.prototype.call.
            if (targetModules[id] !== 1 || typeof factory !== "function")
                return define(factory, id, dependencies);
            const wrappedFactory = function () {
                let result;
                // 7517 (the channel list) and the modules that must keep Discord's real answers get their own imports.
                // Discord's own server settings (8910 GuildSettingsActionCreators, 8911 GuildSettingsStore, 18678 its landing page)
                // read GuildStore without Edit servers locally, so a local name or icon can never be saved to the real server.
                if (features.hiddenChannels && (id === 9796 || id === 5432 || id === 9092 || id === 15443 || id === 15684 || id === 18365 || id === 8986) ||
                    features.serverEdit && (id === 9251 || id === 9252 || id === 20587)) {
                    let factoryArgs = arguments;
                    try {
                        const wrapped = Array.from(arguments);
                        wrapped[1] = listImport(wrapped[1], id);
                        wrapped[2] = listImport(wrapped[2], id);
                        wrapped[3] = listImport(wrapped[3], id);
                        factoryArgs = wrapped;
                    } catch (_) { void _; }
                    result = factory.apply(this, factoryArgs);
                } else if (features.splitMessages && (id === 11067 || id === 10080)) {
                    let factoryArgs = arguments;
                    try {
                        const wrapped = Array.from(arguments);
                        wrapped[1] = splitRealImport(wrapped[1]);
                        wrapped[2] = splitRealImport(wrapped[2]);
                        wrapped[3] = splitRealImport(wrapped[3]);
                        factoryArgs = wrapped;
                    } catch (_) { void _; }
                    result = factory.apply(this, factoryArgs);
                } else {
                    result = factory.apply(this, arguments);
                }
                const module = arguments[4]; // Verified Metro factory ABI in Discord 352.17.
                if (module && module.exports) {
                    // Before anything reads them: DraftStore keeps its length cap from the moment it loads.
                    if (features.splitMessages && id === 1071) { try { lengthConstants(module.exports); } catch (_) { void _; } }
                    if (features.accountSwitcher && id === 13430) { try { multiAccountConstants(module.exports); } catch (_) { void _; } }
                    if (id === 120) {
                        const initialize = module.exports.default;
                        let initializing = false;
                        if (typeof initialize === "function") module.exports.default = function () {
                            // Original errors propagate unchanged; only the outer successful init is ready.
                            if (initializing) return initialize.apply(this, arguments);
                            initializing = true;
                            let value;
                            try { value = initialize.apply(this, arguments); }
                            finally { initializing = false; }
                            environmentReady = true;
                            for (const [pendingId, pending] of deferred) activateModule(pendingId, pending);
                            deferred.clear();
                            return value;
                        };
                    } else if (!environmentReady) deferred.set(id, module);
                    else activateModule(id, module);
                }
                return result;
            };
            if (arguments.length === 3) return define(wrappedFactory, id, dependencies);
            const args = Array.from(arguments);
            args[0] = wrappedFactory;
            return define.apply(this, args);
        };
    }
    // Discord's bundle reads global __d once per module (~17.7k times at startup). Once Metro has set it,
    // it's a plain value again, so those reads aren't getter calls. Setting it again still decorates it.
    function holdDefine(value) {
        Object.defineProperty(global, "__d", { configurable: true, enumerable: true,
            get: () => value, set: next => { defineValue(decorateDefine(next)); } });
    }
    function defineValue(value) {
        Object.defineProperty(global, "__d", { configurable: true, enumerable: true, writable: true, value });
    }
    const existing = global.__d;
    if (typeof existing === "function") defineValue(decorateDefine(existing));
    else holdDefine(existing);
    // Local diagnostics/test API; non-enumerable so global enumeration doesn't expose it.
    global.__bettercordPatches = Object.freeze({ revision, settings, features, status, setSetting, formatSize, getSize, patchHits, pendingReload, reopenDiscord });
    try { Object.defineProperty(global, "__bettercordPatches", {value: global.__bettercordPatches, enumerable:false, configurable:false, writable:false}); } catch (_) { void _; }
})(globalThis);
