// @id word-filter
// @name Spoiler & Spam Word Filter
// @version 0.1.0-lab
// @description Wraps configured words in Discord spoilers locally.
(function () {
    bc.hook("message.render", {
        before: function (text) {
            if (!text) return text;
            var words = bc.storage.get("wordFilter.words", []);
            if (!Array.isArray(words) || !words.length) return text;
            var out = String(text);
            for (var i = 0; i < words.length && i < 64; i++) {
                var w = String(words[i] || "").trim();
                if (!w || w.length > 64) continue;
                var escaped = w.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
                out = out.replace(new RegExp("\\b" + escaped + "\\b", "gi"), "||$&||");
            }
            return out;
        }
    });
    bc.log("I", "word-filter", "ready");
})();
