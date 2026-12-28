package org.ungoogled.patches.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_WAZE
import org.w3c.dom.Element

private const val EXTENSION = "Lcom/waze/gw/MorpheCompat;"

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
        applyTrafficHooks()

        // Media3 assigns the prompt player's session asynchronously after the VoiceBoost.attach hook.
        findWazeMethod("androidx/media3/exoplayer/ExoPlayerImpl", "onAudioSessionIdChanged(II)V")
            .addInstructions(0, "invoke-static {p0, p2}, Lcom/waze/gw/VoiceBoost;->onAudioSessionChanged(Ljava/lang/Object;I)V")

        // MainActivity has no onStop of its own: a new one reports to the floating map.
        addWazeMethod(
            "com/waze/MainActivity", PROTECTED, "onStop", 1,
            """
                invoke-super {p0}, Lcom/waze/ec;->onStop()V
                invoke-static {p0}, Lcom/waze/gw/Gateway;->floatOnStop(Landroid/app/Activity;)V
                return-void
            """,
        )

        // Waze's report menu fragment: tells the floating speedometer to keep off the menu while it is shown.
        addWazeMethod(
            "com/waze/reports_v2/presentation/cc", PUBLIC, "onResume", 2,
            """
                invoke-super {p0}, Lcom/waze/app_nav/a/b;->onResume()V
                const/4 v0, 0x1
                invoke-static {v0}, Lcom/waze/gw/Gateway;->onNativeReportMenuVisibility(Z)V
                return-void
            """,
        )
        addWazeMethod(
            "com/waze/reports_v2/presentation/cc", PUBLIC, "onPause", 2,
            """
                const/4 v0, 0x0
                invoke-static {v0}, Lcom/waze/gw/Gateway;->onNativeReportMenuVisibility(Z)V
                invoke-super {p0}, Lcom/waze/app_nav/a/b;->onPause()V
                return-void
            """,
        )

        // The Android Auto map renderer: a switch the Android Auto surface turns on so that only its surfaces get the
        // speedometer overlay (hooks in com/waze/car_lib/j/a/x and in the renderer's surface method).
        addWazeField("com/waze/map/opengl/ab", PRIVATE, "gwAaOverlay", "Z")
        addWazeMethod(
            "com/waze/map/opengl/ab", PUBLIC or FINAL, "gwEnableAaOverlay", 3,
            """
                const/4 v0, 0x1
                iput-boolean v0, p0, Lcom/waze/map/opengl/ab;->gwAaOverlay:Z
                const-string v0, "WazeGW"
                const-string v1, "AA overlay enabled on the Android Auto map renderer"
                invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
                return-void
            """,
        )

        // AverageSpeedCameraNativeManager.c(update): the Mod needs three numbers of the update, which takes a register
        // the method does not have, so the extension reads them.
        findWazeMethod("com/waze/navigate/AverageSpeedCameraNativeManager",
            "c(Lcom/waze/jni/protos/navigate/AverageSpeedCameraZoneUpdate;)V")
            .addInstructions(0, "invoke-static {p1}, $EXTENSION->onAvgSpeedZoneUpdate(Ljava/lang/Object;)V")

        // Waze's settings page builder: remember the page early, add the Mod's button at the end.
        findWazeMethod("com/waze/settings/cv", "x()V").apply {
            addInstructions(
                131, "invoke-static {}, $EXTENSION->attachRememberedSettingsButton()V",
            )
            addInstructions(2, "invoke-static {v0}, $EXTENSION->rememberSettingsRoot(Ljava/lang/Object;)V")
        }

        // NativeManagerBase.onAppBackground lambda: skip the native "app in background" call while the Mod keeps Waze
        // in the foreground.
        findWazeMethod("com/waze/NativeManagerBase", "onAppBackground\$lambda\$0(Lcom/waze/NativeManagerBase;)Lg/ab;")
            .addInstructionsWithLabels(
                3,
                """
                    invoke-static {}, Lcom/waze/gw/Gateway;->shouldPreventShutdown()Z
                    move-result v0
                    if-nez v0, :gw_keep_native_foreground
                """,
                ExternalLabel("gw_keep_native_foreground", 4),
            )

        bindBackgroundStartup()
        bindBackgroundAudioGate()
        bindFamiliarHazardAudio()
        bindHeadlessAlertAudio()
    }
}

private const val BG_AUDIO_GATE = "Lcom/waze/gw/BackgroundAudioGate;"
private const val FAMILIAR_HAZARD_AUDIO = "Lcom/waze/gw/FamiliarHazardAudio;"
private const val HEADLESS_ALERT_AUDIO = "Lcom/waze/gw/HeadlessAlertAudio;"

