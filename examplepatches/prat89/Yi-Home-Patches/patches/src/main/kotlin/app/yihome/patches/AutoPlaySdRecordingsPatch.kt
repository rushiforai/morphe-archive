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
import java.io.ByteArrayInputStream

private const val SD_LIST = "Lcom/ants360/yicamera/fragment/PlayerMessageFragment;"
private const val SD_ADAPTER = "Lcom/ants360/yicamera/fragment/PlayerMessageFragment\$ListViewAdapter;"
private const val SD_ACTIVITY = "Lcom/ants360/yicamera/activity/camera/PlayerActivity;"
private const val SD_CONTAINER = "Lcom/ants360/yicamera/fragment/PlayerContainerFragment;"
private const val SD_SEEKBAR = "Lcom/xiaoyi/cloud/newCloud/fragment/AlertCloudSeekbarFragment;"
private const val SD_BASE = "Lcom/ants360/yicamera/activity/message/BaseAlertVideoPlayFragment;"
private const val SD_ALERT_FRAGMENT = "Lcom/ants360/yicamera/activity/message/AlertVideoPlayFragment;"
private const val SD_ALERT = "Lcom/ants360/yicamera/alert/Alert;"
private const val SD_TASK = "Lapp/yihome/extension/SdPlaybackTask;"
private const val SD_EXPIRY = "Lapp/yihome/extension/SdAutoplayCoverExpiry;"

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
    description = "Adds an App Settings switch to play eligible SD recordings directly with a stable player header and unified loading screen, using the original SD action.",
    default = true,
) {
    category("\u200BVideo & Playback")
    compatibleWith(homeUiCompatibility)
    extendWith { sdPlaybackExtension() }
    execute {
        installSdAutoplaySettings()
        installSdAutoplay()
        homeUiLog.info("[YI SD autoplay] Explicit list taps, one-shot event deep links, and native SD actions only")
    }
}

