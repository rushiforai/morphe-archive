package io.github.slyakotdev.patches.logicgames.pro

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.slyakotdev.patches.logicgames.shared.Constants.COMPATIBILITY_LOGICGAMES_FAMILY

@Suppress("unused")
val qolPatch = patch(
    name = "QoL tweaks",
    description = "Quality-of-life tweaks for the LogicGames family of apps: unlocks all " +
        "puzzle sets without sharing, reviewing or installing other games; removes " +
        "review prompts, the \"More Free Logic Games\" promo and other-game promo " +
        "pages, the \"More free apps\" section at the bottom of the puzzle list, and " +
        "the staggered tile-by-tile reveal animation on puzzle level pages; " +
        "removes Play Games Services (settings row and sign-in); hides the " +
        "dead \"Upgrade to Remove Ads\" and other-games settings rows; stops config " +
        "downloads from the developer's server; makes the puzzle list, Settings and " +
        "Game Services pages follow the dark theme; makes Instructions text fully " +
        "visible instead of truncated lines with a toast; removes the empty ad-slot " +
        "border on board pages; adds \"Hint wait\" and \"Counters\" settings; lets boards " +
        "open without downloaded configuration; fixes buttons that ignored the first tap " +
        "after an app update; and stops offering Resume for solved levels.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)

    dependsOn(unfinishedResume)

    execute {
        val blobFile = resourceFile(ASSEMBLIES_BLOB_PATH)
        val blob = blobFile.readBytes()
        val manifestText = try {
            resourceFile(ASSEMBLIES_MANIFEST_PATH).readBytes().decodeToString()
        } catch (e: Exception) {
            null
        }
        val profile = detectLogicGamesProfile(blob, manifestText)

        enable("hints")

        blobFile.writeBytes(
            editLogicGamesDll(blob) { logicGamesDll ->
                profile.qolStubs.forEach { patchIlMethod(logicGamesDll, it) }
                if (profile.openSwitch != null) {
                    patchOpenGamePuzzleSwitch(logicGamesDll, profile)
                }
                patchPuzzleListMoreApps(logicGamesDll, profile)
                patchTileRevealAnimation(logicGamesDll, profile)
                patchSettingsRows(logicGamesDll, profile)
                patchUpgradeRow(logicGamesDll, profile)
                patchFamilyFixes(logicGamesDll)
                patchHintPopupWording(logicGamesDll, profile)
                patchInstructionsCells(logicGamesDll, profile)
                patchDownloadConfig(logicGamesDll, profile)
                patchAdSlotBorder(logicGamesDll, profile)
                patchDarkListPages(logicGamesDll, profile)
            },
        )
    }
}

// ProgressHelper.OpenGamePuzzle gates later puzzle sets behind sharing /
// reviewing / installing other games (a switch on the set number). Replace the
// switch with pop + branch to the open-puzzle path, unlocking every set. Apps
// without the switch (Parks: Seasons, Town and Country) have no such gate.
private fun patchOpenGamePuzzleSwitch(dll: ByteArray, profile: LogicGamesProfile) {
    val switch = profile.openSwitch ?: return
    val switchOffset = switch.fileOffset
    check(dll[switchOffset].toInt() == 0x45) { // switch
        "Unexpected OpenGamePuzzle switch opcode in ${profile.assemblyName}"
    }
    check(dll.u32le(switchOffset + 1) == switch.count) {
        "Unexpected OpenGamePuzzle switch count in ${profile.assemblyName}"
    }
    val actualTargets = switch.targets.indices.map { dll.u32le(switchOffset + 5 + it * 4) }
    check(actualTargets == switch.targets) {
        "OpenGamePuzzle switch targets do not match the supported build of ${profile.assemblyName}"
    }

    // pop (drop the set number), br to the open-puzzle path, NOP padding.
    val relOperand = switch.openIlOffset - (switch.ilOffset + 6)
    val replacement = byteArrayOf(0x26, 0x38) + ByteArray(4) { (relOperand ushr (it * 8)).toByte() }
    System.arraycopy(replacement, 0, dll, switchOffset, replacement.size)
    dll.fill(0, switchOffset + replacement.size, switchOffset + switch.size)
}

