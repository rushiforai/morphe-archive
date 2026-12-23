package io.github.jordanwoodson.patches.twitch.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

// The account store's auth-token reader; its class also declares the signed-in getter checked by the
// intent router and the main screen's navigation controller (the Android-Logged-Out-Smart-Nudges-R4
// experiment was removed in 32.4.0).
internal object AccountAuthTokenFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("authToken_v2"),
)

// The intent router's step from a launch or link to a screen: it writes the destination into the extras, then
// opens the main screen if the account is signed in (or the destination is the Family Center) and the Log In screen,
// with "intent_router" as its origin, otherwise.
internal object IntentRouterDestinationFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("destinationOrdinal", "intent_router"),
    custom = { method, _ -> method.parameterTypes.size == 3 && method.parameterTypes[1].toString() == "Landroid/os/Bundle;" },
)

// The main screen's navigation controller choosing what an intent opens: the tabs for a signed-in account, the
// Family Center portal for that destination, and otherwise the Log In screen, with "navigation_controller" as origin.
internal object NavigationControllerStartFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Intent;"),
    strings = listOf("destinationOrdinal", "navigation_controller"),
)

// The Home tab's destination: the React Native Home while Twitch's switch for it says so (its first call), which
// also takes the launch's benchmark parameters, and native Home otherwise.
internal object HomeDestinationFingerprint : Fingerprint(
    returnType = "L", parameters = listOf("L", "L"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_INTERFACE, returnType = "Z", parameters = emptyList()),
        methodCall(definingClass = "Ltv/twitch/android/util/BenchmarkLaunchParams\$Companion;"),
    ),
)
