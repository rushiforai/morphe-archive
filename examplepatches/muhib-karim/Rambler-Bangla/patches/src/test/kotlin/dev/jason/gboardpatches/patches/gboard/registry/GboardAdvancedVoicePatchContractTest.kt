package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoice1803ZhTwPatch
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoiceFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardAdvancedVoiceFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.features.advancedvoice.gboardS3AirplaneModePatch
import dev.jason.gboardpatches.patches.gboard.features.rambler.gboardRambler1803OfficialSelectorPatch
import dev.jason.gboardpatches.patches.gboard.features.rambler.gboardRamblerAutoStopPatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class GboardAdvancedVoicePatchContractTest {
    @Test
    fun releasePublishesExactlyOneTargetOnlyAdvancedVoiceTypingPatch() {
        assertPublishedInventoryRow("Advanced Voice Typing")
    }

    @Test
    fun formal1853AdmissionUsesReviewedTypedVoiceAndOfficialSelectionBindings() {
        assertEquals(setOf("advanced_voice_typing.flag", "advanced_voice_typing.bytecode"), GboardTargetAdmission.admittedContributionIdsByFeature.getValue("advanced_voice_typing"))
        assertEquals(
            listOf(
                gboardPatchesSettingsPatch, gboardAdvancedVoiceFeatureMarkerPatch, gboardAdvancedVoiceFlagValuePatch,
                gboardAdvancedVoice1803ZhTwPatch, gboardRambler1803OfficialSelectorPatch, gboardRamblerAutoStopPatch, gboardS3AirplaneModePatch,
            ),
            gboardAdvancedVoiceTypingPatch.dependencies.toList(),
        )
        val bindings = repoJson("patches/src/main/resources/gboard/gboard-version-bindings.json").getAsJsonObject("bindings")
        EXPECTED_BINDINGS.forEach { (key, descriptor) ->
            val b = bindings.getAsJsonObject(key)
            assertEquals("method", b.get("kind").asString)
            assertEquals(descriptor, b.get("class_type").asString + "->" + b.get("method_name").asString + "(" + b.getAsJsonArray("parameter_types").joinToString("") { it.asString } + ")" + b.get("return_type").asString)
        }
        assertFalse(bindings.has("flag_factory"))
    }

    private companion object {
        val EXPECTED_BINDINGS = linkedMapOf(
            "voice_native_readiness" to "Lssi;->a()Z",
            "voice_eligibility_constructor" to "Lssx;-><init>(Landroid/content/Context;Ltwj;Luym;Lsjt;Ltwj;Ltwj;Ltcy;Ltwj;Ltdf;Lsyl;Llez;Lsxs;Lsya;Lvec;Lszj;Ltdj;Ltfh;Lsiy;Lstm;Lssl;Ltwj;Laclu;Ljava/util/Set;)V",
            "voice_mdd_constructor" to "Lsjt;-><init>(Landroid/content/Context;Lsju;Lsjo;Laclu;)V",
            "voice_formatter_constructor" to "Lsmo;-><init>(Ljava/util/Locale;Letg;Lszc;IZLsmr;Ltey;Lvec;Ljava/util/concurrent/Executor;)V",
            "rambler_selector_layout" to "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aC()I",
            "rambler_selector_setup" to "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->ac()V",
            "rambler_selector_create" to "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->f(Landroid/os/Bundle;)V",
            "rambler_selector_default" to "Lfhv;->hU()V",
            "rambler_selector_read" to "Lnca;->a(Landroid/content/Context;)Z",
            "rambler_selector_write" to "Lcom/google/android/apps/inputmethod/latin/preference/VoiceSettingsFragment;->aE(ZLqvt;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;)V",
        )
    }
}
