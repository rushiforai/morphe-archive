package com.example.patches.overlay

import app.morphe.patcher.patch.ResourcePatchContext
import org.w3c.dom.Element

internal fun ResourcePatchContext.applyLayoutDomPatches() {
    patchListView01TextColors()
    patchTaskDetailLayout()
    patchLoginLayout()
    patchLargeItemLayout()
    patchQrCodeLayout()
    patchSpareLayout()
    patchMeterLayout()
    patchNavigationButtons()
    patchFtrLayout()
    patchOtherDebriefFragments()
    patchMainAndNoticeLayouts()
}

private fun ResourcePatchContext.patchListView01TextColors() {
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
}

private fun ResourcePatchContext.patchTaskDetailLayout() {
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
}

private fun ResourcePatchContext.patchLoginLayout() {
    if (!get("res/layout/activity_login.xml").exists()) return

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
                iv.setAttribute("android:layout_marginBottom", "95.0dip")
            } else if (src == "@drawable/mobile_login_alert") {
                iv.setAttribute("android:visibility", "gone")
            }
        }

        val existingViews = doc.getElementsByTagName("View")
        for (i in existingViews.length - 1 downTo 0) {
            val v = existingViews.item(i) as? Element ?: continue
            if (v.getAttribute("tag") == "login_top_spacer") {
                v.parentNode?.removeChild(v)
            }
        }

        // 預設加上滿版「登入中...」遮罩（若有套用 DirectLoginPatch，會在 finalize 階段自動設為 gone）
        val oldRoot = doc.documentElement
        val frameRoot = doc.createElement("FrameLayout").apply {
            setAttribute("xmlns:android", "http://schemas.android.com/apk/res/android")
            setAttribute("android:layout_width", "fill_parent")
            setAttribute("android:layout_height", "fill_parent")
            setAttribute("android:background", "@color/custom_app_background")
        }

        doc.replaceChild(frameRoot, oldRoot)
        frameRoot.appendChild(oldRoot)

        val overlay = doc.createElement("LinearLayout").apply {
            setAttribute("android:id", "@+id/custom_logging_in_overlay")
            setAttribute("android:layout_width", "fill_parent")
            setAttribute("android:layout_height", "fill_parent")
            setAttribute("android:orientation", "vertical")
            setAttribute("android:gravity", "center")
            setAttribute("android:background", "@color/custom_app_background")
            setAttribute("android:clickable", "true")
            setAttribute("android:focusable", "true")
        }

        val progressBar = doc.createElement("ProgressBar").apply {
            setAttribute("android:layout_width", "wrap_content")
            setAttribute("android:layout_height", "wrap_content")
            setAttribute("android:layout_marginBottom", "16.0dip")
        }

        val loadingText = doc.createElement("TextView").apply {
            setAttribute("android:layout_width", "wrap_content")
            setAttribute("android:layout_height", "wrap_content")
            setAttribute("android:text", "登入中...")
            setAttribute("android:textSize", "20.0sp")
            setAttribute("android:textStyle", "bold")
            setAttribute("android:textColor", "@color/custom_task_value_text")
        }

        overlay.appendChild(progressBar)
        overlay.appendChild(loadingText)
        frameRoot.appendChild(overlay)
    }
}

