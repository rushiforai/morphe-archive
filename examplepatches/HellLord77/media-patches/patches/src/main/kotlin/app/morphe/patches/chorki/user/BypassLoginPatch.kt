package app.morphe.patches.chorki.user

import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.CpuArchitecture
import app.morphe.patches.all.library.keepArmNativeLibraryPatch
import app.morphe.patches.all.misc.hex.hexPatch
import app.morphe.patches.chorki.shared.Constants.COMPATIBILITY_CHORKI
import app.morphe.patches.shared.Constants.NATIVE_LIBRARY_DIRECTORY
import app.morphe.patches.shared.patches.cpuArchitectures
import app.morphe.patches.shared.patches.extractMetadataPatch

@Suppress("unused")
val bypassLoginPatch =
    patch(
        name = "Bypass login",
        description = "Bypasses required login.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_CHORKI)

        dependsOn(
            keepArmNativeLibraryPatch,
            extractMetadataPatch,
            hexPatch(
                block = {
                    cpuArchitectures.forEach { arch ->
                        var lib = "$NATIVE_LIBRARY_DIRECTORY/${arch.arch}/libapp.so"

                        // package:chorki/data/models/settings_model.json -> SettingsModel.fromJson
                        // login_required -> restrict_vpn
                        when (arch) {
                            CpuArchitecture.ARMEABI_V7A -> {
                                // ADD R2, R5, #0xD000 -> ADD R2, R5, #0xD000
                                // LDR R2, [R2,#0xF2F] -> LDR R2, [R2,#0xED7]
                                """
                                    0d 2a 85 e2
                                    2f 2f 92 e5
                                """ asPatternTo """
                                    0d 2a 85 e2
                                    d7 2e 92 e5
                                """ inFile lib
                            }

                            CpuArchitecture.ARM64_V8A -> {
                                // ADD X2, X27, #0x1A,LSL#12 -> ADD X2, X27, #0x1A,LSL#12
                                // LDR X2, [X2,#0x578] -> LDR X2, [X2,#0x4C8]
                                """
                                    62 6b 40 91
                                    42 bc 42 f9
                                """ asPatternTo """
                                    62 6b 40 91
                                    42 64 42 f9
                                """ inFile lib
                            }

                            else -> {}
                        }
                    }
                },
            ),
        )
    }