private fun installSdAutoplaySettings() {
    addMorpheSettingsRows(MorpheSettingRow(SD_ROW, "Auto-play SD card recordings"))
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
        invoke-virtual {p0}, $SD_SETTINGS->$MORPHE_SETTINGS_SHOW()V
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
    if (touch.implementation!!.registerCount != 3 || touch.implementation!!.instructions.size !in 17..22 || touchSites.size != 1)
        throw PatchException("[YI SD autoplay] Native switch changed")
    val create = settings.methods.single { it.name == "onCreate" &&
        it.parameterTypes.joinToString("") == "Landroid/os/Bundle;" && it.returnType == "V" }
    val initSites = create.implementation!!.instructions.withIndex().filter { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == SD_SETTINGS &&
            ref.name == "initView" && ref.parameterTypes.isEmpty() && ref.returnType == "V"
    }
    if (create.implementation!!.registerCount != 2 || create.implementation!!.instructions.size !in 19..24 || initSites.size != 1)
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
    // The card result may arrive after the initial alert UI was rendered.
    val cardReady = target(SD_CONTAINER, "d2", "Z", 5, 1, 22)
    val cloudInit = target(SD_BASE, "L3", "", 4, 2, 62)
    val alertUpdate = target(SD_ALERT_FRAGMENT, "H4", "", 9, 1, 106)
    val viewCreated = target(SD_BASE, "onViewCreated", "Landroid/view/View;Landroid/os/Bundle;", 7, 1, 469)
    val manual = target(SD_ACTIVITY, "q0", "JIZ", 6, 1, 3)
    // W is the exact native call into A3, before the Alert fragment is shown.
    // Avoid sharing the A3 injection site with the independent seeking patch.
    val enterAlert = target(SD_ACTIVITY, "W", "Ljava/lang/String;Lcom/ants360/yicamera/alert/Alert;I", 5, 1, 3)
    fun checkCall(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod, index: Int, owner: String, name: String, params: String, ret: String) {
        val ref = (method.implementation!!.instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        if (ref?.definingClass != owner || ref.name != name || ref.parameterTypes.joinToString("") != params || ref.returnType != ret)
            throw PatchException("[YI SD autoplay] Changed call: ${method.name}[$index]")
    }
    checkCall(bridge, 0, SD_LIST, "J3", "II", "V")
    checkCall(cardReady, 20, SD_SEEKBAR, "v5", "Z", "V")
    if (cardReady.implementation!!.instructions.last().opcode != Opcode.RETURN_VOID)
        throw PatchException("[YI SD autoplay] SD card callback changed")
    checkCall(cloudInit, 20, SD_BASE, "p3", "", "Z")
    checkCall(alertUpdate, 10, SD_BASE, "p3", "", "Z")
    checkCall(manual, 1, SD_CONTAINER, "G3", "JIZ", "V")
    checkCall(enterAlert, 1, SD_CONTAINER, "A3", "Ljava/lang/String;Lcom/ants360/yicamera/alert/Alert;I", "V")
    if (cloudInit.implementation!!.instructions[21].opcode != Opcode.MOVE_RESULT ||
        (cloudInit.implementation!!.instructions[21] as OneRegisterInstruction).registerA != 0 ||
        alertUpdate.implementation!!.instructions[11].opcode != Opcode.MOVE_RESULT ||
        (alertUpdate.implementation!!.instructions[11] as OneRegisterInstruction).registerA != 1 ||
        alertUpdate.implementation!!.instructions.last().opcode != Opcode.RETURN_VOID ||
        viewCreated.implementation!!.instructions.last().opcode != Opcode.RETURN_VOID)
        throw PatchException("[YI SD autoplay] Native result registers changed")

    installSdLoadingPresentation()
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
    addField(SD_ACTIVITY, "yiPatchPendingSdHeader", "Landroid/graphics/Bitmap;", 2)
    addField(SD_ACTIVITY, "yiPatchSdLaunchHandled", "Z", 2)
    addField(SD_ACTIVITY, "yiPatchSdLaunchPending", "Z", 2)
    addField(SD_ACTIVITY, "yiPatchInitialSdTime", "J", 2)
    addField(SD_ACTIVITY, "yiPatchInitialSdNotBefore", "J", 2)
    addField(SD_BASE, "yiPatchCloudPlayable", "Z", 4)

    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchResetSdCover", emptyList(), "V", 3, 1, """
        iget-object v0, p0, $SD_ACTIVITY->q:$SD_CONTAINER
        if-eqz v0, :done
        const/4 v1, 0x1
        invoke-virtual {v0, v1}, $SD_CONTAINER->yiPatchSdCoverClearMode(I)V
        :done
        nop
    """))
    // A one-shot, short-lived token stays within the actual camera Activity.
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchClearSdTap", emptyList(), "V", 3, 1, """
        const/4 v0, 0x0
        iput-object v0, p0, $SD_ACTIVITY->yiPatchPendingSdAlert:$SD_ALERT
        iput-object v0, p0, $SD_ACTIVITY->yiPatchPendingSdHeader:Landroid/graphics/Bitmap;
        iput-boolean v0, p0, $SD_ACTIVITY->yiPatchSdLaunchPending:Z
        const-wide/16 v0, 0x0
        iput-wide v0, p0, $SD_ACTIVITY->yiPatchPendingSdUntil:J
        iput-wide v0, p0, $SD_ACTIVITY->yiPatchInitialSdTime:J
        iput-wide v0, p0, $SD_ACTIVITY->yiPatchInitialSdNotBefore:J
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
        iget-object v0, p0, $SD_ACTIVITY->q:$SD_CONTAINER
        if-eqz v0, :done
        invoke-virtual {v0}, $SD_CONTAINER->yiPatchCaptureSdHeader()Landroid/graphics/Bitmap;
        move-result-object v0
        iput-object v0, p0, $SD_ACTIVITY->yiPatchPendingSdHeader:Landroid/graphics/Bitmap;
        :done
        nop
    """))
    // A user row tap or the initial deep-link selection can claim this
    // launch once. Programmatic next/previous navigation never re-arms it.
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchClaimSdLaunch", emptyList(), "Z", 3, 1, """
        iget-boolean v0, p0, $SD_ACTIVITY->yiPatchSdLaunchHandled:Z
        if-nez v0, :claimed
        const/4 v0, 0x1
        iput-boolean v0, p0, $SD_ACTIVITY->yiPatchSdLaunchHandled:Z
        goto :done
        :claimed
        const/4 v0, 0x0
        :done
        nop
    """))
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchMarkSdLaunchPending", emptyList(), "V", 5, 1, """
        iget-wide v0, p0, $SD_ACTIVITY->a0:J
        const-wide/16 v2, 0x0
        cmp-long v0, v0, v2
        if-lez v0, :done
        iget-object v0, p0, $SD_ACTIVITY->yiPatchPendingSdAlert:$SD_ALERT
        if-eqz v0, :done
        const/4 v0, 0x1
        iput-boolean v0, p0, $SD_ACTIVITY->yiPatchSdLaunchPending:Z
        invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
        move-result-wide v0
        const-wide/16 v2, 0x4e20
        add-long/2addr v0, v2
        iput-wide v0, p0, $SD_ACTIVITY->yiPatchPendingSdUntil:J
        :done
        nop
    """))
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchHasSdLaunchPending", emptyList(), "Z", 2, 1, """
        iget-boolean v0, p0, $SD_ACTIVITY->yiPatchSdLaunchPending:Z
    """))
    // W receives the actual resolved native alert (also after asynchronous
    // metadata lookup). Do not claim a token from F3's preliminary row lookup.
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchTraceLaunch", listOf(SD_ALERT), "V", 6, 1, """
        const-string v0, "YIActivitySD"
        const-string v1, "dev.9 W entry: launch timestamp, event timestamp, autoplay"
        invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
        iget-wide v1, p0, $SD_ACTIVITY->a0:J
        invoke-static {v1, v2}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
        move-result-object v1
        invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
        if-eqz p1, :done
        invoke-virtual {p1}, $SD_ALERT->getAlertTime()J
        move-result-wide v1
        invoke-static {v1, v2}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
        move-result-object v1
        invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
        invoke-static {p0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v1
        invoke-static {v1}, Ljava/lang/Boolean;->toString(Z)Ljava/lang/String;
        move-result-object v1
        invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
        :done
        nop
    """))
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchArmSdLaunch", listOf(SD_ALERT), "V", 8, 1, """
        iget-boolean v0, p0, $SD_ACTIVITY->yiPatchSdLaunchHandled:Z
        if-nez v0, :done
        iget-wide v0, p0, $SD_ACTIVITY->a0:J
        const-wide/16 v2, 0x0
        cmp-long v4, v0, v2
        if-lez v4, :done
        if-eqz p1, :done
        const-string v4, "YIActivitySD"
        const-string v5, "launch event resolved"
        invoke-static {v4, v5}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        invoke-virtual {p1}, $SD_ALERT->getAlertTime()J
        move-result-wide v4
        sub-long/2addr v0, v4
        invoke-static {v0, v1}, Ljava/lang/Math;->abs(J)J
        move-result-wide v0
        const-wide/16 v2, 0x1770
        cmp-long v4, v0, v2
        if-gtz v4, :unmatched
        invoke-virtual {p0}, $SD_ACTIVITY->yiPatchClaimSdLaunch()Z
        move-result v0
        if-eqz v0, :done
        invoke-static {p0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v0
        if-eqz v0, :done
        invoke-static {}, Lcom/ants360/yicamera/mp4recorder/MP4Recorder;->getInstance()Lcom/ants360/yicamera/mp4recorder/MP4Recorder;
        move-result-object v0
        invoke-virtual {v0}, Lcom/ants360/yicamera/mp4recorder/MP4Recorder;->isEncoding()Z
        move-result v0
        if-nez v0, :done
        invoke-virtual {p0}, Lcom/xiaoyi/base/ui/BaseActivity;->getHelper()Lcom/xiaoyi/base/ui/a;
        move-result-object v0
        invoke-virtual {v0}, Lcom/xiaoyi/base/ui/a;->e()Z
        move-result v0
        if-eqz v0, :done
        invoke-virtual {p1}, $SD_ALERT->o()I
        move-result v0
        const/4 v1, 0x1
        if-eq v0, v1, :done
        invoke-virtual {p1}, $SD_ALERT->S2()I
        move-result v0
        const/16 v1, 0xd
        if-eq v0, v1, :done
        invoke-virtual {p0, p1}, $SD_ACTIVITY->yiPatchRememberSdTap($SD_ALERT)V
        invoke-virtual {p0}, $SD_ACTIVITY->yiPatchMarkSdLaunchPending()V
        invoke-virtual {p1}, $SD_ALERT->getAlertTime()J
        move-result-wide v0
        iput-wide v0, p0, $SD_ACTIVITY->yiPatchInitialSdTime:J
        invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
        move-result-wide v0
        const-wide/16 v2, 0x190
        add-long/2addr v0, v2
        iput-wide v0, p0, $SD_ACTIVITY->yiPatchInitialSdNotBefore:J
        const-string v0, "YIActivitySD"
        const-string v1, "launch token armed"
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        goto :done
        :unmatched
        const-string v0, "YIActivitySD"
        const-string v1, "launch event timestamp unmatched"
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        :done
        nop
    """))
    // After native d2 -> v5 completes, retry the current Alert view. The
    // Fragment's posted task waits until that native callback has returned.
    mutableClassDefBy(SD_CONTAINER).methods.add(renderingMethod(SD_CONTAINER, "yiPatchOnSdCardReady", listOf("Z"), "V", 5, 1, """
        if-eqz p1, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v0
        instance-of v1, v0, $SD_ACTIVITY
        if-eqz v1, :done
        check-cast v0, $SD_ACTIVITY
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchHasSdLaunchPending()Z
        move-result v0
        if-eqz v0, :done
        const-string v0, "YIActivitySD"
        const-string v1, "native card ready"
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        iget-object v0, p0, $SD_CONTAINER->Y:$SD_ALERT_FRAGMENT
        if-eqz v0, :done
        invoke-virtual {v0}, $SD_BASE->yiPatchScheduleSdTap()V
        :done
        nop
    """))
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchResolveInitialSdTime", listOf("J"), "J", 7, 1, """
        iget-wide v0, p0, $SD_ACTIVITY->yiPatchInitialSdTime:J
        const-wide/16 v2, 0x0
        cmp-long v2, v0, v2
        if-lez v2, :row
        return-wide v0
        :row
        return-wide p1
    """))
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchInitialSdSettled", emptyList(), "Z", 6, 1, """
        invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
        move-result-wide v0
        iget-wide v2, p0, $SD_ACTIVITY->yiPatchInitialSdNotBefore:J
        cmp-long v4, v0, v2
        const/4 v0, 0x0
        if-ltz v4, :done
        const/4 v0, 0x1
        :done
        nop
    """))
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchGetSdHeader", emptyList(), "Landroid/graphics/Bitmap;", 2, 1, """
        iget-object v0, p0, $SD_ACTIVITY->yiPatchPendingSdHeader:Landroid/graphics/Bitmap;
    """))
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchMatchSdTap", listOf(SD_ALERT, "Z"), "Z", 9, 1, """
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
        if-eqz p2, :matched
        iget-object v1, p0, $SD_ACTIVITY->q:$SD_CONTAINER
        if-eqz v1, :done
        invoke-virtual {v1}, $SD_CONTAINER->A2()Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {p0}, $SD_ACTIVITY->yiPatchClearSdTap()V
        :matched
        const/4 v0, 0x1
        goto :done
        :expired
        invoke-virtual {p0}, $SD_ACTIVITY->yiPatchClearSdTap()V
        :done
        nop
    """))
    // Prepare the common loading view synchronously at the exact Alert
    // navigation call, while the camera title is still in place. The pending
    // token was created by an eligible explicit tap or the one-shot launch.
    activity.methods.add(renderingMethod(SD_ACTIVITY, "yiPatchBeforeSdAlert", listOf(SD_ALERT), "V", 6, 1, """
        invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z
        move-result v0
        if-nez v0, :done
        invoke-virtual {p0}, Landroid/app/Activity;->hasWindowFocus()Z
        move-result v0
        if-nez v0, :focused
        invoke-virtual {p0}, $SD_ACTIVITY->yiPatchHasSdLaunchPending()Z
        move-result v0
        if-eqz v0, :done
        :focused
        invoke-static {p0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v0
        if-eqz v0, :done
        const/4 v0, 0x0
        invoke-virtual {p0, p1, v0}, $SD_ACTIVITY->yiPatchMatchSdTap(${SD_ALERT}Z)Z
        move-result v0
        if-eqz v0, :done
        iget-object v0, p0, $SD_ACTIVITY->q:$SD_CONTAINER
        if-eqz v0, :done
        iget-object v1, p0, $SD_ACTIVITY->yiPatchPendingSdHeader:Landroid/graphics/Bitmap;
        if-nez v1, :start
        invoke-virtual {v0}, $SD_CONTAINER->yiPatchCaptureSdHeader()Landroid/graphics/Bitmap;
        move-result-object v1
        iput-object v1, p0, $SD_ACTIVITY->yiPatchPendingSdHeader:Landroid/graphics/Bitmap;
        :start
        invoke-virtual {v0, v1}, $SD_CONTAINER->yiPatchBeginSdTransition(Landroid/graphics/Bitmap;)V
        :done
        nop
    """))
    mutableClassDefBy(SD_CONTAINER).methods.add(renderingMethod(SD_CONTAINER, "yiPatchBeginSdTransition", listOf("Landroid/graphics/Bitmap;"), "V", 8, 1, """
        iget-object v0, p0, $SD_CONTAINER->W:Lcom/ants360/yicamera/fragment/CameraPlayerV2Fragment;
        if-eqz v0, :container_root
        invoke-virtual {v0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v0
        if-nez v0, :root_ready
        :container_root
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v0
        if-eqz v0, :done
        :root_ready
        const/4 v1, 0x1
        invoke-virtual {p0, v1, v0}, $SD_CONTAINER->yiPatchSdCoverShow(ILandroid/view/View;)Landroid/view/View;
        move-result-object v1
        if-eqz v1, :done
        if-nez p1, :show_title
        invoke-virtual {p0}, $SD_CONTAINER->yiPatchCaptureSdHeader()Landroid/graphics/Bitmap;
        move-result-object p1
        :show_title
        invoke-virtual {p0, p1}, $SD_CONTAINER->yiPatchShowSdHeader(Landroid/graphics/Bitmap;)V
        # Bounded fail-open if the native Alert never becomes eligible, or
        # the user navigates away while metadata is being initialized.
        invoke-virtual {p0}, $SD_CONTAINER->yiPatchArmSdCoverExpiry()V
        new-instance v2, $SD_EXPIRY
        invoke-direct {v2, p0, v1}, $SD_EXPIRY-><init>(${SD_CONTAINER}Landroid/view/View;)V
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v3
        if-eqz v3, :done
        const-wide/16 v4, 0x9c4
        invoke-virtual {v3, v2, v4, v5}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        :done
        nop
    """))
    // A playable cloud clip must not be hidden under the early SD candidate
    // cover. Release only if this Alert matches the outstanding explicit tap.
    fragment.methods.add(renderingMethod(SD_BASE, "yiPatchRejectSdTransition", emptyList(), "V", 5, 1, """
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v0
        instance-of v1, v0, $SD_ACTIVITY
        if-eqz v1, :done
        check-cast v0, $SD_ACTIVITY
        iget-object v1, p0, $SD_BASE->x:$SD_ALERT
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, $SD_ACTIVITY->yiPatchMatchSdTap(${SD_ALERT}Z)Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchHasSdLaunchPending()Z
        move-result v1
        if-eqz v1, :clear
        const-string v1, "YIActivitySD"
        const-string v2, "native cloud playback retained"
        invoke-static {v1, v2}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        :clear
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchResetSdCover()V
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchClearSdTap()V
        :done
        nop
    """))
    // The bridge is called only by the two explicit row/tile click listeners.
    // W may additionally claim the original launch selection. J3 itself
    // still must not arm autoplay for native next/previous navigation.
    list.methods.add(renderingMethod(SD_LIST, "yiPatchMarkSdTap", listOf("I", "I"), "V", 6, 2, """
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v0
        instance-of v1, v0, $SD_ACTIVITY
        if-eqz v1, :done
        check-cast v0, $SD_ACTIVITY
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchClaimSdLaunch()Z
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchResetSdCover()V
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
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchMarkSdLaunchPending()V
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchHasSdLaunchPending()Z
        move-result v1
        if-eqz v1, :done
        const-string v1, "YIActivitySD"
        const-string v2, "explicit Activity row armed"
        invoke-static {v1, v2}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        :done
        nop
    """))
    // Register a one-shot pre-draw callback rather than flashing the native
    // intermediate UI for a fixed 120ms. A delayed backup preserves the proven
    // flow if fragment lifecycle/attachment wasn't ready at the first pre-draw.
    // Do NOT perform the click synchronously inside H4: A3 still has to finish
    // its original alert initialization/pause logic.
    fragment.methods.add(renderingMethod(SD_BASE, "yiPatchScheduleSdTap", emptyList(), "V", 6, 1, """
        iget-boolean v0, p0, $SD_BASE->yiPatchCloudPlayable:Z
        if-eqz v0, :schedule
        invoke-virtual {p0}, $SD_BASE->yiPatchRejectSdTransition()V
        goto :done
        :schedule
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v0
        if-eqz v0, :done
        invoke-static {v0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v0
        if-eqz v0, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v0
        if-eqz v0, :done
        new-instance v1, $SD_TASK
        const/4 v2, 0x0
        invoke-direct {v1, p0, v0, v2}, $SD_TASK-><init>(${SD_BASE}Landroid/view/View;Z)V
        invoke-virtual {v0}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;
        move-result-object v2
        invoke-virtual {v2}, Landroid/view/ViewTreeObserver;->isAlive()Z
        move-result v3
        if-eqz v3, :backup
        invoke-virtual {v2, v1}, Landroid/view/ViewTreeObserver;->addOnPreDrawListener(Landroid/view/ViewTreeObserver${'$'}OnPreDrawListener;)V
        :backup
        const-wide/16 v2, 0x78
        invoke-virtual {v0, v1, v2, v3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        # The initial Activity may not yet have window focus or SD status.
        # Bounded readiness checks, never repeated playback attempts.
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v2
        instance-of v3, v2, $SD_ACTIVITY
        if-eqz v3, :done
        check-cast v2, $SD_ACTIVITY
        invoke-virtual {v2}, $SD_ACTIVITY->yiPatchHasSdLaunchPending()Z
        move-result v2
        if-eqz v2, :done
        new-instance v1, $SD_TASK
        const/4 v2, 0x1
        invoke-direct {v1, p0, v0, v2}, $SD_TASK-><init>(${SD_BASE}Landroid/view/View;Z)V
        const-wide/16 v2, 0x190
        invoke-virtual {v0, v1, v2, v3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        const-wide/16 v2, 0x384
        invoke-virtual {v0, v1, v2, v3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        const-wide/16 v2, 0x708
        invoke-virtual {v0, v1, v2, v3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        const-wide/16 v2, 0xdac
        invoke-virtual {v0, v1, v2, v3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        const-wide/16 v2, 0x1964
        invoke-virtual {v0, v1, v2, v3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        const-wide/16 v2, 0x2328
        invoke-virtual {v0, v1, v2, v3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        :done
        nop
    """))
    // Called only after checking all SD eligibility conditions and the matching
    // one-shot alert token, which is consumed only when actual playback begins. The alert button is never globally disabled.
    // Presentation only: cover a matched initial SD candidate before its first draw.
    // Never consume the token or dispatch playback here. Existing expiry and cloud fallback remain.
    fragment.methods.add(renderingMethod(SD_BASE, "yiPatchEarlyLaunchCover", emptyList(), "V", 5, 1, """
        iget-boolean v0, p0, $SD_BASE->yiPatchCloudPlayable:Z
        if-nez v0, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v0
        instance-of v1, v0, $SD_ACTIVITY
        if-eqz v1, :done
        check-cast v0, $SD_ACTIVITY
        invoke-static {v0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchHasSdLaunchPending()Z
        move-result v1
        if-eqz v1, :done
        iget-object v1, p0, $SD_BASE->x:$SD_ALERT
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, $SD_ACTIVITY->yiPatchMatchSdTap(${SD_ALERT}Z)Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchGetSdHeader()Landroid/graphics/Bitmap;
        move-result-object v1
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getParentFragment()Landroidx/fragment/app/Fragment;
        move-result-object v0
        instance-of v2, v0, $SD_CONTAINER
        if-eqz v2, :done
        check-cast v0, $SD_CONTAINER
        invoke-virtual {v0, v1}, $SD_CONTAINER->yiPatchBeginSdTransition(Landroid/graphics/Bitmap;)V
        :done
        nop
    """))
    fragment.methods.add(renderingMethod(SD_BASE, "yiPatchStartSdCover", listOf("Landroid/graphics/Bitmap;"), "V", 8, 1, """
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getParentFragment()Landroidx/fragment/app/Fragment;
        move-result-object v0
        instance-of v1, v0, $SD_CONTAINER
        if-eqz v1, :done
        check-cast v0, $SD_CONTAINER
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v1
        if-eqz v1, :done
        const/4 v2, 0x1
        invoke-virtual {v0, v2, v1}, $SD_CONTAINER->yiPatchSdCoverShow(ILandroid/view/View;)Landroid/view/View;
        move-result-object v2
        if-eqz v2, :done
        if-nez p1, :show_header
        invoke-virtual {v0}, $SD_CONTAINER->yiPatchCaptureSdHeader()Landroid/graphics/Bitmap;
        move-result-object p1
        :show_header
        invoke-virtual {v0, p1}, $SD_CONTAINER->yiPatchShowSdHeader(Landroid/graphics/Bitmap;)V
        invoke-virtual {v0}, $SD_CONTAINER->yiPatchArmSdCoverExpiry()V
        new-instance v3, $SD_EXPIRY
        invoke-direct {v3, v0, v2}, $SD_EXPIRY-><init>(${SD_CONTAINER}Landroid/view/View;)V
        invoke-virtual {v0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v1
        if-eqz v1, :done
        const-wide/16 v4, 0x9c4
        invoke-virtual {v1, v3, v4, v5}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
        :done
        nop
    """))
    fragment.methods.add(renderingMethod(SD_BASE, "yiPatchStopSdCover", emptyList(), "V", 3, 1, """
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getParentFragment()Landroidx/fragment/app/Fragment;
        move-result-object v0
        instance-of v1, v0, $SD_CONTAINER
        if-eqz v1, :done
        check-cast v0, $SD_CONTAINER
        const/4 v1, 0x1
        invoke-virtual {v0, v1}, $SD_CONTAINER->yiPatchSdCoverClearMode(I)V
        :done
        nop
    """))
    // Run after the native setup completes. Never manufacture SD availability,
    // change timestamp/quality, call a cloud button, or retry on failure.
    // On an Activity-origin selection, p3 may have hidden the View on SD Card
    // CTA before the SD callback. Never require that stale view to be visible.
    // Invoke precisely the original rl_upsell_sdcard action, only after the
    // native card result and the exact still-current alert are validated.
    fragment.methods.add(renderingMethod(SD_BASE, "yiPatchTrySdLaunch", emptyList(), "V", 11, 1, """
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v0
        instance-of v1, v0, $SD_ACTIVITY
        if-eqz v1, :done
        check-cast v0, $SD_ACTIVITY
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchHasSdLaunchPending()Z
        move-result v1
        if-eqz v1, :done
        invoke-static {v0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchInitialSdSettled()Z
        move-result v1
        if-nez v1, :settled
        const-string v0, "YIActivitySD"
        const-string v1, "initial SD settling; waiting for scheduled check"
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        goto :done
        :settled
        iget-boolean v1, p0, $SD_BASE->yiPatchCloudPlayable:Z
        if-nez v1, :done
        iget-boolean v1, p0, $SD_BASE->l0:Z
        if-nez v1, :native_busy
        iget-object v1, p0, $SD_BASE->x:$SD_ALERT
        if-eqz v1, :done
        const/4 v3, 0x0
        invoke-virtual {v0, v1, v3}, $SD_ACTIVITY->yiPatchMatchSdTap(${SD_ALERT}Z)Z
        move-result v3
        if-eqz v3, :done
        invoke-virtual {v0}, Landroid/app/Activity;->isFinishing()Z
        move-result v3
        if-nez v3, :done
        invoke-virtual {v0}, Landroid/app/Activity;->hasWindowFocus()Z
        move-result v3
        if-eqz v3, :waiting_view
        sget v3, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
        const/16 v4, 0x1a
        if-lt v3, v4, :lifecycle
        invoke-virtual {v0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
        move-result v3
        if-nez v3, :done
        :lifecycle
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isResumed()Z
        move-result v3
        if-eqz v3, :waiting_view
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isVisible()Z
        move-result v3
        if-eqz v3, :waiting_view
        invoke-static {}, Lcom/ants360/yicamera/mp4recorder/MP4Recorder;->getInstance()Lcom/ants360/yicamera/mp4recorder/MP4Recorder;
        move-result-object v3
        invoke-virtual {v3}, Lcom/ants360/yicamera/mp4recorder/MP4Recorder;->isEncoding()Z
        move-result v3
        if-nez v3, :done
        iget-object v2, p0, $SD_BASE->N:Lgb/d;
        if-eqz v2, :done
        invoke-interface {v2}, Lgb/d;->A0()Z
        move-result v3
        if-eqz v3, :waiting_sd
        invoke-virtual {v1}, $SD_ALERT->getAlertTime()J
        move-result-wide v7
        invoke-static {v7, v8}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
        move-result-object v3
        const-string v4, "YIActivitySD"
        invoke-static {v4, v3}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        invoke-virtual {v0, v7, v8}, $SD_ACTIVITY->yiPatchResolveInitialSdTime(J)J
        move-result-wide v7
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchGetSdHeader()Landroid/graphics/Bitmap;
        move-result-object v3
        const/4 v4, 0x1
        invoke-virtual {v0, v1, v4}, $SD_ACTIVITY->yiPatchMatchSdTap(${SD_ALERT}Z)Z
        move-result v4
        if-eqz v4, :done
        invoke-virtual {p0, v3}, $SD_BASE->yiPatchStartSdCover(Landroid/graphics/Bitmap;)V
        move-wide v3, v7
        const/4 v5, 0x1
        const/4 v6, 0x1
        const-string v0, "YIActivitySD"
        const-string v1, "dispatch native SD action (next line: timestamp ms)"
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        invoke-static {v3, v4}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
        move-result-object v1
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        invoke-interface {v2, v3, v4, v5, v6}, Lgb/d;->q0(JIZ)V
        goto :done
        :waiting_sd
        const-string v0, "YIActivitySD"
        const-string v1, "waiting for SD availability"
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        goto :done
        :waiting_view
        const-string v0, "YIActivitySD"
        const-string v1, "waiting for active alert view"
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        goto :done
        :native_busy
        const-string v0, "YIActivitySD"
        const-string v1, "native alert busy"
        invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
        :done
        nop
    """))
    fragment.methods.add(renderingMethod(SD_BASE, "yiPatchTrySdTap", emptyList(), "V", 8, 1, """
        iget-boolean v0, p0, $SD_BASE->yiPatchCloudPlayable:Z
        if-nez v0, :done
        iget-boolean v0, p0, $SD_BASE->l0:Z
        if-nez v0, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;
        move-result-object v0
        instance-of v1, v0, $SD_ACTIVITY
        if-eqz v1, :done
        check-cast v0, $SD_ACTIVITY
        invoke-static {v0}, $SD_ACTIVITY->yiPatchSdAutoplayEnabled(Landroid/content/Context;)Z
        move-result v1
        if-eqz v1, :done
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchHasSdLaunchPending()Z
        move-result v1
        if-eqz v1, :normal
        invoke-virtual {p0}, $SD_BASE->yiPatchTrySdLaunch()V
        goto :done
        :normal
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
        # Check the matching alert token before laying a cover over this
        # exact native SD action; readiness may follow one UI pass later.
        const/4 v3, 0x0
        invoke-virtual {v0, v1, v3}, $SD_ACTIVITY->yiPatchMatchSdTap(${SD_ALERT}Z)Z
        move-result v3
        if-eqz v3, :done
        invoke-virtual {v0}, $SD_ACTIVITY->yiPatchGetSdHeader()Landroid/graphics/Bitmap;
        move-result-object v3
        invoke-virtual {p0, v3}, $SD_BASE->yiPatchStartSdCover(Landroid/graphics/Bitmap;)V
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isResumed()Z
        move-result v3
        if-eqz v3, :done
        invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isVisible()Z
        move-result v3
        if-eqz v3, :done
        const/4 v3, 0x1
        invoke-virtual {v0, v1, v3}, $SD_ACTIVITY->yiPatchMatchSdTap(${SD_ALERT}Z)Z
        move-result v3
        if-eqz v3, :done
        invoke-virtual {v2}, Landroid/view/View;->performClick()Z
        move-result v3
        if-nez v3, :done
        invoke-virtual {p0}, $SD_BASE->yiPatchStopSdCover()V
        :done
        nop
    """))

    enterAlert.addInstructions(0, """
        invoke-virtual {p0, p2}, $SD_ACTIVITY->yiPatchTraceLaunch($SD_ALERT)V
        invoke-virtual {p0, p2}, $SD_ACTIVITY->yiPatchArmSdLaunch($SD_ALERT)V
        invoke-virtual {p0, p2}, $SD_ACTIVITY->yiPatchBeforeSdAlert($SD_ALERT)V
    """.trimIndent())
    bridge.addInstructions(0, "invoke-direct {p0, p1, p2}, $SD_LIST->yiPatchMarkSdTap(II)V")
    cardReady.addInstructions(21, "invoke-virtual {p0, p1}, $SD_CONTAINER->yiPatchOnSdCardReady(Z)V")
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
    val root = renderingField(task, "root", "Landroid/view/View;", 0x12)
    val launchOnly = renderingField(task, "launchOnly", "Z", 0x12)
    val constructor = renderingMethod(task, "<init>", listOf(owner, "Landroid/view/View;", "Z"), "V", 4, 0x10001, """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p1, p0, $task->fragment:$owner
        iput-object p2, p0, $task->root:Landroid/view/View;
        iput-boolean p3, p0, $task->launchOnly:Z
    """)
    val run = renderingMethod(task, "run", emptyList(), "V", 4, 1, """
        iget-object v0, p0, $task->fragment:$owner
        iget-object v1, p0, $task->root:Landroid/view/View;
        invoke-virtual {v0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v2
        if-ne v1, v2, :done
        iget-boolean v2, p0, $task->launchOnly:Z
        if-eqz v2, :normal
        invoke-virtual {v0}, $owner->yiPatchTrySdLaunch()V
        goto :done
        :normal
        invoke-virtual {v0}, $owner->yiPatchTrySdTap()V
        :done
        nop
    """)
    val preDraw = renderingMethod(task, "onPreDraw", emptyList(), "Z", 4, 1, """
        iget-object v0, p0, $task->root:Landroid/view/View;
        invoke-virtual {v0}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;
        move-result-object v0
        invoke-virtual {v0}, Landroid/view/ViewTreeObserver;->isAlive()Z
        move-result v1
        if-eqz v1, :try
        invoke-virtual {v0, p0}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver${'$'}OnPreDrawListener;)V
        :try
        iget-object v0, p0, $task->fragment:$owner
        iget-object v1, p0, $task->root:Landroid/view/View;
        invoke-virtual {v0}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
        move-result-object v2
        if-ne v1, v2, :run
        invoke-virtual {v0}, $owner->yiPatchEarlyLaunchCover()V
        :run
        invoke-virtual {p0}, $task->run()V
        const/4 v0, 0x1
    """)
    val definition = ImmutableClassDef(task, 0x11, "Ljava/lang/Object;",
        listOf("Ljava/lang/Runnable;", "Landroid/view/ViewTreeObserver\$OnPreDrawListener;"), null,
        emptySet(), listOf(field, root, launchOnly), listOf(constructor, run, preDraw))
    val expiry = SD_EXPIRY
    val containerField = renderingField(expiry, "container", SD_CONTAINER, 0x12)
    val coverField = renderingField(expiry, "cover", "Landroid/view/View;", 0x12)
    val expireConstructor = renderingMethod(expiry, "<init>", listOf(SD_CONTAINER, "Landroid/view/View;"), "V", 3, 0x10001, """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p1, p0, $expiry->container:$SD_CONTAINER
        iput-object p2, p0, $expiry->cover:Landroid/view/View;
    """)
    val expireRun = renderingMethod(expiry, "run", emptyList(), "V", 3, 1, """
        iget-object v0, p0, $expiry->container:$SD_CONTAINER
        iget-object v1, p0, $expiry->cover:Landroid/view/View;
        invoke-virtual {v0, v1}, $SD_CONTAINER->yiPatchSdCoverExpire(Landroid/view/View;)V
    """)
    val expiryDefinition = ImmutableClassDef(expiry, 0x11, "Ljava/lang/Object;", listOf("Ljava/lang/Runnable;"),
        null, emptySet(), listOf(containerField, coverField), listOf(expireConstructor, expireRun))
    val pool = DexPool(Opcodes.forApi(28))
    pool.internClass(definition)
    pool.internClass(expiryDefinition)
    val store = MemoryDataStore()
    try {
        pool.writeTo(store)
        return ByteArrayInputStream(store.data)
    } finally {
        store.close()
    }
}
