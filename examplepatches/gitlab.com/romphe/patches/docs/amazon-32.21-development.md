# Amazon Shopping 32.21.0.100 (code 1243270506) development results

Target input: `com.amazon.mShop.android.shopping_32.21.0.100-1243270506_2arch_7dpi_aeb5d9be09be266ecc2128771306d735_apkmirror.com.apkm`,
SHA-256 `f05bf716...` (full value in `analysis/amazon-sha256.txt`). Merged to a
single APK with APKEditor before patching. Marked `isExperimental = false` (stable channel).
No pairip in this build.

The eight patches are ported from the Amazon suite of rushiforai/morphe-patches
(validated there on 32.19.0.100). The WebView helpers live in a new extension
module (`extensions/extension`, package `dev.romphe.extension`); `AmazonHelper`
and `AmazonUrls` are vendored from the same source, which derives its ad-block
rules from amznkiller by hxreborn (GPL-3.0); the credit header is kept in the
files. All rules are fixed at build time.

## Changes relative to the reference suite

- All patches re-targeted to 32.21.0.100/code 1243270506. Every fingerprint
  anchor from the 32.19 reference was re-verified present; one changed:
  `BaseTabController.getTabIcon()` is `protected` now (was `public`).
- Patch files are self-contained (own compatibility + guards) because
  cross-file top-level references break the patcher's dependency resolution.
- Dark mode: the WebView CSS injection moved from index 0 of
  `MShopWebViewContainer.onPageFinished` to the last `RETURN_VOID`. At index 0
  the injected `const-string p1, ...` would clobber the live url register and
  break the method's `about:blank` check. p1 is dead only at the method end.
- `forceDarkAllowed` resource edit tries `res/values-v29/styles.xml` first,
  then `res/values/styles.xml` (32.13+ layout), matching the reference behavior.

## Verified locally

- `buildAndroid` succeeds; Desktop 2.6.3 applies the bundle to the clean merged
  input with all eight patches applied, rebuilds and signs.
- `scripts/check_amazon_patch.py ORIGINAL_SMALI PATCHED_SMALI` passes 11 checks:
  extension dex embedded, ad-block hooks (2 sites), dark mode WebView + tab icon
  tint, forceDarkAllowed, video autoplay blocked, search-suggestions tracking
  no-op'd, Rufus tab forced off, external link handling, price charts (2 sites).
- Negative test: the bundle applies cleanly to the older 32.19.0.100 input with
  `appliedPatches = []`.
- The original APKM input is unchanged. No APK has been installed.
