    function cloneTree(node, change, depth, isDone) {
        if (!node || typeof node !== "object" || depth > 24 || isDone && isDone()) return node;
        if (Array.isArray(node)) {
            let children = node;
            for (let i = 0; i < node.length; i++) {
                if (isDone && isDone()) break;
                const item = node[i];
                if (!item || typeof item !== "object") continue;
                const child = cloneTree(item, change, depth + 1, isDone);
                if (child !== item) {
                    if (children === node) children = node.slice();
                    children[i] = child;
                }
            }
            return children;
        }
        const nodeProps = node.props;
        if (!nodeProps) return node;
        const rawChildren = nodeProps.children;
        const children = rawChildren && typeof rawChildren === "object" ? cloneTree(rawChildren, change, depth + 1, isDone) : rawChildren;
        let props = children !== rawChildren ? cloneRecord(nodeProps, { children }) : nodeProps;
        if (isDone && isDone()) return props === nodeProps ? node : React.cloneElement(node, props);
        props = change(node, props);
        return props === nodeProps ? node : React.cloneElement(node, props);
    }
    function copyBio(orig, self, args) {
        const expandOn = features.expandBios && enabled("expandBios");
        let nextArgs = args;
        if (expandOn && args[0] && typeof args[0] === "object" && args[0].lineClamp != null) {
            nextArgs = Array.from(args);
            nextArgs[0] = Object.assign({}, args[0], { lineClamp: undefined });
            patchHit("expandBios");
        }
        const result = orig.apply(self, nextArgs);
        const copyOn = features.copyBios && enabled("copyBios");
        if (copyOn) patchHit("copyBios");
        if ((!copyOn && !expandOn) || !React || !RN) return result;
        return cloneTree(result, function (node, props) {
            let changed = false, patch = null;
            if (expandOn && (props.lineClamp != null || (props.numberOfLines != null && props.numberOfLines > 0))) {
                patch = cloneRecord(props, { lineClamp: undefined, numberOfLines: undefined });
                changed = true;
            }
            if (copyOn && (node === result || node.type === RN.Text || typeof props.children === "string") && props.selectable !== true) {
                patch = Object.assign({}, patch || props, { selectable: true });
                changed = true;
            }
            return changed ? patch : props;
        }, 0);
    }
    // All guild channel types formatted as lowercase hyphenated slugs in computeChannelName (5521 fn 35098):
    // GUILD_TEXT (0), GUILD_ANNOUNCEMENT (5), GUILD_STORE (6), GUILD_DIRECTORY (14), GUILD_FORUM (15), GUILD_MEDIA (16), GUILD_APP (21).
    const DASHLESS_TYPES = new Set([0, 5, 6, 14, 15, 16, 21]);
    const FALSE_FN = () => false;
    // Clean channel names (#95): channel and category names lose the emoji, dividers and fancy fonts servers decorate
    // them with ("🎫┃quick-help" -> "quick-help", "🛠️ | SUPPORT & RESOURCE | 🛠️" -> "SUPPORT & RESOURCE",
    // "𝓰𝓮𝓷𝓮𝓻𝓪𝓵" -> "general"). Only what Discord draws changes: the channel record, links, mentions you send and search
    // all keep the real name. A name made only of emoji or symbols is left as it is, so no channel ever goes blank.
    // Guild channels and categories only (threads and forum posts have free-text titles, DMs have people's names).
    // Spaces instead of dashes (once its own feature, Spaces in channel names) is one more option here: "general chat".
    const CLEAN_TYPES = new Set([0, 2, 4, 5, 6, 13, 14, 15, 16, 21]);
    // Emoji_Presentation code points outside the 1F000 planes: drawn as emoji even without U+FE0F.
    const CLEAN_EMOJI_BMP = new Set([0x231a, 0x231b, 0x23e9, 0x23ea, 0x23eb, 0x23ec, 0x23f0, 0x23f3, 0x25fd, 0x25fe, 0x2614, 0x2615,
        0x2648, 0x2649, 0x264a, 0x264b, 0x264c, 0x264d, 0x264e, 0x264f, 0x2650, 0x2651, 0x2652, 0x2653, 0x267f, 0x2693, 0x26a1, 0x26aa, 0x26ab,
        0x26bd, 0x26be, 0x26c4, 0x26c5, 0x26ce, 0x26d4, 0x26ea, 0x26f2, 0x26f3, 0x26f5, 0x26fa, 0x26fd, 0x2705, 0x270a, 0x270b, 0x2728, 0x274c,
        0x274e, 0x2753, 0x2754, 0x2755, 0x2757, 0x2795, 0x2796, 0x2797, 0x27b0, 0x27bf, 0x2b1b, 0x2b1c, 0x2b50, 0x2b55, 0x00a9, 0x00ae, 0x203c,
        0x2049, 0x2122, 0x2139, 0x3030, 0x303d, 0x3297, 0x3299]);
    // Letterlike stand-ins Unicode uses for the holes in its math alphabets (italic h, script B, double-struck R...).
    const CLEAN_LETTERLIKE = {0x210e:"h", 0x212c:"B", 0x2130:"E", 0x2131:"F", 0x210b:"H", 0x2110:"I", 0x2112:"L", 0x2133:"M", 0x211b:"R",
        0x212f:"e", 0x210a:"g", 0x2134:"o", 0x212d:"C", 0x210c:"H", 0x2111:"I", 0x211c:"R", 0x2128:"Z", 0x2102:"C", 0x210d:"H", 0x2115:"N",
        0x2119:"P", 0x211a:"Q", 0x211d:"R", 0x2124:"Z"};
    const CLEAN_SMALL_CAPS = "\u1d00\u0299\u1d04\u1d05\u1d07\ua730\u0262\u029c\u026a\u1d0a\u1d0b\u029f\u1d0d\u0274\u1d0f\u1d18\u01eb\u0280\ua731\u1d1b\u1d1c\u1d20\u1d21x\u028f\u1d22";
    // Plain ASCII for a fancy letter or digit, or null. 𝐀-𝚣 are 13 styles of 52 letters from U+1D400, 𝟎-𝟿 5 styles of 10 digits.
    function cleanPlainLetter(cp) {
        if (cp >= 0x1d400 && cp <= 0x1d6a3) { const i = (cp - 0x1d400) % 52; return String.fromCharCode(i < 26 ? 65 + i : 71 + i); }
        if (cp >= 0x1d7ce && cp <= 0x1d7ff) return String.fromCharCode(48 + (cp - 0x1d7ce) % 10);
        if (cp >= 0xff10 && cp <= 0xff19 || cp >= 0xff21 && cp <= 0xff3a || cp >= 0xff41 && cp <= 0xff5a) return String.fromCharCode(cp - 0xfee0);
        if (cp >= 0x24b6 && cp <= 0x24cf) return String.fromCharCode(65 + cp - 0x24b6);
        if (cp >= 0x24d0 && cp <= 0x24e9) return String.fromCharCode(97 + cp - 0x24d0);
        if (cp >= 0x249c && cp <= 0x24b5) return String.fromCharCode(97 + cp - 0x249c);
        if (cp >= 0x2460 && cp <= 0x2468) return String.fromCharCode(49 + cp - 0x2460);
        if (cp >= 0x2776 && cp <= 0x277e) return String.fromCharCode(49 + cp - 0x2776);
        if (cp >= 0x1f130 && cp <= 0x1f149) return String.fromCharCode(65 + cp - 0x1f130);
        if (cp >= 0x1f150 && cp <= 0x1f169) return String.fromCharCode(65 + cp - 0x1f150);
        if (cp >= 0x1f170 && cp <= 0x1f189) return String.fromCharCode(65 + cp - 0x1f170);
        if (CLEAN_LETTERLIKE[cp]) return CLEAN_LETTERLIKE[cp];
        if (cp > 0x298 && cp < 0xa732) { const i = CLEAN_SMALL_CAPS.indexOf(String.fromCharCode(cp)); if (i >= 0 && cp !== 120) return String.fromCharCode(97 + i); }
        return null;
    }
    function cleanIsEmoji(cp, next) {
        if (cp >= 0x1f000 && cp <= 0x1faff) return !(cp >= 0x1f130 && cp <= 0x1f189 && next !== 0xfe0f);
        if (cp >= 0x1f1e6 && cp <= 0x1f1ff || cp >= 0xe0020 && cp <= 0xe007f) return true;
        return CLEAN_EMOJI_BMP.has(cp) || next === 0xfe0f && cp > 0xff;
    }
    // Decorations: ASCII | ~ ^ ` < > = \ *, Latin-1 marks (« » · ° ¦), spacing modifiers (˚ ˖), general punctuation
    // (• ‣ ※, but not quotes or …), super/subscripts (⁺ ₊), arrows, math (⋆ ∙ ⊹), technical, box drawing and shapes (┃ │ ─ ▸),
    // dingbats (✦ ❀ ➤), CJK brackets and marks (「」【】〜 ・), Yi radicals (꒰ ꒱), compatibility and halfwidth forms (︱ ･).
    function cleanIsSymbol(cp) {
        if (cp < 0x80) return cp === 0x7c || cp === 0x7e || cp === 0x5e || cp === 0x60 || cp === 0x3c || cp === 0x3e || cp === 0x3d || cp === 0x5c || cp === 0x2a;
        if (cp <= 0xbf) return cp >= 0xa1 && cp !== 0xaa && cp !== 0xb5 && cp !== 0xba && cp !== 0xbf && cp !== 0xa3 && cp !== 0xa5 && cp !== 0xa2;
        if (cp >= 0x2b0 && cp <= 0x2ff) return true;
        if (cp >= 0x2010 && cp <= 0x206f) return !(cp >= 0x2018 && cp <= 0x201f) && cp !== 0x2026;
        if (cp >= 0x2070 && cp <= 0x209f) return true;
        if (cp >= 0x2190 && cp <= 0x245f || cp >= 0x24ea && cp <= 0x2775 || cp >= 0x2780 && cp <= 0x2bff) return true;
        if (cp >= 0x2e00 && cp <= 0x2e7f || cp >= 0xa490 && cp <= 0xa4cf || cp >= 0xfe30 && cp <= 0xfe4f || cp >= 0xff61 && cp <= 0xff65) return true;
        if (cp >= 0x3008 && cp <= 0x3011 || cp >= 0x3014 && cp <= 0x301f || cp === 0x30fb || cp === 0x3030 || cp === 0x303d) return true;
        return cp === 0xff5c || cp === 0xff5e || cp === 0xff0a || cp === 0xff1c || cp === 0xff1e || cp === 0xff1d;
    }
    // Dividers left at either end once what they divided is gone ("| SUPPORT & RESOURCE |").
    const CLEAN_EDGE = /^[\s\-_.:;,|~/\\·•・]+|[\s\-_.:;,|~/\\·•・]+$/g;
    const cleanNames = new Map();
    let cleanVersion = "";
    // opts: {emoji, symbols, fonts} (all true for the preview's "everything" pass), slug: text-style names joined by hyphens.
    function cleanName(name, slug, opts) {
        const out = [];
        let changed = false, gap = false, dropMarks = false, kept = 0;
        const push = text => { if (gap && out.length) out.push(" "); gap = false; out.push(text); kept++; };
        const chars = Array.from(name);
        for (let i = 0; i < chars.length; i++) {
            const ch = chars[i], cp = ch.codePointAt(0), next = i + 1 < chars.length ? chars[i + 1].codePointAt(0) : 0;
            if (cp === 0x200b || cp === 0x200c || cp === 0x200e || cp === 0x200f || cp === 0x2060 || cp === 0xfeff) { changed = true; continue; }
            // Joiners, variation selectors, skin tones and accents belong to the character before them.
            if (cp === 0x200d || cp === 0xfe0f || cp === 0xfe0e || cp >= 0x1f3fb && cp <= 0x1f3ff || cp >= 0x300 && cp <= 0x36f) {
                if (dropMarks) { changed = true; continue; }
                if (cp >= 0x300) { if (out.length) out[out.length - 1] += ch; continue; }
                changed = true; continue;
            }
            if (cp === 0x20e3) { // keycap: 1️⃣ is the digit, U+FE0F, then this
                if (opts.emoji) { if (!dropMarks && kept && out.length) { out.pop(); kept--; } changed = true; gap = true; }
                else if (out.length) out[out.length - 1] += ch;
                continue;
            }
            dropMarks = false;
            if (cp === 0x20 || cp === 0x3000 || cp >= 0x2000 && cp <= 0x200a || cp === 0xa0) { if (cp !== 0x20) changed = true; gap = true; continue; }
            if (slug && cp === 0x2d) { gap = true; continue; }
            const plain = opts.fonts ? cleanPlainLetter(cp) : null;
            if (plain) { push(plain); changed = true; continue; }
            if (opts.emoji && cleanIsEmoji(cp, next) || opts.symbols && cleanIsSymbol(cp)) { changed = true; gap = true; dropMarks = true; continue; }
            push(ch);
        }
        if (!changed) return name;
        let result = out.join("").replace(CLEAN_EDGE, "");
        if (slug) result = result.replace(/ /g, "-").replace(/-{2,}/g, "-").toLowerCase();
        // Nothing readable left (a name of only emoji or symbols): keep Discord's.
        return /[0-9A-Za-z\u00c0-\uffff]/.test(result) ? result : name;
    }
    // The options as one short key, so the cache below is dropped whenever one changes.
    function cleanOptionsKey() {
        return (settings.cleanChannelsEmoji ? "e" : "") + (settings.cleanChannelsSymbols ? "s" : "") + (settings.cleanChannelsFonts ? "f" : "") + (settings.cleanChannelsSpaces ? "d" : "");
    }
    // The cleaned name with every option applied, in order: decorations first, then dashes, so "🎫┃quick-help" becomes
    // "quick help". One cache for both steps: a channel label is read on every render of the channel list.
    function cleanFormat(channel, name) {
        if (!channel || typeof name !== "string" || !name || !enabled("cleanChannels") || !CLEAN_TYPES.has(channel.type)) return name;
        patchHit("cleanChannels");
        const version = cleanOptionsKey();
        if (!version) return name;
        if (version !== cleanVersion) { cleanNames.clear(); cleanVersion = version; }
        const slug = DASHLESS_TYPES.has(channel.type), key = (slug ? "#" : "") + name;
        const cached = cleanNames.get(key);
        if (cached !== undefined) return cached;
        let result = settings.cleanChannelsEmoji || settings.cleanChannelsSymbols || settings.cleanChannelsFonts ?
            cleanName(name, slug, {emoji:settings.cleanChannelsEmoji, symbols:settings.cleanChannelsSymbols, fonts:settings.cleanChannelsFonts}) : name;
        if (slug && settings.cleanChannelsSpaces && result.indexOf("-") >= 0) result = result.replace(/-/g, " ");
        if (cleanNames.size >= 1024) cleanNames.delete(cleanNames.keys().next().value);
        cleanNames.set(key, result);
        return result;
    }
    function channelNameFormat(channel, name) {
        return features.cleanChannels ? cleanFormat(channel, name) : name;
    }
    // Formatter-only facade avoids Discord's OBFUSCATED label branch while preserving its escaping, category casing
    // and the real model/flags. Channel records are immutable and replaced on change, so one facade per record and
    // name is reused: every locked row used to build a new object with two property descriptors on each render.
    // Hermes HBC98: 109 -> 15 us median per 60 locked rows (7.23x).
    const labelFacades = new WeakMap();
    function labelFacade(channel, name) {
        const known = labelFacades.get(channel);
        if (known && known.name === name) return known;
        const facade = Object.create(channel, {
            name:{value:name, writable:true, configurable:true, enumerable:true},
            isObfuscated:{value:FALSE_FN, writable:true, configurable:true, enumerable:false}
        });
        labelFacades.set(channel, facade);
        return facade;
    }
    function channelLabel(orig, self, args) {
        const channel=args[0];
        let next=args;
        if (hiddenMetadata(channel)) {
            next=Array.from(args);
            next[0]=labelFacade(channel, hiddenName(channel));
        }
        return channelNameFormat(channel, orig.apply(self, next));
    }
    channelLabel.call1 = (orig, self, channel) =>
        hiddenMetadata(channel) ? channelLabel(orig, self, [channel]) : channelNameFormat(channel, orig.call(self, channel));
    channelLabel.call2 = (orig, self, channel, b) =>
        hiddenMetadata(channel) ? channelLabel(orig, self, [channel, b]) : channelNameFormat(channel, orig.call(self, channel, b));
    function useChannelLabel(orig, self, args) {
        if (React) {
            if (features.hiddenChannels) useSettings("hiddenChannels");
            if (features.cleanChannels) useSettings("cleanChannels");
        }
        return channelLabel(orig, self, args);
    }
    useChannelLabel.call1 = (orig, self, channel) => {
        if (React) {
            if (features.hiddenChannels) useSettings("hiddenChannels");
            if (features.cleanChannels) useSettings("cleanChannels");
        }
        return channelLabel.call1(orig, self, channel);
    };
    useChannelLabel.call2 = (orig, self, channel, b) => {
        if (React) {
            if (features.hiddenChannels) useSettings("hiddenChannels");
            if (features.cleanChannels) useSettings("cleanChannels");
        }
        return channelLabel.call2(orig, self, channel, b);
    };
    const mentionChannelCache = new WeakMap();
    function mentionChannelFormat(result) {
        if (!result || typeof result.name !== "string") return result;
        const formatted = channelNameFormat(result, result.name);
        if (formatted === result.name) return result;
        const cached = mentionChannelCache.get(result);
        if (cached && cached.name === formatted) return cached.value;
        const value = cloneRecord(result, {name:formatted});
        mentionChannelCache.set(result, {name:formatted, value});
        return value;
    }
    function mentionChannelInfo(orig, self, args) {
        return mentionChannelFormat(orig.apply(self, args));
    }
    mentionChannelInfo.call1 = (orig, self, id) => mentionChannelFormat(orig.call(self, id));
    // createParserState(a, b) runs once per parsed message and nearly always has nothing to add: the two-argument call
    // skips the arguments object and apply (Hermes HBC98: 43.0 -> 23.4 us per 100 calls, 1.83x).
    function parserStateChannels(orig, self, args) { return parserStateExtras(orig.apply(self, args)); }
    parserStateChannels.call2 = (orig, self, a, b) => parserStateExtras(orig.call(self, a, b));
    function parserStateExtras(state) {
        const clean = features.cleanChannels && enabled("cleanChannels");
        if (!clean || !state || !Array.isArray(state.channels) || !channelStore || typeof channelStore.getChannel !== "function") return state;
        let extras = null;
        for (let i = 0; i < state.channels.length; i++) {
            const entry = state.channels[i];
            if (!entry || typeof entry.text !== "string") continue;
            const ch = channelStore.getChannel(entry.id);
            // A typed #name matches the name you see, and the real one too (both point at the same channel).
            if (ch && CLEAN_TYPES.has(ch.type) && typeof ch.name === "string" && ch.name !== entry.text) {
                if (!extras) extras = state.channels.slice();
                extras.push({id:entry.id, text:ch.name});
            }
        }
        return extras ? cloneRecord(state, {channels:extras}) : state;
    }
    const videoPattern = /\.(mp4|webm|mov|avi|mkv|flv|wmv|m4v|gifv)(?:[?#]|$)/i;
    const video = uri => typeof uri === "string" && videoPattern.test(uri);
    function thumbnail(uri) {
        if (typeof uri !== "string" || !/^https:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net|images-ext-\d+\.discordapp\.net)\//i.test(uri)) return uri;
        let result = uri.replace(/^https:\/\/cdn\.discordapp\.com\//i, "https://media.discordapp.net/");
        const hash = result.indexOf("#"), suffix = hash < 0 ? "" : result.slice(hash);
        if (hash >= 0) result = result.slice(0, hash);
        result = /[?&]format=/.test(result) ? result.replace(/([?&])format=[^&]*/g, "$1format=jpeg") : result + (result.includes("?") ? "&" : "?") + "format=jpeg";
        return result + suffix;
    }
    function favouriteButton(orig, self, args) {
        const props = args[0], source = props && props.source;
        if (!enabled("favouriteAnything") || !source || source.isGIFV || typeof source.uri !== "string" || !/^https?:\/\//i.test(source.uri)) return orig.apply(self, args);
        patchHit("favouriteAnything");
        const next = Array.from(args);
        next[0] = cloneRecord(props, { source: cloneRecord(source, { isGIFV: true,
            embedURI: source.embedURI || source.sourceURI || source.uri, videoURI: source.videoURI || source.uri,
            embedProviderName: source.embedProviderName || "" }) });
        return orig.apply(self, next);
    }
    function favouriteAdd(orig, self, args) {
        const item = args[0];
        if (!enabled("favouriteAnything") || !item || typeof item !== "object") return orig.apply(self, args);
        const isVideo = video(item.url) || video(item.gifSrc);
        const isImage = typeof item.url === "string" && /\.(png|jpe?g|gif|webp|avif|heic|heif)(?:[?#]|$)/i.test(item.url);
        // Preserve native formats for opaque provider URLs instead of misclassifying videos as images.
        if (!isVideo && !isImage) return orig.apply(self, args);
        const format = isVideo ? 2 : 1;
        if (item.format === format) return orig.apply(self, args);
        const next = Array.from(args); next[0] = cloneRecord(item, { format });
        return orig.apply(self, next);
    }
    const favouriteViews = new WeakMap();
    function favouriteList(orig, self, args) {
        const result = orig.apply(self, args);
        if (!enabled("favouriteAnything") || !result || !Array.isArray(result.favorites)) return result;
        let favorites = favouriteViews.get(result.favorites);
        if (!favorites) {
            let changed = false;
            favorites = result.favorites.map(item => {
                if (!item || !video(item.url) && !video(item.gifSrc)) return item;
                const src = thumbnail(item.src || item.url);
                if (src === item.src) return item;
                changed = true; return cloneRecord(item, { src });
            });
            if (!changed) favorites = result.favorites;
            favouriteViews.set(result.favorites, favorites);
        }
        if (favorites === result.favorites) return result;
        const category = result.favoritesCategory && favorites[0] ? cloneRecord(result.favoritesCategory, { src: favorites[0].src }) : result.favoritesCategory;
        return cloneRecord(result, { favorites, favoritesCategory: category });
    }

    let userStore, channelStore, emojiStore, stickerStore, stickerRules;
    const premiumOriginal = {};
    function currentUser() { return userStore && userStore.getCurrentUser(); }
    let nativeCapabilities = 0;
    function capability(key, user) {
        // The orig capability delegates to canUserUse. Conversion must see real
        // eligibility, not the picker override, or a non-Nitro send stays an invalid token.
        nativeCapabilities++;
        try { return typeof premiumOriginal[key] === "function" && premiumOriginal[key](user); }
        finally { nativeCapabilities--; }
    }
    // canUserUse(feature, user) and the capability checks run on every render that asks about Nitro. The usual
    // calls skip the arguments object, and the current user is only read once there is a target to compare it with.
    // Discord 355.10 moved PerkConfigType constants out of #10082 into #1395 and named gates into #10081.
    function perkSettingFor(feature) {
        if (feature == null) return null;
        const rawVal = typeof feature === "object" ? (feature.type != null ? feature.type : feature.name) : feature;
        if (rawVal == null) return null;
        const types = inspectedExport(1396, "PerkConfigType");
        if (types) {
            if (rawVal === types.CLIENT_THEMES) return ["nitroThemes", "nitroThemes"];
            if (rawVal === types.APP_ICONS) return ["appIcons", "appIcons"];
        }
        const raw = String(rawVal).toUpperCase();
        if (raw === "3" || raw === "CLIENT_THEMES" || raw === "CUSTOM_BACKGROUNDS") return ["nitroThemes", "nitroThemes"];
        if (raw === "4" || raw === "APP_ICONS") return ["appIcons", "appIcons"];
        if (raw === "EMOJIS_EVERYWHERE" || raw === "ANIMATED_EMOJIS" || raw.indexOf("EMOJI") >= 0) return ["emojis", "freeNitro"];
        if (raw.indexOf("SOUNDBOARD") >= 0 || raw === "CUSTOM_CALL_SOUNDS") return ["unlockSoundboard", "unlockSoundboard"];
        if (raw.indexOf("STREAM_") >= 0) return ["unlockStreamQuality", "unlockStreamQuality"];
        return null;
    }
    function catalogGrants(feature, target) {
        if (nativeCapabilities) return false;
        const user = currentUser();
        if (!user || (target && target.id !== user.id)) return false;
        const match = perkSettingFor(feature);
        if (match && enabled(match[0])) { patchHit(match[1]); return true; }
        return false;
    }
    function catalogEligibility(orig, self, args) { return catalogGrants(args[0], args[1]) || orig.apply(self, args); }
    catalogEligibility.call2 = (orig, self, feature, target) => catalogGrants(feature, target) || orig.call(self, feature, target);
    function premiumOverride(key, setting, hitKey) {
        const grants = target => {
            if (nativeCapabilities || !enabled(setting)) return false;
            const user = currentUser();
            if (!user || (target && target.id !== user.id)) return false;
            patchHit(hitKey || setting);
            return true;
        };
        const operation = (orig, self, args) => grants(args[0]) || orig.apply(self, args);
        operation.call1 = (orig, self, target) => grants(target) || orig.call(self, target);
        return operation;
    }
    function shareLink(name, uri) {
        // Escape Markdown without permitting forged mentions or link syntax in sticker names.
        // ~ | # too: a sticker called ||surprise|| or ~~old~~ turned the link text into a spoiler or strikethrough.
        return settings.hyperlinks && name ? "[" + String(name).replace(/([\\\[\]()*_`<>@~|#])/g, "\\$1").replace(/[\r\n]/g, " ") + "](" + uri + ")" : uri;
    }
    // anyLength: Send long messages splits the result, so the longer links may take it past the limit.
    function emojiMessage(message, channelId, anyLength) {
        if (!enabled("emojis") || !message || typeof message.content !== "string" || !message.content.includes("<") || !emojiStore || !channelStore) return message;
        const user = currentUser(), channel = channelStore.getChannel(channelId);
        if (!user || !channel) return message;
        const everywhere = capability("canUseEmojisEverywhere", user), animated = capability("canUseAnimatedEmojis", user);
        const converted = new Set();
        // Do not rewrite code blocks, inline code, escaped tokens or Markdown link targets.
        const content = message.content.replace(/```[\s\S]*?(?:```|$)|``[^\n]*?(?:``|$)|`[^`\n]*(?:`|$)|\\[\s\S]|\]\([^\n)]*\)|<(a?):([\w]+):(\d+)>/g, function (match, animation, name, id) {
            if (!id) return match;
            const emoji = emojiStore.getCustomEmojiById(id);
            if (!emoji || emoji.available === false || !emoji.guildId) return match;
            if ((everywhere || emoji.guildId === channel.guild_id) && (!(animation || emoji.animated) || animated)) return match;
            converted.add(id);
            const uri = "https://cdn.discordapp.com/emojis/" + id + (animation || emoji.animated ? ".gif" : ".webp") + "?size=48&quality=lossless";
            return shareLink(name, uri);
        });
        if (!converted.size || !anyLength && content.length > (user.premiumType === 2 ? 4000 : 2000)) return message;
        const next = cloneRecord(message, { content });
        // Keep unrelated invalid emoji diagnostics intact.
        for (const key of ["invalidEmojis", "validNonShortcutEmojis"]) if (Array.isArray(message[key]))
            next[key] = message[key].filter(item => !converted.has(typeof item === "string" ? item : item && item.id));
        return next;
    }
    function sendMessage(orig, self, args) {
        const message = emojiMessage(args[1], args[0]);
        if (message === args[1]) return orig.apply(self, args);
        patchHit("freeNitro");
        const next = Array.from(args); next[1] = message;
        return orig.apply(self, next);
    }
    function stickerLink(sticker) {
        if (!sticker || sticker.available === false || !/^\d+$/.test(sticker.id)) return null;
        if (![1, 2, 4].includes(sticker.format_type)) return null; // No broken Lottie URLs or third-party conversion service.
        return shareLink(sticker.name, "https://media.discordapp.net/stickers/" + sticker.id + (sticker.format_type === 4 ? ".gif" : ".png") + "?size=160");
    }
    function nativeSticker(sticker, channel, user) {
        return sticker && sticker.available !== false &&
            (!sticker.guild_id || sticker.guild_id === channel.guild_id || capability("canUseCustomStickersEverywhere", user));
    }
    function sendStickers(orig, self, args) {
        if (!enabled("stickers") || !Array.isArray(args[1]) || !args[1].length || !stickerStore || !channelStore) return orig.apply(self, args);
        const user = currentUser(), channel = channelStore.getChannel(args[0]);
        if (!user || !channel) return orig.apply(self, args);
        const keep = [], links = [];
        for (const id of args[1]) {
            const sticker = stickerStore.getStickerById(id);
            if (!sticker) return orig.apply(self, args);
            if (nativeSticker(sticker, channel, user)) { keep.push(id); continue; }
            const link = stickerLink(sticker);
            // Fail closed as a whole: never drop an unknown/unsupported sticker from a mixed send.
            if (!link) return orig.apply(self, args);
            links.push(link);
        }
        if (!links.length) return orig.apply(self, args);
        const message = args[2], content = typeof message === "string" ? message : message && message.content || "";
        const combined = (content ? content + "\n" : "") + links.join("\n");
        if (combined.length > (user.premiumType === 2 ? 4000 : 2000)) return orig.apply(self, args);
        const next = Array.from(args); next[1] = keep;
        next[2] = emojiMessage(Object.assign({}, typeof message === "object" ? message : null, { content: combined }), args[0]);
        // Original sendStickers preserves replies, TTS, nonce, permissions and native stickers in one message.
        return orig.apply(self, next);
    }
    // Both run once per sticker the picker and message list draw, with (sticker, user, channel): the three-argument call
    // skips the arguments object and apply (Hermes HBC98: 72.3 -> 32.2 us per 100 calls of both, 2.24x).
    function sendabilityFinish(result, sticker) {
        return enabled("stickers") && stickerRules && result === stickerRules.StickerSendability.SENDABLE_WITH_PREMIUM && stickerLink(sticker) ? stickerRules.StickerSendability.SENDABLE : result;
    }
    function sendability(orig, self, args) { return sendabilityFinish(orig.apply(self, args), args[0]); }
    sendability.call3 = (orig, self, sticker, user, channel) => sendabilityFinish(orig.call(self, sticker, user, channel), sticker);
    function sendableSticker(orig, self, args) {
        const result = orig.apply(self, args);
        if (result || !enabled("stickers") || !stickerRules) return result;
        const code = stickerRules.getStickerSendability.apply(stickerRules, args);
        return code === stickerRules.StickerSendability.SENDABLE;
    }
    sendableSticker.call3 = (orig, self, sticker, user, channel) => {
        const result = orig.call(self, sticker, user, channel);
        if (result || !enabled("stickers") || !stickerRules) return result;
        return stickerRules.getStickerSendability(sticker, user, channel) === stickerRules.StickerSendability.SENDABLE;
    };
    let msgStore, msgActions, permissions, viewPermission, locale, dispatcher, messageRecords, chatHeight, jumpPill, jumpIcon;
    let permissionsCanOrig = null, permissionsBasicOrig = null, guildChannelsGetOrig = null, permissionsVersion = null;
    let deletedRevision = 0, archiveRestored = false, archiveLoading = false, archiveWriting = false, archivePending;
    const deletedViews = new Map();
    const ARCHIVE = "bettercord-deleted-messages.json";
    const deleted = new Map(), deletedByChannel = new Map();
    // Edit history: "channel:id" -> {channelId, id, versions:[{content, at}]}, oldest version first.
    const edits = new Map();
    const MAX_EDITED = 20000, MAX_VERSIONS = 10, MAX_VERSION_TEXT = 4000;
    let archiveTimer;
    const hiddenViews = new Map(), hiddenNames = new Map(), hiddenScans = new Map();
    let hiddenAccount, hiddenNamesVersion = 0;
    const HIDDEN_CHANNEL = "Hidden channel", HIDDEN_CATEGORY = "Hidden category";
    // Server redactions: "hidden", "__hidden__", "_hidden" and underscore variants (HBC string 25605), any case.
    // One regex test instead of replace() + toLowerCase(), which built two strings for every channel of every
    // directory lookup: Hermes HBC98 2.94x faster per 500 names (797 -> 273 us median).
    const REDACTED_NAME = /^_*hidden_*$/i;
    function receivedName(channel) {
        if (!channel || typeof channel.name !== "string") return null;
        const trimmed = channel.name.trim();
        if (!trimmed) return null;
        if (REDACTED_NAME.test(trimmed)) return null;
        // Never cache our own unavailable facades as if they were real names.
        if (trimmed === HIDDEN_CHANNEL || trimmed === HIDDEN_CATEGORY || trimmed === tr(HIDDEN_CHANNEL) || trimmed === tr(HIDDEN_CATEGORY)) return null;
        return channel.name;
    }
    // guildId: for gateway channel lists, whose entries don't carry their server. It used to copy every channel
    // of every server on READY just to add guild_id.
    function rememberChannelName(channel, accountId, knownName, guildId) {
        // Directory scans pass the account once; don't ask UserStore again for every channel.
        let owner = accountId;
        if (typeof owner !== "string") { const current = userStore && userStore.getCurrentUser(); owner = current && current.id; }
        if (hiddenAccount !== owner) {hiddenNames.clear();hiddenNamesVersion++;hiddenAccount = owner;}
        if (!channel) return;
        const guild = guildId || channel.guild_id;
        const name = knownName || receivedName(channel);
        if (!guild || !channel.id || !name) return;
        const known = hiddenNames.get(channel.id);
        // READY replays thousands of unchanged names: don't churn the cache for them.
        if (known && known.guild === guild && known.name === name) return;
        if (hiddenNames.size >= 4096 && !known) hiddenNames.delete(hiddenNames.keys().next().value);
        hiddenNames.set(channel.id,{guild,name});
        hiddenNamesVersion++;
    }
    // Every locked row asks for its name on every render (label, directory, details), and the answer was rebuilt
    // each time: two store lookups, three name checks and a placeholder translation. It only changes with the
    // remembered names (hiddenNamesVersion, which an account switch also bumps), Bettercord's language and the server's
    // channel tables (getGuildChannelsVersion), so one answer per record is kept until one of those moves.
    // Hermes HBC98: 336 -> 211 us median per render of 60 locked rows (1.58x).
    let hiddenNameMemo = new WeakMap();
    function hiddenName(channel) {
        const current = userStore && userStore.getCurrentUser();
        if (hiddenAccount !== (current && current.id)) {hiddenNames.clear();hiddenNamesVersion++;hiddenAccount = current && current.id;}
        const tables = channelStore && typeof channelStore.getGuildChannelsVersion === "function" ? channelStore.getGuildChannelsVersion(channel.guild_id) : undefined;
        const memo = hiddenNameMemo.get(channel);
        if (memo && memo.names === hiddenNamesVersion && memo.lang === i18n.version && memo.tables === tables) return memo.value;
        const value = resolveHiddenName(channel);
        hiddenNameMemo.set(channel, {names:hiddenNamesVersion, lang:i18n.version, tables, value});
        return value;
    }
    function resolveHiddenName(channel) {
        // Basic records can retain names absent from full/obfuscated records. Never
        // fetch an inaccessible channel, guess a name, or change its permissions/flags.
        const basic = channelStore && typeof channelStore.getBasicChannel === "function" && channelStore.getBasicChannel(channel.id);
        const full = channelStore && typeof channelStore.getChannel === "function" && channelStore.getChannel(channel.id);
        const name = receivedName(channel) || (basic && basic.guild_id === channel.guild_id && receivedName(basic)) ||
            (full && full.guild_id === channel.guild_id && receivedName(full));
        if (name) {rememberChannelName(channel,hiddenAccount,name);return name;}
        const cached = hiddenNames.get(channel.id);
        return cached && cached.guild === channel.guild_id ? cached.name : tr(channel.type === 4 ? HIDDEN_CATEGORY : HIDDEN_CHANNEL);
    }
    const CHANNEL_EVENTS = new Set(["CHANNEL_CREATE","CHANNEL_UPDATE"]), GUILD_EVENTS = new Set(["GUILD_CREATE","GUILD_UPDATE"]);
    const READY_EVENTS = new Set(["CONNECTION_OPEN","CONNECTION_OPEN_SUPPLEMENTAL"]), BATCH_EVENTS = new Set(["CHANNEL_UPDATES","THREAD_LIST_SYNC"]);
    const MESSAGE_EVENTS = new Set(["MESSAGE_CREATE","MESSAGE_UPDATE"]), RESTORE_EVENTS = new Set(["CONNECTION_OPEN","CACHE_LOADED"]);
    // Every Flux event passes through here: leave typing, presence, voice and the rest alone.
    const HIDDEN_EVENTS = new Set(["LOGOUT","CHANNEL_DELETE","GUILD_DELETE","BACKGROUND_SYNC",...CHANNEL_EVENTS,...GUILD_EVENTS,...READY_EVENTS,...BATCH_EVENTS,...MESSAGE_EVENTS]);
    // Every type dispatchEvent or channelMetadataEvent acts on. Anything else (presence, typing, voice, acks: most of the
    // traffic) goes straight to Discord. Add a type here when a new branch reads it.
    const DISPATCH_EVENTS = new Set([...HIDDEN_EVENTS, ...RESTORE_EVENTS, "MESSAGE_DELETE", "MESSAGE_DELETE_BULK"]);
    function channelMetadataEvent(event) {
        if (!HIDDEN_EVENTS.has(event.type)) return;
        // Most messages mention no channels; skip the account lookup for them.
        if (MESSAGE_EVENTS.has(event.type)) {
            const msg = event.message || event;
            if (!msg || !Array.isArray(msg.mention_channels) || !msg.mention_channels.length) return;
        }
        const current = userStore && userStore.getCurrentUser();
        // This hook runs BEFORE UserStore handles READY. Scope its metadata to
        // the incoming user, otherwise the first post-READY lookup erases it.
        const owner = event.type === "CONNECTION_OPEN" && event.user && event.user.id || current && current.id;
        if (event.type === "LOGOUT" || hiddenAccount !== owner) {
            hiddenNames.clear();hiddenViews.clear();hiddenScans.clear();hiddenNamesVersion++;hiddenAccount = owner;
            try { hiddenConfirmed.clear(); hiddenPrompts.clear(); } catch (_) { void _; }
        }
        if (event.type === "CHANNEL_DELETE" && hiddenNames.delete(event.channel && event.channel.id || event.channelId || event.id)) hiddenNamesVersion++;
        // A server outage also arrives as GUILD_DELETE (guild.unavailable). Its channels come back with the server, so
        // only leaving it forgets their names; an outage used to wipe the names Discord had already redacted.
        if (event.type === "GUILD_DELETE" && !(event.guild && event.guild.unavailable)) {
            const guild = event.guild && event.guild.id || event.guildId;
            for (const [id,entry] of hiddenNames) if (entry.guild === guild) { hiddenNames.delete(id); hiddenNamesVersion++; }
        }
        if (!features.hiddenChannels) return;
        // Cache even while the toggle is off so enabling later still has READY names.
        if (CHANNEL_EVENTS.has(event.type)) rememberChannelName(event.channel,owner);
        // A gateway guild's channels are not an array in 352.17: ChannelStore's handleOneGuildCreate (2068) reads
        // {op:"full_sync", items} or {op:"update", writes, deletes}; threads stay a plain array. Only taking arrays
        // meant CONNECTION_OPEN and GUILD_CREATE never cached a single channel name.
        function rememberList(list, guildId) {
            if (!Array.isArray(list)) return;
            for (let i = 0; i < list.length; i++) {
                const channel = list[i];
                rememberChannelName(channel, owner, undefined, channel && channel.guild_id || guildId);
            }
        }
        function rememberGuild(guild) {
            if (!guild || !guild.id) return;
            const channels = guild.channels;
            if (Array.isArray(channels)) rememberList(channels, guild.id);
            else if (channels) rememberList(channels.op === "full_sync" ? channels.items : channels.writes, guild.id);
            rememberList(guild.threads, guild.id);
        }
        if (GUILD_EVENTS.has(event.type)) rememberGuild(event.guild);
        if (READY_EVENTS.has(event.type) && Array.isArray(event.guilds)) event.guilds.forEach(rememberGuild);
        // Discord resyncs servers in the background (ChannelStore 2068 handleBackgroundSync): data_mode "full" sends
        // every channel, "partial" only the changed ones under partial_updates. Those names were never cached.
        if (event.type === "BACKGROUND_SYNC" && Array.isArray(event.guilds)) {
            for (let i = 0; i < event.guilds.length; i++) {
                const guild = event.guilds[i];
                if (!guild || !guild.id || guild.data_mode === "unavailable") continue;
                rememberList(guild.data_mode === "partial" ? guild.partial_updates && guild.partial_updates.channels : guild.channels, guild.id);
            }
        }
        if (BATCH_EVENTS.has(event.type)) {
            for (const key of ["channels","threads"]) if (Array.isArray(event[key]))
                event[key].forEach(channel => rememberChannelName(channel,owner,undefined,channel && channel.guild_id || event.guildId));
        }
        // Real unobfuscated names arrive inside message mention_channels (fn34524/fn35281):
        // harvest them so mentioned hidden channels resolve even when stores are redacted.
        if (MESSAGE_EVENTS.has(event.type)) {
            const msg = event.message || event;
            const mentions = msg && Array.isArray(msg.mention_channels) && msg.mention_channels;
            if (mentions) mentions.forEach(channel => rememberChannelName(channel, owner));
        }
    }
    // startTyping(channelId) and stopTyping(channelId) take one argument: the one-argument call skips the arguments
    // object and apply (Hermes HBC98: 35.6 -> 16.4 us per 100 calls, 1.97x).
    function typing(orig, self, args) {
        if (enabled("noTyping")) { patchHit("noTyping"); return undefined; }
        return orig.apply(self, args);
    }
    typing.call1 = (orig, self, channelId) => {
        if (enabled("noTyping")) { patchHit("noTyping"); return undefined; }
        return orig.call(self, channelId);
    };
    // Fake deafen: look deafened to everyone else while you can still hear. The mic is really muted, and the voice state
    // Discord sends (LocalVoiceStateManager 14755, didCommit) says muted and deafened. It lasts only while the mic stays
    // muted, so nothing you do can leave you talking while you look deafened. It's switched from the voice controls
    // (VoicePanelVoiceControlsButtons 18341): hold Deafen, or use the row added under it.
    const fakeDeaf = {on:false, muted:true, wasMuted:false, grace:0, manager:null, real:null, listeners:new Set()};
    function fakeDeafNotify() { fakeDeaf.listeners.forEach(fn => { try { fn(); } catch (_) { void _; } }); }
    // The voice state last sent, or the manager's own copy when none has passed through the hook yet (joined before it ran).
    function fakeDeafState() {
        if (fakeDeaf.real) return fakeDeaf.real;
        const manager = fakeDeaf.manager;
        try { if (manager && typeof manager.getState === "function") return manager.getState() || null; } catch (_) { void _; }
        return null;
    }
    function fakeDeafMuted() {
        const media = inspectedExport(2137, "default");
        return !!(media && typeof media.isSelfMute === "function" && media.isSelfMute());
    }
    // Discord's mute action toggles, so it only runs when the mic isn't already how we want it. True when it ran.
    function fakeDeafMic(muted) {
        try {
            const actions = inspectedExport(5602, "default");
            if (actions && typeof actions.toggleSelfMute === "function" && fakeDeafMuted() !== muted) {
                actions.toggleSelfMute({playSoundEffect:false});
                return true;
            }
        } catch (_) { void _; }
        return false;
    }
    function fakeDeafSet(on) {
        const known = fakeDeafState();
        if (on === fakeDeaf.on) return;
        let toggled = false;
        if (on) {
            const media = inspectedExport(2137, "default");
            // Needs a call to be in, and means nothing when you're really deafened already.
            if (!known || known.channelId == null || (media && typeof media.isSelfDeaf === "function" && media.isSelfDeaf())) return;
            if (!fakeDeaf.real) fakeDeaf.real = known;
            fakeDeaf.wasMuted = fakeDeafMuted();
            fakeDeaf.muted = settings.fakeDeafenMuteMic !== false;
            // The mute below sends the new state itself; this stops a commit that lands first from ending it early.
            fakeDeaf.grace = Date.now() + 400;
            fakeDeaf.on = true;
            toggled = fakeDeaf.muted && fakeDeafMic(true);
        } else {
            fakeDeaf.on = false;
            toggled = fakeDeaf.muted && !fakeDeaf.wasMuted && fakeDeafMic(false);
        }
        // When the mic was already how we want it nothing changes, so nothing is sent: send the last state again.
        if (!toggled) try { if (fakeDeaf.manager && fakeDeaf.real) fakeDeaf.manager.didCommit(fakeDeaf.real); } catch (_) { void _; }
        fakeDeafNotify();
    }
    function fakeDeafRowChange(value) {
        if (enabled("fakeDeafen")) { patchHit("fakeDeafen"); fakeDeafSet(typeof value === "boolean" ? value : !fakeDeaf.on); }
    }
    // Keeps Discord's own manager (always the one this hook belongs to) so the state can be read without waiting for a commit.
    function fakeDeafAttach(exports) {
        // Discord exports the manager class, not an instance, and the live one is made elsewhere. So the class prototype is
        // hooked, which covers whichever instance Discord uses, and the instance is learned from its calls.
        const target = exports.default;
        const proto = typeof target === "function" ? target.prototype :
            target && typeof target.didCommit === "function" ? target : target && typeof target === "object" ? Object.getPrototypeOf(target) : null;
        if (!proto || typeof proto.didCommit !== "function") return exports;
        for (const name of ["shouldCommit", "getNextState", "getInitialState"]) hookExport(proto, name, fakeDeafSeen);
        hookExport(proto, "didCommit", fakeDeafCommit);
        return exports;
    }
    function fakeDeafSeen(orig, self, args) {
        if (self && fakeDeaf.manager !== self) fakeDeaf.manager = self;
        return orig.apply(self, args);
    }
    function fakeDeafCommit(orig, self, args) {
        const state = args[0];
        if (!state || typeof state !== "object") return orig.apply(self, args);
        fakeDeaf.manager = self; fakeDeaf.real = state;
        if (!fakeDeaf.on) return orig.apply(self, args);
        const left = state.channelId == null;
        // Leaving the call, switching the feature off, or unmuting the mic by any route ends it.
        if (!enabled("fakeDeafen") || left || (fakeDeaf.muted && !state.selfMute && Date.now() > fakeDeaf.grace)) {
            fakeDeaf.on = false;
            // You didn't start out muted, so don't stay muted after the call.
            if (left && fakeDeaf.muted && !fakeDeaf.wasMuted) later(() => fakeDeafMic(false), 0);
            fakeDeafNotify();
            return orig.apply(self, args);
        }
        const sent = Array.prototype.slice.call(args);
        sent[0] = cloneRecord(state, fakeDeaf.muted ? {selfMute:true, selfDeaf:true} : {selfDeaf:true});
        return orig.apply(self, sent);
    }
    // The row's own icon: a 72x72 PNG shipped inside Bettercord, drawn through Discord's icon image so it takes the theme's icon color.
    const FAKE_DEAF_ICON = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAYAAABV7bNHAAAICklEQVR4Xu2caYgcRRTH/293w8RrZvGLwRuV6AdFibd+EMUoisYDNCqZRDQxEfGIB+hsNL05JqI5iCgGL5LMEtwIxgM1HrhKiFdA8ESDijeLX9xZFbK4O0/epmbp6anqru6ubojsD/ZDprurq/793qvqV69Dl926GJOY6ZgUJ5xJgSLoijrBNbVq73SATwZwIjOfRESHAzgCQDeAqep+ewAMAfiFmX8lop8B7ATos3Jl6W5XfXrlibVT6vXhmwGcJfdjxqNze7zf/O1T1jFIdeJ8AJcCuATA9JQDHATwJoAtpVJxYNZtd/+bpD3p19BQvZ+IrvJdP8iM0/wiZSbQ5pXeYUS4D8BsANOSDMICEatf9+TDMIjTZH254t3V/IdzF1MuVFHCNF0mK0T4O4mwsFb1+pnH7pzbs7yeQhxBXH0CZwJtXvlgiaizF+CFvliSF/Ig5hF1/gRgqemmEZbT5CPnAtWq3jUAHsvQlWz5Mo04zLytu7v0rDOBVAB+Wp6e7QgUuwB8AOAbAD8w4ytg7G85Ji6y1xq7DgH4aADHqFnm7IgAv6xc8V7Q9cPGcpQ4s4NBP3GQVkF4G4DTLcXZDuBlZrwanEptUW58PYCbAvcVcbSulUYcIZFAKhC/b+FSsp7pB6jqcv0iqD5cIBZYrnhvubacJrEFqlU9sZhXLMTZxIyepNaSlrSW0yTWLKbEeRtAKWQAstK93fRU88BGHADbu7vbY04Qa4E2r1x6GICXIsTZVCoVFyRd3brARhxTQNZhJdCmFUsOIiJxq0NDBmEMlHlhI46t5cRysY6OrkcAzNANlJlHiegG0xSbFzbixLGcJpHpjlrVk5fMRSHizN8XxIlrOVYCiWsBkIWgFiK6v1zxNpmO54Gt5ZRKxVlJYmOoBSnXMsWdreWKtyYPEUzYimMzW5kwBum+Vd6xjQbPJyLdtbsLheKcfV0c9Q55IvPYWlMWwCgQM+4lItPxxdfekyxR5QIXllOrer0AHpL+EHUeBeBGXd+0LibWw8zzDYPZUK54r7sYaBJsxIkKyH5xFLPl3dJaIGaIa7VZj0zpzLxC11Ae2IgjU3lYQK5VvYualuNjKhFusRJo65q1UyTroDuZiJ6Z29PbktTOC1txLAKypE903CL3CB5oc7GRkeGZuhXz3gUhVucliB+H4kjEedcwhmn1+vjmQgu6GHS5wXp2zHnA+z5vgWzEiYo5flTaRRJ2OmRRHCmQ5Fh05L4gtBEnKuYYeM7wu+zAmAVSb+xt+1YqOL9julsW2IpjEXPakKymoc/TgrNZi4sR0YUG9/o8z+BsI04ctwqiknjaHVoinOM/PxiDTjAoq01pZoGNOAndKsiHhv6fGyaQaQqU3YfMsRUniVtpaNn/asLMR4YJdJxBha8NvzvDRpw0bqXhB0M4kWKKCYIupt1DZ+bfnSlhQFNI0IIjt/JBPxq6IpUmRoEO0F3EPDas+90lc3t6rw5pzyrBHgdm/sdwfsvefIsFMbNWoP32O1j2tzKnXPHacivuLWcv3d3FP2wGFJlylTVQnqkNv0hJcsi2DA39ub/h3JaKlOA6qM3s5K1epV5zQ4nk3K1a6TzQMKAWbwmmNESgtk1Bos4igL8MDWZCueJJNVpmENEBAOval3K/CYICScVWWw6aiH6tVT1dY1KsJKJ+C+BjAC+WK57pRTAX+lZ5ZzKPv3SeAeCUQO2jD604QksBVlCg70z7XwbE2uRPRJVUwf21qidL+GqhUNySV+zyFWMuZk5XAylFo/6xBoO0dvEUE3nZ3TgyMvyR2svPFLGYen14J4AnHRSIird8ESbQDoejmcHMH9SqXtziKmtqVW8RM96LUaNkQ0uVWmAWG48lzlB57Y21qnePs0YVIo6yGqeFoszjlW8TtAikMobOCrV9rHZpSWo/S1zKNbuD9Uy6haIpZ5uW9bKdlLYR1YZxOzwlbwSv1wlkyralpcSMrWrXJBFyrbQRUaOUhrb9vjaB1KZgVm/vM0ZGhpclHYG6VluG44BBXVWc6V1ss4MbamHme5NM/3KNXJtVvwA8pWtbKxAzPy4vqVl0Rs1sfXHe79S5fSG1AmnZwxxDIEnQyy5q2ruGMF2V1lihzk37lVAY/aZqXJOLSXZ/dVZWpFikqtdCCatwc8QeqeM2tWUUSNZERJT1VvO6sFlNHVvnSAgTj4QVuRsFEhqNUVE2qxlNmK5qAbSoY1m61qAUT4U9gFCB5i1ZITmgBRk/QW0tgCLsmAvmRX1fFiqQoNZFG1z0xsDxIW2HHUuLfFkYuSEaKZBQKBTvAPBp2h4ZCPusQVv15YBdpVJRPheNxEogSXwx86yM45GO8W/IHCMf7l5lWxJsJZCgiheuDKYkHSBZTBNhx5IwCNB5pjWPDmuBBJVvlgq00A9nYxJWEBp2LC7S51lxv1uLJVBTJCKc6sjd6o3G6IumkapjLh6GLFVmJtlQiC2QIItIZpZdg7SBe7laSmhRx5bHNZUAn0pfk4gjJBKoGZMKhaL8lw5JlwADNp8yqHMGEoq0QfqYpvjL6nsxE2pb59Za1ZMkm2T5wr4n8zPQaIxeYTtoObejo+tltbVkg7jUAhcF74ktyI90pNEYleq0h8NecNWxhwuF4sVhrhVEzpVrAEg+yBiTmu1LX1yII8T+qDcKKQQlouvUzmazIEum60+Y+fk05i5Ibqijo0uq4ps7p7JWEtFec9F+EOcC/d9w4mL/ZyYFimBSoEmB0jFpQRH8B5kI7yv7UOJwAAAAAElFTkSuQmCC";
    function FakeDeafIcon(props) {
        const Base = inspectedExport(5957, "BaseIconImage");
        if (!Base) return null;
        const tokens = inspectedExport(575, "default");
        const color = (props && props.color) || (tokens && tokens.colors && tokens.colors.INTERACTIVE_ICON_DEFAULT);
        return el(Base, cloneRecord(props, {source:{uri:FAKE_DEAF_ICON, width:72, height:72}, color}));
    }
    // The Deafen row in the voice controls. A row of our own goes under it. The copy keeps the row's style and wiring.
    function fakeDeafSwitch(orig, self, args) {
        const [, redraw] = React.useState(0);
        React.useEffect(() => {
            const fn = () => redraw(n => n + 1);
            fakeDeaf.listeners.add(fn);
            return () => { fakeDeaf.listeners.delete(fn); };
        }, []);
        const row = orig.apply(self, args);
        if (!enabled("fakeDeafen") || !row || typeof row !== "object" || !row.props || !row.type) return row;
        const props = cloneRecord(row.props, {value:fakeDeaf.on, key:"bettercord-fake-deafen"});
        // The small line under the label, like Deafen's "Disables all sound".
        const hint = tr("Others see you deafened. You can still hear.");
        if ("description" in props) props.description = undefined;
        props.subLabel = hint; props.accessibilityHint = hint;
        // Whichever prop the row uses to toggle, it now reaches fakeDeafRowChange.
        const handlers = [];
        for (const name of Object.keys(props)) if (/^on[A-Z]/.test(name) && typeof props[name] === "function") { props[name] = fakeDeafRowChange; handlers.push(name); }
        if (!handlers.length) props.onValueChange = fakeDeafRowChange;
        const label = tr("Fake deafen");
        props.label = label; props.accessibilityLabel = label;
        // Our own icon in place of Discord's. If the row isn't shaped as expected it keeps the one it was copied with.
        try {
            const icon = props.icon;
            const slot = icon && icon.props ? Object.keys(icon.props).find(name => typeof icon.props[name] === "function") : null;
            if (slot) props.icon = React.cloneElement(icon, {[slot]:FakeDeafIcon});
        } catch (_) { void _; }
        return el(React.Fragment, null, row, el(row.type, props));
    }
    function quickConfirm(orig, self, args) {
        const popup = args[0];
        if (!popup || typeof popup.onConfirm !== "function" || !locale || !locale.intl || !locale.t)
            return orig.apply(self, args);
        const title = popup.children && popup.children.props && popup.children.props.title;
        const texts = [title, popup.body].filter(text => typeof text === "string");
        // Localized, exact confirmation strings. No generic 'delete' matching, and
        // no interception of leave-server, ban, channel or account confirmations.
        function matches(key) {
            const token = locale.t[key];
            const label = token && locale.intl.string(token);
            return typeof label === "string" && label.length > 3 && texts.some(text => text === label);
        }
        if (enabled("quickDelete") && (matches("AMvpS4") || matches("vXZ+Fo"))) {
            patchHit("quickDelete");
            return popup.onConfirm();
        }
        if (enabled("fastDeleteChannels") && settings.fastDeleteChannelsConfirm && fastDeleteAlert(popup)) { patchHit("fastDeleteChannels"); return popup.onConfirm(); }
        // Skip pin confirmation (based on NoConfirmPin by Skamt): LongPressMessageActionSheetUtils (9988) asks "Are you sure you
        // want to pin this message?" (WG5dyo) inside the alert's children, and "You sure you want to remove this pinned message?"
        // (NjEPp7) as the unpin alert's body. Only those two exact texts in Discord's language skip the alert.
        if (enabled("noConfirmPin")) {
            alertTexts(popup.children, texts, 0);
            if (matches("WG5dyo") || matches("NjEPp7")) { patchHit("noConfirmPin"); return popup.onConfirm(); }
        }
        return orig.apply(self, args);
    }
    // The plain strings inside an alert's children (a few levels of React elements), added to `out`.
    function alertTexts(node, out, depth) {
        if (node == null || depth > 5) return out;
        if (typeof node === "string") { out.push(node); return out; }
        if (Array.isArray(node)) { for (let i = 0; i < node.length && i < 20; i++) alertTexts(node[i], out, depth + 1); return out; }
        const props = typeof node === "object" && node.props;
        if (props) { alertTexts(props.children, out, depth + 1); if (typeof props.title === "string") out.push(props.title); }
        return out;
    }
    function deletedKey(channelId, id) { return channelId + ":" + id; }
    function invalidateDeleted() { deletedRevision++; deletedViews.clear(); }
    function keepDeleted(key, entry) {
        deleted.set(key, entry);
        let bucket = deletedByChannel.get(entry.channelId);
        if (!bucket) deletedByChannel.set(entry.channelId, bucket = new Map());
        bucket.set(key, entry);
        if (features.bulkDelete && bulkDelete.active && bulkDelete.selected.has(String(entry.id))) bulkDeletePruneKept();
    }
    function dropDeleted(key) {
        const entry = deleted.get(key);
        if (!entry) return null;
        deleted.delete(key);
        const bucket = deletedByChannel.get(entry.channelId);
        if (bucket) { bucket.delete(key); if (!bucket.size) deletedByChannel.delete(entry.channelId); }
        return entry;
    }
    function retainable(message, event) {
        // Only messages someone else removed from the server. Your own deletions, unsent or
        // failed local messages and dismissed ephemeral ("Only you can see this") messages
        // must disappear exactly like stock Discord.
        // Your own sent messages are kept too (red outline), as intended: every deletion is kept.
        if (!message) return false;
        if (message.state != null && message.state !== "SENT") return false;
        return !((Number(message.flags) || 0) & 64);
    }
    function persistDeleted() {
        // Coalesce bursts (raids, purges) into one archive write instead of one full
        // serialization per deleted message.
        // Once the archive is erased there is nothing on disk to update: don't rewrite the
        // same empty file for every later deletion while saving is off.
        if (!files || status.storage === "loading" ||
            !(settings.noDeleteSave || archiveRestored || status.archive && status.archive !== "erased")) return;
        if (archiveTimer !== undefined) return;
        archiveTimer = later(() => { archiveTimer = undefined; writeArchive(); }, 750);
    }
    function writeArchive() {
        if (!files || status.storage === "loading") return;
        const user = userStore && userStore.getCurrentUser && userStore.getCurrentUser();
        if (settings.noDeleteSave && (!user || !archiveRestored)) return;
        try {
            // Each kept message is turned into text once and reused, so a new deletion no longer re-serializes
            // up to 5000 others. The same text as JSON.stringify of the whole archive.
            const parts = [];
            if (settings.noDeleteSave) deleted.forEach(entry => { const text = archiveText(entry); if (text) parts.push(text); });
            // With No limit the file could outgrow what can be read back: it keeps the newest messages that fit.
            let size = 0, first = parts.length;
            while (first > 0 && size + parts[first - 1].length + 1 < ARCHIVE_BYTES / 2) size += parts[--first].length + 1;
            if (first) parts.splice(0, first);
            // Edit history rides in the same file. Older releases ignore the extra key, so nothing breaks either way.
            const history = [];
            if (settings.noDeleteSave && settings.noDeleteEdits) edits.forEach(entry => { const text = editText(entry); if (text) history.push(text); });
            const text = "{\"version\":1,\"accountId\":" + JSON.stringify(settings.noDeleteSave && user ? user.id : null) +
                ",\"messages\":[" + parts.join(",") + "]" + (history.length ? ",\"edits\":[" + history.join(",") + "]" : "") + "}";
            // A file this big can never be read back. It used to stay queued, so a write already in progress
            // saved it anyway right after, and kept up to 32 MB of text in memory until the next deletion.
            if (text.length > ARCHIVE_BYTES) throw new Error("Deleted message archive exceeds 32 MB");
            archivePending = text;
        } catch (_) { status.archive = "save failed"; notify(); return; }
        if (archiveWriting) return;
        archiveWriting = true;
        function write() {
            const snapshot = archivePending; archivePending = undefined;
            return Promise.resolve().then(() => files.writeFile("documents", ARCHIVE, snapshot, "utf8"))
                .then(() => {status.archive = settings.noDeleteSave ? "saved locally" : "erased";}, () => {status.archive = "save failed";})
                .then(() => {notify(); if (archivePending !== undefined) return write(); archiveWriting = false;});
        }
        Promise.resolve().then(write);
    }
    function restoreDeleted() {
        if (!enabled("noDelete") || !enabled("noDeleteSave") || !files || !messageRecords || archiveRestored || archiveLoading || status.storage === "loading") return;
        patchHit("noDelete");
        const user = userStore && userStore.getCurrentUser && userStore.getCurrentUser();
        const constants = files.getConstants && files.getConstants();
        if (!user || !constants || typeof constants.DocumentsDirPath !== "string") return;
        const accountId = user.id, path = constants.DocumentsDirPath.replace(/\/$/, "") + "/" + ARCHIVE;
        archiveLoading = true;
        let readable = false;
        Promise.resolve().then(() => files.fileExists(path)).then(exists => exists ? files.readFile(path,"utf8") : null).then(text => {
            readable = true;
            const current = userStore.getCurrentUser();
            if (!enabled("noDelete") || !enabled("noDeleteSave") || !current || current.id !== accountId) return;
            // Messages kept before the archive loaded, or saved ones that didn't all fit, mean the file needs updating.
            // Otherwise it already says exactly this, and opening Discord no longer rewrites it every time.
            // Edits made before the archive loaded are newer than what's saved, so the file needs updating too.
            let restored = 0, changed = deleted.size > 0 || edits.size > 0 || !text, saved = null;
            if (text) {
                if (text.length > ARCHIVE_BYTES) throw new Error("Archive too large");
                try { saved = JSON.parse(text); } catch (_) { saved = null; changed = true; }
                if (saved.version !== 1 || !Array.isArray(saved.messages) || saved.messages.length > MAX_DELETED) throw new Error("Invalid archive");
                if (saved.accountId !== accountId) changed = true;
                else saved.messages.forEach(entry => {
                    if (!entry || typeof entry.id !== "string" || typeof entry.channelId !== "string" || !entry.message || entry.message.id !== entry.id || entry.message.channel_id !== entry.channelId || !entry.message.author) { changed = true; return; }
                    const key = deletedKey(entry.channelId,entry.id);
                    if (deleted.size < keepCap() && !deleted.has(key)) {
                        try { entry.message = Object.assign({},entry.message); keepDeleted(key,{type:"MESSAGE_DELETE",channelId:entry.channelId,id:entry.id,raw:entry.message,message:markDeleted(messageRecords.createMessageRecord(entry.message))}); restored++; }
                        catch (_) { changed = true; /* Invalid individual records do not poison the archive. */ }
                    } else changed = true;
                });
            }
            // Another account's file was already marked changed above and is never read from.
            if (saved && saved.accountId === accountId && settings.noDeleteEdits && Array.isArray(saved.edits)) saved.edits.slice(-MAX_EDITED).forEach(entry => {
                if (!entry || typeof entry.id !== "string" || typeof entry.channelId !== "string" || !Array.isArray(entry.versions)) { changed = true; return; }
                const versions = entry.versions.filter(v => v && typeof v.content === "string").slice(-MAX_VERSIONS)
                    .map(v => ({content:v.content.slice(0, MAX_VERSION_TEXT + 1), at:typeof v.at === "string" ? v.at : null}));
                const key = deletedKey(entry.channelId, entry.id);
                if (!versions.length || edits.has(key)) { changed = true; return; }
                edits.set(key, {channelId:entry.channelId, id:entry.id, versions}); restored++;
            });
            archiveRestored = true; invalidateDeleted();
            if (changed) persistDeleted(); else status.archive = "saved locally";
            if (!restored && !changed) return;
            if (msgStore && typeof msgStore.emitChange === "function") msgStore.emitChange();
        }).catch(() => {
            status.archive = "restore failed";
            // A file that was read but is damaged can never load. It used to stop saving until Discord restarted,
            // and was read again on every reconnect. Messages kept from now on replace it. A file that couldn't be
            // read at all is left alone and tried again later, so a passing error never erases it.
            const current = userStore.getCurrentUser();
            if (readable && enabled("noDelete") && enabled("noDeleteSave") && current && current.id === accountId) {
                archiveRestored = true;
                if (deleted.size) persistDeleted();
            }
            notify();
        }).finally(() => {archiveLoading = false;});
    }
    let deletedMarks = 0;
    function markDeleted(message) {
        // Identity refresh only. Deletion styling belongs to row presentation, never
        // content: copying, replies, mentions, links and archives retain the original.
        let copy = null;
        try { copy = Object.create(Object.getPrototypeOf(message), Object.getOwnPropertyDescriptors(message)); }
        catch (_) { copy = cloneRecord(message); }
        // ChatManager.determineChangeType (HBC fn54452) deep-compares old and new records with
        // objEquiv (enumerable keys) and returns NOOP for equal ones, so an identical copy never
        // re-rendered the row until the chat was reopened. One enumerable marker key makes the
        // retained record differ and the red outline appear immediately; content is untouched.
        // A new number each time, so a kept row can be redrawn again later (Bulk delete's circles come and go).
        try { Object.defineProperty(copy,"bettercordDeleted",{value:++deletedMarks,enumerable:true,configurable:true}); } catch (_) { void _; }
        return copy;
    }
    // Built on first save, not on every deletion: most people never turn saving on.
    function archiveEntry(entry) {
        if (entry.raw === undefined) { try { entry.raw = rawDeleted(entry.message, entry); } catch (_) { entry.raw = null; } }
        return entry.raw ? {channelId:entry.channelId,id:entry.id,message:entry.raw} : null;
    }
    function editText(entry) {
        if (entry.text === undefined) { try { entry.text = JSON.stringify({channelId:entry.channelId, id:entry.id, versions:entry.versions}); } catch (_) { entry.text = null; } }
        return entry.text;
    }
    // A kept message never changes, so its saved form is worked out once.
    function archiveText(entry) {
        if (entry.text === undefined) { const saved = archiveEntry(entry); try { entry.text = saved ? JSON.stringify(saved) : null; } catch (_) { entry.text = null; } }
        return entry.text;
    }
    function rawDeleted(message, event) {
        // Retain content/metadata only; no tokens, downloaded attachments or remote fetches.
        const raw = {id:event.id,channel_id:event.channelId,content:message.content || "",author:message.author,
            timestamp:message.timestamp && typeof message.timestamp.toISOString === "function" ? message.timestamp.toISOString() : message.timestamp,
            type:message.type || 0,flags:message.flags || 0,attachments:message.attachments || [],embeds:message.embeds || [],
            mentions:message.mentions || [],mention_roles:message.mentionRoles || [],referenced_message:null};
        // Stickers too (#145): without them a kept sticker message came back empty after a restart. MessageRecord reads
        // sticker_items ({id, name, format_type}) back, and stickers for the full objects it may already have.
        const items = message.stickerItems || message.sticker_items;
        if (Array.isArray(items) && items.length) raw.sticker_items = items.filter(Boolean).map(item =>
            ({id:item.id, name:item.name, format_type:item.format_type != null ? item.format_type : item.formatType}));
        if (Array.isArray(message.stickers) && message.stickers.length) raw.stickers = message.stickers;
        return JSON.parse(JSON.stringify(raw));
    }
    // A new color or brightness for kept messages reaches chat at once: Discord redraws a row when its message
    // updates, so the newest 200 kept messages get the same no-op MESSAGE_UPDATE NoDelete sends when it keeps one.
    function deletedRedraw() {
        if (!dispatcher || !deleted.size || !enabled("noDelete")) return;
        Array.from(deleted.values()).slice(-200).forEach(entry => {
            const message = entry.message;
            try { dispatcher({type:"MESSAGE_UPDATE", message:{id:entry.id, channel_id:entry.channelId, content:message && message.content || ""}}); } catch (_) { void _; }
        });
    }
    // One Flux removal per channel instead of one dispatch (and store emit) per message.
    function dispatchRemovals(entries) {
        if (!dispatcher || !entries.length) return;
        const byChannel = new Map();
        entries.forEach(entry => { const ids = byChannel.get(entry.channelId); if (ids) ids.push(entry.id); else byChannel.set(entry.channelId, [entry.id]); });
        byChannel.forEach((ids, channelId) => dispatcher(ids.length === 1 ? {type:"MESSAGE_DELETE",channelId,id:ids[0]} : {type:"MESSAGE_DELETE_BULK",channelId,ids}));
    }
    function trimDeleted() {
        // Lowering the maximum from 5000 to 1 used to send up to 4999 separate deletes.
        const removed = [];
        while (deleted.size > keepCap()) {
            const pending = dropDeleted(deleted.keys().next().value);
            if (!pending) break;
            removed.push(pending);
        }
        if (!removed.length) return;
        invalidateDeleted(); persistDeleted(); dispatchRemovals(removed);
    }
    function clearDeleted(remove, keepArchive) {
        const events = Array.from(deleted.values());
        deleted.clear(); deletedByChannel.clear(); invalidateDeleted();
        if (remove) dispatchRemovals(events);
        if (remove && !keepArchive) persistDeleted();
    }
    function retainedMessage(orig, self, args) {
        // Hot path (every row render): skip the key build while nothing is kept in this channel.
        const bucket = deleted.size && enabled("noDelete") && deletedByChannel.get(args[0]);
        const entry = bucket && bucket.get(deletedKey(args[0],args[1]));
        return entry ? entry.message : orig.apply(self,args);
    }
    // getMessage(channelId, messageId), the usual call: same logic without the arguments object.
    retainedMessage.call2 = (orig, self, channelId, messageId) => {
        const bucket = deleted.size && enabled("noDelete") && deletedByChannel.get(channelId);
        const entry = bucket && bucket.get(deletedKey(channelId, messageId));
        return entry ? entry.message : orig.call(self, channelId, messageId);
    };
    function retainedMessages(orig, self, args) {
        const result = orig.apply(self,args), channelId = args[0];
        if (!deletedByChannel.size || !enabled("noDelete") || !result) return result;
        const bucket = deletedByChannel.get(channelId);
        if (!bucket || typeof result.merge !== "function") return result;
        const cached = deletedViews.get(channelId);
        if (cached && cached.orig === result && cached.revision === deletedRevision) return cached.value;
        const array = Array.isArray(result._array) ? result._array : null;
        const first = array && array.length ? String(array[0].id) : null, last = array && array.length ? String(array[array.length - 1].id) : null;
        const older = (a, b) => a.length - b.length || (a === b ? 0 : a < b ? -1 : 1);
        // Whether this window has numeric bounds is the same for every kept message: check it once.
        const bounded = first !== null && /^\d+$/.test(first);
        // Never paste a retained message into a window that doesn't contain its position;
        // that produced out-of-place rows above unloaded history or below an older jump.
        const records = [];
        bucket.forEach(entry => {
            const id = String(entry.id);
            if (bounded && /^\d+$/.test(id)) {
                if (older(id, first) < 0 && result.hasMoreBefore === true) return;
                if (older(id, last) > 0 && result.hasMoreAfter === true) return;
            }
            records.push(entry.message);
        });
        if (!records.length) { deletedViews.set(channelId,{orig:result,revision:deletedRevision,value:result}); return result; }
        // Discord's ChannelMessages has immutable merge()/mutate(), NOT clone().
        // clone() exists only on its internal before/after caches. Never mutate the store.
        let value = typeof result.clone === "function" ? result.clone().merge(records) : result.merge(records);
        // Native merge appends cache-missing records without sorting. Re-sort only
        // our private view's array, via native immutable mutate, never the live store.
        if (typeof value.mutate === "function" && Array.isArray(value._array)) value = value.mutate(copy => {
            // Check each id once, up front: the comparator then only reads a field (Map lookups per comparison cost 1.36x).
            const array = copy._array, count = array.length, items = new Array(count);
            for (let i = 0; i < count; i++) {
                const text = String(array[i].id);
                items[i] = {message:array[i], id:/^\d+$/.test(text) ? text : null};
            }
            items.sort((a,b) => {
                const left = a.id, right = b.id;
                if (left === null || right === null) return 0;
                return left.length - right.length || (left === right ? 0 : left < right ? -1 : 1);
            });
            for (let i = 0; i < count; i++) array[i] = items[i].message;
        },true);
        if (deletedViews.size >= 16) deletedViews.delete(deletedViews.keys().next().value);
        deletedViews.set(channelId,{orig:result,revision:deletedRevision,value});
        return value;
    }
    // getMessages(channelId), called on every chat render and store check: skip arguments allocation.
    retainedMessages.call1 = (orig, self, channelId) => {
        if (!deletedByChannel.size || !enabled("noDelete") || !deletedByChannel.has(channelId)) return orig.call(self, channelId);
        return retainedMessages(orig, self, [channelId]);
    };
    function rememberDeleted(event, orig, self) {
        const key = deletedKey(event.channelId, event.id);
        if (deleted.has(key)) return true;
        // A bulk delete is meant to clear messages for real: keeping each one first flashed it red, saved the archive and
        // took a second removal right after.
        if (features.bulkDelete && bulkDelete.removing.size && bulkDelete.removing.has(key)) return false;
        if (silentRemoving.size && silentRemoving.has(key)) return false;
        const message = msgStore && msgStore.getMessage(event.channelId,event.id);
        if (!retainable(message, event)) return false;
        logMessage("d", message, event.channelId, message.content || "");
        while (deleted.size >= keepCap()) {
            const pending = dropDeleted(deleted.keys().next().value);
            if (!pending) break;
            orig.call(self,{type:"MESSAGE_DELETE",channelId:pending.channelId,id:pending.id});
        }
        keepDeleted(key,{type:"MESSAGE_DELETE",channelId:event.channelId,id:event.id,message:markDeleted(message),raw:undefined});
        invalidateDeleted(); persistDeleted();
        // Update the underlying collection too: native row diffing compares record identity.
        // The retained view supplies a new record; do not corrupt content to force a diff.
        // The store's own MESSAGE_UPDATE change re-renders; never emitChange mid-dispatch.
        return orig.call(self,{type:"MESSAGE_UPDATE",message:{id:event.id,channel_id:event.channelId,content:message.content || ""}}) || true;
    }
    // Kept messages and edit history of channels that are gone for good.
    function forgetChannels(ids) {
        let dropped = false;
        ids.forEach(id => {
            const bucket = deletedByChannel.get(id);
            if (bucket) { Array.from(bucket.keys()).forEach(dropDeleted); dropped = true; }
        });
        if (dropped) invalidateDeleted();
        for (const [key, entry] of edits) if (ids.has(entry.channelId)) { edits.delete(key); dropped = true; }
        if (dropped) persistDeleted();
    }
    // dispatch(event) for an event no branch below reads (most of the traffic): straight through, no arguments object.
    // Everything else takes the full path with the real arguments.
    const dispatchEventFull = (orig, self, event) => dispatchEvent(orig, self, [event]);
    function dispatchEvent(orig, self, args) {
        const event = args[0];
        if (!event || !DISPATCH_EVENTS.has(event.type)) return orig.apply(self, args);
        if (features.hiddenChannels) channelMetadataEvent(event);
        if (event.type === "LOGOUT") { clearDeleted(false); edits.clear(); archiveRestored = false; clearReviewAuth(); logForget(logs.messages); slowmodeQueueTail.clear(); }
        if (!features.noDelete) return orig.apply(self, args);
        if (RESTORE_EVENTS.has(event.type)) Promise.resolve().then(restoreDeleted);
        // Views are keyed by the store's own ChannelMessages identity, so unrelated events
        // (typing, presence, reactions) no longer force a re-merge and re-sort of every chat.
        if (event.type === "CHANNEL_DELETE" && (deleted.size || edits.size)) forgetChannels(new Set([event.channel && event.channel.id || event.channelId || event.id]));
        // Leaving a server (not an outage, which says unavailable) used to keep its kept messages and edit history
        // in memory and in the saved file for good, where nothing could ever show or remove them.
        if (event.type === "GUILD_DELETE" && event.guild && event.guild.id && !event.guild.unavailable && (deleted.size || edits.size)) {
            const ids = new Set(), guild = event.guild.id;
            const inGuild = channelId => { const channel = receivedChannel(channelId); return !!(channel && channel.guild_id === guild); };
            deletedByChannel.forEach((bucket, channelId) => { if (inGuild(channelId)) ids.add(channelId); });
            edits.forEach(entry => { if (!ids.has(entry.channelId) && inGuild(entry.channelId)) ids.add(entry.channelId); });
            if (ids.size) forgetChannels(ids);
        }
        if (!enabled("noDelete")) return orig.apply(self, args);
        if (event.type === "MESSAGE_UPDATE" && (settings.noDeleteEdits || settings.noDeleteLogEdits)) rememberEdit(event.message);
        if (event.type === "MESSAGE_DELETE" && event.channelId && event.id) {
            // Your own deletion of a message we were already showing: remove it for real.
            const kept = rememberDeleted(event, orig, self);
            // Discord's deleteMessage chains .then() on dispatch(); always hand back a thenable.
            if (kept) return kept === true ? Promise.resolve() : kept;
        }
        if (event.type === "MESSAGE_DELETE_BULK" && event.channelId && Array.isArray(event.ids)) {
            const remaining = event.ids.filter(id => !rememberDeleted({channelId:event.channelId,id}, orig, self));
            if (!remaining.length) return Promise.resolve();
            const next = Array.from(args); next[0] = cloneRecord(event, {ids:remaining});
            return orig.apply(self, next);
        }
        return orig.apply(self, args);
    }
    dispatchEvent.call1 = (orig, self, event) => !event || !DISPATCH_EVENTS.has(event.type) ? orig.call(self, event) :
        dispatchEventFull(orig, self, event);
    // Only a real edit counts: Discord's own update carries edited_timestamp and new text. Link previews,
    // reactions, pins and the update NoDelete sends for a kept message have no edit time or keep the text.
    function rememberEdit(update) {
        if (!update || typeof update.content !== "string" || !update.edited_timestamp || !update.id || !update.channel_id || !msgStore) return;
        let current;
        try { current = msgStore.getMessage(update.channel_id, update.id); } catch (_) { return; }
        const before = current && current.content;
        if (typeof before !== "string" || before === update.content) return;
        logMessage("e", current, update.channel_id, update.content, before);
        if (!settings.noDeleteEdits) return;
        const key = deletedKey(update.channel_id, update.id);
        let entry = edits.get(key);
        if (entry) edits.delete(key);
        else {
            if (edits.size >= MAX_EDITED) edits.delete(edits.keys().next().value);
            entry = {channelId:update.channel_id, id:update.id, versions:[]};
        }
        const at = current.editedTimestamp || current.timestamp;
        entry.versions.push({content:before.length > MAX_VERSION_TEXT ? before.slice(0, MAX_VERSION_TEXT) + "\u2026" : before,
            at:at && typeof at.toISOString === "function" ? at.toISOString() : typeof at === "string" ? at : null});
        if (entry.versions.length > MAX_VERSIONS) entry.versions.splice(0, entry.versions.length - MAX_VERSIONS);
        entry.text = undefined; entry.view = undefined; entry.joined = undefined;
        edits.set(key, entry);
        persistDeleted();
    }
    // Earlier versions sit above the message in one quote bar, each as small grey struck-through text: Discord's
    // own native block quote, subtext and strikethrough nodes, so it follows the theme and font like any message.
    // Plain text only, so an old version can never ping anyone or open a link.
    // Its last line is a small "Remove edit history" link that removes it on the spot (#130).
    function editHistoryNodes(entry) {
        if (entry.view) return entry.view;
        const lines = [];
        entry.versions.forEach((version, index) => {
            if (index) lines.push({type:"br"});
            lines.push({type:"subtext", content:[{type:"s", content:[{type:"text", content:version.content || "(empty)"}]}]});
        });
        lines.push({type:"br"}, {type:"subtext", content:[noDeleteLink(tr("Remove edit history"), NODELETE_HISTORY, entry.channelId, entry.id, "")]});
        entry.view = {type:"blockQuote", content:lines};
        return entry.view;
    }
    // Tappable links in a kept message use the native renderer's own dismiss link (LinkContextData.BindDismissMessage),
    // marked by its loggingName so the tap reaches noDeleteTapLink instead of Discord's ephemeral-message dismiss.
    const NODELETE_DISMISS = "bettercord-nodelete-dismiss", NODELETE_HISTORY = "bettercord-nodelete-history", NODELETE_HELP = "bettercord://nodelete";
    function noDeleteLink(label, kind, channelId, id, username) {
        return {type:"link", content:[{type:"text", content:label}],
            target:{action:"bindDismissMessage", message:{id:String(id), channel_id:String(channelId), loggingName:kind, author:{username:String(username || "")}}}};
    }
    // "This message was deleted \u2022 Dismiss message" under a kept deleted message: the native line Discord draws under an
    // ephemeral message ("Only you can see this \u2022 Dismiss message"), with the same eye icon. Its "?" opens this feature's page.
    const noDeleteIndications = new Map();
    function noDeleteIndication(source, channelId, id) {
        const author = source && source.author, username = author && (author.username || author.globalName) || "";
        const text = tr("This message was deleted") + " \u2022 ", dismiss = tr("Dismiss message"), key = channelId + ":" + id;
        const hit = noDeleteIndications.get(key);
        if (hit && hit.text === text && hit.dismiss === dismiss) return hit.value;
        const value = {content:[{type:"text", content:text}, noDeleteLink(dismiss, NODELETE_DISMISS, channelId, id, username)],
            helpArticleLink:NODELETE_HELP, helpButtonAccessibilityLabel:tr("Keep deleted messages")};
        if (noDeleteIndications.size > 500) noDeleteIndications.clear();
        noDeleteIndications.set(key, {text, dismiss, value});
        return value;
    }
    // MessagesHandlers.handleTapLink: the two links above and the "?" (a URL tap). Anything else goes on to Discord.
    function noDeleteTapLink(event) {
        if (!enabled("noDelete")) return false;
        const data = event && event.nativeEvent && event.nativeEvent.data;
        if (!data) return false;
        const node = data.node, url = data.url || node && typeof node.target === "string" && node.target;
        if (typeof url === "string" && url.indexOf(NODELETE_HELP) === 0) { openSettings("BETTERCORD_NODELETE"); return true; }
        const message = data.message, kind = message && message.loggingName;
        if (data.action !== "bindDismissMessage" || (kind !== NODELETE_DISMISS && kind !== NODELETE_HISTORY)) return false;
        const channelId = String(message.channel_id || message.channelId), id = String(message.id || data.messageId), key = deletedKey(channelId, id);
        if (kind === NODELETE_DISMISS) noDeleteDismiss(key);
        else {
            let live = null;
            try { if (msgStore && typeof msgStore.getMessage === "function") live = msgStore.getMessage(channelId, id); } catch (_) { void _; }
            noDeleteHideHistory(key, live);
        }
        return true;
    }
    function withEditHistory(message, channelId, id) {
        if (!edits.size || !settings.noDeleteEdits || !message || !Array.isArray(message.content)) return message;
        const entry = edits.get(deletedKey(channelId, id));
        if (!entry || !entry.versions.length) return message;
        // Rows are generated again for every change in the chat; reuse the joined content while neither side changed.
        const view = editHistoryNodes(entry), joined = entry.joined;
        const content = joined && joined.view === view && joined.source === message.content ? joined.value :
            (entry.joined = {view, source:message.content, value:[view].concat(message.content)}).value;
        return cloneRecord(message, {content});
    }
    // Message log (Keep deleted messages) and Activity log (User activity notifications): every deleted or edited message,
    // and what the people you watch did, oldest first. No limit while Discord runs; saved on this phone, one file per
    // account, which keeps the newest 64 MB (hundreds of thousands of entries).
    const LOG_BYTES = 64 * 1024 * 1024, LOG_TEXT = 4000;
    const logs = {messages:{name:"messages", feature:"noDelete", entries:[], account:null, state:"idle", revision:0, timer:undefined, writing:false, pending:undefined, wake:undefined},
        activity:{name:"activity", feature:"userNotif", entries:[], account:null, state:"idle", revision:0, timer:undefined, writing:false, pending:undefined, wake:undefined}};
    // Each entry is turned into text once, so a new one doesn't re-serialize the whole log. logRoutes: the log pages' screens.
    const logTexts = new WeakMap(), logScreens = {};
    function logClip(text) { return typeof text === "string" ? (text.length > LOG_TEXT ? text.slice(0, LOG_TEXT) + "\u2026" : text) : ""; }
    function logUser(user, id, name) {
        const u = user || {};
        const out = {id:String(u.id || id || ""), n:String(name || u.globalName || u.global_name || u.username || id || "?")};
        if (typeof u.username === "string" && u.username) out.h = u.username;
        if (typeof u.avatar === "string" && u.avatar) out.a = u.avatar;
        if (u.bot) out.b = 1;
        return out;
    }
    // Where it happened, by name, so the log still reads right after a channel is renamed or deleted.
    function logPlace(entry, channelId, guildId) {
        entry.c = String(channelId || "");
        let channel = null;
        try { channel = channelId ? receivedChannel(channelId) : null; } catch (_) { void _; }
        const gId = guildId || channel && (channel.guild_id || channel.guildId);
        if (gId) {
            entry.g = String(gId);
            const guilds = inspectedExport(5115, "default");
            let guild = null;
            try { guild = guilds && typeof guilds.getGuild === "function" ? guilds.getGuild(gId) : null; } catch (_) { void _; }
            if (guild && typeof guild.name === "string") entry.gn = guild.name;
        } else entry.dm = 1;
        const name = channel && typeof channel.name === "string" ? channel.name.trim() : "";
        if (name) entry.cn = gId && features.cleanChannels ? channelNameFormat(channel, name) : name;
        return entry;
    }
    function logValid(entry) { return !!entry && typeof entry === "object" && typeof entry.k === "string" && typeof entry.t === "number" && !!entry.u && typeof entry.u.id === "string"; }
    function logFile(log) { return "bettercord-log-" + log.name + "-" + log.account + ".json"; }
    // The signed-in account's log, read from this phone the first time it's needed. False while nobody is signed in.
    function logReady(log) {
        const me = currentUser(), account = me && typeof me.id === "string" ? me.id : null;
        if (!account) return false;
        if (log.account !== account) {
            log.account = account; log.entries = []; log.state = "loading"; log.revision++;
            logLoad(log, account);
        }
        return true;
    }
    function logLoad(log, account) {
        let constants = null;
        try { constants = files && typeof files.getConstants === "function" ? files.getConstants() : null; } catch (_) { void _; }
        if (!constants || typeof constants.DocumentsDirPath !== "string") { log.state = "unsaved"; return; }
        const path = constants.DocumentsDirPath.replace(/\/$/, "") + "/" + logFile(log);
        let readable = false;
        Promise.resolve().then(() => files.fileExists(path)).then(exists => exists ? files.readFile(path, "utf8") : null).then(text => {
            readable = true;
            if (log.account !== account) return;
            const saved = safeJsonParse(text, null);
            const old = saved && Array.isArray(saved.entries) ? saved.entries.filter(logValid) : [];
            const added = log.entries.length;
            log.entries = old.concat(log.entries); log.state = "ready"; log.revision++;
            if (added) logPersist(log);
            logWake(log);
        }).catch(() => {
            if (log.account !== account) return;
            // A damaged file is replaced by what's logged from now on; one that couldn't be read at all is left alone.
            log.state = readable ? "ready" : "unsaved"; log.revision++;
            if (readable && log.entries.length) logPersist(log);
            logWake(log);
        });
    }
    function logPersist(log) {
        if (log.state !== "ready" || !files || log.timer !== undefined) return;
        log.timer = later(() => { log.timer = undefined; logWrite(log); }, 2000);
    }
    function logText(entry) {
        let text = logTexts.get(entry);
        if (text === undefined) { try { text = JSON.stringify(entry); } catch (_) { text = ""; } logTexts.set(entry, text); }
        return text;
    }
    function logWrite(log) {
        if (log.state !== "ready" || !files || !log.account) return;
        // Newest first until the file is full, so a log too big to save loses its oldest entries, never new ones.
        const parts = [];
        let size = 0;
        for (let i = log.entries.length - 1; i >= 0; i--) {
            const text = logText(log.entries[i]);
            if (!text) continue;
            if (size + text.length + 1 > LOG_BYTES) break;
            parts.push(text); size += text.length + 1;
        }
        parts.reverse();
        log.pending = {name:logFile(log), text:"{\"version\":1,\"entries\":[" + parts.join(",") + "]}"};
        if (log.writing) return;
        log.writing = true;
        const write = () => {
            const job = log.pending; log.pending = undefined;
            return Promise.resolve().then(() => files.writeFile("documents", job.name, job.text, "utf8")).catch(() => {})
                .then(() => { if (log.pending !== undefined) return write(); log.writing = false; });
        };
        Promise.resolve().then(write);
    }
    // A burst (a purge, everyone coming online at once) redraws an open log once, not once per entry.
    function logWake(log) {
        if (log.wake !== undefined) return;
        log.wake = later(() => { log.wake = undefined; notify(log.feature); }, 300);
    }
    function logAdd(log, entry) {
        if (!logReady(log)) return;
        log.entries.push(entry); log.revision++;
        logPersist(log); logWake(log);
    }
    function logRemove(log, entry) {
        const index = log.entries.lastIndexOf(entry);
        if (index < 0) return;
        log.entries.splice(index, 1); log.revision++;
        logPersist(log); notify(log.feature);
    }
    // Clearing is what you asked for, so it also replaces a saved file that couldn't be read.
    function logClear(log) {
        log.entries = []; log.revision++;
        if (log.account && files) { log.state = "ready"; logWrite(log); }
        notify(log.feature);
    }
    // Signing out: anything not yet saved is written first, and the next account starts from its own log.
    function logForget(log) {
        if (log.state === "ready" && log.timer !== undefined) logWrite(log);
        log.account = null; log.entries = []; log.state = "idle"; log.revision++;
    }
    function logMessage(kind, message, channelId, content, before) {
        if (!message || !(kind === "d" ? settings.noDeleteLogDeleted : settings.noDeleteLogEdits)) return;
        const author = message.author, me = currentUser();
        if (!author || !author.id) return;
        if (!settings.noDeleteLogOwn && me && author.id === me.id) return;
        if (!settings.noDeleteLogBots && author.bot) return;
        const entry = logPlace({k:kind, t:Date.now(), m:String(message.id), u:logUser(author), x:logClip(content)}, channelId, message.guild_id || message.guildId);
        if (kind === "e") entry.b = logClip(before);
        const sent = message.timestamp, at = typeof sent === "string" ? Date.parse(sent) : sent && typeof sent.valueOf === "function" ? Number(sent.valueOf()) : NaN;
        if (isFinite(at)) entry.st = at;
        const count = Array.isArray(message.attachments) ? message.attachments.length : 0;
        if (count) entry.f = count;
        logAdd(logs.messages, entry);
    }
    // A kept message's hold menu (LongPressMessageActionSheet 9978): Dismiss for a deleted message, Remove edit history
    // for an edited one, first in the menu, besides the links in the chat (#130).
    function noDeleteSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("noDelete") || !React || !tree || !message || !message.id) return tree;
        const channelId = String(message.channel_id || message.channelId || props.channel && props.channel.id || "");
        if (!channelId) return tree;
        const key = deletedKey(channelId, String(message.id));
        const kept = deleted.has(key), history = !kept && !!settings.noDeleteEdits && edits.has(key);
        if (!kept && !history) return tree;
        const label = kept ? tr("Dismiss deleted message") : tr("Remove edit history"), Icon = bcIcon(6984, "EyeSlashIcon");
        let added = false;
        return cloneTree(tree, function (node, nodeProps) {
            if (added || !Array.isArray(nodeProps.children)) return nodeProps;
            const rows = nodeProps.children.filter(child => child && child.props && typeof child.props.label === "string" && typeof child.props.onPress === "function");
            if (!rows.length || nodeProps.children.some(child => child && child.key === "bettercord-nodelete")) return nodeProps;
            added = true;
            const template = rows[0], icon = template.props.icon;
            const row = React.cloneElement(template, {key:"bettercord-nodelete", label, arrow:false, variant:undefined, disabled:false,
                icon:icon && icon.props && "IconComponent" in icon.props ? React.cloneElement(icon, {IconComponent:Icon}) : icon,
                onPress:function () {
                    const sheets = reviewUI().sheets;
                    try { if (sheets && typeof sheets.hideActionSheet === "function") sheets.hideActionSheet("MessageLongPressActionSheet"); } catch (_) { void _; }
                    if (typeof props.onClose === "function") try { props.onClose(); } catch (_) { void _; }
                    if (kept) noDeleteDismiss(key); else noDeleteHideHistory(key, message);
                }});
            const index = nodeProps.children.indexOf(template);
            return cloneRecord(nodeProps, {children:nodeProps.children.slice(0, index).concat([row], nodeProps.children.slice(index))});
        }, 0, () => added);
    }
    function noDeleteDismiss(key) {
        const entry = dropDeleted(key);
        if (!entry) return;
        invalidateDeleted(); persistDeleted();
        // Discord's own dispatch, bound before Bettercord hooked it, so the removal isn't kept again.
        if (dispatcher) try { dispatcher({type:"MESSAGE_DELETE", channelId:entry.channelId, id:entry.id}); } catch (_) { void _; }
        notify("noDelete");
        reviewToast(reviewUI(), "Deleted message dismissed", bcIcon(6984, "EyeSlashIcon"));
    }
    function noDeleteHideHistory(key, message) {
        const entry = edits.get(key);
        if (!entry) return;
        edits.delete(key); persistDeleted();
        // A row is drawn again only when its message changes: a zero-width space for a moment, then the real text.
        const content = message && typeof message.content === "string" ? message.content : null;
        if (dispatcher && content !== null) {
            const update = text => { try { dispatcher({type:"MESSAGE_UPDATE", message:{id:entry.id, channel_id:entry.channelId, content:text}}); } catch (_) { void _; } };
            update(content + "\u200b"); later(() => update(content), 120);
        }
        notify("noDelete");
        reviewToast(reviewUI(), "Edit history removed", bcIcon(6984, "EyeSlashIcon"));
    }
    function deleteMessage(orig, self, args) {
        const key = deletedKey(args[0], args[1]), event = deleted.get(key);
        if (event && dispatcher) {
            dropDeleted(key); invalidateDeleted(); persistDeleted(); dispatcher({type:"MESSAGE_DELETE",channelId:event.channelId,id:event.id});
            return Promise.resolve(); // Dismiss locally; never DELETE an already-deleted message on the server.
        }
        // Your own deletions are kept like anyone else's, so there is nothing to track here.
        return orig.apply(self, args);
    }
    const JUMP_GROUP_STYLE = {gap:8}, JUMP_FLIP_STYLE = {transform:[{scaleY:-1}]};
    function jumpButton(orig, self, args) {
        if (React) useSettings("jumpToTop");
        const props = args[0], screenIndex = props && props.screenIndex;
        // Same native hooks as JumpToPresent; respects composer resizing and suggestion bars.
        const inputHeight = chatHeight && chatHeight.useChatInputContainerHeight(screenIndex);
        const suggestionHeight = chatHeight && chatHeight.useSmallSuggestionBarHeight(screenIndex);
        const result = orig.apply(self, args);
        if (!enabled("jumpToTop") || !React || !RN || !props || !props.channelId || !msgActions) return result;
        patchHit("jumpToTop");
        const channelId = props.channelId;
        if (hiddenChannel(channelId)) return result;
        let returnMessageId;
        if (msgStore && typeof msgStore.getMessages === "function") {
            const msgs = msgStore.getMessages(channelId);
            if (msgs) {
                if (msgs.ready && !msgs.hasMoreBefore && msgs.length <= 1) return result;
                const last = typeof msgs.last === "function" ? msgs.last() : null;
                if (last && last.id) returnMessageId = last.id;
            }
        }
        const onPress = () => msgActions.jumpToMessage({channelId, messageId:channelId, flash:true, jumpType:"ANIMATED", returnMessageId});
        const child = result && result.props && result.props.children;
        if (child && child.props && typeof child.props.onPress === "function") {
            const top = React.cloneElement(child, {key:"bettercord-jump-top", onPress, accessibilityLabel:tr("Jump to top")});
            return React.cloneElement(result, {children:el(RN.View, {style:JUMP_GROUP_STYLE},
                el(RN.View, {style:JUMP_FLIP_STYLE}, top), child)});
        }
        if (result || !jumpPill || !jumpIcon) return result;
        // Never render bare black text over chat/media. Use Discord's themed native pill.
        const bottom = Math.max(0,Number.isFinite(inputHeight) ? inputHeight : 64) + Math.max(0,Number(suggestionHeight) || 0) + 12;
        return el(RN.View, {pointerEvents:"box-none", style:{position:"absolute",bottom,right:16}},
            el(RN.View,{style:JUMP_FLIP_STYLE},
                el(jumpPill,{icon:jumpIcon,onPress,accessibilityLabel:tr("Jump to top")})));
    }
    function hiddenCan(orig, self, args) {
        // One real permission check per call. The old path ran it twice for every visible
        // channel, and re-checked canBasicChannel with the full can(), which reads a
        // different record shape (352.17 PermissionStore: basicPermissions).
        const real = orig.apply(self, args);
        if (real || !enabled("hiddenChannels")) return real;
        const bit = args[0], channel = args[1];
        // Escape hatch: a channel with realCheck asks for the true permission result.
        // Loose equality: VIEW_CHANNEL can be BigInt/object across module copies.
        return !!(channel && !channel.realCheck && viewPermission != null && bit == viewPermission &&
            channel.guild_id && channel.type !== 1 && channel.type !== 3) || real;
    }
    // can(permission, channel), the usual call (once per channel per list render): no arguments object.
    hiddenCan.call2 = (orig, self, bit, channel) => {
        const real = orig.call(self, bit, channel);
        if (real || !enabled("hiddenChannels")) return real;
        return !!(channel && !channel.realCheck && viewPermission != null && bit == viewPermission &&
            channel.guild_id && channel.type !== 1 && channel.type !== 3) || real;
    };
    // The mobile list has a second VIEW_CHANNEL filter. Give ONLY that factory a
    // metadata-list facade; the real permission store and all other callers stay stock.
    function listImport(importer, owner) {
        if (owner !== undefined && owner !== 8731) return realImport(importer);
        if (typeof importer !== "function") return importer;
        return function () {
            const result = importer.apply(this,arguments);
            if (!result || arguments[0] !== 5155 && arguments[0] !== 5238) return result;
            const real = result.default || result;
            if (!real || (typeof real !== "object" && typeof real !== "function")) return result;
            try {
                if (arguments[0] === 5155) {
                    const methods=new Map();
                    const facade=new Proxy(real,{get(target,key) {
                        const value=Reflect.get(target,key,target);
                        if (typeof value!=="function") return value;
                        const old=methods.get(key);
                        if (old && old.original===value) return old.bound;
                        const lookup=["getChannel","getBasicChannel"].includes(key);
                        const bound=function () {
                            const channel=value.apply(real,arguments);
                            return lookup && channel && enabled("hiddenChannels") ? (patchHit("hiddenChannels"), displayChannel(channel)) : channel;
                        };
                        methods.set(key,{original:value,bound});return bound;
                    }});
                    return result.default ? cloneWith(result,"default",facade) : facade;
                }
                if (typeof real.can !== "function") return result;
                const facade = Object.create(real);
                facade.can = function (bit, channel) {
                    // Loose equality like hiddenCan: VIEW_CHANNEL can be a BigInt or number across module copies.
                    if (viewPermission != null && bit == viewPermission && hiddenMetadata(channel)) return true;
                    return real.can.apply(real,arguments);
                };
                return result.default ? cloneWith(result,"default",facade) : facade;
            } catch (_) { return result; }
        };
    }
    // The global VIEW_CHANNEL answer also reached the read-state stores: ReadStateStore (6291 canTrackUnreads,
    // getGuildChannelUnreadState) and GuildReadStateStore (6362 isCountableChannel) asked PermissionStore.can and
    // counted locked channels as unread or mentioned, so a server kept its unread dot and badge for messages
    // nobody can open or acknowledge. markGuildsAsRead (14975) read the locked channels the directory adds to
    // SELECTABLE/VOCAL and acknowledged them too. The same answer also reached the server bar's voice badge
    // (GuildMediaStateStore 14788 isBadgeableVoiceChannel: a server lit up for talk in a voice channel you can't
    // join), Happening Now (17190 addUser listed people in locked voice channels) and the ICYMI feed's events in
    // locked channels (ICYMIStore 8727 injectGuildEvents). These modules get Discord's real answers, like stock Discord.
    let realPermissions = null, realGuildChannels = null;
    function realImport(importer) {
        if (typeof importer !== "function") return importer;
        return function () {
            const result = importer.apply(this, arguments), id = arguments[0];
            if (result && id === 5115 && features.serverEdit) return serverEditRealResult(result);
            if (!result || id !== 5176 && id !== 5174) return result;
            const real = result.default || result;
            if (!real || (typeof real !== "object" && typeof real !== "function")) return result;
            try {
                let facade = null;
                if (id === 5176 && permissionsCanOrig) {
                    if (!realPermissions || Object.getPrototypeOf(realPermissions) !== real) {
                        realPermissions = Object.create(real);
                        realPermissions.can = permissionsCanOrig;
                        if (permissionsBasicOrig) realPermissions.canBasicChannel = permissionsBasicOrig;
                    }
                    facade = realPermissions;
                } else if (id === 5174 && guildChannelsGetOrig) {
                    if (!realGuildChannels || Object.getPrototypeOf(realGuildChannels) !== real) {
                        realGuildChannels = Object.create(real);
                        realGuildChannels.getChannels = guildChannelsGetOrig;
                    }
                    facade = realGuildChannels;
                }
                if (!facade) return result;
                return result.default ? cloneWith(result, "default", facade) : facade;
            } catch (_) { return result; }
        };
    }
    function receivedChannel(id) {
        if (!channelStore || !id) return null;
        return channelStore.getChannel(id) || typeof channelStore.getBasicChannel === "function" && channelStore.getBasicChannel(id);
    }
    function realCan(bit, channel) {
        // Real permission result, bypassing our own global facade.
        // Honours the realCheck escape hatch.
        if (channel && channel.realCheck) { channel = Object.assign({}, channel); delete channel.realCheck; }
        // permissionsCanOrig is always set before permissions, so no second path is needed.
        try { return !!permissionsCanOrig && permissionsCanOrig(bit, channel); } catch (_) { return false; }
    }
    // Every channel-list render, row label and directory lookup asks this for each channel. Discord's own can()
    // reads a per-channel permission cache (PermissionStore 4845) that it resets exactly where it bumps
    // getChannelsVersion(), so one answer per record and version is what Discord itself would say. Threads are
    // computed fresh from thread membership without a version bump, so they always ask. Hermes HBC98, 300
    // channels: 156 -> 51 us median per pass (2.92x); a pass right after a bump costs 1.37x once.
    let hiddenKnown = new WeakMap(), hiddenKnownVersion;
    function hiddenMetadata(value) {
        if (!enabled("hiddenChannels")) return false;
        const channel = typeof value === "string" ? receivedChannel(value) : value;
        if (!(channel && channel.guild_id && channel.type !== 1 && channel.type !== 3 && permissions && viewPermission != null)) return false;
        const type = channel.type;
        if (channel.realCheck || !permissionsVersion || type === 10 || type === 11 || type === 12) return !realCan(viewPermission, channel);
        let version;
        try { version = permissionsVersion(); } catch (_) { return !realCan(viewPermission, channel); }
        if (version !== hiddenKnownVersion) { hiddenKnown = new WeakMap(); hiddenKnownVersion = version; }
        const known = hiddenKnown.get(channel);
        if (known !== undefined) return known;
        const hidden = !realCan(viewPermission, channel);
        hiddenKnown.set(channel, hidden);
        return hidden;
    }
    function hiddenChannel(value) {
        const channel = typeof value === "string" ? receivedChannel(value) : value;
        return !!(channel && channel.type !== 4 && hiddenMetadata(channel));
    }
    // Channel records are immutable and replaced on change, so one renamed copy per record and name is reused.
    // A new copy on every lookup gave the channel list a different object each render, and copied every property.
    const renamedChannels = new WeakMap();
    function renamedChannel(channel, name) {
        if (name === channel.name) return channel;
        const known = renamedChannels.get(channel);
        if (known && known.name === name) return known.value;
        const value = cloneWith(channel,"name",name);
        renamedChannels.set(channel, {name, value});
        return value;
    }
    function displayChannel(channel) {
        if (!hiddenMetadata(channel)) return channel;
        return renamedChannel(channel, hiddenName(channel));
    }
    const HIDDEN_BUCKET_TYPES = [0, 2, 4, 5, 10, 11, 12, 13, 15, 16];
    function hiddenDirectory(orig, self, args) {
        const result = orig.apply(self, args), guild = args[0];
        // Always cache names from the current store even while the toggle is off,
        // so enabling later still resolves. This read-only scan never changes permissions.
        // One read of both caches per lookup; the remembered names are reused below.
        let full, basic, source, version;
        // Resolve the account once per lookup, not once per channel, and walk basic then full
        // records: the same final cache as walking the merged map, without visiting basic twice.
        function remember() {
            const current = userStore && userStore.getCurrentUser(), owner = current && current.id;
            // ChannelStore (2068) edits a server's channel table in place (setGuildChannel, deleteChannel) and only
            // bumps getGuildChannelsVersion, so the same table object can hold different channels. Once a server is
            // loaded its basic table is that same object too. Keying on identity alone kept the first merged copy
            // for good: a deleted locked channel stayed listed and a new one never showed.
            version = typeof channelStore.getGuildChannelsVersion === "function" ? channelStore.getGuildChannelsVersion(guild) : undefined;
            const last = hiddenScans.get(guild);
            if (last && last.full === full && last.basic === basic && last.version === version && last.owner === owner && last.source) {
                source = last.source;
                return;
            }
            // Only copy when there really are two tables to merge; the live table needs no copy.
            source = basic && basic !== full ? Object.assign({},basic,full) : full;
            if (hiddenScans.size >= 64 && !last) hiddenScans.delete(hiddenScans.keys().next().value);
            hiddenScans.set(guild, {full, basic, version, owner, source});
            if (basic && basic !== full) for (const k in basic) if (Object.prototype.hasOwnProperty.call(basic, k)) rememberChannelName(basic[k], owner, undefined, guild);
            for (const k in full) if (Object.prototype.hasOwnProperty.call(full, k)) rememberChannelName(full[k], owner, undefined, guild);
        }
        function read() {
            full = channelStore.getMutableGuildChannelsForGuild(guild);
            if (!full) return;
            basic = typeof channelStore.getMutableBasicGuildChannelsForGuild === "function" && channelStore.getMutableBasicGuildChannelsForGuild(guild);
            // Native lazy caching keeps basic metadata for channels with no full record.
            // Merge by ID, with full records retaining their richer native prototype.
            remember();
        }
        const readable = guild && channelStore && typeof channelStore.getMutableGuildChannelsForGuild === "function";
        try { if (readable) read(); } catch (_) { source = undefined; }
        if (!enabled("hiddenChannels") || !result || !readable || !permissions) return result;
        // The read above threw part-way: retry once, letting a real error surface as before.
        if (!source) { read(); if (!source) return result; }
        // Every channel-list render asks again with nothing changed. The answer only depends on Discord's result,
        // the server's channel tables and their version, the permission version (hiddenMetadata's cache), the
        // remembered names and the language of the placeholders, so when all of them match, the last view is
        // still right: no permission pass, name lookups or signature string. Hermes HBC98, 300-channel server:
        // see the commit message for the numbers.
        let permVersion;
        if (permissionsVersion) try { permVersion = permissionsVersion(); } catch (_) { permVersion = undefined; }
        const cached = hiddenViews.get(guild);
        if (cached && permVersion !== undefined && version !== undefined && cached.orig === result && cached.source === full &&
            cached.basic === basic && cached.version === version && cached.permVersion === permVersion &&
            cached.namesVersion === hiddenNamesVersion && cached.lang === i18n.version) return cached.value;
        const extra = [];
        for (const k in source) {
            if (Object.prototype.hasOwnProperty.call(source, k) && hiddenMetadata(source[k])) extra.push(source[k]);
        }
        // Recheck permissions and metadata on each directory lookup; retain stable
        // array identity for unchanged inputs and bound the cache to 16 guilds.
        const names = new Map();
        let signature = "";
        const references = extra.slice();
        for (let i = 0; i < extra.length; i++) {
            const c = extra[i], name = hiddenName(c);
            names.set(c, name);
            if (i) signature += "|";
            signature += c.id + ":" + c.position + ":" + c.type + ":" + c.parent_id + ":" + name;
            const parent = source[c.parent_id];
            if (parent) references.push(parent);
        }
        if (cached && cached.orig === result && cached.source === full && cached.basic === basic && cached.signature === signature &&
            references.length === cached.references.length) {
            let sameRefs = true;
            for (let i = 0; i < references.length; i++) if (references[i] !== cached.references[i]) { sameRefs = false; break; }
            if (sameRefs) return cached.value;
        }
        let next = result;
        function append(key, channels) {
            if (!Array.isArray(next[key])) return;
            const original = next[key];
            let existing = original, renamed = false;
            for (let i = 0; i < original.length; i++) {
                const entry = original[i];
                if (!entry.channel) continue;
                const channel = displayChannel(entry.channel);
                if (channel !== entry.channel) {
                    if (!renamed) { existing = original.slice(); renamed = true; }
                    existing[i] = cloneRecord(entry, {channel});
                }
            }
            if (!channels.length && !renamed) return;
            const ids = new Set();
            for (let i = 0; i < existing.length; i++) {
                const ch = existing[i] && existing[i].channel;
                if (ch) ids.add(ch.id);
            }
            const added = [];
            for (let i = 0; i < channels.length; i++) {
                const channel = channels[i];
                if (ids.has(channel.id)) continue;
                ids.add(channel.id);
                const name = names.get(channel);
                // Hidden names were resolved for the signature above; reuse them instead of asking again.
                const shown = name === undefined ? displayChannel(channel) : renamedChannel(channel, name);
                added.push({channel:shown,comparator:channel.position || 0});
            }
            if (!added.length && !renamed) return;
            if (next === result) next = Object.assign({}, result);
            next[key] = existing.concat(added).sort((a,b) => a.comparator - b.comparator);
        }
        const byType = new Map(), selectable = [], vocal = [], parents = [];
        for (let i = 0; i < extra.length; i++) {
            const c = extra[i], t = c.type;
            let bucket = byType.get(t);
            if (!bucket) byType.set(t, bucket = []);
            bucket.push(c);
            if (t !== 2 && t !== 4 && t !== 13) selectable.push(c);
            if (t === 2 || t === 13) vocal.push(c);
            const p = source[c.parent_id];
            if (p && p.type === 4) parents.push(p);
        }
        const empty = [];
        for (let i = 0; i < HIDDEN_BUCKET_TYPES.length; i++) {
            const type = HIDDEN_BUCKET_TYPES[i];
            append(type, byType.get(type) || empty);
        }
        append("SELECTABLE", selectable);
        append("VOCAL", vocal);
        append(4, parents);
        if (hiddenViews.size >= 16 && !hiddenViews.has(guild)) hiddenViews.delete(hiddenViews.keys().next().value);
        hiddenViews.set(guild, {orig:result,source:full,basic,signature,references,value:next,version,permVersion,namesVersion:hiddenNamesVersion,lang:i18n.version});
        return next;
    }
    const hiddenConfirmed = new Set();
    // Message fetches are never a tap. A channel row preloads its messages on press-in (ChannelActionCreators.preload
    // 7290 -> CHANNEL_PRELOAD -> MessageManager 9312 -> fetchMessages isPreload), which fires as soon as a finger
    // touches the row, even when it then scrolls. Discord also fetches the restored channel on its own at startup.
    // Asking here showed the locked-channel details while scrolling or opening the app (#62). Taps go through
    // navigation (hiddenNavigation), which asks; this guard only keeps locked channels from loading, silently.
    function hiddenFetch(orig, self, args) {
        const channelId = typeof args[0] === "string" ? args[0] : args[0] && args[0].channelId;
        if (!hiddenChannel(channelId) || hiddenConfirmed.has(channelId)) return orig.apply(self, args);
        return Promise.resolve();
    }
    // Locked channels are listed among the selectable ones, and the facade says they can be viewed, so Discord's
    // "first channel you can see" (GuildChannelStore 4843 getDefaultChannel/getSFWDefaultChannel -> getFirstChannel)
    // picked a locked channel placed above the real ones. A locked channel never wins over a real one.
    function hiddenFirstChannel(orig, self, args) {
        if (!enabled("hiddenChannels") || typeof args[1] !== "function") return orig.apply(self, args);
        const predicate = args[1], next = Array.from(args);
        next[1] = function (entry) { return !(entry && hiddenChannel(entry.channel)) && predicate.apply(this, arguments); };
        return orig.apply(self, next);
    }
    // The channel a server opens on (SelectedChannelStore 2119 getChannelId(guildId), used when you tap a server, by
    // getChannelIdForGuildTransition 6921 and when Discord restores the last server at startup) is the last one
    // picked there; with no server given it is the current channel, which Discord restores when the app opens.
    // Opening a server or the app never lands on a locked channel: a remembered locked channel gives way to the
    // server's first real channel. Only a locked channel you opened yourself with View Anyway is kept.
    // getChannelId() is read on nearly every chat render, so the no-argument and one-argument calls skip the arguments
    // object and apply (Hermes HBC98: 35.2 -> 18.3 us per 100 calls, 1.92x).
    function hiddenSelectedChannel(orig, self, args) { return hiddenSelected(orig.apply(self, args), args[0]); }
    hiddenSelectedChannel.call0 = (orig, self) => hiddenSelected(orig.call(self), undefined);
    hiddenSelectedChannel.call1 = (orig, self, guildId) => hiddenSelected(orig.call(self, guildId), guildId);
    function hiddenSelected(id, requested) {
        if (!enabled("hiddenChannels") || typeof id !== "string" || hiddenConfirmed.has(id) || !hiddenChannel(id)) return id;
        const channel = receivedChannel(id), guild = requested != null ? requested : channel && channel.guild_id;
        let real = null;
        try { real = guildChannels && guild ? guildChannels.getDefaultChannel(guild) : null; } catch (_) { real = null; }
        return real && real.id && !hiddenChannel(real) ? real.id : null;
    }
    // "A, B and C" in Bettercord's language. Japanese and Chinese join with "、" and no spaces (「8 日、7 時間と7 分」),
    // Thai with plain spaces, as it has no commas.
    function joinAnd(parts) {
        if (parts.length < 2) return parts[0] || "";
        const code = uiLanguage(), tight = code === "ja" || code === "zh-CN" || code === "zh-TW";
        const head = parts.slice(0, -1).join(tight ? "、" : code === "th" ? " " : ", "), last = parts[parts.length - 1];
        return tight ? head + tr("and") + last : head + " " + tr("and") + " " + last;
    }
    function preciseAgo(ms) {
        // Precise relative durations:
        // "8 days, 7 hours and 7 minutes ago". Three largest nonzero units.
        if (!Number.isFinite(ms)) return null;
        let diff = Date.now() - ms;
        if (diff < 0) diff = 0;
        const minute = 60000, hour = 60 * minute, day = 24 * hour, month = 30 * day, year = 365 * day;
        const parts = [];
        function take(unit, singular, plural) {
            const value = Math.floor(diff / unit);
            if (value > 0) { parts.push(pl(value, singular, plural)); diff -= value * unit; }
        }
        if (diff < 45 * 1000) {
            const secs = Math.floor(diff / 1000);
            return secs <= 5 ? tr("just now") : pl(secs, "{n} second ago", "{n} seconds ago");
        }
        take(year, "{n} year", "{n} years"); take(month, "{n} month", "{n} months"); take(day, "{n} day", "{n} days");
        take(hour, "{n} hour", "{n} hours"); take(minute, "{n} minute", "{n} minutes");
        const shown = parts.slice(0, 3);
        if (!shown.length) return tr("just now");
        return tr("{time} ago", {time: joinAnd(shown)});
    }
    function snowflakeMs(id) {
        if (typeof id !== "string" || !/^\d{17,20}$/.test(id)) return NaN;
        try { return Number(BigInt(id) >> BigInt(22)) + 1420070400000; }
        catch (_) { return NaN; }
    }
    function hiddenStamp(value, fallback) {
        // {relative, absolute} for a snowflake, Date or ISO timestamp.
        let ms = NaN;
        if (typeof value === "string" && /^\d{17,20}$/.test(value)) ms = snowflakeMs(value);
        else if (value instanceof Date) ms = value.getTime();
        else if (value != null && value !== "") {
            const parsed = new Date(value);
            if (Number.isFinite(parsed.getTime())) ms = parsed.getTime();
        }
        const relative = preciseAgo(ms);
        if (relative === null) return {relative:fallback, absolute:null};
        let absolute = null;
        // The date and time to the minute, in the language Bettercord is shown in: seconds are noise here.
        try { absolute = new Date(ms).toLocaleString(uiLanguage(), {year:"numeric", month:"short", day:"numeric", hour:"numeric", minute:"2-digit"}); } catch (_) { void _; }
        if (!absolute) try { absolute = new Date(ms).toLocaleString(); } catch (_) { void _; }
        return {relative, absolute};
    }
    function hiddenDetails(channel) {
        const pin = channel.lastPinTimestamp || channel.last_pin_timestamp;
        const last = channel.lastMessageId || channel.last_message_id;
        return [
            [tr("Created"), hiddenStamp(channel.id, tr("Unavailable"))],
            [tr("Last message"), last ? hiddenStamp(last, tr("No messages yet")) : {relative:tr("No messages yet"), absolute:null}],
            [tr("Last pin"), pin ? hiddenStamp(pin, tr("No pins yet")) : {relative:tr("No pins yet"), absolute:null}]
        ];
    }
    function HiddenDetails(props) {
        // Rendered inside Discord's own AlertModal (HBC98 module 5305) as extraContent:
        // native Text tokens follow the active theme; no hardcoded colors or backdrop.
        const Text = props.Text;
        return el(RN.View, {style:{gap:14}}, props.rows.map(([label, stamp]) =>
            el(RN.View, {key:label, style:{gap:2}},
                el(Text, {variant:"text-xs/semibold", color:"text-muted"}, label.toUpperCase()),
                el(Text, {variant:"text-md/medium", color:"text-default", selectable:true}, stamp.relative),
                stamp.absolute ? el(Text, {variant:"text-sm/medium", color:"text-muted", selectable:true}, stamp.absolute) : null)));
    }
    // One prompt per channel at a time: a navigation guard and a fetch guard can
    // fire for the same tap, which used to stack duplicate dialogs. Native
    // backdrop dismissal calls onCancel (HBC98 closure #80886), so every close
    // path releases the guard; 30 s is only a safety net.
    const hiddenPrompts = new Map();
    function showHidden(channel, onViewAnyway) {
        if (!channel || !RN) return;
        const now = Date.now(), open = hiddenPrompts.get(channel.id);
        if (open && now - open.at < 30000) return;
        const prompt = {at:now};
        hiddenPrompts.set(channel.id, prompt);
        const settle = () => { if (hiddenPrompts.get(channel.id) === prompt) hiddenPrompts.delete(channel.id); };
        const confirm = () => { settle(); if (typeof onViewAnyway === "function") onViewAnyway(); };
        const rows = hiddenDetails(channel);
        const title = tr(channel.type === 2 || channel.type === 13 ? "Locked voice channel" : "Locked channel");
        const body = tr("You can't open this channel, but Discord already sent these details.");
        // Discord's native alert (the "Delete Message" dialog): blurred backdrop,
        // themed card, Discord buttons. String title/body/confirmText + children
        // selects the modern AlertModal path in AlertActionCreators.show (module 5400).
        // Demand-loaded at tap time: no extra Metro factories are wrapped at startup.
        const alerts = inspectedExport(5670, "default");
        const Text = inspectedExport(5762, "Text");
        if (React && alerts && typeof alerts.show === "function" && Text) {
            try {
                alerts.show({title, body, children:el(HiddenDetails, {rows, Text}),
                    confirmText:tr("View Anyway"), cancelText:tr("Cancel"), onConfirm:confirm, onCancel:settle});
                return;
            } catch (_) { /* fall through to the platform alert */ }
        }
        if (!RN.Alert) {settle();return;}
        const message = rows.map(([label, stamp]) => label + ": " + stamp.relative + (stamp.absolute ? " (" + stamp.absolute + ")" : "")).join("\n");
        try {
            RN.Alert.alert(title, message, [
                {text:tr("Cancel"), style:"cancel", onPress:settle},
                {text:tr("View Anyway"), onPress:confirm}
            ], {cancelable:true, onDismiss:settle});
        } catch (_) { settle(); }
    }
    function hiddenNavigation(orig, self, args) {
        const route = args[0];
        const match = typeof route === "string" && /^\/channels\/(?:@me|[^/]+)\/([^/?#]+)(?:[/?#]|$)/.exec(route);
        if (!match || !hiddenChannel(match[1]) || hiddenConfirmed.has(match[1])) return orig.apply(self, args);
        const id = match[1];
        // With the details menu turned off, tapping a locked channel simply does nothing.
        if (enabled("hiddenChannelsMenu")) showHidden(receivedChannel(id), () => { hiddenConfirmed.add(id); return orig.apply(self, args); });
        return; // Wait for user choice; View Anyway then navigates.
    }
    // Voice and stage rows don't navigate: a tap opens the voice panel straight away (VoiceChannel 16677 and
    // StageVoiceChannel 16680 call PrivateChannelCallUtils 7748 openGuildVoiceModal, also exported as
    // navigateToVoiceChannel, with the channel record). That skipped the navigation guard, so a locked voice
    // channel opened an empty voice panel instead of its details. Same choice as a text channel: ask, or nothing.
    function hiddenVoicePanel(orig, self, args) {
        const channel = args[0], id = channel && typeof channel === "object" ? channel.id : channel;
        if (typeof id !== "string" || !hiddenChannel(id) || hiddenConfirmed.has(id)) return orig.apply(self, args);
        if (enabled("hiddenChannelsMenu")) showHidden(receivedChannel(id), () => { hiddenConfirmed.add(id); return orig.apply(self, args); });
    }
    function hiddenGuildNavigation(orig, self, args) {
        // Opening a server by itself (with a locked channel Discord remembered) goes to the server's first real
        // channel without asking: the locked channel may have been the last one tapped, but you opened the server.
        if (!hiddenChannel(args[1]) || hiddenConfirmed.has(args[1])) return orig.apply(self, args);
        const next = Array.from(args);
        let real = null;
        try { real = guildChannels && args[0] ? guildChannels.getDefaultChannel(args[0]) : null; } catch (_) { real = null; }
        next[1] = real && real.id && !hiddenChannel(real) ? real.id : undefined;
        return orig.apply(self, next);
    }
    let guildChannels = null;
    let pastelHash, guildMembers, presenceStore, sessionsStore, displayNameType, nativeRowGroup, nativeSwitchRow, oauthModal;
    // The original PlatformIndicators plugin's themable PNG glyphs, tinted by status.
    const platformPngs = {"desktop": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAMAAABiM0N1AAAAVFBMVEUAAACvv7+3u7+5u7+2ub+4u726vL65u765vL65vMG5u723ub23v7+3t7+6vL+4ur+6u765u764vL+4ur23t7+7vb+3ur25ur64ur+7u766ur6vr7/+1nXbAAAAHHRSTlMAEEB/UHDv/99fgIAgQJ+f7++fnyB/YN9vTz8QSaZf3QAAAI1JREFUeAHt1tUBwkAURNEXHZzg1n+d2Fc8u4OTOQXcyKqJ3ARh5C22qiQFYTC0khFIYyuYgDYthGagzQuhDLRFIYS7yBPuakLmSaF2CimkkEIKKfT8I5un0MdCT7v6LUFbFUIhaGsr2IAUWcl2B0K2t6pDVKttGR5P3BJvpxCnfdTMHVo9NaRQ1MpKRC5jHSw3VFQzIwAAAABJRU5ErkJggg==", "web": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAQAAAD/5HvMAAADgklEQVR42u3a32vVdRzH8VdOv2NzGzM7bkp0E9F9RQSbOmK6groQpeugOzXJfnCW3YwgC4IyHCldrBmFELtQRxfK2MHp1sjVZRfBMSJFYu6cMUnOOZPz9Gb45uyc79fv5/tDvDiPv+DJh/fn8+HL56umpqbHFZsZ4hjjzJOnQJkyBfLMM87H7GWzHh16OcoVKgQpM8N79Cht7GaSVcJa5QK7lBZe5SpRzDCgpLGdH6gS3SRPKzm8xTJxFTmgJNDKtyRllFbFQxfTRLVCvSk6FR3b+J3onuRTlllvgUzk1YmVsyJJdPMN1bqkzmizM00cc1rDIP9SawpPrjhFPAf1AN1cotZJ940ezwKb1q33BLX2Kzx2sBwzZ7vWoYXvAVOkV2FxlqjuMMtBNqkBNpIDzI/h7ywnTsfIP5gquxUGV3EiB7zMPcxlPRwDOJITTgNmpx6GyZSDnqKAOa9g9LKKIzniA0yFbQrC+5B6UDf/Y44oCFdwdUPOGMfkgr8kyrg6Lmf0YUq0yw9DuLnBcTw5YwNFzB754RhmkYaUCH7BDMsPZzDDZFMM+gQzJj/8inlTYiS1oNcws/LD35jnJUtKPOgFzHX5YQmzdmCRTSXoGcyi/FDGtEqWlHhQG6YULsjTA4zg5iZf4CkAXrig25gtUowk+FwB2IpZDDfUz8pEWiUF4DnM9XDbfkiKl6QAvB5u248H38KMJBZ0FDMW7uo4qwbIJhQ0gcnKD3sxN3lCirNKgZfrf5hB+aGdEuYVNUQ2dtAuTIk2+WMG87V8MBIzaBQzrdDDVqBDPuIE0cUy5rCC0MMq5lAqQR9hKmRcPoNu0ZF0EN0sYs7JBAyc+UwNsUJYd7nGO2zUGr4CTL9MqMGu8KIaYB43C2yVJPq4h8kpDAaoYv6kS3U4jKvfaGELeUyVfoXDT4C5wAatg8cfuHqbS4A54/K8UgTMd/WnNjuckyqAKdCj8DhArdO0NFilQ8xxhyiq7JMbRqk1GXAEuDshV3hMUesvXkoo6CKe3NHJArUqfEln7KBrdCgaMnVJcIsPa6OcczKKjk6mqFfkFH20RAi6SIfiweMkjS0xwTBvEFaVE3hKAvspEleBfUoOvTGfOH+mJ40X6ctEkaNfaWEn56kQVoVz9CltZDhCjhJBSuR4l4weHdrZwzBjzJFniTJlbpNnljGyDNLW/BmlqelxdR++AoGbDB4jjAAAAABJRU5ErkJggg==", "mobile": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAGAAAABgCAMAAADVRocKAAAAXVBMVEUAAAAwMDgwMDUwMDUuMDYwMDYvMTcvMTYvMTYwMDYwMDUvMTYwMjUvMTUvMjYvMTUuMDUuMDQvMDUtMTUwMDgvMDUwMDAtMDYuMDYwMDAtMDUvMDYuMDUtMDcpMTo5aAq8AAAAH3RSTlMAIGBvf1C//89fMN9g75+/j3+fP0C/IFBfMGDPb08fcZ9WCgAAAMNJREFUeAHt2YWNxQAMg2EX/fiVud1/zBuhSaRjfwv8UsQx5J9L0iw/VySIyUoaXa7wu93pcE/g9KDTFS4F+amF5Em3ZwK7FwPeMEsYcoNVxZAaViX5uTd6MuQJKwY5A01u9goFWph1fyKggAIKKKCAAgoooIACCiiggAIKKKCAAgoooIACn/l9d/t3gU/fcEqG9LDKGVLB6saQAZ97owZ2w5NuzwEOKd1G4FMLE5wG36Y/w29ZadRviBn2/Nw2HfjTPgD3/UVA1TCAGgAAAABJRU5ErkJggg==", "embedded": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAMAAABiM0N1AAAAk1BMVEUAAAC3u7+4ur+5vL+5u765u7+6vL+2ub+3v7+6u7+5vL66v7+6vL65u761ur+4u765vL+3t7+6u765u7+9vb23t7+7vb+6u766ur+5ur6/v7+vv7+9vcW1tb+5u727u763ur25vL+6vL+3ub24ur+5u7+4vL+5ur66ur64ur25vL+6u764ur24u722uby5u76vr7/eehxsAAAAMXRSTlMAQJ/f/8+fUCC/3zDv7zC/UEDvfx8gf88w3xAQHzCAT2Bfb4Bvj5/PP6+vv59wUM8QEONx+AAAAWZJREFUeAHt1dWa6zAMBOA5PSqzs2Vmhvd/uWWcVFHqr5f+r+3JRqtJ8UhBEAT/Mv8lpWwuD02hKHcpFXBTuSJ3qtZwQ0HPUVULiCuJhzpiGuKlCZaTL3gnxEVPaLWdkAxYJznIdfGmy0k9MEkOivChLQSkbwS18KElZEBBLSMIX4QMuRxaEJ0vCBndCkJMbEZjIRO6MTWCqjWlRjO6MTeCpLoooDWuCFvSjcgK0pYzohsrM0hZzhXdWJtBynJyR4rGv19dzrp3EC3nhoJKZpCynNxalzqIlrPKU7WDlOXUym8H0XIOufy+htxZX9tHBU24/L5mXH5fSy6/r4jL/8sOidYJv2x7fu0k84SgIn/Qmb50dT2oB6YXk+tf4hElWuuPdeaIlCFx/fkLeM+Q1Ferw3RQZ9SmP8jQlR9H/NZ3tKmG08+sW/SMnrxzZ6Qy/TrfBWkdL+Lq0RUptaYHJyU+HwRB4O0FjTMnvIkvoBQAAAAASUVORK5CYII=", "vr": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAMAAABiM0N1AAAANlBMVEVMaXHv7/Hv7/Hv7/Hv7/Hv7/Hv7/Hv7/Hv7/Hs7PTu7vHv7/Hv7/Hv7/Hv7/Hv7/Hv7/Hv7/EEUZf/AAAAEXRSTlMAzGV4UNr78OcJFDufKb6ri3Gd0SEAAAHQSURBVFjD7VbHdsQgDDRNiOby/z+bjY0N2LRk95C8xxwNHo0KkqZpYGBg4PMwbBa4ZYFiZqaPRVGxNSCoavPwJs0ujLbk2K0TtipKz1s3Zl3RE/PILGKmsqbLL8JcwZ5y9LJmi3E+k8Ib1UH8xcI95Utnaeb2TAnmbzLP01NsnilfBEcBCW9FVXWpwzvxrGYiE785ASC1p2DO3M5xlWty5ZREyrEmKlQK0Tedweu1npUdNPxDVBrlHe5bIHQQue1m/YVIEKjIGKmGG7ZbPKYpqnsMnsGqqxUQNSzpP8WdJoSaNUop7nwFInZF600ijT0F3kE06dXS6RNEXfh7ROI/EMG7RPAM2++I8D48wqefZe0cJy74Bo+HaixBJPbRLXX0k5ueDenWgtzVYojLz670edNL55y2wSgPQPOtFhPbirPlKYlDPOyBPwUtjD8auzr6GwYXDKRrA4RAucMFmR0PvuXjeZ3K+wIiT++MD8Wa32n8KSxc67ArSOYcOzln6rTmi5eKhWbMIbMGyV2gkZkjKE4ZVr6cM1Lp6qxslN6ZoDodeLoVi6igTbqlYmOJ0muIBrIku4oFK7Ix9I7atAQ2SWym1F5HEjB3NDAwMPAuvgCPRUw2yKsaYwAAAABJRU5ErkJggg=="};
    function PlatformPng(props) {
        const uri = platformPngs[props.platform];
        if (!uri) return el(RN.View,{style:{width:16,height:16,borderRadius:8,backgroundColor:props.color}});
        return el(RN.Image,{source:{uri,width:16,height:16},resizeMode:"contain",style:{width:16,height:16,resizeMode:"contain",tintColor:props.color}});
    }
    let reviewToken = "", reviewAccount = null, reviewAuthAttempt = 0, reviewAuthState = "idle", reviewAuthError = "";
    const reviewCache = new Map(), platformWrappers = new WeakMap();
    const REVIEW_API = "https://manti.vendicated.dev/api/reviewdb";
    // One cache per tone (saturation, lightness), keyed by the seed: building "0.75:0.6:<id>" on every lookup cost
    // 5.9x more than the lookup itself on Hermes (number-to-string).
    const pastelCache = new Map();
    let pastelCacheColor, pastelCacheHash;
    function pastelColor(seed, saturation, lightness) {
        if (!pastelHash || !RN || typeof RN.processColor !== "function") return null;
        // Rows re-render constantly; the color only depends on these inputs and the active helpers.
        if (pastelCacheColor !== RN.processColor || pastelCacheHash !== pastelHash) {
            pastelCache.clear(); pastelCacheColor = RN.processColor; pastelCacheHash = pastelHash;
        }
        const tone = saturation === 0.75 && lightness === 0.6 ? "name" : saturation === 0.85 && lightness === 0.75 ? "mention" :
            saturation + ":" + lightness;
        let table = pastelCache.get(tone);
        if (!table) pastelCache.set(tone, table = new Map());
        const known = table.get(seed);
        if (known) return known;
        const color = computePastel(seed, saturation, lightness);
        if (table.size >= 1024) table.delete(table.keys().next().value);
        table.set(seed, color);
        return color;
    }
    function computePastel(seed, saturation, lightness) {
        const hue = ((pastelHash(String(seed)) >>> 0) % 360) / 360;
        const a = saturation * Math.min(lightness, 1 - lightness), h12 = hue * 12;
        function component(offset) {
            const k = (offset + h12) % 12;
            return Math.round(255 * (lightness - a * Math.max(-1, Math.min(k - 3, 9 - k, 1))));
        }
        const rgb = (component(0) << 16) | (component(8) << 8) | component(4);
        const hex = "#" + (0x1000000 | rgb).toString(16).slice(1);
        return {hex, value:RN.processColor(hex)};
    }
    // Every chat row runs this: the content array is only copied once a node actually changes.
    function pastelMentions(content, guildId) {
        if (!Array.isArray(content) || !content.length) return content;
        let next = null;
        for (let i = 0; i < content.length; i++) {
            const node = content[i];
            if (!node || typeof node !== "object") continue;
            let result = node;
            if (node.type === "mention" && node.userId && (!node.colorString || settings.pastelAll) &&
                (!guildId || guildMembers && guildMembers.getMember(guildId,node.userId))) {
                const color = pastelColor(node.userId,0.85,0.75);
                if (color) result = cloneRecord(node, {roleColor:color.value,color:color.value,colorString:color.hex});
            }
            const sub = node.content;
            if (typeof sub === "object" && Array.isArray(sub) && sub.length) {
                const children = pastelMentions(sub,guildId);
                if (children !== sub) result = cloneRecord(result, {content:children});
            }
            if (result !== node) { if (!next) next = content.slice(); next[i] = result; }
        }
        return next || content;
    }
    // Discord sends a bot's application-command reply (and its follow-ups) through the interaction webhook, so those
    // rows carry a webhookId even though the author is a server member with a role color (#144). Only a webhook
    // that isn't a member of the server is a real one; its color comes from its name.
    function pastelWebhook(message, source) {
        if (!source || !source.webhookId) return false;
        return !(message.guildId && guildMembers && guildMembers.getMember(message.guildId,message.authorId));
    }
    function pastelMessage(message, source) {
        if (!message || !message.authorId) return message;
        const webhook = pastelWebhook(message,source);
        if (message.guildId && (!guildMembers || !guildMembers.getMember(message.guildId,message.authorId)) && !webhook) return message;
        let seed;
        if (webhook) seed = message.username || source.webhookId;
        else if (!(source && source.colorString != null ? source.colorString : message.roleColor) || settings.pastelAll) seed = message.authorId;
        const color = seed && pastelColor(seed,0.75,0.6);
        const content = pastelMentions(message.content,message.guildId);
        // If neither the author's name color nor any mention changed and shouldShowRoleOnName is already true,
        // return the original message without cloning it on every scroll frame.
        if (!color && content === message.content && message.shouldShowRoleOnName === true) return message;
        // One copy of the row's message, with every change set directly on it instead of building an intermediate object.
        const copy = cloneRecord(message);
        copy.shouldShowRoleOnName = true;
        if (color) {
            copy.roleColor = color.value;
            copy.usernameColor = color.value;
            copy.colorString = color.value;
            // Native MessageView applies Message.textColor via TextView.setTextColor (352.17 bridge field).
            // Never wrap content in a link node: that made the text blue, tappable and show "usernameOnClick".
            if (settings.pastelContent) {
                const text = pastelColor(seed,0.85,0.75);
                if (text) copy.textColor = text.value;
            }
        }
        if (content !== message.content) copy.content = content;
        return copy;
    }
    // The replied-to message above a reply. Discord's reply preview never read textColor, so "Color message text"
    // didn't reach replies (#45); the Pastelize patch now has it paint the reply text with it. Discord gives every
    // message a textColor, so the reply's own is dropped unless Pastelize colored it: otherwise the preview keeps
    // Discord's usual reply color, exactly as before, also while Pastelize is switched off.
    function pastelReply(reply) {
        const shown = enabled("pastelize") ? (patchHit("pastelize"), pastelMessage(reply,null)) : reply;
        if (enabled("pastelContent") && shown !== reply && shown.textColor != null && shown.textColor !== reply.textColor) return shown;
        if (shown.textColor == null) return shown;
        const plain = Object.assign({},shown);
        delete plain.textColor;
        return plain;
    }
    // Read All: a ReadAllNotificationsButton port for the mobile server bar (GuildsBar 16745,
    // useGuildsBarProps 17439). The button lives in the SEPARATOR row, below the DM button and
    // unread DMs and above the line, so the native FastList's sections, anchors and recycler
    // keys stay stock. Only that row's height grows, through the list's own itemSize.
    // Tall enough for a two-line label: "Oznacz jako przeczytane" or "Прочитане на всичко" can't fit on one line.
    const READ_ALL_HEIGHT = 40;
    const readAllViews = new WeakMap(), readAllData = new WeakMap();
    const readAllCache = {api:null};
    // ReadStateActionCreators (7077) exports ack/bulkAck by name, with no default object.
    function readActionsExport() {
        if (typeof global.__r !== "function") return null;
        try { const m=safeRequire(7612); return m && typeof m.bulkAck==="function" ? m : m && m.default; } catch (_) { return null; }
    }
    function readAllExports() {
        const c=readAllCache.api;
        if (c && c.sorted && c.guildStore && c.lurking && c.guildReads && c.markGuilds && c.privateReads && c.privateSort && c.requestUtils && c.reads && c.readActions && c.renderSections) return c;
        const x=(id,key) => inspectedExport(id,key);
        const api={sorted:x(6097,"default"), guildStore:x(5115,"default"), lurking:x(5177,"default"),
            guildReads:x(9092,"default"), markGuilds:x(15443,"default"), sections:x(1071,"AnalyticsSections"),
            privateReads:x(15746,"default"), privateSort:x(5429,"default"), requestUtils:x(16005,"filterOutMessageRequestsAndSpamById"),
            reads:x(5432,"default"), readActions:readActionsExport(), readTypes:x(6101,"ReadStateTypes"),
            renderSections:x(18666,"FastListRenderSections")};
        if (api.sorted && api.guildStore && api.lurking && api.guildReads && api.markGuilds && api.privateReads && api.privateSort && api.requestUtils && api.reads && api.readActions && api.renderSections) readAllCache.api=api;
        return api;
    }
    function unreadGuildIds(api) {
        if (!api.guildReads) return [];
        const candidates=[], seen=new Set();
        const add=list => {
            if (!list) return;
            for (const id of list) if (typeof id==="string" && !seen.has(id)) { seen.add(id); candidates.push(id); }
        };
        if (api.sorted && typeof api.sorted.getFlattenedGuildIds==="function") try { add(api.sorted.getFlattenedGuildIds()); } catch (_) { void _; }
        if (api.lurking && typeof api.lurking.lurkingGuildIds==="function") try { add(api.lurking.lurkingGuildIds()); } catch (_) { void _; }
        if (api.guildStore && typeof api.guildStore.getGuildIds==="function") try { add(api.guildStore.getGuildIds()); } catch (_) { void _; }
        if (!candidates.length && typeof api.guildReads.getMutableUnreadGuilds==="function") try { add(api.guildReads.getMutableUnreadGuilds()); } catch (_) { void _; }
        const eventType=api.readTypes && api.readTypes.GUILD_EVENT != null ? api.readTypes.GUILD_EVENT : 1;
        const checkEvent=api.reads && typeof api.reads.hasUnread==="function";
        // GuildReadStateStore (6362) recountGuild never puts a muted server in its unread set, so hasUnread(id) is
        // false for it even while its channels are unread. Discord's own Mark as read (GuildActionSheetActions 14925,
        // GuildUnreadAction) asks getGuildHasUnreadIgnoreMuted instead; Read all skipped muted servers, which stayed
        // unread inside. It walks the server's channels, so it only runs for servers the cheap checks call read.
        const ignoreMuted=typeof api.guildReads.getGuildHasUnreadIgnoreMuted==="function";
        const mutedUnread=id => { try { return !!api.guildReads.getGuildHasUnreadIgnoreMuted(id); } catch (_) { return false; } };
        return candidates.filter(id => api.guildReads.hasUnread(id) || api.guildReads.getMentionCount(id) > 0 ||
            (checkEvent && api.reads.hasUnread(id, eventType)) || (ignoreMuted && mutedUnread(id)));
    }
    function unreadDmIds(api) {
        const candidates=[], seen=new Set();
        const add=list => {
            if (!list) return;
            for (const id of list) if (typeof id==="string" && !seen.has(id)) { seen.add(id); candidates.push(id); }
        };
        if (api.privateReads && typeof api.privateReads.getUnreadPrivateChannelIds==="function") try { add(api.privateReads.getUnreadPrivateChannelIds()); } catch (_) { void _; }
        // PrivateChannelReadStateStore (14830) truncates getUnreadPrivateChannelIds() to 20 items (`r7.length = 20`);
        // PrivateChannelSortStore (7199) holds the full list of non-request DMs when >20 DMs have unreads or mentions.
        if (api.privateSort && typeof api.privateSort.getPrivateChannelIds==="function") try { add(api.privateSort.getPrivateChannelIds()); } catch (_) { void _; }
        const checkUnread=api.reads && (typeof api.reads.hasUnreadOrMentions==="function" || typeof api.reads.getMentionCount==="function");
        const unread=checkUnread ? candidates.filter(id => typeof api.reads.hasUnreadOrMentions==="function"
            ? api.reads.hasUnreadOrMentions(id) : api.reads.getMentionCount(id) > 0) : candidates;
        if (typeof api.requestUtils==="function") try { return api.requestUtils(unread); } catch (_) { void _; }
        return unread;
    }
    // Same native paths as Discord: the server menu's markGuildsAsRead (14975) with the
    // GUILD_LIST source, and a single BULK_ACK for DMs at each channel's last message.
    function readAll(mode) {
        if (!enabled("readAll") || !READ_ALL_MODES.includes(mode)) return;
        patchHit("readAll");
        const api=readAllExports(), ui=reviewUI();
        let guilds=0, dms=0, problem=null;
        // Unread servers or DMs with no way to clear them used to say "Nothing unread".
        const unavailable=() => { throw new Error(tr("Discord's read states haven't loaded yet. Try again in a moment.")); };
        // Servers and DMs are cleared on their own: a failure on one side used to leave the other unread too.
        if (mode!=="dms") try {
            if (!api.guildReads || !(api.sorted || api.guildStore)) unavailable();
            const ids=unreadGuildIds(api);
            if (ids.length && typeof api.markGuilds!=="function") unavailable();
            if (ids.length) { api.markGuilds(ids, api.sections && api.sections.GUILD_LIST); guilds=ids.length; }
        } catch (error) { problem=error; }
        if (mode!=="guilds") try {
            if (!api.privateReads && !api.privateSort) unavailable();
            const ids=unreadDmIds(api);
            if (ids.length && !(api.readActions && typeof api.readActions.bulkAck==="function" && api.reads)) unavailable();
            if (ids.length) {
                const type=api.readTypes && api.readTypes.CHANNEL != null ? api.readTypes.CHANNEL : 0;
                // A DM without a known last message can't be acknowledged; sending it anyway
                // made the whole request fail. One BULK_ACK, like markGuildsAsRead: ReadStateStore's own
                // queue already sends /read-states/ack-bulk 100 at a time, and every extra dispatch made
                // the read-state stores recount and the server bar redraw again.
                const acks=[];
                for (let i=0;i<ids.length;i++) {
                    const channelId=ids[i], messageId=api.reads.lastMessageId(channelId);
                    if (messageId) acks.push({channelId, readStateType:type, messageId});
                }
                if (acks.length) api.readActions.bulkAck(acks);
                dms=acks.length;
            }
        } catch (error) { if (!problem) problem=error; }
        if (settings.debugLog) dlog(problem ? "W" : "I", "readAll", "mode " + mode + ": " + guilds + " servers, " + dms + " DMs" + (problem ? ", problem: " + dlogText(problem) : "") +
            ", missing stores: " + (Object.keys(api).filter(key => !api[key]).join(",") || "none"));
        const parts=[];
        if (guilds) parts.push(pl(guilds,"{n} server","{n} servers"));
        if (dms) parts.push(pl(dms,"{n} DM","{n} DMs"));
        if (guilds || dms) readAllDone();
        if (problem) {
            // What was already cleared stays cleared; say so instead of only the error.
            const done=parts.length ? " ("+tr("Marked {what} as read",{what:joinAnd(parts)})+")" : "";
            reviewToast(ui,tr("Couldn't mark as read: {problem}",{problem:String(problem && problem.message || problem)})+done,bcIcon(6980,"CircleXIcon")); return;
        }
        reviewToast(ui, parts.length ? tr("Marked {what} as read",{what:joinAnd(parts)}) : "Nothing unread",bcIcon(17821,"DoubleCheckmarkIcon"));
    }
    // Holding the button: an action sheet with the three one-time choices, each with the icon its choice has in
    // Read all's settings, and the one a plain tap does marked as such. Discord's SimpleActionSheet (6893) can't
    // show that: it reads an option's `icon` as an image source and has no subtitle, so both were dropped. Its own
    // parts (ActionSheet, TableRow with subLabel) draw the same sheet with them.
    const READ_ALL_SHEET = "BettercordReadAll";
    // Labels go through tr() here, not where they're drawn, so scripts/i18n_strings.cjs sees them as used.
    function readAllChoices() {
        return [["guilds",tr("Mark servers as read"),10799,"ServerIcon"],["dms",tr("Mark DMs as read"),7451,"EnvelopeIcon"],
            ["both",tr("Mark servers and DMs as read"),17821,"DoubleCheckmarkIcon"]];
    }
    function readAllPick(ui, mode) { hideReviewSheet(ui,READ_ALL_SHEET); readAll(mode); }
    function ReadAllSheet() {
        useLanguage();
        const ui=reviewUI(), Group=ui.TableRowGroup || RN.View;
        return el(ui.ActionSheet,{header:ui.Header ? el(ui.Header,{title:tr("Read all"),
                trailing:ui.Close ? el(ui.Close,{onPress:() => hideReviewSheet(ui,READ_ALL_SHEET)}) : undefined}) : undefined},
            el(Group,null,readAllChoices().map(([mode,label,id,name]) => el(ui.TableRow,{key:mode,label,
                subLabel:mode===settings.readAllMode ? tr("What a tap does") : undefined,icon:rowIcon(id,name),onPress:() => readAllPick(ui,mode)}))));
    }
    function readAllChooser() {
        if (!enabled("readAll")) return;
        const ui=reviewUI();
        if (ui.ActionSheet && ui.TableRow && typeof ui.showSheet==="function") try {
            ui.showSheet({key:READ_ALL_SHEET,content:el(ReadAllSheet,null),stackingBehavior:"stack"}); return;
        } catch (_) { void _; }
        const options=readAllChoices().map(([mode,label,id,name]) => ({label,IconComponent:bcIcon(id,name),onPress:() => readAll(mode)}));
        if (typeof ui.simpleSheet==="function") try { ui.simpleSheet({key:READ_ALL_SHEET,header:{title:tr("Read all")},options}); return; } catch (_) { void _; }
        if (RN && RN.Alert) RN.Alert.alert(tr("Read all"),undefined,options.map(option => ({text:option.label,onPress:option.onPress})).concat([{text:tr("Cancel"),style:"cancel"}]));
    }
    const READ_ALL_WRAP_STYLE = {width:"100%"}, READ_ALL_OUTER_STYLE = {height:READ_ALL_HEIGHT,alignItems:"center",justifyContent:"center"};
    // The server bar is 72 dp wide (GUILD_LIST_WIDTH, 17429). One line and no width limit cut long labels off or ran
    // them past the bar's edges in Polish, Swedish, Italian, Bulgarian, Russian, Ukrainian, Lithuanian and Greek: the
    // pill now stays inside the bar, wraps to two lines and only then shrinks the text.
    const READ_ALL_PILL_BASE = {minHeight:26,minWidth:48,maxWidth:68,paddingHorizontal:5,paddingVertical:3,borderRadius:13,alignItems:"center",justifyContent:"center"};
    const READ_ALL_PRESSED_SCALE = {transform:[{scale:0.96}]};
    // Discord's own bold face (Constants 1098), as its Text draws it: a plain RN.Text fell back to Roboto, and to
    // Arial in the UI preview, so the label measured and looked unlike everything around it.
    // No adjustsFontSizeToFit: on Android, ReactTextView.onDraw runs TextLayoutManager.adjustSpannableFontToFit again
    // with the view's whole-pixel height as an EXACTLY limit, while CustomLineHeightSpan rounds lineHeight up. At a
    // display density that isn't a whole number (Poco F3 at 2.75: 13 dp = 35.75 px, the line 36 px, the view 35 px) every
    // size "exceeds" the height, so the label shrank to its 4 dp floor and the pill looked empty (RN #52642, Fabric).
    // The size is picked here from the label's longest word instead, so nothing is resized after layout.
    const READ_ALL_TEXT_BASE = {fontFamily:"ggsans-Bold, NotoSans-Bold",textAlign:"center",includeFontPadding:false};
    const readAllTextSizes = new Map();
    // 58 dp of room (68 dp pill, 5 dp padding each side) fits about nine bold 11 sp letters on a line.
    function readAllTextSize(label) {
        let size = readAllTextSizes.get(label);
        if (size) return size;
        const longest = String(label).split(/\s+/).reduce((most, word) => Math.max(most, Array.from(word).length), 0);
        const fontSize = longest > 10 ? 9 : longest > 9 ? 10 : 11;
        size = {fontSize};
        readAllTextSizes.set(label, size);
        return size;
    }
    const READ_ALL_FALLBACK_STYLES = {pill:{backgroundColor:"#4e505899"},pressed:{backgroundColor:"#4e5058"},text:{color:"#dbdee1"}};
    function readAllPress() { readAll(settings.readAllMode); }
    // For a moment after it clears something, the pill shows a check instead of its label, then goes back.
    // Only the pill listens to READ_ALL_FLASH: notifying "readAll" redrew the whole server bar (readAllBarProps
    // subscribes to it inside useGuildsBarProps) and Read all's settings page twice per tap.
    const READ_ALL_FLASH = "readAllFlash";
    let readAllDoneUntil=0, readAllDoneTimer;
    function readAllDone() {
        readAllDoneUntil=Date.now()+1400; notify(READ_ALL_FLASH);
        if (readAllDoneTimer!==undefined && global.clearTimeout) global.clearTimeout(readAllDoneTimer);
        readAllDoneTimer=later(() => { readAllDoneTimer=undefined; readAllDoneUntil=0; notify(READ_ALL_FLASH); },1450,false);
    }
    function ReadAllButton() {
        useSettings(READ_ALL_FLASH);
        const done=readAllDoneUntil>Date.now();
        // Discord's semantic tokens, so the pill follows light, dark and custom themes.
        const styles=useThemed("readAllPill", c => ({pill:{backgroundColor:c.BACKGROUND_MOD_NORMAL},pressed:{backgroundColor:c.BACKGROUND_MOD_STRONG},
            text:{color:c.TEXT_DEFAULT}}), READ_ALL_FALLBACK_STYLES);
        React.useEffect(() => {
            if (!settings.debugLog || readAllTrace.mounts >= 30) return undefined;
            const n = ++readAllTrace.mounts;
            dlog("I", "readAll", "pill mounted (#" + n + ") with " + (styles === READ_ALL_FALLBACK_STYLES ? "fallback" : "theme") + " colors: pill " +
                readAllColor(styles.pill && styles.pill.backgroundColor) + ", text " + readAllColor(styles.text && styles.text.color));
            return () => { if (settings.debugLog) dlog("I", "readAll", "pill unmounted (#" + n + ")"); };
        }, []);
        const trace = settings.debugLog;
        // collapsable:false: Fabric may flatten a plain View into its parent and bring it back later. In the recycled server bar
        // list that left a reporter's phone with the row's room laid out but no native view to draw it ("Unable to find
        // viewState for tag ... for updateLayout" the moment the pill appeared), so these Views always stay real.
        return el(RN.View,{style:READ_ALL_OUTER_STYLE,collapsable:false,onLayout:trace ? readAllRowLayout : undefined},
            el(RN.Pressable,{accessibilityRole:"button",accessibilityLabel:tr("Read all"),accessibilityHint:tr("Hold to choose"),
                hitSlop:{top:9,bottom:9,left:6,right:6},onPress:readAllPress,onLongPress:readAllChooser,delayLongPress:350,collapsable:false,onLayout:trace ? readAllPillLayout : undefined,
                style:({pressed}) => [READ_ALL_PILL_BASE,styles.pill,
                    pressed ? styles.pressed : null,pressed ? READ_ALL_PRESSED_SCALE : null]},
                done ? popIn("done",el(bcIcon(7636,"CheckmarkSmallIcon"),{size:"xs",color:styles.text && styles.text.color})) :
                    el(RN.Text,{numberOfLines:2,allowFontScaling:false,onLayout:settings.debugLog ? readAllLayoutLog : undefined,style:[READ_ALL_TEXT_BASE,readAllTextSize(tr("Read all")),styles.text]},tr("Read all"))));
    }
    function readAllBarProps(orig, self, args) {
        if (React) useSettings("readAll");
        const result=orig.apply(self,args);
        const data=result && result.listDataProps;
        if (!enabled("readAll") || !React || !RN || !data || typeof data.itemSize!=="function" || typeof data.renderItem!=="function") return result;
        // The wrapped list data is shared per native listDataProps, but the returned props are per result:
        // keying the whole view on listDataProps handed back an older result's listProps.
        const known=readAllViews.get(result);
        if (known) return known;
        let listDataProps=readAllData.get(data);
        if (!listDataProps) {
            const enums=readAllExports().renderSections, separator=enums && typeof enums.SEPARATOR==="number" ? enums.SEPARATOR : 6;
            const itemSize=data.itemSize, renderItem=data.renderItem;
            listDataProps=cloneRecord(data, {
                itemSize:function (section) { const size=itemSize.apply(this,arguments); return section===separator && enabled("readAll") ? size+READ_ALL_HEIGHT : size; },
                renderItem:function (section) {
                    const node=renderItem.apply(this,arguments);
                    if (section!==separator || !enabled("readAll")) return node;
                    if (settings.debugLog && !readAllTrace.rendered) {
                        readAllTrace.rendered=true;
                        let size="?"; try { size=String(itemSize.apply(this,arguments)); } catch (_) { void _; }
                        dlog("I","readAll","separator row drawn: Discord's row " + size + " dp + " + READ_ALL_HEIGHT + " dp for the pill, Discord's part is " + (node ? (node.type && (node.type.displayName || node.type.name)) || typeof node.type : "empty"));
                    }
                    return el(RN.View,{key:"bettercord-read-all",style:READ_ALL_WRAP_STYLE,collapsable:false},el(ReadAllButton,null),node);
                }});
            readAllData.set(data, listDataProps);
            if (settings.debugLog) dlog("I", "readAll", "added to the server bar's separator row (section " + separator + ", " + (enums ? "Discord's" : "fallback") + " section enum)");
        }
        const view=cloneRecord(result, {listDataProps});
        readAllViews.set(result, view);
        return view;
    }
    // Message tap gestures (a port of Geastures+ by kmmiio99o): double-tap replies, or edits your own
    // message; tapping a third time deletes your own message. It takes over Discord's double-tap handler
    // (DoubleTapToReactUtils 8254, which every double-tap reaches), so Discord's own "double-tap to
    // react" setting needs nothing changed. Reply and edit go through the same actions as swiping:
    // replyToMessage (11198) and LongPressMessageActionSheetUtils.handleEdit (9988).
    // The third tap is not a second double-tap. Discord's native tap tracker (NestedScrollOnTouchTracker)
    // starts over once a double-tap fires, so the next touch is reported as a single tap
    // (MessagesHandlers.handleTapMessage, 11114), and only after Android's double-tap timeout (300 ms)
    // passes with no fourth tap. Waiting 260 ms for another double-tap meant the editor always opened
    // first. Edit now waits long enough for that single tap: a quick third tap lands 400-550 ms after
    // the double-tap. A second double-tap (tap four) still counts too.
    const GESTURE_TRIPLE_MS = 650, GESTURE_PAIR_MS = 1500, GESTURE_DELETED_MS = 3000;
    const gesture = {timer:undefined, pending:null, channel:null, chatInputRef:null, pendingAt:0, deleted:null, deletedAt:0, handlers:null, tapping:0,
        replyFn:null, editFn:null, canEditFn:null, canReplyFn:null, typeSets:null};
    function gestureCancel() { if (gesture.timer !== undefined && global.clearTimeout) global.clearTimeout(gesture.timer); gesture.timer = undefined; gesture.pending = null; gesture.channel = null; gesture.chatInputRef = null; }
    function gestureOwn(message) {
        const user = userStore && userStore.getCurrentUser();
        return !!(user && message && message.author && message.author.id === user.id);
    }
    function gestureChatInputRef(channel) {
        try {
            const params = gesture.handlers && gesture.handlers.params;
            if (!params || typeof params !== "object") return null;
            if (channel && params.selectedChannelId && String(params.selectedChannelId) !== String(channel.id)) return null;
            return params.chatInputRef || null;
        } catch (_) { return null; }
    }
    // Tactile feedback through Discord's own haptics (HapticUtils 5156 / HapticFeedbackTypes 5157). Switches already buzz on their
    // own (Discord's FormSwitch does it); this covers the controls that don't: tap gestures (IMPACT_LIGHT), Bettercord's segmented
    // control (IMPACT_MEDIUM, like Discord's own), radio rows and color swatches (SELECTION).
    const haptics = {trigger:null, types:null};
    function haptic(kind) {
        try {
            const trigger = haptics.trigger || (haptics.trigger = inspectedExport(5673, "triggerHapticFeedback"));
            if (typeof trigger !== "function") return;
            const types = haptics.types || (haptics.types = inspectedExport(5674, "default") || inspectedExport(5673, "HapticFeedbackTypes"));
            const type = types && types[kind || "IMPACT_LIGHT"];
            if (type !== undefined) trigger(type);
            else if (!kind || kind === "IMPACT_LIGHT") trigger(0);
        } catch (_) { void _; }
    }
    function gestureHaptic() { haptic("IMPACT_LIGHT"); }
    function gestureCanReply(channel, message) {
        const canReply = gesture.canReplyFn || (gesture.canReplyFn = inspectedExport(8487, "canReplyToMessage"));
        if (typeof canReply !== "function") return true;
        try { return !!canReply(channel, message); } catch (_) { return true; }
    }
    function gestureReply(message, channel, chatInputRef) {
        if (!gestureCanReply(channel, message)) return false;
        const reply = gesture.replyFn || (gesture.replyFn = inspectedExport(12114, "default"));
        if (typeof reply !== "function") return false;
        const ref = chatInputRef !== undefined ? chatInputRef : gestureChatInputRef(channel);
        try { gestureHaptic(); reply({message, channel, chatInputRef:ref, actionSource:"message_swipe", invertible:true}); return true; } catch (_) { return false; }
    }
    function gestureEdit(message, channel, chatInputRef) {
        // Only what Discord itself would let you edit (sent, yours, not a system message); otherwise reply.
        const canEdit = gesture.canEditFn || (gesture.canEditFn = inspectedExport(6626, "default")), user = userStore && userStore.getCurrentUser();
        try { if (typeof canEdit === "function" && !canEdit(message, user && user.id)) return false; } catch (_) { return false; }
        const edit = gesture.editFn || (gesture.editFn = inspectedExport(12099, "handleEdit"));
        if (typeof edit !== "function") return false;
        const ref = chatInputRef !== undefined ? chatInputRef : gestureChatInputRef(channel);
        try { gestureHaptic(); edit(message, channel, ref, "message_swipe", true); return true; } catch (_) { return false; }
    }
    // Only what Discord's own hold menu offers Delete for (LongPressMessageActionSheet, 9978): yours, and not a type Discord
    // keeps (MessageTypesSets.UNDELETABLE: calls, group DM changes, a thread's starter message...). The third tap on one of
    // those used to send a delete the server refused, after waiting and buzzing for it.
    function gestureCanDelete(message) {
        if (!message || message.state && message.state !== "SENT" || !gestureOwn(message)) return false;
        const sets = gesture.typeSets || (gesture.typeSets = inspectedExport(1071, "MessageTypesSets"));
        try { if (sets && sets.UNDELETABLE && typeof sets.UNDELETABLE.has === "function" && sets.UNDELETABLE.has(message.type)) return false; } catch (_) { void _; }
        return true;
    }
    function gestureDelete(message, channel) {
        if (!gestureCanDelete(message)) return false;
        const actions = msgActions || inspectedExport(6063, "default");
        if (!actions || typeof actions.deleteMessage !== "function") return false;
        // Discord's own delete, with QuickDelete and NoDelete still applying to it.
        try { gestureHaptic(); const result = actions.deleteMessage(channel && channel.id || message.channel_id, message.id, false);
            if (result && typeof result.catch === "function") result.catch(() => {}); return true; } catch (_) { return false; }
    }
    function gestureDeletePending(now) {
        const message = gesture.pending, channel = gesture.channel;
        gestureCancel();
        gesture.deleted = message.id; gesture.deletedAt = now;
        gestureDelete(message, channel);
    }
    // A single tap on the message that was just double-tapped is the third tap.
    function gestureTap(event) {
        if (!enabled("gestures") || !settings.gestureTripleDelete || !gesture.pending) return false;
        const data = event && event.nativeEvent, id = data && data.messageId, now = Date.now();
        if (id == null || String(id) !== String(gesture.pending.id) || now - gesture.pendingAt >= GESTURE_PAIR_MS) return false;
        gestureDeletePending(now);
        return true;
    }
    // MessagesHandlers defines handleTapMessage and handleDoubleTapMessage on each instance in its constructor.
    function hookTapHandlers(exports) {
        const Handlers = exports && exports.MessagesHandlers;
        if (typeof Handlers !== "function" || typeof Reflect === "undefined" || typeof Reflect.construct !== "function") return exports;
        function MessagesHandlers() {
            const handlers = Reflect.construct(Handlers, arguments);
            gesture.handlers = handlers;
            const tap = handlers && handlers.handleTapMessage;
            if (typeof tap === "function") handlers.handleTapMessage = function (event) {
                gesture.handlers = handlers;
                try { if (features.bulkDelete && bulkDeleteInterceptTap(event)) return undefined; } catch (_) { void _; }
                try { if (gestureTap(event)) return undefined; } catch (_) { void _; }
                return tap.apply(this, arguments);
            };
            const dbl = handlers && handlers.handleDoubleTapMessage;
            if (typeof dbl === "function") handlers.handleDoubleTapMessage = function (event) {
                gesture.handlers = handlers;
                try { if (features.bulkDelete && bulkDeleteInterceptTap(event)) return undefined; } catch (_) { void _; }
                gesture.tapping++;
                try { return dbl.apply(this, arguments); } finally { gesture.tapping--; }
            };
            const cta = handlers && handlers.handleTapCtaButton;
            if (typeof cta === "function" && features.voiceDownload) handlers.handleTapCtaButton = function (event) {
                try { if (voiceDownloadTap(event)) return undefined; } catch (_) { void _; }
                return cta.apply(this, arguments);
            };
            const link = handlers && handlers.handleTapLink;
            if (typeof link === "function" && features.noDelete) handlers.handleTapLink = function (event) {
                try { if (noDeleteTapLink(event)) return undefined; } catch (_) { void _; }
                return link.apply(this, arguments);
            };
            const hold = handlers && handlers.handleLongPressMessage;
            if (typeof hold === "function") handlers.handleLongPressMessage = function (event) {
                gesture.handlers = handlers;
                try { if (features.bulkDelete && bulkDeleteInterceptTap(event)) return undefined; } catch (_) { void _; }
                return hold.apply(this, arguments);
            };
            return handlers;
        }
        MessagesHandlers.prototype = Handlers.prototype;
        try { Object.setPrototypeOf(MessagesHandlers, Handlers); } catch (_) { void _; }
        return replaceValue(exports, "MessagesHandlers", MessagesHandlers);
    }
    // MessagesHandlers is built again for each chat you open, with that chat's ID in its params.
    function gestureStillInChat(channel) {
        try {
            const params = gesture.handlers && gesture.handlers.params, selected = params && params.selectedChannelId;
            return !selected || !channel || String(selected) === String(channel.id);
        } catch (_) { return true; }
    }
    // Where you can neither reply nor edit (an announcement channel you can't post in, a locked thread, a timeout), the
    // double-tap used to do nothing at all: it now does what Discord's own does there, add your double-tap reaction.
    function gestureOtherAct(message, channel, chatInputRef, fallback) {
        const mode = settings.gestureOther || "reply";
        const ui = reviewUI();
        if (mode === "copy") {
            const txt = typeof message.content === "string" ? message.content : "";
            if (txt) {
                try { (ui.clipboard || RN.Clipboard).setString(txt); } catch (_) { void _; }
                if (settings.gestureHaptic) haptic("IMPACT_LIGHT");
                reviewToast(ui, "Message copied", bcIcon(5971, "CopyIcon"));
                return;
            }
        } else if (mode === "copyLink") {
            if (channel && channel.id && message && message.id) {
                const url = "https://discord.com/channels/" + (channel.guild_id || "@me") + "/" + channel.id + "/" + message.id;
                try { (ui.clipboard || RN.Clipboard).setString(url); } catch (_) { void _; }
                if (settings.gestureHaptic) haptic("IMPACT_LIGHT");
                reviewToast(ui, "Message link copied", bcIcon(5971, "CopyIcon"));
                return;
            }
        } else if (mode === "translate") {
            if (features.translate && enabled("translate") && typeof translateToggle === "function") {
                translateToggle(message);
                if (settings.gestureHaptic) haptic("IMPACT_LIGHT");
                reviewToast(ui, "Translation toggled", bcIcon(9628, "LanguageIcon"));
                return;
            }
            reviewToast(ui, features.translate ? "Enable Live translation in settings first" : "Live translation patch not installed", bcIcon(8104, "WarningIcon"));
            return;
        } else if (mode === "bookmark" && features.localBookmarks) {
            localBookmarksToggle(channel.id, message, channel);
            if (settings.gestureHaptic) haptic("IMPACT_LIGHT");
            return;
        } else if (mode === "quote") {
            const txt = typeof message.content === "string" ? message.content.trim() : "";
            if (txt && channel && channel.id) {
                const quote = txt.split("\n").map(l => "> " + l).join("\n") + "\n";
                if (betterComposerWriteDraft(channel.id, quote, {focus:true})) {
                    if (settings.gestureHaptic) haptic("IMPACT_LIGHT");
                    reviewToast(ui, "Quoted into draft", bcIcon(15023, "QuoteIcon"));
                    return;
                }
            }
        }
        if (gestureReply(message, channel, chatInputRef)) { if (settings.gestureHaptic) haptic("SELECTION"); return; }
        if (fallback) try { fallback(); } catch (_) { void _; }
    }
    function gestureAct(message, channel, chatInputRef, fallback) {
        if (!message || !channel) return;
        const own = gestureOwn(message);
        if (own && settings.gestureOwn === "edit" && gestureEdit(message, channel, chatInputRef)) { if (settings.gestureHaptic) haptic("SELECTION"); return; }
        gestureOtherAct(message, channel, chatInputRef, fallback);
    }
    // A message Keep deleted messages is keeping is already gone from Discord: a reply to it is refused ("Unknown message")
    // and an edit fails, and the triple-tap's delete only hides it, which a third tap shouldn't do by surprise.
    function gestureKeptDeleted(message, channel) {
        if (!features.noDelete || !deleted.size) return false;
        const channelId = channel && channel.id || message.channel_id;
        return deleted.has(deletedKey(channelId, message.id));
    }
    function doubleTapMessage(orig, self, args) {
        // Only a real double-tap. TalkBack's "Add quick reaction" action (handleMessageAccessibilityAction, 11114) calls this
        // too: it used to reply or edit instead of reacting, and choosing it twice deleted your message. When the handlers
        // couldn't be wrapped (gesture.handlers is null), every call is still taken as a double-tap, as before.
        if (!enabled("gestures") || gesture.handlers && !gesture.tapping) return orig.apply(self, args);
        patchHit("gestures");
        const message = args[0], channel = args[1], id = message && message.id;
        if (!id) return orig.apply(self, args);
        if (gestureKeptDeleted(message, channel)) { gestureCancel(); return; }
        const now = Date.now(), ref = gestureChatInputRef(channel), react = () => orig.apply(self, args);
        // The taps that just deleted a message can land once more before it disappears: ignore them.
        if (gesture.deleted === id && now - gesture.deletedAt < GESTURE_DELETED_MS) { gestureCancel(); return; }
        if (gesture.pending && gesture.pending.id === id && now - gesture.pendingAt < GESTURE_PAIR_MS) {
            if (settings.gestureTripleDelete && gestureCanDelete(message)) { gesture.channel = channel; gestureDeletePending(now); return; }
            gestureCancel(); gestureAct(message, channel, ref, react);
            return;
        }
        gestureCancel();
        // Nothing waits for a third tap when it couldn't delete anything (including unsent messages).
        if (!settings.gestureTripleDelete || !gestureCanDelete(message)) { gestureAct(message, channel, ref, react); return; }
        gesture.pending = message; gesture.channel = channel; gesture.chatInputRef = ref; gesture.pendingAt = now;
        gesture.timer = later(() => { gesture.timer = undefined; const waiting = gesture.pending, waitingChannel = gesture.channel, waitingRef = gesture.chatInputRef; gesture.pending = null; gesture.channel = null; gesture.chatInputRef = null;
            // Switching gestures off while it waited used to still open the editor (or reply) a moment later. So did leaving the
            // chat: the editor opened on a message you could no longer see, in the box of the chat you'd left.
            if (waiting === message && enabled("gestures") && gestureStillInChat(waitingChannel)) gestureAct(message, waitingChannel, waitingRef, react); }, GESTURE_TRIPLE_MS);
    }
    // The double-tap banners and reminder components render with one props argument: the one-argument call skips the
    // arguments object and apply (Hermes HBC98: 37.1 -> 17.1 us per 100 renders, 2.11x). The hook count is unchanged.
    function hideWhenGestures(orig, self, args) {
        if (React) useSettings("gestures");
        return enabled("gestures") ? null : orig.apply(self, args);
    }
    hideWhenGestures.call1 = (orig, self, props) => {
        if (React) useSettings("gestures");
        return enabled("gestures") ? null : orig.call(self, props);
    };
    // While on, it plays: Sam asks, you double-tap to reply and say you're in, Sam says it's at 6 AM, you regret it and
    // triple-tap your message away. It follows your choices below.
    function GesturePreview(props) {
        useSettings("gestures");
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        const blank = {mode:null, target:null, gone:false, mine:true, late:false, draft:"", pulse:null};
        const [state, setState] = React.useState(blank);
        const on = props.on, own = settings.gestureOwn === "edit", triple = settings.gestureTripleDelete, watching = on;
        const update = change => setState(st => Object.assign({}, st, typeof change === "function" ? change(st) : change));
        const pulse = who => update(st => ({pulse:{who, id:(st.pulse ? st.pulse.n + 1 : 1) + ":" + who, n:st.pulse ? st.pulse.n + 1 : 1}}));
        // The story, built from your settings: what a double-tap on your own message does, and whether triple-tap deletes.
        const story = useStory(watching, () => {
            const steps = [[0, () => setState(cloneRecord(blank, {mine:false})), tr("Sam asks if anyone wants to play")],
                [1200, () => pulse("theirs"), tr("You double-tap Sam's message")], [200, () => pulse("theirs")],
                [500, () => { animateLayout(); gestureHaptic(); update({mode:"reply", target:"theirs"}); }, tr("A reply to Sam opens, ready to type")]];
            typeSteps(tr("I'm in!"), text => update({draft:text}), 110).forEach(step => steps.push(step));
            steps.push([600, () => { animateLayout(); update({mode:null, target:null, draft:"", mine:true}); }, tr("You send it")],
                [1200, () => { animateLayout(); update({late:true}); }, tr("Then Sam says it starts at 6 AM")]);
            if (triple) steps.push([1000, () => pulse("mine"), tr("You change your mind and tap your message three times")],
                [220, () => pulse("mine")], [220, () => pulse("mine")],
                [500, () => { animateLayout(); gestureHaptic(); update({mode:"deleted", target:"mine", gone:true}); }, tr("It's deleted at once, with no question")],
                [1500, () => {}]);
            else steps.push([1000, () => pulse("mine"), tr("You double-tap your own message")], [200, () => pulse("mine")],
                [500, () => { animateLayout(); update({mode:own ? "edit" : "reply", target:"mine", draft:own ? tr("I'm in!") : ""}); },
                    tr(own ? "It opens for editing, so you can fix it" : "A reply to your own message opens")], [1500, () => {}]);
            return steps;
        }, [own, triple]);
        const Trash = bcIcon(5978, "TrashIcon"), Spine = {borderColor:k.iconMuted.color};
        const picked = who => state.target === who && state.mode !== "deleted";
        const replyLine = who => who !== "mine" ? null : el(RN.View, {style:{flexDirection:"row", alignItems:"center", paddingHorizontal:12, paddingTop:4, marginBottom:-2}},
            el(RN.View, {style:[{width:28, height:10, marginLeft:19, marginRight:4, marginTop:6, borderLeftWidth:2, borderTopWidth:2, borderTopLeftRadius:6}, Spine]}),
            el(RN.View, {style:{width:16, height:16, borderRadius:8, backgroundColor:"#eb459e", alignItems:"center", justifyContent:"center", marginRight:4}},
                el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, "S")),
            el(RN.Text, {style:[s.muted, {fontWeight:"600", marginRight:4}], numberOfLines:1}, "Sam"),
            el(RN.Text, {style:[s.muted, {flex:1}], numberOfLines:1}, tr("Anyone up for a game later?")));
        const message = (who, name, color, time, text) => el(RN.View, {key:who},
            el(RN.View, {style:picked(who) ? {backgroundColor:"#5865f21f"} : null},
                picked(who) ? el(RN.View, {style:{position:"absolute", left:0, top:0, bottom:0, width:2, backgroundColor:"#5865f2"}}) : null,
                replyLine(who),
                previewMessage(s, who, name, color, time, el(RN.Text, {style:s.text}, text)), tapRipple(state.pulse, who)));
        const showMine = watching ? state.mine && !state.gone : !state.gone;
        const bar = state.mode === "deleted" ? previewBar(k, s, Trash, tr("Message deleted"), null) :
            state.mode === "edit" ? previewBar(k, s, null, tr("Editing message"), null) :
            state.mode === "reply" ? previewBar(k, s, null, tr("Replying to {name}", {name:state.target === "mine" ? tr("You") : "Sam"}), null, "bar", true) : null;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "chat", "Tap gestures preview", [
                message("theirs", "Sam", "#eb459e", tr("Today at 4:01 PM"), tr("Anyone up for a game later?")),
                showMine ? message("mine", tr("You"), "#5865f2", tr("Today at 4:02 PM"), tr("I'm in!")) : null,
                watching && state.late ? el(RN.View, {key:"late"}, popIn("late", previewMessage(s, "late", "Sam", "#eb459e", tr("Today at 4:03 PM"),
                    el(RN.Text, {style:s.text}, tr("Great, it starts at 6 AM!"))))) : null],
                {header:previewHeader(k, {title:"general"}),
                 footer:el(RN.View, {key:"foot"}, previewInput(k, s, {bar, text:state.draft, placeholder:tr("Message {channel}", {channel:"#general"})}),
                    watching ? storyStrip(k, s, story) : null)}));
    }
    function GestureSettings() {
        useSettings("gestures");
        useLanguage();
        const ui = reviewUI();
        if (!RN) return null;
        const on = enabled("gestures");
        const groups = [
            on ? null : offCard("status", bcIcon(9528, "ReactionIcon"), "gestures"),
            el(GesturePreview, {key:"preview", on}),
            radioGroup(ui, "own", "Double-tap your own message", "gestureOwn", on, [
                ["edit", "Edit it", "Opens it for editing, when Discord lets you.", rowIcon(10051, "PencilIcon")],
                ["reply", "Reply to it", "Same as someone else's message.", rowIcon(12134, "ArrowAngleLeftUpIcon")]]),
            radioGroup(ui, "other", "Double-tap someone else's message", "gestureOther", on, [
                ["reply", "Reply (Default)", "Opens a reply to that message.", rowIcon(12134, "ArrowAngleLeftUpIcon")],
                ["quote", "Quote into draft", "Inserts a Markdown quote into your message bar.", rowIcon(15023, "QuoteIcon")],
                ["bookmark", "Bookmark locally", "Saves the message to Local Bookmarks.", rowIcon(11621, "BookmarkIcon")],
                ["copy", "Copy message text", "Copies the message text straight to your clipboard.", rowIcon(5971, "CopyIcon")],
                ["copyLink", "Copy message link", "Copies the direct jump link to your clipboard.", rowIcon(5971, "CopyIcon")],
                ["translate", "Translate message", "Toggles translation on that message (requires Live translation).", rowIcon(9628, "LanguageIcon")]]),
            el(ui.TableRowGroup || RN.View, {key:"triple", title:tr("Triple-tap & feedback")},
                switchRow(ui.TableSwitchRow, "gestureTripleDelete", "Triple-tap to delete", "Tap your own message three times to delete it, with no confirmation. Never affects other people's messages.",
                    rowIcon(5978, "TrashIcon")),
                switchRow(ui.TableSwitchRow, "gestureHaptic", "Haptic feedback on gesture", "Subtle vibration pulse when a double-tap or triple-tap triggers.", rowIcon(9269, "BellIcon"))),
            resetFeatureRow(ui, {gestureOwn:"edit", gestureOther:"reply", gestureTripleDelete:true, gestureHaptic:true}),
            footnote("note", "Double-tapping no longer adds a reaction. Hold a message to react instead.")];
        return settingsBody(ui, groups);
    }
    // Quest Completer: finds unfinished Quests and completes them in the background, with no screen.
    // Based on the community quest scripts (aamiaa's gist, CompleteDiscordQuest, Questify), rebuilt on
    // 352.17's own modules: QuestStore (7656), fetchCurrentQuests (9474), questUserStatusFromServer (7664)
    // and the HTTP client (1297). Video, Play and Activity tasks are run; stream tasks need a real Go Live.
    const QUEST_VIDEO_TASKS = ["WATCH_VIDEO_ON_MOBILE", "WATCH_VIDEO"], QUEST_ACTIVITY_TASK = "PLAY_ACTIVITY", QUEST_PLAY_TASK = "PLAY_ON_DESKTOP";
    // QuestContent.QUEST_HOME_MOBILE: where Discord's own app says a quest was accepted from.
    const QUEST_HOME_MOBILE = 12;
    // Video progress may run at most ~10 s ahead of the time since accepting; report about every 7 s like the player.
    // Play and Activity heartbeats follow Discord's desktop QuestProgressManager: one a minute, and when less
    // than a minute is left it waits exactly what's left plus one second.
    const QUEST_VIDEO_LEEWAY = 10, QUEST_VIDEO_POLL_MS = 1500, QUEST_HEARTBEAT_MS = 60000, QUEST_HEARTBEAT_TAIL_MS = 1000;
    // QuestVariants.MOBILE_ACTIVITY_QUEST: an Activity Quest that Discord's phone app reports itself.
    const QUEST_MOBILE_ACTIVITY = 36;
    // Discord answers 401 when a phone reports play time, so Play and Activity heartbeats are sent as Discord
    // Stable for Windows: host 1.0.9265, web build 652418 (the client discord.com serves a desktop app on launch; the site
    // ships several builds a day and a desktop session keeps the one it loaded, so a recent one is as real as the newest),
    // updater metadata 96160 (what desktop sends as native_build_number), Electron 42.11.15, Chrome 148.0.7778.280.
    // Read from the 1.0.9265 package (Discord.exe, build_info.json, core.asar) and the live updater manifest.
    // Bump all of them together when Discord does.
    // brands is the sec-ch-ua Electron 42.11.15 sends (captured from the real binary; Chromium picks the grease brand per major).
    const QUEST_DESKTOP = {version:"1.0.9265", build:652418, native:96160, electron:"42.11.15", chrome:"148.0.7778.280",
        osVersion:"10.0.26100", osSdk:"26100", brands:'"Not/A)Brand";v="99", "Chromium";v="148"'};
    // Where desktop's page is served from: Chromium reports it as Origin (writes) and Referer on every API call.
    const QUEST_DESKTOP_ORIGIN = "https://discord.com", QUEST_DESKTOP_PAGE = "https://discord.com/channels/@me";
    const QUEST_DESKTOP_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) discord/" +
        QUEST_DESKTOP.version + " Chrome/" + QUEST_DESKTOP.chrome + " Electron/" + QUEST_DESKTOP.electron + " Safari/537.36";
    // Bits desktop's launch signature keeps clear when it detects no client mod (docs.discord.food, Launch Signature).
    const QUEST_SIGNATURE_BITS = [119, 108, 100, 91, 84, 75, 61, 55, 48, 38, 24, 11];
    const QUEST_HEARTBEAT_SESSION_MS = 30 * 60 * 1000;
    const QUEST_REFETCH_MS = 30 * 60 * 1000, QUEST_REFETCH_JITTER_MS = 10 * 60 * 1000, QUEST_RETRY_MS = 30 * 60 * 1000, QUEST_REFUSED_MS = 6 * 60 * 60 * 1000, QUEST_OFFLINE_MS = 5 * 60 * 1000;
    // Heartbeats in a row that Discord answers without counting any more time before Quest Completer gives up for now.
    const QUEST_STALLED_BEATS = 5;
    const quest = {store:null, dispatcher:null, generation:0, running:null, enrolling:false, fetching:false, skip:new Map(), enrollBlockedUntil:0,
        scanTimer:undefined, refetchTimer:undefined, user:null, completed:0, last:"", error:"", desktop:null, executables:new Map(),
        videoAt:new Map(), breakUntil:0, breakTimer:undefined, untilBreak:0, breakCount:0};
    function questHumanMs(minMs, maxMs) {
        const lo = Number(minMs) || 0, hi = Math.max(lo, Number(maxMs) || lo);
        const tri = (Math.random() + Math.random()) / 2;
        return Math.round(lo + tri * (hi - lo));
    }
    function questClaimDelayMs(minMs, maxMs, offMs) {
        if (!settings.questsHumanMode) return offMs;
        const pacing = settings.questsHumanPacing || "balanced";
        const scale = pacing === "brisk" ? 0.75 : pacing === "cautious" ? 1.35 : 1.0;
        return Math.round(questHumanMs(minMs, maxMs) * scale);
    }
    function questBreakBounds() {
        const p = settings.questsHumanBreakPreset;
        if (p === "medium") return [60, 180];
        if (p === "long") return [180, 480];
        if (p === "custom") {
            const minS = Math.max(5, Math.min(1800, Math.floor(Number(settings.questsHumanBreakMinSec) || 20)));
            const maxS = Math.max(minS + 5, Math.min(3600, Math.floor(Number(settings.questsHumanBreakMaxSec) || 60)));
            return [minS, maxS];
        }
        return [15, 45];
    }
    function questNextBreakTarget() {
        const freq = settings.questsHumanBreakEvery;
        if (freq === "frequent") return 1 + Math.floor(Math.random() * 2);
        if (freq === "rare") return 3 + Math.floor(Math.random() * 3);
        return 2 + Math.floor(Math.random() * 2);
    }
    function questEndBreak(rescan) {
        if (quest.breakTimer !== undefined && global.clearTimeout) { global.clearTimeout(quest.breakTimer); quest.breakTimer = undefined; }
        quest.breakUntil = 0;
        quest.breakCount = 0;
        quest.untilBreak = questNextBreakTarget();
        notify("quests");
        if (rescan && enabled("quests")) questsSchedule(settings.questsHumanMode ? questHumanMs(1500, 4000) : 1000);
    }
    function questStartBreak() {
        const bounds = questBreakBounds();
        const ms = questHumanMs(bounds[0] * 1000, bounds[1] * 1000);
        questsStop(false);
        quest.breakUntil = Date.now() + ms;
        if (typeof global.setTimeout === "function") {
            quest.breakTimer = global.setTimeout(() => questEndBreak(true), ms);
        }
        questStatus("Taking a human break ({s}s).", false, {s:Math.ceil(ms / 1000)});
        notify("quests");
        return ms;
    }
    function questSleep(ms) { return new Promise(resolve => { later(resolve, ms); }); }
    function questEntries(store) {
        if (!store) return [];
        let raw;
        try { raw = typeof store.quests === "function" ? store.quests() : store.quests; } catch (_) { return []; }
        if (!raw) return [];
        if (typeof raw.values === "function") return Array.from(raw.values());
        if (Array.isArray(raw)) return raw;
        if (typeof raw === "object") return Object.values(raw);
        return [];
    }
    function questStore() {
        if (quest.store) return quest.store;
        const store = inspectedExport(9702, "default");
        if (!store || typeof store.getQuest !== "function") return null;
        questAttach(store);
        return store;
    }
    function questAttach(store) {
        if (quest.store || !store || typeof store.getQuest !== "function") return;
        quest.store = store;
        if (typeof store.addChangeListener === "function") store.addChangeListener(questsChanged);
    }
    // Store updates arrive in bursts (fetch, enroll, progress). One scan per burst is enough.
    function questsChanged() { notify("quests"); if (enabled("quests")) questsSchedule(1500); }
    function questsSchedule(ms) {
        if (quest.scanTimer !== undefined || typeof global.setTimeout !== "function") return;
        quest.scanTimer = global.setTimeout(questsScan, ms);
    }
    // Kept as the English text and its parts, and put in the settings language when shown.
    function questStatus(text, error, vars) {
        const status = {text, vars};
        if (error) quest.error = status; else { quest.last = status; quest.error = ""; }
        notify("quests");
    }
    // Discord's HTTP client (its auth and headers), with this request's own interceptResponse. Discord asks
    // it before its global handler (captcha, MFA, restricted-hours screens), so taking every failed response
    // here means a challenge just fails the request quietly instead of opening a screen.
    function questIntercept(response, retry, cancel) {
        if (!response || response.ok || typeof cancel !== "function") return false;
        const error = new Error("HTTP " + response.status);
        error.status = response.status; error.body = response.body;
        cancel(error);
        return true;
    }
    // desktop: send this request as the Windows desktop app. Only Play and Activity heartbeats (and the game
    // lookup that names their executable) do; enrolling and video progress stay the phone, which Discord accepts.
    // headers: request headers of its own. Discord's prepareRequest only adds the signed-in token when the request
    // doesn't carry an Authorization header already, so Complete badges uses it to pin its account's token.
    function questRequest(url, body, desktop, method, active, headers) {
        if (desktop && (settings.questsSafeMode !== false || /\/quests\/[^/]+\/heartbeat(?:$|\?)/.test(String(url || "")))) {
            return Promise.reject(Object.assign(new Error("Desktop Only — Discord rejects mobile heartbeats with 401/40001. Use official Discord Desktop."), {code:"SAFE_MODE_BLOCKED"}));
        }
        const http = inspectedExport(1287, "HTTP"), send = http && http[method || "post"];
        if (typeof send !== "function") return Promise.reject(new Error("Discord's network client isn't ready"));
        const request = {url, interceptResponse:questIntercept};
        if (body !== undefined) request.body = body;
        if (headers) request.headers = headers;
        if (desktop) request.onRequestCreated = r => questDesktopRequest(r, (method || "post") !== "get");
        // Check at the send boundary too: a queued microtask must not send for an account we just left.
        return Promise.resolve().then(() => active && !active() ? null : send.call(http, request));
    }
    function questHex(count) { let hex = ""; for (let i = 0; i < count; i++) hex += Math.floor(Math.random() * 16).toString(16); return hex; }
    function questUuidText(hex) { return hex.slice(0, 8) + "-" + hex.slice(8, 12) + "-" + hex.slice(12, 16) + "-" + hex.slice(16, 20) + "-" + hex.slice(20, 32); }
    // RFC 4122 version 4, like crypto.randomUUID().
    function questUuid() { const hex = questHex(32); return hex.slice(0, 12) + "4" + hex.slice(13, 16) + "89ab"[Math.floor(Math.random() * 4)] + hex.slice(17); }
    // A random UUID with every client-mod bit cleared, the way desktop makes one when it detects no mods.
    function questLaunchSignature() {
        const digits = questUuid().split("").map(c => parseInt(c, 16));
        for (const bit of QUEST_SIGNATURE_BITS) { const i = 31 - Math.floor(bit / 4); digits[i] &= ~(1 << bit % 4); }
        return questUuidText(digits.map(d => d.toString(16)).join(""));
    }
    function questBase64(text) {
        const chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/", bytes = [];
        for (const c of unescape(encodeURIComponent(text))) bytes.push(c.charCodeAt(0));
        let out = "";
        for (let i = 0; i < bytes.length; i += 3) {
            const n = bytes[i] << 16 | (bytes[i + 1] || 0) << 8 | (bytes[i + 2] || 0);
            out += chars[n >> 18 & 63] + chars[n >> 12 & 63] + (i + 1 < bytes.length ? chars[n >> 6 & 63] : "=") + (i + 2 < bytes.length ? chars[n & 63] : "=");
        }
        return out;
    }
    function questLocale() {
        try {
            const read = inspectedExport(1351, "getSuperProperties"), own = typeof read === "function" ? read() : null;
            const locale = own && own.system_locale;
            if (typeof locale === "string" && /^[A-Za-z]{2,3}(-[A-Za-z0-9]{2,8})*$/.test(locale)) return locale;
        } catch (_) { void _; }
        return "en-US";
    }
    // One desktop launch per Discord launch: its launch id and signature stay the same, and the analytics
    // heartbeat session id rolls over every 30 minutes like desktop's. The locale is the phone's own.
    function questDesktopProperties() {
        const now = Date.now();
        const identity = quest.desktop || (quest.desktop = {launch:questUuidText(questUuid()), signature:questLaunchSignature(),
            locale:questLocale(), session:"", sessionAt:0, beats:0, focusState:"focused", focusUntil:0});
        if (!identity.session || now - identity.sessionAt >= QUEST_HEARTBEAT_SESSION_MS) { identity.session = questUuidText(questUuid()); identity.sessionAt = now; }
        identity.beats = (identity.beats || 0) + 1;
        if (!identity.focusUntil || now >= identity.focusUntil) {
            const toFocused = identity.beats <= 2 || Math.random() < 0.45;
            identity.focusState = toFocused ? "focused" : "unfocused";
            identity.focusUntil = now + (toFocused ? questHumanMs(45000, 180000) : questHumanMs(35000, 140000));
        }
        const appState = identity.focusState;
        // Same keys, in the same order, as desktop's getSuperProperties.
        const properties = {os:"Windows", browser:"Discord Client", release_channel:"stable", client_version:QUEST_DESKTOP.version,
            os_version:QUEST_DESKTOP.osVersion, os_arch:"x64", app_arch:"x64", system_locale:identity.locale, has_client_mods:false,
            client_launch_id:identity.launch, browser_user_agent:QUEST_DESKTOP_UA, browser_version:QUEST_DESKTOP.electron,
            os_sdk_version:QUEST_DESKTOP.osSdk, client_build_number:QUEST_DESKTOP.build, native_build_number:QUEST_DESKTOP.native,
            client_event_source:null, launch_signature:identity.signature, client_heartbeat_session_id:identity.session,
            client_app_state:appState};
        try {
            const encode = inspectedExport(1287, "encodeProperties"), encoded = typeof encode === "function" ? encode(properties) : null;
            if (typeof encoded === "string" && encoded) return encoded;
        } catch (_) { void _; }
        return questBase64(JSON.stringify(properties));
    }
    // Discord's HTTP client hands over the request before its prepareRequest adds the phone's X-Super-Properties,
    // so those headers are swapped as they're set. The native User-Agent interceptor leaves this Windows agent
    // alone (see questCompleter in DiscordPatches.kt); every other request still says Discord-Android.
    function questDesktopRequest(request, write) {
        if (!request || typeof request.set !== "function") return;
        const properties = questDesktopProperties(), set = request.set;
        const value = (name, original) => {
            const key = String(name).toLowerCase();
            return key === "x-super-properties" ? properties : key === "user-agent" ? QUEST_DESKTOP_UA
                : key === "accept-language" ? quest.desktop.locale : original;
        };
        // Discord's prepareRequest runs after this hook and sets the phone's identity on the request. The phone's
        // installation id and fingerprint would tie these Windows heartbeats to the Android client, so they are dropped
        // (both are optional on the wire), and the phone's Accept-Language list would replace the single tag Chromium sends.
        const phoneOnly = key => key === "x-installation-id" || key === "x-fingerprint" || key === "x-discord-locale" || key === "x-debug-options";
        request.set = function (name, original) {
            if (name && typeof name === "object") {
                const copy = {};
                for (const key of Object.keys(name)) if (!phoneOnly(key.toLowerCase())) copy[key] = value(key, name[key]);
                return set.call(this, copy);
            }
            if (phoneOnly(String(name).toLowerCase())) return this;
            return set.call(this, name, value(name, original));
        };
        request.set("User-Agent", QUEST_DESKTOP_UA);
        request.set("X-Super-Properties", properties);
        // What Chromium adds to every same-origin API call from Discord for Windows and a phone's HTTP stack doesn't
        // (captured from Electron 42.11.15). Accept-Language is the one Discord's prepareRequest only sets on desktop.
        // Accept-Encoding stays OkHttp's: it only unpacks gzip when it chose that header itself, so claiming br or
        // zstd would hand back unreadable bodies.
        const hints = {"sec-ch-ua-platform":'"Windows"', "sec-ch-ua":QUEST_DESKTOP.brands, "sec-ch-ua-mobile":"?0", "Accept":"*/*"};
        if (write) hints.Origin = QUEST_DESKTOP_ORIGIN;
        hints["Sec-Fetch-Site"] = "same-origin"; hints["Sec-Fetch-Mode"] = "cors"; hints["Sec-Fetch-Dest"] = "empty";
        hints.Referer = QUEST_DESKTOP_PAGE; hints["Accept-Language"] = quest.desktop.locale;
        for (const name of Object.keys(hints)) request.set(name, hints[name]);
    }
    // QuestStore exposes these as getters in 352.17; accept a method too.
    function questFlag(store, key) {
        try { const value = store[key]; return typeof value === "function" ? value.call(store) : value; } catch (_) { return undefined; }
    }
    function questDispatch(action) {
        const dispatcher = quest.dispatcher || inspectedExport(572, "default");
        try {
            if (!dispatcher || typeof dispatcher.dispatch !== "function") return false;
            const result = dispatcher.dispatch(action);
            if (result && typeof result.catch === "function") result.catch(() => {});
            return true;
        } catch (_) { return false; }
    }
    function questUserStatus(body) {
        const convert = inspectedExport(9711, "questUserStatusFromServer");
        try { return body && typeof convert === "function" ? convert(body) : null; } catch (_) { return null; }
    }
    function questRetryAfter(error) {
        const body = error && error.body, value = body && (body.retry_after != null ? body.retry_after : body.retryAfter);
        const seconds = Number(value != null ? value : error && error.retryAfter);
        return Number.isFinite(seconds) && seconds > 0 ? Math.min(seconds, 86400) * 1000 : error && error.status === 429 ? 60000 : 0;
    }
    function questTime(value) {
        if (value == null || value === "") return NaN;
        const time = value instanceof Date ? value.getTime() : typeof value === "number" ? value : Date.parse(String(value));
        return Number.isFinite(time) ? time : NaN;
    }
    function questName(item) {
        const messages = item && item.config && item.config.messages;
        return messages && typeof messages.questName === "string" && messages.questName ? messages.questName : "a Quest";
    }
    // The game a Play or Activity task counts time for. Since mid-2026 it lives on the task
    // (taskConfigV2.tasks.<TYPE>.applications[0].id); older quests carry it on config.application.
    function questApplication(item, task) {
        const apps = task && task.applications;
        let id = null;
        if (Array.isArray(apps)) {
            for (let i = 0; i < apps.length; i++) {
                if (apps[i] && apps[i].id) { id = apps[i].id; break; }
            }
        }
        if (!id) id = item && item.config && item.config.application && item.config.application.id;
        if (id == null) return null;
        const str = typeof id === "string" ? id : String(id);
        return /^\d{5,25}$/.test(str) ? str : null;
    }
    // The first task this phone can do, in the order the settings allow.
    function questTask(item) {
        const config = item && item.config, tasks = config && (config.taskConfigV2 || config.taskConfig);
        const all = tasks && tasks.tasks;
        if (!all || typeof all !== "object") return null;
        if (settings.questsVideo) for (let i = 0; i < QUEST_VIDEO_TASKS.length; i++) {
            const type = QUEST_VIDEO_TASKS[i], entry = all[type], target = entry && Number(entry.target);
            if (target > 0) return {type, target, kind:"video"};
        }
        // Desktop-only Play/Stream quests are rejected server-side with 401/40001 on Android and revoke the login token.
        // Filter them out of the mobile runner completely so they can never be forced onto the mobile token.
        if (settings.questsActivity) {
            const activity = all[QUEST_ACTIVITY_TASK], target = activity && Number(activity.target);
            if (target > 0) {
                const activityApp = questApplication(item, activity);
                if (activityApp) {
                    const features = config.features, mobile = Array.isArray(features) && features.includes(QUEST_MOBILE_ACTIVITY);
                    if (mobile) return {type:QUEST_ACTIVITY_TASK, target, kind:"activity", applicationId:activityApp, mobile:true};
                }
            }
        }
        return null;
    }
    function questProgress(item, type) {
        const progress = item && item.userStatus && item.userStatus.progress, value = Number(progress && progress[type] && progress[type].value);
        return Number.isFinite(value) && value > 0 ? value : 0;
    }
    function questOpen(item, now) {
        if (!item || typeof item.id !== "string" || !item.config) return false;
        if (item.userStatus && item.userStatus.completedAt) return false;
        const expires = questTime(item.config.expiresAt);
        return !(expires <= now + 60000) && !((quest.skip.get(item.id) || 0) > now);
    }
    function questsScan() {
        quest.scanTimer = undefined;
        if (!enabled("quests")) return;
        if (quest.breakUntil > Date.now()) return;
        const store = questStore();
        if (!store) return;
        if (questFlag(store, "isQuestAccessSuspended") === true) { if (!quest.error) questStatus("Discord has paused Quests on this account.", true); return; }
        const allItems = questEntries(store);
        if (!allItems.length) return;
        const now = Date.now(), ready = [], waiting = [], expMap = new Map(), onScreen = isAppActive();
        const skippedSet = new Set((settings.questsSkippedIds || "").split(",").map(s => s.trim()).filter(Boolean));
        for (const item of allItems) {
            if (!item || typeof item.id !== "string" || !item.config) continue;
            if (item.userStatus && item.userStatus.completedAt) continue;
            if (skippedSet.has(item.id)) continue;
            const expires = questTime(item.config.expiresAt);
            if (expires <= now + 60000 || (quest.skip.get(item.id) || 0) > now) continue;
            const task = questTask(item);
            if (!task && (settings.questsEnrollScope !== "all" || (item.userStatus && item.userStatus.enrolledAt))) continue;
            if (task && settings.questsSafeMode !== false && (task.kind === "play" || (task.kind === "activity" && !task.mobile))) continue;
            expMap.set(item, Number.isFinite(expires) ? expires : Infinity);
            // A video Quest only plays on screen (questVideo), so in the background it must not hold the one running
            // slot: Play and Activity Quests, which desktop reports while unfocused, go ahead of it instead.
            if (item.userStatus && item.userStatus.enrolledAt) { if (onScreen || task.kind !== "video") ready.push(item); }
            else if (settings.questsEnroll) waiting.push(item);
        }
        const prio = settings.questsPriority || "expiring";
        const questScore = it => {
            if (quest.priorityId && it.id === quest.priorityId) return -1e15;
            if (prio === "fastest") { const t = questTask(it); return t ? t.target : 1e9; }
            if (prio === "rewards") {
                const rc = it.config && it.config.rewardsConfig && Array.isArray(it.config.rewardsConfig.rewards) ? it.config.rewardsConfig.rewards[0] : null;
                const isOrb = rc && (rc.orbQuantity > 0 || rc.type === 4);
                return (isOrb ? 0 : 1e12) + (expMap.get(it) || 0);
            }
            return expMap.get(it);
        };
        const cmpQuest = (a, b) => questScore(a) - questScore(b);
        if (ready.length > 1) ready.sort(cmpQuest);
        if (waiting.length > 1) waiting.sort(cmpQuest);
        const blocked = quest.enrollBlockedUntil > now || questTime(questFlag(store, "questEnrollmentBlockedUntil")) > now;
        // An accept says it came from the Quests screen (QUEST_HOME_MOBILE), which you can only tap with Discord open.
        // Sent from the background it carried client_app_state "background", which no real tap can. Wait for Discord.
        if (waiting.length && !quest.enrolling && !blocked && onScreen) questEnroll(waiting[0]);
        if (!quest.running && ready.length) questRun(ready[0]);
    }
    // Accepting one at a time, a few seconds apart. Includes Discord's own QuestDataUtils (7652) ad decision and
    // sealed metadata fields (matching _enrollInQuest in 9474) so the enrollment body is identical to a manual tap.
    function questEnrollBody(id) {
        const body = {location:QUEST_HOME_MOBILE};
        const data = safeRequire(9746);
        try {
            const decision = data && typeof data.getAdDecisionData === "function" ? data.getAdDecisionData(id, QUEST_HOME_MOBILE) : null;
            if (decision && typeof decision === "object") Object.assign(body, decision);
        } catch (_) { void _; }
        let meta = null, traffic = null;
        // The optional second argument is a decision ID, not the Quest ID. Like _enrollInQuest, omit it.
        try { if (data && typeof data.getAdMetadataSealed === "function") meta = data.getAdMetadataSealed(QUEST_HOME_MOBILE); } catch (_) { void _; }
        try { if (data && typeof data.getAdTrafficMetadataSealed === "function") traffic = data.getAdTrafficMetadataSealed(QUEST_HOME_MOBILE, id); } catch (_) { void _; }
        body.metadata_sealed = meta != null ? meta : null;
        body.traffic_metadata_sealed = traffic != null ? traffic : null;
        return body;
    }
    function questEnroll(item, opts) {
        const generation = quest.generation, id = item && item.id;
        if (!id) return Promise.resolve({ok:false, statusCode:0, message:"Invalid quest"});
        const manual = !!(opts && opts.manual), showToast = !opts || opts.showToast !== false;
        if (quest.enrolling && !manual) return Promise.resolve({ok:false, statusCode:0, message:"Busy"});
        quest.enrolling = true;
        backgroundSync();
        notify("quests");
        return questRequest("/quests/" + id + "/enroll", questEnrollBody(id), undefined, undefined,
            () => generation === quest.generation && (manual || (enabled("quests") && settings.questsEnroll && isAppActive() && !!questTask(item))) && questOpen(item, Date.now())).then(response => {
            if (!response || generation !== quest.generation) return {ok:false, id, statusCode:0, message:"Cancelled"};
            const status = questUserStatus(response && response.body);
            if (!status || !questDispatch({type:"QUESTS_ENROLL_SUCCESS", enrolledQuestUserStatus:status})) questsFetch(true);
            quest.skip.delete(id);
            if (manual && showToast) reviewToast(reviewUI(), tr("Accepted: {name}", {name:questName(item)}), bcIcon(7683, "CircleCheckIcon"));
            return {ok:true, id, statusCode:200};
        }, error => {
            if (generation !== quest.generation) return {ok:false, id, statusCode:0, message:"Cancelled"};
            const statusCode = Number(error && error.status) || 0;
            const body = error && error.body && typeof error.body === "object" ? error.body : null;
            const captchaRequired = !!(body && (Array.isArray(body.captcha_key) || body.captcha_sitekey || /captcha/i.test(String(body.message || error && error.message || ""))));
            const wait = questRetryAfter(error);
            if (wait) quest.enrollBlockedUntil = Date.now() + wait;
            const refused = statusCode > 0;
            if (!manual) quest.skip.set(id, Date.now() + Math.max(wait, refused ? QUEST_REFUSED_MS : QUEST_OFFLINE_MS));
            const rawMsg = (body && body.message) || (error && error.message) || (statusCode ? "HTTP " + statusCode : "Request failed");
            if (manual && showToast) {
                const ui = reviewUI();
                if (captchaRequired) reviewToast(ui, tr("CAPTCHA needed — open Discord Quests tab to accept {name}", {name:questName(item)}), bcIcon(8104, "WarningIcon"));
                else if (statusCode === 429 && wait > 0) reviewToast(ui, tr("Rate limited — try again in {s}s", {s:Math.ceil(wait / 1000)}), bcIcon(8104, "WarningIcon"));
                else reviewToast(ui, tr("Could not accept {name}: {problem}", {name:questName(item), problem:String(rawMsg)}), bcIcon(8104, "WarningIcon"));
            }
            return {ok:false, id, statusCode, waitMs:wait, captchaRequired, message:String(rawMsg)};
        }).then(res => {
            if (generation === quest.generation) {
                quest.enrolling = false;
                backgroundSync();
                notify("quests");
                if (enabled("quests")) questsSchedule(3000 + Math.floor(Math.random() * 2000));
            }
            return res;
        });
    }
    function questActive(entry) { return quest.running === entry && entry.generation === quest.generation && enabled("quests"); }
    function questRun(item) {
        const task = questTask(item);
        if (!task || (settings.questsSafeMode !== false && (task.kind === "play" || (task.kind === "activity" && !task.mobile)))) {
            if (item && item.id) quest.skip.set(item.id, Date.now() + 10 * 60 * 1000);
            questStatus("Desktop/Activity Quest skipped by Safe Mode — open Web Quest Runner to run it.", false);
            return;
        }
        const entry = {id:item.id, task, generation:quest.generation, name:questName(item)};
        quest.running = entry;
        backgroundSync();
        notify("quests");
        const work = task.kind === "video" ? questVideo(entry, item) : task.kind === "play" ? questPlay(entry) : questActivity(entry);
        work.then(done => {
            if (!done || entry.generation !== quest.generation) return;
            quest.completed++;
            if (quest.priorityId === entry.id) quest.priorityId = null;
            // The store's own update follows; don't pick the same quest again in the meantime.
            quest.skip.set(entry.id, Date.now() + 10 * 60 * 1000);
            questStatus("Completed {name}.", false, {name:entry.name});
            if (settings.questsNotifyDone) reviewToast(reviewUI(), tr("Quest completed: {name}", {name:entry.name}), bcIcon(7683, "CircleCheckIcon"));
            if (settings.questsAutoClaim) {
                try {
                    const rc = item && item.config && item.config.rewardsConfig, list = rc && Array.isArray(rc.rewards) ? rc.rewards : [];
                    const isOrbOnly = list.length > 0 && list.every(r => r && (r.orbQuantity > 0 || r.type === 4));
                    const claim = inspectedExport(9738, "claimQuestReward");
                    if (isOrbOnly && typeof claim === "function") {
                        const firstDelay = questClaimDelayMs(1200, 2600, 1200);
                        const attemptClaim = triesLeft => {
                            try {
                                Promise.resolve(claim(entry.id, 0, QUEST_HOME_MOBILE)).catch(() => {
                                    if (triesLeft > 0) later(() => attemptClaim(triesLeft - 1), questClaimDelayMs(2800, 4600, 3500));
                                });
                            } catch (_) {
                                if (triesLeft > 0) later(() => attemptClaim(triesLeft - 1), questClaimDelayMs(2800, 4600, 3500));
                            }
                        };
                        later(() => attemptClaim(2), firstDelay);
                    }
                } catch (_) { void _; }
            }
            if (settings.questsHumanMode) {
                quest.breakCount++;
                if (quest.untilBreak <= 0) quest.untilBreak = questNextBreakTarget();
                if (quest.breakCount >= quest.untilBreak) {
                    quest.breakCount = 0;
                    quest.untilBreak = questNextBreakTarget();
                    entry._tookBreak = true;
                }
            }
        }, error => {
            if (entry.generation !== quest.generation) return;
            const statusCode = Number(error && error.status);
            if ((statusCode === 401 || statusCode === 403) && entry.task.kind !== "video") {
                entry.terminated = true;
                quest.authRejected = true;
                setSetting("questsSafeMode", true);
                setSetting("questsPlay", false);
                setSetting("questsActivity", false);
                questsStop(false);
                if (typeof recordAuthEvent === "function") recordAuthEvent("quest-" + statusCode, entry.task.kind + " " + entry.id);
                questStatus("Paused Play/Activity Quests and re-enabled Quest Safe Mode after session rejection ({code}) to protect your login. Video Quests remain safe.", true, {code:statusCode});
                return;
            }
            const wait = questRetryAfter(error);
            quest.skip.set(entry.id, Date.now() + Math.max(wait, QUEST_RETRY_MS));
            questStatus("Couldn't finish {name}: {problem}", true, {name:entry.name, problem:String(error && error.message || error)});
        }).then(() => {
            if (quest.running === entry) { quest.running = null; backgroundSync(); notify("quests"); }
            if (entry._tookBreak && entry.generation === quest.generation && enabled("quests")) { questStartBreak(); return; }
            if (entry.generation === quest.generation) questsSchedule(settings.questsHumanMode ? questHumanMs(4000, 10000) : (2000 + Math.floor(Math.random() * 2000)));
        });
    }
    // Mirrors the server's answer into QuestStore, so Discord's own Quest screens stay right.
    // How far the running Quest is, for the progress bar on the Quests page. Only that page listens.
    function questProgressed(entry, value) {
        const n = Number(value);
        if (!Number.isFinite(n) || quest.running !== entry) return;
        entry.progress = Math.max(0, Math.min(entry.task.target, n));
        notify("quests");
    }
    function questVideoStatus(response) {
        const body = response && response.body;
        if (!body) return false;
        const converted = questUserStatus(body);
        if (converted) questDispatch({type:"QUESTS_USER_STATUS_UPDATE", user_status:body});
        else if (body.quest_id) questDispatch({type:"QUESTS_USER_STATUS_UPDATE", user_status:body});
        if (body.completed_at) return true;
        if (body.progress && typeof body.progress === "object") {
            for (const k of Object.keys(body.progress)) if (body.progress[k] && body.progress[k].completed_at) return true;
        }
        return false;
    }
    function questOptimisticProgress(id, taskType, progress) {
        const update = inspectedExport(9738, "updateOptimisticProgress");
        try { if (typeof update === "function") update(id, taskType, progress); } catch (_) { void _; }
    }
    async function questVideo(entry, item) {
        const enrolled = questTime(item.userStatus && item.userStatus.enrolledAt), target = entry.task.target;
        if (!Number.isFinite(enrolled)) throw new Error("no accepted time");
        // Never spoof Windows desktop headers on the mobile token for WATCH_VIDEO: mobile /video-progress accepts both
        // WATCH_VIDEO and WATCH_VIDEO_ON_MOBILE without triggering desktop-spoof session logouts (#22).
        const safeEnrolled = Math.min(enrolled, Date.now());
        if (Date.now() - safeEnrolled < 2500) {
            await questSleep(Math.max(0, 2500 - (Date.now() - safeEnrolled)) + Math.floor(Math.random() * 2000));
            if (!questActive(entry)) return false;
        }
        let done = questProgress(item, entry.task.type), completed = false;
        done = Math.max(done, quest.videoAt.get(entry.id) || 0);
        questProgressed(entry, done);
        let played = 0, tick = Date.now(), lastPauseCheck = Date.now();
        const from = done, human = !!settings.questsHumanMode, pacing = settings.questsHumanPacing || "balanced";
        const nextPollMs = () => !human ? (6000 + Math.random() * 2000)
            : pacing === "cautious" ? questHumanMs(9500, 15000)
            : pacing === "brisk" ? questHumanMs(4500, 7500)
            : questHumanMs(7000, 12000);
        let next = Math.min(target, done + nextPollMs() / 1000);
        while (questActive(entry) && done < target) {
            const now = Date.now();
            if (!isAppActive()) { entry.paused = true; return false; }
            played += Math.max(0, now - tick);
            tick = now;
            if (human && now - lastPauseCheck >= 45000) {
                lastPauseCheck = now;
                if (Math.random() < 0.18 && target - done > 25) {
                    const pauseMs = questHumanMs(5000, 15000);
                    questStatus("Paused briefly (human mode) on {name}.", false, {name:entry.name});
                    await questSleep(pauseMs);
                    if (!questActive(entry)) return false;
                    tick = Date.now();
                }
            }
            // Never report ahead of real elapsed time since enrollment (#45): keep leeway = 0 regardless of Human Mode.
            const playing = Math.min((now - safeEnrolled) / 1000, from + played / 1000);
            questProgressed(entry, Math.min(target, playing));
            if (playing < next) { await questSleep(Math.min(QUEST_VIDEO_POLL_MS, Math.max(250, Math.ceil((next - playing) * 1000)))); continue; }
            const timestamp = Math.min(target, Math.floor(playing * 10) / 10);
            questOptimisticProgress(entry.id, entry.task.type, timestamp);
            const response = await questRequest("/quests/" + entry.id + "/video-progress", {timestamp}, false);
            if (!questActive(entry)) return false;
            completed = questVideoStatus(response);
            done = timestamp;
            next = Math.min(target, done + nextPollMs() / 1000);
            if (quest.videoAt.size >= 64) quest.videoAt.delete(quest.videoAt.keys().next().value);
            quest.videoAt.set(entry.id, done);
            questProgressed(entry, done);
            if (completed) break;
        }
        if (!questActive(entry)) return false;
        if (!completed) {
            if (!isAppActive()) { entry.paused = true; return false; }
            questOptimisticProgress(entry.id, entry.task.type, target);
            completed = questVideoStatus(await questRequest("/quests/" + entry.id + "/video-progress", {timestamp:target}, false));
        }
        return completed;
    }
    // The executable_path desktop reports for a running game: the last two parts of its lowercase path, the way
    // its QuestProgressManager trims exePath (973522 Ic). Discord's own list of the game's Windows executables
    // is read once per game, and a test build, launcher or helper is never the one picked.
    function questExecutableName(app) {
        const all = app && Array.isArray(app.executables) ? app.executables : [];
        const rank = name => (/(^|[\/_.-])(test|launcher|crash|helper|setup|update|install|unins)/i.test(name) ? 2 : 0) + (name.includes("/") ? 1 : 0);
        const names = all.filter(e => e && e.os === "win32" && !e.is_launcher && typeof e.name === "string" && /\.exe$/i.test(e.name))
            .map(e => e.name.replace(/^>/, "").replace(/\\/g, "/").toLowerCase()).filter(name => !/(^|\/)\.\.(\/|$)/.test(name));
        names.sort((a, b) => rank(a) - rank(b) || (a < b ? -1 : a > b ? 1 : 0));
        return names[0] || null;
    }
    function questExecutablePath(app, exe) {
        const parts = exe.split("/").filter(Boolean);
        if (parts.length >= 2) return parts.slice(-2).join("/");
        const folder = String(app && app.name || "").toLowerCase().replace(/[<>:"\/\\|?*]/g, "").trim();
        return folder ? folder + "/" + parts[0] : null;
    }
    async function questExecutable(applicationId) {
        if (quest.executables.has(applicationId)) return quest.executables.get(applicationId);
        if (settings.questsSafeMode) return null;
        let path = null;
        try {
            const response = await questRequest("/applications/public?application_ids=" + applicationId, undefined, false, "get");
            const list = response && response.body, app = Array.isArray(list) ? list.find(a => a && String(a.id) === applicationId) : null;
            const exe = questExecutableName(app);
            if (exe) path = questExecutablePath(app, exe);
            // Only Discord's answer is remembered. A dropped connection used to leave the game unnamed until Discord restarted.
            if (quest.executables.size >= 64) quest.executables.delete(quest.executables.keys().next().value);
            quest.executables.set(applicationId, path);
        } catch (_) { void _; }
        // Unknown is fine: desktop sends no path for a game it can't place either.
        return path;
    }
    // Same body as Discord's own sendHeartbeat (9474): application_id names the game or Activity, and a game
    // also says which executable is running. Play and Activity heartbeats go out as Discord for Windows.
    function questHeartbeatItem(entry) {
        if (!questActive(entry)) return null;
        try {
            const store = questStore();
            if (!store || questFlag(store, "isQuestAccessSuspended") === true) return null;
            const item = store.getQuest(entry.id);
            if (!item || !item.userStatus || !item.userStatus.enrolledAt || questTime(item.config && item.config.expiresAt) <= Date.now()) return null;
            return item;
        } catch (_) { return null; }
    }
    async function questHeartbeat(entry, desktop) {
        const body = {application_id:entry.task.applicationId, terminal:false};
        if (entry.executablePath) body.executable_path = entry.executablePath;
        const response = await questRequest("/quests/" + entry.id + "/heartbeat", body, desktop, undefined, () => {
            const item = questHeartbeatItem(entry);
            return !!(item && !item.userStatus.completedAt);
        });
        // The HTTP response can arrive after stopping or switching accounts. Never write the old account's
        // status into Discord's current QuestStore (questBeat's check after this call was too late).
        if (!questActive(entry)) return {value:0, completed:false};
        const reply = response && response.body, status = questUserStatus(reply), type = entry.task.type;
        if (status) questDispatch({type:"QUESTS_SEND_HEARTBEAT_SUCCESS", questId:entry.id, userStatus:status});
        const value = Number(reply && reply.progress && reply.progress[type] && reply.progress[type].value);
        return {value:Number.isFinite(value) ? value : 0, completed:!!(reply && reply.completed_at)};
    }
    // Desktop's pace (QuestProgressManager.initiateHeartbeat, Discord for Windows 1.0.9265): a beat right away, then one
    // a minute, stopping once Discord says the Quest is done. A finished Quest gets no terminal beat on desktop.
    // Desktop starts the next timer the moment it sends, without waiting for the answer, and works the delay out
    // from the progress it already had, so the answer to this beat only counts for the next one. The delay runs
    // from the send, which keeps beats 60 s apart instead of 60 s plus however long the answer took.
    async function questBeat(entry, desktop) {
        const target = entry.task.target, type = entry.task.type;
        let best = -1, stalled = 0;
        while (questActive(entry)) {
            // Eligibility can change while sleeping: Discord's own manager rechecks it before every beat.
            const item = questHeartbeatItem(entry);
            if (!item) return false;
            if (item.userStatus.completedAt) return true;
            // Exactly QuestProgressManager.calculateHeartbeatDurationMs: max(0, left) plus a second when a minute or
            // less is left, else a minute. `left` comes from the store as it is before this beat's answer.
            const sentAt = Date.now(), left = Math.max(0, (target - questProgress(item, type)) * 1000);
            const human = !!settings.questsHumanMode;
            const tail = human ? questHumanMs(1000, 2800) : QUEST_HEARTBEAT_TAIL_MS;
            const wait = left <= QUEST_HEARTBEAT_MS ? left + tail : (human ? questHumanMs(QUEST_HEARTBEAT_MS - 2500, QUEST_HEARTBEAT_MS + 2500) : QUEST_HEARTBEAT_MS);
            entry.beating = desktop;
            let beat;
            try {
                beat = await questHeartbeat(entry, desktop);
            } catch (err) {
                const retryMs = questRetryAfter(err);
                if (retryMs > 0 && retryMs <= 120000 && questActive(entry)) {
                    await questSleep(retryMs + questHumanMs(1000, 3500));
                    continue;
                }
                throw err;
            }
            if (!questActive(entry)) return false;
            questProgressed(entry, beat.value);
            // Reaching the time target is not completion: Discord can confirm completed_at on a later beat.
            // Stopping here used to report success locally while the reward was still unavailable.
            if (beat.completed) return true;
            // A Quest Discord stops counting used to get a heartbeat every minute for as long as Discord stayed open.
            if (beat.value > best) { best = beat.value; stalled = 0; }
            else if (++stalled >= QUEST_STALLED_BEATS) throw new Error("Discord stopped counting time");
            await questSleep(Math.max(0, wait - (Date.now() - sentAt)));
        }
        return false;
    }
    // QuestProgressManager.terminateHeartbeat: when desktop stops beating for a Quest that is still enrolled, not done and
    // not expired (the game closed), it sends one last beat with only terminal:true. JSON drops the undefined fields, so
    // the body is exactly {"terminal":true}. Quest Completer does the same when you switch it off on the same account;
    // logging out or switching accounts sends nothing, as the token would be another account's.
    function questTerminate(entry) {
        if (!entry || entry.beating === undefined || entry.terminated || entry.generation !== quest.generation) return;
        const user = quest.user, desktop = entry.beating;
        if (quest.authRejected || (desktop && settings.questsSafeMode !== false)) { entry.terminated = true; return; }
        entry.terminated = true;
        try {
            const store = questStore(), item = store && store.getQuest(entry.id);
            if (!item || !item.userStatus || !item.userStatus.enrolledAt || item.userStatus.completedAt ||
                !(questTime(item.config && item.config.expiresAt) > Date.now())) return;
        } catch (_) { return; }
        questRequest("/quests/" + entry.id + "/heartbeat", {terminal:true}, desktop, undefined, () => quest.user === user).then(response => {
            const status = quest.user === user ? questUserStatus(response && response.body) : null;
            if (status) questDispatch({type:"QUESTS_SEND_HEARTBEAT_SUCCESS", questId:entry.id, userStatus:status});
        }, () => {});
    }
    // Activity Quests: Discord counts time in the Activity without it being started. A mobile Activity Quest is
    // one the phone app reports itself, so only the others are sent as desktop.
    function questActivity(entry) { return questBeat(entry, !entry.task.mobile); }
    // Play Quests: Discord counts time for the quest's game without it being installed or started.
    async function questPlay(entry) {
        entry.executablePath = await questExecutable(entry.task.applicationId);
        if (!questActive(entry)) return false;
        return questBeat(entry, true);
    }
    // Mobile only loads Quests when you open them; ask for them once in a while, through Discord's own fetch.
    function questsFetch(force) {
        const store = questStore(), fetchFn = inspectedExport(9738, "fetchCurrentQuests");
        if (!force && store) {
            try {
                if (questFlag(store, "isFetchingCurrentQuests") === true) return Promise.resolve();
                const last = questTime(questFlag(store, "lastFetchedCurrentQuests")) || 0;
                if (last && Date.now() - last < QUEST_REFETCH_MS) return Promise.resolve();
            } catch (_) { void _; }
        }
        if (quest.fetching) return Promise.resolve();
        quest.fetching = true;
        notify("quests");
        const finish = () => { quest.fetching = false; notify("quests"); if (enabled("quests")) questsSchedule(400); };
        const fallbackFetch = () => questRequest("/quests/@me", undefined, false, "get").then(res => {
            const list = res && res.body && Array.isArray(res.body.quests) ? res.body.quests : Array.isArray(res && res.body) ? res.body : null;
            if (list) questDispatch({type:"QUESTS_FETCH_CURRENT_QUESTS_SUCCESS", quests:list});
        }).catch(() => {});
        try {
            if (typeof fetchFn === "function") {
                return Promise.resolve(fetchFn()).catch(() => fallbackFetch()).then(() => {
                    const s = questStore();
                    if (force && (!s || !s.quests || s.quests.size === 0)) return fallbackFetch();
                }).then(finish, finish);
            }
        } catch (_) { void _; }
        return fallbackFetch().then(finish, finish);
    }
    function questsRefetchLoop() {
        quest.refetchTimer = undefined;
        if (!enabled("quests") || typeof global.setTimeout !== "function") return;
        questsFetch(false); questsSchedule(1000);
        // Discord's own client never asks on a fixed beat (its initial fetch waits a random jitter, and the 30-minute
        // timer only fetches after a day), so the poll gets a random extra wait instead of an exact 30-minute rhythm.
        quest.refetchTimer = global.setTimeout(questsRefetchLoop, QUEST_REFETCH_MS + Math.floor(Math.random() * QUEST_REFETCH_JITTER_MS));
    }
    function questsStart(delay) {
        if (!enabled("quests") || typeof global.setTimeout !== "function") return;
        if (quest.refetchTimer !== undefined && global.clearTimeout) global.clearTimeout(quest.refetchTimer);
        quest.refetchTimer = global.setTimeout(questsRefetchLoop, delay);
    }
    // Stops everything in flight: switching it off, logging out, or another account signing in.
    function questsStop(graceful) {
        if (graceful) questTerminate(quest.running);
        quest.generation++;
        quest.running = null; quest.enrolling = false; quest.enrollBlockedUntil = 0; quest.skip.clear();
        if (global.clearTimeout) {
            if (quest.scanTimer !== undefined) global.clearTimeout(quest.scanTimer);
            if (quest.refetchTimer !== undefined) global.clearTimeout(quest.refetchTimer);
        }
        quest.scanTimer = undefined; quest.refetchTimer = undefined;
        backgroundSync();
    }
    function questsReset() {
        questsStop();
        if (quest.breakTimer !== undefined && global.clearTimeout) { global.clearTimeout(quest.breakTimer); quest.breakTimer = undefined; }
        quest.breakUntil = 0; quest.breakCount = 0; quest.untilBreak = 0;
        quest.authRejected = false;
        quest.desktop = null; quest.executables.clear();
        quest.videoAt.clear(); quest.completed = 0; quest.last = ""; quest.error = "";
        notify("quests");
    }
    function questsConnected(event) {
        const id = event && event.user && event.user.id;
        if (id && quest.user && id !== quest.user) questsReset();
        if (id) quest.user = id;
        // A reconnect keeps the quest that's running; a first connect waits for Discord to settle.
        questsStart(8000);
    }
    function questsInit(dispatcher) {
        if (quest.dispatcher || !dispatcher || typeof dispatcher.subscribe !== "function") return;
        quest.dispatcher = dispatcher;
        dispatcher.subscribe("CONNECTION_OPEN", questsConnected);
        dispatcher.subscribe("LOGOUT", () => { questsReset(); quest.user = null; });
        // AppStateStore (2001): coming back to Discord lets a waiting accept or a paused video go on.
        dispatcher.subscribe("APP_STATE_UPDATE", event => {
            if (event && event.state === "active" && quest.user && enabled("quests")) questsSchedule(2000 + Math.floor(Math.random() * 3000));
        });
    }
    // Discord can connect before the saved settings finish loading. Quest Completer was still off at that
    // moment, so it never started until the next reconnect. Start it now if Discord is already connected.
    function questsLoaded() {
        if (quest.user && quest.refetchTimer === undefined && !quest.running) questsStart(8000);
    }
    function questsSettingChanged(key, value) {
        if (key === "quests" && !value) { questsStop(true); return; }
        if (!enabled("quests")) return;
        if (key === "quests") { questsStart(1000); return; }
        // Turning a quest type off (or turning Safe Mode on) stops any disallowed active task.
        const running = quest.running && quest.running.task;
        if (running && (
            (key === "questsSafeMode" && value !== false && (running.kind === "play" || (running.kind === "activity" && !running.mobile))) ||
            (!value && (key === "questsVideo" && running.kind === "video" || key === "questsActivity" && running.kind === "activity" ||
                key === "questsPlay" && running.kind === "play"))
        )) {
            questTerminate(quest.running);
            quest.generation++; quest.running = null; quest.enrolling = false;
            if (quest.scanTimer !== undefined && global.clearTimeout) global.clearTimeout(quest.scanTimer);
            quest.scanTimer = undefined;
            backgroundSync();
        }
        questsSchedule(1000);
    }
    function questStatusText() {
        if (!enabled("quests")) return "Turned off. Switch it on in Features to start.";
        // The card's title already says what's happening, so the first line adds to it instead of repeating it.
        const lines = [];
        if (quest.breakUntil > Date.now()) {
            const rem = Math.max(1, Math.ceil((quest.breakUntil - Date.now()) / 1000));
            lines.push(tr("Human break active · resuming in ~{t}.", {t:questFormatSec(rem)}));
        } else if (quest.running) {
            const cur = quest.running.progress || 0, tgt = quest.running.task.target || 0;
            const share = questShare(), left = share != null ? Math.ceil((tgt - cur) / 60) : 0;
            lines.push(tr("Now: {name}.", {name:quest.running.name}) + " (" + questFormatSec(cur) + " / " + questFormatSec(tgt) + ")" +
                (share != null && left > 0 ? " \u00b7 " + pl(left, "About {n} minute left.", "About {n} minutes left.") : ""));
        } else if (!questTypesOn()) lines.push(tr("Turn on at least one Quest type below."));
        else if (!quest.completed) lines.push(tr(settings.questsEnroll ? "Starts the next Quest by itself as soon as one is available." : "Starts as soon as you accept a Quest."));
        if (quest.completed) lines.push(pl(quest.completed, "Completed {n} Quest since Discord opened.", "Completed {n} Quests since Discord opened."));
        if (quest.last) lines.push(tr("Last: {name}", {name:tr(quest.last.text, quest.last.vars)}));
        if (quest.error) lines.push(tr(quest.error.text, quest.error.vars));
        return lines.join("\n");
    }
    // The running Quest's progress, 0 to 1, or null before its first report.
    function questShare() {
        const entry = quest.running, target = entry && entry.task && entry.task.target;
        return entry && target > 0 && typeof entry.progress === "number" ? entry.progress / target : null;
    }
    function questTypesOn() { return !!(settings.questsVideo || settings.questsPlay || settings.questsActivity); }
    function questStatusTitle() {
        if (quest.error) return tr("Something went wrong");
        if (quest.breakUntil > Date.now()) return tr("Human break active");
        if (quest.running) return tr("Completing a Quest");
        if (!questTypesOn()) return tr("Nothing to complete");
        return quest.completed ? pl(quest.completed, "{n} Quest done", "{n} Quests done") : tr("Watching for Quests");
    }
    function questRewardLabel(item) {
        try {
            const rc = item && item.config && item.config.rewardsConfig;
            const list = rc && Array.isArray(rc.rewards) ? rc.rewards : [];
            const r = list[0];
            if (!r) return tr("Reward");
            if (r.orbQuantity > 0) return r.orbQuantity + " Orbs";
            if (r.messages && (r.messages.nameWithArticle || r.messages.name)) return String(r.messages.nameWithArticle || r.messages.name);
        } catch (_) { void _; }
        return tr("Reward");
    }
    function questFormatSec(sec) {
        const s = Math.max(0, Math.floor(Number(sec) || 0));
        const m = Math.floor(s / 60), rem = s % 60;
        return m + ":" + (rem < 10 ? "0" : "") + rem;
    }
    function questClaimRewardAction(item) {
        const ui = reviewUI();
        try {
            const claim = inspectedExport(9738, "claimQuestReward");
            if (typeof claim === "function") {
                Promise.resolve(claim(item.id, 0, QUEST_HOME_MOBILE)).then(() => {
                    reviewToast(ui, tr("Claimed reward for {name}", {name:questName(item)}), bcIcon(7683, "CircleCheckIcon"));
                    notify("quests");
                }, () => reviewToast(ui, tr("Open Discord Quests tab to finish claiming (CAPTCHA or platform choice needed)"), bcIcon(8104, "WarningIcon")));
                return;
            }
        } catch (e) { dlog("W", "questClaim", e); }
        reviewToast(ui, "Quest claim unavailable here", bcIcon(8104, "WarningIcon"));
    }
    function questCopyCodeAction(item) {
        const ui = reviewUI();
        try {
            const fetchCode = inspectedExport(9738, "fetchQuestRewardCode");
            if (typeof fetchCode === "function") {
                Promise.resolve(fetchCode(item.id, 0)).then(res => {
                    const code = res && (res.code || (res.body && res.body.code));
                    if (code) saveMediaCopyUrl("Reward code copied", String(code));
                    else reviewToast(ui, "No reward code returned yet", bcIcon(8104, "WarningIcon"));
                }, () => reviewToast(ui, "Could not fetch reward code", bcIcon(8104, "WarningIcon")));
                return;
            }
        } catch (e) { dlog("W", "questCode", e); }
    }
    function questToggleSkipId(id, skip) {
        const list = (settings.questsSkippedIds || "").split(",").map(s => s.trim()).filter(Boolean).filter(x => x !== id);
        if (skip) list.push(id);
        setSetting("questsSkippedIds", list.join(","));
        questsSchedule(500);
    }
    function questTimeLeft(expiresAt) {
        const ms = questTime(expiresAt) - Date.now();
        if (!Number.isFinite(ms) || ms <= 0) return "";
        const h = Math.floor(ms / 3600000);
        if (h >= 24) return tr("{n}d left", {n:Math.floor(h / 24)});
        if (h >= 1) return tr("{n}h left", {n:h});
        return tr("<1h left");
    }
    function questItemMenu(item, task, skipped, onOpenWeb) {
        const ui = reviewUI();
        const enrolled = !!(item.userStatus && item.userStatus.enrolledAt);
        const completed = !!(item.userStatus && item.userStatus.completedAt);
        const claimed = !!(item.userStatus && item.userStatus.claimedAt);
        const cfg = item && item.config, tc = cfg && (cfg.taskConfigV2 || cfg.taskConfig), tMap = tc && tc.tasks;
        const hasWebRunnable = !!(tMap && (tMap.PLAY_ACTIVITY || tMap.PLAY_ACTIVITY_V2 || tMap.WATCH_VIDEO || tMap.WATCH_VIDEO_ON_MOBILE));
        const opts = [];
        if (!enrolled && !completed) opts.push({label:tr("Enroll in Quest"), IconComponent:bcIcon(7683, "CircleCheckIcon"), onPress:() => {
            reviewToast(ui, "Enrolling in Quest...", bcIcon(14656, "QuestsIcon"));
            questEnroll(item, {manual:true, showToast:true});
        }});
        if (enrolled && !completed && task) opts.push({label:tr("Run this Quest next"), IconComponent:bcIcon(7966, "PlayIcon"), onPress:() => {
            quest.priorityId = item.id;
            if (quest.running && quest.running.id !== item.id) { questTerminate(quest.running); quest.generation++; quest.running = null; }
            questsSchedule(200);
            reviewToast(ui, tr("Prioritized: {name}", {name:questName(item)}), bcIcon(7966, "PlayIcon"));
        }});
        if (!completed && hasWebRunnable && typeof onOpenWeb === "function") opts.push({label:tr("Open Web Quest Runner"), IconComponent:bcIcon(7924, "GameControllerIcon"), onPress:() => {
            hideReviewSheet(ui, "BettercordQuestItem");
            onOpenWeb();
        }});
        if (completed && !claimed) opts.push({label:tr("Claim reward"), IconComponent:bcIcon(12617, "GiftIcon"), onPress:() => questClaimRewardAction(item)});
        if (completed) opts.push({label:tr("Copy reward code"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => questCopyCodeAction(item)});
        opts.push({label:tr("Copy Quest ID"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => saveMediaCopyUrl("Copied Quest ID", String(item.id))});
        opts.push({label:tr(skipped ? "Include in queue again" : "Skip this Quest"), IconComponent:bcIcon(6984, "EyeSlashIcon"), onPress:() => questToggleSkipId(item.id, !skipped)});
        openSimpleSheet("BettercordQuestItem", questName(item), opts);
    }
    // Isolated WebView Quest Runner (#22/#44, inspired by Questify+): runs Discord's web client in a separate
    // RNCWebView session (#7954) so Play, Stream, Activity, and Video Quests never spoof desktop headers on the
    // mobile token and never trigger automatic logouts.
    const QUEST_WEB_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/148.0.0.0 Safari/537.36";
    const QUEST_WEB_PRELOAD = "(function(){try{Object.defineProperty(navigator,'platform',{get:function(){return 'Win32';},configurable:true});if(navigator.userAgentData){var uad={brands:[{brand:'Chromium',version:'148'},{brand:'Google Chrome',version:'148'},{brand:'Not/A)Brand',version:'99'}],mobile:false,platform:'Windows',getHighEntropyValues:function(){return Promise.resolve({architecture:'x86',bitness:'64',mobile:false,model:'',platform:'Windows',platformVersion:'15.0.0',uaFullVersion:'148.0.7778.280',fullVersionList:this.brands});},toJSON:function(){return {brands:this.brands,mobile:false,platform:'Windows'};}};Object.defineProperty(navigator,'userAgentData',{get:function(){return uad;},configurable:true});}}catch(_){void _;}try{var want='width=1100,user-scalable=yes';function fit(){var r=document.head||document.documentElement;if(!r)return;var m=document.querySelector('meta[name=viewport]');if(!m){m=document.createElement('meta');m.name='viewport';r.appendChild(m);}if(m.content!==want)m.content=want;}fit();document.addEventListener('DOMContentLoaded',fit);}catch(_){void _;}})();true;";
    const QUEST_WEB_RUNNER_SCRIPT = "(function(){" +
        "if(window.__bcQuestRunning){return;}" +
        "window.__bcQuestRunning=true;window.__bcQuestStop=false;" +
        "var TASKS=['WATCH_VIDEO','PLAY_ON_DESKTOP','PLAY_ON_DESKTOP_V2','STREAM_ON_DESKTOP','STREAM_ON_DESKTOP_V2','PLAY_ACTIVITY','PLAY_ACTIVITY_V2','WATCH_VIDEO_ON_MOBILE'];" +
        "function post(type,data){try{window.ReactNativeWebView&&window.ReactNativeWebView.postMessage(JSON.stringify({type:type,data:data}));}catch(_){void _;}}" +
        "function sleep(ms){return new Promise(function(r){setTimeout(r,ms);});}" +
        "function withTimeout(p,ms,label){var t;return Promise.race([Promise.resolve(p).finally(function(){if(t)clearTimeout(t);}),new Promise(function(_,rej){t=setTimeout(function(){var e=new Error('Timeout after '+ms+'ms ('+label+')');e.isTimeout=true;rej(e);},ms);})]);}" +
        "function describe(e){return e&&e.status?('HTTP '+e.status+(e.body&&e.body.message?' '+e.body.message:'')):(e&&e.message)||String(e);}" +
        "function isPlay(t){return typeof t==='string'&&t.indexOf('PLAY_ON_DESKTOP')===0;}" +
        "function isStream(t){return typeof t==='string'&&t.indexOf('STREAM_ON_DESKTOP')===0;}" +
        "function isActivity(t){return typeof t==='string'&&t.indexOf('PLAY_ACTIVITY')===0;}" +
        "function getReq(){var orig=window.$;try{delete window.$;}catch(_){void _;}var req=window.webpackChunkdiscord_app&&window.webpackChunkdiscord_app.push([[Symbol()],{},function(r){return r;}]);try{if(window.webpackChunkdiscord_app)window.webpackChunkdiscord_app.pop();}catch(_){void _;}if(orig)window.$=orig;return req;}" +
        "function findAny(req,fn){var mods=req&&req.c?Object.values(req.c):[];for(var i=0;i<mods.length;i++){var ex=mods[i]&&mods[i].exports;if(!ex)continue;try{if(fn(ex))return ex;}catch(_){void _;}var keys=[];try{keys=Object.keys(ex);}catch(_){keys=[];}for(var k=0;k<keys.length;k++){try{var v=ex[keys[k]];if(v&&(typeof v==='object'||typeof v==='function')&&fn(v))return v;}catch(_){void _;}}}return null;}" +
        "function isI18nLike(m){return !!(m&&typeof m==='object'&&('locale' in m||'ast' in m||'currentLocale' in m||'messages' in m));}" +
        "function isBadRestResult(res){if(!res||typeof res!=='object')return true;if(('locale' in res||'ast' in res)&&!('status' in res)&&!('statusCode' in res)&&!('body' in res))return true;return !('status' in res||'statusCode' in res||'ok' in res||'body' in res||'text' in res);}" +
        "function isRest(m){if(!m||(typeof m!=='object'&&typeof m!=='function')||isI18nLike(m))return false;return typeof m.get==='function'&&typeof m.post==='function'&&(typeof m.del==='function'||typeof m.patch==='function'||typeof m.put==='function');}" +
        "function isStrongRest(m){return isRest(m)&&typeof m.get==='function'&&typeof m.post==='function'&&typeof m.put==='function'&&typeof m.patch==='function'&&typeof m.del==='function';}" +
        "function isGoodToken(t){if(typeof t!=='string')return false;var s=t.replace(/^\"|\"$/g,'').trim();if(!s||s==='null'||s==='undefined'||/\\s/.test(s))return false;return (s.split('.').length===3&&s.length>=40)||s.length>=50;}" +
        "function readToken(req){try{var auth=findAny(req,function(m){return typeof m.getToken==='function'&&(typeof m.setToken==='function'||typeof m.removeToken==='function'||typeof m.getTokenForAnalytics==='function'||typeof m.getId==='function');});if(auth){var t=auth.getToken();if(isGoodToken(t))return String(t).replace(/^\"|\"$/g,'').trim();}}catch(_){void _;}try{var raw=window.localStorage&&window.localStorage.getItem('token');if(isGoodToken(raw))return String(raw).replace(/^\"|\"$/g,'').trim();}catch(_){void _;}return '';}" +
        "function makeFetchApi(req){var tok=readToken(req);if(!tok||typeof window.fetch!=='function')return null;function call(method,opts){var u=opts&&opts.url||'';var full=u.indexOf('http')===0?u:('/api/v9'+u);var sp='';try{sp=btoa(unescape(encodeURIComponent(JSON.stringify({os:'Windows',browser:'Chrome',release_channel:'stable',client_version:'" + QUEST_DESKTOP.version + "',os_version:'10.0.22631',browser_user_agent:(typeof navigator!=='undefined'&&navigator.userAgent)||'',system_locale:(typeof navigator!=='undefined'&&navigator.language)||'en-US',has_client_mods:false}))));}catch(_){void _;}var hdrs={'Authorization':tok,'Content-Type':'application/json','X-Discord-Locale':(typeof navigator!=='undefined'&&navigator.language)||'en-US'};if(sp)hdrs['X-Super-Properties']=sp;var init={method:method,credentials:'include',headers:hdrs};if(method!=='GET'&&opts&&opts.body!==undefined)init.body=JSON.stringify(opts.body);return window.fetch(full,init).then(function(r){return r.text().then(function(txt){var b=null;try{b=txt?JSON.parse(txt):null;}catch(_){b={message:txt};}if(!r.ok){var err=new Error('HTTP '+r.status);err.status=r.status;err.body=b;throw err;}return {status:r.status,body:b};});});}return {get:function(o){return call('GET',o);},post:function(o){return call('POST',o);},patch:function(o){return call('PATCH',o);},del:function(o){return call('DELETE',o);}};}" +
        "function findAll(req,fn){var out=[],seen=[];var mods=req&&req.c?Object.values(req.c):[];for(var i=0;i<mods.length;i++){var ex=mods[i]&&mods[i].exports;if(!ex)continue;try{if(fn(ex)&&seen.indexOf(ex)<0){seen.push(ex);out.push(ex);}}catch(_){void _;}var keys=[];try{keys=Object.keys(ex);}catch(_){keys=[];}for(var k=0;k<keys.length;k++){try{var v=ex[keys[k]];if(v&&(typeof v==='object'||typeof v==='function')&&fn(v)&&seen.indexOf(v)<0){seen.push(v);out.push(v);}}catch(_){void _;}}}return out;}" +
        "function findApi(req){var exact=findAny(req,function(m){return isRest(m)&&(typeof m.getAPIBaseURL==='function'||typeof m.setToken==='function');});if(exact)return exact;var httpWrap=findAny(req,function(m){return m&&m.HTTP&&isRest(m.HTTP);});if(httpWrap)return httpWrap.HTTP;var strong=findAny(req,isStrongRest);if(strong)return strong;var any=findAny(req,isRest);return any||makeFetchApi(req);}" +
        "async function postQuestApi(st,payload){if(st&&st.preferFetch&&st.fetchApi){var fr0=await withTimeout(st.fetchApi.post(payload),12000,'fetch '+payload.url);return {res:fr0,via:'fetch'};}var gBad=window.__bcQuestBadApi||(window.__bcQuestBadApi=[]);var bad=st?(st.badApi||(st.badApi=gBad)):gBad;var cands=[];if(st&&st.api&&typeof st.api.post==='function'&&bad.indexOf(st.api)<0)cands.push(st.api);if(st&&st.req){var all=findAll(st.req,function(m){return isStrongRest(m)||isRest(m);});for(var i=0;i<all.length;i++){if(cands.indexOf(all[i])<0&&bad.indexOf(all[i])<0)cands.push(all[i]);}}var lastRes=null,lastErr=null,skippedBad=0;for(var c=0;c<cands.length;c++){var cand=cands[c];var pMs=(st&&cand===st.api&&st.apiVerified)?12000:3000;try{var r=await withTimeout(cand.post(payload),pMs,'api#'+c+' '+payload.url);if(isBadRestResult(r)){lastRes=r;if(bad.indexOf(cand)<0&&bad.length<128)bad.push(cand);skippedBad++;continue;}if(st){st.api=cand;st.apiVerified=true;}if(skippedBad)post('checkpoint','skipped '+skippedBad+' non-REST candidates for '+payload.url);return {res:r,via:'api'};}catch(err){lastErr=err;var es=err&&(err.status!=null?err.status:err.statusCode);if(es===401||es===403)throw err;if(bad.indexOf(cand)<0&&bad.length<128)bad.push(cand);post('checkpoint','api#'+c+' failed ('+describe(err)+') for '+payload.url);}}if(skippedBad)post('checkpoint','skipped '+skippedBad+' non-REST candidates for '+payload.url);if(st&&st.fetchApi){var fr=await withTimeout(st.fetchApi.post(payload),12000,'fetch '+payload.url);st.preferFetch=true;st.api=st.fetchApi;st.apiVerified=true;post('checkpoint','switched to fetchApi for '+payload.url);return {res:fr,via:'fetch'};}if(lastErr)throw lastErr;return {res:lastRes,via:'api'};}" +
        "function unwrapItem(x){if(Array.isArray(x)&&x.length===2&&(typeof x[0]==='string'||typeof x[0]==='number')&&x[1]&&typeof x[1]==='object')return x[1];return x;}" +
        "function toList(col,depth){depth=depth||0;if(!col||depth>3)return [];var arr=null;if(Array.isArray(col)){arr=col;}else if(typeof col.values==='function'){try{arr=Array.from(col.values());}catch(_){arr=null;}}if(!arr&&typeof col.entries==='function'){try{arr=Array.from(col.entries());}catch(_){arr=null;}}if(!arr&&typeof col.forEach==='function'){try{var tmp=[];col.forEach(function(v){tmp.push(v);});arr=tmp;}catch(_){arr=null;}}if(!arr&&typeof Symbol!=='undefined'&&col[Symbol.iterator]){try{arr=Array.from(col);}catch(_){arr=null;}}if(!arr&&typeof col==='object'){if(col.quests!=null&&typeof col.quests==='object'&&col.id==null)return toList(col.quests,depth+1);arr=Object.values(col);}if(!arr)return [];var out=[];for(var i=0;i<arr.length;i++){var u=unwrapItem(arr[i]);if(u&&typeof u==='object'){if(u.id==null&&u.quests!=null&&typeof u.quests==='object'){var sub=toList(u.quests,depth+1);for(var j=0;j<sub.length;j++)out.push(sub[j]);}else{out.push(u);}}}return out;}" +
        "function normQuest(q){if(!q||typeof q!=='object')return null;var cfg=q.config;if(!cfg||typeof cfg!=='object')return null;var tcObj=cfg.taskConfigV2||cfg.task_config_v2||cfg.taskConfig||cfg.task_config;var us=q.userStatus||q.user_status||null;var normUs=us?Object.assign({}, us, {enrolledAt:us.enrolledAt||us.enrolled_at||null,completedAt:us.completedAt||us.completed_at||null,streamProgressSeconds:us.streamProgressSeconds!=null?us.streamProgressSeconds:(us.stream_progress_seconds!=null?us.stream_progress_seconds:0)}):null;var normCfg=Object.assign({}, cfg, {expiresAt:cfg.expiresAt||cfg.expires_at||null,taskConfigV2:tcObj||cfg.taskConfigV2||null,taskConfig:tcObj||cfg.taskConfig||null});return Object.assign({}, q, {config:normCfg,userStatus:normUs});}" +
        "function isQuestObj(q){return !!(q&&typeof q==='object'&&q.id!=null&&q.config&&typeof q.config==='object'&&(q.config.taskConfigV2||q.config.task_config_v2||q.config.taskConfig||q.config.task_config||q.config.messages||q.config.application));}" +
        "function readStoreQuests(store){var out=[];if(!store)return out;var keys=['quests','getQuests','enrolledQuests','getEnrolledQuests','questDeliveryOverride'];for(var i=0;i<keys.length;i++){var k=keys[i],v=null;try{if(typeof store[k]==='function')v=store[k]();else v=store[k];}catch(_){v=null;}if(v==null)continue;if(isQuestObj(v)){out.push(v);continue;}var lst=toList(v,0);for(var j=0;j<lst.length;j++){if(isQuestObj(lst[j]))out.push(lst[j]);}}return out;}" +
        "function tc(q){return q&&q.config&&(q.config.taskConfigV2||q.config.task_config_v2||q.config.taskConfig||q.config.task_config);}" +
        "function statsOf(list){var s={total:list.length,enrolled:0,eligible:0,completed:0,expired:0,noTask:0};var now=Date.now();for(var i=0;i<list.length;i++){var q=list[i],us=q&&q.userStatus,exp=q&&q.config&&q.config.expiresAt;if(us&&us.enrolledAt)s.enrolled++;if(us&&us.completedAt){s.completed++;continue;}if(exp&&new Date(exp).getTime()<=now){s.expired++;continue;}var t=tc(q)&&tc(q).tasks;if(!t||!TASKS.some(function(n){return t[n]!=null;})){s.noTask++;continue;}if(us&&us.enrolledAt)s.eligible++;}return s;}" +
        "function dedupeQuests(raw){var seen={},out=[];for(var i=0;i<raw.length;i++){var n=normQuest(raw[i]);if(!n||n.id==null)continue;var id=String(n.id);if(seen[id]){if(!seen[id].userStatus&&n.userStatus){seen[id]=n;}}else{seen[id]=n;out.push(n);}}return out.map(function(q){return seen[String(q.id)]||q;});}" +
        "async function collectQuests(st,req){var source='QuestsStore';var raw=readStoreQuests(st.quests);var list=dedupeQuests(raw);var stats=statsOf(list);if(!stats.eligible){var scanned=[];var mods=req&&req.c?Object.values(req.c):[];for(var i=0;i<mods.length;i++){var ex=mods[i]&&mods[i].exports;if(!ex)continue;var cands=[ex];try{var ks=Object.keys(ex);for(var k=0;k<ks.length;k++)cands.push(ex[ks[k]]);}catch(_){void _;}for(var c=0;c<cands.length;c++){var m=cands[c];if(!m||(typeof m!=='object'&&typeof m!=='function'))continue;if(m===st.quests)continue;if(m.quests!=null||typeof m.getQuests==='function'||m.enrolledQuests!=null||typeof m.getEnrolledQuests==='function'||m.questDeliveryOverride!=null){var sq=readStoreQuests(m);if(sq.length){for(var x=0;x<sq.length;x++)scanned.push(sq[x]);}}}}if(scanned.length){var sList=dedupeQuests(list.concat(scanned));var sStats=statsOf(sList);if(sStats.eligible||!list.length){list=sList;stats=sStats;source='store-scan';}}}if(!stats.eligible){var api=st.api||makeFetchApi(req);if(api&&typeof api.get==='function'){try{var r=await withTimeout(api.get({url:'/quests/@me'}),10000,'GET /quests/@me');var body=r&&r.body;var apiRaw=Array.isArray(body)?body:(body&&Array.isArray(body.quests)?body.quests:(body&&body.quests?toList(body.quests,0):toList(body,0)));var filtered=[];for(var a=0;a<apiRaw.length;a++){if(isQuestObj(apiRaw[a]))filtered.push(apiRaw[a]);}if(filtered.length){list=dedupeQuests(list.concat(filtered));stats=statsOf(list);source='/quests/@me';}}catch(e){post('status','Quest API fallback failed: '+describe(e));}}}return {list:list,source:source,stats:stats};}" +
        "function loadMods(){var req=getReq();if(!req||!req.c||Object.keys(req.c).length<10)throw new Error('Discord web is still loading. Wait a moment and tap Run Quests again.');var quests=findAny(req,function(m){return (typeof m.getQuest==='function'||(m.__proto__&&typeof m.__proto__.getQuest==='function'))&&(m.quests!=null||typeof m.getQuests==='function'||m.enrolledQuests!=null||typeof m.getEnrolledQuests==='function'||(m.__proto__&&typeof m.__proto__.getQuests==='function'));})||findAny(req,function(m){return typeof m.getQuest==='function'||(m.__proto__&&typeof m.__proto__.getQuest==='function');});var channels=findAny(req,function(m){return typeof m.getSortedPrivateChannels==='function'||(m.__proto__&&typeof m.__proto__.getAllThreadsForParent==='function');});var guilds=findAny(req,function(m){return typeof m.getSFWDefaultChannel==='function'||(typeof m.getAllGuilds==='function'&&typeof m.getGuilds==='function');});var games=findAny(req,function(m){return typeof m.getRunningGames==='function'&&typeof m.getGameForPID==='function';});var streams=findAny(req,function(m){return typeof m.getStreamerActiveStreamMetadata==='function';});var flux=findAny(req,function(m){return typeof m.dispatch==='function'&&typeof m.subscribe==='function'&&typeof m.flushWaitQueue==='function';});var users=findAny(req,function(m){return typeof m.getCurrentUser==='function';});var api=findApi(req);var fetchApi=makeFetchApi(req);var gBad=window.__bcQuestBadApi||(window.__bcQuestBadApi=[]);var isExactApi=!!(api&&api!==fetchApi&&isRest(api)&&(isStrongRest(api)||typeof api.getAPIBaseURL==='function'||typeof api.setToken==='function'));var preferFetch=!!(fetchApi&&!isExactApi);if(preferFetch)api=fetchApi;if(!quests)throw new Error('Sign in to discord.com below first, then tap Run Quests.');if(!api||typeof api.post!=='function')throw new Error('Discord web REST API unavailable — reload discord.com below and retry.');return {req:req,quests:quests,channels:channels,guilds:guilds,games:games,streams:streams,flux:flux,users:users,api:api,fetchApi:fetchApi,preferFetch:preferFetch,apiVerified:preferFetch||isExactApi,badApi:gBad};}" +
        "function activeFromList(list){return list.filter(function(q){var us=q&&q.userStatus,exp=q&&q.config&&q.config.expiresAt;if(!us||!us.enrolledAt||us.completedAt)return false;if(exp&&new Date(exp).getTime()<=Date.now())return false;var t=tc(q)&&tc(q).tasks;return !!t&&TASKS.some(function(n){return t[n]!=null;});});}" +
        "function availableFromList(list){return list.filter(function(q){var us=q&&q.userStatus,exp=q&&q.config&&q.config.expiresAt;if(us&&(us.enrolledAt||us.completedAt))return false;if(exp&&new Date(exp).getTime()<=Date.now())return false;var t=tc(q)&&tc(q).tasks;return !!t&&TASKS.some(function(n){return t[n]!=null&&!isPlay(n)&&!isStream(n);});});}" +
        "function toState(q){var cfg=tc(q);var t=(cfg&&cfg.tasks)||{};var type=TASKS.find(function(n){return t[n]!=null;})||'WATCH_VIDEO';var tEntry=t[type]||{};var need=Number(tEntry.target)||0;var us=(q&&q.userStatus)||{};var cur=(us.progress&&us.progress[type]&&us.progress[type].value)||us.streamProgressSeconds||0;var appId=(q&&q.config&&q.config.application&&q.config.application.id)||(Array.isArray(tEntry.applications)&&tEntry.applications[0]&&tEntry.applications[0].id)||'';var appName=(q&&q.config&&q.config.application&&q.config.application.name)||(q&&q.config&&q.config.messages&&(q.config.messages.gameTitle||q.config.messages.game_title))||'Game';var enr=us.enrolledAt?new Date(us.enrolledAt).getTime():Date.now();return {quest:q,type:type,need:need,cur:cur,baseCur:cur,enrolledAt:isFinite(enr)?enr:Date.now(),startedAt:Date.now(),lastTickAt:Date.now(),done:cur>=need,failed:false,skipped:false,appId:appId,appName:appName,exePath:'',zeroBeats:0,name:(q&&q.config&&q.config.messages&&(q.config.messages.questName||q.config.messages.quest_name))||(q&&q.id)||'Quest'};}" +
        "function emit(s){post('update',{id:s.quest.id,name:s.name,type:s.type,progress:Math.floor(s.cur),target:s.need,completed:s.done,failed:!!s.failed,skipped:!!s.skipped,state:s.done?'done':(s.skipped?'skipped':(s.failed?'failed':'running')),note:s.lastNote||''});}" +
        "function tryParseJson(t){if(typeof t!=='string'||!t)return null;try{return JSON.parse(t);}catch(_){return {text:t.slice(0,120)};}}" +
        "function normRes(res){if(res==null)return {status:'?',body:null,rawType:String(res)};var st=res.status!=null?res.status:(res.statusCode!=null?res.statusCode:(res.ok===true?200:'?'));var b=res.body!==undefined?res.body:(typeof res.text==='string'?tryParseJson(res.text):(typeof res==='object'&&!('status' in res)&&!('statusCode' in res)?res:null));var ks='';if(st==='?'&&b==null&&typeof res==='object'){try{ks=Object.keys(res).slice(0,8).join(',');}catch(_){void _;}}return {status:st,body:b,rawType:typeof res,keys:ks};}" +
        "function readProgress(res,s){var nr=normRes(res);var b=nr.body;if(!b||typeof b!=='object')return s.cur;var pr=b.progress;if(pr&&typeof pr==='object'){var v=pr[s.type]&&pr[s.type].value;if(typeof v==='number'&&isFinite(v))return v;var ks=Object.keys(pr);for(var i=0;i<ks.length;i++){var av=pr[ks[i]]&&pr[ks[i]].value;if(typeof av==='number'&&isFinite(av))return av;}}if(typeof b.stream_progress_seconds==='number'&&isFinite(b.stream_progress_seconds))return b.stream_progress_seconds;if(typeof b.video_progress==='number'&&isFinite(b.video_progress))return b.video_progress;return s.cur;}" +
        "function pickChannelKey(s,st){var ch=st.channels&&st.channels.getSortedPrivateChannels&&st.channels.getSortedPrivateChannels()[0];var id=ch&&ch.id;if(!id&&st.guilds&&st.guilds.getAllGuilds){var gs=toList(st.guilds.getAllGuilds(),0);for(var i=0;i<gs.length;i++){if(gs[i]&&gs[i].VOCAL&&gs[i].VOCAL.length>0&&gs[i].VOCAL[0]&&gs[i].VOCAL[0].channel){id=gs[i].VOCAL[0].channel.id;break;}}}return id?('call:'+id+':1'):('call:'+s.quest.id+':1');}" +
        "async function prepPlay(s,st){if(!s.appId||s.exePath)return null;var exe='game.exe';try{var pApi=(st.preferFetch&&st.fetchApi)?st.fetchApi:st.api;if(pApi&&typeof pApi.get==='function'){var r=await withTimeout(pApi.get({url:'/applications/public?application_ids='+encodeURIComponent(s.appId)}),10000,'GET /applications/public');var app=Array.isArray(r&&r.body)?r.body[0]:null;var w32=app&&Array.isArray(app.executables)&&app.executables.find(function(x){return x&&x.os==='win32'&&x.name;});if(w32&&w32.name)exe=String(w32.name).replace(/^>/,'');s.appName=(app&&app.name)||s.appName;}}catch(_){void _;}var cleanExe=String(exe).replace(/\\\\/g,'/').toLowerCase();var safeName=String(s.appName||'Game');var cleanDir=safeName.toLowerCase().replace(/[\\\\/:*?\"<>|]/g,'').trim()||'game';var parts=cleanExe.split('/').filter(Boolean);s.exePath=parts.length>=2?parts.slice(-2).join('/'):(cleanDir+'/'+(parts[0]||'game.exe'));var fullWin='C:\\\\Program Files\\\\'+safeName.replace(/[\\\\/:*?\"<>|]/g,'')+'\\\\'+exe;var pid=Math.floor(1000+Math.random()*30000);var fake={id:s.appId,name:safeName,pid:pid,pidPath:[pid],processName:safeName,exeName:exe,exePath:fullWin,cmdLine:fullWin,hidden:false,isLauncher:false,start:Date.now()};if(!st.games)return null;var ogGet=st.games.getRunningGames,ogPid=st.games.getGameForPID;st.games.getRunningGames=function(){return [fake];};st.games.getGameForPID=function(p){return p===pid?fake:null;};try{st.flux&&st.flux.dispatch({type:'RUNNING_GAMES_CHANGE',removed:[],added:[fake],games:[fake]});}catch(_){void _;}return function(){try{st.games.getRunningGames=ogGet;st.games.getGameForPID=ogPid;st.flux&&st.flux.dispatch({type:'RUNNING_GAMES_CHANGE',removed:[fake],added:[],games:[]});}catch(_){void _;}};}" +
        "function prepStream(s,st){if(!st.streams||!s.appId)return null;var uid=(st.users&&st.users.getCurrentUser&&st.users.getCurrentUser()&&st.users.getCurrentUser().id)||'0';var ogMeta=st.streams.getStreamerActiveStreamMetadata;st.streams.getStreamerActiveStreamMetadata=function(){return {id:s.appId,pid:1001,sourceName:s.appName,userId:uid};};return function(){try{st.streams.getStreamerActiveStreamMetadata=ogMeta;}catch(_){void _;}};}" +
        "function bodySnippet(nr){try{if(nr&&nr.body!=null){var t=JSON.stringify(nr.body);return t&&t.length>140?t.slice(0,140)+'...':String(t);}return 'type='+((nr&&nr.rawType)||'?')+(nr&&nr.keys?' keys=['+nr.keys+']':'');}catch(_){return '';}}" +
        "async function runVideo(s,st){var now=Date.now();var maxFuture=Math.floor((now-Math.min(s.enrolledAt,now))/1000)+10;var realDt=Math.max(1,Math.min(7,(now-(s.lastTickAt||s.startedAt))/1000));var step=Math.min(7,realDt);var target=s.cur+step;if(maxFuture>s.cur)target=Math.min(target,maxFuture);else target=s.cur+1;var next=Math.min(s.need,Math.round(target*100)/100);if(next<=s.cur&&s.cur<s.need)next=Math.min(s.need,Math.round((s.cur+1)*100)/100);var prev=s.cur;var payload={url:'/quests/'+s.quest.id+'/video-progress',body:{timestamp:next}};var pr=await postQuestApi(st,payload);var res=pr&&pr.res;var usedFallback=pr&&pr.via==='fetch';s.lastTickAt=Date.now();var nr=normRes(res);if(!s._loggedVideoShape&&(nr.status==='?'&&nr.body==null||isBadRestResult(res))){s._loggedVideoShape=true;var ak='';try{ak=st&&st.api?Object.keys(st.api).slice(0,10).join(','):'';}catch(_){void _;}post('status',s.name+': video-progress opaque (ts='+next+', via='+(usedFallback?'fetch':'api')+', apiKeys=['+ak+'], '+bodySnippet(nr)+')');}var p=readProgress(res,s);var completed=!!(nr.body&&nr.body.completed_at!=null);if(typeof p==='number'&&isFinite(p))s.cur=Math.min(s.need,Math.max(0,p));var hasSrvProg=!!(nr.body&&typeof nr.body==='object'&&((nr.body.progress&&typeof nr.body.progress==='object')||typeof nr.body.stream_progress_seconds==='number'||typeof nr.body.video_progress==='number'));var ok2xx=!isBadRestResult(res)&&typeof nr.status==='number'&&nr.status>=200&&nr.status<300;if(s.cur<=prev&&ok2xx&&!hasSrvProg&&!completed){s.cur=Math.min(s.need,Math.max(s.cur,next));}var viaStr=usedFallback?'fetch':'api';if(completed||s.cur>=s.need){s.cur=completed?s.need:s.cur;s.done=true;s.zeroBeats=0;s.lastNote='';post('checkpoint',s.name+': video-progress done ts='+next+' server='+Math.floor(s.cur)+'s/'+s.need+'s (via='+viaStr+')');emit(s);return;}if(s.cur<=prev){s.zeroBeats++;var stCode=nr.status;var snip=bodySnippet(nr);var note='ts='+next+' -> '+stCode+' '+snip+' ('+s.zeroBeats+'/4, server='+Math.floor(s.cur)+'s/'+s.need+'s)';s.lastNote=note;post('status',s.name+': video-progress '+note);if(s.zeroBeats>=4)throw new Error('Discord did not credit video progress (video-progress '+note+').');}else{s.zeroBeats=0;s.lastNote='';if(!s._loggedFirstVideo||(now-(s._lastCheckpointAt||0)>=25000)){s._loggedFirstVideo=true;s._lastCheckpointAt=now;post('checkpoint',s.name+': video-progress ts='+next+' -> server='+Math.floor(s.cur)+'s/'+s.need+'s (via='+viaStr+')');}}emit(s);}" +
        "async function runBeat(s,st){var body={terminal:false};if(isPlay(s.type)&&s.appId){body.application_id=s.appId;if(s.exePath)body.executable_path=s.exePath;}else if(isActivity(s.type)&&s.appId){body.application_id=s.appId;}else{body.stream_key=pickChannelKey(s,st);}var prev=s.cur;var br=await postQuestApi(st,{url:'/quests/'+s.quest.id+'/heartbeat',body:body});var res=br&&br.res;var via=(br&&br.via)||'?';var nr=normRes(res);var p=readProgress(res,s);var completed=!!(nr.body&&nr.body.completed_at!=null);s.cur=Math.min(s.need,Math.max(0,p));s.done=s.cur>=s.need||completed;if(!s.done&&s.cur<=prev){s.zeroBeats++;var bnote='heartbeat '+nr.status+' '+bodySnippet(nr)+' (beat '+s.zeroBeats+'/3, via='+via+', server='+Math.floor(s.cur)+'s/'+s.need+'s)';s.lastNote=bnote;post('checkpoint',s.name+': '+bnote);post('status',s.name+': 0s credited by Discord ('+bnote+')');if(s.zeroBeats>=3&&(isPlay(s.type)||isStream(s.type)))throw new Error('Discord rejected '+s.type+' from WebView (desktop client required; '+bnote+').');}else{s.zeroBeats=0;s.lastNote='';var nowB=Date.now();if(s.done||!s._loggedFirstBeat||(nowB-(s._lastBeatLogAt||0)>=25000)){s._loggedFirstBeat=true;s._lastBeatLogAt=nowB;post('checkpoint',s.name+': heartbeat '+nr.status+' -> server='+Math.floor(s.cur)+'s/'+s.need+'s (via='+via+(s.done?', done':'')+')');}}emit(s);}" +
        "async function runOne(s,st,cfg){var fails=0;var hm=cfg&&cfg.humanMode!==false;var undo=null;var exitReason='loop-end';try{post('checkpoint','start '+s.name+' type='+s.type+' cur='+Math.floor(s.cur)+'/'+s.need+' done='+s.done+' hm='+hm);if((isPlay(s.type)||isStream(s.type))&&!s.done){s.skipped=true;s.lastNote='Skipped: needs official Discord Desktop (not supported on mobile)';exitReason='skipped:desktop-only';post('checkpoint',s.name+': skipped '+s.type+' (needs official Discord Desktop)');emit(s);return false;}emit(s);if(s.type.indexOf('WATCH_VIDEO')===0&&!s.done){s.lastTickAt=Date.now();var initMs=Math.round(hm?(6500+Math.random()*1500):6000);post('checkpoint',s.name+': initial video wait '+initMs+'ms');await sleep(initMs);}var tick=0;while(!s.done&&!window.__bcQuestStop){tick++;try{if(s.type.indexOf('WATCH_VIDEO')===0){post('checkpoint',s.name+': tick #'+tick+' POST video-progress (cur='+Math.floor(s.cur)+'/'+s.need+')');await runVideo(s,st);if(!s.done){var vMs=Math.round(hm?(6500+Math.random()*1500):(6000+Math.random()*1000));post('checkpoint',s.name+': next tick in '+vMs+'ms');await sleep(vMs);}}else{post('checkpoint',s.name+': tick #'+tick+' POST heartbeat (cur='+Math.floor(s.cur)+'/'+s.need+')');await runBeat(s,st);if(!s.done){var bMs=Math.round(hm?(55000+Math.random()*9000):(20000+Math.random()*2000));post('checkpoint',s.name+': next beat in '+bMs+'ms');await sleep(bMs);}}fails=0;}catch(e){fails++;var ed=describe(e);post('quest_error',s.name+' (tick #'+tick+', fail '+fails+'/3): '+ed);var em=String(e&&e.message||'');var es=e&&(e.status!=null?e.status:e.statusCode);if((es===401||es===403)&&(isPlay(s.type)||isStream(s.type))){s.skipped=true;s.lastNote='Skipped: WebView quest request got HTTP '+es+' (main Discord login unaffected)';exitReason='skipped:'+ed;emit(s);return false;}if((es&&es>=400&&es<404)||em.indexOf('desktop client required')>=0||em.indexOf('did not credit video progress')>=0||fails>=3){s.failed=true;s.lastNote=ed;exitReason='error:'+ed;emit(s);return false;}await sleep(5000);}}exitReason=window.__bcQuestStop?'stopped':(s.done?'completed':'ended');return !s.failed&&s.done;}finally{post('checkpoint','exit '+s.name+' ok='+(!s.failed&&s.done)+' failed='+!!s.failed+' skipped='+!!s.skipped+' done='+!!s.done+' stop='+!!window.__bcQuestStop+' reason='+exitReason);if(typeof undo==='function')undo();}}" +
        "(async function(){try{var cfg=window.__bcQuestCfg||{};var st=loadMods();var preApi=st.api||st.fetchApi;if(preApi&&typeof preApi.get==='function'){try{var preRes=await withTimeout(preApi.get({url:'/users/@me'}),10000,'GET /users/@me');if(isBadRestResult(preRes)&&st.fetchApi&&preApi!==st.fetchApi){st.badApi=st.badApi||[];if(st.api&&st.badApi.indexOf(st.api)<0)st.badApi.push(st.api);st.preferFetch=true;st.api=st.fetchApi;post('checkpoint','preflight /users/@me non-REST result, locked fetchApi');}}catch(pe){var ps=pe&&(pe.status!=null?pe.status:pe.statusCode);if(ps===401){post('done','Web session expired — sign in again below.');return;}if(st.fetchApi&&preApi!==st.fetchApi){st.badApi=st.badApi||[];if(st.api&&st.badApi.indexOf(st.api)<0)st.badApi.push(st.api);st.preferFetch=true;st.api=st.fetchApi;post('checkpoint','preflight /users/@me failed ('+describe(pe)+'), locked fetchApi');}else{post('checkpoint','preflight /users/@me non-401 ('+describe(pe)+'), continuing');}}}var found=await collectQuests(st,st.req);post('checkpoint','found quests source='+found.source+' total='+found.stats.total+' enrolled='+found.stats.enrolled+' eligible='+found.stats.eligible+' completed='+found.stats.completed+' expired='+found.stats.expired+' noTask='+found.stats.noTask);if(cfg.autoEnroll){var avail=availableFromList(found.list);post('checkpoint','autoEnroll candidates='+avail.length);for(var j=0;j<avail.length&&!window.__bcQuestStop;j++){var qname=(avail[j].config&&avail[j].config.messages&&(avail[j].config.messages.questName||avail[j].config.messages.quest_name))||avail[j].id;try{post('status','Accepting '+qname+'...');var eRes=await postQuestApi(st,{url:'/quests/'+avail[j].id+'/enroll',body:{location:11,metadata_sealed:null,traffic_metadata_sealed:null}});var er=eRes&&eRes.res;var enr=normRes(er);var eVia=(eRes&&eRes.via)||'?';var eAt=enr.body&&(enr.body.enrolled_at||enr.body.enrolledAt);var eOk=!isBadRestResult(er)&&((typeof enr.status==='number'&&enr.status>=200&&enr.status<300)||!!eAt);post('checkpoint','enroll '+qname+' -> HTTP '+enr.status+' ok='+eOk+' (via='+eVia+')'+(eOk?'':' '+bodySnippet(enr)));if(!eOk){post('quest_error','Enroll not confirmed for '+qname+' (HTTP '+enr.status+', '+bodySnippet(enr)+')');continue;}if(!avail[j].userStatus)avail[j].userStatus={enrolledAt:eAt||new Date().toISOString()};else if(!avail[j].userStatus.enrolledAt)avail[j].userStatus.enrolledAt=eAt||new Date().toISOString();await sleep(1800+Math.random()*2200);}catch(e){var msg=describe(e);post('quest_error','Enroll failed ('+qname+'): '+msg);if(e&&e.status===429)break;if(/captcha/i.test(msg))break;}}found.stats=statsOf(found.list);}var states=activeFromList(found.list).map(toState);if(!states.length){var d=found.stats;post('done','No enrolled Quests found (source='+found.source+', total='+d.total+', enrolled='+d.enrolled+', eligible='+d.eligible+', completed='+d.completed+', expired='+d.expired+', noTask='+d.noTask+'). Accept a Quest below, then tap Run Quests.');return;}post('status',(cfg.simultaneous?'Running '+states.length+' Quest(s) simultaneously':'Running '+states.length+' Quest(s)')+' ('+found.source+')...');var okCount=0,failCount=0,skipCount=0;if(cfg.simultaneous){var runnerTasks=states.map(function(s){return runOne(s,st,cfg).then(function(ok){if(ok)okCount++;else if(s.skipped)skipCount++;else if(s.failed)failCount++;},function(){failCount++;});});if(typeof Promise.allSettled==='function')await Promise.allSettled(runnerTasks);else await Promise.all(runnerTasks);}else{for(var i=0;i<states.length;i++){if(window.__bcQuestStop)break;try{var ok=await runOne(states[i],st,cfg);if(ok)okCount++;else if(states[i].skipped)skipCount++;else if(states[i].failed)failCount++;}catch(_){failCount++;}if(i+1<states.length&&cfg.humanMode!==false&&!window.__bcQuestStop)await sleep(4000+Math.random()*5000);}}var _doneSent=true;var doneMsg=window.__bcQuestStop?'Stopped.':(failCount||skipCount?'Finished: '+okCount+'/'+states.length+' completed'+(skipCount?', '+skipCount+' skipped':'')+(failCount?', '+failCount+' failed':'')+'.':'All queued Quests completed! Claim rewards in Discord.');post('done',doneMsg);}catch(e){post('error',describe(e));}finally{window.__bcQuestRunning=false;if(typeof _doneSent==='undefined')post('checkpoint','runner exited without done event');}})();" +
        "})();true;";

    let questWebLastStartAt = 0;
    function questWebDisplaySec(t, nowMs) {
        if (!t) return 0;
        const target = Number(t.target) || 0;
        const base = Math.max(0, Number(t.progress) || 0);
        if (t.completed) return target > 0 ? target : base;
        if (t.failed || t.skipped || target <= 0) return target > 0 ? Math.min(target, base) : base;
        const dt = Math.max(0, (nowMs - (t.updatedAt || nowMs)) / 1000);
        const isVideo = typeof t.type === "string" && t.type.indexOf("WATCH_VIDEO") === 0;
        const maxLead = isVideo ? 7 : 30;
        const cap = Math.min(Math.max(base, target - 1), base + maxLead);
        return Math.max(base, Math.min(cap, Math.floor(base + dt)));
    }
    function questWebSummary(map) {
        const list = Object.values(map || {});
        if (!list.length) return tr("Starting Web Quest Runner...");
        let done = 0, failed = 0, skipped = 0;
        for (let i = 0; i < list.length; i++) {
            if (list[i].completed) done++;
            else if (list[i].skipped) skipped++;
            else if (list[i].failed) failed++;
        }
        const active = list.length - done - failed - skipped;
        const parts = [];
        if (active > 0) parts.push(tr("Running {count} quest(s)", {count:active}));
        if (done > 0) parts.push(tr("{count} done", {count:done}));
        if (skipped > 0) parts.push(tr("{count} skipped", {count:skipped}));
        if (failed > 0) parts.push(tr("{count} failed", {count:failed}));
        return parts.join(" · ");
    }
    const QUEST_WEB_DARK = {
        header:{flexDirection:"row", alignItems:"center", flexWrap:"wrap", gap:8, paddingHorizontal:12, paddingVertical:10},
        btnSecondary:{minHeight:40, justifyContent:"center", paddingHorizontal:14, paddingVertical:8, borderRadius:18, backgroundColor:"#4e5058"},
        btnPrimary:{minHeight:40, justifyContent:"center", paddingHorizontal:14, paddingVertical:8, borderRadius:18, backgroundColor:"#5865f2"},
        btnDanger:{minHeight:40, justifyContent:"center", paddingHorizontal:14, paddingVertical:8, borderRadius:18, backgroundColor:"#da373c"},
        btnSecondaryText:{color:"#ffffff", fontWeight:"600", fontSize:13},
        statusText:{color:"#b5bac1", fontSize:12, lineHeight:17},
        taskCard:{backgroundColor:"#2b2d31", borderRadius:12, paddingHorizontal:12, paddingVertical:10, gap:4, borderWidth:1, borderColor:"rgba(255,255,255,0.06)"},
        taskTitle:{flex:1, color:"#f2f3f5", fontSize:12, fontWeight:"600"},
        taskNote:{color:"#f23f43", fontSize:12},
        badgeText:{color:"#ffffff", fontSize:12, fontWeight:"700"},
        badgeRunning:{paddingHorizontal:8, paddingVertical:2, borderRadius:10, backgroundColor:"#5865f2"},
        badgeDone:{paddingHorizontal:8, paddingVertical:2, borderRadius:10, backgroundColor:"#23a55a"},
        badgeFailed:{paddingHorizontal:8, paddingVertical:2, borderRadius:10, backgroundColor:"#da373c"},
        unavailable:{color:"#f23f43", fontSize:13, padding:12}
    };
    function QuestWebRunner({onClose}) {
        useLanguage();
        const ui = reviewUI();
        const qs = useThemed("questWeb", c => ({
            header:QUEST_WEB_DARK.header,
            btnSecondary:cloneRecord(QUEST_WEB_DARK.btnSecondary, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || "#4e5058"}),
            btnPrimary:cloneRecord(QUEST_WEB_DARK.btnPrimary, {backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}),
            btnDanger:cloneRecord(QUEST_WEB_DARK.btnDanger, {backgroundColor:c.BACKGROUND_FEEDBACK_CRITICAL || "#da373c"}),
            btnSecondaryText:{color:c.TEXT_STRONG || "#f2f3f5", fontWeight:"600", fontSize:13},
            statusText:cloneRecord(QUEST_WEB_DARK.statusText, {color:c.TEXT_MUTED || "#b5bac1"}),
            taskCard:cloneRecord(QUEST_WEB_DARK.taskCard, {backgroundColor:c.CARD_BACKGROUND_DEFAULT || "#2b2d31", borderColor:c.BORDER_SUBTLE || c.BACKGROUND_MOD_SUBTLE || "rgba(255,255,255,0.06)"}),
            taskTitle:cloneRecord(QUEST_WEB_DARK.taskTitle, {color:c.TEXT_STRONG || "#f2f3f5"}),
            taskNote:cloneRecord(QUEST_WEB_DARK.taskNote, {color:c.TEXT_DANGER || "#f23f43"}),
            badgeText:QUEST_WEB_DARK.badgeText,
            badgeRunning:cloneRecord(QUEST_WEB_DARK.badgeRunning, {backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}),
            badgeDone:QUEST_WEB_DARK.badgeDone,
            badgeFailed:QUEST_WEB_DARK.badgeFailed,
            unavailable:cloneRecord(QUEST_WEB_DARK.unavailable, {color:c.TEXT_DANGER || "#f23f43"})
        }), QUEST_WEB_DARK);
        const webRef = React.useRef(null);
        const runLockRef = React.useRef(false);
        const fetchTimerRef = React.useRef(null);
        const [running, setRunning] = React.useState(false);
        const [tickNow, setTickNow] = React.useState(() => Date.now());
        const [statusText, setStatusText] = React.useState("Sign in to discord.com below, accept any Play, Stream, Activity, or Video Quest, then tap Run Quests.");
        const [webTasks, setWebTasks] = React.useState({});
        React.useEffect(() => {
            if (!running) return;
            setTickNow(Date.now());
            const id = setInterval(() => setTickNow(Date.now()), 1000);
            return () => clearInterval(id);
        }, [running]);
        React.useEffect(() => () => { if (fetchTimerRef.current) clearTimeout(fetchTimerRef.current); }, []);
        const scheduleFetch = () => {
            if (fetchTimerRef.current) clearTimeout(fetchTimerRef.current);
            fetchTimerRef.current = setTimeout(() => { fetchTimerRef.current = null; questsFetch(true); }, 500);
        };
        if (!RN) return null;
        const rawWebView = inspectedExport(8056, "WebView") || inspectedExport(8056, "default");
        const WebView = typeof rawWebView === "function" || (rawWebView && typeof rawWebView === "object" && rawWebView.$$typeof) ? rawWebView : null;
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const Text = inspectedExport(5762, "Text") || RN.Text;
        const webBtn = (label, styleObj, textStyle, onPress) => el(Press, {onPress, hitSlop:{top:4, bottom:4, left:2, right:2}, accessibilityRole:"button", style:styleObj},
            Text ? el(Text, {style:textStyle}, label) : null);
        const onRunToggle = () => {
            if (!webRef.current || typeof webRef.current.injectJavaScript !== "function") return;
            if (running) {
                runLockRef.current = false;
                setRunning(false);
                setStatusText(tr("Stopping Web Quest Runner..."));
                webRef.current.injectJavaScript("window.__bcQuestStop=true;true;");
            } else {
                const nowTs = Date.now();
                if (runLockRef.current || (nowTs - questWebLastStartAt < 2500)) return;
                questWebLastStartAt = nowTs;
                runLockRef.current = true;
                setRunning(true);
                setWebTasks({});
                dlog("I", "quests.web", "starting web runner (sim=" + (!!settings.questsWebSimultaneous) + ", auto=" + (!!settings.questsWebAutoEnroll) + ")");
                setStatusText(tr("Starting Web Quest Runner..."));
                const cfgScript = "window.__bcQuestCfg=" + JSON.stringify({simultaneous:!!settings.questsWebSimultaneous, autoEnroll:!!settings.questsWebAutoEnroll, humanMode:!!settings.questsHumanMode}) + ";";
                webRef.current.injectJavaScript(cfgScript + QUEST_WEB_RUNNER_SCRIPT);
            }
        };
        const onMessage = event => {
            try {
                const msg = JSON.parse(event && event.nativeEvent && event.nativeEvent.data || "{}");
                if (msg.type === "update" && msg.data) {
                    const d = cloneRecord(msg.data, {updatedAt:Date.now()});
                    if (d.id) {
                        setWebTasks(prev => {
                            const next = cloneRecord(prev, {[d.id]:d});
                            const sum = questWebSummary(next);
                            quest.webStatus = sum;
                            setStatusText(sum);
                            return next;
                        });
                    }
                    setTickNow(Date.now());
                    if (d.completed) scheduleFetch();
                } else if (msg.type === "checkpoint") {
                    dlog("I", "quests.web", String(msg.data || ""));
                } else if (msg.type === "status" || msg.type === "done") {
                    const txt = String(msg.data || "");
                    quest.webStatus = txt;
                    setStatusText(txt);
                    if (msg.type === "done") {
                        dlog("I", "quests.web", txt || "done");
                        runLockRef.current = false;
                        setRunning(false);
                        scheduleFetch();
                    } else if (/Running |Accepting |opaque|video-progress|heartbeat|0s credited|skipped|failed|fallback/i.test(txt)) {
                        dlog("I", "quests.web", txt);
                    }
                } else if (msg.type === "quest_error") {
                    const txt = tr("Web Runner: {problem}", {problem:String(msg.data || "")});
                    dlog("E", "quests.web", String(msg.data || "unknown"));
                    quest.webStatus = txt;
                    setStatusText(txt);
                } else if (msg.type === "error") {
                    const txt = tr("Web Runner: {problem}", {problem:String(msg.data || "")});
                    dlog("E", "quests.web", String(msg.data || "unknown"));
                    quest.webStatus = txt;
                    setStatusText(txt);
                    runLockRef.current = false;
                    setRunning(false);
                }
            } catch (_) { void _; }
        };
        const taskList = Object.values(webTasks).slice(0, 4);
        const onPrimaryText = {color:"#ffffff", fontWeight:"600", fontSize:13};
        return el(RN.View, {style:{flex:1}},
            el(RN.View, {style:qs.header},
                webBtn(tr("Back"), qs.btnSecondary, qs.btnSecondaryText, onClose),
                webBtn(tr(running ? "Stop" : "Run Quests"), running ? qs.btnDanger : qs.btnPrimary, onPrimaryText, onRunToggle),
                webBtn(tr("Reload"), qs.btnSecondary, qs.btnSecondaryText, () => { runLockRef.current = false; setRunning(false); setWebTasks({}); setStatusText(tr("Reloading discord.com...")); if (webRef.current && typeof webRef.current.reload === "function") webRef.current.reload(); })),
            el(RN.View, {style:{paddingHorizontal:12, paddingBottom:10, gap:8}},
                Text ? el(Text, {style:qs.statusText}, statusText) : null,
                taskList.length ? el(RN.View, {style:{gap:8}}, taskList.map(t => {
                    const stState = t.completed ? "done" : (t.skipped ? "skipped" : (t.failed ? "failed" : "running"));
                    const badgeStyle = stState === "done" ? qs.badgeDone : (stState === "failed" ? qs.badgeFailed : qs.badgeRunning);
                    const badgeLabel = stState === "done" ? tr("Done") : (stState === "skipped" ? tr("Skipped") : (stState === "failed" ? tr("Failed") : tr("Running")));
                    const shown = questWebDisplaySec(t, tickNow);
                    return el(RN.View, {key:t.id, style:qs.taskCard},
                        el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between", flexWrap:"wrap", gap:6}},
                            el(RN.Text, {numberOfLines:2, style:qs.taskTitle}, t.name + " · " + questFormatSec(shown) + " / " + questFormatSec(t.target)),
                            el(RN.View, {style:badgeStyle},
                                el(RN.Text, {style:qs.badgeText}, badgeLabel))),
                        (t.failed || t.skipped) && t.note ? el(RN.Text, {numberOfLines:2, style:qs.taskNote}, String(t.note)) : null,
                        el(BettercordProgress, {value:t.target > 0 ? Math.min(1, shown / t.target) : 0}));
                })) : null),
            WebView ? el(WebView, {
                ref:webRef,
                source:{uri:"https://discord.com/quest-home"},
                style:{flex:1},
                containerStyle:{flex:1},
                userAgent:QUEST_WEB_UA,
                injectedJavaScriptBeforeContentLoaded:QUEST_WEB_PRELOAD,
                javaScriptEnabled:true,
                domStorageEnabled:true,
                sharedCookiesEnabled:true,
                thirdPartyCookiesEnabled:true,
                scalesPageToFit:true,
                originWhitelist:["https://*", "about:*", "data:*", "blob:*"],
                onMessage,
                onHttpError:ev => { const code = ev && ev.nativeEvent && ev.nativeEvent.statusCode; if (code && code >= 400) { setRunning(false); setStatusText(tr("Web Quest Runner HTTP {code} — tap Reload.", {code})); } },
                onRenderProcessGone:() => { setRunning(false); setStatusText(tr("WebView restarted — tap Reload to continue.")); },
                onError:() => { setRunning(false); setStatusText(tr("Could not load discord.com.")); }
            }) : (Text ? el(Text, {style:qs.unavailable}, tr("Android WebView is unavailable on this device.")) : null));
    }

    // Settings page: Quest Studio v2 — live Quest queue, reward claim, priority, and task toggles.
    function QuestSettings() {
        // Every status change (start, finish, error) already notifies "quests"; no 5-second redraw timer.
        useSettings("quests");
        useLanguage();
        const ui = reviewUI();
        const [webOpen, setWebOpen] = React.useState(false);
        const [qTab, setQTab] = React.useState("quests");
        const [qFilter, setQFilter] = React.useState("all");
        const [enrollingBatch, setEnrollingBatch] = React.useState(false);
        const [claimingBatch, setClaimingBatch] = React.useState(false);
        const [minDraft, setMinDraft] = React.useState(String(settings.questsHumanBreakMinSec || 20));
        const [maxDraft, setMaxDraft] = React.useState(String(settings.questsHumanBreakMaxSec || 60));
        React.useEffect(() => {
            setMinDraft(String(settings.questsHumanBreakMinSec || 20));
            setMaxDraft(String(settings.questsHumanBreakMaxSec || 60));
        }, [settings.questsHumanBreakMinSec, settings.questsHumanBreakMaxSec]);
        React.useEffect(() => {
            const s = questStore();
            if (!s || questEntries(s).length === 0) questsFetch(false);
        }, []);
        if (webOpen) return el(QuestWebRunner, {onClose:() => setWebOpen(false)});
        if (!RN) return null;
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Row = ui.TableRow, on = enabled("quests");
        const toggle = (key, label, subLabel, icon) => switchRow(Switch, key, label, subLabel, icon);
        const store = questStore(), now = Date.now(), items = [];
        const skippedSet = new Set((settings.questsSkippedIds || "").split(",").map(s => s.trim()).filter(Boolean));
        for (const q of questEntries(store)) {
            if (!q || !q.id || !q.config) continue;
            const exp = questTime(q.config.expiresAt);
            if (exp <= now) continue;
            items.push(q);
        }
        const unenrolled = items.filter(q => !(q.userStatus && q.userStatus.enrolledAt) && !(q.userStatus && q.userStatus.completedAt));
        const eligUnenrolled = unenrolled.filter(q => !!questTask(q));
        const claimable = items.filter(q => q.userStatus && q.userStatus.completedAt && !q.userStatus.claimedAt);
        const questRank = q => {
            const st = q.userStatus || {};
            if (st.claimedAt) return 4;
            if (st.completedAt) return 0;
            if (skippedSet.has(q.id)) return 3;
            return questTask(q) ? 1 : 2;
        };
        items.sort((a, b) => questRank(a) - questRank(b));
        const shownItems = items.filter(item => {
            const st = item.userStatus || {}, skipped = skippedSet.has(item.id), task = questTask(item);
            if (qFilter === "active") return !st.completedAt && !skipped && !!task;
            if (qFilter === "unaccepted") return !st.enrolledAt && !st.completedAt;
            if (qFilter === "claimable") return !!st.completedAt && !st.claimedAt;
            if (qFilter === "skipped") return skipped;
            return true;
        });
        const onBreak = quest.breakUntil > Date.now();
        const bounds = questBreakBounds();
        const rem = onBreak ? Math.max(1, Math.ceil((quest.breakUntil - Date.now()) / 1000)) : 0;
        const doRefreshQuests = () => {
            if (quest.fetching) return;
            reviewToast(ui, tr("Refreshing Quests\u2026"), bcIcon(13933, "RefreshIcon"));
            Promise.resolve(questsFetch(true)).then(() => {
                const s = questStore(), n = questEntries(s).length;
                reviewToast(ui, tr("Loaded {n} active Quests", {n}), bcIcon(7683, "CircleCheckIcon"));
            }).catch(() => {});
        };
        const doToggleBreak = () => {
            if (!on || (!onBreak && !settings.questsHumanMode)) return;
            if (onBreak) {
                questEndBreak(true);
                reviewToast(ui, tr("Resumed Quests"), bcIcon(7966, "PlayIcon"));
            } else {
                const ms = questStartBreak();
                reviewToast(ui, tr("Taking a human break ({s}s)", {s:Math.ceil(ms / 1000)}), bcIcon(8931, "PauseIcon"));
            }
        };
        const runBatchEnroll = async list => {
            if (!list.length || enrollingBatch) return;
            setEnrollingBatch(true);
            reviewToast(ui, tr("Accepting {n} Quests...", {n:list.length}), bcIcon(14656, "QuestsIcon"));
            let accepted = 0, stoppedReason = "";
            for (let i = 0; i < list.length; i++) {
                try {
                    const res = await questEnroll(list[i], {manual:true, showToast:false});
                    if (res && res.ok) accepted++;
                    else if (res && res.captchaRequired) { stoppedReason = tr("CAPTCHA verification needed in Discord Quests tab."); break; }
                    else if (res && res.statusCode === 429) { stoppedReason = tr("Rate limited by Discord \u2014 paused batch."); break; }
                } catch (_) { void _; }
                if (i + 1 < list.length) await questSleep(settings.questsHumanMode ? questHumanMs(1200, 2200) : 900);
            }
            setEnrollingBatch(false);
            if (stoppedReason) reviewToast(ui, tr("Accepted {done}/{total} \u00b7 {reason}", {done:accepted, total:list.length, reason:stoppedReason}), bcIcon(8104, "WarningIcon"));
            else reviewToast(ui, tr("Accepted {done} of {total} Quests", {done:accepted, total:list.length}), bcIcon(7683, "CircleCheckIcon"));
        };
        const describeUntasked = q => {
            const cfg = q && q.config, tasks = cfg && (cfg.taskConfigV2 || cfg.taskConfig), all = tasks && tasks.tasks;
            if (!all || typeof all !== "object") return tr("Stream / unsupported");
            if ((all[QUEST_PLAY_TASK] && Number(all[QUEST_PLAY_TASK].target) > 0) ||
                (all.PLAY_ON_DESKTOP_V2 && Number(all.PLAY_ON_DESKTOP_V2.target) > 0)) {
                return tr("Play \u00b7 Enable Play Quests or Web Runner");
            }
            if ((all.STREAM_ON_DESKTOP && Number(all.STREAM_ON_DESKTOP.target) > 0) ||
                (all.STREAM_ON_DESKTOP_V2 && Number(all.STREAM_ON_DESKTOP_V2.target) > 0)) {
                return tr("Stream \u00b7 Desktop only (use Web Runner)");
            }
            if (all[QUEST_ACTIVITY_TASK] && Number(all[QUEST_ACTIVITY_TASK].target) > 0) return tr("Activity \u00b7 Enable Activity Quests or Web Runner");
            return tr("Stream \u00b7 Desktop only");
        };
        const questsTabBody = [
            el(Group, {key:"master"},
                toggle("quests", "Enable Complete Quests automatically", "Automatically enrolls and completes eligible Quests in the background.", rowIcon(14656, "QuestsIcon"))),
            items.length ? bettercordSegmented({key:"q-filter", value:qFilter, onChange:setQFilter, items:[
                {value:"all", label:tr("All ({n})", {n:items.length})},
                {value:"active", label:tr("Runnable")},
                {value:"unaccepted", label:tr("New ({n})", {n:unenrolled.length})},
                {value:"claimable", label:tr("Claim ({n})", {n:claimable.length})},
                {value:"skipped", label:tr("Skipped ({n})", {n:skippedSet.size})}
            ]}) : null,
            el(Group, {key:"live", title:tr("Available Quests ({n})", {n:shownItems.length})},
                Row && shownItems.length ? shownItems.map(item => {
                    const task = questTask(item), skipped = skippedSet.has(item.id);
                    const enrolled = !!(item.userStatus && item.userStatus.enrolledAt);
                    const done = !!(item.userStatus && item.userStatus.completedAt);
                    const claimed = !!(item.userStatus && item.userStatus.claimedAt);
                    const cur = task ? questProgress(item, task.type) : 0;
                    const pct = task && task.target > 0 && cur > 0 ? Math.min(99, Math.round(cur / task.target * 100)) : 0;
                    const reward = questRewardLabel(item), left = questTimeLeft(item.config && item.config.expiresAt);
                    const stateTag = claimed ? tr("Claimed") : done ? tr("Ready to claim") : skipped ? tr("Skipped") :
                        task ? ((!enrolled ? tr("Not accepted") + " \u00b7 " : "") + questFormatSec(cur) + " / " + questFormatSec(task.target) + (pct > 0 ? " \u00b7 " + pct + "%" : "") + " (" + task.kind + ")") : describeUntasked(item);
                    return el(Row, {key:"q:" + item.id, label:questName(item), subLabel:reward + (left ? " \u00b7 " + left : "") + " \u00b7 " + stateTag,
                        icon:rowIcon(done ? 7683 : 14656, done ? "CircleCheckIcon" : "QuestsIcon"), arrow:true,
                        onPress:() => questItemMenu(item, task, skipped, () => setWebOpen(true))});
                }) : (Row ? el(Row, {key:"q-empty", label:tr(items.length ? "No Quests match this filter" : "No active Quests loaded"),
                    subLabel:tr(items.length ? "Switch filter tabs above to view other Quests." : "Tap Refresh above to fetch Discord's latest Quests."),
                    icon:rowIcon(14656, "QuestsIcon")}) : null),
                (Row && eligUnenrolled.length > 0) ? el(Row, {key:"q-enroll-elig", label:tr("Accept all available Quests ({n})", {n:eligUnenrolled.length}),
                    subLabel:tr("Enrolls in {n} runnable Quest(s) sequentially with rate-limit safety.", {n:eligUnenrolled.length}), icon:rowIcon(7683, "CircleCheckIcon"),
                    disabled:enrollingBatch, onPress:() => runBatchEnroll(eligUnenrolled)}) : null,
                (Row && unenrolled.length > eligUnenrolled.length) ? el(Row, {key:"q-enroll-all", label:tr("Accept all incl. Stream/Other ({n})", {n:unenrolled.length}),
                    subLabel:tr("Also accepts Quests whose task type is currently off or for Web Runner.", {n:unenrolled.length}), icon:rowIcon(7683, "CircleCheckIcon"),
                    disabled:enrollingBatch, onPress:() => runBatchEnroll(unenrolled)}) : null,
                (Row && claimable.length > 0) ? el(Row, {key:"q-claim-all", label:tr("Claim all ready rewards ({n})", {n:claimable.length}),
                    subLabel:tr("Attempts to claim rewards for all completed Quests.", {n:claimable.length}), icon:rowIcon(12617, "GiftIcon"),
                    disabled:claimingBatch, onPress:async () => {
                        if (claimingBatch) return;
                        setClaimingBatch(true);
                        const claim = inspectedExport(9738, "claimQuestReward");
                        let claimed = 0;
                        for (let i = 0; i < claimable.length; i++) {
                            try { if (typeof claim === "function") { await Promise.resolve(claim(claimable[i].id, 0, QUEST_HOME_MOBILE)); claimed++; } } catch (_) { void _; }
                            if (i + 1 < claimable.length) await questSleep(questClaimDelayMs(900, 1900, 900));
                        }
                        setClaimingBatch(false);
                        questsFetch(true);
                        reviewToast(ui, tr("Claimed {done} of {total} rewards", {done:claimed, total:claimable.length}), bcIcon(claimed ? 7683 : 8104, claimed ? "CircleCheckIcon" : "WarningIcon"));
                    }}) : null,
                (Row && skippedSet.size > 0) ? el(Row, {key:"q-unskip", label:tr("Restore skipped Quests ({n})", {n:skippedSet.size}),
                    subLabel:tr("Clears your skipped Quest list so they can run again."), icon:rowIcon(13933, "RefreshIcon"),
                    onPress:() => { setSetting("questsSkippedIds", ""); questsSchedule(400); reviewToast(ui, "Skipped Quests restored", bcIcon(7683, "CircleCheckIcon")); }}) : null,
                Row ? el(Row, {key:"q-ref", label:quest.fetching ? tr("Refreshing Quests\u2026") : tr("Refresh Quests list"),
                    subLabel:tr("Fetches active Quests from Discord."), icon:rowIcon(13933, "RefreshIcon"),
                    disabled:quest.fetching, onPress:doRefreshQuests}) : null)
        ].filter(Boolean);
        const pacingHint = settings.questsHumanPacing === "cautious" ? tr("Cautious: 9.5\u201315s intervals") :
            settings.questsHumanPacing === "brisk" ? tr("Brisk: 4.5\u20137.5s intervals") : tr("Balanced: 7\u201312s natural mobile pacing");
        const humanTabBody = [
            el(Group, {key:"human", title:tr("Human Mode & Anti-Detection")},
                toggle("questsHumanMode", "Human-like behavior", "Randomizes video/heartbeat timing, adds natural micro-pauses, and takes randomized breaks.", rowIcon(18032, "SparklesIcon")),
                Row ? el(Row, {
                    key:"q-break-btn",
                    label:onBreak ? tr("Resume from human break") : tr("Take a human break now"),
                    subLabel:onBreak
                        ? tr("Paused for ~{t} to look human. Tap to resume now.", {t:questFormatSec(rem)})
                        : tr("Stops active beats cleanly and pauses for a random {min}\u2013{max}s window.", {min:bounds[0], max:bounds[1]}),
                    icon:rowIcon(onBreak ? 7966 : 8931, onBreak ? "PlayIcon" : "PauseIcon"),
                    disabled:!on || (!onBreak && !settings.questsHumanMode),
                    onPress:doToggleBreak
                }) : null),
            el(Group, {key:"human-timing", title:tr("Break & Heartbeat Pacing")},
                el(RN.View, {key:"hbreak-seg-box", style:{padding:12, gap:8}},
                    groupTitle("hbreak-lbl", "Break duration (randomized range)"),
                    bettercordSegmented({key:"hbreak-seg", value:settings.questsHumanBreakPreset || "short", disabled:!on || !settings.questsHumanMode,
                        onChange:v => setSetting("questsHumanBreakPreset", v),
                        items:[["short", tr("15\u201345s")], ["medium", tr("1\u20133m")], ["long", tr("3\u20138m")], ["custom", tr("Custom")]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                (settings.questsHumanMode && settings.questsHumanBreakPreset === "custom") ? el(RN.View, {key:"hcustom", style:{paddingHorizontal:12, paddingBottom:10, gap:8}},
                    ui.TextInput ? el(ui.TextInput, {key:"hmin", value:minDraft, onChange:t => setMinDraft(String(t || "").replace(/[^\d]/g, "")), keyboardType:"numeric", placeholder:tr("Min seconds (e.g. 20)"), maxLength:4}) :
                        el(RN.TextInput, {key:"hmin", value:minDraft, onChangeText:t => setMinDraft(String(t || "").replace(/[^\d]/g, "")), keyboardType:"numeric", placeholder:tr("Min seconds (e.g. 20)"), maxLength:4, style:{fontSize:16, padding:10, color:"#f2f3f5"}}),
                    ui.TextInput ? el(ui.TextInput, {key:"hmax", value:maxDraft, onChange:t => setMaxDraft(String(t || "").replace(/[^\d]/g, "")), keyboardType:"numeric", placeholder:tr("Max seconds (e.g. 60)"), maxLength:4}) :
                        el(RN.TextInput, {key:"hmax", value:maxDraft, onChangeText:t => setMaxDraft(String(t || "").replace(/[^\d]/g, "")), keyboardType:"numeric", placeholder:tr("Max seconds (e.g. 60)"), maxLength:4, style:{fontSize:16, padding:10, color:"#f2f3f5"}}),
                    el(Press, {key:"happly", onPress:() => {
                        const lo = Math.max(5, Math.min(1800, Math.floor(Number(minDraft) || 20)));
                        const hi = Math.max(lo + 5, Math.min(3600, Math.floor(Number(maxDraft) || 60)));
                        setMinDraft(String(lo)); setMaxDraft(String(hi));
                        setSetting("questsHumanBreakMinSec", lo); setSetting("questsHumanBreakMaxSec", hi);
                        reviewToast(ui, tr("Break range set to {min}\u2013{max}s", {min:lo, max:hi}), bcIcon(7683, "CircleCheckIcon"));
                    }, style:{alignItems:"center", paddingVertical:9, borderRadius:10, backgroundColor:"#5865F2"}},
                        el(RN.Text, {style:{color:"#fff", fontSize:12, fontWeight:"700"}}, tr("Apply custom range ({min}\u2013{max}s)", {min:questBreakBounds()[0], max:questBreakBounds()[1]})))) : null,
                el(RN.View, {key:"hfreq-seg-box", style:{padding:12, gap:8}},
                    groupTitle("hfreq-lbl", "Break frequency"),
                    bettercordSegmented({key:"hfreq-seg", value:settings.questsHumanBreakEvery || "normal", disabled:!on || !settings.questsHumanMode,
                        onChange:v => setSetting("questsHumanBreakEvery", v),
                        items:[["frequent", tr("Every 1\u20132")], ["normal", tr("Every 2\u20133")], ["rare", tr("Every 3\u20135")]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                el(RN.View, {key:"hpacing-seg-box", style:{padding:12, gap:8}},
                    groupTitle("hpacing-lbl", "Heartbeat & poll pacing"),
                    bettercordSegmented({key:"hpacing-seg", value:settings.questsHumanPacing || "balanced", disabled:!on || !settings.questsHumanMode,
                        onChange:v => setSetting("questsHumanPacing", v),
                        items:[["cautious", tr("Cautious")], ["balanced", tr("Balanced")], ["brisk", tr("Brisk")]].map(([v, lbl]) => ({value:v, label:lbl}))}),
                    el(RN.Text, {style:{color:"#949ba4", fontSize:12}}, pacingHint)))
        ].filter(Boolean);
        const runnerTabBody = [
            el(Group, {key:"webrunner", title:tr("Web Quest Runner (Safe \u2014 No Logout)")},
                Row ? el(Row, {key:"q-web", label:tr("Open Web Quest Runner"),
                    subLabel:quest.webStatus || tr("Completes Play, Stream, Activity & Video Quests in an isolated discord.com web session so your app login stays safe."),
                    icon:rowIcon(7924, "GameControllerIcon"), arrow:true, onPress:() => setWebOpen(true)}) : null,
                toggle("questsWebSimultaneous", "Run Web Quests simultaneously", "Completes all enrolled Quests at once inside the Web Quest Runner.", rowIcon(12323, "SpeedometerIcon")),
                toggle("questsWebAutoEnroll", "Auto-accept inside Web Runner", "Automatically accepts available Quests before running them in the Web Quest Runner.", rowIcon(7683, "CircleCheckIcon"))),
            el(Group, {key:"types", title:tr("Quests to complete")},
                Row ? el(Row, {
                    key:"q-safemode",
                    label:(settings.questsSafeMode !== false ? "\u2713 " : "") + tr("Safe Mode (Zero Logout Risk)"),
                    subLabel:tr(settings.questsSafeMode !== false
                        ? "ON \u2014 Blocks desktop-spoof Play & non-mobile Activity requests so Discord won't log you out (#45). Tap to toggle."
                        : "OFF \u2014 Allows risky desktop spoofing on your mobile token. Expect automatic logouts; tap to re-enable Safe Mode."),
                    icon:rowIcon(10895, "ShieldIcon"),
                    onPress:() => {
                        haptic("SELECTION");
                        if (settings.questsSafeMode !== false) {
                            confirmAction(
                                "Disable Quest Safe Mode?",
                                "Play Quests and non-mobile Activity Quests spoof Windows desktop headers on your mobile token and often trigger an immediate Discord logout (#45). Use Web Quest Runner above instead unless you accept the logout risk.",
                                "Disable Safe Mode",
                                () => { setSetting("questsSafeMode", false); }
                            );
                        } else {
                            setSetting("questsSafeMode", true);
                            reviewToast(ui, tr("Quest Safe Mode enabled"), bcIcon(7683, "CircleCheckIcon"));
                        }
                    }
                }) : null,
                toggle("questsVideo", "Video Quests", "Reported as watched at normal speed using your mobile session (safe, no desktop spoof).", rowIcon(10963, "VideoIcon")),
                toggle("questsPlay", "Play Quests (Desktop Only — Blocked)",
                    "Filtered out on mobile: Discord rejects mobile Play heartbeats with 401/40001 and revokes your login token. Use official Discord Desktop.",
                    rowIcon(7924, "GameControllerIcon")),
                toggle("questsActivity", "Activity Quests (Mobile Safe Only)",
                    "Runs mobile-eligible Activity Quests safely in-app (desktop-only Activity is filtered out to prevent logouts).",
                    rowIcon(10892, "MagicWandIcon"))),
            el(Group, {key:"enroll", title:tr("Queue & Automation")},
                el(RN.View, {key:"prio-seg-box", style:{padding:12, gap:8}},
                    groupTitle("prio-lbl", "Queue priority"),
                    bettercordSegmented({key:"prio-seg", value:settings.questsPriority || "expiring", disabled:!on,
                        onChange:v => setSetting("questsPriority", v),
                        items:[["expiring", tr("Expiring")], ["fastest", tr("Fastest")], ["rewards", tr("Orbs first")]].map(([v, lbl]) => ({value:v, label:lbl}))})),
                toggle("questsEnroll", "Accept new Quests", "Accepts new Quests for you, one at a time.", rowIcon(7683, "CircleCheckIcon")),
                settings.questsEnroll ? el(RN.View, {key:"escope-seg-box", style:{padding:12, gap:8}},
                    groupTitle("escope-lbl", "Auto-accept scope"),
                    bettercordSegmented({key:"escope-seg", value:settings.questsEnrollScope || "eligible", disabled:!on || !settings.questsEnroll,
                        onChange:v => setSetting("questsEnrollScope", v),
                        items:[["eligible", tr("Eligible only")], ["all", tr("All Quests")]].map(([v, lbl]) => ({value:v, label:lbl}))})) : null,
                toggle("questsAutoClaim", "Auto-claim finished Orbs", "Automatically claims Orb rewards when a Quest finishes (skips Quests requiring CAPTCHA).", rowIcon(12617, "GiftIcon")),
                toggle("questsNotifyDone", "Toast when Quest finishes", "Shows an in-app toast when a Quest completes.", rowIcon(9269, "BellIcon"))),
            resetFeatureRow(ui, {questsSafeMode:true, questsVideo:true, questsPlay:false, questsActivity:false, questsEnroll:true, questsEnrollScope:"eligible", questsAutoClaim:false, questsPriority:"expiring", questsNotifyDone:true, questsSkippedIds:"", questsWebSimultaneous:true, questsWebAutoEnroll:false, questsHumanMode:true, questsHumanBreakPreset:"short", questsHumanBreakMinSec:20, questsHumanBreakMaxSec:60, questsHumanBreakEvery:"normal", questsHumanPacing:"balanced"})
        ].filter(Boolean);
        const groups = [
            riskCard("risk", "Auto-completes Quests in the background using desktop heartbeats. Discord may pause Quests or restrict accounts that automate them."),
            on ? statusCard("status", questStatusText(), {title:questStatusTitle(), IconComponent:bcIcon(quest.error ? 13482 : quest.running ? 12198 : 14656,
                quest.error ? "ChatWarningIcon" : quest.running ? "TimerIcon" : "QuestsIcon"),
                footer:questShare() != null ? el(BettercordProgress, {key:"progress:" + quest.running.id, value:questShare()}) : null}) : offCard("status", bcIcon(14656, "QuestsIcon"), "quests"),
            el(RN.View, {key:"q-quick-bar", style:{flexDirection:"row", gap:8, paddingHorizontal:12, paddingBottom:8}},
                el(Press, {key:"qq-ref", onPress:doRefreshQuests, disabled:quest.fetching,
                    style:{flex:1, alignItems:"center", paddingVertical:8, borderRadius:10, backgroundColor:"rgba(255,255,255,0.07)", opacity:quest.fetching ? 0.5 : 1}},
                    el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"700"}}, quest.fetching ? tr("Refreshing\u2026") : tr("Refresh"))),
                el(Press, {key:"qq-web", onPress:() => setWebOpen(true),
                    style:{flex:1, alignItems:"center", paddingVertical:8, borderRadius:10, backgroundColor:"rgba(88,101,242,0.22)", borderWidth:1, borderColor:"#5865F2"}},
                    el(RN.Text, {style:{color:"#c9cdfb", fontSize:12, fontWeight:"700"}}, tr("Web Runner"))),
                el(Press, {key:"qq-brk", onPress:doToggleBreak, disabled:!on || (!onBreak && !settings.questsHumanMode),
                    style:{flex:1, alignItems:"center", paddingVertical:8, borderRadius:10, backgroundColor:onBreak ? "rgba(35,165,90,0.2)" : "rgba(240,178,50,0.16)", opacity:(!on || (!onBreak && !settings.questsHumanMode)) ? 0.45 : 1}},
                    el(RN.Text, {style:{color:onBreak ? "#45d483" : "#f0b232", fontSize:12, fontWeight:"700"}}, onBreak ? tr("Resume") : tr("Take Break")))),
            el(RN.View, {key:"q-tab-wrap", style:{paddingHorizontal:12, paddingBottom:6}},
                bettercordSegmented({key:"q-tabs", value:qTab, onChange:setQTab, items:[
                    {value:"quests", label:tr("Quests ({n})", {n:items.length})},
                    {value:"human", label:tr("Human Mode")},
                    {value:"runner", label:tr("Runner & Safety")}
                ]})),
            ...(qTab === "quests" ? questsTabBody : qTab === "human" ? humanTabBody : runnerTabBody),
            footnote("note", "Use the Web Quest Runner for Play, Stream, and Activity Quests to avoid desktop-spoof logouts. Tap any Quest to prioritize, skip, or claim its reward.")];
        return settingsBody(ui, groups);
    }
    // Badge Completer (#81): Game Time (hours played), Game Variety (unique games played) and Account Age (years active).
    // Discord counts Game Time and Game Variety only from what its desktop app reports about detected games, so this
    // plays one real, detectable game at a time the way Discord for Windows does when it sees the game running:
    // - the running game goes into RunningGameStore's RUNNING_GAMES_CHANGE and LocalActivityStore (10974), so your
    //   profile shows the real game with its own art (the application ID is Discord's, from the detectable list);
    // - the analytics Discord's badge progress is built from: launch_game when it starts, and running_game_heartbeat
    //   (initial, every 5 minutes like desktop's RunningGameHeartbeatManager, and a final one when it stops), sent to
    //   /science with your analytics token and desktop's super properties;
    // - POST /activities (ActivityTrackingStore 14038 -> 10668) with desktop's exact body, which adds the play time to
    //   your game stats. Play time is only counted while "Use data to personalize my Discord experience" is on.
    // Account Age only depends on when the account was made, so there's nothing to report for it; it's shown as progress.
    const BADGE_HEARTBEAT_MS = 5 * 60 * 1000, BADGE_ACTIVITY_MS = 30 * 60 * 1000, BADGE_MAX_DURATION_MS = 35 * 60 * 1000;
    const BADGE_PID = 9480, BADGES_MAX_PLAYED = 2000, BADGE_CATALOG_TTL_MS = 12 * 3600 * 1000;
    // Discord's top tiers: 100 unique games and 5,0 hours. Add hours now sends at most BADGE_GRANT_MAX hours a day.
    const BADGE_VARIETY_TOP = 100, BADGE_TIME_TOP = 5000, BADGE_GRANT_MAX = 500, BADGE_GRANT_BATCH = 8, BADGE_GRANT_COOLDOWN_MS = 24 * 3600 * 1000;
    // Verified detectable PC games from Discord's own list (/games/detectable): application ID, name, the Windows
    // executable desktop reports (last two parts, lowercase), the store it comes from and Discord's icon hash. Used
    // until the full list loads, and if it can't.
    const BADGE_FALLBACK_GAMES = [
        ["1402418491272986635","Minecraft","content/minecraft.exe","microsoft","166fbad351ecdd02d11a3b464748f66b"],
        ["1158877933042143272","Counter-Strike 2","win64/cs2.exe","steam","558f5a26ecb3b17c3dea3d15c1df537a"],
        ["1402418696126992445","League of Legends","lolth/lolex.exe","epic","7c99428541032ac02ec6981d88b78fb7"],
        ["700136079562375258","VALORANT","win64/valorant-win64-shipping.exe","epic","11f81959f4fdd76ca6c39c59eac256c1"],
        ["363445589247131668","ROBLOX","roblox.exe","","f2b60e350a2097289b3b0b877495e55f"],
        ["1402418703554842694","Fortnite","fortniteclient-win64-shipping.exe","epic","c1864b38910c209afd5bf6423b672022"],
        ["542075586886107149","Apex Legends","apex legends/r5apex.exe","steam","91fac0600c5b6527c1aea95a93c6a8e0"],
        ["1402418344912752671","Terraria","terraria/terraria.exe","steam","4c3c185abc0dfb4cb1ec5612de4d7366"],
        ["359509387670192128","Stardew Valley","stardew valley/stardew valley.exe","steam","1e84012079d438b46bbb3c3bf2a409bb"],
        ["1402418436809953330","ELDEN RING","game/eldenring.exe","steam","28c674e1de18e7a100a44559d64a55b8"],
        ["356875988589740042","Dota 2","dota2.exe","steam","6b4b3fa4c83555d3008de69d33a60588"],
        ["356877880938070016","Rocket League","rocketleague.exe","steam","a74899a5190c48a3e6ce9f8d2eaff348"],
        ["356875221078245376","Overwatch","overwatch.exe","battlenet","a60bb76ba4d4acafbd4cb9aad6e61739"],
        ["1402418594532298837","Rust","rust/rustclient.exe","steam","9ab7e18473429b016307b867e6c924a4"],
        ["356879032584896512","Garry's Mod","bin/gmad.exe","steam","ade1008d735a1a134693b15ce02d79a8"],
        ["356888577310851072","Team Fortress 2","hl2.exe","steam","f903d1168b9f975761f53b91e1a20b26"],
        ["1402418586244612216","Warframe","warframe.exe","steam","c78e17a5f91ac21d0c807b0c5f7d00a7"],
        ["356954277803065354","Left 4 Dead 2","bin/l4d2_workshop_manager.exe","steam","0a542ebb0544c5427f24deb3c67fcc99"],
        ["363431029484027904","Hollow Knight","hollow_knight.exe","steam","b7f2b032a4f5f84e9520dff2f3fe27bb"],
        ["1402418342127472751","Hades","hades.exe","epic","88f408a5a858b71d27091722deedb256"],
        ["1402416901551816837","Celeste","celeste.exe","steam","59b1eb2e473f6ab7a68d3f593565b190"],
        ["787443973538971748","Cyberpunk 2077","x64/cyberpunk2077.exe","epic","023b9ec72cd60e31e25bca878c77984a"],
        ["356888453796986880","Path of Exile","path of exile taiwan/pathofexile.exe","epic","1f162572c3123655e42c615b18074ff3"],
        ["357607133254254632","Dead by Daylight","deadbydaylight-egs-shipping.exe","epic","10e00dd3d2a7677eed99edb506d21c15"],
        ["358422126602223616","Factorio","factorio.exe","steam","7624a1d91d9828ed2f2dc3510bbe09e6"],
        ["1402418337052622949","Subnautica","subnautica.exe","epic","a6af0d56d783dbb61028759bdcaf3886"],
        ["363413465584500737","RimWorld","rimworld914win.exe","epic","861d3eae85e0c0536588aeef94d9d5b8"],
        ["1402418440685486130","Among Us","among us - copy/among us.exe","epic","e6cf30ebdaf6e657f636f391b29f06f8"],
        ["1402418103702524046","Phasmophobia","phasmophobia/phasmophobia.exe","steam","5264f0edf1f23be2f7e85b213e24a60e"],
        ["1167674267748540516","Lethal Company","lethal company/lethal company.exe","steam","4f1ee29121b9a0f4dfcc4ce6bb9bd5af"],
        ["1124358970618953818","Valheim","valheim/valheim.exe","steam","93ac3b8489a031b721995a99102c73f1"],
        ["1197827812623650866","Palworld","win64/palworld-win64-shipping.exe","steam","f2039761488809de552d44ebc6739ffe"],
        ["428054228511227914","Deep Rock Galactic","fsd-win64-shipping.exe","steam","f2eb28103bedcfe67bb4d2da6ff663b9"],
        ["1402418087793528862","Risk of Rain 2","risk of rain 2/risk of rain 2.exe","epic","b838c4c744b9cb9f8dd4c8afb82b085f"],
        ["363409849859571722","UNDERTALE","undertale.exe","steam","99ec17659fe44ba31ab007b85fd2454c"],
        ["359508941782122496","Portal 2","portal2.exe","steam","80c416fd6e0d3104e5eab72f9077d72d"],
        ["1402416959819350078","Satisfactory","win64/factorygame-win64-shipping.exe","epic","7d9c387b1cb5fb7d7efd6d6e4243924c"],
        ["443159611479031808","No Man's Sky","nms.exe","steam","a13ad44b102c5bb9ec91a72ec9c93099"],
        ["1402418082366095493","Sea of Thieves","content/seaofthieves.exe","","1a71e40399e3d8b311b9455dd8ca28d9"],
        ["372438022647578634","Destiny 2","destiny2.exe","epic","876323877dd2f3e3fdfc1637a30eb356"],
        ["1402418648332898466","Red Dead Redemption 2","red dead redemption 2/rdr2.exe","steam","86479a5f873535f5b432c738a0bb400c"],
        ["359509759642042378","Fallout 4","fallout4.exe","steam","6c903026d4fc97559ba48ecf9cc4dc04"],
        ["359510249486417920","The Witcher 3: Wild Hunt","witcher3.exe","steam","e62d3b1c9f547792347121cac397fd9c"],
        ["1402418075726254102","Euro Truck Simulator 2","win_x64/eurotrucks2.exe","steam","46bfdfc58e4eacbfde29b2461e118e78"],
        ["356875762940379136","World of Warcraft","_beta_/wow-64.exe","battlenet","fc92f820c44e72085dc6205e5e746850"],
        ["356875890958925834","Hearthstone","hearthstone.exe","battlenet","584d496943e719a759906563442d2a87"],
        ["762434991303950386","Genshin Impact","genshinimpact.exe","epic","0a7cc00267310bf4afdd78b175a7aeea"],
        ["1314395942253756416","Marvel Rivals","win64/marvel-win64-shipping.exe","epic","2dd7882b887306ab5afad03452869ad8"],
        ["406637848297472017","Escape from Tarkov","escapefromtarkov.exe","steam","5157d17951501b45c4bbca41571a19fe"],
        ["385538724592746496","DayZ","dayz/dayzuninstaller.exe","steam","cff0c274f3a4cf2c1280dab58268ce9d"],
        ["359508004078616586","Don't Starve Together","bin/dontstarve.exe","steam","b509a5d03676eace70e0a91a8a4dca89"],
        ["426526722322726912","Project Zomboid","projectzomboid32.exe","steam","834930e051a22db2e9f565f92cf0ce1f"],
        ["1402418606364688549","Slay the Spire","slaythespire.exe","steam","5c9cdfe6a46f49ee5f2a3c134d62902b"],
        ["1334673895453884566","Vampire Survivors","content/vampiresurvivors.exe","steam","abd37dfb36efe6534260d1eb454291e6"],
        ["1402418233633669170","Dead Cells","deadcells.exe","steam","409bdf22e789337764b144046d887bbb"],
        ["363430002181668864","Cuphead","cuphead.exe","steam","e473174ecd2bf29d56541591ed2d8c31"],
        ["1080277149623271444","Hogwarts Legacy","win64/hogwartslegacy.exe","epic","f7e821321b9601fd3594d88fb8dd91c9"],
        ["356944273133928458","Brawlhalla","brawlhalla/brawlhalla.exe","epic","635721ef4940b790623761863e13afb0"],
        ["1402416946796036258","Halo Infinite","game/haloinfinite.exe","steam","9067fddddf79467cf39b659ae34b73cb"],
        ["363411468441354240","Titanfall 2","titanfall2.exe","steam","a2b5108bc074543b2f76d1def74e5399"],
        ["421150698168909834","Borderlands 2","borderlands2.exe","epic","75aafe852575a5c988e346fadec162f0"],
        ["357607478105604096","War Thunder","aces.exe","steam","b23dfa191e3f3aa8142572110a99723f"],
        ["905961880789590076","Forza Horizon 5","forzahorizon5/forzahorizon5.exe","steam","24b4df1622ea714f28adc2f31d7f28ff"],
        ["363413743335374859","BeamNG.drive","beamng.drive.exe","epic","7cdf03d0914abf557c372f81182b4039"],
        ["1124351704880660691","Teardown","teardown/teardown.exe","steam","92f59a749490e51cdf13345c1385f8c3"],
        ["363429406376722442","Kerbal Space Program","ksp.exe","steam","740c9d93b022699c2cf55af48a076734"],
        ["363408909962182683","Stellaris","stellaris.exe","steam","a7b347a29279465267bf10fb0f6b5b1b"],
        ["358421669603311616","Hearts of Iron IV","hearts of iron iv/hoi4.exe","steam","92bb13b24ca75bc279906d80b82e755d"],
        ["876570707306381342","Disco Elysium","disco elysium/disco.exe","steam","30831af3ba88252db9c924de9825c375"],
        ["1161772927566495865","It Takes Two","win64/ittakestwo.exe","epic","8dc5271ca97760e0b2dd39c5e053b85c"],
        ["479169486583496704","Overcooked! 2","overcooked! 2/overcooked2.exe","steam","28fbee56b0c9d001f863772236f9753a"],
        ["1224418065295478955","Content Warning","content warning/content warning.exe","steam","70ba8e85259eb8a64e66cb4cedf27b0b"],
        ["1209665818464358430","Balatro","balatro/balatro.exe","steam","4078e9124dd31d6310ed609289c55a25"],
        ["1199745463918788740","Enshrouded","enshrouded/enshrouded.exe","steam","d22cfd53e493ad403c7276c476285de7"],
        ["1129504121708355634","V Rising","vrising/vrising.exe","steam","4565af6ac3cf99719dc9408fdad4baa8"],
        ["359511228445491200","Guild Wars 2","gw2-64.exe","steam","27b99b7f1ca93180827f6246e506773a"],
        ["1180205756998488064","Old School RuneScape","client/osclient.exe","steam","0cbdb362c84776acbc5116e9e5a93d26"],
        ["1402418239342120960","osu!","osu!.exe","","ea86f6c52576847a7cb81f1c1faa18a3"],
        ["356942674672091136","Geometry Dash","geometry dash/geometrydash.exe","steam","67f35d9429ee338d6f2824163c1b773d"],
        ["398632010442211348","VRChat","vrchat/start_protected_game.exe","steam","5881acfa9405ee69158591ec1a791c74"],
        ["363408834095742976","Tabletop Simulator","tabletop simulator.exe","steam","8f6d26ef7c9aa8de296db5858d85223c"],
        ["1402418571715543120","Bloons TD 6","bloonstd6/bloonstd6.exe","epic","a0a565c547795c027b82f58c4a391c43"],
        ["359509007423242240","The Sims 4","ts4.exe","epic","06273f5ee526b4ee9bd35ec60d707582"],
        ["363430471322828800","Oxygen Not Included","oxygennotincluded.exe","epic","1037d19e54f972bed70089c065ff4664"],
        ["1402418379041804348","Frostpunk","frostpunk.exe","epic","0565b37e6c4cca654543e4b11bc01c89"],
        ["1124351726158352456","Inscryption","inscryption/inscryption.exe","epic","de76a09d6036a197651fa432c21883ef"],
        ["1124351860376096858","Outer Wilds","outer wilds/outerwilds.exe","steam","f37dd58f6155799f3d8c9b38d9c5f90b"],
        ["363427839137153024","Dying Light","dyinglightgame.exe","steam","16ff36b6b1c89bda00f15655ac7e87f9"],
        ["1124352162890264686","Metro Exodus","meenhancededition/metroexodus.exe","steam","1de6a995de00fc964280c1100db7ad7e"],
        ["1402417032258916553","Control","control/control_dx11.exe","steam","6ce4ec16083fc0b2a5c778dece82b3fc"],
        ["1124351719950798848","Noita","noita/noita.exe","steam","9f093e77bc3f4f44aff95122eeec7d11"],
        ["1124352063548174466","Spelunky 2","spelunky 2/spel2.exe","steam","536d32ed2466da37dfcc40f70f674684"],
        ["363413202090065920","Enter the Gungeon","enter the gungeon/etg.exe","epic","18599bc8cb90200d35ab13d1cea8d870"],
        ["1124351730323308675","Cult of the Lamb","cult of the lamb/cult of the lamb.exe","steam","33c7ac43fd84d89ea4a020f33a76541f"],
        ["376180518749995028","Darkest Dungeon","_windows/darkest.exe","steam","5cc0dece8f3a151b90a9feb5b95613fa"],
        ["1402416803866738808","Unturned","unturned/unturned.exe","steam","c868fc1f2cb2fcfaa11631db7125e3e7"],
        ["1124351751164801115","PowerWash Simulator","powerwash simulator/powerwashsimulator.exe","steam","31408f75fa2c8a7858003deda221791a"],
        ["1402416810229497917","Starbound","starbound.exe","steam","3d4cd654db31681e44a5c8fbbb40713f"],
        ["449806905901056012","Raft","raft.exe","steam","aa3b7a0ded0341cfbfd463d349e06add"],
        ["738856512868450314","Grounded","win64/maine-win64-shipping.exe","steam","a4f0d5a22ce60594b13b5c6c8506885b"],
        ["1080279445153263686","Sons of the Forest","sons of the forest/sonsoftheforest.exe","steam","48269894766fd44d9a144f8f7541cce0"],
        ["363409179668512788","The Forest","the forest/theforestvr.exe","steam","d757f03369c68943d76d6252f47a4813"],
        ["363409643973771264","7 Days to Die","7daystodie.exe","steam","bbda03dd7c05264447674d691713b344"],
        ["1124351818437242910","Brotato","brotato/brotato.exe","steam","5049b9e12bad6ff0427800eaadb19bee"],
        ["1276737795012165766","Deadlock","win64/deadlock.exe","steam","08e679bae42c738a66c1b2e0e546ecc0"],
        ["1402418520662479019","Paladins","paladins.exe","epic","6b237187eda7dd2284134ed8315eac92"],
        ["358422012990849024","SMITE","smite.exe","steam","d47e191eb893a1d6377264e11f1e901b"],
        ["742897755160313986","Fall Guys","fallguys_client.exe","epic","87695409002d97fbd5ce7cba1796f2e8"],
        ["385538103831429120","Human: Fall Flat","human.exe","steam","48823134f097206949116832d82dfb28"],
        ["363409129643180032","Gang Beasts","gang beasts.exe","steam","25f58de774770f6d83e64e839cd69a0d"],
        ["1124351985051775036","Dyson Sphere Program","dyson sphere program/dspgame.exe","steam","aeef155a17414fd86a81f2c0940e0a22"],
        ["474081029490081792","Kenshi","kenshi/kenshi_x64.exe","steam","9f159050ec5ee7d5893624645a36298e"],
        ["1163956401874403438","Mount & Blade II: Bannerlord","win64_shipping_client/bannerlord.exe","steam","70ff1999ed550805108084d81553e0f7"],
        ["1124351943247155330","Chivalry 2","win64/chivalry2-win64-shipping.exe","steam","b5815c8c67a8f5a1bc15c37e7cea0e35"],
        ["425438403819995145","For Honor","for honor/forhonor.exe","steam","02e63008d18580c53a2882ae38d71609"],
        ["1124351854831222945","ULTRAKILL","ultrakill/ultrakill.exe","steam","2eeaba2eca9e5c844b5de4334e511da5"],
        ["1129504770533634149","TUNIC","tunic/tunic.exe","epic","959801fcc1a6bc81b2e84496a8662118"],
        ["1124351702972256328","Stray","win64/stray-win64-shipping.exe","epic","6ebd57686f1800d7d77dd9352a6ac910"],
        ["356954111901433856","Cities: Skylines","cities.exe","epic","3b5eed7a9364591c629fcf47bd4a18f7"],
        ["1402418309189603418","Age of Empires II: Definitive Edition","age of empires ii definitive edition/aoe2de_s.exe","steam","18b1d3bea8e201decfb923798300e0ad"],
        ["1113966530531704943","Diablo IV","diablo iv/diablo iv.exe","steam","ced913ddd2b497545cd3e2931b1310ab"],
        ["940810636273795162","Lost Ark","win64/lostark.exe","steam","2f35f5396609d5cee274b05cb95c06f9"],
        ["1402418374851432561","Black Desert","blackdesert32.exe","steam","112e60c67a42d9d8f6c9e1f3c60e843b"]
    ].map(([id, name, exePath, distributor, icon]) => ({id, name, exePath, distributor:distributor || null, icon:icon || null}));
    const badges = {generation:0, user:null, catalog:null, catalogAt:0, catalogLoading:null, current:null, heartbeatTimer:undefined,
        activityTimer:undefined, cycleTimer:undefined, startTimer:undefined, tickTimer:undefined, played:new Set(), cycled:0,
        secondsSession:0, last:null, error:"", extra:[], grants:{}, legacyGrant:null, granting:null, roomCache:null, directoryAt:0, badgeStore:null, attached:false, patchedRunning:false, analytics:{},
        // Per account: games played ({user: Set}), and which accounts have the feature on. Before 1.21 both were one
        // list and one switch for the whole phone (legacyPlayed / legacyOn), given to the first account that signs in.
        playedAll:{}, accounts:new Set(), legacyOn:false, legacyPlayed:null, switching:false, switchTimer:undefined};
    function badgeNeedsGame() { return !!(enabled("badges") && (settings.badgesGameTime || settings.badgesUniqueGames)); }
    function badgeCycleOn() { return !!(enabled("badges") && settings.badgesUniqueGames); }
    function badgeClear(name) { if (badges[name] !== undefined && global.clearTimeout) global.clearTimeout(badges[name]); badges[name] = undefined; }
    function badgeStopTimers() { ["heartbeatTimer", "activityTimer", "cycleTimer", "startTimer", "tickTimer"].forEach(badgeClear); }
    // Discord only counts play time toward these badges with "Use data to personalize my Discord experience" on.
    function badgeConsented() {
        try {
            const store = inspectedExport(5912, "default");
            if (!store || typeof store.hasConsented !== "function") return null;
            return !!store.hasConsented("personalization");
        } catch (_) { return null; }
    }
    function badgeTurnOnPersonalization() {
        const set = inspectedExport(16928, "setConsents");
        if (typeof set !== "function") return;
        try {
            const res = set(["personalization"], []);
            if (res && typeof res.then === "function") res.then(() => { questDispatch({type:"UPDATE_CONSENTS", consents:{personalization:{consented:true}}}); notify("badges"); }, () => {});
        } catch (_) { void _; }
    }
    function badgeIconUrl(game, size) {
        return game && game.icon && /^[0-9a-f]{32}$/.test(game.icon) ? "https://cdn.discordapp.com/app-icons/" + game.id + "/" + game.icon + ".png?size=" + (size || 128) : null;
    }
    // The Windows executable desktop names for a detected game, like questExecutableName with the two-part trim.
    function badgeExecutable(game) {
        const list = game && Array.isArray(game.executables) ? game.executables : [];
        const rank = name => (/(^|[\/_.-])(test|launcher|crash|helper|setup|update|install|unins|benchmark|server|editor|dedicated)/i.test(name) ? 2 : 0) + (name.includes("/") ? 0 : 1);
        const names = [];
        for (const e of list) {
            if (!e || e.os !== "win32" || e.is_launcher || typeof e.name !== "string" || !/\.exe$/i.test(e.name)) continue;
            const clean = e.name.replace(/^>/, "").replace(/\\/g, "/").toLowerCase().replace(/^\/+|\/+$/g, "");
            if (clean && !/(^|\/)\.\.(\/|$)/.test(clean)) names.push(clean);
        }
        names.sort((a, b) => rank(a) - rank(b) || (a < b ? -1 : a > b ? 1 : 0));
        return names.length ? names[0].split("/").slice(-2).join("/") : null;
    }
    const BADGE_DISTRIBUTORS = ["steam", "epic", "battlenet", "riot", "gog", "origin", "uplay", "discord", "microsoft"];
    function badgeGameFromServer(raw) {
        if (!raw || typeof raw.id !== "string" || !/^\d{17,20}$/.test(raw.id) || typeof raw.name !== "string" || !raw.name.trim()) return null;
        // Only real games Discord can detect on Windows, with art to show on your profile.
        if (raw.type != null && raw.type !== 0 && raw.type !== 5) return null;
        const exePath = badgeExecutable(raw), icon = raw.icon_hash || raw.icon || null;
        if (!exePath || !icon) return null;
        const skus = Array.isArray(raw.third_party_skus) ? raw.third_party_skus : Array.isArray(raw.thirdPartySkus) ? raw.thirdPartySkus : [];
        const sku = skus.find(s => s && BADGE_DISTRIBUTORS.includes(s.distributor));
        return {id:raw.id, name:raw.name.trim(), exePath, distributor:sku ? sku.distributor : null, icon:String(icon), sku:sku && typeof sku.id === "string" ? sku.id : null};
    }
    // Discord's full detectable list: the one DetectableGameStore already has, or /games/detectable (public, cached).
    function badgeCatalog() {
        if (badges.catalog && Date.now() - badges.catalogAt < BADGE_CATALOG_TTL_MS) return Promise.resolve(badges.catalog);
        if (badges.catalogLoading) return badges.catalogLoading;
        const generation = badges.generation;
        const build = list => {
            const out = [], seen = new Set();
            for (const raw of list) { const g = badgeGameFromServer(raw); if (g && !seen.has(g.id)) { seen.add(g.id); out.push(g); } }
            return out;
        };
        badges.catalogLoading = (async () => {
            let list = null;
            try {
                const res = await questRequest("/games/detectable", undefined, false, "get", () => generation === badges.generation && badgeNeedsGame());
                const body = res && res.body;
                if (Array.isArray(body) && body.length > 100) list = build(body);
            } catch (_) { void _; }
            if (list && list.length > 100) { badges.catalog = list; badges.catalogAt = Date.now(); }
            badges.catalogLoading = null;
            return badges.catalog || BADGE_FALLBACK_GAMES;
        })();
        return badges.catalogLoading;
    }
    // The next game: one you haven't played with Badge Completer yet, picked at random; the well-known ones first.
    // avoid: a game ID or a Set of IDs already playing. Extra games for Game time may repeat played ones; the rotating one won't.
    const BADGE_NSFW_RE = /\b(hentai|nsfw|eroge|adult|xxx|18\+|porn|sex|lewd|nude|bikini|waifu)\b|succubus|lust|harem|futanari|oppai|ecchi/i;
    function badgesExcludedSet() {
        const raw = typeof settings.badgesExcludedGames === "string" ? settings.badgesExcludedGames : "";
        return new Set(raw.split(",").map(s => s.trim()).filter(Boolean));
    }
    function badgesToggleExcluded(id) {
        const sid = String(id || "").trim();
        if (!sid) return false;
        const set = badgesExcludedSet();
        const excluded = !set.has(sid);
        if (excluded) set.add(sid); else set.delete(sid);
        setSetting("badgesExcludedGames", Array.from(set).join(","));
        if (excluded && settings.badgesPinnedGame === sid) setSetting("badgesPinnedGame", "");
        return excluded;
    }
    function badgeAllowed(g) {
        return g && (!settings.badgesHideNsfw || !BADGE_NSFW_RE.test(g.name || "")) && !badgesExcludedSet().has(String(g.id));
    }
    function badgePickGame(catalog, avoid) {
        const skip = id => avoid instanceof Set ? avoid.has(id) : id === avoid;
        const list = catalog && catalog.length ? catalog : BADGE_FALLBACK_GAMES;
        if (settings.badgesPinnedGame && !skip(settings.badgesPinnedGame)) {
            const pinned = list.find(g => g && g.id === settings.badgesPinnedGame) || BADGE_FALLBACK_GAMES.find(g => g && g.id === settings.badgesPinnedGame);
            if (pinned) return pinned;
        }
        const pool = g => badgeAllowed(g) && !skip(g.id) && !badges.played.has(g.id);
        const fresh = BADGE_FALLBACK_GAMES.filter(pool);
        if (fresh.length) return fresh[Math.floor(Math.random() * fresh.length)];
        const rest = (catalog || []).filter(pool);
        if (rest.length) return rest[Math.floor(Math.random() * rest.length)];
        const any = list.filter(g => badgeAllowed(g) && !skip(g.id));
        return any[Math.floor(Math.random() * any.length)] || BADGE_FALLBACK_GAMES[0];
    }
    function badgeMarkPlayed(id, user) {
        const set = user && user !== badges.user ? badgePlayedSet(user) : badges.played;
        if (set.has(id)) return;
        if (set.size >= BADGES_MAX_PLAYED) set.delete(set.keys().next().value);
        set.add(id);
        save();
    }
    function badgePlayedSet(user) {
        let set = badges.playedAll[user];
        if (!set) {
            const ids = Object.keys(badges.playedAll);
            if (ids.length >= 20) delete badges.playedAll[ids[0] === badges.user ? ids[1] : ids[0]];
            set = badges.playedAll[user] = new Set();
        }
        return set;
    }
    // Complete badges automatically is on or off per account: the switch shows and changes it for the signed-in account,
    // and switching accounts starts or stops it to match. It used to be one switch for the whole phone, so turning it on
    // in one account played games (and Add hours now could add them) on every account you switched to.
    function badgeSetUser(id) {
        if (badges.user !== (id || null)) { badges.user = id || null; badges.played = id ? badgePlayedSet(id) : new Set(); }
        // Until the settings file is read, which accounts have it on isn't known yet; the read calls this again.
        if (!id || status.storage === "loading" || status.storage === "waiting") return;
        let changed = false;
        if (badges.legacyPlayed) {
            const set = badges.played;
            badges.legacyPlayed.forEach(g => { if (set.size < BADGES_MAX_PLAYED) set.add(g); });
            badges.legacyPlayed = null; changed = true;
        }
        if (badges.legacyOn) { badges.legacyOn = false; if (settings.badges) badges.accounts.add(id); changed = true; }
        const on = badges.accounts.has(id);
        if (settings.badges !== on) { settings.badges = on; changed = true; notify("badges"); }
        if (changed) save();
    }
    // The switch was flipped: it's for the signed-in account. Before anyone has signed in, the first account that does gets it.
    function badgeAccountChanged(value) {
        const id = badges.user || currentId();
        if (!id) { badges.legacyOn = !!value; return; }
        if (value) badges.accounts.add(id); else badges.accounts.delete(id);
        badges.legacyOn = false;
    }
    function badgeSwitchDone() { badgeClear("switchTimer"); badges.switching = false; }
    // The token of the account these reports belong to. Discord's HTTP client adds whichever token is active when a
    // request leaves, and while an account switch is under way that's already the next account's (UserStore still shows
    // the last one), so heartbeats and play time for one account could be counted on the other. Each saved account's
    // own token is used; without one, the active token only while nothing is switching and every store agrees it's theirs.
    function badgeAuth(user) {
        if (!user) return null;
        let tokens = null;
        try {
            const raw = safeRequire(1098);
            tokens = raw && typeof raw.getToken === "function" ? raw : raw && raw.default && typeof raw.default.getToken === "function" ? raw.default : null;
        } catch (_) { void _; }
        if (!tokens) return null;
        try { const own = tokens.getToken(user); if (typeof own === "string" && own) return own; } catch (_) { void _; }
        if (badges.switching || currentId() !== user) return null;
        try {
            const auth = inspectedExport(502, "default");
            if (!auth || typeof auth.getId !== "function" || auth.getId() !== user) return null;
            const active = tokens.getToken();
            return typeof active === "string" && active ? active : null;
        } catch (_) { return null; }
    }
    function badgeAuthError() { const error = new Error("Not signed in to this account"); error.status = 0; return error; }
    // Your analytics token, which /science needs; AuthenticationStore has it after login, /users/@me otherwise.
    // /science counts events for whoever the analytics token names, so it has to be this account's too, never just the
    // signed-in one's.
    async function badgeAnalyticsToken(user, authorization) {
        try {
            const auth = inspectedExport(502, "default");
            if (!badges.switching && auth && typeof auth.getId === "function" && auth.getId() === user && typeof auth.getAnalyticsToken === "function") {
                const token = auth.getAnalyticsToken();
                if (typeof token === "string" && token) { badges.analytics[user] = token; return token; }
            }
        } catch (_) { void _; }
        if (badges.analytics[user]) return badges.analytics[user];
        const res = await questRequest("/users/@me?with_analytics_token=true", undefined, false, "get", undefined, {authorization});
        const body = res && res.body, token = body && body.analytics_token;
        if (!body || body.id !== user || typeof token !== "string" || !token) throw new Error("no analytics token");
        badges.analytics[user] = token;
        return token;
    }
    let badgeSequence = 0;
    // The same events, with the same properties, as Discord for Windows' launch_game and running_game_heartbeat.
    function badgeEvent(type, properties) {
        questDesktopProperties();
        const identity = quest.desktop || {}, now = Date.now();
        return {type, properties:Object.assign({client_track_timestamp:now, client_heartbeat_session_id:identity.session || null,
            event_sequence_number:++badgeSequence}, properties, {launch_signature:identity.signature || null, client_app_state:"unfocused", client_send_timestamp:now})};
    }
    function badgeHeartbeat(entry, initial, final) {
        // After the phone slept or Discord was frozen, never report more than two heartbeats' worth at once.
        const now = Date.now(), tracked = initial ? 0 : Math.max(0, Math.min(2 * BADGE_HEARTBEAT_MS, Math.round(now - entry.heartbeatAt)));
        entry.heartbeatAt = now;
        const g = entry.game;
        return badgeEvent("running_game_heartbeat", {game_id:g.id, game_name:g.name, game_distributor:g.distributor, game_distributor_game_id:g.sku || null,
            game_metadata:null, game_executable:g.exePath, game_detection_enabled:true, initial_heartbeat:!!initial, final_heartbeat:!!final,
            game_session_id:entry.session, duration_tracked_ms:tracked, rtc_connection_id:null, media_session_id:null, discord_window_state:"hidden"});
    }
    function badgeLaunch(entry) {
        const g = entry.game;
        return badgeEvent("launch_game", {game:g.name, game_id:g.id, verified:true, elevated:false, is_launcher:false, game_platform:"desktop",
            detection_method:"verified_game", distributor:g.distributor, is_overlay_enabled:false, is_overlay_game_enabled:false,
            is_overlay_game_source:"OOP_DEFAULT_DATABASE", fullscreen_type:"UNKNOWN", hardware_display_count:1, overlay_method:"Disabled",
            activity_status_enabled:true, activity_status_shared_guilds:[], current_user_status:"online", game_detection_enabled:true,
            executable_path:g.exePath, voice_channel_id:null, voice_channel_type:null, voice_channel_bitrate:null, voice_channel_guild_id:null,
            distributor_game_id:g.sku || null, hidden_by_distributor:false, game_metadata:null});
    }
    function isAuthOrSafeModeError(error) {
        if (!error) return false;
        if (error.code === "SAFE_MODE_BLOCKED") return "SAFE_MODE_BLOCKED";
        const status = error.status;
        if (status === 401 || status === 403) return status;
        return false;
    }
    function handleAutomationFailure(scope, error) {
        const terminal = isAuthOrSafeModeError(error);
        if (scope === "badges") {
            if (terminal) {
                badges.error = terminal;
                badgeStopTimers();
                dlog("W", "badges", "paused due to " + terminal);
                notify("badges");
                return true;
            }
            const status = error && error.status;
            badges.error = status || "offline";
            notify("badges");
            return false;
        }
        return !!terminal;
    }
    function badgePausedForAuth() {
        return badges.error === "SAFE_MODE_BLOCKED" || badges.error === 401 || badges.error === 403;
    }
    async function badgeScience(events, user) {
        user = user || badges.user;
        if (settings.questsSafeMode) {
            const err = new Error("Safe Mode blocked badge science request");
            err.code = "SAFE_MODE_BLOCKED";
            throw err;
        }
        if (badgePausedForAuth()) {
            const err = new Error("Badges paused after auth/Safe Mode failure");
            err.code = badges.error === "SAFE_MODE_BLOCKED" ? "SAFE_MODE_BLOCKED" : undefined;
            err.status = typeof badges.error === "number" ? badges.error : undefined;
            throw err;
        }
        // Taken before anything waits, so a switch that starts meanwhile can't hand these to the next account.
        const authorization = badgeAuth(user);
        if (!authorization) throw badgeAuthError();
        const token = await badgeAnalyticsToken(user, authorization);
        await questRequest("/science", {token, events}, true, "post", undefined, {authorization});
    }
    // Terminal 401/403/Safe Mode pauses timers immediately; transient errors retry on next heartbeat.
    function badgeProblem(error) {
        handleAutomationFailure("badges", error);
    }
    // Play time on your game stats, the same POST /activities body as ActivityTrackingStore.updateActivity.
    const badgeActivity404 = new Set();
    async function badgeActivity(entry, closed) {
        const user = entry.user, authorization = badgeAuth(user);
        if (!authorization || !closed && user !== badges.user) return false;
        const gId = entry.game && entry.game.id != null ? String(entry.game.id) : "";
        if (gId && badgeActivity404.has(gId)) return false;
        const now = Date.now(), elapsed = entry.activityAt != null ? now - entry.activityAt : 0;
        const duration = elapsed > 0 && elapsed <= BADGE_MAX_DURATION_MS ? Math.floor(elapsed / 1000) : 0;
        entry.activityAt = now;
        const ids = {sessionId:null, mediaSessionId:null, voiceChannelId:null};
        // Avoid linking mobile gateway session_id unless user explicitly mimics a desktop session.
        if (enabled("platformSpoof") && settings.platformSpoofDevice === "desktop") {
            try { const auth = inspectedExport(502, "default"); if (auth && auth.getId() === user) ids.sessionId = auth.getSessionId() || null; } catch (_) { void _; }
        }
        try {
            const res = await questRequest("/activities", {application_id:entry.game.id, distributor:entry.game.distributor || "steam", share_activity:true,
                token:entry.token || null, duration, closed:!!closed, exePath:entry.game.exePath, voice_channel_id:ids.voiceChannelId,
                session_id:ids.sessionId, media_session_id:ids.mediaSessionId}, true, "post",
                () => closed || entry.generation === badges.generation && entry.user === badges.user && badgeEntries().includes(entry), {authorization});
            const token = res && res.body && res.body.token;
            if (typeof token === "string" && token) entry.token = token;
            badges.secondsSession += duration;
            return true;
        } catch (error) {
            entry.token = null;
            if (isAuthOrSafeModeError(error)) {
                badgeProblem(error);
                return false;
            }
            const errStatus = error && (error.status != null ? error.status : error.statusCode);
            if (errStatus === 404 && gId && badgeActivity404.size < 64) badgeActivity404.add(gId);
            // Discord answers 404 for games it no longer tracks play time for; the analytics above still count.
            return false;
        }
    }
    // Your profile shows the games, with Discord's own art for each, like games detected on your computer.
    function badgePresence(entry, slot) {
        questDispatch({type:"LOCAL_ACTIVITY_UPDATE", socketId:"bettercord-badges" + (slot ? "-" + slot : ""), pid:BADGE_PID + (slot || 0),
            activity:entry ? {name:entry.game.name, application_id:entry.game.id, type:0, timestamps:{start:entry.startedAt}, flags:0} : null});
        if (entry) try { const fetch = inspectedExport(7668, "fetchApplication"); if (typeof fetch === "function") { const r = fetch(entry.game.id); if (r && r.catch) r.catch(() => {}); } } catch (_) { void _; }
    }
    // Every game playing right now: the one that rotates for Unique games, then the ones kept running for Game time.
    function badgeEntries() { return [badges.current].concat(badges.extra).filter(Boolean); }
    function badgeGamesAtOnce() { return settings.badgesGameTime ? badgeAtOnce(settings.badgesGamesAtOnce) : 1; }
    // Discord's top Unique Games Played tier is 100 games; past that, switching would only add noise.
    function badgeVarietyDone() {
        const info = badgeInfo("GAME_VARIETY");
        return badges.played.size >= BADGE_VARIETY_TOP || !!(info && info.current != null && info.current >= BADGE_VARIETY_TOP);
    }
    function badgeEntry(game) {
        const now = Date.now();
        return {game, user:badges.user, generation:badges.generation, startedAt:now, heartbeatAt:now, activityAt:null, token:null, session:questUuidText(questUuid())};
    }
    // Like desktop's RunningGameHeartbeatManager: one heartbeat for every running game every 5 minutes, in one batch.
    // One timer for every game: a game that starts or switches joins the next batch, so a switch never pushes back the
    // heartbeats of the games that keep running.
    function badgeScheduleHeartbeat() {
        if (!badgeEntries().length || !badges.user || badgePausedForAuth() || badges.heartbeatTimer !== undefined) return;
        badges.heartbeatTimer = later(() => {
            badges.heartbeatTimer = undefined;
            const all = badgeEntries();
            if (!all.length || !badges.user || badgePausedForAuth()) return;
            const user = all[0].user;
            badgeScience(all.map(entry => badgeHeartbeat(entry, false, false)), user).then(() => { badgeMarkLiveDay(user); if (badges.error) { badges.error = ""; notify("badges"); } }, badgeProblem);
            if (!badgePausedForAuth()) badgeScheduleHeartbeat();
        }, BADGE_HEARTBEAT_MS, false);
        if (badges.activityTimer !== undefined) return;
        badges.activityTimer = later(function again() {
            badges.activityTimer = undefined;
            const all = badgeEntries();
            if (!all.length || !badges.user || badgePausedForAuth()) return;
            all.forEach(entry => badgeActivity(entry, false));
            if (!badgePausedForAuth()) badges.activityTimer = later(again, BADGE_ACTIVITY_MS, false);
        }, BADGE_ACTIVITY_MS, false);
    }
    function badgeScheduleCycle(entry) {
        badgeClear("cycleTimer");
        if (!entry || entry !== badges.current || !badgeCycleOn() || badgeVarietyDone()) return;
        const left = Math.max(5000, badgeCycleMinutes(settings.badgesCycleMinutes) * 60000 - (Date.now() - entry.startedAt));
        badges.cycleTimer = later(() => { badges.cycleTimer = undefined; if (entry === badges.current && badgeCycleOn()) badgeNextGame(); }, left, false);
    }
    // Keeps the page's countdown and progress bar moving while it's open.
    function badgeTick() {
        badgeClear("tickTimer");
        if (!badges.current) return;
        badges.tickTimer = later(() => { badges.tickTimer = undefined; notify("badges"); badgeTick(); }, 30000, false);
    }
    async function badgeStopGame(entry, slot) {
        if (!entry) return;
        badgePresence(null, slot);
        if (settings.questsSafeMode || badgePausedForAuth() || !badgeAuth(entry.user)) return;
        const final = badgeHeartbeat(entry, false, true);
        await Promise.all([badgeScience([final], entry.user).catch(() => {}), badgeActivity(entry, true)]);
    }
    // Opens a game the way desktop does when it detects one: initial heartbeat and launch_game, then /activities.
    async function badgeOpen(entry, slot) {
        badgePresence(entry, slot);
        try {
            await badgeScience([badgeHeartbeat(entry, true, false), badgeLaunch(entry)], entry.user);
            if (entry.generation === badges.generation) { badges.error = ""; badgeMarkPlayed(entry.game.id, entry.user); badgeMarkLiveDay(entry.user); }
        } catch (error) { if (entry.generation === badges.generation) badgeProblem(error); }
        badgeActivity(entry, false);
    }
    // Keeps as many extra games running as "Games at once" asks for (Game time only). They stay put; only one rotates.
    async function badgeSyncExtras(catalog) {
        const want = badgeNeedsGame() && badges.current ? badgeGamesAtOnce() - 1 : 0;
        while (badges.extra.length > want) { const slot = badges.extra.length, entry = badges.extra.pop(); badgeStopGame(entry, slot); }
        while (badges.extra.length < want && badges.current) {
            const taken = new Set(badgeEntries().map(e => e.game.id)), slot = badges.extra.length + 1;
            const entry = badgeEntry(badgePickGame(catalog, taken));
            badges.extra.push(entry);
            await badgeOpen(entry, slot);
        }
    }
    async function badgeStartGame(avoidId) {
        const generation = ++badges.generation;
        badges.extra.forEach(entry => { entry.generation = generation; });
        if (!badgeNeedsGame() || !badges.user) return;
        const catalog = await badgeCatalog();
        if (generation !== badges.generation || !badgeNeedsGame() || !badges.user || badges.current) return;
        const taken = new Set(badges.extra.map(e => e.game.id)); if (avoidId) taken.add(avoidId);
        const entry = badgeEntry(badgePickGame(catalog, taken));
        badges.current = entry; badges.last = entry.game;
        backgroundSync(); notify("badges");
        await badgeOpen(entry, 0);
        if (entry !== badges.current) return;
        await badgeSyncExtras(catalog);
        badgeScheduleHeartbeat(); badgeScheduleCycle(entry); badgeTick();
        notify("badges");
    }
    async function badgeNextGame() {
        const prev = badges.current;
        badges.current = null;
        badgeClear("cycleTimer");
        if (prev) { await badgeStopGame(prev, 0); badges.cycled++; }
        if (badgeNeedsGame() && badges.user) await badgeStartGame(prev ? prev.game.id : null);
        else { backgroundSync(); notify("badges"); }
    }
    function badgeRefreshDirectory(force) {
        const fetch = inspectedExport(8912, "fetchBadgeDirectory"), uid = badges.user || currentId();
        if (typeof fetch !== "function" || !uid || !force && Date.now() - badges.directoryAt < 10 * 60 * 1000) return;
        badges.directoryAt = Date.now();
        try { const res = fetch(uid, force ? {force:true} : undefined); if (res && typeof res.catch === "function") res.catch(() => {}); } catch (_) { void _; }
    }
    function badgesStart(delay) {
        badgeClear("startTimer");
        if (!enabled("badges")) return;
        badges.startTimer = later(() => {
            badges.startTimer = undefined;
            if (badges.switching) return;
            if (!badges.user) badgeSetUser(currentId() || null);
            if (!enabled("badges") || !badges.user) return;
            badgeRefreshDirectory(false);
            if (badgeNeedsGame() && !badges.current) badgeStartGame(null);
            else if (!badgeNeedsGame() && !badges.current) badgePresence(null, 0);
        }, delay, false);
    }
    function badgesStop() {
        badges.generation++;
        const prev = badges.current, extras = badges.extra;
        badges.current = null; badges.extra = [];
        badgeStopTimers();
        if (badges.user) { if (prev) badgeStopGame(prev, 0); extras.forEach((entry, i) => badgeStopGame(entry, i + 1)); }
        if (!prev) badgePresence(null, 0);
        backgroundSync(); notify("badges");
    }
    function badgesConnected(event) {
        const id = event && event.user && event.user.id || currentId();
        badgeSwitchDone();
        if (id && badges.user && id !== badges.user) { badgesStop(); badges.cycled = 0; badges.secondsSession = 0; }
        if (id) badgeSetUser(id);
        badgeAdoptLegacyGrant();
        if (!enabled("badges")) { badgePresence(null, 0); return; }
        if (badges.current) badgeEntries().forEach((entry, i) => badgePresence(entry, i)); else badgesStart(6000);
    }
    function badgesAttachStore(store) {
        if (badges.badgeStore || !store || typeof store.getBadgeById !== "function") return;
        badges.badgeStore = store;
        if (typeof store.addChangeListener === "function") store.addChangeListener(() => { if (enabled("badges")) notify("badges"); });
    }
    function badgesInit(dispatcher) {
        if (badges.attached || !dispatcher || typeof dispatcher.subscribe !== "function") return;
        badges.attached = true;
        dispatcher.subscribe("CONNECTION_OPEN", badgesConnected);
        dispatcher.subscribe("LOGOUT", () => { badgeActivity404.clear(); badgesStop(); badgeSetUser(null); });
        // Discord's account switcher sends this before it swaps the token. Games stop here, while their final reports can
        // still go out as their own account, and nothing new is sent until the next account's CONNECTION_OPEN.
        dispatcher.subscribe("MULTI_ACCOUNT_SWITCH_START", () => {
            badgesStop(); badges.switching = true;
            badgeClear("switchTimer"); badges.switchTimer = later(badgeSwitchDone, 60000, false);
        });
        dispatcher.subscribe("UPDATE_CONSENTS", () => { if (enabled("badges")) notify("badges"); });
    }
    function badgesLoaded() {
        badgeSetUser(badges.user || currentId() || null);
        badgeAdoptLegacyGrant();
        if (badges.user && !badges.current) badgesStart(4000);
    }
    function badgesSettingChanged(key, value) {
        if (key === "badges") badgeAccountChanged(value);
        if (key === "badges" && !value) { badgesStop(); return; }
        if (!enabled("badges")) return;
        if (key === "badges") { badgeSetUser(badges.user || currentId() || null); badgesStart(300); return; }
        if (key === "badgesGameTime" || key === "badgesUniqueGames" || key === "badgesGamesAtOnce") {
            if (!badgeNeedsGame()) badgesStop();
            else if (!badges.current) badgesStart(300);
            else { badgeCatalog().then(catalog => badgeSyncExtras(catalog)).then(() => { badgeScheduleHeartbeat(); notify("badges"); }); badgeScheduleCycle(badges.current); }
        }
        if (key === "badgesPinnedGame" && badgeNeedsGame()) badgeNextGame();
        if (key === "badgesCycleMinutes" && badges.current) badgeScheduleCycle(badges.current);
        backgroundSync(); notify("badges");
    }
    // While games are playing they stay on your profile, even if Discord's own "Share my activity" setting hides games.
    function hookSelfPresenceStore(exports) {
        const store = exports && exports.default;
        if (!store || badges.patchedRunning || typeof store.getActivities !== "function") return exports;
        badges.patchedRunning = true;
        const inject = list => {
            const arr = Array.isArray(list) ? list : [];
            if (!badgeNeedsGame()) return arr;
            const missing = badgeEntries().filter(entry => !arr.some(a => a && a.application_id === entry.game.id));
            return missing.length ? arr.concat(missing.map(entry => ({name:entry.game.name, application_id:entry.game.id, type:0, timestamps:{start:entry.startedAt}, flags:0}))) : arr;
        };
        // getActivities(userId) and getUnfilteredActivities(userId) are read for every presence row: the one-argument call
        // skips the arguments object and apply (Hermes HBC98: 109.4 -> 91.8 us per 100 calls, 1.19x).
        const presence = (orig, self, args) => inject(orig.apply(self, args));
        presence.call1 = (orig, self, id) => inject(orig.call(self, id));
        let patched = hookExport(store, "getActivities", presence);
        if (typeof store.getUnfilteredActivities === "function")
            patched = hookExport(patched, "getUnfilteredActivities", presence);
        return replaceValue(exports, "default", patched);
    }
    // Add hours now (advanced, behind its warning). Discord only sees play sessions, so each one is sent the way the
    // desktop app reports a session that ended (initial heartbeat at its start, launch_game, a final heartbeat with its
    // length), dated into a play history that looks like a person's:
    // - every past day since Game Time started counting (December 8, 2025, and never before the account existed) has
    //   its own schedule, worked out from the account and the date, so it's the same every time it's looked at: days
    //   off, longer weekends, afternoon and evening play in the phone's time zone, breaks between games, at most 2
    //   games at once and never the same game twice at once;
    // - each grant continues where the last one stopped, newest days first, so a day is never filled twice or stacked;
    // - today, and days Bettercord already played on in the background, are left alone;
    // - the badge's total never goes past what those days could hold, or the 5,0 hour top tier.
    const BADGE_GAME_TIME_START = new Date(2025, 11, 8).getTime(), BADGE_GRANT_PENDING_MS = 72 * 3600 * 1000, BADGE_DAY_MS = 86400000;
    function badgeDayKey(ms) { const d = new Date(ms); return String(d.getFullYear() * 10000 + (d.getMonth() + 1) * 100 + d.getDate()); }
    function badgeDayBefore(dayStart) { const d = new Date(dayStart); return new Date(d.getFullYear(), d.getMonth(), d.getDate() - 1).getTime(); }
    // A small seeded generator: the same text always gives the same numbers.
    function badgeRandom(text) {
        let h = 2166136261;
        for (let i = 0; i < text.length; i++) { h ^= text.charCodeAt(i); h = Math.imul(h, 16777619); }
        return () => {
            h = h + 0x6D2B79F5 | 0;
            let t = Math.imul(h ^ h >>> 15, 1 | h);
            t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t;
            return ((t ^ t >>> 14) >>> 0) / 4294967296;
        };
    }
    // One day of believable play, [{start, ms}] sorted by start. Same account and date, same day.
    function badgeDaySchedule(user, dayStart) {
        const rand = badgeRandom(user + ":" + badgeDayKey(dayStart)), weekday = new Date(dayStart).getDay(), hour = 3600000, minute = 60000;
        if (rand() < 0.14) return [];
        const weekend = weekday === 0 || weekday === 6;
        let budget = (weekend ? 4 + rand() * 8 : weekday === 5 ? 3 + rand() * 6 : 2 + rand() * 6) * hour;
        if (rand() < 0.15) budget += (3 + rand() * 4) * hour;
        // Whole milliseconds, so the hours sent always add up exactly.
        budget = Math.round(Math.min(budget, 16 * hour));
        const out = [], end = dayStart + 26 * hour;
        // One game after another from late morning on weekends, the afternoon otherwise, with breaks between them.
        let t = dayStart + ((weekend ? 10 : 15) * 60 + Math.floor(rand() * (weekend ? 240 : 300))) * minute + Math.floor(rand() * minute);
        while (budget > 20 * minute && t < end - 30 * minute) {
            const ms = Math.min(budget, end - t, Math.round((0.4 + Math.pow(rand(), 1.6) * 4.6) * hour + rand() * 59000));
            if (ms < 15 * minute) break;
            out.push({start:t, ms});
            budget -= ms; t += ms + Math.round((10 + rand() * 110) * minute);
        }
        // What's left runs next to it, like a second game left open the same evening.
        if (budget > 30 * minute && out.length) {
            const first = out[0].start, last = out[out.length - 1].start + out[out.length - 1].ms;
            const start = first + Math.round(rand() * Math.max(0, last - first - budget)), ms = Math.min(budget, last - start, 5 * hour);
            if (ms > 30 * minute) out.push({start, ms});
        }
        return out.sort((x, y) => x.start - y.start);
    }
    // Past days that can hold play, newest first: yesterday back to when Game Time started or the account was made.
    function badgeGrantDays(user) {
        const created = snowflakeMs(user), first = Math.max(BADGE_GAME_TIME_START, Number.isFinite(created) ? created + BADGE_DAY_MS : 0);
        const now = new Date(), out = [];
        for (let day = badgeDayBefore(new Date(now.getFullYear(), now.getMonth(), now.getDate()).getTime()); day >= first && out.length < 1000; day = badgeDayBefore(day)) out.push(day);
        return out;
    }
    // Kept per account: {at, hours, recent:[[at, hours]], days:{YYYYMMDD: sessions of that day sent, or -1 played live}}.
    function badgeGrantsLoad(raw) {
        const out = {};
        if (!raw || typeof raw !== "object") return out;
        for (const id of Object.keys(raw).slice(0, 20)) {
            const g = raw[id];
            if (!/^\d{17,20}$/.test(id) || !g || !Number.isFinite(g.at) || !Number.isFinite(g.hours)) continue;
            const now = Date.now(), recent = Array.isArray(g.recent) ? g.recent.filter(r => Array.isArray(r) && Number.isFinite(r[0]) && Number.isFinite(r[1]) && r[0] <= now).slice(-10) : [];
            const record = {at:Math.min(g.at, now), hours:Math.max(0, Math.min(BADGE_TIME_TOP, Math.floor(g.hours))),
                recent:recent.map(r => Number.isFinite(r[2]) ? [r[0], Math.max(0, Math.floor(r[1])), Math.max(0, Math.floor(r[2]))] : [r[0], Math.max(0, Math.floor(r[1]))]), days:{}};
            if (g.days && typeof g.days === "object") {
                for (const key of Object.keys(g.days).sort().slice(-800)) {
                    const v = g.days[key];
                    if (/^\d{8}$/.test(key) && Number.isInteger(v) && v >= -1 && v <= 50) record.days[key] = v;
                }
            } else if (record.hours > 0) {
                // Hours added before days were kept went back from the newest days, so those count as full.
                let left = record.hours * 3600000;
                for (const day of badgeGrantDays(id)) {
                    if (left <= 0) break;
                    const plan = badgeDaySchedule(id, day);
                    record.days[badgeDayKey(day)] = plan.length; left -= plan.reduce((sum, x) => sum + x.ms, 0);
                }
            }
            out[id] = record;
        }
        return out;
    }
    // That first build sent every session ending the moment it was added, so the day it was added and the day before
    // count as played and are never filled again.
    function badgeAdoptLegacyGrant() {
        const legacy = badges.legacyGrant, user = badges.user;
        if (!legacy || !user) return;
        badges.legacyGrant = null;
        if (badges.grants[user]) return;
        const day = new Date(legacy.at), start = new Date(day.getFullYear(), day.getMonth(), day.getDate()).getTime(), days = {};
        days[badgeDayKey(start)] = -1; days[badgeDayKey(badgeDayBefore(start))] = -1;
        badges.grants[user] = {at:legacy.at, hours:legacy.hours, recent:[[legacy.at, legacy.hours]], days};
        save();
    }
    function badgeGrantRecord() { badgeAdoptLegacyGrant(); return badges.user && badges.grants[badges.user] || {at:0, hours:0, recent:[], days:{}}; }
    // A day Bettercord played on in the background already has real-time play, so nothing is added to it later.
    function badgeMarkLiveDay(forUser) {
        const user = forUser || badges.user;
        if (!user) return;
        const key = badgeDayKey(Date.now()), record = badges.grants[user] || (badges.grants[user] = {at:0, hours:0, recent:[], days:{}});
        if (record.days[key] === -1) return;
        record.days[key] = -1;
        const keys = Object.keys(record.days).sort();
        if (keys.length > 800) keys.slice(0, keys.length - 800).forEach(k => { delete record.days[k]; });
        save();
    }
    // Hours left that still fit the play history, and everything those days could hold.
    function badgeGrantRoom() {
        const user = badges.user;
        if (!user) return {free:0, total:0};
        const record = badgeGrantRecord(), key = user + ":" + Math.floor(Date.now() / 3600000) + ":" + record.at + ":" + Object.keys(record.days).length;
        if (badges.roomCache && badges.roomCache.key === key) return badges.roomCache;
        let free = 0, total = 0;
        for (const day of badgeGrantDays(user)) {
            const done = record.days[badgeDayKey(day)] || 0;
            badgeDaySchedule(user, day).forEach((x, i) => { total += x.ms; if (done >= 0 && i >= done && badgeSessionFits(record, day, x)) free += x.ms; });
        }
        badges.roomCache = {key, free:Math.floor(free / 3600000), total:Math.floor(total / 3600000)};
        return badges.roomCache;
    }
    // A session from a past day can be sent only once it's over (with an hour to spare), and only if it doesn't run on
    // into a day Bettercord played live: late sessions of yesterday can reach past midnight.
    function badgeSessionFits(record, day, x) {
        const end = x.start + x.ms;
        if (end > Date.now() - 3600000) return false;
        return end <= day + BADGE_DAY_MS || record.days[badgeDayKey(end)] !== -1;
    }
    // Recent grants Discord may not show on the badge yet.
    function badgeGrantRecent() { const since = Date.now() - BADGE_GRANT_PENDING_MS; return badgeGrantRecord().recent.filter(r => r[0] > since); }
    // Hours the badge will show once Discord catches up: what it shows now, or what it showed when hours were last added
    // plus those hours, whichever is more, so hours that already show aren't counted twice. Test builds didn't save that
    // reading; their grants count from zero, which is where the badge stood before Bettercord had this feature.
    // null while Discord hasn't loaded the badge.
    function badgeGrantHave() {
        const info = badgeInfo("GAME_TIME");
        if (!info || info.current == null) return null;
        const recent = badgeGrantRecent();
        let have = info.current, after = 0;
        for (let i = recent.length - 1; i >= 0; i--) { after += recent[i][1]; have = Math.max(have, (recent[i][2] != null ? recent[i][2] : 0) + after); }
        return have;
    }
    function badgeGrantTopReached() { const have = badgeGrantHave(); return have != null && have >= BADGE_TIME_TOP || badgeGrantRecord().hours >= BADGE_TIME_TOP; }
    // Nothing can be added until Discord has loaded the badge: without its count, the 5,0 cap can't be checked.
    function badgeGrantLimit() {
        const have = badgeGrantHave(), room = badgeGrantRoom();
        if (have == null) return 0;
        return badgeGrantLimitFor(have, room);
    }
    function badgeGrantLimitFor(have, room) {
        return Math.max(0, Math.min(BADGE_GRANT_MAX, room.free, room.total - have, BADGE_TIME_TOP - have, BADGE_TIME_TOP - badgeGrantRecord().hours));
    }
    function badgeGrantWait() { return Math.max(0, badgeGrantRecord().at + BADGE_GRANT_COOLDOWN_MS - Date.now()); }
    // When nothing fits only because hours added in the last 72 hours may not show yet: how long until they stop counting
    // on top of the badge. 0 when waiting wouldn't help.
    function badgeGrantPendingWait() {
        const recent = badgeGrantRecent(), info = badgeInfo("GAME_TIME");
        if (!recent.length || !info || info.current == null || badgeGrantLimitFor(info.current, badgeGrantRoom()) < 1) return 0;
        return Math.max(0, recent[recent.length - 1][0] + BADGE_GRANT_PENDING_MS - Date.now());
    }
    function badgeSessionEvents(game, start, ms) {
        const entry = {game, session:questUuidText(questUuid()), heartbeatAt:start};
        const first = badgeHeartbeat(entry, true, false), launch = badgeLaunch(entry);
        first.properties.client_track_timestamp = start; launch.properties.client_track_timestamp = start + 2000 + Math.floor(Math.random() * 8000);
        const last = badgeHeartbeat(entry, false, true);
        last.properties.duration_tracked_ms = ms; last.properties.client_track_timestamp = start + ms;
        return [first, launch, last];
    }
    // The next sessions to send, newest days first, until `hours` is reached, each with the game it's on. A few
    // favourite games get most of the time, the same ones every grant, like a real player's library.
    function badgeGrantPlan(user, hours, games, record) {
        const want = hours * 3600000, sessions = [];
        let sum = 0;
        for (const day of badgeGrantDays(user)) {
            if (sum >= want) break;
            const key = badgeDayKey(day), done = record.days[key] || 0;
            if (done < 0) continue;
            const plan = badgeDaySchedule(user, day);
            for (let i = done; i < plan.length && sum < want; i++) {
                const ms = Math.min(plan[i].ms, want - sum);
                // The last piece may be short, so a grant always adds exactly what was asked for.
                if (ms <= 0 || !badgeSessionFits(record, day, plan[i])) break;
                sessions.push({start:plan[i].start, ms, key, index:i}); sum += ms;
            }
        }
        const rank = id => badgeRandom(user + ":" + id)();
        const library = games.slice().sort((x, y) => rank(x.id) - rank(y.id)), weights = library.map((_, i) => 1 / Math.pow(i + 1, 1.1));
        const totalWeight = weights.reduce((a, b) => a + b, 0);
        sessions.sort((x, y) => x.start - y.start);
        for (const x of sessions) {
            const busy = new Set(sessions.filter(y => y !== x && y.game && y.start < x.start + x.ms && y.start + y.ms > x.start).map(y => y.game.id));
            let roll = badgeRandom(user + ":" + x.start)() * totalWeight, pick = 0;
            while (pick < library.length - 1 && roll > weights[pick]) { roll -= weights[pick]; pick++; }
            for (let i = 0; i < library.length; i++) {
                const game = library[(pick + i) % library.length], made = snowflakeMs(game.id);
                if (!busy.has(game.id) && !(made > x.start)) { x.game = game; break; }
            }
        }
        return sessions.filter(x => x.game);
    }
    async function badgeGrantHours(hours) {
        if (badges.granting || !badges.user) return false;
        hours = Math.floor(Math.min(Number(hours) || 0, badgeGrantLimit()));
        if (hours < 1 || badgeGrantWait() > 0) return false;
        const user = badges.user, info = badgeInfo("GAME_TIME"), shown = info && info.current != null ? Math.floor(info.current) : null;
        if (shown == null) return false;
        badges.granting = {done:0, total:hours}; badges.error = ""; backgroundSync(); notify("badges");
        const catalog = await badgeCatalog();
        const pool = BADGE_FALLBACK_GAMES.concat(catalog || []).filter((g, i, all) => badges.played.has(g.id) && all.findIndex(x => x.id === g.id) === i);
        const games = pool.length >= 3 ? pool : BADGE_FALLBACK_GAMES.slice(0, 12);
        const record = badgeGrantRecord(), sessions = badgeGrantPlan(user, hours, games, record), reached = {};
        let sent = 0, ok = sessions.length > 0;
        // Oldest first, like a desktop app sending what it saved while it was offline.
        for (let i = 0; i < sessions.length && ok && badges.user === user && !badges.switching; i += BADGE_GRANT_BATCH) {
            const batch = sessions.slice(i, i + BADGE_GRANT_BATCH);
            try {
                await badgeScience([].concat.apply([], batch.map(x => badgeSessionEvents(x.game, x.start, x.ms))), user);
                batch.forEach(x => { sent += x.ms; reached[x.key] = Math.max(reached[x.key] || 0, x.index + 1); });
                badges.granting.done = Math.floor(sent / 3600000); notify("badges");
            } catch (error) { ok = false; badgeProblem(error); }
            if (ok && i + BADGE_GRANT_BATCH < sessions.length) await questSleep(3000 + Math.floor(Math.random() * 4000));
        }
        const added = Math.floor(Math.round(sent) / 3600000);
        if (sent > 0) {
            // Days marked as played live while this grant was sending are kept.
            const now = Date.now(), days = Object.assign({}, record.days, (badges.grants[user] || {}).days);
            Object.keys(reached).forEach(key => { if (days[key] !== -1) days[key] = Math.max(days[key] || 0, reached[key]); });
            badges.grants[user] = {at:now, hours:record.hours + added, days,
                recent:record.recent.filter(r => r[0] > now - BADGE_GRANT_PENDING_MS).concat([[now, added, shown]]).slice(-10)};
            save();
        }
        badges.granting = null; backgroundSync(); notify("badges");
        return ok && added >= hours;
    }
    // A badge's progress from Discord's Badge Directory: tier name, how far along and what the next tier needs.
    function badgeInfo(key) {
        const store = badges.badgeStore || inspectedExport(8907, "default"), uid = badges.user || currentId();
        if (!store || typeof store.getBadgeById !== "function" || !uid) return null;
        const ids = inspectedExport(8792, "BadgeId"), id = ids && ids[key] != null ? ids[key] : key.toLowerCase();
        try {
            const badge = store.getBadgeById(id, uid);
            if (!badge) return null;
            const progress = typeof store.getSingleRequirementProgress === "function" ? store.getSingleRequirementProgress(id, uid) : null;
            const tier = typeof store.getCurrentTier === "function" ? store.getCurrentTier(id, uid) : null;
            const next = typeof store.getNextTier === "function" ? store.getNextTier(id, uid) : null;
            const current = progress && Number.isFinite(Number(progress.current)) ? Number(progress.current) : null;
            const goal = progress && Number(progress.threshold) > 0 ? Number(progress.threshold) : null;
            return {current, goal, tier:tier && tier.name || "", next:next && next.name || "", owned:!!badge.owned};
        } catch (_) { return null; }
    }
    function badgeShare() {
        const entry = badges.current;
        if (!entry || !badgeCycleOn()) return null;
        return Math.min(1, Math.max(0, (Date.now() - entry.startedAt) / (badgeCycleMinutes(settings.badgesCycleMinutes) * 60000)));
    }
    const BADGE_ROWS = [["GAME_TIME", 5980, "ClockIcon"], ["GAME_VARIETY", 7924, "GameControllerIcon"], ["ACCOUNT_AGE", 9278, "CalendarIcon"]];
    function badgeRowText(key, info) {
        const title = key === "GAME_TIME" ? tr("Hours Played") : key === "GAME_VARIETY" ? tr("Unique Games Played") : tr("Years Active");
        const vars = info ? {current:info.current, goal:info.goal} : null;
        const amount = !vars || vars.current == null || vars.goal == null ? null : key === "GAME_TIME" ? tr("{current} of {goal} hours", vars) :
            key === "GAME_VARIETY" ? tr("{current} of {goal} games", vars) : tr("{current} of {goal} days", vars);
        return {title, amount};
    }
    const BADGE_CARD_DARK = {card:{backgroundColor:"#2b2d31", borderRadius:16, paddingHorizontal:16, paddingVertical:14, gap:12},
        row:{flexDirection:"row", alignItems:"center", gap:12}, icon:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#4e50584d"},
        art:{width:40, height:40, borderRadius:10, backgroundColor:"#4e50584d"}, divider:{height:1, backgroundColor:"#ffffff0f"}};
    function badgeCardStyles() {
        return useThemed("badgeCards", c => ({card:cloneRecord(BADGE_CARD_DARK.card, {backgroundColor:c.CARD_BACKGROUND_DEFAULT}),
            row:BADGE_CARD_DARK.row, icon:cloneRecord(BADGE_CARD_DARK.icon, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            art:cloneRecord(BADGE_CARD_DARK.art, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}), divider:cloneRecord(BADGE_CARD_DARK.divider, {backgroundColor:c.BORDER_SUBTLE})}), BADGE_CARD_DARK);
    }
    function badgeText(text, variant, color, fallback) {
        const Text = inspectedExport(5762, "Text");
        return Text ? el(Text, {variant, color}, text) : el(RN.Text, {style:fallback}, text);
    }
    // One card with every badge: its icon, name and tier, how far along it is and a bar to the next tier.
    function badgeProgressCard(s, on) {
        const rows = BADGE_ROWS.map(([key, icon, iconName]) => {
            const info = badgeInfo(key), Icon = bcIcon(icon, iconName), text = badgeRowText(key, info);
            const counting = key === "GAME_TIME" ? on && settings.badgesGameTime : key === "GAME_VARIETY" ? on && settings.badgesUniqueGames : true;
            const detail = !info ? "" : text.amount || (info.tier ? tr("Top tier") : "");
            const tier = !info ? tr("Loading progress") : info.tier ? info.tier : tr("No tier yet");
            return el(RN.View, {key, style:{gap:2}},
                el(RN.View, {style:s.row},
                    el(RN.View, {style:s.icon}, el(Icon, {size:"sm"})),
                    el(RN.View, {style:{flex:1}},
                        badgeText(text.title, "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}),
                        badgeText(tier + (info && info.next ? "  \u2192  " + info.next : ""), "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:13})),
                    counting && !detail ? null : badgeText(counting ? detail : tr("Not counted"), "text-xs/semibold", "text-muted", {color:"#949ba4", fontSize:12, fontWeight:"600"})),
                info && info.current != null && info.goal != null ? el(BettercordProgress, {key:"bar:" + key, value:info.current / info.goal}) : null);
        });
        const out = [];
        rows.forEach((row, i) => { if (i) out.push(el(RN.View, {key:"d" + i, style:s.divider})); out.push(row); });
        return el(RN.View, {key:"progress", style:{gap:10}}, groupTitle("progressTitle", "Your badges"), el(RN.View, {style:s.card}, out));
    }
    // The card at the top: the game playing right now with its real art, when the next one starts and how many so far.
    function badgeNowCard(s) {
        const entries = badgeEntries(), entry = badges.current, game = entry && entry.game, url = badgeIconUrl(game, 128);
        const lines = [];
        if (entries.length > 1) lines.push(tr("Also playing {names}.", {names:entries.slice(1).map(e => e.game.name).join(", ")}));
        if (entry && badgeCycleOn() && !badgeVarietyDone()) {
            const left = Math.max(1, Math.ceil((badgeCycleMinutes(settings.badgesCycleMinutes) * 60000 - (Date.now() - entry.startedAt)) / 60000));
            lines.push(pl(left, "Next game in about {n} minute.", "Next game in about {n} minutes."));
        } else if (entry && badgeCycleOn()) lines.push(tr("All 100 games for the top tier are played, so games stay put now."));
        else if (entry) lines.push(tr("Counting play time on this game."));
        else if (!badgeNeedsGame()) lines.push(tr("Turn on Game time or Unique games below."));
        else lines.push(tr("Starts a game as soon as Discord is connected."));
        if (badges.played.size) lines.push(pl(badges.played.size, "{n} game played so far.", "{n} games played so far."));
        if (badges.granting) lines.push(tr("Adding {done} of {total} hours.", {done:badges.granting.done, total:badges.granting.total}));
        if (badges.error === "SAFE_MODE_BLOCKED") lines.push(tr("Paused by Quest Safe Mode (blocks desktop /activities and /science requests on a mobile token to reduce 401/40001 logout risk)."));
        else if (badges.error === 401 || badges.error === 403) lines.push(tr("Paused for sign-in ({code}). Re-toggle after signing in.", {code:badges.error}));
        else if (badges.error) lines.push(tr("Couldn't report to Discord. Will retry on the next heartbeat."));
        const leading = url && RN.Image ? el(RN.Image, {source:{uri:url, width:40, height:40}, style:s.art, accessibilityIgnoresInvertColors:true}) : null;
        const share = badgeVarietyDone() ? null : badgeShare();
        return statusCard("status", lines.join("\n"), {title:entry ? tr("Playing {name}", {name:game.name}) : badgeNeedsGame() ? tr("Getting a game ready") : tr("No games playing"),
            leading, IconComponent:leading ? null : bcIcon(badges.error ? 13482 : 7924, badges.error ? "ChatWarningIcon" : "GameControllerIcon"),
            footer:share != null ? el(BettercordProgress, {key:"cycle:" + game.id, value:share}) : null});
    }
    // The three questions everyone asks first: when a game counts, how fast hours add up, and why the badge lags behind.
    function badgeHowCard(s) {
        const rate = badgeGamesAtOnce();
        const rows = [
            [7924, "GameControllerIcon", tr("When a game counts"), tr("As soon as it starts.")],
            [5980, "ClockIcon", tr("How fast hours add up"), settings.badgesGameTime ?
                pl(rate, "{n} hour of game time for every hour Discord is open, even in the background.", "{n} hours of game time for every hour Discord is open, even in the background.") :
                tr("Turn on Game time to count hours.")],
            [9278, "CalendarIcon", tr("When you'll see it"), tr("Discord updates badges about once a day, so new games and hours show 12 to 72 hours later.")]];
        const out = [];
        rows.forEach(([icon, name, title, body], i) => {
            if (i) out.push(el(RN.View, {key:"d" + i, style:s.divider}));
            out.push(el(RN.View, {key:"r" + i, style:s.row},
                el(RN.View, {style:s.icon}, el(bcIcon(icon, name), {size:"sm"})),
                el(RN.View, {style:{flex:1, gap:2}},
                    badgeText(title, "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}),
                    badgeText(body, "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:13}))));
        });
        return el(RN.View, {key:"how", style:{gap:10}}, groupTitle("howTitle", "How it works"), el(RN.View, {style:s.card}, out));
    }
    // Add hours now: steps you can't rush through. Tick three statements, type a word, pick an amount, then confirm once
    // more in Discord's own dialog. Nothing is sent before that last confirm.
    const BADGE_GRANT_PRESETS = [25, 100, 250, 500];
    const BADGE_DANGER_DARK = {box:{borderRadius:16, padding:16, gap:12, borderWidth:1, borderColor:"#f23f43", backgroundColor:"#f23f431a"}};
    function BadgeGrantPanel(props) {
        const [step, setStep] = React.useState(0), [word, setWord] = React.useState(""), [hours, setHours] = React.useState(100), [checks, setChecks] = React.useState([false, false, false]);
        useSettings("badges");
        const ui = reviewUI(), s = props.s, Button = inspectedExport(5776, "Button"), Press = RN.Pressable || RN.View;
        const limit = badgeGrantLimit(), granting = badges.granting, keyword = tr("RISK");
        const danger = useThemed("badgeDanger", c => ({box:cloneRecord(BADGE_DANGER_DARK.box, {borderColor:c.BORDER_FEEDBACK_CRITICAL || "#f23f43",
            backgroundColor:c.BACKGROUND_FEEDBACK_CRITICAL || "#f23f431a"})}), BADGE_DANGER_DARK);
        const button = (key, text, onPress, disabled, variant) => Button ? el(Button, {key, text, size:"md", variant:variant || "primary", disabled:!!disabled,
                onPress:() => { haptic("SELECTION"); animateLayout(); onPress(); }}) :
            el(Press, {key, onPress:disabled ? undefined : onPress, accessibilityRole:"button", accessibilityLabel:text, style:{padding:12, borderRadius:20, alignItems:"center", backgroundColor:variant === "secondary" ? "#4e5058" : "#da373c", opacity:disabled ? 0.5 : 1}},
                el(RN.Text, {style:{color:"#ffffff", fontWeight:"600"}}, text));
        const title = text => badgeText(text, "text-md/bold", "text-feedback-critical", {color:"#f23f43", fontSize:16, fontWeight:"700"});
        const heading = text => badgeText(text, "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"});
        const body = text => badgeText(text, "text-sm/medium", "text-default", {color:"#dbdee1", fontSize:14});
        const check = (i, text) => el(Press, {key:"c" + i, accessibilityRole:"checkbox", accessibilityLabel:text, accessibilityState:{checked:checks[i]},
                style:{flexDirection:"row", gap:12, alignItems:"center", paddingVertical:4},
                onPress:() => { haptic("SELECTION"); const next = checks.slice(); next[i] = !next[i]; setChecks(next); }},
            el(RN.View, {style:{width:22, height:22, borderRadius:6, borderWidth:2, borderColor:checks[i] ? "#da373c" : "#80848e", backgroundColor:checks[i] ? "#da373c" : "transparent",
                alignItems:"center", justifyContent:"center"}}, checks[i] ? el(RN.Text, {style:{color:"#ffffff", fontSize:13, fontWeight:"800", lineHeight:15}}, "\u2713") : null),
            el(RN.View, {style:{flex:1}}, body(text)));
        if (granting) return el(RN.View, {style:[s.card, {gap:8}]},
            heading(tr("Adding hours")),
            body(tr("{done} of {total} hours sent. Keep Discord open.", {done:granting.done, total:granting.total})),
            el(BettercordProgress, {key:"grant", value:granting.total ? granting.done / granting.total : 0}));
        if (badgeGrantHave() == null) return el(RN.View, {style:[s.card, {gap:8}]},
            heading(tr("Loading progress")),
            button("close", tr("Close"), props.onClose, false, "secondary"));
        // Nothing left only when waiting won't help; otherwise say when hours can be added again.
        const wait = Math.max(badgeGrantWait(), limit < 1 && !badgeGrantTopReached() ? badgeGrantPendingWait() : 0);
        if (wait > 0 || limit < 1) return el(RN.View, {style:[s.card, {gap:8}]},
            heading(wait <= 0 ? tr("Nothing left to add") : tr("Come back tomorrow")),
            body(wait <= 0 ? (badgeGrantTopReached() ? tr("You're at the 5,000 hour top tier already.") : tr("Your past days are as full as real play gets. More room opens up every day.")) :
                pl(Math.ceil(wait / 3600000), "You can add more in {n} hour. Hours you added show within 72 hours.", "You can add more in {n} hours. Hours you added show within 72 hours.")),
            button("close", tr("Close"), props.onClose, false, "secondary"));
        if (step === 0) return el(RN.View, {style:danger.box},
            title(tr("Your account could be suspended or banned")),
            body(tr("Adding hours tells Discord you played games you never played. That breaks Discord's Terms of Service. People have reported accounts suspended for tools that do this, and hours added this way can't be taken back.")),
            body(tr("Nobody outside Discord knows how likely that is. It could happen right away, weeks later or never. Leaving this off and letting Bettercord play games in the background is much safer.")),
            check(0, tr("I understand this breaks Discord's rules.")),
            check(1, tr("I understand my account could be suspended or banned.")),
            check(2, tr("I understand added hours can't be removed.")),
            button("next", tr("Continue"), () => setStep(1), !checks.every(Boolean), "destructive"),
            button("cancel", tr("Cancel"), props.onClose, false, "secondary"));
        if (step === 1) {
            // Turkish İ/ı and typing in lower case both still match the word.
            const fold = text => String(text || "").trim().toUpperCase().replace(/[İı]/g, "I");
            const typed = fold(word) === fold(keyword);
            return el(RN.View, {style:danger.box},
                title(tr("Type {word} to continue", {word:keyword})),
                body(tr("This makes sure you read the warning.")),
                ui.TextInput ? el(ui.TextInput, {value:word, onChange:text => setWord(String(text || "")), autoCapitalize:"characters", autoCorrect:false, placeholder:keyword, maxLength:20}) :
                    el(RN.TextInput, {value:word, onChangeText:setWord, autoCapitalize:"characters", autoCorrect:false, placeholder:keyword, maxLength:20, style:{fontSize:16, padding:12, color:"#f2f3f5"}}),
                button("next", tr("Continue"), () => setStep(2), !typed, "destructive"),
                button("cancel", tr("Cancel"), props.onClose, false, "secondary"));
        }
        const amounts = BADGE_GRANT_PRESETS.filter(n => n <= limit), items = amounts.length ? amounts : [limit];
        const chosen = items.includes(hours) ? hours : items[Math.min(1, items.length - 1)];
        return el(RN.View, {style:danger.box},
            heading(tr("How many hours?")),
            body(tr("Smaller amounts look more like real play. You can add up to {max} hours once a day.", {max:limit})),
            body(tr("Room left that still looks like real play: {n} h. It grows every day.", {n:Math.max(0, Math.min(badgeGrantRoom().free, badgeGrantRoom().total - (badgeGrantHave() || 0)))})),
            bettercordSegmented({key:"grantHours", value:chosen, onChange:setHours, items:items.map(n => ({value:n, label:tr("{n} h", {n})}))}),
            body(tr("They're dated like real play: spread over your past days at afternoon, evening and weekend hours, with days off and never more than 2 games at once. Each time picks up on older days, so no day is filled twice. They show on your badge within 72 hours.")),
            button("grant", tr("Add {n} hours", {n:chosen}), () => confirmAction("Add hours now?",
                "Last chance. This can get your account suspended or banned, and it can't be undone.", "Add hours", () => { badgeGrantHours(chosen); }), chosen < 1, "destructive"),
            button("cancel", tr("Cancel"), props.onClose, false, "secondary"));
    }
    const BADGE_PINNED_GAME_SHEET = "BettercordBadgePinnedGame";
    function BadgePinnedGameSheet() {
        useSettings("badges");
        useLanguage();
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Button = inspectedExport(5776, "Button");
        const [query, setQuery] = React.useState("");
        const close = () => hideReviewSheet(ui, BADGE_PINNED_GAME_SHEET);
        const q = query.trim().toLowerCase();
        const excluded = badgesExcludedSet();
        const matches = BADGE_FALLBACK_GAMES.filter(g => g && (!q || String(g.name || "").toLowerCase().includes(q) || String(g.id).includes(q)));
        const pick = id => () => {
            haptic("SELECTION");
            setSetting("badgesPinnedGame", id);
            close();
        };
        const searchField = ui.TextInput
            ? el(ui.TextInput, {value:query, onChange:v => setQuery(String(v || "")), placeholder:tr("Search {n} games", {n:BADGE_FALLBACK_GAMES.length}), autoCorrect:false, autoCapitalize:"none"})
            : el(RN.TextInput, {value:query, onChangeText:setQuery, placeholder:tr("Search {n} games", {n:BADGE_FALLBACK_GAMES.length}), autoCorrect:false, autoCapitalize:"none", style:{fontSize:15, padding:10, color:"#f2f3f5"}});
        const header = ui.Header ? el(ui.Header, {title:tr("Pinned game"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        return serverEditScroll(ui, header, el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:14}},
            el(Group, {key:"search"},
                el(RN.View, {key:"inp", style:{paddingHorizontal:12, paddingVertical:8}}, searchField),
                Row ? el(Row, {key:"auto", label:(!settings.badgesPinnedGame ? "\u2713 " : "") + tr("Auto (rotate)"),
                    subLabel:tr("Picks games automatically from the catalog"), icon:rowIcon(7924, "GameControllerIcon"), onPress:pick("")}) : null,
                excluded.size && Row ? el(Row, {key:"clrex", label:tr("Clear excluded games ({n})", {n:excluded.size}),
                    subLabel:tr("Allows skipped games back into automatic rotation"), icon:rowIcon(13933, "RefreshIcon"), onPress:() => {
                        haptic("SELECTION");
                        setSetting("badgesExcludedGames", "");
                    }}) : null),
            el(Group, {key:"games", title:tr("Games ({n})", {n:matches.length})},
                matches.length && Row ? matches.map(g => {
                    const isEx = excluded.has(String(g.id));
                    return el(Row, {
                        key:"bg:" + g.id,
                        label:(settings.badgesPinnedGame === g.id ? "\u2713 " : "") + g.name + (isEx ? " (" + tr("Excluded") + ")" : ""),
                        subLabel:g.distributor ? g.distributor + " \u00b7 " + g.id : g.id,
                        icon:rowIcon(isEx ? 6984 : 7924, isEx ? "EyeSlashIcon" : "GameControllerIcon"),
                        trailing:Button ? el(Button, {text:tr(isEx ? "Include" : "Exclude"), size:"sm", variant:isEx ? "destructive" : "secondary", onPress:() => {
                            haptic("SELECTION");
                            badgesToggleExcluded(g.id);
                        }}) : null,
                        onPress:pick(g.id)
                    });
                }) : statusCard("empty", "No matching games found.", {IconComponent:bcIcon(7924, "GameControllerIcon")}))));
    }
    function BadgeSettings() {
        useSettings("badges");
        useLanguage();
        React.useEffect(() => { if (enabled("badges")) badgeRefreshDirectory(false); }, []);
        const [advanced, setAdvanced] = React.useState(false), [granting, setGranting] = React.useState(false);
        const ui = reviewUI(), s = badgeCardStyles();
        if (!RN) return null;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, on = enabled("badges"), Button = inspectedExport(5776, "Button");
        const consent = on ? badgeConsented() : null;
        const groups = [
            riskCard("risk", "Discord doesn't allow reporting games you aren't playing, so this could get your account suspended or banned. Use it at your own risk."),
            on ? badgeNowCard(s) : offCard("status", bcIcon(9451, "TrophyIcon"), "badges"),
            consent === false ? statusCard("consent", "Discord only counts games toward these badges while \"Use data to personalize my Discord experience\" is on.",
                {title:tr("Personalization is off"), IconComponent:bcIcon(13482, "ChatWarningIcon"),
                 trailing:Button ? el(Button, {text:tr("Turn on"), size:"sm", variant:"primary", onPress:() => { haptic("SELECTION"); badgeTurnOnPersonalization(); }}) : null}) : null,
            // Off, progress never loads, so the card would only say "Loading progress" three times.
            on || BADGE_ROWS.some(([key]) => badgeInfo(key)) ? badgeProgressCard(s, on) : null,
            on ? badgeHowCard(s) : null,
            el(Group, {key:"types", title:tr("What to count")},
                switchRow(Switch, "badgesGameTime", "Game time", "Plays games in the background, toward Hours Played.", rowIcon(5980, "ClockIcon")),
                switchRow(Switch, "badgesUniqueGames", "Unique games", "Switches to a game you haven't played yet, toward Unique Games Played.", rowIcon(7924, "GameControllerIcon")),
                switchRow(Switch, "badgesHideNsfw", "Hide NSFW games", "Skips adult/NSFW titles when picking games automatically.", rowIcon(10895, "ShieldIcon")),
                ui.TableRow ? el(ui.TableRow, {key:"pinnedGame", label:tr("Pinned game"),
                    subLabel:settings.badgesPinnedGame ? ((BADGE_FALLBACK_GAMES.find(g => g.id === settings.badgesPinnedGame) || {}).name || settings.badgesPinnedGame) : tr("Auto (rotate)"),
                    icon:rowIcon(7924, "GameControllerIcon"), onPress:() => {
                        haptic("SELECTION");
                        if (typeof ui.showSheet === "function") {
                            ui.showSheet({key:BADGE_PINNED_GAME_SHEET, content:el(BadgePinnedGameSheet, {}), stackingBehavior:"stack"});
                        } else {
                            const opts = [{label:tr("Auto (rotate)"), onPress:() => setSetting("badgesPinnedGame", "")}]
                                .concat(BADGE_FALLBACK_GAMES.slice(0, 12).map(g => ({label:g.name, onPress:() => setSetting("badgesPinnedGame", g.id)})));
                            openSimpleSheet("bettercord-badge-game", tr("Pinned game"), opts);
                        }
                    }}) : null,
                badgesExcludedSet().size && ui.TableRow ? actionRow(ui, "excludedGames", tr("Excluded games ({n})", {n:badgesExcludedSet().size}),
                    tr("Tap to allow all excluded games back into automatic rotation"), () => {
                        haptic("SELECTION");
                        setSetting("badgesExcludedGames", "");
                        reviewToast(ui, "Excluded games cleared", bcIcon(7683, "CircleCheckIcon"));
                    }, false, false, rowIcon(6984, "EyeSlashIcon")) : null),
            settings.badgesGameTime ? el(RN.View, {key:"atOnce", style:{gap:10}},
                groupTitle("atOnceTitle", "Games at once"),
                bettercordSegmented({key:"atOnceSeg", value:badgeAtOnce(settings.badgesGamesAtOnce), disabled:!on, onChange:value => setSetting("badgesGamesAtOnce", value),
                    items:BADGE_AT_ONCE.map(n => ({value:n, label:pl(n, "{n} game", "{n} games")}))})) : null,
            settings.badgesUniqueGames ? el(PresetOrCustom, {key:"cycle", title:"Switch games every", value:settings.badgesCycleMinutes, disabled:!on,
                min:BADGE_CYCLE_MIN, max:BADGE_CYCLE_MAX, placeholder:15,
                inputLabel:tr("Minutes, {min} to {max}", {min:BADGE_CYCLE_MIN, max:BADGE_CYCLE_MAX}),
                format:n => tr("{n} min", {n}),
                onChange:value => setSetting("badgesCycleMinutes", value),
                presets:BADGE_CYCLE_PRESETS.map(n => ({value:n, label:tr("{n} min", {n})})),
                hint:"Every 15 minutes reaches all 100 games for the top tier in about a day. After that, games stop switching."}) : null,
            on ? el(Group, {key:"actions", title:tr("Manage")},
                badges.current && badgeCycleOn() && !badgeVarietyDone() ? actionRow(ui, "next", "Switch to the next game now", null, () => { haptic("SELECTION"); badgeNextGame(); }, false, false, rowIcon(7924, "GameControllerIcon")) : null,
                actionRow(ui, "refresh", "Refresh badge progress", "Discord can take a day or two to add new play time.", () => { haptic("SELECTION"); badgeRefreshDirectory(true); }, false, false, rowIcon(13933, "RefreshIcon")),
                actionRow(ui, "advanced", advanced ? "Hide advanced" : "Advanced", advanced ? null : "Add hours now. Risky.", () => { haptic("SELECTION"); animateLayout(); setAdvanced(!advanced); setGranting(false); }, false, false, rowIcon(17764, "WrenchIcon"))) : null,
            on && advanced ? el(RN.View, {key:"advancedBox", style:{gap:10}},
                groupTitle("advancedTitle", "Add hours now"),
                granting || badges.granting ? el(BadgeGrantPanel, {key:"panel", s, onClose:() => { animateLayout(); setGranting(false); }}) :
                    el(RN.View, {style:[s.card, {gap:10}]},
                        badgeText(tr("Get game time right away instead of waiting for it."), "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}),
                        badgeText(badgeGrantRecent().length ? tr("Last time you added {n} hours. They show on your badge within 72 hours.", {n:badgeGrantRecent().slice(-1)[0][1]}) :
                            tr("This is the risky way, so it asks you to confirm three times."), "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:13}),
                        Button ? el(Button, {text:tr("Add hours now"), size:"md", variant:"destructive", onPress:() => { haptic("SELECTION"); animateLayout(); setGranting(true); }}) : null)) : null,
            footnote("note", "Games are reported as Discord for Windows sees them, without installing or opening anything. Years Active grows with your account's age, so there's nothing to report for it.")];
        return settingsBody(ui, groups);
    }
    // Motion, from React Native's own Animated and LayoutAnimation. Opacity, position and scale run on the native
    // driver, so nothing extra runs in JS while a page animates. Without them, or with Android's "Remove animations"
    // on, everything simply shows at once.
    let reduceMotion = false, reduceMotionAsked = false;
    function motion() {
        const A = RN && RN.Animated;
        if (!A || typeof A.timing !== "function" || typeof A.Value !== "function") return null;
        if (!reduceMotionAsked) {
            reduceMotionAsked = true;
            const info = RN.AccessibilityInfo;
            try { if (info && typeof info.isReduceMotionEnabled === "function") Promise.resolve(info.isReduceMotionEnabled()).then(on => { reduceMotion = !!on; }, () => {}); } catch (_) { void _; }
            try { if (info && typeof info.addEventListener === "function") info.addEventListener("reduceMotionChanged", on => { reduceMotion = !!on; }); } catch (_) { void _; }
        }
        return A;
    }
    // The next layout change on screen eases into place instead of jumping: rows that appear, a bar that widens.
    function animateLayout() {
        const mult = typeof smoothAnimMult === "function" ? smoothAnimMult() : 1;
        if (reduceMotion || mult < 0.6) return;
        const animate = RN && RN.LayoutAnimation;
        if (!animate || typeof animate.configureNext !== "function") return;
        const ms = Math.max(1, Math.round(200 * mult));
        try { animate.configureNext(typeof animate.create === "function" ? animate.create(ms, "easeInEaseOut", "opacity") : animate.Presets.easeInEaseOut); } catch (_) { void _; }
    }
    function easeOut() { const E = RN && RN.Easing; try { return E && E.out && E.cubic ? E.out(E.cubic) : undefined; } catch (_) { return undefined; } }
    // An option page's groups rise into place one after another when the page opens, and a row group that
    // appears later (Manage, a hex box) fades in the same way.
    function BettercordReveal(props) {
        const A = motion(), ref = React.useRef(null);
        const mult = typeof smoothAnimMult === "function" ? smoothAnimMult() : 1;
        const instant = reduceMotion || mult < 0.7;
        if (!ref.current && A) {
            const value = new A.Value(instant ? 1 : 0);
            ref.current = {value, instant, style:{opacity:value, transform:[{translateY:value.interpolate({inputRange:[0, 1], outputRange:[14, 0]})}]}};
        }
        React.useEffect(() => {
            const state = ref.current;
            if (!state || state.instant) return undefined;
            const delay = Math.min(props.index || 0, 6) * Math.round(40 * mult);
            const useSpring = settings.smoothAnimationsFeel !== "crisp" && typeof A.spring === "function";
            const run = useSpring
                ? A.spring(state.value, {toValue:1, tension:140, friction:16, delay, useNativeDriver:true})
                : A.timing(state.value, {toValue:1, duration:Math.max(1, Math.round(180 * mult)), delay, easing:easeOut(), useNativeDriver:true});
            run.start();
            return () => { run.stop(); state.value.setValue(1); };
        }, []);
        return ref.current ? el(A.View, {style:ref.current.style}, props.children) : props.children;
    }
    // A check mark or choice that pops in with a small spring when it's picked.
    function PopIn(props) {
        const A = motion(), ref = React.useRef(null);
        if (!ref.current && A) {
            const value = new A.Value(reduceMotion ? 1 : 0);
            ref.current = {value, style:{opacity:value.interpolate({inputRange:[0, 1], outputRange:[0, 1], extrapolate:"clamp"}),
                transform:[{scale:value.interpolate({inputRange:[0, 1], outputRange:[0.4, 1]})}]}};
        }
        React.useEffect(() => {
            const state = ref.current;
            if (!state || reduceMotion || typeof A.spring !== "function") { if (state) state.value.setValue(1); return undefined; }
            const run = A.spring(state.value, {toValue:1, speed:20, bounciness:12, useNativeDriver:true});
            run.start();
            return () => run.stop();
        }, []);
        return ref.current ? el(A.View, {style:ref.current.style, pointerEvents:"none"}, props.children) : props.children;
    }
    function popIn(key, child) { return child ? el(PopIn, {key}, child) : child; }
    // Steps that type text into a preview's message box one letter at a time.
    function typeSteps(text, set, ms) { return Array.from(text).map((_, i) => [ms || 70, () => set(text.slice(0, i + 1))]); }
    // Where the demo's finger taps: a soft circle that grows and fades once each time it mounts (key it on the tap).
    function TapRipple(props) {
        const A = motion(), ref = React.useRef(null);
        if (!ref.current && A) ref.current = new A.Value(0);
        React.useEffect(() => {
            const value = ref.current;
            if (!value || reduceMotion) return undefined;
            const run = A.timing(value, {toValue:1, duration:420, easing:easeOut(), useNativeDriver:true});
            run.start();
            return () => run.stop();
        }, []);
        const base = Object.assign({position:"absolute", width:34, height:34, borderRadius:17, backgroundColor:"#ffffff"}, props.at || {right:22, top:14});
        if (!ref.current) return el(RN.View, {pointerEvents:"none", style:[base, {opacity:0.25}]});
        return el(A.View, {pointerEvents:"none", style:[base, {opacity:ref.current.interpolate({inputRange:[0, 1], outputRange:[0.45, 0]}),
            transform:[{scale:ref.current.interpolate({inputRange:[0, 1], outputRange:[0.5, 1.7]})}]}]});
    }
    function tapRipple(pulse, who, at) { return pulse && pulse.who === who ? el(TapRipple, {key:"tap:" + pulse.id, at}) : null; }
    // A preview that plays (Watch) is a short video: a story is a list of [wait ms, step, caption?]. Each caption stays up long enough
    // to read (storyPlan stretches the wait before the next one), the clock ticks once a second, and a bar under the
    // preview shows where it is, how long it is, and lets you pause or start over. It loops, and starts over when the
    // options below change. Its timers end when the feature is turned off or you leave the page.
    function readMs(text) { return Math.max(2400, Math.min(5000, 1500 + 55 * String(text || "").length)); }
    function storyPlan(list) {
        const out = list.filter(Boolean).map(step => step.slice());
        let last = null, since = 0;
        out.forEach(step => {
            if (step[2] && last !== null && since + step[0] < readMs(last)) step[0] += readMs(last) - since - step[0];
            if (step[2]) { last = step[2]; since = 0; } else since += step[0];
        });
        if (last !== null && since < readMs(last)) out.push([readMs(last) - since, () => {}]);
        return out;
    }
    function useStory(active, build, deps) {
        const [view, setView] = React.useState({t:0, total:0, caption:"", chapter:0, chapters:[], playing:true, segment:null});
        const control = React.useRef({});
        React.useEffect(() => {
            if (!active) return undefined;
            const plan = storyPlan(build()), at = [];
            let sum = 0;
            plan.forEach(step => { sum += step[0]; at.push(sum); });
            const total = sum, chapters = plan.map((step, i) => step[2] ? at[i] : null).filter(x => x !== null);
            const st = {i:0, t:0, timer:undefined, cancelled:false, paused:false, caption:"", chapter:0, seg:0};
            const syncZero = () => {
                while (st.i < plan.length && at[st.i] <= st.t) {
                    const step = plan[st.i++];
                    if (step[2]) { st.caption = step[2]; st.chapter++; }
                    try { step[1](); } catch (_) { void _; }
                }
            };
            const show = segment => setView({t:st.t, total, caption:st.caption, chapter:st.chapter, chapters, playing:!st.paused, segment});
            const stop = () => { if (st.timer !== undefined && global.clearTimeout) global.clearTimeout(st.timer); st.timer = undefined; };
            const schedule = () => {
                if (st.cancelled || st.paused) return;
                syncZero();
                const due = st.i < at.length ? at[st.i] : total, target = Math.min(due, Math.floor(st.t / 1000) * 1000 + 1000);
                const wait = Math.max(0, target - st.t);
                show({from:st.t, to:target, ms:wait, id:++st.seg});
                st.timer = later(() => {
                    st.timer = undefined;
                    if (st.cancelled) return;
                    st.t = target;
                    syncZero();
                    if (st.i >= plan.length) { st.i = 0; st.t = 0; st.caption = ""; st.chapter = 0; syncZero(); }
                    schedule();
                }, wait, false);
            };
            control.current = {
                pause() { if (st.paused) return; st.paused = true; stop(); show(null); },
                play() { if (!st.paused) return; st.paused = false; schedule(); },
                replay() { stop(); st.i = 0; st.t = 0; st.caption = ""; st.chapter = 0; st.paused = false; schedule(); }
            };
            schedule();
            return () => { st.cancelled = true; stop(); control.current = {}; };
        }, [active].concat(deps || []));
        return cloneRecord(view, {pause:() => control.current.pause && control.current.pause(),
            play:() => control.current.play && control.current.play(), replay:() => control.current.replay && control.current.replay()});
    }
    function clockText(ms) { const sec = Math.round(ms / 1000); return Math.floor(sec / 60) + ":" + String(sec % 60).padStart(2, "0"); }
    const PREVIEW_CHROME_DARK = {
        header:{flexDirection:"row", alignItems:"center", gap:8, paddingHorizontal:8, height:48, borderBottomWidth:1, borderBottomColor:"#ffffff0f"},
        headerPill:{width:32, height:32, borderRadius:16, alignItems:"center", justifyContent:"center", backgroundColor:"#2b2d31"},
        title:{color:"#f2f3f5", fontSize:16, fontWeight:"700"}, sub:{color:"#949ba4", fontSize:12}, icon:{color:"#b5bac1"}, iconMuted:{color:"#80848e"},
        inputRow:{flexDirection:"row", alignItems:"center", gap:8, paddingHorizontal:8, paddingTop:8, paddingBottom:8},
        round:{width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center", backgroundColor:"#2b2d31"},
        emojiBtn:{width:44, height:44, borderRadius:22, alignItems:"center", justifyContent:"center", backgroundColor:"#2b2d31"},
        pill:{flex:1, minHeight:40, borderRadius:20, paddingHorizontal:14, flexDirection:"row", alignItems:"center", gap:10, backgroundColor:"#2b2d31"},
        send:{width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f2"},
        bar:{flexDirection:"row", alignItems:"center", gap:8, paddingHorizontal:16, paddingVertical:8, backgroundColor:"#232428", borderTopWidth:1, borderTopColor:"#ffffff0f", borderBottomWidth:1, borderBottomColor:"#ffffff0f"},
        barDivider:{width:1, height:16, backgroundColor:"#ffffff14"},
        brand:{backgroundColor:"#5865f2"}, brandText:{color:"#ffffff"}, brandFg:{color:"#5865f2"},
        secondary:{backgroundColor:"#4e505899"}, secondaryText:{color:"#f2f3f5"},
        segTrack:{backgroundColor:"#1e1f22"}, segIndicator:{backgroundColor:"#4e5058"},
        searchField:{backgroundColor:"#111214"}, pickerCatBar:{backgroundColor:"#2b2d31", borderTopColor:"#ffffff0f"},
        sheet:{backgroundColor:"#232428", borderTopLeftRadius:16, borderTopRightRadius:16, paddingTop:8, paddingBottom:4},
        sheetRow:{backgroundColor:"#2b2d31", borderColor:"#ffffff0f"}, modal:{backgroundColor:"#313338", borderRadius:16, padding:16, gap:12}, scrim:{backgroundColor:"#000000a6"},
        strip:{backgroundColor:"#4e50581a", borderTopWidth:1, borderTopColor:"#ffffff0f"}, track:{backgroundColor:"#4e505899"}, fill:{backgroundColor:"#5865f2"},
        mention:{backgroundColor:"#5865f23d", color:"#c9cdfb"}, category:{color:"#949ba4", fontSize:13, fontWeight:"600"},
        channel:{color:"#949ba4"}, selected:{backgroundColor:"#4e505866"}, card:{backgroundColor:"#2b2d31", borderColor:"#ffffff14"}};
    function usePreviewChrome() {
        return useThemed("previewChrome", c => ({
            header:cloneRecord(PREVIEW_CHROME_DARK.header, {borderBottomColor:c.MOBILE_HEADER_BORDER || c.BORDER_SUBTLE}),
            headerPill:cloneRecord(PREVIEW_CHROME_DARK.headerPill, {backgroundColor:c.REDESIGN_BUTTON_TERTIARY_BACKGROUND || c.BACKGROUND_BASE_LOW || c.BACKGROUND_MOD_SUBTLE}),
            title:cloneRecord(PREVIEW_CHROME_DARK.title, {color:c.MOBILE_TEXT_HEADING_PRIMARY || c.TEXT_STRONG}),
            sub:cloneRecord(PREVIEW_CHROME_DARK.sub, {color:c.TEXT_MUTED}),
            icon:{color:c.MOBILE_HEADER_ICON_DEFAULT || c.INTERACTIVE_ICON_DEFAULT}, iconMuted:{color:c.ICON_MUTED || c.TEXT_SUBTLE},
            inputRow:PREVIEW_CHROME_DARK.inputRow,
            round:cloneRecord(PREVIEW_CHROME_DARK.round, {backgroundColor:c.CHAT_INPUT_ACTION_BUTTON_BACKGROUND || c.BACKGROUND_MOD_SUBTLE}),
            emojiBtn:cloneRecord(PREVIEW_CHROME_DARK.emojiBtn, {backgroundColor:c.MOBILE_EMOJI_BUTTON_BACKGROUND || c.CARD_BACKGROUND_DEFAULT || c.BACKGROUND_MOD_SUBTLE}),
            pill:cloneRecord(PREVIEW_CHROME_DARK.pill, {backgroundColor:c.REDESIGN_CHAT_INPUT_BACKGROUND || c.CHAT_INPUT_BACKGROUND}),
            send:cloneRecord(PREVIEW_CHROME_DARK.send, {backgroundColor:c.CHAT_INPUT_SEND_BUTTON_ACTIVE_BACKGROUND || c.BACKGROUND_BRAND}),
            bar:cloneRecord(PREVIEW_CHROME_DARK.bar, {backgroundColor:c.MOBILE_FLOATING_ACCESSORY_BACKGROUND || c.BACKGROUND_MOD_SUBTLE, borderTopColor:c.BORDER_MUTED || c.BORDER_SUBTLE, borderBottomColor:c.BORDER_MUTED || c.BORDER_SUBTLE}),
            barDivider:cloneRecord(PREVIEW_CHROME_DARK.barDivider, {backgroundColor:c.BORDER_SUBTLE}),
            brand:{backgroundColor:c.BACKGROUND_BRAND}, brandText:{color:c.CONTROL_BRAND_FOREGROUND_NEW || c.WHITE || "#ffffff"},
            brandFg:{color:c.CONTROL_BRAND_FOREGROUND || c.TEXT_BRAND || c.BACKGROUND_BRAND || "#5865f2"},
            secondary:{backgroundColor:c.CONTROL_SECONDARY_BACKGROUND_DEFAULT}, secondaryText:{color:c.CONTROL_SECONDARY_TEXT_DEFAULT},
            segTrack:{backgroundColor:c.MOBILE_SEGMENTED_CONTROL_BACKGROUND || c.BACKGROUND_BASE_LOWEST},
            segIndicator:{backgroundColor:c.MOBILE_SEGMENTED_CONTROL_INDICATOR_BACKGROUND || c.BACKGROUND_MOD_STRONG},
            searchField:{backgroundColor:c.INPUT_BACKGROUND_DEFAULT || c.BACKGROUND_BASE_LOWEST},
            pickerCatBar:{backgroundColor:c.BACKGROUND_SURFACE_HIGH || c.CARD_BACKGROUND_DEFAULT, borderTopColor:c.BORDER_SUBTLE},
            sheet:cloneRecord(PREVIEW_CHROME_DARK.sheet, {backgroundColor:c.MOBILE_ACTIONSHEET_BACKGROUND || c.BACKGROUND_BASE_LOW}),
            sheetRow:{backgroundColor:c.CARD_BACKGROUND_DEFAULT, borderColor:c.BORDER_SUBTLE}, modal:cloneRecord(PREVIEW_CHROME_DARK.modal, {backgroundColor:c.MODAL_BACKGROUND}),
            scrim:{backgroundColor:c.BACKGROUND_SCRIM}, strip:cloneRecord(PREVIEW_CHROME_DARK.strip, {backgroundColor:c.BACKGROUND_MOD_SUBTLE, borderTopColor:c.BORDER_SUBTLE}),
            track:{backgroundColor:c.PROGRESSBAR_TRACK_BACKGROUND || c.BACKGROUND_MOD_STRONG}, fill:{backgroundColor:c.PROGRESSBAR_INDICATOR_BACKGROUND || c.BACKGROUND_BRAND},
            mention:{backgroundColor:c.MENTION_BACKGROUND, color:c.MENTION_FOREGROUND},
            category:cloneRecord(PREVIEW_CHROME_DARK.category, {color:c.TEXT_SUBTLE || c.TEXT_MUTED}), channel:{color:c.CHANNELS_DEFAULT || c.TEXT_MUTED},
            selected:{backgroundColor:c.MOBILE_CHANNEL_ITEM_BACKGROUND_SELECTED || c.BACKGROUND_MOD_NORMAL}, card:{backgroundColor:c.CARD_BACKGROUND_DEFAULT, borderColor:c.BORDER_MUTED || c.BORDER_SUBTLE}}),
            PREVIEW_CHROME_DARK);
    }
    // Discord's channel header: back arrow, the channel (or person) with its small right chevron, and circular 32px action buttons on the right.
    function previewHeader(k, props) {
        const Back = bcIcon(6889, "ArrowLargeLeftIcon"), Hash = bcIcon(17968, "HashmarkIcon"), Chevron = bcIcon(7720, "ChevronSmallRightIcon");
        return el(RN.View, {key:"header", style:k.header},
            el(RN.View, {style:{width:32, height:32, alignItems:"center", justifyContent:"center"}}, el(Back, {size:"md", color:k.icon.color})),
            el(RN.View, {style:{flex:1, flexDirection:"row", alignItems:"center", gap:8}},
                props.leading || el(Hash, {size:"sm", color:k.iconMuted.color}),
                el(RN.View, {style:{flex:1, flexDirection:"row", alignItems:"center", gap:4}},
                    el(RN.Text, {style:k.title, numberOfLines:1}, props.title),
                    props.badges || null,
                    el(Chevron, {size:"xxs", color:k.iconMuted.color}))),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8}},
                (props.icons || [[6798, "ThreadIcon"], [7422, "MagnifyingGlassIcon"]]).map(([id, name]) =>
                    el(RN.View, {key:name, style:k.headerPill}, el(bcIcon(id, name), {size:"sm", color:k.icon.color})))));
    }
    // Discord's message bar: the + button, the text pill with its gift and emoji/keyboard buttons, then the mic, or Send once there's text.
    function previewInput(k, s, props) {
        const Plus = bcIcon(10074, "PlusLargeIcon"), Gift = bcIcon(12617, "GiftIcon"),
            Expr = props.pickerOpen ? bcIcon(11534, "KeyboardIcon") : bcIcon(9528, "ReactionIcon"),
            Mic = bcIcon(12665, "MicrophoneIcon"), Send = bcIcon(5969, "SendMessageIcon"), Press = RN.Pressable || RN.View, text = props.text || "";
        const showGift = !text && !(features.hideAnything && spotHidden("chat.gift"));
        const exprIcon = el(RN.View, {style:{justifyContent:"center", alignItems:"center"}},
            el(Expr, {size:"sm", color:props.pickerOpen ? s.name.color : k.icon.color}), props.smileRipple || null);
        return el(RN.View, {key:"input"}, props.bar || null, props.above || null,
            el(RN.View, {style:k.inputRow},
                el(RN.View, {style:k.round}, el(Plus, {size:"sm", color:k.icon.color})),
                el(RN.View, {style:k.pill}, el(RN.Text, {style:[text ? s.text : s.muted, {flex:1, fontSize:15}], numberOfLines:1}, text || props.placeholder),
                    showGift ? el(Gift, {size:"sm", color:k.icon.color}) : null,
                    props.onSmile ? el(Press, {onPress:props.onSmile, accessibilityRole:"button",
                        accessibilityLabel:tr(props.pickerOpen ? "Close expression picker" : "Open expression picker"),
                        hitSlop:{top:8, bottom:8, left:8, right:8}}, exprIcon) : exprIcon),
                text ? popIn("send", el(RN.View, {style:k.send}, el(Send, {size:"sm", color:k.brandText.color}))) :
                    el(RN.View, {style:k.round}, el(Mic, {size:"sm", color:k.icon.color}))));
    }
    // The bar above the message box while replying or editing (ChatInputContextBar 12137): what it is, the @ ON toggle + vertical divider on replies, and the close X.
    function previewBar(k, s, Icon, text, onClose, key, mention) {
        const X = bcIcon(6941, "XSmallIcon"), At = bcIcon(6815, "AtIcon"), Press = RN.Pressable || RN.View;
        return el(RN.View, {key:key || "bar", style:k.bar},
            Icon ? popIn("icon:" + text, el(Icon, {size:"xs", color:k.icon.color})) : null,
            el(RN.Text, {style:[s.muted, {flex:1, fontSize:14, fontWeight:"500"}], numberOfLines:1}, text),
            // mention === "off": the toggle as Reply without pinging leaves it, muted. It pops when it flips.
            mention ? popIn("mention:" + mention, el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:3}},
                el(At, {size:"xxs", color:mention === "off" ? k.iconMuted.color : k.brandFg.color}),
                el(RN.Text, {style:[mention === "off" ? s.muted : k.brandFg, {fontSize:12, fontWeight:"700"}]}, mention === "off" ? "OFF" : "ON"))) : null,
            mention && onClose ? el(RN.View, {style:[k.barDivider, {marginHorizontal:8}]}) : null,
            onClose ? el(Press, {onPress:onClose, accessibilityRole:"button", accessibilityLabel:tr("Cancel"), hitSlop:{top:8, bottom:8, left:8, right:8}},
                el(X, {size:"xs", color:k.icon.color})) : null);
    }
    // A preview's surface: Discord's chat colors, its header on top, and Watch's player strip at the bottom.
    function previewScreen(s, key, label, children, extra) {
        return el(RN.View, {key, style:[s.chat, {paddingVertical:0}], accessible:false, accessibilityLabel:tr(label)},
            extra && extra.header || null, el(RN.View, {style:{paddingVertical:4}}, children), extra && extra.footer || null);
    }
    // The progress bar of the player: glides from one tick to the next, stops where it is while paused.
    function StoryTrack(props) {
        const A = motion(), ref = React.useRef(null), story = props.story, k = props.k, total = story.total || 1;
        if (!ref.current && A) ref.current = new A.Value(0);
        const seg = story.segment;
        React.useEffect(() => {
            const value = ref.current;
            if (!value || !seg) return undefined;
            value.setValue(seg.from / total);
            if (reduceMotion || typeof A.timing !== "function") { value.setValue(seg.to / total); return undefined; }
            const run = A.timing(value, {toValue:seg.to / total, duration:seg.ms, useNativeDriver:false});
            run.start();
            return () => run.stop();
        }, [seg && seg.id]);
        const width = ref.current ? ref.current.interpolate({inputRange:[0, 1], outputRange:["0%", "100%"]}) : Math.round(story.t / total * 100) + "%";
        return el(RN.View, {style:[k.track, {flex:1, height:4, borderRadius:2, overflow:"hidden"}], accessible:true, accessibilityRole:"progressbar",
            accessibilityValue:{min:0, max:Math.round(total / 1000), now:Math.round(story.t / 1000)}},
            el(ref.current ? A.View : RN.View, {style:[k.fill, {position:"absolute", left:0, top:0, bottom:0, width}]}),
            story.chapters.map((at, i) => i ? el(RN.View, {key:"c" + i, style:{position:"absolute", top:0, bottom:0, width:2,
                left:(at / total * 100) + "%", backgroundColor:"#00000059"}}) : null));
    }
    // What Watch is showing (step 2 of 5), and the player: pause or play, the bar, the time, start over.
    function storyStrip(k, s, story) {
        const Press = RN.Pressable || RN.View, Play = bcIcon(7966, "PlayIcon"), Pause = bcIcon(8931, "PauseIcon"), Again = bcIcon(11006, "RetryIcon");
        const button = (key, Icon, label, onPress) => el(Press, {key, onPress, accessibilityRole:"button", accessibilityLabel:tr(label),
            hitSlop:{top:10, bottom:10, left:10, right:10}, style:{width:28, height:28, borderRadius:14, alignItems:"center", justifyContent:"center"}},
            el(Icon, {size:"xs", color:k.icon.color}));
        const steps = story.chapters.length;
        return el(RN.View, {key:"strip", style:[k.strip, {paddingHorizontal:12, paddingTop:10, paddingBottom:8, gap:8}]},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8, height:40}},
                steps ? el(RN.View, {style:[k.secondary, {borderRadius:8, paddingHorizontal:6, paddingVertical:2}]},
                    el(RN.Text, {style:[k.secondaryText, {fontSize:12, fontWeight:"700"}]}, Math.max(1, story.chapter) + "/" + steps)) : null,
                el(RN.View, {style:{flex:1, height:40, justifyContent:"center"}}, story.caption ? popIn("cap:" + story.caption,
                    el(RN.Text, {numberOfLines:2, style:[s.text, {fontSize:14, lineHeight:20}]}, story.caption)) : null)),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                story.playing ? button("pause", Pause, "Pause", story.pause) : button("play", Play, "Play", story.play),
                el(StoryTrack, {story, k}),
                el(RN.Text, {style:[s.muted, {fontSize:12, minWidth:72, textAlign:"right"}]}, clockText(story.t) + " / " + clockText(story.total)),
                button("again", Again, "Start over", story.replay)));
    }
    // A muted line under a preview.
    function previewCaption(s, text) {
        return text ? el(RN.View, {key:"hint", style:{paddingHorizontal:16, paddingTop:2}}, popIn("cap:" + text, el(RN.Text, {style:s.muted}, text))) : null;
    }
    // Shared by every option page: Discord's spacing and scrolling, with each group revealed in turn.
    // A row group whose rows Remove anything took away goes too, so no title is left over an empty space.
    function emptyGroup(group) {
        if (!features.hideAnything || !group || typeof group!=="object" || !group.props || !("children" in group.props) || !group.props.title) return false;
        const kids=[].concat(group.props.children);
        return kids.length>0 && kids.every(kid => !kid);
    }
    function settingsBody(ui,groups,scroll) {
        const shown=groups.filter(group => group && !emptyGroup(group)).map((group,i) => typeof group==="object" ?
            el(BettercordReveal,{key:group.key != null ? group.key : group.props && group.props.key != null ? group.props.key : "group"+i,index:i},group) : group);
        const body=ui.Stack ? el(ui.Stack,{style:{paddingTop:24,paddingBottom:36,paddingHorizontal:12},spacing:24},shown) :
            el(RN.View,{style:{paddingTop:24,paddingBottom:36,paddingHorizontal:12,gap:24}},shown);
        return RN.ScrollView ? el(RN.ScrollView,scroll || null,body) : body;
    }
    // Greyed out while the main switch is off, like the options on the Settings list.
    function switchRow(Switch,key,label,subLabel,icon) {
        const owner=featureFor(key);
        const row=Switch ? el(Switch,{key:owner === key && RISKY_FEATURES[key] ? key + ":" + riskCancels : key,label:tr(label),subLabel:subLabel && tr(subLabel),icon,value:settings[key],disabled:owner!==key && !settings[owner],
            onValueChange:value => { if (owner === key && RISKY_FEATURES[key]) { turnOnAsking(key, value); return; } animateLayout(); setSetting(key,value); }}) : null;
        if (!row || !features.hideAnything) return row;
        // Remove anything can take this switch off its page too.
        rowLabels.set(key,label);
        return spotHidden("row."+key) ? null : el(HideRow,{key,spot:"row."+key,child:row});
    }
    // One choice from a few: Discord's radio list (TableRadioGroup 6540 / TableRadioRow 6539), or check-marked rows.
    // Each choice may carry a fourth item, its row icon (rowIcon), like Discord's own radio lists.
    function radioGroup(ui,key,title,setting,on,choices,raw) {
        title=tr(title); if (!raw) choices=choices.map(([value,label,subLabel,icon]) => [value,tr(label),subLabel && tr(subLabel),icon]);
        const RadioGroup=inspectedExport(6946,"TableRadioGroup"), RadioRow=inspectedExport(6949,"TableRadioRow");
        if (RadioGroup && RadioRow) return el(RadioGroup,{key,title,value:settings[setting],onChange:value => { if (value!==settings[setting]) haptic("SELECTION"); setSetting(setting,value); }},
            choices.map(([value,label,subLabel,icon]) => el(RadioRow,{key:value,value,label,subLabel,icon,disabled:!on})));
        return el(ui.TableRowGroup || RN.View,{key,title},choices.map(([value,label,subLabel,icon]) => ui.TableRow &&
            el(ui.TableRow,{key:value,label:(settings[setting]===value ? "\u2713 " : "")+label,subLabel,icon,disabled:!on,onPress:() => setSetting(setting,value)})));
    }
    // Small muted text under a page's groups: what else to know, without a row of its own.
    function footnote(key,text) {
        text=tr(text);
        const Text=inspectedExport(5762,"Text");
        return el(RN.View,{key,style:{paddingHorizontal:16}},
            Text ? el(Text,{variant:"text-xs/medium",color:"text-muted"},text) : el(RN.Text,{style:{color:"#949ba4",fontSize:12}},text));
    }
    // Discord's color tokens (587 colors) are objects that only createStyles turns into real colors for the current
    // theme. Each style set is made once, so a mounted page always calls the same hooks; the fallback is the dark theme.
    const themedHooks = new Map();
    function useThemed(name, make, fallback) {
        if (!themedHooks.has(name)) {
            const ui = reviewUI(), c = ui.colors;
            let hook = null;
            if (typeof ui.createStyles === "function" && c) try { hook = ui.createStyles(make(c)); } catch (_) { hook = null; }
            themedHooks.set(name, hook);
        }
        const hook = themedHooks.get(name);
        let styles = null;
        if (hook) try { styles = hook(); } catch (_) { styles = null; }
        return styles || fallback;
    }
    const STATUS_CARD_DARK = {card:{backgroundColor:"#2b2d31", borderRadius:16, paddingHorizontal:16, paddingVertical:14, flexDirection:"row", alignItems:"center", gap:14},
        badge:{width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center", backgroundColor:"#4e50584d"},
        accent:{width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f229"}, accentIcon:{color:"#94a8ff"}};
    // The card at the top of an option page: an optional icon or avatars, a bold title line and the details under it.
    function BettercordStatusCard(props) {
        // Called straight from a page render (not as its own component), so its texts stay part of the page.
        const s = useThemed("statusCard", c => ({card:cloneRecord(STATUS_CARD_DARK.card, {backgroundColor:c.CARD_BACKGROUND_DEFAULT}),
            badge:cloneRecord(STATUS_CARD_DARK.badge, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            accent:cloneRecord(STATUS_CARD_DARK.accent, {backgroundColor:c.TOGGLEBUTTON_BACKGROUND_SELECTED || c.MENTION_BACKGROUND}),
            accentIcon:{color:c.ICON_BRAND || c.TEXT_BRAND}}), STATUS_CARD_DARK);
        const Text = inspectedExport(5762, "Text"), Icon = props.IconComponent, title = props.title, body = props.body;
        const line = (value, variant, color, fallback) => Text ? el(Text, {variant, color}, value) : el(RN.Text, {style:fallback}, value);
        return el(RN.View, {key:props.key, style:s.card, accessible:true},
            // The badge pops in when the page opens, and again whenever the card's state (its title) changes.
            popIn("badge:" + (title || ""), props.leading || (Icon ? el(RN.View, {style:props.accent ? s.accent : s.badge},
                el(Icon, props.accent ? {size:"md", color:s.accentIcon.color} : {size:"md"})) : null)),
            el(RN.View, {style:{flex:1, gap:2}},
                title ? line(title, "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}) : null,
                body ? line(body, "text-sm/medium", title ? "text-muted" : "text-default", {color:title ? "#949ba4" : "#dbdee1", fontSize:14}) : null,
                props.footer || null),
            props.trailing || null);
    }
    // A thin rounded progress bar in the theme's brand color that glides to each new value.
    function BettercordProgress(props) {
        const s = useThemed("progress", c => ({track:{height:6, borderRadius:3, overflow:"hidden", backgroundColor:c.BACKGROUND_MOD_STRONG || c.BACKGROUND_MOD_NORMAL},
            fill:{height:6, borderRadius:3, backgroundColor:c.BACKGROUND_BRAND || c.TEXT_BRAND}}),
            {track:{height:6, borderRadius:3, overflow:"hidden", backgroundColor:"#4e505899"}, fill:{height:6, borderRadius:3, backgroundColor:"#5865f2"}});
        const A = motion(), ref = React.useRef(null), share = Math.max(0, Math.min(1, Number(props.value) || 0));
        if (!ref.current && A) ref.current = new A.Value(reduceMotion ? share : 0);
        React.useEffect(() => {
            const value = ref.current;
            if (!value) return undefined;
            if (reduceMotion) { value.setValue(share); return undefined; }
            // Width can't run on the native driver; it's one small view, animated once per Quest update.
            const run = A.timing(value, {toValue:share, duration:600, easing:easeOut(), useNativeDriver:false});
            run.start();
            return () => run.stop();
        }, [share]);
        const width = ref.current ? ref.current.interpolate({inputRange:[0, 1], outputRange:["0%", "100%"]}) : Math.round(share * 100) + "%";
        return el(RN.View, {key:props.key, style:[s.track, {marginTop:8}], accessible:true, accessibilityRole:"progressbar",
            accessibilityValue:{min:0, max:100, now:Math.round(share * 100)}},
            el(ref.current ? A.View : RN.View, {style:[s.fill, {width}]}));
    }
    // A rounded card with live status, in the theme's card colors. extra: {title, IconComponent, leading}.
    function statusCard(key,text,extra) {
        return el(BettercordStatusCard, Object.assign({key,body:tr(text)},extra));
    }
    // Pages share one look for "off": a muted title and the hint to switch it on.
    // With the feature's key, the card carries Discord's own switch, so you can turn it on right here instead of going back to
    // Features. The page fills in below as it turns on (animateLayout), and the switch gives Discord's own haptic tick.
    // The switch already says it's off, so the card introduces the feature instead: its name and what it does, the same
    // words as its row on the Features list, with its icon in the brand color.
    function offCard(key,IconComponent,feature,force) {
        if (!force && feature && WRAPPED_FEATURE_PAGES.has(feature)) return null;
        const FormSwitch=feature && features[feature] ? inspectedExport(7713,"FormSwitch") : null;
        const row=feature && featureSearch.rows.find(entry => entry.key===feature);
        const title=row ? tr(row.title) : tr("Turned off");
        return el(BettercordStatusCard, {key,title,IconComponent,accent:true,body:row && row.hint ? tr(row.hint) : tr(FormSwitch ? "Turn it on here to start." : "Switch it on in Features to start."),
            trailing:FormSwitch ? el(FormSwitch,{key:"switch:"+riskCancels,value:false,accessibilityLabel:title,onValueChange:value => { if (!value) return; if (RISKY_FEATURES[feature]) { turnOnAsking(feature,true); return; } animateLayout(); setSetting(feature,true); }}) : null});
    }
    // A small chat surface for page previews, in the theme's chat colors (same tokens as the Message highlights one).
    const CHAT_PREVIEW_DARK = {chat:{borderRadius:16, overflow:"hidden", backgroundColor:"#1a1a1e", borderWidth:1, borderColor:"#ffffff14", paddingVertical:8},
        name:{color:"#f2f3f5", fontSize:15, fontWeight:"600"}, text:{color:"#dbdee1", fontSize:15, lineHeight:20}, muted:{color:"#949ba4", fontSize:12},
        faded:{color:"#949ba4", fontSize:14, textDecorationLine:"line-through"}, quote:{borderLeftWidth:4, borderColor:"#4e5058", paddingLeft:8, marginTop:4},
        link:{color:"#00a8fc", fontSize:12, fontWeight:"600"}};
    function useChatPreviewStyles() {
        return useThemed("chatPreview", c => ({chat:cloneRecord(CHAT_PREVIEW_DARK.chat, {backgroundColor:c.CHANNEL_BACKGROUND_DEFAULT || c.BACKGROUND_BASE_LOWER, borderColor:c.BORDER_SUBTLE}),
            name:cloneRecord(CHAT_PREVIEW_DARK.name, {color:c.TEXT_STRONG}), text:cloneRecord(CHAT_PREVIEW_DARK.text, {color:c.TEXT_DEFAULT}),
            muted:cloneRecord(CHAT_PREVIEW_DARK.muted, {color:c.TEXT_MUTED}), faded:cloneRecord(CHAT_PREVIEW_DARK.faded, {color:c.TEXT_MUTED}),
            quote:cloneRecord(CHAT_PREVIEW_DARK.quote, {borderColor:c.BORDER_STRONG}), link:cloneRecord(CHAT_PREVIEW_DARK.link, {color:c.TEXT_LINK || "#00a8fc"})}), CHAT_PREVIEW_DARK);
    }
    // One message in a preview: a 40px round letter avatar at 12px margin (64px start guideline), the name, timestamp (+8px) and body.
    function previewMessage(s, key, who, color, time, body, extra) {
        return el(RN.View, Object.assign({key, style:{paddingHorizontal:12, paddingVertical:6, flexDirection:"row", gap:12}}, extra),
            el(RN.View, {style:{width:40, height:40, borderRadius:20, backgroundColor:color, alignItems:"center", justifyContent:"center"}},
                el(RN.Text, {style:{color:"#ffffff", fontSize:16, fontWeight:"700"}}, who.slice(0, 1).toUpperCase())),
            el(RN.View, {style:{flex:1}},
                el(RN.View, {style:{flexDirection:"row", alignItems:"baseline", marginBottom:2}},
                    el(RN.Text, {style:extra && extra.nameColor ? [s.name, {color:extra.nameColor}] : s.name, numberOfLines:1}, who),
                    extra && extra.badges ? el(RN.View, {style:{marginLeft:4}}, extra.badges) : null,
                    el(RN.Text, {style:[s.muted, {marginLeft:8}]}, time)),
                body));
    }
    // Discord's own icon in a settings row (TableRowIcon 6465), the way its own settings pages show them.
    function rowIcon(id,name) {
        const RowIcon=inspectedExport(6869,"TableRowIcon");
        return RowIcon ? el(RowIcon,{IconComponent:bcIcon(id,name)}) : undefined;
    }
    // A group title on its own, above something that isn't a list of rows (TableRowGroupTitle 6542).
    function groupTitle(key,title) {
        const Title=inspectedExport(6948,"TableRowGroupTitle"), Text=inspectedExport(5762,"Text");
        return Title ? el(Title,{key,title:tr(title)}) : el(RN.View,{key,style:{paddingHorizontal:16}},
            Text ? el(Text,{variant:"text-sm/semibold",color:"text-muted"},tr(title)) : el(RN.Text,{style:{color:"#949ba4",fontSize:13,fontWeight:"600"}},tr(title)));
    }
    // The chosen pill of a segmented control, as one view that slides between choices with a soft spring.
    // It measures the track once; until then the pills draw their own background, so nothing ever flickers.
    const segmentMeasured = new Map();
    function SegmentedSlider(props) {
        const A = motion(), [width, setWidth] = React.useState(segmentMeasured.get(props.slot) || 0), ref = React.useRef(null);
        const pill = width ? (width - 4 * (props.count - 1)) / props.count : 0, target = props.index * (pill + 4);
        if (!ref.current) ref.current = {x:new A.Value(target), placed:!!pill};
        const state = ref.current;
        if (!state.placed && pill) { state.placed = true; state.x.setValue(target); }
        React.useEffect(() => {
            if (!pill) return undefined;
            if (!state.placed || reduceMotion || typeof A.spring !== "function") { state.placed = true; state.x.setValue(target); return undefined; }
            const run = A.spring(state.x, {toValue:target, speed:18, bounciness:6, useNativeDriver:true});
            run.start();
            return () => run.stop();
        }, [target, pill]);
        return el(RN.View, {pointerEvents:"none", style:{position:"absolute", left:4, right:4, top:4, bottom:4},
            onLayout:event => { const w = event && event.nativeEvent && event.nativeEvent.layout && event.nativeEvent.layout.width;
                if (w && Math.abs(w - width) > 0.5) { segmentMeasured.set(props.slot, w); setWidth(w); } }},
            pill ? el(A.View, {style:{position:"absolute", top:0, bottom:0, left:0, width:pill, borderRadius:20, backgroundColor:props.color,
                transform:[{translateX:state.x}]}}) : null);
    }
    // A choice of two to four, drawn like Discord's segmented control (its MOBILE_SEGMENTED_CONTROL tokens).
    function BettercordSegmented(props) {
        // -1 when the value isn't one of the pills (a custom number): no pill is shown as chosen.
        const index=props.items.findIndex(item => item.value===props.value);
        const wrapMode=!!(props.wrap || props.items.length > 4);
        // Once its slider has measured the track, the chosen pill slides to the new choice instead of jumping.
        const slot=String(props.segKey)+":"+props.items.length, sliding=!wrapMode && !!motion() && segmentMeasured.has(slot);
        const pick=i => { const item=props.items[i]; if (!item || props.disabled) return;
            if (item.value===props.value) { if (props.onReselect) props.onReselect(item.value); return; }
            haptic("IMPACT_MEDIUM"); if (!sliding) animateLayout(); props.onChange(item.value); };
        const pill={flex:1,minWidth:0,paddingVertical:9,paddingHorizontal:8,borderRadius:20,alignItems:"center",justifyContent:"center"};
        const wrapPill={paddingVertical:8,paddingHorizontal:12,borderRadius:16,alignItems:"center",justifyContent:"center"};
        const s=useThemed("segmented",c => ({wrap:{flexDirection:"row",padding:4,gap:4,borderRadius:24,backgroundColor:c.MOBILE_SEGMENTED_CONTROL_BACKGROUND},
            chipWrap:{flexDirection:"row",flexWrap:"wrap",padding:6,gap:6,borderRadius:16,backgroundColor:c.MOBILE_SEGMENTED_CONTROL_BACKGROUND},
            on:cloneRecord(pill, {backgroundColor:c.MOBILE_SEGMENTED_CONTROL_INDICATOR_BACKGROUND}),off:pill,
            chipOn:cloneRecord(wrapPill, {backgroundColor:c.MOBILE_SEGMENTED_CONTROL_INDICATOR_BACKGROUND}),chipOff:cloneRecord(wrapPill, {backgroundColor:"rgba(255,255,255,0.05)"}),
            label:{on:c.INTERACTIVE_TEXT_ACTIVE,off:c.TEXT_MUTED}}),
            {wrap:{flexDirection:"row",padding:4,gap:4,borderRadius:24,backgroundColor:"#1e1f22"},
             chipWrap:{flexDirection:"row",flexWrap:"wrap",padding:6,gap:6,borderRadius:16,backgroundColor:"#1e1f22"},
             on:cloneRecord(pill, {backgroundColor:"#4e5058"}),off:pill,
             chipOn:cloneRecord(wrapPill, {backgroundColor:"#5865f2"}),chipOff:cloneRecord(wrapPill, {backgroundColor:"rgba(255,255,255,0.06)"}),
             label:{on:"#ffffff",off:"#949ba4"}});
        const Text=inspectedExport(5762,"Text"), Press=RN.Pressable || RN.View;
        const indicator=s.on && s.on.backgroundColor;
        return el(RN.View,{style:[wrapMode ? s.chipWrap : s.wrap,{opacity:props.disabled ? 0.5 : 1}],accessibilityRole:"tablist"},
            !wrapMode && motion() && index>=0 ? el(SegmentedSlider,{key:"slider",slot,index,count:props.items.length,color:indicator}) : null,
            props.items.map((item,i) => el(Press,{key:String(item.value),style:wrapMode ? (i===index ? s.chipOn : s.chipOff) : (i===index && !sliding ? s.on : s.off),accessibilityRole:"tab",accessibilityLabel:item.label,
                accessibilityState:{selected:i===index,disabled:!!props.disabled},disabled:!!props.disabled,onPress:() => pick(i)},
                item.icon && !item.text ? el(item.icon,{size:"xs",color:i===index ? s.label.on : s.label.off}) :
                Text ? el(Text,{variant:"text-sm/semibold",color:i===index ? "interactive-text-active" : "text-muted",lineClamp:1,style:{textAlign:"center"}},item.text || item.label) :
                    el(RN.Text,{numberOfLines:1,style:{color:i===index ? "#ffffff" : "#949ba4",fontWeight:"600",textAlign:"center"}},item.text || item.label))));
    }
    function bettercordSegmented(props) {
        return el(BettercordSegmented, cloneRecord(props, {segKey:props.key}));
    }
    // Presets as segmented pills with one more at the end for any other number: a pencil, or the number itself once it's
    // custom (then that pill is the chosen one). Tapping it opens a number box right under the pills.
    const PRESET_CUSTOM = "\u0000custom";
    function PresetOrCustom(props) {
        const [editing, setEditing] = React.useState(false), [draft, setDraft] = React.useState("");
        const ui = reviewUI(), Pencil = bcIcon(10051, "PencilIcon");
        const value = props.value, preset = props.presets.some(item => item.value === value), on = !props.disabled;
        const number = Number(draft), valid = draft !== "" && Number.isFinite(number) && number >= props.min && number <= props.max;
        const apply = () => { if (!on || !valid) return; haptic("SELECTION"); animateLayout(); props.onChange(number); setEditing(false); setDraft(""); };
        const open = () => { if (!on) return; animateLayout(); setDraft(preset ? "" : String(value)); setEditing(!editing); };
        const items = props.presets.concat([{value:PRESET_CUSTOM, label:tr("Custom"), icon:Pencil, text:preset ? "" : props.format(value)}]);
        return el(RN.View, {key:props.key, style:{gap:10}},
            groupTitle("title", props.title),
            bettercordSegmented({key:props.key + ":pills", value:preset ? value : PRESET_CUSTOM, disabled:!on, items, onReselect:next => { if (next === PRESET_CUSTOM) open(); },
                onChange:next => { if (next === PRESET_CUSTOM) { open(); return; } setEditing(false); props.onChange(next); }}),
            editing ? inputWithButton(ui, "input", {value:draft, label:props.inputLabel, keyboardType:"number-pad", maxLength:String(props.max).length,
                autoFocus:true, returnKeyType:"done", onSubmitEditing:apply, placeholder:String(preset ? props.placeholder : value), editable:on, isDisabled:!on},
                text => setDraft(String(text || "").replace(/[^0-9]/g, "")), "Use", apply, !valid) : null,
            props.hint ? footnote("hint", props.hint) : null);
    }
    // A text box with Discord's button (Button 5479) beside it, wrapping cleanly on compact screens.
    function inputWithButton(ui,key,inputProps,onChange,buttonText,onPress,disabled) {
        const Button=inspectedExport(5776,"Button");
        const input=ui.TextInput ? el(ui.TextInput,Object.assign({onChange},inputProps)) :
            el(RN.TextInput,Object.assign({onChangeText:onChange,style:{fontSize:16,padding:12}},inputProps));
        const button=Button ? el(Button,{text:tr(buttonText),size:"md",variant:"primary",disabled:!!disabled,onPress}) :
            el(RN.Pressable || RN.View,{onPress:disabled ? undefined : onPress,accessibilityRole:"button",accessibilityLabel:tr(buttonText),disabled:!!disabled,
                style:{paddingHorizontal:16,height:40,borderRadius:20,justifyContent:"center",backgroundColor:"#5865f2",opacity:disabled ? 0.5 : 1}},
                el(RN.Text,{style:{color:"#ffffff",fontWeight:"600"}},tr(buttonText)));
        return el(RN.View,{key,style:{flexDirection:"row",flexWrap:"wrap",alignItems:inputProps && inputProps.label ? "flex-end" : "center",gap:8}},
            el(RN.View,{style:{flex:1,minWidth:180}},input),
            el(RN.View,{style:{flexShrink:0}},button));
    }
    function hexInt(hex) { const m=/^#?([0-9a-f]{6})$/i.exec(String(hex || "").trim()); return m ? parseInt(m[1],16) : null; }
    function intHex(n) { return typeof n==="number" && isFinite(n) ? "#"+(n & 0xffffff).toString(16).padStart(6,"0") : null; }
    function isLightHex(hex) {
        const n=hexInt(hex); if (n==null) return false;
        return ((n >> 16 & 255) * 299 + (n >> 8 & 255) * 587 + (n & 255) * 114) / 1000 > 170;
    }
    // The colors Discord draws its own status dots in.
    const STATUS_HEX = {online:"#23a55a", idle:"#f0b232", dnd:"#f23f43", offline:"#80848e", invisible:"#80848e"};
    // A full-width row that does something once, like clearing what a feature saved.
    function actionRow(ui,key,label,subLabel,onPress,disabled,danger,icon) {
        return ui.TableRow ? el(ui.TableRow,{key,label:tr(label),subLabel:subLabel && tr(subLabel),icon,onPress,disabled:!!disabled,variant:danger ? "danger" : undefined}) : null;
    }
    function confirmAction(title,body,confirmText,onConfirm) {
        title=tr(title); body=tr(body); confirmText=tr(confirmText);
        const ui=reviewUI();
        if (ui.alerts && typeof ui.alerts.show==="function") try { ui.alerts.show({title,body,confirmText,cancelText:tr("Cancel"),onConfirm}); return; } catch (_) { void _; }
        if (RN && RN.Alert) RN.Alert.alert(title,body,[{text:tr("Cancel"),style:"cancel"},{text:confirmText,style:"destructive",onPress:onConfirm}]);
    }
    function count(n,word) { return pl(n,"{n} "+word,"{n} "+word+"s"); }
    // Settings page: Discord's own radio list (TableRadioGroup 6540 / TableRadioRow 6539).
    // Hidden channels: one choice, whether tapping a locked channel shows its details or does nothing.
    // The locked channel in the preview: it gives a small shake when tapping does nothing (each time props.shake goes up).
    function HiddenPreviewRow(props) {
        const A = motion(), ref = React.useRef(null);
        if (!ref.current && A) ref.current = new A.Value(0);
        React.useEffect(() => {
            const value = ref.current;
            if (!props.shake || !value || reduceMotion || typeof A.sequence !== "function") return undefined;
            value.setValue(0);
            const run = A.sequence([1, -1, 1, 0].map(to => A.timing(value, {toValue:to, duration:60, useNativeDriver:true})));
            run.start();
            return () => run.stop();
        }, [props.shake]);
        const row = {flexDirection:"row", alignItems:"center", gap:8, paddingHorizontal:8, paddingVertical:7, marginHorizontal:8, borderRadius:8};
        const style = ref.current ? [row, {transform:[{translateX:ref.current.interpolate({inputRange:[-1, 1], outputRange:[-6, 6]})}]}] : row;
        return el(RN.View, {accessibilityLabel:props.label + ", " + tr("locked")},
            el(ref.current ? A.View : RN.View, {style}, props.children), props.ripple || null);
    }
    // A server's channel list the way Discord draws it: the server name, a category and its channels, the locked one with
    // Discord's own # and lock icon. While on, it plays: scrolling past it opens nothing, then a tap opens its details in
    // Discord's dialog (or nothing at all, when details are off).
    const HIDDEN_SAMPLE = {id:"1180000000000000000", guild_id:"1", type:0, name:"staff-only", lastMessageId:"1290000000000000000"};
    function HiddenChannelsPreview(props) {
        useSettings("hiddenChannels");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), on = props.on, menu = settings.hiddenChannelsMenu;
        const Hash = bcIcon(17968, "HashmarkIcon"), TextLock = bcIcon(6803, "TextLockIcon"), Down = bcIcon(12956, "ChevronSmallDownIcon");
        const blank = {shake:0, pulse:null, card:false, scroll:0};
        const [state, setState] = React.useState(blank), watching = on;
        const update = change => setState(st => Object.assign({}, st, typeof change === "function" ? change(st) : change));
        const shake = () => update(st => ({shake:st.shake + 1}));
        const story = useStory(watching, () => [[0, () => setState(blank), tr("Locked channels show in the list with a lock, like staff-only here")],
            [1200, () => { animateLayout(); update({scroll:1}); }, tr("Scrolling past it, or opening the server, opens nothing")],
            [1400, () => { animateLayout(); update({scroll:0}); }],
            [1000, () => update(st => ({pulse:{who:"locked", id:"tap" + st.shake}})), tr(menu ? "Only a tap on it opens its details" : "You tap it")],
            [400, () => { if (menu) { animateLayout(); update({card:true}); } else shake(); },
                menu ? tr("You see when it was made and last used. View Anyway would open it") : tr("Nothing happens: you turned its details off")],
            [3000, () => { animateLayout(); update({card:false}); }], [600, () => {}]], [menu]);
        const channel = (name, locked, selected) => el(locked ? HiddenPreviewRow : RN.View, locked ?
            {key:name, label:name, shake:state.shake, ripple:tapRipple(state.pulse, "locked", {right:40, top:2})} :
            {key:name, style:[{flexDirection:"row", alignItems:"center", gap:8, paddingHorizontal:8, paddingVertical:7, marginHorizontal:8, borderRadius:8},
                selected ? k.selected : null]},
            el(locked ? TextLock : Hash, {size:"sm", color:selected ? s.name.color : locked ? k.iconMuted.color : k.channel.color}),
            el(RN.Text, {style:[s.text, {flex:1, color:selected ? s.name.color : k.channel.color, fontWeight:selected ? "600" : "500"}], numberOfLines:1}, name));
        // Discord's alert, drawn inside the preview while it plays: a title, the details and its two buttons.
        const button = (text, brand) => el(RN.View, {key:text, style:[brand ? k.brand : k.secondary, {borderRadius:20, paddingVertical:10, alignItems:"center"}]},
            el(RN.Text, {style:[brand ? k.brandText : k.secondaryText, {fontWeight:"600"}]}, text));
        const card = watching && state.card ? el(RN.View, {key:"card", style:[k.scrim, {position:"absolute", left:0, right:0, top:0, bottom:0, justifyContent:"center", padding:16}]},
            popIn("card", el(RN.View, {style:k.modal},
                el(RN.Text, {style:[s.name, {fontSize:18, fontWeight:"700", textAlign:"center"}]}, tr("Locked channel")),
                hiddenDetails(HIDDEN_SAMPLE).map(([label, stamp]) => el(RN.View, {key:label},
                    el(RN.Text, {style:[s.muted, {fontSize:12, fontWeight:"700"}]}, label.toUpperCase()), el(RN.Text, {style:s.text}, stamp.relative))),
                button(tr("View Anyway"), true), button(tr("Cancel"), false)))) : null;
        const list = el(RN.View, {key:"list", style:{paddingVertical:6, transform:state.scroll ? [{translateY:-14}] : []}},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:4, paddingHorizontal:16, paddingVertical:6}},
                el(Down, {size:"xxs", color:k.category.color}), el(RN.Text, {style:k.category}, tr("Text channels").toUpperCase())),
            channel("general", false, true), on ? channel("staff-only", true) : null, channel("memes", false), channel("clips", false));
        const Chevron = bcIcon(7720, "ChevronSmallRightIcon"), Search = bcIcon(7422, "MagnifyingGlassIcon");
        const server = el(RN.View, {key:"server", style:[k.header, {height:52, paddingHorizontal:16}]},
            el(RN.View, {style:{flex:1, flexDirection:"row", alignItems:"center", gap:4}},
                el(RN.Text, {style:[k.title, {fontSize:18}], numberOfLines:1}, tr("Game Night")),
                el(Chevron, {size:"xxs", color:k.iconMuted.color})),
            el(RN.View, {style:k.headerPill}, el(Search, {size:"sm", color:k.icon.color})),
            el(RN.View, {style:k.headerPill}, el(bcIcon(7913, "MoreHorizontalIcon"), {size:"sm", color:k.icon.color})));
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Hidden channels preview", [el(RN.View, {key:"body", style:{minHeight:210, overflow:"hidden"}}, list, card)],
                {header:server, footer:watching ? storyStrip(k, s, story) : null}));
    }
    function HiddenChannelsSettings() {
        useSettings("hiddenChannels");
        useLanguage();
        const ui=reviewUI();
        if (!React || !RN) return null;
        const on=enabled("hiddenChannels"), Group=ui.TableRowGroup || RN.View, Switch=ui.TableSwitchRow, lock=bcIcon(6820,"LockIcon");
        const groups=[
            on ? null : offCard("status",lock,"hiddenChannels"),
            el(HiddenChannelsPreview,{key:"preview",on}),
            el(Group,{key:"tap",title:tr("When you tap a locked channel")},
                switchRow(Switch,"hiddenChannelsMenu","Show its details","Shows when it was created, its last message and last pin, with View Anyway.",rowIcon(5975,"CircleInformationIcon"))),
            footnote("note","Only a tap opens it: scrolling past a locked channel, opening a server or opening Discord never does.")];
        return settingsBody(ui,groups);
    }
    // Server info's preview is the server list as Discord draws it: hold a server's icon, its menu opens with Server info
    // as the last row, and a tap shows the sheet with the sample server's details. It plays while the feature is on.
    const SERVER_SAMPLES = [["GN", "#5865f2", "Game Night"], ["AR", "#3ba55c", "Art Club"], ["WD", "#eb459e", "Wumpus Den"]];
    const SERVER_SAMPLE_FRIENDS = [{id:"a", username:"Alex"}, {id:"b", username:"Sam"}, {id:"c", username:"Jordan"}];
    function ServerInfoPreview(props) {
        useSettings("serverInfo");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), si = useServerInfoStyles(), on = props.on;
        const blank = {held:false, menu:false, sheet:false, pulse:null, picked:false, n:0};
        const [state, setState] = React.useState(blank), watching = on;
        const update = change => setState(st => Object.assign({}, st, typeof change === "function" ? change(st) : change));
        const friends = settings.serverInfoFriends;
        const story = useStory(watching, () => [[0, () => setState(blank), tr("Hold a server's icon in the server list")],
            [900, () => update(st => ({held:true, pulse:{who:"icon", id:"hold" + (st.n + 1)}, n:st.n + 1}))],
            [500, () => { animateLayout(); update({menu:true}); }, tr("Its menu opens, with Server info at the bottom")],
            [1600, () => update({picked:true, pulse:{who:"row", id:"row"}}), tr("Tap Server info")],
            [400, () => { animateLayout(); update({menu:false, held:false, sheet:true, picked:false}); },
                tr(friends ? "Live details, boosts, the owner and which friends are there" : "Live details, boosts and the owner, with friends Discord has loaded")],
            [3600, () => { animateLayout(); update({sheet:false}); }], [600, () => {}]], [friends]);
        const icon = ([letters, color, name], i) => {
            const first = i === 0, held = first && state.held;
            return el(RN.View, {key:letters, accessibilityLabel:name, style:{alignItems:"center", justifyContent:"center", width:64, height:56}},
                held ? el(RN.View, {style:{position:"absolute", left:0, width:4, height:36, borderTopRightRadius:4, borderBottomRightRadius:4, backgroundColor:s.name.color}}) : null,
                el(RN.View, {style:{width:44, height:44, borderRadius:held ? 14 : 22, backgroundColor:color, alignItems:"center", justifyContent:"center",
                    transform:held ? [{scale:0.92}] : []}},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:15, fontWeight:"700"}}, letters)),
                first ? tapRipple(state.pulse, "icon", {left:15, top:11}) : null);
        };
        const rail = el(RN.View, {key:"rail", style:{width:64, paddingVertical:6, alignItems:"center"}}, SERVER_SAMPLES.map(icon));
        const channels = el(RN.View, {key:"channels", style:{flex:1, paddingVertical:8, gap:2}},
            el(RN.Text, {style:[k.title, {fontSize:16, paddingHorizontal:12, paddingBottom:6}], numberOfLines:1}, tr("Game Night")),
            ["general", "clips", "memes"].map((name, i) => el(RN.View, {key:name, style:[{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10,
                paddingVertical:6, marginHorizontal:6, borderRadius:8}, i === 0 ? k.selected : null]},
                el(bcIcon(17968, "HashmarkIcon"), {size:"xs", color:k.channel.color}),
                el(RN.Text, {style:[s.text, {fontSize:14, color:i === 0 ? s.name.color : k.channel.color}]}, name))));
        const menuRow = (key, label, Icon, highlight) => el(RN.View, {key, style:[{flexDirection:"row", alignItems:"center", gap:12,
            paddingHorizontal:14, paddingVertical:10}, highlight && state.picked ? k.selected : null]},
            el(Icon, {size:"sm", color:k.icon.color}), el(RN.Text, {style:[s.text, {flex:1, fontSize:15}]}, label),
            highlight ? tapRipple(state.pulse, "row", {right:24, top:4}) : null);
        const overlay = (key, child) => el(RN.View, {key, style:[k.scrim, {position:"absolute", left:0, right:0, top:0, bottom:0, justifyContent:"flex-end"}]},
            el(RN.View, {style:{flex:1}}), child);
        // Discord's own rows in that menu, then ours, the way they really show.
        const menu = state.menu ? overlay("menu", popIn("menu", el(RN.View, {style:[k.sheet, {paddingHorizontal:8, paddingBottom:8}]},
            el(RN.View, {style:[k.sheetRow, {borderRadius:16, borderWidth:1, overflow:"hidden"}]},
                menuRow("invite", tr("Invite people"), bcIcon(5961, "UserPlusIcon")),
                menuRow("bell", tr("Notifications"), bcIcon(9269, "BellIcon")),
                menuRow("settings", tr("Settings"), bcIcon(10750, "SettingsIcon")),
                menuRow("info", tr("Server info"), bcIcon(5975, "CircleInformationIcon"), true))))) : null;
        const tile = (key, Icon, value, label) => el(RN.View, {key, style:[si.tile, {minWidth:0, flexBasis:"22%", paddingHorizontal:8, paddingVertical:8, gap:2, borderRadius:12}]},
            el(Icon, {size:"xs"}), el(RN.Text, {style:[s.name, {fontSize:16, fontWeight:"700"}]}, value),
            el(RN.Text, {style:[s.muted, {fontSize:12}], numberOfLines:1}, label));
        const sheet = state.sheet ? overlay("sheet", popIn("sheet", el(RN.View, {style:[k.sheet, {paddingHorizontal:10, paddingBottom:10, gap:8}]},
            el(RN.View, {style:{height:44, borderRadius:12, backgroundColor:"#5865f2", opacity:0.55}}),
            el(RN.View, {style:{flexDirection:"row", alignItems:"flex-end", gap:10, marginTop:-26, paddingHorizontal:8}},
                el(RN.View, {style:[si.ring, {width:52, height:52, borderRadius:18, borderWidth:3, backgroundColor:"#5865f2", alignItems:"center", justifyContent:"center"}]},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:16, fontWeight:"700"}}, "GN")),
                el(RN.View, {style:{flex:1, paddingBottom:2}},
                    el(RN.Text, {style:[s.name, {fontSize:16, fontWeight:"700"}], numberOfLines:1}, tr("Game Night")),
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:5}},
                        el(RN.View, {style:{width:8, height:8, borderRadius:4, backgroundColor:STATUS_HEX.online}}),
                        el(RN.Text, {style:[s.muted, {fontSize:12}], numberOfLines:1},
                            tr("{count} online", {count:serverNumber(318)}) + " \u00b7 " + serverCount(1284, "{n} member", "{n} members"))))),
            el(RN.View, {style:{flexDirection:"row", gap:6}},
                tile("c", bcIcon(17968, "HashmarkIcon"), serverNumber(24), tr("Channels")), tile("r", bcIcon(9235, "ShieldUserIcon"), serverNumber(12), tr("Roles")),
                tile("e", bcIcon(9528, "ReactionIcon"), serverNumber(48), tr("Emojis")), tile("b", bcIcon(18519, "BoostTier2Icon"), serverNumber(9), tr("Boosts"))),
            el(RN.View, {style:[si.card, {flexDirection:"row", alignItems:"center", gap:10, paddingVertical:10, borderRadius:12}]},
                friends ? avatarPile(SERVER_SAMPLE_FRIENDS, si.ring.borderColor) : el(bcIcon(5956, "FriendsIcon"), {size:"sm"}),
                el(RN.Text, {style:[s.text, {flex:1, fontSize:14}]}, serverCount(friends ? 3 : 1, "{n} friend here", "{n} friends here")),
                el(bcIcon(10656, "CrownIcon"), {size:"xs", color:"#f0b232"}))))) : null;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Server info preview",
                [el(RN.View, {key:"body", style:{minHeight:236, flexDirection:"row", overflow:"hidden"}}, rail, channels, menu, sheet)],
                {footer:watching ? storyStrip(k, s, story) : null}));
    }
    function ServerInfoSettings() {
        useSettings("serverInfo");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("serverInfo"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const groups = [
            on ? null : offCard("status", bcIcon(5975, "CircleInformationIcon"), "serverInfo"),
            el(ServerInfoPreview, {key:"preview", on}),
            el(Group, {key:"friends", title:tr("Friends")},
                switchRow(Switch, "serverInfoFriends", "Look up friends in the server", "Asks Discord which of your friends are members when you open it.", rowIcon(5956, "FriendsIcon"))),
            footnote("note", "Everything else comes from what Discord has already loaded, and updates while the sheet is open.")];
        return settingsBody(ui, groups);
    }
    // Edit servers locally's page: what everyone sees next to what you see, then every server you've edited.
    function ServerEditPreview() {
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        const side = (key, label, color, glyph, name, size) => el(RN.View, {key, style:{flex:1, alignItems:"center", gap:8, paddingVertical:18, paddingHorizontal:8}},
            el(RN.Text, {style:[s.muted, {fontSize:12, fontWeight:"600"}], numberOfLines:1}, label),
            el(RN.View, {style:{width:56, height:56, borderRadius:18, backgroundColor:color, alignItems:"center", justifyContent:"center"}},
                el(RN.Text, {style:{color:"#ffffff", fontSize:size, fontWeight:"700"}}, glyph)),
            el(RN.Text, {style:[s.name, {fontSize:15}], numberOfLines:1}, name));
        return el(RN.View, {key:"preview", style:[s.chat, {flexDirection:"row", alignItems:"center", paddingVertical:0}], accessible:true,
            accessibilityLabel:tr("Everyone sees") + ": " + tr("Game Night") + ". " + tr("Only you see") + ": " + tr("Friday crew")},
            side("real", tr("Everyone sees"), "#4e5058", "GN", tr("Game Night"), 18),
            el(bcIcon(10714, "ArrowSmallRightIcon"), {size:"md", color:k.icon.color}),
            side("mine", tr("Only you see"), "#eb459e", "\ud83c\udfae", tr("Friday crew"), 26));
    }
    function ServerEditSettings() {
        useSettings("serverEdit");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("serverEdit"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Icon = bcIcon(10051, "PencilIcon");
        const label = item => item.edit.name || item.real && item.real.name || item.id;
        const list = Array.from(serverEdits.keys()).map(id => ({id, edit:serverEdits.get(id), real:serverEditReal(id)}))
            .sort((a, b) => String(label(a)).localeCompare(String(label(b))));
        const row = item => Row ? el(Row, {key:item.id, label:label(item),
            subLabel:!item.real ? tr("You're not in this server right now") : item.edit.name && item.edit.name !== item.real.name ? tr("Real name: {name}", {name:item.real.name}) : tr("New icon only"),
            icon:el(ServerEditIcon, {uri:serverEditIconUri(item.real, item.edit, 64), name:label(item), size:32}), arrow:true, disabled:!on || !item.real,
            onPress:() => openServerEdit(item.id)}) : null;
        const groups = [
            on ? null : offCard("status", Icon, "serverEdit"),
            el(ServerEditPreview, {key:"preview"}),
            on && !list.length ? statusCard("empty", "Hold a server's icon and tap Edit locally, or pick a server below.", {title:tr("No servers edited yet"), IconComponent:Icon}) : null,
            el(Group, {key:"servers", title:list.length ? pl(list.length, "{n} server edited", "{n} servers edited") : tr("Servers")},
                list.map(row),
                Row ? el(Row, {key:"add", label:tr(list.length ? "Edit another server" : "Pick a server"), icon:rowIcon(10799, "ServerIcon"), arrow:true, disabled:!on, onPress:openServerPicker}) : null),
            list.length ? el(Group, {key:"reset"},
                actionRow(ui, "reset", "Reset every server", null, () => confirmAction("Reset every server?", "Every server goes back to its real name and icon.", "Reset", serverEditReset), !on, true)) : null,
            footnote("note", "Only this phone sees these. Server settings always show the real name and icon, so nothing changes for the server or anyone in it.")];
        return settingsBody(ui, groups);
    }
    // Imported font and emoji files: Android's file picker, a private copy in Discord's cache (keepLocalCopy), then the native
    // side checks Android can draw it and keeps it in Discord's files. Each kind talks through its own native method, the one
    // that already reopens Discord for it (font: fileExists, emojis: getVideoDimensions), so no method carries two guards.
    const fontFiles = {font:undefined, emoji:undefined, busy:""};
    const FONT_FILE_KINDS = {
        font:{max:32 * 1024 * 1024, prefix:"bettercord-font-v1:", source:"systemFontSource", copy:"bettercord-font-import"},
        emoji:{max:64 * 1024 * 1024, prefix:"bettercord-emoji-v1:", source:"systemEmojiSource", copy:"bettercord-emoji-import"}};
    function fontFileCall(kind, request) {
        const k = FONT_FILE_KINDS[kind];
        return Promise.resolve().then(() => kind === "font" ? files.fileExists(k.prefix + request) : files.getVideoDimensions(k.prefix + request));
    }
    function fontFileInfo(text) {
        try { const info = JSON.parse(String(text || "{}")); return info && typeof info.size === "number" ? info : null; } catch (_) { return null; }
    }
    // What's imported right now, read once when a page first opens.
    function fontFileRefresh(kind) {
        if (!files || fontFiles[kind] !== undefined) return;
        fontFiles[kind] = null;
        fontFileCall(kind, "info").then(text => { fontFiles[kind] = fontFileInfo(text); notify(kind === "font" ? "systemFont" : "systemEmoji"); }, () => {});
    }
    function fontFileProblem(kind, code) {
        const font = kind === "font";
        return tr(code === "too-large" ? (font ? "That font is too large. Pick one under 32 MB." : "That emoji font is too large. Pick one under 64 MB.") :
            code === "no-emojis" ? "That font has no emojis of its own. Pick an emoji font, like a Twemoji or Noto Color Emoji TTF." :
            code === "not-a-font" ? "That file isn't a font Android can use. Pick a TTF, OTF or TTC file." : "That file couldn't be opened.");
    }
    function fontFileImport(kind) {
        const k = FONT_FILE_KINDS[kind], owner = kind === "font" ? "systemFont" : "systemEmoji";
        const pick = inspectedExport(11025, "pick"), keep = inspectedExport(11025, "keepLocalCopy"), types = inspectedExport(11025, "types");
        if (!files || typeof pick !== "function" || typeof keep !== "function" || fontFiles.busy) return;
        const fail = code => { fontFiles.busy = ""; notify(owner); showProblem("Couldn't import", fontFileProblem(kind, code)); };
        fontFiles.busy = kind; notify(owner);
        Promise.resolve().then(() => pick({type:[types && types.allFiles || "*/*"], allowMultiSelection:false, mode:"import"})).then(picked => {
            const file = Array.isArray(picked) ? picked[0] : picked;
            if (!file || typeof file.uri !== "string") throw new Error("cancel");
            const name = typeof file.name === "string" ? file.name : "";
            if (name && !/\.(ttf|otf|ttc)$/i.test(name)) throw new Error("not-a-font");
            if (typeof file.size === "number" && file.size > k.max) throw new Error("too-large");
            const ext = (/\.(ttf|otf|ttc)$/i.exec(name) || [".ttf"])[0].toLowerCase();
            return Promise.resolve(keep({files:[{uri:file.uri, fileName:k.copy + ext}], destination:"cachesDirectory"})).then(copies => {
                const copy = Array.isArray(copies) ? copies[0] : copies;
                if (!copy || copy.status !== "success" || typeof copy.localUri !== "string") throw new Error("unreadable");
                const path = decodeURIComponent(copy.localUri.replace(/^file:\/\//, ""));
                return fontFileCall(kind, "import:" + JSON.stringify({path, name:name.replace(/\.(ttf|otf|ttc)$/i, "").slice(0, 120)}));
            });
        }).then(text => {
            fontFiles[kind] = fontFileInfo(text); fontFiles.busy = "";
            animateLayout(); notify(owner);
            reviewToast(reviewUI(), kind === "font" ? "Font imported" : "Emoji font imported", bcIcon(7683, "CircleCheckIcon"));
            // A new file applies from the next start, even when the file was already the source.
            if (settings[k.source] !== "file") setSetting(k.source, "file");
            else if (enabled(owner)) later(() => askRestart(kind), 0);
        }).catch(error => {
            if (pickerCancelled(error) || error && error.message === "cancel") { fontFiles.busy = ""; notify(owner); return; }
            fail(error && error.message);
        });
    }
    function fontFileRemove(kind) {
        const k = FONT_FILE_KINDS[kind], owner = kind === "font" ? "systemFont" : "systemEmoji";
        confirmAction(kind === "font" ? "Remove the font?" : "Remove the emoji font?",
            kind === "font" ? "Bettercord goes back to your phone's font." : "Bettercord goes back to your phone's emojis.", "Remove", () => {
            fontFileCall(kind, "remove").then(() => {
                fontFiles[kind] = null; animateLayout(); notify(owner);
                if (settings[k.source] === "file") setSetting(k.source, "phone");
            }, () => showProblem("Couldn't remove", tr("Try again in a moment.")));
        });
    }
    // One page for both: where the look comes from, then the imported file.
    function fontFilePage(kind) {
        const font = kind === "font", owner = font ? "systemFont" : "systemEmoji", k = FONT_FILE_KINDS[kind];
        useSettings(owner);
        useLanguage();
        React.useEffect(() => { fontFileRefresh(kind); }, []);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled(owner), info = fontFiles[kind], busy = fontFiles.busy === kind, Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const canPick = !!files && typeof inspectedExport(11025, "pick") === "function" && typeof inspectedExport(11025, "keepLocalCopy") === "function";
        const fileLabel = info ? (info.name || tr(font ? "Imported font" : "Imported emoji font")) + " \u00b7 " + formatSize(info.size) : "";
        const choices = [["phone", font ? tr("Your phone's font") : tr("Your phone's emojis"),
            font ? tr("The font your phone uses everywhere else.") : tr("The emojis your phone's keyboard shows."), rowIcon(7341, "MobilePhoneIcon")]];
        if (info || settings[k.source] === "file") choices.push(["file", font ? tr("Imported font") : tr("Imported emoji font"),
            info ? fileLabel : tr("The file is missing. Import it again."), rowIcon(14719, "PaperIcon")]);
        const previewCard = font && Row ? el(Group, {key:"preview", title:tr("Live preview")},
            el(RN.View, {style:{padding:12, gap:6}},
                el(RN.Text, {style:{fontSize:14, color:"#f2f3f5"}}, tr("Regular: The quick brown fox jumps over the lazy dog.")),
                el(RN.Text, {style:{fontSize:14, fontWeight:"700", color:"#f2f3f5"}}, tr("Bold: Bettercord looks sharp on every screen.")),
                el(RN.Text, {style:{fontSize:13, fontStyle:"italic", color:"#b5bac1"}}, tr("Italic: Custom Display Name Style fonts stay untouched.")),
                el(RN.Text, {style:{fontSize:12, fontFamily:"monospace", color:"#8ea1e1"}}, "const mono = \"ggmono keeps code aligned\";"))) : null;
        const legacyFontWarn = font && enabled("hideCosmetics") && settings.hideCosmeticsDisplayNameFonts
            ? footnote("legacy-warn", "Heads up: Hide profile cosmetics → Display name fonts is currently ON and hides custom profile fonts.") : null;
        const groups = [
            el(ReloadBanner, {key:"reload"}),
            on ? null : offCard("status", bcIcon(font ? 17868 : 15177, font ? "LettersIcon" : "ChatSmileIcon"), owner),
            previewCard,
            legacyFontWarn,
            // Only a choice once there's a file to choose; before that the phone's look is simply what's used.
            info || settings[k.source] === "file" ? radioGroup(ui, "source", font ? "Font to use" : "Emojis to use", k.source, on, choices, true) : null,
            canPick && Row ? el(Group, {key:"file", title:tr(font ? "Font file" : "Emoji font")},
                el(Row, {key:"import", label:tr(busy ? "Importing\u2026" : info ? (font ? "Replace the font" : "Replace the emoji font") : (font ? "Import a font" : "Import an emoji font")),
                    subLabel:tr(font ? "A TTF, OTF or TTC file, up to 32 MB." : "A color emoji TTF, like Twemoji or Noto Color Emoji, up to 64 MB."),
                    icon:rowIcon(10140, "UploadIcon"), arrow:true, disabled:!!fontFiles.busy, onPress:() => fontFileImport(kind)}),
                info && settings[k.source] === "file" ? el(Row, {key:"use-phone", label:tr(font ? "Reset to phone font" : "Reset to phone emojis"),
                    subLabel:tr("Switches back without deleting your imported file."),
                    icon:rowIcon(17257, "UndoIcon"), arrow:false, disabled:!!fontFiles.busy, onPress:() => setSetting(k.source, "phone")}) : null,
                info ? actionRow(ui, "remove", font ? "Remove the font" : "Remove the emoji font", null, () => fontFileRemove(kind), !!fontFiles.busy, true) : null) : null,
            footnote("note", font ? "Code blocks keep a monospace font. Custom Display Name Style fonts are skipped automatically. A new font shows once Discord reopens." : "Emojis the font doesn't have keep your phone's. A new emoji font shows once Discord reopens.")];
        return settingsBody(ui, groups);
    }
    function SystemFontSettings() { return fontFilePage("font"); }
    function SystemEmojiSettings() { return fontFilePage("emoji"); }
    function ReadAllSettings() {
        useSettings("readAll");
        useLanguage();
        const ui=reviewUI();
        if (!React || !RN) return null;
        const on=enabled("readAll");
        const groups=[
            on ? null : offCard("status",bcIcon(17821,"DoubleCheckmarkIcon"), "readAll"),
            radioGroup(ui,"mode","When you tap Read all","readAllMode",on,[["guilds","Servers","Marks every unread server as read.",rowIcon(10799,"ServerIcon")],
                ["dms","Direct messages","Marks every unread DM and group DM as read.",rowIcon(7451,"EnvelopeIcon")],
                ["both","Servers and DMs","Marks everything as read in one tap.",rowIcon(17821,"DoubleCheckmarkIcon")]]),
            footnote("note","Hold the button to pick just once, without changing this.")];
        return settingsBody(ui,groups);
    }
    // Nitro stickers and emojis: what a sent emoji looks like with each link style, then the switches.
    // The preview's emoji and sticker are Discord's own Wumpus art, shipped inside the app (drawable resources, loaded by
    // name like Discord's own images), so nothing is read from your servers and nothing is downloaded.
    const NITRO_SAMPLES = {emoji:{name:"wumpus_wave", res:"modules_guilds_bar_native_images_wumpus_wave", size:48, glyph:"\ud83d\udc4b"},
        sticker:{name:"Wumpus Surprise", res:"images_native_gifting_wumpus_box_premium120", size:140, glyph:"\ud83c\udf81"}};
    // Each one moves the way an animated emoji or sticker does: the emoji waves, the sticker hops. Tap to play it again.
    function NitroArt(props) {
        const A = motion(), ref = React.useRef(null), [failed, setFailed] = React.useState(false), item = props.item;
        if (!ref.current && A) ref.current = new A.Value(0);
        React.useEffect(() => {
            const value = ref.current;
            if (!value || reduceMotion || typeof A.sequence !== "function") return undefined;
            value.setValue(0);
            const run = props.kind === "emoji" ?
                A.sequence([0.6, -0.6, 0.6, -0.6, 0].map(to => A.timing(value, {toValue:to, duration:130, useNativeDriver:true}))) :
                A.sequence([A.timing(value, {toValue:1, duration:170, easing:easeOut(), useNativeDriver:true}),
                    A.spring(value, {toValue:0, speed:14, bounciness:14, useNativeDriver:true})]);
            run.start();
            return () => run.stop();
        }, [props.kind, props.play]);
        const motionStyle = !ref.current ? null : props.kind === "emoji" ?
            {transform:[{rotate:ref.current.interpolate({inputRange:[-1, 1], outputRange:["-18deg", "18deg"]})}]} :
            {transform:[{translateY:ref.current.interpolate({inputRange:[0, 1], outputRange:[0, -14]})},
                {scale:ref.current.interpolate({inputRange:[0, 1], outputRange:[1, 1.06]})}]};
        const art = !failed && RN.Image ? el(RN.Image, {source:{uri:item.res, width:item.size, height:item.size}, style:{width:item.size, height:item.size},
            resizeMode:"contain", accessibilityLabel:item.name, onError:() => setFailed(true)}) :
            el(RN.Text, {style:{fontSize:Math.round(item.size * 0.75), lineHeight:item.size}}, item.glyph);
        return el(ref.current ? A.View : RN.View, {style:motionStyle}, art);
    }
    // The message as everyone sees it: just the emoji or sticker, the way chat shows a link to one.
    // While on, it plays: you tap the emoji button in the message bar, pick a Nitro emoji from another server (unlocked
    // by Bettercord, so there's no lock icon on it), it's sent and everyone sees it; then the same with a sticker.
    function NitroPicker(props) {
        const k = props.k, s = props.s, Down = bcIcon(12956, "ChevronSmallDownIcon"),
            Search = bcIcon(7422, "MagnifyingGlassIcon"), Nitro = bcIcon(8765, "NitroWheelIcon"),
            Smile = bcIcon(9528, "ReactionIcon"), Sticker = bcIcon(10965, "StickerIcon"), Backspace = bcIcon(11198, "BackspaceIcon");
        const kinds = props.kinds, tab = props.tab, item = NITRO_SAMPLES[tab];
        const tabPill = (kind, label, enabledTab) => {
            const active = tab === kind;
            return el(RN.View, {key:kind, accessibilityRole:"tab", accessibilityState:{selected:active, disabled:!enabledTab},
                style:[{flex:1, paddingVertical:6, borderRadius:16, alignItems:"center", opacity:enabledTab ? 1 : 0.45}, active ? k.segIndicator : null]},
                el(RN.Text, {style:[active ? {color:s.name.color} : s.muted, {fontWeight:"600", fontSize:13}]}, label));
        };
        const plain = kind => kind === "emoji" ? ["\ud83d\ude00", "\ud83d\ude02", "\ud83d\udc4d", "\ud83c\udf89", "\ud83d\udd25", "\u2728"] : [];
        return el(RN.View, {key:"picker", style:[k.sheet, {borderTopLeftRadius:16, borderTopRightRadius:16, paddingTop:8, paddingBottom:0, gap:8}]},
            el(RN.View, {style:{alignSelf:"center", width:36, height:4, borderRadius:2, backgroundColor:"#80848e66"}}),
            el(RN.View, {style:[k.segTrack, {flexDirection:"row", padding:3, gap:3, borderRadius:20, marginHorizontal:12}]},
                tabPill("emoji", tr("Emojis"), kinds.includes("emoji")),
                tabPill("gif", tr("GIFs"), false),
                tabPill("sticker", tr("Stickers"), kinds.includes("sticker"))),
            el(RN.View, {style:[k.searchField, {flexDirection:"row", alignItems:"center", gap:8, height:36, borderRadius:18, paddingHorizontal:12, marginHorizontal:12}]},
                el(Search, {size:"xs", color:k.iconMuted.color}),
                el(RN.Text, {style:[s.muted, {flex:1, fontSize:14}], numberOfLines:1}, tr(tab === "emoji" ? "Find the perfect emoji" : "Find the perfect sticker"))),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:4, paddingHorizontal:12, marginTop:2}},
                el(Down, {size:"xxs", color:k.category.color}),
                el(RN.Text, {style:k.category}, tr("Game Night").toUpperCase()),
                el(Nitro, {size:"xxs", color:k.brandFg.color})),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8, flexWrap:"wrap", paddingHorizontal:12, paddingBottom:4}},
                el(RN.View, {key:"nitro", accessibilityLabel:item.name,
                    style:[{padding:6, borderRadius:10, borderWidth:1.5, borderColor:k.brandFg.color + "66", backgroundColor:k.brandFg.color + "14"}, props.highlight ? k.selected : null]},
                    el(RN.View, {style:{width:tab === "emoji" ? 33 : 64, height:tab === "emoji" ? 33 : 64, alignItems:"center", justifyContent:"center"}},
                        RN.Image ? el(RN.Image, {source:{uri:item.res, width:tab === "emoji" ? 33 : 64, height:tab === "emoji" ? 33 : 64},
                            style:{width:tab === "emoji" ? 33 : 64, height:tab === "emoji" ? 33 : 64}, resizeMode:"contain"}) :
                            el(RN.Text, {style:{fontSize:tab === "emoji" ? 26 : 48}}, item.glyph)),
                    tapRipple(props.pulse, "pick", {left:0, top:0})),
                plain(tab).map(e => el(RN.View, {key:e, style:{width:45, height:45, alignItems:"center", justifyContent:"center"}},
                    el(RN.Text, {style:{fontSize:28}}, e)))),
            el(RN.View, {style:[k.pickerCatBar, {flexDirection:"row", alignItems:"center", height:40, paddingHorizontal:12, gap:14, borderTopWidth:1}]},
                el(RN.View, {style:[k.selected, {width:28, height:28, borderRadius:14, alignItems:"center", justifyContent:"center"}]},
                    el(RN.Text, {style:{color:s.name.color, fontSize:12, fontWeight:"700"}}, "G")),
                el(tab === "emoji" ? Smile : Sticker, {size:"xs", color:k.iconMuted.color}),
                el(RN.View, {style:{flex:1}}),
                tab === "emoji" ? el(Backspace, {size:"xs", color:k.icon.color}) : null));
    }
    function NitroPreview(props) {
        useSettings("freeNitro");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), on = props.on;
        const blank = {pick:0, sent:[], picker:null, pulse:null};
        const kinds = [settings.emojis && "emoji", settings.stickers && "sticker"].filter(Boolean);
        const [state, setState] = React.useState(blank), watching = on && kinds.length > 0;
        const update = change => setState(st => Object.assign({}, st, typeof change === "function" ? change(st) : change));
        const send = kind => update(st => ({picker:null, pulse:null, pick:st.pick + 1, sent:st.sent.concat([kind]).slice(-2)}));
        const link = settings.hyperlinks ? tr("a short link") : tr("a link");
        const story = useStory(watching, () => {
            const steps = [[0, () => setState(blank)]];
            kinds.forEach((kind, i) => {
                steps.push([i ? 600 : 900, () => update({pulse:{who:"smile", id:kind}}), tr(kind === "emoji" ? "You open the emoji picker" : i ? "Then you open the sticker picker" : "You open the sticker picker")],
                    [400, () => { animateLayout(); update({picker:kind}); }],
                    [1400, () => update({pulse:{who:"pick", id:"p" + kind}}), tr(kind === "emoji" ? "You pick a Nitro emoji from another server. Bettercord unlocks it so there's no lock" :
                        "You pick a Nitro sticker. Bettercord unlocks it too")],
                    [500, () => { animateLayout(); send(kind); }, tr(kind === "emoji" ? "Bettercord sends it as {link}, and everyone sees the emoji" : "It's sent as {link} too, and everyone sees the sticker", {link})],
                    [1200, () => {}]);
            });
            return steps;
        }, [settings.emojis, settings.stickers, settings.hyperlinks]);
        // Not playing (off, or nothing to send as links): the finished chat, so the page still shows what it does.
        const tab = watching ? state.picker : null, sent = watching ? state.sent : kinds.length ? kinds : ["emoji"];
        const messages = sent.map((kind, i) => el(RN.View, {key:"msg" + state.pick + ":" + i}, popIn("msg" + i + kind + state.pick,
            previewMessage(s, "m" + i, tr("You"), "#5865f2", tr("Today at 4:01 PM"), el(RN.View, {style:{alignItems:"flex-start", paddingTop:2}},
                el(NitroArt, {key:kind, kind, item:NITRO_SAMPLES[kind], play:state.pick}))))));
        const last = sent[sent.length - 1], item = last && NITRO_SAMPLES[last];
        const sentAs = item ? el(RN.View, {key:"sent", style:{paddingHorizontal:16, paddingBottom:4}},
            el(RN.Text, {style:s.muted, numberOfLines:1}, tr("Sent as {link}", {link:settings.hyperlinks ? "[" + item.name + "](\u2026)" :
                last === "emoji" ? "https://cdn.discordapp.com/emojis/\u2026.gif" : "https://media.discordapp.net/stickers/\u2026.png"}))) : null;
        const picker = tab ? el(NitroPicker, {key:"picker", k, s, kinds, tab, pulse:state.pulse, highlight:state.pulse && state.pulse.who === "pick"}) : null;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Nitro link preview", [el(RN.View, {key:"chat", style:{minHeight:watching ? 140 : 96}}, messages), sentAs],
                {header:previewHeader(k, {title:"general"}),
                 footer:el(RN.View, {key:"foot"}, previewInput(k, s, {placeholder:tr("Message {channel}", {channel:"#general"}),
                    pickerOpen:!!tab, smileRipple:tapRipple(state.pulse, "smile", {left:-7, top:-7})}),
                    picker, watching ? storyStrip(k, s, story) : null)}));
    }
    function FreeNitroSettings() {
        useSettings("freeNitro");
        useLanguage();
        const ui=reviewUI();
        if (!React || !RN) return null;
        const on=enabled("freeNitro"), Group=ui.TableRowGroup || RN.View, Switch=ui.TableSwitchRow, hasAny=!!(settings.emojis || settings.stickers);
        const groups=[
            clientOnlyCard("client-only", "Sends custom emojis and stickers as image links rather than real server-entitled Nitro reactions."),
            !on ? offCard("status",bcIcon(8765,"NitroWheelIcon"), "freeNitro") : !hasAny ? statusCard("status","Turn on emojis or stickers below.",
                {title:tr("Sending as links"),IconComponent:bcIcon(8765,"NitroWheelIcon")}) : null,
            el(NitroPreview,{key:"preview",on}),
            el(Group,{key:"send",title:tr("Send as links")},
                switchRow(Switch,"emojis","Emojis","Emojis from other servers, and animated emojis.",rowIcon(15177,"ChatSmileIcon")),
                switchRow(Switch,"stickers","Stickers","Stickers from other servers. Animated ones may not move.",rowIcon(10965, "StickerIcon"))),
            el(Group,{key:"style",title:tr("Link style")},
                switchRow(Switch,"hyperlinks","Short links","In chat it looks the same either way. Short links only change what's copied or quoted.",rowIcon(5967,"LinkIcon"))),
            footnote("note","Everyone sees the image, but it's a link, not a real Nitro emoji or sticker.")];
        return settingsBody(ui,groups);
    }
    // Fix link previews: a sent link and the preview everyone sees, for the site picked in the row of marks above it.
    // While on, it plays: you paste a link to a post, tap Send, Bettercord changes the address and the post's preview opens
    // under it. Off: the finished message, so the page always shows the result.
    const FIX_SAMPLES = {x:"/wumpus/status/1846602926837096812", instagram:"/reel/C5nYWo0P5yK/", tiktok:"/@wumpus/video/7137423965982592302",
        reddit:"/r/discordapp/comments/1g5x4b0/", bluesky:"/profile/wumpus.bsky.social/post/3l6oveex3ii2l", threads:"/@wumpus/post/DGkNlhDyGm9",
        tumblr:"/wumpus/752839474927902720", facebook:"/reel/1180000000000000", mastodon:"/@wumpus/113289104412093482",
        ptt:"/bbs/C_Chat/M.1729000000.A.1B2.html", youtube:"/watch?v=dQw4w9WgXcQ", twitch:"/wumpus/clip/GoodGoodWaffleTwitchRaid",
        bilibili:"/video/BV1xx411c7mD", spotify:"/track/4cOdK2wGLETKBW3PvgPWqT", pixiv:"/artworks/123456789",
        deviantart:"/wumpus/art/Final-Boss-1093497633", furaffinity:"/view/42140481", pinterest:"/pin/424605071145119869/",
        imgur:"/gallery/chCWdcH", newgrounds:"/portal/view/59593"};
    const FIX_VIDEO = {x:true, instagram:true, tiktok:true, facebook:true, bilibili:true, youtube:true, twitch:true, spotify:true};
    const FIX_PREVIEW_DARK = {link:{color:"#00a8fc"}, embed:{backgroundColor:"#2b2d31", borderColor:"#ffffff14"}, ring:{borderColor:"#5865f2"}};
    function useFixStyles() {
        return useThemed("fixEmbeds", c => ({link:{color:c.TEXT_LINK || "#00a8fc"}, embed:{backgroundColor:c.BACKGROUND_SURFACE_HIGH || c.CARD_BACKGROUND_DEFAULT, borderColor:c.BORDER_SUBTLE},
            ring:{borderColor:c.BACKGROUND_BRAND || "#5865f2"}}), FIX_PREVIEW_DARK);
    }
    // A site's own mark (Discord ships the brand icons it uses for connected accounts), white on its brand color.
    // Sites Discord has no icon for get their letter.
    // Very dark brand colors (X, Threads, Tumblr) get a faint ring, so the mark doesn't vanish on a dark card.
    function fixBadge(site, size) {
        const Icon = Array.isArray(site.icon) ? bcIcon(site.icon[0], site.icon[1]) : null, hex = parseInt(site.color.slice(1), 16);
        const dark = 0.2126 * (hex >> 16 & 255) + 0.7152 * (hex >> 8 & 255) + 0.0722 * (hex & 255) < 48, letters = Icon ? 1 : String(site.icon).length;
        return el(RN.View, {style:{width:size, height:size, borderRadius:size / 2, alignItems:"center", justifyContent:"center", backgroundColor:site.color,
            borderWidth:dark ? 1 : 0, borderColor:"#ffffff26"}},
            Icon ? el(Icon, {size:size >= 36 ? "sm" : size >= 24 ? "xs" : "xxs", color:"#ffffff"}) :
                el(RN.Text, {style:{color:"#ffffff", fontWeight:"800", fontSize:Math.round(size * (letters > 2 ? 0.26 : letters > 1 ? 0.34 : 0.45))}}, site.icon));
    }
    function FixEmbedsPreview(props) {
        useSettings("fixEmbeds");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), f = useFixStyles(), on = !!props.on;
        if (!fixEmbeds.sites) fixTables();
        const [siteId, setSiteId] = React.useState("x");
        const site = fixEmbeds.sites[siteId], live = fixService(site), service = live || site.services[0];
        const host = site.hosts[0], sample = FIX_SAMPLES[siteId], original = "https://" + host + sample;
        const fixed = live ? (fixLink(host, sample, false) || {link:original}).link : original;
        const blank = {text:"", sent:false, embed:false, pulse:null};
        const [state, setState] = React.useState(blank), watching = on;
        const update = change => setState(st => Object.assign({}, st, change));
        const story = useStory(watching, () => [
            [0, () => setState(blank), tr("You paste a link to a post on {site}", {site:site.name})],
            [700, () => update({text:original.slice(0, 22)})], [250, () => update({text:original})],
            [1300, () => update({pulse:{who:"send", id:siteId}}), tr("You tap Send")],
            [350, () => { animateLayout(); update({text:"", sent:true}); },
                live ? tr("Bettercord sends it through {service}", {service:service.name}) : tr("{site} is off, so the link is sent as written", {site:site.name})],
            live ? [900, () => { animateLayout(); update({embed:true}); }, tr("Everyone sees the post, with its picture or video")] : null,
            [1600, () => {}]], [siteId, service.id, !!live]);
        const view = watching ? state : {text:"", sent:true, embed:!!live};
        const pick = id => {
            if (id === siteId) return;
            haptic("SELECTION"); animateLayout(); setSiteId(id); setState(blank);
        };
        const Press = RN.Pressable || RN.View, Play = bcIcon(7966, "PlayIcon"), Picture = bcIcon(6812, "ImageIcon");
        const media = el(RN.View, {style:{height:118, borderRadius:8, marginTop:8, overflow:"hidden", backgroundColor:site.color, alignItems:"center", justifyContent:"center"}},
            el(RN.View, {style:{position:"absolute", left:0, right:0, bottom:0, height:59, backgroundColor:"#00000040"}}),
            el(RN.View, {style:{position:"absolute", right:-24, top:-24, width:96, height:96, borderRadius:48, backgroundColor:"#ffffff1f"}}),
            el(RN.View, {style:{width:44, height:44, borderRadius:22, alignItems:"center", justifyContent:"center", backgroundColor:"#00000080"}},
                el(FIX_VIDEO[siteId] ? Play : Picture, {size:"sm", color:"#ffffff"})));
        // What the embed shows follows Post style, where the service has it; a translated post says what it was translated from.
        const style = fixOptions(site).style, look = live && live.styles && owns(live.styles, style) ? style : "full";
        const textShown = look === "full" || look === "text", mediaShown = look !== "text", translated = !!(live && fixLanguageFor(site, live));
        const embed = el(RN.View, {style:[f.embed, {marginTop:6, borderRadius:8, borderWidth:1, borderLeftWidth:4, borderLeftColor:site.color, padding:12, maxWidth:320}]},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6, marginBottom:4}}, fixBadge(site, 16),
                el(RN.Text, {style:[s.muted, {fontWeight:"600"}], numberOfLines:1}, site.name)),
            el(RN.Text, {style:[s.name, {fontSize:14}], numberOfLines:1}, "Wumpus (@wumpus)"),
            textShown ? el(RN.Text, {style:[s.text, {fontSize:14, marginTop:2}], numberOfLines:2}, tr("Just beat the final boss on my first try!")) : null,
            textShown && translated ? el(RN.Text, {style:[s.muted, {fontSize:12, marginTop:4}], numberOfLines:1}, tr("Translated from {language}", {language:languageName("ja")})) : null,
            mediaShown ? media : null);
        const body = el(RN.View, null, el(RN.Text, {style:[f.link, {fontSize:15}], numberOfLines:2}, fixed), view.embed ? popIn("embed:" + siteId, embed) : null);
        const rows = fixRows();
        const marks = el(RN.ScrollView || RN.View, {key:"sites", horizontal:true, showsHorizontalScrollIndicator:false, accessibilityRole:"tablist",
            contentContainerStyle:{gap:6, paddingHorizontal:10, paddingVertical:8}},
            rows.map(row => { const item = fixEmbeds.sites[row[0]], picked = row[0] === siteId;
                return el(Press, {key:row[0], onPress:() => pick(row[0]), accessibilityRole:"tab", accessibilityLabel:item.name, accessibilityState:{selected:picked},
                    hitSlop:{top:4, bottom:4}, style:[{padding:2, borderRadius:20, borderWidth:2, borderColor:"transparent"}, picked ? f.ring : null, fixService(item) ? null : {opacity:0.4}]},
                    fixBadge(item, 30)); }));
        const input = previewInput(k, s, {placeholder:tr("Message {channel}", {channel:"#general"}), text:view.text});
        const message = view.sent ? popIn("msg:" + siteId + ":" + !!live, previewMessage(s, "msg", tr("You"), "#5865f2", tr("Today at 4:01 PM"), body)) : null;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Link preview", [marks,
                // Steady height, so picking a site with a shorter preview never makes the page jump.
                el(RN.View, {key:"chat", style:{height:268, justifyContent:"flex-end", overflow:"hidden"}}, message)],
                {header:previewHeader(k, {title:"general"}),
                 footer:el(RN.View, {key:"foot"},
                    el(RN.View, null, input, tapRipple(state.pulse, "send", {right:10, top:11})),
                    watching ? storyStrip(k, s, story) : null)}));
    }
    // Sites in three cards by what's shared (posts, videos and music, art): each row has the site's mark, where its links go,
    // a settings button and a switch. Tapping a site that's on opens its own sheet (FixSiteSheet): which service, and the
    // post style, translation, dark posts and tracking that service can do. Sites that start off say why: Discord's own preview works.
    const FIX_LIST_DARK = {card:{backgroundColor:"#2b2d31", borderRadius:16, overflow:"hidden"}, divider:{height:1, marginLeft:68, backgroundColor:"#ffffff0f"},
        gear:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#ffffff0f"}};
    function FixSiteList(props) {
        useSettings("fixEmbeds");
        const on = !!props.on;
        const s = useThemed("fixSites", c => ({card:cloneRecord(FIX_LIST_DARK.card, {backgroundColor:c.CARD_BACKGROUND_DEFAULT}),
            divider:cloneRecord(FIX_LIST_DARK.divider, {backgroundColor:c.BORDER_SUBTLE}),
            gear:cloneRecord(FIX_LIST_DARK.gear, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || c.BACKGROUND_SURFACE_HIGH})}), FIX_LIST_DARK);
        const Text = inspectedExport(5762, "Text"), FormSwitch = inspectedExport(7713, "FormSwitch"), Press = RN.Pressable || RN.View;
        const Gear = bcIcon(10750, "SettingsIcon");
        const line = (value, variant, color, fallback) => Text ? el(Text, {variant, color, lineClamp:1}, value) : el(RN.Text, {style:fallback, numberOfLines:1}, value);
        const rows = fixRows();
        const siteRow = (site, i, out) => {
            const service = fixService(site), open = () => { if (!on || !service) return; haptic("SELECTION"); openFixSite(site.id); };
            if (i) out.push(el(RN.View, {key:"d" + site.id, style:s.divider}));
            const detail = service ? service.name + " \u00b7 " + fixServiceHost(site, service) : tr(site.start === "off" ? "Discord shows its own preview" : "Sent as written");
            // The site and its settings button are one tap target, with the switch beside it (a button can't hold another one).
            out.push(el(RN.View, {key:site.id, style:{flexDirection:"row", alignItems:"center", gap:12, paddingRight:16, opacity:on ? 1 : 0.5}},
                el(Press, {onPress:open, disabled:!on || !service, accessibilityRole:service ? "button" : undefined, accessibilityLabel:site.name,
                    accessibilityHint:service ? tr("Settings") : undefined, style:{flex:1, flexDirection:"row", alignItems:"center", gap:12, paddingLeft:16, paddingVertical:12}},
                    el(RN.View, {style:{opacity:service ? 1 : 0.4}}, fixBadge(site, 40)),
                    el(RN.View, {style:{flex:1, gap:2}},
                        line(site.name, "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}),
                        line(detail, "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:14})),
                    // Its own settings, while it's on. A dot says something there isn't how it started.
                    service && on ? el(RN.View, {style:s.gear}, el(Gear, {size:"sm"}),
                        fixOptionsChanged(site) || fixChoices(settings.fixEmbedsSites)[site.id] ? el(RN.View, {style:{position:"absolute", top:5, right:5, width:8, height:8, borderRadius:4, backgroundColor:"#5865f2"}}) : null) : null),
                FormSwitch ? el(FormSwitch, {value:!!service, disabled:!on, accessibilityLabel:site.name,
                    onValueChange:value => { animateLayout(); fixSetChoice(site.id, value ? site.services[0].id : "off"); }}) : null));
        };
        const card = (group, title) => {
            const out = [];
            rows.filter(row => fixEmbeds.sites[row[0]].group === group).forEach((row, i) => siteRow(fixEmbeds.sites[row[0]], i, out));
            return el(RN.View, {key:group, style:{gap:8}}, title, el(RN.View, {style:s.card}, out));
        };
        const cards = [card("social", groupTitle("t:social", "Social")), card("video", groupTitle("t:video", "Video and music")), card("art", groupTitle("t:art", "Art"))];
        return el(RN.View, {key:"sites", style:{gap:16}},
            cards,
            footnote("hint", "Tap a site to pick its service, post style, translation and tracking."));
    }
    // A long list of services as radio rows: the service's name, where links go and a check on the one in use.
    function fixServiceChoices(site, service, line) {
        const Press = RN.Pressable || RN.View, Check = bcIcon(7636, "CheckmarkSmallIcon");
        return el(RN.View, {style:{gap:2}}, site.services.map(item => {
            const picked = item.id === service.id;
            return el(Press, {key:item.id, accessibilityRole:"radio", accessibilityLabel:item.name, accessibilityState:{selected:picked},
                onPress:() => { if (picked) return; haptic("SELECTION"); animateLayout(); fixSetChoice(site.id, item.id); },
                style:{flexDirection:"row", alignItems:"center", gap:8, paddingVertical:8}},
                el(RN.View, {style:{flex:1}}, line(item.name, picked ? "text-sm/semibold" : "text-sm/medium", picked ? "text-strong" : "text-default", {color:"#dbdee1", fontSize:14}),
                    line(fixServiceHost(site, item), "text-xs/medium", "text-muted", {color:"#949ba4", fontSize:12})),
                picked ? popIn("check:" + site.id + ":" + item.id, el(Check, {size:"sm"})) : null);
        }));
    }
    // One site's settings, in a sheet so the page stays a plain list of sites. Each part only shows when the service in use can
    // do it: post styles (FxTwitter, FxBluesky, fxTikTok, phixiv...), translation (FxTwitter, vxTwitter, FxBluesky, phixiv) and
    // dark posts (fxtumblr). Removing tracking works for every site, since the link itself is cleaned before it's sent.
    const FIX_SITE_SHEET = "BettercordFixSite";
    function FixSiteSheet(props) {
        useSettings("fixEmbeds");
        useLanguage();
        const ui = reviewUI(), site = fixSite(props.siteId), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Text = inspectedExport(5762, "Text"), card = useThemed("fixSites", c => ({card:cloneRecord(FIX_LIST_DARK.card, {backgroundColor:c.CARD_BACKGROUND_DEFAULT})}), FIX_LIST_DARK);
        const close = () => hideReviewSheet(ui, FIX_SITE_SHEET);
        const header = ui.Header ? el(ui.Header, {title:site ? site.name : "", trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : undefined;
        const service = site && fixService(site);
        const wrap = body => {
            const content = el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:20}}, body.filter(Boolean));
            const Scroll = inspectedExport(6996, "BottomSheetScrollView");
            return Scroll ? el(ui.ActionSheet || RN.View, {header, scrollable:true}, el(Scroll, null, content)) :
                el(ui.ActionSheet || RN.View, {header}, RN.ScrollView ? el(RN.ScrollView, null, content) : content);
        };
        // Turned off (or the site vanished) while the sheet was open: nothing to set.
        if (!site || !service) return wrap([footnote("off", "Sent as written")]);
        const options = fixOptions(site), on = enabled("fixEmbeds");
        const line = (value, variant, color, fallback) => Text ? el(Text, {variant, color, lineClamp:1}, value) : el(RN.Text, {style:fallback, numberOfLines:1}, value);
        const styles = service.styles ? FIX_STYLES.filter(look => look === "full" || owns(service.styles, look)) : [];
        const style = styles.includes(options.style) ? options.style : "full";
        const lang = options.lang, custom = TRANSLATE_LANGUAGES.includes(lang), name = kind => languageName(localeCode(kind));
        const RadioGroup = inspectedExport(6946, "TableRadioGroup"), RadioRow = inspectedExport(6949, "TableRadioRow");
        const mode = custom ? "custom" : lang;
        const setMode = value => {
            if (value === mode) return;
            haptic("SELECTION"); animateLayout();
            fixSetOption(site.id, "lang", value === "custom" ? (custom ? lang : "en") : value);
        };
        const translateChoices = [["off", tr("Off"), tr("Posts show in the language they were written in."), rowIcon(9225, "GlobeEarthIcon")],
            ["discord", tr("Discord's language"), name("discord") + ".", rowIcon(15177, "ChatSmileIcon")],
            ["phone", tr("Your phone's language"), name("phone") + ".", rowIcon(7341, "MobilePhoneIcon")],
            ["custom", tr("Another language"), translateLanguageName(custom ? lang : "en") + ".", rowIcon(9628, "LanguageIcon")]];
        // Each look's name and what it shows, written out so every text is found for translating.
        const labels = {full:tr("Full post"), gallery:tr("Media"), text:tr("Text"), media:tr("File")};
        const hints = {full:tr("The text, pictures or video, and likes."), gallery:tr("Just the picture or video and who posted it, without the text or counts."),
            text:tr("Just the text, without pictures or videos."), media:tr("Only the picture or video file, played right in chat.")};
        const toggle = (key, label, sub, icon, value, onChange) => Switch ? el(Switch, {key, label, subLabel:sub, icon, value, disabled:!on,
            onValueChange:next => { animateLayout(); onChange(next); }}) : null;
        const changed = fixOptionsChanged(site) || service.id !== site.services[0].id;
        return wrap([
            // Which service links go through: pills for up to four, a list for more. One service needs no choice.
            site.services.length > 1 ? el(RN.View, {key:"service", style:{gap:8}},
                groupTitle("t:service", "Service"),
                site.services.length <= 4 ? bettercordSegmented({key:"fix:service:" + site.id, value:service.id, disabled:!on, onChange:value => fixSetChoice(site.id, value),
                    items:site.services.map(item => ({value:item.id, label:item.name}))}) :
                    el(RN.View, {style:[card.card, {paddingHorizontal:16, paddingVertical:4}]}, fixServiceChoices(site, service, line)),
                footnote("t:hint", "Preview not showing? Try another service.")) : null,
            styles.length > 1 ? el(RN.View, {key:"style", style:{gap:8}},
                groupTitle("t:style", "Post style"),
                bettercordSegmented({key:"fix:style:" + site.id, value:style, disabled:!on, onChange:value => fixSetOption(site.id, "style", value),
                    items:styles.map(look => ({value:look, label:labels[look]}))}),
                footnote("t:styleHint", hints[style])) : null,
            service.dark ? el(Group, {key:"dark", title:tr("Look")},
                toggle("dark", tr("Dark Tumblr posts"), tr("Tumblr posts are drawn on a dark background, to match Discord."), rowIcon(11645, "ThemeDarkIcon"), options.dark,
                    value => fixSetOption(site.id, "dark", value))) : null,
            service.lang && RadioGroup && RadioRow ? el(RadioGroup, {key:"translate", title:tr("Translate posts"), value:mode, onChange:setMode},
                translateChoices.map(([value, label, sub, icon]) => el(RadioRow, {key:value, value, label, subLabel:sub, icon, disabled:!on}))) : null,
            service.lang && custom ? el(TranslateLanguagePicker, {key:"language", on, feature:"fixEmbeds", value:lang, onChange:code => fixSetOption(site.id, "lang", code)}) : null,
            service.lang && lang !== "off" ? footnote("translateNote", service.lang === "pixiv" ? "pixiv shows titles and tags in English, Chinese or Korean." :
                "The translation shows with the original under it, for everyone in the chat.") : null,
            el(Group, {key:"privacy", title:tr("Privacy")},
                toggle("clean", tr("Remove tracking from links"), tr("Drops share IDs like ?igsh= and ?si= from the links Bettercord fixes."), rowIcon(10895, "ShieldIcon"), options.clean,
                    value => fixSetOption(site.id, "clean", value))),
            changed ? el(Group, {key:"manage"}, actionRow(ui, "reset", "Reset to defaults", null, () => {
                animateLayout(); fixResetOptions(site.id); fixSetChoice(site.id, site.services[0].id); }, !on, true)) : null]);
    }
    function openFixSite(siteId) {
        const ui = reviewUI();
        if (!ui.ActionSheet || typeof ui.showSheet !== "function") return;
        try { ui.showSheet({key:FIX_SITE_SHEET, content:el(FixSiteSheet, {siteId}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    // Laid out by when each part acts: joining (call volume, where calls play), the chimes Discord plays as people come
    // and go, and leaving (a goodbye sound for everyone). Each volume picker only shows once its part is on.
    function VoiceOptionsSettings() {
        useSettings("voiceOptions");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("voiceOptions"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const percent = n => tr("{n}%", {n}), percentSteps = BRIGHTNESS_STEPS.map(n => ({value:n, label:percent(n)}));
        const chimes = settings.voiceOptionsJoinSound || settings.voiceOptionsLeaveSound;
        const groups = [
            !on ? offCard("status", bcIcon(6826, "VoiceNormalIcon"), "voiceOptions") : null,
            el(Group, {key:"join", title:tr("When you join")},
                switchRow(Switch, "voiceOptionsVolume", "Start at a set volume", "How loud everyone sounds each time you join a voice channel.", rowIcon(6826, "VoiceNormalIcon"))),
            settings.voiceOptionsVolume ? el(PresetOrCustom, {key:"volume", title:"Call volume", value:settings.voiceOptionsVolumeLevel, disabled:!on, placeholder:50, min:0, max:100,
                inputLabel:tr("Volume, 0 to 100"), format:percent, presets:percentSteps, onChange:value => setSetting("voiceOptionsVolumeLevel", value),
                hint:"0% joins with everyone muted. You can still change it in the call."}) : null,
            radioGroup(ui, "output", "Play calls through", "voiceOptionsOutput", on, [
                ["default", "Don't change", null, rowIcon(18032, "SparklesIcon")],
                ["speaker", "Speaker", null, rowIcon(6826, "VoiceNormalIcon")],
                ["earpiece", "Earpiece", null, rowIcon(12615, "PhoneIcon")],
                ["bluetooth", "Bluetooth", null, rowIcon(13561, "HeadphonesIcon")],
                ["wired", "Wired headset", null, rowIcon(13561, "HeadphonesIcon")]]),
            footnote("outputNote", "If it isn't connected, Discord picks as usual."),
            el(Group, {key:"sounds", title:tr("Join and leave chimes")},
                switchRow(Switch, "voiceOptionsJoinSound", "Join chime", "Plays as people join the voice channel.", rowIcon(9269, "BellIcon")),
                switchRow(Switch, "voiceOptionsLeaveSound", "Leave chime", "Plays as people leave the voice channel.", rowIcon(10912, "BellSlashIcon"))),
            chimes ? el(PresetOrCustom, {key:"soundVolume", title:"Chime volume", value:settings.voiceOptionsSoundVolume, disabled:!on, placeholder:100, min:0, max:100,
                inputLabel:tr("Volume, 0 to 100"), format:percent, presets:percentSteps, onChange:value => setSetting("voiceOptionsSoundVolume", value),
                hint:"Only these two chimes change. Voices and other sounds stay the same."}) : null,
            el(Group, {key:"exit", title:tr("When you leave")},
                switchRow(Switch, "voiceOptionsExit", "Goodbye sound", "When you tap Disconnect, a soundboard sound plays for everyone in the channel. Needs Nitro.", rowIcon(13559, "SoundboardIcon"))),
            settings.voiceOptionsExit ? el(VoiceSoundPicker, {key:"exitSound", on}) : null,
            settings.voiceOptionsExit && !voiceNitro() ? footnote("exitNitro", "Your account doesn't have Nitro, so no sound is sent.") : null];
        return settingsBody(ui, groups);
    }
    // Listen along: from a friend's Spotify activity on their profile, play the same song at the same spot on your own
    // Spotify, and follow them as they change tracks. Discord's own Spotify connection already hands the app a token for
    // your account (its Play on Spotify code uses it), and Spotify's web API starts the track. Spotify's phone app only
    // starts a track when it is told an album or playlist to play it from, so the track's album is looked up from its
    // id: a friend's activity carries the id and the start time, but not the album.
    const LISTEN_ALONG_ICON = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAEgAAABICAYAAABV7bNHAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJcEhZcwAADsMAAA7DAcdvqGQAAAXzSURBVHhe7ZxNaF1FFMeTRxZZZOGi4FtEqNBFF10oBOwiYIWAKQgtqNBFFy247MJFBEEXka6kiyyKUFCIgotCFSIoNrSgoKCiYsGFQrtoUWglgkKFFiyJv/+954bk5d658+6bmbx3fT84nPsxc2bmZO58v0yMGTNmzJgxI8uk6X1ha2trBjnJ5fPIQWRWz+GWZHJy8jv0ZfTD7On/BXPM8ubm5gO0E8JsIBe4PGDR2w2FnUN+y4vvj+IgR81MO6GAp5DaWlMFcf9FXjFz7YKCqeY0dk6BnIQ6ZmbbAQWaoWB9f1ZVYOsuqmvmo9IxHZsleqKihxoYbHVx0Hm7jUr0bp6CqMfaoFDT9igI2HyIzSeQP+1RFKLXIApyMrRzhNmM3mCn+MQ0CIwCzo9muyCFgzRCjkVM2xkpHBSsce6Fz6wVDpoyPZKkcNDvpoNDGxTNdsFIOwhum45GCgetm47B16ajkWKgeAC5S4MatC3C5iPUk51OJ+pnFr0G2Uj3Un4XlLXYzkmGahETzL/QQcDWfeSQmW8HFGgR0VLFwGDnJTPbLijYkpVxEJbNXDvBSS8g962w3ihOa2tOLxR0Flm1sjshnJZZryD70ubs67aPFfoUkm370ONl8zb8snPb5xL6np6PGTOmdSRvg2h35lDaAHwcUZsj0Q5Fl7Ym2z2lDfobpXZHogmpRsx/8P4GEn3+tZMUc7FpZIHLE8giBRxoAQ1bmrpcRT7D1lVEzhw91EMhq8jAm4VVYFtDgFVLcjQg310yvaLM58WID2lFW9YNBvksTmwEm5T6QHqfWxaGF/J5kIz+nGc5DfpDIK9yOdxr3mRwgYxuZLlOBOm9ixr+80Jk9BySsq3RJFcn0oYfMnsxz3YaSE8nOuYt+WQ0Ggep5jD+uGi30cEx90jvOeRXe1QJedMEWLXsGUQD0KKHKwaeP2LnU+RG9jQ0ZFZtTsrP6gGi0XclBJtCzhDulyySB4TVkb6wjTzG1FulbpBPW/KlEGSeMD/lofuHuDdRg7drGNEpsdRd+YolXwrvg3US2DmPal6biLycWUoEGdaA8zFLfg+8D95JYPMKqn8nEUnTh9Qj5Dct+T3w7pwFCw62L1gy/hBpxeIngfTUpZeeSuO52hznZ2XxG0N8LQP7QWDNypP1WoL0Sg9o8mqKd84GmffaDFCvpnlho3wTb/sP5LP1/AZjhqTzHdL72C57Oc27p+y6FN7fQR4hy8hxCtr3gj/xNH56Pb9zIC/izWjrOWWQ3k1Lfg+88xnn7NpY5F7t57X8lT/EUZs77axBBFjAm8FPqNawZnoXZPgQeTlst94QR6Pw41y+RXl0IsQL4qgHna/7xLRMmpo7pntpPJijsI0+OcKeqHPQoumUaNOwDM2tBgIHXUeepuDX7VEdRysdRJWew5jXUiYJBls4J82qY3VBfpuB/X4+ua6rBvn+NussCZ6164Eh0//YZS/B1p3Jb/HJvWyPSuH9rMtB2rdyQmF+wMj76GA/mcRe1ZAi+FCDfNe2Ry4H1f7FKMxrpkP+NKmq16xqmxqBc86gruV35RDmdmMHEXkNx3xptyFPvFc5O8iRX/KtVQntpa2S/5n8aSVOB9XVirdNK9Haz9EXbJWmS2Gqun9vcMwR7H+DLdUeH5wOqvQuidzqdDrf2q0I1oDCs6Z3QZrabm4M8eUUOedI/sSLdZeDXFX6A9MFIdug0t+j6g9CIfteRyZOP5/UNsTTcOAjl4M+Mb0HIn5olwXBHITtw2Suyt47pr1o8Ent5D3iVY+TMKylhS/Qu+DZVxZkG571fSizhtLtHZ5r8uxc6+F9ttvCpRbxG+XL4tX/0QlUrKtks2i0/gvCngGkhQky68eOZt6VE2TeORfM9A753m4bQXz/BbNhhAJouyYK2HZuFIwMFMTrGHE/YFO1N+niYFQo0BISattH/0ClPc4poFDHKFzjRXritv8EP+XUr4lUm7RL6oU5VXt9zt5qX0/ax4CCa5HvRUTzw0wYz6g31sBXoknvOs80l6xZD5qY+A+847Y2djRpHwAAAABJRU5ErkJggg==";
    const listenAlong = {userId:null, syncId:null, start:0, timer:null, missing:0, busy:false, token:null, tokenAt:0, albums:new Map(), syncedAt:0, checkedAt:0, wrong:0, buttonWidth:0, listeners:new Set()};
    // The sync adjustment from the Listen along page, in milliseconds. Their status can be a few seconds off, so you can shift yours.
    function listenAlongShift() {
        const n = Number(settings.listenAlongOffset);
        return Number.isFinite(n) ? Math.max(-10, Math.min(10, Math.round(n))) * 1000 : 0;
    }
    function listenAlongNotify() { listenAlong.listeners.forEach(fn => { try { fn(); } catch (_) { void _; } }); }
    function listenAlongActive() { return listenAlong.timer !== null; }
    function listenAlongStop(message) {
        if (listenAlong.timer !== null) { global.clearInterval(listenAlong.timer); listenAlong.timer = null; }
        listenAlong.userId = null; listenAlong.syncId = null; listenAlong.busy = false;
        listenAlongNotify();
        if (message) try { reviewToast(reviewUI(), message); } catch (_) { void _; }
    }
    // A token for your Spotify account from Discord's own connection. It lasts about an hour, so one is reused for 45 minutes.
    function listenAlongToken(fresh) {
        if (!fresh && listenAlong.token && Date.now() - listenAlong.tokenAt < 45 * 60000) return Promise.resolve(listenAlong.token);
        const HTTP = inspectedExport(1287, "HTTP"), store = inspectedExport(7476, "default");
        let accounts = [];
        try { accounts = (store && typeof store.getAccounts === "function" && store.getAccounts()) || []; } catch (_) { void _; }
        const spotify = accounts.find(a => a && a.type === "spotify");
        if (!HTTP || !spotify) return Promise.reject({code:"noAccount"});
        return HTTP.get({url:"/users/@me/connections/spotify/" + spotify.id + "/access-token"}).then(res => {
            const token = res && res.body && res.body.access_token;
            if (!token) throw {code:"noToken"};
            listenAlong.token = token; listenAlong.tokenAt = Date.now();
            return token;
        }, () => { throw {code:"noToken"}; });
    }
    function listenAlongApi(method, path, body, retried) {
        return listenAlongToken(retried).then(token => {
            const opts = {method, headers:{Authorization:"Bearer " + token, "Content-Type":"application/json"}};
            if (body) opts.body = JSON.stringify(body);
            return fetchWithTimeout("https://api.spotify.com/v1" + path, opts, 12000, "Spotify request timed out");
        }).then(r => r.status === 401 && !retried ? listenAlongApi(method, path, body, true) : r.text().then(text => ({status:r.status, text})));
    }
    function listenAlongJson(r) { try { return JSON.parse(r.text); } catch (_) { return null; } }
    function listenAlongAlbum(id) {
        const known = listenAlong.albums.get(id);
        if (known) return Promise.resolve(known);
        return listenAlongApi("GET", "/tracks/" + encodeURIComponent(id)).then(r => {
            const json = listenAlongJson(r), uri = json && json.album && json.album.uri;
            if (!uri) throw {code:"noTrack", status:r.status};
            if (listenAlong.albums.size > 200) listenAlong.albums.clear();
            listenAlong.albums.set(id, uri);
            return uri;
        });
    }
    // The device you are using now, or else your phone. Never another device.
    function listenAlongDevice() {
        return listenAlongApi("GET", "/me/player").then(r => {
            const json = listenAlongJson(r);
            if (json && json.device && json.device.id) return json.device.id;
            return listenAlongApi("GET", "/me/player/devices").then(d => {
                const phone = ((listenAlongJson(d) || {}).devices || []).find(x => x && x.type === "Smartphone");
                if (!phone) throw {code:"noDevice"};
                return phone.id;
            });
        });
    }
    function listenAlongPlay(activity) {
        listenAlong.syncId = activity.sync_id; listenAlong.start = activity.timestamps.start;
        return Promise.all([listenAlongAlbum(activity.sync_id), listenAlongDevice()]).then(([album, device]) =>
            listenAlongApi("PUT", "/me/player/play?device_id=" + encodeURIComponent(device),
                {context_uri:album, offset:{uri:"spotify:track:" + activity.sync_id}, position_ms:Math.max(0, Date.now() - activity.timestamps.start + listenAlongShift())})
        ).then(r => {
            listenAlong.syncedAt = Date.now(); listenAlong.wrong = 0;
            if (r.status >= 300) throw {code:"play", status:r.status, text:r.text};
        });
    }
    function listenAlongProblem(error) {
        const body = error && error.text ? String(error.text) : "";
        if (error && error.code === "noAccount") return tr("Link your Spotify account in Discord's settings first.");
        if (/PREMIUM_REQUIRED/.test(body)) return tr("Listen along needs Spotify Premium.");
        if (/NO_ACTIVE_DEVICE/.test(body) || (error && (error.code === "noDevice" || error.status === 404))) return tr("Open Spotify on your phone and play anything, then try again.");
        return tr("Listen along couldn't reach Spotify. Try again.");
    }
    function listenAlongActivity() {
        const presence = inspectedExport(5623, "default");
        let list = [];
        try { list = (presence && presence.getActivities(listenAlong.userId)) || []; } catch (_) { void _; }
        return list.find(a => a && a.sync_id && a.timestamps && a.timestamps.start) || null;
    }
    // About every eight seconds when nothing changed: you pausing or picking another song ends it, and a position that has drifted is corrected.
    function listenAlongCheck(activity) {
        const now = Date.now();
        if (now - listenAlong.syncedAt < 8000 || now - listenAlong.checkedAt < 8000) return Promise.resolve();
        listenAlong.checkedAt = now;
        return listenAlongApi("GET", "/me/player").then(r => {
            const json = listenAlongJson(r), item = json && json.item;
            if (!item || !json.is_playing || (item.id !== activity.sync_id && item.name !== activity.details)) {
                // Your song can end, and Spotify move on to the next one in the album, a moment before their status shows the new song.
                // That is picked up as a change and starts over, so only a mismatch that lasts three checks in a row ends it.
                if (++listenAlong.wrong >= 3) listenAlongStop(tr("Listen along stopped because you changed what's playing"));
                return null;
            }
            listenAlong.wrong = 0;
            const expected = Date.now() - activity.timestamps.start + listenAlongShift();
            if (Math.abs(json.progress_ms - expected) <= 3000) return null;
            return listenAlongApi("PUT", "/me/player/seek?position_ms=" + Math.max(0, Math.round(expected)) + "&device_id=" + encodeURIComponent(json.device.id))
                .then(() => { listenAlong.syncedAt = Date.now(); });
        });
    }
    function listenAlongTick() {
        if (!isAppActive() || listenAlong.busy || !listenAlongActive()) return;
        const activity = listenAlongActivity();
        if (!activity) {
            // A friend's presence can blink as the song changes, so it takes four checks in a row to count as ended.
            if (++listenAlong.missing >= 4) listenAlongStop(tr("Listen along ended"));
            return;
        }
        listenAlong.missing = 0;
        listenAlong.busy = true;
        const changed = activity.sync_id !== listenAlong.syncId || activity.timestamps.start !== listenAlong.start;
        (changed ? listenAlongPlay(activity) : listenAlongCheck(activity))
            .catch(error => { listenAlongStop(listenAlongProblem(error)); })
            .then(() => { if (listenAlongActive()) listenAlong.busy = false; });
    }
    function listenAlongStart(activity, userId) {
        listenAlongStop();
        listenAlong.userId = userId; listenAlong.missing = 0; listenAlong.syncId = null; listenAlong.busy = true;
        listenAlong.timer = global.setInterval(listenAlongTick, 2500);
        listenAlongNotify();
        listenAlongPlay(activity)
            .catch(error => { listenAlongStop(listenAlongProblem(error)); })
            .then(() => { if (listenAlongActive()) listenAlong.busy = false; });
    }
    // The feature's own icon in Bettercord's settings list, drawn through Discord's icon image so it takes the theme's icon color.
    function ListenAlongRowIcon(props) {
        const Base = inspectedExport(5957, "BaseIconImage");
        if (!Base) return null;
        const tokens = inspectedExport(575, "default");
        const color = (props && props.color) || (tokens && tokens.colors && tokens.colors.INTERACTIVE_ICON_DEFAULT);
        return el(Base, cloneRecord(props, {source:{uri:LISTEN_ALONG_ICON, width:72, height:72}, color}));
    }
    // The Play on Spotify button on a friend's profile (UserProfileActivityButtons 14082). The Listen along button goes
    // next to it, a small square one with the icon only, as on Discord's desktop app.
    function listenAlongButton(orig, self, args) {
        const [, redraw] = React.useState(0);
        const [rowHeight, setRowHeight] = React.useState(0);
        React.useEffect(() => {
            const fn = () => redraw(n => n + 1);
            listenAlong.listeners.add(fn);
            return () => { listenAlong.listeners.delete(fn); };
        }, []);
        const row = orig.apply(self, args);
        if (!enabled("listenAlong") || !row || typeof row !== "object" || !row.type || !row.props) return row;
        patchHit("listenAlong");
        const activity = args[0] && args[0].activity;
        const match = /^spotify:(\d+)$/.exec((activity && activity.party && activity.party.id) || "");
        let me = null;
        try { me = inspectedExport(1389, "default").getCurrentUser(); } catch (_) { void _; }
        // Not your own profile, and only an activity that carries what the sync needs.
        if (!match || !activity.sync_id || !activity.timestamps || (me && me.id === match[1])) return row;
        const active = listenAlongActive() && listenAlong.userId === match[1];
        const label = active ? tr("Stop listening along") : tr("Listen along");
        const props = cloneRecord(row.props, {key:"bettercord-listen-along", text:undefined, accessibilityLabel:label,
            variant:active ? "primary" : row.props.variant,
            onPress:() => { if (active) listenAlongStop(tr("Listen along ended")); else listenAlongStart(activity, match[1]); }});
        // The Spotify logo's slot, with the Listen along icon in it. It takes the theme's icon color.
        try { if (props.icon) props.icon = React.cloneElement(props.icon, {source:{uri:LISTEN_ALONG_ICON, width:72, height:72}, disableColor:false}); } catch (_) { void _; }
        const View = RN.View;
        // While listening along the button is Spotify's green, so it is plain to see that it is on. It keeps the size of the
        // other button: a square as tall as the row.
        const control = active && RN.Pressable && RN.Image ?
            el(RN.Pressable, {key:"bettercord-listen-along", onPress:props.onPress, accessibilityRole:"button", accessibilityLabel:label, accessibilityState:{selected:true},
                style:{width:listenAlong.buttonWidth || rowHeight || 44, height:rowHeight || 44, borderRadius:8, backgroundColor:"#1DB954", alignItems:"center", justifyContent:"center"}},
                el(RN.Image, {source:{uri:LISTEN_ALONG_ICON}, style:{width:20, height:20, tintColor:"#ffffff"}})) :
            // Discord's button is wider than it is tall. Its width is kept while it is drawn, so the green one can be exactly as wide.
            el(View, {key:"bettercord-listen-along-wrap", onLayout:event => {
                const layout = event && event.nativeEvent && event.nativeEvent.layout, width = layout ? Math.round(layout.width) : 0;
                if (width > 0) listenAlong.buttonWidth = width;
            }}, el(row.type, props));
        // The height of the Play on Spotify button is measured once it is drawn, and the green button takes it for its width and height.
        const measure = event => {
            const layout = event && event.nativeEvent && event.nativeEvent.layout, height = layout ? Math.round(layout.height) : 0;
            if (height > 0 && height !== rowHeight) setRowHeight(height);
        };
        return el(View, {style:{flexDirection:"row", alignItems:"stretch", gap:8}}, el(View, {style:{flex:1}, onLayout:measure}, row), control);
    }
    // Listen along's page: how far to shift your song against theirs, since their status can be a few seconds off.
    function ListenAlongSettings() {
        useSettings("listenAlong");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("listenAlong"), Slider = inspectedExport(14480, "Slider"), Text = inspectedExport(5762, "Text");
        const offset = typeof settings.listenAlongOffset === "number" ? settings.listenAlongOffset : 0;
        const shown = offset === 0 ? tr("No change") : offset > 0 ? tr("{n} s forward", {n:offset}) : tr("{n} s back", {n:-offset});
        const groups = [
            on ? null : offCard("status", ListenAlongRowIcon, "listenAlong"),
            groupTitle("title", tr("Sync adjustment")),
            el(RN.View, {key:"slider", style:{paddingHorizontal:16, gap:8}},
                Text ? el(Text, {variant:"text-md/semibold", color:"text-strong"}, shown) : el(RN.Text, {style:{color:"#dbdee1", fontSize:16, fontWeight:"600"}}, shown),
                Slider ? el(Slider, {value:offset, minimumValue:-10, maximumValue:10, step:1, tapToSeek:true, disabled:!on,
                    onValueChange:value => setSetting("listenAlongOffset", Math.round(value))}) : null),
            footnote("how", tr("If your song is behind your friend's, move the slider right. If it is ahead, move it left."))];
        return settingsBody(ui, groups);
    }
    // Fake deafen's page: whether the mic stays muted while you look deafened.
    function FakeDeafenSettings() {
        useSettings("fakeDeafen");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("fakeDeafen"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const groups = [
            on ? null : offCard("status", bcIcon(9322, "HeadphonesSlashIcon"), "fakeDeafen"),
            el(Group, {key:"mic", title:tr("Microphone")},
                switchRow(Switch, "fakeDeafenMuteMic", "Keep my microphone muted", "You can't talk while you look deafened, and unmuting ends it. Turn this off to keep your mic working.", rowIcon(12665, "MicrophoneIcon"))),
            footnote("how", "In a call, open the voice controls and use the Fake deafen switch under Deafen.")];
        return settingsBody(ui, groups);
    }
    function TenorSettings() {
        useSettings("tenorGifs");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("tenorGifs"), Icon = bcIcon(11219, "GifIcon");
        const groups = [
            !on ? offCard("status", Icon, "tenorGifs") : tenor.down ? statusCard("status", "Discord's own GIFs show until it answers again.",
                {title:tr("Tenor isn't answering"), IconComponent:bcIcon(6806, "ImageWarningIcon")}) : null,
            radioGroup(ui, "source", "GIFs from", "tenorGifsSource", on, [
                ["both", "Tenor and Discord's GIFs", "Tenor's come first, with Discord's mixed in, so you get the most choice.", rowIcon(13564, "ImagesIcon")],
                ["tenor", "Only Tenor", "Search, trending and categories all come from Tenor, like before.", rowIcon(6812, "ImageIcon")]]),
            footnote("note", "What you search for goes to Tenor, without your Discord account. GIFs you pick are sent as tenor.com links, which play for everyone.")];
        return settingsBody(ui, groups);
    }
    // The page: what's happening, a preview, and the sites. Everything about one site (its service, post style, translation,
    // dark posts and tracking) lives in that site's own sheet, so the page never fills up with options that only some sites have.
    function FixEmbedsSettings() {
        useSettings("fixEmbeds");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("fixEmbeds"), Group = ui.TableRowGroup || RN.View, Icon = bcIcon(15185, "EmbedIcon");
        const none = !fixRows().some(row => fixService(fixEmbeds.sites[row[0]]));
        const changed = settings.fixEmbedsSites !== "" || settings.fixEmbedsOptions !== "";
        const groups = [
            !on ? offCard("status", Icon, "fixEmbeds") : none ? statusCard("status", "Turn on a site below.", {title:tr("No sites turned on"), IconComponent:Icon}) :
                fixEmbeds.count ? statusCard("status", pl(fixEmbeds.count, "Fixed {n} link since Discord opened.", "Fixed {n} links since Discord opened."),
                    {title:tr("Fixing links"), IconComponent:Icon}) : null,
            el(FixEmbedsPreview, {key:"preview", on}),
            el(FixSiteList, {key:"sites", on}),
            changed ? el(Group, {key:"manage", title:tr("Manage")}, actionRow(ui, "reset", "Reset to defaults", "Every site back to how it started.", () =>
                confirmAction("Reset to defaults?", "Every site goes back to how it started, posts show in full and untranslated, and tracking is removed again.", "Reset", () => {
                    animateLayout(); setSetting("fixEmbedsSites", ""); setSetting("fixEmbedsOptions", ""); }), !on, true)) : null,
            footnote("note", "Only the link changes, and only when you send or edit a message. Links in code or in <angle brackets> are sent as written.")];
        return settingsBody(ui, groups);
    }
    // Pastel names: a live chat preview showing names in their own pastel color (and Sam with a role color).
    // The switches below (Replace role colors, Color message text) update the preview live.
    function PastelPreview(props) {
        useSettings("pastelize");
        const s=useChatPreviewStyles(), k=usePreviewChrome(), on=!!props.on;
        const tint=(seed,sat,light,fallback) => { const c=on && pastelColor(seed,sat,light); return c ? c.hex : fallback; };
        const people=[["Alex","#3ba55c",tr("Has anyone tried the new update?"),null],["Sam","#eb459e",tr("Yes, it looks great!"),"#e67e22"],["Jordan","#faa61a",tr("Same here.")]];
        const chat=people.map(([who,avatar,text,role],i) => {
            const kept=role && !settings.pastelAll;
            const name=kept ? role : tint(who,0.75,0.6,s.name.color);
            const body=on && settings.pastelContent && !kept ? tint(who,0.85,0.75,null) : null;
            return el(RN.View,{key:who},previewMessage(s,who,who,avatar,tr(["Today at 4:01 PM","Today at 4:03 PM","Today at 4:05 PM"][i]),
                el(RN.Text,{style:body ? [s.text,{color:body}] : s.text},text),{nameColor:name}));
        });
        return el(RN.View,{key:"preview"},
            previewScreen(s,"preview","Pastel names preview",[el(RN.View,{key:"chat"},chat)],
                {header:previewHeader(k,{title:"general"}),
                 footer:previewInput(k,s,{placeholder:tr("Message {channel}",{channel:"#general"})})}));
    }
    function PastelSettings() {
        useSettings("pastelize");
        useLanguage();
        const ui=reviewUI();
        if (!React || !RN) return null;
        const on=enabled("pastelize"), Group=ui.TableRowGroup || RN.View, Switch=ui.TableSwitchRow;
        const groups=[
            on ? null : offCard("status",bcIcon(17445,"PaintPaletteIcon"), "pastelize"),
            el(PastelPreview,{key:"preview",on}),
            el(Group,{key:"colors",title:tr("Colors")},
                switchRow(Switch,"pastelAll","Replace role colors","Every name uses its pastel color, even with a role color.",rowIcon(10656,"CrownIcon")),
                switchRow(Switch,"pastelContent","Color message text","What people write is colored too, in a lighter shade of their name.",rowIcon(6805,"TextIcon"))),
            footnote("note","Each person always gets the same color, on every device.")];
        return settingsBody(ui,groups);
    }
    // Device indicators: the icons shown where Discord shows them, inside the screen around them: a DM's header, the
    // member list and a profile, each following its own switch. Pick the screen, or change Alex's devices to see them update.
    const PLATFORM_DEMO = [{desktop:"online", mobile:"idle"}, {mobile:"online"}, {desktop:"dnd", web:"dnd"}, {embedded:"online", desktop:"idle"}];
    const PLATFORM_SCREENS = [["piDmHeader"], ["piUserList"], ["piProfile"]];
    const PLATFORM_PEOPLE = [["Sam", "#eb459e", {desktop:"online"}], ["Riley", "#faa61a", {mobile:"online"}]];
    // Discord's segmented control inside a preview, as its own component so its theme hook only runs while it's shown.
    function PreviewSegmented(props) { return bettercordSegmented(props); }
    function PlatformPreview(props) {
        useSettings("platformIndicators");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), Press = RN.Pressable || RN.View;
        const blank = {demo:0, screen:"piDmHeader", pulse:null};
        const [state, setState] = React.useState(blank), demo = state.demo, on = props.on;
        const update = change => setState(st => Object.assign({}, st, typeof change === "function" ? change(st) : change));
        const shown = key => on && settings[key];
        const clients = PLATFORM_DEMO[demo % PLATFORM_DEMO.length];
        const statusOf = c => c.desktop || c.mobile || c.web || c.embedded || "offline";
        const icons = (place, c, keyed) => shown(place) ? popIn(place + ":" + (keyed || "") + demo, el(RN.View, {style:{flexDirection:"row", gap:2, alignItems:"center", overflow:"visible", flexShrink:0}},
            Object.keys(c).map(platform => el(RN.View, {key:platform, style:{overflow:"visible", alignItems:"center", justifyContent:"center"}, accessible:true, accessibilityLabel:tr(PLATFORM_LABELS[platform]) + ": " + tr(PLATFORM_STATUS[c[platform]])},
                el(PlatformPng, {platform, color:PLATFORM_COLORS[c[platform]]}))))) : null;
        // Discord's avatar: a status dot, or a small phone instead when the only device is a phone (unless hidden).
        const avatar = (letter, color, c, size, ring) => {
            const mobileOnly = !!c.mobile && Object.keys(c).length === 1, phone = mobileOnly && !(on && settings.piHideMobile), dot = Math.round(size * 0.3);
            return el(RN.View, {style:{width:size, height:size}},
                el(RN.View, {style:{width:size, height:size, borderRadius:size / 2, backgroundColor:color, alignItems:"center", justifyContent:"center"}},
                    el(RN.Text, {style:{color:"#ffffff", fontWeight:"700", fontSize:Math.round(size * 0.42)}}, letter)),
                el(RN.View, {style:{position:"absolute", right:-2, bottom:-2, padding:Math.max(2, Math.round(size / 24)), borderRadius:size, backgroundColor:ring || s.chat.backgroundColor}},
                    phone ? el(RN.View, {style:{width:Math.round(dot * 0.72), height:Math.round(dot * 1.1), borderRadius:2, backgroundColor:STATUS_HEX[statusOf(c)]}}) :
                        el(RN.View, {style:{width:dot, height:dot, borderRadius:dot / 2, backgroundColor:STATUS_HEX[statusOf(c)]}})));
        };
        const ripple = tapRipple(state.pulse, "alex", {left:12, top:4});
        const screen = state.screen, Text = RN.Text;
        // A DM with Alex: Discord's header with the icons next to the name, a short chat and the message bar.
        const dm = () => [
            el(RN.View, {key:"msgs", style:{paddingTop:4}},
                previewMessage(s, "a1", "Alex", "#3ba55c", tr("Today at 4:01 PM"), el(Text, {style:s.text}, tr("Are you coming to the game tonight?"))),
                previewMessage(s, "a2", tr("You"), "#5865f2", tr("Today at 4:02 PM"), el(Text, {style:s.text}, tr("Yes, see you there!")))),
            previewInput(k, s, {placeholder:tr("Message {channel}", {channel:"@Alex"})})];
        const dmHeader = () => el(RN.View, {key:"hd"}, previewHeader(k, {title:"Alex", leading:avatar("A", "#3ba55c", clients, 32, k.header.backgroundColor),
            badges:icons("piDmHeader", clients), icons:[[9115, "PhoneCallIcon"], [10963, "VideoIcon"], [7422, "MagnifyingGlassIcon"]]}), ripple);
        // The member list: Discord's "Online — 3" header and a row per person, status under the name.
        const memberRow = (name, color, c, alex) => el(RN.View, {key:name, style:[{flexDirection:"row", alignItems:"center", gap:12, paddingHorizontal:16, paddingVertical:6},
            alex ? {marginHorizontal:8, paddingHorizontal:8, borderRadius:8} : null]},
            avatar(name.slice(0, 1), color, c, 32), el(RN.View, {style:{flex:1}},
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}}, el(Text, {style:[s.name, {fontSize:15}], numberOfLines:1}, name), icons("piUserList", c, name)),
                el(Text, {style:s.muted}, tr(PLATFORM_STATUS[statusOf(c)] || "Online"))), alex ? ripple : null);
        const list = () => [el(RN.View, {key:"members", style:{paddingTop:6, paddingBottom:8}},
            el(Text, {style:[k.category, {paddingHorizontal:16, paddingBottom:4}]}, tr("Online").toUpperCase() + " \u2014 3"),
            memberRow("Alex", "#3ba55c", clients, true), PLATFORM_PEOPLE.map(([n, color, c]) => memberRow(n, color, c, false)))];
        // A profile: Discord's banner, the 80px avatar with 6px cutout overlapping it, the name with the icons and action buttons.
        const profile = () => [el(RN.View, {key:"profile"},
            el(RN.View, {style:{height:68, backgroundColor:"#2d7d46"}}),
            el(RN.View, {style:{paddingHorizontal:16, marginTop:-42, gap:6, paddingBottom:12}},
                el(RN.View, {style:{alignSelf:"flex-start", padding:6, borderRadius:46, backgroundColor:s.chat.backgroundColor}}, avatar("A", "#3ba55c", clients, 72), ripple),
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8, marginTop:2}}, el(Text, {style:[s.name, {fontSize:22, fontWeight:"800"}]}, "Alex"), icons("piProfile", clients)),
                el(Text, {style:[s.muted, {fontSize:14, fontWeight:"600"}]}, "alex"),
                el(RN.View, {style:{flexDirection:"row", gap:8, marginTop:4}},
                    el(RN.View, {style:[k.brand, {flex:1, borderRadius:20, paddingVertical:10, alignItems:"center", flexDirection:"row", justifyContent:"center", gap:8}]},
                        el(bcIcon(6796, "ChatIcon"), {size:"sm", color:k.brandText.color}), el(Text, {style:[k.brandText, {fontWeight:"600"}]}, tr("Message"))),
                    el(RN.View, {style:[k.secondary, {width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center"}]},
                        el(bcIcon(9115, "PhoneCallIcon"), {size:"sm", color:k.secondaryText.color})),
                    el(RN.View, {style:[k.secondary, {width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center"}]},
                        el(bcIcon(10963, "VideoIcon"), {size:"sm", color:k.secondaryText.color})))))];
        const body = screen === "piDmHeader" ? dm() : screen === "piUserList" ? list() : profile();
        const header = screen === "piDmHeader" ? dmHeader() : screen === "piUserList" ? previewHeader(k, {title:"general"}) : null;
        const off = on && !settings[screen] ? el(RN.View, {key:"off", style:{marginHorizontal:12, marginBottom:8, padding:10, borderRadius:8, backgroundColor:"#4e505833"}},
            el(Text, {style:[s.muted, {fontSize:13}]}, tr("Off in your options: no icons here"))) : null;
        const now = Object.keys(clients).map(platform => tr(PLATFORM_LABELS[platform]) + " (" + tr(PLATFORM_STATUS[clients[platform]]) + ")").join(", ");
        const tryBar = on ? el(RN.View, {key:"try", style:[k.strip, {padding:12, gap:10}]},
            el(PreviewSegmented, {key:"platformScreen", value:screen, onChange:value => update({screen:value}),
                items:PLATFORM_SCREENS.map(([key]) => ({value:key, label:tr(key === "piDmHeader" ? "DM" : key === "piUserList" ? "Members" : "Profile")}))}),
            // One compact row: where Alex is right now, and a round button that switches to another mix of devices.
            el(Press, {onPress:() => { animateLayout(); update(st => ({demo:st.demo + 1, pulse:{who:"alex", id:"t" + (st.demo + 1)}})); },
                accessibilityRole:"button", accessibilityLabel:tr("Change Alex's devices"), accessibilityHint:tr("Tap to change Alex's devices"),
                style:{flexDirection:"row", alignItems:"center", gap:10, paddingLeft:4}},
                el(bcIcon(17045, "LaptopPhoneIcon"), {size:"sm", color:s.muted.color}),
                el(Text, {style:[s.muted, {flex:1, fontSize:13}], numberOfLines:2}, tr("Alex is on: {devices}", {devices:now})),
                el(RN.View, {style:[k.secondary, {width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center"}]},
                    el(bcIcon(11006, "RetryIcon"), {size:"sm", color:k.secondaryText.color})))) : null;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Device indicators preview", [el(RN.View, {key:"screen:" + screen, style:{minHeight:236, justifyContent:screen === "piDmHeader" ? "flex-end" : "flex-start"}}, popIn("screen:" + screen,
                el(RN.View, null, body))), off],
                {header, footer:tryBar}));
    }
    function PlatformSettings() {
        useSettings("platformIndicators");
        useLanguage();
        const ui=reviewUI();
        if (!React || !RN) return null;
        const on=enabled("platformIndicators"), Group=ui.TableRowGroup || RN.View, Switch=ui.TableSwitchRow;
        const hasPlace=!!(settings.piDmHeader || settings.piUserList || settings.piProfile);
        const groups=[
            !on ? offCard("status",bcIcon(17045,"LaptopPhoneIcon"), "platformIndicators") : !hasPlace ? statusCard("status","Turn on at least one place below.",
                {title:tr("Device indicators"),IconComponent:bcIcon(17045,"LaptopPhoneIcon")}) : null,
            el(PlatformPreview,{key:"preview",on}),
            el(Group,{key:"where",title:tr("Show icons")},
                switchRow(Switch,"piDmHeader","In DMs","Next to the name at the top of a DM.",rowIcon(7451,"EnvelopeIcon")),
                switchRow(Switch,"piUserList","In lists","Member list, friends, DM list and voice channels.",rowIcon(6814,"GroupIcon")),
                switchRow(Switch,"piProfile","On profiles","Next to the name on a profile.",rowIcon(12436,"UserIcon"))),
            el(Group,{key:"avatars",title:tr("Avatars")},
                switchRow(Switch,"piHideMobile","Hide the phone badge","Avatars show a plain status dot, since the icons already show mobile.",rowIcon(7341,"MobilePhoneIcon"))),
            footnote("note","Icons are colored by status on each device: desktop, mobile, web, console or VR.")];
        return settingsBody(ui,groups);
    }
    const highlightProcessed = new Map();
    const highlightRecent = new Map();
    function highlightColorHex(choice, defaultHex) {
        if (typeof choice !== "string" || choice === "default") return defaultHex;
        const clean = normalizeHighlightColor(choice);
        return clean.startsWith("#") ? clean : HIGHLIGHT_COLOR_MAP[clean] || defaultHex;
    }
    const highlightPairCache = new Map();
    function highlightCustomPair(choice, defaultHex, mult, alpha) {
        alpha = alpha || "1a";
        if (!RN || typeof RN.processColor !== "function") return null;
        if (highlightPairCache.owner !== RN.processColor) {
            highlightPairCache.clear();
            highlightPairCache.owner = RN.processColor;
        }
        const key = choice + ":" + defaultHex + ":" + mult + ":" + alpha;
        const cached = highlightPairCache.get(key);
        if (cached !== undefined) return cached;
        const hex = highlightColorHex(choice, defaultHex);
        const gutter = highlightProcess(hex);
        const background = highlightProcess(hex + alpha);
        const pair = gutter == null || background == null ? null : {backgroundColor:background, gutterColor:highlightEncodeGutter(gutter, mult)};
        highlightPairCache.set(key, pair);
        return pair;
    }
    function highlightProcess(colorStr) {
        if (!RN || typeof RN.processColor !== "function") return null;
        if (highlightProcessed.owner !== RN.processColor) {
            highlightProcessed.clear();
            highlightProcessed.owner = RN.processColor;
        }
        if (highlightProcessed.has(colorStr)) return highlightProcessed.get(colorStr);
        let value = null;
        try { value = RN.processColor(colorStr); } catch (_) { void _; }
        if (value != null) highlightProcessed.set(colorStr, value);
        return value;
    }
    function highlightEncodeGutter(colorInt, mult) {
        if (typeof colorInt !== "number") return colorInt;
        if (mult === 0) return ((256 - 9) << 24) | (colorInt & 0x00ffffff);
        if (!Number.isFinite(mult) || mult <= 1) return colorInt;
        const m = Math.max(2, Math.min(8, Math.floor(mult)));
        return ((256 - m) << 24) | (colorInt & 0x00ffffff);
    }
    function highlightMentioned(source, message) {
        if (!source || typeof source !== "object") return !!(message && message.mentioned);
        if (source.mentioned || message && message.mentioned || source.mention_everyone || source.mentionEveryone) return true;
        const mentions = source.mentions;
        const hasMentions = mentions && mentions.length > 0 && Array.isArray(mentions);
        const ref = source.referenced_message || source.referencedMessage && source.referencedMessage.message;
        const refAuthor = ref && ref.author && ref.author.id;
        // A role you have (@Moderators) is a mention too, the same as Discord's own highlight: ask its isRawMessageMentioned
        // (5888), which also knows which roles are yours in that server. It used to be skipped, so those rows lost the ping color.
        const roles = source.mention_roles || source.mentionRoles;
        if (roles && roles.length > 0 && highlightRoleMentioned(source)) return true;
        if (!hasMentions && !refAuthor) return false;
        const me = currentUser();
        const myId = me && me.id;
        if (!myId) return false;
        if (refAuthor === myId) return true;
        if (hasMentions) for (let i = 0; i < mentions.length; i++) {
            const u = mentions[i];
            if (u && (u === myId || u.id === myId)) return true;
        }
        return false;
    }
    function highlightRoleMentioned(source) {
        const me = currentUser(), check = inspectedExport(6551, "isRawMessageMentioned");
        if (!me || !me.id || typeof check !== "function") return false;
        // isRawMessageMentioned reads channel_id/mention_roles; a MessageRecord has the camelCase names instead. Only roles
        // are asked about here: everyone and user mentions are already checked above.
        const raw = {channel_id:source.channel_id || source.channelId, mention_roles:source.mention_roles || source.mentionRoles,
            mention_everyone:false, mentions:[]};
        try { return !!check({rawMessage:raw, userId:me.id, suppressEveryone:true, suppressRoles:false}); } catch (_) { return false; }
    }
    function highlightRemember(channelId, id, source) {
        if (!features.messageHighlight || typeof channelId !== "string" || !channelId || typeof id !== "string" || !id) return;
        const key = channelId + ":" + id;
        const existing = highlightRecent.get(key);
        if (existing && existing.source === source) return;
        if (existing) highlightRecent.delete(key);
        else if (highlightRecent.size >= 80) highlightRecent.delete(highlightRecent.keys().next().value);
        highlightRecent.set(key, {
            channelId,
            id,
            source,
            content:source && typeof source.content === "string" ? source.content : "",
            embeds:source && Array.isArray(source.embeds) ? source.embeds : null,
            components:source && Array.isArray(source.components) ? source.components : null
        });
    }
    function messageHighlightRedraw() {
        let d = dispatcher;
        if (!d) {
            const mod = inspectedExport(572, "default");
            if (mod && typeof mod.dispatch === "function") d = mod.dispatch.bind(mod);
        }
        if (typeof d !== "function" || !highlightRecent.size) return;
        const entries = Array.from(highlightRecent.values());
        entries.forEach(entry => {
            let live = null;
            try { if (msgStore && typeof msgStore.getMessage === "function") live = msgStore.getMessage(entry.channelId, entry.id); } catch (_) { void _; }
            const content = live && typeof live.content === "string" ? live.content : entry.content;
            const embeds = live && Array.isArray(live.embeds) ? live.embeds : entry.embeds;
            const components = live && Array.isArray(live.components) ? live.components : entry.components;
            const restore = {id:entry.id, channel_id:entry.channelId};
            if (embeds && embeds.length) restore.embeds = embeds.slice();
            if (components && components.length) restore.components = components.slice();
            if (content) {
                restore.content = content;
                const temp = cloneRecord(restore, {content:content + "\u200b"});
                try { d({type:"MESSAGE_UPDATE", message:temp}); } catch (_) { void _; }
                later(() => { try { d({type:"MESSAGE_UPDATE", message:restore}); } catch (_) { void _; } }, 60);
            } else if (restore.embeds || restore.components) {
                try { d({type:"MESSAGE_UPDATE", message:restore}); } catch (_) { void _; }
            }
        });
    }
    function messageRow(orig, self, args) { const row = features.localEdit ? localEditRow(args[0]) : args[0]; return messageRowResult(orig.call(self, row), row); }
    // generate(row) is called once per chat row as you scroll: skip the arguments object (2.3x).
    messageRow.call1 = (orig, self, row) => { if (features.localEdit) row = localEditRow(row); return messageRowResult(orig.call(self, row), row); };
    function safeRow(name, fn, message, raw) {
        const tag = "row:" + name;
        const errEntry = debugLog.runtimeErrors.get(tag);
        if (errEntry && errEntry.tripped) return message;
        try {
            const out = fn(message, raw);
            return out || message;
        } catch (err) {
            recordRuntimeError(tag, err);
            return message;
        }
    }
    function messageRowResult(result, row) {
        if (!result || !row || row.rowType !== 1 || !result.message) return result;
        const pastelOn = enabled("pastelize"), translateOn = enabled("translate"), noDeleteOn = enabled("noDelete"), highlightOn = enabled("messageHighlight"), bulkOn = features.bulkDelete && bulkDelete.active;
        let message = result.message;
        if (pastelOn) message = safeRow("pastelize", pastelMessage, message, row.message);
        if (features.pastelize && message.referencedMessage && message.referencedMessage.message) {
            const reply = safeRow("pastelizeReply", pastelReply, message.referencedMessage.message, row.message);
            if (reply !== message.referencedMessage.message) message = cloneRecord(message,{referencedMessage:cloneRecord(message.referencedMessage,{message:reply})});
        }
        if (features.timeoutDuration && enabled("timeoutDuration")) message = safeRow("timeoutDuration", timeoutTagMessage, message, row.message);
        if (features.voiceDownload && enabled("voiceDownload")) message = safeRow("voiceDownload", voiceDownloadMessage, message, row.message);
        if (features.staffTag && enabled("staffTag")) message = safeRow("staffTag", staffTagMessage, message, row.message);
        if (features.messageTimestamps && enabled("messageTimestamps")) message = safeRow("messageTimestamps", messageTimestampsApply, message, row.message);
        if (features.hideCosmetics && enabled("hideCosmetics")) message = safeRow("hideCosmetics", hideCosmeticsMessageRow, message, row.message);
        if (features.cleanUsernames && enabled("cleanUsernames")) message = safeRow("cleanUsernames", cleanUsernamesRow, message, row.message);
        if (features.bypassGates && enabled("bypassGates") && settings.bypassGatesSpoilers) message = safeRow("bypassGates", bypassGatesMessageRow, message, row.message);
        if (features.revealMaskedLinks && enabled("revealMaskedLinks")) message = safeRow("revealMaskedLinks", revealMaskedLinksRow, message, row.message);
        if (features.localNicknames && enabled("localNicknames")) message = safeRow("localNicknames", localNicknamesRow, message, row.message);
        if (features.showMeYourName && enabled("showMeYourName")) message = safeRow("showMeYourName", showMeYourNameRow, message, row.message);
        if (features.userTimezones && enabled("userTimezones")) message = safeRow("userTimezones", userTimezonesRow, message, row.message);
        if (features.noteIndicators && enabled("noteIndicators")) message = safeRow("noteIndicators", noteIndicatorsRow, message, row.message);
        if (features.readMoreCollapse && enabled("readMoreCollapse")) message = safeRow("readMoreCollapse", readMoreCollapseRow, message, row.message);
        if (features.betterPolls && enabled("betterPolls")) message = safeRow("betterPolls", betterPollsRow, message, row.message);
        if (features.quickEditLast && enabled("quickEditLast")) { try { quickEditRemember(row.message || message); } catch (_) { void _; } }
        if (message.referencedMessage && message.referencedMessage.message && ((features.localNicknames && enabled("localNicknames")) || (features.userTimezones && enabled("userTimezones")))) {
            let refMsg = message.referencedMessage.message;
            const refRaw = row.message && (row.message.referenced_message || row.message.referencedMessage);
            if (features.localNicknames && enabled("localNicknames")) refMsg = safeRow("localNicknamesReply", localNicknamesRow, refMsg, refRaw);
            if (features.userTimezones && enabled("userTimezones")) refMsg = safeRow("userTimezonesReply", userTimezonesRow, refMsg, refRaw);
            if (refMsg !== message.referencedMessage.message) message = cloneRecord(message, {referencedMessage:cloneRecord(message.referencedMessage, {message:refMsg})});
        }
        let next = message === result.message ? result : cloneRecord(result, {message});
        let kwMatch = false;
        if (features.keywordAlerts && enabled("keywordAlerts")) {
            const kwTag = "row:keywordAlerts", kwEntry = debugLog.runtimeErrors.get(kwTag);
            if (!kwEntry || !kwEntry.tripped) {
                try { kwMatch = !!keywordAlertsMatch(row.message || message); }
                catch (err) { recordRuntimeError(kwTag, err); }
            }
        }
        if (kwMatch && RN && typeof RN.processColor === "function") {
            const kwHighlight = highlightCustomPair("#5865f2", "#5865f2", 2, highlightAlpha(65));
            if (kwHighlight && !next.backgroundHighlight) next = cloneRecord(next, {backgroundHighlight:kwHighlight});
        }
        if (!translateOn && !features.translate && !(noDeleteOn && (edits.size || deleted.size)) && !highlightOn && !features.messageHighlight && !bulkOn) return next;
        const source = row.message || message;
        const channelId = source.channel_id || source.channelId || message.channelId;
        const id = source.id || message.id;
        // Before edit history, so the crossed-out old versions above it stay as they were written.
        if (translateOn) {
            let shown = translateRow(next.message, source, channelId, id);
            if (shown.referencedMessage) shown = translateReply(shown, source, channelId, id);
            if (shown !== next.message) next = cloneRecord(next, {message:shown});
        } else if (features.translate) translateSeen(source, channelId, id, null);
        if (edits.size && noDeleteOn) {
            const shown = withEditHistory(next.message, channelId, id);
            if (shown !== next.message) next = cloneRecord(next, {message:shown});
        }
        const bucket = deleted.size && noDeleteOn && deletedByChannel.get(channelId);
        const isDeletedRow = !!(bucket && bucket.has(deletedKey(channelId,id)));
        // "This message was deleted \u2022 Dismiss message" under it, in Discord's own ephemeral-message line.
        if (isDeletedRow && !next.message.ephemeralIndication)
            next = cloneRecord(next, {message:cloneRecord(next.message, {ephemeralIndication:noDeleteIndication(source,String(channelId),String(id))})});
        const needHighlightCheck = highlightOn || features.messageHighlight;
        const isMentionRow = !isDeletedRow && needHighlightCheck && highlightMentioned(source, next.message);
        if (features.messageHighlight && (isDeletedRow || isMentionRow || next.backgroundHighlight))
            highlightRemember(channelId, id, source);
        const mult = highlightOn ? (settings.messageHighlightStyle === "row" ? 0 : settings.messageHighlightThickness) : 1;
        if (isDeletedRow && RN && typeof RN.processColor === "function") {
            // Native row highlight schema from RowGeneratorConstants (7743). No injected notice, altered
            // message content, or AutoMod state. Only retained local rows are tinted.
            // Its color and brightness are NoDelete's own (Keep deleted messages page); only the bar width is Message highlights'.
            const custom = highlightCustomPair(settings.noDeleteColor, "#f23f43", mult, highlightAlpha(settings.noDeleteBrightness));
            if (custom) next = cloneRecord(next, {backgroundHighlight:custom});
        } else if (highlightOn && RN && typeof RN.processColor === "function") {
            const existing = next.backgroundHighlight;
            // A custom color, brightness, or borderless row style repaints the row; Discord's own yellow at Normal keeps its own highlight.
            if (isMentionRow && (settings.messageHighlightPingColor !== "default" || settings.messageHighlightBrightness !== 50 || settings.messageHighlightStyle === "row")) {
                const custom = highlightCustomPair(settings.messageHighlightPingColor, "#f23f43" === settings.messageHighlightPingColor ? "#f23f43" : "#f0b232", mult, highlightAlpha(settings.messageHighlightBrightness));
                if (custom) next = cloneRecord(next, {backgroundHighlight:custom});
            } else if (existing && typeof existing.gutterColor === "number" && mult !== 1) {
                next = cloneRecord(next, {backgroundHighlight:cloneRecord(existing, {gutterColor:highlightEncodeGutter(existing.gutterColor, mult)})});
            }
        }
        if (bulkOn && RN && typeof RN.processColor === "function" &&
            bulkDeleteCanSelect(source, channelId, isDeletedRow, bulkDeleteManageCached(channelId))) {
            const isSelected = bulkDelete.selected.has(String(id));
            const existing = next.backgroundHighlight;
            const hasGutter = !!(existing && typeof existing.gutterColor === "number");
            const code = (isSelected ? 32 : 16) + (hasGutter ? Math.max(1, Math.min(8, Math.floor(mult))) : 0);
            const baseGutter = hasGutter ? existing.gutterColor : (highlightProcess("#5865f2") || 0xff5865f2);
            const gutterColor = ((256 - code) << 24) | (baseGutter & 0x00ffffff);
            const selBg = isSelected ? highlightProcess("#5865f224") : null;
            const backgroundColor = isSelected && selBg != null ? selBg : (existing && existing.backgroundColor != null ? existing.backgroundColor : 0);
            next = cloneRecord(next, {backgroundHighlight:{backgroundColor, gutterColor}});
        }
        return next;
    }
    // Deferred retention bookkeeping; runs immediately where timers are absent.
    function later(fn, ms, immediate) { if (typeof global.setTimeout === "function") return global.setTimeout(fn, ms); if (immediate !== false) fn(); return undefined; }
    function inspectedExport(id, key) {
        // Demand-load only a verified bundled helper at the UI action/render boundary.
        // No module scans, remote scripts, or eager initialization of unrelated screens.
        if (typeof global.__r !== "function") return null;
        try {
            const exports = safeRequire(id), value = key === undefined ? exports : exports && exports[key];
            if (value == null && settings.debugLog) dlogMissing(id, key === undefined ? "*" : key, exports ? "no such export" : "module is empty");
            return value;
        } catch (error) { if (settings.debugLog) dlogMissing(id, key === undefined ? "*" : key, error); return null; }
    }
    // Once per module and export: after a Discord update moves something, this names exactly what a feature couldn't find.
    function dlogMissing(id, key, why) {
        try {
            const name = id + "." + String(key);
            if (debugLog.missing.has(name) || debugLog.missing.size >= 300) return;
            debugLog.missing.add(name);
            dlog("D", "hooks", "module " + name + ": " + (typeof why === "string" ? why : "threw " + dlogText(why)));
        } catch (_) { void _; }
    }
    const PLATFORM_COLORS = {online:"#23a55a",idle:"#f0b232",dnd:"#f23f43"};
    const PLATFORM_LABELS = {desktop:"Desktop",mobile:"Mobile",web:"Web",embedded:"Console",vr:"VR"};
    const PLATFORM_STATUS = {online:"Online",idle:"Idle",dnd:"Do Not Disturb"};
    // This user's clients as a stable key, so a badge only re-renders when its own presence changes.
    function platformClients(userId, myId) {
        let clients = presenceStore.getClientStatus(userId);
        if (myId === undefined) {
            const current = userStore && userStore.getCurrentUser();
            myId = current && current.id;
        }
        if (myId && myId === userId && sessionsStore && typeof sessionsStore.getSessions === "function") {
            clients = {};
            const sessions = sessionsStore.getSessions();
            if (sessions) for (const k in sessions) {
                if (Object.prototype.hasOwnProperty.call(sessions, k)) {
                    const session = sessions[k];
                    const client = session && session.clientInfo && session.clientInfo.client;
                    if (client && client !== "unknown") clients[client] = session.status;
                }
            }
        }
        return clients || null;
    }
    function clientsKey(clients) {
        if (!clients) return "";
        let key = "";
        for (const name in clients) key += name + ":" + clients[name] + ",";
        return key;
    }
    function platformKey(userId, myId) { return clientsKey(presenceStore && platformClients(userId, myId)); }
    // One listener per store for every badge on screen, not two per badge. Each change works
    // out a person's clients once, however many badges show them, and wakes only those badges.
    const platformSubs = new Map(), platformStores = new Set();
    // PresenceStore changes for every presence update of anyone: the key is built without temporary arrays.
    function platformChanged() {
        if (!platformSubs.size) return;
        const current = userStore && userStore.getCurrentUser();
        const myId = current && current.id || null;
        platformSubs.forEach((entry, userId) => {
            const key = platformKey(userId, myId);
            if (key !== entry.key) { entry.key = key; entry.fns.forEach(fn => fn()); }
        });
    }
    function platformSubscribe(userId, fn) {
        let entry = platformSubs.get(userId);
        if (!entry) platformSubs.set(userId, entry = {key:platformKey(userId), fns:new Set()});
        entry.fns.add(fn);
        [presenceStore,sessionsStore].forEach(store => {
            if (store && !platformStores.has(store) && typeof store.addChangeListener === "function" && typeof store.removeChangeListener === "function") {
                platformStores.add(store); store.addChangeListener(platformChanged);
            }
        });
        return () => {
            entry.fns.delete(fn);
            if (!entry.fns.size && platformSubs.get(userId) === entry) platformSubs.delete(userId);
            if (!platformSubs.size) { platformStores.forEach(store => store.removeChangeListener(platformChanged)); platformStores.clear(); }
        };
    }
    function PlatformBadges(props) {
        useSettings("platformIndicators");
        const [,update] = React.useState(0);
        // SessionsStore is the upstream source for the current user's own clients.
        if (enabled("platformIndicators")) {
            if (!sessionsStore) sessionsStore = inspectedExport(5444,"default");
            if (!presenceStore) presenceStore = inspectedExport(5623,"default");
            if (!userStore) userStore = inspectedExport(1389,"default");
        }
        const userId = props.userId;
        React.useEffect(() => platformSubscribe(userId, () => update(n => n+1)),[presenceStore,sessionsStore,userId]);
        if (!enabled("platformIndicators") || !presenceStore || !RN) return null;
        const clients = platformClients(userId);
        if (!clients) return null;
        const colors = PLATFORM_COLORS, labels = PLATFORM_LABELS;
        // One icon per reported client, in presence order.
        const icons = Object.keys(clients).filter(key => key !== "unknown" && colors[clients[key]]).map(key =>
            el(RN.View,{key,accessible:true,accessibilityRole:"image",accessibilityLabel:tr(labels[key] || key)+": "+tr(PLATFORM_STATUS[clients[key]] || clients[key])},
                el(PlatformPng,{platform:key,color:colors[clients[key]]})));
        return icons.length ? el(RN.View,{key:"bettercord-platforms",style:{flexDirection:"row",gap:2,alignItems:"center"}},icons) : null;
    }
    // DisplayName renders for every name on screen as (props) or (props, ref): those calls skip the arguments object and
    // apply (Hermes HBC98: 82.0 -> 62.5 us per 100 renders, 1.31x). wrapProfileTree still calls it with arguments.
    function platformNameFinish(tree, props) {
        const user = props && props.user;
        if (!enabled("platformIndicators") || !settings.piProfile || !React || !RN || !tree || !user) return tree;
        patchHit("platformIndicators");
        return el(RN.View,{style:{flexDirection:"row",flexWrap:"wrap",gap:6,alignItems:"center"}},tree,el(PlatformBadges,{userId:user.id}));
    }
    function platformName(orig, self, args) {
        if (React) useSettings("platformIndicators");
        return platformNameFinish(orig.apply(self,args), args[0]);
    }
    platformName.call1 = (orig, self, a) => { if (React) useSettings("platformIndicators"); return platformNameFinish(orig.call(self, a), a); };
    platformName.call2 = (orig, self, a, b) => { if (React) useSettings("platformIndicators"); return platformNameFinish(orig.call(self, a, b), a); };
    // DM header (HBC fn58674 PrivateChannelHeader) renders its name inside a separate
    // ChannelTitle component (fn58681, props title/accessibleTitle/userId), so the badge
    // goes inside ChannelTitle's own output: right after the name, before the arrow.
    // One cached wrapper per component and placement, so React keeps the same element type.
    const platformTypes = {piDmHeader:new WeakMap(), piUserList:new WeakMap()};
    function platformType(target, option) {
        let type = platformTypes[option].get(target);
        if (!type) platformTypes[option].set(target, type = function () { return platformPlacement(target,this,arguments,option); });
        return type;
    }
    function platformHeader(orig,self,args) {
        if (React) useSettings("platformIndicators");
        const tree = orig.apply(self,args);
        if (!enabled("platformIndicators") || !settings.piDmHeader || !React || !RN || !tree) return tree;
        let swapped = false;
        function visit(node,depth) {
            if (!node || depth > 18 || typeof node !== "object") return node;
            if (Array.isArray(node)) { const next = node.map(child => visit(child,depth+1)); return next.some((c,i)=>c!==node[i]) ? next : node; }
            if (!node.props) return node;
            const p = node.props;
            if (!swapped && typeof node.type === "function" && "accessibleTitle" in p && "title" in p && typeof p.userId === "string") {
                swapped = true;
                const type = platformType(node.type,"piDmHeader");
                return el(type,cloneRecord(p, {key:node.key}));
            }
            const child = visit(p.children,depth+1);
            return child === p.children ? node : React.cloneElement(node,{children:child});
        }
        const next = visit(tree,0);
        return swapped ? next : placePlatformTree(tree,args[0] || {},"piDmHeader");
    }
    // DM list rows (MessagesItemChannelContent, fn65485): the name shares its line with the
    // server tag, so icons go in the right-side channelIcons row beside the muted/favorite
    // icon (props muted/selected/blocked), above the timestamp.
    // Every DM row in the list renders through this as (props) or (props, ref): those calls skip the arguments object and
    // apply (Hermes HBC98: 51.8 -> 32.7 us per 100 rows with the placement off, 1.58x).
    function platformDmRow(orig,self,args) { if (React) useSettings("platformIndicators"); return platformDmRowDone(orig.apply(self,args),args[0]); }
    platformDmRow.call1 = (orig,self,props) => { if (React) useSettings("platformIndicators"); return platformDmRowDone(orig.call(self,props),props); };
    platformDmRow.call2 = (orig,self,props,ref) => { if (React) useSettings("platformIndicators"); return platformDmRowDone(orig.call(self,props,ref),props); };
    function platformDmRowDone(tree,props) {
        const channel = props && props.channel;
        if (!enabled("platformIndicators") || !settings.piUserList || !React || !RN || !tree || !channel) return tree;
        const userId = channel.type === 1 && Array.isArray(channel.recipients) && channel.recipients.length === 1 && channel.recipients[0];
        if (!userId) return tree;
        const isIcon = child => child && child.props && "muted" in child.props && "selected" in child.props && "blocked" in child.props;
        let added = false;
        const next = cloneTree(tree,(node,p) => {
            if (added || node.type === RN.Text) return p;
            const children = Array.isArray(p.children) ? p.children : [p.children];
            if (!children.some(isIcon)) return p;
            added = true;
            return cloneRecord(p, {children:children.concat(el(RN.View,{key:"bettercord-platform-dm",style:{marginRight:4}},el(PlatformBadges,{userId})))});
        },0,() => added);
        return added ? next : placePlatformTree(tree,props || {},"piUserList");
    }
    function platformPlacement(orig,self,args,option) {
        if (React) useSettings("platformIndicators");
        return placePlatformTree(orig.apply(self,args),args[0] || {},option);
    }
    // The member list's rows (10531, MemberRowItem 9069): same (props) / (props, ref) fast paths
    // (Hermes HBC98: 60.6 -> 37.1 us per 100 rows with the placement off, 1.63x).
    function platformPlacementHook(option) {
        const operation = (orig,self,args) => platformPlacement(orig,self,args,option);
        operation.call1 = (orig,self,props) => { if (React) useSettings("platformIndicators"); return placePlatformTree(orig.call(self,props),props || {},option); };
        operation.call2 = (orig,self,props,ref) => { if (React) useSettings("platformIndicators"); return placePlatformTree(orig.call(self,props,ref),props || {},option); };
        return operation;
    }
    // Pure tree transform: header/DM fallbacks MUST NOT subscribe a second time.
    // Their chosen placement changes while loading, changing channels or toggling
    // settings; putting hooks here changes the parent fiber's hook count.
    function placePlatformTree(tree,props,option) {
        if (!enabled("platformIndicators") || (option && !settings[option]) || !React || !RN || !tree) return tree;
        const channel = props.channel || channelStore && props.channelId && channelStore.getChannel(props.channelId);
        const userId = props.user && props.user.id || props.userId || channel && channel.type === 1 && channel.recipients && channel.recipients.length === 1 && channel.recipients[0];
        if (!userId) return tree;
        // Verified UserRow exposes label; private headers / DM content expose a
        // channel-title Text; voice MemberRowItem exposes its username Text. Preserve
        // every handler, subtitle, trailing action and frozen child.
        let added = false;
        return cloneTree(tree,(node,p) => {
            if (added) return p;
            if (p.label != null && typeof p.label !== "string" && typeof p.label !== "number") {
                added = true;
                return cloneRecord(p, {label:el(RN.View,{key:"bettercord-platform-label",style:{flexDirection:"row",alignItems:"center",gap:6,flexShrink:1}},p.label,el(PlatformBadges,{userId}))});
            }
            const children = Array.isArray(p.children) ? p.children : [p.children];
            const title = children.find(child => child && child.props && (child.type === RN.Text && typeof child.props.children === "string" || typeof child.props.variant === "string" && /(?:channel-title|heading|semibold)/.test(child.props.variant) || typeof child.props.userName === "string" && "userId" in child.props));
            // A React Native Text must not contain a View.
            if (!title || node.type === RN.Text) return p;
            added = true;
            return cloneRecord(p, {children:children.map(child => child !== title ? child : el(RN.View,{key:"bettercord-platform-title",style:{flexDirection:"row",alignItems:"center",gap:6,flexShrink:1}},child,el(PlatformBadges,{userId})))});
        },0,() => added);
    }
    const platformRenderers = new WeakMap();
    const platformWrappedFns = new WeakSet();
    function platformRow(row) {
        // Swap a list row's private UserRow for a cached wrapper adding badges after its label.
        if (!row || typeof row !== "object" || typeof row.type !== "function" || !React) return row;
        return el(platformType(row.type,"piUserList"),cloneRecord(row.props, {key:row.key}));
    }
    function wrapProfileTree(tree, target, operation, cache) {
        if (!tree || !target || !React) return tree;
        let patched = cache.get(target);
        if (!patched) {
            patched = function () { return operation(target,this,arguments); };
            cache.set(target,patched);
        }
        // cloneTree transforms props, not element types; replace the specific named
        // child without invoking it outside React's hook lifecycle.
        function visit(node,depth) {
            if (!node || depth>18 || typeof node!=="object" || !node.props) return node;
            if (node.type === target) return el(patched,cloneRecord(node.props, {key:node.key}));
            const children=node.props.children;
            if (Array.isArray(children)) {
                const next=children.map(child=>visit(child,depth+1));
                return next.some((child,i)=>child!==children[i]) ? React.cloneElement(node,{children:next}) : node;
            }
            const child=visit(children,depth+1);
            return child===children ? node : React.cloneElement(node,{children:child});
        }
        return visit(tree,0);
    }
    // ChannelInfo renders for every channel row as (props) or (props, ref): those calls skip the arguments object and apply
    // (Hermes HBC98: 89.8 -> 69.3 us per 100 renders, 1.30x).
    function hiddenInfoFinish(tree, props) {
        const channel = props && props.channel;
        if (!tree || !React || !RN || !hiddenMetadata(channel)) return tree;
        // Discord already draws its own locked-channel icon (TextLockIcon, the # with a small lock) for these rows,
        // so a second lock beside the name only doubled it. Screen readers still hear that the channel is locked.
        return el(RN.View,{style:{flexDirection:"row",alignItems:"center"},accessible:true,accessibilityLabel:hiddenName(channel)+", "+tr("locked")},tree);
    }
    function hiddenInfo(orig,self,args) {
        if (React) useSettings("hiddenChannels");
        return hiddenInfoFinish(orig.apply(self,args), args[0]);
    }
    hiddenInfo.call1 = (orig, self, a) => { if (React) useSettings("hiddenChannels"); return hiddenInfoFinish(orig.call(self, a), a); };
    hiddenInfo.call2 = (orig, self, a, b) => { if (React) useSettings("hiddenChannels"); return hiddenInfoFinish(orig.call(self, a, b), a); };
    function authorizationUrl(result) {
        // Do not depend on a browser-complete global URL / URLSearchParams in RN.
        // Rebuild ONLY our fixed HTTPS endpoint; untrusted query keys cannot add
        // credentials, change the host, request another client mod or leak a token.
        const location = typeof result === "string" ? result : result && result.location;
        if (typeof location !== "string" || location.length > 8192) throw new Error("Invalid authorization redirect");
        const match = /^https:\/\/manti\.vendicated\.dev\/api\/reviewdb\/auth\?([^#]*)$/.exec(location);
        if (!match) throw new Error("Invalid authorization redirect");
        const values = {};
        match[1].split("&").forEach(part => {
            const index = part.indexOf("="), key = decodeURIComponent(index < 0 ? part : part.slice(0,index));
            if (!["code","error","error_description"].includes(key)) return;
            if (owns(values,key)) throw new Error("Invalid authorization redirect");
            values[key] = decodeURIComponent((index < 0 ? "" : part.slice(index+1)).replace(/\+/g," "));
        });
        // Tapping Cancel on Discord's authorize screen is a choice, not a problem: no red toast for it.
        if (values.error === "access_denied") return null;
        if (values.error) throw new Error("Discord did not authorize ReviewDB");
        if (!values.code || values.code.length > 2048 || /[\s\u0000-\u001f]/.test(values.code)) throw new Error("Invalid authorization redirect");
        return REVIEW_API+"/auth?code="+encodeURIComponent(values.code)+"&returnType=json&clientMod=vendetta";
    }
    async function reviewJson(url,options,timeoutMessage) {
        const controller = typeof global.AbortController === "function" ? new global.AbortController() : null;
        let timer;
        const task = Promise.resolve().then(async () => {
            const response = await global.fetch(url,Object.assign({credentials:"omit",headers:{accept:"application/json","content-type":"application/json"}},options,controller ? {signal:controller.signal} : {}));
            let result;
            try {result = await response.json();} catch (_) {throw new Error("ReviewDB returned an unreadable response (HTTP "+response.status+")");}
            if (!response.ok || !result || result.success === false) throw new Error(result && result.message || "ReviewDB HTTP "+response.status);
            return result;
        });
        // Abort alone is insufficient on Android versions without AbortController,
        // or on fetch implementations that don't reject when the signal aborts.
        const timeout = new Promise((resolve,reject) => {
            if (global.setTimeout) timer = global.setTimeout(() => {reject(new Error(timeoutMessage || "ReviewDB took too long to respond. Try again."));if (controller) controller.abort();},15000);
        });
        try {return await Promise.race([task,timeout]);}
        finally {if (timer !== undefined && global.clearTimeout) global.clearTimeout(timer);}
    }
    async function reviewRequest(path, method, body) {
        if (!enabled("reviewDB") || typeof global.fetch !== "function") throw new Error("ReviewDB is disabled or networking is unavailable");
        patchHit("reviewDB");
        if (!/^\/(users(?:\/\d{17,20}\/reviews)?|reports)(?:\?|$)/.test(path)) throw new Error("Invalid ReviewDB request");
        // Credentials go in the Authorization header as ReviewDB's API expects, never in
        // JSON bodies (which proxies and error reporters are more likely to log).
        const token = method && method !== "GET" ? reviewAuth() : "";
        const headers = {accept:"application/json","content-type":"application/json",...(token ? {authorization:token} : {})};
        return reviewJson(REVIEW_API+path,{method:method || "GET",headers,...(body ? {body:JSON.stringify(body)} : {})});
    }
    function clearReviewAuth() {
        // Every Discord logout lands here: only rewrite preferences when a sign-in was saved.
        const saved=!!(reviewToken || reviewAccount);
        reviewAuthAttempt++;reviewToken="";reviewAccount=null;reviewAuthState="idle";reviewAuthError="";
        reviewCache.clear();if (saved) save();notify("reviewDB");
    }
    // One UserStore listener for every review view, and it only wakes them when the signed-in
    // account actually changes. Before, each open view re-rendered every review view on any user update.
    let reviewWatchers=0, reviewWatchStore=null, reviewWatchId;
    function reviewUserChanged() {
        const id=currentId();
        if (id===reviewWatchId) return;
        reviewWatchId=id;
        reviewAuth();
        notify("reviewDB");
    }
    function useReviews() {
        useSettings("reviewDB");
        React.useEffect(() => {
            const store=userStore;
            if (!store || typeof store.addChangeListener!=="function") return;
            if (!reviewWatchers++) { reviewWatchStore=store; reviewWatchId=currentId(); store.addChangeListener(reviewUserChanged); }
            return () => {
                if (--reviewWatchers || !reviewWatchStore) return;
                if (typeof reviewWatchStore.removeChangeListener==="function") reviewWatchStore.removeChangeListener(reviewUserChanged);
                reviewWatchStore=null;
            };
        },[userStore]);
    }
    function currentId() { const user=userStore && userStore.getCurrentUser(); return user && user.id; }
