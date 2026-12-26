// @id color-hex-preview
// @name Color Hex Preview
// @version 0.1.0-lab
// @description Appends compact RGB values next to standalone #RRGGBB color codes in rendered messages.
(function () {
    bc.hook("message.render", {
        before: function (text) {
            if (!text) return text;
            var s = String(text);
            if (s.indexOf("#") === -1) return s;
            return s.replace(/(^|\s)(#([0-9a-fA-F]{6}))(?=\s|$|[.,!?])/g, function (_, pre, full, hex) {
                var r = parseInt(hex.slice(0, 2), 16);
                var g = parseInt(hex.slice(2, 4), 16);
                var b = parseInt(hex.slice(4, 6), 16);
                return pre + full + " [rgb(" + r + "," + g + "," + b + ")]";
            });
        }
    });
    bc.log("I", "color-hex-preview", "ready");
})();
