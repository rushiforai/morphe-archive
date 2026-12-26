// @id hidden-chars-strip
// @name Hidden Chars Strip
// @version 0.1.0-lab
// @description Strips invisible zero-width Unicode characters from outgoing and rendered messages.
(function () {
    var RE = /[\u200B-\u200F\u202A-\u202E\u2060-\u2064\uFEFF]/g;
    bc.hook("message.send", {
        before: function (text) {
            return text ? String(text).replace(RE, "") : text;
        }
    });
    bc.hook("message.render", {
        before: function (text) {
            return text ? String(text).replace(RE, "") : text;
        }
    });
    bc.log("I", "hidden-chars-strip", "ready");
})();
