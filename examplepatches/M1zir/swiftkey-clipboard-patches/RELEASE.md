# SwiftKey Clipboard Patches v0.5.0

Adds **Keep pinned clipboard items at top** for **SwiftKey 9.13.19.3**.
Enable it in Morphe to keep pinned clips above new copies. Pinning moves a clip
to the top. Unpinning moves it to the start of the regular list. You can reorder
clips within each group, and existing pins are grouped when the clipboard loads.

The patch is off by default. You can enable it independently of **Keep clipboard
history forever**. The bundle also includes the Arabic legacy layout, Mac
clipboard sync, toolbar customization, and the two privacy patches.

## Install

Refresh the source in Morphe with pre-releases enabled, or import the MPP from
this release. Apply your chosen patches to an original SwiftKey 9.13.19.3 APK.
Use the same signing key as your previous Morphe build for an in-place update.

[Add the source to Morphe](https://morphe.software/add-source?github=M1zir/swiftkey-clipboard-patches)

## Verification

The standalone patch and the build with all seven patches both applied to
Microsoft’s ARM64 APK. Generated code checks covered grouping, placement of new
copies, unpinning, and drag boundaries. Testing on a phone is still pending.

Maintained by M1zir. GPL-3.0 with upstream credits in THIRD_PARTY_NOTICES.md.
