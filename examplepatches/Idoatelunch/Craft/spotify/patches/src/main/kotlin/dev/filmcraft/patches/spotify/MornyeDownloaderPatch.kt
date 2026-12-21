package dev.filmcraft.patches.spotify

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue

private const val HOOKS = "Ldev/filmcraft/extension/spotify/mornye/MornyeAppHooks;"
private const val MENU_BRIDGE = "Ldev/filmcraft/extension/spotify/nativebridge/MornyeMenuBridge;"
private const val LIST_MENU_PROVIDER = "Ldev/filmcraft/extension/spotify/nativebridge/MornyeListMenuProvider;"

private const val NATIVE_ROUTER = "Lcom/spotify/cosmos/cosmosimpl/NativeRouter;"
private const val APP_BASE = "Lp/cve1;"
private const val TRACK_MENU = "Lp/umj1;"
private const val ALBUM_MENU = "Lp/wj3;"
private const val REGULAR_ALBUM_MENU = "Lp/xe3;"
private const val LIST_MENU = "Lp/mve0;"
private const val MENU_MODEL = "Lp/bjn;"
private const val COLLECTION_TRACK = "Lspotify/collection/esperanto/proto/CollectionTrack;"
private const val PREMIUM_TAB_FACTORY = "Lp/l3l0;"
private const val TAB_ACCESSIBILITY = "Lp/fi3;"
private const val TAB_LABEL = "Lp/oeq0;"
private const val TAB_CLICK_HANDLER = "Lp/gf00;"
private const val DOWNLOAD_ICON = "Lp/t5z;->c:Lp/t5z;"

