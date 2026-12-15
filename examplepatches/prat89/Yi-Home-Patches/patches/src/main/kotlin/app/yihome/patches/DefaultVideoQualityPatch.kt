package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.ByteArrayInputStream
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val DQ_ADAPTER = "Lapp/yihome/extension/QualitySpinnerAdapter;"
private const val DQ_NS = "http://schemas.android.com/apk/res/android"
private const val DQ_SETTINGS = "Lcom/ants360/yicamera/account/activity/AppSettingActivity;"
private const val DQ_SWITCH = "Lcom/xiaoyi/base/view/zjSwitch;"
private const val DQ_LABEL = "Lcom/xiaoyi/base/view/LabelLayout;"
private const val DQ_BASE = "Lcom/xiaoyi/base/ui/BaseActivity;"
private const val DQ_PLAYER = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment;"
private const val DQ_CLICK = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment\$m;"
private const val DQ_RATE = "Lcom/ants360/yicamera/fragment/q;"
private const val DQ_CAMERA = "Lcom/xiaoyi/camera/sdk/AntsCamera;"
private const val DQ_DEVICE = "Lcom/ants360/yicamera/bean/DeviceInfo;"
private const val DQ_FRAME = "Lcom/tutk/IOTC/AVFrame;"
private const val DQ_PREF = "yi_home_patch_preferences"
private const val DQ_ENABLED = "default_video_quality_enabled"
private const val DQ_CAP = "default_video_quality_cap"
private const val DQ_ROW = "yi_home_patch_video_quality"
private const val DQ_DEFAULT = "yi_home_patch_default_quality"
private const val DQ_TOGGLE = "yi_home_patch_video_quality_switch"
private const val DQ_SPINNER = "yi_home_patch_video_quality_spinner"

val defaultVideoQualityPatch = patch(
    name = "Default video quality",
    description = "Automatically requests the highest available live video quality up to a preferred limit on supported direct camera connections.",
    default = false,
) {
    category("\u200BVideo & Playback")
    compatibleWith(homeUiCompatibility)
    dependsOn(videoQualitySelectionPatch)
    extendWith { qualitySpinnerExtension() }
    execute {
        installDefaultQualitySettings()
        installDefaultQualityPlayer()
        homeUiLog.info("[YI Default quality] Native settings and bounded direct-live quality selection")
    }
}

