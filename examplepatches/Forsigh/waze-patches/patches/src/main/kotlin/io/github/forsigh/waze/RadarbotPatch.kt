package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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
    description = "Radarbot's fixed cameras, about a kilometre ahead, as a card on the phone and as an " +
        "Android Auto alert: type, your speed against the limit, position precision and distance. " +
        "Country databases are fetched at runtime and refreshed weekly; the switch and the units live " +
        "in Forsigh Patches.",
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
    }
}

/** Android Auto: Waze draws its own car map, so the card has to be one of its alerts. */
private fun app.morphe.patcher.patch.BytecodePatchContext.hookCar() {
    val service = mutableClassDefBy("Lcom/waze/car_lib/WazeCarAppService;")
    val sessions = service.methods.filter { it.name == "onCreateSession" && it.implementation != null }
    if (sessions.isEmpty()) {
        throw PatchException("radarbotPatch: WazeCarAppService.onCreateSession not found")
    }
    for (session in sessions) {
        val instructions = session.implementation!!.instructions.toList()
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        for (index in returns.reversed()) {
            val register = (instructions[index] as OneRegisterInstruction).registerA
            session.addInstructions(index, "invoke-static {v$register}, $CAR_CARD->attach(Ljava/lang/Object;)V")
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
