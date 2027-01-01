package app.voidhack.patches.applemusic.nowplaying

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.voidhack.patches.applemusic.lyrics.InlinePronunciation
import app.voidhack.patches.applemusic.lyrics.LYRICS_FRAGMENT
import app.voidhack.patches.applemusic.lyrics.LYRICS_VM
import app.voidhack.patches.applemusic.lyrics.SONG_INFO_PTR
import app.voidhack.patches.applemusic.lyrics.lyricsViewHolderType
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val PREVIEW_HELPER = "Lapp/voidhack/extension/applemusic/tablet/LandscapeLyricsPreview;"
private const val PREVIEW_HOST = "Lapp/voidhack/extension/applemusic/tablet/LandscapeLyricsPreview\$Host;"
private const val ACTION_ROW = "Lapp/voidhack/extension/applemusic/tablet/PlayerActionRow;"
private const val TRANSLATIONS_HOST = "Lapp/voidhack/extension/applemusic/tablet/PlayerActionRow\$TranslationsHost;"
private const val SONG_FRAGMENT = "Lcom/apple/android/music/player/fragment/PlayerSongViewFragment;"
private const val QUEUE_FRAGMENT = "Lcom/apple/android/music/player/fragment/NewPlayerQueueViewFragment;"
private const val MAIN_FRAGMENT = "Lcom/apple/android/music/player/fragment/PlayerMainFragment;"
private const val POPUP_WINDOW = "Landroid/widget/PopupWindow;"
private const val MUTABLE_LIVE_DATA = "Landroidx/lifecycle/MutableLiveData;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val VIEW = "Landroid/view/View;"
private const val PREVIEW_TAG = "voidhack_landscape_lyrics"

internal fun BytecodePatchContext.bindLandscapeLyricsPreview(spacingMethod: MutableMethod) {
    val songClass = mutableClassDefBy(SONG_FRAGMENT)
    val lyricsClass = mutableClassDefBy(LYRICS_FRAGMENT)
    val lyricsBaseClass = mutableClassDefBy(checkNotNull(lyricsClass.superclass))
    val playerBaseClass = mutableClassDefBy(checkNotNull(lyricsBaseClass.superclass))
    val mainClass = mutableClassDefBy(MAIN_FRAGMENT)

    // Discover obfuscated AndroidX Fragment / FragmentManager / BackStackRecord classes.
    val fragmentClass = generateSequence(lyricsBaseClass) { current ->
        current.superclass?.takeIf { it != "Ljava/lang/Object;" }?.let(::mutableClassDefBy)
    }.first { clazz ->
        clazz.methods.any { it.name == "getChildFragmentManager" && it.parameterTypes.isEmpty() }
    }
    val fragmentType = fragmentClass.type
    val getChildFm = fragmentClass.methods.single {
        it.name == "getChildFragmentManager" && it.parameterTypes.isEmpty()
    }
    val fmType = getChildFm.returnType
    val fmClass = mutableClassDefBy(fmType)
    val findByTag = fmClass.methods.single {
        it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == fragmentType
    }

    val txType = mainClass.methods
        .flatMap { it.implementation?.instructions ?: emptyList() }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .first { it.name == "<init>" && it.parameterTypes == listOf(fmType) }
        .definingClass
    val txClass = mutableClassDefBy(txType)
    val txBaseClass = mutableClassDefBy(checkNotNull(txClass.superclass))
    val txReplace = txBaseClass.methods.single {
        it.parameterTypes == listOf("I", fragmentType, "Ljava/lang/String;") && it.returnType == "V"
    }
    val txRemove = txClass.methods.single { method ->
        method.parameterTypes == listOf(fragmentType) && method.returnType == txType &&
            method.hasStringContaining("Cannot remove Fragment")
    }
    val txCommit = txClass.methods.single { method ->
        method.parameterTypes == listOf("Z") && method.returnType == "I" &&
            method.hasStringContaining("commit already called")
    }
    val txCommitNowAllowingStateLoss = txClass.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.hasStringContaining("already being added to the back stack") &&
            method.instructions.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == 1 }
    }

    val lyricsNewInstance = lyricsClass.methods.single {
        it.name == "newInstance" && it.parameterTypes == listOf(BUNDLE) && it.returnType == LYRICS_FRAGMENT
    }
    val bindMediaMethod = lyricsBaseClass.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onMediaMetadataChanged"
            }
    }

    patchSongFragmentHost(
        songClass = songClass,
        fragmentType = fragmentType,
        fmType = fmType,
        findByTag = findByTag,
        txType = txType,
        txReplace = txReplace,
        txRemove = txRemove,
        txCommit = txCommit,
        txCommitNowAllowingStateLoss = txCommitNowAllowingStateLoss,
        lyricsNewInstance = lyricsNewInstance,
        bindMediaMethodName = bindMediaMethod.name,
    )

    patchPlayerSheetStateLookup(playerBaseClass, fragmentType)
    patchWordHighlightIsolation(lyricsClass)
    patchLyricsFragmentPreviewMode(lyricsClass, spacingMethod, bindMediaMethod.name)
    patchPlayerActionRow(songClass, lyricsClass)
    patchSelectionLiveDataNullChecks()
}

/**
 * Lets embedded child preview fragments inside PlayerSongViewFragment resolve the enclosing
 * PlayerMainFragment when checking BottomSheetBehavior state (h1(int)).
 */
private fun patchPlayerSheetStateLookup(playerBaseClass: MutableClass, fragmentType: String) {
    val sheetStateMethod = playerBaseClass.methods.single { method ->
        method.parameterTypes == listOf("I") && method.returnType == "Z" &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getParentFragment"
            } &&
            method.instructions.any {
                it.opcode == Opcode.INSTANCE_OF &&
                    ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == MAIN_FRAGMENT
            }
    }
    val resolveParent = playerBaseClass.addHelper(
        name = "voidhackResolvePlayerParent",
        parameters = emptyList(),
        returnType = fragmentType,
        registers = 3,
        body = """
            invoke-virtual {p0}, $fragmentType->getParentFragment()$fragmentType
            move-result-object v0
            if-eqz v0, :done
            instance-of v1, v0, $MAIN_FRAGMENT
            if-nez v1, :done
            invoke-virtual {v0}, $fragmentType->getParentFragment()$fragmentType
            move-result-object v0
            :done
            return-object v0
        """,
    )
    val getParentCall = sheetStateMethod.instructions.withIndex().single { (_, insn) ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getParentFragment"
    }
    sheetStateMethod.replaceInstruction(getParentCall.index, "invoke-direct/range {p0 .. p0}, $resolveParent")
}

