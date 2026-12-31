/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val THEME_ACTIVITY_CLASS = "me.toidicakhia.extension.shopee.ShopeeThemeActivity"
private const val THEME_CLASS = "Lme/toidicakhia/extension/shopee/ShopeeTheme;"
private const val ATTACH_DIALOG_CALL =
    "invoke-static {p0}, $THEME_CLASS->attachDialog(Landroid/app/Dialog;)V"

private val FRAMEWORK_DIALOG_BASES = setOf(
    "Landroid/app/Dialog;",
    "Landroid/app/AlertDialog;",
    "Landroid/app/DatePickerDialog;",
    "Landroid/app/TimePickerDialog;",
    "Landroid/app/ProgressDialog;",
)

/**
 * Roots of the APK's Dialog hierarchy: classes that directly extend a framework Dialog
 * base. Their constructors are hooked once, and all in-dex subclasses flow through them.
 */
internal fun isShopeeDialogRootClass(classType: String, superclass: String?): Boolean {
    if (superclass == null || superclass !in FRAMEWORK_DIALOG_BASES) return false
    return !classType.startsWith("Lme/toidicakhia/") && !classType.startsWith("Landroid/")
}

private fun Document.hasShopeeComponent(tagName: String, className: String): Boolean {
    val elements = getElementsByTagName(tagName)
    return (0 until elements.length).any { index ->
        (elements.item(index) as? Element)?.getAttribute("android:name") == className
    }
}

private fun Method.isAttachDialogCall(): Boolean = implementation?.instructions?.any { instruction ->
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
    reference != null && reference.definingClass == THEME_CLASS && reference.name == "attachDialog"
} == true

private fun Method.superConstructorCallIndex(superClass: String): Int {
    val instructions = implementation?.instructions?.toList() ?: return -1
    return instructions.indexOfFirst { instruction ->
        if (instruction.opcode != Opcode.INVOKE_DIRECT &&
            instruction.opcode != Opcode.INVOKE_DIRECT_RANGE
        ) {
            return@indexOfFirst false
        }
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference != null && reference.definingClass == superClass && reference.name == "<init>"
    }
}

internal val shopeeDarkThemeResourcesPatch = patch {
    compatibleWith(Constants.SHOPEE_COMPATIBILITY, Constants.SHOPEE_PH_COMPATIBILITY)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0)
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")

            if (!manifest.hasShopeeComponent("activity", THEME_ACTIVITY_CLASS)) {
                val activity = manifest.createElement("activity").apply {
                    setAttribute("android:name", THEME_ACTIVITY_CLASS)
                    setAttribute("android:exported", "true")
                    setAttribute("android:label", "Shopee Theme")
                    setAttribute("android:theme", "@android:style/Theme.Material.Light.NoActionBar")
                }
                application.appendChild(activity)
            }
        }
    }
}

@Suppress("unused")
val shopeeDarkThemePatch = patch(
    name = "Dark mode / AMOLED theme",
    description = "Adds an opt-in runtime dark / AMOLED (#000000) theme for Shopee native surfaces " +
        "(navigation bars, lists, cards, settings, search, chat and native dialogs) while preserving " +
        "product images, banners and text contrast. Switch between Off, Dark and AMOLED from the " +
        "Shopee Theme launcher shortcut. WebView pages are left unchanged.",
    default = false,
) {
    compatibleWith(Constants.SHOPEE_COMPATIBILITY, Constants.SHOPEE_PH_COMPATIBILITY)
    dependsOn(shopeeDarkThemeResourcesPatch)
    extendWith("extensions/extension.mpe")

    execute {
        ShopeeApplicationOnCreateFingerprint.method.addInstructions(
            1,
            "invoke-static {p0}, $THEME_CLASS->install(Landroid/content/Context;)V",
        )

        val dialogConstructors = mutableListOf<Triple<String, Method, Int>>()
        classDefForEach { classDef ->
            if (!isShopeeDialogRootClass(classDef.type, classDef.superclass)) {
                return@classDefForEach
            }
            val superClass = classDef.superclass ?: return@classDefForEach
            for (method in classDef.methods) {
                if (method.name != "<init>" || method.isAttachDialogCall()) {
                    continue
                }
                val superIndex = method.superConstructorCallIndex(superClass)
                if (superIndex >= 0) {
                    dialogConstructors.add(Triple(classDef.type, method, superIndex))
                }
            }
        }
        for ((classType, method, superIndex) in dialogConstructors) {
            mutableClassDefBy(classType)
                .findMutableMethodOf(method)
                .addInstructions(superIndex + 1, ATTACH_DIALOG_CALL)
        }
    }
}
