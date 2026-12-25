package app.morphe.patches.fakegps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

// IDs fixos do 5.9.0 (versionCode 98). Conferidos em res/values/public.xml do APK:
//   nav_gopro     = 0x7f0901aa  ("Versão Pro" no menu lateral, drawer_activity_main.xml)
//   action_go_pro = 0x7f090047  ("Versão Pro" no menu de overflow, menu_activity_main.xml)
// O app não lê esses itens por findItem() em nenhum ponto (só compara o id no clique), então
// removê-los do XML é seguro e some com o pedido de compra que continuava visível.
private const val NAV_GOPRO_ID = 0x7f0901aa
private const val ACTION_GOPRO_ID = 0x7f090047

private val fakeGpsHideProEntriesPatch = resourcePatch {
    compatibleWith(FAKEGPS_COMPATIBILITY)

    execute {
        fun hideMenuItem(path: String, name: String, id: Int) {
            document(path).use { doc ->
                val items = doc.getElementsByTagName("item")
                val present = mutableListOf<String>()
                var found = false
                for (i in items.length - 1 downTo 0) {
                    val item = items.item(i) as? Element ?: continue
                    val idAttr = item.getAttribute("android:id")
                    present.add(idAttr)
                    val matches = idAttr.endsWith(name) ||
                        idAttr == "@0x${id.toString(16)}" ||
                        idAttr == "0x${id.toString(16)}" ||
                        idAttr == id.toString()
                    if (matches) {
                        item.parentNode?.removeChild(item)
                        found = true
                    }
                }
                check(found) {
                    "Fake GPS: menu item '$name' (0x${id.toString(16)}) não encontrado em $path. " +
                        "Ids presentes: $present"
                }
            }
        }

        hideMenuItem("res/menu/drawer_activity_main.xml", "nav_gopro", NAV_GOPRO_ID)
        hideMenuItem("res/menu/menu_activity_main.xml", "action_go_pro", ACTION_GOPRO_ID)
    }
}

// Só insere instruções (nunca apaga) e só usa registradores v0..v15 (operandos de 4 bits).
@Suppress("unused")
val fakeGpsUnlockProPatch = bytecodePatch(
    name = "Fake GPS Unlock Pro",
    description = "Unlocks all Pro features (marker import/export, address lookup, draggable marker) " +
        "and removes the Pro upgrade prompts.",
    default = true,
) {
    compatibleWith(FAKEGPS_COMPATIBILITY)
    dependsOn(fakeGpsHideProEntriesPatch)

    execute {
        val sync = ProSyncFingerprint.method

        // Campo estático "é Pro" (MainActivity.I em 5.9.0), descoberto pelo sput-boolean que o
        // próprio fb0.e() usa, em vez de fixar o nome ofuscado.
        val proField = sync.instructions
            .mapNotNull { it.getReference<FieldReference>() }
            .firstOrNull { it.definingClass == FAKEGPS_MAIN_ACTIVITY && it.type == "Z" }
            ?: throw PatchException(
                "Fake GPS: campo estático 'é Pro' não encontrado em MainActivity. " +
                    "Versão do app diferente de 5.9.0?",
            )

        // 1. Getter da preferência sempre true (cobre s5.n() e seus chamadores).
        ProPrefGetterFingerprint.method.addInstructions(0, RETURN_TRUE)

        // 2. O callback da consulta de compras não desfaz mais o Pro.
        sync.addInstructions(0, "return-void")

        // 3. fb0.d() roda em todo MainActivity.onResume: em vez de consultar o Google Play,
        // só marca o campo em memória como Pro (v0 é local: o método tem 20 registradores).
        BillingQueryFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, ${proField.definingClass}->${proField.name}:Z
                return-void
            """,
        )

        // 4. FakeGPSServiceV2 lê a preferência direto: força true no valor lido, logo antes de
        // ele ser guardado no campo do serviço (iput-boolean depois do getBoolean).
        val onCreate = ServiceV2OnCreateFingerprint.method
        val instructions = onCreate.instructions
        val getBooleanIndex = instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                it.getReference<MethodReference>()?.name == "getBoolean"
        }
        if (getBooleanIndex < 0) throw PatchException("Fake GPS: getBoolean não encontrado em FakeGPSServiceV2.onCreate.")
        val putIndex = (getBooleanIndex + 1 until instructions.size).firstOrNull {
            instructions[it].opcode == Opcode.IPUT_BOOLEAN
        } ?: throw PatchException("Fake GPS: iput-boolean não encontrado após getBoolean em FakeGPSServiceV2.onCreate.")
        val register = (instructions[putIndex] as TwoRegisterInstruction).registerA
        if (register > 15) throw PatchException("Fake GPS: registrador v$register não cabe em const/4.")
        onCreate.addInstructions(putIndex, "const/4 v$register, 0x1")
    }
}
