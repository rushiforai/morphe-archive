package app.crimera.patches.newx.misc.dailylimit

import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.extension.newXInitHook
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSingleChoice
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.choice
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register

@Suppress("unused")
val dailyTimeLimitPatch =
    patch(
        name = "NewX: Daily time limit",
        description = "Adds an optional reminder after a chosen amount of time in X each day.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch)

        newXSingleChoice(
            id = "newx.advanced.daily_limit",
            category = Categories.ADVANCED,
            strings = settingStrings("piko_newx_daily_limit_title", summary = "piko_newx_daily_limit_summary"),
            order = 50,
            defaultValue = "off",
            options = listOf("off", "15", "30", "60", "120").map { choice(it, "piko_newx_daily_limit_$it") },
        )

        execute {
            val onCreate = newXInitHook.fingerprint.method
            onCreate.insertHook(0, relocateBranchTargets = false) {
                invokeStatic(
                    methodReference("$EXTENSION_PACKAGE/misc/DailyTimeLimit;->install(Landroid/content/Context;)V"),
                    onCreate.p0Register,
                )
            }
        }
    }
