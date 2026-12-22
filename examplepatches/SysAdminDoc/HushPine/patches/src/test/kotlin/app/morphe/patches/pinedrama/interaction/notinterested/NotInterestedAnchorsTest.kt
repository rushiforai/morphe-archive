/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.notinterested

import app.morphe.Fixtures
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The Not interested button sends the request PineDrama's share sheet sends for its own Not
 * interested row, through the same service. Held to each declared build through the check the
 * patch makes before it turns the button on.
 */
class NotInterestedAnchorsTest {
    @Test
    fun `the share sheet's dislike and the service it calls are on each declared build`() {
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val version = Fixtures.versionOf(apk)
            val shareRow = shareRows(classes)
            assertEquals("$version: share rows ${shareRow.map { "${it.definingClass}->${it.name}" }}", 1, shareRow.size)
            assertNull(version, notInterestedContractProblem({ classes[it] }, shareRow.single()))
            if (version == "48.3.3") {
                // Read off 48.3.3 with a dex dump: the share row LX/0W07 sends its item dislike
                // model's worker to LX/0VvR.LJIL(I, Aweme, String), which calls disLikeAweme.
                assertEquals("LX/0VvR;", shareRow.single().definingClass)
                assertEquals("LJIL", shareRow.single().name)
            }
        }
    }

    @Test
    fun `a build without one of them is refused by name`() {
        assertEquals("ServiceManager is gone", notInterestedContractProblem({ null }, null))
        Fixtures.forEachDeclared { apk ->
            val classes = classesOf(apk)
            val shareRow = shareRows(classes).single()
            assertEquals("the share sheet's Not interested no longer calls disLikeAweme",
                notInterestedContractProblem({ classes[it] }, null))

            val service = classes.getValue(PROFILE_SERVICE)
            val noDislike = service.copy(methods = service.methods.filter { !it.isDislike() })
            assertEquals("IProfileService no longer declares one disLikeAweme(Aweme, int, String, int, int)",
                notInterestedContractProblem({ if (it == PROFILE_SERVICE) noDislike else classes[it] }, shareRow))

            val implementation = classes.getValue(PROFILE_SERVICE_IMPL)
            val dislike = implementation.methods.single { it.isDislike() && it.implementation != null }
            // The static the implementation hands off to, with its body (and so its Retrofit call) taken out.
            val handOff = dislike.implementation!!.instructions.filter { it.opcode == Opcode.INVOKE_STATIC }
                .map { (it as ReferenceInstruction).reference as MethodReference }.single()
            val helper = classes.getValue(handOff.definingClass)
            val noSend = helper.copy(methods = helper.methods.map { method ->
                if (method.name != handOff.name || method.parameterTypes.map(CharSequence::toString) !=
                    handOff.parameterTypes.map(CharSequence::toString)
                ) method
                else ImmutableMethod(
                    method.definingClass, method.name, method.parameters, method.returnType, method.accessFlags,
                    method.annotations, method.hiddenApiRestrictions, null,
                )
            })
            assertEquals("ProfileServiceImpl.disLikeAweme no longer reaches $DISLIKE_ENDPOINT",
                notInterestedContractProblem({ if (it == helper.type) noSend else classes[it] }, shareRow))
        }
    }

    private fun shareRows(classes: Map<String, ClassDef>): List<Method> = classes.values.flatMap { classDef ->
        classDef.methods.filter { ShareRowDislikeFingerprint.takes(it, classDef) }
    }

    private fun ClassDef.copy(methods: Iterable<Method> = this.methods): ClassDef =
        ImmutableClassDef(type, accessFlags, superclass, interfaces, sourceFile, annotations, fields, methods)

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        val byType = HashMap<String, ClassDef>()
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) byType.putIfAbsent(classDef.type, classDef)
        }
        return byType
    }
}