private fun patchSongFragmentHost(
    songClass: MutableClass,
    fragmentType: String,
    fmType: String,
    findByTag: MethodReference,
    txType: String,
    txReplace: MethodReference,
    txRemove: MethodReference,
    txCommit: MethodReference,
    txCommitNowAllowingStateLoss: MethodReference,
    lyricsNewInstance: MethodReference,
    bindMediaMethodName: String,
) {
    // 1. Drop any restored preview child fragment synchronously in onCreate before portrait/tablet views inflate.
    val clearRestored = songClass.addHelper(
        name = "voidhackClearRestoredLandscapeLyrics",
        parameters = emptyList(),
        returnType = "V",
        registers = 4,
        body = """
            invoke-virtual {p0}, $fragmentType->getChildFragmentManager()$fmType
            move-result-object v0
            const-string v1, "$PREVIEW_TAG"
            invoke-virtual {v0, v1}, $findByTag
            move-result-object v1
            if-eqz v1, :done
            new-instance v2, $txType
            invoke-direct {v2, v0}, $txType-><init>($fmType)V
            invoke-virtual {v2, v1}, $txRemove
            invoke-virtual {v2}, $txCommitNowAllowingStateLoss
            :done
            return-void
        """,
    )

    // 2. Attach preview fragment only when the landscape preview container is present and Song page is visible.
    val syncPreview = songClass.addHelper(
        name = "voidhackSyncLandscapeLyrics",
        parameters = emptyList(),
        returnType = "V",
        registers = 6,
        body = """
            invoke-virtual {p0}, $fragmentType->isAdded()Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $fragmentType->getChildFragmentManager()$fmType
            move-result-object v0
            const-string v1, "$PREVIEW_TAG"
            invoke-virtual {v0, v1}, $findByTag
            move-result-object v2
            invoke-virtual {p0}, $fragmentType->getView()$VIEW
            move-result-object v3
            if-eqz v3, :remove_preview
            invoke-virtual {p0}, $fragmentType->isHidden()Z
            move-result v4
            if-nez v4, :remove_preview
            invoke-virtual {v3, v1}, $VIEW->findViewWithTag(Ljava/lang/Object;)$VIEW
            move-result-object v3
            if-eqz v3, :remove_preview
            invoke-static {v3}, $PREVIEW_HELPER->isPhonePreview($VIEW)Z
            move-result v4
            if-eqz v4, :remove_preview
            if-eqz v2, :attach_preview
            invoke-virtual {v2}, $fragmentType->isRemoving()Z
            move-result v4
            if-nez v4, :attach_preview
            return-void
            :attach_preview
            invoke-virtual {v3}, $VIEW->getId()I
            move-result v3
            invoke-static {}, $PREVIEW_HELPER->previewArgs()$BUNDLE
            move-result-object v4
            invoke-static {v4}, $lyricsNewInstance
            move-result-object v4
            new-instance v2, $txType
            invoke-direct {v2, v0}, $txType-><init>($fmType)V
            invoke-virtual {v2, v3, v4, v1}, $txReplace
            const/4 v3, 0x1
            invoke-virtual {v2, v3}, $txCommit
            return-void
            :remove_preview
            if-eqz v2, :done
            invoke-virtual {v2}, $fragmentType->isRemoving()Z
            move-result v3
            if-nez v3, :done
            new-instance v3, $txType
            invoke-direct {v3, v0}, $txType-><init>($fmType)V
            invoke-virtual {v3, v2}, $txRemove
            const/4 v4, 0x1
            invoke-virtual {v3, v4}, $txCommit
            :done
            return-void
        """,
    )

    val removePreview = songClass.addHelper(
        name = "voidhackRemoveLandscapeLyrics",
        parameters = emptyList(),
        returnType = "V",
        registers = 5,
        body = """
            invoke-virtual {p0}, $fragmentType->isAdded()Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $fragmentType->getChildFragmentManager()$fmType
            move-result-object v0
            const-string v1, "$PREVIEW_TAG"
            invoke-virtual {v0, v1}, $findByTag
            move-result-object v1
            if-eqz v1, :done
            invoke-virtual {v1}, $fragmentType->isRemoving()Z
            move-result v2
            if-nez v2, :done
            new-instance v2, $txType
            invoke-direct {v2, v0}, $txType-><init>($fmType)V
            invoke-virtual {v2, v1}, $txRemove
            const/4 v3, 0x1
            invoke-virtual {v2, v3}, $txCommit
            :done
            return-void
        """,
    )

    val forwardMedia = songClass.addHelper(
        name = "voidhackForwardLandscapeLyricsMedia",
        parameters = emptyList(),
        returnType = "V",
        registers = 3,
        body = """
            invoke-virtual {p0}, $fragmentType->isAdded()Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $fragmentType->getChildFragmentManager()$fmType
            move-result-object v0
            const-string v1, "$PREVIEW_TAG"
            invoke-virtual {v0, v1}, $findByTag
            move-result-object v0
            instance-of v1, v0, $LYRICS_FRAGMENT
            if-eqz v1, :done
            invoke-virtual {v0}, $fragmentType->getView()$VIEW
            move-result-object v1
            if-eqz v1, :done
            check-cast v0, $LYRICS_FRAGMENT
            invoke-virtual {v0}, $LYRICS_FRAGMENT->$bindMediaMethodName()V
            :done
            return-void
        """,
    )

    songClass.insertAfterSuper("onCreate", listOf(BUNDLE), clearRestored)
    songClass.insertAfterSuper("onViewCreated", listOf(VIEW, BUNDLE), syncPreview)
    songClass.insertAfterSuper("onHiddenChanged", listOf("Z"), syncPreview)
    songClass.insertAfterSuper("onResume", emptyList(), syncPreview)

    val onDestroyView = songClass.methods.single { it.name == "onDestroyView" && it.parameterTypes.isEmpty() }
    onDestroyView.addInstruction(0, "invoke-direct/range {p0 .. p0}, $removePreview")

    val songBindMedia = songClass.methods.single {
        it.name == bindMediaMethodName && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
    songBindMedia.addInstruction(0, "invoke-direct/range {p0 .. p0}, $forwardMedia")
}

private fun BytecodePatchContext.patchWordHighlightIsolation(lyricsClass: MutableClass) {
    val vmClass = mutableClassDefBy(LYRICS_VM)
    val notifyMethod = vmClass.methods.single {
        it.name == "notifyWordHighlight" && it.parameterTypes == listOf("I", "I", "I", "Z") && it.returnType == "V"
    }
    val newTypes = notifyMethod.instructions
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }
    check(newTypes.size == 2) { "Expected wrapper and payload allocations in notifyWordHighlight" }
    val wrapperType = newTypes[0]
    val propsType = newTypes[1]
    val calls = notifyMethod.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
    val propsInit = calls.single { it.definingClass == propsType && it.name == "<init>" }
    val wrapperInit = calls.single { it.definingClass == wrapperType && it.name == "<init>" }
    val setValue = calls.single { it.name == "setValue" && it.parameterTypes == listOf("Ljava/lang/Object;") }
    val defaultMask = notifyMethod.instructions
        .mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
        .single { it > 0 }

    val emitToTarget = vmClass.addHelper(
        name = "voidhackEmitWordHighlight",
        parameters = listOf(MUTABLE_LIVE_DATA, "I", "I", "I", "Z"),
        returnType = "V",
        registers = 16,
        accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        body = """
            new-instance v0, $wrapperType
            new-instance v1, $propsType
            move v2, p1
            move v3, p2
            const/4 v4, 0x0
            const/4 v5, 0x0
            move v6, p3
            move v7, p4
            const/4 v8, 0x0
            const/4 v9, 0x0
            const/16 v10, $defaultMask
            invoke-direct/range {v1 .. v10}, $propsInit
            invoke-direct {v0, v1}, $wrapperInit
            invoke-virtual {p0, v0}, $setValue
            return-void
        """,
    )

    val wordField = ImmutableField(
        LYRICS_FRAGMENT,
        "voidhackWordHighlights",
        MUTABLE_LIVE_DATA,
        AccessFlags.PRIVATE.value,
        null,
        null,
        null,
    ).toMutable()
    lyricsClass.fields.add(wordField)

    val vmField = lyricsClass.fields.single { it.type == LYRICS_VM }
    val getWordHighlights = vmClass.methods.single {
        it.name == "getLiveWordHighlightProperties" && it.parameterTypes.isEmpty()
    }
    val liveDataType = getWordHighlights.returnType

    val isPreview = lyricsClass.addHelper(
        name = "voidhackIsPreview",
        parameters = emptyList(),
        returnType = "Z",
        registers = 2,
        body = """
            invoke-virtual {p0}, $LYRICS_FRAGMENT->getArguments()$BUNDLE
            move-result-object v0
            invoke-static {v0}, $PREVIEW_HELPER->isPreview($BUNDLE)Z
            move-result v0
            return v0
        """,
    )

    val wordHighlightsLiveData = lyricsClass.addHelper(
        name = "voidhackWordHighlightsLiveData",
        parameters = emptyList(),
        returnType = liveDataType,
        registers = 2,
        body = """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native_live
            new-instance v0, $MUTABLE_LIVE_DATA
            invoke-direct {v0}, $MUTABLE_LIVE_DATA-><init>()V
            iput-object v0, p0, $wordField
            return-object v0
            :native_live
            const/4 v0, 0x0
            iput-object v0, p0, $wordField
            iget-object v0, p0, $vmField
            invoke-virtual {v0}, $getWordHighlights
            move-result-object v0
            return-object v0
        """,
    )

    val getShareLyrics = vmClass.methods.single {
        it.name == "getLiveShareLyricsLifetime" && it.parameterTypes.isEmpty()
    }
    val shareLiveData = lyricsClass.addHelper(
        name = "voidhackShareLyricsLiveData",
        parameters = emptyList(),
        returnType = liveDataType,
        registers = 2,
        body = """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native_share
            new-instance v0, $MUTABLE_LIVE_DATA
            invoke-direct {v0}, $MUTABLE_LIVE_DATA-><init>()V
            return-object v0
            :native_share
            iget-object v0, p0, $vmField
            invoke-virtual {v0}, $getShareLyrics
            move-result-object v0
            return-object v0
        """,
    )

    val getDeeplink = vmClass.methods.single {
        it.name == "getLiveLyricsDeeplink" && it.parameterTypes.isEmpty()
    }
    val deeplinkLiveData = lyricsClass.addHelper(
        name = "voidhackDeeplinkLiveData",
        parameters = emptyList(),
        returnType = liveDataType,
        registers = 2,
        body = """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native_deeplink
            new-instance v0, $MUTABLE_LIVE_DATA
            invoke-direct {v0}, $MUTABLE_LIVE_DATA-><init>()V
            return-object v0
            :native_deeplink
            iget-object v0, p0, $vmField
            invoke-virtual {v0}, $getDeeplink
            move-result-object v0
            return-object v0
        """,
    )

    val onCreateView = lyricsClass.methods.single {
        it.name == "onCreateView" &&
            it.parameterTypes == listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", BUNDLE)
    }
    onCreateView.replaceVmGetter(getWordHighlights.name, wordHighlightsLiveData)
    onCreateView.replaceVmGetter(getShareLyrics.name, shareLiveData)
    onCreateView.replaceVmGetter(getDeeplink.name, deeplinkLiveData)

    val notifyWordHelper = lyricsClass.addHelper(
        name = "voidhackNotifyWord",
        parameters = listOf("I", "I", "I", "Z"),
        returnType = "V",
        registers = 6,
        body = """
            iget-object v0, p0, $wordField
            if-eqz v0, :native_notify
            invoke-static {v0, p1, p2, p3, p4}, $emitToTarget
            return-void
            :native_notify
            iget-object v0, p0, $vmField
            invoke-virtual {v0, p1, p2, p3, p4}, $notifyMethod
            return-void
        """,
    )

    val emitWordsMethod = lyricsClass.methods.single { method ->
        method.parameterTypes.takeLast(2) == listOf("Lcom/apple/android/music/ttml/javanative/model/LyricsWordVector;", "Z") &&
            method.instructions.any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == LYRICS_VM && ref.name == "notifyWordHighlight"
            }
    }
    val notifyCall = emitWordsMethod.instructions.withIndex().single { (_, insn) ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == LYRICS_VM && ref.name == "notifyWordHighlight"
    }
    val regs = notifyCall.value as FiveRegisterInstruction
    emitWordsMethod.replaceInstruction(
        notifyCall.index,
        "invoke-direct {p0, v${regs.registerD}, v${regs.registerE}, v${regs.registerF}, v${regs.registerG}}, $notifyWordHelper",
    )
}

