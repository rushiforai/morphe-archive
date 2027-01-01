<p align="center">
  <img src="docs/images/logo.png" alt="Gboard Clink logo" width="84" />
</p>

<h1 align="center">Gboard Clink</h1>

<p align="center">
  Copy on Android, paste on Windows or macOS, and vice versa.<br />
  Everything stays on your local network.
</p>

<p align="center">
  <strong><a href="https://morphe.software/add-source?github=om-mapari/Gboard-Clink">Add to Morphe</a></strong>
  &nbsp;·&nbsp;
  <a href="https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-Windows-x64.exe">Windows x64</a>
  &nbsp;·&nbsp;
  <a href="https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-macOS-arm64.zip">macOS · Apple silicon</a>
</p>

## What it does

- Syncs text and links both ways. Turn on **Sync Screenshots** to sync copied images and recent Gboard screenshots too.
- Pairs with a QR code or a pairing link, finds your phone on the network, and reconnects automatically when it comes back online.
- Runs in the Windows system tray or macOS menu bar. The sync engine is written in Rust and uses around **2 MB of RAM** in the background on my Windows laptop.
- Works alongside **Gboard Patches (GboardWu)** and **Gboard Rambler Enhancements**.

## Demo

Android to Windows · 2:19

https://github.com/user-attachments/assets/1c438d39-9958-4488-ad91-bda24a5b939d

## How it works

```mermaid
flowchart LR
    subgraph Local["Local network"]
        direction LR
        Phone["Gboard on Android"]
        Computer["Gboard Clink on Windows or macOS"]

        Computer -- "Find and pair" --> Phone
        Phone <-->|Clipboard sync over TLS 1.3| Computer
    end
```

- Your computer finds your phone with mDNS, so you don’t have to enter its IP address.
- Pairing saves each device’s certificate fingerprint. After that, clipboard text and images travel over **mutual TLS 1.3** between the paired devices.
- The connection stays on your Wi-Fi or LAN. It needs no account, cloud server, or internet relay.

<details>
<summary>Pairing and privacy details</summary>

- Android advertises `_clink._tcp.local.` using DNS-SD. The desktop sync engine can also look for the phone on the local subnet if discovery fails.
- The expiring QR code is used to exchange HMAC-SHA256 proofs bound to both devices’ ECDSA P-256 certificates. Each device pins the other’s SHA-256 certificate fingerprint.
- Android skips clips marked `IS_SENSITIVE`. Windows skips private and cloud-excluded clips and marks received clips so Windows Cloud Clipboard won’t upload them.

</details>

## Screenshots

<p align="center">
  <img src="docs/images/phone-settings.png" alt="Gboard Clink settings on Android, showing clipboard sync and pairing options" width="300" />
</p>

## Setup

1. **On Android**, install Morphe Manager and tap [Add to Morphe](https://morphe.software/add-source?github=om-mapari/Gboard-Clink). Select Gboard `18.8.3.1022711984-release-arm64-v8a`, enable **Clink Clipboard Sync**, and install the patched Gboard.
2. **On your computer**, download Gboard Clink for your platform.
   - **Windows x64** · Run the [EXE](https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-Windows-x64.exe). Look for Gboard Clink in the system tray.
   - **macOS 13+ on Apple silicon** · Extract the [ZIP](https://github.com/om-mapari/Gboard-Clink/releases/latest/download/Gboard-Clink-macOS-arm64.zip) and open Gboard Clink. Look for it in the menu bar.
3. **Pair your devices** on the same network. Select **Pair phone** on your computer. On Android, go to **Gboard Settings → Gboard Clink Patches**, turn on **Use Clink**, then tap **Scan QR code** and confirm pairing.

## Why I built it

- I used KDE Connect, but sometimes I had to reopen the Windows app to reconnect. On Android I still had to tap **Send clipboard** when I wanted to send something to my PC.
- Phone Link synced both ways and I used it for a while. It sat at around **500 MB of RAM** on my laptop, and I barely used its other features.
- A few other apps needed me to share text manually because Android limits background clipboard access. Gboard already had clipboard access, so I built the sync into Gboard.

## Contributing and license

- If you try it, I’d love to hear how it went. [Share feedback or report an issue](https://github.com/om-mapari/Gboard-Clink/issues).
- [Architecture and development guide](docs/architecture.md)
- Android patches and extension under [GPL-3.0](LICENSE)
- Windows and macOS code under [MIT](clink-desktop/LICENSE)
