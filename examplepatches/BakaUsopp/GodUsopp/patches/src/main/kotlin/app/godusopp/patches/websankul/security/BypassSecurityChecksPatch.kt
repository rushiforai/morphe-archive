package app.godusopp.patches.websankul.security

import app.godusopp.patches.websankul.shared.Constants
import app.godusopp.patches.websankul.shared.patchMethodInClass
import app.godusopp.patches.websankul.shared.returnBooleanEarly
import app.godusopp.patches.websankul.shared.returnVoidEarly
import app.morphe.patcher.patch.patch

private const val CONFIG_HELPER = "Lcom/appx/core/helper/ConfigHelper;"
private const val MAIN_ACTIVITY = "Lcom/appx/core/activity/MainActivity;"
private const val SPLASH_ACTIVITY = "Lcom/appx/core/activity/SplashActivity;"
private const val ROOT_CHECKER = "Lcom/appx/core/security/RootChecker;"
private const val ROOT_UTIL = "Lcom/appx/core/security/RootUtil;"
private const val EMULATOR_DETECTOR = "Lcom/appx/core/security/EmulatorDetector;"
private const val SECURITY_UTILS = "Lcom/appx/core/utils/SecurityUtils;"

/**
 * Bypasses root, emulator, and HTTP proxy checks that block rooted devices or VPN/ad-block setups.
 */
@Suppress("unused")
val bypassSecurityChecksPatch = patch(
    name = "Bypass root, emulator, and proxy checks",
    description = "Disables root, emulator, and proxy detection checks in WebSankul.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_WEBSANKUL)

    execute {
        patchMethodInClass(CONFIG_HELPER, "getEmulatorSecurity", emptyList(), "Z") {
            it.returnBooleanEarly(false)
        }

        listOf(SPLASH_ACTIVITY, MAIN_ACTIVITY).forEach { activity ->
            patchMethodInClass(activity, "checkRootEmulator", emptyList(), "V") {
                it.returnVoidEarly()
            }
            patchMethodInClass(activity, "checkProxy", listOf("Landroid/app/Activity;"), "Z") {
                it.returnBooleanEarly(false)
            }
        }

        patchMethodInClass(ROOT_CHECKER, "isRooted", listOf("Landroid/content/Context;"), "Z") {
            it.returnBooleanEarly(false)
        }
        patchMethodInClass(ROOT_UTIL, "detectFullRoot", listOf("Landroid/content/Context;"), "Z") {
            it.returnBooleanEarly(false)
        }
        patchMethodInClass(EMULATOR_DETECTOR, "isEmulator", listOf("Landroid/content/Context;"), "Z") {
            it.returnBooleanEarly(false)
        }
        patchMethodInClass(EMULATOR_DETECTOR, "isEmulator", emptyList(), "Z") {
            it.returnBooleanEarly(false)
        }
        patchMethodInClass(SECURITY_UTILS, "isDeviceRooted", emptyList(), "Z") {
            it.returnBooleanEarly(false)
        }
        patchMethodInClass(SECURITY_UTILS, "isRooted", emptyList(), "Z") {
            it.returnBooleanEarly(false)
        }
    }
}
