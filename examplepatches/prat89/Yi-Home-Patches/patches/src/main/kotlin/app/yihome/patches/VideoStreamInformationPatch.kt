package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.ByteArrayInputStream

private const val STREAM_REFRESH = "Lapp/yihome/extension/StreamRefresh;"
private const val STREAM_BASE = "Lcom/xiaoyi/base/ui/BaseActivity;"
private const val STREAM_FRAME = "Lcom/tutk/IOTC/AVFrame;"
private const val STREAM_BUILDER = "Ljava/lang/StringBuilder;"
private const val STREAM_SETTINGS = "Lcom/ants360/yicamera/account/activity/AppSettingActivity;"
private const val STREAM_LABEL = "Lcom/xiaoyi/base/view/LabelLayout;"
private const val STREAM_SWITCH = "Lcom/xiaoyi/base/view/zjSwitch;"
private const val STREAM_PREFS = "yi_home_patch_preferences"
private const val STREAM_KEY = "stream_info_enabled"
private const val STREAM_ROW = "yi_home_patch_stream_info"
private const val STREAM_SWITCH_TAG = "yi_home_patch_stream_info_switch"
private const val STREAM_YUV = "Lcom/xiaoyi/camera/sdk/YUVData;"
private const val STREAM_CAMERA_FRAGMENT = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment;"
private const val STREAM_CAMERA = "Lcom/xiaoyi/camera/sdk/AntsCamera;"
private const val STREAM_SESSION = "Lcom/xiaoyi/camera/sdk/AntsCamera${'$'}SessionInfo;"
private const val STREAM_NS = "http://schemas.android.com/apk/res/android"

private fun streamText(builder: String, scratch: String, value: String) = """
    const-string/jumbo $scratch, "$value"
    invoke-virtual {$builder, $scratch}, $STREAM_BUILDER->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
""".trimIndent()
private fun streamInt(builder: String, register: String) =
    "invoke-virtual {$builder, $register}, $STREAM_BUILDER->append(I)Ljava/lang/StringBuilder;"

