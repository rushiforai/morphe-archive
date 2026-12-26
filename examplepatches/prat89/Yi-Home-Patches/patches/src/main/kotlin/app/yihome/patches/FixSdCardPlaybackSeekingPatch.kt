package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.ByteArrayInputStream

private const val SEEK_ACTIVITY = "Lcom/ants360/yicamera/activity/camera/PlayerActivity;"
private const val SEEK_LIST = "Lcom/ants360/yicamera/fragment/PlayerMessageFragment;"
private const val SEEK_BAR = "Lcom/xiaoyi/cloud/newCloud/fragment/AlertCloudSeekbarFragment;"
private const val SEEK_NATIVE_TASK = "Lcom/xiaoyi/cloud/newCloud/fragment/AlertCloudSeekbarFragment\$m;"
private const val SEEK_INTERACTION = "Lcom/xiaoyi/cloud/newCloud/fragment/g0;"
private const val SEEK_TIMELINE = "Lcom/xiaoyi/cloud/widget/AlertCloudHistorySeekBar;"
private const val SEEK_CONTAINER = "Lcom/ants360/yicamera/fragment/PlayerContainerFragment;"
private const val SEEK_TYPE = "Lcom/ants360/yicamera/fragment/PlayerContainerFragment\$PlayerType;"
private const val SEEK_PLAYER = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment;"
private const val SEEK_V2 = "Lcom/ants360/yicamera/fragment/CameraPlayerV2Fragment;"
private const val SEEK_CALLBACK = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment\$r2;"
private const val SEEK_FRAME = "Lcom/tutk/IOTC/AVFrame;"
private const val SEEK_VIDEO = "Lcom/xiaoyi/camera/sdk/AntsVideoPlayer3;"
private const val SEEK_TASK = "Lapp/yihome/extension/SdSeekCheckTask;"
private const val SEEK_BASE = "Lcom/xiaoyi/base/ui/BaseFragment;"
private const val FRAG = "Landroidx/fragment/app/Fragment;"
private const val RUNNABLE = "Ljava/lang/Runnable;"
private const val SEEK_SETTINGS = "Lcom/ants360/yicamera/account/activity/AppSettingActivity;"
private const val SEEK_SWITCH = "Lcom/xiaoyi/base/view/zjSwitch;"
private const val SEEK_LABEL = "Lcom/xiaoyi/base/view/LabelLayout;"
private const val SEEK_NS = "http://schemas.android.com/apk/res/android"
private const val SEEK_PREFS = "yi_home_patch_preferences"
private const val SEEK_KEY = "sd_seeking_enabled"
private const val SEEK_ROW = "yi_home_patch_sd_seeking"
private const val SEEK_TOGGLE = "yi_home_patch_sd_seeking_switch"

