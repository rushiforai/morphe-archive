package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import org.w3c.dom.Element
import java.io.ByteArrayInputStream

private const val SD_LIST = "Lcom/ants360/yicamera/fragment/PlayerMessageFragment;"
private const val SD_ADAPTER = "Lcom/ants360/yicamera/fragment/PlayerMessageFragment\$ListViewAdapter;"
private const val SD_ACTIVITY = "Lcom/ants360/yicamera/activity/camera/PlayerActivity;"
private const val SD_CONTAINER = "Lcom/ants360/yicamera/fragment/PlayerContainerFragment;"
private const val SD_BASE = "Lcom/ants360/yicamera/activity/message/BaseAlertVideoPlayFragment;"
private const val SD_ALERT_FRAGMENT = "Lcom/ants360/yicamera/activity/message/AlertVideoPlayFragment;"
private const val SD_ALERT = "Lcom/ants360/yicamera/alert/Alert;"
private const val SD_TASK = "Lapp/yihome/extension/SdPlaybackTask;"

private const val SD_SETTINGS = "Lcom/ants360/yicamera/account/activity/AppSettingActivity;"
private const val SD_SWITCH = "Lcom/xiaoyi/base/view/zjSwitch;"
private const val SD_LABEL = "Lcom/xiaoyi/base/view/LabelLayout;"
private const val SD_NS = "http://schemas.android.com/apk/res/android"
private const val SD_PREFS = "yi_home_patch_preferences"
private const val SD_KEY = "sd_autoplay_enabled"
private const val SD_ROW = "yi_home_patch_sd_autoplay"
private const val SD_TOGGLE = "yi_home_patch_sd_autoplay_switch"

// Install by default so the user can control this convenience feature inside App Settings.
// Playback behavior remains OFF until the user explicitly enables the switch.
val autoPlaySdRecordingsPatch = patch(
    name = "Auto-play SD card recordings",
    description = "Adds an App Settings switch for opening eligible SD recordings directly, using the original View on SD Card action.",
    default = true,
) {
    category("\u200BVideo & Playback")
    compatibleWith(homeUiCompatibility)
    extendWith { sdPlaybackExtension() }
    execute {
        installSdAutoplaySettings()
        installSdAutoplay()
        homeUiLog.info("[YI SD autoplay] Explicit list taps and native SD actions only")
    }
}

