package app.voidhack.patches.applemusic.library

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicLibraryBindings
import app.voidhack.patches.applemusic.shared.appleMusicSmartPlaylistsExtension
import app.voidhack.patches.applemusic.shared.settingsStrings
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val COLLECTION = "Lcom/apple/android/music/collection/mediaapi/"
private const val MODEL = "${COLLECTION}viewmodel/PlaylistViewModel;"
private const val CONTROLLER = "${COLLECTION}controller/PlaylistPageController;"
private const val BRIDGE = "Lapp/voidhack/extension/applemusic/smartplaylist/SmartPlaylistResults;"
private const val OBJ = "Ljava/lang/Object;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val VIEW = "Landroid/view/View;"
private const val ENTITY = "Lcom/apple/android/music/mediaapi/models/MediaEntity;"
private const val LIBRARY_PIN = "Lcom/apple/android/music/library3/librarypin/LibraryPinKt;"

private fun MutableMethod.calls(owner: String, name: String) = instructions.indexOfFirst {
    val method = (it as? ReferenceInstruction)?.reference as? MethodReference
    method?.definingClass == owner && method.name == name
}

private fun MutableMethod.intercept(last: Int, call: String) {
    check(returnType == "V" && implementation!!.registerCount > parameterTypes.size + 1)
    addInstructionsWithLabels(0, """
        invoke-static/range {p0 .. p$last}, $BRIDGE->$call
        move-result v0
        if-eqz v0, :original
        return-void
    """, ExternalLabel("original", instructions.first()))
}

private const val LIST = "Lapp/voidhack/extension/applemusic/smartplaylist/SmartPlaylistList;"
private const val LIBRARY = "Lcom/apple/android/music/library/"
private const val DETAILS = "${LIBRARY}LibraryDetailsViewModel;"
private const val SCREEN = "${LIBRARY}fragments/LibraryDetailsPageFragment;"
private const val ITEM = "Lcom/apple/android/music/model/CollectionItemView;"
private const val MENU = "Landroid/view/Menu;"
private const val MENU_ITEM = "Landroid/view/MenuItem;"
private const val LISTENER = "Landroid/view/View\$OnClickListener;"

private object PlaylistRowClick : Fingerprint(
    parameters = listOf("I", VIEW, ITEM),
    returnType = "V",
    filters = listOf(string("medialibrary_pid"),
        fieldAccess(definingClass = "${LIBRARY}model/LibrarySections;", name = "MADEFORYOU")),
)

private object PlaylistArtworkRequest : Fingerprint(
    name = "apply",
    parameters = listOf(OBJ),
    returnType = OBJ,
    filters = listOf(
        methodCall(definingClass = ITEM, name = "getImageUrl"),
        methodCall(definingClass = "Ljava/util/Collections;", name = "singletonList"),
        methodCall(definingClass = "Ljava/util/concurrent/CountDownLatch;", name = "await"),
    ),
)

// Coverless playlists take Apple's collage path. For local rows and detail pages the
// identifier factory returns null. Skip both the async query and the subsequent release
// of that identifier, returning the same empty request as a query with no artwork.
internal fun guardPlaylistArtwork(apply: MutableMethod) {
    val index = apply.calls("Ljava/util/Collections;", "singletonList")
    val code = apply.instructions
    val factory = (code[index - 2] as ReferenceInstruction).reference as MethodReference
    val result = code[index - 1] as OneRegisterInstruction
    val list = code[index] as FiveRegisterInstruction
    check(factory.parameterTypes == listOf(ITEM) && result.opcode == Opcode.MOVE_RESULT_OBJECT)
    check(list.registerCount == 1 && list.registerC == result.registerA)
    val request = apply.implementation!!.registerCount - 1
    check(!AccessFlags.STATIC.isSet(apply.accessFlags) && code.any {
        it.opcode == Opcode.RETURN_OBJECT && (it as OneRegisterInstruction).registerA == request
    })
    apply.addInstructionsWithLabels(index, """
        if-nez v${result.registerA}, :identified
        return-object p1
    """, ExternalLabel("identified", code[index]))
}

private const val NATIVE_MENU = "voidhackPrepareNativePlaylistMenu"

internal fun wrapPlaylistMenu(prepare: MutableMethod, field: String): MutableMethod {
    val prepared = ImmutableMethod(SCREEN, prepare.name, prepare.parameters, "V", prepare.accessFlags,
        null, null, MutableMethodImplementation(3)).toMutable()
    prepared.addInstructions(0, """
        invoke-virtual {p0, p1}, $SCREEN->$NATIVE_MENU(${MENU})V
        iget-object v0, p0, $field
        invoke-static {p0, v0, p1}, $LIST->prepare($OBJ$OBJ$MENU)V
        return-void
    """)
    return prepared
}

