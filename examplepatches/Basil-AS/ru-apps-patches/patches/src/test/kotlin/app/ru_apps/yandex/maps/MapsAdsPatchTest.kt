package app.ru_apps.yandex.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.privacy.patches.vpn.appInterfaceHash
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.*

class MapsAdsPatchTest {
    private fun fixture(firstKey: Int = 0) = MutableMethod(ImmutableMethod(
        "Lfixture/Multiplexer;", "choose", listOf(ImmutableMethodParameter("I", emptySet(), null)), "I", 9,
        emptySet(), emptySet(), ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
    )).also {
        it.addInstructions(0, """
            packed-switch v1, :table
            const/4 v0, 0x0
            return v0
            :selected
            const/4 v0, 0x1
            return v0
            :table
            .packed-switch $firstKey
                :selected
            .end packed-switch
        """.trimIndent())
    }

    private fun guard(method: MutableMethod): MapsAdMethodGuard {
        val code = method.implementation!!.instructions.toList()
        val payload = code.last() as SwitchPayload
        return MapsAdMethodGuard("Lfixture/Multiplexer;->choose(I)I", code.size,
            method.appInterfaceHash(0, code.lastIndex - 1), code.lastIndex - 1,
            payload.switchElements.map { it.key to it.offset })
    }

    @Test
    fun `changed switch selector is rejected even with identical executable fingerprint`() {
        val original = fixture()
        val changed = fixture(firstKey = 1)
        val spec = guard(original)
        assertEquals(spec.sha256, changed.appInterfaceHash(0, spec.lastCodeIndex))
        original.requireMapsAdMethod(spec)
        assertFailsWith<IllegalArgumentException> { changed.requireMapsAdMethod(spec) }
    }

    @Test
    fun `a matching shortened fingerprint cannot leave executable instructions unchecked`() {
        val method = fixture()
        val spec = guard(method).copy(lastCodeIndex = 0, sha256 = method.appInterfaceHash(0, 0))
        assertFailsWith<IllegalArgumentException> { method.requireMapsAdMethod(spec) }
    }
}
