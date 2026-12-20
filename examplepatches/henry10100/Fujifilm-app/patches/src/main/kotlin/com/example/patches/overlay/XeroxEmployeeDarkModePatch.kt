package com.example.patches.xeroxemployee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import org.w3c.dom.Element
import java.io.File

private val employeeMainOnDestroyFingerprint = fingerprint {
    custom { method, classDef ->
        classDef.type == "Lcom/xerox/mobility/employee/MainActivity;" &&
            method.name == "onDestroy"
    }
}

private val employeeMainInitViewFingerprint = fingerprint {
    custom { method, classDef ->
        classDef.type == "Lcom/xerox/mobility/employee/MainActivity;" &&
            method.name == "initView"
    }
}

private val xeroxEmployeeDarkModeResourcePatch = resourcePatch {
    execute {
        // 1. 建立 res/values-night/colors.xml
        val nightColorsFile: File = get("res/values-night/colors.xml")
        nightColorsFile.parentFile?.mkdirs()
        nightColorsFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <!-- 主文字（原 #ff000000） -->
                <color name="black">#ffe6e6e6</color>
                <!-- 次要與輔助文字 -->
                <color name="gray">#ffd4d4d4</color>
                <color name="oxford_gray">#ffd0d0d0</color>
                <color name="charcoal_gray">#ffc8c8c8</color>
                <color name="black_gray">#ffbdbdbd</color>
                <color name="light_gray">#ffb0b0b0</color>
                <color name="dark_gray">#ffa8a8a8</color>
                <!-- 單位名稱 -->
                <color name="pale_gray">#ffc2c2c2</color>
                <color name="white_gray">#ff9e9e9e</color>

                <!-- 分隔線與淡底色 -->
                <color name="line_gray">#ff424242</color>
                <color name="light_light_gray">#ff333333</color>
                <color name="silver">#ff2c2c2c</color>

                <!-- 強調色 -->
                <color name="light_blue">#ff29b6f6</color>
                <color name="peach">#ffff5c93</color>
            </resources>
            """.trimIndent()
        )

        // 2. 統一淺色為 Theme.DeviceDefault.Light、深色為 Theme.DeviceDefault（避免切換深淺模式閃退與狀態列變藍）
        val lightStylePaths = listOf(
            "res/values/styles.xml",
            "res/values-v11/styles.xml",
            "res/values-v14/styles.xml"
        )
        for (path in lightStylePaths) {
            if (!get(path).exists()) continue
            document(path).use { doc ->
                val styles = doc.getElementsByTagName("style")
                for (i in 0 until styles.length) {
                    val styleEl = styles.item(i) as? Element ?: continue
                    if (styleEl.getAttribute("name") == "AppBaseTheme") {
                        styleEl.setAttribute("parent", "@android:style/Theme.DeviceDefault.Light")

                        val items = styleEl.getElementsByTagName("item")
                        for (j in items.length - 1 downTo 0) {
                            val itemEl = items.item(j) as? Element ?: continue
                            if (itemEl.getAttribute("name") == "android:statusBarColor") {
                                styleEl.removeChild(itemEl)
                            }
                        }
                        val statusBarItem = doc.createElement("item").apply {
                            setAttribute("name", "android:statusBarColor")
                            textContent = "#ff000000"
                        }
                        styleEl.appendChild(statusBarItem)
                    }
                }
            }
        }

        val nightStylesFile: File = get("res/values-night/styles.xml")
        nightStylesFile.parentFile?.mkdirs()
        nightStylesFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <style name="AppBaseTheme" parent="@android:style/Theme.DeviceDefault">
                    <item name="android:statusBarColor">#ff000000</item>
                </style>
                <style name="AppTheme" parent="@style/AppBaseTheme" />
            </resources>
            """.trimIndent()
        )

        // 3. 建立深色模式專用的右邊箭頭圖示（res/drawable-night/icon_next.xml）
        val nightArrowFile: File = get("res/drawable-night/icon_next.xml")
        nightArrowFile.parentFile?.mkdirs()
        nightArrowFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp"
                android:height="24dp"
                android:viewportWidth="24"
                android:viewportHeight="24">
                <path
                    android:fillColor="#ffd0d0d0"
                    android:pathData="M8.59,16.59L13.17,12L8.59,7.41L10,6l6,6l-6,6L8.59,16.59z" />
            </vector>
            """.trimIndent()
        )

        // 4. 鎖定白底搜尋框 @id/edit_search 的文字顏色為深灰 #ff333333
        document("res/layout/activity_main.xml").use { doc ->
            val nodes = doc.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:id") == "@id/edit_search") {
                    el.setAttribute("android:textColor", "#ff333333")
                    el.setAttribute("android:textColorHint", "#ff787878")
                }
            }
        }
    }
}

@Suppress("unused")
val xeroxEmployeeDarkModePatch = bytecodePatch(
    name = "Support Dark Mode",
    description = "為員工資料查詢 App 加上深淺色模式支援並保留切換時的查詢結果",
) {
    compatibleWith(
        Compatibility(
            name = "員工資料查詢",
            packageName = "com.xerox.mobility.employee",
        )
    )
    dependsOn(xeroxEmployeeDarkModeResourcePatch)

    execute {
        // 1. 在 MainActivity 新增靜態暫存欄位 sCachedInfoList
        employeeMainOnDestroyFingerprint.classDef.staticFields.add(
            ImmutableField(
                "Lcom/xerox/mobility/employee/MainActivity;",
                "sCachedInfoList",
                "Ljava/util/List;",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                null
            ).toMutable()
        )

        // 2. 修改 MainActivity.onDestroy()：
        //    - 移除 finish() 避免切換深淺模式時主動關閉 App
        //    - 若為組態變更（深淺模式切換），暫存 infoList；否則清空暫存
        employeeMainOnDestroyFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val finishIndex = instructions.indexOfFirst { inst ->
                inst.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((inst as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.name == "finish" && ref.parameterTypes.isEmpty()
                    } == true
            }
            if (finishIndex != -1) {
                replaceInstruction(finishIndex, "nop")
            }

            addInstructions(
                0,
                """
                    invoke-virtual {p0}, Landroid/app/Activity;->isChangingConfigurations()Z
                    move-result v0
                    if-eqz v0, :clear_emp_cache
                    iget-object v0, p0, Lcom/xerox/mobility/employee/MainActivity;->infoList:Ljava/util/List;
                    sput-object v0, Lcom/xerox/mobility/employee/MainActivity;->sCachedInfoList:Ljava/util/List;
                    goto :done_emp_cache
                    :clear_emp_cache
                    const/4 v0, 0x0
                    sput-object v0, Lcom/xerox/mobility/employee/MainActivity;->sCachedInfoList:Ljava/util/List;
                    :done_emp_cache
                """.trimIndent()
            )
        }

        // 3. 修改 MainActivity.initView()：
        //    - 開頭先還原 sCachedInfoList 到 this.infoList
        //    - 結尾若 this.infoList 非空，自動顯示列表並隱藏預設背景
        employeeMainInitViewFingerprint.method.apply {
            addInstructions(
                0,
                """
                    sget-object v0, Lcom/xerox/mobility/employee/MainActivity;->sCachedInfoList:Ljava/util/List;
                    if-eqz v0, :no_cached_emp_list
                    iput-object v0, p0, Lcom/xerox/mobility/employee/MainActivity;->infoList:Ljava/util/List;
                    const/4 v0, 0x0
                    sput-object v0, Lcom/xerox/mobility/employee/MainActivity;->sCachedInfoList:Ljava/util/List;
                    :no_cached_emp_list
                """.trimIndent()
            )

            val returnIndex = implementation!!.instructions.indexOfLast {
                it.opcode == Opcode.RETURN_VOID
            }
            if (returnIndex != -1) {
                addInstructions(
                    returnIndex,
                    """
                        iget-object v0, p0, Lcom/xerox/mobility/employee/MainActivity;->infoList:Ljava/util/List;
                        if-eqz v0, :skip_show_emp_list
                        invoke-interface {v0}, Ljava/util/List;->isEmpty()Z
                        move-result v0
                        if-nez v0, :skip_show_emp_list
                        const/16 v0, 0x8
                        const/4 v1, 0x0
                        invoke-virtual {p0, v0, v1}, Lcom/xerox/mobility/employee/MainActivity;->setContextLayout(II)V
                        :skip_show_emp_list
                    """.trimIndent()
                )
            }
        }
    }
}
