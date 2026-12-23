package sofabaton.account

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import sofabaton.shared.uniqueSite

private const val WELCOME = "Lwww/romateck/com/u1/WelcomeActivity;"
private const val REFRESH = "Lo0OO0O0;"
private const val NET = "Lwww/romateck/com/x/ui/activity/net/"
private const val HUB = "${NET}NetHubActivity;"
private const val HELPER = "Lwww/thl/com/utils/DataHelper;"
private const val GET_STRING = "$HELPER->getStringSF(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;"
private const val SET_STRING = "$HELPER->setStringSF(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V"
private const val SET_INT = "$HELPER->setIntergerSF(Landroid/content/Context;Ljava/lang/String;I)V"
private const val INTENT = "Landroid/content/Intent;"

/** Compile-time port of legacy 09, 15 and 16. No runtime switch: the seed only fills empty
 * preferences, a real login overwrites it, and the refresh success path stays stock. */
internal fun applyAccountFree() {
    method(WELCOME, "initData(Landroid/os/Bundle;)V").seedLocalSession()
    method(REFRESH, "error(I)V").continueSetupOffline()
    friendlyCloudSkipStrings()
}

private fun method(owner: String, signature: String): MutableMethod =
    mutableClassDefBy(owner).methods.filter {
        "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == signature &&
            it.implementation != null
    }.uniqueSite("$owner->$signature")

private fun MutableMethod.expect(condition: Boolean, expected: String) {
    if (!condition) throw PatchException("Account: $this: expected $expected")
}

/** Seed account preferences once, only when unset, so the startup gate in this method routes
 * to the product chooser instead of the login screen. v0/v1 are dead at entry and the stock
 * body clobbers p1 itself, so no live range changes. */
internal fun MutableMethod.seedLocalSession() {
    val body = implementation!!
    expect(body.registerCount == 6 && instructions.size > 1 &&
        instructions[0].location.labels.isEmpty() &&
        instructions[0].opcode == Opcode.CONST_STRING &&
        (instructions[0] as? OneRegisterInstruction)?.registerA == body.registerCount - 1 &&
        (instructions[0] as? ReferenceInstruction)?.reference.toString() ==
            "Altas WelcomeActivity initData ",
        "WelcomeActivity.initData entry: six registers, no inbound labels, stock log string")
    addInstructions(0, """
        const-string v0, "esp_email"
        invoke-static {p0, v0}, $GET_STRING
        move-result-object v1
        invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
        move-result v1
        if-eqz v1, :seeded
        const-string v1, "owner@x2.local"
        invoke-static {p0, v0, v1}, $SET_STRING
        const-string v0, "esp_userid"
        const-string v1, "x2-local-owner"
        invoke-static {p0, v0, v1}, $SET_STRING
        :seeded
    """)
}

private class Arm(val cast: String, val state: String, val switchTarget: Boolean, val code: String)

/** Both failing token-refresh arms navigate to the hub exactly like the stock success path,
 * including its per-activity state field and the re-setup marker. */
private val arms = listOf(
    Arm("${NET}SetupHubTwoActivity;", "${NET}SetupHubTwoActivity;->OooO0Oo:I", false, """
        const-class v0, $HUB
        invoke-static {p0}, Ls00;->OooO0OO(Landroid/app/Activity;)Ls00;
        move-result-object v1
        iput-object v0, v1, Ls00;->OooO0OO:Ljava/lang/Class;
        invoke-virtual {v1}, Ls00;->OooO0O0()V
        return-void
    """),
    Arm("${NET}NetTipActivity;", "${NET}NetTipActivity;->OooO0OO:I", true, """
        const-class v0, $HUB
        invoke-static {p0}, Ls00;->OooO0OO(Landroid/app/Activity;)Ls00;
        move-result-object v1
        const/16 v2, 0x3e9
        iput v2, v1, Ls00;->OooO0o0:I
        iput-object v0, v1, Ls00;->OooO0OO:Ljava/lang/Class;
        invoke-virtual {v1}, Ls00;->OooO0O0()V
        return-void
    """),
)

