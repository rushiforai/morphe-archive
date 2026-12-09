# nicoid Re Extra Patches

Independent optional add-on for nicoid 6.49 and the upstream [nicoid Re](https://github.com/chikuwadon/nicoid-re-patches) Morphe patch source.

## ColorOS comment smoothness

On supported OPPO/OnePlus firmware (Android 16+), requests a temporary vendor 120 Hz display vote while the playback activity is resumed and the upstream comment frame rate is configured to 120 FPS. The vote is released when leaving the player. Unsupported firmware retains its original behavior. No root, ADB or extra permissions are required by the patch.

This uses an undocumented vendor interface; availability may change with OS updates. Higher rates may increase battery use. No global settings are modified.

## Installation

In Morphe Manager Expert mode, add the upstream source and the [direct JSON source](https://raw.githubusercontent.com/rikunode/nicoid-re-extra-patches/refs/heads/main/patches-bundle.json). This direct URL was verified in Morphe Manager 2.10.2; if a repository URL previously failed, edit the existing source to use this JSON URL.
Select the original nicoid 6.49 APK and enable both `nicoid Re` and `nicoid Re - ColorOS comment smoothness`.
Set comment FPS to 120 in nicoid Re. Use your existing signing configuration for an in-place update.

Discovery reference: [Force165hz-Oneplus-15-NoRoot](https://github.com/tryptz/Force165hz-Oneplus-15-NoRoot/blob/master/tool/tx-tables.md) (vendor API behavior; independent implementation).

This add-on is not affiliated with upstream. Licensed under GPL-3.0.
