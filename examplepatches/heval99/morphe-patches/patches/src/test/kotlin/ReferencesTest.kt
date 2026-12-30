import app.morphe.patcher.util.smali.toInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The names check itself: silent on what Android takes, and not on the mistakes it is for. */
class ReferencesTest {

    private val public = AccessFlags.PUBLIC.value
    private val private = AccessFlags.PRIVATE.value
    private val static = AccessFlags.STATIC.value

    private fun method(owner: String, name: String, flags: Int, vararg parameters: String) =
        ImmutableMethod(owner, name, parameters.map { ImmutableMethodParameter(it, null, null) }, "V", flags, null, null, null)

    private fun type(name: String, parent: String, flags: Int = public, interfaces: List<String> = emptyList(), vararg methods: ImmutableMethod) =
        ImmutableClassDef(name, flags, parent, interfaces, null, null, listOf(ImmutableField(name, "on", "Z", public or static, null, null, null)), methods.toList())

    private val screen = "Lprobe/app/Screen;"
    private val apk: Map<String, ClassDef> = listOf(
        type(screen, "Landroid/app/Activity;", methods = arrayOf(method(screen, "secret", private), method(screen, "load", public, "I"))),
        type("Lprobe/app/Hidden;", "Ljava/lang/Object;", flags = 0),
        type("Laka;", "Ljava/lang/Object;", flags = 0, methods = arrayOf(method("Laka;", "near", static))),
        type("Lakb;", "Ljava/lang/Object;"),
        type("Lprobe/app/Ads;", "Ljava/lang/Object;", flags = public or AccessFlags.INTERFACE.value, methods = arrayOf(method("Lprobe/app/Ads;", "stop", public))),
    ).associateBy { it.type }

    /** What the check says about [smali] in a method of [from]. */
    private fun problem(smali: String, from: String = "Lprobe/hook/Hook;"): String? =
        References(apk).problem(from, smali.toInstruction())

    private fun assertProblem(expected: String, smali: String, from: String = "Lprobe/hook/Hook;") {
        val found = problem(smali, from)
        assertTrue(found != null && expected in found, "expected '$expected', found $found")
    }

    @Test
    fun `accepts names of the app and of Android, inherited ones too`() {
        for (smali in listOf(
            "invoke-virtual {v0, v1}, $screen->load(I)V",
            "invoke-virtual {v0}, $screen->finish()V",
            "invoke-static {v0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;",
            "invoke-interface {v0}, Lprobe/app/Ads;->stop()V",
            "invoke-interface {v0}, Landroid/webkit/WebResourceRequest;->getUrl()Landroid/net/Uri;",
            "sget-object v0, Landroid/os/Build;->MODEL:Ljava/lang/String;",
            "sget-boolean v0, $screen->on:Z",
        )) assertEquals(null, problem(smali), smali)
        assertEquals(null, problem("invoke-direct {v0}, $screen->secret()V", from = screen))
        assertEquals(null, problem("new-instance v0, Lprobe/app/Hidden;", from = screen))
    }

    @Test
    fun `takes classes without a package for neighbours`() {
        assertEquals(null, problem("invoke-static {}, Laka;->near()V", from = "Lakb;"))
        assertProblem("not public", "invoke-static {}, Laka;->near()V", from = "Lprobe/app/Ads;")
    }

    @Test
    fun `accepts java classes of Android that this JDK does not have`() {
        for (type in listOf("Ljava/security/acl/Owner;", "Ljava/util/jar/Pack200;")) assertEquals(null, problem("const-class v0, $type"), type)
        assertEquals(null, problem("invoke-interface {v0}, Ljava/security/acl/Group;->members()Ljava/util/Enumeration;"))
    }

    @Test
    fun `finds a name that does not exist`() {
        // mail.com 9.23.4: R8 had renamed kotlin.Unit.
        assertProblem("Lkotlin/Unit; does not exist", "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;")
        assertProblem("does not exist", "invoke-virtual {v0, v1}, $screen->load(J)V")
        assertProblem("does not exist", "invoke-virtual {v0}, Landroid/app/Activity;->stopNow()V")
    }

    @Test
    fun `finds a call of the wrong kind`() {
        // Berlingske, B.T. and Politiken: an interface asked with invoke-virtual.
        assertProblem("is an interface", "invoke-virtual {v0}, Landroid/webkit/WebResourceRequest;->getUrl()Landroid/net/Uri;")
        assertProblem("is a class", "invoke-interface {v0, v1}, $screen->load(I)V")
        assertProblem("not static", "invoke-static {v0}, $screen->load(I)V")
        assertProblem("is static", "invoke-virtual {v0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;")
        assertProblem("not private", "invoke-direct {v0, v1}, $screen->load(I)V", from = screen)
        assertProblem("is private or", "invoke-virtual {v0}, $screen->secret()V", from = screen)
    }

    @Test
    fun `finds a name that may not be used from there`() {
        assertProblem("not public", "invoke-direct {v0}, $screen->secret()V")
        assertProblem("not public", "new-instance v0, Lprobe/app/Hidden;")
    }
}
