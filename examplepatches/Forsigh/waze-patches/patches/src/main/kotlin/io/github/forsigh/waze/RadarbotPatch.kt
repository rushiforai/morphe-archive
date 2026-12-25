package io.github.forsigh.waze

import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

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
private const val NAV_WATCH = "Lio/github/forsigh/waze/extension/audioapps/radars/NavWatch;"

@Suppress("unused")
val radarbotPatch = bytecodePatch(
    name = "Speed cameras",
    description = "Shows fixed speed cameras from Radarbot, on the phone and Android Auto.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Map & Alerts")

    // The extension dex, the panel and the switch all come from the settings patch.
    dependsOn(forsighSettingsPatch, mapOverlayPatch)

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
        patchLog("radarbotPatch: feed starts on MainActivity.onCreate")

        hookCar()
        hookBannerArbiter()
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
    patchLog("radarbotPatch: route geometry hooked, $cleared clear callback(s)")

    // Waze's own word on a navigation in progress (a route alone may be a preview): alerts and the
    // driving assistant, which depends on this row, go on in the background only then.
    val state = mutableClassDefBy("Lcom/waze/navigate/NavigationSessionEtaNativeManagerBase;").methods.singleOrNull { m ->
        m.name == "onNavigationStateChangedJNI" && m.parameterTypes.joinToString("") == "ZI" && m.implementation != null
    } ?: throw PatchException("radarbotPatch: no onNavigationStateChangedJNI(ZI)")
    state.addInstructions(0, "invoke-static {p1, p2}, $NAV_WATCH->onNavigationState(ZI)V")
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
        patchLog("radarbotPatch: showAlert already wraps car alerts from the no-car-alert gate")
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
    patchLog("radarbotPatch: car card hooked on ${sessions.size} session entry point(s)")
}

private const val WAZE_CAMERAS = "Lio/github/forsigh/waze/extension/audioapps/radars/WazeCameras;"

/**
 * The banner arbiter reports Waze's own camera alerts, so the extension learns which cameras Waze
 * already shows itself. The shared map marker hooks live in MapOverlayPatch.
 */
private fun app.morphe.patcher.patch.BytecodePatchContext.hookBannerArbiter() {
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
    patchLog("radarbotPatch: banner arbiter hooked")
}