/** The stock error arm: wipe the session and force re-login through a rainmaker:// intent. */
private val wipe = listOf(
    Opcode.INVOKE_STATIC to SET_STRING,
    Opcode.INVOKE_STATIC to SET_STRING,
    Opcode.INVOKE_STATIC to SET_STRING,
    Opcode.INVOKE_STATIC to SET_STRING,
    Opcode.INVOKE_STATIC to SET_STRING,
    Opcode.INVOKE_STATIC to SET_STRING,
    Opcode.INVOKE_STATIC to SET_INT,
    Opcode.NEW_INSTANCE to INTENT,
    Opcode.INVOKE_DIRECT to "$INTENT-><init>()V",
    Opcode.INVOKE_VIRTUAL to "$INTENT->setAction(Ljava/lang/String;)Landroid/content/Intent;",
    Opcode.INVOKE_STATIC to "Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;",
    Opcode.MOVE_RESULT_OBJECT to "",
    Opcode.INVOKE_VIRTUAL to "$INTENT->setData(Landroid/net/Uri;)Landroid/content/Intent;",
    Opcode.INVOKE_VIRTUAL to "Landroid/content/Context;->startActivity(Landroid/content/Intent;)V",
    Opcode.RETURN_VOID to "",
)

internal fun MutableMethod.continueSetupOffline() {
    expect(implementation != null && implementation!!.tryBlocks.isEmpty(),
        "error(I)V without exception handlers")
    val p1 = implementation!!.registerCount - 1
    val edits = arms.map { arm ->
        val at = instructions.indices.filter {
            instructions[it].opcode == Opcode.CHECK_CAST &&
                (instructions[it] as? OneRegisterInstruction)?.registerA == p0Register &&
                (instructions[it] as? ReferenceInstruction)?.reference.toString() == arm.cast
        }.uniqueSite("$this: cast ${arm.cast}")
        expect(instructions[at].location.labels.isEmpty() != arm.switchTarget,
            "${arm.cast} ${if (arm.switchTarget) "carrying the switch-target label" else "without inbound labels"}")
        expect(instructions[at + 1].opcode == Opcode.SGET &&
            (instructions[at + 1] as? OneRegisterInstruction)?.registerA == p1 &&
            ((instructions[at + 1] as? ReferenceInstruction)?.reference as? FieldReference)
                ?.toString() == arm.state,
            "${arm.state} load immediately after the cast")
        wipe.forEachIndexed { offset, (opcode, reference) ->
            val insn = instructions[at + 2 + offset]
            expect(insn.opcode == opcode && insn.location.labels.isEmpty() &&
                (reference.isEmpty() || (insn as? ReferenceInstruction)?.reference.toString() == reference),
                "stock session wipe and rainmaker launch, ${arm.cast} instruction ${offset + 2}")
        }
        expect((instructions[at + 2] as FiveRegisterInstruction).registerC == p0Register &&
            (instructions[at + 2 + wipe.lastIndex - 1] as FiveRegisterInstruction).registerC == p0Register,
            "session wipe and launch on the cast activity")
        arm to at
    }
    // Descending edits keep the earlier arm's offsets and the switch payload valid. The
    // labeled cast and state load stay; only the label-free wipe block is replaced.
    for ((arm, at) in edits.sortedByDescending { it.second }) {
        val before = instructions.size
        addInstructions(at + 2, arm.code)
        removeInstructions(at + 2 + (instructions.size - before), wipe.size)
    }
}

/** Stock text → reworded text per locale suffix. Values only: no resource is added or
 * removed, so every original ID survives. */
