package com.example.patches.overlay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val TARGET_PACKAGE_NAME = "com.xerox.service"
private const val TASK_DETAIL_FRAGMENT = "Lcom/xerox/service/ui/home/TaskDetailFragment;"
private const val DEFAULT_MACHINE_CARD_TASK_NO = "142114952.1"
private const val DEFAULT_DEBUG_TASK_ID = "142114846.1"
private const val DEFAULT_DEBUG_ITEM_ID = "TC101372"
private const val DEFAULT_DEBUG_SERIAL = "221999"
private const val DEFAULT_DEBUG_SR_TYPE = "14"

private var isSingleRecordButtonEnabled: () -> Boolean = { true }

// 內部隱藏資源補丁：僅在勾選 Debug Debrief Entry 時隨之執行
private val singleRecordButtonResourcePatch = resourcePatch {
    dependsOn(customResourceOverlayPatch)

    execute {
        if (!isSingleRecordButtonEnabled()) return@execute

        listOf("res/layout/tab2.xml", "res/layout/main.xml").forEach { layoutPath ->
            val layoutFile = get(layoutPath)
            if (!layoutFile.exists()) return@forEach

            document(layoutPath).use { doc ->
                val radioButtons = doc.getElementsByTagName("RadioButton")
                for (i in 0 until radioButtons.length) {
                    val rb = radioButtons.item(i) as? Element ?: continue
                    if (rb.getAttribute("android:id") == "@id/record") {
                        rb.setAttribute("android:visibility", "visible")
                        rb.setAttribute("android:button", "@null")
                        rb.setAttribute("android:text", "單筆")
                        rb.setAttribute("android:textSize", "16.0sp")
                        rb.setAttribute("android:textColor", "@color/custom_task_value_text")
                        rb.setAttribute("android:background", "@drawable/textview_style")
                        rb.setAttribute("android:gravity", "center")
                        rb.setAttribute("android:minHeight", "0.0dip")
                        rb.setAttribute("android:layout_height", "34.0dip")
                        rb.setAttribute("android:paddingLeft", "14.0dip")
                        rb.setAttribute("android:paddingRight", "14.0dip")
                        rb.setAttribute("android:paddingTop", "0.0dip")
                        rb.setAttribute("android:paddingBottom", "0.0dip")
                        rb.setAttribute("android:layout_marginLeft", "8.0dip")
                        rb.setAttribute("android:layout_marginTop", "4.0dip")
                        rb.setAttribute("android:layout_marginBottom", "4.0dip")
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val debugDebriefPatch = bytecodePatch(
    name = "Debug Debrief Entry",
    description = "除錯用：顯示「單筆」按鈕，並繞過前置檢查直接進入日報作業、保養卡、備品 (Spare) 與抄錶 (Meter) 畫面",
    default = false,
) {
    compatibleWith(
        Compatibility(
            packageName = TARGET_PACKAGE_NAME,
            name = "Xerox Service",
        ),
    )

    dependsOn(singleRecordButtonResourcePatch)

    val enableSingleRecordButton by booleanOption(
        key = "enableSingleRecordButton",
        default = true,
        title = "顯示「單筆」按鈕",
        description = "在行程管理頁面上方顯示「單筆」按鈕（方便在無行程時進入詳細頁面除錯）。",
    )

    val enableDebriefDebug by booleanOption(
        key = "enableDebriefDebug",
        default = true,
        title = "啟用日報作業除錯",
        description = "點擊「日報作業 (taskDebrief)」時無條件帶入假資料直接進入 DebriefActivity。",
    )

    val enableMachineCardDebug by booleanOption(
        key = "enableMachineCardDebug",
        default = true,
        title = "啟用保養卡除錯",
        description = "點擊「保養卡 (taskMachineCard)」時繞過 Time Out、抄錶與重複作業檢查，直接開啟保養卡 App。",
    )

    val debugMachineCardTaskNo by stringOption(
        key = "debugMachineCardTaskNo",
        default = "",
        title = "保養卡除錯單號",
        description = "有填寫時強制帶入輸入的單號直接開啟保養卡 App；留空則優先抓目前行程的真實 SR_TASK_NUM，若無單號才退回預設值 $DEFAULT_MACHINE_CARD_TASK_NO。",
    )

    val enableSpareDebug by booleanOption(
        key = "enableSpareDebug",
        default = true,
        title = "啟用備品 (Spare) 除錯",
        description = "點擊「SPARE ITEM (taskSpareParts)」時無條件帶入預設資料直接進入 ActivitySpare。",
    )

    val enableMeterDebug by booleanOption(
        key = "enableMeterDebug",
        default = true,
        title = "啟用抄錶 (Meter) 除錯",
        description = "點擊「Meter (taskMeter)」時優先帶入目前行程資料（無行程時退回預設資料）直接進入 ActivityMeter。",
    )

    isSingleRecordButtonEnabled = { enableSingleRecordButton == true }

    execute {
        if (enableDebriefDebug != true &&
            enableMachineCardDebug != true &&
            enableSpareDebug != true &&
            enableMeterDebug != true
        ) return@execute

        // 1. 確保無行程（masterVO == null）時，onCreateView 仍會初始化按鈕與點擊事件
        val fragmentClass = mutableClassDefBy(TASK_DETAIL_FRAGMENT)
        val onCreateViewMethod = fragmentClass.methods.firstOrNull { it.name == "onCreateView" }
            ?: throw PatchException("找不到 TaskDetailFragment.onCreateView")

        val onCreateInstructions = onCreateViewMethod.implementation?.instructions?.toList()
            ?: throw PatchException("無法讀取 onCreateView 指令")

        val returnIndex = onCreateInstructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (returnIndex == -1) throw PatchException("找不到 onCreateView 的 return-object 指令")

        val returnReg = (onCreateInstructions[returnIndex] as OneRegisterInstruction).registerA

        onCreateViewMethod.addInstructions(
            returnIndex,
            """
            iget-object v$returnReg, p0, $TASK_DETAIL_FRAGMENT->taskDebrief:Landroid/widget/ImageView;
            if-nez v$returnReg, :cond_debug_debrief_ready
            invoke-direct {p0}, $TASK_DETAIL_FRAGMENT->findViews()V
            invoke-direct {p0}, $TASK_DETAIL_FRAGMENT->eventHandling()V
            :cond_debug_debrief_ready
            iget-object v$returnReg, p0, $TASK_DETAIL_FRAGMENT->view:Landroid/view/View;
            """.trimIndent(),
        )

        // 2. 一次掃描找出 4 個按鈕對應的 OnClickListener 匿名類別
        var debriefClickClassDef: ClassDef? = null
        var machineCardClickClassDef: ClassDef? = null
        var spareClickClassDef: ClassDef? = null
        var meterClickClassDef: ClassDef? = null

        classDefForEach { cls ->
            if (!cls.type.startsWith("Lcom/xerox/service/ui/home/TaskDetailFragment$")) return@classDefForEach

            cls.methods.firstOrNull { it.name == "onClick" }?.implementation?.instructions?.forEach { inst ->
                val ref = (inst as? ReferenceInstruction)?.reference ?: return@forEach
                when (ref) {
                    is StringReference -> {
                        if (ref.string == "superTask") debriefClickClassDef = cls
                        if (ref.string == "com.fujifilm.machineCard") machineCardClickClassDef = cls
                    }
                    is TypeReference -> {
                        if (ref.type == "Lcom/xerox/service/ui/home/ActivitySpare;") spareClickClassDef = cls
                        if (ref.type == "Lcom/xerox/service/ui/home/ActivityMeter;") meterClickClassDef = cls
                    }
                }
            }
        }

        // 3. 修改「日報作業」點擊事件
        if (enableDebriefDebug == true) {
            val targetClassDef = debriefClickClassDef
                ?: throw PatchException("找不到 taskDebrief 的 OnClickListener 匿名類別")

            val debriefClickClass = mutableClassDefBy(targetClassDef)
            val onClickMethod = debriefClickClass.methods.first { it.name == "onClick" }
            val outerField = debriefClickClass.fields.firstOrNull { it.type == TASK_DETAIL_FRAGMENT }
                ?: throw PatchException("找不到 ${debriefClickClass.type} 的外部類別參照欄位")

            val dummyActionTaskJson =
                """{\"SR_TASK_NUM\":\"$DEFAULT_DEBUG_TASK_ID\",\"SS_SR_TYPE\":\"$DEFAULT_DEBUG_SR_TYPE\",\"SS_SR_CUST_NO\":\"TW00000000\",\"SS_SR_CUST_NAME\":\"中國信託商業銀行股份有限公司\",\"SS_SR_ITEM_NUM\":\"$DEFAULT_DEBUG_ITEM_ID\",\"SS_SR_SERIAL_NUM\":\"$DEFAULT_DEBUG_SERIAL\",\"SS_SR_PROB_SUMMARY\":\"測試日報除錯\",\"TIME_IN\":\"2026-12-17 09:00\",\"TIME_OUT\":\"2026-12-17 10:00\",\"SUPER\":\"0\",\"METER\":\"1\",\"DEBRIEF\":\"0\"}"""

            onClickMethod.addInstructions(
                0,
                """
                iget-object v0, p0, ${debriefClickClass.type}->${outerField.name}:$TASK_DETAIL_FRAGMENT
                invoke-virtual {v0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
                move-result-object v1

                const-string v2, "prefSet"
                const/4 v3, 0x0
                invoke-virtual {v1, v2, v3}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
                move-result-object v2
                invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v2
                const-string v3, "ACTION_TASK"
                const-string v4, "$dummyActionTaskJson"
                invoke-interface {v2, v3, v4}, Landroid/content/SharedPreferences${'$'}Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object v2
                invoke-interface {v2}, Landroid/content/SharedPreferences${'$'}Editor;->commit()Z

                new-instance v2, Landroid/os/Bundle;
                invoke-direct {v2}, Landroid/os/Bundle;-><init>()V

                const-string v3, "task_id"
                const-string v4, "$DEFAULT_DEBUG_TASK_ID"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "user_id"
                const-string v4, "DEBUG"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "time_in"
                const-string v4, "0900"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "time_out"
                const-string v4, "1000"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "working_time"
                const-string v4, "60"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "srType"
                const-string v4, "$DEFAULT_DEBUG_SR_TYPE"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const/4 v4, 0x0
                const-string v3, "superTask"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

                const-string v3, "epbbTask"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

                const-string v3, "itesTask"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

                new-instance v3, Landroid/content/Intent;
                const-class v4, Lcom/xerox/service/ui/debrief/DebriefActivity;
                invoke-direct {v3, v1, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
                invoke-virtual {v3, v2}, Landroid/content/Intent;->putExtras(Landroid/os/Bundle;)Landroid/content/Intent;

                const/4 v4, 0x1
                invoke-virtual {v0, v3, v4}, Landroidx/fragment/app/Fragment;->startActivityForResult(Landroid/content/Intent;I)V
                return-void
                """.trimIndent(),
            )
        }

        // 4. 修改「保養卡」點擊事件
        if (enableMachineCardDebug == true) {
            val targetClassDef = machineCardClickClassDef
                ?: throw PatchException("找不到 taskMachineCard 的 OnClickListener 匿名類別")

            val machineCardClickClass = mutableClassDefBy(targetClassDef)
            val onClickMethod = machineCardClickClass.methods.first { it.name == "onClick" }
            val outerField = machineCardClickClass.fields.firstOrNull { it.type == TASK_DETAIL_FRAGMENT }
                ?: throw PatchException("找不到 ${machineCardClickClass.type} 的外部類別參照欄位")

            val customTaskNo = debugMachineCardTaskNo?.trim().orEmpty()
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")

            val taskNoSetupSmali = if (customTaskNo.isNotEmpty()) {
                """
                const-string v2, "$customTaskNo"
                """.trimIndent()
            } else {
                val actionTaskGetter = onClickMethod.implementation?.instructions
                    ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    ?.firstOrNull {
                        it.definingClass == TASK_DETAIL_FRAGMENT &&
                            it.parameterTypes.isEmpty() &&
                            it.returnType == "Lorg/json/JSONObject;"
                    }

                val fetchTaskNoSmali = if (actionTaskGetter != null) {
                    """
                    invoke-static {}, $TASK_DETAIL_FRAGMENT->${actionTaskGetter.name}()Lorg/json/JSONObject;
                    move-result-object v3
                    if-eqz v3, :cond_debug_mc_launch
                    const-string v4, "SR_TASK_NUM"
                    invoke-virtual {v3, v4, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v4
                    if-eqz v4, :cond_debug_mc_launch
                    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;
                    move-result-object v4
                    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z
                    move-result v3
                    if-nez v3, :cond_debug_mc_launch
                    const-string v3, "00000000"
                    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v3
                    if-nez v3, :cond_debug_mc_launch
                    const-string v3, "null"
                    invoke-virtual {v3, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
                    move-result v3
                    if-nez v3, :cond_debug_mc_launch
                    move-object v2, v4
                    :cond_debug_mc_launch
                    """.trimIndent()
                } else {
                    ""
                }

                """
                const-string v2, "$DEFAULT_MACHINE_CARD_TASK_NO"
                $fetchTaskNoSmali
                """.trimIndent()
            }

            onClickMethod.addInstructions(
                0,
                """
                iget-object v0, p0, ${machineCardClickClass.type}->${outerField.name}:$TASK_DETAIL_FRAGMENT
                const-string v1, "com.fujifilm.machineCard"
                $taskNoSetupSmali
                invoke-virtual {v0, v1, v2}, $TASK_DETAIL_FRAGMENT->startPackage(Ljava/lang/String;Ljava/lang/String;)V
                return-void
                """.trimIndent(),
            )
        }

        // 5. 修改「備品 (SPARE ITEM)」點擊事件
        if (enableSpareDebug == true) {
            val targetClassDef = spareClickClassDef
                ?: throw PatchException("找不到 taskSpareParts 的 OnClickListener 匿名類別")

            val spareClickClass = mutableClassDefBy(targetClassDef)
            val onClickMethod = spareClickClass.methods.first { it.name == "onClick" }
            val outerField = spareClickClass.fields.firstOrNull { it.type == TASK_DETAIL_FRAGMENT }
                ?: throw PatchException("找不到 ${spareClickClass.type} 的外部類別參照欄位")

            onClickMethod.addInstructions(
                0,
                """
                iget-object v0, p0, ${spareClickClass.type}->${outerField.name}:$TASK_DETAIL_FRAGMENT
                invoke-virtual {v0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
                move-result-object v1

                new-instance v2, Landroid/os/Bundle;
                invoke-direct {v2}, Landroid/os/Bundle;-><init>()V

                const-string v3, "custNo"
                const-string v4, "TW00000000"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "ceUser"
                const-string v4, "DEBUG"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "item_id"
                const-string v4, "$DEFAULT_DEBUG_ITEM_ID"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "serial"
                const-string v4, "$DEFAULT_DEBUG_SERIAL"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "twModel"
                const-string v4, "$DEFAULT_DEBUG_SERIAL"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "srType"
                const-string v4, "$DEFAULT_DEBUG_SR_TYPE"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "taskNo"
                const-string v4, "$DEFAULT_DEBUG_TASK_ID"
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "spareInputed"
                const-string v4, ""
                invoke-virtual {v2, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                new-instance v3, Landroid/content/Intent;
                const-class v4, Lcom/xerox/service/ui/home/ActivitySpare;
                invoke-direct {v3, v1, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
                invoke-virtual {v3, v2}, Landroid/content/Intent;->putExtras(Landroid/os/Bundle;)Landroid/content/Intent;

                const/4 v4, 0x1
                invoke-virtual {v0, v3, v4}, Landroidx/fragment/app/Fragment;->startActivityForResult(Landroid/content/Intent;I)V
                return-void
                """.trimIndent(),
            )
        }

        // 6. 修改「抄錶 (Meter)」點擊事件（優先使用目前行程真實資料，無行程時退回截圖預設資料）
        if (enableMeterDebug == true) {
            val targetClassDef = meterClickClassDef
                ?: throw PatchException("找不到 taskMeter 的 OnClickListener 匿名類別")

            val meterClickClass = mutableClassDefBy(targetClassDef)
            val onClickMethod = meterClickClass.methods.first { it.name == "onClick" }
            val outerField = meterClickClass.fields.firstOrNull { it.type == TASK_DETAIL_FRAGMENT }
                ?: throw PatchException("找不到 ${meterClickClass.type} 的外部類別參照欄位")

            val actionTaskGetter = onClickMethod.implementation?.instructions
                ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                ?.firstOrNull {
                    it.definingClass == TASK_DETAIL_FRAGMENT &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == "Lorg/json/JSONObject;"
                }

            val fetchRealMeterDataSmali = if (actionTaskGetter != null) {
                """
                invoke-static {}, $TASK_DETAIL_FRAGMENT->${actionTaskGetter.name}()Lorg/json/JSONObject;
                move-result-object v2
                if-eqz v2, :cond_debug_meter_launch

                const-string v3, "SR_TASK_NUM"
                const-string v4, "$DEFAULT_DEBUG_TASK_ID"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v4
                const-string v3, "task_id"
                invoke-virtual {v1, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "SS_SR_ITEM_NUM"
                const-string v4, "$DEFAULT_DEBUG_ITEM_ID"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v4
                const-string v3, "item_id"
                invoke-virtual {v1, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "SS_SR_SERIAL_NUM"
                const-string v4, "$DEFAULT_DEBUG_SERIAL"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v4
                const-string v3, "serial"
                invoke-virtual {v1, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                :cond_debug_meter_launch
                """.trimIndent()
            } else {
                ""
            }

            onClickMethod.addInstructions(
                0,
                """
                new-instance v1, Landroid/os/Bundle;
                invoke-direct {v1}, Landroid/os/Bundle;-><init>()V

                const-string v3, "task_id"
                const-string v4, "$DEFAULT_DEBUG_TASK_ID"
                invoke-virtual {v1, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "item_id"
                const-string v4, "$DEFAULT_DEBUG_ITEM_ID"
                invoke-virtual {v1, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                const-string v3, "serial"
                const-string v4, "$DEFAULT_DEBUG_SERIAL"
                invoke-virtual {v1, v3, v4}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

                $fetchRealMeterDataSmali

                iget-object v0, p0, ${meterClickClass.type}->${outerField.name}:$TASK_DETAIL_FRAGMENT
                invoke-virtual {v0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
                move-result-object v2

                new-instance v3, Landroid/content/Intent;
                const-class v4, Lcom/xerox/service/ui/home/ActivityMeter;
                invoke-direct {v3, v2, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
                invoke-virtual {v3, v1}, Landroid/content/Intent;->putExtras(Landroid/os/Bundle;)Landroid/content/Intent;

                const/4 v4, 0x1
                invoke-virtual {v0, v3, v4}, Landroidx/fragment/app/Fragment;->startActivityForResult(Landroid/content/Intent;I)V
                return-void
                """.trimIndent(),
            )
        }
    }
}
