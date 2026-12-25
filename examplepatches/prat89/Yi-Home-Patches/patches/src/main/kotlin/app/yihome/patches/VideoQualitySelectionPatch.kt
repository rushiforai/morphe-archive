package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val QUALITY_PLAYER = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment;"
private const val QUALITY_CLICK = "Lcom/ants360/yicamera/fragment/CameraPlayerFragment${'$'}m;"
private const val QUALITY_DEVICE = "Lcom/ants360/yicamera/bean/DeviceInfo;"
private const val QUALITY_CAMERA = "Lcom/xiaoyi/camera/sdk/AntsCamera;"
private const val QUALITY_SESSION = "Lcom/xiaoyi/camera/sdk/AntsCamera${'$'}SessionInfo;"

val videoQualitySelectionPatch = patch(
    name = "Video quality selection",
    description = "Allows requesting available live video resolutions over a direct camera connection. Device support may vary.",
    default = false,
) {
    category("\u200BVideo & Playback")
    compatibleWith(homeUiCompatibility)
    execute {
        val player = mutableClassDefBy(QUALITY_PLAYER)
        val click = mutableClassDefBy(QUALITY_CLICK)
        // G is populated by AVFrame.isLive() in receiveVideoInfoChanged.
        // Do not alter DeviceInfo, subscription records, relay or recorded-video paths.
        player.methods.add(renderingMethod(QUALITY_PLAYER, "yiPatchDirectLiveQuality", listOf("Z"), "Z", 5, 1, """
            if-nez p1, :allowed
            iget-boolean v0, p0, $QUALITY_PLAYER->G:Z
            if-eqz v0, :denied
            iget-object v0, p0, $QUALITY_PLAYER->O0:Lcom/tutk/IOTC/AVFrame;
            if-eqz v0, :denied
            invoke-virtual {v0}, Lcom/tutk/IOTC/AVFrame;->isLive()Z
            move-result v0
            if-eqz v0, :denied
            iget-object v0, p0, $QUALITY_PLAYER->w:$QUALITY_CAMERA
            if-eqz v0, :denied
            invoke-virtual {v0}, $QUALITY_CAMERA->getSessionInfo()$QUALITY_SESSION
            move-result-object v0
            if-eqz v0, :denied
            iget-object v0, v0, $QUALITY_SESSION->modeDes:Ljava/lang/String;
            const-string/jumbo v1, "LAN"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :allowed
            const-string/jumbo v1, "P2P"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :denied
            :allowed
            const/4 v0, 0x1
            return v0
            :denied
            const/4 v0, 0x0
        """))
        click.methods.add(renderingMethod(QUALITY_CLICK, "yiPatchDirectLiveQuality", listOf("Z"), "Z", 3, 1, """
            iget-object v0, p0, $QUALITY_CLICK->h:$QUALITY_PLAYER
            invoke-virtual {v0, p1}, $QUALITY_PLAYER->yiPatchDirectLiveQuality(Z)Z
            move-result v0
        """))
        val method = click.methods.singleOrNull { it.name == "onClick" && it.parameterTypes.joinToString("") == "Landroid/view/View;" && it.returnType == "V" }
            ?: throw PatchException("[YI Quality] Resolution click handler missing")
        val ins = method.implementation!!.instructions.toList()
        val sites = ins.indices.filter { i ->
            val ref = (ins[i] as? ReferenceInstruction)?.reference as? MethodReference
            ins[i].opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == QUALITY_DEVICE &&
                ref.name == "isBindToIpcPlan" && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
        }
        if (sites.size != 2) throw PatchException("[YI Quality] Expected two live-resolution checks, found ${sites.size}")
        for (site in sites.asReversed()) {
            if (ins[site + 1].opcode != Opcode.MOVE_RESULT || ins[site + 2].opcode != Opcode.IF_NEZ)
                throw PatchException("[YI Quality] Unexpected quality branch")
            val reg = (ins[site + 1] as OneRegisterInstruction).registerA
            val self = method.implementation!!.registerCount - 2
            if (reg > 15 || self > 15) throw PatchException("[YI Quality] Register overflow")
            method.addInstructions(site + 2, """
                invoke-virtual {v$self, v$reg}, $QUALITY_CLICK->yiPatchDirectLiveQuality(Z)Z
                move-result v$reg
            """.trimIndent())
        }
        installNativeQualityLimits()
        homeUiLog.info("[YI Quality] Direct live quality selection and per-device native resolution limits")
    }
}

