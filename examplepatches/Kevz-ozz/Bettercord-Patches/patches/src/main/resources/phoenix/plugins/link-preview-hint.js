// @id link-preview-hint
// @name Shortened Link Hints
// @version 0.1.0-lab
// @description Tags common URL shorteners (bit.ly, tinyurl, t.co) with a subtle warning badge during render.
(function () {
    var SHORTENERS = /^https?:\/\/(?:bit\.ly|tinyurl\.com|t\.co|goo\.gl|rb\.gy|is\.gd|shorturl\.at)\//i;
    bc.hook("message.render", {
        before: function (text) {
            if (!text) return text;
            return String(text).replace(/https?:\/\/[^\s<>()]+/g, function (url) {
                if (SHORTENERS.test(url)) return url + " [short-link]";
                return url;
            });
        }
    });
    bc.log("I", "link-preview-hint", "ready");
})();
