package semicoloncolonel.mobilestream.patches.weatherchannel.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.weatherchannel.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// The Weather Channel 16.31.0 builds most screens from server-sent modules,
// each drawn by its own composable. The upsell modules now draw nothing:
//
//   SubscriptionUpsellModule  the "Premium features" card in the forecast feed
//   ActivityHubUpsellCard     the Premium card in the activity hub
//   AmazonModule              a general promotional card, hidden only when its
//                             tap opens the paywall: "Want more weather intel?"
//                             in the forecast feed
//   PremiumPerksCardModule    the "Special offer" perks card on the Account page
//   HourlyListModule          gets no upsell module and no upsell banner, which
//                             removes "Unlock 15-minute details"
//
// The Upgrade tab is a native tab (LandingTabId.Subscriptions). It is taken
// out of the navigation tab list, the same list the server's remote config
// uses to hide tabs, and the selected index is adjusted.
//
// Premium content stays locked. The lock overlays (PremiumOverlayLock and
// PremiumOverlayModal), the purchase screens, and the Premium Perks page are
// not touched.
// ─────────────────────────────────────────────────────────────────────────────

private const val RENDERNODES = "Lcom/weather/corgikit/sdui/rendernodes/"
private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/weatherchannel/PremiumUpsells;"

private object SubscriptionUpsellModuleFingerprint : Fingerprint(
    definingClass = "${RENDERNODES}SubscriptionUpsellModuleKt;",
    name = "SubscriptionUpsellModule",
    returnType = "V",
)

private object ActivityHubUpsellCardFingerprint : Fingerprint(
    definingClass = "${RENDERNODES}activityhub/ActivityHubUpsellCardModuleKt;",
    name = "ActivityHubUpsellCardModule",
    returnType = "V",
)

// AmazonModule(_id, modifier, title, subTitle, 7 strings, onTap, ...): a
// general promotional card. Only the cards whose tap opens the paywall are
// hidden.
private object AmazonModuleFingerprint : Fingerprint(
    definingClass = "${RENDERNODES}AmazonModuleKt;",
    name = "AmazonModule",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.getOrNull(11)?.toString() == "Lkotlinx/collections/immutable/ImmutableList;" },
)

private object PremiumPerksCardModuleFingerprint : Fingerprint(
    definingClass = "${RENDERNODES}premiumperks/PremiumPerksCardModuleKt;",
    name = "PremiumPerksCardModule",
    returnType = "V",
)

// HourlyListModule(id, ads, premiumUpsell, additionalModules,
// showFifteenMinuteForecast, upsellBannerText, ...).
private object HourlyListModuleFingerprint : Fingerprint(
    definingClass = "${RENDERNODES}hourlymodule/HourlyListModuleKt;",
    name = "HourlyListModule",
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.take(6).map { it.toString() } == listOf(
            "Ljava/lang/String;",
            "Ljava/util/List;",
            "Lcom/weather/corgikit/sdui/codegen/SduiNodeDefinition;",
            "Lkotlinx/collections/immutable/ImmutableList;",
            "Z",
            "Ljava/lang/String;",
        )
    },
)

private object NavigationTabsInitFingerprint : Fingerprint(
    definingClass = "Lcom/weather/corgikit/ui/impl/navigation/NavigationTabs;",
    name = "<init>",
    parameters = listOf("Lkotlinx/collections/immutable/ImmutableList;", "I"),
    returnType = "V",
)

@Suppress("unused")
val hidePremiumUpsellsPatch = bytecodePatch(
    name = "Hide premium upsells",
    description = "Hides the Upgrade tab and the Premium promotions in the forecast feed, the hourly forecast, and the Account page. Premium content stays locked.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        SubscriptionUpsellModuleFingerprint.method.returnEarly("return-void")
        ActivityHubUpsellCardFingerprint.method.returnEarly("return-void")
        PremiumPerksCardModuleFingerprint.method.returnEarly("return-void")

        // v0 is not yet assigned at the start of the method.
        AmazonModuleFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p11 .. p11 }, $EXTENSION->opensPaywall(Ljava/util/List;)Z
                move-result v0
                if-eqz v0, :show
                return-void
                :show
                nop
            """,
        )

        // The parameters of this large method sit past v15, so the
        // instructions used take registers up to v255. The banner text must
        // stay non-null: the app calls isBlank on it, and blank hides it.
        HourlyListModuleFingerprint.method.addInstructions(
            0,
            """
                const/16 p2, 0x0
                const-string p5, ""
            """,
        )

        // The constructor has no spare registers, so the parameters are reused.
        NavigationTabsInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $EXTENSION->selectedIndex(Ljava/util/List;I)I
                move-result p2
                invoke-static { p1 }, $EXTENSION->withoutUpgradeTab(Ljava/util/List;)Ljava/lang/Iterable;
                move-result-object p1
                invoke-static { p1 }, Lkotlinx/collections/immutable/ExtensionsKt;->toImmutableList(Ljava/lang/Iterable;)Lkotlinx/collections/immutable/ImmutableList;
                move-result-object p1
            """,
        )
    }
}