private fun BytecodePatchContext.patchLyricsFragmentPreviewMode(
    lyricsClass: MutableClass,
    spacingMethod: MutableMethod,
    bindMediaMethodName: String,
) {
    lyricsClass.interfaces.add(PREVIEW_HOST)

    val isPreview = lyricsClass.methods.single { it.name == "voidhackIsPreview" }

    val relayoutPreview = lyricsClass.addHelper(
        name = "voidhackRelayoutPreview",
        parameters = emptyList(),
        returnType = "V",
        registers = 2,
        accessFlags = AccessFlags.PUBLIC.value,
        body = """
            invoke-virtual {p0}, $LYRICS_FRAGMENT->getView()$VIEW
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {p0}, $spacingMethod
            :done
            return-void
        """,
    )

    // Wrap onCreateView to configure the preview layout before onViewCreated runs (Sing / LRCLIB inspect view).
    val nativeCreateView = lyricsClass.methods.single {
        it.name == "onCreateView" &&
            it.parameterTypes == listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", BUNDLE)
    }
    val createViewParams = nativeCreateView.parameters
    val createViewFlags = nativeCreateView.accessFlags
    nativeCreateView.name = "voidhackNativeOnCreateView"
    val wrappedCreateView = ImmutableMethod(
        LYRICS_FRAGMENT,
        "onCreateView",
        createViewParams,
        VIEW,
        createViewFlags,
        null,
        null,
        MutableMethodImplementation(6),
    ).toMutable()
    wrappedCreateView.addInstructionsWithLabels(
        0,
        """
            invoke-virtual {p0, p1, p2, p3}, $LYRICS_FRAGMENT->voidhackNativeOnCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;$BUNDLE)$VIEW
            move-result-object v0
            invoke-direct {p0}, $isPreview
            move-result v1
            if-eqz v1, :done
            invoke-static {v0, p0}, $PREVIEW_HELPER->configureView(${VIEW}$PREVIEW_HOST)V
            :done
            return-object v0
        """,
    )
    lyricsClass.methods.add(wrappedCreateView)

    // Bind media browser and layout metrics when preview resumes.
    val onPreviewResume = lyricsClass.addHelper(
        name = "voidhackOnPreviewResume",
        parameters = emptyList(),
        returnType = "V",
        registers = 2,
        body = """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $LYRICS_FRAGMENT->$bindMediaMethodName()V
            invoke-virtual {p0}, $relayoutPreview
            :done
            return-void
        """,
    )
    // Scroll sync can wrap onResume before the tablet patch executes.
    val resumeBody = lyricsClass.methods.singleOrNull { it.name == "voidhackNativeOnResume" }
        ?: lyricsClass.methods.single { it.name == "onResume" && it.parameterTypes.isEmpty() }
    resumeBody.insertAfterSuperCall("onResume", onPreviewResume)

    // 1. Skip duplicate Chromecast MediaRouteButton registration in preview.
    val routeButton = lyricsClass.methods.single {
        it.parameterTypes.isEmpty() &&
            it.returnType == "Lcom/apple/android/music/player/mediarouter/cast/CustomMediaRouteButton;"
    }
    lyricsClass.wrapMethod(routeButton, "voidhackNativeMediaRouteButton", 2) { nativeName ->
        """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native
            const/4 v0, 0x0
            return-object v0
            :native
            invoke-virtual {p0}, $LYRICS_FRAGMENT->$nativeName()${routeButton.returnType}
            move-result-object v0
            return-object v0
        """
    }

    // 2. Never emit "No lyrics" alert or exit lyrics page from preview; simply hide preview content.
    val handleNoLyrics = lyricsClass.methods.single { method ->
        method.parameterTypes.isEmpty() && method.returnType == "V" &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "isStateSaved"
            }
    }
    lyricsClass.wrapMethod(handleNoLyrics, "voidhackNativeHandleNoLyrics", 3) { nativeName ->
        """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native
            invoke-virtual {p0}, $LYRICS_FRAGMENT->getView()$VIEW
            move-result-object v0
            const/4 v1, 0x0
            invoke-static {v0, v1}, $PREVIEW_HELPER->setContentVisible(${VIEW}Z)V
            return-void
            :native
            invoke-virtual {p0}, $LYRICS_FRAGMENT->$nativeName()V
            return-void
        """
    }

    // 3. Never show no_lyrics_available_message in preview; toggle content visibility cleanly.
    val showNoLyricsMsg = lyricsClass.methods.single { method ->
        method.parameterTypes == listOf("Z") && method.returnType == "V" &&
            method.instructions.none { it.opcode == Opcode.INVOKE_SUPER } &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type ==
                    "Lcom/apple/android/music/common/views/CustomTextView;"
            } &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setVisibility"
            }
    }
    lyricsClass.wrapMethod(showNoLyricsMsg, "voidhackNativeShowNoLyricsMessage", 4) { nativeName ->
        """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native
            invoke-virtual {p0}, $LYRICS_FRAGMENT->getView()$VIEW
            move-result-object v0
            xor-int/lit8 v1, p1, 0x1
            invoke-static {v0, v1}, $PREVIEW_HELPER->setContentVisible(${VIEW}Z)V
            return-void
            :native
            invoke-virtual {p0, p1}, $LYRICS_FRAGMENT->$nativeName(Z)V
            return-void
        """
    }

    // 4. Never toggle FLAG_KEEP_SCREEN_ON from preview.
    val keepScreenOn = lyricsClass.methods.single { method ->
        method.parameterTypes == listOf("Z") && method.returnType == "V" &&
            method.instructions.none { it.opcode == Opcode.INVOKE_SUPER } &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getActivity"
            } &&
            method.instructions.any {
                val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
                ref?.parameterTypes?.size == 2 && ref.parameterTypes[1] == "Z" && ref.returnType == "V"
            }
    }
    lyricsClass.wrapMethod(keepScreenOn, "voidhackNativeKeepScreenOn", 3) { nativeName ->
        """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native
            return-void
            :native
            invoke-virtual {p0, p1}, $LYRICS_FRAGMENT->$nativeName(Z)V
            return-void
        """
    }

    // 5. Never show native vocal attenuation control in preview.
    val showVocalControl = lyricsClass.methods.single { method ->
        method.parameterTypes == listOf("Z") && method.returnType == "V" &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type ==
                    "Lcom/apple/android/music/common/views/VocalAttenuationControl;"
            }
    }
    lyricsClass.wrapMethod(showVocalControl, "voidhackNativeShowVocalControl", 3) { nativeName ->
        """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native
            return-void
            :native
            invoke-virtual {p0, p1}, $LYRICS_FRAGMENT->$nativeName(Z)V
            return-void
        """
    }

    // 6. Let translation/pronunciation update run on the adapter, then sync the 5-button action row
    //    and re-hide chrome buttons in preview.
    val vmClass = mutableClassDefBy(LYRICS_VM)
    val vmField = lyricsClass.fields.single { it.type == LYRICS_VM }
    val getPronAvail = vmClass.methods.single {
        it.name == "getPronunciationAvailableLiveResult" && it.parameterTypes.isEmpty()
    }
    val getTransAvail = vmClass.methods.single {
        it.name == "getTranslationAvailableLiveResult" && it.parameterTypes.isEmpty()
    }
    val getPronSel = vmClass.methods.single {
        it.name == "getPronunciationSelectedLiveResult" && it.parameterTypes.isEmpty()
    }
    val getTransSel = vmClass.methods.single {
        it.name == "getTranslationSelectedLiveResult" && it.parameterTypes.isEmpty()
    }
    val liveDataType = getPronSel.returnType
    val getLiveValue = "${liveDataType}->getValue()Ljava/lang/Object;"
    val notifyTranslationsUpdated = lyricsClass.addHelper(
        name = "voidhackNotifyTranslationsUpdated",
        parameters = emptyList(),
        returnType = "V",
        registers = 9,
        body = """
            iget-object v7, p0, $vmField
            if-eqz v7, :done
            move-object v0, p0
            invoke-virtual {p0}, $LYRICS_FRAGMENT->getView()$VIEW
            move-result-object v1
            invoke-direct {p0}, $isPreview
            move-result v2
            invoke-virtual {v7}, $getPronAvail
            move-result-object v3
            invoke-virtual {v3}, $getLiveValue
            move-result-object v3
            check-cast v3, Ljava/lang/Boolean;
            invoke-static {v3}, $PREVIEW_HELPER->isTrue(Ljava/lang/Boolean;)Z
            move-result v3
            invoke-virtual {v7}, $getTransAvail
            move-result-object v4
            invoke-virtual {v4}, $getLiveValue
            move-result-object v4
            check-cast v4, Ljava/lang/Boolean;
            invoke-static {v4}, $PREVIEW_HELPER->isTrue(Ljava/lang/Boolean;)Z
            move-result v4
            invoke-virtual {v7}, $getPronSel
            move-result-object v5
            invoke-virtual {v5}, $getLiveValue
            move-result-object v5
            check-cast v5, Ljava/lang/Boolean;
            invoke-static {v5}, $PREVIEW_HELPER->isTrue(Ljava/lang/Boolean;)Z
            move-result v5
            invoke-virtual {v7}, $getTransSel
            move-result-object v6
            invoke-virtual {v6}, $getLiveValue
            move-result-object v6
            check-cast v6, Ljava/lang/Boolean;
            invoke-static {v6}, $PREVIEW_HELPER->isTrue(Ljava/lang/Boolean;)Z
            move-result v6
            invoke-static/range {v0 .. v6}, $ACTION_ROW->onTranslationsUpdated(${TRANSLATIONS_HOST}${VIEW}ZZZZZ)V
            :done
            return-void
        """,
    )
    val updateTranslations = lyricsClass.methods.single { method ->
        method.parameterTypes == listOf(SONG_INFO_PTR) && method.returnType == "V" &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setPronunciation"
            }
    }
    lyricsClass.wrapMethod(updateTranslations, "voidhackNativeUpdateTranslations", 3) { nativeName ->
        """
            invoke-virtual {p0, p1}, $LYRICS_FRAGMENT->$nativeName($SONG_INFO_PTR)V
            invoke-direct {p0}, $notifyTranslationsUpdated
            return-void
        """
    }

    // 6b. Never switch system bars / immersive mode or un-hide chrome from controls fade hooks in preview.
    val onControlsHidden = lyricsClass.methods.single { method ->
        method.parameterTypes == listOf("I", "Z") && method.returnType == "V" &&
            method.instructions.any { it.opcode == Opcode.INVOKE_SUPER } &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type ==
                    "Lcom/apple/android/music/common/views/VocalAttenuationControl;"
            }
    }
    lyricsClass.wrapMethod(onControlsHidden, "voidhackNativeOnControlsHidden", 4) { nativeName ->
        """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native
            return-void
            :native
            invoke-virtual {p0, p1, p2}, $LYRICS_FRAGMENT->$nativeName(IZ)V
            return-void
        """
    }
    val onControlsShowing = lyricsClass.methods.single { method ->
        method.parameterTypes == listOf("I") && method.returnType == "V" &&
            method.instructions.any { it.opcode == Opcode.INVOKE_SUPER } &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getActivity"
            } &&
            method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type ==
                    "Lcom/apple/android/music/common/views/VocalAttenuationControl;"
            }
    }
    lyricsClass.wrapMethod(onControlsShowing, "voidhackNativeOnControlsShowing", 3) { nativeName ->
        """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :native
            return-void
            :native
            invoke-virtual {p0, p1}, $LYRICS_FRAGMENT->$nativeName(I)V
            return-void
        """
    }

    // 7. Tighten top inset, inter-line spacing, and bottom scroll padding for the compact preview box in W1().
    val innerPrefix = LYRICS_FRAGMENT.removeSuffix(";") + "$"
    val spacingPuts = spacingMethod.instructions.withIndex().filter { (_, insn) ->
        if (insn.opcode != Opcode.IPUT) return@filter false
        val ref = (insn as ReferenceInstruction).reference as FieldReference
        ref.type == "I" && ref.definingClass.startsWith(innerPrefix)
    }
    check(spacingPuts.size == 6) { "Expected 6 spacing field writes in W1(), found ${spacingPuts.size}" }
    val holderType = ((spacingPuts.first().value as ReferenceInstruction).reference as FieldReference).definingClass
    val topField = (spacingPuts[0].value as ReferenceInstruction).reference as FieldReference
    val betweenField = (spacingPuts[1].value as ReferenceInstruction).reference as FieldReference
    val bottomField = (spacingPuts[2].value as ReferenceInstruction).reference as FieldReference
    val holderFields = spacingMethod.instructions
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .filter { it.definingClass == LYRICS_FRAGMENT && it.type == holderType }
    check(holderFields.size == 2) { "Expected timed and static spacing fields in W1()" }
    val timedHolderField = holderFields[0]
    val staticHolderField = holderFields[1]

    val applyPreviewSpacing = lyricsClass.addHelper(
        name = "voidhackApplyPreviewSpacing",
        parameters = emptyList(),
        returnType = "V",
        registers = 6,
        body = """
            invoke-direct {p0}, $isPreview
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $LYRICS_FRAGMENT->getView()$VIEW
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {v0}, $VIEW->getHeight()I
            move-result v1
            if-lez v1, :done
            const/4 v2, 0x0
            const v3, ${4.0f.toRawBits()}
            invoke-static {v0, v3}, $PREVIEW_HELPER->dp(${VIEW}F)I
            move-result v3
            iget-object v4, p0, $timedHolderField
            iput v2, v4, $topField
            iput v3, v4, $betweenField
            iput v1, v4, $bottomField
            const v3, ${6.0f.toRawBits()}
            invoke-static {v0, v3}, $PREVIEW_HELPER->dp(${VIEW}F)I
            move-result v3
            iget-object v4, p0, $staticHolderField
            iput v2, v4, $topField
            iput v3, v4, $betweenField
            iput v1, v4, $bottomField
            :done
            return-void
        """,
    )
    spacingMethod.addInstruction(
        spacingPuts.last().index + 1,
        "invoke-direct/range {p0 .. p0}, $applyPreviewSpacing",
    )
}

