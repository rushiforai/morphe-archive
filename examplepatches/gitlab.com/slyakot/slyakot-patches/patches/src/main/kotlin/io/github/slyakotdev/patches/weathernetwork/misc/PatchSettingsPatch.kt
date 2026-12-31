package io.github.slyakotdev.patches.weathernetwork.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import io.github.slyakotdev.patches.weathernetwork.shared.Constants.COMPATIBILITY_WEATHERNETWORK
import io.github.slyakotdev.patches.weathernetwork.shared.WEATHER_EXTENSION
import io.github.slyakotdev.patches.weathernetwork.shared.isWeatherNetwork8
import io.github.slyakotdev.patches.weathernetwork.shared.methodIn
import io.github.slyakotdev.patches.weathernetwork.shared.prepend
import io.github.slyakotdev.patches.weathernetwork.shared.prependWithLabels

private const val PATCH_SETTINGS = WEATHER_EXTENSION + "PatchSettings;"

@Suppress("unused")
val patchSettingsPatch = patch(
    name = "Patch settings",
    description = "Adds a \"Patch settings\" entry to the Weather Network Settings screen with in-app toggles " +
        "for Weather-only mode (hide the News and Video tabs/surfaces and open Weather for their links; off " +
        "by default), True black OLED (force dark mode and pure black backgrounds while keeping alert " +
        "colours; off by default), Dark grey tiles (keep tiles visible on the black background, or turn " +
        "off for pure black tiles; on by default) and, on 8.0, Sky on the home page (show the sky fading into " +
        "black at the top of the home page; off by default). Toggles are saved locally and apply after tapping Restart app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERNETWORK)

    dependsOn(weatherNetworkRuntimePatch)

    execute {
        if (isWeatherNetwork8()) {
            patchSettingsHooks8()
        } else {
            patchSettingsHooks7()
        }
    }
}

private fun patchSettingsHooks8() {
    val mainActivity = "Lcom/pelmorex/gap/MainActivity;"
    // Mark this patch as selected before the shared runtime watcher is installed by
    // weatherNetworkRuntimePatch. Keep the call before the PairIP-trampolined onCreate body.
    methodIn(mainActivity, "onCreate", listOf("Landroid/os/Bundle;"), "V").prepend(
        "invoke-static {}, ${WEATHER_EXTENSION}PatchUi;->enablePatchSettings()V",
    )
    methodIn(mainActivity, "onNewIntent", listOf("Landroid/content/Intent;"), "V").prepend(
        "invoke-static {p1}, ${WEATHER_EXTENSION}PatchUi;->clearHiddenDeepLink(Landroid/content/Intent;)V",
    )

    // True black OLED: map React Native view backgrounds and force the dark colour scheme.
    methodIn(
        "Lcom/facebook/react/uimanager/BackgroundStyleApplicator;",
        "setBackgroundColor",
        listOf("Landroid/view/View;", "Ljava/lang/Integer;"),
        "V",
    ).prepend(
        """
            invoke-static {p0, p1}, ${WEATHER_EXTENSION}PatchUi;->mapBackgroundColor(Landroid/view/View;Ljava/lang/Integer;)Ljava/lang/Integer;
            move-result-object p1
        """.trimIndent(),
    )
    methodIn(
        "Lfh/b;",
        "setColors",
        listOf("[I"),
        "V",
    ).prepend(
        """
            invoke-static {p1}, ${WEATHER_EXTENSION}PatchUi;->mapGradientColors([I)[I
            move-result-object p1
        """.trimIndent(),
    )
    methodIn(
        "Lcom/facebook/react/modules/appearance/AppearanceModule;",
        "colorSchemeForCurrentConfiguration",
        listOf("Landroid/content/Context;"),
        "Ljava/lang/String;",
    ).prependWithLabels(
        """
            invoke-static {p1}, ${WEATHER_EXTENSION}PatchUi;->forcedColorScheme(Landroid/content/Context;)Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :original
            return-object v0
            :original
        """.trimIndent(),
    )
}

private fun patchSettingsHooks7() {
    methodIn(
        "Lcom/pelmorex/weathereyeandroid/unified/TwnApplication;",
        "onCreate",
        emptyList(),
        "V",
    ).prepend(
        "invoke-static {p0}, ${WEATHER_EXTENSION}PatchUi;->installApplication(Landroid/app/Application;)V",
    )
    // R8 renamed AppCompatDelegate and removed its setter, leaving only getDefaultNightMode
    // (`androidx.appcompat.app.f.o()I`). Override it so True black OLED forces dark mode
    // without the setDefaultNightMode reflection in PatchUi.setNightMode.
    methodIn(
        "Landroidx/appcompat/app/f;",
        "o",
        emptyList(),
        "I",
    ).prepend(
        """
            sget v0, Landroidx/appcompat/app/f;->b:I
            invoke-static {v0}, ${WEATHER_EXTENSION}PatchUi;->overrideNightMode(I)I
            move-result v0
            return v0
        """.trimIndent(),
    )

    // Add a Patch settings row at the bottom of the Compose settings page.
    val settingsView = methodIn(
        "Lcom/pelmorex/weathereyeandroid/unified/fragments/settings/NewFragmentSettings;",
        "onCreateView",
        listOf(
            "Landroid/view/LayoutInflater;",
            "Landroid/view/ViewGroup;",
            "Landroid/os/Bundle;",
        ),
        "Landroid/view/View;",
    )
    val returnIndex = settingsView.implementation!!.instructions.indexOfLast {
        it.opcode == Opcode.RETURN_OBJECT
    }
    check(returnIndex >= 0) { "Could not find return-object in NewFragmentSettings.onCreateView" }
    settingsView.addInstructions(
        returnIndex,
        """
            invoke-static {v0}, $PATCH_SETTINGS->wrapSettingsView(Landroid/view/View;)Landroid/view/View;
            move-result-object v0
        """.trimIndent(),
    )

    // Weather-only mode: remove News/Video cards from the overview feed.
    methodIn(
        "Lcom/pelmorex/weathereyeandroid/core/setting/gridpattern/GridPatternCard;",
        "getType",
        emptyList(),
        "Ljava/lang/String;",
    ).prepend(
        """
            iget-object v0, p0, Lcom/pelmorex/weathereyeandroid/core/setting/gridpattern/GridPatternCard;->type:Ljava/lang/String;
            invoke-static {v0}, ${WEATHER_EXTENSION}PatchUi;->filterCardType(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    // Weather-only mode: clear News/Video deep links before they are routed.
    methodIn(
        "Lcom/pelmorex/android/features/deeplinking/DeepLinkActivity;",
        "onCreate",
        listOf("Landroid/os/Bundle;"),
        "V",
    ).prepend(
        """
            invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;
            move-result-object v0
            invoke-static {v0}, ${WEATHER_EXTENSION}PatchUi;->clearHiddenDeepLink(Landroid/content/Intent;)V
        """.trimIndent(),
    )
    methodIn(
        "Lhq/d;",
        "y",
        listOf("Landroid/content/Intent;"),
        "V",
    ).prependWithLabels(
        """
            invoke-static {p1}, ${WEATHER_EXTENSION}PatchUi;->shouldBlockDeepLink(Landroid/content/Intent;)Z
            move-result v0
            if-eqz v0, :continue_routing
            return-void
            :continue_routing
        """.trimIndent(),
    )
}