private val ESPERANTO_FIELDS = mapOf(
    "Lcom/spotify/metadata/esperanto/proto/GetEntityRequest;#URI_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/esperanto/proto/GetEntityResponse;#ITEM_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/cosmos/proto/MetadataCosmos\$MultiRequest;#URIS_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/cosmos/proto/MetadataCosmos\$MultiResponse;#ITEMS_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/cosmos/proto/MetadataCosmos\$MetadataItem;#ALBUM_FIELD_NUMBER" to 3,
    "Lcom/spotify/metadata/cosmos/proto/MetadataCosmos\$MetadataItem;#TRACK_FIELD_NUMBER" to 4,
    "Lcom/spotify/metadata/proto/Metadata\$Album;#NAME_FIELD_NUMBER" to 2,
    "Lcom/spotify/metadata/proto/Metadata\$Album;#ARTIST_FIELD_NUMBER" to 3,
    "Lcom/spotify/metadata/proto/Metadata\$Album;#DATE_FIELD_NUMBER" to 6,
    "Lcom/spotify/metadata/proto/Metadata\$Album;#DISC_FIELD_NUMBER" to 11,
    "Lcom/spotify/metadata/proto/Metadata\$Album;#COVER_GROUP_FIELD_NUMBER" to 17,
    "Lcom/spotify/metadata/proto/Metadata\$ImageGroup;#IMAGE_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/proto/Metadata\$Image;#FILE_ID_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/proto/Metadata\$Image;#SIZE_FIELD_NUMBER" to 2,
    "Lcom/spotify/metadata/proto/Metadata\$Image;#WIDTH_FIELD_NUMBER" to 3,
    "Lcom/spotify/metadata/proto/Metadata\$Image;#HEIGHT_FIELD_NUMBER" to 4,
    "Lcom/spotify/metadata/proto/Metadata\$Date;#YEAR_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/proto/Metadata\$Date;#MONTH_FIELD_NUMBER" to 2,
    "Lcom/spotify/metadata/proto/Metadata\$Date;#DAY_FIELD_NUMBER" to 3,
    "Lcom/spotify/metadata/proto/Metadata\$Disc;#NUMBER_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/proto/Metadata\$Disc;#TRACK_FIELD_NUMBER" to 3,
    "Lcom/spotify/metadata/proto/Metadata\$Track;#GID_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/proto/Metadata\$Track;#NAME_FIELD_NUMBER" to 2,
    "Lcom/spotify/metadata/proto/Metadata\$Track;#ALBUM_FIELD_NUMBER" to 3,
    "Lcom/spotify/metadata/proto/Metadata\$Track;#ARTIST_FIELD_NUMBER" to 4,
    "Lcom/spotify/metadata/proto/Metadata\$Track;#NUMBER_FIELD_NUMBER" to 5,
    "Lcom/spotify/metadata/proto/Metadata\$Track;#DISC_NUMBER_FIELD_NUMBER" to 6,
    "Lcom/spotify/metadata/proto/Metadata\$Track;#DURATION_FIELD_NUMBER" to 7,
    "Lcom/spotify/metadata/proto/Metadata\$Track;#EXPLICIT_FIELD_NUMBER" to 9,
    "Lcom/spotify/metadata/proto/Metadata\$Track;#EXTERNAL_ID_FIELD_NUMBER" to 10,
    "Lcom/spotify/metadata/proto/Metadata\$ExternalId;#TYPE_FIELD_NUMBER" to 1,
    "Lcom/spotify/metadata/proto/Metadata\$ExternalId;#ID_FIELD_NUMBER" to 2,
    "Lspotify/playlist/esperanto/proto/PlaylistGetRequest;#URI_FIELD_NUMBER" to 1,
    "Lspotify/playlist/esperanto/proto/PlaylistGetRequest;#QUERY_FIELD_NUMBER" to 2,
    "Lspotify/playlist/esperanto/proto/PlaylistGetRequest;#POLICY_FIELD_NUMBER" to 3,
    "Lspotify/playlist/esperanto/proto/PlaylistQuery;#RANGE_FIELD_NUMBER" to 4,
    "Lspotify/playlist/esperanto/proto/PlaylistQuery;#SHOW_UNAVAILABLE_FIELD_NUMBER" to 8,
    "Lspotify/playlist/esperanto/proto/PlaylistRange;#START_FIELD_NUMBER" to 1,
    "Lspotify/playlist/esperanto/proto/PlaylistRange;#LENGTH_FIELD_NUMBER" to 2,
    "Lcom/spotify/playlist/policy/proto/PlaylistRequestDecorationPolicy;#PLAYLIST_FIELD_NUMBER" to 1,
    "Lcom/spotify/playlist/policy/proto/PlaylistRequestDecorationPolicy;#ITEM_FIELD_NUMBER" to 4,
    "Lcom/spotify/playlist/policy/proto/PlaylistDecorationPolicy;#NAME_FIELD_NUMBER" to 3,
    "Lcom/spotify/playlist/policy/proto/PlaylistDecorationPolicy;#UNRANGED_LENGTH_FIELD_NUMBER" to 49,
    "Lcom/spotify/playlist/policy/proto/PlaylistItemDecorationPolicy;#URI_FIELD_NUMBER" to 1,
    "Lspotify/playlist/esperanto/proto/PlaylistGetResponse;#DATA_FIELD_NUMBER" to 2,
    "Lcom/spotify/playlist/proto/PlaylistRequest\$Response;#ITEM_FIELD_NUMBER" to 1,
    "Lcom/spotify/playlist/proto/PlaylistRequest\$Response;#PLAYLIST_FIELD_NUMBER" to 2,
    "Lcom/spotify/playlist/proto/PlaylistRequest\$Response;#UNRANGED_LENGTH_FIELD_NUMBER" to 4,
    "Lcom/spotify/playlist/proto/PlaylistRequest\$Response;#LOADING_CONTENTS_FIELD_NUMBER" to 6,
    "Lcom/spotify/playlist/proto/PlaylistRequest\$Item;#URI_FIELD_NUMBER" to 18,
    "Lcom/spotify/playlist/proto/PlaylistRequest\$Playlist;#PLAYLIST_METADATA_FIELD_NUMBER" to 1,
    "Lcom/spotify/playlist/proto/PlaylistMetadata;#NAME_FIELD_NUMBER" to 2,
    "Lcom/spotify/local_files_esperanto/proto/EsLocalFiles\$DefaultSource;#ID_FIELD_NUMBER" to 1,
    "Lcom/spotify/local_files_esperanto/proto/EsLocalFiles\$DefaultSource;#ENABLED_FIELD_NUMBER" to 2,
    "Lcom/spotify/local_files_esperanto/proto/EsLocalFiles\$GetSourcesResponse;#DEFAULT_SOURCES_FIELD_NUMBER" to 1,
)

