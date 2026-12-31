# Compatibility

| Target | Evidence | Scope |
|---|---|---|
| Google Lens 1.18.250731009 (250731009), single arm64-v8a APK | Input certificate and digest verified. Patcher and compiled-output tests pass. | EXPERIMENTAL. Android 6 minimum from the original manifest. No Android installation or device compatibility claim. |
| Other Lens builds or signatures | No fingerprints or tests | Rejected by the target guard. Use the exact input in research.md. |
| Google app 17.66.12.ve.arm64 (301820578) | Binary unavailable to this audit | BLOCKED for internal inspection. No Google app patch. |
| GrapheneOS without Play Services or an account | Platform APIs, separate browser, local ZXing. Strict mode removes the custom application and stock components. | Intended configuration. Verify with the hardware checklist. |
| GrapheneOS with sandboxed Play Services, standard Android | Same strict path. The optional Google app image receiver may depend on app version and account state. | Untested. No GMS replacement or signature workaround. |
| Network denied | Offline-only removes INTERNET. A denied HTTPS request should return an error. | Simulated failures passed. No GrapheneOS network toggle was exercised. |
| Storage scopes / location denied | Picker or temporary read grant, no broad storage or location permission | Test real document providers. JPEG and PNG shares. The local picker also allows WebP, HEIF, HEIC and AVIF where Android can decode them. Maximum 12 MiB encoded and 20,000 px per side. |

The original camera hardware and GLES requirements remain. Older Android
versions may need manual rotation. The local camera uses the platform's
legacy rear-camera interface for broad API coverage. Device support, still
orientation and preview aspect ratio need physical testing. Its optional
permission is separate from the native Google app's own camera permission.

## Installation identity

With **Change package name**, the app label is DeLens. Its default ID
is `app.lensenhanced.delens`. You can edit it before patching. Each ID
requires its own unique permission and authorities. The patch assigns
`<id>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, `<id>.lensenhanced`
for the private Google handoff when included, and `<id>.stickers` for
the original provider when retained. It leaves the external Google app ID
unchanged. Keep the same ID and signing key to update a patched install.

[Morphe's universal Clone app patch](https://github.com/MorpheApp/morphe-patches/blob/99002f12e624a9003d5379faf25a22adb9d04aa1/patches/src/main/kotlin/app/morphe/patches/all/misc/clone/CloneAppPatch.kt)
defaults to a .morphe suffix and does not set the requested label or update
the extension's runtime sharing URI. This bundle uses a Lens-specific patch
and Morphe's resource renaming support. Do not combine the two renamers.

Unticking the patch preserves the original ID and localized app label.
A differently signed build cannot normally replace the Google-signed app.
A system app removed with `pm uninstall --user 0` can still hold the original
ID on the device. In that case leave the rename patch on. No system app
removal, root or changes to signature enforcement are needed for a distinct ID.

With the selector in non-strict mode the original launcher becomes internal.
Without the selector it remains exported. Other stock components can also be
exported outside strict mode. Use normal launcher
or SEND resolution. Strict mode removes
the original activities and background jobs. It keeps the external Google
app query and the temporary image provider when Google Lens is selected. No patch changes
Lens inside Google Photos, Google Search, the browser, or system shortcuts
that directly target other apps.
