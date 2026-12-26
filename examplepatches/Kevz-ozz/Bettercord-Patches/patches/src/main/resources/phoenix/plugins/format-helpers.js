// @id format-helpers
// @name Format Helpers
// @version 0.1.0-lab
// @description Adds /lenny, /tableflip, /unflip, and /code helper commands for quick message formatting.
(function () {
    bc.commands.register("lenny", function () { return "( \u0361\u00b0 \u035c\u0296 \u0361\u00b0)"; });
    bc.commands.register("tableflip", function () { return "(\u256f\u00b0\u25a1\u00b0)\u256f\ufe35 \u253b\u2501\u253b"; });
    bc.commands.register("unflip", function () { return "\u252c\u2500\u252c \u30ce( \u309c-\u309c\u30ce)"; });
    bc.commands.register("code", function (args) {
        var lang = args && args.lang ? String(args.lang).replace(/[^a-zA-Z0-9_+-]/g, "") : "";
        var body = args && args.text != null ? String(args.text) : "";
        return "```" + lang + "\n" + body + "\n```";
    });
    bc.log("I", "format-helpers", "ready");
})();