@Suppress("unused")
val mornyeDownloaderPatch = bytecodePatch(
    name = "Built-in song downloads via Mornye",
    description = "Adds SongCraft Mornye (on-device Mornye-powered downloader) to the top of Spotify track, album, and playlist menus, " +
        "replaces the Premium bottom navigation tab with SongCraft Mornye, replaces native sign-in buttons with browser OAuth, " +
        "and automatically enables Spotify Local Files so downloaded songs play locally inside Spotify.",
    default = true,
) {
    compatibleWith(SPOTIFY_COMPATIBILITY)
    dependsOn(mornyeNativePatch)
    extendWith("extensions/spotify.mpe")
    extendWith("extensions/mornye_bridge.dex")

    execute {
        verifyEsperantoFieldNumbers()
        verifyBridgeTypesExist()

        hookApplicationCreate()
        hookCosmosRouter()
        hookPremiumBottomTab()
        hookTrackMenu()
        hookAlbumMenu()
        hookRegularAlbumMenu()
        hookListMenu()
        hookBrowserAuth()
    }
}

private fun BytecodePatchContext.verifyEsperantoFieldNumbers() {
    val mismatches = ESPERANTO_FIELDS.mapNotNull { (key, expected) ->
        val (type, name) = key.split('#')
        val actual = (classDefByOrNull(type)?.staticFields?.firstOrNull { it.name == name }?.initialValue as? IntEncodedValue)?.value
        when (actual) {
            expected -> null
            null -> "$key missing"
            else -> "$key expected $expected, found $actual"
        }
    }
    if (mismatches.isNotEmpty()) {
        throw PatchException("Spotify Esperanto metadata schema changed: $mismatches")
    }
}

private fun BytecodePatchContext.verifyBridgeTypesExist() {
    val required = listOf(
        "Lp/t5z;", "Lp/wbz;", "Lp/ygn;", "Lp/xgn;", "Lp/ngn;", "Lp/vgn;", "Lp/pgd1;",
        "Lp/hhn;", "Lp/mft;", "Lp/t4l0;", "Lp/djo1;", "Lp/fjo1;", "Lp/pgq0;", "Lp/oeq0;",
        "Lp/beq0;", "Lp/rji;", "Lp/zel1;", "Lp/u5d0;", "Lp/en50;", "Lp/sn50;",
    )
    for (type in required) {
        if (classDefByOrNull(type) == null) {
            throw PatchException("Spotify 9.2.4.2644 bridge type missing: $type")
        }
    }
}

private fun BytecodePatchContext.hookApplicationCreate() {
    val onCreate = mutableClassDefBy(APP_BASE).methods.singleOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Missing $APP_BASE->onCreate()")
    onCreate.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $HOOKS->onApplicationCreate(Landroid/content/Context;)V",
    )
}

private fun BytecodePatchContext.hookCosmosRouter() {
    val matches = mutableListOf<ClassDef>()
    classDefForEach { cls ->
        if (cls.methods.any { method ->
                method.name == "<init>" && method.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL && callsNativeRouter(ins, "initializeScheduling")
                } == true
            }
        ) {
            matches += cls
        }
    }
    val service = mutableClassDefBy(matches.singleOrNull()
        ?: throw PatchException("Could not uniquely identify Spotify NativeRouter cosmos service (found ${matches.size})"))
    val ctor = service.methods.single { it.name == "<init>" }
    val ctorIns = ctor.implementation!!.instructions.toList()
    val retIdx = ctorIns.indices.singleOrNull { ctorIns[it].opcode == Opcode.RETURN_VOID }
        ?: throw PatchException("Unexpected constructor shape in ${service.type}")
    val initCall = ctorIns.getOrNull(retIdx - 1)
    if (initCall?.opcode != Opcode.INVOKE_VIRTUAL || !callsNativeRouter(initCall, "initializeScheduling")) {
        throw PatchException("initializeScheduling not immediately before return-void in ${service.type}")
    }
    val routerReg = (initCall as FiveRegisterInstruction).registerC
    ctor.addInstructions(retIdx, "invoke-static {v$routerReg}, $HOOKS->onCosmos(Ljava/lang/Object;)V")

    val shutdown = service.methods.single { it.name == "shutdown" && it.parameterTypes.isEmpty() }
    val sdIns = shutdown.implementation!!.instructions.toList()
    val load = sdIns.getOrNull(0)
    val deinit = sdIns.getOrNull(1)
    val field = (load as? ReferenceInstruction)?.reference as? FieldReference
    if (load?.opcode != Opcode.IGET_OBJECT || field?.type != NATIVE_ROUTER ||
        deinit?.opcode != Opcode.INVOKE_VIRTUAL || !callsNativeRouter(deinit, "deinitializeScheduling")
    ) {
        throw PatchException("Unexpected shutdown() shape in ${service.type}")
    }
    val stopReg = (load as TwoRegisterInstruction).registerA
    shutdown.addInstructions(1, "invoke-static {v$stopReg}, $HOOKS->onShutdown(Ljava/lang/Object;)V")
}

