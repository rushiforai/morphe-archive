package app.morphe.patches.deeptotv.content

import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.CpuArchitecture
import app.morphe.patches.all.library.keepArmNativeLibraryPatch
import app.morphe.patches.all.misc.hex.hexPatch
import app.morphe.patches.deeptotv.shared.Constants.COMPATIBILITY_DEEPTOTV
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
        compatibleWith(COMPATIBILITY_DEEPTOTV)

        dependsOn(
            keepArmNativeLibraryPatch,
            extractMetadataPatch,
            hexPatch(
                block = {
                    cpuArchitectures.forEach { arch ->
                        var lib = "$NATIVE_LIBRARY_DIRECTORY/${arch.arch}/libapp.so"

                        // package:core_models/src/content_model.dart -> ContentModel.fromJson
                        // content_access -> access_control
                        when (arch) {
                            CpuArchitecture.ARMEABI_V7A -> {
                                // ADD R2, R5, #0xA000 -> ADD R2, R5, #0xA000
                                // LDR R2, [R2,#0x10F] -> LDR R2, [R2,#0xDB]
                                """
                                    0a 2a 85 e2
                                    0f 21 92 e5
                                """ asPatternTo """
                                    0a 2a 85 e2
                                    db 20 92 e5
                                """ inFile lib
                            }

                            CpuArchitecture.ARM64_V8A -> {
                                // ADD X2, X27, #0x12,LSL#12 -> ADD X2, X27, #0x12,LSL#12
                                // LDR X2, [X2,#0x4A8] -> LDR X2, [X2,#0x440]
                                """
                                    62 4b 40 91
                                    42 54 42 f9
                                """ asPatternTo """
                                    62 4b 40 91
                                    42 20 42 f9
                                """ inFile lib
                            }

                            else -> {}
                        }

                        // package:core_models/src/content_model.dart -> ContentModel.fromJson
                        // ContentAccess.unspecified -> ContentAccess.free
                        when (arch) {
                            CpuArchitecture.ARMEABI_V7A -> {
                                // ADD LR, R5, #0xA000 -> ADD LR, R5, #0x12000
                                // LDR LR, [LR,#0x11B] -> LDR LR, [LR,#0xDC7]
                                """
                                    0a ea 85 e2
                                    1b e1 9e e5
                                """ asPatternTo """
                                    12 ea 85 e2
                                    c7 ed 9e e5
                                """ inFile lib
                            }

                            CpuArchitecture.ARM64_V8A -> {
                                // ADD X16, X27, #0x12,LSL#12 -> ADD X16, X27, #0x22,LSL#12
                                // LDR X16, [X16,#0x4C0] -> LDR X16, [X16,#0x7D8]
                                """
                                    70 4b 40 91
                                    10 62 42 f9
                                """ asPatternTo """
                                    70 8b 40 91
                                    10 ee 43 f9
                                """ inFile lib
                            }

                            else -> {}
                        }
                    }
                },
            ),
        )
    }
