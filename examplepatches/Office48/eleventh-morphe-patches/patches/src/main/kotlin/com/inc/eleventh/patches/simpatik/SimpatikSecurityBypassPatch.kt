package com.inc.eleventh.patches.simpatik

// import app.morphe.patcher.extensions.InstructionExtensions.returnEarly
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import com.inc.eleventh.patches.shared.Constants

// Tiga class dengan pengecekan keamanan yang sama namanya.
// SplashScreenActivity & PresensiActivity & MainActivity masing-masing
// punya 6–7 method Z tanpa parameter.
private val TARGET_CLASSES = listOf(
    "Lid/rafly/simpatikmobile/Activity/SplashScreenActivity;",
    "Lid/rafly/simpatikmobile/Activity/PresensiActivity;",
    "Lid/rafly/simpatikmobile/Activity/MainActivity;"
)

private val SECURITY_CHECKS = listOf(
    // "isAutoTimeEnabled",
    "isDeveloperOptionsEnabled",
    "isDeviceRooted",
    "isEmulator",
    "isForbiddenAppInstalled",
    "isRunningInCloneApp",
    "isMockLocationAppOpsEnabled"
)

val simpatikSplashSecurityBypassPatch = bytecodePatch(
    name = "Security Bypass",
    description = "Paksa pengecekan keamanan di SplashScreenActivity, " +
        "PresensiActivity, dan MainActivity mengembalikan false: " +
        "auto time, developer options, root, emulator, forbidden app, " +
        "clone app, mock location.",
    default = false
) {
    compatibleWith(Constants.COMPATIBILITY_SIMPATIK)

    execute {
        runCatching {
            var totalHooked = 0

            TARGET_CLASSES.forEach { classDescriptor ->
                runCatching {
                    val clazz = mutableClassDefBy(classDescriptor)
                    val shortName = classDescriptor.substringAfterLast('/')

                    SECURITY_CHECKS.forEach { methodName ->
                        val method = clazz.methods.firstOrNull {
                            it.name == methodName &&
                                it.returnType == "Z" &&
                                it.parameterTypes.isEmpty()
                        }
                        if (method == null) return@forEach
                        method.returnEarly(false)
                        totalHooked++
                        println("[SecurityBypass] $shortName::$methodName()Z → false")
                    }
                }.onFailure { e ->
                    println(
                        "[SecurityBypass] GAGAL proses $classDescriptor: " +
                            "${e::class.simpleName}: ${e.message}"
                    )
                }
            }

            println("[SecurityBypass] Total hook: $totalHooked")
        }.onFailure { e ->
            println("[SecurityBypass] GAGAL: ${e::class.simpleName}: ${e.message}")
        }
    }
}