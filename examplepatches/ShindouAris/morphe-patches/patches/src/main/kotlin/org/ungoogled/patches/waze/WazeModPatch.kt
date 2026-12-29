package org.ungoogled.patches.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_WAZE
import org.w3c.dom.Element

private const val PUBLIC = 0x1
private const val PRIVATE = 0x2
private const val PROTECTED = 0x4
private const val FINAL = 0x10

/** The Mod's activities and services, its extra permissions and the packages it queries (waze/manifest.xml). */
private val wazeManifestPatch = resourcePatch(
    description = "Declares the Waze Mod's components, permissions and package queries.",
) {
    execute {
        val additions = org.ungoogled.patches.waze.WazeManifestResource::class.java
            .getResourceAsStream("/waze/manifest.xml")
            ?: throw PatchException("waze/manifest.xml is missing from the patches file")
        val fragment = javax.xml.parsers.DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(additions).documentElement

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val queries = manifest.getElementsByTagName("queries").item(0) as Element
            val existing = { tag: String, name: String ->
                manifest.getElementsByTagName(tag).let { list ->
                    (0 until list.length).any { (list.item(it) as Element).getAttribute("android:name") == name }
                }
            }
            for (i in 0 until fragment.childNodes.length) {
                val child = fragment.childNodes.item(i) as? Element ?: continue
                when (child.tagName) {
                    "queries" -> for (j in 0 until child.childNodes.length) {
                        val q = child.childNodes.item(j) as? Element ?: continue
                        if (q.tagName == "package" && existing("package", q.getAttribute("android:name"))) continue
                        queries.appendChild(manifest.importNode(q, true))
                    }
                    "application" -> for (j in 0 until child.childNodes.length) {
                        val c = child.childNodes.item(j) as? Element ?: continue
                        application.appendChild(manifest.importNode(c, true))
                    }
                    else -> if (!existing(child.tagName, child.getAttribute("android:name"))) {
                        root.insertBefore(manifest.importNode(child, true), application)
                    }
                }
            }
            val activities = application.getElementsByTagName("activity")
            val map = (0 until activities.length).map { activities.item(it) as Element }
                .singleOrNull { it.getAttribute("android:name") == "com.waze.MainActivity" }
                ?: throw PatchException("Missing Waze MainActivity for picture-in-picture")
            map.setAttribute("android:supportsPictureInPicture", "true")
            val lifecycleProvider = "com.waze.gw.BackgroundLifecycleProvider"
            if (!existing("provider", lifecycleProvider)) {
                application.appendChild(manifest.createElement("provider").apply {
                    setAttribute("android:name", lifecycleProvider)
                    setAttribute("android:authorities", root.getAttribute("package") + ".wazemod.bg.lifecycle")
                    setAttribute("android:exported", "false")
                })
            }
        }
    }
}

private object WazeManifestResource

/** Waze Mod: merges the extension and puts the Mod's hooks into Waze. */
val wazeModPatch = bytecodePatch(
    name = "Waze Mod",
    description = "Adds the Waze Mod to Waze: its alert lists, speed signs, HUD link, settings and more.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    dependsOn(wazeManifestPatch, wazeAssetsPatch, wazeSkinPatch)

    extendWith("extensions/waze.mpe")
    extendWith("extensions/waze-smali.mpe")

    execute {
        applyWazeHooks(loadWazeHooks())
        addWazeField("com/waze/map/opengl/ac", PRIVATE, "gwAaOverlay", "Z")
        addWazeCallbacks()
        replaceWazeCalls()
        bindHeadlessAlertAudio()
    }
}

private const val BG_AUDIO_GATE = "Lcom/waze/gw/BackgroundAudioGate;"
private const val HEADLESS_ALERT_AUDIO = "Lcom/waze/gw/HeadlessAlertAudio;"
private const val STATIC = 0x8