private fun BytecodePatchContext.hookPlaylistList() {
    val model = mutableClassDefBy(DETAILS)
    val invalidate = model.methods.single { it.name == "invalidateStructureController" &&
        it.parameterTypes.size == 1 && it.returnType == "V" }
    val source = mutableClassDefBy(invalidate.parameterTypes.single().toString())
    check(source.methods.any { it.name == "<init>" && it.parameterTypes == listOf(
        "I", "Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/List;",
    ) })
    val search = model.fields.single { it.name == "searchWordFilter" && it.type == "Ljava/lang/String;" }
    invalidate.addInstructions(0, """
        iget-object v0, p0, $search
        invoke-static {p0, p1, v0}, $LIST->attach($OBJ${OBJ}Ljava/lang/String;)V
    """)
    val error = model.methods.single { it.name == "showError" && it.parameterTypes == listOf("I") }
    val current = model.fields.single { it.name == "dataSource" && it.type == source.type }
    val loading = model.fields.single { it.name == "isLoadInProgress" && it.type == "Z" }
    error.addInstructionsWithLabels(0, """
        const/4 v0, 0x3
        if-ne p1, v0, :original
        iget-object v0, p0, $search
        iget-object v1, p0, $current
        invoke-static {p0, v1, v0}, $LIST->shouldSuppressEmptyError($OBJ${OBJ}Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :original
        const/4 v0, 0x0
        iput-boolean v0, p0, $loading
        invoke-virtual {p0, v0}, $DETAILS->showError(I)V
        return-void
    """, ExternalLabel("original", error.instructions.first()))

    // Native getItemCount reuses p0 for its header. Wrap it to preserve both return paths.
    val count = source.methods.single { it.name == "getItemCount" && it.parameterTypes.isEmpty() }
    val wrapper = ImmutableMethod(source.type, count.name, emptyList(), "I", count.accessFlags,
        null, null, MutableMethodImplementation(3)).toMutable()
    source.methods.remove(count)
    count.name = "voidhackNativeItemCount"
    source.methods.add(count)
    wrapper.addInstructions(0, """
        invoke-virtual {p0}, ${source.type}->${count.name}()I
        move-result v0
        invoke-static {p0}, $LIST->size($OBJ)I
        move-result v1
        add-int/2addr v0, v1
        return v0
    """)
    source.methods.add(wrapper)
    val item = source.methods.single { it.name == "getItemAtIndex" &&
        it.parameterTypes == listOf("I") && it.returnType == ITEM }
    item.addInstructionsWithLabels(0, """
        invoke-static {p0}, $LIST->size($OBJ)I
        move-result v0
        if-eqz v0, :original
        if-ltz p1, :original
        if-ge p1, v0, :native
        invoke-static {p0, p1}, $LIST->item(${OBJ}I)$OBJ
        move-result-object v0
        check-cast v0, $ITEM
        return-object v0
        :native
        sub-int/2addr p1, v0
    """, ExternalLabel("original", item.instructions.first()))
    source.methods.single { it.name == "release" && it.parameterTypes.isEmpty() }
        .addInstruction(0, "invoke-static {p0}, $LIST->release($OBJ)V")

    val click = PlaylistRowClick.method
    val longClick = mutableClassDefBy(click.definingClass).methods.single {
        it.parameterTypes == click.parameterTypes && it.returnType == "Z"
    }
    for ((method, action) in listOf(click to "onItemClick", longClick to "onItemLongClick")) {
        check(method.implementation!!.registerCount > 4)
        method.addInstructionsWithLabels(0, """
            invoke-static/range {p2 .. p3}, $LIST->$action($VIEW$OBJ)Z
            move-result v0
            if-eqz v0, :original
            ${if (method.returnType == "Z") "return v0" else "return-void"}
        """, ExternalLabel("original", method.instructions.first()))
    }

    val screen = mutableClassDefBy(SCREEN)
    val field = screen.fields.single { it.type == DETAILS }
    val prepare = screen.methods.single { it.name == "onPrepareOptionsMenu" && it.parameterTypes == listOf(MENU) }
    // The overflow observer overwrites both p0 and p1. Wrap all normal exits so
    // preparation sees the original fragment and Menu after native visibility changes.
    check(prepare.calls(screen.superclass!!, "onPrepareOptionsMenu") >= 0)
    val prepared = wrapPlaylistMenu(prepare, field.toString())
    screen.methods.remove(prepare)
    prepare.name = NATIVE_MENU
    screen.methods.add(prepare)
    screen.methods.add(prepared)
    val select = screen.methods.single { it.name == "onOptionsItemSelected" && it.parameterTypes == listOf(MENU_ITEM) }
    select.addInstructionsWithLabels(0, """
        iget-object v0, p0, $field
        invoke-static {p0, v0, p1}, $LIST->choose($OBJ$OBJ$MENU_ITEM)Z
        move-result v0
        if-eqz v0, :original
        return v0
    """, ExternalLabel("original", select.instructions.first()))
    val listener = mutableClassDefBy("${SCREEN.dropLast(1)}\$l;")
    val outer = listener.fields.single { it.type == SCREEN }
    val button = listener.methods.single { it.name == "onClick" && it.parameterTypes == listOf(VIEW) }
    button.addInstructionsWithLabels(0, """
        iget-object v0, p0, $outer
        iget-object v1, v0, $field
        invoke-static {v0, v1, p0, p1}, $LIST->chooseEmpty($OBJ$OBJ$LISTENER$VIEW)Z
        move-result v0
        if-eqz v0, :original
        return-void
    """, ExternalLabel("original", button.instructions.first()))
    val resume = screen.methods.single { it.name == "onResume" && it.parameterTypes.isEmpty() }
    val load = resume.calls(SCREEN, "loadData")
    check(load >= 0)
    resume.addInstructions(load, """
        iget-object v0, p0, $field
        invoke-static {v0}, $LIST->beforeLoad($OBJ)V
    """)
}

