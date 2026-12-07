package app.artur9010.patches.glovo.ads

import app.artur9010.patches.shared.Constants.COMPATIBILITY_GLOVO
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/**
 * Glovo renders its home feed from backend-driven UI (BDUI) components. Advertising is not a
 * third-party ad SDK: the backend sends dedicated `ADS_*` component types, which the client
 * deserializes into the classes below and resolves to renderers through the component dispatcher
 * `Lnv9;->a(Lek6;)Lmi6;`.
 *
 * The dispatcher already returns `null` for unknown components and every caller treats a `null`
 * renderer as "render nothing", so making it return `null` for the ad components removes the ads
 * without touching the layout or the feed logic.
 *
 * These class names are R8-renamed and change with every release. The patch is pinned to the exact
 * version and version code declared in [COMPATIBILITY_GLOVO].
 */
private val AD_COMPONENT_TYPES = listOf(
    "Ldd0;", // ADS_BANNER
    "Lmf0;", // ADS_FEATURED_BANNER
    "Lqc0;", // ADS_ANIMATED_TEXT
    "Lqg0;", // ADS
    "Lwd0;", // ADS_COLOR
    "Lwc0;", // ADS_ANIMATION
    "Lag0;", // ADS_IMAGE
)

private const val COMPONENT_DISPATCHER = "Lnv9;"
private const val ACTION_DISPATCHER = "Laf;"
private const val ADS_STICKY_BAR_ACTION = "Lvrt;"
private const val ONGOING_ORDER_ADS_INSERTER = "Lbj30;"

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes the advertising components from the home feed and other BDUI screens, " +
        "the sticky ad bar and the ad slot on the ongoing order screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GLOVO)

    execute {
        hideAdComponents()
        hideAdsStickyBarAction()
        hideOngoingOrderAds()
    }
}

/**
 * Prepends `instance-of` checks to the component dispatcher so every ad component resolves to a
 * `null` renderer. The checks use `v0`, which the method only uses after its own `const/4`
 * assignment further down, so the original code keeps working when the input is not an ad.
 */
private fun hideAdComponents() {
    val dispatcher = findMethod(
        COMPONENT_DISPATCHER,
        name = "a",
        parameters = listOf("Lek6;"),
        returnType = "Lmi6;",
        description = "BDUI component dispatcher",
    )

    val guard = buildString {
        AD_COMPONENT_TYPES.forEachIndexed { index, type ->
            appendLine("    instance-of v0, p1, $type")
            appendLine("    if-eqz v0, :artur_ads_continue_$index")
            appendLine("    const/4 v0, 0x0")
            appendLine("    return-object v0")
            appendLine("    :artur_ads_continue_$index")
        }
    }

    dispatcher.addInstructions(0, guard)
}

/**
 * The sticky ad bar is an action, not a component. `SHOW_ADS_STICKY_BAR` deserializes into
 * `Lvrt;` and is dispatched by `Laf;->a(Lec;Lnv9;)Lya;`, which also returns `null` for an unknown
 * action and whose callers handle that.
 */
private fun hideAdsStickyBarAction() {
    val dispatcher = findMethod(
        ACTION_DISPATCHER,
        name = "a",
        parameters = listOf("Lec;", "Lnv9;"),
        returnType = "Lya;",
        description = "BDUI action dispatcher",
    )

    dispatcher.addInstructions(
        0,
        """
            instance-of v0, p1, $ADS_STICKY_BAR_ACTION
            if-eqz v0, :artur_ads_sticky_bar_continue
            const/4 v0, 0x0
            return-object v0
            :artur_ads_sticky_bar_continue
        """.trimIndent(),
    )
}

/**
 * The ongoing order screen injects `OngoingOrderAdsContainerFragment` into the
 * `ads_fragment_container` from a single static filler method. Its layout is `wrap_content`, so
 * never adding the fragment collapses the slot instead of leaving an empty box. The method also
 * emits an ad screen analytics event; skipping it is intended.
 */
private fun hideOngoingOrderAds() {
    val inserter = findMethod(
        ONGOING_ORDER_ADS_INSERTER,
        name = "f",
        parameters = listOf(
            "Landroidx/fragment/app/b0;",
            "Lrzy;",
            "Lcul;",
            "J",
        ),
        returnType = "V",
        description = "ongoing order ads fragment inserter",
    )

    inserter.addInstructions(0, "    return-void")
}

private fun findMethod(
    definingClass: String,
    name: String,
    parameters: List<String>,
    returnType: String,
    description: String,
): MutableMethod = mutableClassDefBy(definingClass).methods.singleOrNull { method ->
    method.name == name &&
        method.returnType == returnType &&
        method.parameterTypes.map { it.toString() } == parameters
} ?: throw PatchException(
    "Could not find the $description $definingClass->$name(${parameters.joinToString("")})$returnType. " +
        "The app version is probably not supported.",
)
