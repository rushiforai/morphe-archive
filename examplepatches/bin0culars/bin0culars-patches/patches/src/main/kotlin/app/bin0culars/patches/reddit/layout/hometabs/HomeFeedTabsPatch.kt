package app.bin0culars.patches.reddit.layout.hometabs

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.FEED_TABS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.FEED
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/HomeFeedTabsPatch;"

@Suppress("unused")
val homeFeedTabsPatch =
    patch(
        name = "Home feed tabs",
        description = "Adds swipeable For You, Following and Popular tabs to the home feed. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.FEED)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "home_feed_tabs",
                    section = FEED,
                    title = "Home feed tabs",
                    summary =
                    "Shows For You, Following and Popular tabs under the search bar, like the older app. Swipe or tap to switch. Following needs you to be signed in. Restart Reddit after changing this.",
                    aiHint = "Bring back swipeable top tabs to jump between feeds without opening the menu",
                    default = false,
                    group = FEED_TABS,
                ),
            )
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "home_feed_tabs_swipe",
                    section = FEED,
                    parentKey = "home_feed_tabs",
                    title = "Swipe between feeds",
                    summary =
                    "Swipe left or right on the feed to change tabs. Turn this off to use Swipe posts; tapping the tabs still works.",
                    aiHint = "Change home tabs by swiping sideways, or keep tabs tap-only",
                    default = true,
                    group = FEED_TABS,
                ),
            )

            val smali =
                """
                    invoke-static {}, $EXTENSION_CLASS->isEnabled()Z
                    move-result v0
                    if-eqz v0, :reddit_default
                    return v0
                    :reddit_default
                    nop
                """.trimIndent()

            val popularFlag = PopularHomeTabFlagFingerprint.methodOrNull
            if (popularFlag != null) {
                popularFlag.addInstructionsWithLabels(0, smali)
            } else {
                val popularVariant =
                    PopularHomeTabVariantFingerprint.methodOrNull
                        ?: throw PatchException(
                            "Neither PopularHomeTabFlagFingerprint nor PopularHomeTabVariantFingerprint matched",
                        )
                val popularVariantSmali =
                    """
                        invoke-static {}, $EXTENSION_CLASS->isEnabled()Z
                        move-result v0
                        if-eqz v0, :reddit_popular
                        sget-object v0, Lcom/reddit/feeds/features/delegates/PopularHomeTabVariant;->STICKY:Lcom/reddit/feeds/features/delegates/PopularHomeTabVariant;
                        return-object v0
                        :reddit_popular
                        nop
                    """.trimIndent()
                popularVariant.addInstructionsWithLabels(0, popularVariantSmali)
            }
            ForYouTabsFlagFingerprint.method.addInstructionsWithLabels(0, smali)

            val variantSmali =
                """
                    invoke-static {}, $EXTENSION_CLASS->isEnabled()Z
                    move-result v0
                    if-eqz v0, :reddit_variant
                    sget-object v0, Lcom/reddit/feeds/domain/features/ForYouFollowingVariant;->FOR_YOU_NAME:Lcom/reddit/feeds/domain/features/ForYouFollowingVariant;
                    return-object v0
                    :reddit_variant
                    nop
                """.trimIndent()

            val swipeSmali =
                """
                    invoke-static {}, $EXTENSION_CLASS->isSwipeEnabled()Z
                    move-result p0
                    return p0
                """.trimIndent()

            ForYouFollowingVariantFingerprint.method.addInstructionsWithLabels(0, variantSmali)
            PagerSwipeEnabledFingerprint.method.addInstructions(0, swipeSmali)
        }
    }
