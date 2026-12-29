package dev.materialtidal.featureflags

import java.io.File
import java.net.URLClassLoader

fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Usage: VerifyFeatureFlagsKt <extensionsTidalClassesDir>" }
    val classesDir = File(args[0])
    require(classesDir.isDirectory) { "Missing compiled extension classes dir: $classesDir" }

    val loader = URLClassLoader(arrayOf(classesDir.toURI().toURL()), object {}.javaClass.classLoader)

    val cfgCls = loader.loadClass("dev.materialtidal.extension.tidal.featureflags.FeatureFlagsConfig")
    val bridgeCls = loader.loadClass("dev.materialtidal.extension.tidal.featureflags.FeatureFlagsBridge")
    val prefsCls = loader.loadClass("dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs")

    val resetAll = prefsCls.getMethod("resetAll")
    val setBool = prefsCls.getMethod("setBoolean", Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
    resetAll.invoke(null)

    val getOverride = bridgeCls.getMethod("getBooleanOverride", String::class.java)
    val resolveDefault = bridgeCls.getMethod("resolveBooleanFlagDefault", String::class.java, Boolean::class.javaPrimitiveType)
    val shouldBlock = bridgeCls.getMethod("shouldBlockDatadogTraffic")

    // Unpatched defaults: isPatchInstalled() == false -> no overrides applied
    check(!(cfgCls.getMethod("isPatchInstalled").invoke(null) as Boolean))
    check(getOverride.invoke(null, "debug-menu") == null)
    check(getOverride.invoke(null, "android-player-float-output") == null)
    check(getOverride.invoke(null, "export-logs") == null)
    check(getOverride.invoke(null, "mobile-use-datadog") == null)
    check(resolveDefault.invoke(null, "debug-menu", false) == false)
    check(resolveDefault.invoke(null, "mobile-use-datadog", true) == true)
    check(!(shouldBlock.invoke(null) as Boolean))

    // Config defaults & live PatchSettingsPrefs overrides
    check(cfgCls.getMethod("isFloatOutputEnabled").invoke(null) as Boolean)
    check(cfgCls.getMethod("isDebugMenuEnabled").invoke(null) as Boolean)
    check(cfgCls.getMethod("isExportLogsEnabled").invoke(null) as Boolean)
    check(cfgCls.getMethod("isBlockDatadogTelemetryEnabled").invoke(null) as Boolean)

    val optFloat = prefsCls.getField("OPT_FF_FLOAT_OUTPUT").getInt(null)
    val optDebug = prefsCls.getField("OPT_FF_DEBUG_MENU").getInt(null)
    val optLogs = prefsCls.getField("OPT_FF_EXPORT_LOGS").getInt(null)
    val optDd = prefsCls.getField("OPT_FF_BLOCK_DATADOG").getInt(null)

    setBool.invoke(null, optFloat, false)
    setBool.invoke(null, optDebug, false)
    setBool.invoke(null, optLogs, false)
    setBool.invoke(null, optDd, false)

    check(!(cfgCls.getMethod("isFloatOutputEnabled").invoke(null) as Boolean))
    check(!(cfgCls.getMethod("isDebugMenuEnabled").invoke(null) as Boolean))
    check(!(cfgCls.getMethod("isExportLogsEnabled").invoke(null) as Boolean))
    check(!(cfgCls.getMethod("isBlockDatadogTelemetryEnabled").invoke(null) as Boolean))

    resetAll.invoke(null)
    check(cfgCls.getMethod("isFloatOutputEnabled").invoke(null) as Boolean)
    check(cfgCls.getMethod("isBlockDatadogTelemetryEnabled").invoke(null) as Boolean)

    println("ALL FEATURE FLAGS UNIT TESTS PASSED.")
}
