package app.likith007.patches.universal

import app.likith007.patches.shared.hideMockLocationChecks
import app.morphe.patcher.patch.patch

private const val UNIVERSAL_CATEGORY = "Universal"

@Suppress("unused")
val bypassDeveloperOptionsPatch = patch(
    name = "Bypass developer options check",
    description = "Makes apps read Android's developer options setting as disabled. " +
        "Useful on devices where developer options are enabled for other reasons.",
    default = false,
) {
    category(UNIVERSAL_CATEGORY)

    execute {
        bypassSettingsReads(setOf("development_settings_enabled"), 0)
    }
}

@Suppress("unused")
val bypassAutomaticTimePatch = patch(
    name = "Bypass automatic time and time zone check",
    description = "Makes apps read automatic time and automatic time zone as enabled.",
    default = false,
) {
    category(UNIVERSAL_CATEGORY)

    execute {
        bypassSettingsReads(setOf("auto_time", "auto_time_zone"), 1)
    }
}

@Suppress("unused")
val hideMockLocationPatch = patch(
    name = "Hide mock location",
    description = "Makes app-owned Location.isFromMockProvider() and Location.isMock() checks " +
        "report a real location.",
    default = false,
) {
    category(UNIVERSAL_CATEGORY)

    execute {
        hideMockLocationChecks()
    }
}

@Suppress("unused")
val bypassDeviceChecksPatch = patch(
    name = "Bypass device checks",
    description = "Applies the universal developer options, automatic time, and mock location " +
        "bypasses in one patch.",
    default = false,
) {
    category(UNIVERSAL_CATEGORY)

    dependsOn(
        bypassDeveloperOptionsPatch,
        bypassAutomaticTimePatch,
        hideMockLocationPatch,
    )
}
