package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOOK = "Lapp/voidhack/extension/applemusic/playlist/ClassicPlaylistArtwork;"
private const val COVER_ARTWORK_RECIPE = "Lcom/apple/android/music/model/CoverArtworkRecipe;"
private const val PLAYLIST_MODEL = "Lcom/apple/android/music/mediaapi/models/Playlist;"
private const val ARTWORK_VARIANT_TYPE = "Lcom/apple/android/music/model/ArtworkVariantType;"
private const val NEW_PLAYLIST_CONTROLLER =
    "Lcom/apple/android/music/collection/mediaapi/controller/NewPlaylistPageController;"
private const val PLAYLIST_PAGE_CONTROLLER =
    "Lcom/apple/android/music/collection/mediaapi/controller/PlaylistPageController;"
private const val PLAYLIST_EDIT_VIEW_MODEL =
    "Lcom/apple/android/music/collection/mediaapi/viewmodel/PlaylistEditViewModel;"
private const val PLAYLIST_EDIT_COVER_FRAGMENT =
    "Lcom/apple/android/music/collection/mediaapi/fragment/PlaylistEditCoverFragment;"

private object PlaylistSessionSetCoverArtworkRecipe : Fingerprint(
    parameters = listOf(COVER_ARTWORK_RECIPE),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = COVER_ARTWORK_RECIPE,
            name = "pack",
            parameters = listOf(),
            returnType = "Ljava/lang/String;",
        ),
        methodCall(name = "setPlaylistProperty"),
    ),
)

private object NewPlaylistInitialCoverPager : Fingerprint(
    name = "invoke",
    parameters = listOf(),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            definingClass = NEW_PLAYLIST_CONTROLLER,
            name = "getSession",
            parameters = listOf(),
        ),
        methodCall(
            name = "playlistPersistentID",
            parameters = listOf(),
            returnType = "J",
        ),
        methodCall(
            definingClass = NEW_PLAYLIST_CONTROLLER,
            name = "access\$getCurrentGeneratedArt\$p",
            returnType = "I",
        ),
    ),
)

private object PlaylistEditGetDefaultCover : Fingerprint(
    definingClass = PLAYLIST_EDIT_VIEW_MODEL,
    name = "getDefaultCover",
    parameters = listOf(),
)

private object PlaylistEditSaveExpression : Fingerprint(
    definingClass = PLAYLIST_EDIT_VIEW_MODEL,
    name = "savePlaylistExpression",
    returnType = "V",
    filters = listOf(
        string("0.0"),
        string("0.1"),
    ),
)

private object PlaylistEditCoverSaveAction : Fingerprint(
    name = "invoke",
    parameters = listOf(),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(
            definingClass = PLAYLIST_EDIT_VIEW_MODEL,
            name = "getCurrentCoverIndex",
            parameters = listOf(),
            returnType = "I",
        ),
        methodCall(
            definingClass = PLAYLIST_EDIT_VIEW_MODEL,
            name = "setCoverSelected",
            parameters = listOf("I"),
            returnType = "V",
        ),
    ),
)

private object PlaylistPageCreateArtworkRecipeCover : Fingerprint(
    definingClass = PLAYLIST_PAGE_CONTROLLER,
    name = "createArtworkRecipeCover",
    parameters = listOf(PLAYLIST_MODEL, COVER_ARTWORK_RECIPE),
    returnType = "V",
)

private object PlaylistPagePopulateNonUberArtwork : Fingerprint(
    definingClass = PLAYLIST_PAGE_CONTROLLER,
    name = "populateNonUberArtwork",
    parameters = listOf(PLAYLIST_MODEL, "Ljava/lang/String;", ARTWORK_VARIANT_TYPE),
    returnType = "V",
)

@Suppress("unused")
val classicPlaylistArtworkPatch = bytecodePatch(
    name = "Classic playlist collage artwork",
    description = "Creates new playlists with the classic 4-up track collage artwork instead of auto-generated title-gradient covers, while keeping custom photo uploads and manual cover style selection.",
    default = false,
) {
    compatibleWith(appleMusicCompatibility)
    extendWith("extensions/extension.mpe")

    execute {
        blockDeferredRecipeWrite(PlaylistSessionSetCoverArtworkRecipe.method)
        defaultNewPlaylistPagerToClassicSlot(NewPlaylistInitialCoverPager.method)
        disableDefaultExpressionCover(PlaylistEditGetDefaultCover.method)
        normalizeEmptyCustomArtworkOnSave(PlaylistEditSaveExpression.method)
        preserveClassicSlotOnCoverEditorSave(PlaylistEditCoverSaveAction.method)
        blockDeferredRecipeAutoGeneration(PlaylistPageCreateArtworkRecipeCover.method)
        allowFourUpForDeferredRecipe(PlaylistPagePopulateNonUberArtwork.method)
    }
}

