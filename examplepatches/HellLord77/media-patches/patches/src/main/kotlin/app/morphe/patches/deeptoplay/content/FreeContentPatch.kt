package app.morphe.patches.deeptoplay.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.CpuArchitecture
import app.morphe.patches.all.library.keepArmNativeLibraryPatch
import app.morphe.patches.all.misc.hex.hexPatch
import app.morphe.patches.deeptoplay.shared.Constants.COMPATIBILITY_DEEPTOPLAY
import app.morphe.patches.shared.Constants.NATIVE_LIBRARY_DIRECTORY
import app.morphe.patches.shared.patches.cpuArchitectures
import app.morphe.patches.shared.patches.extractMetadataPatch

@Suppress("unused")
val freeContentPatch =
    patch(
        name = "Free content",
        description = "Marks content as free.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_DEEPTOPLAY)

        dependsOn(
            keepArmNativeLibraryPatch,
            extractMetadataPatch,
            hexPatch(
                block = {
                    cpuArchitectures.forEach { arch ->
                        var lib = "$NATIVE_LIBRARY_DIRECTORY/${arch.arch}/libapp.so"

                        // package:core_models/src/content_model.dart -> ContentModel.fromJson
                        // "content_access" -> "id"
                        when (arch) {
                            CpuArchitecture.ARMEABI_V7A -> {
                                // ADD R2, R5, #0xA000 -> ADD R2, R5, #0x5000
                                // LDR R2, [R2,#0xED7] -> LDR R2, [R2,#0x297]
                                """
                                    0a 2a 85 e2
                                    d7 2e 92 e5
                                """ asPatternTo """
                                    05 2a 85 e2
                                    97 22 92 e5
                                """ inFile lib
                            }

                            CpuArchitecture.ARM64_V8A -> {
                                // ADD X2, X27, #0x13,LSL#12 -> ADD X2, X27, #0x8,LSL#12
                                // LDR X2, [X2,#0xF40] -> LDR X2, [X2,#0xe18]
                                """
                                    62 4f 40 91
                                    42 a0 47 f9
                                """ asPatternTo """
                                    62 23 40 91
                                    42 0c 47 f9
                                """ inFile lib
                            }

                            else -> {}
                        }

                        // package:core_models/src/content_model.dart -> ContentModel.fromJson
                        // ContentAccess.unspecified -> ContentAccess.free
                        when (arch) {
                            CpuArchitecture.ARMEABI_V7A -> {
                                // ADD LR, R5, #0xA000 -> ADD LR, R5, #0x13000
                                // LDR LR, [LR,#0xEE3] -> LDR LR, [LR,#0x817]
                                """
                                    0a ea 85 e2
                                    e3 ee 9e e5
                                """ asPatternTo """
                                    13 ea 85 e2
                                    17 e8 9e e5
                                """ inFile lib
                            }

                            CpuArchitecture.ARM64_V8A -> {
                                // ADD X16, X27, #0x13,LSL#12 -> ADD X16, X27, #0x24,LSL#12
                                // LDR X16, [X16,#0xF58] -> LDR X16, [X16,#0x4F8]
                                """
                                    70 4f 40 91
                                    10 ae 47 f9
                                """ asPatternTo """
                                    70 93 40 91
                                    10 7e 42 f9
                                """ inFile lib
                            }

                            else -> {}
                        }
                    }
                },
            ),
        )
    }
