package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.BLUETOOTH_MICROPHONE_FEATURE_MARKER
import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.gboardBluetoothMicrophoneFeatureMarkerPatch
import dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone.gboardBluetoothMicrophoneFlagValuePatch
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import dev.jason.gboardpatches.patches.gboard.shared.repoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardBluetoothMicrophonePatchContractTest {
    @Test
    fun publicPatchIsIndependentAndExact1853Only() {
        val patch = gboardBluetoothMicrophonePatch
        assertEquals("Use Bluetooth Microphone", patch.name)
        assertEquals(BLUETOOTH_MICROPHONE_DESCRIPTION, patch.description)
        assertTrue(patch.default)
        assertEquals(listOf(gboardPatchesSettingsPatch, gboardBluetoothMicrophoneFeatureMarkerPatch, gboardBluetoothMicrophoneFlagValuePatch), patch.dependencies.toList())
        assertFalse(patch.dependencies.any { it.toString().contains("AdvancedVoice", ignoreCase = true) || it.toString().contains("LongPressQuickActions", ignoreCase = true) })
        assertEquals(1, gboardBluetoothMicrophoneFlagValuePatch.dependencies.size)
        assertEquals(GBOARD_TARGET_VER, patch.compatibility!!.single().targets.single().version)
        assertEquals("dev.jason.gboardpatches.feature.bluetooth_microphone", BLUETOOTH_MICROPHONE_FEATURE_MARKER)
    }

    @Test
    fun generatedInventoryContainsExactlyOneBluetoothMicrophoneRowWithoutOptions() {
        val row = assertPublishedInventoryRow("Use Bluetooth Microphone", BLUETOOTH_MICROPHONE_DESCRIPTION)
        assertEquals(0, row.getAsJsonArray("options").size())
    }

    @Test
    fun readmeUsesConciseBluetoothMicrophoneDescription() {
        val readme = repoText("README.md", false)
        assertTrue(readme.contains("`Use Bluetooth Microphone`") && readme.contains("patches-list.json"))
    }

    private companion object {
        const val BLUETOOTH_MICROPHONE_DESCRIPTION = "啟用 語音輸入 -> 使用藍芽麥克風\nEnable Voice typing -> Use Bluetooth microphone."
    }
}
