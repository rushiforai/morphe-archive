package io.github.forsigh.waze

import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val DRIVE = "Lio/github/forsigh/waze/extension/audioapps/drive/Drive;"
private const val SPEEDO = "Lio/github/forsigh/waze/extension/audioapps/drive/Speedo;"
private const val SOUND = "Lio/github/forsigh/waze/extension/audioapps/drive/Sound;"
private const val ROUTES = "Lio/github/forsigh/waze/extension/audioapps/drive/Routes;"
private const val DRIVE_NAV = "Lio/github/forsigh/waze/extension/audioapps/drive/DriveNav;"
private const val STOPS = "Lio/github/forsigh/waze/extension/audioapps/drive/Stops;"
private const val STOPS_UI = "Lio/github/forsigh/waze/extension/audioapps/drive/StopsEtaUi;"
private const val FUEL_SEARCH = "Lio/github/forsigh/waze/extension/audioapps/drive/FuelSearch;"
private const val DRIVE_CONFIG = "Lio/github/forsigh/waze/extension/audioapps/drive/DriveConfig;"
private val SCREENS = listOf(
    "io.github.forsigh.waze.extension.audioapps.drive.DriveSettingsActivity",
    "io.github.forsigh.waze.extension.audioapps.drive.StopsActivity",
)

/** Declares the assistant's two screens, and the maps apps the walking hand-off may open. */
private val drivingAssistantManifestPatch = resourcePatch(
    name = null,
    description = "Declares the driving assistant's screens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)

    execute {
        val theme = screenTheme() // translucent: Waze stays in the foreground under our pages
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            for (screen in SCREENS) {
                application.appendChild(document.createElement("activity").apply {
                    setAttribute("android:name", screen)
                    setAttribute("android:exported", "false")
                    setAttribute("android:label", "Driving assistant")
                    setAttribute("android:theme", theme)
                })
            }
            // Android 11+ hides other apps unless declared: the walking route goes to a maps app.
            val manifest = document.documentElement
            val queries = (document.getElementsByTagName("queries").item(0) as? Element)
                ?: document.createElement("queries").also { manifest.appendChild(it) }
            queries.appendChild(document.createElement("package").apply {
                setAttribute("android:name", "com.google.android.apps.maps")
            })
            queries.appendChild(document.createElement("intent").apply {
                appendChild(document.createElement("action").apply {
                    setAttribute("android:name", "android.intent.action.VIEW")
                })
                appendChild(document.createElement("data").apply {
                    setAttribute("android:scheme", "geo")
                })
            })
            patchLog("drivingAssistantPatch: screens and maps queries declared")
        }
    }
}

/**
 * The driving assistant: speed-based camera distance and a compact camera card that leaves Waze's
 * banner (exits, lanes) visible, live section control, speedometer calibration, limit profiles,
 * overspeed levels with their own sounds, sharp bends, weather on the route, police report age and
 * confirmations, traffic speed in figures, route comparison with costs, cheapest fuel, long-trip
 * planning, several stops, tunnel continuity, walking end of trip, music lowering per alert type,
 * statistics, convoy, ghost mode, typing while driving and full car lists.
 *
 * Every feature is off until the driver turns it on in the assistant's screen (Forsigh Patches >
 * Driving assistant); nothing needs an account or a key. The code is in the settings extension.
 */
