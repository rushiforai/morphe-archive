# YI Home Patches v0.2.2

This maintenance release improves SD recording navigation, Picture-in-Picture, Dark Mode and the organization of native app settings.

## Morphe Settings

- The original **App Settings** section retains the stock settings in their original order.
- Patch-provided options now appear in a separate **Morphe Settings** section below the stock settings. The screen scrolls to accommodate all available options.
- Only controls from installed, supported and initialized patches are shown. Existing preferences are preserved, and patch selection remains independent.

## SD card playback

- New **Fix SD card playback seeking** patch and persistent switch, enabled by default. It preserves the requested recording timestamp, checks newly received playback frames and can retry a mismatched seek through the original player within a bounded time. It covers stale video while waiting for the selected recording.
- Faster and smoother **Auto-play SD card recordings** transitions, with a consistent native-style loading screen and portrait camera header. Autoplay remains off by default.
- Autoplay and the seek fix can be enabled or disabled independently. With autoplay disabled, the original View on SD Card step and Delete action remain available. Native cloud playback and unsupported or unavailable SD actions retain their original fallback.
- The seek fix improves recovery from delayed or incorrect recorded frames; it does not guarantee frame-accurate seeking on every camera or recording.

## Picture-in-Picture

- Improved the transition between PiP and the full player so the playback-controls shade and central Pause icon do not remain visible after expansion.

## Dark Mode

- Improved subscription notice outlines, unselected motion badges, microphone button shadows, and Cloud / SD Card selected-state contrast while retaining native control shapes and Light Mode colors.

## Compatibility and patch collection

- Retains support for YI Home **7.0.4_20261208034542 (461)** and **7.0.5_20261223112652 (462)**. Exact compatibility checks remain enabled.
- 16 patches: 12 enabled by default and 4 optional. Default video quality remains dependent on Video quality selection. Camera, firmware and service limitations still apply.
- Based on the maintainer's device-tested dev.10 source; this is not exhaustive regression coverage of every supported build or device.

## Upgrading

Update the existing YI Home Patches source in Morphe Manager, select an original compatible APK or complete split APK set and patch with your preferred options. Keep **Clone app** enabled for side-by-side installation. After installation, look for the patch-provided controls in **Account → App Settings → Morphe Settings**.

[Compare with v0.2.1](https://github.com/prat89/Yi-Home-Patches/compare/v0.2.1...v0.2.2)
