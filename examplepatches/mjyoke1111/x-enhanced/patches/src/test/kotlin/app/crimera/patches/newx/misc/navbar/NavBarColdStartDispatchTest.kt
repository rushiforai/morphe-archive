package app.crimera.patches.newx.misc.navbar

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.toInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MethodImplementationBuilder
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NavBarColdStartDispatchTest {
    private val landingClass = "Lcom/x/main/landing/c0;"
    private val eventBaseType = "Lcom/x/main/api/landing/w;"
    private val bookmarksType = "Lcom/x/main/api/landing/o;"
    private val profileType = "Lcom/x/main/api/landing/j0;"
    private val listsType = "Lcom/x/main/api/landing/d0;"
    private val communitiesType = "Lcom/x/main/api/landing/r;"
    private val spacesType = "Lcom/x/main/api/landing/l0;"
    private val distractorType = "Lcom/x/main/api/landing/q0;"
    private val nonSingletonType = "Lcom/x/main/api/landing/i0;"

    @Test
    fun `resolves landing event dispatcher singletons and ignores non-parameter comparisons`() {
        val component = landingComponentFixture(includeCommunities = true)
        val resolved =
            resolveLandingEventDispatch(
                landingClasses = listOf(component),
                destinationItemTypes =
                    mapOf(
                        "BOOKMARKS" to bookmarksType,
                        "PROFILE" to profileType,
                        "LISTS" to listsType,
                        "COMMUNITIES" to communitiesType,
                        "SPACES" to spacesType,
                        "OPTIONAL_DATA_ITEM" to nonSingletonType,
                    ),
            )

        assertEquals(landingClass, resolved.componentClass)
        assertEquals("$landingClass->l($eventBaseType)V", resolved.dispatchMethod.toString())
        assertEquals(eventBaseType, resolved.eventParameterType)
        assertEquals("$bookmarksType->a:$bookmarksType", resolved.destinationEventFields["BOOKMARKS"].toString())
        assertEquals("$profileType->a:$profileType", resolved.destinationEventFields["PROFILE"].toString())
        assertEquals("$listsType->a:$listsType", resolved.destinationEventFields["LISTS"].toString())
        assertEquals("$communitiesType->a:$communitiesType", resolved.destinationEventFields["COMMUNITIES"].toString())
        assertEquals("$spacesType->a:$spacesType", resolved.destinationEventFields["SPACES"].toString())
        assertFalse("OPTIONAL_DATA_ITEM" in resolved.destinationEventFields)
        assertFalse(resolved.destinationEventFields.values.any { it.definingClass == distractorType })
    }

    @Test
    fun `fails closed when a core destination singleton is missing from landing dispatch`() {
        val component = landingComponentFixture(includeCommunities = false)
        assertFailsWith<PatchException> {
            resolveLandingEventDispatch(
                landingClasses = listOf(component),
                destinationItemTypes =
                    mapOf(
                        "BOOKMARKS" to bookmarksType,
                        "PROFILE" to profileType,
                        "LISTS" to listsType,
                        "COMMUNITIES" to communitiesType,
                    ),
            )
        }
    }

    @Test
    fun `hooks primary landing constructor after super init and bridges dispatchLandingEvent`() {
        val component = MutableClass(landingComponentFixture(includeCommunities = true))
        val resolved =
            resolveLandingEventDispatch(
                landingClasses = listOf(component),
                destinationItemTypes =
                    mapOf(
                        "BOOKMARKS" to bookmarksType,
                        "PROFILE" to profileType,
                        "LISTS" to listsType,
                        "COMMUNITIES" to communitiesType,
                    ),
            )

        hookLandingComponentCapture(component)
        val ctor = component.methods.single { it.name == "<init>" }
        val ctorInsns = ctor.instructions.toList()
        // @0 move-object/from16 v0, v18 ; @1 invoke-direct {v0}, Object.<init>() ; @2 hook
        assertEquals(Opcode.INVOKE_DIRECT, ctorInsns[1].opcode)
        assertEquals(Opcode.INVOKE_STATIC, ctorInsns[2].opcode)
        assertEquals(
            "Lapp/morphe/extension/newx/misc/NavBarReplacement;->captureLandingComponent(Ljava/lang/Object;)V",
            ctorInsns[2].getReference<MethodReference>().toString(),
        )
        assertEquals(listOf(0), ctorInsns[2].registersUsed)

        val replacementPlaceholder =
            ImmutableMethod(
                "Lapp/morphe/extension/newx/misc/NavBarReplacement;",
                "dispatchLandingEvent",
                listOf(
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                    ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
                ),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                emptySet(),
                emptySet(),
                MethodImplementationBuilder(2).apply {
                    addInstruction("return-void".toInstruction())
                }.methodImplementation,
            )
        val replacementClass =
            MutableClass(
                ImmutableClassDef(
                    "Lapp/morphe/extension/newx/misc/NavBarReplacement;",
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    "Ljava/lang/Object;",
                    emptyList(),
                    null,
                    emptySet(),
                    emptyList(),
                    listOf(replacementPlaceholder),
                ),
            )

        patchDispatchLandingEventBridge(replacementClass, resolved)
        val bridge = replacementClass.methods.single { it.name == "dispatchLandingEvent" }
        val bridgeInsns = bridge.instructions.toList()
        assertTrue(
            bridgeInsns.any {
                it.opcode == Opcode.CHECK_CAST &&
                    it.getReference<TypeReference>()?.type == landingClass &&
                    (it as OneRegisterInstruction).registerA == 0
            },
        )
        assertTrue(
            bridgeInsns.any {
                it.opcode == Opcode.CHECK_CAST &&
                    it.getReference<TypeReference>()?.type == eventBaseType &&
                    (it as OneRegisterInstruction).registerA == 1
            },
        )
        val invoke = bridgeInsns.single { it.opcode == Opcode.INVOKE_VIRTUAL }
        assertEquals("$landingClass->l($eventBaseType)V", invoke.getReference<MethodReference>().toString())
        assertEquals(listOf(0, 1), invoke.registersUsed)
    }

    private fun landingComponentFixture(includeCommunities: Boolean): ImmutableClassDef {
        val ctorBody =
            MethodImplementationBuilder(20).apply {
                addInstruction("move-object/from16 v0, v18".toInstruction())
                addInstruction("invoke-direct {v0}, Ljava/lang/Object;-><init>()V".toInstruction())
                // Unrelated inlined Object allocation must not be mistaken for super.<init>().
                addInstruction("new-instance v1, Ljava/lang/Object;".toInstruction())
                addInstruction("invoke-direct {v1}, Ljava/lang/Object;-><init>()V".toInstruction())
                addInstruction("return-void".toInstruction())
            }.methodImplementation
        val ctor =
            ImmutableMethod(
                landingClass,
                "<init>",
                listOf(ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
                emptySet(),
                emptySet(),
                ctorBody,
            )

        val dispatchTypes =
            buildList {
                add(bookmarksType)
                if (includeCommunities) add(communitiesType)
                add(listsType)
                add(profileType)
                add(spacesType)
            }
        val dispatchBody =
            MethodImplementationBuilder(26).apply {
                addInstruction("move-object/from16 v0, v24".toInstruction())
                addInstruction("move-object/from16 v1, v25".toInstruction())
                dispatchTypes.forEachIndexed { idx, type ->
                    val nextLabel = getLabel("next_$idx")
                    addInstruction("sget-object v2, $type->a:$type".toInstruction())
                    addInstruction(
                        "invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z".toInstruction(),
                    )
                    addInstruction("move-result v2".toInstruction())
                    addInstruction(BuilderInstruction21t(Opcode.IF_EQZ, 2, nextLabel))
                    addInstruction("return-void".toInstruction())
                    addLabel("next_$idx")
                }
                // Distractor comparison not involving event parameter v25.
                addInstruction("const/4 v3, 0x0".toInstruction())
                addInstruction("sget-object v2, $distractorType->a:$distractorType".toInstruction())
                addInstruction(
                    "invoke-static {v3, v2}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z".toInstruction(),
                )
                addInstruction("move-result v2".toInstruction())
                addInstruction("return-void".toInstruction())
            }.methodImplementation
        val dispatchMethod =
            ImmutableMethod(
                landingClass,
                "l",
                listOf(ImmutableMethodParameter(eventBaseType, emptySet(), null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(),
                emptySet(),
                dispatchBody,
            )

        return ImmutableClassDef(
            landingClass,
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
            "Ljava/lang/Object;",
            emptyList(),
            null,
            emptySet(),
            emptyList(),
            listOf(ctor, dispatchMethod),
        )
    }
}
