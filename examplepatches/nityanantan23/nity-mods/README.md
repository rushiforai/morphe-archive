# Nity Mods

One Morphe source for **Belanje** and **Shopee MY**, with **21 individually selectable patches**.

[Add to Morphe](https://morphe.software/add-source?github=nityanantan23/nity-mods) · [In-app runner beta](https://github.com/nityanantan23/nity-mods/releases/tag/v0.4.0-beta.2)

Add `https://github.com/nityanantan23/nity-mods` in Morphe, or use:

```text
https://raw.githubusercontent.com/nityanantan23/nity-mods/main/patches-bundle.json
```

Both main and dev serve the combined beta. Select your app, enable Expert mode and use Recommended patches. Remove older separate Shopee or temporary diagnostic sources to avoid duplicate entries.

| App | Target | Available patches | Guide |
| --- | --- | --- | --- |
| Belanje | 5.7.0 (151) | 7, unchanged | [Belanje](apps/belanje/README.md) |
| Shopee MY | 3.87.12 (38712) | 14; 6 recommended | [Shopee](apps/shopee/README.md) |

Shopee’s recommended selection uses an **in-app runner without Accessibility**: live native views for check-in, and named Egret game controls for Farm. It starts with check-in, then Farm, and supports a configurable Malaysia foreground daily queue (default 09:00). The previous Accessibility features remain optional legacy patches. The in-app Farm adapter produced a confirmed 5-coin harvest during discovery (balance 7 → 12); unclaimed-day check-in payout testing is pending. The optional joined-campaign Tap & Win adapter also produced three confirmed coin awards during discovery (wallet 12 → 15). Go and Live remain pending; read the app guide for exact limits.

Use your own original matching full APK/split bundle. Package names are retained. An update must use your existing patched signing identity to preserve data; a different signing key can require uninstalling and losing local data. Original app APKs and signing keys are not distributed.

## Build

Requirements: JDK 25, Python 3.9+, Android SDK platform 36 and build-tools 37.0.0; set JAVA_HOME and ANDROID_HOME.

```sh
python3 apps/shopee/scripts/build_mpp.py
python3 scripts/combine_bundles.py --shopee-bundle apps/shopee/build/shopee-0.4.0-beta.2.mpp --desktop-jar apps/shopee/.local/morphe-desktop-2.6.3-all.jar
```

Shopee compiles from the included source. Belanje uses its checksum-pinned, unchanged 0.2.0-beta.5 release input. The aggregation build preserves separate app extension resources and compiles both JVM patch sets into one Android DEX. It produces the combined MPP, Morphe metadata and checksums in dist/.

The repository retains Belanje history/releases; its former repository URL redirects here. Per-app sources and license notices are under apps/. Belanje is GPL-3.0; Shopee and the combined distribution are AGPL-3.0-or-later. These third-party patches are not endorsed by the app publishers or Morphe.
