// BirdyTV Settings Hub: 2-column YouTube TV (Cobalt Leanback) Settings UI.
// Left column: categories with YouTube TV rounded pill focus & thin vertical divider.
// Right column: category settings list with explicit viewport height for reliable scrolling.
// TrustedHTML-safe DOM, direct scrollTop tracking, and low-CPU optimizations.
(function () {
    if (!window.youtv) return;

    var t = window.youtv.t;
    var STORAGE_PREFIX = "yt.leanback.default::";

    var CATEGORIES = [
        { key: "sponsor", titleKey: "sponsor.sponsor.title", color: "#00D400" },
        { key: "selfpromo", titleKey: "sponsor.selfpromo.title", color: "#FFD600" },
        { key: "interaction", titleKey: "sponsor.interaction.title", color: "#CC00FF" },
        { key: "intro", titleKey: "sponsor.intro.title", color: "#00E5FF" },
        { key: "outro", titleKey: "sponsor.outro.title", color: "#304FFE" },
        { key: "preview", titleKey: "sponsor.preview.title", color: "#00B0FF" },
        { key: "music_offtopic", titleKey: "sponsor.music_offtopic.title", color: "#FF6D00" },
        { key: "filler", titleKey: "sponsor.filler.title", color: "#9C27B0" }
    ];

    var PLAYER_EXTRA_BUTTONS = [
        { key: "show_pip", titleKey: "player.show_pip.title", summaryKey: "player.show_pip.summary", defaultVal: false },
        { key: "show_boost", titleKey: "player.show_boost.title", summaryKey: "player.show_boost.summary", defaultVal: false },
        { key: "show_sleep", titleKey: "player.show_sleep.title", summaryKey: "player.show_sleep.summary", defaultVal: false },
        { key: "show_dim_menu", titleKey: "player.show_dim_menu.title", summaryKey: "player.show_dim_menu.summary", defaultVal: false },
        { key: "show_dim_btn", titleKey: "player.show_dim_btn.title", summaryKey: "player.show_dim_btn.summary", defaultVal: false },
        { key: "show_queue", titleKey: "player.show_queue.title", summaryKey: "player.show_queue.summary", defaultVal: false },
        { key: "show_chapters", titleKey: "player.show_chapters.title", summaryKey: "player.show_chapters.summary", defaultVal: true },
        { key: "show_top_nav", titleKey: "player.show_top_nav.title", summaryKey: "player.show_top_nav.summary", defaultVal: false }
    ];

    var PLAYER_OVERLAY_TOGGLES = [
        { key: "hide_endscreen", titleKey: "player.hide_endscreen.title", summaryKey: "player.hide_endscreen.summary", defaultVal: false },
        { key: "hide_watermark", titleKey: "player.hide_watermark.title", summaryKey: "player.hide_watermark.summary", defaultVal: false },
        { key: "related", titleKey: "player.related.title", summaryKey: "player.related.summary", defaultVal: false }
    ];

    var PLAYER_HIDE_BUTTONS = [
        { key: "channel", titleKey: "player.channel.title" },
        { key: "description", titleKey: "player.description.title" },
        { key: "subscribe", titleKey: "player.subscribe.title" },
        { key: "captions", titleKey: "player.captions.title" },
        { key: "join", titleKey: "player.join.title" },
        { key: "like", titleKey: "player.like.title" },
        { key: "comments", titleKey: "player.comments.title" },
        { key: "ask", titleKey: "player.ask.title" },
        { key: "save", titleKey: "player.save.title" },
        { key: "shop", titleKey: "player.shop.title" },
        { key: "thanks", titleKey: "player.thanks.title" },
        { key: "report", titleKey: "player.report.title" },
        { key: "stats", titleKey: "player.stats.title" }
    ];

    var TOPIC_TABS = [
        { key: "gaming", titleKey: "topics.gaming.title" },
        { key: "music", titleKey: "topics.music.title" },
        { key: "news", titleKey: "topics.news.title" },
        { key: "sports", titleKey: "topics.sports.title" },
        { key: "podcasts", titleKey: "topics.podcasts.title" },
        { key: "movies", titleKey: "topics.movies.title" }
    ];

    var QUALITY_OPTIONS = [
        { id: "auto", labelKey: "quality.auto" },
        { id: "hd2160", labelKey: "quality.hd2160" },
        { id: "hd1440", labelKey: "quality.hd1440" },
        { id: "hd1080", labelKey: "quality.hd1080" },
        { id: "hd720", labelKey: "quality.hd720" },
        { id: "large", labelKey: "quality.large" },
        { id: "medium", labelKey: "quality.medium" },
        { id: "small", labelKey: "quality.small" },
        { id: "tiny", labelKey: "quality.tiny" }
    ];

    function qualityOptionsList() {
        return QUALITY_OPTIONS.map(function (q) {
            return { id: q.id, text: t(q.labelKey) };
        });
    }

    var CAPTION_LANGS = [
        { id: "en", text: "English" },
        { id: "ar", text: "Arabic (العربية)" },
        { id: "es", text: "Spanish (Español)" },
        { id: "fr", text: "French (Français)" },
        { id: "de", text: "German (Deutsch)" },
        { id: "it", text: "Italian (Italiano)" },
        { id: "pt", text: "Portuguese (Português)" },
        { id: "ru", text: "Russian (Русский)" },
        { id: "ja", text: "Japanese (日本語)" },
        { id: "ko", text: "Korean (한국어)" },
        { id: "zh-Hans", text: "Chinese Simplified (简体中文)" },
        { id: "zh-Hant", text: "Chinese Traditional (繁體中文)" },
        { id: "hi", text: "Hindi (हिन्दी)" },
        { id: "tr", text: "Turkish (Türkçe)" },
        { id: "nl", text: "Dutch (Nederlands)" },
        { id: "pl", text: "Polish (Polski)" },
        { id: "sv", text: "Swedish (Svenska)" },
        { id: "id", text: "Indonesian (Bahasa Indonesia)" },
        { id: "vi", text: "Vietnamese (Tiếng Việt)" },
        { id: "th", text: "Thai (ไทย)" },
        { id: "uk", text: "Ukrainian (Українська)" },
        { id: "he", text: "Hebrew (עברית)" },
        { id: "fa", text: "Persian (فارسی)" },
        { id: "ur", text: "Urdu (اردو)" },
        { id: "bn", text: "Bengali (বাংলা)" }
    ];

    function captionOptionsList() {
        return [
            { id: "auto", text: t("captions.lang.auto") },
            { id: "video", text: t("captions.lang.video") }
        ].concat(CAPTION_LANGS);
    }

    var SPEED_OPTIONS = [
        { id: "0.25", text: "0.25x" },
        { id: "0.5", text: "0.5x" },
        { id: "0.75", text: "0.75x" },
        { id: "1", text: "1x (Normal)" },
        { id: "1.25", text: "1.25x" },
        { id: "1.5", text: "1.5x" },
        { id: "1.75", text: "1.75x" },
        { id: "2", text: "2x" },
        { id: "2.25", text: "2.25x" },
        { id: "2.5", text: "2.5x" },
        { id: "3", text: "3x" },
        { id: "3.5", text: "3.5x" },
        { id: "4", text: "4x" }
    ];

    function codecOptionsList() {
        return [
            { id: "auto", text: t("video.codec.auto"), hint: t("video.codec.auto.hint") },
            { id: "vp9", text: t("video.codec.vp9"), hint: t("video.codec.vp9.hint") },
            { id: "avc", text: t("video.codec.avc"), hint: t("video.codec.avc.hint") }
        ];
    }

    function seekStepOptionsList() {
        return [
            { id: "default", text: t("video.seek_step.default") },
            { id: "5", text: t("video.seek_step.seconds", { seconds: "5" }) },
            { id: "10", text: t("video.seek_step.seconds", { seconds: "10" }) },
            { id: "15", text: t("video.seek_step.seconds", { seconds: "15" }) },
            { id: "30", text: t("video.seek_step.seconds", { seconds: "30" }) }
        ];
    }

    function languageOptionsList() {
        return [
            { id: "auto", text: t("about.language.auto") },
            { id: "en", text: "English" },
            { id: "ar", text: "العربية (Arabic)" },
            { id: "es", text: "Español (Spanish)" },
            { id: "fr", text: "Français (French)" },
            { id: "ru", text: "Русский (Russian)" }
        ];
    }

    function clockFormatOptionsList() {
        return [
            { id: "12h", text: t("appearance.clock_format.12h") },
            { id: "24h", text: t("appearance.clock_format.24h") }
        ];
    }

    function cardSizeOptionsList() {
        return [
            { id: "70", text: t("appearance.scale.xs") },
            { id: "85", text: t("appearance.scale.sm") },
            { id: "100", text: t("appearance.scale.default") },
            { id: "112", text: t("appearance.scale.lg") },
            { id: "125", text: t("appearance.scale.xl") }
        ];
    }

    function titleSizeOptionsList() {
        return [
            { id: "70", text: t("appearance.scale.xs") },
            { id: "85", text: t("appearance.scale.sm") },
            { id: "100", text: t("appearance.scale.default") },
            { id: "125", text: t("appearance.scale.lg") },
            { id: "150", text: t("appearance.scale.xl") }
        ];
    }

    function sponsorPromptTimeoutOptionsList() {
        return [
            { id: "always", text: t("sponsor.prompt_timeout.always") },
            { id: "5", text: t("video.seek_step.seconds", { seconds: "5" }) },
            { id: "7", text: t("video.seek_step.seconds", { seconds: "7" }) },
            { id: "10", text: t("video.seek_step.seconds", { seconds: "10" }) },
            { id: "15", text: t("video.seek_step.seconds", { seconds: "15" }) }
        ];
    }

    function startupTabOptionsList() {
        return [
            { id: "default", text: t("startup.tab.default") },
            { id: "subscriptions", text: t("browse.tab.subs") },
            { id: "library", text: t("browse.tab.library") },
            { id: "search", text: t("startup.tab.search") },
            { id: "gaming", text: t("topics.gaming.title") },
            { id: "music", text: t("topics.music.title") },
            { id: "news", text: t("topics.news.title") },
            { id: "sports", text: t("topics.sports.title") },
            { id: "podcasts", text: t("topics.podcasts.title") },
            { id: "movies", text: t("topics.movies.title") }
        ];
    }

    function themePresetOptionsList() {
        return [
            { id: "default", text: t("appearance.theme.default") },
            { id: "amoled", text: t("appearance.theme.amoled") },
            { id: "midnight", text: t("appearance.theme.midnight") },
            { id: "purple", text: t("appearance.theme.purple") },
            { id: "forest", text: t("appearance.theme.forest") },
            { id: "custom", text: t("appearance.theme.custom") }
        ];
    }

    var COLOR_SWATCHES = [
        { h: 0, s: 78, l: 44 },    // Red
        { h: 18, s: 82, l: 46 },   // Coral
        { h: 36, s: 82, l: 46 },   // Amber
        { h: 52, s: 78, l: 46 },   // Gold
        { h: 98, s: 65, l: 40 },   // Lime
        { h: 148, s: 70, l: 38 },  // Emerald
        { h: 174, s: 72, l: 40 },  // Teal
        { h: 196, s: 80, l: 44 },  // Cyan
        { h: 216, s: 82, l: 45 },  // Sky Blue
        { h: 240, s: 75, l: 48 },  // Indigo
        { h: 274, s: 74, l: 46 },  // Purple
        { h: 322, s: 78, l: 46 }   // Magenta
    ];

    function hslToHex(h, s, l) {
        var sat = s / 100;
        var lig = l / 100;
        var c = (1 - Math.abs(2 * lig - 1)) * sat;
        var x = c * (1 - Math.abs(((h / 60) % 2) - 1));
        var m = lig - c / 2;
        var r = 0, g = 0, b = 0;
        if (h < 60) { r = c; g = x; }
        else if (h < 120) { r = x; g = c; }
        else if (h < 180) { g = c; b = x; }
        else if (h < 240) { g = x; b = c; }
        else if (h < 300) { r = x; b = c; }
        else { r = c; b = x; }
        function hex(v) {
            var n = Math.round((v + m) * 255);
            var str = Math.max(0, Math.min(255, n)).toString(16).toUpperCase();
            return str.length < 2 ? "0" + str : str;
        }
        return "#" + hex(r) + hex(g) + hex(b);
    }

    function parseSavedHsl() {
        var raw = getString("YOUTV_APPEARANCE_THEME_HSL", "220,75,45");
        var parts = String(raw || "220,75,45").split(",");
        var h = parseInt(parts[0], 10);
        var s = parseInt(parts[1], 10);
        var l = parseInt(parts[2], 10);
        if (!isFinite(h)) h = 220;
        if (!isFinite(s)) s = 75;
        if (!isFinite(l)) l = 45;
        return [((h % 360) + 360) % 360, Math.max(0, Math.min(100, s)), Math.max(15, Math.min(85, l))];
    }

    // ---- Storage helpers ----------------------------------------------------------------------
    function getBool(key, def) {
        try {
            var raw = localStorage.getItem(STORAGE_PREFIX + key);
            if (raw !== null) {
                var parsed = JSON.parse(raw);
                if (parsed && typeof parsed.data === "boolean") return parsed.data;
            }
        } catch (e) {}
        return def !== undefined ? def : true;
    }

    function setBool(key, val) {
        try {
            localStorage.setItem(STORAGE_PREFIX + key, JSON.stringify({ data: !!val }));
        } catch (e) {}
    }

    function getString(key, def) {
        try {
            var raw = localStorage.getItem(STORAGE_PREFIX + key);
            if (raw !== null) {
                var parsed = JSON.parse(raw);
                if (typeof parsed === "string") return parsed;
                if (parsed && typeof parsed.data === "string") return parsed.data;
            }
        } catch (e) {}
        return def !== undefined ? def : "";
    }

    function setString(key, val) {
        try {
            localStorage.setItem(STORAGE_PREFIX + key, JSON.stringify(String(val)));
        } catch (e) {}
    }

    function getSponsorMode(key) {
        var upper = key.toUpperCase();
        try {
            var raw = localStorage.getItem(STORAGE_PREFIX + "YOUTV_SPONSORBLOCK_" + upper + "_MODE");
            if (raw) {
                var m = JSON.parse(raw);
                if (m === "skip" || m === "prompt" || m === "off") return m;
            }
        } catch (e) {}
        var isManual = getBool("YOUTV_SPONSORBLOCK_" + upper + "_PROMPT", false);
        var isAuto = getBool("YOUTV_SPONSORBLOCK_" + upper, key === "sponsor" || key === "selfpromo" || key === "interaction");
        if (isManual) return "prompt";
        if (isAuto) return "skip";
        return "off";
    }

    function setSponsorMode(key, mode) {
        var upper = key.toUpperCase();
        try {
            localStorage.setItem(STORAGE_PREFIX + "YOUTV_SPONSORBLOCK_" + upper + "_MODE", JSON.stringify(mode));
            if (mode === "skip") {
                setBool("YOUTV_SPONSORBLOCK_" + upper, true);
                setBool("YOUTV_SPONSORBLOCK_" + upper + "_PROMPT", false);
            } else if (mode === "prompt") {
                setBool("YOUTV_SPONSORBLOCK_" + upper, true);
                setBool("YOUTV_SPONSORBLOCK_" + upper + "_PROMPT", true);
            } else {
                setBool("YOUTV_SPONSORBLOCK_" + upper, false);
                setBool("YOUTV_SPONSORBLOCK_" + upper + "_PROMPT", false);
            }
        } catch (e) {}
    }

    // ---- SVG Icons (created via createElementNS for TrustedHTML compatibility) ----------------
    var SVG_NS = "http://www.w3.org/2000/svg";
    var ICONS = {
        sponsorblock: [
            ["path", { d: "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" }],
            ["path", { d: "m9 12 2 2 4-4" }]
        ],
        seekbar: [
            ["circle", { cx: "13.5", cy: "6.5", r: "0.7", fill: "currentColor" }],
            ["circle", { cx: "17.5", cy: "10.5", r: "0.7", fill: "currentColor" }],
            ["circle", { cx: "8.5", cy: "7.5", r: "0.7", fill: "currentColor" }],
            ["circle", { cx: "6.5", cy: "12.5", r: "0.7", fill: "currentColor" }],
            ["path", { d: "M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10c.926 0 1.648-.746 1.648-1.688 0-.437-.18-.835-.437-1.125-.29-.289-.438-.652-.438-1.125a1.64 1.64 0 0 1 1.668-1.668h1.996c3.051 0 5.555-2.503 5.555-5.554C21.965 6.012 17.461 2 12 2z" }]
        ],
        ads: [
            ["circle", { cx: "12", cy: "12", r: "10" }],
            ["path", { d: "m4.9 4.9 14.2 14.2" }]
        ],
        aislist: [
            ["rect", { x: "3", y: "8", width: "18", height: "12", rx: "2" }],
            ["path", { d: "M12 8V4H8" }],
            ["circle", { cx: "9", cy: "14", r: "1", fill: "currentColor" }],
            ["circle", { cx: "15", cy: "14", r: "1", fill: "currentColor" }]
        ],
        community: [
            ["path", { d: "M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" }],
            ["circle", { cx: "9", cy: "7", r: "4" }],
            ["path", { d: "M23 21v-2a4 4 0 0 0-3-3.87" }],
            ["path", { d: "M16 3.13a4 4 0 0 1 0 7.75" }]
        ],
        player: [
            ["rect", { x: "2", y: "4", width: "20", height: "16", rx: "3" }],
            ["polygon", { points: "10 9 16 12 10 15 10 9", fill: "currentColor", stroke: "none" }]
        ],
        video: [
            ["rect", { x: "2", y: "3", width: "20", height: "14", rx: "2" }],
            ["line", { x1: "8", y1: "21", x2: "16", y2: "21" }],
            ["line", { x1: "12", y1: "17", x2: "12", y2: "21" }]
        ],
        shorts: [
            ["polygon", { points: "13 2 3 14 12 14 11 22 21 10 12 10 13 2" }]
        ],
        ui_tweaks: [
            ["line", { x1: "4", y1: "21", x2: "4", y2: "14" }],
            ["line", { x1: "4", y1: "10", x2: "4", y2: "3" }],
            ["line", { x1: "12", y1: "21", x2: "12", y2: "12" }],
            ["line", { x1: "12", y1: "8", x2: "12", y2: "3" }],
            ["line", { x1: "20", y1: "21", x2: "20", y2: "16" }],
            ["line", { x1: "20", y1: "12", x2: "20", y2: "3" }],
            ["line", { x1: "1", y1: "14", x2: "7", y2: "14" }],
            ["line", { x1: "9", y1: "8", x2: "15", y2: "8" }],
            ["line", { x1: "17", y1: "16", x2: "23", y2: "16" }]
        ],
        appearance: [
            ["circle", { cx: "13.5", cy: "6.5", r: "0.7", fill: "currentColor" }],
            ["circle", { cx: "17.5", cy: "10.5", r: "0.7", fill: "currentColor" }],
            ["circle", { cx: "8.5", cy: "7.5", r: "0.7", fill: "currentColor" }],
            ["circle", { cx: "6.5", cy: "12.5", r: "0.7", fill: "currentColor" }],
            ["path", { d: "M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10c.926 0 1.648-.746 1.648-1.688 0-.437-.18-.835-.437-1.125-.29-.289-.438-.652-.438-1.125a1.64 1.64 0 0 1 1.668-1.668h1.996c3.051 0 5.555-2.503 5.555-5.554C21.965 6.012 17.461 2 12 2z" }]
        ],
        ryd: [
            ["path", { d: "M17 14V2" }],
            ["path", { d: "M9 18.12 10 14H4.17a2 2 0 0 1-1.92-2.56l2.33-8A2 2 0 0 1 6.5 2H20a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2h-2.76a2 2 0 0 0-1.79 1.11L12 22h0a3.13 3.13 0 0 1-3-3.88Z" }]
        ],
        dearrow: [
            ["path", { d: "M5 12h14" }],
            ["path", { d: "m13 6 6 6-6 6" }],
            ["circle", { cx: "5", cy: "12", r: "1.5", fill: "currentColor" }]
        ],
        about: [
            ["circle", { cx: "12", cy: "12", r: "10" }],
            ["line", { x1: "12", y1: "16", x2: "12", y2: "12" }],
            ["line", { x1: "12", y1: "8", x2: "12.01", y2: "8" }]
        ]
    };

    function createSvgIcon(shapes) {
        var svg = document.createElementNS(SVG_NS, "svg");
        svg.setAttribute("viewBox", "0 0 24 24");
        svg.setAttribute("fill", "none");
        svg.setAttribute("stroke", "currentColor");
        svg.setAttribute("stroke-width", "2");
        svg.setAttribute("stroke-linecap", "round");
        svg.setAttribute("stroke-linejoin", "round");
        for (var i = 0; i < shapes.length; i++) {
            var node = document.createElementNS(SVG_NS, shapes[i][0]);
            var attrs = shapes[i][1];
            for (var k in attrs) {
                if (Object.prototype.hasOwnProperty.call(attrs, k)) {
                    node.setAttribute(k, attrs[k]);
                }
            }
            svg.appendChild(node);
        }
        return svg;
    }

    // ---- Styles (YouTube TV Settings UI) ------------------------------------------------------
    var sheet = new CSSStyleSheet();
    try {
        sheet.replaceSync(
            ".birdy-yt-screen {" +
            " position: fixed; left: 0; top: 0; width: 100vw; height: 100vh; z-index: 2147483647;" +
            " background: #0f0f0f; color: #f5f5f5; display: none; flex-direction: column;" +
            " font-family: Roboto, 'YouTube Sans', Arial, sans-serif; box-sizing: border-box; }" +
            ".birdy-yt-screen.show { display: flex; }" +
            ".birdy-yt-topbar {" +
            " display: flex; align-items: center; justify-content: space-between; height: 96px; box-sizing: border-box;" +
            " padding: 2rem 3.5rem 1rem; border-bottom: 1px solid rgba(255, 255, 255, 0.08); flex-shrink: 0; }" +
            ".birdy-yt-page-title { font-size: 2.2rem; font-weight: 700; margin: 0; color: #ffffff; letter-spacing: -0.01em; }" +
            ".birdy-yt-hint { font-size: 0.96rem; color: rgba(255, 255, 255, 0.5); font-weight: 500; }" +
            ".birdy-yt-main {" +
            " display: flex; height: calc(100vh - 96px); box-sizing: border-box;" +
            " padding: 1.25rem 3.5rem 2rem; gap: 2.5rem; overflow: hidden; }" +
            ".birdy-yt-sidebar {" +
            " position: relative; width: 20rem; min-width: 20rem; flex: 0 0 20rem; height: 100%; box-sizing: border-box; flex-shrink: 0;" +
            " overflow: hidden; border-right: 1px solid rgba(255, 255, 255, 0.08);" +
            " padding: 0.25rem 1.35rem 2rem 0; }" +
            ".birdy-yt-sec {" +
            " font-size: 0.78rem; font-weight: 700; letter-spacing: 0.1em; text-transform: uppercase;" +
            " color: rgba(255, 255, 255, 0.45); padding: 0.35rem 1rem 0.55rem; flex-shrink: 0; }" +
            ".birdy-yt-cat {" +
            " display: flex; align-items: center; gap: 1rem; min-height: 58px; padding: 0.85rem 1.25rem; border-radius: 16px;" +
            " font-size: 1.16rem; font-weight: 500; color: #b8b8b8; background: rgba(255, 255, 255, 0.05); margin-bottom: 6px; border: none; cursor: pointer; flex-shrink: 0; box-sizing: border-box; transition: background 0.12s, color 0.12s; }" +
            ".birdy-yt-cat-label { flex: 1; min-width: 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }" +
            ".birdy-yt-cat-icon { width: 1.45rem; height: 1.45rem; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }" +
            ".birdy-yt-cat-icon svg { width: 1.35rem; height: 1.35rem; }" +
            ".birdy-yt-cat.active { background: rgba(255, 255, 255, 0.12); color: #ffffff; font-weight: 600; }" +
            ".birdy-yt-cat.birdy-focus { background: #ffffff !important; color: #0f0f0f !important; font-weight: 700 !important; box-shadow: 0 4px 18px rgba(0, 0, 0, 0.45); transform: none !important; }" +
            ".birdy-yt-cat.birdy-focus svg { stroke: #0f0f0f !important; fill: none !important; }" +
            ".birdy-yt-cat.birdy-focus svg [fill='currentColor'] { fill: #0f0f0f !important; }" +
            ".birdy-yt-cat.birdy-focus svg polygon { fill: #0f0f0f !important; }" +
            ".birdy-yt-content {" +
            " position: relative; flex: 1; height: 100%; box-sizing: border-box;" +
            " overflow: hidden; padding: 0.25rem 0.5rem 2rem 0; }" +
            ".birdy-yt-list-inner {" +
            " position: relative; display: flex; flex-direction: column; gap: 0.55rem;" +
            " transition: transform 140ms ease-out; }" +
            ".birdy-yt-cat-header {" +
            " font-size: 1.6rem; font-weight: 700; color: #ffffff; margin: 0 0 0.75rem; padding: 0 0.25rem; flex-shrink: 0; }" +
            ".birdy-yt-subsec {" +
            " font-size: 0.8rem; font-weight: 700; letter-spacing: 0.1em; text-transform: uppercase;" +
            " color: rgba(255, 255, 255, 0.45); padding: 0.75rem 0.5rem 0.2rem; flex-shrink: 0; }" +
            ".birdy-yt-restart-banner {" +
            " margin: 0 0 0.6rem; padding: 0.85rem 1.25rem; border-radius: 16px;" +
            " background: rgba(62, 166, 255, 0.12); border: 1px solid rgba(62, 166, 255, 0.4);" +
            " color: #7cc4ff; font-size: 1rem; font-weight: 600; flex-shrink: 0; }" +
            ".birdy-yt-row {" +
            " display: flex; align-items: center; justify-content: space-between; gap: 1.5rem;" +
            " min-height: 84px; padding: 1.1rem 1.6rem; border-radius: 20px; background: rgba(255, 255, 255, 0.08); border: none;" +
            " margin-bottom: 8px; color: #f5f5f5; flex-shrink: 0; cursor: pointer; transition: background 0.12s, color 0.12s, box-shadow 0.12s; box-sizing: border-box; }" +
            ".birdy-yt-row.birdy-focus { background: #ffffff !important; color: #0f0f0f !important; box-shadow: 0 4px 20px rgba(0, 0, 0, 0.45) !important; transform: none !important; }" +
            ".birdy-yt-row[data-type='3way'].birdy-focus { background: #ffffff !important; color: #0f0f0f !important; box-shadow: 0 4px 20px rgba(0, 0, 0, 0.45) !important; }" +
            ".birdy-yt-row-left { display: flex; flex-direction: column; gap: 0.22rem; flex: 1; min-width: 0; }" +
            ".birdy-yt-row-title-wrap { display: flex; align-items: center; gap: 0.7rem; }" +
            ".birdy-yt-dot { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; }" +
            ".birdy-yt-row-title { font-size: 1.14rem; font-weight: 500; color: inherit; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-row-title { font-weight: 700; color: #0f0f0f !important; }" +
            ".birdy-yt-row-summary { font-size: 0.92rem; color: rgba(255, 255, 255, 0.55); line-height: 1.35; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-row-summary { color: #383838 !important; }" +
            ".birdy-yt-row[data-type='3way'].birdy-focus .birdy-yt-row-summary { color: #383838 !important; }" +
            ".birdy-yt-switch-wrap { display: flex; align-items: center; gap: 0.85rem; flex-shrink: 0; }" +
            ".birdy-yt-switch-state { font-size: 0.94rem; font-weight: 500; color: rgba(255, 255, 255, 0.55); min-width: 64px; text-align: right; }" +
            ".birdy-yt-switch-state.on { color: #ffffff; font-weight: 600; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-switch-state { color: #0f0f0f !important; font-weight: 700; }" +
            ".birdy-yt-switch {" +
            " position: relative; width: 48px; height: 28px; border-radius: 9999px; flex-shrink: 0;" +
            " background: rgba(255, 255, 255, 0.16); border: 2px solid rgba(255, 255, 255, 0.35); padding: 0; cursor: pointer; outline: none; transition: background 0.12s, border-color 0.12s; }" +
            ".birdy-yt-switch.on { background: #ffffff !important; border-color: #ffffff !important; }" +
            ".birdy-yt-switch::after {" +
            " content: ''; position: absolute; top: 2px; left: 2px; width: 20px; height: 20px;" +
            " border-radius: 50%; background: #ffffff; transition: transform 0.14s ease-out, background 0.14s; }" +
            ".birdy-yt-switch.on::after { transform: translateX(20px); background: #0f0f0f !important; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-switch { background: rgba(0, 0, 0, 0.12) !important; border-color: rgba(0, 0, 0, 0.35) !important; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-switch::after { background: #0f0f0f !important; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-switch.on { background: #ffffff !important; border: 2px solid #0f0f0f !important; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-switch.on::after { background: #0f0f0f !important; }" +
            ".birdy-yt-pills { display: flex; align-items: center; gap: 0.55rem; flex-shrink: 0; }" +
            ".birdy-yt-pill {" +
            " padding: 0.55rem 1.25rem; border-radius: 9999px; font-size: 0.94rem; font-weight: 600;" +
            " background: rgba(255, 255, 255, 0.08); color: #d0d0d0; border: 1px solid rgba(255, 255, 255, 0.18); cursor: pointer; outline: none; transition: background 0.12s, color 0.12s, border-color 0.12s; }" +
            ".birdy-yt-pill.selected { background: #ffffff !important; color: #0f0f0f !important; font-weight: 700 !important; border-color: #ffffff !important; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.35) !important; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-pill { background: rgba(0, 0, 0, 0.08) !important; color: #222222 !important; border-color: rgba(0, 0, 0, 0.22) !important; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-pill.selected { background: #0f0f0f !important; color: #ffffff !important; border-color: #0f0f0f !important; font-weight: 700 !important; }" +
            ".birdy-yt-pill.birdy-focus { background: #0f0f0f !important; color: #ffffff !important; font-weight: 700 !important; border-color: #0f0f0f !important; box-shadow: 0 0 0 2px #ffffff, 0 4px 14px rgba(0, 0, 0, 0.4) !important; transform: none !important; }" +
            ".birdy-yt-btn {" +
            " padding: 0.95rem 1.85rem; border-radius: 18px; font-size: 1.06rem; font-weight: 600;" +
            " background: rgba(255, 255, 255, 0.1); color: #f5f5f5; border: none; cursor: pointer;" +
            " outline: none; align-self: flex-start; margin: 0.75rem 0 0 0.25rem; flex-shrink: 0; }" +
            ".birdy-yt-btn.birdy-focus { background: #ffffff !important; color: #0f0f0f !important; font-weight: 700 !important; box-shadow: 0 4px 18px rgba(0, 0, 0, 0.35); }" +
            ".birdy-yt-select {" +
            " display: inline-flex; align-items: center; gap: 0.65rem; padding: 0.6rem 1.25rem;" +
            " border-radius: 14px; font-size: 0.98rem; font-weight: 600;" +
            " background: rgba(255, 255, 255, 0.12); color: #f5f5f5; border: none;" +
            " flex-shrink: 0; cursor: pointer; }" +
            ".birdy-yt-row.birdy-focus .birdy-yt-select {" +
            " background: #0f0f0f !important; color: #ffffff !important; border: none !important; }" +
            ".birdy-yt-dropdown-backdrop {" +
            " position: fixed; inset: 0; z-index: 2147483647; background: rgba(0, 0, 0, 0.55);" +
            " display: flex; align-items: center; justify-content: center; }" +
            ".birdy-yt-dropdown-menu {" +
            " width: 580px; max-width: 90vw; max-height: 80vh; background: #0f0f0f;" +
            " border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 24px;" +
            " box-shadow: 0 24px 70px rgba(0, 0, 0, 0.98); padding: 32px;" +
            " display: flex; flex-direction: column; gap: 1rem; box-sizing: border-box; }" +
            ".birdy-yt-dropdown-title {" +
            " font-size: 1.6rem; font-weight: 700; color: #ffffff; padding: 0.25rem 0.5rem 0.8rem;" +
            " border-bottom: 1px solid rgba(255, 255, 255, 0.08); margin: 0; flex-shrink: 0; }" +
            ".birdy-yt-dropdown-viewport {" +
            " position: relative; overflow: hidden; max-height: 60vh; flex: 1; }" +
            ".birdy-yt-dropdown-opt {" +
            " display: flex; align-items: center; justify-content: space-between; width: 100%;" +
            " min-height: 68px; padding: 0 24px; border-radius: 18px; font-size: 1.15rem; font-weight: 500;" +
            " background: rgba(255, 255, 255, 0.08); color: #f1f1f1; border: none;" +
            " cursor: pointer; text-align: left; box-sizing: border-box; margin-bottom: 8px; transition: background 0.12s, color 0.12s; }" +
            ".birdy-yt-dropdown-opt.selected { color: #ffffff; font-weight: 600; }" +
            ".birdy-yt-dropdown-opt.birdy-focus {" +
            " background: #ffffff !important; color: #0f0f0f !important; font-weight: 700 !important;" +
            " box-shadow: 0 4px 16px rgba(0, 0, 0, 0.4); transform: none !important; }" +
            ".birdy-yt-dropdown-opt.birdy-focus svg { fill: #0f0f0f !important; }" +
            ".birdy-yt-dropdown-opt-text { display: flex; flex-direction: column; gap: 0.25rem; padding: 0.7rem 0; }" +
            ".birdy-yt-dropdown-opt-hint { font-size: 0.88rem; font-weight: 400; color: #aaaaaa; line-height: 1.3; }" +
            ".birdy-yt-dropdown-opt.birdy-focus .birdy-yt-dropdown-opt-hint { color: #333333 !important; }" +
            ".birdy-row-disabled { opacity: 0.34 !important; pointer-events: none !important; filter: grayscale(0.75); }" +
            ".birdy-cp-menu { width: 760px; max-width: 90vw; background: rgba(24,24,28,0.96); border: 1px solid rgba(255,255,255,0.14); border-radius: 22px; padding: 28px 32px; box-sizing: border-box; display: flex; flex-direction: column; gap: 18px; }" +
            ".birdy-cp-header { display: flex; align-items: center; justify-content: space-between; }" +
            ".birdy-cp-title { margin: 0; font-size: 1.55rem; font-weight: 700; color: #ffffff; }" +
            ".birdy-cp-hex { font-family: monospace; font-size: 1.15rem; font-weight: 700; padding: 6px 14px; border-radius: 10px; background: rgba(255,255,255,0.12); color: #ffffff; }" +
            ".birdy-cp-preview { height: 74px; border-radius: 14px; border: 1px solid rgba(255,255,255,0.18); display: flex; align-items: flex-end; justify-content: space-between; padding: 12px 18px; box-sizing: border-box; }" +
            ".birdy-cp-preview-hint { font-size: 0.92rem; font-weight: 500; opacity: 0.85; }" +
            ".birdy-cp-swatches { display: flex; gap: 10px; justify-content: space-between; padding: 8px 10px; border-radius: 14px; border: 2px solid transparent; }" +
            ".birdy-cp-swatches.birdy-cp-row-focus { border-color: rgba(255,255,255,0.55); background: rgba(255,255,255,0.06); }" +
            ".birdy-cp-swatch { width: 42px; height: 42px; border-radius: 50%; border: 3px solid rgba(255,255,255,0.22); box-sizing: border-box; cursor: pointer; transition: transform 0.12s ease, border-color 0.12s ease; }" +
            ".birdy-cp-swatch.birdy-focus { transform: scale(1.24); border-color: #ffffff !important; box-shadow: 0 0 0 3px rgba(0,0,0,0.45); }" +
            ".birdy-cp-slider-row { display: flex; flex-direction: column; gap: 8px; padding: 10px 14px; border-radius: 14px; border: 2px solid transparent; }" +
            ".birdy-cp-slider-row.birdy-focus { border-color: #ffffff; background: rgba(255,255,255,0.10); }" +
            ".birdy-cp-slider-top { display: flex; justify-content: space-between; font-size: 1.05rem; font-weight: 600; }" +
            ".birdy-cp-label { color: #f1f1f1; }" +
            ".birdy-cp-track { position: relative; height: 22px; border-radius: 999px; border: 1px solid rgba(255,255,255,0.25); }" +
            ".birdy-cp-thumb { position: absolute; top: 50%; width: 26px; height: 26px; border-radius: 50%; background: #ffffff; border: 3px solid #14161A; transform: translate(-50%, -50%); box-shadow: 0 2px 6px rgba(0,0,0,0.6); }" +
            ".birdy-cp-actions { display: flex; justify-content: flex-end; gap: 14px; margin-top: 4px; }" +
            ".birdy-cp-apply { padding: 12px 32px; border-radius: 999px; border: none; font-size: 1.15rem; font-weight: 700; background: rgba(255,255,255,0.16); color: #ffffff; cursor: pointer; }" +
            ".birdy-cp-apply.birdy-focus { background: #ffffff !important; color: #111111 !important; transform: scale(1.04); }"
        );
        document.adoptedStyleSheets = document.adoptedStyleSheets.concat([sheet]);
    } catch (e) {}

    // ---- Modal DOM & Focus Controller ---------------------------------------------------------
    var screenEl = null;
    var sidebarEl = null;
    var sidebarInnerEl = null;
    var contentEl = null;
    var contentInnerEl = null;
    var sidebarTabs = [];
    var currentRows = [];
    var focusedNodes = [];
    var restartBannerInserted = false;

    var activeTabKey = "ads";
    var focusArea = "sidebar"; // "sidebar" or "content"
    var focusSidebarIndex = 0;
    var focusContentIndex = 0;
    var focusPillIndex = 0;
    var pendingRestart = false;

    var TABS = [
        { key: "ads", labelKey: "hub.tab.ads", icon: ICONS.ads },
        { key: "sponsorblock", labelKey: "hub.tab.sponsorblock", icon: ICONS.sponsorblock },
        { key: "aislist", labelKey: "hub.tab.aislist", icon: ICONS.aislist },
        { key: "video", labelKey: "hub.tab.video", icon: ICONS.video },
        { key: "shorts", labelKey: "hub.tab.shorts", icon: ICONS.shorts },
        { key: "player", labelKey: "hub.tab.player", icon: ICONS.player },
        { key: "appearance", labelKey: "hub.tab.appearance_ui", icon: ICONS.appearance },
        { key: "dearrow", labelKey: "hub.tab.dearrow", icon: ICONS.dearrow },
        { key: "misc", labelKey: "hub.tab.misc", icon: ICONS.ui_tweaks },
        { key: "about", labelKey: "hub.tab.about", icon: ICONS.about }
    ];

    function createScreen() {
        if (screenEl) return;
        screenEl = document.createElement("div");
        screenEl.className = "birdy-yt-screen";

        var topbar = document.createElement("div");
        topbar.className = "birdy-yt-topbar";

        var pageTitle = document.createElement("h1");
        pageTitle.className = "birdy-yt-page-title";
        pageTitle.textContent = t("hub.title");

        var hint = document.createElement("span");
        hint.className = "birdy-yt-hint";
        hint.textContent = t("hub.nav.hint");

        topbar.appendChild(pageTitle);
        topbar.appendChild(hint);

        var main = document.createElement("div");
        main.className = "birdy-yt-main";

        sidebarEl = document.createElement("div");
        sidebarEl.className = "birdy-yt-sidebar";
        sidebarInnerEl = document.createElement("div");
        sidebarInnerEl.className = "birdy-yt-list-inner";
        sidebarEl.appendChild(sidebarInnerEl);
        buildSidebarOnce();

        contentEl = document.createElement("div");
        contentEl.className = "birdy-yt-content";
        contentInnerEl = document.createElement("div");
        contentInnerEl.className = "birdy-yt-list-inner";
        contentEl.appendChild(contentInnerEl);

        main.appendChild(sidebarEl);
        main.appendChild(contentEl);
        screenEl.appendChild(topbar);
        screenEl.appendChild(main);
        document.body.appendChild(screenEl);
    }

    function buildSidebarOnce() {
        sidebarInnerEl.textContent = "";
        sidebarTabs = [];

        var sec = document.createElement("div");
        sec.className = "birdy-yt-sec";
        sec.textContent = t("section.title", { brand: window.__youtvBranding || "BirdyTV" });
        sidebarInnerEl.appendChild(sec);

        for (var i = 0; i < TABS.length; i++) {
            (function (tab, idx) {
                var el = document.createElement("div");
                el.className = "birdy-yt-cat" + (tab.key === activeTabKey ? " active" : "");
                el.setAttribute("data-key", tab.key);

                var iconWrap = document.createElement("span");
                iconWrap.className = "birdy-yt-cat-icon";
                iconWrap.appendChild(createSvgIcon(tab.icon));

                var label = document.createElement("span");
                label.className = "birdy-yt-cat-label";
                label.textContent = t(tab.labelKey);

                el.appendChild(iconWrap);
                el.appendChild(label);
                el.onclick = function () {
                    selectTab(idx);
                    focusArea = "sidebar";
                    updateFocusUI();
                };
                sidebarInnerEl.appendChild(el);
                sidebarTabs.push(el);
            })(TABS[i], i);
        }
    }

    function updateSidebarActive() {
        for (var i = 0; i < sidebarTabs.length; i++) {
            sidebarTabs[i].classList.toggle("active", TABS[i].key === activeTabKey);
        }
    }

    function selectTab(idx) {
        if (idx < 0 || idx >= TABS.length) return;
        focusSidebarIndex = idx;
        var nextKey = TABS[idx].key;
        if (activeTabKey !== nextKey) {
            activeTabKey = nextKey;
            updateSidebarActive();
            renderContent();
        }
    }

    function addRestartBannerIfNeeded() {
        if (!pendingRestart || restartBannerInserted || !contentInnerEl) return;
        restartBannerInserted = true;
        var banner = document.createElement("div");
        banner.className = "birdy-yt-restart-banner";
        banner.textContent = t("restart.message");

        var head = contentInnerEl.querySelector(".birdy-yt-cat-header");
        if (head && head.nextSibling) {
            contentInnerEl.insertBefore(banner, head.nextSibling);
        } else {
            contentInnerEl.appendChild(banner);
        }

        if (activeTabKey !== "about") {
            var restartBtn = createRestartButton();
            contentInnerEl.appendChild(restartBtn);
            currentRows.push(restartBtn);
        }
    }

    function createRestartButton() {
        var restartBtn = document.createElement("button");
        restartBtn.className = "birdy-yt-btn";
        restartBtn.textContent = t("hub.restart_app");
        restartBtn.onclick = function () {
            location.reload();
        };
        return restartBtn;
    }

    function renderContent() {
        if (!contentInnerEl) return;
        contentInnerEl.textContent = "";
        contentInnerEl._scrollY = 0;
        contentInnerEl.style.transform = "translateY(0px)";
        currentRows = [];
        restartBannerInserted = false;

        var frag = document.createDocumentFragment();
        var currentTab = TABS[focusSidebarIndex];
        if (currentTab) {
            var head = document.createElement("h2");
            head.className = "birdy-yt-cat-header";
            head.textContent = t(currentTab.labelKey);
            frag.appendChild(head);
        }

        if (pendingRestart) {
            restartBannerInserted = true;
            var banner = document.createElement("div");
            banner.className = "birdy-yt-restart-banner";
            banner.textContent = t("restart.message");
            frag.appendChild(banner);
        }

        if (activeTabKey === "sponsorblock") {
            var sbEnabled = getBool("YOUTV_SPONSORBLOCK", true);
            var sbColorsOn = getBool("YOUTV_SPONSORBLOCK_COLORS", true);
            var sbChildRows = [];
            var seekbarChildRows = [];
            var seekbarMasterRow = null;
            appendRow(frag, createToggleRow(
                t("feature.sponsorblock.name"),
                t("feature.sponsorblock.summary"),
                "YOUTV_SPONSORBLOCK",
                true,
                false,
                null,
                function (val) {
                    for (var s = 0; s < sbChildRows.length; s++) setRowDisabled(sbChildRows[s], !val);
                    setRowDisabled(seekbarMasterRow, !val);
                    var allowColors = val && getBool("YOUTV_SPONSORBLOCK_COLORS", true);
                    for (var c = 0; c < seekbarChildRows.length; c++) setRowDisabled(seekbarChildRows[c], !allowColors);
                }
            ));
            for (var i = 0; i < CATEGORIES.length; i++) {
                var sbRow = createThreeWayRow(CATEGORIES[i]);
                setRowDisabled(sbRow, !sbEnabled);
                sbChildRows.push(sbRow);
                appendRow(frag, sbRow);
            }
            var sbTimeoutRow = createDropdownRow(
                t("sponsor.prompt_timeout.title"),
                t("sponsor.prompt_timeout.summary"),
                sponsorPromptTimeoutOptionsList(),
                getString("YOUTV_SPONSORBLOCK_PROMPT_TIMEOUT", "always"),
                function (val) {
                    setString("YOUTV_SPONSORBLOCK_PROMPT_TIMEOUT", val);
                }
            );
            setRowDisabled(sbTimeoutRow, !sbEnabled);
            sbChildRows.push(sbTimeoutRow);
            appendRow(frag, sbTimeoutRow);
            var sbSubHead = document.createElement("div");
            sbSubHead.className = "birdy-yt-subsec";
            sbSubHead.textContent = t("hub.tab.seekbar");
            frag.appendChild(sbSubHead);

            seekbarMasterRow = createToggleRow(
                t("feature.sponsorblock_colors.name"),
                t("feature.sponsorblock_colors.summary"),
                "YOUTV_SPONSORBLOCK_COLORS",
                true,
                false,
                null,
                function (val) {
                    var allow = getBool("YOUTV_SPONSORBLOCK", true) && val;
                    for (var c = 0; c < seekbarChildRows.length; c++) setRowDisabled(seekbarChildRows[c], !allow);
                }
            );
            setRowDisabled(seekbarMasterRow, !sbEnabled);
            appendRow(frag, seekbarMasterRow);
            for (var j = 0; j < CATEGORIES.length; j++) {
                var cat = CATEGORIES[j];
                var key = "YOUTV_SPONSORBLOCK_COLORS_" + cat.key.toUpperCase() + "_SEEKBAR";
                var def = cat.key === "sponsor" || cat.key === "selfpromo" || cat.key === "interaction";
                var colorRow = createToggleRow(
                    t(cat.titleKey),
                    t("sponsor." + cat.key + ".seekbar.summary"),
                    key,
                    def,
                    false,
                    cat.color
                );
                setRowDisabled(colorRow, !(sbEnabled && sbColorsOn));
                seekbarChildRows.push(colorRow);
                appendRow(frag, colorRow);
            }
        } else if (activeTabKey === "ads") {
            appendRow(frag, createToggleRow(
                t("feature.ads.name"),
                t("feature.ads.summary"),
                "YOUTV_ADS",
                true
            ));
            appendRow(frag, createToggleRow(
                t("feature.premium-promos.name"),
                t("feature.premium-promos.summary"),
                "YOUTV_PREMIUM_PROMOS",
                true
            ));
        } else if (activeTabKey === "aislist") {
            var aisMode = getString("YOUTV_AISLIST_MODE", "off");
            var aisWarnRow = null;
            appendRow(frag, createPillRow(
                t("aislist.title"),
                null,
                [
                    { id: "off", text: t("aislist.mode.off") },
                    { id: "warn", text: t("aislist.mode.warn") },
                    { id: "hide", text: t("aislist.mode.hide") }
                ],
                aisMode,
                function (val) {
                    setString("YOUTV_AISLIST_MODE", val);
                    if (aisWarnRow) setRowDisabled(aisWarnRow, val === "off");
                    if (typeof window.birdySyncAisList === "function") window.birdySyncAisList();
                },
                t("aislist.summary")
            ));
            aisWarnRow = createToggleRow(
                t("aislist.warnlist.title"),
                t("aislist.warnlist.summary"),
                "YOUTV_AISLIST_WARNLIST",
                false,
                false,
                null,
                function () {
                    if (typeof window.birdySyncAisList === "function") window.birdySyncAisList();
                }
            );
            setRowDisabled(aisWarnRow, aisMode === "off");
            appendRow(frag, aisWarnRow);
        } else if (activeTabKey === "player") {
            var playerEnabled = getBool("YOUTV_PLAYER", true);
            var playerChildRows = [];
            function appendSubsec(label) {
                var sec = document.createElement("div");
                sec.className = "birdy-yt-subsec";
                sec.textContent = label;
                frag.appendChild(sec);
            }
            function appendPlayerGroup(list) {
                for (var idx = 0; idx < list.length; idx++) {
                    var btn = list[idx];
                    var pRow = createToggleRow(
                        t(btn.titleKey),
                        btn.summaryKey ? t(btn.summaryKey) : "",
                        "YOUTV_PLAYER_" + btn.key.toUpperCase(),
                        btn.defaultVal !== undefined ? btn.defaultVal : false,
                        !!btn.needsRestart
                    );
                    setRowDisabled(pRow, !playerEnabled);
                    playerChildRows.push(pRow);
                    appendRow(frag, pRow);
                }
            }
            appendRow(frag, createToggleRow(
                t("feature.player.name"),
                t("feature.player.summary"),
                "YOUTV_PLAYER",
                true,
                false,
                null,
                function (val) {
                    for (var p = 0; p < playerChildRows.length; p++) setRowDisabled(playerChildRows[p], !val);
                }
            ));
            appendSubsec(t("hub.sec.extra_buttons"));
            appendPlayerGroup(PLAYER_EXTRA_BUTTONS);
            appendSubsec(t("hub.sec.overlays"));
            appendPlayerGroup(PLAYER_OVERLAY_TOGGLES);
            appendSubsec(t("hub.sec.hide_buttons"));
            appendPlayerGroup(PLAYER_HIDE_BUTTONS);
        } else if (activeTabKey === "video") {
            var vSec1 = document.createElement("div");
            vSec1.className = "birdy-yt-subsec";
            vSec1.textContent = t("hub.sec.playback");
            frag.appendChild(vSec1);
            appendRow(frag, createDropdownRow(
                t("video.quality.title"),
                t("video.quality.summary"),
                qualityOptionsList(),
                getString("YOUTV_QUALITY_VIDEO", "auto"),
                function (id) {
                    setString("YOUTV_QUALITY_VIDEO", id);
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createDropdownRow(
                t("video.codec.title"),
                t("video.codec.summary"),
                codecOptionsList(),
                getString("YOUTV_VIDEO_CODEC", "auto"),
                function (id) {
                    setString("YOUTV_VIDEO_CODEC", id);
                }
            ));
            appendRow(frag, createToggleRow(
                t("video.disable_hdr.title"),
                t("video.disable_hdr.summary"),
                "YOUTV_VIDEO_DISABLE_HDR",
                false
            ));
            appendRow(frag, createDropdownRow(
                t("video.speed.title"),
                t("video.speed.summary"),
                SPEED_OPTIONS,
                getString("YOUTV_VIDEO_SPEED", "1"),
                function (id) {
                    setString("YOUTV_VIDEO_SPEED", id);
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createToggleRow(
                t("video.custom_speed.title"),
                t("video.custom_speed.summary"),
                "YOUTV_VIDEO_CUSTOM_SPEED",
                true
            ));
            appendRow(frag, createDropdownRow(
                t("video.seek_step.title"),
                t("video.seek_step.summary"),
                seekStepOptionsList(),
                getString("YOUTV_VIDEO_SEEK_STEP", "default"),
                function (id) {
                    setString("YOUTV_VIDEO_SEEK_STEP", id);
                }
            ));
            var vSec2 = document.createElement("div");
            vSec2.className = "birdy-yt-subsec";
            vSec2.textContent = t("hub.sec.audio_captions");
            frag.appendChild(vSec2);
            appendRow(frag, createToggleRow(
                t("video.original_audio.title"),
                t("video.original_audio.summary"),
                "YOUTV_VIDEO_ORIGINAL_AUDIO",
                false,
                false,
                null,
                function () {
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createToggleRow(
                t("video.original_title.title"),
                t("video.original_title.summary"),
                "YOUTV_VIDEO_ORIGINAL_TITLE",
                false
            ));
            appendRow(frag, createToggleRow(
                t("captions.enabled_default.title"),
                t("captions.enabled_default.summary"),
                "YOUTV_VIDEO_CAPTIONS_ENABLED",
                false,
                false,
                null,
                function () {
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createDropdownRow(
                t("captions.default.title"),
                t("captions.default.summary"),
                captionOptionsList(),
                getString("YOUTV_VIDEO_CAPTION_LANG", "auto"),
                function (id) {
                    setString("YOUTV_VIDEO_CAPTION_LANG", id);
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createToggleRow(
                t("captions.more_translate.title"),
                t("captions.more_translate.summary"),
                "YOUTV_VIDEO_MORE_AUTO_TRANSLATE",
                false
            ));
            appendRow(frag, createToggleRow(
                t("captions.group_chunks.title"),
                t("captions.group_chunks.summary"),
                "YOUTV_CAPTIONS_GROUP_CHUNKS",
                false
            ));
            var vSec3 = document.createElement("div");
            vSec3.className = "birdy-yt-subsec";
            vSec3.textContent = t("hub.tab.ryd");
            frag.appendChild(vSec3);
            appendRow(frag, createToggleRow(
                t("feature.ryd.name"),
                t("feature.ryd.summary"),
                "YOUTV_RYD",
                true
            ));
        } else if (activeTabKey === "shorts") {
            appendRow(frag, createToggleRow(
                t("feature.shorts.name"),
                t("feature.shorts.summary"),
                "YOUTV_SHORTS",
                false,
                true
            ));
            appendRow(frag, createToggleRow(
                t("shorts.everywhere.title"),
                t("shorts.everywhere.summary"),
                "YOUTV_SHORTS_EVERYWHERE",
                false,
                false
            ));
            var sSec1 = document.createElement("div");
            sSec1.className = "birdy-yt-subsec";
            sSec1.textContent = t("hub.sec.playback");
            frag.appendChild(sSec1);
            appendRow(frag, createToggleRow(
                t("shorts.autoscroll.title"),
                t("shorts.autoscroll.summary"),
                "YOUTV_SHORTS_AUTOSCROLL",
                false,
                false,
                null,
                function () {
                    if (typeof window.birdySyncShortsAutoScroll === "function") window.birdySyncShortsAutoScroll();
                }
            ));
            appendRow(frag, createDropdownRow(
                t("shorts.quality.title"),
                t("shorts.quality.summary"),
                qualityOptionsList(),
                getString("YOUTV_QUALITY_SHORTS", "auto"),
                function (id) {
                    setString("YOUTV_QUALITY_SHORTS", id);
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createDropdownRow(
                t("video.speed.title"),
                t("video.speed.summary"),
                SPEED_OPTIONS,
                getString("YOUTV_SHORTS_SPEED", "1"),
                function (id) {
                    setString("YOUTV_SHORTS_SPEED", id);
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createToggleRow(
                t("video.custom_speed.title"),
                t("video.custom_speed.summary"),
                "YOUTV_SHORTS_CUSTOM_SPEED",
                true
            ));
            var sSec2 = document.createElement("div");
            sSec2.className = "birdy-yt-subsec";
            sSec2.textContent = t("hub.sec.audio_captions");
            frag.appendChild(sSec2);
            appendRow(frag, createToggleRow(
                t("video.original_audio.title"),
                t("video.original_audio.summary"),
                "YOUTV_SHORTS_ORIGINAL_AUDIO",
                false,
                false,
                null,
                function () {
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createToggleRow(
                t("shorts.original_title.title"),
                t("shorts.original_title.summary"),
                "YOUTV_SHORTS_ORIGINAL_TITLE",
                false
            ));
            appendRow(frag, createToggleRow(
                t("captions.enabled_default.title"),
                t("captions.enabled_default.summary"),
                "YOUTV_SHORTS_CAPTIONS_ENABLED",
                false,
                false,
                null,
                function () {
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createDropdownRow(
                t("captions.default.title"),
                t("captions.default.summary"),
                captionOptionsList(),
                getString("YOUTV_SHORTS_CAPTION_LANG", "auto"),
                function (id) {
                    setString("YOUTV_SHORTS_CAPTION_LANG", id);
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createToggleRow(
                t("captions.more_translate.title"),
                t("captions.more_translate.summary"),
                "YOUTV_SHORTS_MORE_AUTO_TRANSLATE",
                false
            ));
        } else if (activeTabKey === "appearance") {
            var aSecTheme = document.createElement("div");
            aSecTheme.className = "birdy-yt-subsec";
            aSecTheme.textContent = t("appearance.sec.theme");
            frag.appendChild(aSecTheme);

            appendRow(frag, createDropdownRow(
                t("appearance.theme.title"),
                t("appearance.theme.summary"),
                themePresetOptionsList(),
                getString("YOUTV_APPEARANCE_THEME", "default"),
                function (nextTheme) {
                    setString("YOUTV_APPEARANCE_THEME", nextTheme);
                    if (typeof window.birdySyncTheme === "function") window.birdySyncTheme();
                    if (nextTheme === "custom") {
                        openColorPickerModal();
                    }
                }
            ));

            var curHsl = parseSavedHsl();
            var curHex = hslToHex(curHsl[0], curHsl[1], curHsl[2]);
            appendRow(frag, createActionRow(
                t("appearance.color_picker.title"),
                t("appearance.color_picker.summary"),
                curHex,
                function () {
                    openColorPickerModal();
                }
            ));

            var aSecClock = document.createElement("div");
            aSecClock.className = "birdy-yt-subsec";
            aSecClock.textContent = t("appearance.sec.clock");
            frag.appendChild(aSecClock);

            var clockEnabled = getBool("YOUTV_APPEARANCE_CLOCK", false);
            var clockEndEnabled = getBool("YOUTV_APPEARANCE_CLOCK_END", false);
            var clockAlwaysRow = null;
            var clockEndAlwaysRow = null;
            var clockFmtRow = null;
            appendRow(frag, createToggleRow(
                t("appearance.clock.title"),
                t("appearance.clock.summary"),
                "YOUTV_APPEARANCE_CLOCK",
                false,
                false,
                null,
                function (val) {
                    setRowDisabled(clockAlwaysRow, !val);
                    setRowDisabled(clockFmtRow, !(val || getBool("YOUTV_APPEARANCE_CLOCK_END", false)));
                    if (typeof window.birdySyncClock === "function") window.birdySyncClock();
                }
            ));
            clockAlwaysRow = createToggleRow(
                t("appearance.clock_always.title"),
                t("appearance.clock_always.summary"),
                "YOUTV_APPEARANCE_CLOCK_ALWAYS",
                false,
                false,
                null,
                function () {
                    if (typeof window.birdySyncClock === "function") window.birdySyncClock();
                }
            );
            setRowDisabled(clockAlwaysRow, !clockEnabled);
            appendRow(frag, clockAlwaysRow);
            appendRow(frag, createToggleRow(
                t("appearance.clock_end.title"),
                t("appearance.clock_end.summary"),
                "YOUTV_APPEARANCE_CLOCK_END",
                false,
                false,
                null,
                function (val) {
                    setRowDisabled(clockEndAlwaysRow, !val);
                    setRowDisabled(clockFmtRow, !(val || getBool("YOUTV_APPEARANCE_CLOCK", false)));
                    if (typeof window.birdySyncClock === "function") window.birdySyncClock();
                }
            ));
            clockEndAlwaysRow = createToggleRow(
                t("appearance.clock_end_always.title"),
                t("appearance.clock_end_always.summary"),
                "YOUTV_APPEARANCE_CLOCK_END_ALWAYS",
                false,
                false,
                null,
                function () {
                    if (typeof window.birdySyncClock === "function") window.birdySyncClock();
                }
            );
            setRowDisabled(clockEndAlwaysRow, !clockEndEnabled);
            appendRow(frag, clockEndAlwaysRow);
            clockFmtRow = createDropdownRow(
                t("appearance.clock_format.title"),
                t("appearance.clock_format.summary"),
                clockFormatOptionsList(),
                getString("YOUTV_APPEARANCE_CLOCK_FORMAT", "12h"),
                function (newFmt) {
                    setString("YOUTV_APPEARANCE_CLOCK_FORMAT", newFmt);
                    if (typeof window.birdySyncClock === "function") window.birdySyncClock();
                }
            );
            setRowDisabled(clockFmtRow, !(clockEnabled || clockEndEnabled));
            appendRow(frag, clockFmtRow);

            var aSecCards = document.createElement("div");
            aSecCards.className = "birdy-yt-subsec";
            aSecCards.textContent = t("appearance.sec.cards");
            frag.appendChild(aSecCards);

            appendRow(frag, createDropdownRow(
                t("appearance.card_size.title"),
                t("appearance.card_size.summary"),
                cardSizeOptionsList(),
                getString("YOUTV_APPEARANCE_CARD_SIZE", "100"),
                function (val) {
                    setString("YOUTV_APPEARANCE_CARD_SIZE", val);
                    if (typeof window.birdySyncCardScale === "function") window.birdySyncCardScale();
                }
            ));
            appendRow(frag, createDropdownRow(
                t("appearance.title_size.title"),
                t("appearance.title_size.summary"),
                titleSizeOptionsList(),
                getString("YOUTV_APPEARANCE_TITLE_SIZE", "100"),
                function (val) {
                    setString("YOUTV_APPEARANCE_TITLE_SIZE", val);
                    if (typeof window.birdySyncCardScale === "function") window.birdySyncCardScale();
                }
            ));

            var aSecFeed = document.createElement("div");
            aSecFeed.className = "birdy-yt-subsec";
            aSecFeed.textContent = t("hub.sec.feed_home");
            frag.appendChild(aSecFeed);

            var curSidebarOrder = getString("YOUTV_SIDEBAR_ORDER", "");
            appendRow(frag, createActionRow(
                t("appearance.sidebar_order.title"),
                t("appearance.sidebar_order.summary"),
                curSidebarOrder ? t("appearance.sidebar_order.custom") : t("appearance.sidebar_order.default"),
                function () {
                    openSidebarOrderModal();
                }
            ));

            var topicsEnabled = getBool("YOUTV_TOPICS", false);
            var topicChildRows = [];
            appendRow(frag, createToggleRow(
                t("feature.topics.name"),
                t("feature.topics.summary"),
                "YOUTV_TOPICS",
                false,
                true,
                null,
                function (val) {
                    for (var u = 0; u < topicChildRows.length; u++) setRowDisabled(topicChildRows[u], !val);
                }
            ));
            for (var m = 0; m < TOPIC_TABS.length; m++) {
                (function (topic) {
                    var key = "YOUTV_TOPICS_HIDE_" + topic.key.toUpperCase();
                    var current = getBool(key, true) ? "remove" : "keep";
                    var tRow = createPillRow(
                        t(topic.titleKey),
                        null,
                        [
                            { id: "keep", text: t("hub.action.keep") },
                            { id: "remove", text: t("hub.action.remove") }
                        ],
                        current,
                        function (id) {
                            setBool(key, id === "remove");
                            pendingRestart = true;
                            addRestartBannerIfNeeded();
                        }
                    );
                    setRowDisabled(tRow, !topicsEnabled);
                    topicChildRows.push(tRow);
                    appendRow(frag, tRow);
                })(TOPIC_TABS[m]);
            }
        } else if (activeTabKey === "dearrow") {
            var dearrowEnabled = getBool("YOUTV_DEARROW", false);
            var dearrowChildRows = [];
            appendRow(frag, createToggleRow(
                t("feature.dearrow.name"),
                t("feature.dearrow.summary"),
                "YOUTV_DEARROW",
                false,
                false,
                null,
                function (val) {
                    for (var d = 0; d < dearrowChildRows.length; d++) setRowDisabled(dearrowChildRows[d], !val);
                }
            ));
            var daDefs = [
                [t("dearrow.titles.title"), t("dearrow.titles.summary"), "YOUTV_DEARROW_TITLES", true],
                [t("dearrow.show_title_icon.title"), t("dearrow.show_title_icon.summary"), "YOUTV_DEARROW_SHOW_TITLE_ICON", true],
                [t("dearrow.cleanup_titles.title"), t("dearrow.cleanup_titles.summary"), "YOUTV_DEARROW_CLEANUP_TITLES", false],
                [t("dearrow.thumbnails.title"), t("dearrow.thumbnails.summary"), "YOUTV_DEARROW_THUMBNAILS", true],
                [t("dearrow.show_thumb_icon.title"), t("dearrow.show_thumb_icon.summary"), "YOUTV_DEARROW_SHOW_THUMB_ICON", true]
            ];
            for (var da = 0; da < daDefs.length; da++) {
                var daRow = createToggleRow(daDefs[da][0], daDefs[da][1], daDefs[da][2], daDefs[da][3]);
                setRowDisabled(daRow, !dearrowEnabled);
                dearrowChildRows.push(daRow);
                appendRow(frag, daRow);
            }
        } else if (activeTabKey === "misc") {
            appendRow(frag, createDropdownRow(
                t("startup.tab.title"),
                t("startup.tab.summary"),
                startupTabOptionsList(),
                getString("YOUTV_STARTUP_TAB", "default"),
                function (tabId) {
                    setString("YOUTV_STARTUP_TAB", tabId);
                    pendingRestart = true;
                    addRestartBannerIfNeeded();
                }
            ));
            appendRow(frag, createToggleRow(
                t("subs.search.setting_title"),
                t("subs.search.setting_summary"),
                "YOUTV_PLAYER_SUB_SEARCH",
                true
            ));
            appendRow(frag, createToggleRow(
                t("ui.disable_hover_autoplay.title"),
                t("ui.disable_hover_autoplay.summary"),
                "YOUTV_DISABLE_HOVER_AUTOPLAY",
                false,
                false,
                null,
                function () {
                    if (typeof window.birdyApplyQuality === "function") window.birdyApplyQuality();
                }
            ));
            appendRow(frag, createToggleRow(
                t("player.background_play.title"),
                t("player.background_play.summary"),
                "YOUTV_VIDEO_BACKGROUND_PLAY",
                false,
                true,
                null,
                function (val) {
                    if (window.youtv) youtv.report("@bgplay " + (val ? "1" : "0"));
                }
            ));
            appendRow(frag, createToggleRow(
                t("player.queue_longpress.title"),
                t("player.queue_longpress.summary"),
                "YOUTV_PLAYER_QUEUE_LONGPRESS",
                false
            ));
            appendRow(frag, createActionRow(
                t("about.fix_links.title"),
                t("about.fix_links.summary"),
                t("about.fix_links.action"),
                function () {
                    openDropdown(
                        t("about.fix_links.title"),
                        [
                            { id: "stock", text: t("about.fix_links.step1") },
                            { id: "birdy", text: t("about.fix_links.step2") }
                        ],
                        "",
                        function (choice) {
                            if (window.youtv && typeof window.youtv.report === "function") {
                                window.youtv.report(choice === "stock" ? "@fixlinks_stock" : "@fixlinks_birdy");
                            }
                        }
                    );
                }
            ));
        } else if (activeTabKey === "about") {
            appendRow(frag, createDropdownRow(
                t("about.language.title"),
                t("about.language.summary"),
                languageOptionsList(),
                getString("YOUTV_LANGUAGE", "auto"),
                function (newLang) {
                    setString("YOUTV_LANGUAGE", newLang);
                    if (window.farotvI18n && typeof window.farotvI18n.setLanguage === "function") {
                        window.farotvI18n.setLanguage(newLang);
                    }
                    pendingRestart = true;
                    addRestartBannerIfNeeded();
                    renderContent();
                    updateFocusUI();
                }
            ));

            var repoRow = document.createElement("div");
            repoRow.className = "birdy-yt-row";
            var ver = window.__farotvVersion ? "v" + window.__farotvVersion : "";
            var ytVer = window.__youtubeVersion ? "YouTube TV " + window.__youtubeVersion : "Android TV Cobalt";
            var repoLeft = document.createElement("div");
            repoLeft.className = "birdy-yt-row-left";
            var repoTitle = document.createElement("span");
            repoTitle.className = "birdy-yt-row-title";
            repoTitle.textContent = (window.__youtvBranding || "BirdyTV") + (ver ? " " + ver : "");
            var repoSummary = document.createElement("span");
            repoSummary.className = "birdy-yt-row-summary";
            repoSummary.textContent = "BIRDY141/Birdy-Patches • " + ytVer;
            repoLeft.appendChild(repoTitle);
            repoLeft.appendChild(repoSummary);
            repoRow.appendChild(repoLeft);
            frag.appendChild(repoRow);
        }

        if (pendingRestart || activeTabKey === "about") {
            appendRow(frag, createRestartButton());
        }

        contentInnerEl.appendChild(frag);
    }

    function setRowDisabled(row, disabled) {
        if (!row) return;
        row._disabled = !!disabled;
        if (row.classList) {
            row.classList.toggle("birdy-row-disabled", row._disabled);
        }
    }

    function findFirstEnabledIndex() {
        for (var i = 0; i < currentRows.length; i++) {
            if (currentRows[i] && !currentRows[i]._disabled) return i;
        }
        return -1;
    }

    function findNextEnabledIndex(startIdx, delta) {
        var idx = startIdx + delta;
        while (idx >= 0 && idx < currentRows.length) {
            if (currentRows[idx] && !currentRows[idx]._disabled) return idx;
            idx += delta;
        }
        return -1;
    }

    function appendRow(frag, row) {
        frag.appendChild(row);
        currentRows.push(row);
    }

    function createPillRow(titleText, dotColor, options, currentId, onSelect, summaryText) {
        var row = document.createElement("div");
        row.className = "birdy-yt-row";
        row.setAttribute("data-type", "3way");

        var left = document.createElement("div");
        left.className = "birdy-yt-row-left";
        var titleWrap = document.createElement("div");
        titleWrap.className = "birdy-yt-row-title-wrap";
        if (dotColor) {
            var dot = document.createElement("span");
            dot.className = "birdy-yt-dot";
            dot.style.backgroundColor = dotColor;
            titleWrap.appendChild(dot);
        }
        var rowTitle = document.createElement("span");
        rowTitle.className = "birdy-yt-row-title";
        rowTitle.textContent = titleText;
        titleWrap.appendChild(rowTitle);
        left.appendChild(titleWrap);
        if (summaryText) {
            var rowSummary = document.createElement("div");
            rowSummary.className = "birdy-yt-row-summary";
            rowSummary.textContent = summaryText;
            left.appendChild(rowSummary);
        }

        var pillGroup = document.createElement("div");
        pillGroup.className = "birdy-yt-pills";

        var pills = [];
        for (var i = 0; i < options.length; i++) {
            (function (opt, idx) {
                var pill = document.createElement("button");
                pill.className = "birdy-yt-pill" + (currentId === opt.id ? " selected" : "");
                pill.textContent = opt.text;
                pill.onclick = function () {
                    onSelect(opt.id);
                    for (var p = 0; p < pills.length; p++) {
                        pills[p].classList.toggle("selected", p === idx);
                    }
                    focusPillIndex = idx;
                    updateFocusUI();
                };
                pillGroup.appendChild(pill);
                pills.push(pill);
            })(options[i], i);
        }

        row._pills = pills;
        row.appendChild(left);
        row.appendChild(pillGroup);
        return row;
    }

    function createThreeWayRow(cat) {
        return createPillRow(
            t(cat.titleKey),
            cat.color,
            [
                { id: "skip", text: t("hub.action.skip") },
                { id: "prompt", text: t("hub.action.prompt") },
                { id: "off", text: t("hub.action.off") }
            ],
            getSponsorMode(cat.key),
            function (id) {
                setSponsorMode(cat.key, id);
            }
        );
    }

    function createToggleRow(titleText, summaryText, storageKey, defaultVal, needsRestart, dotColor, onChange) {
        var isEnabled = getBool(storageKey, defaultVal);
        var row = document.createElement("div");
        row.className = "birdy-yt-row";
        row.setAttribute("data-type", "toggle");

        var left = document.createElement("div");
        left.className = "birdy-yt-row-left";

        var titleWrap = document.createElement("div");
        titleWrap.className = "birdy-yt-row-title-wrap";
        if (dotColor) {
            var dot = document.createElement("span");
            dot.className = "birdy-yt-dot";
            dot.style.backgroundColor = dotColor;
            titleWrap.appendChild(dot);
        }
        var rowTitle = document.createElement("span");
        rowTitle.className = "birdy-yt-row-title";
        rowTitle.textContent = titleText;
        titleWrap.appendChild(rowTitle);
        left.appendChild(titleWrap);

        if (summaryText) {
            var rowSummary = document.createElement("span");
            rowSummary.className = "birdy-yt-row-summary";
            rowSummary.textContent = summaryText;
            left.appendChild(rowSummary);
        }

        var wrap = document.createElement("div");
        wrap.className = "birdy-yt-switch-wrap";

        var stateLabel = document.createElement("span");
        stateLabel.className = "birdy-yt-switch-state" + (isEnabled ? " on" : "");
        stateLabel.textContent = isEnabled ? t("hub.enabled") : t("hub.disabled");

        var switchBtn = document.createElement("button");
        switchBtn.className = "birdy-yt-switch" + (isEnabled ? " on" : "");
        switchBtn.setAttribute("aria-label", stateLabel.textContent);

        function applyToggle() {
            isEnabled = !isEnabled;
            setBool(storageKey, isEnabled);
            switchBtn.classList.toggle("on", isEnabled);
            stateLabel.classList.toggle("on", isEnabled);
            var txt = isEnabled ? t("hub.enabled") : t("hub.disabled");
            stateLabel.textContent = txt;
            switchBtn.setAttribute("aria-label", txt);
            if (needsRestart) {
                pendingRestart = true;
                addRestartBannerIfNeeded();
            }
            if (typeof onChange === "function") onChange(isEnabled);
        }

        row.onclick = function () {
            applyToggle();
        };
        row._toggle = applyToggle;

        wrap.appendChild(stateLabel);
        wrap.appendChild(switchBtn);
        row.appendChild(left);
        row.appendChild(wrap);
        return row;
    }

    function createCheckSvg(visible) {
        var svg = document.createElementNS(SVG_NS, "svg");
        svg.setAttribute("viewBox", "0 0 24 24");
        svg.style.width = "26px";
        svg.style.height = "26px";
        svg.style.fill = "currentColor";
        svg.style.flexShrink = "0";
        svg.style.visibility = visible ? "visible" : "hidden";
        var path = document.createElementNS(SVG_NS, "path");
        path.setAttribute("d", "M9 16.2L4.8 12l-1.4 1.4L9 19 21 7l-1.4-1.4L9 16.2z");
        svg.appendChild(path);
        return svg;
    }

    var activeDropdown = null;
    var activeColorPicker = null;

    function closeColorPicker(applied) {
        if (!activeColorPicker) return;
        if (activeColorPicker.backdrop && activeColorPicker.backdrop.parentNode) {
            activeColorPicker.backdrop.parentNode.removeChild(activeColorPicker.backdrop);
        }
        activeColorPicker = null;
        if (!applied && typeof window.birdySyncTheme === "function") {
            window.birdySyncTheme();
        }
        if (applied) {
            renderContent();
        }
        updateFocusUI();
    }

    function openColorPickerModal() {
        closeDropdown();
        closeColorPicker(false);
        if (!screenEl) return;

        var hsl = parseSavedHsl();
        var state = {
            h: hsl[0],
            s: hsl[1],
            l: hsl[2],
            rowIdx: 0,      // 0: swatches, 1: hue, 2: sat, 3: intensity, 4: apply
            swatchIdx: 8
        };

        var backdrop = document.createElement("div");
        backdrop.className = "birdy-yt-dropdown-backdrop";
        backdrop.onclick = function (e) {
            if (e.target === backdrop) closeColorPicker(false);
        };

        var menu = document.createElement("div");
        menu.className = "birdy-cp-menu";

        var header = document.createElement("div");
        header.className = "birdy-cp-header";
        var heading = document.createElement("h3");
        heading.className = "birdy-cp-title";
        heading.textContent = t("appearance.color_picker.title");
        var hexBadge = document.createElement("span");
        hexBadge.className = "birdy-cp-hex";
        header.appendChild(heading);
        header.appendChild(hexBadge);

        var preview = document.createElement("div");
        preview.className = "birdy-cp-preview";
        var previewHint = document.createElement("span");
        previewHint.className = "birdy-cp-preview-hint";
        previewHint.textContent = t("appearance.color_picker.hint");
        preview.appendChild(previewHint);

        var swatchRow = document.createElement("div");
        swatchRow.className = "birdy-cp-swatches";
        var swatchEls = [];
        for (var i = 0; i < COLOR_SWATCHES.length; i++) {
            (function (sw, idx) {
                var dot = document.createElement("div");
                dot.className = "birdy-cp-swatch";
                dot.style.backgroundColor = "hsl(" + sw.h + "," + sw.s + "%," + sw.l + "%)";
                dot.onclick = function () {
                    state.h = sw.h;
                    state.s = sw.s;
                    state.l = sw.l;
                    state.swatchIdx = idx;
                    syncPickerUI();
                };
                swatchRow.appendChild(dot);
                swatchEls.push(dot);
            })(COLOR_SWATCHES[i], i);
        }

        function buildSlider(labelText) {
            var row = document.createElement("div");
            row.className = "birdy-cp-slider-row";
            var top = document.createElement("div");
            top.className = "birdy-cp-slider-top";
            var lbl = document.createElement("span");
            lbl.className = "birdy-cp-label";
            lbl.textContent = labelText;
            var val = document.createElement("span");
            val.className = "birdy-cp-label";
            top.appendChild(lbl);
            top.appendChild(val);
            var track = document.createElement("div");
            track.className = "birdy-cp-track";
            var thumb = document.createElement("div");
            thumb.className = "birdy-cp-thumb";
            track.appendChild(thumb);
            row.appendChild(top);
            row.appendChild(track);
            return { row: row, val: val, track: track, thumb: thumb };
        }

        var hueSlider = buildSlider(t("appearance.color_picker.hue"));
        hueSlider.track.style.background =
            "linear-gradient(to right,#f00 0%,#ff0 17%,#0f0 33%,#0ff 50%,#00f 67%,#f0f 83%,#f00 100%)";
        var satSlider = buildSlider(t("appearance.color_picker.sat"));
        var lightSlider = buildSlider(t("appearance.color_picker.light"));

        var actions = document.createElement("div");
        actions.className = "birdy-cp-actions";
        var applyBtn = document.createElement("button");
        applyBtn.className = "birdy-cp-apply";
        applyBtn.textContent = t("appearance.color_picker.apply");
        function commitColor() {
            setString("YOUTV_APPEARANCE_THEME", "custom");
            setString("YOUTV_APPEARANCE_THEME_HSL", state.h + "," + state.s + "," + state.l);
            if (typeof window.birdySyncTheme === "function") window.birdySyncTheme();
            closeColorPicker(true);
        }
        applyBtn.onclick = commitColor;
        actions.appendChild(applyBtn);

        menu.appendChild(header);
        menu.appendChild(preview);
        menu.appendChild(swatchRow);
        menu.appendChild(hueSlider.row);
        menu.appendChild(satSlider.row);
        menu.appendChild(lightSlider.row);
        menu.appendChild(actions);
        backdrop.appendChild(menu);
        screenEl.appendChild(backdrop);

        function syncPickerUI() {
            var hex = hslToHex(state.h, state.s, state.l);
            hexBadge.textContent = hex;
            hexBadge.style.backgroundColor = "hsl(" + state.h + "," + state.s + "%," + state.l + "%)";
            hexBadge.style.color = state.l > 60 ? "#111111" : "#ffffff";

            if (typeof window.birdyBuildThemeGradient === "function") {
                preview.style.background = window.birdyBuildThemeGradient("custom", [state.h, state.s, state.l]);
            } else {
                preview.style.background = "linear-gradient(135deg, hsl(" + state.h + "," + state.s + "%," + state.l + "%), #0a0a0e)";
            }
            previewHint.style.color = "#ffffff";

            hueSlider.val.textContent = state.h + "\u00B0";
            hueSlider.thumb.style.left = (state.h / 360 * 100) + "%";

            satSlider.val.textContent = state.s + "%";
            satSlider.track.style.background =
                "linear-gradient(to right, hsl(" + state.h + ",0%," + state.l + "%), hsl(" + state.h + ",100%," + state.l + "%))";
            satSlider.thumb.style.left = state.s + "%";

            lightSlider.val.textContent = state.l + "%";
            lightSlider.track.style.background =
                "linear-gradient(to right, hsl(" + state.h + "," + state.s + "%,15%), hsl(" + state.h + "," + state.s + "%,50%), hsl(" + state.h + "," + state.s + "%,85%))";
            lightSlider.thumb.style.left = ((state.l - 15) / 70 * 100) + "%";

            swatchRow.classList.toggle("birdy-cp-row-focus", state.rowIdx === 0);
            for (var k = 0; k < swatchEls.length; k++) {
                swatchEls[k].classList.toggle("birdy-focus", state.rowIdx === 0 && state.swatchIdx === k);
            }
            hueSlider.row.classList.toggle("birdy-focus", state.rowIdx === 1);
            satSlider.row.classList.toggle("birdy-focus", state.rowIdx === 2);
            lightSlider.row.classList.toggle("birdy-focus", state.rowIdx === 3);
            applyBtn.classList.toggle("birdy-focus", state.rowIdx === 4);

            if (typeof window.birdySyncTheme === "function") {
                window.birdySyncTheme({ theme: "custom", hsl: [state.h, state.s, state.l] });
            }
        }

        activeColorPicker = {
            backdrop: backdrop,
            state: state,
            sync: syncPickerUI,
            commit: commitColor
        };
        syncPickerUI();
    }

    // ---- Sidebar Tab Order Reorder Modal (TV-remote Grab & Move) ------------------------------
    var SIDEBAR_DEFAULT_TABS = [
        { id: "search", labelKey: "startup.tab.search" },
        { id: "home", labelKey: "startup.tab.default" },
        { id: "subscriptions", labelKey: "browse.tab.subs" },
        { id: "library", labelKey: "browse.tab.library" },
        { id: "shorts", labelKey: "hub.tab.shorts" },
        { id: "gaming", labelKey: "topics.gaming.title" },
        { id: "music", labelKey: "topics.music.title" },
        { id: "news", labelKey: "topics.news.title" },
        { id: "sports", labelKey: "topics.sports.title" },
        { id: "podcasts", labelKey: "topics.podcasts.title" },
        { id: "movies", labelKey: "topics.movies.title" }
    ];

    var activeSidebarOrderModal = null;

    function closeSidebarOrderModal() {
        if (!activeSidebarOrderModal) return;
        if (activeSidebarOrderModal.backdrop && activeSidebarOrderModal.backdrop.parentNode) {
            activeSidebarOrderModal.backdrop.parentNode.removeChild(activeSidebarOrderModal.backdrop);
        }
        activeSidebarOrderModal = null;
    }

    function loadOrderedSidebarTabs() {
        var byId = Object.create(null);
        for (var i = 0; i < SIDEBAR_DEFAULT_TABS.length; i++) {
            byId[SIDEBAR_DEFAULT_TABS[i].id] = SIDEBAR_DEFAULT_TABS[i];
        }
        var raw = getString("YOUTV_SIDEBAR_ORDER", "");
        var ids = raw ? raw.split(",").map(function (s) { return s.trim().toLowerCase(); }).filter(Boolean) : [];
        var out = [];
        var seen = Object.create(null);
        for (var j = 0; j < ids.length; j++) {
            if (byId[ids[j]] && !seen[ids[j]]) {
                seen[ids[j]] = true;
                out.push(byId[ids[j]]);
            }
        }
        for (var k = 0; k < SIDEBAR_DEFAULT_TABS.length; k++) {
            var def = SIDEBAR_DEFAULT_TABS[k];
            if (!seen[def.id]) out.push(def);
        }
        return out;
    }

    function openSidebarOrderModal() {
        closeDropdown();
        closeColorPicker(false);
        if (!screenEl) return;
        closeSidebarOrderModal();

        var items = loadOrderedSidebarTabs();
        var state = {
            items: items,
            cursor: 0,       // 0..items.length-1 for tabs, items.length for action bar
            grabbed: false,
            actionIdx: 0     // 0 = Save, 1 = Reset
        };

        var backdrop = document.createElement("div");
        backdrop.className = "birdy-yt-modal-backdrop";
        backdrop.style.cssText =
            "position:fixed;inset:0;background:rgba(0,0,0,0.72);display:flex;" +
            "align-items:center;justify-content:center;z-index:100;";
        backdrop.onclick = function (e) {
            if (e.target === backdrop) closeSidebarOrderModal();
        };

        var panel = document.createElement("div");
        panel.style.cssText =
            "width:760px;max-width:84vw;background:rgba(18,18,22,0.98);" +
            "border:1px solid rgba(255,255,255,0.14);border-radius:22px;" +
            "padding:32px 36px 26px;box-shadow:0 24px 70px rgba(0,0,0,0.78);" +
            "display:flex;flex-direction:column;gap:16px;box-sizing:border-box;";

        var titleEl = document.createElement("div");
        titleEl.textContent = t("appearance.sidebar_order.title");
        titleEl.style.cssText = "font-size:32px;font-weight:700;color:#ffffff;letter-spacing:-0.01em;";
        panel.appendChild(titleEl);

        var hintEl = document.createElement("div");
        hintEl.textContent = t("appearance.sidebar_order.hint");
        hintEl.style.cssText = "font-size:18px;color:rgba(255,255,255,0.68);margin-top:-8px;line-height:1.35;";
        panel.appendChild(hintEl);

        var viewport = document.createElement("div");
        viewport.style.cssText =
            "position:relative;height:520px;overflow:hidden;border-radius:14px;" +
            "background:rgba(255,255,255,0.03);padding:8px;box-sizing:border-box;";
        var track = document.createElement("div");
        track.style.cssText = "display:flex;flex-direction:column;gap:8px;transition:transform 0.14s cubic-bezier(0.2,0,0,1);";
        viewport.appendChild(track);
        panel.appendChild(viewport);

        var btnBar = document.createElement("div");
        btnBar.style.cssText = "display:flex;gap:16px;justify-content:flex-end;margin-top:4px;";
        var resetBtn = document.createElement("button");
        resetBtn.textContent = t("appearance.sidebar_order.reset");
        resetBtn.style.cssText =
            "padding:14px 28px;border-radius:12px;border:none;font-size:20px;font-weight:600;" +
            "cursor:pointer;transition:background 0.12s,color 0.12s,transform 0.12s;";
        var saveBtn = document.createElement("button");
        saveBtn.textContent = t("appearance.sidebar_order.save");
        saveBtn.style.cssText =
            "padding:14px 34px;border-radius:12px;border:none;font-size:20px;font-weight:700;" +
            "cursor:pointer;transition:background 0.12s,color 0.12s,transform 0.12s;";
        btnBar.appendChild(resetBtn);
        btnBar.appendChild(saveBtn);
        panel.appendChild(btnBar);

        backdrop.appendChild(panel);
        screenEl.appendChild(backdrop);

        function commitSave() {
            var orderStr = state.items.map(function (it) { return it.id; }).join(",");
            setString("YOUTV_SIDEBAR_ORDER", orderStr);
            pendingRestart = true;
            addRestartBannerIfNeeded();
            closeSidebarOrderModal();
            renderContent();
            updateFocusUI();
        }

        function commitReset() {
            setString("YOUTV_SIDEBAR_ORDER", "");
            pendingRestart = true;
            addRestartBannerIfNeeded();
            closeSidebarOrderModal();
            renderContent();
            updateFocusUI();
        }

        saveBtn.onclick = commitSave;
        resetBtn.onclick = commitReset;

        function renderOrderList() {
            while (track.firstChild) track.removeChild(track.firstChild);
            for (var i = 0; i < state.items.length; i++) {
                (function (idx, item) {
                    var isCur = state.cursor === idx;
                    var isGrab = isCur && state.grabbed;
                    var row = document.createElement("div");
                    row.style.cssText =
                        "display:flex;align-items:center;justify-content:space-between;" +
                        "height:60px;padding:0 22px;border-radius:14px;box-sizing:border-box;cursor:pointer;" +
                        "background:" + (isGrab ? "#e53935" : (isCur ? "#f1f1f1" : "rgba(255,255,255,0.06)")) + ";" +
                        "color:" + (isGrab ? "#ffffff" : (isCur ? "#0f0f0f" : "#f1f1f1")) + ";" +
                        "box-shadow:" + (isGrab ? "0 6px 22px rgba(229,57,53,0.45)" : "none") + ";" +
                        "transform:" + (isGrab ? "scale(1.015)" : "scale(1)") + ";" +
                        "transition:background 0.12s,color 0.12s,transform 0.12s;";

                    var leftWrap = document.createElement("div");
                    leftWrap.style.cssText = "display:flex;align-items:center;gap:16px;";

                    var numBadge = document.createElement("span");
                    numBadge.textContent = String(idx + 1);
                    numBadge.style.cssText =
                        "display:inline-flex;align-items:center;justify-content:center;" +
                        "width:32px;height:32px;border-radius:999px;font-size:16px;font-weight:700;" +
                        "background:" + (isGrab ? "rgba(255,255,255,0.22)" : (isCur ? "rgba(15,15,15,0.12)" : "rgba(255,255,255,0.10)")) + ";" +
                        "color:" + (isGrab ? "#ffffff" : (isCur ? "#0f0f0f" : "rgba(255,255,255,0.8)"));
                    leftWrap.appendChild(numBadge);

                    var labelSpan = document.createElement("span");
                    labelSpan.textContent = t(item.labelKey);
                    labelSpan.style.cssText = "font-size:22px;font-weight:" + (isCur ? "700" : "500") + ";";
                    leftWrap.appendChild(labelSpan);

                    row.appendChild(leftWrap);

                    var right = document.createElement("span");
                    right.textContent = isGrab ? "\u25B2   \u25BC" : (isCur ? "\u2195" : "");
                    right.style.cssText = "font-size:18px;font-weight:700;opacity:0.9;";
                    row.appendChild(right);

                    row.onclick = function () {
                        if (state.cursor === idx) {
                            state.grabbed = !state.grabbed;
                        } else {
                            state.cursor = idx;
                            state.grabbed = true;
                        }
                        renderOrderList();
                    };
                    track.appendChild(row);
                })(i, state.items[i]);
            }

            // Cobalt-safe translateY scroll to keep focused row centered in 504px inner viewport
            var rowStride = 68;
            var viewH = 504;
            var totalH = state.items.length * rowStride;
            var focusIdx = Math.min(state.cursor, state.items.length - 1);
            var desiredY = Math.max(0, Math.min(totalH - viewH, focusIdx * rowStride - Math.floor(viewH / 2) + 34));
            track.style.transform = "translateY(-" + desiredY + "px)";

            var onBar = state.cursor === state.items.length;
            saveBtn.style.background = (onBar && state.actionIdx === 0) ? "#f1f1f1" : "rgba(255,255,255,0.14)";
            saveBtn.style.color = (onBar && state.actionIdx === 0) ? "#0f0f0f" : "#f1f1f1";
            saveBtn.style.transform = (onBar && state.actionIdx === 0) ? "scale(1.04)" : "scale(1)";
            resetBtn.style.background = (onBar && state.actionIdx === 1) ? "#f1f1f1" : "rgba(255,255,255,0.09)";
            resetBtn.style.color = (onBar && state.actionIdx === 1) ? "#0f0f0f" : "rgba(255,255,255,0.85)";
            resetBtn.style.transform = (onBar && state.actionIdx === 1) ? "scale(1.04)" : "scale(1)";
        }

        activeSidebarOrderModal = {
            backdrop: backdrop,
            state: state,
            render: renderOrderList,
            save: commitSave,
            reset: commitReset
        };
        renderOrderList();
    }

    function closeDropdown() {
        if (!activeDropdown) return;
        if (activeDropdown.backdrop && activeDropdown.backdrop.parentNode) {
            activeDropdown.backdrop.parentNode.removeChild(activeDropdown.backdrop);
        }
        activeDropdown = null;
        updateFocusUI();
    }

    function updateDropdownFocus() {
        if (!activeDropdown) return;
        var opts = activeDropdown.optionEls;
        for (var i = 0; i < opts.length; i++) {
            opts[i].classList.toggle("birdy-focus", i === activeDropdown.focusIdx);
        }
        var target = opts[activeDropdown.focusIdx];
        if (target) {
            ensureVisible(activeDropdown.viewport, activeDropdown.inner, target, activeDropdown.focusIdx === 0);
        }
    }

    function openDropdown(titleText, options, currentId, onSelect) {
        closeDropdown();
        if (!screenEl) return;

        var backdrop = document.createElement("div");
        backdrop.className = "birdy-yt-dropdown-backdrop";
        backdrop.onclick = function (e) {
            if (e.target === backdrop) closeDropdown();
        };

        var menu = document.createElement("div");
        menu.className = "birdy-yt-dropdown-menu";

        var heading = document.createElement("h3");
        heading.className = "birdy-yt-dropdown-title";
        heading.textContent = titleText;

        var viewport = document.createElement("div");
        viewport.className = "birdy-yt-dropdown-viewport";
        var inner = document.createElement("div");
        inner.className = "birdy-yt-list-inner";
        inner._scrollY = 0;

        var optionEls = [];
        var initialIdx = 0;
        for (var i = 0; i < options.length; i++) {
            (function (opt, idx) {
                if (opt.id === currentId) initialIdx = idx;
                var btn = document.createElement("button");
                btn.className = "birdy-yt-dropdown-opt" + (opt.id === currentId ? " selected" : "");

                if (opt.hint) {
                    var txtWrap = document.createElement("div");
                    txtWrap.className = "birdy-yt-dropdown-opt-text";
                    var label = document.createElement("span");
                    label.textContent = opt.text;
                    var hintEl = document.createElement("span");
                    hintEl.className = "birdy-yt-dropdown-opt-hint";
                    hintEl.textContent = opt.hint;
                    txtWrap.appendChild(label);
                    txtWrap.appendChild(hintEl);
                    btn.appendChild(txtWrap);
                } else {
                    var label = document.createElement("span");
                    label.textContent = opt.text;
                    btn.appendChild(label);
                }
                var checkSvg = createCheckSvg(opt.id === currentId);

                btn.appendChild(checkSvg);
                btn.onclick = function () {
                    onSelect(opt.id, opt.text);
                    closeDropdown();
                };
                inner.appendChild(btn);
                optionEls.push(btn);
            })(options[i], i);
        }

        viewport.appendChild(inner);
        menu.appendChild(heading);
        menu.appendChild(viewport);
        backdrop.appendChild(menu);
        screenEl.appendChild(backdrop);

        activeDropdown = {
            backdrop: backdrop,
            viewport: viewport,
            inner: inner,
            optionEls: optionEls,
            focusIdx: initialIdx
        };
        updateDropdownFocus();
    }

    function createActionRow(titleText, summaryText, buttonText, onClick) {
        var row = document.createElement("div");
        row.className = "birdy-yt-row";
        row.setAttribute("data-type", "action");

        var left = document.createElement("div");
        left.className = "birdy-yt-row-left";
        var titleWrap = document.createElement("div");
        titleWrap.className = "birdy-yt-row-title-wrap";
        var rowTitle = document.createElement("span");
        rowTitle.className = "birdy-yt-row-title";
        rowTitle.textContent = titleText;
        titleWrap.appendChild(rowTitle);
        left.appendChild(titleWrap);

        if (summaryText) {
            var rowSummary = document.createElement("span");
            rowSummary.className = "birdy-yt-row-summary";
            rowSummary.textContent = summaryText;
            left.appendChild(rowSummary);
        }

        var actionBtn = document.createElement("button");
        actionBtn.className = "birdy-yt-select";
        actionBtn.textContent = buttonText;

        row.onclick = function () {
            if (typeof onClick === "function") onClick();
        };

        row.appendChild(left);
        row.appendChild(actionBtn);
        return row;
    }

    function createDropdownRow(titleText, summaryText, options, currentId, onSelect) {
        var selectedId = currentId;
        function findLabel(id) {
            for (var i = 0; i < options.length; i++) {
                if (options[i].id === id) return options[i].text;
            }
            return options[0] ? options[0].text : id;
        }

        var row = document.createElement("div");
        row.className = "birdy-yt-row";
        row.setAttribute("data-type", "dropdown");

        var left = document.createElement("div");
        left.className = "birdy-yt-row-left";
        var titleWrap = document.createElement("div");
        titleWrap.className = "birdy-yt-row-title-wrap";
        var rowTitle = document.createElement("span");
        rowTitle.className = "birdy-yt-row-title";
        rowTitle.textContent = titleText;
        titleWrap.appendChild(rowTitle);
        left.appendChild(titleWrap);

        if (summaryText) {
            var rowSummary = document.createElement("span");
            rowSummary.className = "birdy-yt-row-summary";
            rowSummary.textContent = summaryText;
            left.appendChild(rowSummary);
        }

        var selectBtn = document.createElement("button");
        selectBtn.className = "birdy-yt-select";
        selectBtn.textContent = findLabel(selectedId) + "  \u25BE";

        function triggerOpen() {
            openDropdown(titleText, options, selectedId, function (nextId, nextText) {
                selectedId = nextId;
                selectBtn.textContent = nextText + "  \u25BE";
                onSelect(nextId);
            });
        }

        row.onclick = triggerOpen;
        row._openDropdown = triggerOpen;

        row.appendChild(left);
        row.appendChild(selectBtn);
        return row;
    }

    function syncPillIndexToSelected(row) {
        if (!row || !row._pills) {
            focusPillIndex = 0;
            return;
        }
        for (var i = 0; i < row._pills.length; i++) {
            if (row._pills[i].classList.contains("selected")) {
                focusPillIndex = i;
                return;
            }
        }
        focusPillIndex = 0;
    }

    // ---- Scroll & Focus Controller ------------------------------------------------------------
    function ensureVisible(viewport, inner, el, isFirst) {
        if (!viewport || !inner || !el) return;
        if (isFirst) {
            inner._scrollY = 0;
            inner.style.transform = "translateY(0px)";
            return;
        }
        var viewH = viewport.clientHeight;
        if (!viewH) return;
        var elTop = el.offsetTop;
        var elBottom = elTop + el.offsetHeight;
        var curY = inner._scrollY || 0;
        var pad = 28;
        var nextY = curY;
        if (elTop - pad < curY) {
            nextY = Math.max(0, elTop - pad);
        } else if (elBottom + pad > curY + viewH) {
            nextY = elBottom + pad - viewH;
        }
        if (nextY !== curY) {
            inner._scrollY = nextY;
            inner.style.transform = "translateY(-" + nextY + "px)";
        }
    }

    function clearFocusedNodes() {
        for (var i = 0; i < focusedNodes.length; i++) {
            focusedNodes[i].classList.remove("birdy-focus");
        }
        focusedNodes.length = 0;
    }

    function addFocusedNode(el) {
        if (!el) return;
        el.classList.add("birdy-focus");
        focusedNodes.push(el);
    }

    function updateFocusUI() {
        if (!screenEl) return;
        clearFocusedNodes();

        if (focusArea === "sidebar") {
            var tab = sidebarTabs[focusSidebarIndex];
            if (tab) {
                addFocusedNode(tab);
                ensureVisible(sidebarEl, sidebarInnerEl, tab, focusSidebarIndex === 0);
            }
        } else {
            if (!currentRows.length) return;
            if (focusContentIndex >= currentRows.length) focusContentIndex = currentRows.length - 1;
            var targetRow = currentRows[focusContentIndex];
            if (!targetRow) return;

            addFocusedNode(targetRow);
            if (targetRow._pills && targetRow._pills[focusPillIndex]) {
                addFocusedNode(targetRow._pills[focusPillIndex]);
            }
            ensureVisible(contentEl, contentInnerEl, targetRow, focusContentIndex === 0);
        }
    }

    function stopEvent(e) {
        e.preventDefault();
        e.stopPropagation();
        if (e.stopImmediatePropagation) e.stopImmediatePropagation();
    }

    function onKeyDown(e) {
        if (!isHubOpen()) return;
        var code = e.keyCode || e.which;

        if (activeSidebarOrderModal) {
            var so = activeSidebarOrderModal.state;
            if (code === 27 || code === 4 || code === 10009 ||
                e.key === "Escape" || e.key === "GoBack" || e.key === "BrowserBack") {
                stopEvent(e);
                if (so.grabbed) {
                    so.grabbed = false;
                    activeSidebarOrderModal.render();
                } else {
                    closeSidebarOrderModal();
                }
            } else if (code === 38) { // UP
                stopEvent(e);
                if (so.grabbed) {
                    if (so.cursor > 0) {
                        var tmpU = so.items[so.cursor - 1];
                        so.items[so.cursor - 1] = so.items[so.cursor];
                        so.items[so.cursor] = tmpU;
                        so.cursor--;
                        activeSidebarOrderModal.render();
                    }
                } else if (so.cursor > 0) {
                    so.cursor--;
                    activeSidebarOrderModal.render();
                }
            } else if (code === 40) { // DOWN
                stopEvent(e);
                if (so.grabbed) {
                    if (so.cursor < so.items.length - 1) {
                        var tmpD = so.items[so.cursor + 1];
                        so.items[so.cursor + 1] = so.items[so.cursor];
                        so.items[so.cursor] = tmpD;
                        so.cursor++;
                        activeSidebarOrderModal.render();
                    }
                } else if (so.cursor < so.items.length) {
                    so.cursor++;
                    activeSidebarOrderModal.render();
                }
            } else if (code === 37 || code === 39) { // LEFT / RIGHT on Save/Reset bar
                stopEvent(e);
                if (!so.grabbed && so.cursor === so.items.length) {
                    so.actionIdx = so.actionIdx === 0 ? 1 : 0;
                    activeSidebarOrderModal.render();
                }
            } else if (code === 13 || code === 23) { // OK / ENTER
                stopEvent(e);
                if (so.cursor < so.items.length) {
                    so.grabbed = !so.grabbed;
                    activeSidebarOrderModal.render();
                } else if (so.actionIdx === 0) {
                    activeSidebarOrderModal.save();
                } else {
                    activeSidebarOrderModal.reset();
                }
            }
            return;
        }

        if (activeColorPicker) {
            var st = activeColorPicker.state;
            if (code === 27 || code === 4 || code === 10009 ||
                e.key === "Escape" || e.key === "GoBack" || e.key === "BrowserBack") {
                stopEvent(e);
                closeColorPicker(false);
            } else if (code === 38) { // UP
                stopEvent(e);
                if (st.rowIdx > 0) {
                    st.rowIdx--;
                    activeColorPicker.sync();
                }
            } else if (code === 40) { // DOWN
                stopEvent(e);
                if (st.rowIdx < 4) {
                    st.rowIdx++;
                    activeColorPicker.sync();
                }
            } else if (code === 37) { // LEFT
                stopEvent(e);
                if (st.rowIdx === 0) {
                    st.swatchIdx = (st.swatchIdx - 1 + COLOR_SWATCHES.length) % COLOR_SWATCHES.length;
                } else if (st.rowIdx === 1) {
                    st.h = (st.h - 10 + 360) % 360;
                } else if (st.rowIdx === 2) {
                    st.s = Math.max(0, st.s - 10);
                } else if (st.rowIdx === 3) {
                    st.l = Math.max(15, st.l - 5);
                }
                activeColorPicker.sync();
            } else if (code === 39) { // RIGHT
                stopEvent(e);
                if (st.rowIdx === 0) {
                    st.swatchIdx = (st.swatchIdx + 1) % COLOR_SWATCHES.length;
                } else if (st.rowIdx === 1) {
                    st.h = (st.h + 10) % 360;
                } else if (st.rowIdx === 2) {
                    st.s = Math.min(100, st.s + 10);
                } else if (st.rowIdx === 3) {
                    st.l = Math.min(85, st.l + 5);
                }
                activeColorPicker.sync();
            } else if (code === 13 || code === 23) { // OK / ENTER
                stopEvent(e);
                if (st.rowIdx === 0) {
                    var picked = COLOR_SWATCHES[st.swatchIdx];
                    if (picked) {
                        st.h = picked.h;
                        st.s = picked.s;
                        st.l = picked.l;
                        activeColorPicker.sync();
                    }
                } else {
                    activeColorPicker.commit();
                }
            }
            return;
        }

        if (activeDropdown) {
            if (code === 27 || code === 4 || code === 10009 || code === 37 ||
                e.key === "Escape" || e.key === "GoBack" || e.key === "BrowserBack") {
                stopEvent(e);
                closeDropdown();
            } else if (code === 38) { // UP
                stopEvent(e);
                if (activeDropdown.focusIdx > 0) {
                    activeDropdown.focusIdx--;
                    updateDropdownFocus();
                }
            } else if (code === 40) { // DOWN
                stopEvent(e);
                if (activeDropdown.focusIdx < activeDropdown.optionEls.length - 1) {
                    activeDropdown.focusIdx++;
                    updateDropdownFocus();
                }
            } else if (code === 13 || code === 23) { // OK / ENTER
                stopEvent(e);
                var optBtn = activeDropdown.optionEls[activeDropdown.focusIdx];
                if (optBtn) optBtn.click();
            }
            return;
        }

        // BACK: 27 (Escape), 4 (Android Back), 10009 (Tizen Back)
        if (code === 27 || code === 4 || code === 10009 || e.key === "Escape" || e.key === "GoBack" || e.key === "BrowserBack") {
            stopEvent(e);
            if (focusArea === "content") {
                focusArea = "sidebar";
                updateFocusUI();
            } else {
                closeHub();
            }
            return;
        }

        if (focusArea === "sidebar") {
            if (code === 38) { // UP
                stopEvent(e);
                if (focusSidebarIndex > 0) {
                    selectTab(focusSidebarIndex - 1);
                    updateFocusUI();
                }
            } else if (code === 40) { // DOWN
                stopEvent(e);
                if (focusSidebarIndex < TABS.length - 1) {
                    selectTab(focusSidebarIndex + 1);
                    updateFocusUI();
                }
            } else if (code === 39 || code === 13 || code === 23) { // RIGHT or OK
                stopEvent(e);
                var firstEnabled = findFirstEnabledIndex();
                if (firstEnabled !== -1) {
                    focusArea = "content";
                    focusContentIndex = firstEnabled;
                    syncPillIndexToSelected(currentRows[firstEnabled]);
                    updateFocusUI();
                }
            }
        } else {
            var curRow = currentRows[focusContentIndex];

            if (code === 38) { // UP
                stopEvent(e);
                var prevIdx = findNextEnabledIndex(focusContentIndex, -1);
                if (prevIdx !== -1) {
                    focusContentIndex = prevIdx;
                    syncPillIndexToSelected(currentRows[focusContentIndex]);
                    updateFocusUI();
                }
            } else if (code === 40) { // DOWN
                stopEvent(e);
                var nextIdx = findNextEnabledIndex(focusContentIndex, 1);
                if (nextIdx !== -1) {
                    focusContentIndex = nextIdx;
                    syncPillIndexToSelected(currentRows[focusContentIndex]);
                    updateFocusUI();
                }
            } else if (code === 37) { // LEFT
                stopEvent(e);
                if (curRow && !curRow._disabled && curRow._pills && focusPillIndex > 0) {
                    focusPillIndex--;
                    updateFocusUI();
                } else {
                    focusArea = "sidebar";
                    updateFocusUI();
                }
            } else if (code === 39) { // RIGHT
                stopEvent(e);
                if (curRow && !curRow._disabled && curRow._pills && focusPillIndex < curRow._pills.length - 1) {
                    focusPillIndex++;
                    updateFocusUI();
                }
            } else if (code === 13 || code === 23) { // OK / ENTER
                stopEvent(e);
                if (curRow && curRow._disabled) return;
                if (curRow && curRow._openDropdown) {
                    curRow._openDropdown();
                } else if (curRow && curRow._pills && curRow._pills[focusPillIndex]) {
                    curRow._pills[focusPillIndex].click();
                } else if (curRow && curRow._toggle) {
                    curRow._toggle();
                } else if (curRow) {
                    curRow.click();
                }
            }
        }
    }

    function isHubOpen() {
        return !!(screenEl && screenEl.classList.contains("show"));
    }

    function openHub(initialTab) {
        createScreen();
        if (initialTab) {
            for (var i = 0; i < TABS.length; i++) {
                if (TABS[i].key === initialTab) {
                    activeTabKey = initialTab;
                    focusSidebarIndex = i;
                    break;
                }
            }
        }
        screenEl.classList.add("show");
        if (typeof window.birdySyncTheme === "function") window.birdySyncTheme();
        updateSidebarActive();
        renderContent();
        focusArea = "sidebar";
        updateFocusUI();

        window.removeEventListener("keydown", onKeyDown, true);
        window.addEventListener("keydown", onKeyDown, true);
        window.removeEventListener("keyup", stopEvent, true);
        window.addEventListener("keyup", stopEvent, true);
        youtv.report("settings-hub: opened");
    }

    function closeHub() {
        closeDropdown();
        closeSidebarOrderModal();
        if (!screenEl) return;
        screenEl.classList.remove("show");
        window.removeEventListener("keydown", onKeyDown, true);
        setTimeout(function () {
            window.removeEventListener("keyup", stopEvent, true);
        }, 250);
        youtv.report("settings-hub: closed");
    }

    window.birdyTvSettingsHub = {
        open: openHub,
        close: closeHub,
        isOpen: isHubOpen
    };

    window.addEventListener("keydown", function (e) {
        if (isHubOpen()) return;
        var code = e.keyCode || e.which;
        if (code === 113 /* F2 */) {
            stopEvent(e);
            openHub();
        }
    }, true);
})();
