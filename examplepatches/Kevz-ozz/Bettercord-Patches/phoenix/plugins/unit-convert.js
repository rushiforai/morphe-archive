// @id unit-convert
// @name Unit Convert
// @version 0.1.0-lab
// @description Converts common units offline via /convert <value> <unit> (mi/km, lb/kg, f/c, ft/m).
(function () {
    function round2(n) { return Math.round(n * 100) / 100; }
    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            var s = String(text).trim();
            var m = s.match(/^\/convert\s+(-?\d+(?:\.\d+)?)\s*(mi|km|lb|lbs|kg|f|c|ft|m)$/i);
            if (!m) return text;
            var v = parseFloat(m[1]);
            var u = m[2].toLowerCase();
            if (!isFinite(v)) return text;
            if (u === "mi") return v + " mi = " + round2(v * 1.60934) + " km";
            if (u === "km") return v + " km = " + round2(v / 1.60934) + " mi";
            if (u === "lb" || u === "lbs") return v + " lb = " + round2(v * 0.453592) + " kg";
            if (u === "kg") return v + " kg = " + round2(v / 0.453592) + " lb";
            if (u === "f") return v + " °F = " + round2((v - 32) * 5 / 9) + " °C";
            if (u === "c") return v + " °C = " + round2(v * 9 / 5 + 32) + " °F";
            if (u === "ft") return v + " ft = " + round2(v * 0.3048) + " m";
            if (u === "m") return v + " m = " + round2(v / 0.3048) + " ft";
            return text;
        }
    });
    bc.log("I", "unit-convert", "ready");
})();