private fun BytecodePatchContext.bindBackgroundStartup() {
    // Fail fast if Waze's headless startup / shutdown ABI drifted from 5.27.90.900.
    findWazeMethod("com/waze/ls", "d(Lg/d/e;)Ljava/lang/Object;")
    findWazeMethod("com/waze/NativeManager", "isAppStarted()Z")
    findWazeMethod("com/waze/NativeManager", "getInitializedStatus()Z")
    findWazeMethod("com/waze/NativeManager", "shutDown()V")
    findWazeMethod("com/waze/NativeManager", "runOnNativeManagerReady(Ljava/lang/Runnable;)Z")
    if (mutableClassDefBy("Lg/d/k;").fields.none { it.name == "a" && it.type == "Lg/d/k;" }) {
        throw PatchException("g/d/k.a EmptyCoroutineContext was not found")
    }

    // Observe Android Auto car sessions so an active car session takes ownership over background shutdown/mute.
    val createSession = findWazeMethod(
        "com/waze/car_lib/WazeCarAppService",
        "onCreateSession(Landroidx/car/app/SessionInfo;)Landroidx/car/app/Session;",
    )
    val returns = createSession.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
    if (returns.isEmpty()) throw PatchException("WazeCarAppService.onCreateSession has no return-object")
    for ((index, insn) in returns.reversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        createSession.addInstruction(
            index,
            "invoke-static/range {v$reg .. v$reg}, Lcom/waze/gw/BackgroundSession;->observeCarSession(Ljava/lang/Object;)V",
        )
    }
}