private fun installDefaultQualitySettings() {
    document("res/layout/activity_app_settings.xml").use { doc ->
        val group = (0 until doc.documentElement.childNodes.length).mapNotNull { doc.documentElement.childNodes.item(it) as? Element }
            .singleOrNull { it.tagName == "LinearLayout" && it.getElementsByTagName("com.xiaoyi.base.view.LabelLayout").length in 5..8 }
            ?: throw PatchException("[YI Default quality] Missing native settings group")
        val rows = (0 until group.childNodes.length).mapNotNull { group.childNodes.item(it) as? Element }
        fun row(id: String) = rows.single { it.getAttributeNS(DQ_NS, "id").substringAfterLast('/') == id }
        val decode = row("llDecode")
        fun clone(template: Element, title: String, tag: String): Element {
            val result = template.cloneNode(true) as Element
            result.removeAttributeNS(DQ_NS, "id")
            (0 until result.attributes.length).map { result.attributes.item(it) }.single { it.nodeName.substringAfter(':') == "layout_title" }.nodeValue = title
            result.setAttributeNS(DQ_NS, "android:tag", tag)
            result.setAttributeNS(DQ_NS, "android:visibility", "gone")
            return result
        }
        group.insertBefore(clone(row("llOptOutSplash"), "Video Quality", DQ_ROW), decode)
        group.insertBefore(clone(row("llNetWork"), "Default Video Quality", DQ_DEFAULT), decode)
    }
    val base = mutableClassDefBy(DQ_BASE)
    // Return 0 when disabled, otherwise a 1..3 maximum. No preference writes here.
    base.methods.add(renderingMethod(DQ_BASE, "yiPatchDefaultQualityCap", listOf("Landroid/content/Context;"), "I", 5, 9, """
        const/4 v0, 0x0
        if-eqz p0, :done
        const-string/jumbo v1, "$DQ_PREF"
        invoke-virtual {p0, v1, v0}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v1
        const-string/jumbo v2, "$DQ_ENABLED"
        invoke-interface {v1, v2, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
        move-result v2
        if-eqz v2, :done
        const-string/jumbo v2, "$DQ_CAP"
        const/4 v3, 0x2
        invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
        move-result v0
        const/4 v1, 0x1
        invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I
        move-result v0
        const/4 v1, 0x3
        invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I
        move-result v0
        :done
        nop
    """))
    val settings = mutableClassDefBy(DQ_SETTINGS)
    settings.methods.add(renderingMethod(DQ_SETTINGS, "yiPatchInitDefaultQuality", emptyList(), "V", 12, 1, """
        invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
        move-result-object v0
        invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
        move-result-object v0
        const-string/jumbo v1, "$DQ_ROW"
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
        move-result-object v1
        const-string/jumbo v2, "$DQ_DEFAULT"
        invoke-virtual {v0, v2}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
        move-result-object v2
        instance-of v0, v1, $DQ_LABEL
        if-eqz v0, :done
        instance-of v0, v2, $DQ_LABEL
        if-eqz v0, :done
        check-cast v1, $DQ_LABEL
        check-cast v2, $DQ_LABEL
        invoke-virtual {v1}, $DQ_LABEL->getIndicatorView()Landroid/view/View;
        move-result-object v3
        instance-of v0, v3, $DQ_SWITCH
        if-eqz v0, :done
        check-cast v3, $DQ_SWITCH
        const-string/jumbo v0, "$DQ_TOGGLE"
        invoke-virtual {v3, v0}, Landroid/view/View;->setTag(Ljava/lang/Object;)V
        invoke-static {p0}, $DQ_BASE->yiPatchDefaultQualityCap(Landroid/content/Context;)I
        move-result v4
        const/4 v5, 0x0
        if-eqz v4, :off
        const/4 v5, 0x1
        :off
        invoke-virtual {v3, v5}, $DQ_SWITCH->setChecked(Z)V
        invoke-virtual {v2}, $DQ_LABEL->getIndicatorView()Landroid/view/View;
        move-result-object v3
        if-eqz v3, :done
        invoke-virtual {v3}, Landroid/view/View;->getParent()Landroid/view/ViewParent;
        move-result-object v6
        instance-of v0, v6, Landroid/widget/LinearLayout;
        if-eqz v0, :done
        check-cast v6, Landroid/widget/LinearLayout;
        invoke-virtual {v6, v3}, Landroid/view/ViewGroup;->indexOfChild(Landroid/view/View;)I
        move-result v7
        # Use a local native theme so popup and selected text have correct contrast without Force Dark.
        invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v4
        invoke-virtual {v4}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v4
        iget v4, v4, Landroid/content/res/Configuration;->uiMode:I
        and-int/lit8 v4, v4, 0x30
        const/16 v0, 0x20
        if-ne v4, v0, :spinner_light
        sget v0, Landroid/R${'$'}style;->Theme_Material:I
        goto :spinner_theme
        :spinner_light
        sget v0, Landroid/R${'$'}style;->Theme_Material_Light:I
        :spinner_theme
        new-instance v4, Landroid/view/ContextThemeWrapper;
        invoke-direct {v4, p0, v0}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V
        new-instance v8, Landroid/widget/Spinner;
        const/4 v0, 0x1
        invoke-direct {v8, v4, v0}, Landroid/widget/Spinner;-><init>(Landroid/content/Context;I)V
        const-string/jumbo v0, "$DQ_SPINNER"
        invoke-virtual {v8, v0}, Landroid/view/View;->setTag(Ljava/lang/Object;)V
        const-string/jumbo v0, "Default Video Quality"
        invoke-virtual {v8, v0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V
        const-string/jumbo v0, "SD"
        const-string/jumbo v9, "FHD"
        const-string/jumbo v10, "4K"
        filled-new-array {v0, v9, v10}, [Ljava/lang/String;
        move-result-object v0
        new-instance v9, $DQ_ADAPTER
        sget v10, Lcom/ants360/yicamera/R${'$'}layout;->spinner_list_item:I
        invoke-direct {v9, v4, v10, v0}, $DQ_ADAPTER-><init>(Landroid/content/Context;I[Ljava/lang/Object;)V
        sget v10, Lcom/ants360/yicamera/R${'$'}layout;->spinner_list_item:I
        invoke-virtual {v9, v10}, Landroid/widget/ArrayAdapter;->setDropDownViewResource(I)V
        invoke-virtual {v8, v9}, Landroid/widget/Spinner;->setAdapter(Landroid/widget/SpinnerAdapter;)V
        invoke-virtual {p0, v8}, $DQ_SETTINGS->yiPatchStyleQualitySpinner(Landroid/widget/Spinner;)V
        const-string/jumbo v0, "$DQ_PREF"
        const/4 v9, 0x0
        invoke-virtual {p0, v0, v9}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        const-string/jumbo v9, "$DQ_CAP"
        const/4 v10, 0x2
        invoke-interface {v0, v9, v10}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
        move-result v0
        add-int/lit8 v0, v0, -0x1
        const/4 v9, 0x0
        invoke-static {v0, v9}, Ljava/lang/Math;->max(II)I
        move-result v0
        const/4 v9, 0x2
        invoke-static {v0, v9}, Ljava/lang/Math;->min(II)I
        move-result v0
        invoke-virtual {v8, v0}, Landroid/widget/AdapterView;->setSelection(I)V
        invoke-virtual {v6, v3}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V
        new-instance v0, Landroid/widget/LinearLayout${'$'}LayoutParams;
        # Match the anchor width to the popup width; both text centers are identical.
        invoke-virtual {v8}, Landroid/widget/Spinner;->getDropDownWidth()I
        move-result v9
        const/4 v10, -0x2
        invoke-direct {v0, v9, v10}, Landroid/widget/LinearLayout${'$'}LayoutParams;-><init>(II)V
        const/16 v10, 0x10
        iput v10, v0, Landroid/widget/LinearLayout${'$'}LayoutParams;->gravity:I
        invoke-virtual {v6, v8, v7, v0}, Landroid/view/ViewGroup;->addView(Landroid/view/View;ILandroid/view/ViewGroup${'$'}LayoutParams;)V
        # Material Spinner overlaps its anchor. Compensate using the measured height,
        # not an arbitrary vertical offset; preserve the native wrap-content row.
        const/high16 v10, 0x40000000
        or-int/2addr v9, v10
        const/4 v10, 0x0
        invoke-virtual {v8, v9, v10}, Landroid/view/View;->measure(II)V
        invoke-virtual {v8}, Landroid/view/View;->getMeasuredHeight()I
        move-result v9
        invoke-virtual {v8, v9}, Landroid/widget/Spinner;->setDropDownVerticalOffset(I)V
        const/4 v0, 0x0
        invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V
        if-nez v5, :visibility
        const/16 v0, 0x8
        :visibility
        invoke-virtual {v2, v0}, Landroid/view/View;->setVisibility(I)V
        :done
        nop
    """))
    // Reuse the APK's centered spinner_list_item; local styling only, no resource IDs added.
    settings.methods.add(renderingMethod(DQ_SETTINGS, "yiPatchStyleQualitySpinner", listOf("Landroid/widget/Spinner;"), "V", 10, 1, """
        invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v0
        iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
        and-int/lit8 v0, v0, 0x30
        const/16 v1, 0x20
        const v2, 0xff888888
        const v3, 0xfffafafa
        if-ne v0, v1, :colors
        const v2, 0xffb5b5b5
        const v3, 0xff242424
        :colors
        sget v0, Lcom/ants360/yicamera/R${'$'}drawable;->mtrl_ic_arrow_drop_down:I
        invoke-virtual {p0, v0}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;
        move-result-object v0
        invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;
        move-result-object v0
        filled-new-array {v0}, [Landroid/graphics/drawable/Drawable;
        move-result-object v0
        new-instance v1, Landroid/graphics/drawable/LayerDrawable;
        invoke-direct {v1, v0}, Landroid/graphics/drawable/LayerDrawable;-><init>([Landroid/graphics/drawable/Drawable;)V
        const/4 v4, 0x0
        const v5, 0x800015
        invoke-virtual {v1, v4, v5}, Landroid/graphics/drawable/LayerDrawable;->setLayerGravity(II)V
        const/high16 v6, 0x41800000
        invoke-static {v6}, Lcom/ants360/yicamera/util/f2;->c(F)I
        move-result v6
        invoke-virtual {v1, v4, v6}, Landroid/graphics/drawable/LayerDrawable;->setLayerWidth(II)V
        invoke-virtual {v1, v4, v6}, Landroid/graphics/drawable/LayerDrawable;->setLayerHeight(II)V
        const/4 v0, 0x0
        invoke-virtual {p1, v0}, Landroid/view/View;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V
        invoke-virtual {p1, v1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V
        # The vector uses a framework white fill. Apply the explicit color filter
        # to the attached layer, which takes precedence over inherited vector tint.
        invoke-virtual {p1}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;
        move-result-object v0
        sget-object v1, Landroid/graphics/PorterDuff${'$'}Mode;->SRC_IN:Landroid/graphics/PorterDuff${'$'}Mode;
        invoke-virtual {v0, v2, v1}, Landroid/graphics/drawable/Drawable;->setColorFilter(ILandroid/graphics/PorterDuff${'$'}Mode;)V
        # The closed item and the list use the same centered item layout.
        # Keep the arrow in the end-aligned background layer; no asymmetric padding.
        const/16 v5, 0x11
        invoke-virtual {p1, v5}, Landroid/widget/Spinner;->setGravity(I)V
        invoke-virtual {p1, v4, v4, v4, v4}, Landroid/view/View;->setPaddingRelative(IIII)V
        new-instance v0, Landroid/graphics/drawable/GradientDrawable;
        invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V
        invoke-virtual {v0, v3}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V
        const/high16 v6, 0x41400000
        invoke-static {v6}, Lcom/ants360/yicamera/util/f2;->c(F)I
        move-result v6
        int-to-float v6, v6
        invoke-virtual {v0, v6}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V
        invoke-virtual {p1, v0}, Landroid/widget/Spinner;->setPopupBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V
        const/high16 v6, 0x42900000
        invoke-static {v6}, Lcom/ants360/yicamera/util/f2;->c(F)I
        move-result v6
        invoke-virtual {p1, v6}, Landroid/widget/Spinner;->setDropDownWidth(I)V
        sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v1, 0x1d
        if-lt v0, v1, :done
        invoke-virtual {p1, v4}, Landroid/view/View;->setForceDarkAllowed(Z)V
        :done
        nop
    """))
    // Save the native Spinner selection when leaving settings; no new listener class.
    if (settings.methods.any { it.name == "onPause" && it.parameterTypes.isEmpty() }) throw PatchException("[YI Default quality] App Settings pause changed")
    settings.methods.add(renderingMethod(DQ_SETTINGS, "onPause", emptyList(), "V", 5, 4, """
        invoke-super {p0}, Lcom/xiaoyi/base/ui/SimpleBarRootActivity;->onPause()V
        invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
        move-result-object v0
        invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
        move-result-object v0
        const-string/jumbo v1, "$DQ_SPINNER"
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
        move-result-object v0
        instance-of v1, v0, Landroid/widget/Spinner;
        if-eqz v1, :done
        check-cast v0, Landroid/widget/Spinner;
        invoke-virtual {v0}, Landroid/widget/AdapterView;->getSelectedItemPosition()I
        move-result v2
        if-ltz v2, :done
        const/4 v1, 0x2
        if-gt v2, v1, :done
        add-int/lit8 v2, v2, 0x1
        const-string/jumbo v0, "$DQ_PREF"
        const/4 v1, 0x0
        invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
        move-result-object v0
        const-string/jumbo v1, "$DQ_CAP"
        invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences${'$'}Editor;
        move-result-object v0
        invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
        :done
        nop
    """))
    val owner = mutableClassDefBy(DQ_SWITCH)
    owner.methods.add(renderingMethod(DQ_SWITCH, "yiPatchToggleDefaultQuality", emptyList(), "V", 5, 1, """
        const-string/jumbo v0, "$DQ_TOGGLE"
        invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;
        move-result-object v1
        invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :done
        invoke-virtual {p0}, $DQ_SWITCH->c()Z
        move-result v3
        invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v0
        const-string/jumbo v1, "$DQ_PREF"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
        move-result-object v0
        const-string/jumbo v1, "$DQ_ENABLED"
        invoke-interface {v0, v1, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
        move-result-object v0
        invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
        invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;
        move-result-object v0
        const-string/jumbo v1, "$DQ_DEFAULT"
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
        move-result-object v0
        if-eqz v0, :done
        if-nez v3, :show
        const/16 v2, 0x8
        :show
        invoke-virtual {v0, v2}, Landroid/view/View;->setVisibility(I)V
        :done
        nop
    """))
    val touch = owner.methods.single { it.name == "onTouchEvent" && it.parameterTypes.joinToString("") == "Landroid/view/MotionEvent;" && it.returnType == "Z" }
    val sites = touch.implementation!!.instructions.withIndex().filter { (_, i) ->
        val r = (i as? ReferenceInstruction)?.reference as? MethodReference
        i.opcode == Opcode.INVOKE_VIRTUAL && r?.definingClass == DQ_SWITCH && r.name == "setChecked" && r.parameterTypes.joinToString("") == "Z" && r.returnType == "V"
    }
    if (sites.size != 1 || touch.implementation!!.registerCount != 3 || touch.implementation!!.instructions.size !in 17..20) throw PatchException("[YI Default quality] Switch changed")
    touch.addInstructions(sites.single().index + 1, "invoke-virtual {p0}, $DQ_SWITCH->yiPatchToggleDefaultQuality()V")
    val create = settings.methods.single { it.name == "onCreate" && it.parameterTypes.joinToString("") == "Landroid/os/Bundle;" && it.returnType == "V" }
    val init = create.implementation!!.instructions.withIndex().filter { (_, i) ->
        val r = (i as? ReferenceInstruction)?.reference as? MethodReference
        i.opcode == Opcode.INVOKE_DIRECT && r?.definingClass == DQ_SETTINGS && r.name == "initView" && r.parameterTypes.isEmpty() && r.returnType == "V"
    }
    if (init.size != 1 || create.implementation!!.registerCount != 2 || create.implementation!!.instructions.size !in 19..22) throw PatchException("[YI Default quality] Settings init changed")
    create.addInstructions(init.single().index + 1, "invoke-virtual {p0}, $DQ_SETTINGS->yiPatchInitDefaultQuality()V")
}

