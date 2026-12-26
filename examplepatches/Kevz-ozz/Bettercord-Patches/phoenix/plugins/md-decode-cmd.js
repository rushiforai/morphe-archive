// @id md-decode-cmd
// @name Text Codec
// @version 0.1.0-lab
// @description Offline /rot13 <text> and /hex <text> helpers before sending.
(function () {
    function rot13(str) {
        return String(str).replace(/[a-zA-Z]/g, function (c) {
            var base = c <= "Z" ? 65 : 97;
            return String.fromCharCode(((c.charCodeAt(0) - base + 13) % 26) + base);
        });
    }
    function toHex(str) {
        var out = [];
        for (var i = 0; i < str.length; i++) {
            var h = str.charCodeAt(i).toString(16);
            out.push(h.length < 2 ? "0" + h : h);
        }
        return out.join(" ");
    }
    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            var s = String(text).trim();
            var m1 = s.match(/^\/rot13\s+(.+)$/i);
            if (m1) return rot13(m1[1]);
            var m2 = s.match(/^\/hex\s+(.+)$/i);
            if (m2) return toHex(m2[1]);
            return text;
        }
    });
    bc.log("I", "md-decode-cmd", "ready");
})();
