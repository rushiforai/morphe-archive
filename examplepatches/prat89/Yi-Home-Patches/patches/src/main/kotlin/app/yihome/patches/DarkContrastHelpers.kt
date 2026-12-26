package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import java.util.Base64

private const val NIGHT_NS = "http://schemas.android.com/apk/res/android"
private const val NATIVE_SWITCH = "Lcom/xiaoyi/base/view/zjSwitch;"
private const val NATIVE_LABEL = "Lcom/xiaoyi/base/view/LabelLayout;"
private const val NIGHT_SETTINGS = "Lcom/ants360/yicamera/account/activity/AppSettingActivity;"

// The caller supplies v0 = View. The branch leaves stock behavior intact in light mode.
private val nightGuard = """
    invoke-virtual {v0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
    move-result-object v0
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
    move-result-object v0
    iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
    and-int/lit8 v0, v0, 0x30
    const/16 v1, 0x20
    if-ne v0, v1, :light
    sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v1, 0x1d
    if-lt v0, v1, :light
""".trimIndent()

internal fun installDarkContrast() {
    // Create night-only variants from decoded original resource XML. All paths
    // and state-list branches are preserved, including selected/unselected Cloud/SD.
    fun nightXml(name: String, type: String = "drawable", recolor: (Element) -> Unit) {
        val source = resourceFile("res/$type/$name.xml")
        val output = resourceFile("res/$type-night/$name.xml", copy = false)
        val doc = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder()
            .parse(if (output.isFile && output.length() > 0L) output else source)
        val nodes = doc.getElementsByTagName("*")
        for (i in 0 until nodes.length) recolor(nodes.item(i) as Element)
        output.parentFile.mkdirs()
        TransformerFactory.newInstance().newTransformer().transform(DOMSource(doc), StreamResult(output))
    }
    // Brand accent aliases used by stock native UI, including controls and links.
    // These are exact app-specific aliases (no shared SDK/payment palette or red
    // warning colors). Android chooses them only for the night configuration.
    val accentColors = linkedMapOf(
        "accent" to "#00BAAD", "accent_secondary" to "#5C00BAAD",
        "color_003B70" to "#00BAAD", "page_indicator_active" to "#00BAAD",
        "blue_link" to "#00BAAD", "color_alert_motion" to "#00BAAD",
    )
    val stockColors = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(resourceFile("res/values/colors.xml")).getElementsByTagName("color")
    val stockNames = (0 until stockColors.length).map { (stockColors.item(it) as Element).getAttribute("name") }.toSet()
    if (!stockNames.containsAll(accentColors.keys)) throw PatchException("[YI Dark] Original accent aliases changed")
    // ARSCLib expects its canonical colors.xml filename for a values type.
    // Append to the existing night table; never create a second resource type.
    document("res/values-night/colors.xml").use { doc ->
        val root = doc.documentElement
        val entries = doc.getElementsByTagName("color")
        val existing = (0 until entries.length).map { entries.item(it) as Element }
            .associateBy { it.getAttribute("name") }
        for ((key, value) in accentColors) {
            val node = existing[key] ?: doc.createElement("color").also {
                it.setAttribute("name", key)
                root.appendChild(it)
            }
            node.textContent = value
        }
    }

    // Only the stock brand-navy pigment is changed inside these vectors/shapes.
    // Preserve all glyph geometry, opacity, non-blue fills and brand artwork.
    val navyDrawables = listOf(
        "ic_add_camera", "ic_dollar", "ic_discover_icon", "ic_plus",
        "ic_pm_cloud_storage", "ic_pm_download_video", "ic_pm_share_video",
        "ic_pm_unlimited_alarm", "ic_pm_disarm_passcode_blue", "ic_close_upsell",
        "ic_sharing_user_list", "ic_sharing_email_list", "ic_sharing_camera",
        "ic_shared_camera_settings", "ic_security_camera", "ic_security_setup_selected",
        "ic_shield", "ic_via_email", "ic_via_chat", "icon_contact_support",
        "bg_plan_detail", "bg_pm_badge_solid", "bg_account_cloud", "bg_dismiss_btn",
        "bg_sharing_invite", "bg_solid_12", "img_cloud_background",
    )
    val colorAttributes = listOf("color", "fillColor", "strokeColor", "startColor", "endColor", "centerColor", "tint")
    for (name in navyDrawables) {
        var changed = false
        nightXml(name) { node ->
            for (attr in colorAttributes) {
                val value = node.getAttributeNS(NIGHT_NS, attr)
                val lower = value.lowercase()
                if (lower.endsWith("003b70") || lower.endsWith("003c71")) {
                    if (value.startsWith("#") && value.length in listOf(7, 9)) {
                        node.setAttributeNS(NIGHT_NS, "android:$attr", value.dropLast(6) + "00BAAD")
                        changed = true
                    }
                }
            }
        }
        if (!changed) throw PatchException("[YI Dark] Brand navy pigment missing: $name")
    }
    // Motion alert only: other event types (person, pet, fall, doorbell, etc.)
    // retain their stock semantic colors. Keep selector/shape and alpha intact.
    for (name in listOf("bg_corner_round_motion", "bg_motion_detection", "seekbar_progress_motion_detected")) {
        var changed = false
        nightXml(name) { node ->
            for (attr in colorAttributes) {
                val value = node.getAttributeNS(NIGHT_NS, attr)
                val lower = value.lowercase()
                val color = when {
                    lower.endsWith("85c8ff") -> "27D1BD"
                    lower.endsWith("40a9ff") -> "00BAAD"
                    else -> null
                }
                if (color != null && value.startsWith("#") && value.length in listOf(7, 9)) {
                    node.setAttributeNS(NIGHT_NS, "android:$attr", value.dropLast(6) + color)
                    changed = true
                }
            }
        }
        if (!changed) throw PatchException("[YI Dark] Motion pigment missing: $name")
    }
    // Inline brand navy in native plan/account/sharing screens. Retain every
    // dimension, drawable, visibility state, listener and non-navy pigment.
    for (name in listOf(
        "fragment_cloud_features",
        "item_plan_detail",
        "item_service_info",
        "user_account_cloud_view",
        "item_manage_device",
        "item_add_device_header",
        "item_sharing",
        "activity_sharing",
        "activity_pm_invite_householdmember",
        "activity_pm_addbackupcontact",
        "activity_fd_contactsupport",
        "activity_fd_verifysetup_one",
        "activity_fd_verifysetup_two",
        "activity_cloud_compatibility",
        "layout_security_learn_more_cd",
        "layout_security_learn_more_ab",
        "layout_pro_sec_upsell_a",
        "fragment_pm_decision_bottom_sheet_dialog",
        "dialog_smart_ai_purchase",
        "activity_generate_phone_camera_barcode",
        "fragment_user_account_v1",
    )) {
        nightXml(name, "layout") { node ->
            for (attr in listOf("textColor", "background", "backgroundTint", "tint", "drawableTint", "textColorLink")) {
                val value = node.getAttributeNS(NIGHT_NS, attr)
                if (value.matches(Regex("#(?:[0-9a-fA-F]{2})?003(?:[bB]70|[cC]71)"))) {
                    node.setAttributeNS(NIGHT_NS, "android:$attr", value.dropLast(6) + "00BAAD")
                }
            }
        }
    }
    // v0.1.44: use the same night-resource generator for all native contrast
    // corrections. Do not replace stock selectors, listeners or enabled states.
    fun nightAttr(node: Element, key: String, value: String) =
        node.setAttributeNS(NIGHT_NS, "android:$key", value)
    fun nightId(node: Element) = node.getAttributeNS(NIGHT_NS, "id").substringAfterLast('/')
    fun protect(node: Element) = nightAttr(node, "forceDarkAllowed", "false")
    fun textContrast(node: Element, color: String = "#FFB0B0B0") {
        nightAttr(node, "textColor", color)
        protect(node)
    }
    fun nightText(layout: String, vararg targets: Pair<String, String>) {
        val colors = targets.toMap()
        val seen = mutableSetOf<String>()
        nightXml(layout, "layout") { node ->
            val id = nightId(node)
            colors[id]?.let { color -> textContrast(node, color); seen.add(id) }
        }
        if (seen != colors.keys) throw PatchException("[YI Dark] Missing text IDs in $layout: ${colors.keys - seen}")
    }
    // dev.8: keep the original SD button shape, icon, white text and native
    // click. Apply only to this specific night layout, not the shared gradient
    // resource used by other buttons. Prevent a second Force Dark transform.
    var sdButtonFound = false
    nightXml("fragment_alert_video_player", "layout") { node ->
        if (nightId(node) == "tv_view_onsdcard") {
            nightAttr(node, "backgroundTint", "#FF00BAAD")
            protect(node)
            sdButtonFound = true
        }
    }
    if (!sdButtonFound) throw PatchException("[YI Dark] Native SD button missing")

    // The list adapter assigns the motion gradient programmatically. Protect
    // ONLY the motion stripe/overlay and the selected motion badge from
    // Android's second color transform. The adapter recycles rows, so reset
    // Force Dark on other types and on the stock unselected white badge.
    // No tint or image modifications to camera thumbnails themselves.
    val motionAdapter = "Lcom/ants360/yicamera/fragment/PlayerMessageFragment\$ListViewAdapter;"
    val motionHolder = "Lcom/ants360/yicamera/fragment/PlayerMessageFragment\$n;"
    val motionAlert = "Lcom/ants360/yicamera/alert/Alert;"
    val motionBind = mutableClassDefBy(motionAdapter).methods.singleOrNull {
        it.name == "getItemView" &&
            it.parameterTypes.joinToString("") == "IILandroid/view/View;Landroid/view/ViewGroup;" &&
            it.returnType == "Landroid/view/View;"
    } ?: throw PatchException("[YI Dark] Motion event adapter missing")
    val motionCode = motionBind.implementation!!.instructions
    val stripRef = (motionCode.getOrNull(219) as? ReferenceInstruction)?.reference as? MethodReference
    val overlayRef = (motionCode.getOrNull(222) as? ReferenceInstruction)?.reference as? MethodReference
    val holderRef = (motionCode.getOrNull(220) as? ReferenceInstruction)?.reference as? FieldReference
    if (motionBind.implementation!!.registerCount != 22 || motionCode.size != 731 ||
        stripRef?.name != "setBackgroundResource" || overlayRef?.name != "setBackgroundResource" ||
        holderRef?.definingClass != motionHolder || holderRef.name != "n" ||
        (motionCode[220] as? TwoRegisterInstruction)?.registerB != 4 ||
        (motionCode[221] as? com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction)?.registerA != 9) {
        throw PatchException("[YI Dark] Motion event binding changed")
    }
    mutableClassDefBy(motionAdapter).methods.add(renderingMethod(motionAdapter,
        "yiPatchPreserveMotionAccents", listOf(motionHolder, "I", motionAlert), "V", 8, 0xA, """
        sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v1, 0x1d
        if-lt v0, v1, :done
        iget-object v0, p0, $motionHolder->g:Landroid/widget/ImageView;
        if-eqz v0, :done
        # The holder is recycled across event types. Clear only these two
        # channels, never replace the native glyph or its background geometry.
        const/4 v1, 0x0
        invoke-virtual {v0, v1}, Landroid/view/View;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V
        invoke-virtual {v0}, Landroid/widget/ImageView;->clearColorFilter()V
        const/4 v2, 0x1
        const/4 v3, 0x1
        invoke-virtual {v0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
        move-result-object v1
        invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v1
        iget v1, v1, Landroid/content/res/Configuration;->uiMode:I
        and-int/lit8 v1, v1, 0x30
        const/16 v4, 0x20
        if-ne v1, v4, :apply
        sget v1, Lcom/ants360/yicamera/R${'$'}drawable;->bg_motion_detection:I
        if-ne p1, v1, :apply
        const/4 v2, 0x0
        const/4 v3, 0x0
        invoke-virtual {p2}, $motionAlert->x3()Z
        move-result v1
        if-nez v1, :apply
        const v1, 0xff2d2d2d
        invoke-static {v1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;
        move-result-object v1
        invoke-virtual {v0, v1}, Landroid/view/View;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V
        const v1, 0xffdddddd
        invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setColorFilter(I)V
        :apply
        invoke-virtual {v0, v3}, Landroid/view/View;->setForceDarkAllowed(Z)V
        iget-object v0, p0, $motionHolder->m:Landroid/view/View;
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        iget-object v0, p0, $motionHolder->e:Landroid/widget/ImageView;
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        iget-object v0, p0, $motionHolder->n:Landroid/view/View;
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        :done
        nop
        """))
    motionBind.addInstructions(223, "invoke-static {v4, v9, v2}, $motionAdapter->yiPatchPreserveMotionAccents(${motionHolder}I$motionAlert)V")

    // dev.7: visual-only refinement of native Bookmarks / Controls.
    // The disabled pencil and PTZ action bitmaps have baked-in low opacity.
    // Use the higher-opacity original glyph in the NIGHT selector only, with
    // separate tints for enabled/disabled/pressed. Preserve the selector states,
    // native bitmap dimensions, hit boxes, enabled flags and all light resources.
    fun nightIconStates(name: String, sourceDir: String, targetDir: String,
                        glyph: String, normal: String, disabled: String, pressed: String = normal) {
        val source = resourceFile("res/$sourceDir/$name.xml")
        val output = resourceFile("res/$targetDir/$name.xml", copy = false)
        val doc = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(source)
        val items = doc.getElementsByTagName("item")
        if (doc.documentElement.tagName != "selector" || items.length == 0) {
            throw PatchException("[YI Dark] Original control selector changed: $name")
        }
        for (i in 0 until items.length) {
            val item = items.item(i) as Element
            val original = item.getAttributeNS(NIGHT_NS, "drawable")
            if (!original.startsWith("@drawable/${name}_")) {
                throw PatchException("[YI Dark] Unexpected control glyph: $name ($original)")
            }
            val color = when {
                item.getAttributeNS(NIGHT_NS, "state_enabled") == "false" -> disabled
                item.getAttributeNS(NIGHT_NS, "state_pressed") == "true" -> pressed
                item.getAttributeNS(NIGHT_NS, "state_enabled") == "true" -> normal
                else -> disabled // pencil selector's original default branch
            }
            item.removeAttributeNS(NIGHT_NS, "drawable")
            val bitmap = doc.createElement("bitmap")
            nightAttr(bitmap, "src", "@drawable/$glyph")
            nightAttr(bitmap, "tint", color)
            nightAttr(bitmap, "tintMode", "src_in")
            item.appendChild(bitmap)
        }
        output.parentFile.mkdirs()
        TransformerFactory.newInstance().newTransformer().transform(DOMSource(doc), StreamResult(output))
    }
    nightIconStates("yh_icon_edit", "drawable-xhdpi-v4", "drawable-night-xhdpi-v4",
        "yh_icon_edit_enable", "#FF27D1BD", "#FFB0B0B0")
    nightIconStates("yh_icon_add_preset", "drawable", "drawable-night",
        "yh_icon_add_preset_nor", "#FFB0B0B0", "#FF777777", "#FF00BAAD")
    nightIconStates("yh_icon_panorama_capture", "drawable", "drawable-night",
        "yh_icon_panorama_capture_nor", "#FFB0B0B0", "#FF777777", "#FF00BAAD")

    // Keep parent Force Dark and the original backgrounds. Protect only these
    // explicit night colors so the platform does not invert them a second time.
    val bookmarkTargets = mutableSetOf<String>()
    nightXml("fragment_preset_manage", "layout") { node ->
        when (val id = nightId(node)) {
            "imageEdit", "ivPresetEmpty" -> { protect(node); bookmarkTargets.add(id) }
            "cancelTv", "choosTv" -> { textContrast(node, "#FF00BAAD"); bookmarkTargets.add(id) }
        }
        when (val label = node.getAttributeNS(NIGHT_NS, "text")) {
            "@string/preset_favorite" -> { textContrast(node, "#FFEEEEEE"); bookmarkTargets.add(label) }
            "@string/camera_cruise_hint_preset_nothing" -> { textContrast(node); bookmarkTargets.add(label) }
        }
    }
    if (bookmarkTargets != setOf("imageEdit", "ivPresetEmpty", "cancelTv", "choosTv",
            "@string/preset_favorite", "@string/camera_cruise_hint_preset_nothing")) {
        throw PatchException("[YI Dark] Original Bookmarks layout changed")
    }

    val controlTargets = mutableSetOf<String>()
    nightXml("fragment_dirction_ctrl", "layout") { node ->
        when (val id = nightId(node)) {
            "addPresetImage", "startPanoramaCapture" -> { protect(node); controlTargets.add(id) }
        }
        if (node.tagName == "View" &&
            node.getAttributeNS(NIGHT_NS, "layout_alignParentBottom") == "true" &&
            node.getAttributeNS(NIGHT_NS, "background") == "@color/line_color") {
            nightAttr(node, "background", "#FF404040")
            protect(node)
            controlTargets.add("bottomDivider")
        }
        if (node.getAttributeNS(NIGHT_NS, "text") == "@string/cameraNavigation_controls_label") {
            textContrast(node, "#FFEEEEEE")
            controlTargets.add("title")
        }
    }
    if (controlTargets != setOf("addPresetImage", "startPanoramaCapture", "title", "bottomDivider")) {
        throw PatchException("[YI Dark] Original Controls layout changed")
    }

    nightXml("activity_scene_setting", "layout") { node ->
        when (nightId(node)) {
            "tvSelect" -> textContrast(node, "#FFEEEEEE")
            "tvHomeNote", "tvAwayNote" -> textContrast(node)
            "tvLearnMore" -> textContrast(node, "#FF00B5AC")
            "tvConfirm" -> protect(node) // original gradient and disabled overlay
        }
    }
    nightXml("item_select_home_away_device", "layout") { node ->
        if (nightId(node) == "ivSelect") protect(node)
    }
    nightXml("bg_white_round_alexa") { node ->
        when (node.tagName) {
            "solid" -> nightAttr(node, "color", "#FF151515")
            "stroke" -> nightAttr(node, "color", "#FF444444")
        }
    }
    nightXml("activity_smart_interaction", "layout") { node ->
        when (nightId(node)) {
            "card" -> protect(node)
            "smart_assis" -> textContrast(node)
            "connect_sma" -> textContrast(node, "#FFEEEEEE")
            "alexa_show_" -> { textContrast(node); nightAttr(node, "alpha", "1.0") }
        }
        if (node.getAttributeNS(NIGHT_NS, "text") == "Connect") textContrast(node)
    }
    nightXml("activity_album", "layout") { node ->
        when (nightId(node)) {
            "imageBack" -> protect(node)
            "tv_title", "albumTitle", "albumCancel", "albumAllChoose" -> textContrast(node, "#FFEEEEEE")
            "sp_title" -> {
                // Native NiceSpinner already supports arrow and text tint.
                val auto = "http://schemas.android.com/apk/res-auto"
                node.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:app", auto)
                node.setAttributeNS(auto, "app:arrowTint", "#FFCCCCCC")
                node.setAttributeNS(auto, "app:textTint", "#FF00B5AC")
                protect(node)
            }
        }
    }
    nightXml("bar_simple_title", "layout") { node ->
        if (nightId(node) == "ivNavigation") protect(node)
    }
    nightXml("ic_companion_arrow_back") { node ->
        if (node.tagName == "path") nightAttr(node, "fillColor", "#FFEEEEEE")
    }
    nightXml("layout_companion_toolbar", "layout") { node ->
        if (nightId(node) == "ivBack") protect(node)
    }
    nightXml("icon_back") { node ->
        if (node.tagName == "path") nightAttr(node, "fillColor", "#FFEEEEEE")
    }
    nightXml("layout_simple_toolbar", "layout") { node ->
        when (nightId(node)) {
            "custom_toolbar" -> { nightAttr(node, "background", "#FF000000"); protect(node) }
            "tvTitle" -> textContrast(node, "#FFEEEEEE")
        }
    }
    nightText("fragment_device_list", "tvHomeAddDevice" to "#FF00B5AC")
    nightText("layout_home_all_devices_header", "tvAllDevicesCount" to "#FFB0B0B0")
    nightText("item_device_header", "tvCount" to "#FFB0B0B0")
    nightText("item_kit_header", "tvCount" to "#FFB0B0B0")
    nightText("activity_data_control", "tvDataCollectionDesc" to "#FFB0B0B0")
    // Keep the destructive action a native text row, not a filled button.
    // Protect the explicit night background as well as the brighter red label.
    var deleteAccountFound = false
    nightXml("activity_user_account", "layout") { node ->
        if (nightId(node) == "tv_delete_account") {
            textContrast(node, "#FFFF536D")
            nightAttr(node, "background", "#FF000000")
            deleteAccountFound = true
        }
    }
    if (!deleteAccountFound) throw PatchException("[YI Dark] Missing My Account delete action")
    nightText("activity_about", "tvAppVersion" to "#FFB0B0B0", "yi_cooperation_tv" to "#FFB0B0B0")
    nightText("activity_about_us", "tv_title" to "#FFB0B0B0", "tv_title_legal" to "#FFB0B0B0", "copyright_2" to "#FFB0B0B0")
    nightXml("activity_sharing", "layout") { node ->
        if (nightId(node) == "sharingBtn") protect(node)
    }
    nightXml("bg_stroke_12") { node ->
        if (node.tagName == "stroke") nightAttr(node, "color", "#FF739BC2")
    }
    nightXml("activity_generate_phone_camera_barcode", "layout") { node ->
        val label = node.getAttributeNS(NIGHT_NS, "text").substringAfterLast('/')
        if (label in listOf("phonecam_txt35", "phonecam_txt29") || nightId(node) == "barcode_note") textContrast(node)
        when (nightId(node)) {
            "returnBtn" -> textContrast(node, "#FF8AB8D9")
            "barcode_image" -> {
                // Leave the generated code at 160dp, surround it with 32dp
                // of white on each side (>=4 modules even for a 21x21 symbol).
                val parent = node.parentNode as Element
                nightAttr(parent, "layout_width", "224dp")
                nightAttr(parent, "layout_height", "224dp")
                nightAttr(node, "layout_width", "match_parent")
                nightAttr(node, "layout_height", "match_parent")
                nightAttr(node, "padding", "32dp")
                nightAttr(node, "background", "#FFFFFFFF")
                protect(node)
            }
        }
    }
    // Dynamic notification row binding overwrites XML colors. Keep the native
    // read/unread and orange warning branches, changing only their night colors.
    val msgOwner = "Lcom/ants360/yicamera/activity/message/NotificationActivity${'$'}a;"
    val msg = mutableClassDefBy(msgOwner)
    val bindMsg = msg.methods.single { it.name == "g" && it.parameterTypes.map { t -> t.toString() } == listOf("Lm9/c${'$'}c;", "I") && it.returnType == "V" }
    val msgTextSites = bindMsg.implementation!!.instructions.withIndex().filter { (_, ins) ->
        val r = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_VIRTUAL && ins is FiveRegisterInstruction && ins.registerCount == 2 &&
            r?.definingClass == "Landroid/widget/TextView;" && r.name == "setTextColor" && r.parameterTypes.map { it.toString() } == listOf("I")
    }
    val msgIconSites = bindMsg.implementation!!.instructions.withIndex().filter { (_, ins) ->
        val r = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_VIRTUAL && ins is FiveRegisterInstruction && ins.registerCount == 2 &&
            r?.definingClass == "Landroid/view/View;" && r.name == "setBackgroundResource" && r.parameterTypes.map { it.toString() } == listOf("I")
    }
    if (msgTextSites.size != 6 || msgIconSites.size != 1) throw PatchException("[YI Dark] Unexpected notification binding")
    msg.methods.add(renderingMethod(msgOwner, "yiPatchNightMessageText", listOf("Landroid/widget/TextView;", "I"), "V", 5, 0xa, """
        move-object v0, p0
        $nightGuard
        invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        sget v1, Lcom/ants360/yicamera/R${'$'}color;->black:I
        invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getColor(I)I
        move-result v1
        if-ne p1, v1, :read_color
        const p1, 0xffeeeeee
        goto :protect
        :read_color
        sget v1, Lcom/ants360/yicamera/R${'$'}color;->black50:I
        invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getColor(I)I
        move-result v1
        if-ne p1, v1, :protect
        const p1, 0xffb0b0b0
        :protect
        const/4 v0, 0x0
        invoke-virtual {p0, v0}, Landroid/view/View;->setForceDarkAllowed(Z)V
        :light
        invoke-virtual {p0, p1}, Landroid/widget/TextView;->setTextColor(I)V
        return-void
    """))
    msg.methods.add(renderingMethod(msgOwner, "yiPatchNightMessageIcon", listOf("Landroid/view/View;", "I"), "V", 4, 0xa, """
        move-object v0, p0
        $nightGuard
        sget v0, Lcom/ants360/yicamera/R${'$'}drawable;->device_login_msg_enable:I
        if-eq p1, v0, :login
        sget v0, Lcom/ants360/yicamera/R${'$'}drawable;->device_login_msg_disable:I
        if-eq p1, v0, :login
        const/4 v0, 0x1
        goto :flag
        :login
        const/4 v0, 0x0
        :flag
        invoke-virtual {p0, v0}, Landroid/view/View;->setForceDarkAllowed(Z)V
        :light
        invoke-virtual {p0, p1}, Landroid/view/View;->setBackgroundResource(I)V
        return-void
    """))
    for ((index, ins) in msgTextSites) {
        val call = ins as FiveRegisterInstruction
        bindMsg.replaceInstruction(index, "invoke-static {v${call.registerC}, v${call.registerD}}, $msgOwner->yiPatchNightMessageText(Landroid/widget/TextView;I)V")
    }
    val (msgIndex, msgIns) = msgIconSites.single()
    val msgCall = msgIns as FiveRegisterInstruction
    bindMsg.replaceInstruction(msgIndex, "invoke-static {v${msgCall.registerC}, v${msgCall.registerD}}, $msgOwner->yiPatchNightMessageIcon(Landroid/view/View;I)V")
    // Customer Service is remote HTML, not a native screen. Scope visual CSS
    // to its HTTPS host and light cyan surfaces; do not touch other WebViews,
    // URLs, form values, event handlers, network requests or page functionality.
    val serviceOwner = "Lcom/xiaoyi/base/h5/H5Activity${'$'}d;"
    val service = mutableClassDefBy(serviceOwner)
    val pageFinished = service.methods.single { it.name == "onPageFinished" && it.parameterTypes.map { t -> t.toString() } == listOf("Landroid/webkit/WebView;", "Ljava/lang/String;") && it.returnType == "V" }
    val firstPageCall = pageFinished.implementation!!.instructions.first()
    if (firstPageCall.opcode != Opcode.INVOKE_SUPER || (firstPageCall as? FiveRegisterInstruction)?.registerCount != 3)
        throw PatchException("[YI Dark] Unexpected Customer Service callback")
    val serviceCss = """(function(){if(location.protocol!=='https:'||location.hostname!=='chatbot-yit.ascendo.ai')return;var d=document;if(!d.getElementById('yi-patch-night-support')){var s=d.createElement('style');s.id='yi-patch-night-support';s.textContent='html,body,#root,#app{background-color:#101113!important;background-image:none!important;}';(d.head||d.documentElement).appendChild(s);}d.querySelectorAll('main,header,section,div').forEach(function(e){var c=getComputedStyle(e),m=c.backgroundColor.match(/[0-9]+/g);if(!m||m.length<3)return;var r=+m[0],g=+m[1],b=+m[2];if(r>=130&&g>=190&&b>=190&&g-r>=12&&b-r>=12){e.style.setProperty('background-color','#101113','important');e.style.setProperty('background-image','none','important');e.style.setProperty('color','#B0B0B0','important');}});})();"""
    service.methods.add(renderingMethod(serviceOwner, "yiPatchNightCustomerService", listOf("Landroid/webkit/WebView;"), "V", 4, 0xa, """
        if-eqz p0, :light
        move-object v0, p0
        $nightGuard
        invoke-virtual {p0}, Landroid/webkit/WebView;->getUrl()Ljava/lang/String;
        move-result-object v0
        if-eqz v0, :light
        invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
        move-result-object v0
        invoke-virtual {v0}, Landroid/net/Uri;->getScheme()Ljava/lang/String;
        move-result-object v1
        const-string v2, "https"
        invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v1
        if-eqz v1, :light
        invoke-virtual {v0}, Landroid/net/Uri;->getHost()Ljava/lang/String;
        move-result-object v1
        const-string v2, "chatbot-yit.ascendo.ai"
        invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v1
        if-eqz v1, :light
        const-string/jumbo v0, "$serviceCss"
        const/4 v1, 0x0
        invoke-virtual {p0, v0, v1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
        :light
        return-void
    """))
    pageFinished.addInstructions(1, "invoke-static {p1}, $serviceOwner->yiPatchNightCustomerService(Landroid/webkit/WebView;)V")
    installNightCloudPlanAccent(serviceOwner, pageFinished)
    // About Us uses LabelLayout descriptions assigned in code. Preserve the
    // stock red update warning while brightening the neutral version labels.
    val aboutOwner = "Lcom/ants360/yicamera/account/activity/AboutUsActivity;"
    val aboutClass = mutableClassDefBy(aboutOwner)
    val aboutInit = aboutClass.methods.single { it.name == "onCreate" && it.parameterTypes.map { t -> t.toString() } == listOf("Landroid/os/Bundle;") }
    val aboutReturns = aboutInit.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    if (aboutReturns.size != 2) throw PatchException("[YI Dark] Unexpected About screen returns")
    aboutClass.methods.add(renderingMethod(aboutOwner, "yiPatchNightVersionLabel", listOf("Landroid/widget/TextView;"), "V", 4, 0xa, """
        if-eqz p0, :light
        move-object v0, p0
        $nightGuard
        invoke-virtual {p0}, Landroid/widget/TextView;->getCurrentTextColor()I
        move-result v0
        const v1, 0xffff0000
        if-eq v0, v1, :light
        const/4 v0, 0x0
        invoke-virtual {p0, v0}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v0, 0xffb0b0b0
        invoke-virtual {p0, v0}, Landroid/widget/TextView;->setTextColor(I)V
        :light
        return-void
    """))
    aboutClass.methods.add(renderingMethod(aboutOwner, "yiPatchNightVersionLabels", emptyList(), "V", 2, 0x2, """
        iget-object v0, p0, $aboutOwner->j:Landroid/widget/TextView;
        invoke-static {v0}, $aboutOwner->yiPatchNightVersionLabel(Landroid/widget/TextView;)V
        iget-object v0, p0, $aboutOwner->k:Landroid/widget/TextView;
        invoke-static {v0}, $aboutOwner->yiPatchNightVersionLabel(Landroid/widget/TextView;)V
        return-void
    """))
    for (index in aboutReturns.asReversed())
        aboutInit.addInstructions(index, "invoke-direct {p0}, $aboutOwner->yiPatchNightVersionLabels()V")
    // Preserve the original selected/transparent unselected layers and vector
    // geometry. The backing track is set by AlertCloudSeekbarFragment.v5().
    for (name in listOf("selector_cloud_videos", "selector_sd_card", "selector_free_cloud_videos")) {
        var selectedSolids = 0
        var unselectedSolids = 0
        nightXml(name) { node ->
            var ancestor: org.w3c.dom.Node? = node
            var selected: String? = null
            while (ancestor is Element) {
                if (ancestor.hasAttributeNS(NIGHT_NS, "state_selected")) {
                    selected = ancestor.getAttributeNS(NIGHT_NS, "state_selected")
                    break
                }
                ancestor = ancestor.parentNode
            }
            if (node.tagName == "solid") {
                when (selected) {
                    "true" -> { nightAttr(node, "color", "#FF414141"); selectedSolids++ }
                    "false" -> { nightAttr(node, "color", "#00FFFFFF"); unselectedSolids++ }
                }
            }
            if (node.tagName == "path") {
                val color = node.getAttributeNS(NIGHT_NS, "fillColor").lowercase()
                if (color in listOf("#ff424651", "#424651", "#ff888d97", "#888d97", "#ffa5aab4", "#a5aab4"))
                    nightAttr(node, "fillColor", if (selected == "true") "#FFE4E4E4" else "#FFA8A8A8")
            }
        }
        if (selectedSolids != 1 || unselectedSolids != 1)
            throw PatchException("[YI Dark] Unexpected Cloud/SD selector states: $name")
    }
    nightXml("custom_track") { node ->
        if (node.tagName == "gradient") {
            nightAttr(node, "startColor", "#FF222222")
            nightAttr(node, "endColor", "#FF222222")
        }
    }
    // Scope the subscription border to this view (bg_tip_view is also used
    // for the network-camera prompt). Tint the original transparent outline.
    nightXml("layout_cloud_remind", "layout") { node ->
        if (node.getAttributeNS(NIGHT_NS, "background") == "@drawable/bg_tip_view") {
            nightAttr(node, "backgroundTint", "#FF424242")
            protect(node)
        }
        if (nightId(node) == "tv_subscription_expire")
            textContrast(node, "#FFB0B0B0")
    }
    // Live uses the same stock state-list resources in both timeline layouts.
    // Only the night, unselected surface changes; keep native selected red,
    // corner radius, click behavior and the original red/white indicator.
    var liveBackgroundStates = 0
    nightXml("selector_round_corners_red_white") { node ->
        if (node.tagName == "solid") {
            val item = node.parentNode.parentNode as? Element
            if (item?.tagName == "item" && item.getAttributeNS(NIGHT_NS, "state_selected") == "false") {
                node.setAttributeNS(NIGHT_NS, "android:color", "#FF303134")
                liveBackgroundStates++
            }
        }
    }
    var liveTextStates = 0
    nightXml("selector_text_white_black") { node ->
        if (node.tagName == "item" && node.getAttributeNS(NIGHT_NS, "state_selected") == "false") {
            node.setAttributeNS(NIGHT_NS, "android:color", "#FFFFFFFF")
            liveTextStates++
        }
    }
    if (liveBackgroundStates != 1 || liveTextStates != 1)
        throw PatchException("[YI Dark] Unexpected Live selector states")
    // Explicit night resources must not be transformed a second time by Force Dark.
    // The light resources and the indicator's own selected states are unchanged.
    for (layout in listOf("fragment_video_seekbar", "fragment_playback_china")) {
        document("res/layout/$layout.xml").use { doc ->
            val nodes = doc.getElementsByTagName("TextView")
            val live = (0 until nodes.length).map { nodes.item(it) as Element }
                .singleOrNull {
                    it.getAttributeNS(NIGHT_NS, "id").substringAfterLast('/') == "gobacklive" &&
                        it.getAttributeNS(NIGHT_NS, "background") == "@drawable/selector_round_corners_red_white" &&
                        it.getAttributeNS(NIGHT_NS, "textColor") == "@drawable/selector_text_white_black"
                } ?: throw PatchException("[YI Dark] Live button missing in $layout")
            live.setAttributeNS(NIGHT_NS, "android:forceDarkAllowed", "false")
        }
    }
    // Select Device: the stock ItemDecoration draws a detached header view
    // onto the RecyclerView canvas. The shared night layout supplies the palette;
    // the dedicated RenderNode below protects the detached draw from Force Dark.
    var deviceHeaderRoots = 0
    var deviceHeaderLabels = 0
    var deviceHeaderLines = 0
    nightXml("layout_camera_type_select_item_head", "layout") { node ->
        when {
            node.tagName == "LinearLayout" && node.parentNode is org.w3c.dom.Document -> {
                node.setAttributeNS(NIGHT_NS, "android:background", "#FF202124")
                node.setAttributeNS(NIGHT_NS, "android:forceDarkAllowed", "false")
                deviceHeaderRoots++
            }
            node.tagName == "TextView" &&
                node.getAttributeNS(NIGHT_NS, "id").substringAfterLast('/') == "tvHeadName" -> {
                node.setAttributeNS(NIGHT_NS, "android:textColor", "#FFCCCCCC")
                deviceHeaderLabels++
            }
            node.tagName == "View" &&
                node.getAttributeNS(NIGHT_NS, "background") == "@drawable/bg_camera_select_head_line" -> {
                node.setAttributeNS(NIGHT_NS, "android:backgroundTint", "#FF666666")
                deviceHeaderLines++
            }
        }
    }
    var deviceQrLabels = 0
    nightXml("activity_camera_type_select", "layout") { node ->
        if (node.tagName == "TextView" &&
            node.getAttributeNS(NIGHT_NS, "id").substringAfterLast('/') == "tvCameraTypeQrScan") {
            node.setAttributeNS(NIGHT_NS, "android:textColor", "#FFB0B0B0")
            node.setAttributeNS(NIGHT_NS, "android:forceDarkAllowed", "false")
            deviceQrLabels++
        }
    }
    if (deviceHeaderRoots != 1 || deviceHeaderLabels != 1 || deviceHeaderLines != 2 || deviceQrLabels != 1)
        throw PatchException("[YI Dark] Unexpected Select Device header or QR label layout")
    // The sticky header is detached and View.draw(Canvas) records its commands
    // into the RecyclerView's display list, not the header's own RenderNode.
    // Preserve the native save/translate/restore and exact view content, but
    // isolate this one night-mode draw from the parent's automatic Force Dark.
    val stickyOwner = "Lyb/a;"
    val sticky = mutableClassDefBy(stickyOwner)
    val stickyDraw = sticky.methods.singleOrNull {
        it.name == "e" && it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/graphics/Canvas;") && it.returnType == "V"
    } ?: throw PatchException("[YI Dark] Sticky header draw method missing")
    val stickySites = stickyDraw.implementation!!.instructions.withIndex().filter { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_VIRTUAL && ins is FiveRegisterInstruction && ins.registerCount == 2 &&
            ref?.definingClass == "Landroid/view/View;" && ref.name == "draw" &&
            ref.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Canvas;") && ref.returnType == "V"
    }
    if (stickySites.size != 1 || sticky.methods.any { it.name == "yiPatchDrawStickyHeader" })
        throw PatchException("[YI Dark] Unexpected sticky header draw sites")
    val (stickyIndex, stickyInstruction) = stickySites.single()
    val stickyCall = stickyInstruction as FiveRegisterInstruction
    sticky.methods.add(renderingMethod(stickyOwner, "yiPatchDrawStickyHeader",
        listOf("Landroid/view/View;", "Landroid/graphics/Canvas;"), "V", 7, 0xa, """
        sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v1, 0x1d
        if-lt v0, v1, :stock
        invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v0
        iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
        and-int/lit8 v0, v0, 0x30
        const/16 v1, 0x20
        if-ne v0, v1, :stock
        sget v0, Lcom/ants360/yicamera/R${'$'}id;->tvHeadName:I
        invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v0
        if-eqz v0, :stock
        invoke-virtual {p1}, Landroid/graphics/Canvas;->isHardwareAccelerated()Z
        move-result v0
        if-eqz v0, :stock
        invoke-virtual {p0}, Landroid/view/View;->getWidth()I
        move-result v1
        if-lez v1, :stock
        invoke-virtual {p0}, Landroid/view/View;->getHeight()I
        move-result v2
        if-lez v2, :stock
        new-instance v0, Landroid/graphics/RenderNode;
        const-string/jumbo v3, "YI Select Device header"
        invoke-direct {v0, v3}, Landroid/graphics/RenderNode;-><init>(Ljava/lang/String;)V
        const/4 v3, 0x0
        invoke-virtual {v0, v3}, Landroid/graphics/RenderNode;->setForceDarkAllowed(Z)Z
        invoke-virtual {v0, v3, v3, v1, v2}, Landroid/graphics/RenderNode;->setPosition(IIII)Z
        invoke-virtual {v0, v1, v2}, Landroid/graphics/RenderNode;->beginRecording(II)Landroid/graphics/RecordingCanvas;
        move-result-object v4
        invoke-virtual {p0, v4}, Landroid/view/View;->draw(Landroid/graphics/Canvas;)V
        invoke-virtual {v0}, Landroid/graphics/RenderNode;->endRecording()V
        invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->drawRenderNode(Landroid/graphics/RenderNode;)V
        return-void
        :stock
        invoke-virtual {p0, p1}, Landroid/view/View;->draw(Landroid/graphics/Canvas;)V
        return-void
    """))
    stickyDraw.replaceInstruction(stickyIndex,
        "invoke-static {v${stickyCall.registerC}, v${stickyCall.registerD}}, $stickyOwner->yiPatchDrawStickyHeader(Landroid/view/View;Landroid/graphics/Canvas;)V")
    // Account alone: preserve the stock line_horizontal View and all include
    // overrides (IDs and visibility used by the generated binding). An include
    // cannot override its root background, so materialize its original leaf
    // View in this night-only layout rather than recoloring the shared resource.
    val accountLine = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder().parse(resourceFile("res/layout/line_horizontal.xml")).documentElement
    if (accountLine.tagName != "View" || accountLine.getElementsByTagName("*").length != 0)
        throw PatchException("[YI Dark] Unexpected Account separator template")
    var accountTitleFound = false
    var accountScanFound = false
    var accountLines = 0
    nightXml("fragment_user_account_v1", "layout") { node ->
        when (nightId(node)) {
            "tv_account" -> {
                textContrast(node, "#FF00BAAD")
                accountTitleFound = true
            }
            "iv_add_share_camera" -> {
                nightAttr(node, "tint", "#FFCCCCCC")
                protect(node)
                accountScanFound = true
            }
        }
        if (node.tagName == "include" && node.getAttribute("layout") == "@layout/line_horizontal") {
            val line = node.ownerDocument.importNode(accountLine, true) as Element
            for (i in 0 until node.attributes.length) {
                val attr = node.attributes.item(i)
                if (attr.nodeName == "layout" && attr.namespaceURI == null) continue
                line.setAttributeNS(attr.namespaceURI, attr.nodeName, attr.nodeValue)
            }
            nightAttr(line, "background", "#FF303030")
            protect(line)
            node.parentNode.replaceChild(line, node)
            accountLines++
        }
    }
    if (!accountTitleFound || !accountScanFound || accountLines != 17)
        throw PatchException("[YI Dark] Unexpected Account layout: title=$accountTitleFound scan=$accountScanFound lines=$accountLines")
    nightXml("account_common_card_bg") { node ->
        if (node.tagName == "path" && node.hasAttributeNS(NIGHT_NS, "fillColor"))
            node.setAttributeNS(NIGHT_NS, "android:fillColor", "#FF1B1B1B")
    }
    nightXml("ic_icons_microphone") { node ->
        if (node.tagName == "path" && node.hasAttributeNS(NIGHT_NS, "strokeColor"))
            node.setAttributeNS(NIGHT_NS, "android:strokeColor", "#FFFFFFFF")
    }
    nightXml("bg_round_corners_white_right") { node ->
        if (node.tagName == "solid") node.setAttributeNS(NIGHT_NS, "android:color", "#FF222222")
    }
    // Reuse the stock microphone background ID. Only its night-qualified drawable
    // changes; no new resource entry or public.xml allocation is required.
    nightXml("bg_intercom_mode") { node ->
        if (node.tagName == "solid") node.setAttributeNS(NIGHT_NS, "android:color", "#FF303030")
    }
    // The landscape speaker is a background selector, unlike the portrait
    // speaker's src. Keep both original white vector states and disable Force Dark
    // on these image buttons only. Tint the correct drawable channel, not the view.
    document("res/layout/fragment_camera_player.xml").use { doc ->
        val nodes = doc.getElementsByTagName("ImageButton")
        var found = 0
        for (i in 0 until nodes.length) {
            val node = nodes.item(i) as Element
            val id = node.getAttributeNS(NIGHT_NS, "id").substringAfterLast('/')
            val channel = when (id) {
                "btnListen" -> "tint"
                "btnListen2" -> "backgroundTint"
                else -> continue
            }
            node.setAttributeNS(NIGHT_NS, "android:forceDarkAllowed", "false")
            node.setAttributeNS(NIGHT_NS, "android:$channel", "#FFFFFFFF")
            if (id == "btnListen2")
                node.setAttributeNS(NIGHT_NS, "android:background", "@drawable/ic_h_voice_off")
            found++
        }
        if (found != 2) throw PatchException("[YI Dark] Camera audio controls missing")
        // Do not let the app's Force Dark transform the actual video subtree.
        // This preserves the source colors; a timestamp baked into the stream
        // cannot be recolored independently by this change.
        val players = doc.getElementsByTagName("com.xiaoyi.camera.sdk.AntsVideoPlayer3")
        val player = (0 until players.length).map { players.item(it) as Element }
            .singleOrNull { it.getAttributeNS(NIGHT_NS, "id").substringAfterLast('/') == "videoPlayer" }
            ?: throw PatchException("[YI Dark] Camera video view missing")
        player.setAttributeNS(NIGHT_NS, "android:forceDarkAllowed", "false")
    }
    // Keep portrait icons untouched. Replace only the small drawable loads feeding
    // the landscape button M, including initialization and audio start/stop paths.
    val cameraClass = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment;"
    val drawables = "Lcom/ants360/yicamera/R${'$'}drawable;"
    val landscapeAudioSites = mutableListOf<String>()
    for (method in mutableClassDefBy(cameraClass).methods) {
        val instructions = method.implementation?.instructions?.toList() ?: continue
        for (index in 1 until instructions.lastIndex) {
            val ins = instructions[index]
            if (ins.opcode != Opcode.SGET || ins !is OneRegisterInstruction) continue
            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (ref.definingClass != drawables || ref.type != "I") continue
            val replacement = when (ref.name) {
                "ic_icons_audio_off_28px" -> "ic_h_voice_off"
                "ic_icons_audio_on_28px" -> "ic_h_voice_on"
                else -> continue
            }
            val button = (instructions[index - 1] as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            val call = (instructions[index + 1] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (button.definingClass != cameraClass || button.name != "M" ||
                button.type != "Landroid/widget/ImageButton;" || call.definingClass != "Landroid/view/View;" ||
                call.name != "setBackgroundResource" || call.parameterTypes.map { it.toString() } != listOf("I") || call.returnType != "V") continue
            method.replaceInstruction(index, "sget v${ins.registerA}, $drawables->$replacement:I")
            landscapeAudioSites.add(method.name)
        }
    }
    if (landscapeAudioSites.sorted() != listOf("D9", "I8", "v9"))
        throw PatchException("[YI Dark] Unexpected landscape audio sites: $landscapeAudioSites")
    document("res/layout/activity_player.xml").use { doc ->
        val nodes = doc.getElementsByTagName("ImageButton")
        for (i in 0 until nodes.length) {
            val node = nodes.item(i) as Element
            if (node.getAttributeNS(NIGHT_NS, "id").substringAfterLast('/') in listOf("btnTalk", "btnSpeak")) {
                node.setAttributeNS(NIGHT_NS, "android:forceDarkAllowed", "false")
                // The stock shape is already white in light mode. Remove the
                // white tint so it does not override the night shape's fill.
                node.removeAttributeNS(NIGHT_NS, "backgroundTint")
            }
        }
    }
    // Native elevation and outline are already present (4dp); recolor
    // the existing shadow rather than adding a glow, border or extra layer.
    nightXml("activity_player", "layout") { node ->
        if (nightId(node) in listOf("btnTalk", "btnSpeak")) {
            nightAttr(node, "outlineAmbientShadowColor", "#66FFFFFF")
            nightAttr(node, "outlineSpotShadowColor", "#B3FFFFFF")
            protect(node)
            node.removeAttributeNS(NIGHT_NS, "backgroundTint")
        }
    }
    document("res/layout/fragment_video_seekbar.xml").use { doc ->
        val nodes = doc.getElementsByTagName("*")
        for (i in 0 until nodes.length) {
            val node = nodes.item(i) as Element
            if (node.getAttributeNS(NIGHT_NS, "id").substringAfterLast('/') in listOf("llCloudSdCard", "imb_cloud", "imb_sdcard", "horizontalVideoSeekBar", "horizontalVideoSeekBarSdcard") ||
                node.getAttributeNS(NIGHT_NS, "background").substringAfterLast('/') == "bg_round_corners_white_right")
                node.setAttributeNS(NIGHT_NS, "android:forceDarkAllowed", "false")
        }
    }
    // Retain native bitmap-backed zjSwitch and its hitbox, measurement and callbacks.
    // These are alternate bitmap resources of the exact original density/dimensions.
    val bitmaps = mapOf(
        "res/drawable-night-xxhdpi-v4/switch_close.webp" to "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",
        "res/drawable-night-xxhdpi-v4/switch_open.webp" to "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",
        "res/drawable-night-xxhdpi-v4/yh_ptz_icon_switch_off_disable.webp" to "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",
        "res/drawable-night-xxhdpi-v4/yh_ptz_icon_switch_on_disable.webp" to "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",
        "res/drawable-night-xxhdpi-v4/alarm_unselect.webp" to "UklGRpABAABXRUJQVlA4TIMBAAAvMUAMEFVAbhtJkjT+v+jy7G4flbkGRFVGwBEAwGAT27bt5ANOnmCr7guszbZ9W9Zqzgdq31x3UsA2YNs24GQ7vZC8IS9EJmXakTvvfva4c2Raiizr2nqdg7Z1CtFgwu8zQjptg85DtgYboGqA+elSZqsCbO/Bt6GhGfrN5WzNGgf/JcLeDeS19pw3wJsD+D6IBQ1gEf4RVEfGV1+F8UF9AEnFyPrbG5Vzv+psUqA5+w5zl9XlRYt3JwJSJPtiF4i8c1dxZl8uWVfKNOcPXBofRKE21y/KCpVs5d+/RBW6kq1K+UFkDKdUeg18ccVQC427kIEplkdKWRvVWFUwrbOaM46EqhlH7miqGXe+UavB8aKRauD9dFA/wPTesUnHgTq+nI6vs+MPaPjL6v/kOQlluVs0OFKH6zU4a597R8x+eUIkFstSqCPpGtK0O7GTbXGtFXADG/4fNI8kwbf9vt0M/lqDYnjibNVhW21prkAb2q4tTZsN0FVKqp2suWsTjOybmQAA",
        "res/drawable-night-xxhdpi-v4/ic_back_pressed.webp" to "UklGRlwCAABXRUJQVlA4TE8CAAAvU8AUEDXAiSRJksSfrJO4uywltPvaImRBkmzaVti2bdu2bevLtm3btm3btv1sHC8GbtvGcSPMgLv73n7wvvkaDBTwc0LMz6ozRypxtYTWICTw3nNHpST8pqHeh54H/B0RsA4FfGkaM8JoHhjNI/yICFsAljwjb4iIbWDKIYyEMFvZQAhKQMLqBlJ7IiFpfwOlD2MBbDYPbzMBWVvHGLoTkHN0eJ0YCuCwd2AFXQGKx9TAtaItQNnZ4bUkwO14HroP0gKqAtSdAFOgGhq43ECoS4Df+U4hTBWugdBou9geRDWygqfr5khVokhc+t3sFNwokkLK4PD+K0Nc8IzcH2etEmQFiF/oRxRw0Jl62PirAGFhDBaeDi8PSSEl7XkDphN+AUIeN/7IbjyV6Dy8TEQJEDnZMgGv8ZwD2/qWC8rQGsX3uKE4ItIQNAPg23jE17DINILsckMdeqJQ6z6eoJyRiExAH9g2Xgk3QiRqjtADnUaIUssxH1fkGiFMbaD7/uITiYZFpNz/XZ4ZwEgUcrXALEi3lBshdHVH6Cu5RohAkX+7vDGFmSikyo7QI43INUcZyLZ+UmlMDL4cf4HZfGTVCBHLO645XuhH3m/lghwPBLQbIVxp/uzyhT2sxpks7Qi9M42EUv3fxn+GMBuhRL93+cYFdqIQijtCH5lFQtH+beMn9obgiPZrl7bIAL6wLXcIK9+LBPm75AVFRbCF+jFkC2bmwxY8flBfxbP0UY+X358MmAFoJcHiYAkEgHInGXXsqys6Eoyp4oD7vfAn4gEA",
        "res/drawable-night-xhdpi-v4/ic_camera_connection_back.webp" to "UklGRtoCAABXRUJQVlA4TM4CAAAvOMANEAWDto0kDX+w5rD3toMgAoJra2uUP39anJnB3aG4w7hrM02Duzs0OBSXNg3ubIMlsBF3eOtw4EZSI9XlMNA79Ay8YUh4w8jRwE/UaVCnFkFGedghezfJPKYcWdQryMGolpGNX6d5JyR+GStgGEnOhXHYbyXyBa1YYhPZgrLa0yk/0iNLC5UHWyHfirY8GwxEm8qLKIJz9dXVKDemOw2iM6+lXjgCWWqENDu8CyvGRpWXpJ3KtrLWGhzh/j1DYVzylkpHf29F2+RYc6UmCsM3RvCLfuYxj/lMtrYhmzei8NeENKmriHQm443BZkKVHsiBFmbzL+SZLx7qPQHQBWoMqX7FaCqWzhOA20SOYktP6zjPH4yeAdxjIkEk+Td43hgOrwBuMeGV6LyxJTGFyzuASzQdhIY5SCXHBvMO4AiNk2AKd2DVFsLrE4CWP4bw4i/zqM3g9w1ARZsWRTpYkRGB9w3goHKtaOoQ1AkmQdg3gL3S7xSxdJEwgm8AO0NKLMqRZi0pOz8Atoa0mFacFIgWPwA2h9QYUSmf9I9+fwCmN5BhJRCj1w8AaeFD9hfdfgDM938JB9LpB8BiiT26IdakRXq0+QGw1LUt2ruNZINbabhH5iCmPbScj4tweAamtrWVY0LZMyC8CTeGxzoSeSfjsessl6Z6/Y991VrRJnzGzcAU7uk+tcX+5B2AGkWT0Wd7biqCwzuA+KQWNLwn4yjurB6dJLu6FfSFZCd0Q1ZvzuV/tUQtqxB0fGlASbyLsNr8PizR2dO0hjLqXzHKo6ldQqGT/3OdYkc7b5U7UZu4icKxcdRxpCxSI5VMqMHbk5e2E91GlFXI0W1MbHFEsUUUnzcpPKVLPpafSpCanZLxNKLo+vTERTbPIfUHicym7fAnUVG1EskUU9rY1KvEKVfLRjRhz5YOxeien8XiWLXoN2LKmEEtHMrSwhsC",
        "res/drawable-night-xxhdpi-v4/icon_alexa_logo.webp" to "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",
        "res/drawable-night-xxhdpi-v4/device_login_msg_enable.webp" to "UklGRnwEAABXRUJQVlA4TG8EAAAvaAAaEDVQ1vbPkGTdRpS6x1gd2z5nZdtbrmzvdA322dm2bRSyIr57OKezOvN5Mmo7T3wRkm3bNm2ntXvaQ2zbtu38gJOHWmzbtm3btm3bePbrdQduIymSe45pYKFn915QdiET5KQmzYvkzB4h2rCSl6hFYSVtCOWMbjzDulHoli3KcAGNwYWSJ9rwDy2Cf7TJEV1IQw2PmUdfOhX6Mo/H1oI0uuSH+iTVB4kmixWhiVAlifq5IQ9voJJC7/XrIilQeUOezLAAKnE0aqqMxEFlQWbfTjqULDo1V4dOZKmkUyYrLFRlZpv6MFOVhTkh4KfK71YLAXmE8pMgIzRRZUq7GgmVJhlhuCo12xEqwzPCOihxbatEnMq6jHAMyoO2hHIsI5yDcqUtoZxbniuOLNHTS/SxJVp/l2iLtDzb2CXaayzPfnCJ9uyZ5ircaZOrLEv2RXqG2Vch4AhaBZlE5YdIDqNtMCa7+xyoj9D6+FKgyuDMsEZVzlGwYRZDLT5ClZ5ZoZ+q7CCscV5GcR5CJY36GaFubXDY3WZbSiFe1MaOUtkgjAe1VwkrzSjFGG6iFnxOm+lKkAWGQeUjBZurE8uw5c/MCE5ocSySN0SNQ90jL3+gtpiB/dM/JsGJsamZqEzABFMzXJ6W6Rxj0CpNiGFpc4RaOFeSElngDH9o2vWqy2coSRRvkgL2Qa3gF4+5xOksd3kVoj+gApI6LnSCypLGyjAPM1OVibHr7BQMrAp69CjPi+Df5A9lOk+9pEqTWUeoUy/ZoSdwxWmuspvAoeBcE1NQLhPqEh/aJJP/hPEazuBJA4GueMAcfrWPQEdOMQGVqA5RUpUZTeZRMMEnAtfK3/6UzF1ng7VyrgjKG4Lu0BUqXZtwG+rRglpAvVNPX6A+YwaaunaHgVAp04DyUF/QN9RghR5sDpo2d4cZULIIGhCreo7AofX19K3wfZiJ4ufusLhNvs8SRLpJoOspgX16p2SsEv2RvzPMg/K6CQcr4ksjC2aSCu6wKihrT14BU5U56naGOqRBRjdP0xLf0bdgDJG32SDwPz3lbAms0LK7h1RlWHOGxck1wYIPQc8X2FNKjTOpSU77ebatPVi0nzf95H61FdmecgVEFVPFnDAxmUOyv5GanoFghQt8EhLM01KQE9on6nUCa+/xRNfaU2CPWzgw9D1UJuKVvHLLFJfodzYIelTvA8f2EfTpkFfD/6oxeSV9aU0Co3tttsGaP2AGVwpcMVJ2+kUlQsqMpfJCFbISTOEigRv0BJ+YQnSBoWCDYLN3ICrGLbklzPMVU6jgexcKtO9QL/rFwwJ1s6dNzcGYFMvkZpKXN3MFeqOtRgZWDNU2tid4xxRmkKT++c01qEv8zFxlAt+73Z5WrRjo2eBMj4BzMyVKm7M8KB7joZr4s1cVUQuTtC+FZXn4nbq8gQtPYAHzCDI9oUBeVpCVaFRJnKrhNR0zPkVClbQmxSWLV9wmirC8z/rEyNg+TYzb0sl0Lh1kCbGU34XF31cKAA==",
        "res/drawable-night-xxhdpi-v4/device_login_msg_disable.webp" to "UklGRlgEAABXRUJQVlA4TEwEAAAvaAAaEDVQkiRbdehs474n/GhmhhHTjJmZ7TUw2yNmZgbpwanFWVd61/GOPPxxOkLStG3H3g5o88zE3H0zSW3bbbSuo12tnW333dW2P+xqN6it4J0JDgeSJEVRNd4XoA6Nuy+IY8iIPIYyWQwlzz0EpnGUJmQKjjKN4Bnm8gY7Fcx1C2UkMSiS4ROm8RcF4m94hAq6kMELdlFLRYhdvEAmYir8wRji/CYxPrYkknlijDco5H1WGhbuzouyMtNEoTPYlz0JjI8BKXta2Ofs7NlOBc8BFZJEF2X+pmwvyQ/b3U0I/ITEz6KHgMIsQwRHMB6SWB9FEiQx3hGshiSGliFIYrUjiCDRFoUSJCJHcA0ST0sRJK45giQkMqUIEsk9Gu3R6j06bI/e3z2KSPsTY/eo1fh/bgeDQpr+S8vu1Kvw0L9XiaCCuMx90UWFRxfONRSJLmr9QVbhIIl17ua5nFfcbviW54LlziCCJHGX0oFeDCP4BElioStYAkniDFmD/TISvHB3EtGVDSWxlFLeQBKfSPg5A0+zrWSVRETW8RDKZuwENQQ/zSCfKB3OjpVx4q8uAzWgBtYMeE/tOjgIe1koLeiB/bPEYqixopZRAzJoBJmmbHRYhyKbYFl2wiBXT6ZnJKjFXyaP/eryCRIxiSEscB6SOvrNy65zlbjOk94D8yd0RDxyogKSODiYGXah1ejoL3c7IKlMJDGjC7ymB/1D/KVs/BjBwCHaCkhqvON4M0ll4Wp3OVUtUVxrrQGJDGFMeF9iJv/Joglq6VW1ShJLT/sHfnaaJCZ0qTVIonZESEASm4foayWDrySZGmvQ3ZZqE9K1epB4P+KEGkiKIbLwcLFkbgM6ikcllWSqkrysBclqRg6vlA1AP0l6Q22htpuDkjjHBjsxHmyGJMIANELSNZJY2k1ExCfUMvZpXN9FWwzAQRhoJqnUIraoRDbzhN5ax/xZOhrsgkTTEFzuhL5Vq2TLYWDwpEo+uhEanR4jRkPEBTaBJIw+Vom8VC1ID0hyrmWgzohRiYGsHnZY3Mqo5YX6EqRbJAs7aNl4T+08JzYLW9M4y8d+86yktlDJF0wnrJ8nWG96MCeZmkkqEVFLJiJqE7HhFTDouyx4gllG0j2SmMkOuMSdThAxFbWYSX6CTsMyvryltRnpJwck2ehp0F9OkcwklSTuhX/p1vkyfRYZSM9aqmz4jWngNpWYS2aO+kXLwLqszBcMhIE6l0liKuJTKzBXqSWHJBPvafQM7IQ3w9wfbGDFfO0yM7UkLvKOnzwjiYi5l600IIutzBtNIe97guk86KCJShKV2kwSF/tUBwbGlvjrazCCNpgVrH3pQadZmErioGs9B5Jk7ITLj+K0GWT61tviW9oS5y3L5ed3RvB+h83DFuzy+uMFhRyEkSQoTzQNdTqdXdQiazPbIx5SS1a4lmXZLFvfn7Bbdtcu20FrpN8xLP6+Eg=="
    )
    for ((name, data) in bitmaps) {
        val file = resourceFile(name, copy = false)
        file.parentFile.mkdirs()
        file.writeBytes(Base64.getDecoder().decode(data))
    }
    val sw = mutableClassDefBy(NATIVE_SWITCH)
    val init = sw.methods.single { it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "V" }
    init.addInstructionsWithLabels(0, """
        sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v1, 0x1d
        if-lt v0, v1, :stock
        const/4 v0, 0x0
        invoke-virtual {p0, v0}, Landroid/view/View;->setForceDarkAllowed(Z)V
        :stock
        nop
    """.trimIndent())

    // Explicitly shade labels and dividers only in App Settings, keeping the original row layout.
    val labelOwner = mutableClassDefBy(NATIVE_LABEL)
    labelOwner.methods.add(renderingMethod(NATIVE_LABEL, "yiPatchNightSettingsRow", emptyList(), "V", 4, 1, """
        move-object v0, p0
        $nightGuard
        const/4 v2, 0x0
        iget-object v0, p0, $NATIVE_LABEL->o:Landroid/widget/TextView;
        if-eqz v0, :description
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v1, 0xffb0b0b0
        invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V
        :description
        iget-object v0, p0, $NATIVE_LABEL->p:Landroid/widget/TextView;
        if-eqz v0, :top
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v1, 0xffb0b0b0
        invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V
        :top
        invoke-virtual {p0}, $NATIVE_LABEL->getDescriptionView()Landroid/view/View;
        move-result-object v0
        instance-of v1, v0, Landroid/widget/TextView;
        if-eqz v1, :divider_top
        check-cast v0, Landroid/widget/TextView;
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v1, 0xffb0b0b0
        invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V
        :divider_top
        iget-object v0, p0, $NATIVE_LABEL->i:Landroid/view/View;
        if-eqz v0, :bottom
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v1, 0xff303030
        invoke-virtual {v0, v1}, Landroid/view/View;->setBackgroundColor(I)V
        :bottom
        iget-object v0, p0, $NATIVE_LABEL->h:Landroid/view/View;
        if-eqz v0, :arrow
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v1, 0xff303030
        invoke-virtual {v0, v1}, Landroid/view/View;->setBackgroundColor(I)V
        :arrow
        iget-object v0, p0, $NATIVE_LABEL->j:Landroid/view/View;
        instance-of v1, v0, Landroid/widget/ImageView;
        if-eqz v1, :light
        check-cast v0, Landroid/widget/ImageView;
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v1, 0xffbdbdbd
        invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setColorFilter(I)V
        :light
        nop
    """))
    val settings = mutableClassDefBy(NIGHT_SETTINGS)
    settings.methods.add(renderingMethod(NIGHT_SETTINGS, "yiPatchNightSettingsRows", listOf("Landroid/view/View;"), "V", 6, 1, """
        invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
        move-result-object v0
        instance-of v1, v0, Landroid/view/ViewGroup;
        if-eqz v1, :done
        check-cast v0, Landroid/view/ViewGroup;
        const/4 v1, 0x0
        :loop
        invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I
        move-result v2
        if-ge v1, v2, :done
        invoke-virtual {v0, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
        move-result-object v2
        instance-of v3, v2, $NATIVE_LABEL
        if-eqz v3, :next
        check-cast v2, $NATIVE_LABEL
        invoke-virtual {v2}, $NATIVE_LABEL->yiPatchNightSettingsRow()V
        :next
        add-int/lit8 v1, v1, 0x1
        goto :loop
        :done
        nop
    """))

    // Canvas-rendered timelines. Replace only reads of the original tick/text colors,
    // not event colors, positions or touch behavior. This also works after configuration changes.
    data class Timeline(val owner: String, val ticks: Set<String>, val text: String, val bg: String?, val theme: String?)
    val specs = listOf(
        Timeline("Lcom/xiaoyi/cloud/widget/AlertCloudHistorySeekBar;", setOf("o", "p"), "q", "H", "J"),
        Timeline("Lcom/xiaoyi/cloud/widget/CameraHistorySeekBar;", setOf("n", "o"), "p", "C", "K"),
        Timeline("Lcom/xiaoyi/yiplayer/view/CameraHistorySeekBar;", setOf("m", "n"), "o", "E", "P"),
        Timeline("Lcom/xiaoyi/yiplayer/view/CameraHistorySeekBar2;", setOf("m", "n"), "o", null, null)
    )
    for (spec in specs) {
        val owner = mutableClassDefBy(spec.owner)
        for ((name, color) in listOf("yiPatchNightTick" to "0xff777777", "yiPatchNightTime" to "0xffc4c4c4")) {
            owner.methods.add(renderingMethod(spec.owner, name, listOf("I"), "I", 4, 1, """
                move-object v0, p0
                $nightGuard
                const v0, $color
                return v0
                :light
                move v0, p1
            """))
        }
        owner.methods.add(renderingMethod(spec.owner, "yiPatchNightTimelineSurface", emptyList(), "V", 4, 1, """
            move-object v0, p0
            $nightGuard
            const/4 v0, 0x0
            invoke-virtual {p0, v0}, Landroid/view/View;->setForceDarkAllowed(Z)V
            :light
            nop
        """))
        val ctor = owner.methods.single { it.name == "<init>" && it.parameterTypes.joinToString("") == "Landroid/content/Context;Landroid/util/AttributeSet;I" }
        val ctorIns = ctor.implementation!!.instructions
        if (ctorIns.last().opcode != Opcode.RETURN_VOID || ctorIns.count { it.opcode == Opcode.RETURN_VOID } != 1)
            throw PatchException("[YI Dark] Unexpected timeline constructor: ${spec.owner}")
        ctor.addInstructions(ctorIns.lastIndex, "invoke-virtual/range {p0 .. p0}, ${spec.owner}->yiPatchNightTimelineSurface()V")
        var sites = 0
        for (method in owner.methods.toList()) {
            if (method.parameterTypes.joinToString("") != "Landroid/graphics/Canvas;" || method.returnType != "V") continue
            val impl = method.implementation ?: continue
            val p0 = impl.registerCount - 2
            val original = impl.instructions.toList()
            // A direct IGET immediately consumed by Paint.setColor, verified against the APK.
            for (index in (0 until original.size - 1).reversed()) {
                val ins = original[index]
                val field = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                if (ins.opcode != Opcode.IGET || field.definingClass != spec.owner || field.type != "I") continue
                val helper = if (field.name == spec.text) "yiPatchNightTime" else if (field.name in spec.ticks) "yiPatchNightTick" else continue
                val next = (original[index + 1] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference ?: continue
                if (next.definingClass != "Landroid/graphics/Paint;" || next.name != "setColor") continue
                val reg = (ins as TwoRegisterInstruction).registerA
                if (p0 > 15 || reg > 15) throw PatchException("[YI Dark] Timeline register overflow")
                method.addInstructions(index + 1, """
                    invoke-virtual {v$p0, v$reg}, ${spec.owner}->$helper(I)I
                    move-result v$reg
                """.trimIndent())
                sites++
            }
        }
        if (sites < 3) throw PatchException("[YI Dark] Timeline color targets missing: ${spec.owner}")
        if (spec.bg != null && spec.theme != null) {
            val bg = owner.methods.single { it.name == spec.bg && it.parameterTypes.joinToString("") == "Landroid/graphics/Canvas;" && it.returnType == "V" }
            // Preserve the original transparent overlay in landscape (theme 0).
            // AlertCloudHistorySeekBar draws a white NinePatchDrawable, not the layout background.
            // Tint that exact drawable when loaded; the stock draw path retains its bounds.
            if (spec.owner == "Lcom/xiaoyi/cloud/widget/AlertCloudHistorySeekBar;") {
                owner.methods.add(renderingMethod(spec.owner, "yiPatchNightTimelineBackground", emptyList(), "V", 4, 1, """
                    move-object v0, p0
                    $nightGuard
                    iget-object v0, p0, ${spec.owner}->t:Landroid/graphics/drawable/Drawable;
                    if-eqz v0, :light
                    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;
                    move-result-object v0
                    iput-object v0, p0, ${spec.owner}->t:Landroid/graphics/drawable/Drawable;
                    const v1, 0xff242424
                    invoke-virtual {v0, v1}, Landroid/graphics/drawable/Drawable;->setTint(I)V
                    :light
                    nop
                """))
                val load = owner.methods.single { it.name == "V" && it.parameterTypes.isEmpty() && it.returnType == "V" }
                val writes = load.implementation!!.instructions.withIndex().filter { (_, ins) ->
                    val field = (ins as? ReferenceInstruction)?.reference as? FieldReference
                    ins.opcode == Opcode.IPUT_OBJECT && field?.definingClass == spec.owner && field.name == "t" && field.type == "Landroid/graphics/drawable/Drawable;"
                }
                if (writes.size != 1) throw PatchException("[YI Dark] Unexpected timeline background initializer")
                load.addInstructions(writes.single().index + 1, "invoke-virtual/range {p0 .. p0}, ${spec.owner}->yiPatchNightTimelineBackground()V")
            } else bg.addInstructionsWithLabels(0, """
                move-object v0, p0
                $nightGuard
                iget v0, p0, ${spec.owner}->${spec.theme}:I
                const/4 v1, 0x1
                if-ne v0, v1, :light
                const v0, 0xff242424
                invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->drawColor(I)V
                return-void
                :light
                nop
            """.trimIndent())
        }
        homeUiLog.info("[YI Dark] ${spec.owner}: $sites native timeline color reads")
    }
}

// Dark-only palette on the vendor plan feature screen. No interaction with billing or media.
private fun installNightCloudPlanAccent(owner: String, callback: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
    val cls = mutableClassDefBy(owner)
    val js = """
        (function(){
          if(location.protocol!=='https:'||location.hostname!=='kamiapp.kamihome.com'||location.pathname!=='/')return;
          var d=document, id='yi-patch-plan-accent', active=false, pending=false;
          if(d.getElementById(id))return;
          var sheet=d.createElement('style');sheet.id=id;
          sheet.textContent='[data-yi-plan-bg]{background-color:#00BAAD!important}[data-yi-plan-fg]{color:#00BAAD!important}[data-yi-plan-border]{border-color:#00BAAD!important}[data-yi-plan-fill]{fill:#00BAAD!important}[data-yi-plan-stroke]{stroke:#00BAAD!important}';
          (d.head||d.documentElement).appendChild(sheet);
          var attrs=['bg','fg','border','fill','stroke'];
          var selector=attrs.map(function(a){return '[data-yi-plan-'+a+']';}).join(',');
          function clear(){d.querySelectorAll(selector).forEach(function(e){attrs.forEach(function(a){e.removeAttribute('data-yi-plan-'+a);});});}
          function scope(){
            if(/^#\/serviceList(?:[/?]|$)/i.test(location.hash))return true;
            if(!d.body)return false;
            var text=d.body.innerText||'';
            return (/your plan.s features/i.test(text)&&/camera plan|day history|share all your cameras/i.test(text))||(/my plans/i.test(text)&&/see plan features|purchase additional plan/i.test(text));
          }
          function blue(c){
            var m=(c||'').match(/[0-9.]+/g);if(!m||m.length<3)return false;
            var r=+m[0],g=+m[1],b=+m[2],a=m.length>3?+m[3]:1;
            return a>=0.95&&r<=130&&b>=55&&b>=g+20&&g>=r+13&&b-r>=38&&g>=b*0.30;
          }
          function mark(e,a,c){if(blue(c))e.setAttribute('data-yi-plan-'+a,'');}
          function scan(){
            pending=false;var yes=scope();
            if(!yes){if(active)clear();active=false;return;}
            active=true;
            d.querySelectorAll('header,nav,main,section,div,span,p,h1,h2,h3,h4,a,button,li,svg,path,rect,circle,line,polyline,polygon').forEach(function(e){
              var c=getComputedStyle(e);
              if(!e.hasAttribute('data-yi-plan-bg'))mark(e,'bg',c.backgroundColor);
              if(!e.hasAttribute('data-yi-plan-fg'))mark(e,'fg',c.color);
              if(!e.hasAttribute('data-yi-plan-border'))mark(e,'border',c.borderTopColor);
              if(e instanceof SVGElement){if(!e.hasAttribute('data-yi-plan-fill'))mark(e,'fill',c.fill);if(!e.hasAttribute('data-yi-plan-stroke'))mark(e,'stroke',c.stroke);}
            });
            
          }
          function queue(){if(!pending){pending=true;requestAnimationFrame(scan);}}
          new MutationObserver(queue).observe(d.documentElement,{childList:true,subtree:true,attributes:true,attributeFilter:['class','src']});
          window.addEventListener('hashchange',function(){clear();active=false;queue();});
          d.addEventListener('load',queue,true);queue();
        })();
    """.trimIndent().replace("\\","\\\\").replace("\"","\\\"").replace("\n"," ")
    cls.methods.add(renderingMethod(owner, "yiPatchNightCloudPlanAccent", listOf("Landroid/webkit/WebView;"), "V", 4, 0xa, """
        if-eqz p0, :light
        move-object v0, p0
        $nightGuard
        invoke-virtual {p0}, Landroid/webkit/WebView;->getUrl()Ljava/lang/String;
        move-result-object v0
        if-eqz v0, :light
        invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
        move-result-object v0
        invoke-virtual {v0}, Landroid/net/Uri;->getHost()Ljava/lang/String;
        move-result-object v1
        const-string v2, "kamiapp.kamihome.com"
        invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v1
        if-eqz v1, :light
        const-string/jumbo v0, "$js"
        const/4 v1, 0x0
        invoke-virtual {p0, v0, v1}, Landroid/webkit/WebView;->evaluateJavascript(Ljava/lang/String;Landroid/webkit/ValueCallback;)V
        :light
        return-void
    """))
    // At the original callback entry p1 is still the WebView, not the scratch
    // register it becomes later. Both independent host-scoped hooks run here.
    callback.addInstructions(1, "invoke-static {p1}, $owner->yiPatchNightCloudPlanAccent(Landroid/webkit/WebView;)V")
}