// Independent of autoplay and quality selection. All retries use the original
// player seek API and only an interval the native SD timeline says is available.
val fixSdCardPlaybackSeekingPatch = patch(
    name = "Fix SD card playback seeking",
    description = "Adds an App Settings switch for improved SD recording and timeline seeking, timestamp verification, and bounded retries.",
    default = true,
) {
    category("\u200BVideo & Playback")
    compatibleWith(homeUiCompatibility)
    extendWith { sdSeekCheckExtension() }
    execute {
        installSdSeekingSettings()
        fun method(owner: String, name: String, params: String, ret: String, regs: Int, access: Int, count: Int? = null): MutableMethod =
            mutableClassDefBy(owner).methods.singleOrNull {
                it.name == name && it.parameterTypes.joinToString("") == params && it.returnType == ret
            }?.also {
                if (it.implementation?.registerCount != regs || it.accessFlags != access ||
                    (count != null && it.implementation?.instructions?.size != count))
                    throw PatchException("[YI SD seek] Unexpected signature/body: $owner->$name")
            } ?: throw PatchException("[YI SD seek] Missing target: $owner->$name($params)$ret")
        fun callIndex(m: MutableMethod, name: String, owner: String, params: String, ret: String): Int {
            return m.implementation!!.instructions.withIndex().filter { (_, ins) ->
                val r = (ins as? ReferenceInstruction)?.reference as? MethodReference
                r?.definingClass == owner && r.name == name && r.parameterTypes.joinToString("") == params && r.returnType == ret
            }.singleOrNull()?.index ?: throw PatchException("[YI SD seek] Changed call: ${m.name} -> $name")
        }
        fun field(owner: String, name: String, type: String) {
            val cls = mutableClassDefBy(owner)
            if (cls.fields.any { it.name == name }) throw PatchException("[YI SD seek] Duplicate field $name")
            val f = renderingField(owner, name, type, 2)
            cls.fields.add(f)
            cls.instanceFields.add(f)
        }
        fun body(owner: String, name: String, params: List<String>, ret: String, regs: Int, access: Int, code: String) {
            mutableClassDefBy(owner).methods.add(renderingMethod(owner, name, params, ret, regs, access, code))
        }

        val select = method(SEEK_BAR, "S5", "JIZ", "V", 6, 1, 51)
        val switchIndex = callIndex(select, "V5", SEEK_BAR, "Z", "V")
        val taskIndex = callIndex(select, "<init>", SEEK_NATIVE_TASK, "${SEEK_BAR}J", "V")
        val postIndex = callIndex(select, "postDelayed", "Landroid/os/Handler;", "${RUNNABLE}J", "Z")
        if (switchIndex != 8 || taskIndex != 33 || postIndex != 35 ||
            select.implementation!!.instructions[10].opcode != Opcode.RETURN_VOID)
            throw PatchException("[YI SD seek] SD selection branch changed")
        method(SEEK_BAR, "b5", "J", "Ltp/i;", 10, 2, 31)
        val nativeSeek = method(SEEK_CONTAINER, "x2", "J", "I", 4, 1, 8)
        callIndex(nativeSeek, "l3", SEEK_CONTAINER, "J", "I")
        val drag = method(SEEK_PLAYER, "e", "J", "V", 5, 1, 58)
        val dragPost = callIndex(drag, "postDelayed", "Landroid/os/Handler;", "${RUNNABLE}J", "Z")
        // e(J) reuses both argument registers for Handler/Runnable after G3 is
        // assigned. Capture the target immediately after its native iput-wide.
        val dragStore = drag.implementation!!.instructions.withIndex().filter { (_, ins) ->
            val r = (ins as? ReferenceInstruction)?.reference as? FieldReference
            ins.opcode == Opcode.IPUT_WIDE && r?.definingClass == SEEK_PLAYER && r.name == "G3" && r.type == "J"
        }.singleOrNull()?.index ?: throw PatchException("[YI SD seek] Timeline target store changed")
        if (dragStore != 43 || dragPost != 52) throw PatchException("[YI SD seek] Timeline branch changed")
        method(SEEK_PLAYER, "G6", "J", "I", 6, 1, 53)
        method(SEEK_PLAYER, "z", SEEK_FRAME, "V", 8, 2, 42)

        field(SEEK_BAR, "yiPatchNativeSdTask", RUNNABLE)
        field(SEEK_CONTAINER, "yiPatchSdCheckTask", RUNNABLE)
        field(SEEK_CONTAINER, "yiPatchSdTarget", "J")
        field(SEEK_CONTAINER, "yiPatchSdDeadline", "J")
        field(SEEK_CONTAINER, "yiPatchSdNextRetry", "J")
        field(SEEK_CONTAINER, "yiPatchSdRetries", "I")
        field(SEEK_PLAYER, "yiPatchSdBaseline", SEEK_FRAME)
        field(SEEK_CONTAINER, "yiPatchSdFallback", "J")
        field(SEEK_CONTAINER, "yiPatchSdMatchSeen", "Z")
        field(SEEK_CONTAINER, "yiPatchSdAwaitIndex", "Z")
        installSdLoadingPresentation()

        // Keep only the newest native 500ms delayed event action. Do not remove
        // unrelated callbacks/messages from the application's Handler.
        body(SEEK_BAR, "yiPatchCancelNativeSd", emptyList(), "V", 4, 1, """
            iget-object v0, p0, $SEEK_BAR->yiPatchNativeSdTask:$RUNNABLE
            if-eqz v0, :done
            const/4 v1, 0x0
            iput-object v1, p0, $SEEK_BAR->yiPatchNativeSdTask:$RUNNABLE
            invoke-virtual {p0}, $SEEK_BASE->getHandler()Landroid/os/Handler;
            move-result-object v1
            if-eqz v1, :done
            invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V
            :done
            nop
        """)
        body(SEEK_BAR, "yiPatchCancelSdWhenHidden", listOf("Z"), "V", 2, 2, """
            if-eqz p1, :done
            invoke-direct {p0}, $SEEK_BAR->yiPatchClearSdSelection()V
            :done
            nop
        """)
        body(SEEK_BAR, "yiPatchSaveNativeSd", listOf(RUNNABLE), "V", 3, 2, """
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $SEEK_BAR->yiPatchCancelNativeSd()V
            iput-object p1, p0, $SEEK_BAR->yiPatchNativeSdTask:$RUNNABLE
            :done
            nop
        """)
        body(SEEK_BAR, "yiPatchClearSdSelection", emptyList(), "V", 3, 2, """
            invoke-virtual {p0}, $SEEK_BAR->yiPatchCancelNativeSd()V
            iget-object v0, p0, $SEEK_BAR->K0:$SEEK_INTERACTION
            instance-of v1, v0, $SEEK_CONTAINER
            if-eqz v1, :done
            check-cast v0, $SEEK_CONTAINER
            invoke-virtual {v0}, $SEEK_CONTAINER->yiPatchCancelSdRetry()V
            :done
            nop
        """)
        body(SEEK_BAR, "yiPatchSdAvailable", listOf("J"), "Z", 7, 1, """
            const/4 v0, 0x0
            iget-boolean v1, p0, $SEEK_BAR->l:Z
            if-eqz v1, :done
            iget-object v1, p0, $SEEK_BAR->F:$SEEK_TIMELINE
            if-eqz v1, :done
            iget-object v1, p0, $SEEK_BAR->o0:Landroid/widget/ImageView;
            if-eqz v1, :done
            invoke-virtual {v1}, Landroid/view/View;->isSelected()Z
            move-result v1
            if-eqz v1, :done
            invoke-direct {p0, p1, p2}, $SEEK_BAR->b5(J)Ltp/i;
            move-result-object v1
            if-eqz v1, :done
            const/4 v0, 0x1
            :done
            nop
        """)
        // V5 normally uses the old cloud timeline position when switching to SD.
        // Seed it with the requested timestamp without touching the camera state.
        body(SEEK_BAR, "yiPatchSeedSdSelection", listOf("J", "I"), "V", 7, 2, """
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            const/4 v0, 0x1
            if-ne p3, v0, :done
            iget-object v0, p0, $SEEK_BAR->o0:Landroid/widget/ImageView;
            if-eqz v0, :done
            invoke-virtual {v0}, Landroid/view/View;->isSelected()Z
            move-result v0
            if-nez v0, :done
            iget-object v0, p0, $SEEK_BAR->E:$SEEK_TIMELINE
            if-eqz v0, :done
            const/4 v1, 0x0
            invoke-virtual {v0, p1, p2, v1}, $SEEK_TIMELINE->e0(JZ)V
            :done
            nop
        """)
        // The direct SD switch (z=true) can return before dispatching a seek.
        // After the *stock* tab transition, send the same native delayed action
        // only if the requested interval exists and V5 did not already send it.
        body(SEEK_BAR, "yiPatchEnsureSdSelection", listOf("J"), "V", 9, 2, """
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0, p1, p2}, $SEEK_BAR->yiPatchSdAvailable(J)Z
            move-result v0
            if-eqz v0, :done
            iget-object v0, p0, $SEEK_BAR->K0:$SEEK_INTERACTION
            instance-of v1, v0, $SEEK_CONTAINER
            if-eqz v1, :done
            check-cast v0, $SEEK_CONTAINER
            invoke-virtual {v0, p1, p2}, $SEEK_CONTAINER->yiPatchHasSdTarget(J)Z
            move-result v1
            if-nez v1, :done
            invoke-virtual {v0}, $SEEK_CONTAINER->yiPatchCancelSdRetry()V
            invoke-virtual {v0}, $SEEK_CONTAINER->D2()V
            invoke-virtual {p0}, $SEEK_BASE->getHandler()Landroid/os/Handler;
            move-result-object v0
            if-eqz v0, :done
            new-instance v1, $SEEK_NATIVE_TASK
            invoke-direct {v1, p0, p1, p2}, $SEEK_NATIVE_TASK-><init>(${SEEK_BAR}J)V
            invoke-direct {p0, v1}, $SEEK_BAR->yiPatchSaveNativeSd($RUNNABLE)V
            const-wide/16 v2, 0x1f4
            invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
            :done
            nop
        """)

        body(SEEK_CONTAINER, "yiPatchCancelSdRetry", emptyList(), "V", 5, 1, """
            iget-object v2, p0, $SEEK_CONTAINER->yiPatchSdCheckTask:$RUNNABLE
            const/4 v0, 0x0
            iput-object v0, p0, $SEEK_CONTAINER->yiPatchSdCheckTask:$RUNNABLE
            iput-boolean v0, p0, $SEEK_CONTAINER->yiPatchSdAwaitIndex:Z
            const-wide/16 v0, 0x0
            iput-wide v0, p0, $SEEK_CONTAINER->yiPatchSdTarget:J
            iget-object v0, p0, $SEEK_CONTAINER->W:$SEEK_V2
            if-eqz v0, :remove
            invoke-virtual {v0}, $SEEK_PLAYER->yiPatchSdReleaseBaseline()V
            :remove
            const/4 v0, 0x2
            invoke-virtual {p0, v0}, $SEEK_CONTAINER->yiPatchSdCoverClearMode(I)V
            if-eqz v2, :done
            invoke-virtual {p0}, $SEEK_BASE->getHandler()Landroid/os/Handler;
            move-result-object v0
            if-eqz v0, :done
            invoke-virtual {v0, v2}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V
            :done
            nop
        """)
        body(SEEK_CONTAINER, "yiPatchCancelSdWork", emptyList(), "V", 2, 1, """
            invoke-virtual {p0}, $SEEK_CONTAINER->yiPatchCancelSdRetry()V
            iget-object v0, p0, $SEEK_CONTAINER->h:$SEEK_BAR
            if-eqz v0, :done
            invoke-virtual {v0}, $SEEK_BAR->yiPatchCancelNativeSd()V
            :done
            nop
        """)
        body(SEEK_CONTAINER, "yiPatchCancelSdMode", listOf(SEEK_TYPE), "V", 3, 2, """
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            sget-object v0, $SEEK_TYPE->LIVE:$SEEK_TYPE
            if-eq p1, v0, :done
            # ALERT is also the native intermediate state of SD autoplay.
            # W() already installed its mode-1 cover and captured title.
            # Cancel old seek work, but only clear a seek-owned mode-2 cover.
            sget-object v0, $SEEK_TYPE->ALERT:$SEEK_TYPE
            if-ne p1, v0, :other
            const/4 v0, 0x2
            invoke-virtual {p0, v0}, $SEEK_CONTAINER->yiPatchSdCoverClearMode(I)V
            goto :cancel
            :other
            invoke-virtual {p0}, $SEEK_CONTAINER->yiPatchSdCoverClear()V
            :cancel
            invoke-virtual {p0}, $SEEK_CONTAINER->yiPatchCancelSdWork()V
            :done
            nop
        """)
        body(SEEK_CONTAINER, "yiPatchHasSdTarget", listOf("J"), "Z", 6, 1, """
            const/4 v0, 0x0
            iget-wide v1, p0, $SEEK_CONTAINER->yiPatchSdTarget:J
            cmp-long v1, v1, p1
            if-nez v1, :done
            iget-object v1, p0, $SEEK_CONTAINER->yiPatchSdCheckTask:$RUNNABLE
            if-eqz v1, :done
            const/4 v0, 0x1
            :done
            nop
        """)
        // A single native-style cover belongs to the common player container,
        // not to the underlying GL surface. Autoplay may already own this cover;
        // the seek takes ownership without replacing it or restarting its icon.
        body(SEEK_PLAYER, "yiPatchSdHideMask", emptyList(), "V", 4, 1, """
            iget-object v0, p0, $SEEK_PLAYER->U:$SEEK_CALLBACK
            instance-of v1, v0, $SEEK_CONTAINER
            if-eqz v1, :done
            check-cast v0, $SEEK_CONTAINER
            const/4 v1, 0x2
            invoke-virtual {v0, v1}, $SEEK_CONTAINER->yiPatchSdCoverClearMode(I)V
            :done
            nop
        """)
        body(SEEK_PLAYER, "yiPatchSdShowMask", emptyList(), "V", 6, 1, """
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :hide
            invoke-virtual {p0}, $FRAG->isResumed()Z
            move-result v0
            if-eqz v0, :hide
            invoke-virtual {p0}, $FRAG->isHidden()Z
            move-result v0
            if-nez v0, :hide
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            if-eqz v0, :hide
            sget v1, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
            const/16 v2, 0x1a
            if-lt v1, v2, :view
            invoke-virtual {v0}, Landroid/app/Activity;->isInPictureInPictureMode()Z
            move-result v1
            if-nez v1, :hide
            :view
            iget-object v1, p0, $SEEK_PLAYER->v:$SEEK_VIDEO
            if-eqz v1, :hide
            invoke-virtual {v1}, Landroid/view/View;->isShown()Z
            move-result v2
            if-eqz v2, :hide
            invoke-virtual {p0}, $FRAG->getView()Landroid/view/View;
            move-result-object v1
            if-eqz v1, :hide
            iget-object v0, p0, $SEEK_PLAYER->U:$SEEK_CALLBACK
            instance-of v2, v0, $SEEK_CONTAINER
            if-eqz v2, :hide
            check-cast v0, $SEEK_CONTAINER
            const/4 v2, 0x2
            invoke-virtual {v0, v2, v1}, $SEEK_CONTAINER->yiPatchSdCoverShow(ILandroid/view/View;)Landroid/view/View;
            goto :done
            :hide
            invoke-virtual {p0}, $SEEK_PLAYER->yiPatchSdHideMask()V
            :done
            nop
        """)
        // Snapshot the most recent *received frame*, not the seekbar label.
        body(SEEK_PLAYER, "yiPatchSdCaptureBaseline", emptyList(), "V", 2, 1, """
            iget-object v0, p0, $SEEK_PLAYER->N:$SEEK_FRAME
            iput-object v0, p0, $SEEK_PLAYER->yiPatchSdBaseline:$SEEK_FRAME
        """)
        body(SEEK_PLAYER, "yiPatchSdReleaseBaseline", emptyList(), "V", 2, 1, """
            const/4 v0, 0x0
            iput-object v0, p0, $SEEK_PLAYER->yiPatchSdBaseline:$SEEK_FRAME
            invoke-virtual {p0}, $SEEK_PLAYER->yiPatchSdHideMask()V
        """)
        // 0 = no fresh recorded frame, 1 = match, 2 = fresh wrong recording.
        body(SEEK_PLAYER, "yiPatchSdFrameStatus", listOf("J"), "I", 11, 1, """
            const/4 v0, 0x0
            iget-object v1, p0, $SEEK_PLAYER->N:$SEEK_FRAME
            if-eqz v1, :done
            iget-object v2, p0, $SEEK_PLAYER->yiPatchSdBaseline:$SEEK_FRAME
            if-eq v1, v2, :done
            invoke-virtual {v1}, $SEEK_FRAME->isLive()Z
            move-result v2
            if-nez v2, :done
            const/4 v0, 0x2
            invoke-virtual {v1}, $SEEK_FRAME->getTimeStamp()I
            move-result v1
            int-to-long v2, v1
            const-wide/16 v4, 0x3e8
            mul-long/2addr v2, v4
            sub-long/2addr v2, p1
            const-wide/16 v4, -0x1388
            cmp-long v1, v2, v4
            if-ltz v1, :done
            const-wide/16 v4, 0x3a98
            cmp-long v1, v2, v4
            if-gtz v1, :done
            const/4 v0, 0x1
            :done
            nop
        """)
        // G6 rejects a non-ready player. Don't call it while connecting, when
        // there is no camera, during a drag, or while saving a local recording.
        body(SEEK_PLAYER, "yiPatchSdCanSeek", emptyList(), "Z", 4, 1, """
            const/4 v0, 0x0
            iget-object v1, p0, $SEEK_PLAYER->w:Lcom/xiaoyi/camera/sdk/AntsCamera;
            if-eqz v1, :done
            invoke-virtual {v1}, Lcom/xiaoyi/camera/sdk/AntsCamera;->getCameraInfo()Lcom/xiaoyi/camera/sdk/CameraInfo;
            move-result-object v1
            if-eqz v1, :done
            iget-object v1, v1, Lcom/xiaoyi/camera/sdk/CameraInfo;->deviceInfo:Lcom/tutk/IOTC/AVIOCTRLDEFs${'$'}SMsgAVIoctrlDeviceInfoResp;
            if-eqz v1, :done
            iget-byte v1, v1, Lcom/tutk/IOTC/AVIOCTRLDEFs${'$'}SMsgAVIoctrlDeviceInfoResp;->tfstat:B
            const/4 v2, 0x5
            if-eq v1, v2, :done
            iget-boolean v1, p0, $SEEK_PLAYER->L0:Z
            if-nez v1, :done
            iget-boolean v1, p0, $SEEK_PLAYER->H3:Z
            if-nez v1, :done
            invoke-virtual {p0}, $SEEK_PLAYER->B7()Z
            move-result v1
            if-nez v1, :done
            iget v1, p0, $SEEK_PLAYER->o0:I
            const/4 v2, 0x3
            if-eq v1, v2, :ready
            const/4 v2, 0x4
            if-ne v1, v2, :done
            :ready
            const/4 v0, 0x1
            :done
            nop
        """)
        // All state is per container and the posted Runnable is an identity
        // token. No old timeout can retry a newer request.
        // Delay is relative to the original action: 800 ms for the event button;
        // 1800 ms for a timeline drag (stock delays the seek by 1000 ms).
        body(SEEK_CONTAINER, "yiPatchTrackSd", listOf("J", "I"), "V", 12, 1, """
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $SEEK_CONTAINER->yiPatchCancelSdRetry()V
            const-wide/16 v0, 0x0
            cmp-long v2, p1, v0
            if-lez v2, :done
            invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
            move-result-wide v0
            const-wide/16 v2, 0x2710
            sub-long/2addr v0, v2
            cmp-long v2, p1, v0
            if-gez v2, :done
            iget-object v0, p0, $SEEK_CONTAINER->h:$SEEK_BAR
            if-eqz v0, :done
            invoke-virtual {v0, p1, p2}, $SEEK_BAR->yiPatchSdAvailable(J)Z
            move-result v1
            if-nez v1, :ready_index
            # Only an existing autoplay cover from global Activity may wait for metadata.
            iget v1, p0, $SEEK_CONTAINER->yiPatchSdCoverMode:I
            const/4 v2, 0x1
            if-ne v1, v2, :done
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v1
            instance-of v2, v1, $SEEK_ACTIVITY
            if-eqz v2, :done
            check-cast v1, $SEEK_ACTIVITY
            invoke-virtual {v1}, $SEEK_ACTIVITY->yiPatchIsActivityOrigin()Z
            move-result v1
            if-eqz v1, :done
            const/4 v1, 0x1
            goto :index_state
            :ready_index
            const/4 v1, 0x0
            :index_state
            move v6, v1
            invoke-virtual {p0}, $FRAG->isResumed()Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $SEEK_BASE->getHandler()Landroid/os/Handler;
            move-result-object v5
            if-eqz v5, :done
            iget-object v0, p0, $SEEK_CONTAINER->W:$SEEK_V2
            if-eqz v0, :set
            invoke-virtual {v0}, $SEEK_PLAYER->yiPatchSdCaptureBaseline()V
            if-nez v6, :set
            invoke-virtual {v0}, $SEEK_PLAYER->yiPatchSdShowMask()V
            :set
            iput-boolean v6, p0, $SEEK_CONTAINER->yiPatchSdAwaitIndex:Z
            if-eqz v6, :target
            const/4 v0, 0x2
            iput v0, p0, $SEEK_CONTAINER->yiPatchSdCoverMode:I
            const-string v0, "YIActivitySD"
            const-string v1, "holding shared loader while SD index is pending"
            invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
            :target
            iput-wide p1, p0, $SEEK_CONTAINER->yiPatchSdTarget:J
            const/4 v0, 0x0
            iput v0, p0, $SEEK_CONTAINER->yiPatchSdRetries:I
            iput-boolean v0, p0, $SEEK_CONTAINER->yiPatchSdMatchSeen:Z
            invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
            move-result-wide v0
            const-wide/16 v2, 0x2ee0
            add-long v2, v0, v2
            iput-wide v2, p0, $SEEK_CONTAINER->yiPatchSdDeadline:J
            int-to-long v2, p3
            add-long/2addr v0, v2
            iput-wide v0, p0, $SEEK_CONTAINER->yiPatchSdNextRetry:J
            const-wide/16 v2, 0xa8c
            add-long/2addr v0, v2
            iput-wide v0, p0, $SEEK_CONTAINER->yiPatchSdFallback:J
            new-instance v4, $SEEK_TASK
            invoke-direct {v4, p0}, $SEEK_TASK-><init>($SEEK_CONTAINER)V
            iput-object v4, p0, $SEEK_CONTAINER->yiPatchSdCheckTask:$RUNNABLE
            const-wide/16 v0, 0xc8
            invoke-virtual {v5, v4, v0, v1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
            :done
            nop
        """)
        body(SEEK_CONTAINER, "yiPatchCheckSd", listOf(RUNNABLE), "V", 12, 1, """
            iget-object v0, p0, $SEEK_CONTAINER->yiPatchSdCheckTask:$RUNNABLE
            if-ne v0, p1, :done
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :cancel
            invoke-virtual {p0}, $FRAG->isResumed()Z
            move-result v0
            if-eqz v0, :cancel
            invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J
            move-result-wide v4
            iget-wide v0, p0, $SEEK_CONTAINER->yiPatchSdDeadline:J
            cmp-long v0, v4, v0
            if-gez v0, :cancel
            iget-wide v2, p0, $SEEK_CONTAINER->yiPatchSdTarget:J
            iget-object v0, p0, $SEEK_CONTAINER->h:$SEEK_BAR
            if-eqz v0, :cancel
            invoke-virtual {v0, v2, v3}, $SEEK_BAR->yiPatchSdAvailable(J)Z
            move-result v0
            if-nez v0, :index_ready
            iget-boolean v0, p0, $SEEK_CONTAINER->yiPatchSdAwaitIndex:Z
            if-nez v0, :again
            goto :cancel
            :index_ready
            const/4 v0, 0x0
            iput-boolean v0, p0, $SEEK_CONTAINER->yiPatchSdAwaitIndex:Z
            iget-object v0, p0, $SEEK_CONTAINER->Z:$SEEK_TYPE
            sget-object v1, $SEEK_TYPE->LIVE:$SEEK_TYPE
            if-ne v0, v1, :cancel
            iget-object v6, p0, $SEEK_CONTAINER->W:$SEEK_V2
            if-eqz v6, :again
            invoke-virtual {v6}, $FRAG->isResumed()Z
            move-result v0
            if-eqz v0, :again
            invoke-virtual {v6}, $SEEK_PLAYER->yiPatchSdShowMask()V
            invoke-virtual {v6, v2, v3}, $SEEK_PLAYER->yiPatchSdFrameStatus(J)I
            move-result v7
            const/4 v0, 0x1
            if-ne v7, v0, :wait_retry
            iget-boolean v1, p0, $SEEK_CONTAINER->yiPatchSdMatchSeen:Z
            if-nez v1, :confirmed
            iput-boolean v0, p0, $SEEK_CONTAINER->yiPatchSdMatchSeen:Z
            goto :again
            :confirmed
            const-string/jumbo v0, "YISdSeek"
            const-string/jumbo v1, "Playback timestamp confirmed"
            invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
            goto :cancel
            :wait_retry
            const/4 v0, 0x0
            iput-boolean v0, p0, $SEEK_CONTAINER->yiPatchSdMatchSeen:Z
            iget-wide v0, p0, $SEEK_CONTAINER->yiPatchSdNextRetry:J
            cmp-long v0, v4, v0
            if-ltz v0, :again
            const/4 v0, 0x2
            if-eq v7, v0, :retry_ready
            iget-wide v0, p0, $SEEK_CONTAINER->yiPatchSdFallback:J
            cmp-long v0, v4, v0
            if-ltz v0, :again
            :retry_ready
            iget v7, p0, $SEEK_CONTAINER->yiPatchSdRetries:I
            const/4 v0, 0x2
            if-ge v7, v0, :again
            invoke-virtual {v6}, $SEEK_PLAYER->yiPatchSdCanSeek()Z
            move-result v0
            if-eqz v0, :again
            invoke-virtual {v6}, $SEEK_PLAYER->yiPatchSdCaptureBaseline()V
            invoke-virtual {v6, v2, v3}, $SEEK_PLAYER->G6(J)I
            move-result v0
            const/4 v1, -0x2
            if-eq v0, v1, :cancel
            add-int/lit8 v7, v7, 0x1
            iput v7, p0, $SEEK_CONTAINER->yiPatchSdRetries:I
            const-wide/16 v0, 0x7d0
            add-long v0, v4, v0
            iput-wide v0, p0, $SEEK_CONTAINER->yiPatchSdNextRetry:J
            const-wide/16 v0, 0xdac
            add-long/2addr v4, v0
            iput-wide v4, p0, $SEEK_CONTAINER->yiPatchSdFallback:J
            const-string/jumbo v0, "YISdSeek"
            const-string/jumbo v1, "Retrying native SD seek"
            invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
            :again
            iget-object v0, p0, $SEEK_CONTAINER->yiPatchSdCheckTask:$RUNNABLE
            if-ne v0, p1, :done
            invoke-virtual {p0}, $SEEK_BASE->getHandler()Landroid/os/Handler;
            move-result-object v0
            if-eqz v0, :cancel
            const-wide/16 v2, 0xc8
            invoke-virtual {v0, p1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
            goto :done
            :cancel
            invoke-virtual {p0}, $SEEK_CONTAINER->yiPatchCancelSdRetry()V
            :done
            nop
        """)

        body(SEEK_PLAYER, "yiPatchCancelSdFromPlayer", emptyList(), "V", 3, 2, """
            iget-object v0, p0, $SEEK_PLAYER->U:$SEEK_CALLBACK
            instance-of v1, v0, $SEEK_CONTAINER
            if-eqz v1, :done
            check-cast v0, $SEEK_CONTAINER
            invoke-virtual {v0}, $SEEK_CONTAINER->yiPatchCancelSdWork()V
            :done
            nop
        """)
        body(SEEK_PLAYER, "yiPatchTrackSdTimeline", listOf("J"), "V", 5, 2, """
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            iget-object v0, p0, $SEEK_PLAYER->U:$SEEK_CALLBACK
            instance-of v1, v0, $SEEK_CONTAINER
            if-eqz v1, :done
            check-cast v0, $SEEK_CONTAINER
            invoke-virtual {v0}, $SEEK_CONTAINER->yiPatchCancelSdWork()V
            const/16 v1, 0x708
            invoke-virtual {v0, p1, p2, v1}, $SEEK_CONTAINER->yiPatchTrackSd(JI)V
            :done
            nop
        """)
        body(SEEK_PLAYER, "yiPatchCancelSdOnDrag", listOf("Z"), "V", 2, 2, """
            if-eqz p1, :done
            invoke-direct {p0}, $SEEK_PLAYER->yiPatchCancelSdFromPlayer()V
            :done
            nop
        """)
        body(SEEK_PLAYER, "yiPatchCancelSdOnPauseClick", listOf("Landroid/view/View;"), "V", 4, 2, """
            invoke-virtual {p1}, Landroid/view/View;->getId()I
            move-result v0
            sget v1, Lcom/ants360/yicamera/R${'$'}id;->ivPlayPause:I
            if-eq v0, v1, :cancel
            sget v1, Lcom/ants360/yicamera/R${'$'}id;->ivPlayPause1:I
            if-ne v0, v1, :done
            :cancel
            invoke-direct {p0}, $SEEK_PLAYER->yiPatchCancelSdFromPlayer()V
            :done
            nop
        """)

        // A list selection may fetch alert metadata asynchronously before A3.
        // Cancel immediately, not only after the new Alert fragment appears.
        // Do not touch the autoplay bridge l3 or its independent one-shot token.
        body(SEEK_ACTIVITY, "yiPatchCancelSdForSelection", emptyList(), "V", 2, 1, """
            invoke-static {p0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            iget-object v0, p0, $SEEK_ACTIVITY->q:$SEEK_CONTAINER
            if-eqz v0, :done
            invoke-virtual {v0}, $SEEK_CONTAINER->yiPatchSdCoverClear()V
            invoke-virtual {v0}, $SEEK_CONTAINER->yiPatchCancelSdWork()V
            :done
            nop
        """)
        body(SEEK_LIST, "yiPatchCancelSdListSelection", emptyList(), "V", 3, 2, """
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            instance-of v1, v0, $SEEK_ACTIVITY
            if-eqz v1, :done
            check-cast v0, $SEEK_ACTIVITY
            invoke-virtual {v0}, $SEEK_ACTIVITY->yiPatchCancelSdForSelection()V
            :done
            nop
        """)
        method(SEEK_LIST, "J3", "II", "V", 7, 2, 109).addInstructions(0, "invoke-direct {p0}, $SEEK_LIST->yiPatchCancelSdListSelection()V")

        // A deep link into the camera Activity is different from Home: B
        // retains the original event timestamp. Repair only that list flow
        // when the seeking option is active. The native C3 counted improvements
        // to the nearest distance instead of actual row indices, and its
        // notifyDataSetInvalidated resets ListView's scroll state.
        val activityScroll = method(SEEK_LIST, "T3", "JZ", "V", 4, 1, 10)
        val positionCall = callIndex(activityScroll, "C3", SEEK_LIST, "J", "I")
        if (positionCall != 2) throw PatchException("[YI SD seek] Activity list position call changed")
        method(SEEK_LIST, "C3", "J", "I", 14, 2, 77)
        val listMerge = method(SEEK_LIST, "L3", "Ljava/util/List;Ljava/lang/String;Ljava/lang/String;", "V", 20, 2, 294)
        val dayReload = method(SEEK_LIST, "S3", "J", "V", 12, 1, 143)
        if (callIndex(listMerge, "notifyDataSetChanged", "Lcom/ants360/yicamera/adapter/SectionedBaseAdapter;", "", "V") != 234 ||
            listMerge.implementation!!.instructions[293].opcode != Opcode.RETURN_VOID)
            throw PatchException("[YI SD seek] Activity list merge changed")
        field(SEEK_LIST, "yiPatchActivityListTarget", "J")
        field(SEEK_LIST, "yiPatchActivityListReload", "Z")
        field(SEEK_LIST, "yiPatchActivityListAnchored", "Z")
        val adapter = "Lcom/ants360/yicamera/fragment/PlayerMessageFragment\$ListViewAdapter;"
        val group = "Lcom/xiaoyi/cloud/newCloud/bean/c;"
        val item = "Lcom/xiaoyi/cloud/newCloud/bean/a;"
        body(SEEK_LIST, "yiPatchActivityListPosition", listOf("J"), "I", 15, 2, """
            iget-wide v0, p0, $SEEK_LIST->B:J
            const-wide/16 v2, 0x0
            cmp-long v0, v0, v2
            if-lez v0, :stock
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :stock
            iget-object v1, p0, $SEEK_LIST->o:Ljava/util/List;
            if-eqz v1, :stock
            invoke-static {p1, p2}, Lcom/ants360/yicamera/util/f0;->I(J)Ljava/lang/String;
            move-result-object v2
            const/4 v0, -0x1
            if-eqz v2, :done
            const/4 v3, 0x0
            # Initialize the wide distance before every path into :refresh.
            const-wide/16 v7, -0x1
            invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
            move-result-object v1
            :groups
            invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
            move-result v4
            if-eqz v4, :refresh
            invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v4
            check-cast v4, $group
            iget-object v5, v4, $group->a:Ljava/lang/String;
            iget-object v4, v4, $group->b:Ljava/util/List;
            if-eqz v4, :groups
            invoke-virtual {v2, v5}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
            move-result v5
            if-nez v5, :matched_day
            invoke-interface {v4}, Ljava/util/List;->size()I
            move-result v4
            add-int/2addr v3, v4
            add-int/lit8 v3, v3, 0x1
            goto :groups
            :matched_day
            invoke-interface {v4}, Ljava/util/List;->size()I
            move-result v5
            const/4 v6, 0x0
            :rows
            if-ge v6, v5, :refresh
            invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;
            move-result-object v9
            instance-of v10, v9, $item
            if-eqz v10, :next
            check-cast v9, $item
            invoke-interface {v9}, $item->getAlertTime()J
            move-result-wide v9
            sub-long/2addr v9, p1
            invoke-static {v9, v10}, Ljava/lang/Math;->abs(J)J
            move-result-wide v9
            if-ltz v0, :better
            cmp-long v11, v9, v7
            if-gez v11, :next
            :better
            move-wide v7, v9
            # One preceding adapter slot, like the Home native anchor, so
            # the floating day header cannot cover the target row.
            add-int v0, v3, v6
            const-wide/16 v9, 0x0
            cmp-long v11, v7, v9
            if-eqz v11, :refresh
            :next
            add-int/lit8 v6, v6, 0x1
            goto :rows
            :refresh
            if-ltz v0, :notify
            # A native follow-up may carry the original launch minus one hour.
            # Never substitute a nearest unrelated row for this non-exact callback.
            const-wide/16 v9, 0x1770
            cmp-long v11, v7, v9
            if-lez v11, :accept_target
            iget-wide v9, p0, $SEEK_LIST->B:J
            const-wide/32 v4, 0x36ee80
            sub-long/2addr v9, v4
            cmp-long v11, v9, p1
            if-nez v11, :accept_target
            const-string v4, "YIActivitySD"
            const-string v5, "ignored unmatched origin-minus-hour list callback"
            invoke-static {v4, v5}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
            const/4 v0, -0x1
            goto :done
            :accept_target
            iput-wide p1, p0, $SEEK_LIST->yiPatchActivityListTarget:J
            # Keep the selected row visible, including preceding rows on initial load.
            iget-object v4, p0, $SEEK_LIST->i:Lcom/ants360/yicamera/view/PinnedHeaderListView;
            if-eqz v4, :notify
            invoke-virtual {v4}, Landroid/widget/AdapterView;->getFirstVisiblePosition()I
            move-result v5
            invoke-virtual {v4}, Landroid/widget/AdapterView;->getLastVisiblePosition()I
            move-result v6
            iget-boolean v7, p0, $SEEK_LIST->yiPatchActivityListAnchored:Z
            if-eqz v7, :initial
            iget-boolean v7, p0, $SEEK_LIST->yiPatchActivityListReload:Z
            if-nez v7, :initial
            # Match native T3 selection behavior on each explicit event.
            goto :notify
            :initial
            const/4 v7, 0x1
            iput-boolean v7, p0, $SEEK_LIST->yiPatchActivityListAnchored:Z
            invoke-virtual {v4}, Landroid/view/ViewGroup;->getChildCount()I
            move-result v7
            add-int/lit8 v7, v7, -0x2
            const/4 v8, 0x3
            invoke-static {v7, v8}, Ljava/lang/Math;->max(II)I
            move-result v7
            :offset
            const/4 v8, 0x0
            invoke-static {v7, v8}, Ljava/lang/Math;->max(II)I
            move-result v7
            sub-int/2addr v0, v7
            invoke-static {v0, v8}, Ljava/lang/Math;->max(II)I
            move-result v0
            :notify
            const-string v4, "YIActivitySD"
            const-string v5, "list requested anchor (next line: adapter index)"
            invoke-static {v4, v5}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
            invoke-static {v0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;
            move-result-object v5
            invoke-static {v4, v5}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
            iget-object v1, p0, $SEEK_LIST->j:$adapter
            if-eqz v1, :done
            invoke-virtual {v1}, Lcom/ants360/yicamera/adapter/SectionedBaseAdapter;->notifyDataSetChanged()V
            goto :done
            :stock
            invoke-direct {p0, p1, p2}, $SEEK_LIST->C3(J)I
            move-result v0
            :done
            nop
        """)
        body(SEEK_LIST, "yiPatchTraceList", listOf("J"), "V", 8, 2, """
            const-string v0, "YIActivitySD"
            const-string v1, "dev.7 T3 entry: origin timestamp, target timestamp, first/last visible"
            invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            iget-wide v1, p0, $SEEK_LIST->B:J
            invoke-static {v1, v2}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
            move-result-object v1
            invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            invoke-static {p1, p2}, Ljava/lang/Long;->toString(J)Ljava/lang/String;
            move-result-object v1
            invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            iget-object v3, p0, $SEEK_LIST->i:Lcom/ants360/yicamera/view/PinnedHeaderListView;
            if-eqz v3, :done
            invoke-virtual {v3}, Landroid/widget/AdapterView;->getFirstVisiblePosition()I
            move-result v1
            invoke-static {v1}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;
            move-result-object v1
            invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            invoke-virtual {v3}, Landroid/widget/AdapterView;->getLastVisiblePosition()I
            move-result v1
            invoke-static {v1}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;
            move-result-object v1
            invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
            :done
            nop
        """)
        activityScroll.replaceInstruction(positionCall, "invoke-direct {p0, p1, p2}, $SEEK_LIST->yiPatchActivityListPosition(J)I")
        activityScroll.addInstructions(0, "invoke-direct {p0, p1, p2}, $SEEK_LIST->yiPatchTraceList(J)V")

        // A subsequent native date refresh clears the adapter and can undo
        // the first selection. Re-anchor exactly once after the new data is
        // merged; never do this on passive pagination or a different day.
        body(SEEK_LIST, "yiPatchRememberActivityListDay", listOf("J"), "V", 9, 2, """
            const/4 v0, 0x0
            iput-boolean v0, p0, $SEEK_LIST->yiPatchActivityListReload:Z
            iget-wide v0, p0, $SEEK_LIST->B:J
            const-wide/16 v2, 0x0
            cmp-long v4, v0, v2
            if-lez v4, :done
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v4
            invoke-static {v4}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v4
            if-eqz v4, :done
            iget-wide v4, p0, $SEEK_LIST->yiPatchActivityListTarget:J
            cmp-long v2, v4, v2
            if-lez v2, :compare
            move-wide v4, v0
            :compare
            const-wide/16 v0, 0x3e8
            mul-long/2addr v0, p1
            invoke-static {v0, v1}, Lcom/ants360/yicamera/util/f0;->I(J)Ljava/lang/String;
            move-result-object v0
            invoke-static {v4, v5}, Lcom/ants360/yicamera/util/f0;->I(J)Ljava/lang/String;
            move-result-object v1
            if-eqz v0, :done
            invoke-virtual {v0, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :done
            iput-wide v4, p0, $SEEK_LIST->yiPatchActivityListTarget:J
            const/4 v0, 0x1
            iput-boolean v0, p0, $SEEK_LIST->yiPatchActivityListReload:Z
            :done
            nop
        """)
        body(SEEK_LIST, "yiPatchRestoreActivityList", emptyList(), "V", 7, 2, """
            iget-boolean v0, p0, $SEEK_LIST->yiPatchActivityListReload:Z
            if-eqz v0, :done
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            iget-wide v0, p0, $SEEK_LIST->yiPatchActivityListTarget:J
            invoke-direct {p0, v0, v1}, $SEEK_LIST->w3(J)Landroid/util/Pair;
            move-result-object v2
            if-eqz v2, :done
            iget-object v2, v2, Landroid/util/Pair;->second:Ljava/lang/Object;
            check-cast v2, Ljava/lang/Integer;
            invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I
            move-result v2
            if-ltz v2, :done
            const/4 v2, 0x0
            invoke-virtual {p0, v0, v1, v2}, $SEEK_LIST->T3(JZ)V
            iput-boolean v2, p0, $SEEK_LIST->yiPatchActivityListReload:Z
            const-string v0, "YIActivitySD"
            const-string v1, "list anchor restored after data merge"
            invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
            :done
            nop
        """)
        dayReload.addInstructions(0, "invoke-direct {p0, p1, p2}, $SEEK_LIST->yiPatchRememberActivityListDay(J)V")
        // Use invoke-direct/range so the high p0 register is valid; the
        // native method has 20 registers and p0 is v16.
        listMerge.addInstructions(293, "invoke-direct/range {p0 .. p0}, $SEEK_LIST->yiPatchRestoreActivityList()V")

        // SD mode can be entered before recording ranges are populated.
        // List sync must not be conditional on the b5 recording map.
        // Actual playback retries still require b5, unchanged.
        body(SEEK_BAR, "yiPatchIsSdListMode", emptyList(), "Z", 3, 1, """
            const/4 v0, 0x0
            iget-boolean v1, p0, $SEEK_BAR->l:Z
            if-eqz v1, :done
            iget-object v1, p0, $SEEK_BAR->o0:Landroid/widget/ImageView;
            if-eqz v1, :done
            invoke-virtual {v1}, Landroid/view/View;->isSelected()Z
            move-result v1
            if-eqz v1, :done
            invoke-virtual {p0}, $SEEK_BAR->y5()Z
            move-result v0
            :done
            nop
        """)

        // The global Activity launch leaves the Alert thumbnail highlighted
        // even when an eligible SD request starts. Use the same callback
        // the Home player uses, once per native SD dispatch, not per retry.
        body(SEEK_ACTIVITY, "yiPatchIsActivityOrigin", emptyList(), "Z", 6, 1, """
            iget-wide v0, p0, $SEEK_ACTIVITY->a0:J
            const-wide/16 v2, 0x0
            cmp-long v0, v0, v2
            if-lez v0, :no
            const/4 v0, 0x1
            goto :done
            :no
            const/4 v0, 0x0
            :done
            nop
        """)
        body(SEEK_ACTIVITY, "yiPatchSyncActivitySdList", listOf("J"), "V", 7, 1, """
            iget-wide v0, p0, $SEEK_ACTIVITY->a0:J
            const-wide/16 v2, 0x0
            cmp-long v0, v0, v2
            if-lez v0, :done
            cmp-long v0, p1, v2
            if-lez v0, :done
            invoke-static {p0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p0, p1, p2}, $SEEK_ACTIVITY->m(J)V
            const-string v0, "YIActivitySD"
            const-string v1, "SD list synchronized"
            invoke-static {v0, v1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
            :done
            nop
        """)
        body(SEEK_CONTAINER, "yiPatchSyncActivitySdList", listOf("J"), "V", 5, 1, """
            iget-object v0, p0, $SEEK_CONTAINER->h:$SEEK_BAR
            if-eqz v0, :done
            invoke-virtual {v0}, $SEEK_BAR->yiPatchIsSdListMode()Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            instance-of v1, v0, $SEEK_ACTIVITY
            if-eqz v1, :done
            check-cast v0, $SEEK_ACTIVITY
            invoke-virtual {v0, p1, p2}, $SEEK_ACTIVITY->yiPatchSyncActivitySdList(J)V
            :done
            nop
        """)
        body(SEEK_CONTAINER, "yiPatchTrackSdEvent", listOf("J"), "V", 7, 1, """
            invoke-virtual {p0}, $FRAG->getActivity()Landroidx/fragment/app/FragmentActivity;
            move-result-object v0
            invoke-static {v0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
            move-result v0
            if-eqz v0, :track
            invoke-virtual {p0}, $FRAG->isResumed()Z
            move-result v0
            if-eqz v0, :track
            # The first switch from Alert to Live is synchronized by C3,
            # after O1 has cleared the cloud thumbnail. Subsequent seeks while
            # already LIVE synchronize here, once per native x2 dispatch.
            iget-object v0, p0, $SEEK_CONTAINER->Z:$SEEK_TYPE
            sget-object v1, $SEEK_TYPE->LIVE:$SEEK_TYPE
            if-ne v0, v1, :track
            invoke-virtual {p0, p1, p2}, $SEEK_CONTAINER->yiPatchSyncActivitySdList(J)V
            :track
            const/16 v0, 0x320
            invoke-virtual {p0, p1, p2, v0}, $SEEK_CONTAINER->yiPatchTrackSd(JI)V
        """)
        val liveEnter = method(SEEK_CONTAINER, "C3", "Ljava/lang/String;JLcom/xiaoyi/cloud/widget/AlertCloudHistorySeekBar;", "V", 10, 1, 148)
        if (callIndex(liveEnter, "O1", SEEK_ACTIVITY, "", "V") != 68)
            throw PatchException("[YI SD seek] Activity live transition changed")
        liveEnter.addInstructions(69, "invoke-virtual {p0, p2, p3}, $SEEK_CONTAINER->yiPatchSyncActivitySdList(J)V")
        // Insert from high to low so the original register/index checks remain valid.
        select.addInstructions(taskIndex + 1, "invoke-direct {p0, v5}, $SEEK_BAR->yiPatchSaveNativeSd($RUNNABLE)V")
        select.addInstructions(switchIndex + 2, "invoke-direct {p0, p1, p2}, $SEEK_BAR->yiPatchEnsureSdSelection(J)V")
        select.addInstructions(0, """
            invoke-direct {p0}, $SEEK_BAR->yiPatchClearSdSelection()V
            invoke-direct {p0, p1, p2, p3}, $SEEK_BAR->yiPatchSeedSdSelection(JI)V
        """.trimIndent())
        nativeSeek.addInstructions(0, "invoke-virtual {p0, p1, p2}, $SEEK_CONTAINER->yiPatchTrackSdEvent(J)V")
        drag.addInstructions(dragStore + 1, "invoke-direct {p0, p1, p2}, $SEEK_PLAYER->yiPatchTrackSdTimeline(J)V")

        for (m in listOf(
            method(SEEK_BAR, "D", "", "V", 7, 2, 53),
            method(SEEK_BAR, "Q5", "", "V", 8, 2, 139),
            method(SEEK_BAR, "G5", "I", "V", 10, 4098, 236),
            method(SEEK_BAR, "onPause", "", "V", 1, 1, 3),
            method(SEEK_BAR, "onDestroyView", "", "V", 2, 1, 11)
        )) m.addInstructions(0, "invoke-direct {p0}, $SEEK_BAR->yiPatchClearSdSelection()V")
        method(SEEK_BAR, "onHiddenChanged", "Z", "V", 3, 1).addInstructions(0, "invoke-direct {p0, p1}, $SEEK_BAR->yiPatchCancelSdWhenHidden(Z)V")
        for (m in listOf(
            method(SEEK_CONTAINER, "A3", "Ljava/lang/String;Lcom/ants360/yicamera/alert/Alert;I", "V", 8, 1, 107),
            method(SEEK_CONTAINER, "D3", "Ljava/lang/String;$SEEK_TIMELINE", "V", 5, 1, 3),
            method(SEEK_CONTAINER, "e2", "J", "V", 5, 1, 28),
            method(SEEK_CONTAINER, "onDestroyView", "", "V", 1, 1, 3)
        )) m.addInstructions(0, "invoke-virtual {p0}, $SEEK_CONTAINER->yiPatchCancelSdWork()V")
        method(SEEK_CONTAINER, "Y3", SEEK_TYPE, "V", 5, 2, 45).addInstructions(0, "invoke-direct {p0, p1}, $SEEK_CONTAINER->yiPatchCancelSdMode($SEEK_TYPE)V")
        method(SEEK_PLAYER, "d", "Z", "V", 2, 1, 2).addInstructions(0, "invoke-direct {p0, p1}, $SEEK_PLAYER->yiPatchCancelSdOnDrag(Z)V")
        method(SEEK_PLAYER, "X7", "", "V", 11, 1, 88).addInstructions(0, "invoke-direct {p0}, $SEEK_PLAYER->yiPatchCancelSdFromPlayer()V")
        method(SEEK_PLAYER, "onClick", "Landroid/view/View;", "V", 8, 1).addInstructions(0, "invoke-direct {p0, p1}, $SEEK_PLAYER->yiPatchCancelSdOnPauseClick(Landroid/view/View;)V")
        method(SEEK_PLAYER, "onDestroyView", "", "V", 9, 1).addInstructions(0, "invoke-virtual {p0}, $SEEK_PLAYER->yiPatchSdHideMask()V")
        homeUiLog.info("[YI SD seek] 200ms verification; early retry on wrong frames; shared native-style loading cover; 2 attempts / 12s")
    }
}

