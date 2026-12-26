// @id tone-indicators
// @name Tone Indicators
// @version 0.1.0-lab
// @description Adds a compact meaning hint next to common tone indicators (/s, /j, /hj, /srs, /gen, etc.).
(function () {
    var MAP = {
        s: "sarcastic",
        j: "joking",
        hj: "half-joking",
        srs: "serious",
        gen: "genuine",
        lh: "lighthearted",
        nm: "not mad",
        pos: "positive",
        neg: "negative",
        p: "platonic",
        r: "romantic",
        c: "copypasta"
    };
    bc.hook("message.render", {
        before: function (text) {
            if (!text) return text;
            var s = String(text);
            var m = s.match(/(?:^|\s)\/(s|j|hj|srs|gen|lh|nm|pos|neg|p|r|c)\s*$/i);
            if (!m) return s;
            var meaning = MAP[m[1].toLowerCase()];
            return meaning ? s + " (" + meaning + ")" : s;
        }
    });
    bc.log("I", "tone-indicators", "ready");
})();
