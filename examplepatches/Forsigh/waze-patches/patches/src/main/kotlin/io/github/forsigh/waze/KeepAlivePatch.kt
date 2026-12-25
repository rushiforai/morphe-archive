package io.github.forsigh.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

private const val AUTO_MAX_MINUTES = 10
private const val PHONE_TIMEOUT = "CONFIG_VALUE_POWER_BACKGROUND_TIMEOUT_MS"

/**
 * What `power.cc` closes Waze after instead of [PHONE_TIMEOUT]: within 500 m of the destination, and
 * when Waze was opened less than 5 minutes ago. Both follow the row's time.
 */
private val OTHER_PHONE_TIMEOUTS = listOf(
    "CONFIG_VALUE_POWER_BACKGROUND_TIMEOUT_NEAR_DESTINATION_MS",
    "CONFIG_VALUE_POWER_BACKGROUND_TIMEOUT_MINIMUM_SESSION_TIME_MS",
)
private const val CONFIG_MANAGER = "Lcom/waze/ConfigManager;"
private const val START_HELPER = "uaKeepAliveAtStart"
private const val CONFIG_GATE = "Lio/github/forsigh/waze/extension/audioapps/settings/ConfigGate;"

/** The class that asks for Waze's plain "running" notification (`com.waze.au.c.q` on 5.30). */
private object RunningNotificationFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Ljava/lang/String;",
    filters = listOf(string("companion:")),
)

/**
 * Writes the phone timeouts just before Waze's native start reads them. The sync comes after that
 * read, and the usual setter posts its write to the native thread, after it too: this block runs on
 * that thread and writes at once, as the posted task does.
 */
private fun BytecodePatchContext.writeTimeoutBeforeNativeStart() {
    val declared = classDefByOrNull("Lcom/waze/config/ConfigValues;")?.fields?.map { it.name }.orEmpty()
    if (PHONE_TIMEOUT !in declared) return // configOverridesPatch reports the missing key
    fun call(it: Any?) = (it as? ReferenceInstruction)?.reference as? MethodReference

    val manager = mutableClassDefBy(CONFIG_MANAGER)
    // The key's number is asked for just before Waze's own call; the method's name changes with the build.
    val number = manager.methods.firstNotNullOfOrNull { method ->
        val code = method.implementation?.instructions?.toList().orEmpty()
        val write = code.indexOfFirst { call(it)?.name == "setConfigValueLongNTV" }
        if (write < 0) null else code.take(write).mapNotNull { call(it) }.lastOrNull {
            it.returnType == "I" && it.parameterTypes.isEmpty() && it.definingClass.startsWith("Lcom/waze/config/")
        }
    } ?: throw PatchException("keepAlivePatch: Waze's native write of a long config value not found")

    val writes = (listOf(PHONE_TIMEOUT) + OTHER_PHONE_TIMEOUTS.filter { it in declared }).joinToString("\n") {
        """
            sget-object v1, Lcom/waze/config/ConfigValues;->$it:Lcom/waze/config/c;
            invoke-virtual {v1}, $number
            move-result v1
            invoke-virtual {v0, v1, v2, v3}, $CONFIG_MANAGER->setConfigValueLongNTV(IJ)V
        """
    }

    val helper = MutableMethod(
        ImmutableMethod(
            CONFIG_MANAGER, START_HELPER, emptyList(), "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(), emptySet(),
            ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList()),
        ),
    )
    helper.addInstructions(
        0,
        """
            const-string v4, "$PHONE_TIMEOUT"
            invoke-static {v4}, $CONFIG_GATE->nativeLong(Ljava/lang/String;)Ljava/lang/Long;
            move-result-object v4
            if-eqz v4, :done
            ${configSymbols().loadInstance("v0")}
            if-eqz v0, :done
            invoke-virtual {v4}, Ljava/lang/Long;->longValue()J
            move-result-wide v2
            $writes
            :done
            return-void
        """,
    )
    manager.methods.add(helper)

    var sites = 0
    mutableClassDefBy("Lcom/waze/NativeManager;").methods.forEach { method ->
        val at = method.implementation?.instructions?.indexOfFirst {
            call(it)?.name.equals("appStartNTV", ignoreCase = true) // AppStartNTV on 5.29
        } ?: -1
        if (at < 0) return@forEach
        method.addInstructions(at, "invoke-static {}, $CONFIG_MANAGER->$START_HELPER()V")
        sites++
    }
    if (sites != 1) throw PatchException("keepAlivePatch: $sites calls of Waze's native start, expected 1")
}

/**
 * Waze's service enters the foreground when navigating, in the car, or half a second after leaving
 * the screen. With the location allowed "while using the app" only, Android refuses that last case
 * (a location service cannot start from the background) and stops Waze a minute later, whatever the
 * timeout. With the row on, the service enters the foreground while Waze is still on screen.
 */
