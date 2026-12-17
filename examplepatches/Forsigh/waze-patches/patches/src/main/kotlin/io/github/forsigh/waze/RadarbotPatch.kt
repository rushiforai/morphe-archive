package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE_529

/**
 * Radarbot's fixed speed cameras, drawn by the extension in `extensions/waze/audio-apps`.
 *
 * The runtime classes ship with the settings extension, so this row only has to start the feed and
 * hand the car session over. The switch itself is the panel's (`radars_on` in `forsigh_settings`),
 * which is why nothing here reads an option: a build that carries this row carries the feed, and the
 * panel decides whether it runs.
 */
private const val RADARS = "Lio/github/forsigh/waze/extension/audioapps/radars/Radars;"
private const val CAR_CARD = "Lio/github/forsigh/waze/extension/audioapps/radars/CarCard;"

@Suppress("unused")
val radarbotPatch = bytecodePatch(
    name = "Speed cameras",
    description = "Shows fixed speed cameras from Radarbot, on the phone and Android Auto.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE_529)
    category("Map & Alerts")

    // The extension dex, the panel and the switch all come from the settings patch.
    dependsOn(forsighSettingsPatch)

    execute {
        markPresent("radars")

        // Launch is the reliable start: the server config sync can be minutes late on a bad network.
        val main = mutableClassDefBy("Lcom/waze/MainActivity;")
        val onCreate = main.methods.singleOrNull { method ->
            method.name == "onCreate" &&
                method.parameterTypes.singleOrNull() == "Landroid/os/Bundle;" &&
                method.returnType == "V" &&
                method.implementation != null
        } ?: throw PatchException("radarbotPatch: MainActivity.onCreate not found")

        onCreate.addInstructions(0, "invoke-static {}, $RADARS->startNow()V")
        println("radarbotPatch: feed starts on MainActivity.onCreate")

        hookCar()
        hookMapIcons()
        hookRoute()
    }
}

private const val ROUTE_MANAGER = "Lcom/waze/navigate/ActiveNavigationRouteNativeManagerBase;"

