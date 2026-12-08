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
        { key: "shop", titleKey: "player.shop.title", types: ["SHOPPING", "PRODUCTS", "MERCH", "MERCHANDISE", "VIEW_PRODUCTS", "PRODUCT_LIST"], icons: ["SHOPPING_BAG", "LOCAL_MALL", "STOREFRONT", "SHOPPING_CART", "TAG", "SELL"] },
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
        if (spec.key === "shop" && /shopping|product|merch|storefront|local_mall/i.test(JSON.stringify(button))) return true;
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
    var currentPlayerCss = "";
    var currentThemeCss = "";
    function flushPlayerSheet() {
        try {
            if (!sheet && typeof CSSStyleSheet === "function" && document && document.adoptedStyleSheets) {
                sheet = new CSSStyleSheet();
                document.adoptedStyleSheets = document.adoptedStyleSheets.concat([sheet]);
            }
            if (!sheet) return;
            sheet.replaceSync(currentThemeCss ? (currentPlayerCss + " " + currentThemeCss) : currentPlayerCss);
        } catch (e) {
            youtv.report("player: stylesheet failed: " + e);
        }
    }
    function applyPlayerCss(hideRelated, hideEndscreen, hideWatermark) {
        var key = (hideRelated ? "1" : "0") + (hideEndscreen ? "1" : "0") + (hideWatermark ? "1" : "0");
        if (key === lastCssKey) return;
        var parts = [];
        if (hideRelated) parts.push("ytlr-pivot { display: none !important; }");
        if (hideEndscreen) parts.push("ytlr-endscreen-renderer, .ytp-ce-element, .html5-endscreen, .ytp-endscreen-content { display: none !important; }");
        if (hideWatermark) parts.push(".branding-img-container, .iv-branding, .annotation-type-custom, ytlr-channel-watermark-renderer { display: none !important; }");
        currentPlayerCss = parts.join(" ");
        flushPlayerSheet();
        lastCssKey = key;
    }

    var toastEl = null;
    var toastTimer = null;
    function showPlayerToast(text, side) {
        if (typeof document === "undefined") return;
        var isLeft = side === "left";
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
                toastEl.style.left = isLeft ? "3.5%" : "auto";
                toastEl.style.right = isLeft ? "auto" : "3.5%";
                toastEl.style.bottom = "18%";
                toastEl.style.top = "auto";
                toastEl.style.zIndex = "65";
            } else {
                toastEl.style.position = "fixed";
                toastEl.style.left = isLeft ? "4.5rem" : "auto";
                toastEl.style.right = isLeft ? "auto" : "4.5rem";
                toastEl.style.bottom = "9.5rem";
                toastEl.style.top = "auto";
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
        syncDimInsideSettingsMenu();
    }

    function createDimCheckSvg(visible) {
        var svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
        svg.setAttribute("viewBox", "0 0 24 24");
        svg.style.width = "36px";
        svg.style.height = "36px";
        svg.style.fill = "currentColor";
        svg.style.flexShrink = "0";
        svg.style.visibility = visible ? "visible" : "hidden";
        var path = document.createElementNS("http://www.w3.org/2000/svg", "path");
        path.setAttribute("d", "M9 16.2L4.8 12l-1.4 1.4L9 19 21 7l-1.4-1.4L9 16.2z");
        svg.appendChild(path);
        return svg;
    }

    function closeDimDrawer() {
        if (!dimDrawerBackdrop) return;
        var bd = dimDrawerBackdrop;
        var dr = document.getElementById("birdy-dim-drawer");
        dimDrawerBackdrop = null;
        dimDrawerItems = [];
        try {
            if (dr && dr.classList) dr.classList.add("closing");
            if (bd && bd.classList) bd.classList.add("closing");
        } catch (e0) {}
        setTimeout(function () {
            try {
                if (bd && bd.parentNode) bd.parentNode.removeChild(bd);
            } catch (e) {}
        }, 220);
    }

    function updateDimDrawerFocus(newIdx) {
        if (!dimDrawerItems.length) return;
        dimDrawerFocusIdx = Math.max(0, Math.min(dimDrawerItems.length - 1, newIdx));
        for (var i = 0; i < dimDrawerItems.length; i++) {
            var item = dimDrawerItems[i];
            var isFoc = i === dimDrawerFocusIdx;
            if (item.classList) item.classList.toggle("focused", isFoc);
            item.style.background = isFoc ? "#ffffff" : "rgba(255,255,255,0.08)";
            item.style.color = isFoc ? "#0f0f0f" : "#f1f1f1";
            item.style.boxShadow = isFoc ? "0 4px 16px rgba(0, 0, 0, 0.4)" : "none";
            var svg = item.querySelector("svg");
            if (svg) svg.style.fill = isFoc ? "#0f0f0f" : "#f1f1f1";
        }
        var target = dimDrawerItems[dimDrawerFocusIdx];
        if (target && typeof target.scrollIntoView === "function") {
            try { target.scrollIntoView({ block: "nearest", behavior: "smooth" }); } catch (e) {}
        }
    }

    function openDimDrawer() {
        if (typeof document === "undefined") return;
        if (dimDrawerBackdrop && dimDrawerBackdrop.parentNode) {
            try { dimDrawerBackdrop.parentNode.removeChild(dimDrawerBackdrop); } catch (e0) {}
            dimDrawerBackdrop = null;
            dimDrawerItems = [];
        }
        var root = document.body || document.documentElement;
        if (!root) return;
        ensureCtrlUiSheet();

        var backdrop = document.createElement("div");
        backdrop.id = "birdy-dim-drawer-backdrop";
        backdrop.className = "birdy-dim-backdrop";
        backdrop.style.cssText =
            "position:fixed !important;inset:0 !important;z-index:2147483645 !important;" +
            "background:rgba(0,0,0,0.45) !important;display:flex !important;" +
            "justify-content:flex-end !important;align-items:stretch !important;";
        backdrop.addEventListener("click", function (ev) {
            if (ev.target === backdrop) closeDimDrawer();
        });

        var drawer = document.createElement("div");
        drawer.id = "birdy-dim-drawer";
        drawer.className = "birdy-dim-drawer";
        drawer.setAttribute("data-birdy-drawer", "true");
        drawer.setAttribute("role", "dialog");
        drawer.setAttribute("aria-modal", "true");
        drawer.setAttribute("aria-label", youtv.t("player.dim.menu_title") || "Screen Dimming");
        drawer.style.cssText =
            "position:fixed !important;top:0 !important;right:0 !important;width:680px !important;" +
            "height:100vh !important;background:#0f0f0f !important;" +
            "box-shadow:-16px 0 60px rgba(0,0,0,0.95) !important;z-index:2147483647 !important;" +
            "padding:44px 38px 32px 38px !important;box-sizing:border-box !important;" +
            "display:flex !important;flex-direction:column !important;outline:none !important;";

        var title = document.createElement("div");
        title.textContent = youtv.t("player.dim.menu_title") || "Screen Dimming";
        title.style.cssText =
            "font-size:38px !important;font-weight:700 !important;color:#ffffff !important;" +
            "margin-bottom:26px !important;padding-left:4px !important;" +
            "font-family:Roboto,'YouTube Sans',sans-serif !important;flex-shrink:0 !important;";
        drawer.appendChild(title);

        var list = document.createElement("div");
        list.id = "birdy-dim-list";
        list.setAttribute("role", "menu");
        list.style.cssText =
            "display:flex !important;flex-direction:column !important;gap:12px !important;" +
            "max-height:calc(100vh - 140px) !important;overflow-y:auto !important;" +
            "overflow-x:hidden !important;scrollbar-width:none !important;" +
            "outline:none !important;padding-bottom:24px !important;";
        drawer.appendChild(list);

        var currentVal = dimActive ? sessionDimLevel : 0;
        dimDrawerItems = [];
        dimDrawerFocusIdx = 0;

        for (var i = 0; i < DIM_LEVELS.length; i++) {
            (function (pct, idx) {
                var isSelected = pct === currentVal;
                var row = document.createElement("div");
                row.className = "birdy-dim-item";
                row.setAttribute("role", "menuitemradio");
                row.setAttribute("aria-checked", isSelected ? "true" : "false");
                row.style.cssText =
                    "display:flex !important;align-items:center !important;justify-content:space-between !important;" +
                    "min-height:98px !important;height:98px !important;border-radius:22px !important;" +
                    "padding:0 36px !important;font-size:28px !important;font-weight:500 !important;" +
                    "font-family:Roboto,'YouTube Sans',sans-serif !important;" +
                    "background:rgba(255,255,255,0.08);color:#f1f1f1;cursor:pointer !important;" +
                    "outline:none !important;box-sizing:border-box !important;flex-shrink:0 !important;" +
                    "transition:background 0.12s,color 0.12s !important;";
                var lbl = document.createElement("span");
                lbl.textContent = pct === 0 ? (youtv.t("player.dim.off_label") || "Off") : (pct + "%");
                row.appendChild(lbl);
                row.appendChild(createDimCheckSvg(isSelected));
                if (isSelected) dimDrawerFocusIdx = idx;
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
                // Hide any native trailing checkbox / glyph / icon child on the right side of the row
                try {
                    var bRect = b.getBoundingClientRect ? b.getBoundingClientRect() : null;
                    if (bRect && bRect.width > 120 && b.querySelectorAll) {
                        var kids = b.querySelectorAll("*");
                        for (var k = 0; k < kids.length; k++) {
                            var kid = kids[k];
                            var kt = (kid.textContent || "").trim().toLowerCase();
                            if (kt && (kt.indexOf(label) !== -1 || kt.indexOf("screen dimming") !== -1)) continue;
                            var kr = kid.getBoundingClientRect ? kid.getBoundingClientRect() : null;
                            if (kr && kr.width > 0 && kr.height > 0 && kr.left > bRect.left + bRect.width * 0.55) {
                                kid.style.setProperty("display", "none", "important");
                                kid.style.setProperty("opacity", "0", "important");
                                kid.style.setProperty("visibility", "hidden", "important");
                            }
                        }
                    }
                } catch (eHide) {}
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

    // ---- Custom Quick Actions Pill Bar ([Search] [Home]) above suggested videos --
    var quickNavEl = null;
    var quickNavBtns = [];
    var quickNavFocused = false;
    var quickNavFromPivot = false;
    var quickNavIdx = 0;
    var quickNavBypassDown = false;
    var quickNavBypassUp = false;
    var quickNavHiddenFocus = [];
    var quickNavDimmedStyles = [];
    var quickNavPrevActiveEl = null;

    function isLightBgColor(bg) {
        if (!bg || bg === "transparent" || bg === "rgba(0, 0, 0, 0)") return false;
        var m = bg.match(/rgba?\(\s*(\d+),\s*(\d+),\s*(\d+)(?:,\s*([\d.]+))?\s*\)/);
        if (!m) return false;
        var a = m[4] !== undefined ? parseFloat(m[4]) : 1;
        return a >= 0.7 && parseInt(m[1], 10) >= 210 && parseInt(m[2], 10) >= 210 && parseInt(m[3], 10) >= 210;
    }

    function suppressNativeFocusVisuals(append) {
        if (!append) restoreNativeFocusVisuals();
        if (typeof document === "undefined") return;
        var list = document.querySelectorAll("[class*='focus'], [focused]");
        for (var i = 0; i < list.length; i++) {
            var el = list[i];
            if (!el || (el.closest && el.closest("#birdy-quick-nav-bar"))) continue;
            var removedClasses = [];
            if (el.classList) {
                for (var c = el.classList.length - 1; c >= 0; c--) {
                    var cls = el.classList[c];
                    if (/focus/i.test(cls) && cls.indexOf("birdy-") !== 0) {
                        removedClasses.push(cls);
                        el.classList.remove(cls);
                    }
                }
            }
            var hadAttr = !!(el.hasAttribute && el.hasAttribute("focused"));
            var attrVal = hadAttr ? el.getAttribute("focused") : null;
            if (hadAttr) el.removeAttribute("focused");
            if (removedClasses.length || hadAttr) {
                quickNavHiddenFocus.push({ el: el, classes: removedClasses, hadAttr: hadAttr, attrVal: attrVal });
            }
        }
        // Class-name-independent fallback: dim any player button whose computed background is white (focused)
        try {
            if (typeof window.getComputedStyle === "function") {
                var btns = document.querySelectorAll("ytlr-button, ytlr-toggle-button-renderer, [role='button']");
                for (var b = 0; b < btns.length; b++) {
                    var btn = btns[b];
                    if (!btn || (btn.closest && btn.closest("#birdy-quick-nav-bar, ytlr-pivot"))) continue;
                    var targets = [btn];
                    var inner = btn.querySelectorAll ? btn.querySelectorAll("div, span") : [];
                    for (var ii = 0; ii < inner.length && ii < 6; ii++) targets.push(inner[ii]);
                    var dimmedThisBtn = false;
                    for (var ti = 0; ti < targets.length; ti++) {
                        var t = targets[ti];
                        if (t._birdyQuickDimmed) continue;
                        var cs = window.getComputedStyle(t);
                        if (cs && isLightBgColor(cs.backgroundColor)) {
                            t._birdyQuickDimmed = true;
                            quickNavDimmedStyles.push({
                                el: t,
                                bg: t.style.backgroundColor,
                                col: t.style.color
                            });
                            t.style.setProperty("background-color", "rgba(255, 255, 255, 0.16)", "important");
                            t.style.setProperty("color", "#f1f1f1", "important");
                            dimmedThisBtn = true;
                        }
                    }
                    if (dimmedThisBtn && btn.querySelectorAll) {
                        var icons = btn.querySelectorAll("yt-icon, ytlr-icon, svg, path, span");
                        for (var ic = 0; ic < icons.length; ic++) {
                            var ico = icons[ic];
                            if (ico._birdyQuickDimmed) continue;
                            ico._birdyQuickDimmed = true;
                            quickNavDimmedStyles.push({
                                el: ico,
                                bg: null,
                                col: ico.style.color,
                                fill: ico.style.fill
                            });
                            ico.style.setProperty("color", "#f1f1f1", "important");
                            ico.style.setProperty("fill", "#f1f1f1", "important");
                        }
                    }
                }
            }
        } catch (eStyle) {}
        try {
            var ae = document.activeElement;
            if (ae && ae !== document.body && ae !== document.documentElement && typeof ae.blur === "function") {
                if (!quickNavPrevActiveEl) quickNavPrevActiveEl = ae;
                ae.blur();
            }
        } catch (eBlur) {}
    }

    function restoreNativeFocusVisuals() {
        var pv = typeof document !== "undefined" ? document.querySelector("ytlr-pivot") : null;
        for (var i = 0; i < quickNavHiddenFocus.length; i++) {
            var rec = quickNavHiddenFocus[i];
            try {
                // Never restore stale .zylon-focus onto a suggested video tile inside ytlr-pivot
                if (pv && rec.el && pv.contains(rec.el)) continue;
                if (rec.classes && rec.el.classList) {
                    for (var c = 0; c < rec.classes.length; c++) rec.el.classList.add(rec.classes[c]);
                }
                if (rec.hadAttr && rec.el.setAttribute) rec.el.setAttribute("focused", rec.attrVal || "");
            } catch (e) {}
        }
        quickNavHiddenFocus = [];
        for (var s = 0; s < quickNavDimmedStyles.length; s++) {
            var ds = quickNavDimmedStyles[s];
            try {
                delete ds.el._birdyQuickDimmed;
                if (ds.bg !== null) {
                    if (ds.bg) ds.el.style.backgroundColor = ds.bg;
                    else ds.el.style.removeProperty("background-color");
                }
                if (ds.col) ds.el.style.color = ds.col;
                else ds.el.style.removeProperty("color");
                if (ds.fill !== undefined) {
                    if (ds.fill) ds.el.style.fill = ds.fill;
                    else ds.el.style.removeProperty("fill");
                }
            } catch (e2) {}
        }
        quickNavDimmedStyles = [];
        if (quickNavPrevActiveEl) {
            try {
                if (!(pv && pv.contains(quickNavPrevActiveEl)) && typeof quickNavPrevActiveEl.focus === "function") {
                    quickNavPrevActiveEl.focus();
                }
            } catch (eFoc) {}
            quickNavPrevActiveEl = null;
        }
    }

    function createQuickNavIcon(kind) {
        var ns = "http://www.w3.org/2000/svg";
        var svg = document.createElementNS(ns, "svg");
        svg.setAttribute("viewBox", "0 0 24 24");
        svg.setAttribute("width", "26");
        svg.setAttribute("height", "26");
        svg.style.flexShrink = "0";
        if (kind === "search") {
            var sc = document.createElementNS(ns, "circle");
            sc.setAttribute("cx", "10.5"); sc.setAttribute("cy", "10.5"); sc.setAttribute("r", "6.5");
            sc.setAttribute("fill", "none"); sc.setAttribute("stroke", "currentColor"); sc.setAttribute("stroke-width", "2.2");
            var sl = document.createElementNS(ns, "line");
            sl.setAttribute("x1", "15.5"); sl.setAttribute("y1", "15.5"); sl.setAttribute("x2", "20.5"); sl.setAttribute("y2", "20.5");
            sl.setAttribute("stroke", "currentColor"); sl.setAttribute("stroke-width", "2.4"); sl.setAttribute("stroke-linecap", "round");
            svg.appendChild(sc); svg.appendChild(sl);
        } else {
            var hp = document.createElementNS(ns, "path");
            hp.setAttribute("d", "M4 10.5L12 4l8 6.5V20a1 1 0 0 1-1 1h-5v-6h-4v6H5a1 1 0 0 1-1-1v-9.5z");
            hp.setAttribute("fill", "none"); hp.setAttribute("stroke", "currentColor");
            hp.setAttribute("stroke-width", "2"); hp.setAttribute("stroke-linejoin", "round");
            svg.appendChild(hp);
        }
        return svg;
    }

    function updateQuickNavVisuals() {
        if (typeof document !== "undefined" && document.documentElement && document.documentElement.classList) {
            document.documentElement.classList.toggle("birdy-quick-nav-active", !!quickNavFocused);
        }
        if (quickNavFocused) {
            suppressNativeFocusVisuals(quickNavHiddenFocus.length > 0);
            setTimeout(function () { if (quickNavFocused) suppressNativeFocusVisuals(true); }, 150);
            setTimeout(function () { if (quickNavFocused) suppressNativeFocusVisuals(true); }, 300);
        } else if (quickNavHiddenFocus.length) {
            restoreNativeFocusVisuals();
        }
        for (var i = 0; i < quickNavBtns.length; i++) {
            var b = quickNavBtns[i];
            var isFoc = quickNavFocused && i === quickNavIdx;
            if (b._birdyFocState === isFoc) continue;
            b._birdyFocState = isFoc;
            b.style.background = isFoc ? "#ffffff" : "rgba(255, 255, 255, 0.14)";
            b.style.color = isFoc ? "#0f0f0f" : "#f1f1f1";
            b.style.transform = isFoc ? "scale(1.04)" : "scale(1)";
        }
    }

    function findPivotNativeQuickNavBtn(kind) {
        if (typeof document === "undefined") return null;
        var re = kind === "search"
            ? /^(Search|Buscar|Rechercher|بحث)$/i
            : /^(Home|Inicio|Accueil|الصفحة الرئيسية)$/i;
        var btns = document.querySelectorAll("ytlr-pivot ytlr-button, ytlr-pivot [role='button']");
        for (var i = 0; i < btns.length; i++) {
            var b = btns[i];
            if (!b || (b.closest && b.closest("#birdy-quick-nav-bar"))) continue;
            var al = (b.getAttribute && b.getAttribute("aria-label") || "").trim();
            var tx = (b.textContent || "").trim();
            if ((al && re.test(al)) || (tx && tx.length < 30 && re.test(tx))) {
                return b;
            }
        }
        return null;
    }

    function dispatchSyntheticKeyOn(tgt, key, code, keyCode) {
        try {
            var el = tgt || document.activeElement || document.body || window;
            var evD = new KeyboardEvent("keydown", { key: key, code: code, bubbles: true, cancelable: true });
            var evU = new KeyboardEvent("keyup", { key: key, code: code, bubbles: true, cancelable: true });
            Object.defineProperty(evD, "keyCode", { get: function () { return keyCode; } });
            Object.defineProperty(evD, "which", { get: function () { return keyCode; } });
            Object.defineProperty(evU, "keyCode", { get: function () { return keyCode; } });
            Object.defineProperty(evU, "which", { get: function () { return keyCode; } });
            el.dispatchEvent(evD);
            el.dispatchEvent(evU);
        } catch (e) {}
    }

    var searchReturnTimer = null;
    var quickNavPivotDepth = 0;

    function isSearchVisibleNow() {
        try {
            var h = String(location.hash || "").toLowerCase();
            if (h && h.indexOf("search") !== -1) return true;
            var vw = window.innerWidth || 1920;
            var vh = window.innerHeight || 1080;
            var els = document.querySelectorAll("ytlr-search-page, ytlr-search-container, ytlr-search-text-box, ytlr-keyboard, ytlr-search-keyboard");
            for (var i = 0; i < els.length; i++) {
                var r = els[i].getBoundingClientRect();
                if (r.width <= 80 || r.height <= 80) continue;
                if (r.right <= 20 || r.left >= vw - 20 || r.bottom <= 20 || r.top >= vh - 20) continue;
                var cs = window.getComputedStyle ? window.getComputedStyle(els[i]) : null;
                if (cs && (cs.display === "none" || cs.visibility === "hidden" || parseFloat(cs.opacity) < 0.05)) continue;
                return true;
            }
        } catch (e) {}
        return false;
    }

    function wakePlayerControlsHud() {
        try {
            var tc = document.querySelector("ytlr-transport-controls, ytlr-transport-controls-renderer");
            if (tc && window.getComputedStyle) {
                var cs = window.getComputedStyle(tc);
                var r = tc.getBoundingClientRect();
                if (cs.display !== "none" && cs.visibility !== "hidden" && parseFloat(cs.opacity) > 0.5 && r.height > 20 && r.top < (window.innerHeight || 1080) - 20) {
                    return; // Player controls are already visible
                }
            }
            quickNavBypassUp = true;
            setTimeout(function () { quickNavBypassUp = false; }, 220);
            var target = document.activeElement || document.querySelector("ytlr-watch-default") || document.body || document;
            ["keydown", "keyup"].forEach(function (evType) {
                try {
                    var ev = new KeyboardEvent(evType, {
                        key: "ArrowUp",
                        code: "ArrowUp",
                        keyCode: 38,
                        which: 38,
                        bubbles: true,
                        cancelable: true
                    });
                    try { Object.defineProperty(ev, "keyCode", { get: function () { return 38; } }); } catch (e0) {}
                    try { Object.defineProperty(ev, "which", { get: function () { return 38; } }); } catch (e1) {}
                    target.dispatchEvent(ev);
                } catch (e2) {}
            });
        } catch (e) {}
    }

    function watchReturnFromSearch() {
        if (searchReturnTimer) {
            clearInterval(searchReturnTimer);
            searchReturnTimer = null;
        }
        var sawSearch = false;
        var startedAt = Date.now();
        searchReturnTimer = setInterval(function () {
            if (Date.now() - startedAt > 300000) {
                clearInterval(searchReturnTimer);
                searchReturnTimer = null;
                return;
            }
            var inSearch = isSearchVisibleNow();
            if (inSearch) {
                sawSearch = true;
            } else if (sawSearch) {
                clearInterval(searchReturnTimer);
                searchReturnTimer = null;
                setTimeout(wakePlayerControlsHud, 140);
            }
        }, 200);
    }

    function triggerQuickNavAction(kind) {
        quickNavFocused = false;
        quickNavFromPivot = false;
        quickNavPivotDepth = 0;
        restoreNativeFocusVisuals();
        updateQuickNavVisuals();

        if (kind === "search") {
            watchReturnFromSearch();
            youtv.report("@search");
            return;
        }
        // Home: open our in-player Home & Subscriptions overlay right on top of the playing video!
        if (window.birdyQueue && typeof window.birdyQueue.openBrowseOverlay === "function") {
            window.birdyQueue.openBrowseOverlay("home");
            return;
        }
        youtv.report("@home");
    }

    var quickNavRafId = 0;
    var quickNavRafUntil = 0;

    function kickQuickNavTracking(durationMs) {
        if (typeof requestAnimationFrame !== "function") return;
        var until = Date.now() + (durationMs || 380);
        if (until > quickNavRafUntil) quickNavRafUntil = until;
        if (quickNavRafId) return;
        function step() {
            quickNavRafId = 0;
            positionQuickNavBar();
            if (Date.now() < quickNavRafUntil && quickNavEl) {
                quickNavRafId = requestAnimationFrame(step);
            }
        }
        quickNavRafId = requestAnimationFrame(step);
    }

    function positionQuickNavBar() {
        if (!quickNavEl || typeof document === "undefined") return;
        var pivot = document.querySelector("ytlr-pivot");
        if (!pivot || !pivot.getBoundingClientRect) {
            if (quickNavEl.style.visibility !== "hidden") quickNavEl.style.visibility = "hidden";
            return;
        }
        var blocked = !!document.querySelector(".birdy-yt-screen.show, #birdytv-settings-hub, #birdy-dim-drawer-backdrop, #birdy-queue-drawer-backdrop, #birdy-custom-speed-drawer, ytlr-overlay-panel, ytlr-dialog-renderer, [role='dialog']");
        if (blocked) {
            quickNavFocused = false;
            if (quickNavEl.style.visibility !== "hidden") quickNavEl.style.visibility = "hidden";
            return;
        }
        var vw = window.innerWidth || 1920;
        var vh = window.innerHeight || 1080;
        var r = pivot.getBoundingClientRect();
        var op = 1;
        if (typeof window.getComputedStyle === "function") {
            var cur = pivot;
            var hops = 0;
            while (cur && cur !== document.documentElement && hops < 6) {
                var cs = window.getComputedStyle(cur);
                if (cs.display === "none" || cs.visibility === "hidden") { op = 0; break; }
                var curOp = parseFloat(cs.opacity);
                if (isFinite(curOp)) op *= curOp;
                if (op < 0.02) { op = 0; break; }
                cur = cur.parentElement;
                hops++;
            }
        }
        var topY = Math.round(r.top + 12);
        var onScreen = op >= 0.05 && r.width > 40 && r.height > 40 && topY < vh - 10 && (topY + 72) > 0 && r.left < vw - 10;
        if (!onScreen) {
            if (quickNavEl.style.visibility !== "hidden") quickNavEl.style.visibility = "hidden";
            return;
        }
        var tf = "translate3d(0," + topY + "px,0)";
        if (quickNavEl.style.transform !== tf) quickNavEl.style.transform = tf;
        var opStr = op >= 0.99 ? "1" : op.toFixed(2);
        if (quickNavEl.style.opacity !== opStr) quickNavEl.style.opacity = opStr;
        if (quickNavEl.style.visibility !== "visible") quickNavEl.style.visibility = "visible";
    }

    function ensureQuickNavBar() {
        if (typeof document === "undefined") return null;
        var mount = document.body || document.documentElement;
        if (!mount) return null;
        if (quickNavEl && quickNavEl.parentNode === mount) return quickNavEl;
        if (quickNavEl && quickNavEl.parentNode) {
            try { quickNavEl.parentNode.removeChild(quickNavEl); } catch (eRm) {}
        }

        var bar = document.createElement("div");
        bar.id = "birdy-quick-nav-bar";
        bar.style.cssText =
            "position:fixed;top:0;left:4.5%;display:flex;flex-direction:row;align-items:center;gap:16px;" +
            "z-index:25;pointer-events:auto;background:transparent;visibility:hidden;" +
            "transform:translate3d(0,0,0);backface-visibility:hidden;" +
            "font-family:Roboto,'YouTube Sans',Arial,sans-serif;";

        var defs = [
            { kind: "search", label: "Search" },
            { kind: "home", label: "Home" }
        ];
        quickNavBtns = [];
        for (var i = 0; i < defs.length; i++) {
            (function (def) {
                var btn = document.createElement("div");
                btn.setAttribute("role", "button");
                btn.style.cssText =
                    "display:inline-flex;align-items:center;gap:12px;height:60px;padding:0 28px;" +
                    "border-radius:9999px;font-size:24px;font-weight:600;cursor:pointer;" +
                    "background:rgba(255,255,255,0.16);color:#f1f1f1;border:none;" +
                    "transition:background 0.12s,color 0.12s,transform 0.12s;" +
                    "white-space:nowrap;box-sizing:border-box;";
                btn.appendChild(createQuickNavIcon(def.kind));
                var sp = document.createElement("span");
                sp.textContent = def.label;
                btn.appendChild(sp);
                btn.addEventListener("click", function (ev) {
                    if (ev.preventDefault) ev.preventDefault();
                    if (ev.stopPropagation) ev.stopPropagation();
                    triggerQuickNavAction(def.kind);
                });
                bar.appendChild(btn);
                quickNavBtns.push(btn);
            })(defs[i]);
        }
        mount.appendChild(bar);
        quickNavEl = bar;
        updateQuickNavVisuals();
        return bar;
    }

    function hideQuickNavBar() {
        quickNavFocused = false;
        quickNavFromPivot = false;
        quickNavPivotDepth = 0;
        restoreNativeFocusVisuals();
        if (typeof document !== "undefined" && document.documentElement && document.documentElement.classList) {
            document.documentElement.classList.remove("birdy-quick-nav-active");
            document.documentElement.classList.remove("birdy-has-quick-nav");
        }
        if (quickNavEl) quickNavEl.style.visibility = "hidden";
    }

    function syncQuickNavBar() {
        if (typeof document === "undefined") return;
        if (!playerFeature || !playerFeature.enabled() || !playerFeature.settings.get("show_top_nav")) {
            hideQuickNavBar();
            return;
        }
        var pivot = document.querySelector("ytlr-pivot");
        if (!pivot) {
            hideQuickNavBar();
            return;
        }
        ensureCtrlUiSheet();
        if (document.documentElement && document.documentElement.classList) {
            document.documentElement.classList.add("birdy-has-quick-nav");
        }
        var bar = ensureQuickNavBar();
        if (!bar) return;
        positionQuickNavBar();
        updateQuickNavVisuals();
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
                "[aria-label='Screen Dimming Menu'] yt-icon, [aria-label='Screen Dimming Menu'] ytlr-icon, [aria-label='Screen Dimming Menu'] [idomkey='icon'], [aria-label='Screen Dimming Menu'] svg," +
                " [aria-label='Screen Dimming Menu'] [idomkey*='check'], [aria-label='Screen Dimming Menu'] [idomkey*='toggle'], [aria-label='Screen Dimming Menu'] [idomkey*='trailing'], [aria-label='Screen Dimming Menu'] ytlr-checkbox," +
                " [aria-label='Screen Dimming Menu'] [class*='check'], [aria-label='Screen Dimming Menu'] [class*='toggle'], [aria-label='Screen Dimming Menu'] [class*='icon']," +
                " .birdy-dim-menu-row yt-icon, .birdy-dim-menu-row ytlr-icon, .birdy-dim-menu-row [idomkey='icon'], .birdy-dim-menu-row svg," +
                " .birdy-dim-menu-row [idomkey*='check'], .birdy-dim-menu-row [idomkey*='toggle'], .birdy-dim-menu-row [idomkey*='trailing'], .birdy-dim-menu-row ytlr-checkbox," +
                " .birdy-dim-menu-row [class*='check'], .birdy-dim-menu-row [class*='toggle'], .birdy-dim-menu-row [class*='icon'] { opacity: 0 !important; visibility: hidden !important; }\n" +
                "@keyframes birdyDimSlideIn { from { transform: translateX(100%); opacity: 0.8; } to { transform: translateX(0); opacity: 1; } }\n" +
                "@keyframes birdyDimSlideOut { from { transform: translateX(0); opacity: 1; } to { transform: translateX(100%); opacity: 0.8; } }\n" +
                "@keyframes birdyDimFadeIn { from { opacity: 0; } to { opacity: 1; } }\n" +
                "@keyframes birdyDimFadeOut { from { opacity: 1; } to { opacity: 0; } }\n" +
                ".birdy-dim-drawer { animation: birdyDimSlideIn 0.35s cubic-bezier(0.16, 1, 0.3, 1) forwards !important; }\n" +
                ".birdy-dim-drawer.closing { animation: birdyDimSlideOut 0.22s cubic-bezier(0.4, 0, 1, 1) forwards !important; }\n" +
                ".birdy-dim-backdrop { animation: birdyDimFadeIn 0.3s ease-out forwards !important; }\n" +
                ".birdy-dim-backdrop.closing { animation: birdyDimFadeOut 0.22s ease-in forwards !important; }\n" +
                "#birdy-dim-list::-webkit-scrollbar { display: none !important; width: 0 !important; }\n" +
                "html.birdy-has-quick-nav ytlr-pivot { position: relative !important; padding-top: 92px !important; box-sizing: border-box !important; }\n" +
                ".birdy-quick-nav-active ytlr-transport-controls .focused, .birdy-quick-nav-active ytlr-transport-controls [focused], .birdy-quick-nav-active ytlr-transport-controls .zylon-focus," +
                " .birdy-quick-nav-active ytlr-transport-controls-renderer .focused, .birdy-quick-nav-active ytlr-transport-controls-renderer [focused], .birdy-quick-nav-active ytlr-transport-controls-renderer .zylon-focus," +
                " .birdy-quick-nav-active ytlr-watch-metadata .focused, .birdy-quick-nav-active ytlr-watch-metadata [focused], .birdy-quick-nav-active ytlr-watch-metadata .zylon-focus {" +
                " background-color: rgba(255, 255, 255, 0.14) !important; color: #f1f1f1 !important; box-shadow: none !important; outline: none !important; transition: none !important; }\n" +
                ".birdy-quick-nav-active .birdy-btn-focused::before { background-color: #f1f1f1 !important; }\n" +
                ".birdy-quick-nav-active ytlr-pivot .focused, .birdy-quick-nav-active ytlr-pivot [focused] {" +
                " outline: none !important; box-shadow: none !important; border-color: transparent !important; }\n" +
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
            kickQuickNavTracking(420);
            setTimeout(syncQuickNavBar, 80);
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
        function isNativeOverlayOrSearchOpen() {
            try {
                var h = String(location.hash || "").toLowerCase();
                if (h && h.indexOf("watch") === -1) return true;
                if (document.getElementById("birdy-custom-speed-drawer") || document.getElementById("birdy-dim-drawer")) return true;
                var vw = window.innerWidth || 1920;
                var vh = window.innerHeight || 1080;
                // If our injected Screen Dimming row in Video Settings is visible on-screen, Settings menu is open!
                var dimRow = document.querySelector("[aria-label='Screen Dimming Menu'], .birdy-dim-menu-row");
                if (dimRow && dimRow.getBoundingClientRect) {
                    var dr = dimRow.getBoundingClientRect();
                    if (dr.width > 80 && dr.height > 20 && dr.right > 20 && dr.left < vw - 20 && dr.bottom > 20 && dr.top < vh - 20) {
                        var dcs = window.getComputedStyle ? window.getComputedStyle(dimRow) : null;
                        if (!dcs || (dcs.display !== "none" && dcs.visibility !== "hidden" && parseFloat(dcs.opacity) >= 0.05)) return true;
                    }
                }
                var els = document.querySelectorAll(
                    "ytlr-search-page, ytlr-search-container, ytlr-search-text-box, ytlr-keyboard, ytlr-search-keyboard, " +
                    "ytlr-overlay-panel, ytlr-modal-overlay, ytlr-dialog, ytlr-dialog-renderer, ytlr-overlay-two-column-renderer, " +
                    "ytlr-engagement-panel-section-list-renderer, ytlr-multi-page-menu-renderer, ytlr-menu-renderer"
                );
                for (var i = 0; i < els.length; i++) {
                    var el = els[i];
                    var r = el.getBoundingClientRect();
                    if (r.width <= 80 || r.height <= 80) continue;
                    if (r.right <= 20 || r.left >= vw - 20 || r.bottom <= 20 || r.top >= vh - 20) continue;
                    var cs = window.getComputedStyle ? window.getComputedStyle(el) : null;
                    if (cs && (cs.display === "none" || cs.visibility === "hidden" || parseFloat(cs.opacity) < 0.05)) continue;
                    return true;
                }
            } catch (e) {}
            return false;
        }

        document.addEventListener("keydown", function (e) {
            var code = e.keyCode || e.which;
            if (document.getElementById("birdy-queue-drawer-backdrop") || document.getElementById("birdy-browse-overlay-backdrop")) return;
            // Handle custom Quick Actions pill bar focus & D-pad navigation (ONLY when Search / native overlays are NOT open)
            if (quickNavEl && quickNavEl.style.display === "flex") {
                if (isNativeOverlayOrSearchOpen()) {
                    quickNavPivotDepth = 0;
                    if (quickNavFocused) {
                        quickNavFocused = false;
                        quickNavFromPivot = false;
                        updateQuickNavVisuals();
                    }
                } else if (quickNavFocused) {
                    if (code === 37) {
                        quickNavIdx = Math.max(0, quickNavIdx - 1);
                        updateQuickNavVisuals();
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                        return;
                    }
                    if (code === 39) {
                        quickNavIdx = Math.min(quickNavBtns.length - 1, quickNavIdx + 1);
                        updateQuickNavVisuals();
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                        return;
                    }
                    if (code === 13 || code === 23 || code === 66) {
                        var kinds = ["search", "home"];
                        triggerQuickNavAction(kinds[quickNavIdx] || "search");
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                        return;
                    }
                    if (code === 27 || code === 8 || code === 4) {
                        quickNavFocused = false;
                        quickNavFromPivot = false;
                        updateQuickNavVisuals();
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                        return;
                    }
                    if (code === 38) {
                        var cameFromPivot = quickNavFromPivot;
                        quickNavFocused = false;
                        quickNavFromPivot = false;
                        updateQuickNavVisuals();
                        if (cameFromPivot) {
                            quickNavBypassUp = true;
                            setTimeout(function () { quickNavBypassUp = false; }, 140);
                            return;
                        }
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                        return;
                    }
                    if (code === 40) {
                        var wasFromPivot = quickNavFromPivot;
                        quickNavFocused = false;
                        quickNavFromPivot = false;
                        quickNavPivotDepth = 0;
                        updateQuickNavVisuals();
                        if (wasFromPivot) {
                            if (e.preventDefault) e.preventDefault();
                            if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                            return;
                        }
                        quickNavBypassDown = true;
                        setTimeout(function () { quickNavBypassDown = false; }, 140);
                        return;
                    }
                } else if (code === 27 || code === 8 || code === 4) {
                    quickNavPivotDepth = 0;
                } else if (code === 40 && !quickNavBypassDown) {
                    var pv = document.querySelector("ytlr-pivot");
                    var qRectD = quickNavEl && quickNavEl.getBoundingClientRect ? quickNavEl.getBoundingClientRect() : null;
                    var vhD = window.innerHeight || 1080;
                    var vwD = window.innerWidth || 1920;
                    // 1. If ANY element inside ytlr-pivot (Suggested videos) is focused, NEVER steal Down!
                    var pivFocD = pv ? pv.querySelector(".zylon-focus, .focused, [focused]") : null;
                    var pivotHasFocus = !!pivFocD;
                    if (pivotHasFocus) {
                        // Track how many rows down the user scrolled inside ytlr-pivot (only increment if a row exists below)
                        var fdr = pivFocD.getBoundingClientRect ? pivFocD.getBoundingClientRect() : null;
                        var hasBelow = false;
                        if (fdr) {
                            var belowEls = pv.querySelectorAll("ytlr-shelf-renderer, ytlr-tile-renderer");
                            for (var bi = 0; bi < belowEls.length; bi++) {
                                var br = belowEls[bi].getBoundingClientRect ? belowEls[bi].getBoundingClientRect() : null;
                                if (br && br.height > 40 && br.top > fdr.bottom - 20) {
                                    hasBelow = true;
                                    break;
                                }
                            }
                        }
                        if (hasBelow) quickNavPivotDepth++;
                    }
                    // 2. Quick nav bar is only reachable via Down when quickNavEl itself is ACTUALLY visible on-screen
                    //    (not faded out during fullscreen video!) AND focus is NOT on the seekbar.
                    var barVisible = isElementTreeVisible(quickNavEl);
                    var aeD = document.activeElement;
                    var onSeekbar = !!(aeD && aeD.closest && aeD.closest(
                        "[idomkey='progress-bar'], [idomkey='slider'], ytlr-progress-bar, ytlr-multi-markers-player-bar-renderer, ytlr-scrubber, [role='slider']"
                    ));
                    var barInPlayerPosition = !!(barVisible && !onSeekbar &&
                        qRectD && qRectD.height > 20 && qRectD.top > vhD * 0.42 && qRectD.top < vhD - 10);
                    if (!pivotHasFocus && barInPlayerPosition) {
                        quickNavPivotDepth = 0;
                        var focList = document.querySelectorAll(".zylon-focus, .focused, [focused]");
                        var inWideMenuRow = false;
                        for (var fli = 0; fli < focList.length; fli++) {
                            var fn = focList[fli];
                            if (quickNavEl && quickNavEl.contains(fn)) continue;
                            if (fn.closest && fn.closest("ytlr-progress-bar, .ytlr-progress-bar, ytlr-multi-markers-player-bar-renderer, [role='slider']")) {
                                onSeekbar = true;
                                break;
                            }
                            var fr = fn.getBoundingClientRect ? fn.getBoundingClientRect() : null;
                            if (!fr || fr.width < 10 || fr.height < 10) continue;
                            if (fr.right <= 10 || fr.left >= vwD - 10 || fr.bottom <= 10 || fr.top >= vhD - 10) continue;
                            // Right-side Settings / Quality / Captions / Audio / Comments rows are wide (>320px) on the right side
                            if (fr.width > 320 && fr.left > vwD * 0.42) {
                                inWideMenuRow = true;
                                break;
                            }
                            if (pv && pv.contains(fn)) {
                                pivotHasFocus = true;
                                break;
                            }
                        }
                        if (!pivotHasFocus && !inWideMenuRow && !onSeekbar) {
                            quickNavFocused = true;
                            quickNavFromPivot = false;
                            quickNavIdx = 0;
                            updateQuickNavVisuals();
                            if (e.preventDefault) e.preventDefault();
                            if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                            return;
                        }
                    }
                } else if (code === 38 && !quickNavBypassUp) {
                    var pvUp = document.querySelector("ytlr-pivot");
                    var pivFoc = pvUp ? pvUp.querySelector(".zylon-focus, .focused, [focused]") : null;
                    var aeUp = document.activeElement;
                    var focUpNode = pivFoc || (aeUp && pvUp && pvUp.contains(aeUp) ? aeUp : null);
                    if (focUpNode && quickNavPivotDepth > 0) {
                        quickNavPivotDepth--;
                        return;
                    }
                    var qRect = quickNavEl && quickNavEl.getBoundingClientRect ? quickNavEl.getBoundingClientRect() : null;
                    var focUpRect = focUpNode && focUpNode.getBoundingClientRect ? focUpNode.getBoundingClientRect() : null;
                    var hasRowAbove = false;
                    if (pvUp && focUpRect) {
                        var pivRows = pvUp.querySelectorAll("ytlr-shelf-renderer, ytlr-tile-renderer");
                        for (var pri = 0; pri < pivRows.length; pri++) {
                            var pr = pivRows[pri];
                            if (pr === focUpNode || pr.contains(focUpNode) || (focUpNode.contains && focUpNode.contains(pr))) continue;
                            var prRect = pr.getBoundingClientRect ? pr.getBoundingClientRect() : null;
                            if (prRect && prRect.height > 40 && prRect.top < focUpRect.top - 80) {
                                hasRowAbove = true;
                                break;
                            }
                        }
                    }
                    var inPivotFirstRow = !!(focUpNode && quickNavPivotDepth === 0 && !hasRowAbove && qRect && qRect.height > 0 &&
                        qRect.top >= -20 && qRect.top < (window.innerHeight || 1080));
                    if (inPivotFirstRow) {
                        // Immediately activate quick-nav focus synchronously (0ms) so Play/Pause never flashes white,
                        // while letting Up pass through so YouTube TV smoothly slides back up to the player layout.
                        quickNavBypassUp = true;
                        quickNavFocused = true;
                        quickNavFromPivot = false;
                        quickNavIdx = 0;
                        updateQuickNavVisuals();
                        var reStrip = function () {
                            if (quickNavFocused) suppressNativeFocusVisuals(true);
                        };
                        if (typeof requestAnimationFrame === "function") requestAnimationFrame(reStrip);
                        setTimeout(reStrip, 35);
                        setTimeout(function () {
                            quickNavBypassUp = false;
                            reStrip();
                        }, 110);
                        return;
                    }
                }
            }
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
            { key: "show_top_nav", titleKey: "player.show_top_nav.title", summaryKey: "player.show_top_nav.summary", default: false },
            { key: "hide_endscreen", titleKey: "player.hide_endscreen.title", summaryKey: "player.hide_endscreen.summary", default: false },
            { key: "hide_watermark", titleKey: "player.hide_watermark.title", summaryKey: "player.hide_watermark.summary", default: false }
        ]),
        onResponse: function (response, settings) {
            // Always disable YouTube TV's "Video paused. Continue watching?" (youThere) idle prompt
            if (Array.isArray(response.messages)) {
                response.messages = response.messages.filter(function (m) {
                    return !(m && (m.youThereRenderer || m.youThereData));
                });
            }
            if (response.playerConfig && response.playerConfig.youThereConfig) {
                delete response.playerConfig.youThereConfig;
            }
            if (response.playerResponse) {
                if (Array.isArray(response.playerResponse.messages)) {
                    response.playerResponse.messages = response.playerResponse.messages.filter(function (m) {
                        return !(m && (m.youThereRenderer || m.youThereData));
                    });
                }
                if (response.playerResponse.playerConfig && response.playerResponse.playerConfig.youThereConfig) {
                    delete response.playerResponse.playerConfig.youThereConfig;
                }
            }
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
                syncQuickNavBar();
                syncPlayerButtonStates();
                // Keep YouTube's Last Active Client Time fresh so "Continue watching?" never pauses playback
                var playingVid = document.querySelector ? document.querySelector("video") : null;
                if (playingVid && !playingVid.paused) {
                    try { window._lact = Date.now(); } catch (eLact) {}
                }
                var youThere = document.querySelector ? document.querySelector("ytlr-you-there-renderer") : null;
                if (youThere) {
                    var yesBtn = youThere.querySelector("ytlr-button, [role='button'], button");
                    if (yesBtn && typeof yesBtn.click === "function") {
                        try { yesBtn.click(); } catch (eYt) {}
                    }
                }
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
            showPlayerToast((seekBurstTotal > 0 ? "+" : "") + seekBurstTotal + "s", dir < 0 ? "left" : "right");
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

    // ---- Appearance: On-screen TV Clock (menus + active player controls; hidden in fullscreen video) ---
    var CLOCK_KEY = "yt.leanback.default::YOUTV_APPEARANCE_CLOCK";
    var CLOCK_ALWAYS_KEY = "yt.leanback.default::YOUTV_APPEARANCE_CLOCK_ALWAYS";
    var CLOCK_FMT_KEY = "yt.leanback.default::YOUTV_APPEARANCE_CLOCK_FORMAT";
    var birdyClockEl = null;
    var lastClockText = "";
    var lastClockVisible = false;
    var clockSettingsDirty = true;
    var cachedClockEnabled = false;
    var cachedClockAlways = false;
    var cachedClockFmt = "12h";

    function refreshClockSettings() {
        clockSettingsDirty = false;
        cachedClockEnabled = false;
        cachedClockAlways = false;
        cachedClockFmt = "12h";
        try {
            var r1 = localStorage.getItem(CLOCK_KEY);
            if (r1) {
                var p1 = JSON.parse(r1);
                cachedClockEnabled = p1 === true || (p1 && p1.data === true);
            }
            if (!cachedClockEnabled) return;
            var r2 = localStorage.getItem(CLOCK_ALWAYS_KEY);
            if (r2) {
                var p2 = JSON.parse(r2);
                cachedClockAlways = p2 === true || (p2 && p2.data === true);
            }
            var r3 = localStorage.getItem(CLOCK_FMT_KEY);
            if (r3) {
                var p3 = JSON.parse(r3);
                var val = typeof p3 === "string" ? p3 : (p3 && typeof p3.data === "string" ? p3.data : "12h");
                cachedClockFmt = val === "24h" ? "24h" : "12h";
            }
        } catch (e) {}
    }

    function isClockEnabled() {
        if (clockSettingsDirty) refreshClockSettings();
        return cachedClockEnabled;
    }

    function getClockFormat() {
        if (clockSettingsDirty) refreshClockSettings();
        return cachedClockFmt;
    }

    function formatCurrentTime() {
        var h, m;
        if (typeof window !== "undefined" && typeof window.__birdyTzOffsetMin === "number" && isFinite(window.__birdyTzOffsetMin)) {
            var shifted = new Date(Date.now() + window.__birdyTzOffsetMin * 60000);
            h = shifted.getUTCHours();
            m = shifted.getUTCMinutes();
        } else {
            var now = new Date();
            h = now.getHours();
            m = now.getMinutes();
        }
        var mm = m < 10 ? ("0" + m) : String(m);
        if (getClockFormat() === "24h") {
            var hh24 = h < 10 ? ("0" + h) : String(h);
            return hh24 + ":" + mm;
        }
        var ampm = h >= 12 ? "PM" : "AM";
        var h12 = h % 12;
        if (h12 === 0) h12 = 12;
        return h12 + ":" + mm + " " + ampm;
    }

    function isElementTreeVisible(el) {
        if (!el || !el.getBoundingClientRect) return false;
        var vw = window.innerWidth || 1920;
        var vh = window.innerHeight || 1080;
        var r = el.getBoundingClientRect();
        if (r.width <= 20 || r.height <= 20) return false;
        if (r.right <= 10 || r.left >= vw - 10 || r.bottom <= 10 || r.top >= vh - 10) return false;
        var cur = el;
        var hops = 0;
        while (cur && cur !== document.documentElement && hops < 7) {
            if (window.getComputedStyle) {
                var cs = window.getComputedStyle(cur);
                if (cs.display === "none" || cs.visibility === "hidden" || parseFloat(cs.opacity) < 0.15) return false;
            }
            cur = cur.parentElement;
            hops++;
        }
        return true;
    }

    function isClockAlwaysOn() {
        if (clockSettingsDirty) refreshClockSettings();
        return cachedClockAlways;
    }

    function shouldShowClock() {
        if (!isClockEnabled()) return false;
        if (isClockAlwaysOn()) return true;
        if (typeof document === "undefined") return false;
        try {
            // Always show in BirdyTV Settings Hub, Search, or any open menu/overlay
            var hub = document.getElementById("birdytv-settings-hub");
            if (hub && hub.style.display !== "none" && hub.offsetParent !== null) return true;
            if (document.getElementById("birdy-queue-drawer-backdrop") ||
                document.getElementById("birdy-dim-drawer") ||
                document.getElementById("birdy-custom-speed-drawer")) {
                return true;
            }
            var h = String(location.hash || "").toLowerCase();
            var isVideoPage = h.indexOf("watch") !== -1 || h.indexOf("shorts") !== -1;
            if (!isVideoPage) return true; // Home, Subscriptions, Library, Search, Settings menus
            if (isSearchVisibleNow()) return true;
            if (quickNavFocused) return true;
            // On video playback: show ONLY when player controls or suggested videos or native menu are visible
            var tc = document.querySelector("ytlr-transport-controls, ytlr-transport-controls-renderer");
            if (tc && isElementTreeVisible(tc)) return true;
            var pv = document.querySelector("ytlr-pivot");
            if (pv && isElementTreeVisible(pv)) return true;
            var panel = document.querySelector("ytlr-overlay-panel, ytlr-dialog, ytlr-dialog-renderer, ytlr-engagement-panel-section-list-renderer, ytlr-multi-page-menu-renderer");
            if (panel && isElementTreeVisible(panel)) return true;
        } catch (e) {}
        return false;
    }

    function ensureClockElement() {
        if (birdyClockEl && birdyClockEl.parentNode) return birdyClockEl;
        if (typeof document === "undefined") return null;
        var root = document.body || document.documentElement;
        if (!root) return null;
        var el = document.createElement("div");
        el.id = "birdy-tv-clock";
        el.style.cssText =
            "position:fixed;top:30px;right:46px;z-index:2147483644;pointer-events:none;" +
            "padding:7px 20px;border-radius:999px;background:rgba(15,15,15,0.56);" +
            "font-family:Roboto,'YouTube Sans',Arial,sans-serif;font-size:26px;font-weight:600;" +
            "color:rgba(255,255,255,0.94);letter-spacing:0.4px;" +
            "text-shadow:0 1px 4px rgba(0,0,0,0.8);opacity:0;transition:opacity 0.22s ease;";
        root.appendChild(el);
        birdyClockEl = el;
        return el;
    }

    function syncBirdyClock(forceRefresh) {
        if (forceRefresh) clockSettingsDirty = true;
        if (typeof document !== "undefined" && document.hidden && !forceRefresh) return;
        if (!isClockEnabled()) {
            if (birdyClockEl && birdyClockEl.parentNode) {
                try { birdyClockEl.parentNode.removeChild(birdyClockEl); } catch (e) {}
            }
            birdyClockEl = null;
            lastClockText = "";
            lastClockVisible = false;
            return;
        }
        var el = ensureClockElement();
        if (!el) return;
        var vis = shouldShowClock();
        if (vis) {
            var txt = formatCurrentTime();
            if (txt !== lastClockText) {
                el.textContent = txt;
                lastClockText = txt;
            }
        }
        if (vis !== lastClockVisible) {
            el.style.opacity = vis ? "1" : "0";
            lastClockVisible = vis;
        }
    }

    if (typeof window !== "undefined") {
        window.birdySyncClock = function () { syncBirdyClock(true); };
        if (!window.__birdyClockTimer && typeof setInterval === "function") {
            syncBirdyClock(true);
            window.__birdyClockTimer = setInterval(function () { syncBirdyClock(false); }, 350);
            if (typeof window.addEventListener === "function") {
                window.addEventListener("hashchange", function () { setTimeout(function () { syncBirdyClock(false); }, 120); });
                window.addEventListener("keydown", function () { setTimeout(function () { syncBirdyClock(false); }, 90); }, true);
            }
        }
    }

    // ---- Appearance: Dark Gradient App Themes (Presets + Custom Color) ------------------------
    var THEME_KEY = "yt.leanback.default::YOUTV_APPEARANCE_THEME";
    var THEME_HSL_KEY = "yt.leanback.default::YOUTV_APPEARANCE_THEME_HSL";
    var THEME_STYLE_ID = "birdy-appearance-theme-style";
    var THEME_PRESETS = {
        midnight: [220, 78, 42],
        purple: [272, 72, 42],
        forest: [152, 68, 36]
    };

    function readThemeString(key, def) {
        try {
            var raw = localStorage.getItem(key);
            if (!raw) return def;
            var p = JSON.parse(raw);
            if (typeof p === "string") return p;
            if (p && typeof p.data === "string") return p.data;
        } catch (e) {}
        return def;
    }

    function parseThemeHsl(raw) {
        var parts = String(raw || "220,75,45").split(",");
        var h = parseInt(parts[0], 10);
        var s = parseInt(parts[1], 10);
        var l = parseInt(parts[2], 10);
        if (!isFinite(h)) h = 220;
        if (!isFinite(s)) s = 75;
        if (!isFinite(l)) l = 45;
        h = ((h % 360) + 360) % 360;
        s = Math.max(0, Math.min(100, s));
        l = Math.max(15, Math.min(85, l));
        return [h, s, l];
    }

    function clampNum(v, lo, hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    function buildThemeColors(theme, hsl) {
        if (theme === "amoled") {
            return { top: "#121216", mid: "#050507", base: "#000000" };
        }
        var h = hsl[0];
        var s = hsl[1];
        var l = hsl[2];
        var dTopL = clampNum(Math.round(l * 0.62), 16, 42);
        var dMidS = clampNum(Math.round(s * 0.72), 12, 82);
        var dMidL = clampNum(Math.round(l * 0.30), 10, 24);
        var dBaseS = clampNum(Math.round(s * 0.38), 6, 45);
        return {
            top: "hsl(" + h + "," + s + "%," + dTopL + "%)",
            mid: "hsl(" + h + "," + dMidS + "%," + dMidL + "%)",
            base: "hsl(" + h + "," + dBaseS + "%,6%)"
        };
    }

    function buildThemeGradient(theme, hsl) {
        var c = buildThemeColors(theme, hsl);
        return "linear-gradient(135deg, " + c.top + " 0%, " + c.mid + " 46%, " + c.base + " 100%)";
    }

    function isVideoPlaybackRoute() {
        try {
            var h = String(location.hash || "").toLowerCase();
            if (h.indexOf("watch") !== -1 || h.indexOf("shorts") !== -1 || h.indexOf("reel") !== -1) return true;
            if (typeof window.birdyIsShortsPlayerActive === "function" && window.birdyIsShortsPlayerActive()) return true;
            // Only treat <video> as fullscreen playback if it covers the viewport (ignore small Home/Subs preview tiles)
            if (typeof document !== "undefined" && typeof document.querySelector === "function") {
                var vw = window.innerWidth || 1920;
                var vh = window.innerHeight || 1080;
                var v = document.querySelector("video");
                if (v && !v.paused && v.readyState >= 2) {
                    var r = v.getBoundingClientRect ? v.getBoundingClientRect() : null;
                    if (r && r.width >= vw * 0.85 && r.height >= vh * 0.85) return true;
                }
            }
        } catch (e) {}
        return false;
    }

    var clearedThemeSurfaces = [];

    function restoreClearedThemeSurfaces() {
        for (var i = 0; i < clearedThemeSurfaces.length; i++) {
            var el = clearedThemeSurfaces[i];
            if (el && el.style) {
                el.style.removeProperty("background-color");
                el.style.removeProperty("background-image");
            }
        }
        clearedThemeSurfaces = [];
    }

    function isOpaqueYtSurfaceBg(bg) {
        if (!bg || bg === "transparent" || bg === "rgba(0, 0, 0, 0)") return false;
        var m = /^rgba?\(\s*(\d+),\s*(\d+),\s*(\d+)(?:,\s*([\d.]+))?\s*\)/.exec(bg);
        if (!m) return false;
        var r = parseInt(m[1], 10);
        var g = parseInt(m[2], 10);
        var b = parseInt(m[3], 10);
        var a = m[4] !== undefined ? parseFloat(m[4]) : 1;
        if (a < 0.7) return false;
        return r <= 42 && g <= 42 && b <= 42;
    }

    function clearYtOpaqueSurfaces() {
        if (typeof document === "undefined" || typeof window.getComputedStyle !== "function") return;
        if (isVideoPlaybackRoute()) return;
        var vw = window.innerWidth || 1920;
        var vh = window.innerHeight || 1080;

        var seen = [];
        var samplePts = [
            [Math.round(vw * 0.08), Math.round(vh * 0.88)],
            [Math.round(vw * 0.92), Math.round(vh * 0.88)],
            [Math.round(vw * 0.50), Math.round(vh * 0.12)],
            [Math.round(vw * 0.50), Math.round(vh * 0.50)]
        ];
        if (typeof document.elementsFromPoint === "function") {
            for (var p = 0; p < samplePts.length; p++) {
                try {
                    var stack = document.elementsFromPoint(samplePts[p][0], samplePts[p][1]);
                    if (!stack) continue;
                    for (var s = 0; s < stack.length; s++) {
                        if (seen.indexOf(stack[s]) === -1) seen.push(stack[s]);
                    }
                } catch (e) {}
            }
        }

        for (var i = 0; i < seen.length; i++) {
            var el = seen[i];
            if (!el || el.nodeType !== 1) continue;
            var tag = el.tagName ? String(el.tagName).toLowerCase() : "";
            if (tag === "html" || tag === "body" || tag === "ytlr-app" || tag === "video" ||
                tag === "ytlr-watch-default" || tag === "ytlr-shorts-page" ||
                tag === "ytlr-transport-controls" || tag === "ytlr-player-overlay") {
                continue;
            }
            if (el.id && el.id.indexOf("birdy") === 0) continue;
            if (el.classList && el.classList.contains("birdy-yt-screen")) continue;
            if (el.closest && el.closest(".birdy-yt-screen, ytlr-watch-default, ytlr-shorts-page")) continue;

            if (!el.getBoundingClientRect) continue;
            var rect = el.getBoundingClientRect();
            if (rect.width < vw * 0.55 || rect.height < vh * 0.55) continue;

            var cs = window.getComputedStyle(el);
            if (!cs) continue;
            var hasDarkBg = isOpaqueYtSurfaceBg(cs.backgroundColor);
            var hasGradBg = cs.backgroundImage && cs.backgroundImage !== "none" &&
                (cs.backgroundImage.indexOf("gradient") !== -1);
            if (hasDarkBg || hasGradBg) {
                el.style.setProperty("background-color", "transparent", "important");
                el.style.setProperty("background-image", "none", "important");
                if (clearedThemeSurfaces.indexOf(el) === -1) clearedThemeSurfaces.push(el);
            }
        }
    }

    function clearPageThemeStyles(targets) {
        for (var r = 0; r < targets.length; r++) {
            if (targets[r] && targets[r].style) {
                targets[r].style.removeProperty("background");
                targets[r].style.removeProperty("background-image");
                targets[r].style.removeProperty("background-color");
            }
        }
    }

    var lastThemeStateKey = "";
    var lastSurfaceClearAt = 0;

    function syncBirdyTheme(previewOverride) {
        if (typeof document === "undefined" || typeof document.createElement !== "function") return;
        if (document.hidden && !previewOverride) return;
        var root = document.head || document.documentElement;
        if (!root || typeof root.appendChild !== "function") return;

        var theme = previewOverride && previewOverride.theme !== undefined
            ? previewOverride.theme
            : readThemeString(THEME_KEY, "default");
        var hsl = previewOverride && previewOverride.hsl
            ? previewOverride.hsl
            : (THEME_PRESETS[theme] || parseThemeHsl(readThemeString(THEME_HSL_KEY, "220,75,45")));
        var inVideo = isVideoPlaybackRoute();
        var hubScreen = typeof document.querySelector === "function"
            ? document.querySelector(".birdy-yt-screen")
            : null;
        var hubVisible = !!(hubScreen && hubScreen.classList && hubScreen.classList.contains("show"));
        var stateKey = theme + "|" + hsl.join(",") + "|" + (inVideo ? "1" : "0") + "|" + (hubVisible ? "1" : "0");

        if (!previewOverride && stateKey === lastThemeStateKey) {
            if (theme !== "default" && !inVideo) {
                var nowTs = Date.now();
                if (nowTs - lastSurfaceClearAt >= 3000) {
                    lastSurfaceClearAt = nowTs;
                    try { clearYtOpaqueSurfaces(); } catch (e) {}
                }
            }
            return;
        }
        lastThemeStateKey = previewOverride ? "" : stateKey;

        var styleEl = typeof document.getElementById === "function"
            ? document.getElementById(THEME_STYLE_ID)
            : null;
        var ytApp = typeof document.querySelector === "function"
            ? document.querySelector("ytlr-app")
            : null;

        // Default theme = zero CSS / zero overhead
        if (theme === "default") {
            if (styleEl) styleEl.textContent = "";
            if (currentThemeCss) {
                currentThemeCss = "";
                flushPlayerSheet();
            }
            restoreClearedThemeSurfaces();
            clearPageThemeStyles([hubScreen, document.body, document.documentElement, ytApp]);
            return;
        }

        var colors = buildThemeColors(theme, hsl);
        var grad = "linear-gradient(135deg, " + colors.top + " 0%, " + colors.mid + " 46%, " + colors.base + " 100%)";

        // Always style BirdyTV Settings Hub
        if (hubScreen && hubScreen.style) {
            hubScreen.style.setProperty("background", grad, "important");
            hubScreen.style.setProperty("background-color", colors.base, "important");
            hubScreen.style.setProperty("background-image", grad, "important");
        }

        // CRITICAL for Cobalt: hardware <video> renders BEHIND the webview via punch-through transparency!
        // Never paint an opaque background on html/body/ytlr-app while fullscreen video/Shorts playback is active.
        if (inVideo) {
            if (styleEl) styleEl.textContent = "";
            if (currentThemeCss) {
                currentThemeCss = "";
                flushPlayerSheet();
            }
            restoreClearedThemeSurfaces();
            clearPageThemeStyles([document.body, document.documentElement, ytApp]);
            return;
        }

        if (!styleEl) {
            styleEl = document.createElement("style");
            styleEl.id = THEME_STYLE_ID;
            root.appendChild(styleEl);
        }

        var pageTargets = [document.documentElement, document.body, ytApp];
        for (var tIdx = 0; tIdx < pageTargets.length; tIdx++) {
            if (pageTargets[tIdx] && pageTargets[tIdx].style) {
                pageTargets[tIdx].style.setProperty("background", grad, "important");
                pageTargets[tIdx].style.setProperty("background-color", colors.base, "important");
                pageTargets[tIdx].style.setProperty("background-image", grad, "important");
            }
        }
        lastSurfaceClearAt = Date.now();
        try { clearYtOpaqueSurfaces(); } catch (e) {}

        var css =
            ":root, html, body, ytlr-app {" +
            "  --yt-spec-base-background: transparent !important;" +
            "  --ytlr-background-color: transparent !important;" +
            "}" +
            "html, body, ytlr-app, html body .birdy-yt-screen {" +
            "  background-color: " + colors.base + " !important;" +
            "  background-image: " + grad + " !important;" +
            "}" +
            "ytlr-app [class*='background'], ytlr-browse-page, ytlr-tv-browse-renderer, " +
            "ytlr-tv-surface-content-renderer, ytlr-section-list-renderer, ytlr-shelf-renderer, " +
            "ytlr-grid-renderer, ytlr-browse-response-renderer, ytlr-two-column-browse-results-renderer, " +
            "ytlr-feed-nudge-renderer, ytlr-guide-renderer, ytlr-guide-section-renderer, " +
            "ytlr-search-page, ytlr-search-container, ytlr-page-manager {" +
            "  background-color: transparent !important;" +
            "  background-image: none !important;" +
            "}" +
            "html body .birdy-yt-screen .birdy-yt-sidebar {" +
            "  background: rgba(0,0,0,0.28) !important;" +
            "}";

        styleEl.textContent = css;
        if (css !== currentThemeCss) {
            currentThemeCss = css;
            flushPlayerSheet();
        }
    }

    if (typeof window !== "undefined") {
        window.birdySyncTheme = syncBirdyTheme;
        window.birdyBuildThemeGradient = buildThemeGradient;
        syncBirdyTheme();
        if (typeof window.addEventListener === "function") {
            window.addEventListener("hashchange", function () {
                if (readThemeString(THEME_KEY, "default") !== "default") {
                    syncBirdyTheme();
                    setTimeout(function () { syncBirdyTheme(); }, 250);
                }
            });
        }
        if (typeof setInterval === "function") {
            setInterval(function () {
                if (readThemeString(THEME_KEY, "default") !== "default") {
                    syncBirdyTheme();
                }
            }, 600);
        }
    }
})();
