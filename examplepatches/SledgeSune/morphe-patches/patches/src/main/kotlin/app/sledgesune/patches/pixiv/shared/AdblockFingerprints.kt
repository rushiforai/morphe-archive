// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.patches.pixiv.shared

import app.morphe.patcher.fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val OVERLAY_AD_VIEW = "Ljp/pxv/android/feature/advertisement/view/OverlayAppLovinView;"

/** Named types only: a cast, an allocation or a call signature. Fields are invisible to it. */
private fun Method.referencesType(type: String): Boolean =
    implementation?.instructions?.any { instruction ->
        (instruction as? ReferenceInstruction)?.reference.let { it is TypeReference && it.type == type }
    } == true

private fun Method.callsMethod(owner: String, name: String, parameterCount: Int = -1): Boolean =
    implementation?.instructions?.any { instruction ->
        (instruction as? ReferenceInstruction)?.reference.let {
            it is MethodReference && it.definingClass == owner && it.name == name &&
                (parameterCount < 0 || it.parameterTypes.size == parameterCount)
        }
    } == true

/**
 * The constructor of Pixiv's per-screen banner binder: it inflates the four overlay ad views into a
 * frame and adds that frame to the screen. Its class name changes with every release, but the ad
 * view classes it builds live in a fixed package.
 */
internal val bannerBinderConstructorFingerprint = fingerprint {
    returns("V")
    custom { method, _ ->
        method.name == "<init>" &&
            method.referencesType(OVERLAY_AD_VIEW) &&
            method.callsMethod("Landroid/view/ViewGroup;", "addView", 1)
    }
}

/**
 * The "show the banner frame again" callback: a no-argument method of that same binder class which
 * calls `View.setVisibility` with a literal zero (VISIBLE). Its companion hider passes a different
 * constant, so the literal is what tells the two apart.
 */
internal val bannerShowFingerprint = fingerprint {
    returns("V")
    custom { method, classDef ->
        if (method.parameterTypes.isNotEmpty()) return@custom false
        val binder = classDef.methods.any { candidate ->
            candidate.name == "<init>" && candidate.referencesType(OVERLAY_AD_VIEW)
        }
        if (!binder) return@custom false
        val instructions = method.implementation?.instructions ?: return@custom false
        val hasVisibleConstant = instructions.any { instruction ->
            instruction.opcode == Opcode.CONST_4 &&
                (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 0
        }
        hasVisibleConstant && method.callsMethod("Landroid/view/View;", "setVisibility")
    }
}

/**
 * Pixiv's single ad gate: a one-method config object that every list adapter asks before it inserts
 * an ad cell. It answers `!isPremium`, so returning false puts the app on the path it already ships
 * for paying users — the ad cells are never created, and the grid closes up instead of keeping an
 * empty slot where a hidden view used to be.
 */
internal val adGateFingerprint = fingerprint {
    returns("Z")
    custom { method, classDef ->
        if (method.parameterTypes.isNotEmpty()) return@custom false
        if (classDef.interfaces.size != 1) return@custom false
        if (classDef.methods.count() != 2) return@custom false
        val instructions = method.implementation?.instructions?.toList() ?: return@custom false
        instructions.size == 4 &&
            instructions[0].opcode == Opcode.IGET_OBJECT &&
            instructions[1].opcode == Opcode.IGET_BOOLEAN &&
            instructions[2].opcode == Opcode.XOR_INT_LIT8 &&
            (instructions[2] as? NarrowLiteralInstruction)?.narrowLiteral == 1 &&
            instructions[3].opcode == Opcode.RETURN
    }
}