private fun BytecodePatchContext.patchPlayerActionRow(
    songClass: MutableClass,
    lyricsClass: MutableClass,
) {
    // 1. Bind extra action buttons on Song and Up Next pages (no-op on portrait layouts).
    for (pageClass in listOf(songClass, mutableClassDefBy(QUEUE_FRAGMENT))) {
        val onViewCreated = pageClass.methods.single {
            it.name == "onViewCreated" && it.parameterTypes == listOf(VIEW, BUNDLE)
        }
        val superIdx = onViewCreated.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        check(superIdx >= 0) { "Missing invoke-super in ${pageClass.type}->onViewCreated" }
        onViewCreated.addInstruction(
            superIdx + 1,
            "invoke-static/range {p1 .. p1}, $ACTION_ROW->bindPage($VIEW)V",
        )
    }

    // 2. Discover translations menu click handler (Z.onClick) and redirect PopupWindow placement upward.
    val menuTypes = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.fields.none { it.type == LYRICS_FRAGMENT }) return@classDefForEach
        val matches = classDef.methods.any { method ->
            method.name == "onClick" &&
                method.parameterTypes == listOf(VIEW) &&
                method.returnType == "V" &&
                method.implementation?.instructions?.let { insns ->
                    var hasPron = false
                    var hasTrans = false
                    var hasShow = false
                    for (insn in insns) {
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (ref.name == "matchToSystemLyricsScript") hasPron = true
                        if (ref.name == "hasTranslation") hasTrans = true
                        if (ref.definingClass == POPUP_WINDOW && ref.name == "showAsDropDown") hasShow = true
                    }
                    hasPron && hasTrans && hasShow
                } == true
        }
        if (matches) menuTypes.add(classDef.type)
    }
    val menuClass = mutableClassDefBy(menuTypes.single())
    val menuOnClick = menuClass.methods.single {
        it.name == "onClick" && it.parameterTypes == listOf(VIEW) && it.returnType == "V"
    }

    val rtlLambdaTypes = menuOnClick.instructions
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }
        .distinct()

    val showCall = menuOnClick.instructions.withIndex().single { (_, insn) ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == POPUP_WINDOW && ref.name == "showAsDropDown" &&
            ref.parameterTypes == listOf(VIEW, "I", "I")
    }
    val showRegs = showCall.value as FiveRegisterInstruction
    menuOnClick.replaceInstruction(
        showCall.index,
        "invoke-static {v${showRegs.registerC}, v${showRegs.registerD}, v${showRegs.registerE}, v${showRegs.registerF}}, $ACTION_ROW->showTranslationsMenu(${POPUP_WINDOW}${VIEW}II)V",
    )
    menuOnClick.addInstruction(0, "invoke-static/range {p1 .. p1}, $ACTION_ROW->setPendingMenuAnchor($VIEW)V")

    // Also redirect RTL PopupWindow.showAsDropDown inside the helper lambda instantiated by Z.onClick.
    for (lambdaType in rtlLambdaTypes) {
        if (lambdaType == POPUP_WINDOW || lambdaType.startsWith("Ljava/")) continue
        val lambdaDef = classDefByOrNull(lambdaType) ?: continue
        val hasRtlShow = lambdaDef.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == POPUP_WINDOW && ref.name == "showAsDropDown" &&
                    ref.parameterTypes == listOf(VIEW, "I", "I")
            } == true
        }
        if (!hasRtlShow) continue
        val mutableLambda = mutableClassDefBy(lambdaType)
        for (method in mutableLambda.methods) {
            val hits = method.instructions.withIndex().filter { (_, insn) ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == POPUP_WINDOW && ref.name == "showAsDropDown" &&
                    ref.parameterTypes == listOf(VIEW, "I", "I")
            }
            for ((idx, insn) in hits.asReversed()) {
                val regs = insn as FiveRegisterInstruction
                method.replaceInstruction(
                    idx,
                    "invoke-static {v${regs.registerC}, v${regs.registerD}, v${regs.registerE}, v${regs.registerF}}, $ACTION_ROW->showTranslationsMenu(${POPUP_WINDOW}${VIEW}II)V",
                )
            }
        }
    }

    // 3. Implement TranslationsHost on PlayerLyricsViewFragment so Song & Up Next buttons open the native menu.
    lyricsClass.interfaces.add(TRANSLATIONS_HOST)
    lyricsClass.addHelper(
        name = "voidhackOpenTranslationsMenu",
        parameters = listOf(VIEW),
        returnType = "V",
        registers = 3,
        accessFlags = AccessFlags.PUBLIC.value,
        body = """
            new-instance v0, ${menuClass.type}
            invoke-direct {v0, p0}, ${menuClass.type}-><init>($LYRICS_FRAGMENT)V
            invoke-virtual {v0, p1}, ${menuClass.type}->onClick($VIEW)V
            return-void
        """,
    )

    // 4. Sync combined selection LiveData observer (PlayerLyricsViewFragment$35) with all bound buttons.
    val nativeCreateView = lyricsClass.methods.single {
        it.name == "voidhackNativeOnCreateView" &&
            it.parameterTypes == listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", BUNDLE)
    }
    val createInsns = nativeCreateView.instructions.toList()
    val selLiveIdx = createInsns.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == LYRICS_VM && ref.name == "getTranslationOrPronunciationSelectedLiveResult"
    }
    check(selLiveIdx >= 0) { "Missing getTranslationOrPronunciationSelectedLiveResult in onCreateView" }
    val observerType = (selLiveIdx + 1 until minOf(createInsns.size, selLiveIdx + 12))
        .firstNotNullOf { i ->
            createInsns[i].takeIf { it.opcode == Opcode.NEW_INSTANCE }
                ?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
        }
    val observerClass = mutableClassDefBy(observerType)
    val outerField = observerClass.fields.single { it.type == LYRICS_FRAGMENT }
    val onChanged = observerClass.methods.single {
        it.name == "onChanged" && it.parameterTypes == listOf("Ljava/lang/Boolean;") && it.returnType == "V"
    }
    observerClass.wrapMethod(onChanged, "voidhackNativeOnChanged", 3) { nativeName ->
        """
            invoke-virtual {p0, p1}, ${observerClass.type}->$nativeName(Ljava/lang/Boolean;)V
            iget-object v0, p0, $outerField
            invoke-virtual {v0}, $LYRICS_FRAGMENT->getView()$VIEW
            move-result-object v0
            invoke-static {v0, p1}, $ACTION_ROW->onSelectionLiveDataChanged(${VIEW}Ljava/lang/Boolean;)V
            return-void
        """
    }
}

