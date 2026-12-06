// Hide Shorts: the Shorts entry in the main menu and the Shorts shelves in feeds.
// Based on utv-runtime's "shorts" patch (MIT License, Copyright (c) 2026 Dylan Duff).
// Markers (language independent):
// - menu entry: guideEntryRenderer whose navigationEndpoint is a reelWatchEndpoint (after restart)
// - shelf: shelfRenderer.tvhtml5ShelfRendererType "TVHTML5_SHELF_RENDERER_TYPE_SHORTS"
(function () {
    if (!window.youtv) return;

    function isShorts(item) {
        if (!item || typeof item !== "object") return false;
        var entry = item.guideEntryRenderer;
        if (entry) return !!(entry.navigationEndpoint && entry.navigationEndpoint.reelWatchEndpoint);
        var shelf = item.shelfRenderer;
        return !!shelf && shelf.tvhtml5ShelfRendererType === "TVHTML5_SHELF_RENDERER_TYPE_SHORTS";
    }

    function isShortItemAnywhere(item) {
        if (!item || typeof item !== "object") return false;
        if (isShorts(item)) return true;
        if (item.reelShelfRenderer || item.reelItemRenderer || item.shortsLockupViewModel) return true;
        var r = item.tileRenderer || item.gridVideoRenderer || item.videoRenderer ||
            item.compactVideoRenderer || item.lockupViewModel;
        if (!r || typeof r !== "object") return false;
        if (r.style === "TILE_STYLE_YTLR_SHORTS" || r.contentType === "TILE_CONTENT_TYPE_SHORTS") return true;
        var nav = r.navigationEndpoint || r.onSelectCommand;
        if (nav && nav.reelWatchEndpoint) return true;
        var cmd = r.rendererContext && r.rendererContext.commandContext &&
            r.rendererContext.commandContext.onTap && r.rendererContext.commandContext.onTap.innertubeCommand;
        if (cmd && cmd.reelWatchEndpoint) return true;
        var overlays = [];
        if (Array.isArray(r.thumbnailOverlays)) overlays = overlays.concat(r.thumbnailOverlays);
        var th = r.header && r.header.tileHeaderRenderer;
        if (th && Array.isArray(th.thumbnailOverlays)) overlays = overlays.concat(th.thumbnailOverlays);
        for (var i = 0; i < overlays.length; i++) {
            var ts = overlays[i] && overlays[i].thumbnailOverlayTimeStatusRenderer;
            if (ts && ts.style === "SHORTS") return true;
        }
        return false;
    }

    function isHideEverywhereEnabled() {
        try {
            var raw = localStorage.getItem("yt.leanback.default::YOUTV_SHORTS_EVERYWHERE");
            if (!raw) return false;
            var p = youtv.rawParse ? youtv.rawParse(raw) : JSON.parse(raw);
            return p === true || (p && p.data === true);
        } catch (e) {
            return false;
        }
    }

    youtv.feature({
        id: "shorts",
        nameKey: "feature.shorts.name",
        summaryKey: "feature.shorts.summary",
        defaultEnabled: false,
        restart: true,
        treeFilter: {
            markers: ["reelWatchEndpoint", "TVHTML5_SHELF_RENDERER_TYPE_SHORTS"],
            item: isShorts,
            report: function (removed) { youtv.report("shorts: removed " + removed + " item(s)"); }
        }
    });

    youtv.feature({
        id: "shorts-everywhere",
        nameKey: "shorts.everywhere.title",
        summaryKey: "shorts.everywhere.summary",
        defaultEnabled: true,
        onResponse: function (response, settings, text) {
            if (!isHideEverywhereEnabled()) return;
            if (!response || typeof response !== "object") return;
            if (text && typeof text === "string" &&
                text.indexOf("reelWatchEndpoint") === -1 &&
                text.indexOf("SHORTS") === -1 &&
                text.indexOf("reelItemRenderer") === -1 &&
                text.indexOf("reelShelfRenderer") === -1 &&
                text.indexOf("shortsLockupViewModel") === -1) {
                return;
            }
            var removed = 0;
            function walk(node, depth) {
                if (!node || typeof node !== "object" || depth > 28) return;
                if (Array.isArray(node)) {
                    var write = 0;
                    for (var read = 0; read < node.length; read++) {
                        var it = node[read];
                        if (isShortItemAnywhere(it)) {
                            removed++;
                            continue;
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
            if (removed > 0) youtv.report("shorts-everywhere: removed " + removed + " item(s)");
        }
    });
})();