val videoStreamInformationPatch = patch(
    name = "Video stream information",
    description = "Adds an optional stream information button with live refresh of available playback statistics.",
    default = false,
) {
    category("\u200BVideo & Playback")
    compatibleWith(homeUiCompatibility)
    extendWith { streamRefreshExtension() }
    execute {
        installStreamSettings()
        // Existing controls and drawable: no new resource IDs, no dependency on PiP.
        for ((layout, portrait, landscape) in listOf(
            Triple("fragment_camera_player", "btnFullScreen", "btnListen2"),
            Triple("fragment_player", "tvCameraFullscreen", "tvCameraSuspendLand"),
            Triple("fragment_player_ball_camera", "tvCameraFullscreen", "tvCameraSuspendLand")
        )) {
            document("res/layout/$layout.xml").use { doc ->
                for (anchor in listOf(portrait, landscape)) {
                    val nodes = doc.getElementsByTagName("*")
                    val full = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
                        .singleOrNull { it.getAttributeNS(STREAM_NS, "id").substringAfterLast('/') == anchor }
                        ?: throw PatchException("[YI Stream] Missing control $layout/$anchor")
                    if ((full.parentNode as? Element)?.tagName != "LinearLayout")
                        throw PatchException("[YI Stream] Unexpected control parent: $layout/$anchor")
                    val button = full.cloneNode(true) as Element
                    button.removeAttributeNS(STREAM_NS, "id")
                    button.setAttributeNS(STREAM_NS, "android:tag", "yi_home_stream_info_${anchor}")
                    button.setAttributeNS(STREAM_NS, "android:visibility", "gone")
                    button.setAttributeNS(STREAM_NS, "android:contentDescription", "Video stream information")
                    button.setAttributeNS(STREAM_NS, "android:onClick", "yiPatchStreamInfoClick")
                    button.setAttributeNS(STREAM_NS, "android:clickable", "true")
                    button.setAttributeNS(STREAM_NS, "android:forceDarkAllowed", "false")
                    // Use a square vector as an image, never as a stretched background.
                    button.setAttributeNS(STREAM_NS, "android:background", "#00000000")
                    button.removeAttributeNS(STREAM_NS, "backgroundTint")
                    button.removeAttributeNS(STREAM_NS, "backgroundTintMode")
                    button.setAttributeNS(STREAM_NS, "android:src", "@drawable/ic_type_information_outline")
                    button.setAttributeNS(STREAM_NS, "android:scaleType", "fitCenter")
                    button.setAttributeNS(STREAM_NS, "android:tint", "#FFFFFFFF")
                    button.setAttributeNS(STREAM_NS, "android:tintMode", "src_in")
                    if (full.tagName == "ImageButton") {
                        button.setAttributeNS(STREAM_NS, "android:layout_width", "32dp")
                        button.setAttributeNS(STREAM_NS, "android:layout_height", "32dp")
                        button.setAttributeNS(STREAM_NS, "android:padding", "0dp")
                    }
                    full.parentNode.insertBefore(button, full)
                }
            }
        }

        // UI-only visibility hooks. Read existing metadata only while the panel is open.
        // No queue, statistics callback, renderer, or per-frame modifications.
        val base = mutableClassDefBy(STREAM_BASE)
        installStreamPresentation()
        installStreamMetadata()
        base.methods.add(renderingMethod(STREAM_BASE, "yiPatchStreamInfoClick", listOf("Landroid/view/View;"), "V", 4, 1, """
            invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z
            move-result v0
            if-nez v0, :done
            invoke-static {p0}, $STREAM_BASE->yiPatchStreamEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            new-instance v1, $STREAM_BUILDER
            invoke-direct {v1}, $STREAM_BUILDER-><init>()V
            invoke-virtual {p0, p1, v1}, $STREAM_BASE->yiPatchReadStream(Landroid/view/View;Ljava/lang/StringBuilder;)V
            invoke-virtual {v1}, $STREAM_BUILDER->toString()Ljava/lang/String;
            move-result-object v1
            invoke-virtual {p0, p1, v1}, $STREAM_BASE->yiPatchStreamDialog(Landroid/view/View;Ljava/lang/String;)V
            :done
            nop
        """))
        // Same read path as v0.1.32, shared by the first sample and subsequent UI refreshes.
        base.methods.add(renderingMethod(STREAM_BASE, "yiPatchReadStream", listOf("Landroid/view/View;", "Ljava/lang/StringBuilder;"), "V", 11, 1, """
            const/4 v6, 0x0
            move-object v1, p2
            const v0, 0x7f0a19d9
            invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v0
            ${playerRenderSpecs.mapIndexed { i, spec -> """
                instance-of v2, v0, ${spec.player}
                if-eqz v2, :player_next_$i
                check-cast v0, ${spec.player}
                invoke-virtual {v0}, ${spec.player}->getLastAvframe()$STREAM_FRAME
                move-result-object v5
                invoke-virtual {v0}, ${spec.player}->getLastYUVData()$STREAM_YUV
                move-result-object v6
                goto :frame
                :player_next_$i
                nop
            """.trimIndent() }.joinToString("\n")}
            ${streamText("v1", "v2", "Last processed frame: Unavailable")}
            ${streamText("v1", "v2", "\\nCodec: Unavailable\\nSource: Unavailable")}
            goto :labels
            :frame
            ${streamText("v1", "v2", "Last processed frame: ")}
            if-eqz v5, :no_frame
            invoke-virtual {v5}, $STREAM_FRAME->getVideoWidth()I
            move-result v3
            invoke-virtual {v5}, $STREAM_FRAME->getVideoHeight()I
            move-result v4
            if-lez v3, :no_size
            if-lez v4, :no_size
            ${streamInt("v1", "v3")}
            ${streamText("v1", "v2", " x ")}
            ${streamInt("v1", "v4")}
            goto :codec
            :no_size
            ${streamText("v1", "v2", "Unavailable")}
            :codec
            ${streamText("v1", "v2", "\\nCodec: ")}
            invoke-virtual {v5}, $STREAM_FRAME->getCodecId()S
            move-result v3
            ${listOf("H264" to "H.264", "H265" to "H.265", "H263" to "H.263", "MJPEG" to "MJPEG", "MPEG4" to "MPEG-4").mapIndexed { i, (field, label) -> """
                sget v2, $STREAM_FRAME->MEDIA_CODEC_VIDEO_$field:I
                if-ne v3, v2, :codec_next_$i
                ${streamText("v1", "v2", label)}
                goto :codec_done
                :codec_next_$i
                nop
            """.trimIndent() }.joinToString("\n")}
            ${streamText("v1", "v2", "ID ")}
            ${streamInt("v1", "v3")}
            :codec_done
            ${streamText("v1", "v2", "\\nSource: ")}
            invoke-virtual {v5}, $STREAM_FRAME->isLive()Z
            move-result v3
            if-eqz v3, :recorded
            ${streamText("v1", "v2", "Live")}
            goto :labels
            :recorded
            ${streamText("v1", "v2", "Recorded / non-live")}
            goto :labels
            :no_frame
            ${streamText("v1", "v2", "Unavailable\\nCodec: Unavailable\\nSource: Unavailable")}
            :labels
            ${streamText("v1", "v2", "\\nLast YUV frame: ")}
            if-eqz v6, :no_yuv
            iget v3, v6, $STREAM_YUV->width:I
            iget v4, v6, $STREAM_YUV->height:I
            if-lez v3, :no_yuv
            if-lez v4, :no_yuv
            ${streamInt("v1", "v3")}
            ${streamText("v1", "v2", " x ")}
            ${streamInt("v1", "v4")}
            goto :yuv_done
            :no_yuv
            ${streamText("v1", "v2", "Unavailable")}
            :yuv_done
            invoke-virtual {p0, p1, v1}, $STREAM_BASE->yiPatchStreamMetadata(Landroid/view/View;Ljava/lang/StringBuilder;)V
        """))
        homeUiLog.info("[YI Stream] Stream settings, proportional icons and dialog-scoped live refresh; no frame/decoder hooks")
    }
}

