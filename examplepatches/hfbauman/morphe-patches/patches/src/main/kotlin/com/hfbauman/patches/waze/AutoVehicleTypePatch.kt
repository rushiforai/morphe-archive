package com.hfbauman.patches.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.forsigh.waze.ApplicationOnCreateFingerprint
import io.github.forsigh.waze.StringConfigGetterFingerprint
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE
import io.github.forsigh.waze.configSymbols
import io.github.forsigh.waze.hookConfigSync
import io.github.forsigh.waze.replaceStub

private const val RECEIVER = "Lcom/hfbauman/waze/extension/vehicletype/VehicleTypeReceiver;"
private const val VEHICLE_TYPE_KEY = "CONFIG_VALUE_ROUTING_VEHICLE_TYPE_CHOICE"

/**
 * Automatically switches Waze's vehicle type (Private / Motorcycle / Taxi) when AARE broadcasts
 * `net.prototux.aare.ACTION_VEHICLE_TYPE` with string extra `vehicle_type`.
 *
 * Writes `ConfigValues.CONFIG_VALUE_ROUTING_VEHICLE_TYPE_CHOICE` through Waze's own `ConfigManager`
 * string setter — the same path Waze's Settings UI uses — so routing updates immediately without
 * locking the user out of changing it manually afterwards.
 */
@Suppress("unused")
val autoVehicleTypePatch = bytecodePatch(
    name = "Auto vehicle type from AARE",
    description = "Automatically sets Waze's vehicle type (Private / Motorcycle) based on the head unit connected in AARE.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Android Auto")

    extendWith("extensions/waze/vehicle-type.mpe")

    execute {
        val configValues = classDefByOrNull("Lcom/waze/config/ConfigValues;")
            ?: throw PatchException("autoVehicleTypePatch: com.waze.config.ConfigValues not found")
        if (configValues.fields.none { it.name == VEHICLE_TYPE_KEY && it.type == "Lcom/waze/config/d;" }) {
            throw PatchException("autoVehicleTypePatch: $VEHICLE_TYPE_KEY not found on ConfigValues")
        }

        val symbols = configSymbols()
        val stringKeyClass = mutableClassDefBy("Lcom/waze/config/d;")
        val stringGetter = runCatching { StringConfigGetterFingerprint.method.name }.getOrNull()
            ?: stringKeyClass.methods.firstOrNull { method ->
                AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                    !AccessFlags.SYNTHETIC.isSet(method.accessFlags) &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "Ljava/lang/String;"
            }?.name
            ?: throw PatchException("autoVehicleTypePatch: public String getter not found on com.waze.config.d")

        val receiver = mutableClassDefBy(RECEIVER)
        receiver.replaceStub(
            "applyNative",
            2,
            """
                ${symbols.loadInstance("v0")}
                if-eqz v0, :not_ready
                sget-object v1, Lcom/waze/config/ConfigValues;->$VEHICLE_TYPE_KEY:Lcom/waze/config/d;
                if-eqz v1, :not_ready
                invoke-virtual {v0, v1, p0}, Lcom/waze/ConfigManager;->${symbols.stringSetter}(Lcom/waze/config/d;Ljava/lang/String;)V
                const/4 v0, 0x1
                return v0
                :not_ready
                const/4 v0, 0x0
                return v0
            """,
        )
        receiver.replaceStub(
            "readNative",
            1,
            """
                sget-object v0, Lcom/waze/config/ConfigValues;->$VEHICLE_TYPE_KEY:Lcom/waze/config/d;
                if-eqz v0, :none
                invoke-virtual {v0}, Lcom/waze/config/d;->$stringGetter()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """,
        )

        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static {p0}, $RECEIVER->init(Landroid/content/Context;)V",
        )
        hookConfigSync("invoke-static {}, $RECEIVER->onConfigSynced()V", "autoVehicleType")

        println(
            "autoVehicleTypePatch: wired AARE vehicle type receiver -> " +
                "ConfigManager.${symbols.stringSetter}($VEHICLE_TYPE_KEY) (reader: com.waze.config.d.$stringGetter)",
        )
    }
}
