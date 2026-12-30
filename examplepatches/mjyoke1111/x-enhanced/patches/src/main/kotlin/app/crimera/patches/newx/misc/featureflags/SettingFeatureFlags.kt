package app.crimera.patches.newx.misc.featureflags

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.ApkScoped
import app.crimera.patches.newx.misc.extension.newXInitHook
import app.crimera.patches.newx.utils.Constants.FEATURE_SWITCH_STORE_DESCRIPTOR
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val REGISTER_SETTING_OVERRIDES_DESCRIPTOR =
    "$FEATURE_SWITCH_STORE_DESCRIPTOR->registerSettingOverrides(Ljava/lang/String;Z)V"

private object NewXSettingFeatureFlagPatchState {
    private val registrations = ApkScoped { mutableSetOf<String>() }

    @Synchronized
    fun register(
        settingId: String,
        flagNames: List<String>,
        valueWhenEnabled: Boolean,
    ): List<String> {
        val seen = registrations.get()
        val added = mutableListOf<String>()
        for (flagName in flagNames) {
            val key = "$settingId|$flagName|$valueWhenEnabled"
            if (seen.add(key)) {
                added.add(flagName)
            }
        }
        return added
    }
}

/**
 * Registers a single Boolean NewX feature switch that is forced to [valueWhenEnabled] whenever
 * the boolean NewX setting [settingId] is enabled.
 *
 * The calling patch must depend on [featureFlagPatch]. Persisted user overrides in Feature
 * Switches still take precedence over setting-backed overrides.
 */
internal fun setNewXFeatureFlagWhenEnabled(
    flagName: String,
    settingId: String,
    valueWhenEnabled: Boolean,
) {
    setNewXFeatureFlagsWhenEnabled(
        flagNames = listOf(flagName),
        settingId = settingId,
        valueWhenEnabled = valueWhenEnabled,
    )
}

/**
 * Registers a batch of Boolean NewX feature switches that are all forced to [valueWhenEnabled]
 * whenever the boolean NewX setting [settingId] is enabled.
 *
 * Packing a setting's flags into a single `settingId=flag1,flag2,...` registration keeps startup
 * hook size minimal and uses only two 4-bit scratch registers in `Application.onCreate`.
 */
internal fun setNewXFeatureFlagsWhenEnabled(
    flagNames: List<String>,
    settingId: String,
    valueWhenEnabled: Boolean,
) {
    if (settingId.isBlank()) throw PatchException("NewX feature flag setting id must not be blank")
    if (flagNames.isEmpty()) throw PatchException("NewX feature flag list must not be empty")
    for (flagName in flagNames) {
        if (flagName.isBlank()) throw PatchException("NewX feature flag name must not be blank")
        if (',' in flagName || '=' in flagName) {
            throw PatchException("NewX feature flag name contains invalid delimiter: '$flagName'")
        }
    }
    if ('=' in settingId || ',' in settingId) {
        throw PatchException("NewX feature flag setting id contains invalid delimiter: '$settingId'")
    }

    val toRegister = NewXSettingFeatureFlagPatchState.register(settingId, flagNames, valueWhenEnabled)
    if (toRegister.isEmpty()) return

    val spec = "$settingId=${toRegister.joinToString(",")}"
    newXInitHook.fingerprint.method.registerNewXSettingFeatureFlags(spec, valueWhenEnabled)
}

private fun MutableMethod.registerNewXSettingFeatureFlags(
    spec: String,
    valueWhenEnabled: Boolean,
) {
    insertHook(
        index = 0,
        // Register once on Application.onCreate entry; internal edges must retain their original targets.
        relocateBranchTargets = false,
    ) {
        val specRegister = scratchRegister(RegisterLimit.FOUR_BIT)
        val valueRegister = scratchRegister(RegisterLimit.FOUR_BIT)
        constString(specRegister, spec)
        constInt(valueRegister, if (valueWhenEnabled) 1 else 0)
        invokeStatic(
            methodReference(REGISTER_SETTING_OVERRIDES_DESCRIPTOR),
            specRegister,
            valueRegister,
        )
    }
}
