import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

/*
 * Assertions for the Facebook App Events steps of Disable telemetry (Easy Notes, Simple Radio):
 * the FacebookSdk flags by their library names, the core logEvent and the enqueue by shape and
 * string, the way the patches find them.
 */

private const val FACEBOOK_SDK = "Lcom/facebook/FacebookSdk;"
private const val KILL_SWITCH_LOG = "KillSwitch is enabled and fail to log app event"

private fun Method.holdsString(matches: (String) -> Boolean) = instructions().any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.let(matches) == true
}

/** After the [injected] instructions the method still holds its stock body, unchanged. */
fun assertStockBodyAfter(method: Method, injected: Int, label: String) {
    val stock = StockMethods.find(method) ?: error("$label has no stock counterpart")
    assertEquals(
        stock.instructions().map { it.opcode },
        method.instructions().drop(injected).map { it.opcode },
        "$label: the stock body after the injected return changed",
    )
}

fun assertFacebookAppEventsOff(classes: List<ClassDef>) {
    val sdk = classes.firstOrNull { it.type == FACEBOOK_SDK } ?: error("$FACEBOOK_SDK not found in the patched APK")

    // Automatic logging and advertiser id read false; the install ping returns at once.
    for (name in listOf("getAutoLogAppEventsEnabled", "getAdvertiserIDCollectionEnabled")) {
        val flag = sdk.method(name, emptyList())
        assertForcedBoolean(flag, expected = false, label = "FacebookSdk.$name")
        assertStockBodyAfter(flag, 2, "FacebookSdk.$name")
    }
    val publishInstall = sdk.method("publishInstallAsync", listOf("Landroid/content/Context;", "Ljava/lang/String;"))
    assertReturnsEarlyVoid(publishInstall, label = "FacebookSdk.publishInstallAsync")
    assertStockBodyAfter(publishInstall, 1, "FacebookSdk.publishInstallAsync")

    val allMethods = classes.flatMap { it.methods }

    // The core logEvent: (String, Double, Bundle, Z, UUID, operational data) with the kill-switch line.
    val prefix = listOf("Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;")
    val logEvent = allMethods.filter { method ->
        val parameters = method.parameterTypes.map(CharSequence::toString)
        method.returnType == "V" && parameters.size == 6 && parameters.take(5) == prefix && parameters[5].startsWith("L") &&
            method.holdsString { it.startsWith(KILL_SWITCH_LOG) }
    }
    assertTrue(logEvent.size == 1, "expected one Facebook core logEvent, found ${logEvent.map { "${it.definingClass}->${it.name}" }}")
    assertReturnsEarlyVoid(logEvent.single(), label = "Facebook core logEvent")
    assertStockBodyAfter(logEvent.single(), 1, "Facebook core logEvent")

    // The enqueue: void, two reference parameters, holds "fb_mobile_activate_app".
    val enqueue = allMethods.filter { method ->
        method.returnType == "V" && method.implementation != null && method.parameterTypes.size == 2 &&
            method.parameterTypes.all { it.startsWith("L") } && method.holdsString { it == "fb_mobile_activate_app" }
    }
    assertTrue(enqueue.size == 1, "expected one Facebook App Events enqueue, found ${enqueue.map { "${it.definingClass}->${it.name}" }}")
    assertReturnsEarlyVoid(enqueue.single(), label = "Facebook App Events enqueue")
    assertStockBodyAfter(enqueue.single(), 1, "Facebook App Events enqueue")
}
