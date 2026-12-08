package dev.materialtidal.patches.tidal.layout.widget

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.EXPRESSIVE_WIDGET_BRIDGE_CLASS
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.MATERIAL_YOU_CONFIG_CLASS
import dev.materialtidal.patches.tidal.theme.materialyou.materialYouThemePatch
import org.w3c.dom.Element

private val WIDGET_COLOR_STYLE_CHOICES = mapOf(
    "Cover + Monet (Recommended)" to 0,
    "System Monet" to 1,
    "Vibrant Monet" to 2,
)

private val WIDGET_CORNER_STYLE_CHOICES = mapOf(
    "Expressive Pill (Recommended)" to 0,
    "Rounded (20dp)" to 1,
)

@Suppress("unused")
val expressiveWidgetPatch = patch(
    name = "M3 homescreen widgets",
    description = "Upgrades TIDAL's homescreen widgets to Material 3 Expressive with rounded pills, cover art, dynamic Monet colors, Play/Pause/Next/Prev/Favorite controls, and adds scalable Cover Art and Split-Pill widgets.",
    default = true,
) {
    dependsOn(materialYouThemePatch)

    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val widgetColorStyleOption by intOption(
        key = "widgetColorStyle",
        default = 0,
        values = WIDGET_COLOR_STYLE_CHOICES,
        title = "Widget color style",
        description = "Controls how homescreen widgets blend cover artwork colors with Material You Monet tones (also adjustable live in Settings → MaterialTidal).",
        required = true,
    )

    val widgetCornerStyleOption by intOption(
        key = "widgetCornerStyle",
        default = 0,
        values = WIDGET_CORNER_STYLE_CHOICES,
        title = "Widget corner geometry",
        description = "Chooses between full stadium pills / 28dp squircles or 20dp rounded corners.",
        required = true,
    )

    val widgetShowFavoriteOption by booleanOption(
        key = "widgetShowFavorite",
        default = true,
        title = "Show Favorite heart button",
        description = "Displays the Favorite toggle button on wide and expanded homescreen widgets.",
        required = true,
    )

    execute {
        val colorStyle = widgetColorStyleOption ?: 0
        val cornerStyle = widgetCornerStyleOption ?: 0
        val showFavorite = widgetShowFavoriteOption ?: true

        // 1. Mark patch installed and wire default options on MaterialYouConfig.
        mutableClassDefBy(MATERIAL_YOU_CONFIG_CLASS).apply {
            methods.single { it.name == "isExpressiveWidgetPatchInstalled" }.returnEarly(true)
            methods.single { it.name == "defaultWidgetColorStyle" }.returnEarly(colorStyle)
            methods.single { it.name == "defaultWidgetCornerStyle" }.returnEarly(cornerStyle)
            methods.single { it.name == "defaultWidgetShowFavorite" }.returnEarly(showFavorite)
        }

        // 2. Match TIDAL's widget classes & resolve obfuscated symbols dynamically.
        val baseOnReceiveMatch = WidgetBaseProviderOnReceiveFingerprint.matchSingle()
        val broadcastClinitMatch = WidgetBroadcastDispatcherClinitFingerprint.matchSingle()
        val widgetViewCtorMatch = PlayerWidgetViewCtorFingerprint.matchSingle()
        val widgetViewIntentMatch = PlayerWidgetViewBuildIntentFingerprint.matchSingle()
        val presenterInitMatch = WidgetPresenterInitFingerprint.matchSingle()
        val presenterClass = mutableClassDefBy(presenterInitMatch.classDef.type)
        val presenterUpdateMethod = presenterClass.methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType == "V" &&
                m.instructions.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "canSkipToPreviousOrRewind"
                }
        } ?: throw PatchException("Could not find update() method on ${presenterClass.type}")

        val resolved = resolveWidgetSymbols(
            baseOnReceive = baseOnReceiveMatch.method,
            widgetViewCtor = widgetViewCtorMatch.method,
            widgetViewIntent = widgetViewIntentMatch.method,
            presenterInit = presenterInitMatch.method,
            presenterUpdate = presenterUpdateMethod,
        )

        val rxObservableClass = mutableClassDefBy("Lrx/Observable;")
        val rxSubscribeNoArg = rxObservableClass.methods.firstOrNull {
            it.name == "subscribe" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("Could not find 0-arg subscribe() on Lrx/Observable;")

        // 3. Implement ExpressiveWidgetBridge native* Dalvik stubs.
        val bridgeClass = mutableClassDefBy(EXPRESSIVE_WIDGET_BRIDGE_CLASS)
        wireWidgetBridgeStubs(bridgeClass, resolved, rxSubscribeNoArg)

        // 4. Hook Lth1; (base AppWidgetProvider for MiniPlayerWidgetReceiver & PlayerWidgetReceiver).
        val baseProviderClass = mutableClassDefBy(baseOnReceiveMatch.classDef.type)
        val baseOnUpdateMethod = baseProviderClass.methods.single {
            it.name == "onUpdate" &&
                it.parameterTypes.map { p -> p.toString() } ==
                listOf("Landroid/content/Context;", "Landroid/appwidget/AppWidgetManager;", "[I") &&
                it.returnType == "V"
        }

        // 4a. Hook onUpdate -> delegate to ExpressiveWidgetBridge.onNativeProviderUpdate
        baseOnUpdateMethod.replaceInstruction(
            0,
            "invoke-static { p0, p1, p2, p3 }, $EXPRESSIVE_WIDGET_BRIDGE_CLASS->onNativeProviderUpdate(Landroid/appwidget/AppWidgetProvider;Landroid/content/Context;Landroid/appwidget/AppWidgetManager;[I)V",
        )
        baseOnUpdateMethod.addInstructions(1, "return-void")

        // 4b. Hook onReceive right after super.onReceive(...) so FAVORITE_BUTTON_CLICKED still falls
        //     through to TIDAL's native RxJava favorite toggle, while all update actions render M3 widgets.
        val superIdx = baseOnReceiveMatch.method.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_SUPER &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == "Landroid/appwidget/AppWidgetProvider;" && it.name == "onReceive"
                } == true
        }
        if (superIdx < 0) {
            throw PatchException("Could not locate super.onReceive in ${baseProviderClass.type}.onReceive")
        }
        baseOnReceiveMatch.method.addInstructionsWithLabels(
            superIdx + 1,
            """
                invoke-static { p0, p1, p2 }, $EXPRESSIVE_WIDGET_BRIDGE_CLASS->onNativeProviderReceive(Landroid/appwidget/AppWidgetProvider;Landroid/content/Context;Landroid/content/Intent;)Z
                move-result v0
                if-eqz v0, :mt_native_receive
                return-void
                :mt_native_receive
                nop
            """.trimIndent(),
        )

        // 4c. Add onAppWidgetOptionsChanged(Context, AppWidgetManager, int, Bundle)V to Lth1;
        addOnAppWidgetOptionsChanged(baseProviderClass)

        // 5. Hook Lv9k;.c(String)V so custom widgets also refresh on every playback/favorite broadcast.
        val broadcastDispatcherClass = mutableClassDefBy(broadcastClinitMatch.classDef.type)
        val broadcastSendMethod = broadcastDispatcherClass.methods.single {
            (it.accessFlags and AccessFlags.STATIC.value) != 0 &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") &&
                it.returnType == "V"
        }
        hookAfterStaticStringVoid(
            broadcastSendMethod,
            "$EXPRESSIVE_WIDGET_BRIDGE_CLASS->onBroadcastAction(Ljava/lang/String;)V",
        )

        // 6. Add M3 Expressive drawables, layouts, provider XMLs, and AndroidManifest entries.
        applyWidgetResources()
    }
}

