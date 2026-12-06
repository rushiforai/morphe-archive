// Auto-skip the "Who's watching?" account picker on app launch by automatically
// selecting the last chosen account. Only runs during initial startup so manually
// opening "Switch account" later still works normally.
(function () {
    if (typeof window === "undefined" || !window.youtv) return;
    if (window._birdyAccountAutoSkipInstalled) return;
    window._birdyAccountAutoSkipInstalled = true;

    var LAST_ACCOUNT_KEY = "yt.leanback.default::BIRDY_LAST_ACCOUNT";
    var SESSION_SKIPPED_KEY = "birdy_account_autoskipped";
    var STARTUP_WINDOW_MS = 25000;
    var startedAt = Date.now();
    var startupDone = false;
    try {
        if (typeof sessionStorage !== "undefined" && sessionStorage.getItem(SESSION_SKIPPED_KEY) === "1") {
            startupDone = true;
        }
    } catch (e) {}
    function markStartupDone() {
        startupDone = true;
        try {
            if (typeof sessionStorage !== "undefined") sessionStorage.setItem(SESSION_SKIPPED_KEY, "1");
        } catch (e) {}
    }
    var attempts = 0;
    var MAX_ATTEMPTS = 6;
    var lastAttemptAt = 0;

    var HEADING_RE = /who'?s\s+watching|qui[eé]n\s+est[aá]\s+viendo|qui\s+regarde|من\s+يشاهد|choose\s+an?\s+account|select\s+an?\s+account/i;
    var IGNORE_TILE_RE = /^(add\s+account|use\s+signed\s+out|sign\s+in|guest|kids|youtube\s+kids|remove|delete|settings|manage|añadir\s+cuenta|usar\s+sin\s+cuenta|invitado|ajouter\s+un\s+compte|utiliser\s+sans\s+compte|إضافة\s+حساب|الاستخدام\s+بدون\s+تسجيل|ضيف)$/i;

    function getSavedAccount() {
        try {
            return localStorage.getItem(LAST_ACCOUNT_KEY) || "";
        } catch (e) {
            return "";
        }
    }

    function saveAccount(name) {
        if (!name) return;
        var clean = String(name).replace(/\s+/g, " ").trim();
        if (!clean || clean.length > 80 || IGNORE_TILE_RE.test(clean)) return;
        try {
            localStorage.setItem(LAST_ACCOUNT_KEY, clean);
        } catch (e) {}
    }

    function isWhoIsWatchingScreen() {
        if (typeof document === "undefined") return false;
        var hash = (typeof location !== "undefined" && location.hash) ? location.hash : "";
        if (/who_is_watching|FEwho_is_watching|account_selector|profile_picker/i.test(hash)) {
            return true;
        }
        if (document.querySelector("ytlr-who-is-watching, ytlr-account-selector, ytlr-account-picker, [idomkey*='who-is-watching'], [idomkey*='account-selector']")) {
            return true;
        }
        var headings = document.querySelectorAll("h1, h2, yt-formatted-string, ytlr-formatted-string, [idomkey='title'], [idomkey='header']");
        for (var i = 0; i < headings.length; i++) {
            var txt = (headings[i].textContent || "").trim();
            if (txt && txt.length < 60 && HEADING_RE.test(txt)) {
                var r = headings[i].getBoundingClientRect ? headings[i].getBoundingClientRect() : null;
                if (!r || (r.width > 0 && r.height > 0)) return true;
            }
        }
        return false;
    }

    function isMainAppLoaded() {
        var hash = (typeof location !== "undefined" && location.hash) ? location.hash : "";
        if (/^#\/(watch|shorts|search|settings)/i.test(hash)) return true;
        if (typeof document !== "undefined") {
            if (document.querySelector("ytlr-guide, ytlr-browse-section-list-renderer, #movie_player")) {
                if (!isWhoIsWatchingScreen()) return true;
            }
        }
        return false;
    }

    function extractTileLabel(el) {
        if (!el) return "";
        var aria = el.getAttribute && el.getAttribute("aria-label");
        if (aria && aria.trim()) return aria.trim();
        var txt = (el.textContent || "").replace(/\s+/g, " ").trim();
        return txt;
    }

    function findAccountTiles() {
        var nodes = document.querySelectorAll(
            "ytlr-who-is-watching ytlr-button, ytlr-account-selector ytlr-button, " +
            "ytlr-account-item-renderer, ytlr-profile-item-renderer, " +
            "ytlr-button, ytlr-button-renderer, [role='button']"
        );
        var out = [];
        for (var i = 0; i < nodes.length; i++) {
            var el = nodes[i];
            if (!el || (el.closest && el.closest("#birdytv-settings-hub"))) continue;
            var r = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
            if (r && (r.width < 60 || r.height < 60)) continue;
            var label = extractTileLabel(el);
            if (!label || label.length > 80) continue;
            if (IGNORE_TILE_RE.test(label) || HEADING_RE.test(label)) continue;
            if (/add\s+account|signed\s+out|guest|إضافة\s+حساب|añadir\s+cuenta|ajouter\s+un\s+compte/i.test(label)) continue;
            out.push({ el: el, label: label });
        }
        return out;
    }

    function triggerSelect(el) {
        try {
            if (typeof el.focus === "function") el.focus();
        } catch (e) {}
        try {
            if (typeof el.click === "function") el.click();
        } catch (e) {}
        try {
            var kd = new KeyboardEvent("keydown", { key: "Enter", code: "Enter", keyCode: 13, which: 13, bubbles: true, cancelable: true });
            var ku = new KeyboardEvent("keyup", { key: "Enter", code: "Enter", keyCode: 13, which: 13, bubbles: true, cancelable: true });
            el.dispatchEvent(kd);
            el.dispatchEvent(ku);
        } catch (e) {}
    }

    function tryAutoSelectAccount() {
        if (startupDone) return;
        var now = Date.now();
        if (now - startedAt > STARTUP_WINDOW_MS) {
            markStartupDone();
            return;
        }
        if (isMainAppLoaded()) {
            markStartupDone();
            return;
        }
        if (!isWhoIsWatchingScreen()) return;
        if (attempts >= MAX_ATTEMPTS) {
            markStartupDone();
            return;
        }
        if (now - lastAttemptAt < 450) return;

        var tiles = findAccountTiles();
        if (!tiles.length) return;

        var saved = getSavedAccount().toLowerCase();
        var chosen = null;

        // 1. Prefer the last chosen account saved in localStorage
        if (saved) {
            for (var i = 0; i < tiles.length; i++) {
                var tl = tiles[i].label.toLowerCase();
                if (tl === saved || tl.indexOf(saved) !== -1 || saved.indexOf(tl) !== -1) {
                    chosen = tiles[i];
                    break;
                }
            }
        }
        // 2. Otherwise pick the pre-focused account tile (YouTube pre-focuses last used)
        if (!chosen) {
            for (var j = 0; j < tiles.length; j++) {
                var el = tiles[j].el;
                if (el === document.activeElement ||
                    (el.classList && el.classList.contains("focused")) ||
                    (el.hasAttribute && el.hasAttribute("focused")) ||
                    (el.contains && document.activeElement && el.contains(document.activeElement))) {
                    chosen = tiles[j];
                    break;
                }
            }
        }
        // 3. Fallback to first real account tile
        if (!chosen) chosen = tiles[0];

        attempts++;
        lastAttemptAt = now;
        saveAccount(chosen.label);
        markStartupDone();
        youtv.report("account: auto-selecting '" + chosen.label + "' on launch (attempt " + attempts + ")");
        triggerSelect(chosen.el);
    }

    // Track manual account picks whenever the user intentionally switches accounts later
    if (typeof document !== "undefined" && typeof document.addEventListener === "function") {
        document.addEventListener("keydown", function (e) {
            var code = e.keyCode || e.which;
            if (code !== 13 && code !== 23 && code !== 66) return;
            if (!isWhoIsWatchingScreen()) return;
            var active = document.activeElement;
            var foc = document.querySelector(".focused, [focused]");
            var label = extractTileLabel(active) || extractTileLabel(foc);
            if (label) saveAccount(label);
        }, true);
        document.addEventListener("click", function (e) {
            if (!isWhoIsWatchingScreen()) return;
            var btn = e.target && e.target.closest ? e.target.closest("ytlr-button, ytlr-button-renderer, [role='button']") : e.target;
            var label = extractTileLabel(btn);
            if (label) saveAccount(label);
        }, true);
    }

    if (typeof setInterval === "function") {
        var poll = setInterval(function () {
            if (startupDone) {
                clearInterval(poll);
                return;
            }
            tryAutoSelectAccount();
        }, 250);
    }
})();
