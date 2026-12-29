package app.jumpjump.patches.unlock

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.jumpjump.patches.shared.methodRef
import app.jumpjump.patches.shared.stringRefValue
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val REWRITER_CLASS = "$EXTENSION_PACKAGE/ResponseRewriter;"
private const val XVPN_SDK_CLASS = "Lxvpnmobilesdk/Xvpnmobilesdk;"
private const val XVPN_PKG = "Lapp/jumpjumpvpn/jumpjumpvpn/xvpn_core/"
private const val VPN_SERVICE_H = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/h;"
private const val VPN_UTIL_D = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/util/d;"

private val STUBBED_VOID_SDK_METHODS = setOf(
    "assetRepositoryUpdateAssets",
    "loggerServiceAddLogs",
    "adxServiceOnCreativeClick",
    "adxServiceOnCreativeShow",
    "adxServiceUpdateCreatives",
    "adxServiceUpdateGroups",
    "initGlobalLogger",
)

private val REWRITTEN_SDK_METHODS = setOf(
    "apiServiceCallApi",
    "sendHttpRequest",
)

@Suppress("unused")
val bypassLimitsAndUnlocksPatch = patch(
    name = "Unlock features & strip prompts",
    description = "Enable Split Tunneling, hide VIP, invite and forced update prompts, and disable app-side session timers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    execute {
        val xvpnClasses = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(XVPN_PKG)) {
                xvpnClasses.add(classDef.type)
            }
        }

        var rewriteHooks = 0
        var mmkvOverrides = 0
        var remainingHooked = false

        for (className in xvpnClasses) {
            val mutClass = mutableClassDefBy(className)
            for (method in mutClass.methods) {
                val impl = method.implementation ?: continue
                val insns = impl.instructions.toList()

                // 1. Remaining timer helper (xvpn_core/r.a(II)V)
                if (!remainingHooked &&
                    method.returnType == "V" &&
                    method.parameterTypes == listOf("I", "I") &&
                    insns.any { it.stringRefValue() == "remaining" }
                ) {
                    method.addInstructions(
                        0,
                        """
                            const p1, 0x83d600
                            const/4 p2, 0x0
                        """
                    )
                    remainingHooked = true
                }

                // Patch instructions in reverse index order so earlier indices stay valid.
                val classStrings = insns.mapNotNull { it.stringRefValue() }.toSet()
                // Only override JJ_xvpn_end_time inside queryVpnEndTime (XvpnCorePlugin$x1).
                // Overriding it in isVpnUnexpectedlyDisconnected ($m1) clobbers JJ_xvpn_start_time
                // and triggers the false "oops / network fluctuations" dialog on fresh installs.
                val isQueryEndTimeMethod = "JJ_xvpn_end_time" in classStrings &&
                    "JJ_xvpn_start_time" !in classStrings &&
                    "unknow_abnormal_connected_to_disconnect" !in classStrings
                var sawEndTimeKey = false
                val edits = mutableListOf<() -> Unit>()

                for (i in insns.indices) {
                    val insn = insns[i]
                    if (isQueryEndTimeKeyMatch(isQueryEndTimeMethod, insn)) {
                        sawEndTimeKey = true
                    }

                    val mr = insn.methodRef() ?: continue

                    // Rewrite apiServiceCallApi & sendHttpRequest responses
                    if (mr.definingClass == XVPN_SDK_CLASS && mr.name in REWRITTEN_SDK_METHODS) {
                        val next = insns.getOrNull(i + 1)
                        if (next?.opcode == Opcode.MOVE_RESULT_OBJECT && next is OneRegisterInstruction) {
                            val reg = next.registerA
                            edits.add {
                                method.addInstructions(
                                    i + 2,
                                    """
                                        invoke-static {v$reg}, $REWRITER_CLASS->rewrite(Ljava/lang/String;)Ljava/lang/String;
                                        move-result-object v$reg
                                    """
                                )
                            }
                            rewriteHooks++
                        }
                    }

                    // Override MMKV end time strictly inside queryVpnEndTime
                    if (sawEndTimeKey &&
                        mr.definingClass == "Lcom/tencent/mmkv/MMKV;" &&
                        mr.returnType == "J" &&
                        mr.parameterTypes == listOf("Ljava/lang/String;")
                    ) {
                        val next = insns.getOrNull(i + 1)
                        if (next?.opcode == Opcode.MOVE_RESULT_WIDE && next is OneRegisterInstruction) {
                            val reg = next.registerA
                            edits.add {
                                method.addInstructions(
                                    i + 2,
                                    "const-wide v$reg, 0x699e991a800L"
                                )
                            }
                            mmkvOverrides++
                            sawEndTimeKey = false
                        }
                    }

                    // Stub void SDK telemetry calls
                    if (mr.definingClass == XVPN_SDK_CLASS && mr.name in STUBBED_VOID_SDK_METHODS) {
                        edits.add { method.replaceInstruction(i, "nop") }
                    }

                    // Stub apiCallLoggerFetchLogs
                    if (mr.definingClass == XVPN_SDK_CLASS && mr.name == "apiCallLoggerFetchLogs") {
                        val next = insns.getOrNull(i + 1)
                        if (next?.opcode == Opcode.MOVE_RESULT_OBJECT && next is OneRegisterInstruction) {
                            val reg = next.registerA
                            edits.add {
                                method.replaceInstruction(i, "nop")
                                method.replaceInstruction(i + 1, "const/4 v$reg, 0x0")
                            }
                        } else {
                            edits.add { method.replaceInstruction(i, "nop") }
                        }
                    }
                }

                for (edit in edits.asReversed()) {
                    edit()
                }
            }
        }

        check(rewriteHooks >= 2) { "Expected >= 2 response rewrite hooks, got $rewriteHooks" }
        check(mmkvOverrides == 1) { "Expected exactly 1 MMKV end-time override in queryVpnEndTime, got $mmkvOverrides" }
        check(remainingHooked) { "Failed to locate xvpn_core remaining timer helper" }

        // 2. Patch vpn/service/h
        val hClass = mutableClassDefBy(VPN_SERVICE_H)
        var patchedTimeout = false
        var patchedSweet = false
        var patchedTrafficTimer = false
        var patchedTrafficHandler = false

        for (method in hClass.methods) {
            val impl = method.implementation ?: continue
            val insns = impl.instructions.toList()
            val strs = insns.mapNotNull { it.stringRefValue() }.toSet()

            if (!patchedTimeout &&
                method.returnType == "V" &&
                (method.parameterTypes == listOf("I") || method.parameterTypes == listOf("I", "I")) &&
                insns.any {
                    val mr = it.methodRef()
                    mr?.definingClass == XVPN_SDK_CLASS &&
                        mr.name == "proxyServiceResetRunTime" &&
                        mr.parameterTypes == listOf("J")
                }
            ) {
                method.addInstructions(0, "const p1, 0x83d600")
                patchedTimeout = true
            } else if (!patchedSweet &&
                method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                "start sweet timer time:" in strs
            ) {
                method.addInstructions(0, "return-void")
                patchedSweet = true
            } else if (!patchedTrafficTimer &&
                method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                "start upload traffic info timer time:" in strs
            ) {
                method.addInstructions(0, "return-void")
                patchedTrafficTimer = true
            } else if (!patchedTrafficHandler &&
                method.returnType == "V" &&
                method.parameterTypes == listOf("Lorg/json/JSONObject;") &&
                "uploadTrafficInfoTimerStart onFinish:" in strs
            ) {
                method.addInstructions(0, "return-void")
                patchedTrafficHandler = true
            }

            // Stub initGlobalLogger calls inside h
            for (i in insns.indices.reversed()) {
                val mr = insns[i].methodRef() ?: continue
                if (mr.definingClass == XVPN_SDK_CLASS && mr.name in STUBBED_VOID_SDK_METHODS) {
                    method.replaceInstruction(i, "nop")
                }
            }
        }

        check(patchedTimeout && patchedSweet && patchedTrafficTimer && patchedTrafficHandler) {
            "vpn/service/h hooks incomplete: timeout=$patchedTimeout sweet=$patchedSweet timer=$patchedTrafficTimer handler=$patchedTrafficHandler"
        }

        // 3. Disable service disk log (vpn/util/d.k)
        val dClass = mutableClassDefBy(VPN_UTIL_D)
        val diskLogMethod = dClass.methods.firstOrNull {
            it.returnType == "V" &&
                it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;")
        } ?: error("Failed to find vpn/util/d disk logger method")
        diskLogMethod.addInstructions(0, "return-void")
        recordFeature("session")
    }
}

private fun isQueryEndTimeKeyMatch(
    isQueryEndTimeMethod: Boolean,
    insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction,
): Boolean = isQueryEndTimeMethod && insn.stringRefValue() == "JJ_xvpn_end_time"
