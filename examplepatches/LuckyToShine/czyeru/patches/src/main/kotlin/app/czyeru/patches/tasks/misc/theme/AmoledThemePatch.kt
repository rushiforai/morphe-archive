package app.czyeru.patches.tasks.misc.theme

import app.czyeru.patches.shared.Constants.COMPATIBILITY_TASKS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val COLOR_BLACK = "Landroidx/compose/ui/graphics/Color;->Black:J"
private const val FRAGMENT_ACTIVITY = "Landroidx/fragment/app/FragmentActivity;"

private const val IS_AMOLED = "czyeruIsAmoled"
private const val AMOLED_COLORS = "czyeruAmoledColors"
private const val AMOLED_SETTINGS_COLORS = "czyeruAmoledSettingsColors"
private const val BLACKEN = "czyeruBlacken"
private const val SETTINGS_SURFACE = "czyeruSettingsSurface"

// BaseTheme indexes. Only Black (free) and, with the option, Dark and System default (both free).
// Wallpaper (3) and Day/Night (4) are paid and are never touched.
private const val BLACK = 1
private const val DARK = 2
private const val SYSTEM_DEFAULT = 5

// ThemeBase.getSettingsSurfaceColor: SETTINGS_SURFACE_DARK 0xFF191920, SETTINGS_SURFACE_LIGHT 0xFFEFECF6.
private const val SETTINGS_SURFACE_DARK = -0xe6e6e0
private const val SETTINGS_SURFACE_LIGHT = -0x10130a

/** Surfaces made pure black. Text, accents, outlines, surfaceVariant and inverse (snackbar) colors stay. */
private val BLACK_FIELDS = setOf(
    "background",
    "surface",
    "surfaceDim",
    "surfaceContainerLowest",
    "surfaceContainerLow",
    "surfaceContainer",
    "surfaceContainerHigh",
    "surfaceContainerHighest",
)

private fun staticMethod(
    definingClass: String,
    name: String,
    parameters: List<String>,
    returnType: String,
    registers: Int,
    smali: String,
): MutableMethod = ImmutableMethod(
    definingClass,
    name,
    parameters.map { ImmutableMethodParameter(it, null, null) },
    returnType,
    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
    null,
    null,
    MutableMethodImplementation(registers),
).toMutable().apply { addInstructions(0, smali) }

private fun MutableMethod.invokeIndex(name: String): Int = instructions.indexOfFirst {
    (it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE) &&
        ((it as ReferenceInstruction).reference as MethodReference).name == name
}

private fun MutableMethod.rangeStart(index: Int) = (instructions[index] as RegisterRangeInstruction).startRegister