private fun BytecodePatchContext.hookPremiumBottomTab() {
    // 1. Replace Premium tab icon (Lp/wbz;->c) with Download icon (Lp/t5z;->c) and label res with sentinel -2.
    val factory = mutableClassDefBy(PREMIUM_TAB_FACTORY).methods.singleOrNull {
        it.name == "invoke" && it.implementation?.instructions?.any { ins ->
            isOp(ins, Opcode.SGET_OBJECT, "Lp/pgq0;->d:Lp/pgq0;")
        } == true
    } ?: throw PatchException("Premium tab factory not found in $PREMIUM_TAB_FACTORY")
    val fIns = factory.implementation!!.instructions.toList()
    val iconIdx = fIns.indices.singleOrNull { isOp(fIns[it], Opcode.SGET_OBJECT, "Lp/wbz;->c:Lp/wbz;") }
        ?: throw PatchException("Premium tab icon load not found in $PREMIUM_TAB_FACTORY->invoke")
    val iconReg = (fIns[iconIdx] as OneRegisterInstruction).registerA
    val uriIdx = fIns.indices.singleOrNull { isOp(fIns[it], Opcode.SGET_OBJECT, "Lp/fjo1;->c2:Lp/djo1;") }
        ?: throw PatchException("Premium tab URI load not found in $PREMIUM_TAB_FACTORY->invoke")
    val moveLabelIdx = uriIdx - 1
    if (fIns.getOrNull(moveLabelIdx)?.opcode != Opcode.MOVE_RESULT ||
        !isOp(fIns.getOrNull(moveLabelIdx - 1), Opcode.INVOKE_VIRTUAL, "Ljava/lang/Integer;->intValue()I")
    ) {
        throw PatchException("Premium tab label assembly changed in $PREMIUM_TAB_FACTORY->invoke")
    }
    val labelReg = (fIns[moveLabelIdx] as OneRegisterInstruction).registerA
    factory.addInstructions(moveLabelIdx + 1, "const/4 v$labelReg, -0x2")
    factory.replaceInstruction(iconIdx, "sget-object v$iconReg, $DOWNLOAD_ICON")

    // 2. Replace sentinel -2 label lookup in accessibility content-desc builder (Lp/fi3;->invoke).
    val a11y = mutableClassDefBy(TAB_ACCESSIBILITY).methods.singleOrNull {
        it.name == "invoke" && it.implementation?.instructions?.any { ins ->
            isOp(ins, Opcode.IGET, "Lp/oeq0;->e:I")
        } == true
    } ?: throw PatchException("Tab accessibility builder not found in $TAB_ACCESSIBILITY")
    val aIns = a11y.implementation!!.instructions.toList()
    val getLabelIdx = aIns.indices.singleOrNull { isOp(aIns[it], Opcode.IGET, "Lp/oeq0;->e:I") }
        ?: throw PatchException("Lp/oeq0;->e read missing in $TAB_ACCESSIBILITY->invoke")
    val callGetStr = aIns.getOrNull(getLabelIdx + 1)
    val moveStr = aIns.getOrNull(getLabelIdx + 2)
    val appendStr = aIns.getOrNull(getLabelIdx + 3)
    if (!isOp(callGetStr, Opcode.INVOKE_STATIC, "Lp/rji;->Y(Lp/nvk;I)Ljava/lang/String;") ||
        moveStr?.opcode != Opcode.MOVE_RESULT_OBJECT ||
        !isOp(appendStr, Opcode.INVOKE_VIRTUAL, "Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;")
    ) {
        throw PatchException("Unexpected tab accessibility label sequence in $TAB_ACCESSIBILITY->invoke")
    }
    val resReg = (aIns[getLabelIdx] as TwoRegisterInstruction).registerA
    val strReg = (moveStr as OneRegisterInstruction).registerA
    a11y.addInstructionsWithLabels(
        getLabelIdx + 1,
        """
        const/4 v6, -0x2
        if-ne v$resReg, v6, :native_tab_label
        const-string v$strReg, "SongCraft Mornye"
        goto :append_tab_label
        """.trimIndent(),
        ExternalLabel("native_tab_label", a11y.getInstruction(getLabelIdx + 1)),
        ExternalLabel("append_tab_label", a11y.getInstruction(getLabelIdx + 3)),
    )

    // 2b. Replace sentinel -2 label lookup in visible bottom nav tab text (Lp/oeq0;->b).
    val tabLabel = mutableClassDefBy(TAB_LABEL).methods.singleOrNull {
        it.name == "b" && it.implementation?.instructions?.any { ins ->
            isOp(ins, Opcode.IGET, "Lp/oeq0;->e:I")
        } == true
    } ?: throw PatchException("Tab label renderer not found in $TAB_LABEL")
    val lIns = tabLabel.implementation!!.instructions.toList()
    val getTextResIdx = lIns.indices.singleOrNull { isOp(lIns[it], Opcode.IGET, "Lp/oeq0;->e:I") }
        ?: throw PatchException("Lp/oeq0;->e read missing in $TAB_LABEL->b")
    val callGetText = lIns.getOrNull(getTextResIdx + 1)
    val moveText = lIns.getOrNull(getTextResIdx + 2)
    val afterText = lIns.getOrNull(getTextResIdx + 3)
    if (!isOp(callGetText, Opcode.INVOKE_STATIC, "Lp/rji;->Y(Lp/nvk;I)Ljava/lang/String;") ||
        moveText?.opcode != Opcode.MOVE_RESULT_OBJECT ||
        afterText == null
    ) {
        throw PatchException("Unexpected tab label sequence in $TAB_LABEL->b")
    }
    val textResReg = (lIns[getTextResIdx] as TwoRegisterInstruction).registerA
    val textStrReg = (moveText as OneRegisterInstruction).registerA
    tabLabel.addInstructionsWithLabels(
        getTextResIdx + 1,
        """
        const/4 v7, -0x2
        if-ne v$textResReg, v7, :native_tab_text
        const-string v$textStrReg, "SongCraft"
        goto :have_tab_text
        """.trimIndent(),
        ExternalLabel("native_tab_text", tabLabel.getInstruction(getTextResIdx + 1)),
        ExternalLabel("have_tab_text", tabLabel.getInstruction(getTextResIdx + 3)),
    )

    // 3. Intercept bottom nav tab clicks on Premium URI to open SongCraft Mornye instead.
    val click = mutableClassDefBy(TAB_CLICK_HANDLER).methods.singleOrNull {
        it.name == "invokeSuspend" && it.implementation?.instructions?.any { ins ->
            isOp(ins, Opcode.IGET_OBJECT, "Lp/beq0;->c:Lp/djo1;")
        } == true
    } ?: throw PatchException("Tab click handler not found in $TAB_CLICK_HANDLER")
    val cIns = click.implementation!!.instructions.toList()
    val getUriIdx = cIns.indices.singleOrNull { isOp(cIns[it], Opcode.IGET_OBJECT, "Lp/beq0;->c:Lp/djo1;") }
        ?: throw PatchException("Lp/beq0;->c read missing in $TAB_CLICK_HANDLER->invokeSuspend")
    val uriObjReg = (cIns[getUriIdx] as TwoRegisterInstruction).registerA
    if (uriObjReg > 15 || !isOp(cIns.getOrNull(getUriIdx + 1), Opcode.IGET_OBJECT, "Lp/beq0;->f:Lp/aeq0;")) {
        throw PatchException("Unexpected tab click handler shape in $TAB_CLICK_HANDLER->invokeSuspend")
    }
    click.addInstructionsWithLabels(
        getUriIdx + 1,
        """
        invoke-static {v$uriObjReg}, $HOOKS->onBottomTabSelected(Ljava/lang/Object;)Z
        move-result v4
        if-eqz v4, :normal_tab_click
        sget-object v4, Lp/zel1;->a:Lp/zel1;
        return-object v4
        """.trimIndent(),
        ExternalLabel("normal_tab_click", click.getInstruction(getUriIdx + 1)),
    )
}

