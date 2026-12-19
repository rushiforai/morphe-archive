// Adapted under GPLv3 from https://github.com/sjshb57/Morphe-Patches
package app.trespssr.patches.batteryguru.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.trespssr.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableCrashReportingPatch = patch(
    name = "Disable Crash Reporting",
    description = "Disables Firebase Crashlytics automatic collection and explicit exception reporting.",
    default = true,
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Privacy")
    execute {
        val collection = Fingerprint(
            isStatic = true,
            parameters = listOf("Z"),
            strings = listOf("firebase_crashlytics_collection_enabled"),
        ).matchAll().single().method
        collection.addInstruction(0, "const/4 p0, 0x0")

        val arbiter = Fingerprint(
            returnType = "V",
            parameters = listOf("Z"),
            strings = listOf(
                "firebase_crashlytics_collection_enabled manifest flag",
                "Crashlytics automatic data collection ",
            ),
        ).matchAllClasses(1..1).single()
        arbiter.methods.single { it.returnType == "Z" && it.parameterTypes.isEmpty() }.returnEarly(false)

        mutableClassDefBy("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;")
            .methods.single {
                it.name == "recordException" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/Throwable;")
            }.returnEarly()
    }
}
