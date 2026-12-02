package app.windowshopper.patches.amazon

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHOPPING = "Lapp/windowshopper/extension/amazon/Shopping;"
private const val SEARCH = "Lapp/windowshopper/extension/amazon/Search;"
private const val SETTINGS = "Lapp/windowshopper/extension/amazon/Settings;"
private val AMAZON = Compatibility(
    packageName = "in.amazon.mShop.android.shopping",
    name = "Amazon India",
    appIconColor = 0xFF9900,
    targets = listOf(AppTarget(version = "32.20.2.300")),
)

private val amazonExtension = bytecodePatch {
    compatibleWith(AMAZON)
    extendWith("extensions/amazon.mpe")
    execute {
        mutableClassDefBy("Lcom/amazon/mShop/MShopApplication;").methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.addInstructions(0, "invoke-static/range {p0 .. p0}, $SETTINGS->initialize(Landroid/content/Context;)V")
        val menu = mutableClassDefBy("Lcom/amazon/mobile/ssnap/SsnapFragmentImpl;").methods.single {
            it.name == "onViewCreated" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/view/View;", "Landroid/os/Bundle;") && it.returnType == "V"
        }
        menu.addInstructions(0,
            "invoke-static/range {p0 .. p1}, Lapp/windowshopper/extension/amazon/SettingsUi;->addMenuEntry(Ljava/lang/Object;Landroid/view/View;)V")
    }
}

private fun BytecodePatchContext.enableMarker(owner: String, name: String) {
    mutableClassDefBy(owner).methods.single {
        it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
    }.replaceInstruction(0, "const/4 v0, 0x1")
}

