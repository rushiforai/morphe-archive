package app.template.patches.attapoll

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val vpnReporting = patch(
    name = "AttaPoll local VPN detection",
    description = "Changes local VPN status checks in AttaPoll and AppsFlyer for AttaPoll 6.6.3. Server-side checks may still apply.\n\nUse Morphe patches. Doesn't work alone. Google sign-in won't work, tried microgre - didnt work; use email sign-in instead",
    default = true
) {
    compatibleWith(Compatibility(name = "AttaPoll", packageName = "com.requapp.requ",
        apkFileType = ApkFileType.APKM, appIconColor = 0xDD2634,
        targets = listOf(AppTarget(version = "6.6.3", minSdk = 32))))
    execute {
        val method = Fingerprint(definingClass = "Lsw6;", name = "n", returnType = "Ljava/util/List;",
            parameters = listOf("Landroid/content/Context;")).method
        val instructions = method.implementation!!.instructions.toList()
        val keys = listOf("Network=Vpn", "Network=TunInterface", "Network=AnyVpnTransport")
        val changes = keys.map { key ->
            val matches = instructions.indices.filter { i ->
                ((instructions[i] as? ReferenceInstruction)?.reference as? StringReference)?.string == key
            }
            check(matches.size == 1) { "Expected one $key flag, found ${matches.size}" }
            val start = matches.single()
            val pairIndex = (start + 1 until minOf(start + 5, instructions.size)).firstOrNull { i ->
                instructions[i].opcode == Opcode.INVOKE_DIRECT &&
                    (instructions[i] as? ReferenceInstruction)?.reference.toString() ==
                    "Lkotlin/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V"
            } ?: error("Pair constructor not found for $key")
            val call = instructions[pairIndex] as FiveRegisterInstruction
            check(call.registerCount == 3)
            pairIndex to call.registerE
        }
        check(changes.map { it.first }.toSet().size == keys.size)
        changes.sortedByDescending { it.first }.forEach { (index, register) ->
            method.addInstructions(index, "sget-object v$register, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;")
        }
        listOf("AFi1pSDK", "AFi1qSDK", "AFi1tSDK").forEach { cls ->
            val check = Fingerprint(definingClass = "Lcom/appsflyer/internal/$cls;", name = "getMediationNetwork", returnType = "Z", parameters = emptyList()).method
            check.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}