private fun installStreamSettings() {
    document("res/layout/activity_app_settings.xml").use { doc ->
        val groups = doc.documentElement.childNodes.let { nodes ->
            (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
        }.filter { it.tagName == "LinearLayout" }
        val group = groups.singleOrNull { it.getElementsByTagName("com.xiaoyi.base.view.LabelLayout").length in 5..11 }
            ?: throw PatchException("[YI Stream] Settings group missing")
        val rows = group.childNodes.let { nodes ->
            (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
        }.filter { it.tagName == "com.xiaoyi.base.view.LabelLayout" }
        fun id(row: Element) = row.getAttributeNS(STREAM_NS, "id").substringAfterLast('/')
        val network = rows.single { id(it) == "llNetWork" }
        val decode = rows.single { id(it) == "llDecode" }
        val template = rows.single { id(it) == "llOptOutSplash" }
        val other = rows.count { it.getAttributeNS(STREAM_NS, "tag") in setOf("yi_home_patch_dark_mode", "yi_home_patch_pip", "yi_home_patch_video_quality", "yi_home_patch_default_quality", "yi_home_patch_sd_autoplay") }
        if (rows.indexOf(decode) != rows.indexOf(network) + 1 + other)
            throw PatchException("[YI Stream] Unexpected settings order")
        val row = template.cloneNode(true) as Element
        row.removeAttributeNS(STREAM_NS, "id")
        val title = (0 until row.attributes.length).map { row.attributes.item(it) }
            .single { it.nodeName.substringAfter(':') == "layout_title" }
        title.nodeValue = "Stream Information"
        row.setAttributeNS(STREAM_NS, "android:tag", STREAM_ROW)
        row.setAttributeNS(STREAM_NS, "android:visibility", "gone")
        val quality = rows.singleOrNull { it.getAttributeNS(STREAM_NS, "tag") == "yi_home_patch_video_quality" }
        val autoplay = rows.singleOrNull { it.getAttributeNS(STREAM_NS, "tag") == "yi_home_patch_sd_autoplay" }
        group.insertBefore(row, quality ?: autoplay ?: decode)
    }
    val base = mutableClassDefBy(STREAM_BASE)
    base.methods.add(renderingMethod(STREAM_BASE, "yiPatchStreamEnabled", listOf("Landroid/content/Context;"), "Z", 4, 9, """
        const-string/jumbo v0, "$STREAM_PREFS"
        const/4 v1, 0x0
        invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        const-string/jumbo v1, "$STREAM_KEY"
        const/4 v2, 0x1
        invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
        move-result v0
    """))
    val settings = mutableClassDefBy(STREAM_SETTINGS)
    settings.methods.add(renderingMethod(STREAM_SETTINGS, "yiPatchInitStreamInfo", emptyList(), "V", 5, 1, """
        invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
        move-result-object v0
        invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
        move-result-object v0
        const-string/jumbo v1, "$STREAM_ROW"
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
        move-result-object v0
        instance-of v1, v0, $STREAM_LABEL
        if-eqz v1, :done
        check-cast v0, $STREAM_LABEL
        invoke-virtual {v0}, $STREAM_LABEL->getIndicatorView()Landroid/view/View;
        move-result-object v3
        instance-of v1, v3, $STREAM_SWITCH
        if-eqz v1, :done
        check-cast v3, $STREAM_SWITCH
        const-string/jumbo v1, "$STREAM_SWITCH_TAG"
        invoke-virtual {v3, v1}, Landroid/view/View;->setTag(Ljava/lang/Object;)V
        const-string/jumbo v1, "Stream Information"
        invoke-virtual {v3, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V
        invoke-static {p0}, $STREAM_BASE->yiPatchStreamEnabled(Landroid/content/Context;)Z
        move-result v1
        invoke-virtual {v3, v1}, $STREAM_SWITCH->setChecked(Z)V
        const/4 v1, 0x0
        invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
        :done
        nop
    """))
    val switchOwner = mutableClassDefBy(STREAM_SWITCH)
    switchOwner.methods.add(renderingMethod(STREAM_SWITCH, "yiPatchToggleStreamInfo", emptyList(), "V", 4, 1, """
        const-string/jumbo v0, "$STREAM_SWITCH_TAG"
        invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;
        move-result-object v1
        invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :done
        invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v0
        const-string/jumbo v1, "$STREAM_PREFS"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
        move-result-object v0
        const-string/jumbo v1, "$STREAM_KEY"
        invoke-virtual {p0}, $STREAM_SWITCH->c()Z
        move-result v2
        invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
        move-result-object v0
        invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
        :done
        nop
    """))
    val touch = switchOwner.methods.single { it.name == "onTouchEvent" && it.parameterTypes.joinToString("") == "Landroid/view/MotionEvent;" && it.returnType == "Z" }
    val touchIns = touch.implementation!!.instructions
    val checked = touchIns.withIndex().filter { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == STREAM_SWITCH && ref.name == "setChecked" && ref.parameterTypes.joinToString("") == "Z" && ref.returnType == "V"
    }
    if (touch.implementation!!.registerCount != 3 || touchIns.size !in 17..21 || checked.size != 1)
        throw PatchException("[YI Stream] Native switch touch changed")
    touch.addInstructions(checked.single().index + 1, "invoke-virtual {p0}, $STREAM_SWITCH->yiPatchToggleStreamInfo()V")
    val create = settings.methods.single { it.name == "onCreate" && it.parameterTypes.joinToString("") == "Landroid/os/Bundle;" && it.returnType == "V" }
    val createIns = create.implementation!!.instructions
    val sites = createIns.withIndex().filter { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == STREAM_SETTINGS && ref.name == "initView" && ref.parameterTypes.isEmpty() && ref.returnType == "V"
    }
    if (create.implementation!!.registerCount != 2 || createIns.size !in 19..23 || sites.size != 1)
        throw PatchException("[YI Stream] Settings initialization changed")
    create.addInstructions(sites.single().index + 1, "invoke-virtual {p0}, $STREAM_SETTINGS->yiPatchInitStreamInfo()V")

    // UI only: update the two tagged icons on each fragment resume. No player
    // state, decode path or callback is altered; no extra fragment methods needed.
    base.methods.add(renderingMethod(STREAM_BASE, "yiPatchStreamButtons", listOf("Landroidx/fragment/app/Fragment;"), "V", 5, 9, """
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v0
        if-eqz v0, :done
        invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v1
        invoke-static {v1}, $STREAM_BASE->yiPatchStreamEnabled(Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :hidden
        const/4 v2, 0x0
        goto :apply
        :hidden
        const/16 v2, 0x8
        :apply
        ${listOf("btnFullScreen", "btnListen2", "tvCameraFullscreen", "tvCameraSuspendLand").mapIndexed { i, anchor -> """
            const-string/jumbo v1, "yi_home_stream_info_$anchor"
            invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
            move-result-object v3
            if-eqz v3, :next_$i
            invoke-virtual {v3, v2}, Landroid/view/View;->setVisibility(I)V
            :next_$i
            nop
        """.trimIndent() }.joinToString("\n")}
        :done
        nop
    """))
    for ((cls, regs) in listOf(
        "Lcom/ants360/yicamera/fragment/CameraPlayerFragment;" to 5,
        "Lcom/xiaoyi/yiplayer/ui/BallCameraPlayerFragment;" to 10,
        "Lcom/xiaoyi/yiplayer/ui/PlayerFragment;" to 9
    )) {
        val resume = resolveUi(cls, "onResume", regs, 1)
        resume.addInstructions(0, "invoke-static {p0}, $STREAM_BASE->yiPatchStreamButtons(Landroidx/fragment/app/Fragment;)V")
    }
}

private fun installStreamPresentation() {
    val base = mutableClassDefBy(STREAM_BASE)
    base.methods.add(renderingMethod(STREAM_BASE, "yiPatchStreamDp", listOf("I"), "I", 4, 1, """
        invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;
        move-result-object v0
        iget v0, v0, Landroid/util/DisplayMetrics;->density:F
        int-to-float v1, p1
        mul-float/2addr v0, v1
        invoke-static {v0}, Ljava/lang/Math;->round(F)I
        move-result v0
    """))
    base.methods.add(renderingMethod(STREAM_BASE, "yiPatchStreamNight", emptyList(), "Z", 3, 1, """
        invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v0
        iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
        and-int/lit8 v0, v0, 0x30
        const/16 v1, 0x20
        if-ne v0, v1, :light
        const/4 v0, 0x1
        return v0
        :light
        const/4 v0, 0x0
    """))
    // Two native text widgets per row, same density and font scaling as Android.
    // p0 = activity, p1 = vertical body, p2 = one label/value line.
    base.methods.add(renderingMethod(STREAM_BASE, "yiPatchStreamRow", listOf("Landroid/widget/LinearLayout;", "Ljava/lang/String;"), "V", 13, 1, """
        const-string/jumbo v0, ": "
        const/4 v1, 0x2
        invoke-virtual {p2, v0, v1}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;
        move-result-object v0
        array-length v1, v0
        const/4 v2, 0x2
        if-ne v1, v2, :done
        new-instance v1, Landroid/widget/LinearLayout;
        invoke-direct {v1, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V
        const/4 v2, 0x0
        invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setOrientation(I)V
        const/16 v2, 0x10
        invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setGravity(I)V
        const/16 v2, 0xa
        invoke-virtual {p0, v2}, $STREAM_BASE->yiPatchStreamDp(I)I
        move-result v2
        const/4 v3, 0x0
        invoke-virtual {v1, v3, v2, v3, v2}, Landroid/view/View;->setPadding(IIII)V
        invoke-virtual {p0}, $STREAM_BASE->yiPatchStreamNight()Z
        move-result v2
        const v4, 0xff62666b
        const v5, 0xff22272c
        const v6, 0xffe8e8e8
        if-eqz v2, :colors
        const v4, 0xffb5b5b5
        const v5, 0xffeeeeee
        const v6, 0xff383838
        :colors
        new-instance v2, Landroid/widget/TextView;
        invoke-direct {v2, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V
        const/4 v3, 0x0
        aget-object v3, v0, v3
        invoke-virtual {v2, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
        invoke-virtual {v2, v4}, Landroid/widget/TextView;->setTextColor(I)V
        const/high16 v3, 0x41600000
        invoke-virtual {v2, v3}, Landroid/widget/TextView;->setTextSize(F)V
        new-instance v7, Landroid/widget/LinearLayout${'$'}LayoutParams;
        const/4 v8, 0x0
        const/4 v9, -0x2
        const/high16 v4, 0x3f800000
        invoke-direct {v7, v8, v9, v4}, Landroid/widget/LinearLayout${'$'}LayoutParams;-><init>(IIF)V
        invoke-virtual {v1, v2, v7}, Landroid/view/ViewGroup;->addView(Landroid/view/View;Landroid/view/ViewGroup${'$'}LayoutParams;)V
        new-instance v2, Landroid/widget/TextView;
        invoke-direct {v2, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V
        const/4 v7, 0x0
        aget-object v7, v0, v7
        invoke-virtual {v2, v7}, Landroid/view/View;->setTag(Ljava/lang/Object;)V
        const/4 v7, 0x1
        aget-object v0, v0, v7
        invoke-virtual {v2, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
        invoke-virtual {v2, v5}, Landroid/widget/TextView;->setTextColor(I)V
        invoke-virtual {v2, v3}, Landroid/widget/TextView;->setTextSize(F)V
        const v0, 0x800005
        invoke-virtual {v2, v0}, Landroid/widget/TextView;->setGravity(I)V
        sget-object v0, Landroid/graphics/Typeface;->DEFAULT_BOLD:Landroid/graphics/Typeface;
        invoke-virtual {v2, v0}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V
        new-instance v7, Landroid/widget/LinearLayout${'$'}LayoutParams;
        invoke-direct {v7, v8, v9, v4}, Landroid/widget/LinearLayout${'$'}LayoutParams;-><init>(IIF)V
        const/16 v0, 0x8
        invoke-virtual {p0, v0}, $STREAM_BASE->yiPatchStreamDp(I)I
        move-result v0
        invoke-virtual {v7, v0}, Landroid/view/ViewGroup${'$'}MarginLayoutParams;->setMarginStart(I)V
        invoke-virtual {v1, v2, v7}, Landroid/view/ViewGroup;->addView(Landroid/view/View;Landroid/view/ViewGroup${'$'}LayoutParams;)V
        invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V
        new-instance v0, Landroid/view/View;
        invoke-direct {v0, p0}, Landroid/view/View;-><init>(Landroid/content/Context;)V
        invoke-virtual {v0, v6}, Landroid/view/View;->setBackgroundColor(I)V
        const/4 v1, -0x1
        const/4 v2, 0x1
        invoke-virtual {p1, v0, v1, v2}, Landroid/view/ViewGroup;->addView(Landroid/view/View;II)V
        :done
        nop
    """))
    base.methods.add(renderingMethod(STREAM_BASE, "yiPatchStreamDialog", listOf("Landroid/view/View;", "Ljava/lang/String;"), "V", 15, 1, """
        new-instance v0, Landroid/widget/LinearLayout;
        invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V
        const/4 v1, 0x1
        invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V
        const/16 v1, 0x18
        invoke-virtual {p0, v1}, $STREAM_BASE->yiPatchStreamDp(I)I
        move-result v1
        const/16 v2, 0x10
        invoke-virtual {p0, v2}, $STREAM_BASE->yiPatchStreamDp(I)I
        move-result v2
        invoke-virtual {v0, v1, v2, v1, v2}, Landroid/view/View;->setPadding(IIII)V
        invoke-virtual {p0}, $STREAM_BASE->yiPatchStreamNight()Z
        move-result v3
        const v4, 0xffffffff
        const v5, 0xff22272c
        const v6, 0xff62666b
        const v7, 0xff008b84
        if-eqz v3, :colors
        const v4, 0xff242424
        const v5, 0xffeeeeee
        const v6, 0xffaaaaaa
        const v7, 0xff00b6ad
        :colors
        new-instance v3, Landroid/widget/TextView;
        invoke-direct {v3, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V
        const-string/jumbo v8, "Stream information"
        invoke-virtual {v3, v8}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
        const/high16 v8, 0x41a00000
        invoke-virtual {v3, v8}, Landroid/widget/TextView;->setTextSize(F)V
        invoke-virtual {v3, v5}, Landroid/widget/TextView;->setTextColor(I)V
        sget-object v8, Landroid/graphics/Typeface;->DEFAULT_BOLD:Landroid/graphics/Typeface;
        invoke-virtual {v3, v8}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V
        const/4 v8, 0x0
        invoke-virtual {v3, v8, v8, v8, v2}, Landroid/view/View;->setPadding(IIII)V
        invoke-virtual {v0, v3}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V
        const-string/jumbo v3, "\\n"
        invoke-virtual {p2, v3}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
        move-result-object v3
        const/4 v8, 0x0
        array-length v9, v3
        :rows
        if-ge v8, v9, :footer
        aget-object v10, v3, v8
        invoke-virtual {p0, v0, v10}, $STREAM_BASE->yiPatchStreamRow(Landroid/widget/LinearLayout;Ljava/lang/String;)V
        add-int/lit8 v8, v8, 0x1
        goto :rows
        :footer
        new-instance v3, Landroid/widget/TextView;
        invoke-direct {v3, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V
        const-string/jumbo v8, "Updated every second while open. Values may lag after switching quality."
        invoke-virtual {v3, v8}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
        const/high16 v8, 0x41400000
        invoke-virtual {v3, v8}, Landroid/widget/TextView;->setTextSize(F)V
        invoke-virtual {v3, v6}, Landroid/widget/TextView;->setTextColor(I)V
        const/4 v8, 0x0
        invoke-virtual {v3, v8, v2, v8, v8}, Landroid/view/View;->setPadding(IIII)V
        invoke-virtual {v0, v3}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V
        move-object v11, v0
        new-instance v3, Landroid/widget/ScrollView;
        invoke-direct {v3, p0}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V
        invoke-virtual {v3, v0}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V
        new-instance v0, Landroid/app/AlertDialog${'$'}Builder;
        invoke-direct {v0, p0}, Landroid/app/AlertDialog${'$'}Builder;-><init>(Landroid/content/Context;)V
        invoke-virtual {v0, v3}, Landroid/app/AlertDialog${'$'}Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog${'$'}Builder;
        const-string/jumbo v3, "Close"
        const/4 v8, 0x0
        invoke-virtual {v0, v3, v8}, Landroid/app/AlertDialog${'$'}Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface${'$'}OnClickListener;)Landroid/app/AlertDialog${'$'}Builder;
        invoke-virtual {v0}, Landroid/app/AlertDialog${'$'}Builder;->show()Landroid/app/AlertDialog;
        move-result-object v0
        invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;
        move-result-object v3
        if-eqz v3, :button
        sget v8, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v9, 0x1d
        if-lt v8, v9, :bg
        invoke-virtual {v3}, Landroid/view/Window;->getDecorView()Landroid/view/View;
        move-result-object v8
        const/4 v9, 0x0
        invoke-virtual {v8, v9}, Landroid/view/View;->setForceDarkAllowed(Z)V
        :bg
        new-instance v8, Landroid/graphics/drawable/GradientDrawable;
        invoke-direct {v8}, Landroid/graphics/drawable/GradientDrawable;-><init>()V
        invoke-virtual {v8, v4}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V
        int-to-float v1, v1
        invoke-virtual {v8, v1}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V
        invoke-virtual {v3, v8}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V
        :button
        const/4 v1, -0x1
        invoke-virtual {v0, v1}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;
        move-result-object v3
        if-eqz v3, :refresh
        invoke-virtual {v3, v7}, Landroid/widget/TextView;->setTextColor(I)V
        const/4 v1, 0x0
        invoke-virtual {v3, v1}, Landroid/widget/TextView;->setAllCaps(Z)V
        :refresh
        new-instance v3, $STREAM_REFRESH
        invoke-direct {v3, p0, p1, v11, v0}, $STREAM_REFRESH-><init>(${STREAM_BASE}Landroid/view/View;Landroid/view/View;Landroid/app/AlertDialog;)V
        invoke-virtual {v0, v3}, Landroid/app/Dialog;->setOnDismissListener(Landroid/content/DialogInterface${'$'}OnDismissListener;)V
        const-wide/16 v8, 0x3e8
        invoke-virtual {v11, v3, v8, v9}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        nop
    """))
}

// Resolve the fragment owning the clicked control by walking its view ancestors.
// AndroidX stores a keyed fragment tag on the fragment root (verified in H0/o0).
// No changes to decoder, frame queue, callbacks or session lifecycle.
private fun installStreamMetadata() {
    val fragment = mutableClassDefBy(STREAM_CAMERA_FRAGMENT)
    fragment.methods.add(renderingMethod(STREAM_CAMERA_FRAGMENT, "yiPatchAppendStreamMetadata", listOf("Ljava/lang/StringBuilder;"), "V", 8, 1, """
        ${streamText("p1", "v0", "\\nData rate (YI Home): ")}
        iget-object v1, p0, $STREAM_CAMERA_FRAGMENT->V1:Landroid/widget/TextView;
        if-eqz v1, :rate_missing
        invoke-virtual {v1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;
        move-result-object v1
        if-eqz v1, :rate_missing
        invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;
        move-result-object v1
        const-string/jumbo v0, "KB/s"
        invoke-virtual {v1, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
        move-result v2
        if-eqz v2, :rate_missing
        invoke-virtual {p1, v1}, $STREAM_BUILDER->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
        goto :fps
        :rate_missing
        ${streamText("p1", "v0", "Unavailable")}
        :fps
        ${streamText("p1", "v0", "\\nFPS: ")}
        # Stock onFrameRateCalculate(I) stores the reported integer in q2 (long).
        iget-wide v1, p0, $STREAM_CAMERA_FRAGMENT->q2:J
        const-wide/16 v3, 0x0
        cmp-long v0, v1, v3
        if-lez v0, :fps_missing
        const-wide/16 v3, 0xf0
        cmp-long v0, v1, v3
        if-gtz v0, :fps_missing
        invoke-virtual {p1, v1, v2}, $STREAM_BUILDER->append(J)Ljava/lang/StringBuilder;
        goto :connection
        :fps_missing
        ${streamText("p1", "v0", "Unavailable")}
        :connection
        ${streamText("p1", "v0", "\\nConnection (SDK): ")}
        iget-object v1, p0, $STREAM_CAMERA_FRAGMENT->w:$STREAM_CAMERA
        if-eqz v1, :connection_missing
        invoke-virtual {v1}, $STREAM_CAMERA->isConnected()Z
        move-result v2
        if-eqz v2, :connection_missing
        invoke-virtual {v1}, $STREAM_CAMERA->getSessionInfo()$STREAM_SESSION
        move-result-object v1
        if-eqz v1, :connection_missing
        iget-object v1, v1, $STREAM_SESSION->modeDes:Ljava/lang/String;
        ${listOf("LAN", "P2P", "Relay", "TCP").map { mode -> """
            const-string/jumbo v0, "$mode"
            invoke-virtual {v0, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
            move-result v2
            if-nez v2, :connection_text
        """.trimIndent() }.joinToString("\n")}
        goto :connection_missing
        :connection_text
        invoke-virtual {p1, v0}, $STREAM_BUILDER->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
        goto :done
        :connection_missing
        ${streamText("p1", "v0", "Unavailable")}
        :done
        nop
    """))
    val base = mutableClassDefBy(STREAM_BASE)
    base.methods.add(renderingMethod(STREAM_BASE, "yiPatchStreamMetadata", listOf("Landroid/view/View;", "Ljava/lang/StringBuilder;"), "V", 9, 1, """
        move-object v0, p1
        const/4 v4, 0x0
        :ancestor
        if-eqz v0, :no_owner
        sget v1, Landroidx/fragment/R${'$'}id;->fragment_container_view_tag:I
        invoke-virtual {v0, v1}, Landroid/view/View;->getTag(I)Ljava/lang/Object;
        move-result-object v1
        instance-of v2, v1, $STREAM_CAMERA_FRAGMENT
        if-eqz v2, :parent
        check-cast v1, $STREAM_CAMERA_FRAGMENT
        move-object v4, v1
        goto :no_owner
        :parent
        invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
        move-result-object v1
        instance-of v2, v1, Landroid/view/View;
        if-eqz v2, :no_owner
        check-cast v1, Landroid/view/View;
        move-object v0, v1
        goto :ancestor
        :no_owner
        if-eqz v4, :fallback
        invoke-virtual {v4, p2}, $STREAM_CAMERA_FRAGMENT->yiPatchAppendStreamMetadata(Ljava/lang/StringBuilder;)V
        goto :quality
        :fallback
        ${streamText("p2", "v1", "\\nData rate (YI Home): ")}
        ${listOf("tvKbps", "tvSpeed", "tvSpeedLand").mapIndexed { i, id -> """
            sget v1, Lcom/ants360/yicamera/R${'$'}id;->$id:I
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            instance-of v2, v1, Landroid/widget/TextView;
            if-eqz v2, :rate_next_$i
            check-cast v1, Landroid/widget/TextView;
            invoke-virtual {v1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;
            move-result-object v1
            if-eqz v1, :rate_next_$i
            invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;
            move-result-object v1
            const-string/jumbo v2, "KB/s"
            invoke-virtual {v1, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
            move-result v2
            if-eqz v2, :rate_next_$i
            invoke-virtual {p2, v1}, $STREAM_BUILDER->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            goto :rate_done
            :rate_next_$i
            nop
        """.trimIndent() }.joinToString("\n")}
        ${streamText("p2", "v1", "Unavailable")}
        :rate_done
        ${streamText("p2", "v1", "\\nFPS: Unavailable\\nConnection (SDK): Unavailable")}
        :quality
        ${streamText("p2", "v1", "\\nSelected quality: ")}
        # Read real menu labels even if controls are hidden. Prefer the active layout's labels.
        ${listOf("tvCameraResolutionNew", "tvCameraResolutionNewLand", "tvCameraResolution", "tvCameraResolutionLand", "rlResolutionPortrait", "rlResolutionLandscape").mapIndexed { i, id -> """
            sget v1, Lcom/ants360/yicamera/R${'$'}id;->$id:I
            invoke-virtual {p0, v1}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
            move-result-object v1
            instance-of v2, v1, Landroid/widget/TextView;
            if-eqz v2, :quality_next_$i
            check-cast v1, Landroid/widget/TextView;
            invoke-virtual {v1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;
            move-result-object v1
            invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z
            move-result v2
            if-nez v2, :quality_next_$i
            invoke-virtual {p2, v1}, $STREAM_BUILDER->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;
            goto :done
            :quality_next_$i
            nop
        """.trimIndent() }.joinToString("\n")}
        ${streamText("p2", "v1", "Unavailable")}
        :done
        nop
    """))
}

// Dedicated per-dialog task. No activity fields, global timer, player hooks or new resource IDs.
// The public extension supplier merges this tiny class before the patch runs.
private fun streamRefreshExtension(): ByteArrayInputStream {
    val cls = STREAM_REFRESH
    val args = listOf(STREAM_BASE, "Landroid/view/View;", "Landroid/view/View;", "Landroid/app/AlertDialog;")
    val fields = listOf("activity", "anchor", "body", "dialog").zip(args)
        .map { (name, type) -> renderingField(cls, name, type, 0x12) }
    val constructor = renderingMethod(cls, "<init>", args, "V", 5, 0x10001, """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p1, p0, $cls->activity:$STREAM_BASE
        iput-object p2, p0, $cls->anchor:Landroid/view/View;
        iput-object p3, p0, $cls->body:Landroid/view/View;
        iput-object p4, p0, $cls->dialog:Landroid/app/AlertDialog;
    """)
    val run = renderingMethod(cls, "run", emptyList(), "V", 10, 1, """
        iget-object v0, p0, $cls->dialog:Landroid/app/AlertDialog;
        invoke-virtual {v0}, Landroid/app/Dialog;->isShowing()Z
        move-result v1
        if-eqz v1, :done
        iget-object v0, p0, $cls->activity:$STREAM_BASE
        invoke-virtual {v0}, Landroid/app/Activity;->isFinishing()Z
        move-result v1
        if-nez v1, :done
        invoke-virtual {v0}, Landroid/app/Activity;->isDestroyed()Z
        move-result v1
        if-nez v1, :done
        iget-object v2, p0, $cls->anchor:Landroid/view/View;
        invoke-virtual {v2}, Landroid/view/View;->isAttachedToWindow()Z
        move-result v1
        if-eqz v1, :done
        iget-object v3, p0, $cls->body:Landroid/view/View;
        invoke-virtual {v3}, Landroid/view/View;->isAttachedToWindow()Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {v3}, Landroid/view/View;->hasWindowFocus()Z
        move-result v1
        if-eqz v1, :schedule
        new-instance v1, $STREAM_BUILDER
        invoke-direct {v1}, $STREAM_BUILDER-><init>()V
        invoke-virtual {v0, v2, v1}, $STREAM_BASE->yiPatchReadStream(Landroid/view/View;Ljava/lang/StringBuilder;)V
        invoke-virtual {v1}, $STREAM_BUILDER->toString()Ljava/lang/String;
        move-result-object v1
        const-string/jumbo v2, "\\n"
        invoke-virtual {v1, v2}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;
        move-result-object v1
        const/4 v4, 0x0
        array-length v5, v1
        :loop
        if-ge v4, v5, :schedule
        aget-object v2, v1, v4
        const-string/jumbo v6, ": "
        const/4 v7, 0x2
        invoke-virtual {v2, v6, v7}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;
        move-result-object v2
        array-length v6, v2
        if-ne v6, v7, :next
        const/4 v6, 0x0
        aget-object v6, v2, v6
        invoke-virtual {v3, v6}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
        move-result-object v6
        instance-of v7, v6, Landroid/widget/TextView;
        if-eqz v7, :next
        check-cast v6, Landroid/widget/TextView;
        const/4 v7, 0x1
        aget-object v2, v2, v7
        invoke-virtual {v6}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;
        move-result-object v7
        invoke-static {v7, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
        move-result v7
        if-nez v7, :next
        invoke-virtual {v6, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
        :next
        add-int/lit8 v4, v4, 0x1
        goto :loop
        :schedule
        const-wide/16 v4, 0x3e8
        invoke-virtual {v3, p0, v4, v5}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        :done
        nop
    """)
    val dismiss = renderingMethod(cls, "onDismiss", listOf("Landroid/content/DialogInterface;"), "V", 3, 1, """
        iget-object v0, p0, $cls->body:Landroid/view/View;
        invoke-virtual {v0, p0}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z
    """)
    val definition = ImmutableClassDef(cls, 0x11, "Ljava/lang/Object;",
        listOf("Ljava/lang/Runnable;", "Landroid/content/DialogInterface${'$'}OnDismissListener;"),
        null, emptySet(), fields, listOf(constructor, run, dismiss))
    val pool = DexPool(Opcodes.forApi(28))
    pool.internClass(definition)
    val store = MemoryDataStore()
    try {
        pool.writeTo(store)
        return ByteArrayInputStream(store.data)
    } finally {
        store.close()
    }
}
