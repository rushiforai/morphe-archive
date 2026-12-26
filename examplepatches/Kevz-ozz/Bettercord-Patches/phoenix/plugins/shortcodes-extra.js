// @id shortcodes-extra
// @name Extra Emoticon Commands
// @version 0.1.0-lab
// @description Adds /tableflip, /unflip, and /disapprove text commands to the Phoenix Hub.
(function () {
    bc.commands.register("tableflip", function () { return "(\u256f\u00b0\u25a1\u00b0)\u256f\ufe35 \u253b\u2501\u253b"; });
    bc.commands.register("unflip", function () { return "\u252c\u2500\u252c\u30ce( \u00ba _ \u00ba\u30ce)"; });
    bc.commands.register("disapprove", function () { return "\u0ca0_\u0ca0"; });
    bc.log("I", "shortcodes-extra", "ready");
})();