private fun BytecodePatchContext.bindBackgroundAudioGate() {
    fun gateAudio(method: MutableMethod, callbackParam: Int, returnsBoolean: Boolean) {
        val words = method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
            if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
        if (method.implementation!!.registerCount <= words) {
            throw PatchException("No scratch register for background audio gate in $method")
        }
        val call = if (callbackParam < 0) "invoke-static {}, $BG_AUDIO_GATE->isMuted()Z"
        else "invoke-static/range {p$callbackParam .. p$callbackParam}, $BG_AUDIO_GATE->skip(Ljava/lang/Object;)Z"
        val finish = if (returnsBoolean) "const/4 v0, 0x1\nreturn v0" else "return-void"
        method.addInstructionsWithLabels(
            0,
            """
                $call
                move-result v0
                if-eqz v0, :gw_native_audio
                $finish
            """,
            ExternalLabel("gw_native_audio", 0),
        )
    }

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

    gateAudio(findWazeMethod("com/waze/sound/ed", "g(Ljava/lang/String;Ljava/lang/String;ZZLg/h/a/a;)V"), 5, false)
    gateAudio(findWazeMethod("com/waze/sound/ed", "l(Ljava/lang/String;Ljava/lang/String;Lg/h/a/a;)V"), 3, false)
    gateAudio(findWazeMethod("com/waze/sound/ed", "h(Ljava/lang/String;)V"), -1, false)
    gateAudio(findWazeMethod("com/waze/sound/fa", "A(Lcom/waze/sound/fj;)Z"), -1, true)

    val soundInit = findWazeMethod(
        "com/waze/sound/fa",
        "<init>(Lcom/waze/sound/ca;Lcom/waze/sound/p;Lcom/waze/sound/e/a;Landroid/media/AudioManager;Lcom/waze/sound/ay;Lcom/waze/sound/gw;Lcom/waze/sound/fe;Lcom/waze/shared_infra/i/f;Lcom/waze/shared_infra/i/c;Lkotlinx/coroutines/ab;Lkotlinx/coroutines/ab;)V",
    )
    val superInit = soundInit.instructions.withIndex().singleOrNull {
        (it.value as? ReferenceInstruction)?.reference.toString() == "Ljava/lang/Object;-><init>()V"
    } ?: throw PatchException("Object.<init>() not found in com/waze/sound/fa.<init>")
    soundInit.addInstruction(
        superInit.index + 1,
        "invoke-static/range {p2 .. p2}, $BG_AUDIO_GATE->trackWazeFocus(Ljava/lang/Object;)V",
    )

    replaceCalls(
        findWazeMethod("com/waze/sound/eu", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"),
        "Landroidx/media3/exoplayer/ExoPlayer;->setVolume(F)V",
        "$BG_AUDIO_GATE->volume(Ljava/lang/Object;F)V",
        2,
    )
    replaceCalls(
        findWazeMethod("com/waze/sound/ec", "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"),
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

private fun BytecodePatchContext.bindFamiliarHazardAudio() {
    val managerBase = "Lcom/waze/alerters/AlerterNativeManagerBase;"
    val playSoundRef = "$managerBase->h(Lcom/waze/jni/protos/alerters/AlerterId;)V"
    // Fail fast if Waze's alerter native bridge signature drifted.
    findWazeMethod("com/waze/alerters/AlerterNativeManagerBase", "h(Lcom/waze/jni/protos/alerters/AlerterId;)V")

    fun findSingleCall(method: MutableMethod, ref: String): Pair<Int, FiveRegisterInstruction> {
        val matches = method.instructions.withIndex().filter {
            (it.value as? ReferenceInstruction)?.reference.toString() == ref
        }
        if (matches.size != 1) {
            throw PatchException("Expected 1 call to $ref in $method, found ${matches.size}")
        }
        val (index, insn) = matches.single()
        val five = insn as? FiveRegisterInstruction
            ?: throw PatchException("Expected five-register invoke for $ref in $method, got $insn")
        return index to five
    }

    // 1. Trigger Waze's native playSoundNTV right after onAlertStartNTV for unsilenced familiar hazards.
    findWazeMethod("com/waze/alerters/a/k", "d(Lcom/waze/j;)V").apply {
        val (idx, call) = findSingleCall(this, "$managerBase->f(Lcom/waze/jni/protos/alerters/AlerterId;)V")
        val mgrReg = call.registerC
        val idReg = call.registerD
        if (mgrReg == 0 || idReg == 0 || mgrReg >= 16 || idReg >= 16) {
            throw PatchException("Invalid call registers (mgr=v$mgrReg, id=v$idReg) for scratch v0 in $this")
        }
        if (instructions[idx + 1].opcode != Opcode.RETURN_VOID) {
            throw PatchException("Expected return-void after onAlertStartNTV dispatch in $this")
        }
        addInstructionsWithLabels(
            idx + 1,
            """
                invoke-static {v$idReg}, $FAMILIAR_HAZARD_AUDIO->shouldPlayOnStart(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :gw_skip_familiar_sound
                invoke-virtual {v$mgrReg, v$idReg}, $playSoundRef
            """,
            ExternalLabel("gw_skip_familiar_sound", idx + 1),
        )
    }

    // 2. Suppress duplicate playSoundNTV calls (e.g. zone alerts calling d() and f() back-to-back).
    findWazeMethod("com/waze/alerters/a/k", "f(Lcom/waze/j;)V").apply {
        val (idx, call) = findSingleCall(this, playSoundRef)
        val mgrReg = call.registerC
        val idReg = call.registerD
        if (mgrReg == 0 || idReg == 0 || mgrReg >= 16 || idReg >= 16) {
            throw PatchException("Invalid call registers (mgr=v$mgrReg, id=v$idReg) for scratch v0 in $this")
        }
        addInstructionsWithLabels(
            idx,
            """
                invoke-static {v$idReg}, $FAMILIAR_HAZARD_AUDIO->shouldSuppressDuplicatePlaySound(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :gw_allow_play_sound
                return-void
            """,
            ExternalLabel("gw_allow_play_sound", idx),
        )
    }

    // 3. Clear played state when an alert ends or is rejected so a later encounter plays again.
    findWazeMethod("com/waze/alerters/a/k", "b(Lcom/waze/j;)V").apply {
        val (idx, call) = findSingleCall(this, "$managerBase->d(Lcom/waze/jni/protos/alerters/AlerterId;)V")
        val idReg = call.registerD
        if (idReg >= 16) {
            throw PatchException("Register v$idReg exceeds 4-bit invoke-static limit in $this")
        }
        addInstruction(idx + 1, "invoke-static {v$idReg}, $FAMILIAR_HAZARD_AUDIO->onAlertEnded(Ljava/lang/Object;)V")
    }
    findWazeMethod("com/waze/alerters/a/k", "c(Lcom/waze/j;Lcom/waze/d;)V").apply {
        val (idx, call) = findSingleCall(this, "$managerBase->e(Lcom/waze/jni/protos/alerters/RejectedAlert;)V")
        val rejectedReg = call.registerD
        if (rejectedReg >= 16) {
            throw PatchException("Register v$rejectedReg exceeds 4-bit invoke-static limit in $this")
        }
        addInstruction(idx + 1, "invoke-static {v$rejectedReg}, $FAMILIAR_HAZARD_AUDIO->onAlertRejected(Ljava/lang/Object;)V")
    }
}

private fun BytecodePatchContext.bindHeadlessAlertAudio() {
    val manager = "com/waze/alerters/AlerterNativeManager"
    findWazeMethod(manager, "onAlertStartNTV([B)V")
    findWazeMethod(manager, "playSoundNTV([B)V")
    findWazeMethod(manager, "onAlertEndNTV([B)V")
    findWazeMethod(manager, "playZoneAlertExitSoundNTV()V")
    findWazeMethod(
        "com/waze/native_managers/WazeNativeLooperDispatcher",
        "e(Ljava/lang/Runnable;Ljava/lang/Runnable;J)Z",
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
