# MicroG

"GmsCore support" points an app at Morphe MicroG instead of Google Play services. MicroG answers
under its own names, so the app and MicroG must agree on them.

| MicroG | Package | Works with apps patched |
|---|---|---|
| 7 and older ("MicroG RE") | `app.revanced.android.gms` | up to patches 4.0.0-dev.6 |
| 8.0.0-dev.1 and newer ("Morphe MicroG") | `app.morphe.android.gms` | after that |

The name is in the app's strings, manifest and push permission, so an app is built for one of them.
MicroG 8 does not answer to the old names, and there is no fallback at run time. Morphe's own patches
made the same hard switch (morphe-patches #6876).

## Switching from MicroG 7 to 8

1. Install MicroG 8. It goes next to the old one. Do not remove the old one yet.
2. Open MicroG 8 and let it copy your accounts and settings.
3. Patch every app that uses GmsCore support again and install it as an update.
4. MicroG 8 offers to remove the old one when no installed app needs it any more. An app that is not
   patched again keeps needing MicroG 7; both can stay installed.

Push registers again by itself: the app drops the push token it got from the other MicroG, and Firebase
asks for a new one, at the latest on the next start.

## What the app does at launch

| Installed | Whole app through MicroG | Only sign-in through MicroG |
|---|---|---|
| MicroG 8 (with or without 7) | asks to lift battery optimisation, on the first screen that stays open, until it is lifted or "Don't ask again" | nothing |
| only MicroG 7 | toast "This app needs MicroG 8…", download page once | same |
| none | toast "MicroG 8 is not installed…", download page once | same |
| no Google Play services | nothing extra | toast: needed for notifications |

## Where the names are

- `GMS_CORE_VENDOR_GROUP_ID` in `shared/misc/gms/GmsCoreSupportPatch.kt`: everything the patch writes.
- `MICROG_PACKAGE` in the extension's `GmsCoreSupport.java`: what the launch check looks for. The smoke
  tests compare the two in the built app (`assertExtensionFindsMicroG`), `MicroGInterfaceTest` in the source.
- `app.revanced.MICROG_PACKAGE_NAME` in the manifest keeps its name. MicroG 8 reads its value to know
  which apps still need the old MicroG. An `app.revanced.android.*` permission would count as one too.
- `.github/scripts/microg-interface.json`: the actions, permissions and providers the patch rewrites and
  MicroG declares, read from a MicroG APK. `MicroGInterfaceTest` compares the patch with it, and the
  daily "Check MicroG" workflow compares MicroG's newest releases with it. GitHub runs it on a schedule
  only from `main`; until then run `check_microg.py` by hand. It sees the names in MicroG's manifest, not
  its account type.

## When "Check MicroG" fails

1. Read the output: another package name, or names that are gone.
2. Look at the MicroG commit and at how morphe-patches follows it.
3. Change the constants above. Keep the previous package as `OLD_GMS_CORE_PACKAGE` / `OLD_MICROG_PACKAGE`,
   and give `PREFERENCE_DOWNLOAD_PAGE_OPENED` a new name so the download page opens again.
4. `python .github/scripts/check_microg.py --apk <MicroG APK> --write <version>`.
5. Run the smoke tests of every app with GmsCore support, then try the launch table on the emulator.
