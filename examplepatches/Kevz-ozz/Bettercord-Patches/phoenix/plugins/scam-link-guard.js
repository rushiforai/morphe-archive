// @id scam-link-guard
// @name Scam Link Guard
// @version 0.1.0-lab
// @description Flags suspicious Discord and Steam lookalike phishing domains in rendered messages.
(function () {
    var LEGIT = {
        "discord.com": 1,
        "discord.gg": 1,
        "discordapp.com": 1,
        "discordapp.net": 1,
        "discord.media": 1,
        "discord.new": 1,
        "steamcommunity.com": 1,
        "steampowered.com": 1,
        "store.steampowered.com": 1
    };
    var SUSPICIOUS = /(discorcl|disc0rd|dlscord|discrod|discrodapp|discord-?nitro|free-?nitro|steancommunity|steamcommunlty|steamcornmunity|stearncommunity)/i;
    bc.hook("message.render", {
        before: function (text) {
            if (!text) return text;
            var s = String(text);
            if (s.indexOf("http") === -1) return s;
            return s.replace(/https?:\/\/([a-zA-Z0-9.-]+)(\/[^\s<>()\[\]]*)?/g, function (full, host) {
                var h = String(host).toLowerCase();
                if (LEGIT[h]) return full;
                if (SUSPICIOUS.test(h)) return full + " [⚠ scam lookalike]";
                return full;
            });
        }
    });
    bc.log("I", "scam-link-guard", "ready");
})();
