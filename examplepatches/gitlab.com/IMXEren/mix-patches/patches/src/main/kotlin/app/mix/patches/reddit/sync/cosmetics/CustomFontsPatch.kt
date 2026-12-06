/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.cosmetics

import app.mix.patches.reddit.sync.settings.settingsPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.shared.resource.androidManifest
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CUSTOM_FONTS = "Lapp/mix/extension/syncforreddit/fonts/CustomFonts;"
private const val TYPEFACE = "Landroid/graphics/Typeface;"

private val customFontsManifestPatch = patch {
    execute {
        androidManifest {
            val activity = createElement("activity")
            activity.setAttribute("android:name", "app.mix.extension.syncforreddit.fonts.FontPickerActivity")
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            getElementsByTagName("application").item(0).appendChild(activity)
        }
    }
}

@Suppress("unused")
val customFontsPatch = patch(
    name = "Custom fonts",
    description = "Adds fonts picked from files, variable fonts included, to Sync's typeface choices.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(settingsPatch, customFontsManifestPatch)

    execute {
        addSettings()

        // Every typeface Sync shows comes from its typeface number, so an added font's number loads it.
        val manager = classDefBy { it.sourceFile == "TypefaceManager.java" }
        mutableClassDefBy(manager).methods.single {
            // The public lookup, not the loader it calls.
            AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I") && it.returnType == TYPEFACE
        }.addInstructions(0, """
            invoke-static {p0}, $CUSTOM_FONTS->typeface(I)$TYPEFACE
            move-result-object t0
            if-eqz t0, :sync_typeface
            return-object t0
            :sync_typeface
            invoke-static {p0}, $CUSTOM_FONTS->fallback(I)I
            move-result p0
        """)

        // The typeface picker reads its names, then its numbers, which are extended with the added fonts.
        val picker = classDefBy { it.sourceFile == "TypefaceInputDialogBottomSheet.java" }
        val method = mutableClassDefBy(picker).methods.single { method ->
            method.implementation?.instructions?.count {
                it.getReference<MethodReference>()?.name == "getStringArray"
            } == 2
        }
        val instructions = method.implementation!!.instructions.toList()
        val stores = instructions.indices.filter {
            instructions[it].getReference<MethodReference>()?.name == "getStringArray"
        }.map { call -> (call until instructions.size).first { instructions[it].opcode == Opcode.IPUT_OBJECT } }
        // The current choice is looked up among the numbers, so a removed font's number reads as the default.
        val current = instructions.indexOfFirst {
            it.getReference<MethodReference>()?.let { ref ->
                ref.definingClass == "Ljava/lang/Integer;" && ref.name == "toString" && ref.parameterTypes.map(CharSequence::toString) == listOf("I")
            } == true
        }
        val chosen = (instructions[current] as FiveRegisterInstruction).registerC
        method.addInstructions(current, """
            invoke-static {v$chosen}, $CUSTOM_FONTS->fallback(I)I
            move-result v$chosen
        """)
        stores.zip(listOf("labels", "values")).reversed().forEach { (index, extend) ->
            val field = instructions[index].getReference<FieldReference>()!!
            val owner = (instructions[index] as TwoRegisterInstruction).registerB
            method.addInstructions(index + 1, """
                iget-object t0, v$owner, $field
                invoke-static {t0}, $CUSTOM_FONTS->$extend([Ljava/lang/String;)[Ljava/lang/String;
                move-result-object t0
                iput-object t0, v$owner, $field
            """)
        }
    }
}

private fun addSettings() {
    copyResources("reddit/sync/settings", ResourceGroup("xml", "morphe_fonts.xml"))
    document("res/xml/morphe_settings.xml").use { document ->
        val category = document.createElement("PreferenceCategory")
        document.createElement("com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference")
            .apply { setAttribute("app:categoryTitle", "Cosmetics") }
            .let(category::appendChild)
        document.createElement("com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference").apply {
            setAttribute("android:title", "Fonts")
            setAttribute("android:summary", "Add fonts to the typeface choices")
            setAttribute("app:custom_icon", "@drawable/brush_variant")
            setAttribute("app:preference_ref", "-108")
        }.let(category::appendChild)
        document.documentElement.appendChild(category)
    }
}
