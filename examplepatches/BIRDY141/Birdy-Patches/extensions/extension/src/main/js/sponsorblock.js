// SponsorBlock: skips sponsored parts, self-promotion, "subscribe" reminders and other segments
// marked by the SponsorBlock community (https://sponsor.ajay.app, data under CC BY-NC-SA 4.0).
// Supports three modes per category: automatically skip, prompt to skip (with OK on TV remote), or off.
// Also supports custom seekbar segment colors for each category.
(function () {
    if (!window.youtv || !youtv.request) return;

    var CATEGORIES = [
        { key: "sponsor", titleKey: "sponsor.sponsor.title", promptTitleKey: "sponsor.sponsor.prompt.title", labelKey: "sponsor.sponsor.label", actionKey: "sponsor.sponsor.action", default: true },
        { key: "selfpromo", titleKey: "sponsor.selfpromo.title", promptTitleKey: "sponsor.selfpromo.prompt.title", labelKey: "sponsor.selfpromo.label", actionKey: "sponsor.selfpromo.action", default: true },
        { key: "interaction", titleKey: "sponsor.interaction.title", promptTitleKey: "sponsor.interaction.prompt.title", labelKey: "sponsor.interaction.label", actionKey: "sponsor.interaction.action", default: true },
        { key: "intro", titleKey: "sponsor.intro.title", promptTitleKey: "sponsor.intro.prompt.title", labelKey: "sponsor.intro.label", actionKey: "sponsor.intro.action", default: false },
        { key: "outro", titleKey: "sponsor.outro.title", promptTitleKey: "sponsor.outro.prompt.title", labelKey: "sponsor.outro.label", actionKey: "sponsor.outro.action", default: false },
        { key: "preview", titleKey: "sponsor.preview.title", promptTitleKey: "sponsor.preview.prompt.title", labelKey: "sponsor.preview.label", actionKey: "sponsor.preview.action", default: false },
        { key: "music_offtopic", titleKey: "sponsor.music_offtopic.title", promptTitleKey: "sponsor.music_offtopic.prompt.title", labelKey: "sponsor.music_offtopic.label", actionKey: "sponsor.music_offtopic.action", default: false },
        { key: "filler", titleKey: "sponsor.filler.title", promptTitleKey: "sponsor.filler.prompt.title", labelKey: "sponsor.filler.label", actionKey: "sponsor.filler.action", default: false }
    ];

    var CATEGORY_COLORS = {
        sponsor: "#00D400",       // Green
        selfpromo: "#FFD600",     // Yellow
        interaction: "#CC00FF",   // Magenta
        intro: "#00E5FF",         // Cyan
        outro: "#304FFE",         // Blue
        preview: "#00B0FF",       // Light Blue
        music_offtopic: "#FF6D00",// Orange
        filler: "#9C27B0"         // Purple
    };

    // 1. Feature: SponsorBlock skipping (1 setting per category in list, 3 options on its page: On, Prompt to skip, Off)
    var featureSettings = [
        { key: "prompt_all", titleKey: "sponsor.prompt_all.title", summaryKey: "sponsor.prompt_all.summary", default: false }
    ];
    CATEGORIES.forEach(function (c) {
        featureSettings.push({ key: c.key, titleKey: c.titleKey, default: c.default });
    });

    var feature = youtv.feature({
        id: "sponsorblock",
        nameKey: "feature.sponsorblock.name",
        summaryKey: "feature.sponsorblock.summary",
        defaultEnabled: true,
        settings: featureSettings
    });
    if (!feature) return;

    // 2. Feature: SponsorBlock seekbar colors (Dedicated setting entry with per-category toggles)
    var seekbarSettings = [];
    CATEGORIES.forEach(function (c) {
        seekbarSettings.push({
            key: c.key + "_seekbar",
            titleKey: "sponsor." + c.key + ".seekbar.title",
            summaryKey: "sponsor." + c.key + ".seekbar.summary",
            default: c.default
        });
    });

    var seekbarFeature = youtv.feature({
        id: "sponsorblock-colors",
        nameKey: "feature.sponsorblock_colors.name",
        summaryKey: "feature.sponsorblock_colors.summary",
        defaultEnabled: true,
        settings: seekbarSettings
    });

    var videoId = null;
    var segments = [];      // { start, end, category, label, actionKey, skipped, prompted }

    function currentVideoId() {
        var match = /[?&#]v=([A-Za-z0-9_-]{11})/.exec(location.hash || location.search || "");
        return match ? match[1] : null;
    }

    // 3 options per category: "skip" (automatic), "prompt" (manual overlay), "off" (disabled)
    function getCategoryMode(key) {
        if (!feature.enabled()) return "off";
        var globalPrompt = feature.settings.get("prompt_all");
        var rawMode = null;
        try {
            var raw = localStorage.getItem("yt.leanback.default::YOUTV_SPONSORBLOCK_" + key.toUpperCase() + "_MODE");
            if (raw) rawMode = JSON.parse(raw);
        } catch (e) {}
        if (rawMode === "off") return "off";
        if (rawMode === "prompt") return "prompt";
        if (rawMode === "skip") return globalPrompt ? "prompt" : "skip";
        var isManual = feature.settings.get(key + "_prompt");
        var isAuto = feature.settings.get(key);
        if (isManual || (isAuto && globalPrompt)) return "prompt";
        if (isAuto) return "skip";
        return "off";
    }

    function setCategoryMode(key, mode) {
        var upper = key.toUpperCase();
        try {
            localStorage.setItem("yt.leanback.default::YOUTV_SPONSORBLOCK_" + upper + "_MODE", JSON.stringify(mode));
            if (mode === "skip") {
                localStorage.setItem("yt.leanback.default::YOUTV_SPONSORBLOCK_" + upper, '{"data":true}');
                localStorage.setItem("yt.leanback.default::YOUTV_SPONSORBLOCK_" + upper + "_PROMPT", '{"data":false}');
            } else if (mode === "prompt") {
                localStorage.setItem("yt.leanback.default::YOUTV_SPONSORBLOCK_" + upper, '{"data":false}');
                localStorage.setItem("yt.leanback.default::YOUTV_SPONSORBLOCK_" + upper + "_PROMPT", '{"data":true}');
            } else {
                localStorage.setItem("yt.leanback.default::YOUTV_SPONSORBLOCK_" + upper, '{"data":false}');
                localStorage.setItem("yt.leanback.default::YOUTV_SPONSORBLOCK_" + upper + "_PROMPT", '{"data":false}');
            }
        } catch (e) {}
    }

    function enabledCategories() {
        return CATEGORIES.filter(function (c) {
            var skipMode = getCategoryMode(c.key);
            var seekbarOn = seekbarFeature && seekbarFeature.enabled() && seekbarFeature.settings.get(c.key + "_seekbar");
            return skipMode !== "off" || seekbarOn;
        });
    }

    // Short-lived, bounded cache, including 404s. Never share mutable skipped flags.
    var segmentCache = new Map();
    var CACHE_TTL = 5 * 60 * 1000;
    var MAX_CACHE = 50;
    function requestSegments(url, callback) {
        var cached = segmentCache.get(url);
        if (cached && Date.now() - cached.time < CACHE_TTL) {
            callback(cached.status, cached.body);
            return;
        }
        if (cached) segmentCache.delete(url);
        youtv.request(url, function (status, body) {
            if (status === 200 || status === 404) {
                if (!segmentCache.has(url) && segmentCache.size >= MAX_CACHE) {
                    segmentCache.delete(segmentCache.keys().next().value);
                }
                segmentCache.set(url, { time: Date.now(), status: status, body: body });
            }
            callback(status, body);
        });
    }

    function load(id) {
        segments = [];
        var categories = enabledCategories();
        if (!categories.length) return;
        var url = "https://sponsor.ajay.app/api/skipSegments?videoID=" + id +
            "&categories=" + encodeURIComponent(JSON.stringify(categories.map(function (c) { return c.key; })));
        requestSegments(url, function (status, body) {
            if (id !== videoId) return;
            if (status !== 200) {
                if (status !== 404) youtv.report("sponsorblock: HTTP " + status + " for " + id);
                return;
            }
            var list;
            try { list = youtv.rawParse(body); } catch (e) { return; }
            if (!Array.isArray(list)) return;
            var labels = {};
            var actions = {};
            CATEGORIES.forEach(function (c) {
                labels[c.key] = c.labelKey;
                actions[c.key] = c.actionKey;
            });
            segments = list.filter(function (s) {
                return s && Array.isArray(s.segment) && (s.actionType || "skip") === "skip" && s.segment[1] > s.segment[0];
            }).map(function (s) {
                return {
                    start: s.segment[0],
                    end: s.segment[1],
                    category: s.category,
                    label: labels[s.category] || s.category,
                    actionKey: actions[s.category] || "sponsor.prompt.action",
                    skipped: false,
                    prompted: false
                };
            });
            youtv.report("sponsorblock: " + segments.length + " segment(s) for " + id);
            updateSeekbarMarkers();
        });
    }

    // ---- notices, prompts and seekbar styles --------------------------------------------------
    var sheet = new CSSStyleSheet();
    try {
        sheet.replaceSync(
            ".birdy-skip-notice, .farotv-skip-notice," +
            ".birdy-skip-prompt, .farotv-skip-prompt {" +
            " position: fixed; right: 4.5rem; bottom: 9.5rem; z-index: 2147483647;" +
            " display: inline-flex; align-items: center; justify-content: center;" +
            " padding: 0.7rem 1.6rem; border-radius: 9999px;" +
            " background: rgba(15, 15, 15, 0.62); backdrop-filter: blur(10px); -webkit-backdrop-filter: blur(10px);" +
            " border: 1px solid rgba(255, 255, 255, 0.18); box-shadow: 0 4px 16px rgba(0, 0, 0, 0.45);" +
            " color: #ffffff; font: 500 1.4rem Roboto, 'YouTube Sans', Arial, sans-serif;" +
            " opacity: 0; transform: translateY(0.8rem); transition: opacity 250ms ease, transform 250ms ease;" +
            " pointer-events: none; cursor: pointer; }" +
            ".birdy-skip-notice.show, .farotv-skip-notice.show," +
            ".birdy-skip-prompt.show, .farotv-skip-prompt.show { opacity: 1; transform: translateY(0); pointer-events: auto; }" +
            ".birdy-in-player { position: absolute !important; z-index: 60 !important; right: 3.5% !important; bottom: 18% !important; left: auto !important; }" +
            "[dir='rtl'].birdy-in-player { right: auto !important; left: 3.5% !important; }" +
            "[dir='rtl'] .birdy-skip-notice, [dir='rtl'] .farotv-skip-notice," +
            "[dir='rtl'] .birdy-skip-prompt, [dir='rtl'] .farotv-skip-prompt { right: auto; left: 4.5rem; }" +
            ".birdy-skip-notice b, .farotv-skip-notice b { color: #ffffff; font-weight: 500; margin-left: 0.3rem; }" +
            ".birdy-skip-icon { width: 1.4rem; height: 1.4rem; fill: #ffffff; margin-left: 0.6rem; vertical-align: middle; flex-shrink: 0; }" +
            "[dir='rtl'] .birdy-skip-icon { margin-left: 0; margin-right: 0.6rem; transform: scaleX(-1); }" +
            ".birdy-setting-prompt-button { outline: none; cursor: pointer; }");
        document.adoptedStyleSheets = document.adoptedStyleSheets.concat([sheet]);
    } catch (e) {}

    var sbBarSheet = null;
    try {
        if (typeof CSSStyleSheet === "function" && document && document.adoptedStyleSheets) {
            sbBarSheet = new CSSStyleSheet();
            document.adoptedStyleSheets = document.adoptedStyleSheets.concat([sbBarSheet]);
        }
    } catch (e) {}

    function createSkipIcon() {
        if (!document) return null;
        if (typeof document.createElementNS === "function") {
            try {
                var svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
                if (svg && svg.setAttribute) {
                    svg.setAttribute("viewBox", "0 0 24 24");
                    svg.setAttribute("class", "birdy-skip-icon");
                }
                var path = document.createElementNS("http://www.w3.org/2000/svg", "path");
                if (path && path.setAttribute) {
                    path.setAttribute("d", "M5 4v16l12-8zm13 0v16h2V4z");
                }
                if (svg && svg.appendChild && path) svg.appendChild(path);
                return svg;
            } catch (e) {}
        }
        if (typeof document.createElement === "function") {
            try {
                var span = document.createElement("span");
                span.className = "birdy-skip-icon";
                return span;
            } catch (e) {}
        }
        return null;
    }

    function getPlayerMount() {
        if (!document) return null;
        try {
            if (typeof document.getElementById === "function") {
                var mp = document.getElementById("movie_player");
                if (mp && typeof mp.appendChild === "function") return mp;
            }
            if (typeof document.querySelector === "function") {
                var hp = document.querySelector(".html5-video-player");
                if (hp && typeof hp.appendChild === "function") return hp;
                var v = document.querySelector("video");
                if (v && v.parentElement && typeof v.parentElement.appendChild === "function") return v.parentElement;
            }
        } catch (e) {}
        return document.body || null;
    }

    function mountOverlay(el) {
        var mount = getPlayerMount();
        if (!mount) return false;
        var inPlayer = mount !== document.body;
        if (el.parentNode !== mount) {
            mount.appendChild(el);
        }
        if (el.classList) {
            el.classList.toggle("birdy-in-player", inPlayer);
        }
        return inPlayer;
    }

    // Feedback notice: identical sleek dark pill design
    var notice = null;
    var noticeTimer = null;
    function showNotice(label) {
        if (!document.body) return;
        if (!notice) {
            notice = document.createElement("div");
            notice.className = "birdy-skip-notice farotv-skip-notice";
        }
        var inPlayer = mountOverlay(notice);
        notice.dir = window.farotvI18n.direction();
        notice.textContent = "";

        var prefixSpan = document.createElement("span");
        prefixSpan.textContent = youtv.t("sponsor.skipped");
        notice.appendChild(prefixSpan);

        var labelSpan = document.createElement("b");
        labelSpan.textContent = youtv.t(label);
        notice.appendChild(labelSpan);

        var icon = createSkipIcon();
        if (icon && notice.appendChild) notice.appendChild(icon);

        notice.className = "birdy-skip-notice farotv-skip-notice show" + (inPlayer ? " birdy-in-player" : "");
        clearTimeout(noticeTimer);
        noticeTimer = setTimeout(function () {
            notice.className = "birdy-skip-notice farotv-skip-notice";
        }, 2500);
    }

    // Manual Skip Prompt: sleek dark pill with "Skip sponsor |>" shown for the entire segment
    var prompt = null;
    var activePromptSegment = null;

    function isPromptShowing() {
        return prompt && prompt.className.indexOf("show") !== -1;
    }

    function hidePrompt() {
        if (!prompt) return;
        prompt.className = "birdy-skip-prompt farotv-skip-prompt";
        activePromptSegment = null;
        window.removeEventListener("keydown", onPromptKeyDown, true);
    }

    function isVideoPlayerFocused() {
        if (typeof document === "undefined") return true;
        try {
            var hub = document.getElementById("birdytv-settings-hub");
            if (hub && hub.style && hub.style.display !== "none") return false;
            var speedDrawer = document.getElementById("birdy-custom-speed-drawer");
            if (speedDrawer && speedDrawer.style && speedDrawer.style.display !== "none") return false;

            var active = document.activeElement;
            if (active && active !== document.body && active !== document.documentElement) {
                if (active.closest) {
                    if (active.closest("#birdytv-settings-hub, #birdy-custom-speed-drawer, ytlr-popup-container, [role='dialog'], [role='menu'], [role='menuitem'], ytlr-transport-controls-renderer, ytlr-progress-bar, .ytlr-progress-bar, ytlr-button-renderer, [role='button'], [role='slider'], button")) {
                        return false;
                    }
                }
                var tag = (active.tagName || "").toUpperCase();
                if (tag === "BUTTON" || tag === "INPUT" || tag === "A") return false;
            }

            var bar = findProgressBar();
            if (bar && getBarVisibilityAndOpacity(bar) > 0.15) return false;
        } catch (e) {}
        return true;
    }

    function onPromptKeyDown(e) {
        if (!isPromptShowing() || !activePromptSegment) return;
        if (!isVideoPlayerFocused()) return;
        var code = e.keyCode || e.which;
        if (code === 13 || code === 23 || e.key === "Enter" || e.key === "Select") {
            e.preventDefault();
            e.stopPropagation();
            if (e.stopImmediatePropagation) e.stopImmediatePropagation();
            var target = activePromptSegment;
            hidePrompt();
            var video = document.querySelector("video");
            if (video && isFinite(video.duration)) {
                target.skipped = true;
                video.currentTime = Math.min(target.end, video.duration - 0.1);
                showNotice(target.label);
                youtv.report("sponsorblock: prompt-skipped " + target.label + " " + target.start.toFixed(1) + "-" + target.end.toFixed(1));
            }
        }
    }

    function updatePromptView() {
        if (!prompt || !activePromptSegment) return;
        prompt.textContent = "";

        var actionText = youtv.t(activePromptSegment.actionKey);
        if (!actionText || actionText === activePromptSegment.actionKey) {
            actionText = youtv.t("sponsor.prompt.action") + youtv.t(activePromptSegment.label);
        }

        var textSpan = document.createElement("span");
        textSpan.textContent = actionText;
        prompt.appendChild(textSpan);

        var icon = createSkipIcon();
        if (icon && prompt.appendChild) prompt.appendChild(icon);
    }

    function syncPromptPosition() {
        if (!prompt || !isPromptShowing()) return;
        try {
            var inPlayer = mountOverlay(prompt);
            if (inPlayer) {
                prompt.style.left = "";
                prompt.style.right = "";
                prompt.style.bottom = "";
                prompt.style.zIndex = "";
                return;
            }
            var focused = isVideoPlayerFocused();
            prompt.style.zIndex = focused ? "2147483647" : "1";
        } catch (e) {}
    }

    function showPrompt(s) {
        if (!document.body) return;
        if (!prompt) {
            prompt = document.createElement("div");
            prompt.className = "birdy-skip-prompt farotv-skip-prompt";
            prompt.onclick = function () {
                if (!activePromptSegment) return;
                var target = activePromptSegment;
                hidePrompt();
                var video = document.querySelector("video");
                if (video && isFinite(video.duration)) {
                    target.skipped = true;
                    video.currentTime = Math.min(target.end, video.duration - 0.1);
                    showNotice(target.label);
                }
            };
        }
        var inPlayer = mountOverlay(prompt);

        activePromptSegment = s;
        if (s) {
            s.promptShownAt = Date.now();
            s.promptTimedOut = false;
        }
        prompt.dir = window.farotvI18n.direction();

        updatePromptView();
        prompt.className = "birdy-skip-prompt farotv-skip-prompt show" + (inPlayer ? " birdy-in-player" : "");
        syncPromptPosition();

        window.removeEventListener("keydown", onPromptKeyDown, true);
        window.addEventListener("keydown", onPromptKeyDown, true);
    }

    // ---- seekbar colored markers (attached directly to native timeline via CSS) ----------------
    // Uses a CSS pseudo-element + :root CSS variable (--birdy-sb-gradient) on the native progress
    // bar track itself, so Incremental DOM never deletes it on 1-second playhead ticks (zero
    // flashing) and it tracks focus/unfocus/fade/scrub animations at 60fps in the GPU.
    var lastMarkersKey = "";
    var lastBarSelector = "";

    function findProgressBar() {
        if (!document || typeof document.querySelector !== "function") return null;
        // 1. Prefer the inner visual bar track (avoids outer wrapper padding offset)
        var inner = document.querySelector(".ytlr-multi-markers-player-bar-renderer-bar") ||
                    document.querySelector(".progress-bar-line") ||
                    document.querySelector(".ytp-progress-bar");
        if (inner && inner.tagName !== "VIDEO" && typeof inner.querySelector === "function") return inner;

        var multi = document.querySelector("ytlr-multi-markers-player-bar-renderer") ||
                    document.querySelector("[idomkey='multi-markers-player-bar']") ||
                    document.querySelector("[idomkey='player-bar']") ||
                    document.querySelector(".ytp-progress-bar-container");
        if (multi && multi.tagName !== "VIDEO" && typeof multi.getBoundingClientRect === "function") {
            var mRect = multi.getBoundingClientRect();
            if (multi.children && mRect && mRect.width > 0) {
                for (var m = 0; m < multi.children.length; m++) {
                    var mc = multi.children[m];
                    if (!mc || typeof mc.getBoundingClientRect !== "function") continue;
                    var mcRect = mc.getBoundingClientRect();
                    if (mcRect && mcRect.width >= mRect.width * 0.85 && mcRect.height >= 2 && mcRect.height <= 14) {
                        return mc;
                    }
                }
            }
            return multi;
        }

        // 2. Look inside ytlr-progress-bar for the middle child (between current time and duration labels)
        var pb = document.querySelector("ytlr-progress-bar, .ytlr-progress-bar");
        if (pb && pb.children && pb.children.length >= 2) {
            for (var i = 0; i < pb.children.length; i++) {
                var child = pb.children[i];
                if (child.className && String(child.className).indexOf("birdy-sb") !== -1) continue;
                var text = (child.textContent || "").trim();
                if (text.indexOf(":") === -1) {
                    var track = child.querySelector ? (child.querySelector("[idomkey='progress-bar'], [idomkey='slider'], [class*='bar'], [class*='marker']") || child) : child;
                    if (track && track.tagName !== "VIDEO") return track;
                }
            }
        }

        var allPb = document.querySelectorAll ? document.querySelectorAll("[idomkey='progress-bar']") : null;
        if (allPb && allPb.length) {
            // Prefer the innermost thin bar track (not the tall outer ytlr-progress-bar wrapper)
            var best = null;
            for (var p = allPb.length - 1; p >= 0; p--) {
                var cand = allPb[p];
                if (!cand || cand.tagName === "VIDEO") continue;
                var cr = typeof cand.getBoundingClientRect === "function" ? cand.getBoundingClientRect() : null;
                if (cr && cr.width > 10 && cr.height >= 2 && cr.height <= 18) return cand;
                if (!best) best = cand;
            }
            if (best) return best;
        }
        return null;
    }

    function clearSeekbarMarkers() {
        lastMarkersKey = "";
        try {
            if (document && document.documentElement && document.documentElement.style) {
                document.documentElement.style.removeProperty("--birdy-sb-gradient");
            }
        } catch (e) {}
    }

    function getBarVisibilityAndOpacity(bar) {
        if (!bar || (bar.isConnected === false)) return 0;
        var opacity = 1;
        var cur = bar;
        try {
            for (var i = 0; i < 8 && cur && cur !== document.body && cur !== document.documentElement; i++) {
                if (window.getComputedStyle) {
                    var cs = window.getComputedStyle(cur);
                    if (cs) {
                        if (cs.display === "none" || cs.visibility === "hidden") return 0;
                        var op = parseFloat(cs.opacity);
                        if (!isNaN(op)) {
                            opacity *= op;
                            if (opacity <= 0.02) return 0;
                        }
                    }
                }
                cur = cur.parentElement;
            }
        } catch (e) {}
        return opacity;
    }

    var KNOWN_BAR_SELECTORS = [
        ".ytlr-multi-markers-player-bar-renderer-bar",
        ".progress-bar-line",
        ".ytp-progress-bar",
        "ytlr-multi-markers-player-bar-renderer",
        "[idomkey='multi-markers-player-bar']",
        "[idomkey='player-bar']",
        "[idomkey='progress-bar']"
    ];

    function getNativeBarSelector(bar) {
        if (!bar) return "";
        try {
            var tag = (bar.tagName || "div").toLowerCase();
            var sel = "";
            if (typeof bar.matches === "function") {
                for (var i = 0; i < KNOWN_BAR_SELECTORS.length; i++) {
                    if (bar.matches(KNOWN_BAR_SELECTORS[i])) {
                        sel = KNOWN_BAR_SELECTORS[i];
                        break;
                    }
                }
            }
            if (!sel) {
                var idom = typeof bar.getAttribute === "function" ? bar.getAttribute("idomkey") : "";
                sel = tag;
                if (idom && /^[A-Za-z0-9_-]+$/.test(idom)) {
                    sel = tag + "[idomkey='" + idom + "']";
                } else if (bar.classList && bar.classList.length) {
                    for (var c = 0; c < bar.classList.length; c++) {
                        var cls = bar.classList[c];
                        if (cls && !/^birdy-/.test(cls) && !/focus|active|hover|scrub/i.test(cls) && /^[A-Za-z0-9_-]+$/.test(cls)) {
                            sel += "." + cls;
                            break;
                        }
                    }
                }
            }
            // If selector matches multiple nested elements (e.g. 2 or 3 nested [idomkey='progress-bar']),
            // keep qualifying with ancestor selectors until it matches ONLY the innermost bar track.
            if (sel && document && typeof document.querySelectorAll === "function") {
                var baseSel = sel;
                var curNode = bar;
                var guard = 0;
                while (guard++ < 5 && document.querySelectorAll(sel).length > 1) {
                    var anc = curNode && curNode.parentElement && curNode.parentElement.closest
                        ? curNode.parentElement.closest(baseSel)
                        : null;
                    if (anc && anc !== curNode) {
                        sel = baseSel + " " + sel;
                        curNode = anc;
                    } else if (sel.charAt(0) === "[" || sel.charAt(0) === ".") {
                        sel = tag + sel;
                        break;
                    } else {
                        break;
                    }
                }
            }
            return sel;
        } catch (e) {}
        return "";
    }

    function syncBarFocusState() {
        try {
            if (!document || !document.documentElement || !document.documentElement.classList) return;
            var ae = document.activeElement;
            var isFocused = false;
            if (ae) {
                var tag = (ae.tagName || "").toUpperCase();
                if (tag === "YTLR-PROGRESS-BAR" || tag === "YTLR-MULTI-MARKERS-PLAYER-BAR-RENDERER") {
                    isFocused = true;
                } else if (ae.closest && ae.closest("ytlr-progress-bar, .ytlr-progress-bar, [idomkey='progress-bar'], ytlr-multi-markers-player-bar-renderer")) {
                    isFocused = true;
                }
            }
            document.documentElement.classList.toggle("birdy-sb-bar-focused", isFocused);
        } catch (e) {}
    }

    if (typeof window !== "undefined" && typeof window.addEventListener === "function") {
        window.addEventListener("focusin", syncBarFocusState, true);
        window.addEventListener("focusout", syncBarFocusState, true);
        window.addEventListener("keydown", function () { setTimeout(syncBarFocusState, 30); }, true);
    }

    function ensureBarRule(bar) {
        if (!sbBarSheet || !bar) return;
        var sel = getNativeBarSelector(bar);
        if (!sel || sel === lastBarSelector) return;
        var pseudo = "::after";
        try {
            if (window.getComputedStyle) {
                var afterContent = window.getComputedStyle(bar, "::after").content;
                if (afterContent && afterContent !== "none" && afterContent !== "normal" && afterContent !== "\"\"" && afterContent !== "''") {
                    pseudo = "::before";
                }
            }
        } catch (e) {}
        try {
            sbBarSheet.replaceSync(
                sel + " { position: relative !important; }\n" +
                sel + pseudo + " { content: '' !important; position: absolute !important; left: 0 !important; right: 0 !important;" +
                " top: calc(50% + 2.5px) !important; height: 6px !important;" +
                " -webkit-transform: translateY(-50%) !important; transform: translateY(-50%) !important;" +
                " background-image: var(--birdy-sb-gradient, none) !important; background-size: 100% 100% !important; background-repeat: no-repeat !important;" +
                " pointer-events: none !important; border-radius: 9999px !important; z-index: 1 !important; }\n" +
                "html.birdy-sb-bar-focused " + sel + pseudo + " { top: 50% !important; height: 100% !important; }\n" +
                "ytlr-progress-bar [idomkey*='playhead'], ytlr-progress-bar [idomkey*='scrubber'], ytlr-progress-bar [idomkey*='thumb']," +
                " ytlr-progress-bar [class*='playhead'], ytlr-progress-bar [class*='scrubber'], ytlr-progress-bar [class*='thumb'] { z-index: 10 !important; }"
            );
            lastBarSelector = sel;
            syncBarFocusState();
            youtv.report("sponsorblock: attached timeline CSS to " + sel + pseudo);
        } catch (e) {}
    }

    function buildGradient(activeSegs, duration) {
        var sorted = activeSegs.slice().sort(function (a, b) { return a.start - b.start; });
        var stops = ["transparent 0%"];
        var cursor = 0;
        var count = 0;
        for (var j = 0; j < sorted.length; j++) {
            var seg = sorted[j];
            var color = CATEGORY_COLORS[seg.category];
            if (!color) continue;
            var startPct = Math.max(cursor, Math.max(0, Math.min(100, (seg.start / duration) * 100)));
            var endPct = Math.max(startPct, Math.max(0, Math.min(100, (seg.end / duration) * 100)));
            if (endPct - startPct <= 0.05) continue;
            var sStr = startPct.toFixed(2) + "%";
            var eStr = endPct.toFixed(2) + "%";
            stops.push("transparent " + sStr);
            stops.push(color + " " + sStr);
            stops.push(color + " " + eStr);
            stops.push("transparent " + eStr);
            cursor = endPct;
            count++;
        }
        if (!count) return "none";
        stops.push("transparent 100%");
        return "linear-gradient(to right, " + stops.join(", ") + ")";
    }

    function updateSeekbarMarkers() {
        if (!feature || !feature.enabled() || !seekbarFeature || !seekbarFeature.enabled()) {
            clearSeekbarMarkers();
            return;
        }
        var bar = findProgressBar();
        if (!bar) return;

        var video = document.querySelector ? document.querySelector("video") : null;
        if (!video || !isFinite(video.duration) || video.duration <= 0 || !segments.length) {
            clearSeekbarMarkers();
            return;
        }
        var duration = video.duration;

        var activeSegs = [];
        for (var i = 0; i < segments.length; i++) {
            var s = segments[i];
            var isCategorySeekbar = seekbarFeature.settings.get(s.category + "_seekbar");
            if (isCategorySeekbar !== false && CATEGORY_COLORS[s.category]) {
                activeSegs.push(s);
            }
        }
        if (!activeSegs.length) {
            clearSeekbarMarkers();
            return;
        }

        ensureBarRule(bar);
        syncBarFocusState();

        var markersKey = (videoId || "") + ":" + Math.round(duration) + ":" + activeSegs.map(function (s) {
            return s.category + ":" + s.start.toFixed(1) + "-" + s.end.toFixed(1);
        }).join(",");

        if (markersKey !== lastMarkersKey) {
            var grad = buildGradient(activeSegs, duration);
            try {
                if (document && document.documentElement && document.documentElement.style) {
                    document.documentElement.style.setProperty("--birdy-sb-gradient", grad);
                }
            } catch (e) {}
            lastMarkersKey = markersKey;
        }
    }

    // ---- 3-choice settings page enhancer (On, Prompt to skip, Off) ----------------------------
    function updateButtonCheckmarks(pane, catKey) {
        if (!pane || typeof pane.querySelectorAll !== "function") return;
        var mode = getCategoryMode(catKey);
        var buttons = pane.querySelectorAll("[role='button'], button");
        if (buttons.length < 3) return;
        var onBtn = buttons[0];
        var promptBtn = buttons[1];
        var offBtn = buttons[2];

        function setCheck(btn, show) {
            var svg = btn.querySelector ? btn.querySelector("svg, [class*='check'], [idomkey*='check']") : null;
            if (svg) {
                svg.style.display = show ? "" : "none";
                svg.style.visibility = show ? "visible" : "hidden";
            }
            if (show) {
                btn.setAttribute("aria-checked", "true");
            } else {
                btn.setAttribute("aria-checked", "false");
            }
        }

        setCheck(onBtn, mode === "skip");
        setCheck(promptBtn, mode === "prompt");
        setCheck(offBtn, mode === "off");
    }

    function enhanceSettingsPane() {
        if (!document || !document.body || typeof document.querySelectorAll !== "function") return;
        var titles = document.querySelectorAll("h1, h2, h3, [class*='title'], [class*='heading']");
        var activeCat = null;
        var activeTitleEl = null;

        for (var i = 0; i < titles.length; i++) {
            var el = titles[i];
            var txt = (el.textContent || "").trim();
            if (!txt) continue;
            for (var c = 0; c < CATEGORIES.length; c++) {
                var cat = CATEGORIES[c];
                var expected = youtv.t(cat.titleKey);
                if (txt === expected || txt.indexOf(expected) !== -1 || expected.indexOf(txt) !== -1) {
                    var p = el.closest ? (el.closest("ytlr-setting-boolean-renderer, [class*='setting'], [class*='pane'], [class*='renderer']") || el.parentElement) : el.parentElement;
                    if (p && p.querySelectorAll) {
                        var btns = p.querySelectorAll("[role='button'], button");
                        if (btns.length >= 2) {
                            activeCat = cat;
                            activeTitleEl = el;
                            break;
                        }
                    }
                }
            }
            if (activeCat) break;
        }
        if (!activeCat || !activeTitleEl) return;

        var pane = activeTitleEl.closest ? (activeTitleEl.closest("ytlr-setting-boolean-renderer, [class*='setting'], [class*='pane'], [class*='renderer']") || activeTitleEl.parentElement) : activeTitleEl.parentElement;
        if (!pane || !pane.querySelectorAll) return;

        var buttons = pane.querySelectorAll("[role='button'], button");
        if (buttons.length < 2) return;

        var onBtn = buttons[0];
        var offBtn = buttons[buttons.length - 1];

        var promptBtn = pane.querySelector ? pane.querySelector(".birdy-setting-prompt-button") : null;
        if (!promptBtn && typeof onBtn.cloneNode === "function") {
            promptBtn = onBtn.cloneNode(true);
            promptBtn.className = (onBtn.className || "") + " birdy-setting-prompt-button";
            promptBtn.setAttribute("data-category", activeCat.key);

            // Replace text inside promptBtn with "Prompt to skip"
            if (typeof document.createTreeWalker === "function") {
                try {
                    var walk = document.createTreeWalker(promptBtn, NodeFilter.SHOW_TEXT, null, false);
                    var n;
                    while ((n = walk.nextNode())) {
                        if (n.nodeValue && n.nodeValue.trim()) {
                            n.nodeValue = youtv.t("sponsor.option.prompt");
                            break;
                        }
                    }
                } catch (e) {}
            } else {
                promptBtn.textContent = youtv.t("sponsor.option.prompt");
            }

            if (offBtn.parentNode && offBtn.parentNode.insertBefore) {
                offBtn.parentNode.insertBefore(promptBtn, offBtn);
            }

            var currentKey = activeCat.key;
            promptBtn.addEventListener("click", function (e) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                setCategoryMode(currentKey, "prompt");
                updateButtonCheckmarks(pane, currentKey);
            }, true);

            promptBtn.addEventListener("keydown", function (e) {
                var code = e.keyCode || e.which;
                if (code === 13 || code === 23) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    setCategoryMode(currentKey, "prompt");
                    updateButtonCheckmarks(pane, currentKey);
                } else if (code === 38 && onBtn.focus) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    onBtn.focus();
                } else if (code === 40 && offBtn.focus) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    offBtn.focus();
                }
            }, true);

            onBtn.addEventListener("keydown", function (e) {
                var code = e.keyCode || e.which;
                if (code === 40 && promptBtn.focus) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    promptBtn.focus();
                }
            }, true);

            offBtn.addEventListener("keydown", function (e) {
                var code = e.keyCode || e.which;
                if (code === 38 && promptBtn.focus) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    promptBtn.focus();
                }
            }, true);

            onBtn.addEventListener("click", function () {
                setCategoryMode(currentKey, "skip");
                setTimeout(function () { updateButtonCheckmarks(pane, currentKey); }, 50);
            }, true);

            offBtn.addEventListener("click", function () {
                setCategoryMode(currentKey, "off");
                setTimeout(function () { updateButtonCheckmarks(pane, currentKey); }, 50);
            }, true);
        }

        updateButtonCheckmarks(pane, activeCat.key);
    }

    function getPromptTimeoutSec() {
        try {
            var raw = localStorage.getItem("yt.leanback.default::YOUTV_SPONSORBLOCK_PROMPT_TIMEOUT");
            if (!raw) return 0;
            var p = youtv.rawParse ? youtv.rawParse(raw) : JSON.parse(raw);
            var val = typeof p === "string" ? p : (p && typeof p.data === "string" ? p.data : "always");
            var n = parseInt(val, 10);
            return (n === 5 || n === 7 || n === 10 || n === 15) ? n : 0;
        } catch (e) {}
        return 0;
    }

    // ---- main playback tick -------------------------------------------------------------------
    setInterval(function () {
        if (typeof document !== "undefined" && document.hidden) return;
        var id = (feature.enabled() || (seekbarFeature && seekbarFeature.enabled())) ? currentVideoId() : null;
        if (id !== videoId) {
            videoId = id;
            segments = [];
            hidePrompt();
            clearSeekbarMarkers();
            if (id) load(id);
        }

        if (!videoId) return;
        updateSeekbarMarkers();
        if (isPromptShowing()) syncPromptPosition();

        if (!segments.length || !feature.enabled()) return;
        var video = document.querySelector("video");
        if (!video || video.paused || !isFinite(video.duration)) {
            if (isPromptShowing()) hidePrompt();
            return;
        }
        var t = video.currentTime;
        var promptTimeoutSec = getPromptTimeoutSec();

        // Dismiss prompt if playback moves outside the active segment range or exceeds auto-hide timeout
        if (activePromptSegment && (t < activePromptSegment.start || t >= activePromptSegment.end)) {
            hidePrompt();
        } else if (activePromptSegment && isPromptShowing() && promptTimeoutSec > 0 && activePromptSegment.promptShownAt && (Date.now() - activePromptSegment.promptShownAt) >= promptTimeoutSec * 1000) {
            activePromptSegment.promptTimedOut = true;
            hidePrompt();
        }

        for (var i = 0; i < segments.length; i++) {
            var s = segments[i];
            var mode = getCategoryMode(s.category);
            if (mode === "prompt" && (s.skipped || s.promptTimedOut) && (t < s.start - 0.5 || t >= s.end)) {
                s.skipped = false;
                s.promptTimedOut = false;
            }
            if (t >= s.start && t < s.end - 0.5) {
                if (mode === "off") continue;

                if (mode === "skip") {
                    if (s.skipped) continue;
                    s.skipped = true;
                    if (activePromptSegment === s) hidePrompt();
                    video.currentTime = Math.min(s.end, video.duration - 0.1);
                    showNotice(s.label);
                    youtv.report("sponsorblock: skipped " + s.label + " " + s.start.toFixed(1) + "-" + s.end.toFixed(1));
                    return;
                }

                if (mode === "prompt") {
                    if (s.skipped || s.promptTimedOut) continue;
                    if (activePromptSegment !== s || !isPromptShowing()) {
                        showPrompt(s);
                        if (!s.prompted) {
                            s.prompted = true;
                            youtv.report("sponsorblock: prompt shown for " + s.label + " " + s.start.toFixed(1) + "-" + s.end.toFixed(1));
                        }
                    }
                    return;
                }
            }
        }
    }, 400);
})();
