package app.bin0culars.patches.gboard.misc.hidetipsandpromos

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideTipsAndPromosPatch =
    patch(
        name = "Hide Gboard tips and promos",
        description = "Hides Gboard's tips, promo banners and feature tooltips.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "hide_tips_and_promos",
                    section = GboardModsSection.MISC,
                    title = "Hide tips and promos",
                    summary = "No layout, handwriting, language, font size or autofill tips and banners",
                    aiHint = "banners, hints, popups, nag, education, onboarding, tooltips, suggestions to try features",
                    default = false,
                    order = 10,
                    flags = listOf(
                        GboardFlagOverride("layout_promo_max_display_count", 0L),
                        GboardFlagOverride("enable_split_layout_promo", false),
                        GboardFlagOverride("enable_full_width_layout_promo", false),
                        GboardFlagOverride("enable_handwriting_promo", false),
                        GboardFlagOverride("enable_suggestion_view_edu_mini_dialog", false),
                        GboardFlagOverride("language_promo_max_display_times", 0L),
                        GboardFlagOverride("font_size_banner_max_shown_times", 0L),
                        GboardFlagOverride("personalize_top_bar_banner_max_shown_times", 0L),
                        GboardFlagOverride("autofill_tooltip_max_display_times", 0L),
                    ),
                ),
            )
        }
    }
