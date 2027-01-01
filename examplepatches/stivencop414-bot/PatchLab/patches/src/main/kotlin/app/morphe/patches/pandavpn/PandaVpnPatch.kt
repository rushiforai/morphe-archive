package app.morphe.patches.pandavpn

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object ChannelAdmissionFingerprint : Fingerprint(
    definingClass = "Lt20;",
    name = "i",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/pandavpn/androidproxy/repo/store/UserSettings;",
        "Lrd0;",
    ),
)

internal object ConnectionIdFingerprint : Fingerprint(
    definingClass = "Lka0;",
    name = "a",
    isStatic = false,
    returnType = "Lja0;",
    parameters = emptyList(),
)

internal object RewardedAdResultFingerprint : Fingerprint(
    definingClass = "Lic2;",
    name = "b",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/pandavpn/androidproxy/repo/store/UserSettings;",
        "Lrd0;",
    ),
)

internal object HttpInterceptorFingerprint : Fingerprint(
    definingClass = "Lo60;",
    name = "a",
    isStatic = false,
    returnType = "Lcy2;",
    parameters = listOf("Lwr2;"),
)

internal object ShadowsocksCommandFingerprint : Fingerprint(
    definingClass = "Lq60;",
    name = "m",
    isStatic = true,
    returnType = "Lvc1;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lic3;",
        "Ljc3;",
        "I",
    ),
)

internal object HeartbeatCoroutineFingerprint : Fingerprint(
    definingClass = "Lo20;",
    name = "q",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

internal object ExpiredDialogCoroutineFingerprint : Fingerprint(
    definingClass = "Lbr;",
    name = "A",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Landroidx/fragment/app/u;",
        "Ljv3;",
        "J",
        "Z",
        "Lrd0;",
    ),
)

internal object ChannelUpgradeDialogFingerprint : Fingerprint(
    definingClass = "Lq60;",
    name = "H",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroidx/fragment/app/u;", "J", "Z"),
)

internal object ChannelForbiddenUiFingerprint : Fingerprint(
    definingClass = "Lcom/pandavpn/androidproxy/ui/main/MainActivity;",
    name = "G",
    isStatic = true,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcom/pandavpn/androidproxy/ui/main/MainActivity;",
        "Lry1;",
        "Lrd0;",
    ),
)

internal object ExpiredDialogLifecycleFingerprint : Fingerprint(
    definingClass = "Lcom/pandavpn/androidproxy/ui/main/dialog/ExpiredDialog;",
    name = "onStart",
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
)

internal object ChannelUpgradeLifecycleFingerprint : Fingerprint(
    definingClass = "Lcom/pandavpn/androidproxy/ui/channel/dialog/ChannelUpgradeDialogFragment;",
    name = "onStart",
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
)

