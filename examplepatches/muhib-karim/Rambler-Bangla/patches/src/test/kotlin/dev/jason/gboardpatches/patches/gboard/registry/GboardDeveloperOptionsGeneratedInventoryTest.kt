package dev.jason.gboardpatches.patches.gboard.registry

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardDeveloperOptionsGeneratedInventoryTest {
    @Test
    fun generatedInventoryContainsThirtyFivePublishedPatchesAndNoRetiredRows() {
        val patches = generatedPublishedInventory().getAsJsonArray("patches")
        val names = patches.map { it.asJsonObject.get("name").asString }
        assertMatchesPublishedRegistrationCount(patches.size())
        RETIRED.forEach { assertFalse("Retired patch must stay absent: $it", names.contains(it)) }
        SURVIVORS.forEach { assertTrue("Surviving patch missing: $it", names.contains(it)) }
    }

    private companion object {
        val RETIRED = listOf("Clipboard Entity Extraction", "Clipboard Item Edit", "Chinese Online Voice Input", "Enable Undo/Redo feature")
        val SURVIVORS = listOf(
            "AI Writing Tools", "Add Gboard Signature Bypass", "Advanced Voice Typing", "Clipboard Enhancements",
            "Clipboard Custom Character Limit", "Custom Symbols", "Developer options", "Emojis, stickers & GIFs Tab Order",
            "Enable Inline Autofill Suggestions", "English QWERTY Up-Flick Uppercase", "Grammar Checker", "Inline Suggestions",
            "Key Shape Selection", "Latin Globe Key Ignore Interval", "Long-Press Editing Shortcuts", "Package Rename",
            "Settings Homepage Override", "Snippets & Scripts", "Use Bluetooth Microphone", "Web Clipboard",
            "Zhuyin Bottom Row Key Sizes", "Zhuyin Quick Traditional/Simplified Toggle", "Zhuyin Slide Input",
        )
    }
}
