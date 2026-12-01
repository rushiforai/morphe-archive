package app.morphe.patches.twitter

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.compatibility.Constants.TWITTER

// Variable .ttf is written to the .otf path so resources.arsc doesn't need patching
private const val REGULAR_FONT = "res/font/chirp_regular_400.otf"
private const val VARIABLE_FONT = "furifont/FurifontSansVF.ttf"

private val ALIASED_FONTS = listOf(
    Triple("res/font/chirp_light_300.otf", "res/font/chirp_light_300.xml", 300),
    Triple("res/font/chirp_medium_500.otf", "res/font/chirp_medium_500.xml", 500),
    Triple("res/font/chirp_bold_700.otf", "res/font/chirp_bold_700.xml", 700),
    Triple("res/font/chirp_heavy_800.otf", "res/font/chirp_heavy_800.xml", 800),
)

private const val TEXT_LAYOUT_CLASS = "Landroidx/compose/ui/text/android/q;"
private const val FURIGANA_HELPER_CLASS = "Lapp/morphe/extension/twitter/FuriganaHelper;"
private const val FONT_HELPER_CLASS = "Lorg/apache/thrift/scheme/b;"

private fun fontAlias(weight: Int) = """
    <?xml version="1.0" encoding="utf-8"?>
    <font-family xmlns:android="http://schemas.android.com/apk/res/android">
        <font
            android:font="@font/chirp_regular_400"
            android:fontStyle="normal"
            android:fontWeight="$weight" />
    </font-family>
""".trimIndent()

private object FurifontResources

private fun bundledFont(path: String): ByteArray =
    FurifontResources::class.java
        .getResourceAsStream("/$path")
        ?.use { it.readBytes() }
        ?: throw PatchException("Bundled Furifont not found at /$path")

@Suppress("unused")
val furifontPatch = patch(
    name = "Furifont furigana",
    description = "Replace all fonts with Furifont for automatic furigana. Note: this most likely breaks some Korean text due to a workaround",
    default = true,
) {
    compatibleWith(TWITTER)

    extendWith("extensions/twitter/furiganahelper.mpe")

    execute {
        val regular = resourceFile(REGULAR_FONT)
        if (!regular.exists()) {
            throw PatchException("APK has no $REGULAR_FONT to replace")
        }
        regular.writeBytes(bundledFont(VARIABLE_FONT))

        ALIASED_FONTS.forEach { (otfPath, xmlPath, weight) ->
            if (!resourceFile(otfPath).exists()) {
                throw PatchException("APK has no $otfPath to alias")
            }
            deleteResource(otfPath)
            resourceFile(xmlPath, false).writeText(fontAlias(weight))
        }

        val fontHelper = mutableClassDefBy(FONT_HELPER_CLASS)
        val resourceFontFactory = fontHelper.methods.firstOrNull { method ->
            method.name == "g" &&
                    method.parameterTypes == listOf(
                "I",
                "Landroidx/compose/ui/text/font/s;",
                "I",
            )
        } ?: throw PatchException("ResourceFont helper g(I, FontWeight, I) not found in $FONT_HELPER_CLASS")

        resourceFontFactory.removeInstructions(4, 4)
        resourceFontFactory.addInstructions(
            4,
            """
                new-instance v0, Landroidx/compose/ui/text/font/r;
                iget v1, v3, Landroidx/compose/ui/text/font/s;->a:I
                invoke-static {v1}, Landroidx/compose/ui/util/b;->T(I)Landroidx/compose/ui/text/font/q;
                move-result-object v1
                filled-new-array {v1}, [Landroidx/compose/ui/text/font/q;
                move-result-object v1
                invoke-direct {v0, v1}, Landroidx/compose/ui/text/font/r;-><init>([Landroidx/compose/ui/text/font/q;)V
            """,
        )

        val textLayout = mutableClassDefBy(TEXT_LAYOUT_CLASS)
        val constructor = textLayout.methods.firstOrNull { method ->
            method.name == "<init>" &&
                    method.parameterTypes.firstOrNull() == "Ljava/lang/CharSequence;"
        } ?: throw PatchException("TextLayout constructor not found in $TEXT_LAYOUT_CLASS")

        constructor.addInstructions(
            0,
            """
                move-object/from16 v0, v23
                move-object/from16 v1, v25
                invoke-static {v0, v1}, $FURIGANA_HELPER_CLASS->map(Ljava/lang/CharSequence;Landroid/text/TextPaint;)Ljava/lang/CharSequence;
                move-result-object v0
                move-object/from16 v23, v0
            """,
        )
    }
}