package app.badfella.patches.ticktick.shared

import app.morphe.patcher.patch.resourcePatch

internal val tickTickNativeLibrariesPatch = resourcePatch {
    execute {
        check(listApkEntries("lib/").any { it.endsWith("/libmmkv.so") }) {
            "TickTick is missing libmmkv.so and cannot start. Select the complete stock APKM/XAPK/APKS " +
                "including its native-library split, or a full APK; do not select an extracted base APK."
        }
    }
}
