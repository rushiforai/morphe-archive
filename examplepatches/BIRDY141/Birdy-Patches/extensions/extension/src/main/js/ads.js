// Block ads:
// - video ads: remove the ad schedule from player responses before the player reads it;
// - sponsored tiles in feeds ("Patrocinado"): remove ad slot items from every list.
// Based on utv-runtime's "adblock" patch (MIT License, Copyright (c) 2026 Dylan Duff) and
// ysamjo/morphe-patches (GPLv3).
(function () {
    if (!window.youtv) return;

    var AD_KEYS = ["adPlacements", "adSlots", "playerAds", "adBreakHeartbeatParams"];

    // Feed items that are ads. Seen on Home (7.32.300): adSlotRenderer wrapping an
    // inFeedAdLayoutRenderer, as the first tile of the first shelf.
    var AD_ITEM_KEYS = ["adSlotRenderer", "inFeedAdLayoutRenderer", "promotedVideoRenderer",
        "compactPromotedVideoRenderer", "promotedSparklesWebRenderer", "reelAdRenderer", "shortsAdRenderer",
        "shortsAdsRenderer", "adParams", "adBreakParams", "adClientParams", "adPlaybackContext",
        "adBreakServiceRenderer", "adRenderer", "adPlacementRenderer", "reelPlayerAdOverlayRenderer",
        "adInfoRenderer", "adBadgeRenderer", "REEL_PLAYER_OVERLAY_STYLE_AD"];

    function stripAds(value) {
        var hit = false;
        for (var i = 0; i < AD_KEYS.length; i++) {
            if (Object.prototype.hasOwnProperty.call(value, AD_KEYS[i])) {
                delete value[AD_KEYS[i]];
                hit = true;
            }
        }
        var nested = value.playerResponse;
        if (nested && typeof nested === "object") hit = stripAds(nested) || hit;
        return hit;
    }

    function isAdItem(item) {
        if (!item || typeof item !== "object" || Array.isArray(item)) return false;
        if (item.isAd === true) return true;
        for (var i = 0; i < AD_ITEM_KEYS.length; i++) {
            if (Object.prototype.hasOwnProperty.call(item, AD_ITEM_KEYS[i])) return true;
        }
        var ep = (item.command && item.command.reelWatchEndpoint) || item.reelWatchEndpoint;
        if (ep && (ep.adParams || ep.adBreakParams || ep.adPlaybackContext || ep.adClientParams)) return true;
        var overlay = item.reelPlayerOverlayRenderer;
        if (overlay && (overlay.style === "REEL_PLAYER_OVERLAY_STYLE_AD" || overlay.adRenderer || overlay.adInfo || overlay.adBadgeRenderer)) return true;
        return false;
    }

    var adsFeature = youtv.feature({
        id: "ads",
        nameKey: "feature.ads.name",
        summaryKey: "feature.ads.summary",
        defaultEnabled: true,
        beforeTree: function (response) {
            if (stripAds(response)) youtv.report("ads: removed ad schedule");
        },
        treeFilter: {
            markers: AD_ITEM_KEYS,
            eligible: function (response) {
                return !!(response.contents || response.onResponseReceivedActions || response.onResponseReceivedEndpoints ||
                    response.continuationContents || response.entries || response.replacementEntries || response.sequenceEntries);
            },
            item: isAdItem,
            report: function (removed) { youtv.report("ads: removed " + removed + " sponsored item(s)"); }
        }
    });

    // Fallback DOM skip for any Shorts ad that bypasses JSON filtering
    if (typeof document !== "undefined" && typeof setInterval === "function") {
        var SPONSORED_RE = /^(Sponsored|Ad|Anuncio|Patrocinado|إعلان|ممول|مُموَّل)$/i;
        var lastSkipAt = 0;

        function hasShortsAdBadge(root) {
            if (!root) return false;
            if (root.querySelector("ytlr-ad-badge-renderer, ytlr-ad-info-renderer, ytlr-ad-button-renderer, [idomkey*='ad-badge'], [idomkey*='ad_badge'], [class*='ad-badge'], [aria-label*='Sponsored']")) {
                return true;
            }
            var nodes = root.querySelectorAll("yt-formatted-string, span, div");
            for (var i = 0; i < nodes.length && i < 120; i++) {
                var n = nodes[i];
                if (n.childElementCount === 0) {
                    var t = (n.textContent || "").trim();
                    if (t && t.length <= 20 && SPONSORED_RE.test(t)) return true;
                }
            }
            return false;
        }

        function fireDownKey() {
            try {
                var target = document.activeElement || document.body || window;
                var ev = new KeyboardEvent("keydown", { key: "ArrowDown", code: "ArrowDown", bubbles: true, cancelable: true });
                try { Object.defineProperty(ev, "keyCode", { get: function () { return 40; } }); } catch (e) {}
                try { Object.defineProperty(ev, "which", { get: function () { return 40; } }); } catch (e) {}
                target.dispatchEvent(ev);
                var evUp = new KeyboardEvent("keyup", { key: "ArrowDown", code: "ArrowDown", bubbles: true, cancelable: true });
                try { Object.defineProperty(evUp, "keyCode", { get: function () { return 40; } }); } catch (e) {}
                try { Object.defineProperty(evUp, "which", { get: function () { return 40; } }); } catch (e) {}
                target.dispatchEvent(evUp);
            } catch (e) {}
        }

        setInterval(function () {
            if (!adsFeature || !adsFeature.enabled()) return;
            if (Date.now() - lastSkipAt < 1200) return;
            var overlay = document.querySelector
                ? document.querySelector("ytlr-reel-player-overlay-renderer, ytlr-shorts-player-overlay-renderer, ytlr-reel-video-renderer, ytlr-shorts-page, [class*='reel-player-overlay']")
                : null;
            if (!overlay) return;
            if (!hasShortsAdBadge(overlay)) return;
            lastSkipAt = Date.now();
            youtv.report("ads: skipping active Shorts ad");
            fireDownKey();
            var video = document.querySelector("video");
            if (video && isFinite(video.duration) && video.duration > 0) {
                try { video.currentTime = video.duration; } catch (e2) {}
            }
        }, 450);
    }
})();
