// @id ping-guard
// @name Mass Ping Guard
// @version 0.1.0-lab
// @description Neutralizes accidental @everyone/@here pings when enabled via bc.storage ("pingGuard.enabled").
(function () {
    bc.commands.register("ping-guard", function (args) {
        if (args && typeof args.enabled === "boolean") {
            bc.storage.set("pingGuard.enabled", args.enabled);
        }
        return bc.storage.get("pingGuard.enabled", false) ? "on" : "off";
    });
    bc.hook("message.send", {
        before: function (text) {
            if (!text || !bc.storage.get("pingGuard.enabled", false)) return text;
            return String(text).replace(/@(everyone|here)\b/g, "@\u200b$1");
        }
    });
    bc.log("I", "ping-guard", "ready");
})();
