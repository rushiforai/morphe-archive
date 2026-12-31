import app.lensenhanced.patches.*
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.OptionException
import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    private val entries = listOf(changePackageName, telemetry, selector, yandex, google, bing, tinEye, qr, black, glass, minimal, camera, screenshots, strict, localOnly)

    @Test fun onlyAuditedTargetIsNamed() {
        entries.forEach {
            val app = it.compatibility!!.single()
            assertEquals("com.google.ar.lens", app.packageName)
            val target = app.targets.single()
            assertTrue(target.isExperimental)
            assertTrue(target.supports("1.18.250731009", 250731009))
            assertFalse(target.supports("1.18.250731009", 250731008))
            assertFalse(target.supports("1.18.250731010", 250731009))
        }
    }

    @Test fun privacyDependenciesAreTransitive() {
        fun collect(patch: Patch): Set<Patch> = patch.dependencies.flatMap { collect(it) }.toSet() + patch
        assertTrue(collect(localOnly).containsAll(listOf(strict, selector, telemetry, qr)))
        assertFalse(collect(telemetry).contains(selector))
        assertEquals(setOf(selector), glass.dependencies.toSet())
        assertFalse(collect(strict).contains(screenshots))
        assertFalse(collect(yandex).contains(screenshots))
        listOf(yandex, google, bing, tinEye, camera, qr, black, glass, minimal, screenshots).forEach { assertTrue(selector in collect(it)) }
        assertFalse(entries.filter { it != changePackageName }.any { changePackageName in collect(it) })
        assertFalse(selector in collect(changePackageName))
        assertEquals(listOf(localOnly), entries.filterNot { it.default })
        assertEquals(listOf(localOnly), entries.filter { it.category == "Advanced" })
    }

    @Test fun packageOptionAcceptsOnlyDistinctValidIds() {
        val options = changePackageName.options
        val option = options["packageName"]
        assertTrue(option.required)
        assertEquals("app.lensenhanced.delens", option.default)
        try {
            options["packageName"] = "com.example.second_2"
            assertEquals("com.example.second_2", option.value)
            for (bad in listOf("", "one", "test.", "a..b", "a.2", "a.b-c", "a.b ", ".name",
                "com.google.ar.lens", "com.google.android.googlequicksearchbox", "a." + "b".repeat(126))) {
                assertThrows(OptionException.ValueValidationException::class.java) {
                    options["packageName"] = bad
                }
            }
        } finally {
            options["packageName"] = option.default as String
        }
    }
}
