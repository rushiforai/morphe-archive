package app.morphe.patches.tinder.glass

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode

private const val GLASS = "Lapp/morphe/extension/tinder/patches/TinderGlass;"

/**
 * Barra de abas inferior (layout `main_view_nav_toolbar`, id `main_tab_layout`).
 * A classe não é ofuscada porque o nome é inflado por XML; o construtor (Context, AttributeSet)
 * é o único e termina em `return-void` (17.46.1: 15 instruções, `.registers 3`, p0 = v0).
 * Fonte da âncora: análise estática do APK 17460123 (classes.dex).
 */
private object BottomTabLayoutConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/design/tabbedpagelayout/BottomTabLayout;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

/**
 * Gamepad do swipe (layout `main_cardstack_recs_view`, id `recs_gamepad`). Mesmo raciocínio:
 * classe inflada por XML, construtor (Context, AttributeSet) único terminando em `return-void`
 * (17.46.1: 22 instruções, `.registers 4`, p0 = v1).
 */
private object GamepadViewConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/feature/mainrecscardstack/internal/view/GamepadView;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

@Suppress("unused")
val tinderGlassPatch = bytecodePatch(
    name = "Tinder Glass UI",
    description = "Frosted-glass look for the main screen: floating pill tab bar, glass gamepad " +
        "buttons and header controls.",
    default = false,
) {
    // Âncoras verificadas só na 17.46.1; a 17.44.0 não foi analisada.
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        listOf(
            BottomTabLayoutConstructorFingerprint to "nav",
            GamepadViewConstructorFingerprint to "gamepad",
        ).forEach { (fingerprint, hook) ->
            fingerprint.method.apply {
                val instructions = implementation!!.instructions.toList()
                val last = instructions.lastIndex
                check(instructions[last].opcode == Opcode.RETURN_VOID) {
                    "Tinder Glass: ${fingerprint.javaClass.simpleName} does not end in return-void"
                }
                // p0 = this (a view recém-construída); só lemos p0, nenhum registrador novo.
                addInstructions(last, "invoke-static {p0}, $GLASS->$hook(Landroid/view/View;)V")
            }
        }
    }
}