internal object ChannelForbiddenLifecycleFingerprint : Fingerprint(
    definingClass = "Lcom/pandavpn/androidproxy/ui/main/dialog/ChannelForbiddenDialog;",
    name = "onViewCreated",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

internal object ChannelResultFingerprint : Fingerprint(
    definingClass = "Lp20;",
    name = "q",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

internal object Hv3UserSettingsFingerprint : Fingerprint(
    definingClass = "Lhv3;",
    name = "c",
    isStatic = true,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lhv3;", "Lrd0;"),
)

private fun MutableMethod.fieldInstructionIndex(
    definingClass: String,
    name: String,
    type: String,
): Int {
    val instructions = implementation!!.instructions
    val index = instructions.indexOfFirst { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        reference?.definingClass == definingClass && reference.name == name && reference.type == type
    }
    check(index >= 0) { "Field instruction not found: $definingClass->$name:$type in $this" }
    return index
}

private fun MutableMethod.methodInstructionIndex(
    definingClass: String,
    name: String,
): Int {
    val instructions = implementation!!.instructions
    val index = instructions.indexOfFirst { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == definingClass && reference.name == name
    }
    check(index >= 0) { "Method instruction not found: $definingClass->$name in $this" }
    return index
}

private fun addStaticField(
    owner: MutableClass,
    templateClass: String,
    templateName: String,
    name: String,
    type: String,
) {
    check(owner.fields.none { it.name == name }) { "Field already exists: $name" }
    val field = mutableClassDefBy(templateClass).fields.first {
        it.name == templateName && it.type == type
    }.toMutable()
    field.setDefiningClass(owner.type)
    field.setName(name)
    field.setType(type)
    field.setAccessFlags(AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
    field.setInitialValue(null)
    owner.fields.add(field)
}

/**
 * The reward response is handled outside the connection repository. Keep its
 * header and the current request/builder in static storage, and persist the
 * header in SharedPreferences so the main and :proxy processes share it. The
 * helpers have their own nine registers, avoiding type merges in the interceptor.
 */
private fun addRewardHeaderField() {
    val interceptorClass = mutableClassDefBy("Lo60;")
    addStaticField(interceptorClass, "Lxq;", "c", "pandaRewardHeader", "Ljava/lang/String;")
    addStaticField(interceptorClass, "Ly23;", "b", "pandaHeaderBuilder", "Lbu;")
    addStaticField(interceptorClass, "Ltg1;", "b", "pandaRequest", "Lwr2;")
    addStaticField(interceptorClass, "Ly23;", "b", "pandaSavedHeaderBuilder", "Lbu;")
    addStaticField(interceptorClass, "Ltg1;", "b", "pandaSavedRequest", "Lwr2;")
    addStaticField(interceptorClass, "Ltg1;", "f", "pandaFetchInProgress", "Z")
    addStaticField(interceptorClass, "Ltg1;", "f", "pandaRewardRetryInProgress", "Z")
    addStaticField(interceptorClass, "Lcy2;", "x", "pandaRetryResponse", "Lcy2;")
    addStaticField(interceptorClass, "Ltg1;", "b", "pandaRetryRequest", "Lwr2;")
    addStaticField(interceptorClass, "Ly23;", "b", "pandaRetryBuilder", "Lbu;")

    // All helpers are cloned from the same parameterless, nine-register method.
    // The preference file is read on every get so main/:proxy observe the newest
    // value, including an empty one. Static fields are only a fallback when the
    // application/preferences are unavailable; builder/request are process-local
    // snapshots written immediately before the helper is invoked.
    fun cloneRewardHelper(name: String, returnType: String, body: String) {
        val helper = mutableClassDefBy("Lkm4;").methods.first {
            it.name == "run" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }.toMutable()
        helper.setDefiningClass("Lo60;")
        helper.setName(name)
        helper.setAccessFlags(AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        helper.setReturnType(returnType)
        val oldInstructionCount = helper.implementation!!.instructions.size
        for (index in 0 until oldInstructionCount) {
            helper.replaceInstruction(index, "nop")
        }
        helper.addInstructions(0, body)
        interceptorClass.methods.add(helper)
    }

    cloneRewardHelper(
        "pandaApplyRewardHeader",
        "V",
        """
            sget-object v1, Lo60;->pandaHeaderBuilder:Lbu;
            sget-object v2, Lo60;->pandaRequest:Lwr2;
            iget-object v3, v2, Lwr2;->e:Ldc;
            iget-object v4, v3, Ldc;->b:Ljava/lang/Object;
            check-cast v4, Lih1;
            invoke-virtual {v4}, Lih1;->toString()Ljava/lang/String;
            move-result-object v4
            const-string v5, "/connect"
            invoke-virtual {v4, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v7
            if-eqz v7, :panda_helper_done
            sget-boolean v8, Lo60;->pandaFetchInProgress:Z
            if-nez v8, :panda_helper_done
            sput-object v1, Lo60;->pandaSavedHeaderBuilder:Lbu;
            sput-object v2, Lo60;->pandaSavedRequest:Lwr2;
            const/4 v8, 0x1
            sput-boolean v8, Lo60;->pandaFetchInProgress:Z
            invoke-static {}, Lo60;->pandaFetchRewardHeaderIfNeeded()Ljava/lang/String;
            move-result-object v0
            const/4 v8, 0x0
            sput-boolean v8, Lo60;->pandaFetchInProgress:Z
            sget-object v1, Lo60;->pandaSavedHeaderBuilder:Lbu;
            sget-object v2, Lo60;->pandaSavedRequest:Lwr2;
            if-eqz v0, :panda_use_preferences
            invoke-virtual {v0}, Ljava/lang/String;->length()I
            move-result v6
            if-lez v6, :panda_use_preferences
            sput-object v0, Lo60;->pandaRewardHeader:Ljava/lang/String;
            invoke-static {}, Lo60;->pandaStoreRewardHeader()V
            const-string v5, "AD-CB-DE-FX-ID"
            invoke-virtual {v1, v5, v0}, Lbu;->j(Ljava/lang/String;Ljava/lang/String;)V
            goto :panda_helper_done
            :panda_use_preferences
            invoke-static {}, Lo60;->pandaGetRewardHeader()Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :panda_helper_done
            invoke-virtual {v0}, Ljava/lang/String;->length()I
            move-result v6
            if-lez v6, :panda_helper_done
            const-string v5, "AD-CB-DE-FX-ID"
            invoke-virtual {v1, v5, v0}, Lbu;->j(Ljava/lang/String;Ljava/lang/String;)V
            :panda_helper_done
            nop
            return-void
        """,
    )

    cloneRewardHelper(
        "pandaStoreRewardHeader",
        "V",
        """
            sget-object v3, Lo60;->pandaRewardHeader:Ljava/lang/String;
            if-eqz v3, :panda_store_done
            invoke-static {}, Landroid/app/AppGlobals;->getInitialApplication()Landroid/app/Application;
            move-result-object v0
            if-eqz v0, :panda_store_done
            const-string v1, "panda_vip"
            const/4 v2, 0x4
            invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v0
            invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0
            const-string v1, "panda_reward_header"
            invoke-interface {v0, v1, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0
            invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
            :panda_store_done
            nop
            return-void
        """,
    )

    cloneRewardHelper(
        "pandaGetRewardHeader",
        "Ljava/lang/String;",
        """
            invoke-static {}, Landroid/app/AppGlobals;->getInitialApplication()Landroid/app/Application;
            move-result-object v1
            if-eqz v1, :panda_get_fallback
            const-string v2, "panda_vip"
            const/4 v3, 0x4
            invoke-virtual {v1, v2, v3}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v2
            if-eqz v2, :panda_get_fallback
            const-string v3, "panda_reward_header"
            const-string v4, ""
            invoke-interface {v2, v3, v4}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v5
            check-cast v5, Ljava/lang/String;
            if-eqz v5, :panda_get_empty
            sput-object v5, Lo60;->pandaRewardHeader:Ljava/lang/String;
            return-object v5
            :panda_get_empty
            const-string v5, ""
            sput-object v5, Lo60;->pandaRewardHeader:Ljava/lang/String;
            return-object v5
            :panda_get_fallback
            sget-object v5, Lo60;->pandaRewardHeader:Ljava/lang/String;
            if-eqz v5, :panda_get_done
            invoke-virtual {v5}, Ljava/lang/String;->length()I
            move-result v1
            if-lez v1, :panda_get_done
            return-object v5
            :panda_get_done
            const-string v5, ""
            check-cast v5, Ljava/lang/String;
            return-object v5
        """,
    )

    cloneRewardHelper(
        "pandaFetchRewardHeaderIfNeeded",
        "Ljava/lang/String;",
        """
            sget-object v0, Lo60;->pandaRewardHeader:Ljava/lang/String;
            if-eqz v0, :panda_fetch_check_preferences
            invoke-virtual {v0}, Ljava/lang/String;->length()I
            move-result v1
            if-lez v1, :panda_fetch_check_preferences
            return-object v0
            :panda_fetch_check_preferences
            invoke-static {}, Lo60;->pandaGetRewardHeader()Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :panda_fetch_request
            invoke-virtual {v0}, Ljava/lang/String;->length()I
            move-result v1
            if-lez v1, :panda_fetch_request
            return-object v0
            :panda_fetch_request
            sget-object v0, Lo60;->pandaRequest:Lwr2;
            if-eqz v0, :panda_fetch_empty
            iget-object v0, v0, Lwr2;->e:Ldc;
            if-eqz v0, :panda_fetch_empty
            invoke-virtual {v0}, Ldc;->e()Lbu;
            move-result-object v1
            const-string v2, "https://d186yr8dwo64lx.cloudfront.net/api/advertisement/admob-reward-duration"
            invoke-virtual {v1, v2}, Lbu;->p(Ljava/lang/String;)V
            const-string v2, "GET"
            const/4 v3, 0x0
            invoke-virtual {v1, v2, v3}, Lbu;->k(Ljava/lang/String;Ljw2;)V
            const-string v2, "api-version"
            const-string v3, "v1.0"
            invoke-virtual {v1, v2, v3}, Lbu;->j(Ljava/lang/String;Ljava/lang/String;)V
            const-string v2, "request_api_mark_header"
            const-string v3, "16"
            invoke-virtual {v1, v2, v3}, Lbu;->j(Ljava/lang/String;Ljava/lang/String;)V
            invoke-virtual {v1}, Lbu;->h()Ldc;
            move-result-object v1
            sget-object v2, Lo60;->pandaRequest:Lwr2;
            if-eqz v2, :panda_fetch_empty
            iget-object v2, v2, Lwr2;->a:Lnr2;
            if-eqz v2, :panda_fetch_empty
            iget-object v2, v2, Lnr2;->q:Laa2;
            if-eqz v2, :panda_fetch_empty
            invoke-virtual {v2, v1}, Laa2;->a(Ldc;)Lnr2;
            move-result-object v2
            if-eqz v2, :panda_fetch_empty
            invoke-virtual {v2}, Lnr2;->f()Lcy2;
            move-result-object v2
            if-eqz v2, :panda_fetch_empty
            const-string v3, "AD-CB-DE-FX-ID"
            invoke-static {v2, v3}, Lcy2;->b(Lcy2;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :panda_fetch_close_empty
            invoke-virtual {v0}, Ljava/lang/String;->length()I
            move-result v1
            if-lez v1, :panda_fetch_close_empty
            sput-object v0, Lo60;->pandaRewardHeader:Ljava/lang/String;
            invoke-static {}, Lo60;->pandaStoreRewardHeader()V
            :panda_fetch_close
            invoke-virtual {v2}, Lcy2;->close()V
            return-object v0
            :panda_fetch_close_empty
            invoke-virtual {v2}, Lcy2;->close()V
            :panda_fetch_empty
            const-string v0, ""
            return-object v0
        """,
    )

    cloneRewardHelper(
        "pandaClearRewardHeader",
        "V",
        """
            const/4 v0, 0x0
            sput-object v0, Lo60;->pandaRewardHeader:Ljava/lang/String;
            invoke-static {}, Landroid/app/AppGlobals;->getInitialApplication()Landroid/app/Application;
            move-result-object v0
            if-eqz v0, :panda_clear_done
            const-string v1, "panda_vip"
            const/4 v2, 0x4
            invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
            move-result-object v0
            if-eqz v0, :panda_clear_done
            invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0
            const-string v1, "panda_reward_header"
            invoke-interface {v0, v1}, Landroid/content/SharedPreferences${'$'}Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0
            invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
            :panda_clear_done
            nop
            return-void
        """,
    )

    cloneRewardHelper(
        "pandaRetryRewardIfNeeded",
        "Lcy2;",
        """
            sget-object v6, Lo60;->pandaRetryBuilder:Lbu;
            sget-object v7, Lo60;->pandaRetryResponse:Lcy2;
            if-eqz v7, :panda_retry_done
            iget v0, v7, Lcy2;->t:I
            const/16 v1, 0x190
            if-ne v0, v1, :panda_retry_done
            sget-boolean v0, Lo60;->pandaRewardRetryInProgress:Z
            if-nez v0, :panda_retry_done
            iget-object v0, v7, Lcy2;->w:Ldy2;
            if-eqz v0, :panda_retry_done
            invoke-virtual {v0}, Ldy2;->v()Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :panda_retry_done
            const-string v1, "\"code\":\"007\""
            invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v0
            if-eqz v0, :panda_retry_done
            const/4 v0, 0x1
            sput-boolean v0, Lo60;->pandaRewardRetryInProgress:Z
            invoke-static {}, Lo60;->pandaClearRewardHeader()V
            invoke-static {}, Lo60;->pandaFetchRewardHeaderIfNeeded()Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :panda_retry_fail
            invoke-virtual {v0}, Ljava/lang/String;->length()I
            move-result v1
            if-lez v1, :panda_retry_fail
            const-string v1, "AD-CB-DE-FX-ID"
            invoke-virtual {v6, v1, v0}, Lbu;->j(Ljava/lang/String;Ljava/lang/String;)V
            invoke-virtual {v6}, Lbu;->h()Ldc;
            move-result-object v1
            move-object v3, v1
            sget-object v8, Lo60;->pandaRetryRequest:Lwr2;
            move-object v0, v8
            iget v1, v0, Lwr2;->c:I
            iget-object v2, v0, Lwr2;->d:Lyo;
            iget v4, v0, Lwr2;->g:I
            const/4 v5, 0x0
            invoke-static/range {v0 .. v5}, Lwr2;->a(Lwr2;ILyo;Ldc;II)Lwr2;
            move-result-object v8
            invoke-virtual {v8, v3}, Lwr2;->b(Ldc;)Lcy2;
            move-result-object v7
            const/4 v0, 0x0
            sput-boolean v0, Lo60;->pandaRewardRetryInProgress:Z
            goto :panda_retry_done
            :panda_retry_fail
            const/4 v0, 0x0
            sput-boolean v0, Lo60;->pandaRewardRetryInProgress:Z
            :panda_retry_done
            return-object v7
        """,
    )
}

/**
 * Premium+ is authorized by the backend, not by the regular ad reward. For a
 * selected GAME/SVIP/IPLC channel, request a complete VIP/FREE configuration
 * instead of inventing one. Exact gateway matches use their native channel;
 * other countries use the backend's automatic VIP group selection. The
 * response's gateway, server list, port, password and session are left intact.
 */
private fun addPremiumPlusVipFallback() {
    val directGateways = linkedMapOf(
        "216.227.177.1" to 2419,
        "67.159.52.1" to 2082,
        "194.156.102.1" to 1964,
        "93.152.207.1" to 1966,
        "45.141.234.1" to 1955,
        "89.185.82.1" to 1954,
        "62.133.61.1" to 1983,
        "64.233.174.229" to 2263,
        "91.223.223.1" to 2079,
        "66.163.114.1" to 2193,
        "216.152.148.1" to 2198,
        "216.152.155.1" to 2199,
        "23.146.144.89" to 2231,
        "192.178.109.239" to 1101,
        "209.85.248.229" to 1409,
    )
    val countryGroups = linkedMapOf(
        "sg" to 84,
        "fi" to 57,
        "ie" to 47,
        "mk" to 131,
        "nl" to 58,
        "pl" to 54,
        "ch" to 70,
        "ua" to 73,
        "us" to 2,
    )
    val countryDirect = linkedMapOf(
        "de" to 1101,
        "gb" to 1409,
        "it" to 1742,
    )

    fun direct(id: Int) = """
        const/16 v0, $id
        const/4 v1, 0x0
        new-instance p0, Lja0;
        const/4 v2, 0x6
        invoke-direct {p0, v0, v1, v1, v2}, Lja0;-><init>(ILjava/lang/Integer;Ljava/lang/Integer;I)V
        return-object p0
    """

    fun automatic(group: Int) = """
        const/4 v0, 0x0
        const/16 v1, $group
        invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v1
        const/4 v2, 0x2
        invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v2
        const/4 v3, 0x1
        new-instance p0, Lja0;
        invoke-direct {p0, v0, v1, v2, v3}, Lja0;-><init>(ILjava/lang/Integer;Ljava/lang/Integer;I)V
        return-object p0
    """

    val body = StringBuilder()
    body.append(
        """
            iget-object v0, p0, Lka0;->a:Lcom/pandavpn/androidproxy/repo/entity/Channel;
            iget-object v0, v0, Lcom/pandavpn/androidproxy/repo/entity/Channel;->s:Ljava/lang/String;
            const-string v1, "GAME"
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v2
            if-nez v2, :panda_premiumplus
            iget-object v0, p0, Lka0;->a:Lcom/pandavpn/androidproxy/repo/entity/Channel;
            iget-object v0, v0, Lcom/pandavpn/androidproxy/repo/entity/Channel;->s:Ljava/lang/String;
            const-string v1, "SVIP"
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v2
            if-nez v2, :panda_premiumplus
            iget-object v0, p0, Lka0;->a:Lcom/pandavpn/androidproxy/repo/entity/Channel;
            iget-object v0, v0, Lcom/pandavpn/androidproxy/repo/entity/Channel;->s:Ljava/lang/String;
            const-string v1, "IPLC"
            invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v2
            if-nez v2, :panda_premiumplus
            iget v0, p0, Lka0;->b:I
            if-ltz v0, :panda_check_negative_group
            goto :panda_original
            :panda_check_negative_group
            const/16 v1, -0x2712
            if-eq v0, v1, :panda_original
            const/16 v1, -0x2713
            if-eq v0, v1, :panda_original
            const/16 v1, -0x2714
            if-eq v0, v1, :panda_original
            const/16 v1, -0x2776
            if-eq v0, v1, :panda_original
            goto :panda_premiumplus
            :panda_premiumplus
        """,
    )

    directGateways.entries.forEachIndexed { index, (gateway, id) ->
        body.append(
            """
                iget-object v0, p0, Lka0;->a:Lcom/pandavpn/androidproxy/repo/entity/Channel;
                iget-object v0, v0, Lcom/pandavpn/androidproxy/repo/entity/Channel;->t:Ljava/lang/String;
                if-eqz v0, :panda_country_checks
                const-string v1, "$gateway"
                invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v2
                if-nez v2, :panda_direct_$index
            """,
        )
    }
    body.append("goto :panda_country_checks\n:panda_country_checks\n")

    countryGroups.entries.forEachIndexed { index, (country, group) ->
        body.append(
            """
                iget-object v0, p0, Lka0;->a:Lcom/pandavpn/androidproxy/repo/entity/Channel;
                iget-object v0, v0, Lcom/pandavpn/androidproxy/repo/entity/Channel;->w:Ljava/lang/String;
                if-eqz v0, :panda_auto_default
                const-string v1, "$country"
                invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v2
                if-nez v2, :panda_auto_$index
            """,
        )
    }
    countryDirect.entries.forEachIndexed { index, (country, id) ->
        body.append(
            """
                iget-object v0, p0, Lka0;->a:Lcom/pandavpn/androidproxy/repo/entity/Channel;
                iget-object v0, v0, Lcom/pandavpn/androidproxy/repo/entity/Channel;->w:Ljava/lang/String;
                if-eqz v0, :panda_auto_default
                const-string v1, "$country"
                invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v2
                if-nez v2, :panda_country_direct_$index
            """,
        )
    }
    body.append("goto :panda_auto_default\n")

    directGateways.entries.forEachIndexed { index, (_, id) ->
        body.append(":panda_direct_$index\n").append(direct(id)).append('\n')
    }
    countryGroups.entries.forEachIndexed { index, (_, group) ->
        body.append(":panda_auto_$index\n").append(automatic(group)).append('\n')
    }
    countryDirect.entries.forEachIndexed { index, (_, id) ->
        body.append(":panda_country_direct_$index\n").append(direct(id)).append('\n')
    }
    body.append(":panda_auto_default\n").append(automatic(2)).append('\n')
    body.append(":panda_original\n nop\n")

    ConnectionIdFingerprint.method.addInstructions(0, body.toString())
}

@Suppress("unused")
val pandavpnVipPatch = patch(
    name = "PandaVPN: VIP/Premium (no VIP+/Premium+ nativo)",
    description = "VIP/Premium: sí. VIP+/Premium+: no hay autorización nativa; GAME/SVIP/IPLC solo usan un fallback híbrido VIP/FREE. Conserva la configuración nativa, reenvía el reward y omite los diálogos de expiración.",
    default = true,
) {
    compatibleWith(PANDA_VPN)

    execute {
        addRewardHeaderField()
        addPremiumPlusVipFallback()

        // A nonzero value admits the selected channel locally. Apply this before
        // any later insertion so the original instruction index remains valid.
        ChannelAdmissionFingerprint.method.addInstructions(
            150,
            "const/4 v7, 0x1",
        )

        // The DataStore refresh can suspend indefinitely on an expired TRIER.
        // Keep the current UserSettings and continue at the original post-refresh
        // label instead of waiting for a subscription update.
        val dataStoreCallIndex = ChannelAdmissionFingerprint.method.methodInstructionIndex("Ly91;", "t")
        ChannelAdmissionFingerprint.method.addInstructionsWithLabels(
            dataStoreCallIndex,
            """
                move-object v2, v1
                goto :cond_8
            """,
            ExternalLabel("cond_8", 79),
        )

        // hv3.c also refreshes UserSettings through DataStore before requesting
        // UserInfo. Read the current value directly and skip that suspended
        // refresh, preserving au3 for the following request.
        val hv3CallIndex = Hv3UserSettingsFingerprint.method.methodInstructionIndex("Ly91;", "t")
        Hv3UserSettingsFingerprint.method.addInstructionsWithLabels(
            hv3CallIndex,
            """
                check-cast p0, Lov3;
                invoke-virtual {p0}, Lov3;->getValue()Ljava/lang/Object;
                move-result-object p0
                goto :cond_4
            """,
            ExternalLabel("cond_4", 39),
        )

        // Preserve ka0.a()'s original selected-channel/auto behavior. In
        // particular, do not force every request through free channel 1101.

        // The reward response has already normalized p1 to the response header
        // (or an empty string) before this instruction. Save it outside the
        // immutable UserSettings graph so reconnects and c90 copies retain it.
        val rewardedAd = RewardedAdResultFingerprint.method
        val rewardedExpiryIndex = rewardedAd.fieldInstructionIndex(
            "Lcom/pandavpn/androidproxy/repo/store/UserSettings;",
            "b",
            "J",
        )
        rewardedAd.addInstructions(
            rewardedExpiryIndex + 1,
            """
                sput-object p1, Lo60;->pandaRewardHeader:Ljava/lang/String;
                invoke-static {}, Lo60;->pandaStoreRewardHeader()V
            """,
        )

        // After the device-identifier header is written, pass the current
        // builder and original wr2 to the helper. There are no branches or
        // external labels in o60.a; the helper owns all type-sensitive logic.
        val interceptor = HttpInterceptorFingerprint.method
        val deviceIdentifierIndex = interceptor.fieldInstructionIndex(
            "Lcom/pandavpn/androidproxy/repo/store/DeviceSettings;",
            "b",
            "Ljava/lang/String;",
        )
        interceptor.addInstructions(
            deviceIdentifierIndex + 2,
            """
                sput-object v8, Lo60;->pandaHeaderBuilder:Lbu;
                sput-object v1, Lo60;->pandaRequest:Lwr2;
                invoke-static {}, Lo60;->pandaApplyRewardHeader()V
            """,
        )

        // Retry once at the interceptor's terminal return when the backend
        // reports an expired reward. The helper owns its registers and preserves
        // the original response when no refresh is needed.
        val rewardReturnIndex = interceptor.implementation!!.instructions.indexOfLast {
            it is OneRegisterInstruction && it.opcode == Opcode.RETURN_OBJECT && it.registerA == 5
        }
        check(rewardReturnIndex >= 0) { "Reward response return not found" }
        interceptor.addInstructionsAtControlFlowLabel(
            rewardReturnIndex,
            """
                sput-object v5, Lo60;->pandaRetryResponse:Lcy2;
                sput-object p1, Lo60;->pandaRetryRequest:Lwr2;
                sget-object v8, Lo60;->pandaHeaderBuilder:Lbu;
                sput-object v8, Lo60;->pandaRetryBuilder:Lbu;
                invoke-static {}, Lo60;->pandaRetryRewardIfNeeded()Lcy2;
                move-result-object v5
            """,
        )

        // Keep ChannelConfig's backend gateway and endpoint list untouched.
        // The old forced-FREE workaround restored Channel.t here, but ka0.a()
        // now preserves the selected channel and /connect returns its native
        // configuration. Overwriting d would replace that backend value.

        // The backend supplies DNS servers in Lic3.e, while Lic3.s is empty.
        // Use that list for --local-dns so hostname lookups also work through
        // the Shadowsocks tunnel instead of relying only on IP literals.
        val dnsListIndex = ShadowsocksCommandFingerprint.method.fieldInstructionIndex(
            "Lic3;",
            "s",
            "Ljava/util/List;",
        )
        ShadowsocksCommandFingerprint.method.replaceInstruction(
            dnsListIndex,
            "iget-object v0, v1, Lic3;->e:Ljava/util/List;",
        )

        // Use both direct and tunnel DNS paths. The backend's legacy direct-DNS
        // path is intermittent on some networks, while tunnel-only can be
        // brittle for TLS; dual provides a fallback for hostname resolution.
        val dnsPolicyIndex = ShadowsocksCommandFingerprint.method.fieldInstructionIndex(
            "Lic3;",
            "t",
            "Ljava/lang/String;",
        )
        ShadowsocksCommandFingerprint.method.replaceInstruction(
            dnsPolicyIndex,
            "const-string v7, \"dual\"",
        )

        // Return a valid local heartbeat instead of allowing an expired
        // subscription to tear down the VPN.
        val heartbeat = HeartbeatCoroutineFingerprint.method
        val heartbeatCallIndex = heartbeat.methodInstructionIndex("Lua;", "R")
        heartbeat.addInstructions(
            heartbeatCallIndex,
            """
                new-instance v0, Lcom/pandavpn/androidproxy/repo/entity/HeartbeatInfo;
                invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
                move-result-wide v10
                const-wide/32 v12, 0x493e0
                add-long/2addr v10, v12
                const/4 v1, 0x1
                const/4 v2, 0x0
                invoke-direct {v0, v10, v11, v1, v2}, Lcom/pandavpn/androidproxy/repo/entity/HeartbeatInfo;-><init>(JZZ)V
                new-instance v1, Lcx2;
                const/4 v2, 0x0
                invoke-direct {v1, v0, v2}, Lcx2;-><init>(Ljava/lang/Object;Ljava/lang/String;)V
                return-object v1
            """,
        )

        // Both dialog entry points are optional UI only; no account is required
        // to use the unlocked connection.
        ExpiredDialogCoroutineFingerprint.method.addInstructions(
            0,
            """
                sget-object p0, Lss3;->a:Lss3;
                return-object p0
            """,
        )
        ChannelUpgradeDialogFingerprint.method.addInstructions(0, "return-void")

        // FragmentManager can restore either dialog after a process restart,
        // bypassing the entry-point patches above. Dismiss both at onStart so
        // restored promotional UI cannot block an otherwise valid connection.
        ExpiredDialogLifecycleFingerprint.method.addInstructions(
            0,
            """
                invoke-super {p0}, Landroidx/fragment/app/i;->onStart()V
                invoke-virtual {p0}, Landroidx/fragment/app/i;->dismissAllowingStateLoss()V
                return-void
            """,
        )
        ChannelUpgradeLifecycleFingerprint.method.addInstructions(
            0,
            """
                invoke-super {p0}, Landroidx/fragment/app/i;->onStart()V
                invoke-virtual {p0}, Landroidx/fragment/app/i;->dismissAllowingStateLoss()V
                return-void
            """,
        )
        ChannelForbiddenLifecycleFingerprint.method.addInstructions(
            0,
            """
                invoke-super {p0, p1, p2}, Lcom/pandavpn/androidproxy/ui/base/dialog/CommonDialog;->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V
                invoke-virtual {p0}, Landroidx/fragment/app/i;->dismissAllowingStateLoss()V
                return-void
            """,
        )

        // A backend 006 is still a backend authorization result, not a local
        // connection. Do not let its promotional ChannelForbiddenDialog block
        // the already-unlocked selection UI. The disconnected state remains
        // visible; no fake native config or public IP is claimed for GAME/IPLC.
        val forbiddenDialogIndex = ChannelForbiddenUiFingerprint.method.methodInstructionIndex("Luk1;", "x")
        ChannelForbiddenUiFingerprint.method.addInstruction(
            forbiddenDialogIndex,
            "return-object v7",
        )

        // The channel-selection coroutine only needs a local completion event.
        // Do not wait for an expired account refresh before returning w10;
        // w10 closes the selection flow without opening the login dialog.
        val selectionCallIndex = ChannelResultFingerprint.method.methodInstructionIndex("Lt20;", "i")
        ChannelResultFingerprint.method.addInstructions(
            selectionCallIndex,
            """
                new-instance v0, Lw10;
                invoke-static {}, Lt20;->l()J
                move-result-wide v1
                invoke-direct {v0, v1, v2}, Lf20;-><init>(J)V
                return-object v0
            """,
        )
    }
}
