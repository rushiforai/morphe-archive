// @id calc-cmd
// @name Calc Command
// @version 0.1.0-lab
// @description Evaluates simple arithmetic expressions locally via /calc <expr> without eval().
(function () {
    function safeCalc(expr) {
        var clean = String(expr || "").replace(/\s+/g, "");
        if (!clean || !/^[0-9+\-*/().]+$/.test(clean) || clean.length > 80) return null;
        var pos = 0;
        function peek() { return clean.charAt(pos); }
        function parseNum() {
            var start = pos;
            if (peek() === "-") pos++;
            while (/[0-9.]/.test(peek())) pos++;
            if (pos === start) return NaN;
            return parseFloat(clean.slice(start, pos));
        }
        function parseFactor() {
            if (peek() === "(") {
                pos++;
                var v = parseExpr();
                if (peek() === ")") pos++;
                return v;
            }
            return parseNum();
        }
        function parseTerm() {
            var v = parseFactor();
            while (peek() === "*" || peek() === "/") {
                var op = clean.charAt(pos++);
                var r = parseFactor();
                v = op === "*" ? v * r : (r === 0 ? NaN : v / r);
            }
            return v;
        }
        function parseExpr() {
            var v = parseTerm();
            while (peek() === "+" || peek() === "-") {
                var op = clean.charAt(pos++);
                var r = parseTerm();
                v = op === "+" ? v + r : v - r;
            }
            return v;
        }
        var out = parseExpr();
        if (pos !== clean.length || !isFinite(out)) return null;
        return Math.round(out * 1e6) / 1e6;
    }
    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            var s = String(text).trim();
            var m = s.match(/^\/calc\s+(.+)$/i);
            if (!m) return text;
            var res = safeCalc(m[1]);
            return res === null ? text : m[1].trim() + " = " + res;
        }
    });
    bc.log("I", "calc-cmd", "ready");
})();
