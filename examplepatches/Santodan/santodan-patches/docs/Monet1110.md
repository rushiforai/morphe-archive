# Monet 1.1.10

Original: `../OriginalApps/monet-1.1.10.apk`, package `com.klevico.monet`, version 1.1.10,
code 144. SHA-256 `d43e2a223a94fbc63b1bb7d2529c81cb7a4e295e3d91bba7f8f70288ad783553`.
Evidence: `../Skills/inspection-evidence/.inspect-monet-1.1.10`.

**Unlimited displayed cards** and **Individual Nuvio catalog rows** support 1.1.10, retaining
1.1.2 / 1.1.1 / 1.1.0 / 1.0.97. Both **Unlock premium** alternatives use the shared
structural matcher on 1.1.10. The regular patch checks the resolved evaluator against
`La/a87;->a()Z`. Select only one premium alternative.

The card and catalog patches also have [experimental variants](MonetAnyVersion.md).

## Displayed cards (`MonetDisplayedCards1110`)

The +/- number picker is gone. Displayed Cards is now a selector over a native list of values,
so the patch extends that list with larger values and **Max** instead of drawing extra buttons.
It needs no Compose bindings. Four methods are changed: the clamp `La/jt3;->o`, the preference
schema `La/nk8;->x`, the options in `La/wn2;->m` and the value label in `La/ln2;->f`.

Monet's row filter stops at 1536 items, so Max means "up to 1536", not unbounded.

## Catalog rows (`MonetCatalogChannels1110`)

Ten hooks, with runtime names in `NativeLayout`. The row filter `La/ym0;->L` is a contract of
both patches: the cards check ignores only the catalog patch's exact `disabled` call in it, so
the two apply in either order.

## Verification

- `verifyMonetCatalog1110`, `...1110Runtime`, `...1110Bundle` and `verifyMonetDisplayedCards1110`,
  `...1110Bundle`. The unversioned card/catalog tasks run these.
- `verifyMonetCatalog1110Apk` (`-PmonetCatalog1110Apk`, `-PmonetCatalog1110Cards=true` for a
  combined APK) and `verifyMonetDisplayedCards1110Apk` (`-PmonetCards1110Apk`; needs an APK with
  only the cards patch). Both allow `assets/dexopt/baseline.prof*` to differ, because Morphe
  Desktop 2.6.3 rewrites the baseline profile for the new DEX files.
- `verifyMonetDisplayedCards111Bundle` cannot run: `OriginalApps/monet-1.1.1.apk` is absent.
- Premium: `verifyMonet`, `verifyMonet112`, `verifyMonetBundle` and `verifyMonetApk`. The
  unversioned tasks run 1.1.10; `verifyMonetApk` defaults to the premium-only rebuild
  `../Apps/Monet/Monet-1.1.10-patches-0.24.0-unsigned.apk` and allows the same
  `assets/dexopt/baseline.prof*` difference. See [Monet.md](Monet.md) for the contract and
  the full verification record.

Not device-tested yet.
