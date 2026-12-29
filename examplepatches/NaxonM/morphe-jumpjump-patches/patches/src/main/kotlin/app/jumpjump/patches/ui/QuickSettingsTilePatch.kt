package app.jumpjump.patches.ui

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.jumpjump.patches.shared.methodRef
import app.jumpjump.patches.shared.stringRefValue
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

private const val V2RAY_SERVICE = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/V2RayVpnService;"
private const val VPN_HELPER_H = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/h;"
private const val VPN_HELPER_HB = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/h\$b;"
private const val XVPN_STATE_ENUM = "Lapp/jumpjumpvpn/jumpjumpvpn/xvpn_core/f;"
private const val STATE_BRIDGE = "$EXTENSION_PACKAGE/VpnStateBridge;"
private const val TILE_SERVICE_FQN = "app.jumpjump.extension.QuickTileService"

private const val TILE_SVG_PATH =
    "M15.98,2.69 L17.38,3.62 L18.04,4.56 L18.32,5.5 L18.32,6.43 L18.32,7.37 L18.32,8.3 " +
        "L18.32,9.24 L18.32,10.17 L18.32,11.11 L18.32,12.05 L18.32,12.98 L18.13,13.92 L17.85,14.85 " +
        "L17.57,15.79 L17.1,16.73 L16.45,17.66 L15.7,18.6 L14.76,19.53 L13.17,20.47 L10.55,21.41 " +
        "L10.27,21.5 L5.68,21.5 L5.68,20.56 L5.68,19.63 L5.68,18.69 L5.87,17.76 L6.15,16.82 " +
        "L6.9,15.88 L10.17,14.95 L11.39,14.01 L11.86,13.08 L12.05,12.14 L12.05,11.2 L12.05,10.27 " +
        "L12.05,9.33 L12.05,8.4 L12.05,7.46 L12.05,6.52 L12.05,5.59 L12.23,4.65 L12.8,3.72 L14.2,2.78 Z"

private val TILE_DRAWABLE_XML = """
    <?xml version="1.0" encoding="utf-8"?>
    <vector android:height="24.0dip" android:width="24.0dip" android:viewportWidth="24.0" android:viewportHeight="24.0"
      xmlns:android="http://schemas.android.com/apk/res/android">
        <path android:fillColor="#ffffffff" android:pathData="$TILE_SVG_PATH" />
    </vector>
""".trimIndent() + "\n"

