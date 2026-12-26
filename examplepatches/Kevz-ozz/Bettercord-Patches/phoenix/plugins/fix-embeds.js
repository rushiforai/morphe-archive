// @id fix-embeds
// @name Fix Link Previews
// @version 0.1.0-lab
// @description Rewrites X/Twitter, Reddit, TikTok, and Instagram links to embed-friendly hosts.
(function () {
    var RULES = [
        [/^https?:\/\/(?:www\.|mobile\.)?(?:twitter\.com|x\.com)\//i, "https://fxtwitter.com/"],
        [/^https?:\/\/(?:www\.|old\.|new\.)?reddit\.com\//i, "https://rxddit.com/"],
        [/^https?:\/\/(?:www\.|vm\.|vt\.)?tiktok\.com\//i, "https://tnktok.com/"],
        [/^https?:\/\/(?:www\.)?instagram\.com\//i, "https://ddinstagram.com/"]
    ];

    function rewriteUrl(url) {
        for (var i = 0; i < RULES.length; i++) {
            if (RULES[i][0].test(url)) return url.replace(RULES[i][0], RULES[i][1]);
        }
        return url;
    }

    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            return String(text).replace(/https?:\/\/[^\s<>()]+/g, rewriteUrl);
        }
    });
    bc.log("I", "fix-embeds", "ready");
})();
