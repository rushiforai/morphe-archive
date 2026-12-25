package io.github.forsigh.waze

import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/*
 * Google Maps traffic overlay for Waze 5.30.0.0 (experimental).
 *
 * Ported from ShindouAris/morphe-patches, dev v1.18.0-dev.4 (4f2513c), GPLv3. The traffic Java
 * classes live in this bundle's extension under io.github.forsigh.waze.extension.googletraffic.
 * This patch only wires the 5.30 map hooks to that extension; the original native delta has no
 * source and is not included, so NativeTraffic.AVAILABLE is false and the pure-Java map-content
 * overlay is the only path exercised.
 */

private const val GOOGLE_TRAFFIC = "Lio/github/forsigh/waze/extension/googletraffic/AlternativeTraffic;"
private const val WAZE_MANAGER = "com/waze/map/WazeMapNativeManager"
private const val WAZE_RENDERER = "com/waze/map/opengl/WazeMapRenderer"
private const val WAZE_LOCATION = "com/waze/location/LocationNativeManager"
private const val WAZE_PREPARE = "com/waze/map/fp"

private fun BytecodePatchContext.wazeMethod(
    type: String,
    description: String,
    predicate: (MutableMethod) -> Boolean,
): MutableMethod {
    val clazz = mutableClassDefBy("L$type;")
    return clazz.methods.firstOrNull(predicate)
        ?: throw PatchException("googleTrafficPatch: $description not found in L$type;")
}

private fun MutableMethod.callIndex(name: String): Int =
    implementation!!.instructions.withIndex().singleOrNull { indexed ->
        ((indexed.value as? ReferenceInstruction)?.reference as? MethodReference)?.name == name
    }?.index ?: throw PatchException("googleTrafficPatch: expected one call to $name in $definingClass")

private fun MutableMethod.calls(name: String): Boolean =
    implementation?.instructions?.any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.name == name
    } == true

@Suppress("unused")
val googleTrafficPatch = bytecodePatch(
    name = "Google Maps traffic",
    description = "Shows Google Maps live traffic on Waze's map (Waze 5.30, experimental).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Experimental")

    dependsOn(configOverridesPatch)
    extendWith("extensions/waze/google-traffic.mpe")

    execute {
        markPresent("google-traffic")

        // The stock traffic layer is swapped out only while the overlay renders, as in Waze Mod: the
        // overlay tells ConfigGate.hideStockTraffic, which writes the value or gives Waze's own back.
        recordBoolean("google-traffic", false, "CONFIG_VALUE_MAP_SHOW_TRAFFIC_JAMS")

        // Viewport changes happen on the native manager's 5.30 event entry point.
        val viewport = wazeMethod(WAZE_MANAGER, "MapVisibleAreaChanged entry") { method ->
            method.name == "k" &&
                method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) ==
                    listOf("Lcom/waze/jni/protos/map/MapVisibleAreaChanged;")
        }
        viewport.addInstructions(
            0,
            """
                iget-object v0, p0, L$WAZE_MANAGER;->a:Ljava/lang/String;
                invoke-static {p0, p1, v0}, $GOOGLE_TRAFFIC->onViewport(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V
            """.trimIndent(),
        )

        // 5.30 prepares the map protobuf in the suspend lambda fp, calling the native method there
        // instead of from a manager wrapper as 5.27 did.
        val prepare = wazeMethod(WAZE_PREPARE, "map-content prepare caller") { it.calls("prepareMapContentNTV") }
        prepare.replaceInstruction(
            prepare.callIndex("prepareMapContentNTV"),
            "invoke-static {p1, v0, p0}, $GOOGLE_TRAFFIC->prepareNative(Ljava/lang/Object;Ljava/lang/String;[B)V",
        )

        // The commit still goes through the manager's synthetic map-content continuation.
        val commit = wazeMethod(WAZE_MANAGER, "map-content commit caller") { it.calls("updateMapContentNTV") }
        commit.replaceInstruction(
            commit.callIndex("updateMapContentNTV"),
            "invoke-static {p0, p2}, $GOOGLE_TRAFFIC->commitNative(Ljava/lang/Object;Ljava/lang/String;)V",
        )

        // Surface lifecycle. These three call sites are unchanged from 5.27.
        wazeMethod(WAZE_RENDERER, "renderer clear") { it.name == "f" && it.parameterTypes.isEmpty() }
            .apply {
                addInstructions(callIndex("nativeClear"), "invoke-static {v2}, $GOOGLE_TRAFFIC->onSurfaceRemoved(Ljava/lang/String;)V")
            }
        wazeMethod(WAZE_RENDERER, "renderer detach") { it.name == "i" && it.parameterTypes.isEmpty() }
            .apply {
                addInstructions(callIndex("nativeDetach"), "invoke-static {v0}, $GOOGLE_TRAFFIC->onSurfaceRemoved(Ljava/lang/String;)V")
            }
        wazeMethod(WAZE_RENDERER, "renderer surface") { it.name == "h" && it.parameterTypes.size == 4 }
            .apply {
                addInstructions(
                    callIndex("nativeSurfaceCreated") + 2,
                    "invoke-static/range {p0 .. p0}, $GOOGLE_TRAFFIC->onSurfaceAvailable(Ljava/lang/String;)V",
                )
            }

        // 5.30 renamed the location recorder d(ProviderPosition) to e(ProviderPosition).
        wazeMethod(WAZE_LOCATION, "vehicle position recorder") { method ->
            method.name == "e" &&
                method.parameterTypes.map(CharSequence::toString) ==
                    listOf("Lcom/waze/jni/protos/location/ProviderPosition;")
        }.addInstructions(0, "invoke-static {p1}, $GOOGLE_TRAFFIC->onVehiclePosition(Ljava/lang/Object;)V")

        // onMainCreated now gets the Activity Context so the overlay can find its Application.
        wazeMethod("com/waze/MainActivity", "MainActivity.onCreate") { method ->
            method.name == "onCreate" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        }.addInstructions(0, "invoke-static {p0}, $GOOGLE_TRAFFIC->onMainCreated(Landroid/content/Context;)V")

        wazeMethod("androidx/car/app/Session", "Session lifecycle") { method ->
            method.name == "handleLifecycleEvent" &&
                method.parameterTypes.map(CharSequence::toString) ==
                    listOf("Landroidx/lifecycle/Lifecycle\$Event;")
        }.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $GOOGLE_TRAFFIC->onCarSessionEvent(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        patchLog("googleTrafficPatch: 5.30 map, surface, vehicle and lifecycle hooks wired")
    }
}