private fun blockDeferredRecipeWrite(method: MutableMethod) {
    val impl = checkNotNull(method.implementation)
    val insns = impl.instructions
    val sgetMatches = insns.withIndex().filter { (_, insn) ->
        insn.opcode == Opcode.SGET_OBJECT &&
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.name == "PLAYLIST_COVER_ARTWORK_RECIPE"
    }
    check(sgetMatches.size == 1) {
        "Expected single PLAYLIST_COVER_ARTWORK_RECIPE load in ${method.definingClass}->${method.name}, found ${sgetMatches.size}"
    }
    val (sgetIdx, sgetInsn) = sgetMatches.single()
    check(sgetInsn.location.labels.isEmpty()) {
        "Unexpected jump label on PLAYLIST_COVER_ARTWORK_RECIPE load in ${method.definingClass}->${method.name}"
    }
    val scratchReg = method.formatRegister((sgetInsn as OneRegisterInstruction).registerA)
    method.addInstructionsWithLabels(
        sgetIdx,
        """
            invoke-virtual/range {p1 .. p1}, $COVER_ARTWORK_RECIPE->getVersion()Ljava/lang/String;
            move-result-object $scratchReg
            invoke-static/range {$scratchReg .. $scratchReg}, $HOOK->isDeferredRecipeVersion(Ljava/lang/String;)Z
            move-result $scratchReg
            if-eqz $scratchReg, :voidhack_allow_recipe
            return-void
        """,
        ExternalLabel("voidhack_allow_recipe", method.getInstruction(sgetIdx)),
    )
}

private fun defaultNewPlaylistPagerToClassicSlot(method: MutableMethod) {
    val insns = method.instructions.toList()
    val matches = mutableListOf<Pair<Int, String>>()
    for (i in 0..insns.size - 8) {
        if (!insns[i].isMethodCall(NEW_PLAYLIST_CONTROLLER, "access\$getCurrentGeneratedArt\$p")) continue
        if (insns[i + 1].opcode != Opcode.MOVE_RESULT) continue
        val negOneInsn = insns[i + 2] as? NarrowLiteralInstruction ?: continue
        if (negOneInsn.narrowLiteral != -1) continue
        if (insns[i + 3].opcode != Opcode.IF_NE) continue
        val gotoOpcode = insns[i + 4].opcode
        if (gotoOpcode != Opcode.GOTO && gotoOpcode != Opcode.GOTO_16 && gotoOpcode != Opcode.GOTO_32) continue
        if (!insns[i + 5].isMethodCall(NEW_PLAYLIST_CONTROLLER, "access\$getCurrentGeneratedArt\$p")) continue
        if (insns[i + 6].opcode != Opcode.MOVE_RESULT) continue
        if (insns[i + 7].opcode != Opcode.IPUT) continue

        val ifTargetIdx = (insns[i + 3] as BuilderOffsetInstruction).target.location.index
        val gotoTargetIdx = (insns[i + 4] as BuilderOffsetInstruction).target.location.index
        if (ifTargetIdx != i + 5 || gotoTargetIdx != i + 7) continue

        val storeReg = method.formatRegister((insns[i + 7] as TwoRegisterInstruction).registerA)
        matches.add(i + 4 to storeReg)
    }
    check(matches.size == 1) {
        "Expected single new-playlist default pager index fallback in ${method.definingClass}->${method.name}, found ${matches.size}"
    }
    val (gotoIdx, storeReg) = matches.single()
    method.addInstruction(gotoIdx, "const/16 $storeReg, 0x0")
}