private data class ResolvedWidgetSymbols(
    val appCompanionGet: MethodReference,
    val appGetGraph: MethodReference,
    val graphCastType: String,
    val graphGetPlaybackMgr: MethodReference,
    val graphGetTokenHelper: MethodReference,
    val playbackMgrType: String,
    val getCurrentItem: MethodReference,
    val getMediaItemParent: MethodReference,
    val canSkipPrev: MethodReference,
    val canSkipNext: MethodReference,
    val isFavoriteMediaItem: MethodReference,
    val toggleFavoriteMediaItem: MethodReference,
    val rxIoScheduler: MethodReference,
    val rxSubscribeOn: MethodReference,
    val playerCompanionGet: MethodReference,
    val playerField: FieldReference,
    val playerStateField: FieldReference,
    val musicServiceStateType: String,
    val tokenGet: MethodReference,
    val mediaButtonPendingIntent: MethodReference,
    val musicServiceIntentFactory: MethodReference,
    val loginActionWidgetField: FieldReference,
)

private fun resolveWidgetSymbols(
    baseOnReceive: MutableMethod,
    widgetViewCtor: MutableMethod,
    widgetViewIntent: MutableMethod,
    presenterInit: MutableMethod,
    presenterUpdate: MutableMethod,
): ResolvedWidgetSymbols {
    fun firstCall(method: MutableMethod, pred: (MethodReference) -> Boolean): MethodReference =
        method.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull(pred)
            ?: throw PatchException("Missing expected method call in ${method.definingClass}.${method.name}")

    fun firstField(method: MutableMethod, pred: (FieldReference) -> Boolean): FieldReference =
        method.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .firstOrNull(pred)
            ?: throw PatchException("Missing expected field access in ${method.definingClass}.${method.name}")

    val appCompanionGet = firstCall(widgetViewCtor) {
        it.definingClass == "Lcom/aspiro/wamp/App\$a;" && it.returnType == "Lcom/aspiro/wamp/App;"
    }
    val appGetGraph = firstCall(widgetViewCtor) {
        it.definingClass == "Lcom/aspiro/wamp/App;" && it.parameterTypes.isEmpty() &&
            it.returnType != "Lcom/aspiro/wamp/App;" && it.returnType != "Landroid/content/Context;"
    }

    val graphGetPlaybackMgr = firstCall(presenterInit) {
        it.parameterTypes.isEmpty() && it.definingClass != "Lcom/aspiro/wamp/App;" &&
            it.definingClass != "Lcom/aspiro/wamp/App\$a;" &&
            it.definingClass != "Ljava/lang/Object;" &&
            !it.returnType.startsWith("Landroid/")
    }
    val graphCastType = graphGetPlaybackMgr.definingClass
    val playbackMgrType = graphGetPlaybackMgr.returnType

    val tokenGet = firstCall(widgetViewIntent) {
        it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }
    val graphGetTokenHelper = firstCall(widgetViewCtor) {
        it.definingClass == graphCastType && it.returnType == tokenGet.definingClass
    }
    val musicServiceIntentFactory = firstCall(widgetViewIntent) {
        it.definingClass == "Lcom/aspiro/wamp/player/MusicService\$a;" &&
            it.parameterTypes.map { p -> p.toString() } ==
            listOf("Landroid/content/ComponentName;", "Ljava/lang/String;", "Ljava/lang/String;") &&
            it.returnType == "Landroid/content/Intent;"
    }

    val getCurrentItem = firstCall(presenterUpdate) {
        it.definingClass == playbackMgrType && it.name == "getCurrentItem"
    }
    val getMediaItemParent = firstCall(presenterUpdate) {
        it.name == "getMediaItemParent" && it.returnType == "Lcom/aspiro/wamp/model/MediaItemParent;"
    }
    val canSkipPrev = firstCall(presenterUpdate) {
        it.definingClass == playbackMgrType && it.name == "canSkipToPreviousOrRewind"
    }
    val canSkipNext = firstCall(presenterUpdate) {
        it.definingClass == playbackMgrType &&
            it.parameterTypes.isEmpty() &&
            it.returnType == "Z" &&
            it.name != "canSkipToPreviousOrRewind"
    }
    val isFavoriteMediaItem = firstCall(presenterUpdate) {
        it.parameterTypes.map { p -> p.toString() } == listOf("Lcom/aspiro/wamp/model/MediaItem;") &&
            it.returnType == "Z"
    }
    val playerCompanionGet = firstCall(presenterUpdate) {
        it.definingClass == "Lcom/aspiro/wamp/player/a\$c;" && it.returnType == "Lcom/aspiro/wamp/player/a;"
    }
    val playerField = firstField(presenterUpdate) {
        it.definingClass == "Lcom/aspiro/wamp/player/a;" && it.type.startsWith("Lcom/aspiro/wamp/player/")
    }
    val playerStateField = firstField(presenterUpdate) {
        it.definingClass == playerField.type && it.type == "Lcom/aspiro/wamp/enums/MusicServiceState;"
    }
    val mediaButtonPendingIntent = firstCall(presenterUpdate) {
        it.definingClass == "Landroidx/media/session/MediaButtonReceiver;" &&
            it.name == "buildMediaButtonPendingIntent"
    }

    val loginActionWidgetField = firstField(presenterInit) {
        it.definingClass == "Lcom/aspiro/wamp/enums/LoginAction;" && it.name == "WIDGET"
    }

    val toggleFavoriteMediaItem = firstCall(baseOnReceive) {
        it.definingClass == isFavoriteMediaItem.definingClass &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Lcom/aspiro/wamp/model/MediaItem;", "Z") &&
            it.returnType == "Lrx/Observable;"
    }
    val rxIoScheduler = firstCall(baseOnReceive) {
        it.definingClass == "Lrx/schedulers/Schedulers;" && it.name == "io" && it.parameterTypes.isEmpty()
    }
    val rxSubscribeOn = firstCall(baseOnReceive) {
        it.definingClass == "Lrx/Observable;" && it.name == "subscribeOn"
    }

    return ResolvedWidgetSymbols(
        appCompanionGet = appCompanionGet,
        appGetGraph = appGetGraph,
        graphCastType = graphCastType,
        graphGetPlaybackMgr = graphGetPlaybackMgr,
        graphGetTokenHelper = graphGetTokenHelper,
        playbackMgrType = playbackMgrType,
        getCurrentItem = getCurrentItem,
        getMediaItemParent = getMediaItemParent,
        canSkipPrev = canSkipPrev,
        canSkipNext = canSkipNext,
        isFavoriteMediaItem = isFavoriteMediaItem,
        toggleFavoriteMediaItem = toggleFavoriteMediaItem,
        rxIoScheduler = rxIoScheduler,
        rxSubscribeOn = rxSubscribeOn,
        playerCompanionGet = playerCompanionGet,
        playerField = playerField,
        playerStateField = playerStateField,
        musicServiceStateType = "Lcom/aspiro/wamp/enums/MusicServiceState;",
        tokenGet = tokenGet,
        mediaButtonPendingIntent = mediaButtonPendingIntent,
        musicServiceIntentFactory = musicServiceIntentFactory,
        loginActionWidgetField = loginActionWidgetField,
    )
}

