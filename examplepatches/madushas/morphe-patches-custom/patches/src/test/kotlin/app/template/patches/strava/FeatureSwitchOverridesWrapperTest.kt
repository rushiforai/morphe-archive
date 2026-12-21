package app.template.patches.strava

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.InlineSmaliCompiler
import app.template.patches.strava.settings.FeatureSwitchWrapperTypes
import app.template.patches.strava.settings.buildFeatureSwitchReadWrapperSmali
import app.template.patches.strava.settings.resolveFeatureSwitchWrapperTypes
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * The feature-switch read wrapper is the mechanism that makes a Morphe-owned
 * override stick, and it is pinned to obfuscated type names that Strava renames
 * every release (486/490: `Lcdh;`/`Ladh;`, 494.14: `Ljoh;`/`Lgoh;`).
 *
 * These tests pin the version-derivation: the manager class, the switch model
 * and the SharedPreferences field are all derived from the resolved method, so
 * a release that only renames the classes keeps working and a release that
 * changes the *shape* fails closed with a re-audit message instead of
 * assembling smali that throws at runtime.
 */
class FeatureSwitchOverridesWrapperTest {
    /** 486/490 shape: one SharedPreferences field, one switch parameter. */
    private fun oldManager(): ClassDef = managerClass(
        type = "Lcdh;",
        fields = listOf(
            prefsField("Lcdh;", "b"),
            ImmutableField(
                "Lcdh;",
                "a",
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                emptySet(),
                emptySet(),
            ),
        ),
    )

    /** 494.14 shape: same shape, different obfuscated names. */
    private fun newManager(): ClassDef = managerClass(
        type = "Ljoh;",
        fields = listOf(
            prefsField("Ljoh;", "b"),
            ImmutableField(
                "Ljoh;",
                "g",
                "Ljava/util/LinkedHashMap;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value,
                null,
                emptySet(),
                emptySet(),
            ),
        ),
    )

    private fun prefsField(type: String, name: String): Field = ImmutableField(
        type,
        name,
        "Landroid/content/SharedPreferences;",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        emptySet(),
        emptySet(),
    )

    private fun managerClass(type: String, fields: List<Field>): ClassDef =
        ImmutableClassDef(
            type,
            AccessFlags.PUBLIC.value,
            "Ljava/lang/Object;",
            emptyList<String>(),
            null,
            emptyList(),
            fields,
            emptyList(),
        )

    @Test
    fun `resolves the 490-15 types`() {
        val types = resolveFeatureSwitchWrapperTypes(oldManager(), switchType = "Ladh;")

        assertEquals("Lcdh;", types.managerType)
        assertEquals("Ladh;", types.switchType)
        assertEquals(
            "Lcdh;->b:Landroid/content/SharedPreferences;",
            types.prefsFieldRef,
        )
    }

    @Test
    fun `resolves the 494-14 types`() {
        val types = resolveFeatureSwitchWrapperTypes(newManager(), switchType = "Lgoh;")

        assertEquals("Ljoh;", types.managerType)
        assertEquals("Lgoh;", types.switchType)
        assertEquals(
            "Ljoh;->b:Landroid/content/SharedPreferences;",
            types.prefsFieldRef,
        )
    }

    @Test
    fun `fails closed when the manager carries no preferences field`() {
        val classDef = managerClass(type = "Ljoh;", fields = emptyList())

        assertPatchFailure("Strava feature switch preferences field") {
            resolveFeatureSwitchWrapperTypes(classDef, switchType = "Lgoh;")
        }
    }

    @Test
    fun `fails closed when the manager carries several preferences fields`() {
        val classDef = managerClass(
            type = "Ljoh;",
            fields = listOf(prefsField("Ljoh;", "b"), prefsField("Ljoh;", "c")),
        )

        assertPatchFailure("Strava feature switch preferences field") {
            resolveFeatureSwitchWrapperTypes(classDef, switchType = "Lgoh;")
        }
    }

    @Test
    fun `fails closed when the read method has no switch parameter`() {
        assertPatchFailure("feature switch read method") {
            resolveFeatureSwitchWrapperTypes(newManager(), switchType = null)
        }
    }

    @Test
    fun `wrapper smali pins every resolved type`() {
        val smali = buildFeatureSwitchReadWrapperSmali(
            resolveFeatureSwitchWrapperTypes(newManager(), switchType = "Lgoh;"),
        )

        assertTrue(
            "wrapper does not read the resolved preferences field: $smali",
            smali.contains("Ljoh;->b:Landroid/content/SharedPreferences;"),
        )
        assertTrue(
            "wrapper does not call the resolved switch name accessor: $smali",
            smali.contains("Lgoh;->a()Ljava/lang/String;"),
        )
        assertTrue(
            "wrapper does not call the resolved switch default accessor: $smali",
            smali.contains("Lgoh;->b()Z"),
        )
        assertTrue(
            "wrapper does not delegate to the renamed original: $smali",
            smali.contains("Ljoh;->d\$morphe(Lgoh;)Z"),
        )
    }

    @Test
    fun `wrapper smali compiles for the 494-14 types`() {
        val smali = buildFeatureSwitchReadWrapperSmali(
            resolveFeatureSwitchWrapperTypes(newManager(), switchType = "Lgoh;"),
        )

        val compiled = InlineSmaliCompiler.Companion.compile(
            smali,
            "Ljoh;",
            9,
            false,
        )
        assertTrue("494.14 wrapper did not compile", compiled.isNotEmpty())
    }

    @Test
    fun `wrapper smali compiles for the 490-15 types`() {
        val smali = buildFeatureSwitchReadWrapperSmali(
            resolveFeatureSwitchWrapperTypes(oldManager(), switchType = "Ladh;"),
        )

        val compiled = InlineSmaliCompiler.Companion.compile(
            smali,
            "Lcdh;",
            9,
            false,
        )
        assertTrue("490.15 wrapper did not compile", compiled.isNotEmpty())
    }

    private fun assertPatchFailure(label: String, block: () -> Unit) {
        try {
            block()
            fail("Expected PatchException for $label")
        } catch (exception: PatchException) {
            assertTrue(
                "unexpected message: ${exception.message}",
                exception.message.orEmpty().contains(label),
            )
        }
    }
}