// PuzzleListPage.OnCreate appends a "More free apps/games" header and one
// MenuContentLink row per other game after the puzzle sets. Their taps go to
// the promo navigation stubbed above, so the rows would be dead. Branch over
// the whole block (from the ldloc of the header's ldstr to the ldarg.0 that
// builds the PuzzleListView) and NOP-fill it; the branch point is before/outside
// any foreach try region and the stack is empty at both ends.
private fun patchPuzzleListMoreApps(dll: ByteArray, profile: LogicGamesProfile) {
    val site = profile.moreAppsRemoval
    val expectedHeader = hexToBytes(site.headerLdstrHex)
    check(
        dll.copyOfRange(
            site.headerLdstrFileOffset,
            site.headerLdstrFileOffset + expectedHeader.size,
        ).contentEquals(expectedHeader),
    ) {
        "PuzzleListPage more-apps header does not match the supported build of ${profile.assemblyName}"
    }
    check(dll[site.branchFileOffset].toInt() == 0x07) { // ldloc.1 (the menu list)
        "Unexpected code before more-apps header in ${profile.assemblyName}"
    }
    val targetFileOffset = site.branchFileOffset + (site.targetIlOffset - site.branchIlOffset)
    check(targetFileOffset > site.branchFileOffset && targetFileOffset <= dll.size) {
        "More-apps removal target is outside the DLL of ${profile.assemblyName}"
    }
    val relOperand = site.targetIlOffset - (site.branchIlOffset + 5)
    dll.fill(0, site.branchFileOffset, targetFileOffset)
    dll[site.branchFileOffset] = 0x38 // br
    for (i in 0..3) {
        dll[site.branchFileOffset + 1 + i] = ((relOperand ushr (i * 8)) and 0xFF).toByte()
    }
}

// GameBoardListPage reveals level tiles one at a time: FillGameBoards posts
// DoBoardTilesAction after 40ms, which creates one tile and reposts itself
// after another 40ms (36 tiles ≈ 1.4s per page), and each tile starts at
// alpha 0 and fades in over 600ms (GameBoardPuzzle.FadeIn, stubbed above).
// Zero both PostDelayed delays and start tiles fully opaque so a page (incl.
// via the "More" button) appears instantly; the timer still creates every
// tile in order, just without the stagger/fade.
private fun patchTileRevealAnimation(dll: ByteArray, profile: LogicGamesProfile) {
    val site = profile.tileAnimation
    site.delayFileOffsets.forEach { offset ->
        val expected = hexToBytes("1f28") // ldc.i4.s 40
        check(
            dll.copyOfRange(offset, offset + expected.size).contentEquals(expected),
        ) {
            "Tile reveal delay does not match the supported build of ${profile.assemblyName}"
        }
        dll[offset + 1] = 0x00 // ldc.i4.s 0
    }
    val expectedAlpha = hexToBytes("2200000000") // ldc.r4 0.0
    check(
        dll.copyOfRange(site.alphaFileOffset, site.alphaFileOffset + expectedAlpha.size)
            .contentEquals(expectedAlpha),
    ) {
        "Tile initial alpha does not match the supported build of ${profile.assemblyName}"
    }
    System.arraycopy(
        hexToBytes("220000803f"), // ldc.r4 1.0
        0,
        dll,
        site.alphaFileOffset,
        expectedAlpha.size,
    )
}

