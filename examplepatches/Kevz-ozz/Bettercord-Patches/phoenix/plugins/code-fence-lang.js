// @id code-fence-lang
// @name JSON & Code Fence Helper
// @version 0.1.0-lab
// @description Adds /json command to pretty-print JSON snippets inside fenced Discord code blocks.
(function () {
    bc.commands.register("json", function (args) {
        var raw = args && args.text != null ? String(args.text) : "";
        var out = raw;
        try { out = JSON.stringify(JSON.parse(raw), null, 2); } catch (_) {}
        return "```json\n" + out + "\n```";
    });
    bc.log("I", "code-fence-lang", "ready");
})();
