# External download manager for Opera Stable

This experimental patch is off by default. It targets the official ARM64 APKs for Opera Stable 103.3.5234.91185 and 105.1.5290.92006. Available beginning with v1.4.0.

In v1.5.0, choosing 1DM shows a setup reminder before you save the preference. The sender addresses 1DM's Downloader alias directly. If Android reports the alias missing, it retries once within the same package. A permission denial returns to Opera without retrying. A successful launch cannot confirm a completed download.

## Using the download sheet

1. Install ADM or 1DM from a trusted source and select **External download manager** when patching Opera.
2. Leave Opera's download confirmation enabled. Open a direct public file, such as a PDF or ZIP.
3. On the save sheet, tap **Download with Opera** and select the manager. Check the site name and tap **Remember** only for public downloads.
4. Confirm the download as usual. Complete 1DM's first-run setup beforehand. If Android offers both 1DM and 1DM Browser, choose 1DM (Downloader). Future eligible downloads from that same scheme and host go to the saved app on confirmation. A different host or scheme keeps its own choice.
5. Select **Opera** to restore the built-in downloader for that site or **Reset all sites** to clear all saved choices.

The control is in the download sheet. There is no global Settings page. Silent transfers that skip this sheet are outside the patch.

## Data and compatibility

The handoff uses a package-targeted Android `ACTION_SEND` with a plain text URL and an optional filename as the title. The receiver controls whether it starts a transfer or prompts again. Android accepting the intent does not prove the manager downloaded the file.

Only use this for public files. The patch cannot tell whether a simple-looking URL needs a login or carries private data in its path. It never reads or forwards cookies, referrers or authorization headers. Links with credentials, query strings, fragments, encoded paths or explicit ports stay in Opera. Private and unidentified browser profiles are excluded. If Android reports no receiving activity, Opera handles the download.

## Development checks

Use JDK 21, Android SDK Platform 36 and Build Tools 37.0.0. Set `ANDROID_HOME` to the SDK directory and `DOWNLOADS_JAVA_HOME` to the JDK 21 directory if several JDKs are installed. The Java 8 target alone does not fix how javac numbers the generated click handlers.

Run `bash tools/build_downloads.sh --check` from the repository root before packaging. This runs the URL policy tests, builds in a temporary directory, prints both SHA-256 digests and requires a byte-for-byte match against the tracked DEX. It leaves the tracked file untouched on failure. Only use `bash tools/build_downloads.sh` without the flag to regenerate the extension intentionally.

 The Kotlin patch checks the expected class, signatures, register counts and URL read before adding its hooks.

The Android fixture is for a clean emulator with neither manager installed. It captures both targeted intents locally and checks the real missing-activity path, default behavior, repeated handoff, private profiles and reset. It does not use a real account or contact an external server.

```sh
bash tools/build_download_smoke.sh "$PWD/smoke.apk"
adb install smoke.apk
adb shell am start -W -n app.template.extension.downloads/.DownloadSmoke
adb logcat -d -s VogelkopTest AndroidRuntime
adb uninstall app.template.extension.downloads
```

## Checking installed download managers

Run the offline checks from the repository root with Python 3. The scanner
accepts an APK or an APKM with a base.apk. It reads binary manifests locally
and checks the package and version code across splits. It does not verify
the publisher, install software or access the network.

```sh
python3 tools/test_manager_apk.py
python3 tools/check_manager_apk.py /path/to/manager.apkm
```

1DM 21.0 (30271) has two exported aliases for ACTION_SEND with DEFAULT
and */*. UrlHandlerBrowser targets BrowserLauncher. UrlHandlerDownloader
targets Downloader. Either matches text/plain. A package match alone does
not establish that the downloader received the link.

On a disposable emulator with the real client installed, check the selected
component before and after completing first-run setup. Repeat for com.dv.adm.

```sh
adb shell cmd package resolve-activity --brief -a android.intent.action.SEND -t text/plain -p idm.internet.download.manager
adb shell cmd package resolve-activity --brief -a android.intent.action.SEND -t text/plain -p com.dv.adm
```

Use an unmodified production package target in the extension for these
tests. The CI receiver substitution is only for checking the sender.
For each client, on both Stable versions, use a fresh Opera profile and
two distinct public ZIP fixtures on the same origin with known checksums.

1. Choose the manager once, remember the site and press Download. Record
   whether Android asks which activity to use. Confirm that the client's
   download screen shows the intended URL and filename.
2. Complete the transfer and compare the file digest. Check for duplicate
   entries in both apps and the download directory.
3. Relaunch Opera and repeat with the other ZIP. The saved manager should
   still be selected. Confirm the second digest and a single transfer.
4. Switch back to Opera for the site. Verify a native save. Confirm a
   private tab and a URL with a query string never offer external handoff.
5. Record the client version, browser build and API level with the results.
   Treat an unexpected browser screen or a chooser as a separate outcome
   from a confirmed manager transfer.


## Real 1DM result (22 December 2026)

On Android 16, a test activity containing the exact release DEX sent two different ZIPs to 1DM 21.0. Both were saved once and their contents matched the local fixture. The per-origin preference survived a cold restart. 1DM's first-run setup did not retain the initial URL. Direct Opera integration on native ARM still needs a real-client retest, as the x86 Codespace blocked the ARM Opera builds. ADM compatibility is inferred, with no real ADM transfer tested. See [PR #10](https://github.com/maniesh-NR/Vogelkop-MorphePatches/pull/10).
