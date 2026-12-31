package io.github.slyakotdev.patches.cbcgem.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.EXTENSION
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_TRUE
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.calls
import io.github.slyakotdev.patches.cbcgem.shared.classFrom
import io.github.slyakotdev.patches.cbcgem.shared.fieldUses
import io.github.slyakotdev.patches.cbcgem.shared.fillStub
import io.github.slyakotdev.patches.cbcgem.shared.indexOf
import io.github.slyakotdev.patches.cbcgem.shared.indexOfCall
import io.github.slyakotdev.patches.cbcgem.shared.isTvApp
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.methodOf
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.registerAt
import io.github.slyakotdev.patches.cbcgem.shared.strings

private const val HOME = "${EXTENSION}HomeScreen;"

@Suppress("unused")
val cleanHomeScreenPatch = patch(
    name = "Clean up the home screen",
    description = "Hides the large rotating carousel at the top of CBC Gem's home screen, and lets you hide " +
        "other rows or open the app on My Gem. Choose what to hide in the app: My Gem, Settings, Patch " +
        "settings. On Android TV: My Gem (or Sign in), Patch settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(appCodePatch, patchSettingsPatch)

    execute {
        describeRows()
        if (isTvApp) filterTvRows() else filterPhoneRows()
        fillStub("PatchSettings", "homeEnabled", RETURN_TRUE)
    }
}

private fun filterPhoneRows() {
    // The list adapter is shared with the category ("hub") and catch-up pages, so only the home
    // screen's own call to it is redirected.
    val showRows = methodFrom("OttMultiLineupRecyclerViewAdapter.kt", "the row list") {
        returnType == "V" && "items" in strings && "adParameters" in strings
    }
    methodFrom("OttHomeFragment.kt", "the home screen's rows") {
        calls.any { it.definingClass == showRows.definingClass && it.name == showRows.name }
    }.apply {
        val call = indexOfCall("the row list") {
            definingClass == showRows.definingClass && name == showRows.name
        }
        val registers = getInstruction<FiveRegisterInstruction>(call)
            .run { listOf(registerC, registerD, registerE, registerF, registerG) }
        replaceInstruction(
            call,
            "invoke-static {${registers.joinToString { "v$it" }}}, $HOME->show(Ljava/lang/Object;" +
                "Ljava/util/List;Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;)V",
        )
    }
    val (_, tier, _, adParameters) = showRows.args
    fillStub(
        "HomeScreen", "submit",
        """
            check-cast p0, ${showRows.definingClass}
            check-cast p2, $tier
            check-cast p4, $adParameters
            invoke-virtual {p0, p1, p2, p3, p4}, ${showRows.definingClass}->${showRows.name}(Ljava/util/List;${tier}Ljava/util/List;$adParameters)V
            return-void
        """,
    )

    // Connects the bottom bar to the navigation controller.
    methodOf("Ltv/tou/android/home/views/activities/MainActivity;", "the bottom bar") {
        calls.any { it.name == "setOnItemSelectedListener" }
    }.apply {
        val call = indexOfCall("the bottom bar listener") { name == "setOnItemSelectedListener" }
        val bar = getInstruction<FiveRegisterInstruction>(call).registerC
        addInstructions(
            call + 1,
            "invoke-static {p0, v$bar}, $HOME->onBottomBar(Landroid/app/Activity;Landroid/view/View;)V",
        )
    }
}

/** Tells the carousel and the rows with a title apart. */
private fun describeRows() {
    // `Lineup.Carousel`, and the rows with a title: CBC's own (`Content`) and the user's (the rest).
    fun row(name: String) = classFrom("Lineup.kt", "the $name row") {
        methods.any { method -> method.name == "toString" && method.strings.any { it.startsWith("$name(") } }
    }
    fillStub(
        "HomeScreen", "isCarousel",
        """
            instance-of p0, p0, ${row("Carousel").type}
            return p0
        """,
    )
    val titles = listOf("Content", "PersonalizedLineup", "PersonalizedLineups").map { name ->
        val row = row(name)
        // toString() reads the fields in the order in which it names them.
        val describe = row.methods.single { it.name == "toString" }
        val title = describe.fieldUses.elementAt(describe.strings.indexOfFirst { it.endsWith("title=") })
        methodOf(row.type, "the row title") {
            name != "toString" && returnType == "Ljava/lang/String;" && args.isEmpty() &&
                fieldUses.toList().singleOrNull()?.name == title.name
        }
    }
    fillStub(
        "HomeScreen", "title",
        titles.withIndex().joinToString("\n") { (index, getTitle) ->
            """
                instance-of t0, p0, ${getTitle.definingClass}
                if-eqz t0, :next$index
                check-cast p0, ${getTitle.definingClass}
                invoke-virtual {p0}, ${getTitle.definingClass}->${getTitle.name}()Ljava/lang/String;
                move-result-object p0
                return-object p0
                :next$index
                nop
            """
        },
    )
}

private fun filterTvRows() {
    // Receives the rows from the view model and fills the leanback list with them.
    methodFrom("HomeFragmentTV.kt", "the home screen's rows") {
        name == "invokeSuspend" && calls.any { it.name == "requireContext" }
    }.apply {
        val rows = indexOf("the rows") {
            opcode == Opcode.CHECK_CAST && (this as ReferenceInstruction).reference.toString() == "Ljava/util/List;"
        }
        val register = registerAt(rows)
        val page = classDefBy(definingClass).instanceFields.single { it.type == "Landroid/view/View;" }.name
        addInstructions(
            rows + 1,
            """
                move-object/from16 t0, p0
                iget-object t0, t0, $definingClass->$page:Landroid/view/View;
                invoke-static {v$register, t0}, $HOME->tvRows(Ljava/util/List;Landroid/view/View;)Ljava/util/List;
                move-result-object v$register
            """,
        )
    }
}
