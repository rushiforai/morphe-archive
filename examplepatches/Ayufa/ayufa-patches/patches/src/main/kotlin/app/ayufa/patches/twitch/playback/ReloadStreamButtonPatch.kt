package app.ayufa.patches.twitch.playback

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_RELOAD_BUTTON
import app.ayufa.patches.twitch.shared.addCheckedInstructions
import app.ayufa.patches.twitch.shared.registerName
import app.ayufa.patches.twitch.shared.thisRegister
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val VIEW_DELEGATE = "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"

internal object PlayerPresenterBaseFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("playerStateAndEventDisposable", "followStatusDisposable"),
)

internal object PlayerErrorRetryActionFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("At least one non-null argument is required"),
)

internal object LivePlayerOverlaySettingsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "player_control_overlay"),
        resourceLiteral(ResourceType.ID, "settings_button"),
        resourceLiteral(ResourceType.ID, "share_button"),
    ),
)

internal object VodPlayerOverlaySettingsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "share_button"),
        resourceLiteral(ResourceType.ID, "settings_button"),
        resourceLiteral(ResourceType.ID, "play_pause_fast_seek_view"),
    ),
)

@Suppress("unused")
val reloadStreamButtonPatch = bytecodePatch(
    name = "Show reload stream button",
    description = "Adds a visible reload button beside the player's speaker (mute/unmute) button to refresh live streams and VODs with one tap.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // 1. Resolve the player presenter base class and its Retry interface method (Integer, boolean) -> void.
        val presenterClass = PlayerPresenterBaseFingerprint.originalClassDef
        val errorScreen = PlayerErrorRetryActionFingerprint.originalMethod
        val retryActionClass = classDefBy(errorScreen.parameterTypes.last().toString())
        val retryMethod = retryActionClass.methods
            .flatMap { it.implementation?.instructions?.toList().orEmpty() }
            .filter { it.opcode == Opcode.INVOKE_INTERFACE }
            .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
            .filter {
                it.returnType == "V" &&
                    it.parameterTypes.map { t -> t.toString() } == listOf("Ljava/lang/Integer;", "Z")
            }
            .distinct()
            .singleOrNull()
            ?: throw PatchException("Twitch: could not resolve player Retry method")
        if (retryMethod.definingClass !in presenterClass.interfaces) {
            throw PatchException("Twitch: resolved Retry method is not implemented by player presenter")
        }

        // Fill TwitchReloadButton.retryPlayer(Object, Integer, boolean) bridge stub.
        val stub = mutableClassDefBy(TWITCH_RELOAD_BUTTON).methods.singleOrNull { it.name == "retryPlayer" }
            ?: throw PatchException("Twitch: missing TwitchReloadButton.retryPlayer stub")
        stub.addCheckedInstructions(
            0,
            """
                check-cast p0, ${retryMethod.definingClass}
                invoke-interface { p0, p1, p2 }, $retryMethod
            """,
        )

        // 2. Track each player presenter's attached player view.
        val attachMatch = Fingerprint(
            definingClass = presenterClass.type,
            returnType = "V",
            parameters = listOf("L"),
            filters = listOf(
                fieldAccess(definingClass = VIEW_DELEGATE, type = "Landroid/view/View;", opcode = Opcode.IGET_OBJECT),
                methodCall(definingClass = "Landroid/view/View;", name = "addOnLayoutChangeListener"),
            ),
        )
        val attachMethod = attachMatch.method
        val viewRead = attachMatch.instructionMatches.first()
        val viewReg = (viewRead.instruction as TwoRegisterInstruction).registerA
        val selfReg = attachMethod.thisRegister()
        if (selfReg > 15 || viewReg > 15) {
            throw PatchException("Twitch: player view registers (v$selfReg, v$viewReg) out of 4-bit range")
        }
        val selfName = attachMethod.registerName(selfReg)
        val viewName = attachMethod.registerName(viewReg)
        attachMethod.addCheckedInstructions(
            viewRead.index + 1,
            "invoke-static { $selfName, $viewName }, $TWITCH_RELOAD_BUTTON->playerView(Ljava/lang/Object;Landroid/view/View;)V",
        )

        // 3. Hook live and VOD bottom controls directly via R.id.video_debug_info_button, which sits
        // right next to the speaker (Mute/Unmute) button in both bottom_player_overlay_controls and
        // bottom_player_control_overlay_widget.
        val statsBtnId = resourceId(ResourceType.ID, "video_debug_info_button")
        val statsHooks = mutableListOf<Triple<String, Method, List<Pair<Int, Int>>>>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/ayufa/")) return@classDefForEach
            classDef.methods.forEach { method ->
                val insts = method.implementation?.instructions?.toList() ?: return@forEach
                val hits = mutableListOf<Pair<Int, Int>>()
                insts.forEachIndexed { idx, inst ->
                    if ((inst as? WideLiteralInstruction)?.wideLiteral != statsBtnId) return@forEachIndexed
                    val idReg = (inst as? OneRegisterInstruction)?.registerA ?: return@forEachIndexed
                    val callIdx = (idx + 1..minOf(idx + 3, insts.lastIndex)).firstOrNull { k ->
                        val callInst = insts[k]
                        val ref = (callInst as? ReferenceInstruction)?.reference as? MethodReference
                        val callRegs = when (callInst) {
                            is FiveRegisterInstruction -> listOf(
                                callInst.registerC,
                                callInst.registerD,
                                callInst.registerE,
                                callInst.registerF,
                                callInst.registerG,
                            ).take(callInst.registerCount)
                            is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction ->
                                (callInst.startRegister until callInst.startRegister + callInst.registerCount).toList()
                            else -> emptyList()
                        }
                        ref != null &&
                            ref.returnType == "Landroid/view/View;" &&
                            idReg in callRegs &&
                            insts.getOrNull(k + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
                    } ?: return@forEachIndexed
                    val moveIdx = callIdx + 1
                    val moveReg = (insts[moveIdx] as OneRegisterInstruction).registerA
                    val nextInst = insts.getOrNull(moveIdx + 1)
                    val afterCast = if (nextInst?.opcode == Opcode.CHECK_CAST &&
                        (nextInst as OneRegisterInstruction).registerA == moveReg
                    ) {
                        moveIdx + 1
                    } else {
                        moveIdx
                    }
                    hits += (afterCast + 1) to moveReg
                }
                if (hits.isNotEmpty()) {
                    statsHooks += Triple(classDef.type, method, hits)
                }
            }
        }
        statsHooks.forEach { (cls, origMethod, hits) ->
            val mutableMethod = mutableClassDefBy(cls).methods.single {
                it.name == origMethod.name &&
                    it.parameterTypes == origMethod.parameterTypes &&
                    it.returnType == origMethod.returnType
            }
            hits.sortedByDescending { it.first }.forEach { (insertAt, reg) ->
                val regName = mutableMethod.registerName(reg)
                mutableMethod.addCheckedInstructions(
                    insertAt,
                    "invoke-static/range { $regName .. $regName }, $TWITCH_RELOAD_BUTTON->attachNearStatsButton(Landroid/view/View;)V",
                )
            }
        }

        // 4. Also hook settings_button in both live and VOD overlays (registers settings_button for
        // tooltip dismissal and serves as fallback anchor for the reload button).
        listOf(
            LivePlayerOverlaySettingsFingerprint to "live",
            VodPlayerOverlaySettingsFingerprint to "VOD",
        ).forEach { (fingerprint, label) ->
            val method = fingerprint.method
            val instructions = method.implementation!!.instructions.toList()
            val idMatch = fingerprint.instructionMatches[1]
            val idReg = (idMatch.instruction as OneRegisterInstruction).registerA
            val lookup = instructions[idMatch.index + 1] as? FiveRegisterInstruction
            val lookupArgs = lookup?.let {
                listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
            }.orEmpty()
            val castIndex = (idMatch.index + 2..minOf(idMatch.index + 5, instructions.lastIndex)).firstOrNull { index ->
                instructions[index].opcode == Opcode.CHECK_CAST &&
                    ((instructions[index] as ReferenceInstruction).reference as TypeReference).type ==
                    "Landroid/widget/ImageView;"
            }
            if (idReg !in lookupArgs || instructions[idMatch.index + 2].opcode != Opcode.MOVE_RESULT_OBJECT || castIndex == null) {
                throw PatchException("Twitch: unexpected $label overlay settings_button lookup")
            }
            val gearReg = (instructions[castIndex] as OneRegisterInstruction).registerA
            val gearName = method.registerName(gearReg)
            method.addCheckedInstructions(
                castIndex + 1,
                "invoke-static/range { $gearName .. $gearName }, $TWITCH_RELOAD_BUTTON->attach(Landroid/view/View;)V",
            )
        }
    }
}