private fun disableDefaultExpressionCover(method: MutableMethod) {
    check(checkNotNull(method.implementation).registerCount >= 2) {
        "Unexpected register count in ${method.definingClass}->${method.name}"
    }
    method.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return-object v0
        """,
    )
}

private fun normalizeEmptyCustomArtworkOnSave(method: MutableMethod) {
    val insns = method.instructions.toList()
    val matches = mutableListOf<Pair<Int, String>>()
    for (i in 0 until insns.size - 1) {
        val insn = insns[i]
        if (insn.opcode != Opcode.IGET_OBJECT) continue
        val fieldRef = (insn as ReferenceInstruction).reference as? FieldReference ?: continue
        if (fieldRef.type != "Ljava/util/List;") continue
        val next = insns[i + 1]
        if (next.opcode != Opcode.IF_EQZ) continue
        val listRegNum = (insn as TwoRegisterInstruction).registerA
        if ((next as OneRegisterInstruction).registerA != listRegNum) continue
        matches.add(i + 1 to method.formatRegister(listRegNum))
    }
    check(matches.size == 1) {
        "Expected single legacyArtwork null check in ${method.definingClass}->${method.name}, found ${matches.size}"
    }
    val (insertIdx, listReg) = matches.single()
    method.addInstructions(
        insertIdx,
        """
            invoke-static/range {$listReg .. $listReg}, $HOOK->normalizeCustomArtworkUrls(Ljava/util/List;)Ljava/util/List;
            move-result-object $listReg
        """,
    )
}

private fun preserveClassicSlotOnCoverEditorSave(method: MutableMethod) {
    val impl = checkNotNull(method.implementation)
    val insns = impl.instructions

    val currentCoverIdx = insns.withIndex()
        .filter { (_, insn) -> insn.isMethodCall(PLAYLIST_EDIT_VIEW_MODEL, "getCurrentCoverIndex") }
        .singleOrNull()?.index
        ?: error("Expected single getCurrentCoverIndex() call in ${method.definingClass}->${method.name}")

    check(insns[currentCoverIdx + 1].opcode == Opcode.MOVE_RESULT && insns[currentCoverIdx + 2].opcode == Opcode.IF_NEZ) {
        "Unexpected instruction sequence after getCurrentCoverIndex() in ${method.definingClass}->${method.name}"
    }
    val guardIdx = currentCoverIdx + 2
    val afterZeroIdx = (insns[guardIdx] as BuilderOffsetInstruction).target.location.index

    val setCoverIdx = (guardIdx + 1 until afterZeroIdx).singleOrNull { i ->
        insns[i].isMethodCall(PLAYLIST_EDIT_VIEW_MODEL, "setCoverSelected")
    } ?: error("Expected single setCoverSelected(I) call inside cover-index-0 block of ${method.definingClass}->${method.name}")

    val saveCallIdx = (setCoverIdx + 1 until afterZeroIdx).singleOrNull { i ->
        val insn = insns[i]
        if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return@singleOrNull false
        val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: return@singleOrNull false
        ref.definingClass == PLAYLIST_EDIT_COVER_FRAGMENT &&
            ref.returnType == "V" &&
            ref.parameterTypes.size == 4 &&
            ref.parameterTypes[0] == PLAYLIST_EDIT_COVER_FRAGMENT &&
            ref.parameterTypes[1] == "Ljava/lang/String;" &&
            ref.parameterTypes[2] == "Ljava/lang/String;"
    } ?: error("Expected single PlaylistEditCoverFragment save helper call in ${method.definingClass}->${method.name}")

    check(saveCallIdx + 1 == afterZeroIdx) {
        "Expected cover-index-0 save helper to fall through to afterZeroIdx in ${method.definingClass}->${method.name}"
    }
    check(insns[saveCallIdx].location.labels.isEmpty()) {
        "Unexpected jump label on save helper call in ${method.definingClass}->${method.name}"
    }

    val listNullCheckIdx = (guardIdx + 1 until setCoverIdx).singleOrNull { i ->
        if (insns[i].opcode != Opcode.IF_EQZ) return@singleOrNull false
        val targetIdx = (insns[i] as BuilderOffsetInstruction).target.location.index
        targetIdx in (setCoverIdx + 1)..saveCallIdx
    } ?: error("Expected single covers list null check jumping to direct save in ${method.definingClass}->${method.name}")
    val directSaveLabel = (insns[listNullCheckIdx] as BuilderOffsetInstruction).target

    val unitSgetIdx = (afterZeroIdx until minOf(insns.size - 1, afterZeroIdx + 8)).singleOrNull { i ->
        insns[i].opcode == Opcode.SGET_OBJECT &&
            ((insns[i] as ReferenceInstruction).reference as? FieldReference)?.type == "Lkotlin/Unit;" &&
            insns[i + 1].opcode == Opcode.RETURN_OBJECT
    } ?: error("Expected Lkotlin/Unit; return after save block in ${method.definingClass}->${method.name}")
    val unitSget = insns[unitSgetIdx]
    val unitFieldRef = (unitSget as ReferenceInstruction).reference as FieldReference
    val unitReg = method.formatRegister((unitSget as OneRegisterInstruction).registerA)

    val saveCallSmali = method.formatInvokeStatic(insns[saveCallIdx])

    // 1. Return Unit immediately after direct index-0 save so saveClicked is not toggled on page 0.
    // Insert at saveCallIdx (unlabeled) and drop the duplicate original so labels on afterZeroIdx stay intact.
    method.addInstructions(
        saveCallIdx,
        """
            $saveCallSmali
            sget-object $unitReg, ${unitFieldRef.definingClass}->${unitFieldRef.name}:${unitFieldRef.type}
            return-object $unitReg
        """,
    )
    method.removeInstruction(saveCallIdx + 3)

    // 2. Always branch straight to direct save when cover index is 0 instead of forcing setCoverSelected(1).
    impl.replaceInstruction(listNullCheckIdx, BuilderInstruction20t(Opcode.GOTO_16, directSaveLabel))
}

private fun blockDeferredRecipeAutoGeneration(method: MutableMethod) {
    check(method.formatRegister(0) == "v0") {
        "Expected local register v0 in ${method.definingClass}->${method.name}"
    }
    method.addInstructionsWithLabels(
        0,
        """
            if-nez p2, :voidhack_check_recipe_version
            return-void
            :voidhack_check_recipe_version
            invoke-virtual/range {p2 .. p2}, $COVER_ARTWORK_RECIPE->getVersion()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, $HOOK->isDeferredRecipeVersion(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :voidhack_allow_recipe_cover
            return-void
        """,
        ExternalLabel("voidhack_allow_recipe_cover", method.getInstruction(0)),
    )
}

private fun allowFourUpForDeferredRecipe(method: MutableMethod) {
    val impl = checkNotNull(method.implementation)
    val insns = impl.instructions
    val matches = insns.withIndex().filter { (index, insn) ->
        insn.isMethodCall(COVER_ARTWORK_RECIPE, "getVersion") &&
            index + 1 < insns.size &&
            insns[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT
    }
    check(matches.size == 1) {
        "Expected single CoverArtworkRecipe.getVersion() call in ${method.definingClass}->${method.name}, found ${matches.size}"
    }
    val moveIdx = matches.single().index + 1
    check(moveIdx + 1 < insns.size && insns[moveIdx + 1].location.labels.isEmpty()) {
        "Unexpected label after CoverArtworkRecipe.getVersion() move-result in ${method.definingClass}->${method.name}"
    }
    val versionReg = method.formatRegister((insns[moveIdx] as OneRegisterInstruction).registerA)
    method.addInstructions(
        moveIdx + 1,
        """
            invoke-static/range {$versionReg .. $versionReg}, $HOOK->sanitizeRecipeVersion(Ljava/lang/String;)Ljava/lang/String;
            move-result-object $versionReg
        """,
    )
}

private fun Instruction.isMethodCall(definingClass: String, name: String): Boolean {
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == definingClass && ref.name == name
}

private fun MutableMethod.formatRegister(register: Int): String {
    val paramRegisters = parameterTypes.sumOf { type -> if (type == "J" || type == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val localCount = checkNotNull(implementation).registerCount - paramRegisters
    return if (register < localCount) "v$register" else "p${register - localCount}"
}

private fun MutableMethod.formatInvokeStatic(insn: Instruction): String {
    val ref = (insn as ReferenceInstruction).reference as MethodReference
    val sig = "${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}"
    return when (insn.opcode) {
        Opcode.INVOKE_STATIC -> {
            val five = insn as FiveRegisterInstruction
            val rawRegs = listOf(five.registerC, five.registerD, five.registerE, five.registerF, five.registerG)
                .take(five.registerCount)
            val regs = rawRegs.joinToString(", ") { formatRegister(it) }
            "invoke-static {$regs}, $sig"
        }

        Opcode.INVOKE_STATIC_RANGE -> {
            val range = insn as RegisterRangeInstruction
            val start = formatRegister(range.startRegister)
            val end = formatRegister(range.startRegister + range.registerCount - 1)
            "invoke-static/range {$start .. $end}, $sig"
        }

        else -> error("Unsupported invoke-static opcode: ${insn.opcode}")
    }
}