// Native quality codes are Auto=0, High=1, SD=2, 4K=4. High has a
// device-specific label; a physical HD camera must never receive code 4
// just because the previous camera stored it in CAMERA_PLAYER_HD.
private fun installNativeQualityLimits() {
    val player = mutableClassDefBy(QUALITY_PLAYER)
    // Ordered preference profiles: Auto=1, SD=2, HD=3, FHD=4, 2K=5,
    // 2.5K=6, 3K=7, 4K=8. Use the same capability precedence as stock I8/s8.
    player.methods.add(renderingMethod(QUALITY_PLAYER, "yiPatchNativeHighRank", emptyList(), "I", 3, 1, """
        iget-object v0, p0, $QUALITY_PLAYER->z:$QUALITY_DEVICE
        if-eqz v0, :unknown
        invoke-virtual {v0}, $QUALITY_DEVICE->isSupportTranscode3k()Z
        move-result v1
        if-nez v1, :three
        invoke-virtual {v0}, $QUALITY_DEVICE->show2K5Support()Z
        move-result v1
        if-nez v1, :twohalf
        invoke-virtual {v0}, $QUALITY_DEVICE->show2KSupport()Z
        move-result v1
        if-nez v1, :two
        invoke-virtual {v0}, $QUALITY_DEVICE->isPhone()Z
        move-result v1
        if-nez v1, :fhd
        const/4 v0, 0x3
        return v0
        :fhd
        const/4 v0, 0x4
        return v0
        :two
        const/4 v0, 0x5
        return v0
        :twohalf
        const/4 v0, 0x6
        return v0
        :three
        const/4 v0, 0x7
        return v0
        :unknown
        const/4 v0, 0x0
    """))
    player.methods.add(renderingMethod(QUALITY_PLAYER, "yiPatchNativeHas4k", emptyList(), "Z", 3, 1, """
        iget-object v0, p0, $QUALITY_PLAYER->z:$QUALITY_DEVICE
        if-eqz v0, :no
        invoke-virtual {v0}, $QUALITY_DEVICE->isSupportReal4k()Z
        move-result v1
        if-nez v1, :yes
        invoke-virtual {v0}, $QUALITY_DEVICE->isPhone()Z
        move-result v1
        if-eqz v1, :no
        # Stock phone menu exposes 4K in its FHD branch even without physical-camera flag.
        invoke-virtual {p0}, $QUALITY_PLAYER->yiPatchNativeHighRank()I
        move-result v0
        const/4 v1, 0x4
        if-ne v0, v1, :no
        :yes
        const/4 v0, 0x1
        return v0
        :no
        const/4 v0, 0x0
    """.lines().filterNot { it.trimStart().startsWith("#") }.joinToString("\n")))
    player.methods.add(renderingMethod(QUALITY_PLAYER, "yiPatchNativeHasAuto", emptyList(), "Z", 2, 1, """
        iget-object v0, p0, $QUALITY_PLAYER->z:$QUALITY_DEVICE
        if-eqz v0, :no
        invoke-virtual {v0}, $QUALITY_DEVICE->isPhone()Z
        move-result v0
        if-nez v0, :no
        invoke-static {}, Lcom/ants360/yicamera/config/u;->K()Z
        move-result v0
        if-nez v0, :no
        const/4 v0, 0x1
        return v0
        :no
        const/4 v0, 0x0
    """))
    player.methods.add(renderingMethod(QUALITY_PLAYER, "yiPatchNormalizeNativeQuality", listOf("I"), "I", 4, 1, """
        const/4 v0, 0x2
        if-eq p1, v0, :done
        if-eqz p1, :auto
        const/4 v1, 0x4
        if-ne p1, v1, :high
        invoke-virtual {p0}, $QUALITY_PLAYER->yiPatchNativeHas4k()Z
        move-result v1
        if-eqz v1, :fallback
        const/4 v0, 0x4
        goto :done
        :auto
        invoke-virtual {p0}, $QUALITY_PLAYER->yiPatchNativeHasAuto()Z
        move-result v1
        if-eqz v1, :done
        const/4 v0, 0x0
        goto :done
        :high
        const/4 v1, 0x1
        if-ne p1, v1, :done
        :fallback
        invoke-virtual {p0}, $QUALITY_PLAYER->yiPatchNativeHighRank()I
        move-result v1
        if-eqz v1, :done
        const/4 v0, 0x1
        :done
        nop
    """))
    player.methods.add(renderingMethod(QUALITY_PLAYER, "yiPatchClampStoredQuality", emptyList(), "V", 2, 1, """
        iget v0, p0, $QUALITY_PLAYER->O1:I
        invoke-virtual {p0, v0}, $QUALITY_PLAYER->yiPatchNormalizeNativeQuality(I)I
        move-result v0
        iput v0, p0, $QUALITY_PLAYER->O1:I
    """))
    // Clamp all writes from the shared preference / camera metadata *before*
    // either SDK command path consumes O1. Also protect native menu/command parameters.
    for ((name, params, count) in listOf(
        Triple("onViewCreated", "Landroid/view/View;Landroid/os/Bundle;", 2),
        Triple("v7", "Z", 5),
        Triple("receiveConnectingProgress", "I", 3)
    )) {
        val method = player.methods.singleOrNull { it.name == name &&
            it.parameterTypes.joinToString("") == params && it.returnType == "V" }
            ?: throw PatchException("[YI Quality] Missing $name")
        val sites = method.implementation!!.instructions.withIndex().filter { (_, ins) ->
            val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference
            ins.opcode == Opcode.IPUT && ref?.definingClass == QUALITY_PLAYER &&
                ref.name == "O1" && ref.type == "I"
        }
        if (sites.size != count) throw PatchException("[YI Quality] Unexpected $name resolution stores")
        for (site in sites.asReversed()) method.addInstructions(site.index + 1,
            "invoke-virtual {p0}, $QUALITY_PLAYER->yiPatchClampStoredQuality()V")
    }
    for (name in listOf("r8", "s8")) {
        val method = player.methods.single { it.name == name && it.parameterTypes.joinToString("") == "IZ" && it.returnType == "V" }
        method.addInstructions(0, """
            invoke-virtual {p0, p1}, $QUALITY_PLAYER->yiPatchNormalizeNativeQuality(I)I
            move-result p1
        """.trimIndent())
    }
}
