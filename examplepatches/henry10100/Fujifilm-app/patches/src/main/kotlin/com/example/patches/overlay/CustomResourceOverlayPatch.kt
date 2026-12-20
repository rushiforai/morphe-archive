package com.example.patches.overlay

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

private const val TARGET_PACKAGE_NAME = "com.xerox.service"
private const val RESOURCE_PREFIX = "custom-overlay/res"

@Suppress("unused")
val customResourceOverlayPatch = resourcePatch(
    name = "Custom Resource Overlay",
    description = "覆蓋自訂圖示並以 DOM 修改色碼與版面，支援系統深／淺色自動切換、自訂手機內 App 圖示",
) {
    compatibleWith(
        Compatibility(
            packageName = TARGET_PACKAGE_NAME,
            name = "Xerox Service",
        )
    )

    val customIconPath by stringOption(
        key = "customIconPath",
        default = "",
        title = "自訂 App 圖示路徑",
        description = "輸入手機內 PNG 圖示的完整路徑（例如 /storage/emulated/0/Download/service_icon.png）。留空則使用內建預設圖示。",
    )

    execute {
        // =================================================================
        // 步驟 1：覆蓋自訂 PNG 圖示與共用向量 Logo（ic_logo.xml）
        // =================================================================
        val targetFiles = listOf(
            "drawable/service_icon.png",
            "drawable/ic_logo.xml",
            "drawable/button03.png",
            "drawable/button05.png",
            "drawable/large02.png",
            "drawable/large03.png",
            "drawable/large04.png",
            "drawable/large05.png",
            "drawable/large06.png",
            "drawable/t_call_ahead.png",
            "drawable/t_cancel.png",
            "drawable/t_debrief.png",
            "drawable/t_going.png",
            "drawable/t_history.png",
            "drawable/t_machine_card.png",
            "drawable/t_planning.png",
            "drawable/t_reject.png",
            "drawable/t_time_in.png",
            "drawable/t_time_out.png",
        )

        val classLoader = object {}.javaClass.classLoader

        targetFiles.forEach { relativePath ->
            val resourcePath = "$RESOURCE_PREFIX/$relativePath"
            val inputStream = classLoader.getResourceAsStream(resourcePath)
                ?: throw PatchException("Patch 內部找不到資源檔: $resourcePath")

            val destination = get("res/$relativePath").toPath()
            Files.createDirectories(destination.parent)

            inputStream.use { stream ->
                Files.copy(stream, destination, StandardCopyOption.REPLACE_EXISTING)
            }
        }

        // 若使用者有填寫手機內自訂圖示路徑（支援直接填 .png 路徑，或選擇包含 service_icon.png 的資料夾）
        val iconDestFile = get("res/drawable/service_icon.png")
        val userPath = customIconPath?.trim().orEmpty()
        if (userPath.isNotEmpty()) {
            val target = File(userPath)
            val localIcon = when {
                target.isFile -> target
                target.isDirectory -> {
                    target.resolve("service_icon.png").takeIf { it.isFile }
                        ?: target.listFiles()?.firstOrNull { it.isFile && it.extension.equals("png", ignoreCase = true) }
                        ?: throw PatchException("資料夾內找不到 service_icon.png 或任何 PNG 檔案：$userPath")
                }
                else -> throw PatchException("找不到自訂圖示檔案或資料夾，請確認路徑與存取權限：$userPath")
            }
            localIcon.copyTo(iconDestFile, overwrite = true)
        }

        // 同步覆蓋 APK 內所有解析度資料夾中的舊版 service_icon（例如 drawable-xxhdpi）
        val resDir = get("res")
        resDir.listFiles()
            ?.filter { it.isDirectory && it.name.startsWith("drawable-") && it.name != "drawable-night" }
            ?.forEach { dir ->
                val existingIcon = dir.resolve("service_icon.png")
                if (existingIcon.exists()) {
                    iconDestFile.copyTo(existingIcon, overwrite = true)
                }
            }

        // =================================================================
        // 步驟 2：在原檔基礎上新增／更新明亮 (values) 與暗黑 (values-night) 色碼
        // =================================================================
        fun Document.upsertColor(name: String, value: String) {
            val colors = getElementsByTagName("color")
            for (i in 0 until colors.length) {
                val node = colors.item(i) as? Element ?: continue
                if (node.getAttribute("name") == name) {
                    node.textContent = value
                    return
                }
            }
            val newColor = createElement("color").apply {
                setAttribute("name", name)
                textContent = value
            }
            documentElement.appendChild(newColor)
        }

        document("res/values/colors.xml").use { doc ->
            doc.upsertColor("purple_200", "#FFFFFFFF")
            doc.upsertColor("purple_500", "#EC404040")
            doc.upsertColor("purple_700", "#FF000000")
            doc.upsertColor("custom_task_label_text", "#FF1C1C1E") // 深炭黑標籤
            doc.upsertColor("custom_task_value_text", "#FF000000") // 純黑內容字
            doc.upsertColor("custom_task_link_text", "#FF0066CC")  // 深藍行動日報字
            doc.upsertColor("custom_app_background", "#FFD5D9E0")  // 明亮模式全局淺灰底色
            doc.upsertColor("custom_textview_bg", "#FFFFFFFF")     // 明亮模式資料框白底
            doc.upsertColor("custom_textview_stroke", "#FFCCCCCC") // 明亮模式資料框邊框
            doc.upsertColor("custom_edittext_bg", "#FFE3F2FD")     // 明亮模式可編輯輸入框淡藍底
            doc.upsertColor("custom_edittext_stroke", "#FF64B5F6") // 明亮模式可編輯輸入框藍邊框
            doc.upsertColor("custom_next_btn_pressed_bg", "#FFBBDEFB") // 明亮模式按下稍深淡藍（配黑字）
        }

        val nightColorsFile = get("res/values-night/colors.xml")
        if (!nightColorsFile.exists()) {
            nightColorsFile.parentFile?.mkdirs()
            nightColorsFile.writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <resources>
                    <color name="custom_task_label_text">#FFE5E5EA</color>
                    <color name="custom_task_value_text">#FFFFFFFF</color>
                    <color name="custom_task_link_text">#FF64B5F6</color>
                    <color name="custom_app_background">#FF121212</color>
                    <color name="custom_textview_bg">#FF252528</color>
                    <color name="custom_textview_stroke">#FF3A3A3C</color>
                    <color name="custom_edittext_bg">#FF1B3A4B</color>
                    <color name="custom_edittext_stroke">#FF4FC3F7</color>
                    <color name="custom_next_btn_pressed_bg">#FF28556E</color>
                </resources>
                """.trimIndent(),
            )
        } else {
            document("res/values-night/colors.xml").use { doc ->
                doc.upsertColor("custom_task_label_text", "#FFE5E5EA") // 柔和淺灰白標籤
                doc.upsertColor("custom_task_value_text", "#FFFFFFFF") // 純白內容字
                doc.upsertColor("custom_task_link_text", "#FF64B5F6")  // 高對比亮藍行動日報字
                doc.upsertColor("custom_app_background", "#FF121212")  // 暗黑模式全局深色底色
                doc.upsertColor("custom_textview_bg", "#FF252528")     // 暗黑模式資料框深灰底
                doc.upsertColor("custom_textview_stroke", "#FF3A3A3C") // 暗黑模式資料框邊框
                doc.upsertColor("custom_edittext_bg", "#FF1B3A4B")     // 暗黑模式可編輯輸入框深青藍底
                doc.upsertColor("custom_edittext_stroke", "#FF4FC3F7") // 暗黑模式可編輯輸入框亮青藍邊框
                doc.upsertColor("custom_next_btn_pressed_bg", "#FF28556E") // 暗黑模式按下微亮深青藍（配白字）
            }
        }

        // =================================================================
        // 步驟 2.5：直接修改 textview_style.xml、edittext_style.xml 與 ic_logo.xml
        // =================================================================
        if (get("res/drawable/textview_style.xml").exists()) {
            document("res/drawable/textview_style.xml").use { doc ->
                val solid = doc.getElementsByTagName("solid").item(0) as? Element
                solid?.setAttribute("android:color", "@color/custom_textview_bg")

                val stroke = doc.getElementsByTagName("stroke").item(0) as? Element
                stroke?.setAttribute("android:color", "@color/custom_textview_stroke")
            }
        }

        if (get("res/drawable/edittext_style.xml").exists()) {
            document("res/drawable/edittext_style.xml").use { doc ->
                val solid = doc.getElementsByTagName("solid").item(0) as? Element
                solid?.setAttribute("android:color", "@color/custom_edittext_bg")

                val stroke = doc.getElementsByTagName("stroke").item(0) as? Element
                if (stroke != null) {
                    stroke.setAttribute("android:color", "@color/custom_edittext_stroke")
                } else {
                    val newStroke = doc.createElement("stroke").apply {
                        setAttribute("android:width", "1.0dip")
                        setAttribute("android:color", "@color/custom_edittext_stroke")
                    }
                    doc.documentElement.appendChild(newStroke)
                }
            }
        }

        // 修正登入頁 Logo（res/drawable/ic_logo.xml）：保留富士紅 (e6002d)，其餘筆畫隨深淺色切換
        if (get("res/drawable/ic_logo.xml").exists()) {
            document("res/drawable/ic_logo.xml").use { doc ->
                val paths = doc.getElementsByTagName("path")
                for (i in 0 until paths.length) {
                    val path = paths.item(i) as? Element ?: continue
                    val fillColor = path.getAttribute("android:fillColor")
                    if (fillColor.isNotEmpty() && !fillColor.contains("e6002d", ignoreCase = true)) {
                        path.setAttribute("android:fillColor", "@color/custom_task_value_text")
                    }
                }
            }
        }

        // =================================================================
        // 步驟 2.6：替換 listview01/02、按鈕背景與暗黑 listview_style 為 XML Drawable
        // =================================================================
        val drawableDirs = resDir.listFiles()
            ?.filter { it.isDirectory && (it.name == "drawable" || it.name.startsWith("drawable-")) }
            .orEmpty()

        drawableDirs.forEach { dir ->
            dir.resolve("listview01.png").takeIf { it.exists() }?.delete()
            dir.resolve("listview01.9.png").takeIf { it.exists() }?.delete()
            dir.resolve("listview02.png").takeIf { it.exists() }?.delete()
            dir.resolve("listview02.9.png").takeIf { it.exists() }?.delete()
        }

        get("res/drawable/listview01.xml").apply {
            parentFile?.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <shape xmlns:android="http://schemas.android.com/apk/res/android">
                    <solid android:color="@color/custom_textview_bg" />
                    <stroke
                        android:width="1.0dip"
                        android:color="@color/custom_textview_stroke" />
                    <corners android:radius="4.0dip" />
                </shape>
                """.trimIndent(),
            )
        }

        get("res/drawable/listview02.xml").apply {
            parentFile?.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <shape xmlns:android="http://schemas.android.com/apk/res/android">
                    <solid android:color="@color/custom_edittext_bg" />
                    <stroke
                        android:width="1.0dip"
                        android:color="@color/custom_edittext_stroke" />
                    <corners android:radius="4.0dip" />
                </shape>
                """.trimIndent(),
            )
        }

        val customRadioBgFile = get("res/drawable/custom_radio_btn_bg.xml")
        if (!customRadioBgFile.exists()) {
            customRadioBgFile.parentFile?.mkdirs()
            customRadioBgFile.writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <selector xmlns:android="http://schemas.android.com/apk/res/android">
                    <item android:state_checked="true" android:drawable="@drawable/edittext_style" />
                    <item android:drawable="@drawable/textview_style" />
                </selector>
                """.trimIndent(),
            )
        }

        get("res/drawable/custom_refresh_btn_bg.xml").apply {
            parentFile?.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <selector xmlns:android="http://schemas.android.com/apk/res/android">
                    <item android:state_pressed="true">
                        <shape android:shape="rectangle">
                            <solid android:color="@color/custom_next_btn_pressed_bg" />
                            <stroke android:width="1.0dip" android:color="@color/custom_edittext_stroke" />
                            <corners android:radius="6.0dip" />
                        </shape>
                    </item>
                    <item>
                        <shape android:shape="rectangle">
                            <solid android:color="@color/custom_edittext_bg" />
                            <stroke android:width="1.0dip" android:color="@color/custom_edittext_stroke" />
                            <corners android:radius="6.0dip" />
                        </shape>
                    </item>
                </selector>
                """.trimIndent(),
            )
        }

        val navDrawables = listOf(
            "mobile_front",
            "mobile_next",
            "mobile_fullfront",
            "mobile_fullnext",
            "button_meter",
            "button_spartparts",
            "mobile_login_button",
        )
        drawableDirs.forEach { dir ->
            navDrawables.forEach { name ->
                dir.resolve("$name.png").takeIf { it.exists() }?.delete()
            }
        }

        val frontBtnXmlContent = """
            <?xml version="1.0" encoding="utf-8"?>
            <selector xmlns:android="http://schemas.android.com/apk/res/android">
                <item android:state_pressed="true">
                    <shape android:shape="rectangle">
                        <size android:width="140.0dip" android:height="48.0dip" />
                        <solid android:color="@color/custom_edittext_bg" />
                        <stroke android:width="1.5dip" android:color="@color/custom_edittext_stroke" />
                        <corners android:radius="10.0dip" />
                    </shape>
                </item>
                <item>
                    <shape android:shape="rectangle">
                        <size android:width="140.0dip" android:height="48.0dip" />
                        <solid android:color="@color/custom_textview_bg" />
                        <stroke android:width="1.5dip" android:color="@color/custom_textview_stroke" />
                        <corners android:radius="10.0dip" />
                    </shape>
                </item>
            </selector>
        """.trimIndent()

        val nextBtnXmlContent = """
            <?xml version="1.0" encoding="utf-8"?>
            <selector xmlns:android="http://schemas.android.com/apk/res/android">
                <item android:state_pressed="true">
                    <shape android:shape="rectangle">
                        <size android:width="140.0dip" android:height="48.0dip" />
                        <solid android:color="@color/custom_next_btn_pressed_bg" />
                        <stroke android:width="1.5dip" android:color="@color/custom_edittext_stroke" />
                        <corners android:radius="10.0dip" />
                    </shape>
                </item>
                <item>
                    <shape android:shape="rectangle">
                        <size android:width="140.0dip" android:height="48.0dip" />
                        <solid android:color="@color/custom_edittext_bg" />
                        <stroke android:width="1.5dip" android:color="@color/custom_edittext_stroke" />
                        <corners android:radius="10.0dip" />
                    </shape>
                </item>
            </selector>
        """.trimIndent()

        listOf("mobile_front", "mobile_fullfront").forEach { name ->
            get("res/drawable/$name.xml").apply {
                parentFile?.mkdirs()
                writeText(frontBtnXmlContent)
            }
        }
        listOf("mobile_next", "mobile_fullnext", "button_meter", "button_spartparts", "mobile_login_button").forEach { name ->
            get("res/drawable/$name.xml").apply {
                parentFile?.mkdirs()
                writeText(nextBtnXmlContent)
            }
        }

        val nightListStyleFile = get("res/drawable-night/listview_style.xml")
        if (!nightListStyleFile.exists()) {
            nightListStyleFile.parentFile?.mkdirs()
            nightListStyleFile.writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <shape xmlns:android="http://schemas.android.com/apk/res/android">
                    <solid android:color="#ff252528" />
                    <corners android:radius="2.0dip" />
                    <padding
                        android:left="5.0dip"
                        android:right="5.0dip" />
                </shape>
                """.trimIndent(),
            )
        }

        // =================================================================
        // 步驟 3 & 4：執行所有 res/layout/*.xml 的 DOM 排版修改（位於 LayoutDomHelper.kt）
        // =================================================================
        applyLayoutDomPatches()

        // =================================================================
        // 步驟 5：修改全局主題底色（明亮淺灰／暗黑深灰）
        // =================================================================
        fun Element.upsertStyleItem(doc: Document, name: String, value: String) {
            val items = getElementsByTagName("item")
            for (j in 0 until items.length) {
                val item = items.item(j) as? Element ?: continue
                if (item.getAttribute("name") == name) {
                    item.textContent = value
                    return
                }
            }
            val newItem = doc.createElement("item").apply {
                setAttribute("name", name)
                textContent = value
            }
            appendChild(newItem)
        }

        if (get("res/values/styles.xml").exists()) {
            document("res/values/styles.xml").use { doc ->
                val styles = doc.getElementsByTagName("style")
                for (i in 0 until styles.length) {
                    val style = styles.item(i) as? Element ?: continue
                    val name = style.getAttribute("name")
                    val parent = style.getAttribute("parent")
                    if (parent.contains("DayNight") || parent.contains("Theme.") || name.contains("Theme")) {
                        style.upsertStyleItem(doc, "android:windowBackground", "@color/custom_app_background")
                        style.upsertStyleItem(doc, "android:colorBackground", "@color/custom_app_background")
                        style.upsertStyleItem(doc, "android:forceDarkAllowed", "false")
                    }
                }
            }
        }

        // =================================================================
        // 步驟 6：移除 ActivityLogin 的 Fullscreen 主題，讓登入頁正常顯示上方狀態列
        // =================================================================
        if (get("AndroidManifest.xml").exists()) {
            document("AndroidManifest.xml").use { doc ->
                val activities = doc.getElementsByTagName("activity")
                for (i in 0 until activities.length) {
                    val activity = activities.item(i) as? Element ?: continue
                    val name = activity.getAttribute("android:name")
                    if (name.endsWith("ActivityLogin")) {
                        val theme = activity.getAttribute("android:theme")
                        if (theme.contains(".Fullscreen", ignoreCase = true)) {
                            activity.setAttribute(
                                "android:theme",
                                theme.replace(".Fullscreen", "", ignoreCase = true),
                            )
                        }
                    }
                }
            }
        }
    }
}
