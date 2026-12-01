/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-30.
 */

package app.morphe.patches.music.general.settingsshortcut

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.music.interaction.downloads.addDownloadsBridge
import app.morphe.patches.music.utils.resourceid.ytOutlineSamples
import app.morphe.patches.music.utils.resourceid.ytOutlineYouTubeMusic
import app.morphe.util.Utils.printInfo
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val ICON_RESOLVER =
    $$"Lapp/morphe/extension/music/patches/general/SettingsShortcutPatch$IconResolver;"
private const val ENUM = "Ljava/lang/Enum;"
private const val CLASS = "Ljava/lang/Class;"
private const val STRING = "Ljava/lang/String;"

/**
 * The theme class of the app holds the drawable of every icon type. It is the one class whose code refers to both the
 * Samples and the YouTube Music outline drawables. Music 9.15 and older keep the references in its constructor.
 */
private object ThemeMapConstructorFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ -> method.name == "<init>" && method.refersToOutlineIcons() }
)

/** Music 9.40 moved the references into a private method that the constructor calls. */
private object ThemeMapHelperFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        method.name != "<init>" && method.name != "<clinit>" && method.refersToOutlineIcons()
    }
)

private fun Method.refersToOutlineIcons(): Boolean {
    val literals = implementation?.instructions
        ?.filter { it.opcode == Opcode.CONST }
        ?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }
        .orEmpty()

    return ytOutlineSamples in literals && ytOutlineYouTubeMusic in literals
}

/**
 * Lets the extension ask the theme class of the app for the drawable of an icon type. The app decides there, at the
 * time it draws, whether a screen uses the regular or the thicker icon style, so a button the extension adds can
 * always match the icons around it.
 *
 * Returns false, and leaves the app alone, when the theme class or its lookup method cannot be found.
 */
internal fun BytecodePatchContext.installIconResolver(): Boolean {
    val iconType = Fingerprint(strings = listOf("TAB_SAMPLES")).matchOrNull()?.originalClassDef?.type
        ?: return skipIconResolver("the icon type enum was not found.")
    val themeType = (ThemeMapConstructorFingerprint.matchOrNull() ?: ThemeMapHelperFingerprint.matchOrNull())
        ?.originalClassDef?.type
        ?: return skipIconResolver("the theme class was not found.")
    val theme = mutableClassDefBy(themeType)
    val lookup = drawableLookup(theme, iconType)
        ?: return skipIconResolver("the theme class has no drawable lookup.")

    val constructors = theme.methods.filter { it.name == "<init>" }.mapNotNull { it.returnIndexOrNull() }
    if (constructors.isEmpty()) return skipIconResolver("the theme class has no constructor to observe.")

    theme.interfaces.add(ICON_RESOLVER)
    theme.addDownloadsBridge("rvxIconDrawableId", listOf(STRING), "I", 4, """
        const-class v0, $iconType
        invoke-static {v0, p1}, Ljava/lang/Enum;->valueOf($CLASS$STRING)$ENUM
        move-result-object v0
        check-cast v0, $iconType
        invoke-virtual {p0, v0}, $lookup
        move-result v0
        return v0
    """)
    constructors.forEach { (constructor, index) ->
        constructor.addInstruction(
            index,
            "invoke-static/range {p0 .. p0}, $EXTENSION_CLASS->onIconResolverCreated(Ljava/lang/Object;)V",
        )
    }

    return true
}

private fun skipIconResolver(reason: String): Boolean {
    printInfo("Settings shortcut: the gear keeps its regular icon, $reason")
    return false
}

/**
 * The public method of the class that returns the drawable of an icon type: the implementation of the one method of
 * the icon lookup interface the class implements. The other `(IconType)I` method of the class maps icons to labels.
 */
private fun BytecodePatchContext.drawableLookup(theme: MutableClass, iconType: String): String? {
    val declared = theme.interfaces.firstNotNullOfOrNull { name ->
        classDefByOrNull(name)?.methods?.singleOrNull { it.takesIconType(iconType) }
    } ?: return null

    return theme.methods.singleOrNull {
        it.name == declared.name && it.takesIconType(iconType) && !AccessFlags.STATIC.isSet(it.accessFlags)
    }?.let { "${theme.type}->${it.name}($iconType)I" }
}

private fun Method.takesIconType(iconType: String) = parameterTypes == listOf(iconType) && returnType == "I"

private fun MutableMethod.returnIndexOrNull() =
    indexOfFirstInstruction(Opcode.RETURN_VOID).takeIf { it >= 0 }?.let { this to it }
