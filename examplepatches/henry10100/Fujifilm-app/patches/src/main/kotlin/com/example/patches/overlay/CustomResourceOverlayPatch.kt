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

        // 明亮模式與主題基礎色碼（直接修改 APK 原本的 res/values/colors.xml）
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

        // 暗黑模式色碼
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
        val textviewStyleFile = get("res/drawable/textview_style.xml")
        if (textviewStyleFile.exists()) {
            document("res/drawable/textview_style.xml").use { doc ->
                val solid = doc.getElementsByTagName("solid").item(0) as? Element
                solid?.setAttribute("android:color", "@color/custom_textview_bg")

                val stroke = doc.getElementsByTagName("stroke").item(0) as? Element
                stroke?.setAttribute("android:color", "@color/custom_textview_stroke")
            }
        }

        val edittextStyleFile = get("res/drawable/edittext_style.xml")
        if (edittextStyleFile.exists()) {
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
        val icLogoFile = get("res/drawable/ic_logo.xml")
        if (icLogoFile.exists()) {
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
        // 步驟 2.6：將 listview01.png 與 listview02.png 替換為支援深／淺色自動切換的 XML
        // =================================================================
        resDir.listFiles()
            ?.filter { it.isDirectory && (it.name == "drawable" || it.name.startsWith("drawable-")) }
            ?.forEach { dir ->
                dir.resolve("listview01.png").takeIf { it.exists() }?.delete()
                dir.resolve("listview01.9.png").takeIf { it.exists() }?.delete()
                dir.resolve("listview02.png").takeIf { it.exists() }?.delete()
                dir.resolve("listview02.9.png").takeIf { it.exists() }?.delete()
            }

        val listview01Xml = get("res/drawable/listview01.xml")
        listview01Xml.parentFile?.mkdirs()
        listview01Xml.writeText(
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

        val listview02Xml = get("res/drawable/listview02.xml")
        listview02Xml.parentFile?.mkdirs()
        listview02Xml.writeText(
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

        val layoutDir = get("res/layout")
        layoutDir.listFiles()
            ?.filter { it.isFile && it.extension == "xml" && it.readText().contains("@drawable/listview01") }
            ?.forEach { layoutFile ->
                document("res/layout/${layoutFile.name}").use { doc ->
                    val textViews = doc.getElementsByTagName("TextView")
                    for (i in 0 until textViews.length) {
                        val tv = textViews.item(i) as? Element ?: continue
                        tv.setAttribute("android:textColor", "@color/custom_task_value_text")
                    }
                }
            }

        // =================================================================
        // 步驟 3：使用 DOM 局部優化 res/layout/task_detail.xml（保留原始字體大小）
        // =================================================================
        document("res/layout/task_detail.xml").use { doc ->
            val scrollView = doc.documentElement
            scrollView.setAttribute("android:background", "@color/custom_app_background")

            val rootLayout = scrollView.getElementsByTagName("LinearLayout").item(0) as? Element
            rootLayout?.apply {
                setAttribute("android:layout_height", "wrap_content")
                setAttribute("android:background", "@color/custom_app_background")
                setAttribute("android:paddingLeft", "10.0dip")
                setAttribute("android:paddingRight", "10.0dip")
                setAttribute("android:paddingTop", "6.0dip")
                setAttribute("android:paddingBottom", "80.0dip")
            }

            val textViews = doc.getElementsByTagName("TextView")
            for (i in 0 until textViews.length) {
                val tv = textViews.item(i) as? Element ?: continue
                val id = tv.getAttribute("android:id")

                if (id == "@id/gestureTextView") {
                    tv.setAttribute("android:visibility", "gone")
                }

                if (id.isEmpty() && tv.getAttribute("android:text").startsWith("@string/")) {
                    tv.setAttribute("android:textColor", "@color/custom_task_label_text")
                }

                if (id.startsWith("@id/taskDetail_")) {
                    tv.setAttribute("android:paddingLeft", "8.0dip")
                    tv.setAttribute("android:paddingRight", "8.0dip")
                    tv.setAttribute("android:paddingTop", "4.0dip")
                    tv.setAttribute("android:paddingBottom", "4.0dip")
                    tv.setAttribute("android:textColor", "@color/custom_task_value_text")
                }

                if (id == "@id/taskDetail_10") {
                    tv.setAttribute("android:textColor", "@color/custom_task_link_text")
                }
            }

            val rowFirstIds = setOf("@id/taskPlanning", "@id/taskCallAhead", "@id/taskSpareParts")
            val allButtonIds = setOf(
                "@id/taskPlanning", "@id/taskGoing", "@id/taskTimeIn", "@id/taskTimeOut",
                "@id/taskCallAhead", "@id/taskReject", "@id/taskCancel", "@id/cardHistory",
                "@id/taskSpareParts", "@id/taskMeter", "@id/taskMachineCard", "@id/taskDebrief",
            )

            val imageViews = doc.getElementsByTagName("ImageView")
            for (i in 0 until imageViews.length) {
                val iv = imageViews.item(i) as? Element ?: continue
                val id = iv.getAttribute("android:id")
                if (id !in allButtonIds) continue

                iv.setAttribute("android:layout_width", "65.0sp")
                iv.setAttribute("android:layout_height", "65.0sp")
                iv.setAttribute("android:layout_weight", "1.0")
                iv.setAttribute("android:layout_marginTop", "4.0dip")
                iv.setAttribute("android:layout_marginLeft", if (id in rowFirstIds) "0.0dip" else "4.0dip")
                iv.removeAttribute("android:layout_marginRight")

                val rowLayout = iv.parentNode as? Element
                if (rowLayout != null && rowLayout.tagName == "LinearLayout") {
                    rowLayout.setAttribute("android:layout_height", "wrap_content")
                    rowLayout.removeAttribute("android:layout_weight")
                    rowLayout.setAttribute("android:paddingTop", "0.0dip")
                    rowLayout.setAttribute("android:paddingBottom", "0.0dip")
                    rowLayout.setAttribute(
                        "android:layout_marginTop",
                        if (id == "@id/taskPlanning") "8.0dip" else "0.0dip",
                    )
                }
            }
        }

        // =================================================================
        // 步驟 3.5：將相同配色套用至 activity_login.xml、large_item.xml、qrcode.xml、activity_spare.xml、activity_meter.xml、上下一步／抄錶／備品／登入按鈕與 fragment_ftr.xml
        // =================================================================
        val loginFile = get("res/layout/activity_login.xml")
        if (loginFile.exists()) {
            document("res/layout/activity_login.xml").use { doc ->
                val root = doc.documentElement
                root.setAttribute("android:background", "@color/custom_app_background")
                root.setAttribute("android:layout_marginRight", "0.0dip")
                root.setAttribute("android:paddingLeft", "20.0dip")
                root.setAttribute("android:paddingRight", "20.0dip")
                root.setAttribute("android:paddingTop", "32.0dip")
                root.setAttribute("android:paddingBottom", "24.0dip")
                if (root.tagName == "LinearLayout" && root.getAttribute("android:orientation") == "vertical") {
                    root.setAttribute("android:layout_height", "fill_parent")
                    root.setAttribute("android:gravity", "top|center_horizontal")
                }

                val linearLayouts = doc.getElementsByTagName("LinearLayout")
                for (i in 0 until linearLayouts.length) {
                    val ll = linearLayouts.item(i) as? Element ?: continue
                    ll.setAttribute("android:background", "@color/custom_app_background")
                }

                val textViews = doc.getElementsByTagName("TextView")
                for (i in 0 until textViews.length) {
                    val tv = textViews.item(i) as? Element ?: continue
                    tv.setAttribute("android:textColor", "@color/custom_task_label_text")
                }

                var loginIdElement: Element? = null
                val editTexts = doc.getElementsByTagName("EditText")
                for (i in 0 until editTexts.length) {
                    val et = editTexts.item(i) as? Element ?: continue
                    et.setAttribute("android:background", "@drawable/textview_style")
                    et.setAttribute("android:textColor", "@color/custom_task_value_text")
                    et.setAttribute("android:textColorHint", "@color/custom_task_label_text")
                    et.setAttribute("android:paddingLeft", "10.0dip")
                    et.setAttribute("android:paddingRight", "10.0dip")
                    et.setAttribute("android:paddingTop", "8.0dip")
                    et.setAttribute("android:paddingBottom", "8.0dip")

                    et.setAttribute("android:layout_width", "0.0dip")
                    et.setAttribute("android:layout_weight", "1.0")
                    et.setAttribute("android:layout_height", "wrap_content")
                    et.setAttribute("android:minHeight", "44.0dip")
                    et.setAttribute("android:gravity", "left|center_vertical")
                    et.setAttribute("android:layout_gravity", "center_vertical")
                    et.setAttribute("android:layout_marginLeft", "0.0dip")
                    et.setAttribute("android:layout_marginRight", "0.0dip")
                    et.setAttribute("android:layout_marginTop", "0.0dip")
                    et.setAttribute("android:layout_marginBottom", "0.0dip")

                    val row = et.parentNode as? Element
                    if (row != null && row.tagName == "LinearLayout") {
                        row.setAttribute("android:layout_width", "fill_parent")
                        row.setAttribute("android:layout_height", "wrap_content")
                        row.setAttribute("android:baselineAligned", "false")
                        row.setAttribute("android:layout_marginLeft", "15.0dip")
                        row.setAttribute("android:layout_marginRight", "15.0dip")
                        row.setAttribute("android:layout_marginTop", "0.0dip")
                        row.setAttribute("android:layout_marginBottom", "12.0dip")
                        row.setAttribute("android:paddingLeft", "0.0dip")
                        row.setAttribute("android:paddingRight", "0.0dip")
                        row.setAttribute("android:paddingTop", "0.0dip")
                        row.setAttribute("android:paddingBottom", "0.0dip")
                        row.setAttribute("android:gravity", "center_vertical")

                        val rowLabels = row.getElementsByTagName("TextView")
                        for (j in 0 until rowLabels.length) {
                            val labelTv = rowLabels.item(j) as? Element ?: continue
                            labelTv.setAttribute("android:layout_width", "wrap_content")
                            labelTv.setAttribute("android:layout_height", "wrap_content")
                            labelTv.removeAttribute("android:layout_weight")
                            labelTv.setAttribute("android:gravity", "left|center_vertical")
                            labelTv.setAttribute("android:layout_gravity", "center_vertical")
                            labelTv.setAttribute("android:paddingLeft", "0.0dip")
                            labelTv.setAttribute("android:paddingRight", "0.0dip")
                            labelTv.setAttribute("android:paddingTop", "0.0dip")
                            labelTv.setAttribute("android:paddingBottom", "0.0dip")
                            labelTv.setAttribute("android:layout_marginLeft", "0.0dip")
                            labelTv.setAttribute("android:layout_marginRight", "12.0dip")
                            labelTv.setAttribute("android:layout_marginTop", "0.0dip")
                            labelTv.setAttribute("android:layout_marginBottom", "0.0dip")
                        }
                    }

                    when (et.getAttribute("android:id")) {
                        "@id/loginId" -> {
                            loginIdElement = et
                            et.setAttribute("android:autofillHints", "username")
                            et.setAttribute("android:importantForAutofill", "yes")
                        }
                        "@id/loginPwd" -> {
                            et.setAttribute("android:autofillHints", "password")
                            et.setAttribute("android:importantForAutofill", "yes")
                        }
                    }
                }

                val imageViews = doc.getElementsByTagName("ImageView")
                for (i in 0 until imageViews.length) {
                    val iv = imageViews.item(i) as? Element ?: continue
                    val id = iv.getAttribute("android:id")
                    val src = iv.getAttribute("android:src")

                    if (id == "@id/cameraImageView" || src == "@drawable/mobile_login") {
                        iv.setAttribute("android:src", "@drawable/ic_logo")
                        iv.setAttribute("android:layout_width", "fill_parent")
                        iv.setAttribute("android:layout_height", "120.0dip")
                        iv.setAttribute("android:scaleType", "fitCenter")
                        iv.setAttribute("android:paddingLeft", "32.0dip")
                        iv.setAttribute("android:paddingRight", "32.0dip")
                        iv.setAttribute("android:layout_marginTop", "8.0dip")
                        // 平衡鍵盤彈出與收合高度，確保登入按鈕不被鍵盤遮擋
                        iv.setAttribute("android:layout_marginBottom", "95.0dip")
                    } else if (src == "@drawable/mobile_login_alert") {
                        iv.setAttribute("android:visibility", "gone")
                    }
                }

                // 移除先前插入的 login_top_spacer，下方保持完全留白
                val existingViews = doc.getElementsByTagName("View")
                for (i in existingViews.length - 1 downTo 0) {
                    val v = existingViews.item(i) as? Element ?: continue
                    if (v.getAttribute("tag") == "login_top_spacer") {
                        v.parentNode?.removeChild(v)
                    }
                }
            }
        }

        val largeItemFile = get("res/layout/large_item.xml")
        if (largeItemFile.exists()) {
            document("res/layout/large_item.xml").use { doc ->
                val scrollView = doc.documentElement
                scrollView.setAttribute("android:background", "@color/custom_app_background")

                val rootLayout = scrollView.getElementsByTagName("LinearLayout").item(0) as? Element
                rootLayout?.apply {
                    setAttribute("android:background", "@color/custom_app_background")
                    setAttribute("android:paddingLeft", "10.0dip")
                    setAttribute("android:paddingRight", "10.0dip")
                    setAttribute("android:paddingTop", "6.0dip")
                    setAttribute("android:paddingBottom", "80.0dip")
                }

                val textViews = doc.getElementsByTagName("TextView")
                for (i in 0 until textViews.length) {
                    val tv = textViews.item(i) as? Element ?: continue
                    val id = tv.getAttribute("android:id")

                    if (id == "@id/blankView") {
                        tv.setAttribute("android:visibility", "gone")
                    }

                    if (id.isEmpty() && tv.getAttribute("android:text").startsWith("@string/")) {
                        tv.setAttribute("android:textColor", "@color/custom_task_label_text")
                    }

                    if (id.startsWith("@id/large_data_")) {
                        tv.setAttribute("android:paddingLeft", "8.0dip")
                        tv.setAttribute("android:paddingRight", "8.0dip")
                        tv.setAttribute("android:paddingTop", "4.0dip")
                        tv.setAttribute("android:paddingBottom", "4.0dip")
                        tv.setAttribute("android:textColor", "@color/custom_task_value_text")
                    }
                }

                val editTexts = doc.getElementsByTagName("EditText")
                for (i in 0 until editTexts.length) {
                    val et = editTexts.item(i) as? Element ?: continue
                    et.setAttribute("android:paddingLeft", "8.0dip")
                    et.setAttribute("android:paddingRight", "8.0dip")
                    et.setAttribute("android:paddingTop", "4.0dip")
                    et.setAttribute("android:paddingBottom", "4.0dip")
                    et.setAttribute("android:textColor", "@color/custom_task_value_text")
                    et.setAttribute("android:textColorHint", "@color/custom_task_label_text")
                }
            }
        }

        val qrcodeFile = get("res/layout/qrcode.xml")
        if (qrcodeFile.exists()) {
            document("res/layout/qrcode.xml").use { doc ->
                val rootLayout = doc.documentElement
                rootLayout.setAttribute("android:background", "@color/custom_app_background")
                rootLayout.setAttribute("android:paddingLeft", "10.0dip")
                rootLayout.setAttribute("android:paddingRight", "10.0dip")
                rootLayout.setAttribute("android:paddingTop", "6.0dip")
                rootLayout.setAttribute("android:paddingBottom", "80.0dip")

                val textViews = doc.getElementsByTagName("TextView")
                for (i in 0 until textViews.length) {
                    val tv = textViews.item(i) as? Element ?: continue
                    val id = tv.getAttribute("android:id")

                    if (id == "@id/qrcode_00" || (id.isEmpty() && tv.getAttribute("android:text").startsWith("@string/"))) {
                        tv.setAttribute("android:textColor", "@color/custom_task_label_text")
                    }

                    if (id.startsWith("@id/qrcode_") && id != "@id/qrcode_00") {
                        tv.setAttribute("android:paddingLeft", "8.0dip")
                        tv.setAttribute("android:paddingRight", "8.0dip")
                        tv.setAttribute("android:paddingTop", "4.0dip")
                        tv.setAttribute("android:paddingBottom", "4.0dip")
                        tv.setAttribute("android:textColor", "@color/custom_task_value_text")
                    }
                }
            }
        }

        // 優化 activity_spare.xml：讓文字與輸入框和螢幕邊緣保持適當空間
        val spareFile = get("res/layout/activity_spare.xml")
        if (spareFile.exists()) {
            document("res/layout/activity_spare.xml").use { doc ->
                val scrollView = doc.documentElement
                scrollView.setAttribute("android:background", "@color/custom_app_background")

                val rootLayout = scrollView.getElementsByTagName("LinearLayout").item(0) as? Element
                rootLayout?.apply {
                    setAttribute("android:background", "@color/custom_app_background")
                    setAttribute("android:paddingLeft", "12.0dip")
                    setAttribute("android:paddingRight", "12.0dip")
                    setAttribute("android:paddingTop", "8.0dip")
                    setAttribute("android:paddingBottom", "80.0dip")
                }
            }
        }

        // 優化 activity_meter.xml：關閉 baselineAligned 徹底解決底部裁切，並將右側輸入框設為淡藍底
        val meterFile = get("res/layout/activity_meter.xml")
        if (meterFile.exists()) {
            document("res/layout/activity_meter.xml").use { doc ->
                val root = doc.documentElement
                root.setAttribute("android:background", "@color/custom_app_background")

                val container = if (root.tagName == "ScrollView") {
                    root.getElementsByTagName("LinearLayout").item(0) as? Element
                } else {
                    root
                }
                container?.apply {
                    setAttribute("android:background", "@color/custom_app_background")
                    setAttribute("android:paddingLeft", "12.0dip")
                    setAttribute("android:paddingRight", "12.0dip")
                    setAttribute("android:paddingTop", "8.0dip")
                    setAttribute("android:paddingBottom", "80.0dip")
                }

                // 1. 處理每一列的橫向 LinearLayout：關閉 baselineAligned 並統一由外層控制間距
                val linearLayouts = doc.getElementsByTagName("LinearLayout")
                for (i in 0 until linearLayouts.length) {
                    val row = linearLayouts.item(i) as? Element ?: continue
                    if (row.getAttribute("android:orientation") == "horizontal") {
                        row.setAttribute("android:layout_height", "wrap_content")
                        row.setAttribute("android:baselineAligned", "false")
                        row.setAttribute("android:gravity", "center_vertical")
                        row.setAttribute("android:layout_marginTop", "10.0dip")
                    }
                }

                // 2. 移除左側項目名稱（meterName_XX）各自的 marginTop，確保垂直置中
                val textViews = doc.getElementsByTagName("TextView")
                for (i in 0 until textViews.length) {
                    val tv = textViews.item(i) as? Element ?: continue
                    val id = tv.getAttribute("android:id")
                    if (id.startsWith("@id/meterName_")) {
                        tv.removeAttribute("android:layout_marginTop")
                        tv.setAttribute("android:gravity", "right|center_vertical")
                        tv.setAttribute("android:textColor", "@color/custom_task_label_text")
                    }
                }

                // 3. 統一所有輸入框高度、字體與內距，並將右側可編輯框設為淡藍底
                val editTexts = doc.getElementsByTagName("EditText")
                for (i in 0 until editTexts.length) {
                    val et = editTexts.item(i) as? Element ?: continue
                    et.removeAttribute("android:layout_marginTop")
                    et.setAttribute("android:layout_width", "0.0dip")
                    et.setAttribute("android:layout_weight", "1.0")
                    et.setAttribute("android:layout_height", "wrap_content")
                    et.setAttribute("android:minHeight", "48.0dip")
                    et.setAttribute("android:gravity", "right|center_vertical")
                    et.setAttribute("android:textSize", "22.0sp")
                    et.setAttribute("android:paddingLeft", "8.0dip")
                    et.setAttribute("android:paddingRight", "8.0dip")
                    et.setAttribute("android:paddingTop", "6.0dip")
                    et.setAttribute("android:paddingBottom", "6.0dip")
                    et.setAttribute("android:textColor", "@color/custom_task_value_text")
                    et.setAttribute("android:textColorHint", "@color/custom_task_label_text")

                    if (et.getAttribute("android:id").startsWith("@id/meterValue_")) {
                        et.setAttribute("android:background", "@drawable/edittext_style")
                    }
                }
            }
        }

        // 建立單選按鈕切換狀態背景（選中時藍框高亮、未選中為一般資料框）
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

        // 建立「更新行程」按鈕背景（支援按下時高亮回饋）
        val customRefreshBgFile = get("res/drawable/custom_refresh_btn_bg.xml")
        customRefreshBgFile.parentFile?.mkdirs()
        customRefreshBgFile.writeText(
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

        // 1. 刪除所有 drawable 資料夾內的舊版上下一步、儲存抄錶、儲存備品與登入按鈕 PNG
        val navDrawables = listOf(
            "mobile_front",
            "mobile_next",
            "mobile_fullfront",
            "mobile_fullnext",
            "button_meter",
            "button_spartparts",
            "mobile_login_button",
        )
        resDir.listFiles()
            ?.filter { it.isDirectory && (it.name == "drawable" || it.name.startsWith("drawable-")) }
            ?.forEach { dir ->
                navDrawables.forEach { name ->
                    dir.resolve("$name.png").takeIf { it.exists() }?.delete()
                }
            }

        // 2. 建立支援深／淺色自動切換的按鈕背景 XML（加上預設尺寸防止縮成 0dp）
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

        // 3. 處理所有包含上下一步／儲存抄錶／儲存備品／登入按鈕的頁面（明確包含已知頁面 + 自動掃描其餘頁面 + 底部防遮擋留白）
        val targetLayoutNames = linkedSetOf(
            "activity_login.xml",
            "fragment_labor.xml",
            "fragment_ftr.xml",
            "fragment_epbb_reply.xml",
            "fragment_paper_notes.xml",
            "fragment_supermarket.xml",
            "meter.xml",
            "activity_meter.xml",
            "fragment_meter.xml",
            "activity_spare.xml",
        )
        layoutDir.listFiles()
            ?.filter { it.isFile && it.extension == "xml" }
            ?.forEach { targetLayoutNames.add(it.name) }

        targetLayoutNames.forEach { fileName ->
            val layoutPath = "res/layout/$fileName"
            if (!get(layoutPath).exists()) return@forEach

            document(layoutPath).use { doc ->
                val navTargets = mutableListOf<Array<Any>>()
                val imageViews = doc.getElementsByTagName("ImageView")

                for (i in 0 until imageViews.length) {
                    val iv = imageViews.item(i) as? Element ?: continue
                    val src = iv.getAttribute("android:src")
                    val bg = iv.getAttribute("android:background")
                    val id = iv.getAttribute("android:id")

                    // 隱藏 activity_spare.xml 最底下的第二顆「儲存備品資訊」按鈕，並不產生外層文字
                    if (id == "@id/spareMoreBtn") {
                        iv.setAttribute("android:visibility", "gone")
                        continue
                    }

                    when {
                        src == "@drawable/mobile_fullfront" || bg == "@drawable/mobile_fullfront" ->
                            navTargets.add(arrayOf(iv, "← 上一步", "@color/custom_task_value_text", true))
                        src == "@drawable/mobile_fullnext" || bg == "@drawable/mobile_fullnext" || id == "@id/laborNextBtn" ->
                            navTargets.add(arrayOf(iv, "下一步 →", "@color/custom_task_value_text", true))
                        src == "@drawable/mobile_front" || bg == "@drawable/mobile_front" || id == "@id/ftrFrontBtn" ->
                            navTargets.add(arrayOf(iv, "← 上一步", "@color/custom_task_value_text", false))
                        src == "@drawable/mobile_next" || bg == "@drawable/mobile_next" || id == "@id/ftrNextBtn" ->
                            navTargets.add(arrayOf(iv, "下一步 →", "@color/custom_task_value_text", false))
                        src == "@drawable/button_meter" || bg == "@drawable/button_meter" || id == "@id/meterBtn" ->
                            navTargets.add(arrayOf(iv, "儲存抄錶作業", "@color/custom_task_value_text", true))
                        src == "@drawable/button_spartparts" || bg == "@drawable/button_spartparts" || id == "@id/spareBtn" ->
                            navTargets.add(arrayOf(iv, "儲存備品資訊", "@color/custom_task_value_text", true))
                        src == "@drawable/mobile_login_button" || bg == "@drawable/mobile_login_button" || id == "@id/submitLogin" ->
                            navTargets.add(arrayOf(iv, "登入", "@color/custom_task_value_text", true))
                    }
                }

                if (navTargets.isEmpty()) return@use

                // 若根節點是 ScrollView，將底部留白加在內層 LinearLayout，徹底避免按鈕被導覽列遮擋
                val root = doc.documentElement
                if (root.tagName == "ScrollView") {
                    val innerLayout = root.getElementsByTagName("LinearLayout").item(0) as? Element
                    innerLayout?.setAttribute("android:paddingBottom", "80.0dip")
                } else if (fileName != "activity_login.xml") {
                    root.setAttribute("android:paddingBottom", "80.0dip")
                    root.setAttribute("android:clipToPadding", "false")
                }

                navTargets.forEach { target ->
                    val btn = target[0] as Element
                    val label = target[1] as String
                    val textColor = target[2] as String
                    val isFullWidth = target[3] as Boolean
                    val isLargeSaveBtn = label == "儲存抄錶作業" || label == "儲存備品資訊"
                    val parent = btn.parentNode as? Element ?: return@forEach

                    val hasWeight = btn.getAttribute("android:layout_weight").isNotEmpty()
                    val origMarginTop = btn.getAttribute("android:layout_marginTop").ifEmpty { "20.0dip" }

                    val frame = doc.createElement("FrameLayout").apply {
                        when {
                            isFullWidth -> {
                                setAttribute("android:layout_width", "fill_parent")
                                val horizontalMargin = when {
                                    isLargeSaveBtn -> "0.0dip"
                                    label == "登入" -> "15.0dip"
                                    else -> "10.0dip"
                                }
                                setAttribute("android:layout_marginLeft", horizontalMargin)
                                setAttribute("android:layout_marginRight", horizontalMargin)
                            }
                            hasWeight -> {
                                setAttribute("android:layout_width", "0.0dip")
                                setAttribute("android:layout_weight", btn.getAttribute("android:layout_weight"))
                            }
                            else -> {
                                setAttribute("android:layout_width", "140.0dip")
                            }
                        }
                        setAttribute("android:layout_height", if (isLargeSaveBtn) "58.0dip" else "48.0dip")
                        setAttribute("android:layout_marginTop", origMarginTop)
                        setAttribute("android:layout_marginBottom", "20.0dip")
                        if (!isFullWidth) {
                            if (label.contains("上一步")) {
                                setAttribute("android:layout_marginRight", "6.0dip")
                            } else {
                                setAttribute("android:layout_marginLeft", "6.0dip")
                            }
                        }
                    }

                    parent.replaceChild(frame, btn)
                    btn.setAttribute("android:layout_width", "fill_parent")
                    btn.setAttribute("android:layout_height", "fill_parent")
                    btn.setAttribute("android:padding", "0.0dip")
                    btn.removeAttribute("android:layout_weight")
                    btn.removeAttribute("android:layout_marginTop")
                    btn.removeAttribute("android:layout_marginBottom")
                    btn.removeAttribute("android:layout_marginLeft")
                    btn.removeAttribute("android:layout_marginRight")
                    btn.setAttribute("android:scaleType", "fitXY")
                    frame.appendChild(btn)

                    val tv = doc.createElement("TextView").apply {
                        setAttribute("android:layout_width", "fill_parent")
                        setAttribute("android:layout_height", "fill_parent")
                        setAttribute("android:gravity", "center")
                        setAttribute("android:text", label)
                        setAttribute("android:textSize", if (isLargeSaveBtn) "20.0sp" else "18.0sp")
                        setAttribute("android:textStyle", "bold")
                        setAttribute("android:textColor", textColor)
                        setAttribute("android:clickable", "false")
                        setAttribute("android:focusable", "false")
                    }
                    frame.appendChild(tv)
                }
            }
        }

        val ftrFile = get("res/layout/fragment_ftr.xml")
        if (ftrFile.exists()) {
            document("res/layout/fragment_ftr.xml").use { doc ->
                val ftrTextSize = "18.0sp" // 若要再更大可直接改 "20.0sp"

                val scrollView = doc.documentElement
                scrollView.setAttribute("android:background", "@color/custom_app_background")

                val rootLayout = scrollView.getElementsByTagName("LinearLayout").item(0) as? Element
                rootLayout?.apply {
                    setAttribute("android:layout_height", "wrap_content")
                    setAttribute("android:background", "@color/custom_app_background")
                    setAttribute("android:paddingLeft", "10.0dip")
                    setAttribute("android:paddingRight", "10.0dip")
                    setAttribute("android:paddingTop", "6.0dip")
                    setAttribute("android:paddingBottom", "80.0dip")
                }

                // 1. 統一 TextView（左側標題靠左對齊、資料框與連結字放大）
                val valueTextIds = setOf("@id/debriefFtr_03", "@id/debriefFtr_04")
                val textViews = doc.getElementsByTagName("TextView")
                for (i in 0 until textViews.length) {
                    val tv = textViews.item(i) as? Element ?: continue
                    val id = tv.getAttribute("android:id")

                    val widthAttr = tv.getAttribute("android:layout_width")
                    if (widthAttr.startsWith("95") || tv.getAttribute("android:gravity").contains("right")) {
                        tv.setAttribute("android:layout_width", "84.0dip")
                        tv.setAttribute("android:gravity", "left")
                    }

                    when {
                        id == "@id/debriefFtr_00" -> {
                            tv.setAttribute("android:visibility", "gone")
                        }
                        id.startsWith("@id/debriefFtr_name_") ||
                            id == "@id/msg" ||
                            (id.isEmpty() && tv.getAttribute("android:text").startsWith("@string/")) -> {
                            tv.setAttribute("android:textSize", ftrTextSize)
                            tv.setAttribute("android:textColor", "@color/custom_task_label_text")
                            if (id == "@id/msg") {
                                tv.setAttribute("android:layout_marginTop", "16.0dip")
                                tv.setAttribute("android:layout_marginBottom", "4.0dip")
                            }
                        }
                        id in valueTextIds -> {
                            tv.setAttribute("android:textSize", ftrTextSize)
                            tv.setAttribute("android:textColor", "@color/custom_task_value_text")
                            tv.setAttribute("android:paddingLeft", "8.0dip")
                            tv.setAttribute("android:paddingRight", "8.0dip")
                            tv.setAttribute("android:paddingTop", "4.0dip")
                            tv.setAttribute("android:paddingBottom", "4.0dip")
                        }
                        id == "@id/debriefFtr_09" -> {
                            tv.setAttribute("android:textSize", ftrTextSize)
                            tv.setAttribute("android:textColor", "@color/custom_task_link_text")
                            tv.setAttribute("android:paddingLeft", "8.0dip")
                            tv.setAttribute("android:paddingRight", "8.0dip")
                            tv.setAttribute("android:paddingTop", "6.0dip")
                            tv.setAttribute("android:paddingBottom", "6.0dip")
                        }
                    }
                }

                // 2. 統一 EditText（內距、字色、放大字體與對齊）
                val editTexts = doc.getElementsByTagName("EditText")
                for (i in 0 until editTexts.length) {
                    val et = editTexts.item(i) as? Element ?: continue
                    val id = et.getAttribute("android:id")
                    et.setAttribute("android:textSize", ftrTextSize)
                    et.setAttribute("android:textColor", "@color/custom_task_value_text")
                    et.setAttribute("android:textColorHint", "@color/custom_task_label_text")
                    et.setAttribute("android:paddingLeft", "8.0dip")
                    et.setAttribute("android:paddingRight", "8.0dip")
                    et.setAttribute("android:paddingTop", "4.0dip")
                    et.setAttribute("android:paddingBottom", "4.0dip")

                    if (id == "@id/debriefFtr_01" || id == "@id/debriefFtr_02") {
                        et.setAttribute("android:layout_width", "0.0dip")
                    }
                    if (id == "@id/debriefFtr_07" || id == "@id/debriefFtr_08") {
                        et.setAttribute("android:gravity", "top|left")
                        et.setAttribute("android:layout_height", "112.0dip")
                    }
                }

                // 3. 將「使用工具」(@id/has, @id/yes, @id/no) 合併為單列三格切換按鈕並同步放大
                var hasBtn: Element? = null
                var yesBtn: Element? = null
                var noBtn: Element? = null

                val radioButtons = doc.getElementsByTagName("RadioButton")
                for (i in 0 until radioButtons.length) {
                    val rb = radioButtons.item(i) as? Element ?: continue
                    when (rb.getAttribute("android:id")) {
                        "@id/has" -> hasBtn = rb
                        "@id/yes" -> yesBtn = rb
                        "@id/no" -> noBtn = rb
                        "@id/issue_yes", "@id/issue_no" -> {
                            rb.setAttribute("android:button", "@null")
                            rb.setAttribute("android:background", "@drawable/custom_radio_btn_bg")
                            rb.setAttribute("android:gravity", "center")
                            rb.setAttribute("android:textSize", ftrTextSize)
                            rb.setAttribute("android:textColor", "@color/custom_task_value_text")
                            rb.setAttribute("android:layout_width", "0.0dip")
                            rb.setAttribute("android:minHeight", "0.0dip")
                            rb.setAttribute("android:layout_height", "40.0dip")
                            rb.setAttribute("android:paddingLeft", "6.0dip")
                            rb.setAttribute("android:paddingRight", "6.0dip")
                        }
                    }
                }

                if (hasBtn != null && yesBtn != null && noBtn != null) {
                    val firstRow = hasBtn.parentNode as? Element
                    val secondRow = noBtn.parentNode as? Element
                    if (firstRow != null && secondRow != null && firstRow != secondRow) {
                        secondRow.removeChild(noBtn)
                        firstRow.appendChild(noBtn)
                        secondRow.parentNode?.removeChild(secondRow)
                    }

                    listOf(
                        hasBtn to "1.2",
                        yesBtn to "1.2",
                        noBtn to "0.7",
                    ).forEach { (rb, weight) ->
                        rb.setAttribute("android:button", "@null")
                        rb.setAttribute("android:background", "@drawable/custom_radio_btn_bg")
                        rb.setAttribute("android:gravity", "center")
                        rb.setAttribute("android:textSize", "16.0sp")
                        rb.setAttribute("android:textColor", "@color/custom_task_value_text")
                        rb.setAttribute("android:layout_width", "0.0dip")
                        rb.setAttribute("android:layout_weight", weight)
                        rb.setAttribute("android:minHeight", "0.0dip")
                        rb.setAttribute("android:layout_height", "40.0dip")
                        rb.setAttribute("android:layout_marginTop", "5.0dip")
                        rb.setAttribute("android:paddingLeft", "4.0dip")
                        rb.setAttribute("android:paddingRight", "4.0dip")
                    }
                }
            }
        }

        // =================================================================
        // 步驟 4：優化 activity_main.xml、tab2.xml、main.xml、listview_item.xml 與 notice_item.xml
        // =================================================================
        val activityMainFile = get("res/layout/activity_main.xml")
        if (activityMainFile.exists()) {
            document("res/layout/activity_main.xml").use { doc ->
                (doc.documentElement as? Element)?.setAttribute("android:paddingTop", "0.0dip")
            }
        }

        listOf("res/layout/tab2.xml", "res/layout/main.xml").forEach { layoutPath ->
            val layoutFile = get(layoutPath)
            if (layoutFile.exists()) {
                document(layoutPath).use { doc ->
                    (doc.documentElement as? Element)?.setAttribute(
                        "android:background",
                        "@color/custom_app_background",
                    )

                    val radioButtons = doc.getElementsByTagName("RadioButton")
                    for (i in 0 until radioButtons.length) {
                        val rb = radioButtons.item(i) as? Element ?: continue
                        when (rb.getAttribute("android:id")) {
                            "@id/record" -> {
                                rb.setAttribute("android:visibility", "gone")
                            }
                            "@id/page" -> {
                                rb.setAttribute("android:button", "@null")
                                rb.setAttribute("android:text", "更新行程")
                                rb.setAttribute("android:textSize", "16.0sp")
                                rb.setAttribute("android:textColor", "@color/custom_task_value_text")
                                rb.setAttribute("android:background", "@drawable/custom_refresh_btn_bg")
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
                            else -> {
                                rb.setAttribute("android:textColor", "@color/custom_task_label_text")
                            }
                        }
                    }

                    val textViews = doc.getElementsByTagName("TextView")
                    for (i in 0 until textViews.length) {
                        val tv = textViews.item(i) as? Element ?: continue
                        if (tv.getAttribute("android:id") == "@id/loadingTime") {
                            tv.setAttribute("android:textSize", "16.0sp")
                            tv.setAttribute("android:textColor", "@color/custom_task_value_text")
                            tv.setAttribute("android:gravity", "right|center_vertical")
                            tv.setAttribute("android:layout_gravity", "center_vertical")

                            val rowLayout = tv.parentNode as? Element
                            if (rowLayout != null &&
                                rowLayout.tagName == "LinearLayout" &&
                                rowLayout.getAttribute("android:orientation") == "horizontal"
                            ) {
                                rowLayout.setAttribute("android:gravity", "center_vertical")
                                rowLayout.setAttribute("android:baselineAligned", "false")
                            }
                        }
                    }

                    listOf("ListView", "ExpandableListView").forEach { tagName ->
                        val lists = doc.getElementsByTagName(tagName)
                        for (i in 0 until lists.length) {
                            val list = lists.item(i) as? Element ?: continue
                            list.setAttribute("android:paddingBottom", "72.0dip")
                            list.setAttribute("android:clipToPadding", "false")
                        }
                    }
                }
            }
        }

        val listItemFile = get("res/layout/listview_item.xml")
        if (listItemFile.exists()) {
            document("res/layout/listview_item.xml").use { doc ->
                val itemTextIds = setOf("@id/custName", "@id/srType", "@id/custAddr")
                val textViews = doc.getElementsByTagName("TextView")
                for (i in 0 until textViews.length) {
                    val tv = textViews.item(i) as? Element ?: continue
                    if (tv.getAttribute("android:id") in itemTextIds) {
                        tv.setAttribute("android:textColor", "@color/custom_task_value_text")
                    }
                }
            }
        }

        val noticeItemFile = get("res/layout/notice_item.xml")
        if (noticeItemFile.exists()) {
            document("res/layout/notice_item.xml").use { doc ->
                val rootLayout = doc.documentElement
                rootLayout.setAttribute("android:paddingTop", "6.0dip")
                rootLayout.setAttribute("android:paddingBottom", "6.0dip")
                rootLayout.setAttribute("android:paddingRight", "8.0dip")
                rootLayout.setAttribute("android:forceDarkAllowed", "false")

                val textViews = doc.getElementsByTagName("TextView")
                for (i in 0 until textViews.length) {
                    val tv = textViews.item(i) as? Element ?: continue
                    if (tv.getAttribute("android:id") == "@id/noticeContent") {
                        tv.setAttribute("android:textColor", "@color/custom_task_value_text")
                    }
                }
            }
        }

        val noticeLayoutFile = get("res/layout/notice.xml")
        if (noticeLayoutFile.exists()) {
            document("res/layout/notice.xml").use { doc ->
                val root = doc.documentElement
                root.setAttribute("android:background", "@color/custom_app_background")
                root.setAttribute("android:paddingLeft", "0.0dip")
                root.setAttribute("android:paddingRight", "0.0dip")
                root.setAttribute("android:paddingStart", "0.0dip")
                root.setAttribute("android:paddingEnd", "0.0dip")

                val listViews = doc.getElementsByTagName("ListView")
                for (i in 0 until listViews.length) {
                    val lv = listViews.item(i) as? Element ?: continue
                    lv.setAttribute("android:layout_marginLeft", "0.0dip")
                    lv.setAttribute("android:layout_marginRight", "0.0dip")
                    lv.setAttribute("android:layout_marginStart", "0.0dip")
                    lv.setAttribute("android:layout_marginEnd", "0.0dip")
                    lv.setAttribute("android:paddingLeft", "0.0dip")
                    lv.setAttribute("android:paddingRight", "0.0dip")
                    lv.setAttribute("android:paddingBottom", "72.0dip")
                    lv.setAttribute("android:clipToPadding", "false")
                }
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

        val stylesFile = get("res/values/styles.xml")
        if (stylesFile.exists()) {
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
        val manifestFile = get("AndroidManifest.xml")
        if (manifestFile.exists()) {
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
