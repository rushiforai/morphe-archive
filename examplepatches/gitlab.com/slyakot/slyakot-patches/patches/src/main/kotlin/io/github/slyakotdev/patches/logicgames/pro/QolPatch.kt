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
        "border on board pages; and adds an in-app \"Hint wait\" setting (minutes " +
        "between hints; it shares its value with the tap-sound selection, which " +
        "uses the same cycle control), and updates the first-hint pop-up wording to " +
        "reference that setting instead of the original fixed 2 minutes.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_LOGICGAMES_FAMILY)

    execute {
        val blobFile = resourceFile(ASSEMBLIES_BLOB_PATH)
        val blob = blobFile.readBytes()
        val manifestText = try {
            resourceFile(ASSEMBLIES_MANIFEST_PATH).readBytes().decodeToString()
        } catch (e: Exception) {
            null
        }
        val profile = detectLogicGamesProfile(blob, manifestText)

        blobFile.writeBytes(
            editLogicGamesDll(blob) { logicGamesDll ->
                profile.qolStubs.forEach { patchIlMethod(logicGamesDll, it) }
                if (profile.openSwitch != null) {
                    patchOpenGamePuzzleSwitch(logicGamesDll, profile)
                }
                patchMoreGamesPromoButton(logicGamesDll, profile)
                patchPuzzleListMoreApps(logicGamesDll, profile)
                patchTileRevealAnimation(logicGamesDll, profile)
                patchGiveHintRuntime(logicGamesDll, profile)
                patchSettingsRows(logicGamesDll, profile)
                patchCycleTextPositionChecks(logicGamesDll, profile)
                patchHintWaitRow(logicGamesDll, profile)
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

// MainActivity.StartButtonsAnimation fades the roundButtons[4] promo button in.
// Replace its Alpha animation call segment with set_Visibility(GONE) on the same
// button (the segment starts ldarg.0, ldfld roundButtons, ldc.i4.4, ldelem.ref).
private fun patchMoreGamesPromoButton(dll: ByteArray, profile: LogicGamesProfile) {
    val promo = profile.promo
    val segmentOffset = promo.fileOffset
    val original = hexToBytes(promo.segmentHex)
    check(original.size >= 15 && original[0].toInt() == 0x02 && original[6].toInt() == 0x1A &&
        (original[7].toInt() and 0xFF) == 0x9A) {
        "Unexpected promo button segment in ${profile.assemblyName}"
    }
    check(
        dll.copyOfRange(segmentOffset, segmentOffset + original.size).contentEquals(original),
    ) {
        "StartButtonsAnimation promo segment does not match the supported build of ${profile.assemblyName}"
    }
    val replacement = original.copyOfRange(0, 8) +
        byteArrayOf(0x1F, 0x08) + hexToBytes(promo.setVisibilityHex) +
        ByteArray(original.size - 15)
    check(replacement.size == original.size) { "Replacement segment length mismatch" }
    System.arraycopy(replacement, 0, dll, segmentOffset, replacement.size)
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

// In-app Hint wait setting: a dead settings row becomes a CycleText item cycling
// 0..8 minutes ("no", "1" ... "8", the same values array the tap-sound row
// uses). Tapping either cycle row stores the selected index in
// AppDelegate.ClickSound (the shared CycleText handler), so the hint wait and
// the tap-sound selection share one value — changing one changes the other.
// GiveHint (or its get_SecondsBeforeNextHint helper) reads that value at
// runtime instead of the baked 2-minute constant. The fresh-install default
// ClickSound is changed 3 -> 0 so new installs start with instant hints
// (existing installs keep their stored value, which becomes their hint wait).
private fun patchGiveHintRuntime(dll: ByteArray, profile: LogicGamesProfile) {
    val site = profile.giveHint
    when (site.variant) {
        GiveHintVariant.LG1 -> patchGiveHintLg1(dll)
        GiveHintVariant.HELPER -> {
            // get_SecondsBeforeNextHint at IL 0x36: brtrue.s (bonanza -> 1 min),
            // ldc.i4.2, br.s, ldc.i4.1, stloc.2, ldloc.2. Replace with the
            // configured ClickSound minutes (the bonanza 1-minute case is
            // superseded by the user's setting, as in LogicGames 1.2.4.2).
            val segmentOffset = site.segmentFile
            val expectedSegment = hexToBytes("2d03182b01170c08")
            check(
                dll.copyOfRange(segmentOffset, segmentOffset + expectedSegment.size)
                    .contentEquals(expectedSegment),
            ) {
                "SecondsBeforeNextHint bonanza segment does not match the supported build of ${profile.assemblyName}"
            }
            // pop the bonanza bool first (the original brtrue.s consumed it).
            val newSegment = byteArrayOf(0x26) + hexToBytes(site.getClickSoundHex) +
                byteArrayOf(0x0C, 0x08) // pop, call get_ClickSound, stloc.2, ldloc.2
            check(newSegment.size == expectedSegment.size) {
                "SecondsBeforeNextHint replacement length mismatch"
            }
            System.arraycopy(newSegment, 0, dll, segmentOffset, newSegment.size)

            // The helper resets the timer when the remaining time exceeds 420s
            // (a clock-skew guard); with waits up to 8 minutes remaining can
            // legitimately reach 480s, so raise the guard to 600s.
            val expectedGuard = hexToBytes(site.guardExpectedHex)
            check(
                dll.copyOfRange(site.guardFile, site.guardFile + expectedGuard.size)
                    .contentEquals(expectedGuard),
            ) {
                "SecondsBeforeNextHint skew guard does not match the supported build of ${profile.assemblyName}"
            }
            System.arraycopy(hexToBytes("2058020000"), 0, dll, site.guardFile, 5) // ldc.i4 600
            patchClickSoundDefault(dll, profile)
        }
        GiveHintVariant.PREFS -> {
            // GiveHint threshold compare (IL 0x33.., 15 bytes): ldloc.1
            // elapsedMin, ldc.r8 2.0, bge.un -> ldloc.1, call get_ClickSound,
            // conv.r8, bge.un (recomputed relative offset), NOPs.
            val getClickSound = hexToBytes(site.getClickSoundHex)
            val expectedThreshold = hexToBytes(site.thresholdExpectedHex)
            check(expectedThreshold.size == 15) { "Unexpected GiveHint threshold segment length" }
            check(
                dll.copyOfRange(site.thresholdFile, site.thresholdFile + expectedThreshold.size)
                    .contentEquals(expectedThreshold),
            ) {
                "GiveHint threshold compare does not match the supported build of ${profile.assemblyName}"
            }
            // bge.un sits at IL 0x3A in the new layout (segment start 0x33 + 7).
            val relOperand = site.thresholdTargetIl - (0x3A + 5)
            val newThreshold = byteArrayOf(0x07) + getClickSound +
                byteArrayOf(0x6C, 0x41) + ByteArray(4) { (relOperand ushr (it * 8)).toByte() } +
                ByteArray(3)
            check(newThreshold.size == expectedThreshold.size) {
                "Threshold segment length mismatch"
            }
            System.arraycopy(newThreshold, 0, dll, site.thresholdFile, newThreshold.size)

            // Remaining seconds (IL 0x65.., 15 bytes): ldc.r8 120, ldloc.s 4
            // (elapsed seconds), sub, conv.i4, stloc.s 5 -> integer compute
            // ClickSound * 60 - (int)elapsedSec.
            val expectedRemaining = hexToBytes(site.remainingExpectedHex)
            check(expectedRemaining.size == 15) { "Unexpected GiveHint remaining segment length" }
            check(
                dll.copyOfRange(site.remainingFile, site.remainingFile + expectedRemaining.size)
                    .contentEquals(expectedRemaining),
            ) {
                "GiveHint remaining-seconds segment does not match the supported build of ${profile.assemblyName}"
            }
            val newRemaining = getClickSound +
                byteArrayOf(0x1F, 0x3C, 0x5A, 0x11, 0x04, 0x69, 0x59, 0x13, 0x05, 0x00)
            check(newRemaining.size == expectedRemaining.size) {
                "Remaining segment length mismatch"
            }
            System.arraycopy(newRemaining, 0, dll, site.remainingFile, newRemaining.size)
            patchClickSoundDefault(dll, profile)
        }
    }
}

private fun patchClickSoundDefault(dll: ByteArray, profile: LogicGamesProfile) {
    val site = profile.giveHint
    val expectedDefault = hexToBytes(site.clickSoundDefaultHex)
    check(
        dll.copyOfRange(site.clickSoundDefaultFile, site.clickSoundDefaultFile + expectedDefault.size)
            .contentEquals(expectedDefault),
    ) {
        "InitializeSettingsDefaults ClickSound default does not match the supported build of ${profile.assemblyName}"
    }
    dll[site.clickSoundDefaultFile] = 0x16 // ldc.i4.0
}

// LogicGames 1.2.4.2's GiveHint layout (handled separately from the other apps):
//  - threshold compare (IL 0x33..0x41): ldloc.1 elapsedMin, call
//    get_ClickSound, conv.r8, bge.un (recomputed relative offset), NOPs.
//  - remaining-seconds (IL 0x5B..0x6F): integer compute ClickSound*60 -
//    (int)elapsedSec, store, then br.s over the clock-skew guard body (its 120s
//    check would misfire for waits over 2 minutes and reset the timer on every
//    early tap; the body becomes dead code).
//  - skew-recompute remaining (IL 0x9F..0xAD): same integer compute.
private fun patchGiveHintLg1(dll: ByteArray) {
    val base = 0x293B4
    val getClickSound = hexToBytes("28cc020006")

    // Threshold compare.
    val thresholdOffset = base + 0x33
    val expectedThreshold = hexToBytes("0723000000000000004041b2010000")
    check(expectedThreshold.size == 15) { "Unexpected GiveHint threshold segment length" }
    check(
        dll.copyOfRange(thresholdOffset, thresholdOffset + expectedThreshold.size)
            .contentEquals(expectedThreshold),
    ) {
        "GiveHint threshold compare does not match supported version 1.2.4.2"
    }
    val newThreshold = byteArrayOf(0x07) + getClickSound +
        byteArrayOf(0x6C, 0x41, 0xB5.toByte(), 0x01, 0x00, 0x00, 0x00, 0x00, 0x00)
    check(newThreshold.size == expectedThreshold.size) { "Threshold segment length mismatch" }
    System.arraycopy(newThreshold, 0, dll, thresholdOffset, newThreshold.size)

    // Remaining seconds, first computation + guard skip.
    val remainingOffset = base + 0x5B
    val expectedRemaining = hexToBytes("230000000000005e4011045969130511051f78313e")
    check(expectedRemaining.size == 21) { "Unexpected GiveHint remaining segment length" }
    check(
        dll.copyOfRange(remainingOffset, remainingOffset + expectedRemaining.size)
            .contentEquals(expectedRemaining),
    ) {
        "GiveHint remaining-seconds segment does not match supported version 1.2.4.2"
    }
    val newRemaining = getClickSound +
        byteArrayOf(0x1F, 0x3C, 0x5A, 0x11, 0x04, 0x69, 0x59, 0x13, 0x05, 0x2B, 0x43, 0x00, 0x00, 0x00, 0x00, 0x00)
    check(newRemaining.size == expectedRemaining.size) { "Remaining segment length mismatch" }
    System.arraycopy(newRemaining, 0, dll, remainingOffset, newRemaining.size)

    // Remaining seconds, clock-skew recomputation.
    val skewOffset = base + 0x9F
    val expectedSkew = hexToBytes("230000000000005e40110459691305")
    check(expectedSkew.size == 15) { "Unexpected GiveHint skew segment length" }
    check(
        dll.copyOfRange(skewOffset, skewOffset + expectedSkew.size)
            .contentEquals(expectedSkew),
    ) {
        "GiveHint skew segment does not match supported version 1.2.4.2"
    }
    val newSkew = getClickSound +
        byteArrayOf(0x1F, 0x3C, 0x5A, 0x11, 0x04, 0x69, 0x59, 0x13, 0x05, 0x00)
    check(newSkew.size == expectedSkew.size) { "Skew segment length mismatch" }
    System.arraycopy(newSkew, 0, dll, skewOffset, newSkew.size)

    // Fresh-install default ClickSound 3 -> 0 (instant hints by default):
    // AppDelegate.InitializeSettingsDefaults ldc.i4.3 before set_ClickSound.
    val defaultOffset = 0x1C8F2
    val expectedDefault = hexToBytes("1928cd020006")
    check(
        dll.copyOfRange(defaultOffset, defaultOffset + expectedDefault.size)
            .contentEquals(expectedDefault),
    ) {
        "InitializeSettingsDefaults ClickSound default does not match supported version 1.2.4.2"
    }
    dll[defaultOffset] = 0x16 // ldc.i4.0
}

// Parks: Seasons and Town and Country hard-code their CycleText rows by
// position in SettingsAdapter.GetView (position 3 = tap sound, position 4 =
// Parks theme): creation and setup both test `position != 3` (bne.un.s) to
// pick the tap-sound branch. Our Hint wait row sits at position 0, so it fell
// through with no view created and crashed in Setup. Widen both tests to
// `position > 3` (bgt.un.s, one opcode byte): positions 0 and 3 take the
// tap-sound branch, position 4 still takes the theme branch. Other apps'
// GetView is generic and has no such sites.
private fun patchCycleTextPositionChecks(dll: ByteArray, profile: LogicGamesProfile) {
    profile.cycleTextFix.opcodeFileOffsets.forEach { offset ->
        check(
            dll[offset - 2].toInt() == 0x03 && // ldarg.1 (position)
                dll[offset - 1].toInt() == 0x19 && // ldc.i4.3
                dll[offset].toInt() == 0x33, // bne.un.s
        ) {
            "CycleText position check does not match the supported build of ${profile.assemblyName}"
        }
        dll[offset] = 0x35 // bgt.un.s
    }
}

// Settings rows: dead rows (Play Games Services, "More Free Logic Games" and the
// other-games links) become Separator entries in the embedded types array with
// their title/description strings blanked, matching the existing blank
// separator rows. One dead row (the former "Upgrade to Remove Ads" row where
// present, otherwise the Play Games row) is repurposed as the Hint wait
// CycleText row: its title and description are shortened in place in the #US
// heap and its icon is blanked.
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
    dll.putU32le(site.typesFileOffset + site.hintRow * 4, site.cycleValue)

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

private fun patchHintWaitRow(dll: ByteArray, profile: LogicGamesProfile) {
    val site = profile.settings
    overwriteHeapString(dll, site.hintTitleHeapOffset, site.hintTitleExpected, "Hint wait")
    overwriteHeapString(dll, site.hintDescHeapOffset, site.hintDescExpected, site.hintDescReplacement)

    val expectedImage = hexToBytes(site.hintImageHex)
    check(
        dll.copyOfRange(site.hintImageFileOffset, site.hintImageFileOffset + expectedImage.size)
            .contentEquals(expectedImage),
    ) {
        "Settings hint-row image ldstr does not match the supported build of ${profile.assemblyName}"
    }
    System.arraycopy(hexToBytes(site.emptyStringTokenHex), 0, dll, site.hintImageFileOffset + 1, 4)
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
    "Quick note: hints follow the 'Hint wait' interval in Settings. If you are trying to " +
        "earn the super 'hint-less' achievement, disable hints in Settings. " +
        "Do you still want a hint ?"

private fun patchHintPopupWording(dll: ByteArray, profile: LogicGamesProfile) {
    check(HINT_POPUP_NEW.toByteArray(Charsets.UTF_16LE).size + 1 <=
        HINT_POPUP_OLD.toByteArray(Charsets.UTF_16LE).size + 1) {
        "Hint pop-up replacement does not fit the original heap allocation"
    }
    overwriteHeapString(dll, profile.hintPopupHeapOffset, HINT_POPUP_OLD, HINT_POPUP_NEW)
}

private fun overwriteHeapString(dll: ByteArray, fileOffset: Int, expected: String, replacement: String) {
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
