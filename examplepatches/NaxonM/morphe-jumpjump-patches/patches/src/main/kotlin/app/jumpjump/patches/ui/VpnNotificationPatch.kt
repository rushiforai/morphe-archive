package app.jumpjump.patches.ui

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.jumpjump.patches.shared.methodRef
import app.jumpjump.patches.shared.recordFeature
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val MAIN_ACTIVITY = "Lapp/jumpjumpvpn/jumpjumpvpn/MainActivity;"
private const val VPN_HELPER_H = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/h;"
private const val VPN_HELPER_HB = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/h\$b;"
private const val XVPN_SDK_CLASS = "Lxvpnmobilesdk/Xvpnmobilesdk;"
private const val NOTIF_HELPER = "$EXTENSION_PACKAGE/VpnNotificationHelper;"
private const val NOTIF_RECEIVER_FQN = "app.jumpjump.extension.VpnNotificationReceiver"
private const val POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS"

@Suppress("unused")
val vpnNotificationPatch = patch(
    name = "VPN status notification",
    description = "Show a silent persistent VPN notification (v2rayNG-style) with localized server location, real exit IP, protocol, elapsed timer, and Stop / Restart actions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Add POST_NOTIFICATIONS permission and register VpnNotificationReceiver in :RunCoreLibDaemon
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement
            val perms = root.getElementsByTagName("uses-permission")
            var hasPerm = false
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") == POST_NOTIFICATIONS) {
                    hasPerm = true
                    break
                }
            }
            if (!hasPerm) {
                val permEl = doc.createElement("uses-permission")
                permEl.setAttribute("android:name", POST_NOTIFICATIONS)
                root.insertBefore(permEl, root.firstChild)
            }

            val app = root.getElementsByTagName("application").item(0) as Element
            val receivers = app.getElementsByTagName("receiver")
            var hasReceiver = false
            for (i in 0 until receivers.length) {
                val el = receivers.item(i) as Element
                if (el.getAttribute("android:name") == NOTIF_RECEIVER_FQN) {
                    hasReceiver = true
                    break
                }
            }
            if (!hasReceiver) {
                val recEl = doc.createElement("receiver")
                recEl.setAttribute("android:name", NOTIF_RECEIVER_FQN)
                recEl.setAttribute("android:exported", "false")
                app.appendChild(recEl)
            }
        }

        // 2. Ask once for POST_NOTIFICATIONS on Android 13+ in MainActivity.onCreate
        val maClass = mutableClassDefBy(MAIN_ACTIVITY)
        val onCreate = maClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        } ?: error("MainActivity.onCreate not found")
        val onCreateInsns = onCreate.implementation?.instructions?.toList()
            ?: error("MainActivity.onCreate has no implementation")
        val superIdx = onCreateInsns.indexOfFirst {
            val mr = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_SUPER && mr?.name == "onCreate"
        }
        check(superIdx >= 0) { "super.onCreate not found in MainActivity.onCreate" }
        onCreate.addInstructions(
            superIdx + 1,
            "invoke-static {p0}, $NOTIF_HELPER->requestPermissionIfNeeded(Landroid/app/Activity;)V"
        )

        // 3. Hook h.s0() to supply our rich persistent Notification right before startForeground
        val hClass = mutableClassDefBy(VPN_HELPER_H)
        val s0 = hClass.methods.firstOrNull {
            it.name == "s0" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: error("vpn/service/h.s0 not found")
        val s0Insns = s0.implementation?.instructions?.toList() ?: error("h.s0 has no implementation")
        var replacedStartFg = 0
        for (i in s0Insns.indices.reversed()) {
            val insn = s0Insns[i]
            val mr = insn.methodRef() ?: continue
            val isApi29StartFg = mr.definingClass == "Landroidx/media3/common/util/x;" && mr.name == "a"
            val isLegacyStartFg = mr.definingClass == "Landroid/app/Service;" && mr.name == "startForeground"
            if ((isApi29StartFg || isLegacyStartFg) && insn is FiveRegisterInstruction) {
                val serviceReg = if (isApi29StartFg) insn.registerC else insn.registerC
                val notifReg = if (isApi29StartFg) insn.registerE else insn.registerE
                s0.addInstructions(
                    i,
                    """
                        invoke-static {v$serviceReg}, $NOTIF_HELPER->build(Landroid/content/Context;)Landroid/app/Notification;
                        move-result-object v$notifReg
                    """
                )
                replacedStartFg++
            }
        }
        check(replacedStartFg >= 2) { "Expected 2 startForeground calls in h.s0, hooked $replacedStartFg" }

        // 4. Hook h.r0(f) to refresh notification state & timer / cancel on disconnect
        val r0 = hClass.methods.firstOrNull {
            it.name == "r0" && it.parameterTypes == listOf("Lapp/jumpjumpvpn/jumpjumpvpn/xvpn_core/f;")
        } ?: error("vpn/service/h.r0 not found")
        r0.addInstructions(
            0,
            "invoke-static {p1}, $NOTIF_HELPER->updateState(Ljava/lang/Enum;)V"
        )

        // 5. Capture active server/protocol metadata at Xvpnmobilesdk.proxyConnectorStart
        var hookedOptions = false
        for (method in hClass.methods) {
            val impl = method.implementation ?: continue
            val insns = impl.instructions.toList()
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                val mr = insn.methodRef() ?: continue
                if (mr.definingClass == XVPN_SDK_CLASS &&
                    mr.name == "proxyConnectorStart" &&
                    insn is FiveRegisterInstruction
                ) {
                    val optionsReg = insn.registerE
                    method.addInstructions(
                        i,
                        "invoke-static {v$optionsReg}, $NOTIF_HELPER->captureServerInfo(Ljava/lang/String;)V"
                    )
                    hookedOptions = true
                }
            }
        }
        check(hookedOptions) { "Failed to locate Xvpnmobilesdk.proxyConnectorStart in vpn/service/h" }

        // 6. Capture winning node protocol from h$b.connectFinished(startId, success, result)
        val hbClass = mutableClassDefBy(VPN_HELPER_HB)
        val connectFinished = hbClass.methods.firstOrNull {
            it.name == "connectFinished" &&
                it.parameterTypes == listOf("Ljava/lang/String;", "Z", "Ljava/lang/String;")
        } ?: error("h\$b.connectFinished not found")
        connectFinished.addInstructions(
            0,
            "invoke-static {p2, p3}, $NOTIF_HELPER->captureConnectResult(ZLjava/lang/String;)V"
        )

        recordFeature("notif")
    }
}