private const val PINS = "Lapp/voidhack/extension/applemusic/smartplaylist/SmartPlaylistPins;"
private const val HOME_MODEL = "Lcom/apple/android/music/library2/LibraryViewModel;"
private const val PIN_MODEL = "${LIBRARY}LibraryPinsViewModel;"
private const val PIN_LIST = "Ljava/util/List;"
private const val PIN_ARRAY = "Ljava/util/ArrayList;"

private fun BytecodePatchContext.hookLibraryPins() {
    val home = mutableClassDefBy(HOME_MODEL)
    val page = mutableClassDefBy(PIN_MODEL)
    val notify = home.methods.single { it.name == "notifyPinItemsChanged" && it.parameterTypes == listOf(PIN_LIST) &&
        it.returnType == "V" }
    notify.addInstruction(0, "invoke-static/range {p0 .. p1}, $PINS->onNotifyPins($OBJ$PIN_LIST)V")
    val notifyCoroutine = notify.instructions.mapNotNull {
        (it as? ReferenceInstruction)?.reference as? MethodReference
    }.single { it.name == "<init>" && it.parameterTypes.take(2) == listOf(PIN_LIST, HOME_MODEL) }
    val notifyBody = mutableClassDefBy(notifyCoroutine.definingClass).methods.single {
        it.name == "invokeSuspend" && it.parameterTypes == listOf(OBJ) && it.returnType == OBJ
    }
    val notifyAccess = notifyBody.instructions.indices.single { i ->
        val access = (notifyBody.instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
        val result = notifyBody.instructions.getOrNull(i + 1)
        val set = (notifyBody.instructions.getOrNull(i + 2) as? ReferenceInstruction)?.reference as? MethodReference
        access?.name == "access\$get_libraryPins\$p" && result?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            set?.name == "setValue" && set.parameterTypes == listOf(OBJ) && set.returnType == "V"
    }
    val vmRegister = when (val access = notifyBody.instructions[notifyAccess]) {
        is FiveRegisterInstruction -> {
            check(access.registerCount == 1)
            access.registerC
        }
        is RegisterRangeInstruction -> {
            check(access.registerCount == 1)
            access.startRegister
        }
        else -> error("Unexpected library pin accessor")
    }
    val listRegister = when (val set = notifyBody.instructions[notifyAccess + 2]) {
        is FiveRegisterInstruction -> {
            check(set.registerCount == 2)
            set.registerD
        }
        is RegisterRangeInstruction -> {
            check(set.registerCount == 2)
            set.startRegister + 1
        }
        else -> error("Unexpected library pin setter")
    }
    check(notifyBody.implementation!!.registerCount <= 16)
    notifyBody.addInstructions(notifyAccess, """
        invoke-static {v$vmRegister, v$listRegister}, $PINS->mergeLibraryPins($OBJ$PIN_LIST)$PIN_LIST
        move-result-object v$listRegister
    """)
    for (model in listOf(home, page)) {
        model.methods.single { it.name == "cacheNewItemPositions" && it.parameterTypes == listOf(PIN_LIST) &&
            it.returnType == "V" }.addInstruction(0,
            "invoke-static/range {p0 .. p1}, $PINS->onCachePositions($OBJ$PIN_LIST)V")
    }
    val unpin = home.methods.single { it.name == "unpinItem" && it.returnType == "V" &&
        it.parameterTypes.size == 3 && it.parameterTypes.take(2) == listOf(ENTITY, "Z") }
    check(unpin.implementation!!.registerCount in 5..16)
    unpin.addInstructionsWithLabels(0, """
        invoke-static {p0, p1, p3}, $PINS->unpin($OBJ$OBJ$OBJ)Z
        move-result v0
        if-eqz v0, :original
        return-void
    """, ExternalLabel("original", unpin.instructions.first()))
    val action = home.methods.single { it.name == "updatePinItemAction" &&
        it.parameterTypes == listOf(ENTITY, "I") && it.returnType == "V" }
    check(action.implementation!!.registerCount > 3)
    action.addInstructionsWithLabels(0, """
        invoke-static/range {p1 .. p1}, $PINS->isSynthetic($OBJ)Z
        move-result v0
        if-eqz v0, :original
        return-void
    """, ExternalLabel("original", action.instructions.first()))
    val headers = home.methods.single { it.name == "generateHeadersToDisplay" &&
        it.parameterTypes == listOf(PIN_LIST, "Z", "Z") && it.returnType == PIN_LIST }
    check(headers.implementation!!.registerCount in 5..16)
    headers.addInstructionsWithLabels(0, """
        if-eqz p3, :original
        invoke-static/range {p0 .. p0}, $PINS->hasLocalPins($OBJ)Z
        move-result v0
        if-eqz v0, :original
        const/4 p3, 0x0
    """, ExternalLabel("original", headers.instructions.first()))

    val load = page.methods.single { it.name == "loadData" && it.parameterTypes.size == 2 && it.returnType == OBJ }
    val code = load.instructions
    val setter = code.indices.single { i ->
        if (i == 0 || code[i - 1].opcode != Opcode.IGET_OBJECT) return@single false
        val field = (code[i - 1] as ReferenceInstruction).reference as FieldReference
        val target = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
        field.definingClass == PIN_MODEL && field.name == "_pinItems" &&
            target?.name == "setValue" && target.parameterTypes == listOf(OBJ) && target.returnType == "V"
    }
    val holder = (code[setter - 1] as TwoRegisterInstruction).registerA
    val value = when (val invoke = code[setter]) {
        is FiveRegisterInstruction -> {
            check(invoke.registerCount == 2 && invoke.registerC == holder)
            invoke.registerD
        }
        is RegisterRangeInstruction -> {
            check(invoke.registerCount == 2 && invoke.startRegister == holder)
            invoke.startRegister + 1
        }
        else -> error("Unexpected pin state setter")
    }
    check(load.implementation!!.registerCount <= 16)
    load.addInstructions(setter, """
        invoke-static {p0, v$value}, $PINS->mergePinsPage($OBJ$PIN_LIST)$PIN_LIST
        move-result-object v$value
    """)

    // Both screens commit through the same suspend helper. Its owner, method name and
    // continuation type vary across builds. Resolve the actual call from each coroutine.
    val commits = listOf(home, page).map { model ->
        val update = model.methods.single { it.name == "updatePinItemNewPositions" &&
            it.parameterTypes.isEmpty() && it.returnType == "V" }
        val coroutine = update.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.single { it.name == "<init>" && it.parameterTypes.firstOrNull() == model.type }
        val body = mutableClassDefBy(coroutine.definingClass).methods.single {
            it.name == "invokeSuspend" && it.parameterTypes == listOf(OBJ) && it.returnType == OBJ
        }
        body.instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference as? MethodReference
        }.single { it.returnType == OBJ && it.parameterTypes.size == 3 &&
            it.parameterTypes.take(2) == listOf(PIN_ARRAY, PIN_LIST) && it.parameterTypes[2].startsWith("L") }
    }
    val commit = commits.distinct().single()
    val method = mutableClassDefBy(commit.definingClass).methods.single {
        it.name == commit.name && it.parameterTypes == commit.parameterTypes && it.returnType == OBJ
    }
    val first = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val orig = "p$first"
    val curr = "p${first + 1}"
    check(method.implementation!!.registerCount > first + 3)
    val unit = mutableClassDefBy("Lkotlin/Unit;").fields.single {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Lkotlin/Unit;"
    }
    method.addInstructions(0, """
        invoke-static/range {$orig .. $curr}, $PINS->recordReorder($PIN_LIST$PIN_LIST)V
        invoke-static/range {$orig .. $curr}, $PINS->hasNoNativePinDiff($PIN_LIST$PIN_LIST)Z
        move-result v0
        if-eqz v0, :native
        sget-object v0, $unit
        return-object v0
        :native
        invoke-static/range {$orig .. $orig}, $PINS->stripSyntheticArrayList($PIN_ARRAY)$PIN_ARRAY
        move-result-object $orig
        invoke-static/range {$curr .. $curr}, $PINS->stripSyntheticList($PIN_LIST)$PIN_LIST
        move-result-object $curr
    """)
}

