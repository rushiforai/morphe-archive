package app.template.patches.mxplayer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.template.patches.shared.Constants.COMPATIBILITY_MX_PLAYER_AD
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val NETWORK_STREAM_MENU_CLASS = "Lapp/template/extension/mxplayer/NetworkStreamMenu;"
private const val NETSTREAM_HISTORY_ACTIVITY =
    "Lcom/mxtech/videoplayer/ad/local/netstream/NetworkStreamHistoryActivity;"
private const val VIEWMODEL_CLASS =
    "Lcom/mxtech/videoplayer/ad/subscriptions/ui/metab/viewmodels/a;"
private const val LOCAL_TILES_CLASS = "Lcom/mxtech/videoplayer/ad/local/tiles/a;"

/** FAB-menu Open File picker request code; must match NetworkStreamMenu.OPEN_FILE_REQUEST. */
private const val OPEN_FILE_REQUEST = 0x7a7a

private val placeInMeTabOption = booleanOption(
    key = "placeInMeTab",
    default = true,
    title = "Place in Me tab",
    description = "Adds a Network Stream tile to the Me tab grid. Tapping it opens the Play Link dialog.",
    required = false,
)

private val fabMenuOption = booleanOption(
    key = "fabMenu",
    default = true,
    title = "mpvRx-style FAB menu",
    description = "The folders FAB opens a speed-dial menu (Open File / Recently Played / Open Link) on every click, styled after mpvRx. Open Link opens the Play Link sheet.",
    required = false,
)

