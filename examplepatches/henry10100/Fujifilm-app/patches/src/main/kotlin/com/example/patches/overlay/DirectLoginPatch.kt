package com.example.patches.overlay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val TARGET_PACKAGE_NAME = "com.xerox.service"
private const val ACTIVITY_LOGIN = "Lcom/xerox/service/ActivityLogin;"
private const val ACTIVITY_LOGIN_RUN = "Lcom/xerox/service/ActivityLogin\$1;"
private const val ACTIVITY_LOGIN_CLICK = "Lcom/xerox/service/ActivityLogin\$2;"

private val hideLoggingInOverlayResourcePatch = resourcePatch {
    finalize {
        if (!get("res/layout/activity_login.xml").exists()) return@finalize

        document("res/layout/activity_login.xml").use { doc ->
            val layouts = doc.getElementsByTagName("LinearLayout")
            for (i in 0 until layouts.length) {
                val ll = layouts.item(i) as? Element ?: continue
                if (ll.getAttribute("android:id").endsWith("custom_logging_in_overlay")) {
                    ll.setAttribute("android:visibility", "gone")
                    break
                }
            }
        }
    }
}

@Suppress("unused")
val directLoginPatch = bytecodePatch(
    name = "Direct Login Bypass",
    description = "停用強制跳轉行動入口與提示 Toast，改為在登入頁直接輸入工號即可進入主畫面",
    default = true,
) {
    compatibleWith(
        Compatibility(
            packageName = TARGET_PACKAGE_NAME,
            name = "Xerox Service",
        ),
    )

    dependsOn(hideLoggingInOverlayResourcePatch)

    execute {
        // 1. 停用 ActivityLogin.doLogin()，避免未登入時被強制踢去行動入口 App
        val loginClass = mutableClassDefBy(ACTIVITY_LOGIN)
        val doLoginMethod = loginClass.methods.firstOrNull { it.name == "doLogin" }
            ?: throw PatchException("找不到 ActivityLogin.doLogin")

        doLoginMethod.addInstructions(0, "return-void")

        // 2. 移除 ActivityLogin$1.run() 裡的「請從企業行鄧入口進入使用」Toast 提示
        val runClass = mutableClassDefBy(ACTIVITY_LOGIN_RUN)
        val runMethod = runClass.methods.firstOrNull { it.name == "run" }
            ?: throw PatchException("找不到 ActivityLogin\$1.run")

        val runInstructions = runMethod.implementation?.instructions?.toList()
            ?: throw PatchException("找不到 ActivityLogin\$1.run 實作")

        var foundPortalToastMsg = false
        for ((index, inst) in runInstructions.withIndex()) {
            if (inst.opcode == Opcode.CONST_STRING || inst.opcode == Opcode.CONST_STRING_JUMBO) {
                val str = ((inst as? ReferenceInstruction)?.reference as? StringReference)?.string
                if (str != null && str.contains("入口")) {
                    foundPortalToastMsg = true
                }
            }
            if (foundPortalToastMsg) {
                val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                if (ref?.definingClass == "Landroid/widget/Toast;" && ref.name == "show") {
                    runMethod.replaceInstruction(index, "nop")
                    break
                }
            }
        }

        // 3. 改寫登入按鈕 (ActivityLogin$2.onClick)：輸入工號直接寫入登入狀態並進入 MainActivity
        val clickClass = mutableClassDefBy(ACTIVITY_LOGIN_CLICK)
        val onClickMethod = clickClass.methods.firstOrNull { it.name == "onClick" }
            ?: throw PatchException("找不到 ActivityLogin\$2.onClick")

        onClickMethod.addInstructions(
            0,
            """
            iget-object p0, p0, Lcom/xerox/service/ActivityLogin${'$'}2;->this${'$'}0:Lcom/xerox/service/ActivityLogin;

            invoke-static {p0}, Lcom/xerox/service/ActivityLogin;->access${'$'}600(Lcom/xerox/service/ActivityLogin;)Landroid/widget/EditText;
            move-result-object v0
            invoke-virtual {v0}, Landroid/widget/EditText;->getText()Landroid/text/Editable;
            move-result-object v0
            invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;
            move-result-object v0
            invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;
            move-result-object p1

            invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z
            move-result v0
            if-nez v0, :cond_empty_account

            sput-object p1, Lcom/xerox/service/util/Constant;->userId:Ljava/lang/String;
            const-string v0, "3"
            sput-object v0, Lcom/xerox/service/util/Constant;->ROLE_ID:Ljava/lang/String;
            const-string v0, "XXXX"
            sput-object v0, Lcom/xerox/service/util/Constant;->UNIT_ID:Ljava/lang/String;
            const/4 v0, 0x1
            sput-boolean v0, Lcom/xerox/service/util/Constant;->isLogin:Z

            new-instance v0, Ljava/lang/StringBuilder;
            invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V
            invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            const-string v1, "-"
            invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v1
            sput-object v1, Lcom/xerox/service/util/Constant;->LOGIN_INFO:Ljava/lang/String;

            invoke-static {p0}, Lcom/xerox/service/ActivityLogin;->access${'$'}200(Lcom/xerox/service/ActivityLogin;)Landroid/content/SharedPreferences;
            move-result-object v0
            invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
            move-result-object v0

            const-string v1, "userAccount"
            invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;

            const-string v1, "LOGIN_INFO"
            sget-object p1, Lcom/xerox/service/util/Constant;->LOGIN_INFO:Ljava/lang/String;
            invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;

            const-string v1, "ROLE_ID"
            const-string p1, "3"
            invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;

            const-string v1, "UNIT_ID"
            const-string p1, "XXXX"
            invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;

            const-string v1, "IS_LOGIN"
            const/4 p1, 0x1
            invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;

            const-string v1, "LEVEL_ID"
            invoke-static {}, Lcom/xerox/service/ActivityLogin;->access${'$'}100()Ljava/lang/String;
            move-result-object p1
            invoke-interface {v0, v1, p1}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;

            invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->commit()Z

            invoke-static {p0}, Lcom/xerox/service/ActivityLogin;->access${'$'}300(Lcom/xerox/service/ActivityLogin;)V
            return-void

            :cond_empty_account
            const-string v0, "請輸入工號"
            const/4 v1, 0x0
            invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
            move-result-object v0
            invoke-virtual {v0}, Landroid/widget/Toast;->show()V
            return-void
            """.trimIndent(),
        )
    }
}
