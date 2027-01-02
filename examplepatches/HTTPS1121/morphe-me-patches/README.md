# Me Patches for Morphe

Patches for the [Me](https://play.google.com/store/apps/details?id=com.nfo.me.android)
caller-ID app (`com.nfo.me.android`), for use with
[Morphe](https://morphe.software) Manager / Desktop.

Developed and verified against **Me 7.22.6** (also verified on 7.22.5).
Other versions are marked experimental (best-effort).

## Add the source

In Morphe Manager, open this link, or add the repository URL under
**Sources → + → Remote**:

**https://morphe.software/add-source?github=HTTPS1121/morphe-me-patches**

```
https://github.com/HTTPS1121/morphe-me-patches
```

Then:

1. Enable **Expert mode** (Settings → Patching) so you can pick patches.
2. Select **Me**, version **7.22.6**, and provide the original APK/XAPK.
3. On the patch selection screen, open the **Me Patches** tab and enable
   the patches you want.
4. Tap **Patch** and install the result. The patched app is re-signed, so
   if the original Me is installed you may need to uninstall it first and
   sign in / grant permissions again.

## Patches

| Patch | What it does |
|---|---|
| **Remove ads** | Removes all ads: banners, native ads, interstitials, app-open and rewarded ads, in every screen and the caller pop-up. |
| **Disable pop-ups** | Drops every pop-up queued on the main screen: cloud-backup prompt, caller-ID and Wear promos, "notify your contacts", upsells. |
| **Disable permission nags** | Stops the "Caller ID will not be shown" notification and the "permissions are missing" warnings. |
| **Unlock unknown call summary toggle** | Makes the "calls from unknown numbers" call-summary toggle work without Me Pro: turn the post-call summary for unsaved numbers on or off yourself, the choice is respected and does not expire after 7 days, and the paywall banner for this toggle is removed. Summary for contacts is unchanged. |
| **Unlock close caller ID after answering** | Makes the "close caller-ID window after answering" toggle work without Me Pro, respecting your stored choice, and removes the Pro paywall popup shown when tapping locked features. The bubble/full-close behavior choice is unchanged. |
| **Unlock spam shield** | Makes the Spam Shield (AutoShield) level picker in Settings → Block work without Me Pro: pick Off, Confirmed spam only, or Aggressive yourself; the choice is saved and the shield is never auto-disabled for not having Pro. Note the spam verdict comes from Me's server, so blocking depends on the server answering for your account. |
| **Unlock driving mode** | Makes Driving Mode work without Me Pro: the Settings toggle stays on instead of reverting with a paywall popup, and the Quick Settings tile is available and toggles driving mode instead of opening the Pro screen. Your on/off choice is saved as the app designed. |

These patches do **not** unlock Me Pro itself or other Pro features.

## Building

Requires a JDK and a GitHub token with `read:packages` (the Morphe patcher
is hosted on GitHub Packages):

```sh
./gradlew buildAndroid        # → patches/build/libs/patches-*.mpp
./gradlew generatePatchesList # → regenerates patches-list.json
```

Releases are built by GitHub Actions on push to `main`
(`.github/workflows/build.yml`), which publishes the `.mpp` and points
`patches-bundle.json` at it.

## Credits

Fork of [ReemX/morphe-me-patches](https://github.com/ReemX/morphe-me-patches)
(ad/pop-up/permission patches), updated to Me 7.22.6 with additional
toggle/feature patches. Built on the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).

## Disclaimer

Not affiliated with Me or Morphe. No patched APK is distributed here — only
patch source code and the compiled patch bundle; you patch your own copy of
the app. Use at your own risk.

## License

[GNU General Public License v3.0](LICENSE)