@Suppress("unused")
val drivingAssistantPatch = bytecodePatch(
    name = "Driving assistant",
    description = "Extra driving info in one place: cameras, speed limits, weather, police and stops.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Driving & Voice")

    dependsOn(forsighSettingsPatch, radarbotPatch, configOverridesPatch, drivingAssistantManifestPatch)

    execute {
        markPresent("driving-assistant")

        // Waze's own settings follow the assistant's switches (DriveConfig.gate answers for them).
        recordBoolean("driving-assistant", true, "CONFIG_VALUE_REALTIME_INVISIBLE_MODE")
        recordBoolean("driving-assistant", false, "CONFIG_VALUE_PRIVACY_USE_LOCATION_IN_BG")
        recordLong(
            "driving-assistant",
            "CONFIG_VALUE_KEYBOARD_TYPE_WHILE_DRIVING_WARNING_THRESHOLD" to 999L,
            "CONFIG_VALUE_SEARCH_DONT_TYPE_WHILE_DRIVING_WARNING_THRESHOLD_SPEED_KPH" to 999L,
        )

        val main = mutableClassDefBy("Lcom/waze/MainActivity;")
        val onCreate = main.methods.singleOrNull { m ->
            m.name == "onCreate" && m.parameterTypes.singleOrNull() == "Landroid/os/Bundle;" &&
                m.returnType == "V" && m.implementation != null
        } ?: throw PatchException("drivingAssistantPatch: MainActivity.onCreate not found")
        onCreate.addInstructions(0, "invoke-static {}, $DRIVE->startNow()V")

        hookSpeedometer()
        hookSounds()
        hookRouting()
        hookNativeUi()
        hookCarLists()
        patchLog("drivingAssistantPatch: hooks in place")
    }
}

/**
 * `updateSpeedometerJNI(speed, units, isMetric, maxSpeedRoad, normalizedSpeedKph, hasAvgZone,
 * avgZone, avgZoneOver)`: JNI binds it by name. The assistant sees the values first, then the speed
 * shown gets the calibration and the limit shown the profile's cap.
 */
private fun BytecodePatchContext.hookSpeedometer() {
    val method = mutableClassDefBy("Lcom/waze/location/LocationSensorNativeManagerBase;").methods.singleOrNull { m ->
        m.name == "updateSpeedometerJNI" && m.implementation != null &&
            m.parameterTypes.joinToString("") == "ILjava/lang/String;ZIDZIZ"
    } ?: throw PatchException("drivingAssistantPatch: no updateSpeedometerJNI(ILjava/lang/String;ZIDZIZ)")
    method.addInstructions(
        0,
        """
            invoke-static/range {p1 .. p9}, $SPEEDO->observe(ILjava/lang/String;ZIDZIZ)V
            invoke-static/range {p1 .. p1}, $SPEEDO->speed(I)I
            move-result p1
            invoke-static/range {p4 .. p4}, $SPEEDO->limit(I)I
            move-result p4
        """.trimIndent(),
    )
}

/**
 * Music lowering per alert type. Waze plays every sound from one queue; the audio-focus request that
 * lowers the music is the method logging "Audio focus is granted". For a type the driver switched off,
 * the request is skipped and reported granted, so the sound plays over the music. A sound's type comes
 * from the alert or road segment presented before its voice was asked for, else from its queue item.
 */
