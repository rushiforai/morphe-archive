package io.github.ayushtnm.microg.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.lang.reflect.Modifier

/**
 * Every collection the core holds in a static field, release fingerprints and expected counts included, is
 * immutable in its backing object, not only by its Kotlin type. Each one is reached as code reaches it
 * (the getter where there is one, else the field) and mutated with a value it already holds.
 */
class FrozenTest {
    private val release = StandardInput.release

    @Test
    fun `every static collection of the core refuses mutation`() {
        val checked = mutableListOf<String>()
        val mutable = mutableListOf<String>()
        HOLDERS.forEach { name ->
            val holder = Class.forName("io.github.ayushtnm.microg.core.$name")
            val instance = holder.declaredFields.singleOrNull { it.name == "INSTANCE" }?.get(null)
            holder.declaredFields
                .filter { field -> Modifier.isStatic(field.modifiers) && HELD.any { it.isAssignableFrom(field.type) } }
                .forEach { field ->
                    // A value per release is read through its getter, for the release under test.
                    val property = field.name.removeSuffix("\$delegate")
                    val getter = holder.declaredMethods.firstOrNull { it.parameterCount == 0 && it.name.removePrefix("get").substringBefore('$').equals(property, ignoreCase = true) }
                    val value = if (getter != null) getter.also { it.isAccessible = true }.invoke(instance) else field.also { it.isAccessible = true }.get(null)
                    val label = "$name.$property"
                    checked += label
                    if (mutates(value)) mutable += label
                }
        }
        println("checked ${checked.size} for $release: $checked")
        assertEquals("Mutable collections", emptyList<String>(), mutable)
        assertTrue(checked.containsAll(REPORTED))
    }

    /** Whether the collection accepted a mutation that leaves its content as it was. */
    private fun mutates(value: Any?): Boolean = try {
        @Suppress("UNCHECKED_CAST")
        when (value) {
            is List<*> -> (value as MutableList<Any?>).set(0, value[0])
            is Set<*> -> (value as MutableSet<Any?>).add(value.first())
            is Map<*, *> -> (value as MutableMap<Any?, Any?>).put(value.keys.first(), value.values.first())
            else -> fail("Not a collection: $value")
        }
        true
    } catch (e: UnsupportedOperationException) {
        false
    }

    private companion object {
        val HELD = listOf(Collection::class.java, Map::class.java, PerVersion::class.java)

        val HOLDERS = listOf("Release", "Namespace", "ResourceRows", "XmlKt", "IsolateResourcesKt", "ValidateInputKt")

        val REPORTED =
            listOf(
                "Release.OWNED_GUARDS",
                "Release.EXTERNAL_GUARDS",
                "Release.REGISTRATIONS",
                "Release.TASK_AFFINITY_COMPONENTS",
                "Release.ELEMENT_TOTALS",
                "Release.RESIDUAL_NAMES",
                "Release.RESIDUAL_ROWS",
                "Release.ACTIVITIES",
                "ResourceRows.manifest",
                "Release.XML_ELEMENT_TOTALS",
            )
    }
}
