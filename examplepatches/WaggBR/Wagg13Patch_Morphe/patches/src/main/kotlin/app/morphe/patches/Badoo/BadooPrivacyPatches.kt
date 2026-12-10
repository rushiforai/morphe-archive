/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.badoo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

// b.zql.b(from, to): monta d3 (ClientChatIsWriting) e envia lif.v2 (SERVER_CHAT_IS_WRITING).
// O método já tem um ramo que devolve o Completable vazio b.wm9.a (quando o recurso está
// indisponível): são as 3 últimas instruções (sget-object, getClass, return-object). Um goto
// no início leva até ele: nada é enviado e o chamador recebe um Completable concluído.
// O indicador que o outro lado mostra para você (lif.u2, b.zql.a) continua funcionando.
@Suppress("unused")
val badooHideTypingPatch = bytecodePatch(
    name = "Hide typing indicator",
    description = "Stops sending the \"is typing\" notification, so the other person never sees you typing.",
    default = false,
) {
    compatibleWith(BADOO_COMPATIBILITY)

    execute {
        SendTypingFingerprint.method.apply {
            val last = instructions.size - 1
            if (getInstruction(last).opcode != Opcode.RETURN_OBJECT ||
                getInstruction(last - 2).opcode != Opcode.SGET_OBJECT
            ) {
                throw PatchException("Unexpected shape of the typing sender; the no-op block was not found")
            }
            addInstructionsWithLabels(
                0,
                "goto :noop",
                ExternalLabel("noop", getInstruction(last - 2)),
            )
        }
    }
}

// Localização: o app pede FINE e COARSE juntos (b.ik3 FOREGROUND_LOCATION) e aceita qualquer um
// (b.grs, b.ujv, b.rz70 testam COARSE || FINE). Sem FINE declarado o Android só oferece a
// localização aproximada, o que basta para "a X km de você".
// GET_ACCOUNTS: só alimenta o autocompletar de e-mail (EmailAutoCompleteEditText, dentro de
// try); sem a permissão getAccounts() volta vazio. READ_PHONE_STATE/NUMBERS ficam: o fluxo de
// cadastro por telefone usa TelephonyManager e sem elas pode lançar SecurityException.
@Suppress("unused")
val badooMinimalPermissionsPatch = resourcePatch(
    name = "Minimal permissions",
    description = "Removes precise location and device account list access: the app gets approximate location only and no longer suggests e-mails from your accounts.",
    default = false,
) {
    compatibleWith(BADOO_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { document ->
            document.removePermissions { name ->
                name == "android.permission.ACCESS_FINE_LOCATION" ||
                    name == "android.permission.GET_ACCOUNTS"
            }
        }
    }
}

// b.bso.b / b.bso.c montam o ChatMessageRead (com.badoo.mobile.model.i3) e enviam
// SERVER_CHAT_MESSAGE_READ. Ambos devolvem new bn9(e500) e o chamador só espera o Completable
// terminar. O patch devolve bn9(e500.i(Boolean.TRUE)) (Single.just já concluído) antes de montar
// a mensagem; v0..v2 são locais livres nos dois métodos (.registers 8 e 7).
// Efeito colateral: o servidor não zera o "não lido" daquela conversa, então o contador e a
// marcação de não lida continuam em outros aparelhos até você responder.
@Suppress("unused")
val badooHideReadReceiptsPatch = bytecodePatch(
    name = "Hide read receipts",
    description = "Stops telling the other person you read their message. The conversation stays unread on the server.",
    default = false,
) {
    compatibleWith(BADOO_COMPATIBILITY)

    execute {
        val completedCompletable = """
            sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-static { v0 }, Lb/e500;->i(Ljava/lang/Object;)Lb/e800;
            move-result-object v0
            new-instance v1, Lb/bn9;
            invoke-direct { v1, v0 }, Lb/bn9;-><init>(Lb/e500;)V
            return-object v1
        """
        SendReadReceiptByTimeFingerprint.method.addInstructions(0, completedCompletable)
        SendReadReceiptByMessageFingerprint.method.addInstructions(0, completedCompletable)
    }
}
