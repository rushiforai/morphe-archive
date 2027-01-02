# Credits

Every patch set here is either new work or a port; the ports keep their upstream code and
attribution:

- **Template:** built from
  [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template).
- **1Weather:** port of the 1Weather patches in
  [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches)
  (GPL-3.0-only); the fingerprints resolved unchanged and the bundle targets the plain
  APK instead of upstream's APKS.
- **atvTools:** port of the atvTools patches and shared signature/native-check helpers in
  [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches) (GPL-3.0-only),
  re-resolved for the supported build (the Java fingerprints resolved unchanged; the native
  `liba.so` byte patterns were re-resolved for all three supported ABIs, and the bundle
  targets the plain APK instead of upstream's XAPK).
- **Calm:** port of the "Unlock Premium" patch in
  [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches) (GPLv3);
  repositories moved to `data.repository`, the refresh DTO was removed and the pack-cell
  factory signature changed; both repositories and the pack holders R8-renamed, and the
  session-lock hook folded into the free-access gate.
- **Sleep as Android:** descends from
  [Entree3k/Morning-Entree-Patches](https://github.com/Entree3k/Morning-Entree-Patches)
  (GPLv3). The compatibility target, the two extra premium fingerprint hooks, the
  cloud patch and the Disable tracking patch are new here.
- **SnoreLab:** port of
  [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) (GPLv3).
- **NYT Games:** port of
  [rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches) (GPLv3).
- **Chess.com:** port of
  [Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches) (GPLv3); the
  support work for the current target is new here. The clone patch derives from
  [PrathxmOp/Prathxm-Patches](https://github.com/PrathxmOp/Prathxm-Patches) (GPL-3.0). The game,
  puzzle and review Arrows work, including the Compose bar and Game Review action-list hooks,
  the all-square coordinates layer, the Disable FLAG_SECURE patch and Prefer IPv4 are ported from
  [Showshin-Patches](https://github.com/Showshin/Showshin-Patches) (GPL-3.0).
- **Duolingo:** port of
  [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) (GPLv3); the AMOLED
  dark theme patch is ported from
  [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches) (GPL-3.0-only).
- **Nova Launcher:** port of
  [rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches) and
  [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) (both GPLv3).
  The privacy patches are ported back from
  [springfurst/morphe-patches](https://github.com/springfurst/morphe-patches) (GPLv3), whose
  Enable Prime patch derives from this repository.
- **FolderSync:** port of
  [arandomhooman/hoomans-morphe-patches](https://github.com/arandomhooman/hoomans-morphe-patches)
  (GPLv3).
- **IMDb:** port of
  [JoFSlash/morphe-patches](https://github.com/JoFSlash/morphe-patches) (GPLv3); the extension
  package moved to `dev.hyzor.extension.imdb`, and the hooks and GMS string replacement were
  re-resolved for the supported target. The GMS permission/action/authority lists come from
  Morphe Patches' GmsCoreSupportPatch.
- **Projectivy Launcher:** port of the "Unlock Premium" patch in
  [Entree3k/Morning-Entree-Patches](https://github.com/Entree3k/Morning-Entree-Patches)
  (GPLv3); the "Disable tracking" patch is ported from
  [hxreborn/revanced-patches](https://gitlab.com/hxreborn/revanced-patches) (GPL-3.0-only)
  through [nl-morphe-patches](https://gitlab.com/johninnld/nl-morphe-patches).
- **Solid Explorer:** "Enable Pro" was originally ported from
  [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) (GPLv3), with its state condition from
  [BholeyKaBhakt/android-patches-xtra](https://github.com/BholeyKaBhakt/android-patches-xtra) (GPLv3), and has
  since been rewritten. "Disable telemetry" is adapted from the latter.
- **nzb360:** port of
  [rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches) (GPLv3).
- **Trakt:** port of
  [ineednotitle/Proteus-Patches](https://github.com/ineednotitle/Proteus-Patches) (GPLv3).
- **Sparkle TV:** port of the "Unlock Plus" patch in
  [HSlightsteel/slight-patches](https://github.com/HSlightsteel/slight-patches) (GPLv3).
- **Symfonium:** port of the "Unlock premium" patch in
  [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches) (GPL-3.0-only),
  re-resolved for the Android TV build; the bundle targets the plain APK instead of upstream's
  APKS.
- **Notesnook:** port of the "Unlock pro" and "Material You theme" patches and their Java
  extension in [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches)
  (GPL-3.0-only) (React Native moved the OkHttp callback out of
  `NetworkingModule$ResponseHandler`, and the theme hook now runs after the MMKV install
  with a computed scratch register, because the upstream injected `t0`, which no smali
  version accepts).
- **Yahoo Finance:** port of the Yahoo Finance patches and their Java extension
  (`FinanceFlags`, `ArticleCleanup`, `TrackerBlocker`, `ProxyRouter`) in
  [semicoloncolonel/mobile-enhancement-patches](https://github.com/semicoloncolonel/mobile-enhancement-patches)
  (GPL-3.0), re-resolved for the supported target. GmsCore support uses this bundle's shared
  Morphe MicroG 8 routing (no Clone app or MicroG 7/ReVanced option), the extension package
  moved to `dev.hyzor.extension.yahoofinance`, and `TrackerBlocker` keeps ajstrick81's
  blocklist credit and the shared privacy helpers it came from.

Original patch code is © the upstream authors and contributors — ImNoammm, hoo-dles,
rushiranpise, Entree3k, PrathxmOp, arandomhooman, ineednotitle, HSlightsteel, rushiforai, hxreborn,
semicoloncolonel, ajstrick81, Showshin and their contributors. New code in this repository is © hyzor.

Not affiliated with Calm, Urbandroid, SnoreLab, The New York Times, Chess.com, Duolingo, Nova
Launcher, TeslaCoil Software, Tacit Dynamics, OneLouder Apps (1Weather), tvDev (atvTools),
IMDb, Amazon, Projectivy Launcher, Solid Explorer, nzb360, Trakt, Sparkle TV, Symfonium,
Tolriq, Streetwriters (Notesnook), Yahoo, the Morphe project, or the above authors.