private fun installSdAutoplaySettings() {
    document("res/layout/activity_app_settings.xml").use { doc ->
        val groups = (0 until doc.documentElement.childNodes.length)
            .mapNotNull { doc.documentElement.childNodes.item(it) as? Element }
            .filter { it.tagName == "LinearLayout" }
        val group = groups.singleOrNull { element ->
            val ids = (0 until element.childNodes.length)
                .mapNotNull { element.childNodes.item(it) as? Element }
                .map { it.getAttributeNS(SD_NS, "id").substringAfterLast('/') }
            ids.containsAll(listOf("llNetWork", "llDecode", "llOptOutSplash"))
        } ?: throw PatchException("[YI SD autoplay] Original settings group missing")
        val rows = (0 until group.childNodes.length).mapNotNull { group.childNodes.item(it) as? Element }
        fun row(id: String) = rows.single { it.getAttributeNS(SD_NS, "id").substringAfterLast('/') == id }
        if (rows.any { it.getAttributeNS(SD_NS, "tag") == SD_ROW })
            throw PatchException("[YI SD autoplay] Duplicate setting")
        val toggle = row("llOptOutSplash").cloneNode(true) as Element
        toggle.removeAttributeNS(SD_NS, "id")
        (0 until toggle.attributes.length).map { toggle.attributes.item(it) }
            .single { it.nodeName.substringAfter(':') == "layout_title" }.nodeValue = "Auto-play SD card recordings"
        toggle.setAttributeNS(SD_NS, "android:tag", SD_ROW)
        toggle.setAttributeNS(SD_NS, "android:visibility", "gone")
        group.insertBefore(toggle, row("llDecode"))
    }
    val activity = mutableClassDefBy(SD_ACTIVITY)
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchSdAutoplayEnabled",
        listOf("Landroid/content/Context;"), "Z", 4, 9, """
        const/4 v0, 0x0
        if-eqz p0, :done
        const-string/jumbo v1, "$SD_PREFS"
        invoke-virtual {p0, v1, v0}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v1
        const-string/jumbo v2, "$SD_KEY"
        invoke-interface {v1, v2, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
        move-result v0
        :done
        nop
    """))
    val settings = mutableClassDefBy(SD_SETTINGS)
    settings.methods.add(renderingMethod(SD_SETTINGS, "yiPatchInitSdAutoplay", emptyList(), "V", 5, 1, """
        invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
        move-result-object v0
        invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
        move-result-object v0
        const-string/jumbo v1, "$SD_ROW"
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
        move-result-object v0
        instance-of v1, v0, $SD_LABEL
        if-eqz v1, :done
        check-cast v0, $SD_LABEL
        invoke-virtual {v0}, $SD_LABEL->getIndicatorView()Landroid/view/View;
        move-result-object v2
        instance-of v1, v2, $SD_SWITCH
        if-eqz v1, :done
        check-cast v2, $SD_SWITCH
        const-string/jumbo v1, "$SD_TOGGLE"
        invoke-virtual {v2, v1}, Landroid/view/View;->setTag(Ljava/lang/Object;)V
        const-string/jumbo v1, "Auto-play SD card recordings"
        invoke-virtual {v2, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V
        invoke-static {p0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v1
        invoke-virtual {v2, v1}, $SD_SWITCH->setChecked(Z)V
        const/4 v1, 0x0
        invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
        :done
        nop
    """))
    val nativeSwitch = mutableClassDefBy(SD_SWITCH)
    nativeSwitch.methods.add(renderingMethod(SD_SWITCH, "yiPatchToggleSdAutoplay", emptyList(), "V", 5, 1, """
        const-string/jumbo v0, "$SD_TOGGLE"
        invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;
        move-result-object v1
        invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :done
        invoke-virtual {p0}, $SD_SWITCH->c()Z
        move-result v3
        invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v0
        const-string/jumbo v1, "$SD_PREFS"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
        move-result-object v0
        const-string/jumbo v1, "$SD_KEY"
        invoke-interface {v0, v1, v3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
        move-result-object v0
        invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
        :done
        nop
    """))
    val touch = nativeSwitch.methods.single { it.name == "onTouchEvent" &&
        it.parameterTypes.joinToString("") == "Landroid/view/MotionEvent;" && it.returnType == "Z" }
    val touchSites = touch.implementation!!.instructions.withIndex().filter { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == SD_SWITCH &&
            ref.name == "setChecked" && ref.parameterTypes.joinToString("") == "Z" && ref.returnType == "V"
    }
    if (touch.implementation!!.registerCount != 3 || touch.implementation!!.instructions.size !in 17..21 || touchSites.size != 1)
        throw PatchException("[YI SD autoplay] Native switch changed")
    val create = settings.methods.single { it.name == "onCreate" &&
        it.parameterTypes.joinToString("") == "Landroid/os/Bundle;" && it.returnType == "V" }
    val initSites = create.implementation!!.instructions.withIndex().filter { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == SD_SETTINGS &&
            ref.name == "initView" && ref.parameterTypes.isEmpty() && ref.returnType == "V"
    }
    if (create.implementation!!.registerCount != 2 || create.implementation!!.instructions.size !in 19..23 || initSites.size != 1)
        throw PatchException("[YI SD autoplay] App Settings changed")
    touch.addInstructions(touchSites.single().index + 1, "invoke-virtual {p0}, $SD_SWITCH->yiPatchToggleSdAutoplay()V")
    create.addInstructions(initSites.single().index + 1, "invoke-virtual {p0}, $SD_SETTINGS->yiPatchInitSdAutoplay()V")
}

