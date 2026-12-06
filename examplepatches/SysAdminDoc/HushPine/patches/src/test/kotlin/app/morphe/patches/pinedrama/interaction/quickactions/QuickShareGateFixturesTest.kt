/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.quickactions

import app.morphe.Fixtures
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The long press quick share gate, held to each declared build. 48.0.4 keeps the asking service
 * out of the base APK, so the key is the way in: one lambda loads it, one class wraps that lambda
 * in a lazy in its class init, and that class's static ()I reads the lazy and unwraps the int.
 * The key's other place in the app (the list of every AB key) isn't an invoke and doesn't count.
 */
class QuickShareGateFixturesTest {
    @Test
    fun `the key leads to one lambda, one gate class and its int gate on every declared build`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.flatMap { container.getEntry(it)!!.dexFile.classes }

            val lambdas = classes.filter { classDef -> classDef.methods.any { it.isQuickShareKeyLambda() } }
            assertEquals("$version: lambdas that load $QUICK_SHARE_KEY", 1, lambdas.size)
            val holders = classes.filter { it.buildsInClassInit(lambdas.single().type) }
            assertEquals("$version: classes that build the lambda in their class init", 1, holders.size)

            val holder = holders.single()
            val gate = holder.staticIntGetter()
            assertNotNull("$version: ${holder.type} has one public static ()I", gate)
            val calls = gate!!.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }
            assertTrue("$version: the gate reads a lazy", calls.any { it.name == "getValue" && it.parameterTypes.isEmpty() })
            assertTrue("$version: the gate unwraps an int", calls.any { it.name == "intValue" && it.returnType == "I" })
            assertEquals(
                "$version: the gate reads the field the class init stores the lazy in",
                holder.classInitStore(),
                gate.implementation!!.instructions.firstNotNullOfOrNull {
                    if (it.opcode == Opcode.SGET_OBJECT) it.getReference<FieldReference>()?.name else null
                },
            )
        }
    }

    private fun ClassDef.classInitStore(): String? =
        methods.single { it.name == "<clinit>" }.implementation!!.instructions.firstNotNullOfOrNull {
            if (it.opcode == Opcode.SPUT_OBJECT) it.getReference<FieldReference>()?.name else null
        }
}
