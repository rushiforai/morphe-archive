// @id timestamp-builder
// @name Discord Timestamp Builder
// @version 0.1.0-lab
// @description Registers a /ts command to build <t:unix:style> timestamps.
(function () {
    var STYLES = { R: 1, t: 1, T: 1, d: 1, D: 1, f: 1, F: 1 };
    bc.commands.register("ts", function (args) {
        var offsetSec = Number(args && args.offsetSec) || 0;
        var style = args && STYLES[args.style] ? args.style : "R";
        var unix = Math.floor(Date.now() / 1000) + offsetSec;
        return "<t:" + unix + ":" + style + ">";
    });
    bc.log("I", "timestamp-builder", "ready");
})();
