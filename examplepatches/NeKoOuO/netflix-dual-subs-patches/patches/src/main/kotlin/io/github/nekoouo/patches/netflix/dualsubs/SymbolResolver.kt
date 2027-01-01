/*
 * [INPUT]: Netflix DEX 與 ManifestSymbolResolver
 * [OUTPUT]: 播放、語言視窗與設定頁注入位置
 * [POS]: 定位 DualSubsPatch 的注入點
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.patches.netflix.dualsubs

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal data class ResolvedHooks(
    val pvvClass: ClassDef,
    val setCurrentSessionMethod: Method,
    val setCurrentSessionIputIndex: Int,
    val releaseMethodE: Method,
    val releaseMethodM: Method,
    val settingsCreate: Method,
    val settingsInsetsIndex: Int,
    val settingsViewRegister: Int,
    val dialogMethod: Method,
    val windowLayoutIndex: Int,
    val windowRegister: Int,
    val configMap: Map<String, String>
)

/**
 * Patch-time anti-obfuscation resolver orchestrating PlayerActivity verification,
 * PlaylistVideoView lifecycle hooks, language dialog window, and ManifestSymbolResolver.
 */
internal object SymbolResolver {
    private const val PLAYER_ACTIVITY_DESC = "Lcom/netflix/mediaclient/ui/player/PlayerActivity;"

    fun resolve(context: BytecodePatchContext): ResolvedHooks {
        // 0. Verify unobfuscated fullscreen PlayerActivity host class exists for runtime gating.
        if (context.classDefByOrNull(PLAYER_ACTIVITY_DESC) == null) {
            throw PatchException("Required fullscreen host class missing: $PLAYER_ACTIVITY_DESC")
        }

        // 1. PlaylistVideoView
        val pvvClass = context.findUniqueClassByStrings(
            "PlaylistVideoView",
            "com.netflix.mediaclient.intent.action.PLAYER_LOCAL_PLAYBACK_ENDED",
            "com.netflix.mediaclient.intent.action.PLAYER_LOCAL_PLAYBACK_STARTED"
        )
        val setCurrentSessionMethod = pvvClass.methods.singleOrNull { m ->
            m.name == "setCurrentSession" && m.returnType == "V" && m.parameterTypes.size == 1
        } ?: throw PatchException("Failed to locate PlaylistVideoView.setCurrentSession(session)")

        val sessionIfaceType = setCurrentSessionMethod.parameterTypes[0].toString()
        val setSessionInsns = setCurrentSessionMethod.instructionsOrThrow()
        val iputIndex = setSessionInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.IPUT_OBJECT &&
                (insn as? ReferenceInstruction)?.reference?.let { ref ->
                    ref is FieldReference && ref.definingClass == pvvClass.type && ref.type == sessionIfaceType
                } == true
        }
        if (iputIndex < 0) {
            throw PatchException("Failed to locate session field write in setCurrentSession")
        }
        val pvvSessionField = ((setSessionInsns[iputIndex] as ReferenceInstruction).reference as FieldReference).name

        val pvvGetPosMethod = pvvClass.methods.firstOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType == "J" &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                AccessFlags.FINAL.isSet(m.accessFlags) &&
                m.readsField(pvvClass.type, pvvSessionField) &&
                m.callsMethod { ref ->
                    ref.definingClass == sessionIfaceType && ref.parameterTypes.isEmpty() && ref.returnType == "J"
                }
        } ?: throw PatchException("Failed to locate PlaylistVideoView position getter ()J")

        val releaseMethodE = pvvClass.methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType == "V" &&
                m.containsString("com.netflix.mediaclient.intent.action.PLAYER_LOCAL_PLAYBACK_ENDED")
        } ?: throw PatchException("Failed to locate PlaylistVideoView release method e()")

        val releaseMethodM = pvvClass.methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType == "V" &&
                m != releaseMethodE &&
                m.callsMethod { ref ->
                    ref.definingClass == pvvClass.type &&
                        ref.name == releaseMethodE.name &&
                        ref.parameterTypes.isEmpty()
                } &&
                m.callsMethod { ref -> ref.name == "removeAllViewsInLayout" }
        } ?: throw PatchException("Failed to locate PlaylistVideoView release method m()")

        // Both screens share a fullscreen DialogFragment. Reuse its null-checked Window receiver.
        val dialog = context.findUniqueClassByStrings("language_dialog", "Screen is required")
        val dialogMethod = dialog.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.callsMethod { it.definingClass == "Landroid/app/Dialog;" && it.name == "getWindow" } &&
                method.callsMethod { it.name == "getDecorView" }
        } ?: throw PatchException("Missing language dialog window setup")
        val instructions = dialogMethod.instructionsOrThrow()
        val layoutIndex = instructions.indices.singleOrNull { index ->
            val instruction = instructions[index]
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Landroid/view/Window;" &&
                ref.name == "setLayout" && ref.descriptorSignature() == "(II)V"
        } ?: throw PatchException("Expected one language dialog Window.setLayout(II)V")
        val layout = instructions[layoutIndex] as FiveRegisterInstruction

        // Both settings variants apply insets to the same LinearLayout in onCreate.
        val settings = context.findUniqueClassByStrings(
            "com.netflix.mediaclient.intent.action.NOTIFY_CELLULAR_DATA_USAGE_CHANGED",
            "nf.bw_save", "SettingsActivity"
        )
        val create = settings.methods.singleOrNull { method ->
            method.name == "onCreate" && method.returnType == "V" &&
                method.parameterTypes.singleOrNull()?.toString() == "Landroid/os/Bundle;" &&
                method.callsMethod { it.name == "findViewById" }
        } ?: throw PatchException("Missing settings Activity.onCreate(Bundle)")
        val setup = create.instructionsOrThrow()
        val insetsIndex = setup.indices.singleOrNull { index ->
            val instruction = setup[index]
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == "Landroid/view/View;" &&
                ref.name == "requestApplyInsets" && ref.descriptorSignature() == "()V"
        } ?: throw PatchException("Expected one settings View.requestApplyInsets()")

        // 3. Manifest / hydration config map
        val configMap = linkedMapOf(
            "pvvSessionField" to pvvSessionField,
            "pvvGetPositionMsMethod" to pvvGetPosMethod.name
        )
        configMap.putAll(ManifestSymbolResolver.resolve(context))

        return ResolvedHooks(
            pvvClass = pvvClass,
            setCurrentSessionMethod = setCurrentSessionMethod,
            setCurrentSessionIputIndex = iputIndex,
            releaseMethodE = releaseMethodE,
            releaseMethodM = releaseMethodM,
            settingsCreate = create,
            settingsInsetsIndex = insetsIndex,
            settingsViewRegister = (setup[insetsIndex] as FiveRegisterInstruction).registerC,
            dialogMethod = dialogMethod,
            windowLayoutIndex = layoutIndex,
            windowRegister = layout.registerC,
            configMap = configMap
        )
    }
}
