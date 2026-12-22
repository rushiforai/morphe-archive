package org.ungoogled.patches.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SATELLITE = "Lcom/waze/gw/SatelliteMap;"
private const val FLOW = "Lcom/waze/gw/AlternativeTraffic;"

private fun MutableMethod.callIndex(name: String) =
    implementation!!.instructions.withIndex().singleOrNull {
        ((it.value as? ReferenceInstruction)?.reference as? MethodReference)?.name == name
    }?.index ?: throw PatchException("Expected one call to $name in $definingClass")

internal fun BytecodePatchContext.applyTrafficHooks() {
    val manager = "com/waze/map/WazeMapNativeManager"
    val renderer = "com/waze/map/opengl/WazeMapRenderer"
    findWazeMethod(manager, "l(Lcom/waze/jni/protos/map/MapVisibleAreaChanged;)V").addInstructions(
        0, """
            iget-object v0, p0, L$manager;->a:Ljava/lang/String;
            invoke-static {p0, p1, v0}, $FLOW->onViewport(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V
        """
    )
    findWazeMethod(manager, "c(L$manager;Ljava/lang/String;[B)V").apply {
        replaceInstruction(callIndex("nativePrepareMapContent"),
            "invoke-static {p0, p1, p2}, $FLOW->prepareNative(Ljava/lang/Object;Ljava/lang/String;[B)V")
    }
    findWazeMethod(manager, "a(L$manager;Lcom/waze/jni/protos/map/MapContent;Lg/d/e;)Ljava/lang/Object;").apply {
        replaceInstruction(callIndex("nativeUpdateMapContent"),
            "invoke-static {p0, p2}, $FLOW->commitNative(Ljava/lang/Object;Ljava/lang/String;)V")
    }
    // Let Waze finish using the surface before releasing the satellite compositor.
    fun hookTeardown(method: String, native: String, mapId: String) {
        findWazeMethod(renderer, method).apply {
            val call = callIndex(native)
            addInstructions(call + 1, "invoke-static {p0}, $SATELLITE->release(Ljava/lang/Object;)V")
            addInstructions(call, "invoke-static {$mapId}, $FLOW->onSurfaceRemoved(Ljava/lang/String;)V")
        }
    }
    hookTeardown("f()V", "nativeClear", "v2")
    hookTeardown("i()V", "nativeDetach", "v0")
    findWazeMethod(renderer, "g(III)V").addInstructions(
        0, "invoke-static {p0, p1, p2}, $SATELLITE->resize(Ljava/lang/Object;II)V"
    )
    findWazeMethod(renderer, "h(Landroid/view/Surface;III)V").apply {
        val created = callIndex("nativeSurfaceCreated")
        // v4 is overwritten by the original move. After creation v1 holds the renderer and p0 the map ID.
        val move = implementation!!.instructions.getOrNull(created - 2) as? TwoRegisterInstruction
        if (move?.opcode != Opcode.MOVE || move.registerA != 4 || move.registerB != 1 ||
            getInstruction(created + 1).opcode != Opcode.MOVE_RESULT_OBJECT
        ) throw PatchException("Unexpected WazeMapRenderer surface creation sequence")
        addInstructions(created + 2, """
            invoke-static/range {p0 .. p0}, $FLOW->onSurfaceAvailable(Ljava/lang/String;)V
            invoke-static {v1, p0}, $SATELLITE->attach(Ljava/lang/Object;Ljava/lang/String;)V
        """)
        addInstructions(created - 2, """
            iget-object v4, p0, L$renderer;->a:Lcom/waze/map/cu;
            invoke-static {p0, v2, v5, v6, v4}, $SATELLITE->open(Ljava/lang/Object;Landroid/view/Surface;IILjava/lang/Object;)Landroid/view/Surface;
            move-result-object v2
        """)
    }
    findWazeMethod("com/waze/location/LocationNativeManager", "d(Lcom/waze/jni/protos/location/ProviderPosition;)V")
        .addInstructions(0, "invoke-static/range {p1 .. p1}, $FLOW->onVehiclePosition(Ljava/lang/Object;)V")
    findWazeMethod("com/waze/MainActivity", "onCreate(Landroid/os/Bundle;)V")
        .addInstructions(0, "invoke-static {}, $FLOW->onMainCreated()V")
    findWazeMethod("androidx/car/app/Session", "handleLifecycleEvent(Landroidx/lifecycle/Lifecycle\$Event;)V")
        .addInstructions(0, "invoke-static/range {p0 .. p1}, $FLOW->onCarSessionEvent(Ljava/lang/Object;Ljava/lang/Object;)V")

    // The existing CANCEL branch handles streams closed before flow control starts.
    findWazeMethod("d/a/f/s", "j(Z)V").apply {
        if (callIndex("i") != 4 || getInstruction(3).opcode != Opcode.IGET_OBJECT)
            throw PatchException("Unexpected gRPC stream state check")
        addInstructionsWithLabels(4, "if-eqz v0, :cancel", ExternalLabel("cancel", getInstruction(16)))
    }
}
