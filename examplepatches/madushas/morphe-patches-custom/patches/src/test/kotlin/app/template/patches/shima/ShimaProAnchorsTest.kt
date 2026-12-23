package app.template.patches.shima

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.InlineSmaliCompiler
import app.template.patches.shima.premium.resolveShimaPlanAnchor
import app.template.patches.shima.premium.resolveShimaProStoreAnchor
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

/**
 * The 0.7.0 Pro unlock is anchored on the Play product-id literals and the
 * instruction shape that moves the entitlement state, never on an obfuscated
 * name. These fixtures are the same shape with deliberately different names, so
 * the tests prove the resolver is name-agnostic and fails closed on drift.
 */
class ShimaProAnchorsTest {

    private fun method(
        owner: String,
        name: String,
        returnType: String,
        parameters: List<String>,
        smali: String,
        registers: Int,
    ): Method {
        val instructions = InlineSmaliCompiler.compile(smali.trimIndent(), owner, 9, false)
        return ImmutableMethod(
            owner,
            name,
            parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registers, instructions, null, null),
        )
    }

    private fun classDef(type: String, vararg methods: Method): ClassDef =
        ImmutableClassDef(
            type,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            null,
            null,
            emptyList(),
            emptyList(),
            methods.toList(),
        )

    private fun planClass(type: String = "Ltest/Plan;"): ClassDef {
        val smali = """
            new-instance v0, Ltest/Plan;
            const-string v1, "pro_monthly"
            const-string v2, "subs"
            const/4 v3, 0x0
            const-string v4, "MONTHLY"
            invoke-direct {v0, v3, v4, v1, v2}, Ltest/Plan;-><init>(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            sput-object v0, Ltest/Plan;->MONTH:Ltest/Plan;
            new-instance v1, Ltest/Plan;
            const-string v2, "pro_unlock"
            const-string v3, "inapp"
            const/4 v4, 0x1
            const-string v5, "LIFETIME"
            invoke-direct {v1, v4, v5, v2, v3}, Ltest/Plan;-><init>(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            sput-object v1, Ltest/Plan;->LIFE:Ltest/Plan;
            return-void
        """
        return classDef(type, method(type, "<clinit>", "V", emptyList(), smali, 6))
    }

    private fun prefsClass(): ClassDef {
        val owner = "Ltest/Prefs;"
        val smali = """
            invoke-direct {p0}, Ljava/lang/Object;-><init>()V
            const-string v0, "island_pro"
            return-void
        """
        return classDef(
            owner,
            method(
                owner,
                "<init>",
                "V",
                listOf("Landroid/content/Context;", "I"),
                smali,
                6,
            ),
        )
    }

    private fun proClass(type: String = "Ltest/Pro;"): ClassDef {
        val constructor = """
            new-instance v0, Ltest/Prefs;
            const/4 v1, 0x1
            invoke-direct {v0, v5, v1}, Ltest/Prefs;-><init>(Landroid/content/Context;I)V
            iput-object v0, p0, Ltest/Pro;->prefs:Ltest/Prefs;
            const/16 v2, 0x1000
            iput v2, p0, Ltest/Pro;->status:I
            sget-object v3, Ltest/Plan;->MONTH:Ltest/Plan;
            invoke-static {v3}, Ltest/StateFactory;->of(Ljava/lang/Object;)Ltest/State;
            move-result-object v3
            iput-object v3, p0, Ltest/Pro;->plan:Ltest/State;
            return-void
        """
        val getter = """
            iget-object v0, v2, Ltest/Pro;->isPro:Ltest/State;
            invoke-virtual {v0}, Ltest/State;->getValue()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, Ljava/lang/Boolean;
            invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
            move-result v0
            return v0
        """
        val updater = """
            iput v4, v3, Ltest/Pro;->status:I
            iget-object v1, v3, Ltest/Pro;->plan:Ltest/State;
            iget-object v2, v3, Ltest/Pro;->prefs:Ltest/Prefs;
            const/4 v2, 0x0
            invoke-virtual {v1, v2}, Ltest/State;->set(Ljava/lang/Object;)V
            return-void
        """
        return classDef(
            type,
            method(type, "<init>", "V", listOf("Landroid/content/Context;"), constructor, 6),
            method(type, "isPro", "Z", emptyList(), getter, 3),
            method(type, "update", "V", listOf("I"), updater, 5),
        )
    }

    @Test
    fun `resolves the plan enum from the product literals`() {
        val plan = resolveShimaPlanAnchor(listOf(planClass()))
        assertEquals("Ltest/Plan;", plan?.enumType)
        assertEquals("LIFE", plan?.lifetimeField)
    }

    @Test
    fun `returns null for a build without the monthly product`() {
        assertNull(resolveShimaPlanAnchor(emptyList()))
    }

    @Test
    fun `resolves the store edit points structurally`() {
        val plan = resolveShimaPlanAnchor(listOf(planClass()))!!
        val anchor = resolveShimaProStoreAnchor(
            listOf(planClass(), prefsClass(), proClass()),
            plan,
        )

        assertEquals("Ltest/Pro;", anchor.storeType)
        assertEquals("status", anchor.statusField)
        assertEquals("plan", anchor.planStateField)
        // Constructor: 6 registers, this + Context → p0=v4, p1=v5.
        assertEquals(2, anchor.constructorStatusRegister)
        assertEquals(3, anchor.constructorPlanFactoryRegister)
        // Updater: 5 registers, this + int → p0=v3, p1=v4.
        assertEquals(4, anchor.updateStatusRegister)
        assertEquals(2, anchor.updatePlanRegister)
    }

    @Test
    fun `ambiguous plan enums fail closed`() {
        assertPatchFailure("plan") {
            resolveShimaPlanAnchor(listOf(planClass(), planClass("Ltest/Plan2;")))
        }
    }

    @Test
    fun `a missing preferences store fails closed`() {
        val plan = resolveShimaPlanAnchor(listOf(planClass()))!!
        assertPatchFailure("preferences") {
            resolveShimaProStoreAnchor(listOf(planClass(), proClass()), plan)
        }
    }

    @Test
    fun `ambiguous state stores fail closed`() {
        val plan = resolveShimaPlanAnchor(listOf(planClass()))!!
        assertPatchFailure("store") {
            resolveShimaProStoreAnchor(
                listOf(planClass(), prefsClass(), proClass(), proClass("Ltest/Pro2;")),
                plan,
            )
        }
    }

    @Test
    fun `a plan enum without a lifetime field fails closed`() {
        val owner = "Ltest/Plan;"
        val smali = """
            const-string v0, "pro_monthly"
            const-string v1, "pro_unlock"
            return-void
        """
        val broken = classDef(owner, method(owner, "<clinit>", "V", emptyList(), smali, 2))
        assertPatchFailure("plan") { resolveShimaPlanAnchor(listOf(broken)) }
    }

    private fun assertPatchFailure(label: String, block: () -> Unit) {
        try {
            block()
            fail("Expected PatchException for $label")
        } catch (exception: PatchException) {
            if (!exception.message.orEmpty().contains(label, ignoreCase = true)) {
                throw AssertionError("unexpected message: ${exception.message}", exception)
            }
        }
    }
}
