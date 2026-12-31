/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.videooverlays

import app.morphe.patches.pinedrama.misc.navigation.branchTargets
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The feed cell's play button, the icon PineDrama fades in over a video a tap has paused. */
internal const val PLAY_BUTTON_COMPONENT = "Lcom/ss/android/ugc/feed/platform/panel/playbutton/PlayButtonComponent;"

/** Its stand-in on builds where the component is not ready yet; it hands over to the component when it is. */
internal const val PLAY_BUTTON_COMPONENT_TEMP = "Lcom/ss/android/ugc/feed/platform/panel/playbutton/PlayButtonComponentTemp;"

internal val PLAY_BUTTON_CLASSES = listOf(PLAY_BUTTON_COMPONENT, PLAY_BUTTON_COMPONENT_TEMP)

private const val VIEW_PROPERTY_ANIMATOR = "Landroid/view/ViewPropertyAnimator;"

/**
 * Where one play button class shows the icon on a pause: the `()V` method that fades it in with
 * `animate().alpha(x).scaleX(1f)` (48.3.4 `hB0` in both classes), and the index of that
 * `alpha(F)` call, whose float is the icon's alpha. Hide is a separate method with a boolean, so
 * it never matches.
 */
internal fun pauseIconFadeIn(method: Method): Int? {
    if (method.returnType != "V" || method.parameterTypes.isNotEmpty()) return null
    val code = method.implementation?.instructions?.toList() ?: return null
    val fades = code.indices.filter { i ->
        val alpha = code[i].getReference<MethodReference>() ?: return@filter false
        // PineDrama chains scaleX(1f) straight on: move-result-object, the 1f, then the call.
        val scales = (i + 1..i + 3).any { at ->
            code.getOrNull(at)?.getReference<MethodReference>()?.let {
                it.definingClass == VIEW_PROPERTY_ANIMATOR && it.name == "scaleX"
            } == true
        }
        code[i].opcode == Opcode.INVOKE_VIRTUAL && alpha.definingClass == VIEW_PROPERTY_ANIMATOR &&
            alpha.name == "alpha" && alpha.parameterTypes.map(CharSequence::toString) == listOf("F") && scales
    }
    // The hook goes in front of the call, so nothing may jump straight to it.
    return fades.singleOrNull()?.takeIf { it !in method.branchTargets() }
}
