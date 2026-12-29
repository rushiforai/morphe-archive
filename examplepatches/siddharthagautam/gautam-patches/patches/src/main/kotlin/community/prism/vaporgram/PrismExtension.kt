package community.prism.vaporgram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

internal const val PRISM = "Lcommunity/prism/extension/Prism;"
internal val prismExtension = patch {
    extendWith("extensions/prism.mpe")
    execute { requireSupportedVersion() }
}

// Each selected standalone UI patch supplies one fallback. Saved choices take
// precedence only when the in-app menu is installed.
internal fun setFallback(getter: String, value: Int) {
    val fingerprint = object : Fingerprint(
        definingClass = PRISM, name = getter, isStatic = true,
        parameters = emptyList(), returnType = "I"
    ) {}
    fingerprint.matchAll(1..1).single().method.addInstructions(0, """
        const t0, $value
        return t0
    """.trimIndent())
}
