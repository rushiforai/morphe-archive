# Bettercord Phoenix QuickJS-NG Plugins

Tiny, sandboxed JavaScript plugins executed by `libbcphoenix.so` (QuickJS-NG) inside Discord Phoenix (`MainPhoenix` / `nativeapp`).

## Minimal Plugin Template

```js
// @id my-plugin
// @name My Plugin
// @version 0.1.0
// @description Short description shown inside BC Hub.
(function () {
    bc.hook("message.render", {
        before: function (text) {
            return text;
        }
    });
    bc.commands.register("hello", function (args) {
        return "Hello " + ((args && args.name) || "Phoenix");
    });
    bc.log("I", "my-plugin", "ready");
})();
```

## Available APIs

- `bc.hook(target, { before(text) })` — targets: `"message.send"`, `"message.render"`.
- `bc.commands.register(name, fn)` / `bc.commands.run(name, args)` — register hub commands.
- `bc.storage.get(key, fallback)` / `bc.storage.set(key, value)` — persistent per-device settings.
- `bc.on("phoenix.event", fn)` — observe Phoenix lifecycle events.
- `bc.log(level, tag, message)` — redacted log output shown in **BC Hub → Diagnostics**.

## Testing Locally

```bash
node phoenix/plugins/tests/smoke.cjs
```