// Settings rows: dead rows (Play Games Services, "More Free Logic Games" and the
// other-games links) become Separator entries in the embedded types array with
// their title/description strings blanked, matching the existing blank
// separator rows. The former "Upgrade to Remove Ads" row (or the Play Games row
// where that is missing) loses its title, description and icon the same way.
private fun patchSettingsRows(dll: ByteArray, profile: LogicGamesProfile) {
    val site = profile.settings
    val actualTypes = site.expectedTypes.indices.map {
        dll.u32le(site.typesFileOffset + it * 4)
    }
    check(actualTypes == site.expectedTypes) {
        "Settings types array does not match the supported build of ${profile.assemblyName}"
    }
    site.separatorRows.forEach { row ->
        dll.putU32le(site.typesFileOffset + row * 4, site.separatorValue)
    }
    // Hint wait is a native Android selector above the list (Play.hints), because the
    // game's own cycle rows all store the same value as Tap sound.
    dll.putU32le(site.typesFileOffset + site.upgradeRow * 4, site.separatorValue)

    // The token for "" in this app's #US heap (varies per app; token 1 is not
    // the empty string in most of them).
    val emptyStringToken = hexToBytes(site.emptyStringTokenHex)
    site.emptiedStrings.forEach { (offset, expectedHex) ->
        val expected = hexToBytes(expectedHex)
        check(
            dll.copyOfRange(offset, offset + expected.size).contentEquals(expected),
        ) {
            "Unexpected settings string at file offset 0x${offset.toString(16)} in ${profile.assemblyName}"
        }
        System.arraycopy(emptyStringToken, 0, dll, offset + 1, emptyStringToken.size)
    }
}

private fun patchUpgradeRow(dll: ByteArray, profile: LogicGamesProfile) {
    val site = profile.settings
    overwriteHeapString(dll, site.upgradeTitleHeapOffset, site.upgradeTitleExpected, "")
    overwriteHeapString(dll, site.upgradeDescHeapOffset, site.upgradeDescExpected, "")

    val expectedImage = hexToBytes(site.upgradeImageHex)
    check(
        dll.copyOfRange(site.upgradeImageFileOffset, site.upgradeImageFileOffset + expectedImage.size)
            .contentEquals(expectedImage),
    ) {
        "Settings hint-row image ldstr does not match the supported build of ${profile.assemblyName}"
    }
    System.arraycopy(hexToBytes(site.emptyStringTokenHex), 0, dll, site.upgradeImageFileOffset + 1, 4)
}

// The first-hint pop-up ("Quick note: this button can give you hints every
// 2 minutes...") hard-codes the original fixed interval. Point it at the
// Hint wait setting added above. This edit lives in QoL tweaks together with
// that setting: without this patch there is neither the setting nor the
// wording change, so the original text stays accurate for its behaviour.
private const val HINT_POPUP_OLD =
    "Quick note: this button can give you hints every 2 minutes. If you are trying to " +
        "earn the super 'hint-less' achievement, you should disable hints in the settings. " +
        "Do you still want a hint ?"
private const val HINT_POPUP_NEW =
    "Change Hint wait in Settings to choose how often you can get a hint. Would you like a hint now?"

private fun patchHintPopupWording(dll: ByteArray, profile: LogicGamesProfile) =
    overwriteHeapString(dll, profile.hintPopupHeapOffset, HINT_POPUP_OLD, HINT_POPUP_NEW)

