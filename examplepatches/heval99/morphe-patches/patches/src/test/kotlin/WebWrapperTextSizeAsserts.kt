import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

/** "Follow system text size" in the web wrapper that Berlingske and B.T. share: the fixed zoom is scaled with the system font size. */
internal fun assertFollowsSystemTextSize(classes: List<ClassDef>) {
    val onCreate = classes.single { it.type == "Ldk/berlingske/webwrapper/ui/wrapper/WrapperActivity;" }.method("onCreate", listOf("Landroid/os/Bundle;"))
    val stock = stockOf(onCreate)
    val code = stock.instructions()
    val at = code.indices.single { code[it].methodRef()?.name == "setTextZoom" }
    val (settings, zoom) = (code[at] as FiveRegisterInstruction).let { it.registerC to it.registerD }
    assertEquals("const/16 v$zoom #100", code[at - 1].code(), "the stock zoom")

    // round(fontScale * 100) goes into the zoom register; the factor sits in a register nothing reads any more.
    val self = stock.implementation!!.registerCount - 2
    val hundred = onCreate.instructions()[at + 5].registerOf()
    assertTrue(hundred != settings && hundred != zoom && hundred !in stock.liveRegistersAt(at), "v$hundred is in use")
    assertTrue(self in stock.liveRegistersAt(at), "p0 is still the activity")
    assertInserted(
        "onCreate", onCreate,
        mapOf(
            at to listOf(
                "invoke-virtual/range v$self..+1 Landroid/content/Context;->getResources()Landroid/content/res/Resources;",
                "move-result-object v$zoom",
                "invoke-virtual[$zoom] Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;",
                "move-result-object v$zoom",
                "iget v$zoom v$zoom Landroid/content/res/Configuration;->fontScale:F",
                "const/high16 v$hundred #${100f.toRawBits()}",
                "mul-float/2addr v$zoom v$hundred",
                "invoke-static[$zoom] Ljava/lang/Math;->round(F)I",
                "move-result v$zoom",
            ),
        ),
        takesJumps = false,
    )
    // It was the app's only text zoom, so nothing sets it back.
    assertEquals(1, classes.methodsWithCodeWhere { m -> m.instructions().any { it.methodRef()?.name == "setTextZoom" } }.size, "setTextZoom callers")
}
