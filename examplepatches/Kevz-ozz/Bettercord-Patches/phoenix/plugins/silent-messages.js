// @id silent-messages
// @name Send Silent Messages
// @version 0.1.0-lab
// @description Prefixes outgoing messages with @silent when enabled in storage.
(function () {
    bc.hook("message.send", {
        before: function (text) {
            if (!text) return text;
            if (!bc.storage.get("silentMessages.enabled", false)) return text;
            var s = String(text);
            if (/^\s*@silent\b/i.test(s)) return s;
            return "@silent " + s;
        }
    });
    bc.log("I", "silent-messages", "ready");
})();
