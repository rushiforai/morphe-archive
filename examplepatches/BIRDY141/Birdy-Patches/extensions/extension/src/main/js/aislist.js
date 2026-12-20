// AiSList Integration (https://github.com/Override92/AiSList):
// Filters or labels videos from community-flagged AI-generated YouTube channels
// across Home, Subscriptions, Search, and Watch Next recommendations.
(function () {
    if (!window.youtv) return;
    if (window._birdyAisListInstalled) return;
    window._birdyAisListInstalled = true;

    var STORAGE_PREFIX = "yt.leanback.default::";
    var MODE_KEY = STORAGE_PREFIX + "YOUTV_AISLIST_MODE";
    var WARNLIST_KEY = STORAGE_PREFIX + "YOUTV_AISLIST_WARNLIST";

    var BLOCKLIST_URL = "https://raw.githubusercontent.com/Override92/AiSList/main/AiSList/aislist_blocklist_channelids.txt";
    var WARNLIST_URL = "https://raw.githubusercontent.com/Override92/AiSList/main/AiSList/aislist_warnlist.txt";

    var blockIds = new Set();
    var warnIds = new Set();
    var warnHandles = new Set();

    var blockState = "idle"; // idle | loading | ready
    var warnState = "idle";
    var cachedMode = "off";
    var cachedWarnlist = false;
    var prefsCheckedAt = 0;

    function refreshPrefs(force) {
        var now = Date.now();
        if (!force && prefsCheckedAt && (now - prefsCheckedAt) < 2000) return;
        prefsCheckedAt = now;
        try {
            var rawMode = localStorage.getItem(MODE_KEY);
            if (!rawMode) {
                cachedMode = "off";
            } else {
                var pm = youtv.rawParse ? youtv.rawParse(rawMode) : JSON.parse(rawMode);
                var m = typeof pm === "string" ? pm : (pm && typeof pm.data === "string" ? pm.data : "off");
                cachedMode = (m === "hide" || m === "warn") ? m : "off";
            }
        } catch (e) {
            cachedMode = "off";
        }
        try {
            var rawWarn = localStorage.getItem(WARNLIST_KEY);
            if (!rawWarn) {
                cachedWarnlist = false;
            } else {
                var pw = youtv.rawParse ? youtv.rawParse(rawWarn) : JSON.parse(rawWarn);
                cachedWarnlist = pw === true || (pw && pw.data === true);
            }
        } catch (e) {
            cachedWarnlist = false;
        }
    }

    function parseChannelList(text, idSet, handleSet) {
        if (!text || typeof text !== "string") return 0;
        var count = 0;
        var start = 0;
        var len = text.length;
        while (start < len) {
            var end = text.indexOf("\n", start);
            if (end === -1) end = len;
            var line = text.slice(start, end).trim();
            start = end + 1;
            if (!line || line.charAt(0) === "!") continue;
            if (line.indexOf("UC") === 0 && line.length >= 20) {
                idSet.add(line);
                count++;
            } else if (handleSet && line.charAt(0) === "@") {
                handleSet.add(line.toLowerCase());
                count++;
            }
        }
        return count;
    }

    function ensureListsLoaded() {
        refreshPrefs(false);
        if (cachedMode === "off") return;
        if (typeof youtv.request !== "function") return;

        if (blockState === "idle") {
            blockState = "loading";
            youtv.report("aislist: fetching blocklist");
            youtv.request(BLOCKLIST_URL, function (status, body) {
                if (status === 200 && body) {
                    var n = parseChannelList(body, blockIds, null);
                    blockState = "ready";
                    youtv.report("aislist: loaded blocklist (" + n + " channel IDs)");
                } else {
                    blockState = "idle";
                    youtv.report("aislist: blocklist fetch failed (status=" + status + ")");
                }
            });
        }
        if (cachedWarnlist && warnState === "idle") {
            warnState = "loading";
            youtv.request(WARNLIST_URL, function (status, body) {
                if (status === 200 && body) {
                    var n = parseChannelList(body, warnIds, warnHandles);
                    warnState = "ready";
                    youtv.report("aislist: loaded warnlist (" + n + " entries)");
                } else {
                    warnState = "idle";
                }
            });
        }
    }

    function matchChannelId(cid) {
        if (typeof cid !== "string" || cid.indexOf("UC") !== 0 || cid.length < 20) return null;
        if (blockIds.has(cid)) return "block";
        if (cachedWarnlist && warnIds.has(cid)) return "warn";
        return null;
    }

    function extractChannelInfo(tile) {
        var ids = [];
        var handles = [];
        function scan(node, depth) {
            if (!node || typeof node !== "object" || depth > 16) return;
            if (Array.isArray(node)) {
                for (var i = 0; i < node.length; i++) scan(node[i], depth + 1);
                return;
            }
            if (node.browseEndpoint && typeof node.browseEndpoint === "object") {
                var bid = node.browseEndpoint.browseId;
                if (typeof bid === "string" && bid.indexOf("UC") === 0 && bid.length >= 20) {
                    ids.push(bid);
                }
                var cbu = node.browseEndpoint.canonicalBaseUrl;
                if (typeof cbu === "string" && cbu.indexOf("/@") === 0) {
                    handles.push(cbu.slice(1).toLowerCase());
                }
            }
            if (typeof node.channelId === "string" && node.channelId.indexOf("UC") === 0 && node.channelId.length >= 20) {
                ids.push(node.channelId);
            }
            if (typeof node.externalChannelId === "string" && node.externalChannelId.indexOf("UC") === 0 && node.externalChannelId.length >= 20) {
                ids.push(node.externalChannelId);
            }
            for (var k in node) {
                if (!Object.prototype.hasOwnProperty.call(node, k)) continue;
                if (k === "thumbnail" || k === "thumbnails" || k === "trackingParams" || k === "loggingDirectives") continue;
                var v = node[k];
                if (v && typeof v === "object") scan(v, depth + 1);
            }
        }
        scan(tile, 0);
        return { ids: ids, handles: handles };
    }

    function matchTileStatus(item) {
        if (!item || typeof item !== "object") return null;
        var tile = item.tileRenderer || item.gridVideoRenderer || item.videoRenderer ||
            item.compactVideoRenderer || item.lockupViewModel || item.reelItemRenderer;
        if (!tile || typeof tile !== "object") return null;
        var info = extractChannelInfo(tile);
        for (var i = 0; i < info.ids.length; i++) {
            if (blockIds.has(info.ids[i])) return "block";
        }
        if (cachedWarnlist) {
            for (var j = 0; j < info.ids.length; j++) {
                if (warnIds.has(info.ids[j])) return "warn";
            }
            for (var h = 0; h < info.handles.length; h++) {
                if (warnHandles.has(info.handles[h])) return "warn";
            }
        }
        return null;
    }

    function prefixTextObj(obj, tag) {
        if (!obj || typeof obj !== "object") return false;
        if (typeof obj.simpleText === "string") {
            if (obj.simpleText.indexOf(tag) !== 0) obj.simpleText = tag + obj.simpleText;
            return true;
        }
        if (typeof obj.content === "string") {
            if (obj.content.indexOf(tag) !== 0) obj.content = tag + obj.content;
            return true;
        }
        if (Array.isArray(obj.runs) && obj.runs.length && obj.runs[0] && typeof obj.runs[0].text === "string") {
            if (obj.runs[0].text.indexOf(tag) !== 0) obj.runs[0].text = tag + obj.runs[0].text;
            return true;
        }
        return false;
    }

    function applyWarningBadge(item) {
        var tile = item.tileRenderer || item.gridVideoRenderer || item.videoRenderer ||
            item.compactVideoRenderer || item.lockupViewModel || item.reelItemRenderer;
        if (!tile) return;
        var tag = "\u26A0 [AI] ";
        if (tile.metadata) {
            if (tile.metadata.tileMetadataRenderer && tile.metadata.tileMetadataRenderer.title) {
                if (prefixTextObj(tile.metadata.tileMetadataRenderer.title, tag)) return;
            }
            if (tile.metadata.lockupMetadataViewModel && tile.metadata.lockupMetadataViewModel.title) {
                if (prefixTextObj(tile.metadata.lockupMetadataViewModel.title, tag)) return;
            }
        }
        if (tile.title && prefixTextObj(tile.title, tag)) return;
        if (tile.headline && prefixTextObj(tile.headline, tag)) return;
    }

    // ---- Player floating warning pill (DOM-only, zero innerHTML) ------------------------------
    var warningEl = null;
    var warningTimer = null;

    function hidePlayerWarning() {
        if (warningTimer) {
            clearTimeout(warningTimer);
            warningTimer = null;
        }
        if (warningEl && warningEl.parentNode) {
            warningEl.parentNode.removeChild(warningEl);
        }
        warningEl = null;
    }

    function showPlayerWarning(author) {
        if (typeof document === "undefined" || !document.body) return;
        hidePlayerWarning();
        try {
            var el = document.createElement("div");
            el.id = "birdy-aislist-warning";
            el.style.cssText =
                "position:fixed;top:3.2rem;left:3.6rem;z-index:2147483000;" +
                "display:flex;align-items:center;gap:0.75rem;" +
                "padding:0.75rem 1.35rem;border-radius:999px;" +
                "background:rgba(28,16,8,0.88);border:2px solid #f59e0b;" +
                "color:#fef3c7;font-family:Roboto,Arial,sans-serif;font-size:1.2rem;font-weight:700;" +
                "box-shadow:0 8px 28px rgba(0,0,0,0.65);pointer-events:none;" +
                "transition:opacity 0.25s ease;opacity:1;";

            var badge = document.createElement("span");
            badge.textContent = "\u26A0 AI";
            badge.style.cssText =
                "background:#f59e0b;color:#111;padding:0.15rem 0.55rem;" +
                "border-radius:999px;font-weight:800;font-size:1.05rem;letter-spacing:0.03em;";
            el.appendChild(badge);

            var label = document.createElement("span");
            var msg = (youtv.t && youtv.t("aislist.player_warning")) || "AI-Generated Channel (AiSList)";
            label.textContent = author ? (msg + " \u2022 " + author) : msg;
            el.appendChild(label);

            document.body.appendChild(el);
            warningEl = el;
            warningTimer = setTimeout(function () {
                if (warningEl) {
                    warningEl.style.opacity = "0";
                    setTimeout(hidePlayerWarning, 300);
                }
            }, 8000);
        } catch (e) {}
    }

    function onApiResponse(response, settings, text) {
        refreshPrefs(false);
        if (cachedMode === "off") return;
        ensureListsLoaded();
        if (blockIds.size === 0 && warnIds.size === 0 && warnHandles.size === 0) return;
        if (!response || typeof response !== "object") return;

        // Check /player responses directly so watching an AI channel always shows a clear warning
        if (response.videoDetails && typeof response.videoDetails === "object") {
            var vd = response.videoDetails;
            var pStatus = matchChannelId(vd.channelId);
            if (pStatus) {
                var pTag = "\u26A0 [AI] ";
                if (typeof vd.title === "string" && vd.title.indexOf(pTag) !== 0) {
                    vd.title = pTag + vd.title;
                }
                youtv.report("aislist: player matched AI channel " + vd.channelId);
                if (typeof setTimeout === "function") {
                    var authorName = typeof vd.author === "string" ? vd.author : "";
                    setTimeout(function () { showPlayerWarning(authorName); }, 250);
                }
            } else {
                if (typeof setTimeout === "function") {
                    setTimeout(hidePlayerWarning, 0);
                }
            }
        }

        if (text && typeof text === "string" && text.indexOf("UC") === -1 && text.indexOf("/@") === -1) return;

        var hidden = 0;
        var warned = 0;

        function walk(node, depth) {
            if (!node || typeof node !== "object" || depth > 26) return;
            if (Array.isArray(node)) {
                var write = 0;
                for (var read = 0; read < node.length; read++) {
                    var it = node[read];
                    var status = matchTileStatus(it);
                    if (status === "block" && cachedMode === "hide") {
                        hidden++;
                        continue;
                    }
                    if (status === "warn" && cachedMode === "hide" && cachedWarnlist) {
                        hidden++;
                        continue;
                    }
                    if (status === "block" || status === "warn") {
                        applyWarningBadge(it);
                        warned++;
                    }
                    if (it && typeof it === "object") walk(it, depth + 1);
                    if (write !== read) node[write] = it;
                    write++;
                }
                if (write !== node.length) node.length = write;
                return;
            }
            for (var k in node) {
                if (!Object.prototype.hasOwnProperty.call(node, k)) continue;
                var child = node[k];
                if (child && typeof child === "object") walk(child, depth + 1);
            }
        }

        walk(response, 0);
        if (hidden > 0 || warned > 0) {
            youtv.report("aislist: hid=" + hidden + " warned=" + warned);
        }
    }

    youtv.feature({
        id: "aislist",
        nameKey: "aislist.title",
        summaryKey: "aislist.summary",
        defaultEnabled: true,
        onResponse: onApiResponse
    });

    window.birdySyncAisList = function () {
        refreshPrefs(true);
        ensureListsLoaded();
    };

    // Pre-load lists quietly at startup if already enabled
    if (typeof setTimeout === "function") {
        setTimeout(function () {
            refreshPrefs(true);
            ensureListsLoaded();
        }, 1800);
    }
})();
