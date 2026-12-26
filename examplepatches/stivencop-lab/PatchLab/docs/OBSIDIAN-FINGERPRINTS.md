# Obsidian 1.15.1 Verified Fingerprints & Hooks

All fingerprints passed `morphe-cli patch --validate` (guaranteed single unique match) and ART runtime verification on Android 15:

| Fingerprint | Target | Structural Strategy | Verified Match in 1.15.1 (`vc=404`) |
|---|---|---|---|
| `MainActivityOnCreateFingerprint` | `Lmd/obsidian/MainActivity;->onCreate(Landroid/os/Bundle;)V` | Unobfuscated Android lifecycle entry; dynamically resolves Capacitor `Bridge` field (`IGET_OBJECT` on `Lcom/getcapacitor/*`) and `()Landroid/webkit/WebView;` getter (`K()`) | `Lmd/obsidian/MainActivity;->onCreate(Landroid/os/Bundle;)V` |
| `MainActivityInterceptRequestFingerprint` | `shouldInterceptRequest(WebView, WebResourceRequest)WebResourceResponse` | Matched by strings `"Content-Security-Policy"`, `"sandbox"`, `"/_capacitor_file_"` on `Lmd/obsidian/MainActivity*`; hooks at index 0 (`onPreIntercept`) and before `return-object` (`onPostIntercept`) via `ThreadLocal` (100% immune to R8 parameter register reuse) | `Lmd/obsidian/MainActivity$a;->shouldInterceptRequest(...)` |
| `BridgeActivityLifecycle` | `onResume`, `onPause`, `onNewIntent`, `onActivityResult`, `onDestroy` | Resolved dynamically via `MainActivity.superclass` (`Lcom/getcapacitor/m;`) — zero hardcoded obfuscated class names | `Lcom/getcapacitor/m;` |
