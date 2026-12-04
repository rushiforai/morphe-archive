package app.morphe.patches.waze.alerts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.waze.shared.Constants.COMPATIBILITY_WAZE
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val CONFIG_MANAGER = "Lcom/waze/ConfigManager;"
private const val CONFIG_VALUES = "Lcom/waze/config/ConfigValues;"
private const val CONFIG_NAME = "CONFIG_VALUE_ALERTS_PLAY_SPEED_CAMERA_SOUND_BELOW_SPEED_LIMIT"
private const val HELPER = "uaCameraSound"

// JNI class: names survive between builds. Called after each sync of the server config.
private object ConfigSyncedFromServerFingerprint : Fingerprint(
    definingClass = CONFIG_MANAGER,
    name = "onConfigSyncedFromServer",
    returnType = "V",
    parameters = emptyList(),
)

@Suppress("unused")
val cameraSoundAnySpeedPatch = bytecodePatch(
    name = "Speed camera sound at any speed",
    description = "Plays Waze's own speed camera sound at any speed, only for cameras from Waze's own database. Does not use OpenStreetMap or any other external camera data.",
) {
    compatibleWith(COMPATIBILITY_WAZE)

    execute {
        val field = classDefBy(CONFIG_VALUES).staticFields.singleOrNull { it.name == CONFIG_NAME }
            ?: throw PatchException("ConfigValues.$CONFIG_NAME not found")
        val kind = field.type

        val manager = mutableClassDefBy(CONFIG_MANAGER)
        val setter = manager.methods.singleOrNull {
            it.name == "setConfigValueBool" && it.parameterTypes.size == 2 &&
                it.parameterTypes[0].toString() == kind && it.parameterTypes[1].toString() == "Z"
        } ?: throw PatchException("ConfigManager.setConfigValueBool($kind, Z) not found")
        val setterIsStatic = AccessFlags.STATIC.isSet(setter.accessFlags)

        val hook = ConfigSyncedFromServerFingerprint.method
        if (AccessFlags.STATIC.isSet(hook.accessFlags)) {
            throw PatchException("onConfigSyncedFromServer is static, expected an instance method")
        }

        val call = if (setterIsStatic) {
            "invoke-static { v0, v1 }, $CONFIG_MANAGER->setConfigValueBool($kind" + "Z)V"
        } else {
            "invoke-virtual { p0, v0, v1 }, $CONFIG_MANAGER->setConfigValueBool($kind" + "Z)V"
        }

        manager.methods.add(
            ImmutableMethod(
                CONFIG_MANAGER, HELPER,
                listOf(ImmutableMethodParameter(CONFIG_MANAGER, null, null)),
                "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
                MutableMethodImplementation(3),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        sget-object v0, $CONFIG_VALUES->$CONFIG_NAME:$kind
                        const/4 v1, 0x1
                        $call
                        return-void
                    """,
                )
            },
        )

        hook.addInstruction(0, "invoke-static { p0 }, $CONFIG_MANAGER->$HELPER($CONFIG_MANAGER)V")
    }
}