private fun ResourcePatchContext.patchLargeItemLayout() {
    if (!get("res/layout/large_item.xml").exists()) return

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

private fun ResourcePatchContext.patchQrCodeLayout() {
    if (!get("res/layout/qrcode.xml").exists()) return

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

private fun ResourcePatchContext.patchSpareLayout() {
    if (!get("res/layout/activity_spare.xml").exists()) return

    document("res/layout/activity_spare.xml").use { doc ->
        val scrollView = doc.documentElement
        scrollView.setAttribute("android:background", "@color/custom_app_background")

        val rootLayout = scrollView.getElementsByTagName("LinearLayout").item(0) as? Element
        rootLayout?.apply {
            setAttribute("android:layout_height", "wrap_content")
            setAttribute("android:background", "@color/custom_app_background")
            setAttribute("android:paddingLeft", "12.0dip")
            setAttribute("android:paddingRight", "12.0dip")
            setAttribute("android:paddingTop", "8.0dip")
            setAttribute("android:paddingBottom", "16.0dip")
        }

        // 找出 @id/spareBtn 所屬的 rootLayout 直接子節點，並隱藏它之後的所有殘留元件（含 spareMoreBtn 容器或空白佔位）
        if (rootLayout != null) {
            var spareBtnElement: Element? = null
            val imageViews = doc.getElementsByTagName("ImageView")
            for (i in 0 until imageViews.length) {
                val iv = imageViews.item(i) as? Element ?: continue
                if (iv.getAttribute("android:id") == "@id/spareBtn") {
                    spareBtnElement = iv
                    break
                }
            }

            var spareBtnDirectChild: Element? = spareBtnElement
            while (spareBtnDirectChild != null && spareBtnDirectChild.parentNode != rootLayout) {
                spareBtnDirectChild = spareBtnDirectChild.parentNode as? Element
            }

            if (spareBtnDirectChild != null) {
                var next = spareBtnDirectChild.nextSibling
                while (next != null) {
                    if (next is Element) {
                        next.setAttribute("android:visibility", "gone")
                    }
                    next = next.nextSibling
                }
            }
        }
    }
}

private fun ResourcePatchContext.patchMeterLayout() {
    if (!get("res/layout/activity_meter.xml").exists()) return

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

private fun ResourcePatchContext.patchNavigationButtons() {
    val layoutDir = get("res/layout")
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

            val root = doc.documentElement
            if (root.tagName == "ScrollView") {
                val innerLayout = root.getElementsByTagName("LinearLayout").item(0) as? Element
                if (fileName != "activity_spare.xml") {
                    innerLayout?.setAttribute("android:paddingBottom", "80.0dip")
                }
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
}

private fun ResourcePatchContext.patchFtrLayout() {
    if (!get("res/layout/fragment_ftr.xml").exists()) return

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

        // 1. 統一 TextView（左側標題靠左且垂直置中、資料框與連結字放大）
        val valueTextIds = setOf("@id/debriefFtr_03", "@id/debriefFtr_04")
        val textViews = doc.getElementsByTagName("TextView")
        for (i in 0 until textViews.length) {
            val tv = textViews.item(i) as? Element ?: continue
            val id = tv.getAttribute("android:id")

            val widthAttr = tv.getAttribute("android:layout_width")
            if (widthAttr.startsWith("95") || tv.getAttribute("android:gravity").contains("right")) {
                tv.setAttribute("android:layout_width", "84.0dip")
                tv.setAttribute("android:gravity", "left|center_vertical")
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
                    tv.setAttribute("android:gravity", "left|center_vertical")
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
            } else {
                et.setAttribute("android:gravity", "left|center_vertical")
            }
        }

        // 3. 將「使用工具」(@id/has, @id/yes, @id/no) 合併為單列三格切換按鈕並清除多餘 marginTop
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
                    rb.setAttribute("android:layout_marginTop", "0.0dip")
                    rb.setAttribute("android:layout_marginBottom", "0.0dip")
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

            firstRow?.apply {
                setAttribute("android:layout_height", "wrap_content")
                setAttribute("android:gravity", "center_vertical")
                setAttribute("android:baselineAligned", "false")
                setAttribute("android:layout_marginTop", "0.0dip")
                setAttribute("android:layout_marginBottom", "0.0dip")
                setAttribute("android:paddingTop", "0.0dip")
                setAttribute("android:paddingBottom", "0.0dip")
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
                rb.setAttribute("android:layout_marginTop", "0.0dip")
                rb.setAttribute("android:layout_marginBottom", "0.0dip")
                rb.setAttribute("android:paddingLeft", "4.0dip")
                rb.setAttribute("android:paddingRight", "4.0dip")
            }
        }

        // 4. 統一所有欄位列（標籤 + 輸入框／資料框／單選鈕）的水平對齊與外層間距
        val multiLineIds = setOf("@id/debriefFtr_07", "@id/debriefFtr_08")
        val linearLayouts = doc.getElementsByTagName("LinearLayout")
        for (i in 0 until linearLayouts.length) {
            val row = linearLayouts.item(i) as? Element ?: continue
            if (row == rootLayout) continue
            val orientation = row.getAttribute("android:orientation")
            if (orientation.isNotEmpty() && orientation != "horizontal") continue
            // 跳過已被 FrameLayout 包起來的底部「上一步／下一步」按鈕列
            if (row.getElementsByTagName("FrameLayout").length > 0) continue

            val directChildren = mutableListOf<Element>()
            var node = row.firstChild
            while (node != null) {
                if (node is Element) directChildren.add(node)
                node = node.nextSibling
            }

            val labelTv = directChildren.firstOrNull { child ->
                val id = child.getAttribute("android:id")
                child.tagName == "TextView" && (
                    id.startsWith("@id/debriefFtr_name_") ||
                        (id.isEmpty() && child.getAttribute("android:text").isNotEmpty())
                    )
            } ?: continue

            val rowEditTexts = row.getElementsByTagName("EditText")
            var isMultiLineRow = false
            for (j in 0 until rowEditTexts.length) {
                val et = rowEditTexts.item(j) as? Element ?: continue
                if (et.getAttribute("android:id") in multiLineIds) {
                    isMultiLineRow = true
                    break
                }
            }

            row.setAttribute("android:layout_height", "wrap_content")
            row.setAttribute("android:baselineAligned", "false")
            row.setAttribute("android:layout_marginTop", if (isMultiLineRow) "8.0dip" else "6.0dip")
            row.setAttribute("android:layout_marginBottom", "0.0dip")

            if (isMultiLineRow) {
                row.setAttribute("android:gravity", "top")
                directChildren.forEach { child ->
                    child.removeAttribute("android:layout_marginTop")
                    child.removeAttribute("android:layout_marginBottom")
                    child.setAttribute("android:layout_gravity", "top")
                    if (child == labelTv) {
                        child.setAttribute("android:layout_height", "wrap_content")
                        child.setAttribute("android:gravity", "left|top")
                        child.setAttribute("android:paddingTop", "4.0dip")
                        child.setAttribute("android:paddingBottom", "0.0dip")
                    }
                }
            } else {
                row.setAttribute("android:gravity", "center_vertical")
                directChildren.forEach { child ->
                    child.removeAttribute("android:layout_marginTop")
                    child.removeAttribute("android:layout_marginBottom")
                    child.setAttribute("android:layout_gravity", "center_vertical")
                    when {
                        child == labelTv -> {
                            child.setAttribute("android:layout_height", "wrap_content")
                            child.setAttribute("android:gravity", "left|center_vertical")
                            child.setAttribute("android:paddingTop", "0.0dip")
                            child.setAttribute("android:paddingBottom", "0.0dip")
                        }
                        child.tagName == "RadioGroup" || child.tagName == "LinearLayout" -> {
                            child.setAttribute("android:paddingTop", "0.0dip")
                            child.setAttribute("android:paddingBottom", "0.0dip")
                            child.setAttribute("android:gravity", "center_vertical")
                        }
                    }
                }
            }
        }
    }
}

private fun ResourcePatchContext.patchOtherDebriefFragments() {
    val targetFragments = listOf(
        "fragment_labor.xml",
        "fragment_epbb_reply.xml",
        "fragment_paper_notes.xml",
        "fragment_supermarket.xml",
    )

    fun Element.isMultiLineEditText(): Boolean {
        val gravity = getAttribute("android:gravity")
        val inputType = getAttribute("android:inputType")
        val lines = getAttribute("android:lines").toIntOrNull() ?: 0
        val minLines = getAttribute("android:minLines").toIntOrNull() ?: 0
        val heightNum = getAttribute("android:layout_height")
            .replace("dip", "")
            .replace("dp", "")
            .toFloatOrNull() ?: 0f
        return gravity.contains("top") ||
            inputType.contains("textMultiLine", ignoreCase = true) ||
            lines > 1 ||
            minLines > 1 ||
            heightNum >= 80f
    }

    targetFragments.forEach { fileName ->
        val layoutPath = "res/layout/$fileName"
        if (!get(layoutPath).exists()) return@forEach

        document(layoutPath).use { doc ->
            val root = doc.documentElement
            root.setAttribute("android:background", "@color/custom_app_background")
            root.setAttribute("android:paddingTop", "0.0dip")
            root.setAttribute("android:layout_marginTop", "0.0dip")

            val scrollView = if (root.tagName == "ScrollView") {
                root
            } else {
                root.getElementsByTagName("ScrollView").item(0) as? Element
            }

            scrollView?.apply {
                setAttribute("android:background", "@color/custom_app_background")
                setAttribute("android:paddingTop", "0.0dip")
                setAttribute("android:layout_marginTop", "0.0dip")
                setAttribute("android:clipToPadding", "false")
            }

            val rootLayout = if (scrollView != null) {
                scrollView.getElementsByTagName("LinearLayout").item(0) as? Element
            } else {
                root
            }

            rootLayout?.apply {
                if (scrollView != null) {
                    setAttribute("android:layout_height", "wrap_content")
                }
                setAttribute("android:background", "@color/custom_app_background")
                setAttribute("android:paddingLeft", "10.0dip")
                setAttribute("android:paddingRight", "10.0dip")
                setAttribute("android:paddingTop", "6.0dip")
                setAttribute("android:paddingBottom", "80.0dip")
            }

            // 1. 統一 EditText 內距、字色與垂直對齊
            val editTexts = doc.getElementsByTagName("EditText")
            for (i in 0 until editTexts.length) {
                val et = editTexts.item(i) as? Element ?: continue
                et.setAttribute("android:textColor", "@color/custom_task_value_text")
                et.setAttribute("android:textColorHint", "@color/custom_task_label_text")
                et.setAttribute("android:paddingLeft", "8.0dip")
                et.setAttribute("android:paddingRight", "8.0dip")
                et.setAttribute("android:paddingTop", "4.0dip")
                et.setAttribute("android:paddingBottom", "4.0dip")
                et.setAttribute(
                    "android:gravity",
                    if (et.isMultiLineEditText()) "top|left" else "left|center_vertical",
                )
            }

            // 2. 統一各欄位列（左側標籤 + 右側輸入框／資料框／選項）的水平對齊
            val linearLayouts = doc.getElementsByTagName("LinearLayout")
            for (i in 0 until linearLayouts.length) {
                val row = linearLayouts.item(i) as? Element ?: continue
                if (row == rootLayout) continue
                val orientation = row.getAttribute("android:orientation")
                if (orientation.isNotEmpty() && orientation != "horizontal") continue
                // 跳過已被 FrameLayout 包起來的底部「上一步／下一步」按鈕列
                if (row.getElementsByTagName("FrameLayout").length > 0) continue

                val directChildren = mutableListOf<Element>()
                var node = row.firstChild
                while (node != null) {
                    if (node is Element) directChildren.add(node)
                    node = node.nextSibling
                }
                if (directChildren.size < 2) continue

                // 第一個子元件為 TextView 時視為左側欄位標籤
                val labelTv = directChildren.firstOrNull()?.takeIf { it.tagName == "TextView" } ?: continue

                val rowEditTexts = row.getElementsByTagName("EditText")
                var isMultiLineRow = false
                for (j in 0 until rowEditTexts.length) {
                    val et = rowEditTexts.item(j) as? Element ?: continue
                    if (et.isMultiLineEditText()) {
                        isMultiLineRow = true
                        break
                    }
                }

                row.setAttribute("android:layout_height", "wrap_content")
                row.setAttribute("android:baselineAligned", "false")
                row.setAttribute("android:layout_marginTop", if (isMultiLineRow) "8.0dip" else "6.0dip")
                row.setAttribute("android:layout_marginBottom", "0.0dip")

                if (isMultiLineRow) {
                    row.setAttribute("android:gravity", "top")
                    directChildren.forEach { child ->
                        child.removeAttribute("android:layout_marginTop")
                        child.removeAttribute("android:layout_marginBottom")
                        child.setAttribute("android:layout_gravity", "top")
                        if (child == labelTv) {
                            child.setAttribute("android:layout_height", "wrap_content")
                            child.setAttribute("android:gravity", "left|top")
                            child.setAttribute("android:paddingTop", "4.0dip")
                            child.setAttribute("android:paddingBottom", "0.0dip")
                            child.setAttribute("android:textColor", "@color/custom_task_label_text")
                        }
                    }
                } else {
                    row.setAttribute("android:gravity", "center_vertical")
                    directChildren.forEach { child ->
                        child.removeAttribute("android:layout_marginTop")
                        child.removeAttribute("android:layout_marginBottom")
                        child.setAttribute("android:layout_gravity", "center_vertical")
                        when {
                            child == labelTv -> {
                                child.setAttribute("android:layout_height", "wrap_content")
                                child.setAttribute("android:gravity", "left|center_vertical")
                                child.setAttribute("android:paddingTop", "0.0dip")
                                child.setAttribute("android:paddingBottom", "0.0dip")
                                child.setAttribute("android:textColor", "@color/custom_task_label_text")
                            }
                            child.tagName == "TextView" -> {
                                child.setAttribute("android:gravity", "left|center_vertical")
                                child.setAttribute("android:textColor", "@color/custom_task_value_text")
                                child.setAttribute("android:paddingLeft", "8.0dip")
                                child.setAttribute("android:paddingRight", "8.0dip")
                                child.setAttribute("android:paddingTop", "4.0dip")
                                child.setAttribute("android:paddingBottom", "4.0dip")
                            }
                            child.tagName == "RadioGroup" || child.tagName == "LinearLayout" -> {
                                child.setAttribute("android:paddingTop", "0.0dip")
                                child.setAttribute("android:paddingBottom", "0.0dip")
                                child.setAttribute("android:gravity", "center_vertical")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun ResourcePatchContext.patchMainAndNoticeLayouts() {
    listOf("res/layout/activity_main.xml", "res/layout/activity_debrief_nav.xml").forEach { layoutPath ->
        if (get(layoutPath).exists()) {
            document(layoutPath).use { doc ->
                (doc.documentElement as? Element)?.setAttribute("android:paddingTop", "0.0dip")
            }
        }
    }

    listOf("res/layout/tab2.xml", "res/layout/main.xml").forEach { layoutPath ->
        if (!get(layoutPath).exists()) return@forEach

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

    if (get("res/layout/listview_item.xml").exists()) {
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

    if (get("res/layout/notice_item.xml").exists()) {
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

    if (get("res/layout/notice.xml").exists()) {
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
}
