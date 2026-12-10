package app.template.patches.carscanner

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val CAR_SCANNER_COMPATIBILITY = Compatibility(
    name = "Car Scanner",
    packageName = "com.ovz.carscanner",
    targets = listOf(
        AppTarget(version = "2.1.50"),
        AppTarget(version = "2.2.52"),
    ),
)

/** 2.2.52 is arm64 assembly-store; handled by the managed transform in CarScannerPremium252Patch. */
internal val CAR_SCANNER_252_COMPATIBILITY = Compatibility(
    name = "Car Scanner",
    packageName = "com.ovz.carscanner",
    targets = listOf(AppTarget(version = "2.2.52")),
)