private fun installDefaultQualityPlayer() {
    val player = mutableClassDefBy(DQ_PLAYER)
    // State: 0 not started; 1/2/3 last requested rank; -1 finished/manual.
    player.fields.add(renderingField(DQ_PLAYER, "yiPatchDefaultQualityState", "I", 2))
    player.fields.add(renderingField(DQ_PLAYER, "yiPatchDefaultQualityDeadline", "J", 2))
    player.fields.add(renderingField(DQ_PLAYER, "yiPatchDefaultQualityDispatch", "Z", 2))
    player.methods.add(renderingMethod(DQ_PLAYER, "yiPatchDefaultQualityManual", emptyList(), "V", 2, 1, """
        iget-boolean v0, p0, $DQ_PLAYER->yiPatchDefaultQualityDispatch:Z
        if-nez v0, :done
        const/4 v0, -0x1
        iput v0, p0, $DQ_PLAYER->yiPatchDefaultQualityState:I
        :done
        nop
    """))
    val click = mutableClassDefBy(DQ_CLICK).methods.single { it.name == "onClick" && it.parameterTypes.joinToString("") == "Landroid/view/View;" && it.returnType == "V" }
    if (click.implementation!!.registerCount != 7) throw PatchException("[YI Default quality] Native quality click changed")
    // v0 is a scratch local at the start of stock onClick. The original listener only handles quality selections.
    click.addInstructions(0, """
        iget-object v0, p0, $DQ_CLICK->h:$DQ_PLAYER
        invoke-virtual {v0}, $DQ_PLAYER->yiPatchDefaultQualityManual()V
    """.trimIndent())
    // Reset only on a newly created player view; never on PiP or normal resume.
    val created = player.methods.single { it.name == "onViewCreated" && it.parameterTypes.joinToString("") == "Landroid/view/View;Landroid/os/Bundle;" && it.returnType == "V" }
    if (created.implementation!!.registerCount != 10) throw PatchException("[YI Default quality] Player view changed")
    created.addInstructions(0, """
        const/4 v0, 0x0
        iput v0, p0, $DQ_PLAYER->yiPatchDefaultQualityState:I
        iput-boolean v0, p0, $DQ_PLAYER->yiPatchDefaultQualityDispatch:Z
    """.trimIndent())
    // Use the existing rate-update Runnable already dispatched on UI thread by stock onDataRateChanged.
    // First video-info callback can start the same tick early; rate updates retain bounded fallback. No timers or worker threads.
    player.methods.add(renderingMethod(DQ_PLAYER, "yiPatchDefaultQualityTick", emptyList(), "V", 12, 1, """
        iget v0, p0, $DQ_PLAYER->yiPatchDefaultQualityState:I
        if-ltz v0, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isResumed()Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v1
        if-eqz v1, :done
        invoke-virtual {v1}, Landroid/app/Activity;->hasWindowFocus()Z
        move-result v2
        if-eqz v2, :done
        iget-object v2, p0, $DQ_PLAYER->t1:Landroid/widget/PopupWindow;
        if-eqz v2, :no_popup
        invoke-virtual {v2}, Landroid/widget/PopupWindow;->isShowing()Z
        move-result v2
        if-nez v2, :done
        :no_popup
        invoke-static {v1}, $DQ_BASE->yiPatchDefaultQualityCap(Landroid/content/Context;)I
        move-result v1
        if-eqz v1, :finish
        iget-object v2, p0, $DQ_PLAYER->w:$DQ_CAMERA
        if-eqz v2, :done
        invoke-virtual {v2}, $DQ_CAMERA->isConnected()Z
        move-result v3
        if-eqz v3, :done
        const/4 v3, 0x0
        invoke-virtual {p0, v3}, $DQ_PLAYER->yiPatchDirectLiveQuality(Z)Z
        move-result v3
        if-eqz v3, :done
        if-nez v0, :processed_frame
        iget-object v2, p0, $DQ_PLAYER->O0:$DQ_FRAME
        goto :frame_ready
        :processed_frame
        iget-object v2, p0, $DQ_PLAYER->v:Lcom/xiaoyi/camera/sdk/AntsVideoPlayer3;
        if-eqz v2, :done
        invoke-virtual {v2}, Lcom/xiaoyi/camera/sdk/AntsVideoPlayer3;->getLastAvframe()$DQ_FRAME
        move-result-object v2
        :frame_ready
        if-eqz v2, :done
        invoke-virtual {v2}, $DQ_FRAME->isLive()Z
        move-result v3
        if-eqz v3, :finish
        invoke-virtual {v2}, $DQ_FRAME->getVideoWidth()I
        move-result v3
        invoke-virtual {v2}, $DQ_FRAME->getVideoHeight()I
        move-result v4
        if-lez v3, :done
        if-lez v4, :done
        # Compare long edge (landscape/portrait) to the target. Intermediate resolutions stay distinct.
        invoke-static {v3, v4}, Ljava/lang/Math;->max(II)I
        move-result v3
        invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
        move-result-wide v5
        if-eqz v0, :first
        # Give stock camera command time to settle before descending.
        iget-wide v7, p0, $DQ_PLAYER->yiPatchDefaultQualityDeadline:J
        cmp-long v9, v5, v7
        if-ltz v9, :done
        add-int/lit8 v1, v0, -0x1
        # The requested rank may have succeeded; use delivered frame dimensions, not menu text.
        const/4 v2, 0x3
        if-ne v0, v2, :test_fhd
        const/16 v2, 0xf00
        if-ge v3, v2, :finish
        goto :select
        :test_fhd
        const/4 v2, 0x2
        if-ne v0, v2, :finish
        const/16 v2, 0x780
        if-lt v3, v2, :select
        if-eq v3, v2, :finish
        # Higher intermediate resolutions can be valid only under a 4K cap.
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getContext()Landroid/content/Context;
        move-result-object v2
        invoke-static {v2}, $DQ_BASE->yiPatchDefaultQualityCap(Landroid/content/Context;)I
        move-result v2
        const/4 v4, 0x3
        if-ne v2, v4, :select
        goto :finish
        :first
        iget-object v2, p0, $DQ_PLAYER->z:$DQ_DEVICE
        if-eqz v2, :done
        const/4 v4, 0x3
        if-ne v1, v4, :select
        invoke-virtual {v2}, $DQ_DEVICE->isSupportReal4k()Z
        move-result v4
        if-nez v4, :select
        invoke-virtual {v2}, $DQ_DEVICE->isPhone()Z
        move-result v4
        if-nez v4, :select
        const/4 v1, 0x2
        :select
        if-lez v1, :finish
        # Stock high option can represent 2K/2.5K/3K: it is valid under a 4K cap, not under FHD.
        const/4 v2, 0x3
        if-ne v1, v2, :high
        const/16 v2, 0xf00
        if-ge v3, v2, :finish
        iget-object v4, p0, $DQ_PLAYER->r1:Landroid/widget/TextView;
        goto :dispatch
        :high
        iget v2, p0, $DQ_PLAYER->O1:I
        const/4 v4, 0x2
        if-gt v2, v4, :finish
        if-ltz v2, :finish
        const/4 v2, 0x2
        if-ne v1, v2, :sd
        iget-object v2, p0, $DQ_PLAYER->z:$DQ_DEVICE
        if-eqz v2, :done
        invoke-virtual {v2}, $DQ_DEVICE->isSupportTranscode3k()Z
        move-result v4
        if-nez v4, :intermediate
        invoke-virtual {v2}, $DQ_DEVICE->show2K5Support()Z
        move-result v4
        if-nez v4, :intermediate
        invoke-virtual {v2}, $DQ_DEVICE->show2KSupport()Z
        move-result v4
        if-nez v4, :intermediate
        const/16 v2, 0x780
        if-ne v3, v2, :high_button
        if-eqz v0, :finish
        goto :high_button
        :intermediate
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getContext()Landroid/content/Context;
        move-result-object v2
        invoke-static {v2}, $DQ_BASE->yiPatchDefaultQualityCap(Landroid/content/Context;)I
        move-result v2
        const/4 v4, 0x3
        if-ne v2, v4, :sd
        # Stock high label can be above FHD but below the 4K limit. Do not re-request an already delivered intermediate stream.
        const/16 v2, 0x780
        if-gt v3, v2, :intermediate_upper
        goto :high_button
        :intermediate_upper
        const/16 v2, 0xf00
        if-ge v3, v2, :high_button
        if-eqz v0, :finish
        :high_button
        iget-object v4, p0, $DQ_PLAYER->q1:Landroid/widget/TextView;
        goto :dispatch
        :sd
        const/4 v1, 0x1
        const/16 v2, 0x3c0
        if-gt v3, v2, :sd_button
        if-eqz v0, :finish
        :sd_button
        iget-object v4, p0, $DQ_PLAYER->p1:Landroid/widget/TextView;
        :dispatch
        if-eqz v4, :not_ready
        invoke-virtual {v4}, Landroid/view/View;->isEnabled()Z
        move-result v2
        if-eqz v2, :not_ready
        iget-object v2, p0, $DQ_PLAYER->W3:Landroid/view/View${'$'}OnClickListener;
        if-eqz v2, :not_ready
        iput v1, p0, $DQ_PLAYER->yiPatchDefaultQualityState:I
        const-wide/16 v7, 0x1388
        add-long/2addr v5, v7
        iput-wide v5, p0, $DQ_PLAYER->yiPatchDefaultQualityDeadline:J
        const/4 v0, 0x1
        iput-boolean v0, p0, $DQ_PLAYER->yiPatchDefaultQualityDispatch:Z
        invoke-interface {v2, v4}, Landroid/view/View${'$'}OnClickListener;->onClick(Landroid/view/View;)V
        const/4 v0, 0x0
        iput-boolean v0, p0, $DQ_PLAYER->yiPatchDefaultQualityDispatch:Z
        goto :done
        :not_ready
        if-eqz v0, :done
        :finish
        const/4 v0, -0x1
        iput v0, p0, $DQ_PLAYER->yiPatchDefaultQualityState:I
        :done
        nop
    """.lines().filterNot { it.trimStart().startsWith("#") }.joinToString("\n")))
    player.methods.add(renderingMethod(DQ_PLAYER, "yiPatchDefaultQualityFirstFrame", emptyList(), "V", 3, 1, """
        iget v0, p0, $DQ_PLAYER->yiPatchDefaultQualityState:I
        if-nez v0, :done
        invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;
        move-result-object v0
        invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;
        move-result-object v1
        if-ne v0, v1, :done
        invoke-virtual {p0}, $DQ_PLAYER->yiPatchDefaultQualityTick()V
        :done
        nop
    """))
    val firstFrame = player.methods.single { it.name == "receiveVideoInfoChanged" && it.parameterTypes.joinToString("") == DQ_FRAME && it.returnType == "V" }
    val frameIns = firstFrame.implementation!!.instructions.toList()
    val exits = frameIns.indices.filter { frameIns[it].opcode == Opcode.RETURN_VOID }
    if (firstFrame.implementation!!.registerCount != 8 || exits.size != 1 || exits.single() != frameIns.lastIndex)
        throw PatchException("[YI Default quality] Native video info callback changed")
    firstFrame.addInstructions(exits.single(), "invoke-virtual {p0}, $DQ_PLAYER->yiPatchDefaultQualityFirstFrame()V")
    // Stock Runnable.run is public final (ACC_PUBLIC | ACC_FINAL).
    val rate = resolveUi(DQ_RATE, "run", 4, 0x11)
    val ins = rate.implementation!!.instructions
    val site = ins.withIndex().singleOrNull { (_, i) ->
        val r = (i as? ReferenceInstruction)?.reference as? MethodReference
        i.opcode == Opcode.INVOKE_STATIC && r?.definingClass == DQ_PLAYER && r.name == "T2" && r.parameterTypes.joinToString("") == "${DQ_PLAYER}II" && r.returnType == "V"
    } ?: throw PatchException("[YI Default quality] Native rate runnable changed")
    rate.addInstructions(site.index + 1, """
        iget-object v0, p0, $DQ_RATE->h:$DQ_PLAYER
        invoke-virtual {v0}, $DQ_PLAYER->yiPatchDefaultQualityTick()V
    """.trimIndent())
}

