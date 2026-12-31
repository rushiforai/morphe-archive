package app.jc3901.patches.expedia.home

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.filterBooleanReturns
import app.jc3901.patches.expedia.shared.homeCardsPatch
import app.jc3901.patches.expedia.shared.methodsOf
import app.jc3901.patches.expedia.shared.returnEarlyIfOn
import app.morphe.patcher.patch.bytecodePatch

/** The switch keeps its old key, so a choice made in Patch settings carries over. */
private const val KEY = "hide_ai_banner"

private const val PRODUCT_COMPONENTS = "Lcom/expedia/productdetails/presentation/components/"
private const val PRODUCT_CONTAINERS = "Lcom/expedia/productdetails/presentation/container/components/"
private const val TRIP_BLOCKS = "Lcom/expedia/trips/template/block/catalog/"

@Suppress("unused")
val hideAiAssistantPatch = bytecodePatch(
    name = "Hide AI assistant",
    description = "Takes Expedia's AI assistant out of the app: the AI trip planner banner on the home screen and " +
            "in other pages, and the AI \"property expert\" (its banner, floating button and answer sheet) on " +
            "hotel pages and in trip details. Customer support chat stays. Can be switched off in Patch settings.",
    default = true
) {
    category("Shopping")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(homeCardsPatch)

    execute {
        addSetting(KEY)

        // Home screen: the banner is taken out of the home screen's list (homeCardsPatch).

        // The AI trip planner banner that server-built pages place anywhere. The generic
        // Content(Block) only casts and passes on to Content(AIAgentEntryItem), and the banner
        // itself is AiAgentChatBanner: neither draws anything.
        methodsOf("Lcom/expedia/bookings/androidcommon/aiagent/AIAgentBlockComposer;", "Content")
            .filter { it.parameterTypes.first().toString() == "Lcom/expedia/bookings/androidcommon/uilistitem/AIAgentEntryItem;" }
            .forEach { it.returnEarlyIfOn(KEY) }
        methodsOf("Lcom/expedia/bookings/androidcommon/aiagent/AIAgentBlockComposerKt;", "AiAgentChatBanner")
            .forEach { it.returnEarlyIfOn(KEY) }

        // Hotel pages: the page asks each component and its container whether it is enabled,
        // so the property expert's banner, floating button and sheet say no.
        for (part in listOf("Banner", "Fab", "Sheet")) {
            methodsOf("${PRODUCT_COMPONENTS}PropertyExpert${part}Component;", "isEnabled")
                .forEach { it.filterBooleanReturns("showAi") }
            methodsOf("${PRODUCT_CONTAINERS}PropertyExpert${part}ContainerComponent;", "isEnabled")
                .forEach { it.filterBooleanReturns("showAi") }
        }

        // Trip details: the property expert blocks.
        for (block in listOf("TripDetailsPropertyExpertBlock", "TripDetailsPropertyExpertQueryBoundBlock")) {
            methodsOf("$TRIP_BLOCKS$block;", "compose").forEach { it.returnEarlyIfOn(KEY) }
        }
    }
}
