# MyPage WebView compatibility (v2.6.4-dev.6)

**Engineering scope:** only six existing material helper types, one existing
Manager loader type and the corresponding desktop loader constant pool. The
parent MPP `fa4c6717d4cfacb886ba06e43d6856cfb0d165a23b6b7bf6481c5b7947e03f19`
is fixed. `outputs.sha256.json` pins all three replacement members;
`apply.py` rejects any other parent, tool hash or result. The original
659 material classes, 31 Manager classes, DEX 039 payload / DEX 038 root,
stock ownership and runtime registries remain unchanged. No release actions.

## Diagnosed compatibility issues

- A document-finished / rendered callback compared URL **strings**, not
  document identity. A WebView-normalized default HTTPS port, host casing,
  empty root path or fragment-only location change could discard a valid
  callback and leave a loaded page hidden until timeout. The existing strict
  HTTPS document comparator now handles both callbacks. Current WebView,
  traversal, origin/path/query, policy, permit-network, failure and session
  checks remain in place. No failed TLS page is made visible.
- Initial WebView setup disabled third-party cookies. The existing
  narrowly-scoped campaign decision ran only on the asynchronous page-start
  callback. Apply the **same** decision to the already-validated first
  request before loading; subsequent page-start decisions remain unchanged.
  No new cookie identities/values/domains or permission paths are added.
  Native and WebView sign-in mismatch still refuses the load, and no
  paid/unrelated/headerless write is newly authorized. The campaign's guest
  viewing vs optional valid native handoff and ticket login requirement are
  unchanged.
- Existing certificate cancellation remains the first action in
  `onReceivedSslError`. Preserve Android's bounded primary reason in the
  existing diagnostics (without URLs, certificates, request headers,
  private cookie data or IDs); distinguish main-document failure from
  additional resource errors and non-certificate TLS handshake failure.
  Existing status long-press shows Android API and the local WebView
  version (API 26+), sanitized or "unknown". Main TLS error advises updating
  WebView and checking device date/time, not disabling validation.
- No CA trust changes, custom trust manager, hostname check weakening,
  Safe Browsing bypass, UA spoofing, script injection, new external browser
  flow, or widening of Origin/HTTP method authorization.

## Read-only public connectivity observations

On 2026-12-25, GET requests to the public
`https://blog.nicovideo.jp/niconews/` and
`https://koken.nicovideo.jp/campaign` entry pages with Chrome 80/Android 10
and Chrome 140/Android 17-like WebView UA strings returned HTTP 200 for both
pairs (36,004 and 4,527 decoded characters respectively). Campaign's page
contains an ES module and no `nomodule` fallback; the module entry was read
as text only. It showed none of the checked obvious newer API tokens, which
does not establish compatibility of dynamically imported bundles or actual
provider. No redirect followed, cookies or credentials sent, login, CAPTCHA,
or draw performed. Host CA/TLS and UA results cannot establish the affected
Android device's actual TLS chain, CA store, clock, JS engine, request-header
visibility, session state, access network or service response.

## Build and tests

```sh
python3 webview/apply.py <exact-dev5.mpp> <pinned-cache> <member-output-directory>
python3 webview/test_webview.py <material-mpe-or-final-mpp-or-applied-apk> <pinned-cache> <enjarify-checkout>
```

The host test uses actual extracted DEX methods for policy, first-load
cookie ordering, SSL handling, and diagnostics with explicit fake Android
platform and Activity boundary classes and synthetic cookie inputs.
Enjarify checkout used for local execution:
`a06efe50551b0b413880f20feb8887bcf3e8878c`.
It cannot establish native WebView engine, real-device display, actual TLS
trust behavior, website sign-in/lottery success, or Android runtime
compatibility. Final real-device checks remain Android 10 and a recent
Android version: open both routes, check rendered page/ordinary user
interaction, use long-press to obtain API/provider and current error
classification if either fails (do not include private URLs or tokens).
If the provider is old, update the Android System WebView or Chrome provider
through the official store, reboot/restart app and retest. Do not install an
unknown CA or disable certificate checks.
