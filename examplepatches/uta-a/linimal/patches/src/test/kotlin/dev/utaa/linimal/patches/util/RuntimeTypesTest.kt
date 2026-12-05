package dev.utaa.linimal.patches.util

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.AnnotationVisibility
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotationElement
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RuntimeTypesTest {
    @Test
    fun `matches DebugMetadata regardless of obfuscated annotation type`() {
        val annotation = ImmutableAnnotation(
            AnnotationVisibility.RUNTIME,
            "Lany/obf;",
            setOf(
                ImmutableAnnotationElement("c", ImmutableStringEncodedValue("com.example.Foo\$bar\$1")),
                ImmutableAnnotationElement("f", ImmutableStringEncodedValue("Foo.kt")),
                ImmutableAnnotationElement("m", ImmutableStringEncodedValue("invokeSuspend")),
            ),
        )

        assertTrue(
            hasDebugMetadata(
                listOf(annotation),
                sourceFile = "Foo.kt",
                classNameContains = "Foo\$bar\$1",
                methodName = "invokeSuspend",
            ),
        )
        assertFalse(hasDebugMetadata(listOf(annotation), sourceFile = "Other.kt"))
        assertFalse(hasDebugMetadata(listOf(annotation), methodName = "other"))
    }

    @Test
    fun `resolves ComposerImpl methods and Modifier and Function3 structurally`() {
        val composerInterface = ImmutableClassDef(
            "Lu3/r;",
            AccessFlags.PUBLIC.value or AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value,
            OBJECT,
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            emptyList(),
        )
        val composerSuper = ImmutableClassDef(
            "Lu3/j1;",
            AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value,
            OBJECT,
            listOf("Lu3/r;"),
            null,
            emptySet(),
            emptyList(),
            emptyList(),
        )
        val shouldExecute = method("Lu3/x0;", "B", listOf(INT, BOOLEAN), BOOLEAN)
        val createNode = method(
            "Lu3/x0;",
            "N",
            listOf("Lcn8/a;"),
            VOID,
            listOf(
                ImmutableInstruction21c(
                    Opcode.CONST_STRING,
                    0,
                    ImmutableStringReference("createNode() can only be called when inserting"),
                ),
            ),
        )
        val recompose = method(
            "Lu3/x0;",
            "V",
            listOf("Lx1/o0;", "Lcn8/p;"),
            VOID,
            listOf(
                ImmutableInstruction21c(
                    Opcode.CONST_STRING,
                    0,
                    ImmutableStringReference("Compose:recompose"),
                ),
            ),
        )
        val endRestartGroup = method(
            "Lu3/x0;",
            "Z",
            emptyList(),
            "Lu3/i3;",
            listOf(
                ImmutableInstruction35c(
                    Opcode.INVOKE_VIRTUAL,
                    1,
                    0,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference("Ljava/util/ArrayList;", "isEmpty", emptyList(), BOOLEAN),
                ),
                ImmutableInstruction22c(
                    Opcode.IPUT,
                    1,
                    0,
                    ImmutableFieldReference("Lu3/i3;", "b", INT),
                ),
            ),
        )
        val getScope = method(
            "Lu3/x0;",
            "g0",
            emptyList(),
            "Lu3/i3;",
            listOf(
                ImmutableInstruction35c(
                    Opcode.INVOKE_VIRTUAL,
                    1,
                    0,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference("Ljava/util/ArrayList;", "isEmpty", emptyList(), BOOLEAN),
                ),
            ),
        )
        val composerImpl = ImmutableClassDef(
            "Lu3/x0;",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            "Lu3/j1;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(shouldExecute, createNode, recompose, endRestartGroup, getScope),
        )

        val classes = mapOf(
            composerInterface.type to composerInterface,
            composerSuper.type to composerSuper,
            composerImpl.type to composerImpl,
        )

        assertEquals("Lu3/r;", resolveComposerInterface(composerImpl) { classes[it] })
        assertEquals("B", resolveShouldExecuteMethod(composerImpl))
        assertEquals("Z" to "Lu3/i3;", resolveEndRestartGroupMethod(composerImpl))
        assertEquals("Lcn8/a;", resolveFunction0(composerImpl))
        assertEquals("Lcn8/p;", resolveFunction2(composerImpl))

        val modifier = ImmutableClassDef(
            "Lm4/j;",
            AccessFlags.PUBLIC.value or AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value,
            OBJECT,
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                method("Lm4/j;", "c2", listOf("Lm4/j;"), "Lm4/j;", emptyList()),
                method("Lm4/j;", "j", listOf(OBJECT, "Lcn8/p;"), OBJECT, emptyList()),
                method("Lm4/j;", "r", listOf("Lcn8/l;"), BOOLEAN, emptyList()),
            ),
        )
        assertEquals("Lcn8/l;", matchModifierInterface(modifier, "Lcn8/p;"))
        assertNull(matchModifierInterface(modifier, "Lother/p;"))

        val reorderedModifier = ImmutableClassDef(
            "Lm4/l;",
            AccessFlags.PUBLIC.value or AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value,
            OBJECT,
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(
                method("Lm4/l;", "X1", listOf("Lm4/l;"), "Lm4/l;", emptyList()),
                method("Lm4/l;", "q", listOf("Lcn8/p;", OBJECT), OBJECT, emptyList()),
                method("Lm4/l;", "n", listOf("Lcn8/l;"), BOOLEAN, emptyList()),
            ),
        )
        assertEquals("Lcn8/l;", matchModifierInterface(reorderedModifier, "Lcn8/p;"))

        val function3 = ImmutableClassDef(
            "Lcn8/q;",
            AccessFlags.PUBLIC.value or AccessFlags.INTERFACE.value or AccessFlags.ABSTRACT.value,
            OBJECT,
            listOf("Lbase/Func;"),
            null,
            emptySet(),
            emptyList(),
            listOf(method("Lcn8/q;", "invoke", listOf(OBJECT, OBJECT, OBJECT), OBJECT, emptyList())),
        )
        assertTrue(isFunctionInterface(function3, "Lbase/Func;", arity = 3))
        assertFalse(isFunctionInterface(function3, "Lbase/Func;", arity = 2))
    }

    private fun method(
        definingClass: String,
        name: String,
        params: List<String>,
        returnType: String,
        instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction> = listOf(
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ),
    ) = ImmutableMethod(
        definingClass,
        name,
        params.map { ImmutableMethodParameter(it, null, null) },
        returnType,
        AccessFlags.PUBLIC.value,
        null,
        null,
        if (instructions.isEmpty()) null else ImmutableMethodImplementation(4, instructions, null, null),
    )
}