private const val FRAGMENT = "${COLLECTION}fragment/PlaylistFragment;"
private const val PLAYLIST = "Lcom/apple/android/music/mediaapi/models/Playlist;"

private object PlaylistToolbar : Fingerprint(
    name = "invoke",
    parameters = listOf(OBJ, OBJ),
    returnType = OBJ,
    filters = listOf(methodCall(definingClass = MODEL, name = "getHasPendingInvitees", returnType = "Z")),
)

private fun BytecodePatchContext.hookPlaylistToolbar() {
    val lambda = PlaylistToolbar.method
    val code = lambda.instructions
    val calls = code.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
    check(calls.count { it.definingClass == MODEL && it.name == "getObservablePlaylist" } == 2)
    val draw = code.indices.single { index ->
        val instruction = code[index]
        val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE && (instruction as RegisterRangeInstruction).registerCount == 8 &&
            target?.parameterTypes?.firstOrNull() == PIN_LIST && target.parameterTypes.takeLast(2) == listOf("I", "I")
    }
    val render = (code[draw] as ReferenceInstruction).reference as MethodReference
    val options = calls.filter { it.name == "<init>" && it.parameterTypes.size == 6 &&
        it.parameterTypes.take(2) == listOf("Ljava/lang/String;", "I") &&
        it.parameterTypes.takeLast(2) == listOf(render.parameterTypes[1], "I") }
    check(options.size == 2)
    val option = options.distinct().single()
    check(mutableClassDefBy(option.definingClass).methods.any {
        it.name == "<init>" && it.parameterTypes == option.parameterTypes.dropLast(1)
    })
    // R8 merges the beta lambda with another callback and erases the capture to Object.
    val capture = code.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }.single {
        it.definingClass == lambda.definingClass && (it.type == FRAGMENT || it.type == OBJ)
    }
    val start = (code[draw] as RegisterRangeInstruction).startRegister
    // The option constructor's temporaries are dead at the final app bar call. Its
    // argument range varies from v0..v7 to v3..v10 and p0 is above v15.
    check(start + 8 <= 11 && lambda.implementation!!.registerCount >= 21)
    val list = start + 1
    lambda.addInstructions(draw, """
        move-object/from16 v11, p0
        iget-object v11, v11, $capture
        const-class v12, ${option.definingClass}
        invoke-static {v11, v$list, v12}, $BRIDGE->toolbar($OBJ${PIN_LIST}Ljava/lang/Class;)$PIN_LIST
        move-result-object v$list
    """)
}

