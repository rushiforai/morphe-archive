/*
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Port (Wagg13Patch_Morphe, morphe-patcher 1.14.1): patch{} do 2.x vira
 * bytecodePatch{}; resto idêntico ao original. Fonte:
 */
package app.morphe.patches.devcheck.misc.pairip

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.pairip.removePairipVirtualizationPatch
import app.morphe.patches.shared.misc.pairip.replaceVirtualizedBody
import app.morphe.patches.shared.misc.smali.assembleDex
import app.morphe.util.inputStreamFromBundledResource
import java.io.ByteArrayInputStream
import java.util.function.Supplier

private const val RESTORED_CLASS = "LDevCheckRestored;"

private val RESTORED_SOURCES = listOf(
    "DevCheckRestored.smali",
    "DevCheckRestored\$BluetoothMessage.smali",
    "DevCheckRestored\$HardwareReload.smali",
)

private val resourceRead = Regex("""sget ([vp]\d+), Lstub/(String|Id|Color|Attr)Res;->(\w+):I""")

private lateinit var restoredSmali: List<String>

private lateinit var virtualizedMethods: Map<MutableMethod, String>

private val resolveRestoredMethodsPatch = bytecodePatch {
    execute {
        val (stubs, methods, flags) = resolveRestoredMethodBindings()
        val signalRow677 = flags and RESTORED_FLAG_SIGNAL_ROW_677 != 0
        val noHardwareReceiver = flags and RESTORED_FLAG_NO_HARDWARE_RECEIVER != 0
        val boot677 = flags and RESTORED_FLAG_BOOT_677 != 0
        val replacements = stubs.entries.sortedByDescending { it.key.length }
        restoredSmali = RESTORED_SOURCES.map { name ->
            val template = inputStreamFromBundledResource("devcheck/restored", name)!!.use {
                it.readBytes().decodeToString()
            }
            var smali = replacements
                .fold(template) { smali, (stub, real) -> smali.replace(stub, real) }
                .replace(resourceRead) { read ->
                    val type = ResourceType.fromValue(read.groupValues[2].lowercase())
                    "const ${read.groupValues[1]}, ${resourceId(type, read.groupValues[3])}"
                }
            if (signalRow677) {
                // 6.77: signal row virou (String x5, I x3). A construção em
                // hardwareReceive passa a montar v1..v9 = this, s1..s5, i1, 0, type
                // (s5="", i2=0 novos) e ganha 2 registradores locais.
                smali = Regex("""(\.method public static hardwareReceive\([^\n]*\n\s*\.registers )11""")
                    .replace(smali) { it.groupValues[1] + "13" }
                smali = Regex(
                    """invoke-direct/range \{v1 \.\. v7\}, (\S+);<init>\(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II\)V""",
                ).replace(smali) { m ->
                    val cls = m.groupValues[1]
                    "move v9, v7\n" +
                        "    move v7, v6\n" +
                        "    const-string v6, \"\"\n" +
                        "    const/4 v8, 0x0\n" +
                        "    invoke-direct/range {v1 .. v9}, $cls;-><init>" +
                        "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;III)V"
                }
            }
            if (noHardwareReceiver && name == "DevCheckRestored.smali") {
                // 6.77: sem receiver de hardware no formato antigo (scan via sd1/z8
                // não virtualizado) — o corpo restaurado vira no-op e nunca é ligado
                // a um stub (hardwareReceive fora de virtualizedMethods).
                smali = Regex("""(?s)(\.method public static hardwareReceive\([^\n]*\n\s*\.registers \d+\n).*?(\.end method)""")
                    .replace(smali) { it.groupValues[1] + "    return-void\n" + it.groupValues[2] }
            }
            if (noHardwareReceiver && name.contains("HardwareReload")) {
                smali = Regex("""(?s)(\.method public run\(\)V\n\s*\.registers \d+\n).*?(\.end method)""")
                    .replace(smali) { it.groupValues[1] + "    return-void\n" + it.groupValues[2] }
            }
            if (boot677) {
                // 6.77: startBatteryMonitor não existe; c(Context) (ligado como
                // startMonitorWindows) cobre a bateria. As chamadas viram nop.
                smali = Regex("""invoke-static \{p1\}, \S+;->startBatteryMonitor\(Landroid/content/Context;\)V""")
                    .replace(smali, "nop")
            }
            check("Lstub/" !in smali) { "Unresolved stub reference in $name" }
            smali
        }
        virtualizedMethods = methods
    }
}

internal val restoreVirtualizedMethodsPatch = bytecodePatch {
    dependsOn(removePairipVirtualizationPatch, resolveRestoredMethodsPatch)

    extendWith(Supplier { ByteArrayInputStream(assembleDex(restoredSmali)) })

    execute {
        virtualizedMethods.forEach { (method, restoredName) ->
            val parameters = method.definingClass + method.parameterTypes.joinToString("")
            val call = "invoke-static/range {p0 .. p${method.parameterTypes.size}}, " +
                "$RESTORED_CLASS->$restoredName($parameters)${method.returnType}"
            val returnSmali = if (method.returnType == "V") "return-void" else "move-result-object v0\nreturn-object v0"
            method.replaceVirtualizedBody("$call\n$returnSmali")
        }
    }
}
