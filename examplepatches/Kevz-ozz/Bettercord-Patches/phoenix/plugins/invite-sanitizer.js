// @id invite-sanitizer
// @name Invite Sanitizer
// @version 0.1.0-lab
// @description Extracts clean Discord invite codes via /invite command without sending any request.
(function () {
    bc.commands.register("invite", function (args) {
        var raw = args && args.url ? String(args.url).trim() : "";
        var m = raw.match(/(?:https?:\/\/)?(?:www\.)?(?:discord\.gg|discord(?:app)?\.com\/invite)\/([A-Za-z0-9-]{2,32})/i);
        if (!m) return "";
        return "https://discord.gg/" + m[1];
    });
    bc.log("I", "invite-sanitizer", "ready");
})();
