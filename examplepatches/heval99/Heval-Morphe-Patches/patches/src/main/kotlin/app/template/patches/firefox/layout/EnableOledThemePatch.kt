package app.template.patches.firefox.layout

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.firefox.shared.SETTINGS
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.firefoxClass
import app.template.patches.firefox.shared.insns
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.moveResultRegister
import app.template.patches.firefox.shared.params
import app.template.patches.firefox.shared.readClass
import app.template.patches.firefox.shared.registers
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val FENIX_CORE = "Lorg/mozilla/fenix/components/Core;"
private const val GECKO_ENGINE_VIEW = "Lmozilla/components/browser/engine/gecko/GeckoEngineView;"
private const val SURFACE_COLOR = "fx_mobile_surface"

// GeckoEngineView.DARK_COVER (0xFF2A2A2E), painted over a page until its first paint.
private const val DARK_PAGE_COVER = -14013906

private const val CONTEXT_KT = "Lorg/mozilla/fenix/ext/ContextKt;"
private const val COMPONENTS = "Lorg/mozilla/fenix/components/Components;"

@Suppress("unused")
val enableOledThemePatch = bytecodePatch(
    name = "Enable OLED theme",
    description = "Adds the app's own pure black theme, Darkest, to Settings > Customize.",
) {
    compatibleWith(COMPATIBILITY_FIREFOX)

    execute {
        // ── 1. The "Darkest" row in Settings > Customize is shown ───────────────────────────
        //  Its visibility is Settings.getEnableOledTheme(): the stored value of the Secret
        //  Settings switch, else the Nimbus feature oled-theme (off). Only that default becomes
        //  true, so the Secret Settings switch still works. The key is read from the property's
        //  own delegate. Everything behind the row is stock: it stores the choice, switches to
        //  night mode and recreates the activity, and the views, the Compose theme and the system
        //  bars all read Settings.getShouldUseOledTheme().
        val getter = concreteMethod(SETTINGS, "getEnableOledTheme", emptyList())
        val delegate = readClass(SETTINGS).fields.singleOrNull { it.name == "enableOledTheme\$delegate" }
            ?: throw PatchException("$SETTINGS has no enableOledTheme\$delegate")
        val key = readClass(delegate.type).fields
            .singleOrNull { it.type == "Ljava/lang/String;" && !AccessFlags.STATIC.isSet(it.accessFlags) }
            ?: throw PatchException("${delegate.type} does not hold exactly one String, the preference key")
        val preferences = concreteMethod(SETTINGS, "getPreferences", emptyList())
        if (getter.returnType != "Z" || preferences.returnType != "Landroid/content/SharedPreferences;") {
            throw PatchException("$SETTINGS: getEnableOledTheme or getPreferences changed its type")
        }
        if (getter.implementation!!.registerCount < 3) throw PatchException("$SETTINGS->getEnableOledTheme has no two locals")
        getter.addInstructionsChecked(
            0,
            """
                iget-object v0, p0, $SETTINGS->${delegate.name}:${delegate.type}
                iget-object v0, v0, ${delegate.type}->${key.name}:${key.type}
                invoke-virtual {p0}, $SETTINGS->getPreferences()Landroid/content/SharedPreferences;
                move-result-object p0
                const/4 v1, 0x1
                invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
                move-result p0
                return p0
            """,
        )

        // ── 2. The empty page behind a tab is black too ─────────────────────────────────────
        //  Core builds the engine settings with clearColor = R.color.fx_mobile_surface, which is
        //  dark grey (#1d1b1f) in every dark theme. Read once, when the engine is created.
        val engineSettings = firefoxClass(FENIX_CORE).methods.filter { method ->
            method.insns().any { it.opcode == Opcode.SGET && it.fieldRef()?.name == SURFACE_COLOR }
        }.singleOrNull() ?: throw PatchException("$FENIX_CORE: not exactly one method reads R.color.$SURFACE_COLOR")
        val insns = engineSettings.insns()
        val color = insns.indices.single { insns[it].opcode == Opcode.SGET && insns[it].fieldRef()?.name == SURFACE_COLOR }
        val getColor = insns[color + 1]
        if (getColor.opcode != Opcode.INVOKE_VIRTUAL ||
            getColor.methodRef()?.let { it.definingClass == "Landroid/content/Context;" && it.name == "getColor" } != true
        ) {
            throw PatchException("$FENIX_CORE->${engineSettings.name}: R.color.$SURFACE_COLOR does not go into Context.getColor")
        }
        val clearColor = engineSettings.moveResultRegister(color + 2)
        // The next call's result register is free until that call returns.
        val free = engineSettings.moveResultRegister(color + 4)
        if (free in insns[color + 3].registers()) {
            throw PatchException("$FENIX_CORE->${engineSettings.name}: v$free is still read after the clear colour")
        }
        engineSettings.blackWhenOled(
            index = color + 3,
            context = (getColor as FiveRegisterInstruction).registerC,
            color = clearColor,
            scratch = free,
        )

        // ── 3. So is the cover GeckoView paints until a page draws ──────────────────────────
        val setColorScheme = firefoxClass(GECKO_ENGINE_VIEW).methods.filter { method ->
            method.insns().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == DARK_PAGE_COVER }
        }.singleOrNull() ?: throw PatchException("$GECKO_ENGINE_VIEW: not exactly one method uses the dark page cover")
        val scheme = setColorScheme.insns()
        val dark = scheme.indices.single { (scheme[it] as? NarrowLiteralInstruction)?.narrowLiteral == DARK_PAGE_COVER }
        val coverColor = (scheme[dark] as OneRegisterInstruction).registerA
        val cover = scheme.getOrNull(dark + 1) as? FiveRegisterInstruction
        if (cover == null || cover.methodRef()?.name != "coverUntilFirstPaint" || cover.registerCount != 2 ||
            cover.registerD != coverColor || scheme.getOrNull(dark + 2)?.opcode != Opcode.RETURN_VOID
        ) {
            throw PatchException("$GECKO_ENGINE_VIEW->${setColorScheme.name}: the dark cover is not painted and returned from at once")
        }
        val view = cover.registerC
        // Nothing but the cover call and the return follow, so any other local is free.
        val locals = setColorScheme.implementation!!.registerCount - setColorScheme.params().size - 1
        val scratch = (0 until locals).firstOrNull { it != view && it != coverColor }
            ?: throw PatchException("$GECKO_ENGINE_VIEW->${setColorScheme.name} has no free local")
        setColorScheme.blackWhenOled(index = dark + 1, context = view, color = coverColor, scratch = scratch, contextIsView = true)
    }
}

