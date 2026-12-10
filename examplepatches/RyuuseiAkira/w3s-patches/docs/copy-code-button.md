# Copy code button

- **Patch name:** `Copy code button`
- **Category:** `Learning`
- **Default:** `true` (enabled)
- **Runtime toggle:** Settings → Akira patches (`copyCodeButton`, enabled by default)
- **Dependencies:** `pairipLicenseBypassPatch`, `jsChunkWorkspacePatch`
- **Source:** [`CopyCodeButtonPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/learning/CopyCodeButtonPatch.kt)

## What It Does

Adds a compact **`COPY` / `COPIED`** pill button to the browser chrome bar of lesson and quiz code blocks (`QuestionCodePanel` and `QuestionCodeBlock`) so multi-line snippets copy cleanly in one tap on mobile.

## How It Works

1. Targets both compiled code-block chunks (`ef7b99031005ad45.js` and `f55716732d5a70b7.js`) via `CODE_PANEL_AND_BLOCK_REGEX`.
2. Passes raw `copyText` from `QuestionCodeBlock` into `QuestionCodePanel` (falling back to `panelRef.current?.querySelector("pre,code")?.innerText` for callers that render `QuestionCodePanel` directly).
3. Uses `navigator.clipboard.writeText(...)` with a hidden `<textarea>` + `document.execCommand("copy")` fallback for Android WebView compatibility, flashing `COPIED` for 1.4 seconds.
4. Checks `AkiraRuntime.enabledExpr("copyCodeButton")` at render time so the button can be shown/hidden from **Settings → Akira patches**.