// The native manager no longer exports stable names for the background services.
private fun BytecodePatchContext.addWazeCallbacks() {
    addWazeMethod(
        "com/waze/NativeManager", PUBLIC or STATIC, "getInstance", 1,
        """
            invoke-static {}, Lcom/waze/NativeManager;->e()Lcom/waze/NativeManager;
            move-result-object v0
            return-object v0
        """,
        result = "Lcom/waze/NativeManager;",
    )
    addWazeMethod(
        "com/waze/NativeManager", PUBLIC or FINAL, "getLocale", 2,
        """
            invoke-virtual {p0}, Lcom/waze/NativeManager;->m()Ljava/util/Locale;
            move-result-object v0
            return-object v0
        """,
        result = "Ljava/util/Locale;",
    )
    addWazeMethod(
        "com/waze/NativeManager", PUBLIC or STATIC, "isAppStarted", 1,
        """
            sget-boolean v0, Lcom/waze/NativeManager;->g:Z
            return v0
        """,
        result = "Z",
    )
    addWazeMethod(
        "com/waze/NativeManager", PUBLIC or FINAL, "getInitializedStatus", 2,
        """
            invoke-virtual {p0}, Lcom/waze/NativeManager;->aF()Z
            move-result v0
            return v0
        """,
        result = "Z",
    )
    addWazeMethod(
        "com/waze/NativeManager", PUBLIC or FINAL, "shutDown", 1,
        """
            invoke-virtual {p0}, Lcom/waze/NativeManager;->at()V
            return-void
        """,
    )
    addWazeMethod(
        "com/waze/NativeManager", PUBLIC or STATIC, "Post", 2,
        """
            sget-object v0, Lcom/waze/NativeManager;->j:Lcom/waze/NativeManager;
            if-eqz v0, :no_manager
            invoke-virtual {v0}, Lcom/waze/NativeManagerBase;->bf()Lcom/waze/native_managers/l;
            move-result-object v0
            invoke-virtual {v0, p0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
            move-result v0
            return v0
            :no_manager
            const/4 v0, 0x0
            return v0
        """,
        parameter = "Ljava/lang/Runnable;",
        result = "Z",
    )
    addWazeMethod(
        "com/waze/NativeManager", PUBLIC or STATIC, "runOnNativeManagerReady", 2,
        """
            invoke-static {p0}, Lcom/waze/NativeManager;->cs(Ljava/lang/Runnable;)V
            const/4 v0, 0x1
            return v0
        """,
        parameter = "Ljava/lang/Runnable;",
        result = "Z",
    )
    addWazeMethod(
        "com/waze/MainActivity", PROTECTED, "onUserLeaveHint", 1,
        """
            invoke-super {p0}, Lcom/waze/ej;->onUserLeaveHint()V
            invoke-static {p0}, Lcom/waze/gw/Gateway;->floatOnLeave(Landroid/app/Activity;)V
            return-void
        """,
    )
    addWazeMethod(
        "com/waze/MainActivity", PUBLIC, "onPictureInPictureModeChanged", 3,
        """
            invoke-super {p0, p1, p2}, Lcom/waze/ej;->onPictureInPictureModeChanged(ZLandroid/content/res/Configuration;)V
            invoke-static {p0, p1}, Lcom/waze/gw/Gateway;->floatModeChanged(Landroid/app/Activity;Z)V
            return-void
        """,
        parameter = "Z", secondParameter = "Landroid/content/res/Configuration;",
    )
    addWazeMethod(
        "com/waze/MainActivity", PROTECTED, "onStop", 1,
        """
            invoke-super {p0}, Lcom/waze/ej;->onStop()V
            invoke-static {p0}, Lcom/waze/gw/Gateway;->floatOnStop(Landroid/app/Activity;)V
            return-void
        """,
    )
    addWazeMethod(
        "com/waze/reports_v2/presentation/ca", PUBLIC, "onResume", 2,
        """
            invoke-super {p0}, Lcom/waze/app_nav/a/b;->onResume()V
            const/4 v0, 0x1
            invoke-static {v0}, Lcom/waze/gw/Gateway;->onNativeReportMenuVisibility(Z)V
            return-void
        """,
    )
    addWazeMethod(
        "com/waze/reports_v2/presentation/ca", PUBLIC, "onPause", 2,
        """
            invoke-super {p0}, Lcom/waze/app_nav/a/b;->onPause()V
            const/4 v0, 0x0
            invoke-static {v0}, Lcom/waze/gw/Gateway;->onNativeReportMenuVisibility(Z)V
            return-void
        """,
    )
    addWazeMethod(
        "com/waze/ui/n/ad", PRIVATE or STATIC, "gwModMenu", 28,
        """
            move-object/from16 v9, p0
            sget-object v14, Lcom/waze/design_components/b/e;->a:Lcom/waze/design_components/b/e;
            invoke-static {}, Lcom/waze/gw/Gateway;->modMenuTitle()Ljava/lang/String;
            move-result-object v15
            new-instance v1, Lcom/waze/ab/a/a/a;
            new-instance v5, Lcom/waze/ui/aa/b;
            sget-object v4, Lcom/waze/design_components/b/d;->k:Lcom/waze/design_components/b/d;
            invoke-virtual {v4, v14}, Lcom/waze/design_components/b/d;->c(Lcom/waze/design_components/b/e;)I
            move-result v4
            invoke-direct {v5, v4}, Lcom/waze/ui/aa/b;-><init>(I)V
            check-cast v5, Lcom/waze/ui/aa/i;
            const/4 v4, 0x0
            const/4 v6, 0x6
            invoke-direct {v1, v5, v4, v4, v6}, Lcom/waze/ab/a/a/a;-><init>(Lcom/waze/ui/aa/i;Lcom/waze/ab/a/t;Landroidx/compose/ui/unit/Dp;I)V
            sget-object v5, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier${'$'}Companion;
            check-cast v5, Landroidx/compose/ui/Modifier;
            move-object/from16 v16, v5
            new-instance v5, Lcom/waze/gw/ModSettingsMenuClick;
            invoke-direct {v5}, Lcom/waze/gw/ModSettingsMenuClick;-><init>()V
            move-object/from16 v23, v5
            const/16 v25, 0xdb0
            const/16 v26, 0x50
            const/16 v17, 0x0
            const/16 v18, 0x0
            const-wide/16 v19, 0x0
            const/16 v22, 0x0
            move-object/from16 v21, v1
            move-object/from16 v24, v9
            invoke-static/range {v15 .. v26}, Lcom/waze/ab/a/a/h;->b(Ljava/lang/String;Landroidx/compose/ui/Modifier;ZZJLcom/waze/ab/a/a/a;Lcom/waze/ab/a/a/k;Lg/h/a/a;Landroidx/compose/runtime/Composer;II)V
            return-void
        """,
        parameter = "Landroidx/compose/runtime/Composer;",
    )
    addWazeMethod(
        "com/waze/map/opengl/ac", PUBLIC or FINAL, "gwEnableAaOverlay", 2,
        """
            const/4 v0, 0x1
            iput-boolean v0, p0, Lcom/waze/map/opengl/ac;->gwAaOverlay:Z
            return-void
        """,
    )
}

