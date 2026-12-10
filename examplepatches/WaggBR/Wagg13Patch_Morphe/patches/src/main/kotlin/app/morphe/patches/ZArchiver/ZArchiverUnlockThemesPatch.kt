package app.morphe.patches.zarchiver

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 1.0.10 (versionCode 101035), NÃO TESTADO em aparelho.
//
// A versão gratuita do ZArchiver já traz 6 temas prontos (Dark, Light, Light e Dark, Black/AMOLED,
// Auto, E Ink) com 21 estilos cada (base, Dynamic e 19 cores de destaque), mas bloqueia a escolha de
// DUAS maneiras ("For Donate/Pro version users only"):
//   1) res/xml/pref_gui.xml: a ListPreference "iTheme" está com android:enabled="false" e aponta
//      para o array de valores errado (OPT_LIST_FILE_SORT_VALUE, só 0..3);
//   2) s0.b.m(Context,Z,b$a): ao ler "iTheme" soma 1 ao valor e só mantém o resultado se for 6
//      (E Ink); qualquer outro vira 1 (Dark). Por isso mesmo mexendo em prefs nada mudava.
// Além disso s0.b.c() só devolve estilos do tema escuro (array p, 21 ids). Este patch:
//   - tira o bloqueio da tela de ajustes (resourcePatch abaixo);
//   - troca o `move v8, v2` que zera o tema por nop (índice vale 1..6 e é limitado no resolvedor);
//   - faz c() delegar a um método novo (w13ThemeStyle) que escolhe o estilo certo do tema
//     escolhido numa tabela 6x21 (embutida como string; só os 16 bits baixos do id, prefixo 0x7f0d).
//
// Limitação conhecida: o FloatingActionMenu monta o ícone do botão "+" com o estilo AppTheme.Dark
// fixo, então nos temas claros a cor desse botão pode destoar. Não corrigido aqui.
// ============================================================================

private const val SETTINGS_CLASS = "Ls0/b;"
private const val STYLE_HELPER = "w13ThemeStyle"
private const val THEME_PREFERENCE_KEY = "iTheme"
private const val ACCENT_COUNT = 21

// Gerada do public.xml do APK 1.0.10: 6 temas x 21 estilos (base, Dynamic, 19 acentos), na ordem
// dos acentos do próprio app. Só os 16 bits baixos; o prefixo 0x7f0d0000 é somado no smali.
private val THEME_STYLE_LOW_BITS: List<List<Int>> = listOf(
    // Dark
    listOf(0x01, 0x48, 0x2e, 0x2f, 0x26, 0x29, 0x1b, 0x2a, 0x23, 0x30, 0x27, 0x2b, 0x2c, 0x31, 0x1a, 0x2d, 0x25, 0x1d, 0x28, 0x1c, 0x24),
    // Light
    listOf(0x51, 0x4b, 0x95, 0x96, 0x8d, 0x90, 0x82, 0x91, 0x8a, 0x97, 0x8e, 0x92, 0x93, 0x98, 0x81, 0x94, 0x8c, 0x84, 0x8f, 0x83, 0x8b),
    // Light and Dark
    listOf(0x52, 0x4e, 0x65, 0x66, 0x5d, 0x60, 0x55, 0x61, 0x5a, 0x67, 0x5e, 0x62, 0x63, 0x68, 0x54, 0x64, 0x5c, 0x57, 0x5f, 0x56, 0x5b),
    // Black (AMOLED)
    listOf(0x02, 0x49, 0x13, 0x14, 0x0b, 0x0e, 0x04, 0x0f, 0x08, 0x15, 0x0c, 0x10, 0x11, 0x16, 0x03, 0x12, 0x0a, 0x06, 0x0d, 0x05, 0x09),
    // Auto Light/Dark
    listOf(0x32, 0x4a, 0x42, 0x43, 0x3a, 0x3d, 0x34, 0x3e, 0x37, 0x44, 0x3b, 0x3f, 0x40, 0x45, 0x33, 0x41, 0x39, 0x36, 0x3c, 0x35, 0x38),
    // E Ink
    listOf(0x6a, 0x4f, 0x7b, 0x7c, 0x73, 0x76, 0x6c, 0x77, 0x70, 0x7d, 0x74, 0x78, 0x79, 0x7e, 0x6b, 0x7a, 0x72, 0x6e, 0x75, 0x6d, 0x71),
)

private val THEME_COUNT = THEME_STYLE_LOW_BITS.size

// Cada id vira um \uXXXX dentro de um const-string; o smali converte de volta com String.charAt.
private val STYLE_TABLE_SMALI = THEME_STYLE_LOW_BITS.flatten().joinToString("") { "\\u%04x".format(it) }

internal object ThemeLoadFingerprint : Fingerprint(
    definingClass = SETTINGS_CLASS,
    name = "m",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z", "Ls0/b\$a;"),
)

