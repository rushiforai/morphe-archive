package app.showshin.patches.chesscom.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.showshin.patches.chesscom.misc.settings.settingsPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.markFeaturePatched
import app.showshin.patches.chesscom.shared.returnString
import app.showshin.patches.chesscom.shared.toBinaryName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ACCOUNT_SWITCHER = "${Constants.EXTENSION_PACKAGE}/account/AccountSwitcher;"
private const val MODIFIER = "Landroidx/compose/ui/b;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val COMBINED_NODE = "Landroidx/compose/foundation/CombinedClickableNode;"
private const val USER_ACTIVITY_STATUS = "Lcom/chess/palette/core/component/UserActivityStatus;"

/** toString() of the Home toolbar's LoggedIn state holding userAvatarUrl. */
internal object HomeToolbarLoggedInToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("LoggedIn(userAvatarUrl="),
)

@Suppress("unused")
val accountSwitcherPatch = bytecodePatch(
    name = "Account switcher",
    description = "Switch between locally saved Chess.com accounts by holding your profile picture on " +
        "the Home screen (or from Showshin's Patches). Sessions are encrypted locally in Android Keystore " +
        "without storing passwords, with automatic 24-hour expiry checks. Note: Chess.com's Terms of " +
        "Service only allow one account per person unless approved — using many accounts is discouraged.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("accountSwitcherPatched")

        // 1. Dynamically locate Compose combinedClickable(Modifier, String, String, Function0, Function0) -> Modifier.
        var combinedElementType: String? = null
        classDefForEach { cls ->
            if (combinedElementType != null) return@classDefForEach
            val createsNode = cls.methods.any { m ->
                m.returnType == "Landroidx/compose/ui/b\$c;" && m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.NEW_INSTANCE &&
                        ((ins as ReferenceInstruction).reference as TypeReference).type == COMBINED_NODE
                } == true
            }
            if (createsNode) combinedElementType = cls.type
        }
        val elementType = combinedElementType
            ?: throw PatchException("Compose CombinedClickableElement was not found")

        var combinedSpec: String? = null
        classDefForEach { cls ->
            if (combinedSpec != null) return@classDefForEach
            for (m in cls.methods) {
                val params = m.parameterTypes.map { it.toString() }
                if (m.returnType == MODIFIER && params == listOf(
                        MODIFIER, "Ljava/lang/String;", "Ljava/lang/String;", FUNCTION0, FUNCTION0,
                    )
                ) {
                    val instantiates = m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.NEW_INSTANCE &&
                            ((ins as ReferenceInstruction).reference as TypeReference).type == elementType
                    } == true
                    if (instantiates) {
                        combinedSpec = "${cls.type.toBinaryName()}#${m.name}"
                        break
                    }
                }
            }
        }
        val resolvedCombined = combinedSpec
            ?: throw PatchException("Compose combinedClickable factory method was not found")

        mutableClassDefBy(ACCOUNT_SWITCHER).methods.first { it.name == "combinedClickableTarget" }
            .returnString(resolvedCombined)

        // 2. Locate the Home toolbar composable that renders the LoggedIn avatar and attach long-click.
        val loggedInType = HomeToolbarLoggedInToStringFingerprint.originalClassDef.type
        var hooked = false
        classDefForEach { cls ->
            if (hooked || !cls.type.startsWith("Lcom/chess/home/play/ui/")) return@classDefForEach
            for (m in cls.methods) {
                if (m.parameterTypes.firstOrNull()?.toString() != loggedInType) continue
                val impl = m.implementation ?: continue
                val match = impl.instructions.withIndex().firstOrNull { (_, ins) ->
                    if (ins.opcode != Opcode.INVOKE_STATIC_RANGE) return@firstOrNull false
                    val ref = (ins as ReferenceInstruction).reference as MethodReference
                    val p = ref.parameterTypes.map { it.toString() }
                    p.size >= 10 && p[0] == "Ljava/lang/String;" && p[1] == MODIFIER &&
                        USER_ACTIVITY_STATUS in p && FUNCTION0 in p
                } ?: continue

                val ref = (match.value as ReferenceInstruction).reference as MethodReference
                val params = ref.parameterTypes.map { it.toString() }
                val modOffset = params.indexOf(MODIFIER)
                val clickOffset = params.indexOf(FUNCTION0)
                val startReg = (match.value as RegisterRangeInstruction).startRegister
                val modReg = startReg + modOffset
                val clickReg = startReg + clickOffset

                val mutableMethod = mutableClassDefBy(cls).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                mutableMethod.addInstructions(
                    match.index,
                    """
                        invoke-static/range { v$clickReg .. v$clickReg }, $ACCOUNT_SWITCHER->avatarOnClick(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$clickReg
                        check-cast v$clickReg, $FUNCTION0
                        invoke-static/range { v$modReg .. v$modReg }, $ACCOUNT_SWITCHER->wrapStagedAvatarModifier(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$modReg
                        check-cast v$modReg, $MODIFIER
                    """,
                )
                hooked = true
                break
            }
        }
        if (!hooked) throw PatchException("Home toolbar avatar composable was not found")
    }
}