@Suppress("unused")
val quickSettingsTilePatch = patch(
    name = "Quick Settings tile",
    description = "Connect or disconnect from Android Quick Settings. Add the JumpJump MOD tile from the tile editor.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Add res/drawable/ic_xvpn_tile.xml
        val iconFile = resourceFile("res/drawable/ic_xvpn_tile.xml", copy = false)
        iconFile.parentFile?.mkdirs()
        iconFile.writeText(TILE_DRAWABLE_XML, Charsets.UTF_8)

        // 2. Register QuickTileService in AndroidManifest.xml
        document("AndroidManifest.xml").use { doc ->
            val app = doc.documentElement.getElementsByTagName("application").item(0) as Element
            val services = app.getElementsByTagName("service")
            var exists = false
            for (i in 0 until services.length) {
                val el = services.item(i) as Element
                if (el.getAttribute("android:name") == TILE_SERVICE_FQN) {
                    exists = true
                    break
                }
            }
            if (!exists) {
                val serviceEl = doc.createElement("service")
                serviceEl.setAttribute("android:name", TILE_SERVICE_FQN)
                serviceEl.setAttribute("android:label", "JumpJump MOD")
                serviceEl.setAttribute("android:icon", "@drawable/ic_xvpn_tile")
                serviceEl.setAttribute("android:permission", "android.permission.BIND_QUICK_SETTINGS_TILE")
                serviceEl.setAttribute("android:exported", "true")

                val filterEl = doc.createElement("intent-filter")
                val actionEl = doc.createElement("action")
                actionEl.setAttribute("android:name", "android.service.quicksettings.action.QS_TILE")
                filterEl.appendChild(actionEl)
                serviceEl.appendChild(filterEl)
                app.appendChild(serviceEl)
            }
        }

        // 3. Hook V2RayVpnService lifecycle to record authoritative cross-process own-VPN state and capture from_qs extra
        val v2Class = mutableClassDefBy(V2RAY_SERVICE)
        val onStartCommand = v2Class.methods.firstOrNull {
            it.name == "onStartCommand" &&
                it.parameterTypes == listOf("Landroid/content/Intent;", "I", "I")
        } ?: error("V2RayVpnService.onStartCommand not found")
        onStartCommand.addInstructions(
            0,
            "invoke-static {p0, p1}, $STATE_BRIDGE->onServiceStart(Landroid/content/Context;Landroid/content/Intent;)V"
        )
        v2Class.methods.firstOrNull {
            it.name == "onDestroy" && it.parameterTypes.isEmpty()
        }?.addInstructions(
            0,
            "invoke-static {p0}, $STATE_BRIDGE->onServiceStopped(Landroid/content/Context;)V"
        ) ?: error("V2RayVpnService.onDestroy not found")
        v2Class.methods.firstOrNull {
            it.name == "onRevoke" && it.parameterTypes.isEmpty()
        }?.addInstructions(
            0,
            "invoke-static {p0}, $STATE_BRIDGE->onServiceStopped(Landroid/content/Context;)V"
        ) ?: error("V2RayVpnService.onRevoke not found")

        // 4. Guard heartbeat timeout (h.b0 in 3.6.5, h.h0 in 3.6.6) when running headless from QS tile
        val hClass = mutableClassDefBy(VPN_HELPER_H)
        hClass.methods.firstOrNull {
            it.returnType == "V" && it.parameterTypes == listOf(XVPN_STATE_ENUM)
        }?.addInstructions(
            0,
            "invoke-static {p1}, $STATE_BRIDGE->onVpnStateChanged(Ljava/lang/Enum;)V"
        ) ?: error("State setter (xvpn_core/f)V not found in vpn/service/h")
        val connectSuccessMethod = hClass.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any {
                    it.stringRefValue() == "connectFinished success"
                } == true
        }?.name ?: error("Connect-success method not found in vpn/service/h")

        var heartbeatPatched = false
        for (method in hClass.methods) {
            val impl = method.implementation ?: continue
            val insns = impl.instructions.toList()
            val strs = insns.mapNotNull { it.stringRefValue() }
            if ("not app reply" !in strs || "current heart package:" !in strs) continue

            val counterField = insns.firstNotNullOfOrNull { insn ->
                val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference
                if (insn.opcode == Opcode.SGET && fr?.definingClass == VPN_HELPER_H && fr.type == "I") {
                    fr.name
                } else {
                    null
                }
            } ?: error("Heartbeat counter int field not found in vpn/service/h.${method.name}")

            // Insert at index 0 so no existing branch (e.g., if-eqz h.p -> :cond_0) skips over the guard.
            method.addInstructions(
                0,
                """
                    invoke-static {}, $STATE_BRIDGE->isQsMode()Z
                    move-result v0
                    if-eqz v0, :cond_qs_alive
                    const/4 v0, 0x0
                    sput v0, $VPN_HELPER_H->$counterField:I
                    return-void
                    :cond_qs_alive
                    nop
                """
            )
            heartbeatPatched = true
            break
        }
        check(heartbeatPatched) { "Failed to patch heartbeat guard in vpn/service/h" }

        // 5. Patch h$b.connectFinished: bypass mainProcessIsRunning disconnect & trigger connect-success directly in qsMode
        val hbClass = mutableClassDefBy(VPN_HELPER_HB)
        val connectFinished = hbClass.methods.firstOrNull {
            it.name == "connectFinished" &&
                it.parameterTypes == listOf("Ljava/lang/String;", "Z", "Ljava/lang/String;")
        } ?: error("h\$b.connectFinished not found")

        val impl = connectFinished.implementation ?: error("h\$b.connectFinished has no implementation")
        val insns = impl.instructions.toList()

        // 5a. Find NODEMEASURESUCCESS block first (higher index so earlier edit stays valid)
        val nmIdx = insns.indexOfFirst {
            val fr = (it as? ReferenceInstruction)?.reference as? FieldReference
            it.opcode == Opcode.SGET_OBJECT && fr?.name == "NODEMEASURESUCCESS"
        }
        check(nmIdx >= 0) { "NODEMEASURESUCCESS not found in h\$b.connectFinished" }
        val fCallIdx = (nmIdx + 1..minOf(nmIdx + 4, insns.lastIndex)).firstOrNull {
            val mr = insns[it].methodRef()
            mr?.definingClass == VPN_HELPER_H &&
                mr.returnType == "V" &&
                mr.parameterTypes == listOf(VPN_HELPER_H, XVPN_STATE_ENUM)
        } ?: error("State dispatch call after NODEMEASURESUCCESS not found")
        val fCall = insns[fCallIdx] as FiveRegisterInstruction
        val hObjReg = fCall.registerC
        val tmpReg = (insns[nmIdx] as OneRegisterInstruction).registerA

        val afterNmTarget = insns.getOrNull(fCallIdx + 1)
            ?: error("Instruction after NODEMEASURESUCCESS dispatch missing")

        connectFinished.addInstructions(
            nmIdx,
            """
                invoke-static {}, $STATE_BRIDGE->isQsMode()Z
                move-result v$tmpReg
                if-eqz v$tmpReg, :cond_qs_ui
                invoke-virtual {v$hObjReg}, $VPN_HELPER_H->$connectSuccessMethod()V
                goto :cond_qs_done
                :cond_qs_ui
                nop
            """,
            ExternalLabel("cond_qs_done", afterNmTarget),
        )

        // 5b. Bypass mainProcessIsRunning disconnect branch
        val mpStrIdx = insns.indexOfFirst { it.stringRefValue() == "mainProcessIsRunning disconnect" }
        check(mpStrIdx >= 0) { "mainProcessIsRunning disconnect string not found in h\$b.connectFinished" }
        val ifIdx = (mpStrIdx - 1 downTo maxOf(0, mpStrIdx - 4)).firstOrNull {
            val op = insns[it].opcode
            op == Opcode.IF_EQZ || op == Opcode.IF_NEZ
        } ?: error("Branch guarding mainProcessIsRunning disconnect not found")

        val branchInsn = insns[ifIdx] as OffsetInstruction
        // Resolve code-unit offset to instruction index.
        val codeUnits = IntArray(insns.size + 1)
        for (i in insns.indices) {
            codeUnits[i + 1] = codeUnits[i] + insns[i].codeUnits
        }
        val targetUnit = codeUnits[ifIdx] + branchInsn.codeOffset
        val targetIdx = codeUnits.indexOfFirst { it == targetUnit }
        check(targetIdx in insns.indices) { "Could not resolve target for mainProcessIsRunning branch" }

        connectFinished.addInstructions(
            ifIdx,
            "goto :cond_skip_mp_disconnect",
            ExternalLabel("cond_skip_mp_disconnect", insns[targetIdx]),
        )
        connectFinished.removeInstruction(ifIdx + 1)
        recordFeature("tile")
    }
}
