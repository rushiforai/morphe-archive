package com.example.patches.overlay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element
import java.io.File

private val loginClearHandlerFingerprint = fingerprint {
    custom { method, classDef ->
        classDef.type == "Lcom/xerox/mobility/portal/MainActivity\$6;" &&
            method.name == "handleMessage"
    }
}

private val portalDarkModeResourcePatch = resourcePatch {
    execute {
        // 0. 在 res/values/colors.xml 補上淺色模式的 nav_icon_tint（完全透明搭配 src_atop = 不變色）
        document("res/values/colors.xml").use { doc ->
            val resources = doc.getElementsByTagName("resources").item(0) as Element
            val navIconTint = doc.createElement("color").apply {
                setAttribute("name", "nav_icon_tint")
                textContent = "#00000000"
            }
            resources.appendChild(navIconTint)
        }

        // 1. 建立 res/values-night/colors.xml
        val nightColorsFile: File = get("res/values-night/colors.xml")
        nightColorsFile.parentFile?.mkdirs()
        nightColorsFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <color name="white">#ff1e1e1e</color>
                <color name="black">#ffe6e6e6</color>
                <color name="charcoal_gray">#ffd0d0d0</color>
                <color name="oxford_gray">#ffd0d0d0</color>
                <color name="dark_gray">#ffb0b0b0</color>
                <color name="light_gray">#ffb0b0b0</color>
                <color name="pale_gray">#ff999999</color>
                <color name="light_light_gray">#ff444444</color>
                <color name="line_gray">#ff333333</color>
                <color name="silver">#ff333333</color>
                <color name="background_material_light">#ff121212</color>
                <color name="nav_icon_tint">#a6ffffff</color>
            </resources>
            """.trimIndent()
        )

        // 2. 建立深色模式登入頁背景 (res/drawable-night/login_bg.xml)
        val nightLoginBgFile: File = get("res/drawable-night/login_bg.xml")
        nightLoginBgFile.parentFile?.mkdirs()
        nightLoginBgFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <shape xmlns:android="http://schemas.android.com/apk/res/android">
                <solid android:color="#ff121212" />
            </shape>
            """.trimIndent()
        )

        // 3. 修正 res/layout/activity_main.xml（密碼管理器 Autofill + 深色模式適配 + 強化輸入框對比）
        document("res/layout/activity_main.xml").use { doc ->
            val nodes = doc.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                when (el.getAttribute("android:id")) {
                    "@id/iv_logo" -> {
                        el.setAttribute("android:tint", "@color/black")
                    }
                    "@id/edittext_account" -> {
                        el.setAttribute("android:inputType", "text")
                        el.setAttribute("android:autofillHints", "username")
                        el.setAttribute("android:importantForAutofill", "yes")
                        el.setAttribute("android:textColor", "@color/black")
                        el.setAttribute("android:textColorHint", "@color/light_gray")
                        el.setAttribute("android:backgroundTint", "@color/light_gray")
                    }
                    "@id/edittext_password" -> {
                        el.setAttribute("android:autofillHints", "password")
                        el.setAttribute("android:importantForAutofill", "yes")
                        el.setAttribute("android:textColor", "@color/black")
                        el.setAttribute("android:textColorHint", "@color/light_gray")
                        el.setAttribute("android:backgroundTint", "@color/light_gray")
                    }
                    "@id/button_login" -> {
                        el.setAttribute("android:textColor", "@android:color/white")
                    }
                }
            }
        }

        // 4. 修正 res/layout/main_page.xml（主畫面背景 + 側邊欄圖示深色反轉 + 登出按鈕尺寸 + 保護白色文字）
        document("res/layout/main_page.xml").use { doc ->
            val nodes = doc.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                when (el.getAttribute("android:id")) {
                    "@id/container_main" -> {
                        el.setAttribute("android:background", "@color/white")
                    }
                    "@id/icon_nav_1_layout",
                    "@id/icon_nav_2_layout",
                    "@id/icon_nav_3_layout",
                    "@id/icon_nav_4_layout" -> {
                        el.setAttribute("android:backgroundTint", "@color/nav_icon_tint")
                        el.setAttribute("android:backgroundTintMode", "src_atop")
                    }
                    "@id/logout_layout" -> {
                        el.removeAttribute("android:layout_weight")
                        el.setAttribute("android:layout_width", "42.0dip")
                        el.setAttribute("android:layout_height", "42.0dip")
                        el.setAttribute("android:layout_gravity", "center_horizontal")
                    }
                }
                if (el.getAttribute("android:textColor") == "@color/white") {
                    el.setAttribute("android:textColor", "@android:color/white")
                }
            }
        }

        // 5. 保護 item_app_list.xml 內按鈕上的白色文字
        document("res/layout/item_app_list.xml").use { doc ->
            val nodes = doc.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:id") == "@id/status_button") {
                    el.setAttribute("android:textColor", "@android:color/white")
                }
            }
        }
    }
}

@Suppress("unused")
val portalDarkModePatch = bytecodePatch(
    name = "Portal Dark Mode & Autofill",
    description = "為台灣富士軟片資訊 App 加上深淺色模式與密碼管理器自動填入/儲存支援",
) {
    compatibleWith(
        Compatibility(
            name = "台灣富士軟片資訊",
            packageName = "com.xerox.mobility.portal",
        )
    )
    dependsOn(portalDarkModeResourcePatch)

    execute {
        // 在 MainActivity$6.handleMessage 清空帳密之前呼叫 AutofillManager.commit()
        loginClearHandlerFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val ifNeIndex = instructions.indexOfFirst { it.opcode == Opcode.IF_NE }
            if (ifNeIndex == -1) {
                throw IllegalStateException("在 MainActivity$6.handleMessage 找不到 if-ne 指令")
            }

            addInstructions(
                ifNeIndex + 1,
                """
                    sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                    const/16 v1, 0x1a
                    if-lt v0, v1, :skip_autofill_commit
                    iget-object v0, p0, Lcom/xerox/mobility/portal/MainActivity${'$'}6;->this${'$'}0:Lcom/xerox/mobility/portal/MainActivity;
                    const-class v1, Landroid/view/autofill/AutofillManager;
                    invoke-virtual {v0, v1}, Landroid/app/Activity;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Landroid/view/autofill/AutofillManager;
                    if-eqz v0, :skip_autofill_commit
                    invoke-virtual {v0}, Landroid/view/autofill/AutofillManager;->commit()V
                    :skip_autofill_commit
                """.trimIndent()
            )
        }
    }
}
