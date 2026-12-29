package ajstrick81.morphe.patches.primevideo.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    private const val PACKAGE_NAME = "com.amazon.amazonvideo.livingroom"
    private const val VERSION_6_23 = "6.23.23+v15.5.0.70-armv7a"
    private const val VERSION_6_24 = "6.24.5+v16.0.0.231-allAbis"
    private const val VERSION_6_24_8 = "6.24.8+v16.0.0.361-allAbis"
    private const val VERSION_6_24_15 = "6.24.15+v16.0.1.422-allAbis"

    private val TARGET_6_23 = AppTarget(
        version = VERSION_6_23,
        description = "Special thanks to the original author ajstrick81 for the baseline implementation of these patches.",
    )

    private val TARGET_6_24 = AppTarget(
        version = VERSION_6_24,
    )

    private val TARGET_6_24_8 = AppTarget(
        version = VERSION_6_24_8,
    )

    private val TARGET_6_24_15 = AppTarget(
        version = VERSION_6_24_15,
    )

    val COMPATIBILITY_6_23 = Compatibility(
        name = "Prime Video Android TV",
        packageName = PACKAGE_NAME,
        formFactor = FormFactor.TV,
        appIconColor = 0x177BCE,
        targets = listOf(TARGET_6_23),
    )

    val COMPATIBILITY_6_24 = Compatibility(
        name = "Prime Video Android TV",
        packageName = PACKAGE_NAME,
        formFactor = FormFactor.TV,
        appIconColor = 0x177BCE,
        targets = listOf(TARGET_6_24_15, TARGET_6_24_8, TARGET_6_24),
    )

    val COMPATIBILITY = Compatibility(
        name = "Prime Video Android TV",
        packageName = PACKAGE_NAME,
        formFactor = FormFactor.TV,
        appIconColor = 0x177BCE,
        targets = listOf(TARGET_6_24_15, TARGET_6_24_8, TARGET_6_24, TARGET_6_23),
    )
}