// Route the stock map and audio calls through the extension, preserving argument registers.
private fun BytecodePatchContext.replaceWazeCalls() {
    fun replaceCalls(method: MutableMethod, oldRef: String, replacement: String, expected: Int) {
        val matches = method.instructions.withIndex().filter {
            (it.value as? ReferenceInstruction)?.reference.toString() == oldRef
        }
        if (matches.size != expected) {
            throw PatchException("Expected $expected calls to $oldRef in $method, found ${matches.size}")
        }
        for ((index, insn) in matches.reversed()) {
            val call = when (insn) {
                is RegisterRangeInstruction ->
                    "invoke-static/range {v${insn.startRegister} .. v${insn.startRegister + insn.registerCount - 1}}, $replacement"
                is FiveRegisterInstruction -> {
                    val args = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                        .take(insn.registerCount).joinToString(", ") { "v$it" }
                    "invoke-static {$args}, $replacement"
                }
                else -> throw PatchException("Unsupported call instruction $insn in $method")
            }
            method.replaceInstruction(index, call)
        }
    }

    val manager = "com/waze/map/WazeMapNativeManager"
    val traffic = "Lcom/waze/gw/AlternativeTraffic;"
    replaceCalls(
        findWazeMethod(manager, "a(L$manager;Lcom/waze/jni/protos/map/MapContent;Lg/d/e;)Ljava/lang/Object;"),
        "L$manager;->updateMapContentNTV(Ljava/lang/String;)V",
        "$traffic->commitNative(Ljava/lang/Object;Ljava/lang/String;)V",
        1,
    )
    replaceCalls(
        findWazeMethod("com/waze/map/fp", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"),
        "L$manager;->prepareMapContentNTV(Ljava/lang/String;[B)V",
        "$traffic->prepareNative(Ljava/lang/Object;Ljava/lang/String;[B)V",
        1,
    )
    replaceCalls(
        findWazeMethod("com/waze/sound/et", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"),
        "Landroidx/media3/exoplayer/ExoPlayer;->setVolume(F)V",
        "$BG_AUDIO_GATE->volume(Ljava/lang/Object;F)V",
        2,
    )
    replaceCalls(
        findWazeMethod("com/waze/sound/eb", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"),
        "Landroid/media/MediaPlayer;->start()V",
        "$BG_AUDIO_GATE->start(Landroid/media/MediaPlayer;)V",
        1,
    )
    val ttsSpeakMethod = findWazeMethod("com/waze/sound/m", "c(Ljava/lang/String;ZLg/d/e;)Ljava/lang/Object;")
    replaceCalls(
        ttsSpeakMethod,
        "Landroid/speech/tts/TextToSpeech;->speak(Ljava/lang/CharSequence;ILandroid/os/Bundle;Ljava/lang/String;)I",
        "$BG_AUDIO_GATE->speak(Landroid/speech/tts/TextToSpeech;Ljava/lang/CharSequence;ILandroid/os/Bundle;Ljava/lang/String;)I",
        1,
    )
    replaceCalls(
        ttsSpeakMethod,
        "Landroid/speech/tts/TextToSpeech;->synthesizeToFile(Ljava/lang/CharSequence;Landroid/os/Bundle;Ljava/io/File;Ljava/lang/String;)I",
        "$BG_AUDIO_GATE->synthesize(Landroid/speech/tts/TextToSpeech;Ljava/lang/CharSequence;Landroid/os/Bundle;Ljava/io/File;Ljava/lang/String;)I",
        1,
    )
    replaceCalls(
        findWazeMethod("com/waze/sound/m", "d(Lcom/waze/sound/m;Landroid/content/Context;Ljava/lang/String;Lg/d/e;)Ljava/lang/Object;"),
        "Landroid/speech/tts/TextToSpeech;->setOnUtteranceProgressListener(Landroid/speech/tts/UtteranceProgressListener;)I",
        "$BG_AUDIO_GATE->setListener(Landroid/speech/tts/TextToSpeech;Landroid/speech/tts/UtteranceProgressListener;)I",
        1,
    )
}

private fun BytecodePatchContext.bindHeadlessAlertAudio() {
    val manager = "com/waze/alerters/AlerterNativeManager"
    findWazeMethod(manager, "onAlertStartNTV([B)V")
    findWazeMethod(manager, "playSoundNTV([B)V")
    findWazeMethod(manager, "onAlertEndNTV([B)V")
    findWazeMethod(manager, "playZoneAlertExitSoundNTV()V")
    findWazeMethod(
        "com/waze/native_managers/WazeNativeLooperDispatcher",
        "e(Ljava/lang/Runnable;J)V",
    )

    val onAlertsRef = "Lcom/waze/gw/Gateway;->onAlerts(Ljava/lang/Object;)V"
    findWazeMethod(
        "com/waze/alerters/AlerterNativeManager",
        "b(Lcom/waze/jni/protos/alerters/NativeAlertRepositoryUpdate;)V",
    ).apply {
        val matches = instructions.withIndex().filter {
            (it.value as? ReferenceInstruction)?.reference.toString() == onAlertsRef
        }
        if (matches.size != 1) {
            throw PatchException("Expected 1 call to $onAlertsRef in $this, found ${matches.size}")
        }
        val (index, insn) = matches.single()
        val five = insn as? FiveRegisterInstruction
            ?: throw PatchException("Expected five-register invoke for $onAlertsRef in $this, got $insn")
        val thisReg = implementation!!.registerCount - 2
        val repoReg = five.registerC
        if (thisReg < 0 || thisReg == repoReg || thisReg >= 16 || repoReg >= 16) {
            throw PatchException("Unexpected registers (this=v$thisReg, repo=v$repoReg) in $this")
        }
        // Runs immediately after Gateway.onAlerts and before AlerterNativeManager.b clobbers p0 with field a.
        addInstruction(
            index + 1,
            "invoke-static {v$thisReg, v$repoReg}, $HEADLESS_ALERT_AUDIO->onRepositoryUpdate(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}