private fun BytecodePatchContext.hookTrackMenu() {
    val method = mutableClassDefBy(TRACK_MENU).methods.single {
        it.name == "e" && it.parameterTypes.getOrNull(2) == COLLECTION_TRACK
    }
    val ins = method.implementation!!.instructions.toList()
    val hookIdx = 1725
    val model = ins.getOrNull(hookIdx - 6)
    val mask = ins.getOrNull(hookIdx)
    val build = ins.getOrNull(hookIdx + 1)
    val valid = isOp(model, Opcode.NEW_INSTANCE, MENU_MODEL) &&
        (model as OneRegisterInstruction).registerA == 3 &&
        isOp(mask, Opcode.CONST_4) &&
        (mask as OneRegisterInstruction).registerA == 4 &&
        (mask as NarrowLiteralInstruction).narrowLiteral == 4 &&
        isOp(build, Opcode.INVOKE_DIRECT, "$MENU_MODEL-><init>(Lp/yfn;Ljava/util/List;I)V") &&
        (build as FiveRegisterInstruction).let {
            it.registerCount == 4 && it.registerC == 3 && it.registerD == 0 && it.registerE == 1 && it.registerF == 4
        }
    if (!valid) {
        throw PatchException("Track context menu shape changed in $TRACK_MENU->e")
    }
    val trackReg = parameterRegister(method.implementation!!.registerCount, method.parameterTypes, 2)
    method.addInstructions(
        hookIdx,
        """
        move-object/from16 v4, v$trackReg
        invoke-static {v1, v4}, $MENU_BRIDGE->track(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
        move-result-object v1
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookAlbumMenu() {
    val method = mutableClassDefBy(ALBUM_MENU).methods.single {
        it.name == "a" && it.parameterTypes == listOf(
            "Ljava/lang/String;",
            "Ljava/util/List;",
            "Ljava/lang/String;",
            "Lp/xj3;",
            "Ljava/util/List;",
            "Lp/djo1;",
            "Ljava/lang/String;",
        )
    }
    val ins = method.implementation!!.instructions.toList()
    val hookIdx = 82
    val model = ins.getOrNull(hookIdx)
    val mask = ins.getOrNull(hookIdx + 1)
    val build = ins.getOrNull(hookIdx + 2)
    val valid = isOp(model, Opcode.NEW_INSTANCE, MENU_MODEL) &&
        (model as OneRegisterInstruction).registerA == 4 &&
        isOp(mask, Opcode.CONST_4) &&
        isOp(build, Opcode.INVOKE_DIRECT, "$MENU_MODEL-><init>(Lp/yfn;Ljava/util/List;I)V") &&
        (build as FiveRegisterInstruction).let {
            it.registerCount == 4 && it.registerC == 4 && it.registerD == 6 && it.registerE == 3
        }
    if (!valid) {
        throw PatchException("Album context menu shape changed in $ALBUM_MENU->a")
    }
    val albumUriReg = parameterRegister(method.implementation!!.registerCount, method.parameterTypes, 5)
    method.addInstructions(
        hookIdx,
        """
        invoke-static {v3, v$albumUriReg}, $MENU_BRIDGE->album(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
        move-result-object v3
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookRegularAlbumMenu() {
    val method = mutableClassDefBy(REGULAR_ALBUM_MENU).methods.singleOrNull {
        it.name == "invokeSuspend" && it.implementation?.instructions?.let { seq ->
            var hasDownload = false
            var hasQueue = false
            for (ins in seq) {
                if (ins.opcode == Opcode.CONST_STRING && ins is ReferenceInstruction) {
                    val s = ins.reference.toString()
                    if (s == "album_download") hasDownload = true
                    if (s == "queue_album") hasQueue = true
                }
            }
            hasDownload && hasQueue
        } == true
    } ?: throw PatchException("Regular album context menu method not found in $REGULAR_ALBUM_MENU")

    val ins = method.implementation!!.instructions.toList()
    val bjnInitIdx = ins.indices.singleOrNull {
        isOp(ins[it], Opcode.INVOKE_DIRECT, "$MENU_MODEL-><init>(Lp/yfn;Ljava/util/List;I)V")
    } ?: throw PatchException("Expected single $MENU_MODEL-><init> in $REGULAR_ALBUM_MENU->invokeSuspend")
    val newBjnIdx = (bjnInitIdx - 1 downTo 0).firstOrNull {
        isOp(ins[it], Opcode.NEW_INSTANCE, MENU_MODEL)
    } ?: throw PatchException("Missing NEW_INSTANCE $MENU_MODEL in $REGULAR_ALBUM_MENU->invokeSuspend")
    val moveList = ins.getOrNull(newBjnIdx - 1)
    val buildList = ins.getOrNull(newBjnIdx - 2)
    if (moveList?.opcode != Opcode.MOVE_RESULT_OBJECT ||
        !isOp(buildList, Opcode.INVOKE_STATIC, "Lp/dju0;->j(Ljava/util/List;)Lp/lje0;")
    ) {
        throw PatchException("Regular album menu list assembly changed in $REGULAR_ALBUM_MENU->invokeSuspend")
    }
    val listReg = (moveList as OneRegisterInstruction).registerA
    val bjnListReg = (ins[bjnInitIdx] as FiveRegisterInstruction).registerE
    if (listReg != bjnListReg || listReg > 15) {
        throw PatchException("Unexpected regular album list register v$listReg (init uses v$bjnListReg)")
    }

    val uriLoadIdx = (newBjnIdx - 1 downTo 0).singleOrNull { idx ->
        isOp(ins[idx], Opcode.IGET_OBJECT, "Lp/th3;->v:Ljava/lang/Object;") &&
            isOp(ins.getOrNull(idx + 1), Opcode.CHECK_CAST, "Ljava/lang/String;")
    } ?: throw PatchException("Could not uniquely locate album URI register in $REGULAR_ALBUM_MENU->invokeSuspend")
    val uriReg = (ins[uriLoadIdx] as TwoRegisterInstruction).registerA
    if (uriReg > 15 || (ins[uriLoadIdx + 1] as OneRegisterInstruction).registerA != uriReg) {
        throw PatchException("Unexpected regular album URI register v$uriReg")
    }
    for (i in uriLoadIdx + 2 until newBjnIdx) {
        val x = ins[i]
        val writesUri = !x.opcode.name.startsWith("IF_") &&
            x.opcode != Opcode.CHECK_CAST &&
            !x.opcode.name.startsWith("IPUT") &&
            !x.opcode.name.startsWith("SPUT") &&
            (x as? OneRegisterInstruction)?.registerA == uriReg
        if (writesUri && x.opcode != Opcode.INVOKE_VIRTUAL && x.opcode != Opcode.INVOKE_STATIC &&
            x.opcode != Opcode.INVOKE_DIRECT && x.opcode != Opcode.INVOKE_INTERFACE
        ) {
            throw PatchException("Album URI register v$uriReg overwritten at [$i] (${x.opcode})")
        }
    }

    method.addInstructions(
        newBjnIdx,
        """
        invoke-static {v$listReg, v$uriReg}, $MENU_BRIDGE->album(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
        move-result-object v$listReg
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookListMenu() {
    val ctor = mutableClassDefBy(LIST_MENU).methods.single {
        it.name == "<init>" && it.parameterTypes == listOf(
            "Lp/tf71;", "Lp/y84;", "Ljava/util/List;", "Ljava/util/List;", "Lp/xu4;",
        )
    }
    val store = ctor.implementation!!.instructions.elementAtOrNull(4)
    if (!isOp(store, Opcode.IPUT_OBJECT, "$LIST_MENU->d:Ljava/util/List;") ||
        (store as TwoRegisterInstruction).registerA != 4 || store.registerB != 0
    ) {
        throw PatchException("List context menu shape changed in $LIST_MENU-><init>")
    }
    ctor.addInstructions(
        4,
        """
        invoke-static {v4}, $LIST_MENU_PROVIDER->providers(Ljava/util/List;)Ljava/util/List;
        move-result-object v4
        """.trimIndent(),
    )
}

private fun isOp(ins: Instruction?, opcode: Opcode, ref: String? = null): Boolean =
    ins?.opcode == opcode && (ins as? ReferenceInstruction)?.reference?.toString() == ref

private fun callsNativeRouter(ins: Instruction?, name: String): Boolean {
    val m = (ins as? ReferenceInstruction)?.reference as? MethodReference
    return m?.definingClass == NATIVE_ROUTER && m.name == name
}

private fun parameterRegister(registerCount: Int, parameters: List<CharSequence>, position: Int): Int {
    fun words(types: List<CharSequence>) = types.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    return registerCount - words(parameters) + words(parameters.take(position))
}
