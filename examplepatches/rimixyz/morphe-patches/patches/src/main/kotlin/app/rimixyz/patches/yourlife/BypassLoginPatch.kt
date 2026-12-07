package app.rimixyz.patches.yourlife

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_YOURLIFE
import app.rimixyz.patches.shared.verifyTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val MAIN_ACTIVITY = "Lcom/holandastudios/yourlife/MainActivity;"
private const val LOGIN_ACTIVITY = "Lcom/holandastudios/yourlife/LoginActivity;"
private const val FIREBASE_AUTH = "Lcom/google/firebase/auth/FirebaseAuth;"

// registerCount=5: v0..v2 locais, p0=this (v3), p1=bundle (v4).
// Qualquer entrada no LoginActivity (redirect do Main, botão "login" da
// intro via `yourlife/k`, etc.) volta direto para a MainActivity. O seed
// de playerRegistered=true é só reforço: no fluxo normal quem grava o nome
// (e o próprio registered) é o IntroduceActivity, antes do login — este
// patch NÃO pula o Introduce.
private const val LOGIN_BOUNCE_TO_MAIN = """
    invoke-super {p0, p1}, Landroidx/fragment/app/w;->onCreate(Landroid/os/Bundle;)V
    const-string v0, "gameSystem"
    const/4 v1, 0x0
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
    move-result-object v0
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
    move-result-object v0
    const-string v1, "playerRegistered"
    const/4 v2, 0x1
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
    invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
    new-instance v0, Landroid/content/Intent;
    const-class v1, $MAIN_ACTIVITY
    invoke-direct {v0, p0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
    invoke-virtual {p0, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
    return-void
"""

/**
 * Remove a barreira de login do YourLife v1.1.3.
 *
 * Fluxo real (confirmado no base.apk): a SplashScreenActivity sempre
 * abre a MainActivity (`g()`), e é o `MainActivity.onCreate` que decide —
 * `w = prefs("gameSystem").getBoolean("playerRegistered")`; se `!w`, abre o
 * IntroduceActivity; senão lê o usuário corrente do Firebase
 * (`FirebaseAuth.getInstance().f`, campo ofuscado do SDK) e, se nulo, abre o
 * LoginActivity. O LoginActivity é conta (e-mail/Google via Firebase) +
 * criação de personagem (nome/gênero/avatar/traço/desejo).
 *
 * O patch neutraliza só a condição do Firebase no próprio onCreate,
 * ancorando na instrução do `const-class` de destino (mesmo idioma de
 * newstarsoccer/InGameEconomyPatch):
 * o `iget-object` do usuário do Firebase vira `const/4 1` (o `if-nez`
 * seguinte sempre toma o ramo "logado" — usado só como booleano nesse
 * ponto; o registrador é sobrescrito logo depois).
 * E troca o corpo do `LoginActivity.onCreate` por um bounce para a
 * MainActivity (reforçando `playerRegistered=true` nas prefs), cobrindo
 * quem entra no login por outros caminhos (ex.: botão da intro) sem loop:
 * com o gate do Firebase forçado, a Main não devolve.
 *
 * Deliberadamente NÃO força o ramo `!playerRegistered`: quem cria o
 * personagem é o IntroduceActivity (nome/gênero/avatar/traço gravados nas
 * prefs pelo handler `yourlife/k` ao confirmar) — pular esse ramo (versão
 * anterior do patch) deixava o personagem sem nome e sem como editar.
 *
 * Limites conhecidos:
 * - sem conta Firebase, cloud save/ranking/efeitos pendentes por UID
 *   (`users/{uid}`, PendingOwnership) não resolvem — o app já trata esses
 *   caminhos com guardas de nulo na maior parte (confirmado em
 *   MainActivity/Y5/k0), mas ranking/recompensas por conta ficam fora;
 * - no primeiro uso, a criação de personagem é pulada: valem os defaults
 *   do save local (nome/gênero/avatar/traço vazios ou padrão do prefs);
 * - nenhum dado de conta é fabricado: não criamos usuário Firebase nem
 *   chamamos signInAnonymously (a config do projeto pode recusar anônimo).
 *
 * Sem PairIP nesta build. Evidência: corpos de SplashScreenActivity
 * (onCreate/g/h), MainActivity.onCreate (gate em 0x082f–0x08ee),
 * LoginActivity.onCreate/j/g e traces de referências ao LoginActivity
 * sobre o base.apk exato v1.1.3 (REA/JADX + dexdump).
 */
@Suppress("unused")
val bypassLoginInYourLifePatch = patch(
    name = "Remove login",
    description = "Skips the account sign-in gate so the game opens without a Firebase account (intro and character creation entry are bypassed too; cloud save by account will not resolve).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOURLIFE)

    execute {
        verifyTarget(COMPATIBILITY_YOURLIFE)

        MainOnCreateFingerprint.method.forceLoggedInGate()
        LoginOnCreateFingerprint.method.replaceBody(
            registerCount = 5,
            smali = LOGIN_BOUNCE_TO_MAIN.trimIndent(),
        )
    }
}

private fun MutableMethod.forceLoggedInGate() {
    // Usuário do Firebase -> 1 (o ramo !playerRegistered NÃO é tocado:
    // ele abre o IntroduceActivity, que cria o personagem — nome incluso):
    // procura o const-class do LoginActivity
    //    (alvo do ramo sem usuário) e volta até o iget do campo `f`.
    val loginIdx = instructions.indexOfFirst { ins ->
        ins.opcode == Opcode.CONST_CLASS &&
            ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type ==
            LOGIN_ACTIVITY
    }
    check(loginIdx >= 0) { "YourLife: LoginActivity não encontrado no MainActivity.onCreate" }

    val userIgetIdx = (loginIdx - 1 downTo maxOf(0, loginIdx - 8)).firstOrNull { idx ->
        val ins = instructions[idx]
        ins.opcode == Opcode.IGET_OBJECT &&
            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                it.definingClass == FIREBASE_AUTH && it.name == "f"
            } == true
    } ?: error("YourLife: iget do usuário Firebase não encontrado no gate")

    val userReg = (instructions[userIgetIdx] as OneRegisterInstruction).registerA
    replaceInstruction(userIgetIdx, "const/4 v$userReg, 0x1")
}

/**
 * Substitui o corpo inteiro do método por [smali] com [registerCount]
 * explícito (mesmo padrão de `replaceBody` em thedaycouple/daylio). O NOP
 * temporário só existe para o ImmutableMethod nascer com implementação; é
 * removido depois que o smali é inserido.
 */
private fun MutableMethod.replaceBody(registerCount: Int, smali: String) {
    val clazz = mutableClassDefBy(definingClass)
    val replacement = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            listOf(ImmutableInstruction10x(Opcode.NOP)),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    replacement.addInstructions(0, smali)
    replacement.removeInstruction(replacement.instructions.lastIndex)
    check(clazz.methods.remove(this)) {
        "YourLife: falha ao substituir corpo de $definingClass->$name"
    }
    clazz.methods.add(replacement)
}