/**
 * Guards every unboxing of PlayerLyricsViewModel's pronunciation/translation selection LiveData
 * (which are CoroutineLiveData and start null until first emission), and notifies PlayerActionRow
 * when the pronunciation/translation popup menu items toggle selection.
 */
private fun BytecodePatchContext.patchSelectionLiveDataNullChecks() {
    val getters = setOf("getPronunciationSelectedLiveResult", "getTranslationSelectedLiveResult")
    var patched = 0
    var toggleHooks = 0
    classDefForEach { classDef ->
        val candidateMethods = classDef.methods.filter { method ->
            method.name != "voidhackNotifyTranslationsUpdated" && method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == LYRICS_VM && ref.name in getters
            } == true
        }
        if (candidateMethods.isEmpty()) return@classDefForEach
        val mutableClass = mutableClassDefBy(classDef.type)
        for (candidate in candidateMethods) {
            val method = mutableClass.methods.single {
                it.name == candidate.name && it.parameterTypes == candidate.parameterTypes &&
                    it.returnType == candidate.returnType
            }
            val insns = method.instructions.toList()
            val dismissesPopup = insns.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == POPUP_WINDOW && ref.name == "dismiss"
            }
            val replacements = mutableListOf<Triple<Int, Int, String>>()
            for ((index, insn) in insns.withIndex()) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != LYRICS_VM || ref.name !in getters) continue
                val read = insns.getOrNull(index + 2)
                val getValue = (read as? ReferenceInstruction)?.reference as? MethodReference
                if (getValue?.definingClass != ref.returnType || getValue.name != "getValue") continue
                val value = insns[index + 3] as OneRegisterInstruction
                val cast = insns[index + 4] as ReferenceInstruction
                check(cast.opcode == Opcode.CHECK_CAST && cast.reference.toString() == "Ljava/lang/Boolean;" &&
                    (cast as OneRegisterInstruction).registerA == value.registerA)
                val unboxIndex = index + 5
                val unbox = insns[unboxIndex]
                check((unbox as ReferenceInstruction).reference.toString() == "Ljava/lang/Boolean;->booleanValue()Z")
                val reg = when (unbox) {
                    is FiveRegisterInstruction -> unbox.registerC
                    is RegisterRangeInstruction -> unbox.startRegister
                    else -> error("Unexpected Boolean unboxing in $method")
                }
                check(reg == value.registerA)
                replacements.add(Triple(unboxIndex, reg, ref.name))
            }
            for ((unboxIndex, reg, getterName) in replacements.distinctBy { it.first }.sortedByDescending { it.first }) {
                if (dismissesPopup && unboxIndex + 1 < insns.size && insns[unboxIndex + 1].opcode == Opcode.MOVE_RESULT) {
                    val destReg = (insns[unboxIndex + 1] as OneRegisterInstruction).registerA
                    val callback = if (getterName == "getPronunciationSelectedLiveResult") {
                        "onPronunciationWasSelected"
                    } else {
                        "onTranslationWasSelected"
                    }
                    method.addInstruction(
                        unboxIndex + 2,
                        "invoke-static/range {v$destReg .. v$destReg}, $ACTION_ROW->$callback(Z)V",
                    )
                    toggleHooks++
                }
                method.replaceInstruction(
                    unboxIndex,
                    "invoke-static/range {v$reg .. v$reg}, $PREVIEW_HELPER->isTrue(Ljava/lang/Boolean;)Z",
                )
                patched++
            }
        }
    }
    check(patched >= 2) { "Expected at least 2 lyrics selection LiveData unboxing sites, patched $patched" }
    check(toggleHooks == 2) { "Expected pronunciation and translation toggle callbacks, patched $toggleHooks" }
}

