package dev.materialtidal.widget

import java.io.File
import java.net.URLClassLoader

fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Usage: VerifyExpressiveWidgetKt <extensionsTidalClassesDir>" }
    val classesDir = File(args[0])
    require(classesDir.isDirectory) { "Missing compiled extension classes dir: $classesDir" }

    val loader = URLClassLoader(arrayOf(classesDir.toURI().toURL()), object {}.javaClass.classLoader)

    testResolveTiers(loader)
    testSafeBitmapBounds(loader)
    testCoverUrlResolution(loader)
    testWidgetConfigOverrides(loader)

    println("ALL EXPRESSIVE WIDGET UNIT TESTS PASSED.")
}

private fun testResolveTiers(loader: ClassLoader) {
    val solverCls = loader.loadClass("dev.materialtidal.extension.tidal.widget.ExpressiveWidgetLayoutSolver")
    val familyCls = loader.loadClass("dev.materialtidal.extension.tidal.widget.ExpressiveWidgetLayoutSolver\$WidgetFamily")
    val resolveMethod = solverCls.getMethod(
        "resolveTier",
        familyCls,
        Int::class.javaPrimitiveType,
        Int::class.javaPrimitiveType,
    )

    fun fam(name: String): Any = familyCls.getField(name).get(null)
    fun tierName(family: String, w: Int, h: Int): String =
        (resolveMethod.invoke(null, fam(family), w, h) as Enum<*>).name

    // Pill family scales horizontally and vertically
    check(tierName("PILL", 130, 56) == "PILL_COMPACT")
    check(tierName("PILL", 240, 64) == "PILL_STANDARD")
    check(tierName("PILL", 330, 64) == "PILL_WIDE")
    check(tierName("PILL", 280, 140) == "CARD_MEDIUM")

    // Card family collapses to pill at 1 row and expands to large showcase at 3+ rows
    check(tierName("CARD", 150, 60) == "PILL_COMPACT")
    check(tierName("CARD", 240, 60) == "PILL_STANDARD")
    check(tierName("CARD", 320, 60) == "PILL_WIDE")
    check(tierName("CARD", 300, 140) == "CARD_MEDIUM")
    check(tierName("CARD", 320, 220) == "CARD_LARGE")

    // Cover Art family
    check(tierName("ART", 140, 140) == "ART_SQUARE")
    check(tierName("ART", 260, 140) == "ART_WIDE")
    check(tierName("ART", 320, 240) == "ART_WIDE")

    // Split Pill family
    check(tierName("SPLIT", 280, 64) == "SPLIT_COMPACT")
    check(tierName("SPLIT", 300, 150) == "SPLIT_CARD")
}

private fun testSafeBitmapBounds(loader: ClassLoader) {
    val solverCls = loader.loadClass("dev.materialtidal.extension.tidal.widget.ExpressiveWidgetLayoutSolver")
    val computeMethod = solverCls.getMethod(
        "computeSafeBitmapPx",
        Int::class.javaPrimitiveType,
        Int::class.javaPrimitiveType,
        Float::class.javaPrimitiveType,
    )

    val sizes = listOf(
        Triple(160, 64, 3.0f),
        Triple(360, 74, 3.5f),
        Triple(320, 240, 4.0f),
        Triple(400, 320, 4.0f),
    )
    for ((w, h, d) in sizes) {
        val px = computeMethod.invoke(null, w, h, d) as IntArray
        check(px.size == 2)
        check(px[0] >= 32 && px[1] >= 32) { "Bitmap too small: ${px[0]}x${px[1]}" }
        check(px[0] <= 560 && px[1] <= 560) { "Bitmap side exceeded 560px: ${px[0]}x${px[1]}" }
        check(px[0].toLong() * px[1].toLong() <= 260_000L) { "Bitmap pixel count exceeded 260k: ${px[0]}x${px[1]}" }
    }
}

private fun testCoverUrlResolution(loader: ClassLoader) {
    val solverCls = loader.loadClass("dev.materialtidal.extension.tidal.widget.ExpressiveWidgetLayoutSolver")
    val resolveUrl = solverCls.getMethod("resolveTidalCoverUrl", String::class.java)

    check(resolveUrl.invoke(null, null) == null)
    check(resolveUrl.invoke(null, "   ") == null)
    check(
        resolveUrl.invoke(null, "a1b2c3d4-e5f6-7890-abcd-ef1234567890") ==
            "https://resources.tidal.com/images/a1b2c3d4/e5f6/7890/abcd/ef1234567890/640x640.jpg",
    )
    check(resolveUrl.invoke(null, "https://example.com/art.jpg") == "https://example.com/art.jpg")
}

private fun testWidgetConfigOverrides(loader: ClassLoader) {
    val prefsCls = loader.loadClass("dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs")
    val cfgCls = loader.loadClass("dev.materialtidal.extension.tidal.theme.MaterialYouConfig")

    val resetAll = prefsCls.getMethod("resetAll")
    resetAll.invoke(null)

    check(!(cfgCls.getMethod("isExpressiveWidgetPatchInstalled").invoke(null) as Boolean))
    check((cfgCls.getMethod("getWidgetColorStyle").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getWidgetCornerStyle").invoke(null) as Int) == 0)
    check(cfgCls.getMethod("isWidgetShowFavorite").invoke(null) as Boolean)

    val setInt = prefsCls.getMethod("setInt", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
    val setBool = prefsCls.getMethod("setBoolean", Int::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
    val optColor = prefsCls.getField("OPT_WIDGET_COLOR_STYLE").getInt(null)
    val optCorner = prefsCls.getField("OPT_WIDGET_CORNER_STYLE").getInt(null)
    val optFav = prefsCls.getField("OPT_WIDGET_SHOW_FAVORITE").getInt(null)

    setInt.invoke(null, optColor, 2)
    setInt.invoke(null, optCorner, 1)
    setBool.invoke(null, optFav, false)

    check((cfgCls.getMethod("getWidgetColorStyle").invoke(null) as Int) == 2)
    check((cfgCls.getMethod("getWidgetCornerStyle").invoke(null) as Int) == 1)
    check(!(cfgCls.getMethod("isWidgetShowFavorite").invoke(null) as Boolean))

    resetAll.invoke(null)
    check((cfgCls.getMethod("getWidgetColorStyle").invoke(null) as Int) == 0)
    check((cfgCls.getMethod("getWidgetCornerStyle").invoke(null) as Int) == 0)
    check(cfgCls.getMethod("isWidgetShowFavorite").invoke(null) as Boolean)
}
