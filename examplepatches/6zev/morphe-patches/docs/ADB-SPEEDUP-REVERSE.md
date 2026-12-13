# tvQuickActions Pro 3.9.0 — ADB speed-up: reverse engineering

Everything below was extracted from `work/v390/x/classes.dex` (jadx 1.5.1) and the smali tree.
No native code is required to understand or reproduce the feature: **the whole command path is Java**.

## 1. Why "speed-up" exists

Normal input injection spawns `/system/bin/input` for every event (`adb shell input keyevent …`):
~80–150 ms per event. The speed-up replaces it with a **resident process** that injects events
directly through the hidden `InputManager.injectInputEvent` API — no fork/exec per event.

That resident process must run with **uid 2000 (shell)** or **uid 0**, hence the server's own guard:

```
Server.main: Process.myUid() != 2000 && != 0
  -> "Insufficient permission! Need to be launched by adb (uid 2000) or root (uid 0)" + System.exit(0xff)
```

## 2. Process and class map

```
adb shell app_process … dev.vodik7.tvquickactions.server.Server   (uid 2000, process name "…:i")
└── Server.main
    ├── ServerSocket(15000)  — listens/answers "is it up?" then closes
    ├── Looper.prepare() / Looper.loop()
    └── engine coroutine            Q3/h2.o(...)
        ├── System.load(<lib/arm/liba.so>)      ← native VM (signature-checked)
        ├── setArgV0 reflection → process name  "dev.vodik7.tvquickactions:i"
        └── K1/o.t(Integer port) → new U3.d(port)
                                   U3.d.c() → acceptor thread
```

`U3.d` is the command server; it is the *only* place a `ServerSocket` is created.

## 3. Wire protocol (TCP 15000, plain text, not HTTP)

`U3.d.b(String command)` — first character selects the handler, the rest is a `k=v&k=v` list:

| prefix | payload | handler | meaning |
|---|---|---|---|
| `0` | `keycode=…&action=…&meta=…&device=…&repeat=…&delay=…&long=…&flag=…&scancode=…&source=…` | `U3.b` → `K1.o.k(P3.c)` | key event |
| `1` | `x=…&y=…&x2=…&y2=…&ax=…&ay=…&dur=…&type=…&exp=…&cam=…&id=…&meta=…&button=…&source=…&device=…&scroll=…&action=…` | `U3.c(z=true)` → `K1.o.c0(P3.e, true)` | pointer (down/up/move) |
| `2` | same as `1` | `U3.c(z=false)` → `K1.o.c0(P3.e, false)` | pointer (cancel/second path) |

Anything else → `V3/c.c("Unknown command: …")`.

`/task?tcpClientOff=…` is sent when the server shuts down, to make clients drop their socket.

## 4. Injection path — pure Java, no native

```
K1.o.k(P3.c)        builds android.view.KeyEvent and calls G(event, 0)
K1.o.c0(P3.e, bool) builds android.view.MotionEvent and calls G(event, 0)
G(InputEvent, int)
└── dev.vodik7.tvquickactions.server.wrappers.f.c()  →  r1.l
    └── r1.l.e(event, mode):
        Method m = ServiceManager.getService("input").getClass()
                        .getMethod("injectInputEvent", InputEvent.class, int.class);
        m.invoke(<input service>, event, mode);
```

Both `KeyEvent` and `MotionEvent` are constructed by hand (with `source`, `deviceId`, `metaState`,
`actionButton`, …), so **no `input` binary and no libc call are involved**.

`liba.so` (the native VM) is used for the app's *own* dispatcher (`nativeDispatch`), not for this
command server. Therefore the signature-protected library is **not required** for ADB speed-up to
work — it only has to stop killing the process at load time.

## 5. Consequence for the patch

Patch `Q3/h2` so the coroutine does not call `System.load("liba.so")`:

```
- invoke-static {p1}, Ldev/vodik7/tvquickactions/server/Server;->tvqa390SafeLoad(Ljava/lang/String;)V
+ nop  # tvqa_skip_native_load
```

With the load skipped the coroutine continues to `setArgV0` and then to `K1/o.t(port)`, which opens
the real command socket — the part the speed-up actually needs. This is implemented as
`patch_smali.py::skip_native_load_390` (env `SKIP_NATIVE_LOAD=1`) and built as **390-68 no-native**.

## 6. Residual risk

