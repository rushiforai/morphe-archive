package cv.nguoiquanli.nqlpatches.patches.facebook

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.Assert.*
import org.junit.Test

class FacebookWrapperTest {
    private fun method(name: String, params: List<String>, flags: Int, ret: String, registers: Int) =
        MutableMethod(ImmutableMethod("LX/05n2;", name, params.map { ImmutableMethodParameter(it, null, null) },
            ret, flags, null, null, MutableMethodImplementation(registers)))

    private fun MutableMethod.literals() = implementation!!.instructions.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }

    @Test fun pauseFingerprintAndEarlierEditsSurviveWrapping() {
        val methods = linkedSetOf<MutableMethod>()
        for ((name, role) in listOf("KoP" to "pause", "Kpo" to "play", "A1a" to "release")) {
            val m = method(name, listOf("LX/035X;"), 17, "V", 3)
            m.addInstructions(0, "const-string v0, \"FbGrootPlayer.$role\"\nreturn-void")
            methods.add(m)
        }
        val pause = methods.single { it.accessFlags and 1 != 0 && "FbGrootPlayer.pause" in it.literals() }
        pause.addInstructions(0, "const-string v0, \"prior-edit\"")
        wrapFacebookMethod(methods, "pause", pause)
        assertEquals(17, methods.single { it.name == "KoP" }.accessFlags)
        assertEquals(listOf("prior-edit", "FbGrootPlayer.pause"), methods.single { it.name == "nqlOriginal_pause" }.literals())
        assertEquals(4, methods.size)
    }

    @Test fun staticAndWideArgumentsAssemble() {
        for (args in listOf(emptyList(), listOf("Ljava/lang/Object;", "[LX/06Kc;", "F", "J", "J", "J"))) {
            val m = method("A00", args, 9, "Z", 10)
            m.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            val methods = linkedSetOf(m)
            wrapFacebookMethod(methods, "saverGetter", m)
            assertEquals("Z", methods.single { it.name == "A00" }.returnType)
        }
    }
}