private val amazonContent = bytecodePatch {
    compatibleWith(AMAZON)
    dependsOn(amazonExtension)
    execute {
        for ((owner, initializer) in listOf(
            "Lcom/amazon/mShop/web/MShopWebView;" to "initialize",
            "Lcom/amazon/mShop/webview/ConfigurableWebView;" to "initializeGlobalWebSettings",
        )) {
            val initialize = mutableClassDefBy(owner).methods.single {
                it.name == initializer && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
            initialize.addInstructions(0,
                "invoke-static/range {p0 .. p0}, $SEARCH->install(Landroid/webkit/WebView;)V")
        }
        for (owner in listOf(
            "Lcom/amazon/mShop/web/MShopWebViewClient;",
            "Lcom/amazon/mShop/webview/ConfigurableWebViewClient;",
        )) {
            val finish = mutableClassDefBy(owner).methods.single {
                it.name == "onPageFinished" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(
                        "Landroid/webkit/WebView;", "Ljava/lang/String;")
            }
            finish.addInstructions(0,
                "invoke-static/range {p1 .. p2}, $SEARCH->onPageFinished(Landroid/webkit/WebView;Ljava/lang/String;)V")
        }
    }
}

val hideAdsAndSponsored = bytecodePatch(
    name = "Hide ads and sponsored products",
    description = "Hides identified Amazon shopping web ads and sponsored product cards locally without changing requests.",
) {
    compatibleWith(AMAZON)
    dependsOn(amazonContent)
    execute {
        enableMarker(SEARCH, "hideAdsEnabled")
    }
}

val sortByRatingCount = bytecodePatch(
    name = "Sort loaded Amazon results by rating count",
    description = "Sorts loaded Amazon search products by rating count, and Amazon Now results by price or displayed quantity. Does not fetch unloaded results.",
) {
    compatibleWith(AMAZON)
    dependsOn(amazonContent)
    execute {
        enableMarker(SEARCH, "sortEnabled")
    }
}

val hideSubcategoryTray = bytecodePatch(
    name = "Hide search subcategory tray",
    description = "Hides the pictured subcategory shortcuts below search filters. Filters and organic results stay unchanged.",
) {
    compatibleWith(AMAZON)
    dependsOn(amazonContent)
    execute { enableMarker(SEARCH, "hideSubcategoriesEnabled") }
}

val hideNowSearchTray = bytecodePatch(
    name = "Hide Amazon Now search tray",
    description = "Hides the Amazon Now recommendation tray in regular search results.",
) {
    compatibleWith(AMAZON)
    dependsOn(amazonContent)
    execute { enableMarker(SEARCH, "hideNowTrayEnabled") }
}

val hideCartRecommendationTrays = bytecodePatch(
    name = "Hide cart recommendation trays",
    description = "Hides identified cart recommendation and sponsored trays and their empty card shells without modifying cart items or checkout.",
) {
    compatibleWith(AMAZON)
    dependsOn(amazonContent)
    execute { enableMarker("Lapp/windowshopper/extension/amazon/Cart;", "enabled") }
}

val quietRufusCues = bytecodePatch(
    name = "Quiet Rufus proactive cues",
    description = "Stops unsolicited Rufus cue animations without disabling manual Rufus entry, eligibility or request handling.",
) {
    compatibleWith(AMAZON)
    dependsOn(amazonExtension)
    execute {
        enableMarker(SETTINGS, "quietRufusAvailable")
        val manager = mutableClassDefBy("Lcom/amazon/mShop/savX/manager/proactivecue/SavXProactiveCueManager;")
        val show = manager.methods.single {
            it.name == "onProactiveSignal\$lambda\$0" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(
                    "Lcom/amazon/mShop/savX/service/SavXTabBarService;", manager.type)
        }
        check(show.implementation!!.registerCount > 2) { "Rufus cue hook needs a local register" }
        show.addInstructionsWithLabels(0, """
            invoke-static {}, $SETTINGS->quietRufus()Z
            move-result v0
            if-eqz v0, :original
            return-void
        """.trimIndent(), ExternalLabel("original", show.implementation!!.instructions.first()))
    }
}

val hideScreenshotSharing = bytecodePatch(
    name = "Hide automatic screenshot sharing",
    description = "Stops product screenshots from automatically opening Amazon's share sheet. Screenshots and manual sharing remain available.",
) {
    compatibleWith(AMAZON)
    dependsOn(amazonExtension)
    execute {
        enableMarker(SETTINGS, "screenshotSharingAvailable")
        val screenshot = mutableClassDefBy("Lcom/amazon/mShop/bottomsheetframework/screenshot/ScreenshotHelper;")
            .methods.single { it.name == "onScreenshot" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        check(screenshot.implementation!!.registerCount > 1) { "Screenshot hook needs a local register" }
        screenshot.addInstructionsWithLabels(0, """
            invoke-static {}, $SETTINGS->hideScreenshotSharing()Z
            move-result v0
            if-eqz v0, :original
            return-void
        """.trimIndent(), ExternalLabel("original", screenshot.implementation!!.instructions.first()))
    }
}

val shoppingTapToPlay = bytecodePatch(
    name = "Tap-to-play shopping web videos",
    description = "Requires a playback gesture on India search/product web pages and restores the original policy elsewhere. Muted autoplay and native players are not covered.",
) {
    compatibleWith(AMAZON)
    dependsOn(amazonExtension)
    execute {
        enableMarker(SETTINGS, "tapToPlayAvailable")
        for (owner in listOf(
            "Lcom/amazon/mShop/web/MShopWebViewClient;",
            "Lcom/amazon/mShop/webview/ConfigurableWebViewClient;",
        )) {
            val start = mutableClassDefBy(owner).methods.single {
                it.name == "onPageStarted" && it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(
                        "Landroid/webkit/WebView;", "Ljava/lang/String;", "Landroid/graphics/Bitmap;")
            }
            start.addInstructions(0,
                "invoke-static/range {p1 .. p2}, $SHOPPING->onPageStarted(Landroid/webkit/WebView;Ljava/lang/String;)V")
        }
    }
}

val optionalTabShortcuts = bytecodePatch(
    name = "Choose optional Tab bar shortcuts",
    description = "Optionally hides Rufus and Amazon Pay Tab bar shortcuts using native optional-tab handling. Other entry points and essential tabs stay unchanged.",
) {
    compatibleWith(AMAZON)
    dependsOn(amazonExtension)
    val hideRufus by booleanOption(
        key = "hideRufus",
        default = true,
        title = "Hide Rufus tab",
        description = "Hide only the Rufus Tab bar shortcut; other Rufus entry points remain available.",
        required = true,
    )
    val hidePay by booleanOption(
        key = "hideAmazonPay",
        default = false,
        title = "Hide Amazon Pay tab",
        description = "Hide only the Amazon Pay Tab bar shortcut, not payments or other Amazon Pay entry points.",
        required = true,
    )
    execute {
        enableMarker(SETTINGS, "optionalTabsAvailable")
        for ((name, enabled) in listOf("hideRufusTab" to hideRufus, "hidePayTab" to hidePay)) {
            val marker = mutableClassDefBy(SHOPPING).methods.single {
                it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
            }
            marker.replaceInstruction(0, "const/4 v0, ${if (enabled == true) "0x1" else "0x0"}")
        }
        val create = mutableClassDefBy("Lcom/amazon/mShop/bottomTabs/ConfigurableTabFactory;").methods.single {
            it.name == "createControllerAndGenerator" && it.returnType == "Lkotlin/Pair;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(
                    "Lcom/amazon/mShop/configchrome/BottomNavItem;", "I")
        }
        check(create.implementation!!.registerCount > 3) { "Optional tab hook needs a local register" }
        create.addInstructionsWithLabels(0, """
            invoke-virtual/range {p1 .. p1}, Lcom/amazon/mShop/configchrome/BottomNavItem;->getType()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, $SHOPPING->hideTab(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :original
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(), ExternalLabel("original", create.implementation!!.instructions.first()))
        val visible = mutableClassDefBy("Lcom/amazon/mShop/chrome/bottomtabs/BaseTabController;").methods.single {
            it.name == "isVisible" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val implementation = visible.implementation!!
        check(implementation.registerCount == 1 && implementation.instructions.size == 2 &&
            (implementation.instructions[0] as? NarrowLiteralInstruction)?.narrowLiteral == 1 &&
            implementation.instructions[1].opcode == Opcode.RETURN) { "Unexpected native Tab visibility method" }
        visible.replaceInstruction(0,
            "invoke-static/range {p0 .. p0}, $SHOPPING->showController(Ljava/lang/Object;)Z")
        visible.addInstructions(1, "move-result p0")
        val ingress = mutableClassDefBy("Lcom/google/android/material/tabs/AmazonTabLayout;").methods.single {
            it.name == "isRufusIngressTab" && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Lcom/google/android/material/tabs/TabLayout\$Tab;")
        }
        val instructions = ingress.implementation!!.instructions
        val layoutCheck = (instructions.firstOrNull() as? ReferenceInstruction)?.reference as? MethodReference
        check(layoutCheck?.definingClass == "Lcom/amazon/mShop/weblab/WeblabHelper;" &&
            layoutCheck.name == "isConfigurableBottomTabsEnabled" &&
            instructions.getOrNull(2)?.opcode == Opcode.IF_EQZ &&
            instructions.getOrNull(3)?.opcode == Opcode.SGET_OBJECT) { "Unexpected native Rufus tab identification" }
        // The last tab can now be Menu; use the existing stack-tag branch in both layouts.
        ingress.replaceInstruction(2, "nop")
    }
}
