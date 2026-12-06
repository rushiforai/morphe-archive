// Video Queue & Long-Press Action Menu for "More Videos" (and video tiles).
// Hold OK (~500ms) on any video tile in the "More videos" shelf under the player
// (or Home/Search tiles) to Play Next, Add to Queue, or Play Now.
// Automatically plays the next queued video when the current video ends.
(function () {
    if (typeof window === "undefined" || !window.youtv) return;
    if (window._birdyQueueInstalled) return;
    window._birdyQueueInstalled = true;

    // Capture Cobalt's native H5vccRuntime.onDeepLink listeners at startup so we can
    // trigger 100% native, zero-reload, zero-black-screen SPA watch navigation!
    var nativeDeepLinkListeners = [];
    (function hookCobaltDeepLink() {
        try {
            var rt = window.h5vcc && window.h5vcc.runtime;
            var dl = rt && rt.onDeepLink;
            if (dl && typeof dl.addListener === "function" && !dl._birdyHooked) {
                dl._birdyHooked = true;
                var origAdd = dl.addListener.bind(dl);
                dl.addListener = function (cb) {
                    if (typeof cb === "function" && nativeDeepLinkListeners.indexOf(cb) === -1) {
                        nativeDeepLinkListeners.push(cb);
                    }
                    return origAdd.apply(this, arguments);
                };
            }
        } catch (e) {}
    })();

    var STORAGE_PREFIX = "yt.leanback.default::";
    var QUEUE_STORAGE_KEY = STORAGE_PREFIX + "BIRDY_VIDEO_QUEUE";
    var QUEUE_BTN_SETTING_KEY = STORAGE_PREFIX + "YOUTV_PLAYER_SHOW_QUEUE";
    var LONGPRESS_SETTING_KEY = STORAGE_PREFIX + "YOUTV_PLAYER_QUEUE_LONGPRESS";
    var PLAYER_MASTER_KEY = STORAGE_PREFIX + "YOUTV_PLAYER";
    var MAX_QUEUE = 50;
    var MAX_META_CACHE = 400;

    var metaById = Object.create(null);
    var metaByTitle = Object.create(null);
    var metaOrder = [];

    function rememberMeta(videoId, title, channel) {
        if (!videoId || typeof videoId !== "string" || videoId.length !== 11) return;
        var cleanTitle = title ? String(title).replace(/\s+/g, " ").trim() : "";
        var cleanChan = channel ? String(channel).replace(/\s+/g, " ").trim() : "";
        if (!Object.prototype.hasOwnProperty.call(metaById, videoId)) {
            metaOrder.push(videoId);
            while (metaOrder.length > MAX_META_CACHE) {
                var old = metaOrder.shift();
                var oldEntry = metaById[old];
                if (oldEntry && oldEntry.title && metaByTitle[oldEntry.title.toLowerCase()] === oldEntry) {
                    delete metaByTitle[oldEntry.title.toLowerCase()];
                }
                delete metaById[old];
            }
        }
        var entry = {
            videoId: videoId,
            title: cleanTitle || (metaById[videoId] && metaById[videoId].title) || videoId,
            channel: cleanChan || (metaById[videoId] && metaById[videoId].channel) || ""
        };
        metaById[videoId] = entry;
        if (entry.title && entry.title !== videoId) {
            metaByTitle[entry.title.toLowerCase()] = entry;
        }
    }

    function textOf(obj) {
        if (!obj) return "";
        if (typeof obj === "string") return obj;
        if (typeof obj.simpleText === "string") return obj.simpleText;
        if (Array.isArray(obj.runs)) {
            var s = "";
            for (var i = 0; i < obj.runs.length; i++) {
                if (obj.runs[i] && typeof obj.runs[i].text === "string") s += obj.runs[i].text;
            }
            return s;
        }
        return "";
    }

    var injectedMenuLogs = 0;

    function deepClone(obj, depth) {
        if (!obj || typeof obj !== "object" || depth > 16) return obj;
        if (Array.isArray(obj)) {
            var arr = [];
            for (var i = 0; i < obj.length; i++) arr.push(deepClone(obj[i], depth + 1));
            return arr;
        }
        var out = {};
        for (var k in obj) {
            if (Object.prototype.hasOwnProperty.call(obj, k)) {
                out[k] = deepClone(obj[k], depth + 1);
            }
        }
        return out;
    }

    function findWatchVideoId(obj, depth) {
        if (!obj || typeof obj !== "object" || depth > 8) return null;
        if (obj.watchEndpoint && typeof obj.watchEndpoint.videoId === "string" && obj.watchEndpoint.videoId.length === 11) {
            return obj.watchEndpoint.videoId;
        }
        if (typeof obj.addedVideoId === "string" && obj.addedVideoId.length === 11) {
            return obj.addedVideoId;
        }
        if (Array.isArray(obj)) {
            for (var i = 0; i < obj.length; i++) {
                var r = findWatchVideoId(obj[i], depth + 1);
                if (r) return r;
            }
            return null;
        }
        for (var k in obj) {
            if (!Object.prototype.hasOwnProperty.call(obj, k)) continue;
            var v = obj[k];
            if (v && typeof v === "object") {
                var res = findWatchVideoId(v, depth + 1);
                if (res) return res;
            }
        }
        return null;
    }

    function hasOtherActionMarker(obj, depth) {
        if (!obj || typeof obj !== "object" || depth > 8) return false;
        if (obj.playlistId === "WL" || typeof obj.addedVideoId === "string" ||
            obj.playlistEditEndpoint || obj.addToPlaylistServiceEndpoint ||
            obj.feedbackEndpoint || obj.browseEndpoint || obj.signalServiceEndpoint ||
            obj.openPopupAction || obj.showDialogCommand) return true;
        if (obj.iconType === "WATCH_LATER" || obj.iconType === "CLOCK" ||
            obj.iconType === "ADD_TO_PLAYLIST" || obj.iconType === "PLAYLIST_ADD" ||
            obj.iconType === "PLAYLIST_ADD_CHECK" || obj.iconType === "NOT_INTERESTED") return true;
        if (Array.isArray(obj)) {
            for (var i = 0; i < obj.length; i++) {
                if (hasOtherActionMarker(obj[i], depth + 1)) return true;
            }
            return false;
        }
        for (var k in obj) {
            if (!Object.prototype.hasOwnProperty.call(obj, k)) continue;
            var v = obj[k];
            if (v && typeof v === "object" && hasOtherActionMarker(v, depth + 1)) return true;
        }
        return false;
    }

    function hasBirdyQueueItem(arr) {
        for (var i = 0; i < arr.length; i++) {
            var it = arr[i];
            if (!it || typeof it !== "object") continue;
            for (var k in it) {
                var sub = it[k];
                if (sub && typeof sub === "object" &&
                    (sub.itemId === "BIRDY_QUEUE_PLAY_NEXT" || sub.itemId === "BIRDY_QUEUE_ADD_END")) {
                    return true;
                }
            }
        }
        return false;
    }

    function setLabelOnTextObj(tObj, label) {
        if (!tObj || typeof tObj !== "object") return { runs: [{ text: label }] };
        if (typeof tObj.simpleText === "string") return { simpleText: label };
        if (Array.isArray(tObj.runs)) return { runs: [{ text: label }] };
        return { runs: [{ text: label }] };
    }

    function makeNativeMenuClone(templateItem, label, itemId) {
        var clone = deepClone(templateItem, 0);
        function patchNode(n, depth) {
            if (!n || typeof n !== "object" || depth > 6) return;
            if (Array.isArray(n)) {
                for (var i = 0; i < n.length; i++) patchNode(n[i], depth + 1);
                return;
            }
            if (n.text && typeof n.text === "object") n.text = setLabelOnTextObj(n.text, label);
            if (n.title && typeof n.title === "object") n.title = setLabelOnTextObj(n.title, label);
            if (typeof n.tooltip === "string") n.tooltip = label;
            if (n.accessibility && typeof n.accessibility === "object" && typeof n.accessibility.label === "string") {
                n.accessibility.label = label;
            }
            if (n.accessibilityData && n.accessibilityData.accessibilityData &&
                typeof n.accessibilityData.accessibilityData.label === "string") {
                n.accessibilityData.accessibilityData.label = label;
            }
            if (n.text || n.title) {
                n.itemId = itemId;
                n.accessibility = { label: label };
                n.accessibilityData = { accessibilityData: { label: label } };
            }
            delete n.navigationEndpoint;
            delete n.serviceEndpoint;
            delete n.serviceEndpoints;
            delete n.onSelectCommand;
            delete n.command;
            delete n.commands;
            delete n.trackingParams;
            for (var k in n) {
                if (!Object.prototype.hasOwnProperty.call(n, k)) continue;
                if (k === "text" || k === "title" || k === "accessibility" || k === "accessibilityData") continue;
                var c = n[k];
                if (c && typeof c === "object") patchNode(c, depth + 1);
            }
        }
        patchNode(clone, 0);
        return clone;
    }

    function isMenuButtonItem(item) {
        if (!item || typeof item !== "object") return false;
        return !!(item.buttonRenderer || item.tileButtonRenderer || item.overlayMenuItemRenderer ||
            item.menuNavigationItemRenderer || item.menuServiceItemRenderer ||
            item.listItemViewModel || item.compactLinkRenderer);
    }

    function tryInjectNativeMenu(arr) {
        if (!Array.isArray(arr) || arr.length < 2 || arr.length > 15) return false;
        if (!isMenuButtonItem(arr[0])) return false;
        if (hasBirdyQueueItem(arr)) return false;
        var playIdx = -1;
        var playVid = null;
        var hasOtherAction = false;
        for (var i = 0; i < arr.length; i++) {
            var item = arr[i];
            if (!item || typeof item !== "object") continue;
            var v = findWatchVideoId(item, 0);
            if (playIdx === -1 && v && !item.playlistEditEndpoint) {
                playIdx = i;
                playVid = v;
            } else if (hasOtherActionMarker(item, 0)) {
                hasOtherAction = true;
            }
        }
        if (playIdx === -1 || !hasOtherAction || !playVid) return false;
        var playNextLabel = youtv.t("queue.action.play_next") || "Play next";
        var addEndLabel = youtv.t("queue.action.add") || "Add to queue";
        var playNextBtn = makeNativeMenuClone(arr[playIdx], playNextLabel, "BIRDY_QUEUE_PLAY_NEXT");
        var addEndBtn = makeNativeMenuClone(arr[playIdx], addEndLabel, "BIRDY_QUEUE_ADD_END");
        arr.splice(playIdx + 1, 0, playNextBtn, addEndBtn);
        if (injectedMenuLogs < 3) {
            injectedMenuLogs++;
            youtv.report("queue: injected native menu items for " + playVid + " (keys=" + Object.keys(arr[playIdx]).join(",") + ")");
        }
        return true;
    }

    function injectMenuInPanelResponse(response) {
        if (!response || typeof response !== "object") return;
        function walkPanel(node, depth) {
            if (!node || typeof node !== "object" || depth > 24) return;
            if (Array.isArray(node)) {
                if (tryInjectNativeMenu(node)) return;
                for (var i = 0; i < node.length; i++) walkPanel(node[i], depth + 1);
                return;
            }
            for (var k in node) {
                if (!Object.prototype.hasOwnProperty.call(node, k)) continue;
                // Skip huge non-menu subtrees
                if (k === "trackingParams" || k === "loggingDirectives" || k === "thumbnails" || k === "responseContext") continue;
                var child = node[k];
                if (child && typeof child === "object") walkPanel(child, depth + 1);
            }
        }
        walkPanel(response, 0);
    }

    function indexResponseVideos(response) {
        if (!response || typeof response !== "object") return;
        function walk(node, depth) {
            if (!node || typeof node !== "object" || depth > 18) return;
            if (Array.isArray(node)) {
                for (var i = 0; i < node.length; i++) walk(node[i], depth + 1);
                return;
            }
            // tileRenderer (primary YouTube TV video card in Home, Search, and More Videos)
            if (node.tileRenderer && typeof node.tileRenderer === "object") {
                var tr = node.tileRenderer;
                var vid = tr.onSelectCommand && tr.onSelectCommand.watchEndpoint && tr.onSelectCommand.watchEndpoint.videoId;
                if (!vid && tr.navigationEndpoint && tr.navigationEndpoint.watchEndpoint) {
                    vid = tr.navigationEndpoint.watchEndpoint.videoId;
                }
                if (vid) {
                    var meta = tr.metadata && tr.metadata.tileMetadataRenderer;
                    var title = meta ? textOf(meta.title) : "";
                    var chan = "";
                    if (meta && Array.isArray(meta.lines) && meta.lines[0]) {
                        var lr = meta.lines[0].lineRenderer;
                        if (lr && Array.isArray(lr.items) && lr.items[0] && lr.items[0].lineItemRenderer) {
                            chan = textOf(lr.items[0].lineItemRenderer.text);
                        }
                    }
                    rememberMeta(vid, title, chan);
                }
                return;
            }
            // gridVideoRenderer / videoRenderer / compactVideoRenderer
            var vr = node.gridVideoRenderer || node.videoRenderer || node.compactVideoRenderer;
            if (vr && typeof vr === "object" && vr.videoId) {
                rememberMeta(vr.videoId, textOf(vr.title), textOf(vr.shortBylineText || vr.longBylineText || vr.ownerText));
                return;
            }
            // lockupViewModel
            if (node.lockupViewModel && typeof node.lockupViewModel === "object") {
                var lvm = node.lockupViewModel;
                var lvid = lvm.contentId;
                if (lvid && lvid.length === 11) {
                    var ltitle = lvm.metadata && lvm.metadata.lockupMetadataViewModel &&
                        lvm.metadata.lockupMetadataViewModel.title && lvm.metadata.lockupMetadataViewModel.title.content;
                    rememberMeta(lvid, ltitle || "", "");
                }
                return;
            }
            for (var k in node) {
                if (!Object.prototype.hasOwnProperty.call(node, k)) continue;
                if (k === "trackingParams" || k === "loggingDirectives" || k === "responseContext" || k === "onLongPressCommand") continue;
                var child = node[k];
                if (child && typeof child === "object") walk(child, depth + 1);
            }
        }
        walk(response, 0);
    }

    function parseBoolRaw(raw, defaultVal) {
        if (!raw) return defaultVal;
        if (raw === "true" || raw.indexOf('"data":true') !== -1 || raw.indexOf('"data": true') !== -1) return true;
        if (raw === "false" || raw.indexOf('"data":false') !== -1 || raw.indexOf('"data": false') !== -1) return false;
        return defaultVal;
    }

    function isLongPressMenuEnabled() {
        try {
            if (!parseBoolRaw(localStorage.getItem(PLAYER_MASTER_KEY), true)) return false;
            return parseBoolRaw(localStorage.getItem(LONGPRESS_SETTING_KEY), false);
        } catch (e) {
            return false;
        }
    }

    function isQueueEnabled() {
        try {
            if (!parseBoolRaw(localStorage.getItem(PLAYER_MASTER_KEY), true)) return false;
            return parseBoolRaw(localStorage.getItem(QUEUE_BTN_SETTING_KEY), false) ||
                parseBoolRaw(localStorage.getItem(LONGPRESS_SETTING_KEY), false);
        } catch (e) {
            return false;
        }
    }

    function loadQueue() {
        try {
            try { localStorage.removeItem(QUEUE_STORAGE_KEY); } catch (e0) {}
            var raw = sessionStorage.getItem(QUEUE_STORAGE_KEY);
            if (!raw) return [];
            var arr = JSON.parse(raw);
            return Array.isArray(arr) ? arr : [];
        } catch (e) {
            return [];
        }
    }

    function syncQueueVisibility() {
        try {
            if (typeof document !== "undefined" && document.documentElement) {
                document.documentElement.classList.toggle("birdy-queue-empty", queue.length === 0);
            }
            if (typeof window.birdySyncQueueButton === "function") {
                window.birdySyncQueueButton();
            }
        } catch (e) {}
    }

    function saveQueue(arr) {
        try {
            sessionStorage.setItem(QUEUE_STORAGE_KEY, JSON.stringify(arr.slice(0, MAX_QUEUE)));
        } catch (e) {}
        syncQueueVisibility();
    }

    var queue = loadQueue();
    syncQueueVisibility();

    function notifyToast(msg) {
        if (typeof window.birdyShowPlayerToast === "function") {
            window.birdyShowPlayerToast(msg);
        }
    }

    function playVideoItem(item) {
        if (!item || !item.videoId) return;
        var targetId = item.videoId;
        youtv.report("queue: play " + targetId + " (dlListeners=" + nativeDeepLinkListeners.length + ")");

        // 1. Best path: invoke Cobalt's native H5vccRuntime.onDeepLink listener directly!
        //    Triggers YouTube TV's own in-memory SPA watch router with 0ms reload and 0 black screen.
        var usedDeepLink = false;
        if (nativeDeepLinkListeners.length > 0) {
            var dlUrl = "https://www.youtube.com/watch?v=" + encodeURIComponent(targetId);
            for (var i = 0; i < nativeDeepLinkListeners.length; i++) {
                try {
                    nativeDeepLinkListeners[i](dlUrl);
                    usedDeepLink = true;
                } catch (e0) {}
            }
        }

        // 2. Also nudge yt-navigate + hashchange if onDeepLink wasn't hooked
        if (!usedDeepLink) {
            try {
                var appEl = document.querySelector("ytlr-app") || document.body || document;
                if (typeof CustomEvent === "function") {
                    appEl.dispatchEvent(new CustomEvent("yt-navigate", {
                        bubbles: true,
                        composed: true,
                        detail: { endpoint: { watchEndpoint: { videoId: targetId } } }
                    }));
                }
            } catch (e1) {}
            try {
                location.hash = "#/watch?v=" + encodeURIComponent(targetId);
            } catch (e2) {}
        }

        // 3. Fast fallback (750ms): if SPA router didn't switch the video, navigate directly via ?v=
        setTimeout(function () {
            try {
                var player = document.getElementById("movie_player") || document.querySelector(".html5-video-player");
                var cur = (player && typeof player.getVideoData === "function" && player.getVideoData()) ? player.getVideoData().video_id : null;
                if (cur !== targetId) {
                    location.replace("https://www.youtube.com/tv?v=" + encodeURIComponent(targetId));
                }
            } catch (e3) {}
        }, 750);
    }

    function addPlayNext(item) {
        if (!item || !item.videoId) return;
        queue = queue.filter(function (q) { return q.videoId !== item.videoId; });
        queue.unshift({ videoId: item.videoId, title: item.title || item.videoId, channel: item.channel || "" });
        if (queue.length > MAX_QUEUE) queue.length = MAX_QUEUE;
        saveQueue(queue);
        notifyToast(youtv.t("queue.toast.play_next") || "Added to play next");
        youtv.report("queue: play next " + item.videoId + " (size=" + queue.length + ")");
    }

    function addToEnd(item) {
        if (!item || !item.videoId) return;
        queue = queue.filter(function (q) { return q.videoId !== item.videoId; });
        queue.push({ videoId: item.videoId, title: item.title || item.videoId, channel: item.channel || "" });
        if (queue.length > MAX_QUEUE) queue.length = MAX_QUEUE;
        saveQueue(queue);
        notifyToast((youtv.t("queue.toast.added") || "Added to queue ({count})").replace("{count}", String(queue.length)));
        youtv.report("queue: added " + item.videoId + " (size=" + queue.length + ")");
    }

    function playNextFromQueue() {
        if (!queue.length) return false;
        var next = queue.shift();
        saveQueue(queue);
        youtv.report("queue: auto-playing next " + next.videoId + " (remaining=" + queue.length + ")");
        notifyToast((youtv.t("queue.toast.playing_next") || "Playing next: {title}").replace("{title}", next.title || next.videoId));
        setTimeout(function () {
            playVideoItem(next);
        }, 120);
        return true;
    }

    // Bind video ended event for automatic queue playback
    var lastEndedAt = 0;
    function onVideoEnded() {
        if (!isQueueEnabled() || !queue.length) return;
        var now = Date.now();
        if (now - lastEndedAt < 2500) return;
        lastEndedAt = now;
        playNextFromQueue();
    }

    function bindEndedListener() {
        if (typeof document === "undefined") return;
        var video = document.querySelector("video");
        if (video && !video._birdyQueueEndedBound) {
            video._birdyQueueEndedBound = true;
            video.addEventListener("ended", onVideoEnded);
            video.addEventListener("timeupdate", function () {
                if (!isQueueEnabled() || !queue.length) return;
                if (isFinite(video.duration) && video.duration > 5 && video.currentTime >= video.duration - 0.65) {
                    onVideoEnded();
                }
            });
        }
        var player = document.getElementById("movie_player") || document.querySelector(".html5-video-player");
        if (player && !player._birdyQueueStateBound && typeof player.addEventListener === "function") {
            player._birdyQueueStateBound = true;
            try {
                player.addEventListener("onStateChange", function (state) {
                    if (state === 0) onVideoEnded();
                });
            } catch (e) {}
        }
    }

    // ---- Extract Video Info from a Focused Tile Element ---------------------------------------
    function extractVideoFromTile(el) {
        if (!el || typeof el.closest !== "function") return null;
        if (el.closest("#birdytv-settings-hub, #birdy-queue-drawer, #birdy-queue-action-backdrop, #birdy-dim-drawer, #birdy-custom-speed-drawer, ytlr-transport-controls")) {
            return null;
        }
        var tile = el.closest("ytlr-tile-renderer, ytlr-video-renderer, ytlr-compact-video-renderer, ytlr-grid-video-renderer, [idomkey='tile'], ytlr-button") || el;
        // Must be inside a tile / shelf / pivot (More videos) / browse list — not a nav/settings button
        var inTileContext = !!(tile.closest && tile.closest(
            "ytlr-tile-renderer, ytlr-pivot, ytlr-watch-next, ytlr-shelf-renderer, ytlr-grid-renderer, ytlr-browse-section-list-renderer, ytlr-search-results"
        ));
        if (!inTileContext) return null;

        // 1. Best signal: thumbnail URL /vi/<11-char videoId>/
        var vid = null;
        var imgs = tile.querySelectorAll ? tile.querySelectorAll("img, [style*='ytimg'], [style*='/vi/']") : [];
        for (var i = 0; i < imgs.length; i++) {
            var src = (imgs[i].getAttribute && imgs[i].getAttribute("src")) ||
                (imgs[i].style && imgs[i].style.backgroundImage) || "";
            var m = /\/vi(?:_webp)?\/([A-Za-z0-9_-]{11})\//.exec(src);
            if (m) {
                vid = m[1];
                break;
            }
        }
        if (!vid && tile.innerHTML) {
            var mh = /\/vi(?:_webp)?\/([A-Za-z0-9_-]{11})\//.exec(tile.innerHTML);
            if (mh) vid = mh[1];
        }

        if (vid && metaById[vid]) {
            return metaById[vid];
        }

        // 2. Fallback: match by tile title text against indexed metadata
        var rawText = (tile.textContent || "").replace(/\s+/g, " ").trim();
        var aria = (tile.getAttribute && tile.getAttribute("aria-label")) || "";
        var candidates = [aria, rawText];
        var titleNodes = tile.querySelectorAll ? tile.querySelectorAll("yt-formatted-string, ytlr-formatted-string, [idomkey='title'], h3, span") : [];
        for (var t = 0; t < titleNodes.length; t++) {
            var tt = (titleNodes[t].textContent || "").replace(/\s+/g, " ").trim();
            if (tt && tt.length >= 3) candidates.push(tt);
        }
        for (var c = 0; c < candidates.length; c++) {
            var key = (candidates[c] || "").trim().toLowerCase();
            if (key && metaByTitle[key]) return metaByTitle[key];
        }

        if (vid) {
            var fallbackTitle = (aria || rawText || vid).slice(0, 80);
            return { videoId: vid, title: fallbackTitle, channel: "" };
        }
        return null;
    }

    // ---- Long-Press Action Menu (Play Next / Add to Queue / Play Now) -------------------------
    var actionBackdrop = null;
    var actionButtons = [];
    var actionFocusIdx = 0;
    var actionTargetVideo = null;

    function closeActionMenu() {
        if (!actionBackdrop) return;
        try {
            if (actionBackdrop.parentNode) actionBackdrop.parentNode.removeChild(actionBackdrop);
        } catch (e) {}
        actionBackdrop = null;
        actionButtons = [];
        actionTargetVideo = null;
    }

    function updateActionFocus(idx) {
        if (!actionButtons.length) return;
        actionFocusIdx = Math.max(0, Math.min(actionButtons.length - 1, idx));
        for (var i = 0; i < actionButtons.length; i++) {
            var b = actionButtons[i];
            var foc = i === actionFocusIdx;
            b.style.background = foc ? "#ffffff" : "rgba(255,255,255,0.08)";
            b.style.color = foc ? "#0f0f0f" : "#f1f1f1";
            b.style.fontWeight = foc ? "700" : "500";
        }
    }

    function openActionMenu(item) {
        if (!item || !item.videoId || typeof document === "undefined") return;
        closeActionMenu();
        closeQueueDrawer();
        actionTargetVideo = item;
        var root = document.body || document.documentElement;
        if (!root) return;

        var backdrop = document.createElement("div");
        backdrop.id = "birdy-queue-action-backdrop";
        backdrop.className = "birdy-dim-backdrop";
        backdrop.style.cssText =
            "position:fixed;inset:0;z-index:2147483647;background:rgba(0,0,0,0.6);" +
            "display:flex;align-items:center;justify-content:center;";

        var card = document.createElement("div");
        card.style.cssText =
            "width:560px;max-width:86vw;background:#161616;border:1px solid rgba(255,255,255,0.12);" +
            "border-radius:24px;box-shadow:0 24px 70px rgba(0,0,0,0.92);padding:32px;" +
            "display:flex;flex-direction:column;gap:12px;box-sizing:border-box;" +
            "font-family:Roboto,'YouTube Sans',Arial,sans-serif;";

        var header = document.createElement("div");
        header.textContent = item.title || item.videoId;
        header.style.cssText =
            "font-size:24px;font-weight:700;color:#ffffff;padding:0 6px 12px;" +
            "border-bottom:1px solid rgba(255,255,255,0.1);line-height:1.3;" +
            "display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;";
        card.appendChild(header);

        var actions = [
            { label: youtv.t("queue.action.play_next") || "Play next", run: function () { addPlayNext(item); } },
            { label: youtv.t("queue.action.add") || "Add to queue", run: function () { addToEnd(item); } },
            { label: youtv.t("queue.action.play_now") || "Play now", run: function () { playVideoItem(item); } }
        ];

        actionButtons = [];
        for (var i = 0; i < actions.length; i++) {
            (function (act) {
                var btn = document.createElement("div");
                btn.textContent = act.label;
                btn.style.cssText =
                    "display:flex;align-items:center;min-height:68px;padding:0 24px;" +
                    "border-radius:16px;font-size:22px;cursor:pointer;box-sizing:border-box;" +
                    "transition:background 0.12s,color 0.12s;";
                btn._run = act.run;
                btn.addEventListener("click", function (ev) {
                    if (ev.preventDefault) ev.preventDefault();
                    if (ev.stopPropagation) ev.stopPropagation();
                    act.run();
                    closeActionMenu();
                });
                card.appendChild(btn);
                actionButtons.push(btn);
            })(actions[i]);
        }

        backdrop.appendChild(card);
        root.appendChild(backdrop);
        actionBackdrop = backdrop;
        updateActionFocus(0);
        youtv.report("queue: opened long-press menu for " + item.videoId);
    }

    // ---- Queue Viewer Drawer (Play / Remove with Right / Clear Queue) -------------------------
    var queueBackdrop = null;
    var queueRows = [];
    var queueFocusIdx = 0;

    function closeQueueDrawer() {
        if (!queueBackdrop) return;
        try {
            if (queueBackdrop.parentNode) queueBackdrop.parentNode.removeChild(queueBackdrop);
        } catch (e) {}
        queueBackdrop = null;
        queueRows = [];
    }

    function updateQueueDrawerFocus(idx) {
        if (!queueRows.length) return;
        queueFocusIdx = Math.max(0, Math.min(queueRows.length - 1, idx));
        for (var i = 0; i < queueRows.length; i++) {
            var r = queueRows[i];
            var foc = i === queueFocusIdx;
            r.style.background = foc ? "#ffffff" : "rgba(255,255,255,0.08)";
            r.style.color = foc ? "#0f0f0f" : "#f1f1f1";
            var sub = r.querySelector("[data-birdy-q-sub]");
            if (sub) sub.style.color = foc ? "#383838" : "rgba(255,255,255,0.58)";
        }
        var target = queueRows[queueFocusIdx];
        if (target && typeof target.scrollIntoView === "function") {
            try { target.scrollIntoView({ block: "nearest", behavior: "smooth" }); } catch (e) {}
        }
    }

    function openQueueDrawer() {
        if (typeof document === "undefined") return;
        closeActionMenu();
        closeQueueDrawer();
        var root = document.body || document.documentElement;
        if (!root) return;

        var backdrop = document.createElement("div");
        backdrop.id = "birdy-queue-drawer-backdrop";
        backdrop.className = "birdy-dim-backdrop";
        backdrop.style.cssText =
            "position:fixed;inset:0;z-index:2147483647;background:rgba(0,0,0,0.5);" +
            "display:flex;justify-content:flex-end;align-items:stretch;";

        var drawer = document.createElement("div");
        drawer.id = "birdy-queue-drawer";
        drawer.style.cssText =
            "width:580px;max-width:52vw;height:100vh;background:#161616;" +
            "box-shadow:-12px 0 40px rgba(0,0,0,0.88);padding:40px 34px;" +
            "box-sizing:border-box;display:flex;flex-direction:column;gap:16px;" +
            "font-family:Roboto,'YouTube Sans',Arial,sans-serif;";

        var title = document.createElement("div");
        title.textContent = (youtv.t("queue.drawer.title") || "Queue") + (queue.length ? (" (" + queue.length + ")") : "");
        title.style.cssText = "font-size:32px;font-weight:700;color:#ffffff;padding:0 6px;flex-shrink:0;";
        drawer.appendChild(title);

        if (queue.length) {
            var hint = document.createElement("div");
            hint.textContent = youtv.t("queue.drawer.hint") || "OK: Play now  •  Right: Remove";
            hint.style.cssText = "font-size:16px;color:rgba(255,255,255,0.5);padding:0 6px 6px;flex-shrink:0;";
            drawer.appendChild(hint);
        }

        var list = document.createElement("div");
        list.style.cssText = "flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:10px;padding-right:4px;";
        drawer.appendChild(list);

        queueRows = [];
        if (!queue.length) {
            var empty = document.createElement("div");
            empty.textContent = youtv.t("queue.drawer.empty") || "Queue is empty. Hold OK on any video under More videos to add it.";
            empty.style.cssText = "font-size:20px;color:rgba(255,255,255,0.6);padding:24px 8px;line-height:1.5;";
            list.appendChild(empty);
        } else {
            for (var i = 0; i < queue.length; i++) {
                (function (entry, idx) {
                    var row = document.createElement("div");
                    row.style.cssText =
                        "display:flex;flex-direction:column;justify-content:center;gap:4px;" +
                        "min-height:82px;padding:14px 22px;border-radius:16px;cursor:pointer;flex-shrink:0;" +
                        "box-sizing:border-box;transition:background 0.12s,color 0.12s;";
                    var tEl = document.createElement("div");
                    tEl.textContent = (idx + 1) + ". " + (entry.title || entry.videoId);
                    tEl.style.cssText = "font-size:21px;font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;";
                    row.appendChild(tEl);
                    if (entry.channel) {
                        var cEl = document.createElement("div");
                        cEl.setAttribute("data-birdy-q-sub", "1");
                        cEl.textContent = entry.channel;
                        cEl.style.cssText = "font-size:16px;color:rgba(255,255,255,0.58);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;";
                        row.appendChild(cEl);
                    }
                    row._kind = "video";
                    row._idx = idx;
                    row.addEventListener("click", function () {
                        var picked = queue.splice(idx, 1)[0];
                        saveQueue(queue);
                        closeQueueDrawer();
                        if (picked) playVideoItem(picked);
                    });
                    list.appendChild(row);
                    queueRows.push(row);
                })(queue[i], i);
            }

            var clearBtn = document.createElement("div");
            clearBtn.textContent = youtv.t("queue.drawer.clear") || "Clear queue";
            clearBtn.style.cssText =
                "display:flex;align-items:center;justify-content:center;min-height:66px;padding:0 24px;" +
                "margin-top:8px;border-radius:16px;font-size:21px;font-weight:600;cursor:pointer;flex-shrink:0;" +
                "box-sizing:border-box;transition:background 0.12s,color 0.12s;";
            clearBtn._kind = "clear";
            clearBtn.addEventListener("click", function () {
                queue = [];
                saveQueue(queue);
                notifyToast(youtv.t("queue.toast.cleared") || "Queue cleared");
                closeQueueDrawer();
            });
            list.appendChild(clearBtn);
            queueRows.push(clearBtn);
        }

        backdrop.appendChild(drawer);
        root.appendChild(backdrop);
        queueBackdrop = backdrop;
        if (queueRows.length) updateQueueDrawerFocus(0);
    }

    // ---- Native Long-Press Menu Button Handler & Queue Drawer Controller ----------------------
    var lastNativeMenuActionAt = 0;

    function detectNativeQueueAction(el) {
        if (!el) return null;
        if (el.closest && el.closest("#birdytv-settings-hub, #birdy-queue-drawer, #birdy-queue-action-backdrop, #birdy-dim-drawer, #birdy-custom-speed-drawer")) {
            return null;
        }
        var playNextLabel = (youtv.t("queue.action.play_next") || "Play next").trim().toLowerCase();
        var addEndLabel = (youtv.t("queue.action.add") || "Add to queue").trim().toLowerCase();
        var cur = el;
        var steps = 0;
        while (cur && cur !== document.documentElement && steps < 6) {
            var aria = (cur.getAttribute && cur.getAttribute("aria-label") || "").trim().toLowerCase();
            if (aria === playNextLabel) return { action: "play_next", el: cur };
            if (aria === addEndLabel) return { action: "add_end", el: cur };
            var txt = (cur.textContent || "").replace(/\s+/g, " ").trim().toLowerCase();
            if (txt === playNextLabel) return { action: "play_next", el: cur };
            if (txt === addEndLabel) return { action: "add_end", el: cur };
            cur = cur.parentElement;
            steps++;
        }
        return null;
    }

    function extractVideoFromOpenNativeMenu(btnEl) {
        var vid = null;
        var panelRoot = null;
        // Walk UP from the clicked button until we hit the nearest ancestor container that has a /vi/<id>/ thumbnail.
        // That guarantees we read the native long-press menu's own thumbnail, never the background player or another shelf.
        var cur = btnEl ? btnEl.parentElement : null;
        while (cur && cur !== document.body && cur !== document.documentElement) {
            var nodes = cur.querySelectorAll ? cur.querySelectorAll("img, [style*='ytimg'], [style*='/vi/']") : [];
            for (var i = 0; i < nodes.length; i++) {
                var src = (nodes[i].getAttribute && nodes[i].getAttribute("src")) ||
                    (nodes[i].style && nodes[i].style.backgroundImage) || "";
                var m = /\/vi(?:_webp)?\/([A-Za-z0-9_-]{11})\//.exec(src);
                if (m) {
                    vid = m[1];
                    panelRoot = cur;
                    break;
                }
            }
            if (vid) break;
            if (cur.innerHTML && cur.innerHTML.length < 40000) {
                var mh = /\/vi(?:_webp)?\/([A-Za-z0-9_-]{11})\//.exec(cur.innerHTML);
                if (mh) {
                    vid = mh[1];
                    panelRoot = cur;
                    break;
                }
            }
            cur = cur.parentElement;
        }
        if (vid && metaById[vid]) return metaById[vid];

        // Fallback: match header text inside the panel against metaByTitle
        var root = panelRoot || (btnEl && btnEl.closest && btnEl.closest(
            "ytlr-overlay-panel, ytlr-overlay-panel-renderer, ytlr-overlay-stage, ytlr-modal-overlay, ytlr-dialog, [role='dialog'], ytlr-popup-container"
        )) || document.body;
        var texts = root.querySelectorAll ? root.querySelectorAll("yt-formatted-string, ytlr-formatted-string, h1, h2, h3, span") : [];
        for (var t = 0; t < texts.length; t++) {
            var key = (texts[t].textContent || "").replace(/\s+/g, " ").trim().toLowerCase();
            if (key && key.length >= 3 && metaByTitle[key]) return metaByTitle[key];
        }
        if (vid) {
            return { videoId: vid, title: vid, channel: "" };
        }
        return null;
    }

    function isNextPlayerButton(el) {
        if (!el) return false;
        if (el.closest && el.closest("#birdytv-settings-hub, #birdy-queue-drawer, #birdy-dim-drawer, #birdy-custom-speed-drawer")) {
            return false;
        }
        var cur = el;
        var steps = 0;
        while (cur && cur !== document.documentElement && steps < 6) {
            var aria = (cur.getAttribute && cur.getAttribute("aria-label") || "").trim().toLowerCase();
            if (aria === "next" || aria === "next video" || aria === "siguiente" || aria === "siguiente video" ||
                aria === "التالي" || aria === "الفيديو التالي" || aria === "suivant" || aria === "vidéo suivante") {
                return true;
            }
            var idom = (cur.getAttribute && (cur.getAttribute("idomkey") || cur.getAttribute("data-idomkey")) || "").toLowerCase();
            if (idom === "next" || idom === "next-button" || idom.indexOf("skip_next") !== -1) {
                return true;
            }
            cur = cur.parentElement;
            steps++;
        }
        return false;
    }

    function closeNativeOverlayMenu() {
        setTimeout(function () {
            try {
                var target = document.activeElement || document.body || document;
                var evDown = new KeyboardEvent("keydown", { key: "Escape", code: "Escape", keyCode: 27, which: 27, bubbles: true, cancelable: true });
                var evUp = new KeyboardEvent("keyup", { key: "Escape", code: "Escape", keyCode: 27, which: 27, bubbles: true, cancelable: true });
                target.dispatchEvent(evDown);
                target.dispatchEvent(evUp);
            } catch (e) {}
        }, 50);
    }

    function runNativeQueueAction(hit) {
        var now = Date.now();
        if (now - lastNativeMenuActionAt < 350) return;
        lastNativeMenuActionAt = now;
        var vInfo = extractVideoFromOpenNativeMenu(hit.el);
        if (vInfo) {
            if (hit.action === "play_next") addPlayNext(vInfo);
            else addToEnd(vInfo);
        } else {
            youtv.report("queue: could not resolve videoId from open native menu");
        }
        closeNativeOverlayMenu();
    }

    if (typeof document !== "undefined" && typeof document.addEventListener === "function") {
        document.addEventListener("click", function (e) {
            if (!isQueueEnabled()) return;
            var hit = detectNativeQueueAction(e.target);
            if (hit) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                runNativeQueueAction(hit);
                return;
            }
            if (queue.length > 0 && isNextPlayerButton(e.target)) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                playNextFromQueue();
            }
        }, true);

        document.addEventListener("keydown", function (e) {
            var code = e.keyCode || e.which;

            // 1. Queue Drawer navigation
            if (queueBackdrop) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                if (code === 38) updateQueueDrawerFocus(queueFocusIdx - 1);
                else if (code === 40) updateQueueDrawerFocus(queueFocusIdx + 1);
                else if (code === 39 && queueRows[queueFocusIdx] && queueRows[queueFocusIdx]._kind === "video") {
                    var rIdx = queueRows[queueFocusIdx]._idx;
                    queue.splice(rIdx, 1);
                    saveQueue(queue);
                    openQueueDrawer();
                    if (queueRows.length) updateQueueDrawerFocus(Math.min(rIdx, queueRows.length - 1));
                } else if (code === 13 || code === 23 || code === 66) {
                    var row = queueRows[queueFocusIdx];
                    if (row) {
                        if (row._kind === "clear") {
                            queue = [];
                            saveQueue(queue);
                            notifyToast(youtv.t("queue.toast.cleared") || "Queue cleared");
                            closeQueueDrawer();
                        } else if (row._kind === "video") {
                            var picked = queue.splice(row._idx, 1)[0];
                            saveQueue(queue);
                            closeQueueDrawer();
                            if (picked) playVideoItem(picked);
                        }
                    }
                } else if (code === 27 || code === 8 || code === 4 || code === 37) {
                    closeQueueDrawer();
                }
                return;
            }

            // 2. MediaTrackNext remote key when queue has items
            if ((code === 176 || code === 87) && isQueueEnabled() && queue.length > 0) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                playNextFromQueue();
                return;
            }

            // 3. OK pressed on our injected "Play next" / "Add to queue" buttons or the player's Next button
            if ((code === 13 || code === 23 || code === 66) && !e.repeat && isQueueEnabled()) {
                var hit = detectNativeQueueAction(document.activeElement);
                if (!hit) {
                    var focusedEls = document.querySelectorAll(".focused, [focused]");
                    for (var fi = focusedEls.length - 1; fi >= 0; fi--) {
                        hit = detectNativeQueueAction(focusedEls[fi]);
                        if (hit) break;
                    }
                }
                if (hit) {
                    if (e.preventDefault) e.preventDefault();
                    if (e.stopPropagation) e.stopPropagation();
                    if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                    runNativeQueueAction(hit);
                    return;
                }
                if (queue.length > 0) {
                    var nextBtn = isNextPlayerButton(document.activeElement);
                    if (!nextBtn) {
                        var focList = document.querySelectorAll(".focused, [focused]");
                        for (var ni = focList.length - 1; ni >= 0; ni--) {
                            if (isNextPlayerButton(focList[ni])) {
                                nextBtn = true;
                                break;
                            }
                        }
                    }
                    if (nextBtn) {
                        if (e.preventDefault) e.preventDefault();
                        if (e.stopPropagation) e.stopPropagation();
                        if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                        playNextFromQueue();
                        return;
                    }
                }
            }
        }, true);
    }

    youtv.feature({
        id: "video-queue-indexer",
        nameKey: "player.show_queue.title",
        summaryKey: "player.show_queue.summary",
        defaultEnabled: true,
        onResponse: function (response, _settings, text) {
            if (!isQueueEnabled()) return;
            if (!text) return;
            // Fast-path 1: native long-press context menu panel response (only when Long-press queue menu is enabled)
            if (isLongPressMenuEnabled() && (
                text.indexOf("overlayTwoColumnRenderer") !== -1 ||
                text.indexOf("overlayMessageRenderer") !== -1 ||
                text.indexOf("overlaySectionRenderer") !== -1 ||
                text.indexOf("PAcontext_menu") !== -1 ||
                text.indexOf("playlistEditEndpoint") !== -1 ||
                text.indexOf("WATCH_LATER") !== -1)) {
                injectMenuInPanelResponse(response);
            }
            // Fast-path 2: index video titles/channels from browse/search/next tiles
            if (text.indexOf("tileRenderer") !== -1 || text.indexOf("videoRenderer") !== -1 ||
                text.indexOf("gridVideoRenderer") !== -1 || text.indexOf("compactVideoRenderer") !== -1 ||
                text.indexOf("lockupViewModel") !== -1) {
                indexResponseVideos(response);
            }
        }
    });

    if (typeof setInterval === "function") {
        setInterval(function () {
            if (typeof document !== "undefined" && document.hidden) return;
            bindEndedListener();
        }, 1200);
    }

    window.birdyQueue = {
        openDrawer: openQueueDrawer,
        count: function () { return queue.length; },
        addPlayNext: addPlayNext,
        addToEnd: addToEnd
    };
})();
