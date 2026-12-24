package dev.hyzor.patches

import app.morphe.patcher.patch.Patch
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.lang.reflect.Modifier

class PatchConventionsTest {
    @Test
    fun `user-facing patches follow naming and compatibility conventions`() {
        val patches = loadPatchObjects()
        assertTrue(patches.isNotEmpty(), "no patch objects found on the test classpath")

        val failures = mutableListOf<String>()
        val names = mutableMapOf<String, MutableList<String>>()

        for ((source, patch) in patches) {
            // An unnamed patch is an internal dependency (manifest/resource helper, extension hook)
            // that Morphe never lists to the user, so it has no UI conventions to meet.
            val name = patch.name ?: continue
            if (name.isBlank()) failures += "$source: patch name is blank"
            val app = source.removePrefix("dev.hyzor.patches.").substringBefore('.')
            names.getOrPut("$app:$name") { mutableListOf() } += source

            val description = patch.description
            if (description.isNullOrBlank()) {
                failures += "$source ($name): description is blank"
            } else {
                if (description.first().isLowerCase()) {
                    failures += "$source ($name): description must start with a capital letter"
                }
                if (!description.endsWith('.')) {
                    failures += "$source ($name): description must end with a period: '$description'"
                }
            }

            if (patch.compatibility.orEmpty().isEmpty()) {
                failures += "$source ($name): user-facing patch does not declare compatibleWith(...)"
            }
        }

        for ((name, sources) in names) {
            if (sources.size > 1) failures += "duplicate patch name '$name' in $sources"
        }

        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    private fun loadPatchObjects(): List<Pair<String, Patch>> {
        val roots = System.getProperty("java.class.path")
            .split(File.pathSeparator)
            .map(::File)
            .filter { it.isDirectory && File(it, "dev/hyzor/patches").isDirectory }

        val result = mutableListOf<Pair<String, Patch>>()
        for (root in roots) {
            File(root, "dev/hyzor/patches").walkTopDown()
                .filter { it.isFile && it.name.endsWith("Kt.class") }
                .forEach { classFile ->
                    val relative = classFile.relativeTo(root).path.removeSuffix(".class")
                    val className = relative.replace(File.separatorChar, '.')
                    val clazz = Class.forName(className)
                    for (method in clazz.declaredMethods) {
                        if (!Modifier.isStatic(method.modifiers) || !Modifier.isPublic(method.modifiers)) continue
                        if (method.parameterCount != 0 || !Patch::class.java.isAssignableFrom(method.returnType)) continue
                        val patch = method.invoke(null) as Patch
                        result += "$className.${method.name}" to patch
                    }
                }
        }
        return result
    }
}
