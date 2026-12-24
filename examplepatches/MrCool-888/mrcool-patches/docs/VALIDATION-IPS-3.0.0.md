# Icon Pack Studio 3.0 build 000 patch validation

Source update: 2026-12-20. Replaces the previous 2.5 build 007 target.

## Input

- APK, `ginlemon.iconpackstudio`, version `3.0 build 000 Unrestricted`,
  version code `300000`, min SDK 24, target SDK 36.
  APK SHA-256: `311c1a258bd27bf8e055448f632435e464777a5f3c7bce89fabcaf933ed4199e`.
- Signed by the publisher certificate `CN=vincenzo colucci`, SHA-256:
  `dbc3effb13da2f7447a07f29b9e9c605e301d001196301897a1656c75b22de60`
  (the certificate used by the previous builds).
- Universal APK with `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64` libraries;
  no split APKs.

## Patch targets

The De-Vanced patch matches `IPSPurchaseRepository` by class name. R8 renames the class;
it is still `ginlemon/flower/ipsLicense/billing/a`. The patch finds the purchase-item
holder by the three products initialized in its static constructor (`lifetime`,
`subscription`, `iconstudio.fx.pack1`), which are still present. In build 000 its public
static no-argument `Z` method is still `a()Z` and ORs the three persisted purchase flags.

The patch prepends `const/4 v0, 0x1` / `return v0`, matching De-Vanced's behavior of
forcing the paid state without altering the stored purchase data or Play Billing.

The community header composable is now `ginlemon/iconpackstudio/features/community/a`
(was `.../community/b` in build 007). It is still found by the
`drawable/btn_get_pro` resource id, which is still `0x7f0800ce`. The field it reads for
premium access is now `Ldj0;->c:Z` (was `Lch0;->c:Z`), so the hardcoded reference was
updated.

Pro packs show "This setup requires Pro" and disable Download through
`PackDetailsState` (`Lo14` in 3.0 build 000, was `Lfu3` in 007; found by the
`PackDetailsState(pack=` toString prefix). Its no-argument `a()Z` is forced to return
false.

## Verification performed

- `:patches:test` and `:extensions:smartlauncher:widgetTest` (18 scenarios) pass with the
  new target.
- The bundle built from this commit loads in Morphe Desktop 2.7, matches
  `ginlemon.iconpackstudio v3.0 build 000 Unrestricted` without `--force`, and applies
  `Unlock Pro` with strict fingerprint validation. Morphe reports 3 of 19,888 classes
  changed.
- DEX audit: all 19,888 original classes are retained and exactly three methods changed:
  - `Lginlemon/flower/ipsLicense/billing/a;->a()Z` now starts with `const/4 v0, 1; return v0`.
  - `Lginlemon/iconpackstudio/features/community/a;->d(Ldj0;Lri0;Ldn0;I)V` replaces
    `iget-boolean v3, v3, Ldj0;->c:Z` with `const/4 v3, 1`.
  - `Lo14;->a()Z` now starts with `const/4 v0, 0; return v0`.
- Non-DEX APK entries are unchanged apart from the baseline profile update and the added
  third DEX file used for the three changed classes.
- A Morphe-signed patched APK was installed on the Android 15 `OBPhone` x86_64 emulator.
  Onboarding, the Library and Community screens, a pack detail screen, and downloading the
  "Melaxa" community pack all succeeded; the pack appeared in My Library, the community
  header showed no `Get Pro` pill, and logcat had no fatal or verifier errors.

## Not verified

- Export, Drive backup, sign-in and purchase flows were not exercised at runtime.
- The community pack download is the only Pro-adjacent flow exercised; other Pro-gated
  editor features were not tested.
- The patched APK was not installed on a physical device this round.
- Purchases are not simulated: Play Billing remains untouched.