internal fun overwriteHeapString(dll: ByteArray, fileOffset: Int, expected: String, replacement: String) {
    val oldBytes = expected.toByteArray(Charsets.UTF_16LE)
    // #US heap lengths are ECMA compressed unsigned integers (value = text bytes
    // + terminator): 1 byte if < 0x80, 2 bytes (0x80 marker) if < 0x4000, else 4.
    val firstByte = dll[fileOffset].toInt() and 0xFF
    val headerSize: Int
    val oldValue: Int
    when {
        firstByte and 0x80 == 0 -> {
            headerSize = 1
            oldValue = firstByte
        }
        firstByte and 0xC0 == 0x80 -> {
            headerSize = 2
            oldValue = ((firstByte and 0x3F) shl 8) or (dll[fileOffset + 1].toInt() and 0xFF)
        }
        firstByte and 0xE0 == 0xC0 -> {
            headerSize = 4
            oldValue = ((firstByte and 0x1F) shl 24) or
                ((dll[fileOffset + 1].toInt() and 0xFF) shl 16) or
                ((dll[fileOffset + 2].toInt() and 0xFF) shl 8) or
                (dll[fileOffset + 3].toInt() and 0xFF)
        }
        else -> error("Unsupported heap string length encoding for '$expected'")
    }
    check(oldValue == oldBytes.size + 1) {
        "Heap string length mismatch for '$expected'"
    }
    val textOffset = fileOffset + headerSize
    check(
        dll.copyOfRange(textOffset, textOffset + oldBytes.size).contentEquals(oldBytes),
    ) {
        "Heap string '$expected' does not match the supported build"
    }
    val newBytes = replacement.toByteArray(Charsets.UTF_16LE)
    val newValue = newBytes.size + 1
    check(newValue <= oldValue) { "Replacement heap string too long: $replacement" }
    // Re-encode the length in the same number of bytes as the original header.
    when (headerSize) {
        1 -> {
            check(newValue < 0x80) { "Replacement heap string needs a wider length encoding" }
            dll[fileOffset] = newValue.toByte()
        }
        2 -> {
            check(newValue < 0x4000) { "Replacement heap string needs a wider length encoding" }
            dll[fileOffset] = (0x80 or ((newValue shr 8) and 0x3F)).toByte()
            dll[fileOffset + 1] = (newValue and 0xFF).toByte()
        }
        else -> {
            dll[fileOffset] = (0xC0 or ((newValue shr 24) and 0x1F)).toByte()
            dll[fileOffset + 1] = ((newValue shr 16) and 0xFF).toByte()
            dll[fileOffset + 2] = ((newValue shr 8) and 0xFF).toByte()
            dll[fileOffset + 3] = (newValue and 0xFF).toByte()
        }
    }
    System.arraycopy(newBytes, 0, dll, textOffset, newBytes.size)
    dll.fill(0, textOffset + newBytes.size, textOffset + oldValue)
}

// Instructions list cells cap text at 2 lines (SetMaxLines(2) in the cell
// constructor), truncating longer instructions; tapping the "only one solution"
// item also pops a long toast that Android truncates. Remove the line cap
// (pop over the ldc+callvirt) and drop the toast call (pop per argument). Item
// 5's text is also replaced with the full note string (the toast's existing
// ldstr token in tableView_ItemClick) so the note is simply visible in the list.
private fun patchInstructionsCells(dll: ByteArray, profile: LogicGamesProfile) {
    val site = profile.instructions

    // InstructionsListViewItemCell..ctor: ldc.i4.2 + callvirt SetMaxLines. The
    // segment starts at ldc.i4.2, so only the textView loaded for the call is
    // on the stack: discard it with a single pop.
    val expectedMaxLines = hexToBytes(site.maxLinesHex)
    check(
        dll.copyOfRange(site.maxLinesFile, site.maxLinesFile + expectedMaxLines.size)
            .contentEquals(expectedMaxLines),
    ) {
        "Instructions SetMaxLines call does not match the supported build of ${profile.assemblyName}"
    }
    val skipMaxLines = byteArrayOf(0x26, 0x00, 0x00, 0x00, 0x00, 0x00) // pop, nop x5
    System.arraycopy(skipMaxLines, 0, dll, site.maxLinesFile, skipMaxLines.size)

    // InstructionsPage.tableView_ItemClick: call ShowAlert (skipped by popping
    // its arguments).
    val expectedShowAlert = hexToBytes(site.showAlertHex)
    check(
        dll.copyOfRange(site.showAlertFile, site.showAlertFile + expectedShowAlert.size)
            .contentEquals(expectedShowAlert),
    ) {
        "Instructions ShowAlert call does not match the supported build of ${profile.assemblyName}"
    }
    val skipShowAlert = ByteArray(expectedShowAlert.size) { index ->
        if (index < site.showAlertPops) 0x26 else 0x00
    } // pop xN, nop x(5-N)
    System.arraycopy(skipShowAlert, 0, dll, site.showAlertFile, skipShowAlert.size)

    // InstructionsPage..cctor: instructionsString[5] ldstr ("Each puzzle has
    // only one correct solution ...") -> point it at the note string instead
    // (token from tableView_ItemClick's ldstr).
    val expectedItemText = hexToBytes(site.itemTextHex)
    check(
        dll.copyOfRange(site.itemTextFile, site.itemTextFile + expectedItemText.size)
            .contentEquals(expectedItemText),
    ) {
        "Instructions item text does not match the supported build of ${profile.assemblyName}"
    }
    System.arraycopy(hexToBytes(site.noteTokenHex), 0, dll, site.itemTextFile + 1, 4)
}

