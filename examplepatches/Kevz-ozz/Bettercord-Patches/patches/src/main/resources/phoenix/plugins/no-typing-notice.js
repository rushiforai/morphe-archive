// @id no-typing-notice
// @name Quiet Typing (Phase 5 Ready)
// @version 0.1.0-lab
// @description Tracks typing-suppression preference via bc.storage for Phase 5 native TYPING_START gating.
(function () {
    bc.commands.register("typing-guard", function (args) {
        if (args && typeof args.enabled === "boolean") {
            bc.storage.set("noTyping.enabled", args.enabled);
        }
        return bc.storage.get("noTyping.enabled", false) ? "on" : "off";
    });

    bc.on("phoenix.typing", function () {
        if (bc.storage.get("noTyping.enabled", false)) {
            bc.log("D", "no-typing-notice", "suppressed (gate active)");
        }
    });

    bc.log("I", "no-typing-notice", "ready");
})();
