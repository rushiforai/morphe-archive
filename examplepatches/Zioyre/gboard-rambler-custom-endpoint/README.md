# Gboard Rambler Custom Endpoint

A [Morphe](https://github.com/MorpheApp) patch pack for Gboard that adds a switch to **Rambler** voice typing:

- **Google Rambler** (default): nothing changes. Stock Gboard, GboardWu and Rambler Enhancements behave exactly as before.
- **Custom Self-Hosted Endpoint**: the Rambler mic key and Rambler Enhancements' Spacebar long-press stream 16 kHz PCM to *your* gateway over [Protocol v1](PROTOCOL.md) (`GET /v1/rambler/health` + `WS /v1/rambler/stream`). Google's Rambler stack never runs, so no audio or editor context is sent to Google.

Both gateway pipelines (`stt_llm` streaming STT + LLM cleanup, or `voxtral`) are served behind the same endpoint, so the keyboard side never changes when you switch backends.

| | |
|---|---|
| Package | `com.google.android.inputmethod.latin` |
| Verified target | `18.8.3.1022711984-release-arm64-v8a` (same target as Gboard Patches v5.0.0 and Rambler Enhancements v2.0.0) |
| Previous target | `18.5.4.993608717-release-arm64-v8a` (GboardWu v4.5.0 + Rambler Enhancements v1.3.8) |
| Experimental target | `18.8.0.1022711984-beta-arm64-v8a` (dynamic fingerprints only, not patched or run on a device) |
| Patch | **Rambler Custom Endpoint** (default on; the feature itself is off until you choose the custom endpoint) |

## Install

1. Build the bundle (see below) or download `patches-<version>.mpp` from Releases.
2. In Morphe Manager / Morphe Desktop, add this `.mpp` **next to** Gboard Patches v5.0.0 and Rambler Enhancements v2.0.0 (optional) and patch Gboard 18.8.3.
3. In Gboard settings, open **Voice typing → Rambler**. Under **Custom endpoint**, tap **Rambler Custom Endpoint**, pick **Custom Self-Hosted Endpoint**, enter your gateway URL, and tap **Test Connection**.

## Settings

All settings are stored in a private `SharedPreferences` file (`rambler_custom_endpoint`). Every key uses the `pref_rce_` prefix.

| Setting | Default | Notes |
|---|---|---|
| Voice typing backend | Google Rambler | `pref_rce_enabled` |
| Gateway WebSocket URL | — | `ws://host:port` or `wss://host/v1/rambler/stream`. A bare host gets `/v1/rambler/stream`; any path prefix (e.g. a reverse proxy at `/gw`) is kept. |
| Auth Bearer Token | — | Masked. Sent as `Authorization: Bearer …` on the upgrade request and the health check. |
| Pipeline mode | Auto (Server Default) | `auto` / `stt_llm` / `voxtral` |
| Language hint | `auto` | BCP-47 tag such as `en` or `zh-TW`. Anything else falls back to `auto`. |
| Streaming partials | on | Shows `partial` frames as composing (underlined) text. The final text replaces it in one step. |
| LLM cleanup | on | `options.cleanup` |
| Cleanup prompt | built-in default | `pref_rce_system_prompt`. Multi-line system prompt for the LLM cleanup step, sent on every dictation as `context.system_prompt`. **Reset to default** restores the built-in prompt; an empty prompt also means the default. |
| Silence auto-stop | 3 s | Off / 2 / 3 / 5 / 10 s after the last speech. If no speech is detected at all, it stops after 8 s (or 2× the timeout). Purely client-side: the keyboard sends `stop` and waits for the final. The speech threshold adapts to the room (12 s noise-floor window, DC-removed level). |
| Custom instruction | — | Sent as `context.custom_instruction` (style preferences, added to the cleanup prompt) |
| Reuse Rambler Enhancements rules | on | Appends RE's effective default/per-app instruction when RE is installed |
| Forward app context | **off** | Package, app label, input type, hint |
| Append-only | **on** | `before_cursor` and `after_cursor` are always empty strings |
| Edit selected text by voice | on | `pref_rce_edit_selection`. With a non-empty selection, the selection (and only the selection) is sent as `context.surrounding_text.selected_text` and the result replaces it. See *Editing selected text by voice*. |
| Forward personal dictionary | **off** | RE voice dictionary (if installed) plus the Android user dictionary, at most 500 words |
| Apply RE text pipeline | on | Runs RE's `processCommitText` (snippets, find & replace, trailing-period strip, voice send/search, stats & history) |
| Fall back to Google Rambler | **off** | `pref_rce_fallback_to_google`. Only when the gateway fails **before** the dictation really started (connect / handshake / auth / `ready` timeout, before you stopped). Never after you already dictated: those failures are retried instead. Sends audio to Google. |
| Fallback status pill | on | Only used when Gboard's native Rambler header cannot be driven on this build (see *Native Rambler UI*). Listening / Processing overlay with an RMS level meter; hosts RE's Hex waveform when RE is installed. |
| **Test Connection** | | `GET /v1/rambler/health`. Shows status, protocol version, active and available modes, backends and latency. |

Password fields and fields flagged `IME_FLAG_NO_PERSONALIZED_LEARNING` never forward surrounding text, selected text or hints, whatever these settings say.

**Taps while the custom endpoint is on:** tap 1 starts listening, tap 2 stops and waits for the final text, and a tap while it is processing does nothing (the dictation is already finishing, for example right after silence auto-stop). The native Rambler header's **Stop** button stops, its **Close (✕)** button cancels. The screen is kept on while a dictation is listening or processing.

**Closing the keyboard or switching fields** no longer throws a dictation away: while listening it stops and the audio is transcribed; while processing it is left to finish. If the original field is gone when the final text arrives (or no editor is reachable, or the commit fails), the text is copied to the clipboard and the keyboard shows *"Dictation copied to clipboard"*.

**Reliability.** The final text is committed once, through an editor re-acquired at that moment (Gboard's wrapper, falling back to the standard `InputConnection` if the wrapper reports failure), after finishing any underlined composing word. All captured audio is kept in memory for the dictation (up to the 5-minute session limit). If the gateway connection drops, times out (`final` timeout = 30 s + ½ × audio length, max 180 s, extended by every `partial`/`processing` frame) or a retryable fatal server error arrives, the keyboard retries up to 3 times (after 1 s, 2 s, 4 s) with a new `session_id`, replays the buffered audio and asks for the final again, while the Rambler header stays in its current state. If every retry fails, the best partial text (LLM over STT) is copied to the clipboard and the error is shown. Non-fatal gateway `error` frames are logged and ignored. A 0-byte microphone read (Bluetooth / route change) no longer ends a dictation; only about 2 s of silence from the audio HAL does, and a dead `AudioRecord` is reopened once.

### Editing selected text by voice

1. Select text in any field (not a password field).
2. Tap the Rambler mic key.
3. Say an instruction such as *"make this more formal"*, *"fix the grammar"* or *"translate to Spanish"*, then tap stop (or wait for silence auto-stop).

Only the selection is sent (as `selected_text`; `before_cursor` / `after_cursor` stay empty while Append-only is on). The gateway's result replaces the selection. If you changed the selection while it was processing, nothing is overwritten and the result is copied to the clipboard instead. If the gateway reports `edit_failed`, the selection is left untouched and the error is shown. Turn **Edit selected text by voice** off to dictate over a selection normally.

### Native Rambler UI (v1.0.3)

Custom-endpoint dictations drive **Gboard's own Rambler UI controller** (`AgenticDictationUiManager`, `fkj` in 18.5.4, reached through `AgenticDictationExtension.c`) instead of drawing a floating pill. You get the stock Rambler header, light bar, animations and Stop / Close buttons, plus Rambler Enhancements' Hex waveforms and Spacebar hold-to-talk.

| Session | Native call | What happens |
|---|---|---|
| connecting (synchronously, inside the tap) | `fkj.x(WAITING)` | header appears |
| listening | `fkj.x(LISTENING)` | listening light bar (RE: Dot Scope / Android Wave) |
| mic level 0–100 | `fkj.w(level)` | light-bar level → `fkt.f(I, fkl, View)`, RE's waveform hook |
| processing (gateway / LLM cleanup) | `fkj.x(PROCESSING)` | processing animation (RE: Flow / Pulse / Sweep) |
| final / cancelled / error | `fkj.x(IDLING)` | header hidden; errors and "No speech detected" are Toasts (the native ERROR state would offer Google's *Retry*) |

- `fkj.x(fkw)` is `RamblerUiManager.updateUiState(state, null)` (posted to Gboard's main executor) plus the `AtomicReference` that `fkj.h()` returns, so RE's `RamblerSpacebarTrigger` sees `LISTENING`/`WAITING` and its release-to-stop calls `fhv.C()`, which our trigger hook turns into `stop()`.
- **Stop** (`push_to_ramble`) is a key event → `fhr(…, 0).run()` → `fhv.C()` → our trigger hook → `session.stop()`.
- **Close** (`ramble_close`) runs `fhr(…, 2)` → `fhv.x()` = `abortVoiceSession`. A new index-0 guard cancels our session and returns early, so Google's abort path never runs for custom sessions; with no custom session it falls through to stock.
- `stop()` / `cancel()` only flip state on the calling (main) thread; every socket write runs on the session thread.
- If the bindings are missing or a native call throws, the session switches to the status pill after setting the header back to `IDLING`. The two are never shown together. If we left the header non-idle (for example after a crash) the next tap resets it instead of handing it to Google.

## Architecture

```
extensions/extension/   zero-dependency Android extension (.rve, ~100 KB, pure Android SDK + java.*)
  CustomEndpointRuntime        static entry points called from the smali hooks
  CustomEndpointConfig         obfuscated bindings (clinit rewritten at patch time)
  CustomEndpointSettings(+Activity)  pref_rce_* settings + code-built settings screen
  CustomEndpointPreferenceLauncher   explicit-intent launcher for our OPEN_SETTINGS rows only
  ws/WebSocketClient           RFC 6455 over Socket/SSLSocket (masking, fragments, ping/pong, close, timeouts)
  net/HttpGet, HealthChecker   raw-socket HTTP/1.1 GET (works with cleartext LAN gateways), TLS hostname checks
  audio/AudioRecordSource      AudioRecord 16 kHz mono PCM16, 80 ms = 2560-byte frames
  audio/LevelMeter, SilenceDetector  RMS → 0–100 level, silence auto-stop
  session/DictationSession     Protocol v1 state machine (keeps the dictation's audio for replay; retries)
  session/SessionController    single atomic final commit (editor re-acquired, clipboard fallback) + feedback
  ui/NativeRamblerUi           reflection-only driver for fkj.x(fkw) / fkj.w(I) / fkj.h()
  ui/NativeFeedback            native Rambler UI with automatic pill fallback (never both)
  ui/StatusOverlay             fallback pill
  text/EditorBridge            Gboard's InputConnection wrapper via reflection, standard IC fallback
  bridge/RamblerEnhancementsBridge  optional reflection-only interop with RE
patches/                Morphe patches (Kotlin)
  DynamicResolver              resolves every target from stable anchors (no hard-coded obfuscated names)
  Hooks                        index-0 prepends + config clinit rewrite
  ResourceInjection            manifest Activity, strings, settings rows
```

### Hooks (resolved names in 18.5.4; 18.8.3 equivalents in `RealApkVerificationTest`)

| Target | How it is found | Hook |
|---|---|---|
| `AgenticDictationExtension` (`fhv`) | class with the `…/agenticdictation/extension/AgenticDictationExtension` log tag and an `<init>(Context, …)` | — |
| Rambler trigger `fhv.C()Z` | the only `()Z` method containing `"maybeShowOnboardingOrEduAndProceed"` | index 0: `if (interceptTrigger(this)) return true;`, otherwise falls through to stock |
| `onActivateInternal` `fhv.I(EditorInfo)V` | `(EditorInfo)V` method containing `"onActivateInternal"` | index 0: `invoke-static/range {p0 .. p1} onActivate` (observe only; the method has 26 registers) |
| `onDeactivate` `fhv.hj()V` | `()V` method containing `"onDeactivate"` | index 0: `onDeactivate(this)` (observe only; stops an open mic, the dictation is still transcribed) |
| `abortVoiceSession` `fhv.x()V` (native header Close) | `()V` method containing `"abortVoiceSession"`; only when the native UI resolves | index 0: `if (onAbortVoiceSession(this)) return;` (true only while a custom session is active) |
| Native UI `fkj.x(fkw)` / `fkj.w(I)` | declared type of the trigger's `c.h()` field; class must carry the `…/agenticdictation/ui/AgenticDictationUiManager` log tag, the getter's enum must define IDLING/WAITING/LISTENING/PROCESSING; setter = the `(enum)V` that delegates `(enum, …)` to another class and stores via its own `(enum)V`; level = the only `(I)V` that reads an enum constant | none. Called by reflection; names written into `CustomEndpointConfig` (empty → pill fallback) |
| `androidx.preference.Preference.I()V` (performClick) | the only `()V` method calling `Context.startActivity(Intent)` | index 0: `if (maybeLaunch(this)) return;`, true **only** for `dev.zioyre.ramblercustomendpoint.OPEN_SETTINGS` |
| InputConnection wrapper `pcn` / `pcg` | the class with `InputConnectionWrapper.commitText` traces that implements an interface returned by a no-arg method on the extension (`fhv.u()Lpcn;`) | none. Method names (`q`/`E`/`u`/`L`/`K`/`J`/`k`) are written into `CustomEndpointConfig` |

All four Gboard call sites of `C()` (mic key `D(fkh)`, `m(ohe)`, `fhr.run()`, `fli.d()`) and Rambler Enhancements' Spacebar long-press reach the same guard.

### Coexistence guarantees

- **No method is renamed, wrapped or added on any Gboard class.** Hooks are pure index-0 prepends, so other packs' fingerprints keep matching and their own index-0 hooks stack in either patch order. Both orders are covered by unit tests.
- **GboardWu v4.5.0:** `oki.g()`, `fhv.hU()`, `krm.g()`, `krm.e()`, `ktd.d()` and the `VoiceSettingsFragment` wrappers are never touched. `RealApkVerificationTest` asserts that, on the real APK, the only methods that change are `fhv.C`, `fhv.I`, `fhv.hj`, `fhv.x` and `Preference.I`, and that the native UI classes (`fkj`, `flj`, `fku`, `fln`, `flb`, `fkw`) are byte-identical. Neither GboardWu nor RE modifies `fhv.x`.
- **Rambler Enhancements v1.3.8:** RE's resolvers still find exactly one `(IILjava/lang/CharSequence;)Z` commit call, one trigger method, one `onActivateInternal` and one `onDeactivate`. In the patched APK, RE's hooks and ours sit next to each other in `fhv.I`, `fhv.hj` and `Preference.I`. RE's launcher handles only its own action and ours handles only ours.
- **Unique identifiers:** the `dev.zioyre.ramblercustomendpoint` namespace, the `…OPEN_SETTINGS` action, a non-exported `CustomEndpointSettingsActivity` (made explicit with `context.getPackageName()` at click time, so it survives GboardWu's *Package Rename*), the `pref_rce_*` keys and `rce_*` strings.
- **Off means off:** with the Google Rambler backend selected, `interceptTrigger` reads one boolean and returns `false`. If the custom endpoint is selected but unusable (bad URL, no mic permission, internal error), the tap is consumed and an error is shown. It never falls back to Google silently.
- If a stock Google Rambler session is already running (for example, you switched the setting mid-session), the tap goes to stock so it can stop its own session.

## Build

```bash
export JAVA_HOME=/path/to/jdk-21 ANDROID_HOME=/path/to/Android/Sdk
./gradlew :extensions:extension:testDebugUnitTest :extensions:extension:lintDebug \
  :extensions:extension:syncExtension :patches:test :patches:buildAndroid \
  :patches:generatePatchesList --no-daemon
# → patches/build/libs/patches-<version>.mpp, patches-list.json
```

`settings.gradle.kts` lists `mavenLocal()` first, so a machine with `app.morphe:morphe-patcher:2.1.0` and the `app.morphe.patches` plugin in `~/.m2` builds offline. The Morphe settings plugin always registers the MorpheApp GitHub Packages repository and needs `gpr.user` / `gpr.key` to have *some* value, so `gradle.properties` holds inert placeholders. CI overrides them with `-Pgpr.user=… -Pgpr.key=…`.

## Tests

- **Extension (JUnit + Robolectric, SDK 36):** a real loopback TCP RFC 6455 server speaking Protocol v1 drives `start → ready → binary PCM → partial → stop → processing → final`. Other cases cover pre-ready buffering, silence auto-stop, `cancel`, server `error` (fatal vs non-fatal), 401, unreachable host, ping/pong and close, retries with full audio replay (dropped connection, final timeout, retryable server errors), the length-scaled final timeout, selected-text voice editing, the clipboard fallback, keyboard deactivation / field changes, keep-screen-on and `AudioRecordSource` glitch handling against a scripted recorder. Further tests cover the health check (including a chunked body), the settings defaults and privacy filters, the RMS meter, the silence detector, append spacing, all hook entry points against fake Gboard objects that use the real 18.5.4 member names, the RE text-pipeline interop and the launcher. `NativeRamblerUiTest` drives a fake `fhv`/`flj extends fkj`/`fkw` with the real 18.5.4 member names through a full session (WAITING → LISTENING → levels → PROCESSING → IDLING), header Stop and Close, RE's Spacebar hold/release state reads, the pill fallback (at start and mid-session), errors, and checks that no socket write ever runs on the main thread.
- **Patches (JUnit):** the catalog and compatibility, resolver and hooks on a synthetic DEX assembled from smali, and branch and DexPool round-trip validation. Coexistence is tested with RE-style hooks and GboardWu's `hU()` wrapper in both orders. A further test checks the extension ABI against the built `.rve`.
- **Real APK (optional):** `RealApkVerificationTest` runs the production resolver and hooks on `.test-assets/xapk-extracted/com.google.android.inputmethod.latin.apk` (or `$RCE_GBOARD_APK`). It is skipped when the APK is absent, as in CI.

### End-to-end Morphe CLI check

```bash
scripts/test-patch-apk.sh /path/to/gboard-18.8.3.1022711984-release-arm64-v8a.xapk
ONLY_OURS=1 VERIFY=1 scripts/test-patch-apk.sh /path/to/gboard.xapk   # standalone + SDK DEX verification
```

The script applies `gboard-patches-5.0.0.mpp`, `rambler-enhancements-2.0.0.mpp` and this `.mpp` with `morphe-desktop-2.4.0-all.jar` (all from `.test-assets/` by default). It checks the result JSON (success, zero failed patches) and then inspects the patched manifest, the three voice settings XMLs and the DEX.

> `VERIFY=1` together with GboardWu 4.5.0 reports 199 cross-DEX issues. Every one of them is in GboardWu's bundled Apache FtpServer/MINA/SLF4J optional Spring bindings, and the same 199 appear for GboardWu + RE **without** this pack. This pack alone, and RE + this pack, pass verification cleanly.

## Known limitations

- Rambler Enhancements' *Hold-to-Talk* release logic watches Gboard's own Rambler UI state. Custom sessions leave that state idle, so releasing the spacebar does not stop a custom session. Use tap-to-toggle, a second long-press, or silence auto-stop instead.
- `18.8.0` is resolved dynamically only and has not been patched or run on a device.
- The `POST /v1/rambler/transcribe` fallback (Protocol section 3) is not used. The client streams over the WebSocket only.
- The bearer token is stored in Gboard's app-private storage. Use `wss://` outside trusted networks.

## License

GPLv3. See [LICENSE](LICENSE).
