package app.larptok.patches.badge

import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The profile header's nickname, and the nickname that appears in its title bar on scroll. */
internal const val NICKNAME_HEADER = "Lcom/ss/android/ugc/profile/business/ur/nickname/ProfileInfoNicknameProtocol;"
internal const val NICKNAME_NAVBAR = "Lcom/ss/android/ugc/profile/business/ur/ProfileNavbarNickNameProtocol;"

/**
 * Both look up their verified badge with the scene name "nav_bar_center_nickname" and box the
 * resource it maps to with Integer.valueOf. Without a badge the code jumps past that to the same
 * next instruction with null in the register, so that instruction sees the badge either way.
 */
private const val BADGE_SCENE = "nav_bar_center_nickname"
private const val SEARCH_REACH = 12

/** Where a badge decision lands: the instruction after the boxing, and the register holding the Integer. */
internal data class BadgeSite(val index: Int, val register: Int)

internal fun Method.badgeSites(): List<BadgeSite> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    return code.indices.filter { index ->
        code[index].opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
            code[index].getReference<StringReference>()?.string == BADGE_SCENE
    }.mapNotNull { scene ->
        val end = minOf(code.size - 2, scene + SEARCH_REACH)
        (scene until end).firstNotNullOfOrNull { at ->
            val boxing = code[at].getReference<MethodReference>()
            val isBoxing = code[at].opcode == Opcode.INVOKE_STATIC && boxing != null &&
                boxing.definingClass == "Ljava/lang/Integer;" && boxing.name == "valueOf" &&
                boxing.parameterTypes.map(CharSequence::toString) == listOf("I")
            if (!isBoxing || code[at + 1].opcode != Opcode.MOVE_RESULT_OBJECT) null
            else BadgeSite(at + 2, (code[at + 1] as OneRegisterInstruction).registerA)
        }
    }
}
