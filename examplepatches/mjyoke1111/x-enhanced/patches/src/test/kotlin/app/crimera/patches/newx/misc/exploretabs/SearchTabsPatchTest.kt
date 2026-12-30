package app.crimera.patches.newx.misc.exploretabs

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.toInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchTabsPatchTest {
    private val enumType = "Lcom/x/models/search/v0;"
    private val wrapperType = "Lcom/x/search/result/c0;"
    private val arrayType = "[$wrapperType"
    private val componentType = "Lcom/x/search/result/h;"
    private val immutableListType = "Lkotlinx/collections/immutable/implementations/immutableList/a;"

    @Test
    fun `resolves search tab enum, wrapper model, array constructor site, and pages builder`() {
        val enumClass = searchEnumFixture()
        val wrapperClass = searchWrapperFixture()
        val componentClass = MutableClass(searchComponentFixture())

        assertEquals(enumType, resolveSearchTabEnumDescriptor(listOf(enumClass)))

        val model = resolveSearchTabModel(listOf(wrapperClass, componentClass), enumType)
        assertEquals(wrapperType, model.modelDescriptor)
        assertEquals("$wrapperType->a:$enumType", model.enumField.toString())

        val ctor = componentClass.methods.single { it.name == "<init>" }
        val site = resolveSearchTabArraySite(ctor, arrayType)
        assertEquals(2, site.insertionIndex)
        assertEquals(1, site.arrayRegister)
        assertEquals("$componentType->K:$immutableListType", site.tabsListField.toString())

        injectSearchTabArrayFilterHook(ctor, site, arrayType)
        val ctorInsns = ctor.instructions.toList()
        assertEquals(Opcode.INVOKE_STATIC, ctorInsns[2].opcode)
        assertEquals(
            "Lapp/morphe/extension/newx/misc/ExploreTabFilter;->filterSearchTabs([Ljava/lang/Object;)[Ljava/lang/Object;",
            ctorInsns[2].getReference<MethodReference>().toString(),
        )
        assertEquals(listOf(1), ctorInsns[2].registersUsed)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, ctorInsns[3].opcode)
        assertEquals(Opcode.CHECK_CAST, ctorInsns[4].opcode)
        assertEquals(arrayType, ctorInsns[4].getReference<TypeReference>()?.type)
        assertEquals(Opcode.INVOKE_STATIC, ctorInsns[5].opcode)

        val pagesMethod = resolveSearchTabPagesMethod(componentClass, enumType, site.tabsListField)
        assertEquals("c", pagesMethod.name)

        injectInitialSearchTabHook(pagesMethod, site.tabsListField, enumType)
        val pagesInsns = pagesMethod.instructions.toList()
        val resolveCall =
            pagesInsns.single {
                it.opcode == Opcode.INVOKE_STATIC &&
                    it.getReference<MethodReference>()?.name == "resolveInitialSearchTab"
            }
        assertEquals(
            "Lapp/morphe/extension/newx/misc/ExploreTabFilter;->resolveInitialSearchTab(Ljava/lang/Object;Ljava/util/List;)Ljava/lang/Object;",
            resolveCall.getReference<MethodReference>().toString(),
        )
        assertTrue(
            pagesInsns.any {
                it.opcode == Opcode.CHECK_CAST &&
                    it.getReference<TypeReference>()?.type == enumType
            },
        )
    }

    @Test
    fun `patches readSearchTabEnum bridge with null guard, check-cast, and field read`() {
        val placeholder =
            ImmutableMethod(
                "Lapp/morphe/extension/newx/misc/ExploreTabFilter;",
                "readSearchTabEnum",
                listOf(ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null)),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                MethodImplementationBuilder(2).apply {
                    addInstruction("const/4 v0, 0x0".toInstruction())
                    addInstruction("return-object v0".toInstruction())
                }.methodImplementation,
            )
        val filterClass =
            MutableClass(
                ImmutableClassDef(
                    "Lapp/morphe/extension/newx/misc/ExploreTabFilter;",
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    "Ljava/lang/Object;",
                    emptyList(),
                    null,
                    emptySet(),
                    emptyList(),
                    listOf(placeholder),
                ),
            )
        val model = resolveSearchTabModel(listOf(searchWrapperFixture()), enumType)

        patchObjectFieldBridge(filterClass, "readSearchTabEnum", model.enumField)
        val bridge = filterClass.methods.single { it.name == "readSearchTabEnum" }
        val insns = bridge.instructions.toList()
        val cast = insns.single { it.opcode == Opcode.CHECK_CAST }
        assertEquals(wrapperType, cast.getReference<TypeReference>()?.type)
        val iget = insns.single { it.opcode == Opcode.IGET_OBJECT } as TwoRegisterInstruction
        assertEquals("$wrapperType->a:$enumType", iget.getReference<FieldReference>().toString())
        val ret = insns.single { it.opcode == Opcode.RETURN_OBJECT } as OneRegisterInstruction
        assertEquals(iget.registerA, ret.registerA)
    }

    private fun searchEnumFixture(): ImmutableClassDef {
        val fields =
            listOf("Top", "Latest", "People", "Media", "Lists").map { name ->
                ImmutableField(
                    enumType,
                    name,
                    enumType,
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.FINAL.value or AccessFlags.ENUM.value,
                    null,
                    emptySet(),
                    emptySet(),
                )
            }
        return ImmutableClassDef(
            enumType,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value or AccessFlags.ENUM.value,
            "Ljava/lang/Enum;",
            emptyList(),
            null,
            emptySet(),
            fields,
            emptyList(),
        )
    }

    private fun searchWrapperFixture(): ImmutableClassDef {
        val fields =
            listOf(
                ImmutableField(wrapperType, "a", enumType, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, emptySet(), emptySet()),
                ImmutableField(wrapperType, "b", "I", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, emptySet(), emptySet()),
            )
        val ctor =
            ImmutableMethod(
                wrapperType,
                "<init>",
                listOf(
                    ImmutableMethodParameter(enumType, emptySet(), null),
                    ImmutableMethodParameter("I", emptySet(), null),
                ),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                MethodImplementationBuilder(3).apply {
                    addInstruction("return-void".toInstruction())
                }.methodImplementation,
            )
        val toString =
            ImmutableMethod(
                wrapperType,
                "toString",
                emptyList(),
                "Ljava/lang/String;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                MethodImplementationBuilder(2).apply {
                    addInstruction("const-string v0, \"SearchTab(searchType=\"".toInstruction())
                    addInstruction("return-object v0".toInstruction())
                }.methodImplementation,
            )
        return ImmutableClassDef(
            wrapperType,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            fields,
            listOf(ctor, toString),
        )
    }

    private fun searchComponentFixture(): ImmutableClassDef {
        val ctor =
            ImmutableMethod(
                componentType,
                "<init>",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                MethodImplementationBuilder(4).apply {
                    addInstruction("filled-new-array {v0}, $arrayType".toInstruction())
                    addInstruction("move-result-object v1".toInstruction())
                    addInstruction(
                        "invoke-static {v1}, Lkotlinx/collections/immutable/a;->A([Ljava/lang/Object;)$immutableListType".toInstruction(),
                    )
                    addInstruction("move-result-object v2".toInstruction())
                    addInstruction("iput-object v2, v3, $componentType->K:$immutableListType".toInstruction())
                    addInstruction("return-void".toInstruction())
                }.methodImplementation,
            )
        val pagesMethod =
            ImmutableMethod(
                componentType,
                "c",
                listOf(ImmutableMethodParameter(enumType, emptySet(), null)),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                MethodImplementationBuilder(16).apply {
                    addInstruction("iget-object v4, v14, $componentType->K:$immutableListType".toInstruction())
                    addInstruction("return-object v4".toInstruction())
                }.methodImplementation,
            )
        return ImmutableClassDef(
            componentType,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            listOf(
                ImmutableField(componentType, "K", immutableListType, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, emptySet(), emptySet()),
            ),
            listOf(ctor, pagesMethod),
        )
    }
}