@Suppress("unused")
val localSmartPlaylistsPatch = appleMusicBytecodePatch(
    name = "Local smart playlists",
    description = "Builds local smart playlists from grouped playlist and song rules, with optional limits, sorting, and live updates.",
    default = false,
) {
    category("Library & Playlists")
    dependsOn(appleMusicSmartPlaylistsExtension)

    dependsOn(appleMusicLibraryBindings, libraryPlaybackStrings, settingsStrings("smartplaylists", "strings"))
    compatibleWith(appleMusicCompatibility)

    execute {
        guardPlaylistArtwork(PlaylistArtworkRequest.method)
        hookPlaylistList()
        hookLibraryPins()
        hookPlaylistToolbar()
        // Bind to the same view model and arguments that the stock playlist fragment observes.
        val fragment = mutableClassDefBy(FRAGMENT)
        val bind = fragment.methods.single { it.parameterTypes == listOf("Z") && it.calls(MODEL, "withArguments") >= 0 }
        val index = bind.calls(MODEL, "withArguments")
        val args = bind.instructions[index] as FiveRegisterInstruction
        check(args.registerCount == 2 && bind.implementation!!.registerCount <= 16)
        bind.addInstruction(index + 1,
            "invoke-static {p0, v${args.registerC}, v${args.registerD}}, $BRIDGE->bind($OBJ$OBJ$BUNDLE)V")

        val model = mutableClassDefBy(MODEL)
        check(model.methods.any { it.name == "submitPlaylistResponse" && it.parameterTypes == listOf(
            "Lcom/apple/android/music/mediaapi/repository/MediaApiResponse;",
            "Lcom/apple/android/music/mediaapi/repository/cmd/MediaApiQueryCmd;",
        ) })
        model.methods.single { it.name == "getPlaylistData" && it.parameterTypes == List(4) { "Z" } }
            .intercept(0, "load($OBJ)Z")
        model.methods.single { it.name == "onCleared" && it.parameterTypes.isEmpty() }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $BRIDGE->clear($OBJ)V")

        // Keep the native offline state and hide Add when a local playlist cannot download.
        val action = model.methods.single { it.name == "getActionButtonState" && it.parameterTypes == listOf(ENTITY) }
        check(action.calls(MODEL, "isShowOfflineContentOnly") == 0)
        val offline = action.instructions[1] as OneRegisterInstruction
        action.addInstructionsWithLabels(2, """
            if-nez v${offline.registerA}, :original
            invoke-static/range {p0 .. p0}, $BRIDGE->hideActionButton($OBJ)Z
            move-result v${offline.registerA}
        """, ExternalLabel("original", action.instructions[2]))

        val page = mutableClassDefBy(CONTROLLER)
        for (getter in listOf("isInSearchMode", "getHasNoSearchResults")) {
            check(page.methods.any { it.name == getter && it.parameterTypes.isEmpty() && it.returnType == "Z" })
        }
        check(model.methods.any { it.name == "getSearchResultItems" && it.parameterTypes.isEmpty() &&
            it.returnType == "Ljava/util/List;" })
        page.methods.single { it.name.startsWith("createPlaybackButtonClickListener$") &&
            it.parameterTypes == listOf(CONTROLLER, "Z", VIEW) }
            .intercept(2, "play(${OBJ}Z$VIEW)Z")
        page.methods.single { it.name.startsWith("addTrackModel$") &&
            it.parameterTypes.take(2) == listOf(CONTROLLER, ENTITY) && it.calls(CONTROLLER, "getPlaylistItemIndex") >= 0 &&
            it.returnType == "V" && it.instructions.any { instruction ->
                ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getSearchResultItems"
            } }
            .intercept(1, "select($OBJ$OBJ)Z")
        page.methods.single { it.name == "onOptionSelectedToolbar" }.intercept(0, "manage($OBJ)Z")
        page.methods.single { it.name == "handlePlaylistActionButtonClick" }.intercept(0, "download($OBJ)Z")
        model.methods.single { it.name == "updateItemWithDownloadStateInViewModel" &&
            it.parameterTypes == listOf(ENTITY, "I") && it.returnType == "V" }
            .addInstruction(0, "invoke-static/range {p0 .. p1}, $BRIDGE->downloadChanged($OBJ$OBJ)V")
        page.methods.single { it.name == "setPlaylist" && it.parameterTypes == listOf(PLAYLIST) && it.returnType == "V" }
            .addInstruction(0, "invoke-static/range {p0 .. p1}, $BRIDGE->attachController($OBJ$OBJ)V")
        check(page.methods.any { it.name == "clearCachedHeader" && it.parameterTypes.isEmpty() })
        val pinKt = mutableClassDefBy(LIBRARY_PIN)
        val metrics = pinKt.methods.single { it.parameterTypes == listOf(ENTITY, "I", PIN_LIST) && it.returnType == PIN_ARRAY }
        check(metrics.implementation!!.registerCount > 4)
        metrics.addInstructionsWithLabels(0, """
        invoke-static/range {p0 .. p0}, $PINS->isSynthetic($OBJ)Z
        move-result v0
        if-eqz v0, :strip_neighbors
        invoke-static {}, $PINS->emptyTelemetryList()$PIN_ARRAY
        move-result-object v0
        return-object v0
        :strip_neighbors
        invoke-static/range {p2 .. p2}, $PINS->stripSyntheticList($PIN_LIST)$PIN_LIST
        move-result-object p2
        """, ExternalLabel("original_pin_metrics", metrics.instructions.first()))
    }
}
