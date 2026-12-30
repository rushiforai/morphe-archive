# FX File Explorer

`nextapp.fx`, `COMPATIBILITY_FXEXPLORER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Checked 2026-11-13 against nextapp.fx 9.1.0.8 (versionCode 9108, single APKPure APK, no splits;
signer CN=Tod Liebeck, OU=android.nextapp.com, O=NextApp Inc., cert SHA-256
02f79730...c677). The Play account has not acquired it (paid/region), so the APKPure build is
the source; the signer matches the developer's.
  - Enable Premium: Plus is a client-side licence check. One (Context) -> boolean method
    reads "plus_json" + "plus_signature" from <package>_license SharedPreferences and verifies
    the signed payload, with the separate nextapp.fx.rk licence app (signature match) as the
    second source; it is forced to true. Play Billing and purchases are untouched.
  - No ad SDK and no telemetry SDK: the only billing is Play Billing for Plus, so there is
    nothing for Disable ads or Disable telemetry to hook.
Smoke-tested and bytecode-verified; NOT run on a device.

## Newer notes
