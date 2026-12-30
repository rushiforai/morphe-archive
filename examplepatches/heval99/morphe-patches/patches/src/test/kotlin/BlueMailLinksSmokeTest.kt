import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val CLEANER = "Lapp/template/extension/aquamail/LinkCleaner;"
private const val CLEAN_STRING = "$CLEANER->clean(Ljava/lang/String;)Ljava/lang/String;"
private const val INTENT_MODULE = "Lcom/facebook/react/modules/intent/IntentModule;"
private const val IN_APP_BROWSER = "Lcom/proyecto26/inappbrowser/RNInAppBrowser;"

/**
 * "Clean tracking links" on BlueMail 2.2.456: Linking.openURL cleans its url argument first, InAppBrowser.open cleans
 * the "url" option right after reading it, the extension's public clean(String) is merged, and both stock bodies stay.
 */
class BlueMailLinksSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.shape(): String = buildString {
        append(opcode.name)
        if (this@shape is ReferenceInstruction) append(' ').append(reference.toString())
        if (this@shape is NarrowLiteralInstruction) append(' ').append(narrowLiteral)
    }

    private fun method(classes: List<ClassDef>, type: String, name: String): Method =
        classes.single { it.type == type }.methods.single { it.name == name }

    private fun insns(m: Method) = m.implementation!!.instructions.toList()

    private fun ref(i: Instruction) = ((i as ReferenceInstruction).reference as MethodReference).toString()

    @Test
    fun `Clean tracking links cleans both link openers`() {
        val root = repoRoot()
        val apk = File(root, "apks/bluemail/base.apk")
        assumeTrue(apk.exists(), "skipping: ${apk.path} not present")
        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "me.bluemail.mail",
            version = "2.2.456",
            patchNames = setOf("Clean tracking links"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val stock = patchedApkClasses(apk)

        // 1. The extension's public static String clean(String) is merged.
        val clean = classes.single { it.type == CLEANER }.methods.single {
            it.name == "clean" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }
        assertEquals("Ljava/lang/String;", clean.returnType)

        // 2. IntentModule.openURL(url, promise): p1 = clean(p1), then the stock body.
        val openUrlMethod = method(classes, INTENT_MODULE, "openURL")
        val openUrl = insns(openUrlMethod)
        val p1 = openUrlMethod.implementation!!.registerCount - 2 // p0 this, p1 url, p2 promise
        assertEquals(Opcode.INVOKE_STATIC_RANGE, openUrl[0].opcode, "openURL hook")
        assertEquals(CLEAN_STRING, ref(openUrl[0]), "openURL hook target")
        assertEquals(p1, (openUrl[0] as RegisterRangeInstruction).startRegister, "openURL cleans p1")
        assertEquals(1, (openUrl[0] as RegisterRangeInstruction).registerCount)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, openUrl[1].opcode)
        assertEquals(p1, (openUrl[1] as OneRegisterInstruction).registerA, "openURL writes the cleaned link back to p1")
        assertEquals(insns(method(stock, INTENT_MODULE, "openURL")).map { it.shape() }, openUrl.drop(2).map { it.shape() },
            "openURL stock body")

        // 3. RNInAppBrowser.open: the "url" option read (const-string, getString, move-result-object vX) is followed
        //    by vX = clean(vX); everything else is stock.
        val open = insns(method(classes, IN_APP_BROWSER, "open"))
        val openStock = insns(method(stock, IN_APP_BROWSER, "open"))
        val read = openStock.indices.single { i ->
            openStock[i].opcode == Opcode.MOVE_RESULT_OBJECT && i >= 2 &&
                (openStock[i - 2] as? ReferenceInstruction)?.reference?.toString() == "url" &&
                ref(openStock[i - 1]).endsWith("ReadableMap;->getString(Ljava/lang/String;)Ljava/lang/String;")
        }
        val urlRegister = (openStock[read] as OneRegisterInstruction).registerA
        val hook = open[read + 1]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.opcode, "InAppBrowser.open hook")
        assertEquals(CLEAN_STRING, ref(hook))
        assertEquals(urlRegister, (hook as RegisterRangeInstruction).startRegister, "InAppBrowser.open cleans the url register")
        assertEquals(Opcode.MOVE_RESULT_OBJECT, open[read + 2].opcode)
        assertEquals(urlRegister, (open[read + 2] as OneRegisterInstruction).registerA)
        assertTrue(open.size == openStock.size + 2, "InAppBrowser.open gains exactly two instructions")
        assertEquals(openStock.map { it.shape() }, (open.take(read + 1) + open.drop(read + 3)).map { it.shape() },
            "InAppBrowser.open stock body")
    }
}