private fun MutableClass.insertAfterSuper(
    methodName: String,
    parameterTypes: List<String>,
    helper: MethodReference,
) {
    val method = methods.single { it.name == methodName && it.parameterTypes == parameterTypes }
    method.insertAfterSuperCall(methodName, helper)
}

private fun MutableMethod.insertAfterSuperCall(methodName: String, helper: MethodReference) {
    val superIndex = instructions.withIndex().single { (_, insn) ->
        val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
        (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            call?.name == methodName && call.parameterTypes == parameterTypes
    }.index
    addInstruction(superIndex + 1, "invoke-direct/range {p0 .. p0}, $helper")
}

private fun MutableMethod.replaceVmGetter(getterName: String, helper: MethodReference) {
    val match = instructions.withIndex().single { (_, insn) ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == LYRICS_VM && ref.name == getterName
    }
    replaceInstruction(match.index, "invoke-direct/range {p0 .. p0}, $helper")
}

// A song can offer pronunciation while individual lead or backing lines have no reading.
// Give the native binders matching text and word timings. They already hide identical
// primary and secondary lines, including when the user prefers the original.
internal fun BytecodePatchContext.useOriginalForMissingPronunciation() {
    val line = mutableClassDefBy("Lcom/apple/android/music/ttml/javanative/model/LyricsLine\$LyricsLineNative;")
    val replacements = listOf(
        Triple("getHtmlPronunciationLineText", "getHtmlLineText", "getHtmlPronunciationLineText"),
        Triple("getPronunciationWords", "getWords", "getHtmlPronunciationLineText"),
        Triple("getHtmlPronunciationBackgroundVocalsLineText", "getHtmlBackgroundVocalsLineText", "getHtmlPronunciationBackgroundVocalsLineText"),
        Triple("getPronunciationBackgroundWords", "getBackgroundWords", "getHtmlPronunciationBackgroundVocalsLineText"),
    ).associate { (readingName, originalName, textName) ->
        val reading = line.methods.single { it.name == readingName && AccessFlags.NATIVE.isSet(it.accessFlags) }
        val original = line.methods.single {
            it.name == originalName && it.parameterTypes == reading.parameterTypes && it.returnType == reading.returnType
        }
        val text = line.methods.single { it.name == textName }
        val args = if (reading.parameterTypes.isEmpty()) "{p0}" else "{p0, p1}"
        val readWords = if (reading == text) "" else "invoke-virtual $args, $reading\nmove-result-object v0"
        reading to line.addHelper(
            name = "voidhack${readingName.removePrefix("get")}OrOriginal",
            parameters = reading.parameterTypes.map(CharSequence::toString),
            returnType = reading.returnType,
            registers = 3 + reading.parameterTypes.size,
            accessFlags = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            body = """
                invoke-virtual {p0}, $text
                move-result-object v0
                if-eqz v0, :original
                invoke-static {v0}, Landroid/text/TextUtils;->getTrimmedLength(Ljava/lang/CharSequence;)I
                move-result v1
                if-eqz v1, :original
                $readWords
                return-object v0
                :original
                invoke-virtual $args, $original
                move-result-object v0
                return-object v0
            """,
        )
    }
    val base = InlinePronunciation.classDef.superclass
    val holderType = lyricsViewHolderType()
    var patchedBinders = 0
    classDefForEach { clazz ->
        if (clazz.superclass != base) return@classDefForEach
        val bind = mutableClassDefBy(clazz.type).methods.singleOrNull { method ->
            method.parameterTypes == listOf(holderType, "I") &&
                method.instructions.any { ((it as? ReferenceInstruction)?.reference as? MethodReference) in replacements }
        } ?: return@classDefForEach
        for ((index, insn) in bind.instructions.withIndex()) {
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            val replacement = replacements[ref] ?: continue
            val call = when (insn) {
                is RegisterRangeInstruction -> "invoke-virtual/range {v${insn.startRegister} .. v${insn.startRegister + insn.registerCount - 1}}"
                is FiveRegisterInstruction -> {
                    val args = if (insn.registerCount == 1) "v${insn.registerC}" else "v${insn.registerC}, v${insn.registerD}"
                    "invoke-virtual {$args}"
                }
                else -> error("Unexpected lyric getter instruction $insn")
            }
            bind.replaceInstruction(index, "$call, $replacement")
        }
        patchedBinders++
    }
    check(patchedBinders == 2) { "Expected line-synced and word-synced lyrics binders" }
}

internal fun MutableClass.addHelper(
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    accessFlags: Int = AccessFlags.PRIVATE.value,
    body: String,
): MutableMethod {
    val method = ImmutableMethod(
        type,
        name,
        parameters.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        accessFlags,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable()
    method.addInstructionsWithLabels(0, body)
    methods.add(method)
    return method
}

private fun MutableClass.wrapMethod(
    target: MutableMethod,
    nativeName: String,
    registers: Int,
    body: (String) -> String,
) {
    val originalName = target.name
    val params = target.parameters
    val returnType = target.returnType
    val flags = target.accessFlags
    target.name = nativeName
    val wrapper = ImmutableMethod(
        type,
        originalName,
        params,
        returnType,
        flags,
        null,
        null,
        MutableMethodImplementation(registers),
    ).toMutable()
    wrapper.addInstructionsWithLabels(0, body(nativeName))
    methods.add(wrapper)
}

private fun MutableMethod.hasStringContaining(substring: String): Boolean =
    implementation?.instructions?.any { insn ->
        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains(substring) == true
    } == true
