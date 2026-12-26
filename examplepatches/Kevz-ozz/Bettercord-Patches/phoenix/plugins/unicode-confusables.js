// @id unicode-confusables
// @name Phishing Link Guard
// @version 0.1.0-lab
// @description Flags punycode (xn--) URLs inside rendered messages to reduce look-alike phishing risk.
(function () {
    bc.hook("message.render", {
        before: function (text) {
            if (!text) return text;
            var s = String(text);
            if (s.indexOf("xn--") < 0) return s;
            return s.replace(/https?:\/\/[a-z0-9.-]*xn--[a-z0-9.-]+(?:\/[^\s<>()]*)?/gi, function (match) {
                return match + " (\u26a0 punycode)";
            });
        }
    });
    bc.log("I", "unicode-confusables", "ready");
})();