/**
 * The route Waze guides along. Its native side pushes the polyline to Java through JNI callbacks;
 * JNI binds them by name, so these names (and the class holding them) survive every obfuscation pass.
 * With the route the radars know the driver's road exactly instead of guessing it from the heading.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.hookRoute() {
    val manager = mutableClassDefBy(ROUTE_MANAGER)
    val geometry = manager.methods.singleOrNull { m ->
        m.name == "onRouteGeometryUpdatedJNI" && m.parameterTypes.singleOrNull() == "[B" && m.implementation != null
    } ?: throw PatchException("radarbotPatch: no onRouteGeometryUpdatedJNI([B)")
    geometry.addInstructions(0, "invoke-static {p1}, $RADARS->onRouteGeometry([B)V")
    var cleared = 0
    for ((name, hook) in listOf("onRoutingDestinationClearJNI" to "onRouteCleared", "onRoutingIdClearedJNI" to "onRouteIdCleared")) {
        val method = manager.methods.singleOrNull { m ->
            m.name == name && m.parameterTypes.isEmpty() && m.implementation != null
        } ?: continue
        method.addInstructions(0, "invoke-static {}, $RADARS->$hook()V")
        cleared++
    }
    println("radarbotPatch: route geometry hooked, $cleared clear callback(s)")
}

/** Android Auto: Waze draws its own car map, so the card has to be one of its alerts. */
private fun app.morphe.patcher.patch.BytecodePatchContext.hookCar() {
    val service = mutableClassDefBy("Lcom/waze/car_lib/WazeCarAppService;")
    val sessions = service.methods.filter { it.name == "onCreateSession" && it.implementation != null }
    if (sessions.isEmpty()) {
        throw PatchException("radarbotPatch: WazeCarAppService.onCreateSession not found")
    }
    for (session in sessions) {
        val hasInfo = session.parameterTypes.singleOrNull() == "Landroidx/car/app/SessionInfo;"
        val instructions = session.implementation!!.instructions.toList()
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        for (index in returns.reversed()) {
            val register = (instructions[index] as OneRegisterInstruction).registerA
            session.addInstructions(index + 1, "return-object v$register")
            session.replaceInstruction(index, "invoke-static/range {v$register .. v$register}, $CAR_CARD->attach(Ljava/lang/Object;)V")
        }
        if (hasInfo) {
            session.addInstructions(0, "invoke-static/range {p1 .. p1}, $CAR_CARD->onSessionInfo(Ljava/lang/Object;)V")
        }
    }

    val appManager = mutableClassDefBy("Landroidx/car/app/AppManager;")
    val showAlert = appManager.methods.single { it.name == "showAlert" && it.parameterTypes.size == 1 }
    // "No duplicate car alerts" inserts its gate at index 0 and carries the radar wrap with it: a
    // second insertion at the same index would leave that block's label inside ours.
    val alreadyWrapped = showAlert.implementation?.instructions?.any { instruction ->
        (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
            ?.reference?.toString()?.contains("noCarAlertCardEnabled") == true
    } ?: false
    if (alreadyWrapped) {
        println("radarbotPatch: showAlert already wraps car alerts from the no-car-alert gate")
    } else {
        showAlert.addInstructions(
            0,
            """
                invoke-static {p1}, $CAR_CARD->alertShown(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, Landroidx/car/app/model/Alert;
            """.trimIndent(),
        )
    }
    appManager.methods.single { it.name == "dismissAlert" && it.parameterTypes.singleOrNull() == "I" }
        .addInstructions(0, "invoke-static {p1}, $CAR_CARD->alertDismissed(I)V")
    println("radarbotPatch: car card hooked on ${sessions.size} session entry point(s)")
}

private const val MAP_ICONS = "Lio/github/forsigh/waze/extension/audioapps/radars/MapIcons;"
private const val WAZE_CAMERAS = "Lio/github/forsigh/waze/extension/audioapps/radars/WazeCameras;"
private const val MAP_CONTROLLER = "Lcom/waze/map/b/eg;"
private const val MAP_CONTENT = "Lcom/waze/map/b/be;"

/**
 * Map icons. Waze 5.29 sends all the content of a map (one controller `eg` per map: phone, car,
 * search) through `eg.A(be)`; the extension returns a copy whose markers include the camera icons, so
 * Waze draws them itself on the phone and on Android Auto. The map factory `ec.a` reports each new
 * controller, the map engine reports each move and zoom, and the banner arbiter reports Waze's own
 * camera alerts, so the extension learns which cameras Waze already shows.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.hookMapIcons() {
    val funnel = mutableClassDefBy(MAP_CONTROLLER).methods.singleOrNull { m ->
        m.name == "A" && m.parameterTypes.singleOrNull() == MAP_CONTENT && m.implementation != null
    } ?: throw PatchException("radarbotPatch: no map content funnel eg.A(be)")
    // eg.A is a wide method (its parameters sit above v15): range call, then v0 (free at entry) for
    // the check-cast, which the verifier needs before the body calls be's methods on p1.
    funnel.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p1}, $MAP_ICONS->enhance(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $MAP_CONTENT
            move-object/from16 p1, v0
        """.trimIndent(),
    )

    val factory = mutableClassDefBy("Lcom/waze/map/b/ec;").methods.singleOrNull { m ->
        m.name == "a" && m.returnType == "Lcom/waze/map/b/dy;" && m.parameterTypes.size == 2 && m.implementation != null
    } ?: throw PatchException("radarbotPatch: no map factory ec.a")
    val instructions = factory.implementation!!.instructions.toList()
    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
    for (index in returns.reversed()) {
        val register = (instructions[index] as OneRegisterInstruction).registerA
        factory.addInstructions(index, "invoke-static {v$register}, $MAP_ICONS->onController(Ljava/lang/Object;)V")
    }

    // The map engine reports each move and zoom of a map: the icons follow the visible area.
    val visibleArea = mutableClassDefBy("Lcom/waze/map/WazeMapNativeManager;").methods.singleOrNull { m ->
        m.parameterTypes.singleOrNull() == "Lcom/waze/jni/protos/map/MapVisibleAreaChanged;" && m.implementation != null
    } ?: throw PatchException("radarbotPatch: no visible area callback")
    visibleArea.addInstructions(
        0,
        "invoke-static/range {p0 .. p1}, $MAP_ICONS->onVisibleArea(Ljava/lang/Object;Ljava/lang/Object;)V",
    )

    // The banner arbiter's pick (the method logging this string) gets every alert Waze weighs.
    val marker = "Highest alert priority: "
    val arbiter = mutableClassDefBy("Lcom/waze/ap/b/j;").methods.singleOrNull { m ->
        m.implementation?.instructions?.any {
            (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference?.toString() == marker
        } == true
    } ?: throw PatchException("radarbotPatch: no banner arbiter logging \"$marker\"")
    if (arbiter.parameterTypes.getOrNull(1) != "Ljava/util/List;") {
        throw PatchException("radarbotPatch: banner arbiter takes ${arbiter.parameterTypes}")
    }
    arbiter.addInstructions(0, "invoke-static {p1}, $WAZE_CAMERAS->seen(Ljava/util/List;)V")
    println("radarbotPatch: map icons hooked (${returns.size} factory returns)")
}