private fun BytecodePatchContext.enterForegroundOnScreen() {
    val owner = RunningNotificationFingerprint.classDef
    val condition = owner.methods.filter { it.name == "<init>" }
        .flatMap { it.implementation?.instructions?.toList().orEmpty() }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
        .distinct()
        .mapNotNull { classDefByOrNull(it) }
        .singleOrNull { type -> type.instanceFields.count { it.type == "Z" } == 3 }
        ?: throw PatchException("keepAlivePatch: the condition of Waze's running notification not found")

    // navigating || in the background || in the car, boxed just before it is returned.
    val method = mutableClassDefBy(condition.type).methods.single { it.name == "invokeSuspend" }
    val box = method.implementation!!.instructions.indexOfLast {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { call ->
            call.definingClass == "Ljava/lang/Boolean;" && call.name == "valueOf"
        } == true
    }
    if (box < 0) throw PatchException("keepAlivePatch: the result of the running notification's condition not found")
    val result = (method.implementation!!.instructions.elementAt(box) as FiveRegisterInstruction).registerC
    method.addInstructions(
        box,
        """
            invoke-static {v$result}, $CONFIG_GATE->foreground(Z)Z
            move-result v$result
        """,
    )
}

/**
 * Keep Waze alive (opt-in, default off).
 *
 * One row for the three places Waze closes itself, because from the outside it is one wish:
 *
 *  - phone: `CONFIG_VALUE_POWER_BACKGROUND_TIMEOUT_MS` is Waze's own background timeout when no
 *    route is running, 10 minutes in stock Waze; it still closes when you close it. Only the native
 *    layer reads it (`power.cc`), once at start and without any cap, before the config sync: see
 *    [writeTimeoutBeforeNativeStart]. It only plays if Android has not stopped Waze before: see
 *    [enterForegroundOnScreen].
 *  - Android Auto projection: `CONFIG_VALUE_AAP_SHUTDOWN_DEFERRING_ENABLED` (the `deferShutdown`
 *    gate in `com.waze.car_lib.bo`) plus `CONFIG_VALUE_AAP_SHUTDOWN_DELAY_ON_MAIN_SERVICE_DESTROY_MS`,
 *    the window `com.waze.car_lib.bh.f()` waits before shutting the service down. A reconnect
 *    inside the window cancels the shutdown, so re-entering the car resumes instead of cold-starting.
 *    Opening Waze on the phone does not cancel it: Waze closes at the end of the window even in use,
 *    so the window is kept to [AUTO_MAX_MINUTES] unless the driver picks a longer one in the panel.
 *  - Android Automotive: `CONFIG_VALUE_AAOS_KEEP_APP_ALIVE_ON_MAIN_SERVICE_DESTROY` (read in
 *    `com.waze.car_lib.bo` and `com.waze.bw.a.a.b`) survives the car unit restarting Waze's main
 *    service. Harmless on a projection-only setup.
 *
 * The `where` option picks the surface; `minutes` drives both time-based gates.
 *
 * PROVENANCE: the phone timeout is ported from bearinmindcat/morphe-patches (GPLv3, v2.5.5) -
 * see `CREDITS.md`.
 */
@Suppress("unused")
val keepAlivePatch = bytecodePatch(
    name = "Keep Waze alive",
    description = "Adds a switch to keep Waze running in the background.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Experimental")

    dependsOn(configOverridesPatch)

    val where by stringOption(
        "where", "everywhere",
        mapOf(
            "Everywhere" to "everywhere",
            "Phone only" to "phone",
            "Android Auto only" to "auto",
            "Car unit only" to "car",
        ),
        title = "Where",
        description = "Which surface stays alive.",
    )

    val minutes by intOption(
        key = "minutes", default = 30,
        title = "Minutes alive",
        description = "How long Waze stays open in the background on the phone with no route running " +
            "(10 in stock Waze). Android Auto waits as long for a reconnect, 10 at most.",
    )

    execute {
    markPresent("keep-waze-alive")
        val w = where ?: "everywhere"
        val m = minutes ?: 30
        requireChoice("keepAlivePatch", "where", w, setOf("everywhere", "phone", "auto", "car"))

        if (w == "everywhere" || w == "phone") {
            recordLong("ka", PHONE_TIMEOUT to m * 60_000L)
            writeTimeoutBeforeNativeStart()
            enterForegroundOnScreen()
        }
        if (w == "everywhere" || w == "auto") {
            recordBoolean("ka", true, "CONFIG_VALUE_AAP_SHUTDOWN_DEFERRING_ENABLED")
            recordLong("ka", "CONFIG_VALUE_AAP_SHUTDOWN_DELAY_ON_MAIN_SERVICE_DESTROY_MS" to minOf(m, AUTO_MAX_MINUTES) * 60_000L)
        }
        if (w == "everywhere" || w == "car") {
            recordBoolean("ka", true, "CONFIG_VALUE_AAOS_KEEP_APP_ALIVE_ON_MAIN_SERVICE_DESTROY")
        }

        patchLog("keepAlivePatch: $w, $m minute(s)")
    }
}