private val reworded = mapOf(
    "" to mapOf(
        "error_prov_step_4" to ("Failed to configure node Association" to
            "Cloud account access skipped (expected without account)"),
        "error_prov_step_5" to ("Failed to confirm node Association" to
            "Node association skipped (expected without account)"),
        "error_provisioning" to ("Configuration failed, please reconfigure" to
            "Cloud link skipped - this is expected without an account. Tap OK to finish local setup."),
    ),
    "-en-rUS" to mapOf(
        "error_prov_step_4" to ("Failed to configure node Association" to
            "Cloud account access skipped (expected without account)"),
        "error_prov_step_5" to ("Failed to confirm node Association" to
            "Node association skipped (expected without account)"),
        "error_provisioning" to ("Configuration failed, please reconfigure" to
            "Cloud link skipped - this is expected without an account. Tap OK to finish local setup."),
    ),
    "-de" to mapOf(
        "error_prov_step_4" to ("Konfiguration des Knotens Association fehlgeschlagen." to
            "Cloud-Kontozugriff übersprungen (ohne Konto erwartet)"),
        "error_prov_step_5" to ("Fehler beim Bestätigen der Knotenverbindung." to
            "Knotenzuordnung übersprungen (ohne Konto erwartet)"),
        "error_provisioning" to ("Konfiguration fehlgeschlagen, bitte erneut konfigurieren" to
            "Cloud-Verknüpfung übersprungen - ohne Konto erwartet. Zum Abschluss OK tippen."),
    ),
    "-fr" to mapOf(
        "error_prov_step_4" to ("Échec de la configuration de l’association du noeud." to
            "Accès au compte cloud ignoré (normal sans compte)"),
        "error_prov_step_5" to ("Échec de la confirmation de l’association du nœud" to
            "Association du nœud ignorée (normal sans compte)"),
        "error_provisioning" to ("Configuration failed, please reconfigure" to
            "Liaison cloud ignorée - normal sans compte. Appuyez sur OK pour terminer la configuration locale."),
    ),
    "-ja-rJP" to mapOf(
        "error_prov_step_4" to ("ノード関連付けの設定に失敗しました" to
            "クラウドアカウント接続をスキップしました（アカウントなしでは想定内です）"),
        "error_prov_step_5" to ("ノード関連の確認に失敗しました" to
            "ノード関連付けをスキップしました（アカウントなしでは想定内です）"),
        "error_provisioning" to ("構成に失敗しました。再構成してください" to
            "クラウド連携をスキップしました。アカウントなしでは想定内です。OKを押してローカル設定を完了してください。"),
    ),
    "-zh-rCN" to mapOf(
        "error_prov_step_4" to ("配置节点关联失败" to "已跳过云账户连接（无账户属预期）"),
        "error_prov_step_5" to ("确认节点关联失败" to "已跳过节点关联（无账户属预期）"),
        "error_provisioning" to ("配置失败，请重新配置" to "已跳过云端绑定，无账户时属预期。请点击确定完成本地配置。"),
    ),
    "-zh-rTW" to mapOf(
        "error_prov_step_4" to ("配置節點關聯失敗" to "已略過雲端帳戶連線（無帳戶屬預期）"),
        "error_prov_step_5" to ("確認節點關聯失敗" to "已略過節點關聯（無帳戶屬預期）"),
        "error_provisioning" to ("配置失敗，請重新配置" to "已略過雲端綁定，無帳戶時屬預期。請按確定完成本機設定。"),
    ),
)

internal fun friendlyCloudSkipStrings() {
    for ((suffix, strings) in reworded) {
        val path = "res/values$suffix/strings.xml"
        resourceXml(path).use { xml ->
            for ((name, pair) in strings) {
                val (stock, replacement) = pair
                val node = xml.root.children("string")
                    .filter { it.attribute("name") == name }
                    .uniqueSite("$path: $name")
                if (node.text != stock)
                    throw PatchException("Account: $path: $name: unexpected stock text: ${node.text}")
                node.text = replacement
            }
        }
    }
}
