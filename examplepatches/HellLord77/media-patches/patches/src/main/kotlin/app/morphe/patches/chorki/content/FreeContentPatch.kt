package app.morphe.patches.chorki.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.CpuArchitecture
import app.morphe.patches.all.library.keepArmNativeLibraryPatch
import app.morphe.patches.all.misc.hex.hexPatch
import app.morphe.patches.chorki.shared.Constants.COMPATIBILITY_CHORKI
import app.morphe.patches.shared.Constants.NATIVE_LIBRARY_DIRECTORY
import app.morphe.patches.shared.patches.cpuArchitectures
import app.morphe.patches.shared.patches.extractMetadataPatch

val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_CHORKI)

        dependsOn(
            keepArmNativeLibraryPatch,
            extractMetadataPatch,
            hexPatch(block = {
                cpuArchitectures.forEach { arch ->
                    var lib = "$NATIVE_LIBRARY_DIRECTORY/${arch.arch}/libapp.so"

                    // package:chorki/data/models/content_model.dart -> ContentModel.toEntity
                    // content_access -> content_access_token
                    when (arch) {
                        CpuArchitecture.ARMEABI_V7A -> {
                            // ADD R2, R5, #0x9000 -> ADD R2, R5, #0x9000
                            // LDR R2, [R2,#0x72F] -> LDR R2, [R2,#0x62F]
                            """
                                09 2a 85 e2
                                2f 27 92 e5
                            """ asPatternTo """
                                09 2a 85 e2
                                2f 26 92 e5
                            """ inFile lib
                        }

                        CpuArchitecture.ARM64_V8A -> {
                            // ADD X2, X27, #0x11,LSL#12 -> ADD X2, X27, #0x11,LSL#12
                            // LDR X2, [X2,#0x748] -> LDR X2, [X2,#0x548]
                            """
                                62 47 40 91
                                42 a4 43 f9
                            """ asPatternTo """
                                62 47 40 91
                                42 a4 42 f9
                            """ inFile lib
                        }

                        else -> {}
                    }
                }
            }),
        )
    }
