package app.saketh.patches.webnovel.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.saketh.patches.webnovel.controls.hookAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOOKS = "Lapp/saketh/extension/theme/ThemeHooks;"
private const val CONTEXT = "Landroid/content/Context;"
private const val SETTINGS = "Lapp/saketh/extension/controls/PatchSettings;"
private const val SKIN = "Lskin/support/SkinCompatManager;"

// Both polarities preserve contrast next to native widgets that use fixed black or white text.
private val roles = listOf("base", "panel", "raised", "text", "muted", "accent", "soft", "on_accent", "border")
private val palettes = mapOf(
    "parchment" to "faf1e0 fffaf0 eedfc7 302219 66503d 7b431c efdbc0 fff6e5 d7c3a8",
    "parchment_night" to "251c17 30241d 3e3026 f8ecd9 c8ac90 edbc83 443122 342010 624b37",
    "midnight" to "edf2fc f6f9ff dfe8fa 192538 415574 37579b dbe6fa f5f8ff b7c8e7",
    "midnight_night" to "141c2d 192538 223047 e8edf9 a1b0ca 9fc0ff 2a3b5c 182741 415778",
    "moss" to "edf4e8 f6f9f2 e0edda 203324 465c47 285233 d8ead1 f4faef b9cfb1",
    "moss_night" to "19251c 213026 2a3e30 eaf1e4 acc2a8 a7cda0 314b37 192c20 4c6650",
    "catppuccin" to "eff1f5 e6e9ef dce0e8 4c4f69 5c5f77 7831d8 dce0e8 eff1f5 ccd0da",
    "catppuccin_night" to "1e1e2e 181825 313244 cdd6f4 bac2de cba6f7 313244 1e1e2e 45475a",
)

internal val communityPalettePatch = patch {
    dependsOn(themeHooksPatch)

    execute {
        resourceXml("res/values/colors.xml").use { colors ->
            for ((key, palette) in palettes) {
                val suffix = if (key.endsWith("_night")) "_night" else ""
                val theme = key.removeSuffix(suffix)
                val tones = palette.split(' ')
                check(tones.size == roles.size)
                roles.forEachIndexed { index, role ->
                    colors.root.appendChild("color") {
                        setAttribute("name", "saketh_${theme}_${role}$suffix")
                        text = "#${tones[index]}"
                    }
                }
            }
        }

        // WebNovel defers repainting background activities until they resume.
        val settings = mutableClassDefBy(SETTINGS)
        listOf("setCommunityTheme", "setIconPackStyle").forEach { name ->
            settings.methods.single { it.name == name }.apply {
                val exit = implementation!!.instructions.withIndex().single { it.value.opcode == Opcode.RETURN_VOID }
                hookAt(exit.index, """
                    invoke-static {}, $SKIN->getInstance()$SKIN
                    move-result-object p0
                    if-eqz p0, :done
                    invoke-virtual/range { p0 .. p0 }, Lskin/support/observe/SkinObservable;->notifyUpdateSkin()V
                    :done
                    nop
                """)
            }
        }

        val explore = "Lcom/qidian/Int/reader/category/CategoryTabFragment;"
        mutableClassDefBy(explore).methods.single { it.name == "applySkin" && it.parameterTypes.isEmpty() }.apply {
            // Refresh existing rank panels without waiting for Explore to reload its data.
            val exit = implementation!!.instructions.withIndex().single { it.value.opcode == Opcode.RETURN_VOID }
            hookAt(exit.index, """
                iget-object v0, p0, $explore->l:Lao/w2;
                if-eqz v0, :done
                iget-object v0, v0, Lao/w2;->r:Landroidx/constraintlayout/widget/ConstraintLayout;
                invoke-virtual { v0 }, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;
                move-result-object v0
                if-eqz v0, :done
                invoke-direct { p0 }, $explore->D2()V
                :done
                nop
            """)
        }

        val compat = mutableClassDefBy("Landroidx/core/content/a;")
        listOf("getColor", "getColorStateList", "getDrawable").forEach { name ->
            compat.methods.single { it.name == name && it.parameterTypes == listOf(CONTEXT, "I") }.apply {
                // Remap the ID before these methods overwrite their Context parameter.
                addInstructions(0, """
                    invoke-static/range { p0 .. p1 }, $HOOKS->communityColorResource(${CONTEXT}I)I
                    move-result p1
                """)
            }
        }

        // These builders use Resources directly after giving WebNovel's saved skin priority.
        listOf("q1", "m1", "t1").forEach { name ->
            mutableClassDefBy("Lcom/qidian/QDReader/utils/$name;").methods.single {
                it.name == "a" && it.parameterTypes == listOf("I") && it.returnType == "I"
            }.apply {
                val fallback = implementation!!.instructions.withIndex().single {
                    val call = (it.value as? ReferenceInstruction)?.reference as? MethodReference
                    call?.definingClass == "Landroid/content/res/Resources;" && call.name == "getColor" &&
                        call.parameterTypes.map(CharSequence::toString) == listOf("I")
                }
                hookAt(fallback.index, """
                    invoke-static/range { p0 .. p0 }, $HOOKS->communityColorResource(I)I
                    move-result p0
                """)
            }
        }
    }
}
