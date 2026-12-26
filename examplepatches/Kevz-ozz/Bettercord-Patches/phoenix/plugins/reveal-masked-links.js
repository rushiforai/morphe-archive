// @id reveal-masked-links
// @name Reveal Masked Links
// @version 0.1.0-lab
// @description Appends the target host for deceptive masked links while exempting Discord CDN emojis and stickers.
(function () {
    var MEDIA_CDN = /^https?:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net)\/(?:emojis|stickers)\//i;

    function hostOf(url) {
        var m = /^https?:\/\/([^\/:?#]+)/i.exec(url || "");
        return m ? m[1].toLowerCase() : "";
    }

    bc.hook("message.render", {
        before: function (text) {
            if (!text || text.indexOf("](") < 0) return text;
            return String(text).replace(/\[([^\]]+)\]\((https?:\/\/[^)\s]+)\)/g, function (all, label, url) {
                if (MEDIA_CDN.test(url)) return all;
                var h = hostOf(url);
                if (!h || label.toLowerCase().indexOf(h) >= 0) return all;
                return all + " (↗ " + h + ")";
            });
        }
    });
    bc.log("I", "reveal-masked-links", "ready");
})();