internal object ThemeStyleFingerprint : Fingerprint(
    definingClass = SETTINGS_CLASS,
    name = "c",
    returnType = "I",
    parameters = listOf(),
)

private fun Element.attributeIs(name: String, value: String) = getAttribute(name) == value

/** Libera a preferência de tema em res/xml(-v33)/pref_gui.xml e aponta para os valores certos. */
internal val zarchiverThemePreferenceResourcePatch = resourcePatch {
    execute {
        for (directory in listOf("xml", "xml-v33")) {
            document("res/$directory/pref_gui.xml").use { doc ->
                val all = doc.getElementsByTagName("*")
                val preference = (0 until all.length)
                    .map { all.item(it) as Element }
                    .firstOrNull { it.attributeIs("android:key", THEME_PREFERENCE_KEY) }
                    ?: throw PatchException("ZArchiver: preferência '$THEME_PREFERENCE_KEY' não encontrada em $directory/pref_gui.xml")
                preference.removeAttribute("android:enabled")
                preference.setAttribute("android:entryValues", "@array/OPT_LIST_THEME_VALUE")
                preference.setAttribute("android:summary", "%s")
            }
        }
    }
}

/** Índice da instrução `move` que s0.b.m usa para descartar qualquer tema que não seja E Ink. */
internal fun themeResetMoveIndex(method: MutableMethod): Int {
    val instructions = method.instructions.toList()
    val keyIndex = instructions.indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as? StringReference)?.string == THEME_PREFERENCE_KEY
    }
    if (keyIndex < 0) throw PatchException("ZArchiver: string '$THEME_PREFERENCE_KEY' não encontrada em s0.b.m (versão diferente da 1.0.10?)")

    // const-string, getString, move-result-object, invoke-static i0, move-result, add-int/2addr,
    // const/4 6, if-eq, move  -> o `move` é o que queremos neutralizar.
    val window = (keyIndex + 1 until minOf(keyIndex + 14, instructions.size))
    val ifEq = window.firstOrNull { instructions[it].opcode == Opcode.IF_EQ }
        ?: throw PatchException("ZArchiver: if-eq do filtro de tema não encontrado")
    val sixLoad = instructions[ifEq - 1]
    val isSix = sixLoad.opcode == Opcode.CONST_4 && (sixLoad as WideLiteralInstruction).wideLiteral == 6L
    val isMove = instructions[ifEq + 1].opcode == Opcode.MOVE
    if (!isSix || !isMove) throw PatchException("ZArchiver: filtro de tema com formato inesperado (versão diferente da 1.0.10?)")
    return ifEq + 1
}

@Suppress("unused")
val zarchiverUnlockThemesPatch = bytecodePatch(
    name = "Unlock themes",
    description = "Enables the six built-in themes, including Black (AMOLED), and their accent colors. " +
        "The free version keeps them locked.",
    default = true,
) {
    compatibleWith(ZArchiverCompatibility.ZARCHIVER)
    dependsOn(zarchiverThemePreferenceResourcePatch)

    execute {
        // 1) Não descarta mais o tema escolhido (o resolvedor abaixo limita o índice).
        val load = ThemeLoadFingerprint.method
        load.replaceInstruction(themeResetMoveIndex(load), "nop")

        // 2) Resolvedor de estilo: método novo com a tabela 6x21 e c() delegando a ele.
        val settings = mutableClassDefBy(ThemeStyleFingerprint.classDef)
        val helper = MutableMethod(
            ImmutableMethod(
                SETTINGS_CLASS,
                STYLE_HELPER,
                emptyList(),
                "I",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(4),
            ),
        ).apply {
            addInstructionsWithLabels(
                0,
                """
                    sget v0, $SETTINGS_CLASS->h:I
                    and-int/lit16 v1, v0, 0xff
                    and-int/lit16 v0, v0, 0xf00
                    shr-int/lit8 v0, v0, 0x8
                    if-lez v0, :fallback_theme
                    const/4 v2, $THEME_COUNT
                    if-le v0, v2, :theme_ok
                    :fallback_theme
                    const/4 v0, 0x1
                    :theme_ok
                    add-int/lit8 v0, v0, -0x1
                    const/16 v2, $ACCENT_COUNT
                    if-lt v1, v2, :accent_ok
                    const/4 v1, 0x0
                    :accent_ok
                    mul-int/2addr v0, v2
                    add-int/2addr v0, v1
                    const-string v1, "$STYLE_TABLE_SMALI"
                    invoke-virtual {v1, v0}, Ljava/lang/String;->charAt(I)C
                    move-result v0
                    const/high16 v1, 0x7f0d0000
                    add-int/2addr v0, v1
                    return v0
                """,
            )
        }
        settings.methods.add(helper)

        ThemeStyleFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $SETTINGS_CLASS->$STYLE_HELPER()I
                move-result v0
                return v0
            """,
        )
    }
}
