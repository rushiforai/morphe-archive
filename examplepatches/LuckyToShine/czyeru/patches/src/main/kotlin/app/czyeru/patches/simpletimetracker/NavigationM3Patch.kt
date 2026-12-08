package app.czyeru.patches.simpletimetracker

import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val TAB_LAYOUT = "Lcom/google/android/material/tabs/TabLayout;"
private const val INDICATOR_GRAVITY_CENTER = 1

private val navigationM3ResourcePatch = resourcePatch {
    execute {
        // The selected tab color at low alpha, so the selected icon, tinted with the full color, stays readable.
        get("res/color/morphe_tab_pill.xml").apply {
            parentFile.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <selector xmlns:android="http://schemas.android.com/apk/res/android">
                    <item android:alpha="0.2" android:color="?attr/appTabSelectedColor"/>
                </selector>
                """.trimIndent()
            )
        }
        get("res/drawable/morphe_tab_pill.xml").writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
                <item android:left="8dp" android:right="8dp">
                    <shape android:shape="rectangle">
                        <solid android:color="#FFFFFFFF"/>
                        <corners android:radius="16dp"/>
                    </shape>
                </item>
            </layer-list>
            """.trimIndent()
        )

        document("res/layout/main_fragment.xml").use { doc ->
            val tabs = doc.getElementsByTagName("com.google.android.material.tabs.TabLayout").let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }.firstOrNull { it.getAttribute("android:id").endsWith("id/mainTabs") }
                ?: throw PatchException("mainTabs TabLayout not found in main_fragment.xml.")
            tabs.setAttribute("app:tabIndicator", "@drawable/morphe_tab_pill")
            tabs.setAttribute("app:tabIndicatorColor", "@color/morphe_tab_pill")
            tabs.setAttribute("app:tabIndicatorHeight", "32dp")
            tabs.setAttribute("app:tabIndicatorFullWidth", "true")
            tabs.setAttribute("app:tabIndicatorGravity", "center")
        }
    }
}

@Suppress("unused")
val navigationM3Patch = bytecodePatch(
    name = "Material 3 navigation pill",
    description = "Draws a Material 3 pill behind the selected tab of the main navigation bar, at the top or the bottom.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    dependsOn(navigationM3ResourcePatch)

    execute {
        // updateNavBarPosition resets the indicator to the bottom edge each time the bar moves; center it instead.
        MainFragmentUpdateNavBarPositionFingerprint.method.apply {
            val index = instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == TAB_LAYOUT && it.name == "setSelectedTabIndicatorGravity"
                    }
            }
            if (index < 0) throw PatchException("setSelectedTabIndicatorGravity call not found in updateNavBarPosition.")
            val call = instructions[index] as FiveRegisterInstruction
            val tabs = call.registerC
            val gravity = call.registerD
            val source = instructions.subList(0, index).lastOrNull {
                it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == gravity
            }
            if (gravity > 15 || source?.opcode != Opcode.CONST_4 || (source as NarrowLiteralInstruction).narrowLiteral != 0) {
                throw PatchException("updateNavBarPosition no longer passes a constant 0 gravity.")
            }

            // The gravity register holds a shared 0 constant that the method reads again later, so restore it.
            replaceInstruction(index, "const/4 v$gravity, $INDICATOR_GRAVITY_CENTER")
            addInstructions(
                index + 1,
                """
                    invoke-virtual {v$tabs, v$gravity}, $TAB_LAYOUT->setSelectedTabIndicatorGravity(I)V
                    const/4 v$gravity, 0x0
                """
            )
        }
    }
}
