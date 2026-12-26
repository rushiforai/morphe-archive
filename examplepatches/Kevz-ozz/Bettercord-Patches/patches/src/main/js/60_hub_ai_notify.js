    function BettercordHubPage() {
        ensureFiles();
        useSettings();
        useLanguage();
        const [toolsOpen, setToolsOpen] = React.useState(false);
        const [sysOpen, setSysOpen] = React.useState(false);
        const ui = reviewUI();
        const HUB_DARK = {
            hero:{backgroundColor:"#232428", borderRadius:20, padding:16, gap:12, borderWidth:1, borderColor:"rgba(88,101,242,0.32)"},
            heroTop:{flexDirection:"row", alignItems:"center", justifyContent:"space-between", flexWrap:"wrap", gap:10},
            heroBadgeRow:{flexDirection:"row", alignItems:"center", gap:6, flexWrap:"wrap"},
            heroTitle:{color:"#f2f3f5", fontSize:20, fontWeight:"800", letterSpacing:-0.3},
            countPill:{paddingHorizontal:9, paddingVertical:3, borderRadius:10, backgroundColor:"#23a55a26"},
            countPillText:{color:"#45d483", fontSize:11, fontWeight:"700"},
            betaPill:{paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#9b84ff28"},
            betaText:{color:"#c4b5fd", fontSize:11, fontWeight:"700"},
            statusStrip:{flexDirection:"row", flexWrap:"wrap", gap:6},
            actionRow:{flexDirection:"row", flexWrap:"wrap", gap:8, paddingTop:2},
            studioCard:{minWidth:148, flexGrow:1, flexBasis:"46%", minHeight:86, backgroundColor:"#2b2d31", borderRadius:16, padding:13, justifyContent:"space-between", gap:8, borderWidth:1, borderColor:"rgba(255,255,255,0.07)"},
            studioTitle:{color:"#f2f3f5", fontSize:13, fontWeight:"700", flex:1, lineHeight:17},
            studioSub:{color:"#949ba4", fontSize:11, fontWeight:"500", lineHeight:15},
            textStrong:{color:"#f2f3f5", fontSize:12, fontWeight:"600"},
            textMuted:{color:"#949ba4", fontSize:12},
            chip:{flexDirection:"row", alignItems:"center", gap:6, minHeight:36, paddingHorizontal:11, paddingVertical:7, borderRadius:18, backgroundColor:"#4e50584d", borderWidth:1, borderColor:"rgba(255,255,255,0.06)"},
            chipPrimary:{flexDirection:"row", alignItems:"center", gap:6, minHeight:40, paddingHorizontal:12, paddingVertical:8, borderRadius:14, backgroundColor:"#5865f226", borderWidth:1, borderColor:"rgba(88,101,242,0.40)"},
            chipErr:{flexDirection:"row", alignItems:"center", gap:6, minHeight:36, paddingHorizontal:11, paddingVertical:7, borderRadius:18, backgroundColor:"#f23f4329", borderWidth:1, borderColor:"rgba(242,63,67,0.35)"},
            chipOk:{flexDirection:"row", alignItems:"center", gap:6, minHeight:36, paddingHorizontal:11, paddingVertical:7, borderRadius:18, backgroundColor:"#23a55a24", borderWidth:1, borderColor:"rgba(35,165,90,0.32)"},
            chipWarn:{flexDirection:"row", alignItems:"center", gap:6, minHeight:36, paddingHorizontal:11, paddingVertical:7, borderRadius:18, backgroundColor:"#f0b23224", borderWidth:1, borderColor:"rgba(240,178,50,0.32)"},
            chipOkText:{color:"#45d483", fontSize:11, fontWeight:"700"},
            chipWarnText:{color:"#f0b232", fontSize:11, fontWeight:"700"},
            chipErrText:{color:"#f57376", fontSize:11, fontWeight:"700"},
            studioIconBox:{width:36, height:36, borderRadius:11, alignItems:"center", justifyContent:"center", backgroundColor:"#4e505833"},
            statusMini:{paddingHorizontal:7, paddingVertical:2, borderRadius:8, backgroundColor:"#4e505838"},
            statusMiniText:{color:"#949ba4", fontSize:10, fontWeight:"700"},
            drawerBadge:{paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#5865f224"},
            drawerBadgeText:{color:"#c9cdfb", fontSize:11, fontWeight:"700"},
            sectionLabel:{color:"#949ba4", fontSize:11, fontWeight:"700", letterSpacing:0.6, paddingHorizontal:4, marginTop:4, marginBottom:2}
        };
        const s = useThemed("hub", c => ({
            hero:cloneRecord(HUB_DARK.hero, {backgroundColor:c.CARD_BACKGROUND_DEFAULT || "#232428", borderColor:(c.BACKGROUND_BRAND || "#5865f2") + "52"}),
            heroTop:HUB_DARK.heroTop,
            heroBadgeRow:HUB_DARK.heroBadgeRow,
            heroTitle:cloneRecord(HUB_DARK.heroTitle, {color:c.TEXT_STRONG || "#f2f3f5"}),
            countPill:cloneRecord(HUB_DARK.countPill, {backgroundColor:c.BACKGROUND_FEEDBACK_POSITIVE || "#23a55a26"}),
            countPillText:cloneRecord(HUB_DARK.countPillText, {color:c.TEXT_POSITIVE || "#45d483"}),
            betaPill:cloneRecord(HUB_DARK.betaPill, {backgroundColor:c.MENTION_BACKGROUND || c.BACKGROUND_MOD_SUBTLE || "#9b84ff28"}),
            betaText:cloneRecord(HUB_DARK.betaText, {color:c.TEXT_BRAND || "#c4b5fd"}),
            statusStrip:HUB_DARK.statusStrip,
            actionRow:HUB_DARK.actionRow,
            studioCard:cloneRecord(HUB_DARK.studioCard, {backgroundColor:c.CARD_BACKGROUND_DEFAULT || "#2b2d31", borderColor:c.BORDER_SUBTLE || c.BACKGROUND_MOD_SUBTLE || "rgba(255,255,255,0.07)"}),
            studioTitle:cloneRecord(HUB_DARK.studioTitle, {color:c.TEXT_STRONG || "#f2f3f5"}),
            studioSub:cloneRecord(HUB_DARK.studioSub, {color:c.TEXT_MUTED || "#949ba4"}),
            textStrong:cloneRecord(HUB_DARK.textStrong, {color:c.TEXT_STRONG || "#f2f3f5"}),
            textMuted:cloneRecord(HUB_DARK.textMuted, {color:c.TEXT_MUTED || "#949ba4"}),
            chip:cloneRecord(HUB_DARK.chip, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#4e50584d", borderColor:c.BORDER_SUBTLE || "rgba(255,255,255,0.06)"}),
            chipPrimary:cloneRecord(HUB_DARK.chipPrimary, {backgroundColor:c.MENTION_BACKGROUND || "#5865f226", borderColor:(c.BACKGROUND_BRAND || "#5865f2") + "66"}),
            chipErr:cloneRecord(HUB_DARK.chipErr, {backgroundColor:c.BACKGROUND_FEEDBACK_CRITICAL || "#f23f4329"}),
            chipOk:cloneRecord(HUB_DARK.chipOk, {backgroundColor:c.BACKGROUND_FEEDBACK_POSITIVE || "#23a55a24"}),
            chipWarn:cloneRecord(HUB_DARK.chipWarn, {backgroundColor:c.BACKGROUND_FEEDBACK_WARNING || "#f0b23224"}),
            chipOkText:cloneRecord(HUB_DARK.chipOkText, {color:c.TEXT_POSITIVE || "#45d483"}),
            chipWarnText:cloneRecord(HUB_DARK.chipWarnText, {color:c.TEXT_WARNING || "#f0b232"}),
            chipErrText:cloneRecord(HUB_DARK.chipErrText, {color:c.TEXT_DANGER || "#f57376"}),
            studioIconBox:cloneRecord(HUB_DARK.studioIconBox, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#4e505833"}),
            statusMini:cloneRecord(HUB_DARK.statusMini, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#4e505838"}),
            statusMiniText:cloneRecord(HUB_DARK.statusMiniText, {color:c.TEXT_MUTED || "#949ba4"}),
            drawerBadge:cloneRecord(HUB_DARK.drawerBadge, {backgroundColor:c.MENTION_BACKGROUND || "#5865f224"}),
            drawerBadgeText:cloneRecord(HUB_DARK.drawerBadgeText, {color:c.TEXT_BRAND || "#c9cdfb"}),
            sectionLabel:cloneRecord(HUB_DARK.sectionLabel, {color:c.TEXT_MUTED || "#949ba4"})
        }), HUB_DARK);
        if (stackNavigation === undefined) stackNavigation = inspectedExport(1506, "useStackNavigation") || null;
        const nav = stackNavigation ? stackNavigation() : null;
        if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Text = inspectedExport(5762, "Text");
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const go = key => () => {
            try {
                if (nav && typeof nav.navigate === "function") nav.navigate(key);
                else openSettings(key);
            } catch (e) { dlog("W", "nav", e); }
        };
        const keys = Object.keys(FEATURE_ICONS).filter(k => features[k]);
        const betterKeys = keys.filter(k => /^better[A-Z]/.test(k));
        const availPresets = availablePresetMeta();
        const activeCount = keys.filter(k => settings[k]).length;
        const pinned = pinnedFeatureKeys();
        const rowMetaByKey = new Map();
        if (featureSearch && Array.isArray(featureSearch.rows)) featureSearch.rows.forEach(e => { if (e && e.key) rowMetaByKey.set(e.key, e); });
        const quickChip = (key, label, iconId, iconName, onPress, styleOverride, colorOverride) => el(Press, {key, hitSlop:{top:4, bottom:4, left:4, right:4}, style:styleOverride || s.chip, onPress, accessibilityRole:"button", accessibilityLabel:tr(label)},
            el(bcIcon(iconId, iconName), colorOverride ? {size:"xs", color:colorOverride} : {size:"xs"}),
            Text && !colorOverride ? el(Text, {variant:"text-xs/semibold", color:"text-strong", style:{fontSize:12}}, tr(label)) : el(RN.Text, {style:colorOverride ? {color:colorOverride, fontSize:11, fontWeight:"700"} : s.textStrong}, tr(label)));
        const openOrToggleFeature = k => () => {
            if (WRAPPED_FEATURE_PAGES.has(k)) { go(featureRouteId(k))(); return; }
            haptic("SELECTION");
            turnOnAsking(k, !settings[k]);
        };
        const runTrimNow = () => {
            haptic("IMPACT_LIGHT");
            diagCall("trim", "").then(raw => {
                let d = null;
                try { d = JSON.parse(raw); } catch (_) { void _; }
                const mb = d ? ((Number(d.freedBytes || 0) + Number(d.cacheFreedBytes || 0)) / 1048576).toFixed(1) : "0.0";
                reviewToast(ui, tr("Trimmed {mb} MB cache & memory", {mb}), bcIcon(12323, "SpeedometerIcon"));
            }).catch(() => reviewToast(ui, "Memory trim requested", bcIcon(12323, "SpeedometerIcon")));
        };
        const bmCount = localBookmarksMap ? localBookmarksMap.size : 0;
        const delCount = deleted ? deleted.size : 0;
        const errCount = (typeof debugLog !== "undefined" && debugLog.counts && debugLog.counts.E) ? debugLog.counts.E : 0;
        const heroSub = keys.length === 0 ? tr("No features were patched in.") : settings.masterPause ? tr("All patches paused \u00b7 Running stock Discord") :
            ((features.inAppBranding && enabled("inAppBranding") && (settings.inAppBrandingSub || "").trim()) || tr("Discord {v} \u00b7 Offline-first suite", {v:DISCORD_VERSION}));
        const studioCards = [
            keys.length > 0 ? {key:"sc-feat", title:tr("All Patches"), sub:tr("{on} of {total} active", {on:activeCount, total:keys.length}), iconId:19818, iconName:"PuzzlePieceIcon", route:"BETTERCORD_PLUGINS", color:"#5865f2", accent:activeCount > 0, badge:activeCount > 0 ? String(activeCount) + " ON" : "BROWSE"} : null,
            features.aiReply ? {key:"sc-ai", title:tr("AI Companion Studio"), sub:settings.aiReplyProvider === "nano" ? tr("Gemini Nano (Local)") : ((settings.aiReplyModel || "").trim() || (String(settings.aiReplyProvider || "AI").toUpperCase() + " \u00b7 " + tr("Auto-detect"))), iconId:18032, iconName:"SparklesIcon", route:"BETTERCORD_AIREPLY", color:"#9b84ff", accent:enabled("aiReply"), badge:enabled("aiReply") ? "ON" : "BETA"} : null,
            features.quests ? {key:"sc-qst", title:tr("Quest Studio"), sub:quest.running ? quest.running.name : tr("Auto-complete & claim"), iconId:14656, iconName:"QuestsIcon", route:"BETTERCORD_QUESTS", color:"#f5a623", accent:enabled("quests"), badge:settings.questsSafeMode !== false ? "SAFE" : "ON"} : null,
            features.customRPC ? {key:"sc-rpc", title:tr("Rich Presence"), sub:enabled("customRPC") ? ((settings.customRPCName || "").trim() || "Bettercord") : tr("Profiles & timers"), iconId:7924, iconName:"GameControllerIcon", route:"BETTERCORD_CUSTOMRPC", color:"#6366f1", accent:enabled("customRPC"), badge:enabled("customRPC") ? "ON" : "OFF"} : null,
            hasExtensionsFeatures() ? {key:"sc-ext", title:tr("Themes & Looks"), sub:extensionsSummary(), iconId:17445, iconName:"PaintPaletteIcon", route:"BETTERCORD_EXTENSIONS", color:"#ec4899", accent:true, badge:"STYLE"} : null,
            availPresets.length > 0 ? {key:"sc-pre", title:tr("Quick Presets"), sub:tr("{n} one-tap setup packs", {n:availPresets.length}), iconId:18032, iconName:"SparklesIcon", route:"BETTERCORD_PRESETS", color:"#a855f7", accent:false, badge:String(availPresets.length) + " PACKS"} : null,
            features.forceMobileNotifications ? {key:"sc-fn", title:tr("Force Notifications"), sub:tr("Per-device push alerts"), iconId:9269, iconName:"BellIcon", route:"BETTERCORD_FORCEMOBILENOTIFICATIONS", color:"#22c55e", accent:enabled("forceMobileNotifications"), badge:enabled("forceMobileNotifications") ? "ON" : "OFF"} : null,
            features.privacyQuickPanel ? {key:"sc-priv", title:tr("Privacy Controls"), sub:tr("Status, typing & stealth"), iconId:10895, iconName:"ShieldIcon", route:"BETTERCORD_PRIVACYPANEL", color:"#38bdf8", accent:!!settings.privacyShield, badge:settings.privacyShield ? "SHIELD" : "OPEN"} : null
        ].filter(Boolean);
        const toolsRows = [
            features.customWallpaper && Row ? el(Row, {key:"wp", label:tr("Custom Wallpapers"), subLabel:settings.customWallpaperUri ? tr("Active wallpaper") : tr("Upload device photo or URL with blur & tint"), icon:rowIcon(6812, "ImageIcon"), arrow:true, onPress:go("BETTERCORD_CUSTOMWALLPAPER")}) : null,
            features.customAddons && Row ? el(Row, {key:"addons", label:tr("Custom & Local Add-ons"), subLabel:tr("Experimental (untested)") + " \u00b7 " + pl(customAddonsState.list.length, "{n} add-on", "{n} add-ons"), icon:rowIcon(19818, "PuzzlePieceIcon"), arrow:true, onPress:go("BETTERCORD_CUSTOMADDONS")}) : null,
            features.achievements && Row ? el(Row, {key:"ach", label:tr("Discord Achievements"), subLabel:tr("{done} / {total} unlocked", {done:Object.keys(achievementsBucket().unlocked).length, total:ACHIEVEMENTS_LIST.length}), icon:rowIcon(9451, "TrophyIcon"), arrow:true, onPress:go("BETTERCORD_ACHIEVEMENTS")}) : null,
            features.messageReminders && Row ? el(Row, {key:"rem", label:tr("Message Reminders"), subLabel:pl(messageRemindersParse().length, "{n} reminder", "{n} reminders"), icon:rowIcon(9269, "BellIcon"), arrow:true, onPress:go("BETTERCORD_MESSAGEREMINDERS")}) : null,
            features.timestampBuilder && Row ? el(Row, {key:"tsb", label:tr("Timestamp Builder"), subLabel:tr("Build & copy <t:unix:style> tags"), icon:rowIcon(5980, "ClockIcon"), arrow:true, onPress:go("BETTERCORD_TIMESTAMPBUILDER")}) : null,
            features.unreadJump && Row ? el(Row, {key:"unread", label:tr("Unread & Mentions Inbox"), subLabel:tr("Jump straight to unread @mentions & channels"), icon:rowIcon(9269, "BellIcon"), arrow:true, onPress:go("BETTERCORD_UNREADJUMP")}) : null,
            features.favoriteChannels && Row ? el(Row, {key:"favch", label:tr("Favorite Channels"), subLabel:pl(favoriteChannelsParse().length, "{n} channel pinned", "{n} channels pinned"), icon:rowIcon(9891, "StarIcon"), arrow:true, onPress:go("BETTERCORD_FAVORITECHANNELS")}) : null,
            features.recentChannels && Row ? el(Row, {key:"rec", label:tr("Recent Channels & DMs"), subLabel:pl(recentChannelsState.list.length, "{n} recent chat", "{n} recent chats"), icon:rowIcon(5980, "ClockIcon"), arrow:true, onPress:go("BETTERCORD_RECENTCHANNELS")}) : null,
            features.noDelete && Row ? el(Row, {key:"msglog", label:tr("Deleted & Edited Message Log"), subLabel:pl(delCount, "{n} message kept", "{n} messages kept"), icon:rowIcon(5978, "TrashIcon"), arrow:true, onPress:go("BETTERCORD_NODELETE_LOG")}) : null,
            features.localBookmarks && Row ? el(Row, {key:"bms", label:tr("Saved Bookmarks"), subLabel:pl(bmCount, "{n} bookmark saved", "{n} bookmarks saved"), icon:rowIcon(11621, "BookmarkIcon"), arrow:true, onPress:go("BETTERCORD_BOOKMARKS_LIST")}) : null,
            features.userNotif && Row ? el(Row, {key:"actlog", label:tr("Activity Log"), subLabel:tr("Status, typing, and message alerts"), icon:rowIcon(9269, "BellIcon"), arrow:true, onPress:go("BETTERCORD_USERNOTIF_LOG")}) : null
        ].filter(Boolean);
        const drawerBadge = text => el(RN.View, {style:s.drawerBadge}, el(RN.Text, {style:s.drawerBadgeText}, text));
        const qc = (() => { try { return (features.questRewardsBadge && enabled("questRewardsBadge")) ? questClaimableList().length : 0; } catch (_) { return 0; } })();
        const riskyOn = (() => { try { return keys.filter(k => !!RISKY_FEATURES[k] && !!settings[k]).length; } catch (_) { return 0; } })();
        const hasRisky = (() => { try { return keys.some(k => !!RISKY_FEATURES[k]); } catch (_) { return false; } })();
        return settingsBody(ui, [
            el(SafeModeBanner, {key:"safemode"}),
            el(ReloadBanner, {key:"reload"}),
            el(RN.View, {key:"hero", style:s.hero},
                el(RN.View, {style:s.heroTop},
                    el(RN.View, {style:{gap:4, flexGrow:1, minWidth:160}},
                        el(RN.View, {style:s.heroBadgeRow},
                            Text ? el(Text, {variant:"heading-md/bold", color:"text-strong"}, inAppBrandLabel()) : el(RN.Text, {style:s.heroTitle}, inAppBrandLabel()),
                            el(RN.View, {style:s.countPill},
                                el(RN.Text, {style:s.countPillText}, activeCount + "/" + keys.length + " ON")),
                            /-beta/i.test(revision) ? el(RN.View, {style:s.betaPill},
                                el(RN.Text, {style:s.betaText}, "BETA")) : null),
                        Text ? el(Text, {variant:"text-xs/medium", color:"text-muted", style:{fontSize:12}}, revision + " \u00b7 " + heroSub) :
                            el(RN.Text, {style:s.textMuted}, revision + " \u00b7 " + heroSub)),
                    el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}},
                        keys.length > 0 ? el(Press, {onPress:() => openBettercordQuickJump(nav), hitSlop:{top:6, bottom:6, left:2, right:2}, accessibilityRole:"button", style:s.chipPrimary},
                            el(bcIcon(7422, "MagnifyingGlassIcon"), {size:"xs", color:"#c9cdfb"}),
                            el(RN.Text, {style:{color:"#c9cdfb", fontSize:12, fontWeight:"700"}}, tr("Jump"))) : null,
                        availPresets.length > 0 ? el(Press, {onPress:openPresetsSheet, hitSlop:{top:6, bottom:6, left:2, right:2}, accessibilityRole:"button", style:s.chip},
                            el(bcIcon(18032, "SparklesIcon"), {size:"xs"}),
                            Text ? el(Text, {variant:"text-xs/semibold", color:"text-strong", style:{fontSize:12}}, tr("Presets")) : el(RN.Text, {style:s.textStrong}, tr("Presets"))) : null)),
                keys.length ? el(BettercordProgress, {key:"bar", value:settings.masterPause ? 0 : activeCount / keys.length}) : null,
                keys.length ? el(RN.View, {style:s.statusStrip},
                    quickChip("qa-health", errCount > 0 ? tr("{n} errors", {n:errCount}) : tr("Healthy"), errCount > 0 ? 8104 : 7636, errCount > 0 ? "WarningIcon" : "CheckmarkSmallIcon", go("BETTERCORD_GENERAL"), errCount > 0 ? s.chipErr : s.chipOk, errCount > 0 ? s.chipErrText.color : s.chipOkText.color),
                    features.quests ? quickChip("qa-qsafe", settings.questsSafeMode !== false ? tr("Quest Safe") : tr("Safe OFF"), 10895, "ShieldIcon", go("BETTERCORD_QUESTS"), settings.questsSafeMode !== false ? s.chipOk : s.chipWarn, settings.questsSafeMode !== false ? s.chipOkText.color : s.chipWarnText.color) : null,
                    quickChip("qa-shield", settings.privacyShield ? tr("Shield ON") : tr("Shield"), 10895, "ShieldIcon", () => { haptic("SELECTION"); const next = !settings.privacyShield; setSetting("privacyShield", next); if (typeof debugLog !== "undefined") debugLog.privacyShield = next; }, settings.privacyShield ? s.chipWarn : s.chip, settings.privacyShield ? s.chipWarnText.color : undefined),
                    quickChip("qa-pause", settings.masterPause ? tr("Resume") : tr("Pause"), 12198, "TimerIcon", () => { haptic("SELECTION"); setSetting("masterPause", !settings.masterPause); }, settings.masterPause ? s.chipErr : s.chip, settings.masterPause ? s.chipErrText.color : undefined),
                    qc > 0 ? quickChip("qa-qclaim", tr("Claim {n}", {n:qc}), 12617, "GiftIcon", go("BETTERCORD_QUESTS"), s.chipOk, s.chipOkText.color) : null,
                    pendingReload.needed ? quickChip("qa-reload", tr("Restart"), 13157, "ArrowsUpDownIcon", reopenDiscord, s.chipWarn, s.chipWarnText.color) : null,
                    (features.dynamicPill && enabled("dynamicPill") && dynamicPillSummary()) ? quickChip("qa-dpill", dynamicPillSummary(), 18032, "SparklesIcon", () => {
                        haptic("SELECTION");
                        const act = String(settings.dynamicPillTap || "hub");
                        if (act === "copy") {
                            try { if (RN && RN.Clipboard && typeof RN.Clipboard.setString === "function") RN.Clipboard.setString(dynamicPillSummary()); } catch (_) { void _; }
                            reviewToast(ui, tr("Copied live status"), bcIcon(5971, "CopyIcon"));
                        } else if (act === "controls") {
                            go("BETTERCORD_DYNAMICPILL")();
                        } else {
                            go("BETTERCORD_PLUGINS")();
                        }
                    }, s.chipPrimary) : null) : null,
                keys.length ? el(RN.View, {style:s.actionRow},
                    quickChip("qa-search", tr("All Patches"), 19818, "PuzzlePieceIcon", () => { featureList.category = "all"; featureList.status = "all"; go("BETTERCORD_PLUGINS")(); }),
                    betterKeys.length > 0 ? quickChip("qa-better", tr("Better X"), 18032, "SparklesIcon", () => { featureList.category = "all"; featureList.status = "better"; go("BETTERCORD_PLUGINS")(); }) : null,
                    hasRisky ? quickChip("qa-risk", riskyOn > 0 ? tr("Risk ({on})", {on:riskyOn}) : tr("Risk"), 8104, "WarningIcon", () => { featureList.category = "all"; featureList.status = "risky"; go("BETTERCORD_PLUGINS")(); }, riskyOn > 0 ? s.chipWarn : s.chip, riskyOn > 0 ? s.chipWarnText.color : undefined) : null) : null),
            studioCards.length ? el(RN.Text, {key:"studio-hdr", style:s.sectionLabel}, tr("STUDIOS")) : null,
            studioCards.length ? el(BettercordReveal, {key:"studio-reveal", index:0}, el(RN.View, {key:"studio-grid", style:{flexDirection:"row", flexWrap:"wrap", justifyContent:"space-between", gap:8, marginBottom:4}}, studioCards.map(c =>
                el(Press, {key:c.key, onPress:go(c.route), accessibilityRole:"button", style:[s.studioCard, c.accent ? {borderColor:c.color + "66"} : null]},
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between", gap:8}},
                        el(RN.View, {style:[s.studioIconBox, {backgroundColor:c.color + (c.accent ? "2e" : "1a")}]},
                            el(bcIcon(c.iconId, c.iconName), {size:"sm", color:c.color})),
                        c.badge ? el(RN.View, {style:[s.statusMini, c.accent ? {backgroundColor:c.color + "28"} : null]},
                            el(RN.Text, {style:[s.statusMiniText, c.accent ? {color:c.color} : null]}, c.badge)) : null),
                    el(RN.View, {style:{gap:2}},
                        el(RN.Text, {numberOfLines:2, style:s.studioTitle}, c.title),
                        el(RN.Text, {numberOfLines:2, style:s.studioSub}, c.sub)))))) : null,
            pinned.length && Row ? el(Group, {key:"pinned", title:tr("Pinned Favorites")},
                pinned.map(pk => {
                    const rowMeta = rowMetaByKey.get(pk);
                    const ic = FEATURE_ICONS[pk] || [9891, "StarIcon"];
                    const pOn = !!settings[pk];
                    return el(Row, {key:"pin:" + pk, label:tr(rowMeta ? rowMeta.title : pk),
                        subLabel:(pOn ? tr("Active") : tr("Off")) + (rowMeta && rowMeta.group ? " \u00b7 " + tr(rowMeta.group) : "") + (BETA_FEATURES.has(pk) ? " \u00b7 BETA" : ""),
                        icon:rowIcon(ic[0], ic[1]), arrow:WRAPPED_FEATURE_PAGES.has(pk), onPress:openOrToggleFeature(pk)});
                })) : null,
            toolsRows.length && Row ? el(Group, {key:"tools-drawer", title:tr("Tools & Archives")},
                el(Row, {key:"tools-tog", label:toolsOpen ? tr("Hide Tools & Archives") : tr("Tools, Logs & Add-ons"),
                    subLabel:toolsOpen ? tr("Tap to collapse") : tr("Wallpapers, add-ons, bookmarks & message log"),
                    icon:rowIcon(17764, "WrenchIcon"),
                    trailing:drawerBadge(String(toolsRows.length)),
                    onPress:() => { haptic("SELECTION"); animateLayout(); setToolsOpen(v => !v); }}),
                toolsOpen ? toolsRows : null) : null,
            el(Group, {key:"sys-drawer", title:tr("System & Diagnostics")},
                Row ? el(Row, {key:"sys-tog", label:sysOpen ? tr("Hide System Controls") : tr("Backup, Language, Trim RAM & Diagnostics"),
                    subLabel:sysOpen ? tr("Tap to collapse") : tr("Tools, reports & restarts"),
                    icon:rowIcon(10750, "SettingsIcon"),
                    trailing:drawerBadge(errCount > 0 ? errCount + " ERR" : "OK"),
                    onPress:() => { haptic("SELECTION"); animateLayout(); setSysOpen(v => !v); }}) : null,
                sysOpen && settings.betaFeatures && Row ? el(Row, {key:"phoenix", label:tr("Project Phoenix Bridge"),
                    subLabel:(phoenixBridge.phoenixActive ? tr("Phoenix active") : tr("Stock Settings")) + " \u00b7 " + (phoenixBridge.fallbackActive ? tr("Fallback active") : tr("Direct hooks")),
                    icon:rowIcon(18032, "SparklesIcon"), onPress:() => { const p = phoenixBridge.probe(); reviewToast(ui, p ? (p.phoenixActive ? "Phoenix active" : "Stock Settings OK") : "Beta features off", bcIcon(18032, "SparklesIcon")); }}) : null,
                sysOpen && Row ? el(Row, {key:"trim", label:tr("Trim RAM & Image Cache"), subLabel:dlogHeap(), icon:rowIcon(12323, "SpeedometerIcon"), onPress:runTrimNow}) : null,
                sysOpen && features.performanceBoost && Row ? el(Row, {key:"perf", label:tr("Performance & Speed"), subLabel:tr("Trackers, animated GIFs & idle trimming"), icon:rowIcon(12323, "SpeedometerIcon"), arrow:true, onPress:go("BETTERCORD_PERFORMANCE")}) : null,
                sysOpen && Row ? el(Row, {key:"backup", label:tr("Backup and restore"), subLabel:backup.last ? backupAgo() : tr("Export or import all Bettercord settings."), icon:rowIcon(5973, "DownloadIcon"), arrow:true, onPress:go("BETTERCORD_BACKUP")}) : null,
                sysOpen && Row ? el(Row, {key:"lang", label:tr("Language"), subLabel:languageLabel(settings.language), icon:rowIcon(9628, "LanguageIcon"), arrow:true, onPress:go("BETTERCORD_LANGUAGE")}) : null,
                sysOpen && Row ? el(Row, {key:"copylog", label:tr("Copy diagnostic report"), subLabel:tr("Copies logs, crash info, and active patches for GitHub issues."), icon:rowIcon(5971, "CopyIcon"), onPress:() => debugLogExport(true)}) : null,
                sysOpen && Row ? el(Row, {key:"about", label:tr("About & Troubleshooting"), subLabel:tr("Version info, debug logging, crash screen, and links."), icon:rowIcon(5975, "CircleInformationIcon"), arrow:true, onPress:go("BETTERCORD_GENERAL")}) : null,
                Row ? el(Row, {key:"restart", label:tr("Restart Discord now"), subLabel:tr("Saves settings and cleanly reloads Bettercord."), icon:rowIcon(13157, "ArrowsUpDownIcon"), onPress:reopenDiscord}) : null)
        ].filter(Boolean));
    }

    function extensionsSummary() {
        const parts = [];
        if (features.customThemes && settings.customThemes) parts.push(tr("Custom themes"));
        if (features.amoledPreset && settings.amoledPreset) parts.push(tr("Theme gallery"));
        if (features.customWallpaper && settings.customWallpaper) parts.push(tr("Custom wallpaper"));
        if (features.materialYou && settings.materialYou) parts.push(tr("Material You"));
        if (features.nitroThemes && settings.nitroThemes) parts.push(tr("Nitro themes"));
        if (features.iconPacks && settings.iconPacks) parts.push(tr("Icon packs"));
        if (features.systemFont && settings.systemFont) parts.push(tr("Custom font"));
        if (features.systemEmoji && settings.systemEmoji) parts.push(tr("Custom emojis"));
        if (features.smoothAnimations && settings.smoothAnimations) parts.push(tr("Animation speed"));
        return parts.length ? parts.join(" \u00b7 ") : tr("Themes, wallpapers, icon packs, fonts & emojis");
    }

    function ExtensionsStudioPage() {
        useSettings();
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Switch = ui.TableSwitchRow;
        if (stackNavigation === undefined) stackNavigation = inspectedExport(1506, "useStackNavigation") || null;
        const nav = stackNavigation ? stackNavigation() : null;
        const go = key => () => { try { if (nav && typeof nav.navigate === "function") nav.navigate(key); } catch (e) { dlog("W", "nav", e); } };
        const extKeys = ["customThemes", "amoledPreset", "customWallpaper", "materialYou", "nitroThemes", "inAppBranding", "iconPacks", "appIcons", "systemFont", "systemEmoji", "smoothAnimations", "reduceAnimations", "hideUpsells", "hideCosmetics", "cleanComposer", "hideAnything"].filter(k => features[k]);
        const extOn = extKeys.filter(k => !!settings[k]).length;
        const extIcon = (id, name, color, active) => el(RN.View, {style:{width:34, height:34, borderRadius:10, alignItems:"center", justifyContent:"center", backgroundColor:color + (active ? "2e" : "18")}},
            el(bcIcon(id, name), {size:"xs", color}));
        const extRow = (featureKey, routeKey, title, hint, iconId, iconName, color) => {
            if (!features[featureKey] || !Row) return null;
            const on = !!settings[featureKey];
            return el(Row, {key:featureKey, label:tr(title), subLabel:tr(hint), icon:extIcon(iconId, iconName, color, on),
                trailing:el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                    el(RN.View, {style:{paddingHorizontal:7, paddingVertical:2, borderRadius:8, backgroundColor:on ? color + "28" : "#4e505838"}},
                        el(RN.Text, {style:{color:on ? color : "#949ba4", fontSize:10, fontWeight:"700"}}, on ? "ON" : "OFF")),
                    el(SubpageTrailing, {setting:featureKey, label:tr(title), open:go(routeKey)})),
                onPress:go(routeKey)});
        };
        const themesRows = [
            extRow("customThemes", "BETTERCORD_CUSTOMTHEMES", "Custom Themes", "Install Revenge, Vendetta, and Bunny JSON color themes from links.", 17540, "EyeDropperIcon", "#ec4899"),
            extRow("amoledPreset", "BETTERCORD_AMOLEDPRESET", "Theme Gallery & AMOLED", "6 built-in offline dark & OLED palettes with selectable accent colors.", 17540, "EyeDropperIcon", "#ec4899"),
            extRow("customWallpaper", "BETTERCORD_CUSTOMWALLPAPER", "Custom Wallpapers", "Device photo or URL wallpaper with blur, brightness, tint, and per-channel scope.", 6812, "ImageIcon", "#ec4899"),
            extRow("materialYou", "BETTERCORD_MATERIALYOU", "Material You Colors", "Dynamic wallpaper palette across light and dark modes.", 17445, "PaintPaletteIcon", "#ec4899"),
            features.nitroThemes && Switch ? switchRow(Switch, "nitroThemes", "Unlock Nitro Gradient Themes", "Use Discord's built-in gradient themes locally without Nitro.", extIcon(18032, "SparklesIcon", "#ec4899", !!settings.nitroThemes)) : null
        ].filter(Boolean);
        const iconsRows = [
            extRow("inAppBranding", "BETTERCORD_INAPPBRANDING", "Custom In-App Branding", "Customize Bettercord's Settings title, Hub wordmark, and composer placeholder.", 17445, "PaintPaletteIcon", "#a855f7"),
            extRow("iconPacks", "BETTERCORD_ICONPACKS", "Icon Packs", "Swap Discord's icons with community icon packs or custom packs.", 12325, "ImageSparkleIcon", "#a855f7"),
            features.appIcons && Switch ? switchRow(Switch, "appIcons", "Unlock App Icons", "Use any Discord launcher icon without Nitro.", extIcon(6831, "AppsIcon", "#a855f7", !!settings.appIcons)) : null
        ].filter(Boolean);
        const typeRows = [
            extRow("systemFont", "BETTERCORD_SYSTEMFONT", "Custom & System Fonts", "Use your phone's system font or import any .ttf/.otf font file.", 17868, "LettersIcon", "#38bdf8"),
            extRow("systemEmoji", "BETTERCORD_SYSTEMEMOJI", "Custom & System Emojis", "Use your phone's emojis or import an emoji font pack.", 15177, "ChatSmileIcon", "#38bdf8")
        ].filter(Boolean);
        const declutterRows = [
            extRow("smoothAnimations", "BETTERCORD_SMOOTHANIMATIONS", "Animation Speed & Smoothness", "Scale Discord's UI transition speeds from instant to snappy or silky smooth.", 12323, "SpeedometerIcon", "#22c55e"),
            extRow("reduceAnimations", "BETTERCORD_REDUCEANIMATIONS", "Reduce chat animations", "Disables heavy super reaction burst animations and custom typing animations.", 12323, "SpeedometerIcon", "#22c55e"),
            features.hideUpsells && Switch ? switchRow(Switch, "hideUpsells", "Hide Nitro & Shop Upsells", "Removes Nitro popups, Shop banners, and profile upsell cards.", extIcon(18032, "SparklesIcon", "#22c55e", !!settings.hideUpsells)) : null,
            extRow("hideCosmetics", "BETTERCORD_HIDECOSMETICS", "Hide Profile Cosmetics", "Hide avatar frames, profile effects, nameplates, and server tags.", 6984, "EyeSlashIcon", "#22c55e"),
            extRow("cleanComposer", "BETTERCORD_CLEANCOMPOSER", "Clean Chat Input Bar", "Hide Gift Nitro, Apps, or Voice Message buttons in chat.", 11534, "KeyboardIcon", "#22c55e"),
            extRow("hideAnything", "BETTERCORD_HIDEANYTHING", "Remove Anything", "Tap any button in Discord to hide it permanently.", 10653, "XLargeIcon", "#22c55e")
        ].filter(Boolean);
        const anyThemeAccent = extOn > 0;
        return settingsBody(ui, [
            el(ReloadBanner, {key:"reload"}),
            statusCard("hero", tr("{on} of {total} styling extensions active", {on:extOn, total:extKeys.length}) + " \u00b7 " + extensionsSummary(), {title:tr("Extensions & Styling Studio"), IconComponent:bcIcon(17445, "PaintPaletteIcon"), accent:anyThemeAccent}),
            themesRows.length ? el(Group, {key:"themes", title:tr("Themes & Colors")}, themesRows) : null,
            iconsRows.length ? el(Group, {key:"icons", title:tr("Icons & App Branding")}, iconsRows) : null,
            typeRows.length ? el(Group, {key:"type", title:tr("Typography & Emojis")}, typeRows) : null,
            declutterRows.length ? el(Group, {key:"declutter", title:tr("Motion & Interface Declutter")}, declutterRows) : null,
            footnote("note", "Every extension here stays synced with the Features list and your Backups.")
        ].filter(Boolean));
    }

    // HypeSquad, Custom idle, Pause invites, Fast delete channels, Mutual group DMs and Platform spoof (issue #129 and the
    // requests that came with it). HypeSquad and Pause invites are plain API calls; Custom idle swaps Discord's idle time
    // for a live value; Fast delete skips the channel delete alert and adds a row to the channel menu; Mutual group DMs adds
    // a line to profiles; Platform spoof changes the device the gateway sign-in (IDENTIFY) tells Discord about.
    const HYPESQUAD_HOUSES = [[1, 64, "#9c84ef"], [2, 128, "#f47b67"], [3, 256, "#45ddc0"]];
    function houseName(id) { return id === 1 ? tr("Bravery") : id === 2 ? tr("Brilliance") : tr("Balance"); }
    const hype = {house:undefined, busy:false};
    function hypeSquadCurrent() {
        const user = currentUser(), flags = user && (user.publicFlags != null ? user.publicFlags : user.public_flags != null ? user.public_flags : user.flags);
        if (typeof flags !== "number") return 0;
        for (let i = 0; i < HYPESQUAD_HOUSES.length; i++) if (flags & HYPESQUAD_HOUSES[i][1]) return HYPESQUAD_HOUSES[i][0];
        return 0;
    }
    function hypeSquadHouse() { return hype.house !== undefined ? hype.house : hypeSquadCurrent(); }
    // house 1 to 3 joins, 0 leaves.
    function hypeSquadJoin(house) {
        if (hype.busy || !enabled("hypeSquad")) return;
        hype.busy = true; notify("hypeSquad");
        const request = house ? httpCall("post", {url:"/hypesquad/online", body:{house_id:house}}) : httpCall("del", {url:"/hypesquad/online"});
        request.then(() => {
            hype.busy = false; hype.house = house; notify("hypeSquad"); haptic("IMPACT_LIGHT");
            reviewToast(reviewUI(), house ? "HypeSquad house changed" : "Left HypeSquad", bcIcon(6880, "CheckmarkLargeIcon"));
        }, () => {
            hype.busy = false; notify("hypeSquad");
            reviewToast(reviewUI(), "Couldn't change your HypeSquad house", bcIcon(8104, "WarningIcon"));
        });
    }
    function HypeSquadSettings() {
        useSettings("hypeSquad");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("hypeSquad"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, current = hypeSquadHouse(), Check = bcIcon(6880, "CheckmarkLargeIcon");
        const house = HYPESQUAD_HOUSES.find(entry => entry[0] === current);
        const dot = color => el(RN.View, {style:{width:24, height:24, borderRadius:12, backgroundColor:color}});
        const rows = Row ? HYPESQUAD_HOUSES.map(([id, , color]) => el(Row, {key:id, label:houseName(id), icon:dot(color), disabled:!on || hype.busy,
            trailing:id === current ? el(Check, {size:"md"}) : undefined, onPress:() => { if (id !== current) { haptic("SELECTION"); hypeSquadJoin(id); } }})) : [];
        const groups = [
            on ? null : offCard("status", bcIcon(14746, "HomeIcon"), "hypeSquad"),
            statusCard("now", house ? tr("You're in {house}.", {house:houseName(house[0])}) : "You're not in a HypeSquad house.", {IconComponent:bcIcon(14746, "HomeIcon")}),
            el(Group, {key:"houses", title:tr("Pick a house")}, rows),
            current ? el(Group, {key:"leave"}, actionRow(ui, "leave", "Leave HypeSquad", "You keep your account. Only the house badge goes.",
                () => confirmAction("Leave HypeSquad?", "Your house badge is removed from your profile.", "Leave", () => hypeSquadJoin(0)), !on || hype.busy, true, rowIcon(6941, "XSmallIcon"))) : null,
            footnote("note", "Discord limits how often you can change house, so a change may be refused for a while.")];
        return settingsBody(ui, groups);
    }
    // Custom idle: IdleStore (6144) reads Discord's IDLE_DURATION (1087) once, but compares against it on every check. An
    // object whose valueOf answers with the current choice makes that comparison live, with no restart.
    function customIdleValue(value) { const n = Math.round(Number(value)); return Number.isFinite(n) ? Math.max(0, Math.min(720, n)) : CUSTOM_IDLE_DEFAULT; }
    function customIdleMillis() {
        if (enabled("alwaysOnline")) { patchHit("alwaysOnline"); return Infinity; }
        if (!enabled("customIdle")) return CUSTOM_IDLE_DEFAULT * 60000;
        patchHit("customIdle");
        const minutes = customIdleValue(settings.customIdleMinutes);
        return minutes > 0 ? minutes * 60000 : Infinity;
    }
    function customIdleApply(exports) {
        if (!exports || exports.IDLE_DURATION === undefined) return exports;
        return replaceValue(exports, "IDLE_DURATION", {valueOf:customIdleMillis, toString:() => String(customIdleMillis())});
    }
    function CustomIdleSettings() {
        useSettings("customIdle");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("customIdle"), minutes = customIdleValue(settings.customIdleMinutes), Icon = bcIcon(15988, "UserClockIcon");
        const text = n => n === 0 ? tr("Never") : n >= 60 && n % 60 === 0 ? tr("{n} h", {n:n / 60}) : tr("{n} min", {n});
        const groups = [
            on ? null : offCard("status", Icon, "customIdle"),
            statusCard("now", minutes === 0 ? "Discord never sets you to Idle on its own." : pl(minutes, "Discord sets you to Idle after {n} minute without activity.",
                "Discord sets you to Idle after {n} minutes without activity."), {IconComponent:Icon}),
            el(PresetOrCustom, {key:"time", title:tr("Go idle after"), value:minutes, disabled:!on, placeholder:CUSTOM_IDLE_DEFAULT, min:1, max:720,
                inputLabel:tr("Minutes, {min} to {max}", {min:1, max:720}), format:text, presets:[10, 30, 60, 0].map(n => ({value:n, label:text(n)})),
                onChange:value => setSetting("customIdleMinutes", value), hint:tr("Discord's own time is 10 minutes.")}),
            footnote("note", "Opening Discord again sets you back to active.")];
        return settingsBody(ui, groups);
    }
    // Pause invites: the server icon's hold menu gets Pause invites (or Resume invites) for anyone who can manage the server.
    // Discord's own Safety menu only pauses for up to 24 hours (PUT /guilds/:id/incident-actions). This pauses with no end,
    // like Equicord's pauseInvitesForever: INVITES_DISABLED in the server's features, which stays until someone resumes.
    function pauseInvitesGuild(id) { return serverCall(serverStore(5115), "getGuild", id) || null; }
    function pauseInvitesFeatures(guild) {
        const feat = guild && guild.features;
        if (!feat) return [];
        if (Array.isArray(feat)) return feat.slice();
        try { return Array.from(feat); } catch (_) { return []; }
    }
    function pauseInvitesStamp(value) { return value instanceof Date ? value.getTime() : typeof value === "string" ? Date.parse(value) || 0 : 0; }
    function pauseInvitesPaused(guild) {
        const until = guild && guild.incidentsData && guild.incidentsData.invitesDisabledUntil;
        return pauseInvitesFeatures(guild).indexOf("INVITES_DISABLED") >= 0 || pauseInvitesStamp(until) > Date.now();
    }
    function pauseInvitesAllowed(guild) {
        const P = inspectedExport(1082, "Permissions"), perms = permissions || inspectedExport(5176, "default");
        try { return !!(guild && P && P.MANAGE_GUILD != null && perms && perms.can(P.MANAGE_GUILD, guild)); } catch (_) { return false; }
    }
    function pauseInvitesMenu(orig, self, args) {
        const items = orig.apply(self, args), guildId = args[0] == null ? null : String(args[0]);
        if (!enabled("pauseInvites") || !Array.isArray(items) || !guildId || !/^\d{17,20}$/.test(guildId)) return items;
        patchHit("pauseInvites");
        const guild = pauseInvitesGuild(guildId);
        if (!guild || !pauseInvitesAllowed(guild)) return items;
        const paused = pauseInvitesPaused(guild);
        return items.concat([{IconComponent:paused ? bcIcon(17257, "UndoIcon") : bcIcon(8931, "PauseIcon"), label:tr(paused ? "Resume invites" : "Pause invites"),
            action:() => pauseInvitesSet(guildId, !paused)}]);
    }
    // Pausing adds INVITES_DISABLED. Resuming removes it and also ends a timed pause from Discord's own menu, so one tap
    // always opens invites again. A pause on DMs is sent back as it is, so this never changes it.
    function pauseInvitesSet(guildId, pause) {
        const guild = pauseInvitesGuild(guildId);
        if (!guild) return;
        const features = pauseInvitesFeatures(guild).filter(f => f !== "INVITES_DISABLED");
        if (pause) features.push("INVITES_DISABLED");
        const calls = [httpCall("patch", {url:"/guilds/" + guildId, body:{features}})];
        const data = guild.incidentsData, timed = pauseInvitesStamp(data && data.invitesDisabledUntil) > Date.now();
        if (!pause && timed) {
            const dms = pauseInvitesStamp(data && data.dmsDisabledUntil);
            calls.push(httpCall("put", {url:"/guilds/" + guildId + "/incident-actions",
                body:{invites_disabled_until:null, dms_disabled_until:dms > Date.now() ? new Date(dms).toISOString() : null}}));
        }
        Promise.all(calls).then(() => {
            haptic("IMPACT_LIGHT"); reviewToast(reviewUI(), pause ? "Invites paused" : "Invites resumed", bcIcon(6880, "CheckmarkLargeIcon"));
        }, () => reviewToast(reviewUI(), "Couldn't change invites. Check that you can manage this server.", bcIcon(8104, "WarningIcon")));
    }
    // Fast delete channels: channel settings stops asking, and a channel's hold menu gets a Delete channel row.
    const FAST_DELETE_TITLES = ["8D8Rsb", "H7vTe2", "nEOg1N", "ifbXnL"];
    function fastDeleteAlert(popup) {
        const title = popup && popup.title;
        if (typeof title !== "string" || typeof popup.onConfirm !== "function" || !locale || !locale.intl || !locale.t) return false;
        return FAST_DELETE_TITLES.some(key => { const token = locale.t[key], label = token && locale.intl.string(token); return typeof label === "string" && label === title; });
    }
    function fastDeleteAllowed(channel) {
        if (!channel || !channel.guild_id || channel.type === 10 || channel.type === 11 || channel.type === 12) return false;
        const P = inspectedExport(1082, "Permissions"), perms = permissions || inspectedExport(5176, "default");
        try { return !!(P && P.MANAGE_CHANNELS != null && perms && perms.can(P.MANAGE_CHANNELS, channel)); } catch (_) { return false; }
    }
    const fastDeleteInner = sheetInnerHook(function (tree, props) {
        if (!enabled("fastDeleteChannels") || !settings.fastDeleteChannelsMenu || !React || !tree || !props) return tree;
        const channelId = props.channelId || props.channel && props.channel.id;
        if (!channelId) return tree;
        const channel = channelStore && typeof channelStore.getChannel === "function" ? channelStore.getChannel(String(channelId)) : null;
        if (!fastDeleteAllowed(channel)) return tree;
        return sheetAddRow(tree, props, "bettercord-delete-channel", tr("Delete channel"), bcIcon(5978, "TrashIcon"), () => fastDeleteChannel(channel),
            "ChannelLongPress-" + channelId, "danger");
    });
    function fastDeleteSheet(orig, self, args) { return fastDeleteInner(orig, self, args); }
    fastDeleteSheet._rowsFor = fastDeleteInner._rowsFor;
    function fastDeleteChannel(channel) {
        if (!channel || !channel.id) return;
        httpCall("del", {url:"/channels/" + channel.id}).then(() => { haptic("IMPACT_LIGHT"); reviewToast(reviewUI(), "Channel deleted", bcIcon(5978, "TrashIcon")); },
            () => reviewToast(reviewUI(), "Couldn't delete the channel", bcIcon(8104, "WarningIcon")));
    }
    function FastDeleteChannelsSettings() {
        useSettings("fastDeleteChannels");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("fastDeleteChannels"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const groups = [
            riskCard("risk", "Deletes channels immediately with no confirmation prompt. Channel deletion is permanent and cannot be undone."),
            on ? null : offCard("status", bcIcon(20588, "ChannelListIcon"), "fastDeleteChannels"),
            el(Group, {key:"opts", title:tr("Delete faster")},
                switchRow(Switch, "fastDeleteChannelsConfirm", "Skip the confirmation", "Channel settings deletes right away, without asking first.", rowIcon(6980, "CircleXIcon")),
                switchRow(Switch, "fastDeleteChannelsMenu", "Delete from the channel menu", "Hold a channel to delete it from its menu. Needs Manage Channels.", rowIcon(5978, "TrashIcon"))),
            footnote("note", "Threads and forum posts are always deleted the normal way.")];
        return settingsBody(ui, groups);
    }
    // View raw data (#141): hold a message, channel, thread, forum post, DM, server or role, or open a person's menu, to read
    // what Discord holds about it as formatted JSON and copy it. Everything comes from the stores Discord already filled, so
    // nothing is requested. Records (users, servers, roles) aren't plain objects, so rawValue turns them into JSON that can
    // never throw: Sets and Maps become lists and objects, dates ISO text, BigInts (permissions) text, loops and functions
    // are left out. Email and phone number are left out of everything unless you turn that off.
    const RAW_DEPTH = 10, RAW_ITEMS = 1000, RAW_SHOWN = 60000, RAW_CONTACT = /^(email|phone)$/;
    let viewRawRole = null;
    function rawId(id) { return typeof id === "string" && /^\d{17,20}$/.test(id); }
    function rawValue(value, ctx, depth) {
        if (value === null) return null;
        switch (typeof value) {
            case "string": case "boolean": return value;
            case "number": return Number.isFinite(value) ? value : String(value);
            case "bigint": return String(value);
            case "undefined": case "function": case "symbol": return undefined;
        }
        if (value instanceof Date) { const time = value.getTime(); return Number.isFinite(time) ? value.toISOString() : null; }
        if (ctx.stack.indexOf(value) >= 0) return "[Circular]";
        if (depth >= RAW_DEPTH) return "[Too deep]";
        ctx.stack.push(value);
        try {
            let source = value;
            if (value instanceof Set) source = Array.from(value);
            else if (value instanceof Map) { source = {}; value.forEach((item, key) => { source[String(key)] = item; }); }
            else if (typeof value.toJS === "function") { try { const js = value.toJS(); if (js && typeof js === "object") source = js; } catch (_) { void _; } }
            if (Array.isArray(source)) {
                const list = [];
                for (let i = 0; i < source.length && i < RAW_ITEMS; i++) { const item = rawValue(source[i], ctx, depth + 1); list.push(item === undefined ? null : item); }
                if (source.length > RAW_ITEMS) list.push("\u2026 " + (source.length - RAW_ITEMS) + " more");
                return list;
            }
            const out = {}, keys = Object.keys(source);
            for (let i = 0; i < keys.length && i < RAW_ITEMS; i++) {
                const key = keys[i];
                if (ctx.hide && RAW_CONTACT.test(key)) { ctx.removed++; continue; }
                let item;
                try { item = rawValue(source[key], ctx, depth + 1); } catch (_) { item = undefined; }
                if (item !== undefined) out[key] = item;
            }
            return out;
        } finally { ctx.stack.pop(); }
    }
    // What the viewer shows: the kind (its name and icon), a title, the id, and the JSON text. null when Discord has nothing.
    function rawKind(channel) {
        const type = channel && channel.type;
        if (type === 1) return {label:tr("Direct message"), icon:[12436, "UserIcon"]};
        if (type === 3) return {label:tr("Group DM"), icon:[6814, "GroupIcon"]};
        if (type === 10 || type === 11 || type === 12) {
            const parent = serverCall(serverStore(5093), "getChannel", channel.parent_id);
            return parent && (parent.type === 15 || parent.type === 16) ? {label:tr("Forum post"), icon:[6813, "ForumIcon"]} : {label:tr("Thread"), icon:[6798, "ThreadIcon"]};
        }
        return type === 15 || type === 16 ? {label:tr("Channel"), icon:[6813, "ForumIcon"]} : {label:tr("Channel"), icon:[17968, "HashmarkIcon"]};
    }
    // A role's own color as #rrggbb (roles with no color are 0), so its badge in the viewer can wear it.
    function rawColor(role) {
        const value = role && (typeof role.color === "number" ? role.color : parseInt(role.color, 10));
        return Number.isFinite(value) && value > 0 && value <= 0xffffff ? "#" + ("000000" + value.toString(16)).slice(-6) : null;
    }
    function rawSnapshot(spec) {
        const ctx = {hide:!!settings.viewRawHideContact, removed:0, stack:[]};
        let data, title = "", kind, content = null, accent = null;
        if (spec.kind === "message") {
            const message = spec.message;
            if (!message) return null;
            data = rawValue(message, ctx, 0);
            kind = {label:tr("Message"), icon:[6796, "ChatIcon"]};
            title = message.author && (message.author.globalName || message.author.username) || "";
            content = typeof message.content === "string" ? message.content : "";
        } else if (spec.kind === "channel") {
            const channel = serverCall(serverStore(5093), "getChannel", spec.id);
            if (!channel) return null;
            data = rawValue(channel, ctx, 0);
            kind = rawKind(channel);
            title = channel.name ? String(channel.name) : mutualGroupName(channel);
        } else if (spec.kind === "server") {
            const guild = serverCall(serverStore(5115), "getGuild", spec.id);
            if (!guild) return null;
            data = rawValue(guild, ctx, 0);
            kind = {label:tr("Server"), icon:[10799, "ServerIcon"]};
            title = guild.name ? String(guild.name) : "";
        } else if (spec.kind === "user") {
            const user = serverCall(serverStore(1389), "getUser", spec.id);
            if (!user) return null;
            data = rawValue(user, ctx, 0);
            // In a server, what the server holds about them (nickname, roles, join date) follows the person's own data.
            const member = spec.guildId ? serverCall(serverStore(5156), "getMember", spec.guildId, spec.id) : null;
            if (member && data && typeof data === "object") data.member = rawValue(member, ctx, 1);
            kind = {label:tr("User"), icon:[12436, "UserIcon"]};
            title = user.globalName || user.username || "";
        } else if (spec.kind === "role") {
            const role = (spec.guildId ? serverCall(serverStore(5150), "getRole", spec.guildId, spec.id) : null) || spec.role;
            if (!role) return null;
            data = rawValue(role, ctx, 0);
            kind = {label:tr("Role"), icon:[9235, "ShieldUserIcon"]};
            title = role.name ? String(role.name) : "";
            accent = rawColor(role);
        } else return null;
        let json = "";
        try { json = JSON.stringify(data, null, 2) || ""; } catch (_) { json = ""; }
        if (!json) return null;
        return {kind, title, accent, id:spec.id || (spec.message && String(spec.message.id)) || "", json, content, removed:ctx.removed};
    }
    const VIEW_RAW_DARK = {card:{backgroundColor:"#1e1f22", borderRadius:16, borderWidth:1, borderColor:"#ffffff14", overflow:"hidden"},
        pad:{paddingHorizontal:14, paddingVertical:12}, code:{fontFamily:"monospace", fontSize:12, lineHeight:18, color:"#dbdee1"},
        empty:{fontSize:14, color:"#949ba4"}, badge:{width:44, height:44, borderRadius:22, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f229"}, badgeIcon:{color:"#94a8ff"}};
    function useViewRawStyles() {
        return useThemed("viewRaw", c => ({card:cloneRecord(VIEW_RAW_DARK.card, {backgroundColor:c.BACKGROUND_BASE_LOWER, borderColor:c.BORDER_SUBTLE}),
            pad:VIEW_RAW_DARK.pad, code:cloneRecord(VIEW_RAW_DARK.code, {color:c.TEXT_DEFAULT}), empty:cloneRecord(VIEW_RAW_DARK.empty, {color:c.TEXT_MUTED}),
            badge:VIEW_RAW_DARK.badge, badgeIcon:{color:c.TEXT_BRAND || VIEW_RAW_DARK.badgeIcon.color}}), VIEW_RAW_DARK);
    }
    function ViewRawSheet(props) {
        useSettings("viewRaw");
        useLanguage();
        const ui = reviewUI(), spec = props.spec, s = useViewRawStyles();
        const snap = React.useMemo(() => rawSnapshot(spec), [spec]);
        const [tab, setTab] = React.useState("data");
        const header = ui.Header ? el(ui.Header, {title:tr("Raw data"), trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, props.sheetKey)}) : undefined}) : undefined;
        const Sheet = ui.ActionSheet || RN.View;
        if (!snap) return el(Sheet, {header}, el(RN.View, {style:{padding:24}},
            serverText(tr("Nothing to show right now."), "text-md/medium", "text-muted", {color:"#949ba4", fontSize:16})));
        const Button = inspectedExport(5776, "Button"), Press = RN.Pressable || RN.View, Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const showContent = snap.content !== null && tab === "content", text = showContent ? snap.content : snap.json;
        const shown = text.length > RAW_SHOWN ? text.slice(0, RAW_SHOWN) : text, wrap = !!settings.viewRawWrap;
        // The sheet scrolls through react-native-gesture-handler, which takes every pan from React Native's own ScrollView,
        // so with wrapping off the lines couldn't be scrolled sideways (#145). Gesture handler's ScrollView takes part.
        const SideScroll = inspectedExport(7149, "LegacyScrollView") || RN.ScrollView;
        const copy = () => { if (showContent) serverCopy(snap.content, "Raw content copied"); else serverCopy(snap.json, "Raw data copied"); };
        const copyLabel = showContent ? tr("Copy raw content") : tr("Copy raw data"), empty = showContent && !snap.content;
        const Icon = bcIcon(snap.kind.icon[0], snap.kind.icon[1]);
        const hero = el(RN.View, {key:"hero", style:{flexDirection:"row", alignItems:"center", gap:14, paddingHorizontal:4}},
            el(RN.View, {style:snap.accent ? [s.badge, {backgroundColor:snap.accent + "29"}] : s.badge}, el(Icon, {size:"md", color:snap.accent || s.badgeIcon.color})),
            el(RN.View, {style:{flex:1, gap:2}},
                serverText(snap.title || snap.kind.label, "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}, {numberOfLines:1}),
                serverText(snap.kind.label + " \u00b7 " + snap.id, "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:13}, {selectable:true})));
        const code = empty ? el(RN.Text, {style:[s.empty, {padding:14}]}, tr("This message has no text.")) :
            wrap ? el(RN.View, {style:s.pad}, el(RN.Text, {selectable:true, style:s.code}, shown)) :
            el(SideScroll, {horizontal:true, nestedScrollEnabled:true, showsHorizontalScrollIndicator:true, contentContainerStyle:{flexGrow:1}},
                el(RN.View, {style:s.pad}, el(RN.Text, {selectable:true, style:s.code}, shown)));
        const copyButton = Button ? el(Button, {key:"copy", text:copyLabel, size:"lg", variant:"primary", grow:true, disabled:empty, onPress:copy}) :
            el(Press, {key:"copy", onPress:empty ? undefined : copy, accessibilityRole:"button", accessibilityLabel:copyLabel,
                style:{padding:14, borderRadius:24, alignItems:"center", backgroundColor:"#5865f2", opacity:empty ? 0.5 : 1}},
                el(RN.Text, {style:{color:"#ffffff", fontWeight:"600"}}, copyLabel));
        const notes = [snap.removed && !showContent ? tr("Email and phone number are left out.") : null,
            text.length > RAW_SHOWN ? tr("Too long to show in full. Copy has everything.") : null].filter(Boolean);
        const body = [hero,
            snap.content !== null ? bettercordSegmented({key:"viewRawTabs", value:tab, onChange:setTab,
                items:[{value:"data", label:tr("Raw data")}, {value:"content", label:tr("Raw content")}]}) : null,
            el(RN.View, {key:"code", style:s.card}, code),
            notes.length ? el(RN.View, {key:"notes", style:{paddingHorizontal:4, gap:2}}, notes.map(note => serverText(note, "text-xs/medium", "text-muted", {color:"#949ba4", fontSize:12}, {key:note}))) : null,
            copyButton,
            Switch ? el(Group, {key:"view"}, switchRow(Switch, "viewRawWrap", "Wrap lines", "Long lines wrap instead of scrolling sideways.", rowIcon(6805, "TextIcon"))) : null];
        const content = el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:16}}, body.filter(Boolean));
        const Scroll = inspectedExport(6996, "BottomSheetScrollView");
        return Scroll ? el(Sheet, {header, scrollable:true}, el(Scroll, null, content)) :
            el(Sheet, {header}, RN.ScrollView ? el(RN.ScrollView, null, content) : content);
    }
    function openViewRaw(spec) {
        if (!enabled("viewRaw") || !React || !RN || !spec) return;
        const ui = reviewUI();
        if (!ui.ActionSheet || typeof ui.showSheet !== "function") { reviewToast(ui, "The raw data viewer is unavailable right now.", bcIcon(6980, "CircleXIcon")); return; }
        const key = "BettercordViewRaw:" + spec.kind + ":" + (spec.id || spec.message && spec.message.id);
        try { ui.showSheet({key, content:el(ViewRawSheet, {spec, sheetKey:key}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    // Message menu row.
    function viewRawMessageSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("viewRaw") || !settings.viewRawMessages || !React || !tree || !message || !message.id) return tree;
        patchHit("viewRaw");
        return sheetAddRow(tree, props, "bettercord-view-raw", tr("View raw data"), bcIcon(10984, "FileIcon"), () => openViewRaw({kind:"message", message}));
    }
    // Channel, thread and forum post menus (the same shape; only the sheet's key differs).
    function viewRawChannelHook(sheetKey) {
        return sheetInnerHook(function (tree, props) {
            if (!enabled("viewRaw") || !settings.viewRawChannels || !React || !tree || !props) return tree;
            const channel = props.channel || props.thread || props.post;
            const id = String(props.channelId || channel && channel.id || "");
            if (!rawId(id)) return tree;
            return sheetAddRow(tree, props, "bettercord-view-raw", tr("View raw data"), bcIcon(10984, "FileIcon"), () => openViewRaw({kind:"channel", id}), sheetKey(id));
        });
    }
    const viewRawChannelMenu = viewRawChannelHook(id => "ChannelLongPress-" + id);
    const viewRawThreadMenu = viewRawChannelHook(() => "ThreadLongPressActionSheet");
    const viewRawPostMenu = viewRawChannelHook(() => "ForumPostLongPressActionSheet");
    // The server icon's menu: after Discord's own rows and Bettercord's.
    function viewRawServerMenu(orig, self, args) {
        const items = orig.apply(self, args), guildId = args[0] == null ? null : String(args[0]);
        if (!enabled("viewRaw") || !settings.viewRawServers || !Array.isArray(items) || !rawId(guildId)) return items;
        return items.concat([{IconComponent:bcIcon(10984, "FileIcon"), label:tr("View raw data"), action:() => openViewRaw({kind:"server", id:guildId})}]);
    }
    // A person's ⋯ menu. The row goes in its own group, above the one with Block and Report when there is one.
    function viewRawProfileMenu(orig, self, args) {
        const rendered = orig.apply(self, args), props = args[0];
        if (!enabled("viewRaw") || !settings.viewRawPeople || !React || !rendered || !props) return rendered;
        const userId = String(props.userId || props.user && props.user.id || ""), guildId = props.guildId ? String(props.guildId) : "";
        const Menu = inspectedExport(10052, "ContextMenu");
        if (!Menu || !rawId(userId)) return rendered;
        const item = {label:tr("View raw data"), bettercordRaw:true, action:() => later(() => openViewRaw({kind:"user", id:userId, guildId:rawId(guildId) ? guildId : ""}), 60)};
        return cloneTree(rendered, (node, nodeProps) => {
            if (node.type !== Menu || !Array.isArray(nodeProps.items) || nodeProps.items.some(entry => entry && entry.bettercordRaw)) return nodeProps;
            const items = nodeProps.items, last = items[items.length - 1];
            const danger = Array.isArray(last) && last.some(entry => entry && (entry.variant === "destructive" || entry.variant === "danger"));
            const grouped = items.some(Array.isArray);
            const next = !grouped ? items.concat([item]) : danger ? items.slice(0, -1).concat([[item], last]) : items.concat([[item]]);
            return cloneRecord(nodeProps, {items:next});
        }, 0);
    }
    // Roles: a role on a profile opens its own little menu when you hold it (Copy ID), drawn by showSimpleActionSheet (7167).
    // The role isn't in what that menu is given, so the role chip's long press is wrapped to say which role it was for
    // while Discord's own handler runs, and the menu gets a View raw data option for that role.
    const viewRawTypes = new WeakMap();
    function viewRawType(type, make) {
        let wrapped = viewRawTypes.get(type);
        if (!wrapped) { wrapped = make(type); viewRawTypes.set(type, wrapped); }
        return wrapped;
    }
    function viewRawSwap(node, match, make, depth) {
        if (!node || typeof node !== "object" || depth > 12) return node;
        if (Array.isArray(node)) {
            let list = node;
            for (let i = 0; i < node.length; i++) { const next = viewRawSwap(node[i], match, make, depth + 1); if (next !== node[i]) { if (list === node) list = node.slice(); list[i] = next; } }
            return list;
        }
        const props = node.props;
        if (!props) return node;
        if (typeof node.type === "function" && !isClassComponent(node.type) && match(props)) return React.createElement(viewRawType(node.type, make), cloneRecord(props, {key:node.key}));
        const children = props.children;
        if (children == null || typeof children !== "object") return node;
        const next = viewRawSwap(children, match, make, depth + 1);
        return next === children ? node : React.cloneElement(node, {children:next});
    }
    function viewRawRoleItem(type) {
        if (isClassComponent(type)) return type;
        return function ViewRawRoleItem(props) {
            const out = isClassComponent(type) ? React.createElement(type, props) : type(props), role = props && props.role;
            if (!out || !role || typeof role !== "object") return out;
            const openRaw = function () {
                haptic("IMPACT_LIGHT");
                const id = String(role.id), guildId = props.guildId ? String(props.guildId) : "";
                openViewRaw({kind:"role", id, guildId:rawId(guildId) ? guildId : "", role});
            };
            let done = false;
            const tree = cloneTree(out, (node, nodeProps) => {
                if (done || !("onLongPress" in nodeProps) || !("onPress" in nodeProps)) return nodeProps;
                done = true;
                const press = nodeProps.onLongPress;
                if (typeof press !== "function") return cloneRecord(nodeProps, {onLongPress:openRaw});
                return cloneRecord(nodeProps, {onLongPress:function () {
                    viewRawRole = {guildId:props.guildId, role};
                    try { return press.apply(this, arguments); } finally { viewRawRole = null; }
                }});
            }, 0);
            if (done) return tree;
            // Without Developer Mode, Discord draws the chip with no press handlers at all (it is not even a pressable), so there is
            // nothing to hook. The chip gets a pressable around it that only listens for the hold; a plain tap still falls through.
            if (!RN || !RN.Pressable) return out;
            // Discord's own chip pressable (the one Developer Mode uses) is swapped in for the plain view, with its style and
            // content, so holding a role shows the same pressed highlight.
            const Highlight = inspectedExport(6866, "PressableHighlight");
            if (Highlight && out && typeof out === "object" && out.props && (out.type === RN.View || typeof out.type === "string")) {
                return el(Highlight, {onLongPress:openRaw, accessibilityRole:"button", style:out.props.style}, out.props.children);
            }
            return el(RN.Pressable, {onLongPress:openRaw, delayLongPress:350, accessible:false, style:state => state && state.pressed ? {opacity:0.6} : null}, out);
        };
    }
    function viewRawRoleList(type) {
        if (isClassComponent(type)) return type;
        return function ViewRawRoleList(props) {
            if (isClassComponent(type)) return React.createElement(type, props);
            return viewRawSwap(type(props), p => !!p.role && typeof p.role === "object" && typeof p.role.id === "string" && "guildId" in p, viewRawRoleItem, 0);
        };
    }
    function viewRawRolesCard(orig, self, args) {
        const rendered = orig.apply(self, args);
        if (!enabled("viewRaw") || !settings.viewRawRoles || !React || !rendered) return rendered;
        return viewRawSwap(rendered, p => "guildMemberRoleIds" in p, viewRawRoleList, 0);
    }
    function viewRawSimpleSheet(orig, self, args) {
        const ctx = viewRawRole, params = args[0];
        if (!ctx || !params || params.key !== "RoleItem" || !Array.isArray(params.options) || !enabled("viewRaw") || !settings.viewRawRoles) return orig.apply(self, args);
        viewRawRole = null;
        const id = String(ctx.role.id), guildId = ctx.guildId ? String(ctx.guildId) : "";
        const option = {label:tr("View raw data"), icon:params.options.some(o => o && o.icon) ? bcIcon(10984, "FileIcon") : undefined, onPress:() => later(() => openViewRaw({kind:"role", id, guildId:rawId(guildId) ? guildId : "", role:ctx.role}), 60)};
        const next = Array.from(args);
        next[0] = cloneRecord(params, {options:params.options.concat([option])});
        return orig.apply(self, next);
    }
    const VIEW_RAW_SAMPLE = "{\n  \"id\": \"1234567890123456789\",\n  \"type\": 0,\n  \"content\": \"Hello!\",\n  \"author\": {\n    \"username\": \"sam\",\n    \"globalName\": \"Sam\"\n  }\n}";
    function ViewRawSettings() {
        useSettings("viewRaw");
        useLanguage();
        const ui = reviewUI(), s = useViewRawStyles();
        if (!React || !RN) return null;
        const on = enabled("viewRaw"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const groups = [
            on ? null : offCard("status", bcIcon(10984, "FileIcon"), "viewRaw"),
            el(RN.View, {key:"preview", style:[s.card, {opacity:on ? 1 : 0.5}], pointerEvents:"none"},
                el(RN.View, {style:s.pad}, el(RN.Text, {style:s.code}, VIEW_RAW_SAMPLE))),
            el(Group, {key:"where", title:tr("Where to show it")},
                switchRow(Switch, "viewRawMessages", "Messages", "In the menu when you hold a message.", rowIcon(6796, "ChatIcon")),
                switchRow(Switch, "viewRawChannels", "Channels", "In the menu for channels, threads, forum posts and DMs.", rowIcon(20588, "ChannelListIcon")),
                switchRow(Switch, "viewRawServers", "Servers", "In the menu when you hold a server's icon.", rowIcon(10799, "ServerIcon")),
                switchRow(Switch, "viewRawPeople", "People", "In the \u22ef menu on a profile.", rowIcon(12436, "UserIcon")),
                switchRow(Switch, "viewRawRoles", "Roles", "In the menu when you hold a role on a profile.", rowIcon(9235, "ShieldUserIcon"))),
            el(Group, {key:"viewer", title:tr("Viewer")},
                switchRow(Switch, "viewRawHideContact", "Leave out email and phone", "Hides them from a person's raw data. Yours too.", rowIcon(14679, "ShieldLockIcon")),
                switchRow(Switch, "viewRawWrap", "Wrap lines", "Long lines wrap instead of scrolling sideways.", rowIcon(6805, "TextIcon")))];
        return settingsBody(ui, groups);
    }
    // Mutual group DMs: a line under a profile's mutual servers and friends, and a list of the group DMs you share.
    const MUTUAL_GROUPS_SHEET = "BettercordMutualGroups";
    function mutualGroupList(userId) {
        let list = [];
        try { list = channelStore && typeof channelStore.getSortedPrivateChannels === "function" ? channelStore.getSortedPrivateChannels() : []; } catch (_) { list = []; }
        return Array.isArray(list) ? list.filter(channel => channel && channel.type === 3 && Array.isArray(channel.recipients) && channel.recipients.indexOf(userId) >= 0) : [];
    }
    function mutualGroupName(channel) {
        if (channel.name) return String(channel.name);
        const names = (channel.recipients || []).map(id => { const user = userStore && userStore.getUser(id); return user && (user.globalName || user.username); }).filter(Boolean);
        return names.length ? names.join(", ") : tr("Group DM");
    }
    function mutualGroupsRow(orig, self, args) {
        const result = orig.apply(self, args);
        if (!enabled("mutualGroupDMs") || !React || !RN) return result;
        patchHit("mutualGroupDMs");
        const user = args[0] && args[0].user, me = currentUser();
        if (!user || !user.id || me && user.id === me.id) return result;
        const count = mutualGroupList(user.id).length;
        return count ? el(React.Fragment, null, result, el(MutualGroupsRow, {key:"bettercord-mutual-groups", userId:user.id, count})) : result;
    }
    function MutualGroupsRow(props) {
        const Text = inspectedExport(5762, "Text"), Press = RN.Pressable || RN.TouchableOpacity || RN.View, Icon = bcIcon(6814, "GroupIcon"), Chevron = bcIcon(7720, "ChevronSmallRightIcon");
        const label = pl(props.count, "{n} mutual group DM", "{n} mutual group DMs");
        return el(Press, {onPress:() => { haptic("SELECTION"); mutualGroupsOpen(props.userId); }, accessibilityRole:"button", accessibilityLabel:label,
            style:{flexDirection:"row", alignItems:"center", gap:6, paddingVertical:8}},
            el(Icon, {size:"xs"}), Text ? el(Text, {variant:"text-sm/medium", color:"text-default"}, label) : el(RN.Text, {style:{color:"#dbdee1", fontSize:14}}, label), el(Chevron, {size:"xs"}));
    }
    function mutualGroupsOpen(userId) {
        const ui = reviewUI();
        if (!enabled("mutualGroupDMs") || typeof ui.showSheet !== "function") return;
        try { ui.showSheet({key:MUTUAL_GROUPS_SHEET, content:el(MutualGroupsSheet, {userId}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    function mutualGroupGo(channelId) {
        const ui = reviewUI();
        try { if (ui.sheets && typeof ui.sheets.hideAllActionSheets === "function") ui.sheets.hideAllActionSheets(); } catch (_) { void _; }
        const go = inspectedExport(1099, "transitionTo");
        if (typeof go === "function") later(() => { try { go("/channels/@me/" + channelId); } catch (_) { void _; } }, 250);
    }
    function MutualGroupsSheet(props) {
        useSettings("mutualGroupDMs");
        useLanguage();
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const close = () => hideReviewSheet(ui, MUTUAL_GROUPS_SHEET);
        const header = ui.Header ? el(ui.Header, {title:tr("Mutual group DMs"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        const rows = Row ? mutualGroupList(props.userId).map(channel => el(Row, {key:channel.id, label:mutualGroupName(channel), arrow:true, icon:rowIcon(6814, "GroupIcon"),
            subLabel:pl((channel.recipients || []).length + 1, "{n} member", "{n} members"), onPress:() => { haptic("SELECTION"); mutualGroupGo(channel.id); }})) : [];
        const content = el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:16}}, rows.length ? el(Group, {key:"list"}, rows) :
            footnote("none", "You don't share any group DMs."));
        return serverEditScroll(ui, header, content);
    }
    // Platform & device spoof (#46 by @ilickft): spoofs Gateway IDENTIFY (#16119) and REST X-Super-Properties (#1350 + #20824)
    // with mobile/desktop presets or sanitized custom JSON overrides, plus live Gateway session reset without cold restart.
    const platformSpoof = {hooked:false, applied:undefined, socket:null, superMod:null, origSuper:null, origB64:null, apiCfg:null};
    const SPOOF_KEYS = new Set(["os", "browser", "device", "os_version", "browser_version", "browser_user_agent",
        "client_version", "client_build_number", "native_build_number", "release_channel", "system_locale",
        "os_arch", "app_arch", "has_client_mods", "client_event_source"]);
    function platformSpoofParseCustom(rawText) {
        const raw = typeof rawText === "string" ? rawText.trim() : "";
        if (!raw) return null;
        const parsed = safeJsonParse(raw, null);
        if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) return null;
        const out = Object.create(null), keys = Object.keys(parsed);
        let count = 0;
        for (let i = 0; i < keys.length; i++) {
            const rawKey = keys[i];
            if (rawKey === "__proto__" || rawKey === "constructor" || rawKey === "prototype") continue;
            const k = rawKey === "$os" ? "os" : rawKey === "$browser" ? "browser" : rawKey === "$device" ? "device" : rawKey;
            if (!SPOOF_KEYS.has(k)) continue;
            const val = parsed[rawKey];
            if (typeof val === "string") out[k] = val.slice(0, 256);
            else if (typeof val === "number" && Number.isFinite(val)) out[k] = val;
            else if (typeof val === "boolean") out[k] = val;
            else if (val === null && k === "client_event_source") out[k] = null;
            else continue;
            count++;
        }
        return count ? out : null;
    }
    function platformSpoofSignature() {
        const dev = enabled("platformSpoof") ? (settings.platformSpoofDevice || "desktop") : "";
        return dev ? (dev === "custom" ? "custom:" + (settings.platformSpoofCustomJson || "") : dev) : "";
    }
    function platformSpoofProperties(kind, base, customJson) {
        const src = base && typeof base === "object" ? base : {};
        const keep = {};
        if (src.client_launch_id !== undefined) keep.client_launch_id = src.client_launch_id;
        if (src.client_heartbeat_session_id !== undefined) keep.client_heartbeat_session_id = src.client_heartbeat_session_id;
        const locale = src.system_locale || questLocale();
        const mobileBuild = typeof src.client_build_number === "number" ? src.client_build_number : 359020;
        const mobileVer = src.client_version || DISCORD_VERSION;
        if (kind === "web") return Object.assign({os:"Windows", browser:"Chrome", device:"", system_locale:locale, has_client_mods:false,
            browser_user_agent:"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + QUEST_DESKTOP.chrome + " Safari/537.36",
            browser_version:QUEST_DESKTOP.chrome, os_version:"10", referrer:"", referring_domain:"", referrer_current:"", referring_domain_current:"", release_channel:"stable",
            client_build_number:QUEST_DESKTOP.build, client_event_source:null}, keep);
        if (kind === "console") return Object.assign({os:"Xbox", browser:"Discord Embedded", device:"", system_locale:locale, has_client_mods:false, release_channel:"stable",
            client_build_number:QUEST_DESKTOP.build, client_event_source:null}, keep);
        if (kind === "s24") return Object.assign({os:"Android", browser:"Discord Android", device:"SM-S921B", os_version:"15",
            client_version:mobileVer, client_build_number:mobileBuild, release_channel:"googleRelease", system_locale:locale, client_event_source:null}, keep);
        if (kind === "pixel") return Object.assign({os:"Android", browser:"Discord Android", device:"Pixel 9 Pro", os_version:"15",
            client_version:mobileVer, client_build_number:mobileBuild, release_channel:"googleRelease", system_locale:locale, client_event_source:null}, keep);
        if (kind === "ios") return Object.assign({os:"iOS", browser:"Discord iOS", device:"iPhone17,1", os_version:"18.3",
            client_version:mobileVer, client_build_number:mobileBuild, release_channel:"stable", system_locale:locale, client_event_source:null}, keep);
        if (kind === "custom") {
            const fallback = Object.assign({os:src.os || "Android", browser:src.browser || "Discord Android", device:src.device || "",
                os_version:src.os_version || "15", client_version:mobileVer, client_build_number:mobileBuild, system_locale:locale}, src, keep);
            const overrides = platformSpoofParseCustom(customJson !== undefined ? customJson : settings.platformSpoofCustomJson);
            return overrides ? Object.assign(fallback, overrides) : fallback;
        }
        return Object.assign({os:"Windows", browser:"Discord Client", release_channel:"stable", client_version:QUEST_DESKTOP.version, os_version:QUEST_DESKTOP.osVersion,
            os_arch:"x64", app_arch:"x64", system_locale:locale, has_client_mods:false, browser_user_agent:QUEST_DESKTOP_UA, browser_version:QUEST_DESKTOP.electron,
            os_sdk_version:QUEST_DESKTOP.osSdk, client_build_number:QUEST_DESKTOP.build, native_build_number:QUEST_DESKTOP.native, client_event_source:null}, keep);
    }
    function platformSpoofCurrentProps(base) {
        const kind = settings.platformSpoofDevice || "desktop";
        return platformSpoofProperties(kind, base, settings.platformSpoofCustomJson);
    }
    function platformSpoofResult(result) {
        platformSpoof.applied = platformSpoofSignature();
        if (!enabled("platformSpoof") || !result || typeof result !== "object" || !result.properties || typeof result.properties !== "object") return result;
        patchHit("platformSpoof");
        return cloneRecord(result, {properties:platformSpoofCurrentProps(result.properties)});
    }
    function platformSpoofHook(exports) {
        const socket = exports && exports.socket;
        if (!socket || typeof socket.handleIdentify !== "function") return exports;
        platformSpoof.socket = socket;
        if (platformSpoof.hooked) return exports;
        platformSpoof.hooked = true;
        const orig = socket.handleIdentify;
        replaceValue(socket, "handleIdentify", function () {
            const result = orig.apply(this, arguments);
            try { return result && typeof result.then === "function" ? result.then(platformSpoofResult) : platformSpoofResult(result); } catch (_) { return result; }
        });
        return exports;
    }
    function platformSpoofSuperHook(exports) {
        if (!exports || typeof exports !== "object") return exports;
        if (typeof exports.getSuperProperties === "function" && !platformSpoof.origSuper) {
            platformSpoof.origSuper = exports.getSuperProperties.bind(exports);
            exports = hookExport(exports, "getSuperProperties", (orig, self, args) => {
                const res = orig.apply(self, args);
                if (!enabled("platformSpoof") || !res || typeof res !== "object") return res;
                patchHit("platformSpoof");
                return platformSpoofCurrentProps(res);
            });
        }
        if (typeof exports.getSuperPropertiesBase64 === "function" && !platformSpoof.origB64) {
            platformSpoof.origB64 = exports.getSuperPropertiesBase64.bind(exports);
            exports = hookExport(exports, "getSuperPropertiesBase64", (orig, self, args) => {
                if (!enabled("platformSpoof")) return orig.apply(self, args);
                const raw = platformSpoof.origSuper ? platformSpoof.origSuper() : null;
                patchHit("platformSpoof");
                return questBase64(JSON.stringify(platformSpoofCurrentProps(raw || {})));
            });
        }
        for (const [fnName, propName] of [["getOS", "os"], ["getBrowser", "browser"], ["getDevice", "device"]]) {
            if (typeof exports[fnName] !== "function") continue;
            exports = hookExport(exports, fnName, (orig, self, args) => {
                if (!enabled("platformSpoof")) return orig.apply(self, args);
                const raw = platformSpoof.origSuper ? platformSpoof.origSuper() : null;
                return platformSpoofCurrentProps(raw || {})[propName] || orig.apply(self, args);
            });
        }
        platformSpoof.superMod = exports;
        later(platformSpoofSyncRest, 0);
        return exports;
    }
    function platformSpoofApiCfgHook(exports) {
        if (exports && exports.default) {
            platformSpoof.apiCfg = exports.default;
            later(platformSpoofSyncRest, 0);
        }
        return exports;
    }
    function platformSpoofSyncRest() {
        try {
            const sup = platformSpoof.superMod || inspectedExport(1351);
            if (sup && typeof sup.extendSuperProperties === "function") sup.extendSuperProperties({});
        } catch (_) { void _; }
        try {
            const mgr = platformSpoof.apiCfg || inspectedExport(21039, "default");
            if (mgr && mgr.actions && typeof mgr.actions.handleUpdate === "function") mgr.actions.handleUpdate();
        } catch (_) { void _; }
    }
    function platformSpoofApplyLive(manual) {
        platformSpoofSyncRest();
        const sock = platformSpoof.socket || inspectedExport(15583, "socket");
        let resetOk = false;
        if (sock) {
            try {
                if (typeof sock._reset === "function") { sock._reset(true, 4000, "Bettercord platform spoof"); resetOk = true; }
                if (typeof sock.close === "function") { sock.close(false); resetOk = true; }
                else if (typeof sock.disconnect === "function") { sock.disconnect(); resetOk = true; }
                if (resetOk) later(() => {
                    try { if (typeof sock.connect === "function") sock.connect(); } catch (_) { void _; }
                }, 180);
            } catch (e) { dlog("W", "platformSpoof.live", e); }
        }
        if (manual) {
            const ui = reviewUI();
            if (resetOk) {
                patchHit("platformSpoof");
                haptic("IMPACT_LIGHT");
                reviewToast(ui, "Dropped session_id & re-IDENTIFYing...", bcIcon(5963, "UserPlatformIcon"));
            } else {
                reviewToast(ui, "REST updated · Reopen Discord for Gateway session", bcIcon(8104, "WarningIcon"));
            }
        }
        return resetOk;
    }
    // Applying live drops Gateway session_id & refreshes REST X-Super-Properties without requiring a cold restart.
    function platformSpoofAsk() {
        const sig = platformSpoofSignature();
        if (!features.platformSpoof || platformSpoof.applied === undefined || platformSpoof.applied === sig || !RN) return;
        const ui = reviewUI();
        const applyNow = () => {
            if (!platformSpoofApplyLive(true)) reopenDiscord();
        };
        const title = tr("Show your new device"), body = tr("Apply live to drop your current session and re-IDENTIFY now, or reopen Discord later.");
        if (ui.alerts && typeof ui.alerts.show === "function") try { ui.alerts.show({title, body, confirmText:tr("Apply live"), cancelText:tr("Later"), onConfirm:applyNow}); return; } catch (_) { void _; }
        if (RN.Alert) RN.Alert.alert(title, body, [{text:tr("Later"), style:"cancel"}, {text:tr("Apply live"), onPress:applyNow}]);
    }
    // Keep media playing (#134). Discord plays voice messages, audio files and chat videos in its own native player and pauses
    // them when it leaves the screen; the native side (extensions/media, BackgroundMedia.kt) keeps the sound going with a media
    // notification and pops a playing video out into Android's picture-in-picture window. It reads the switches from the
    // settings file itself, so the JS side only sends the notification's texts in the user's language, and, when Discord
    // goes to the background, who sent what is playing and where (FileModule.moveFile with a private prefix).
    const MEDIA_PREFIX = "bettercord-media-v1:", backgroundMedia = {listening:false, sent:""};
    function mediaBridge(request) {
        if (!files || typeof files.moveFile !== "function") return Promise.resolve(null);
        return Promise.resolve().then(() => files.moveFile(MEDIA_PREFIX + JSON.stringify(request), "", "")).catch(() => null);
    }
    function backgroundMediaLabels() {
        if (!features.backgroundMedia) return;
        const labels = {voice:tr("Voice message"), audio:tr("Audio"), play:tr("Play"), pause:tr("Pause"), back:tr("Skip back"), forward:tr("Skip forward"), channel:tr("Media playback")};
        const text = JSON.stringify(labels);
        if (text === backgroundMedia.sent) return;
        backgroundMedia.sent = text;
        mediaBridge({action:"labels", labels});
    }
    function backgroundMediaStart() {
        if (backgroundMedia.listening) return;
        backgroundMedia.listening = true;
        backgroundMediaLabels();
        try {
            if (RN && RN.AppState && typeof RN.AppState.addEventListener === "function")
                RN.AppState.addEventListener("change", state => { if (state !== "active" && enabled("backgroundMedia")) later(backgroundMediaDescribe, 150); });
        } catch (_) { void _; }
    }
    function backgroundMediaDescribe() {
        mediaBridge({action:"now"}).then(text => {
            const now = safeJsonParse(text, null);
            if (!now || !/^\d{17,20}$/.test(String(now.messageId || ""))) return;
            const meta = backgroundMediaMeta(now);
            if (meta) mediaBridge(Object.assign({action:"meta"}, meta));
        }).catch(() => {});
    }
    // The notification's title (Voice message, or the audio file's name), the sender, the chat, the sender's picture and a link back.
    function backgroundMediaMeta(now) {
        const messages = inspectedExport(6168, "default"), channels = inspectedExport(5093, "default"), guilds = inspectedExport(5115, "default");
        const channelId = String(now.channelId || ""), messageId = String(now.messageId);
        let message = null, channel = null, guild = null;
        try { message = messages && typeof messages.getMessage === "function" ? messages.getMessage(channelId, messageId) : null; } catch (_) { void _; }
        try { channel = channels && typeof channels.getChannel === "function" ? channels.getChannel(channelId) : null; } catch (_) { void _; }
        try { guild = channel && channel.guild_id && guilds ? guilds.getGuild(channel.guild_id) : null; } catch (_) { void _; }
        const author = message && message.author, base = url => String(url || "").split("?")[0];
        const list = message && Array.isArray(message.attachments) ? message.attachments : [];
        const attachment = list.find(a => a && (base(a.url) === base(now.url) || base(a.proxy_url) === base(now.url))) || list[0] || null;
        const voice = !!(message && (message.flags & 8192)) || !!(attachment && (attachment.waveform || attachment.duration_secs));
        const title = voice || !attachment ? tr("Voice message") : String(attachment.filename || tr("Audio"));
        const artist = author ? String(author.globalName || author.global_name || author.username || "") : "";
        let where = "";
        if (channel) where = guild ? "#" + (channel.name || "") + " \u00b7 " + (guild.name || "") : channel.name ? String(channel.name) : tr("Direct message");
        let art = "";
        try { art = author && typeof author.getAvatarURL === "function" ? String(author.getAvatarURL(channel && channel.guild_id, 128) || "") : ""; } catch (_) { void _; }
        if (!/^https:\/\//.test(art)) art = "";
        return {messageId, title, artist, where, art, link:"https://discord.com/channels/" + (channel && channel.guild_id || "@me") + "/" + channelId + "/" + messageId};
    }
    // The preview: a phone's media notification you can play with (play/pause and both skip buttons work, at the length picked
    // below), and the picture-in-picture window floating over a home screen. Each half fades back when its switch is off.
    const MEDIA_PREVIEW_MS = 47000;
    function BackgroundMediaPreview(props) {
        useSettings("backgroundMedia");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), Press = RN.Pressable || RN.View;
        const audio = !!props.on && !!settings.backgroundMediaAudio, video = !!props.on && !!settings.backgroundMediaVideo;
        const skip = [5, 10, 15, 30].includes(settings.backgroundMediaSkip) ? settings.backgroundMediaSkip : 10;
        const [state, setState] = React.useState({at:12000, playing:true});
        const playing = (audio || video) && state.playing;
        React.useEffect(() => {
            if (!playing || reduceMotion || typeof global.setInterval !== "function") return undefined;
            const timer = global.setInterval(() => setState(st => st.playing ? {at:st.at + 500 >= MEDIA_PREVIEW_MS ? 0 : st.at + 500, playing:true} : st), 500);
            return () => global.clearInterval(timer);
        }, [playing]);
        const seek = delta => { haptic("SELECTION"); setState(st => ({at:Math.max(0, Math.min(MEDIA_PREVIEW_MS - 500, st.at + delta)), playing:st.playing})); };
        const toggle = () => { haptic("SELECTION"); setState(st => ({at:st.at, playing:!st.playing})); };
        const Play = bcIcon(7966, "PlayIcon"), Pause = bcIcon(8931, "PauseIcon"), Skip = bcIcon(11006, "RetryIcon"), Phones = bcIcon(13561, "HeadphonesIcon");
        const width = (Math.max(0, Math.min(1, state.at / MEDIA_PREVIEW_MS)) * 100).toFixed(1) + "%";
        const caption = text => el(RN.Text, {style:[s.muted, {fontSize:12, fontWeight:"700", letterSpacing:0.3}]}, text);
        const skipButton = (key, forward, big, color, live) => el(Press, {key, disabled:!live, onPress:() => seek((forward ? 1 : -1) * skip * 1000),
            accessibilityRole:"button", accessibilityLabel:tr(forward ? "Skip forward" : "Skip back"), hitSlop:{top:8, bottom:8, left:8, right:8},
            style:{width:big ? 40 : 24, height:big ? 40 : 24, alignItems:"center", justifyContent:"center"}},
            el(RN.View, {style:forward ? null : {transform:[{scaleX:-1}]}}, el(Skip, {size:big ? "md" : "xs", color})),
            big ? el(RN.Text, {style:{position:"absolute", color, fontSize:12, fontWeight:"800"}}, String(skip)) : null);
        const playButton = (key, big, live) => el(Press, {key, onPress:toggle, disabled:!live, accessibilityRole:"button", accessibilityLabel:tr(playing ? "Pause" : "Play"),
            hitSlop:{top:8, bottom:8, left:8, right:8}, style:big ? [k.brand, {width:52, height:52, borderRadius:26, alignItems:"center", justifyContent:"center"}] : null},
            el(playing ? Pause : Play, {size:big ? "md" : "sm", color:"#ffffff"}));
        const notification = el(RN.View, {key:"notification", style:{gap:8, opacity:audio ? 1 : 0.45}},
            caption(tr("In your notifications")),
            el(RN.View, {style:[k.secondary, {borderRadius:20, padding:14, gap:12}]},
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:12}},
                    el(RN.View, {style:{width:48, height:48, borderRadius:12, backgroundColor:"#eb459e", alignItems:"center", justifyContent:"center"}},
                        el(RN.Text, {style:{color:"#ffffff", fontSize:20, fontWeight:"700"}}, "S")),
                    el(RN.View, {style:{flex:1}},
                        el(RN.Text, {style:s.name, numberOfLines:1}, tr("Voice message")),
                        el(RN.Text, {style:[s.muted, {fontSize:13}], numberOfLines:1}, "Sam \u00b7 #general")),
                    el(RN.View, {style:[k.brand, {width:24, height:24, borderRadius:12, alignItems:"center", justifyContent:"center"}]},
                        el(Phones, {size:"xxs", color:"#ffffff"}))),
                el(RN.View, {style:{gap:4}},
                    el(RN.View, {style:{height:4, borderRadius:2, backgroundColor:"#80848e55", overflow:"hidden"}},
                        el(RN.View, {style:[k.brand, {height:4, width}]})),
                    el(RN.View, {style:{flexDirection:"row", justifyContent:"space-between"}},
                        el(RN.Text, {style:[s.muted, {fontSize:12}]}, clockText(state.at)),
                        el(RN.Text, {style:[s.muted, {fontSize:12}]}, clockText(MEDIA_PREVIEW_MS)))),
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"center", gap:28}},
                    skipButton("back", false, true, k.icon.color, audio), playButton("play", true, audio), skipButton("forward", true, true, k.icon.color, audio))));
        const APP_COLORS = ["#57f287", "#fee75c", "#5865f2", "#eb459e", "#ed4245", "#00a8fc", "#f0b232", "#9b84ee"];
        const tiles = APP_COLORS.map((color, i) => el(RN.View, {key:"app" + i, style:{width:"25%", alignItems:"center", paddingVertical:7}},
            el(RN.View, {style:{width:34, height:34, borderRadius:10, backgroundColor:color, opacity:0.3}})));
        const pip = el(RN.View, {key:"pip", style:{position:"absolute", right:12, bottom:12, width:168, height:95, borderRadius:14, overflow:"hidden",
                backgroundColor:"#000000", shadowColor:"#000000", shadowOpacity:0.35, shadowRadius:10, shadowOffset:{width:0, height:4}, elevation:6}},
            el(RN.View, {style:{flex:3, backgroundColor:"#3b4ba8"}},
                el(RN.View, {style:{position:"absolute", right:28, top:12, width:22, height:22, borderRadius:11, backgroundColor:"#fee75c"}})),
            el(RN.View, {style:{flex:2, backgroundColor:"#1f2a63"}}),
            el(RN.View, {style:{position:"absolute", left:0, right:0, top:0, bottom:0, backgroundColor:"#00000047", flexDirection:"row",
                alignItems:"center", justifyContent:"center", gap:18}},
                skipButton("pipBack", false, false, "#ffffff", video), playButton("pipPlay", false, video), skipButton("pipForward", true, false, "#ffffff", video)),
            el(RN.View, {style:{position:"absolute", left:0, bottom:0, height:3, width, backgroundColor:"#5865f2"}}));
        const floating = el(RN.View, {key:"floating", style:{gap:8, opacity:video ? 1 : 0.45}},
            caption(settings.backgroundMediaVideoMode === "audio" ? tr("Video: Audio only in background") : tr("Video: Picture-in-Picture over other apps")),
            el(RN.View, {style:[k.secondary, {borderRadius:20, height:200, padding:10, overflow:"hidden"}]},
                el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap"}}, tiles), pip));
        return el(RN.View, {key:"preview", accessible:false, accessibilityLabel:tr("Keep media playing preview"), style:[s.chat, {padding:12, gap:16}]},
            notification, floating);
    }
    function BackgroundMediaSettings() {
        useSettings("backgroundMedia");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("backgroundMedia"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Icon = bcIcon(7966, "PlayIcon");
        const any = !!(settings.backgroundMediaAudio || settings.backgroundMediaVideo);
        const groups = [
            !on ? offCard("status", Icon, "backgroundMedia") : !any ? statusCard("status", "Turn on at least one option below.", {title:tr("Nothing keeps playing"), IconComponent:Icon}) : null,
            el(BackgroundMediaPreview, {key:"preview", on}),
            el(Group, {key:"what", title:tr("When you leave Discord")},
                switchRow(Switch, "backgroundMediaAudio", "Voice messages and audio", "Keep playing in the background, with controls in your notifications and on the lock screen.", rowIcon(13561, "HeadphonesIcon")),
                switchRow(Switch, "backgroundMediaVideo", "Videos", "Pop out into a small window over other apps, or keep playing audio-only.", rowIcon(10963, "VideoIcon"))),
            settings.backgroundMediaVideo ? el(RN.View, {key:"vmode", style:{gap:10}},
                groupTitle("vmodeTitle", "Background video mode"),
                bettercordSegmented({key:"vmodeSeg", value:settings.backgroundMediaVideoMode || "pip", disabled:!on, onChange:value => setSetting("backgroundMediaVideoMode", value),
                    items:[{value:"pip", label:tr("Picture-in-Picture")}, {value:"audio", label:tr("Audio only")}]})) : null,
            any ? el(RN.View, {key:"skip", style:{gap:10}},
                groupTitle("skipTitle", "Skip buttons"),
                bettercordSegmented({key:"skipSeg", value:settings.backgroundMediaSkip, disabled:!on, onChange:value => setSetting("backgroundMediaSkip", value),
                    items:[5, 10, 15, 30].map(n => ({value:n, label:tr("{n} s", {n})}))})) : null,
            footnote("note", "Closing the small window pauses the video. Swipe the notification away to stop the sound.")];
        return settingsBody(ui, groups);
    }
    function PlatformSpoofSettings() {
        useSettings("platformSpoof");
        useLanguage();
        const [jsonDraft, setJsonDraft] = React.useState(settings.platformSpoofCustomJson || "");
        React.useEffect(() => { setJsonDraft(settings.platformSpoofCustomJson || ""); }, [settings.platformSpoofCustomJson]);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("platformSpoof"), Group = ui.TableRowGroup || RN.View, TextInput = RN.TextInput;
        const rawSup = platformSpoof.origSuper ? platformSpoof.origSuper() : {};
        const effective = platformSpoofProperties(settings.platformSpoofDevice || "desktop", rawSup, jsonDraft);
        const parsedCustom = platformSpoofParseCustom(jsonDraft);
        const customBad = !!(jsonDraft.trim() && !parsedCustom);
        const summary = [effective.os || "?", effective.browser || "?", effective.device || tr("(none)"),
            effective.os_version ? ("OS " + effective.os_version) : "", effective.client_build_number ? ("build " + effective.client_build_number) : ""].filter(Boolean).join(" \u00b7 ");
        const saveJson = () => {
            const trimmed = jsonDraft.trim();
            if (trimmed && !platformSpoofParseCustom(trimmed)) {
                reviewToast(ui, "Invalid JSON or no supported spoof keys", bcIcon(8104, "WarningIcon"));
                return;
            }
            setSetting("platformSpoofCustomJson", trimmed);
            if (trimmed && settings.platformSpoofDevice !== "custom") setSetting("platformSpoofDevice", "custom");
            reviewToast(ui, trimmed ? "Saved custom device JSON" : "Cleared custom JSON", bcIcon(7683, "CircleCheckIcon"));
        };
        const groups = [
            el(ReloadBanner, {key:"reload"}),
            riskCard("risk", "Spoofs your Gateway IDENTIFY and REST X-Super-Properties (Settings > Devices). Discord does not allow client spoofing and it could put your account at risk."),
            on ? null : offCard("status", bcIcon(5963, "UserPlatformIcon"), "platformSpoof"),
            radioGroup(ui, "device", "Device & Platform Preset", "platformSpoofDevice", on, [
                ["desktop", "Desktop (Windows)", "Windows 11 / Discord Client (PC badge)", rowIcon(9590, "ScreenIcon")],
                ["web", "Web (Chrome)", "Windows / Chrome browser session", rowIcon(9225, "GlobeEarthIcon")],
                ["console", "Console (Xbox)", "Xbox / Discord Embedded session", rowIcon(7924, "GameControllerIcon")],
                ["s24", "Samsung Galaxy S24", "Android 15 / SM-S921B in Settings > Devices", rowIcon(5963, "UserPlatformIcon")],
                ["pixel", "Google Pixel 9 Pro", "Android 15 / Pixel 9 Pro in Settings > Devices", rowIcon(5963, "UserPlatformIcon")],
                ["ios", "Apple iPhone 16 Pro", "iOS 18.3 / Discord iOS (iPhone17,1)", rowIcon(5963, "UserPlatformIcon")],
                ["custom", "Custom JSON Override", "Merge raw JSON fields below (os, browser, device, client_build_number)", rowIcon(17764, "WrenchIcon")]]),
            el(Group, {key:"custom-json", title:tr("Custom JSON Overrides")},
                TextInput ? el(RN.View, {style:{paddingHorizontal:14, paddingVertical:10, gap:8}},
                    el(TextInput, {value:jsonDraft, onChangeText:setJsonDraft, multiline:true, editable:on,
                        placeholder:'{"os":"Android","browser":"Discord Android","device":"SM-S921B"}',
                        placeholderTextColor:"#80848e",
                        style:{color:"#f2f3f5", backgroundColor:"#1e1f22", borderRadius:10, padding:10, fontSize:12, minHeight:76, fontFamily:"monospace"}}),
                    customBad ? statusCard("bad-json", "Invalid JSON or missing supported keys (os, browser, device, os_version, client_build_number, browser_version).", {accent:false}) : null) : null,
                actionRow(ui, "save-json", "Save custom JSON", "Supports $os/$browser/$device, os_version, browser_version, client_version, client_build_number.", saveJson, !on),
                actionRow(ui, "sample-json", "Load Galaxy S24 template", "Fills the box with an editable Android device JSON example.", () => {
                    setJsonDraft('{"device":"SM-S921B","os":"Android","os_version":"15","browser":"Discord Android"}');
                }, !on)),
            el(Group, {key:"live", title:tr("Session & Headers")},
                statusCard("effective", summary, {title:tr("Effective X-Super-Properties & IDENTIFY"), IconComponent:bcIcon(5963, "UserPlatformIcon"), accent:on}),
                actionRow(ui, "copy-effective", "Copy effective JSON", "Copies the live X-Super-Properties JSON payload to your clipboard.", () => {
                    const payload = JSON.stringify(effective, null, 2);
                    try { const clip = ui.clipboard || RN.Clipboard; if (clip && clip.setString) clip.setString(payload); } catch (_) { void _; }
                    haptic("IMPACT_LIGHT");
                    reviewToast(ui, "Copied effective JSON", bcIcon(7683, "CircleCheckIcon"));
                }, !on),
                actionRow(ui, "apply-live", "Apply live (drop session)", "Updates REST headers & drops Gateway session_id to re-IDENTIFY without restart.", () => platformSpoofApplyLive(true), !on),
                actionRow(ui, "reopen", "Reopen Discord", "Cold restarts Discord if you want a clean startup handshake.", () => reopenDiscord(), !on)),
            footnote("note", "Changes update Gateway IDENTIFY and X-Super-Properties (Settings > Devices). Tap Apply live after editing presets or JSON.")];
        return settingsBody(ui, groups);
    }
    // Tap mentions to open profiles (based on ClickableMentions by mwittrien). The message bar is a native view
    // (ChatInputNativeComponent, 12337) that only reports taps on attachments, but every tap moves the cursor and arrives
    // as onSelectionOrTextChange. When the text hasn't changed and the cursor lands inside an @mention, Bettercord opens that
    // person's profile sheet (showUserProfileActionSheet, 8577). Typing, and mentions picked from the list, never open one.
    const mentionTaps = new WeakMap();
    const MENTION_TOKEN = /<@!?(\d{17,20})>|@([^\s@#:<>`]{2,32})/g;
    function clickableMentionsProps(props) {
        const orig = props && props.onSelectionOrTextChange;
        if (typeof orig !== "function" || !enabled("clickableMentions")) return props;
        patchHit("clickableMentions");
        let wrapped = mentionTaps.get(orig);
        if (!wrapped) {
            const state = {text:undefined};
            wrapped = function (event) {
                try { mentionTapCheck(state, event && event.nativeEvent); } catch (_) { void _; }
                return orig.apply(this, arguments);
            };
            mentionTaps.set(orig, wrapped);
        }
        return cloneRecord(props, {onSelectionOrTextChange:wrapped});
    }
    function mentionTapCheck(state, e) {
        if (!e || typeof e.text !== "string") return;
        const text = e.text, same = state.text === text, at = e.start;
        state.text = text;
        if (!same || typeof at !== "number" || at !== e.end || text.length > 4000) return;
        MENTION_TOKEN.lastIndex = 0;
        let m;
        while ((m = MENTION_TOKEN.exec(text))) {
            const start = m.index, end = start + m[0].length;
            if (start >= at) return;
            if (m[2] && start > 0 && !/\s/.test(text[start - 1])) continue;
            if (at < end) { mentionOpen(m[1], m[2]); return; }
        }
    }
    function mentionUser(id, name) {
        const users = userStore || inspectedExport(1389, "default");
        if (!users) return null;
        if (id) return typeof users.getUser === "function" ? users.getUser(id) : null;
        const wanted = name.toLowerCase();
        let user = typeof users.findByTag === "function" ? users.findByTag(wanted) : null;
        if (user || typeof users.getUsers !== "function") return user;
        const all = users.getUsers();
        for (const key in all) {
            const u = all[key];
            if (u && (typeof u.globalName === "string" && u.globalName.toLowerCase() === wanted || typeof u.username === "string" && u.username.toLowerCase() === wanted)) return u;
        }
        return null;
    }
    function mentionOpen(id, name) {
        const user = mentionUser(id, name), show = user && user.id ? inspectedExport(5813, "default") : null;
        if (typeof show !== "function") return;
        const selected = inspectedExport(5147, "default");
        const channelId = selected && typeof selected.getChannelId === "function" ? selected.getChannelId() : undefined;
        const store = channelStore || inspectedExport(5093, "default");
        const channel = channelId && store && typeof store.getChannel === "function" ? store.getChannel(channelId) : null;
        haptic("SELECTION");
        try { if (RN && RN.Keyboard && typeof RN.Keyboard.dismiss === "function") RN.Keyboard.dismiss(); } catch (_) { void _; }
        later(() => { try { show({userId:user.id, channelId, guildId:channel && channel.guild_id || undefined}); } catch (_) { void _; } }, 60);
    }
    // Expand the message bar. Discord caps the message bar at about 200 dp: its height is driven on the UI thread by two
    // Reanimated worklets in useChatInputMaxHeight (12338), getChatInputMaxHeightWorklet and
    // getChatInputHeightAnimationTimingWorklet, which useChatInputHeightWorklet (12887) copies into its own worklets when
    // a message bar mounts. Bettercord swaps in twin worklets (same closure plus one shared value) before that happens, so the
    // cap becomes "the room above the keyboard" while the bar is expanded and is Discord's own number otherwise. A button
    // at the top-right of the text area flips the shared value, then re-runs the animation once from JS so the bar moves
    // right away instead of at the next keystroke. Nothing else about the bar is touched: sending, drafts and the native
    // text field work as before, and if a worklet isn't where Bettercord expects, the bar is simply left alone.
    const expandBar = {expanded:false, multiline:false, pill:false, content:0, shared:null, worklets:null, live:null, subscribed:false};
    // Room kept free above the open bar (the status bar and the channel header), plus a little air under the header.
    const EXPAND_BAR_RESERVE = 128;
    // Threads and forum posts draw a second bar under the channel name (the post's title, Follow and the parent channel),
    // which covered the top of the open bar and its collapse button (#145), so they keep that much more room free.
    const EXPAND_BAR_THREAD_EXTRA = 64;
    function expandBarReserve() {
        const id = selectedChannelId();
        let channel = null;
        try { channel = id && channelStore && typeof channelStore.getChannel === "function" ? channelStore.getChannel(String(id)) : null; } catch (_) { void _; }
        const type = channel && channel.type;
        return EXPAND_BAR_RESERVE + (type === 10 || type === 11 || type === 12 ? EXPAND_BAR_THREAD_EXTRA : 0);
    }
    const expandBarHandlers = new WeakMap();
    const EXPAND_BAR_DARK = {button:{position:"absolute", top:4, right:6, width:32, height:32, borderRadius:16, alignItems:"center", justifyContent:"center"},
        pressed:{backgroundColor:"#4e50584d"}, icon:{color:"#b5bac1"}};
    function useExpandBarStyles() {
        return useThemed("expandBar", c => ({button:EXPAND_BAR_DARK.button,
            pressed:{backgroundColor:c.BACKGROUND_MOD_NORMAL || c.BACKGROUND_MOD_SUBTLE},
            icon:{color:c.CHAT_INPUT_ICON_DEFAULT_TINT || c.INTERACTIVE_ICON_DEFAULT || c.ICON_MUTED}}), EXPAND_BAR_DARK);
    }
    // Two diagonal arrows: pointing out when the bar can grow, pointing in when it can shrink (drawn here because Discord
    // ships only the first of them); Discord's own fullscreen icon stands in if react-native-svg isn't there.
    function expandBarGlyph(open, color, size) {
        const Svg = inspectedExport(8112, "Svg"), Path = inspectedExport(8112, "Path");
        if (Svg && Path) {
            const lines = open ? ["M4 14h6v6", "M20 10h-6V4", "M14 10l7-7", "M3 21l7-7"] : ["M15 3h6v6", "M21 3l-7 7", "M9 21H3v-6", "M3 21l7-7"];
            return el(Svg, {width:size, height:size, viewBox:"0 0 24 24", fill:"none"}, lines.map(d =>
                el(Path, {key:d, d, stroke:color, strokeWidth:2, strokeLinecap:"round", strokeLinejoin:"round", fill:"none"})));
        }
        return el(bcIcon(17143, "FullscreenEnterIcon"), {size:"sm", color});
    }
    // Worklets are plain functions that carry __closure, __workletHash and __initData; on the UI thread Reanimated rebuilds
    // them from __initData.code (release builds carry only the code) and binds this to the closure. The JS body does the
    // same thing for calls from the JS thread, so both runtimes give one answer.
    function expandBarHeights(exports) {
        try {
            const origMax = exports && exports.getChatInputMaxHeightWorklet, origTiming = exports && exports.getChatInputHeightAnimationTimingWorklet;
            const makeMutable = inspectedExport(1659, "makeMutable");
            const mc = origMax && origMax.__closure, tc = origTiming && origTiming.__closure;
            if (typeof origMax !== "function" || typeof origTiming !== "function" || typeof makeMutable !== "function" || !mc || !tc ||
                typeof mc.getKeyboardStateWorklet !== "function" || typeof mc.getWindowDimensionsWorklet !== "function" || !mc.KeyboardTypes ||
                typeof mc.MIN_HEIGHT !== "number" || typeof tc.withTiming !== "function" || !tc.Easing || typeof tc.timingFastDuration !== "number") {
                if (settings.debugLog) {
                    const mk = mc ? Object.keys(mc).join(",") : "none";
                    const tk = tc ? Object.keys(tc).join(",") : "none";
                    const numeric = /^[0-9,]+$/.test(mk) && /^[0-9,]+$/.test(tk);
                    if (numeric) dlog("I", "expandBar.worklets", "expand message bar: using stock (compiled worklet format on RN 0.86)");
                    else bcWarnOnce("expandBar.worklets", "expand message bar: worklet shape changed (max=[" + mk + "], timing=[" + tk + "])");
                }
                return exports;
            }
            const shared = expandBar.shared || (expandBar.shared = makeMutable(0));
            // With the keyboard closed the bar sits above the navigation bar, which the keyboard's height otherwise covers, so
            // that inset is kept free too (without it the open bar ran under the channel header and lost its top corners).
            const insetsOf = inspectedExport(11722, "getSafeAreaInsetsWorklet");
            const insets = typeof insetsOf === "function" && insetsOf.__workletHash ? insetsOf : null;
            const max = function () {
                const reserve = shared.get();
                if (!(reserve > 0)) return origMax();
                const keys = mc.getKeyboardStateWorklet();
                const keyboard = keys.keyboardType !== mc.KeyboardTypes.SYSTEM ? keys.customKeyboardHeight : keys.keyboardHeight;
                const win = mc.getWindowDimensionsWorklet({ignoreKeyboard:true});
                const bottom = keyboard > 0 ? 0 : insets ? insets().bottom || 0 : 16;
                return Math.max(mc.MIN_HEIGHT * 2, win.height - keyboard - bottom - reserve);
            };
            max.__closure = {origMax, shared, getKeyboardStateWorklet:mc.getKeyboardStateWorklet, KeyboardTypes:mc.KeyboardTypes,
                getWindowDimensionsWorklet:mc.getWindowDimensionsWorklet, MIN_HEIGHT:mc.MIN_HEIGHT, insets};
            max.__workletHash = 7391842650013;
            max.__initData = {code:"function bettercordExpandMax(){const{origMax,shared,getKeyboardStateWorklet,KeyboardTypes,getWindowDimensionsWorklet,MIN_HEIGHT,insets}=this.__closure;" +
                "const reserve=shared.get();if(!(reserve>0)){return origMax();}" +
                "const keys=getKeyboardStateWorklet();const keyboard=keys.keyboardType!==KeyboardTypes.SYSTEM?keys.customKeyboardHeight:keys.keyboardHeight;" +
                "const win=getWindowDimensionsWorklet({ignoreKeyboard:true});const bottom=keyboard>0?0:insets?insets().bottom||0:16;" +
                "return Math.max(MIN_HEIGHT*2,win.height-keyboard-bottom-reserve);}"};
            const timing = function (contentSize, minHeight) {
                const cap = max();
                const value = shared.get() > 0 ? cap : Math.min(Math.max(contentSize, minHeight), cap);
                return tc.withTiming(value, {duration:tc.timingFastDuration, easing:tc.Easing.linear});
            };
            timing.__closure = {max, shared, withTiming:tc.withTiming, timingFastDuration:tc.timingFastDuration, Easing:tc.Easing};
            timing.__workletHash = 7391842650027;
            timing.__initData = {code:"function bettercordExpandTiming(contentSize,minHeight){const{max,shared,withTiming,timingFastDuration,Easing}=this.__closure;" +
                "const cap=max();const value=shared.get()>0?cap:Math.min(Math.max(contentSize,minHeight),cap);" +
                "return withTiming(value,{duration:timingFastDuration,easing:Easing.linear});}"};
            // From the JS thread the answer is worked out here from plain numbers (a shared value just set from JS may not have
            // reached the UI thread yet, so reading it back would give the old answer).
            const cap = function (reserve) {
                if (!(reserve > 0)) return origMax();
                const keys = mc.getKeyboardStateWorklet();
                const keyboard = keys.keyboardType !== mc.KeyboardTypes.SYSTEM ? keys.customKeyboardHeight : keys.keyboardHeight;
                const win = mc.getWindowDimensionsWorklet({ignoreKeyboard:true});
                const bottom = keyboard > 0 ? 0 : insets ? insets().bottom || 0 : 16;
                return Math.max(mc.MIN_HEIGHT * 2, win.height - keyboard - bottom - reserve);
            };
            expandBar.worklets = {max, timing, cap, withTiming:tc.withTiming, duration:tc.timingFastDuration, easing:tc.Easing.linear};
            return replaceValue(replaceValue(exports, "getChatInputMaxHeightWorklet", max), "getChatInputHeightAnimationTimingWorklet", timing);
        } catch (error) {
            if (settings.debugLog) try { dlog("W", "hooks", "expand message bar: " + dlogText(error)); } catch (_) { void _; }
            return exports;
        }
    }
    // The hook that owns a message bar's height: remember its shared values, so a tap can move the bar at once.
    function expandBarHeightHook(orig, self, args) {
        const out = orig.apply(self, args), input = args && args[0];
        const pick = key => out && out[key] != null ? out[key] : input && input[key];
        const live = {textFieldHeight:pick("textFieldHeight"), textFieldMinHeight:pick("textFieldMinHeight")};
        // The hook keeps its content size to itself (a shared value that never leaves it), so the size comes from the text
        // view's own change events instead (expandBarContent).
        if (live.textFieldHeight && typeof live.textFieldHeight.set === "function") expandBar.live = live;
        return out;
    }
    function expandBarApply() {
        const live = expandBar.live, w = expandBar.worklets;
        if (!live || !live.textFieldHeight) { if (settings.debugLog) dlog("W", "hooks", "expand message bar: the bar's height isn't known yet"); return; }
        const min = live.textFieldMinHeight && typeof live.textFieldMinHeight.get === "function" ? live.textFieldMinHeight.get() : 0;
        const content = expandBar.content > 0 ? expandBar.content : min;
        try {
            let top = 0, timing = null, options = {duration:200};
            if (w) { top = w.cap(expandBar.expanded ? expandBarReserve() : 0); timing = w.withTiming; options = {duration:w.duration, easing:w.easing}; }
            if (!(top > 0)) {
                // The height worklets aren't in place: use the window's height instead.
                const win = RN && RN.Dimensions ? RN.Dimensions.get("window").height : 800;
                top = Math.max(min * 2, win * (expandBar.expanded ? 0.45 : 0.3));
                timing = inspectedExport(1659, "withTiming");
            }
            const target = expandBar.expanded ? top : Math.min(Math.max(content, min), top);
            if (settings.debugLog) dlog("I", "hooks", "expand message bar: " + (expandBar.expanded ? "open" : "close") + " to " + Math.round(target));
            live.textFieldHeight.set(typeof timing === "function" ? timing(target, options) : target);
        } catch (error) { if (settings.debugLog) try { dlog("W", "hooks", "expand message bar: " + dlogText(error)); } catch (_) { void _; } }
    }
    function expandBarSet(next) {
        next = !!next;
        if (expandBar.expanded === next) return;
        expandBar.expanded = next;
        if (expandBar.shared) try { expandBar.shared.set(next ? expandBarReserve() : 0); } catch (_) { void _; }
        expandBarApply();
        notify("expandBar");
    }
    // The button shows once the text has grown past one line (like the bar does), and while it is expanded.
    function expandBarContent(event) {
        const height = event && event.nativeEvent && event.nativeEvent.height;
        if (typeof height !== "number") return;
        const before = expandBar.content;
        expandBar.content = height;
        const live = expandBar.live, min = live && live.textFieldMinHeight && typeof live.textFieldMinHeight.get === "function" ? live.textFieldMinHeight.get() : 0;
        const multiline = height > (min > 0 ? min + 14 : 62);
        if (multiline !== expandBar.multiline || expandBar.expanded && height !== before) { expandBar.multiline = multiline; notify("expandBar"); }
    }
    const EXPAND_BAR_GUTTER = 40;
    // The text view stops short of the button (a margin on its own style), so typing never runs underneath it. The component
    // doesn't take a style prop (it builds its own), so this goes on the element it rendered.
    const EXPAND_BAR_TEXT = {flex:1, justifyContent:"center"}, EXPAND_BAR_TEXT_OPEN = {flex:1, justifyContent:"flex-start"};
    function expandBarStyle(style, open) {
        const flat = RN && RN.StyleSheet && typeof RN.StyleSheet.flatten === "function" ? RN.StyleSheet.flatten(style) : style;
        const base = Object.assign({}, flat && typeof flat === "object" ? flat : null);
        // On the bar's corner the button sits above the send button, outside the text's column, so the text keeps its full
        // width; only the fallback (the button beside the text view) needs the gutter.
        if (!expandBar.pill && (open || expandBar.multiline)) base.marginRight = (typeof base.marginRight === "number" ? base.marginRight : 0) + EXPAND_BAR_GUTTER;
        if (open) {
            const live = expandBar.live, min = live && live.textFieldMinHeight && typeof live.textFieldMinHeight.get === "function" ? live.textFieldMinHeight.get() : 0;
            delete base.flex;
            base.flexGrow = 0; base.flexShrink = 0; base.flexBasis = "auto"; base.alignSelf = "stretch";
            base.minHeight = Math.max(expandBar.content > 0 ? expandBar.content : 0, min > 0 ? min : 40);
        }
        return base;
    }
    function expandBarProps(props, open) {
        if (!props) return props;
        const orig = props.onChangeContentSize;
        let handler = orig;
        if (typeof orig === "function") {
            handler = expandBarHandlers.get(orig);
            if (!handler) {
                handler = function (event) {
                    try { expandBarContent(event); } catch (_) { void _; }
                    return orig.apply(this, arguments);
                };
                expandBarHandlers.set(orig, handler);
            }
        }
        // The gutter follows the button: it's there while the button is (a second line or more, or open). The size the text is
        // measured at is the narrower one, so a message that needs two lines keeps needing them and the button can't flicker.
        if (handler === orig && !open) return props;
        return Object.assign({}, props, open ? {maxHeight:4000, onChangeContentSize:handler} : {onChangeContentSize:handler});
    }
    function ExpandBarButton() {
        useSettings("expandBar");
        useLanguage();
        const s = useExpandBarStyles();
        const open = expandBar.expanded;
        if (!enabled("expandBar") || !(open || expandBar.multiline) || !RN) return null;
        patchHit("expandBar");
        const Press = RN.Pressable;
        if (!Press) return null;
        return el(Press, {onPress:() => { haptic("IMPACT_LIGHT"); expandBarSet(!expandBar.expanded); }, accessibilityRole:"button",
            accessibilityLabel:tr(open ? "Collapse message bar" : "Expand message bar"), hitSlop:{top:8, bottom:8, left:8, right:8},
            style:state => [s.button, expandBar.editing ? {right:42} : null, state && state.pressed ? s.pressed : null]}, expandBarGlyph(open, s.icon.color, 20));
    }
    // The message bar's native text view, with the button beside it and the height cap lifted while expanded.
    function expandBarWrap(component) {
        const wrapped = function (props) {
            useSettings("expandBar");
            const on = enabled("expandBar");
            React.useEffect(() => { if (expandBar.expanded && !enabled("expandBar")) expandBarSet(false); });
            const next = on ? expandBarProps(props, expandBar.expanded) : props;
            let out = arguments.length > 1 ? component.call(this, next, arguments[1]) : component.call(this, next);
            if (!on || !React || !RN || !out || typeof out !== "object" || !out.props || Array.isArray(out)) return out;
            const open = expandBar.expanded;
            try { out = React.cloneElement(out, {style:expandBarStyle(out.props.style, open)}); } catch (_) { return out; }
            // Always the same shape while the feature is on (a view around the text view, and the button next to it), so
            // opening and closing never rebuilds the text view and loses the draft or the keyboard. Open, the text view is as
            // tall as its text and sits at the top of the bar instead of being centered in all of it.
            return el(React.Fragment, null,
                el(RN.View, {key:"bettercord-expand-text", style:open ? EXPAND_BAR_TEXT_OPEN : EXPAND_BAR_TEXT}, out),
                expandBar.pill ? null : el(ExpandBarButton, {key:"bettercord-expand-button"}));
        };
        if (component.displayName) wrapped.displayName = component.displayName;
        return copyStatics(wrapped, component);
    }
    // The button lives on the bar itself (the rounded box that holds the text and the + / emoji / send buttons), so it sits at
    // the bar's own top-right corner however tall the bar is. That box is the one view in ChatInput that listens for touches
    // to focus the field. If it can't be found, the button goes next to the text view instead (expandBarWrap).
    function expandBarPill(orig, self, args) {
        const tree = orig.apply(self, args);
        expandBar.pill = false;
        if (!enabled("expandBar") || !React || !tree) return tree;
        let added = false;
        const next = cloneTree(tree, (node, props) => {
            if (added || !("onStartShouldSetResponder" in props) || !("onResponderRelease" in props) || !("accessibilityElementsHidden" in props) || props.collapsable !== false) return props;
            added = true;
            const kids = Array.isArray(props.children) ? props.children : props.children == null ? [] : [props.children];
            return cloneRecord(props, {children:kids.concat([el(ExpandBarButton, {key:"bettercord-expand-button"})])});
        }, 0, () => added);
        expandBar.pill = added;
        if (!added && settings.debugLog) dlog("W", "hooks", "expand message bar: the bar's box wasn't found, so the button goes beside the text");
        return next;
    }
    function expandBarInit(flux) {
        if (expandBar.subscribed || !flux || typeof flux.subscribe !== "function") return;
        expandBar.subscribed = true;
        try {
            flux.subscribe("CHANNEL_SELECT", () => {
                if (!expandBar.expanded) return;
                if (settings.expandBarChats) { expandBarSet(false); return; }
                // Still open in the next chat: its header may be taller or shorter (a thread), so the room above follows.
                later(() => { if (!expandBar.expanded) return; if (expandBar.shared) try { expandBar.shared.set(expandBarReserve()); } catch (_) { void _; } expandBarApply(); }, 0);
            });
            // Only a message you send from this phone (Discord adds it to the chat before the server confirms it).
            flux.subscribe("MESSAGE_CREATE", event => { if (expandBar.expanded && settings.expandBarSending && event && event.optimistic === true) expandBarSet(false); });
            // Saving (or leaving) an edit puts your draft back in the bar, so it closes then too.
            flux.subscribe("MESSAGE_START_EDIT", () => { if (!expandBar.editing) { expandBar.editing = true; notify("expandBar"); } });
            flux.subscribe("MESSAGE_END_EDIT", () => { expandBar.editing = false; if (expandBar.expanded && settings.expandBarSending) expandBarSet(false); else notify("expandBar"); });
            flux.subscribe("LOGOUT", () => { expandBar.editing = false; expandBarSet(false); });
        } catch (_) { void _; }
    }
    const EXPAND_BAR_SAMPLE = ["Quick recap for tonight:", "We start at 8 and the lobby opens early.", "Bring snacks, and tell Sam to bring the extra controller."];
    // The settings page's picture of it: a message grows to three lines, the arrows appear, one tap opens the bar tall.
    function ExpandBarPreview(props) {
        useSettings("expandBar");
        useLanguage();
        const s = useChatPreviewStyles(), k = usePreviewChrome(), on = !!props.on;
        const blank = {lines:0, open:false, pulse:null};
        const [state, setState] = React.useState(blank);
        const update = change => setState(st => Object.assign({}, st, change));
        const story = useStory(on, () => [
            [0, () => setState(blank), tr("Type a long message")],
            [900, () => update({lines:1})], [750, () => update({lines:2})], [750, () => { animateLayout(); update({lines:3}); }],
            [1000, () => update({pulse:{who:"btn", id:"expand"}}), tr("Tap the arrows in the corner of the message bar")],
            [450, () => { animateLayout(); haptic("IMPACT_LIGHT"); update({open:true, pulse:null}); }, tr("It opens up tall, so you can read all of it")],
            [2000, () => update({pulse:{who:"btn", id:"collapse"}}), tr("Tap them again to shrink it back")],
            [450, () => { animateLayout(); haptic("IMPACT_LIGHT"); update({open:false, pulse:null}); }],
            [1400, () => {}]
        ], [settings.language]);
        const lines = on ? state.lines : 3, open = on ? state.open : false;
        const Press = RN.View, Plus = bcIcon(10074, "PlusLargeIcon"), Send = bcIcon(5969, "SendMessageIcon");
        const pill = el(RN.View, {key:"pill", style:[k.pill, {alignItems:"flex-start", alignSelf:"stretch", minHeight:open ? 190 : 40, paddingVertical:9, paddingRight:44, flexDirection:"column", gap:2}]},
            lines === 0 ? el(RN.Text, {style:[s.muted, {fontSize:15}]}, tr("Message {channel}", {channel:"#general"})) :
                EXPAND_BAR_SAMPLE.slice(0, lines).map(line => el(RN.Text, {key:line, style:[s.text, {fontSize:15, lineHeight:20}]}, tr(line))),
            lines >= 2 || open ? el(RN.View, {key:"corner", pointerEvents:"none", style:{position:"absolute", top:4, right:5, width:32, height:32}},
                popIn("btn:" + (open ? "1" : "0"), el(Press, {style:[EXPAND_BAR_DARK.button, {position:"relative", top:0, right:0}], accessible:false},
                    expandBarGlyph(open, k.icon.color, 20), tapRipple(state.pulse, "btn")))) : null);
        return el(RN.View, {key:"preview"}, previewScreen(s, "preview", "Message bar preview", [
            el(RN.View, {key:"stage", style:{height:268, justifyContent:"flex-end"}},
                el(RN.View, {key:"chat", style:{flex:1, overflow:"hidden", justifyContent:"flex-end"}},
                    previewMessage(s, "sam", "Sam", "#eb459e", tr("Today at 4:01 PM"), el(RN.Text, {style:s.text}, tr("Anyone up for a game later?")))),
                el(RN.View, {key:"row", style:[k.inputRow, {alignItems:"flex-end"}]},
                    el(RN.View, {style:k.round}, el(Plus, {size:"sm", color:k.icon.color})),
                    pill,
                    lines > 0 ? popIn("send", el(RN.View, {style:k.send}, el(Send, {size:"sm", color:k.brandText.color}))) : null))
        ], {footer:on ? storyStrip(k, s, story) : null}));
    }
    function ExpandBarSettings() {
        useSettings("expandBar");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("expandBar"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const groups = [
            !on ? offCard("status", bcIcon(17143, "FullscreenEnterIcon"), "expandBar") : null,
            el(ExpandBarPreview, {key:"preview", on}),
            el(Group, {key:"options", title:tr("Collapse")},
                switchRow(Switch, "expandBarSending", "Collapse after sending", "The message bar closes again when you send your message.", rowIcon(5969, "SendMessageIcon")),
                switchRow(Switch, "expandBarChats", "Collapse when you switch chats", "Every chat starts with a normal message bar.", rowIcon(6796, "ChatIcon"))),
            footnote("note", "The arrows appear once your message is longer than one line. Tap them again to shrink the bar.")];
        return settingsBody(ui, groups);
    }
    function FullImagesSettings() {
        useSettings("fullImages");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("fullImages"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Icon = bcIcon(13564, "ImagesIcon");
        const where = !!(settings.fullImagesChat || settings.fullImagesViewer || settings.fullImagesAvatars);
        const groups = [
            // On, the switches below already say what loads in full; the card only speaks up when none of them is on.
            !on ? offCard("status", Icon, "fullImages") : where ? null : el(BettercordStatusCard, {key:"status", IconComponent:Icon, accent:true,
                title:tr("Nothing loads in full"), body:tr("Turn on at least one option below.")}),
            el(Group, {key:"where", title:tr("Load in full")},
                switchRow(Switch, "fullImagesChat", "In chat", "Pictures in messages, as soon as they appear.", rowIcon(6796, "ChatIcon")),
                switchRow(Switch, "fullImagesViewer", "When opened", "Pictures you tap to view full screen.", rowIcon(17143, "FullscreenEnterIcon")),
                switchRow(Switch, "fullImagesAvatars", "Profile pictures and banners", "Sharp at any size, instead of Discord's small copy.", rowIcon(10686, "UserCircleIcon"))),
            el(Group, {key:"data", title:tr("Mobile data")},
                switchRow(Switch, "fullImagesGifs", "GIFs and animated pictures", "Loads the whole GIF instead of Discord's lighter copy. Can use a lot of data.", rowIcon(11219, "GifIcon"))),
            footnote("note", "Only pictures people upload to Discord change, not links to other sites. Pictures over 16 megapixels stay as Discord sends them, so the app doesn't run out of memory. Pictures already on screen update when you reopen the chat.")];
        return settingsBody(ui, groups);
    }
    // Clean channel names: the preview is a server's channel list with names decorated the way real servers do it.
    // While on, each name is cleaned with the options below and glides in.
    const CLEAN_SAMPLE = [["cat", "\ud83d\udee0\ufe0f | SUPPORT & RESOURCE | \ud83d\udee0\ufe0f"], ["text", "\ud83c\udfab\uff5cquick-help"], ["text", "\ud83d\udd0d\u2503mchose-support-center"],
        ["cat", "\u2726 \ud835\udc02\ud835\udc0e\ud835\udc0c\ud835\udc0c\ud835\udc14\ud835\udc0d\ud835\udc08\ud835\udc13\ud835\udc18 \u2726"], ["text", "\u300c\ud83d\udce6\u300dunbox-reviews"], ["text", "\ud835\udcf0\ud835\udcee\ud835\udcf7\ud835\udcee\ud835\udcfb\ud835\udcea\ud835\udcf5-\ud835\udcec\ud835\udcf1\ud835\udcea\ud835\udcfd"], ["voice", "\ud83d\udd0a \u30fb Lounge"]];
    function CleanChannelsPreview(props) {
        useSettings("cleanChannels");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), on = !!props.on;
        const Hash = bcIcon(17968, "HashmarkIcon"), Speaker = bcIcon(13561, "HeadphonesIcon"), Down = bcIcon(12956, "ChevronSmallDownIcon");
        const opts = {emoji:settings.cleanChannelsEmoji, symbols:settings.cleanChannelsSymbols, fonts:settings.cleanChannelsFonts};
        const anything = opts.emoji || opts.symbols || opts.fonts;
        const show = ([type, name]) => {
            if (!on) return name;
            const cleaned = anything ? cleanName(name, type === "text", opts) : name;
            return settings.cleanChannelsSpaces && type === "text" ? cleaned.replace(/-/g, " ") : cleaned;
        };
        const rows = CLEAN_SAMPLE.map((entry, i) => {
            const name = show(entry);
            if (entry[0] === "cat") return el(RN.View, {key:"c" + i, style:{flexDirection:"row", alignItems:"center", gap:4, paddingHorizontal:16, paddingTop:i ? 14 : 6, paddingBottom:4}},
                el(Down, {size:"xxs", color:k.category.color}),
                popIn("n" + i + name, el(RN.Text, {style:[k.category, {flex:1}], numberOfLines:1}, name.toUpperCase())));
            const Icon = entry[0] === "voice" ? Speaker : Hash, selected = i === 1;
            return el(RN.View, {key:"r" + i, style:[{flexDirection:"row", alignItems:"center", gap:8, paddingHorizontal:8, paddingVertical:7, marginHorizontal:8, borderRadius:8},
                selected ? k.selected : null]},
                el(Icon, {size:"sm", color:selected ? s.name.color : k.channel.color}),
                popIn("n" + i + name, el(RN.Text, {style:[s.text, {flex:1, color:selected ? s.name.color : k.channel.color, fontWeight:selected ? "600" : "500"}], numberOfLines:1}, name)));
        });
        const Chevron = bcIcon(7720, "ChevronSmallRightIcon"), Search = bcIcon(7422, "MagnifyingGlassIcon");
        const server = el(RN.View, {key:"server", style:[k.header, {height:52, paddingHorizontal:16}]},
            el(RN.View, {style:{flex:1, flexDirection:"row", alignItems:"center", gap:4}},
                el(RN.Text, {style:[k.title, {fontSize:18}], numberOfLines:1}, tr("Game Night")),
                el(Chevron, {size:"xxs", color:k.iconMuted.color})),
            el(RN.View, {style:k.headerPill}, el(Search, {size:"sm", color:k.icon.color})),
            el(RN.View, {style:k.headerPill}, el(bcIcon(7913, "MoreHorizontalIcon"), {size:"sm", color:k.icon.color})));
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Clean channel names preview", [el(RN.View, {key:"list", style:{paddingBottom:6}}, rows)], {header:server}));
    }
    function CleanChannelsSettings() {
        useSettings("cleanChannels");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("cleanChannels"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Icon = bcIcon(10892, "MagicWandIcon");
        const hasAny = !!(settings.cleanChannelsEmoji || settings.cleanChannelsSymbols || settings.cleanChannelsFonts || settings.cleanChannelsSpaces);
        const groups = [
            !on ? offCard("status", Icon, "cleanChannels") : !hasAny ? statusCard("status", "Turn on at least one option below.",
                {title:tr("Names stay as they are"), IconComponent:Icon}) : null,
            el(CleanChannelsPreview, {key:"preview", on}),
            el(Group, {key:"what", title:tr("Remove from names")},
                switchRow(Switch, "cleanChannelsEmoji", "Emoji", "\ud83c\udfab, \ud83d\udee0\ufe0f, \ud83c\udf89 and flags, wherever they are in the name.", rowIcon(9528, "ReactionIcon")),
                switchRow(Switch, "cleanChannelsSymbols", "Symbols and dividers", "\u2503, \u30fb, \u2726, \u300c\u300d and the bars around category names.", rowIcon(12240, "SlashBoxIcon")),
                switchRow(Switch, "cleanChannelsFonts", "Fancy letters", "Turns \ud835\udc02\ud835\udc0e\ud835\udc0c\ud835\udc0c\ud835\udc14\ud835\udc0d\ud835\udc08\ud835\udc13\ud835\udc18 and \ud835\udcf0\ud835\udcee\ud835\udcf7\ud835\udcee\ud835\udcfb\ud835\udcea\ud835\udcf5 into plain letters.", rowIcon(17868, "LettersIcon"))),
            el(Group, {key:"spaces", title:tr("Text channels")},
                switchRow(Switch, "cleanChannelsSpaces", "Spaces instead of dashes", "Shows \"general chat\" instead of \"general-chat\".", rowIcon(17968, "HashmarkIcon"))),
            footnote("note", "Only how names look changes: links, mentions and search still use the real name. A name with nothing else in it is left as it is.")
        ];
        return settingsBody(ui, groups);
    }
    // Bulk delete messages (#94): hold any message you can delete and tap Select Messages right under Delete Message.
    // Every deletable message in the chat (your own messages, other people's messages in servers where you have Manage
    // Messages, and cached deleted messages from Keep deleted messages) gets a native circle on its right side; tapping
    // a message fills the circle in Blurple with a white checkmark and updates the floating bottom bar.
    // The selection follows you: switch chats, servers or DMs and the picks stay, so you can sweep a spammer's messages
    // out of every place at once. `selected` holds the message ids (snowflakes are unique everywhere) and `where` says
    // which chat each one is in; `touched` is every chat shown while selecting, so they can all be redrawn at the end.
    const bulkDelete = {
        active:false,
        // The chat on screen now (it follows CHANNEL_SELECT).
        channelId:null,
        selected:new Set(),
        where:new Map(),
        touched:new Set(),
        deleting:false,
        progress:0,
        total:0,
        deletedSession:0,
        managePermission:undefined,
        // Manage Messages in the selecting chat, worked out once per selection instead of once per row.
        manageFor:null, manage:false,
        // The last list of selectable messages, reused while the chat, kept messages and options are unchanged.
        selectable:null,
        subscribed:false,
        // "channelId:id" -> the redraw whose restore hasn't run yet ({content, temp}), so overlapping redraws keep the real text.
        redrawing:new Map(),
        // "channelId:id" of live messages this run is deleting right now: Keep deleted messages lets them go instead of keeping them.
        removing:new Set(),
        // Messages this run has tried so far (deleted or failed), for the progress text.
        attempted:0,
        // Each delete run gets a number; a run that was stopped (chat left, account switched, feature off) sees a newer one.
        run:0
    };
    function bulkDeleteInit(flux) {
        if (bulkDelete.subscribed || !flux || typeof flux.subscribe !== "function") return;
        bulkDelete.subscribed = true;
        try {
            flux.subscribe("CHANNEL_SELECT", event => {
                const nextId = event && (event.channelId || event.id);
                if (!bulkDelete.active || !nextId) return;
                // The new chat draws its own circles as its rows are drawn; only remember it for the redraw at the end.
                bulkDelete.channelId = String(nextId);
                bulkDelete.touched.add(bulkDelete.channelId);
                bulkDelete.manageFor = null;
                // Rows already in the list when the chat opens are drawn once the chat is on screen.
                if (!bulkDelete.deleting) later(() => { if (bulkDelete.active && bulkDelete.channelId === String(nextId)) bulkDeleteRedrawChannel(String(nextId)); }, 450, false);
            });
            flux.subscribe("LOGOUT", () => { if (bulkDelete.active) bulkDeleteCancel(); });
            // Switching accounts goes straight to a new CONNECTION_OPEN with no LOGOUT: the rest of a run would have been
            // sent with the other account's token.
            flux.subscribe("CONNECTION_OPEN", event => {
                const user = event && event.user;
                if (bulkDelete.active && bulkDelete.userId && user && user.id && String(user.id) !== bulkDelete.userId) bulkDeleteCancel();
            });
            // A selected message someone else (or another of your devices) deleted can't be deleted again: drop it, so the
            // count stays right and Delete doesn't send a request that can only fail.
            flux.subscribe("MESSAGE_DELETE", event => {
                if (bulkDelete.active && !bulkDelete.deleting && event && bulkDelete.where.get(String(event.id)) === String(event.channelId) &&
                    bulkDeleteDrop(event.id)) notify("bulkDelete");
            });
            flux.subscribe("MESSAGE_DELETE_BULK", event => {
                if (!bulkDelete.active || bulkDelete.deleting || !event || !Array.isArray(event.ids)) return;
                let changed = false;
                for (let i = 0; i < event.ids.length; i++) if (bulkDelete.where.get(String(event.ids[i])) === String(event.channelId) && bulkDeleteDrop(event.ids[i])) changed = true;
                if (changed) notify("bulkDelete");
            });
        } catch (_) { void _; }
    }
    function bulkDeleteCanManage(channelId) {
        if (!channelId) return false;
        const channel = receivedChannel(channelId);
        if (!channel || !channel.guild_id || channel.type === 1 || channel.type === 3) return false;
        let perm = bulkDelete.managePermission;
        if (perm === undefined) {
            const p = inspectedExport(1082, "Permissions");
            perm = bulkDelete.managePermission = p && p.MANAGE_MESSAGES != null ? p.MANAGE_MESSAGES : null;
        }
        if (perm == null) return false;
        const store = permissions || (permissions = inspectedExport(5176, "default") || inspectedExport(5176));
        if (!store || typeof store.can !== "function") return false;
        try { return !!(permissionsCanOrig ? permissionsCanOrig(perm, channel) : store.can(perm, channel)); } catch (_) { return false; }
    }
    function bulkDeleteManageCached(channelId) {
        const chId = String(channelId);
        if (bulkDelete.manageFor !== chId) { bulkDelete.manageFor = chId; bulkDelete.manage = bulkDeleteCanManage(chId); }
        return bulkDelete.manage;
    }
    function bulkDeleteAdd(channelId, id) {
        id = String(id); channelId = String(channelId);
        bulkDelete.selected.add(id);
        bulkDelete.where.set(id, channelId);
        bulkDelete.touched.add(channelId);
    }
    function bulkDeleteDrop(id) {
        id = String(id);
        bulkDelete.where.delete(id);
        return bulkDelete.selected.delete(id);
    }
    function bulkDeleteClear() { bulkDelete.selected.clear(); bulkDelete.where.clear(); }
    // Selected message ids by chat, in the order the chats were first picked from.
    function bulkDeleteByChat() {
        const out = new Map();
        bulkDelete.selected.forEach(id => {
            const ch = bulkDelete.where.get(id) || bulkDelete.channelId;
            let list = out.get(ch);
            if (!list) out.set(ch, list = []);
            list.push(id);
        });
        return out;
    }
    // Where a chat is, for the review list: server and channel, or the person or group of a DM.
    function bulkDeletePlace(channelId) {
        let channel = null;
        try { channel = receivedChannel(channelId); } catch (_) { void _; }
        const gId = channel && (channel.guild_id || channel.guildId);
        let guildName = "";
        if (gId) {
            const guilds = inspectedExport(5115, "default");
            try { const guild = guilds && typeof guilds.getGuild === "function" ? guilds.getGuild(gId) : null; if (guild && typeof guild.name === "string") guildName = guild.name; } catch (_) { void _; }
        }
        let name = "";
        if (channel) {
            if (gId) {
                name = typeof channel.name === "string" ? channel.name.trim() : "";
                if (name && features.cleanChannels) name = channelNameFormat(channel, name);
            } else if (channel.type === 3) name = mutualGroupName(channel);
            else if (channel.type === 1) {
                let user = null;
                try { user = userStore && channel.recipients && channel.recipients.length ? userStore.getUser(channel.recipients[0]) : null; } catch (_) { void _; }
                name = user ? String(user.globalName || user.username || "") : "";
            }
        }
        return {id:String(channelId), guildId:gId ? String(gId) : "", guildName, dm:!gId, group:!!channel && channel.type === 3,
            name:name || tr("Unknown chat")};
    }
    function bulkDeleteCanSelect(message, channelId, isCachedDeleted, manage) {
        if (!message || typeof message !== "object") return false;
        const id = message.id;
        if (!id) return false;
        const chId = channelId || message.channel_id || message.channelId;
        if (isCachedDeleted === undefined && chId && features.noDelete && enabled("noDelete") && deleted.size) {
            const bucket = deletedByChannel.get(chId);
            isCachedDeleted = !!(bucket && bucket.has(deletedKey(chId, id)));
        }
        if (isCachedDeleted) return !!settings.bulkDeleteIncludeCached;
        if (message.state && message.state !== "SENT") return false;
        if ((Number(message.flags) || 0) & 64) return false;
        const sets = gesture.typeSets || (gesture.typeSets = inspectedExport(1071, "MessageTypesSets"));
        try { if (sets && sets.UNDELETABLE && typeof sets.UNDELETABLE.has === "function" && sets.UNDELETABLE.has(message.type)) return false; } catch (_) { void _; }
        if (gestureOwn(message)) return true;
        return manage !== undefined ? !!manage : bulkDeleteCanManage(chId);
    }
    // Discord keeps a row until its message record changes, so its text changes for a moment (a zero-width space) and is
    // put back, like Translate and Keep deleted messages do. Only content is sent: feeding the record's own embeds and
    // components back through updateMessageRecord would run Discord's raw-API transforms on already transformed data.
    // Every restore goes out from one timer, instead of one timer per message.
    function bulkDeleteRedrawIds(channelId, ids) {
        if (!channelId || !ids || !ids.length) return;
        let d = dispatcher;
        if (!d) {
            const mod = inspectedExport(572, "default");
            if (mod && typeof mod.dispatch === "function") d = dispatcher = mod.dispatch.bind(mod);
        }
        if (typeof d !== "function") return;
        const store = msgStore || (msgStore = inspectedExport(6168, "default"));
        if (!store || typeof store.getMessage !== "function") return;
        const restores = [], pending = bulkDelete.redrawing;
        // Kept deleted messages are drawn from Keep deleted messages' own copy, not the store's record, so changing the
        // record's text never reached them: Discord saw the same copy, skipped the row, and its circle stayed after the
        // delete finished or selection was cancelled (#138). They get a fresh copy instead, and one store change redraws them.
        const bucket = features.noDelete && enabled("noDelete") && deletedByChannel.get(channelId);
        let keptChanged = false;
        for (let i = 0; i < ids.length; i++) {
            const id = String(ids[i]);
            const kept = bucket && bucket.get(deletedKey(channelId, id));
            if (kept) { kept.message = markDeleted(kept.message); keptChanged = true; continue; }
            let msg = null;
            try { msg = store.getMessage(channelId, id); } catch (_) { void _; }
            // Not in the store means it isn't drawn either: nothing to redraw.
            if (!msg) continue;
            const key = channelId + ":" + id, live = typeof msg.content === "string" ? msg.content : "";
            // A second redraw before the first one's restore (a quick second tap, Select all right after Select Messages)
            // used to read the marked text as the real one and put that back, leaving a zero-width space in the message.
            const was = pending.get(key);
            const content = was && live === was.temp ? was.content : live, temp = content + "\u200b";
            try { d({type:"MESSAGE_UPDATE", message:{id, channel_id:channelId, content:temp}}); } catch (_) { continue; }
            const entry = {id, channel_id:channelId, content, temp};
            pending.set(key, entry);
            restores.push(entry);
        }
        if (keptChanged) {
            invalidateDeleted();
            try { if (typeof store.emitChange === "function") store.emitChange(); } catch (_) { void _; }
        }
        if (restores.length) later(() => {
            for (let i = 0; i < restores.length; i++) {
                const entry = restores[i], key = entry.channel_id + ":" + entry.id;
                // A newer redraw of this message puts the text back itself.
                if (pending.get(key) !== entry) continue;
                pending.delete(key);
                // Only while the message still shows the marked copy: an edit (or another feature's restore) that landed in
                // between is newer than what was read, and used to be overwritten with the old text.
                let now = null;
                try { now = store.getMessage(entry.channel_id, entry.id); } catch (_) { void _; }
                if (!now || typeof now.content === "string" && now.content !== entry.temp) continue;
                try { d({type:"MESSAGE_UPDATE", message:{id:entry.id, channel_id:entry.channel_id, content:entry.content}}); } catch (_) { void _; }
            }
        }, 35);
    }
    // Kept deleted messages can only stay selected while they can be selected: Include kept deleted messages (or Keep
    // deleted messages) turned off, or a selected message someone deleted being kept, used to leave them counted without
    // a circle, and Delete removed them from the kept list anyway.
    function bulkDeletePruneKept() {
        if (!bulkDelete.active || bulkDelete.deleting || !bulkDelete.selected.size) return false;
        if (features.noDelete && enabled("noDelete") && settings.bulkDeleteIncludeCached) return false;
        const dropped = [];
        bulkDelete.selected.forEach(id => {
            const chId = bulkDelete.where.get(id), bucket = chId && deletedByChannel.get(chId);
            if (bucket && bucket.has(deletedKey(chId, id))) dropped.push(id);
        });
        if (!dropped.length) return false;
        dropped.forEach(bulkDeleteDrop);
        notify("bulkDelete");
        return true;
    }
    function bulkDeleteChannelSelectableIds(channelId) {
        if (!channelId) return [];
        const store = msgStore || (msgStore = inspectedExport(6168, "default"));
        let messages = null;
        try { messages = store && typeof store.getMessages === "function" ? store.getMessages(channelId) : null; } catch (_) { void _; }
        const me = currentUser(), meId = me && me.id;
        const includeCached = !!(features.noDelete && enabled("noDelete") && settings.bulkDeleteIncludeCached);
        // ChannelMessages is immutable: the same object means the same messages. The bar asks on every render and tap.
        const cache = bulkDelete.selectable;
        if (cache && cache.channelId === channelId && cache.messages === messages && cache.revision === deletedRevision &&
            cache.includeCached === includeCached && cache.meId === meId && messages) return cache.ids;
        const manage = bulkDeleteCanManage(channelId);
        const out = [], seen = new Set();
        const addIfSelectable = (msg, isCached) => {
            if (!msg || !msg.id) return;
            const id = String(msg.id);
            if (seen.has(id)) return;
            seen.add(id);
            if (bulkDeleteCanSelect(msg, channelId, isCached, manage)) out.push(id);
        };
        try {
            const arr = messages && Array.isArray(messages._array) ? messages._array : null;
            if (arr) for (let i = 0; i < arr.length; i++) addIfSelectable(arr[i], undefined);
            else if (messages && typeof messages.forEach === "function") messages.forEach(m => addIfSelectable(m, undefined));
        } catch (_) { void _; }
        if (includeCached) {
            const bucket = deletedByChannel.get(channelId);
            if (bucket) bucket.forEach(entry => addIfSelectable(entry && entry.message, true));
        }
        bulkDelete.selectable = {channelId, messages, revision:deletedRevision, includeCached, meId, ids:out};
        return out;
    }
    // Every selectable message plus anything still selected, each once.
    function bulkDeleteRedrawChannel(channelId, extra) {
        if (!channelId) return;
        const ids = bulkDeleteChannelSelectableIds(channelId).slice();
        const seen = new Set(ids);
        const add = id => { if (!seen.has(id)) { seen.add(id); ids.push(id); } };
        bulkDelete.selected.forEach(id => { if (bulkDelete.where.get(id) === String(channelId)) add(id); });
        if (extra) extra.forEach(add);
        bulkDeleteRedrawIds(channelId, ids);
    }
    // Every chat the selection has been in or looked at, once each.
    function bulkDeleteRedrawAll(extra) {
        const chats = new Set(bulkDelete.touched);
        if (bulkDelete.channelId) chats.add(bulkDelete.channelId);
        bulkDelete.where.forEach(ch => chats.add(ch));
        if (extra) extra.forEach(ch => chats.add(ch));
        chats.forEach(ch => bulkDeleteRedrawChannel(ch));
    }
    function bulkDeleteStart(channelId, message) {
        if (!enabled("bulkDelete") || !channelId) return;
        patchHit("bulkDelete");
        const chId = String(channelId);
        if (bulkDelete.active) {
            // Already selecting (the long press menu of another chat): this message just joins the selection.
            bulkDelete.channelId = chId;
            bulkDelete.manageFor = null;
            if (message && message.id && bulkDeleteCanSelect(message, chId, undefined)) { bulkDeleteAdd(chId, message.id); notify("bulkDelete"); bulkDeleteRedrawIds(chId, [String(message.id)]); }
            return;
        }
        haptic("IMPACT_MEDIUM");
        // The bar takes the composer's place, so an open keyboard would only hide the messages you're picking.
        try { if (RN && RN.Keyboard && typeof RN.Keyboard.dismiss === "function") RN.Keyboard.dismiss(); } catch (_) { void _; }
        animateLayout();
        bulkDelete.active = true;
        bulkDelete.deleting = false;
        bulkDelete.progress = 0;
        bulkDelete.total = 0;
        bulkDelete.channelId = chId;
        bulkDelete.manageFor = null;
        bulkDelete.selectable = null;
        const me = currentUser();
        bulkDelete.userId = me && me.id ? String(me.id) : null;
        bulkDeleteClear();
        bulkDelete.touched.clear();
        bulkDelete.touched.add(chId);
        if (message && message.id && bulkDeleteCanSelect(message, chId, undefined)) bulkDeleteAdd(chId, message.id);
        notify("bulkDelete");
        bulkDeleteRedrawChannel(chId);
    }
    function bulkDeleteCancel() {
        if (!bulkDelete.active) return;
        const prevChats = new Set(bulkDelete.touched);
        if (bulkDelete.channelId) prevChats.add(bulkDelete.channelId);
        bulkDelete.where.forEach(ch => prevChats.add(ch));
        // A run stopped halfway still says what it removed, instead of looking like nothing happened.
        const stoppedAfter = bulkDelete.deleting ? bulkDelete.progress : 0;
        bulkDelete.run++;
        bulkDelete.removing.clear();
        bulkDelete.attempted = 0;
        animateLayout();
        bulkDelete.active = false;
        bulkDelete.deleting = false;
        bulkDelete.progress = 0;
        bulkDelete.total = 0;
        bulkDelete.channelId = null;
        const prevSelected = new Map(bulkDelete.where);
        bulkDeleteClear();
        bulkDelete.touched.clear();
        notify("bulkDelete");
        prevChats.forEach(ch => {
            const picked = [];
            prevSelected.forEach((where, id) => { if (where === ch) picked.push(id); });
            bulkDeleteRedrawChannel(ch, picked);
        });
        bulkDelete.manageFor = null;
        bulkDelete.selectable = null;
        if (stoppedAfter > 0) reviewToast(reviewUI(), pl(stoppedAfter, "Deleted {n} message", "Deleted {n} messages"), bcIcon(5978, "TrashIcon"));
    }
    function bulkDeleteToggleMessage(channelId, messageId) {
        if (!bulkDelete.active || bulkDelete.deleting) return false;
        const chId = String(channelId || bulkDelete.channelId || "");
        if (!chId) return false;
        const id = String(messageId || "");
        if (!id) return false;
        const store = msgStore || (msgStore = inspectedExport(6168, "default"));
        let msg = null;
        try { if (store && typeof store.getMessage === "function") msg = store.getMessage(chId, id); } catch (_) { void _; }
        if (!bulkDeleteCanSelect(msg, chId, undefined, bulkDeleteManageCached(chId))) return true;
        haptic("SELECTION");
        if (bulkDelete.selected.has(id)) bulkDeleteDrop(id);
        else bulkDeleteAdd(chId, id);
        notify("bulkDelete");
        bulkDeleteRedrawIds(chId, [id]);
        return true;
    }
    function bulkDeleteSelectAll() {
        if (!bulkDelete.active || bulkDelete.deleting || !bulkDelete.channelId) return;
        const chId = bulkDelete.channelId;
        const selectable = bulkDeleteChannelSelectableIds(chId);
        if (!selectable.length) return;
        haptic("SELECTION");
        const allSelected = selectable.every(id => bulkDelete.selected.has(id));
        const changed = [];
        if (allSelected) {
            selectable.forEach(id => {
                if (bulkDeleteDrop(id)) changed.push(id);
            });
        } else {
            selectable.forEach(id => {
                if (!bulkDelete.selected.has(id)) {
                    bulkDeleteAdd(chId, id);
                    changed.push(id);
                }
            });
        }
        notify("bulkDelete");
        if (changed.length) bulkDeleteRedrawIds(chId, changed);
    }
    function bulkDeleteInterceptTap(event) {
        if (!enabled("bulkDelete") || !bulkDelete.active) return false;
        const data = event && event.nativeEvent;
        const id = data && data.messageId;
        const chId = data && data.channelId || bulkDelete.channelId;
        if (!id) return true;
        return bulkDeleteToggleMessage(chId, id);
    }
    function bulkDeleteConfirmAndRun() {
        if (!bulkDelete.active || bulkDelete.deleting || !bulkDelete.selected.size) return;
        bulkDeletePruneKept();
        if (!bulkDelete.selected.size) return;
        const count = bulkDelete.selected.size, chats = bulkDeleteByChat().size;
        if (!settings.bulkDeleteConfirm) {
            bulkDeleteExecute();
            return;
        }
        // Across several chats the dialog says so: the messages aren't all in front of you.
        const body = chats > 1 ?
            pl(chats, "Are you sure you want to delete your selection from {n} chat? Messages selected: {count}. This can't be undone.",
                "Are you sure you want to delete your selection from {n} chats? Messages selected: {count}. This can't be undone.", {count}) :
            pl(count, "Are you sure you want to delete {n} selected message? This can't be undone.",
                "Are you sure you want to delete {n} selected messages? This can't be undone.");
        const ui = reviewUI();
        if (ui.alerts && typeof ui.alerts.show === "function") {
            try { ui.alerts.show({title:pl(count, "Delete {n} message?", "Delete {n} messages?"), body, confirmText:tr("Delete"), cancelText:tr("Cancel"), onConfirm:bulkDeleteExecute}); return; } catch (_) { void _; }
        }
        if (RN && RN.Alert) RN.Alert.alert(pl(count, "Delete {n} message?", "Delete {n} messages?"), body, [{text:tr("Cancel"), style:"cancel"}, {text:tr("Delete"), style:"destructive", onPress:bulkDeleteExecute}]);
    }
    // Discord's DELETE /messages/:id. Its route bucket allows about 5 deletes per 5 seconds: one every 1.1 s rarely meets a
    // 429, and when one comes the wait it asks for (retryAfter, in seconds) is honoured before trying that message again.
    const BULK_DELETE_GAP_MS = 1100, BULK_DELETE_RETRIES = 3;
    // A server hiccup (5xx) or a dropped connection (no status) is worth another try after a growing wait; 4xx answers
    // other than 429 (no permission, too old, unknown channel) won't change.
    function bulkDeleteRetryable(info) { return info.status === 429 || info.status === 0 || info.status >= 500; }
    function bulkDeleteError(error) {
        const status = error && (error.status || error.statusCode || error.body && error.body.status);
        const body = error && error.body;
        const retry = Number(error && (error.retryAfter != null ? error.retryAfter : body && (body.retry_after != null ? body.retry_after : body.retryAfter)));
        return {status:Number(status) || 0, retryMs:Number.isFinite(retry) && retry > 0 ? Math.min(60000, Math.ceil(retry * 1000)) : 0};
    }
    function bulkDeleteExecute() {
        if (!bulkDelete.active || bulkDelete.deleting || !bulkDelete.selected.size) return;
        // Oldest first within each chat (snowflakes compare by length, then text), the order they were written; chats in
        // the order they were first picked from.
        const byChat = bulkDeleteByChat();
        const cachedEntries = [], liveItems = [];
        const keepCached = settings.bulkDeleteIncludeCached && features.noDelete && enabled("noDelete");
        byChat.forEach((list, chId) => {
            list.sort((a, b) => a.length - b.length || (a < b ? -1 : a > b ? 1 : 0));
            const bucket = deletedByChannel.get(chId);
            list.forEach(id => {
                const entry = bucket && bucket.get(deletedKey(chId, id));
                if (entry) {
                    // Can't be selected now (see bulkDeletePruneKept): leave them kept.
                    if (keepCached) cachedEntries.push(entry); else bulkDeleteDrop(id);
                } else liveItems.push({chId, id});
            });
        });
        if (!cachedEntries.length && !liveItems.length) { notify("bulkDelete"); return; }
        const run = ++bulkDelete.run;
        bulkDelete.deleting = true;
        bulkDelete.total = cachedEntries.length + liveItems.length;
        bulkDelete.progress = 0;
        bulkDelete.attempted = 0;
        bulkDelete.removing.clear();
        haptic("IMPACT_MEDIUM");

        // Kept deleted messages are already gone from Discord: remove them here, in one batch.
        if (cachedEntries.length) {
            cachedEntries.forEach(entry => dropDeleted(deletedKey(entry.channelId, entry.id)));
            invalidateDeleted();
            persistDeleted();
            dispatchRemovals(cachedEntries);
            cachedEntries.forEach(entry => bulkDeleteDrop(entry.id));
            bulkDelete.progress += cachedEntries.length;
            bulkDelete.attempted += cachedEntries.length;
            bulkDelete.deletedSession += cachedEntries.length;
        }
        notify("bulkDelete");
        if (!liveItems.length) { bulkDeleteFinish(bulkDelete.progress, []); return; }

        const actions = msgActions || (msgActions = inspectedExport(6063, "default"));
        if (!actions || typeof actions.deleteMessage !== "function") { bulkDeleteFinish(bulkDelete.progress, liveItems.map(item => item.id)); return; }
        const failed = [];
        let idx = 0, tries = 0;
        function step() {
            if (run !== bulkDelete.run || !bulkDelete.active || !bulkDelete.deleting) return;
            // Signed in as someone else now: stop before another request goes out with their token.
            const me = currentUser();
            if (bulkDelete.userId && !(me && String(me.id) === bulkDelete.userId)) { bulkDeleteCancel(); return; }
            if (idx >= liveItems.length) { bulkDeleteFinish(bulkDelete.progress, failed); return; }
            const {chId, id} = liveItems[idx], key = deletedKey(chId, id);
            let p;
            bulkDelete.removing.add(key);
            try { p = actions.deleteMessage(chId, id, false); } catch (error) { p = Promise.reject(error); }
            Promise.resolve(p).then(() => null, error => error || {}).then(error => {
                bulkDelete.removing.delete(key);
                if (run !== bulkDelete.run) return;
                const info = error && bulkDeleteError(error);
                if (info && bulkDeleteRetryable(info) && tries < BULK_DELETE_RETRIES) {
                    // Rate limited: same message again after the wait Discord asked for. Otherwise 2.2 s, 4.4 s, 8.8 s.
                    tries++;
                    later(step, Math.max(info.retryMs, info.status === 429 ? BULK_DELETE_GAP_MS : BULK_DELETE_GAP_MS << tries), false);
                    return;
                }
                idx++; tries = 0;
                bulkDelete.attempted++;
                // 404: someone else already deleted it, which is what you wanted.
                if (!error || info.status === 404) {
                    // Keep deleted messages keeps your own deletions too; a bulk delete is meant to clear them for real.
                    const kept = deleted.size && dropDeleted(deletedKey(chId, id));
                    if (kept) { invalidateDeleted(); persistDeleted(); dispatchRemovals([kept]); }
                    bulkDeleteDrop(id);
                    bulkDelete.progress++;
                    bulkDelete.deletedSession++;
                } else failed.push(id);
                notify("bulkDelete");
                if (idx >= liveItems.length) bulkDeleteFinish(bulkDelete.progress, failed);
                else later(step, BULK_DELETE_GAP_MS, false);
            });
        }
        step();
    }
    // Messages that couldn't be deleted stay selected, so you can see which ones are left and try again.
    function bulkDeleteFinish(count, failed) {
        const left = failed && failed.length ? failed.map(id => [id, bulkDelete.where.get(String(id)) || bulkDelete.channelId]) : [];
        bulkDelete.run++;
        bulkDelete.removing.clear();
        bulkDelete.attempted = 0;
        bulkDelete.deleting = false;
        bulkDelete.progress = 0;
        bulkDelete.total = 0;
        if (left.length && bulkDelete.active) {
            bulkDeleteClear();
            left.forEach(([id, ch]) => bulkDeleteAdd(ch, id));
            notify("bulkDelete");
            haptic("IMPACT_MEDIUM");
            const body = pl(left.length, "{n} message couldn't be deleted. It's still selected, so you can try again.",
                "{n} messages couldn't be deleted. They're still selected, so you can try again.");
            if (RN && RN.Alert && typeof RN.Alert.alert === "function") RN.Alert.alert(tr("Some messages weren't deleted"), body);
            if (count > 0) reviewToast(reviewUI(), pl(count, "Deleted {n} message", "Deleted {n} messages"), bcIcon(5978, "TrashIcon"));
            return;
        }
        animateLayout();
        bulkDelete.active = false;
        const chats = new Set(bulkDelete.touched);
        if (bulkDelete.channelId) chats.add(bulkDelete.channelId);
        bulkDelete.channelId = null;
        bulkDeleteClear();
        bulkDelete.touched.clear();
        notify("bulkDelete");
        chats.forEach(ch => bulkDeleteRedrawChannel(ch));
        bulkDelete.manageFor = null;
        bulkDelete.selectable = null;
        if (count > 0) {
            reviewToast(reviewUI(), pl(count, "Deleted {n} message", "Deleted {n} messages"), bcIcon(5978, "TrashIcon"));
        }
    }
    function bulkDeleteSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message, channel = props && props.channel;
        if (!enabled("bulkDelete") || !React || !tree || !message || !message.id) return tree;
        const channelId = channel && channel.id || message.channel_id || message.channelId;
        if (!channelId || !bulkDeleteCanSelect(message, String(channelId), undefined)) return tree;
        let deleteText = "";
        try {
            const loc = locale || (locale = inspectedExport(1113));
            if (loc && loc.intl && loc.t && loc.t["AMvpS4"]) deleteText = String(loc.intl.string(loc.t["AMvpS4"]) || "");
        } catch (_) { void _; }
        const isDeleteRow = child => {
            if (!child || typeof child !== "object" || !child.props) return false;
            const p = child.props;
            if (p.variant === "danger" || p.color === "danger" || p.destructive === true || p.isDestructive === true) return true;
            const label = typeof p.label === "string" ? p.label : "";
            return !!(label && (deleteText && label === deleteText || label === tr("Delete Message") || /delete message/i.test(label)));
        };
        let added = false;
        const Icon = bcIcon(7683, "CircleCheckIcon");
        const onPress = function () {
            const sheets = reviewUI().sheets;
            try { if (sheets && typeof sheets.hideActionSheet === "function") sheets.hideActionSheet("MessageLongPressActionSheet"); } catch (_) { void _; }
            if (props && typeof props.onClose === "function") try { props.onClose(); } catch (_) { void _; }
            later(() => bulkDeleteStart(String(channelId), message), 60, false);
        };
        // First pass: place right under Delete Message when Delete Message is in the sheet.
        const withUnderDelete = cloneTree(tree, function (node, nodeProps) {
            if (added || !Array.isArray(nodeProps.children)) return nodeProps;
            if (nodeProps.children.some(child => child && child.key === "bettercord-bulk-delete")) { added = true; return nodeProps; }
            const delIndex = nodeProps.children.findIndex(isDeleteRow);
            if (delIndex < 0) return nodeProps;
            const template = nodeProps.children[delIndex], icon = template.props.icon;
            const row = React.cloneElement(template, {
                key:"bettercord-bulk-delete",
                label:tr("Select Messages"),
                arrow:false,
                variant:undefined,
                color:undefined,
                destructive:undefined,
                isDestructive:undefined,
                disabled:false,
                icon:icon && icon.props && "IconComponent" in icon.props ? React.cloneElement(icon, {IconComponent:Icon}) : icon,
                onPress
            });
            added = true;
            const index = delIndex + 1;
            return cloneRecord(nodeProps, {children:nodeProps.children.slice(0, index).concat([row], nodeProps.children.slice(index))});
        }, 0, () => added);
        if (added) return withUnderDelete;
        // Fallback (e.g. a cached deleted message whose sheet has no Delete Message row): place at the end of the sheet's action rows, like Translate.
        return cloneTree(tree, function (node, nodeProps) {
            if (added || !Array.isArray(nodeProps.children)) return nodeProps;
            const rows = nodeProps.children.filter(child => child && child.props && typeof child.props.label === "string" && typeof child.props.onPress === "function");
            if (!rows.length || nodeProps.children.some(child => child && child.key === "bettercord-bulk-delete")) return nodeProps;
            added = true;
            const template = rows[rows.length - 1], icon = template.props.icon;
            const row = React.cloneElement(template, {
                key:"bettercord-bulk-delete",
                label:tr("Select Messages"),
                arrow:false,
                variant:undefined,
                color:undefined,
                destructive:undefined,
                isDestructive:undefined,
                disabled:false,
                icon:icon && icon.props && "IconComponent" in icon.props ? React.cloneElement(icon, {IconComponent:Icon}) : icon,
                onPress
            });
            const index = nodeProps.children.indexOf(template) + 1;
            return cloneRecord(nodeProps, {children:nodeProps.children.slice(0, index).concat([row], nodeProps.children.slice(index))});
        }, 0, () => added);
    }
    // The selection bar takes the composer's own slot while you select (like Telegram or Discord on desktop): typing is
    // pointless then, and the message list already keeps that space clear for the composer, so no message is ever
    // covered (#94). The top of the chat stays free for the Translate pill.
    const BULK_BAR_DARK = {
        wrap:{position:"absolute", left:0, right:0, bottom:0, zIndex:100, elevation:12, justifyContent:"center", paddingHorizontal:10,
            backgroundColor:"#1a1a1e"},
        bar:{flexDirection:"row", alignItems:"center", gap:10, paddingLeft:8, paddingRight:6, paddingVertical:6, borderRadius:24,
            backgroundColor:"#2b2d31", borderWidth:1, borderColor:"#ffffff18"},
        badge:{minWidth:28, height:28, borderRadius:14, paddingHorizontal:8, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f2"},
        badgeMuted:{minWidth:28, height:28, borderRadius:14, paddingHorizontal:8, alignItems:"center", justifyContent:"center", backgroundColor:"#4e505880"},
        badgeText:{color:"#ffffff", fontSize:13, fontWeight:"700"},
        title:{color:"#f2f3f5", fontSize:14, fontWeight:"600"},
        link:{color:"#00a8fc", fontSize:12, fontWeight:"600"},
        pillText:{color:"#dbdee1", fontSize:13, fontWeight:"600"},
        del:{flexDirection:"row", alignItems:"center", gap:6, height:36, paddingHorizontal:14, borderRadius:18, backgroundColor:"#f23f43"},
        delDisabled:{opacity:0.4},
        delText:{color:"#ffffff", fontSize:13, fontWeight:"700"},
        close:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#4e50584d"}
    };
    function useBulkBarStyles() {
        return useThemed("bulkDeleteBar", c => ({
            wrap:cloneRecord(BULK_BAR_DARK.wrap, {backgroundColor:c.CHANNEL_BACKGROUND_DEFAULT || c.BACKGROUND_BASE_LOWER}),
            bar:cloneRecord(BULK_BAR_DARK.bar, {backgroundColor:c.BACKGROUND_SURFACE_HIGHEST || c.BACKGROUND_FLOATING || c.CARD_BACKGROUND_DEFAULT || c.BACKGROUND_BASE_LOW, borderColor:c.BORDER_SUBTLE}),
            badge:cloneRecord(BULK_BAR_DARK.badge, {backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}),
            badgeMuted:cloneRecord(BULK_BAR_DARK.badgeMuted, {backgroundColor:c.BACKGROUND_MOD_STRONG || "#4e505880"}),
            badgeText:BULK_BAR_DARK.badgeText,
            title:cloneRecord(BULK_BAR_DARK.title, {color:c.TEXT_STRONG}),
            link:cloneRecord(BULK_BAR_DARK.link, {color:c.TEXT_LINK || "#00a8fc"}),
            pillText:cloneRecord(BULK_BAR_DARK.pillText, {color:c.TEXT_DEFAULT}),
            del:cloneRecord(BULK_BAR_DARK.del, {backgroundColor:c.STATUS_DANGER || "#f23f43"}),
            delDisabled:BULK_BAR_DARK.delDisabled,
            delText:BULK_BAR_DARK.delText,
            close:cloneRecord(BULK_BAR_DARK.close, {backgroundColor:c.BACKGROUND_MOD_SUBTLE})
        }), BULK_BAR_DARK);
    }
    function BulkDeleteBar(props) {
        useSettings("bulkDelete");
        useLanguage();
        // Every hook runs before the early return, so starting or ending a selection never changes the hook order.
        const s = useBulkBarStyles();
        // The composer's measured height (the same store JumpToPresentButton reads): the bar fills exactly that slot.
        // (inspectedExport needs a key; this reads the whole module, in case it loaded before Bettercord could keep it.)
        if (!chatHeight) try { chatHeight = safeRequire(9944) || null; } catch (_) { void _; }
        const heightMod = chatHeight;
        let inputHeight = 0;
        try {
            if (heightMod && typeof heightMod.useBestActiveChatInputContainerHeight === "function")
                inputHeight = heightMod.useBestActiveChatInputContainerHeight();
            else if (heightMod && typeof heightMod.useChatInputContainerHeight === "function")
                inputHeight = heightMod.useChatInputContainerHeight(0);
        } catch (_) { void _; }
        const shown = enabled("bulkDelete") && bulkDelete.active && !!React && !!RN;
        // Android's Back leaves selection first, like every other selection mode, instead of leaving the chat.
        React.useEffect(() => {
            const back = shown && RN.BackHandler;
            if (!back || typeof back.addEventListener !== "function") return undefined;
            const sub = back.addEventListener("hardwareBackPress", () => {
                if (!bulkDelete.active) return false;
                if (!bulkDelete.deleting) bulkDeleteCancel();
                return true;
            });
            return () => { try { sub && typeof sub.remove === "function" && sub.remove(); } catch (_) { void _; } };
        }, [shown]);
        if (!shown) return null;
        const Press = inspectedExport(6866, "PressableOpacity") || RN.TouchableOpacity || RN.Pressable || RN.View;
        const count = bulkDelete.selected.size;
        const deleting = bulkDelete.deleting;
        const selectable = deleting ? [] : bulkDeleteChannelSelectableIds(bulkDelete.channelId);
        const allSelected = selectable.length > 0 && bulkDelete.selected.size >= selectable.length && selectable.every(id => bulkDelete.selected.has(id));
        const Trash = bcIcon(5978, "TrashIcon"), Close = bcIcon(6980, "CircleXIcon");
        const chats = deleting ? 1 : bulkDeleteByChat().size;
        const statusText = deleting ?
            tr("Deleting {done} of {total}…", {done:Math.min(bulkDelete.attempted + 1, bulkDelete.total), total:bulkDelete.total}) :
            chats > 1 ? pl(chats, "{count} selected in {n} chat", "{count} selected in {n} chats", {count}) : tr("{n} selected", {n:count});
        const height = Math.max(56, Number.isFinite(inputHeight) && inputHeight > 0 ? inputHeight : 0);
        // A plain view placed with layout, never a native-driven transform or popIn wrapper: on Android those draw the bar
        // where it belongs but leave its touch area behind (#82). The slot takes every touch, so the hidden composer
        // underneath can't be tapped by accident.
        return el(RN.View, {collapsable:false, onStartShouldSetResponder:() => true, style:[s.wrap, {height}]},
            el(RN.View, {style:s.bar, collapsable:false, accessible:false, accessibilityRole:"toolbar"},
                el(RN.View, {style:count > 0 ? s.badge : s.badgeMuted},
                    el(RN.Text, {style:s.badgeText}, String(count))),
                el(RN.View, {style:{flex:1, gap:1}},
                    el(RN.Text, {style:s.title, numberOfLines:1}, statusText),
                    !deleting && (selectable.length > 0 || count > 0) ? el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:14}},
                        selectable.length > 0 ? el(Press, {
                            onPress:bulkDeleteSelectAll,
                            accessibilityRole:"button",
                            accessibilityLabel:tr(allSelected ? "Deselect all" : "Select all"),
                            hitSlop:{top:8, bottom:8, left:8, right:8}
                        }, el(RN.Text, {style:s.link, numberOfLines:1}, tr(allSelected ? "Deselect all" : "Select all"))) : null,
                        count > 0 ? el(Press, {
                            onPress:bulkDeleteReview,
                            accessibilityRole:"button",
                            accessibilityLabel:tr("Review"),
                            hitSlop:{top:8, bottom:8, left:8, right:8}
                        }, el(RN.Text, {style:s.link, numberOfLines:1}, tr("Review"))) : null) : null),
                !deleting ? el(Press, {
                    onPress:count > 0 ? bulkDeleteConfirmAndRun : undefined,
                    disabled:count === 0,
                    accessibilityRole:"button",
                    accessibilityLabel:tr("Delete"),
                    accessibilityState:{disabled:count === 0},
                    hitSlop:{top:8, bottom:8, left:4, right:4},
                    style:[s.del, count === 0 ? s.delDisabled : null]
                },
                    el(Trash, {size:"xs", color:"#ffffff"}),
                    el(RN.Text, {style:s.delText}, tr("Delete"))) : null,
                el(Press, {
                    onPress:bulkDeleteCancel,
                    accessibilityRole:"button",
                    accessibilityLabel:tr("Cancel"),
                    hitSlop:{top:8, bottom:8, left:6, right:8},
                    style:s.close
                }, el(Close, {size:"sm", color:s.pillText.color}))));
    }
    // Review: everything picked so far, by server and chat. Tap a chat to jump to it, or take its messages off the selection.
    const BULK_REVIEW_SHEET = "BettercordBulkDeleteReview";
    function bulkDeleteReview() {
        const ui = reviewUI();
        if (!ui.ActionSheet || typeof ui.showSheet !== "function" || !bulkDelete.selected.size) return;
        haptic("SELECTION");
        try { ui.showSheet({key:BULK_REVIEW_SHEET, content:el(BulkDeleteReviewSheet, {}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    function bulkDeleteUnselectChat(channelId) {
        if (!bulkDelete.active || bulkDelete.deleting) return;
        const ids = [];
        bulkDelete.where.forEach((ch, id) => { if (ch === channelId) ids.push(id); });
        if (!ids.length) return;
        haptic("SELECTION");
        animateLayout();
        ids.forEach(bulkDeleteDrop);
        notify("bulkDelete");
        bulkDeleteRedrawIds(channelId, ids);
        if (!bulkDelete.selected.size) hideReviewSheet(reviewUI(), BULK_REVIEW_SHEET);
    }
    function bulkDeleteGoTo(place) {
        const ui = reviewUI();
        hideReviewSheet(ui, BULK_REVIEW_SHEET);
        if (place.id === bulkDelete.channelId) return;
        const go = inspectedExport(1099, "transitionTo");
        if (typeof go === "function") later(() => { try { go("/channels/" + (place.guildId || "@me") + "/" + place.id); } catch (_) { void _; } }, 250);
    }
    function BulkDeleteReviewSheet() {
        useSettings("bulkDelete");
        useLanguage();
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Press = inspectedExport(6866, "PressableOpacity") || RN.TouchableOpacity || RN.Pressable;
        const s = useBulkBarStyles();
        const close = () => hideReviewSheet(ui, BULK_REVIEW_SHEET);
        const byChat = bulkDeleteByChat(), places = [];
        byChat.forEach((ids, channelId) => places.push(Object.assign(bulkDeletePlace(channelId), {count:ids.length})));
        // Servers first, in the order picked, then direct messages.
        const sections = [];
        places.forEach(place => {
            const key = place.dm ? "@me" : place.guildId;
            let section = sections.find(item => item.key === key);
            if (!section) sections.push(section = {key, title:place.dm ? tr("Direct messages") : place.guildName || tr("Unknown server"), dm:place.dm, places:[]});
            section.places.push(place);
        });
        sections.sort((a, b) => (a.dm ? 1 : 0) - (b.dm ? 1 : 0));
        const total = bulkDelete.selected.size;
        const header = ui.Header ? el(ui.Header, {title:tr("Selection"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        const iconFor = place => place.group ? rowIcon(6814, "GroupIcon") : place.dm ? rowIcon(6815, "AtIcon") : rowIcon(6796, "ChatIcon");
        const Clear = bcIcon(6980, "CircleXIcon");
        const groups = sections.map(section => el(Group, {key:section.key, title:section.title},
            Row ? section.places.map(place => el(Row, {key:place.id, label:place.name, icon:iconFor(place),
                subLabel:place.id === bulkDelete.channelId ? tr("Open now") : undefined,
                onPress:() => bulkDeleteGoTo(place),
                trailing:el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:10}},
                    el(RN.View, {style:place.count > 0 ? s.badge : s.badgeMuted}, el(RN.Text, {style:s.badgeText}, String(place.count))),
                    Press && !bulkDelete.deleting ? el(Press, {onPress:() => bulkDeleteUnselectChat(place.id), accessibilityRole:"button",
                        accessibilityLabel:tr("Remove"), hitSlop:{top:10, bottom:10, left:10, right:10}}, el(Clear, {size:"sm", color:s.pillText.color})) : null)})) : null));
        const content = el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:16}},
            groups,
            footnote("note", "Your selection stays when you switch chats, servers and DMs. Tap a chat to open it."));
        return serverEditScroll(ui, header, content);
    }
    // Same call1/call2 fast paths as translateBarHeader (Hermes HBC98: 179.7 -> 123.1 us per 100 renders, 1.46x).
    function bulkDeleteBarProps(props) {
        // Appended after ChatViewWrapper's children (like TranslateBar and JumpToPresentButton) so it sits above
        // DCDChatList's native GestureDetector on Android and receives touches directly instead of passing through to chat.
        const bar = el(BulkDeleteBar, {key:"bettercord-bulk-bar", channelId:props.channelId});
        const children = Array.isArray(props.children) ? props.children.concat([bar]) : [props.children, bar];
        return cloneRecord(props, {children});
    }
    function bulkDeleteChatFooter(orig, self, args) {
        const props = args[0];
        if (!features.bulkDelete || !props || !props.channelId || !React || !RN) return orig.apply(self, args);
        const next = bulkDeleteBarProps(props);
        return args.length === 1 ? orig.call(self, next) : orig.apply(self, [next].concat(Array.prototype.slice.call(args, 1)));
    }
    bulkDeleteChatFooter.call1 = (orig, self, props) => !features.bulkDelete || !props || !props.channelId || !React || !RN ? orig.call(self, props) : orig.call(self, bulkDeleteBarProps(props));
    bulkDeleteChatFooter.call2 = (orig, self, props, ref) => !features.bulkDelete || !props || !props.channelId || !React || !RN ? orig.call(self, props, ref) : orig.call(self, bulkDeleteBarProps(props), ref);
    function BulkDeletePreview(props) {
        useSettings("bulkDelete");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), on = !!props.on;
        const includeCached = !!settings.bulkDeleteIncludeCached;
        const blank = {sheet:false, selecting:false, picked:["m1"], gone:false, pulse:null, chat:0};
        const [state, setState] = React.useState(blank);
        const update = change => setState(st => Object.assign({}, st, typeof change === "function" ? change(st) : change));
        const state0 = {picked:includeCached ? ["m1", "m2", "m3"] : ["m1", "m2"]};
        const story = useStory(on, () => {
            const steps = [
                [0, () => setState(blank), tr("You sent a couple of messages you want to clean up")],
                [900, () => update({pulse:{who:"m1", id:"hold"}}), tr("Hold a message to open its menu")],
                [450, () => { animateLayout(); update({sheet:true, pulse:null}); }, tr("Tap Select Messages under Delete Message")],
                [950, () => update({pulse:{who:"selectRow", id:"tapSelect"}})],
                [450, () => { animateLayout(); haptic("IMPACT_LIGHT"); update({sheet:false, selecting:true, picked:["m1"], pulse:null}); },
                    tr("A circle appears on the right of each message you can delete")],
                [950, () => { haptic("SELECTION"); update({picked:["m1", "m2"], pulse:{who:"m2", id:"pick2"}}); },
                    tr("Tap more messages to check them")]
            ];
            if (includeCached) {
                steps.push([850, () => { haptic("SELECTION"); update({picked:["m1", "m2", "m3"], pulse:{who:"m3", id:"pick3"}}); },
                    tr("Kept deleted messages can be selected too")]);
            }
            steps.push(
                [1000, () => { animateLayout(); haptic("SELECTION"); update({chat:1, picked:state0.picked.concat(["x1"])}); },
                    tr("Switch to another chat, server or DM: your selection stays")],
                [950, () => { haptic("SELECTION"); update({pulse:{who:"x2", id:"pick4"}, picked:state0.picked.concat(["x1", "x2"])}); },
                    tr("Keep picking there")],
                [950, () => update({pulse:{who:"delBtn", id:"del"}}), tr("Tap Delete on the bar to remove them all at once")],
                [450, () => { animateLayout(); haptic("IMPACT_MEDIUM"); update({gone:true, selecting:false, pulse:null}); },
                    tr("They're all gone at once")],
                [1400, () => {}]
            );
            return steps;
        }, [includeCached]);
        const Check = bcIcon(7636, "CheckmarkSmallIcon"), Trash = bcIcon(5978, "TrashIcon"), CircleCheck = bcIcon(7683, "CircleCheckIcon");
        const selecting = on ? state.selecting : true;
        const picked = on ? state.picked : (includeCached ? ["m1", "m2", "m3", "x1"] : ["m1", "m2", "x1"]);
        const chatTwo = on && state.chat === 1;
        const chats = picked.some(id => id[0] === "x") && picked.some(id => id[0] === "m") ? 2 : 1;
        const gone = on ? state.gone : false;
        const circle = isChecked => el(RN.View, {
            style:{
                width:22, height:22, borderRadius:11, alignItems:"center", justifyContent:"center",
                backgroundColor:isChecked ? "#5865f2" : "#00000024",
                borderWidth:isChecked ? 0 : 1.8,
                borderColor:isChecked ? "transparent" : "#949ba499",
                marginLeft:8, alignSelf:"center"
            }
        }, isChecked ? el(Check, {size:"xs", color:"#ffffff"}) : null);
        const msgRow = (id, who, color, time, text, isCached) => {
            const isChecked = selecting && picked.includes(id);
            const delHex = isCached ? highlightColorHex(settings.noDeleteColor, "#f23f43") : null;
            const bg = isChecked ? "#5865f224" : isCached ? delHex + "1a" : undefined;
            return el(RN.View, {key:id, style:{backgroundColor:bg, position:"relative"}},
                isCached ? el(RN.View, {style:{position:"absolute", left:0, top:0, bottom:0, width:4, backgroundColor:delHex}}) : null,
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", paddingRight:selecting ? 12 : 0}},
                    el(RN.View, {style:{flex:1}},
                        previewMessage(s, id, who, color, time, el(RN.Text, {style:s.text}, text))),
                    selecting ? popIn("c:" + id + ":" + (isChecked ? "1" : "0"), circle(isChecked)) : null),
                tapRipple(state.pulse, id));
        };
        const rows = chatTwo ? [
            previewMessage(s, "kim", "Kim", "#faa61a", tr("Today at 4:10 PM"), el(RN.Text, {style:s.text}, tr("Anyone up for a game later?"))),
            msgRow("x1", tr("You"), "#5865f2", tr("Today at 4:11 PM"), tr("Wait, wrong link"), false),
            msgRow("x2", tr("You"), "#5865f2", tr("Today at 4:12 PM"), tr("Let me clean these up"), false)
        ] : [
            previewMessage(s, "sam", "Sam", "#eb459e", tr("Today at 4:01 PM"), el(RN.Text, {style:s.text}, tr("Anyone up for a game later?"))),
            gone ? null : msgRow("m1", tr("You"), "#5865f2", tr("Today at 4:02 PM"), tr("Wait, wrong link"), false),
            gone ? null : msgRow("m2", tr("You"), "#5865f2", tr("Today at 4:03 PM"), tr("Let me clean these up"), false),
            gone || !includeCached ? null : msgRow("m3", "Alex", "#3ba55c", tr("Today at 4:04 PM"), tr("Oops, wrong chat. Deleting this."), true)
        ];
        const sheet = on && state.sheet ? popIn("sheet", el(RN.View, {key:"sheet", style:[k.sheet, {borderTopLeftRadius:16, borderTopRightRadius:16, paddingTop:8, paddingBottom:10, paddingHorizontal:12, gap:4}]},
            el(RN.View, {style:{alignSelf:"center", width:36, height:4, borderRadius:2, backgroundColor:"#80848e66", marginBottom:4}}),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:12, paddingVertical:8, paddingHorizontal:8, borderRadius:10}},
                el(bcIcon(10051, "PencilIcon"), {size:"sm", color:k.icon.color}),
                el(RN.Text, {style:[s.name, {fontSize:14}]}, tr("Edit Message"))),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:12, paddingVertical:8, paddingHorizontal:8, borderRadius:10}},
                el(Trash, {size:"sm", color:"#f23f43"}),
                el(RN.Text, {style:[s.name, {fontSize:14, color:"#f23f43"}]}, tr("Delete Message"))),
            el(RN.View, {style:[{flexDirection:"row", alignItems:"center", gap:12, paddingVertical:8, paddingHorizontal:8, borderRadius:10}, k.selected]},
                el(CircleCheck, {size:"sm", color:k.brandFg.color}),
                el(RN.Text, {style:[s.name, {fontSize:14, flex:1}]}, tr("Select Messages")),
                tapRipple(state.pulse, "selectRow")))) : null;
        const bar = selecting ? popIn("bar", el(RN.View, {key:"bar", style:{marginHorizontal:10, marginBottom:8, paddingHorizontal:12, paddingVertical:8, borderRadius:18, backgroundColor:"#2b2d31", borderWidth:1, borderColor:"#ffffff18", flexDirection:"row", alignItems:"center", gap:8}},
            el(RN.View, {style:{minWidth:22, height:22, borderRadius:11, paddingHorizontal:6, backgroundColor:"#5865f2", alignItems:"center", justifyContent:"center"}},
                el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, String(picked.length))),
            el(RN.Text, {style:[s.name, {fontSize:13, flex:1}], numberOfLines:1}, chats > 1 ? pl(chats, "{count} selected in {n} chat", "{count} selected in {n} chats", {count:picked.length}) : tr("{n} selected", {n:picked.length})),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:5, paddingHorizontal:12, height:30, borderRadius:15, backgroundColor:"#f23f43"}},
                el(Trash, {size:"xxs", color:"#ffffff"}),
                el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, tr("Delete")),
                tapRipple(state.pulse, "delBtn")))) : null;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Bulk delete preview", [
                el(RN.View, {key:"chat", style:{minHeight:176}}, rows),
                bar,
                sheet
            ], {
                header:previewHeader(k, {title:chatTwo ? "random" : "general"}),
                footer:el(RN.View, {key:"foot"},
                    !selecting && !sheet ? previewInput(k, s, {placeholder:tr("Message {channel}", {channel:"#general"})}) : null,
                    on ? storyStrip(k, s, story) : null)
            }));
    }
    function BulkDeleteSettings() {
        useSettings("bulkDelete");
        useLanguage();
        useSettings("noDelete");
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("bulkDelete"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Icon = bcIcon(7683, "CircleCheckIcon");
        const keptCount = deleted.size;
        const clearCached = () => {
            if (!keptCount) return;
            clearDeleted(true);
            reviewToast(ui, "Cleared kept deleted messages", bcIcon(5978, "TrashIcon"));
            notify("bulkDelete");
        };
        const groups = [
            !on ? offCard("status", Icon, "bulkDelete") :
                bulkDelete.deletedSession > 0 ? statusCard("status",
                    pl(bulkDelete.deletedSession, "Deleted {n} message in bulk since Discord opened.", "Deleted {n} messages in bulk since Discord opened."),
                    {title:pl(bulkDelete.deletedSession, "{n} message deleted", "{n} messages deleted"), IconComponent:Icon, accent:true}) :
                statusCard("status", "Hold any message you can delete and tap Select Messages under Delete Message.",
                    {title:tr("Ready in chat"), IconComponent:Icon}),
            el(BulkDeletePreview, {key:"preview", on}),
            el(Group, {key:"options", title:tr("Selection")},
                switchRow(Switch, "bulkDeleteConfirm", "Ask before deleting", "Shows a confirmation dialog before deleting the selected messages.", rowIcon(5975, "CircleInformationIcon")),
                features.noDelete ? switchRow(Switch, "bulkDeleteIncludeCached", "Include kept deleted messages", "Lets you select and clear deleted messages kept by Keep deleted messages.", rowIcon(5978, "TrashIcon")) : null),
            features.noDelete && keptCount > 0 ? el(Group, {key:"cached", title:tr("Kept deleted messages")},
                actionRow(ui, "clearCached", "Clear kept deleted messages",
                    pl(keptCount, "Removes {n} cached deleted message from chat and from this phone.", "Removes {n} cached deleted messages from chat and from this phone."),
                    clearCached, !on, true)) : null,
            footnote("note", "Your own messages can always be selected. In servers where you have Manage Messages, you can select other people's messages too.")
        ];
        return settingsBody(ui, groups);
    }
    // Force Mobile Notifications (#35): strictly local Android NotificationManager alerts + per-device controls.
    const forceNotifyState = {authStore:null, authSessionsStore:null, authActions:null, disp:null, subscribed:false, devices:[], loading:false, lastChannelMs:new Map()};
    function forceNotifyDisabledSet() {
        return new Set(String(settings.forceNotifyDisabledDevices || "").split(",").map(s => s.trim()).filter(Boolean));
    }
    function forceNotifyDeviceKey(rawHash) {
        const s = String(rawHash || "").trim();
        return s ? "dev:" + s.slice(0, 12) : "";
    }
    function forceNotifyDeviceAllowed(key) {
        if (!key || key === "this") return !!settings.forceNotifyThisDevice;
        return !forceNotifyDisabledSet().has(key);
    }
    function forceNotifySetDeviceAllowed(key, allow) {
        if (!key || key === "this") { setSetting("forceNotifyThisDevice", !!allow); return; }
        const cur = forceNotifyDisabledSet();
        if (allow) cur.delete(key); else cur.add(key);
        setSetting("forceNotifyDisabledDevices", Array.from(cur).slice(0, 64).join(","));
    }
    function forceNotifyReadDevices() {
        const out = [];
        try {
            const auth = forceNotifyState.authStore || inspectedExport(502, "default");
            const curHash = auth && typeof auth.getAuthSessionIdHash === "function" ? String(auth.getAuthSessionIdHash() || "") : "";
            const asStore = forceNotifyState.authSessionsStore || inspectedExport(16850, "default");
            const list = asStore && typeof asStore.getSessions === "function" ? asStore.getSessions() : null;
            if (Array.isArray(list)) {
                for (let i = 0; i < list.length; i++) {
                    const s = list[i];
                    if (!s || !s.id_hash) continue;
                    const ci = s.client_info || {};
                    const os = String(ci.os || "Device");
                    const plat = String(ci.platform || "Discord");
                    const isCur = !!curHash && String(s.id_hash) === curHash;
                    const idKey = isCur ? "this" : forceNotifyDeviceKey(s.id_hash);
                    out.push({idKey, label:plat + " (" + os + ")", isCurrent:isCur, lastUsed:Number(s.approx_last_used_time) || 0});
                }
            }
            if (!out.length) {
                const ss = sessionsStore || inspectedExport(5444, "default");
                const sessMap = ss && typeof ss.getSessions === "function" ? ss.getSessions() : null;
                if (sessMap && typeof sessMap === "object") {
                    const ks = Object.keys(sessMap);
                    for (let i = 0; i < ks.length; i++) {
                        const s = sessMap[ks[i]];
                        if (!s || !s.clientInfo) continue;
                        const idKey = forceNotifyDeviceKey(s.sessionId || ks[i]);
                        out.push({idKey, label:String(s.clientInfo.client || "Client") + " (" + String(s.clientInfo.os || "Unknown") + ")", isCurrent:false, lastUsed:0});
                    }
                }
            }
        } catch (_) { void _; }
        forceNotifyState.devices = out;
        return out;
    }
    function forceNotifyScanDevices() {
        forceNotifyState.loading = true;
        notify("forceMobileNotifications");
        const act = forceNotifyState.authActions || inspectedExport(17048);
        const done = () => { forceNotifyState.loading = false; forceNotifyReadDevices(); notify("forceMobileNotifications"); };
        try {
            if (act && typeof act.fetchAuthSessions === "function") {
                return Promise.resolve(act.fetchAuthSessions()).then(done, done);
            }
        } catch (_) { void _; }
        done();
        return Promise.resolve();
    }
    function forceNotifySync() {
        forceNotifyReadDevices();
        try {
            if (enabled("forceMobileNotifications") && settings.forceNotifyShortIdle) {
                const us = inspectedExport(5068);
                if (us && us.AfkTimeout && typeof us.AfkTimeout.updateSetting === "function") us.AfkTimeout.updateSetting(60);
            }
        } catch (_) { void _; }
        notify("forceMobileNotifications");
    }
    function forceNotifyShouldFireThisDevice() {
        if (!enabled("forceMobileNotifications") || !settings.forceNotifyThisDevice) return false;
        const disabled = forceNotifyDisabledSet();
        if (!disabled.size) return true;
        try {
            const devs = forceNotifyState.devices.length ? forceNotifyState.devices : forceNotifyReadDevices();
            const ss = sessionsStore || inspectedExport(5444, "default");
            const liveMap = ss && typeof ss.getSessions === "function" ? ss.getSessions() : null;
            if (liveMap && typeof liveMap === "object") {
                const liveList = Object.values(liveMap);
                for (let i = 0; i < liveList.length; i++) {
                    const s = liveList[i];
                    if (!s || !s.clientInfo) continue;
                    const sid = forceNotifyDeviceKey(s.sessionId || "");
                    if (sid && disabled.has(sid)) return false;
                    const os = String(s.clientInfo.os || "").toLowerCase();
                    const cl = String(s.clientInfo.client || "").toLowerCase();
                    const loc = String(s.clientInfo.location || "").toLowerCase();
                    const osMatches = liveList.filter(x => x && x.clientInfo &&
                        String(x.clientInfo.os || "").toLowerCase() === os &&
                        String(x.clientInfo.client || "").toLowerCase() === cl);
                    if (osMatches.length === 1 && devs.some(d => d && !d.isCurrent && disabled.has(d.idKey) &&
                        d.label.toLowerCase().includes(os || cl) && (!loc || d.label.toLowerCase().includes(loc)))) {
                        return false;
                    }
                }
            }
        } catch (_) { void _; }
        return true;
    }
    function forceNotifyMessageEligible(msg, cidArg) {
        try {
            if (features.quietHours && enabled("quietHours") && quietHoursActive()) return false;
            const rel = inspectedExport(5186, "default");
            const authorId = msg && msg.author && msg.author.id ? String(msg.author.id) : "";
            if (rel && ((typeof rel.isBlockedForMessage === "function" && msg && rel.isBlockedForMessage(msg)) ||
                (typeof rel.isIgnoredForMessage === "function" && msg && rel.isIgnoredForMessage(msg)) ||
                (authorId && ((typeof rel.isBlocked === "function" && rel.isBlocked(authorId)) ||
                    (typeof rel.isIgnored === "function" && rel.isIgnored(authorId)))))) return false;
            const cid = String(cidArg || (msg && msg.channel_id) || "");
            const cs = cid ? (channelStore || inspectedExport(5093, "default")) : null;
            const ch = cid && cs && typeof cs.getChannel === "function" ? cs.getChannel(cid) : null;
            const ugs = inspectedExport(6100, "default");
            const guildId = ch && ch.guild_id ? String(ch.guild_id) : "";
            if (!guildId) {
                if (ugs && cid && typeof ugs.isChannelMuted === "function" && ugs.isChannelMuted(null, cid)) return false;
                return true;
            }
            const me = userStore && typeof userStore.getCurrentUser === "function" ? userStore.getCurrentUser() : null;
            const myId = me && me.id ? String(me.id) : "";
            const mentioned = !!(msg && myId && ((Array.isArray(msg.mentions) && msg.mentions.some(u => u && String(u.id || u) === myId)) ||
                (msg.referenced_message && msg.referenced_message.author && String(msg.referenced_message.author.id) === myId)));
            const isMuted = !!(ugs && ((typeof ugs.isGuildOrCategoryOrChannelMuted === "function" && ugs.isGuildOrCategoryOrChannelMuted(guildId, cid)) ||
                (typeof ugs.isChannelMuted === "function" && ugs.isChannelMuted(guildId, cid)) ||
                (typeof ugs.isMuted === "function" && ugs.isMuted(guildId))));
            if (isMuted && !mentioned) return false;
            if ((settings.forceNotifyScope || "dms_mentions") === "dms_mentions" && !mentioned) return false;
        } catch (_) { void _; }
        return true;
    }
    function forceNotifyInit(d) {
        if (!d || typeof d.subscribe !== "function" || forceNotifyState.subscribed) return;
        forceNotifyState.disp = d;
        forceNotifyState.subscribed = true;
        try {
            d.subscribe("AUTH_SESSIONS_CHANGE", () => { forceNotifyReadDevices(); notify("forceMobileNotifications"); });
            d.subscribe("SESSIONS_REPLACE", () => { forceNotifyReadDevices(); notify("forceMobileNotifications"); });
            d.subscribe("MESSAGE_CREATE", ev => {
                if (!enabled("forceMobileNotifications") || !settings.forceNotifyMessages || !ev || !ev.message) return;
                if (ev.optimistic) return;
                const me = userStore && typeof userStore.getCurrentUser === "function" ? userStore.getCurrentUser() : null;
                const msg = ev.message;
                if (me && msg.author && String(msg.author.id) === String(me.id)) return;
                if (!settings.forceNotifyForeground && RN && RN.AppState && RN.AppState.currentState === "active") return;
                const cid = String(msg.channel_id || ev.channelId || "");
                if (!forceNotifyMessageEligible(msg, cid)) return;
                if (!forceNotifyShouldFireThisDevice()) return;
                const nowMs = Date.now();
                const prevMs = forceNotifyState.lastChannelMs.get(cid) || 0;
                const isDirectPing = !!(me && me.id && ((Array.isArray(msg.mentions) && msg.mentions.some(u => u && String(u.id || u) === String(me.id))) ||
                    (msg.referenced_message && msg.referenced_message.author && String(msg.referenced_message.author.id) === String(me.id))));
                if (cid && !isDirectPing && nowMs - prevMs < 3000) return;
                if (forceNotifyState.lastChannelMs.size > 200) forceNotifyState.lastChannelMs.clear();
                if (cid) forceNotifyState.lastChannelMs.set(cid, nowMs);
                const cs = channelStore || inspectedExport(5093, "default");
                const gs = inspectedExport(5115, "default");
                const ch = cid && cs && typeof cs.getChannel === "function" ? cs.getChannel(cid) : null;
                const g = ch && ch.guild_id && gs && typeof gs.getGuild === "function" ? gs.getGuild(ch.guild_id) : null;
                const who = (msg.author && (msg.author.global_name || msg.author.globalName || msg.author.username)) || "Discord";
                const where = g ? ((g.name || "") + (ch && ch.name ? " #" + ch.name : "")) : (ch && ch.name ? ch.name : tr("Direct message"));
                const body = String(msg.content || "").trim() || (Array.isArray(msg.attachments) && msg.attachments.length ? tr("Sent an attachment") : tr("New message"));
                const link = "https://discord.com/channels/" + ((ch && ch.guild_id) || "@me") + "/" + cid + "/" + String(msg.id || "");
                diagCall("notify:post", JSON.stringify({kind:"message", title:who, subText:where, body:body.slice(0, 220), tag:"bc-fn-" + cid, deepLink:link})).catch(() => {});
                patchHit("forceMobileNotifications");
            });
            d.subscribe("CALL_CREATE", ev => {
                if (!enabled("forceMobileNotifications") || !settings.forceNotifyCalls || !ev) return;
                if (!settings.forceNotifyForeground && RN && RN.AppState && RN.AppState.currentState === "active") return;
                if (features.quietHours && enabled("quietHours") && quietHoursActive()) return;
                if (!forceNotifyShouldFireThisDevice()) return;
                const cid = String(ev.channelId || "");
                let callerLabel = tr("Someone is calling you");
                try {
                    const cs = channelStore || inspectedExport(5093, "default");
                    const ch = cid && cs && typeof cs.getChannel === "function" ? cs.getChannel(cid) : null;
                    if (ch && ch.name) {
                        callerLabel = tr("Incoming call in {name}", {name:ch.name});
                    } else if (ch && Array.isArray(ch.recipients) && ch.recipients.length === 1 && userStore && typeof userStore.getUser === "function") {
                        const u = userStore.getUser(String(ch.recipients[0]));
                        const nm = u && (u.globalName || u.global_name || u.username);
                        if (nm) callerLabel = tr("{name} is calling you", {name:nm});
                    }
                } catch (_) { void _; }
                const link = cid ? "https://discord.com/channels/@me/" + cid : "";
                diagCall("notify:post", JSON.stringify({kind:"call", title:tr("Incoming Call"), subText:tr("Discord Voice / DM"), body:callerLabel, tag:"bc-call-" + cid, deepLink:link})).catch(() => {});
                patchHit("forceMobileNotifications");
            });
        } catch (e) { dlog("W", "forceMobileNotifications", e); }
    }
    // AI Companion (#41 + Morphe-style Gemini Nano): Draft-Only & Read-Only (zero auto-sending).
    const aiReplyState = {busy:false, reqSeq:0, lastError:"", lastResult:"", prevDraft:"", undoChannelId:"", probing:false, downloading:false, fetchingModels:false, fetchedModels:{}, pingMs:0, deviceCaps:null};
    const AI_TONE_INSTRUCTIONS = {
        natural:"Match the conversation naturally.",
        casual:"Keep it relaxed, warm, and conversational.",
        funny:"Add light wit or playful humor while staying relevant.",
        formal:"Use clear, polite, professional phrasing.",
        concise:"Reply in one crisp, short sentence.",
        hype:"Match high energy with excited, enthusiastic phrasing.",
        supportive:"Be warm, encouraging, and empathetic."
    };
    function aiReplyKeyMapObj() {
        const parsed = safeJsonParse(settings.aiReplyApiKeyMap || "{}", {});
        return parsed && typeof parsed === "object" && !Array.isArray(parsed) ? parsed : {};
    }
    function aiReplyGetKeyFor(provider) {
        const p = provider || settings.aiReplyProvider || "nano";
        const m = aiReplyKeyMapObj();
        if (typeof m[p] === "string" && m[p].trim()) return m[p].trim();
        return String(settings.aiReplyApiKey || "").trim();
    }
    function aiReplySaveKeyFor(provider, rawKey) {
        const p = provider || settings.aiReplyProvider || "nano";
        const clean = String(rawKey || "").trim().slice(0, 256);
        const nextMap = cloneRecord(aiReplyKeyMapObj(), {});
        if (clean) nextMap[p] = clean;
        else delete nextMap[p];
        setSetting("aiReplyApiKeyMap", JSON.stringify(nextMap));
        if (p === (settings.aiReplyProvider || "nano")) setSetting("aiReplyApiKey", clean);
        notify("aiReply");
    }
    function aiReplyIsPrivateHttp(urlStr) {
        return /^http:\/\/(?:127\.0\.0\.1|localhost|\[?::1\]?|10\.|192\.168\.|172\.(?:1[6-9]|2\d|3[01])\.)/i.test(String(urlStr || "").trim());
    }
    function aiReplyHttpErrorText(status, rawMsg) {
        const clean = String(rawMsg || "").slice(0, 120);
        if (status === 401 || status === 403) return tr("Invalid or expired API key — double-check your key.");
        if (status === 404) return tr("Model not found — tap Fetch Models or pick another preset.");
        if (status === 429) return tr("Rate limit or quota reached — wait a moment or switch provider.");
        return clean || ("HTTP " + status);
    }
    function aiReplyCancel() {
        aiReplyState.reqSeq++;
        aiReplyState.busy = false;
        notify("aiReply");
        reviewToast(reviewUI(), tr("Cancelled AI request"), bcIcon(6980, "CircleXIcon"));
    }
    function aiReplyIsChannelMuted(channelId) {
        if (!channelId || !settings.aiReplyMuteChannels) return false;
        return String(settings.aiReplyMuteChannels).split(",").map(s => s.trim()).includes(String(channelId));
    }
    function aiReplyToggleMuteChannel(channelId) {
        if (!channelId) return false;
        const id = String(channelId);
        const cur = String(settings.aiReplyMuteChannels || "").split(",").map(s => s.trim()).filter(Boolean);
        const has = cur.includes(id);
        const next = has ? cur.filter(x => x !== id) : cur.concat([id]);
        setSetting("aiReplyMuteChannels", next.join(","));
        notify("aiReply");
        reviewToast(reviewUI(), tr(has ? "Unmuted AI tools in this chat" : "Muted AI chips in this chat"), bcIcon(9269, "BellIcon"));
        return !has;
    }
    // Opt-in 100% local typing-style analyzer (redacted from backups/logs).
    const aiReplySpeakerReCache = new Map();
    function aiReplyScrubSample(raw) {
        return String(raw || "")
            .replace(/https?:\/\/\S+/gi, "")
            .replace(/<[@#][!&]?\d+>/g, "")
            .replace(/<a?:\w+:\d+>/g, "")
            .replace(/\b\S+@\S+\.\S+\b/g, "")
            .replace(/\b[A-Za-z0-9_\-]{24,}\b/g, "")
            .replace(/\b\d{5,}\b/g, "")
            .replace(/\s+/g, " ")
            .trim();
    }
    function aiReplyStyleProfileObj() {
        const parsed = safeJsonParse(settings.aiReplyStyleProfile || "", null);
        return parsed && typeof parsed === "object" && !Array.isArray(parsed) ? parsed : null;
    }
    function aiReplyExtractStyleFromTexts(rawTexts) {
        const cleaned = (Array.isArray(rawTexts) ? rawTexts : []).map(aiReplyScrubSample).filter(s => s.length >= 2);
        if (!cleaned.length) return null;
        let lowerCount = 0, noPeriodCount = 0, totalWords = 0, emojiHits = 0;
        const freq = new Map(), samples = [];
        const stopWords = new Set(["the", "and", "for", "that", "this", "with", "you", "are", "but", "not", "just", "like", "have", "what", "when", "yeah", "okay"]);
        cleaned.forEach(txt => {
            const first = txt[0];
            if (first && first === first.toLowerCase() && first !== first.toUpperCase()) lowerCount++;
            if (!/[.!?]$/.test(txt)) noPeriodCount++;
            const words = txt.split(/\s+/).filter(Boolean);
            totalWords += words.length;
            if (/[\u{1F300}-\u{1FAFF}]/u.test(txt)) emojiHits++;
            words.forEach(w => {
                const lw = w.toLowerCase().replace(/^[^a-z']+|[^a-z']+$/g, "");
                if (lw.length >= 3 && lw.length <= 12 && !stopWords.has(lw)) freq.set(lw, (freq.get(lw) || 0) + 1);
            });
            if (samples.length < 3 && txt.length >= 8 && txt.length <= 60 && !samples.includes(txt)) samples.push(txt);
        });
        const topWords = Array.from(freq.entries()).filter(e => e[1] >= 2).sort((a, b) => b[1] - a[1]).slice(0, 6).map(e => e[0]);
        return {
            analyzedCount:cleaned.length,
            lowerRatio:Math.round((lowerCount / cleaned.length) * 100),
            noPeriodRatio:Math.round((noPeriodCount / cleaned.length) * 100),
            avgWords:Math.max(1, Math.round(totalWords / cleaned.length)),
            emojiRate:Math.round((emojiHits / cleaned.length) * 100),
            topWords,
            samples,
            note:(aiReplyStyleProfileObj() && aiReplyStyleProfileObj().note) || "",
            updatedAt:Date.now()
        };
    }
    function aiReplyAnalyzeMyMessages(channelId, showToast) {
        const ui = reviewUI();
        try {
            const us = userStore || inspectedExport(1389, "default");
            const me = us && typeof us.getCurrentUser === "function" ? us.getCurrentUser() : null;
            const myId = me && me.id ? String(me.id) : "";
            const ms = msgStore || inspectedExport(6168, "default");
            const texts = [];
            const collectFrom = ch => {
                if (!ch || !ms || typeof ms.getMessages !== "function") return;
                const rawList = ms.getMessages(ch);
                const arr = rawList && (Array.isArray(rawList._array) ? rawList._array : typeof rawList.toArray === "function" ? rawList.toArray() : Array.isArray(rawList) ? rawList : []);
                for (let i = arr.length - 1; i >= 0 && texts.length < 30; i--) {
                    const m = arr[i];
                    if (!m || !m.content || (myId && String(m.author && m.author.id || "") !== myId)) continue;
                    texts.push(String(m.content));
                }
            };
            collectFrom(channelId || betterComposerCurrentChannel());
            if (texts.length < 10 && ms && ms._channelMessages && typeof ms._channelMessages === "object") {
                Object.keys(ms._channelMessages).slice(0, 10).forEach(collectFrom);
            }
            const prof = aiReplyExtractStyleFromTexts(texts);
            if (!prof) {
                if (showToast) reviewToast(ui, tr("Open a chat with your sent messages first so AI can learn your style."), bcIcon(8104, "WarningIcon"));
                return null;
            }
            setSetting("aiReplyStyleProfile", JSON.stringify(prof));
            notify("aiReply");
            if (showToast) reviewToast(ui, tr("Learned style from {n} messages locally", {n:prof.analyzedCount}), bcIcon(7683, "CircleCheckIcon"));
            return prof;
        } catch (err) {
            dlog("W", "aiStyle", err);
            return null;
        }
    }
    function aiReplyStyleGuide() {
        if (!settings.aiReplyLearnStyle) return "";
        const prof = aiReplyStyleProfileObj();
        if (!prof) return "";
        const bits = [];
        if (prof.lowerRatio >= 65) bits.push("often starts lowercase");
        else if (prof.lowerRatio <= 25) bits.push("uses normal capitalization");
        if (prof.noPeriodRatio >= 65) bits.push("usually skips trailing periods");
        if (prof.avgWords <= 7) bits.push("short casual texts (~" + prof.avgWords + " words)");
        else bits.push("medium ~" + prof.avgWords + "-word messages");
        if (prof.emojiRate <= 5) bits.push("rarely uses emojis");
        else if (prof.emojiRate >= 35) bits.push("likes casual emojis");
        if (Array.isArray(prof.topWords) && prof.topWords.length) bits.push("common words: " + prof.topWords.join(", "));
        if (settings.aiReplyStyleIncludeSamples && Array.isArray(prof.samples) && prof.samples.length) {
            bits.push("vibe examples: \"" + prof.samples.slice(0, 3).join("\" / \"") + "\"");
        }
        if (prof.note) bits.push(String(prof.note).slice(0, 80));
        return bits.length ? ("Match user's natural typing style (" + bits.join("; ") + ").") : "";
    }
    function aiReplyLanguageGuide() {
        const lang = settings.aiReplyLang || "match";
        if (lang === "match") return "Reply in the same language as the recent chat messages.";
        if (lang === "app") return "Write in language code '" + (uiLanguage ? uiLanguage() : "en") + "'.";
        return "Write in language code '" + lang + "'.";
    }
    function aiReplyIsDmChannel(channelId) {
        if (!channelId) return false;
        try {
            const cs = channelStore || inspectedExport(5093, "default");
            const ch = cs && typeof cs.getChannel === "function" ? cs.getChannel(channelId) : null;
            return !!(ch && (ch.type === 1 || ch.type === 3));
        } catch (_) { return false; }
    }
    function aiReplyChannelAllowed(channelId) {
        if (!channelId) return false;
        if (settings.aiReplyScope === "all") return true;
        return aiReplyIsDmChannel(channelId);
    }
    function aiReplyChannelLabel(cid) {
        try {
            const cs = channelStore || inspectedExport(5093, "default");
            const gs = inspectedExport(5115, "default");
            const us = userStore || inspectedExport(1389, "default");
            const rs = inspectedExport(5186, "default");
            const ch = cs && typeof cs.getChannel === "function" ? cs.getChannel(String(cid)) : null;
            if (ch) {
                if (ch.guild_id) {
                    const g = gs && typeof gs.getGuild === "function" ? gs.getGuild(String(ch.guild_id)) : null;
                    return (g && g.name ? g.name + " " : "") + "#" + (ch.name || cid);
                }
                if (ch.name) return String(ch.name);
                if (Array.isArray(ch.recipients) && ch.recipients.length) {
                    const rid = String(ch.recipients[0]);
                    const u = us && typeof us.getUser === "function" ? us.getUser(rid) : null;
                    const fnick = rs && typeof rs.getNickname === "function" ? rs.getNickname(rid) : "";
                    const nm = fnick || (u && (u.globalName || u.global_name || u.username));
                    if (nm) return tr("DM with {name}", {name:nm});
                }
            }
        } catch (_) { void _; }
        return tr("Channel {id}", {id:cid});
    }
    function aiReplyResolveIdentity(channelId, targetMsg) {
        const us = userStore || inspectedExport(1389, "default");
        const cs = channelStore || inspectedExport(5093, "default");
        const gs = inspectedExport(5115, "default");
        const gms = inspectedExport(5156, "default");
        const rs = inspectedExport(5186, "default");
        const me = us && typeof us.getCurrentUser === "function" ? us.getCurrentUser() : null;
        const myId = me && me.id ? String(me.id) : "";
        const myUsername = me && me.username ? String(me.username) : "";
        const myDisplay = (me && (me.globalName || me.global_name || me.username)) || "Me";
        let ch = null;
        try { ch = channelId && cs && typeof cs.getChannel === "function" ? cs.getChannel(String(channelId)) : null; } catch (_) { ch = null; }
        const guildId = ch && ch.guild_id ? String(ch.guild_id) : "";
        let guild = null;
        try { guild = guildId && gs && typeof gs.getGuild === "function" ? gs.getGuild(guildId) : null; } catch (_) { guild = null; }
        let myNick = "";
        try { myNick = guildId && myId && gms && typeof gms.getNick === "function" ? String(gms.getNick(guildId, myId) || "") : ""; } catch (_) { myNick = ""; }
        const myName = myNick || myDisplay;
        const resolveUser = userOrId => {
            try {
                const isObj = userOrId && typeof userOrId === "object";
                const uid = String(isObj ? (userOrId.id || "") : (userOrId || ""));
                if (myId && uid === myId) return myName;
                const u = isObj ? userOrId : (uid && us && typeof us.getUser === "function" ? us.getUser(uid) : null);
                const gNick = guildId && uid && gms && typeof gms.getNick === "function" ? String(gms.getNick(guildId, uid) || "") : "";
                if (gNick) return gNick;
                const fNick = !guildId && uid && rs && typeof rs.getNickname === "function" ? String(rs.getNickname(uid) || "") : "";
                if (fNick) return fNick;
                const base = u && (u.globalName || u.global_name || u.username);
                if (base) return String(base);
                if (isObj && userOrId.username) return String(userOrId.username);
            } catch (_) { void _; }
            return "User";
        };
        const resolveAuthorLabel = author => {
            if (!author) return "User";
            const nm = resolveUser(author);
            return author.bot ? (nm + " [BOT]") : nm;
        };
        const resolveMentions = raw => {
            let txt = String(raw || "");
            txt = txt.replace(/<@!?(\d{15,22})>/g, (_, uid) => {
                if (myId && uid === myId) return "@ME (" + myName + ")";
                return "@" + resolveUser(uid);
            });
            txt = txt.replace(/<#(\d{15,22})>/g, (_, cid) => {
                try {
                    const rc = cs && typeof cs.getChannel === "function" ? cs.getChannel(cid) : null;
                    if (rc && rc.name) return "#" + rc.name;
                } catch (_) { void _; }
                return "#channel";
            });
            txt = txt.replace(/<a?:([A-Za-z0-9_~]+):\d{15,22}>/g, ":$1:");
            return txt;
        };
        let chatKind = "unknown", chatLabel = "Current chat";
        const otherNames = [], otherHandles = [];
        if (ch && ch.type === 1) {
            chatKind = "dm";
            const rid = Array.isArray(ch.recipients) && ch.recipients[0] ? String(ch.recipients[0]) : "";
            const u = rid && us && typeof us.getUser === "function" ? us.getUser(rid) : null;
            const oName = rid ? resolveUser(rid) : (targetMsg && targetMsg.author && (!myId || String(targetMsg.author.id) !== myId) ? resolveUser(targetMsg.author) : "");
            if (oName) {
                otherNames.push(oName);
                const h = u && u.username && u.username !== oName ? ("@" + u.username) : "";
                if (h) otherHandles.push(h);
                chatLabel = "DM with " + oName + (h ? " (" + h + ")" : "");
            } else {
                chatLabel = "Direct Message";
            }
        } else if (ch && ch.type === 3) {
            chatKind = "group";
            const recs = Array.isArray(ch.recipients) ? ch.recipients : [];
            recs.forEach(rid => {
                if (myId && String(rid) === myId) return;
                const nm = resolveUser(String(rid));
                if (nm && !otherNames.includes(nm)) otherNames.push(nm);
            });
            chatLabel = "Group DM" + (ch.name ? " \"" + String(ch.name).slice(0, 60) + "\"" : "");
        } else if (ch) {
            chatKind = guildId ? "server" : "channel";
            const gName = guild && guild.name ? String(guild.name).slice(0, 60) : "";
            const cName = ch.name ? "#" + String(ch.name).slice(0, 60) : String(channelId || "chat");
            chatLabel = (gName ? gName + " " : "") + cName;
        }
        const topic = ch && ch.topic ? resolveMentions(String(ch.topic)).replace(/\s+/g, " ").trim().slice(0, 120) : "";
        const targetIsMe = !!(targetMsg && targetMsg.author && myId && String(targetMsg.author.id) === myId);
        if (targetMsg && targetMsg.author && !targetIsMe) {
            const tNm = resolveAuthorLabel(targetMsg.author);
            if (tNm && !otherNames.includes(tNm)) otherNames.unshift(tNm);
        }
        const destSummary = otherNames.length
            ? (otherNames.slice(0, 2).join(", ") + (otherNames.length > 2 ? " +" + (otherNames.length - 2) : ""))
            : (ch && ch.name ? "#" + String(ch.name).slice(0, 24) : tr("Chat"));
        const badgeText = tr("You ({me}) \u2192 {to}", {me:myName, to:destSummary});
        return {myId, myName, myUsername, chatKind, chatLabel, topic, otherNames, otherHandles, targetIsMe, badgeText, resolveUser, resolveAuthorLabel, resolveMentions};
    }
    function aiReplyIdentityGuide(idInfo, opts) {
        if (settings.aiReplyBetaIdentity === false || !idInfo) return "";
        const who = "ME (" + idInfo.myName + (idInfo.myUsername && idInfo.myUsername !== idInfo.myName ? ", @" + idInfo.myUsername : "") + ")";
        const others = idInfo.otherNames && idInfo.otherNames.length ? idInfo.otherNames.slice(0, 4).join(", ") : "the other person(s)";
        if (opts && opts.mode === "ask") {
            return "IDENTITY CONTEXT (BETA): The user asking you is " + who + ". Lines starting with 'ME (" + idInfo.myName + "):' were sent by the user; other lines were sent by " + others + " in " + idInfo.chatLabel + ".";
        }
        if (opts && opts.mode === "summary") {
            return "IDENTITY CONTEXT (BETA): Lines marked 'ME (" + idInfo.myName + ")' were sent by the user ('You'). Refer clearly to participants by name in " + idInfo.chatLabel + ".";
        }
        let rule = "IDENTITY LOCK (BETA): You are acting strictly as " + who + ". Write ONLY " + idInfo.myName + "'s next outgoing message speaking to " + others + " in " + idInfo.chatLabel + ". NEVER roleplay, answer for, or speak as " + others + ", and NEVER start your reply with a speaker prefix like 'ME:' or '" + idInfo.myName + ":'.";
        if (opts && opts.targetIsMe) {
            rule += " FOCUS RULE: The tapped focus message was sent BY ME (" + idInfo.myName + "); continue, clarify, or follow up on your own point to " + others + " — do NOT reply to yourself pretending to be " + others + ".";
        }
        return rule;
    }
    function aiReplyCleanDraftText(rawText, idInfo) {
        let txt = String(rawText || "").trim();
        if (!txt) return "";
        if ((txt.startsWith("\"") && txt.endsWith("\"")) || (txt.startsWith("'") && txt.endsWith("'"))) {
            if (txt.length > 2) txt = txt.slice(1, -1).trim();
        }
        txt = txt.replace(/^ME\s*(?:\([^)]{1,40}\))?\s*:\s*/i, "");
        if (idInfo && idInfo.myName && idInfo.myName.length >= 2) {
            let spRe = aiReplySpeakerReCache.get(idInfo.myName);
            if (!spRe) {
                const esc = idInfo.myName.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
                spRe = new RegExp("^" + esc + "(?:\\s*\\(ME\\))?\\s*:\\s*", "i");
                if (aiReplySpeakerReCache.size > 16) aiReplySpeakerReCache.clear();
                aiReplySpeakerReCache.set(idInfo.myName, spRe);
            }
            txt = txt.replace(spRe, "");
        }
        return txt.trim();
    }
    function aiReplyBuildPacket(channelId, targetMsg, opts) {
        const out = [];
        const o = opts || {};
        const useBeta = settings.aiReplyBetaIdentity !== false;
        const idInfo = useBeta ? aiReplyResolveIdentity(channelId, targetMsg) : null;
        let hasDraft = false;
        try {
            const ms = msgStore || inspectedExport(6168, "default");
            const rawList = ms && typeof ms.getMessages === "function" ? ms.getMessages(channelId) : null;
            const rawArr = rawList && (Array.isArray(rawList._array) ? rawList._array : typeof rawList.toArray === "function" ? rawList.toArray() : Array.isArray(rawList) ? rawList : []);
            const arr = rawArr.length > 1 && rawArr[0] && rawArr[rawArr.length - 1] && String(rawArr[0].id || "") > String(rawArr[rawArr.length - 1].id || "") && String(rawArr[0].id || "").length === String(rawArr[rawArr.length - 1].id || "").length
                ? rawArr.slice().reverse() : rawArr;
            const maxN = o.limit || Math.max(2, Math.min(20, Number(settings.aiReplyContextCount) || 8));
            const tail = arr.slice(-maxN);
            const byId = new Map();
            for (let i = 0; i < arr.length; i++) {
                if (arr[i] && arr[i].id) byId.set(String(arr[i].id), arr[i]);
            }
            const seenOthers = [];
            const msgLine = (m, includeRef) => {
                if (!m) return "";
                const rawTxt = String(m.content || "").trim();
                const txt = (useBeta && idInfo) ? idInfo.resolveMentions(rawTxt) : rawTxt;
                const atts = Array.isArray(m.attachments) && m.attachments.length ? m.attachments.map(a => "[file: " + String((a && a.filename) || "media") + "]").join(" ") : "";
                const stks = Array.isArray(m.stickerItems) && m.stickerItems.length ? "[sticker: " + String(m.stickerItems[0] && m.stickerItems[0].name || "sticker") + "]" : "";
                let emb = "";
                if (!txt && Array.isArray(m.embeds) && m.embeds.length) {
                    const e0 = m.embeds[0] || {};
                    const eTxt = String(e0.title || e0.description || e0.author && e0.author.name || "").replace(/\s+/g, " ").trim().slice(0, 120);
                    if (eTxt) emb = "[embed: " + ((useBeta && idInfo) ? idInfo.resolveMentions(eTxt) : eTxt) + "]";
                }
                let refPrefix = "";
                if (includeRef && useBeta && idInfo) {
                    const refId = m.messageReference && m.messageReference.message_id ? String(m.messageReference.message_id) : "";
                    const refMsg = m.referenced_message || (refId ? byId.get(refId) : null);
                    if (refMsg) {
                        const rIsMe = !!(refMsg.author && idInfo.myId && String(refMsg.author.id) === idInfo.myId);
                        const rAuthor = rIsMe ? ("ME (" + idInfo.myName + ")") : idInfo.resolveAuthorLabel(refMsg.author);
                        const rBody = idInfo.resolveMentions(String(refMsg.content || "")).replace(/\s+/g, " ").trim().slice(0, 70) || "[media]";
                        refPrefix = "[replying to " + rAuthor + ": \"" + rBody + "\"] ";
                    }
                }
                return (refPrefix + [txt, atts, stks, emb].filter(Boolean).join(" ")).trim();
            };
            const msgLines = [];
            for (let i = 0; i < tail.length; i++) {
                const m = tail[i], line = msgLine(m, true);
                if (!line) continue;
                if (useBeta && idInfo) {
                    const isMe = !!(m.author && idInfo.myId && String(m.author.id) === idInfo.myId);
                    const authorNm = idInfo.resolveAuthorLabel(m.author);
                    if (!isMe && authorNm && !seenOthers.includes(authorNm) && seenOthers.length < 6) seenOthers.push(authorNm);
                    const speaker = isMe ? ("ME (" + idInfo.myName + ")") : authorNm;
                    msgLines.push(speaker + ": " + line.slice(0, 420));
                } else {
                    const name = (m.author && (m.author.globalName || m.author.global_name || m.author.username)) || "User";
                    msgLines.push(String(name) + ": " + line.slice(0, 400));
                }
            }
            if (useBeta && idInfo) {
                seenOthers.forEach(nm => { if (!idInfo.otherNames.includes(nm)) idInfo.otherNames.push(nm); });
                if (msgLines.length || targetMsg) {
                    out.push("[Chat: " + idInfo.chatLabel + (idInfo.topic ? " | Topic: " + idInfo.topic : "") + "]");
                    out.push("[Your identity (ME): " + idInfo.myName + (idInfo.myUsername && idInfo.myUsername !== idInfo.myName ? " (@" + idInfo.myUsername + ")" : "") + "]");
                    if (idInfo.otherNames.length) out.push("[Other speaker(s) in this chat: " + idInfo.otherNames.slice(0, 6).join(", ") + "]");
                }
            }
            for (let i = 0; i < msgLines.length; i++) out.push(msgLines[i]);
            if (targetMsg) {
                const tLine = msgLine(targetMsg, true);
                if (tLine) {
                    if (useBeta && idInfo) {
                        const tName = idInfo.targetIsMe ? ("ME (" + idInfo.myName + ")") : idInfo.resolveAuthorLabel(targetMsg.author);
                        out.push(idInfo.targetIsMe
                            ? "[Focus message SENT BY " + tName + " — continue/expand on ME's own point: " + tLine.slice(0, 420) + "]"
                            : "[Target message FROM " + tName + " (reply directly to THIS): " + tLine.slice(0, 420) + "]");
                    } else {
                        const tName = (targetMsg.author && (targetMsg.author.globalName || targetMsg.author.global_name || targetMsg.author.username)) || "User";
                        out.push("[Focus message from " + tName + ": " + tLine.slice(0, 400) + "]");
                    }
                }
            }
            if (o.includeDraft && useBeta && idInfo && settings.aiReplyIncludeDraft !== false) {
                const draftNow = betterComposerReadDraft(channelId).trim();
                if (draftNow) {
                    hasDraft = true;
                    out.push("[ME's unfinished draft in composer (continue or complete as ME): " + idInfo.resolveMentions(draftNow).slice(0, 400) + "]");
                }
            }
        } catch (_) { void _; }
        return {lines:out, text:out.join("\n"), identity:idInfo, targetIsMe:!!(idInfo && idInfo.targetIsMe), hasDraft};
    }
    function openAiContextPreviewSheet(channelId, targetMsg) {
        const ui = reviewUI();
        if (!channelId) { reviewToast(ui, tr("Open a chat or DM first to preview context"), bcIcon(8104, "WarningIcon")); return false; }
        const pkt = aiReplyBuildPacket(channelId, targetMsg || null, {includeDraft:true});
        const bodyText = pkt.text || tr("No cached messages found in this chat yet.");
        const copyPkt = () => {
            try {
                const clip = ui.clipboard || (RN && RN.Clipboard);
                if (clip && typeof clip.setString === "function") clip.setString(bodyText);
                reviewToast(ui, tr("Copied context packet"), bcIcon(7683, "CircleCheckIcon"));
            } catch (_) { void _; }
        };
        if (React && RN && ui.ActionSheet && typeof ui.showSheet === "function") {
            try {
                const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
                const Scroll = RN.ScrollView || RN.View;
                ui.showSheet({
                    key:"BettercordAiCtxPreview",
                    stackingBehavior:"stack",
                    content:el(ui.ActionSheet || RN.View, {
                        header:ui.Header ? el(ui.Header, {
                            title:tr("AI Context Packet (Beta)"),
                            trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, "BettercordAiCtxPreview")}) : null
                        }) : null,
                        scrollable:true
                    }, el(RN.View, {style:{paddingHorizontal:16, paddingBottom:20, gap:10}},
                        pkt.identity ? el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10, paddingVertical:6, borderRadius:10, backgroundColor:"rgba(88,101,242,0.18)", borderWidth:1, borderColor:"rgba(88,101,242,0.45)"}},
                            el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"800", paddingHorizontal:5, paddingVertical:1, borderRadius:4, backgroundColor:"#5865F2"}}, "BETA"),
                            el(RN.Text, {numberOfLines:1, style:{color:"#c9cdfb", fontSize:12, fontWeight:"700", flex:1}}, pkt.identity.badgeText)) : null,
                        el(RN.Text, {style:{color:"#949ba4", fontSize:12}}, tr("Offline preview of the exact speaker-tagged context your AI engine sees.")),
                        el(Scroll, {style:{maxHeight:300, borderRadius:12, backgroundColor:"rgba(255,255,255,0.04)", padding:12}},
                            el(RN.Text, {selectable:true, style:{color:"#dbdee1", fontSize:12, lineHeight:18}}, bodyText)),
                        el(Press, {onPress:copyPkt, style:{alignItems:"center", paddingVertical:11, borderRadius:10, backgroundColor:"#5865F2"}},
                            el(RN.Text, {style:{color:"#ffffff", fontWeight:"700", fontSize:13}}, tr("Copy Packet")))))
                });
                return true;
            } catch (_) { void _; }
        }
        if (ui.alerts && typeof ui.alerts.show === "function") {
            try { ui.alerts.show({title:tr("AI Context Packet (Beta)"), body:bodyText.slice(0, 1500), confirmText:tr("Copy Packet"), cancelText:tr("Close"), onConfirm:copyPkt}); return true; } catch (_) { void _; }
        }
        return false;
    }
    function aiReplyLocalEndpoint() {
        const base = String(settings.aiReplyLocalUrl || "http://127.0.0.1:11434").trim().replace(/\/+$/, "");
        if (/\/(?:chat\/completions|api\/chat)$/i.test(base)) return base;
        return base + "/v1/chat/completions";
    }
    function aiReplyBuildPayload(provider, model, systemPrompt, userPrompt, opts) {
        const maxTokens = (opts && opts.maxTokens) || 240;
        const temperature = opts && typeof opts.temperature === "number" ? opts.temperature : undefined;
        if (provider === "gemini") {
            const mod = encodeURIComponent(String(model || "").trim());
            const key = encodeURIComponent(aiReplyGetKeyFor("gemini"));
            const body = {contents:[{role:"user", parts:[{text:systemPrompt + "\n\nConversation:\n" + userPrompt}]}]};
            if (temperature !== undefined) body.generationConfig = {temperature, maxOutputTokens:maxTokens};
            return {
                url:"https://generativelanguage.googleapis.com/v1beta/models/" + mod + ":generateContent?key=" + key,
                headers:{"Content-Type":"application/json"},
                body:JSON.stringify(body)
            };
        }
        if (provider === "local") {
            const url = aiReplyLocalEndpoint();
            const isOllamaChat = /\/api\/chat$/i.test(url);
            const msgs = [{role:"system", content:systemPrompt}, {role:"user", content:userPrompt}];
            const mId = String(model || "").trim();
            const payload = isOllamaChat
                ? {model:mId, messages:msgs, stream:false}
                : {model:mId, messages:msgs, max_tokens:maxTokens, stream:false};
            if (!isOllamaChat && temperature !== undefined) payload.temperature = temperature;
            const hdrs = {"Content-Type":"application/json"};
            const lk = aiReplyGetKeyFor("local");
            if (lk) hdrs.Authorization = "Bearer " + lk;
            return {url, headers:hdrs, body:JSON.stringify(payload)};
        }
        const endpoints = {
            groq:"https://api.groq.com/openai/v1/chat/completions",
            openai:"https://api.openai.com/v1/chat/completions",
            deepseek:"https://api.deepseek.com/chat/completions",
            custom:String(settings.aiReplyEndpoint || "").trim()
        };
        const url = endpoints[provider] || endpoints.openai;
        const hdrs = {"Content-Type":"application/json"};
        const k = aiReplyGetKeyFor(provider);
        if (k) hdrs.Authorization = "Bearer " + k;
        const payload = {
            model:String(model || "").trim(),
            messages:[{role:"system", content:systemPrompt}, {role:"user", content:userPrompt}],
            max_tokens:maxTokens
        };
        if (temperature !== undefined) payload.temperature = temperature;
        return {url, headers:hdrs, body:JSON.stringify(payload)};
    }
    function aiReplyExtractText(provider, json) {
        if (!json || typeof json !== "object") return "";
        if (provider === "gemini") {
            const cand = Array.isArray(json.candidates) && json.candidates[0];
            const parts = cand && cand.content && Array.isArray(cand.content.parts) ? cand.content.parts : [];
            return parts.map(p => (p && p.text) || "").join("").trim();
        }
        if (provider === "local") {
            const ch = Array.isArray(json.choices) && json.choices[0];
            if (ch && ch.message && ch.message.content) return String(ch.message.content).trim();
            if (json.message && json.message.content) return String(json.message.content).trim();
            if (typeof json.response === "string") return json.response.trim();
        }
        const ch = Array.isArray(json.choices) && json.choices[0];
        return String((ch && ch.message && ch.message.content) || "").trim();
    }
    function aiReplyParseDiag(raw) {
        if (typeof raw !== "string") return raw && typeof raw === "object" ? raw : null;
        return safeJsonParse(raw, null);
    }
    function aiReplyProbeDevice(showToastOnDone) {
        const ui = reviewUI();
        if (aiReplyState.probing) return Promise.resolve(aiReplyState.deviceCaps);
        aiReplyState.probing = true;
        notify("aiReply");
        return diagCall("ai:status").then(raw => {
            const res = aiReplyParseDiag(raw);
            aiReplyState.probing = false;
            if (res && typeof res === "object") aiReplyState.deviceCaps = res;
            notify("aiReply");
            if (showToastOnDone) {
                const nanoSt = res && res.nano && res.nano.status || "unknown";
                const localCnt = res && Array.isArray(res.localServers) ? res.localServers.length : 0;
                const msg = nanoSt === "available"
                    ? (localCnt > 0 ? tr("Gemini Nano ready · {n} local server(s)", {n:localCnt}) : tr("Gemini Nano ready on-device (offline)"))
                    : tr("Nano: {status} · Local servers: {n}", {status:nanoSt, n:localCnt});
                reviewToast(ui, msg, bcIcon(18032, "SparklesIcon"));
            }
            return res;
        }).catch(() => {
            aiReplyState.probing = false;
            notify("aiReply");
            return null;
        });
    }
    function aiReplyTriggerNanoDownload() {
        const ui = reviewUI();
        if (aiReplyState.downloading) return Promise.resolve(null);
        aiReplyState.downloading = true;
        notify("aiReply");
        reviewToast(ui, tr("Starting Gemini Nano model download\u2026"), bcIcon(18032, "SparklesIcon"));
        return diagCall("ai:nanoDownload").then(raw => {
            const res = aiReplyParseDiag(raw);
            aiReplyState.downloading = false;
            if (res && typeof res === "object") {
                aiReplyState.deviceCaps = Object.assign({}, aiReplyState.deviceCaps || {}, {nano:res});
            }
            notify("aiReply");
            if (res && res.ok) reviewToast(ui, res.status === "available" ? tr("Gemini Nano is ready") : tr("Gemini Nano downloading in background"), bcIcon(7683, "CircleCheckIcon"));
            else showProblem("Gemini Nano download issue", String(res && res.error || tr("AICore could not start the download on this device.")));
            return res;
        }).catch(err => {
            aiReplyState.downloading = false;
            notify("aiReply");
            showProblem("Gemini Nano unavailable", String(err && err.message || err));
            return null;
        });
    }
    function aiReplyResolveFallback() {
        if (settings.aiReplyAutoFallback === false) return null;
        const caps = aiReplyState.deviceCaps;
        const locals = caps && Array.isArray(caps.localServers) ? caps.localServers : [];
        if (locals.length && locals[0] && locals[0].baseUrl) {
            return {provider:"local", url:locals[0].baseUrl, model:(locals[0].models && locals[0].models[0]) || ""};
        }
        const km = aiReplyKeyMapObj();
        for (const cand of ["gemini", "groq", "openai", "deepseek"]) {
            if (km[cand] && String(km[cand]).trim()) return {provider:cand};
        }
        const key = (settings.aiReplyApiKey || "").trim();
        if (key) {
            const guessed = key.startsWith("AIza") ? "gemini" : key.startsWith("gsk_") ? "groq" : /^https?:\/\//i.test((settings.aiReplyEndpoint || "").trim()) ? "custom" : "openai";
            return {provider:guessed};
        }
        return null;
    }
    function aiReplyEngineReady(overrideProvider) {
        const provider = overrideProvider || settings.aiReplyProvider || "nano";
        if (provider === "nano") {
            const st = aiReplyState.deviceCaps && aiReplyState.deviceCaps.nano;
            if (st && st.status && st.status !== "available") {
                const fb = !overrideProvider && aiReplyResolveFallback();
                if (fb) return {ok:true, provider:fb.provider, fallbackLocal:fb};
                return {ok:false, title:"Gemini Nano unavailable", message:st.error || tr("This device or Android AICore does not support Gemini Nano. Switch to Local or Cloud in AI Companion settings.")};
            }
            return {ok:true, provider:"nano"};
        }
        if (provider === "local") {
            if (!/^https?:\/\/\S+/i.test((settings.aiReplyLocalUrl || "").trim())) {
                return {ok:false, title:"Invalid local server URL", message:tr("Set a local Ollama / llama.cpp URL such as http://127.0.0.1:11434.")};
            }
            return {ok:true, provider:"local"};
        }
        const key = aiReplyGetKeyFor(provider);
        if (!key && provider !== "custom") {
            return {ok:false, title:"API key needed", message:tr("Open Bettercord -> AI Companion Studio to add your API key.")};
        }
        if (provider === "custom" && !/^https?:\/\/\S+/i.test((settings.aiReplyEndpoint || "").trim())) {
            return {ok:false, title:"Invalid endpoint", message:tr("Set an http(s):// chat completions endpoint first.")};
        }
        if (typeof global.fetch !== "function" && !(provider === "custom" && aiReplyIsPrivateHttp(settings.aiReplyEndpoint))) {
            return {ok:false, title:"Network unavailable", message:tr("Try again in a moment.")};
        }
        return {ok:true, provider};
    }
    function aiReplyFetchModels(targetProv, opts) {
        const ui = reviewUI();
        const silent = !!(opts && opts.silent);
        const provider = targetProv || settings.aiReplyProvider || "nano";
        if (provider === "nano") {
            const bm = aiReplyState.deviceCaps && aiReplyState.deviceCaps.nano && aiReplyState.deviceCaps.nano.baseModel;
            const nList = bm ? [String(bm).trim()] : [];
            if (nList.length) aiReplyState.fetchedModels.nano = nList;
            if (!silent) {
                reviewToast(ui, nList.length ? tr("Detected {model}", {model:nList[0]}) : tr("Scan Device AI first to inspect AICore"), bcIcon(nList.length ? 7683 : 8104, nList.length ? "CircleCheckIcon" : "WarningIcon"));
            }
            return Promise.resolve(nList);
        }
        if (aiReplyState.fetchingModels) return Promise.resolve(Array.isArray(aiReplyState.fetchedModels[provider]) ? aiReplyState.fetchedModels[provider] : []);
        aiReplyState.fetchingModels = true;
        notify("aiReply");
        const rankModels = rawList => {
            const uniq = Array.from(new Set((rawList || []).map(x => String(x || "").trim()).filter(Boolean)));
            const isUtility = id => /(?:embed|imagen|veo|tts|whisper|guard|moderation|audio|realtime|transcribe|robotics|computer-use|aqa|vision-preview)/i.test(id);
            const score = id => (isUtility(id) ? 100 : /flash|mini|chat|sonnet|70b|8b/i.test(id) ? 0 : 10);
            return uniq.sort((a, b) => score(a) - score(b) || b.localeCompare(a));
        };
        const done = list => {
            aiReplyState.fetchingModels = false;
            const ranked = rankModels(list);
            if (ranked.length) {
                aiReplyState.fetchedModels[provider] = ranked.slice(0, 16);
                if ((settings.aiReplyProvider || "nano") === provider && !(settings.aiReplyModel || "").trim()) {
                    setSetting("aiReplyModel", ranked[0]);
                }
            }
            notify("aiReply");
            return ranked;
        };
        if (provider === "local" || (provider === "custom" && aiReplyIsPrivateHttp(settings.aiReplyEndpoint))) {
            const baseUrl = provider === "local" ? (settings.aiReplyLocalUrl || "http://127.0.0.1:11434").trim() : String(settings.aiReplyEndpoint || "").replace(/\/v1\/chat\/completions\/?$/i, "").trim();
            return diagCall("ai:fetchModels", JSON.stringify({baseUrl})).then(aiReplyParseDiag).then(res => {
                const list = res && Array.isArray(res.models) ? res.models : [];
                if (!silent) {
                    if (list.length) reviewToast(ui, tr("Loaded {n} local models", {n:list.length}), bcIcon(7683, "CircleCheckIcon"));
                    else reviewToast(ui, (res && res.error) || tr("No local models returned"), bcIcon(8104, "WarningIcon"));
                }
                return done(list);
            }).catch(() => done([]));
        }
        const key = aiReplyGetKeyFor(provider);
        if (typeof global.fetch !== "function" || (!key && provider !== "custom")) {
            if (!silent) reviewToast(ui, tr("Enter an API key first to detect models"), bcIcon(8104, "WarningIcon"));
            return Promise.resolve(done([]));
        }
        const url = provider === "gemini"
            ? ("https://generativelanguage.googleapis.com/v1beta/models?key=" + encodeURIComponent(key))
            : provider === "groq" ? "https://api.groq.com/openai/v1/models"
            : provider === "openai" ? "https://api.openai.com/v1/models"
            : provider === "deepseek" ? "https://api.deepseek.com/models"
            : String(settings.aiReplyEndpoint || "").replace(/\/chat\/completions\/?$/i, "/models");
        const headers = provider === "gemini" ? {} : (key ? {Authorization:"Bearer " + key} : {});
        return global.fetch(url, {method:"GET", headers}).then(r => r.json()).then(j => {
            let list = [];
            if (provider === "gemini" && j && Array.isArray(j.models)) {
                list = j.models.filter(m => m && Array.isArray(m.supportedGenerationMethods) && m.supportedGenerationMethods.includes("generateContent"))
                    .map(m => String(m.name || "").replace(/^models\//, "")).filter(Boolean);
            } else if (j && Array.isArray(j.data)) {
                list = j.data.map(m => String(m && m.id || "")).filter(Boolean);
            }
            if (!silent) {
                if (list.length) reviewToast(ui, tr("Loaded {n} models", {n:list.length}), bcIcon(7683, "CircleCheckIcon"));
                else reviewToast(ui, tr("Could not fetch models"), bcIcon(8104, "WarningIcon"));
            }
            return done(list);
        }).catch(() => {
            if (!silent) reviewToast(ui, tr("Could not fetch models"), bcIcon(8104, "WarningIcon"));
            return done([]);
        });
    }
    function aiReplyInvokeEngine(systemPrompt, userPrompt, opts) {
        const check = aiReplyEngineReady(opts && opts.providerOverride);
        if (!check.ok) return Promise.reject(Object.assign(new Error(check.message), {bcTitle:check.title}));
        const provider = check.provider;
        const mySeq = (opts && typeof opts._seq === "number") ? opts._seq : ++aiReplyState.reqSeq;
        const ensureActive = () => {
            if (mySeq !== aiReplyState.reqSeq) throw Object.assign(new Error(tr("Cancelled AI request")), {bcCancelled:true});
        };
        const t0 = Date.now();
        const defTemp = settings.aiReplyTemp === "precise" ? 0.2 : settings.aiReplyTemp === "creative" ? 0.8 : 0.5;
        const reqTemp = opts && typeof opts.temperature === "number" ? opts.temperature : defTemp;
        const reqMaxTok = (opts && opts.maxTokens) || Number(settings.aiReplyMaxTokens) || 240;
        const effOpts = cloneRecord(opts || {}, {temperature:reqTemp, maxTokens:reqMaxTok, _seq:mySeq});
        if (provider === "nano") {
            let timer;
            const timeout = new Promise((_, rej) => { timer = later(() => rej(new Error(tr("Gemini Nano timed out — try shorter context or Test Live Reply"))), 65000, false); });
            const nanoTemp = Math.max(0, Math.min(1, Number(reqTemp) || 0.25));
            const nanoPayload = JSON.stringify({prompt:userPrompt, systemPrompt:systemPrompt || "", temperature:nanoTemp, maxTokens:reqMaxTok});
            return Promise.race([
                diagCall("ai:nanoGenerate", nanoPayload).then(aiReplyParseDiag),
                timeout
            ]).then(res => {
                if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
                ensureActive();
                if (!res || !res.ok) {
                    const errText = (res && res.error) || tr("Gemini Nano could not generate a response.");
                    aiReplyState.lastError = String(errText).slice(0, 160);
                    const fb = !(opts && opts.providerOverride) && aiReplyResolveFallback();
                    if (fb) return aiReplyInvokeEngine(systemPrompt, userPrompt, cloneRecord(effOpts, {providerOverride:fb.provider, fallbackLocal:fb}));
                    throw new Error(String(errText).slice(0, 160));
                }
                const txt = String(res.text || "").trim();
                if (!txt) throw new Error(tr("Gemini Nano returned an empty response."));
                aiReplyState.pingMs = Date.now() - t0;
                aiReplyState.lastError = "";
                aiReplyState.lastResult = (res.model || "Gemini Nano") + " \u00b7 " + aiReplyState.pingMs + " ms: " + txt.slice(0, 120);
                return {text:txt, provider:"nano", model:res.model || "Gemini Nano", elapsedMs:aiReplyState.pingMs};
            }).catch(err => {
                if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
                throw err;
            });
        }
        const activeFb = check.fallbackLocal || (opts && opts.fallbackLocal);
        const fbModel = (activeFb && activeFb.model) || (settings.aiReplyModel || "").trim();
        const cachedMod = !fbModel && Array.isArray(aiReplyState.fetchedModels[provider]) ? String(aiReplyState.fetchedModels[provider][0] || "").trim() : "";
        const resolveModel = fbModel
            ? Promise.resolve(fbModel)
            : cachedMod
                ? Promise.resolve(cachedMod)
                : aiReplyFetchModels(provider, {silent:true}).then(list => (Array.isArray(list) && list[0]) ? String(list[0]).trim() : "");
        return resolveModel.then(chosenModel => {
            ensureActive();
            if (!chosenModel) {
                throw Object.assign(new Error(tr("No AI model detected yet. Tap Detect Models or enter a Model ID in AI Companion settings.")), {bcTitle:"AI model needed"});
            }
            const req = aiReplyBuildPayload(provider, chosenModel, systemPrompt, userPrompt, effOpts);
            if (activeFb && activeFb.url) req.url = activeFb.url.replace(/\/+$/, "") + "/v1/chat/completions";
            if (provider === "local" || (provider === "custom" && aiReplyIsPrivateHttp(req.url))) {
                let timer;
                const timeout = new Promise((_, rej) => { timer = later(() => rej(new Error(tr("Request timed out"))), 25000, false); });
                const tryDiag = () => diagCall("ai:localChat", JSON.stringify({url:req.url, headers:req.headers, body:req.body, timeoutMs:25000}))
                    .then(raw => {
                        const parsedDiag = aiReplyParseDiag(raw);
                        if (!parsedDiag || parsedDiag.ok === undefined) throw new Error("unavailable");
                        return parsedDiag;
                    })
                    .catch(err => {
                        if (typeof global.fetch === "function") {
                            return global.fetch(req.url, {method:"POST", headers:req.headers, body:req.body})
                                .then(r => r.text().then(body => ({ok:r.ok, status:r.status, body})));
                        }
                        throw err;
                    });
                return Promise.race([tryDiag(), timeout]).then(res => {
                    if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
                    ensureActive();
                    let parsed = null;
                    try { parsed = JSON.parse(String(res && res.body || "{}")); } catch (_) { parsed = null; }
                    if (!res || !res.ok) {
                        const rawMsg = (parsed && parsed.error && (parsed.error.message || parsed.error)) || (res && res.error) || "";
                        throw new Error(aiReplyHttpErrorText(res && res.status, rawMsg));
                    }
                    const txt = aiReplyExtractText("local", parsed);
                    if (!txt) throw new Error(tr("Local server returned an empty response."));
                    aiReplyState.pingMs = Date.now() - t0;
                    aiReplyState.lastError = "";
                    aiReplyState.lastResult = chosenModel + " \u00b7 " + aiReplyState.pingMs + " ms: " + txt.slice(0, 120);
                    return {text:txt, provider, model:chosenModel, elapsedMs:aiReplyState.pingMs};
                }).catch(err => {
                    if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
                    throw err;
                });
            }
            let timer;
            const timeout = new Promise((_, rej) => { timer = later(() => rej(new Error(tr("Request timed out"))), 15000, false); });
            return Promise.race([
                Promise.resolve().then(() => global.fetch(req.url, {method:"POST", headers:req.headers, body:req.body}))
                    .then(res => typeof res.text === "function" ? res.text().then(raw => ({ok:res.ok, status:res.status, j:safeJsonParse(raw, null)})) : res.json().then(j => ({ok:res.ok, status:res.status, j}))),
                timeout
            ]).then(({ok, status, j}) => {
                if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
                ensureActive();
                if (!ok) {
                    const rawMsg = (j && j.error && (j.error.message || j.error)) || "";
                    throw new Error(aiReplyHttpErrorText(status, rawMsg));
                }
                const txt = aiReplyExtractText(provider, j);
                if (!txt) throw new Error(tr("Provider returned an empty response."));
                aiReplyState.pingMs = Date.now() - t0;
                aiReplyState.lastError = "";
                aiReplyState.lastResult = chosenModel + " \u00b7 " + aiReplyState.pingMs + " ms: " + txt.slice(0, 120);
                return {text:txt, provider, model:chosenModel, elapsedMs:aiReplyState.pingMs};
            }).catch(err => {
                if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
                throw err;
            });
        });
    }
    function aiReplySavePrev(channelId) {
        aiReplyState.prevDraft = betterComposerReadDraft(channelId);
        aiReplyState.undoChannelId = channelId;
    }
    function aiReplyUndoDraft(channelId) {
        const ui = reviewUI();
        if (!channelId || aiReplyState.undoChannelId !== channelId) return false;
        const restored = aiReplyState.prevDraft || "";
        if (betterComposerWriteDraft(channelId, restored)) {
            aiReplyState.prevDraft = "";
            aiReplyState.undoChannelId = "";
            haptic("SELECTION");
            notify("aiReply");
            reviewToast(ui, tr("Restored previous draft"), bcIcon(7683, "CircleCheckIcon"));
            return true;
        }
        return false;
    }
    function AiResultSheet(props) {
        useLanguage();
        const p = props || {};
        const ui = reviewUI();
        const [editTxt, setEditTxt] = React.useState(String(p.text || ""));
        React.useEffect(() => { setEditTxt(String(p.text || "")); }, [p.text]);
        if (!React || !RN) return null;
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const channelId = p.channelId || "";
        const canDraft = !!channelId;
        const copyEdited = () => {
            try {
                const clip = ui.clipboard || (RN && RN.Clipboard);
                if (clip && typeof clip.setString === "function") clip.setString(editTxt);
                reviewToast(ui, tr("Copied to clipboard"), bcIcon(7683, "CircleCheckIcon"));
            } catch (_) { void _; }
        };
        const insertEdited = () => {
            if (!channelId) return;
            aiReplySavePrev(channelId);
            if (betterComposerWriteDraft(channelId, String(editTxt || "").slice(0, 1800), {focus:true})) {
                hideReviewSheet(ui, "BettercordAiResult");
                reviewToast(ui, tr("Inserted into composer — review before sending"), bcIcon(7683, "CircleCheckIcon"));
            } else copyEdited();
        };
        const rerollTones = p.onToneReroll ? [
            ["natural", tr("Direct")], ["casual", tr("Casual")], ["concise", tr("Shorter")], ["supportive", tr("Warm")]
        ] : [];
        return el(ui.ActionSheet || RN.View, {
            header:ui.Header ? el(ui.Header, {
                title:tr(p.title || "AI Result"),
                trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, "BettercordAiResult")}) : null
            }) : null,
            scrollable:true
        }, el(RN.View, {style:{paddingHorizontal:16, paddingBottom:20, gap:10}},
            p.subtitle ? el(RN.Text, {style:{color:"#949ba4", fontSize:12, fontWeight:"600"}}, p.subtitle) : null,
            ui.TextInput
                ? el(ui.TextInput, {value:editTxt, onChange:t => setEditTxt(String(t || "")), multiline:true, placeholder:tr("Edit AI result...")})
                : el(RN.TextInput, {value:editTxt, onChangeText:t => setEditTxt(String(t || "")), multiline:true,
                    style:{color:"#f2f3f5", minHeight:110, maxHeight:260, borderRadius:12, backgroundColor:"rgba(255,255,255,0.05)", padding:12, fontSize:14, lineHeight:20}}),
            rerollTones.length ? el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}}, rerollTones.map(([tk, lbl]) => el(Press, {
                key:"rr-" + tk,
                onPress:() => { hideReviewSheet(ui, "BettercordAiResult"); p.onToneReroll(tk); },
                style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:"rgba(255,255,255,0.06)", borderWidth:1, borderColor:"rgba(255,255,255,0.12)"}
            }, el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"600"}}, lbl)))) : null,
            el(RN.View, {style:{flexDirection:"row", gap:8}},
                el(Press, {onPress:copyEdited, style:{flex:1, alignItems:"center", paddingVertical:11, borderRadius:10, backgroundColor:"#5865F2"}},
                    el(RN.Text, {style:{color:"#fff", fontWeight:"700", fontSize:13}}, tr("Copy"))),
                p.regenerate ? el(Press, {onPress:() => { hideReviewSheet(ui, "BettercordAiResult"); p.regenerate(); }, style:{flex:1, alignItems:"center", paddingVertical:11, borderRadius:10, backgroundColor:"rgba(255,255,255,0.08)"}},
                    el(RN.Text, {style:{color:"#f2f3f5", fontWeight:"700", fontSize:13}}, tr("Regenerate"))) : null,
                canDraft ? el(Press, {onPress:insertEdited, style:{flex:1, alignItems:"center", paddingVertical:11, borderRadius:10, backgroundColor:"rgba(88,101,242,0.22)", borderWidth:1, borderColor:"#5865F2"}},
                    el(RN.Text, {style:{color:"#c9cdfb", fontWeight:"700", fontSize:13}}, tr("Insert as Draft"))) : null)));
    }
    function aiReplyOpenResultSheet(title, subtitle, text, channelId, regenerateFn, onToneReroll) {
        const ui = reviewUI();
        const copyText = () => {
            try {
                const clip = ui.clipboard || (RN && RN.Clipboard);
                if (clip && typeof clip.setString === "function") clip.setString(text);
                reviewToast(ui, tr("Copied to clipboard"), bcIcon(7683, "CircleCheckIcon"));
            } catch (_) { void _; }
        };
        if (React && RN && ui.ActionSheet && typeof ui.showSheet === "function") {
            try {
                ui.showSheet({key:"BettercordAiResult", content:el(AiResultSheet, {title, subtitle, text, channelId, regenerate:regenerateFn, onToneReroll}), stackingBehavior:"stack"});
                return;
            } catch (_) { void _; }
        }
        if (ui.alerts && typeof ui.alerts.show === "function") {
            try { ui.alerts.show({title:tr(title), body:(subtitle ? subtitle + "\n\n" : "") + text, confirmText:tr("Copy"), cancelText:tr("Close"), onConfirm:copyText}); return; } catch (_) { void _; }
        }
        copyText();
    }
    function AiPromptSheet(props) {
        useLanguage();
        useSettings("aiReply");
        const p = props || {};
        const ui = reviewUI();
        const chId = p.channelId || betterComposerCurrentChannel();
        const [promptTxt, setPromptTxt] = React.useState("");
        const [includeChat, setIncludeChat] = React.useState(!!chId);
        const [mode, setMode] = React.useState(chId ? "draft" : "ask");
        const [tone, setTone] = React.useState(settings.aiReplyTone || "natural");
        const [ans, setAns] = React.useState("");
        const [meta, setMeta] = React.useState("");
        const [busy, setBusy] = React.useState(false);
        const [err, setErr] = React.useState("");
        if (!React || !RN) return null;
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const Scroll = RN.ScrollView || RN.View;
        const betaOn = settings.aiReplyBetaIdentity !== false;
        const idInfo = (chId && betaOn) ? aiReplyResolveIdentity(chId, null) : null;
        const curDraftLen = chId ? betterComposerReadDraft(chId).trim().length : 0;
        const presets = mode === "draft" ? [
            tr("Write a friendly, concise reply"),
            tr("Politely decline or reschedule"),
            tr("Agree enthusiastically and keep the vibe"),
            tr("Continue what I started typing")
        ] : [
            tr("Explain this simply in 3 bullet points"),
            tr("Summarize who agreed to what"),
            tr("What tone or subtext is in this chat?"),
            tr("Give 3 quick ideas or responses")
        ];
        const runAsk = overrideQ => {
            const q = String(overrideQ || promptTxt || "").trim();
            if (!q || busy) return;
            setBusy(true); setErr("");
            const pkt = (includeChat && chId) ? aiReplyBuildPacket(chId, null, {limit:8, includeDraft:mode === "draft"}) : {lines:[], text:"", identity:idInfo, targetIsMe:false};
            const idGuide = aiReplyIdentityGuide(pkt.identity, {mode:mode === "draft" ? "draft" : "ask"});
            const modeGuide = mode === "draft"
                ? "Output ONLY the single ready-to-send Discord reply message matching the user's request — no intro, explanation, or quotes."
                : "Answer directly, accurately, and concisely.";
            const toneGuide = mode === "draft" ? (AI_TONE_INSTRUCTIONS[tone] || "") : "";
            const sysParts = [modeGuide, toneGuide, idGuide, aiReplyStyleGuide(), aiReplyLanguageGuide()].filter(Boolean);
            const userPrompt = pkt.text ? ("Conversation context:\n" + pkt.text + "\n\nRequest:\n" + q) : q;
            aiReplyInvokeEngine(sysParts.join(" "), userPrompt, {maxTokens:360}).then(res => {
                const cleaned = mode === "draft" ? aiReplyCleanDraftText(res.text, pkt.identity) : res.text;
                setBusy(false); setAns(cleaned || res.text); setMeta(res.model + " \u00b7 " + res.elapsedMs + " ms");
            }).catch(e => {
                setBusy(false);
                if (!e || !e.bcCancelled) setErr(String(e && e.message || e).slice(0, 160));
            });
        };
        const copyAns = () => {
            if (!ans) return;
            try { const clip = ui.clipboard || (RN && RN.Clipboard); if (clip && typeof clip.setString === "function") clip.setString(ans); } catch (_) { void _; }
            reviewToast(ui, tr("Copied to clipboard"), bcIcon(7683, "CircleCheckIcon"));
        };
        const insertAns = () => {
            if (!ans || !chId) return;
            aiReplySavePrev(chId);
            if (betterComposerWriteDraft(chId, ans.slice(0, 1800), {focus:true})) {
                hideReviewSheet(ui, "BettercordAiPrompt");
                reviewToast(ui, tr("Inserted into composer — review before sending"), bcIcon(7683, "CircleCheckIcon"));
            } else copyAns();
        };
        return el(ui.ActionSheet || RN.View, {
            header:ui.Header ? el(ui.Header, {
                title:tr("Ask AI Anything (Beta)"),
                trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, "BettercordAiPrompt")}) : null
            }) : null,
            scrollable:true
        }, el(RN.View, {style:{paddingHorizontal:16, paddingBottom:20, gap:10}},
            idInfo ? el(Press, {onPress:() => openAiContextPreviewSheet(chId, null),
                style:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10, paddingVertical:6, borderRadius:10, backgroundColor:"rgba(88,101,242,0.16)", borderWidth:1, borderColor:"rgba(88,101,242,0.4)"}},
                el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"800", paddingHorizontal:5, paddingVertical:1, borderRadius:4, backgroundColor:"#8045dd"}}, "BETA"),
                el(RN.Text, {numberOfLines:1, style:{color:"#c9cdfb", fontSize:12, fontWeight:"700", flex:1}}, idInfo.badgeText),
                curDraftLen > 0 && settings.aiReplyIncludeDraft !== false ? el(RN.Text, {style:{color:"#45d483", fontSize:12, fontWeight:"700"}}, tr("+{n} draft", {n:curDraftLen})) : null) : null,
            chId ? el(RN.View, {style:{flexDirection:"row", gap:8}},
                el(Press, {onPress:() => setMode("draft"), style:{flex:1, alignItems:"center", paddingVertical:7, borderRadius:10, backgroundColor:mode === "draft" ? "#5865F2" : "rgba(255,255,255,0.06)"}},
                    el(RN.Text, {style:{color:"#fff", fontSize:12, fontWeight:"700"}}, tr("Draft as ME"))),
                el(Press, {onPress:() => setMode("ask"), style:{flex:1, alignItems:"center", paddingVertical:7, borderRadius:10, backgroundColor:mode === "ask" ? "#5865F2" : "rgba(255,255,255,0.06)"}},
                    el(RN.Text, {style:{color:"#fff", fontSize:12, fontWeight:"700"}}, tr("Ask / Analyze")))) : null,
            mode === "draft" ? el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}},
                [["natural", tr("Natural")], ["casual", tr("Casual")], ["concise", tr("Concise")], ["funny", tr("Funny")]].map(([tv, tl]) => el(Press, {
                    key:"ptone-" + tv, onPress:() => setTone(tv),
                    style:{paddingHorizontal:10, paddingVertical:4, borderRadius:10, backgroundColor:tone === tv ? "rgba(88,101,242,0.28)" : "rgba(255,255,255,0.05)", borderWidth:1, borderColor:tone === tv ? "#5865F2" : "rgba(255,255,255,0.1)"}
                }, el(RN.Text, {style:{color:tone === tv ? "#ffffff" : "#b5bac1", fontSize:12, fontWeight:"700"}}, tl)))) : null,
            el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}}, presets.map((lbl, idx) => el(Press, {
                key:"ap-" + mode + "-" + idx,
                onPress:() => { setPromptTxt(lbl); runAsk(lbl); },
                style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:"rgba(255,255,255,0.06)", borderWidth:1, borderColor:"rgba(255,255,255,0.12)"}
            }, el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"600"}}, lbl)))),
            chId ? el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:8, alignItems:"center"}},
                el(Press, {onPress:() => setIncludeChat(v => !v),
                    style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:includeChat ? "rgba(88,101,242,0.25)" : "rgba(255,255,255,0.05)", borderWidth:1, borderColor:includeChat ? "#5865F2" : "rgba(255,255,255,0.12)"}},
                    el(RN.Text, {style:{color:includeChat ? "#c9cdfb" : "#949ba4", fontSize:12, fontWeight:"700"}},
                        includeChat ? tr("Include recent chat: ON") : tr("Include recent chat: OFF"))),
                el(Press, {onPress:() => { hideReviewSheet(ui, "BettercordAiPrompt"); aiReplySuggest3(chId, null); },
                    style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:"rgba(35,165,90,0.18)", borderWidth:1, borderColor:"#23a55a"}},
                    el(RN.Text, {style:{color:"#45d483", fontSize:12, fontWeight:"700"}}, tr("Suggest 3 Replies")))) : null,
            ui.TextInput ? el(ui.TextInput, {value:promptTxt, onChange:t => setPromptTxt(String(t || "")), multiline:true, placeholder:tr("Ask a question, draft a reply, or transform text...")}) :
                el(RN.TextInput, {value:promptTxt, onChangeText:t => setPromptTxt(String(t || "")), multiline:true, placeholder:tr("Ask a question, draft a reply, or transform text..."), style:{color:"#f2f3f5", minHeight:64, fontSize:14}}),
            el(RN.View, {style:{flexDirection:"row", gap:8}},
                el(Press, {disabled:busy || !promptTxt.trim(), onPress:() => runAsk(),
                    style:{flex:1, alignItems:"center", paddingVertical:11, borderRadius:10, backgroundColor:"#5865F2", opacity:busy || !promptTxt.trim() ? 0.5 : 1}},
                    el(RN.Text, {style:{color:"#fff", fontWeight:"700", fontSize:13}}, busy ? tr("Generating AI draft\u2026") : (mode === "draft" ? tr("Draft as ME") : tr("Ask AI")))),
                busy ? el(Press, {onPress:() => { aiReplyCancel(); setBusy(false); },
                    style:{paddingHorizontal:14, alignItems:"center", justifyContent:"center", paddingVertical:11, borderRadius:10, backgroundColor:"rgba(242,63,67,0.2)", borderWidth:1, borderColor:"#f23f43"}},
                    el(RN.Text, {style:{color:"#f23f43", fontWeight:"700", fontSize:13}}, tr("Cancel"))) : null),
            err ? el(RN.Text, {style:{color:"#f23f43", fontSize:12, fontWeight:"600"}}, err) : null,
            ans ? el(Scroll, {style:{maxHeight:240, borderRadius:12, backgroundColor:"rgba(255,255,255,0.04)", padding:12}},
                meta ? el(RN.Text, {style:{color:"#949ba4", fontSize:12, fontWeight:"600", marginBottom:6}}, meta) : null,
                el(RN.Text, {selectable:true, style:{color:"#f2f3f5", fontSize:14, lineHeight:20}}, ans)) : null,
            ans ? el(RN.View, {style:{flexDirection:"row", gap:8}},
                el(Press, {onPress:copyAns, style:{flex:1, alignItems:"center", paddingVertical:10, borderRadius:10, backgroundColor:"rgba(255,255,255,0.08)"}},
                    el(RN.Text, {style:{color:"#f2f3f5", fontWeight:"700", fontSize:13}}, tr("Copy"))),
                chId ? el(Press, {onPress:insertAns, style:{flex:1, alignItems:"center", paddingVertical:10, borderRadius:10, backgroundColor:"rgba(88,101,242,0.22)", borderWidth:1, borderColor:"#5865F2"}},
                    el(RN.Text, {style:{color:"#c9cdfb", fontWeight:"700", fontSize:13}}, tr("Insert into live chat"))) : null) : null));
    }
    function openAiPromptSheet(channelId) {
        const ui = reviewUI();
        if (!enabled("aiReply")) return false;
        if (React && RN && ui.ActionSheet && typeof ui.showSheet === "function") {
            try {
                ui.showSheet({key:"BettercordAiPrompt", content:el(AiPromptSheet, {channelId}), stackingBehavior:"stack"});
                return true;
            } catch (_) { void _; }
        }
        reviewToast(ui, tr("AI Companion Ready"), bcIcon(18032, "SparklesIcon"));
        return false;
    }
    function aiReplyDraftToBox(channelId, targetMsg, toneOverride) {
        const ui = reviewUI();
        if (!enabled("aiReply")) return Promise.resolve(false);
        if (aiReplyState.busy) { reviewToast(ui, tr("Generating AI draft\u2026"), bcIcon(18032, "SparklesIcon")); return Promise.resolve(false); }
        if (!aiReplyChannelAllowed(channelId)) {
            reviewToast(ui, tr("AI Draft Reply is limited to DMs (change scope in AI settings)"), bcIcon(8104, "WarningIcon"));
            return Promise.resolve(false);
        }
        const ready = aiReplyEngineReady();
        if (!ready.ok) { showProblem(ready.title, ready.message); return Promise.resolve(false); }
        const pkt = aiReplyBuildPacket(channelId, targetMsg, {includeDraft:true});
        if (!pkt.lines.length) {
            reviewToast(ui, tr("No recent messages found to reply to"), bcIcon(8104, "WarningIcon"));
            return Promise.resolve(false);
        }
        aiReplyState.busy = true;
        aiReplyState.lastError = "";
        notify("aiReply");
        reviewToast(ui, tr("Drafting AI reply\u2026"), bcIcon(18032, "SparklesIcon"));
        const tone = toneOverride || settings.aiReplyTone || "natural";
        const toneGuide = AI_TONE_INSTRUCTIONS[tone] || "";
        const basePrompt = (settings.aiReplySystemPrompt || "Reply concisely in a natural casual tone matching the conversation.").trim();
        const idGuide = aiReplyIdentityGuide(pkt.identity, {mode:"draft", targetIsMe:pkt.targetIsMe});
        const sysPrompt = [basePrompt, toneGuide, idGuide, aiReplyStyleGuide(), aiReplyLanguageGuide()].filter(Boolean).join(" ");
        return aiReplyInvokeEngine(sysPrompt, pkt.text, {}).then(res => {
            const cleanBody = aiReplyCleanDraftText(res.text, pkt.identity) || res.text;
            const finalDraft = (settings.aiReplyPrefix ? "[AI] " : "") + cleanBody.slice(0, 1800);
            aiReplySavePrev(channelId);
            const wrote = betterComposerWriteDraft(channelId, finalDraft, {focus:true});
            if (wrote) {
                patchHit("aiReply");
                haptic("IMPACT_LIGHT");
                reviewToast(ui, tr("AI draft ready — review before sending"), bcIcon(7683, "CircleCheckIcon"));
            } else {
                patchHit("aiReply");
                aiReplyOpenResultSheet("AI Draft Reply", res.model + " \u00b7 " + res.elapsedMs + " ms", finalDraft, channelId,
                    () => aiReplyDraftToBox(channelId, targetMsg, toneOverride),
                    tk => aiReplyDraftToBox(channelId, targetMsg, tk));
            }
            aiReplyState.busy = false;
            notify("aiReply");
            return true;
        }).catch(err => {
            aiReplyState.busy = false;
            if (err && err.bcCancelled) { notify("aiReply"); return false; }
            aiReplyState.lastError = String(err && err.message || err).slice(0, 160);
            notify("aiReply");
            showProblem(err && err.bcTitle || "Couldn't generate AI draft", aiReplyState.lastError);
            return false;
        });
    }
    function aiReplySuggest3(channelId, targetMsg) {
        const ui = reviewUI();
        if (!enabled("aiReply") || !channelId) return Promise.resolve(false);
        if (aiReplyState.busy) { reviewToast(ui, tr("AI is busy\u2026"), bcIcon(18032, "SparklesIcon")); return Promise.resolve(false); }
        if (!aiReplyChannelAllowed(channelId)) {
            reviewToast(ui, tr("AI Draft Reply is limited to DMs (change scope in AI settings)"), bcIcon(8104, "WarningIcon"));
            return Promise.resolve(false);
        }
        const ready = aiReplyEngineReady();
        if (!ready.ok) { showProblem(ready.title, ready.message); return Promise.resolve(false); }
        const pkt = aiReplyBuildPacket(channelId, targetMsg, {includeDraft:true});
        if (!pkt.lines.length) { reviewToast(ui, tr("No recent messages found to reply to"), bcIcon(8104, "WarningIcon")); return Promise.resolve(false); }
        aiReplyState.busy = true;
        aiReplyState.lastError = "";
        notify("aiReply");
        reviewToast(ui, tr("Generating 3 reply ideas\u2026"), bcIcon(18032, "SparklesIcon"));
        const idGuide = aiReplyIdentityGuide(pkt.identity, {mode:"draft", targetIsMe:pkt.targetIsMe});
        const sysPrompt = ["Write exactly 3 short, distinct natural reply options numbered 1., 2., 3. on separate lines (relaxed, direct, playful). Return only the 3 lines.", idGuide, aiReplyStyleGuide(), aiReplyLanguageGuide()].filter(Boolean).join(" ");
        return aiReplyInvokeEngine(sysPrompt, pkt.text, {maxTokens:280, temperature:0.7}).then(res => {
            aiReplyState.busy = false;
            patchHit("aiReply");
            notify("aiReply");
            const picks = String(res.text || "").split(/\r?\n/).map(s => aiReplyCleanDraftText(s.replace(/^\s*(?:\d+[.):\-]\s*|[-*•]\s*)/, "").trim(), pkt.identity)).filter(Boolean).slice(0, 3);
            const hide = () => hideReviewSheet(ui, "BettercordAiPick3");
            if (picks.length > 1) {
                const opts = picks.map((pTxt, idx) => ({
                    label:(idx + 1) + ". " + pTxt,
                    IconComponent:bcIcon(18032, "SparklesIcon"),
                    onPress:() => {
                        hide();
                        aiReplySavePrev(channelId);
                        const finalDraft = (settings.aiReplyPrefix ? "[AI] " : "") + pTxt.slice(0, 1800);
                        if (betterComposerWriteDraft(channelId, finalDraft, {focus:true})) {
                            reviewToast(ui, tr("AI draft ready — review before sending"), bcIcon(7683, "CircleCheckIcon"));
                        }
                    }
                })).concat([{label:tr("Regenerate 3 ideas"), IconComponent:bcIcon(13157, "ArrowsUpDownIcon"), onPress:() => { hide(); aiReplySuggest3(channelId, targetMsg); }}]);
                if (openSimpleSheet("BettercordAiPick3", tr("Pick an AI Reply"), opts)) return true;
            }
            aiReplyOpenResultSheet("3 Reply Ideas", res.model + " \u00b7 " + res.elapsedMs + " ms", res.text, channelId, () => aiReplySuggest3(channelId, targetMsg));
            return true;
        }).catch(err => {
            aiReplyState.busy = false;
            if (err && err.bcCancelled) { notify("aiReply"); return false; }
            aiReplyState.lastError = String(err && err.message || err).slice(0, 160);
            notify("aiReply");
            showProblem(err && err.bcTitle || "Couldn't generate AI draft", aiReplyState.lastError);
            return false;
        });
    }
    function aiReplyPolishDraft(channelId, styleKey) {
        const ui = reviewUI();
        if (!enabled("aiReply") || !channelId) return Promise.resolve(false);
        const cur = betterComposerReadDraft(channelId).trim();
        if (!cur) { reviewToast(ui, tr("Type a draft first to rewrite it"), bcIcon(8104, "WarningIcon")); return Promise.resolve(false); }
        if (aiReplyState.busy) { reviewToast(ui, tr("Generating AI draft\u2026"), bcIcon(18032, "SparklesIcon")); return Promise.resolve(false); }
        const modes = {
            grammar:"Fix spelling, grammar, and clarity while keeping the exact meaning and tone. Return only the rewritten message.",
            shorter:"Make this message much shorter and punchier while keeping the key point. Return only the rewritten message.",
            casual:"Rewrite this in a relaxed, natural casual tone. Return only the rewritten message.",
            formal:"Rewrite this in a clear, polite, professional tone. Return only the rewritten message.",
            funny:"Rewrite this with light playful wit without being cringe. Return only the rewritten message."
        };
        const sysPrompt = (modes[styleKey] || modes.grammar) + (styleKey === "casual" && aiReplyStyleGuide() ? " " + aiReplyStyleGuide() : "");
        aiReplyState.busy = true;
        aiReplyState.lastError = "";
        notify("aiReply");
        reviewToast(ui, tr("Rewriting draft\u2026"), bcIcon(18032, "SparklesIcon"));
        return aiReplyInvokeEngine(sysPrompt, cur.slice(0, 1500), {maxTokens:260, temperature:0.5}).then(res => {
            aiReplySavePrev(channelId);
            if (betterComposerWriteDraft(channelId, res.text.slice(0, 1800))) {
                patchHit("aiReply");
                haptic("IMPACT_LIGHT");
                reviewToast(ui, tr("Draft polished — tap Undo AI to revert"), bcIcon(7683, "CircleCheckIcon"));
            }
            aiReplyState.busy = false;
            notify("aiReply");
            return true;
        }).catch(err => {
            aiReplyState.busy = false;
            if (err && err.bcCancelled) { notify("aiReply"); return false; }
            aiReplyState.lastError = String(err && err.message || err).slice(0, 140);
            notify("aiReply");
            showProblem(err && err.bcTitle || "Couldn't polish draft", aiReplyState.lastError);
            return false;
        });
    }
    function aiReplySummarizeChannel(channelId, focusMsg) {
        const ui = reviewUI();
        if (!enabled("aiReply") || !channelId) return Promise.resolve(false);
        if (aiReplyState.busy) { reviewToast(ui, tr("AI is busy\u2026"), bcIcon(18032, "SparklesIcon")); return Promise.resolve(false); }
        const pkt = aiReplyBuildPacket(channelId, focusMsg, {limit:Math.max(12, Math.min(20, Number(settings.aiReplyContextCount) || 12))});
        if (!pkt.lines.length) { reviewToast(ui, tr("No recent messages found to summarize"), bcIcon(8104, "WarningIcon")); return Promise.resolve(false); }
        aiReplyState.busy = true;
        aiReplyState.lastError = "";
        notify("aiReply");
        reviewToast(ui, tr("Summarizing conversation\u2026"), bcIcon(18032, "SparklesIcon"));
        const idGuide = aiReplyIdentityGuide(pkt.identity, {mode:"summary"});
        const sysPrompt = ["Summarize these chat messages into 3 to 5 crisp bullet points covering key topics, decisions, or unanswered questions. Keep names clear and concise.", idGuide, aiReplyLanguageGuide()].filter(Boolean).join(" ");
        return aiReplyInvokeEngine(sysPrompt, pkt.text, {maxTokens:360, temperature:0.35}).then(res => {
            aiReplyState.busy = false;
            patchHit("aiReply");
            notify("aiReply");
            aiReplyOpenResultSheet("Chat TL;DR Summary", res.model + " · " + res.elapsedMs + " ms", res.text, channelId, () => aiReplySummarizeChannel(channelId, focusMsg));
            return true;
        }).catch(err => {
            aiReplyState.busy = false;
            if (err && err.bcCancelled) { notify("aiReply"); return false; }
            aiReplyState.lastError = String(err && err.message || err).slice(0, 140);
            notify("aiReply");
            showProblem(err && err.bcTitle || "Couldn't summarize chat", aiReplyState.lastError);
            return false;
        });
    }
    function aiReplyExplainMessage(msg, translateMode) {
        const ui = reviewUI();
        const raw = msg && String(msg.content || "").trim();
        if (!enabled("aiReply") || !raw) { reviewToast(ui, tr("Message has no text to analyze"), bcIcon(8104, "WarningIcon")); return Promise.resolve(false); }
        if (aiReplyState.busy) { reviewToast(ui, tr("AI is busy\u2026"), bcIcon(18032, "SparklesIcon")); return Promise.resolve(false); }
        aiReplyState.busy = true;
        aiReplyState.lastError = "";
        notify("aiReply");
        const lang = (settings.aiReplyLang && settings.aiReplyLang !== "match" && settings.aiReplyLang !== "app") ? settings.aiReplyLang : (uiLanguage ? uiLanguage() : "en");
        const sysPrompt = translateMode
            ? ("Translate this Discord message naturally into language code '" + lang + "' and explain any slang briefly if needed.")
            : "Briefly explain what this Discord message means, its tone/subtext, and any jargon or acronyms, in 2-4 plain sentences.";
        reviewToast(ui, translateMode ? tr("Translating with AI\u2026") : tr("Explaining message\u2026"), bcIcon(18032, "SparklesIcon"));
        return aiReplyInvokeEngine(sysPrompt, raw.slice(0, 1500), {maxTokens:300, temperature:0.35}).then(res => {
            aiReplyState.busy = false;
            patchHit("aiReply");
            notify("aiReply");
            aiReplyOpenResultSheet(translateMode ? "AI Translation" : "AI Message Explanation", res.model + " · " + res.elapsedMs + " ms", res.text, msg.channel_id, () => aiReplyExplainMessage(msg, translateMode));
            return true;
        }).catch(err => {
            aiReplyState.busy = false;
            if (err && err.bcCancelled) { notify("aiReply"); return false; }
            aiReplyState.lastError = String(err && err.message || err).slice(0, 140);
            notify("aiReply");
            showProblem(err && err.bcTitle || "AI request failed", aiReplyState.lastError);
            return false;
        });
    }
    function aiReplyTestConnection() {
        const ui = reviewUI();
        if (aiReplyState.busy) return Promise.resolve(false);
        aiReplyState.busy = true;
        aiReplyState.lastError = "";
        notify("aiReply");
        return aiReplyInvokeEngine("Reply in one short friendly sentence.", "Say hi to test this AI engine.", {maxTokens:48, temperature:0.2}).then(res => {
            aiReplyState.busy = false;
            aiReplyState.pingMs = res.elapsedMs;
            notify("aiReply");
            reviewToast(ui, tr("AI ready ({ms} ms): {reply}", {ms:res.elapsedMs, reply:res.text.slice(0, 48)}), bcIcon(7683, "CircleCheckIcon"));
            return true;
        }).catch(err => {
            aiReplyState.busy = false;
            if (err && err.bcCancelled) { notify("aiReply"); return false; }
            aiReplyState.lastError = String(err && err.message || err).slice(0, 160);
            notify("aiReply");
            showProblem(err && err.bcTitle || "AI connection failed", aiReplyState.lastError);
            return false;
        });
    }
    function openAiToolsSheet(channelId, targetMsg) {
        const ui = reviewUI();
        if (!channelId || !enabled("aiReply")) return false;
        const hide = () => hideReviewSheet(ui, "BettercordAiToolsSheet");
        const hasDraft = !!betterComposerReadDraft(channelId).trim();
        const allowDraft = aiReplyChannelAllowed(channelId);
        const isMuted = aiReplyIsChannelMuted(channelId);
        const betaOn = settings.aiReplyBetaIdentity !== false;
        const idInfo = betaOn ? aiReplyResolveIdentity(channelId, targetMsg || null) : null;
        const opts = [
            idInfo ? {label:tr("Beta Identity: {badge}", {badge:idInfo.badgeText}), IconComponent:bcIcon(10895, "ShieldIcon"), onPress:() => { hide(); openAiContextPreviewSheet(channelId, targetMsg || null); }} : null,
            allowDraft ? {label:tr(idInfo && idInfo.targetIsMe ? "Continue My Message (Default)" : "Draft Reply (Default)"), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:() => { hide(); aiReplyDraftToBox(channelId, targetMsg || null); }} : null,
            allowDraft ? {label:tr("Suggest 3 Quick Replies"), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:() => { hide(); aiReplySuggest3(channelId, targetMsg || null); }} : null,
            allowDraft ? {label:tr("Draft: Casual & Friendly"), IconComponent:bcIcon(6796, "ChatIcon"), onPress:() => { hide(); aiReplyDraftToBox(channelId, targetMsg || null, "casual"); }} : null,
            allowDraft ? {label:tr("Draft: Crisp & Concise"), IconComponent:bcIcon(12323, "SpeedometerIcon"), onPress:() => { hide(); aiReplyDraftToBox(channelId, targetMsg || null, "concise"); }} : null,
            allowDraft ? {label:tr("Draft: Playful / Funny"), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:() => { hide(); aiReplyDraftToBox(channelId, targetMsg || null, "funny"); }} : null,
            allowDraft ? {label:tr("Draft: Formal & Clear"), IconComponent:bcIcon(10895, "ShieldIcon"), onPress:() => { hide(); aiReplyDraftToBox(channelId, targetMsg || null, "formal"); }} : null,
            {label:tr("Ask AI Anything..."), IconComponent:bcIcon(7422, "MagnifyingGlassIcon"), onPress:() => { hide(); openAiPromptSheet(channelId); }},
            hasDraft ? {label:tr("Proofread / Fix Draft Grammar"), IconComponent:bcIcon(17764, "WrenchIcon"), onPress:() => { hide(); aiReplyPolishDraft(channelId, "grammar"); }} : null,
            hasDraft ? {label:tr("Make Draft Shorter"), IconComponent:bcIcon(12323, "SpeedometerIcon"), onPress:() => { hide(); aiReplyPolishDraft(channelId, "shorter"); }} : null,
            {label:tr("TL;DR Summarize Recent Chat"), IconComponent:bcIcon(7422, "MagnifyingGlassIcon"), onPress:() => { hide(); aiReplySummarizeChannel(channelId, targetMsg || null); }},
            targetMsg && targetMsg.content ? {label:tr("Explain Message Tone / Meaning"), IconComponent:bcIcon(6796, "ChatIcon"), onPress:() => { hide(); aiReplyExplainMessage(targetMsg, false); }} : null,
            targetMsg && targetMsg.content ? {label:tr("Translate Message with AI"), IconComponent:bcIcon(9628, "LanguageIcon"), onPress:() => { hide(); aiReplyExplainMessage(targetMsg, true); }} : null,
            {label:tr("Preview AI Context Packet (Beta)"), IconComponent:bcIcon(6986, "EyeIcon"), onPress:() => { hide(); openAiContextPreviewSheet(channelId, targetMsg || null); }},
            {label:tr("Learn My Typing Style from This Chat"), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:() => { hide(); if (!settings.aiReplyLearnStyle) setSetting("aiReplyLearnStyle", true); aiReplyAnalyzeMyMessages(channelId, true); }},
            {label:tr(isMuted ? "Show AI Bar in This Chat" : "Hide AI Bar in This Chat"), IconComponent:bcIcon(9269, "BellIcon"), onPress:() => { hide(); aiReplyToggleMuteChannel(channelId); }},
            aiReplyState.undoChannelId === channelId ? {label:tr("Undo Last AI Draft"), IconComponent:bcIcon(13157, "ArrowsUpDownIcon"), onPress:() => { hide(); aiReplyUndoDraft(channelId); }} : null,
            {label:tr("Open AI Companion Settings"), IconComponent:bcIcon(17764, "WrenchIcon"), onPress:() => { hide(); openSettings("BETTERCORD_AIREPLY"); }}
        ].filter(Boolean);
        return openSimpleSheet("BettercordAiToolsSheet", tr("AI Companion Tools"), opts);
    }
    const AI_CHIP_DARK = {
        chip:{flexDirection:"row", alignItems:"center", gap:5, minHeight:34, paddingHorizontal:11, paddingVertical:6, borderRadius:17, backgroundColor:"#2b2d31", borderWidth:1, borderColor:"rgba(255,255,255,0.12)"},
        chipPrimary:{flexDirection:"row", alignItems:"center", gap:5, minHeight:34, paddingHorizontal:12, paddingVertical:6, borderRadius:17, backgroundColor:"#2b2d31", borderWidth:1, borderColor:"#5865f2"},
        chipBusy:{flexDirection:"row", alignItems:"center", gap:5, minHeight:34, paddingHorizontal:12, paddingVertical:6, borderRadius:17, backgroundColor:"rgba(242,63,67,0.22)", borderWidth:1, borderColor:"#f23f43"},
        chipProof:{flexDirection:"row", alignItems:"center", gap:4, minHeight:34, paddingHorizontal:11, paddingVertical:6, borderRadius:17, backgroundColor:"rgba(35,165,90,0.16)", borderWidth:1, borderColor:"#23a55a"},
        chipUndo:{flexDirection:"row", alignItems:"center", gap:4, minHeight:34, paddingHorizontal:11, paddingVertical:6, borderRadius:17, backgroundColor:"rgba(242,169,59,0.16)", borderWidth:1, borderColor:"rgba(242,169,59,0.5)"},
        text:{color:"#dbdee1", fontSize:12, fontWeight:"600"},
        textAccent:{color:"#c9cdfb", fontSize:12, fontWeight:"700"},
        textBusy:{color:"#f23f43", fontSize:12, fontWeight:"700"},
        textProof:{color:"#45d483", fontSize:12, fontWeight:"700"},
        textUndo:{color:"#f2a93b", fontSize:12, fontWeight:"700"}
    };
    function AiReplyQuickChip() {
        useSettings("aiReply", "betterComposer");
        useLanguage();
        const ac = useThemed("aiQuickChip", c => ({
            chip:cloneRecord(AI_CHIP_DARK.chip, {backgroundColor:c.CARD_BACKGROUND_DEFAULT || "#2b2d31", borderColor:c.BORDER_SUBTLE || c.BACKGROUND_MOD_STRONG || "rgba(255,255,255,0.12)"}),
            chipPrimary:cloneRecord(AI_CHIP_DARK.chipPrimary, {backgroundColor:c.CARD_BACKGROUND_DEFAULT || "#2b2d31", borderColor:c.BACKGROUND_BRAND || "#5865f2"}),
            chipBusy:cloneRecord(AI_CHIP_DARK.chipBusy, {borderColor:c.TEXT_DANGER || "#f23f43"}),
            chipProof:cloneRecord(AI_CHIP_DARK.chipProof, {borderColor:c.TEXT_POSITIVE || "#23a55a"}),
            chipUndo:cloneRecord(AI_CHIP_DARK.chipUndo, {backgroundColor:c.CARD_BACKGROUND_DEFAULT || "rgba(242,169,59,0.16)", borderColor:c.TEXT_WARNING || "#f2a93b"}),
            text:cloneRecord(AI_CHIP_DARK.text, {color:c.TEXT_DEFAULT || "#dbdee1"}),
            textAccent:cloneRecord(AI_CHIP_DARK.textAccent, {color:c.TEXT_BRAND || "#c9cdfb"}),
            textBusy:cloneRecord(AI_CHIP_DARK.textBusy, {color:c.TEXT_DANGER || "#f23f43"}),
            textProof:cloneRecord(AI_CHIP_DARK.textProof, {color:c.TEXT_POSITIVE || "#45d483"}),
            textUndo:cloneRecord(AI_CHIP_DARK.textUndo, {color:c.TEXT_WARNING || "#f2a93b"})
        }), AI_CHIP_DARK);
        if (!React || !RN || !enabled("aiReply")) return null;
        const chId = betterComposerCurrentChannel();
        if (!chId || aiReplyIsChannelMuted(chId)) return null;
        const allowDraft = aiReplyChannelAllowed(chId);
        const draftLen = betterComposerReadDraft(chId).trim().length;
        const hit = {top:6, bottom:6, left:4, right:4};
        let winW = 400, fontScale = 1;
        try {
            if (RN.Dimensions && typeof RN.Dimensions.get === "function") {
                const win = RN.Dimensions.get("window");
                if (win && win.width > 0) winW = win.width;
                if (win && win.fontScale > 0) fontScale = win.fontScale;
            }
        } catch (_) { void _; }
        const useScroll = !!(RN.ScrollView && (winW < 380 || fontScale >= 1.25));
        const busy = !!aiReplyState.busy;
        const chips = [
            allowDraft ? el(RN.Pressable, {key:"draft", accessibilityRole:"button", accessibilityLabel:busy ? tr("Cancel AI draft generation") : tr("Generate AI draft reply"), accessibilityState:{busy}, hitSlop:hit, onPress:() => busy ? aiReplyCancel() : aiReplyDraftToBox(chId, null),
                style:busy ? ac.chipBusy : ac.chipPrimary},
                el(bcIcon(18032, "SparklesIcon"), {size:"xs", color:busy ? ac.textBusy.color : ac.textAccent.color}),
                el(RN.Text, {style:busy ? ac.textBusy : ac.textAccent}, busy ? tr("Cancel AI") : tr("AI Draft Reply"))) : null,
            allowDraft && !busy ? el(RN.Pressable, {key:"ideas", accessibilityRole:"button", accessibilityLabel:tr("Generate 3 AI reply ideas"), hitSlop:hit, onPress:() => aiReplySuggest3(chId, null),
                style:ac.chipPrimary},
                el(RN.Text, {style:ac.textAccent}, tr("3 Ideas"))) : null,
            draftLen >= 6 && !busy ? el(RN.Pressable, {key:"proof", accessibilityRole:"button", accessibilityLabel:tr("Proofread current draft"), hitSlop:hit, onPress:() => aiReplyPolishDraft(chId, "grammar"),
                style:ac.chipProof},
                el(RN.Text, {style:ac.textProof}, tr("Proofread"))) : null,
            el(RN.Pressable, {key:"tools", accessibilityRole:"button", accessibilityLabel:tr("Open AI Tools"), hitSlop:hit, onPress:() => openAiToolsSheet(chId, null),
                style:ac.chip},
                el(bcIcon(17764, "WrenchIcon"), {size:"xs", color:ac.text.color}),
                el(RN.Text, {style:ac.text}, tr("AI Tools"))),
            el(RN.Pressable, {key:"ask", accessibilityRole:"button", accessibilityLabel:tr("Ask AI anything"), hitSlop:hit, onPress:() => openAiPromptSheet(chId),
                style:ac.chip},
                el(bcIcon(7422, "MagnifyingGlassIcon"), {size:"xs", color:ac.text.color}),
                el(RN.Text, {style:ac.text}, tr("Ask AI"))),
            aiReplyState.undoChannelId === chId ? el(RN.Pressable, {key:"undo", accessibilityRole:"button", accessibilityLabel:tr("Undo last AI draft"), hitSlop:hit, onPress:() => aiReplyUndoDraft(chId),
                style:ac.chipUndo},
                el(RN.Text, {style:ac.textUndo}, tr("Undo AI"))) : null
        ];
        if (useScroll) {
            return el(RN.ScrollView, {key:"bc-ai-chip-scroll", horizontal:true, showsHorizontalScrollIndicator:false, keyboardShouldPersistTaps:"always", contentContainerStyle:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10, paddingTop:6, paddingBottom:4}}, chips);
        }
        return el(RN.View, {key:"bc-ai-chip-row", style:{flexDirection:"row", flexWrap:"wrap", alignItems:"center", gap:6, paddingHorizontal:10, paddingTop:6, paddingBottom:4}}, chips);
    }
    function aiReplyComposerBarHook(orig, self, args) {
        const tree = orig.apply(self, args);
        if (!enabled("aiReply") || (features.betterComposer && enabled("betterComposer")) || !React || !RN || !tree) return tree;
        try {
            let added = false;
            const cloned = cloneTree(tree, (node, nodeProps) => {
                if (added || !("onStartShouldSetResponder" in nodeProps) || !("onResponderRelease" in nodeProps) || !("accessibilityElementsHidden" in nodeProps) || nodeProps.collapsable !== false) return nodeProps;
                added = true;
                const kids = Array.isArray(nodeProps.children) ? nodeProps.children : nodeProps.children == null ? [] : [nodeProps.children];
                return cloneRecord(nodeProps, {children:[el(AiReplyQuickChip, {key:"bc-ai-draft-strip"})].concat(kids)});
            }, 0, () => added);
            return added ? cloned : el(RN.View, {key:"bc-ai-wrap"}, el(AiReplyQuickChip, {key:"bc-ai-draft-strip"}), tree);
        } catch (_) { return tree; }
    }
    function aiReplyMsgSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], msg = props && props.message;
        if (!enabled("aiReply") || !React || !tree || !msg || !msg.channel_id) return tree;
        let next = tree;
        const us = userStore || inspectedExport(1389, "default");
        const me = us && typeof us.getCurrentUser === "function" ? us.getCurrentUser() : null;
        const msgIsMe = !!(me && me.id && msg.author && String(msg.author.id) === String(me.id));
        if (aiReplyChannelAllowed(msg.channel_id)) {
            next = sheetAddRow(next, props, "bettercord-ai-draft", tr(msgIsMe ? "Continue with AI" : "Draft AI reply"), bcIcon(18032, "SparklesIcon"), () => {
                aiReplyDraftToBox(msg.channel_id, msg);
            });
        }
        next = sheetAddRow(next, props, "bettercord-ai-tools", tr("AI Message Tools"), bcIcon(17764, "WrenchIcon"), () => {
            openAiToolsSheet(msg.channel_id, msg);
        });
        return next;
    }
    function AiReplySettings() {
        useSettings("aiReply");
        useLanguage();
        const ui = reviewUI();
        const provider = settings.aiReplyProvider || "nano";
        const fetched = Array.isArray(aiReplyState.fetchedModels[provider]) ? aiReplyState.fetchedModels[provider] : [];
        const modelChoices = fetched.slice(0, 12);
        const [aiTab, setAiTab] = React.useState("engine");
        const [keyDraft, setKeyDraft] = React.useState("");
        const [modelDraft, setModelDraft] = React.useState(settings.aiReplyModel || fetched[0] || "");
        const [epDraft, setEpDraft] = React.useState(settings.aiReplyEndpoint || "");
        const [localDraft, setLocalDraft] = React.useState(settings.aiReplyLocalUrl || "http://127.0.0.1:11434");
        const [promptDraft, setPromptDraft] = React.useState(settings.aiReplySystemPrompt || "");
        React.useEffect(() => { setModelDraft(settings.aiReplyModel || fetched[0] || ""); }, [settings.aiReplyModel, provider, fetched.length]);
        React.useEffect(() => { setEpDraft(settings.aiReplyEndpoint || ""); }, [settings.aiReplyEndpoint]);
        React.useEffect(() => { setLocalDraft(settings.aiReplyLocalUrl || "http://127.0.0.1:11434"); }, [settings.aiReplyLocalUrl]);
        React.useEffect(() => { setPromptDraft(settings.aiReplySystemPrompt || ""); }, [settings.aiReplySystemPrompt]);
        React.useEffect(() => { if (!aiReplyState.deviceCaps && !aiReplyState.probing) aiReplyProbeDevice(false); }, []);
        React.useEffect(() => {
            if (provider === "nano") return;
            const hasCache = Array.isArray(aiReplyState.fetchedModels[provider]) && aiReplyState.fetchedModels[provider].length > 0;
            const readyToDetect = provider === "local" ? /^https?:\/\/\S+/i.test(settings.aiReplyLocalUrl || "")
                : provider === "custom" ? /^https?:\/\/\S+/i.test(settings.aiReplyEndpoint || "")
                : !!aiReplyGetKeyFor(provider);
            if (!hasCache && readyToDetect && !aiReplyState.fetchingModels) {
                aiReplyFetchModels(provider, {silent:true});
            }
        }, [provider]);
        const isDl = !!(aiReplyState.downloading || (aiReplyState.deviceCaps && aiReplyState.deviceCaps.nano && aiReplyState.deviceCaps.nano.status === "downloading"));
        React.useEffect(() => {
            if (!isDl || typeof global.setInterval !== "function") return undefined;
            const id = global.setInterval(() => aiReplyProbeDevice(false), 2000);
            return () => { if (typeof global.clearInterval === "function") global.clearInterval(id); };
        }, [isDl]);
        if (!React || !RN) return null;
        const on = enabled("aiReply"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Row = ui.TableRow;
        const savedKey = aiReplyGetKeyFor(provider);
        const hasKey = !!savedKey;
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const caps = aiReplyState.deviceCaps, nano = caps && caps.nano;
        const dlPct = nano && typeof nano.progress === "number" && nano.progress >= 0 ? nano.progress : -1;
        const nanoMeta = nano && nano.baseModel ? (nano.baseModel + (nano.tokenLimit > 0 ? " \u00b7 " + nano.tokenLimit + " tok" : "")) : "Gemini Nano";
        const nanoLabel = !caps ? tr("Scanning device AI capabilities\u2026")
            : !caps.nanoBridge ? tr("On-device Gemini Nano module not bundled (rebuild with aiReply patch)")
            : nano && nano.status === "available" ? tr("{model} ready on-device (0 KB network)", {model:nanoMeta})
            : nano && nano.status === "downloadable" ? tr("Gemini Nano supported \u2014 tap Download to fetch via AICore")
            : nano && nano.status === "downloading" ? (dlPct >= 0 ? tr("Gemini Nano downloading ({pct}%)\u2026", {pct:dlPct}) : tr("Gemini Nano downloading in background\u2026"))
            : String((nano && nano.error) || tr("Gemini Nano unsupported on this hardware \u2014 use Local or Cloud"));
        const nanoAccent = nano && nano.status === "available" ? "#23a55a" : (nano && (nano.status === "downloadable" || nano.status === "downloading")) ? "#5865f2" : "#949ba4";
        const hwInfo = caps ? ((caps.device || "Android") + " \u00b7 Android API " + (caps.sdkInt || "?") + (caps.totalRamMb ? " \u00b7 " + caps.totalRamMb + " MB RAM" : "")) : "";
        const localFound = caps && Array.isArray(caps.localServers) ? caps.localServers : [];
        const styleProf = aiReplyStyleProfileObj();
        const curCh = betterComposerCurrentChannel();
        const chMuted = curCh && aiReplyIsChannelMuted(curCh);
        const keyMap = aiReplyKeyMapObj();
        const savedProvs = Object.keys(keyMap).filter(k => keyMap[k]);
        const curIdentity = curCh ? aiReplyResolveIdentity(curCh, null) : null;
        const mutedList = String(settings.aiReplyMuteChannels || "").split(",").map(s => s.trim()).filter(Boolean);
        const providerMeta = [
            {id:"nano", short:tr("Google Gemini Nano (On-Device)"), name:tr("Google Gemini Nano (On-Device)"), sub:tr("Runs privately inside Android AICore \u2014 zero API key or cloud upload.")},
            {id:"local", short:tr("Local / LAN Server (Ollama / llama.cpp / PocketPal)"), name:tr("Local / LAN Server (Ollama / llama.cpp / PocketPal)"), sub:tr("Zero API key. Connects to 127.0.0.1 or private LAN http:// server and auto-detects loaded models.")},
            {id:"gemini", short:tr("Google Gemini (Cloud BYOK)"), name:tr("Google Gemini (Cloud BYOK)"), sub:tr("Uses your Google Gemini API key and auto-detects available chat models.")},
            {id:"groq", short:tr("Groq (Cloud BYOK)"), name:tr("Groq (Cloud BYOK)"), sub:tr("Uses your Groq API key and auto-detects available chat models.")},
            {id:"openai", short:tr("OpenAI (Cloud BYOK)"), name:tr("OpenAI (Cloud BYOK)"), sub:tr("Uses your OpenAI API key and auto-detects available chat models.")},
            {id:"deepseek", short:tr("DeepSeek (Cloud BYOK)"), name:tr("DeepSeek (Cloud BYOK)"), sub:tr("Uses your DeepSeek API key and auto-detects available chat models.")},
            {id:"custom", short:tr("Custom OpenAI-compatible URL"), name:tr("Custom OpenAI-compatible URL"), sub:tr("Point to your own OpenAI-compatible server and detect its models.")}
        ];
        const activeMeta = providerMeta.find(pm => pm.id === provider) || providerMeta[0];
        const activeModelLabel = provider === "nano" ? (nano && nano.baseModel ? nano.baseModel : "Gemini Nano") : ((settings.aiReplyModel || "").trim() || fetched[0] || tr("Auto-detect"));
        const providerReadyDot = pid => {
            if (pid === "nano") return nano && nano.status === "available" ? "#23a55a" : "#5865f2";
            if (pid === "local") return (localFound.length || /^https?:\/\//i.test(settings.aiReplyLocalUrl || "")) ? "#23a55a" : "#949ba4";
            if (pid === "custom") return (settings.aiReplyEndpoint && (aiReplyGetKeyFor("custom") || aiReplyIsPrivateHttp(settings.aiReplyEndpoint))) ? "#23a55a" : "#f0b232";
            return aiReplyGetKeyFor(pid) ? "#23a55a" : "#f0b232";
        };
        const engineTabBody = [
            el(Group, {key:"prov", title:tr("AI Engine ({name})", {name:activeMeta.short})},
                Row ? el(Row, {key:"active-eng", label:activeMeta.name, subLabel:activeMeta.sub + "\n" + tr("Model: {model}", {model:activeModelLabel}), icon:rowIcon(18032, "SparklesIcon")}) : null,
                el(RN.View, {key:"prov-pills", style:{flexDirection:"row", flexWrap:"wrap", gap:6, paddingHorizontal:12, paddingBottom:10}},
                    providerMeta.map(pm => {
                        const sel = provider === pm.id;
                        return el(Press, {key:"pm-" + pm.id, disabled:!on,
                            onPress:() => { haptic("SELECTION"); setSetting("aiReplyProvider", pm.id); },
                            style:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10, paddingVertical:6, borderRadius:12,
                                backgroundColor:sel ? "rgba(88,101,242,0.28)" : "rgba(255,255,255,0.06)",
                                borderWidth:1, borderColor:sel ? "#5865F2" : "rgba(255,255,255,0.1)", opacity:on ? 1 : 0.5}},
                            el(RN.View, {style:{width:7, height:7, borderRadius:4, backgroundColor:providerReadyDot(pm.id)}}),
                            el(RN.Text, {style:{color:sel ? "#ffffff" : "#dbdee1", fontSize:12, fontWeight:sel ? "700" : "600"}}, pm.short));
                    }))),
            el(Group, {key:"device-ai", title:tr("On-Device AICore & Local Servers")},
                Row ? el(Row, {key:"nano-row", label:nano && nano.status === "available" ? tr("Gemini Nano: Ready") : tr("Gemini Nano Status"),
                    subLabel:nanoLabel + (hwInfo ? "\n" + hwInfo : ""),
                    icon:rowIcon(18032, "SparklesIcon")}) : null,
                localFound.length ? el(RN.View, {key:"local-detected", style:{paddingHorizontal:12, paddingBottom:10, gap:6}},
                    el(RN.Text, {style:{color:"#23a55a", fontSize:12, fontWeight:"700"}}, tr("Detected local AI servers on this phone:")),
                    el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}}, localFound.map((srv, idx) => el(Press, {
                        key:"loc-" + idx,
                        onPress:() => {
                            setSetting("aiReplyProvider", "local");
                            setSetting("aiReplyLocalUrl", srv.baseUrl);
                            if (Array.isArray(srv.models) && srv.models[0]) setSetting("aiReplyModel", srv.models[0]);
                            else aiReplyFetchModels("local", {silent:true});
                            reviewToast(ui, tr("Switched to local {kind}", {kind:srv.kind}), bcIcon(7683, "CircleCheckIcon"));
                        },
                        style:{paddingHorizontal:10, paddingVertical:6, borderRadius:12, backgroundColor:"rgba(35,165,90,0.18)", borderWidth:1, borderColor:"#23a55a"}
                    }, el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"700"}},
                        srv.kind + " (" + srv.baseUrl.replace(/^https?:\/\//, "") + ")" + (srv.models && srv.models[0] ? " \u00b7 " + srv.models[0] : "")))))) : null),
            provider === "nano" ? null : el(Group, {key:"creds", title:provider === "local" ? tr("Local Server & Detected Models") : tr("API Key & Live Models ({prov})", {prov:provider})},
                provider === "local" ? el(RN.View, {key:"local-box", style:{paddingHorizontal:12, paddingVertical:8, gap:8}},
                    inputWithButton(ui, "ai-loc", {value:localDraft, label:tr("Local / LAN Server URL"), placeholder:"http://127.0.0.1:11434"}, t => setLocalDraft(String(t || "")), tr("Save"), () => {
                        setSetting("aiReplyLocalUrl", localDraft.trim() || "http://127.0.0.1:11434");
                        aiReplyFetchModels("local", {silent:true});
                        reviewToast(ui, tr("Local URL saved"), bcIcon(7683, "CircleCheckIcon"));
                    }),
                    el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}},
                        [["Ollama :11434", "http://127.0.0.1:11434"], ["llama.cpp :8080", "http://127.0.0.1:8080"], ["PocketPal :8081", "http://127.0.0.1:8081"], ["LM Studio :1234", "http://127.0.0.1:1234"]].map(([lbl, u]) => el(Press, {
                            key:lbl, onPress:() => { setLocalDraft(u); setSetting("aiReplyLocalUrl", u); aiReplyFetchModels("local", {silent:true}); reviewToast(ui, lbl, bcIcon(7683, "CircleCheckIcon")); },
                            style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:settings.aiReplyLocalUrl === u ? "rgba(88,101,242,0.28)" : "rgba(255,255,255,0.06)", borderWidth:1, borderColor:settings.aiReplyLocalUrl === u ? "#5865F2" : "rgba(255,255,255,0.1)"}
                        }, el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"600"}}, lbl))))) : null,
                provider === "local" ? null : (Row ? el(Row, {key:"key-status", label:hasKey ? tr("API key saved for {prov}", {prov:provider}) : tr("No API key saved for {prov}", {prov:provider}),
                    subLabel:savedProvs.length ? tr("Saved providers: {list} (never backed up)", {list:savedProvs.join(", ")}) : tr("Stored separately per provider, outside backups and logs."),
                    icon:rowIcon(10895, "ShieldIcon")}) : null),
                provider === "local" ? null : el(RN.View, {key:"key-box", style:{paddingHorizontal:12, paddingVertical:8, gap:8}},
                    ui.TextInput ? el(ui.TextInput, {value:keyDraft, onChange:t => setKeyDraft(String(t || "")), secureTextEntry:true, autoCapitalize:"none", autoCorrect:false, placeholder:hasKey ? tr("Enter new key to replace...") : tr("Paste API key...")}) :
                        el(RN.TextInput, {value:keyDraft, onChangeText:t => setKeyDraft(String(t || "")), secureTextEntry:true, autoCapitalize:"none", autoCorrect:false, placeholder:tr("Paste API key..."), style:{color:"#f2f3f5", fontSize:14}}),
                    el(RN.View, {style:{flexDirection:"row", gap:8}},
                        el(Press, {disabled:!on || !keyDraft.trim(), onPress:() => {
                            aiReplySaveKeyFor(provider, keyDraft.trim());
                            setKeyDraft("");
                            aiReplyFetchModels(provider, {silent:true});
                            reviewToast(ui, tr("API key saved"), bcIcon(7683, "CircleCheckIcon"));
                        },
                            style:{flex:1, alignItems:"center", paddingVertical:9, borderRadius:10, backgroundColor:"#5865F2", opacity:on && keyDraft.trim() ? 1 : 0.45}},
                            el(RN.Text, {style:{color:"#fff", fontWeight:"700", fontSize:13}}, tr("Save Key"))),
                        hasKey ? el(Press, {disabled:!on, onPress:() => { aiReplySaveKeyFor(provider, ""); setKeyDraft(""); reviewToast(ui, tr("API key removed"), bcIcon(5978, "TrashIcon")); },
                            style:{paddingHorizontal:14, paddingVertical:9, borderRadius:10, backgroundColor:"rgba(242,63,67,0.18)"}},
                            el(RN.Text, {style:{color:"#f23f43", fontWeight:"700", fontSize:13}}, tr("Clear"))) : null)),
                el(RN.View, {key:"model-box", style:{paddingHorizontal:12, paddingVertical:8, gap:8}},
                    el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6, alignItems:"center"}},
                        modelChoices.map(m => el(Press, {
                            key:m, onPress:() => { setModelDraft(m); setSetting("aiReplyModel", m); reviewToast(ui, m, bcIcon(7683, "CircleCheckIcon")); },
                            style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:settings.aiReplyModel === m ? "rgba(88,101,242,0.28)" : "rgba(255,255,255,0.06)", borderWidth:1, borderColor:settings.aiReplyModel === m ? "#5865F2" : "rgba(255,255,255,0.1)"}
                        }, el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"600"}}, m))),
                        el(Press, {disabled:!on || aiReplyState.fetchingModels, onPress:() => aiReplyFetchModels(provider),
                            style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:"rgba(35,165,90,0.18)", borderWidth:1, borderColor:"#23a55a"}},
                            el(RN.Text, {style:{color:"#45d483", fontSize:12, fontWeight:"700"}}, aiReplyState.fetchingModels ? tr("Detecting\u2026") : tr("Detect Models")))),
                    !modelChoices.length ? el(RN.Text, {style:{color:"#949ba4", fontSize:12}}, tr("Models auto-detect from your key or local server. Tap Detect Models or enter any Model ID below.")) : null,
                    inputWithButton(ui, "ai-mod", {value:modelDraft, label:tr("Model ID"), placeholder:fetched[0] || tr("Auto-detected or type Model ID")}, t => setModelDraft(String(t || "")), tr("Set"), () => {
                        if (modelDraft.trim()) { setSetting("aiReplyModel", modelDraft.trim()); reviewToast(ui, tr("Model updated"), bcIcon(7683, "CircleCheckIcon")); }
                    }),
                    provider === "custom" ? inputWithButton(ui, "ai-ep", {value:epDraft, label:tr("Endpoint URL"), placeholder:"https://.../v1/chat/completions"}, t => setEpDraft(String(t || "")), tr("Save"), () => {
                        setSetting("aiReplyEndpoint", epDraft.trim());
                        aiReplyFetchModels("custom", {silent:true});
                        reviewToast(ui, tr("Endpoint saved"), bcIcon(7683, "CircleCheckIcon"));
                    }) : null))
        ].filter(Boolean);
        const identityTabBody = [
            el(Group, {key:"beta-labs", title:tr("Beta Labs \u2014 Identity & Draft Context")},
                el(RN.View, {key:"beta-pill-row", style:{paddingHorizontal:12, paddingTop:8, paddingBottom:4, flexDirection:"row", alignItems:"center", gap:8}},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"800", paddingHorizontal:6, paddingVertical:2, borderRadius:5, backgroundColor:"#8045dd"}}, "BETA"),
                    el(RN.Text, {numberOfLines:1, style:{color:"#c9cdfb", fontSize:12, fontWeight:"600", flex:1}},
                        curIdentity ? curIdentity.badgeText : tr("Open any DM or channel to preview identity"))),
                switchRow(Switch, "aiReplyBetaIdentity", "Speaker & identity awareness (Beta)", "Tags ME vs other speakers, resolves @mentions & server channels, and prevents self-reply confusion.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "aiReplyIncludeDraft", "Continue unfinished draft (Beta)", "Includes text already typed in the message box so AI finishes or refines your thought as ME.", rowIcon(10051, "PencilIcon")),
                actionRow(ui, "preview-pkt", tr("Preview AI Context Packet"), tr("Inspect offline what speaker labels and messages the AI sees for your active chat."), () => openAiContextPreviewSheet(curCh, null), !on || !curCh)),
            el(Group, {key:"style-sec", title:tr("Personal Typing Style (Opt-In & Local)")},
                switchRow(Switch, "aiReplyLearnStyle", "Learn my typing style (100% local)", "Scans your own recent cached messages locally (scrubbing links, mentions & IDs) so drafts sound like you.", rowIcon(18032, "SparklesIcon")),
                settings.aiReplyLearnStyle ? el(RN.View, {key:"style-box", style:{paddingHorizontal:12, paddingBottom:10, gap:8}},
                    el(RN.Text, {style:{color:"#949ba4", fontSize:12, lineHeight:16}},
                        styleProf
                            ? tr("Learned from {n} messages \u00b7 ~{w} words avg \u00b7 {l}% lowercase \u00b7 {e}% emoji", {
                                n:styleProf.analyzedCount || 0, w:styleProf.avgWords || 5, l:styleProf.lowerRatio || 0, e:styleProf.emojiRate || 0
                            }) + (Array.isArray(styleProf.topWords) && styleProf.topWords.length ? ("\n" + tr("Frequent words: {words}", {words:styleProf.topWords.join(", ")})) : "")
                            : tr("No style profile learned yet. Open a recent chat or tap Analyze Recent Messages below.")),
                    el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:8}},
                        el(Press, {disabled:!on, onPress:() => aiReplyAnalyzeMyMessages(curCh, true),
                            style:{paddingHorizontal:12, paddingVertical:8, borderRadius:10, backgroundColor:"#5865F2", opacity:on ? 1 : 0.45}},
                            el(RN.Text, {style:{color:"#fff", fontSize:12, fontWeight:"700"}}, tr("Analyze Recent Messages"))),
                        styleProf ? el(Press, {disabled:!on, onPress:() => { setSetting("aiReplyStyleProfile", ""); notify("aiReply"); reviewToast(ui, tr("Cleared learned typing style"), bcIcon(5978, "TrashIcon")); },
                            style:{paddingHorizontal:12, paddingVertical:8, borderRadius:10, backgroundColor:"rgba(242,63,67,0.18)"}},
                            el(RN.Text, {style:{color:"#f23f43", fontSize:12, fontWeight:"700"}}, tr("Clear Style"))) : null)) : null,
                settings.aiReplyLearnStyle ? switchRow(Switch, "aiReplyStyleIncludeSamples", "Include scrubbed short example phrases", "Includes up to 3 de-identified short phrases in the style hint (never backed up or logged).", rowIcon(6796, "ChatIcon")) : null),
            mutedList.length && Row ? el(Group, {key:"muted-grp", title:tr("Muted AI Chats")},
                Row ? el(Row, {key:"manage-mutes", label:tr("Manage muted chats ({n})", {n:mutedList.length}),
                    subLabel:tr("Tap to unmute any individual chat or reset all"),
                    icon:rowIcon(9269, "BellIcon"), onPress:() => openSimpleSheet("BettercordAiMutes", tr("Muted AI Chats ({n})", {n:mutedList.length}),
                        mutedList.map(cid => ({
                            label:tr("Unmute: {name}", {name:aiReplyChannelLabel(cid)}),
                            IconComponent:bcIcon(9269, "BellIcon"),
                            onPress:() => { hideReviewSheet(ui, "BettercordAiMutes"); aiReplyToggleMuteChannel(cid); }
                        })).concat([{
                            label:tr("Unmute AI bar in all muted chats"),
                            isDestructive:true,
                            IconComponent:bcIcon(5978, "TrashIcon"),
                            onPress:() => { hideReviewSheet(ui, "BettercordAiMutes"); setSetting("aiReplyMuteChannels", ""); reviewToast(ui, tr("Unmuted AI in all chats"), bcIcon(7683, "CircleCheckIcon")); }
                        }]))}) : null) : null
        ].filter(Boolean);
        const behaviorTabBody = [
            radioGroup(ui, "scope", "Where AI Tools Appear", "aiReplyScope", on, [
                ["dms", "DMs & Group DMs only (Recommended)", "Keeps server channels clean while drafting replies in private chats."],
                ["all", "All chats & servers", "Enables AI Draft, Polish, TL;DR Summary, and Explain everywhere."]
            ]),
            el(Group, {key:"behavior", title:tr("Tone, Length & Language")},
                el(RN.View, {key:"tone", style:{padding:12, gap:8}},
                    groupTitle("tone-lbl", "Default reply tone"),
                    bettercordSegmented({key:"tone-seg", value:settings.aiReplyTone || "natural", disabled:!on, onChange:v => setSetting("aiReplyTone", v),
                        items:[["natural", tr("Natural")], ["casual", tr("Casual")], ["concise", tr("Concise")], ["funny", tr("Funny")], ["formal", tr("Formal")], ["hype", tr("Hype")], ["supportive", tr("Supportive")]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                el(RN.View, {key:"len", style:{padding:12, gap:8}},
                    groupTitle("len-lbl", "Maximum reply length"),
                    bettercordSegmented({key:"len-seg", value:settings.aiReplyMaxTokens || 240, disabled:!on, onChange:v => setSetting("aiReplyMaxTokens", v),
                        items:[[120, tr("Short")], [240, tr("Medium")], [400, tr("Long")]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                el(RN.View, {key:"lang", style:{padding:12, gap:8}},
                    groupTitle("lang-lbl", "Reply language"),
                    bettercordSegmented({key:"lang-seg", value:settings.aiReplyLang || "match", disabled:!on, onChange:v => setSetting("aiReplyLang", v),
                        items:[["match", tr("Match chat")], ["app", tr("App")], ["en", "EN"], ["es", "ES"], ["pt", "PT"], ["fr", "FR"], ["de", "DE"], ["ja", "JA"]].map(([v, lbl]) => ({value:v, label:lbl}))}))),
            el(Group, {key:"adv-tuning", title:tr("Creativity, Context & Prompt")},
                el(RN.View, {key:"temp", style:{padding:12, gap:8}},
                    groupTitle("temp-lbl", "Creativity level"),
                    bettercordSegmented({key:"temp-seg", value:settings.aiReplyTemp || "balanced", disabled:!on, onChange:v => setSetting("aiReplyTemp", v),
                        items:[["precise", tr("Precise")], ["balanced", tr("Balanced")], ["creative", tr("Creative")]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                el(RN.View, {key:"ctx", style:{padding:12, gap:8}},
                    groupTitle("ctx-lbl", "Recent messages sent as context"),
                    bettercordSegmented({key:"ctx-seg", value:settings.aiReplyContextCount || 8, disabled:!on, onChange:v => setSetting("aiReplyContextCount", v),
                        items:[4, 8, 12, 16].map(n => ({value:n, label:String(n)}))})),
                switchRow(Switch, "aiReplyAutoFallback", "Auto-fallback if Nano is unavailable", "Uses your configured Local AI or Cloud BYOK key cleanly when Gemini Nano isn't ready.", rowIcon(13157, "ArrowsUpDownIcon")),
                switchRow(Switch, "aiReplySmartSearch", "Ask AI natural-language settings search", "Adds an Ask AI button inside Bettercord's Features search bar (like Morphe YouTube).", rowIcon(7422, "MagnifyingGlassIcon")),
                switchRow(Switch, "aiReplyPrefix", "Prepend [AI] tag to drafts", "Clearly labels generated drafts so you know before sending (removable in editor).", rowIcon(18032, "SparklesIcon")),
                el(RN.View, {key:"sys-box", style:{paddingHorizontal:12, paddingVertical:8}},
                    inputWithButton(ui, "ai-sys", {value:promptDraft, label:tr("Custom tone & instructions"), placeholder:"Reply concisely..."}, t => setPromptDraft(String(t || "")), tr("Save"), () => {
                        setSetting("aiReplySystemPrompt", promptDraft); reviewToast(ui, tr("Prompt updated"), bcIcon(7683, "CircleCheckIcon"));
                    }))),
            resetFeatureRow(ui, "aiReply")
        ].filter(Boolean);
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(18032, "SparklesIcon"), "aiReply"),
            statusCard("safe", "Beta Feature · Draft-Only Mode: AI Companion is in active beta and NEVER auto-sends messages. Drafts fill your text box so you always review and tap Send manually.", {title:tr("AI Companion (Beta) — Draft-Only Mode"), IconComponent:bcIcon(10895, "ShieldIcon"), accent:true}),
            chMuted ? el(Group, {key:"unmute-cur"}, el(RN.View, {style:{padding:12, flexDirection:"row", alignItems:"center", justifyContent:"space-between", gap:8}},
                el(RN.Text, {style:{color:"#f2a93b", fontSize:12, fontWeight:"700", flex:1}}, tr("AI quick bar is currently hidden in this chat.")),
                el(Press, {onPress:() => aiReplyToggleMuteChannel(curCh), style:{paddingHorizontal:10, paddingVertical:6, borderRadius:8, backgroundColor:"rgba(242,169,59,0.2)"}},
                    el(RN.Text, {style:{color:"#f2a93b", fontSize:12, fontWeight:"700"}}, tr("Show Here"))))) : null,
            el(Group, {key:"quick-bar"},
                el(RN.View, {key:"nano-actions", style:{flexDirection:"row", flexWrap:"wrap", gap:8, padding:12}},
                    el(Press, {onPress:() => aiReplyProbeDevice(true), disabled:aiReplyState.probing,
                        style:{paddingHorizontal:12, paddingVertical:8, borderRadius:10, backgroundColor:"rgba(255,255,255,0.07)", borderWidth:1, borderColor:nanoAccent}},
                        el(RN.Text, {style:{color:"#f2f3f5", fontSize:12, fontWeight:"700"}}, aiReplyState.probing ? tr("Scanning\u2026") : tr("Scan Device AI"))),
                    nano && (nano.status === "downloadable" || nano.status === "downloading") ? el(Press, {
                        onPress:aiReplyTriggerNanoDownload, disabled:aiReplyState.downloading,
                        style:{paddingHorizontal:12, paddingVertical:8, borderRadius:10, backgroundColor:"#5865F2"}},
                        el(RN.Text, {style:{color:"#fff", fontSize:12, fontWeight:"700"}}, aiReplyState.downloading ? tr("Starting\u2026") : tr("Download Gemini Nano"))) : null,
                    el(Press, {onPress:() => aiReplyState.busy ? aiReplyCancel() : aiReplyTestConnection(), disabled:!on,
                        style:{paddingHorizontal:12, paddingVertical:8, borderRadius:10, backgroundColor:aiReplyState.busy ? "#f23f43" : (on ? "#23a55a" : "rgba(255,255,255,0.05)"), opacity:on ? 1 : 0.45}},
                        el(RN.Text, {style:{color:"#fff", fontSize:12, fontWeight:"700"}}, aiReplyState.busy ? tr("Cancel AI") : (aiReplyState.pingMs ? tr("Test Live Reply ({ms} ms)", {ms:aiReplyState.pingMs}) : tr("Test Live Reply")))),
                    el(Press, {onPress:() => openAiPromptSheet(curCh), disabled:!on || aiReplyState.busy,
                        style:{paddingHorizontal:12, paddingVertical:8, borderRadius:10, backgroundColor:"rgba(88,101,242,0.25)", borderWidth:1, borderColor:"#5865F2", opacity:on ? 1 : 0.45}},
                        el(RN.Text, {style:{color:"#c9cdfb", fontSize:12, fontWeight:"700"}}, tr("Ask AI Anything")))),
                (aiReplyState.lastError || aiReplyState.lastResult) ? el(RN.View, {key:"ai-diag-res", style:{paddingHorizontal:12, paddingBottom:10, gap:4}},
                    aiReplyState.lastResult ? el(RN.Text, {numberOfLines:2, style:{color:"#45d483", fontSize:12, fontWeight:"600"}}, tr("Last AI reply: {msg}", {msg:aiReplyState.lastResult})) : null,
                    aiReplyState.lastError ? el(Press, {onPress:() => {
                        try { const clip = ui.clipboard || (RN && RN.Clipboard); if (clip && typeof clip.setString === "function") clip.setString(aiReplyState.lastError); } catch (_) { void _; }
                        reviewToast(ui, tr("Copied error details"), bcIcon(5971, "CopyIcon"));
                    }}, el(RN.Text, {numberOfLines:3, style:{color:"#f23f43", fontSize:12, fontWeight:"600"}}, tr("Last error (tap to copy): {msg}", {msg:aiReplyState.lastError}))) : null) : null),
            el(RN.View, {key:"ai-tab-wrap", style:{paddingHorizontal:12, paddingBottom:6}},
                bettercordSegmented({key:"ai-tab-seg", value:aiTab, onChange:setAiTab,
                    items:[{value:"engine", label:tr("Engine & Models")}, {value:"identity", label:tr("Identity & Style")}, {value:"behavior", label:tr("Behavior")}]})),
            ...(aiTab === "engine" ? engineTabBody : aiTab === "identity" ? identityTabBody : behaviorTabBody),
            footnote("note", "Beta: Tap AI Draft, 3 Ideas, or Proofread above your composer, hold any message for Draft / Summarize / Explain, or use Ask AI in Settings search.")
        ].filter(Boolean));
    }
    function ForceNotifySettings() {
        useSettings("forceMobileNotifications");
        useLanguage();
        React.useEffect(() => { forceNotifyReadDevices(); }, []);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("forceMobileNotifications"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const devs = forceNotifyState.devices;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9269, "BellIcon"), "forceMobileNotifications"),
            statusCard("privacy", "Strictly Private & Local: Device info is read locally from Discord inside your phone. Nothing is ever sent externally, device IDs are redacted from logs, and device toggles are excluded from backups.", {title:tr("Privacy & Local Only"), IconComponent:bcIcon(10895, "ShieldIcon")}),
            el(Group, {key:"rules", title:tr("Alert Triggers (while connected)")},
                switchRow(Switch, "forceNotifyThisDevice", "Alerts on this phone", "Master switch allowing forced local alerts on this device.", rowIcon(7341, "MobilePhoneIcon")),
                switchRow(Switch, "forceNotifyMessages", "Force message notifications", "Fires native Android alerts according to your filter scope below.", rowIcon(6796, "ChatIcon")),
                switchRow(Switch, "forceNotifyCalls", "Force call notifications", "Fires high-priority local alerts for incoming DM or group calls.", rowIcon(6826, "VoiceNormalIcon")),
                switchRow(Switch, "forceNotifyForeground", "Alert while app is open", "Also fires local notifications while Discord is actively open on screen.", rowIcon(9269, "BellIcon")),
                switchRow(Switch, "forceNotifyShortIdle", "Faster desktop push handoff (60s)", "Sets Discord desktop AFK push timeout to 60s so mobile alerts take over faster.", rowIcon(5980, "ClockIcon"))),
            statusCard("fn-summary", tr("Cooldown: 3s per channel (direct @mentions & replies bypass immediately) · Calls show caller or DM name."), {title:tr("Smart Alert Pacing"), IconComponent:bcIcon(9269, "BellIcon")}),
            radioGroup(ui, "fn-scope", "Message scope", "forceNotifyScope", on && settings.forceNotifyMessages, [
                ["dms_mentions", "DMs & @mentions only (Recommended)", "Notifies for DMs, Group DMs, and direct @mentions/replies without muted-server spam."],
                ["all_unmuted", "All unmuted servers & DMs", "Fires alerts for every unmuted channel across your servers and DMs (skips muted/blocked)."]
            ]),
            el(Group, {key:"devs", title:tr("Signed-in Devices ({n})", {n:devs.length})},
                actionRow(ui, "scan-devs", forceNotifyState.loading ? tr("Scanning devices\u2026") : tr("Refresh signed-in devices"),
                    tr("Loads your account's active device sessions privately from Discord."), forceNotifyScanDevices, !on || forceNotifyState.loading),
                el(RN.View, {key:"dev-batch", style:{flexDirection:"row", gap:8, paddingHorizontal:12, paddingBottom:8}},
                    el(RN.Pressable || RN.TouchableOpacity || RN.View, {disabled:!on, onPress:() => {
                        setSetting("forceNotifyThisDevice", true);
                        setSetting("forceNotifyDisabledDevices", "");
                        notify("forceMobileNotifications");
                        reviewToast(ui, tr("Enabled forced alerts for all devices"), bcIcon(7683, "CircleCheckIcon"));
                    }, style:{flex:1, alignItems:"center", paddingVertical:8, borderRadius:10, backgroundColor:"rgba(35,165,90,0.18)", opacity:on ? 1 : 0.45}},
                        el(RN.Text, {style:{color:"#45d483", fontSize:12, fontWeight:"700"}}, tr("Enable all devices"))),
                    el(RN.Pressable || RN.TouchableOpacity || RN.View, {disabled:!on, onPress:() => {
                        setSetting("forceNotifyThisDevice", true);
                        const others = devs.filter(d => d && !d.isCurrent && d.idKey).map(d => d.idKey);
                        setSetting("forceNotifyDisabledDevices", others.slice(0, 64).join(","));
                        notify("forceMobileNotifications");
                        reviewToast(ui, tr("Only this device enabled"), bcIcon(7683, "CircleCheckIcon"));
                    }, style:{flex:1, alignItems:"center", paddingVertical:8, borderRadius:10, backgroundColor:"rgba(88,101,242,0.2)", opacity:on ? 1 : 0.45}},
                        el(RN.Text, {style:{color:"#c9cdfb", fontSize:12, fontWeight:"700"}}, tr("Only this device")))),
                devs.map((d, idx) => Switch ? el(Switch, {key:d.idKey + ":" + idx,
                    label:d.isCurrent ? d.label + " \u00b7 " + tr("This device") : d.label,
                    subLabel:d.isCurrent ? tr("Controlled locally on this Android device") : tr("Allow forced notifications alongside this session"),
                    value:forceNotifyDeviceAllowed(d.idKey), disabled:!on,
                    onValueChange:v => { forceNotifySetDeviceAllowed(d.idKey, v); notify("forceMobileNotifications"); }}) : null)),
            el(Group, {key:"test", title:tr("Diagnostics")},
                actionRow(ui, "test-notif", tr("Send test notification"), tr("Checks Android notification permission and fires a local test alert."), () => {
                    diagCall("notify:status").then(raw => safeJsonParse(raw, {})).then(st => {
                        if (st && st.postNotifications === false) {
                            showProblem("Notifications blocked", tr("Enable notifications for Discord in Android Settings to hear alerts."));
                            return;
                        }
                        return diagCall("notify:post", JSON.stringify({kind:"message", title:"Bettercord", subText:tr("Force Notifications Test"), body:tr("Local Android alerts are working cleanly."), tag:"bc-fn-test"}))
                            .then(() => reviewToast(ui, tr("Test notification sent"), bcIcon(7683, "CircleCheckIcon")));
                    }).catch(() => showProblem("Notification error", tr("Could not trigger test notification.")));
                }, !on)),
            (features.quietHours && enabled("quietHours") && quietHoursActive()) ? statusCard("warn", tr("Quiet Hours are active right now and muting incoming alerts."), {title:tr("Quiet Hours Active"), IconComponent:bcIcon(5980, "ClockIcon")}) : null,
            footnote("note", "Uses Discord's active Gateway socket without a persistent battery-draining background service. If Android suspends Discord after long screen-off periods, disable battery optimization for Discord.")
        ].filter(Boolean));
    }
