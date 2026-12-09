package app.morphe.patches.adguardvpn

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private fun Fingerprint.requireOne(label: String): MutableMethod {
    val matches = matchAll().toList()
    if (matches.size != 1) throw PatchException("Expected one $label method, found ${matches.size}")
    return matches.single().method
}

// HomeViewModel maps the Unlimited flag into the home traffic state:
// f(true, _) returns the j$b "Unlimited" singleton instead of the metered j$a state.
private val homeTrafficStateFingerprint = Fingerprint(
    definingClass = "LK/e\$a;",
    name = "f",
    parameters = listOf("Z", "Lr/c;"),
    returnType = "LL/j;",
    filters = listOf(methodCall(definingClass = "Lr/c;", name = "c")),
)

// The same flag feeds the home connection state (g$b when Unlimited).
private val homeConnectionStateFingerprint = Fingerprint(
    definingClass = "LK/e\$a;",
    name = "e",
    parameters = listOf("Z", "Ll/b;"),
    returnType = "LL/g;",
    filters = listOf(methodCall(definingClass = "Ll/b;", name = "a")),
)

// LocationToShow factory: isAvailable = !locationPremium || unlimitedFlag.
// Forcing the flag keeps premium locations available for everyone.
private val locationToShowFactoryFingerprint = Fingerprint(
    definingClass = "LK/e;",
    name = "S",
    parameters = listOf("Lp/f\$c;", "Ljava/lang/String;", "Ljava/util/Map;", "Z", "Ljava/util/Set;"),
    returnType = "LL/k;",
    filters = listOf(string("savedIds")),
)

// Location.isPremium(): every location reports as premium, like on Unlimited.
private val locationPremiumFingerprint = Fingerprint(
    definingClass = "Lp/f\$c;",
    name = "j",
    parameters = emptyList(),
    returnType = "Z",
)

@Suppress("unused")
val unlockUnlimitedPatch = patch(
    name = "Unlock AdGuard VPN Unlimited (VIP)",
    description = "Forces the AdGuard VPN Unlimited state without a subscription: unlimited traffic " +
        "on the home screen, all locations premium and available, and no speed-limit flags.",
    default = true,
) {
    category("Misc")
    compatibleWith(adguardVpn)

    execute {
        homeTrafficStateFingerprint.requireOne("home traffic state")
            .addInstructions(0, "const/4 p1, 0x1")
        homeConnectionStateFingerprint.requireOne("home connection state")
            .addInstructions(0, "const/4 p1, 0x1")
        locationToShowFactoryFingerprint.requireOne("location factory")
            .addInstructions(0, "const/4 v0, 0x1\nmove/from16 p4, v0")
        locationPremiumFingerprint.requireOne("location premium flag")
            .addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}