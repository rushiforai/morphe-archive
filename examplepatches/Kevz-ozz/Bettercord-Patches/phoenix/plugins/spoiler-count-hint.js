// @id spoiler-count-hint
// @name Spoiler Count Hint
// @version 0.1.0-lab
// @description Appends a compact count hint when a message contains 2 or more ||spoiler|| blocks.
(function () {
    bc.hook("message.render", {
        before: function (text) {
            if (!text) return text;
            var s = String(text);
            if (s.indexOf("||") === -1) return s;
            var matches = s.match(/\|\|[^|]+\|\|/g);
            if (!matches || matches.length < 2) return s;
            return s + " [" + matches.length + " spoilers]";
        }
    });
    bc.log("I", "spoiler-count-hint", "ready");
})();
