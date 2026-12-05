package dev.jason.gboardpatches.patches.gboard.features.toolbar

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Hotkey slot count; must match the hotkey emission range (1..HOTKEY_SLOTS). */
internal const val TOOLBAR_HOTKEY_SLOTS = 8

internal const val TOOLBAR_HOTKEY_ID_PREFIX = "flexboard_hotkey_"

internal const val TOOLBAR_SELECT_ALL_ID = "flexboard_select_all"
internal const val TOOLBAR_COPY_ID = "flexboard_copy"
internal const val TOOLBAR_PASTE_ID = "flexboard_paste"

@Suppress("unused")
internal val gboardToolbarIdAdmissionPatch = resourcePatch(
    name = "Toolbar ID Admission",
    description = "Admits Flexboard's toolbar button ids into Gboard's allowed-set array.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize { widenAllowedIdSet() }
}

private const val ADMITTED_IDS = "values/flexboard_toolbar_slots.xml"

private const val SENTINEL_ID = "editor_info"

private const val ADMITTED_ID_COUNT = TOOLBAR_HOTKEY_SLOTS + 3

context(context: ResourcePatchContext)
private fun widenAllowedIdSet() = with(context) {
    val fragment = {}.javaClass.classLoader
        ?.getResourceAsStream(ADMITTED_IDS)
        ?.bufferedReader()?.use { it.readText() }
        ?: error("$ADMITTED_IDS not found in patch resources")

    assertWellFormedXml(fragment, ADMITTED_IDS)

    val entries = Regex("""<string name="(flexboard_\w+)"[^>]*>([^<]*)</string>""")
        .findAll(fragment).map { it.groupValues[1] to it.groupValues[2] }.toList()
    val admittedIds = entries.map { it.first }
    require(entries.all { (name, value) -> name == value } &&
            admittedIds.distinct().size == admittedIds.size) {
        "$ADMITTED_IDS has duplicate ids or values that do not equal their names: $entries"
    }
    val hotkeyIds = admittedIds.filter { it.startsWith(TOOLBAR_HOTKEY_ID_PREFIX) }.toSet()
    val expectedHotkeyIds = (1..TOOLBAR_HOTKEY_SLOTS).map { "$TOOLBAR_HOTKEY_ID_PREFIX$it" }.toSet()
    require(hotkeyIds == expectedHotkeyIds) {
        "$ADMITTED_IDS admits $hotkeyIds, but the hotkey emission registers $expectedHotkeyIds"
    }
    val actionIds = admittedIds.toSet() - hotkeyIds
    val expectedActionIds = setOf(TOOLBAR_SELECT_ALL_ID, TOOLBAR_COPY_ID, TOOLBAR_PASTE_ID)
    require(actionIds == expectedActionIds) {
        "$ADMITTED_IDS admits action ids $actionIds, but expected $expectedActionIds"
    }
    require(admittedIds.size == ADMITTED_ID_COUNT) {
        "$ADMITTED_IDS carries ${admittedIds.size} admitted ids, expected $ADMITTED_ID_COUNT"
    }

    val stringsFile = get("res/values/strings.xml", true)
    val stringsMerged = spliceValues(fragment, stringsFile.readText(), marker = admittedIds.first())
    assertWellFormedXml(stringsMerged, stringsFile.name)
    stringsFile.writeText(stringsMerged)

    val arraysFile = get("res/values/arrays.xml", true)
    val arrays = arraysFile.readText()

    if ("@string/${admittedIds.first()}" in arrays) return

    val sentinelName = Regex("""<string name="([\w.]+)"[^>]*>$SENTINEL_ID</string>""")
        .find(stringsMerged)?.groupValues?.get(1)
        ?: error("\"$SENTINEL_ID\" not among Gboard's strings — the sentinel moved")
    val sentinelRef = "@string/$sentinelName"

    val blocks = Regex("""<array name="([^"]+)">(.*?)</array>""", RegexOption.DOT_MATCHES_ALL)
        .findAll(arrays).toList()
    val holders = blocks.filter { sentinelRef in it.groupValues[2] }
    require(holders.size == 1) {
        "expected exactly one string array containing $sentinelRef, found ${holders.size}"
    }
    val holder = holders.single()
    val itemLines = admittedIds.joinToString("\n") { "    <item>@string/$it</item>" }
    val widened = holder.value.replace("</array>", "$itemLines\n  </array>")
    val merged = arrays.replace(holder.value, widened)
    assertWellFormedXml(merged, arraysFile.name)
    arraysFile.writeText(merged)
}

private fun assertWellFormedXml(xml: String, where: String) {
    try {
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(xml.byteInputStream())
    } catch (e: Exception) {
        throw IllegalStateException("$where is not well-formed XML: ${e.message}", e)
    }
}

private fun spliceValues(fragment: String, existingValues: String, marker: String): String {
    val inner = fragment
        .substringAfter("<resources>", missingDelimiterValue = "")
        .substringBeforeLast("</resources>")
        .replace(Regex("""<!--.*?-->""", RegexOption.DOT_MATCHES_ALL), "")
        .lines().filter { it.isNotBlank() }.joinToString("\n")
        .trim()
    require(inner.isNotEmpty()) { "the values fragment has no entries to merge" }
    require(!inner.contains("<resources")) { "the fragment still carries its <resources> wrapper" }

    require("</resources>" in existingValues) {
        "the decoded values file has no closing </resources> — shape moved"
    }
    if (marker in existingValues) return existingValues
    return existingValues.trimEnd().removeSuffix("</resources>") + "\n" + inner + "\n</resources>\n"
}