@Suppress("unused")
val amoledThemePatch = bytecodePatch(
    name = "AMOLED theme",
    description = "Makes the free Black theme pure black (#000000) everywhere: lists, cards, " +
        "dialogs, menus, the navigation bar and the settings screens. Other themes don't change " +
        "unless you turn on the option.",
    default = false,
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_TASKS)

    val applyToDark by booleanOption(
        key = "applyToDark",
        default = false,
        title = "Also for Dark and System default",
        description = "Also make the Dark theme, and System default while the phone is in dark " +
            "mode, pure black.",
        required = true,
    )

    execute {
        val dark = applyToDark == true

        // The 48 colors in constructor order, read from the constructor's own field writes.
        val fields = ColorSchemeConstructorFingerprint.method.instructions
            .filter { it.opcode == Opcode.IPUT_WIDE }
            .map { ((it as ReferenceInstruction).reference as FieldReference).name }
        if (fields.size != 48 || !fields.containsAll(BLACK_FIELDS)) {
            throw PatchException("ColorScheme in this Tasks.org build doesn't have the expected 48 colors.")
        }

        // v0: source scheme, v1-v2: wide temp, v3: new scheme, v4-v99: the 48 colors, v100: p0.
        val blacken = buildString {
            appendLine("move-object/from16 v0, p0")
            appendLine("new-instance v3, $COLOR_SCHEME")
            fields.forEachIndexed { i, field ->
                val reg = 4 + 2 * i
                if (field in BLACK_FIELDS) {
                    appendLine("sget-wide v$reg, $COLOR_BLACK")
                } else {
                    appendLine("iget-wide v1, v0, $COLOR_SCHEME->$field:J")
                    appendLine("move-wide/from16 v$reg, v1")
                }
            }
            appendLine("invoke-direct/range {v3 .. v99}, $COLOR_SCHEME-><init>(${"J".repeat(48)})V")
            appendLine("return-object v3")
        }

        val darkThemes = if (dark) {
            """
                if-eqz p1, :no
                const/4 v0, $DARK
                if-eq p0, v0, :yes
                const/4 v0, $SYSTEM_DEFAULT
                if-eq p0, v0, :yes
            """
        } else {
            ""
        }
        val isAmoled = """
            const/4 v0, $BLACK
            if-eq p0, v0, :yes
            $darkThemes
            :no
            const/4 v0, 0x0
            return v0
            :yes
            const/4 v0, 0x1
            return v0
        """

        val isAmoledRef = "$TASKS_THEME_KT->$IS_AMOLED(IZ)Z"
        val blackenRef = "$TASKS_THEME_KT->$BLACKEN($COLOR_SCHEME)$COLOR_SCHEME"

        val themeClass = TasksThemeFingerprint.classDef
        if (themeClass.methods.any { it.name == IS_AMOLED }) {
            throw PatchException("AMOLED theme was already applied to this APK.")
        }
        themeClass.methods.addAll(
            listOf(
                staticMethod(TASKS_THEME_KT, IS_AMOLED, listOf("I", "Z"), "Z", 3, isAmoled),
                staticMethod(TASKS_THEME_KT, BLACKEN, listOf(COLOR_SCHEME), COLOR_SCHEME, 101, blacken),
                // (scheme, theme, isDark): the scheme, blackened when the theme is AMOLED.
                staticMethod(
                    TASKS_THEME_KT, AMOLED_COLORS, listOf(COLOR_SCHEME, "I", "Z"), COLOR_SCHEME, 4,
                    """
                        invoke-static {p1, p2}, $isAmoledRef
                        move-result v0
                        if-eqz v0, :keep
                        invoke-static {p0}, $blackenRef
                        move-result-object p0
                        :keep
                        return-object p0
                    """,
                ),
                // (parent, settings): settings blackened when the app scheme under it was.
                staticMethod(
                    TASKS_THEME_KT, AMOLED_SETTINGS_COLORS, listOf(COLOR_SCHEME, COLOR_SCHEME), COLOR_SCHEME, 6,
                    """
                        iget-wide v0, p0, $COLOR_SCHEME->surface:J
                        sget-wide v2, $COLOR_BLACK
                        cmp-long v0, v0, v2
                        if-nez v0, :keep
                        invoke-static {p1}, $blackenRef
                        move-result-object p1
                        :keep
                        return-object p1
                    """,
                ),
            ),
        )

        // TasksTheme: blacken the scheme right before the theme call. v0 holds the theme index;
        // isDark is the second argument of the dynamicColorScheme call (after the seed color long).
        TasksThemeFingerprint.method.apply {
            val call = themeCallIndex()
            val dynamic = invokeIndex("dynamicColorScheme-N98v4SY\$default")
            if (call < 0 || dynamic < 0) throw PatchException("TasksTheme changed in this Tasks.org build.")
            val scheme = rangeStart(call)
            val isDark = rangeStart(dynamic) + 2
            if (scheme > 15 || isDark > 15) throw PatchException("TasksTheme registers changed in this Tasks.org build.")
            addInstructions(
                call,
                """
                    invoke-static {v$scheme, v0, v$isDark}, $TASKS_THEME_KT->$AMOLED_COLORS(${COLOR_SCHEME}IZ)$COLOR_SCHEME
                    move-result-object v$scheme
                """,
            )
        }

        // TasksSettingsTheme: the settings copy (gray surface and cards) follows the app scheme.
        TasksSettingsThemeContentFingerprint.method.apply {
            val call = themeCallIndex()
            val copy = invokeIndex("copy-_VG5OTI\$default")
            if (call < 0 || copy < 0) throw PatchException("TasksSettingsTheme changed in this Tasks.org build.")
            val scheme = rangeStart(call)
            val parent = rangeStart(copy)
            if (scheme > 15 || parent > 15) {
                throw PatchException("TasksSettingsTheme registers changed in this Tasks.org build.")
            }
            addInstructions(
                call,
                """
                    invoke-static {v$parent, v$scheme}, $TASKS_THEME_KT->$AMOLED_SETTINGS_COLORS($COLOR_SCHEME$COLOR_SCHEME)$COLOR_SCHEME
                    move-result-object v$scheme
                """,
            )
        }

        // ThemeBase.getSettingsSurfaceColor (window behind the settings screens): same rule.
        GetSettingsSurfaceColorFingerprint.method.apply {
            val literals = instructions.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
            if (SETTINGS_SURFACE_DARK !in literals || SETTINGS_SURFACE_LIGHT !in literals) {
                throw PatchException("The settings surface colors changed in this Tasks.org build.")
            }
            GetSettingsSurfaceColorFingerprint.classDef.methods.add(
                staticMethod(
                    THEME_BASE, SETTINGS_SURFACE, listOf(THEME_BASE, FRAGMENT_ACTIVITY), "I", 4,
                    """
                        invoke-virtual {p0, p1}, $THEME_BASE->isDarkTheme($FRAGMENT_ACTIVITY)Z
                        move-result v0
                        if-eqz v0, :light
                        iget v1, p0, $THEME_BASE->index:I
                        invoke-static {v1, v0}, $isAmoledRef
                        move-result v1
                        if-eqz v1, :dark
                        const/high16 v0, -0x1000000
                        return v0
                        :dark
                        const v0, $SETTINGS_SURFACE_DARK
                        return v0
                        :light
                        const v0, $SETTINGS_SURFACE_LIGHT
                        return v0
                    """,
                ),
            )
            removeInstructions(0, instructions.size)
            addInstructions(
                0,
                """
                    invoke-static {p0, p1}, $THEME_BASE->$SETTINGS_SURFACE($THEME_BASE$FRAGMENT_ACTIVITY)I
                    move-result p0
                    return p0
                """,
            )
        }
    }
}