`nativeDispatch` is called from the app-side wrappers too. If the shell process reaches one of those
calls without the library it throws `UnsatisfiedLinkError` and the coroutine dies (observed in
390-64 when `dlopen` refused the file). If 390-68 still restarts, the next step is to stub the
`p0/e` wrappers **only inside the server process** so that a missing native layer degrades to a
no-op instead of an exception.

## Server boot path (3.9.0 / 435) — verified from dex + device logs

### 1. Who starts the process
`AdbLibService.I(AdbLibService, int)` is the **only** place that spawns the server coroutine.
Callers: `O5/f:118` (binderDied), `AdbLibService:7247`, `W3/g:1177`, `W3/g:1448`, `W3/G:432`.
It builds the shell command (coroutine `W3/c0`):

```
export CLASSPATH=<apk>/base.apk app_process <dir> <pkg>/...server.Server <args> >/dev/null 2>&1
```

`<args>` is a **single** `k=v&k=v` string. Observed variant:
`...&volumeFix=1&setService=1&onScreenWake=1` — it **never contains `tcpServer`**.

### 2. Server.main (uid must be 2000/root)
`Server.main(String[] args)`:
1. `new ServerSocket(15000).close()` — liveness probe only.
2. `Looper.prepare()` + set `sMainLooper` reflectively.
3. Fill `ActivityThread` fields (configuration controller on SDK 31+, `AppBindData` with
   `packageName="com.android.shell"` unless `Build.BRAND == ONYX`, `mInitialApplication`).
4. `A.v(F2.d, null, new Q3.h2(args, null), 3)` — schedule the engine coroutine.
5. `Looper.loop()` — returns ⇒ process ends (socket dies with it).

### 3. Engine coroutine `Q3.h2.o`
1. `System.load(<apk>/lib/<abi>/liba.so)` — **anti-tamper lives in its ctors** (`_exit` inside ctor[0]).
2. `Process.setArgV0("dev.vodik7.tvquickactions:i")`.
3. Register rotation watcher via `wrappers.f`.
4. `K1.o.d0()` — `Display data updated: width=…, height=…`.
5. `if (args.length != 0) { parse args[0] as k=v&k=v; K1/o.y(map); }`
6. `new K1.o(16)`, add shutdown hook, start `E(2000L)` heartbeat loop.

### 4. Command socket
`K1/o.y(Map)` only opens TCP when the map carries **`tcpServer`** (`value` must be 1024..65535):

```java
else if (key.equals("tcpServer")) {
    Integer port = parse(value); if (port == null || port < 1024 || port >= 65536) port = null;
    if (bv2) { if (F2.f5732t == null) { F2.f5732t = o.t(port); log("TCP Server started successfully on port " + value); } else stop(); }
}
```
`F2.f5732t` is the singleton `U3/d`; a second call while it is non-null **stops** the server.
`K1/o.t(Integer)` → `new U3/d(port)` + `U3/d.c()` → the real listening socket.

**Consequence**: because the launcher never passes `tcpServer`, `y()` runs with
`monitorFps/volumeFix/setService/onScreenWake` and returns without ever creating the socket.
Two ways out, both implemented as patch transforms:
* `force_tcp_map_390` (`FORCE_TCP=1`) — `tvqaEnsureTcp(map)` puts `tcpServer=15000` into every map;
* `direct_tcp_start_390` (`DIRECT_TCP=1`) — `Server.main` calls `tvqaStartTcp()` which invokes
  `F2.a.t(15000)` directly, bypassing the map entirely.

### 5. Why the process still died (logs 390-73..390-76)
* `390-73`: socket **did** open (`int=15000` ×2, `mark 22/11/7/8`, `Starting Tcp Server...`,
  `Client binder registered`) then `Descriptor list is empty: stopping service and listening.`
  → `Main Service process has died... | null`.
* `390-76`: **no server at all** — the app crashed first:
  `IllegalStateException: Fragment ADBFragment not attached to a context` in `z3.h.o`
  (coroutine holds `ADBFragment`, calls `requireContext()` after a 300/600 ms delay) → SIG 9 →
  child `:i` dies with it. Patch: `fragment_ctx_guard_390` (`CTX_GUARD=1`) swaps the 3 calls for
  `getContext()` + null bail-out.

### 6. Socket lifecycle
`U3/d->d()` closes the socket; call sites: `U3/d:975`, `K1/o:10183`, `K1/o:19554`, `K1/o:19663`.
`hold_server_alive_390` (`HOLD=1`) NOPs the three `K1/o` sites and wraps `Looper.loop()` in an
endless `:tvqa_hold_loop` so `main` never returns.