private fun BytecodePatchContext.hookSounds() {
    // Issue #69: Waze's voice files carry no type. It presents an alert or road segment first and asks
    // for the voice right after, so the presentation tells what the next phrase is about.
    fun only(cls: String, what: String, match: (Method) -> Boolean) =
        mutableClassDefBy(cls).methods.singleOrNull { it.implementation != null && match(it) }
            ?: throw PatchException("drivingAssistantPatch: no $what in $cls")

    fun Method.has(reference: String) = implementation!!.instructions.any {
        (it as? ReferenceInstruction)?.reference?.toString() == reference
    }

    only("Lcom/waze/alerters/AlerterNativeManagerBase;", "alert repository update") {
        it.name == "updateAlertersRepositoryJNI"
    }.addInstructions(0, "invoke-static/range {p1 .. p1}, $SOUND->onAlerts([B)V")

    val alertStart = "Lcom/waze/alerters/AlerterNativeManager;->onAlertStartNTV([B)V"
    val starter = mutableClassDefByOrNull { def ->
        def.methods.any { it.implementation != null && it.has(alertStart) }
    }?.methods?.single { it.implementation != null && it.has(alertStart) }
        ?: throw PatchException("drivingAssistantPatch: no caller of onAlertStartNTV")
    val startAt = starter.implementation!!.instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference?.toString() == alertStart
    }
    val id = (starter.implementation!!.instructions.elementAt(startAt) as FiveRegisterInstruction).registerD
    starter.addInstructions(startAt, "invoke-static/range {v$id .. v$id}, $SOUND->onAlertStart([B)V")

    only("Lcom/waze/insights_infra/InsightsInfraNativeManager;", "segment presentation") {
        it.parameterTypes.joinToString("") == "Lcom/waze/jni/protos/insights_infra/SegmentInsightInfo\$Id;ZZ"
    }.addInstructions(0, "invoke-static/range {p1 .. p1}, $SOUND->onSegment(Ljava/lang/Object;)V")

    val zoneManager = "Lcom/waze/navigate/AverageSpeedCameraNativeManager;"
    only(zoneManager, "average speed zone update") {
        it.parameterTypes.joinToString("") == "Lcom/waze/jni/protos/navigate/AverageSpeedCameraZoneUpdate;"
    }.addInstructions(0, "invoke-static {}, $SOUND->onZone()V")
    only(zoneManager, "average speed zone end") {
        it.name != "<init>" && it.parameterTypes.isEmpty() && it.returnType == "V" &&
            !AccessFlags.NATIVE.isSet(it.accessFlags)
    }.addInstructions(0, "invoke-static {}, $SOUND->onZoneEnd()V")

    // The request for a phrase, then the coroutine that queues its files.
    val voice = only("Lcom/waze/sound/tts/TtsNativeManager;", "voice request") { it.has("Playing TTS for cache key `") }
    val coroutine = voice.implementation!!.instructions.firstNotNullOfOrNull {
        if (it.opcode == Opcode.NEW_INSTANCE) ((it as ReferenceInstruction).reference as TypeReference).type
            .takeIf { type -> type.startsWith("Lcom/waze/sound/tts/") } else null
    } ?: throw PatchException("drivingAssistantPatch: the voice request starts no coroutine")
    voice.addInstructions(0, "invoke-static/range {p1 .. p1}, $SOUND->onVoiceRequest(Ljava/lang/String;)V")
    val queueFiles = only(coroutine, "voice coroutine") { it.name == "invokeSuspend" }
    val filesAt = queueFiles.implementation!!.instructions.indexOfFirst {
        it.opcode == Opcode.CHECK_CAST &&
            ((it as ReferenceInstruction).reference as TypeReference).type == "Ljava/lang/Iterable;"
    }
    if (filesAt < 0) throw PatchException("drivingAssistantPatch: no voice files in $coroutine")
    queueFiles.addInstructions(filesAt, "invoke-static {p0, p1}, $SOUND->onVoiceFiles(Ljava/lang/Object;Ljava/lang/Object;)V")

    // The player, for each queued sound. It requests the focus once for a run of sounds and keeps it,
    // so every sound it plays gets the request again (nothing happens when the focus is already so).
    val muted = "Sound properties is muted, audio focus is not requested."
    val player = only("Lcom/waze/sound/ez;", "sound queue player") { it.has(muted) }
    val code = player.implementation!!.instructions.toList()
    val checks = code.indices.filter {
        code[it].opcode == Opcode.INVOKE_DIRECT &&
            (code[it] as ReferenceInstruction).reference.toString().endsWith("(Lcom/waze/sound/fh;)Z")
    }
    val request = code.indexOfFirst {
        (it as? ReferenceInstruction)?.reference?.toString() == "Lcom/waze/sound/p;->c()Z"
    }
    if (checks.size != 2 || request < 1 || player.implementation!!.registerCount > 16) {
        throw PatchException("drivingAssistantPatch: unexpected sound queue player")
    }
    val focusHolder = (code[request - 1] as ReferenceInstruction).reference
    val focusRequest = (code[request] as ReferenceInstruction).reference
    fun item(at: Int) = (code[at] as FiveRegisterInstruction).registerD
    val muteCheck = (code[checks[1]] as ReferenceInstruction).reference

    // Before a sound is played, chained or not: right after the loop's null check, where p1 is free.
    // A muted sound gets no request: nothing would be heard over the lowered music.
    val playAt = (checks[1] downTo 0).first { code[it].opcode == Opcode.IF_EQZ } + 1
    player.addInstructions(
        playAt,
        """
            invoke-direct {p0, v${item(checks[1])}}, $muteCheck
            move-result p1
            if-nez p1, :forsigh_play
            invoke-static/range {v${item(checks[1])} .. v${item(checks[1])}}, $SOUND->onPlay(Ljava/lang/Object;)Z
            move-result p1
            if-eqz p1, :forsigh_play
            iget-object p1, p0, $focusHolder
            invoke-interface {p1}, $focusRequest
            :forsigh_play
        """.trimIndent(),
    )
    // Before the request for the first sound of a run.
    player.addInstructions(checks[0], "invoke-static/range {v${item(checks[0])} .. v${item(checks[0])}}, $SOUND->onSound(Ljava/lang/Object;)V")

    val marker = "Audio focus is granted"
    val focus = mutableClassDefBy("Lcom/waze/sound/t;").methods.singleOrNull { m ->
        m.returnType == "Z" && m.parameterTypes.isEmpty() && m.implementation?.instructions?.any {
            (it as? ReferenceInstruction)?.reference?.toString() == marker
        } == true
    } ?: throw PatchException("drivingAssistantPatch: no audio-focus request logging \"$marker\"")
    if (focus.implementation!!.registerCount !in 2..16) throw PatchException("drivingAssistantPatch: focus request has no free register")
    val release = only("Lcom/waze/sound/t;", "audio-focus release") {
        it.parameterTypes.isEmpty() && it.returnType == "V" && it.has("Audio focus is abandoned with state: ")
    }
    focus.addInstructions(
        0,
        """
            invoke-static {}, $SOUND->skipFocus()Z
            move-result v0
            if-eqz v0, :forsigh_focus
            invoke-virtual {p0}, Lcom/waze/sound/t;->${release.name}()V
            const/4 v0, 0x1
            return v0
            :forsigh_focus
        """.trimIndent(),
    )
}

