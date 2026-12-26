// @id zalgo-cleaner
// @name Zalgo Cleaner
// @version 0.1.0-lab
// @description Trims excessive combining diacritic spam in rendered messages so chat stays readable.
(function () {
    bc.hook("message.render", {
        before: function (text) {
            if (!text) return text;
            var s = String(text);
            // Collapse runs of 3+ combining marks down to 2 (preserves legitimate accented characters).
            return s.replace(/([\u0300-\u036f\u0483-\u0489\u1ab0-\u1aff\u1dc0-\u1dff\u20d0-\u20ff\ufe20-\ufe2f]{2})[\u0300-\u036f\u0483-\u0489\u1ab0-\u1aff\u1dc0-\u1dff\u20d0-\u20ff\ufe20-\ufe2f]+/g, "$1");
        }
    });
    bc.log("I", "zalgo-cleaner", "ready");
})();