@Suppress("unused")
val bringBackNetworkStreamPatch = bytecodePatch(
    name = "Bring back network stream",
    description = "Restores the offline Network Stream feature: mpvRx-styled Play Link sheet (Cancel / Play + History), optional Me-tab tile, mpvRx-style FAB speed dial, and the chip rename to \"Network Stream\".",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MX_PLAYER_AD)

    placeInMeTabOption()
    fabMenuOption()

    dependsOn(mxIntegrityCorePatch)
    extendWith("extensions/mxplayer.mpe")

    execute {
        val placeInMeTab = placeInMeTabOption.value == true
        val fabMenu = fabMenuOption.value == true

        mxSelections.add("netstream-$placeInMeTab-$fabMenu")
        if (mxAlreadyPatched) return@execute

        // =========================================================================
        // 1. Always-on chip rename: local/tiles/a.g tail — after the static a.k(List)
        //    normalisation call and before `return-object v0`.
        // =========================================================================
        run {
            val tilesClass = mutableClassDefBy(LOCAL_TILES_CLASS)
            val gMethod = tilesClass.requireMethod("g", "Ljava/util/ArrayList;", listOf("Lorg/json/JSONArray;"))
            val gInsns = gMethod.instructions
            val kIdx = gInsns.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null &&
                    ref.definingClass == LOCAL_TILES_CLASS &&
                    ref.name == "k" &&
                    ref.parameterTypes == listOf("Ljava/util/List;")
            }
            if (kIdx < 0) {
                throw PatchException("Network Stream rename: a.k(List) call not found in $LOCAL_TILES_CLASS->g")
            }
            val retIdx = (kIdx + 1 until gInsns.size).firstOrNull { idx ->
                gInsns[idx].opcode == Opcode.RETURN_OBJECT &&
                    (gInsns[idx] as OneRegisterInstruction).registerA == 0
            } ?: throw PatchException("Network Stream rename: return-object v0 not found after a.k in ->g")
            gMethod.addInstructions(
                retIdx,
                "invoke-static {v0}, $NETWORK_STREAM_MENU_CLASS->renameTiles(Ljava/util/List;)V",
            )
        }

        // =========================================================================
        // 2. Me tab (option): inject the "Network Stream" xy1 tile into the viewmodel
        //    item list right before the LiveData setValue that publishes it.
        //    Click path is stock: lrd/td6 -> brd -> LocalMeBaseFragment.k7 -> dialog.
        // =========================================================================
        if (placeInMeTab) {
            val vmClass = mutableClassDefBy(VIEWMODEL_CLASS)
            val dMethod = vmClass.requireMethod("d", "V", emptyList())
            val dInsns = dMethod.instructions
            // Anchor: the final item gate `sget-boolean s26.g; if-nez -> publish`. Every path
            // to the publish (setValue) crosses it, so a single insert there can't be skipped
            // by a relocated branch. The block borrows v1 for the tile, then restores the
            // gate value the original if-nez reads.
            val gateIdx = dInsns.indices.indexOfFirst { idx ->
                val field = (dInsns[idx] as? ReferenceInstruction)?.reference as? FieldReference
                field != null &&
                    field.definingClass == "Ls26;" &&
                    field.name == "g" &&
                    field.type == "Z" &&
                    dInsns.getOrNull(idx + 1)?.opcode == Opcode.IF_NEZ
            }
            if (gateIdx < 0) {
                throw PatchException("Network Stream tile: final item gate not found in $VIEWMODEL_CLASS->d")
            }
            // Tile icon = ic_tile_streams (0x7f08160f): blue globe in the same family as
            // the other Me-tab tile icons (Cloud Drive, Recycle Bin, ...). The previous
            // ic_network_stream (0x7f0814fe) is a white glyph — invisible on the light theme.
            dMethod.addInstructions(
                gateIdx + 1,
                """
                    new-instance v1, Lxy1;
                    const v2, 0x7f08160f
                    const v3, 0x7f12127a
                    const-string v4, "Network Stream"
                    invoke-direct {v1, v4, v2, v3}, Lxy1;-><init>(Ljava/lang/String;II)V
                    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                    sget-boolean v1, Ls26;->g:Z
                """.trimIndent(),
            )

            // k7 "Network Stream" dispatch: nop the stock5-instruction
            // NetworkStreamHistoryActivity$a.a launch and show the Play Link dialog instead.
            val localMeClass = mutableClassDefBy(LOCAL_ME_BASE_FRAGMENT_CLASS)
            val k7Method = localMeClass.requireMethod("k7", "V", listOf("Ljava/lang/String;"))
            val k7Insns = k7Method.instructions
            val sgetIdx = k7Insns.indexOfFirst { insn ->
                val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
                field != null &&
                    field.definingClass == NETSTREAM_HISTORY_ACTIVITY &&
                    field.name == "V"
            }
            if (sgetIdx < 0 || sgetIdx + 5 >= k7Insns.size) {
                throw PatchException("Network Stream dispatch: stock launch block not found in k7")
            }
            val expectedOpcodes = listOf(
                Opcode.SGET_OBJECT,
                Opcode.INVOKE_STATIC,
                Opcode.MOVE_RESULT_OBJECT,
                Opcode.INVOKE_VIRTUAL,
                Opcode.INVOKE_STATIC,
                Opcode.GOTO_16,
            )
            val actualOpcodes = (0..5).map { k7Insns[sgetIdx + it].opcode }
            if (actualOpcodes != expectedOpcodes) {
                throw PatchException("Network Stream dispatch: unexpected k7 opcode sequence $actualOpcodes")
            }
            for (offset in 0..4) {
                k7Method.replaceInstruction(sgetIdx + offset, "nop")
            }
            // The `equals -> if-nez` branch target follows the moved (now nop) sget, so the
            // branch lands on the nop sled; place the dialog call after the sled, right before
            // the original `goto/16 :goto_57`. A null Context is ignored inside show().
            k7Method.addInstructions(
                sgetIdx + 5,
                "invoke-static {v1}, $NETWORK_STREAM_MENU_CLASS->show(Landroid/content/Context;)V",
            )
        }

        // =========================================================================
        // 4. FAB (option): mpvRx-style speed dial on every click (stock FAB artwork kept).
        //    4a. Folders FAB tile click (kt LocalHistoryInfo branch) -> showFab, anchored
        //        on the fragment's FAB view (MediaListFragment.S).
        //    4b. Activity FAB view click (videoplayer/a.onClick) -> showFab anchored on the
        //        clicked view, with the last-played Uri from MediaListFragment.Q (stock
        //        play-last moved into the menu's Recently Played).
        //    4c. Open File picker result in ActivityList.onActivityResult.
        // =========================================================================
        if (fabMenu) {
            // 4a. kt.onClick(OnlineResource, I) — instanceof LocalHistoryInfo branch head.
            val ktClass = mutableClassDefBy("Lkt;")
            val ktOnClick = ktClass.requireMethod(
                "onClick",
                "V",
                listOf("Lcom/mxtech/videoplayer/ad/online/model/bean/next/OnlineResource;", "I"),
            )
            val ktInsns = ktOnClick.instructions
            val instanceIdx = ktInsns.indexOfFirst { insn ->
                val typeRef = (insn as? ReferenceInstruction)?.reference as? TypeReference
                typeRef != null && typeRef.type == "Lcom/mxtech/videoplayer/ad/local/recommended/LocalHistoryInfo;"
            }
            if (instanceIdx < 0 ||
                instanceIdx + 1 >= ktInsns.size ||
                ktInsns[instanceIdx + 1].opcode != Opcode.IF_EQZ
            ) {
                throw PatchException("Network Stream FAB: LocalHistoryInfo branch head not found in kt.onClick")
            }
            val ktInsertIdx = instanceIdx + 2
            ktOnClick.addInstructionsWithLabels(
                ktInsertIdx,
                """
                    invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/s;
                    move-result-object v0
                    if-eqz v0, :ns_fab_stock
                    check-cast p1, Lcom/mxtech/videoplayer/ad/local/recommended/LocalHistoryInfo;
                    invoke-virtual {p1}, Lcom/mxtech/videoplayer/ad/local/recommended/LocalHistoryInfo;->getUri()Landroid/net/Uri;
                    move-result-object v1
                    iget-object v2, p0, $MEDIA_LIST_FRAGMENT_CLASS->S:Landroid/view/View;
                    invoke-static {v0, v2, v1}, $NETWORK_STREAM_MENU_CLASS->showFab(Landroid/content/Context;Landroid/view/View;Landroid/net/Uri;)V
                    return-void
                    :ns_fab_stock
                """.trimIndent(),
            )

            // 4b. com.mxtech.videoplayer.a.onClick(View): FAB view check passes -> showFab.
            val activityClass = mutableClassDefBy("Lcom/mxtech/videoplayer/a;")
            val activityOnClick = activityClass.requireMethod("onClick", "V", listOf("Landroid/view/View;"))
            val activityInsns = activityOnClick.instructions
            val a4Idx = activityInsns.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null &&
                    ref.definingClass == "Lcom/mxtech/videoplayer/ActivityList;" &&
                    ref.name == "a4" &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "Landroidx/fragment/app/Fragment;"
            }
            if (a4Idx < 0) {
                throw PatchException("Network Stream FAB: current-fragment getter not found in videoplayer/a.onClick")
            }
            activityOnClick.addInstructionsWithLabels(
                a4Idx,
                """
                    invoke-virtual {p0}, Lcom/mxtech/videoplayer/ActivityList;->a4()Landroidx/fragment/app/Fragment;
                    move-result-object v0
                    check-cast v0, $MEDIA_LIST_FRAGMENT_CLASS
                    if-eqz v0, :ns_fab_stock
                    iget-object v0, v0, $MEDIA_LIST_FRAGMENT_CLASS->Q:Lwn2;
                    if-eqz v0, :ns_fab_nouri
                    iget-object v0, v0, Lwn2;->d:Landroid/net/Uri;
                    invoke-static {p0, p1, v0}, $NETWORK_STREAM_MENU_CLASS->showFab(Landroid/content/Context;Landroid/view/View;Landroid/net/Uri;)V
                    return-void
                    :ns_fab_nouri
                    const/4 v0, 0x0
                    invoke-static {p0, p1, v0}, $NETWORK_STREAM_MENU_CLASS->showFab(Landroid/content/Context;Landroid/view/View;Landroid/net/Uri;)V
                    return-void
                    :ns_fab_stock
                """.trimIndent(),
            )

            // 4d. a.U4() — the FAB update pass. Stock hides the FAB whenever `Y`
            //     (last-played path) is null, so on a fresh install the FAB — and our
            //     menu — only appears after the first playback. NOP out (a) the Y gate
            //     and (b) the "already visible" short-circuit so U4 always takes the
            //     show path: T4(0, this, this) sets visibility VISIBLE and wires the
            //     click listener (MF.i9 -> S.setVisibility + setOnClickListener).
            //     The Z pref gate ("list.floating_action_button") is left untouched,
            //     so users who disable the FAB in settings still get the overflow
            //     menu item instead.
            val u4Method = activityClass.requireMethod("U4", "V", emptyList())
            val u4Insns = u4Method.instructions
            val yIdx = u4Insns.indices.firstOrNull { idx ->
                val ref = (u4Insns[idx] as? ReferenceInstruction)?.reference as? FieldReference
                ref != null &&
                    ref.definingClass == "Lcom/mxtech/videoplayer/a;" &&
                    ref.name == "Y" &&
                    ref.type == "Ljava/lang/String;"
            }
            if (yIdx == null || yIdx + 2 >= u4Insns.size ||
                u4Insns[yIdx + 1].opcode != Opcode.CONST_4 ||
                u4Insns[yIdx + 2].opcode != Opcode.IF_EQZ
            ) {
                throw PatchException("Network Stream FAB: Y gate not found in a.U4")
            }
            u4Method.replaceInstruction(yIdx + 2, "nop")
            val visIdx = u4Insns.indexOfFirst { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.name == "getVisibility"
            }
            if (visIdx < 0 || visIdx + 2 >= u4Insns.size ||
                u4Insns[visIdx + 1].opcode != Opcode.MOVE_RESULT ||
                u4Insns[visIdx + 2].opcode != Opcode.IF_EQZ
            ) {
                throw PatchException("Network Stream FAB: visibility short-circuit not found in a.U4")
            }
            u4Method.replaceInstruction(visIdx + 2, "nop")

            // 4c. ActivityList.onActivityResult: Open File picker result -> explicit play.
            val activityListClass = mutableClassDefBy("Lcom/mxtech/videoplayer/ActivityList;")
            val resultMethod = activityListClass.requireMethod(
                "onActivityResult",
                "V",
                listOf("I", "I", "Landroid/content/Intent;"),
            )
            resultMethod.addInstructionsWithLabels(
                0,
                """
                    const/16 v0, 0x${OPEN_FILE_REQUEST.toString(16)}
                    if-ne p1, v0, :ns_result_stock
                    const/4 v0, -0x1
                    if-ne p2, v0, :ns_result_done
                    if-eqz p3, :ns_result_done
                    invoke-virtual {p3}, Landroid/content/Intent;->getData()Landroid/net/Uri;
                    move-result-object v0
                    if-eqz v0, :ns_result_done
                    invoke-static {p0, v0}, $NETWORK_STREAM_MENU_CLASS->playExplicit(Landroid/content/Context;Landroid/net/Uri;)V
                    :ns_result_done
                    return-void
                    :ns_result_stock
                """.trimIndent(),
            )
        }
    }
}
