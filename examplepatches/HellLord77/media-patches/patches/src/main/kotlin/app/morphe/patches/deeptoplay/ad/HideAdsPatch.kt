package app.morphe.patches.deeptoplay.ad

import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.CpuArchitecture
import app.morphe.patches.all.library.keepArmNativeLibraryPatch
import app.morphe.patches.all.misc.hex.hexPatch
import app.morphe.patches.deeptoplay.shared.Constants.COMPATIBILITY_DEEPTOPLAY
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
        compatibleWith(COMPATIBILITY_DEEPTOPLAY)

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
                                    // ADD R2, R5, #0xA000 -> ADD R2, R5, #0x10000
                                    // LDR R2, [R2,#0xF4F] -> LDR R2, [R2,#0x707]
                                    """
                                        0a 2a 85 e2
                                        4f 2f 92 e5
                                    """ asPatternTo """
                                        01 28 85 e2
                                        07 27 92 e5
                                    """ inFile lib
                                }

                                CpuArchitecture.ARM64_V8A -> {
                                    // ADD X2, X27, #0x14,LSL#12 -> ADD X2, X27, #0x1e,LSL#12
                                    // LDR X2, [X2,#0x30] -> LDR X2, [X2,#0xaf0]
                                    """
                                        62 53 40 91
                                        42 18 40 f9
                                    """ asPatternTo """
                                        62 7b 40 91
                                        42 78 45 f9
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