/**
 * Routing answers: `RoutingResponse(proto, routes, ...)` (the class whose toString starts with
 * "RoutingResponse(proto="). Its proto holds every alternative with time, length, toll and the events.
 */
private fun BytecodePatchContext.hookRouting() {
    val marker = "RoutingResponse(proto="
    val response = mutableClassDefBy("Lcom/waze/modules/routing/ef;")
    val named = response.methods.any { m ->
        m.implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference?.toString() == marker } == true
    }
    if (!named) throw PatchException("drivingAssistantPatch: com.waze.modules.routing.ef is not the RoutingResponse")
    val constructors = response.methods.filter { m ->
        m.name == "<init>" && m.implementation != null && m.parameterTypes.size >= 2 &&
            m.parameterTypes[1] == "Ljava/util/List;"
    }
    if (constructors.size != 1) throw PatchException("drivingAssistantPatch: ${constructors.size} RoutingResponse constructors")
    constructors.single().addInstructions(
        0,
        """
            invoke-static/range {p1 .. p2}, $ROUTES->onResponseAndOrder(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object p2
        """.trimIndent(),
    )
}

/**
 * Native Waze UI & navigation hooks:
 * 1. DriveToNativeManager.<init>: captures Waze's native navigation manager so fuel & extra stops
 *    are added as real Waze waypoints (keeping the final destination).
 * 2. TripOverview route card (k.i): injects badges and costs directly into each of Waze's 3 route cards.
 * 3. Waypoint helper (y.a) + AlreadyHasWaypoint popup (w.a) + DriveToNativeManagerBase.p: Waze keeps
 *    one stop; a second one is queued instead of replacing it, and onWaypointPositionChangedJNI /
 *    onNavigationStateChangedJNI hand the next queued stop to Waze when its stop is done.
 * 4. AddAStopWidget.j: shows the queued stops inside Waze's bottom ETA drawer.
 * 5. Category search query (ba.c.d): Waze's gas station search during a drive offers the best station
 *    within the driver's range.
 */
