// @id split-messages
// @name Split Long Messages
// @version 0.1.0-lab
// @description Provides a /split command to break text >2000 chars cleanly on spaces.
(function () {
    bc.commands.register("split", function (args) {
        var text = String((args && args.text) || "");
        var limit = Math.max(200, Math.min(2000, Number(args && args.limit) || 1900));
        if (text.length <= limit) return JSON.stringify([text]);
        var chunks = [];
        var rest = text;
        while (rest.length > limit) {
            var cut = rest.lastIndexOf(" ", limit);
            if (cut < Math.floor(limit / 2)) cut = limit;
            chunks.push(rest.slice(0, cut).trim());
            rest = rest.slice(cut).trim();
        }
        if (rest) chunks.push(rest);
        return JSON.stringify(chunks);
    });
    bc.log("I", "split-messages", "ready");
})();
