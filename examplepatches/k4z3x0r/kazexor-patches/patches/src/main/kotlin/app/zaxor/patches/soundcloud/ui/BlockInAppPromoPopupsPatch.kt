// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/BlockInAppPromoPopupsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Block MoEngage marketing popups, Library upgrade button & SDUI upsell/ad banners
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.GO_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSectionsFilterHooked
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.localRegisterCount
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.stringConstants
import app.zaxor.patches.soundcloud.shared.wrapEveryReturn
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val blockInAppPromoPopupsPatch = patch(
    name = "Block MoEngage promos & upsell banners",
    description = "Suppresses startup MoEngage marketing popups and nudges, hides the Library upgrade button, and suppresses SDUI Home upsell/ad banner placeholders.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.BLOCK_IN_APP_PROMOS)
        ensureSectionsFilterHooked()

        // 1. MoEngage startup in-app marketing messages & nudges
        mutableClassDefByOrNull("${SC_ROOT}moengage/DefaultMoEngageSdk;")?.methods?.forEach { method ->
            if (method.implementation == null || method.returnType != "V" || method.localRegisterCount() < 1) {
                return@forEach
            }
            val strs = method.stringConstants()
            if ("Failed to show in-app message" in strs || "Failed to show nudge" in strs) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $GO_CLASS->shouldBlockInAppPromos()Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_keep_moengage
                        return-void
                        :zaxor_sc_keep_moengage
                        nop
                    """.trimIndent(),
                )
            }
        }

        // 2. SDUI Home upsell/banner-ad placeholders & Library AppBar Upgrade button
        listOf(
            Triple(
                "${SC_ROOT}sdui/components/renderers/UpsellPlaceholderRenderer;",
                "d",
                listOf("${SC_ROOT}sdui/components/SDUIView\$UpsellPlaceholder;", "Landroidx/compose/runtime/Composer;", "I"),
            ),
            Triple(
                "${SC_ROOT}sdui/components/renderers/BannerAdPlaceholderRenderer;",
                "d",
                listOf("${SC_ROOT}sdui/components/SDUIView\$BannerAdPlaceholder;", "Landroidx/compose/runtime/Composer;", "I"),
            ),
            Triple(
                "${SC_ROOT}features/library/main/ui/LibraryAppBarKt;",
                "c",
                listOf(
                    "${SC_ROOT}upsell/UpsellType;",
                    "Lkotlin/jvm/functions/Function0;",
                    "Landroidx/compose/ui/Modifier;",
                    "Landroidx/compose/runtime/Composer;",
                    "I",
                ),
            ),
        ).forEach { (owner, name, params) ->
            exactMethodOrNull(owner, name = name, returnType = "V", parameters = params)?.let { method ->
                if (method.localRegisterCount() >= 1) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $GO_CLASS->shouldBlockInAppPromos()Z
                            move-result v0
                            if-eqz v0, :zaxor_sc_keep_sdui_promo
                            return-void
                            :zaxor_sc_keep_sdui_promo
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }

        // 3. Inline Library Go+ banner gate
        exactMethodOrNull(
            "${SC_ROOT}upsell/InlineUpsellOperations;",
            name = "canDisplayBanner",
            returnType = "Z",
            parameters = listOf("${SC_ROOT}foundation/upsell/UpsellContext;"),
        )?.wrapEveryReturn(
            Opcode.RETURN,
            "$GO_CLASS->filterInlineUpsellBanner(Z)Z",
        )
    }
}
