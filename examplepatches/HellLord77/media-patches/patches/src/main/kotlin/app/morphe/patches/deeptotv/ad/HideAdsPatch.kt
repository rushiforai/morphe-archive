package app.morphe.patches.deeptotv.ad

import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.CpuArchitecture
import app.morphe.patches.all.library.keepArmNativeLibraryPatch
import app.morphe.patches.all.misc.hex.hexPatch
import app.morphe.patches.deeptotv.shared.Constants.COMPATIBILITY_DEEPTOTV
import app.morphe.patches.shared.Constants.NATIVE_LIBRARY_DIRECTORY
import app.morphe.patches.shared.patches.cpuArchitectures
import app.morphe.patches.shared.patches.extractMetadataPatch

@Suppress("unused")
val hideAdsPatch =
    patch(
        name = "Hide ads",
        description = "Hides ads from stream.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_DEEPTOTV)

        @Suppress("SpreadOperator")
        dependsOn(
            keepArmNativeLibraryPatch,
            extractMetadataPatch,
            *Array(2) {
                hexPatch(
                    block = {
                        cpuArchitectures.forEach { arch ->
                            var lib = "$NATIVE_LIBRARY_DIRECTORY/${arch.arch}/libapp.so"

                            // package:core_models/src/content_model.dart -> ContentModel.fromJson
                            // ad_campaign -> ads
                            when (arch) {
                                CpuArchitecture.ARMEABI_V7A -> {
                                    // ADD R2, R5, #0xA000 -> ADD R2, R5, #0xE000
                                    // LDR R2, [R2,#0x187] -> LDR R2, [R2,#0x10B]
                                    """
                                        0a 2a 85 e2
                                        87 21 92 e5
                                    """ asPatternTo """
                                        0e 2a 85 e2
                                        0b 21 92 e5
                                    """ inFile lib
                                }

                                CpuArchitecture.ARM64_V8A -> {
                                    // ADD X2, X27, #0x12,LSL#12 -> ADD X2, X27, #0x1A,LSL#12
                                    // LDR X2, [X2,#0x598] -> LDR X2, [X2,#0x70]
                                    """
                                        62 4b 40 91
                                        42 cc 42 f9
                                    """ asPatternTo """
                                        62 6b 40 91
                                        42 38 40 f9
                                    """ inFile lib
                                }

                                else -> {}
                            }
                        }
                    },
                )
            },
        )
    }