private fun BytecodePatchContext.hookNativeUi() {
    // 1. Capture DriveToNativeManager instance
    val driveTo = mutableClassDefBy("Lcom/waze/navigate/DriveToNativeManager;")
    val driveToInit = driveTo.methods.singleOrNull { m ->
        m.name == "<init>" && m.implementation != null
    } ?: throw PatchException("drivingAssistantPatch: DriveToNativeManager.<init> not found")
    val initInsns = driveToInit.implementation!!.instructions.toList()
    val initReturns = initInsns.indices.filter { initInsns[it].opcode == Opcode.RETURN_VOID }
    for (idx in initReturns.reversed()) {
        driveToInit.addInstructions(
            idx,
            "invoke-static/range {p0 .. p0}, $DRIVE_NAV->registerManager(Ljava/lang/Object;)V",
        )
    }

    // 2a. Enrich route description (ax.p) & AltRoutesV2 RouteCardState.viaName (ui.a.bc.j)
    val routeModel = mutableClassDefBy("Lcom/waze/modules/routing/ax;")
    val getDesc = routeModel.methods.singleOrNull { m ->
        m.name == "p" && m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;" && m.implementation != null
    } ?: throw PatchException("drivingAssistantPatch: routing.ax.p() not found")
    val descInsns = getDesc.implementation!!.instructions.toList()
    val descReturns = descInsns.indices.filter { descInsns[it].opcode == Opcode.RETURN_OBJECT }
    for (idx in descReturns.reversed()) {
        val reg = (descInsns[idx] as OneRegisterInstruction).registerA
        getDesc.addInstructions(
            idx + 1,
            """
                move-result-object v$reg
                return-object v$reg
            """.trimIndent(),
        )
        getDesc.replaceInstruction(
            idx,
            "invoke-static/range {v$reg .. v$reg}, $ROUTES->finishDescription(Ljava/lang/String;)Ljava/lang/String;",
        )
    }
    // Capture `this` (ax) at entry before `iget-object v0, v0, ax.j` overwrites the lone parameter register.
    getDesc.addInstructions(0, "invoke-static/range {p0 .. p0}, $ROUTES->beginDescription(Ljava/lang/Object;)V")

    val routeCardState = mutableClassDefBy("Lcom/waze/ui/a/bc;")
    val bcInit = routeCardState.methods.singleOrNull { m ->
        m.name == "<init>" && m.parameterTypes.size == 11 &&
            m.parameterTypes[0] == "Ljava/lang/String;" &&
            m.parameterTypes[6] == "Ljava/lang/String;" &&
            m.parameterTypes[7] == "Ljava/util/List;" &&
            m.implementation != null
    } ?: throw PatchException("drivingAssistantPatch: RouteCardState ui.a.bc.<init>(11 params) not found")
    bcInit.addInstructions(
        0,
        """
            invoke-static {p1, p7, p8}, $ROUTES->decorateRouteCardBadgesInit(Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)Ljava/util/List;
            move-result-object p8
        """.trimIndent(),
    )

    // 2b. Decorate each route card in Waze's native TripOverview screen (XML view)
    val routeCard = mutableClassDefBy("Lcom/waze/tripoverview/mobile/ui/views/k;")
    val bindCard = routeCard.methods.singleOrNull { m ->
        m.name == "i" && m.returnType == "V" && m.implementation != null &&
            m.parameterTypes.joinToString("") == "ZLcom/waze/tripoverview/mobile/a/d/h;J"
    } ?: throw PatchException("drivingAssistantPatch: TripOverview route card k.i(Z, RoutePresent, J) not found")
    if (bindCard.implementation!!.registerCount < 2) {
        throw PatchException("drivingAssistantPatch: k.i has no free registers")
    }
    val cardInsns = bindCard.implementation!!.instructions.toList()
    val cardReturns = cardInsns.indices.filter { cardInsns[it].opcode == Opcode.RETURN_VOID }
    for (idx in cardReturns.reversed()) {
        bindCard.addInstructions(
            idx,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p2
                invoke-static {v0, v1}, $ROUTES->decorateCard(Landroid/view/View;Ljava/lang/Object;)V
            """.trimIndent(),
        )
    }

    // 3a. Capture candidate stop in NavigationWaypointHelper.a(GenericPlace), and on Android Auto
    //     let "Add a stop" stay available even when Waze already has a stop (queued by onNativeNavigate).
    val wpHelper = mutableClassDefBy("Lcom/waze/modules/navigation/y;")
    val checkWp = wpHelper.methods.singleOrNull { m ->
        m.name == "a" && m.implementation != null &&
            m.parameterTypes.singleOrNull() == "Lcom/waze/place/data/q;"
    } ?: throw PatchException("drivingAssistantPatch: waypoint helper y.a(q) not found")
    val wpInsns = checkWp.implementation!!.instructions.toList()
    val wpReturns = wpInsns.indices.filter { wpInsns[it].opcode == Opcode.RETURN_OBJECT }
    for (idx in wpReturns.reversed()) {
        val reg = (wpInsns[idx] as OneRegisterInstruction).registerA
        checkWp.addInstructions(
            idx + 1,
            """
                move-result-object v$reg
                check-cast v$reg, Lcom/waze/modules/navigation/a/e;
                return-object v$reg
            """.trimIndent(),
        )
        checkWp.replaceInstruction(
            idx,
            "invoke-static/range {v$reg .. v$reg}, $STOPS->onWaypointCheckResult(Ljava/lang/Object;)Ljava/lang/Object;",
        )
    }
    checkWp.addInstructions(
        0,
        "invoke-static/range {p1 .. p1}, $STOPS->onWaypointCheck(Ljava/lang/Object;)V",
    )

    // 3b. Intercept "Already has waypoint" popup in NavigationServicePopupLauncherImpl.a(Continuation)
    val popupLauncher = mutableClassDefBy("Lcom/waze/modules/navigation/w;")
    val alreadyHasWp = popupLauncher.methods.singleOrNull { m ->
        m.name == "a" && m.returnType == "Ljava/lang/Object;" && m.parameterTypes.size == 1 &&
            m.implementation?.instructions?.any {
                (it as? ReferenceInstruction)?.reference?.toString() == "AlreadyHasWaypoint"
            } == true
    } ?: throw PatchException("drivingAssistantPatch: showAlreadyHasWaypointPopup w.a not found")
    val cancelEnum = mutableClassDefBy("Lcom/waze/modules/navigation/o;")
    val hasCancelField = cancelEnum.staticFields.any { f -> f.name == "a" && f.type == "Lcom/waze/modules/navigation/o;" }
    if (!hasCancelField) throw PatchException("drivingAssistantPatch: navigation.o.a (CANCEL) not found")
    if (alreadyHasWp.implementation!!.registerCount < 2) {
        throw PatchException("drivingAssistantPatch: w.a has no free register")
    }
    alreadyHasWp.addInstructions(
        0,
        """
            invoke-static {}, $STOPS->interceptExtraStop()Z
            move-result v0
            if-eqz v0, :forsigh_wp_orig
            sget-object v0, Lcom/waze/modules/navigation/o;->a:Lcom/waze/modules/navigation/o;
            return-object v0
            :forsigh_wp_orig
        """.trimIndent(),
    )

    // 3c. Every Waze drive and stop goes through DriveToNativeManagerBase.p(lon, lat, title, 9 strings,
    //     decided, waypoint, recents): a second stop while Waze has one is queued instead of replacing it.
    val navArgs = "II" + "Ljava/lang/String;".repeat(10) + "ZZZ"
    val navigate = mutableClassDefBy("Lcom/waze/navigate/DriveToNativeManagerBase;").methods.singleOrNull { m ->
        m.name == "p" && m.returnType == "V" && m.implementation != null &&
            m.parameterTypes.joinToString("") == navArgs
    } ?: throw PatchException("drivingAssistantPatch: DriveToNativeManagerBase.p($navArgs) not found")
    if (navigate.implementation!!.registerCount <= 16) {
        throw PatchException("drivingAssistantPatch: DriveToNativeManagerBase.p has no free register")
    }
    navigate.addInstructions(
        0,
        """
            invoke-static/range {p1 .. p15}, $STOPS->onNativeNavigate($navArgs)Z
            move-result v0
            if-eqz v0, :forsigh_nav
            return-void
            :forsigh_nav
        """.trimIndent(),
    )

    // 3d. Waze's stop reached/removed and drive start/end: JNI callbacks, bound by name.
    val eta = mutableClassDefBy("Lcom/waze/navigate/NavigationSessionEtaNativeManagerBase;")
    val waypointCb = eta.methods.singleOrNull { m ->
        m.name == "onWaypointPositionChangedJNI" && m.parameterTypes.singleOrNull() == "[B" && m.implementation != null
    } ?: throw PatchException("drivingAssistantPatch: no onWaypointPositionChangedJNI([B)")
    waypointCb.addInstructions(0, "invoke-static {p1}, $STOPS->onWaypointPosition([B)V")
    val stateCb = eta.methods.singleOrNull { m ->
        m.name == "onNavigationStateChangedJNI" && m.parameterTypes.joinToString("") == "ZI" && m.implementation != null
    } ?: throw PatchException("drivingAssistantPatch: no onNavigationStateChangedJNI(ZI)")
    stateCb.addInstructions(0, "invoke-static {p1, p2}, $STOPS->onNavigationState(ZI)V")

    // 4. Native-feel multi-stop & fuel banner integration inside Waze's bottom ETA drawer.
    //    All hooks are inserted at index 0 BEFORE Waze methods overwrite p0.
    val addStopWidget = mutableClassDefBy("Lcom/waze/main_screen/bottom_bars/scrollable_eta/scrollable_widgets/AddAStopWidget;")
    val refreshWidget = addStopWidget.methods.singleOrNull { m ->
        m.name == "j" && m.parameterTypes.isEmpty() && m.returnType == "V" && m.implementation != null
    } ?: throw PatchException("drivingAssistantPatch: AddAStopWidget.j() not found")
    refreshWidget.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $STOPS_UI->onAddStopWidgetRefreshed(Landroid/widget/LinearLayout;)V",
    )

    // 4b. Hook scrollable_widgets/o (ETA route details widget) to render stop cards, remove button,
    //     fuel suggestion banner and native quick-action footer directly inside Waze's ETA drawer.
    val routeDetails = mutableClassDefBy("Lcom/waze/main_screen/bottom_bars/scrollable_eta/scrollable_widgets/o;")
    val hasAddStopField = routeDetails.instanceFields.any { f ->
        f.name == "s" && f.type == "Lcom/waze/main_screen/bottom_bars/scrollable_eta/scrollable_widgets/AddAStopWidget;"
    }
    val hasAndThenField = routeDetails.instanceFields.any { f ->
        f.name == "t" && f.type == "Landroidx/cardview/widget/CardView;"
    }
    if (!hasAddStopField || !hasAndThenField) {
        throw PatchException("drivingAssistantPatch: scrollable_widgets/o fields s/t do not match expected layout")
    }
    // The route-details payload is com.waze.navigate.cj on 5.30 and ck on 5.29; anchor its methods by shape.
    val routeDetailsClass = "Lcom/waze/main_screen/bottom_bars/scrollable_eta/scrollable_widgets/o;"
    val bindDetails = routeDetails.methods.singleOrNull { m ->
        m.name == "f" && m.returnType == "V" && m.implementation != null &&
            m.parameterTypes.size == 1 && m.parameterTypes.first().startsWith("Lcom/waze/navigate/")
    } ?: throw PatchException("drivingAssistantPatch: scrollable_widgets/o.f(navResult) not found")
    val navResultType = bindDetails.parameterTypes.first().toString()
    val navFields = mutableClassDefBy(navResultType).instanceFields.map { it.name to it.type }.toSet()
    val expectedNavFields = setOf(
        "a" to "I", "b" to "I", "f" to "Z",
        "g" to "Ljava/lang/String;", "h" to "Ljava/lang/String;",
    )
    if (!navFields.containsAll(expectedNavFields)) {
        throw PatchException("drivingAssistantPatch: nav result fields moved on $navResultType")
    }
    bindDetails.addInstructions(
        0,
        "invoke-static/range {p0 .. p1}, $STOPS_UI->onRouteDetailsBound(Landroid/view/ViewGroup;Ljava/lang/Object;)V",
    )
    val secondStopArgs = listOf(routeDetailsClass, navResultType, "Ljava/lang/String;").joinToString("")
    val bindSecondStop = routeDetails.methods.singleOrNull { m ->
        m.name == "k" && m.returnType == "Lg/ab;" && m.implementation != null &&
            m.parameterTypes.joinToString("") == secondStopArgs
    } ?: throw PatchException("drivingAssistantPatch: scrollable_widgets/o.k(o, navResult, String) not found")
    bindSecondStop.addInstructions(
        0,
        "invoke-static {p0, p2}, $STOPS_UI->onSecondStopBound(Landroid/view/ViewGroup;Ljava/lang/String;)V",
    )
    val resetDetails = routeDetails.methods.singleOrNull { m ->
        m.name == "g" && m.parameterTypes.isEmpty() && m.returnType == "V" && m.implementation != null
    } ?: throw PatchException("drivingAssistantPatch: scrollable_widgets/o.g() not found")
    resetDetails.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $STOPS_UI->onRouteDetailsReset(Landroid/view/ViewGroup;)V",
    )

    // 5. Every category search (search screen chip, ETA drawer, side menu, car) builds a
    //    category query: 5.30 uses com.waze.bb.c.d, older builds com.waze.ba.c.d. Both take the
    //    category group id as their String constructor; the gas station one opens the
    //    fuel-within-reach dialog.
    val categoryQuery = runCatching {
        mutableClassDefBy("Lcom/waze/bb/c/d;").methods.singleOrNull { m ->
            m.name == "<init>" && m.parameterTypes.singleOrNull() == "Ljava/lang/String;" && m.implementation != null
        }
    }.getOrNull() ?: runCatching {
        mutableClassDefBy("Lcom/waze/ba/c/d;").methods.singleOrNull { m ->
            m.name == "<init>" && m.parameterTypes.singleOrNull() == "Ljava/lang/String;" && m.implementation != null
        }
    }.getOrNull()
    if (categoryQuery != null) {
        categoryQuery.addInstructions(0, "invoke-static {p1}, $FUEL_SEARCH->onCategory(Ljava/lang/String;)V")
    } else {
        patchLog("drivingAssistantPatch: category search class moved on this build; fuel search hook skipped")
    }
    patchLog("drivingAssistantPatch: native UI hooks in place (DriveNav, RouteCard, MultiStop, AddAStopWidget, FuelSearch)")
}

/** Android Auto list sizes: every value `ConstraintManager.getContentLimit` returns passes the assistant. */
private fun BytecodePatchContext.hookCarLists() {
    val method = mutableClassDefBy("Landroidx/car/app/constraints/ConstraintManager;").methods.singleOrNull { m ->
        m.name == "getContentLimit" && m.parameterTypes.singleOrNull() == "I" && m.returnType == "I" &&
            m.implementation != null
    } ?: throw PatchException("drivingAssistantPatch: no ConstraintManager.getContentLimit(I)")
    val instructions = method.implementation!!.instructions.toList()
    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN }
    for (index in returns.reversed()) {
        val register = (instructions[index] as OneRegisterInstruction).registerA
        method.addInstructions(
            index + 1,
            """
                move-result v$register
                return v$register
            """.trimIndent(),
        )
        method.replaceInstruction(
            index,
            "invoke-static/range {v$register .. v$register}, $DRIVE_CONFIG->carListLimit(I)I",
        )
    }
    patchLog("drivingAssistantPatch: car list limit on ${returns.size} return(s)")
}
