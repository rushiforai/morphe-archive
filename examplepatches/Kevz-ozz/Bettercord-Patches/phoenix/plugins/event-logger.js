// @id event-logger
// @name Phoenix Event Logger
// @version 0.1.0-lab
// @description Logs Phoenix launch, crash-takeover, push, and lifecycle events into the redacted QuickJS-NG ring buffer.
(function () {
    bc.on("phoenix.event", function (ev) {
        var tag = (ev && ev.kind) ? String(ev.kind) : "event";
        var detail = (ev && ev.detail) ? String(ev.detail) : "";
        bc.log("I", "ph:" + tag, detail);
    });
    bc.log("I", "event-logger", "ready");
})();
