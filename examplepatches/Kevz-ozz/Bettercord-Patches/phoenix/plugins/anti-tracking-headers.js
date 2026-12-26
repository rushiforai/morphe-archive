// @id anti-tracking-headers
// @name Anti-Tracking URLs
// @version 0.1.0-lab
// @description Strips marketing and referral query parameters on render/copy while preserving Discord CDN media URLs.
(function () {
    var EXTRA_TRACKERS = [
        "mc_cid", "mc_eid", "mkt_tok", "vero_id", "yclid", "_hsenc", "_hsmi",
        "srsltid", "sc_cid", "utm_id", "utm_name", "oly_enc_id", "oly_anon_id"
    ];
    var MEDIA_CDN = /^https?:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net)\/(?:emojis|stickers)\//i;

    function stripExtra(raw) {
        if (!raw || MEDIA_CDN.test(raw)) return raw;
        var qIdx = raw.indexOf("?");
        if (qIdx < 0) return raw;
        var hashIdx = raw.indexOf("#", qIdx);
        var base = raw.slice(0, qIdx);
        var query = hashIdx >= 0 ? raw.slice(qIdx + 1, hashIdx) : raw.slice(qIdx + 1);
        var hash = hashIdx >= 0 ? raw.slice(hashIdx) : "";
        var parts = query.split("&").filter(function (kv) {
            if (!kv) return false;
            var key = "";
            try { key = decodeURIComponent(kv.split("=")[0] || "").toLowerCase(); }
            catch (_) { key = (kv.split("=")[0] || "").toLowerCase(); }
            return EXTRA_TRACKERS.indexOf(key) < 0;
        });
        return parts.length ? base + "?" + parts.join("&") + hash : base + hash;
    }

    bc.hook("message.render", {
        before: function (text) {
            if (!text) return text;
            return String(text).replace(/https?:\/\/[^\s<>()]+/g, stripExtra);
        }
    });
    bc.log("I", "anti-tracking-headers", "ready");
})();
