// @id text-macros
// @name Quick Text Macros
// @version 0.1.0-lab
// @description Expands built-in and custom shorthand macros before send.
(function () {
    var BUILTINS = {
        ":shrug:": "¯\\_(ツ)_/¯",
        ":lenny:": "( ͡° ͜ʖ ͡°)",
        ":tableflip:": "(╯°□°)╯︵ ┻━┻",
        ":unflip:": "┬─┬ノ( º _ ºノ)"
    };

    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            var out = String(text);
            var custom = bc.storage.get("macros.custom", {});
            var keys = Object.keys(BUILTINS);
            for (var i = 0; i < keys.length; i++) {
                var k = keys[i];
                if (out.indexOf(k) >= 0) out = out.split(k).join(BUILTINS[k]);
            }
            if (custom && typeof custom === "object") {
                var ckeys = Object.keys(custom);
                for (var j = 0; j < ckeys.length; j++) {
                    var ck = ckeys[j];
                    if (ck && out.indexOf(ck) >= 0) out = out.split(ck).join(String(custom[ck]));
                }
            }
            return out;
        }
    });
    bc.log("I", "text-macros", "ready");
})();
