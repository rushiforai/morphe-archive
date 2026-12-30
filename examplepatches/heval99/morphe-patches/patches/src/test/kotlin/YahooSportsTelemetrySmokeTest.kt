import app.template.patches.yahoosports.misc.telemetry.COMSCORE_ANALYTICS
import app.template.patches.yahoosports.misc.telemetry.EMBRACE
import app.template.patches.yahoosports.misc.telemetry.EVENT_SEQUENCE_ID
import app.template.patches.yahoosports.misc.telemetry.TIMED_EVENT
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class YahooSportsTelemetrySmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable telemetry stops Yahoo analytics, comScore, Embrace and Firebase Analytics`() {
        val root = repoRoot()
        val apk = File(root, "apks/yahoosports/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.yahoo.mobile.client.android.sportacular", version = "12.31.0",
            patchNames = setOf("Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val off = mapOf(0 to listOf("return-void"))

        val forwarder = classes.theMethod("event forwarder") { it.strings().containsAll(listOf(TIMED_EVENT, EVENT_SEQUENCE_ID)) }
        assertInserted("event forwarder", forwarder, off)
        // It is what hands events to the uploader: the stock code behind the return logs them.
        assertTrue(stockOf(forwarder).instructions().any { it.methodRef()?.definingClass?.startsWith("Lcom/yahoo/uda/yi13n/impl/") == true }, "uploader call")

        val comScore = classes.single { it.type == COMSCORE_ANALYTICS }.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.implementation != null && it.name != "<clinit>"
        }
        assertTrue(comScore.map { it.name }.containsAll(listOf("start", "notifyHiddenEvent")), "comScore: ${comScore.map { it.name }}")
        comScore.forEach { assertInserted("comScore ${it.name}", it, off) }

        val start = classes.single { it.type == EMBRACE }.methods.single { it.name == "start" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") }
        assertInserted("Embrace start", start, off)

        for ((key, value) in listOf("firebase_analytics_collection_deactivated" to "TRUE", "google_analytics_adid_collection_enabled" to "FALSE")) {
            val readers = classes.flatMap { it.methods }.filter { key in it.strings() }
            assertTrue(readers.isNotEmpty(), "no reader of $key")
            for (reader in readers) {
                val stock = stockOf(reader).instructions()
                val edits = stock.indices.filter { stock[it].stringRef() == key }.associate { at ->
                    val result = (at + 1..at + 3).first { stock[it].opcode == Opcode.MOVE_RESULT_OBJECT }
                    result + 1 to listOf("sget-object v${stock[result].registerOf()} Ljava/lang/Boolean;->$value:Ljava/lang/Boolean;")
                }
                assertInserted("$key in ${reader.definingClass}->${reader.name}", reader, edits)
            }
        }
        assertEquals(
            1, classes.flatMap { it.methods }.count { "firebase_analytics_collection_deactivated" in it.strings() }, "readers of the deactivated switch",
        )
    }
}
