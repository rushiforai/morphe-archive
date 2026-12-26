// @id clean-links
// @name Clean Tracking Links
// @version 0.1.0-lab
// @description Strips tracking query parameters while keeping Discord CDN URLs intact.
(function () {
    var TRACKERS = [
        "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content",
        "fbclid", "gclid", "igsh", "igshid", "si", "s", "t", "feature", "ref_src", "ref"
    ];
    var MEDIA_CDN = /^https?:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net)\/(?:emojis|stickers)\//i;

    function cleanUrl(raw) {
        if (!raw || MEDIA_CDN.test(raw)) return raw;
        var qIdx = raw.indexOf("?");
        if (qIdx < 0) return raw;
        var hashIdx = raw.indexOf("#", qIdx);
        var base = raw.slice(0, qIdx);
        var query = hashIdx >= 0 ? raw.slice(qIdx + 1, hashIdx) : raw.slice(qIdx + 1);
        var hash = hashIdx >= 0 ? raw.slice(hashIdx) : "";
        var parts = query.split("&").filter(function (kv) {
            if (!kv) return false;
            var key = decodeURIComponent(kv.split("=")[0] || "").toLowerCase();
            return TRACKERS.indexOf(key) < 0;
        });
        return parts.length ? base + "?" + parts.join("&") + hash : base + hash;
    }

    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            return String(text).replace(/https?:\/\/[^\s<>()]+/g, cleanUrl);
        }
    });
    bc.log("I", "clean-links", "ready");
})();
