    // 1. Confirm before calling (callConfirm): hooks PrivateChannelCallUtils.guardPrivateCallForChannel & ConfirmStartCall.
    function callConfirmHook(orig, self, args) {
        if (!enabled("callConfirm")) return orig.apply(self, args);
        patchHit("callConfirm");
        const opts = args[0];
        if (settings.callConfirmMode === "skip") {
            const fn = typeof opts === "function" ? opts : (opts && typeof opts.onConfirm === "function" ? opts.onConfirm : null);
            if (fn) { fn(); return; }
        }
        return orig.apply(self, args);
    }
    function callConfirmGuardPrivate(orig, self, args) {
        if (!enabled("callConfirm")) return orig.apply(self, args);
        patchHit("callConfirm");
        const onConfirm = args[1];
        if (settings.callConfirmMode === "skip") {
            if (typeof onConfirm === "function") return onConfirm();
            return orig.apply(self, args);
        }
        if (typeof onConfirm === "function") {
            confirmAction("Start call?", "Confirm before starting a voice or video call in this chat.", "Start call", () => {
                try { onConfirm(); } catch (e) { dlog("W", "callConfirm", e); }
            });
            return;
        }
        return orig.apply(self, args);
    }
    function CallConfirmSettings() {
        useSettings("callConfirm");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("callConfirm");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9115, "PhoneCallIcon"), "callConfirm"),
            radioGroup(ui, "mode", "Behavior", "callConfirmMode", on, [
                ["ask", "Always ask before calling", "Shows a confirmation dialog before starting any voice or video call.", rowIcon(9115, "PhoneCallIcon")],
                ["skip", "Skip call confirmation", "Starts calls immediately without Discord's confirmation prompt.", rowIcon(7683, "CircleCheckIcon")]
            ]),
            footnote("note", "Prevents accidental calls when tapping the phone or video button in DMs and profiles.")
        ].filter(Boolean));
    }

    // 2. Send silent messages (silentMessages): prepends @silent to outgoing messages so recipients aren't pinged.
    function silentMessagesSend(orig, self, args) {
        const message = args[1];
        if (!enabled("silentMessages") || !message || typeof message.content !== "string" || !message.content.trim()) return orig.apply(self, args);
        if (/^@silent(\s|$)/i.test(message.content)) return orig.apply(self, args);
        patchHit("silentMessages");
        const next = Array.from(args);
        next[1] = cloneRecord(message, {content:"@silent " + message.content});
        return orig.apply(self, next);
    }

    // 3. Exact message timestamps (messageTimestamps): appends HH:mm:ss (24h or 12h) and exact edit time to chat headers.
    function formatExactTime(value) {
        try {
            const d = value instanceof Date ? value : new Date(value);
            if (!d || isNaN(d.getTime())) return "";
            const pad = n => n < 10 ? "0" + n : String(n);
            if (settings.messageTimestamps24h) return pad(d.getHours()) + ":" + pad(d.getMinutes()) + ":" + pad(d.getSeconds());
            const h = d.getHours(), h12 = h % 12 || 12, ap = h >= 12 ? "PM" : "AM";
            return h12 + ":" + pad(d.getMinutes()) + ":" + pad(d.getSeconds()) + " " + ap;
        } catch (_) { return ""; }
    }
    function messageTimestampsApply(message, source) {
        if (!enabled("messageTimestamps") || !message) return message;
        const tsRaw = (source && (source.timestamp || source.timestampString)) || message.timestamp;
        const exact = tsRaw ? formatExactTime(tsRaw) : "";
        let next = message;
        if (exact && typeof next.timestamp === "string" && next.timestamp.indexOf(exact) < 0) {
            patchHit("messageTimestamps");
            next = cloneRecord(next, {timestamp:next.timestamp + " (" + exact + ")"});
        }
        if (settings.messageTimestampsEdit && source && source.editedTimestamp && typeof next.edited === "string" && next.edited.indexOf(":") < 0) {
            const editExact = formatExactTime(source.editedTimestamp);
            if (editExact) next = cloneRecord(next, {edited:next.edited + " " + editExact});
        }
        return next;
    }
    function MessageTimestampsSettings() {
        useSettings("messageTimestamps");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("messageTimestamps"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5980, "ClockIcon"), "messageTimestamps"),
            el(Group, {key:"opts", title:tr("Display")},
                switchRow(Switch, "messageTimestamps24h", "Use 24-hour clock", "Shows 14:05:32 instead of 2:05:32 PM.", rowIcon(5980, "ClockIcon")),
                switchRow(Switch, "messageTimestampsEdit", "Show exact edit time", "Displays the exact time a message was edited next to the edited mark.", rowIcon(10051, "PencilIcon"))),
            footnote("note", "Adds exact seconds precision to every message timestamp in chat. Updates open chats live.")
        ].filter(Boolean));
    }

    // 4. Bypass NSFW and spoiler gates (bypassGates): reveals blurred spoilers (including native DCDChatList rows) & NSFW gates.
    function bypassNsfwTrue(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("bypassGates") && settings.bypassGatesNsfw) { patchHit("bypassGates"); return true; }
        return res;
    }
    function bypassNsfwFalse(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("bypassGates") && settings.bypassGatesNsfw) { patchHit("bypassGates"); return false; }
        return res;
    }
    function bypassSpoilerFalse(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("bypassGates") && settings.bypassGatesSpoilers) { patchHit("bypassGates"); return false; }
        return res;
    }
    function bypassGatesMessageRow(message) {
        if (!message) return message;
        if (!message.shouldObscureSpoiler && !message.hasSpoilerEmbeds && message.forceRevealSpoilers === true) return message;
        patchHit("bypassGates");
        return cloneRecord(message, {shouldObscureSpoiler:false, forceRevealSpoilers:true, hasSpoilerEmbeds:false});
    }
    function BypassGatesSettings() {
        useSettings("bypassGates");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("bypassGates"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(6986, "EyeIcon"), "bypassGates"),
            el(Group, {key:"opts", title:tr("Gates")},
                switchRow(Switch, "bypassGatesNsfw", "Bypass NSFW & age gates", "Skips client-side NSFW channel and sensitive content prompts.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "bypassGatesSpoilers", "Auto-reveal spoilers", "Shows spoiler images, embeds, and text immediately without tapping.", rowIcon(6986, "EyeIcon"))),
            footnote("note", "Applies live across open chats; server-enforced restrictions still apply.")
        ].filter(Boolean));
    }

    // 5. Quick text transforms (textTransforms): mock case, letter spoilers, l33t, uppercase, code block.
    function applyTextTransform(text, mode) {
        if (typeof text !== "string" || !text) return text;
        if (mode === "mock") {
            let flip = false;
            return text.split("").map(ch => {
                if (/[a-z]/i.test(ch)) { flip = !flip; return flip ? ch.toUpperCase() : ch.toLowerCase(); }
                return ch;
            }).join("");
        }
        if (mode === "spoiler") return text.split("").map(ch => ch === " " ? " " : "||" + ch + "||").join("");
        if (mode === "leet") return text.replace(/[aeiostAEIOST]/g, c => ({a:"4",e:"3",i:"1",o:"0",s:"5",t:"7"}[c.toLowerCase()] || c));
        if (mode === "upper") return text.toUpperCase();
        if (mode === "code") return "```\n" + text + "\n```";
        return text;
    }
    function textTransformsSend(orig, self, args) {
        const message = args[1], mode = settings.textTransformsAuto;
        if (!enabled("textTransforms") || !mode || mode === "none" || !message || typeof message.content !== "string" || !message.content.trim()) return orig.apply(self, args);
        const silentMatch = message.content.match(/^(@silent\s+)/i);
        const prefix = silentMatch ? silentMatch[1] : "";
        const body = prefix ? message.content.slice(prefix.length) : message.content;
        if (!body.trim()) return orig.apply(self, args);
        const transformed = prefix + applyTextTransform(body, mode);
        if (transformed === message.content) return orig.apply(self, args);
        patchHit("textTransforms");
        const next = Array.from(args);
        next[1] = cloneRecord(message, {content:transformed});
        return orig.apply(self, next);
    }
    function textTransformsSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("textTransforms") || !React || !tree || !message || typeof message.content !== "string" || !message.content.trim()) return tree;
        const text = message.content;
        return sheetAddRow(tree, props, "bettercord-transform", tr("Transform text"), bcIcon(17868, "LettersIcon"), () => {
            patchHit("textTransforms");
            const ui = reviewUI(), clip = ui.clipboard || RN.Clipboard;
            const copyMode = (mode, label) => () => {
                try { if (clip && clip.setString) clip.setString(applyTextTransform(text, mode)); } catch (_) { void _; }
                haptic("IMPACT_LIGHT");
                reviewToast(ui, label, bcIcon(7683, "CircleCheckIcon"));
            };
            openSimpleSheet("BettercordTransformText", tr("Transform text"), [
                {label:tr("sPoNgEbOb MoCk"), IconComponent:bcIcon(17868, "LettersIcon"), onPress:copyMode("mock", "Mock text copied")},
                {label:tr("Letter spoilers"), IconComponent:bcIcon(6984, "EyeSlashIcon"), onPress:copyMode("spoiler", "Spoiler text copied")},
                {label:tr("L33tspeak"), IconComponent:bcIcon(17868, "LettersIcon"), onPress:copyMode("leet", "L33t text copied")},
                {label:tr("UPPERCASE"), IconComponent:bcIcon(17868, "LettersIcon"), onPress:copyMode("upper", "Uppercase copied")},
                {label:tr("Code block"), IconComponent:bcIcon(10984, "FileIcon"), onPress:copyMode("code", "Code block copied")}
            ]);
        });
    }
    function TextTransformsSettings() {
        useSettings("textTransforms");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("textTransforms");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(17868, "LettersIcon"), "textTransforms"),
            radioGroup(ui, "auto", "Auto-transform sent messages", "textTransformsAuto", on, [
                ["none", "Off (menu only)", "Use Transform text from any message's hold menu."],
                ["mock", "sPoNgEbOb MoCk", "Alternates letter casing on every message you send."],
                ["leet", "L33tspeak", "Replaces letters with numbers on outgoing messages."],
                ["upper", "UPPERCASE", "Sends all outgoing messages in uppercase."]
            ]),
            footnote("note", "Hold any message in chat to transform and copy it without changing your outgoing messages.")
        ].filter(Boolean));
    }

    // 6. Hide profile cosmetics & clan tags (hideCosmetics): covers React profiles, member lists, AND native DCDChatList chat rows.
    function hideTagStripEnabled() {
        return (enabled("hideCosmetics") && settings.hideCosmeticsTags) || (enabled("cleanUsernames") && settings.cleanUsernamesTags);
    }
    function hideFlairStripEnabled(isNameplate) {
        if (isNameplate && enabled("cleanUsernames") && settings.cleanUsernamesFlair) return true;
        if (!enabled("hideCosmetics")) return false;
        return isNameplate ? (settings.hideCosmeticsNameplates || settings.hideCosmeticsEffects) : !!settings.hideCosmeticsDisplayNameFonts;
    }
    function hideCosmeticsReturnNull(settingKey, extraCheck) {
        return function (orig, self, args) {
            const res = orig.apply(self, args);
            if ((enabled("hideCosmetics") && settings[settingKey]) || (typeof extraCheck === "function" && extraCheck())) {
                patchHit(enabled("hideCosmetics") && settings[settingKey] ? "hideCosmetics" : "cleanUsernames");
                return null;
            }
            return res;
        };
    }
    function hideCosmeticsReturnFalse(settingKey, extraCheck) {
        return function (orig, self, args) {
            const res = orig.apply(self, args);
            if ((enabled("hideCosmetics") && settings[settingKey]) || (typeof extraCheck === "function" && extraCheck())) {
                patchHit(enabled("hideCosmetics") && settings[settingKey] ? "hideCosmetics" : "cleanUsernames");
                return false;
            }
            return res;
        };
    }
    function hideCosmeticsReturnTrue(settingKey) {
        return function (orig, self, args) {
            const res = orig.apply(self, args);
            if (enabled("hideCosmetics") && settings[settingKey]) { patchHit("hideCosmetics"); return true; }
            return res;
        };
    }
    function stripRowCosmetics(message, opts) {
        if (!message || typeof message !== "object" || !opts || typeof opts !== "object") return null;
        try {
            let changed = false;
            const patch = {};
            if (opts.decorations && message.avatarDecorationURL) {
                patch.avatarDecorationURL = undefined;
                changed = true;
            }
            if (opts.tags && (message.clanTag || message.clanBadgeUrl || message.clanTagGuildId)) {
                patch.clanTag = undefined;
                patch.clanBadgeUrl = undefined;
                patch.clanTagGuildId = undefined;
                changed = true;
            }
            if (opts.styles && message.displayNameStyles) {
                patch.displayNameStyles = undefined;
                changed = true;
            }
            return changed ? cloneRecord(message, patch) : null;
        } catch (e) {
            if (typeof cleanUsernamesLogErr === "function") cleanUsernamesLogErr("stripRow", e);
            return null;
        }
    }
    function hideCosmeticsMessageRow(message) {
        const next = stripRowCosmetics(message, {
            decorations: settings.hideCosmeticsDecorations,
            tags: settings.hideCosmeticsTags,
            styles: !!settings.hideCosmeticsDisplayNameFonts
        });
        if (!next) return message;
        patchHit("hideCosmetics");
        return next;
    }
    function HideCosmeticsSettings() {
        useSettings("hideCosmetics");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("hideCosmetics"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(6984, "EyeSlashIcon"), "hideCosmetics"),
            el(Group, {key:"opts", title:tr("Hide in chat and profiles")},
                switchRow(Switch, "hideCosmeticsDecorations", "Avatar decorations", "Hides animated avatar frames in chat, member lists, and profiles.", rowIcon(10686, "UserCircleIcon")),
                switchRow(Switch, "hideCosmeticsEffects", "Profile effects", "Hides full-screen animated effects on user profiles.", rowIcon(18032, "SparklesIcon")),
                switchRow(Switch, "hideCosmeticsNameplates", "Nameplates", "Hides animated nameplate backgrounds in member and DM lists.", rowIcon(8875, "TagIcon")),
                switchRow(Switch, "hideCosmeticsTags", "Server / Clan tags", "Hides server tag chiplets next to usernames in chat and lists.", rowIcon(10799, "ServerIcon")),
                switchRow(Switch, "hideCosmeticsDisplayNameFonts", "Display name fonts", "Hides custom Display Name Style fonts on usernames.", rowIcon(17868, "LettersIcon"))),
            footnote("note", "Updates open chats live and improves scrolling smoothness on busy servers.")
        ].filter(Boolean));
    }

    // 7. Save avatars, banners & server icons (saveMediaAssets): resolves URLs via Discord AvatarUtils (#1417) & downloads via NativeMediaManager (#1447).
    function saveMediaCopyUrl(label, url) {
        const ui = reviewUI(), clip = ui.clipboard || RN.Clipboard;
        if (!url) { reviewToast(ui, "No image available", bcIcon(6980, "CircleXIcon")); return; }
        patchHit("saveMediaAssets");
        try { if (clip && clip.setString) clip.setString(url); } catch (e) { dlog("W", "saveMedia", "clipboard: " + dlogText(e)); }
        haptic("IMPACT_LIGHT");
        reviewToast(ui, label, bcIcon(7683, "CircleCheckIcon"));
    }
    function saveMediaDownload(label, url, featureKey) {
        const ui = reviewUI();
        if (!url) { reviewToast(ui, "No image available", bcIcon(6980, "CircleXIcon")); return; }
        patchHit(featureKey || "saveMediaAssets");
        const utilMod = inspectedExport(8921);
        const highDl = utilMod && typeof utilMod.downloadMediaAsset === "function" ? utilMod.downloadMediaAsset : null;
        if (highDl) {
            Promise.resolve().then(() => highDl(url, 0)).then(
                () => { haptic("IMPACT_LIGHT"); reviewToast(ui, label, bcIcon(7683, "CircleCheckIcon")); },
                () => {
                    const mediaMod = inspectedExport(1445, "default");
                    const rawDl = mediaMod && (mediaMod.downloadMediaAsset || mediaMod.saveImageToCameraRoll || mediaMod.saveToCameraRoll);
                    if (typeof rawDl === "function") {
                        Promise.resolve().then(() => rawDl.call(mediaMod, url, 0)).then(
                            () => { haptic("IMPACT_LIGHT"); reviewToast(ui, label, bcIcon(7683, "CircleCheckIcon")); },
                            () => saveMediaCopyUrl("Saved link to clipboard", url)
                        );
                    } else saveMediaCopyUrl("Saved link to clipboard", url);
                }
            );
            return;
        }
        const mediaMod = inspectedExport(1445, "default");
        const dl = mediaMod && (mediaMod.downloadMediaAsset || mediaMod.saveImageToCameraRoll || mediaMod.saveToCameraRoll);
        if (typeof dl === "function") {
            Promise.resolve().then(() => dl.call(mediaMod, url, 0)).then(
                () => { haptic("IMPACT_LIGHT"); reviewToast(ui, label, bcIcon(7683, "CircleCheckIcon")); },
                () => saveMediaCopyUrl("Saved link to clipboard", url)
            );
            return;
        }
        saveMediaCopyUrl("Saved link to clipboard", url);
    }
    function resolveMediaUrl(kind, obj) {
        const av = inspectedExport(1416, "default") || inspectedExport(1416);
        const cdn = (global.GLOBAL_ENV && global.GLOBAL_ENV.CDN_HOST) ? "https://" + global.GLOBAL_ENV.CDN_HOST : "https://cdn.discordapp.com";
        try {
            if (kind === "avatar" && av && typeof av.getUserAvatarURL === "function") return String(av.getUserAvatarURL(obj, true, 4096) || "");
            if (kind === "banner" && av && typeof av.getUserBannerURL === "function") return String(av.getUserBannerURL({id:obj.id, banner:obj.banner, canAnimate:true, size:4096}) || "");
            if (kind === "guildIcon" && av && typeof av.getGuildIconURL === "function") return String(av.getGuildIconURL({id:obj.id, icon:obj.icon, size:4096, canAnimate:true}) || "");
            if (kind === "guildBanner" && av && typeof av.getGuildBannerURL === "function") return String(av.getGuildBannerURL({id:obj.id, banner:obj.banner, canAnimate:true}, true) || "");
            if (kind === "guildSplash" && av && typeof av.getGuildSplashURL === "function") return String(av.getGuildSplashURL({id:obj.id, splash:obj.splash, size:4096}) || "");
        } catch (e) { dlog("W", "saveMediaAssets", e); }
        if (kind === "avatar" && obj.avatar) return cdn + "/avatars/" + obj.id + "/" + obj.avatar + "." + (String(obj.avatar).startsWith("a_") ? "gif" : "png") + "?size=4096";
        if (kind === "banner" && obj.banner) return cdn + "/banners/" + obj.id + "/" + obj.banner + "." + (String(obj.banner).startsWith("a_") ? "gif" : "png") + "?size=4096";
        if (kind === "guildIcon" && obj.icon) return cdn + "/icons/" + obj.id + "/" + obj.icon + "." + (String(obj.icon).startsWith("a_") ? "gif" : "png") + "?size=4096";
        if (kind === "guildBanner" && obj.banner) return cdn + "/banners/" + obj.id + "/" + obj.banner + "." + (String(obj.banner).startsWith("a_") ? "gif" : "png") + "?size=4096";
        if (kind === "guildSplash" && obj.splash) return cdn + "/splashes/" + obj.id + "/" + obj.splash + ".png?size=4096";
        return "";
    }
    function saveMediaProfileMenu(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0];
        if (!enabled("saveMediaAssets") || !React || !tree || !props) return tree;
        const userId = props.userId || (props.user && props.user.id);
        const user = props.user || (userId && userStore && typeof userStore.getUser === "function" ? userStore.getUser(userId) : null);
        if (!user || !user.id) return tree;
        const avatarUrl = user.avatar ? resolveMediaUrl("avatar", user) : "";
        const bannerUrl = user.banner ? resolveMediaUrl("banner", user) : "";
        if (!avatarUrl && !bannerUrl) return tree;
        return profileMenuAddItem(tree, "bcSaveMedia", tr("Save / copy avatar & banner"), () => {
            const opts = [];
            if (avatarUrl) {
                opts.push({label:tr("Download full-res avatar"), IconComponent:bcIcon(5973, "DownloadIcon"), onPress:() => saveMediaDownload("Avatar saved", avatarUrl)});
                opts.push({label:tr("Copy full-res avatar URL"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => saveMediaCopyUrl("Avatar URL copied", avatarUrl)});
            }
            if (bannerUrl) {
                opts.push({label:tr("Download full-res banner"), IconComponent:bcIcon(5973, "DownloadIcon"), onPress:() => saveMediaDownload("Banner saved", bannerUrl)});
                opts.push({label:tr("Copy full-res banner URL"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => saveMediaCopyUrl("Banner URL copied", bannerUrl)});
            }
            if (!openSimpleSheet("BettercordSaveProfileMedia", user.globalName || user.username || tr("Profile media"), opts) && opts.length) opts[0].onPress();
        });
    }
    function saveMediaServerMenu(orig, self, args) {
        const items = orig.apply(self, args);
        if (!enabled("saveMediaAssets") || !Array.isArray(items)) return items;
        const guild = resolveGuildArg(args[0]);
        if (!guild || !guild.id || (!guild.icon && !guild.banner && !guild.splash)) return items;
        const iconUrl = guild.icon ? resolveMediaUrl("guildIcon", guild) : "";
        const bannerUrl = guild.banner ? resolveMediaUrl("guildBanner", guild) : "";
        const splashUrl = guild.splash ? resolveMediaUrl("guildSplash", guild) : "";
        return items.concat([{
            label:tr("Save / copy server icon & banner"),
            IconComponent:bcIcon(5973, "DownloadIcon"),
            action:() => {
                const opts = [];
                if (iconUrl) {
                    opts.push({label:tr("Download server icon"), IconComponent:bcIcon(5973, "DownloadIcon"), onPress:() => saveMediaDownload("Server icon saved", iconUrl)});
                    opts.push({label:tr("Copy server icon URL"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => saveMediaCopyUrl("Server icon URL copied", iconUrl)});
                }
                if (bannerUrl) {
                    opts.push({label:tr("Download server banner"), IconComponent:bcIcon(5973, "DownloadIcon"), onPress:() => saveMediaDownload("Server banner saved", bannerUrl)});
                    opts.push({label:tr("Copy server banner URL"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => saveMediaCopyUrl("Server banner URL copied", bannerUrl)});
                }
                if (splashUrl) opts.push({label:tr("Copy server splash URL"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => saveMediaCopyUrl("Server splash URL copied", splashUrl)});
                if (!openSimpleSheet("BettercordSaveServerMedia", guild.name || tr("Server media"), opts) && opts.length) opts[0].onPress();
            }
        }]);
    }

    // 8. Role info & member viewer (roleMembers)
    const ROLE_MEMBERS_SHEET = "BettercordRoleMembers";
    function roleMembersOpen(guildId, role) {
        const ui = reviewUI();
        if (!enabled("roleMembers") || !role || typeof ui.showSheet !== "function") return;
        patchHit("roleMembers");
        try { ui.showSheet({key:ROLE_MEMBERS_SHEET, content:el(RoleMembersSheet, {guildId, role}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    function RoleMembersSheet(props) {
        useLanguage();
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const [query, setQuery] = React.useState("");
        const close = () => hideReviewSheet(ui, ROLE_MEMBERS_SHEET);
        const clip = ui.clipboard || RN.Clipboard;
        const role = props.role || {};
        const hex = role.colorString || (role.color ? "#" + Number(role.color).toString(16).padStart(6, "0") : "#99aab5");
        const allMembers = [];
        try {
            const gm = guildMembers || inspectedExport(5156, "default");
            const all = gm && typeof gm.getMembers === "function" ? gm.getMembers(props.guildId) : [];
            if (Array.isArray(all)) {
                for (let i = 0; i < all.length; i++) {
                    const m = all[i];
                    if (m && Array.isArray(m.roles) && m.roles.indexOf(role.id) >= 0) {
                        const u = userStore && typeof userStore.getUser === "function" ? userStore.getUser(m.userId) : null;
                        allMembers.push({id:m.userId, name:(m.nick || (u && (u.globalName || u.username)) || m.userId)});
                    }
                }
            }
        } catch (_) { void _; }
        const q = query.trim().toLowerCase();
        const shownMembers = (q ? allMembers.filter(m => String(m.name).toLowerCase().includes(q) || String(m.id).includes(q)) : allMembers).slice(0, 250);
        const copyVal = (val, msg) => () => {
            try { if (clip && clip.setString) clip.setString(String(val)); } catch (_) { void _; }
            haptic("IMPACT_LIGHT");
            reviewToast(ui, msg, bcIcon(7683, "CircleCheckIcon"));
        };
        const searchField = ui.TextInput
            ? el(ui.TextInput, {value:query, onChange:v => setQuery(String(v || "")), placeholder:tr("Search members"), autoCorrect:false, autoCapitalize:"none"})
            : el(RN.TextInput, {value:query, onChangeText:setQuery, placeholder:tr("Search members"), autoCorrect:false, autoCapitalize:"none", style:{fontSize:15, padding:10, color:"#f2f3f5"}});
        const header = ui.Header ? el(ui.Header, {title:role.name || tr("Role"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        const body = [
            el(Group, {key:"info", title:tr("Role details")},
                Row ? el(Row, {key:"id", label:tr("Copy Role ID"), subLabel:String(role.id || ""), icon:rowIcon(11485, "IdIcon"), onPress:copyVal(role.id || "", "Role ID copied")}) : null,
                Row ? el(Row, {key:"color", label:tr("Copy Color Hex"), subLabel:hex, icon:rowIcon(17540, "EyeDropperIcon"), onPress:copyVal(hex, "Color hex copied")}) : null,
                Row ? el(Row, {key:"mention", label:tr("Copy Mention"), subLabel:"<@&" + (role.id || "") + ">", icon:rowIcon(6815, "AtIcon"), onPress:copyVal("<@&" + (role.id || "") + ">", "Role mention copied")}) : null,
                allMembers.length && Row ? el(Row, {key:"copy-all", label:tr("Copy all member IDs ({n})", {n:allMembers.length}), icon:rowIcon(5971, "CopyIcon"), onPress:copyVal(allMembers.map(m => m.id).join(", "), "Member IDs copied")}) : null),
            el(Group, {key:"members", title:tr("Cached members ({n})", {n:allMembers.length})},
                allMembers.length ? el(RN.View, {key:"search", style:{paddingHorizontal:12, paddingVertical:8}}, searchField) : null,
                shownMembers.length && Row ? shownMembers.map(m => el(Row, {key:m.id, label:m.name, subLabel:String(m.id), icon:rowIcon(12436, "UserIcon"), onPress:copyVal(m.id, "User ID copied")})) :
                statusCard("none", q ? "No matching members found." : "No cached members found for this role yet.", {IconComponent:bcIcon(6814, "GroupIcon")}))
        ];
        return serverEditScroll(ui, header, el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:14}}, body.filter(Boolean)));
    }
    const roleMembersTypes = new WeakMap();
    function roleMembersWrapType(type, make) {
        let wrapped = roleMembersTypes.get(type);
        if (!wrapped) { wrapped = make(type); roleMembersTypes.set(type, wrapped); }
        return wrapped;
    }
    function roleMembersSwap(node, match, make, depth) {
        if (!node || typeof node !== "object" || depth > 12) return node;
        if (Array.isArray(node)) {
            let list = node;
            for (let i = 0; i < node.length; i++) { const next = roleMembersSwap(node[i], match, make, depth + 1); if (next !== node[i]) { if (list === node) list = node.slice(); list[i] = next; } }
            return list;
        }
        const props = node.props;
        if (!props) return node;
        if (typeof node.type === "function" && !isClassComponent(node.type) && match(props)) return React.createElement(roleMembersWrapType(node.type, make), cloneRecord(props, {key:node.key}));
        const children = props.children;
        if (children == null || typeof children !== "object") return node;
        const next = roleMembersSwap(children, match, make, depth + 1);
        return next === children ? node : React.cloneElement(node, {children:next});
    }
    function roleMembersItemWrap(type) {
        if (isClassComponent(type)) return type;
        return function RoleMembersItem(props) {
            const out = isClassComponent(type) ? React.createElement(type, props) : type(props), role = props && props.role;
            if (!out || !role || typeof role !== "object" || !props.guildId) return out;
            const openMembers = function () { haptic("IMPACT_LIGHT"); roleMembersOpen(props.guildId, role); };
            let done = false;
            const tree = cloneTree(out, (node, nodeProps) => {
                if (done || (!("onPress" in nodeProps) && !("onLongPress" in nodeProps))) return nodeProps;
                done = true;
                return cloneRecord(nodeProps, {onPress:openMembers});
            }, 0);
            if (done) return tree;
            if (!RN || !RN.Pressable) return out;
            const Highlight = inspectedExport(6866, "PressableHighlight");
            if (Highlight && out && typeof out === "object" && out.props && (out.type === RN.View || typeof out.type === "string")) {
                return el(Highlight, {onPress:openMembers, accessibilityRole:"button", style:out.props.style}, out.props.children);
            }
            return el(RN.Pressable, {onPress:openMembers, accessible:false, style:state => state && state.pressed ? {opacity:0.6} : null}, out);
        };
    }
    function roleMembersListWrap(type) {
        if (isClassComponent(type)) return type;
        return function RoleMembersList(props) {
            if (isClassComponent(type)) return React.createElement(type, props);
            return roleMembersSwap(type(props), p => !!p.role && typeof p.role === "object" && typeof p.role.id === "string" && "guildId" in p, roleMembersItemWrap, 0);
        };
    }
    function roleMembersCardHook(orig, self, args) {
        const tree = orig.apply(self, args);
        if (!enabled("roleMembers") || !React || !tree) return tree;
        return roleMembersSwap(tree, p => "guildMemberRoleIds" in p, roleMembersListWrap, 0);
    }

    // 9. Reduce chat animations (reduceAnimations): stops burst reaction Lottie lag & custom typing animations.
    function reduceBurstAnim(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("reduceAnimations") && settings.reduceAnimationsBurst) { patchHit("reduceAnimations"); return null; }
        return res;
    }
    function reduceTypingAnim(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("reduceAnimations") || !settings.reduceAnimationsTyping) return res;
        patchHit("reduceAnimations");
        return null;
    }
    function ReduceAnimationsSettings() {
        useSettings("reduceAnimations");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("reduceAnimations"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9528, "ReactionIcon"), "reduceAnimations"),
            el(Group, {key:"opts", title:tr("Animations")},
                switchRow(Switch, "reduceAnimationsBurst", "Disable super reaction bursts", "Stops full-screen burst reaction animations from playing in chat.", rowIcon(9528, "ReactionIcon")),
                switchRow(Switch, "reduceAnimationsTyping", "Disable custom typing indicators", "Replaces animated custom typing indicators with plain text.", rowIcon(11534, "KeyboardIcon"))),
            footnote("note", "Reduces frame drops and battery drain in active channels.")
        ].filter(Boolean));
    }

    // 10. Always open links externally (externalBrowser): hooks BrowserManager (#5725) directly to route URLs to RN.Linking.openURL.
    function externalBrowserOpenUrl(orig, self, args) {
        if (!enabled("externalBrowser")) return orig.apply(self, args);
        const url = args[0];
        if (typeof url === "string" && /^https?:\/\//i.test(url) && RN && RN.Linking && typeof RN.Linking.openURL === "function") {
            patchHit("externalBrowser");
            return RN.Linking.openURL(url).catch(() => orig.apply(self, args));
        }
        return orig.apply(self, args);
    }
    function externalBrowserSupportsInApp(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("externalBrowser")) { patchHit("externalBrowser"); return false; }
        return res;
    }

    // 11. Unlock 1080p/1440p/Source 60fps mobile streaming (unlockStreamQuality):
    // Hooks the real Android MobileGoLive chain: 11630 (canUseStreamSetting), 11628 (canStreamWithSettings),
    // 11627 (canStreamWithPreset + getApplicationStreamPresetValues + getMaxSettingsForPreset), 2053 (canStreamQuality), 5060, and 5910.
    function unlockStreamFalse(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("unlockStreamQuality")) { patchHit("unlockStreamQuality"); return false; }
        return res;
    }
    function unlockStreamTrue(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("unlockStreamQuality")) { patchHit("unlockStreamQuality"); return true; }
        return res;
    }
    function unlockStreamNull(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("unlockStreamQuality")) { patchHit("unlockStreamQuality"); return null; }
        return res;
    }
    function streamQualityTarget() {
        const c = inspectedExport(5546, "ApplicationStreamResolutions") || {RESOLUTION_1080:1080, RESOLUTION_1440:1440, RESOLUTION_SOURCE:0};
        const f = inspectedExport(5546, "ApplicationStreamFPS") || {FPS_30:30, FPS_60:60};
        const p = settings.unlockStreamQualityPreset;
        const resolution = p === "source60" ? c.RESOLUTION_SOURCE : p === "1440p60" ? c.RESOLUTION_1440 : c.RESOLUTION_1080;
        const fps = Number(settings.unlockStreamQualityFps) === 30 ? (f.FPS_30 || 30) : (f.FPS_60 || 60);
        return {resolution, fps};
    }
    function unlockStreamPresetValues(orig, self, args) {
        const map = orig.apply(self, args);
        if (!enabled("unlockStreamQuality") || !map || typeof map !== "object") return map;
        patchHit("unlockStreamQuality");
        const presets = inspectedExport(5546, "ApplicationStreamPresets");
        const hqKey = presets && presets.PRESET_MOBILE_HIGH_QUALITY != null ? presets.PRESET_MOBILE_HIGH_QUALITY : 6;
        const vidKey = presets && presets.PRESET_VIDEO != null ? presets.PRESET_VIDEO : null;
        const target = streamQualityTarget();
        const patch = {[hqKey]:[target]};
        if (vidKey != null) patch[vidKey] = [target];
        return cloneRecord(map, patch);
    }
    function unlockStreamMaxSettings(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("unlockStreamQuality")) return res;
        const presets = inspectedExport(5546, "ApplicationStreamPresets");
        const hqKey = presets && presets.PRESET_MOBILE_HIGH_QUALITY != null ? presets.PRESET_MOBILE_HIGH_QUALITY : 6;
        const vidKey = presets && presets.PRESET_VIDEO != null ? presets.PRESET_VIDEO : null;
        if (args[0] === hqKey || (vidKey != null && args[0] === vidKey)) { patchHit("unlockStreamQuality"); return streamQualityTarget(); }
        return res;
    }
    function unlockStreamSettingsForPreset(orig, self, args) {
        const out = orig.apply(self, args);
        if (!enabled("unlockStreamQuality") || !out || typeof out !== "object") return out;
        try {
            const t = streamQualityTarget();
            const curRes = Number(out.resolution);
            const needRes = curRes !== 0 && (t.resolution === 0 || (Number.isFinite(curRes) && curRes < t.resolution));
            const curFps = Number(out.fps) || 0;
            const needFps = curFps < t.fps;
            if (!needRes && !needFps) return out;
            patchHit("unlockStreamQuality");
            return cloneRecord(out, {
                resolution: needRes ? t.resolution : out.resolution,
                fps: needFps ? t.fps : out.fps,
                maxResolution: out.maxResolution != null ? (needRes ? t.resolution : out.maxResolution) : out.maxResolution,
                maxFPS: out.maxFPS != null ? (needFps ? t.fps : out.maxFPS) : out.maxFPS
            });
        } catch (_) { return out; }
    }
    function unlockStreamMaxQuality(orig, self, args) {
        const out = orig.apply(self, args);
        if (!enabled("unlockStreamQuality") || !out || typeof out !== "object") return out;
        try {
            const t = streamQualityTarget();
            patchHit("unlockStreamQuality");
            const next = cloneRecord(out, {
                maxFrameRate: Math.max(Number(out.maxFrameRate) || 0, t.fps)
            });
            if (out.maxResolution && typeof out.maxResolution === "object") {
                next.maxResolution = cloneRecord(out.maxResolution,
                    t.resolution === 0 ? {type:"SOURCE", resolution:0} : {type:"FIXED", resolution:t.resolution});
            }
            return next;
        } catch (_) { return out; }
    }
    function unlockStreamVideoQuality(exports) {
        try {
            const mgr = exports && exports.VideoQualityManager;
            if (!mgr || !mgr.prototype) return exports;
            const wrapQ = (orig, self, args) => {
                const out = orig.apply(self, args);
                if (!enabled("unlockStreamQuality") || !out || typeof out !== "object") return out;
                try {
                    const fps = streamQualityTarget().fps;
                    if (out.capture && typeof out.capture === "object") out.capture.framerate = Math.max(Number(out.capture.framerate) || 0, fps);
                    if (out.encode && typeof out.encode === "object") out.encode.framerate = Math.max(Number(out.encode.framerate) || 0, fps);
                    patchHit("unlockStreamQuality");
                } catch (_) { void _; }
                return out;
            };
            hookExport(mgr.prototype, "getDefaultGoliveQuality", wrapQ);
            hookExport(mgr.prototype, "getGoliveQuality", wrapQ);
        } catch (e) { dlog("W", "unlockStreamQuality.vqm", e); }
        return exports;
    }
    // Core Android 14-17 mobile screenshare fix (active on every Bettercord build):
    // In #11625 (useScreenshareUtils), Discord shows "No Screen Share Permission / This channel has special permissions"
    // whenever ForegroundServiceManager.isForegroundServiceRunning() returns false (Lvb/c.b == null) — even in DMs!
    // We detach bgKeepAlive's dataSync handler, boot SCREEN_SHARE (type 2 = mediaProjection) via #10131 (which uses our
    // patched Laf/g so it works even without RECORD_AUDIO), and invoke MediaEngine.startBroadcast() directly.
    const SCREENSHARE_BOOT_KEY = "bettercord-screenshare-boot";
    function screenshareDiagSnapshot() {
        return diagCall("screenshare", "").then(raw => {
            try { return JSON.parse(raw); } catch (_) { return null; }
        }).catch(() => null);
    }
    function screenshareReasonMessage(channel, diag) {
        if (channel && typeof channel.isGuildStageVoice === "function" && channel.isGuildStageVoice()) {
            return tr("Stage channels require you to be a Speaker before you can share your screen.");
        }
        if (diag && !diag.fgsRunning) {
            if (!diag.postNotifications) return tr("Android blocked the screen-share service because notifications are off for Bettercord. Enable notifications in Android App Info.");
            return tr("Android Foreground Service did not start (SDK {sdk}, mic={mic}). Rejoin the call or grant microphone/notification permission.", {sdk:diag.sdkInt || "?", mic:diag.recordAudio ? "on" : "off"});
        }
        return tr("This server channel does not grant Video / Stream permission to your role.");
    }
    const screenshareState = {busy:false, timer:undefined, unsub:null};
    function screenshareClearBoot(fg) {
        if (screenshareState.timer !== undefined) { clearTimeout(screenshareState.timer); screenshareState.timer = undefined; }
        if (typeof screenshareState.unsub === "function") {
            const u = screenshareState.unsub;
            screenshareState.unsub = null;
            try { u(); } catch (_) { void _; }
        }
        screenshareState.busy = false;
        try { if (fg && typeof fg.removeServiceHandler === "function") fg.removeServiceHandler(SCREENSHARE_BOOT_KEY); } catch (_) { void _; }
    }
    function screenshareLaunchAndroid(channel, fallbackOrig, self, args) {
        if (screenshareState.busy) {
            dlog("I", "screenshare", "Launch already in progress; ignoring duplicate tap");
            return;
        }
        // Always release bgKeepAlive's dataSync (type 0) handler so ForegroundService transitions cleanly to SCREEN_SHARE (type 2).
        bgKeepAliveDetach();
        const veMod = inspectedExport(2139, "getVoiceEngine");
        const ve = typeof veMod === "function" ? veMod() : null;
        if (!ve || ve.platform !== "android" || typeof ve.startBroadcast !== "function") {
            return fallbackOrig.apply(self, args);
        }
        const fg = bgKeepAlive.fg || inspectedExport(11077, "default");
        if (!fg || typeof fg.isForegroundServiceRunning !== "function") {
            return fallbackOrig.apply(self, args);
        }
        screenshareState.busy = true;
        let finished = false;
        const finishBroadcast = () => {
            if (finished) return;
            finished = true;
            dlog("I", "screenshare", "ForegroundService active -> launching startBroadcast()");
            if (enabled("unlockStreamQuality")) patchHit("unlockStreamQuality");
            try { ve.startBroadcast(); } catch (e) { dlog("E", "screenshare", "startBroadcast failed: " + dlogText(e)); screenshareClearBoot(fg); return; }
            // Keep SCREEN_SHARE (type 2) ForegroundService handler alive for the entire stream (#31).
            // Removing it 800ms after STREAM_CREATE revokes MediaProjection on Android 14-16 and leaves viewers on a black screen.
            let streamLive = false;
            try {
                const disp = inspectedExport(572, "default");
                if (disp && typeof disp.subscribe === "function" && typeof disp.unsubscribe === "function") {
                    const me = currentId();
                    const onStreamEvent = evt => {
                        if (!evt) return;
                        if (evt.type === "STREAM_CREATE") {
                            streamLive = true;
                            screenshareState.busy = false;
                            if (screenshareState.timer !== undefined) { clearTimeout(screenshareState.timer); screenshareState.timer = undefined; }
                            return;
                        }
                        if (evt.type === "STREAM_DELETE") {
                            later(() => screenshareClearBoot(fg), 300);
                            return;
                        }
                        if (evt.type === "VOICE_STATE_UPDATES") {
                            const list = Array.isArray(evt.voiceStates) ? evt.voiceStates : [];
                            const mine = list.find(v => v && String(v.userId) === String(me));
                            if (!mine) return;
                            if (mine.selfStream && mine.channelId) {
                                streamLive = true;
                                screenshareState.busy = false;
                                if (screenshareState.timer !== undefined) { clearTimeout(screenshareState.timer); screenshareState.timer = undefined; }
                            } else if (streamLive || !mine.channelId) {
                                later(() => screenshareClearBoot(fg), 300);
                            }
                        }
                    };
                    disp.subscribe("STREAM_CREATE", onStreamEvent);
                    disp.subscribe("STREAM_DELETE", onStreamEvent);
                    disp.subscribe("VOICE_STATE_UPDATES", onStreamEvent);
                    screenshareState.unsub = () => {
                        try { disp.unsubscribe("STREAM_CREATE", onStreamEvent); } catch (_) { void _; }
                        try { disp.unsubscribe("STREAM_DELETE", onStreamEvent); } catch (_) { void _; }
                        try { disp.unsubscribe("VOICE_STATE_UPDATES", onStreamEvent); } catch (_) { void _; }
                    };
                }
            } catch (_) { void _; }
            screenshareState.timer = later(() => { if (!streamLive) screenshareClearBoot(fg); }, 35000);
        };
        const bootAndRetry = attempt => {
            if (finished) return;
            if (attempt === 0 && typeof fg.updateServiceHandler === "function") {
                dlog("I", "screenshare", "ForegroundService was stopped; starting SCREEN_SHARE (type 2) handler");
                try {
                    fg.updateServiceHandler(SCREENSHARE_BOOT_KEY, {
                        title:tr("Screen sharing"),
                        content:tr("Preparing screen capture"),
                        priority:1,
                        type:2,
                        usesGateway:false
                    });
                } catch (e) { dlog("W", "screenshare", "updateServiceHandler boot failed: " + dlogText(e)); }
            }
            later(() => {
                if (finished) return;
                try {
                    fg.isForegroundServiceRunning(running => {
                        if (running) { finishBroadcast(); return; }
                        if (attempt < 2) { bootAndRetry(attempt + 1); return; }
                        finished = true;
                        screenshareClearBoot(fg);
                        screenshareDiagSnapshot().then(diag => {
                            dlog("W", "screenshare", "FGS still not running after boot retries: " + JSON.stringify(diag || {}));
                            const ui = reviewUI();
                            const msg = screenshareReasonMessage(channel, diag);
                            if (ui && typeof ui.showAlert === "function") {
                                try {
                                    ui.showAlert({title:tr("Screen share blocked"), body:msg, confirmText:tr("OK")});
                                    return;
                                } catch (_) { void _; }
                            }
                            reviewToast(ui, msg, bcIcon(9590, "ScreenIcon"));
                        });
                    });
                } catch (e) {
                    dlog("E", "screenshare", "isForegroundServiceRunning check failed: " + dlogText(e));
                    finishBroadcast();
                }
            }, attempt === 0 ? 220 : 450);
        };
        try {
            fg.isForegroundServiceRunning(running => {
                if (running) finishBroadcast();
                else bootAndRetry(0);
            });
        } catch (e) {
            screenshareClearBoot(fg);
            dlog("W", "screenshare", e);
            return fallbackOrig.apply(self, args);
        }
    }
    function screenshareStartStreamHook(orig, self, args) {
        if (safeModeState.active || settings.masterPause) return orig.apply(self, args);
        return screenshareLaunchAndroid(null, orig, self, args);
    }
    function screenshareTryStartHook(orig, self, args) {
        if (safeModeState.active || settings.masterPause) return orig.apply(self, args);
        const channel = args[0];
        const getPerm = inspectedExport(12315, "getVideoPermission");
        const allowed = typeof getPerm === "function" ? getPerm(channel) : true;
        if (!allowed) {
            const ui = reviewUI();
            const msg = screenshareReasonMessage(channel, {fgsRunning:true});
            dlog("I", "screenshare", "Channel permission check denied: " + msg);
            if (ui && typeof ui.showAlert === "function") {
                try { ui.showAlert({title:tr("Cannot stream in this channel"), body:msg, confirmText:tr("OK")}); return; } catch (_) { void _; }
            }
            return orig.apply(self, args);
        }
        return screenshareLaunchAndroid(channel, orig, self, args);
    }
    function StreamQualitySettings() {
        useSettings("unlockStreamQuality");
        useLanguage();
        const [diag, setDiag] = React.useState(null);
        React.useEffect(() => {
            let alive = true;
            screenshareDiagSnapshot().then(d => { if (alive && d) setDiag(d); }).catch(() => {});
            return () => { alive = false; };
        }, []);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("unlockStreamQuality"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const fgsSummary = diag
            ? tr("SDK {sdk} \u00b7 Notifications: {notif} \u00b7 Mic: {mic} \u00b7 FGS active: {fgs}", {
                sdk:diag.sdkInt || "?",
                notif:diag.postNotifications ? "on" : "off",
                mic:diag.recordAudio ? "on" : "off",
                fgs:diag.fgsRunning ? "yes" : "no"
            })
            : tr("Tap screenshare in a call to trigger Android Foreground Service bootstrap.");
        return settingsBody(ui, [
            clientOnlyCard("client-only", "Unlocks client-side resolution, FPS, and GoLive controls locally. Discord's servers may still cap stream quality on non-Nitro accounts."),
            on ? null : offCard("status", bcIcon(9590, "ScreenIcon"), "unlockStreamQuality"),
            radioGroup(ui, "preset", "High Quality screenshare target", "unlockStreamQualityPreset", on, [
                ["1080p60", "1080p (Recommended)", "Crisp Full HD stream encoding on Android WebRTC hardware encoder.", rowIcon(9590, "ScreenIcon")],
                ["1440p60", "1440p (Quad HD)", "Quad HD stream encoding for high-DPI phone screens.", rowIcon(9590, "ScreenIcon")],
                ["source60", "Source (Native Screen)", "Encodes at your phone's native display resolution.", rowIcon(9590, "ScreenIcon")]
            ]),
            radioGroup(ui, "fps", "Target frame rate", "unlockStreamQualityFps", on, [
                [60, "60 FPS (Smooth)", "Unlocks fluid 60 FPS capture and GoLive quality floor.", rowIcon(9590, "ScreenIcon")],
                [30, "30 FPS (Battery Saver)", "Keeps HD/Source resolution while conserving battery and thermals.", rowIcon(5980, "ClockIcon")]
            ]),
            el(Group, {key:"opts", title:tr("GoLive Experience")},
                switchRow(Switch, "unlockStreamQualityBypassUpsell", "Hide GoLive Nitro upsell", "Suppresses Nitro quality upgrade prompts inside the mobile GoLive sheet.", rowIcon(18032, "SparklesIcon"))),
            statusCard("ss-diag", fgsSummary, {title:tr("Android Screenshare Readiness"), IconComponent:bcIcon(9590, "ScreenIcon"), accent:!!(diag && diag.postNotifications)}),
            footnote("note", "Select High Quality in Discord's Screenshare sheet. Video encoding happens locally on your phone over WebRTC.")
        ].filter(Boolean));
    }

    // 12. Unlock Spotify free features (unlockSpotifyFree): hooks SpotifyUtils (#11374) & opens spotify:track: directly on fallback.
    function unlockSpotifyTrue(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("unlockSpotifyFree")) { patchHit("unlockSpotifyFree"); return true; }
        return res;
    }
    function unlockSpotifyResolve(orig, self, args) {
        if (enabled("unlockSpotifyFree")) { patchHit("unlockSpotifyFree"); return Promise.resolve(true); }
        return orig.apply(self, args);
    }
    function unlockSpotifyButtonFallback(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0];
        if (!enabled("unlockSpotifyFree") || !React || !tree || !props || !props.activity || !props.activity.sync_id) return tree;
        const syncId = String(props.activity.sync_id);
        return cloneTree(tree, (node, p) => {
            if (!p || typeof p.onPress !== "function" || p.__bcSpotifyWrapped) return p;
            const prev = p.onPress;
            return cloneRecord(p, {__bcSpotifyWrapped:true, onPress:function () {
                patchHit("unlockSpotifyFree");
                try {
                    const out = prev.apply(this, arguments);
                    if (out && typeof out.catch === "function") return out.catch(() => openLink("spotify:track:" + syncId));
                    return out;
                } catch (_) { openLink("spotify:track:" + syncId); }
            }});
        }, 0);
    }

    // 13. Prevent voice note cancel (noVoiceCancel): blocks accidental CANCELLING animation slips (#13092) and immediate slip-cancel calls (#13182).
    let noVoiceCancelBlockedAt = 0;
    function noVoiceCancelState(orig, self, args) {
        if (enabled("noVoiceCancel")) {
            const c = inspectedExport(12986, "VoiceMessageAnimationState");
            const store = inspectedExport(12985, "useVoiceMessagesUIStore");
            const st = store && typeof store.getState === "function" ? store.getState() : null;
            const val = args[0];
            const isCancelling = c ? (val === c.CANCELLING || (Array.isArray(val) && val.indexOf(c.CANCELLING) >= 0)) : String(val).toUpperCase().indexOf("CANCEL") >= 0;
            if (isCancelling && st && st.recordingStatus === "STARTED") {
                noVoiceCancelBlockedAt = Date.now();
                patchHit("noVoiceCancel");
                return;
            }
        }
        return orig.apply(self, args);
    }
    function noVoiceCancelEndHook(orig, self, args) {
        if (enabled("noVoiceCancel") && noVoiceCancelBlockedAt && (Date.now() - noVoiceCancelBlockedAt) < 1200) {
            const store = inspectedExport(12985, "useVoiceMessagesUIStore");
            const st = store && typeof store.getState === "function" ? store.getState() : null;
            if (st && st.recordingStatus === "STARTED") {
                patchHit("noVoiceCancel");
                return Promise.resolve();
            }
        }
        noVoiceCancelBlockedAt = 0;
        return orig.apply(self, args);
    }

    // 14. Unlock soundboard sounds (unlockSoundboard): unlocks 18561 (useSoundboardSoundLock), 7484 (canUseSoundboardSound),
    // 2053 (canUseSoundboardEverywhere), and adds local preview + audio link fallback if Discord's server returns 403.
    function unlockSoundboardLockHook(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("unlockSoundboard") || !res || typeof res !== "object") return res;
        patchHit("unlockSoundboard");
        return cloneRecord(res, {isLocked:false, lockedReason:undefined});
    }
    function unlockSoundboardCanUse(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("unlockSoundboard")) { patchHit("unlockSoundboard"); return true; }
        return res;
    }
    function unlockSoundboardSectionFalse(orig, self, args) {
        if (enabled("unlockSoundboard")) { patchHit("unlockSoundboard"); return false; }
        return orig.apply(self, args);
    }
    function unlockSoundboardPlay(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("unlockSoundboard") || !res || typeof res.catch !== "function") return res;
        const sound = args[1] || args[0];
        return res.catch(() => {
            patchHit("unlockSoundboard");
            try {
                const getUrl = inspectedExport(16528, "default");
                const url = typeof getUrl === "function" && sound && sound.soundId ? getUrl(sound.soundId) : "";
                const ui = reviewUI();
                if (url && ui && (ui.clipboard || RN.Clipboard)) {
                    (ui.clipboard || RN.Clipboard).setString(url);
                    reviewToast(ui, "Played locally \u00b7 Sound link copied", bcIcon(13559, "SoundboardIcon"));
                } else {
                    reviewToast(ui, "Played locally (server requires Nitro)", bcIcon(13559, "SoundboardIcon"));
                }
            } catch (e) { dlog("W", "unlockSoundboard", e); }
        });
    }

    // 15. Detailed message reactors (whoReacted): auto-loads reactors via ReactionActionCreators (#8318) on open.
    const WHO_REACTED_SHEET = "BettercordWhoReacted";
    function whoReactedOpen(channelId, message) {
        const ui = reviewUI();
        if (!enabled("whoReacted") || !message || typeof ui.showSheet !== "function") return;
        patchHit("whoReacted");
        try { ui.showSheet({key:WHO_REACTED_SHEET, content:el(WhoReactedSheet, {channelId, message}), stackingBehavior:"stack"}); } catch (e) { dlog("W", "whoReacted", e); }
    }
    function WhoReactedSheet(props) {
        useLanguage();
        const [, bump] = React.useState(0);
        const [loaded, setLoaded] = React.useState(false);
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const close = () => hideReviewSheet(ui, WHO_REACTED_SHEET);
        const clip = ui.clipboard || RN.Clipboard;
        const msg = props.message || {};
        const reactions = Array.isArray(msg.reactions) ? msg.reactions : [];
        const rxStore = inspectedExport(8456, "default");
        React.useEffect(() => {
            const getReactors = inspectedExport(8457, "getReactors");
            if (typeof getReactors !== "function" || !reactions.length) { setLoaded(true); return; }
            let alive = true;
            const tasks = [];
            reactions.slice(0, 30).forEach(rx => {
                if (!rx || !rx.emoji) return;
                tasks.push(() => getReactors(props.channelId, msg.id, rx.emoji, {limit:100, type:0}));
                if (rx.burst_count > 0) tasks.push(() => getReactors(props.channelId, msg.id, rx.emoji, {limit:100, type:1}));
            });
            (async () => {
                for (let i = 0; i < tasks.length && alive; i += 6) {
                    await Promise.all(tasks.slice(i, i + 6).map(fn => {
                        try { return Promise.resolve(fn()).catch(() => {}); }
                        catch (_) { return Promise.resolve(); }
                    }));
                }
                if (alive) { setLoaded(true); bump(n => n + 1); }
            })();
            return () => { alive = false; };
        }, [props.channelId, msg.id]);
        const copyVal = (val, label) => () => {
            try { if (clip && clip.setString) clip.setString(String(val)); } catch (e) { dlog("W", "whoReacted", e); }
            haptic("IMPACT_LIGHT");
            reviewToast(ui, label, bcIcon(7683, "CircleCheckIcon"));
        };
        const header = ui.Header ? el(ui.Header, {title:tr("Message reactors"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        const sections = reactions.map((rx, idx) => {
            const em = rx && rx.emoji || {};
            const totalCnt = (rx.count || 0) + (rx.burst_count || 0);
            const label = (em.name || "?") + " \u00b7 " + totalCnt;
            const seenU = new Set();
            const users = [];
            const collectType = rtype => {
                try {
                    const map = rxStore && typeof rxStore.getReactions === "function" ? rxStore.getReactions(props.channelId, msg.id, em, 100, rtype) : null;
                    if (map && typeof map.forEach === "function") map.forEach(u => {
                        if (u && u.id && !seenU.has(u.id)) { seenU.add(u.id); users.push(u); }
                    });
                } catch (e) { dlog("W", "whoReacted", e); }
            };
            collectType(0);
            if (rx.burst_count > 0) collectType(1);
            const allIds = users.map(u => u.id).join(", ");
            return el(Group, {key:"rx-" + idx, title:label},
                users.length && Row ? users.slice(0, 50).map(u => el(Row, {key:u.id, label:u.globalName || u.username || String(u.id), subLabel:String(u.id), icon:rowIcon(12436, "UserIcon"), onPress:copyVal(u.id, "User ID copied")})) :
                    Row ? el(Row, {key:"loading-" + idx, label:loaded ? tr("No reactors loaded") : tr("Loading reactors\u2026"), subLabel:em.id ? "Emoji ID: " + em.id : undefined, icon:rowIcon(9528, "ReactionIcon"), onPress:em.id ? copyVal(em.id, "Emoji ID copied") : undefined}) : null,
                allIds && Row ? el(Row, {key:"copy-all-" + idx, label:tr("Copy all reactor IDs"), icon:rowIcon(5971, "CopyIcon"), onPress:copyVal(allIds, "Reactor IDs copied")}) : null);
        });
        const body = sections.length ? sections : [statusCard("empty", "This message has no reactions yet.", {IconComponent:bcIcon(9528, "ReactionIcon")})];
        return serverEditScroll(ui, header, el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:14}}, body.filter(Boolean)));
    }
    function whoReactedSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("whoReacted") || !React || !tree || !message || !Array.isArray(message.reactions) || !message.reactions.length) return tree;
        const channelId = String(message.channel_id || message.channelId || props.channel && props.channel.id || "");
        return sheetAddRow(tree, props, "bettercord-who-reacted", tr("View all reactors"), bcIcon(9528, "ReactionIcon"),
            () => whoReactedOpen(channelId, message));
    }

    // 16. Bypass client slowmode lock + Auto-Queue & Send (bypassSlowmode)
    let slowmodeCooldownOrig = null;
    const slowmodeQueueTail = new Map();
    function bypassSlowmodeTrue(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("bypassSlowmode")) { patchHit("bypassSlowmode"); return true; }
        return res;
    }
    function bypassSlowmodeZero(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("bypassSlowmode")) { patchHit("bypassSlowmode"); return 0; }
        return res;
    }
    function bypassSlowmodeFalse(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("bypassSlowmode")) { patchHit("bypassSlowmode"); return false; }
        return res;
    }
    function bypassSlowmodeSend(orig, self, args) {
        if (!enabled("bypassSlowmode") || !settings.bypassSlowmodeQueue || typeof slowmodeCooldownOrig !== "function") return orig.apply(self, args);
        const channelId = args[0];
        let waitMs = 0;
        try { waitMs = Number(slowmodeCooldownOrig(channelId, 0)) || 0; } catch (_) { waitMs = 0; }
        const now = Date.now();
        const prevTail = slowmodeQueueTail.get(channelId) || 0;
        if (waitMs > 300 || prevTail > now) {
            patchHit("bypassSlowmode");
            const baseMs = Math.max(now, prevTail);
            const delay = Math.max(350, (baseMs - now) + (waitMs > 300 ? waitMs : 0) + 250);
            slowmodeQueueTail.set(channelId, now + delay);
            const secs = (delay / 1000).toFixed(1);
            reviewToast(reviewUI(), tr("Queued · sending in {s}s", {s:secs}), bcIcon(12198, "TimerIcon"));
            const savedArgs = Array.from(args);
            return new Promise((resolve, reject) => {
                later(() => {
                    if (slowmodeQueueTail.get(channelId) <= now + delay) {
                        if (Date.now() >= (slowmodeQueueTail.get(channelId) || 0)) slowmodeQueueTail.delete(channelId);
                    }
                    try { Promise.resolve(orig.apply(self, savedArgs)).then(resolve, reject); }
                    catch (e) { reject(e); }
                }, delay, false);
            });
        }
        return orig.apply(self, args);
    }
    function BypassSlowmodeSettings() {
        useSettings("bypassSlowmode");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("bypassSlowmode"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(12198, "TimerIcon"), "bypassSlowmode"),
            el(Group, {key:"opts", title:tr("Slowmode")},
                switchRow(Switch, "bypassSlowmodeQueue", "Auto-queue early sends", "Automatically queues messages sent during slowmode and dispatches them the instant the cooldown ends.", rowIcon(12198, "TimerIcon"))),
            footnote("note", "Unlocks the composer immediately so you can type and hit Send right away without hitting server rate-limit errors.")
        ].filter(Boolean));
    }

    // 17. Full typing usernames (typingNames): hooks useTypingText (#13099) so 4+ typers show real names instead of "Several people are typing...".
    function typingNamesDisplay(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("typingNames") || !Array.isArray(res) || res.length <= 3) return res;
        patchHit("typingNames");
        return res.slice(0, 12);
    }
    function typingNamesTextHook(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("typingNames")) return res;
        const first = args[0];
        const ids = first && Array.isArray(first.typingUserIds) ? first.typingUserIds : (Array.isArray(args[1]) ? args[1] : null);
        if (!ids || ids.length <= 3) return res;
        patchHit("typingNames");
        const nickMod = inspectedExport(5857, "default") || inspectedExport(5857);
        const guildId = first && (first.guildId || first.guild_id || (typeof first.getGuildId === "function" ? first.getGuildId() : null));
        const channelId = first && (first.channelId || first.id || null);
        const names = ids.slice(0, 6).map(uid => {
            try {
                const u = userStore && typeof userStore.getUser === "function" ? userStore.getUser(uid) : null;
                if (nickMod && typeof nickMod.getName === "function" && u) return nickMod.getName(guildId, channelId, u) || u.globalName || u.username;
                return u ? (u.globalName || u.username) : String(uid);
            } catch (_) { return String(uid); }
        }).filter(Boolean);
        if (!names.length) return res;
        const extra = ids.length > names.length ? " +" + (ids.length - names.length) : "";
        return names.join(", ") + extra + " " + tr("are typing\u2026");
    }

    // 18. Hide noisy system messages (hideSystemMessages): filters cleanly inside createChannelStream (#13081) using MessageTypes (#1087).
    function hideSystemMessageShouldDropMsg(msg) {
        if (!enabled("hideSystemMessages") || !msg) return false;
        const mt = inspectedExport(1071, "MessageTypes") || {};
        const t = msg.type;
        const joinT = mt.USER_JOIN != null ? mt.USER_JOIN : 7;
        const pinT = mt.CHANNEL_PINNED_MESSAGE != null ? mt.CHANNEL_PINNED_MESSAGE : 6;
        const threadT = mt.THREAD_CREATED != null ? mt.THREAD_CREATED : 18;
        const pollT = mt.POLL_RESULT != null ? mt.POLL_RESULT : 46;
        if (t === joinT && settings.hideSystemMessagesJoin) { patchHit("hideSystemMessages"); return true; }
        if ((t === 8 || t === 9 || t === 10 || t === 11) && settings.hideSystemMessagesBoost) { patchHit("hideSystemMessages"); return true; }
        if (t === pinT && settings.hideSystemMessagesPin) { patchHit("hideSystemMessages"); return true; }
        if (t === threadT && settings.hideSystemMessagesThread) { patchHit("hideSystemMessages"); return true; }
        if (t === pollT && settings.hideSystemMessagesPoll) { patchHit("hideSystemMessages"); return true; }
        return false;
    }
    function HideSystemMessagesSettings() {
        useSettings("hideSystemMessages");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("hideSystemMessages"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(10895, "ShieldIcon"), "hideSystemMessages"),
            el(Group, {key:"types", title:tr("Hide in chat")},
                switchRow(Switch, "hideSystemMessagesJoin", "Welcome / Join messages", "Hides \"X joined the server\" system notices.", rowIcon(5961, "UserPlusIcon")),
                switchRow(Switch, "hideSystemMessagesBoost", "Server boost messages", "Hides \"X just boosted the server\" notices.", rowIcon(10144, "BoostGemIcon")),
                switchRow(Switch, "hideSystemMessagesPin", "Pin notifications", "Hides \"X pinned a message to this channel\" notices.", rowIcon(10899, "PinIcon")),
                switchRow(Switch, "hideSystemMessagesThread", "Thread creation notices", "Hides \"X started a thread\" system rows.", rowIcon(6798, "ThreadIcon")),
                switchRow(Switch, "hideSystemMessagesPoll", "Poll result notices", "Hides poll closed summary system rows.", rowIcon(11498, "PollsIcon"))),
            footnote("note", "Filters system notices cleanly before rows render. Open chats update immediately.")
        ].filter(Boolean));
    }

    // 19. Skip block & ignore confirmation sheets (quickBlockIgnore)
    let quickBlockLast = {key:"", at:0};
    function quickBlockSheet(kind) {
        return function (orig, self, args) {
            const res = orig.apply(self, args);
            if (!enabled("quickBlockIgnore")) return res;
            const props = args[0] || {};
            const userId = props.userId || (props.user && props.user.id);
            const rel = inspectedExport(8020, "default");
            if (userId && rel) {
                patchHit("quickBlockIgnore");
                const sig = kind + ":" + userId, now = Date.now();
                if (quickBlockLast.key !== sig || (now - quickBlockLast.at) > 1000) {
                    quickBlockLast = {key:sig, at:now};
                    later(() => {
                        try {
                            if (kind === "block" && typeof rel.blockUser === "function") rel.blockUser(userId);
                            else if (kind === "ignore" && typeof rel.ignoreUser === "function") rel.ignoreUser(userId);
                            const ui = reviewUI();
                            const sheetKey = kind === "block" ? "BLOCK_CONFIRMATION_ACTION_SHEET" : "IGNORE_CONFIRMATION_ACTION_SHEET";
                            if (ui.sheets && typeof ui.sheets.hideActionSheet === "function") ui.sheets.hideActionSheet(sheetKey);
                            if (ui.sheets && typeof ui.sheets.hideAllActionSheets === "function") ui.sheets.hideAllActionSheets();
                        } catch (e) { dlog("W", "quickBlockIgnore", e); }
                    }, 0);
                }
                return null;
            }
            return res;
        };
    }

    // 20. Skip server onboarding (skipOnboarding)
    function skipOnboardingNoop(orig, self, args) {
        if (enabled("skipOnboarding")) { patchHit("skipOnboarding"); return Promise.resolve(false); }
        return orig.apply(self, args);
    }
    function skipOnboardingFalse(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("skipOnboarding")) { patchHit("skipOnboarding"); return false; }
        return res;
    }

    // 21. Enhanced Developer Mode & quick ID/Mention copying (alwaysDeveloperMode): hooks 4831.DeveloperMode (251 callers) + 16924.
    function devModeCopy(val, label) {
        patchHit("alwaysDeveloperMode");
        const ui = reviewUI(), clip = ui.clipboard || RN.Clipboard;
        try { if (clip && clip.setString) clip.setString(String(val)); } catch (e) { dlog("W", "devMode", e); }
        haptic("IMPACT_LIGHT");
        reviewToast(ui, label, bcIcon(7683, "CircleCheckIcon"));
    }
    function devModeMessageSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("alwaysDeveloperMode") || !React || !tree || !message || !message.id) return tree;
        const chId = String(message.channel_id || message.channelId || props.channel && props.channel.id || "");
        const guildId = props.channel && props.channel.guild_id ? String(props.channel.guild_id) : "@me";
        const host = (global.GLOBAL_ENV && global.GLOBAL_ENV.PRIMARY_DOMAIN) ? "https://" + global.GLOBAL_ENV.PRIMARY_DOMAIN : "https://discord.com";
        const linkAndId = host + "/channels/" + guildId + "/" + chId + "/" + message.id + " (" + message.id + ")";
        return sheetAddRow(tree, props, "bettercord-dev-msg", tr("Copy Link + ID"), bcIcon(11485, "IdIcon"),
            () => devModeCopy(linkAndId, "Link and ID copied"));
    }
    function devModeProfileSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0];
        const userId = props && (props.userId || (props.user && props.user.id));
        if (!enabled("alwaysDeveloperMode") || !React || !tree || !userId) return tree;
        return profileMenuAddItem(tree, "bcDevUser", tr("Copy User Mention"),
            () => devModeCopy("<@" + userId + ">", "User mention copied"));
    }
    const devModeChannelSheet = sheetInnerHook(function (tree, props) {
        const channelId = props && (props.channelId || (props.channel && props.channel.id));
        if (!enabled("alwaysDeveloperMode") || !React || !tree || !channelId) return tree;
        return sheetAddRow(tree, props, "bettercord-dev-chan", tr("Copy Channel Mention"), bcIcon(17968, "HashmarkIcon"),
            () => devModeCopy("<#" + channelId + ">", "Channel mention copied"), "ChannelLongPress-" + channelId);
    });

    // 22. Freeze animated stickers (disableStickerAutopreview): live runtime hook on StickersUtils.shouldAnimateSticker (#6520).
    function shouldAnimateStickerHook(orig, self, args) {
        const freeze = enabled("disableStickerAutopreview") || (enabled("performanceBoost") && settings.perfFreezeMedia);
        if (freeze) {
            if (enabled("disableStickerAutopreview")) patchHit("disableStickerAutopreview");
            else patchHit("performanceBoost");
            return !!args[1];
        }
        return orig.apply(self, args);
    }

    // =========================================================================
    // 12 BRAND-NEW PATCHES (Phase 2: Performance Engine, Pin DMs, Creation Date,
    // Copy Embeds, Reveal Masked Links, Confirm Reactions, Keyword Alerts,
    // Clean Composer, Friend Invites, Quote Forward, Copy Profile Details, Friend Guard)
    // =========================================================================

    // 23. Performance & Speed Booster (performanceBoost)
    const perfState = {lastTrim:null, busy:false, cacheBusy:false, cacheStats:null, bgTimer:undefined, appSub:null};
    function perfNoop(orig, self, args) {
        if (enabled("performanceBoost") && settings.perfStopTrackers) { patchHit("performanceBoost"); return; }
        return orig.apply(self, args);
    }
    function perfPromiseNull(orig, self, args) {
        if ((enabled("performanceBoost") && settings.perfStopTrackers) || enabled("hideUpsells")) {
            if (enabled("performanceBoost")) patchHit("performanceBoost");
            if (enabled("hideUpsells")) patchHit("hideUpsells");
            return Promise.resolve(null);
        }
        return orig.apply(self, args);
    }
    function perfChildrenPassthrough(orig, self, args) {
        if (enabled("performanceBoost") && settings.perfStopTrackers) {
            patchHit("performanceBoost");
            return args && args[0] && args[0].children !== undefined ? args[0].children : null;
        }
        return orig.apply(self, args);
    }
    // Always guard SurveyStore.getCurrentSurvey (#7889): blocks nag surveys when Performance Booster or Hide Upsells is on,
    // and drops malformed/blank Discord survey payloads (missing prompt) that otherwise pop up an empty "Okay / No thanks" modal.
    function surveyGuardHook(orig, self, args) {
        if ((enabled("performanceBoost") && settings.perfStopTrackers) || enabled("hideUpsells")) {
            if (enabled("performanceBoost")) patchHit("performanceBoost");
            if (enabled("hideUpsells")) patchHit("hideUpsells");
            return null;
        }
        const res = orig.apply(self, args);
        if (!res || typeof res !== "object" || typeof res.prompt !== "string" || !res.prompt.trim()) return null;
        return res;
    }
    function perfFalse(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("performanceBoost") && settings.perfStopTrackers) { patchHit("performanceBoost"); return false; }
        return res;
    }
    function perfEmptyArr(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("performanceBoost") && settings.perfStopTrackers) { patchHit("performanceBoost"); return []; }
        return res;
    }
    function perfFreezeMediaFalse(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("performanceBoost") && settings.perfFreezeMedia) { patchHit("performanceBoost"); return false; }
        return res;
    }
    function hookTTITracker(exports) {
        if (!exports || !exports.default) return exports;
        let t = exports.default;
        for (const m of ["recordRender", "recordMessageRender", "processNativeLogs", "serializeTTITracker", "serializeAppStartupMetrics"]) {
            if (typeof t[m] === "function") t = hookExport(t, m, perfNoop);
        }
        return t !== exports.default ? replaceValue(exports, "default", t) : exports;
    }
    function perfRunTrim(silent) {
        if (perfState.busy) return Promise.resolve(null);
        perfState.busy = true; notify("performanceBoost");
        patchHit("performanceBoost");
        try { if (themeWallpaperSources.size > 4) themeWallpaperSources.clear(); } catch (_) { void _; }
        try { if (themeWallpapers.size > 8) themeWallpapers.clear(); } catch (_) { void _; }
        try { customRPCState.assets.clear(); customRPCState.errors.clear(); } catch (_) { void _; }
        try { serverInfo.asked.clear(); serverInfo.fetched.clear(); } catch (_) { void _; }
        try { userMapCache.clear(); reviewExports.clear(); tzFormatters.clear(); tzMinuteCache.vals.clear(); wpCache.chRaw = wpCache.gRaw = null; wpCache.chObj = {}; wpCache.gObj = {}; } catch (_) { void _; }
        return diagCall("trim").then(raw => {
            perfState.busy = false;
            let info = null;
            try { info = JSON.parse(raw); } catch (_) { info = null; }
            perfState.lastTrim = Object.assign({at:Date.now()}, info || {});
            notify("performanceBoost");
            if (!silent) {
                const freed = (info && info.freedBytes || 0) + (info && info.cacheFreedBytes || 0);
                haptic("IMPACT_LIGHT");
                reviewToast(reviewUI(), freed > 0 ? tr("Freed {size} of memory & cache", {size:dlogBytes(freed)}) : tr("Image & memory caches trimmed"), bcIcon(12323, "SpeedometerIcon"));
            }
            return info;
        }, () => {
            perfState.busy = false; notify("performanceBoost");
            if (!silent) reviewToast(reviewUI(), "Memory trim unavailable", bcIcon(8104, "WarningIcon"));
            return null;
        });
    }
    function perfNetworkPost(orig, self, args) {
        const req = args[0];
        if (enabled("performanceBoost") && settings.perfNetworkSaver && req && typeof req.url === "string" &&
            req.interceptResponse !== questIntercept && /^(?:\/api\/v\d+)?\/(?:science|track|metrics|telemetry|client-analytics)(?:\/|\?|$)/i.test(req.url)) {
            perfState.blocked = (perfState.blocked || 0) + 1;
            patchHit("performanceBoost");
            return Promise.resolve({ok:true, status:204, body:{}});
        }
        return orig.apply(self, args);
    }
    function performanceSync() {
        try {
            if (!RN || !RN.AppState || typeof RN.AppState.addEventListener !== "function") return;
            if (enabled("performanceBoost") && (settings.perfAutoTrimBg || settings.perfBatterySaver)) {
                if (!perfState.appSub) {
                    perfState.appSub = RN.AppState.addEventListener("change", state => {
                        if (perfState.bgTimer !== undefined && global.clearTimeout) { global.clearTimeout(perfState.bgTimer); perfState.bgTimer = undefined; }
                        if (state === "background" && enabled("performanceBoost") && (settings.perfAutoTrimBg || settings.perfBatterySaver)) {
                            const delay = settings.perfBatterySaver ? 5000 : 15000;
                            perfState.bgTimer = later(() => { perfState.bgTimer = undefined; perfRunTrim(true); }, delay, false);
                        }
                    });
                }
            } else if (perfState.appSub) {
                if (typeof perfState.appSub.remove === "function") perfState.appSub.remove();
                perfState.appSub = null;
            }
        } catch (e) { dlog("W", "perf", e); }
    }
    function perfRefreshCacheStats() {
        diagCall("cacheStats").then(raw => {
            try { perfState.cacheStats = JSON.parse(raw); notify("performanceBoost"); } catch (_) { void _; }
        }, () => {});
    }
    function perfRunClearCache() {
        if (perfState.cacheBusy) return;
        perfState.cacheBusy = true; notify("performanceBoost"); patchHit("performanceBoost");
        diagCall("clearCache").then(raw => {
            perfState.cacheBusy = false;
            let info = null; try { info = JSON.parse(raw); } catch (_) { info = null; }
            if (info) perfState.cacheStats = {totalBytes:info.afterBytes || 0};
            notify("performanceBoost");
            haptic("IMPACT_LIGHT");
            const freed = info && info.freedBytes || 0;
            reviewToast(reviewUI(), freed > 0 ? tr("Cleared {size} of disk cache", {size:dlogBytes(freed)}) : tr("Disk & image caches cleared"), bcIcon(5978, "TrashIcon"));
        }, () => {
            perfState.cacheBusy = false; notify("performanceBoost");
            reviewToast(reviewUI(), "Cache clear unavailable", bcIcon(8104, "WarningIcon"));
        });
    }
    function PerformanceSettings() {
        useSettings("performanceBoost");
        useSettings("reload");
        useLanguage();
        React.useEffect(() => { perfRefreshCacheStats(); }, []);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("performanceBoost"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Row = ui.TableRow;
        const last = perfState.lastTrim;
        const trimSub = perfState.busy ? tr("Trimming image & memory caches\u2026") :
            last ? tr("Last trim freed {size} ({heap})", {size:dlogBytes((last.freedBytes || 0) + (last.cacheFreedBytes || 0)), heap:dlogHeap()}) :
            dlogHeap();
        return settingsBody(ui, [
            el(ReloadBanner, {key:"reload"}),
            on ? null : offCard("status", bcIcon(12323, "SpeedometerIcon"), "performanceBoost"),
            statusCard("hero", dlogHeap() + (debugLog.health ? " \u00b7 " + tr("Longest JS stall: {ms} ms", {ms:Math.max(0, debugLog.health.worst)}) : ""),
                {title:on ? tr("Performance Booster Active") : tr("Performance & Speed"), IconComponent:bcIcon(12323, "SpeedometerIcon"), accent:on}),
            el(Group, {key:"master", title:tr("Engine")},
                switchRow(Switch, "performanceBoost", "Performance & Speed Booster", "Master switch for all Bettercord runtime speed optimizations.", rowIcon(12323, "SpeedometerIcon"))),
            el(Group, {key:"boosts", title:tr("Optimizations")},
                switchRow(Switch, "perfStopTrackers", "Stop scroll & viewability trackers", "No-ops Discord's TelemetryRing, ImpressionStore, Shop card impressions, and Survey fetches during scrolling.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "perfNetworkSaver", "Block background analytics beacons", perfState.blocked ? pl(perfState.blocked, "{n} telemetry request blocked", "{n} telemetry requests blocked") : "Drops non-essential /science and /metrics network calls to save data & battery.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "perfBatterySaver", "Battery-friendly background mode", "Trims caches 5s after leaving Discord to cut background wakeups and memory drain.", rowIcon(12323, "SpeedometerIcon")),
                switchRow(Switch, "perfFreezeMedia", "Pause idle GIFs, emojis & stickers", "Stops background decoding of looping GIFs, animated emojis, and stickers until you interact with them.", rowIcon(11219, "GifIcon")),
                switchRow(Switch, "perfPauseScrollGifs", "Pause GIFs while scrolling", "Pauses animated GIFs & stickers during fast chat flings so scrolling stays smooth, then resumes when stopped.", rowIcon(11219, "GifIcon")),
                switchRow(Switch, "perfAutoTrimBg", "Auto-trim image cache in background", "Automatically clears image & memory caches after leaving Discord to prevent OS kills.", rowIcon(13564, "ImagesIcon"))),
            el(Group, {key:"tools", title:tr("Live Memory Tools")},
                Row ? el(Row, {key:"trim", label:perfState.busy ? tr("Trimming\u2026") : tr("Free Memory & Clear Image Cache"), subLabel:trimSub,
                    icon:rowIcon(5978, "TrashIcon"), disabled:perfState.busy, onPress:() => perfRunTrim(false)}) : null,
                Row ? el(Row, {key:"diskcache", label:perfState.cacheBusy ? tr("Clearing disk cache\u2026") : tr("Clear Disk & Fresco Image Cache"),
                    subLabel:perfState.cacheStats ? tr("Cached media & temp files: {size}", {size:dlogBytes(perfState.cacheStats.totalBytes || 0)}) : tr("Purges Fresco image disk cache and stale temp files without logging out."),
                    icon:rowIcon(13564, "ImagesIcon"), disabled:perfState.cacheBusy, onPress:perfRunClearCache}) : null,
                Row ? el(Row, {key:"restart", label:tr("Restart Discord cleanly"), subLabel:tr("Cold-reloads Hermes and Android views to reclaim fragmented memory."),
                    icon:rowIcon(13157, "ArrowsUpDownIcon"), onPress:reopenDiscord}) : null),
            footnote("note", "Debug logging is off by default for maximum speed. All memory numbers come directly from Hermes and Android Runtime.")
        ].filter(Boolean));
    }

    // 24. Pin DMs & Group DMs to Top (pinDMs): hooks PrivateChannelSortStore (#7354) + channel/profile menus.
    let privateSortStore = null;
    function pinDMsIds() {
        return settings.pinDMsList ? settings.pinDMsList.split(",").filter(Boolean) : [];
    }
    function pinDMsToggle(channelId) {
        channelId = String(channelId || "");
        if (!/^\d{15,21}$/.test(channelId)) return;
        const list = pinDMsIds();
        const idx = list.indexOf(channelId);
        if (idx >= 0) list.splice(idx, 1); else list.unshift(channelId);
        setSetting("pinDMsList", list.join(","));
        haptic("IMPACT_LIGHT");
        reviewToast(reviewUI(), idx >= 0 ? "Unpinned DM" : "Pinned DM to top", bcIcon(10899, "PinIcon"));
    }
    function pinDMsChanged() {
        try {
            const st = privateSortStore || inspectedExport(5429, "default");
            if (st && typeof st.emitChange === "function") st.emitChange();
        } catch (e) { dlog("W", "pinDMs", e); }
    }
    function pinDMsReorderIds(orig, self, args) {
        const ids = orig.apply(self, args);
        if (!enabled("pinDMs") || !Array.isArray(ids) || !ids.length) return ids;
        const pinned = pinDMsIds();
        if (!pinned.length) return ids;
        patchHit("pinDMs");
        const set = new Set(pinned);
        const top = [], rest = [];
        for (let i = 0; i < pinned.length; i++) if (ids.indexOf(pinned[i]) >= 0) top.push(pinned[i]);
        for (let i = 0; i < ids.length; i++) if (!set.has(ids[i])) rest.push(ids[i]);
        return top.length ? top.concat(rest) : ids;
    }
    function pinDMsReorderSorted(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("pinDMs") || !Array.isArray(res) || res.length < 2) return res;
        const pinned = pinDMsIds();
        if (!pinned.length) return res;
        patchHit("pinDMs");
        const set = new Set(pinned);
        const favs = Array.isArray(res[0]) ? res[0] : [];
        const rest = Array.isArray(res[1]) ? res[1] : [];
        const all = favs.concat(rest);
        const byId = new Map();
        for (let i = 0; i < all.length; i++) {
            const item = all[i];
            const id = item && (typeof item === "string" ? item : item.channelId || item.id);
            if (id) byId.set(String(id), item);
        }
        const top = [];
        for (let i = 0; i < pinned.length; i++) if (byId.has(pinned[i])) top.push(byId.get(pinned[i]));
        if (!top.length) return res;
        const keep = arr => arr.filter(item => {
            const id = item && (typeof item === "string" ? item : item.channelId || item.id);
            return !id || !set.has(String(id));
        });
        return [top.concat(keep(favs)), keep(rest)];
    }
    const pinDMsChannelSheet = sheetInnerHook(function (tree, props) {
        const ch = props && (props.channel || (props.channelId && receivedChannel(props.channelId)));
        if (!enabled("pinDMs") || !React || !tree || !ch || (ch.type !== 1 && ch.type !== 3)) return tree;
        const pinned = pinDMsIds().indexOf(String(ch.id)) >= 0;
        return sheetAddRow(tree, props, "bettercord-pin-dm", tr(pinned ? "Unpin DM from top" : "Pin DM to top"), bcIcon(10899, "PinIcon"),
            () => pinDMsToggle(ch.id), "ChannelLongPress-" + ch.id);
    });
    function PinDMsSettings() {
        useSettings("pinDMs");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("pinDMs"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const pinned = pinDMsIds();
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(10899, "PinIcon"), "pinDMs"),
            el(Group, {key:"list", title:tr("Pinned DMs ({n})", {n:pinned.length})},
                pinned.length && Row ? pinned.map(chId => {
                    const place = bulkDeletePlace(chId);
                    return el(Row, {key:chId, label:place.name, subLabel:tr("Tap to unpin"), icon:rowIcon(10899, "PinIcon"), onPress:() => pinDMsToggle(chId)});
                }) : statusCard("empty", "Hold any DM or Group DM in your messages list and tap Pin DM to top.", {IconComponent:bcIcon(10899, "PinIcon")})),
            footnote("note", "Pinned chats always stay at the top of your Direct Messages list on this phone.")
        ].filter(Boolean));
    }

    // 25. Account & Server Creation Dates (creationDate): exact 64-bit Discord Snowflake math (zero API calls).
    function snowflakeToDate(id) {
        if (!id || !/^\d{15,21}$/.test(String(id))) return null;
        try {
            const ms = typeof BigInt === "function" ? Number((BigInt(String(id)) >> 22n) + 1420070400000n) : Math.floor(Number(id) / 4194304) + 1420070400000;
            const d = new Date(ms);
            return isNaN(d.getTime()) ? null : d;
        } catch (_) { return null; }
    }
    function formatCreationAge(id) {
        const d = snowflakeToDate(id);
        if (!d) return "";
        if (settings.creationDateRelative === false) return d.toLocaleDateString();
        const days = Math.max(0, Math.floor((Date.now() - d.getTime()) / 86400000));
        const age = days >= 365 ? (days / 365.25).toFixed(1) + " yr" : days >= 30 ? Math.floor(days / 30) + " mo" : days + " d";
        return d.toLocaleDateString() + " (" + age + ")";
    }
    function formatFriendSince(userId) {
        if (!settings.creationDateFriendSince || !userId) return "";
        try {
            const rs = inspectedExport(5186, "default");
            const raw = rs && typeof rs.getSince === "function" ? rs.getSince(String(userId)) : null;
            if (!raw) return "";
            const d = new Date(raw);
            if (isNaN(d.getTime())) return "";
            if (settings.creationDateRelative === false) return d.toLocaleDateString();
            const days = Math.max(0, Math.floor((Date.now() - d.getTime()) / 86400000));
            const age = days >= 365 ? (days / 365.25).toFixed(1) + " yr" : days >= 30 ? Math.floor(days / 30) + " mo" : days + " d";
            return d.toLocaleDateString() + " (" + age + ")";
        } catch (_) { return ""; }
    }
    function creationDateProfileRow(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0];
        if (!enabled("creationDate") || !React || !RN || !props) return tree;
        const userId = props.userId || (props.user && props.user.id);
        const label = formatCreationAge(userId);
        const since = formatFriendSince(userId);
        if (!label && !since) return tree;
        patchHit("creationDate");
        const Text = inspectedExport(5762, "Text");
        const line = (k, msg) => el(RN.View, {key:k, style:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:16, paddingVertical:4}},
            el(bcIcon(5980, "ClockIcon"), {size:"xs"}),
            Text ? el(Text, {variant:"text-xs/medium", color:"text-muted"}, msg) :
                el(RN.Text, {style:{color:"#949ba4", fontSize:12}}, msg));
        const rows = [];
        if (label) rows.push(line("bc-created", tr("Account created: {date}", {date:label})));
        if (since) rows.push(line("bc-friend-since", tr("Friends since: {date}", {date:since})));
        return tree ? el(React.Fragment, null, tree, rows) : el(React.Fragment, null, rows);
    }
    function CreationDateSettings() {
        useSettings("creationDate");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("creationDate"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5980, "ClockIcon"), "creationDate"),
            el(Group, {key:"opts", title:tr("Profile & server display")},
                switchRow(Switch, "creationDateFriendSince", "Show Friends Since date", "Displays how long you have been friends on user profiles.", rowIcon(5956, "FriendsIcon")),
                switchRow(Switch, "creationDateRelative", "Show relative age (yr / mo / d)", "Appends elapsed years, months, or days beside calendar dates.", rowIcon(5980, "ClockIcon"))),
            resetFeatureRow(ui, {creationDateFriendSince:true, creationDateRelative:true}),
            footnote("note", "Account and server dates are decoded offline from Discord Snowflakes; Friends Since reads RelationshipStore (#4945).")
        ].filter(Boolean));
    }
    function creationDateServerMenu(orig, self, args) {
        const items = orig.apply(self, args);
        if (!enabled("creationDate") || !Array.isArray(items)) return items;
        const guild = resolveGuildArg(args[0]);
        const label = guild && formatCreationAge(guild.id);
        if (!label) return items;
        return items.concat([{
            label:tr("Created: {date}", {date:label}),
            IconComponent:bcIcon(5980, "ClockIcon"),
            action:() => {
                patchHit("creationDate");
                const ui = reviewUI(), clip = ui.clipboard || RN.Clipboard;
                try { if (clip && clip.setString) clip.setString(label); } catch (_) { void _; }
                reviewToast(ui, "Server creation date copied", bcIcon(7683, "CircleCheckIcon"));
            }
        }]);
    }

    // 26. Copy Bot & Webhook Embeds (copyEmbeds): hold any message with embeds to copy clean Markdown.
    function formatMessageEmbeds(embeds) {
        const blocks = [];
        for (let i = 0; i < embeds.length; i++) {
            const e = embeds[i];
            if (!e) continue;
            const lines = [];
            if (e.author && e.author.name) lines.push(e.author.name);
            if (e.title) lines.push("**" + e.title + "**" + (e.url ? " (" + e.url + ")" : ""));
            if (e.description) lines.push(e.description);
            if (Array.isArray(e.fields)) e.fields.forEach(f => { if (f && (f.name || f.value)) lines.push((f.name ? "**" + f.name + ":** " : "") + (f.value || "")); });
            if (e.image && e.image.url) lines.push(e.image.url);
            if (e.footer && e.footer.text) lines.push("_" + e.footer.text + "_");
            if (lines.length) blocks.push(lines.join("\n"));
        }
        return blocks.join("\n\n---\n\n");
    }
    function copyEmbedsSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("copyEmbeds") || !React || !tree || !message || !Array.isArray(message.embeds) || !message.embeds.length) return tree;
        const formatted = formatMessageEmbeds(message.embeds);
        if (!formatted) return tree;
        return sheetAddRow(tree, props, "bettercord-copy-embed", tr("Copy embed text"), bcIcon(15185, "EmbedIcon"), () => {
            patchHit("copyEmbeds");
            const ui = reviewUI(), clip = ui.clipboard || RN.Clipboard;
            try { if (clip && clip.setString) clip.setString(formatted); } catch (_) { void _; }
            haptic("IMPACT_LIGHT");
            reviewToast(ui, "Embed text copied", bcIcon(7683, "CircleCheckIcon"));
        });
    }

    // 27. Reveal Masked & Disguised Links (revealMaskedLinks): inserts real destination domain inline after disguised AST links (plus punycode warning).
    const MASKED_LINK_RE = /\[([^\]]+)\]\((https?:\/\/[^)\s]+)\)/g;
    function maskedLinkText(nodes) {
        if (typeof nodes === "string") return nodes;
        if (!Array.isArray(nodes)) return "";
        let out = "";
        for (let i = 0; i < nodes.length; i++) {
            const n = nodes[i];
            if (typeof n === "string") out += n;
            else if (n && typeof n.content === "string") out += n.content;
            else if (n && Array.isArray(n.content)) out += maskedLinkText(n.content);
        }
        return out;
    }
    function maskedLinkHost(target) {
        if (typeof target !== "string") return "";
        const hostMatch = /^https?:\/\/([^\/?#]+)/i.exec(target.trim());
        return hostMatch ? hostMatch[1].replace(/^www\./i, "") : "";
    }
    const DISCORD_MEDIA_CDN_RE = /^https?:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net)\/(?:emojis|stickers)\//i;
    function isDiscordMediaCdnUrl(target) {
        return typeof target === "string" && DISCORD_MEDIA_CDN_RE.test(target.trim());
    }
    function revealMaskedLinksWalk(nodes, state) {
        if (!Array.isArray(nodes) || !nodes.length) return nodes;
        let changed = false;
        const out = [];
        for (let i = 0; i < nodes.length; i++) {
            const node = nodes[i];
            if (!node || typeof node !== "object") { out.push(node); continue; }
            if (node.type === "link" && typeof node.target === "string") {
                out.push(node);
                if (isDiscordMediaCdnUrl(node.target)) continue;
                const host = maskedLinkHost(node.target);
                const label = maskedLinkText(node.content).trim();
                const isPuny = /(?:^|\.)xn--/i.test(host);
                if (host && (isPuny || (label && label.toLowerCase().indexOf(host.toLowerCase()) < 0))) {
                    state.hits++;
                    changed = true;
                    out.push({type:"text", content:" (\u2197 " + host + (isPuny ? " \u26a0" : "") + ")"});
                }
                continue;
            }
            if (Array.isArray(node.content)) {
                const sub = revealMaskedLinksWalk(node.content, state);
                if (sub !== node.content) {
                    changed = true;
                    out.push(cloneRecord(node, {content:sub}));
                } else {
                    out.push(node);
                }
                continue;
            }
            out.push(node);
        }
        return changed ? out : nodes;
    }
    function revealMaskedLinksRow(message, source) {
        if (!message || !Array.isArray(message.content)) return message;
        const state = {hits:0};
        const walked = revealMaskedLinksWalk(message.content, state);
        if (state.hits > 0 && walked !== message.content) {
            patchHit("revealMaskedLinks");
            return cloneRecord(message, {content:walked});
        }
        const raw = source && typeof source.content === "string" ? source.content : "";
        if (raw.indexOf("](") < 0) return message;
        const hints = [];
        let m;
        MASKED_LINK_RE.lastIndex = 0;
        while ((m = MASKED_LINK_RE.exec(raw)) !== null && hints.length < 3) {
            if (isDiscordMediaCdnUrl(m[2])) continue;
            const label = m[1].trim(), host = maskedLinkHost(m[2]);
            const isPuny = /(?:^|\.)xn--/i.test(host);
            if (host && (isPuny || label.toLowerCase().indexOf(host.toLowerCase()) < 0)) hints.push(host + (isPuny ? " \u26a0" : ""));
        }
        if (!hints.length) return message;
        patchHit("revealMaskedLinks");
        const suffix = " (\u2197 " + hints.join(", ") + ")";
        const content = message.content.concat([{type:"text", content:suffix}]);
        return cloneRecord(message, {content});
    }

    // 28. Confirm Before Reacting (confirmReactions): guards ReactionActionCreators.addReaction (#8318).
    function confirmReactionsHook(orig, self, args) {
        if (!enabled("confirmReactions")) return orig.apply(self, args);
        const channelId = args[0], messageId = args[1];
        let ask = settings.confirmReactionsMode === "all";
        if (!ask && messageId) {
            const d = snowflakeToDate(messageId);
            if (d && (Date.now() - d.getTime()) > 6 * 3600000) ask = true;
        }
        if (!ask) return orig.apply(self, args);
        patchHit("confirmReactions");
        const saved = Array.from(args);
        confirmAction("Add reaction?", "Confirm before reacting to this message.", "React", () => {
            try { orig.apply(self, saved); } catch (e) { dlog("W", "confirmReactions", e); }
        });
        return Promise.resolve();
    }
    function ConfirmReactionsSettings() {
        useSettings("confirmReactions");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("confirmReactions");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9528, "ReactionIcon"), "confirmReactions"),
            radioGroup(ui, "mode", "Ask before reacting", "confirmReactionsMode", on, [
                ["old", "Older messages (6+ hours)", "Protects against accidental reactions while scrolling through chat history."],
                ["all", "Every reaction", "Always asks for confirmation before adding any reaction."]
            ]),
            footnote("note", "Helps avoid awkward accidental reactions on old messages while scrolling.")
        ].filter(Boolean));
    }

    // 29. Local Keyword Highlights & Alerts (keywordAlerts): highlights matching chat rows + optional toast alert.
    let keywordCache = {raw:"", list:[]};
    function keywordAlertsList() {
        const raw = settings.keywordAlertsWords || "";
        if (keywordCache.raw !== raw) {
            keywordCache = {raw, list:raw.split(/[,\n]+/).map(w => w.trim().toLowerCase()).filter(w => w.length >= 2).slice(0, 40)};
        }
        return keywordCache.list;
    }
    function keywordAlertsMatch(msg) {
        const words = keywordAlertsList();
        if (!words.length || !msg || typeof msg.content !== "string" || !msg.content) return "";
        const lower = msg.content.toLowerCase();
        for (let i = 0; i < words.length; i++) if (lower.indexOf(words[i]) >= 0) return words[i];
        return "";
    }
    let keywordAlertsSub = false;
    function keywordAlertsInit(flux) {
        if (keywordAlertsSub || !flux || typeof flux.subscribe !== "function") return;
        keywordAlertsSub = true;
        try {
            flux.subscribe("MESSAGE_CREATE", event => {
                if (!enabled("keywordAlerts") || !settings.keywordAlertsToast || !event || !event.message) return;
                const me = currentUser();
                if (me && event.message.author && String(event.message.author.id) === String(me.id)) return;
                const hit = keywordAlertsMatch(event.message);
                if (!hit) return;
                patchHit("keywordAlerts");
                const who = event.message.author && (event.message.author.global_name || event.message.author.username) || tr("Someone");
                reviewToast(reviewUI(), tr("Keyword \"{word}\" by {who}", {word:hit, who}), bcIcon(9269, "BellIcon"));
            });
        } catch (e) { dlog("W", "keywordAlerts", e); }
    }
    function KeywordAlertsSettings() {
        useSettings("keywordAlerts");
        useLanguage();
        const [draft, setDraft] = React.useState(settings.keywordAlertsWords || "");
        React.useEffect(() => { setDraft(settings.keywordAlertsWords || ""); }, [settings.keywordAlertsWords]);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("keywordAlerts"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const TextInput = RN.TextInput;
        const saveWords = () => {
            setSetting("keywordAlertsWords", draft);
            haptic("IMPACT_LIGHT");
            reviewToast(reviewUI(), "Keywords saved", bcIcon(7683, "CircleCheckIcon"));
        };
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9269, "BellIcon"), "keywordAlerts"),
            el(Group, {key:"words", title:tr("Watched keywords (comma-separated)")},
                TextInput ? el(RN.View, {style:{paddingHorizontal:14, paddingVertical:10, gap:10}},
                    el(TextInput, {value:draft, onChangeText:setDraft, placeholder:tr("e.g. giveaway, urgent, drop"), placeholderTextColor:"#80848e",
                        multiline:true, style:{color:"#f2f3f5", backgroundColor:"#1e1f22", borderRadius:10, padding:10, minHeight:64, fontSize:14}}),
                    actionRow(ui, "save-kw", "Save keywords", pl(keywordAlertsList().length, "{n} keyword active", "{n} keywords active"), saveWords, !on)) : null),
            el(Group, {key:"opts", title:tr("Alerts")},
                switchRow(Switch, "keywordAlertsToast", "Show in-app alert banner", "Shows a toast banner when a watched keyword is posted in another channel.", rowIcon(9269, "BellIcon"))),
            footnote("note", "Matching messages are highlighted with a Blurple bar in chat, 100% locally on your phone.")
        ].filter(Boolean));
    }

    // 30. Clean Chat Input Buttons (cleanComposer): hides Gift (#13173), Apps (#13164/#13169), or Voice Message (#13180)
    // using real 352.17 component props & module boundaries (locale-independent, never hides the Send button!).
    function cleanComposerActionsHook(orig, self, args) {
        const props = args[0];
        if (enabled("cleanComposer") && settings.cleanComposerApps && props && typeof props === "object" && props.isAppLauncherEnabled) {
            patchHit("cleanComposer");
            const next = cloneRecord(props, {isAppLauncherEnabled:false});
            return args.length === 1 ? orig.call(self, next) : orig.apply(self, [next].concat(Array.prototype.slice.call(args, 1)));
        }
        return orig.apply(self, args);
    }
    function cleanComposerAppsButtonHook(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("cleanComposer") && settings.cleanComposerApps) {
            patchHit("cleanComposer");
            return null;
        }
        return res;
    }
    function cleanComposerGiftButtonHook(orig, self, args) {
        const res = orig.apply(self, args);
        const props = args[0];
        if (enabled("cleanComposer") && settings.cleanComposerGift && (!props || !props.canStartThreads)) {
            patchHit("cleanComposer");
            return null;
        }
        return res;
    }
    function cleanComposerSendHook(orig, self, args) {
        const props = args[0];
        if (enabled("cleanComposer") && settings.cleanComposerVoice && props && typeof props === "object" && props.canSendVoiceMessage) {
            patchHit("cleanComposer");
            const next = cloneRecord(props, {canSendVoiceMessage:false});
            return args.length === 1 ? orig.call(self, next) : orig.apply(self, [next].concat(Array.prototype.slice.call(args, 1)));
        }
        return orig.apply(self, args);
    }
    function CleanComposerSettings() {
        useSettings("cleanComposer");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("cleanComposer"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(11534, "KeyboardIcon"), "cleanComposer"),
            el(Group, {key:"btns", title:tr("Hide composer buttons")},
                switchRow(Switch, "cleanComposerGift", "Hide Gift Nitro button", "Removes the Nitro gift box icon next to the message bar.", rowIcon(8765, "NitroWheelIcon")),
                switchRow(Switch, "cleanComposerApps", "Hide Apps / Commands button", "Removes the application launcher icon from the message bar.", rowIcon(6831, "AppsIcon")),
                switchRow(Switch, "cleanComposerVoice", "Hide Voice Message button", "Hides the microphone button when the message bar is empty.", rowIcon(12665, "MicrophoneIcon"))),
            footnote("note", "Gives you more typing room in the message bar without needing manual element picking.")
        ].filter(Boolean));
    }

    // 31. Direct Friend Invite Links (friendInvites): create & revoke discord.gg friend links via REST & #18772.
    function FriendInvitesSettings() {
        useSettings("friendInvites");
        useLanguage();
        const [busy, setBusy] = React.useState(false);
        const [lastUrl, setLastUrl] = React.useState("");
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("friendInvites"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const createLink = () => {
            if (busy || !on) return;
            setBusy(true);
            patchHit("friendInvites");
            httpCall("post", {url:"/users/@me/invites", body:{}}).then(res => {
                setBusy(false);
                const code = res && (res.code || (res.body && res.body.code));
                if (!code) throw new Error("No invite code returned");
                const url = "https://discord.gg/" + code;
                setLastUrl(url);
                const clip = ui.clipboard || RN.Clipboard;
                try { if (clip && clip.setString) clip.setString(url); } catch (e) { dlog("W", "saveMedia", "clipboard: " + dlogText(e)); }
                haptic("IMPACT_LIGHT");
                reviewToast(ui, "Friend invite link copied", bcIcon(7683, "CircleCheckIcon"));
            }, () => {
                setBusy(false);
                reviewToast(ui, "Couldn't create friend invite", bcIcon(8104, "WarningIcon"));
            });
        };
        const revokeAll = () => {
            if (busy || !on) return;
            confirmAction("Revoke all friend links?", "Existing friend invite links you created will stop working.", "Revoke all", () => {
                setBusy(true);
                patchHit("friendInvites");
                const fn = inspectedExport(20326, "revokeAllFriendInvites");
                const req = typeof fn === "function" ? Promise.resolve(fn()) : httpCall("del", {url:"/users/@me/invites"});
                req.then(() => { setBusy(false); setLastUrl(""); reviewToast(ui, "All friend invites revoked", bcIcon(7683, "CircleCheckIcon")); },
                    () => { setBusy(false); reviewToast(ui, "Couldn't revoke invites", bcIcon(8104, "WarningIcon")); });
            });
        };
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5961, "UserPlusIcon"), "friendInvites"),
            lastUrl ? statusCard("last", lastUrl, {title:tr("Latest friend invite (copied)"), IconComponent:bcIcon(5967, "LinkIcon"), accent:true}) : null,
            el(Group, {key:"actions", title:tr("Friend invite links")},
                Row ? el(Row, {key:"create", label:busy ? tr("Creating\u2026") : tr("Create & copy friend invite link"), subLabel:tr("Anyone with the link can add you as a friend without mutual servers."),
                    icon:rowIcon(5961, "UserPlusIcon"), disabled:!on || busy, onPress:createLink}) : null,
                Row ? el(Row, {key:"revoke", label:tr("Revoke all active friend links"), subLabel:tr("Invalidates every friend invite link you've created."),
                    icon:rowIcon(5978, "TrashIcon"), disabled:!on || busy, onPress:revokeAll}) : null),
            footnote("note", "Uses Discord's native Friend Invite endpoints directly from your account.")
        ].filter(Boolean));
    }

    // 32. Quote & Forward Anywhere (quoteForward): forward any message + media links to any recent DM/channel.
    const QUOTE_FORWARD_SHEET = "BettercordQuoteForward";
    function quoteForwardSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("quoteForward") || !React || !tree || !message || !message.id) return tree;
        return sheetAddRow(tree, props, "bettercord-quote-fwd", tr("Quote & forward anywhere"), bcIcon(5969, "SendMessageIcon"), () => {
            patchHit("quoteForward");
            const ui = reviewUI();
            if (typeof ui.showSheet === "function") try {
                ui.showSheet({key:QUOTE_FORWARD_SHEET, content:el(QuoteForwardSheet, {message, channel:props.channel}), stackingBehavior:"stack"});
            } catch (e) { dlog("W", "quoteForward", e); }
        });
    }
    function QuoteForwardSheet(props) {
        useLanguage();
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const [query, setQuery] = React.useState("");
        const close = () => hideReviewSheet(ui, QUOTE_FORWARD_SHEET);
        const msg = props.message || {};
        const author = msg.author && (msg.author.globalName || msg.author.username) || tr("Unknown");
        const parts = [];
        if (msg.content) parts.push("> " + String(msg.content).replace(/\n/g, "\n> "));
        if (Array.isArray(msg.attachments)) msg.attachments.forEach(a => { if (a && a.url) parts.push(a.url); });
        if (Array.isArray(msg.embeds)) msg.embeds.forEach(e => { if (e && e.url) parts.push(e.url); });
        const payloadText = "**" + author + ":**\n" + parts.join("\n");
        const copyQuote = () => {
            const clip = ui.clipboard || RN.Clipboard;
            try { if (clip && clip.setString) clip.setString(payloadText); } catch (_) { void _; }
            haptic("IMPACT_LIGHT");
            reviewToast(ui, "Quote copied", bcIcon(7683, "CircleCheckIcon"));
            close();
        };
        const sendTo = chId => () => {
            close();
            const actions = msgActions || inspectedExport(6063, "default");
            if (!actions || typeof actions.sendMessage !== "function") return;
            Promise.resolve(actions.sendMessage(chId, {content:payloadText, tts:false, invalidEmojis:[], validNonShortcutEmojis:[]})).then(
                () => { haptic("IMPACT_LIGHT"); reviewToast(ui, "Message forwarded", bcIcon(7683, "CircleCheckIcon")); },
                () => reviewToast(ui, "Couldn't send to that chat", bcIcon(8104, "WarningIcon"))
            );
        };
        const q = query.trim().toLowerCase();
        const seen = new Set();
        const makeRows = ids => ids.map(id => {
            if (!id || seen.has(id)) return null;
            seen.add(id);
            const place = bulkDeletePlace(id);
            if (q && !(place.name || "").toLowerCase().includes(q) && !String(id).includes(q)) return null;
            return Row ? el(Row, {key:"qf:" + id, label:place.name || id, subLabel:place.where || tr("Tap to send quote"), icon:rowIcon(5969, "SendMessageIcon"), onPress:sendTo(id)}) : null;
        }).filter(Boolean);
        const favIds = favoriteChannelsParse();
        const recIds = (recentChannelsState && Array.isArray(recentChannelsState.list) ? recentChannelsState.list : []).map(r => r && r.id).filter(Boolean);
        const sortStore = privateSortStore || inspectedExport(5429, "default");
        const dmIds = sortStore && typeof sortStore.getPrivateChannelIds === "function" ? sortStore.getPrivateChannelIds().slice(0, 40) : [];
        const favRows = makeRows(favIds);
        const recRows = makeRows(recIds);
        const dmRows = makeRows(dmIds);
        const searchField = ui.TextInput
            ? el(ui.TextInput, {value:query, onChange:v => setQuery(String(v || "")), placeholder:tr("Search channels or DMs"), autoCorrect:false, autoCapitalize:"none"})
            : el(RN.TextInput, {value:query, onChangeText:setQuery, placeholder:tr("Search channels or DMs"), autoCorrect:false, autoCapitalize:"none", style:{fontSize:15, padding:10, color:"#f2f3f5"}});
        const header = ui.Header ? el(ui.Header, {title:tr("Forward to chat"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        return serverEditScroll(ui, header, el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:14}},
            el(Group, {key:"search"},
                Row ? el(Row, {key:"copy", label:tr("Copy formatted quote"), subLabel:tr("Copies quote text & media links to clipboard"), icon:rowIcon(5971, "CopyIcon"), onPress:copyQuote}) : null,
                el(RN.View, {key:"inp", style:{paddingHorizontal:12, paddingVertical:8}}, searchField)),
            favRows.length ? el(Group, {key:"favs", title:tr("Favorite Channels")}, favRows) : null,
            recRows.length ? el(Group, {key:"recent", title:tr("Recent Channels & DMs")}, recRows) : null,
            el(Group, {key:"dms", title:tr("Recent DMs & Group Chats")}, dmRows.length ? dmRows : statusCard("empty", q ? "No matching chats found." : "No recent DMs loaded yet.", {IconComponent:bcIcon(6796, "ChatIcon")}))));
    }

    // 33. Copy Profile Info & Connections (copyProfileDetails): 1-tap sheet copying username, bio, server bio, pronouns, banner, status, ID, created date & linked accounts.
    function copyProfileDetailsMenu(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0];
        if (!enabled("copyProfileDetails") || !React || !tree || !props) return tree;
        const userId = props.userId || (props.user && props.user.id);
        const user = props.user || (userId && userStore && typeof userStore.getUser === "function" ? userStore.getUser(userId) : null);
        if (!user || !user.id) return tree;
        const upStore = inspectedExport(7852, "default");
        const baseProfile = (upStore && typeof upStore.getUserProfile === "function" ? upStore.getUserProfile(user.id) : null) || props.displayProfile || props.userProfile || null;
        const guildProfile = props.guildId && upStore && typeof upStore.getGuildMemberProfile === "function" ? upStore.getGuildMemberProfile(user.id, props.guildId) : null;
        return profileMenuAddItem(tree, "bcCopyProfile", tr("Copy profile details"), () => {
            patchHit("copyProfileDetails");
            const ui = reviewUI(), clip = ui.clipboard || RN.Clipboard;
            const copy = (val, msg) => () => {
                try { if (clip && clip.setString) clip.setString(String(val)); } catch (_) { void _; }
                haptic("IMPACT_LIGHT");
                reviewToast(ui, msg, bcIcon(7683, "CircleCheckIcon"));
            };
            const opts = [];
            if (user.username) opts.push({label:tr("Copy username (@{u})", {u:user.username}), IconComponent:bcIcon(6815, "AtIcon"), onPress:copy(user.username, "Username copied")});
            if (user.globalName) opts.push({label:tr("Copy display name"), IconComponent:bcIcon(12436, "UserIcon"), onPress:copy(user.globalName, "Display name copied")});
            const guildBio = guildProfile && typeof guildProfile.bio === "string" ? guildProfile.bio.trim() : "";
            const bio = baseProfile && typeof baseProfile.bio === "string" ? baseProfile.bio.trim() : "";
            if (guildBio && guildBio !== bio) opts.push({label:tr("Copy server bio"), IconComponent:bcIcon(10984, "FileIcon"), onPress:copy(guildBio, "Server bio copied")});
            if (bio) opts.push({label:tr("Copy bio"), IconComponent:bcIcon(10984, "FileIcon"), onPress:copy(bio, "Bio copied")});
            const pronouns = (guildProfile && typeof guildProfile.pronouns === "string" && guildProfile.pronouns.trim()) ||
                (baseProfile && typeof baseProfile.pronouns === "string" && baseProfile.pronouns.trim()) || "";
            if (pronouns) opts.push({label:tr("Copy pronouns ({p})", {p:pronouns}), IconComponent:bcIcon(12436, "UserIcon"), onPress:copy(pronouns, "Pronouns copied")});
            const bannerHash = (guildProfile && guildProfile.banner) || (baseProfile && baseProfile.banner) || user.banner;
            if (bannerHash) {
                const ext = String(bannerHash).startsWith("a_") ? "gif" : "png";
                const bannerUrl = "https://cdn.discordapp.com/banners/" + user.id + "/" + bannerHash + "." + ext + "?size=4096";
                opts.push({label:tr("Copy banner link"), IconComponent:bcIcon(13564, "ImagesIcon"), onPress:copy(bannerUrl, "Banner link copied")});
            }
            try {
                const pStore = presenceStore || inspectedExport(5623, "default");
                const acts = pStore && typeof pStore.getActivities === "function" ? pStore.getActivities(user.id) : null;
                const custom = Array.isArray(acts) ? acts.find(a => a && a.type === 4 && (a.state || (a.emoji && a.emoji.name))) : null;
                if (custom) {
                    const statusText = ((custom.emoji && custom.emoji.name ? custom.emoji.name + " " : "") + (custom.state || "")).trim();
                    if (statusText) opts.push({label:tr("Copy custom status"), IconComponent:bcIcon(6796, "ChatIcon"), onPress:copy(statusText, "Custom status copied")});
                }
            } catch (_) { void _; }
            try {
                let conns = (baseProfile && Array.isArray(baseProfile.connectedAccounts) && baseProfile.connectedAccounts.length ? baseProfile.connectedAccounts : null) ||
                    (props.displayProfile && Array.isArray(props.displayProfile.connectedAccounts) ? props.displayProfile.connectedAccounts : null);
                if (!conns && currentUser() && String(currentUser().id) === String(user.id)) {
                    const cStore = inspectedExport(7476, "default");
                    if (cStore && typeof cStore.getAccounts === "function") conns = cStore.getAccounts();
                }
                if (Array.isArray(conns) && conns.length) {
                    const summary = conns.map(c => (c.type || "account") + ": " + (c.name || c.id || "")).join("\n");
                    opts.push({label:tr("Copy linked accounts ({n})", {n:conns.length}), IconComponent:bcIcon(5967, "LinkIcon"), onPress:copy(summary, "Linked accounts copied")});
                }
            } catch (_) { void _; }
            opts.push({label:tr("Copy user ID ({id})", {id:user.id}), IconComponent:bcIcon(11485, "IdIcon"), onPress:copy(user.id, "User ID copied")});
            const created = formatCreationAge(user.id);
            if (created) opts.push({label:tr("Copy creation date ({d})", {d:created}), IconComponent:bcIcon(5980, "ClockIcon"), onPress:copy(created, "Creation date copied")});
            openSimpleSheet("BettercordCopyProfile", user.globalName || user.username || tr("Profile details"), opts);
        });
    }

    // 34. Unfriend & Request Guard (friendConfirm): wraps UserProfileAlertUtils (#13577).
    function friendConfirmHook(orig, self, args) {
        if (!enabled("friendConfirm")) return orig.apply(self, args);
        patchHit("friendConfirm");
        const opts = args[0];
        if (settings.friendConfirmMode === "skip") {
            if (opts && typeof opts.onConfirm === "function") { opts.onConfirm(); return; }
            if (typeof args[1] === "function") { args[1](); return; }
        }
        return orig.apply(self, args);
    }
    function FriendConfirmSettings() {
        useSettings("friendConfirm");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("friendConfirm");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(10895, "ShieldIcon"), "friendConfirm"),
            radioGroup(ui, "mode", "Unfriend & cancel request prompts", "friendConfirmMode", on, [
                ["ask", "Keep safety prompt", "Always asks before removing a friend or cancelling a friend request."],
                ["skip", "Skip confirmation", "Removes friends and cancels pending requests in one tap."]
            ]),
            footnote("note", "Controls Discord's confirmation dialogs when managing your friends list.")
        ].filter(Boolean));
    }

    // 35. Show Me Your Name (showMeYourName): appends (@username) next to display/nick names in RowGenerator (#8165).
    function showMeYourNameRow(message, raw) {
        if (!message || typeof message.username !== "string") return message;
        const author = raw && raw.author;
        const handle = author && author.username ? String(author.username) : "";
        if (!handle) return message;
        const shown = message.username.trim();
        if (!shown || shown.indexOf("(@" + handle + ")") >= 0) return message;
        if (!settings.showMeYourNameSame && shown.toLowerCase() === handle.toLowerCase()) return message;
        patchHit("showMeYourName");
        return cloneRecord(message, {username:shown + " (@" + handle + ")"});
    }
    function ShowMeYourNameSettings() {
        useSettings("showMeYourName");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("showMeYourName"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(6815, "AtIcon"), "showMeYourName"),
            el(Group, {key:"opts", title:tr("Display")},
                switchRow(Switch, "showMeYourNameSame", "Show even when identical", "Shows (@username) even when someone has no display name or nickname.", rowIcon(6815, "AtIcon"))),
            footnote("note", "Shows real usernames next to server nicknames and display names in chat messages.")
        ].filter(Boolean));
    }

    // 37. Permissions Viewer (permissionsViewer): resolves exact BigInt permissions via #4940 (computePermissions) & #1098 (Permissions).
    const PERMS_VIEWER_SHEET = "BettercordPermissionsViewer";
    function permFlagEntries(bits) {
        const P = inspectedExport(1082, "Permissions");
        if (!P || typeof P !== "object") return {granted:[], denied:[]};
        let mask;
        try { mask = typeof bits === "bigint" ? bits : BigInt(bits || 0); } catch (_) { mask = 0n; }
        const granted = [], denied = [];
        const keys = Object.keys(P).sort();
        for (let i = 0; i < keys.length; i++) {
            const k = keys[i], v = P[k];
            if (typeof v !== "bigint" && typeof v !== "number") continue;
            let bit;
            try { bit = typeof v === "bigint" ? v : BigInt(v); } catch (_) { continue; }
            if (bit <= 0n) continue;
            const pretty = k.toLowerCase().replace(/_/g, " ").replace(/\b\w/g, c => c.toUpperCase());
            if ((mask & bit) === bit) granted.push(pretty);
            else denied.push(pretty);
        }
        return {granted, denied};
    }
    function computeResolvedPerms(opts) {
        const calc = inspectedExport(5181, "computePermissions");
        const pStore = inspectedExport(5176, "default") || inspectedExport(5176);
        const gStore = inspectedExport(5115, "default");
        const guild = opts.guild || (opts.guildId && gStore && typeof gStore.getGuild === "function" ? gStore.getGuild(opts.guildId) : null);
        const channel = opts.channel || (opts.channelId && receivedChannel(opts.channelId));
        const user = opts.user || currentUser();
        try {
            if (typeof calc === "function" && (guild || channel)) {
                return calc({user, context:channel || guild, excludeGuildPermissions:false});
            }
            if (pStore && typeof pStore.getChannelPermissions === "function" && channel) return pStore.getChannelPermissions(channel);
            if (pStore && typeof pStore.getGuildPermissions === "function" && guild) return pStore.getGuildPermissions(guild);
        } catch (e) { dlog("W", "permissionsViewer", e); }
        return 0n;
    }
    function openPermissionsViewer(title, opts) {
        const ui = reviewUI();
        if (!enabled("permissionsViewer") || typeof ui.showSheet !== "function") return;
        patchHit("permissionsViewer");
        const bits = computeResolvedPerms(opts || {});
        const data = permFlagEntries(bits);
        try {
            ui.showSheet({key:PERMS_VIEWER_SHEET, content:el(PermissionsViewerSheet, {title, bits:String(bits), granted:data.granted, denied:data.denied}), stackingBehavior:"stack"});
        } catch (e) { dlog("W", "permissionsViewer", e); }
    }
    function PermissionsViewerSheet(props) {
        useLanguage();
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const close = () => hideReviewSheet(ui, PERMS_VIEWER_SHEET);
        const copySummary = () => {
            const clip = ui.clipboard || RN.Clipboard;
            const summary = (props.title || "Permissions") + " (bitmask " + props.bits + ")\nGranted (" + props.granted.length + "): " + props.granted.join(", ");
            try { if (clip && clip.setString) clip.setString(summary); } catch (_) { void _; }
            haptic("IMPACT_LIGHT");
            reviewToast(ui, "Permissions copied", bcIcon(7683, "CircleCheckIcon"));
        };
        const header = ui.Header ? el(ui.Header, {title:props.title || tr("Permissions"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        const content = el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:14}},
            el(Group, {key:"sum", title:tr("Summary")},
                Row ? el(Row, {key:"copy", label:tr("Copy granted permissions"), subLabel:tr("{g} granted \u00b7 {d} denied \u00b7 mask {m}", {g:props.granted.length, d:props.denied.length, m:props.bits}),
                    icon:rowIcon(5971, "CopyIcon"), onPress:copySummary}) : null),
            el(Group, {key:"yes", title:tr("Granted ({n})", {n:props.granted.length})},
                Row && props.granted.length ? props.granted.map(p => el(Row, {key:"g:" + p, label:p, icon:rowIcon(7683, "CircleCheckIcon")})) :
                    Row ? el(Row, {key:"none", label:tr("None")}) : null),
            el(Group, {key:"no", title:tr("Denied ({n})", {n:props.denied.length})},
                Row && props.denied.length ? props.denied.map(p => el(Row, {key:"d:" + p, label:p, icon:rowIcon(6980, "CircleXIcon")})) :
                    Row ? el(Row, {key:"all", label:tr("All permissions granted")}) : null));
        return serverEditScroll(ui, header, content);
    }
    function permissionsServerMenu(orig, self, args) {
        const items = orig.apply(self, args);
        if (!enabled("permissionsViewer") || !Array.isArray(items)) return items;
        const guild = resolveGuildArg(args[0]);
        if (!guild || !guild.id) return items;
        return items.concat([{
            label:tr("View permissions"),
            IconComponent:bcIcon(10895, "ShieldIcon"),
            action:() => openPermissionsViewer(guild.name || tr("Server permissions"), {guild})
        }]);
    }
    const permissionsChannelMenu = sheetInnerHook(function (tree, props) {
        const ch = props && (props.channel || (props.channelId && receivedChannel(props.channelId)));
        if (!enabled("permissionsViewer") || !React || !tree || !ch || !ch.guild_id) return tree;
        return sheetAddRow(tree, props, "bettercord-perms-ch", tr("View channel permissions"), bcIcon(10895, "ShieldIcon"),
            () => openPermissionsViewer("#" + (ch.name || "channel"), {channel:ch, guildId:ch.guild_id}), "ChannelLongPress-" + ch.id);
    });
    function permissionsProfileMenu(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], user = props && (props.user || (props.userId && userStore && userStore.getUser && userStore.getUser(props.userId)));
        if (!enabled("permissionsViewer") || !React || !tree || !user || !props.guildId) return tree;
        return profileMenuAddItem(tree, "bcPermsUser", tr("View member permissions"),
            () => openPermissionsViewer(user.globalName || user.username || tr("Member permissions"), {user, guildId:props.guildId, channelId:props.channelId}));
    }

    // 38. Reverse Image Search (reverseImageSearch): Google Lens, SauceNAO, TinEye, IQDB, Yandex from message/profile/server hold menus.
    const REVERSE_ENGINES = [
        ["lens", "Google Lens", u => "https://lens.google.com/uploadbyurl?url=" + encodeURIComponent(u)],
        ["saucenao", "SauceNAO", u => "https://saucenao.com/search.php?url=" + encodeURIComponent(u)],
        ["tineye", "TinEye", u => "https://tineye.com/search?url=" + encodeURIComponent(u)],
        ["iqdb", "IQDB", u => "https://iqdb.org/?url=" + encodeURIComponent(u)],
        ["yandex", "Yandex Images", u => "https://yandex.com/images/search?rpt=imageview&url=" + encodeURIComponent(u)]
    ];
    function reverseImageOpen(url) {
        if (!url) return;
        patchHit("reverseImageSearch");
        const pref = settings.reverseImageEngine;
        if (pref && pref !== "ask") {
            const match = REVERSE_ENGINES.find(e => e[0] === pref);
            if (match) { openLink(match[2](url)); return; }
        }
        const opened = openSimpleSheet("BettercordReverseImage", tr("Reverse image search"), REVERSE_ENGINES.map(([, label, build]) => ({
            label:tr("Search on {engine}", {engine:label}),
            IconComponent:bcIcon(7422, "MagnifyingGlassIcon"),
            onPress:() => openLink(build(url))
        })));
        if (!opened) openLink(REVERSE_ENGINES[0][2](url));
    }
    function extractMessageImageUrl(message) {
        if (!message) return "";
        if (Array.isArray(message.attachments)) {
            for (let i = 0; i < message.attachments.length; i++) {
                const a = message.attachments[i];
                const u = a && (a.url || a.proxy_url);
                if (u && (String(a.content_type || "").startsWith("image/") || /\.(png|jpe?g|webp|gif)(\?|$)/i.test(u))) return u;
            }
        }
        if (Array.isArray(message.embeds)) {
            for (let i = 0; i < message.embeds.length; i++) {
                const e = message.embeds[i];
                const u = e && ((e.image && (e.image.url || e.image.proxyURL)) || (e.thumbnail && (e.thumbnail.url || e.thumbnail.proxyURL)));
                if (u) return u;
            }
        }
        if (Array.isArray(message.stickerItems) && message.stickerItems.length && message.stickerItems[0].id) {
            return "https://media.discordapp.net/stickers/" + message.stickerItems[0].id + ".png?size=512";
        }
        return "";
    }
    function reverseImageMessageSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("reverseImageSearch") || !React || !tree || !message) return tree;
        const url = extractMessageImageUrl(message);
        if (!url) return tree;
        return sheetAddRow(tree, props, "bettercord-rev-img", tr("Reverse image search"), bcIcon(7422, "MagnifyingGlassIcon"),
            () => reverseImageOpen(url));
    }
    function reverseImageProfileSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], user = props && (props.user || (props.userId && userStore && userStore.getUser && userStore.getUser(props.userId)));
        if (!enabled("reverseImageSearch") || !React || !tree || !user) return tree;
        const url = resolveMediaUrl("avatar", user);
        if (!url) return tree;
        return profileMenuAddItem(tree, "bcRevAvatar", tr("Reverse search avatar"), () => reverseImageOpen(url));
    }
    function reverseImageServerSheet(orig, self, args) {
        const items = orig.apply(self, args);
        if (!enabled("reverseImageSearch") || !Array.isArray(items)) return items;
        const guild = resolveGuildArg(args[0]);
        if (!guild || !guild.icon) return items;
        const url = resolveMediaUrl("guildIcon", guild);
        if (!url) return items;
        return items.concat([{
            label:tr("Reverse search server icon"),
            IconComponent:bcIcon(7422, "MagnifyingGlassIcon"),
            action:() => reverseImageOpen(url)
        }]);
    }
    function ReverseImageSearchSettings() {
        useSettings("reverseImageSearch");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("reverseImageSearch");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(7422, "MagnifyingGlassIcon"), "reverseImageSearch"),
            radioGroup(ui, "eng", "Search engine", "reverseImageEngine", on, [
                ["ask", "Always ask (engine picker)", "Shows Google Lens, SauceNAO, TinEye, IQDB, and Yandex each time."],
                ["lens", "Google Lens", "Opens directly in Google Lens."],
                ["saucenao", "SauceNAO", "Best for anime, artwork, and illustrations."],
                ["tineye", "TinEye", "Finds exact matches and oldest indexed copies."],
                ["iqdb", "IQDB", "Multi-service booru reverse search."],
                ["yandex", "Yandex Images", "Strong visual similarity matching."]
            ]),
            footnote("note", "Hold any message with an image/sticker or any profile/server menu to launch reverse image search.")
        ].filter(Boolean));
    }

    // 39. Live Voice Call Timer (callTimer): tracks RTC connection start via #584 + #5746 and renders live MM:SS in #14665.
    const callTimerState = {channelId:null, startedAt:0, subscribed:false};
    function callTimerInit(d) {
        if (callTimerState.subscribed || !d || typeof d.subscribe !== "function") return;
        callTimerState.subscribed = true;
        try {
            d.subscribe("RTC_CONNECTION_STATE", ev => {
                if (!ev) return;
                if (ev.state === "RTC_CONNECTED" && ev.channelId) {
                    if (callTimerState.channelId !== ev.channelId) {
                        callTimerState.channelId = ev.channelId;
                        callTimerState.startedAt = Date.now();
                    }
                } else if (ev.state === "DISCONNECTED") {
                    callTimerState.channelId = null;
                    callTimerState.startedAt = 0;
                }
            });
        } catch (e) { dlog("W", "callTimer", e); }
    }
    function callTimerSync() {
        try {
            const rtc = inspectedExport(5449, "default");
            const chId = rtc && typeof rtc.getChannelId === "function" ? rtc.getChannelId() : null;
            if (chId) {
                if (callTimerState.channelId !== chId) {
                    callTimerState.channelId = chId;
                    callTimerState.startedAt = Date.now();
                }
            } else {
                callTimerState.channelId = null;
                callTimerState.startedAt = 0;
            }
        } catch (_) { void _; }
    }
    function formatElapsed(ms) {
        const s = Math.max(0, Math.floor(ms / 1000));
        const h = Math.floor(s / 3600), m = Math.floor((s % 3600) / 60), sec = s % 60;
        const pad = n => (n < 10 ? "0" : "") + n;
        return h > 0 ? h + ":" + pad(m) + ":" + pad(sec) : pad(m) + ":" + pad(sec);
    }
    function LiveCallTimerBadge() {
        const [now, setNow] = React.useState(Date.now());
        React.useEffect(() => {
            callTimerSync();
            const id = setInterval(() => { callTimerSync(); setNow(Date.now()); }, 1000);
            return () => clearInterval(id);
        }, []);
        if (!callTimerState.startedAt || !React || !RN) return null;
        return el(RN.Text, {style:{color:"#949ba4", fontSize:12, fontWeight:"600", fontVariant:["tabular-nums"], marginLeft:6}},
            formatElapsed(now - callTimerState.startedAt));
    }
    function callTimerOngoingHook(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("callTimer")) return res;
        callTimerSync();
        if (res != null) { patchHit("callTimer"); return res; }
        if (callTimerState.startedAt && React && RN) { patchHit("callTimer"); return el(LiveCallTimerBadge, {}); }
        return res;
    }

    // 40. Server Member & Online Count (memberCount): reads live GuildMemberCountStore (#5226) in server menu (#17772).
    function memberCountServerMenu(orig, self, args) {
        const items = orig.apply(self, args);
        if (!enabled("memberCount") || !Array.isArray(items)) return items;
        const guild = resolveGuildArg(args[0]);
        if (!guild || !guild.id) return items;
        const store = inspectedExport(5622, "default");
        if (!store) return items;
        let total = 0, online = 0;
        try {
            if (typeof store.getMemberCount === "function") total = Number(store.getMemberCount(guild.id) || 0);
            if (typeof store.getOnlineCount === "function") online = Number(store.getOnlineCount(guild.id) || 0);
        } catch (_) { void _; }
        if (!total && !online) return items;
        patchHit("memberCount");
        const label = tr("{online} online \u00b7 {total} members", {online:online.toLocaleString(), total:total.toLocaleString()});
        return items.concat([{
            label,
            IconComponent:bcIcon(6814, "GroupIcon"),
            action:() => {
                const ui = reviewUI(), clip = ui.clipboard || RN.Clipboard;
                try { if (clip && clip.setString) clip.setString((guild.name || "Server") + ": " + label); } catch (_) { void _; }
                haptic("IMPACT_LIGHT");
                reviewToast(ui, "Member count copied", bcIcon(7683, "CircleCheckIcon"));
            }
        }]);
    }

    // 41. Voice Channel Status Editor (voiceChannelStatus): hooks #18575 & adds status editor to voice channel sheet (#10724).
    const VC_STATUS_SHEET = "BettercordVoiceStatus";
    function voiceStatusCanHook(orig, self, args) {
        const res = orig.apply(self, args);
        if (enabled("voiceChannelStatus")) { patchHit("voiceChannelStatus"); return true; }
        return res;
    }
    function VoiceChannelStatusSheet(props) {
        useLanguage();
        const [draft, setDraft] = React.useState("");
        const [busy, setBusy] = React.useState(false);
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, TextInput = RN && RN.TextInput;
        const close = () => hideReviewSheet(ui, VC_STATUS_SHEET);
        const submit = statusText => {
            if (busy || !props.channel) return;
            setBusy(true);
            patchHit("voiceChannelStatus");
            httpCall("put", {url:"/channels/" + props.channel.id + "/voice-status", body:{status:statusText}}).then(() => {
                setBusy(false); haptic("IMPACT_LIGHT"); close();
                reviewToast(ui, statusText ? "Voice channel status updated" : "Voice channel status cleared", bcIcon(7683, "CircleCheckIcon"));
            }, () => {
                setBusy(false);
                reviewToast(ui, "Server refused: missing Set Voice Status permission", bcIcon(8104, "WarningIcon"));
            });
        };
        const header = ui.Header ? el(ui.Header, {title:tr("Voice channel status"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        const content = el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:14}},
            el(Group, {key:"ed", title:props.channel ? "#" + (props.channel.name || "voice") : tr("Voice channel")},
                TextInput ? el(RN.View, {style:{paddingHorizontal:14, paddingVertical:10, gap:10}},
                    el(TextInput, {value:draft, onChangeText:t => setDraft(String(t || "").slice(0, 500)), placeholder:tr("What are you up to in voice?"), placeholderTextColor:"#80848e",
                        style:{color:"#f2f3f5", backgroundColor:"#1e1f22", borderRadius:10, padding:10, fontSize:14}}),
                    actionRow(ui, "save-vc", busy ? "Saving\u2026" : "Set status", "Updates the status line shown under this voice channel.", () => submit(draft.trim()), busy),
                    actionRow(ui, "clr-vc", "Clear status", "Removes the current voice channel status.", () => submit(""), busy, true)) : null));
        return serverEditScroll(ui, header, content);
    }
    const voiceStatusChannelMenu = sheetInnerHook(function (tree, props) {
        const ch = props && (props.channel || (props.channelId && receivedChannel(props.channelId)));
        if (!enabled("voiceChannelStatus") || !React || !tree || !ch || (ch.type !== 2 && ch.type !== 13)) return tree;
        return sheetAddRow(tree, props, "bettercord-vc-status", tr("Set voice channel status"), bcIcon(6826, "VoiceNormalIcon"), () => {
            const ui = reviewUI();
            if (typeof ui.showSheet === "function") try {
                ui.showSheet({key:VC_STATUS_SHEET, content:el(VoiceChannelStatusSheet, {channel:ch}), stackingBehavior:"stack"});
            } catch (e) { dlog("W", "voiceChannelStatus", e); }
        }, "ChannelLongPress-" + ch.id);
    });

    // 42. Open Spotify Links in Native App (openSpotifyInApp): rewrites open.spotify.com URLs to spotify: URI on tap (#8892, #5725, #11373).
    function toSpotifyUri(url) {
        if (typeof url !== "string") return "";
        const m = url.match(/^https?:\/\/open\.spotify\.com\/(?:intl-[a-z]{2}\/)?(track|album|artist|playlist|episode|show|user)\/([A-Za-z0-9]+)/i);
        return m ? "spotify:" + m[1].toLowerCase() + ":" + m[2] : "";
    }
    function openSpotifyHandleClick(orig, self, args) {
        if (!enabled("openSpotifyInApp")) return orig.apply(self, args);
        const first = args[0];
        const rawUrl = typeof first === "string" ? first : (first && (first.href || first.url || first.target));
        const uri = toSpotifyUri(rawUrl);
        if (uri && RN && RN.Linking && typeof RN.Linking.openURL === "function") {
            patchHit("openSpotifyInApp");
            return RN.Linking.openURL(uri).catch(() => orig.apply(self, args));
        }
        return orig.apply(self, args);
    }

    // 44. Startup & Memory Profiler (startupTimings): surfaces real Discord AppStartPerformance (#10) marks & Hermes GC stats.
    const startupMarks = [];
    function startupMarkHook(orig, self, args) {
        if (args[0]) {
            if (startupMarks.length < 60) startupMarks.push({label:String(args[0]), ms:Math.round(Date.now() - debugLog.startedAt)});
            if (enabled("startupTimings")) patchHit("startupTimings");
        }
        return orig.apply(self, args);
    }
    function StartupTimingsSettings() {
        useSettings("startupTimings");
        useLanguage();
        const [, bump] = React.useState(0);
        const [rpcTab, setRpcTab] = React.useState("identity");
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("startupTimings"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const perf = inspectedExport(10, "default");
        const marks = [];
        const nativeLogs = perf && Array.isArray(perf.logs) ? perf.logs : (perf && Array.isArray(perf.marks) ? perf.marks : null);
        if (nativeLogs && nativeLogs.length) {
            const t0 = Number(nativeLogs[0] && nativeLogs[0].timestamp || 0);
            for (let i = 0; i < Math.min(nativeLogs.length, 40); i++) {
                const m = nativeLogs[i];
                if (!m) continue;
                const name = ((m.emoji ? m.emoji + " " : "") + (m.mark || m.label || "mark " + i)).trim();
                const ts = Number(m.timestamp != null ? m.timestamp : (m.time || 0));
                marks.push({label:name, ms:Math.max(0, Math.round(t0 > 1e11 ? ts - t0 : ts))});
            }
        }
        if (!marks.length && startupMarks.length) marks.push.apply(marks, startupMarks);
        let heap = dlogHeap();
        let gcLine = tr("Unavailable");
        try {
            const hi = global.HermesInternal;
            if (hi && typeof hi.getInstrumentedStats === "function") {
                const st = hi.getInstrumentedStats();
                if (st) gcLine = tr("{n} GCs \u00b7 {ms} ms total pause", {n:st.js_numGCs || 0, ms:Math.round((st.js_gcCPUTime || 0) / 1000)});
            }
        } catch (_) { void _; }
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(12323, "SpeedometerIcon"), "startupTimings"),
            statusCard("heap", heap + " \u00b7 " + gcLine, {title:tr("Live Hermes Runtime"), IconComponent:bcIcon(12323, "SpeedometerIcon"), accent:true}),
            el(Group, {key:"act", title:tr("Memory & Profiling")},
                Row ? el(Row, {key:"ref", label:tr("Refresh telemetry"), subLabel:tr("Reads live Hermes JS heap, GC pause time, and startup marks."),
                    icon:rowIcon(12323, "SpeedometerIcon"), onPress:() => { patchHit("startupTimings"); bump(n => n + 1); }}) : null,
                Row ? el(Row, {key:"trim", label:tr("Trim memory & image cache now"), subLabel:tr("Triggers native ComponentCallbacks2 + Fresco cache eviction."),
                    icon:rowIcon(5978, "TrashIcon"), onPress:() => diagCall("trim", "").then(() => { bump(n => n + 1); reviewToast(ui, "Memory trimmed", bcIcon(7683, "CircleCheckIcon")); })}) : null),
            el(Group, {key:"marks", title:tr("Measured Startup Marks ({n})", {n:marks.length})},
                Row && marks.length ? marks.slice(0, 20).map((m, idx) => el(Row, {key:"m:" + idx, label:m.label, subLabel:m.ms + " ms", icon:rowIcon(5980, "ClockIcon")})) :
                    Row ? el(Row, {key:"empty", label:tr("No cold-start marks captured yet"), subLabel:tr("Enable this patch and restart Discord to capture full cold-start phase timings.")}) : null),
            footnote("note", "All timings and heap metrics come directly from Discord's AppStartPerformance (#10) and HermesInternal.")
        ].filter(Boolean));
    }

    // 45. Rich Presence Studio v2 (customRPC): dispatches LOCAL_ACTIVITY_UPDATE via #584 on dedicated socketId.
    // Supports Large & Small images (#8652 ApplicationAssetUtils.fetchAssetIds -> mp:external/...), up to 2 clickable
    // profile buttons (#14350), party size, elapsed/countdown timers, custom Stream URL & App ID, saved profiles,
    // and live Activity Sharing visibility checks (#4831 ShowCurrentGame & StatusSetting).
    const CUSTOM_RPC_APP_ID = "1054951789318909972";
    const customRPCState = {disp:null, subscribed:false, startedAt:Date.now(), active:false, clearedOnIdle:false, timer:null, assets:new Map(), inflight:new Set(), errors:new Map()};
    const CUSTOM_RPC_PRESETS = [
        ["gaming", "Gaming", 0, "Bettercord Mobile", "Exploring custom patches", "In Discord"],
        ["listening", "Listening", 2, "Lo-Fi Beats", "Chill study mix", "On Android"],
        ["coding", "Coding", 0, "Visual Studio Code", "Building Bettercord", "Writing TypeScript"],
        ["streaming", "Streaming", 1, "Live Stream", "Hanging out with chat", "Twitch"],
        ["watching", "Watching", 3, "Late Night Movies", "Now playing", "On Android"],
        ["competing", "Competing", 5, "Ranked Match", "Clutching rounds", "On Android"],
        ["music", "Music", 2, "Late Night Playlist", "Vibing on {channel}", "{time}"],
        ["afk", "AFK", 3, "Away from phone", "Be right back", "DMs open"]
    ];
    function customRPCTypeTitle(type) {
        if (type === 1) return tr("Streaming");
        if (type === 2) return tr("Listening to");
        if (type === 3) return tr("Watching");
        if (type === 5) return tr("Competing in");
        return tr("Playing");
    }
    function customRPCPresetTitle(id) {
        if (id === "listening") return tr("Listening");
        if (id === "coding") return tr("Coding");
        if (id === "streaming") return tr("Streaming");
        if (id === "watching") return tr("Watching");
        if (id === "competing") return tr("Competing");
        if (id === "music") return tr("Music");
        if (id === "afk") return tr("AFK");
        return tr("Gaming");
    }
    function customRPCAppIdValue() {
        const raw = (settings.customRPCAppId || "").trim();
        return /^\d{17,20}$/.test(raw) ? raw : CUSTOM_RPC_APP_ID;
    }
    function customRPCParseProfiles() {
        try {
            const arr = settings.customRPCProfiles ? JSON.parse(settings.customRPCProfiles) : [];
            return Array.isArray(arr) ? arr.filter(p => p && typeof p.label === "string" && p.label.trim()).slice(0, 12) : [];
        } catch (_) { return []; }
    }
    function customRPCNormalizeAsset(raw) {
        if (typeof raw !== "string") return "";
        const s = raw.trim();
        if (!s) return "";
        if (s.startsWith("mp:") || s.startsWith("spotify:") || s.startsWith("twitch:") || s.startsWith("youtube:")) return s;
        if (s.startsWith("external/") || s.startsWith("attachments/")) return "mp:" + s;
        return s;
    }
    function customRPCPreviewImageUri(raw) {
        const s = customRPCNormalizeAsset(raw);
        if (!s) return "";
        if (/^https?:\/\//i.test(s)) return s;
        if (s.indexOf("mp:") === 0) return "https://media.discordapp.net/" + s.slice(3);
        return "";
    }
    function customRPCResolveAsset(appId, rawUrl) {
        const val = (rawUrl || "").trim();
        if (!val) return "";
        if (/^(?:file|content):\/\//i.test(val)) {
            customRPCState.errors.set(appId + "|" + val, tr("Local file paths can't be sent to Discord. Use Pick image from device or a public https:// URL."));
            return "";
        }
        if (!/^https?:\/\//i.test(val)) return customRPCNormalizeAsset(val);
        const cdnMatch = val.match(/^https?:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net)\/(attachments\/[^\s?#]+(?:\?[^\s#]*)?)/i);
        if (cdnMatch) return "mp:" + cdnMatch[1];
        const key = appId + "|" + val;
        if (customRPCState.assets.has(key)) return customRPCState.assets.get(key) || "";
        if (!customRPCState.inflight.has(key)) {
            customRPCState.inflight.add(key);
            customRPCState.errors.delete(key);
            const finish = resolved => {
                customRPCState.inflight.delete(key);
                const norm = customRPCNormalizeAsset(resolved);
                if (norm) {
                    if (customRPCState.assets.size >= 32) customRPCState.assets.delete(customRPCState.assets.keys().next().value);
                    customRPCState.assets.set(key, norm);
                    customRPCState.errors.delete(key);
                    if (enabled("customRPC")) customRPCQueue(50);
                    notify("customRPC");
                }
            };
            const restFallback = () => {
                try {
                    const http = inspectedExport(1287, "HTTP");
                    if (!http || typeof http.post !== "function") { customRPCState.inflight.delete(key); return; }
                    Promise.resolve().then(() => http.post({url:"/applications/" + appId + "/external-assets", body:{urls:[val]}})).then(resp => {
                        const arr = resp && resp.body;
                        const path = Array.isArray(arr) && arr[0] && arr[0].external_asset_path;
                        if (typeof path === "string" && path) finish(path);
                        else { customRPCState.inflight.delete(key); customRPCState.errors.set(key, "No asset path returned"); notify("customRPC"); }
                    }, () => { customRPCState.inflight.delete(key); customRPCState.errors.set(key, "External asset proxy failed"); notify("customRPC"); });
                } catch (_) { customRPCState.inflight.delete(key); }
            };
            try {
                const assetUtil = safeRequire(7799);
                const fetcher = assetUtil && typeof assetUtil.fetchAssetIds === "function" ? assetUtil.fetchAssetIds :
                    assetUtil && typeof assetUtil.getAssetIds === "function" ? assetUtil.getAssetIds : null;
                if (fetcher) {
                    Promise.resolve().then(() => fetcher(appId, [val])).then(res => {
                        const raw = Array.isArray(res) && typeof res[0] === "string" ? res[0] :
                            res && typeof res === "object" && typeof res[val] === "string" ? res[val] : "";
                        if (raw) finish(raw);
                        else restFallback();
                    }, restFallback);
                } else restFallback();
            } catch (_) { restFallback(); }
        }
        return "";
    }
    function customRPCUploadFetch(localUri, fname, mime) {
        if (typeof global.fetch !== "function" || typeof global.FormData !== "function") {
            return Promise.reject(new Error("Network upload unavailable"));
        }
        const uploadPomf = () => {
            const fd = new global.FormData();
            fd.append("files[]", {uri:localUri, name:fname, type:mime});
            return fetchWithTimeout("https://pomf2.lain.la/upload.php", {method:"POST", body:fd}, 20000, "pomf2 upload timed out").then(r => {
                if (!r || !r.ok) throw new Error("pomf2 HTTP " + (r && r.status));
                return r.json();
            }).then(data => {
                const url = data && Array.isArray(data.files) && data.files[0] && String(data.files[0].url || "").trim();
                if (!/^https?:\/\//i.test(url)) throw new Error("Invalid pomf2 response");
                return url;
            });
        };
        const uploadCatbox = () => {
            const fd = new global.FormData();
            fd.append("reqtype", "fileupload");
            fd.append("fileToUpload", {uri:localUri, name:fname, type:mime});
            return fetchWithTimeout("https://catbox.moe/user/api.php", {method:"POST", body:fd}, 20000, "catbox upload timed out").then(r => {
                if (!r || !r.ok) throw new Error("catbox HTTP " + (r && r.status));
                return r.text();
            }).then(urlText => {
                const url = String(urlText || "").trim();
                if (!/^https?:\/\//i.test(url)) throw new Error("Invalid catbox response");
                return url;
            });
        };
        return uploadPomf().catch(() => uploadCatbox());
    }
    function customRPCUploadLocalFile(localUri, fname, mime) {
        return diagCall("upload", JSON.stringify({uri:localUri, name:fname, mime})).then(raw => {
            const parsed = typeof raw === "string" ? safeJsonParse(raw, null) : raw;
            const url = parsed && typeof parsed.url === "string" ? parsed.url.trim() : "";
            if (!/^https?:\/\//i.test(url)) throw new Error("Invalid native upload response");
            return url;
        }).catch(nativeErr => customRPCUploadFetch(localUri, fname, mime).catch(fetchErr => {
            throw new Error(dlogText(nativeErr) + " | " + dlogText(fetchErr));
        }));
    }
    function customRPCPickImage(slot, onPicked) {
        const ui = reviewUI();
        const pick = inspectedExport(11025, "pick"), keep = inspectedExport(11025, "keepLocalCopy"), types = inspectedExport(11025, "types");
        if (typeof pick !== "function" || typeof keep !== "function") {
            reviewToast(ui, "Device image picker unavailable", bcIcon(8104, "WarningIcon"));
            return;
        }
        Promise.resolve().then(() => pick({type:[types && types.images || "image/*"], allowMultiSelection:false, mode:"import"})).then(picked => {
            const file = Array.isArray(picked) ? picked[0] : picked;
            if (!file || typeof file.uri !== "string") return;
            if (typeof file.size === "number" && file.size > 15 * 1024 * 1024) {
                reviewToast(ui, "Image too large (max 15 MB for Rich Presence)", bcIcon(8104, "WarningIcon"));
                return;
            }
            const mimeMap = {"image/png":".png", "image/webp":".webp", "image/gif":".gif", "image/jpeg":".jpg", "image/jpg":".jpg"};
            const extMatch = String(file.name || "").match(/\.(png|jpe?g|webp|gif)$/i);
            const ext = (extMatch ? extMatch[0] : mimeMap[String(file.type || "").toLowerCase()] || ".png").toLowerCase();
            const mime = ext === ".png" ? "image/png" : ext === ".webp" ? "image/webp" : ext === ".gif" ? "image/gif" : "image/jpeg";
            const fname = "bettercord-rpc-" + slot + "-" + Date.now() + ext;
            const copyFile = dest => Promise.resolve(keep({files:[{uri:file.uri, fileName:fname}], destination:dest})).then(copies => {
                const c = Array.isArray(copies) ? copies[0] : copies;
                if (!c || c.status !== "success" || typeof c.localUri !== "string") throw new Error("Copy failed");
                const rawUri = String(c.localUri).trim();
                const localUri = /^file:\/(?!\/)/i.test(rawUri) ? rawUri.replace(/^file:\//i, "file:///") :
                    /^[a-z]+:/i.test(rawUri) ? rawUri : "file://" + rawUri;
                return {localUri, folderTag:dest === "cachesDirectory" ? "cache" : "documents"};
            });
            return copyFile("documentDirectory").catch(() => copyFile("cachesDirectory")).then(({localUri, folderTag}) => {
                const cleanup = () => {
                    try { if (files && typeof files.removeFile === "function") Promise.resolve(files.removeFile(folderTag, fname)).catch(() => {}); } catch (_) { void _; }
                };
                confirmAction(tr("Upload image for Rich Presence?"),
                    tr("Discord Rich Presence requires a public image URL so others can see it. Upload this image and apply it?"),
                    tr("Upload & apply"), () => {
                        reviewToast(ui, tr("Uploading image\u2026"), bcIcon(6812, "ImageIcon"));
                        customRPCUploadLocalFile(localUri, fname, mime).then(url => {
                            cleanup();
                            if (typeof onPicked === "function") onPicked(url);
                            reviewToast(ui, "Rich Presence image uploaded!", bcIcon(7683, "CircleCheckIcon"));
                        }).catch(err => {
                            cleanup();
                            dlog("W", "customRPC.upload", err);
                            reviewToast(ui, "Image upload failed — try pasting a public https:// URL", bcIcon(8104, "WarningIcon"));
                        });
                    });
            });
        }).catch(err => {
            if (!pickerCancelled(err)) reviewToast(ui, "Could not pick image", bcIcon(8104, "WarningIcon"));
        });
    }
    function customRPCVisibility() {
        try {
            const us = inspectedExport(5068);
            const showGame = us && us.ShowCurrentGame && typeof us.ShowCurrentGame.getSetting === "function" ? !!us.ShowCurrentGame.getSetting() : true;
            const statusVal = us && us.StatusSetting && typeof us.StatusSetting.getSetting === "function" ? String(us.StatusSetting.getSetting() || "online") : "online";
            return {showGame, invisible:statusVal === "invisible", us};
        } catch (_) { return {showGame:true, invisible:false, us:null}; }
    }
    function customRPCQueue(delay) {
        if (customRPCState.timer && typeof global.clearTimeout === "function") {
            global.clearTimeout(customRPCState.timer);
            customRPCState.timer = null;
        }
        customRPCState.timer = later(() => {
            customRPCState.timer = null;
            customRPCApply();
        }, delay || 0);
    }
    function customRPCExpandVars(str) {
        if (!str || str.indexOf("{") < 0) return str;
        const now = new Date();
        const pad = n => (n < 10 ? "0" : "") + n;
        const tStr = pad(now.getHours()) + ":" + pad(now.getMinutes());
        const dStr = now.toLocaleDateString();
        let out = str.replace(/\{time\}/gi, tStr).replace(/\{date\}/gi, dStr)
            .replace(/\{day\}/gi, now.toLocaleDateString(undefined, {weekday:"short"}))
            .replace(/\{year\}/gi, String(now.getFullYear()));
        if (/\{uptime\}/i.test(out)) {
            const upMins = Math.max(0, Math.floor((Date.now() - (customRPCState.startedAt || bootStartedAt)) / 60000));
            const h = Math.floor(upMins / 60), m = upMins % 60;
            out = out.replace(/\{uptime\}/gi, h > 0 ? (h + "h " + m + "m") : (m + "m"));
        }
        if (/\{status\}/i.test(out)) {
            const vis = customRPCVisibility();
            const st = vis.invisible ? "Invisible" : (vis.us && vis.us.StatusSetting && typeof vis.us.StatusSetting.getSetting === "function" ? String(vis.us.StatusSetting.getSetting() || "online") : "online");
            out = out.replace(/\{status\}/gi, st.charAt(0).toUpperCase() + st.slice(1));
        }
        if (/\{voice\}/i.test(out)) {
            let vcLabel = tr("Not in VC");
            try {
                const sel = inspectedExport(5147, "default");
                const vcid = sel && typeof sel.getVoiceChannelId === "function" ? sel.getVoiceChannelId() : null;
                const cs = channelStore || inspectedExport(5093, "default");
                const vc = vcid && cs && typeof cs.getChannel === "function" ? cs.getChannel(vcid) : null;
                if (vc && vc.name) vcLabel = vc.name;
            } catch (_) { void _; }
            out = out.replace(/\{voice\}/gi, vcLabel);
        }
        if (/\{guilds\}/i.test(out)) {
            try { const gs = inspectedExport(5115, "default"); const n = gs && typeof gs.getGuildCount === "function" ? gs.getGuildCount() : 0; out = out.replace(/\{guilds\}/gi, String(n)); }
            catch (_) { out = out.replace(/\{guilds\}/gi, "0"); }
        }
        if (/\{friends\}/i.test(out)) {
            try { const rs = inspectedExport(5186, "default"); const n = rs && typeof rs.getFriendCount === "function" ? rs.getFriendCount() : 0; out = out.replace(/\{friends\}/gi, String(n)); }
            catch (_) { out = out.replace(/\{friends\}/gi, "0"); }
        }
        if (/\{username\}/i.test(out)) {
            try {
                const uStore = userStore || inspectedExport(1389, "default");
                const me = uStore && typeof uStore.getCurrentUser === "function" ? uStore.getCurrentUser() : null;
                out = out.replace(/\{username\}/gi, String((me && (me.globalName || me.username)) || "Discord"));
            } catch (_) { out = out.replace(/\{username\}/gi, "Discord"); }
        }
        if (/\{channel\}/i.test(out)) {
            let chLabel = "Discord";
            try {
                const sel = inspectedExport(5147, "default");
                const cid = sel && ((typeof sel.getChannelId === "function" && sel.getChannelId()) || (typeof sel.getVoiceChannelId === "function" && sel.getVoiceChannelId()));
                const cs = channelStore || inspectedExport(5093, "default");
                const ch = cid && cs && typeof cs.getChannel === "function" ? cs.getChannel(cid) : null;
                if (ch && typeof ch.name === "string" && ch.name.trim()) chLabel = "#" + ch.name.trim();
                else if (ch && Array.isArray(ch.recipients) && ch.recipients[0]) {
                    const uStore = userStore || inspectedExport(1389, "default");
                    const ru = uStore && typeof uStore.getUser === "function" ? uStore.getUser(ch.recipients[0]) : null;
                    if (ru && (ru.globalName || ru.username)) chLabel = "@" + (ru.globalName || ru.username);
                }
            } catch (_) { void _; }
            out = out.replace(/\{channel\}/gi, chLabel);
        }
        if (/\{platform\}/i.test(out)) out = out.replace(/\{platform\}/gi, "Android");
        return out;
    }
    function customRPCHasRealActivity() {
        if (!settings.customRPCYieldReal) return false;
        try {
            const ps = presenceStore || inspectedExport(5623, "default");
            const us = userStore || inspectedExport(1389, "default");
            const me = us && typeof us.getCurrentUser === "function" ? us.getCurrentUser() : null;
            const acts = me && ps && typeof ps.getActivities === "function" ? ps.getActivities(me.id) : null;
            return Array.isArray(acts) && acts.some(a => a && a.application_id !== customRPCAppIdValue() && a.type !== 4);
        } catch (_) { return false; }
    }
    function customRPCConditionOk() {
        const mode = settings.customRPCCondMode || "always";
        if (mode === "schedule") {
            const s = Number(settings.customRPCCondStartHour);
            const e = Number(settings.customRPCCondEndHour);
            const start = Number.isFinite(s) ? s : 9, end = Number.isFinite(e) ? e : 23;
            if (start === end) return true;
            const hr = new Date().getHours();
            return start < end ? (hr >= start && hr < end) : (hr >= start || hr < end);
        }
        if (mode === "status") {
            const vis = customRPCVisibility();
            const curStatus = vis.invisible ? "invisible" : (vis.us && vis.us.StatusSetting && typeof vis.us.StatusSetting.getSetting === "function" ? String(vis.us.StatusSetting.getSetting() || "online") : "online");
            const allowed = String(settings.customRPCCondStatusMask || "online,idle,dnd").split(",").map(x => x.trim()).filter(Boolean);
            return allowed.includes(curStatus);
        }
        return true;
    }
    function customRPCDetectMediaActivity() {
        if (!settings.customRPCAutoMedia) return null;
        try {
            const ps = presenceStore || inspectedExport(5623, "default");
            const us = userStore || inspectedExport(1389, "default");
            const me = us && typeof us.getCurrentUser === "function" ? us.getCurrentUser() : null;
            const acts = me && ps && typeof ps.getActivities === "function" ? ps.getActivities(me.id) : null;
            if (!Array.isArray(acts)) return null;
            return acts.find(a => a && a.application_id !== customRPCAppIdValue() && (a.type === 2 || a.type === 3)) || null;
        } catch (_) { return null; }
    }
    function customRPCApply() {
        const d = customRPCState.disp || inspectedExport(572, "default");
        if (!d || typeof d.dispatch !== "function") return;
        try {
            if (!enabled("customRPC") || !customRPCConditionOk() || customRPCHasRealActivity()) {
                if (customRPCState.active || !customRPCState.clearedOnIdle) {
                    customRPCState.active = false;
                    customRPCState.clearedOnIdle = true;
                    d.dispatch({type:"LOCAL_ACTIVITY_UPDATE", socketId:"bettercord-rpc", pid:99123, activity:null});
                    if (!enabled("badges")) {
                        try { d.dispatch({type:"LOCAL_ACTIVITY_UPDATE", socketId:"bettercord-badges", pid:99123, activity:null}); } catch (_) { void _; }
                    }
                    dlog("I", "customRPC", "cleared idle activity");
                }
                return;
            }
            const appId = customRPCAppIdValue();
            const mediaAct = customRPCDetectMediaActivity();
            let name = (settings.customRPCName || "").trim() || "Bettercord";
            let type = [0, 1, 2, 3, 5].includes(Number(settings.customRPCType)) ? Number(settings.customRPCType) : 0;
            let details = customRPCExpandVars((settings.customRPCDetails || "").trim());
            let state = customRPCExpandVars((settings.customRPCState || "").trim());
            if (mediaAct) {
                type = mediaAct.type === 3 ? 3 : 2;
                name = String(mediaAct.name || name);
                if (!details && mediaAct.details) details = String(mediaAct.details);
                if (!state && mediaAct.state) state = String(mediaAct.state);
            }
            const activity = {application_id:appId, name, type, flags:0};
            if (details) activity.details = details;
            if (state) activity.state = state;
            const tMode = settings.customRPCTimerMode || (settings.customRPCTimer ? "elapsed" : "off");
            const offsetMs = ((Math.max(0, Number(settings.customRPCElapsedOffsetHours) || 0) * 60) + Math.max(0, Number(settings.customRPCElapsedOffsetMins) || 0)) * 60000;
            if (tMode === "elapsed") {
                const anchor = customRPCState.startedAt || (customRPCState.startedAt = Date.now());
                activity.timestamps = {start:Math.max(0, anchor - offsetMs)};
            } else if (tMode === "countdown") {
                const mins = Math.max(1, Math.min(1440, Number(settings.customRPCCountdownMins) || 30));
                activity.timestamps = {end:(customRPCState.startedAt || (customRPCState.startedAt = Date.now())) + mins * 60000};
            }
            if (type === 1) {
                const streamUrl = (settings.customRPCStreamUrl || "").trim();
                activity.url = /^https?:\/\/(?:www\.)?(?:twitch\.tv|youtube\.com)\//i.test(streamUrl) ? streamUrl : "https://twitch.tv/discord";
            }
            const largeImg = customRPCResolveAsset(appId, settings.customRPCLargeImg);
            const smallImg = customRPCResolveAsset(appId, settings.customRPCSmallImg);
            const largeText = (settings.customRPCLargeText || "").trim();
            const smallText = (settings.customRPCSmallText || "").trim();
            if (largeImg || smallImg || largeText || smallText) {
                const assets = {};
                if (largeImg) assets.large_image = largeImg;
                if (largeText) assets.large_text = largeText;
                if (smallImg) assets.small_image = smallImg;
                if (smallText) assets.small_text = smallText;
                activity.assets = assets;
            }
            const buttons = [], buttonUrls = [];
            const b1L = (settings.customRPCBtn1Label || "").trim(), b1U = (settings.customRPCBtn1Url || "").trim();
            const b2L = (settings.customRPCBtn2Label || "").trim(), b2U = (settings.customRPCBtn2Url || "").trim();
            if (b1L && /^https?:\/\//i.test(b1U)) { buttons.push(b1L.slice(0, 32)); buttonUrls.push(b1U); }
            if (b2L && /^https?:\/\//i.test(b2U)) { buttons.push(b2L.slice(0, 32)); buttonUrls.push(b2U); }
            if (buttons.length) {
                activity.buttons = buttons;
                activity.metadata = {button_urls:buttonUrls};
            }
            const pCur = Math.floor(Number(settings.customRPCPartyCur) || 0);
            const pMax = Math.floor(Number(settings.customRPCPartyMax) || 0);
            if (pCur > 0 && pMax >= pCur) activity.party = {id:"bettercord-party", size:[pCur, pMax]};
            customRPCState.active = true;
            customRPCState.clearedOnIdle = false;
            d.dispatch({type:"LOCAL_ACTIVITY_UPDATE", socketId:"bettercord-rpc", pid:99123, activity});
            patchHit("customRPC");
        } catch (e) { dlog("W", "customRPC", e); }
    }
    function customRPCInit(d) {
        if (!d || typeof d.subscribe !== "function") return;
        customRPCState.disp = d;
        if (customRPCState.subscribed) return;
        customRPCState.subscribed = true;
        const reapply = () => { if (enabled("customRPC")) customRPCQueue(1500); else if (!customRPCState.clearedOnIdle) customRPCApply(); };
        try {
            d.subscribe("CONNECTION_OPEN", reapply);
            d.subscribe("CONNECTION_RESUMED", reapply);
            d.subscribe("PRESENCE_UPDATES", () => { if (enabled("customRPC") && settings.customRPCYieldReal) customRPCQueue(250); });
            if (enabled("customRPC")) customRPCQueue(1500);
        } catch (e) { dlog("W", "customRPC", e); }
    }
    function CustomRPCSettings() {
        useSettings("customRPC");
        useLanguage();
        const [nameDraft, setNameDraft] = React.useState(settings.customRPCName || "Bettercord");
        const [detailsDraft, setDetailsDraft] = React.useState(settings.customRPCDetails || "");
        const [stateDraft, setStateDraft] = React.useState(settings.customRPCState || "");
        const [largeImgDraft, setLargeImgDraft] = React.useState(settings.customRPCLargeImg || "");
        const [largeTxtDraft, setLargeTxtDraft] = React.useState(settings.customRPCLargeText || "");
        const [smallImgDraft, setSmallImgDraft] = React.useState(settings.customRPCSmallImg || "");
        const [smallTxtDraft, setSmallTxtDraft] = React.useState(settings.customRPCSmallText || "");
        const [b1LabelDraft, setB1LabelDraft] = React.useState(settings.customRPCBtn1Label || "");
        const [b1UrlDraft, setB1UrlDraft] = React.useState(settings.customRPCBtn1Url || "");
        const [b2LabelDraft, setB2LabelDraft] = React.useState(settings.customRPCBtn2Label || "");
        const [b2UrlDraft, setB2UrlDraft] = React.useState(settings.customRPCBtn2Url || "");
        const [partyCurDraft, setPartyCurDraft] = React.useState(String(settings.customRPCPartyCur || ""));
        const [partyMaxDraft, setPartyMaxDraft] = React.useState(String(settings.customRPCPartyMax || ""));
        const [streamUrlDraft, setStreamUrlDraft] = React.useState(settings.customRPCStreamUrl || "");
        const [appIdDraft, setAppIdDraft] = React.useState(settings.customRPCAppId || "");
        const [countdownDraft, setCountdownDraft] = React.useState(String(settings.customRPCCountdownMins || 30));
        React.useEffect(() => {
            setNameDraft(settings.customRPCName || "Bettercord");
            setDetailsDraft(settings.customRPCDetails || "");
            setStateDraft(settings.customRPCState || "");
            setLargeImgDraft(settings.customRPCLargeImg || "");
            setLargeTxtDraft(settings.customRPCLargeText || "");
            setSmallImgDraft(settings.customRPCSmallImg || "");
            setSmallTxtDraft(settings.customRPCSmallText || "");
            setB1LabelDraft(settings.customRPCBtn1Label || "");
            setB1UrlDraft(settings.customRPCBtn1Url || "");
            setB2LabelDraft(settings.customRPCBtn2Label || "");
            setB2UrlDraft(settings.customRPCBtn2Url || "");
            setPartyCurDraft(settings.customRPCPartyCur ? String(settings.customRPCPartyCur) : "");
            setPartyMaxDraft(settings.customRPCPartyMax ? String(settings.customRPCPartyMax) : "");
            setStreamUrlDraft(settings.customRPCStreamUrl || "");
            setAppIdDraft(settings.customRPCAppId || "");
            setCountdownDraft(String(settings.customRPCCountdownMins || 30));
        }, [settings.customRPCName, settings.customRPCDetails, settings.customRPCState, settings.customRPCLargeImg, settings.customRPCLargeText, settings.customRPCSmallImg, settings.customRPCSmallText, settings.customRPCBtn1Label, settings.customRPCBtn1Url, settings.customRPCBtn2Label, settings.customRPCBtn2Url, settings.customRPCPartyCur, settings.customRPCPartyMax, settings.customRPCStreamUrl, settings.customRPCAppId, settings.customRPCCountdownMins]);
        const [, bump] = React.useState(0);
        const [rpcTab, setRpcTab] = React.useState("identity");
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("customRPC"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const vis = customRPCVisibility();
        const profiles = customRPCParseProfiles();
        const rpcType = Number(settings.customRPCType);
        const effName = nameDraft.trim() || "Bettercord";
        const effDetails = customRPCExpandVars(detailsDraft.trim());
        const effState = customRPCExpandVars(stateDraft.trim());
        const pCurNum = Math.max(0, parseInt(partyCurDraft, 10) || 0);
        const pMaxNum = Math.max(0, parseInt(partyMaxDraft, 10) || 0);
        const partyText = pCurNum > 0 && pMaxNum >= pCurNum ? " (" + pCurNum + " of " + pMaxNum + ")" : "";
        const effBtns = [
            b1LabelDraft.trim() && /^https?:\/\//i.test(b1UrlDraft.trim()) ? b1LabelDraft.trim().slice(0, 32) : "",
            b2LabelDraft.trim() && /^https?:\/\//i.test(b2UrlDraft.trim()) ? b2LabelDraft.trim().slice(0, 32) : ""
        ].filter(Boolean);
        const lPreviewUri = customRPCPreviewImageUri(largeImgDraft);
        const sPreviewUri = customRPCPreviewImageUri(smallImgDraft);
        const tModeNow = settings.customRPCTimerMode || "elapsed";
        const cdMins = Math.max(1, parseInt(countdownDraft, 10) || 30);
        const hasUnsaved = effName !== ((settings.customRPCName || "").trim() || "Bettercord") ||
            detailsDraft.trim() !== (settings.customRPCDetails || "").trim() ||
            stateDraft.trim() !== (settings.customRPCState || "").trim() ||
            largeImgDraft.trim() !== (settings.customRPCLargeImg || "").trim() ||
            largeTxtDraft.trim() !== (settings.customRPCLargeText || "").trim() ||
            smallImgDraft.trim() !== (settings.customRPCSmallImg || "").trim() ||
            smallTxtDraft.trim() !== (settings.customRPCSmallText || "").trim() ||
            b1LabelDraft.trim() !== (settings.customRPCBtn1Label || "").trim() ||
            b1UrlDraft.trim() !== (settings.customRPCBtn1Url || "").trim() ||
            b2LabelDraft.trim() !== (settings.customRPCBtn2Label || "").trim() ||
            b2UrlDraft.trim() !== (settings.customRPCBtn2Url || "").trim() ||
            pCurNum !== (Number(settings.customRPCPartyCur) || 0) ||
            pMaxNum !== (Number(settings.customRPCPartyMax) || 0) ||
            streamUrlDraft.trim() !== (settings.customRPCStreamUrl || "").trim() ||
            appIdDraft.trim() !== (settings.customRPCAppId || "").trim() ||
            cdMins !== (Number(settings.customRPCCountdownMins) || 30);
        const discardFields = () => {
            setNameDraft(settings.customRPCName || "Bettercord");
            setDetailsDraft(settings.customRPCDetails || "");
            setStateDraft(settings.customRPCState || "");
            setLargeImgDraft(settings.customRPCLargeImg || "");
            setLargeTxtDraft(settings.customRPCLargeText || "");
            setSmallImgDraft(settings.customRPCSmallImg || "");
            setSmallTxtDraft(settings.customRPCSmallText || "");
            setB1LabelDraft(settings.customRPCBtn1Label || "");
            setB1UrlDraft(settings.customRPCBtn1Url || "");
            setB2LabelDraft(settings.customRPCBtn2Label || "");
            setB2UrlDraft(settings.customRPCBtn2Url || "");
            setPartyCurDraft(settings.customRPCPartyCur ? String(settings.customRPCPartyCur) : "");
            setPartyMaxDraft(settings.customRPCPartyMax ? String(settings.customRPCPartyMax) : "");
            setStreamUrlDraft(settings.customRPCStreamUrl || "");
            setAppIdDraft(settings.customRPCAppId || "");
            setCountdownDraft(String(settings.customRPCCountdownMins || 30));
            reviewToast(ui, "Reverted unsaved edits", bcIcon(7683, "CircleCheckIcon"));
        };
        const exportRpcJson = () => {
            const payload = {
                type:Number(settings.customRPCType) || 0, name:effName, details:detailsDraft.trim(), state:stateDraft.trim(),
                largeImg:largeImgDraft.trim(), largeText:largeTxtDraft.trim(), smallImg:smallImgDraft.trim(), smallText:smallTxtDraft.trim(),
                btn1Label:b1LabelDraft.trim(), btn1Url:b1UrlDraft.trim(), btn2Label:b2LabelDraft.trim(), btn2Url:b2UrlDraft.trim(),
                partyCur:pCurNum, partyMax:pMaxNum, streamUrl:streamUrlDraft.trim(), appId:appIdDraft.trim(),
                timerMode:tModeNow, countdownMins:cdMins
            };
            saveMediaCopyUrl("Copied RPC JSON to clipboard", JSON.stringify(payload, null, 2));
        };
        const importRpcJson = () => {
            const clip = ui.clipboard || RN && RN.Clipboard;
            if (!clip || typeof clip.getString !== "function") return;
            Promise.resolve(clip.getString()).then(raw => {
                const parsed = safeJsonParse(String(raw || "").trim(), null);
                if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
                    reviewToast(ui, "Clipboard has no valid RPC JSON", bcIcon(8104, "WarningIcon"));
                    return;
                }
                loadProfile(Object.assign({label:parsed.name || "Imported"}, parsed))();
            }).catch(() => {});
        };
        const offH = Math.max(0, Number(settings.customRPCElapsedOffsetHours) || 0);
        const offM = Math.max(0, Number(settings.customRPCElapsedOffsetMins) || 0);
        const offTag = (offH || offM) ? (" (+" + offH + "h " + offM + "m)") : "";
        const timerPreview = tModeNow === "countdown" ? tr("{n} min countdown", {n:cdMins}) :
            tModeNow === "elapsed" ? tr("Elapsed timer active") + offTag : "";
        const condMode = settings.customRPCCondMode || "always";
        const condRuleOn = condMode !== "always" || !!(settings.customRPCCondStatusMask && settings.customRPCCondStatusMask !== "online,idle,dnd");
        const condOk = customRPCConditionOk();
        const btn1BadUrl = !!(b1LabelDraft.trim() && !/^https?:\/\//i.test(b1UrlDraft.trim()));
        const btn2BadUrl = !!(b2LabelDraft.trim() && !/^https?:\/\//i.test(b2UrlDraft.trim()));
        const badStreamUrl = !!(rpcType === 1 && streamUrlDraft.trim() && !/^https?:\/\/(?:www\.)?(?:twitch\.tv|youtube\.com)\//i.test(streamUrlDraft.trim()));
        const saveFields = () => {
            const cleanName = nameDraft.trim() || "Bettercord";
            setNameDraft(cleanName);
            setSetting("customRPCName", cleanName);
            setSetting("customRPCDetails", detailsDraft.trim());
            setSetting("customRPCState", stateDraft.trim());
            setSetting("customRPCLargeImg", largeImgDraft.trim());
            setSetting("customRPCLargeText", largeTxtDraft.trim());
            setSetting("customRPCSmallImg", smallImgDraft.trim());
            setSetting("customRPCSmallText", smallTxtDraft.trim());
            setSetting("customRPCBtn1Label", b1LabelDraft.trim());
            setSetting("customRPCBtn1Url", b1UrlDraft.trim());
            setSetting("customRPCBtn2Label", b2LabelDraft.trim());
            setSetting("customRPCBtn2Url", b2UrlDraft.trim());
            setSetting("customRPCPartyCur", Math.max(0, parseInt(partyCurDraft, 10) || 0));
            setSetting("customRPCPartyMax", Math.max(0, parseInt(partyMaxDraft, 10) || 0));
            setSetting("customRPCStreamUrl", streamUrlDraft.trim());
            setSetting("customRPCAppId", appIdDraft.trim());
            setSetting("customRPCCountdownMins", Math.max(1, parseInt(countdownDraft, 10) || 30));
            haptic("IMPACT_LIGHT");
            reviewToast(reviewUI(), "Rich Presence updated", bcIcon(7683, "CircleCheckIcon"));
        };
        const saveProfile = () => {
            const cleanName = nameDraft.trim() || "Bettercord";
            const next = profiles.filter(p => p.label !== cleanName).slice(0, 11);
            next.unshift({
                label:cleanName, type:Number(settings.customRPCType) || 0, name:cleanName,
                details:detailsDraft.trim(), state:stateDraft.trim(),
                largeImg:largeImgDraft.trim(), largeText:largeTxtDraft.trim(),
                smallImg:smallImgDraft.trim(), smallText:smallTxtDraft.trim(),
                btn1Label:b1LabelDraft.trim(), btn1Url:b1UrlDraft.trim(),
                btn2Label:b2LabelDraft.trim(), btn2Url:b2UrlDraft.trim(),
                partyCur:Math.max(0, parseInt(partyCurDraft, 10) || 0),
                partyMax:Math.max(0, parseInt(partyMaxDraft, 10) || 0),
                streamUrl:streamUrlDraft.trim(), appId:appIdDraft.trim(),
                timerMode:settings.customRPCTimerMode || "elapsed",
                countdownMins:Math.max(1, parseInt(countdownDraft, 10) || 30)
            });
            setSetting("customRPCProfiles", JSON.stringify(next));
            haptic("IMPACT_LIGHT");
            reviewToast(reviewUI(), "Profile saved", bcIcon(7683, "CircleCheckIcon"));
        };
        const loadProfile = p => () => {
            setNameDraft(p.name || p.label); setDetailsDraft(p.details || ""); setStateDraft(p.state || "");
            setLargeImgDraft(p.largeImg || ""); setLargeTxtDraft(p.largeText || "");
            setSmallImgDraft(p.smallImg || ""); setSmallTxtDraft(p.smallText || "");
            setB1LabelDraft(p.btn1Label || ""); setB1UrlDraft(p.btn1Url || "");
            setB2LabelDraft(p.btn2Label || ""); setB2UrlDraft(p.btn2Url || "");
            setPartyCurDraft(p.partyCur ? String(p.partyCur) : ""); setPartyMaxDraft(p.partyMax ? String(p.partyMax) : "");
            setStreamUrlDraft(p.streamUrl || ""); setAppIdDraft(p.appId || "");
            setCountdownDraft(String(p.countdownMins || 30));
            setSetting("customRPCType", p.type || 0);
            setSetting("customRPCName", p.name || p.label);
            setSetting("customRPCDetails", p.details || "");
            setSetting("customRPCState", p.state || "");
            setSetting("customRPCLargeImg", p.largeImg || "");
            setSetting("customRPCLargeText", p.largeText || "");
            setSetting("customRPCSmallImg", p.smallImg || "");
            setSetting("customRPCSmallText", p.smallText || "");
            setSetting("customRPCBtn1Label", p.btn1Label || "");
            setSetting("customRPCBtn1Url", p.btn1Url || "");
            setSetting("customRPCBtn2Label", p.btn2Label || "");
            setSetting("customRPCBtn2Url", p.btn2Url || "");
            setSetting("customRPCPartyCur", p.partyCur || 0);
            setSetting("customRPCPartyMax", p.partyMax || 0);
            setSetting("customRPCStreamUrl", p.streamUrl || "");
            setSetting("customRPCAppId", p.appId || "");
            setSetting("customRPCTimerMode", p.timerMode || "elapsed");
            setSetting("customRPCCountdownMins", p.countdownMins || 30);
            customRPCState.startedAt = Date.now();
            if (!settings.customRPC) setSetting("customRPC", true);
            else customRPCQueue(0);
            haptic("IMPACT_LIGHT");
            reviewToast(reviewUI(), "Profile loaded", bcIcon(7683, "CircleCheckIcon"));
        };
        const deleteProfile = label => () => {
            const next = profiles.filter(p => p.label !== label);
            setSetting("customRPCProfiles", JSON.stringify(next));
            haptic("IMPACT_LIGHT");
            reviewToast(reviewUI(), "Profile removed", bcIcon(5978, "TrashIcon"));
        };
        const applyPreset = p => () => {
            setNameDraft(p[3]); setDetailsDraft(p[4]); setStateDraft(p[5]);
            setSetting("customRPCType", p[2]);
            setSetting("customRPCName", p[3]);
            setSetting("customRPCDetails", p[4]);
            setSetting("customRPCState", p[5]);
            customRPCState.startedAt = Date.now();
            if (!settings.customRPC) setSetting("customRPC", true);
            else customRPCQueue(0);
            haptic("IMPACT_LIGHT");
            reviewToast(reviewUI(), "Preset applied", bcIcon(7683, "CircleCheckIcon"));
        };
        const fixVisibility = (kind) => () => {
            try {
                if (kind === "game" && vis.us && vis.us.ShowCurrentGame && typeof vis.us.ShowCurrentGame.updateSetting === "function") {
                    vis.us.ShowCurrentGame.updateSetting(true);
                } else if (kind === "status" && vis.us && vis.us.StatusSetting && typeof vis.us.StatusSetting.updateSetting === "function") {
                    vis.us.StatusSetting.updateSetting("online");
                }
                later(() => { customRPCApply(); bump(n => n + 1); }, 150);
                haptic("IMPACT_LIGHT");
                reviewToast(reviewUI(), "Discord visibility updated", bcIcon(7683, "CircleCheckIcon"));
            } catch (e) { dlog("W", "customRPC", e); }
        };
        const renderInput = (key, val, onVal, placeholder, maxLen) => ui.TextInput ?
            el(ui.TextInput, {key, value:val, onChange:t => onVal(String(t || "")), placeholder, maxLength:maxLen || 128}) :
            RN.TextInput ? el(RN.TextInput, {key, value:val, onChangeText:onVal, placeholder, maxLength:maxLen || 128, style:{fontSize:14, padding:10}}) : null;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(7924, "GameControllerIcon"), "customRPC"),
            !vis.showGame ? el(Group, {key:"vis-game", title:tr("Visibility warning")},
                statusCard("vis-warn-g", "Discord's \"Share your detected activities\" setting is OFF. Others won't see Rich Presence until it's enabled.", {title:tr("Activity sharing is disabled"), IconComponent:bcIcon(8104, "WarningIcon")}),
                actionRow(ui, "fix-vis-g", "Enable Discord Activity Sharing", "Turns on ShowCurrentGame in Discord settings right now.", fixVisibility("game"), false)) : null,
            vis.invisible ? el(Group, {key:"vis-inv", title:tr("Visibility warning")},
                statusCard("vis-warn-s", "Your Discord status is Invisible. Discord hides all Rich Presence while Invisible.", {title:tr("Status is set to Invisible"), IconComponent:bcIcon(8104, "WarningIcon")}),
                actionRow(ui, "fix-vis-s", "Switch status to Online", "Sets your presence to Online so Rich Presence is visible.", fixVisibility("status"), false)) : null,
            el(RN.View, {key:"rpc-preview-card", style:{marginBottom:12, padding:14, borderRadius:14, backgroundColor:"#111214", borderWidth:1, borderColor:on ? "rgba(88,101,242,0.45)" : "rgba(255,255,255,0.08)", gap:10}},
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                        el(RN.View, {style:{width:8, height:8, borderRadius:4, backgroundColor:!condOk ? "#f23f43" : rpcType === 1 ? "#9146ff" : on ? "#23a55a" : "#747f8d"}}),
                        el(RN.Text, {style:{color:"#b5bac1", fontSize:12, fontWeight:"700", textTransform:"uppercase"}}, customRPCTypeTitle(rpcType))),
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                        condRuleOn || !condOk ? el(RN.View, {style:{paddingHorizontal:7, paddingVertical:2, borderRadius:8, backgroundColor:condOk ? "rgba(35,165,90,0.22)" : "rgba(242,63,67,0.2)"}},
                            el(RN.Text, {style:{color:condOk ? "#45d483" : "#f57376", fontSize:12, fontWeight:"700"}}, condOk ? tr("Rule active") : tr("Paused by rule"))) : null,
                        hasUnsaved ? el(RN.View, {style:{paddingHorizontal:7, paddingVertical:2, borderRadius:8, backgroundColor:"#f0b23229"}},
                            el(RN.Text, {style:{color:"#f0b232", fontSize:12, fontWeight:"700"}}, tr("Unsaved edits"))) : null)),
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:12}},
                    el(RN.View, {style:{width:64, height:64, position:"relative", alignItems:"center", justifyContent:"center"}},
                        lPreviewUri
                            ? el(RN.Image, {source:{uri:lPreviewUri}, style:{width:64, height:64, borderRadius:10, backgroundColor:"#2b2d31"}})
                            : el(RN.View, {style:{width:64, height:64, borderRadius:10, backgroundColor:"#2b2d31", alignItems:"center", justifyContent:"center"}},
                                el(bcIcon(rpcType === 1 ? 7966 : 7924, rpcType === 1 ? "PlayIcon" : "GameControllerIcon"), {size:"lg", color:"#dbdee1"})),
                        sPreviewUri ? el(RN.Image, {source:{uri:sPreviewUri}, style:{position:"absolute", right:-4, bottom:-4, width:24, height:24, borderRadius:12, borderWidth:2, borderColor:"#111214", backgroundColor:"#1e1f22"}}) : null),
                    el(RN.View, {style:{flex:1, gap:2}},
                        el(RN.Text, {numberOfLines:1, style:{color:"#f2f3f5", fontSize:15, fontWeight:"700"}}, effName),
                        effDetails ? el(RN.Text, {numberOfLines:1, style:{color:"#dbdee1", fontSize:13}}, effDetails) : null,
                        (effState || partyText) ? el(RN.Text, {numberOfLines:1, style:{color:"#b5bac1", fontSize:12}}, effState + partyText) : null,
                        timerPreview ? el(RN.Text, {numberOfLines:1, style:{color:rpcType === 1 ? "#c9cdfb" : "#23a55a", fontSize:12, fontWeight:"600"}}, timerPreview) : null)),
                effBtns.length ? el(RN.View, {style:{flexDirection:"row", gap:8}},
                    effBtns.map((lbl, idx) => el(RN.View, {key:"pbtn-" + idx, style:{flex:1, paddingVertical:6, paddingHorizontal:10, borderRadius:8, backgroundColor:"#2b2d31", alignItems:"center"}},
                        el(RN.Text, {numberOfLines:1, style:{color:"#f2f3f5", fontSize:12, fontWeight:"600"}}, lbl)))) : null),
            el(RN.View, {key:"rpc-tabs", style:{marginBottom:10}},
                bettercordSegmented({key:"rpc-tab-seg", value:rpcTab, onChange:v => setRpcTab(v), items:[
                    {value:"identity", label:tr("Identity & Text")},
                    {value:"media", label:tr("Images & Timer")},
                    {value:"buttons", label:tr("Buttons & Rules")}
                ]})),
            rpcTab === "buttons" && profiles.length ? el(Group, {key:"saved", title:tr("Saved profiles ({n})", {n:profiles.length})},
                Row ? profiles.map(p => el(Row, {key:"sp:" + p.label, label:p.label, subLabel:customRPCTypeTitle(p.type) + " \u00b7 " + (p.details || p.state || tr("Tap to apply")),
                    icon:rowIcon(7924, "GameControllerIcon"), onPress:loadProfile(p),
                    trailing:el(RN.Pressable || RN.TouchableOpacity || RN.View, {onPress:deleteProfile(p.label), style:{padding:6}}, el(bcIcon(5978, "TrashIcon"), {size:"sm"}))})) : null) : null,
            rpcTab === "identity" ? el(Group, {key:"presets", title:tr("Quick presets")},
                Row ? CUSTOM_RPC_PRESETS.map(p => el(Row, {key:"p:" + p[0], label:customRPCPresetTitle(p[0]), subLabel:tr(p[3]) + " \u2014 " + tr(p[4]), onPress:applyPreset(p)})) : null) : null,
            rpcTab === "identity" ? radioGroup(ui, "type", "Activity type", "customRPCType", on, [
                [0, "Playing", "Shows \"Playing <App name>\" on your profile."],
                [1, "Streaming", "Shows a purple \"Streaming <App name>\" status."],
                [2, "Listening", "Shows \"Listening to <App name>\" on your profile."],
                [3, "Watching", "Shows \"Watching <App name>\" on your profile."],
                [5, "Competing", "Shows \"Competing in <App name>\" on your profile."]
            ]) : null,
            rpcTab === "identity" ? el(Group, {key:"fields", title:tr("Core details")},
                (ui.TextInput || RN.TextInput) ? el(RN.View, {key:"inputs", style:{paddingHorizontal:14, paddingVertical:10, gap:8}},
                    renderInput("rpc-name", nameDraft, setNameDraft, tr("App name (e.g. Bettercord)")),
                    renderInput("rpc-details", detailsDraft, setDetailsDraft, tr("Details line (optional)")),
                    renderInput("rpc-state", stateDraft, setStateDraft, tr("State line (optional)")),
                    el(RN.ScrollView || RN.View, {key:"rpc-ph", horizontal:true, showsHorizontalScrollIndicator:false, contentContainerStyle:{flexDirection:"row", gap:6, paddingVertical:2}},
                        ["{time}", "{date}", "{day}", "{channel}", "{voice}", "{status}", "{guilds}", "{friends}", "{uptime}", "{username}"].map(tok =>
                            el(RN.Pressable || RN.TouchableOpacity || RN.View, {key:tok, accessibilityRole:"button",
                                onPress:() => { haptic("SELECTION"); setDetailsDraft(prev => prev ? (prev + " " + tok) : tok); },
                                style:{paddingHorizontal:9, paddingVertical:4, borderRadius:10, backgroundColor:"#2b2d31", borderWidth:1, borderColor:"rgba(255,255,255,0.1)"}},
                                el(RN.Text, {style:{color:"#c9cdfb", fontSize:12, fontWeight:"600"}}, tok)))),
                    Number(settings.customRPCType) === 1 ? renderInput("rpc-stream", streamUrlDraft, setStreamUrlDraft, tr("Twitch or YouTube URL (optional)"), 512) : null,
                    badStreamUrl ? el(RN.Text, {style:{fontSize:12, color:"#f0b232"}}, tr("Streaming badges require a twitch.tv or youtube.com URL; defaulting to twitch.tv if left invalid.")) : null) : null) : null,
            rpcTab === "media" ? el(Group, {key:"images", title:tr("Images (Gallery picker, https:// URL, or mp: key)")},
                Row ? el(Row, {key:"rpc-pick-l", label:tr("Pick Large image from device"),
                    subLabel:tr("Choose any PNG, JPG, WebP, or GIF from your gallery."), icon:rowIcon(6812, "ImageIcon"),
                    onPress:() => customRPCPickImage("large", url => {
                        setLargeImgDraft(url);
                        setSetting("customRPCLargeImg", url);
                        if (!enabled("customRPC")) setSetting("customRPC", true);
                        else customRPCQueue(50);
                    })}) : null,
                Row ? el(Row, {key:"rpc-pick-s", label:tr("Pick Small image from device"),
                    subLabel:tr("Optional corner badge image from your gallery."), icon:rowIcon(6812, "ImageIcon"),
                    onPress:() => customRPCPickImage("small", url => {
                        setSmallImgDraft(url);
                        setSetting("customRPCSmallImg", url);
                        if (!enabled("customRPC")) setSetting("customRPC", true);
                        else customRPCQueue(50);
                    })}) : null,
                Row ? el(Row, {key:"rpc-paste-l", label:tr("Paste Large image URL from clipboard"),
                    subLabel:tr("Fills the Large image field from your clipboard."), icon:rowIcon(5971, "CopyIcon"),
                    onPress:() => {
                        const clip = ui.clipboard || RN && RN.Clipboard;
                        if (!clip || typeof clip.getString !== "function") return;
                        Promise.resolve(clip.getString()).then(txt => {
                            const url = String(txt || "").trim();
                            if (!url) { reviewToast(ui, "Clipboard is empty", bcIcon(8104, "WarningIcon")); return; }
                            setLargeImgDraft(url);
                            setSetting("customRPCLargeImg", url);
                            if (!enabled("customRPC")) setSetting("customRPC", true);
                            else customRPCQueue(50);
                            reviewToast(ui, "Image URL pasted", bcIcon(7683, "CircleCheckIcon"));
                        }).catch(() => {});
                    }}) : null,
                Row ? el(Row, {key:"rpc-paste-s", label:tr("Paste Small image URL from clipboard"),
                    subLabel:tr("Fills the Small badge image field from your clipboard."), icon:rowIcon(5971, "CopyIcon"),
                    onPress:() => {
                        const clip = ui.clipboard || RN && RN.Clipboard;
                        if (!clip || typeof clip.getString !== "function") return;
                        Promise.resolve(clip.getString()).then(txt => {
                            const url = String(txt || "").trim();
                            if (!url) { reviewToast(ui, "Clipboard is empty", bcIcon(8104, "WarningIcon")); return; }
                            setSmallImgDraft(url);
                            setSetting("customRPCSmallImg", url);
                            if (!enabled("customRPC")) setSetting("customRPC", true);
                            else customRPCQueue(50);
                            reviewToast(ui, "Image URL pasted", bcIcon(7683, "CircleCheckIcon"));
                        }).catch(() => {});
                    }}) : null,
                Row && (largeImgDraft || smallImgDraft) ? el(Row, {key:"rpc-clear-imgs", label:tr("Clear Large & Small images"),
                    subLabel:tr("Removes custom image URLs cleanly."), icon:rowIcon(5978, "TrashIcon"),
                    onPress:() => {
                        setLargeImgDraft(""); setSmallImgDraft("");
                        setLargeTxtDraft(""); setSmallTxtDraft("");
                        setSetting("customRPCLargeImg", ""); setSetting("customRPCSmallImg", "");
                        setSetting("customRPCLargeText", ""); setSetting("customRPCSmallText", "");
                        haptic("SELECTION");
                        reviewToast(ui, "Rich Presence images cleared", bcIcon(7683, "CircleCheckIcon"));
                    }}) : null,
                (ui.TextInput || RN.TextInput) ? el(RN.View, {key:"img-in", style:{paddingHorizontal:14, paddingVertical:10, gap:8}},
                    renderInput("rpc-limg", largeImgDraft, setLargeImgDraft, tr("Large image URL (PNG/JPG/GIF)"), 512),
                    renderInput("rpc-ltxt", largeTxtDraft, setLargeTxtDraft, tr("Large image hover text (optional)")),
                    renderInput("rpc-simg", smallImgDraft, setSmallImgDraft, tr("Small badge image URL (optional)"), 512),
                    renderInput("rpc-stxt", smallTxtDraft, setSmallTxtDraft, tr("Small badge hover text (optional)")),
                    (() => {
                        const appId = customRPCAppIdValue(), lVal = (settings.customRPCLargeImg || "").trim(), sVal = (settings.customRPCSmallImg || "").trim();
                        const statusLine = (label, raw) => {
                            if (!raw) return null;
                            if (/^(?:file|content):\/\//i.test(raw)) return el(RN.Text, {key:label + "-err", style:{fontSize:12, color:"#f23f43"}},
                                tr("Local file paths can't be sent to Discord. Use Pick image from device or a public https:// URL."));
                            if (!/^https?:\/\//i.test(raw)) return null;
                            const k = appId + "|" + raw;
                            const st = customRPCResolveAsset(appId, raw) ? tr("{slot}: Resolved", {slot:label}) :
                                customRPCState.inflight.has(k) ? tr("{slot}: Resolving via Discord proxy\u2026", {slot:label}) :
                                customRPCState.errors.get(k) || tr("{slot}: Tap Save & apply to resolve", {slot:label});
                            return el(RN.Text, {key:label + "-st", style:{fontSize:12, color:"#949ba4"}}, st);
                        };
                        const nodes = [statusLine("Large", lVal), statusLine("Small", sVal)].filter(Boolean);
                        return nodes.length ? el(RN.View, {style:{gap:2}}, nodes) : null;
                    })()) : null) : null,
            rpcTab === "buttons" ? el(Group, {key:"buttons", title:tr("Clickable profile buttons (up to 2)")},
                (ui.TextInput || RN.TextInput) ? el(RN.View, {key:"btn-in", style:{paddingHorizontal:14, paddingVertical:10, gap:8}},
                    renderInput("rpc-b1l", b1LabelDraft, setB1LabelDraft, tr("Button 1 label (max 32 chars)"), 32),
                    renderInput("rpc-b1u", b1UrlDraft, setB1UrlDraft, tr("Button 1 https:// link"), 512),
                    btn1BadUrl ? el(RN.Text, {style:{fontSize:12, color:"#f23f43"}}, tr("Button 1 needs an https:// link to appear on your profile.")) : null,
                    renderInput("rpc-b2l", b2LabelDraft, setB2LabelDraft, tr("Button 2 label (optional)"), 32),
                    renderInput("rpc-b2u", b2UrlDraft, setB2UrlDraft, tr("Button 2 https:// link (optional)"), 512),
                    btn2BadUrl ? el(RN.Text, {style:{fontSize:12, color:"#f23f43"}}, tr("Button 2 needs an https:// link to appear on your profile.")) : null) : null) : null,
            rpcTab === "buttons" ? el(Group, {key:"party", title:tr("Party size & custom Application ID")},
                (ui.TextInput || RN.TextInput) ? el(RN.View, {key:"pty-in", style:{paddingHorizontal:14, paddingVertical:10, gap:8}},
                    renderInput("rpc-pcur", partyCurDraft, setPartyCurDraft, tr("Party current size (e.g. 1, leave blank for none)"), 4),
                    renderInput("rpc-pmax", partyMaxDraft, setPartyMaxDraft, tr("Party max size (e.g. 4)"), 4),
                    renderInput("rpc-appid", appIdDraft, setAppIdDraft, tr("Custom Application ID Snowflake (optional)"), 24)) : null) : null,
            rpcTab === "media" ? radioGroup(ui, "tmode", "Activity timer", "customRPCTimerMode", on, [
                ["elapsed", "Elapsed time", "Counts up from 00:00 while active."],
                ["countdown", "Countdown timer", "Counts down the minutes set below (shows time left)."],
                ["off", "No timer", "Hides the timestamp line completely."]
            ]) : null,
            rpcTab === "media" && settings.customRPCTimerMode === "elapsed" && Row ? el(Group, {key:"offset", title:tr("Elapsed timer offset")},
                el(Row, {key:"offH", label:tr("Backdate hours: {h}h", {h:settings.customRPCElapsedOffsetHours || 0}),
                    trailing:el(RN.View, {style:{flexDirection:"row", gap:6}},
                        el(RN.Pressable || RN.View, {onPress:() => on && setSetting("customRPCElapsedOffsetHours", Math.max(0, (settings.customRPCElapsedOffsetHours || 0) - 1)), style:{paddingHorizontal:10, paddingVertical:4, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#fff", fontWeight:"700"}}, "-1h")),
                        el(RN.Pressable || RN.View, {onPress:() => on && setSetting("customRPCElapsedOffsetHours", Math.min(999, (settings.customRPCElapsedOffsetHours || 0) + 1)), style:{paddingHorizontal:10, paddingVertical:4, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#fff", fontWeight:"700"}}, "+1h")))}),
                el(Row, {key:"offM", label:tr("Backdate minutes: {m}m", {m:settings.customRPCElapsedOffsetMins || 0}),
                    trailing:el(RN.View, {style:{flexDirection:"row", gap:6}},
                        el(RN.Pressable || RN.View, {onPress:() => on && setSetting("customRPCElapsedOffsetMins", Math.max(0, (settings.customRPCElapsedOffsetMins || 0) - 5)), style:{paddingHorizontal:10, paddingVertical:4, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#fff", fontWeight:"700"}}, "-5m")),
                        el(RN.Pressable || RN.View, {onPress:() => on && setSetting("customRPCElapsedOffsetMins", Math.min(55, (settings.customRPCElapsedOffsetMins || 0) + 5)), style:{paddingHorizontal:10, paddingVertical:4, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#fff", fontWeight:"700"}}, "+5m")))})) : null,
            rpcTab === "media" && settings.customRPCTimerMode === "countdown" && (ui.TextInput || RN.TextInput) ? el(Group, {key:"cd", title:tr("Countdown minutes")},
                el(RN.View, {key:"cd-in", style:{paddingHorizontal:14, paddingVertical:10}},
                    renderInput("rpc-cd", countdownDraft, setCountdownDraft, tr("Minutes (1-1440, e.g. 30)"), 4))) : null,
            rpcTab === "buttons" ? radioGroup(ui, "cond", "Conditional Auto-Apply", "customRPCCondMode", on, [
                ["always", "Always active", "Shows whenever Custom Rich Presence is enabled."],
                ["schedule", "Time window schedule", "Only activates between the chosen start and end hours."],
                ["status", "Discord status filter", "Only activates while your status matches your selection."]
            ]) : null,
            rpcTab === "buttons" && settings.customRPCCondMode === "schedule" && Row ? el(Group, {key:"sched", title:tr("Schedule hours (24h)")},
                el(Row, {key:"sh", label:tr("Start hour: {h}:00", {h:settings.customRPCCondStartHour || 0}),
                    trailing:el(RN.View, {style:{flexDirection:"row", gap:6}},
                        el(RN.Pressable || RN.View, {onPress:() => on && setSetting("customRPCCondStartHour", ((settings.customRPCCondStartHour || 0) + 23) % 24), style:{paddingHorizontal:10, paddingVertical:4, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#fff", fontWeight:"700"}}, "-")),
                        el(RN.Pressable || RN.View, {onPress:() => on && setSetting("customRPCCondStartHour", ((settings.customRPCCondStartHour || 0) + 1) % 24), style:{paddingHorizontal:10, paddingVertical:4, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#fff", fontWeight:"700"}}, "+")))}),
                el(Row, {key:"eh", label:tr("End hour: {h}:00", {h:settings.customRPCCondEndHour || 0}),
                    trailing:el(RN.View, {style:{flexDirection:"row", gap:6}},
                        el(RN.Pressable || RN.View, {onPress:() => on && setSetting("customRPCCondEndHour", ((settings.customRPCCondEndHour || 0) + 23) % 24), style:{paddingHorizontal:10, paddingVertical:4, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#fff", fontWeight:"700"}}, "-")),
                        el(RN.Pressable || RN.View, {onPress:() => on && setSetting("customRPCCondEndHour", ((settings.customRPCCondEndHour || 0) + 1) % 24), style:{paddingHorizontal:10, paddingVertical:4, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#fff", fontWeight:"700"}}, "+")))})) : null,
            rpcTab === "buttons" && settings.customRPCCondMode === "status" ? el(Group, {key:"smask", title:tr("Active statuses")},
                ["online", "idle", "dnd", "invisible"].map(st => {
                    const list = String(settings.customRPCCondStatusMask || "online,idle,dnd").split(",").map(x => x.trim()).filter(Boolean);
                    const has = list.includes(st);
                    return ui.TableSwitchRow ? el(ui.TableSwitchRow, {key:"smask-" + st, label:st.toUpperCase(),
                        subLabel:tr("Allow Custom RPC while {s}", {s:st}), value:has, disabled:!on,
                        onValueChange:v => {
                            const next = v ? Array.from(new Set(list.concat([st]))) : list.filter(x => x !== st);
                            setSetting("customRPCCondStatusMask", next.join(","));
                        }}) : null;
                })) : null,
            rpcTab === "buttons" ? el(Group, {key:"opts", title:tr("Behavior")},
                switchRow(ui.TableSwitchRow, "customRPCYieldReal", "Pause while playing or listening", "Automatically hides Custom RPC when Spotify or a real game activity is active.", rowIcon(13561, "HeadphonesIcon")),
                switchRow(ui.TableSwitchRow, "customRPCAutoMedia", "Auto-detect Listening/Watching media", "Adapts RPC type and text to active Spotify/media playback when detected.", rowIcon(7966, "PlayIcon"))) : null,
            el(Group, {key:"act", title:tr("Apply & save")},
                actionRow(ui, "save-rpc", "Save & apply presence", "Updates your live Discord profile activity immediately.", saveFields, false),
                hasUnsaved ? actionRow(ui, "discard-rpc", "Discard unsaved edits", "Reverts edits back to the currently applied Rich Presence.", discardFields, false) : null,
                actionRow(ui, "save-prof", "Save or update profile", "Saves these fields under Saved profiles (overwrites matching name).", saveProfile, false),
                rpcTab === "buttons" ? actionRow(ui, "exp-rpc", "Export RPC JSON", "Copies the current Rich Presence setup as shareable JSON.", exportRpcJson, false) : null,
                rpcTab === "buttons" ? actionRow(ui, "imp-rpc", "Import RPC JSON from clipboard", "Loads an exported Rich Presence JSON from your clipboard.", importRpcJson, false) : null,
                actionRow(ui, "reset-timer", "Restart timer", "Resets elapsed/countdown timer from now and re-sends presence.", () => {
                    customRPCState.startedAt = Date.now();
                    customRPCApply();
                    haptic("IMPACT_LIGHT");
                    reviewToast(reviewUI(), "Rich Presence timer reset", bcIcon(7683, "CircleCheckIcon"));
                }, !on),
                actionRow(ui, "clear-rpc", "Pause & clear presence", "Turns off Custom RPC and removes your profile activity right now.", () => {
                    setSetting("customRPC", false);
                    customRPCApply();
                    haptic("IMPACT_LIGHT");
                    reviewToast(reviewUI(), "Rich Presence cleared", bcIcon(7683, "CircleCheckIcon"));
                }, !on)),
            footnote("note", "Supports {time}, {date}, {day}, {year}, {uptime}, {status}, {voice}, {guilds}, {friends}, {username}, {channel}, and {platform} placeholders. External image URLs resolve via Discord's external-assets proxy.")
        ].filter(Boolean));
    }

    // 46. Quick Text Macros & Discord Timestamps (textMacros): expands built-in emoticons, /ts timestamps & custom macros via #7598.
    // Protects fenced code blocks, inline code spans, and URLs so code snippets are never corrupted.
    const TEXT_MACROS_BUILTIN = {
        "/shrug":"\u00af\\_(\u30c4)_/\u00af",
        "/tableflip":"(\u256f\u00b0\u25a1\u00b0)\u256f\ufe35 \u253b\u2501\u253b",
        "/flip":"(\u256f\u00b0\u25a1\u00b0)\u256f\ufe35 \u253b\u2501\u253b",
        "/unflip":"\u252c\u2500\u252c\u30ce( \u00ba _ \u00ba\u30ce)",
        "/lenny":"( \u0361\u00b0 \u035c\u0296 \u0361\u00b0)",
        "/disapprove":"\u0ca0_\u0ca0",
        "/sparkle":"\u2728",
        "/heart":"\u2764\ufe0f"
    };
    function textMacrosParseCustom() {
        const raw = settings.textMacrosCustom || "", out = [];
        const lines = raw.split(/\r?\n/);
        for (let i = 0; i < lines.length; i++) {
            const line = lines[i].trim();
            if (!line || line[0] === "#") continue;
            const eq = line.indexOf("=");
            if (eq <= 0) continue;
            const trigger = line.slice(0, eq).trim(), replacement = line.slice(eq + 1).trim();
            if (trigger && replacement) out.push([trigger, replacement]);
        }
        return out;
    }
    const textMacroReCache = new Map();
    function textMacrosExpand(text) {
        if (typeof text !== "string" || !text) return text;
        const masks = [];
        let out = text.replace(/```[\s\S]*?```|`[^`\n]+`|https?:\/\/\S+/g, m => {
            const idx = masks.push(m) - 1;
            return "\uE000BC_MASK_" + idx + "\uE001";
        });
        if (settings.textMacrosTimestamps && out.indexOf("/ts") >= 0) {
            out = out.replace(/(^|\s)\/ts(?:\s+(\d{4}-\d{2}-\d{2}\s+\d{1,2}:\d{2}|[+-]\d+[smhd]|\d{1,2}:\d{2})(?::([tTdDfFR]))?)?(?=$|\s|[.,!?])/g, (full, lead, spec, fmt) => {
                const nowMs = Date.now();
                if (!spec) return lead + "<t:" + Math.floor(nowMs / 1000) + ":R>";
                const fullDate = spec.match(/^(\d{4})-(\d{2})-(\d{2})\s+(\d{1,2}):(\d{2})$/);
                if (fullDate) {
                    const dt = new Date(parseInt(fullDate[1], 10), parseInt(fullDate[2], 10) - 1, parseInt(fullDate[3], 10), parseInt(fullDate[4], 10), parseInt(fullDate[5], 10), 0, 0);
                    if (Number.isFinite(dt.getTime())) return lead + "<t:" + Math.floor(dt.getTime() / 1000) + ":" + (fmt || "F") + ">";
                }
                const rel = spec.match(/^([+-])(\d+)([smhd])$/);
                if (rel) {
                    const sign = rel[1] === "-" ? -1 : 1, amount = parseInt(rel[2], 10);
                    const unit = rel[3] === "s" ? 1 : rel[3] === "m" ? 60 : rel[3] === "h" ? 3600 : 86400;
                    const sec = Math.floor(nowMs / 1000) + sign * amount * unit;
                    return lead + "<t:" + sec + ":" + (fmt || "R") + ">";
                }
                const clock = spec.match(/^(\d{1,2}):(\d{2})$/);
                if (clock) {
                    const hh = parseInt(clock[1], 10), mm = parseInt(clock[2], 10);
                    if (hh >= 0 && hh <= 23 && mm >= 0 && mm <= 59) {
                        const d = new Date(nowMs);
                        d.setHours(hh, mm, 0, 0);
                        return lead + "<t:" + Math.floor(d.getTime() / 1000) + ":" + (fmt || "t") + ">";
                    }
                }
                return full;
            });
        }
        if (settings.textMacrosBuiltin && out.indexOf("/") >= 0) {
            out = out.replace(/(^|\s)(\/(?:shrug|tableflip|flip|unflip|lenny|disapprove|sparkle|heart))(?=$|\s|[.,!?])/gi, (full, lead, cmd) => {
                const rep = TEXT_MACROS_BUILTIN[cmd.toLowerCase()];
                return rep ? lead + rep : full;
            });
        }
        const custom = textMacrosParseCustom();
        for (let i = 0; i < custom.length; i++) {
            const trig = custom[i][0], rep = custom[i][1];
            if (out.indexOf(trig) < 0) continue;
            let re = textMacroReCache.get(trig);
            if (!re) {
                const esc = trig.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
                re = new RegExp("(^|\\s)" + esc + "(?=$|\\s|[.,!?])", "g");
                if (textMacroReCache.size > 64) textMacroReCache.clear();
                textMacroReCache.set(trig, re);
            }
            out = out.replace(re, (_, lead) => lead + rep);
        }
        if (masks.length) out = out.replace(/\uE000BC_MASK_(\d+)\uE001/g, (_, idx) => masks[Number(idx)] || "");
        return out;
    }
    function textMacrosSend(orig, self, args) {
        const message = args[1];
        if (!enabled("textMacros") || !message || typeof message.content !== "string" || !message.content.trim()) return orig.apply(self, args);
        const expanded = textMacrosExpand(message.content);
        if (expanded === message.content) return orig.apply(self, args);
        patchHit("textMacros");
        const next = Array.from(args);
        next[1] = cloneRecord(message, {content:expanded});
        return orig.apply(self, next);
    }
    function TextMacrosSettings() {
        useSettings("textMacros");
        useLanguage();
        const [draft, setDraft] = React.useState(settings.textMacrosCustom || "");
        React.useEffect(() => { setDraft(settings.textMacrosCustom || ""); }, [settings.textMacrosCustom]);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("textMacros"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const customCount = textMacrosParseCustom().length;
        const saveMacros = () => {
            setSetting("textMacrosCustom", draft);
            haptic("IMPACT_LIGHT");
            reviewToast(reviewUI(), "Macros saved", bcIcon(7683, "CircleCheckIcon"));
        };
        const macroInput = ui.TextInput ?
            el(ui.TextInput, {value:draft, onChange:t => setDraft(String(t || "")), placeholder:tr("/brb=Be right back!\n!gg=Good game everyone"), multiline:true, maxLength:4000}) :
            RN.TextInput ? el(RN.TextInput, {value:draft, onChangeText:setDraft, placeholder:tr("/brb=Be right back!\n!gg=Good game everyone"), multiline:true, maxLength:4000, style:{minHeight:88, fontSize:14, padding:10}}) : null;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(11534, "KeyboardIcon"), "textMacros"),
            el(Group, {key:"opts", title:tr("Built-in macros")},
                switchRow(Switch, "textMacrosBuiltin", "Built-in emoticons", "Expands /shrug, /tableflip, /unflip, /lenny and /disapprove when sending.", rowIcon(15177, "ChatSmileIcon")),
                switchRow(Switch, "textMacrosTimestamps", "Dynamic /ts timestamps", "Expands /ts, /ts +30m, /ts +2h and /ts 18:30 into live Discord timestamps.", rowIcon(5980, "ClockIcon"))),
            el(Group, {key:"custom", title:tr("Custom macros (trigger=replacement)")},
                macroInput ? el(RN.View, {key:"input", style:{paddingHorizontal:14, paddingVertical:10}}, macroInput) : null,
                actionRow(ui, "save-macros", "Save custom macros", pl(customCount, "{n} custom macro active", "{n} custom macros active"), saveMacros, false)),
            footnote("note", "Add one trigger=replacement pair per line. Macros expand automatically on send.")
        ].filter(Boolean));
    }

    // 47. Auto-Mute / Auto-Deafen on Voice Join (autoVoiceMute): #584 + #5883 + #2014 + #4855 + #4906.
    const autoVoiceMuteState = {subscribed:false, prevChannelId:null};
    function autoVoiceMuteLocalCh() {
        const selStore = inspectedExport(5147, "default");
        return (selStore && typeof selStore.getVoiceChannelId === "function" ? selStore.getVoiceChannelId() : null) || null;
    }
    function autoVoiceMuteTrigger(nextCh) {
        const wasInVoice = !!autoVoiceMuteState.prevChannelId;
        autoVoiceMuteState.prevChannelId = nextCh || null;
        if (wasInVoice || !nextCh || !enabled("autoVoiceMute")) return;
        if (settings.autoVoiceMuteServersOnly) {
            const chStore = inspectedExport(5093, "default");
            const ch = chStore && typeof chStore.getChannel === "function" ? chStore.getChannel(nextCh) : null;
            if (!ch || !ch.guild_id) return;
        }
        const targetCh = nextCh;
        later(() => {
            if (!enabled("autoVoiceMute") || autoVoiceMuteState.prevChannelId !== targetCh) return;
            try {
                const media = inspectedExport(2137, "default");
                const audio = inspectedExport(5602, "default");
                if (!media || !audio) return;
                if (settings.autoVoiceMuteDeaf && typeof media.isSelfDeaf === "function" && !media.isSelfDeaf() && typeof audio.toggleSelfDeaf === "function") {
                    audio.toggleSelfDeaf({});
                    patchHit("autoVoiceMute");
                } else if (settings.autoVoiceMuteMic && typeof media.isSelfMute === "function" && !media.isSelfMute() && typeof audio.toggleSelfMute === "function") {
                    audio.toggleSelfMute({playSoundEffect:false});
                    patchHit("autoVoiceMute");
                }
            } catch (err) { dlog("W", "autoVoiceMute", err); }
        }, 350);
    }
    function autoVoiceMuteInit(d) {
        if (autoVoiceMuteState.subscribed || !d || typeof d.subscribe !== "function") return;
        autoVoiceMuteState.subscribed = true;
        autoVoiceMuteState.prevChannelId = null;
        const syncLocal = () => { autoVoiceMuteState.prevChannelId = autoVoiceMuteLocalCh(); };
        const clearLocal = () => { autoVoiceMuteState.prevChannelId = null; };
        const onSelect = ev => {
            try { autoVoiceMuteTrigger(ev && ev.channelId ? ev.channelId : null); } catch (e) { dlog("W", "autoVoiceMute", e); }
        };
        const onVoiceUpdates = ev => {
            try {
                const states = ev && Array.isArray(ev.voiceStates) ? ev.voiceStates : null;
                if (!states || !states.length) return;
                const uStore = inspectedExport(1389, "default");
                const me = uStore && typeof uStore.getCurrentUser === "function" ? uStore.getCurrentUser() : null;
                const myId = me && me.id;
                if (!myId) return;
                const localCh = autoVoiceMuteLocalCh();
                for (let i = 0; i < states.length; i++) {
                    const vs = states[i];
                    if (!vs || vs.userId !== myId) continue;
                    const nextCh = vs.channelId || null;
                    // Ignore voice state broadcasts from other devices (e.g. desktop PC) when this phone isn't in that channel.
                    if (!localCh) { autoVoiceMuteState.prevChannelId = null; break; }
                    if (nextCh === localCh) autoVoiceMuteTrigger(nextCh);
                    break;
                }
            } catch (e) { dlog("W", "autoVoiceMute", e); }
        };
        try {
            d.subscribe("VOICE_CHANNEL_SELECT", onSelect);
            d.subscribe("VOICE_STATE_UPDATES", onVoiceUpdates);
            d.subscribe("CONNECTION_OPEN", syncLocal);
            d.subscribe("LOGOUT", clearLocal);
        } catch (e) { dlog("W", "autoVoiceMute", e); }
    }
    function AutoVoiceMuteSettings() {
        useSettings("autoVoiceMute");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("autoVoiceMute"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(12665, "MicrophoneIcon"), "autoVoiceMute"),
            el(Group, {key:"opts", title:tr("On voice join")},
                switchRow(Switch, "autoVoiceMuteMic", "Mute microphone on join", "Automatically mutes your mic whenever you enter a call.", rowIcon(12665, "MicrophoneIcon")),
                switchRow(Switch, "autoVoiceMuteDeaf", "Deafen on join", "Automatically deafens audio and mic when joining a call.", rowIcon(9322, "HeadphonesSlashIcon")),
                switchRow(Switch, "autoVoiceMuteServersOnly", "Servers only (skip DMs)", "Only auto-mutes in server voice channels; leaves DM calls untouched.", rowIcon(10799, "ServerIcon"))),
            footnote("note", "Only triggers on fresh voice joins and never fights manual unmuting mid-call.")
        ].filter(Boolean));
    }

    // 48. Voice Channel Join & Leave Alerts (voiceLogger): #584 + #5662 + #4906 + #1392.
    const voiceLoggerState = {subscribed:false, myChannelId:null, members:new Set(), log:[]};
    function voiceLoggerSeed(chId) {
        voiceLoggerState.myChannelId = chId || null;
        voiceLoggerState.members.clear();
        if (!chId) return;
        try {
            const vsStore = inspectedExport(5445, "default");
            const map = vsStore && typeof vsStore.getVoiceStatesForChannel === "function" ? vsStore.getVoiceStatesForChannel(chId) : null;
            if (map && typeof map === "object") {
                const keys = Object.keys(map);
                for (let i = 0; i < keys.length; i++) {
                    const st = map[keys[i]];
                    if (st && st.userId) voiceLoggerState.members.add(st.userId);
                    else if (keys[i]) voiceLoggerState.members.add(keys[i]);
                }
            }
        } catch (_) { void _; }
    }
    function voiceLoggerInit(d) {
        if (voiceLoggerState.subscribed || !d || typeof d.subscribe !== "function") return;
        voiceLoggerState.subscribed = true;
        const reset = () => { voiceLoggerState.myChannelId = null; voiceLoggerState.members.clear(); };
        const onSelect = ev => {
            try { voiceLoggerSeed(ev && ev.channelId ? ev.channelId : null); } catch (_) { void _; }
        };
        const onVoiceUpdates = ev => {
            try {
                const states = ev && Array.isArray(ev.voiceStates) ? ev.voiceStates : null;
                if (!states || !states.length) return;
                const uStore = inspectedExport(1389, "default");
                const selStore = inspectedExport(5147, "default");
                const me = uStore && typeof uStore.getCurrentUser === "function" ? uStore.getCurrentUser() : null;
                const myId = me && me.id;
                const currentCh = (selStore && typeof selStore.getVoiceChannelId === "function" ? selStore.getVoiceChannelId() : null) || null;
                if (currentCh !== voiceLoggerState.myChannelId) {
                    voiceLoggerSeed(currentCh);
                    return;
                }
                if (!currentCh) return;
                const active = enabled("voiceLogger");
                const chStore = active ? inspectedExport(5093, "default") : null;
                const ch = chStore && typeof chStore.getChannel === "function" ? chStore.getChannel(currentCh) : null;
                const chName = (ch && ch.name) || tr("Voice call");
                for (let i = 0; i < states.length; i++) {
                    const vs = states[i];
                    if (!vs || !vs.userId || vs.userId === myId) continue;
                    const wasHere = voiceLoggerState.members.has(vs.userId);
                    const isHere = vs.channelId === currentCh;
                    if (wasHere === isHere) continue;
                    let action = "";
                    if (isHere) { voiceLoggerState.members.add(vs.userId); action = "joined"; }
                    else { voiceLoggerState.members.delete(vs.userId); action = vs.channelId ? "moved" : "left"; }
                    if (!active) continue;
                    const u = uStore && typeof uStore.getUser === "function" ? uStore.getUser(vs.userId) : null;
                    const name = (u && (u.globalName || u.username)) || ("User " + String(vs.userId).slice(-4));
                    voiceLoggerState.log.unshift({time:Date.now(), userId:vs.userId, name, action, channelName:chName});
                    if (voiceLoggerState.log.length > 50) voiceLoggerState.log.length = 50;
                    patchHit("voiceLogger");
                    notify("voiceLogger");
                    if (settings.voiceLoggerToast) {
                        const msg = action === "joined" ? tr("{name} joined the call", {name}) :
                            action === "moved" ? tr("{name} moved to another channel", {name}) : tr("{name} left the call", {name});
                        reviewToast(reviewUI(), msg, bcIcon(6826, "VoiceNormalIcon"));
                    }
                }
            } catch (e) { dlog("W", "voiceLogger", e); }
        };
        try {
            d.subscribe("VOICE_CHANNEL_SELECT", onSelect);
            d.subscribe("VOICE_STATE_UPDATES", onVoiceUpdates);
            d.subscribe("CONNECTION_OPEN", reset);
            d.subscribe("LOGOUT", reset);
        } catch (e) { dlog("W", "voiceLogger", e); }
    }
    function VoiceLoggerSettings() {
        useSettings("voiceLogger");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("voiceLogger"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Switch = ui.TableSwitchRow;
        const items = voiceLoggerState.log;
        const clearLog = () => {
            voiceLoggerState.log.length = 0;
            haptic("IMPACT_LIGHT");
            notify("voiceLogger");
            reviewToast(reviewUI(), "Voice log cleared", bcIcon(7683, "CircleCheckIcon"));
        };
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(6826, "VoiceNormalIcon"), "voiceLogger"),
            el(Group, {key:"opts", title:tr("Alerts")},
                switchRow(Switch, "voiceLoggerToast", "Show join & leave toasts", "Displays a clean in-app toast when someone enters or leaves your call.", rowIcon(6826, "VoiceNormalIcon"))),
            el(Group, {key:"log", title:tr("Voice Activity Log ({n})", {n:items.length})},
                Row && items.length ? items.slice(0, 50).map((it, idx) => {
                    const clock = new Date(it.time).toTimeString().slice(0, 8);
                    const label = it.action === "joined" ? tr("{name} joined the call", {name:it.name}) :
                        it.action === "moved" ? tr("{name} moved to another channel", {name:it.name}) : tr("{name} left the call", {name:it.name});
                    return el(Row, {key:"vl:" + idx, label, subLabel:clock + " \u00b7 " + it.channelName, icon:rowIcon(6826, "VoiceNormalIcon")});
                }) : Row ? el(Row, {key:"empty", label:tr("No voice activity recorded yet"), subLabel:tr("Join a voice channel to record member joins, leaves and moves.")}) : null,
                items.length ? actionRow(ui, "clear-vl", "Clear voice log", pl(items.length, "{n} event stored", "{n} events stored"), clearLog, false) : null),
            footnote("note", "Keeps the last 50 join, leave and move events for your active voice channel locally in memory.")
        ].filter(Boolean));
    }

    // 49. Force Krisp Fullband Noise Cancellation (forceKrisp): hooks #15401 hasPerformanceForKrispFullband -> true.
    function forceKrispHook(orig, self, args) {
        if (enabled("forceKrisp")) { patchHit("forceKrisp"); return true; }
        return orig.apply(self, args);
    }

    // 50. Custom In-App Branding (inAppBranding): customizes Bettercord's Settings section, Hub wordmark & composer placeholder.
    function inAppBrandingComposerProps(props) {
        if (!enabled("inAppBranding") || !props || typeof props !== "object") return props;
        const ph = (settings.inAppBrandingComposer || "").trim();
        if (!ph || typeof props.placeholder !== "string" || props.placeholder === ph) return props;
        patchHit("inAppBranding");
        return cloneRecord(props, {placeholder:ph});
    }
    function InAppBrandingSettings() {
        useSettings("inAppBranding");
        useLanguage();
        const [nameDraft, setNameDraft] = React.useState(settings.inAppBrandingName || "Bettercord");
        const [subDraft, setSubDraft] = React.useState(settings.inAppBrandingSub || "");
        const [compDraft, setCompDraft] = React.useState(settings.inAppBrandingComposer || "");
        React.useEffect(() => {
            setNameDraft(settings.inAppBrandingName || "Bettercord");
            setSubDraft(settings.inAppBrandingSub || "");
            setCompDraft(settings.inAppBrandingComposer || "");
        }, [settings.inAppBrandingName, settings.inAppBrandingSub, settings.inAppBrandingComposer]);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("inAppBranding"), Group = ui.TableRowGroup || RN.View;
        const renderInput = (key, val, onVal, placeholder, maxLen) => ui.TextInput ?
            el(ui.TextInput, {key, value:val, onChange:t => onVal(String(t || "")), placeholder, maxLength:maxLen || 80}) :
            RN.TextInput ? el(RN.TextInput, {key, value:val, onChangeText:onVal, placeholder, maxLength:maxLen || 80, style:{fontSize:14, padding:10}}) : null;
        const saveBrand = () => {
            const cleanName = nameDraft.trim() || "Bettercord";
            setNameDraft(cleanName);
            setSetting("inAppBrandingName", cleanName);
            setSetting("inAppBrandingSub", subDraft.trim());
            setSetting("inAppBrandingComposer", compDraft.trim());
            haptic("IMPACT_LIGHT");
            reviewToast(reviewUI(), "In-app branding saved", bcIcon(7683, "CircleCheckIcon"));
        };
        return settingsBody(ui, [
            el(ReloadBanner, {key:"reload"}),
            on ? null : offCard("status", bcIcon(17445, "PaintPaletteIcon"), "inAppBranding"),
            statusCard("prev", (settings.inAppBrandingSub || "").trim() || tr("Settings & Hub custom wordmark"), {title:inAppBrandLabel() + " " + revision, IconComponent:bcIcon(17445, "PaintPaletteIcon"), accent:on}),
            el(Group, {key:"fields", title:tr("Custom text")},
                (ui.TextInput || RN.TextInput) ? el(RN.View, {key:"in", style:{paddingHorizontal:14, paddingVertical:10, gap:8}},
                    renderInput("br-name", nameDraft, setNameDraft, tr("Brand name (default: Bettercord)"), 40),
                    renderInput("br-sub", subDraft, setSubDraft, tr("Hub subtitle (optional)"), 80),
                    renderInput("br-comp", compDraft, setCompDraft, tr("Chat input placeholder (leave blank for default)"), 80)) : null,
                actionRow(ui, "save-brand", "Save in-app branding", "Applies live across Bettercord Settings, Hub, and chat composer.", saveBrand, false)),
            footnote("note", "Changes apply locally without re-patching. For app icon, app name, package name, and notification accent color, use Morphe's Custom branding patch.")
        ].filter(Boolean));
    }

    // 51. Custom Status Presets (statusPresets): 1-tap saved custom statuses via #11098 (setCustomStatus) & #4831 (StatusSetting).
    const STATUS_PRESETS_DEFAULTS = [
        {label:"Gaming", emoji:"\uD83C\uDFAE", text:"In a game, might reply slow", presence:"dnd", clearAfter:"HOURS_4"},
        {label:"Busy", emoji:"\uD83D\uDD25", text:"Focused — ping if urgent", presence:"dnd", clearAfter:"HOURS_1"},
        {label:"Listening", emoji:"\uD83C\uDFA7", text:"Vibing to music", presence:"online", clearAfter:"DONT_CLEAR"},
        {label:"Sleeping", emoji:"\uD83D\uDCA4", text:"Asleep, back tomorrow", presence:"idle", clearAfter:"TODAY"}
    ];
    function statusPresetsParse() {
        try {
            const arr = settings.statusPresetsList ? JSON.parse(settings.statusPresetsList) : [];
            return Array.isArray(arr) ? arr.filter(x => x && typeof x.label === "string" && x.label.trim()).slice(0, 20) : [];
        } catch (_) { return []; }
    }
    function statusPresetsApply(preset) {
        const ui = reviewUI();
        try {
            const setCS = inspectedExport(14830, "default");
            const cav = inspectedExport(14827, "ClearAfterValues");
            const us = inspectedExport(5068);
            if (typeof setCS === "function") {
                const clearKey = preset && preset.clearAfter ? String(preset.clearAfter) : "DONT_CLEAR";
                const resolvedClear = cav && owns(cav, clearKey) ? cav[clearKey] :
                    cav && owns(cav, "DONT_CLEAR") ? cav.DONT_CLEAR : clearKey;
                const payload = {
                    text:preset ? String(preset.text || "") : "",
                    emojiInfo:preset && preset.emoji ? {name:String(preset.emoji), id:null} : null,
                    clearAfter:resolvedClear
                };
                setCS(payload);
            }
            if (preset && preset.presence && us && us.StatusSetting && typeof us.StatusSetting.updateSetting === "function") {
                us.StatusSetting.updateSetting(preset.presence);
            }
            patchHit("statusPresets");
            haptic("IMPACT_LIGHT");
            reviewToast(ui, preset ? tr("Status set: {name}", {name:preset.label}) : tr("Custom status cleared"), bcIcon(7683, "CircleCheckIcon"));
        } catch (e) { dlog("W", "statusPresets", e); reviewToast(ui, "Could not update status", bcIcon(8104, "WarningIcon")); }
    }
    function StatusPresetsSettings() {
        useSettings("statusPresets");
        useLanguage();
        const [labelDraft, setLabelDraft] = React.useState("");
        const [emojiDraft, setEmojiDraft] = React.useState("");
        const [textDraft, setTextDraft] = React.useState("");
        const [presDraft, setPresDraft] = React.useState("online");
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("statusPresets"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const saved = statusPresetsParse();
        const renderInput = (key, val, onVal, placeholder, maxLen) => ui.TextInput ?
            el(ui.TextInput, {key, value:val, onChange:t => onVal(String(t || "")), placeholder, maxLength:maxLen || 128}) :
            RN.TextInput ? el(RN.TextInput, {key, value:val, onChangeText:onVal, placeholder, maxLength:maxLen || 128, style:{fontSize:14, padding:10}}) : null;
        const addPreset = () => {
            const cleanText = textDraft.trim();
            const cleanLabel = labelDraft.trim() || cleanText.slice(0, 24);
            if (!cleanLabel) { reviewToast(ui, "Enter a preset name or status text", bcIcon(8104, "WarningIcon")); return; }
            const next = saved.filter(p => p.label !== cleanLabel).slice(0, 19);
            next.unshift({label:cleanLabel, emoji:emojiDraft.trim().slice(0, 8), text:cleanText, presence:presDraft, clearAfter:"DONT_CLEAR"});
            setSetting("statusPresetsList", JSON.stringify(next));
            setLabelDraft(""); setEmojiDraft(""); setTextDraft("");
            haptic("IMPACT_LIGHT");
            reviewToast(ui, "Status preset saved", bcIcon(7683, "CircleCheckIcon"));
        };
        const delPreset = label => () => {
            setSetting("statusPresetsList", JSON.stringify(saved.filter(p => p.label !== label)));
            haptic("IMPACT_LIGHT");
        };
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(15177, "ChatSmileIcon"), "statusPresets"),
            el(Group, {key:"quick", title:tr("Built-in status presets")},
                Row ? STATUS_PRESETS_DEFAULTS.map(p => el(Row, {key:"d:" + p.label, label:(p.emoji ? p.emoji + " " : "") + p.label, subLabel:p.text + " \u00b7 " + p.presence, onPress:() => statusPresetsApply(p)})) : null,
                actionRow(ui, "clear-st", "Clear custom status", "Removes your current custom status text and emoji.", () => statusPresetsApply(null), false)),
            saved.length ? el(Group, {key:"mine", title:tr("Your saved presets ({n})", {n:saved.length})},
                Row ? saved.map(p => el(Row, {key:"m:" + p.label, label:(p.emoji ? p.emoji + " " : "") + p.label, subLabel:(p.text || tr("No text")) + " \u00b7 " + (p.presence || "online"),
                    onPress:() => statusPresetsApply(p),
                    trailing:el(Press, {onPress:delPreset(p.label), style:{padding:6}}, el(bcIcon(5978, "TrashIcon"), {size:"sm"}))})) : null) : null,
            el(Group, {key:"add", title:tr("Create custom preset")},
                (ui.TextInput || RN.TextInput) ? el(RN.View, {key:"in", style:{paddingHorizontal:14, paddingVertical:10, gap:8}},
                    renderInput("sp-lbl", labelDraft, setLabelDraft, tr("Preset name (e.g. Work)"), 32),
                    renderInput("sp-emo", emojiDraft, setEmojiDraft, tr("Unicode emoji (optional, e.g. \u2615)"), 8),
                    renderInput("sp-txt", textDraft, setTextDraft, tr("Custom status text"), 128)) : null,
                el(RN.View, {key:"pres-row", style:{flexDirection:"row", flexWrap:"wrap", gap:8, paddingHorizontal:14, paddingBottom:10}},
                    ["online", "idle", "dnd", "invisible"].map(st => el(Press, {key:st, onPress:() => setPresDraft(st),
                        style:{paddingHorizontal:10, paddingVertical:6, borderRadius:10, backgroundColor:presDraft === st ? "#5865f2" : "#4e50584d"}},
                        el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"600"}}, st)))),
                actionRow(ui, "save-sp", "Save preset", "Saves this status to Your saved presets for 1-tap switching.", addPreset, false)),
            footnote("note", "Applies manually when you tap a preset — never auto-cycles or spams Discord's API.")
        ].filter(Boolean));
    }

    // 52. Keep Screen Awake in Calls & Streams (keepScreenAwake): #11536 NativeScreenWakeLockModule + #584 + #4906 + #2001.
    const wakeLockState = {subscribed:false, held:false, appActive:true, appSub:null};
    const WAKE_LOCK_KEY = "bettercord-voice-wakelock";
    function keepScreenAwakeHasVideoOrStream(voiceChId) {
        try {
            const vs = inspectedExport(5445, "default");
            if (vs) {
                if (typeof vs.getVideoVoiceStatesForChannel === "function") {
                    const map = vs.getVideoVoiceStatesForChannel(voiceChId);
                    if (map && typeof map === "object" && Object.keys(map).length > 0) return true;
                }
                if (typeof vs.getUsersWithVideo === "function") {
                    const users = vs.getUsersWithVideo(voiceChId);
                    if (users && ((typeof users.size === "number" && users.size > 0) || (Array.isArray(users) && users.length > 0))) return true;
                }
            }
            const ss = inspectedExport(5822, "default");
            if (ss && typeof ss.getAllActiveStreams === "function") {
                const streams = ss.getAllActiveStreams();
                if (Array.isArray(streams) && streams.some(s => s && (!voiceChId || s.channelId === voiceChId))) return true;
            }
        } catch (_) { void _; }
        return false;
    }
    function keepScreenAwakeSync() {
        try {
            const mod = inspectedExport(13692, "default");
            if (!mod || typeof mod.requestLock !== "function" || typeof mod.releaseLock !== "function") return;
            const sel = inspectedExport(5147, "default");
            const voiceChId = sel && typeof sel.getVoiceChannelId === "function" ? sel.getVoiceChannelId() : null;
            const inVoice = !!voiceChId;
            const matchMode = inVoice && (settings.keepScreenAwakeVoice || (settings.keepScreenAwakeVideo && keepScreenAwakeHasVideoOrStream(voiceChId)));
            const want = enabled("keepScreenAwake") && wakeLockState.appActive && matchMode;
            if (want && !wakeLockState.held) {
                mod.requestLock(WAKE_LOCK_KEY);
                wakeLockState.held = true;
                patchHit("keepScreenAwake");
            } else if (!want && wakeLockState.held) {
                mod.releaseLock(WAKE_LOCK_KEY);
                wakeLockState.held = false;
            }
        } catch (e) { dlog("W", "keepScreenAwake", e); }
    }
    function keepScreenAwakeInit(d) {
        if (wakeLockState.subscribed || !d || typeof d.subscribe !== "function") return;
        wakeLockState.subscribed = true;
        const onChange = () => later(keepScreenAwakeSync, 150);
        try {
            d.subscribe("VOICE_CHANNEL_SELECT", onChange);
            d.subscribe("VOICE_STATE_UPDATES", onChange);
            d.subscribe("RTC_CONNECTION_STATE", onChange);
            d.subscribe("STREAM_CREATE", onChange);
            d.subscribe("STREAM_DELETE", onChange);
            d.subscribe("LOGOUT", () => { wakeLockState.appActive = true; keepScreenAwakeSync(); });
            if (RN && RN.AppState && typeof RN.AppState.addEventListener === "function") {
                wakeLockState.appSub = RN.AppState.addEventListener("change", next => {
                    wakeLockState.appActive = next === "active";
                    keepScreenAwakeSync();
                });
            }
            onChange();
        } catch (e) { dlog("W", "keepScreenAwake", e); }
    }
    function KeepScreenAwakeSettings() {
        useSettings("keepScreenAwake");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("keepScreenAwake"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9590, "ScreenIcon"), "keepScreenAwake"),
            statusCard("wk-st", wakeLockState.held ? tr("Screen wake lock is active right now.") : tr("Idle — activates automatically when you join a voice call."),
                {title:tr("Wake Lock Status"), IconComponent:bcIcon(9590, "ScreenIcon"), accent:wakeLockState.held}),
            el(Group, {key:"opts", title:tr("Keep screen awake during")},
                switchRow(Switch, "keepScreenAwakeVoice", "Voice calls", "Prevents screen timeout while in any voice channel or DM call.", rowIcon(6826, "VoiceNormalIcon")),
                switchRow(Switch, "keepScreenAwakeVideo", "Video & screen shares", "Keeps display awake while watching or sharing screens.", rowIcon(9590, "ScreenIcon"))),
            footnote("note", "Uses Discord's native NativeScreenWakeLockModule and releases the lock immediately when you leave the call or background Discord.")
        ].filter(Boolean));
    }

    // 53. Auto-Mute New Servers (autoMuteNewGuilds): #584 GUILD_CREATE + #4877 GuildStore + #7247 updateGuildNotificationSettings.
    const autoMuteGuildState = {subscribed:false, ready:false, known:new Set(), mutedCount:0};
    function autoMuteNewGuildsSeed() {
        try {
            const gStore = inspectedExport(5115, "default");
            const all = gStore && typeof gStore.getGuilds === "function" ? gStore.getGuilds() : null;
            if (all && typeof all === "object") Object.keys(all).forEach(id => autoMuteGuildState.known.add(String(id)));
            autoMuteGuildState.ready = true;
        } catch (_) { autoMuteGuildState.ready = true; }
    }
    function autoMuteNewGuildsInit(d) {
        if (autoMuteGuildState.subscribed || !d || typeof d.subscribe !== "function") return;
        autoMuteGuildState.subscribed = true;
        const onOpen = () => { autoMuteGuildState.known.clear(); autoMuteNewGuildsSeed(); };
        const onGuildCreate = ev => {
            try {
                const guild = ev && ev.guild;
                const gid = guild && guild.id ? String(guild.id) : "";
                if (!gid) return;
                if (!autoMuteGuildState.ready) { autoMuteGuildState.known.add(gid); return; }
                if (autoMuteGuildState.known.has(gid)) return;
                autoMuteGuildState.known.add(gid);
                if (!enabled("autoMuteNewGuilds")) return;
                const payload = {};
                if (settings.autoMuteNewGuildsMute) { payload.muted = true; payload.mute_config = {selected_time_window:-1, end_time:null}; }
                if (settings.autoMuteNewGuildsEveryone) payload.suppress_everyone = true;
                if (settings.autoMuteNewGuildsRoles) payload.suppress_roles = true;
                if (settings.autoMuteNewGuildsPush) payload.mobile_push = false;
                if (settings.autoMuteNewGuildsEvents) payload.mute_scheduled_events = true;
                if (settings.autoMuteNewGuildsHideMuted) payload.hide_muted_channels = true;
                if (!Object.keys(payload).length) return;
                later(() => {
                    try {
                        const mgr = inspectedExport(7621, "default");
                        if (mgr && typeof mgr.updateGuildNotificationSettings === "function") {
                            mgr.updateGuildNotificationSettings(gid, payload);
                            autoMuteGuildState.mutedCount++;
                            patchHit("autoMuteNewGuilds");
                            reviewToast(reviewUI(), tr("Auto-muted {name}", {name:guild.name || tr("new server")}), bcIcon(10912, "BellSlashIcon"));
                        }
                    } catch (err) { dlog("W", "autoMuteNewGuilds", err); }
                }, 800);
            } catch (e) { dlog("W", "autoMuteNewGuilds", e); }
        };
        try {
            d.subscribe("CONNECTION_OPEN", onOpen);
            d.subscribe("GUILD_CREATE", onGuildCreate);
            d.subscribe("LOGOUT", () => { autoMuteGuildState.known.clear(); autoMuteGuildState.ready = false; });
        } catch (e) { dlog("W", "autoMuteNewGuilds", e); }
    }
    function AutoMuteNewGuildsSettings() {
        useSettings("autoMuteNewGuilds");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("autoMuteNewGuilds"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(10912, "BellSlashIcon"), "autoMuteNewGuilds"),
            on ? statusCard("count", pl(autoMuteGuildState.mutedCount, "{n} new server muted this session", "{n} new servers muted this session"),
                {title:tr("Session activity"), IconComponent:bcIcon(10912, "BellSlashIcon"), accent:autoMuteGuildState.mutedCount > 0}) : null,
            el(Group, {key:"opts", title:tr("Defaults applied when joining a new server")},
                switchRow(Switch, "autoMuteNewGuildsMute", "Mute server indefinitely", "Silences channel notifications on newly joined servers.", rowIcon(10912, "BellSlashIcon")),
                switchRow(Switch, "autoMuteNewGuildsEveryone", "Suppress @everyone & @here", "Stops mass pings from lighting up your notifications.", rowIcon(6815, "AtIcon")),
                switchRow(Switch, "autoMuteNewGuildsRoles", "Suppress all role @mentions", "Ignores mass role pings on new servers.", rowIcon(6814, "GroupIcon")),
                switchRow(Switch, "autoMuteNewGuildsPush", "Disable mobile push notifications", "Prevents new servers from sending Android push alerts.", rowIcon(9269, "BellIcon")),
                switchRow(Switch, "autoMuteNewGuildsEvents", "Mute new scheduled events", "Silences scheduled server event notifications on newly joined servers.", rowIcon(5980, "ClockIcon")),
                switchRow(Switch, "autoMuteNewGuildsHideMuted", "Hide muted channels", "Keeps muted channels collapsed in the sidebar.", rowIcon(6984, "EyeSlashIcon"))),
            footnote("note", "Existing servers are seeded on startup and never touched. Only brand-new servers you join are updated.")
        ].filter(Boolean));
    }

    // 54. Translate Outgoing Messages (translateOutgoing): #7598 sendMessage pre-send translation via Google Translate.
    // Supports safe /tr <lang> <message> prefix mode (default) or auto-translate mode; preserves code, mentions, emojis, URLs.
    function translateOutgoingFetch(text, targetLang) {
        const masks = [];
        const masked = text.replace(/```[\s\S]*?```|`[^`\n]+`|<a?:[A-Za-z0-9_]+:\d{17,20}>|<[@#&!]*\d{17,20}>|<t:\d+(?::[tTdDfFR])?>|https?:\/\/\S+/g, m => {
            const idx = masks.push(m) - 1;
            return "[[BC" + idx + "]]";
        });
        if (!masked.replace(/\[\[BC\d+\]\]/g, "").trim()) return Promise.resolve(text);
        const tryHost = hostIdx => {
            if (hostIdx >= TRANSLATE_HOSTS.length) return Promise.reject(new Error("All translate hosts failed"));
            const url = TRANSLATE_HOSTS[hostIdx] + TRANSLATE_PATH + encodeURIComponent(targetLang) + "&q=" + encodeURIComponent(masked);
            return fetchWithTimeout(url, undefined, 12000, "Translate request timed out").then(r => r.ok ? r.json() : Promise.reject(new Error("HTTP " + r.status))).then(data => {
                let translated = "";
                if (Array.isArray(data) && typeof data[0] === "string") {
                    translated = data[0];
                } else if (Array.isArray(data) && Array.isArray(data[0])) {
                    translated = data[0].map(c => (typeof c === "string" ? c : Array.isArray(c) && typeof c[0] === "string" ? c[0] : "")).join("");
                }
                if (!translated) return text;
                if (masks.length) translated = translated.replace(/\[\[\s*BC\s*(\d+)\s*\]\]/gi, (_, idx) => masks[Number(idx)] || "");
                return translated;
            }).catch(() => tryHost(hostIdx + 1));
        };
        return tryHost(0);
    }
    function translateOutgoingSend(orig, self, args) {
        const message = args[1];
        if (!enabled("translateOutgoing") || !message || typeof message.content !== "string" || !message.content.trim()) return orig.apply(self, args);
        const raw = message.content;
        let lang = settings.translateOutgoingLang || "es", body = raw, triggered = false;
        const prefix = raw.match(/^\/tr(?:\s+([a-z]{2}(?:-[A-Z]{2})?))?\s+([\s\S]+)$/i);
        if (prefix) {
            const cand = prefix[1] ? prefix[1].trim() : "";
            const norm = cand.toLowerCase() === "zh-cn" ? "zh-CN" : cand.toLowerCase() === "zh-tw" ? "zh-TW" : cand.toLowerCase();
            if (cand && TRANSLATE_LANGUAGES.includes(norm)) { lang = norm; body = prefix[2]; }
            else if (cand) { body = cand + " " + prefix[2]; }
            else { body = prefix[2]; }
            triggered = true;
        } else if (settings.translateOutgoingMode === "auto") {
            triggered = true;
        }
        if (!triggered || !body.trim()) return orig.apply(self, args);
        patchHit("translateOutgoing");
        return translateOutgoingFetch(body, lang).then(translated => {
            const next = Array.from(args);
            next[1] = cloneRecord(message, {content:translated});
            return orig.apply(self, next);
        }, () => {
            reviewToast(reviewUI(), "Translation offline — sent original", bcIcon(8104, "WarningIcon"));
            const next = Array.from(args);
            next[1] = cloneRecord(message, {content:body});
            return orig.apply(self, next);
        });
    }
    function TranslateOutgoingSettings() {
        useSettings("translateOutgoing");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("translateOutgoing"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const commonLangs = [["es", "Spanish"], ["fr", "French"], ["de", "German"], ["ja", "Japanese"], ["ko", "Korean"], ["zh-CN", "Chinese (Simplified)"], ["pt", "Portuguese"], ["ru", "Russian"], ["it", "Italian"], ["en", "English"]];
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9628, "LanguageIcon"), "translateOutgoing"),
            radioGroup(ui, "mode", "When to translate", "translateOutgoingMode", on, [
                ["prefix", "Only with /tr prefix (Recommended)", "Type \"/tr Hello!\" or \"/tr ja Hello!\" to translate that message only."],
                ["auto", "Every message I send", "Automatically translates all outgoing messages into the language below."]
            ]),
            el(Group, {key:"lang", title:tr("Default target language ({lang})", {lang:translateLanguageName(settings.translateOutgoingLang || "es")})},
                Row ? commonLangs.map(([code, label]) => el(Row, {key:"l:" + code, label:tr(label) + " (" + code + ")",
                    trailing:settings.translateOutgoingLang === code ? el(bcIcon(7683, "CircleCheckIcon"), {size:"sm", color:"#5865f2"}) : null,
                    onPress:() => { setSetting("translateOutgoingLang", code); haptic("SELECTION"); }})) : null),
            footnote("note", "Preserves Discord mentions, custom emojis, timestamps, URLs, and code blocks. Falls back to sending your original text if offline.")
        ].filter(Boolean));
    }

    // 55. Copy Spotify Track, Link & Album Cover Art (spotifyShare): #14283 profile menu + #5744 PresenceStore.
    function spotifyShareMenu(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0];
        if (!enabled("spotifyShare") || !React || !tree || !props) return tree;
        const userId = props.userId || (props.user && props.user.id);
        if (!userId) return tree;
        let act = null;
        try {
            const pStore = presenceStore || inspectedExport(5623, "default");
            const acts = pStore && typeof pStore.getActivities === "function" ? pStore.getActivities(userId) : null;
            if (Array.isArray(acts)) act = acts.find(a => a && a.type === 2 && (a.name === "Spotify" || a.id === "spotify:1" || (a.sync_id && a.assets && typeof a.assets.large_image === "string" && a.assets.large_image.startsWith("spotify:"))));
        } catch (_) { act = null; }
        if (!act) return tree;
        const song = String(act.details || "").trim();
        const artist = String(act.state || "").replace(/;/g, ",").trim();
        const album = act.assets && act.assets.large_text ? String(act.assets.large_text).trim() : "";
        const trackUrl = act.sync_id ? "https://open.spotify.com/track/" + act.sync_id : "";
        const imgRaw = act.assets && typeof act.assets.large_image === "string" ? act.assets.large_image : "";
        const coverUrl = imgRaw.startsWith("spotify:") ? "https://i.scdn.co/image/" + imgRaw.slice(8) : "";
        const summary = [song, artist].filter(Boolean).join(" \u2014 ");
        return profileMenuAddItem(tree, "bcSpotifyShare", tr("Spotify track & cover art"), () => {
            patchHit("spotifyShare");
            const opts = [];
            if (summary) opts.push({label:tr("Copy song & artist"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => saveMediaCopyUrl("Song & artist copied", summary)});
            if (trackUrl) opts.push({label:tr("Copy Spotify track link"), IconComponent:bcIcon(5967, "LinkIcon"), onPress:() => saveMediaCopyUrl("Spotify link copied", trackUrl)});
            if (trackUrl) opts.push({label:tr("Open in Spotify"), IconComponent:bcIcon(18385, "SpotifyNeutralIcon"), onPress:() => openLink(trackUrl)});
            if (coverUrl) opts.push({label:tr("Save 640px album cover"), IconComponent:bcIcon(5973, "DownloadIcon"), onPress:() => saveMediaDownload("Album cover saved", coverUrl, "spotifyShare")});
            if (coverUrl) opts.push({label:tr("Copy album cover URL"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => saveMediaCopyUrl("Cover URL copied", coverUrl)});
            if (album) opts.push({label:tr("Copy album name"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => saveMediaCopyUrl("Album name copied", album)});
            if (!openSimpleSheet("BettercordSpotifyShare", song || tr("Spotify Track"), opts) && opts.length) opts[0].onPress();
        });
    }

    // 56. Auto-Spoiler Media Uploads (autoSpoilerUploads): #8178 getAttachmentPayload + #8207 getUploadPayload.
    function autoSpoilerShouldApply(upload) {
        if (!enabled("autoSpoilerUploads") || !upload || typeof upload !== "object") return false;
        if (settings.autoSpoilerUploadsMediaOnly) {
            const fname = String(upload.filename || "").toLowerCase();
            const mime = String(upload.mimeType || (upload.item && upload.item.mimeType) || "").toLowerCase();
            const isMedia = /^(?:image|video)\//.test(mime) || /\.(?:png|jpe?g|gif|webp|avif|heic|mp4|mov|webm|mkv)$/.test(fname);
            if (!isMedia) return false;
        }
        const scope = settings.autoSpoilerUploadsScope || "all";
        if (scope === "all") return true;
        try {
            const sel = inspectedExport(5147, "default");
            const chId = (upload.channelId) || (sel && typeof sel.getChannelId === "function" ? sel.getChannelId() : null);
            const chStore = channelStore || inspectedExport(5093, "default");
            const ch = chId && chStore && typeof chStore.getChannel === "function" ? chStore.getChannel(chId) : null;
            if (!ch) return false;
            if (scope === "nsfw") return !!(ch.nsfw || ch.nsfw_);
            if (scope === "servers") return !!ch.guild_id;
        } catch (_) { return false; }
        return false;
    }
    function autoSpoilerPayload(orig, self, args) {
        const result = orig.apply(self, args);
        if (!result || typeof result !== "object" || !autoSpoilerShouldApply(args[0])) return result;
        patchHit("autoSpoilerUploads");
        const out = cloneRecord(result, {is_spoiler:true});
        if (typeof out.filename === "string" && !/^SPOILER_/i.test(out.filename)) out.filename = "SPOILER_" + out.filename;
        return out;
    }
    function AutoSpoilerUploadsSettings() {
        useSettings("autoSpoilerUploads");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("autoSpoilerUploads"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(6984, "EyeSlashIcon"), "autoSpoilerUploads"),
            radioGroup(ui, "scope", "Where to auto-spoiler", "autoSpoilerUploadsScope", on, [
                ["all", "All chats (servers & DMs)", "Marks outgoing uploads as spoilers everywhere."],
                ["servers", "Servers only", "Spoilers uploads in servers; leaves DMs unblurred."],
                ["nsfw", "NSFW channels only", "Only auto-spoilers uploads inside age-restricted channels."]
            ]),
            el(Group, {key:"opts", title:tr("File types")},
                switchRow(Switch, "autoSpoilerUploadsMediaOnly", "Photos & videos only", "Leaves PDFs, audio, and documents unblurred when enabled.", rowIcon(13564, "ImagesIcon"))),
            footnote("note", "Sets Discord's native is_spoiler flag and SPOILER_ filename prefix automatically when uploading.")
        ].filter(Boolean));
    }

    // 57. Personal Note Badges in Chat (noteIndicators): #14371 NoteStore + #8165 RowGenerator + #10107 hold menu.
    function noteIndicatorsGet(userId) {
        if (!userId) return "";
        try {
            const nStore = inspectedExport(15728, "default");
            const rec = nStore && typeof nStore.getNote === "function" ? nStore.getNote(String(userId)) : null;
            const txt = rec && typeof rec.note === "string" ? rec.note.trim() : typeof rec === "string" ? rec.trim() : "";
            return txt;
        } catch (_) { return ""; }
    }
    function noteIndicatorsRow(message, raw) {
        if (!message || typeof message.username !== "string") return message;
        const uid = (raw && raw.author && raw.author.id) || message.authorId;
        const note = noteIndicatorsGet(uid);
        if (!note) return message;
        const badge = settings.noteIndicatorsPreview ? " [\uD83D\uDCDD " + (note.length > 18 ? note.slice(0, 17) + "\u2026" : note) + "]" : " [\uD83D\uDCDD]";
        if (message.username.indexOf("[\uD83D\uDCDD") >= 0) return message;
        patchHit("noteIndicators");
        return cloneRecord(message, {username:message.username + badge});
    }
    function noteIndicatorsSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("noteIndicators") || !React || !tree || !message) return tree;
        const uid = (message.author && message.author.id) || message.authorId;
        const note = noteIndicatorsGet(uid);
        if (!note) return tree;
        return sheetAddRow(tree, props, "bettercord-note", tr("View personal note"), bcIcon(10984, "FileIcon"), () => {
            patchHit("noteIndicators");
            const ui = reviewUI();
            const who = (message.author && (message.author.globalName || message.author.username)) || tr("User note");
            openSimpleSheet("BettercordViewNote", who, [
                {label:note, IconComponent:bcIcon(10984, "FileIcon"), onPress:() => saveMediaCopyUrl("Note copied", note)},
                {label:tr("Copy note text"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => saveMediaCopyUrl("Note copied", note)}
            ]);
        });
    }
    function NoteIndicatorsSettings() {
        useSettings("noteIndicators");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("noteIndicators"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(10984, "FileIcon"), "noteIndicators"),
            el(Group, {key:"opts", title:tr("Display")},
                switchRow(Switch, "noteIndicatorsPreview", "Show short note snippet", "Displays up to 18 characters of your note inline; turn off to show just a compact badge.", rowIcon(10984, "FileIcon"))),
            footnote("note", "Reads your private Discord notes from NoteStore (#14371) locally and adds a View personal note row to message hold menus.")
        ].filter(Boolean));
    }

    // 58. Recent Channels & DMs Quick Switcher (recentChannels): #584 CHANNEL_SELECT + #4906 + #1114 transitionTo.
    const recentChannelsState = {subscribed:false, list:[]};
    function recentChannelsRecord(channelId, guildId) {
        if (!channelId || !/^\d{15,21}$/.test(String(channelId))) return;
        const cid = String(channelId);
        let name = "", sub = "", gid = guildId ? String(guildId) : "";
        try {
            const chStore = channelStore || inspectedExport(5093, "default");
            const ch = chStore && typeof chStore.getChannel === "function" ? chStore.getChannel(cid) : null;
            if (ch) {
                gid = ch.guild_id ? String(ch.guild_id) : "";
                if (ch.name) name = (gid ? "#" : "") + ch.name;
                else if (Array.isArray(ch.recipients) && ch.recipients.length) {
                    const uStore = userStore || inspectedExport(1389, "default");
                    const names = ch.recipients.slice(0, 3).map(rid => {
                        const u = uStore && typeof uStore.getUser === "function" ? uStore.getUser(rid) : null;
                        return (u && (u.globalName || u.username)) || rid;
                    });
                    name = names.join(", ");
                }
                if (gid) {
                    const gStore = inspectedExport(5115, "default");
                    const g = gStore && typeof gStore.getGuild === "function" ? gStore.getGuild(gid) : null;
                    sub = (g && g.name) || tr("Server channel");
                } else sub = tr("Direct Message");
            }
        } catch (_) { void _; }
        if (!name) name = "Channel " + cid.slice(-4);
        recentChannelsState.list = [{id:cid, guildId:gid || "@me", name, sub, at:Date.now()}]
            .concat(recentChannelsState.list.filter(x => x.id !== cid)).slice(0, 20);
        notify("recentChannels");
    }
    function recentChannelsJump(entry) {
        if (!entry || !entry.id) return;
        try {
            const routePath = "/channels/" + (entry.guildId || "@me") + "/" + entry.id;
            const go = inspectedExport(1099, "transitionTo");
            if (typeof go === "function") {
                go(routePath);
                patchHit("recentChannels");
                haptic("SELECTION");
            }
        } catch (e) { dlog("W", "recentChannels", e); }
    }
    function recentChannelsInit(d) {
        if (recentChannelsState.subscribed || !d || typeof d.subscribe !== "function") return;
        recentChannelsState.subscribed = true;
        const onSelect = ev => {
            if (!ev || !ev.channelId) return;
            recentChannelsRecord(ev.channelId, ev.guildId);
        };
        try {
            d.subscribe("CHANNEL_SELECT", onSelect);
            d.subscribe("LOGOUT", () => { recentChannelsState.list = []; });
        } catch (e) { dlog("W", "recentChannels", e); }
    }
    const recentChannelsChannelSheet = sheetInnerHook((tree, props) => {
        if (!enabled("recentChannels") || !React || !tree || recentChannelsState.list.length < 2) return tree;
        const prev = recentChannelsState.list[1];
        const ch = props && (props.channel || props.thread || props.post);
        const cid = String((props && props.channelId) || (ch && ch.id) || "");
        return sheetAddRow(tree, props, "bettercord-prev-chat", tr("Jump to previous: {name}", {name:prev.name}),
            bcIcon(5980, "ClockIcon"), () => recentChannelsJump(prev), cid ? "ChannelLongPress-" + cid : undefined);
    });
    function RecentChannelsSettings() {
        useSettings("recentChannels");
        useLanguage();
        const [query, setQuery] = React.useState("");
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("recentChannels"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const q = query.trim().toLowerCase();
        const items = recentChannelsState.list.filter(it => !q || it.name.toLowerCase().indexOf(q) >= 0 || it.sub.toLowerCase().indexOf(q) >= 0);
        const searchBox = ui.TextInput ?
            el(ui.TextInput, {value:query, onChange:t => setQuery(String(t || "")), placeholder:tr("Filter recent channels & DMs...")}) :
            RN.TextInput ? el(RN.TextInput, {value:query, onChangeText:setQuery, placeholder:tr("Filter recent channels & DMs..."), style:{fontSize:14, padding:10}}) : null;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5980, "ClockIcon"), "recentChannels"),
            recentChannelsState.list.length >= 2 ? el(Group, {key:"prev", title:tr("Quick jump")},
                actionRow(ui, "jump-prev", tr("Jump to previous chat"), recentChannelsState.list[1].name + " \u00b7 " + recentChannelsState.list[1].sub, () => recentChannelsJump(recentChannelsState.list[1]), !on)) : null,
            el(Group, {key:"list", title:tr("Recent channels & DMs ({n})", {n:items.length})},
                searchBox ? el(RN.View, {key:"q", style:{paddingHorizontal:14, paddingVertical:8}}, searchBox) : null,
                Row && items.length ? items.map(it => el(Row, {key:"rc:" + it.id, label:it.name, subLabel:it.sub, icon:rowIcon(5980, "ClockIcon"), arrow:true, onPress:() => recentChannelsJump(it)})) :
                    Row ? el(Row, {key:"empty", label:tr("No recent chats recorded yet"), subLabel:tr("Open channels or DMs to populate your quick switcher.")}) : null),
            footnote("note", "Also adds a Jump to previous chat shortcut inside channel long-press menus.")
        ].filter(Boolean));
    }

    // 59. Voice Call Connect & Join Vibration (callVibration): #584 RTC_CONNECTION_STATE / VOICE_STATE_UPDATES + #5244 haptics.
    const callVibState = {subscribed:false, lastRtc:"", peers:new Set(), myCh:null};
    function callVibrationPulse(kind) {
        try {
            if (RN && RN.Vibration && typeof RN.Vibration.vibrate === "function") {
                RN.Vibration.vibrate(kind === "connect" ? [0, 35, 50, 35] : kind === "join" ? 45 : 65);
            } else {
                haptic(kind === "connect" ? "IMPACT_MEDIUM" : "IMPACT_LIGHT");
            }
            patchHit("callVibration");
        } catch (_) { haptic("IMPACT_MEDIUM"); }
    }
    function callVibrationInit(d) {
        if (callVibState.subscribed || !d || typeof d.subscribe !== "function") return;
        callVibState.subscribed = true;
        const seedPeers = chId => {
            callVibState.myCh = chId || null;
            callVibState.peers.clear();
            if (!chId) return;
            try {
                const vs = inspectedExport(5445, "default");
                const map = vs && typeof vs.getVoiceStatesForChannel === "function" ? vs.getVoiceStatesForChannel(chId) : null;
                const me = userStore && typeof userStore.getCurrentUser === "function" ? userStore.getCurrentUser() : null;
                if (map && typeof map === "object") Object.keys(map).forEach(k => {
                    const uid = (map[k] && map[k].userId) || k;
                    if (uid && (!me || uid !== me.id)) callVibState.peers.add(uid);
                });
            } catch (_) { void _; }
        };
        const onRtc = ev => {
            if (!ev || !ev.state) return;
            const st = String(ev.state);
            if (st === callVibState.lastRtc) return;
            const prev = callVibState.lastRtc;
            callVibState.lastRtc = st;
            if (!enabled("callVibration")) return;
            const rtcStates = inspectedExport(1071, "RTCConnectionStates") || {};
            const connected = String(rtcStates.RTC_CONNECTED || "RTC_CONNECTED");
            const disconnected = String(rtcStates.DISCONNECTED || "DISCONNECTED");
            if (st === connected && settings.callVibrationConnect) callVibrationPulse("connect");
            else if (st === disconnected && prev === connected && settings.callVibrationDisconnect) callVibrationPulse("disconnect");
        };
        const onSelect = ev => seedPeers(ev && ev.channelId ? ev.channelId : null);
        const onUpdates = ev => {
            try {
                const states = ev && Array.isArray(ev.voiceStates) ? ev.voiceStates : null;
                if (!states || !states.length || !callVibState.myCh) return;
                const me = userStore && typeof userStore.getCurrentUser === "function" ? userStore.getCurrentUser() : null;
                const myId = me && me.id;
                for (let i = 0; i < states.length; i++) {
                    const vs = states[i];
                    if (!vs || !vs.userId || vs.userId === myId) continue;
                    const wasHere = callVibState.peers.has(vs.userId);
                    const isHere = vs.channelId === callVibState.myCh;
                    if (!wasHere && isHere) {
                        const wasEmpty = callVibState.peers.size === 0;
                        callVibState.peers.add(vs.userId);
                        if (wasEmpty && enabled("callVibration") && settings.callVibrationJoinEmpty) callVibrationPulse("join");
                    } else if (wasHere && !isHere) {
                        callVibState.peers.delete(vs.userId);
                    }
                }
            } catch (_) { void _; }
        };
        try {
            d.subscribe("RTC_CONNECTION_STATE", onRtc);
            d.subscribe("VOICE_CHANNEL_SELECT", onSelect);
            d.subscribe("VOICE_STATE_UPDATES", onUpdates);
            d.subscribe("LOGOUT", () => { callVibState.lastRtc = ""; callVibState.myCh = null; callVibState.peers.clear(); });
        } catch (e) { dlog("W", "callVibration", e); }
    }
    function CallVibrationSettings() {
        useSettings("callVibration");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("callVibration"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(9269, "BellIcon"), "callVibration"),
            el(Group, {key:"opts", title:tr("Vibrate on")},
                switchRow(Switch, "callVibrationConnect", "Call connected", "Double-pulse when voice audio finishes connecting.", rowIcon(9115, "PhoneCallIcon")),
                switchRow(Switch, "callVibrationDisconnect", "Call disconnected", "Short pulse if you leave or drop from a call.", rowIcon(6980, "CircleXIcon")),
                switchRow(Switch, "callVibrationJoinEmpty", "First person joins empty VC", "Pulses when someone joins a voice channel you were waiting in alone.", rowIcon(6826, "VoiceNormalIcon")),
                actionRow(ui, "test-vib", "Test vibration pattern", "Plays the call-connected vibration pulse right now.", () => callVibrationPulse("connect"), false)),
            footnote("note", "Uses Android's native Vibration API with haptic fallback.")
        ].filter(Boolean));
    }

    // 60. Live Character Counter (charCounter): #7663 DraftStore + #12565 composer + #13090 pill + #584 events.
    const charCounterState = {subscribed:false, len:0, channelId:null};
    function charCounterLimit() {
        try {
            const me = userStore && typeof userStore.getCurrentUser === "function" ? userStore.getCurrentUser() : null;
            return me && Number(me.premiumType) >= 2 ? 4000 : 2000;
        } catch (_) { return 2000; }
    }
    function charCounterRefresh(textOverride) {
        try {
            let len = 0;
            if (typeof textOverride === "string") {
                len = textOverride.length;
            } else {
                const sel = inspectedExport(5147, "default");
                const cid = (sel && typeof sel.getChannelId === "function" && sel.getChannelId()) || charCounterState.channelId;
                charCounterState.channelId = cid || null;
                const ds = cleanLinksState.draftStore || inspectedExport(8282, "default");
                const draft = cid && ds && typeof ds.getDraft === "function" ? ds.getDraft(cid, 0) : "";
                len = typeof draft === "string" ? draft.length : 0;
            }
            if (len !== charCounterState.len) {
                charCounterState.len = len;
                notify("charCounter");
            }
        } catch (_) { void _; }
    }
    function charCounterInit(d) {
        if (charCounterState.subscribed || !d || typeof d.subscribe !== "function") return;
        charCounterState.subscribed = true;
        const onDraft = ev => {
            if (ev && typeof ev.draft === "string") charCounterRefresh(ev.draft);
            else charCounterRefresh();
        };
        try {
            d.subscribe("DRAFT_CHANGE", onDraft);
            d.subscribe("DRAFT_CLEAR", () => charCounterRefresh(""));
            d.subscribe("CHANNEL_SELECT", ev => { charCounterState.channelId = ev && ev.channelId ? String(ev.channelId) : null; charCounterRefresh(); });
            d.subscribe("MESSAGE_CREATE", ev => { if (ev && ev.optimistic === true) charCounterRefresh(""); });
        } catch (e) { dlog("W", "charCounter", e); }
    }
    function charCounterComposerProps(props) {
        if (!enabled("charCounter") || !props) return props;
        const origSel = props.onSelectionOrTextChange, origText = props.onChangeText;
        if (typeof origSel !== "function" && typeof origText !== "function") return props;
        const patch = {};
        if (typeof origSel === "function") {
            patch.onSelectionOrTextChange = ev => {
                const txt = ev && ev.nativeEvent && typeof ev.nativeEvent.text === "string" ? ev.nativeEvent.text : null;
                if (txt !== null) charCounterRefresh(txt);
                return origSel(ev);
            };
        }
        if (typeof origText === "function") {
            patch.onChangeText = text => {
                if (typeof text === "string") charCounterRefresh(text);
                return origText(text);
            };
        }
        return cloneRecord(props, patch);
    }
    function CharCounterBadge() {
        useSettings("charCounter", "expandBar");
        if (!enabled("charCounter") || !React || !RN) return null;
        const len = charCounterState.len;
        const minShow = Number(settings.charCounterThreshold) || 0;
        if (len <= 0 || len < minShow) return null;
        const limit = charCounterLimit();
        const over = len > limit, warn = !over && len >= Math.floor(limit * 0.85);
        const bg = over ? "#f23f4338" : warn ? "#f0b2322e" : "#1e1f22cc";
        const fg = over ? "#ff7376" : warn ? "#f0b232" : "#b5bac1";
        patchHit("charCounter");
        return el(RN.View, {pointerEvents:"none", style:{position:"absolute", right:enabled("expandBar") ? 38 : 10, bottom:4, paddingHorizontal:6, paddingVertical:1, borderRadius:8, backgroundColor:bg}},
            el(RN.Text, {numberOfLines:1, style:{color:fg, fontSize:12, fontWeight:"700"}}, len + " / " + limit));
    }
    function charCounterPill(orig, self, args) {
        const tree = orig.apply(self, args);
        if (!enabled("charCounter") || !React || !tree) return tree;
        let added = false;
        return cloneTree(tree, (node, props) => {
            if (added || !("onStartShouldSetResponder" in props) || !("onResponderRelease" in props) || !("accessibilityElementsHidden" in props) || props.collapsable !== false) return props;
            added = true;
            const kids = Array.isArray(props.children) ? props.children : props.children == null ? [] : [props.children];
            return cloneRecord(props, {children:kids.concat([el(CharCounterBadge, {key:"bettercord-char-counter"})])});
        }, 0, () => added);
    }
    function CharCounterSettings() {
        useSettings("charCounter");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("charCounter");
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(17868, "LettersIcon"), "charCounter"),
            radioGroup(ui, "thresh", "Show counter when typing", "charCounterThreshold", on, [
                [0, "Always (as soon as you type)", "Shows count / limit whenever the message bar is not empty."],
                [100, "At 100+ characters", "Keeps short replies uncluttered; appears for longer drafts."],
                [500, "At 500+ characters", "Appears only on multi-paragraph messages."],
                [1500, "Near the limit (1500+)", "Only warns when getting close to Discord's character limit."]
            ]),
            footnote("note", "Automatically uses 4000 for Nitro accounts and 2000 for standard accounts.")
        ].filter(Boolean));
    }

    // 61. Persistent Message Drafts (persistentDrafts): #584 + #7663 DraftStore + #8336 DraftActionCreators + local file.
    const DRAFTS_FILE = "bettercord-drafts.json";
    const persistDraftState = {subscribed:false, loaded:false, map:Object.create(null), timer:null, restored:new Set()};
    function persistentDraftsPath() {
        try {
            const c = files && typeof files.getConstants === "function" ? files.getConstants() : null;
            return c && c.DocumentsDirPath ? c.DocumentsDirPath + "/" + DRAFTS_FILE : null;
        } catch (_) { return null; }
    }
    function persistentDraftsScheduleSave() {
        if (!files || typeof files.writeFile !== "function") return;
        if (persistDraftState.timer && typeof global.clearTimeout === "function") global.clearTimeout(persistDraftState.timer);
        persistDraftState.timer = later(() => {
            persistDraftState.timer = null;
            try {
                const keys = Object.keys(persistDraftState.map);
                const out = {};
                keys.slice(-40).forEach(k => { if (persistDraftState.map[k]) out[k] = String(persistDraftState.map[k]).slice(0, 4000); });
                Promise.resolve().then(() => files.writeFile("documents", DRAFTS_FILE, JSON.stringify(out), "utf8")).catch(() => {});
            } catch (_) { void _; }
        }, 600);
    }
    function persistentDraftsLoad() {
        if (persistDraftState.loaded || !files || typeof files.readFile !== "function") return;
        const p = persistentDraftsPath();
        if (!p) return;
        persistDraftState.loaded = true;
        Promise.resolve().then(() => files.readFile(p, "utf8")).then(raw => {
            if (!raw || typeof raw !== "string") return;
            const parsed = safeJsonParse(raw, null);
            if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) return;
            Object.keys(parsed).forEach(cid => {
                if (/^\d{15,21}$/.test(cid) && typeof parsed[cid] === "string" && parsed[cid].trim()) {
                    if (!persistDraftState.map[cid]) persistDraftState.map[cid] = parsed[cid].slice(0, 4000);
                }
            });
            notify("persistentDrafts");
            const sel = inspectedExport(5147, "default");
            const cur = sel && typeof sel.getChannelId === "function" ? sel.getChannelId() : null;
            if (cur) persistentDraftsRestoreChannel(cur);
        }).catch(() => {});
    }
    function persistentDraftsRestoreChannel(channelId) {
        if (!enabled("persistentDrafts") || !channelId) return;
        const cid = String(channelId);
        const saved = persistDraftState.map[cid];
        if (!saved || persistDraftState.restored.has(cid)) return;
        try {
            const current = betterComposerReadDraft(cid);
            if (typeof current === "string" && current.trim().length > 0) { persistDraftState.restored.add(cid); return; }
            if (betterComposerWriteDraft(cid, saved)) {
                persistDraftState.restored.add(cid);
                patchHit("persistentDrafts");
            }
        } catch (e) { dlog("W", "persistentDrafts", e); }
    }
    function persistentDraftsInit(d) {
        if (persistDraftState.subscribed || !d || typeof d.subscribe !== "function") return;
        persistDraftState.subscribed = true;
        persistentDraftsLoad();
        const onChange = ev => {
            if (!enabled("persistentDrafts") || !ev || !ev.channelId) return;
            if (ev.draftType != null && ev.draftType !== 0) return;
            const cid = String(ev.channelId);
            const text = typeof ev.draft === "string" ? ev.draft : "";
            if (text.trim()) { persistDraftState.map[cid] = text.slice(0, 4000); persistDraftState.restored.add(cid); }
            else delete persistDraftState.map[cid];
            patchHit("persistentDrafts");
            persistentDraftsScheduleSave();
            notify("persistentDrafts");
        };
        const onClear = ev => {
            if (!ev || !ev.channelId) return;
            const cid = String(ev.channelId);
            if (persistDraftState.map[cid]) {
                delete persistDraftState.map[cid];
                persistentDraftsScheduleSave();
                notify("persistentDrafts");
            }
        };
        try {
            d.subscribe("DRAFT_CHANGE", onChange);
            d.subscribe("DRAFT_SAVE", onChange);
            d.subscribe("DRAFT_CLEAR", onClear);
            d.subscribe("MESSAGE_CREATE", ev => { if (ev && ev.optimistic === true && ev.channelId) onClear(ev); });
            d.subscribe("CHANNEL_SELECT", ev => { if (ev && ev.channelId) later(() => persistentDraftsRestoreChannel(ev.channelId), 80); });
            d.subscribe("CONNECTION_OPEN", () => { persistentDraftsLoad(); });
        } catch (e) { dlog("W", "persistentDrafts", e); }
    }
    function PersistentDraftsSettings() {
        useSettings("persistentDrafts");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("persistentDrafts"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const entries = Object.keys(persistDraftState.map).map(cid => ({cid, text:persistDraftState.map[cid]}));
        const clearAll = () => {
            Object.keys(persistDraftState.map).forEach(k => delete persistDraftState.map[k]);
            persistDraftState.restored.clear();
            persistentDraftsScheduleSave();
            notify("persistentDrafts");
            haptic("IMPACT_LIGHT");
            reviewToast(ui, "Saved drafts cleared", bcIcon(7683, "CircleCheckIcon"));
        };
        const deleteOne = cid => {
            delete persistDraftState.map[cid];
            persistDraftState.restored.delete(cid);
            persistentDraftsScheduleSave();
            notify("persistentDrafts");
        };
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(10051, "PencilIcon"), "persistentDrafts"),
            statusCard("pd-st", pl(entries.length, "{n} unsent draft backed up locally", "{n} unsent drafts backed up locally"),
                {title:tr("Draft Backup"), IconComponent:bcIcon(10051, "PencilIcon"), accent:entries.length > 0}),
            entries.length ? el(Group, {key:"list", title:tr("Saved drafts")},
                Row ? entries.map(e => {
                    const place = bulkDeletePlace(e.cid);
                    const ch = receivedChannel(e.cid);
                    const gid = ch && (ch.guild_id || ch.guildId) || "@me";
                    return el(Row, {key:"d:" + e.cid, label:place.name || ("#" + e.cid.slice(-6)), subLabel:e.text.slice(0, 90),
                        icon:rowIcon(10051, "PencilIcon"),
                        onPress:() => openSimpleSheet("bettercord-draft-act", place.name || tr("Saved draft"), [
                            {label:tr("Jump to channel"), IconComponent:bcIcon(10714, "ArrowSmallRightIcon"), onPress:() => {
                                const go = inspectedExport(1099, "transitionTo");
                                if (typeof go === "function") go("/channels/" + gid + "/" + e.cid);
                            }},
                            {label:tr("Copy draft"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => saveMediaCopyUrl("Draft copied", e.text)},
                            {label:tr("Delete draft"), IconComponent:bcIcon(5978, "TrashIcon"), isDestructive:true, onPress:() => deleteOne(e.cid)}
                        ])});
                }) : null,
                actionRow(ui, "clear-pd", "Clear all saved drafts", "Removes all backed-up unsent drafts from local storage.", clearAll, false, true)) : null,
            footnote("note", "Stored locally in bettercord-drafts.json and restored automatically when reopening a channel after a restart.")
        ].filter(Boolean));
    }

    // 62. Quick Privacy Toggles (privacyQuickPanel): #4831 ShowCurrentGame & StatusSetting + #13121 typing guard.
    const privacyPanelState = {localHideTyping:false};
    function privacyPanelRead() {
        try {
            const us = inspectedExport(5068);
            const showGame = us && us.ShowCurrentGame && typeof us.ShowCurrentGame.getSetting === "function" ? !!us.ShowCurrentGame.getSetting() : true;
            const statusVal = us && us.StatusSetting && typeof us.StatusSetting.getSetting === "function" ? String(us.StatusSetting.getSetting() || "online") : "online";
            return {us, showGame, statusVal};
        } catch (_) { return {us:null, showGame:true, statusVal:"online"}; }
    }
    function PrivacyQuickPanelSettings() {
        useSettings("privacyQuickPanel");
        useSettings("noTyping");
        useLanguage();
        const [, bump] = React.useState(0);
        const [rpcTab, setRpcTab] = React.useState("identity");
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("privacyQuickPanel"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Switch = ui.TableSwitchRow;
        const info = privacyPanelRead();
        const setPresence = st => () => {
            if (!on) return;
            try {
                if (info.us && info.us.StatusSetting && typeof info.us.StatusSetting.updateSetting === "function") {
                    info.us.StatusSetting.updateSetting(st);
                    patchHit("privacyQuickPanel");
                    haptic("SELECTION");
                    bump(n => n + 1);
                    reviewToast(ui, tr("Presence set to {status}", {status:st}), bcIcon(7683, "CircleCheckIcon"));
                }
            } catch (e) { dlog("W", "privacyQuickPanel", e); }
        };
        const setActivityShare = val => {
            if (!on) return;
            try {
                if (info.us && info.us.ShowCurrentGame && typeof info.us.ShowCurrentGame.updateSetting === "function") {
                    info.us.ShowCurrentGame.updateSetting(!!val);
                    patchHit("privacyQuickPanel");
                    haptic("SELECTION");
                    bump(n => n + 1);
                }
            } catch (e) { dlog("W", "privacyQuickPanel", e); }
        };
        const enableStealth = () => {
            if (!on) return;
            setPresence("invisible")();
            setActivityShare(false);
            if (features.noTyping) setSetting("noTyping", true);
            else privacyPanelState.localHideTyping = true;
            bump(n => n + 1);
            reviewToast(ui, "Stealth mode enabled", bcIcon(10895, "ShieldIcon"));
        };
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(10895, "ShieldIcon"), "privacyQuickPanel"),
            el(Group, {key:"stealth", title:tr("One-tap Stealth")},
                actionRow(ui, "go-stealth", "Enable Stealth Mode", "Sets Invisible, turns Activity Sharing off, and hides your typing indicator.", enableStealth, !on)),
            el(Group, {key:"pres", title:tr("Presence status ({cur})", {cur:info.statusVal})},
                Row ? [["online", "Online"], ["idle", "Idle"], ["dnd", "Do Not Disturb"], ["invisible", "Invisible"]].map(([code, lbl]) =>
                    el(Row, {key:"p:" + code, label:tr(lbl), disabled:!on,
                        trailing:info.statusVal === code ? el(bcIcon(7683, "CircleCheckIcon"), {size:"sm", color:"#5865f2"}) : null,
                        onPress:setPresence(code)})) : null),
            el(Group, {key:"togs", title:tr("Live privacy controls")},
                Switch ? el(Switch, {key:"act-share", label:tr("Share current activity"), subLabel:tr("Controls Discord's Display current activity as a status message setting."),
                    icon:rowIcon(7924, "GameControllerIcon"), value:info.showGame, disabled:!on, onValueChange:setActivityShare}) : null,
                features.noTyping ? switchRow(Switch, "noTyping", "Hide typing indicator", "Others won't see when you are typing.", rowIcon(11534, "KeyboardIcon")) :
                    (Switch ? el(Switch, {key:"loc-typ", label:tr("Hide typing indicator (session)"), subLabel:tr("Blocks outgoing typing indicators until Discord restarts."),
                        icon:rowIcon(11534, "KeyboardIcon"), value:privacyPanelState.localHideTyping, disabled:!on,
                        onValueChange:v => { privacyPanelState.localHideTyping = !!v; patchHit("privacyQuickPanel"); bump(n => n + 1); }}) : null)),
            footnote("note", "Updates Discord's real UserSettingsProto (#4831) directly without restarting.")
        ].filter(Boolean));
    }

    // 63. Built-in Theme Gallery (amoledPreset): 6 curated offline palettes + accent overrides through Custom Themes & SystemColors.
    const AMOLED_ACCENTS = {
        blurple:["#5865f2", "#4752c4", "#7983f5"],
        emerald:["#23a55a", "#1a7f45", "#43c478"],
        crimson:["#da373c", "#a1282c", "#f26b6f"],
        mono:["#e3e5e8", "#b5bac1", "#ffffff"]
    };
    const THEME_GALLERY_PALETTES = {
        amoled:{name:"Pitch-Black AMOLED", bg:"#000000", sec:"#08080a", card:"#0a0a0d", raised:"#101014", sel:"#2c2f3a", input:"#121217", text:"#f2f3f5", muted:"#8e929c", header:"#ffffff", border:"#1e1f22"},
        catppuccin:{name:"Catppuccin Mocha", bg:"#1e1e2e", sec:"#181825", card:"#24273a", raised:"#313244", sel:"#3b3e52", input:"#2b2c3d", text:"#cdd6f4", muted:"#a6adc8", header:"#ffffff", border:"#313244"},
        dracula:{name:"Dracula", bg:"#282a36", sec:"#21222c", card:"#2f3241", raised:"#383a59", sel:"#44475a", input:"#343746", text:"#f8f8f2", muted:"#bd93f9", header:"#ffffff", border:"#44475a"},
        nord:{name:"Nord Frost", bg:"#2e3440", sec:"#242933", card:"#3b4252", raised:"#434c5e", sel:"#4c566a", input:"#3b4252", text:"#eceff4", muted:"#d8dee9", header:"#ffffff", border:"#4c566a"},
        midnight:{name:"Midnight Navy", bg:"#0b1021", sec:"#070a15", card:"#121931", raised:"#182242", sel:"#1f2b4d", input:"#151d38", text:"#e6edf7", muted:"#8b9dc3", header:"#ffffff", border:"#1f2b4d"},
        rosepine:{name:"Ros\u00E9 Pine", bg:"#191724", sec:"#1f1d2e", card:"#26233a", raised:"#2f2b47", sel:"#393552", input:"#26233a", text:"#e0def4", muted:"#908caa", header:"#ffffff", border:"#403d52"}
    };
    const AMOLED_CUSTOM_PRESETS = ["#5865F2", "#23A55A", "#EB459E", "#FEE75C", "#ED4245", "#00B0F4", "#F97316", "#A855F7"];
    function parseHexRgb(hex) {
        const s = /^#?[0-9a-fA-F]{6}$/.test(String(hex || "").trim()) ? String(hex).trim().replace(/^#/, "") : "5865F2";
        return [parseInt(s.slice(0, 2), 16), parseInt(s.slice(2, 4), 16), parseInt(s.slice(4, 6), 16)];
    }
    function rgbToHexStr(r, g, b) {
        const clampHex = n => Math.max(0, Math.min(255, Math.round(n))).toString(16).padStart(2, "0").toUpperCase();
        return "#" + clampHex(r) + clampHex(g) + clampHex(b);
    }
    function shiftHex(hex, delta) {
        const [r, g, b] = parseHexRgb(hex);
        return rgbToHexStr(r + delta, g + delta, b + delta);
    }
    function amoledAccentRamp(accKey, customHex) {
        if (accKey === "custom") {
            const c = /^#?[0-9a-fA-F]{6}$/.test(String(customHex || "").trim()) ? ("#" + String(customHex).trim().replace(/^#/, "")).toUpperCase() : "#5865F2";
            return [c, shiftHex(c, -36), shiftHex(c, 40)];
        }
        return AMOLED_ACCENTS[accKey] || AMOLED_ACCENTS.blurple;
    }
    function amoledThemeSpec() {
        const pal = THEME_GALLERY_PALETTES[settings.amoledPresetPalette] || THEME_GALLERY_PALETTES.amoled;
        const acc = amoledAccentRamp(settings.amoledPresetAccent, settings.amoledPresetCustomHex);
        const sel = pal.sel || pal.raised;
        const elev = settings.amoledPresetElevation || "flat";
        const cardColor = elev === "elevated" ? shiftHex(pal.card, 14) : elev === "subtle" ? shiftHex(pal.card, 6) : pal.card;
        const raisedColor = elev === "elevated" ? shiftHex(pal.raised, 16) : elev === "subtle" ? shiftHex(pal.raised, 8) : pal.raised;
        const stStyle = settings.amoledPresetStatusStyle || "standard";
        const posColor = stStyle === "accent" ? acc[0] : stStyle === "pastel" ? "#77e5a8" : "#23A55A";
        const warnColor = stStyle === "accent" ? acc[2] : stStyle === "pastel" ? "#ffd27a" : "#F0B232";
        const errColor = stStyle === "pastel" ? "#ff8a8e" : "#F23F43";
        patchHit("amoledPreset");
        return {
            id:"bettercord-builtin-" + (settings.amoledPresetPalette || "amoled"),
            name:pal.name,
            authors:"Bettercord",
            rawColors:{
                PRIMARY_600:pal.bg, PRIMARY_630:pal.bg, PRIMARY_660:pal.sec, PRIMARY_700:pal.sec,
                PRIMARY_800:pal.bg, PRIMARY_560:cardColor, PRIMARY_530:raisedColor, PRIMARY_500:pal.input,
                BRAND_500:acc[0], BRAND_560:acc[1], BRAND_400:acc[2]
            },
            semanticColors:{
                BACKGROUND_PRIMARY:[pal.bg], BACKGROUND_SECONDARY:[pal.sec], BACKGROUND_SECONDARY_ALT:[cardColor],
                BACKGROUND_TERTIARY:[pal.sec], BACKGROUND_FLOATING:[cardColor], BACKGROUND_MOBILE_PRIMARY:[pal.bg],
                BACKGROUND_MOBILE_SECONDARY:[pal.sec], BACKGROUND_BASE_LOW:[pal.bg], BACKGROUND_BASE_LOWER:[pal.sec],
                BACKGROUND_BASE_LOWEST:[pal.bg], BG_BASE_PRIMARY:[pal.bg], BG_BASE_SECONDARY:[pal.sec],
                BG_BASE_TERTIARY:[pal.sec], BG_SURFACE_OVERLAY:[cardColor], BG_SURFACE_RAISED:[raisedColor],
                MOBILE_CHANNEL_ITEM_BACKGROUND_SELECTED:[sel], INTERACTIVE_BACKGROUND_SELECTED:[sel],
                BACKGROUND_MODIFIER_SELECTED:[sel], BG_MODIFIER_SELECTED:[sel],
                BACKGROUND_MODIFIER_ACTIVE:[sel], BG_MODIFIER_ACTIVE:[sel],
                INTERACTIVE_BACKGROUND_ACTIVE:[sel], BACKGROUND_MOD_STRONG:[sel],
                CHAT_BACKGROUND:[pal.bg], CHANNEL_BACKGROUND_DEFAULT:[pal.bg], CARD_BACKGROUND_DEFAULT:[cardColor],
                CARD_PRIMARY_BG:[cardColor], CARD_SECONDARY_BG:[raisedColor], CHANNELTEXTAREA_BACKGROUND:[pal.input],
                TEXT_NORMAL:[pal.text], TEXT_MUTED:[pal.muted], HEADER_PRIMARY:[pal.header], HEADER_SECONDARY:[pal.muted],
                TEXT_POSITIVE:[posColor], TEXT_WARNING:[warnColor], TEXT_DANGER:[errColor]
            }
        };
    }
    function ThemeGalleryPreview(props) {
        const pal = THEME_GALLERY_PALETTES[props.palette] || THEME_GALLERY_PALETTES.amoled;
        const acc = amoledAccentRamp(props.accent, props.customHex);
        const [ar, ag, ab] = parseHexRgb(acc[0]);
        const accentFg = (ar * 299 + ag * 587 + ab * 114) / 1000 > 165 ? "#000000" : "#ffffff";
        return el(RN.View, {key:"preview", style:{backgroundColor:pal.bg, borderRadius:14, borderWidth:1, borderColor:pal.border, overflow:"hidden"}},
            el(RN.View, {style:{backgroundColor:pal.sec, paddingHorizontal:12, paddingVertical:10, borderBottomWidth:1, borderBottomColor:pal.border, flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8}},
                    el(RN.View, {style:{width:10, height:10, borderRadius:5, backgroundColor:acc[0]}}),
                    el(RN.Text, {style:{color:pal.header, fontWeight:"700", fontSize:14}}, pal.name)),
                el(RN.View, {style:{paddingHorizontal:8, paddingVertical:3, borderRadius:999, backgroundColor:acc[0]}},
                    el(RN.Text, {style:{color:accentFg, fontWeight:"700", fontSize:12}}, props.on ? tr("Active") : tr("Preview")))),
            el(RN.View, {style:{padding:12, gap:8}},
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8}},
                    el(RN.View, {style:{width:26, height:26, borderRadius:13, backgroundColor:acc[0], alignItems:"center", justifyContent:"center"}},
                        el(RN.Text, {style:{color:accentFg, fontWeight:"700", fontSize:12}}, "A")),
                    el(RN.View, {style:{flex:1}},
                        el(RN.Text, {style:{color:pal.header, fontWeight:"600", fontSize:13}}, "Alex"),
                        el(RN.Text, {style:{color:pal.text, fontSize:12}}, tr("Zero external URLs, instant offline theme.")))),
                el(RN.View, {style:{backgroundColor:pal.input, borderRadius:10, paddingHorizontal:10, paddingVertical:7, flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                    el(RN.Text, {style:{color:pal.muted, fontSize:12}}, tr("Message #general")),
                    el(RN.Text, {style:{color:acc[2], fontWeight:"700", fontSize:12}}, pal.bg))));
    }
    function AmoledPresetSettings() {
        useSettings("amoledPreset");
        useLanguage();
        const curCustom = /^#[0-9A-F]{6}$/.test(settings.amoledPresetCustomHex || "") ? settings.amoledPresetCustomHex : "#5865F2";
        const [hexDraft, setHexDraft] = React.useState(curCustom);
        React.useEffect(() => { setHexDraft(curCustom); }, [curCustom]);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("amoledPreset"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const palKey = settings.amoledPresetPalette || "amoled";
        const accKey = settings.amoledPresetAccent || "blurple";
        const [cr, cg, cb] = parseHexRgb(curCustom);
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const stepChannel = (chIdx, delta) => {
            if (!on) return;
            const ch = [cr, cg, cb];
            ch[chIdx] = Math.max(0, Math.min(255, ch[chIdx] + delta));
            const next = rgbToHexStr(ch[0], ch[1], ch[2]);
            setSetting("amoledPresetCustomHex", next);
        };
        const rgbRow = (label, idx, val) => Row ? el(Row, {key:"rgb-" + idx, label:label + ": " + val,
            trailing:el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                el(Press, {onPress:() => stepChannel(idx, -16), disabled:!on, style:{paddingHorizontal:10, paddingVertical:5, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#ffffff", fontWeight:"700"}}, "-16")),
                el(Press, {onPress:() => stepChannel(idx, 16), disabled:!on, style:{paddingHorizontal:10, paddingVertical:5, borderRadius:8, backgroundColor:"#2b2d31"}}, el(RN.Text, {style:{color:"#ffffff", fontWeight:"700"}}, "+16")))}) : null;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(17540, "EyeDropperIcon"), "amoledPreset"),
            el(ThemeGalleryPreview, {key:"preview", palette:palKey, accent:accKey, customHex:curCustom, on}),
            radioGroup(ui, "palette", "Theme palette", "amoledPresetPalette", on, [
                ["amoled", "Pitch-Black AMOLED", "Pure #000000 OLED black to save battery on AMOLED displays."],
                ["catppuccin", "Catppuccin Mocha", "Warm pastel dark slate (#1E1E2E) with soft contrast."],
                ["dracula", "Dracula", "Iconic violet-tinted dark theme (#282A36)."],
                ["nord", "Nord Frost", "Arctic blue-gray (#2E3440) palette with crisp frost text."],
                ["midnight", "Midnight Navy", "Deep oceanic navy (#0B1021) for late-night reading."],
                ["rosepine", "Ros\u00E9 Pine", "Muted plum-black (#191724) with gentle warm tones."]
            ]),
            radioGroup(ui, "accent", "Accent highlight color", "amoledPresetAccent", on, [
                ["blurple", "Discord Blurple", "Classic #5865F2 highlights."],
                ["emerald", "OLED Emerald", "Crisp #23A55A green accent."],
                ["crimson", "OLED Crimson", "High-contrast #DA373C red accent."],
                ["mono", "Pure Monochrome", "Minimalist white and silver accents."],
                ["custom", "Custom color", "Pick any hex color or tune R/G/B and quick swatches."]
            ]),
            accKey === "custom" ? el(Group, {key:"custom-acc", title:tr("Custom accent color")},
                el(RN.View, {key:"swatches", style:{flexDirection:"row", flexWrap:"wrap", gap:8, padding:12}},
                    AMOLED_CUSTOM_PRESETS.map(hex => el(Press, {key:hex, disabled:!on, onPress:() => { haptic("SELECTION"); setSetting("amoledPresetCustomHex", hex); },
                        style:{width:30, height:30, borderRadius:15, backgroundColor:hex, borderWidth:curCustom === hex ? 2.5 : 1, borderColor:curCustom === hex ? "#ffffff" : "rgba(255,255,255,0.22)"}}))),
                el(RN.View, {key:"hexbox", style:{flexDirection:"row", alignItems:"center", gap:8, paddingHorizontal:12, paddingBottom:10}},
                    el(RN.View, {style:{width:28, height:28, borderRadius:8, backgroundColor:curCustom, borderWidth:1, borderColor:"rgba(255,255,255,0.25)"}}),
                    el(RN.View, {style:{flex:1}}, ui.TextInput ? el(ui.TextInput, {value:hexDraft, onChange:t => setHexDraft(String(t || "").toUpperCase()), placeholder:"#5865F2", maxLength:7, editable:on}) :
                        el(RN.TextInput, {value:hexDraft, onChangeText:t => setHexDraft(String(t || "").toUpperCase()), placeholder:"#5865F2", maxLength:7, editable:on, style:{color:"#f2f3f5", fontSize:15, paddingVertical:6}})),
                    el(Press, {disabled:!on, onPress:() => { if (!setSetting("amoledPresetCustomHex", hexDraft)) showProblem("Invalid hex", tr("Enter a 6-digit hex code like #5865F2.")); else haptic("SELECTION"); },
                        style:{paddingHorizontal:12, paddingVertical:8, borderRadius:10, backgroundColor:"#5865F2"}}, el(RN.Text, {style:{color:"#ffffff", fontWeight:"700", fontSize:13}}, tr("Apply")))),
                rgbRow(tr("Red"), 0, cr),
                rgbRow(tr("Green"), 1, cg),
                rgbRow(tr("Blue"), 2, cb)) : null,
            radioGroup(ui, "elev", "Surface & card elevation", "amoledPresetElevation", on, [
                ["flat", "Flat (Pure OLED)", "Keeps cards blended tightly with the dark canvas."],
                ["subtle", "Subtle lift", "Slightly lighter card rows and buttons for clearer separation."],
                ["elevated", "Elevated cards", "Brighter card surfaces with sharper panel hierarchy."]
            ]),
            radioGroup(ui, "ststyle", "Status & feedback colors", "amoledPresetStatusStyle", on, [
                ["standard", "Standard Discord", "Classic green/amber/red indicators."],
                ["pastel", "Soft Pastel", "Softer low-glare status greens, ambers, and reds."],
                ["accent", "Match accent color", "Uses your chosen accent ramp for positive indicators."]
            ]),
            footnote("note", "Zero external URL needed. Applies across React Native UI and native Android chat surfaces; any active installed Custom Theme takes priority.")
        ].filter(Boolean));
    }

    // 64. Scheduled Quiet Hours (quietHours): composes with #13782 shouldNotify & #13794 playInAppMessageSound.
    function quietHoursActive() {
        const start = Number(settings.quietHoursStart);
        const end = Number(settings.quietHoursEnd);
        if (!Number.isFinite(start) || !Number.isFinite(end) || start === end) return false;
        const hr = new Date().getHours();
        return start < end ? (hr >= start && hr < end) : (hr >= start || hr < end);
    }
    function quietHoursFormat(h) {
        const n = Math.max(0, Math.min(23, Math.floor(Number(h) || 0)));
        return (n < 10 ? "0" : "") + n + ":00";
    }
    function QuietHoursSettings() {
        useSettings("quietHours");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("quietHours"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const active = on && quietHoursActive();
        const stepHour = (key, delta) => () => {
            if (!on) return;
            const cur = Number(settings[key]) || 0;
            setSetting(key, (cur + delta + 24) % 24);
            haptic("SELECTION");
        };
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(11631, "BellZIcon"), "quietHours"),
            statusCard("qh-st", active ? tr("Quiet hours are active right now ({start} - {end}).", {start:quietHoursFormat(settings.quietHoursStart), end:quietHoursFormat(settings.quietHoursEnd)}) :
                tr("Scheduled daily from {start} to {end}.", {start:quietHoursFormat(settings.quietHoursStart), end:quietHoursFormat(settings.quietHoursEnd)}),
                {title:active ? tr("Quiet Hours Active") : tr("Quiet Hours Scheduled"), IconComponent:bcIcon(11631, "BellZIcon"), accent:active}),
            el(Group, {key:"sched", title:tr("Daily window (24-hour clock)")},
                Row ? el(Row, {key:"start", label:tr("Start time: {time}", {time:quietHoursFormat(settings.quietHoursStart)}), subLabel:tr("Tap to advance by 1 hour"),
                    icon:rowIcon(5980, "ClockIcon"), onPress:stepHour("quietHoursStart", 1)}) : null,
                Row ? el(Row, {key:"end", label:tr("End time: {time}", {time:quietHoursFormat(settings.quietHoursEnd)}), subLabel:tr("Tap to advance by 1 hour"),
                    icon:rowIcon(5980, "ClockIcon"), onPress:stepHour("quietHoursEnd", 1)}) : null),
            radioGroup(ui, "mode", "During quiet hours", "quietHoursMode", on, [
                ["both", "Mute in-app banners and sounds", "Blocks both top pop-up banners and message chimes while Discord is open."],
                ["sound", "Mute sounds only (keep banners)", "Silences in-app message sounds while still showing silent banners."]
            ]),
            footnote("note", "Does not change your Discord online status. Android background push notifications follow your OS Do Not Disturb settings.")
        ].filter(Boolean));
    }

    // 65. Share Message as Quote (shareAsQuote): #10107 message hold menu + Android native RN.Share sheet.
    function shareAsQuoteSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("shareAsQuote") || !React || !tree || !message) return tree;
        const content = typeof message.content === "string" ? message.content.trim() : "";
        if (!content) return tree;
        return sheetAddRow(tree, props, "bettercord-share-quote", tr("Share as quote"), bcIcon(15023, "QuoteIcon"), () => {
            patchHit("shareAsQuote");
            const author = (message.author && (message.author.globalName || message.author.username)) || tr("Unknown");
            let dateStr = "";
            try {
                const ts = message.timestamp ? new Date(message.timestamp) : null;
                if (ts && !isNaN(ts.getTime())) dateStr = ts.toLocaleDateString();
            } catch (_) { void _; }
            const quoted = content.split("\n").map(line => "> " + line).join("\n");
            const meta = settings.shareAsQuoteMeta ? ("\n\u2014 " + author + (dateStr ? " (" + dateStr + ")" : "")) : "";
            const full = quoted + meta;
            if (RN && RN.Share && typeof RN.Share.share === "function") {
                Promise.resolve().then(() => RN.Share.share({message:full})).catch(() => saveMediaCopyUrl("Quote copied", full));
            } else {
                saveMediaCopyUrl("Quote copied", full);
            }
        });
    }
    function ShareAsQuoteSettings() {
        useSettings("shareAsQuote");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("shareAsQuote"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(15023, "QuoteIcon"), "shareAsQuote"),
            el(Group, {key:"opts", title:tr("Quote format")},
                switchRow(Switch, "shareAsQuoteMeta", "Include author name and date", "Appends \"— Author (date)\" under the quoted message text.", rowIcon(15023, "QuoteIcon"))),
            footnote("note", "Hold any text message and tap Share as quote to send it to any app via Android's share sheet.")
        ].filter(Boolean));
    }

    // 66. Voice Volume Boost (voiceVolumeBoost): raises VolumeSlider (#13019), TableSliderRow (#15762), and SettingBuilders (#12408) caps above 200%,
    // clamps PreloadedUserSettings proto sync (#16576) to 200 so Discord doesn't zero >200% volumes (#26), and caps WebRTC gain at 9.5f (#6098).
    const voiceBoostState = { map: new Map() };
    function voiceBoostKey(ctx, userId) { return String(ctx || "default") + ":" + String(userId || ""); }
    function voiceBoostSetCached(ctx, userId, vol) {
        const k = voiceBoostKey(ctx, userId);
        if (vol > 200) {
            if (voiceBoostState.map.size >= 256) voiceBoostState.map.delete(voiceBoostState.map.keys().next().value);
            voiceBoostState.map.set(k, Math.min(vol, 950));
        } else {
            voiceBoostState.map.delete(k);
        }
    }
    function voiceBoostUpdatePending(orig, self, args) {
        const patch = args[2];
        if (!enabled("voiceVolumeBoost") || !patch || typeof patch !== "object" || typeof patch.volume !== "number" || patch.volume <= 200) {
            return orig.apply(self, args);
        }
        patchHit("voiceVolumeBoost");
        const next = Array.from(args);
        next[2] = cloneRecord(patch, {volume:200});
        return orig.apply(self, next);
    }
    function voiceBoostSetLocalVolume(orig, self, args) {
        if (!enabled("voiceVolumeBoost")) return orig.apply(self, args);
        const userId = args[0], vol = args[1], ctx = args[2] || "default";
        if (typeof vol === "number") {
            const clamped = vol > 200 ? Math.min(vol, 950) : vol;
            voiceBoostSetCached(ctx, userId, clamped);
            if (clamped !== vol) {
                patchHit("voiceVolumeBoost");
                const next = Array.from(args);
                next[1] = clamped;
                return orig.apply(self, next);
            }
        }
        return orig.apply(self, args);
    }
    function voiceBoostMediaEngineGet(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("voiceVolumeBoost")) return res;
        const k = voiceBoostKey(args[1] || "default", args[0]);
        const boosted = voiceBoostState.map.get(k);
        if (typeof boosted === "number" && boosted > 200) { patchHit("voiceVolumeBoost"); return boosted; }
        const defBoost = Number(settings.voiceVolumeBoostDefault) || 100;
        if (!voiceBoostState.map.has(k) && defBoost > 100 && res === 100) {
            patchHit("voiceVolumeBoost");
            return defBoost;
        }
        return res;
    }
    function voiceBoostConnHook(exports) {
        const Conn = exports && exports.default;
        const proto = Conn && Conn.prototype;
        if (!proto || proto.__bcVoiceBoosted) return exports;
        proto.__bcVoiceBoosted = true;
        if (typeof proto.setLocalVolume === "function") {
            const origSet = proto.setLocalVolume;
            proto.setLocalVolume = function (userId, volume) {
                if (enabled("voiceVolumeBoost") && typeof volume === "number" && volume <= 200) {
                    const k = voiceBoostKey(this && this.context, userId);
                    const boosted = voiceBoostState.map.get(k);
                    if (typeof boosted === "number" && boosted > 200) {
                        patchHit("voiceVolumeBoost");
                        return origSet.call(this, userId, boosted);
                    }
                    const defBoost = Number(settings.voiceVolumeBoostDefault) || 100;
                    if (!voiceBoostState.map.has(k) && defBoost > 100 && volume === 100) {
                        patchHit("voiceVolumeBoost");
                        return origSet.call(this, userId, defBoost);
                    }
                }
                return origSet.apply(this, arguments);
            };
        }
        if (typeof proto.getLocalVolume === "function") {
            const origGet = proto.getLocalVolume;
            proto.getLocalVolume = function (userId) {
                const res = origGet.apply(this, arguments);
                if (enabled("voiceVolumeBoost") && typeof res === "number" && res > 9.5) {
                    patchHit("voiceVolumeBoost");
                    return 9.5;
                }
                return res;
            };
        }
        return exports;
    }
    function voiceVolumeBoostProps(props) {
        if (!enabled("voiceVolumeBoost") || !props || typeof props !== "object") return props;
        const cap = Number(settings.voiceVolumeBoostMax) || 400;
        const curMax = typeof props.maxVolume === "number" ? props.maxVolume : 200;
        if (curMax >= cap) return props;
        patchHit("voiceVolumeBoost");
        return cloneRecord(props, {maxVolume:cap});
    }
    function voiceVolumeBoostSliderProps(props) {
        if (!enabled("voiceVolumeBoost") || !props || typeof props !== "object") return props;
        if (props.maxValue !== 200 || typeof props.formatValue !== "function") return props;
        const cap = Number(settings.voiceVolumeBoostMax) || 400;
        if (cap <= 200) return props;
        patchHit("voiceVolumeBoost");
        return cloneRecord(props, {maxValue:cap});
    }
    function voiceVolumeBoostPatchSliderObj(obj) {
        if (!obj || typeof obj !== "object" || obj.maximum !== 200) return obj;
        const origMax = obj.maximum;
        const next = Object.assign({}, obj);
        safeDefineProperty(next, "maximum", {
            enumerable: true,
            configurable: true,
            get: () => {
                if (!enabled("voiceVolumeBoost")) return origMax;
                patchHit("voiceVolumeBoost");
                const cap = Number(settings.voiceVolumeBoostMax) || 400;
                return cap > origMax ? cap : origMax;
            }
        });
        return next;
    }
    function voiceVolumeBoostBuilder(orig, self, args) {
        const res = orig.apply(self, args);
        return voiceVolumeBoostPatchSliderObj(res);
    }
    function VoiceVolumeBoostSettings() {
        useSettings("voiceVolumeBoost");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("voiceVolumeBoost"), Group = ui.TableRowGroup || RN.View;
        const savedCount = voiceBoostState.map.size;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(6826, "VoiceNormalIcon"), "voiceVolumeBoost"),
            radioGroup(ui, "cap", "Maximum voice slider volume", "voiceVolumeBoostMax", on, [
                [300, "300% (1.5x stock max)", "Moderate boost for quiet microphones."],
                [400, "400% (Recommended)", "Double Discord's normal 200% per-user cap."],
                [500, "500% (Extreme boost)", "Maximum gain; may clip on loud microphones."]
            ]),
            radioGroup(ui, "defboost", "Default speaker volume", "voiceVolumeBoostDefault", on, [
                [100, "100% (Stock default)", "Keeps standard speaker level unless you boost someone manually."],
                [150, "150% (Slightly louder)", "Starts untouched speakers at 150% volume."],
                [200, "200% (Loud)", "Starts untouched speakers at 200% volume automatically."]
            ]),
            el(Group, {key:"manage", title:tr("Manage")},
                actionRow(ui, "clr-boosts", tr("Clear saved speaker boosts ({n})", {n:savedCount}),
                    tr("Resets all cached >200% speaker boosts for this session."), () => {
                        haptic("SELECTION");
                        voiceBoostState.map.clear();
                        reviewToast(ui, "Saved speaker boosts cleared", bcIcon(7683, "CircleCheckIcon"));
                        notify("voiceVolumeBoost");
                    }, !on || !savedCount, false, rowIcon(5978, "TrashIcon"))),
            footnote("note", "Raises maxVolume on Discord's VolumeSlider (#11654) for users and streams. Audio gain is applied locally by WebRTC.")
        ].filter(Boolean));
    }

    // 67. Voice Call Sleep Timer (voiceSleepTimer): #6666 disconnect + #4906 SelectedChannelStore + #584.
    const sleepTimerState = {subscribed:false, timer:null, warnTimer:null, endsAt:0};
    function voiceSleepCancel(silent) {
        if (sleepTimerState.timer && typeof global.clearTimeout === "function") global.clearTimeout(sleepTimerState.timer);
        if (sleepTimerState.warnTimer && typeof global.clearTimeout === "function") global.clearTimeout(sleepTimerState.warnTimer);
        sleepTimerState.timer = null; sleepTimerState.warnTimer = null; sleepTimerState.endsAt = 0;
        notify("voiceSleepTimer");
        if (!silent) reviewToast(reviewUI(), "Sleep timer cancelled", bcIcon(5980, "ClockIcon"));
    }
    function voiceSleepStart(minutes) {
        if (!enabled("voiceSleepTimer")) return;
        const mins = Math.max(1, Math.min(180, Number(minutes) || settings.voiceSleepTimerMinutes || 30));
        voiceSleepCancel(true);
        const ms = mins * 60000;
        sleepTimerState.endsAt = Date.now() + ms;
        if (ms > 60000) {
            sleepTimerState.warnTimer = later(() => {
                if (sleepTimerState.endsAt > 0 && enabled("voiceSleepTimer")) {
                    reviewToast(reviewUI(), "Voice sleep timer: 1 minute left", bcIcon(5980, "ClockIcon"));
                }
            }, ms - 60000);
        }
        sleepTimerState.timer = later(() => {
            sleepTimerState.timer = null; sleepTimerState.warnTimer = null; sleepTimerState.endsAt = 0;
            try {
                const vc = inspectedExport(6074, "default");
                const sel = inspectedExport(5147, "default");
                const inVoice = sel && typeof sel.getVoiceChannelId === "function" ? sel.getVoiceChannelId() : null;
                if (inVoice && vc && typeof vc.disconnect === "function") {
                    vc.disconnect();
                    patchHit("voiceSleepTimer");
                    reviewToast(reviewUI(), "Sleep timer disconnected you from voice", bcIcon(5980, "ClockIcon"));
                }
            } catch (e) { dlog("W", "voiceSleepTimer", e); }
            notify("voiceSleepTimer");
        }, ms);
        patchHit("voiceSleepTimer");
        notify("voiceSleepTimer");
        reviewToast(reviewUI(), tr("Voice sleep timer set for {n} min", {n:mins}), bcIcon(5980, "ClockIcon"));
    }
    function voiceSleepInit(d) {
        if (sleepTimerState.subscribed || !d || typeof d.subscribe !== "function") return;
        sleepTimerState.subscribed = true;
        try {
            d.subscribe("VOICE_CHANNEL_SELECT", ev => { if (!ev || !ev.channelId) voiceSleepCancel(true); });
            d.subscribe("LOGOUT", () => voiceSleepCancel(true));
        } catch (e) { dlog("W", "voiceSleepTimer", e); }
    }
    function VoiceSleepTimerSettings() {
        useSettings("voiceSleepTimer");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("voiceSleepTimer"), Group = ui.TableRowGroup || RN.View;
        const leftMin = sleepTimerState.endsAt > Date.now() ? Math.ceil((sleepTimerState.endsAt - Date.now()) / 60000) : 0;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5980, "ClockIcon"), "voiceSleepTimer"),
            leftMin > 0 ? statusCard("slp-on", tr("Disconnects your current voice call in about {n} min.", {n:leftMin}),
                {title:tr("Sleep Timer Running"), IconComponent:bcIcon(5980, "ClockIcon"), accent:true}) : null,
            radioGroup(ui, "dur", "Timer duration", "voiceSleepTimerMinutes", on, [
                [15, "15 minutes", "Quick power nap timer."],
                [30, "30 minutes (Recommended)", "Default sleep countdown."],
                [45, "45 minutes", "Three-quarter hour countdown."],
                [60, "60 minutes", "One hour countdown."],
                [90, "90 minutes", "One and a half hours."],
                [120, "120 minutes", "Two hours."]
            ]),
            el(Group, {key:"act", title:tr("Controls")},
                actionRow(ui, "slp-go", tr("Start sleep timer ({n} min)", {n:settings.voiceSleepTimerMinutes || 30}), "Starts the countdown for your current voice call.", () => voiceSleepStart(settings.voiceSleepTimerMinutes), !on),
                leftMin > 0 ? actionRow(ui, "slp-stop", "Cancel active sleep timer", "Stops the running countdown.", () => voiceSleepCancel(false), false, true) : null),
            footnote("note", "Automatically cancels if you leave the voice channel manually before the timer ends.")
        ].filter(Boolean));
    }

