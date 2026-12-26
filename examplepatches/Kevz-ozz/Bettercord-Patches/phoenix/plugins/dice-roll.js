// @id dice-roll
// @name Dice & Coin
// @version 0.1.0-lab
// @description Expands /roll [NdM] and /flip offline before sending.
(function () {
    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            var s = String(text).trim();
            if (/^\/flip$/i.test(s)) {
                return "Coin flip: " + (Math.random() < 0.5 ? "Heads" : "Tails");
            }
            var m = s.match(/^\/roll(?:\s+(\d*)d(\d+))?$/i);
            if (!m) return text;
            var count = m[1] ? Math.min(20, Math.max(1, parseInt(m[1], 10))) : 1;
            var sides = m[2] ? Math.min(1000, Math.max(2, parseInt(m[2], 10))) : 6;
            var rolls = [];
            var total = 0;
            for (var i = 0; i < count; i++) {
                var r = Math.floor(Math.random() * sides) + 1;
                rolls.push(r);
                total += r;
            }
            return count === 1
                ? "Rolled d" + sides + ": " + total
                : "Rolled " + count + "d" + sides + ": [" + rolls.join(", ") + "] = " + total;
        }
    });
    bc.log("I", "dice-roll", "ready");
})();
