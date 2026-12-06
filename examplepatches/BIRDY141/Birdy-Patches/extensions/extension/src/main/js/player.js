// Player: hide buttons of the playback screen and the related videos row.
// The /next response (7.32.300) has transportControls.transportControlsRenderer with three lists:
// promotedActions, engagementActions and settingActions; each item is
// { type: "TRANSPORT_CONTROLS_BUTTON_TYPE_...", button: { <type>Renderer } }.
// Buttons are matched by that type (language independent), with the icon as a fallback.
(function () {
    if (!window.youtv) return;
    if (window._birdyPlayerInstalled) return;
    window._birdyPlayerInstalled = true;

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
        if (typeof document === "undefined") return;
        var player = document.getElementById("movie_player") || document.querySelector(".html5-video-player");
        var mount = player || document.body || document.documentElement;
        if (!mount) return;
        if (!toastEl) {
            toastEl = document.createElement("div");
            toastEl.className = "birdy-player-toast";
            if (toastEl.style) {
                toastEl.style.display = "inline-flex";
                toastEl.style.alignItems = "center";
                toastEl.style.justifyContent = "center";
                toastEl.style.padding = "0.7rem 1.6rem";
                toastEl.style.borderRadius = "9999px";
                toastEl.style.background = "rgba(15, 15, 15, 0.62)";
                toastEl.style.backdropFilter = "blur(10px)";
                toastEl.style.webkitBackdropFilter = "blur(10px)";
                toastEl.style.border = "1px solid rgba(255, 255, 255, 0.18)";
                toastEl.style.color = "#ffffff";
                toastEl.style.font = "500 1.4rem Roboto, 'YouTube Sans', Arial, sans-serif";
                toastEl.style.boxShadow = "0 4px 16px rgba(0, 0, 0, 0.45)";
                toastEl.style.pointerEvents = "none";
                toastEl.style.transition = "opacity 220ms ease, transform 220ms ease";
            }
        }
        if (toastEl.parentNode !== mount) {
            mount.appendChild(toastEl);
        }
        if (toastEl.style) {
            if (player) {
                toastEl.style.position = "absolute";
                toastEl.style.right = "3.5%";
                toastEl.style.bottom = "18%";
                toastEl.style.top = "auto";
                toastEl.style.left = "auto";
                toastEl.style.zIndex = "65";
            } else {
                toastEl.style.position = "fixed";
                toastEl.style.right = "4.5rem";
                toastEl.style.bottom = "9.5rem";
                toastEl.style.top = "auto";
                toastEl.style.left = "auto";
                toastEl.style.zIndex = "2147483647";
            }
        }
        toastEl.textContent = text;
        if (toastEl.style) {
            toastEl.style.opacity = "1";
            toastEl.style.transform = "translateY(0)";
        }
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function () {
            if (toastEl && toastEl.style) {
                toastEl.style.opacity = "0";
                toastEl.style.transform = "translateY(0.6rem)";
            }
        }, 1800);
    }
    if (typeof window !== "undefined") window.birdyShowPlayerToast = showPlayerToast;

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
    var DIM_OFF_SVG = "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='none' stroke='black' stroke-width='2' stroke-linejoin='round' d='M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z'/%3E%3C/svg%3E\")";
    var DIM_ON_SVG = "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='black' d='M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z'/%3E%3C/svg%3E\")";
    var QUEUE_OFF_SVG = "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='black' d='M3 6h14v2H3V6zm0 5h14v2H3v-2zm0 5h10v2H3v-2zm13 0v6l5-3-5-3z'/%3E%3C/svg%3E\")";
    var QUEUE_ON_SVG = "url(\"data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath fill='black' d='M3 6h14v2H3V6zm0 5h14v2H3v-2zm0 5h10v2H3v-2zm13-1v7l6-3.5L16 15z'/%3E%3C/svg%3E\")";

    // ---- Screen Dimming (App-wide Overlay + Player Toggle Button + Player Settings Menu Drawer)
    var DIM_LEVELS = [0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100];
    var DIM_SESSION_LVL_KEY = "birdy_dim_session_level";
    var DIM_SESSION_ACT_KEY = "birdy_dim_session_active";
    var sessionDimLevel = 50;
    var dimActive = false;
    try {
        if (typeof sessionStorage !== "undefined") {
            var sl = parseInt(sessionStorage.getItem(DIM_SESSION_LVL_KEY), 10);
            if (sl >= 10 && sl <= 100) sessionDimLevel = sl;
            if (sessionStorage.getItem(DIM_SESSION_ACT_KEY) === "1") dimActive = true;
        }
    } catch (e) {}
    function saveDimSession() {
        try {
            if (typeof sessionStorage !== "undefined") {
                sessionStorage.setItem(DIM_SESSION_LVL_KEY, String(sessionDimLevel));
                sessionStorage.setItem(DIM_SESSION_ACT_KEY, dimActive ? "1" : "0");
            }
        } catch (e) {}
    }
    var dimOverlayEl = null;
    var dimDrawerBackdrop = null;
    var dimDrawerItems = [];
    var dimDrawerFocusIdx = 0;

    function applyDimOverlay() {
        if (typeof document === "undefined") return;
        var root = document.body || document.documentElement;
        if (!root) return;
        if (!dimOverlayEl || !dimOverlayEl.parentNode) {
            dimOverlayEl = document.getElementById("birdy-screen-dim-overlay");
            if (!dimOverlayEl) {
                dimOverlayEl = document.createElement("div");
                dimOverlayEl.id = "birdy-screen-dim-overlay";
                dimOverlayEl.style.cssText =
                    "position:fixed;left:0;top:0;width:100vw;height:100vh;" +
                    "background:#000000;pointer-events:none;z-index:2147483640;" +
                    "opacity:0;display:none;transition:opacity 0.18s ease-out;";
                root.appendChild(dimOverlayEl);
            }
        }
        if (dimActive && sessionDimLevel > 0) {
            dimOverlayEl.style.display = "block";
            dimOverlayEl.style.opacity = String(Math.max(0, Math.min(1, sessionDimLevel / 100)));
        } else {
            dimOverlayEl.style.opacity = "0";
            dimOverlayEl.style.display = "none";
        }
    }

    var lastDimToggleAt = 0;
    function toggleScreenDim() {
        var now = Date.now();
        if (now - lastDimToggleAt < 250) return;
        lastDimToggleAt = now;
        dimActive = !dimActive;
        saveDimSession();
        applyDimOverlay();
        if (dimActive) {
            showPlayerToast((youtv.t("player.dim.on_toast") || "Screen Dimming: {percent}%").replace("{percent}", String(sessionDimLevel)));
            youtv.report("player: screen dim ON (" + sessionDimLevel + "%)");
        } else {
            showPlayerToast(youtv.t("player.dim.off_toast") || "Screen Dimming: Off");
            youtv.report("player: screen dim OFF");
        }
        syncPlayerButtonStates();
        updateControlButtonDom(
            "Mini Player",
            "mini",
            !!(window.birdyMiniplayer && typeof window.birdyMiniplayer.isActive === "function" && window.birdyMiniplayer.isActive()),
            "Mini",
            "Mini",
            ""
        );
        syncDimInsideSettingsMenu();
    }

    function setScreenDimLevel(pct) {
        if (pct > 0) {
            sessionDimLevel = pct;
            dimActive = true;
            showPlayerToast((youtv.t("player.dim.on_toast") || "Screen Dimming: {percent}%").replace("{percent}", String(pct)));
            youtv.report("player: screen dim set to " + pct + "%");
        } else {
            dimActive = false;
            showPlayerToast(youtv.t("player.dim.off_toast") || "Screen Dimming: Off");
            youtv.report("player: screen dim set to Off");
        }
        saveDimSession();
        applyDimOverlay();
        syncPlayerButtonStates();
        updateControlButtonDom(
            "Mini Player",
            "mini",
            !!(window.birdyMiniplayer && typeof window.birdyMiniplayer.isActive === "function" && window.birdyMiniplayer.isActive()),
            "Mini",
            "Mini",
            ""
        );
        syncDimInsideSettingsMenu();
    }

    function closeDimDrawer() {
        if (!dimDrawerBackdrop) return;
        try {
            if (dimDrawerBackdrop.parentNode) dimDrawerBackdrop.parentNode.removeChild(dimDrawerBackdrop);
        } catch (e) {}
        dimDrawerBackdrop = null;
        dimDrawerItems = [];
    }

    function updateDimDrawerFocus(newIdx) {
        if (!dimDrawerItems.length) return;
        dimDrawerFocusIdx = Math.max(0, Math.min(dimDrawerItems.length - 1, newIdx));
        for (var i = 0; i < dimDrawerItems.length; i++) {
            var item = dimDrawerItems[i];
            var isFoc = i === dimDrawerFocusIdx;
            item.style.background = isFoc ? "#ffffff" : "rgba(255,255,255,0.08)";
            item.style.color = isFoc ? "#0f0f0f" : "#f1f1f1";
            item.style.fontWeight = isFoc ? "700" : "500";
        }
        var target = dimDrawerItems[dimDrawerFocusIdx];
        if (target && typeof target.scrollIntoView === "function") {
            try { target.scrollIntoView({ block: "nearest", behavior: "smooth" }); } catch (e) {}
        }
    }

    function openDimDrawer() {
        if (typeof document === "undefined") return;
        closeDimDrawer();
        var root = document.body || document.documentElement;
        if (!root) return;

        var backdrop = document.createElement("div");
        backdrop.id = "birdy-dim-drawer-backdrop";
        backdrop.className = "birdy-dim-backdrop";
        backdrop.style.cssText =
            "position:fixed;inset:0;z-index:2147483647;background:rgba(0,0,0,0.45);" +
            "display:flex;justify-content:flex-end;align-items:stretch;";

        var drawer = document.createElement("div");
        drawer.id = "birdy-dim-drawer";
        drawer.style.cssText =
            "width:520px;max-width:46vw;height:100vh;background:#161616;" +
            "box-shadow:-12px 0 40px rgba(0,0,0,0.85);padding:44px 36px;" +
            "box-sizing:border-box;display:flex;flex-direction:column;gap:20px;" +
            "font-family:Roboto,'YouTube Sans',Arial,sans-serif;";

        var title = document.createElement("div");
        title.textContent = youtv.t("player.dim.menu_title") || "Screen Dimming";
        title.style.cssText = "font-size:32px;font-weight:700;color:#ffffff;padding:0 8px 8px;flex-shrink:0;";
        drawer.appendChild(title);

        var list = document.createElement("div");
        list.style.cssText = "flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:10px;padding-right:4px;";
        drawer.appendChild(list);

        var currentVal = dimActive ? sessionDimLevel : 0;
        dimDrawerItems = [];
        dimDrawerFocusIdx = 0;

        for (var i = 0; i < DIM_LEVELS.length; i++) {
            (function (pct, idx) {
                var row = document.createElement("div");
                row.style.cssText =
                    "display:flex;align-items:center;justify-content:space-between;" +
                    "min-height:76px;padding:0 28px;border-radius:18px;font-size:26px;" +
                    "background:rgba(255,255,255,0.08);color:#f1f1f1;cursor:pointer;flex-shrink:0;" +
                    "transition:background 0.12s,color 0.12s;box-sizing:border-box;";
                var lbl = document.createElement("span");
                lbl.textContent = pct === 0 ? (youtv.t("player.dim.off_label") || "Off") : (pct + "%");
                row.appendChild(lbl);
                if (pct === currentVal) {
                    var chk = document.createElement("span");
                    chk.textContent = "✓";
                    chk.style.cssText = "font-size:26px;font-weight:700;";
                    row.appendChild(chk);
                    dimDrawerFocusIdx = idx;
                }
                row.addEventListener("click", function (ev) {
                    if (ev.preventDefault) ev.preventDefault();
                    if (ev.stopPropagation) ev.stopPropagation();
                    setScreenDimLevel(pct);
                    closeDimDrawer();
                });
                list.appendChild(row);
                dimDrawerItems.push(row);
            })(DIM_LEVELS[i], i);
        }

        backdrop.appendChild(drawer);
        root.appendChild(backdrop);
        dimDrawerBackdrop = backdrop;
        updateDimDrawerFocus(dimDrawerFocusIdx);
    }

    function injectDimToggleButton(controls) {
        var targetList = Array.isArray(controls.engagementActions) ? controls.engagementActions
            : (Array.isArray(controls.settingActions) ? controls.settingActions : null);
        if (!targetList) return;
        for (var i = 0; i < targetList.length; i++) {
            var br = targetList[i] && targetList[i].button && targetList[i].button.buttonRenderer;
            if (br && br.itemId === "BIRDY_DIM_BUTTON") return;
        }
        targetList.push({
            type: "TRANSPORT_CONTROLS_BUTTON_TYPE_UNKNOWN",
            button: {
                buttonRenderer: {
                    itemId: "BIRDY_DIM_BUTTON",
                    icon: { iconType: "HISTORY" },
                    text: { runs: [{ text: "Dim" }] },
                    tooltip: "Screen Dimming Toggle",
                    accessibility: { label: "Screen Dimming Toggle" },
                    accessibilityData: { accessibilityData: { label: "Screen Dimming Toggle" } }
                }
            }
        });
    }

    var dimSettingsRowFocused = false;
    var dimSettingsLastNativeBtn = null;
    var dimSettingsMissCount = 0;

    function isPlayerSettingsMenuPanel(panel) {
        if (!panel || !panel.textContent) return false;
        if (panel.closest && panel.closest("#birdytv-settings-hub, #birdy-dim-drawer, #birdy-custom-speed-drawer")) return false;
        var txt = panel.textContent;
        if (txt.length > 2500) return false;
        var hits = 0;
        if (/(Quality|Calidad|Qualit[eé]|الجودة)/i.test(txt)) hits++;
        if (/(Captions|Subtitles|Subt[ií]tulos|Sous-titres|الترجمة)/i.test(txt)) hits++;
        if (/(Speed|Playback speed|Velocidad|Vitesse|السرعة)/i.test(txt)) hits++;
        if (/(Audio|Pista de audio|Piste audio|الصوت)/i.test(txt)) hits++;
        if (/(Stats for nerds|Estad[ií]sticas|Statistiques|إحصاءات)/i.test(txt)) hits++;
        return hits >= 2;
    }

    function findCommonAncestor(a, b) {
        var anc = [];
        var cur = a;
        while (cur && cur !== document.body) {
            anc.push(cur);
            cur = cur.parentElement;
        }
        cur = b;
        while (cur && cur !== document.body) {
            if (anc.indexOf(cur) !== -1) return cur;
            cur = cur.parentElement;
        }
        return null;
    }

    function directChildOf(parent, node) {
        var cur = node;
        while (cur && cur.parentElement && cur.parentElement !== parent) {
            cur = cur.parentElement;
        }
        return (cur && cur.parentElement === parent) ? cur : node;
    }

    function createDimSvg(pathD, size) {
        var ns = "http://www.w3.org/2000/svg";
        var svg = document.createElementNS(ns, "svg");
        svg.setAttribute("viewBox", "0 0 24 24");
        svg.setAttribute("width", String(size));
        svg.setAttribute("height", String(size));
        svg.style.flexShrink = "0";
        var path = document.createElementNS(ns, "path");
        path.setAttribute("d", pathD);
        path.setAttribute("fill", "none");
        path.setAttribute("stroke", "currentColor");
        path.setAttribute("stroke-width", "2");
        path.setAttribute("stroke-linecap", "round");
        path.setAttribute("stroke-linejoin", "round");
        svg.appendChild(path);
        return svg;
    }

    function updateDimSettingsRowVisual() {
        var row = typeof document !== "undefined" ? document.getElementById("birdy-dim-settings-row") : null;
        if (!row) {
            dimSettingsRowFocused = false;
            return;
        }
        var sub = row.querySelector("[data-birdy-dim-sub]");
        if (sub) {
            sub.textContent = dimActive ? (sessionDimLevel + "%") : (youtv.t("player.dim.off_label") || "Off");
        }
        row.style.background = dimSettingsRowFocused ? "#ffffff" : "rgba(255,255,255,0.1)";
        row.style.color = dimSettingsRowFocused ? "#0f0f0f" : "#f1f1f1";
        if (sub) sub.style.color = dimSettingsRowFocused ? "#383838" : "rgba(255,255,255,0.65)";
    }

    function injectDimMenuItem(controls) {
        var targetList = controls && Array.isArray(controls.settingActions) ? controls.settingActions : null;
        if (!targetList) return;
        for (var i = 0; i < targetList.length; i++) {
            var br = targetList[i] && targetList[i].button && targetList[i].button.buttonRenderer;
            if (br && br.itemId === "BIRDY_DIM_MENU") return;
        }
        var label = youtv.t("player.dim.menu_title") || "Screen Dimming";
        targetList.push({
            type: "TRANSPORT_CONTROLS_BUTTON_TYPE_STATS_FOR_NERDS",
            button: {
                buttonRenderer: {
                    itemId: "BIRDY_DIM_MENU",
                    icon: { iconType: "DARK_MODE" },
                    text: { runs: [{ text: label }] },
                    tooltip: label,
                    accessibility: { label: "Screen Dimming Menu" },
                    accessibilityData: { accessibilityData: { label: "Screen Dimming Menu" } }
                }
            }
        });
        youtv.report("dim: injected native settingActions item (STATS_FOR_NERDS slot)");
    }

    function syncDimInsideSettingsMenu() {
        if (typeof document === "undefined") return;
        if (!document.querySelector("ytlr-overlay-panel, ytlr-dialog-renderer, [role='dialog'], [aria-label='Screen Dimming Menu']")) return;
        ensureCtrlUiSheet();
        var label = (youtv.t("player.dim.menu_title") || "Screen Dimming").toLowerCase();
        var valText = (dimActive ? (sessionDimLevel + "%") : (youtv.t("player.dim.off_label") || "Off")) + "  ›";
        var btns = document.querySelectorAll("ytlr-button, ytlr-button-renderer, ytlr-menu-item-renderer, [aria-label='Screen Dimming Menu']");
        for (var i = 0; i < btns.length; i++) {
            var b = btns[i];
            if (!b || (b.closest && b.closest("#birdytv-settings-hub, #birdy-dim-drawer, ytlr-transport-controls"))) continue;
            var txt = (b.textContent || "").trim().toLowerCase();
            if ((b.getAttribute && b.getAttribute("aria-label") === "Screen Dimming Menu") ||
                (txt && txt.length < 60 && (txt === label || txt.indexOf(label) === 0 || txt.indexOf("screen dimming") === 0))) {
                if (b.classList) {
                    b.classList.add("birdy-dim-menu-row");
                    b.classList.toggle("birdy-dim-menu-on", !!dimActive);
                    b.classList.toggle("birdy-dim-menu-focused", isNodeFocused(b) || b.classList.contains("focused"));
                }
                b.setAttribute("data-birdy-dim-val", valText);
            }
        }
    }

    function isDimToggleElement(el) {
        var cur = el;
        while (cur && cur !== document.documentElement) {
            if (cur.getAttribute && cur.getAttribute("aria-label") === "Screen Dimming Toggle") return true;
            cur = cur.parentElement;
        }
        return false;
    }

    function isDimMenuElement(el) {
        if (!el) return false;
        if (el.closest && el.closest("#birdytv-settings-hub, #birdy-dim-drawer, #birdy-custom-speed-drawer")) return false;
        var label = (youtv.t("player.dim.menu_title") || "Screen Dimming").toLowerCase();
        var cur = el;
        while (cur && cur !== document.documentElement) {
            if (cur.getAttribute && cur.getAttribute("aria-label") === "Screen Dimming Menu") return true;
            var txt = cur.textContent ? cur.textContent.trim().toLowerCase() : "";
            if (txt && txt.length < 60 && (txt === label || txt.indexOf(label) === 0 || txt.indexOf("screen dimming") === 0)) {
                return true;
            }
            cur = cur.parentElement;
        }
        return false;
    }

    function injectQueueButton(controls) {
        var targetList = Array.isArray(controls.engagementActions) ? controls.engagementActions
            : (Array.isArray(controls.settingActions) ? controls.settingActions : null);
        if (!targetList) return;
        for (var i = 0; i < targetList.length; i++) {
            var br = targetList[i] && targetList[i].button && targetList[i].button.buttonRenderer;
            if (br && br.itemId === "BIRDY_QUEUE_BUTTON") return;
        }
        targetList.push({
            type: "TRANSPORT_CONTROLS_BUTTON_TYPE_UNKNOWN",
            button: {
                buttonRenderer: {
                    itemId: "BIRDY_QUEUE_BUTTON",
                    icon: { iconType: "HISTORY" },
                    text: { runs: [{ text: "Queue" }] },
                    tooltip: "Video Queue",
                    accessibility: { label: "Video Queue" },
                    accessibilityData: { accessibilityData: { label: "Video Queue" } }
                }
            }
        });
    }

    function isQueueElement(el) {
        var cur = el;
        while (cur && cur !== document.documentElement) {
            if (cur.getAttribute && cur.getAttribute("aria-label") === "Video Queue") return true;
            cur = cur.parentElement;
        }
        return false;
    }

    var ctrlUiSheet = null;
    function ensureCtrlUiSheet() {
        if (ctrlUiSheet || typeof CSSStyleSheet !== "function" || !document || !document.adoptedStyleSheets) return;
        try {
            ctrlUiSheet = new CSSStyleSheet();
            ctrlUiSheet.replaceSync(
                "[aria-label='Volume Boost'], [aria-label='Sleep Timer'], [aria-label='Screen Dimming Toggle'], [aria-label='Screen Dimming Menu'], [aria-label='Video Queue'], .birdy-custom-icon-btn { position: relative !important; }\n" +
                "[aria-label='Volume Boost'] yt-icon, [aria-label='Volume Boost'] [idomkey='icon'], [aria-label='Volume Boost'] svg," +
                " [aria-label='Sleep Timer'] yt-icon, [aria-label='Sleep Timer'] [idomkey='icon'], [aria-label='Sleep Timer'] svg," +
                " [aria-label='Screen Dimming Toggle'] yt-icon, [aria-label='Screen Dimming Toggle'] [idomkey='icon'], [aria-label='Screen Dimming Toggle'] svg," +
                " [aria-label='Screen Dimming Menu'] yt-icon, [aria-label='Screen Dimming Menu'] [idomkey='icon'], [aria-label='Screen Dimming Menu'] svg," +
                " [aria-label='Video Queue'] yt-icon, [aria-label='Video Queue'] [idomkey='icon'], [aria-label='Video Queue'] svg," +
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
                ".birdy-dim-off::before { -webkit-mask-image: " + DIM_OFF_SVG + "; mask-image: " + DIM_OFF_SVG + "; }\n" +
                ".birdy-dim-on::before { -webkit-mask-image: " + DIM_ON_SVG + "; mask-image: " + DIM_ON_SVG + "; }\n" +
                ".birdy-queue-off::before { -webkit-mask-image: " + QUEUE_OFF_SVG + "; mask-image: " + QUEUE_OFF_SVG + "; }\n" +
                ".birdy-queue-on::before { -webkit-mask-image: " + QUEUE_ON_SVG + "; mask-image: " + QUEUE_ON_SVG + "; }\n" +
                ".birdy-sleep-countdown { overflow: visible !important; }\n" +
                ".birdy-sleep-countdown::after { content: attr(data-birdy-countdown); position: absolute; left: 50%; top: calc(100% + 4px);" +
                " -webkit-transform: translateX(-50%); transform: translateX(-50%);" +
                " font: 600 0.85rem Roboto, 'YouTube Sans', Arial, sans-serif; color: #f1f1f1;" +
                " background: rgba(15, 15, 15, 0.62); padding: 2px 7px; border-radius: 9999px;" +
                " white-space: nowrap; pointer-events: none; z-index: 7; letter-spacing: 0.02em; }\n" +
                ".birdy-btn-focused.birdy-sleep-countdown::after { display: none !important; }\n" +
                "[aria-label='Screen Dimming Menu'], .birdy-dim-menu-row { position: relative !important; }\n" +
                "[aria-label='Screen Dimming Menu'] yt-icon, [aria-label='Screen Dimming Menu'] [idomkey='icon'], [aria-label='Screen Dimming Menu'] svg," +
                " [aria-label='Screen Dimming Menu'] [idomkey='checkbox'], [aria-label='Screen Dimming Menu'] ytlr-checkbox," +
                " [aria-label='Screen Dimming Menu'] [class*='checkbox'], [aria-label='Screen Dimming Menu'] [class*='toggle'], [aria-label='Screen Dimming Menu'] [class*='icon']," +
                " .birdy-dim-menu-row yt-icon, .birdy-dim-menu-row [idomkey='icon'], .birdy-dim-menu-row svg," +
                " .birdy-dim-menu-row [idomkey='checkbox'], .birdy-dim-menu-row ytlr-checkbox," +
                " .birdy-dim-menu-row [class*='checkbox'], .birdy-dim-menu-row [class*='toggle'], .birdy-dim-menu-row [class*='icon'] { opacity: 0 !important; visibility: hidden !important; }\n" +
                "[aria-label='Screen Dimming Menu']::before, .birdy-dim-menu-row::before { content: ''; position: absolute; left: 26px; top: 50%; width: 32px; height: 32px;" +
                " -webkit-transform: translateY(-50%); transform: translateY(-50%);" +
                " background-color: #f1f1f1; pointer-events: none; z-index: 8;" +
                " -webkit-mask-image: " + DIM_OFF_SVG + "; mask-image: " + DIM_OFF_SVG + ";" +
                " -webkit-mask-size: contain; mask-size: contain; -webkit-mask-repeat: no-repeat; mask-repeat: no-repeat;" +
                " -webkit-mask-position: center; mask-position: center; }\n" +
                "[aria-label='Screen Dimming Menu'].birdy-dim-menu-on::before, .birdy-dim-menu-row.birdy-dim-menu-on::before { -webkit-mask-image: " + DIM_ON_SVG + "; mask-image: " + DIM_ON_SVG + "; }\n" +
                "[aria-label='Screen Dimming Menu'].focused::before, [aria-label='Screen Dimming Menu']:focus::before, .birdy-dim-menu-row.birdy-dim-menu-focused::before, .birdy-dim-menu-row.focused::before { background-color: #0f0f0f !important; }\n" +
                "[aria-label='Screen Dimming Menu']::after, .birdy-dim-menu-row::after { content: attr(data-birdy-dim-val); position: absolute; right: 28px; top: 50%;" +
                " -webkit-transform: translateY(-50%); transform: translateY(-50%);" +
                " font: 500 22px Roboto, 'YouTube Sans', Arial, sans-serif; color: rgba(255, 255, 255, 0.72);" +
                " pointer-events: none; z-index: 8; white-space: nowrap; }\n" +
                "[aria-label='Screen Dimming Menu'].focused::after, [aria-label='Screen Dimming Menu']:focus::after, .birdy-dim-menu-row.birdy-dim-menu-focused::after, .birdy-dim-menu-row.focused::after { color: #0f0f0f !important; }"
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
        updateControlButtonDom(
            "Screen Dimming Toggle",
            "dim",
            dimActive,
            "Dim",
            "Dim",
            ""
        );
        var qCount = (window.birdyQueue && typeof window.birdyQueue.count === "function") ? window.birdyQueue.count() : 0;
        updateControlButtonDom(
            "Video Queue",
            "queue",
            qCount > 0,
            qCount > 0 ? ("Queue (" + qCount + ")") : "Queue",
            "Queue",
            qCount > 0 ? String(qCount) : ""
        );
        syncDimInsideSettingsMenu();
    }
    if (typeof window !== "undefined") window.birdySyncQueueButton = syncPlayerButtonStates;

    var lastHorizontalArrow = 39;
    if (typeof window !== "undefined" && typeof window.addEventListener === "function") {
        window.addEventListener("focusin", syncPlayerButtonStates, true);
        window.addEventListener("focusout", syncPlayerButtonStates, true);
        window.addEventListener("keydown", function (ev) {
            var kc = ev && (ev.keyCode || ev.which);
            if (kc === 37 || kc === 39) lastHorizontalArrow = kc;
            setTimeout(syncPlayerButtonStates, 30);
            setTimeout(syncDimInsideSettingsMenu, 120);
        }, true);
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
            } else if (isDimToggleElement(e.target)) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                toggleScreenDim();
            } else if (isDimMenuElement(e.target)) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                openDimDrawer();
            } else if (isQueueElement(e.target)) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                if (window.birdyQueue && typeof window.birdyQueue.openDrawer === "function") window.birdyQueue.openDrawer();
            }
        }, true);
        document.addEventListener("keydown", function (e) {
            var code = e.keyCode || e.which;
            if (document.getElementById("birdy-queue-drawer-backdrop")) return;
            if (dimDrawerBackdrop) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                if (code === 38) {
                    updateDimDrawerFocus(dimDrawerFocusIdx - 1);
                } else if (code === 40) {
                    updateDimDrawerFocus(dimDrawerFocusIdx + 1);
                } else if (code === 13 || code === 23 || code === 66) {
                    setScreenDimLevel(DIM_LEVELS[dimDrawerFocusIdx]);
                    closeDimDrawer();
                } else if (code === 27 || code === 8 || code === 4 || code === 37) {
                    closeDimDrawer();
                }
                return;
            }
            var dimSettingsRow = document.getElementById("birdy-dim-settings-row");
            if (dimSettingsRow) {
                if (dimSettingsRowFocused) {
                    if (code === 38) {
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopPropagation) e.stopPropagation();
                        dimSettingsRowFocused = false;
                        updateDimSettingsRowVisual();
                        if (dimSettingsLastNativeBtn && typeof dimSettingsLastNativeBtn.focus === "function") {
                            try { dimSettingsLastNativeBtn.focus(); } catch (err) {}
                        }
                        return;
                    } else if (code === 13 || code === 23 || code === 66) {
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopPropagation) e.stopPropagation();
                        openDimDrawer();
                        return;
                    } else if (code === 27 || code === 8 || code === 4 || code === 37) {
                        dimSettingsRowFocused = false;
                        if (dimSettingsRow.parentNode) dimSettingsRow.parentNode.removeChild(dimSettingsRow);
                    } else if (code === 40) {
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopPropagation) e.stopPropagation();
                        return;
                    }
                } else if (code === 27 || code === 8 || code === 4) {
                    dimSettingsRowFocused = false;
                    if (dimSettingsRow.parentNode) dimSettingsRow.parentNode.removeChild(dimSettingsRow);
                } else if (code === 40 && dimSettingsLastNativeBtn) {
                    var ae = document.activeElement;
                    var isOnLast = (ae && (ae === dimSettingsLastNativeBtn || (dimSettingsLastNativeBtn.contains && dimSettingsLastNativeBtn.contains(ae)))) ||
                        (dimSettingsLastNativeBtn.classList && dimSettingsLastNativeBtn.classList.contains("focused")) ||
                        !!(dimSettingsLastNativeBtn.querySelector && dimSettingsLastNativeBtn.querySelector(".focused, [focused], [aria-selected='true']"));
                    if (isOnLast) {
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopPropagation) e.stopPropagation();
                        if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                        dimSettingsRowFocused = true;
                        updateDimSettingsRowVisual();
                        return;
                    }
                }
            }
            if (code === 13 || code === 23 || code === 66) {
                var allFoc = document.querySelectorAll(".focused, [focused], [aria-selected='true']");
                var focEl = allFoc && allFoc.length ? allFoc[allFoc.length - 1] : null;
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
                    return;
                }
                var focusedDimToggle = document.querySelector("[aria-label='Screen Dimming Toggle'].focused, .focused [aria-label='Screen Dimming Toggle']");
                if (isDimToggleElement(document.activeElement) || focusedDimToggle) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    toggleScreenDim();
                    return;
                }
                var focusedQueue = document.querySelector("[aria-label='Video Queue'].focused, .focused [aria-label='Video Queue']");
                if (isQueueElement(document.activeElement) || focusedQueue) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                    if (window.birdyQueue && typeof window.birdyQueue.openDrawer === "function") window.birdyQueue.openDrawer();
                    return;
                }
                var focusedDimMenu = document.querySelector("[aria-label='Screen Dimming Menu'].focused, .focused [aria-label='Screen Dimming Menu'], .birdy-dim-menu-row.focused, .birdy-dim-menu-row[focused], .birdy-dim-menu-row.birdy-dim-menu-focused");
                var anyFocDimMenu = false;
                if (allFoc && allFoc.length) {
                    for (var dfi = 0; dfi < allFoc.length; dfi++) {
                        if (isDimMenuElement(allFoc[dfi])) { anyFocDimMenu = true; break; }
                    }
                }
                if (isDimMenuElement(document.activeElement) || anyFocDimMenu || focusedDimMenu) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                    openDimDrawer();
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
            { key: "show_dim_menu", titleKey: "player.show_dim_menu.title", summaryKey: "player.show_dim_menu.summary", default: false },
            { key: "show_dim_btn", titleKey: "player.show_dim_btn.title", summaryKey: "player.show_dim_btn.summary", default: false },
            { key: "show_queue", titleKey: "player.show_queue.title", summaryKey: "player.show_queue.summary", default: false },
            { key: "queue_longpress", titleKey: "player.queue_longpress.title", summaryKey: "player.queue_longpress.summary", default: false },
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
            if (settings.get("show_dim_menu")) injectDimMenuItem(controls, response);
            if (settings.get("show_dim_btn")) injectDimToggleButton(controls);
            if (settings.get("show_queue")) injectQueueButton(controls);
            if (removed) youtv.report("player: removed " + removed + " button(s)");
        }
    });

    // Runtime loop for Sleep Timer, CSS sync, and active button visual state
    if (typeof setInterval === "function" && typeof document !== "undefined") {
        setInterval(function () {
            if (!playerFeature) return;
            if (!document.hidden) {
                var enabled = playerFeature.enabled();
                applyPlayerCss(
                    enabled && !!playerFeature.settings.get("related"),
                    enabled && !!playerFeature.settings.get("hide_endscreen"),
                    enabled && !!playerFeature.settings.get("hide_watermark")
                );
                applyDimOverlay();
                if (enabled && playerFeature.settings.get("show_dim_menu")) {
                    syncDimInsideSettingsMenu();
                }
                syncPlayerButtonStates();
            }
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
        if (document.querySelector(".birdy-yt-screen.show, .birdy-yt-dropdown-backdrop, .birdy-speed-backdrop, .birdy-dim-backdrop")) return false;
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
        var lastSeekCode = 0;
        var lastSeekAt = 0;
        var seekKeyReleased = true;
        var seekBurstTotal = 0;
        var seekBurstResetTimer = null;
        var suppressNextSeekKeyupCode = 0;

        function isFocusedOnSeekbar() {
            var active = document.activeElement;
            return !!(active && active.closest && active.closest("[idomkey='progress-bar'], [idomkey='slider'], ytlr-progress-bar, ytlr-scrubber"));
        }

        document.addEventListener("keydown", function (e) {
            var code = e.keyCode || e.which;
            if (code !== 37 && code !== 39) return;
            var step = readSeekStepSeconds();
            if (!step) return;
            if (!shouldInterceptSeek()) return;
            var video = document.querySelector("video");
            if (!video || !isFinite(video.duration) || video.duration <= 0) return;

            // Long-press (holding Left/Right) must scrub the seekbar natively, never count as a double-tap.
            if (e.repeat || !seekKeyReleased) {
                lastSeekCode = 0;
                lastSeekAt = 0;
                suppressNextSeekKeyupCode = 0;
                return;
            }
            seekKeyReleased = false;

            var now = Date.now();
            var isDoubleTap = (code === lastSeekCode && (now - lastSeekAt) <= 450);
            lastSeekCode = code;
            lastSeekAt = now;

            // When controls are hidden (not on seekbar), swallow the 1st tap too so YouTube TV
            // does not pop open the seekbar / play-pause overlay on double-tap.
            if (!isDoubleTap) {
                if (!isFocusedOnSeekbar()) {
                    suppressNextSeekKeyupCode = code;
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                }
                return;
            }

            suppressNextSeekKeyupCode = code;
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
            if ((dir > 0 && seekBurstTotal < 0) || (dir < 0 && seekBurstTotal > 0)) {
                seekBurstTotal = 0;
            }
            seekBurstTotal += dir * step;
            clearTimeout(seekBurstResetTimer);
            seekBurstResetTimer = setTimeout(function () { seekBurstTotal = 0; }, 1400);
            showPlayerToast((seekBurstTotal > 0 ? "+" : "") + seekBurstTotal + "s");
        }, true);

        document.addEventListener("keyup", function (e) {
            var code = e.keyCode || e.which;
            if (code === 37 || code === 39) {
                seekKeyReleased = true;
            }
            if (suppressNextSeekKeyupCode && code === suppressNextSeekKeyupCode) {
                suppressNextSeekKeyupCode = 0;
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                if (e.stopImmediatePropagation) e.stopImmediatePropagation();
            }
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
