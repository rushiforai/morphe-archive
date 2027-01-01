# Gboard Clink for Windows

Build Gboard Clink and the CLI from this folder with `cargo build --release --locked --bins`.

Open `target/release/gboard-clink.exe` and select its notification-area icon. Choose **Pair phone** to show the QR code. Sync starts after you confirm pairing on the phone, and the menu shows **Connected to** followed by the phone's name. Use **Pause sync** to stop clipboard watching, **Start sync** to resume, or **Quit** to close the app. Use **Run on startup** to open Gboard Clink when you sign in to Windows.

**Sync Screenshots** controls image sync for the paired devices. Change it from the tray while connected or from **Gboard Clink Patches** in Gboard settings. A phone running an older patch keeps its current image behavior until you update it.

## Console mode

1. Turn on **Use Clink** in **Gboard Clink Patches** in Gboard settings.
2. If the computer has no pairing, run `clink-desktop.exe pair` and open the displayed link on the phone. Confirm the computer name in the pairing prompt.
3. Run `clink-desktop.exe sync` and wait for **Connected**. Keep the console open while syncing. Press Ctrl+C to stop.
4. Test by copying fresh text or an image on one device and pasting it in an app on the other. On Android, select the test Gboard as the active keyboard and copy while the keyboard is in use. Android can limit clipboard reads when the keyboard is inactive.

The Windows CLI syncs newly copied text and images while connected. Enable **Sync Screenshots** on the phone to test images. Copy the image itself from an image editor or viewer. Copying a filename in File Explorer does not copy its pixels. The maximum encoded image size is 16 MiB.

The app skips Windows clipboard items marked private, uses the phone certificate saved at pairing, and retries the connection if the phone goes offline. When sync is running during a disconnect, it can send the latest eligible clipboard item after the connection returns.

## Live smoke test

On Windows 11 and Android 16, a fresh sample pasted correctly in each direction over Wi-Fi. Restarting the desktop CLI reused the saved pairing without changing the Windows clipboard. Restarting the phone's Clipboard Link service moved it to a new port, and the running desktop CLI rediscovered it and reconnected without pairing again.

Two generated 32×24 images also transferred successfully over the direct Wi-Fi connection. On Android, the test decoded the PNG from the Clink clipboard provider. On Windows, it read the native DIBV5 clipboard format. Both checks matched the expected dimensions and all four sample colors.
