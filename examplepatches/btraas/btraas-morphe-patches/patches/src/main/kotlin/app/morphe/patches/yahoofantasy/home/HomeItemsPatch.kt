package app.morphe.patches.yahoofantasy.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.StringComparisonType
import app.morphe.patches.yahoofantasy.misc.settings.settingsPatch
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import app.morphe.util.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS = "Lapp/morphe/extension/yahoofantasy/patches/HomeItemsPatch;"

/**
 * The home screen's result of building its list of items: a mutable list that the screen then
 * shows. Found by its toString, whose text names it.
 */
internal object HomeItemsResultToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("BuildItemsResult(items=", StringComparisonType.CONTAINS)),
)

/**
 * The profile picture and coin balance at the top of the screen. The balance opens the shop.
 * Found by its toString.
 */
internal object ProfileCoinPillToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("ProfileCoinPillHod(avatarHod=", StringComparisonType.CONTAINS)),
)

@Suppress("unused")
val homeItemsPatch = bytecodePatch(
    name = "Customize home screen",
    description = "Adds switches to hide parts of the home screen, such as " +
        "the promo banners and the shop button.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(settingsPatch)

    execute {
        val resultClass = HomeItemsResultToStringFingerprint.originalClassDef.type
        val constructor = mutableClassDefBy(resultClass).methods.first { it.name == "<init>" }
        check(constructor.parameterTypes.first().toString() == "Ljava/util/ArrayList;") {
            "Unexpected home items result constructor"
        }

        // Filter the list as the result is built, before the screen gets it.
        constructor.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->filterItems(Ljava/util/List;)V"
        )

        // The coin balance next to the profile picture: the second constructor parameter.
        val pillClass = ProfileCoinPillToStringFingerprint.originalClassDef.type
        val pillConstructor = mutableClassDefBy(pillClass).methods.single { it.name == "<init>" }
        check(pillConstructor.parameterTypes.getOrNull(1)?.toString() == "Ljava/lang/String;") {
            "Unexpected profile coin pill constructor"
        }
        pillConstructor.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->coinBalance(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p2
            """
        )

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