/**
 * Before instruction [index]: v[color] = black when the OLED theme is chosen. [context] holds a
 * Context, or a View when [contextIsView]; [scratch] must be free.
 */
private fun MutableMethod.blackWhenOled(index: Int, context: Int, color: Int, scratch: Int, contextIsView: Boolean = false) {
    if (setOf(context, color, scratch).size != 3) {
        throw PatchException("$definingClass->$name: context v$context, colour v$color and scratch v$scratch overlap")
    }
    requireNoBranchTargetAt(index, "black for the OLED theme")
    val viewContext = """
        invoke-virtual {v$context}, Landroid/view/View;->getContext()Landroid/content/Context;
        move-result-object v$scratch
    """
    addInstructionsWithLabelsChecked(
        index,
        """
            ${if (contextIsView) viewContext else ""}
            invoke-static {v${if (contextIsView) scratch else context}}, $CONTEXT_KT->getComponents(Landroid/content/Context;)$COMPONENTS
            move-result-object v$scratch
            invoke-virtual {v$scratch}, $COMPONENTS->getSettings()$SETTINGS
            move-result-object v$scratch
            invoke-virtual {v$scratch}, $SETTINGS->getShouldUseOledTheme()Z
            move-result v$scratch
            if-eqz v$scratch, :stock
            const/high16 v$color, -0x1000000
        """,
        ExternalLabel("stock", getInstruction(index)),
    )
}
