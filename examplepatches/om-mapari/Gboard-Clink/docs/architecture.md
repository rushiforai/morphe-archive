# Gboard Clink architecture

The phone runs the Android extension inside the patched Gboard process. Gboard Clink on Windows discovers the phone, pairs with it, and syncs the clipboard over the local network.

## Android patch and runtime

| Directory | Responsibility |
| --- | --- |
| [`patches/`](../patches/) | Builds the Morphe bundle, checks the supported Gboard version, adds the settings entry, and hooks image inserts in Gboard's clipboard history. |
| [`extensions/clink/`](../extensions/clink/) | Builds the Android runtime included in the patch bundle. Its Java source is under `src/main/java/dev/cliplink/extension/`. |

The Android runtime separates platform code in `android/`, pairing and transport in `core/`, text and image handling in `sync/`, and reusable settings widgets in `ui/`. `ClinkSettingsActivity.java` ties these parts together in the Gboard settings screen.

## Gboard Clink on Windows

The Cargo project is in [`clink-desktop/`](../clink-desktop/). The `gboard-clink` target starts from `src/bin/gboard-clink.rs`. The console entry point is `src/bin/clink-desktop.rs`.

| Area | Main source files |
| --- | --- |
| Tray menu and pairing window | [`windows_ui.rs`](../clink-desktop/src/windows_ui.rs) and [`windows_ui/`](../clink-desktop/src/windows_ui/) |
| Clipboard integration | [`windows_clipboard.rs`](../clink-desktop/src/windows_clipboard.rs) and [`sync.rs`](../clink-desktop/src/sync.rs) |
| Discovery, QR pairing, and connection setup | [`discovery.rs`](../clink-desktop/src/discovery.rs), [`pairing.rs`](../clink-desktop/src/pairing.rs), and [`client.rs`](../clink-desktop/src/client.rs) |
| Transport and saved pairing | [`transport.rs`](../clink-desktop/src/transport.rs), [`proto.rs`](../clink-desktop/src/proto.rs), and [`store.rs`](../clink-desktop/src/store.rs) |

## macOS beta

The Apple Silicon beta uses a Swift AppKit menu bar app in [`clink-desktop/macos/`](../clink-desktop/macos/). [`src/macos.rs`](../clink-desktop/src/macos.rs) connects the menu and native pasteboard to the same pairing and sync code used on Windows. The beta syncs text and images in both directions and uses the existing Android patch.

The [macOS beta workflow](../.github/workflows/macos-beta.yml) runs the Rust tests and packaged app smoke test on an Intel runner. It cross-compiles the Apple Silicon app, checks its architecture and signature, and uploads `Gboard-Clink-macOS-arm64.zip` as a workflow artifact. The build targets macOS 13 or later and uses an ad hoc signature for testing.

On an Apple Silicon Mac with Xcode command-line tools, stable Rust, and Python 3, run `bash macos/build.sh` from `clink-desktop/`. Extract the ZIP from `target/macos-beta/arm64/` and open the app. From its clipboard icon in the menu bar, choose **Pair Phone** and scan the code from Gboard Clink on an Android phone on the same Wi-Fi. Allow local network access if macOS asks. Copy text and images in both directions, then disconnect and reconnect Wi-Fi to check that sync resumes.

## Testing and releases

Run `./gradlew :patches:buildAndroid test` from the repository root to build and test the patch. Use `./gradlew.bat` on Windows.

Run `cargo test --locked --all-targets` from `clink-desktop/` on Windows. Building `cargo build --locked --release --example interop_client` also enables the Android test that exercises the Rust desktop client against the Java phone server.

The [release workflow](../.github/workflows/release.yml) builds both components when a version tag is pushed. The version in `gradle.properties`, the version in `clink-desktop/Cargo.toml`, and the tag must match. Once both artifacts are uploaded, the workflow updates the Morphe source metadata.

Keep external checkouts, local notes, and test APKs under `references/`. Git ignores this folder, and the public build does not need it.
