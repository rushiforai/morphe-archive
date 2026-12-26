// @id spoiler-guard
// @name Spoiler Guard
// @version 0.1.0-lab
// @description Auto-wraps configured terms from bc.storage ("spoilerGuard.terms") in Discord spoiler tags.
(function () {
    function escapeRe(s) {
        return String(s).replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
    }

    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            var terms = bc.storage.get("spoilerGuard.terms", null);
            if (!Array.isArray(terms) || terms.length === 0) return text;
            var out = String(text);
            for (var i = 0; i < terms.length; i++) {
                var term = terms[i];
                if (typeof term !== "string" || !term.trim()) continue;
                var safe = escapeRe(term.trim());
                var re = new RegExp("(?<!\\|\\|)\\b(" + safe + ")\\b(?!\\|\\|)", "gi");
                out = out.replace(re, "||$1||");
            }
            return out;
        }
    });
    bc.log("I", "spoiler-guard", "ready");
})();
