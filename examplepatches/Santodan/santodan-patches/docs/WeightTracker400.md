# Simple Weight Tracker premium (4.3.1 and 4.0.0)

## 4.3.1 (latest)

Package `com.gmail.makasewicz.maciej`, **4.3.1 / 399**, arm64 XAPK
`OriginalApps/Simple_Weight_Tracker-4.3.1-arm64.xapk`; evidence in
`Skills/inspection-evidence/.inspect-swt-4.3.1`. The gates are still `LZ0/f;->e()Z` and
`f()Z`, with `h()Z` left unpatched. Readers of `e()` are now `Lc1/c;->h`,
`BugReporting->A0`, `MainActivity->U0`, `Le1/F;->r` and `Lf1/k;->q2`; readers of `f()`
are `BugReporting->A0`, `MainActivity->U0`, `Le1/b0;->l`, `Le1/q;->l` and `Lf1/x;->v2`.

Checked with Morphe Desktop 2.9.0 (bundle 0.24.0, `--validate`), premium and import
together: both applied, the patched DEX returns true from `e()` and `f()`, and
`attach` is the first instruction of `RecordsActivity.onCreate`. Unsigned test output:
`Apps/Simple Weight Tracker/Simple Weight Tracker-4.3.1-patches-0.24.0-unsigned.apk`.
Not signed, installed or device-tested.

The rest of this file records the original 4.0.0 review.

Package `com.gmail.makasewicz.maciej`, version **4.0.0**, versionCode **392**,
minSdk 29, targetSdk 36. Supplied as a split bundle (`.xapk`).

## Inputs and provenance

- Original bundle: `E:/Morphe/OriginalApps/Simple_Weight_Tracker-4.0.0.xapk`
  (SHA-256 `37b4004491ea9892fd62345ee39bea1c8d3cb4aa44ad907d43320fc29095ecfc`).
  Splits: `com.gmail.makasewicz.maciej.apk` (base), `config.armeabi_v7a.apk`,
  `config.en.apk`, `config.mdpi.apk`.
- Base SHA-256 `0a39ebd2dec9fb5c50db9326abc5a3e42d056fdd5dad2cc0538dfbfbc91bb443`,
  carrying a single `classes.dex`. Signed by `CN=Maciej Makasewicz`
  (certificate SHA-256 `00aac26e1ea01d4c0749e167fc1bbaad3e7d73f47e8e5b2e4353bc0b9a04885d`).
- Downloaded from the APKPure mirror; the only native-library split present is
  32-bit `armeabi_v7a`. Code-only patching is unaffected; an arm64-only device
  would need an arm64 split.

## Patch

- **Simple Weight Tracker - Unlock premium**: supports 4.0.0 and 4.3.1, with
  the same two reviewed gate descriptors in both releases. Disabled by default.
- **Simple Weight Tracker - Unlock premium (Experimental, any version)** uses the
  same structural checks without a version pin. Select only one variant.

## Reviewed native contract

Premium features and the purchase prompts are both driven by one local
entitlement manager. On 4.0.0 that is the singleton `LZ0/f;`: it caches owned
product tiers in a `java.util.HashSet` field and persists them under the
`premium_cache` preferences. The tiers are the enum `LZ0/f$a;` (superclass
`Ljava/lang/Enum;`) with values `PLUS`, `ADVANCED`, `PRO`, `SUBSCRIPTION`; the
manager's `d(LZ0/f$a;)Z` helper reports ownership through
`Ljava/util/HashSet;->contains`. Three synchronized no-argument `()Z` evaluators
read it:

- **Premium gate** `LZ0/f;->e()Z` = `contains(SUBSCRIPTION) || contains(PLUS)`.
  It loads SUBSCRIPTION first and short-circuits to true on it with `IF_NEZ`
  (which distinguishes it from the discount evaluator). Every premium feature
  reads it: `MainActivity->T0()V`, the chart renderer
  `Lc1/c;->h(Landroid/graphics/Canvas;)V`, data export `Le1/D;->s(...)V`, and the
  stats fragment `Lf1/j;->m2()V`.
- **Subscriber gate** `LZ0/f;->f()Z` = `contains(SUBSCRIPTION)` (one `contains`
  call, no PLUS load). The paywall surfaces read it: `Lf1/w;->s2()V` hides the
  insights paywall panel when it is true (`L2(false)` early-returns, so the
  discount evaluator is never consulted), and `Le1/L;->l(...)` shows the owned
  state instead of buy buttons.
- **Discount evaluator** `LZ0/f;->h()Z` = `contains(PLUS) && !contains(SUBSCRIPTION)`
  — drives the "discount to subscribe" upsell. It is only reached once the paywall
  is shown, and it is **left unpatched**: with SUBSCRIPTION reading as owned it
  stays false, exactly as for a genuine subscriber, so no upsell appears.

The `z(...)` "open premium screen" entry is invoked only from `onClick` handlers
(`Lf1/w;->p2/q2`, `Lf1/j;->f2`), i.e. explicit upgrade taps, not auto pop-ups.

Forcing `e()` and `f()` true therefore reproduces a real subscriber: features
unlock, the paywall panel and buy prompts disappear, and the discount upsell stays
false. The matcher binds the contracts structurally — the single `premium_cache` +
HashSet owner, the enum's `SUBSCRIPTION`/`PLUS` singletons from its `<clinit>`, the
one `HashSet.contains` tier helper — then selects the unique OR gate (SUBSCRIPTION
first + `IF_NEZ` + PLUS consulted) and the unique subscriber gate (SUBSCRIPTION
alone), requiring a unique match for each and pinning the reviewed descriptors
`LZ0/f;->e()Z` and `LZ0/f;->f()Z`.

Each gate's single `return` sits immediately after its `monitor-exit` and outside
every try region. The patch inserts `const/4 <return>, 1` there, so each
synchronized method stays monitor-balanced and returns true unconditionally,
without changing register widths, branch targets or try boundaries. Native
billing, the `premium_cache` store and the discount evaluator `h()` are untouched.

## Verification and delivery

No repository verify task is wired for this app yet. Verification was done against
the real input with the Morphe Desktop 2.4.0 CLI and the `DexQuery` DEX reader:

- The bundle applies to the original `.xapk`, matching both gates uniquely
  (`Applied: Simple Weight Tracker - Unlock premium`, one class made mutable).
- In the patched base, both `LZ0/f;->e()Z` and `LZ0/f;->f()Z` carry a
  `const/4 <return>, 1` immediately after `monitor-exit` and before `return`, so
  each returns true unconditionally; `h()Z` is byte-for-byte unchanged (still
  returns its real `const/4 #0`/`#1` result).
- Re-applying to the already-patched APK aborts before any mutation
  (`Gate LZ0/f;->e()Z already returns true (already patched)`), proving fail-safe
  behavior.
- Patched base DEX SHA-256 is reproduced by the build; delivered APK SHA-256
  `0f28e2f46aff20e4fdbfcabd8b437754b37698ac1a3ae805a7f0c2c30bf68820`.

Delivery (base-only test build, `--unsigned`, splits merged by the CLI):

- `E:/Morphe/Apps/Simple Weight Tracker/Simple Weight Tracker-4.0.0-patches-0.22.0-unsigned.apk`

This is a validation output and must be signed before installation. No signing,
installation, launch or device feature tests were performed. When testing, check
premium UI state, chart rendering, data export and the stats screen, plus billing
behavior without a purchase. No Google Play purchase or server entitlement is
created.
