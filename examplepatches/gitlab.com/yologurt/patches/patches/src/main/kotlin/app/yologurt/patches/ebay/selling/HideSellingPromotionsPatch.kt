package app.yologurt.patches.ebay.selling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.yologurt.patches.ebay.shared.Constants.COMPATIBILITY_EBAY

private const val SELL_LANDING = "Lcom/ebay/mobile/sellerhub/dashboard/selllandingpage/data/"
private const val SECTION = "${SELL_LANDING}SellLandingComponent;"

/**
 * Decides which sections the Selling tab gets. Every section is only built if this allowed it,
 * so a section it turns down is never built and the page adds no row (or gap) for it.
 */
internal object SellingSectionGateFingerprint : Fingerprint(
    definingClass = "${SELL_LANDING}SellLandingComponentGate;",
    name = "isAllowed",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(SECTION, "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

@Suppress("unused")
val hideSellingPromotionsPatch = patch(
    name = "Hide Selling tab promotions",
    description = "Removes the promotion and suggestion sections you choose from the Selling tab, without leaving gaps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EBAY)
    category("Other")

    val promotionsOption = booleanOption(
        key = "sellingPromotions",
        default = true,
        title = "Selling promotions",
        description = "The \"Selling promotions\" carousel of free listing and other offers.",
    )
    val opportunitiesOption = booleanOption(
        key = "opportunities",
        default = true,
        title = "Opportunities",
        description = "The \"Opportunities\" cards telling you to lower a price or send offers.",
    )
    val itemWorthOption = booleanOption(
        key = "itemWorth",
        default = true,
        title = "Find out what your items are worth",
        description = "The card with the \"Research products\" search box. The Research shortcut under Jump to stays.",
    )
    val highDemandOption = booleanOption(
        key = "highDemandCategories",
        default = true,
        title = "Sell items in high-demand categories",
        description = "The list of categories in high demand with \"Sell similar\" buttons.",
    )

    execute {
        val sections = buildList {
            if (promotionsOption.value == true) add("PROMOTIONS")
            if (opportunitiesOption.value == true) add("SELLER_RECOMMENDATIONS")
            if (itemWorthOption.value == true) addAll(listOf("SEARCH_INSIGHTS", "SEARCH_INSIGHTS_ACTIVE"))
            if (highDemandOption.value == true) addAll(listOf("SELL_SIMILAR_CATEGORIES", "SELL_SIMILAR_CATEGORIES_ACTIVE"))
        }
        if (sections.isEmpty()) return@execute

        val known = classDefBy(SECTION).fields.map { it.name }.toSet()
        val present = sections.filter { it in known }
        if (present.isEmpty()) throw PatchException("Could not find the Selling tab sections")

        // isAllowed(section, continuation): p1 is the section. It is null when the coroutine resumes,
        // which matches none of these and carries on as usual.
        val checks = present.joinToString("\n") {
            """
                sget-object v0, $SECTION->$it:$SECTION
                if-eq p1, v0, :patch_hide
            """
        }
        SellingSectionGateFingerprint.method.addInstructionsWithLabels(
            0,
            """
                $checks
                goto :patch_next
                :patch_hide
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
            ExternalLabel("patch_next", 0),
        )
    }
}
