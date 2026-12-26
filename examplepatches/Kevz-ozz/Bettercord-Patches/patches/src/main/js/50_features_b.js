    // 69. Copy Code Blocks (copyCodeBlocks): #10107 message hold menu extracting ```lang\n...\n``` blocks.
    function extractCodeBlocks(content) {
        if (typeof content !== "string" || content.indexOf("```") < 0) return [];
        const blocks = [], re = /```([A-Za-z0-9_+-]*)\n?([\s\S]*?)```/g;
        let m;
        while ((m = re.exec(content)) !== null) {
            const body = (m[2] || "").replace(/\n$/, "");
            if (body.trim()) blocks.push({lang:(m[1] || "text").trim() || "text", code:body});
            if (blocks.length >= 10) break;
        }
        return blocks;
    }
    function copyCodeBlocksSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("copyCodeBlocks") || !React || !tree || !message) return tree;
        const blocks = extractCodeBlocks(message.content);
        if (!blocks.length) return tree;
        const label = blocks.length === 1 ? tr("Copy code block ({lang})", {lang:blocks[0].lang}) : tr("Copy code block ({n})", {n:blocks.length});
        return sheetAddRow(tree, props, "bettercord-copy-code", label, bcIcon(10984, "FileIcon"), () => {
            patchHit("copyCodeBlocks");
            if (blocks.length === 1) {
                saveMediaCopyUrl("Code block copied", blocks[0].code);
                return;
            }
            const opts = blocks.map((b, idx) => ({
                label:(idx + 1) + ". " + b.lang + " \u2014 " + b.code.split("\n")[0].slice(0, 32),
                IconComponent:bcIcon(5971, "CopyIcon"),
                onPress:() => saveMediaCopyUrl("Code block copied", b.code)
            }));
            openSimpleSheet("BettercordCodeBlocks", tr("Select code block"), opts);
        });
    }

    // 70. Preview Discord Message Links (messageLinkPreview): #10107 + #6042 MessageStore + #1297 HTTP.get + #1114 transitionTo.
    const MSG_LINK_RE = /https?:\/\/(?:(?:ptb|canary)\.)?discord(?:app)?\.com\/channels\/(\d{15,21}|@me)\/(\d{15,21})\/(\d{15,21})/i;
    function messageLinkPreviewSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("messageLinkPreview") || !React || !tree || !message || typeof message.content !== "string") return tree;
        const match = message.content.match(MSG_LINK_RE);
        if (!match) return tree;
        const [, gid, cid, mid] = match;
        return sheetAddRow(tree, props, "bettercord-msg-link", tr("Preview linked message"), bcIcon(5967, "LinkIcon"), () => {
            patchHit("messageLinkPreview");
            const ui = reviewUI();
            const show = linked => {
                const author = (linked.author && (linked.author.globalName || linked.author.username)) || tr("Unknown");
                const txt = (linked.content || "").trim() || (Array.isArray(linked.attachments) && linked.attachments.length ? pl(linked.attachments.length, "{n} attachment", "{n} attachments") : tr("(no text)"));
                const opts = [
                    {label:author + ": " + txt.slice(0, 120), IconComponent:bcIcon(6796, "ChatIcon"), onPress:() => saveMediaCopyUrl("Linked message copied", txt)},
                    {label:tr("Jump to linked message"), IconComponent:bcIcon(10714, "ArrowSmallRightIcon"), onPress:() => {
                        const go = inspectedExport(1099, "transitionTo");
                        if (typeof go === "function") go("/channels/" + gid + "/" + cid + "/" + mid);
                    }},
                    {label:tr("Copy message text"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => saveMediaCopyUrl("Linked message copied", txt)}
                ];
                openSimpleSheet("BettercordLinkedMsg", tr("Linked Message"), opts);
            };
            try {
                const ms = msgStore || inspectedExport(6168, "default");
                const cached = ms && typeof ms.getMessage === "function" ? ms.getMessage(cid, mid) : null;
                if (cached) { show(cached); return; }
                httpCall("get", {url:"/channels/" + cid + "/messages?around=" + mid + "&limit=1"}).then(res => {
                    const arr = res && res.body;
                    const found = Array.isArray(arr) ? arr.find(m => m && m.id === mid) || arr[0] : null;
                    if (found) show(found);
                    else reviewToast(ui, "Could not load linked message", bcIcon(8104, "WarningIcon"));
                }, () => reviewToast(ui, "No access or message deleted", bcIcon(8104, "WarningIcon")));
            } catch (e) { dlog("W", "messageLinkPreview", e); }
        });
    }

    // 71. Pinned Favorite Channels (favoriteChannels): #10724 channel hold menu + #4855 + #4877 + #1114 transitionTo.
    function favoriteChannelsParse() {
        return (settings.favoriteChannelsList || "").split(",").map(s => s.trim()).filter(s => /^\d{15,21}$/.test(s)).slice(0, 50);
    }
    function favoriteChannelsToggle(channelId) {
        const cid = String(channelId || "");
        if (!/^\d{15,21}$/.test(cid)) return;
        const cur = favoriteChannelsParse();
        const has = cur.indexOf(cid) >= 0;
        const next = has ? cur.filter(x => x !== cid) : [cid].concat(cur).slice(0, 50);
        setSetting("favoriteChannelsList", next.join(","));
        patchHit("favoriteChannels");
        haptic("IMPACT_LIGHT");
        reviewToast(reviewUI(), has ? "Removed from Favorite Channels" : "Pinned to Favorite Channels", bcIcon(9891, "StarIcon"));
    }
    const favoriteChannelsChannelSheet = sheetInnerHook((tree, props) => {
        if (!enabled("favoriteChannels") || !React || !tree) return tree;
        const ch = (props && (props.channel || props.thread)) || null;
        const cid = ch && ch.id ? String(ch.id) : (props && props.channelId ? String(props.channelId) : "");
        if (!cid) return tree;
        const pinned = favoriteChannelsParse().indexOf(cid) >= 0;
        return sheetAddRow(tree, props, "bettercord-fav-ch", tr(pinned ? "Unpin from favorites" : "Pin to favorites"),
            bcIcon(9891, "StarIcon"), () => favoriteChannelsToggle(cid), "ChannelLongPress-" + cid);
    });
    function FavoriteChannelsSettings() {
        useSettings("favoriteChannels");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("favoriteChannels"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const ids = favoriteChannelsParse();
        const cs = channelStore || inspectedExport(5093, "default"), gs = inspectedExport(5115, "default");
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9891, "StarIcon"), "favoriteChannels"),
            el(Group, {key:"pick"},
                Row ? el(Row, {key:"fc-add", label:tr("Pin a DM or channel..."), subLabel:tr("Pick any server channel or recent DM straight from Settings"),
                    icon:rowIcon(9891, "StarIcon"), arrow:true, onPress:() => openBettercordChannelPicker(tr("Pin a channel or DM"), cid => {
                        if (favoriteChannelsParse().indexOf(cid) < 0) favoriteChannelsToggle(cid);
                    }, ids)}) : null),
            el(Group, {key:"list", title:tr("Pinned channels ({n})", {n:ids.length})},
                Row && ids.length ? ids.map(cid => {
                    const ch = cs && typeof cs.getChannel === "function" ? cs.getChannel(cid) : null;
                    const g = ch && ch.guild_id && gs && typeof gs.getGuild === "function" ? gs.getGuild(ch.guild_id) : null;
                    const info = ch && ch.type === 1 && Array.isArray(ch.recipients) && ch.recipients[0] ? resolveBettercordUser(String(ch.recipients[0])) : null;
                    const name = ch && ch.name ? "#" + ch.name : (info ? info.title : "Channel " + cid.slice(-4));
                    const sub = (g && g.name) || (info && info.handle) || tr("Direct Message");
                    return el(Row, {key:"fc:" + cid, label:name, subLabel:sub, icon:rowIcon(9891, "StarIcon"),
                        onPress:() => { const go = inspectedExport(1099, "transitionTo"); if (typeof go === "function") go("/channels/" + (ch && ch.guild_id ? ch.guild_id : "@me") + "/" + cid); },
                        trailing:el(Press, {onPress:() => favoriteChannelsToggle(cid), style:{padding:6}}, el(bcIcon(5978, "TrashIcon"), {size:"sm"}))});
                }) : (Row ? el(Row, {key:"empty", label:tr("No favorite channels yet"), subLabel:tr("Tap Pin a DM or channel above, or hold any channel to pin it.")}) : null)),
            footnote("note", "Tap any pinned channel to jump straight to it, or tap the trash icon to unpin.")
        ].filter(Boolean));
    }

    // 72. Browse & Save Server Emojis & Stickers (serverEmojiBrowser): scrollable searchable sheet for all emojis & stickers.
    const SERVER_EMOJI_SHEET = "BettercordServerEmojiBrowser";
    function ServerEmojiBrowserSheet(props) {
        useLanguage();
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const [query, setQuery] = React.useState("");
        const close = () => hideReviewSheet(ui, SERVER_EMOJI_SHEET);
        const guild = props.guild || {};
        const emojis = Array.isArray(props.emojis) ? props.emojis : [];
        const stickers = Array.isArray(props.stickers) ? props.stickers : [];
        const q = query.trim().toLowerCase();
        const copyUrl = url => {
            const clip = ui.clipboard || RN.Clipboard;
            try { if (clip && clip.setString) clip.setString(url); } catch (_) { void _; }
            haptic("IMPACT_LIGHT");
            reviewToast(ui, "URL copied", bcIcon(7683, "CircleCheckIcon"));
        };
        const pickAction = (title, url, okMsg) => () => {
            openSimpleSheet("BettercordEmojiAction", title, [
                {label:tr("Save to device"), IconComponent:bcIcon(5973, "DownloadIcon"), onPress:() => saveMediaDownload(okMsg, url, "serverEmojiBrowser")},
                {label:tr("Copy URL"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => copyUrl(url)}
            ]);
        };
        const emojiRows = emojis.filter(e => e && e.id && (!q || String(e.name || "").toLowerCase().includes(q))).map(e => {
            const ext = e.animated ? "gif" : "png";
            const url = "https://cdn.discordapp.com/emojis/" + e.id + "." + ext + "?size=256";
            const label = ":" + (e.name || e.id) + ":" + (e.animated ? " (GIF)" : "");
            return Row ? el(Row, {key:"em:" + e.id, label, subLabel:tr("Tap to save or copy URL"), icon:rowIcon(15177, "ChatSmileIcon"), onPress:pickAction(label, url, "Emoji saved")}) : null;
        }).filter(Boolean);
        const stickerRows = stickers.filter(st => st && st.id && (!q || String(st.name || "").toLowerCase().includes(q))).map(st => {
            const ext = st.format_type === 4 ? "gif" : "png";
            const url = "https://media.discordapp.net/stickers/" + st.id + "." + ext + "?size=320";
            const label = st.name || st.id;
            return Row ? el(Row, {key:"st:" + st.id, label, subLabel:tr("Tap to save or copy URL"), icon:rowIcon(10965, "StickerIcon"), onPress:pickAction(label, url, "Sticker saved")}) : null;
        }).filter(Boolean);
        const searchField = ui.TextInput
            ? el(ui.TextInput, {value:query, onChange:v => setQuery(String(v || "")), placeholder:tr("Search emojis & stickers"), autoCorrect:false, autoCapitalize:"none"})
            : el(RN.TextInput, {value:query, onChangeText:setQuery, placeholder:tr("Search emojis & stickers"), autoCorrect:false, autoCapitalize:"none", style:{fontSize:15, padding:10, color:"#f2f3f5"}});
        const header = ui.Header ? el(ui.Header, {title:(guild.name || tr("Server")) + " (" + emojis.length + " / " + stickers.length + ")", trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        return serverEditScroll(ui, header, el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:14}},
            el(Group, {key:"search"}, el(RN.View, {key:"inp", style:{paddingHorizontal:12, paddingVertical:8}}, searchField)),
            emojiRows.length ? el(Group, {key:"emojis", title:tr("Emojis ({n})", {n:emojiRows.length})}, emojiRows) : null,
            stickerRows.length ? el(Group, {key:"stickers", title:tr("Stickers ({n})", {n:stickerRows.length})}, stickerRows) : null,
            !emojiRows.length && !stickerRows.length ? statusCard("empty", "No matching emojis or stickers found.", {IconComponent:bcIcon(15177, "ChatSmileIcon")}) : null));
    }
    function serverEmojiBrowserMenu(orig, self, args) {
        const items = orig.apply(self, args);
        if (!enabled("serverEmojiBrowser") || !Array.isArray(items)) return items;
        const guild = resolveGuildArg(args[0]);
        if (!guild || !guild.id) return items;
        return items.concat([{
            label:tr("Browse emojis & stickers"),
            IconComponent:bcIcon(15177, "ChatSmileIcon"),
            action:() => {
                patchHit("serverEmojiBrowser");
                const ui = reviewUI();
                try {
                    const es = inspectedExport(6119, "default");
                    const ss = inspectedExport(6160, "default");
                    const emojis = es && typeof es.getGuildEmojis === "function" ? (es.getGuildEmojis(guild.id) || []) : [];
                    const stickers = ss && typeof ss.getStickersByGuildId === "function" ? (ss.getStickersByGuildId(guild.id) || []) : [];
                    if (!emojis.length && !stickers.length) { reviewToast(ui, "No custom emojis or stickers found in this server", bcIcon(8104, "WarningIcon")); return; }
                    if (typeof ui.showSheet === "function") {
                        ui.showSheet({key:SERVER_EMOJI_SHEET, content:el(ServerEmojiBrowserSheet, {guild, emojis, stickers}), stackingBehavior:"stack"});
                    }
                } catch (e) { dlog("W", "serverEmojiBrowser", e); }
            }
        }]);
    }

    // 73. Discord Achievements v2 (achievements): per-account milestones, tiers, streaks, categories, and offline friend compare.
    const ACHIEVEMENT_CATEGORIES = [
        ["chat", "Chat & Social", 6796, "ChatIcon"],
        ["voice", "Voice & Calls", 13561, "HeadphonesIcon"],
        ["customize", "Customize & Themes", 18032, "SparklesIcon"],
        ["privacy", "Privacy & Safety", 10895, "ShieldIcon"],
        ["explorer", "Explorer & Power", 17764, "WrenchIcon"],
        ["quests_badges", "Quests & Badges", 9451, "TrophyIcon"]
    ];
    const ACHIEVEMENTS_LIST = [
        // Chat & Social
        {id:"first_msg", cat:"chat", tier:"bronze", title:"First Words", desc:"Send your first message with Achievements enabled.", stat:"messages", target:1},
        {id:"chatterbox", cat:"chat", tier:"silver", title:"Chatterbox", desc:"Send 100 messages across servers or DMs.", stat:"messages", target:100},
        {id:"dedicated", cat:"chat", tier:"gold", title:"Dedicated", desc:"Send 500 messages across servers or DMs.", stat:"messages", target:500},
        {id:"storyteller", cat:"chat", tier:"gold", title:"Storyteller", desc:"Send 1,000 messages across servers or DMs.", stat:"messages", target:1000},
        {id:"marathon_chatter", cat:"chat", tier:"platinum", title:"Marathon Chatter", desc:"Send 10,000 messages across servers or DMs.", stat:"messages", target:10000},
        {id:"first_react", cat:"chat", tier:"bronze", title:"Expressive", desc:"Add your first reaction to a message.", stat:"reactions", target:1},
        {id:"super_reactor", cat:"chat", tier:"silver", title:"Reaction Enthusiast", desc:"Add 50 reactions to messages.", stat:"reactions", target:50},
        {id:"reaction_legend", cat:"chat", tier:"gold", title:"Reaction Legend", desc:"Add 250 reactions to messages.", stat:"reactions", target:250},
        {id:"reaction_god", cat:"chat", tier:"platinum", title:"Reaction Deity", desc:"Add 1,000 reactions to messages.", stat:"reactions", target:1000},
        {id:"editor", cat:"chat", tier:"silver", title:"Second Thoughts", desc:"Edit 10 of your own messages.", stat:"edits", target:10},
        {id:"wordsmith", cat:"chat", tier:"gold", title:"Wordsmith", desc:"Edit 100 of your own messages.", stat:"edits", target:100},
        {id:"cleaner", cat:"chat", tier:"silver", title:"Clean Slate", desc:"Delete 10 of your own messages.", stat:"deletes", target:10},
        {id:"daily_3", cat:"chat", tier:"bronze", title:"3-Day Streak", desc:"Chat on Discord 3 days in a row.", special:"streak", target:3},
        {id:"daily_7", cat:"chat", tier:"silver", title:"Weekly Regular", desc:"Chat on Discord 7 days in a row.", special:"streak", target:7},
        {id:"daily_30", cat:"chat", tier:"platinum", title:"Monthly Legend", desc:"Chat on Discord 30 days in a row.", special:"streak", target:30},
        {id:"night_owl", cat:"chat", tier:"silver", secret:true, title:"Night Owl", desc:"Send a message between midnight and 4 AM.", special:"nightOwl", target:1},
        {id:"early_bird", cat:"chat", tier:"silver", secret:true, title:"Early Bird", desc:"Send a message between 5 AM and 8 AM.", special:"earlyBird", target:1},
        {id:"century_day", cat:"chat", tier:"gold", secret:true, title:"Busy Day", desc:"Send 100 messages in a single day.", special:"today", target:100},
        // Voice & Calls
        {id:"voice_hopper", cat:"voice", tier:"bronze", title:"Voice Hopper", desc:"Join a voice channel.", stat:"voiceJoins", target:1},
        {id:"call_veteran", cat:"voice", tier:"silver", title:"Call Veteran", desc:"Join voice channels 25 times.", stat:"voiceJoins", target:25},
        {id:"voice_addict", cat:"voice", tier:"gold", title:"Voice Regular", desc:"Join voice channels 100 times.", stat:"voiceJoins", target:100},
        {id:"voice_commander", cat:"voice", tier:"bronze", title:"Voice Commander", desc:"Enable Voice volume boost or Voice options.", special:"voiceTools", target:1},
        {id:"call_zen", cat:"voice", tier:"silver", title:"Call Zen", desc:"Enable Keep screen awake or Voice sleep timer.", special:"voiceComfort", target:1},
        // Customize & Themes
        {id:"theme_stylist", cat:"customize", tier:"bronze", title:"Theme Stylist", desc:"Enable Pitch-black AMOLED, Custom themes, or Material You.", special:"themeOn", target:1},
        {id:"amoled_purist", cat:"customize", tier:"silver", title:"AMOLED Purist", desc:"Enable Pitch-black AMOLED preset.", special:"amoledOn", target:1},
        {id:"icon_curator", cat:"customize", tier:"silver", title:"Icon & Font Curator", desc:"Enable Icon packs, System font, or System emoji.", special:"visualPackOn", target:1},
        {id:"snappy_ui", cat:"customize", tier:"bronze", title:"Snappy UI", desc:"Enable Animation speed & smoothness.", special:"smoothOn", target:1},
        {id:"clean_chat", cat:"customize", tier:"bronze", title:"Declutterer", desc:"Enable Hide Nitro upsells or Clean chat input buttons.", special:"cleanOn", target:1},
        // Privacy & Safety
        {id:"link_cleaner", cat:"privacy", tier:"silver", title:"Privacy Purist", desc:"Clean 10 tracking links with Clean tracking links.", special:"cleanLinks10", target:10},
        {id:"link_guardian", cat:"privacy", tier:"gold", title:"Tracking Bane", desc:"Clean 100 tracking links with Clean tracking links.", special:"cleanLinks100", target:100},
        {id:"stealth_mode", cat:"privacy", tier:"silver", title:"Ghost Mode", desc:"Enable Don't send typing, Quiet replies, or Lurker mode.", special:"stealthOn", target:1},
        {id:"word_guard", cat:"privacy", tier:"bronze", title:"Peacekeeper", desc:"Enable Spoiler & spam word filter.", special:"wordFilterOn", target:1},
        {id:"no_delete_guard", cat:"privacy", tier:"bronze", title:"Archivist", desc:"Enable Keep deleted messages.", special:"noDeleteOn", target:1},
        // Explorer & Power
        {id:"customizer", cat:"explorer", tier:"bronze", title:"Customizer", desc:"Enable 5 or more Bettercord patches at once.", special:"patches", target:5},
        {id:"power_user", cat:"explorer", tier:"silver", title:"Power User", desc:"Enable 15 or more Bettercord patches at once.", special:"patches", target:15},
        {id:"patch_master", cat:"explorer", tier:"gold", title:"Patch Master", desc:"Enable 30 or more Bettercord patches at once.", special:"patches", target:30},
        {id:"bookmark_collector", cat:"explorer", tier:"bronze", title:"Bookmark Collector", desc:"Save at least one message with Local message bookmarks.", special:"bookmarks1", target:1},
        {id:"macro_wizard", cat:"explorer", tier:"silver", title:"Quick Communicator", desc:"Enable Quick replies or Text macros.", special:"macrosOn", target:1},
        {id:"turbo_tuner", cat:"explorer", tier:"silver", title:"Performance Tuner", desc:"Enable Performance & Speed Booster.", special:"perfOn", target:1},
        // Quests & Badges
        {id:"quest_hunter", cat:"quests_badges", tier:"bronze", title:"Quest Hunter", desc:"Enable Complete Quests automatically.", special:"questsOn", target:1},
        {id:"badge_collector", cat:"quests_badges", tier:"bronze", title:"Badge Collector", desc:"Enable Complete badges automatically.", special:"badgesOn", target:1},
        {id:"completionist", cat:"quests_badges", tier:"gold", title:"Trophy Hunter", desc:"Unlock 10 other Discord Achievements.", special:"unlocks", target:10},
        {id:"grand_champion", cat:"quests_badges", tier:"platinum", secret:true, title:"Grand Champion", desc:"Unlock 25 other Discord Achievements.", special:"unlocks", target:25}
    ];
    const ACH_TIER_LABELS = {bronze:"Bronze", silver:"Silver", gold:"Gold", platinum:"Platinum"};
    const achievementsState = {subscribed:false, filter:"all", openCats:new Set(["chat"]), lastVoiceChannel:"", saveTimer:null,
        seenEdited:new Map(), seenCreated:new Set(), ownMsgIds:new Set(), accounts:{}, legacy:null, compareInput:"", compareData:null, compareErr:""};
    function achievementsNewBucket() {
        return {unlocked:{}, stats:{messages:0, reactions:0, voiceJoins:0, edits:0, deletes:0}, streak:0, bestStreak:0, lastDay:"", todayDate:"", todayCount:0};
    }
    function achievementsBucket() {
        const key = currentId() || "default";
        if (!achievementsState.accounts[key]) {
            const b = achievementsNewBucket();
            if (achievementsState.legacy && key !== "default") {
                Object.assign(b.unlocked, achievementsState.legacy.unlocked || {});
                Object.assign(b.stats, achievementsState.legacy.stats || {});
                achievementsState.legacy = null;
            } else if (achievementsState.accounts.default && key !== "default" && Object.keys(achievementsState.accounts.default.unlocked).length) {
                Object.assign(b.unlocked, achievementsState.accounts.default.unlocked);
                Object.assign(b.stats, achievementsState.accounts.default.stats);
                delete achievementsState.accounts.default;
            }
            achievementsState.accounts[key] = b;
        }
        return achievementsState.accounts[key];
    }
    function achievementsDayKey(d) {
        const dt = d || new Date();
        const m = dt.getMonth() + 1, day = dt.getDate();
        return dt.getFullYear() + "-" + (m < 10 ? "0" : "") + m + "-" + (day < 10 ? "0" : "") + day;
    }
    function achievementsBumpDay(b) {
        const today = achievementsDayKey(new Date());
        if (b.todayDate !== today) {
            if (b.lastDay) {
                const prev = Date.parse(b.lastDay + "T00:00:00Z"), cur = Date.parse(today + "T00:00:00Z");
                const diffDays = Math.round((cur - prev) / 86400000);
                b.streak = diffDays === 1 ? (b.streak || 0) + 1 : diffDays === 0 ? (b.streak || 1) : 1;
            } else {
                b.streak = 1;
            }
            if (b.streak > (b.bestStreak || 0)) b.bestStreak = b.streak;
            b.lastDay = today;
            b.todayDate = today;
            b.todayCount = 0;
        }
        b.todayCount = (b.todayCount || 0) + 1;
    }
    function achievementsSaveSoon() {
        if (achievementsState.saveTimer) return;
        achievementsState.saveTimer = later(() => {
            achievementsState.saveTimer = null;
            save();
        }, 10000);
    }
    function achievementsHasData() {
        return Object.keys(achievementsState.accounts).some(k => {
            const b = achievementsState.accounts[k];
            return b && (Object.keys(b.unlocked).length > 0 || Object.keys(b.stats).some(sk => b.stats[sk] > 0));
        });
    }
    function achievementsExport() {
        return {v:2, accounts:achievementsState.accounts};
    }
    function achievementsSanitizeBucket(raw) {
        const b = achievementsNewBucket();
        if (!raw || typeof raw !== "object") return b;
        if (raw.unlocked && typeof raw.unlocked === "object") {
            ACHIEVEMENTS_LIST.forEach(a => {
                const ts = raw.unlocked[a.id];
                if (typeof ts === "number" && Number.isFinite(ts) && ts > 0) b.unlocked[a.id] = ts;
            });
        }
        if (raw.stats && typeof raw.stats === "object") {
            ["messages", "reactions", "voiceJoins", "edits", "deletes"].forEach(k => {
                const v = Number(raw.stats[k]);
                if (Number.isFinite(v) && v >= 0) b.stats[k] = Math.floor(v);
            });
        }
        if (typeof raw.streak === "number" && raw.streak >= 0) b.streak = Math.floor(raw.streak);
        if (typeof raw.bestStreak === "number" && raw.bestStreak >= 0) b.bestStreak = Math.floor(raw.bestStreak);
        if (typeof raw.lastDay === "string" && /^\d{4}-\d{2}-\d{2}$/.test(raw.lastDay)) b.lastDay = raw.lastDay;
        if (typeof raw.todayDate === "string" && /^\d{4}-\d{2}-\d{2}$/.test(raw.todayDate)) b.todayDate = raw.todayDate;
        if (typeof raw.todayCount === "number" && raw.todayCount >= 0) b.todayCount = Math.floor(raw.todayCount);
        return b;
    }
    function achievementsLoad(raw) {
        if (!raw || typeof raw !== "object") return;
        if (raw.v === 2 && raw.accounts && typeof raw.accounts === "object") {
            const out = {};
            Object.keys(raw.accounts).slice(0, 20).forEach(uid => {
                if (/^(?:\d{15,21}|default)$/.test(uid)) out[uid] = achievementsSanitizeBucket(raw.accounts[uid]);
            });
            achievementsState.accounts = out;
        } else {
            achievementsState.legacy = achievementsSanitizeBucket(raw);
            achievementsBucket();
        }
    }
    function achievementsValueFor(a, activePatches, b) {
        const bucket = b || achievementsBucket();
        if (a.stat) return bucket.stats[a.stat] || 0;
        if (a.special === "patches") return activePatches !== undefined ? activePatches : Object.keys(features).filter(k => features[k] && settings[k]).length;
        if (a.special === "streak") return bucket.streak || 0;
        if (a.special === "today") return bucket.todayDate === achievementsDayKey(new Date()) ? (bucket.todayCount || 0) : 0;
        if (a.special === "cleanLinks10" || a.special === "cleanLinks100") return cleanLinksState.count || 0;
        if (a.special === "themeOn") return (settings.amoledPreset || settings.customThemes || settings.materialYou) ? 1 : 0;
        if (a.special === "amoledOn") return settings.amoledPreset ? 1 : 0;
        if (a.special === "visualPackOn") return (settings.iconPacks || settings.systemFont || settings.systemEmoji) ? 1 : 0;
        if (a.special === "smoothOn") return settings.smoothAnimations ? 1 : 0;
        if (a.special === "cleanOn") return (settings.hideUpsells || settings.cleanComposer) ? 1 : 0;
        if (a.special === "voiceTools") return (settings.voiceVolumeBoost || settings.voiceOptions) ? 1 : 0;
        if (a.special === "voiceComfort") return (settings.keepScreenAwake || settings.voiceSleepTimer) ? 1 : 0;
        if (a.special === "stealthOn") return (settings.noTyping || settings.quietReplies || settings.guildLurk) ? 1 : 0;
        if (a.special === "wordFilterOn") return settings.wordFilter ? 1 : 0;
        if (a.special === "noDeleteOn") return settings.noDelete ? 1 : 0;
        if (a.special === "macrosOn") return (settings.quickReplies || settings.textMacros) ? 1 : 0;
        if (a.special === "perfOn") return settings.performanceBoost ? 1 : 0;
        if (a.special === "questsOn") return settings.quests ? 1 : 0;
        if (a.special === "badgesOn") return settings.badges ? 1 : 0;
        if (a.special === "bookmarks1") return localBookmarksMap ? localBookmarksMap.size : 0;
        if (a.special === "unlocks") return Object.keys(bucket.unlocked).filter(id => id !== "completionist" && id !== "grand_champion").length;
        return bucket.unlocked[a.id] ? 1 : 0;
    }
    function achievementsUnlock(a, bucket) {
        const b = bucket || achievementsBucket();
        if (b.unlocked[a.id]) return false;
        b.unlocked[a.id] = Date.now();
        patchHit("achievements");
        haptic("NOTIFICATION_SUCCESS");
        reviewToast(reviewUI(), tr("Achievement unlocked: {name}", {name:tr(a.title)}), bcIcon(9451, "TrophyIcon"));
        return true;
    }
    function achievementsEvaluate(extra) {
        if (!enabled("achievements")) return;
        const b = achievementsBucket();
        let changed = false, activePatches = null;
        const getActive = () => activePatches === null ? (activePatches = Object.keys(features).filter(k => features[k] && settings[k]).length) : activePatches;
        ACHIEVEMENTS_LIST.forEach(a => {
            if (b.unlocked[a.id]) return;
            if (a.special === "nightOwl") { if (extra === "message" && new Date().getHours() < 4) changed = achievementsUnlock(a, b) || changed; return; }
            if (a.special === "earlyBird") { const hr = new Date().getHours(); if (extra === "message" && hr >= 5 && hr < 8) changed = achievementsUnlock(a, b) || changed; return; }
            const val = a.special === "patches" ? achievementsValueFor(a, getActive(), b) : achievementsValueFor(a, undefined, b);
            if (val >= a.target) changed = achievementsUnlock(a, b) || changed;
        });
        if (changed) { save(); notify("achievements"); }
    }
    function achievementsInit(d) {
        if (achievementsState.subscribed || !d || typeof d.subscribe !== "function") return;
        achievementsState.subscribed = true;
        try {
            d.subscribe("MESSAGE_CREATE", ev => {
                if (!enabled("achievements") || !ev || !ev.message || ev.optimistic === true) return;
                const me = currentId();
                if (me && ev.message.author && String(ev.message.author.id) === me) {
                    const mid = ev.message.id ? String(ev.message.id) : "";
                    if (mid) {
                        if (achievementsState.seenCreated.has(mid)) return;
                        if (achievementsState.seenCreated.size >= 300) achievementsState.seenCreated.delete(achievementsState.seenCreated.values().next().value);
                        achievementsState.seenCreated.add(mid);
                        if (achievementsState.ownMsgIds.size >= 500) achievementsState.ownMsgIds.delete(achievementsState.ownMsgIds.values().next().value);
                        achievementsState.ownMsgIds.add(mid);
                    }
                    const b = achievementsBucket();
                    b.stats.messages++;
                    achievementsBumpDay(b);
                    achievementsEvaluate("message");
                    achievementsSaveSoon();
                }
            });
            d.subscribe("MESSAGE_UPDATE", ev => {
                if (!enabled("achievements") || !ev || !ev.message || !ev.message.edited_timestamp) return;
                const me = currentId();
                if (me && ev.message.author && String(ev.message.author.id) === me) {
                    const mid = String(ev.message.id || ""), ed = String(ev.message.edited_timestamp);
                    if (mid && achievementsState.seenEdited.get(mid) === ed) return;
                    if (mid) {
                        if (achievementsState.seenEdited.size >= 200) achievementsState.seenEdited.delete(achievementsState.seenEdited.keys().next().value);
                        achievementsState.seenEdited.set(mid, ed);
                    }
                    achievementsBucket().stats.edits++;
                    achievementsEvaluate("edit");
                    achievementsSaveSoon();
                }
            });
            d.subscribe("MESSAGE_DELETE", ev => {
                if (!enabled("achievements") || !ev || !ev.id) return;
                const me = currentId();
                if (!me) return;
                const mid = String(ev.id);
                let isMine = ev.authorId ? String(ev.authorId) === me : achievementsState.ownMsgIds.has(mid);
                if (!isMine && ev.channelId) {
                    try {
                        const ms = msgStore || inspectedExport(6168, "default");
                        const m = ms && typeof ms.getMessage === "function" ? ms.getMessage(ev.channelId, mid) : null;
                        if (m && m.author && String(m.author.id) === me) isMine = true;
                    } catch (_) { void _; }
                }
                if (!isMine) return;
                achievementsState.ownMsgIds.delete(mid);
                achievementsBucket().stats.deletes++;
                achievementsEvaluate("delete");
                achievementsSaveSoon();
            });
            d.subscribe("MESSAGE_REACTION_ADD", ev => {
                if (!enabled("achievements") || !ev) return;
                const me = currentId();
                if (me && String(ev.userId || "") === me) {
                    achievementsBucket().stats.reactions++;
                    achievementsEvaluate("reaction");
                    achievementsSaveSoon();
                }
            });
            d.subscribe("VOICE_STATE_UPDATES", ev => {
                if (!enabled("achievements") || !ev || !Array.isArray(ev.voiceStates)) return;
                const me = currentId();
                if (!me) return;
                for (let i = 0; i < ev.voiceStates.length; i++) {
                    const vs = ev.voiceStates[i];
                    if (!vs || String(vs.userId || "") !== me) continue;
                    const ch = vs.channelId ? String(vs.channelId) : "";
                    if (ch && ch !== achievementsState.lastVoiceChannel) {
                        achievementsState.lastVoiceChannel = ch;
                        achievementsBucket().stats.voiceJoins++;
                        achievementsEvaluate("voice");
                        achievementsSaveSoon();
                    } else if (!ch) {
                        achievementsState.lastVoiceChannel = "";
                    }
                }
            });
            d.subscribe("LOGOUT", () => {
                achievementsState.lastVoiceChannel = "";
                achievementsState.seenCreated.clear();
                achievementsState.ownMsgIds.clear();
            });
        } catch (e) { dlog("W", "achievements", e); }
    }
    const ACH_B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
    function achievementsDecodeB64(str) {
        const clean = String(str || "").replace(/\s+/g, "").replace(/=+$/, "");
        const bytes = [];
        for (let i = 0; i < clean.length; i += 4) {
            const c0 = ACH_B64.indexOf(clean[i]), c1 = ACH_B64.indexOf(clean[i + 1]);
            const c2 = i + 2 < clean.length ? ACH_B64.indexOf(clean[i + 2]) : -1;
            const c3 = i + 3 < clean.length ? ACH_B64.indexOf(clean[i + 3]) : -1;
            if (c0 < 0 || c1 < 0) return null;
            bytes.push((c0 << 2) | (c1 >> 4));
            if (c2 >= 0) bytes.push(((c1 & 15) << 4) | (c2 >> 2));
            if (c3 >= 0) bytes.push(((c2 & 3) << 6) | c3);
        }
        let pct = "";
        for (let i = 0; i < bytes.length; i++) pct += "%" + ("0" + bytes[i].toString(16)).slice(-2);
        try { return decodeURIComponent(pct); } catch (_) { return null; }
    }
    function achievementsSharePayload() {
        const b = achievementsBucket();
        const u = currentId() ? (userStore && typeof userStore.getCurrentUser === "function" ? userStore.getCurrentUser() : null) : null;
        const name = (u && (u.globalName || u.username)) || "Bettercord User";
        return {v:1, name:String(name).slice(0, 32), unlocked:Object.keys(b.unlocked), stats:b.stats, streak:b.streak || 0, total:ACHIEVEMENTS_LIST.length};
    }
    function achievementsParseCompare(raw) {
        const trimmed = String(raw || "").trim();
        if (!trimmed.startsWith("bc1:")) return null;
        const json = achievementsDecodeB64(trimmed.slice(4));
        if (!json) return null;
        try {
            const obj = JSON.parse(json);
            if (!obj || typeof obj !== "object" || !Array.isArray(obj.unlocked)) return null;
            return {
                name: typeof obj.name === "string" && obj.name ? obj.name.slice(0, 32) : "Friend",
                unlocked: obj.unlocked.filter(id => typeof id === "string"),
                stats: obj.stats && typeof obj.stats === "object" ? obj.stats : {},
                streak: Number(obj.streak) || 0,
                total: Number(obj.total) || ACHIEVEMENTS_LIST.length
            };
        } catch (_) { return null; }
    }
    function AchievementsSettings() {
        useSettings("achievements");
        useLanguage();
        const ui = reviewUI();
        const barStyle = useThemed("achBar", c => ({wrap:{height:8, borderRadius:999, backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#2b2d31", overflow:"hidden"}, fill:{height:8, borderRadius:999, backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}}),
            {wrap:{height:8, borderRadius:999, backgroundColor:"#2b2d31", overflow:"hidden"}, fill:{height:8, borderRadius:999, backgroundColor:"#5865f2"}});
        const on = enabled("achievements");
        React.useEffect(() => { if (on) achievementsEvaluate(); }, [on]);
        const [, rerender] = React.useState(0);
        const [cmpDraft, setCmpDraft] = React.useState(achievementsState.compareInput || "");
        if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Switch = ui.TableSwitchRow;
        const b = achievementsBucket();
        const unlockedCount = Object.keys(b.unlocked).length;
        const total = ACHIEVEMENTS_LIST.length;
        const pct = Math.round((unlockedCount / total) * 100);
        const activePatches = Object.keys(features).filter(k => features[k] && settings[k]).length;
        const todayHits = b.todayDate === achievementsDayKey(new Date()) ? (b.todayCount || 0) : 0;
        const toggleCat = id => {
            haptic("SELECTION");
            if (achievementsState.openCats.has(id)) achievementsState.openCats.delete(id);
            else achievementsState.openCats.add(id);
            rerender(n => n + 1);
        };
        const shareTrophies = () => {
            const p = achievementsSharePayload();
            const txt = "Bettercord Trophies (" + p.name + "): " + p.unlocked.length + "/" + p.total +
                " unlocked | " + (p.stats.messages || 0) + " msgs | " + (p.streak || 0) + "d streak\nbc1:" + questBase64(JSON.stringify(p));
            if (RN.Share && typeof RN.Share.share === "function") {
                Promise.resolve(RN.Share.share({message:txt})).catch(() => saveMediaCopyUrl("Trophy card copied", txt));
            } else saveMediaCopyUrl("Trophy card copied", txt);
        };
        const copyCode = () => saveMediaCopyUrl("Compare code copied", "bc1:" + questBase64(JSON.stringify(achievementsSharePayload())));
        const cmp = achievementsState.compareData;
        const sections = [
            statusCard("progress", tr("{done} of {total} unlocked ({pct}%) \u00b7 {streak}d streak", {done:unlockedCount, total, pct, streak:b.streak || 0}),
                {title:tr("Achievement Progress"), IconComponent:bcIcon(9451, "TrophyIcon"), accent:on && unlockedCount > 0}),
            el(RN.View, {key:"barWrap", style:barStyle.wrap},
                el(RN.View, {style:cloneRecord(barStyle.fill, {width:pct + "%"})})),
            el(Group, {key:"stats", title:tr("Activity & Streaks")},
                Row ? el(Row, {key:"st-msgs", label:tr("Messages"), subLabel:tr("{today} today \u00b7 {all} total", {today:todayHits, all:b.stats.messages || 0}), icon:rowIcon(6796, "ChatIcon")}) : null,
                Row ? el(Row, {key:"st-streak", label:tr("Daily Streak"), subLabel:tr("Current: {cur}d \u00b7 Best: {best}d", {cur:b.streak || 0, best:b.bestStreak || 0}), icon:rowIcon(18032, "SparklesIcon")}) : null,
                Row ? el(Row, {key:"st-act", label:tr("Reactions, Voice & Edits"), subLabel:tr("{r} reactions \u00b7 {v} voice \u00b7 {e} edits \u00b7 {d} deletes", {r:b.stats.reactions || 0, v:b.stats.voiceJoins || 0, e:b.stats.edits || 0, d:b.stats.deletes || 0}), icon:rowIcon(13561, "HeadphonesIcon")}) : null),
            bettercordSegmented({key:"filter", value:achievementsState.filter, disabled:false, onChange:v => { achievementsState.filter = v; rerender(n => n + 1); },
                items:[{value:"all", label:tr("All ({n})", {n:total})}, {value:"unlocked", label:tr("Unlocked ({n})", {n:unlockedCount})}, {value:"locked", label:tr("Locked ({n})", {n:total - unlockedCount})}]}),
        ];
        ACHIEVEMENT_CATEGORIES.forEach(([catId, catTitle, catIconId, catIconName]) => {
            const catItems = ACHIEVEMENTS_LIST.filter(a => a.cat === catId && (achievementsState.filter === "all" || (achievementsState.filter === "unlocked" ? !!b.unlocked[a.id] : !b.unlocked[a.id])));
            if (!catItems.length) return;
            const catDone = catItems.filter(a => !!b.unlocked[a.id]).length;
            const open = achievementsState.openCats.has(catId) || achievementsState.filter !== "all";
            sections.push(el(Group, {key:"cat:" + catId},
                Row ? el(Row, {key:"hdr:" + catId, label:tr(catTitle) + " (" + catDone + "/" + catItems.length + ")",
                    icon:rowIcon(catIconId, catIconName),
                    trailing:el(bcIcon(open ? 12956 : 7720, open ? "ChevronSmallDownIcon" : "ChevronSmallRightIcon"), {size:"sm"}),
                    onPress:() => toggleCat(catId)}) : null,
                open ? catItems.map(a => {
                    const ts = b.unlocked[a.id], cur = Math.min(a.target, achievementsValueFor(a, activePatches, b));
                    const hidden = a.secret && !ts;
                    const tierTag = tr(ACH_TIER_LABELS[a.tier || "bronze"]);
                    const sub = hidden ? tr("Secret achievement — keep exploring to unlock!") :
                        ts ? tierTag + " \u00b7 " + tr(a.desc) + " \u00b7 " + tr("Unlocked {date}", {date:new Date(ts).toLocaleDateString()}) :
                        tierTag + " \u00b7 " + tr(a.desc) + " (" + cur + "/" + a.target + ")";
                    return Row ? el(Row, {key:a.id, label:hidden ? "???" : tr(a.title), subLabel:sub,
                        icon:rowIcon(ts ? 7683 : 9451, ts ? "CircleCheckIcon" : "TrophyIcon")}) : null;
                }) : null));
        });
        sections.push(
            el(Group, {key:"compare", title:tr("Compare with Friends (Offline)")},
                Row ? el(Row, {key:"copy-code", label:tr("Copy my compare code"), subLabel:tr("Share your bc1: code so friends can compare trophies side-by-side."), icon:rowIcon(5971, "CopyIcon"), onPress:copyCode}) : null,
                Row ? el(Row, {key:"share-card", label:tr("Share my trophies"), subLabel:tr("Post a formatted trophy summary to any chat or app."), icon:rowIcon(18032, "SparklesIcon"), onPress:shareTrophies}) : null,
                el(RN.View, {style:{paddingHorizontal:12, paddingVertical:8}},
                    inputWithButton(ui, "ach-cmp", {value:cmpDraft, label:tr("Paste friend's bc1: code"), placeholder:"bc1:eyJ..."}, text => setCmpDraft(String(text || "")), tr("Compare"), () => {
                        const parsed = achievementsParseCompare(cmpDraft);
                        achievementsState.compareInput = cmpDraft;
                        if (parsed) { achievementsState.compareData = parsed; achievementsState.compareErr = ""; }
                        else { achievementsState.compareData = null; achievementsState.compareErr = tr("Invalid compare code (must start with bc1:)"); }
                        rerender(n => n + 1);
                    })),
                achievementsState.compareErr ? footnote("cmp-err", achievementsState.compareErr) : null,
                cmp ? el(Row, {key:"cmp-res", label:tr("You vs {name}", {name:cmp.name}),
                    subLabel:tr("Trophies: {a}/{ta} vs {b}/{tb} \u00b7 Messages: {ma} vs {mb} \u00b7 Streak: {sa}d vs {sb}d", {
                        a:unlockedCount, ta:total, b:cmp.unlocked.length, tb:cmp.total,
                        ma:b.stats.messages || 0, mb:cmp.stats.messages || 0, sa:b.streak || 0, sb:cmp.streak || 0}),
                    icon:rowIcon(12436, "UserIcon")}) : null),
            el(Group, {key:"credits", title:tr("Credits & Manage")},
                Row ? el(Row, {key:"credit", label:tr("Inspired by ilickft (Revenge)"), subLabel:tr("Client-side achievements concept adapted from ilickft's Revenge Achievements plugin."),
                    icon:rowIcon(18032, "SparklesIcon")}) : null,
                actionRow(ui, "reset-ach", "Reset achievement progress", "Clears all unlocked trophies and local counters for this account.", () => {
                    const fresh = achievementsNewBucket();
                    achievementsState.accounts[currentId() || "default"] = fresh;
                    save(); notify("achievements"); rerender(n => n + 1);
                    reviewToast(ui, "Achievements reset", bcIcon(7683, "CircleCheckIcon"));
                }, false)));
        return settingsBody(ui, sections.filter(Boolean));
    }

    // 74. Spoiler & Spam Word Filter (wordFilter): composes with #14561 hideBlockedChannelStream.
    const wordFilterState = {count:0, cacheRaw:null, cacheTerms:[], cacheRegex:null};
    function wordFilterTerms() {
        const raw = String(settings.wordFilterWords || "");
        if (wordFilterState.cacheRaw !== raw) {
            wordFilterState.cacheRaw = raw;
            const terms = raw.split(/[\n,]+/).map(s => s.trim().toLowerCase()).filter(s => s.length >= 2).slice(0, 100);
            wordFilterState.cacheTerms = terms;
            if (terms.length) {
                try { wordFilterState.cacheRegex = new RegExp(terms.map(t => t.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")).join("|"), "i"); }
                catch (_) { wordFilterState.cacheRegex = null; }
            } else wordFilterState.cacheRegex = null;
        }
        return wordFilterState.cacheTerms;
    }
    function wordFilterMatch(text) {
        const terms = wordFilterTerms();
        if (!terms.length || typeof text !== "string") return false;
        if (wordFilterState.cacheRegex) return wordFilterState.cacheRegex.test(text);
        const low = text.toLowerCase();
        return terms.some(t => low.indexOf(t) >= 0);
    }
    function WordFilterSettings() {
        useSettings("wordFilter");
        useLanguage();
        const [draft, setDraft] = React.useState(settings.wordFilterWords || "");
        React.useEffect(() => { setDraft(settings.wordFilterWords || ""); }, [settings.wordFilterWords]);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("wordFilter"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const terms = wordFilterTerms();
        const starterWords = "nitro free, @airdrop, steam gift, claim nitro, free robux";
        return settingsBody(ui, [
            statusCard("wf-stat", tr("{terms} terms active \u00b7 {hits} filtered this session", {terms:terms.length, hits:wordFilterState.count}),
                {title:tr("Filter Status"), IconComponent:bcIcon(10895, "ShieldIcon"), accent:on && terms.length > 0}),
            radioGroup(ui, "mode", "When a message matches", "wordFilterMode", on, [
                ["spoiler", "Spoiler-blur message", "Wraps matching messages in ||spoilers|| so you can tap to reveal."],
                ["hide", "Hide message completely", "Drops matching messages from chat without deleting them on Discord."]
            ]),
            el(Group, {key:"words", title:tr("Filtered words & phrases")},
                (!terms.length && ui.TableRow) ? el(ui.TableRow, {key:"wf-starter", label:tr("Load common scam & spam filter"),
                    subLabel:tr("Fills 5 common scam phrases in 1 tap."), icon:rowIcon(18032, "SparklesIcon"),
                    onPress:() => {
                        setDraft(starterWords);
                        if (!enabled("wordFilter")) setSetting("wordFilter", true);
                        setSetting("wordFilterWords", starterWords);
                        reviewToast(ui, "Starter word filter loaded", bcIcon(7683, "CircleCheckIcon"));
                    }}) : null,
                el(RN.View, {style:{paddingHorizontal:12, paddingVertical:8}},
                    inputWithButton(ui, "wf-in", {value:draft, label:tr("Comma or newline separated words"), multiline:true, editable:on, isDisabled:!on,
                        placeholder:"spoilers, nitro free, @airdrop"}, text => setDraft(String(text || "")), "Save", () => {
                        setSetting("wordFilterWords", draft);
                        reviewToast(ui, "Word filter saved", bcIcon(7683, "CircleCheckIcon"));
                    }, !on))),
            footnote("note", "Matches are case-insensitive and checked locally on your phone.")
        ].filter(Boolean));
    }

    // 75. Unread & Mentions Inbox (unreadJump): #7015 ReadStateStore + #5155 ChannelStore + #5177 GuildStore + #1099 transitionTo.
    function unreadJumpCollect() {
        const items = [];
        try {
            const rs = inspectedExport(5432, "default");
            const cs = inspectedExport(5093, "default");
            const gs = inspectedExport(5115, "default");
            if (!rs || !cs) return items;
            const seen = new Set();
            const addChannel = ch => {
                if (!ch || !ch.id || seen.has(ch.id)) return;
                seen.add(ch.id);
                const mentions = typeof rs.getMentionCount === "function" ? (rs.getMentionCount(ch.id) || 0) : 0;
                const unread = typeof rs.hasUnread === "function" ? !!rs.hasUnread(ch.id) : false;
                if (!unread && !mentions) return;
                const g = ch.guild_id && gs && typeof gs.getGuild === "function" ? gs.getGuild(ch.guild_id) : null;
                const place = !ch.guild_id ? bulkDeletePlace(ch.id) : null;
                items.push({
                    id:ch.id, guildId:ch.guild_id || "@me",
                    name:ch.name ? "#" + ch.name : (place && place.name ? place.name : tr("Direct Message")),
                    guildName:g ? g.name : tr("Direct Messages"),
                    mentions
                });
            };
            if (typeof cs.getSortedPrivateChannels === "function") (cs.getSortedPrivateChannels() || []).slice(0, 40).forEach(addChannel);
            if (gs && typeof gs.getGuilds === "function" && typeof cs.getMutableGuildChannelsForGuild === "function") {
                Object.keys(gs.getGuilds() || {}).slice(0, 60).forEach(gid => {
                    const map = cs.getMutableGuildChannelsForGuild(gid);
                    if (map && typeof map === "object") Object.values(map).forEach(addChannel);
                });
            }
            items.sort((a, b) => (b.mentions - a.mentions) || a.guildName.localeCompare(b.guildName));
        } catch (e) { dlog("W", "unreadJump", e); }
        return items.slice(0, 60);
    }
    function UnreadJumpSettings() {
        useSettings("unreadJump");
        useLanguage();
        const [, rerender] = React.useState(0);
        const [query, setQuery] = React.useState("");
        const [mentionsOnly, setMentionsOnly] = React.useState(false);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("unreadJump"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Switch = ui.TableSwitchRow;
        const list = on ? unreadJumpCollect() : [];
        const totalMentions = list.reduce((acc, it) => acc + (it.mentions || 0), 0);
        const q = query.trim().toLowerCase();
        const shown = list.filter(it => (!mentionsOnly || it.mentions > 0) && (!q || it.name.toLowerCase().includes(q) || it.guildName.toLowerCase().includes(q)));
        const searchField = ui.TextInput
            ? el(ui.TextInput, {value:query, onChange:v => setQuery(String(v || "")), placeholder:tr("Filter unread channels or servers"), autoCorrect:false, autoCapitalize:"none"})
            : el(RN.TextInput, {value:query, onChangeText:setQuery, placeholder:tr("Filter unread channels or servers"), autoCorrect:false, autoCapitalize:"none", style:{fontSize:15, padding:10, color:"#f2f3f5"}});
        return settingsBody(ui, [
            statusCard("uj-stat", pl(list.length, "{n} unread channel", "{n} unread channels") + (totalMentions > 0 ? " \u00b7 " + pl(totalMentions, "{n} mention", "{n} mentions") : ""),
                {title:tr("Unread & Mentions"), IconComponent:bcIcon(9269, "BellIcon"), accent:on && list.length > 0}),
            actionRow(ui, "uj-refresh", "Refresh inbox", "Re-scan servers and DMs for unread mentions.", () => rerender(n => n + 1), !on),
            el(Group, {key:"filter", title:tr("Filter")},
                el(RN.View, {key:"inp", style:{paddingHorizontal:12, paddingVertical:8}}, searchField),
                Switch ? el(Switch, {key:"monly", label:tr("Mentions only"), subLabel:tr("Hide channels without @mentions"), value:mentionsOnly, onValueChange:setMentionsOnly, icon:rowIcon(6815, "AtIcon")}) : null),
            el(Group, {key:"list", title:tr("Unread channels ({n})", {n:shown.length})},
                shown.length ? shown.map(item => Row ? el(Row, {key:item.id, label:item.name,
                    subLabel:item.mentions ? tr("{guild} \u00b7 {n} mentions", {guild:item.guildName, n:item.mentions}) : item.guildName,
                    icon:rowIcon(item.mentions ? 6815 : 6796, item.mentions ? "AtIcon" : "ChatIcon"), arrow:true,
                    onPress:() => {
                        try {
                            const nav = inspectedExport(1099, "transitionTo");
                            if (typeof nav === "function") { patchHit("unreadJump"); nav("/channels/" + item.guildId + "/" + item.id); }
                        } catch (e) { dlog("W", "unreadJump", e); }
                    }}) : null) : (Row ? el(Row, {key:"empty", label:tr("All caught up")}) : null))
        ].filter(Boolean));
    }

    // 76. Quick Reply Snippets (quickReplies): #12633 MessageLongPressActionSheet + #8660 sendMessage / #9004 DraftActions.
    const quickRepliesCache = {raw:null, list:[]};
    function quickRepliesParse() {
        const raw = String(settings.quickRepliesList || "");
        if (quickRepliesCache.raw === raw) return quickRepliesCache.list;
        quickRepliesCache.raw = raw;
        return quickRepliesCache.list = raw.split("\n").map(line => {
            const idx = line.indexOf("::");
            if (idx < 0) return null;
            const title = line.slice(0, idx).trim(), body = line.slice(idx + 2).trim();
            return title && body ? {title, body} : null;
        }).filter(Boolean).slice(0, 25);
    }
    function quickRepliesDispatch(chId, snippet) {
        if (!snippet || !chId) return;
        const actionMode = settings.quickRepliesSend ? "send" : (settings.quickRepliesAction || "draft");
        const sendNow = body => {
            const actions = inspectedExport(6063, "default");
            if (actions && typeof actions.sendMessage === "function") {
                Promise.resolve(actions.sendMessage(chId, {content:body, tts:false, invalidEmojis:[], validNonShortcutEmojis:[]})).catch(() => {});
            }
        };
        const insertDraft = body => {
            betterComposerWriteDraft(chId, body, {focus:true});
            reviewToast(reviewUI(), tr("Inserted snippet into draft"), bcIcon(7683, "CircleCheckIcon"));
        };
        patchHit("quickReplies");
        hideReviewSheet(reviewUI(), "BettercordQuickReply");
        if (actionMode === "send") {
            sendNow(snippet.body);
        } else if (actionMode === "ask") {
            openSimpleSheet("BettercordQuickReplyMode", snippet.title, [
                {label:tr("Insert into live chat"), IconComponent:bcIcon(10051, "PencilIcon"), onPress:() => {
                    hideReviewSheet(reviewUI(), "BettercordQuickReplyMode");
                    insertDraft(snippet.body);
                }},
                {label:tr("Send immediately"), IconComponent:bcIcon(5969, "SendMessageIcon"), onPress:() => {
                    hideReviewSheet(reviewUI(), "BettercordQuickReplyMode");
                    sendNow(snippet.body);
                }}
            ]);
        } else {
            insertDraft(snippet.body);
        }
    }
    function quickRepliesSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], msg = props && props.message;
        const chId = msg && msg.channel_id;
        const list = enabled("quickReplies") && React && tree && chId ? quickRepliesParse() : [];
        if (!list.length) return tree;
        return sheetAddRow(tree, props, "bettercord-quick-reply", tr("Quick reply"), bcIcon(6796, "ChatIcon"), () => {
            const opts = list.map(s => ({
                label:s.title,
                IconComponent:bcIcon(5969, "SendMessageIcon"),
                onPress:() => quickRepliesDispatch(chId, s)
            }));
            if (list.length > 1) {
                opts.push({
                    label:tr("Random / Shuffle snippet"),
                    IconComponent:bcIcon(18032, "SparklesIcon"),
                    onPress:() => quickRepliesDispatch(chId, list[Math.floor(Math.random() * list.length)])
                });
            }
            openSimpleSheet("BettercordQuickReply", tr("Choose quick reply"), opts);
        });
    }
    function QuickRepliesSettings() {
        useSettings("quickReplies");
        useLanguage();
        const [draft, setDraft] = React.useState(settings.quickRepliesList || "");
        React.useEffect(() => { setDraft(settings.quickRepliesList || ""); }, [settings.quickRepliesList]);
        const [newTitle, setNewTitle] = React.useState(""), [newBody, setNewBody] = React.useState("");
        const [editIdx, setEditIdx] = React.useState(-1);
        const [rawOpen, setRawOpen] = React.useState(false);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("quickReplies"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Button = inspectedExport(5776, "Button");
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const list = quickRepliesParse();
        const starterText = "OMW::On my way!\n5min::Give me 5 min\nGG::Good game!\nTY::Thanks!";
        const saveSnippets = nextText => {
            setDraft(nextText);
            setSetting("quickRepliesList", nextText);
        };
        const saveQuickSnippet = () => {
            const t = newTitle.trim().replace(/\r?\n/g, " "), b = newBody.trim().replace(/\r?\n/g, " ");
            if (!t || !b) {
                reviewToast(ui, "Enter both snippet title and message text", bcIcon(8104, "WarningIcon"));
                return;
            }
            if (editIdx >= 0 && editIdx < list.length) {
                const updated = list.map((x, i) => i === editIdx ? {title:t, body:b} : x);
                saveSnippets(updated.map(x => x.title + "::" + x.body).join("\n"));
                setEditIdx(-1);
                setNewTitle(""); setNewBody("");
                reviewToast(ui, tr("Snippet updated"), bcIcon(7683, "CircleCheckIcon"));
                return;
            }
            const next = (draft.trim() ? draft.trim() + "\n" : "") + t + "::" + b;
            saveSnippets(next);
            setNewTitle(""); setNewBody("");
            reviewToast(ui, "Snippet added", bcIcon(7683, "CircleCheckIcon"));
        };
        return settingsBody(ui, [
            radioGroup(ui, "opts", "Behavior", "quickRepliesAction", on, [
                ["draft", "Insert into live chat (Recommended)", "Fills your live composer box so you can edit or add context before sending."],
                ["send", "Send immediately on tap", "Sends the chosen snippet straight to chat on tap."],
                ["ask", "Ask each time (Draft or Send)", "Shows a 1-tap choice between inserting into draft or sending right away."]
            ]),
            el(Group, {key:"add", title:editIdx >= 0 ? tr("Edit snippet") : tr("Quick add snippet")},
                el(RN.View, {style:{paddingHorizontal:12, paddingVertical:8, gap:8}},
                    editIdx >= 0 ? el(Press, {onPress:() => { setEditIdx(-1); setNewTitle(""); setNewBody(""); },
                        style:{alignSelf:"flex-start", paddingHorizontal:10, paddingVertical:4, borderRadius:10, backgroundColor:"rgba(242,63,67,0.16)"}},
                        el(RN.Text, {style:{color:"#f23f43", fontSize:12, fontWeight:"700"}}, tr("Cancel edit"))) : null,
                    ui.TextInput ? el(ui.TextInput, {value:newTitle, onChange:v => setNewTitle(String(v || "")), label:tr("Short title"), placeholder:"OMW", editable:on, isDisabled:!on}) : null,
                    inputWithButton(ui, "qr-add-body", {value:newBody, label:tr("Reply message"), placeholder:"On my way!", editable:on, isDisabled:!on},
                        v => setNewBody(String(v || "")), tr(editIdx >= 0 ? "Save" : "Add"), saveQuickSnippet, !on))),
            el(Group, {key:"snips", title:tr("Saved snippets ({n})", {n:list.length})},
                (!list.length && Row) ? el(Row, {key:"starter", label:tr("Load starter snippets"), subLabel:tr("Fills 4 handy templates (OMW, 5 min, GG, Thanks) in 1 tap"),
                    icon:rowIcon(18032, "SparklesIcon"), onPress:() => {
                        saveSnippets(starterText);
                        if (!on) setSetting("quickReplies", true);
                        reviewToast(ui, "Starter snippets loaded", bcIcon(7683, "CircleCheckIcon"));
                    }}) : null,
                list.map((s, idx) => Row ? el(Row, {key:"qri:" + idx + ":" + s.title, label:s.title, subLabel:s.body, icon:rowIcon(6796, "ChatIcon"),
                    onPress:() => openSimpleSheet("BettercordQrRow", s.title, [
                        {label:tr("Edit snippet"), IconComponent:bcIcon(10051, "PencilIcon"), onPress:() => {
                            hideReviewSheet(ui, "BettercordQrRow");
                            setEditIdx(idx); setNewTitle(s.title); setNewBody(s.body);
                        }},
                        {label:tr("Remove snippet"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => {
                            hideReviewSheet(ui, "BettercordQrRow");
                            const kept = list.filter((_, i) => i !== idx).map(x => x.title + "::" + x.body).join("\n");
                            if (editIdx === idx) { setEditIdx(-1); setNewTitle(""); setNewBody(""); }
                            saveSnippets(kept);
                            reviewToast(ui, "Snippet removed", bcIcon(5978, "TrashIcon"));
                        }}
                    ]),
                    trailing:Button ? el(Button, {text:tr("Remove"), size:"sm", variant:"destructive", disabled:!on, onPress:() => {
                        const kept = list.filter((_, i) => i !== idx).map(x => x.title + "::" + x.body).join("\n");
                        if (editIdx === idx) { setEditIdx(-1); setNewTitle(""); setNewBody(""); }
                        saveSnippets(kept);
                        reviewToast(ui, "Snippet removed", bcIcon(5978, "TrashIcon"));
                    }}) : null}) : null),
                Row ? el(Row, {key:"qr-raw-toggle", label:tr(rawOpen ? "Hide plain text editor" : "Edit all as plain text"),
                    subLabel:tr("Bulk import or edit Title::Message lines directly"), icon:rowIcon(17764, "WrenchIcon"), onPress:() => setRawOpen(v => !v)}) : null,
                rawOpen ? el(RN.View, {key:"qr-raw-box", style:{paddingHorizontal:12, paddingVertical:8}},
                    inputWithButton(ui, "qr-in", {value:draft, label:tr("One per line: Title::Message text"), multiline:true, editable:on, isDisabled:!on,
                        placeholder:"Title::Reply text"}, text => setDraft(String(text || "")), tr("Save"), () => {
                        setSetting("quickRepliesList", draft);
                        reviewToast(reviewUI(), "Snippets saved", bcIcon(7683, "CircleCheckIcon"));
                    }, !on)) : null),
            footnote("note", "Hold any message in chat and tap Quick reply to use your saved snippets, or tap any row above to edit it.")
        ].filter(Boolean));
    }

    // 77. Invite Link Inspector (invitePreview): #12633 MessageLongPressActionSheet + authenticated #1285 HTTP invite fetch.
    const INVITE_RX = /(?:discord\.gg|discord(?:app)?\.com\/invite)\/([A-Za-z0-9-]{2,32})/i;
    const INVITE_PREVIEW_SHEET = "BettercordInvitePreview";
    const INVITE_VERIFY_LABELS = ["None", "Low", "Medium", "High", "Highest"];
    function InvitePreviewSheet(props) {
        useLanguage();
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const close = () => hideReviewSheet(ui, INVITE_PREVIEW_SHEET);
        const data = props.data || {}, code = props.code || "", g = data.guild || {};
        const inviteUrl = "https://discord.gg/" + code;
        const name = g.name || tr("Unknown server");
        const inviter = data.inviter && (data.inviter.global_name || data.inviter.username) || "";
        const verifyLabel = typeof g.verification_level === "number" ? (INVITE_VERIFY_LABELS[g.verification_level] || String(g.verification_level)) : "";
        const expiresLabel = data.expires_at ? new Date(data.expires_at).toLocaleString() : tr("Never");
        const copyInvite = () => {
            const clip = ui.clipboard || RN.Clipboard;
            try { if (clip && clip.setString) clip.setString(inviteUrl); } catch (_) { void _; }
            haptic("IMPACT_LIGHT");
            reviewToast(ui, "Invite link copied", bcIcon(7683, "CircleCheckIcon"));
        };
        const header = ui.Header ? el(ui.Header, {title:tr("Invite details"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        return serverEditScroll(ui, header, el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:14}},
            statusCard("hero", g.description || inviteUrl, {title:name, IconComponent:bcIcon(5975, "CircleInformationIcon"), accent:true}),
            el(Group, {key:"info", title:tr("Server info")},
                Row ? el(Row, {key:"mem", label:tr("Members"), subLabel:tr("{total} total · {online} online", {total:data.approximate_member_count != null ? data.approximate_member_count : "?", online:data.approximate_presence_count != null ? data.approximate_presence_count : "?"}), icon:rowIcon(12436, "UserIcon")}) : null,
                data.channel && data.channel.name && Row ? el(Row, {key:"ch", label:tr("Channel"), subLabel:"#" + data.channel.name, icon:rowIcon(6796, "ChatIcon")}) : null,
                inviter && Row ? el(Row, {key:"inv", label:tr("Invited by"), subLabel:inviter, icon:rowIcon(10686, "UserCircleIcon")}) : null,
                g.premium_tier != null && Row ? el(Row, {key:"boost", label:tr("Boost tier"), subLabel:tr("Tier {tier} ({n} boosts)", {tier:g.premium_tier, n:g.premium_subscription_count || 0}), icon:rowIcon(18032, "SparklesIcon")}) : null,
                verifyLabel && Row ? el(Row, {key:"ver", label:tr("Verification level"), subLabel:tr(verifyLabel), icon:rowIcon(10895, "ShieldIcon")}) : null,
                Row ? el(Row, {key:"exp", label:tr("Expires"), subLabel:expiresLabel, icon:rowIcon(5980, "ClockIcon")}) : null),
            el(Group, {key:"act"},
                Row ? el(Row, {key:"copy", label:tr("Copy invite URL"), subLabel:inviteUrl, icon:rowIcon(5971, "CopyIcon"), onPress:copyInvite}) : null,
                Row ? el(Row, {key:"open", label:tr("Open invite"), subLabel:tr("Opens in Discord"), icon:rowIcon(5967, "LinkIcon"), arrow:true, onPress:() => { close(); openLink(inviteUrl); }}) : null)));
    }
    function invitePreviewSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], msg = props && props.message;
        const m = enabled("invitePreview") && React && tree && msg && typeof msg.content === "string" ? INVITE_RX.exec(msg.content) : null;
        if (!m) return tree;
        const code = m[1];
        return sheetAddRow(tree, props, "bettercord-invite-inspect", tr("Inspect invite"), bcIcon(5975, "CircleInformationIcon"), () => {
            patchHit("invitePreview");
            const ui = reviewUI();
            httpCall("get", {url:"/invites/" + encodeURIComponent(code) + "?with_counts=true&with_expiration=true"})
                .then(res => (res && res.body) ? res.body : res)
                .then(data => {
                    if (!data || !data.code) throw new Error("Invalid invite");
                    if (typeof ui.showSheet === "function") {
                        ui.showSheet({key:INVITE_PREVIEW_SHEET, content:el(InvitePreviewSheet, {code, data}), stackingBehavior:"stack"});
                    } else if (RN && RN.Alert) {
                        const g = data.guild || {};
                        RN.Alert.alert(g.name || code, tr("{total} members ({online} online)", {total:data.approximate_member_count || "?", online:data.approximate_presence_count || "?"}));
                    }
                })
                .catch(() => reviewToast(ui, "Invite expired or invalid", bcIcon(8104, "WarningIcon")));
        });
    }

    // 78. Animation Speed & Smoothness (smoothAnimations): hooks RN.Animated, LayoutAnimation, Reanimated, Panels, Drawers, Sheets & Nav.
    const SMOOTH_TIMING_KEYS = ["timingFast", "timingStandard", "timingSlow", "HOME_DRAWER_SETTLE_TIMING", "HOME_DRAWER_FLING_THROW_TIMING", "HOME_DRAWER_FLING_RETURN_TIMING"];
    const SMOOTH_TIMING_DUR_KEYS = ["timingFastDuration", "timingStandardDuration", "timingSlowDuration", "SIDE_PANEL_OPEN_DURATION_MS", "SIDE_PANEL_CLOSE_DURATION_MS"];
    const SMOOTH_SPRING_KEYS = ["springStandard", "springSlow", "springUnclamped", "springUnclampedBounce", "ON_PRESS_SPRING", "SUBTLE_SPRING", "GentleSpringConfig", "GentleSpringConfigWithDuration", "Reanimated3DefaultSpringConfig", "Reanimated3DefaultSpringConfigWithDuration", "HOME_DRAWER_FLING_PHYSICS", "MODE_CHANGE_PHYSICS", "SPRING_CHANNEL_DETAILS", "SPRING_CHANNEL_HEADER", "CHANNEL_SPRING_CONFIG", "YOU_BAR_SPRING_CONFIG", "ACTION_SHEET_SPRING_CONFIG", "ACTION_SHEET_SPRING_CONFIG_REDUCED_MOTION", "SCALE_PHYSICS", "MEDIA_PICKER_SEND_BUTTON_SPRING"];
    const SMOOTH_NESTED_KEYS = ["DEFAULT_PANELS_ANIMATION_CONFIG", "ANDROID_PANELS_ANIMATION_CONFIG", "StackNavigationAnimationSettings"];
    const smoothAnimState = {hookedRN:false, reanim:null, a11y:null, a11ySv:null, a11ySvOrig:undefined, cfgEntries:[], durEntries:[]};
    function smoothAnimMult() {
        if (!features.smoothAnimations || !enabled("smoothAnimations")) return 1;
        const m = Number(settings.smoothAnimationsScale);
        return Number.isFinite(m) && m >= 0 ? m : 1;
    }
    function smoothAnimDur(dur, mult) {
        if (!(dur > 0)) return 0;
        if (mult === 0) return 1;
        return Math.max(1, Math.round(dur * mult));
    }
    function smoothAnimScaleSpringConfig(config, mult) {
        if (!config || typeof config !== "object" || mult === 1) return config;
        if (typeof config.duration === "number") {
            return cloneRecord(config, {duration:smoothAnimDur(config.duration, mult)});
        }
        const eff = mult > 0 ? mult : 0.25;
        if (config.stiffness != null || config.damping != null || config.mass != null) {
            const out = Object.assign({}, config);
            const kOrig = typeof out.stiffness === "number" && out.stiffness > 0 ? out.stiffness : 100;
            // Clamp stiffness <= 950, scale damping by sqrt(k'/k), and enable overshootClamping when sped up to prevent ghosting/flicker.
            const nextK = Math.min(950, Math.max(10, Math.round(kOrig / (eff * eff))));
            const ratio = Math.sqrt(nextK / kOrig);
            if (typeof out.stiffness === "number") out.stiffness = nextK;
            if (typeof out.damping === "number") out.damping = Math.max(1, Math.round(out.damping * ratio * 100) / 100);
            if (mult < 1) out.overshootClamping = true;
            return out;
        }
        if (config.tension != null || config.friction != null) {
            const out = Object.assign({}, config);
            const tOrig = typeof out.tension === "number" && out.tension > 0 ? out.tension : 40;
            const nextT = Math.min(500, Math.max(4, Math.round(tOrig / (eff * eff))));
            const ratio = Math.sqrt(nextT / tOrig);
            if (typeof out.tension === "number") out.tension = nextT;
            if (typeof out.friction === "number") out.friction = Math.max(1, Math.round(out.friction * ratio * 100) / 100);
            if (mult < 1) out.overshootClamping = true;
            return out;
        }
        const speed = typeof config.speed === "number" ? config.speed : 12;
        return cloneRecord(config, {speed:Math.min(36, Math.max(1, speed / eff)), overshootClamping:mult < 1 ? true : config.overshootClamping});
    }
    function smoothAnimScaleLayoutPart(part, mult) {
        if (!part || typeof part !== "object" || typeof part.duration !== "number") return part;
        return cloneRecord(part, {duration:smoothAnimDur(part.duration, mult)});
    }
    function smoothMod(id) {
        try {
            return safeRequire(id);
        } catch (_) { return null; }
    }
    function smoothAnimApplyEntry(entry, mult) {
        const {orig, live, nested} = entry;
        try {
            if (nested) {
                for (const sub of Object.keys(orig)) {
                    const ob = orig[sub], lb = live[sub];
                    if (ob && lb && typeof ob === "object" && typeof lb === "object") {
                        const scaled = smoothAnimScaleSpringConfig(ob, mult);
                        Object.assign(lb, scaled);
                    }
                }
            } else {
                const scaled = smoothAnimScaleSpringConfig(orig, mult);
                Object.assign(live, scaled);
            }
        } catch (_) { void _; }
    }
    function hookSmoothConfigModule(exports) {
        if (!features.smoothAnimations || !exports || typeof exports !== "object") return exports;
        const mult = smoothAnimMult();
        if (!Object.isExtensible(exports)) exports = Object.assign({}, exports);
        for (const key of SMOOTH_TIMING_KEYS.concat(SMOOTH_SPRING_KEYS)) {
            const obj = exports[key];
            if (!obj || typeof obj !== "object" || typeof obj === "function") continue;
            const orig = Object.assign({}, obj);
            const live = Object.assign({}, obj);
            const entry = {orig, live, nested:false};
            smoothAnimState.cfgEntries.push(entry);
            smoothAnimApplyEntry(entry, mult);
            exports = replaceValue(exports, key, live);
        }
        for (const nKey of SMOOTH_NESTED_KEYS) {
            const obj = exports[nKey];
            if (!obj || typeof obj !== "object" || typeof obj === "function") continue;
            const orig = {}, live = Object.assign({}, obj);
            let hasSub = false;
            for (const sub of Object.keys(obj)) {
                const child = obj[sub];
                if (child && typeof child === "object" && (typeof child.duration === "number" || child.stiffness != null || child.damping != null)) {
                    orig[sub] = Object.assign({}, child);
                    live[sub] = Object.assign({}, child);
                    hasSub = true;
                }
            }
            if (!hasSub) continue;
            const entry = {orig, live, nested:true};
            smoothAnimState.cfgEntries.push(entry);
            smoothAnimApplyEntry(entry, mult);
            exports = replaceValue(exports, nKey, live);
        }
        const newDurEntries = [];
        for (const dKey of SMOOTH_TIMING_DUR_KEYS) {
            if (typeof exports[dKey] === "number") {
                const base = exports[dKey];
                const nextVal = smoothAnimDur(base, mult);
                exports = replaceValue(exports, dKey, nextVal);
                newDurEntries.push({target:null, key:dKey, base});
            }
        }
        for (const de of newDurEntries) {
            de.target = exports;
            smoothAnimState.durEntries.push(de);
        }
        return exports;
    }
    function hookSmoothA11ySharedValue(exports) {
        if (!features.smoothAnimations || !exports || typeof exports !== "object") return exports;
        const sv = exports.accessibilityPreferencesSharedValue;
        if (sv && typeof sv === "object" && "value" in sv) {
            smoothAnimState.a11ySv = sv;
            later(smoothAnimReanimSync, 0);
        }
        return exports;
    }
    function instrumentSmoothAnimations(rn) {
        if (!features.smoothAnimations || !rn || smoothAnimState.hookedRN) return;
        smoothAnimState.hookedRN = true;
        try {
            const A = rn.Animated;
            if (A && typeof A.timing === "function") {
                const origTiming = A.timing;
                A.timing = function (value, config) {
                    const mult = smoothAnimMult();
                    if (mult !== 1 && config && typeof config === "object") {
                        try {
                            patchHit("smoothAnimations");
                            const dur = typeof config.duration === "number" ? config.duration : 250;
                            const scaled = cloneRecord(config, {duration:smoothAnimDur(dur, mult)});
                            if (typeof config.delay === "number") scaled.delay = mult === 0 ? 0 : Math.max(0, Math.round(config.delay * mult));
                            return origTiming.call(this, value, scaled);
                        } catch (e) { dlog("W", "smoothAnimations.timing", e); }
                    }
                    return origTiming.call(this, value, config);
                };
            }
            if (A && typeof A.spring === "function") {
                const origSpring = A.spring;
                A.spring = function (value, config) {
                    const mult = smoothAnimMult();
                    if (mult !== 1 && config && typeof config === "object") {
                        try {
                            patchHit("smoothAnimations");
                            const delay = typeof config.delay === "number" ? (mult === 0 ? 0 : Math.max(0, Math.round(config.delay * mult))) : undefined;
                            if (mult === 0 && typeof A.timing === "function") {
                                const inst = {toValue:config.toValue, duration:1, useNativeDriver:!!config.useNativeDriver};
                                if (delay !== undefined) inst.delay = delay;
                                return A.timing(value, inst);
                            }
                            const scaled = smoothAnimScaleSpringConfig(config, mult);
                            if (delay !== undefined) scaled.delay = delay;
                            return origSpring.call(this, value, scaled);
                        } catch (e) { dlog("W", "smoothAnimations.spring", e); }
                    }
                    return origSpring.call(this, value, config);
                };
            }
            if (A && typeof A.delay === "function") {
                const origDelay = A.delay;
                A.delay = function (time) {
                    const mult = smoothAnimMult();
                    if (mult !== 1 && typeof time === "number") {
                        patchHit("smoothAnimations");
                        time = smoothAnimDur(time, mult);
                    }
                    return origDelay.call(this, time);
                };
            }
            const LA = rn.LayoutAnimation;
            if (LA && typeof LA.configureNext === "function") {
                const origNext = LA.configureNext;
                LA.configureNext = function (config, onAnimEnd, onAnimErr) {
                    const mult = smoothAnimMult();
                    if (mult !== 1 && settings.smoothAnimationsLayout && config && typeof config === "object") {
                        try {
                            patchHit("smoothAnimations");
                            const effMult = mult === 0 ? 0.01 : mult;
                            const next = Object.assign({}, config);
                            if (typeof next.duration === "number") next.duration = smoothAnimDur(next.duration, effMult);
                            if (next.create) next.create = smoothAnimScaleLayoutPart(next.create, effMult);
                            if (next.update) next.update = smoothAnimScaleLayoutPart(next.update, effMult);
                            if (next.delete) next.delete = smoothAnimScaleLayoutPart(next.delete, effMult);
                            return origNext.call(this, next, onAnimEnd, onAnimErr);
                        } catch (e) { dlog("W", "smoothAnimations.layout", e); }
                    }
                    return origNext.call(this, config, onAnimEnd, onAnimErr);
                };
            }
        } catch (e) { dlog("W", "smoothAnimations", e); }
    }
    function smoothAnimSyncPresets() {
        const mult = smoothAnimMult();
        try {
            for (const entry of smoothAnimState.cfgEntries) smoothAnimApplyEntry(entry, mult);
            for (const de of smoothAnimState.durEntries) {
                if (!de.target) continue;
                const val = smoothAnimDur(de.base, mult);
                try {
                    const desc = Object.getOwnPropertyDescriptor(de.target, de.key);
                    if (desc && desc.configurable) safeDefineProperty(de.target, de.key, {value:val, writable:true, configurable:true, enumerable:desc.enumerable});
                    else if (desc && desc.writable) de.target[de.key] = val;
                } catch (_) { void _; }
            }
        } catch (e) { dlog("W", "smoothAnimations.presets", e); }
    }
    function smoothAnimReanimSync() {
        const reanim = smoothAnimState.reanim || smoothMod(1659);
        const mult = smoothAnimMult();
        if (reanim && typeof reanim === "object") {
            smoothAnimState.reanim = reanim;
            try {
                if (typeof reanim.enableLayoutAnimations === "function") {
                    reanim.enableLayoutAnimations(true);
                }
            } catch (e) { dlog("W", "smoothAnimations.reanim", e); }
        }
        const sv = smoothAnimState.a11ySv || (smoothMod(5313) && smoothMod(5313).accessibilityPreferencesSharedValue);
        if (sv && typeof sv === "object" && "value" in sv) {
            smoothAnimState.a11ySv = sv;
            try {
                const curVal = sv.value;
                if (mult === 0) {
                    if (curVal && typeof curVal === "object") {
                        if (smoothAnimState.a11ySvOrig === undefined) smoothAnimState.a11ySvOrig = !!curVal.reduceMotion;
                        if (!curVal.reduceMotion) sv.value = cloneRecord(curVal, {reduceMotion:true});
                    } else {
                        if (smoothAnimState.a11ySvOrig === undefined) smoothAnimState.a11ySvOrig = !!curVal;
                        sv.value = true;
                    }
                } else if (smoothAnimState.a11ySvOrig !== undefined) {
                    if (curVal && typeof curVal === "object") {
                        sv.value = cloneRecord(curVal, {reduceMotion:!!smoothAnimState.a11ySvOrig});
                    } else {
                        sv.value = smoothAnimState.a11ySvOrig;
                    }
                    smoothAnimState.a11ySvOrig = undefined;
                }
            } catch (_) { void _; }
        }
    }
    function hookSmoothReanimModule(exports) {
        if (!features.smoothAnimations || !exports || typeof exports !== "object") return exports;
        smoothAnimState.reanim = exports;
        later(smoothAnimReanimSync, 0);
        exports = hookSmoothConfigModule(exports);
        if (exports.BaseAnimationBuilder && exports.BaseAnimationBuilder.prototype) {
            const proto = exports.BaseAnimationBuilder.prototype;
            if (!proto.__bettercordSmooth) {
                proto.__bettercordSmooth = true;
                for (const mKey of ["duration", "delay"]) {
                    if (typeof proto[mKey] === "function") {
                        const origMethod = proto[mKey];
                        proto[mKey] = function (ms) {
                            const mult = smoothAnimMult();
                            if (mult !== 1 && typeof ms === "number") {
                                patchHit("smoothAnimations");
                                ms = smoothAnimDur(ms, mult);
                            }
                            return origMethod.call(this, ms);
                        };
                    }
                }
            }
        }
        return hookExport(exports, "useReducedMotion", (orig, self, args) => {
            const res = orig.apply(self, args);
            if (enabled("smoothAnimations") && smoothAnimMult() === 0) { patchHit("smoothAnimations"); return true; }
            return res;
        });
    }
    function smoothAnimScaleSheetResult(res, mult) {
        if (!res || typeof res !== "object" || mult === 1) return res;
        if (typeof res.duration === "number") return cloneRecord(res, {duration:smoothAnimDur(res.duration, mult)});
        if (mult === 0) return {duration:1};
        return smoothAnimScaleSpringConfig(res, mult);
    }
    function hookSmoothBottomSheetModule(exports) {
        if (!features.smoothAnimations || !exports || typeof exports !== "object") return exports;
        for (const key of ["useBottomSheetTimingConfigs", "useBottomSheetSpringConfigs", "getKeyboardAnimationConfigs"]) {
            if (typeof exports[key] !== "function" || exports[key].__workletHash || exports[key].__initData) continue;
            exports = hookExport(exports, key, (orig, self, args) => {
                const res = orig.apply(self, args);
                const mult = smoothAnimMult();
                if (mult === 1) return res;
                patchHit("smoothAnimations");
                return smoothAnimScaleSheetResult(res, mult);
            });
        }
        return exports;
    }
    function smoothAnimWrapSpec(spec) {
        if (!spec || typeof spec !== "object" || !spec.config || typeof spec.config !== "object") return spec;
        const baseAnim = spec.animation;
        const base = Object.assign({}, spec.config);
        const clone = Object.assign({}, spec);
        try {
            if ("animation" in spec) {
                safeDefineProperty(clone, "animation", {
                    enumerable:true,
                    configurable:true,
                    get:() => smoothAnimMult() === 0 ? "timing" : baseAnim
                });
            }
            safeDefineProperty(clone, "config", {
                enumerable:true,
                configurable:true,
                get:() => {
                    const mult = smoothAnimMult();
                    if (mult === 1) return base;
                    patchHit("smoothAnimations");
                    if (mult === 0) return {duration:1};
                    return smoothAnimScaleSpringConfig(base, mult);
                }
            });
            return clone;
        } catch (_) { return spec; }
    }
    function smoothAnimWrapPresetObj(preset) {
        if (!preset || typeof preset !== "object" || !preset.transitionSpec || typeof preset.transitionSpec !== "object") return preset;
        const ts = Object.assign({}, preset.transitionSpec);
        if (ts.open) ts.open = smoothAnimWrapSpec(ts.open);
        if (ts.close) ts.close = smoothAnimWrapSpec(ts.close);
        return cloneRecord(preset, {transitionSpec:ts});
    }
    function hookSmoothTransitionModule(exports) {
        if (!features.smoothAnimations || !exports || typeof exports !== "object") return exports;
        if (exports.TransitionPresets && typeof exports.TransitionPresets === "object") {
            const tp = Object.assign({}, exports.TransitionPresets);
            for (const k of Object.keys(tp)) tp[k] = smoothAnimWrapPresetObj(tp[k]);
            exports = replaceValue(exports, "TransitionPresets", tp);
        }
        if (exports.TransitionSpecs && typeof exports.TransitionSpecs === "object") {
            const ts = Object.assign({}, exports.TransitionSpecs);
            for (const k of Object.keys(ts)) ts[k] = smoothAnimWrapSpec(ts[k]);
            exports = replaceValue(exports, "TransitionSpecs", ts);
        }
        for (const k of Object.keys(exports)) {
            const val = exports[k];
            if (val && typeof val === "object" && val.transitionSpec) exports = replaceValue(exports, k, smoothAnimWrapPresetObj(val));
        }
        return exports;
    }
    function hookSmoothA11yModule(exports) {
        if (!features.smoothAnimations || !exports || typeof exports !== "object") return exports;
        const store = exports.default || exports;
        if (!store || (typeof store !== "object" && typeof store !== "function")) return exports;
        smoothAnimState.a11y = store;
        try {
            const target = "useReducedMotion" in store ? store : null;
            if (target) {
                let proto = target, desc = null;
                while (proto && !desc) { desc = Object.getOwnPropertyDescriptor(proto, "useReducedMotion"); proto = Object.getPrototypeOf(proto); }
                if (desc && desc.configurable !== false) {
                    const origGet = desc.get, origVal = desc.value;
                    safeDefineProperty(store, "useReducedMotion", {
                        enumerable:true,
                        configurable:true,
                        get:() => {
                            if (enabled("smoothAnimations") && smoothAnimMult() === 0) { patchHit("smoothAnimations"); return true; }
                            return origGet ? origGet.call(store) : origVal;
                        }
                    });
                }
            }
        } catch (e) { dlog("W", "smoothAnimations.a11y", e); }
        return exports;
    }
    function smoothAnimSync() {
        instrumentSmoothAnimations(RN || smoothMod(19));
        smoothAnimSyncPresets();
        smoothAnimReanimSync();
        try { if (smoothAnimState.a11y && typeof smoothAnimState.a11y.emitChange === "function") smoothAnimState.a11y.emitChange(); } catch (_) { void _; }
    }
    const SMOOTH_ANIM_PRESETS = [
        ["0", "Instant (0x)", "Zero-delay transitions for maximum responsiveness.", 12323, "SpeedometerIcon"],
        ["0.25", "Turbo (0.25x)", "Ultra-snappy 4x speed across sheets, drawers, and screens.", 12323, "SpeedometerIcon"],
        ["0.5", "Snappy (0.5x)", "Twice as fast while keeping smooth visual feedback.", 18032, "SparklesIcon"],
        ["0.75", "Balanced (0.75x)", "Slightly faster and crisper than stock Discord.", 17143, "FullscreenEnterIcon"],
        ["1", "Normal (1x)", "Stock Discord animation speed.", 5975, "CircleInformationIcon"],
        ["1.25", "Silky (1.25x)", "Gentle, slightly slower fluid transitions.", 13564, "ImagesIcon"],
        ["1.5", "Relaxed (1.5x)", "Extra-smooth, unhurried motion across UI transitions.", 13564, "ImagesIcon"]
    ];
    function SmoothAnimationsSettings() {
        useSettings("smoothAnimations");
        useLanguage();
        const animRef = React.useRef(null);
        const [animState, setAnimState] = React.useState(false);
        const ui = reviewUI();
        if (!React || !RN) return null;
        if (!animRef.current && RN.Animated && RN.Animated.Value) animRef.current = new RN.Animated.Value(0);
        const animVal = animRef.current;
        smoothAnimSync();
        const on = enabled("smoothAnimations"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Row = ui.TableRow;
        const curScale = settings.smoothAnimationsScale || "0.5";
        const curPreset = SMOOTH_ANIM_PRESETS.find(p => p[0] === curScale) || SMOOTH_ANIM_PRESETS[2];
        const pickPreset = val => {
            haptic("SELECTION");
            if (!enabled("smoothAnimations") && val !== "1") setSetting("smoothAnimations", true);
            setSetting("smoothAnimationsScale", val);
            smoothAnimSync();
        };
        const runPreview = () => {
            if (!animVal || !RN.Animated || typeof RN.Animated.timing !== "function") return;
            haptic("SELECTION");
            const next = !animState;
            setAnimState(next);
            RN.Animated.timing(animVal, {toValue:next ? 1 : 0, duration:450, useNativeDriver:false}).start();
        };
        const barWidth = animVal && typeof animVal.interpolate === "function"
            ? animVal.interpolate({inputRange:[0, 1], outputRange:["12%", "100%"]})
            : "12%";
        return settingsBody(ui, [
            statusCard("hero",
                on ? tr("{label} active across sheets, drawers, and lists", {label:tr(curPreset[1])}) : tr("Off — tap any speed preset below or enable the switch"),
                {title:on ? tr("Animation speed & smoothness") : tr("Animation speed (Off)"), IconComponent:bcIcon(18032, "SparklesIcon"), accent:on}),
            el(Group, {key:"speed", title:tr("Animation speed")},
                SMOOTH_ANIM_PRESETS.map(([val, label, desc, iconId, iconName]) => {
                    const selected = curScale === val;
                    return Row ? el(Row, {
                        key:val,
                        label:(selected ? "\u2713 " : "") + tr(label),
                        subLabel:tr(desc),
                        icon:rowIcon(iconId, iconName),
                        onPress:() => pickPreset(val)
                    }) : null;
                })),
            el(Group, {key:"preview", title:tr("Live Preview")},
                Row ? el(Row, {key:"test", label:tr("Test animation speed"),
                    subLabel:tr("Tap to animate the bar below at {speed} speed.", {speed:on ? curScale + "x" : "1x"}),
                    icon:rowIcon(12323, "SpeedometerIcon"), onPress:runPreview}) : null,
                animVal && RN.Animated && RN.Animated.View ? el(RN.View, {key:"track", style:{paddingHorizontal:16, paddingBottom:14, paddingTop:4}},
                    el(RN.View, {style:{height:8, borderRadius:4, backgroundColor:"#4e50584d", overflow:"hidden"}},
                        el(RN.Animated.View, {style:{height:8, borderRadius:4, backgroundColor:"#5865f2", width:barWidth}}))) : null),
            el(Group, {key:"opts", title:tr("Options")},
                el(Row, {key:"quick", label:tr("Quick preset"), subLabel:tr("Tap to switch speed & feel together"), icon:rowIcon(18032, "SparklesIcon")}),
                el(RN.View, {key:"quickChips", style:{flexDirection:"row", flexWrap:"wrap", gap:6, paddingHorizontal:16, paddingBottom:10}},
                    [["0","crisp","Instant"],["0.5","spring","Snappy Spring"],["0.7","crisp","Crisp 0.7x"],["1","spring","Balanced"],["1.25","spring","Silky"]].map(([sc, fl, lbl]) => {
                        const active = curScale === sc && (settings.smoothAnimationsFeel || "spring") === fl;
                        return el(RN.TouchableOpacity, {key:lbl, onPress:() => { haptic("SELECTION"); setSetting("smoothAnimations", true); setSetting("smoothAnimationsScale", sc); setSetting("smoothAnimationsFeel", fl); },
                            style:{paddingHorizontal:12, paddingVertical:8, minHeight:40, justifyContent:"center", borderRadius:16, backgroundColor:active ? "#5865f2" : "#4e50584d"}},
                            el(RN.Text, {style:{fontSize:12, fontWeight:"600", color:active ? "#ffffff" : "#f2f3f5"}}, tr(lbl)));
                    })),
                switchRow(Switch, "smoothAnimationsLayout", "Scale layout & list animations", "Applies speed scaling to expanding cards, lists, and sheets.", rowIcon(17143, "FullscreenEnterIcon")),
                el(Row, {key:"feel", label:tr("Motion feel"), subLabel:settings.smoothAnimationsFeel === "crisp" ? tr("Crisp ease-out (zero bounce)") : tr("Snappy spring (subtle settle)"),
                    icon:rowIcon(18032, "SparklesIcon"), onPress:() => { haptic("SELECTION"); setSetting("smoothAnimationsFeel", settings.smoothAnimationsFeel === "crisp" ? "spring" : "crisp"); }})),
            resetFeatureRow(ui, {smoothAnimationsScale:"0.5", smoothAnimationsLayout:true, smoothAnimationsFeel:"spring"}),
            footnote("note", "Natively scales Reanimated 4 UI-thread worklets (sheets, drawers, modals, springs), CSS transitions, RN Animated, and screen push/pop transitions live without restarting (0x also enables Reduced Motion). System dialogs and keyboard IME still follow Android Animator duration scale.")
        ].filter(Boolean));
    }

    // 79. Chat & Channel Exporter (chatExport): exports cached, full-history, or date-range messages to TXT/HTML.
    function chatExportEscapeHtml(s) {
        return String(s || "").replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
    }
    function chatExportParseDateMs(str, endOfDay) {
        const s = String(str || "").trim();
        if (!/^\d{4}-\d{2}-\d{2}$/.test(s)) return NaN;
        const ms = Date.parse(s + (endOfDay ? "T23:59:59.999Z" : "T00:00:00.000Z"));
        return Number.isFinite(ms) ? ms : NaN;
    }
    function chatExportSleep(ms) {
        return new Promise(resolve => { if (typeof global.setTimeout === "function") global.setTimeout(resolve, ms); else resolve(); });
    }
    async function chatExportFetchHistory(channelId, fromMs, toMs) {
        const http = inspectedExport(1287, "HTTP");
        if (!http || typeof http.get !== "function") return [];
        const collected = [];
        let before = undefined;
        for (let page = 0; page < 50 && collected.length < 5000; page++) {
            const query = {limit:100};
            if (before) query.before = before;
            let resp;
            try {
                resp = await http.get({url:"/channels/" + channelId + "/messages", query});
            } catch (e) {
                if (e && e.status === 429) {
                    const wait = Math.min(10000, Math.max(500, Number(e.body && e.body.retry_after || 1.5) * 1000));
                    await chatExportSleep(wait);
                    continue;
                }
                break;
            }
            const batch = resp && Array.isArray(resp.body) ? resp.body : [];
            if (!batch.length) break;
            let hitBeforeFrom = false;
            for (let i = 0; i < batch.length; i++) {
                const m = batch[i];
                const ts = m && m.timestamp ? Date.parse(m.timestamp) : NaN;
                if (Number.isFinite(fromMs) && Number.isFinite(ts) && ts < fromMs) { hitBeforeFrom = true; continue; }
                if (Number.isFinite(toMs) && Number.isFinite(ts) && ts > toMs) continue;
                collected.push(m);
            }
            before = batch[batch.length - 1] && batch[batch.length - 1].id;
            if (!before || batch.length < 100 || hitBeforeFrom) break;
            await chatExportSleep(350);
        }
        return collected.reverse();
    }
    function chatExportDeliver(ui, arr, channelId, channelName) {
        if (!arr.length) { reviewToast(ui, "No messages matched export filter", bcIcon(8104, "WarningIcon")); return; }
        patchHit("chatExport");
        const fmt = settings.chatExportFormat === "html" ? "html" : "txt";
        const safeName = String(channelName || channelId || "chat").replace(/[^a-zA-Z0-9._-]+/g, "_");
        let out = "";
        if (fmt === "html") {
            const rows = arr.map(m => {
                const who = chatExportEscapeHtml(m && m.author && (m.author.globalName || m.author.username) || "User");
                const ts = chatExportEscapeHtml(m && m.timestamp ? new Date(m.timestamp).toLocaleString() : "");
                const body = chatExportEscapeHtml(m && m.content || "");
                return `<div class="msg"><span class="who">${who}</span> <span class="ts">${ts}</span><div>${body}</div></div>`;
            }).join("\n");
            out = `<!doctype html><html><head><meta charset="utf-8"><title>${chatExportEscapeHtml(safeName)}</title><style>body{background:#1e1f22;color:#f2f3f5;font-family:sans-serif;padding:16px}.msg{margin:8px 0;padding:8px 12px;background:#2b2d31;border-radius:8px}.who{font-weight:700;color:#fff}.ts{font-size:12px;color:#949ba4}</style></head><body><h2>#${chatExportEscapeHtml(safeName)}</h2>${rows}</body></html>`;
        } else {
            out = arr.map(m => {
                const who = (m && m.author && (m.author.globalName || m.author.username)) || "User";
                const ts = m && m.timestamp ? new Date(m.timestamp).toISOString() : "";
                return `[${ts}] ${who}: ${m && m.content || ""}`;
            }).join("\n");
        }
        try {
            if (RN && RN.Share && typeof RN.Share.share === "function") {
                Promise.resolve(RN.Share.share({title:safeName + "." + fmt, message:out})).then(
                    () => reviewToast(ui, tr("Exported {n} messages ({fmt})", {n:arr.length, fmt:fmt.toUpperCase()}), bcIcon(5973, "DownloadIcon")),
                    err => { if (!pickerCancelled(err)) reviewToast(ui, tr("Could not export chat"), bcIcon(8104, "WarningIcon")); }
                );
            } else {
                const clip = ui.clipboard || (RN && RN.Clipboard);
                if (clip && clip.setString) clip.setString(out);
                reviewToast(ui, tr("Exported {n} messages ({fmt})", {n:arr.length, fmt:fmt.toUpperCase()}), bcIcon(5973, "DownloadIcon"));
            }
        } catch (e) { dlog("W", "chatExport", e); }
    }
    function chatExportRun(channelId, channelName, overrideScope) {
        const ui = reviewUI();
        const scope = overrideScope || settings.chatExportScope || "cached";
        if (scope === "cached") {
            const store = inspectedExport(6168, "default");
            const col = store && typeof store.getMessages === "function" ? store.getMessages(channelId) : null;
            const arr = col && typeof col.toArray === "function" ? col.toArray() : (Array.isArray(col) ? col : []);
            chatExportDeliver(ui, arr, channelId, channelName);
            return;
        }
        const fromMs = scope === "range" ? chatExportParseDateMs(settings.chatExportFrom, false) : NaN;
        const toMs = scope === "range" ? chatExportParseDateMs(settings.chatExportTo, true) : NaN;
        if (scope === "range" && !Number.isFinite(fromMs) && !Number.isFinite(toMs)) {
            reviewToast(ui, "Set a From or To date in Chat Exporter settings first", bcIcon(8104, "WarningIcon"));
            return;
        }
        reviewToast(ui, tr("Fetching message history\u2026"), bcIcon(5973, "DownloadIcon"));
        chatExportFetchHistory(channelId, fromMs, toMs).then(arr => chatExportDeliver(ui, arr, channelId, channelName))
            .catch(e => { dlog("W", "chatExport", e); reviewToast(ui, "Failed to fetch chat history", bcIcon(8104, "WarningIcon")); });
    }
    const chatExportChannelSheet = sheetInnerHook((tree, props) => {
        if (!enabled("chatExport") || !React || !tree) return tree;
        const ch = (props && (props.channel || props.thread)) || null;
        const cid = ch && ch.id ? String(ch.id) : (props && props.channelId ? String(props.channelId) : "");
        if (!cid) return tree;
        const fmt = settings.chatExportFormat === "html" ? "HTML" : "TXT";
        const cname = ch && ch.name;
        return sheetAddRow(tree, props, "bettercord-chat-export", tr("Export chat ({fmt})", {fmt}),
            bcIcon(5973, "DownloadIcon"), () => openSimpleSheet("bettercord-export-mode", tr("Export chat ({fmt})", {fmt}), [
                {label:tr("Cached messages (instant)"), IconComponent:bcIcon(5973, "DownloadIcon"), onPress:() => chatExportRun(cid, cname, "cached")},
                {label:tr("Full chat history (up to 5,000)"), IconComponent:bcIcon(5973, "DownloadIcon"), onPress:() => chatExportRun(cid, cname, "full")},
                {label:tr("Date range ({from} - {to})", {from:settings.chatExportFrom || "...", to:settings.chatExportTo || "..."}), IconComponent:bcIcon(5980, "ClockIcon"), onPress:() => chatExportRun(cid, cname, "range")}
            ]), "ChannelLongPress-" + cid);
    });
    function ChatExportPreview(props) {
        useSettings("chatExport");
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        const fmt = (settings.chatExportFormat || "txt").toUpperCase();
        return el(RN.View, {key:"preview", style:[k.card, {padding:12, borderRadius:12, borderWidth:1, gap:8}]},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                el(RN.Text, {style:[s.name, {fontSize:14}]}, "#general \u00b7 " + fmt),
                el(RN.View, {style:[k.pill, {paddingHorizontal:8, paddingVertical:3, borderRadius:999}]},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, props.on ? tr("Ready") : tr("Preview")))),
            el(RN.Text, {style:[s.muted, {fontFamily:"monospace", fontSize:12}]},
                fmt === "HTML" ? "<div class=\"msg\">Alex: GG tonight!</div>" : "[2026-12-02 19:40] Alex: GG tonight!"));
    }
    function ChatExportSettings() {
        useSettings("chatExport");
        useLanguage();
        const [fromDraft, setFromDraft] = React.useState(settings.chatExportFrom || "");
        const [toDraft, setToDraft] = React.useState(settings.chatExportTo || "");
        React.useEffect(() => {
            setFromDraft(settings.chatExportFrom || "");
            setToDraft(settings.chatExportTo || "");
        }, [settings.chatExportFrom, settings.chatExportTo]);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("chatExport"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const setDays = days => () => {
            const now = new Date(), start = new Date(now.getTime() - days * 86400000);
            const fmtD = d => d.toISOString().slice(0, 10);
            const f = fmtD(start), t = fmtD(now);
            setFromDraft(f); setToDraft(t);
            setSetting("chatExportScope", "range");
            setSetting("chatExportFrom", f);
            setSetting("chatExportTo", t);
            haptic("SELECTION");
        };
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5973, "DownloadIcon"), "chatExport"),
            el(ChatExportPreview, {key:"preview", on}),
            radioGroup(ui, "fmt", "Export format", "chatExportFormat", on, [
                ["txt", "Plain text (.txt)", "Lightweight timestamped transcript easy to paste anywhere."],
                ["html", "Styled HTML (.html)", "Self-contained dark-mode page readable in any browser."]
            ]),
            radioGroup(ui, "scope", "Default export scope", "chatExportScope", on, [
                ["cached", "Cached messages (instant)", "Exports messages already loaded in memory."],
                ["full", "Full chat history (up to 5,000)", "Paginates Discord message history safely with rate-limit pacing."],
                ["range", "Date range (From - To)", "Exports only messages between the dates configured below."]
            ]),
            el(Group, {key:"dates", title:tr("Date range filter (YYYY-MM-DD)")},
                Row ? el(Row, {key:"d1", label:tr("Last 24 hours"), icon:rowIcon(5980, "ClockIcon"), onPress:setDays(1)}) : null,
                Row ? el(Row, {key:"d7", label:tr("Last 7 days"), icon:rowIcon(5980, "ClockIcon"), onPress:setDays(7)}) : null,
                Row ? el(Row, {key:"d30", label:tr("Last 30 days"), icon:rowIcon(5980, "ClockIcon"), onPress:setDays(30)}) : null,
                (ui.TextInput || RN.TextInput) ? el(RN.View, {key:"rng-in", style:{paddingHorizontal:14, paddingVertical:10, gap:8}},
                    ui.TextInput ? el(ui.TextInput, {value:fromDraft, onChange:t => setFromDraft(String(t || "")), label:tr("From date"), placeholder:"2026-01-01"}) : null,
                    ui.TextInput ? el(ui.TextInput, {value:toDraft, onChange:t => setToDraft(String(t || "")), label:tr("To date"), placeholder:"2026-12-31"}) : null) : null,
                actionRow(ui, "save-rng", "Save date range", "Applies this From/To filter for Date range exports.", () => {
                    setSetting("chatExportFrom", fromDraft.trim());
                    setSetting("chatExportTo", toDraft.trim());
                    setSetting("chatExportScope", "range");
                    reviewToast(ui, "Date range saved", bcIcon(7683, "CircleCheckIcon"));
                }, false)),
            footnote("note", "Hold any channel or DM in the list and tap Export chat to pick Cached, Full history, or Date range.")
        ].filter(Boolean));
    }

    // 80. Clean Username Display (cleanUsernames): strips clan tags and decorative flair in chat & profiles.
    const cleanUsernamesErrAt = new Map();
    function cleanUsernamesLogErr(key, err) {
        try {
            const now = Date.now(), prev = cleanUsernamesErrAt.get(key) || 0;
            if (now - prev < 30000) return;
            cleanUsernamesErrAt.set(key, now);
            if (cleanUsernamesErrAt.size > 20) cleanUsernamesErrAt.clear();
            dlog("E", "cleanUsernames", key + ": " + dlogText(err));
        } catch (_) { void _; }
    }
    function cleanUsernamesRow(message) {
        if (!message || typeof message !== "object") return message;
        try {
            const next = stripRowCosmetics(message, {
                decorations: false,
                tags: !!settings.cleanUsernamesTags,
                styles: false
            });
            if (!next) return message;
            patchHit("cleanUsernames");
            return next;
        } catch (e) {
            cleanUsernamesLogErr("row", e);
            return message;
        }
    }
    function cleanUsernamesPrimaryInfo(orig, self, args) {
        if (typeof orig !== "function") return null;
        const tree = orig.apply(self, args);
        const stripTags = enabled("cleanUsernames") && !!settings.cleanUsernamesTags;
        const stripFonts = enabled("hideCosmetics") && !!settings.hideCosmeticsDisplayNameFonts;
        if ((!stripTags && !stripFonts) || !React || typeof React.cloneElement !== "function" || !tree) return tree;
        patchHit(stripTags ? "cleanUsernames" : "hideCosmetics");
        const isEl = typeof React.isValidElement === "function" ? React.isValidElement : null;
        const strip = node => {
            if (!node || typeof node !== "object") return node;
            if (Array.isArray(node)) return node.map(strip);
            if (isEl && !isEl(node)) return node;
            const p = node.props;
            if (p && typeof p === "object") {
                let patch = null;
                if (stripTags && (p.clanTag || p.primaryGuild || p.guildTag || p.tag)) {
                    patch = cloneRecord(patch || {}, {clanTag:null, primaryGuild:null, guildTag:null, tag:null});
                }
                if (stripFonts && (p.pendingDisplayNameStyles || p.effectDisplayType)) {
                    patch = cloneRecord(patch || {}, {pendingDisplayNameStyles:null, effectDisplayType:null});
                }
                if (patch) return React.cloneElement(node, patch);
                if (p.children) {
                    const next = strip(p.children);
                    if (next !== p.children) return React.cloneElement(node, null, next);
                }
            }
            return node;
        };
        try {
            return strip(tree);
        } catch (e) {
            cleanUsernamesLogErr("primaryInfo", e);
            return tree;
        }
    }
    function CleanUsernamesPreview(props) {
        useSettings("cleanUsernames");
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        const clean = !!props.on && !!settings.cleanUsernamesTags;
        return el(RN.View, {key:"preview", style:[k.card, {padding:12, borderRadius:12, borderWidth:1, gap:6}]},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                el(RN.Text, {style:[s.name, {fontSize:14}]}, "Alex"),
                !clean ? el(RN.View, {style:{backgroundColor:"#5865f233", paddingHorizontal:6, paddingVertical:2, borderRadius:4}},
                    el(RN.Text, {style:{color:"#949cf7", fontSize:12, fontWeight:"700"}}, "CLAN")) : null,
                el(RN.Text, {style:s.muted}, tr("Today at 7:42 PM"))),
            el(RN.Text, {style:s.text}, clean ? tr("No noisy clan tags or decorative flair.") : tr("Showing server clan tag beside username.")));
    }
    function CleanUsernamesSettings() {
        useSettings("cleanUsernames");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("cleanUsernames"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(12436, "UserIcon"), "cleanUsernames"),
            el(CleanUsernamesPreview, {key:"preview", on}),
            el(Group, {key:"opts", title:tr("What to clean")},
                switchRow(Switch, "cleanUsernamesTags", "Hide server & clan tags", "Removes [TAG] guild badges next to names in chat and profiles.", rowIcon(12436, "UserIcon")),
                switchRow(Switch, "cleanUsernamesFlair", "Hide decorative nameplates", "Clears distracting username gradient and nameplate flair in chat.", rowIcon(18032, "SparklesIcon"))),
            footnote("note", "Only affects how usernames look on your device.")
        ].filter(Boolean));
    }

    // 81. Local Friend Nicknames (localNicknames) & 82. User Local Timezones (userTimezones).
    const userMapCache = new Map();
    function parseUserMapSetting(raw) {
        const str = String(raw || "{}");
        if (userMapCache.has(str)) return userMapCache.get(str);
        let parsed = {};
        try {
            const obj = JSON.parse(str);
            if (obj && typeof obj === "object" && !Array.isArray(obj)) parsed = obj;
        } catch (_) { void _; }
        if (userMapCache.size >= 8) userMapCache.clear();
        userMapCache.set(str, parsed);
        return parsed;
    }
    function saveUserMapEntry(settingKey, userId, val) {
        if (!userId) return;
        const map = cloneRecord(parseUserMapSetting(settings[settingKey]), {});
        if (!val) delete map[userId];
        else {
            const keys = Object.keys(map);
            if (keys.length >= 200 && !owns(map, userId)) delete map[keys[0]];
            map[userId] = String(val).slice(0, 64);
        }
        setSetting(settingKey, JSON.stringify(map));
    }
    function resolveBettercordUser(userId) {
        const uid = String(userId || "").trim();
        const us = userStore || inspectedExport(1389, "default");
        const u = uid && us && typeof us.getUser === "function" ? us.getUser(uid) : null;
        const gname = u && String(u.globalName || u.global_name || "").trim();
        const uname = u && String(u.username || "").trim();
        const title = gname || uname || (uid ? "User " + uid.slice(-4) : "User");
        const handle = uname ? ("@" + uname) : "";
        return {id:uid, title, handle};
    }
    function openBettercordUserPicker(titleText, onPick) {
        const ui = reviewUI();
        const cs = channelStore || inspectedExport(5093, "default");
        const rels = inspectedExport(5186, "default");
        const seen = new Set(), items = [];
        const addUid = uid => {
            const id = String(uid || "").trim();
            if (!id || seen.has(id) || items.length >= 40) return;
            seen.add(id);
            const info = resolveBettercordUser(id);
            items.push({id, title:info.title, handle:info.handle || id});
        };
        try {
            const dms = cs && typeof cs.getSortedPrivateChannels === "function" ? cs.getSortedPrivateChannels() : [];
            if (Array.isArray(dms)) {
                dms.slice(0, 40).forEach(ch => {
                    const recs = (ch && Array.isArray(ch.recipients) && ch.recipients) || (ch && Array.isArray(ch.rawRecipients) && ch.rawRecipients.map(r => r && r.id)) || [];
                    recs.forEach(addUid);
                });
            }
        } catch (_) { void _; }
        try {
            const fids = rels && typeof rels.getFriendIDs === "function" ? rels.getFriendIDs() : [];
            if (Array.isArray(fids)) fids.slice(0, 40).forEach(addUid);
        } catch (_) { void _; }
        const opts = items.length ? items.map(it => ({
            label:it.title + (it.handle && it.handle !== it.title ? " (" + it.handle + ")" : ""),
            IconComponent:bcIcon(12436, "UserIcon"),
            onPress:() => { hideReviewSheet(ui, "BettercordUserPicker"); onPick(it.id, it.title); }
        })) : [{
            label:tr("No recent DMs or friends cached yet"),
            IconComponent:bcIcon(8104, "WarningIcon"),
            onPress:() => hideReviewSheet(ui, "BettercordUserPicker")
        }];
        openSimpleSheet("BettercordUserPicker", titleText || tr("Pick DM or friend"), opts);
    }
    function openBettercordChannelPicker(titleText, onPick, skipIds) {
        const ui = reviewUI();
        const cs = channelStore || inspectedExport(5093, "default"), gs = inspectedExport(5115, "default");
        const skip = new Set(Array.isArray(skipIds) ? skipIds : []);
        const seen = new Set(), opts = [];
        const pushCh = (ch, subPrefix) => {
            if (!ch || !ch.id || opts.length >= 40) return;
            const cid = String(ch.id);
            if (seen.has(cid) || skip.has(cid)) return;
            seen.add(cid);
            const g = ch.guild_id && gs && typeof gs.getGuild === "function" ? gs.getGuild(ch.guild_id) : null;
            let label = ch.name ? "#" + ch.name : "";
            if (!label && Array.isArray(ch.recipients) && ch.recipients[0]) {
                label = ch.recipients.map(r => resolveBettercordUser(r).title).join(", ");
            }
            if (!label) label = "Channel " + cid.slice(-4);
            const ctx = g && g.name ? g.name : (subPrefix || tr("Direct Message"));
            opts.push({
                label:label + " \u00b7 " + ctx,
                IconComponent:bcIcon(9891, "StarIcon"),
                onPress:() => { hideReviewSheet(ui, "BettercordChannelPicker"); onPick(cid, label); }
            });
        };
        try {
            const dms = cs && typeof cs.getSortedPrivateChannels === "function" ? cs.getSortedPrivateChannels() : [];
            if (Array.isArray(dms)) dms.slice(0, 20).forEach(ch => pushCh(ch, tr("Direct Message")));
        } catch (_) { void _; }
        try {
            const guilds = gs && typeof gs.getGuilds === "function" ? Object.values(gs.getGuilds() || {}) : [];
            for (let i = 0; i < guilds.length && opts.length < 40; i++) {
                const g = guilds[i];
                if (!g || !g.id || !cs || typeof cs.getMutableGuildChannelsForGuild !== "function") continue;
                const gchs = Object.values(cs.getMutableGuildChannelsForGuild(g.id) || {});
                gchs.filter(c => c && (c.type === 0 || c.type === 5 || c.type === 2)).slice(0, 6).forEach(c => pushCh(c, g.name));
            }
        } catch (_) { void _; }
        if (!opts.length) {
            opts.push({label:tr("Open a channel or DM first, then retry"), IconComponent:bcIcon(8104, "WarningIcon"), onPress:() => hideReviewSheet(ui, "BettercordChannelPicker")});
        }
        openSimpleSheet("BettercordChannelPicker", titleText || tr("Pick channel or DM"), opts);
    }
    function timezoneOffsetMinutes(tz, nowMs) {
        const raw = String(tz || "").trim().replace(/\u2212/g, "-");
        if (!raw) return null;
        const m = /^(?:UTC|GMT)(?:([+-])(\d+)(?::(\d{2})|(\.\d+))?)?$/i.exec(raw);
        if (m) {
            const sign = m[1] === "-" ? -1 : 1;
            const hrs = m[2] ? Number(m[2]) + (m[4] ? Number(m[4]) : 0) : 0;
            const mins = m[3] ? Number(m[3]) : 0;
            return sign * Math.round(hrs * 60 + mins);
        }
        try {
            const d = new Date(nowMs || Date.now());
            const parts = new Intl.DateTimeFormat("en-US", {
                timeZone:raw, year:"numeric", month:"2-digit", day:"2-digit",
                hour:"2-digit", minute:"2-digit", second:"2-digit", hour12:false
            }).formatToParts(d);
            const getP = tp => { const p = parts.find(x => x.type === tp); return p ? Number(p.value) : 0; };
            let hh = getP("hour"); if (hh === 24) hh = 0;
            const utcTarget = Date.UTC(getP("year"), getP("month") - 1, getP("day"), hh, getP("minute"), getP("second"));
            const utcNow = Date.UTC(d.getUTCFullYear(), d.getUTCMonth(), d.getUTCDate(), d.getUTCHours(), d.getUTCMinutes(), d.getUTCSeconds());
            return Math.round((utcTarget - utcNow) / 60000);
        } catch (_) { return null; }
    }
    function formatTimezoneDiff(tz, shortOnly) {
        const nowMs = Date.now();
        const targetOff = timezoneOffsetMinutes(tz, nowMs);
        if (targetOff === null) return "";
        const localOff = -new Date(nowMs).getTimezoneOffset();
        const diff = targetOff - localOff;
        if (diff === 0) return shortOnly ? "" : tr("Same as you");
        const abs = Math.abs(diff), h = Math.floor(abs / 60), min = abs % 60;
        const mag = h + "h" + (min ? " " + min + "m" : "");
        const signed = (diff > 0 ? "+" : "-") + mag;
        if (shortOnly) return signed;
        return diff > 0 ? tr("{diff} ahead", {diff:signed}) : tr("{diff} behind", {diff:signed});
    }
    const tzFormatters = new Map(), tzMinuteCache = {min:-1, vals:new Map()};
    function formatUserTimezone(tz) {
        if (!tz) return "";
        const raw = String(tz).trim(), h24 = !!settings.userTimezones24h;
        const nowMs = Date.now(), minBucket = Math.floor(nowMs / 60000);
        if (tzMinuteCache.min !== minBucket) { tzMinuteCache.min = minBucket; tzMinuteCache.vals.clear(); }
        const cacheKey = raw + "|" + (h24 ? 1 : 0);
        if (tzMinuteCache.vals.has(cacheKey)) return tzMinuteCache.vals.get(cacheKey);
        let out = "";
        try {
            const norm = raw.replace(/\u2212/g, "-");
            const m = /^(?:UTC|GMT)(?:([+-])(\d+)(?::(\d{2})|(\.\d+))?)?$/i.exec(norm);
            if (m) {
                const sign = m[1] === "-" ? -1 : 1;
                const hrs = m[2] ? Number(m[2]) + (m[4] ? Number(m[4]) : 0) : 0;
                const mins = m[3] ? Number(m[3]) : 0;
                const offMin = sign * Math.round(hrs * 60 + mins);
                const d = new Date(nowMs + offMin * 60000);
                let h = d.getUTCHours(), min = d.getUTCMinutes();
                const mm = (min < 10 ? "0" : "") + min;
                if (h24) out = (h < 10 ? "0" : "") + h + ":" + mm;
                else { const ampm = h >= 12 ? "PM" : "AM"; h = h % 12 || 12; out = h + ":" + mm + " " + ampm; }
            } else {
                let fmt = tzFormatters.get(cacheKey);
                if (!fmt) {
                    fmt = new Intl.DateTimeFormat(undefined, {timeZone:raw, hour:"2-digit", minute:"2-digit", hour12:!h24});
                    if (tzFormatters.size >= 64) tzFormatters.delete(tzFormatters.keys().next().value);
                    tzFormatters.set(cacheKey, fmt);
                }
                out = fmt.format(new Date(nowMs));
            }
        } catch (_) { out = ""; }
        if (tzMinuteCache.vals.size >= 64) tzMinuteCache.vals.delete(tzMinuteCache.vals.keys().next().value);
        tzMinuteCache.vals.set(cacheKey, out);
        return out;
    }
    const FULL_UTC_TIMEZONES = [
        "UTC-12", "UTC-11", "UTC-10", "UTC-9.5", "UTC-9", "UTC-8", "UTC-7", "UTC-6", "UTC-5", "UTC-4", "UTC-3.5", "UTC-3", "UTC-2", "UTC-1",
        "UTC+0", "UTC+1", "UTC+2", "UTC+3", "UTC+3.5", "UTC+4", "UTC+4.5", "UTC+5", "UTC+5.5", "UTC+5.75", "UTC+6", "UTC+6.5", "UTC+7",
        "UTC+8", "UTC+8.75", "UTC+9", "UTC+9.5", "UTC+10", "UTC+10.5", "UTC+11", "UTC+12", "UTC+12.75", "UTC+13", "UTC+13.75", "UTC+14"
    ];
    const CURATED_IANA_TIMEZONES = [
        "America/Los_Angeles", "America/Denver", "America/Chicago", "America/New_York", "America/Toronto", "America/Sao_Paulo", "America/Mexico_City", "America/Argentina/Buenos_Aires",
        "Europe/London", "Europe/Dublin", "Europe/Lisbon", "Europe/Paris", "Europe/Berlin", "Europe/Madrid", "Europe/Rome", "Europe/Amsterdam", "Europe/Warsaw", "Europe/Athens", "Europe/Istanbul", "Europe/Moscow",
        "Africa/Cairo", "Africa/Johannesburg", "Africa/Lagos", "Asia/Dubai", "Asia/Tehran", "Asia/Karachi", "Asia/Kolkata", "Asia/Kathmandu", "Asia/Dhaka", "Asia/Bangkok", "Asia/Jakarta",
        "Asia/Singapore", "Asia/Shanghai", "Asia/Hong_Kong", "Asia/Taipei", "Asia/Seoul", "Asia/Tokyo", "Australia/Perth", "Australia/Adelaide", "Australia/Sydney", "Pacific/Auckland", "Pacific/Honolulu"
    ];
    let ALL_TIMEZONES_CACHE = null;
    function allTimezonesList() {
        if (ALL_TIMEZONES_CACHE) return ALL_TIMEZONES_CACHE;
        let iana = CURATED_IANA_TIMEZONES;
        try {
            if (typeof Intl === "object" && typeof Intl.supportedValuesOf === "function") {
                const list = Intl.supportedValuesOf("timeZone");
                if (Array.isArray(list) && list.length > 20) iana = list;
            }
        } catch (_) { void _; }
        ALL_TIMEZONES_CACHE = FULL_UTC_TIMEZONES.concat(iana);
        return ALL_TIMEZONES_CACHE;
    }
    const COMMON_TIMEZONES = FULL_UTC_TIMEZONES;
    const POPULAR_TIMEZONES = ["UTC+0", "America/New_York", "America/Chicago", "America/Denver", "America/Los_Angeles", "America/Sao_Paulo", "Europe/London", "Europe/Paris", "Europe/Berlin", "Asia/Dubai", "Asia/Kolkata", "Asia/Singapore", "Asia/Tokyo", "Asia/Seoul", "Australia/Sydney", "Pacific/Auckland"];
    const TZ_PICKER_SHEET = "bettercord-tz-pick";
    function TimezonePickerSheet(props) {
        useLanguage();
        const ui = reviewUI();
        const [query, setQuery] = React.useState("");
        const [region, setRegion] = React.useState("popular");
        const allZones = React.useMemo(() => allTimezonesList(), []);
        const filtered = React.useMemo(() => {
            const q = query.trim().toLowerCase();
            if (q) {
                const out = [];
                for (let i = 0; i < allZones.length && out.length < 80; i++) {
                    if (allZones[i].toLowerCase().indexOf(q) >= 0) out.push(allZones[i]);
                }
                return out;
            }
            if (region === "popular") return POPULAR_TIMEZONES.concat(FULL_UTC_TIMEZONES.filter(u => POPULAR_TIMEZONES.indexOf(u) < 0)).slice(0, 40);
            if (region === "utc") return FULL_UTC_TIMEZONES;
            if (region === "americas") return allZones.filter(z => /^America\//.test(z)).slice(0, 80);
            if (region === "europe") return allZones.filter(z => /^Europe\//.test(z)).slice(0, 80);
            if (region === "asia") return allZones.filter(z => /^(?:Asia|Australia|Pacific)\//.test(z)).slice(0, 80);
            return allZones.slice(0, 80);
        }, [query, region, allZones]);
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Press = RN.Pressable || RN.View, Scroll = RN.ScrollView || RN.View;
        const Sheet = ui.BottomSheet || ui.ActionSheet || RN.View;
        const curTz = parseUserMapSetting(settings.userTimezonesMap)[props.userId] || "";
        const regions = [["popular", tr("Popular")], ["utc", "UTC"], ["americas", tr("Americas")], ["europe", tr("Europe")], ["asia", tr("Asia/Pacific")], ["all", tr("All")]];
        return el(Sheet, {
            header:ui.Header ? el(ui.Header, {
                title:tr("Timezone for {name}", {name:props.label || props.userId}),
                trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, TZ_PICKER_SHEET)}) : null
            }) : null,
            scrollable:true
        }, el(RN.View, {style:{paddingHorizontal:14, paddingBottom:20, gap:10}},
            ui.Header ? null : el(RN.Text, {style:{color:"#ffffff", fontSize:17, fontWeight:"700"}}, tr("Timezone for {name}", {name:props.label || props.userId})),
            ui.TextInput ? el(ui.TextInput, {value:query, onChange:t => setQuery(String(t || "")), placeholder:tr("Search city, region, or UTC offset (e.g. Tokyo, UTC-5)..."), autoCorrect:false, autoCapitalize:"none"}) :
                el(RN.TextInput, {value:query, onChangeText:t => setQuery(String(t || "")), placeholder:tr("Search timezone..."), placeholderTextColor:"#949ba4", style:{backgroundColor:"#1e1f22", color:"#f2f3f5", paddingHorizontal:12, paddingVertical:10, borderRadius:10, fontSize:14}}),
            el(Scroll, {horizontal:true, showsHorizontalScrollIndicator:false, contentContainerStyle:{flexDirection:"row", gap:6}},
                regions.map(([rk, rl]) => el(Press, {
                    key:"tzr-" + rk, onPress:() => setRegion(rk),
                    style:{paddingHorizontal:11, paddingVertical:6, borderRadius:14, backgroundColor:region === rk ? "#5865F2" : "rgba(255,255,255,0.06)", borderWidth:1, borderColor:region === rk ? "#5865F2" : "rgba(255,255,255,0.1)"}
                }, el(RN.Text, {style:{color:region === rk ? "#ffffff" : "#dbdee1", fontSize:12, fontWeight:region === rk ? "700" : "600"}}, rl)))),
            curTz ? el(Press, {onPress:() => {
                saveUserMapEntry("userTimezonesMap", props.userId, "");
                hideReviewSheet(ui, TZ_PICKER_SHEET);
                reviewToast(ui, "Timezone cleared", bcIcon(5980, "ClockIcon"));
            }, style:{paddingVertical:10, paddingHorizontal:12, borderRadius:10, backgroundColor:"rgba(242,63,67,0.16)", alignItems:"center"}},
                el(RN.Text, {style:{color:"#f23f43", fontWeight:"700", fontSize:13}}, tr("Clear timezone ({tz})", {tz:curTz}))) : null,
            el(Group, {title:tr("Matching timezones ({n})", {n:filtered.length})},
                filtered.map(tz => {
                    const nowStr = formatUserTimezone(tz) || "";
                    const diffStr = formatTimezoneDiff(tz, false);
                    const sub = nowStr ? (diffStr ? tr("Local time: {time}", {time:nowStr}) + " \u00b7 " + diffStr : tr("Local time: {time}", {time:nowStr})) : diffStr || undefined;
                    const active = curTz === tz;
                    const pick = () => {
                        saveUserMapEntry("userTimezonesMap", props.userId, tz);
                        hideReviewSheet(ui, TZ_PICKER_SHEET);
                        reviewToast(ui, tr("Saved timezone {tz}", {tz}), bcIcon(5980, "ClockIcon"));
                    };
                    return Row ? el(Row, {key:tz, label:(active ? "\u2713 " : "") + tz, subLabel:sub, icon:rowIcon(5980, "ClockIcon"), onPress:pick}) :
                        el(Press, {key:tz, onPress:pick, style:{paddingVertical:9, borderBottomWidth:1, borderBottomColor:"rgba(255,255,255,0.06)", flexDirection:"row", justifyContent:"space-between"}},
                            el(RN.Text, {style:{color:active ? "#8ea1ff" : "#f2f3f5", fontSize:14, fontWeight:active ? "700" : "400"}}, tz),
                            el(RN.Text, {style:{color:"#949ba4", fontSize:12}}, sub || nowStr));
                }))));
    }
    function promptTimezoneSheet(userId, label) {
        const ui = reviewUI();
        if (typeof ui.showSheet === "function" && React && RN) {
            try { ui.showSheet({key:TZ_PICKER_SHEET, content:el(TimezonePickerSheet, {userId, label}), stackingBehavior:"stack"}); return; }
            catch (_) { void _; }
        }
        const opts = [{label:tr("Clear timezone"), isDestructive:true, onPress:() => {
            saveUserMapEntry("userTimezonesMap", userId, "");
            reviewToast(ui, "Timezone cleared", bcIcon(5980, "ClockIcon"));
        }}].concat(COMMON_TIMEZONES.slice(0, 24).map(tz => ({
            label:tz + " (" + formatUserTimezone(tz) + ")",
            onPress:() => {
                saveUserMapEntry("userTimezonesMap", userId, tz);
                reviewToast(ui, tr("Saved timezone {tz}", {tz}), bcIcon(5980, "ClockIcon"));
            }
        })));
        openSimpleSheet(TZ_PICKER_SHEET, tr("Timezone for {name}", {name:label || userId}), opts);
    }
    function userTimezonesProfileRow(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0];
        if (!enabled("userTimezones") || !React || !RN || !props) return tree;
        if (enabled("betterProfile") && settings.betterProfileShowBadges !== false) return tree;
        try {
            const uid = String(props.userId || (props.user && props.user.id) || "");
            if (!uid) return tree;
            const tzRaw = parseUserMapSetting(settings.userTimezonesMap)[uid] || "";
            const nowStr = tzRaw ? formatUserTimezone(tzRaw) : "";
            const diffStr = tzRaw && settings.userTimezonesShowDiff !== false ? formatTimezoneDiff(tzRaw, false) : "";
            const label = (props.user && (props.user.globalName || props.user.username)) || uid;
            patchHit("userTimezones");
            const Press = RN.Pressable || RN.View;
            const badgeText = nowStr ? (diffStr ? tr("Local: {time} ({diff})", {time:nowStr, diff:diffStr}) : tr("Local time: {time} ({tz})", {time:nowStr, tz:tzRaw})) : tr("Set local timezone");
            const badge = el(RN.View, {key:"bc-prof-tz", style:{paddingHorizontal:14, paddingVertical:4}},
                el(Press, {accessibilityRole:"button", onPress:() => promptTimezoneSheet(uid, label),
                    style:{alignSelf:"flex-start", flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10, paddingVertical:5, borderRadius:10, backgroundColor:"#2b2d31", borderWidth:1, borderColor:"rgba(255,255,255,0.08)"}},
                    el(bcIcon(5980, "ClockIcon"), {size:"xs", color:"#c9cdfb"}),
                    el(RN.Text, {style:{color:"#f2f3f5", fontSize:12, fontWeight:"600"}}, badgeText)));
            return el(RN.View, {key:"bc-prof-tz-wrap"}, tree, badge);
        } catch (_) { return tree; }
    }
    const NICK_EDITOR_SHEET = "bettercord-nick-pick";
    function NicknameEditorSheet(props) {
        useLanguage();
        const ui = reviewUI();
        const cur = parseUserMapSetting(settings.localNicknamesMap)[props.userId] || "";
        const [draft, setDraft] = React.useState(cur);
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const Sheet = ui.ActionSheet || ui.BottomSheet || RN.View;
        const baseName = props.label || props.userId;
        const presets = [baseName + " (alt)", "Bestie", "VIP", "Teammate"];
        const commit = val => {
            const clean = String(val || "").trim().slice(0, 48);
            saveUserMapEntry("localNicknamesMap", props.userId, clean);
            hideReviewSheet(ui, NICK_EDITOR_SHEET);
            reviewToast(ui, clean ? tr("Nickname set: {name}", {name:clean}) : "Nickname removed", bcIcon(10051, "PencilIcon"));
        };
        return el(Sheet, {
            header:ui.Header ? el(ui.Header, {
                title:tr("Local nickname for {name}", {name:baseName}),
                trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, NICK_EDITOR_SHEET)}) : null
            }) : null,
            scrollable:true
        }, el(RN.View, {style:{paddingHorizontal:16, paddingBottom:20, gap:10}},
            ui.TextInput ? el(ui.TextInput, {value:draft, onChange:t => setDraft(String(t || "")), label:tr("Custom nickname"), placeholder:tr("Type any custom nickname..."), maxLength:48}) :
                el(RN.TextInput, {value:draft, onChangeText:t => setDraft(String(t || "")), placeholder:tr("Type any custom nickname..."), placeholderTextColor:"#949ba4", maxLength:48, style:{backgroundColor:"#1e1f22", color:"#f2f3f5", paddingHorizontal:12, paddingVertical:10, borderRadius:10, fontSize:14}}),
            el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}},
                presets.map(p => el(Press, {
                    key:"np-" + p, onPress:() => setDraft(p),
                    style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:draft === p ? "rgba(88,101,242,0.28)" : "rgba(255,255,255,0.06)", borderWidth:1, borderColor:draft === p ? "#5865F2" : "rgba(255,255,255,0.12)"}
                }, el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"600"}}, p)))),
            el(RN.View, {style:{flexDirection:"row", gap:8}},
                el(Press, {disabled:!draft.trim(), onPress:() => commit(draft),
                    style:{flex:1, alignItems:"center", paddingVertical:10, borderRadius:10, backgroundColor:"#5865F2", opacity:draft.trim() ? 1 : 0.45}},
                    el(RN.Text, {style:{color:"#ffffff", fontWeight:"700", fontSize:13}}, tr("Save Nickname"))),
                cur ? el(Press, {onPress:() => commit(""),
                    style:{paddingHorizontal:14, alignItems:"center", justifyContent:"center", paddingVertical:10, borderRadius:10, backgroundColor:"rgba(242,63,67,0.18)"}},
                    el(RN.Text, {style:{color:"#f23f43", fontWeight:"700", fontSize:13}}, tr("Remove"))) : null)));
    }
    function promptNicknameSheet(userId, fallbackName) {
        const ui = reviewUI();
        if (typeof ui.showSheet === "function" && React && RN) {
            try { ui.showSheet({key:NICK_EDITOR_SHEET, content:el(NicknameEditorSheet, {userId, label:fallbackName}), stackingBehavior:"stack"}); return; }
            catch (_) { void _; }
        }
        const cur = parseUserMapSetting(settings.localNicknamesMap)[userId] || "";
        const presets = [fallbackName ? fallbackName + " (alt)" : "Friend", "VIP", "Teammate"];
        const opts = cur ? [{label:tr("Remove nickname ({name})", {name:cur}), isDestructive:true, onPress:() => {
            saveUserMapEntry("localNicknamesMap", userId, "");
            reviewToast(ui, "Nickname removed", bcIcon(10051, "PencilIcon"));
        }}] : [];
        presets.forEach(p => opts.push({label:tr("Quick set: {name}", {name:p}), onPress:() => {
            saveUserMapEntry("localNicknamesMap", userId, p);
            reviewToast(ui, tr("Nickname set: {name}", {name:p}), bcIcon(10051, "PencilIcon"));
        }}));
        openSimpleSheet(NICK_EDITOR_SHEET, tr("Local nickname for {name}", {name:fallbackName || userId}), opts);
    }
    function msgAuthorId(message, raw) {
        return String((raw && ((raw.author && raw.author.id) || raw.authorId || raw.author_id)) || (message && message.authorId) || "");
    }
    function localNicknamesRow(message, raw) {
        if (!message || typeof message.username !== "string") return message;
        const uid = msgAuthorId(message, raw);
        if (!uid) return message;
        const nick = parseUserMapSetting(settings.localNicknamesMap)[uid];
        if (!nick) return message;
        const nextName = (message.username.charCodeAt(0) === 64 ? "@" : "") + nick;
        if (message.username === nextName) return message;
        patchHit("localNicknames");
        return cloneRecord(message, {username:nextName});
    }
    function userTimezonesRow(message, raw) {
        if (!message || typeof message.username !== "string") return message;
        const uid = msgAuthorId(message, raw);
        if (!uid) return message;
        const tzRaw = parseUserMapSetting(settings.userTimezonesMap)[uid];
        const tzStr = tzRaw ? formatUserTimezone(tzRaw) : "";
        if (!tzStr) return message;
        const diffShort = settings.userTimezonesChatDiff ? formatTimezoneDiff(tzRaw, true) : "";
        const suffix = " \u00b7 " + tzStr + (diffShort ? " (" + diffShort + ")" : "");
        const shown = message.username.trim();
        if (!shown || shown.indexOf(suffix) >= 0) return message;
        patchHit("userTimezones");
        return cloneRecord(message, {username:shown + suffix});
    }
    function localNicknamesMsgSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], author = props && props.message && props.message.author;
        if (!enabled("localNicknames") || !React || !tree || !author || !author.id) return tree;
        return sheetAddRow(tree, props, "bettercord-local-nick", tr("Set local nickname"), bcIcon(10051, "PencilIcon"), () => {
            patchHit("localNicknames");
            promptNicknameSheet(author.id, author.globalName || author.username);
        });
    }
    function localNicknamesProfileMenu(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], uid = props && (props.userId || (props.user && props.user.id));
        if (!enabled("localNicknames") || !React || !tree || !uid) return tree;
        return profileMenuAddItem(tree, "bcLocalNick", tr("Set local nickname"), () => {
            patchHit("localNicknames");
            promptNicknameSheet(uid, props.user && (props.user.globalName || props.user.username));
        });
    }
    function userTimezonesMsgSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], author = props && props.message && props.message.author;
        if (!enabled("userTimezones") || !React || !tree || !author || !author.id) return tree;
        return sheetAddRow(tree, props, "bettercord-user-tz", tr("Set user timezone"), bcIcon(5980, "ClockIcon"), () => {
            patchHit("userTimezones");
            promptTimezoneSheet(author.id, author.globalName || author.username);
        });
    }
    function userTimezonesProfileMenu(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], uid = props && (props.userId || (props.user && props.user.id));
        if (!enabled("userTimezones") || !React || !tree || !uid) return tree;
        return profileMenuAddItem(tree, "bcUserTz", tr("Set user timezone"), () => {
            patchHit("userTimezones");
            promptTimezoneSheet(uid, props.user && (props.user.globalName || props.user.username));
        });
    }
    function LocalNicknamesPreview(props) {
        useSettings("localNicknames");
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        return el(RN.View, {key:"preview", style:[k.card, {padding:12, borderRadius:12, borderWidth:1, gap:4}]},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                el(RN.Text, {style:[s.name, {fontSize:14}]}, props.on ? "Alex (Bestie)" : "xX_Alex99_Xx"),
                el(RN.Text, {style:s.muted}, tr("Today at 7:45 PM"))),
            el(RN.Text, {style:s.text}, tr("Private local nicknames show only on your device.")));
    }
    function LocalNicknamesSettings() {
        useSettings("localNicknames");
        useLanguage();
        const [uid, setUid] = React.useState(""), [nick, setNick] = React.useState("");
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("localNicknames"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const map = parseUserMapSetting(settings.localNicknamesMap);
        const entries = Object.keys(map);
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(10051, "PencilIcon"), "localNicknames"),
            el(LocalNicknamesPreview, {key:"preview", on}),
            el(Group, {key:"add", title:tr("Add local nickname")},
                Row ? el(Row, {key:"ln-pick-user", label:tr("Pick DM or friend..."), subLabel:tr("Choose someone from your friends or DMs to set a custom nickname"),
                    icon:rowIcon(12436, "UserIcon"), arrow:true, onPress:() => openBettercordUserPicker(tr("Pick contact for nickname"), (pickedId, name) => promptNicknameSheet(pickedId, name))}) : null,
                el(RN.View, {style:{paddingHorizontal:12, paddingVertical:8, gap:8}},
                    inputWithButton(ui, "nick-in", {value:uid, label:tr("User ID"), placeholder:"123456789012345678"}, t => setUid(String(t || "")), tr("Set"), () => {
                        if (/^\d{15,21}$/.test(uid.trim()) && nick.trim()) {
                            saveUserMapEntry("localNicknamesMap", uid.trim(), nick.trim());
                            setUid(""); setNick("");
                        }
                    }),
                    ui.TextInput ? el(ui.TextInput, {value:nick, onChange:t => setNick(String(t || "")), label:tr("Nickname"), placeholder:"Bestie"}) : null)),
            entries.length ? el(Group, {key:"list", title:tr("Saved nicknames ({n})", {n:entries.length})},
                entries.map(id => {
                    const info = resolveBettercordUser(id);
                    const sub = (info.title !== ("User " + id.slice(-4)) ? info.title + (info.handle ? " (" + info.handle + ")" : "") + " \u00b7 " : "") + id;
                    return Row ? el(Row, {key:"ln:" + id, label:map[id], subLabel:sub, icon:rowIcon(10051, "PencilIcon"),
                        onPress:() => openSimpleSheet("BettercordNickRow", map[id], [
                            {label:tr("Edit nickname"), IconComponent:bcIcon(10051, "PencilIcon"), onPress:() => {
                                hideReviewSheet(ui, "BettercordNickRow");
                                promptNicknameSheet(id, info.title);
                            }},
                            {label:tr("Remove nickname"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => {
                                hideReviewSheet(ui, "BettercordNickRow");
                                saveUserMapEntry("localNicknamesMap", id, "");
                                reviewToast(ui, "Nickname removed", bcIcon(10051, "PencilIcon"));
                            }}
                        ])}) : null;
                })) : null,
            footnote("note", "Pick any contact above or hold a message/profile to set a custom nickname. Tap any saved row to edit or remove it.")
        ].filter(Boolean));
    }
    function UserTimezonesPreview(props) {
        useSettings("userTimezones");
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        const sample = formatUserTimezone("UTC+2") || "21:45";
        const diff = settings.userTimezonesChatDiff ? formatTimezoneDiff("UTC+2", true) : "";
        return el(RN.View, {key:"preview", style:[k.card, {padding:12, borderRadius:12, borderWidth:1, gap:4}]},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                el(RN.Text, {style:[s.name, {fontSize:14}]}, "Alex" + (props.on ? " \u00b7 " + sample + (diff ? " (" + diff + ")" : "") : "")),
                el(RN.Text, {style:s.muted}, tr("Today at 7:45 PM"))),
            el(RN.Text, {style:s.text}, tr("See contacts' local clock right beside their name.")));
    }
    function UserTimezonesSettings() {
        useSettings("userTimezones");
        useLanguage();
        const [, setClockTick] = React.useState(0);
        React.useEffect(() => {
            if (typeof global.setInterval !== "function") return undefined;
            const id = global.setInterval(() => setClockTick(t => t + 1), 10000);
            return () => { if (typeof global.clearInterval === "function") global.clearInterval(id); };
        }, []);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("userTimezones"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Row = ui.TableRow;
        const map = parseUserMapSetting(settings.userTimezonesMap);
        const entries = Object.keys(map);
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5980, "ClockIcon"), "userTimezones"),
            el(UserTimezonesPreview, {key:"preview", on}),
            el(Group, {key:"opts", title:tr("Display")},
                switchRow(Switch, "userTimezones24h", "Use 24-hour clock", "Show local time in 24-hour format (14:30 vs 2:30 PM).", rowIcon(5980, "ClockIcon")),
                switchRow(Switch, "userTimezonesShowDiff", "Show time difference on profiles", "Shows how many hours ahead or behind you each person is.", rowIcon(5980, "ClockIcon")),
                switchRow(Switch, "userTimezonesChatDiff", "Show offset badge in chat", "Appends (+Xh / -Xh) right next to their clock in chat headers.", rowIcon(6796, "ChatIcon"))),
            el(Group, {key:"actions", title:tr("Contacts & Timezones")},
                Row ? el(Row, {key:"tz-pick-user", label:tr("Pick DM or friend..."), subLabel:tr("Assign a timezone from your friends or recent DMs"),
                    icon:rowIcon(12436, "UserIcon"), arrow:true, onPress:() => openBettercordUserPicker(tr("Pick contact for timezone"), (pickedId, name) => promptTimezoneSheet(pickedId, name))}) : null,
                (Row && entries.length > 0) ? actionRow(ui, "tz-clear-all", tr("Clear all timezones ({n})", {n:entries.length}), tr("Removes every saved contact timezone from this device."), () => {
                    setSetting("userTimezonesMap", "");
                    reviewToast(ui, tr("Cleared all timezones"), bcIcon(5978, "TrashIcon"));
                }, false, true, rowIcon(5978, "TrashIcon")) : null),
            entries.length ? el(Group, {key:"list", title:tr("Saved timezones ({n})", {n:entries.length})},
                entries.map(id => {
                    const info = resolveBettercordUser(id);
                    const tzVal = map[id];
                    const nowStr = formatUserTimezone(tzVal);
                    const diff = formatTimezoneDiff(tzVal, false);
                    const sub = (info.handle ? info.handle + " \u00b7 " : "") + tzVal + " \u00b7 " + nowStr + (diff ? " \u00b7 " + diff : "");
                    return Row ? el(Row, {key:"tz:" + id, label:info.title, subLabel:sub, icon:rowIcon(5980, "ClockIcon"),
                        onPress:() => openSimpleSheet("BettercordTzRow", info.title, [
                            {label:tr("Change timezone"), IconComponent:bcIcon(5980, "ClockIcon"), onPress:() => {
                                hideReviewSheet(ui, "BettercordTzRow");
                                promptTimezoneSheet(id, info.title);
                            }},
                            {label:tr("Remove timezone"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => {
                                hideReviewSheet(ui, "BettercordTzRow");
                                saveUserMapEntry("userTimezonesMap", id, "");
                            }}
                        ])}) : null;
                })) : null,
            footnote("note", "Pick any contact above or open a profile/message menu to set a timezone.")
        ].filter(Boolean));
    }

    // 83. Confirm Leaving Group DMs (guardLeaveGroup): intercepts closePrivateChannel (#8134) for Group DMs (type 3).
    let guardLeaveGroupBypassId = null;
    function guardLeaveGroupClose(orig, self, args) {
        if (!enabled("guardLeaveGroup") || !args.length) return orig.apply(self, args);
        const channelId = args[0];
        if (guardLeaveGroupBypassId && guardLeaveGroupBypassId === channelId) {
            guardLeaveGroupBypassId = null;
            return orig.apply(self, args);
        }
        let channel = null;
        try {
            const store = channelStore || inspectedExport(5093, "default");
            channel = store && typeof store.getChannel === "function" ? store.getChannel(channelId) : null;
        } catch (_) { channel = null; }
        if (!channel || channel.type !== 3) return orig.apply(self, args);
        if (RN && RN.Alert && typeof RN.Alert.alert === "function") {
            patchHit("guardLeaveGroup");
            const groupName = channel.name || (Array.isArray(channel.recipients) && channel.recipients.length ? tr("{count} members", {count:channel.recipients.length + 1}) : tr("this group DM"));
            const memberCount = Array.isArray(channel.recipients) ? channel.recipients.length + 1 : 0;
            const msg = memberCount > 0 && channel.name
                ? tr("Are you sure you want to leave {name} ({count} members)?", {name:groupName, count:memberCount})
                : tr("Are you sure you want to leave {name}?", {name:groupName});
            RN.Alert.alert(tr("Leave Group DM"), msg, [
                {text:tr("Cancel"), style:"cancel"},
                {text:tr("Leave"), style:"destructive", onPress:() => {
                    guardLeaveGroupBypassId = channelId;
                    try { orig.apply(self, args); } finally { if (guardLeaveGroupBypassId === channelId) guardLeaveGroupBypassId = null; }
                }}
            ]);
            return Promise.resolve();
        }
        return orig.apply(self, args);
    }

    // 84. Prevent AFK Voice Disconnect (noBandwidthKick): disables CallIdleManager (#20194) + CampInDmExperiment (#20195).
    function noBandwidthKickHook(exports) {
        if (!exports || !exports.default) return exports;
        const mgr = exports.default;
        const block = (orig, self, args) => {
            if (!enabled("noBandwidthKick")) return orig.apply(self, args);
            patchHit("noBandwidthKick");
            return undefined;
        };
        ["_initialize", "initialize"].forEach(m => {
            if (typeof mgr[m] === "function") exports = replaceValue(exports, "default", hookExport(exports.default, m, block));
        });
        return exports;
    }
    function noBandwidthKickExpHook(exports) {
        if (!exports || typeof exports.shouldDisableCallIdleDisconnect !== "function") return exports;
        return hookExport(exports, "shouldDisableCallIdleDisconnect", (orig, self, args) => {
            if (!enabled("noBandwidthKick")) return orig.apply(self, args);
            patchHit("noBandwidthKick");
            return true;
        });
    }

    // 85. Message Reminders (messageReminders): local scheduled reminders on messages with 1-tap jump.
    const messageRemindersState = {timer:null, dispatcher:null};
    function messageRemindersParse() {
        try {
            const arr = JSON.parse(String(settings.messageRemindersList || "[]"));
            return Array.isArray(arr) ? arr.filter(r => r && r.id && r.channelId && r.dueAt) : [];
        } catch (_) { return []; }
    }
    function messageRemindersSave(arr) {
        setSetting("messageRemindersList", JSON.stringify(arr.slice(0, 50)));
        messageRemindersSyncTimer(arr);
    }
    function messageRemindersSyncTimer(listArg) {
        const list = Array.isArray(listArg) ? listArg : messageRemindersParse();
        const hasPending = enabled("messageReminders") && list.some(r => !r.fired);
        if (hasPending && !messageRemindersState.timer) {
            messageRemindersState.timer = (global.setInterval || setInterval)(() => {
                try {
                    if (!enabled("messageReminders")) { messageRemindersSyncTimer([]); return; }
                    messageRemindersCheck();
                } catch (e) { dlog("W", "messageReminders", e); }
            }, 30000);
        } else if (!hasPending && messageRemindersState.timer) {
            if (global.clearInterval) global.clearInterval(messageRemindersState.timer);
            messageRemindersState.timer = null;
        }
    }
    function messageRemindersJump(r) {
        const go = inspectedExport(1099, "transitionTo");
        if (typeof go === "function" && r && r.channelId) go("/channels/" + (r.guildId || "@me") + "/" + r.channelId + "/" + r.id);
    }
    function messageRemindersSnooze(id, mins) {
        const next = messageRemindersParse().map(r => r.id === id ? cloneRecord(r, {dueAt:Date.now() + mins * 60000, fired:false}) : r);
        messageRemindersSave(next);
        reviewToast(reviewUI(), tr("Snoozed for {n} min", {n:mins}), bcIcon(5980, "ClockIcon"));
    }
    function messageRemindersCheck() {
        if (!enabled("messageReminders") || !isAppActive()) return;
        const now = Date.now(), list = messageRemindersParse();
        const due = list.filter(r => r.dueAt <= now && !r.fired);
        if (!due.length) { messageRemindersSyncTimer(list); return; }
        patchHit("messageReminders");
        const next = list.map(r => r.dueAt <= now ? cloneRecord(r, {fired:true}) : r);
        messageRemindersSave(next);
        const ui = reviewUI();
        if (due.length === 1 && RN && RN.Alert && typeof RN.Alert.alert === "function") {
            const r = due[0];
            RN.Alert.alert(tr("Reminder: {author}", {author:r.author || "Message"}), r.preview || "(attachment)", [
                {text:tr("Dismiss"), style:"cancel"},
                {text:tr("Snooze 15m"), onPress:() => messageRemindersSnooze(r.id, 15)},
                {text:tr("Jump to message"), onPress:() => messageRemindersJump(r)}
            ]);
        } else {
            due.forEach(r => reviewToast(ui, tr("Reminder: {author} - {text}", {author:r.author || "Message", text:(r.preview || "").slice(0, 40)}), bcIcon(9269, "BellIcon")));
        }
    }
    function messageRemindersInit(d) {
        if (messageRemindersState.dispatcher || !d || typeof d.subscribe !== "function") return;
        messageRemindersState.dispatcher = d;
        d.subscribe("CONNECTION_OPEN", () => later(messageRemindersCheck, 2000));
        messageRemindersSyncTimer();
    }
    function messageRemindersMsgSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], msg = props && props.message;
        if (!enabled("messageReminders") || !React || !tree || !msg || !msg.id) return tree;
        return sheetAddRow(tree, props, "bettercord-msg-remind", tr("Remind me..."), bcIcon(9269, "BellIcon"), () => {
            patchHit("messageReminders");
            const ui = reviewUI();
            const author = msg.author && (msg.author.globalName || msg.author.username) || "Message";
            const add = mins => () => {
                const list = messageRemindersParse().filter(r => r.id !== msg.id);
                list.unshift({id:String(msg.id), channelId:String(msg.channel_id || props.channel && props.channel.id || ""), guildId:props.channel && props.channel.guild_id ? String(props.channel.guild_id) : "@me", author, preview:String(msg.content || "").slice(0, 80), dueAt:Date.now() + mins * 60000, fired:false});
                messageRemindersSave(list);
                reviewToast(ui, tr("Reminder set for {n} min", {n:mins}), bcIcon(9269, "BellIcon"));
            };
            openSimpleSheet("bettercord-remind-pick", tr("Remind me about this message"), [
                {label:tr("In 15 minutes"), onPress:add(15)},
                {label:tr("In 1 hour"), onPress:add(60)},
                {label:tr("In 3 hours"), onPress:add(180)},
                {label:tr("In 24 hours"), onPress:add(1440)}
            ]);
        });
    }
    function MessageRemindersPreview(props) {
        useSettings("messageReminders");
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        return el(RN.View, {key:"preview", style:[k.card, {padding:12, borderRadius:12, borderWidth:1, gap:4}]},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                el(RN.Text, {style:[s.name, {fontSize:14}]}, tr("Reminder due in 15m")),
                el(RN.View, {style:[k.pill, {paddingHorizontal:8, paddingVertical:3, borderRadius:999}]},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, props.on ? tr("Active") : tr("Preview")))),
            el(RN.Text, {style:s.text}, tr("Hold any message -> Remind me... -> Jump back later.")));
    }
    function MessageRemindersSettings() {
        useSettings("messageReminders");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("messageReminders"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const list = messageRemindersParse();
        const hasFired = list.some(r => r.fired);
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9269, "BellIcon"), "messageReminders"),
            el(MessageRemindersPreview, {key:"preview", on}),
            list.length ? el(Group, {key:"list", title:tr("Scheduled reminders")},
                list.map(r => Row ? el(Row, {key:"rem:" + r.id, label:r.author + ": " + (r.preview || "(attachment)"),
                    subLabel:r.fired ? tr("Due now \u00b7 Tap to jump or clear") : tr("Due at {time}", {time:new Date(r.dueAt).toLocaleTimeString()}),
                    icon:rowIcon(9269, "BellIcon"),
                    onPress:() => openSimpleSheet("bettercord-rem-act", r.author, [
                        {label:tr("Jump to message"), onPress:() => messageRemindersJump(r)},
                        {label:tr("Snooze 15 minutes"), onPress:() => messageRemindersSnooze(r.id, 15)},
                        {label:tr("Snooze 1 hour"), onPress:() => messageRemindersSnooze(r.id, 60)},
                        {label:tr("Delete reminder"), isDestructive:true, onPress:() => messageRemindersSave(list.filter(x => x.id !== r.id))}
                    ])}) : null),
                hasFired ? actionRow(ui, "clear-fired-rem", "Clear completed reminders", "Removes reminders that have already fired.", () => {
                    messageRemindersSave(list.filter(r => !r.fired));
                    reviewToast(ui, "Cleared completed reminders", bcIcon(5978, "TrashIcon"));
                }, false, true, rowIcon(5978, "TrashIcon")) : null) : null,
            footnote("note", "Reminders are stored locally on this device and trigger while Discord is open.")
        ].filter(Boolean));
    }

    // 86. Discord Timestamp Builder (timestampBuilder): build & copy/insert <t:unix:style> tags.
    const TIMESTAMP_STYLES = [
        ["R", "Relative (in 1 hour)"],
        ["t", "Short time (19:45)"],
        ["T", "Long time (19:45:00)"],
        ["d", "Short date (12/02/2026)"],
        ["D", "Long date (December 2, 2026)"],
        ["f", "Short date & time"],
        ["F", "Full date & weekday"]
    ];
    function TimestampBuilderPreview(props) {
        useSettings("timestampBuilder");
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        const style = settings.timestampBuilderStyle || "R";
        const tag = `<t:${Math.floor(Date.now() / 1000) + 3600}:${style}>`;
        return el(RN.View, {key:"preview", style:[k.card, {padding:12, borderRadius:12, borderWidth:1, gap:4}]},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                el(RN.Text, {style:[s.name, {fontSize:14}]}, tag),
                el(RN.View, {style:[k.pill, {paddingHorizontal:8, paddingVertical:3, borderRadius:999}]},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, props.on ? tr("Ready") : tr("Preview")))),
            el(RN.Text, {style:s.text}, tr("Renders as local time for every reader automatically.")));
    }
    function TimestampBuilderSettings() {
        useSettings("timestampBuilder");
        useLanguage();
        const [offsetMins, setOffsetMins] = React.useState(60);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("timestampBuilder"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const style = settings.timestampBuilderStyle || "R";
        const tag = `<t:${Math.floor(Date.now() / 1000) + offsetMins * 60}:${style}>`;
        const copyTag = () => {
            patchHit("timestampBuilder");
            const clip = ui.clipboard || (RN && RN.Clipboard);
            try { if (clip && clip.setString) clip.setString(tag); } catch (_) { void _; }
            haptic("SELECTION");
            reviewToast(ui, tr("Copied {tag}", {tag}), bcIcon(5971, "CopyIcon"));
        };
        const insertTag = () => {
            const chId = betterComposerCurrentChannel();
            if (!chId) { reviewToast(ui, tr("No active channel"), bcIcon(8104, "WarningIcon")); return; }
            const cur = betterComposerReadDraft(chId);
            const next = cur ? (cur.endsWith(" ") || cur.endsWith("\n") ? cur + tag : cur + " " + tag) : tag;
            if (betterComposerWriteDraft(chId, next, {focus:true})) {
                patchHit("timestampBuilder");
                haptic("SELECTION");
                reviewToast(ui, tr("Inserted into composer"), bcIcon(7683, "CircleCheckIcon"));
            }
        };
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5980, "ClockIcon"), "timestampBuilder"),
            el(TimestampBuilderPreview, {key:"preview", on}),
            el(Group, {key:"presets", title:tr("Quick offset")},
                [[0, "Now"], [15, "+15 minutes"], [60, "+1 hour"], [1440, "+1 day"], [10080, "+1 week"]].map(([m, label]) =>
                    Row ? el(Row, {key:"off:" + m, label:(offsetMins === m ? "\u2713 " : "") + tr(label), icon:rowIcon(5980, "ClockIcon"), onPress:() => setOffsetMins(m)}) : null),
                Row ? el(Row, {key:"insert", label:tr("Insert into live chat"), subLabel:tag, icon:rowIcon(10051, "PencilIcon"), onPress:insertTag}) : null,
                Row ? el(Row, {key:"copy", label:tr("Copy timestamp tag"), subLabel:tag, icon:rowIcon(5971, "CopyIcon"), onPress:copyTag}) : null),
            radioGroup(ui, "style", "Timestamp style", "timestampBuilderStyle", on, TIMESTAMP_STYLES.map(([k, desc]) => [k, desc, "<t:unix:" + k + ">"])),
            footnote("note", "Paste any <t:unix:style> tag into Discord chat and everyone sees it in their own local timezone.")
        ].filter(Boolean));
    }

    // 87. Custom Wallpapers (customWallpaper): device upload or URL, live preview, scaling, position, blur, brightness, per-channel or full-UI scope.
    const wpCache = {chRaw:null, chObj:{}, gRaw:null, gObj:{}};
    function customWallpaperChannelsParse() {
        const raw = String(settings.customWallpaperChannels || "{}");
        if (wpCache.chRaw === raw) return wpCache.chObj;
        wpCache.chRaw = raw;
        try {
            const obj = JSON.parse(raw);
            wpCache.chObj = obj && typeof obj === "object" && !Array.isArray(obj) ? obj : {};
        } catch (_) { wpCache.chObj = {}; }
        return wpCache.chObj;
    }
    function customWallpaperGuildsParse() {
        const raw = String(settings.customWallpaperGuilds || "{}");
        if (wpCache.gRaw === raw) return wpCache.gObj;
        wpCache.gRaw = raw;
        try {
            const obj = JSON.parse(raw);
            wpCache.gObj = obj && typeof obj === "object" && !Array.isArray(obj) ? obj : {};
        } catch (_) { wpCache.gObj = {}; }
        return wpCache.gObj;
    }
    function customWallpaperActiveForCurrent() {
        if ((settings.customWallpaperUri || "").trim()) return true;
        const chMap = customWallpaperChannelsParse(), gMap = customWallpaperGuildsParse();
        if (!Object.keys(chMap).length && !Object.keys(gMap).length) return false;
        const cid = selectedChannelId();
        if (!cid) return false;
        let gid = "";
        try {
            const cs = channelStore || inspectedExport(5093, "default");
            const ch = cs && typeof cs.getChannel === "function" ? cs.getChannel(cid) : null;
            gid = ch && ch.guild_id ? String(ch.guild_id) : "";
        } catch (_) { void _; }
        return !!customWallpaperConfigFor(cid, gid);
    }
    function customWallpaperInit(d) {
        if (!d || typeof d.subscribe !== "function" || wpCache.subscribed) return;
        wpCache.subscribed = true;
        try {
            d.subscribe("CHANNEL_SELECT", () => {
                if (!enabled("customWallpaper") || (settings.customWallpaperUri || "").trim()) return;
                if (Object.keys(customWallpaperChannelsParse()).length || Object.keys(customWallpaperGuildsParse()).length) {
                    customThemesApply();
                }
            });
        } catch (_) { void _; }
    }
    function customWallpaperConfigFor(channelId, guildId) {
        const base = {scale:settings.customWallpaperScale || "cover", pos:settings.customWallpaperPos || "center", blur:Number(settings.customWallpaperBlur) || 0, brightness:Number(settings.customWallpaperBrightness) || 70, tint:settings.customWallpaperTint || "none"};
        const chMap = customWallpaperChannelsParse();
        if (channelId && chMap[channelId] && chMap[channelId].uri) {
            return Object.assign({}, base, chMap[channelId], {perChannel:true, perServer:false});
        }
        const gMap = customWallpaperGuildsParse();
        if (guildId && gMap[guildId] && gMap[guildId].uri) {
            return Object.assign({}, base, gMap[guildId], {perChannel:false, perServer:true});
        }
        const uri = (settings.customWallpaperUri || "").trim();
        if (!uri) return null;
        return cloneRecord(base, {uri, perChannel:false, perServer:false});
    }
    const WALLPAPER_TINTS = {
        none:null,
        blurple:"rgba(88, 101, 242, 0.24)",
        midnight:"rgba(11, 16, 33, 0.34)",
        emerald:"rgba(35, 165, 90, 0.20)",
        crimson:"rgba(218, 55, 60, 0.20)",
        rose:"rgba(235, 188, 186, 0.18)"
    };
    function customWallpaperTintColor(tintKey) {
        const key = tintKey || settings.customWallpaperTint || "none";
        if (key === "custom") {
            const hex = typeof settings.customWallpaperTintHex === "string" && /^#[0-9a-fA-F]{6}$/.test(settings.customWallpaperTintHex.trim())
                ? settings.customWallpaperTintHex.trim().toUpperCase() : "#5865F2";
            return hex + "38";
        }
        return WALLPAPER_TINTS[key] || null;
    }
    function customWallpaperThemeSpec() {
        const allUi = settings.customWallpaperScope === "all";
        const isLight = typeof nativeThemeSlot === "function" && nativeThemeSlot() === "light";
        return {
            id:"bettercord-custom-wallpaper",
            name:"Custom Wallpaper",
            authors:"Bettercord",
            rawColors:{},
            semanticColors:allUi ? {
                CHAT_BACKGROUND:["#00000000"], CHANNEL_BACKGROUND_DEFAULT:["#00000000"],
                BACKGROUND_MOBILE_PRIMARY:[isLight ? "#ffffffcc" : "#111214cc"],
                BACKGROUND_MOBILE_SECONDARY:[isLight ? "#f2f3f5e0" : "#111214e0"],
                BACKGROUND_BASE_LOWEST:[isLight ? "#ffffffbf" : "#111214bf"],
                BG_BASE_TERTIARY:[isLight ? "#ebedefd0" : "#111214d0"]
            } : {
                CHAT_BACKGROUND:["#00000000"], CHANNEL_BACKGROUND_DEFAULT:["#00000000"]
            }
        };
    }
    function customWallpaperPosStyle(pos) {
        const base = {position:"absolute", top:0, left:0, right:0, bottom:0, width:"100%", height:"100%"};
        if (pos === "top" || pos === "bottom" || pos === "left" || pos === "right") {
            const over = {position:"absolute", top:-28, left:-28, right:-28, bottom:-28};
            if (pos === "top") return [over, {transform:[{translateY:-20}]}];
            if (pos === "bottom") return [over, {transform:[{translateY:20}]}];
            if (pos === "left") return [over, {transform:[{translateX:-20}]}];
            return [over, {transform:[{translateX:20}]}];
        }
        return base;
    }
    function customWallpaperCleanupUri(oldUri) {
        try {
            if (!oldUri || typeof oldUri !== "string" || !files || typeof files.removeFile !== "function") return;
            const m = /\/(bettercord-wallpaper-[^/?#]+)$/i.exec(oldUri);
            if (!m) return;
            const fname = m[1];
            const stillUsed = settings.customWallpaperUri === oldUri ||
                Object.values(customWallpaperChannelsParse()).some(v => v && v.uri === oldUri) ||
                Object.values(customWallpaperGuildsParse()).some(v => v && v.uri === oldUri);
            if (!stillUsed) {
                Promise.resolve(files.removeFile("documents", fname)).catch(() => {});
                Promise.resolve(files.removeFile("cache", fname)).catch(() => {});
            }
        } catch (_) { void _; }
    }
    function customWallpaperRenderLayer(cfg, tree) {
        try {
            const uri = themeWallpaperUri(cfg.uri) || cfg.uri;
            if (!uri || typeof uri !== "string") return tree;
            const blur = Number.isFinite(Number(cfg.blur)) && Number(cfg.blur) > 0 ? Number(cfg.blur) : 0;
            const bright = Math.max(10, Math.min(100, Number(cfg.brightness) || 70));
            const dimAlpha = Math.max(0, Math.min(0.90, (100 - bright) / 100));
            const tintColor = customWallpaperTintColor(cfg.tint);
            return el(RN.View, {style:THEME_BG_WRAP_STYLE},
                el(RN.Image, {
                    key:uri,
                    pointerEvents:"none",
                    source:themeWallpaperSource(uri) || {uri},
                    resizeMode:cfg.scale || "cover",
                    resizeMethod:"resize",
                    blurRadius:blur,
                    fadeDuration:0,
                    onError:() => {},
                    style:customWallpaperPosStyle(cfg.pos)
                }),
                dimAlpha > 0 ? el(RN.View, {pointerEvents:"none", style:[THEME_BG_LAYER_STYLE, {backgroundColor:"rgba(0,0,0," + dimAlpha.toFixed(2) + ")"}]}) : null,
                tintColor ? el(RN.View, {pointerEvents:"none", style:[THEME_BG_LAYER_STYLE, {backgroundColor:tintColor}]}) : null,
                tree);
        } catch (e) { dlog("W", "customWallpaper.render", e); return tree; }
    }
    const APP_WP_PASSTHROUGH_STYLE = {flex:1};
    // Keep useSettings("customWallpaper") in its own wrapper fiber instead of AppContainer's fiber so
    // AppContainer's own hooks (useRequestGatewaySocket -> useStateFromStores useRef) can never shift slots.
    function CustomWallpaperAppShell(props) {
        useSettings("customWallpaper");
        let cw = null;
        if (enabled("customWallpaper") && settings.customWallpaperScope === "all" && React && RN && RN.Image) {
            try { cw = customWallpaperConfigFor(null, null); } catch (e) { dlog("W", "customWallpaper.app", e); }
        }
        const uri = cw && cw.uri ? (themeWallpaperUri(cw.uri) || cw.uri) : "";
        let layer = null;
        if (uri && typeof uri === "string") {
            try {
                patchHit("customWallpaper");
                const blur = Number.isFinite(Number(cw.blur)) && Number(cw.blur) > 0 ? Number(cw.blur) : 0;
                const bright = Math.max(10, Math.min(100, Number(cw.brightness) || 70));
                const dimAlpha = Math.max(0, Math.min(0.90, (100 - bright) / 100));
                const tintColor = customWallpaperTintColor(cw.tint);
                layer = el(RN.View, {key:"bc-wp-backdrop", pointerEvents:"none", style:THEME_BG_LAYER_STYLE},
                    el(RN.Image, {
                        key:uri,
                        pointerEvents:"none",
                        source:themeWallpaperSource(uri) || {uri},
                        resizeMode:cw.scale || "cover",
                        resizeMethod:"resize",
                        blurRadius:blur,
                        fadeDuration:0,
                        onError:() => {},
                        style:customWallpaperPosStyle(cw.pos)
                    }),
                    dimAlpha > 0 ? el(RN.View, {pointerEvents:"none", style:[THEME_BG_LAYER_STYLE, {backgroundColor:"rgba(0,0,0," + dimAlpha.toFixed(2) + ")"}]}) : null,
                    tintColor ? el(RN.View, {pointerEvents:"none", style:[THEME_BG_LAYER_STYLE, {backgroundColor:tintColor}]}) : null);
            } catch (e) { dlog("W", "customWallpaper.app", e); layer = null; }
        }
        return el(RN.View, {style:layer ? THEME_BG_WRAP_STYLE : APP_WP_PASSTHROUGH_STYLE}, layer, props.children);
    }
    function appWithCustomWallpaper(orig, self, args) {
        const tree = orig.apply(self, args);
        if (!React || !RN || !tree) return tree;
        return el(CustomWallpaperAppShell, null, tree);
    }
    function customWallpaperPickImage(targetId, isGuild) {
        const ui = reviewUI();
        const pick = inspectedExport(11025, "pick"), keep = inspectedExport(11025, "keepLocalCopy"), types = inspectedExport(11025, "types");
        if (typeof pick !== "function" || typeof keep !== "function") {
            reviewToast(ui, "Device image picker unavailable", bcIcon(8104, "WarningIcon"));
            return;
        }
        Promise.resolve().then(() => pick({type:[types && types.images || "image/*"], allowMultiSelection:false, mode:"import"})).then(picked => {
            const file = Array.isArray(picked) ? picked[0] : picked;
            if (!file || typeof file.uri !== "string") return null;
            if (typeof file.size === "number" && file.size > 25 * 1024 * 1024) {
                reviewToast(ui, "Image too large (max 25 MB)", bcIcon(8104, "WarningIcon"));
                return null;
            }
            const mimeMap = {"image/png":".png", "image/webp":".webp", "image/gif":".gif", "image/jpeg":".jpg", "image/jpg":".jpg"};
            const extMatch = String(file.name || "").match(/\.(png|jpe?g|webp|gif)$/i);
            const ext = (extMatch ? extMatch[0] : mimeMap[String(file.type || "").toLowerCase()] || ".png").toLowerCase();
            const tag = targetId ? (isGuild ? "srv-" : "ch-") + targetId : "global";
            const fname = "bettercord-wallpaper-" + tag + "-" + Date.now() + ext;
            const copyTo = dest => Promise.resolve(keep({files:[{uri:file.uri, fileName:fname}], destination:dest})).then(copies => {
                const copy = Array.isArray(copies) ? copies[0] : copies;
                if (!copy || copy.status !== "success" || typeof copy.localUri !== "string") throw new Error("Copy failed");
                return copy.localUri.indexOf("file://") === 0 ? copy.localUri : "file://" + copy.localUri;
            });
            return copyTo("documentDirectory").catch(() => copyTo("cachesDirectory")).then(localUri => {
                if (targetId && isGuild) {
                    const map = customWallpaperGuildsParse(), prev = map[targetId] && map[targetId].uri;
                    const keys = Object.keys(map);
                    if (keys.length >= 50 && !owns(map, targetId)) delete map[keys[0]];
                    map[targetId] = {uri:localUri};
                    setSetting("customWallpaperGuilds", JSON.stringify(map));
                    if (prev && prev !== localUri) customWallpaperCleanupUri(prev);
                    reviewToast(ui, "Server wallpaper saved", bcIcon(6812, "ImageIcon"));
                } else if (targetId) {
                    const map = customWallpaperChannelsParse(), prev = map[targetId] && map[targetId].uri;
                    const keys = Object.keys(map);
                    if (keys.length >= 50 && !owns(map, targetId)) delete map[keys[0]];
                    map[targetId] = {uri:localUri};
                    setSetting("customWallpaperChannels", JSON.stringify(map));
                    if (prev && prev !== localUri) customWallpaperCleanupUri(prev);
                    reviewToast(ui, "Channel wallpaper saved", bcIcon(6812, "ImageIcon"));
                } else {
                    const prev = settings.customWallpaperUri;
                    if (!enabled("customWallpaper")) setSetting("customWallpaper", true);
                    setSetting("customWallpaperUri", localUri);
                    if (prev && prev !== localUri) customWallpaperCleanupUri(prev);
                    reviewToast(ui, "Wallpaper uploaded from device", bcIcon(6812, "ImageIcon"));
                }
            });
        }).catch(err => {
            if (!pickerCancelled(err)) reviewToast(ui, "Could not load wallpaper image", bcIcon(8104, "WarningIcon"));
        });
    }
    function customWallpaperServerMenu(orig, self, args) {
        const items = orig.apply(self, args);
        if (!enabled("customWallpaper") || !Array.isArray(items)) return items;
        const guild = resolveGuildArg(args[0]);
        if (!guild || !guild.id) return items;
        const gid = String(guild.id), hasSrv = !!customWallpaperGuildsParse()[gid];
        return items.concat([{
            label:tr(hasSrv ? "Change or clear server wallpaper" : "Set server wallpaper"),
            IconComponent:bcIcon(6812, "ImageIcon"),
            action:() => {
                const opts = [{label:tr("Upload image from device"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => customWallpaperPickImage(gid, true)}];
                if (hasSrv) opts.push({label:tr("Clear server wallpaper"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => {
                    const map = customWallpaperGuildsParse();
                    const prev = map[gid] && map[gid].uri;
                    delete map[gid];
                    setSetting("customWallpaperGuilds", JSON.stringify(map));
                    if (prev) customWallpaperCleanupUri(prev);
                    reviewToast(reviewUI(), "Server wallpaper cleared", bcIcon(5978, "TrashIcon"));
                }});
                openSimpleSheet("bettercord-srv-wp", guild.name || tr("Server wallpaper"), opts);
            }
        }]);
    }
    const customWallpaperChannelSheet = sheetInnerHook((tree, props) => {
        if (!enabled("customWallpaper") || !React || !tree) return tree;
        const ch = (props && (props.channel || props.thread)) || null;
        const cid = ch && ch.id ? String(ch.id) : (props && props.channelId ? String(props.channelId) : "");
        if (!cid) return tree;
        const hasCh = !!customWallpaperChannelsParse()[cid];
        return sheetAddRow(tree, props, "bettercord-ch-wallpaper", tr(hasCh ? "Change or clear channel wallpaper" : "Set channel wallpaper"),
            bcIcon(6812, "ImageIcon"), () => {
                const opts = [{label:tr("Upload image from device"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => customWallpaperPickImage(cid)}];
                if (hasCh) opts.push({label:tr("Clear channel wallpaper"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => {
                    const map = customWallpaperChannelsParse();
                    const prev = map[cid] && map[cid].uri;
                    delete map[cid];
                    setSetting("customWallpaperChannels", JSON.stringify(map));
                    if (prev) customWallpaperCleanupUri(prev);
                    reviewToast(reviewUI(), "Channel wallpaper cleared", bcIcon(5978, "TrashIcon"));
                }});
                openSimpleSheet("bettercord-ch-wp", tr("Channel wallpaper"), opts);
            }, "ChannelLongPress-" + cid);
    });
    function CustomWallpaperPreview(props) {
        useSettings("customWallpaper");
        const k = usePreviewChrome();
        const uri = (settings.customWallpaperUri || "").trim();
        const bright = Math.max(10, Math.min(100, Number(settings.customWallpaperBrightness) || 70));
        const dimAlpha = Math.max(0, Math.min(0.90, (100 - bright) / 100));
        const blur = Number(settings.customWallpaperBlur) || 0;
        const tintColor = customWallpaperTintColor(settings.customWallpaperTint);
        return el(RN.View, {key:"preview", style:{height:152, borderRadius:14, borderWidth:1, borderColor:"#ffffff24", backgroundColor:"#0e0f12", overflow:"hidden", justifyContent:"space-between"}},
            uri && RN.Image ? el(RN.Image, {key:uri, pointerEvents:"none", source:{uri}, resizeMode:settings.customWallpaperScale || "cover", resizeMethod:"resize", blurRadius:blur, style:customWallpaperPosStyle(settings.customWallpaperPos)}) : null,
            el(RN.View, {pointerEvents:"none", style:{position:"absolute", top:0, left:0, right:0, bottom:0, backgroundColor:"rgba(0,0,0," + dimAlpha.toFixed(2) + ")"}}),
            tintColor ? el(RN.View, {pointerEvents:"none", style:{position:"absolute", top:0, left:0, right:0, bottom:0, backgroundColor:tintColor}}) : null,
            el(RN.View, {style:{paddingHorizontal:12, paddingVertical:8, backgroundColor:"rgba(14,15,18,0.68)", flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                el(RN.Text, {style:{color:"#ffffff", fontWeight:"700", fontSize:13}}, uri ? "#general" : tr("No wallpaper selected")),
                el(RN.View, {style:[k.pill, {paddingHorizontal:9, paddingVertical:3, borderRadius:999}]},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, props.on ? tr("Active") : tr("Preview")))),
            el(RN.View, {style:{margin:10, paddingHorizontal:10, paddingVertical:8, borderRadius:12, backgroundColor:"rgba(14,15,18,0.72)", flexDirection:"row", alignItems:"center", gap:10}},
                el(RN.View, {style:[k.pill, {width:30, height:30, borderRadius:15, alignItems:"center", justifyContent:"center", flexShrink:0}]},
                    el(RN.Text, {style:{color:"#ffffff", fontWeight:"700", fontSize:12}}, "A")),
                el(RN.View, {style:{flex:1, gap:2}},
                    el(RN.Text, {style:{color:"#ffffff", fontWeight:"700", fontSize:13}}, "Alex"),
                    el(RN.Text, {style:{color:"#dbdee1", fontSize:12}}, tr("Scale: {scale} \u00b7 Blur: {blur}px \u00b7 Brightness: {bright}%", {scale:settings.customWallpaperScale || "cover", blur, bright})))));
    }
    function customWallpaperGuildLabel(gid) {
        try {
            const gs = inspectedExport(5115, "default");
            const g = gs && typeof gs.getGuild === "function" ? gs.getGuild(String(gid)) : null;
            if (g && g.name) return String(g.name);
        } catch (_) { void _; }
        return tr("Server {id}", {id:gid});
    }
    function customWallpaperChannelLabel(cid) {
        try {
            const cs = channelStore || inspectedExport(5093, "default");
            const ch = cs && typeof cs.getChannel === "function" ? cs.getChannel(String(cid)) : null;
            if (ch) {
                if (ch.name && ch.guild_id) return "#" + ch.name + " \u00b7 " + customWallpaperGuildLabel(ch.guild_id);
                if (ch.name) return String(ch.name);
                if (Array.isArray(ch.recipients) && ch.recipients.length) {
                    const us = userStore || inspectedExport(1389, "default");
                    const u = us && typeof us.getUser === "function" ? us.getUser(ch.recipients[0]) : null;
                    if (u) return tr("DM with {name}", {name:u.globalName || u.username});
                }
            }
        } catch (_) { void _; }
        return tr("Channel {id}", {id:cid});
    }
    function customWallpaperOpenChatPicker() {
        const ui = reviewUI(), cs = channelStore || inspectedExport(5093, "default"), seen = new Set(), opts = [];
        const addCid = (cid, hint) => {
            if (!cid || seen.has(String(cid)) || opts.length >= 20) return;
            seen.add(String(cid));
            opts.push({label:hint || customWallpaperChannelLabel(cid), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => customWallpaperPickImage(String(cid), false)});
        };
        const cur = selectedChannelId();
        if (cur) addCid(cur, tr("Current: {name}", {name:customWallpaperChannelLabel(cur)}));
        (recentChannelsState.list || []).forEach(r => { if (r && r.id) addCid(r.id); });
        try {
            if (cs && typeof cs.getSortedPrivateChannels === "function") {
                cs.getSortedPrivateChannels().slice(0, 12).forEach(ch => { if (ch && ch.id) addCid(ch.id); });
            }
        } catch (_) { void _; }
        if (!opts.length) { reviewToast(ui, "Open a chat or DM first", bcIcon(8104, "WarningIcon")); return; }
        openSimpleSheet("bettercord-wp-chat-pick", tr("Pick a chat or DM"), opts);
    }
    function customWallpaperOpenGuildPicker() {
        const ui = reviewUI(), opts = [];
        try {
            const gs = inspectedExport(5115, "default");
            const map = gs && typeof gs.getGuilds === "function" ? gs.getGuilds() : null;
            if (map && typeof map === "object") {
                Object.keys(map).slice(0, 25).forEach(gid => {
                    const g = map[gid];
                    if (g && g.id) opts.push({label:g.name || gid, IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => customWallpaperPickImage(String(g.id), true)});
                });
            }
        } catch (_) { void _; }
        if (!opts.length) { reviewToast(ui, "No servers loaded yet", bcIcon(8104, "WarningIcon")); return; }
        openSimpleSheet("bettercord-wp-srv-pick", tr("Pick a server"), opts);
    }
    function CustomWallpaperSettings() {
        useSettings("customWallpaper");
        useLanguage();
        const initialUrl = /^https?:\/\//i.test(settings.customWallpaperUri || "") ? settings.customWallpaperUri : "";
        const [wpTab, setWpTab] = React.useState("image");
        const [urlInput, setUrlInput] = React.useState(initialUrl);
        const [tintHexDraft, setTintHexDraft] = React.useState(settings.customWallpaperTintHex || "#5865F2");
        React.useEffect(() => {
            setUrlInput(/^https?:\/\//i.test(settings.customWallpaperUri || "") ? settings.customWallpaperUri : "");
            setTintHexDraft(settings.customWallpaperTintHex || "#5865F2");
        }, [settings.customWallpaperUri, settings.customWallpaperTintHex]);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("customWallpaper"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Button = inspectedExport(5776, "Button");
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const brightNow = Math.max(10, Math.min(100, Number(settings.customWallpaperBrightness) || 70));
        const stepBrightness = delta => {
            if (!on) return;
            haptic("SELECTION");
            setSetting("customWallpaperBrightness", Math.max(10, Math.min(100, brightNow + delta)));
        };
        const applyTintHex = hex => {
            const val = String(hex || "").trim();
            if (!/^#?[0-9a-fA-F]{6}$/.test(val)) {
                reviewToast(ui, "Enter a 6-digit hex color like #5865F2", bcIcon(8104, "WarningIcon"));
                return;
            }
            const clean = (val[0] === "#" ? val : "#" + val).toUpperCase();
            setTintHexDraft(clean);
            setSetting("customWallpaperTint", "custom");
            setSetting("customWallpaperTintHex", clean);
            reviewToast(ui, tr("Tint color {hex} applied", {hex:clean}), bcIcon(7683, "CircleCheckIcon"));
        };
        const chMap = customWallpaperChannelsParse(), chIds = Object.keys(chMap);
        const gMap = customWallpaperGuildsParse(), gIds = Object.keys(gMap);
        const curCh = selectedChannelId();
        const curChObj = curCh && channelStore && typeof channelStore.getChannel === "function" ? channelStore.getChannel(String(curCh)) : null;
        const curGid = curChObj && curChObj.guild_id ? String(curChObj.guild_id) : "";
        const isUrlWp = /^https?:\/\//i.test(settings.customWallpaperUri || "");
        const uploadSub = isUrlWp ? tr("Image URL active \u00b7 Tap to replace with device photo")
            : settings.customWallpaperUri ? tr("Uploaded from device \u00b7 Tap to replace")
            : tr("Pick any PNG, JPG, or WebP from your phone");
        const applyLookPreset = (blur, bright, tint) => {
            haptic("SELECTION");
            if (!enabled("customWallpaper")) setSetting("customWallpaper", true);
            setSetting("customWallpaperBlur", blur);
            setSetting("customWallpaperBrightness", bright);
            setSetting("customWallpaperTint", tint);
        };
        const lookChip = (key, label, blur, bright, tint) => {
            const active = Number(settings.customWallpaperBlur || 0) === blur && Number(settings.customWallpaperBrightness ?? 70) === bright && (settings.customWallpaperTint || "none") === tint;
            return el(Press, {key, onPress:() => applyLookPreset(blur, bright, tint), accessibilityRole:"button",
                style:{paddingHorizontal:12, paddingVertical:7, borderRadius:16, borderWidth:1, borderColor:active ? "#5865f2" : "#4e505866", backgroundColor:active ? "#5865f233" : "#4e505833"}},
                el(RN.Text, {style:{color:active ? "#ffffff" : "#dbdee1", fontSize:12, fontWeight:active ? "700" : "600"}}, tr(label)));
        };
        const imageTabBody = [
            el(Group, {key:"src", title:tr("Wallpaper image")},
                Row ? el(Row, {key:"upload", label:tr("Upload global wallpaper"), subLabel:uploadSub,
                    icon:rowIcon(6812, "ImageIcon"), onPress:() => customWallpaperPickImage(null, false)}) : null,
                Row ? el(Row, {key:"pickch", label:tr("Pick a chat or DM..."), subLabel:curCh ? tr("Current: {name}", {name:customWallpaperChannelLabel(curCh)}) : tr("Choose any recent chat or DM"),
                    icon:rowIcon(6796, "ChatIcon"), arrow:true, onPress:customWallpaperOpenChatPicker}) : null,
                Row ? el(Row, {key:"picksrv", label:tr("Pick a server..."), subLabel:curGid ? tr("Current: {name}", {name:customWallpaperGuildLabel(curGid)}) : tr("Choose any server you're in"),
                    icon:rowIcon(6814, "GroupIcon"), arrow:true, onPress:customWallpaperOpenGuildPicker}) : null,
                el(RN.View, {key:"url-box", style:{paddingHorizontal:12, paddingVertical:8}},
                    inputWithButton(ui, "wp-url", {value:urlInput, label:tr("Or paste image URL"), placeholder:"https://example.com/wallpaper.png"}, t => setUrlInput(String(t || "")), tr("Apply"), () => {
                        const prev = settings.customWallpaperUri;
                        if (!enabled("customWallpaper")) setSetting("customWallpaper", true);
                        setSetting("customWallpaperUri", urlInput.trim());
                        if (prev && prev !== urlInput.trim()) customWallpaperCleanupUri(prev);
                    })),
                Row ? el(Row, {key:"paste-url", label:tr("Paste image URL from clipboard"), subLabel:tr("Applies an https:// image link from your clipboard."),
                    icon:rowIcon(5971, "CopyIcon"), onPress:() => {
                        const clip = ui.clipboard || RN && RN.Clipboard;
                        if (!clip || typeof clip.getString !== "function") return;
                        Promise.resolve(clip.getString()).then(txt => {
                            const url = String(txt || "").trim();
                            if (!/^https?:\/\//i.test(url)) { reviewToast(ui, "Clipboard has no https:// image URL", bcIcon(8104, "WarningIcon")); return; }
                            const prev = settings.customWallpaperUri;
                            setUrlInput(url);
                            if (!enabled("customWallpaper")) setSetting("customWallpaper", true);
                            setSetting("customWallpaperUri", url);
                            if (prev && prev !== url) customWallpaperCleanupUri(prev);
                            reviewToast(ui, "Wallpaper URL applied", bcIcon(7683, "CircleCheckIcon"));
                        }).catch(() => {});
                    }}) : null,
                settings.customWallpaperUri && Row ? el(Row, {key:"clear", label:tr("Clear global wallpaper"), icon:rowIcon(5978, "TrashIcon"), onPress:() => {
                    const prev = settings.customWallpaperUri;
                    setUrlInput(""); setSetting("customWallpaperUri", "");
                    if (prev) customWallpaperCleanupUri(prev);
                }}) : null),
            radioGroup(ui, "scope", "Where to show", "customWallpaperScope", on, [
                ["chat", "Chat & DMs only", "Renders behind messages in servers, threads, and DMs."],
                ["all", "All Discord UI", "Shows your wallpaper behind navigation, channel lists, settings, and chats."]
            ]),
            gIds.length ? el(Group, {key:"guilds", title:tr("Per-server wallpapers")},
                gIds.map(gid => Row ? el(Row, {key:"cwg:" + gid, label:customWallpaperGuildLabel(gid), subLabel:tr("Tap to replace or remove"), icon:rowIcon(6812, "ImageIcon"), onPress:() => {
                    openSimpleSheet("bettercord-cwg-act", customWallpaperGuildLabel(gid), [
                        {label:tr("Replace image"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => customWallpaperPickImage(gid, true)},
                        {label:tr("Remove wallpaper"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => {
                            const map = customWallpaperGuildsParse(), prev = map[gid] && map[gid].uri;
                            delete map[gid];
                            setSetting("customWallpaperGuilds", JSON.stringify(map));
                            if (prev) customWallpaperCleanupUri(prev);
                        }}
                    ]);
                }}) : null)) : null,
            chIds.length ? el(Group, {key:"chans", title:tr("Per-channel wallpapers")},
                chIds.map(cid => Row ? el(Row, {key:"cw:" + cid, label:customWallpaperChannelLabel(cid), subLabel:tr("Tap to replace or remove"), icon:rowIcon(6812, "ImageIcon"), onPress:() => {
                    openSimpleSheet("bettercord-cwc-act", customWallpaperChannelLabel(cid), [
                        {label:tr("Replace image"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => customWallpaperPickImage(cid, false)},
                        {label:tr("Remove wallpaper"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => {
                            const map = customWallpaperChannelsParse(), prev = map[cid] && map[cid].uri;
                            delete map[cid];
                            setSetting("customWallpaperChannels", JSON.stringify(map));
                            if (prev) customWallpaperCleanupUri(prev);
                        }}
                    ]);
                }}) : null)) : null,
            (gIds.length + chIds.length > 0 && Row) ? el(Group, {key:"clearall", title:tr("Manage overrides")},
                actionRow(ui, "clear-all-wp", "Clear all chat & server wallpapers", "Removes all per-chat and per-server custom wallpapers.", () => {
                    const uris = [];
                    gIds.forEach(gid => { if (gMap[gid] && gMap[gid].uri) uris.push(gMap[gid].uri); });
                    chIds.forEach(cid => { if (chMap[cid] && chMap[cid].uri) uris.push(chMap[cid].uri); });
                    setSetting("customWallpaperGuilds", "{}");
                    setSetting("customWallpaperChannels", "{}");
                    uris.forEach(customWallpaperCleanupUri);
                    reviewToast(ui, "Cleared all custom chat & server wallpapers", bcIcon(5978, "TrashIcon"));
                }, false, true, rowIcon(5978, "TrashIcon"))) : null
        ].filter(Boolean);
        const effectsTabBody = [
            el(Group, {key:"wp-layout", title:tr("Framing & Blur")},
                el(RN.View, {key:"scale-box", style:{padding:12, gap:8}},
                    groupTitle("scale-lbl", "Scaling"),
                    bettercordSegmented({key:"wp-scale-seg", value:settings.customWallpaperScale || "cover", disabled:!on,
                        onChange:v => setSetting("customWallpaperScale", v),
                        items:[["cover", tr("Fill")], ["contain", tr("Fit")], ["stretch", tr("Stretch")], ["center", tr("Original")]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                el(RN.View, {key:"pos-box", style:{padding:12, gap:8}},
                    groupTitle("pos-lbl", "Position"),
                    bettercordSegmented({key:"wp-pos-seg", value:settings.customWallpaperPos || "center", disabled:!on,
                        onChange:v => setSetting("customWallpaperPos", v),
                        items:[["center", tr("Center")], ["top", tr("Top")], ["bottom", tr("Bottom")], ["left", tr("Left")], ["right", tr("Right")]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                el(RN.View, {key:"blur-box", style:{padding:12, gap:8}},
                    groupTitle("blur-lbl", "Blur"),
                    bettercordSegmented({key:"wp-blur-seg", value:Number(settings.customWallpaperBlur || 0), disabled:!on,
                        onChange:v => setSetting("customWallpaperBlur", v),
                        items:[[0, "0px"], [4, "4px"], [8, "8px"], [16, "16px"], [24, "24px"]].map(([v, lbl]) => ({value:v, label:lbl}))}))),
            el(Group, {key:"bright-fine", title:tr("Brightness: {n}%", {n:brightNow})},
                el(RN.View, {key:"bright-box", style:{paddingHorizontal:12, paddingTop:10}},
                    bettercordSegmented({key:"wp-bright-seg", value:[100, 85, 70, 40, 20].includes(brightNow) ? brightNow : null, disabled:!on,
                        onChange:v => { if (v !== null) setSetting("customWallpaperBrightness", v); },
                        items:[[100, "100%"], [85, "85%"], [70, "70%"], [40, "40%"], [20, "20%"]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8, paddingHorizontal:12, paddingVertical:10}},
                    Button ? el(Button, {text:"-10%", size:"sm", variant:"secondary", disabled:!on || brightNow <= 10, onPress:() => stepBrightness(-10)}) : null,
                    Button ? el(Button, {text:"-5%", size:"sm", variant:"secondary", disabled:!on || brightNow <= 10, onPress:() => stepBrightness(-5)}) : null,
                    el(RN.View, {style:{flex:1, alignItems:"center"}},
                        el(RN.Text, {style:{color:"#f2f3f5", fontWeight:"700", fontSize:14}}, brightNow + "%")),
                    Button ? el(Button, {text:"+5%", size:"sm", variant:"secondary", disabled:!on || brightNow >= 100, onPress:() => stepBrightness(5)}) : null,
                    Button ? el(Button, {text:"+10%", size:"sm", variant:"secondary", disabled:!on || brightNow >= 100, onPress:() => stepBrightness(10)}) : null)),
            el(Group, {key:"tint-grp", title:tr("Tint overlay")},
                el(RN.View, {key:"tint-seg-box", style:{padding:12}},
                    bettercordSegmented({key:"wp-tint-seg", value:settings.customWallpaperTint || "none", disabled:!on,
                        onChange:v => setSetting("customWallpaperTint", v),
                        items:[["none", tr("None")], ["blurple", "Blurple"], ["midnight", tr("Midnight")], ["emerald", tr("Emerald")], ["crimson", tr("Crimson")], ["rose", "Ros\u00e9"], ["custom", tr("Custom")]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                settings.customWallpaperTint === "custom" ? el(RN.View, {key:"tint-custom", style:{paddingHorizontal:12, paddingBottom:10, gap:8}},
                    el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:8}},
                        ["#5865F2", "#EB459E", "#23A55A", "#FEE75C", "#ED4245", "#00B0F4"].map(hex => el(Press, {key:"sw:" + hex, onPress:() => applyTintHex(hex),
                            accessibilityRole:"button", accessibilityLabel:hex,
                            style:{width:28, height:28, borderRadius:14, backgroundColor:hex, borderWidth:(settings.customWallpaperTintHex || "#5865F2") === hex ? 2 : 1, borderColor:(settings.customWallpaperTintHex || "#5865F2") === hex ? "#ffffff" : "#4e505866"}}))),
                    inputWithButton(ui, "tint-hex", {value:tintHexDraft, label:tr("Hex color"), placeholder:"#5865F2", maxLength:7, autoCapitalize:"none", autoCorrect:false, editable:on, isDisabled:!on},
                        t => setTintHexDraft(String(t || "")), tr("Apply"), () => applyTintHex(tintHexDraft), !on)) : null),
            resetFeatureRow(ui, {customWallpaperScope:"chat", customWallpaperScale:"cover", customWallpaperPos:"center", customWallpaperBlur:0, customWallpaperBrightness:70, customWallpaperTint:"none", customWallpaperTintHex:"#5865F2"})
        ].filter(Boolean);
        return settingsBody(ui, [
            el(CustomWallpaperPreview, {key:"preview", on}),
            el(RN.ScrollView || RN.View, {key:"looks", horizontal:true, showsHorizontalScrollIndicator:false, contentContainerStyle:{flexDirection:"row", gap:8, paddingVertical:2}},
                lookChip("lk-cinema", "Cinema Dark", 8, 40, "midnight"),
                lookChip("lk-frost", "Frosted Glass", 16, 70, "none"),
                lookChip("lk-blurple", "Blurple Glow", 8, 60, "blurple"),
                lookChip("lk-crisp", "Crisp Original", 0, 100, "none")),
            el(RN.View, {key:"wp-tab-wrap", style:{paddingHorizontal:12, paddingVertical:4}},
                bettercordSegmented({key:"wp-tab-seg", value:wpTab, onChange:setWpTab,
                    items:[{value:"image", label:tr("Image & Scope")}, {value:"effects", label:tr("Look & Effects")}]})),
            ...(wpTab === "image" ? imageTabBody : effectsTabBody),
            footnote("note", "Use the pickers above or hold any channel, DM, or server in the list to set a specific wallpaper.")
        ].filter(Boolean));
    }

    // 88. Custom & Local Add-ons (customAddons): opt-in, Safe-Mode-guarded local JS add-on sandbox.
    const ADDONS_FILE = "bettercord-addons.json", ADDONS_MAX = 25, ADDONS_MAX_BYTES = 512 * 1024;
    const customAddonsState = {list:[], loaded:false, loadingPromise:null, running:new Map(), errors:new Map(), cleanups:new Map()};
    function customAddonsPersist() {
        if (!files || !customAddonsState.loaded) return;
        const payload = JSON.stringify({version:1, addons:customAddonsState.list.slice(0, ADDONS_MAX)});
        if (payload.length > ADDONS_MAX_BYTES) return;
        Promise.resolve().then(() => files.writeFile("documents", ADDONS_FILE, payload, "utf8")).catch(() => {});
    }
    function customAddonsStopOne(id) {
        try {
            const fn = customAddonsState.cleanups.get(id);
            if (typeof fn === "function") fn();
        } catch (_) { void _; }
        customAddonsState.cleanups.delete(id);
        customAddonsState.running.delete(id);
    }
    function customAddonsStopAll() {
        customAddonsState.list.forEach(a => { if (a && a.id) customAddonsStopOne(a.id); });
        notify("customAddons");
    }
    function customAddonsStartEnabled() {
        if (!enabled("customAddons") || safeModeState.active) return;
        customAddonsRestore();
        customAddonsState.list.forEach(a => { if (a && a.enabled && !customAddonsState.running.get(a.id)) customAddonsRunOne(a); });
        notify("customAddons");
    }
    function customAddonsSyncLifecycle() {
        if (enabled("customAddons") && !safeModeState.active) customAddonsStartEnabled();
        else customAddonsStopAll();
    }
    function customAddonsCapList() {
        while (customAddonsState.list.length > ADDONS_MAX) {
            const dropped = customAddonsState.list.pop();
            if (dropped && dropped.id) customAddonsStopOne(dropped.id);
        }
    }
    function parseAddonHeaders(code) {
        const out = {name:"", description:"", author:"", version:""};
        const head = String(code || "").slice(0, 1500);
        const mName = /^\s*\/\/\s*@name\s+(.+)$/im.exec(head);
        const mDesc = /^\s*\/\/\s*@description\s+(.+)$/im.exec(head);
        const mAuth = /^\s*\/\/\s*@author\s+(.+)$/im.exec(head);
        const mVer = /^\s*\/\/\s*@version\s+(.+)$/im.exec(head);
        if (mName) out.name = mName[1].trim().slice(0, 48);
        if (mDesc) out.description = mDesc[1].trim().slice(0, 140);
        if (mAuth) out.author = mAuth[1].trim().slice(0, 48);
        if (mVer) out.version = mVer[1].trim().slice(0, 24);
        return out;
    }
    const ADDON_TEMPLATES = [
        {label:"Toast on Load", name:"Toast Demo", code:"// @name Toast Demo\n// @description Shows a welcome toast when Bettercord starts\n// @author You\n// @version 1.0\nbettercord.ui.toast('Hello from Custom Mod!');"},
        {label:"Action Sheet Helper", name:"Quick Menu Demo", code:"// @name Quick Menu Demo\n// @description Opens a quick sheet menu\n// @version 1.0\nbettercord.ui.openSheet('demo-sheet', 'Mod Menu', [{ label: 'Say Hi', onPress: () => bettercord.ui.toast('Hi!') }]);"},
        {label:"Vendetta Style Plugin", name:"Vendetta Mod Starter", code:"// @name Vendetta Mod Starter\n// @description Minimal vendetta metro/patcher/storage wrapper\n// @version 1.0\nconst storage = vendetta.storage;\nstorage.set('runs', (storage.get('runs', 0) || 0) + 1);\nbettercord.ui.toast('Runs: ' + storage.get('runs', 1));"}
    ];
    function customAddonsRunOne(addon) {
        if (!addon || !addon.id || !addon.enabled || !enabled("customAddons") || safeModeState.active) return;
        customAddonsStopOne(addon.id);
        customAddonsState.errors.delete(addon.id);
        const localCleanups = [];
        let failed = false;
        const runLocalCleanups = () => {
            while (localCleanups.length) {
                const u = localCleanups.pop();
                try { if (typeof u === "function") u(); } catch (_) { void _; }
            }
        };
        const failAddon = err => {
            if (failed) return;
            failed = true;
            runLocalCleanups();
            customAddonsState.cleanups.delete(addon.id);
            customAddonsState.running.delete(addon.id);
            addon.enabled = false;
            customAddonsState.errors.set(addon.id, dlogScrubSecrets(String(err && err.message || err)).slice(0, 180));
            customAddonsPersist();
            notify("customAddons");
        };
        customAddonsState.cleanups.set(addon.id, runLocalCleanups);
        try {
            if (!addon.store || typeof addon.store !== "object") addon.store = {};
            const metroFind = pred => {
                try {
                    const reg = global.__r && (typeof global.__r.getModules === "function" ? global.__r.getModules() : global.__r.c);
                    if (reg && typeof reg === "object") {
                        const keys = Object.keys(reg);
                        for (let i = 0; i < keys.length; i++) {
                            try {
                                const entry = reg[keys[i]];
                                if (!entry || entry.isInitialized === false) continue;
                                const m = entry.publicModule && entry.publicModule.exports || entry.exports;
                                if (m && pred(m)) return m;
                                if (m && m.default && pred(m.default)) return m.default;
                            } catch (_) { void _; }
                        }
                    }
                } catch (_) { void _; }
                return null;
            };
            const metro = {
                require:id => safeRequire(id),
                find:metroFind,
                findByProps:(...props) => metroFind(m => props.every(p => m[p] !== undefined)),
                findByName:name => metroFind(m => typeof m === "function" && m.name === name),
                findByDisplayName:name => metroFind(m => (typeof m === "function" || typeof m === "object") && m.displayName === name),
                findByStoreName:name => metroFind(m => (typeof m.getName === "function" && m.getName() === name) || (m.constructor && m.constructor.displayName === name) || (m._dispatchToken !== undefined && (m.displayName === name || m.name === name)))
            };
            const resolvePatchArgs = (a, b, c) => (typeof a === "string" && b && typeof b === "object") ? [b, a, c] : [a, b, c];
            const makePatcher = kind => (a, b, c) => {
                const [obj, key, fn] = resolvePatchArgs(a, b, c);
                if (!obj || typeof obj[key] !== "function" || typeof fn !== "function") return () => {};
                const orig = obj[key];
                let active = true;
                const wrapper = function () {
                    if (!active || failed) return orig.apply(this, arguments);
                    const args = Array.from(arguments);
                    if (kind === "before") {
                        try { const next = fn.call(this, args); if (Array.isArray(next)) return orig.apply(this, next); }
                        catch (err) { failAddon(err); }
                        return orig.apply(this, args);
                    }
                    if (kind === "instead") {
                        try { return fn.call(this, args, orig.bind(this)); }
                        catch (err) { failAddon(err); return orig.apply(this, args); }
                    }
                    const res = orig.apply(this, args);
                    try { const next = fn.call(this, args, res); return next !== undefined ? next : res; }
                    catch (err) { failAddon(err); return res; }
                };
                obj[key] = wrapper;
                const undo = () => {
                    if (!active) return;
                    active = false;
                    try { if (obj[key] === wrapper) obj[key] = orig; } catch (_) { void _; }
                };
                localCleanups.push(undo);
                return undo;
            };
            const patcher = {
                before:makePatcher("before"),
                instead:makePatcher("instead"),
                after:makePatcher("after")
            };
            const storage = {
                get:(k, fallback) => owns(addon.store, String(k)) ? addon.store[String(k)] : fallback,
                set:(k, v) => { addon.store[String(k)] = v; customAddonsPersist(); },
                remove:k => { delete addon.store[String(k)]; customAddonsPersist(); }
            };
            const storageTarget = {};
            Object.defineProperties(storageTarget, {
                get:{value:storage.get, enumerable:false},
                set:{value:storage.set, enumerable:false},
                remove:{value:storage.remove, enumerable:false}
            });
            const vendettaStorage = typeof global.Proxy === "function" ? new global.Proxy(storageTarget, {
                get:(t, prop) => typeof prop === "string" && prop in t ? t[prop] : (typeof prop === "string" && owns(addon.store, prop) ? addon.store[prop] : undefined),
                set:(_, prop, val) => { if (typeof prop === "string") { addon.store[prop] = val; customAddonsPersist(); } return true; },
                deleteProperty:(_, prop) => { if (typeof prop === "string") { delete addon.store[prop]; customAddonsPersist(); } return true; }
            }) : storage;
            const uiApi = {
                toast:msg => reviewToast(reviewUI(), String(msg || ""), bcIcon(19818, "PuzzlePieceIcon")),
                alert:(title, body) => { if (RN && RN.Alert) RN.Alert.alert(String(title || ""), String(body || "")); },
                confirm:(title, body, okLabel, onConfirm) => confirmAction(String(title || ""), String(body || ""), String(okLabel || "Confirm"), onConfirm),
                openSheet:(key, title, opts) => openSimpleSheet(key || ("addon-" + addon.id), title, (Array.isArray(opts) ? opts : []).map(o => o && typeof o.onPress === "function" ? o : cloneRecord(o, {onPress:o && o.onPress}))),
                showToast:msg => reviewToast(reviewUI(), String(msg || ""), bcIcon(19818, "PuzzlePieceIcon")),
                showConfirmationAlert:(opts) => confirmAction(String(opts && opts.title || ""), String(opts && opts.content || ""), String(opts && opts.confirmText || "Confirm"), opts && opts.onConfirm)
            };
            const logger = {
                log:(...args) => dlog("I", "addon:" + addon.name, args.map(dlogText).join(" ")),
                info:(...args) => dlog("I", "addon:" + addon.name, args.map(dlogText).join(" ")),
                warn:(...args) => dlog("W", "addon:" + addon.name, args.map(dlogText).join(" ")),
                error:(...args) => dlog("E", "addon:" + addon.name, args.map(dlogText).join(" "))
            };
            const flux = {
                subscribe:(ev, fn) => {
                    const d = inspectedExport(572, "default");
                    if (!d || typeof d.subscribe !== "function" || typeof fn !== "function") return () => {};
                    const wrapped = payload => {
                        if (failed) return;
                        try { return fn(payload); } catch (err) { failAddon(err); }
                    };
                    d.subscribe(ev, wrapped);
                    const unsub = () => { try { d.unsubscribe(ev, wrapped); } catch (_) { void _; } };
                    localCleanups.push(unsub);
                    return unsub;
                },
                dispatch:act => {
                    const d = inspectedExport(572, "default");
                    if (d && typeof d.dispatch === "function") return d.dispatch(act);
                },
                Dispatcher:inspectedExport(572, "default")
            };
            const api = {
                version:revision,
                metro,
                flux,
                patcher,
                storage,
                ui:uiApi,
                logger,
                onUnload:fn => { if (typeof fn === "function") localCleanups.push(fn); }
            };
            // Minimal Vendetta/Revenge compatibility shim ONLY (metro, flux, patcher, storage, ui, logger). No desktop DOM emulation.
            const vendettaShim = {
                metro,
                flux,
                patcher,
                storage:vendettaStorage,
                plugin:{storage:vendettaStorage, manifest:{name:addon.name, description:addon.description || "", authors:addon.author ? [{name:addon.author}] : []}},
                logger,
                ui:{toasts:{showToast:uiApi.showToast}, alerts:{showConfirmationAlert:uiApi.showConfirmationAlert}, toast:uiApi.toast, alert:uiApi.alert, confirm:uiApi.confirm, openSheet:uiApi.openSheet}
            };
            const revengeShim = Object.assign({onUnload:api.onUnload}, vendettaShim);
            const addonRequire = id => {
                const s = String(id || "");
                if (s === "bettercord") return api;
                if (s === "@vendetta/metro" || s === "@revenge/metro") return metro;
                if (s === "@vendetta/metro/common" || s === "@revenge/metro/common") return {FluxDispatcher:flux.Dispatcher, React, ReactNative:RN};
                if (s === "@vendetta/patcher" || s === "@revenge/patcher") return patcher;
                if (s === "@vendetta/storage" || s === "@revenge/storage" || s === "@vendetta/plugin") return vendettaShim.plugin;
                if (s === "@vendetta/logger" || s === "@revenge/logger") return logger;
                if (s === "@vendetta/ui/toasts") return vendettaShim.ui.toasts;
                if (s === "@vendetta/ui/alerts") return vendettaShim.ui.alerts;
                if (s === "@vendetta/ui" || s === "@revenge/ui") return vendettaShim.ui;
                throw new Error("Unsupported module in React Native sandbox: " + s);
            };
            const compiled = global["Function"]("bettercord", "vendetta", "revenge", "require", String(addon.code || ""));
            const ret = compiled(api, vendettaShim, revengeShim, addonRequire);
            if (!failed) {
                if (typeof ret === "function") localCleanups.push(ret);
                else if (ret && typeof ret.onUnload === "function") localCleanups.push(() => ret.onUnload());
                else if (ret && typeof ret.then === "function") ret.catch(failAddon);
                if (!failed) {
                    customAddonsState.running.set(addon.id, true);
                    patchHit("customAddons");
                }
            }
        } catch (err) {
            failAddon(err);
        }
        notify("customAddons");
    }
    function customAddonsSyncSaf() {
        return safCall("list").then(res => {
            if (!res || !res.linked) { showProblem("No folder linked", tr("Link a Bettercord folder first in Custom themes or below.")); return; }
            const jsFiles = (res.files || []).filter(f => f && /\.js$/i.test(f.name) && (f.folder === "mods" || f.folder === "addons" || f.folder === ""));
            let loadedCount = 0;
            return jsFiles.reduce((p, f) => p.then(() => safCall("readText", {docId:f.docId}).then(r => {
                if (!r || !r.ok || !r.text) return;
                const code = String(r.text).slice(0, 100000);
                const meta = parseAddonHeaders(code);
                const id = "saf-mod:" + f.name.replace(/[^\w.-]+/g, "_");
                const name = (meta.name || f.name.replace(/\.js$/i, "")).slice(0, 48);
                const idx = customAddonsState.list.findIndex(x => x.id === id);
                const keepEnabled = idx >= 0 ? !!customAddonsState.list[idx].enabled : !safeModeState.active;
                const addon = {id, name, description:meta.description, author:meta.author, version:meta.version, enabled:keepEnabled, code, store:idx >= 0 ? (customAddonsState.list[idx].store || {}) : {}};
                if (idx >= 0) customAddonsState.list[idx] = addon;
                else customAddonsState.list.unshift(addon);
                customAddonsCapList();
                if (addon.enabled && enabled("customAddons") && !safeModeState.active) customAddonsRunOne(addon);
                loadedCount++;
            })), Promise.resolve()).then(() => {
                if (loadedCount > 0) { customAddonsState.loaded = true; customAddonsPersist(); }
                reviewToast(reviewUI(), tr("Loaded {n} local mod(s) from folder", {n:loadedCount}), bcIcon(19818, "PuzzlePieceIcon"));
                notify("customAddons");
            });
        }).catch(() => reviewToast(reviewUI(), tr("Could not sync mods folder"), bcIcon(8104, "WarningIcon")));
    }
    function customAddonsRestore() {
        if (customAddonsState.loadingPromise || !files) return customAddonsState.loadingPromise;
        try {
            const c = typeof files.getConstants === "function" ? files.getConstants() : files;
            const dir = c && c.DocumentsDirPath;
            if (typeof dir !== "string") return null;
            const path = dir.replace(/\/$/, "") + "/" + ADDONS_FILE;
            customAddonsState.loadingPromise = Promise.resolve().then(() => files.fileExists(path)).then(ex => ex ? files.readFile(path, "utf8") : null).then(txt => {
                if (txt && txt.length <= ADDONS_MAX_BYTES) {
                    const parsed = safeJsonParse(txt, null);
                    if (parsed && Array.isArray(parsed.addons)) {
                        const diskAddons = parsed.addons.slice(0, ADDONS_MAX).filter(a => a && a.id && typeof a.code === "string");
                        const existingIds = new Set(customAddonsState.list.map(a => a.id));
                        diskAddons.forEach(a => { if (!existingIds.has(a.id)) customAddonsState.list.push(a); });
                        customAddonsCapList();
                    }
                }
                customAddonsState.loaded = true;
                return Promise.resolve(safeModeState.promise).catch(() => {}).then(() => {
                    if (enabled("customAddons") && !safeModeState.active) {
                        customAddonsState.list.forEach(a => { if (a.enabled && !customAddonsState.running.get(a.id)) customAddonsRunOne(a); });
                    }
                    notify("customAddons");
                });
            }).catch(() => { customAddonsState.loaded = true; });
            return customAddonsState.loadingPromise;
        } catch (_) { customAddonsState.loaded = true; return null; }
    }
    function customAddonsImportFile() {
        const ui = reviewUI();
        const pick = inspectedExport(11025, "pick"), keep = inspectedExport(11025, "keepLocalCopy"), types = inspectedExport(11025, "types");
        if (!files || typeof pick !== "function" || typeof keep !== "function") {
            reviewToast(ui, tr("File picker unavailable"), bcIcon(8104, "WarningIcon"));
            return;
        }
        Promise.resolve().then(() => pick({type:[types && types.allFiles || "*/*"], allowMultiSelection:false, mode:"import"})).then(picked => {
            const file = Array.isArray(picked) ? picked[0] : picked;
            if (!file || typeof file.uri !== "string") return null;
            if (typeof file.size === "number" && file.size > 100 * 1024) {
                reviewToast(ui, tr("Add-on file too large (max 100 KB)"), bcIcon(8104, "WarningIcon"));
                return null;
            }
            return Promise.resolve(keep({files:[{uri:file.uri, fileName:"bettercord-addon.js"}], destination:"cachesDirectory"})).then(copies => {
                const copy = Array.isArray(copies) ? copies[0] : copies;
                if (!copy || copy.status !== "success" || typeof copy.localUri !== "string") throw new Error("Copy failed");
                return files.readFile(decodeURIComponent(copy.localUri.replace(/^file:\/\//, "")), "utf8").then(code => ({
                    name:String(file.name || "Custom Add-on").replace(/\.js$/i, ""),
                    code:String(code || "")
                }));
            });
        }).then(item => {
            if (!item || !item.code.trim()) return;
            if (item.code.length > 100000) {
                reviewToast(ui, tr("Add-on file too large (max 100 KB)"), bcIcon(8104, "WarningIcon"));
                return;
            }
            const meta = parseAddonHeaders(item.code);
            const addon = {
                id:"addon-" + Date.now(),
                name:(meta.name || item.name || "Custom Add-on").slice(0, 48),
                description:meta.description,
                author:meta.author,
                version:meta.version,
                enabled:true,
                store:{},
                code:item.code
            };
            customAddonsState.list.unshift(addon);
            customAddonsCapList();
            customAddonsState.loaded = true;
            customAddonsPersist();
            return Promise.resolve(safeModeState.promise).catch(() => {}).then(() => {
                if (!enabled("customAddons")) setSetting("customAddons", true);
                else if (!safeModeState.active) customAddonsRunOne(addon);
                reviewToast(ui, tr("Imported add-on: {name}", {name:addon.name}), bcIcon(19818, "PuzzlePieceIcon"));
            });
        }).catch(err => {
            if (!pickerCancelled(err)) reviewToast(ui, tr("Could not import add-on file"), bcIcon(8104, "WarningIcon"));
        });
    }
    function CustomAddonsSettings() {
        useSettings("customAddons");
        useLanguage();
        const [nameDraft, setNameDraft] = React.useState(""), [codeDraft, setCodeDraft] = React.useState(""), [editingId, setEditingId] = React.useState("");
        const ui = reviewUI();
        React.useEffect(() => { customAddonsRestore(); safCall("status").then(st => { if (st && st.linked) safRefreshList(); }); }, []);
        if (!React || !RN) return null;
        const on = enabled("customAddons"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        return settingsBody(ui, [
            el(SafeModeBanner, {key:"safemode"}),
            statusCard("warn", tr("Revenge / Vendetta & Native Mods Only — Vencord desktop DOM plugins (document/DOM CSS/Webpack) will NOT work on React Native Android. Automatically paused in Safe Mode."),
                {title:tr("React Native Sandbox (Opt-In)"), IconComponent:bcIcon(8104, "WarningIcon"), accent:on}),
            el(Group, {key:"add", title:editingId ? tr("Edit local mod / add-on") : tr("Add local mod / add-on")},
                Row ? el(Row, {key:"saf-mods", label:safState.linked ? tr("Sync mods/ folder ({name})", {name:safState.name || "Bettercord"}) : tr("Link local folder (SAF)"),
                    subLabel:safState.linked ? tr("Imports .js scripts from your linked mods/ folder with // @name headers") : tr("Pick a folder to load local .js mods offline"),
                    icon:rowIcon(10984, "FileIcon"), onPress:() => safState.linked ? customAddonsSyncSaf() : safCall("pickTree").then(r => { if (r && r.linked) safRefreshList(); })}) : null,
                Row ? el(Row, {key:"imp", label:tr("Import .js file from device"), subLabel:tr("Pick any local .js utility or minimal Vendetta-compatible script"),
                    icon:rowIcon(10140, "UploadIcon"), onPress:customAddonsImportFile}) : null,
                Row ? el(Row, {key:"ex", label:tr("Load starter template"), subLabel:tr("Choose a Bettercord or minimal Vendetta starter template"),
                    icon:rowIcon(18032, "SparklesIcon"), onPress:() => openSimpleSheet("bettercord-addon-tpl", tr("Starter Mod Templates"), ADDON_TEMPLATES.map(tpl => ({
                        label:tr(tpl.label),
                        onPress:() => { setEditingId(""); setNameDraft(tpl.name); setCodeDraft(tpl.code); }
                    })))}) : null,
                el(RN.View, {key:"paste-box", style:{paddingHorizontal:12, paddingVertical:8, gap:8}},
                    editingId ? el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                        el(RN.Text, {style:{color:"#949cf7", fontSize:12, fontWeight:"700"}}, tr("Editing: {name}", {name:nameDraft || "Add-on"})),
                        el(Press, {onPress:() => { setEditingId(""); setNameDraft(""); setCodeDraft(""); }},
                            el(RN.Text, {style:{color:"#f23f43", fontSize:12, fontWeight:"600"}}, tr("Cancel")))) : null,
                    ui.TextInput ? el(ui.TextInput, {value:nameDraft, onChange:t => setNameDraft(String(t || "")), label:tr("Add-on name"), placeholder:"My Helper"}) : null,
                    inputWithButton(ui, "addon-code", {value:codeDraft, label:tr("JavaScript code"), placeholder:"bettercord.ui.toast('Hello!');"}, t => setCodeDraft(String(t || "")), tr(editingId ? "Save" : "Add"), () => {
                        if (!codeDraft.trim()) return;
                        const meta = parseAddonHeaders(codeDraft);
                        const editTarget = editingId ? customAddonsState.list.find(x => x.id === editingId) : null;
                        if (editTarget) {
                            customAddonsStopOne(editTarget.id);
                            editTarget.name = (meta.name || nameDraft.trim() || editTarget.name || "Custom Add-on").slice(0, 48);
                            editTarget.description = meta.description; editTarget.author = meta.author; editTarget.version = meta.version;
                            editTarget.code = codeDraft.slice(0, 100000);
                            customAddonsPersist();
                            if (editTarget.enabled && enabled("customAddons")) customAddonsRunOne(editTarget);
                            setEditingId(""); setNameDraft(""); setCodeDraft("");
                            reviewToast(ui, tr("Saved {name}", {name:editTarget.name}), bcIcon(7683, "CircleCheckIcon"));
                            return;
                        }
                        const addon = {id:"addon-" + Date.now(), name:(meta.name || nameDraft.trim() || "Custom Add-on").slice(0, 48), description:meta.description, author:meta.author, version:meta.version, enabled:true, store:{}, code:codeDraft.slice(0, 100000)};
                        customAddonsState.list.unshift(addon);
                        customAddonsCapList();
                        customAddonsState.loaded = true;
                        customAddonsPersist();
                        if (!enabled("customAddons")) setSetting("customAddons", true);
                        customAddonsRunOne(addon);
                        setNameDraft(""); setCodeDraft("");
                    }))),
            customAddonsState.list.length ? el(Group, {key:"list", title:tr("Installed add-ons ({n})", {n:customAddonsState.list.length})},
                customAddonsState.list.map(a => {
                    const err = customAddonsState.errors.get(a.id);
                    const metaSub = [a.version ? "v" + a.version : "", a.author ? "by " + a.author : ""].filter(Boolean).join(" \u00b7 ");
                    const sub = err ? tr("Error (paused): {msg}", {msg:err}) : (metaSub ? metaSub + " \u00b7 " : "") + (a.enabled && on ? tr("Running · Tap to manage") : tr("Paused · Tap to manage"));
                    return Row ? el(Row, {key:a.id, label:a.name, subLabel:sub, icon:rowIcon(19818, "PuzzlePieceIcon"),
                        onPress:() => openSimpleSheet("bettercord-addon-act", a.name, [
                            {label:tr(a.enabled ? "Pause add-on" : "Enable & run add-on"), IconComponent:bcIcon(a.enabled ? 6984 : 7966, a.enabled ? "EyeSlashIcon" : "PlayIcon"), onPress:() => {
                                a.enabled = !a.enabled;
                                if (a.enabled) customAddonsRunOne(a); else customAddonsStopOne(a.id);
                                customAddonsPersist();
                                notify("customAddons");
                            }},
                            {label:tr("Edit code"), IconComponent:bcIcon(10051, "PencilIcon"), onPress:() => {
                                hideReviewSheet(ui, "bettercord-addon-act");
                                setEditingId(a.id);
                                setNameDraft(a.name || "");
                                setCodeDraft(a.code || "");
                            }},
                            {label:tr("Remove add-on"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => {
                                customAddonsStopOne(a.id);
                                customAddonsState.list = customAddonsState.list.filter(x => x.id !== a.id);
                                if (editingId === a.id) { setEditingId(""); setNameDraft(""); setCodeDraft(""); }
                                customAddonsPersist();
                                notify("customAddons");
                            }}
                        ])}) : null;
                })) : null,
            customAddonsState.list.length && Row ? el(Group, {key:"ctrl", title:tr("Safety")},
                Row ? el(Row, {key:"reload-all-addons", label:tr("Reload active add-ons"), subLabel:tr("Re-runs all enabled scripts in the sandbox."),
                    icon:rowIcon(13157, "ArrowsUpDownIcon"), onPress:() => {
                        if (!enabled("customAddons") || safeModeState.active) return;
                        customAddonsState.list.forEach(a => { if (a.enabled) customAddonsRunOne(a); });
                        notify("customAddons");
                        reviewToast(ui, tr("Reloaded active add-ons"), bcIcon(7683, "CircleCheckIcon"));
                    }}) : null,
                actionRow(ui, "disable-all-addons", "Pause all add-ons", "Stops all running custom scripts without deleting them.", () => {
                    customAddonsState.list.forEach(a => { a.enabled = false; customAddonsStopOne(a.id); });
                    customAddonsPersist();
                    notify("customAddons");
                }, false, true, rowIcon(8104, "WarningIcon"))) : null,
            footnote("note", "Add-ons receive the bettercord API object (metro, flux, patcher, ui, onUnload). If any add-on throws, it is automatically paused.")
        ].filter(Boolean));
    }

    // 89. Built-in Link Shortener (linkShortener, #30): expands /shorten: <url> via TinyURL / is.gd / v.gd before sending (#8660) + message hold menu (#12633).
    const SHORTEN_RE = /\/shorten:?\s+(https?:\/\/[^\s<>]+)/gi;
    function shortenWithHost(url, provider) {
        const enc = encodeURIComponent(url);
        const endpoint = provider === "isgd" ? ("https://is.gd/create.php?format=simple&url=" + enc)
            : provider === "vgd" ? ("https://v.gd/create.php?format=simple&url=" + enc)
                : ("https://tinyurl.com/api-create.php?url=" + enc);
        return fetchWithTimeout(endpoint, {method:"GET"}, 8000, "Link shortener timed out")
            .then(r => r && r.ok ? r.text() : Promise.reject(new Error("HTTP " + (r && r.status))))
            .then(txt => {
                const out = String(txt || "").trim();
                if (/^https?:\/\//i.test(out)) return out;
                throw new Error("Invalid shortener response");
            });
    }
    function shortenUrlApi(longUrl) {
        const pref = settings.linkShortenerProvider || "tinyurl";
        const order = [pref].concat(["tinyurl", "isgd", "vgd"].filter(p => p !== pref));
        return shortenWithHost(longUrl, order[0])
            .catch(() => shortenWithHost(longUrl, order[1]))
            .catch(() => shortenWithHost(longUrl, order[2]));
    }
    function linkShortenerSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("linkShortener") || !React || !tree || !message) return tree;
        const content = typeof message.content === "string" ? message.content : "";
        const m = content.match(/https?:\/\/[^\s<>]+/i);
        if (!m) return tree;
        const targetUrl = m[0];
        return sheetAddRow(tree, props, "bettercord-shorten-link", tr("Shorten & copy link"), bcIcon(5967, "LinkIcon"), () => {
            patchHit("linkShortener");
            shortenUrlApi(targetUrl).then(shortUrl => {
                saveMediaCopyUrl(tr("Short link copied"), shortUrl);
            }).catch(() => reviewToast(reviewUI(), tr("Could not shorten link"), bcIcon(8104, "WarningIcon")));
        });
    }
    function LinkShortenerSettings() {
        useSettings("linkShortener");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("linkShortener");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5967, "LinkIcon"), "linkShortener"),
            radioGroup(ui, "prov", "Shortener provider", "linkShortenerProvider", on, [
                ["tinyurl", "TinyURL (Recommended)", "Fast, no-account shortener with is.gd / v.gd fallback."],
                ["isgd", "is.gd", "Compact short links with TinyURL / v.gd fallback."],
                ["vgd", "v.gd", "Privacy-friendly direct redirect with TinyURL / is.gd fallback."]
            ]),
            footnote("note", "Type /shorten: <url> in any chat to shorten before sending, or hold a message with a link and tap Shorten & copy link.")
        ].filter(Boolean));
    }
    function linkShortenerSend(orig, self, args) {
        const message = args[1];
        if (!enabled("linkShortener") || !message || typeof message.content !== "string" || !/\/shorten:?\s+https?:\/\//i.test(message.content)) {
            return orig.apply(self, args);
        }
        patchHit("linkShortener");
        const matches = [];
        let m;
        SHORTEN_RE.lastIndex = 0;
        while ((m = SHORTEN_RE.exec(message.content)) !== null) matches.push({full:m[0], url:m[1]});
        if (!matches.length) return orig.apply(self, args);
        return Promise.all(matches.map(item => shortenUrlApi(item.url).catch(() => item.url))).then(shortUrls => {
            let nextContent = message.content;
            for (let i = 0; i < matches.length; i++) nextContent = nextContent.replace(matches[i].full, shortUrls[i]);
            const nextArgs = Array.from(args);
            nextArgs[1] = cloneRecord(message, {content:nextContent});
            return orig.apply(self, nextArgs);
        }).catch(() => orig.apply(self, args));
    }

    // 90. Quest Rewards Claim Badge (questRewardsBadge, #29): live counter for ready-to-claim Quest rewards & Orbs.
    function questClaimableList() {
        try {
            const store = questStore(), now = Date.now(), ready = [];
            for (const q of questEntries(store)) {
                    if (!q || !q.id || !q.config) continue;
                    if (questTime(q.config.expiresAt) <= now) continue;
                    const us = q.userStatus;
                    if (us && us.completedAt && !us.claimedAt) ready.push(q);
            }
            if (ready.length > 0 && enabled("questRewardsBadge")) patchHit("questRewardsBadge");
            return ready;
        } catch (_) { return []; }
    }

    // 91. Confirm Before Sending Stickers (stickerConfirm): prompts RN.Alert before #8660 sendStickers.
    function stickerConfirmSend(orig, self, args) {
        if (!enabled("stickerConfirm") || !RN || !RN.Alert || typeof RN.Alert.alert !== "function") return orig.apply(self, args);
        patchHit("stickerConfirm");
        return new Promise(resolve => {
            try {
                RN.Alert.alert(tr("Send sticker?"), tr("Confirm before sending this sticker to the chat."), [
                    {text:tr("Cancel"), style:"cancel", onPress:() => resolve(undefined)},
                    {text:tr("Send"), onPress:() => resolve(orig.apply(self, args))}
                ], {cancelable:true, onDismiss:() => resolve(undefined)});
            } catch (_) { resolve(orig.apply(self, args)); }
        });
    }

    // 92. Confirm Before Joining Servers (inviteConfirm): prompts RN.Alert before #7660 acceptInvite.
    function inviteConfirmAccept(orig, self, args) {
        if (!enabled("inviteConfirm") || !RN || !RN.Alert || typeof RN.Alert.alert !== "function") return orig.apply(self, args);
        patchHit("inviteConfirm");
        return new Promise(resolve => {
            try {
                RN.Alert.alert(tr("Join server?"), tr("Confirm before accepting this server invite."), [
                    {text:tr("Cancel"), style:"cancel", onPress:() => resolve(undefined)},
                    {text:tr("Join"), onPress:() => resolve(orig.apply(self, args))}
                ], {cancelable:true, onDismiss:() => resolve(undefined)});
            } catch (_) { resolve(orig.apply(self, args)); }
        });
    }

    // 93. Disable Swipe-to-Reply (noSwipeToReply): hooks #12403 useIsMessageSwipeActionsEnabled.
    function noSwipeToReplyHook(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("noSwipeToReply")) { patchHit("noSwipeToReply"); return false; }
        return res;
    }

    // 94. Disable Auto-Emoji Conversion (noAutoEmoji): hooks #5131 InlineEmojiSuggestionsEnabled.
    function noAutoEmojiFalse(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("noAutoEmoji")) { patchHit("noAutoEmoji"); return false; }
        return res;
    }

    // 95. Built-in Image Editor (imageEditor, #19): native Android ImageEditorDialog via Diagnostics + #11153/#8873/#12633.
    const imageEditorDoneUris = new Set();
    function imageEditorMarkDone(uri) {
        if (typeof uri !== "string" || !uri) return;
        if (imageEditorDoneUris.size >= 64) imageEditorDoneUris.clear();
        imageEditorDoneUris.add(uri);
    }
    function imageEditorLaunch(uri, allowSkip) {
        return diagCall("editImage", JSON.stringify({uri, allowSkip:!!allowSkip})).then(raw => {
            const res = typeof raw === "string" ? safeJsonParse(raw, null) : raw;
            if (!res || res.status === "cancelled" || res.status === "error") return {status:res && res.status || "cancelled", uri};
            return res;
        });
    }
    function imageEditorIsImage(upload) {
        if (!upload) return false;
        const mime = String(upload.mimeType || (upload.item && upload.item.mimeType) || "").toLowerCase();
        if (mime.startsWith("image/") && mime !== "image/gif") return true;
        const name = String(upload.filename || (upload.item && upload.item.filename) || "").toLowerCase();
        return /\.(png|jpe?g|webp)$/i.test(name);
    }
    function imageEditorApplyRes(file, res) {
        const mime = res.mimeType || file.mimeType || "image/jpeg";
        const filename = res.filename || file.filename || "bettercord-edit.jpg";
        if (file.item && typeof file.item === "object") {
            return cloneRecord(file, {item:cloneRecord(file.item, {uri:res.uri, mimeType:mime, filename}), uri:res.uri, mimeType:mime, filename});
        }
        return cloneRecord(file, {uri:res.uri, mimeType:mime, filename});
    }
    function imageEditorAttachToChat(res) {
        const chId = typeof betterComposerCurrentChannel === "function" ? betterComposerCurrentChannel() : "";
        const creators = inspectedExport(9988, "default");
        if (!chId || !creators || typeof creators.addFile !== "function") return false;
        imageEditorMarkDone(res.uri);
        creators.addFile({
            channelId:chId,
            draftType:0,
            file:{uri:res.uri, filename:res.filename || "bettercord-edit.jpg", mimeType:res.mimeType || "image/jpeg"}
        });
        reviewToast(reviewUI(), tr("Attached edited image to chat"), bcIcon(6812, "ImageIcon"));
        return true;
    }
    function imageEditorFinishResult(res, opts) {
        if (!res || res.status !== "edited" || !res.uri) return;
        const autoAttach = opts && opts.autoAttach;
        if (autoAttach && imageEditorAttachToChat(res)) return;
        const ui = reviewUI();
        const chId = typeof betterComposerCurrentChannel === "function" ? betterComposerCurrentChannel() : "";
        const creators = inspectedExport(9988, "default");
        const shareOrCopy = () => {
            if (RN && RN.Share && typeof RN.Share.share === "function") {
                RN.Share.share({url:res.uri, message:res.uri}).catch(() => saveMediaCopyUrl(tr("Edited image saved"), res.uri));
            } else {
                saveMediaCopyUrl(tr("Edited image saved"), res.uri);
            }
        };
        if (chId && creators && typeof creators.addFile === "function") {
            openSimpleSheet("BettercordImageEdited", tr("Edited image ready"), [
                {label:tr("Attach to current chat"), IconComponent:bcIcon(6796, "ChatIcon"), onPress:() => {
                    hideReviewSheet(ui, "BettercordImageEdited");
                    imageEditorAttachToChat(res);
                }},
                {label:tr("Share or save"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => {
                    hideReviewSheet(ui, "BettercordImageEdited");
                    shareOrCopy();
                }},
                {label:tr("Copy image URI"), IconComponent:bcIcon(5967, "LinkIcon"), onPress:() => {
                    hideReviewSheet(ui, "BettercordImageEdited");
                    saveMediaCopyUrl(tr("Edited image saved"), res.uri);
                }}
            ]);
            return;
        }
        shareOrCopy();
    }
    function imageEditorAddFileHook(orig, self, args) {
        const arg = args[0];
        if (!enabled("imageEditor") || !settings.imageEditorBeforeUpload || !arg || !arg.file || !imageEditorIsImage(arg.file)) {
            return orig.apply(self, args);
        }
        const uri = arg.file.uri || (arg.file.item && arg.file.item.uri);
        if (typeof uri !== "string" || !uri || imageEditorDoneUris.has(uri)) return orig.apply(self, args);
        patchHit("imageEditor");
        return imageEditorLaunch(uri, true).then(res => {
            imageEditorMarkDone(uri);
            if (res.status === "cancelled") return null;
            if (res.status === "edited" && res.uri) {
                imageEditorMarkDone(res.uri);
                return orig.call(self, cloneRecord(arg, {file:imageEditorApplyRes(arg.file, res)}));
            }
            return orig.apply(self, args);
        }).catch(() => orig.apply(self, args));
    }
    function imageEditorAddFilesHook(orig, self, args) {
        const arg = args[0];
        if (!enabled("imageEditor") || !settings.imageEditorBeforeUpload || !arg || !Array.isArray(arg.files) || !arg.files.length) {
            return orig.apply(self, args);
        }
        let needsEdit = false;
        for (let i = 0; i < arg.files.length; i++) {
            const f = arg.files[i];
            const u = f && (f.uri || (f.item && f.item.uri));
            if (imageEditorIsImage(f) && typeof u === "string" && u && !imageEditorDoneUris.has(u)) { needsEdit = true; break; }
        }
        if (!needsEdit) return orig.apply(self, args);
        patchHit("imageEditor");
        const nextFiles = [];
        let editedCount = 0;
        let chain = Promise.resolve();
        for (let i = 0; i < arg.files.length; i++) {
            const file = arg.files[i];
            chain = chain.then(() => {
                const u = file && (file.uri || (file.item && file.item.uri));
                if (!imageEditorIsImage(file) || typeof u !== "string" || !u || imageEditorDoneUris.has(u) || editedCount >= 4) {
                    nextFiles.push(file);
                    return;
                }
                editedCount++;
                return imageEditorLaunch(u, true).then(res => {
                    imageEditorMarkDone(u);
                    if (res.status === "cancelled") return;
                    if (res.status === "edited" && res.uri) {
                        imageEditorMarkDone(res.uri);
                        nextFiles.push(imageEditorApplyRes(file, res));
                    } else {
                        nextFiles.push(file);
                    }
                });
            });
        }
        return chain.then(() => {
            if (!nextFiles.length) return null;
            return orig.call(self, cloneRecord(arg, {files:nextFiles}));
        }).catch(() => orig.apply(self, args));
    }
    function imageEditorWrapCreators(exports) {
        const def = exports && exports.default;
        if (!def || typeof def !== "object" || def.__bcImageEditorWrapped) return exports;
        let patched = def;
        if (typeof patched.addFile === "function") patched = hookExport(patched, "addFile", imageEditorAddFileHook);
        if (typeof patched.addFiles === "function") patched = hookExport(patched, "addFiles", imageEditorAddFilesHook);
        if (patched !== def) {
            try { safeDefineProperty(patched, "__bcImageEditorWrapped", {value:true}); } catch (_) { void _; }
            return replaceValue(exports, "default", patched);
        }
        return exports;
    }
    const imageEditorUploadInstrumented = new WeakSet();
    function instrumentImageEditorUpload(CloudUpload) {
        if (!features.imageEditor || typeof CloudUpload !== "function" || !CloudUpload.prototype || imageEditorUploadInstrumented.has(CloudUpload.prototype)) return;
        const prototype = CloudUpload.prototype, orig = prototype.reactNativeCompressAndExtractData;
        if (typeof orig !== "function") return;
        imageEditorUploadInstrumented.add(prototype);
        prototype.reactNativeCompressAndExtractData = function () {
            const upload = this, args = arguments;
            if (!enabled("imageEditor") || !settings.imageEditorBeforeUpload || !imageEditorIsImage(upload)) {
                return orig.apply(upload, args);
            }
            const uri = (upload.item && upload.item.uri) || upload.uri;
            if (typeof uri !== "string" || !/^(content|file):\/\//i.test(uri) || imageEditorDoneUris.has(uri)) {
                return orig.apply(upload, args);
            }
            patchHit("imageEditor");
            return imageEditorLaunch(uri, true).then(res => {
                imageEditorMarkDone(uri);
                if (res.status === "cancelled") {
                    if (typeof upload.cancel === "function") try { upload.cancel(); } catch (_) { void _; }
                    throw new Error("Image edit cancelled");
                }
                if (res.status === "edited" && typeof res.uri === "string" && res.uri) {
                    imageEditorMarkDone(res.uri);
                    const mime = res.mimeType || "image/jpeg";
                    const filename = res.filename || upload.filename || "bettercord-edit.jpg";
                    if (upload.item && typeof upload.item === "object") upload.item = cloneRecord(upload.item, {uri:res.uri, mimeType:mime, filename});
                    upload.uri = res.uri;
                    upload.mimeType = mime;
                    upload.filename = filename;
                }
                return orig.apply(upload, args);
            }, err => {
                dlog("W", "imageEditor", err);
                return orig.apply(upload, args);
            });
        };
    }
    function imageEditorMessageUrl(message) {
        if (!message) return null;
        if (Array.isArray(message.attachments)) {
            for (let i = 0; i < message.attachments.length; i++) {
                const a = message.attachments[i];
                if (a && typeof a.url === "string" && (/\.(png|jpe?g|webp)(\?|$)/i.test(a.url) || String(a.content_type || "").startsWith("image/"))) return a.url;
            }
        }
        if (Array.isArray(message.embeds)) {
            for (let i = 0; i < message.embeds.length; i++) {
                const e = message.embeds[i];
                const u = e && ((e.image && e.image.url) || (e.thumbnail && e.thumbnail.url));
                if (typeof u === "string" && /^https?:\/\//i.test(u)) return u;
            }
        }
        return null;
    }
    function imageEditorSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("imageEditor") || !settings.imageEditorMessageMenu || !React || !tree || !message) return tree;
        const imgUrl = imageEditorMessageUrl(message);
        if (!imgUrl) return tree;
        return sheetAddRow(tree, props, "bettercord-edit-image", tr("Edit image"), bcIcon(6812, "ImageIcon"), () => {
            patchHit("imageEditor");
            imageEditorLaunch(imgUrl, false).then(res => imageEditorFinishResult(res, {autoAttach:false}))
                .catch(() => reviewToast(reviewUI(), tr("Could not open image editor"), bcIcon(8104, "WarningIcon")));
        });
    }
    function ImageEditorSettings() {
        useSettings("imageEditor");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("imageEditor"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const pickAndEdit = () => {
            const pick = inspectedExport(11025, "pick"), types = inspectedExport(11025, "types");
            if (typeof pick !== "function") { reviewToast(ui, tr("Image picker unavailable"), bcIcon(8104, "WarningIcon")); return; }
            Promise.resolve().then(() => pick({type:[types && types.images || "image/*"], allowMultiSelection:false, mode:"import"})).then(picked => {
                const f = Array.isArray(picked) ? picked[0] : picked;
                if (!f || !f.uri) return;
                patchHit("imageEditor");
                return imageEditorLaunch(f.uri, false).then(res => imageEditorFinishResult(res, {autoAttach:false}));
            }).catch(err => {
                if (!pickerCancelled(err)) reviewToast(ui, tr("Could not open image editor"), bcIcon(8104, "WarningIcon"));
            });
        };
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(6812, "ImageIcon"), "imageEditor"),
            el(Group, {key:"opts", title:tr("Editor integration")},
                switchRow(Switch, "imageEditorBeforeUpload", "Edit before uploading", "Opens the image editor before uploading photos (includes Skip button).", rowIcon(6812, "ImageIcon")),
                switchRow(Switch, "imageEditorMessageMenu", "Edit images from chat", "Adds Edit image to the hold menu on chat images so you can edit, attach, or share.", rowIcon(10051, "PencilIcon")),
                actionRow(ui, "pick-edit", "Pick & edit an image", "Choose a photo from your device to zoom, crop, draw, blur, add stickers, or adjust.", pickAndEdit, !on)),
            footnote("note", "Includes pinch-to-zoom & pan, crop (Free, 1:1, 4:3, 16:9), rotate, flip, pen/highlighter/shapes, real mosaic blur, stickers, styled text, brightness/contrast/saturation/warmth/vignette, presets, undo/redo, and reset.")
        ].filter(Boolean));
    }

    // 96. Better Message Menu (betterMessageMenu): #12633 MessageActionSheet override collapsing Bettercord rows.
    function betterMessageMenuKey(node) {
        if (!node || typeof node !== "object") return "";
        if (node.props && node.props.key != null) return String(node.props.key);
        if (node.key != null) return String(node.key);
        return "";
    }
    function betterMessageMenuRowInfo(node) {
        if (!node || typeof node !== "object" || !node.props) return null;
        const p = node.props;
        if (typeof p.label !== "string" || typeof p.onPress !== "function") return null;
        const iconComp = p.icon && p.icon.props && typeof p.icon.props.IconComponent === "function" ? p.icon.props.IconComponent : bcIcon(18032, "SparklesIcon");
        return {
            key: betterMessageMenuKey(node) || p.label,
            label: p.label,
            IconComponent: iconComp,
            isDestructive: p.variant === "danger" || p.color === "danger" || p.isDestructive === true,
            onPress: p.onPress
        };
    }
    function betterMessageMenuCollect(node, out) {
        if (!node || typeof node !== "object") return;
        if (Array.isArray(node)) { for (let i = 0; i < node.length; i++) betterMessageMenuCollect(node[i], out); return; }
        const nKey = betterMessageMenuKey(node);
        if (nKey.indexOf("bettercord-") === 0 && nKey !== "bettercord-tools-hub") {
            const info = betterMessageMenuRowInfo(node);
            if (info) { out.push(info); return; }
        }
        const ch = node.props && node.props.children != null ? node.props.children : node.children;
        if (ch != null) betterMessageMenuCollect(ch, out);
    }
    function betterMenuClampPin(raw) {
        const n = Number(raw);
        return Number.isFinite(n) ? Math.max(0, Math.min(3, Math.floor(n))) : 2;
    }
    function betterMenuStripTree(tree, extra) {
        const removeKeys = new Set(extra.map(x => x.key));
        return cloneTree(tree, (node, nodeProps) => {
            if (!Array.isArray(nodeProps.children)) return nodeProps;
            const filtered = nodeProps.children.filter(c => !removeKeys.has(betterMessageMenuKey(c)));
            return filtered.length === nodeProps.children.length ? nodeProps : cloneRecord(nodeProps, {children:filtered});
        });
    }
    function betterMessageMenuSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0];
        if (!enabled("betterMessageMenu") || !React || !tree) return tree;
        try {
            const collected = [];
            betterMessageMenuCollect(tree, collected);
            collected.sort((a, b) => (a.key === "bettercord-bulk-delete" ? -1 : b.key === "bettercord-bulk-delete" ? 1 : 0));
            const pinCount = betterMenuClampPin(settings.betterMessageMenuPinCount);
            const extra = collected.slice(pinCount);
            if (extra.length < 2) return tree;
            patchHit("betterMessageMenu");
            const stripped = betterMenuStripTree(tree, extra);
            return sheetAddRow(stripped, props, "bettercord-tools-hub", tr("Bettercord Tools ({n})", {n:extra.length}), bcIcon(18032, "SparklesIcon"), () => {
                const ui = reviewUI();
                const opts = extra.map(item => ({
                    label: item.label,
                    IconComponent: item.IconComponent,
                    isDestructive: item.isDestructive,
                    onPress: () => {
                        hideReviewSheet(ui, "BettercordMessageTools");
                        item.onPress();
                    }
                }));
                opts.push({
                    label: tr("Customize pinned shortcuts"),
                    IconComponent: bcIcon(10750, "SettingsIcon"),
                    onPress: () => {
                        hideReviewSheet(ui, "BettercordMessageTools");
                        openSettings("BETTERCORD_BETTERMESSAGEMENU");
                    }
                });
                openSimpleSheet("BettercordMessageTools", tr("Bettercord Tools ({n})", {n:extra.length}), opts);
            });
        } catch (e) {
            dlog("W", "betterMessageMenu", e);
            return tree;
        }
    }
    function BetterMessageMenuSettings() {
        useSettings("betterMessageMenu");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("betterMessageMenu");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(18032, "SparklesIcon"), "betterMessageMenu"),
            radioGroup(ui, "pin", "Pinned inline actions", "betterMessageMenuPinCount", on, [
                [0, "Collapse all into Bettercord Tools", "Keeps your message hold menu completely stock except 1 Bettercord Tools row."],
                [2, "Pin top 2 inline (Recommended)", "Keeps your 2 highest-priority Bettercord actions inline and collapses the rest."],
                [3, "Pin top 3 inline", "Keeps your 3 highest-priority Bettercord actions inline and collapses the rest."]
            ]),
            footnote("note", "When 2+ extra Bettercord actions would overflow the message menu, Better Message Menu groups them into one categorized Bettercord Tools sheet.")
        ].filter(Boolean));
    }

    // 97. Better Media Viewer (betterMediaViewer): #15206 MediaModalOverlayHeader + #10238 + #19 Image Editor.
    function betterMediaViewerExtractUrl(source) {
        try {
            const s = Array.isArray(source) ? source[0] : source;
            const raw = typeof s === "string" ? s : s && (s.sourceURI || s.uri || s.url || s.proxyUrl || (s.source && (s.source.uri || s.source.url)));
            if (typeof raw !== "string") return "";
            const trimmed = raw.trim();
            return /^(?:https?:\/\/|file:\/\/|content:\/\/)/i.test(trimmed) ? trimmed : "";
        } catch (_) { return ""; }
    }
    function betterMediaViewerBtn(key, label, iconId, iconName, onPress) {
        const Btn = inspectedExport(9022, "default");
        const Icon = bcIcon(iconId, iconName);
        if (typeof Btn === "function") {
            return el(Btn, {key, accessibilityLabel:label, icon:el(Icon, {size:"sm", color:"#ffffff"}), onPress});
        }
        return el(RN.Pressable, {
            key,
            hitSlop:{top:6, bottom:6, left:6, right:6},
            accessibilityRole:"button",
            accessibilityLabel:label,
            onPress,
            style:{width:36, height:36, borderRadius:18, backgroundColor:"rgba(0,0,0,0.62)", borderWidth:1, borderColor:"rgba(255,255,255,0.14)", alignItems:"center", justifyContent:"center", marginRight:8}
        }, el(Icon, {size:"sm", color:"#ffffff"}));
    }
    function betterMediaViewerCleanUrl(raw) {
        const url = String(raw || "");
        try {
            const hostMatch = /^https?:\/\/([^/?#]+)/i.exec(url);
            const host = hostMatch ? hostMatch[1].toLowerCase() : "";
            // Preserve Discord CDN auth params (ex/is/hm) so shared/copied links don't 404; strip resize params only.
            if (host === "cdn.discordapp.com" || host === "media.discordapp.net" || host.endsWith(".discordapp.com") || host.endsWith(".discordapp.net")) {
                return url.replace(/([?&])(?:width|height|quality|format)=[^&]*/gi, "$1").replace(/[?&]+$/, "").replace(/\?&/, "?").replace(/&&+/g, "&");
            }
            if (typeof cleanLinksUrl === "function") return cleanLinksUrl(url);
        } catch (_) { void _; }
        return url.replace(/([?&])(?:utm_[^=]+|fbclid|gclid|igshid|igsh|si|width|height)=[^&]*/gi, "$1").replace(/[?&]+$/, "").replace(/\?&/, "?").replace(/&&+/g, "&");
    }
    function betterMediaViewerHeader(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0] || {};
        if (!enabled("betterMediaViewer") || !React || !RN || !tree) return tree;
        try {
            const url = betterMediaViewerExtractUrl(props.source);
            if (!url) return tree;
            const launchEdit = () => {
                patchHit("betterMediaViewer");
                const ui = reviewUI();
                imageEditorLaunch(url, false).then(res => imageEditorFinishResult(res, {autoAttach:false}))
                    .catch(() => reviewToast(ui, tr("Could not open image editor"), bcIcon(8104, "WarningIcon")));
            };
            const openTools = () => {
                patchHit("betterMediaViewer");
                const ui = reviewUI();
                const hdUrl = (typeof fullImagesUrl === "function" && fullImagesUrl(url)) || url;
                const cleanUrl = betterMediaViewerCleanUrl(url);
                const hostPart = (/^https?:\/\/([^/?#]+)/i.exec(url) || [])[1] || "local";
                const filePart = (url.split("?")[0].split("/").pop() || "media").slice(0, 48);
                const opts = [
                    {label:tr("Copy media link"), IconComponent:bcIcon(5967, "LinkIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordMediaTools");
                        saveMediaCopyUrl(tr("Media link copied"), url);
                    }},
                    {label:tr("Copy clean link"), IconComponent:bcIcon(5967, "LinkIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordMediaTools");
                        saveMediaCopyUrl(tr("Clean link copied"), cleanUrl);
                    }},
                    features.fullImages ? {label:tr("Copy HD source URL"), IconComponent:bcIcon(13564, "ImagesIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordMediaTools");
                        saveMediaCopyUrl(tr("HD link copied"), hdUrl);
                    }} : null,
                    features.reverseImageSearch ? {label:tr("Reverse image search"), IconComponent:bcIcon(7422, "MagnifyingGlassIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordMediaTools");
                        reverseImageOpen(url);
                    }} : null,
                    features.imageEditor ? {label:tr("Edit image"), IconComponent:bcIcon(10051, "PencilIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordMediaTools");
                        launchEdit();
                    }} : null,
                    {label:tr("Media info: {file}", {file:filePart}), IconComponent:bcIcon(5975, "CircleInformationIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordMediaTools");
                        reviewToast(ui, hostPart + " \u00b7 " + filePart, bcIcon(5975, "CircleInformationIcon"));
                    }}
                ].filter(Boolean);
                openSimpleSheet("BettercordMediaTools", tr("Better Media Tools"), opts);
            };
            const buttons = [];
            if (features.imageEditor && settings.betterMediaViewerPencil !== false) {
                buttons.push(betterMediaViewerBtn("bettercord-mv-edit", tr("Edit image"), 10051, "PencilIcon", launchEdit));
            }
            if (settings.betterMediaViewerCopy === true) {
                buttons.push(betterMediaViewerBtn("bettercord-mv-copy", tr("Copy clean link"), 5967, "LinkIcon", () => {
                    patchHit("betterMediaViewer");
                    const cleanUrl = betterMediaViewerCleanUrl(url);
                    saveMediaCopyUrl(tr("Clean link copied"), cleanUrl);
                }));
            }
            buttons.push(betterMediaViewerBtn("bettercord-mv-tools", tr("Better Media Tools"), 18032, "SparklesIcon", openTools));
            const OverlayBtn = inspectedExport(9022, "default");
            let injected = false;
            const patched = cloneTree(tree, (node, nodeProps) => {
                if (injected || !Array.isArray(nodeProps.children) || nodeProps.children.length === 0) return nodeProps;
                const hasAction = nodeProps.children.some(c => c && typeof c === "object" && ((OverlayBtn && c.type === OverlayBtn) || (c.props && typeof c.props.onPress === "function")));
                if (!hasAction) return nodeProps;
                injected = true;
                return cloneRecord(nodeProps, {children:buttons.concat(nodeProps.children)});
            }, 0, () => injected);
            if (injected) return patched;
            return el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                tree,
                el(RN.View, {style:{flexDirection:"row", alignItems:"center"}}, buttons));
        } catch (e) {
            dlog("W", "betterMediaViewer", e);
            return tree;
        }
    }
    function BetterMediaViewerSettings() {
        useSettings("betterMediaViewer");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("betterMediaViewer"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(6812, "ImageIcon"), "betterMediaViewer"),
            el(Group, {key:"opts", title:tr("Viewer Header Controls")},
                features.imageEditor ? switchRow(Switch, "betterMediaViewerPencil", "Show Edit (pencil) button", "Places a 1-tap Edit button directly in the full-screen media viewer header.", rowIcon(10051, "PencilIcon")) : null,
                switchRow(Switch, "betterMediaViewerCopy", "Show inline Copy Link button", "Places a 1-tap Copy clean link button directly beside the header controls.", rowIcon(5967, "LinkIcon"))),
            footnote("note", "Adds Better Media Tools to copy links and inspect media, plus image editing, HD links, and reverse search when those patches are included.")
        ].filter(Boolean));
    }

    // 98. Better Chat Composer (betterComposer): #14570 container + #9004 DraftManager + #8725 DraftStore + #5209.
    function betterComposerCurrentChannel() {
        try {
            const sel = inspectedExport(5147, "default");
            return sel && typeof sel.getChannelId === "function" ? String(sel.getChannelId() || "") : "";
        } catch (_) { return ""; }
    }
    function betterComposerActiveInput(chId) {
        try {
            const unwrap = r => (r && r.current ? r.current : r) || null;
            const getBestForCh = inspectedExport(5827, "getBestActiveInputForChannelId");
            if (chId && typeof getBestForCh === "function") {
                const hit = unwrap(getBestForCh(chId));
                if (hit) return hit;
            }
            const getBestAny = inspectedExport(5827, "getBestActiveInput");
            if (typeof getBestAny === "function") return unwrap(getBestAny());
        } catch (_) { void _; }
        return null;
    }
    function betterComposerReadDraft(chId) {
        try {
            const liveRef = betterComposerActiveInput(chId);
            if (liveRef) {
                if (typeof liveRef.getText === "function") {
                    const liveTxt = liveRef.getText();
                    if (typeof liveTxt === "string") return liveTxt;
                }
                if (typeof liveRef.text === "string") return liveRef.text;
            }
            const ds = cleanLinksState.draftStore || inspectedExport(8282, "default");
            return chId && ds && typeof ds.getDraft === "function" ? String(ds.getDraft(chId, 0) || "") : "";
        } catch (_) { return ""; }
    }
    function betterComposerWriteDraft(chId, nextText, opts) {
        const text = String(nextText == null ? "" : nextText);
        let wrote = false;
        try {
            const liveRef = betterComposerActiveInput(chId);
            if (liveRef) {
                if (typeof liveRef.setText === "function") {
                    liveRef.setText(text);
                    wrote = true;
                } else if (typeof liveRef.clearText === "function" && !text) {
                    liveRef.clearText();
                    wrote = true;
                }
                if (wrote && opts && opts.focus && typeof liveRef.focus === "function") {
                    try { liveRef.focus(); } catch (_) { void _; }
                }
            }
        } catch (_) { void _; }
        try {
            const da = cleanLinksState.draftActions || inspectedExport(8305, "default");
            const fn = da && (da.changeDraft || da.saveDraft);
            if (chId && typeof fn === "function") {
                fn(chId, text, 0);
                if (typeof da.saveDraft === "function" && fn !== da.saveDraft) da.saveDraft(chId, text, 0);
                wrote = true;
            }
        } catch (_) { void _; }
        if (wrote && typeof charCounterRefresh === "function") charCounterRefresh(text);
        return wrote;
    }
    function BetterComposerStrip() {
        useSettings("betterComposer", "aiReply", "quickReplies", "imageEditor", "linkShortener");
        useLanguage();
        const [collapsed, setCollapsed] = React.useState(() => !!settings.betterComposerStartCollapsed);
        const ui = reviewUI();
        if (!React || !RN || !enabled("betterComposer")) return null;
        const chNow = betterComposerCurrentChannel();
        const draftNow = chNow ? betterComposerReadDraft(chNow) : "";
        const silentActive = draftNow.startsWith("@silent ") || draftNow === "@silent";
        const chip = (key, iconId, iconName, label, onPress, active) => el(RN.Pressable, {
            key,
            hitSlop:{top:4, bottom:4, left:2, right:2},
            accessibilityRole:"button",
            onPress,
            style:{flexDirection:"row", alignItems:"center", gap:5, paddingHorizontal:10, paddingVertical:4, borderRadius:12,
                backgroundColor:active ? "rgba(88,101,242,0.28)" : "#2b2d31",
                borderWidth:1, borderColor:active ? "#5865f2" : "rgba(255,255,255,0.08)", marginRight:6}
        }, el(bcIcon(iconId, iconName), {size:"xs", color:active ? "#c9cdfb" : "#dbdee1"}),
            el(RN.Text, {numberOfLines:1, style:{color:active ? "#ffffff" : "#dbdee1", fontSize:12, fontWeight:"600"}}, label));
        if (collapsed) {
            return el(RN.View, {key:"bettercord-composer-collapsed", style:{flexDirection:"row", paddingHorizontal:10, paddingTop:4, paddingBottom:2}},
                chip("expand", 18032, "SparklesIcon", tr("Quick Bar"), () => setCollapsed(false), false));
        }
        const appendDraft = snippet => {
            const chId = betterComposerCurrentChannel();
            if (!chId) { reviewToast(ui, tr("No active channel"), bcIcon(8104, "WarningIcon")); return; }
            const cur = betterComposerReadDraft(chId);
            const next = cur ? (cur.endsWith(" ") || cur.endsWith("\n") ? cur + snippet : cur + " " + snippet) : snippet;
            if (betterComposerWriteDraft(chId, next)) {
                patchHit("betterComposer");
                haptic("SELECTION");
            }
        };
        const items = [];
        if (settings.betterComposerTimestamps !== false) {
            items.push(chip("ts", 5980, "ClockIcon", tr("Timestamp"), () => {
                patchHit("betterComposer");
                const style = settings.timestampBuilderStyle || "R";
                const offsets = [[0, "Now"], [15, "+15m"], [60, "+1h"], [360, "+6h"], [1440, "+1d"]];
                const opts = offsets.map(([mins, lbl]) => {
                    const unix = Math.floor(Date.now() / 1000) + mins * 60;
                    const tag = `<t:${unix}:${style}>`;
                    return {label:tr(lbl) + "  " + tag, IconComponent:bcIcon(5980, "ClockIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordComposerTS");
                        appendDraft(tag);
                    }};
                });
                openSimpleSheet("BettercordComposerTS", tr("Insert dynamic timestamp"), opts);
            }));
        }
        if (settings.betterComposerSilent !== false) {
            items.push(chip("silent", 10912, "BellSlashIcon", "@silent", () => {
                const chId = betterComposerCurrentChannel();
                if (!chId) return;
                const cur = betterComposerReadDraft(chId);
                const next = cur.startsWith("@silent ") ? cur.slice(8) : cur === "@silent" ? "" : "@silent " + cur;
                if (betterComposerWriteDraft(chId, next)) {
                    patchHit("betterComposer");
                    reviewToast(ui, cur.startsWith("@silent") ? tr("Removed @silent") : tr("Marked message @silent"), bcIcon(10912, "BellSlashIcon"));
                }
            }, silentActive));
        }
        if (features.linkShortener && settings.betterComposerShorten !== false) {
            items.push(chip("shorten", 5967, "LinkIcon", tr("Shorten"), () => {
                const chId = betterComposerCurrentChannel();
                if (!chId) return;
                const cur = betterComposerReadDraft(chId);
                const m = /https?:\/\/[^\s<>()]+/i.exec(cur);
                if (!m) { reviewToast(ui, tr("No URL in draft"), bcIcon(8104, "WarningIcon")); return; }
                patchHit("betterComposer");
                shortenUrlApi(m[0]).then(shortUrl => {
                    if (shortUrl && shortUrl !== m[0]) {
                        betterComposerWriteDraft(chId, cur.replace(m[0], shortUrl));
                        reviewToast(ui, tr("Shortened URL in draft"), bcIcon(7683, "CircleCheckIcon"));
                    } else {
                        reviewToast(ui, tr("Could not shorten URL"), bcIcon(8104, "WarningIcon"));
                    }
                }).catch(() => reviewToast(ui, tr("Could not shorten URL"), bcIcon(8104, "WarningIcon")));
            }));
        }
        const snips = features.quickReplies && typeof quickRepliesParse === "function" ? quickRepliesParse() : [];
        if (snips.length) {
            items.push(chip("snip", 6796, "ChatIcon", tr("Snippets"), () => {
                patchHit("betterComposer");
                const opts = snips.map(s => ({
                    label:s.title,
                    IconComponent:bcIcon(6796, "ChatIcon"),
                    onPress:() => {
                        hideReviewSheet(ui, "BettercordComposerSnip");
                        appendDraft(s.body);
                    }
                }));
                openSimpleSheet("BettercordComposerSnip", tr("Insert quick snippet"), opts);
            }));
        }
        if (settings.betterComposerSpoiler !== false) {
            items.push(chip("spoiler", 6984, "EyeSlashIcon", tr("Spoiler"), () => {
                const chId = betterComposerCurrentChannel();
                if (!chId) return;
                const cur = betterComposerReadDraft(chId);
                if (!cur.trim()) { reviewToast(ui, tr("Type a message first"), bcIcon(8104, "WarningIcon")); return; }
                const unwrapped = cur.startsWith("||") && cur.endsWith("||") && cur.length >= 4;
                const next = unwrapped ? cur.slice(2, -2) : "||" + cur + "||";
                if (betterComposerWriteDraft(chId, next)) {
                    patchHit("betterComposer");
                    haptic("SELECTION");
                }
            }));
        }
        if (features.imageEditor && settings.betterComposerEditor !== false) {
            items.push(chip("editor", 6812, "ImageIcon", tr("Edit Photo"), () => {
                const pick = inspectedExport(11025, "pick"), types = inspectedExport(11025, "types");
                if (typeof pick !== "function") { reviewToast(ui, tr("Image picker unavailable"), bcIcon(8104, "WarningIcon")); return; }
                patchHit("betterComposer");
                Promise.resolve().then(() => pick({type:[types && types.images || "image/*"], allowMultiSelection:false, mode:"import"})).then(picked => {
                    const f = Array.isArray(picked) ? picked[0] : picked;
                    if (!f || !f.uri) return;
                    return imageEditorLaunch(f.uri, false).then(res => imageEditorFinishResult(res, {autoAttach:true}));
                }).catch(err => {
                    if (!pickerCancelled(err)) reviewToast(ui, tr("Could not open image editor"), bcIcon(8104, "WarningIcon"));
                });
            }));
        }
        if (settings.betterComposerCode !== false) {
            const codeActive = draftNow.startsWith("```") && draftNow.endsWith("```") && draftNow.length >= 6;
            items.push(chip("code", 10984, "FileIcon", tr("Code"), () => {
                const chId = betterComposerCurrentChannel();
                if (!chId) return;
                const cur = betterComposerReadDraft(chId);
                if (!cur.trim()) { reviewToast(ui, tr("Type a message first"), bcIcon(8104, "WarningIcon")); return; }
                const next = cur.startsWith("```") && cur.endsWith("```") && cur.length >= 6
                    ? cur.replace(/^```(?:\w*\n)?/, "").replace(/\n?```$/, "")
                    : "```\n" + cur + "\n```";
                if (betterComposerWriteDraft(chId, next)) { patchHit("betterComposer"); haptic("SELECTION"); }
            }, codeActive));
        }
        if (settings.betterComposerQuote !== false) {
            items.push(chip("quote", 15023, "QuoteIcon", tr("Quote"), () => {
                const chId = betterComposerCurrentChannel();
                if (!chId) return;
                const cur = betterComposerReadDraft(chId);
                if (!cur.trim()) { reviewToast(ui, tr("Type a message first"), bcIcon(8104, "WarningIcon")); return; }
                const next = cur.split("\n").every(l => l.startsWith("> "))
                    ? cur.split("\n").map(l => l.slice(2)).join("\n")
                    : cur.split("\n").map(l => "> " + l).join("\n") + "\n";
                if (betterComposerWriteDraft(chId, next)) { patchHit("betterComposer"); haptic("SELECTION"); }
            }, false));
        }
        if (settings.betterComposerClear === true && draftNow.length > 0) {
            items.push(chip("clear", 5978, "TrashIcon", tr("Clear"), () => {
                const chId = betterComposerCurrentChannel();
                if (!chId) return;
                if (betterComposerWriteDraft(chId, "")) { patchHit("betterComposer"); haptic("SELECTION"); }
            }, false));
        }
        if (features.aiReply && enabled("aiReply") && settings.betterComposerAi !== false && chNow && !aiReplyIsChannelMuted(chNow)) {
            if (aiReplyChannelAllowed(chNow)) {
                items.push(chip("aidraft", 18032, "SparklesIcon", aiReplyState.busy ? tr("Cancel AI") : tr("AI Draft"), () => {
                    if (aiReplyState.busy) aiReplyCancel();
                    else aiReplyDraftToBox(chNow, null);
                }, aiReplyState.busy));
                if (!aiReplyState.busy) {
                    items.push(chip("aiideas", 18032, "SparklesIcon", tr("3 Ideas"), () => {
                        aiReplySuggest3(chNow, null);
                    }));
                }
            }
            if (draftNow.trim().length >= 6 && !aiReplyState.busy) {
                items.push(chip("aiproof", 17764, "WrenchIcon", tr("Proofread"), () => {
                    aiReplyPolishDraft(chNow, "grammar");
                }));
            }
            items.push(chip("aitools", 17764, "WrenchIcon", tr("AI Tools"), () => {
                openAiToolsSheet(chNow, null);
            }));
            items.push(chip("aiask", 7422, "MagnifyingGlassIcon", tr("Ask AI"), () => {
                openAiPromptSheet(chNow);
            }));
            if (aiReplyState.undoChannelId === chNow) {
                items.push(chip("aiundo", 13157, "ArrowsUpDownIcon", tr("Undo AI"), () => {
                    aiReplyUndoDraft(chNow);
                }));
            }
        }
        items.push(chip("hide", 10653, "XLargeIcon", tr("Hide"), () => setCollapsed(true)));
        if (RN.ScrollView) {
            return el(RN.ScrollView, {
                key:"bettercord-composer-bar",
                horizontal:true,
                showsHorizontalScrollIndicator:false,
                keyboardShouldPersistTaps:"always",
                contentContainerStyle:{flexDirection:"row", alignItems:"center", paddingHorizontal:10, paddingTop:4, paddingBottom:4}
            }, items);
        }
        return el(RN.View, {key:"bettercord-composer-bar", style:{flexDirection:"row", alignItems:"center", paddingHorizontal:10, paddingTop:4, paddingBottom:4}}, items);
    }
    function betterComposerBar(orig, self, args) {
        const tree = orig.apply(self, args);
        if (!enabled("betterComposer") || !React || !RN || !tree) return tree;
        try {
            let added = false;
            const cloned = cloneTree(tree, (node, nodeProps) => {
                if (added || !("onStartShouldSetResponder" in nodeProps) || !("onResponderRelease" in nodeProps) || !("accessibilityElementsHidden" in nodeProps) || nodeProps.collapsable !== false) return nodeProps;
                added = true;
                const kids = Array.isArray(nodeProps.children) ? nodeProps.children : nodeProps.children == null ? [] : [nodeProps.children];
                return cloneRecord(nodeProps, {children:[el(BetterComposerStrip, {key:"bettercord-composer-strip"})].concat(kids)});
            }, 0, () => added);
            return added ? cloned : el(React.Fragment, null, el(BetterComposerStrip, {key:"bettercord-composer-strip"}), tree);
        } catch (e) {
            dlog("W", "betterComposer", e);
            return tree;
        }
    }
    function BetterComposerSettings() {
        useSettings("betterComposer");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("betterComposer"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const composerRows = [
            switchRow(Switch, "betterComposerStartCollapsed", "Start Quick Bar collapsed", "Shows only a compact Sparkles pill above the composer until tapped.", rowIcon(18032, "SparklesIcon")),
            switchRow(Switch, "betterComposerTimestamps", "Timestamp inserter button", "1-tap <t:unix:style> countdown and time insertion into your draft.", rowIcon(5980, "ClockIcon")),
            switchRow(Switch, "betterComposerSilent", "@silent prefix toggle", "1-tap toggle to prepend or remove @silent in the active draft.", rowIcon(10912, "BellSlashIcon")),
            features.linkShortener ? switchRow(Switch, "betterComposerShorten", "Shorten link button", "Replaces the first URL in your active draft using your Link Shortener provider.", rowIcon(5967, "LinkIcon")) : null,
            switchRow(Switch, "betterComposerSpoiler", "Spoiler wrap button", "1-tap toggle wrapping your current message draft in ||spoiler|| tags.", rowIcon(6984, "EyeSlashIcon")),
            switchRow(Switch, "betterComposerCode", "Code block wrap button", "1-tap wrap or unwrap of your active message draft in triple-backtick code blocks.", rowIcon(10984, "FileIcon")),
            switchRow(Switch, "betterComposerQuote", "Quote format button", "Prefixes each line in your message draft with > quote formatting.", rowIcon(15023, "QuoteIcon")),
            switchRow(Switch, "betterComposerClear", "Clear draft button", "Shows a 1-tap Clear button whenever your composer box contains text.", rowIcon(5978, "TrashIcon")),
            features.imageEditor ? switchRow(Switch, "betterComposerEditor", "Edit photo button", "Pick and edit any device photo right above the chat bar before sharing.", rowIcon(6812, "ImageIcon")) : null,
            features.aiReply ? switchRow(Switch, "betterComposerAi", "AI Draft, Tools & Ask AI chips", "Shows quick AI Reply, Summarize/Polish Tools, and Ask AI chips when AI Companion is on.", rowIcon(18032, "SparklesIcon")) : null
        ].filter(Boolean);
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(11534, "KeyboardIcon"), "betterComposer"),
            el(Group, {key:"btns", title:tr("Quick Bar Buttons")}, composerRows),
            footnote("note", "Quick Replies snippets automatically appear in the bar when both Quick Replies and saved snippets exist.")
        ].filter(Boolean));
    }

    // 99. Better User Profile Card (betterProfile): #15872 + Snowflake + Local Nicknames/Timezones + #1414.
    function shopAvatarDecorationHook(orig, self, args) {
        const props = args && args[0];
        if (!props || typeof props !== "object") return orig.apply(self, args);
        const freeze = enabled("performanceBoost") && settings.perfFreezeMedia;
        const injectAvatar = enabled("betterProfile") && props.avatarSource == null;
        if (!injectAvatar && !(freeze && props.animate)) return orig.apply(self, args);
        let next = props;
        try {
            if (injectAvatar) {
                const me = currentUser();
                const avMod = inspectedExport(1416, "default") || safeRequire(1416);
                const av = me && (avMod && avMod.default ? avMod.default : avMod);
                if (me && av && typeof av.getUserAvatarSource === "function") {
                    const src = av.getUserAvatarSource(me, !!(props.animate && !freeze), props.size || 80);
                    if (src) { next = cloneRecord(next, {avatarSource:src}); patchHit("betterProfile"); }
                }
            }
            if (freeze && next.animate) {
                if (next === props) next = Object.assign({}, next);
                next.animate = false;
                patchHit("performanceBoost");
            }
        } catch (_) { next = props; }
        return orig.call(self, next);
    }
    function betterProfileCard(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0];
        if (!enabled("betterProfile") || !React || !RN || !props) return tree;
        try {
            const userId = String(props.userId || (props.user && props.user.id) || "");
            if (!userId) return tree;
            const uStore = userStore || inspectedExport(1389, "default");
            const user = props.user || (uStore && typeof uStore.getUser === "function" ? uStore.getUser(userId) : null);
            const created = formatCreationAge(userId);
            const friendSince = formatFriendSince(userId);
            const nick = features.localNicknames ? (parseUserMapSetting(settings.localNicknamesMap)[userId] || "") : "";
            const tzRaw = features.userTimezones ? (parseUserMapSetting(settings.userTimezonesMap)[userId] || "") : "";
            const tzStr = tzRaw ? formatUserTimezone(tzRaw) : "";
            const tzDiff = tzStr && settings.userTimezonesShowDiff !== false ? formatTimezoneDiff(tzRaw, true) : "";
            patchHit("betterProfile");
            const ui = reviewUI();
            const Text = inspectedExport(5762, "Text");
            const displayName = (user && (user.globalName || user.username)) || userId;
            const metaLine = (k, lbl) => el(RN.View, {key:k, style:{paddingHorizontal:8, paddingVertical:3, borderRadius:8, backgroundColor:"#2b2d31"}},
                Text ? el(Text, {variant:"text-xs/medium", color:"text-normal"}, lbl) :
                    el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"600"}}, lbl));
            const badges = [];
            if (created && settings.betterProfileShowAge !== false) badges.push(metaLine("created", tr("Created: {date}", {date:created})));
            if (friendSince && settings.betterProfileShowFriends !== false) badges.push(metaLine("friend", tr("Friends: {date}", {date:friendSince})));
            if (nick && settings.betterProfileShowBadges !== false) badges.push(metaLine("nick", tr("Nick: {name}", {name:nick})));
            if (tzStr && settings.betterProfileShowBadges !== false) {
                const tzBadgeLbl = tzDiff ? tr("Local: {tz}", {tz:tzStr + " (" + tzDiff + ")"}) : tr("Local: {tz}", {tz:tzStr});
                badges.push(el(RN.Pressable || RN.View, {key:"tz", accessibilityRole:"button", onPress:() => promptTimezoneSheet(userId, displayName),
                    style:{paddingHorizontal:8, paddingVertical:3, borderRadius:8, backgroundColor:"#2b2d31"}},
                    Text ? el(Text, {variant:"text-xs/medium", color:"text-normal"}, tzBadgeLbl) :
                        el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"600"}}, tzBadgeLbl)));
            }
            const actBtn = (k, lbl, onPress) => el(RN.Pressable, {
                key:k,
                accessibilityRole:"button",
                onPress,
                style:{paddingHorizontal:10, paddingVertical:5, borderRadius:8, backgroundColor:"#5865f229"}
            }, el(RN.Text, {style:{color:"#c9cdfb", fontSize:12, fontWeight:"700"}}, lbl));
            const actions = settings.betterProfileShowActions === false ? [] : [
                actBtn("copy-id", tr("Copy ID"), () => saveMediaCopyUrl(tr("Copied user ID"), userId)),
                actBtn("copy-mention", tr("Copy Mention"), () => saveMediaCopyUrl(tr("Copied mention"), "<@" + userId + ">")),
                user && user.username ? actBtn("copy-user", tr("Copy Handle"), () => saveMediaCopyUrl(tr("Copied username"), "@" + user.username)) : null,
                user ? actBtn("copy-av", tr("Copy Avatar"), () => {
                    const url = resolveMediaUrl("avatar", user);
                    if (url) saveMediaCopyUrl(tr("Copied avatar URL"), url);
                    else reviewToast(ui, tr("No custom avatar"), bcIcon(8104, "WarningIcon"));
                }) : null,
                user && user.banner ? actBtn("copy-ban", tr("Copy Banner"), () => {
                    const url = resolveMediaUrl("banner", user);
                    if (url) saveMediaCopyUrl(tr("Copied banner URL"), url);
                    else reviewToast(ui, tr("No custom banner"), bcIcon(8104, "WarningIcon"));
                }) : null,
                (features.mutualGroupDMs && settings.betterProfileShowMutuals !== false && typeof mutualGroupsOpen === "function")
                    ? actBtn("mutuals", tr("Mutual Groups"), () => mutualGroupsOpen(userId)) : null,
                (features.localNicknames || features.userTimezones) ? actBtn("tools", tr("Nick / Timezone"), () => {
                    const sheetOpts = [
                        features.localNicknames ? {label:tr("Set local nickname"), IconComponent:bcIcon(10051, "PencilIcon"), onPress:() => {
                            hideReviewSheet(ui, "BettercordProfileTools");
                            promptNicknameSheet(userId, displayName);
                        }} : null,
                        features.userTimezones ? {label:tr("Set user timezone"), IconComponent:bcIcon(5980, "ClockIcon"), onPress:() => {
                            hideReviewSheet(ui, "BettercordProfileTools");
                            promptTimezoneSheet(userId, displayName);
                        }} : null
                    ].filter(Boolean);
                    if (sheetOpts.length) openSimpleSheet("BettercordProfileTools", tr("Better Profile ({name})", {name:displayName}), sheetOpts);
                }) : null
            ].filter(Boolean);
            const layout = settings.betterProfileLayout === "compact" || settings.betterProfileLayout === "showcase" ? settings.betterProfileLayout : "classic";
            const cardStyle = layout === "compact"
                ? {marginHorizontal:14, marginVertical:4, paddingHorizontal:10, paddingVertical:8, borderRadius:10, backgroundColor:"#1e1f22", borderWidth:1, borderColor:"rgba(255,255,255,0.06)", gap:6}
                : layout === "showcase"
                    ? {marginHorizontal:14, marginVertical:10, padding:14, borderRadius:16, backgroundColor:"#1e1f22", borderWidth:1.5, borderColor:"rgba(88,101,242,0.55)", gap:10}
                    : {marginHorizontal:14, marginVertical:8, padding:12, borderRadius:12, backgroundColor:"#1e1f22", borderWidth:1, borderColor:"rgba(255,255,255,0.08)", gap:8};
            const card = el(RN.View, {
                key:"bettercord-better-profile",
                style:cardStyle
            },
                layout === "compact" ? null : el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                        el(bcIcon(10686, "UserCircleIcon"), {size:"xs", color:layout === "showcase" ? "#8ea1e1" : "#949ba4"}),
                        el(RN.Text, {style:{color:"#f2f3f5", fontSize:12, fontWeight:"700"}}, tr("Better Profile")))),
                badges.length ? el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}}, badges) : null,
                actions.length ? el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}}, actions) : null);
            return tree ? el(React.Fragment, null, tree, card) : card;
        } catch (e) {
            dlog("W", "betterProfile", e);
            return tree;
        }
    }
    function BetterProfileSettings() {
        useSettings("betterProfile");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("betterProfile"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const curLayout = settings.betterProfileLayout === "compact" || settings.betterProfileLayout === "showcase" ? settings.betterProfileLayout : "classic";
        const layoutBtn = (id, label) => el(RN.Pressable, {
            key:"bp-layout-" + id,
            accessibilityRole:"button",
            onPress:() => { haptic("SELECTION"); setSetting("betterProfileLayout", id); },
            style:{paddingHorizontal:12, paddingVertical:8, minHeight:40, borderRadius:10, justifyContent:"center",
                backgroundColor:curLayout === id ? "#5865f2" : "rgba(255,255,255,0.06)",
                borderWidth:1, borderColor:curLayout === id ? "#7983f5" : "rgba(255,255,255,0.08)"}
        }, el(RN.Text, {style:{color:"#f2f3f5", fontSize:13, fontWeight:"700"}}, tr(label)));
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(10686, "UserCircleIcon"), "betterProfile"),
            el(Group, {key:"layout", title:tr("Card Layout Preset")},
                el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:8, padding:12}},
                    layoutBtn("classic", "Classic"),
                    layoutBtn("compact", "Compact"),
                    layoutBtn("showcase", "Showcase"))),
            el(Group, {key:"opts", title:tr("Card Sections & Quick Actions")},
                switchRow(Switch, "betterProfileShowAge", "Show account creation age", "Decodes the user's Discord Snowflake creation date directly on the profile card.", rowIcon(5980, "ClockIcon")),
                switchRow(Switch, "betterProfileShowFriends", "Show Friends Since date", "Displays how long you have been friends when connected.", rowIcon(10686, "UserCircleIcon")),
                switchRow(Switch, "betterProfileShowBadges", "Show local nickname & timezone", "Displays your saved nickname and current local time badge.", rowIcon(10051, "PencilIcon")),
                switchRow(Switch, "betterProfileShowActions", "Show quick copy buttons", "Displays Copy ID, Copy Handle, Copy Avatar/Banner, and Nick / Timezone buttons.", rowIcon(5971, "CopyIcon")),
                features.mutualGroupDMs ? switchRow(Switch, "betterProfileShowMutuals", "Show Mutual Groups shortcut", "Adds a quick button to view shared Group DMs when Mutual Group DMs is enabled.", rowIcon(6796, "ChatIcon")) : null),
            footnote("note", "All Better Profile dates, nicknames, and timezones are computed offline from local Discord stores.")
        ].filter(Boolean));
    }

    // 100. Better Voice Control Bar (betterVoicePanel): #20117 DeafenSwitch companion quick sheet.
    function betterVoiceControl(orig, self, args) {
        useSettings("betterVoicePanel", "voiceSleepTimer", "voiceVolumeBoost");
        useLanguage();
        const [, redraw] = React.useState(0);
        React.useEffect(() => {
            const fn = () => redraw(n => n + 1);
            fakeDeaf.listeners.add(fn);
            return () => { fakeDeaf.listeners.delete(fn); };
        }, []);
        const row = orig.apply(self, args);
        const hasVoiceCtrl = features.fakeDeafen || features.voiceSleepTimer || features.voiceVolumeBoost;
        if (!enabled("betterVoicePanel") || !hasVoiceCtrl || !React || !row || typeof row !== "object" || !row.props || !row.type) return row;
        try {
            patchHit("betterVoicePanel");
            const leftMin = features.voiceSleepTimer && sleepTimerState.endsAt > Date.now() ? Math.ceil((sleepTimerState.endsAt - Date.now()) / 60000) : 0;
            let vcName = "";
            try {
                const sel = inspectedExport(5147, "default");
                const vcId = sel && typeof sel.getVoiceChannelId === "function" ? sel.getVoiceChannelId() : "";
                const cs = channelStore || inspectedExport(5093, "default");
                const ch = vcId && cs && typeof cs.getChannel === "function" ? cs.getChannel(vcId) : null;
                if (ch && ch.name) vcName = String(ch.name).slice(0, 24);
            } catch (_) { void _; }
            const parts = [];
            if (vcName) parts.push(vcName);
            if (features.fakeDeafen && settings.betterVoicePanelShowDeafen !== false) parts.push(fakeDeaf.on ? tr("Fake Deafen: ON") : tr("Fake Deafen: OFF"));
            if (features.voiceSleepTimer && settings.betterVoicePanelShowSleep !== false) parts.push(leftMin > 0 ? tr("Sleep: {n}m", {n:leftMin}) : tr("Sleep: Off"));
            if (features.voiceVolumeBoost && settings.betterVoicePanelShowVolume !== false) parts.push(tr("Voice Volume Cap: {n}%", {n:settings.voiceVolumeBoostMax || 400}));
            const summary = parts.join(" \u00b7 ") || tr("Tap to open Better Voice controls");
            const hasAnyFeature = Object.keys(FEATURE_ICONS).some(k => features[k]);
            const openPanel = () => {
                const ui = reviewUI();
                const opts = [
                    features.fakeDeafen && settings.betterVoicePanelShowDeafen !== false ? {label:fakeDeaf.on ? tr("Disable Fake Deafen") : tr("Enable Fake Deafen"), IconComponent:bcIcon(6826, "VoiceNormalIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordVoicePanel");
                        fakeDeafRowChange(!fakeDeaf.on);
                        redraw(n => n + 1);
                    }} : null,
                    features.voiceSleepTimer && settings.betterVoicePanelShowSleep !== false ? (leftMin > 0
                        ? {label:tr("Cancel Sleep Timer ({n}m left)", {n:leftMin}), IconComponent:bcIcon(5980, "ClockIcon"), isDestructive:true, onPress:() => {
                            hideReviewSheet(ui, "BettercordVoicePanel");
                            voiceSleepCancel(false);
                            redraw(n => n + 1);
                        }}
                        : {label:tr("Start Sleep Timer ({n} min)", {n:settings.voiceSleepTimerMinutes || 30}), IconComponent:bcIcon(5980, "ClockIcon"), onPress:() => {
                            hideReviewSheet(ui, "BettercordVoicePanel");
                            voiceSleepStart(settings.voiceSleepTimerMinutes || 30);
                            redraw(n => n + 1);
                        }}) : null,
                    features.voiceSleepTimer && settings.betterVoicePanelShowSleep !== false && leftMin <= 0 ? {label:tr("Quick Sleep: 15 min / 60 min"), IconComponent:bcIcon(5980, "ClockIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordVoicePanel");
                        openSimpleSheet("BettercordVoiceSleepPick", tr("Voice Sleep Timer"), [15, 30, 45, 60].map(m => ({
                            label:tr("{n} minutes", {n:m}),
                            IconComponent:bcIcon(5980, "ClockIcon"),
                            onPress:() => { hideReviewSheet(ui, "BettercordVoiceSleepPick"); voiceSleepStart(m); redraw(n => n + 1); }
                        })));
                    }} : null,
                    features.voiceVolumeBoost && settings.betterVoicePanelShowVolume !== false ? {label:tr("Voice Volume Cap: {n}%", {n:settings.voiceVolumeBoostMax || 400}), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordVoicePanel");
                        const curMax = Number(settings.voiceVolumeBoostMax) || 400;
                        const nextCap = curMax >= 500 ? 300 : curMax >= 400 ? 500 : 400;
                        setSetting("voiceVolumeBoostMax", nextCap);
                        reviewToast(ui, tr("Voice Volume Cap: {n}%", {n:nextCap}), bcIcon(7683, "CircleCheckIcon"));
                    }} : null,
                    hasAnyFeature && settings.betterVoicePanelShowJump !== false ? {label:tr("Open Quick Jump"), IconComponent:bcIcon(7422, "MagnifyingGlassIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordVoicePanel");
                        openBettercordQuickJump(null);
                    }} : null,
                    {label:tr("Better Voice Panel Settings"), IconComponent:bcIcon(17764, "WrenchIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordVoicePanel");
                        openSettings("BETTERCORD_BETTERVOICEPANEL");
                    }}
                ].filter(Boolean);
                if (opts.length) openSimpleSheet("BettercordVoicePanel", tr("Better Voice Controls"), opts);
            };
            const props = cloneRecord(row.props, {
                key:"bettercord-better-voice",
                label:tr("Better Voice Controls"),
                subLabel:summary,
                accessibilityLabel:tr("Better Voice Controls"),
                accessibilityHint:summary,
                arrow:true
            });
            if ("description" in props) props.description = undefined;
            for (const name of Object.keys(props)) if (/^on[A-Z]/.test(name) && typeof props[name] === "function") props[name] = openPanel;
            if (typeof props.onPress !== "function" && typeof props.onValueChange !== "function") props.onPress = openPanel;
            try {
                const icon = props.icon;
                const slot = icon && icon.props ? Object.keys(icon.props).find(name => typeof icon.props[name] === "function") : null;
                if (slot) props.icon = React.cloneElement(icon, {[slot]:bcIcon(6826, "VoiceNormalIcon")});
            } catch (_) { void _; }
            return el(React.Fragment, null, row, el(row.type, props));
        } catch (e) {
            dlog("W", "betterVoicePanel", e);
            return row;
        }
    }
    function BetterVoicePanelSettings() {
        useSettings("betterVoicePanel");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("betterVoicePanel"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const curSleep = String(settings.voiceSleepTimerMinutes || "30");
        const sleepChip = mins => el(RN.Pressable, {
            key:"vp-sleep-" + mins,
            accessibilityRole:"button",
            onPress:() => { haptic("SELECTION"); setSetting("voiceSleepTimerMinutes", String(mins)); },
            style:{paddingHorizontal:12, paddingVertical:8, minHeight:40, borderRadius:10, justifyContent:"center",
                backgroundColor:curSleep === String(mins) ? "#5865f2" : "rgba(255,255,255,0.06)",
                borderWidth:1, borderColor:curSleep === String(mins) ? "#7983f5" : "rgba(255,255,255,0.08)"}
        }, el(RN.Text, {style:{color:"#f2f3f5", fontSize:13, fontWeight:"700"}}, mins + "m"));
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(6826, "VoiceNormalIcon"), "betterVoicePanel"),
            el(Group, {key:"opts", title:tr("Visible Call Sheet Controls")},
                features.fakeDeafen ? switchRow(Switch, "betterVoicePanelShowDeafen", "Show Fake Deafen toggle", "Includes the 1-tap Fake Deafen switch inside Better Voice Controls.", rowIcon(9322, "HeadphonesSlashIcon")) : null,
                features.voiceSleepTimer ? switchRow(Switch, "betterVoicePanelShowSleep", "Show Sleep Timer controls", "Lets you start or cancel a call Sleep Timer right inside the call panel.", rowIcon(5980, "ClockIcon")) : null,
                features.voiceVolumeBoost ? switchRow(Switch, "betterVoicePanelShowVolume", "Show Voice Volume Cap cycle", "Cycles your max speaker volume cap (300% / 400% / 500%) from the call panel.", rowIcon(18032, "SparklesIcon")) : null,
                switchRow(Switch, "betterVoicePanelShowJump", "Show Open Quick Jump button", "Adds a shortcut to jump to any Bettercord tool while in voice.", rowIcon(7422, "MagnifyingGlassIcon"))),
            features.voiceSleepTimer ? el(Group, {key:"sleep-presets", title:tr("Default Sleep Timer Duration")},
                el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:8, padding:12}},
                    sleepChip(15), sleepChip(30), sleepChip(60))) : null,
            footnote("note", "Adds a Better Voice Controls row inside Discord's voice call controls sheet.")
        ].filter(Boolean));
    }

    // 101. Better Channel Menu (betterChannelMenu): #10895 ChannelLongPressActionSheet override collapsing Bettercord rows.
    const BETTER_CH_PRIORITY = new Set(["bettercord-delete-channel", "bettercord-fav-ch", "bettercord-pin-dm"]);
    const betterChannelMenuSheet = sheetInnerHook(function (tree, props) {
        if (!enabled("betterChannelMenu") || !React || !tree) return tree;
        try {
            const collected = [];
            betterMessageMenuCollect(tree, collected);
            collected.sort((a, b) => (BETTER_CH_PRIORITY.has(a.key) ? -1 : BETTER_CH_PRIORITY.has(b.key) ? 1 : 0));
            const pinCount = betterMenuClampPin(settings.betterChannelMenuPinCount);
            const extra = collected.slice(pinCount);
            if (extra.length < 2) return tree;
            patchHit("betterChannelMenu");
            const stripped = betterMenuStripTree(tree, extra);
            const ch = props && (props.channel || props.thread || props.post);
            const chId = String((props && props.channelId) || (ch && ch.id) || "");
            const sheetKey = chId ? "ChannelLongPress-" + chId : undefined;
            if (!chId && !extra.length) return tree;
            return sheetAddRow(stripped, props, "bettercord-channel-tools-hub", tr("Bettercord Channel Tools ({n})", {n:extra.length}), bcIcon(20588, "ChannelListIcon"), () => {
                const ui = reviewUI();
                const opts = extra.map(item => ({
                    label: item.label,
                    IconComponent: item.IconComponent,
                    isDestructive: item.isDestructive,
                    onPress: () => {
                        hideReviewSheet(ui, "BettercordChannelTools");
                        item.onPress();
                    }
                }));
                opts.push({
                    label: tr("Customize pinned shortcuts"),
                    IconComponent: bcIcon(10750, "SettingsIcon"),
                    onPress: () => {
                        hideReviewSheet(ui, "BettercordChannelTools");
                        openSettings("BETTERCORD_BETTERCHANNELMENU");
                    }
                });
                openSimpleSheet("BettercordChannelTools", tr("Bettercord Channel Tools ({n})", {n:extra.length}), opts);
            }, sheetKey);
        } catch (e) {
            dlog("W", "betterChannelMenu", e);
            return tree;
        }
    });
    function BetterChannelMenuSettings() {
        useSettings("betterChannelMenu");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("betterChannelMenu");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(20588, "ChannelListIcon"), "betterChannelMenu"),
            radioGroup(ui, "pin", "Pinned inline channel actions", "betterChannelMenuPinCount", on, [
                [0, "Collapse all into Channel Tools", "Keeps channel hold menus clean except 1 Bettercord Channel Tools row."],
                [2, "Pin top 2 inline (Recommended)", "Keeps Delete/Favorite/Pin actions inline and groups overflow actions."],
                [3, "Pin top 3 inline", "Keeps top 3 channel actions inline and collapses remaining rows."]
            ]),
            footnote("note", "When 2+ extra Bettercord channel rows are enabled, Better Channel Menu groups them into one clean Bettercord Channel Tools sheet.")
        ].filter(Boolean));
    }

    // 102. Better Server Menu (betterServerMenu): #19068 GuildActionSheet array wrapper (locale-agnostic index split).
    const betterServerBaseStack = [];
    function betterServerMenuBase(orig, self, args) {
        const items = orig.apply(self, args);
        betterServerBaseStack.push(Array.isArray(items) ? items.length : -1);
        return items;
    }
    function betterServerMenuWrap(orig, self, args) {
        let items;
        try { items = orig.apply(self, args); } finally {
            var baseCount = betterServerBaseStack.length ? betterServerBaseStack.pop() : -1;
        }
        if (!enabled("betterServerMenu") || !Array.isArray(items) || baseCount < 0 || items.length <= baseCount) return items;
        try {
            const head = items.slice(0, baseCount), tail = items.slice(baseCount);
            const pinCount = betterMenuClampPin(settings.betterServerMenuPinCount);
            const extra = tail.slice(pinCount);
            if (extra.length < 2) return items;
            patchHit("betterServerMenu");
            const collapsed = {
                IconComponent: bcIcon(18032, "SparklesIcon"),
                label: tr("Bettercord Server Tools ({n})", {n:extra.length}),
                action: () => {
                    const ui = reviewUI();
                    const opts = extra.map(entry => ({
                        label: entry.label,
                        IconComponent: entry.IconComponent || bcIcon(14746, "HomeIcon"),
                        isDestructive: !!entry.isDestructive,
                        onPress: () => {
                            hideReviewSheet(ui, "BettercordServerTools");
                            if (typeof entry.action === "function") entry.action();
                        }
                    }));
                    opts.push({
                        label: tr("Customize pinned shortcuts"),
                        IconComponent: bcIcon(10750, "SettingsIcon"),
                        onPress: () => {
                            hideReviewSheet(ui, "BettercordServerTools");
                            openSettings("BETTERCORD_BETTERSERVERMENU");
                        }
                    });
                    openSimpleSheet("BettercordServerTools", tr("Bettercord Server Tools ({n})", {n:extra.length}), opts);
                }
            };
            return head.concat(tail.slice(0, pinCount), [collapsed]);
        } catch (e) {
            dlog("W", "betterServerMenu", e);
            return items;
        }
    }
    function BetterServerMenuSettings() {
        useSettings("betterServerMenu");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("betterServerMenu");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(14746, "HomeIcon"), "betterServerMenu"),
            radioGroup(ui, "pin", "Pinned inline server actions", "betterServerMenuPinCount", on, [
                [0, "Collapse all into Server Tools", "Keeps server hold menus compact with 1 Bettercord Server Tools entry."],
                [2, "Pin top 2 inline (Recommended)", "Keeps top 2 server actions inline and groups overflow tools into a sheet."],
                [3, "Pin top 3 inline", "Keeps top 3 server actions inline and collapses the rest."]
            ]),
            footnote("note", "Measures Discord's exact base server menu row count before Bettercord hooks append items—works across every language.")
        ].filter(Boolean));
    }

    // 103. Better Settings Quick Jump (betterSettingsNav): #19174 YouBar Quick Jump command palette launcher.
    function YouBarQuickJumpButton(props) {
        useSettings("betterSettingsNav");
        useLanguage();
        if (!enabled("betterSettingsNav") || !RN) return null;
        const parts = resolveYouBarParts();
        if (!parts) return null;
        const nameplate = !!(props && props.hasNameplate);
        const JumpIcon = bcIcon(18032, "SparklesIcon", youBarParts.Icon);
        patchHit("betterSettingsNav");
        return el(youBarParts.Button, {
            hasNameplate:nameplate,
            accessibilityLabel:tr("Bettercord Quick Jump"),
            onPress:() => openBettercordQuickJump(null),
            icon:el(JumpIcon, {size:"custom", style:youBarParts.style, color:nameplate ? "white" : undefined})
        });
    }
    function BetterSettingsNavSettings() {
        useSettings("betterSettingsNav");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("betterSettingsNav");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(18032, "SparklesIcon"), "betterSettingsNav"),
            actionRow(ui, "test-jump", "Open Quick Jump palette now", "Jump directly to Better X filters, Quest Studio, Rich Presence Studio, Screen Share, or Backup.", () => openBettercordQuickJump(null), false),
            footnote("note", "Adds a Quick Jump Sparkles icon next to Discord's YouBar Settings button so every Bettercord studio and patch list is 1 tap away.")
        ].filter(Boolean));
    }

    function PresetsSettings() {
        useSettings();
        useLanguage();
        const [presetName, setPresetName] = React.useState("");
        const ui = reviewUI();
        if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const availPresets = availablePresetMeta();
        const hasSafeFeatures = Object.keys(FEATURE_ICONS).some(k => features[k] && !RISK_FEATURE_KEYS.has(k));
        const custom = customPresetsParse().map(p => ({name:p.name, keys:p.keys.filter(k => features[k])})).filter(p => p.keys.length > 0);
        return settingsBody(ui, [
            el(ReloadBanner, {key:"reload"}),
            statusCard("hero", tr("One-tap setups for performance, privacy, voice, or clean chat. Account-Risk patches are never enabled automatically."),
                {title:tr("Presets & Quick Setup"), IconComponent:bcIcon(18032, "SparklesIcon"), accent:true}),
            presetUndoSnapshot && Row ? el(Group, {key:"undo"},
                el(Row, {key:"undo-btn", label:tr("Undo last preset"), subLabel:tr("Restores your previous patch toggles."),
                    icon:rowIcon(13933, "RefreshIcon"), onPress:undoLastPreset})) : null,
            availPresets.length ? el(Group, {key:"builtin", title:tr("Built-in Presets")},
                availPresets.map(([key, title, desc, iconId, iconName]) => {
                    const list = (PRESET_PROFILES[key] || []).filter(k => features[k] && !RISK_FEATURE_KEYS.has(k));
                    const active = list.filter(k => settings[k]).length;
                    return Row ? el(Row, {key:"pre:" + key, label:tr(title) + " (" + active + "/" + list.length + ")",
                        subLabel:tr(desc), icon:rowIcon(iconId, iconName),
                        onPress:() => applyPresetKeys(list, tr(title), true)}) : null;
                })) : null,
            (hasSafeFeatures || custom.length) ? el(Group, {key:"save", title:tr("My Custom Presets")},
                hasSafeFeatures ? el(RN.View, {style:{paddingHorizontal:12, paddingVertical:8}},
                    inputWithButton(ui, "pre-in", {value:presetName, label:tr("Save current setup as\u2026"), placeholder:"My Gaming Setup"}, text => setPresetName(String(text || "")), tr("Save"), () => {
                        if (customPresetsSave(presetName)) {
                            reviewToast(ui, tr("Saved preset: {name}", {name:presetName.trim()}), bcIcon(7683, "CircleCheckIcon"));
                            setPresetName("");
                        }
                    })) : null,
                custom.length ? custom.map(p => Row ? el(Row, {key:"cp:" + p.name, label:p.name,
                    subLabel:pl(p.keys.length, "{n} patch", "{n} patches") + " \u00b7 " + tr("Tap to apply or delete"),
                    icon:rowIcon(18032, "SparklesIcon"),
                    onPress:() => openSimpleSheet("BettercordCustomPreset", p.name, [
                        {label:tr("Preview & apply preset"), IconComponent:bcIcon(7683, "CircleCheckIcon"), onPress:() => applyPresetKeys(p.keys, p.name, true)},
                        {label:tr("Delete preset"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => { customPresetsDelete(p.name); reviewToast(ui, "Preset deleted", bcIcon(5978, "TrashIcon")); }}
                    ])}) : null) : (Row ? el(Row, {key:"cp-empty", label:tr("No custom presets saved yet"),
                    subLabel:tr("Turn on the patches you like and save them above."), icon:rowIcon(18032, "SparklesIcon")}) : null)) : null,
            footnote("note", "Account-Risk patches (Quests, Badges, Platform spoof, Silent delete/edit) are always excluded from presets for your safety.")
        ].filter(Boolean));
    }

    // =========================================================================
    // MAIN SETTINGS HUB, EXTENSIONS & STYLING STUDIO, AND LIVE PATCH HEALTH
    // =========================================================================

    function openBettercordQuickJump(nav) {
        const ui = reviewUI();
        const keys = Object.keys(FEATURE_ICONS).filter(k => features[k]);
        const betterKeys = keys.filter(k => /^better[A-Z]/.test(k));
        const availPresets = availablePresetMeta();
        const onCount = keys.filter(k => settings[k]).length;
        const goRoute = route => () => {
            hideReviewSheet(ui, "BettercordQuickJump");
            later(() => {
                try {
                    if (nav && typeof nav.navigate === "function") nav.navigate(route);
                    else openSettings(route);
                } catch (_) { openSettings(route); }
            }, 40);
        };
        const opts = [
            keys.length > 0 ? {label:tr("Search All Features ({n})", {n:keys.length}), IconComponent:bcIcon(7422, "MagnifyingGlassIcon"), onPress:() => {
                featureList.category = "all"; featureList.status = "all"; featureSearch.query = "";
                goRoute("BETTERCORD_PLUGINS")();
            }} : null,
            betterKeys.length > 0 ? {label:tr("Better X Overrides"), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:() => {
                featureList.category = "all"; featureList.status = "better";
                goRoute("BETTERCORD_PLUGINS")();
            }} : null,
            keys.length > 0 ? {label:tr("Active Patches ({n})", {n:onCount}), IconComponent:bcIcon(7636, "CheckmarkSmallIcon"), onPress:() => {
                featureList.category = "all"; featureList.status = "on";
                goRoute("BETTERCORD_PLUGINS")();
            }} : null,
            availPresets.length > 0 ? {label:tr("Presets & Quick Setup"), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:goRoute("BETTERCORD_PRESETS")} : null,
            features.aiReply ? {label:tr("AI Companion Studio"), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:goRoute("BETTERCORD_AIREPLY")} : null,
            features.aiReply && enabled("aiReply") ? {label:tr("Ask AI Anything"), IconComponent:bcIcon(7422, "MagnifyingGlassIcon"), onPress:() => {
                hideReviewSheet(ui, "BettercordQuickJump");
                later(() => openAiPromptSheet(betterComposerCurrentChannel()), 60);
            }} : null,
            features.forceMobileNotifications ? {label:tr("Force Mobile Notifications"), IconComponent:bcIcon(9269, "BellIcon"), onPress:goRoute("BETTERCORD_FORCEMOBILENOTIFICATIONS")} : null,
            features.quests ? {label:tr("Quest Studio"), IconComponent:bcIcon(14656, "QuestsIcon"), onPress:goRoute("BETTERCORD_QUESTS")} : null,
            features.customRPC ? {label:tr("Rich Presence Studio"), IconComponent:bcIcon(7924, "GameControllerIcon"), onPress:goRoute("BETTERCORD_CUSTOMRPC")} : null,
            features.unlockStreamQuality ? {label:tr("Screen Share Quality"), IconComponent:bcIcon(9590, "ScreenIcon"), onPress:goRoute("BETTERCORD_STREAMQUALITY")} : null,
            features.customWallpaper ? {label:tr("Custom Wallpapers"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:goRoute("BETTERCORD_CUSTOMWALLPAPER")} : null,
            features.privacyQuickPanel ? {label:tr("Quick Privacy Controls"), IconComponent:bcIcon(10895, "ShieldIcon"), onPress:goRoute("BETTERCORD_PRIVACYPANEL")} : null,
            {label:settings.privacyShield ? tr("Disable Privacy Shield") : tr("Enable Privacy Shield"), IconComponent:bcIcon(10895, "ShieldIcon"), onPress:() => {
                hideReviewSheet(ui, "BettercordQuickJump");
                setSetting("privacyShield", !settings.privacyShield);
            }},
            {label:tr("Troubleshooting & HTTP Inspector"), IconComponent:bcIcon(5975, "CircleInformationIcon"), onPress:goRoute("BETTERCORD_GENERAL")},
            {label:tr("Backup & Restore"), IconComponent:bcIcon(5973, "DownloadIcon"), onPress:goRoute("BETTERCORD_BACKUP")}
        ].filter(Boolean);
        return openSimpleSheet("BettercordQuickJump", tr("Quick Jump"), opts);
    }

