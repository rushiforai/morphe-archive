package app.dimen.patches.deresute.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val LIBIL2CPP = "lib/arm64-v8a/libil2cpp.so"

    val COMPATIBILITY_DERESUTE = Compatibility(
        name = "デレステ",
        packageName = "jp.co.bandainamcoent.BNEI0242",
        targets = listOf(
            // Relies on AArch64 instruction signature matching (tested on 11.7.0, Unity 2022.3.62f2).
            AppTarget(
                version = null,
                versionCodes = null,
                description = "Tested on 11.7.0 (Unity 2022.3.62f2).",
            ),
        ),
    )
}
