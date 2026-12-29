package app.aapam.patches.cheq.home

import app.aapam.patches.cheq.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

@Suppress("unused")
val cheqDefaultDashboardTabPatch = patch(
    name = "Default to Dashboard Tab",
    description = "Always opens the Home dashboard on launch instead of the CheQ Credit Card (AU) application tab.",
) {
    compatibleWith(Constants.COMPATIBILITY_CHEQ)

    execute {
        // 1. Force HomeHeaderViewModel to pick HomeHeaderType.HOME instead of server-marked CCC active tab.
        val headerNavClass =
            "Lcom/cheq/home/domain/entities/HomeHeaderModel\$HomeHeaderNavigationModel;"
        val headerTypeClass = "Lcom/cheq/home/domain/entities/HomeHeaderType;"
        mutableClassDefByOrNull(headerNavClass)?.let { navClass ->
            val target = navClass.methods.firstOrNull {
                it.name == "isActive" && it.returnType == "Ljava/lang/Boolean;"
            } ?: return@let

            val impl = MutableMethodImplementation(3)
            val replacement = ImmutableMethod(
                target.definingClass,
                target.name,
                target.parameters,
                target.returnType,
                target.accessFlags,
                target.annotations,
                target.hiddenApiRestrictions,
                impl,
            ).toMutable()
            val p0 = replacement.p0Register
            impl.addInstructions(
                0,
                listOf(
                    BuilderInstruction21c(
                        Opcode.SGET_OBJECT,
                        0,
                        ImmutableFieldReference("Ljava/lang/Boolean;", "FALSE", "Ljava/lang/Boolean;"),
                    ),
                    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
            )
            val notHomeLabel = impl.newLabelForIndex(0)
            impl.addInstructions(
                0,
                listOf(
                    BuilderInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        1,
                        p0,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(headerNavClass, "getId", emptyList(), headerTypeClass),
                    ),
                    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                    BuilderInstruction21c(
                        Opcode.SGET_OBJECT,
                        1,
                        ImmutableFieldReference(headerTypeClass, "HOME", headerTypeClass),
                    ),
                    BuilderInstruction22t(Opcode.IF_NE, 0, 1, notHomeLabel),
                    BuilderInstruction21c(
                        Opcode.SGET_OBJECT,
                        0,
                        ImmutableFieldReference("Ljava/lang/Boolean;", "TRUE", "Ljava/lang/Boolean;"),
                    ),
                    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
            )
            navClass.methods.remove(target)
            navClass.methods.add(replacement)
        }

        // 2. Prevent BottomBarItem server config from pre-selecting CCC tabs on launch.
        val tabDataClass = "Lcom/cheq/bottom_bar/presentation/models/TabData;"
        mutableClassDefByOrNull(tabDataClass)?.let { tabClass ->
            val target = tabClass.methods.firstOrNull {
                it.name == "getPreSelected" && it.returnType == "Ljava/lang/Boolean;"
            } ?: return@let

            val impl = MutableMethodImplementation(3)
            val replacement = ImmutableMethod(
                target.definingClass,
                target.name,
                target.parameters,
                target.returnType,
                target.accessFlags,
                target.annotations,
                target.hiddenApiRestrictions,
                impl,
            ).toMutable()
            val p0 = replacement.p0Register
            impl.addInstructions(
                0,
                listOf(
                    BuilderInstruction22c(
                        Opcode.IGET_OBJECT,
                        0,
                        p0,
                        ImmutableFieldReference(tabDataClass, "preSelected", "Ljava/lang/Boolean;"),
                    ),
                    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
            )
            val useOriginalLabel = impl.newLabelForIndex(0)
            impl.addInstructions(
                0,
                listOf(
                    BuilderInstruction35c(
                        Opcode.INVOKE_VIRTUAL,
                        1,
                        p0,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(tabDataClass, "getType", emptyList(), "Ljava/lang/String;"),
                    ),
                    BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        1,
                        ImmutableStringReference("CCC"),
                    ),
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        2,
                        0,
                        1,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            "Lkotlin/jvm/internal/Intrinsics;",
                            "b",
                            listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
                            "Z",
                        ),
                    ),
                    BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
                    BuilderInstruction21t(Opcode.IF_EQZ, 0, useOriginalLabel),
                    BuilderInstruction21c(
                        Opcode.SGET_OBJECT,
                        0,
                        ImmutableFieldReference("Ljava/lang/Boolean;", "FALSE", "Ljava/lang/Boolean;"),
                    ),
                    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
                ),
            )
            tabClass.methods.remove(target)
            tabClass.methods.add(replacement)
        }
    }
}
