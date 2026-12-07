# Addon reordering patch

This module adds remote-friendly ordering to Stremio Android TV's installed-addon list.

## User workflow

1. Open **Addons** with the catalogue filter set to **Installed**.
2. Hold **OK** on an addon.
3. The addon enters reorder mode with a thick Stremio-purple outline. A centered chevron is shown only for each available direction.
4. Press D-pad **Up** or **Down** to swap the addon with its adjacent item.
5. Press **OK** to save the new account order, or **Back** to restore the original order.

Held directional keys do not repeat. Each deliberate key press performs one adjacent swap. While a save is running, navigation and repeated confirmation are consumed.

## Persistence and safety

The visual list is changed provisionally. On confirmation, the module:

- obtains the active account from Stremio's `core` preferences, including the account-local preference file supplied by the multi-account module;
- fetches the latest addon collection from Stremio's account API;
- requires every visible addon URL to match one unique server descriptor;
- replaces only the matched positions in that freshly fetched array;
- preserves hidden addons, descriptor order slots, and every unknown JSON field; and
- submits the complete collection before asking Stremio Core to pull the account state again.

Authentication, network, response-shape, duplicate-URL, and collection-mismatch failures cancel the preview. In 1.13.1, rollback restores the pre-edit rows if the preview still owns the list. This preserves any newer update from Stremio Core. The auth key stays tied to the account that opened reorder mode and is never logged.

The patch requires sign-in and a list of installed descriptors. In 1.13.1, it also verifies the selected **Installed** catalogue. List and grid layouts share a provisional order. D-pad **Up** and **Down** move through the order one position at a time in either layout.

## Owned files

- `patch.patch` hooks the 1.10.4 Leanback screen. `patch-1.13.1.patch` hooks the Compose screen, addon-card modifier and view-model cleanup.
- `morphe/` installs the corresponding bytecode hooks for each version in Manager builds.
- `src/com/stremio/morphe/AddonReorderBridge.java` owns the Leanback interaction and shares the outline and account persistence code with `AddonComposeReorder.java`. The Compose bridge previews changes through the native list model and uses `AddonComposeRefresh.java` to pull the updated collection after saving.
- `apply.ps1` compatibility-checks and applies the compact smali diff.
- `augment.ps1` builds and injects the module into the dex slot assigned by the APK build.
- `patch.json` registers this module at order 150.

## Compatibility

The root build checksum gates the official Stremio Android TV APKs. See [TEST_RESULTS.md](./TEST_RESULTS.md) for version-specific build and device evidence.

## Rebuild

```powershell
.\scripts\build.ps1 -OriginalApk "C:\path\to\the-supported-stremio.apk"
```

See [TEST_RESULTS.md](./TEST_RESULTS.md) for the current acceptance evidence and the remaining server-write test boundary.
