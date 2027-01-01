package dev.jason.gboardpatches.patches.gboard.features.bluetoothmicrophone

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardBluetoothMicrophoneFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply exact Bluetooth microphone flag policy after approved rollout flag getters.",
    feature = GboardFlagFamilyFeature.USE_BLUETOOTH_MICROPHONE,
)
