package app.yihome.patches

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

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
        homeUiLog.info("[YI Quality] Direct live FHD/4K requests enabled; existing stock camera commands and other paths retained")
    }
}
