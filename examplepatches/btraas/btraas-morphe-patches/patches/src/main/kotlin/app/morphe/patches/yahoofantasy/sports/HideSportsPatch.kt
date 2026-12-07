package app.morphe.patches.yahoofantasy.sports

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patches.yahoofantasy.misc.settings.settingsPatch
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Classes of the Scores, News and Games tabs and the home news carousel. The app is minified,
// so these names belong to the version this patch supports (see COMPATIBILITY_YAHOO_FANTASY).
private const val SCORES_BUILDER = "Lcom/yahoo/mobile/client/android/fantasyfootball/globalnav/scores/builder/scores/c;"
private const val NEWS_SECTION = "Lcom/yahoo/mobile/client/android/fantasyfootball/globalnav/news/models/NewsSection;"
private const val GAMES_UPCOMING_SECTION = "Lcom/yahoo/sports/mobile/games/ui/tab/f;"
private const val GAMES_YOUR_SECTION = "Lcom/yahoo/sports/mobile/games/ui/tab/o;"
private const val GAMES_HERO_SECTION = "Lcom/yahoo/sports/mobile/games/ui/tab/h;"
private const val HOME_NEWS_CAROUSEL = "Lcom/yahoo/mobile/client/android/fantasyfootball/globalnav/dashboard/m\$m;"

private const val EXTENSION_CLASS = "Lapp/morphe/extension/yahoofantasy/patches/HideSportsPatch;"

/** The home screen's "Play Now" item: its available and upcoming games. Found by its toString. */
internal object MoreGamesToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("MoreGames(availableGames=", StringComparisonType.CONTAINS)),
)

/** The home screen's sport tabs state: tabs and the selected tab. Found by its toString. */
internal object HomeTabsStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("GlobalDashboardHod(tabs=", StringComparisonType.CONTAINS)),
)

/**
 * The check that decides if a push notification is dropped instead of shown: (notification, message)
 * returns true when it is dropped. Found by its reason text.
 */
internal object NotificationDroppedFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(string("Notification blocked for Sendbird and app is foregrounded")),
)

@Suppress("unused")
val hideSportsPatch = bytecodePatch(
    name = "Hide sports",
    description = "Adds switches to hide a sport from the app.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(settingsPatch)

    execute {
        // The games of the "Play Now" section: both lists are mutable, so they are filtered in place.
        val gamesClass = MoreGamesToStringFingerprint.originalClassDef.type
        val gamesConstructor = mutableClassDefBy(gamesClass).methods.first { it.name == "<init>" }
        check(gamesConstructor.parameterTypes.map(CharSequence::toString) ==
            listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;")) { "Unexpected Play Now constructor" }
        gamesConstructor.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->filterGames(Ljava/util/List;)V
                invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->filterGames(Ljava/util/List;)V
            """
        )

        // The sport tabs of the home screen.
        val stateClass = HomeTabsStateToStringFingerprint.originalClassDef.type
        val constructor = mutableClassDefBy(stateClass).methods.first { it.name == "<init>" }
        check(constructor.parameterTypes.first().toString() == "Ljava/util/List;") {
            "Unexpected home tabs state constructor"
        }
        constructor.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->filterTabs(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """
        )

        // Scores tab: the games of all sports. The builder's methods return the list made by its
        // method "g"; the games of hidden sports are removed from each result.
        mutableClassDefBy(SCORES_BUILDER).methods.forEach { method ->
                method.instructions.withIndex().toList().reversed().forEach { (index, instruction) ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    if (reference?.definingClass != SCORES_BUILDER || reference.name != "g") return@forEach
                    val moveResult = method.getInstruction(index + 1)
                    check(moveResult.opcode == Opcode.MOVE_RESULT_OBJECT) { "Unexpected Scores builder call" }
                    val register = (moveResult as OneRegisterInstruction).registerA
                    method.addInstructions(
                        index + 2,
                        """
                            invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->filterPersistentList(Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$register
                            check-cast v$register, Lkotlinx/collections/immutable/e;
                        """
                    )
                }
            }

        // News tab: the items of each section.
        mutableClassDefBy(NEWS_SECTION).methods
            .filter { it.parameters.isEmpty() && it.returnType == "Ljava/util/List;" && !it.name.startsWith("<") }
            .forEach { method ->
                val returnIndex = method.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                val register = (method.getInstruction(returnIndex) as OneRegisterInstruction).registerA
                method.addInstructions(
                    returnIndex,
                    """
                        invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->filterNews(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$register
                    """
                )
            }

        // Games tab: the games of the sections "Play Now" and "Your games" (mutable lists) ...
        listOf(GAMES_UPCOMING_SECTION, GAMES_YOUR_SECTION).forEach { type ->
            val sectionConstructor = mutableClassDefBy(type).methods.first { it.name == "<init>" }
            check(sectionConstructor.parameterTypes.getOrNull(1)?.toString() == "Ljava/util/ArrayList;") {
                "Unexpected Games section constructor"
            }
            sectionConstructor.addInstructions(
                0,
                "invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->filterGameSection(Ljava/util/List;)V"
            )
        }
        // ... and the banners at the top.
        mutableClassDefBy(GAMES_HERO_SECTION).methods.first { it.name == "<init>" }.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->filterBanners(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
                invoke-static/range { p1 .. p1 }, Lkotlinx/collections/immutable/a;->e(Ljava/lang/Iterable;)Lkotlinx/collections/immutable/e;
                move-result-object p1
            """
        )

        // Home screen: the articles of the "Top Fantasy News" carousel.
        mutableClassDefBy(HOME_NEWS_CAROUSEL).methods.first { it.name == "<init>" }.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $EXTENSION_CLASS->filterPersistentList(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p2
                check-cast p2, Lkotlinx/collections/immutable/e;
            """
        )

        // Push notifications: drop the ones about a hidden sport.
        NotificationDroppedFingerprint.method.apply {
            check(implementation!!.registerCount - parameterTypes.size - 1 >= 1) {
                "No free register in the notification check"
            }
        }.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->hideNotification(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :show
                const/4 v0, 0x1
                return v0
                :show
                nop
            """
        )

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
