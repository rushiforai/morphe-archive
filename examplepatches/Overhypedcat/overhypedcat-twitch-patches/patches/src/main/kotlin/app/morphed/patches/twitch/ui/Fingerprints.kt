package app.morphed.patches.twitch.ui

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * React Native begins loading Twitch's script (the Home and stream screens): the Interface script goes first. React
 * Native's own class, kept by name.
 */
object ReactInstanceLoadJSBundleFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/runtime/ReactInstance;",
    name = "loadJSBundle",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/JSBundleLoader;"),
)

/** Twitch's React Native module that turns the screen (the player's rotate button calls its toggle). Kept by name. */
object ScreenOrientationModuleFingerprint : Fingerprint(
    definingClass = "Lcom/twitchrn/screenorientation/TwitchScreenOrientationModule;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
)

/**
 * A script sends one of React Native's vertical lists somewhere: the manager's own method, kept by name. Its first
 * parameter is the list's class, whose own name isn't kept.
 */
object ScrollViewScrollToFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/react/views/scroll/ReactScrollViewManager;",
    name = "scrollTo",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 2 && method.parameterTypes[0].toString() != "Ljava/lang/Object;" },
)
