package app.morphe.patches.chorki.update

import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.CpuArchitecture
import app.morphe.patches.all.library.keepArmNativeLibraryPatch
import app.morphe.patches.all.misc.hex.hexPatch
import app.morphe.patches.chorki.shared.Constants.COMPATIBILITY_CHORKI
import app.morphe.patches.shared.Constants.NATIVE_LIBRARY_DIRECTORY
import app.morphe.patches.shared.patches.cpuArchitectures
import app.morphe.patches.shared.patches.extractMetadataPatch

@Suppress("unused")
val disableUpdatePatch =
    patch(
        name = "Disable Update",
        description = "Disables forced update.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_CHORKI)

        @Suppress("SpreadOperator")
        dependsOn(
            keepArmNativeLibraryPatch,
            extractMetadataPatch,
            *Array(2) {
                hexPatch(block = {
                    cpuArchitectures.forEach { arch ->
                        var lib = "$NATIVE_LIBRARY_DIRECTORY/${arch.arch}/libapp.so"

                        // package:chorki/data/models/settings_model.json -> SettingsModel.fromJson
                        // min_app_version -> social_link
                        when (arch) {
                            CpuArchitecture.ARMEABI_V7A -> {
                                // ADD R12, R5, #0xD000 -> ADD R12, R5, #0xD000
                                // LDR R12, [R12,#0xF0F] -> LDR R12, [R12,#0xF07]
                                """
                                    0d ca 85 e2
                                    0f cf 9c e5
                                """ asPatternTo """
                                    0d ca 85 e2
                                    07 cf 9c e5
                                """ inFile lib
                            }

                            CpuArchitecture.ARM64_V8A -> {
                                // ADD X16, X27, #0x1A,LSL#12 -> ADD X16, X27, #0x1A,LSL#12
                                // LDR X16, [X16,#0x538] -> LDR X16, [X16,#0x528]
                                """
                                    70 6b 40 91
                                    10 9e 42 f9
                                """ asPatternTo """
                                    70 6b 40 91
                                    10 96 42 f9
                                """ inFile lib
                            }

                            else -> {}
                        }
                    }
                })
            },
        )
    }
