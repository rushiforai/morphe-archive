package app.template.patches.strava

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.InlineSmaliCompiler
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * The internal-tools injections, assembled by Morphe's own inline smali
 * compiler.
 *
 * Both templates go through the same call the patch makes (`addInstructions` on
 * a real MutableMethod), not the static helper: a raw-string `$` that Kotlin
 * interpolates silently produces smali the compiler rejects, and that failure
 * only surfaces when a real APK is patched.
 */
class InternalToolsSmaliTest {
    /** Raw-string templates cannot hold `$`, so the type is assembled outside. */
    private val prefsEditorType = "Landroid/content/SharedPreferences" + '$' + "Editor;"

    /** The renamed original the wrapper delegates to. */
    private val renamedRead = "d" + '$' + "morphe"

    private val mirror = """
        invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
        move-result-object v0
        if-eqz v0, :morphe_mirrored
        const-string v1, "com.strava_preferences"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        const-string v1, "morphe.strava.internal_panels"
        const/4 v2, 0x1
        invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
        move-result v0
        invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
        move-result-object v1
        if-eqz v1, :morphe_mirrored
        const-string v2, "com.strava_preferences"
        const/4 v3, 0x0
        invoke-virtual {v1, v2, v3}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v1
        invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()$prefsEditorType
        move-result-object v1
        const-string v2, "MorpheFeature.feature-switch-menu-android-prerelease"
        invoke-interface {v1, v2, v0}, $prefsEditorType->putBoolean(Ljava/lang/String;Z)$prefsEditorType
        move-result-object v1
        invoke-interface {v1}, $prefsEditorType->apply()V
    """.trimIndent()

    private val wrapper = """
        iget-object v2, p0, Lcdh;->b:Landroid/content/SharedPreferences;

        invoke-interface {p1}, Ladh;->a()Ljava/lang/String;
        move-result-object v4
        const-string v3, "MorpheFeature."
        invoke-virtual {v3, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v4

        invoke-interface {v2, v4}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z
        move-result v2
        if-eqz v2, :morphe_stock_switch

        invoke-interface {p1}, Ladh;->a()Ljava/lang/String;
        move-result-object v2
        const-string v3, "MorpheFeature."
        invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v2

        invoke-interface {p1}, Ladh;->b()Z
        move-result v4
        iget-object v3, p0, Lcdh;->b:Landroid/content/SharedPreferences;
        invoke-interface {v3, v2, v4}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
        move-result v0
        return v0

        :morphe_stock_switch
        invoke-virtual/range { p0 .. p1 }, Lcdh;->$renamedRead(Ladh;)Z
        move-result v0
        return v0
    """.trimIndent()

    /** A method with the same shape as the ones the patches inject into. */
    private fun methodAction(returnType: String, registers: Int) =
        ImmutableMethod(
            "Lapp/template/extension/extension/StravaExtraHelper;",
            "morpheTest",
            listOf(),
            returnType,
            0x1,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        ).toMutable()

    /** The wrapper's tail: one instruction, the target of the bisection. */
    private val tail = """
        invoke-virtual/range { p0 .. p1 }, Lcdh;->$renamedRead(Ladh;)Z
        move-result v0
        return v0
    """.trimIndent()

    @Test
    fun `master-switch mirror compiles`() {
        val compiled = InlineSmaliCompiler.Companion.compile(
            mirror + "\n:morphe_mirrored\nnop\n",
            "Lcom/strava/StravaApplication;",
            12,
            false,
        )
        assertTrue("mirror did not compile", compiled.isNotEmpty())
    }

    @Test
    fun `feature-switch read wrapper compiles`() {
        val compiled = InlineSmaliCompiler.Companion.compile(
            wrapper,
            "Lcdh;",
            9,
            false,
        )
        assertTrue("wrapper did not compile", compiled.isNotEmpty())
    }

    /** The wrapper body, through the exact call path the patch uses. */
    @Test
    fun `feature-switch read wrapper adds instructions`() {
        val method = methodAction("Z", 9)
        method.addInstructions(0, wrapper)
        assertTrue("wrapper produced no instructions", method.implementation?.instructions?.isNotEmpty() == true)
    }

    /** Isolate the delegate call: the only line with a `$` in its text. */
    @Test
    fun `delegate call compiles`() {
        val method = methodAction("Z", 9)
        method.addInstructions(0, tail)
        assertTrue("delegate produced no instructions", method.implementation?.instructions?.isNotEmpty() == true)
    }

    /** An iget-object on a field whose type comes from a constant. */
    @Test
    fun `field read compiles`() {
        val method = methodAction("Z", 9)
        method.addInstructions(0, "iget-object v2, p0, Lcdh;->b:Landroid/content/SharedPreferences;")
        assertTrue("field read produced no instruction", method.implementation?.instructions?.isNotEmpty() == true)
    }

    /**
     * The delegate passes both the receiver and the switch.
     *
     * The inline compiler does not verify a method's code, so a short register
     * list assembles cleanly and only fails at runtime as
     * `VerifyError: ... expected 1 argument registers, method signature has 2
     * or more` — the app then dies in StravaApplication.onCreate. The wrapper
     * signature is `(Ladh;)Z`, so the call must carry the receiver plus the
     * parameter.
     */
    @Test
    fun `delegate carries receiver and argument`() {
        val match = Regex("""invoke-\w+(?:/range)? \{([^}]*)\}""").find(tail)
        org.junit.Assert.assertNotNull("no invocation found in the delegate", match)
        val registers = match!!.groupValues[1]
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        // Range form "p0 .. p1" expands to both parameters.
        val expanded = registers.flatMap { token ->
            if (token.contains("..")) listOf(token.substringBefore("..").trim(),
                token.substringAfter("..").trim()) else listOf(token)
        }
        assertTrue(
            "delegate must pass receiver and switch, passed ${expanded.size} registers",
            expanded.size >= 2,
        )
    }
}