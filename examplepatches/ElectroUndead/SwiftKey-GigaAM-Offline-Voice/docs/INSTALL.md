# Installing on a phone

## What you need

- An Android phone with an **arm64-v8a** CPU;
- Microsoft SwiftKey **9.13.21.4** (`main` branch) or **Microsoft SwiftKey Beta 9.13.22.5** (`beta` branch);
- Morphe Manager;
- about 300 MB of free space for one model or 600 MB for two.

## Step 1. Add the source

In Morphe Manager open:

**Sources → Add → Remote source**

Insert the URL you need (you can add both sources at once):

- **Release `9.13.21.4` (`com.touchtype.swiftkey`):**
  ```text
  https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/main/patches-bundle.json
  ```
- **Beta `9.13.22.5` (`com.touchtype.swiftkey.beta`):**
  ```text
  https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/beta/patches-bundle.json
  ```

## Step 2. Patch SwiftKey

1. Pick the original standalone APK (`SwiftKey 9.13.21.4` or `SwiftKey Beta 9.13.22.5`; `.apkm` bundles from APKMirror have to be merged first with AntiSplit-M or APKEditor).
2. Enable **Offline GigaAM v4 voice input** in the patch list.
3. Optionally enable other patches.
4. Run patching.
5. Install the new APK.

If official SwiftKey is already installed, Android may ask you to remove it before installing a build with a different signature. Sync your SwiftKey data and save your layout before removing.

## Ready-made APKs without Morphe

Ready-made builds (release, clone, beta `9.13.22.5` and both `.mpp` files) are on Yandex Disk: https://yadi.sk/d/JdJRbO2WQrChTQ

The regular `com.touchtype.swiftkey` package is signed with its own key: the official store version has to be removed, while data and downloaded models survive an update over a previous build of ours. The stock 153 MB Microsoft Whisper model is stripped automatically, and the APK stores native libraries uncompressed, so it takes ~171 MB on disk but does not unpack them into internal storage.

The clone (`com.touchtype.swiftkey.modded`) installs alongside the official SwiftKey and is in the same folder. Microsoft account sign-in does not work on the clone by design (Microsoft's server rejects the request before the password because the clone package's `redirect_uri` is not registered); on the regular package sign-in works.

x86 and x86_64 builds in the same folder are meant for emulators: they have no GigaAM libraries (arm64 only), so GigaAM offline dictation does not work in them.

## Optional patches

For source builds of 0.7.28, select **GigaAM Ukrainian** separately for Ukrainian dictation and **Keys Cafe effects** for animations. The published 0.7.27 bundle has a different catalog.

- **Custom layouts** — 29 extra layouts (including `Kirhe`, `Jazzuri`, `Kureichyk`, `Llerik`, `4-row`) plus runtime `.json`/`.zip` layout import in *SwiftKey Settings → Mod settings*;
- **Extra symbols on layouts** — «», —, –, /, …, apostrophe and other symbols on long-press on Russian and English layouts;
- **Clipboard with Mac** — clipboard sync with macOS (needs the server on the Mac);
- **Two-finger input** — Nintype-style two-finger swipe (English layout only);
- **Install alongside the original** — a clone next to the stock app (Microsoft sign-in does not work on the clone, see above).

Default selection in the 0.7.28 source catalog: Disable telemetry and tracking, Extra keyboard themes, Keep clipboard history forever, Layout Studio (visual layout editor), Legacy Arabic 123 layout, Offline GigaAM v4 voice input, Text editing panel, Theme Studio (live style.json editor), Toolbar settings.

## Step 3. Download a model

Open in SwiftKey:

**SwiftKey Settings → GigaAM Voice Input (SwiftKey)**

Then pick a model:

- **GigaAM v4 (ONNX)** — regular speech;
- **GigaAM-Dev (GGUF)** — technical terms and mixed Russian-English speech.

Tap the download button and wait for the success message. Then select the model in the top block of the settings.

## Step 4. Choose a mode

- **Streaming**: the result appears while you speak.
- **On stop**: you can pause, and the text is inserted after tapping the mic again.

For long text in Streaming mode choose **Tap only (long dictation)**. Pauses do not stop the mic; tap it again when you are done. One recording is limited to 10 minutes in both modes.

If you want to talk while holding the button, enable **Hold-to-talk dictation**.

## If the model is not downloaded yet

SwiftKey temporarily switches to its built-in voice input. That lets you use the mic before downloading GigaAM.

## English dictation

Add English to SwiftKey's languages, then select it on the dictation panel. For GGUF the service passes `en` or `ru`; the bilingual ONNX model recognises speech without a separate model switch.