private fun installSdAutoplay() {
    // All targets are checked against the exact supported app before editing.
    fun target(owner: String, name: String, params: String, regs: Int, access: Int, count: Int) =
        mutableClassDefBy(owner).methods.singleOrNull {
            it.name == name && it.parameterTypes.joinToString("") == params && it.returnType == "V"
        }?.also {
            if (it.implementation?.registerCount != regs || it.accessFlags != access ||
                it.implementation?.instructions?.size != count)
                throw PatchException("[YI SD autoplay] Changed method: $owner->$name")
        } ?: throw PatchException("[YI SD autoplay] Missing method: $owner->$name")

    val bridge = target(SD_LIST, "l3", "${SD_LIST}II", 3, 0x1048, 2)
    val cloudInit = target(SD_BASE, "L3", "", 4, 2, 62)
    val alertUpdate = target(SD_ALERT_FRAGMENT, "H4", "", 9, 1, 106)
    val viewCreated = target(SD_BASE, "onViewCreated", "Landroid/view/View;Landroid/os/Bundle;", 7, 1, 469)
    val manual = target(SD_ACTIVITY, "q0", "JIZ", 6, 1, 3)
    fun checkCall(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, index: Int, owner: String, name: String, params: String, ret: String) {
        val ref = (method.implementation!!.instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        if (ref?.definingClass != owner || ref.name != name || ref.parameterTypes.joinToString("") != params || ref.returnType != ret)
            throw PatchException("[YI SD autoplay] Changed call: ${method.name}[$index]")
    }
    checkCall(bridge, 0, SD_LIST, "J3", "II", "V")
    checkCall(cloudInit, 20, SD_BASE, "p3", "", "Z")
    checkCall(alertUpdate, 10, SD_BASE, "p3", "", "Z")
    checkCall(manual, 1, SD_CONTAINER, "G3", "JIZ", "V")
    if (cloudInit.implementation!!.instructions[21].opcode != Opcode.MOVE_RESULT ||
        (cloudInit.implementation!!.instructions[21] as OneRegisterInstruction).registerA != 0 ||
        alertUpdate.implementation!!.instructions[11].opcode != Opcode.MOVE_RESULT ||
        (alertUpdate.implementation!!.instructions[11] as OneRegisterInstruction).registerA != 1 ||
        alertUpdate.implementation!!.instructions.last().opcode != Opcode.RETURN_VOID ||
        viewCreated.implementation!!.instructions.last().opcode != Opcode.RETURN_VOID)
        throw PatchException("[YI SD autoplay] Native result registers changed")

    val activity = mutableClassDefBy(SD_ACTIVITY)
    val list = mutableClassDefBy(SD_LIST)
    val fragment = mutableClassDefBy(SD_BASE)
    fun addField(owner: String, name: String, type: String, access: Int) {
        val cls = mutableClassDefBy(owner)
        if (cls.fields.any { it.name == name }) throw PatchException("[YI SD autoplay] Duplicate field $name")
        val field = renderingField(owner, name, type, access)
        cls.fields.add(field)
        cls.instanceFields.add(field)
    }
    addField(SD_ACTIVITY, "yiPatchPendingSdAlert", SD_ALERT, 2)
    addField(SD_ACTIVITY, "yiPatchPendingSdUntil", "J", 2)
    addField(SD_BASE, "yiPatchCloudPlayable", "Z", 4)

    // A one-shot, short-lived token stays within the actual camera Activity.
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchClearSdTap", emptyList(), "V", 3, 1, """
        const/4 v0, 0x0
        iput-object v0, p0, $SD_ACTIVITY->yiPatchPendingSdAlert:$SD_ALERT
        const-wide/16 v0, 0x0
        iput-wide v0, p0, $SD_ACTIVITY->yiPatchPendingSdUntil:J
    """))
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchRememberSdTap", listOf(SD_ALERT), "V", 6, 1, """
        invoke-virtual {p0}, $SD_ACTIVITY->yiPatchClearSdTap()V
        if-eqz p1, :done
        iput-object p1, p0, $SD_ACTIVITY->yiPatchPendingSdAlert:$SD_ALERT
        invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
        move-result-wide v0
        const-wide/16 v2, 0x2710
        add-long/2addr v0, v2
        iput-wide v0, p0, $SD_ACTIVITY->yiPatchPendingSdUntil:J
        :done
        nop
    """))
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchConsumeSdTap", listOf(SD_ALERT), "Z", 8, 1, """
        const/4 v0, 0x0
        if-eqz p1, :done
        iget-object v1, p0, $SD_ACTIVITY->yiPatchPendingSdAlert:$SD_ALERT
        if-eqz v1, :done
        invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
        move-result-wide v2
        iget-wide v4, p0, $SD_ACTIVITY->yiPatchPendingSdUntil:J
        cmp-long v2, v2, v4
        if-gtz v2, :expired
        invoke-virtual {v1}, $SD_ALERT->getAlertTime()J
        move-result-wide v2
        invoke-virtual {p1}, $SD_ALERT->getAlertTime()J
        move-result-wide v4
        cmp-long v2, v2, v4
        if-nez v2, :done
        invoke-virtual {v1}, $SD_ALERT->T2()Ljava/lang/String;
        move-result-object v2
        invoke-virtual {p1}, $SD_ALERT->T2()Ljava/lang/String;
        move-result-object v3
        if-eqz v2, :done
        invoke-static {v2, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
        move-result v2
        if-eqz v2, :done
        iget-object v1, p0, $SD_ACTIVITY->q:$SD_CONTAINER
        if-eqz v1, :done
        invoke-virtual {v1}, $SD_CONTAINER->A2()Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {p0}, $SD_ACTIVITY->yiPatchClearSdTap()V
        const/4 v0, 0x1
        goto :done
        :expired
        invoke-virtual {p0}, $SD_ACTIVITY->yiPatchClearSdTap()V
        :done
        nop
    """))
    // The bridge is called only by the two explicit row/tile click listeners.
    // J3 itself also serves native programmatic next/previous navigation, so
    // don't install the autoplay trigger directly in J3.
    list.methods.add(renderingMethod(SD_LIST, "yiPatchMarkSdTap", listOf("I", "I"), "V", 6, 2, """
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v0
        instance-of v1, v0, $SD_ACTIVITY
        if-eqz v1, :done
        check-cast v0, $SD_ACTIVITY
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchClearSdTap()V
        invoke-static {v0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :done
        invoke-static {}, Lcom/ants360/yicamera/mp4recorder/MP4Recorder;->getInstance()Lcom/ants360/yicamera/mp4recorder/MP4Recorder;
        move-result-object v1
        invoke-virtual {v1}, Lcom/ants360/yicamera/mp4recorder/MP4Recorder;->isEncoding()Z
        move-result v1
        if-nez v1, :done
        invoke-virtual {p0}, Lcom/xiaoyi/base/ui/BaseFragment;->getHelper()Lcom/xiaoyi/base/ui/a;
        move-result-object v1
        invoke-virtual {v1}, Lcom/xiaoyi/base/ui/a;->e()Z
        move-result v1
        if-eqz v1, :done
        iget-object v1, p0, $SD_LIST->j:$SD_ADAPTER
        if-eqz v1, :done
        invoke-virtual {v1, p1, p2}, $SD_ADAPTER->getItem(II)Lcom/xiaoyi/cloud/newCloud/bean/a;
        move-result-object v1
        instance-of v2, v1, $SD_ALERT
        if-eqz v2, :done
        check-cast v1, $SD_ALERT
        invoke-virtual {v1}, $SD_ALERT->o()I
        move-result v2
        const/4 p1, 0x1
        if-eq v2, p1, :done
        invoke-virtual {v1}, $SD_ALERT->S2()I
        move-result v2
        const/16 p1, 0xd
        if-eq v2, p1, :done
        invoke-virtual {v0, v1}, $SD_ACTIVITY->yiPatchRememberSdTap($SD_ALERT)V
        :done
        nop
    """))
    // Called after initial setup or a fresh alert selection (not on resume,
    // playback completion, notification, timeline seek, or a reconnect).
    fragment.methods.add(renderingMethod(SD_BASE, "yiPatchScheduleSdTap", emptyList(), "V", 5, 1, """
        iget-boolean v0, p0, $SD_BASE->yiPatchCloudPlayable:Z
        if-nez v0, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v0
        if-eqz v0, :done
        new-instance v1, $SD_TASK
        invoke-direct {v1, p0}, $SD_TASK-><init>($SD_BASE)V
        const-wide/16 v2, 0x78
        invoke-virtual {v0, v1, v2, v3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        :done
        nop
    """))
    // Run after the native setup completes. Never manufacture SD availability,
    // change timestamp/quality, call a cloud button, or retry on failure.
    fragment.methods.add(renderingMethod(SD_BASE, "yiPatchTrySdTap", emptyList(), "V", 8, 1, """
        iget-boolean v0, p0, $SD_BASE->yiPatchCloudPlayable:Z
        if-nez v0, :done
        iget-boolean v0, p0, $SD_BASE->l0:Z
        if-nez v0, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isResumed()Z
        move-result v0
        if-eqz v0, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isVisible()Z
        move-result v0
        if-eqz v0, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v0
        instance-of v1, v0, $SD_ACTIVITY
        if-eqz v1, :done
        check-cast v0, $SD_ACTIVITY
        invoke-static {v0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {v0}, Landroid/app/Activity;->isFinishing()Z
        move-result v1
        if-nez v1, :done
        invoke-virtual {v0}, Landroid/app/Activity;->hasWindowFocus()Z
        move-result v1
        if-eqz v1, :done
        sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v2, 0x1a
        if-lt v1, v2, :availability
        invoke-virtual {v0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
        move-result v1
        if-nez v1, :done
        :availability
        iget-object v1, p0, $SD_BASE->N:Lgb/d;
        if-eqz v1, :done
        invoke-interface {v1}, Lgb/d;->A0()Z
        move-result v1
        if-eqz v1, :done
        iget-object v1, p0, $SD_BASE->x:$SD_ALERT
        if-eqz v1, :done
        iget-object v2, p0, $SD_BASE->C0:Landroid/widget/TextView;
        if-eqz v2, :alternate
        invoke-virtual {v2}, Landroid/view/View;->isShown()Z
        move-result v3
        if-eqz v3, :alternate
        invoke-virtual {v2}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;
        move-result-object v3
        sget v4, Lcom/ants360/yicamera/R${'$'}string;->camera_upsell_Viewonsdcard:I
        invoke-virtual {p0, v4}, Landroidx/fragment/app/Fragment;->getString(I)Ljava/lang/String;
        move-result-object v4
        invoke-static {v3, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
        move-result v3
        if-nez v3, :button
        :alternate
        iget-object v2, p0, $SD_BASE->z0:Landroid/widget/RelativeLayout;
        if-eqz v2, :done
        invoke-virtual {v2}, Landroid/view/View;->isShown()Z
        move-result v3
        if-eqz v3, :done
        :button
        invoke-virtual {v2}, Landroid/view/View;->isEnabled()Z
        move-result v3
        if-eqz v3, :done
        invoke-virtual {v2}, Landroid/view/View;->hasOnClickListeners()Z
        move-result v3
        if-eqz v3, :done
        invoke-virtual {v0, v1}, $SD_ACTIVITY->yiPatchConsumeSdTap($SD_ALERT)Z
        move-result v3
        if-eqz v3, :done
        invoke-virtual {v2}, Landroid/view/View;->performClick()Z
        :done
        nop
    """))

    bridge.addInstructions(0, "invoke-direct {p0, p1, p2}, $SD_LIST->yiPatchMarkSdTap(II)V")
    cloudInit.addInstructions(22, "iput-boolean v0, p0, $SD_BASE->yiPatchCloudPlayable:Z")
    // Insert at the end before editing the earlier call site.
    alertUpdate.addInstructions(105, "invoke-virtual {p0}, $SD_BASE->yiPatchScheduleSdTap()V")
    alertUpdate.addInstructions(12, "iput-boolean v1, p0, $SD_BASE->yiPatchCloudPlayable:Z")
    viewCreated.addInstructions(468, "invoke-virtual {p0}, $SD_BASE->yiPatchScheduleSdTap()V")
    manual.addInstructions(0, "invoke-virtual {p0}, $SD_ACTIVITY->yiPatchClearSdTap()V")
}

private fun sdPlaybackExtension(): ByteArrayInputStream {
    val task = SD_TASK
    val owner = SD_BASE
    val field = renderingField(task, "fragment", owner, 0x12)
    val constructor = renderingMethod(task, "<init>", listOf(owner), "V", 2, 0x10001, """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p1, p0, $task->fragment:$owner
    """)
    val run = renderingMethod(task, "run", emptyList(), "V", 2, 1, """
        iget-object v0, p0, $task->fragment:$owner
        invoke-virtual {v0}, $owner->yiPatchTrySdTap()V
    """)
    val definition = ImmutableClassDef(task, 0x11, "Ljava/lang/Object;",
        listOf("Ljava/lang/Runnable;"), null, emptySet(), listOf(field), listOf(constructor, run))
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
