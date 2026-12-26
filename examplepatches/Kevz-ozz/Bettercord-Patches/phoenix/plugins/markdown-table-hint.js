// @id markdown-table-hint
// @name Quote Formatter
// @version 0.1.0-lab
// @description Formats multi-line text into clean Discord blockquotes via the /quote command.
(function () {
    bc.commands.register("quote", function (args) {
        var text = args && args.text ? String(args.text) : "";
        var author = args && args.author ? String(args.author).trim() : "";
        if (!text.trim()) return "";
        var lines = text.split(/\r?\n/).map(function (ln) { return "> " + ln; });
        if (author) lines.push("> \u2014 *" + author + "*");
        return lines.join("\n");
    });
    bc.log("I", "markdown-table-hint", "ready");
})();
