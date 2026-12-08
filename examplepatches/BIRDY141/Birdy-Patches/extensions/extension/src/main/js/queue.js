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
    var TOP_NAV_SETTING_KEY = STORAGE_PREFIX + "YOUTV_PLAYER_SHOW_TOP_NAV";
    var PLAYER_MASTER_KEY = STORAGE_PREFIX + "YOUTV_PLAYER";
    var MAX_QUEUE = 50;
    var MAX_META_CACHE = 400;
    var MAX_FEED_ITEMS = 45;

    var homeFeed = [];
    var subsFeed = [];
    var libraryFeed = [];
    var libraryShelves = [];
    var watchLaterFetched = false;
    var capturedBrowseUrl = "";
    var capturedApiHeaders = Object.create(null);
    var capturedInnerTubeContext = null;

    function tOr(key, fallback) {
        try {
            var val = youtv.t(key);
            if (val && val !== key) return val;
        } catch (e) {}
        return fallback;
    }

    function captureHeaderIfRelevant(name, value) {
        if (!name || !value) return;
        var low = String(name).toLowerCase();
        if (low === "authorization" || low === "x-goog-visitor-id" ||
            low === "x-goog-authuser" || low === "x-goog-pageid" ||
            low === "x-origin" || low === "x-youtube-client-name" ||
            low === "x-youtube-client-version" || low === "content-type") {
            capturedApiHeaders[low] = value;
        }
    }

    // Passively capture InnerTube auth headers & URL from YouTube TV's own XHR & fetch calls
    // so the in-player Home / Subscriptions / Library overlay can fetch feeds on demand.
    (function tapInnerTubeNetwork() {
        try {
            if (typeof XMLHttpRequest !== "undefined" && XMLHttpRequest.prototype && !XMLHttpRequest.prototype._birdyBrowseTapped) {
                var proto = XMLHttpRequest.prototype;
                proto._birdyBrowseTapped = true;
                var origOpen = proto.open;
                var origSetHeader = proto.setRequestHeader;
                var origSend = proto.send;

                proto.open = function (method, url) {
                    try {
                        var u = typeof url === "string" ? url : "";
                        this._birdyUrl = u;
                        if (u.indexOf("/youtubei/v1/browse") !== -1) capturedBrowseUrl = u;
                    } catch (e) {}
                    return origOpen.apply(this, arguments);
                };

                proto.setRequestHeader = function (name, value) {
                    try {
                        if (this._birdyUrl && this._birdyUrl.indexOf("/youtubei/v1/") !== -1) {
                            captureHeaderIfRelevant(name, value);
                        }
                    } catch (e) {}
                    return origSetHeader.apply(this, arguments);
                };

                proto.send = function (body) {
                    try {
                        if (!capturedInnerTubeContext && this._birdyUrl &&
                            this._birdyUrl.indexOf("/youtubei/v1/") !== -1 &&
                            typeof body === "string" && body.indexOf('"context"') !== -1 &&
                            body.length < 32768) {
                            var parsed = JSON.parse(body);
                            if (parsed && parsed.context) capturedInnerTubeContext = parsed.context;
                        }
                    } catch (e) {}
                    return origSend.apply(this, arguments);
                };
            }
        } catch (e) {}

        try {
            if (typeof window.fetch === "function" && !window.fetch._birdyBrowseTapped) {
                var origFetch = window.fetch;
                var wrappedFetch = function (input, init) {
                    try {
                        var url = typeof input === "string" ? input : (input && input.url ? input.url : "");
                        if (url && url.indexOf("/youtubei/v1/") !== -1) {
                            if (url.indexOf("/youtubei/v1/browse") !== -1) capturedBrowseUrl = url;
                            var hdrs = (init && init.headers) || (input && input.headers);
                            if (hdrs) {
                                if (typeof hdrs.forEach === "function") {
                                    hdrs.forEach(function (v, k) { captureHeaderIfRelevant(k, v); });
                                } else if (typeof hdrs === "object") {
                                    for (var k in hdrs) {
                                        if (Object.prototype.hasOwnProperty.call(hdrs, k)) captureHeaderIfRelevant(k, hdrs[k]);
                                    }
                                }
                            }
                            var body = init && init.body;
                            if (!capturedInnerTubeContext && typeof body === "string" &&
                                body.indexOf('"context"') !== -1 && body.length < 32768) {
                                var parsedF = JSON.parse(body);
                                if (parsedF && parsedF.context) capturedInnerTubeContext = parsedF.context;
                            }
                        }
                    } catch (e) {}
                    return origFetch.apply(this, arguments);
                };
                wrappedFetch._birdyBrowseTapped = true;
                window.fetch = wrappedFetch;
            }
        } catch (e) {}
    })();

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

    function extractThumbFromHeader(tr) {
        try {
            var thumbs = tr && tr.header && tr.header.tileHeaderRenderer &&
                tr.header.tileHeaderRenderer.thumbnail && tr.header.tileHeaderRenderer.thumbnail.thumbnails;
            if (Array.isArray(thumbs) && thumbs.length) {
                var pick = thumbs[Math.min(1, thumbs.length - 1)] || thumbs[thumbs.length - 1];
                if (pick && pick.url) return pick.url;
            }
        } catch (e) {}
        return "";
    }

    function extractTileMeta(tr) {
        var meta = tr && tr.metadata && tr.metadata.tileMetadataRenderer;
        var title = meta ? textOf(meta.title) : "";
        var chan = "";
        var extra = [];
        if (meta && Array.isArray(meta.lines)) {
            for (var li = 0; li < meta.lines.length; li++) {
                var lr = meta.lines[li] && meta.lines[li].lineRenderer;
                if (!lr || !Array.isArray(lr.items)) continue;
                for (var ii = 0; ii < lr.items.length; ii++) {
                    var item = lr.items[ii];
                    var txt = "";
                    if (item && item.lineItemRenderer) txt = textOf(item.lineItemRenderer.text);
                    else if (item && item.badgeRenderer) txt = textOf(item.badgeRenderer.label);
                    txt = txt ? String(txt).replace(/\s+/g, " ").trim() : "";
                    if (!txt || /^[\u2022\u00b7\-\|]+$/.test(txt)) continue;
                    if (li === 0 && !chan) chan = txt;
                    else extra.push(txt);
                }
            }
        }
        return { title: title, channel: chan, metaText: extra.join(" \u2022 ") };
    }

    function indexResponseVideos(response, feedOut, includePlaylists) {
        if (!response || typeof response !== "object") return;
        var seenFeed = feedOut ? Object.create(null) : null;
        if (feedOut) {
            for (var fi = 0; fi < feedOut.length; fi++) {
                var fk = feedOut[fi] && (feedOut[fi].videoId || feedOut[fi].browseId);
                if (fk) seenFeed[fk] = true;
            }
        }
        function pushFeed(vid, title, chan, metaText, thumb, longPressCmd) {
            if (!feedOut || !vid || vid.length !== 11 || seenFeed[vid] || feedOut.length >= MAX_FEED_ITEMS) return;
            seenFeed[vid] = true;
            feedOut.push({
                kind: "video",
                videoId: vid,
                title: (title ? String(title).replace(/\s+/g, " ").trim() : "") || (metaById[vid] && metaById[vid].title) || vid,
                channel: (chan ? String(chan).replace(/\s+/g, " ").trim() : "") || (metaById[vid] && metaById[vid].channel) || "",
                metaText: metaText ? String(metaText).replace(/\s+/g, " ").trim() : "",
                thumb: thumb || ("https://i.ytimg.com/vi/" + encodeURIComponent(vid) + "/mqdefault.jpg"),
                longPressCommand: longPressCmd || null
            });
        }
        function pushPlaylist(browseId, title, chan, metaText, thumb) {
            if (!feedOut || !includePlaylists || !browseId || seenFeed[browseId] || feedOut.length >= MAX_FEED_ITEMS) return;
            seenFeed[browseId] = true;
            feedOut.push({
                kind: "playlist",
                browseId: browseId,
                title: (title ? String(title).replace(/\s+/g, " ").trim() : "") || browseId,
                channel: chan ? String(chan).replace(/\s+/g, " ").trim() : "",
                metaText: metaText ? String(metaText).replace(/\s+/g, " ").trim() : "",
                thumb: thumb || ""
            });
        }
        function walk(node, depth) {
            if (!node || typeof node !== "object" || depth > 24) return;
            if (Array.isArray(node)) {
                for (var i = 0; i < node.length; i++) walk(node[i], depth + 1);
                return;
            }
            // tileRenderer (primary YouTube TV card in Home, Subscriptions, Library, Search, More Videos)
            if (node.tileRenderer && typeof node.tileRenderer === "object") {
                var tr = node.tileRenderer;
                var vid = tr.onSelectCommand && tr.onSelectCommand.watchEndpoint && tr.onSelectCommand.watchEndpoint.videoId;
                if (!vid && tr.navigationEndpoint && tr.navigationEndpoint.watchEndpoint) {
                    vid = tr.navigationEndpoint.watchEndpoint.videoId;
                }
                var tMeta = extractTileMeta(tr);
                var tThumb = extractThumbFromHeader(tr);
                if (vid) {
                    rememberMeta(vid, tMeta.title, tMeta.channel);
                    pushFeed(vid, tMeta.title, tMeta.channel, tMeta.metaText, tThumb, tr.onLongPressCommand || tr.menu || null);
                } else if (includePlaylists) {
                    var bId = (tr.onSelectCommand && tr.onSelectCommand.browseEndpoint && tr.onSelectCommand.browseEndpoint.browseId) ||
                        (tr.navigationEndpoint && tr.navigationEndpoint.browseEndpoint && tr.navigationEndpoint.browseEndpoint.browseId) || "";
                    if (bId && (bId.indexOf("VL") === 0 || bId.indexOf("PL") === 0)) {
                        pushPlaylist(bId, tMeta.title, tMeta.channel, tMeta.metaText, tThumb);
                    }
                }
                return;
            }
            // gridVideoRenderer / videoRenderer / compactVideoRenderer
            var vr = node.gridVideoRenderer || node.videoRenderer || node.compactVideoRenderer;
            if (vr && typeof vr === "object" && vr.videoId) {
                var vTitle = textOf(vr.title);
                var vChan = textOf(vr.shortBylineText || vr.longBylineText || vr.ownerText);
                var vParts = [];
                var vViews = textOf(vr.shortViewCountText || vr.viewCountText);
                var vPub = textOf(vr.publishedTimeText);
                if (vViews) vParts.push(vViews);
                if (vPub) vParts.push(vPub);
                rememberMeta(vr.videoId, vTitle, vChan);
                pushFeed(vr.videoId, vTitle, vChan, vParts.join(" \u2022 "), "");
                return;
            }
            // lockupViewModel
            if (node.lockupViewModel && typeof node.lockupViewModel === "object") {
                var lvm = node.lockupViewModel;
                var lvid = lvm.contentId;
                if (lvid && lvid.length === 11) {
                    var lm = lvm.metadata && lvm.metadata.lockupMetadataViewModel;
                    var ltitle = (lm && lm.title && lm.title.content) || "";
                    var lchan = "";
                    var lParts = [];
                    var mRows = lm && lm.metadata && lm.metadata.contentMetadataViewModel && lm.metadata.contentMetadataViewModel.metadataRows;
                    if (Array.isArray(mRows)) {
                        for (var mr = 0; mr < mRows.length; mr++) {
                            var mp = mRows[mr] && mRows[mr].metadataParts;
                            if (!Array.isArray(mp)) continue;
                            for (var pi = 0; pi < mp.length; pi++) {
                                var pTxt = mp[pi] && mp[pi].text && mp[pi].text.content;
                                if (!pTxt) continue;
                                if (mr === 0 && !lchan) lchan = pTxt;
                                else lParts.push(pTxt);
                            }
                        }
                    }
                    rememberMeta(lvid, ltitle, lchan);
                    pushFeed(lvid, ltitle, lchan, lParts.join(" \u2022 "), "");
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

    function extractBrowseShelves(response) {
        var shelves = [];
        if (!response || typeof response !== "object") return shelves;
        function walkShelves(node, depth) {
            if (!node || typeof node !== "object" || depth > 20) return;
            if (Array.isArray(node)) {
                for (var i = 0; i < node.length; i++) walkShelves(node[i], depth + 1);
                return;
            }
            if (node.shelfRenderer && typeof node.shelfRenderer === "object") {
                var sr = node.shelfRenderer;
                var sTitle = textOf(sr.title) ||
                    (sr.headerRenderer && sr.headerRenderer.shelfHeaderRenderer && textOf(sr.headerRenderer.shelfHeaderRenderer.title)) || "";
                var sItems = [];
                indexResponseVideos(sr, sItems, true);
                if (sItems.length > 0) {
                    shelves.push({ title: sTitle || "Library", items: sItems });
                }
                return;
            }
            for (var k in node) {
                if (!Object.prototype.hasOwnProperty.call(node, k)) continue;
                if (k === "trackingParams" || k === "loggingDirectives" || k === "responseContext" || k === "onLongPressCommand") continue;
                var child = node[k];
                if (child && typeof child === "object") walkShelves(child, depth + 1);
            }
        }
        walkShelves(response, 0);
        return shelves;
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

    function isTopNavEnabled() {
        try {
            if (!parseBoolRaw(localStorage.getItem(PLAYER_MASTER_KEY), true)) return false;
            return parseBoolRaw(localStorage.getItem(TOP_NAV_SETTING_KEY), false);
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
        closeBrowseOverlay();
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

    // ---- In-Player Full-Screen Translucent Home / Subscriptions / Library Overlay ------------
    var BROWSE_COLS = 3;
    var BROWSE_TABS = ["home", "subs", "library"];
    var browseBackdrop = null;
    var browseTab = "home"; // "home" | "subs" | "library"
    var browseZone = "tabs"; // "tabs" | "list" | "rows"
    var browseTabEls = [];
    var browseRows = []; // flat grid cards (Home / Subscriptions / Playlist drill-down)
    var browseListIdx = 0;
    var browseShelfRows = []; // [{ rowEl, cards: [...] }] for horizontal Library shelves
    var browseRowIdx = 0;
    var browseColIdx = 0;
    var browsePlaylistStack = null; // { title, items } when viewing a playlist inside Library
    var browseListEl = null;
    var browseTrackEl = null;
    var browseScrollY = 0;
    var browseLoadingTab = null;
    var browseOpenedAt = 0;
    var browsePopupEl = null;
    var browsePopupBtns = [];
    var browsePopupIdx = 0;
    var browsePopupOpenedAt = 0;
    var browsePopupWaitKeyup = false;
    var browsePopupTrackEl = null;
    var browsePopupViewportEl = null;
    var browsePopupScrollY = 0;
    var browseOkTimer = null;
    var browseOkDownAt = 0;
    var browseOkLongFired = false;

    function clearBrowseOkTimer() {
        if (browseOkTimer) {
            clearTimeout(browseOkTimer);
            browseOkTimer = null;
        }
        browseOkDownAt = 0;
        browseOkLongFired = false;
    }

    function scrollVerticalTo(viewportEl, trackEl, targetEl) {
        if (!viewportEl || !trackEl || !targetEl) return;
        try {
            var vpH = viewportEl.clientHeight || 820;
            var trackH = trackEl.scrollHeight || trackEl.offsetHeight || vpH;
            var tTop = targetEl.offsetTop;
            var tH = targetEl.offsetHeight || 260;
            var pad = 20;
            if (tTop < browseScrollY + pad) {
                browseScrollY = Math.max(0, tTop - pad);
            } else if (tTop + tH > browseScrollY + vpH - pad) {
                browseScrollY = Math.max(0, tTop + tH - vpH + pad);
            }
            var maxScroll = Math.max(0, trackH - vpH + 40);
            if (browseScrollY > maxScroll) browseScrollY = maxScroll;
            trackEl.style.transform = "translate3d(0," + (-Math.round(browseScrollY)) + "px,0)";
        } catch (e) {}
    }

    function scrollHorizontalTo(rowObj, cardEl) {
        if (!rowObj || !rowObj.rowEl || !rowObj.trackEl || !cardEl) return;
        try {
            var vpW = rowObj.rowEl.clientWidth || 1760;
            var cLeft = cardEl.offsetLeft;
            var cW = cardEl.offsetWidth || 430;
            var pad = 24;
            var curX = rowObj.scrollX || 0;
            if (cLeft < curX + pad) {
                curX = Math.max(0, cLeft - pad);
            } else if (cLeft + cW > curX + vpW - pad) {
                curX = Math.max(0, cLeft + cW - vpW + pad);
            }
            var trackW = Math.max(rowObj.trackEl.scrollWidth || 0, (rowObj.cards ? rowObj.cards.length * 454 + 24 : 0));
            var maxX = Math.max(0, trackW - vpW + 40);
            if (curX > maxX) curX = maxX;
            rowObj.scrollX = curX;
            rowObj.trackEl.style.transform = "translate3d(" + (-Math.round(curX)) + "px,0,0)";
        } catch (e) {}
    }

    function getBrowseFeedForTab(tabName) {
        if (tabName === "subs") return subsFeed;
        if (tabName === "library") return libraryFeed;
        return homeFeed;
    }

    function setBrowseFeedForTab(tabName, arr) {
        if (tabName === "subs") subsFeed = arr;
        else if (tabName === "library") libraryFeed = arr;
        else homeFeed = arr;
    }

    function getBrowseTabLabel(tabName) {
        if (tabName === "subs") return tOr("browse.tab.subs", "Subscriptions");
        if (tabName === "library") return tOr("browse.tab.library", "Library");
        return tOr("browse.tab.home", "Home");
    }

    function normalizeBrowseTab(tabName) {
        if (tabName === "subs" || tabName === "library") return tabName;
        return "home";
    }

    function isInQueue(videoId) {
        for (var i = 0; i < queue.length; i++) {
            if (queue[i] && queue[i].videoId === videoId) return true;
        }
        return false;
    }

    function removeFromQueueById(videoId) {
        var changed = false;
        for (var i = queue.length - 1; i >= 0; i--) {
            if (queue[i] && queue[i].videoId === videoId) {
                queue.splice(i, 1);
                changed = true;
            }
        }
        if (changed) saveQueue(queue);
        return changed;
    }

    function postInnerTubeApi(endpointPath, extraBody, cb) {
        var ctx = getInnerTubeContext();
        if (!ctx || typeof XMLHttpRequest === "undefined") {
            if (cb) cb("No context", null);
            return;
        }
        var key = "";
        try {
            var m = /[?&]key=([^&]+)/.exec(capturedBrowseUrl || "");
            if (m) key = decodeURIComponent(m[1]);
            else if (window.ytcfg && typeof window.ytcfg.get === "function") key = window.ytcfg.get("INNERTUBE_API_KEY") || "";
        } catch (e) {}
        var url = "/youtubei/v1/" + endpointPath + (key ? ("?key=" + encodeURIComponent(key) + "&prettyPrint=false") : "?prettyPrint=false");
        try {
            var xhr = new XMLHttpRequest();
            xhr.open("POST", url, true);
            xhr.withCredentials = true;
            xhr.timeout = 10000;
            var hasCT = false;
            for (var h in capturedApiHeaders) {
                if (!Object.prototype.hasOwnProperty.call(capturedApiHeaders, h)) continue;
                if (h.toLowerCase() === "content-type") hasCT = true;
                try { xhr.setRequestHeader(h, capturedApiHeaders[h]); } catch (e0) {}
            }
            if (!hasCT) {
                try { xhr.setRequestHeader("Content-Type", "application/json"); } catch (e1) {}
            }
            xhr.onload = function () {
                if (xhr.status >= 200 && xhr.status < 300) {
                    var parsed = null;
                    try { parsed = JSON.parse(xhr.responseText); } catch (e2) {}
                    if (cb) cb(null, parsed);
                } else {
                    if (cb) cb("HTTP " + xhr.status, null);
                }
            };
            xhr.onerror = function () { if (cb) cb("Network error", null); };
            xhr.ontimeout = function () { if (cb) cb("Timeout", null); };
            var payload = { context: ctx };
            if (extraBody && typeof extraBody === "object") {
                for (var k in extraBody) {
                    if (Object.prototype.hasOwnProperty.call(extraBody, k)) payload[k] = extraBody[k];
                }
            }
            xhr.send(JSON.stringify(payload));
        } catch (e3) {
            if (cb) cb(String(e3), null);
        }
    }

    function extractLongPressMeta(cmd) {
        var out = { channelBrowseId: "", notInterestedToken: "", dontRecommendToken: "" };
        if (!cmd || typeof cmd !== "object") return out;
        var tokens = [];
        function walk(node, depth) {
            if (!node || typeof node !== "object" || depth > 18) return;
            if (Array.isArray(node)) {
                for (var i = 0; i < node.length; i++) walk(node[i], depth + 1);
                return;
            }
            if (!out.channelBrowseId && node.browseEndpoint && typeof node.browseEndpoint.browseId === "string" &&
                node.browseEndpoint.browseId.indexOf("UC") === 0) {
                out.channelBrowseId = node.browseEndpoint.browseId;
            }
            if (node.feedbackEndpoint && typeof node.feedbackEndpoint.feedbackToken === "string") {
                tokens.push(node.feedbackEndpoint.feedbackToken);
            }
            for (var k in node) {
                if (!Object.prototype.hasOwnProperty.call(node, k)) continue;
                if (k === "trackingParams" || k === "loggingDirectives" || k === "thumbnails") continue;
                var child = node[k];
                if (child && typeof child === "object") walk(child, depth + 1);
            }
        }
        walk(cmd, 0);
        if (tokens.length >= 1) out.notInterestedToken = tokens[0];
        if (tokens.length >= 2) out.dontRecommendToken = tokens[1];
        return out;
    }

    function makeMenuSvgIcon(pathD) {
        var NS = "http://www.w3.org/2000/svg";
        var svg = document.createElementNS(NS, "svg");
        svg.setAttribute("viewBox", "0 0 24 24");
        svg.setAttribute("width", "28");
        svg.setAttribute("height", "28");
        svg.style.cssText = "flex-shrink:0;fill:currentColor;display:block;";
        var path = document.createElementNS(NS, "path");
        path.setAttribute("d", pathD);
        svg.appendChild(path);
        return svg;
    }

    function removeVideoFromActiveFeed(videoId, matchChannel) {
        function filterArr(arr) {
            return arr.filter(function (v) {
                if (!v) return false;
                if (matchChannel && v.channel && v.channel === matchChannel) return false;
                if (videoId && v.videoId === videoId) return false;
                return true;
            });
        }
        if (browseTab === "home") homeFeed = filterArr(homeFeed);
        else if (browseTab === "subs") subsFeed = filterArr(subsFeed);
        else if (browseTab === "library" && browsePlaylistStack) {
            browsePlaylistStack.items = filterArr(browsePlaylistStack.items);
        } else if (browseTab === "library") {
            for (var i = 0; i < libraryShelves.length; i++) {
                if (libraryShelves[i] && libraryShelves[i].items) {
                    libraryShelves[i].items = filterArr(libraryShelves[i].items);
                }
            }
        }
        renderBrowseList(null);
    }

    function closeBrowsePopup(immediate) {
        if (!browsePopupEl) return;
        var elToClose = browsePopupEl;
        var drawerToClose = elToClose._drawer;
        browsePopupEl = null;
        browsePopupBtns = [];
        browsePopupIdx = 0;
        browsePopupWaitKeyup = false;
        browsePopupTrackEl = null;
        browsePopupViewportEl = null;
        browsePopupScrollY = 0;
        if (immediate) {
            try { if (elToClose.parentNode) elToClose.parentNode.removeChild(elToClose); } catch (e) {}
            return;
        }
        try {
            elToClose.style.opacity = "0";
            if (drawerToClose) drawerToClose.style.transform = "translate3d(100%,0,0)";
        } catch (e0) {}
        setTimeout(function () {
            try { if (elToClose.parentNode) elToClose.parentNode.removeChild(elToClose); } catch (e1) {}
        }, 190);
    }

    function updateBrowsePopupFocus(idx) {
        if (!browsePopupBtns.length) return;
        browsePopupIdx = Math.max(0, Math.min(browsePopupBtns.length - 1, idx));
        for (var i = 0; i < browsePopupBtns.length; i++) {
            var b = browsePopupBtns[i];
            var foc = i === browsePopupIdx;
            b.style.background = foc ? "#ffffff" : "rgba(255,255,255,0.08)";
            b.style.color = foc ? "#0f0f0f" : "#f1f1f1";
            b.style.fontWeight = foc ? "600" : "500";
            b.style.transform = foc ? "scale(1.015)" : "scale(1)";
        }
        if (browsePopupViewportEl && browsePopupTrackEl && browsePopupBtns[browsePopupIdx]) {
            try {
                var vpH = browsePopupViewportEl.clientHeight || 500;
                var target = browsePopupBtns[browsePopupIdx];
                var tTop = target.offsetTop;
                var tH = target.offsetHeight || 98;
                var pad = 12;
                if (tTop < browsePopupScrollY + pad) {
                    browsePopupScrollY = Math.max(0, tTop - pad);
                } else if (tTop + tH > browsePopupScrollY + vpH - pad) {
                    browsePopupScrollY = Math.max(0, tTop + tH - vpH + pad);
                }
                browsePopupTrackEl.style.transform = "translate3d(0," + (-Math.round(browsePopupScrollY)) + "px,0)";
            } catch (e) {}
        }
    }

    function openSaveToPlaylistPicker(item) {
        if (!browseBackdrop || !item) return;
        function renderPicker(playlists) {
            if (!browseBackdrop) return;
            var acts = [];
            for (var i = 0; i < playlists.length; i++) {
                (function (pl) {
                    var rawId = String(pl.browseId || "").replace(/^VL/, "");
                    if (!rawId) return;
                    acts.push({
                        icon: "M14 10H2v2h12v-2zm0-4H2v2h12V6zm4 8v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zM2 16h8v-2H2v2z",
                        label: pl.title || rawId,
                        run: function () {
                            postInnerTubeApi("browse/edit_playlist", {
                                playlistId: rawId,
                                actions: [{ addedVideoId: item.videoId, action: "ACTION_ADD_VIDEO" }]
                            }, function (err) {
                                notifyToast(err ? "Failed to save to playlist" : ("Saved to " + (pl.title || "playlist")));
                            });
                            closeBrowsePopup();
                        }
                    });
                })(playlists[i]);
            }
            if (!acts.length) {
                acts.push({
                    icon: "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z",
                    label: "No playlists found",
                    run: function () { openBrowseItemPopup(item); }
                });
            }
            renderRightActionPanel(item, "Save to playlist", acts);
        }

        // Reuse cached playlists if already fetched, otherwise fetch FEplaylist_aggregation live
        var cachedPl = null;
        for (var s = 0; s < libraryShelves.length; s++) {
            if (libraryShelves[s] && libraryShelves[s].title === "Playlists" && libraryShelves[s].items.length) {
                cachedPl = libraryShelves[s].items;
                break;
            }
        }
        if (cachedPl) {
            renderPicker(cachedPl);
            return;
        }
        renderRightActionPanel(item, "Save to playlist", [{
            icon: "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z",
            label: "Loading playlists...",
            run: function () {}
        }]);
        fetchInnerTubeBrowse("FEplaylist_aggregation", function (err, data) {
            var arr = [];
            if (!err && data) indexResponseVideos(data, arr, true);
            renderPicker(arr);
        });
    }

    function renderRightActionPanel(item, subtitleHeader, actions, waitKeyup) {
        if (!browseBackdrop || !item) return;
        closeBrowsePopup(true);
        var overlay = document.createElement("div");
        overlay.style.cssText =
            "position:fixed;inset:0;z-index:2147483647;background:rgba(0,0,0,0.52);" +
            "display:flex;justify-content:flex-end;align-items:stretch;" +
            "opacity:0;transition:opacity 0.2s ease-out;";

        var drawer = document.createElement("div");
        drawer.style.cssText =
            "width:680px;max-width:48vw;height:100vh;background:#0f0f0f;" +
            "box-shadow:-22px 0 60px rgba(0,0,0,0.94);padding:0;" +
            "box-sizing:border-box;display:flex;flex-direction:column;overflow:hidden;" +
            "font-family:Roboto,'YouTube Sans',Arial,sans-serif;" +
            "transform:translate3d(100%,0,0);transition:transform 0.24s cubic-bezier(0.2,0,0,1);will-change:transform;";

        // Edge-to-edge tall hero thumbnail with bottom + side vignette fade (1-to-1 with YouTube TV default menu)
        var heroWrap = document.createElement("div");
        heroWrap.style.cssText =
            "position:relative;width:100%;height:355px;flex-shrink:0;overflow:hidden;background:#141414;";

        var hThumb = document.createElement("img");
        hThumb.src = item.thumb || ("https://i.ytimg.com/vi/" + encodeURIComponent(item.videoId) + "/hqdefault.jpg");
        hThumb.style.cssText =
            "position:absolute;top:0;left:0;width:100%;height:100%;object-fit:cover;display:block;";
        heroWrap.appendChild(hThumb);

        var heroFade = document.createElement("div");
        heroFade.style.cssText =
            "position:absolute;inset:0;" +
            "background:linear-gradient(to bottom,rgba(15,15,15,0) 32%,rgba(15,15,15,0.82) 76%,#0f0f0f 100%);";
        heroWrap.appendChild(heroFade);
        drawer.appendChild(heroWrap);

        // Title & channel block right under hero thumbnail
        var metaBlock = document.createElement("div");
        metaBlock.style.cssText =
            "padding:4px 44px 26px 44px;display:flex;flex-direction:column;gap:8px;flex-shrink:0;";

        if (subtitleHeader) {
            var subTag = document.createElement("div");
            subTag.textContent = subtitleHeader;
            subTag.style.cssText = "font-size:16px;font-weight:700;color:rgba(255,255,255,0.58);text-transform:uppercase;letter-spacing:0.6px;";
            metaBlock.appendChild(subTag);
        }

        var hTitle = document.createElement("div");
        hTitle.textContent = item.title || item.videoId;
        hTitle.style.cssText =
            "font-size:28px;font-weight:700;color:#ffffff;line-height:1.25;" +
            "display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;";
        metaBlock.appendChild(hTitle);

        if (item.channel) {
            var hChan = document.createElement("div");
            hChan.textContent = item.channel;
            hChan.style.cssText =
                "font-size:22px;color:rgba(255,255,255,0.68);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;";
            metaBlock.appendChild(hChan);
        }
        drawer.appendChild(metaBlock);

        // 1-to-1 YouTube TV 98px rounded action cards (5 visible at once, smooth scroll for more)
        var vp = document.createElement("div");
        vp.style.cssText = "flex:1;position:relative;overflow:hidden;padding:0 44px;box-sizing:border-box;";
        var track = document.createElement("div");
        track.style.cssText =
            "position:relative;display:flex;flex-direction:column;gap:14px;padding:6px 4px 36px 4px;" +
            "will-change:transform;transition:transform 0.16s cubic-bezier(0.2,0,0,1);transform:translate3d(0,0,0);";

        browsePopupBtns = [];
        for (var i = 0; i < actions.length; i++) {
            (function (act) {
                var btn = document.createElement("div");
                btn.style.cssText =
                    "display:flex;align-items:center;min-height:98px;padding:0 32px;" +
                    "border-radius:16px;font-size:28px;cursor:pointer;box-sizing:border-box;flex-shrink:0;" +
                    "transition:background 0.14s ease,color 0.14s ease,transform 0.14s ease;";
                var lbl = document.createElement("span");
                lbl.textContent = act.label;
                lbl.style.cssText = "white-space:nowrap;overflow:hidden;text-overflow:ellipsis;";
                btn.appendChild(lbl);
                btn._run = act.run;
                btn.addEventListener("click", function () { act.run(); });
                track.appendChild(btn);
                browsePopupBtns.push(btn);
            })(actions[i]);
        }

        vp.appendChild(track);
        drawer.appendChild(vp);
        overlay.appendChild(drawer);
        overlay._drawer = drawer;
        browseBackdrop.appendChild(overlay);
        browsePopupEl = overlay;
        browsePopupViewportEl = vp;
        browsePopupTrackEl = track;
        browsePopupScrollY = 0;
        browsePopupOpenedAt = Date.now();
        browsePopupWaitKeyup = !!waitKeyup;
        updateBrowsePopupFocus(0);

        // Trigger slide-in & fade-in animation on next paint frame
        if (typeof requestAnimationFrame === "function") {
            requestAnimationFrame(function () {
                requestAnimationFrame(function () {
                    overlay.style.opacity = "1";
                    drawer.style.transform = "translate3d(0,0,0)";
                });
            });
        } else {
            overlay.style.opacity = "1";
            drawer.style.transform = "translate3d(0,0,0)";
        }
    }

    function openBrowseItemPopup(item) {
        if (!browseBackdrop || !item) return;
        var lpMeta = extractLongPressMeta(item.longPressCommand);
        var inWatchLaterRow = browseTab === "library" && browseZone === "rows" &&
            libraryShelves[browseRowIdx] && libraryShelves[browseRowIdx].title === "Watch later";

        var actions = [
            {
                icon: "M8 5v14l11-7z",
                label: "Play",
                run: function () {
                    closeBrowsePopup();
                    closeBrowseOverlay();
                    playVideoItem(item);
                }
            },
            {
                icon: "M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z",
                label: tOr("queue.action.play_next", "Play next"),
                run: function () {
                    addPlayNext(item);
                    closeBrowsePopup();
                    updateBrowseFocusVisuals();
                }
            },
            isInQueue(item.videoId)
                ? {
                    icon: "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z",
                    label: "Remove from queue",
                    run: function () {
                        removeFromQueueById(item.videoId);
                        notifyToast("Removed from queue");
                        closeBrowsePopup();
                        updateBrowseFocusVisuals();
                    }
                }
                : {
                    icon: "M14 10H2v2h12v-2zm0-4H2v2h12V6zm4 8v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zM2 16h8v-2H2v2z",
                    label: tOr("queue.action.add", "Add to queue"),
                    run: function () {
                        addToEnd(item);
                        closeBrowsePopup();
                        updateBrowseFocusVisuals();
                    }
                },
            inWatchLaterRow
                ? {
                    icon: "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z",
                    label: "Remove from Watch later",
                    run: function () {
                        postInnerTubeApi("browse/edit_playlist", {
                            playlistId: "WL",
                            actions: [{ removedVideoId: item.videoId, action: "ACTION_REMOVE_VIDEO_BY_VIDEO_ID" }]
                        }, function (err) {
                            notifyToast(err ? "Failed to remove from Watch later" : "Removed from Watch later");
                        });
                        closeBrowsePopup();
                        removeVideoFromActiveFeed(item.videoId, null);
                    }
                }
                : {
                    icon: "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z",
                    label: "Save to Watch later",
                    run: function () {
                        postInnerTubeApi("browse/edit_playlist", {
                            playlistId: "WL",
                            actions: [{ addedVideoId: item.videoId, action: "ACTION_ADD_VIDEO" }]
                        }, function (err) {
                            notifyToast(err ? "Failed to save to Watch later" : "Saved to Watch later");
                        });
                        closeBrowsePopup();
                    }
                },
            {
                icon: "M4 6H2v14c0 1.1.9 2 2 2h14v-2H4V6zm16-4H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-1 9h-4v4h-2v-4H9V9h4V5h2v4h4v2z",
                label: "Save to playlist",
                run: function () {
                    openSaveToPlaylistPicker(item);
                }
            }
        ];

        if (lpMeta.channelBrowseId) {
            actions.push({
                icon: "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z",
                label: item.channel ? ("Go to channel (" + item.channel + ")") : "Go to channel",
                run: function () {
                    closeBrowsePopup();
                    openBrowsePlaylist({ browseId: lpMeta.channelBrowseId, title: item.channel || "Channel" });
                }
            });
        }

        actions.push({
            icon: "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zM4 12c0-4.42 3.58-8 8-8 1.85 0 3.55.63 4.9 1.69L5.69 16.9C4.63 15.55 4 13.85 4 12zm8 8c-1.85 0-3.55-.63-4.9-1.69L18.31 7.1C19.37 8.45 20 10.15 20 12c0 4.42-3.58 8-8 8z",
            label: "Not interested",
            run: function () {
                if (lpMeta.notInterestedToken) {
                    postInnerTubeApi("feedback", { feedbackTokens: [lpMeta.notInterestedToken] }, null);
                }
                notifyToast("Video removed");
                closeBrowsePopup();
                removeVideoFromActiveFeed(item.videoId, null);
            }
        });

        if (item.channel) {
            actions.push({
                icon: "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm5 11H7v-2h10v2z",
                label: "Don't recommend channel",
                run: function () {
                    if (lpMeta.dontRecommendToken) {
                        postInnerTubeApi("feedback", { feedbackTokens: [lpMeta.dontRecommendToken] }, null);
                    }
                    notifyToast("We won't recommend " + item.channel);
                    closeBrowsePopup();
                    removeVideoFromActiveFeed(item.videoId, item.channel);
                }
            });
        }

        renderRightActionPanel(item, null, actions, true);
    }

    function closeBrowseOverlay() {
        clearBrowseOkTimer();
        closeBrowsePopup();
        if (!browseBackdrop) return;
        try {
            if (browseBackdrop.parentNode) browseBackdrop.parentNode.removeChild(browseBackdrop);
        } catch (e) {}
        browseBackdrop = null;
        browseTabEls = [];
        browseRows = [];
        browseShelfRows = [];
        browsePlaylistStack = null;
        browseListEl = null;
        browseTrackEl = null;
        browseScrollY = 0;
        browseLoadingTab = null;
    }

    function getInnerTubeContext() {
        if (capturedInnerTubeContext) return capturedInnerTubeContext;
        try {
            if (window.ytcfg && typeof window.ytcfg.get === "function") {
                return window.ytcfg.get("INNERTUBE_CONTEXT") || null;
            }
        } catch (e) {}
        return null;
    }

    function getInnerTubeBrowseUrl() {
        if (capturedBrowseUrl) return capturedBrowseUrl;
        try {
            var key = window.ytcfg && typeof window.ytcfg.get === "function" ? window.ytcfg.get("INNERTUBE_API_KEY") : "";
            if (key) return "/youtubei/v1/browse?key=" + encodeURIComponent(key) + "&prettyPrint=false";
        } catch (e) {}
        return "/youtubei/v1/browse?prettyPrint=false";
    }

    function fetchInnerTubeBrowse(browseId, cb) {
        var ctx = getInnerTubeContext();
        if (!ctx || typeof XMLHttpRequest === "undefined") {
            youtv.report("browse-overlay: no InnerTube context for " + browseId);
            cb("No InnerTube context", null);
            return;
        }
        var url = getInnerTubeBrowseUrl();
        try {
            var xhr = new XMLHttpRequest();
            xhr.open("POST", url, true);
            xhr.withCredentials = true;
            xhr.timeout = 10000;
            var hasContentType = false;
            for (var h in capturedApiHeaders) {
                if (!Object.prototype.hasOwnProperty.call(capturedApiHeaders, h)) continue;
                if (h.toLowerCase() === "content-type") hasContentType = true;
                try { xhr.setRequestHeader(h, capturedApiHeaders[h]); } catch (e0) {}
            }
            if (!hasContentType) {
                try { xhr.setRequestHeader("Content-Type", "application/json"); } catch (e1) {}
            }
            xhr.onload = function () {
                if (xhr.status >= 200 && xhr.status < 300 && xhr.responseText) {
                    try {
                        var parsedData = JSON.parse(xhr.responseText);
                        if (isLongPressMenuEnabled()) {
                            try { injectMenuInPanelResponse(parsedData); } catch (eInj) {}
                        }
                        cb(null, parsedData);
                    } catch (e2) {
                        youtv.report("browse-overlay: parse err " + e2);
                        cb("Parse error", null);
                    }
                } else {
                    youtv.report("browse-overlay: HTTP " + xhr.status + " for " + browseId);
                    cb("HTTP " + xhr.status, null);
                }
            };
            xhr.onerror = function () {
                youtv.report("browse-overlay: network err for " + browseId);
                cb("Network error", null);
            };
            xhr.ontimeout = function () {
                youtv.report("browse-overlay: timeout for " + browseId);
                cb("Timeout", null);
            };
            xhr.send(JSON.stringify({ context: ctx, browseId: browseId }));
        } catch (e) {
            youtv.report("browse-overlay: send err " + e);
            cb(String(e), null);
        }
    }

    function fetchLibraryShelves(cb) {
        browseLoadingTab = "library";
        var slots = { history: null, wl: null, playlists: null };
        var doneCount = 0;

        function rebuildAndNotify() {
            var built = [];
            if (slots.history && slots.history.length) built.push({ title: "History", items: slots.history });
            if (slots.wl && slots.wl.length) built.push({ title: "Watch later", items: slots.wl });
            if (slots.playlists && slots.playlists.length) built.push({ title: "Playlists", items: slots.playlists });
            libraryShelves = built;
            if (doneCount >= 3 && browseLoadingTab === "library") browseLoadingTab = null;
            if (browseBackdrop && browseTab === "library" && !browsePlaylistStack) {
                if (built.length > 0 || doneCount >= 3) renderBrowseList(null);
            }
            if (doneCount >= 3 && typeof cb === "function") cb(null, built);
        }

        fetchInnerTubeBrowse("FEhistory", function (err, data) {
            doneCount++;
            if (!err && data) {
                var arr = [];
                indexResponseVideos(data, arr, false);
                slots.history = arr;
                youtv.report("browse-overlay: History (" + arr.length + ")");
            }
            rebuildAndNotify();
        });

        fetchInnerTubeBrowse("VLWL", function (err, data) {
            doneCount++;
            if (!err && data) {
                var arr = [];
                indexResponseVideos(data, arr, false);
                slots.wl = arr;
                youtv.report("browse-overlay: Watch later (" + arr.length + ")");
            }
            rebuildAndNotify();
        });

        fetchInnerTubeBrowse("FEplaylist_aggregation", function (err, data) {
            doneCount++;
            if (!err && data) {
                var arr = [];
                indexResponseVideos(data, arr, true);
                slots.playlists = arr;
                youtv.report("browse-overlay: Playlists (" + arr.length + ")");
            }
            rebuildAndNotify();
        });
    }

    function fetchBrowseFeedOnDemand(tabName, cb) {
        if (tabName === "library") {
            fetchLibraryShelves(cb);
            return;
        }
        var browseId = tabName === "subs" ? "FEsubscriptions" : "FEwhat_to_watch";
        browseLoadingTab = tabName;
        fetchInnerTubeBrowse(browseId, function (err, data) {
            if (browseLoadingTab === tabName) browseLoadingTab = null;
            if (err || !data) {
                cb(err || "Error", []);
                return;
            }
            var fresh = [];
            indexResponseVideos(data, fresh, false);
            setBrowseFeedForTab(tabName, fresh);
            youtv.report("browse-overlay: fetched " + tabName + " (" + fresh.length + " videos)");
            cb(null, fresh);
        });
    }

    function openBrowsePlaylist(item) {
        if (!item || !item.browseId) return;
        browsePlaylistStack = { title: item.title || item.browseId, items: [] };
        browseZone = "list";
        browseListIdx = 0;
        renderBrowseList("Loading " + browsePlaylistStack.title + "...");
        var targetId = item.browseId;
        fetchInnerTubeBrowse(targetId, function (err, data) {
            if (!browseBackdrop || !browsePlaylistStack) return;
            var vids = [];
            if (!err && data) indexResponseVideos(data, vids, false);
            browsePlaylistStack.items = vids;
            browseListIdx = 0;
            renderBrowseList(null);
        });
    }

    function styleBrowseCardVisual(card, foc) {
        var thumbWrap = card._thumbWrap;
        var titleEl = card._titleEl;
        var subEl = card._subEl;
        var metaEl = card._metaEl;
        var badgeEl = card._badgeEl;
        if (thumbWrap) {
            thumbWrap.style.borderColor = foc ? "#ffffff" : "transparent";
            thumbWrap.style.transform = foc ? "scale(1.035)" : "scale(1)";
            thumbWrap.style.boxShadow = foc ? "0 12px 30px rgba(0,0,0,0.8)" : "0 4px 14px rgba(0,0,0,0.35)";
        }
        if (titleEl) titleEl.style.color = foc ? "#ffffff" : "rgba(255,255,255,0.88)";
        if (subEl) subEl.style.color = foc ? "rgba(255,255,255,0.88)" : "rgba(255,255,255,0.62)";
        if (metaEl) metaEl.style.color = foc ? "rgba(255,255,255,0.82)" : "rgba(255,255,255,0.55)";
        if (badgeEl && card._item && card._item.kind !== "playlist") {
            badgeEl.style.display = isInQueue(card._item.videoId) ? "inline-flex" : "none";
        }
    }

    function updateBrowseFocusVisuals() {
        // Tab pills
        for (var t = 0; t < browseTabEls.length; t++) {
            var tabEl = browseTabEls[t];
            var isSelected = tabEl._tab === browseTab;
            var isFocused = browseZone === "tabs" && isSelected;
            if (isFocused) {
                tabEl.style.background = "#ffffff";
                tabEl.style.color = "#0f0f0f";
                tabEl.style.borderColor = "#ffffff";
                tabEl.style.transform = "scale(1.04)";
            } else if (isSelected) {
                tabEl.style.background = "rgba(255,255,255,0.22)";
                tabEl.style.color = "#ffffff";
                tabEl.style.borderColor = "rgba(255,255,255,0.45)";
                tabEl.style.transform = "scale(1)";
            } else {
                tabEl.style.background = "rgba(255,255,255,0.1)";
                tabEl.style.color = "rgba(255,255,255,0.75)";
                tabEl.style.borderColor = "transparent";
                tabEl.style.transform = "scale(1)";
            }
        }
        // Horizontal Library shelf rows
        if (browseShelfRows.length > 0) {
            browseRowIdx = Math.max(0, Math.min(browseShelfRows.length - 1, browseRowIdx));
            var curRow = browseShelfRows[browseRowIdx];
            if (curRow && curRow.cards.length) {
                browseColIdx = Math.max(0, Math.min(curRow.cards.length - 1, browseColIdx));
            } else {
                browseColIdx = 0;
            }
            for (var r = 0; r < browseShelfRows.length; r++) {
                var rCards = browseShelfRows[r].cards;
                for (var c = 0; c < rCards.length; c++) {
                    var focRow = browseZone === "rows" && r === browseRowIdx && c === browseColIdx;
                    styleBrowseCardVisual(rCards[c], focRow);
                }
            }
            if (browseZone === "rows" && curRow && curRow.cards[browseColIdx]) {
                scrollVerticalTo(browseListEl, browseTrackEl, curRow.secEl || curRow.rowEl);
                scrollHorizontalTo(curRow, curRow.cards[browseColIdx]);
            }
            return;
        }
        // 3-column video grid tiles
        if (browseRows.length) {
            browseListIdx = Math.max(0, Math.min(browseRows.length - 1, browseListIdx));
        } else {
            browseListIdx = 0;
        }
        for (var i = 0; i < browseRows.length; i++) {
            styleBrowseCardVisual(browseRows[i], browseZone === "list" && i === browseListIdx);
        }
        if (browseZone === "list" && browseRows[browseListIdx]) {
            scrollVerticalTo(browseListEl, browseTrackEl, browseRows[browseListIdx]);
        } else if (browseZone === "tabs" && browseTrackEl) {
            browseScrollY = 0;
            browseTrackEl.style.transform = "translate3d(0,0,0)";
        }
    }

    function getFocusedBrowseEntry() {
        if (browseZone === "rows") {
            var r = browseShelfRows[browseRowIdx];
            return (r && r.cards[browseColIdx] && r.cards[browseColIdx]._item) || null;
        }
        if (browseZone === "list") {
            return (browseRows[browseListIdx] && browseRows[browseListIdx]._item) || null;
        }
        return null;
    }

    function activateBrowseCard(entry) {
        if (!entry) return;
        if (entry.kind === "playlist" && entry.browseId) {
            openBrowsePlaylist(entry);
            return;
        }
        closeBrowseOverlay();
        playVideoItem(entry);
    }

    function createBrowseCardEl(entry, isRowCard) {
        var card = document.createElement("div");
        card.style.cssText = isRowCard
            ? "width:430px;display:flex;flex-direction:column;gap:10px;cursor:pointer;box-sizing:border-box;flex-shrink:0;"
            : "width:calc(33.333% - 24px);margin:0 12px 30px 12px;display:flex;flex-direction:column;gap:10px;cursor:pointer;box-sizing:border-box;flex-shrink:0;";

        var thumbWrap = document.createElement("div");
        thumbWrap.style.cssText =
            "position:relative;width:100%;padding-bottom:56.25%;border-radius:14px;overflow:hidden;" +
            "background:rgba(255,255,255,0.1);border:4px solid transparent;box-sizing:border-box;";

        var thumbUrl = entry.thumb || (entry.videoId ? ("https://i.ytimg.com/vi/" + encodeURIComponent(entry.videoId) + "/mqdefault.jpg") : "");
        if (thumbUrl) {
            var thumb = document.createElement("img");
            thumb.src = thumbUrl;
            thumb.style.cssText =
                "position:absolute;top:0;left:0;width:100%;height:100%;object-fit:cover;display:block;";
            thumbWrap.appendChild(thumb);
        } else {
            var placeholder = document.createElement("div");
            placeholder.textContent = "\u2630";
            placeholder.style.cssText =
                "position:absolute;top:0;left:0;width:100%;height:100%;display:flex;align-items:center;" +
                "justify-content:center;font-size:48px;color:rgba(255,255,255,0.65);";
            thumbWrap.appendChild(placeholder);
        }

        var badge = document.createElement("span");
        if (entry.kind === "playlist") {
            badge.textContent = "\u2630 Playlist";
            badge.style.cssText =
                "display:inline-flex;align-items:center;position:absolute;bottom:10px;right:10px;" +
                "padding:5px 12px;border-radius:8px;background:rgba(12,12,12,0.88);" +
                "color:#ffffff;font-size:15px;font-weight:700;";
        } else {
            badge.textContent = "\u2713 In queue";
            badge.style.cssText =
                "display:none;align-items:center;position:absolute;top:10px;right:10px;" +
                "padding:5px 12px;border-radius:999px;background:rgba(15,15,15,0.9);" +
                "border:1.5px solid rgba(255,255,255,0.7);color:#ffffff;" +
                "font-size:15px;font-weight:700;box-shadow:0 2px 8px rgba(0,0,0,0.6);";
        }
        thumbWrap.appendChild(badge);
        card.appendChild(thumbWrap);

        var tEl = document.createElement("div");
        tEl.textContent = entry.title || entry.videoId || entry.browseId;
        tEl.style.cssText =
            "font-size:23px;font-weight:700;line-height:1.25;padding:0 4px;" +
            "text-shadow:0 1px 5px rgba(0,0,0,0.9);" +
            "display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;";
        card.appendChild(tEl);

        var cEl = null;
        if (entry.channel) {
            cEl = document.createElement("div");
            cEl.textContent = entry.channel;
            cEl.style.cssText =
                "font-size:18px;padding:0 4px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" +
                "text-shadow:0 1px 4px rgba(0,0,0,0.9);margin-top:-2px;";
            card.appendChild(cEl);
        }

        var mEl = null;
        if (entry.metaText) {
            mEl = document.createElement("div");
            mEl.textContent = entry.metaText;
            mEl.style.cssText =
                "font-size:16px;padding:0 4px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" +
                "text-shadow:0 1px 4px rgba(0,0,0,0.9);margin-top:-4px;";
            card.appendChild(mEl);
        }

        card._item = entry;
        card._thumbWrap = thumbWrap;
        card._titleEl = tEl;
        card._subEl = cEl;
        card._metaEl = mEl;
        card._badgeEl = badge;
        card.addEventListener("click", function () { activateBrowseCard(entry); });
        return card;
    }

    function renderBrowseList(statusMsg) {
        if (!browseTrackEl) return;
        while (browseTrackEl.firstChild) browseTrackEl.removeChild(browseTrackEl.firstChild);
        browseRows = [];
        browseShelfRows = [];
        browseScrollY = 0;
        browseTrackEl.style.transform = "translate3d(0,0,0)";

        if (statusMsg) {
            browseTrackEl.style.flexDirection = "column";
            browseTrackEl.style.flexWrap = "nowrap";
            var msgEl = document.createElement("div");
            msgEl.textContent = statusMsg;
            msgEl.style.cssText = "width:100%;font-size:22px;color:rgba(255,255,255,0.75);padding:32px 12px;line-height:1.5;";
            browseTrackEl.appendChild(msgEl);
            updateBrowseFocusVisuals();
            return;
        }

        // Library horizontal scrollable rows (History, Watch later, Playlists, ...)
        if (browseTab === "library" && !browsePlaylistStack) {
            browseTrackEl.style.flexDirection = "column";
            browseTrackEl.style.flexWrap = "nowrap";
            if (!libraryShelves || !libraryShelves.length) {
                var emptyLib = document.createElement("div");
                emptyLib.textContent = "No " + getBrowseTabLabel("library") + " sections loaded yet. Press OK on " + getBrowseTabLabel("library") + " to retry.";
                emptyLib.style.cssText = "width:100%;font-size:22px;color:rgba(255,255,255,0.75);padding:32px 12px;line-height:1.5;";
                browseTrackEl.appendChild(emptyLib);
                if (browseZone === "rows") browseZone = "tabs";
                updateBrowseFocusVisuals();
                return;
            }
            for (var s = 0; s < libraryShelves.length; s++) {
                var shelf = libraryShelves[s];
                if (!shelf || !shelf.items || !shelf.items.length) continue;
                var secWrap = document.createElement("div");
                secWrap.style.cssText = "display:flex;flex-direction:column;gap:8px;margin-bottom:26px;flex-shrink:0;";

                var secHeader = document.createElement("div");
                secHeader.textContent = shelf.title || "Library";
                secHeader.style.cssText =
                    "font-size:27px;font-weight:700;color:#ffffff;padding:0 12px;" +
                    "text-shadow:0 1px 5px rgba(0,0,0,0.9);";
                secWrap.appendChild(secHeader);

                var hRow = document.createElement("div");
                hRow.style.cssText =
                    "position:relative;width:100%;overflow:hidden;padding:10px 0 12px 0;box-sizing:border-box;";

                var hTrack = document.createElement("div");
                hTrack.style.cssText =
                    "position:relative;display:flex;flex-direction:row;gap:24px;padding:0 12px;box-sizing:border-box;" +
                    "will-change:transform;transition:transform 0.14s ease-out;transform:translate3d(0,0,0);";

                var rowCards = [];
                for (var ci = 0; ci < shelf.items.length; ci++) {
                    var rCard = createBrowseCardEl(shelf.items[ci], true);
                    hTrack.appendChild(rCard);
                    rowCards.push(rCard);
                }
                hRow.appendChild(hTrack);
                secWrap.appendChild(hRow);
                browseTrackEl.appendChild(secWrap);
                browseShelfRows.push({ secEl: secWrap, rowEl: hRow, trackEl: hTrack, scrollX: 0, cards: rowCards });
            }
            if (browseZone === "list") browseZone = "rows";
            updateBrowseFocusVisuals();
            return;
        }

        // 3-column grid (Home, Subscriptions, or Library Playlist drill-down)
        browseTrackEl.style.flexDirection = "row";
        browseTrackEl.style.flexWrap = "wrap";
        var items = browsePlaylistStack ? browsePlaylistStack.items : getBrowseFeedForTab(browseTab);

        if (browsePlaylistStack) {
            var plBanner = document.createElement("div");
            plBanner.textContent = "\u2190  " + browsePlaylistStack.title + "   (Back to return to Library)";
            plBanner.style.cssText =
                "width:100%;font-size:22px;font-weight:700;color:#ffffff;padding:2px 12px 14px;" +
                "text-shadow:0 1px 4px rgba(0,0,0,0.85);flex-shrink:0;";
            browseTrackEl.appendChild(plBanner);
        }

        if (!items || !items.length) {
            var emptyEl = document.createElement("div");
            emptyEl.textContent = browsePlaylistStack
                ? "This playlist has no videos."
                : ("No " + getBrowseTabLabel(browseTab) + " videos loaded yet. Press OK on " + getBrowseTabLabel(browseTab) + " to retry.");
            emptyEl.style.cssText = "width:100%;font-size:22px;color:rgba(255,255,255,0.75);padding:32px 12px;line-height:1.5;";
            browseTrackEl.appendChild(emptyEl);
            if (browseZone === "list" && !browsePlaylistStack) browseZone = "tabs";
            updateBrowseFocusVisuals();
            return;
        }

        for (var i = 0; i < items.length; i++) {
            var gCard = createBrowseCardEl(items[i], false);
            browseTrackEl.appendChild(gCard);
            browseRows.push(gCard);
        }
        updateBrowseFocusVisuals();
    }

    function switchBrowseTab(tabName, forceRefresh) {
        browseTab = normalizeBrowseTab(tabName);
        browsePlaylistStack = null;
        browseListIdx = 0;
        browseRowIdx = 0;
        browseColIdx = 0;
        var hasCached = browseTab === "library"
            ? (libraryShelves && libraryShelves.length > 0)
            : (getBrowseFeedForTab(browseTab).length > 0);
        if (!forceRefresh && hasCached) {
            renderBrowseList(null);
            return;
        }
        renderBrowseList("Loading " + getBrowseTabLabel(browseTab) + "...");
        var requestedTab = browseTab;
        fetchBrowseFeedOnDemand(requestedTab, function () {
            if (!browseBackdrop || browseTab !== requestedTab) return;
            renderBrowseList(null);
        });
    }

    function openBrowseOverlay(initialTab) {
        if (typeof document === "undefined") return;
        try {
            closeActionMenu();
            closeQueueDrawer();
            closeBrowseOverlay();
            var root = document.body || document.documentElement;
            if (!root) return;

            browseTab = normalizeBrowseTab(initialTab);
            var initialItems = getBrowseFeedForTab(browseTab);
            browseZone = initialItems.length > 0 ? "list" : "tabs";
            browseListIdx = 0;

            var backdrop = document.createElement("div");
            backdrop.id = "birdy-browse-overlay-backdrop";
            backdrop.className = "birdy-dim-backdrop";
            backdrop.style.cssText =
                "position:fixed;inset:0;z-index:2147483647;background:rgba(10,10,10,0.72);" +
                "display:flex;flex-direction:column;padding:34px 48px 20px;gap:18px;" +
                "box-sizing:border-box;font-family:Roboto,'YouTube Sans',Arial,sans-serif;" +
                "opacity:0;transition:opacity 0.18s ease-out;";

            // Top header bar: Home | Subscriptions | Library pills on left, controls hint on right
            var topBar = document.createElement("div");
            topBar.id = "birdy-browse-overlay-drawer";
            topBar.style.cssText =
                "display:flex;align-items:center;justify-content:space-between;gap:16px;flex-shrink:0;padding:0 10px;";

            var tabBar = document.createElement("div");
            tabBar.style.cssText = "display:flex;align-items:center;gap:12px;";
            browseTabEls = [];
            for (var ti = 0; ti < BROWSE_TABS.length; ti++) {
                (function (tabId) {
                    var pill = document.createElement("div");
                    pill.textContent = getBrowseTabLabel(tabId);
                    pill._tab = tabId;
                    pill.style.cssText =
                        "display:inline-flex;align-items:center;justify-content:center;height:48px;padding:0 26px;" +
                        "border-radius:999px;font-size:21px;font-weight:700;cursor:pointer;" +
                        "border:2px solid transparent;box-sizing:border-box;" +
                        "transition:background 0.12s,color 0.12s,transform 0.12s;";
                    pill.addEventListener("click", function () {
                        browseZone = "tabs";
                        switchBrowseTab(tabId, false);
                    });
                    tabBar.appendChild(pill);
                    browseTabEls.push(pill);
                })(BROWSE_TABS[ti]);
            }
            topBar.appendChild(tabBar);
            backdrop.appendChild(topBar);

            // Full-screen translucent viewport + GPU-translated inner track (Cobalt-safe 60fps scroll)
            var viewport = document.createElement("div");
            viewport.style.cssText =
                "flex:1;position:relative;overflow:hidden;box-sizing:border-box;";
            var track = document.createElement("div");
            track.style.cssText =
                "position:relative;display:flex;flex-wrap:wrap;align-content:flex-start;" +
                "padding:8px 0 36px 0;box-sizing:border-box;will-change:transform;" +
                "transition:transform 0.16s ease-out;transform:translate3d(0,0,0);";
            viewport.appendChild(track);
            backdrop.appendChild(viewport);
            browseListEl = viewport;
            browseTrackEl = track;
            browseScrollY = 0;

            root.appendChild(backdrop);
            browseBackdrop = backdrop;
            browseOpenedAt = Date.now();
            if (typeof requestAnimationFrame === "function") {
                requestAnimationFrame(function () { backdrop.style.opacity = "1"; });
            } else {
                backdrop.style.opacity = "1";
            }

            switchBrowseTab(browseTab, false);
            youtv.report("browse-overlay: opened (" + browseTab + ", cached=" + initialItems.length + ")");
        } catch (err) {
            youtv.report("browse-overlay: open ERROR " + err);
        }
    }

    // ---- Native Long-Press Menu Button Handler & Queue Drawer Controller ----------------------
    var lastNativeMenuActionAt = 0;

    function detectNativeQueueAction(el) {
        if (!el) return null;
        if (el.closest && el.closest("#birdytv-settings-hub, #birdy-queue-drawer, #birdy-browse-overlay-drawer, #birdy-queue-action-backdrop, #birdy-dim-drawer, #birdy-custom-speed-drawer")) {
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

        document.addEventListener("keyup", function (e) {
            if (!browseBackdrop) return;
            var code = e.keyCode || e.which;
            if (e.preventDefault) e.preventDefault();
            if (e.stopPropagation) e.stopPropagation();
            if (e.stopImmediatePropagation) e.stopImmediatePropagation();
            if (code === 13 || code === 23 || code === 66) {
                if (browsePopupEl && browsePopupWaitKeyup) {
                    browsePopupWaitKeyup = false;
                    clearBrowseOkTimer();
                    return;
                }
                if (browseOkDownAt > 0) {
                    var wasLong = browseOkLongFired;
                    clearBrowseOkTimer();
                    if (!wasLong && !browsePopupEl) {
                        var entry = getFocusedBrowseEntry();
                        if (entry) activateBrowseCard(entry);
                    }
                }
            }
        }, true);

        document.addEventListener("keydown", function (e) {
            var code = e.keyCode || e.which;

            // 0. In-Player Home & Subscriptions Full-Screen Translucent Overlay navigation
            if (browseBackdrop) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                if (Date.now() - browseOpenedAt < 240) return;

                if (browsePopupEl) {
                    if (code === 13 || code === 23 || code === 66) {
                        if (browsePopupWaitKeyup || Date.now() - browsePopupOpenedAt < 250 || e.repeat) return;
                        var pBtn = browsePopupBtns[browsePopupIdx];
                        if (pBtn && typeof pBtn._run === "function") pBtn._run();
                    } else if (code === 38) {
                        browsePopupWaitKeyup = false;
                        updateBrowsePopupFocus(browsePopupIdx - 1);
                    } else if (code === 40) {
                        browsePopupWaitKeyup = false;
                        updateBrowsePopupFocus(browsePopupIdx + 1);
                    } else if (code === 27 || code === 8 || code === 4 || code === 37) {
                        closeBrowsePopup();
                    }
                    return;
                }

                if (code === 27 || code === 8 || code === 4) {
                    clearBrowseOkTimer();
                    if (browsePlaylistStack) {
                        browsePlaylistStack = null;
                        browseZone = "rows";
                        renderBrowseList(null);
                    } else {
                        closeBrowseOverlay();
                    }
                    return;
                }
                if (browseZone === "tabs") {
                    clearBrowseOkTimer();
                    if (code === 37 || code === 39) {
                        var curTi = BROWSE_TABS.indexOf(browseTab);
                        if (curTi === -1) curTi = 0;
                        var nextTi = code === 39
                            ? (curTi + 1) % BROWSE_TABS.length
                            : (curTi - 1 + BROWSE_TABS.length) % BROWSE_TABS.length;
                        switchBrowseTab(BROWSE_TABS[nextTi], false);
                    } else if (code === 40) {
                        if (browseShelfRows.length > 0) {
                            browseZone = "rows";
                            browseRowIdx = 0;
                            browseColIdx = 0;
                            updateBrowseFocusVisuals();
                        } else if (browseRows.length > 0) {
                            browseZone = "list";
                            browseListIdx = 0;
                            updateBrowseFocusVisuals();
                        }
                    } else if ((code === 13 || code === 23 || code === 66) && !e.repeat) {
                        switchBrowseTab(browseTab, true);
                    }
                    return;
                }

                // OK short-press (Play / Open playlist) vs long-press (~420ms -> Queue Action Menu)
                // Note: Cobalt may send repeat keydown with e.repeat === false, so never reset while browseOkDownAt > 0!
                if (code === 13 || code === 23 || code === 66) {
                    var focusedEntry = getFocusedBrowseEntry();
                    if (!focusedEntry) return;
                    if (browseOkDownAt === 0) {
                        browseOkDownAt = Date.now();
                        browseOkLongFired = false;
                        if (focusedEntry.kind !== "playlist") {
                            browseOkTimer = setTimeout(function () {
                                browseOkTimer = null;
                                if (!browseBackdrop || browsePopupEl || browseOkDownAt <= 0) return;
                                browseOkLongFired = true;
                                openBrowseItemPopup(focusedEntry);
                            }, 600);
                        }
                    } else if (!browseOkLongFired && focusedEntry.kind !== "playlist" &&
                        Date.now() - browseOkDownAt >= 580) {
                        if (browseOkTimer) { clearTimeout(browseOkTimer); browseOkTimer = null; }
                        browseOkLongFired = true;
                        openBrowseItemPopup(focusedEntry);
                    }
                    return;
                }

                clearBrowseOkTimer();
                if (browseZone === "rows") {
                    var activeRow = browseShelfRows[browseRowIdx];
                    if (code === 38) {
                        if (browseRowIdx <= 0) {
                            browseZone = "tabs";
                            updateBrowseFocusVisuals();
                        } else {
                            browseRowIdx--;
                            updateBrowseFocusVisuals();
                        }
                    } else if (code === 40) {
                        if (browseRowIdx < browseShelfRows.length - 1) {
                            browseRowIdx++;
                            updateBrowseFocusVisuals();
                        }
                    } else if (code === 37) {
                        if (browseColIdx > 0) {
                            browseColIdx--;
                            updateBrowseFocusVisuals();
                        }
                    } else if (code === 39) {
                        if (activeRow && browseColIdx < activeRow.cards.length - 1) {
                            browseColIdx++;
                            updateBrowseFocusVisuals();
                        }
                    }
                } else {
                    if (code === 38) {
                        if (browseListIdx < BROWSE_COLS) {
                            browseZone = "tabs";
                            updateBrowseFocusVisuals();
                        } else {
                            browseListIdx -= BROWSE_COLS;
                            updateBrowseFocusVisuals();
                        }
                    } else if (code === 40) {
                        if (browseListIdx + BROWSE_COLS < browseRows.length) {
                            browseListIdx += BROWSE_COLS;
                            updateBrowseFocusVisuals();
                        } else if (browseListIdx < browseRows.length - 1 &&
                            Math.floor(browseListIdx / BROWSE_COLS) < Math.floor((browseRows.length - 1) / BROWSE_COLS)) {
                            browseListIdx = browseRows.length - 1;
                            updateBrowseFocusVisuals();
                        }
                    } else if (code === 37) {
                        if (browseListIdx % BROWSE_COLS > 0) {
                            browseListIdx--;
                            updateBrowseFocusVisuals();
                        }
                    } else if (code === 39) {
                        if ((browseListIdx % BROWSE_COLS) < (BROWSE_COLS - 1) && browseListIdx + 1 < browseRows.length) {
                            browseListIdx++;
                            updateBrowseFocusVisuals();
                        }
                    }
                }
                return;
            }

            // 1. Queue Drawer navigation
            if (queueBackdrop) {
                if (e.preventDefault) e.preventDefault();
                if (e.stopPropagation) e.stopPropagation();
                if (e.stopImmediatePropagation) e.stopImmediatePropagation();
                if (code === 38) updateQueueDrawerFocus(queueFocusIdx - 1);
                else if (code === 40) updateQueueDrawerFocus(queueFocusIdx + 1);
                else if (code === 39 && queueRows[queueFocusIdx] && queueRows[queueFocusIdx]._kind === "video") {
                    var rmRow = queueRows[queueFocusIdx];
                    if (rmRow._removing) return;
                    rmRow._removing = true;
                    var rIdx = rmRow._idx;
                    rmRow.style.transition = "transform 180ms cubic-bezier(0.4, 0, 1, 1), opacity 160ms ease-in";
                    rmRow.style.transform = "translate3d(140px, 0, 0)";
                    rmRow.style.opacity = "0";
                    setTimeout(function () {
                        queue.splice(rIdx, 1);
                        saveQueue(queue);
                        if (!queueBackdrop) return;
                        openQueueDrawer();
                        if (queueRows.length) updateQueueDrawerFocus(Math.min(rIdx, queueRows.length - 1));
                    }, 185);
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
            var qEnabled = isQueueEnabled();
            var navEnabled = isTopNavEnabled();
            if (!qEnabled && !navEnabled) return;
            if (!text) return;
            // Fast-path 1: native long-press context menu panel response (only when Long-press queue menu is enabled)
            if (qEnabled && isLongPressMenuEnabled() && (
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
                var feedOut = null;
                if (navEnabled && !response.transportControls && text.indexOf("watchNextResults") === -1) {
                    var h = "";
                    try { h = String(location.hash || "").toLowerCase(); } catch (e) {}
                    if (text.indexOf("FEsubscriptions") !== -1 || h.indexOf("subscriptions") !== -1) {
                        if (response.contents) subsFeed = [];
                        feedOut = subsFeed;
                    } else if (text.indexOf("FElibrary") !== -1 || h.indexOf("library") !== -1) {
                        if (response.contents) {
                            libraryFeed = [];
                            libraryShelves = extractBrowseShelves(response);
                        }
                        feedOut = libraryFeed;
                    } else if (text.indexOf("FEwhat_to_watch") !== -1 || h === "" || h === "#/" || h.indexOf("home") !== -1 || h.indexOf("browse") !== -1) {
                        if (response.contents) homeFeed = [];
                        feedOut = homeFeed;
                    }
                }
                indexResponseVideos(response, feedOut, feedOut === libraryFeed);
            }
        }
    });

    if (typeof setInterval === "function") {
        setInterval(function () {
            if (typeof document !== "undefined" && document.hidden) return;
            bindEndedListener();
        }, 1200);
    }

    window.birdyCobaltNavigate = function (url) {
        if (!url || !nativeDeepLinkListeners.length) return false;
        var ok = false;
        for (var i = 0; i < nativeDeepLinkListeners.length; i++) {
            try {
                nativeDeepLinkListeners[i](url);
                ok = true;
            } catch (e) {}
        }
        return ok;
    };

    window.birdyQueue = {
        openDrawer: openQueueDrawer,
        openBrowseOverlay: openBrowseOverlay,
        count: function () { return queue.length; },
        addPlayNext: addPlayNext,
        addToEnd: addToEnd
    };
})();
