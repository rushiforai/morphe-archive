package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MAIN = "Lcom/ants360/yicamera/activity/MainActivity;"
private const val BASE = "Lcom/xiaoyi/base/ui/BaseActivity;"
private const val ROW = "Lcom/xiaoyi/base/view/LabelLayout;"
private const val ACCOUNT_ITEM = "Lcom/ants360/yicamera/account/view/TabItemView;"
private const val CARD = "Lcom/ants360/yicamera/account/shadowlayout/ShadowLayout;"
private const val SEEK = "Lcom/xiaoyi/cloud/newCloud/fragment/AlertCloudSeekbarFragment;"
private const val CAMERA_SETTINGS = "Lcom/ants360/yicamera/fragment/CameraSettingFragment;"
private const val IDS = "Lcom/ants360/yicamera/R${'$'}id;"
private const val CLOUD_IDS = "Lcom/xiaoyi/cloud/R${'$'}id;"
private const val MODE_FIELD = "yiPatchCreatedNightMode"
private const val MODE_KEY = "yi_patch_main_created_night_mode"

// v0 contains a Context or View as specified by the caller. Only night mode is modified.
private fun nightCheck(context: Boolean = false) = """
    invoke-virtual {v0}, ${if (context) "Landroid/content/Context;" else "Landroid/view/View;"}->getResources()Landroid/content/res/Resources;
    move-result-object v0
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
    move-result-object v0
    iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
    and-int/lit8 v0, v0, 0x30
    const/16 v1, 0x20
    if-ne v0, v1, :done
    sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
    const/16 v1, 0x1d
    if-lt v0, v1, :done
""".trimIndent()