private fun installSdSeekingSettings() {
    addMorpheSettingsRows(MorpheSettingRow(SEEK_ROW, "Fix SD card playback seeking"))
    val activity = mutableClassDefBy(SEEK_ACTIVITY)
    activity.methods.add(renderingMethod(SEEK_ACTIVITY, "yiPatchSdSeekingEnabled",
        listOf("Landroid/content/Context;"), "Z", 4, 9, """
        const/4 v0, 0x0
        if-eqz p0, :done
        const-string/jumbo v1, "$SEEK_PREFS"
        invoke-virtual {p0, v1, v0}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v1
        const-string/jumbo v2, "$SEEK_KEY"
        const/4 v0, 0x1
        invoke-interface {v1, v2, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
        move-result v0
        :done
        nop
    """))
    val settings = mutableClassDefBy(SEEK_SETTINGS)
    settings.methods.add(renderingMethod(SEEK_SETTINGS, "yiPatchInitSdSeeking", emptyList(), "V", 5, 1, """
        invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
        move-result-object v0
        invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;
        move-result-object v0
        const-string/jumbo v1, "$SEEK_ROW"
        invoke-virtual {v0, v1}, Landroid/view/View;->findViewWithTag(Ljava/lang/Object;)Landroid/view/View;
        move-result-object v0
        instance-of v1, v0, $SEEK_LABEL
        if-eqz v1, :done
        check-cast v0, $SEEK_LABEL
        invoke-virtual {v0}, $SEEK_LABEL->getIndicatorView()Landroid/view/View;
        move-result-object v2
        instance-of v1, v2, $SEEK_SWITCH
        if-eqz v1, :done
        check-cast v2, $SEEK_SWITCH
        const-string/jumbo v1, "$SEEK_TOGGLE"
        invoke-virtual {v2, v1}, Landroid/view/View;->setTag(Ljava/lang/Object;)V
        const-string/jumbo v1, "Fix SD card playback seeking"
        invoke-virtual {v2, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V
        invoke-static {p0}, $SEEK_ACTIVITY->yiPatchSdSeekingEnabled(Landroid/content/Context;)Z
        move-result v1
        invoke-virtual {v2, v1}, $SEEK_SWITCH->setChecked(Z)V
        const/4 v1, 0x0
        invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
        invoke-virtual {p0}, $SEEK_SETTINGS->$MORPHE_SETTINGS_SHOW()V
        :done
        nop
    """))
    val nativeSwitch = mutableClassDefBy(SEEK_SWITCH)
    nativeSwitch.methods.add(renderingMethod(SEEK_SWITCH, "yiPatchToggleSdSeeking", emptyList(), "V", 5, 1, """
        const-string/jumbo v0, "$SEEK_TOGGLE"
        invoke-virtual {p0}, Landroid/view/View;->getTag()Ljava/lang/Object;
        move-result-object v1
        invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :done
        invoke-virtual {p0}, $SEEK_SWITCH->c()Z
        move-result v3
        invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v0
        const-string/jumbo v1, "$SEEK_PREFS"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
        move-result-object v0
        const-string/jumbo v1, "$SEEK_KEY"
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
        ins.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == SEEK_SWITCH &&
            ref.name == "setChecked" && ref.parameterTypes.joinToString("") == "Z" && ref.returnType == "V"
    }
    if (touch.implementation!!.registerCount != 3 || touch.implementation!!.instructions.size !in 17..22 || touchSites.size != 1)
        throw PatchException("[YI SD seek] Native switch changed")
    val create = settings.methods.single { it.name == "onCreate" &&
        it.parameterTypes.joinToString("") == "Landroid/os/Bundle;" && it.returnType == "V" }
    val initSites = create.implementation!!.instructions.withIndex().filter { (_, ins) ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ins.opcode == Opcode.INVOKE_DIRECT && ref?.definingClass == SEEK_SETTINGS &&
            ref.name == "initView" && ref.parameterTypes.isEmpty() && ref.returnType == "V"
    }
    if (create.implementation!!.registerCount != 2 || create.implementation!!.instructions.size !in 19..24 || initSites.size != 1)
        throw PatchException("[YI SD seek] App Settings changed")
    touch.addInstructions(touchSites.single().index + 1, "invoke-virtual {p0}, $SEEK_SWITCH->yiPatchToggleSdSeeking()V")
    create.addInstructions(initSites.single().index + 1, "invoke-virtual {p0}, $SEEK_SETTINGS->yiPatchInitSdSeeking()V")
}

private fun sdSeekCheckExtension(): ByteArrayInputStream {
    val field = renderingField(SEEK_TASK, "container", SEEK_CONTAINER, 0x12)
    val constructor = renderingMethod(SEEK_TASK, "<init>", listOf(SEEK_CONTAINER), "V", 2, 0x10001, """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        iput-object p1, p0, $SEEK_TASK->container:$SEEK_CONTAINER
    """)
    val run = renderingMethod(SEEK_TASK, "run", emptyList(), "V", 2, 1, """
        iget-object v0, p0, $SEEK_TASK->container:$SEEK_CONTAINER
        invoke-virtual {v0, p0}, $SEEK_CONTAINER->yiPatchCheckSd($RUNNABLE)V
    """)
    val definition = ImmutableClassDef(SEEK_TASK, 0x11, "Ljava/lang/Object;",
        listOf(RUNNABLE), null, emptySet(), listOf(field), listOf(constructor, run))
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