// DownloadHelper.DownloadConfigFile fetches the developer's config/news XML.
// Drop the GetWebAddress call (pop the url and date arguments); the cached
// config (if any) is still loaded by Init, and getters already handle absence.
private fun patchDownloadConfig(dll: ByteArray, profile: LogicGamesProfile) {
    val expectedCall = hexToBytes(profile.downloadHex)
    check(
        dll.copyOfRange(profile.downloadFile, profile.downloadFile + expectedCall.size)
            .contentEquals(expectedCall),
    ) {
        "DownloadConfigFile GetWebAddress call does not match the supported build of ${profile.assemblyName}"
    }
    val skipCall = byteArrayOf(0x26, 0x26, 0x00, 0x00, 0x00) // pop, pop, nop x3
    System.arraycopy(skipCall, 0, dll, profile.downloadFile, skipCall.size)
}

// BaseBoardPage.BuildMainInterface draws a 1px border around the (now empty)
// ad container. Set its border width to 0 so the empty slot is invisible
// against the black background. The slot's height is kept: collapsing it
// would break the quick-input panel, which sizes itself from the container.
private fun patchAdSlotBorder(dll: ByteArray, profile: LogicGamesProfile) {
    val widthOffset = profile.borderWidthFile
    val context = hexToBytes(profile.borderContextHex)
    check(
        dll.copyOfRange(widthOffset - 5, widthOffset + 6).contentEquals(context),
    ) {
        "AdViewContainer border setup does not match the supported build of ${profile.assemblyName}"
    }
    dll[widthOffset] = 0x16 // ldc.i4.0 (was ldc.i4.1)
}

// The puzzle list, Settings and Game Services pages hardcode light colours:
// AllColoursHelper's brush getters return Color.Black/White/DarkGray directly
// (instead of the theme-aware AppDelegate brushes), PuzzleListView paints
// itself Color.White, and PuzzleListItem/HeaderItem use Color.Black/Gray/
// LightGray/DarkGray. Point each colour call at the matching AppDelegate
// brush getter (same signature, same-size call token swap). In the light
// theme these return the same colours as before; in the dark theme the pages
// become black-background with white/light-grey text like the rest of the app.
private fun patchDarkListPages(dll: ByteArray, profile: LogicGamesProfile) {
    profile.darkSwaps.forEach { swap ->
        val expected = hexToBytes(swap.expectedHex)
        val replacement = hexToBytes(swap.replacementHex)
        check(replacement.size == expected.size) {
            "Dark token swap size mismatch at 0x${swap.fileOffset.toString(16)}"
        }
        check(
            dll.copyOfRange(swap.fileOffset, swap.fileOffset + expected.size)
                .contentEquals(expected),
        ) {
            "Colour call at file offset 0x${swap.fileOffset.toString(16)} does not match the supported build of ${profile.assemblyName}"
        }
        System.arraycopy(replacement, 0, dll, swap.fileOffset, replacement.size)
    }
}
