package app.moneta.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.Method

// Internal (no name): applied automatically as a dependency of Unlock Plus.
// Ported from hooman/morphe-patches (Moneta 1.2.2) to Moneta 1.4.0; the PairIP
// license check layout is unchanged between those versions and in 1.4.1.
@Suppress("unused")
val disableLicenseCheckPatch = patch(
    description = "Removes the PairIP Google Play license check that opens a Play paywall and " +
        "shuts down a re-signed install. Applied automatically with Unlock Plus so the patched " +
        "app can launch.",
) {
    compatibleWith(
        Compatibility(
            name = "Moneta",
            packageName = "currency.converter.moneta",
            appIconColor = 0x4BBA17,
            targets = listOf(
                AppTarget(version = "1.4.0", versionCode = 179178627, isExperimental = false),
                AppTarget(version = "1.4.1", versionCode = 179645989, isExperimental = false),
            ),
        ),
    )

    execute {
        val supported = mapOf("1.4.0" to "179178627", "1.4.1" to "179645989")
        if (packageMetadata.packageName != "currency.converter.moneta" ||
            supported[packageMetadata.versionName] != packageMetadata.versionCode
        ) {
            throw PatchException(
                "Disable license check supports only Moneta 1.4.0 (version code 179178627) " +
                    "and 1.4.1 (version code 179645989).",
            )
        }

        // Both Application.attachBaseContext() and LicenseContentProvider.onCreate() enter the same
        // DEX-level PairIP LicenseClient method. Moneta has no libpairipcore.so, so stopping that
        // method prevents NOT_LICENSED without a native VM bypass.
        val licenseClass = classDefByStrings(
            "com.android.vending.licensing.ILicensingService",
        ).singleOrNull {
            it.type == "Lcom/pairip/licensecheck/LicenseClient;"
        } ?: throw PatchException(
            "Moneta: PairIP LicenseClient (ILicensingService) not found uniquely.",
        )
        val mutableLicenseClass = mutableClassDefBy(licenseClass)

        fun noOp(methodName: String, predicate: (Method) -> Boolean) {
            val method = mutableLicenseClass.methods.singleOrNull {
                it.name == methodName && predicate(it)
            } ?: throw PatchException(
                "Moneta: PairIP LicenseClient.$methodName() not found uniquely. " +
                    "The license-check layout changed.",
            )
            method.addInstructions(0, "return-void")
        }

        noOp("initializeLicenseCheck") {
            it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        noOp("scheduleAppShutdown") {
            it.returnType == "V" && it.parameterTypes.isEmpty()
        }
    }
}
