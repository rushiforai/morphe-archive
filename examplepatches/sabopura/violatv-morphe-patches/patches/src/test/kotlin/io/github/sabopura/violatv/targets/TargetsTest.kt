package io.github.sabopura.violatv.targets

import kotlin.test.Test
import kotlin.test.assertEquals

class TargetsTest {
    @Test
    fun `every target in the sources is measured by fpscan`() {
        // Every top-level Target, or list of them, the targets file declares.
        val declared = Class.forName("io.github.sabopura.violatv.targets.TargetsKt").methods
            .filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && it.parameterCount == 0 && it.name != "getAllTargets" }
            .flatMap { getter ->
                when (val value = getter.invoke(null)) {
                    is Target -> listOf(value)
                    is List<*> -> value.filterIsInstance<Target>()
                    else -> emptyList()
                }
            }
        assertEquals(declared.map { it.id }.sorted(), allTargets.map { it.id }.sorted(), "add each new target to allTargets")
    }

    @Test
    fun `a target never matches ViolaTV's own code`() {
        assertEquals(false, inTwitch("Lio/github/sabopura/violatv/fix/PushNotifications;"))
        assertEquals(true, inTwitch("Llhh;"))
        assertEquals(true, inTwitch("Ltv/twitch/android/app/consumer/TwitchApplication;"))
    }

    @Test
    fun `target ids are unique and shaped area dot name`() {
        val ids = allTargets.map { it.id }
        assertEquals(ids.distinct(), ids)
        assertEquals(emptyList(), ids.filterNot { Regex("[a-z]+(\\.[a-z][a-z0-9_]*)+").matches(it) })
    }
}
