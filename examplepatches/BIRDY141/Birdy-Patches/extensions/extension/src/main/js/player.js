// Player: hide buttons of the playback screen and the related videos row.
// The /next response (7.32.300) has transportControls.transportControlsRenderer with three lists:
// promotedActions, engagementActions and settingActions; each item is
// { type: "TRANSPORT_CONTROLS_BUTTON_TYPE_...", button: { <type>Renderer } }.
// Buttons are matched by that type (language independent), with the icon as a fallback.
(function () {
    if (!window.youtv) return;

    var P = "TRANSPORT_CONTROLS_BUTTON_TYPE_";
    var BUTTONS = [
        { key: "channel", titleKey: "player.channel.title", types: ["CHANNEL_BUTTON"] },
        { key: "description", titleKey: "player.description.title", types: ["ABOUT_BUTTON"] },
        { key: "subscribe", titleKey: "player.subscribe.title", types: ["SUBSCRIBE", "SUBSCRIBE_BUTTON"] },
        { key: "join", titleKey: "player.join.title", types: ["SPONSORSHIPS", "JOIN", "MEMBERSHIP", "CHANNEL_MEMBERSHIP"], icons: ["LOYALTY", "MEMBERSHIP", "MONETIZATION_ON"] },
        { key: "like", titleKey: "player.like.title", types: ["LIKE_BUTTON"] },
        { key: "comments", titleKey: "player.comments.title", types: ["COMMENTS"], icons: ["COMMENT"] },
        { key: "ask", titleKey: "player.ask.title", icons: ["SPARK"] },
        { key: "save", titleKey: "player.save.title", types: ["ADD_TO_PLAYLIST"], icons: ["BOOKMARK_BORDER", "BOOKMARK"] },
        { key: "thanks", titleKey: "player.thanks.title", types: ["SUPER_THANKS"], icons: ["MONEY_HEART"] },
        { key: "report", titleKey: "player.report.title", types: ["REPORT_VIDEO", "FEEDBACK"], icons: ["FLAG", "FEEDBACK"] },
        { key: "stats", titleKey: "player.stats.title", types: ["STATS_FOR_NERDS"], icons: ["BUG_REPORT"] }
    ];
    var LISTS = ["promotedActions", "engagementActions", "settingActions"];

    function iconOf(item) {
        var button = item.button || {};
        var renderer = button[Object.keys(button)[0]] || {};
        return (renderer.icon && renderer.icon.iconType) || (renderer.defaultIcon && renderer.defaultIcon.iconType) || "";
    }

    function matches(spec, item) {
        var type = item.type || "";
        if (spec.types && spec.types.some(function (t) { return type === P + t; })) return true;
        var button = item.button || {};
        if (spec.key === "subscribe" && button.subscribeButtonRenderer) return true;
        if (spec.key === "join" && (button.sponsorshipsOfferButtonRenderer || /sponsorship/i.test(JSON.stringify(button)))) return true;
        var icon = iconOf(item);
        return !!icon && !!spec.icons && spec.icons.indexOf(icon) !== -1;
    }

    function filterControls(controls, settings) {
        var removed = 0;
        LISTS.forEach(function (list) {
            var items = controls[list];
            if (!Array.isArray(items)) return;
            controls[list] = items.filter(function (item) {
                if (!item || !item.button) return true;
                for (var i = 0; i < BUTTONS.length; i++) {
                    if (settings.get(BUTTONS[i].key) && matches(BUTTONS[i], item)) {
                        removed++;
                        return false;
                    }
                }
                return true;
            });
        });
        return removed;
    }

    // CSS-based hiding for related videos, end-screen cards, and channel watermark.
    var sheet = null;
    var lastCssKey = "";
    function applyPlayerCss(hideRelated, hideEndscreen, hideWatermark) {
        var key = (hideRelated ? "1" : "0") + (hideEndscreen ? "1" : "0") + (hideWatermark ? "1" : "0");
        if (key === lastCssKey) return;
        try {
            if (!sheet && typeof CSSStyleSheet === "function" && document && document.adoptedStyleSheets) {
                sheet = new CSSStyleSheet();
                document.adoptedStyleSheets = document.adoptedStyleSheets.concat([sheet]);
            }
            if (!sheet) return;
            var parts = [];
            if (hideRelated) parts.push("ytlr-pivot { display: none !important; }");
            if (hideEndscreen) parts.push("ytlr-endscreen-renderer, .ytp-ce-element, .html5-endscreen, .ytp-endscreen-content { display: none !important; }");
            if (hideWatermark) parts.push(".branding-img-container, .iv-branding, .annotation-type-custom, ytlr-channel-watermark-renderer { display: none !important; }");
            sheet.replaceSync(parts.join(" "));
            lastCssKey = key;
        } catch (e) {
            youtv.report("player: stylesheet failed: " + e);
        }
    }

    var toastEl = null;
    var toastTimer = null;
    function showPlayerToast(text) {
        if (typeof document === "undefined" || !document.body) return;
        if (!toastEl) {
            toastEl = document.createElement("div");
            toastEl.className = "birdy-player-toast";
            if (toastEl.style) {
                toastEl.style.position = "fixed";
                toastEl.style.top = "3.2rem";
                toastEl.style.right = "4rem";
                toastEl.style.zIndex = "2147483647";
                toastEl.style.padding = "0.7rem 1.5rem";
                toastEl.style.borderRadius = "9999px";
                toastEl.style.background = "rgba(18, 18, 18, 0.9)";
                toastEl.style.border = "1px solid rgba(255, 255, 255, 0.16)";
                toastEl.style.color = "#ffffff";
                toastEl.style.font = "600 1.25rem Roboto, 'YouTube Sans', Arial, sans-serif";
                toastEl.style.boxShadow = "0 6px 22px rgba(0, 0, 0, 0.6)";
                toastEl.style.pointerEvents = "none";
                toastEl.style.transition = "opacity 200ms ease";
            }
            document.body.appendChild(toastEl);
        } else if (!toastEl.parentNode) {
            document.body.appendChild(toastEl);
        }
        toastEl.textContent = text;
        if (toastEl.style) toastEl.style.opacity = "1";
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function () {
            if (toastEl && toastEl.style) toastEl.style.opacity = "0";
        }, 2400);
    }

    // ---- Volume Boost (+100% via native Android LoudnessEnhancer) -----------------------------
    var BOOST_STATE_KEY = "yt.leanback.default::YOUTV_PLAYER_BOOST_ACTIVE";
    var volumeBoostActive = false;
    try {
        var rawBoost = localStorage.getItem(BOOST_STATE_KEY);
        if (rawBoost && JSON.parse(rawBoost).data === true) {
            volumeBoostActive = true;
            youtv.report("@boost 1");
        }
    } catch (e) {}

    function toggleVolumeBoost() {
        volumeBoostActive = !volumeBoostActive;
        try { localStorage.setItem(BOOST_STATE_KEY, JSON.stringify({ data: volumeBoostActive })); } catch (e) {}
        youtv.report("@boost " + (volumeBoostActive ? "1" : "0"));
        var msg = volumeBoostActive
            ? (youtv.t("player.boost.on") || "Volume Boost: +100%")
            : (youtv.t("player.boost.off") || "Volume Boost: Off");
        showPlayerToast(msg);
        syncPlayerButtonStates();
    }

    function injectBoostButton(controls) {
        var targetList = Array.isArray(controls.engagementActions) ? controls.engagementActions
            : (Array.isArray(controls.settingActions) ? controls.settingActions : null);
        if (!targetList) return;
        for (var i = 0; i < targetList.length; i++) {
            var br = targetList[i] && targetList[i].button && targetList[i].button.buttonRenderer;
            if (br && br.itemId === "BIRDY_BOOST_BUTTON") return;
        }
        targetList.push({
            type: "TRANSPORT_CONTROLS_BUTTON_TYPE_UNKNOWN",
            button: {
                buttonRenderer: {
                    itemId: "BIRDY_BOOST_BUTTON",
                    icon: { iconType: "HISTORY" },
                    text: { runs: [{ text: "Boost" }] },
                    tooltip: "Volume Boost",
                    accessibility: { label: "Volume Boost" },
                    accessibilityData: { accessibilityData: { label: "Volume Boost" } }
                }
            }
        });
    }

    function isBoostElement(el) {
        var cur = el;
        while (cur && cur !== document.documentElement) {
            if (cur.getAttribute && cur.getAttribute("aria-label") === "Volume Boost") return true;
            var t = cur.textContent ? cur.textContent.trim() : "";
            if (t === "Boost" || t === "Boost ON" || t === "Boost +100%") return true;
            cur = cur.parentElement;
        }
        return false;
    }

    // ---- Sleep Timer (Cycling Player Control Button: Off -> 15m -> 30m -> 60m -> 90m -> Off) --
    var SLEEP_STATE_KEY = "yt.leanback.default::YOUTV_PLAYER_SLEEP_STATE";
    var SLEEP_PRESETS = [0, 15, 30, 60, 90];
    var sleepPresetMins = 0;
    var sleepDeadline = 0;

    function loadSleepState() {
        try {
            var raw = localStorage.getItem(SLEEP_STATE_KEY);
            if (!raw) return;
            var st = JSON.parse(raw);
            if (st && st.deadline > Date.now() && st.preset > 0) {
                sleepDeadline = st.deadline;
                sleepPresetMins = st.preset;
            } else {
                localStorage.removeItem(SLEEP_STATE_KEY);
            }
        } catch (e) {}
    }
    loadSleepState();

    function saveSleepState() {
        try {
            if (sleepDeadline > 0 && sleepPresetMins > 0) {
                localStorage.setItem(SLEEP_STATE_KEY, JSON.stringify({ deadline: sleepDeadline, preset: sleepPresetMins }));
            } else {
                localStorage.removeItem(SLEEP_STATE_KEY);
            }
        } catch (e) {}
    }

    function cycleSleepTimer() {
        var idx = SLEEP_PRESETS.indexOf(sleepPresetMins);
        var nextMins = SLEEP_PRESETS[(idx + 1) % SLEEP_PRESETS.length];
        sleepPresetMins = nextMins;
        if (nextMins > 0) {
            sleepDeadline = Date.now() + nextMins * 60 * 1000;
            saveSleepState();
            youtv.report("player: sleep timer set for " + nextMins + " min");
            showPlayerToast((youtv.t("player.sleep_timer.set") || "Sleep Timer: {minutes} min").replace("{minutes}", String(nextMins)));
        } else {
            sleepDeadline = 0;
            saveSleepState();
            youtv.report("player: sleep timer cancelled");
            showPlayerToast(youtv.t("player.sleep_timer.off_toast") || "Sleep Timer: Off");
        }
        syncPlayerButtonStates();
    }

    function injectSleepButton(controls) {
        var targetList = Array.isArray(controls.engagementActions) ? controls.engagementActions
            : (Array.isArray(controls.settingActions) ? controls.settingActions : null);
        if (!targetList) return;
        for (var i = 0; i < targetList.length; i++) {
            var br = targetList[i] && targetList[i].button && targetList[i].button.buttonRenderer;
            if (br && br.itemId === "BIRDY_SLEEP_BUTTON") return;
        }
        var labelText = (sleepPresetMins > 0 && sleepDeadline > Date.now()) ? ("Sleep " + sleepPresetMins + "m") : "Sleep";
        targetList.push({
            type: "TRANSPORT_CONTROLS_BUTTON_TYPE_UNKNOWN",
            button: {
                buttonRenderer: {
                    itemId: "BIRDY_SLEEP_BUTTON",
                    icon: { iconType: "HISTORY" },
                    text: { runs: [{ text: labelText }] },
                    tooltip: "Sleep Timer",
                    accessibility: { label: "Sleep Timer" },
                    accessibilityData: { accessibilityData: { label: "Sleep Timer" } }
                }
            }
        });
    }

    function isSleepElement(el) {
        var cur = el;
        while (cur && cur !== document.documentElement) {
            if (cur.getAttribute && cur.getAttribute("aria-label") === "Sleep Timer") return true;
            var t = cur.textContent ? cur.textContent.trim() : "";
            if (t === "Sleep" || /^Sleep\s/.test(t)) return true;
            cur = cur.parentElement;
        }
        return false;
    }

    function formatRemaining(ms) {
        var totalSec = Math.max(0, Math.ceil(ms / 1000));
        var mins = Math.floor(totalSec / 60);
        var secs = totalSec % 60;
        return mins + ":" + (secs < 10 ? "0" : "") + secs;
    }

    // Native outlined (OFF) vs filled (ON) icons via CSS mask (like YouTube's Captions button)
    // + live Sleep Timer countdown line under the Sleep Timer icon.
    var BOOST_OFF_SVG = "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='none' stroke='black' stroke-width='1.9' stroke-linejoin='round' d='M3 9v6h4l5 5V4L7 9H3z'/%3E%3Cpath fill='none' stroke='black' stroke-width='1.9' stroke-linecap='round' d='M16.2 8.5a4.8 4.8 0 0 1 0 7M18.8 5.5a8.5 8.5 0 0 1 0 13'/%3E%3C/svg%3E\")";
    var BOOST_ON_SVG = "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='black' stroke='black' stroke-width='1.9' stroke-linejoin='round' d='M3 9v6h4l5 5V4L7 9H3z'/%3E%3Cpath fill='none' stroke='black' stroke-width='1.9' stroke-linecap='round' d='M16.2 8.5a4.8 4.8 0 0 1 0 7M18.8 5.5a8.5 8.5 0 0 1 0 13'/%3E%3C/svg%3E\")";
    var SLEEP_OFF_SVG = "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='black' d='M15 1H9v2h6V1zm-4 13h2V8h-2v6zm8.03-6.61l1.42-1.42c-.43-.51-.9-.99-1.41-1.41l-1.42 1.42A8.962 8.962 0 0 0 12 4c-4.97 0-9 4.03-9 9s4.02 9 9 9a8.994 8.994 0 0 0 7.03-14.61zM12 20c-3.87 0-7-3.13-7-7s3.13-7 7-7 7 3.13 7 7-3.13 7-7 7z'/%3E%3C/svg%3E\")";
    var SLEEP_ON_SVG = "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='black' d='M15 1H9v2h6V1zm4.03 6.39l1.42-1.42c-.43-.51-.9-.99-1.41-1.41l-1.42 1.42A8.962 8.962 0 0 0 12 4c-4.97 0-9 4.03-9 9s4.02 9 9 9a8.994 8.994 0 0 0 7.03-14.61zM13 14h-2V8h2v6z'/%3E%3C/svg%3E\")";

    var ctrlUiSheet = null;
    function ensureCtrlUiSheet() {
        if (ctrlUiSheet || typeof CSSStyleSheet !== "function" || !document || !document.adoptedStyleSheets) return;
        try {
            ctrlUiSheet = new CSSStyleSheet();
            ctrlUiSheet.replaceSync(
                "[aria-label='Volume Boost'], [aria-label='Sleep Timer'], .birdy-custom-icon-btn { position: relative !important; }\n" +
                "[aria-label='Volume Boost'] yt-icon, [aria-label='Volume Boost'] [idomkey='icon'], [aria-label='Volume Boost'] svg," +
                " [aria-label='Sleep Timer'] yt-icon, [aria-label='Sleep Timer'] [idomkey='icon'], [aria-label='Sleep Timer'] svg," +
                " .birdy-custom-icon-btn yt-icon, .birdy-custom-icon-btn [idomkey='icon'], .birdy-custom-icon-btn svg { opacity: 0 !important; }\n" +
                ".birdy-custom-icon-btn::before { content: ''; position: absolute; left: 50%; top: 50%; width: 38px; height: 38px;" +
                " -webkit-transform: translate(-50%, -50%); transform: translate(-50%, -50%);" +
                " background-color: #f1f1f1; pointer-events: none; z-index: 6;" +
                " -webkit-mask-size: contain; mask-size: contain; -webkit-mask-repeat: no-repeat; mask-repeat: no-repeat;" +
                " -webkit-mask-position: center; mask-position: center; }\n" +
                ".birdy-btn-focused::before { background-color: #0f0f0f !important; }\n" +
                ".birdy-boost-off::before { -webkit-mask-image: " + BOOST_OFF_SVG + "; mask-image: " + BOOST_OFF_SVG + "; }\n" +
                ".birdy-boost-on::before { -webkit-mask-image: " + BOOST_ON_SVG + "; mask-image: " + BOOST_ON_SVG + "; }\n" +
                ".birdy-sleep-off::before { -webkit-mask-image: " + SLEEP_OFF_SVG + "; mask-image: " + SLEEP_OFF_SVG + "; }\n" +
                ".birdy-sleep-on::before { -webkit-mask-image: " + SLEEP_ON_SVG + "; mask-image: " + SLEEP_ON_SVG + "; }\n" +
                ".birdy-sleep-countdown { overflow: visible !important; }\n" +
                ".birdy-sleep-countdown::after { content: attr(data-birdy-countdown); position: absolute; left: 50%; top: calc(100% + 4px);" +
                " -webkit-transform: translateX(-50%); transform: translateX(-50%);" +
                " font: 600 0.85rem Roboto, 'YouTube Sans', Arial, sans-serif; color: #f1f1f1;" +
                " background: rgba(15, 15, 15, 0.85); padding: 2px 7px; border-radius: 4px;" +
                " white-space: nowrap; pointer-events: none; z-index: 7; letter-spacing: 0.02em; }\n" +
                ".birdy-btn-focused.birdy-sleep-countdown::after { display: none !important; }"
            );
            document.adoptedStyleSheets = document.adoptedStyleSheets.concat([ctrlUiSheet]);
        } catch (e) {}
    }

    function isNodeFocused(btn) {
        if (!btn) return false;
        try {
            var ae = document.activeElement;
            if (ae && (ae === btn || (btn.contains && btn.contains(ae)))) return true;
        } catch (e) {}
        return false;
    }

    function updateControlButtonDom(ariaLabel, kind, isActive, activeText, inactiveText, countdownText) {
        if (typeof document === "undefined" || typeof document.querySelectorAll !== "function") return;
        var els = document.querySelectorAll("[aria-label='" + ariaLabel + "']");
        if (!els || !els.length) return;
        ensureCtrlUiSheet();
        var wantText = isActive ? activeText : inactiveText;
        for (var i = 0; i < els.length; i++) {
            var el = els[i];
            var btn = (el.closest && el.closest("ytlr-button, ytlr-button-renderer")) || el;
            if (btn && btn.classList) {
                btn.classList.add("birdy-custom-icon-btn");
                btn.classList.toggle("birdy-" + kind + "-on", !!isActive);
                btn.classList.toggle("birdy-" + kind + "-off", !isActive);
                btn.classList.toggle("birdy-btn-focused", isNodeFocused(btn));
                if (countdownText) {
                    btn.classList.add("birdy-sleep-countdown");
                    btn.setAttribute("data-birdy-countdown", countdownText);
                } else {
                    btn.classList.remove("birdy-sleep-countdown");
                    if (btn.removeAttribute) btn.removeAttribute("data-birdy-countdown");
                }
            }
            var textNodes = btn.querySelectorAll ? btn.querySelectorAll("yt-formatted-string, span") : [];
            for (var j = 0; j < textNodes.length; j++) {
                var n = textNodes[j];
                if (n.childElementCount === 0 && n.textContent && n.textContent.trim().length > 0) {
                    if (n.textContent.trim() !== wantText) n.textContent = wantText;
                }
            }
        }
    }

    function syncPlayerButtonStates() {
        updateControlButtonDom("Volume Boost", "boost", volumeBoostActive, "Boost", "Boost", "");
        var rem = sleepDeadline - Date.now();
        var sleepOn = sleepPresetMins > 0 && rem > 0;
        var remStr = sleepOn ? formatRemaining(rem) : "";
        updateControlButtonDom(
            "Sleep Timer",
            "sleep",
            sleepOn,
            "Sleep " + remStr,
            "Sleep",
            remStr
        );
    }

    if (typeof window !== "undefined" && typeof window.addEventListener === "function") {
        window.addEventListener("focusin", syncPlayerButtonStates, true);
        window.addEventListener("focusout", syncPlayerButtonStates, true);
        window.addEventListener("keydown", function () { setTimeout(syncPlayerButtonStates, 30); }, true);
    }

    function injectPipButton(controls) {
        var targetList = Array.isArray(controls.engagementActions) ? controls.engagementActions
            : (Array.isArray(controls.settingActions) ? controls.settingActions : null);
        if (!targetList) return;
        for (var i = 0; i < targetList.length; i++) {
            var br = targetList[i] && targetList[i].button && targetList[i].button.buttonRenderer;
            if (br && br.itemId === "BIRDY_PIP_BUTTON") return;
        }
        var pipAction = {
            setClientSettingEndpoint: {
                settingDatas: [{ clientSettingEnum: { item: "BIRDY_ENTER_PIP_REQUEST" }, boolValue: true }]
            }
        };
        targetList.push({
            type: "TRANSPORT_CONTROLS_BUTTON_TYPE_UNKNOWN",
            button: {
                buttonRenderer: {
                    itemId: "BIRDY_PIP_BUTTON",
                    icon: { iconType: "OPEN_IN_NEW" },
                    text: { runs: [{ text: "PiP" }] },
                    tooltip: "Picture-in-Picture",
                    accessibility: { label: "Picture-in-Picture" },
                    accessibilityData: { accessibilityData: { label: "Picture-in-Picture" } },
                    serviceEndpoint: pipAction,
                    command: pipAction
                }
            }
        });
    }

    function isPipElement(el) {
        var cur = el;
        while (cur && cur !== document.documentElement) {
            if (cur.getAttribute && cur.getAttribute("aria-label") === "Picture-in-Picture") return true;
            cur = cur.parentElement;
        }
        return false;
    }

    if (typeof document !== "undefined" && typeof document.addEventListener === "function") {
        document.addEventListener("click", function (e) {
            if (isPipElement(e.target)) {
                youtv.report("@enterpip");
            } else if (isBoostElement(e.target)) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                toggleVolumeBoost();
            } else if (isSleepElement(e.target)) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                cycleSleepTimer();
            }
        }, true);
        document.addEventListener("keydown", function (e) {
            var code = e.keyCode || e.which;
            if (code === 13 || code === 23) {
                var focusedPip = document.querySelector("[aria-label='Picture-in-Picture'].focused, .focused [aria-label='Picture-in-Picture']");
                if (isPipElement(document.activeElement) || focusedPip) {
                    youtv.report("@enterpip");
                    return;
                }
                var focusedBoost = document.querySelector("[aria-label='Volume Boost'].focused, .focused [aria-label='Volume Boost']");
                if (isBoostElement(document.activeElement) || focusedBoost) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    toggleVolumeBoost();
                    return;
                }
                var focusedSleep = document.querySelector("[aria-label='Sleep Timer'].focused, .focused [aria-label='Sleep Timer']");
                if (isSleepElement(document.activeElement) || focusedSleep) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    cycleSleepTimer();
                }
            }
        }, true);
    }

    function unlockSpeedButton(controls) {
        LISTS.forEach(function (list) {
            var items = controls[list];
            if (!Array.isArray(items)) return;
            for (var i = 0; i < items.length; i++) {
                var item = items[i];
                if (!item || !item.button) continue;
                var type = item.type || "";
                var br = item.button.buttonRenderer || item.button[Object.keys(item.button)[0]];
                if (!br) continue;
                if (/SPEED|PLAYBACK_RATE/i.test(type) || /SPEED|SLOW_MOTION/i.test(iconOf(item))) {
                    if (br.isDisabled) br.isDisabled = false;
                    if (br.disabledServiceEndpoint) delete br.disabledServiceEndpoint;
                }
            }
        });
    }

    var playerFeature = youtv.feature({
        id: "player",
        nameKey: "feature.player.name",
        summaryKey: "feature.player.summary",
        defaultEnabled: true,
        settings: BUTTONS.map(function (b) { return { key: b.key, titleKey: b.titleKey, default: false }; }).concat([
            { key: "related", titleKey: "player.related.title", summaryKey: "player.related.summary", default: false },
            { key: "show_pip", titleKey: "player.show_pip.title", summaryKey: "player.show_pip.summary", default: false },
            { key: "show_boost", titleKey: "player.show_boost.title", summaryKey: "player.show_boost.summary", default: false },
            { key: "show_sleep", titleKey: "player.show_sleep.title", summaryKey: "player.show_sleep.summary", default: false },
            { key: "hide_endscreen", titleKey: "player.hide_endscreen.title", summaryKey: "player.hide_endscreen.summary", default: false },
            { key: "hide_watermark", titleKey: "player.hide_watermark.title", summaryKey: "player.hide_watermark.summary", default: false }
        ]),
        onResponse: function (response, settings) {
            if (settings.get("hide_endscreen") && response.endscreen) {
                delete response.endscreen;
            }
            if (settings.get("hide_watermark") && response.annotations) {
                delete response.annotations;
            }
            applyPlayerCss(!!settings.get("related"), !!settings.get("hide_endscreen"), !!settings.get("hide_watermark"));
            var controls = response.transportControls && response.transportControls.transportControlsRenderer;
            if (!controls) return;
            var removed = filterControls(controls, settings);
            unlockSpeedButton(controls);
            if (settings.get("show_pip")) injectPipButton(controls);
            if (settings.get("show_boost")) injectBoostButton(controls);
            if (settings.get("show_sleep")) injectSleepButton(controls);
            if (removed) youtv.report("player: removed " + removed + " button(s)");
        }
    });

    // Runtime loop for Sleep Timer, CSS sync, and active button visual state
    if (typeof setInterval === "function" && typeof document !== "undefined") {
        setInterval(function () {
            if (!playerFeature) return;
            var enabled = playerFeature.enabled();
            applyPlayerCss(
                enabled && !!playerFeature.settings.get("related"),
                enabled && !!playerFeature.settings.get("hide_endscreen"),
                enabled && !!playerFeature.settings.get("hide_watermark")
            );
            syncPlayerButtonStates();
            if (sleepDeadline > 0 && Date.now() >= sleepDeadline) {
                sleepDeadline = 0;
                sleepPresetMins = 0;
                saveSleepState();
                var video = document.querySelector ? document.querySelector("video") : null;
                if (video && !video.paused) {
                    try { video.pause(); } catch (e) {}
                }
                showPlayerToast(youtv.t("player.sleep_timer.paused") || "Sleep Timer: Playback paused");
                youtv.report("player: sleep timer paused playback");
                syncPlayerButtonStates();
            }
        }, 1000);
    }

    // Background play: reload video at current position when Android recreates the video surface
    window.birdyBackgroundPlayResume = function () {
        try {
            var player = document.getElementById("movie_player") || document.querySelector(".html5-video-player");
            if (!player || typeof player.loadVideoById !== "function" || typeof player.getVideoData !== "function") {
                youtv.report("bgplay: no player to reload");
                return;
            }
            var data = player.getVideoData() || {};
            if (!data.video_id) return;
            var video = document.querySelector("video");
            var paused = !window.__birdyBackgroundActive && !!(video && video.paused);
            var start = typeof player.getCurrentTime === "function" ? player.getCurrentTime() : 0;
            var isLive = !!data.isLive;
            player.loadVideoById(isLive ? { videoId: data.video_id } : { videoId: data.video_id, startSeconds: start });
            if (paused && typeof player.pauseVideo === "function") {
                setTimeout(function () { player.pauseVideo(); }, 500);
            }
            youtv.report("bgplay: reloaded " + data.video_id + " at " + Math.round(start) + "s");
        } catch (e) {
            youtv.report("bgplay: reload failed: " + e);
        }
    };

    // Background play: keep page appearing visible/focused while active in the background
    if (typeof window !== "undefined" && !window.birdyBackgroundPlaySetActive) {
        var docProto = typeof Document !== "undefined" ? Document.prototype : null;
        var origVis = {};
        if (docProto) ["visibilityState", "hidden", "webkitVisibilityState", "webkitHidden"].forEach(function (name) {
            var d = Object.getOwnPropertyDescriptor(docProto, name);
            if (!d || !d.get) return;
            origVis[name] = d.get;
            try {
                Object.defineProperty(document, name, {
                    configurable: true,
                    get: function () {
                        if (window.__birdyBackgroundActive) return /State$/.test(name) ? "visible" : false;
                        return origVis[name].call(document);
                    }
                });
            } catch (e) {}
        });
        ["visibilitychange", "webkitvisibilitychange", "blur", "pagehide", "freeze"].forEach(function (type) {
            var block = function (e) { if (window.__birdyBackgroundActive) e.stopImmediatePropagation(); };
            try {
                document.addEventListener(type, block, true);
                window.addEventListener(type, block, true);
            } catch (e) {}
        });
        window.birdyBackgroundPlaySetActive = function (active) {
            window.__birdyBackgroundActive = !!active;
        };
    }

    var BG_PLAY_KEY = "yt.leanback.default::YOUTV_VIDEO_BACKGROUND_PLAY";
    var SEEK_STEP_KEY = "yt.leanback.default::YOUTV_VIDEO_SEEK_STEP";

    function readSeekStepSeconds() {
        try {
            var raw = localStorage.getItem(SEEK_STEP_KEY);
            if (!raw) return 0;
            var p = JSON.parse(raw);
            var val = typeof p === "string" ? p : (p && typeof p.data === "string" ? p.data : "");
            if (!val || val === "default") return 0;
            var n = parseInt(val, 10);
            return (n > 0 && n <= 120) ? n : 0;
        } catch (e) { return 0; }
    }

    function formatSeekTimestamp(sec) {
        var s = Math.max(0, Math.floor(sec));
        var h = Math.floor(s / 3600);
        var m = Math.floor((s % 3600) / 60);
        var r = s % 60;
        var mm = (h > 0 && m < 10) ? ("0" + m) : String(m);
        var ss = r < 10 ? ("0" + r) : String(r);
        return h > 0 ? (h + ":" + mm + ":" + ss) : (mm + ":" + ss);
    }

    function shouldInterceptSeek() {
        if (typeof document === "undefined") return false;
        if (document.querySelector(".birdy-yt-screen.show, .birdy-yt-dropdown-backdrop, .birdy-speed-backdrop")) return false;
        var hash = (typeof location !== "undefined" && location.hash) ? location.hash : "";
        if (/^#\/(shorts|browse|search|settings)/i.test(hash)) return false;
        var active = document.activeElement;
        if (active && active.closest) {
            if (active.closest("[idomkey='progress-bar'], [idomkey='slider'], ytlr-progress-bar, ytlr-scrubber")) {
                return true;
            }
            if (active.closest(
                "ytlr-transport-controls, ytlr-button, ytlr-toggle-button-renderer, [role='button'], " +
                "[role='menuitem'], [role='dialog'], ytlr-overlay-panel, ytlr-popup-container, " +
                "ytlr-pivot, ytlr-shelf-renderer, ytlr-watch-metadata, ytlr-guide, ytlr-tile-renderer, input, textarea"
            )) {
                return false;
            }
        }
        var tag = active && active.tagName ? active.tagName.toUpperCase() : "";
        if (!active || tag === "BODY" || tag === "HTML" || tag === "VIDEO" ||
            tag === "YTLR-WATCH-DEFAULT" || tag === "YTLR-PLAYER-OVERLAY" ||
            (active.id && active.id === "movie_player")) {
            return true;
        }
        return false;
    }

    if (typeof window !== "undefined" && !window.__birdySeekStepBound && typeof document !== "undefined" && typeof document.addEventListener === "function") {
        window.__birdySeekStepBound = true;
        document.addEventListener("keydown", function (e) {
            var code = e.keyCode || e.which;
            if (code !== 37 && code !== 39) return;
            var step = readSeekStepSeconds();
            if (!step) return;
            if (!shouldInterceptSeek()) return;
            var video = document.querySelector("video");
            if (!video || !isFinite(video.duration) || video.duration <= 0) return;
            var player = document.getElementById("movie_player") || document.querySelector(".html5-video-player");
            var dir = code === 39 ? 1 : -1;
            var current = (player && typeof player.getCurrentTime === "function") ? player.getCurrentTime() : video.currentTime;
            var target = Math.max(0, Math.min(video.duration, current + dir * step));
            if (e.preventDefault) e.preventDefault();
            if (e.stopPropagation) e.stopPropagation();
            if (e.stopImmediatePropagation) e.stopImmediatePropagation();
            try {
                if (player && typeof player.seekTo === "function") player.seekTo(target, true);
                else video.currentTime = target;
            } catch (err) {
                try { video.currentTime = target; } catch (e2) {}
            }
            showPlayerToast((dir > 0 ? "+" : "-") + step + "s  (" + formatSeekTimestamp(target) + ")");
        }, true);
    }
    var backgroundPlayReported = null;
    function readBgPlayEnabled() {
        try {
            var raw = localStorage.getItem(BG_PLAY_KEY);
            if (!raw) return false;
            var p = JSON.parse(raw);
            return p === true || (p && p.data === true);
        } catch (e) { return false; }
    }
    function syncBgPlaySetting() {
        var bgOn = readBgPlayEnabled();
        if (bgOn !== backgroundPlayReported) {
            backgroundPlayReported = bgOn;
            youtv.report("@bgplay " + (bgOn ? "1" : "0"));
        }
    }
    if (typeof window !== "undefined" && !window.__birdyBackgroundPlayTimer && typeof setInterval === "function") {
        syncBgPlaySetting();
        window.__birdyBackgroundPlayTimer = setInterval(syncBgPlaySetting, 1000);
    }
})();
