"""One module per app, named after its folder in `patches/.../patches/`.

Each has `run(ui)`, which starts on the app's first screen after a cold start. Use `ui.tap` and
`ui.require` to get around and `ui.check` for what a patch changes. Undo any setting you change,
except permissions that the app's own first run asks for. Never sign in or buy anything.

Set `DISABLES_ANALYTICS = True` when the default patches turn Google Analytics off.
"""
