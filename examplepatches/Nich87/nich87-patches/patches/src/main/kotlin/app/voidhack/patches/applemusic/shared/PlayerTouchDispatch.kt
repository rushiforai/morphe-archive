package app.voidhack.patches.applemusic.shared

import app.morphe.patcher.patch.bytecodePatch
import app.voidhack.patches.applemusic.appearance.MainActivityCreated
import app.voidhack.patches.applemusic.nowplaying.addHelper
import com.android.tools.smali.dexlib2.AccessFlags

private const val EVENT = "Landroid/view/MotionEvent;"

// Player patches share one Activity override. The outer method observes taps even
// when Glass handles a control drag. The inner method preserves the native dispatch chain.
internal val playerTouchDispatch = bytecodePatch {
    execute {
        val host = MainActivityCreated.classDef
        check(host.methods.none { it.name == "dispatchTouchEvent" && it.parameterTypes == listOf(EVENT) })
        val inner = host.addHelper("voidhackDispatchPlayerTouch", listOf(EVENT), "Z", 3, body = """
            invoke-super {p0, p1}, ${host.superclass}->dispatchTouchEvent($EVENT)Z
            move-result v0
            return v0
        """)
        host.addHelper("dispatchTouchEvent", listOf(EVENT), "Z", 3, AccessFlags.PUBLIC.value, """
            invoke-direct {p0, p1}, $inner
            move-result v0
            return v0
        """)
    }
}
