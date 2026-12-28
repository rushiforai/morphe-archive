package app.showshin.patches.chesscom.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.showshin.patches.chesscom.misc.settings.settingsPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.markFeaturePatched
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOME_TABS = "${Constants.EXTENSION_PACKAGE}/home/HomeTabs;"
private const val NAV_TAB = "Lcom/chess/navigationinterface/NavigationFragmentHomeTab;"
private const val TRAIN_TAB = "Lcom/chess/navigationinterface/NavigationFragmentHomeTab\$Train;"

/** toString() of the bottom bar's state. */
internal object NavigationBarStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("NavigationBarState(playTabBadge="),
)

@Suppress("unused")
val customTabsPatch = bytecodePatch(
    name = "Customize bottom bar",
    description = "Choose the tabs between Home and More (Puzzles, Learn, Watch, Bots, Train) and " +
        "their order, in Showshin's Patches → Bottom bar.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("customTabsPatched")

        val stateClass = mutableClassDefBy(NavigationBarStateToStringFingerprint.originalClassDef)

        // 4.10.18: NavigationBarState.tabs() returns [Play, middle tabs..., More].
        val tabsMethod = stateClass.methods.singleOrNull {
            it.returnType == "Ljava/util/List;" && it.parameterTypes.isEmpty()
        }
        if (tabsMethod != null) {
            tabsMethod.apply {
                val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                val register = getInstruction<OneRegisterInstruction>(returnIndex).registerA
                addInstructions(
                    returnIndex,
                    """
                        invoke-static/range { v$register .. v$register }, $HOME_TABS->tabs(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$register
                    """,
                )
            }
        } else {
            // 4.10.23: the state keeps only the middle tabs (I, I, List, Z); 4.10.40 added a Z before List.
            stateClass.methods.single { method ->
                val p = method.parameterTypes.map { type -> type.toString() }
                method.name == "<init>" && (p == listOf("I", "I", "Ljava/util/List;", "Z") ||
                    p == listOf("I", "I", "Z", "Ljava/util/List;", "Z"))
            }.apply {
                val listReg = "p${parameterTypes.indexOfFirst { it.toString() == "Ljava/util/List;" } + 1}"
                addInstructions(
                    0,
                    """
                        invoke-static/range { $listReg .. $listReg }, $HOME_TABS->middleTabs(Ljava/util/List;)Ljava/util/List;
                        move-result-object $listReg
                    """,
                )
            }
            // The bar composable prepends Play and Puzzles itself; drop Puzzles when it is off.
            val homeScreen = "Lcom/chess/home/ui/HomeScreen;"
            // Find the builders on the immutable classes and make mutable only those that get a
            // hook: making a class mutable rewrites it into a new DEX file, and this scan visits
            // every class in the app.
            val barBuilders = mutableListOf<Pair<String, Method>>()
            classDefForEach { classDef ->
                classDef.methods.forEach { method ->
                    val implementation = method.implementation ?: return@forEach
                    val touchesScreens = implementation.instructions.any { instruction ->
                        ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == homeScreen
                    }
                    if (touchesScreens) barBuilders += classDef.type to method
                }
            }
            var tabListHooks = 0
            barBuilders.forEach { (type, builder) ->
                mutableClassDefBy(type).methods.first {
                    it.name == builder.name && it.parameterTypes == builder.parameterTypes &&
                        it.returnType == builder.returnType
                }.apply {
                    val snapshot = instructions.toList()
                    // The app's copy of Kotlin's toCollection (com/google/android/vl0.q0) became a
                    // plain kotlin.collections.CollectionsKt.r0 call in 4.10.27; match the shape.
                    val inserts = snapshot.indices.filter { index ->
                        val reference = (snapshot[index] as? ReferenceInstruction)?.reference as? MethodReference
                        snapshot[index].opcode == Opcode.INVOKE_STATIC && reference != null &&
                            reference.parameterTypes.map(CharSequence::toString) ==
                            listOf("Ljava/lang/Iterable;", "Ljava/util/Collection;") &&
                            snapshot.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
                    }
                    inserts.sortedDescending().forEach { index ->
                        val reference = (snapshot[index] as? ReferenceInstruction)?.reference as? MethodReference
                        if (reference?.returnType !in setOf(
                                "Ljava/util/ArrayList;", "Ljava/util/List;", "Ljava/util/Collection;",
                            )
                        ) {
                            throw PatchException("The bottom bar list builder does not return a list")
                        }
                        val register = (snapshot[index + 1] as OneRegisterInstruction).registerA
                        addInstructions(
                            index + 2,
                            """
                                invoke-static/range { v$register .. v$register }, $HOME_TABS->finalTabs(Ljava/util/List;)Ljava/util/List;
                                move-result-object v$register
                            """,
                        )
                        tabListHooks++
                    }
                }
            }
            if (tabListHooks == 0) throw PatchException("The bottom bar tab list was not found")

            // 4.10.23 sends the Train tab to Watch for accounts outside chess.com's experiment.
            // The patch puts Train in the bar itself, so a tap must keep the route it was given.
            val normalizers = mutableListOf<Pair<String, Method>>()
            classDefForEach { classDef ->
                classDef.methods.forEach { method ->
                    val returnsTab = method.returnType == NAV_TAB &&
                        method.parameterTypes.map(CharSequence::toString) == listOf(NAV_TAB)
                    val touchesTrain = method.implementation?.instructions?.any { instruction ->
                        ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
                            ?.definingClass == TRAIN_TAB
                    } == true
                    if (returnsTab && touchesTrain) normalizers += classDef.type to method
                }
            }
            if (normalizers.size != 1) {
                throw PatchException("Found ${normalizers.size} bottom bar tab normalizers")
            }
            val (normalizerType, normalizer) = normalizers.single()
            mutableClassDefBy(normalizerType).methods.first {
                it.name == normalizer.name && it.parameterTypes == normalizer.parameterTypes &&
                    it.returnType == normalizer.returnType
            }.apply {
                if (implementation!!.registerCount - parameterTypes.size < 1) {
                    throw PatchException("Too few registers in the bottom bar tab normalizer")
                }
                addInstructions(
                    0,
                    """
                        invoke-static { p1 }, $HOME_TABS->keepsRoute(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :morphe_keep_route
                        return-object p1
                        :morphe_keep_route
                        nop
                    """,
                )
            }
        }
    }
}