// Preserve the native centered item layout. Apply actual configuration colors to
// every created/recycled item (including the popup), independent of inherited theme.
private fun qualitySpinnerExtension(): ByteArrayInputStream {
    val cls = DQ_ADAPTER
    val parent = "Landroid/widget/ArrayAdapter;"
    val ctorArgs = listOf("Landroid/content/Context;", "I", "[Ljava/lang/Object;")
    val constructor = renderingMethod(cls, "<init>", ctorArgs, "V", 4, 0x10001, """
        invoke-direct {p0, p1, p2, p3}, $parent-><init>(Landroid/content/Context;I[Ljava/lang/Object;)V
    """)
    val color = renderingMethod(cls, "applyItemColor", listOf("Landroid/view/View;"), "V", 5, 2, """
        instance-of v0, p1, Landroid/widget/TextView;
        if-eqz v0, :done
        check-cast p1, Landroid/widget/TextView;
        invoke-virtual {p0}, $parent->getContext()Landroid/content/Context;
        move-result-object v0
        invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v0
        iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
        and-int/lit8 v0, v0, 0x30
        const/16 v1, 0x20
        const v2, 0xff222222
        if-ne v0, v1, :color
        const v2, 0xffeeeeee
        :color
        sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v1, 0x1d
        if-lt v0, v1, :apply
        const/4 v0, 0x0
        invoke-virtual {p1, v0}, Landroid/view/View;->setForceDarkAllowed(Z)V
        :apply
        invoke-virtual {p1, v2}, Landroid/widget/TextView;->setTextColor(I)V
        :done
        nop
    """)
    val args = listOf("I", "Landroid/view/View;", "Landroid/view/ViewGroup;")
    val items = listOf("getView", "getDropDownView").map { name ->
        // Object return requires RETURN_OBJECT, not renderingMethod's primitive return.
        val method = MutableMethod(ImmutableMethod(cls, name,
            args.map { ImmutableMethodParameter(it, emptySet(), null) }, "Landroid/view/View;", 1,
            emptySet(), emptySet(), ImmutableMethodImplementation(5,
                listOf(ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0)), emptyList(), emptyList())))
        method.addInstructionsWithLabels(0, """
            invoke-super {p0, p1, p2, p3}, $parent->$name(ILandroid/view/View;Landroid/view/ViewGroup;)Landroid/view/View;
            move-result-object v0
            invoke-direct {p0, v0}, $cls->applyItemColor(Landroid/view/View;)V
        """.trimIndent())
        method
    }
    val definition = ImmutableClassDef(cls, 0x11, parent, emptyList(), null, emptySet(),
        emptyList(), listOf(constructor, color) + items)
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