private fun wireWidgetBridgeStubs(
    bridgeClass: MutableClass,
    s: ResolvedWidgetSymbols,
    rxSubscribeNoArg: MethodReference,
) {
    replaceBridgeMethod(
        bridgeClass,
        "nativeGetApplicationContext",
        """
            invoke-static {}, ${s.appCompanionGet}
            move-result-object v0
            if-nez v0, :have_app
            const/4 v0, 0x0
            return-object v0
            :have_app
            invoke-virtual { v0 }, Lcom/aspiro/wamp/App;->getApplicationContext()Landroid/content/Context;
            move-result-object v0
            return-object v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeGetCurrentItem",
        """
            invoke-static {}, ${s.appCompanionGet}
            move-result-object v0
            invoke-virtual { v0 }, ${s.appGetGraph}
            move-result-object v0
            check-cast v0, ${s.graphCastType}
            invoke-virtual { v0 }, ${s.graphGetPlaybackMgr}
            move-result-object v0
            invoke-interface { v0 }, ${s.getCurrentItem}
            move-result-object v0
            return-object v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeCanSkipPrev",
        """
            invoke-static {}, ${s.appCompanionGet}
            move-result-object v0
            invoke-virtual { v0 }, ${s.appGetGraph}
            move-result-object v0
            check-cast v0, ${s.graphCastType}
            invoke-virtual { v0 }, ${s.graphGetPlaybackMgr}
            move-result-object v0
            invoke-interface { v0 }, ${s.canSkipPrev}
            move-result v0
            return v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeCanSkipNext",
        """
            invoke-static {}, ${s.appCompanionGet}
            move-result-object v0
            invoke-virtual { v0 }, ${s.appGetGraph}
            move-result-object v0
            check-cast v0, ${s.graphCastType}
            invoke-virtual { v0 }, ${s.graphGetPlaybackMgr}
            move-result-object v0
            invoke-interface { v0 }, ${s.canSkipNext}
            move-result v0
            return v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeIsFavoriteMediaItem",
        """
            if-nez p0, :not_null
            const/4 v0, 0x0
            return v0
            :not_null
            check-cast p0, Lcom/aspiro/wamp/model/MediaItem;
            invoke-static { p0 }, ${s.isFavoriteMediaItem}
            move-result v0
            return v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeGetServicePlayState",
        """
            invoke-static {}, ${s.playerCompanionGet}
            move-result-object v0
            if-eqz v0, :idle
            iget-object v0, v0, ${s.playerField}
            if-eqz v0, :idle
            iget-object v0, v0, ${s.playerStateField}
            if-eqz v0, :idle
            sget-object v1, ${s.musicServiceStateType}->PLAYING:${s.musicServiceStateType}
            if-ne v0, v1, :check_prep
            const/4 v0, 0x1
            return v0
            :check_prep
            sget-object v1, ${s.musicServiceStateType}->PREPARING:${s.musicServiceStateType}
            if-eq v0, v1, :buffering
            sget-object v1, ${s.musicServiceStateType}->SEEKING:${s.musicServiceStateType}
            if-ne v0, v1, :idle
            :buffering
            const/4 v0, 0x2
            return v0
            :idle
            const/4 v0, 0x0
            return v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeGetWidgetCommandToken",
        """
            invoke-static {}, ${s.appCompanionGet}
            move-result-object v0
            invoke-virtual { v0 }, ${s.appGetGraph}
            move-result-object v0
            check-cast v0, ${s.graphCastType}
            invoke-virtual { v0 }, ${s.graphGetTokenHelper}
            move-result-object v0
            invoke-virtual { v0 }, ${s.tokenGet}
            move-result-object v0
            return-object v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeBuildMediaButtonPauseIntent",
        """
            const-wide/16 v0, 0x200
            invoke-static { p0, v0, v1 }, ${s.mediaButtonPendingIntent}
            move-result-object v0
            return-object v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeBuildMusicServiceIntent",
        """
            new-instance v0, Landroid/content/ComponentName;
            const-class v1, Lcom/aspiro/wamp/player/MusicService;
            invoke-direct { v0, p0, v1 }, Landroid/content/ComponentName;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
            invoke-static { v0, p1, p2 }, ${s.musicServiceIntentFactory}
            move-result-object v0
            return-object v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeBuildLauncherIntent",
        """
            new-instance v0, Landroid/content/Intent;
            const-class v1, Lcom/aspiro/wamp/launcher/LauncherActivity;
            invoke-direct { v0, p0, v1 }, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
            sget-object v1, ${s.loginActionWidgetField}
            const-string v2, "login_action"
            invoke-virtual { v0, v2, v1 }, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/io/Serializable;)Landroid/content/Intent;
            return-object v0
        """,
    )

    replaceBridgeMethod(
        bridgeClass,
        "nativeToggleCurrentFavorite",
        """
            invoke-static {}, ${s.appCompanionGet}
            move-result-object v0
            invoke-virtual { v0 }, ${s.appGetGraph}
            move-result-object v0
            check-cast v0, ${s.graphCastType}
            invoke-virtual { v0 }, ${s.graphGetPlaybackMgr}
            move-result-object v0
            invoke-interface { v0 }, ${s.getCurrentItem}
            move-result-object v0
            if-nez v0, :have_item
            return-void
            :have_item
            invoke-interface { v0 }, ${s.getMediaItemParent}
            move-result-object v0
            if-nez v0, :have_parent
            return-void
            :have_parent
            invoke-virtual { v0 }, Lcom/aspiro/wamp/model/MediaItemParent;->getMediaItem()Lcom/aspiro/wamp/model/MediaItem;
            move-result-object v0
            if-nez v0, :have_media
            return-void
            :have_media
            invoke-static { v0 }, ${s.isFavoriteMediaItem}
            move-result v1
            invoke-static { v0, v1 }, ${s.toggleFavoriteMediaItem}
            move-result-object v0
            invoke-static {}, ${s.rxIoScheduler}
            move-result-object v1
            invoke-virtual { v0, v1 }, ${s.rxSubscribeOn}
            move-result-object v0
            invoke-virtual { v0 }, $rxSubscribeNoArg
            return-void
        """,
    )
}

private fun replaceBridgeMethod(
    bridgeClass: MutableClass,
    methodName: String,
    smali: String,
) {
    val oldMethod = bridgeClass.methods.singleOrNull { it.name == methodName }
        ?: throw PatchException("Bridge method not found: ${bridgeClass.type}->$methodName")

    val paramWords = oldMethod.parameters.sumOf { if (it.type == "J" || it.type == "D") 2 else 1 }
    val newMethod = ImmutableMethod(
        bridgeClass.type,
        oldMethod.name,
        oldMethod.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) },
        oldMethod.returnType,
        oldMethod.accessFlags,
        oldMethod.annotations,
        oldMethod.hiddenApiRestrictions,
        MutableMethodImplementation(8 + paramWords),
    ).toMutable()

    newMethod.addInstructionsWithLabels(0, smali.trimIndent())
    bridgeClass.methods.remove(oldMethod)
    bridgeClass.methods.add(newMethod)
}

private fun addOnAppWidgetOptionsChanged(baseProviderClass: MutableClass) {
    val params = listOf(
        "Landroid/content/Context;",
        "Landroid/appwidget/AppWidgetManager;",
        "I",
        "Landroid/os/Bundle;",
    )
    if (baseProviderClass.methods.any {
            it.name == "onAppWidgetOptionsChanged" &&
                it.parameterTypes.map { p -> p.toString() } == params
        }
    ) {
        return
    }
    val newMethod = ImmutableMethod(
        baseProviderClass.type,
        "onAppWidgetOptionsChanged",
        params.mapIndexed { idx, t -> ImmutableMethodParameter(t, null, "p$idx") },
        "V",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(5),
    ).toMutable()

    newMethod.addInstructions(
        0,
        """
            invoke-static { p0, p1, p2, p3, p4 }, $EXPRESSIVE_WIDGET_BRIDGE_CLASS->onProviderOptionsChanged(Landroid/appwidget/AppWidgetProvider;Landroid/content/Context;Landroid/appwidget/AppWidgetManager;ILandroid/os/Bundle;)V
            return-void
        """.trimIndent(),
    )
    baseProviderClass.methods.add(newMethod)
}

private fun hookAfterStaticStringVoid(method: MutableMethod, bridgeMethodSig: String) {
    val (cloned, added) = method.addFreeRegisters(1)
    val saveReg = cloned.implementation!!.registerCount - 1
    val origP0 = cloned.p0Register - 1
    cloned.addInstructions(added, "move-object/from16 v$saveReg, v$origP0")

    val retIndices = cloned.instructions.withIndex()
        .filter { it.index > added && it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .sortedDescending()
    if (retIndices.isEmpty()) {
        throw PatchException("No return-void found in ${cloned.definingClass}.${cloned.name}")
    }
    for (retIdx in retIndices) {
        cloned.replaceInstruction(
            retIdx,
            "invoke-static/range { v$saveReg .. v$saveReg }, $bridgeMethodSig",
        )
        cloned.addInstructions(retIdx + 1, "return-void")
    }
}

private fun writeResourceXml(path: String, content: String) {
    val file = resourceFile(path, copy = false)
    file.parentFile?.mkdirs()
    file.writeText(content.trimIndent() + "\n", Charsets.UTF_8)
}

private fun applyWidgetResources() {
    // 1. Preview drawables (using Android 12+ system Monet colors for instant Widget Picker previews)
    writeResourceXml(
        "res/drawable/mt_widget_preview_pill_bg.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
            <solid android:color="@android:color/system_neutral1_900" />
            <corners android:radius="36dp" />
            <stroke android:width="1dp" android:color="@android:color/system_neutral1_700" />
        </shape>
        """,
    )
    writeResourceXml(
        "res/drawable/mt_widget_preview_card_bg.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
            <solid android:color="@android:color/system_neutral1_900" />
            <corners android:radius="28dp" />
            <stroke android:width="1dp" android:color="@android:color/system_neutral1_700" />
        </shape>
        """,
    )
    writeResourceXml(
        "res/drawable/mt_widget_preview_art_bg.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
            <gradient
                android:angle="270"
                android:startColor="@android:color/system_accent2_700"
                android:endColor="@android:color/system_neutral1_900" />
            <corners android:radius="28dp" />
            <stroke android:width="1dp" android:color="@android:color/system_neutral1_700" />
        </shape>
        """,
    )
    writeResourceXml(
        "res/drawable/mt_widget_preview_split_bg.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
            <solid android:color="@android:color/system_neutral1_900" />
            <corners android:radius="24dp" />
            <stroke android:width="1dp" android:color="@android:color/system_neutral1_700" />
        </shape>
        """,
    )
    writeResourceXml(
        "res/drawable/mt_widget_preview_cover_bg.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
            <solid android:color="@android:color/system_accent1_200" />
            <corners android:radius="16dp" />
        </shape>
        """,
    )
    writeResourceXml(
        "res/drawable/mt_widget_preview_play_bg.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
            <solid android:color="@android:color/system_accent1_200" />
            <corners android:radius="18dp" />
        </shape>
        """,
    )
    writeResourceXml(
        "res/drawable/mt_widget_preview_btn_bg.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
            <solid android:color="@android:color/system_accent2_700" />
        </shape>
        """,
    )

    // 2. Responsive RemoteViews layout XMLs (strictly framework views for launcher compatibility)
    writeResourceXml(
        "res/layout/mt_widget_pill_compact.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
            android:id="@+id/mt_w_root"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="4dp">
            <ImageView
                android:id="@+id/mt_w_bg"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:scaleType="fitXY"
                android:src="@drawable/mt_widget_preview_pill_bg" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="10dp"
                android:paddingEnd="10dp">
                <ImageView
                    android:id="@+id/mt_w_cover"
                    android:layout_width="44dp"
                    android:layout_height="44dp"
                    android:scaleType="centerCrop"
                    android:src="@drawable/mt_widget_preview_cover_bg" />
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:gravity="end|center_vertical"
                    android:orientation="horizontal">
                    <ImageView
                        android:id="@+id/mt_w_play"
                        android:layout_width="42dp"
                        android:layout_height="38dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_play_bg" />
                    <ImageView
                        android:id="@+id/mt_w_next"
                        android:layout_width="36dp"
                        android:layout_height="36dp"
                        android:layout_marginStart="6dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                </LinearLayout>
            </LinearLayout>
        </RelativeLayout>
        """,
    )

    writeResourceXml(
        "res/layout/mt_widget_pill_medium.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
            android:id="@+id/mt_w_root"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="4dp">
            <ImageView
                android:id="@+id/mt_w_bg"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:scaleType="fitXY"
                android:src="@drawable/mt_widget_preview_pill_bg" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="10dp"
                android:paddingEnd="10dp">
                <ImageView
                    android:id="@+id/mt_w_cover"
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:scaleType="centerCrop"
                    android:src="@drawable/mt_widget_preview_cover_bg" />
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="10dp"
                    android:layout_marginEnd="8dp"
                    android:layout_weight="1"
                    android:orientation="vertical">
                    <TextView
                        android:id="@+id/mt_w_title"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:fontFamily="sans-serif-medium"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="MaterialTidal"
                        android:textColor="@android:color/system_neutral1_50"
                        android:textSize="14sp"
                        android:textStyle="bold" />
                    <TextView
                        android:id="@+id/mt_w_artist"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="M3 Expressive Pill"
                        android:textColor="@android:color/system_neutral2_200"
                        android:textSize="12sp" />
                </LinearLayout>
                <ImageView
                    android:id="@+id/mt_w_play"
                    android:layout_width="42dp"
                    android:layout_height="38dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_play_bg" />
                <ImageView
                    android:id="@+id/mt_w_next"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_marginStart="6dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_btn_bg" />
            </LinearLayout>
        </RelativeLayout>
        """,
    )

    writeResourceXml(
        "res/layout/mt_widget_pill_wide.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
            android:id="@+id/mt_w_root"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="4dp">
            <ImageView
                android:id="@+id/mt_w_bg"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:scaleType="fitXY"
                android:src="@drawable/mt_widget_preview_pill_bg" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="10dp"
                android:paddingEnd="10dp">
                <ImageView
                    android:id="@+id/mt_w_cover"
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:scaleType="centerCrop"
                    android:src="@drawable/mt_widget_preview_cover_bg" />
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="10dp"
                    android:layout_marginEnd="8dp"
                    android:layout_weight="1"
                    android:orientation="vertical">
                    <TextView
                        android:id="@+id/mt_w_title"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:fontFamily="sans-serif-medium"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="MaterialTidal"
                        android:textColor="@android:color/system_neutral1_50"
                        android:textSize="14sp"
                        android:textStyle="bold" />
                    <TextView
                        android:id="@+id/mt_w_artist"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="M3 Expressive Pill"
                        android:textColor="@android:color/system_neutral2_200"
                        android:textSize="12sp" />
                </LinearLayout>
                <ImageView
                    android:id="@+id/mt_w_heart"
                    android:layout_width="32dp"
                    android:layout_height="32dp"
                    android:layout_marginEnd="4dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_btn_bg" />
                <ImageView
                    android:id="@+id/mt_w_prev"
                    android:layout_width="34dp"
                    android:layout_height="34dp"
                    android:layout_marginEnd="4dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_btn_bg" />
                <ImageView
                    android:id="@+id/mt_w_play"
                    android:layout_width="42dp"
                    android:layout_height="38dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_play_bg" />
                <ImageView
                    android:id="@+id/mt_w_next"
                    android:layout_width="34dp"
                    android:layout_height="34dp"
                    android:layout_marginStart="4dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_btn_bg" />
            </LinearLayout>
        </RelativeLayout>
        """,
    )

    writeResourceXml(
        "res/layout/mt_widget_card_medium.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
            android:id="@+id/mt_w_root"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="4dp">
            <ImageView
                android:id="@+id/mt_w_bg"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:scaleType="fitXY"
                android:src="@drawable/mt_widget_preview_card_bg" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="vertical"
                android:padding="14dp">
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="1"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">
                    <ImageView
                        android:id="@+id/mt_w_cover"
                        android:layout_width="58dp"
                        android:layout_height="58dp"
                        android:scaleType="centerCrop"
                        android:src="@drawable/mt_widget_preview_cover_bg" />
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="12dp"
                        android:layout_marginEnd="8dp"
                        android:layout_weight="1"
                        android:orientation="vertical">
                        <TextView
                            android:id="@+id/mt_w_title"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:ellipsize="end"
                            android:fontFamily="sans-serif-medium"
                            android:includeFontPadding="false"
                            android:maxLines="1"
                            android:text="MaterialTidal"
                            android:textColor="@android:color/system_neutral1_50"
                            android:textSize="15sp"
                            android:textStyle="bold" />
                        <TextView
                            android:id="@+id/mt_w_artist"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="3dp"
                            android:ellipsize="end"
                            android:includeFontPadding="false"
                            android:maxLines="1"
                            android:text="M3 Expressive Card"
                            android:textColor="@android:color/system_neutral2_200"
                            android:textSize="12.5sp" />
                    </LinearLayout>
                    <ImageView
                        android:id="@+id/mt_w_heart"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                </LinearLayout>
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:gravity="center"
                    android:orientation="horizontal">
                    <ImageView
                        android:id="@+id/mt_w_prev"
                        android:layout_width="40dp"
                        android:layout_height="40dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                    <ImageView
                        android:id="@+id/mt_w_play"
                        android:layout_width="68dp"
                        android:layout_height="42dp"
                        android:layout_marginStart="14dp"
                        android:layout_marginEnd="14dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_play_bg" />
                    <ImageView
                        android:id="@+id/mt_w_next"
                        android:layout_width="40dp"
                        android:layout_height="40dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                </LinearLayout>
            </LinearLayout>
        </RelativeLayout>
        """,
    )

    writeResourceXml(
        "res/layout/mt_widget_card_large.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
            android:id="@+id/mt_w_root"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="4dp">
            <ImageView
                android:id="@+id/mt_w_bg"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:scaleType="fitXY"
                android:src="@drawable/mt_widget_preview_card_bg" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:gravity="center_horizontal"
                android:orientation="vertical"
                android:padding="16dp">
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="1"
                    android:gravity="center"
                    android:orientation="horizontal">
                    <ImageView
                        android:id="@+id/mt_w_cover"
                        android:layout_width="96dp"
                        android:layout_height="96dp"
                        android:scaleType="centerCrop"
                        android:src="@drawable/mt_widget_preview_cover_bg" />
                </LinearLayout>
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="10dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="8dp"
                        android:layout_weight="1"
                        android:orientation="vertical">
                        <TextView
                            android:id="@+id/mt_w_title"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:ellipsize="end"
                            android:fontFamily="sans-serif-medium"
                            android:includeFontPadding="false"
                            android:maxLines="1"
                            android:text="MaterialTidal"
                            android:textColor="@android:color/system_neutral1_50"
                            android:textSize="16sp"
                            android:textStyle="bold" />
                        <TextView
                            android:id="@+id/mt_w_artist"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="3dp"
                            android:ellipsize="end"
                            android:includeFontPadding="false"
                            android:maxLines="1"
                            android:text="M3 Expressive Showcase"
                            android:textColor="@android:color/system_neutral2_200"
                            android:textSize="13sp" />
                    </LinearLayout>
                    <ImageView
                        android:id="@+id/mt_w_heart"
                        android:layout_width="36dp"
                        android:layout_height="36dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                </LinearLayout>
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="12dp"
                    android:gravity="center"
                    android:orientation="horizontal">
                    <ImageView
                        android:id="@+id/mt_w_prev"
                        android:layout_width="42dp"
                        android:layout_height="42dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                    <ImageView
                        android:id="@+id/mt_w_play"
                        android:layout_width="76dp"
                        android:layout_height="44dp"
                        android:layout_marginStart="16dp"
                        android:layout_marginEnd="16dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_play_bg" />
                    <ImageView
                        android:id="@+id/mt_w_next"
                        android:layout_width="42dp"
                        android:layout_height="42dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                </LinearLayout>
            </LinearLayout>
        </RelativeLayout>
        """,
    )

    writeResourceXml(
        "res/layout/mt_widget_art_square.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
            android:id="@+id/mt_w_root"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="4dp">
            <ImageView
                android:id="@+id/mt_w_bg"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:scaleType="fitXY"
                android:src="@drawable/mt_widget_preview_art_bg" />
            <ImageView
                android:id="@+id/mt_w_heart"
                android:layout_width="30dp"
                android:layout_height="30dp"
                android:layout_alignParentTop="true"
                android:layout_alignParentEnd="true"
                android:layout_margin="12dp"
                android:scaleType="fitCenter"
                android:src="@drawable/mt_widget_preview_btn_bg" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_alignParentBottom="true"
                android:gravity="bottom"
                android:orientation="vertical"
                android:padding="12dp">
                <TextView
                    android:id="@+id/mt_w_title"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:fontFamily="sans-serif-medium"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:text="MaterialTidal"
                    android:textColor="@android:color/system_neutral1_50"
                    android:textSize="14sp"
                    android:textStyle="bold" />
                <TextView
                    android:id="@+id/mt_w_artist"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="2dp"
                    android:ellipsize="end"
                    android:includeFontPadding="false"
                    android:maxLines="1"
                    android:text="Cover Art"
                    android:textColor="@android:color/system_neutral2_200"
                    android:textSize="11.5sp" />
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:gravity="end|center_vertical"
                    android:orientation="horizontal">
                    <ImageView
                        android:id="@+id/mt_w_play"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_play_bg" />
                    <ImageView
                        android:id="@+id/mt_w_next"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:layout_marginStart="6dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                </LinearLayout>
            </LinearLayout>
        </RelativeLayout>
        """,
    )

    writeResourceXml(
        "res/layout/mt_widget_art_wide.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
            android:id="@+id/mt_w_root"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="4dp">
            <ImageView
                android:id="@+id/mt_w_bg"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:scaleType="fitXY"
                android:src="@drawable/mt_widget_preview_art_bg" />
            <ImageView
                android:id="@+id/mt_w_heart"
                android:layout_width="34dp"
                android:layout_height="34dp"
                android:layout_alignParentTop="true"
                android:layout_alignParentEnd="true"
                android:layout_margin="14dp"
                android:scaleType="fitCenter"
                android:src="@drawable/mt_widget_preview_btn_bg" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_alignParentBottom="true"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:padding="14dp">
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="10dp"
                    android:layout_weight="1"
                    android:orientation="vertical">
                    <TextView
                        android:id="@+id/mt_w_title"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:fontFamily="sans-serif-medium"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="MaterialTidal"
                        android:textColor="@android:color/system_neutral1_50"
                        android:textSize="16sp"
                        android:textStyle="bold" />
                    <TextView
                        android:id="@+id/mt_w_artist"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="M3 Cover Art"
                        android:textColor="@android:color/system_neutral2_200"
                        android:textSize="12.5sp" />
                </LinearLayout>
                <ImageView
                    android:id="@+id/mt_w_prev"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_marginEnd="6dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_btn_bg" />
                <ImageView
                    android:id="@+id/mt_w_play"
                    android:layout_width="48dp"
                    android:layout_height="44dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_play_bg" />
                <ImageView
                    android:id="@+id/mt_w_next"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_marginStart="6dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_btn_bg" />
            </LinearLayout>
        </RelativeLayout>
        """,
    )

    writeResourceXml(
        "res/layout/mt_widget_split_compact.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
            android:id="@+id/mt_w_root"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="4dp">
            <ImageView
                android:id="@+id/mt_w_bg"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:scaleType="fitXY"
                android:src="@drawable/mt_widget_preview_split_bg" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingStart="10dp"
                android:paddingEnd="10dp">
                <ImageView
                    android:id="@+id/mt_w_cover"
                    android:layout_width="46dp"
                    android:layout_height="46dp"
                    android:scaleType="centerCrop"
                    android:src="@drawable/mt_widget_preview_cover_bg" />
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="18dp"
                    android:layout_marginEnd="8dp"
                    android:layout_weight="1"
                    android:orientation="vertical">
                    <TextView
                        android:id="@+id/mt_w_title"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:ellipsize="end"
                        android:fontFamily="sans-serif-medium"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="MaterialTidal"
                        android:textColor="@android:color/system_neutral1_50"
                        android:textSize="14sp"
                        android:textStyle="bold" />
                    <TextView
                        android:id="@+id/mt_w_artist"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="2dp"
                        android:ellipsize="end"
                        android:includeFontPadding="false"
                        android:maxLines="1"
                        android:text="M3 Split Pill"
                        android:textColor="@android:color/system_neutral2_200"
                        android:textSize="12sp" />
                </LinearLayout>
                <ImageView
                    android:id="@+id/mt_w_play"
                    android:layout_width="42dp"
                    android:layout_height="38dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_play_bg" />
                <ImageView
                    android:id="@+id/mt_w_next"
                    android:layout_width="34dp"
                    android:layout_height="34dp"
                    android:layout_marginStart="6dp"
                    android:scaleType="fitCenter"
                    android:src="@drawable/mt_widget_preview_btn_bg" />
            </LinearLayout>
        </RelativeLayout>
        """,
    )

    writeResourceXml(
        "res/layout/mt_widget_split_card.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
            android:id="@+id/mt_w_root"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:padding="4dp">
            <ImageView
                android:id="@+id/mt_w_bg"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:scaleType="fitXY"
                android:src="@drawable/mt_widget_preview_split_bg" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:orientation="vertical"
                android:weightSum="100">
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="56"
                    android:gravity="center_vertical"
                    android:orientation="horizontal"
                    android:paddingStart="14dp"
                    android:paddingEnd="14dp">
                    <ImageView
                        android:id="@+id/mt_w_cover"
                        android:layout_width="52dp"
                        android:layout_height="52dp"
                        android:scaleType="centerCrop"
                        android:src="@drawable/mt_widget_preview_cover_bg" />
                    <LinearLayout
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="12dp"
                        android:layout_marginEnd="8dp"
                        android:layout_weight="1"
                        android:orientation="vertical">
                        <TextView
                            android:id="@+id/mt_w_title"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:ellipsize="end"
                            android:fontFamily="sans-serif-medium"
                            android:includeFontPadding="false"
                            android:maxLines="1"
                            android:text="MaterialTidal"
                            android:textColor="@android:color/system_neutral1_50"
                            android:textSize="15sp"
                            android:textStyle="bold" />
                        <TextView
                            android:id="@+id/mt_w_artist"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="2dp"
                            android:ellipsize="end"
                            android:includeFontPadding="false"
                            android:maxLines="1"
                            android:text="M3 Split Pill"
                            android:textColor="@android:color/system_neutral2_200"
                            android:textSize="12sp" />
                    </LinearLayout>
                    <ImageView
                        android:id="@+id/mt_w_heart"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                </LinearLayout>
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="44"
                    android:gravity="center"
                    android:orientation="horizontal"
                    android:paddingStart="16dp"
                    android:paddingEnd="16dp">
                    <ImageView
                        android:id="@+id/mt_w_prev"
                        android:layout_width="38dp"
                        android:layout_height="38dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                    <ImageView
                        android:id="@+id/mt_w_play"
                        android:layout_width="68dp"
                        android:layout_height="40dp"
                        android:layout_marginStart="16dp"
                        android:layout_marginEnd="16dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_play_bg" />
                    <ImageView
                        android:id="@+id/mt_w_next"
                        android:layout_width="38dp"
                        android:layout_height="38dp"
                        android:scaleType="fitCenter"
                        android:src="@drawable/mt_widget_preview_btn_bg" />
                </LinearLayout>
            </LinearLayout>
        </RelativeLayout>
        """,
    )

    // 3. Upgrade existing widget provider XMLs to full horizontal|vertical scalability + M3 previewLayout
    val androidNs = "http://schemas.android.com/apk/res/android"
    document("res/xml/widget_mini_player_provider.xml").use { doc ->
        val root = doc.documentElement
        root.setAttributeNS(androidNs, "android:minWidth", "180dp")
        root.setAttributeNS(androidNs, "android:minHeight", "56dp")
        root.setAttributeNS(androidNs, "android:minResizeWidth", "110dp")
        root.setAttributeNS(androidNs, "android:minResizeHeight", "56dp")
        root.setAttributeNS(androidNs, "android:targetCellWidth", "4")
        root.setAttributeNS(androidNs, "android:targetCellHeight", "1")
        root.setAttributeNS(androidNs, "android:resizeMode", "horizontal|vertical")
        root.setAttributeNS(androidNs, "android:initialLayout", "@layout/mt_widget_pill_medium")
        root.setAttributeNS(androidNs, "android:previewLayout", "@layout/mt_widget_pill_medium")
    }

    document("res/xml/widget_player_provider.xml").use { doc ->
        val root = doc.documentElement
        root.setAttributeNS(androidNs, "android:minWidth", "220dp")
        root.setAttributeNS(androidNs, "android:minHeight", "110dp")
        root.setAttributeNS(androidNs, "android:minResizeWidth", "110dp")
        root.setAttributeNS(androidNs, "android:minResizeHeight", "56dp")
        root.setAttributeNS(androidNs, "android:targetCellWidth", "4")
        root.setAttributeNS(androidNs, "android:targetCellHeight", "2")
        root.setAttributeNS(androidNs, "android:resizeMode", "horizontal|vertical")
        root.setAttributeNS(androidNs, "android:initialLayout", "@layout/mt_widget_card_medium")
        root.setAttributeNS(androidNs, "android:previewLayout", "@layout/mt_widget_card_medium")
    }

    // 4. Add two brand-new scalable AppWidgetProvider XML descriptors
    writeResourceXml(
        "res/xml/mt_widget_art_provider.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
            android:minWidth="110dp"
            android:minHeight="110dp"
            android:minResizeWidth="110dp"
            android:minResizeHeight="110dp"
            android:targetCellWidth="2"
            android:targetCellHeight="2"
            android:updatePeriodMillis="0"
            android:resizeMode="horizontal|vertical"
            android:widgetCategory="home_screen"
            android:initialLayout="@layout/mt_widget_art_square"
            android:previewLayout="@layout/mt_widget_art_square" />
        """,
    )

    writeResourceXml(
        "res/xml/mt_widget_split_provider.xml",
        """
        <?xml version="1.0" encoding="utf-8"?>
        <appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
            android:minWidth="180dp"
            android:minHeight="56dp"
            android:minResizeWidth="110dp"
            android:minResizeHeight="56dp"
            android:targetCellWidth="4"
            android:targetCellHeight="2"
            android:updatePeriodMillis="0"
            android:resizeMode="horizontal|vertical"
            android:widgetCategory="home_screen"
            android:initialLayout="@layout/mt_widget_split_card"
            android:previewLayout="@layout/mt_widget_split_card" />
        """,
    )

    // 5. Update AndroidManifest.xml labels for upgraded widgets & register the 2 new receivers
    document("AndroidManifest.xml").use { doc ->
        val appNode = doc.getElementsByTagName("application").item(0) as? Element
            ?: throw PatchException("Missing <application> in AndroidManifest.xml")

        val receivers = appNode.getElementsByTagName("receiver")
        for (i in 0 until receivers.length) {
            val r = receivers.item(i) as? Element ?: continue
            val name = r.getAttributeNS(androidNs, "name").ifEmpty { r.getAttribute("android:name") }
            when (name) {
                "com.aspiro.wamp.widget.MiniPlayerWidgetReceiver" -> {
                    r.setAttributeNS(androidNs, "android:label", "TIDAL · M3 Pill")
                }
                "com.aspiro.wamp.widget.PlayerWidgetReceiver" -> {
                    r.setAttributeNS(androidNs, "android:label", "TIDAL · M3 Expressive Card")
                }
            }
        }

        appendWidgetReceiverIfAbsent(
            doc = doc,
            appNode = appNode,
            androidNs = androidNs,
            className = "dev.materialtidal.extension.tidal.widget.ExpressiveArtWidgetReceiver",
            label = "TIDAL · M3 Cover Art",
            providerXml = "@xml/mt_widget_art_provider",
        )
        appendWidgetReceiverIfAbsent(
            doc = doc,
            appNode = appNode,
            androidNs = androidNs,
            className = "dev.materialtidal.extension.tidal.widget.ExpressiveSplitPillWidgetReceiver",
            label = "TIDAL · M3 Split Pill",
            providerXml = "@xml/mt_widget_split_provider",
        )
    }
}

