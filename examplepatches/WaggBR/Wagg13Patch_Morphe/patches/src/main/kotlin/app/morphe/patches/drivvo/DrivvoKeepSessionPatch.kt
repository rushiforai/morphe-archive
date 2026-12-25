package app.morphe.patches.drivvo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ============================================================================
// O re-login automático (z52.B, chamado pelo sync quando o token em memória
// expira) desloga o usuário localmente ao receber HTTP 401 do servidor:
//   ge2.m(context, "FezLogin", false)
// Com a conta revogada/banida no servidor, isso derruba a sessão a cada sync
// e força a tela de login (confirmado no Moto G6 Play em 2026-12-22: um único
// fluxo TLS ao api.drivvo.com, FezLogin true->false, nenhum sync em seguida).
//
// Este patch troca só essa escrita por nop: a conta continua salva no
// dispositivo (FezLogin=true, banco local intacto) e o app abre/usável
// offline como antes; as tentativas de sync seguem falhando no servidor, sem
// apagar prefs nem dados. O logout manual (z52.K -> c0, que limpa tudo) NÃO é
// afetado — continua sendo a forma de trocar de conta no aparelho.
// ============================================================================

/** `z52.B(Context)WsToken`: re-login automático a partir das credenciais salvas. */
private object TokenRefreshFingerprint : Fingerprint(
    definingClass = "Lz52;",
    name = "B",
    returnType = "Lbr/com/ctncardoso/ctncar/ws/model/models/WsToken;",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val drivvoKeepSessionPatch = bytecodePatch(
    name = "Keep account BAN on device ",
    description = "Prevents the server from disconnecting you if your account is banned, by keeping your local account on the device in offline mode.",
    default = true,
) {
    compatibleWith(DrivvoCompatibility.DRIVVO)

    // Integração/assinatura: sem os ocultos o APK reassinado morre na abertura
    // (ver DrivvoDisablePairipPatch.kt / DrivvoSpoofSignaturePatch.kt).
    dependsOn(drivvoSpoofSignaturePatch, drivvoDisablePairipPatch)

    execute {
        TokenRefreshFingerprint.method.apply {
            val impl = implementation ?: throw PatchException("z52.B() sem implementação")
            var replaced = 0
            for (index in impl.instructions.indices) {
                val instruction = impl.instructions[index]
                if (
                    instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.toString() ==
                    "Lge2;->m(Landroid/content/Context;Ljava/lang/String;Z)V"
                ) {
                    // Confirma que é a escrita do FezLogin (única do método).
                    val keyIndex = impl.instructions.subList(0, index).indexOfLast {
                        it.opcode == Opcode.CONST_STRING &&
                            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "FezLogin"
                    }
                    if (keyIndex < 0) {
                        throw PatchException("Chave FezLogin não encontrada antes do ge2.m em z52.B()")
                    }
                    replaceInstruction(index, "nop")
                    replaced++
                }
            }
            if (replaced != 1) throw PatchException("Esperada 1 escrita de FezLogin em z52.B(), foram $replaced")
        }
    }
}
