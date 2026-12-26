// @id quick-replies
// @name Quick Replies
// @version 0.1.0-lab
// @description Provides /qr command and optional shortcut expansion from bc.storage ("quickReplies.map").
(function () {
    var DEFAULTS = {
        brb: "Be right back!",
        omw: "On my way!",
        ty: "Thank you!",
        gm: "Good morning!"
    };

    function getMap() {
        var custom = bc.storage.get("quickReplies.map", null);
        var out = {};
        var k;
        for (k in DEFAULTS) {
            if (Object.prototype.hasOwnProperty.call(DEFAULTS, k)) out[k] = DEFAULTS[k];
        }
        if (custom && typeof custom === "object") {
            for (k in custom) {
                if (Object.prototype.hasOwnProperty.call(custom, k) && typeof custom[k] === "string") {
                    out[k] = custom[k];
                }
            }
        }
        return out;
    }

    bc.commands.register("qr", function (args) {
        var key = args && args.key ? String(args.key).toLowerCase() : "";
        var map = getMap();
        if (!key) return JSON.stringify(Object.keys(map));
        return Object.prototype.hasOwnProperty.call(map, key) ? map[key] : "";
    });

    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            var s = String(text);
            if (s.indexOf("/qr ") !== 0) return text;
            var key = s.slice(4).trim().toLowerCase();
            var map = getMap();
            return Object.prototype.hasOwnProperty.call(map, key) ? map[key] : text;
        }
    });

    bc.log("I", "quick-replies", "ready");
})();
