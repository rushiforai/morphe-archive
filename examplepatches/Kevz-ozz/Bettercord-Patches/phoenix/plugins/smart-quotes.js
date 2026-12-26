// @id smart-quotes
// @name Smart Typography
// @version 0.1.0-lab
// @description Optionally converts -- to em dash and ... to ellipsis on send (off by default via bc.storage).
(function () {
    bc.commands.register("smart-quotes", function (args) {
        if (args && typeof args.enabled === "boolean") {
            bc.storage.set("smartQuotes.enabled", args.enabled);
        }
        return bc.storage.get("smartQuotes.enabled", false) ? "on" : "off";
    });

    bc.hook("message.send", {
        before: function (text) {
            if (!text || !bc.storage.get("smartQuotes.enabled", false)) return text;
            return String(text).replace(/--/g, "\u2014").replace(/\.\.\./g, "\u2026");
        }
    });
    bc.log("I", "smart-quotes", "ready");
})();