private fun appendWidgetReceiverIfAbsent(
    doc: org.w3c.dom.Document,
    appNode: Element,
    androidNs: String,
    className: String,
    label: String,
    providerXml: String,
) {
    val existing = appNode.getElementsByTagName("receiver")
    for (i in 0 until existing.length) {
        val r = existing.item(i) as? Element ?: continue
        val name = r.getAttributeNS(androidNs, "name").ifEmpty { r.getAttribute("android:name") }
        if (name == className) {
            return
        }
    }

    val receiver = doc.createElement("receiver")
    receiver.setAttributeNS(androidNs, "android:name", className)
    receiver.setAttributeNS(androidNs, "android:label", label)
    receiver.setAttributeNS(androidNs, "android:exported", "false")

    val filter = doc.createElement("intent-filter")
    val actions = listOf(
        "android.appwidget.action.APPWIDGET_UPDATE",
        "com.aspiro.tidal.player.action.STATE_UPDATED",
        "com.aspiro.tidal.widget.action.FAVORITE_STATE_CHANGED",
        "com.aspiro.tidal.action.CLEAR",
        "dev.materialtidal.widget.action.TOGGLE_FAVORITE",
    )
    for (act in actions) {
        val actionEl = doc.createElement("action")
        actionEl.setAttributeNS(androidNs, "android:name", act)
        filter.appendChild(actionEl)
    }
    receiver.appendChild(filter)

    val meta = doc.createElement("meta-data")
    meta.setAttributeNS(androidNs, "android:name", "android.appwidget.provider")
    meta.setAttributeNS(androidNs, "android:resource", providerXml)
    receiver.appendChild(meta)

    appNode.appendChild(receiver)
}
