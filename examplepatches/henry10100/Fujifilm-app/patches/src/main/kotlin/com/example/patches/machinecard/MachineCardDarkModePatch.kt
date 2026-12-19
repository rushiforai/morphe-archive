package com.example.patches.machinecard

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import java.io.File

val machineCardDarkModePatch = resourcePatch(
    name = "Support Dark Mode",
    description = "為保養卡 App 加上深淺色模式支援",
) {
    compatibleWith(
        Compatibility(
            name = "台灣富士軟片資訊保養卡",
            packageName = "com.fujifilm.machineCard",
        )
    )

    execute {
        // 1. 在 res/values/colors.xml 補上次要按鈕專用色（淺色模式維持原色）
        document("res/values/colors.xml").use { doc ->
            val resources = doc.getElementsByTagName("resources").item(0) as Element
            val btnSecondaryBg = doc.createElement("color").apply {
                setAttribute("name", "btn_secondary_bg")
                textContent = "#fff5f5f5"
            }
            resources.appendChild(btnSecondaryBg)
        }

        // 2. 建立 res/values-night/colors.xml
        val nightColorsFile: File = get("res/values-night/colors.xml")
        nightColorsFile.parentFile?.mkdirs()
        nightColorsFile.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <color name="white_f5f5f5">#ff121212</color>
                <color name="white_fafafa">#ff181818</color>
                <color name="white">#ff1e1e1e</color>
                <color name="black">#ffe6e6e6</color>
                <color name="black_66000000">#99ffffff</color>
                <color name="black_99000000">#ccffffff</color>
                <color name="gray_565656">#ffb0b0b0</color>
                <color name="gray_aaaaaa">#ff888888</color>
                <color name="gray_dddddd">#ff333333</color>
                <color name="btn_secondary_bg">#ff383838</color>
            </resources>
            """.trimIndent()
        )

        // 3. 修正 res/values/styles.xml
        document("res/values/styles.xml").use { doc ->
            val styles = doc.getElementsByTagName("style")
            for (i in 0 until styles.length) {
                val style = styles.item(i) as Element
                val styleName = style.getAttribute("name")

                when {
                    styleName.startsWith("black_") -> {
                        val items = style.getElementsByTagName("item")
                        for (j in 0 until items.length) {
                            val item = items.item(j) as Element
                            if (item.getAttribute("name") == "android:textColor" &&
                                item.textContent == "@android:color/black"
                            ) {
                                item.textContent = "@color/black"
                            }
                        }
                    }

                    styleName == "Theme.MachineCard" -> {
                        val items = style.getElementsByTagName("item")
                        for (j in 0 until items.length) {
                            val item = items.item(j) as Element
                            when (item.getAttribute("name")) {
                                "colorOnPrimary" -> item.textContent = "@android:color/white"
                                "colorPrimaryVariant" -> item.textContent = "@android:color/black"
                            }
                        }
                    }

                    styleName == "DialogCustom" -> {
                        style.setAttribute("parent", "@style/Theme.AppCompat.DayNight.Dialog.Alert")
                    }
                    styleName == "AppBottomSheetDialogTheme" -> {
                        style.setAttribute("parent", "@style/Theme.MaterialComponents.DayNight.BottomSheetDialog")
                    }
                }
            }
        }

        // 4. 修正 fragment_sign.xml（客戶簽名頁）
        document("res/layout/fragment_sign.xml").use { doc ->
            val nodes = doc.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                when (el.getAttribute("android:id")) {
                    "@id/ibtn_deleteSign" -> el.setAttribute("android:tint", "@android:color/white")
                    "@id/iv_sign" -> el.setAttribute("android:background", "@android:color/white")
                    "@id/iv_customerSign" -> el.setAttribute("android:tint", "@color/black")
                    "@id/tv_basicInfoTitle",
                    "@id/tv_meterInfoTitle",
                    "@id/tv_taskInfoTitle",
                    "@id/tv_otherTaskTitle" -> el.setAttribute("app:drawableTint", "@color/black")
                    "@id/btn_addOtherTask",
                    "@id/btn_addSign" -> el.setAttribute("app:backgroundTint", "@color/btn_secondary_bg")
                }
            }
        }

        // 5. 修正 activity_sign.xml（線上簽名頁）
        document("res/layout/activity_sign.xml").use { doc ->
            val nodes = doc.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                when (el.getAttribute("android:id")) {
                    "@id/cl_sign" -> {
                        el.setAttribute("android:background", "@android:color/white")
                        // 最大化簽名區域（原：左右 100dp、上 32dp、下 60dp）
                        el.setAttribute("android:layout_marginStart", "12.0dip")
                        el.setAttribute("android:layout_marginEnd", "12.0dip")
                        el.setAttribute("android:layout_marginTop", "8.0dip")
                        // 底部保留 44dp 給「清除簽名」按鈕，避免被遮擋
                        el.setAttribute("android:layout_marginBottom", "44.0dip")
                    }
                    "@id/iv_signClose" -> el.setAttribute("android:tint", "@color/black")
                    "@id/tv_signClear" -> el.setAttribute("app:drawableTint", "@color/black")
                }
            }
        }

        // 6. 修正 fragment_card_info.xml（保養卡資料輸入頁）
        document("res/layout/fragment_card_info.xml").use { doc ->
            val nodes = doc.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                when (el.getAttribute("android:id")) {
                    "@id/tv_cardInfoUserTitle",
                    "@id/tv_cardInfoNetworkSettingTitle",
                    "@id/tv_cardInfoAutoReadTypeTitle",
                    "@id/tv_cardInfoWorkStatusTitle" -> {
                        el.setAttribute("app:drawableTint", "@color/black")
                    }
                }
            }
        }

        // 7. 修正啟動頁 Logo（res/drawable/ic_logo.xml）
        //    保留富士紅 (e6002d)，其餘筆畫全部改為 @color/black 隨深淺色切換
        document("res/drawable/ic_logo.xml").use { doc ->
            val paths = doc.getElementsByTagName("path")
            for (i in 0 until paths.length) {
                val path = paths.item(i) as? Element ?: continue
                val fillColor = path.getAttribute("android:fillColor")
                if (fillColor.isNotEmpty() && !fillColor.contains("e6002d", ignoreCase = true)) {
                    path.setAttribute("android:fillColor", "@color/black")
                }
            }
        }
    }
}