internal fun installDarkLifecycleAndPolish() {
    fun find(owner: String, name: String, args: String, ret: String = "V") = mutableClassDefBy(owner).methods.singleOrNull {
        it.name == name && it.parameterTypes.joinToString("") == args && it.returnType == ret
    } ?: throw PatchException("[YI Dark] Missing $owner->$name($args)$ret")
    fun afterCall(owner: String, name: String, args: String, targetOwner: String, target: String, injection: String) {
        val method = find(owner, name, args)
        val sites = method.implementation!!.instructions.withIndex().filter { (_, ins) ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == targetOwner && ref.name == target
        }
        if (sites.size != 1) throw PatchException("[YI Dark] Unexpected $owner->$name call to $target")
        method.addInstructions(sites.single().index + 1, injection)
    }
    fun atEnd(owner: String, name: String, args: String, injection: String) {
        val method = find(owner, name, args)
        val ins = method.implementation!!.instructions
        if (ins.last().opcode != Opcode.RETURN_VOID || ins.count { it.opcode == Opcode.RETURN_VOID } != 1)
            throw PatchException("[YI Dark] Unexpected end: $owner->$name")
        method.addInstructions(ins.lastIndex, injection)
    }

    // MainActivity already removes restored tab fragments and builds fresh ones. On a
    // uiMode transition, avoid restoring that stale fragment tree in the first place.
    // Preserve the stock checked tab/time, activity state, user account, and other registry providers.
    val main = mutableClassDefBy(MAIN)
    main.fields.add(renderingField(MAIN, MODE_FIELD, "I", 2))
    main.methods.add(renderingMethod(MAIN, "yiPatchPrepareMainTheme", listOf("Landroid/os/Bundle;"), "V", 6, 1, """
        invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;
        move-result-object v0
        invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;
        move-result-object v0
        iget v0, v0, Landroid/content/res/Configuration;->uiMode:I
        and-int/lit8 v0, v0, 0x30
        iput v0, p0, $MAIN->$MODE_FIELD:I
        if-eqz p1, :done
        const-string/jumbo v1, "$MODE_KEY"
        invoke-virtual {p1, v1}, Landroid/os/BaseBundle;->containsKey(Ljava/lang/String;)Z
        move-result v2
        if-eqz v2, :done
        invoke-virtual {p1, v1}, Landroid/os/BaseBundle;->getInt(Ljava/lang/String;)I
        move-result v2
        if-eq v0, v2, :done
        const-string/jumbo v1, "android:support:fragments"
        invoke-virtual {p1, v1}, Landroid/os/Bundle;->remove(Ljava/lang/String;)V
        const-string/jumbo v2, "androidx.lifecycle.BundlableSavedStateRegistry.key"
        invoke-virtual {p1, v2}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;
        move-result-object v3
        if-eqz v3, :done
        invoke-virtual {v3, v1}, Landroid/os/Bundle;->remove(Ljava/lang/String;)V
        :done
        nop
    """))
    main.methods.add(renderingMethod(MAIN, "yiPatchSaveMainTheme", listOf("Landroid/os/Bundle;"), "V", 4, 1, """
        if-eqz p1, :done
        iget v0, p0, $MAIN->$MODE_FIELD:I
        const-string/jumbo v1, "$MODE_KEY"
        invoke-virtual {p1, v1, v0}, Landroid/os/BaseBundle;->putInt(Ljava/lang/String;I)V
        :done
        nop
    """))
    find(MAIN, "onCreate", "Landroid/os/Bundle;").addInstructions(0, "invoke-virtual {p0, p1}, $MAIN->yiPatchPrepareMainTheme(Landroid/os/Bundle;)V")
    afterCall(MAIN, "onSaveInstanceState", "Landroid/os/Bundle;", BASE, "onSaveInstanceState",
        "invoke-virtual {p0, p1}, $MAIN->yiPatchSaveMainTheme(Landroid/os/Bundle;)V")

    // The v0.1.21 trace shows an empty MainActivity after uiMode recreation:
    // H=-1, RadioGroup checkedId=-1, S.isChecked=true, L=null, rlMainContent empty.
    // Restore the missing logical selection through the stock RadioGroup listener.
    // Do not detach fragments, open another tab, or force a new Activity.
    main.methods.add(renderingMethod(MAIN, "yiPatchRestoreAccountSelection", emptyList(), "V", 5, 1, """
        iget v0, p0, $MAIN->H:I
        const/4 v1, -0x1
        if-ne v0, v1, :done
        iget-object v0, p0, $MAIN->L:Lcom/ants360/yicamera/account/UserProfileFragment;
        if-nez v0, :done
        iget-object v2, p0, $MAIN->O:Landroid/widget/RadioGroup;
        if-eqz v2, :done
        invoke-virtual {v2}, Landroid/widget/RadioGroup;->getCheckedRadioButtonId()I
        move-result v0
        if-ne v0, v1, :done
        iget-object v0, p0, $MAIN->S:Landroid/widget/RadioButton;
        if-eqz v0, :done
        invoke-virtual {v0}, Landroid/widget/CompoundButton;->isChecked()Z
        move-result v0
        if-eqz v0, :done
        invoke-virtual {p0}, Landroidx/fragment/app/FragmentActivity;->getSupportFragmentManager()Landroidx/fragment/app/FragmentManager;
        move-result-object v0
        invoke-virtual {v0}, Landroidx/fragment/app/FragmentManager;->U0()Z
        move-result v0
        if-nez v0, :done
        sget v0, $IDS->rlMainContent:I
        invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;
        move-result-object v0
        instance-of v1, v0, Landroid/view/ViewGroup;
        if-eqz v1, :done
        check-cast v0, Landroid/view/ViewGroup;
        invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I
        move-result v0
        if-nez v0, :done
        sget v0, $IDS->rbMyTab:I
        invoke-virtual {v2, v0}, Landroid/widget/RadioGroup;->check(I)V
        :done
        nop
    """))
    if (main.methods.any { it.name == "onPostResume" })
        throw PatchException("[YI Dark] Unexpected MainActivity.onPostResume override")
    main.methods.add(renderingMethod(MAIN, "onPostResume", emptyList(), "V", 1, 4, """
        invoke-super {p0}, Lcom/xiaoyi/base/BaseMainActivity;->onPostResume()V
        invoke-virtual {p0}, $MAIN->yiPatchRestoreAccountSelection()V
    """))

    // Explicit system icon appearance, preserving native edge-to-edge and background colors.
    mutableClassDefBy(BASE).methods.add(renderingMethod(BASE, "yiPatchNightBars", listOf("Landroid/app/Activity;"), "V", 6, 9, """
        if-eqz p0, :done
        move-object v0, p0
        ${nightCheck(true)}
        invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
        move-result-object v2
        if-eqz v2, :done
        invoke-virtual {v2}, Landroid/view/Window;->getDecorView()Landroid/view/View;
        move-result-object v3
        if-eqz v3, :done
        invoke-virtual {v3}, Landroid/view/View;->getSystemUiVisibility()I
        move-result v0
        const v1, -0x2011
        and-int/2addr v0, v1
        invoke-virtual {v3, v0}, Landroid/view/View;->setSystemUiVisibility(I)V
        sget v0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v1, 0x1e
        if-lt v0, v1, :done
        invoke-virtual {v2}, Landroid/view/Window;->getInsetsController()Landroid/view/WindowInsetsController;
        move-result-object v2
        if-eqz v2, :done
        const/4 v0, 0x0
        const/16 v1, 0x18
        invoke-interface {v2, v0, v1}, Landroid/view/WindowInsetsController;->setSystemBarsAppearance(II)V
        :done
        nop
    """))
    afterCall(BASE, "onResume", "", BASE, "showOrHideChatRobot", "invoke-static {p0}, $BASE->yiPatchNightBars(Landroid/app/Activity;)V")
    afterCall("Lmq/t${'$'}a;", "t", "Landroid/app/Activity;Z", "Lmq/t${'$'}a;", "s", "invoke-static {p1}, $BASE->yiPatchNightBars(Landroid/app/Activity;)V")
    afterCall("Lcom/ants360/yicamera/util/f2;", "s", "Landroid/app/Activity;Z", "Lcom/ants360/yicamera/util/f2;", "r", "invoke-static {p0}, $BASE->yiPatchNightBars(Landroid/app/Activity;)V")

    // The stock LabelLayout is used across camera settings and other pages, too.
    afterCall(ROW, "<init>", "Landroid/content/Context;Landroid/util/AttributeSet;I", "Landroid/content/res/TypedArray;", "recycle",
        "invoke-virtual/range {p0 .. p0}, $ROW->yiPatchNightSettingsRow()V")

    // Account row icons: retain the stock alpha mask, recolor monochrome assets
    // to the original YI accent (green100), and retain the contrast of the
    // multicolor assets. Blue-channel interpolation maps the stock navy
    // (B=108) to #00BAAD and the white internal glyphs (B=255) to #1B1B1B.
    // Build the ColorMatrix directly in the existing row helper; no extra hook.
    val accountMatrix = floatArrayOf(
        0f, 0f, 27f / 147f, 0f, -108f * 27f / 147f,
        0f, 0f, -159f / 147f, 0f, 186f + 108f * 159f / 147f,
        0f, 0f, -146f / 147f, 0f, 173f + 108f * 146f / 147f,
        0f, 0f, 0f, 1f, 0f,
    )
    val accountMatrixCode = accountMatrix.withIndex().filter { it.value != 0f }.joinToString("\n") { (i, value) ->
        "const/16 v1, $i\nconst v2, 0x${value.toRawBits().toUInt().toString(16)}\naput v2, v3, v1"
    }
    mutableClassDefBy(ACCOUNT_ITEM).methods.add(renderingMethod(ACCOUNT_ITEM, "yiPatchNightAccountRow", emptyList(), "V", 5, 1, """
        move-object v0, p0
        ${nightCheck()}
        const/4 v2, 0x0
        iget-object v0, p0, $ACCOUNT_ITEM->j:Landroid/widget/ImageView;
        if-eqz v0, :arrow
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        # TabItemView.h selects the original resource in its stock icon array.
        # These five entries have opaque light details, not just alpha cutouts.
        iget v1, p0, $ACCOUNT_ITEM->h:I
        const/16 v3, 0x10
        if-eq v1, v3, :multi_color
        const/16 v3, 0x11
        if-eq v1, v3, :multi_color
        const/16 v3, 0x13
        if-eq v1, v3, :multi_color
        const/16 v3, 0x14
        if-eq v1, v3, :multi_color
        const/16 v3, 0x15
        if-eq v1, v3, :multi_color
        const v1, 0xff00baad
        invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setColorFilter(I)V
        goto :arrow
        :multi_color
        const/16 v1, 0x14
        new-array v3, v1, [F
        $accountMatrixCode
        new-instance v1, Landroid/graphics/ColorMatrixColorFilter;
        invoke-direct {v1, v3}, Landroid/graphics/ColorMatrixColorFilter;-><init>([F)V
        invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setColorFilter(Landroid/graphics/ColorFilter;)V
        :arrow
        const/4 v2, 0x0
        sget v1, $IDS->iv_right_arrow:I
        invoke-virtual {p0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v0
        instance-of v1, v0, Landroid/widget/ImageView;
        if-eqz v1, :text
        check-cast v0, Landroid/widget/ImageView;
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v1, 0xffa0a0a0
        invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setColorFilter(I)V
        :text
        iget-object v0, p0, $ACCOUNT_ITEM->l:Landroid/widget/TextView;
        if-eqz v0, :done
        invoke-virtual {v0, v2}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v1, 0xffeeeeee
        invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V
        :done
        nop
    """))
    atEnd(ACCOUNT_ITEM, "a", "Landroid/content/Context;", "invoke-virtual {p0}, $ACCOUNT_ITEM->yiPatchNightAccountRow()V")
    // Account cards: retain native ShadowLayout rounding, padding and click targets.
    mutableClassDefBy(CARD).methods.add(renderingMethod(CARD, "yiPatchNightCard", emptyList(), "V", 4, 1, """
        move-object v0, p0
        ${nightCheck()}
        const v0, 0xff1b1b1b
        invoke-virtual {p0, v0}, $CARD->setCardBackgroundColor(I)V
        :done
        nop
    """))
    for (args in listOf("Landroid/content/Context;Landroid/util/AttributeSet;", "Landroid/content/Context;Landroid/util/AttributeSet;I"))
        afterCall(CARD, "<init>", args, CARD, "d", "invoke-virtual {p0}, $CARD->yiPatchNightCard()V")

    // Cloud/SD buttons use a stock state-list of LayerDrawable(shape, vector).
    // Recolor only these two layers, retaining state, shape, and touch behavior.
    val seek = mutableClassDefBy(SEEK)
    seek.methods.add(renderingMethod(SEEK, "yiPatchNightCloudButton", listOf("Landroid/view/View;"), "V", 9, 1, """
        instance-of v0, p1, Landroid/widget/ImageView;
        if-eqz v0, :done
        move-object v0, p1
        ${nightCheck()}
        check-cast p1, Landroid/widget/ImageView;
        const/4 v0, 0x0
        invoke-virtual {p1, v0}, Landroid/view/View;->setForceDarkAllowed(Z)V
        invoke-virtual {p1}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;
        move-result-object v0
        instance-of v1, v0, Landroid/graphics/drawable/StateListDrawable;
        if-eqz v1, :done
        invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;
        move-result-object v0
        check-cast v0, Landroid/graphics/drawable/StateListDrawable;
        const/4 v1, 0x0
        :loop
        invoke-virtual {v0}, Landroid/graphics/drawable/StateListDrawable;->getStateCount()I
        move-result v2
        if-ge v1, v2, :invalidate
        invoke-virtual {v0, v1}, Landroid/graphics/drawable/StateListDrawable;->getStateDrawable(I)Landroid/graphics/drawable/Drawable;
        move-result-object v2
        instance-of v3, v2, Landroid/graphics/drawable/LayerDrawable;
        if-eqz v3, :next
        check-cast v2, Landroid/graphics/drawable/LayerDrawable;
        invoke-virtual {v2}, Landroid/graphics/drawable/LayerDrawable;->getNumberOfLayers()I
        move-result v3
        const/4 v4, 0x2
        if-lt v3, v4, :next
        const/4 v3, 0x0
        invoke-virtual {v2, v3}, Landroid/graphics/drawable/LayerDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;
        move-result-object v3
        instance-of v4, v3, Landroid/graphics/drawable/GradientDrawable;
        if-eqz v4, :icon
        check-cast v3, Landroid/graphics/drawable/GradientDrawable;
        const v4, 0xff292929
        invoke-virtual {v3, v4}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V
        :icon
        const/4 v3, 0x1
        invoke-virtual {v2, v3}, Landroid/graphics/drawable/LayerDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;
        move-result-object v3
        if-eqz v3, :next
        const v4, 0xffdddddd
        if-eqz v1, :tint
        const v4, 0xffa0a0a0
        :tint
        invoke-virtual {v3, v4}, Landroid/graphics/drawable/Drawable;->setTint(I)V
        :next
        add-int/lit8 v1, v1, 0x1
        goto :loop
        :invalidate
        invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V
        invoke-virtual {p1}, Landroid/view/View;->invalidate()V
        :done
        nop
    """))
    seek.methods.add(renderingMethod(SEEK, "yiPatchNightCloudButtons", listOf("Landroid/view/View;"), "V", 4, 1, """
        if-eqz p1, :done
        sget v0, $CLOUD_IDS->imb_cloud:I
        invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v0
        invoke-virtual {p0, v0}, $SEEK->yiPatchNightCloudButton(Landroid/view/View;)V
        sget v0, $CLOUD_IDS->imb_sdcard:I
        invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;
        move-result-object v0
        invoke-virtual {p0, v0}, $SEEK->yiPatchNightCloudButton(Landroid/view/View;)V
        :done
        nop
    """))
    afterCall(SEEK, "onViewCreated", "Landroid/view/View;Landroid/os/Bundle;", SEEK, "m5",
        "invoke-virtual {p0, p1}, $SEEK->yiPatchNightCloudButtons(Landroid/view/View;)V")

    // Camera settings section headers use the stock label_subtitle_color resource;
    // compare its resolved text color before recoloring, to leave warnings and titles alone.
    // Match actual header TextViews (not buttons), using a recursive walk only on this screen.
    val camera = mutableClassDefBy(CAMERA_SETTINGS)
    camera.methods.add(renderingMethod(CAMERA_SETTINGS, "yiPatchNightCameraHeaders", listOf("Landroid/view/View;"), "V", 7, 1, """
        if-eqz p1, :done
        move-object v0, p1
        ${nightCheck()}
        instance-of v0, p1, Landroid/widget/TextView;
        if-eqz v0, :group
        move-object v0, p1
        check-cast v0, Landroid/widget/TextView;
        invoke-virtual {v0}, Landroid/widget/TextView;->getCurrentTextColor()I
        move-result v1
        invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v2
        sget v3, Lcom/ants360/yicamera/R${'$'}color;->label_subtitle_color:I
        invoke-virtual {v2, v3}, Landroid/content/Context;->getColor(I)I
        move-result v2
        if-ne v1, v2, :group
        const/4 v1, 0x0
        invoke-virtual {v0, v1}, Landroid/view/View;->setForceDarkAllowed(Z)V
        const v1, 0xffaaaaaa
        invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V
        # Camera section headers have a stock backgroundTint on their styled background.
        # Restrict the tint correction to views that actually use that original color.
        invoke-virtual {v0}, Landroid/view/View;->getBackgroundTintList()Landroid/content/res/ColorStateList;
        move-result-object v1
        if-eqz v1, :group
        invoke-virtual {v1}, Landroid/content/res/ColorStateList;->getDefaultColor()I
        move-result v1
        invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v2
        const v3, 0x7f060218
        invoke-virtual {v2, v3}, Landroid/content/Context;->getColor(I)I
        move-result v2
        if-ne v1, v2, :group
        const v1, 0xff1b1b1b
        invoke-static {v1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;
        move-result-object v1
        invoke-virtual {v0, v1}, Landroid/view/View;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V
        :group
        instance-of v0, p1, Landroid/view/ViewGroup;
        if-eqz v0, :done
        check-cast p1, Landroid/view/ViewGroup;
        const/4 v1, 0x0
        :loop
        invoke-virtual {p1}, Landroid/view/ViewGroup;->getChildCount()I
        move-result v2
        if-ge v1, v2, :done
        invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;
        move-result-object v0
        invoke-virtual {p0, v0}, $CAMERA_SETTINGS->yiPatchNightCameraHeaders(Landroid/view/View;)V
        add-int/lit8 v1, v1, 0x1
        goto :loop
        :done
        nop
    """))
    afterCall(CAMERA_SETTINGS, "onViewCreated", "Landroid/view/View;Landroid/os/Bundle;", "Lcom/xiaoyi/base/ui/SimpleBarRootFragment;", "onViewCreated",
        "invoke-virtual {p0, p1}, $CAMERA_SETTINGS->yiPatchNightCameraHeaders(Landroid/view/View;)V")
    homeUiLog.info("[YI Dark] Theme-aware main restoration, system bars and native control contrast")
}
