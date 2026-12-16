/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.goodreads.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

/** The switch of a theme patch: a title with a switch, and a divider under it. */
private fun Document.switchRow(tag: String): Element {
    fun create(name: String, attributes: Map<String, String>) = createElement(name).also { element ->
        attributes.forEach { (key, value) -> element.setAttribute(key, value) }
    }
    val wrapper = create(
        "LinearLayout",
        mapOf(
            "android:orientation" to "vertical",
            "android:layout_width" to "match_parent",
            "android:layout_height" to "wrap_content",
            "android:visibility" to "gone",
            "android:tag" to tag,
        ),
    )
    val line = create(
        "LinearLayout",
        mapOf(
            "android:orientation" to "horizontal",
            "android:gravity" to "center_vertical",
            "android:background" to "?android:selectableItemBackground",
            "android:layout_width" to "match_parent",
            "android:layout_height" to "wrap_content",
            "android:minHeight" to "56dp",
            "android:paddingStart" to "@dimen/spacing_small",
            "android:paddingEnd" to "@dimen/spacing_small",
        ),
    )
    line.appendChild(
        create(
            "TextView",
            mapOf(
                "style" to "@style/subheader_folio",
                "android:layout_width" to "0dp",
                "android:layout_height" to "wrap_content",
                "android:layout_weight" to "1",
                "android:padding" to "0dp",
            ),
        ),
    )
    line.appendChild(create("Switch", mapOf("android:layout_width" to "wrap_content", "android:layout_height" to "wrap_content")))
    wrapper.appendChild(line)
    wrapper.appendChild(
        create(
            "View",
            mapOf(
                "style" to "@style/divider",
                "android:layout_marginStart" to "16dp",
                "android:layout_marginEnd" to "16dp",
            ),
        ),
    )
    return wrapper
}

/** The row of a setting that shows its value, built like the Language and Theme rows: a title, the value, a divider. */
private fun Document.valueRow(tag: String): Element {
    fun create(name: String, attributes: Map<String, String>) = createElement(name).also { element ->
        attributes.forEach { (key, value) -> element.setAttribute(key, value) }
    }
    val wrapper = create(
        "LinearLayout",
        mapOf(
            "android:orientation" to "vertical",
            "android:background" to "?android:selectableItemBackground",
            "android:focusable" to "true",
            "android:layout_width" to "match_parent",
            "android:layout_height" to "wrap_content",
            "android:visibility" to "gone",
            "android:tag" to tag,
        ),
    )
    wrapper.appendChild(
        create(
            "TextView",
            mapOf(
                "style" to "@style/subheader_folio",
                "android:layout_width" to "wrap_content",
                "android:layout_height" to "wrap_content",
                "android:paddingTop" to "@dimen/spacing_small",
                "android:paddingBottom" to "@dimen/spacing_tiny",
                "android:paddingStart" to "@dimen/spacing_small",
                "android:paddingEnd" to "@dimen/spacing_small",
            ),
        ),
    )
    wrapper.appendChild(
        create(
            "TextView",
            mapOf(
                "android:textColor" to "@color/colorTextSubdued",
                "android:layout_width" to "wrap_content",
                "android:layout_height" to "wrap_content",
                "android:paddingTop" to "@dimen/spacing_tiny",
                "android:paddingBottom" to "@dimen/spacing_small",
                "android:paddingStart" to "@dimen/spacing_small",
                "android:paddingEnd" to "@dimen/spacing_small",
            ),
        ),
    )
    wrapper.appendChild(
        create(
            "View",
            mapOf(
                "style" to "@style/divider",
                "android:layout_marginStart" to "16dp",
                "android:layout_marginEnd" to "16dp",
            ),
        ),
    )
    return wrapper
}

/** Puts the theme rows under the Theme row of the Settings screen, hidden until a patch of the app shows them. */
private val settingsRowsPatch = resourcePatch {
    execute {
        val path = "res/layout/settings_and_support_fragment.xml"
        decode(path)
        document(path).use { xml ->
            val views = xml.getElementsByTagName("*")
            val all = (0 until views.length).map { views.item(it) as Element }
            val logo = all.singleOrNull { it.getAttribute("android:id") == "@id/polaris_logo" }
                ?: throw PatchException("Goodreads: the Settings screen has no logo under the Theme row.")
            if (all.any { it.getAttribute("android:id") == "@id/divider_bottom" }) {
                throw PatchException("Goodreads: the Settings screen already uses the id of the theme rows.")
            }
            // The id belongs to a layout elsewhere in the app, and a new resource name cannot be added.
            val rows = xml.createElement("LinearLayout")
            mapOf(
                "android:id" to "@id/divider_bottom",
                "android:orientation" to "vertical",
                "android:layout_width" to "0dp",
                "android:layout_height" to "wrap_content",
                "app:layout_constraintStart_toStartOf" to "parent",
                "app:layout_constraintEnd_toEndOf" to "parent",
                "app:layout_constraintTop_toBottomOf" to "@id/dark_mode_bar",
            ).forEach { (key, value) -> rows.setAttribute(key, value) }
            listOf(Constants.MATERIAL_YOU, Constants.EXPRESSIVE).forEach { rows.appendChild(xml.switchRow(it.id)) }
            rows.appendChild(xml.valueRow(Constants.CUSTOM_FONT.id))
            logo.parentNode.insertBefore(rows, logo)
            logo.setAttribute("app:layout_constraintTop_toBottomOf", "@id/divider_bottom")
        }
    }
}

/** Builds the configuration AppCompat applies to an activity for its night mode and language. */
private object OverrideConfigurationFingerprint : Fingerprint(
    definingClass = "Landroidx/appcompat/app/AppCompatDelegateImpl;",
    name = "createOverrideAppConfiguration",
)

/** The configuration the app applies to each of its activities, which replaces the one AppCompat built. */
private object ActivityConfigurationFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/activity/BaseActivity;",
    name = "applyOverrideConfiguration",
)

/** Builds the view of the Settings screen. */
private object SettingsViewFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/fragments/SettingsAndSupportFragment;",
    name = "onCreateView",
)

/**
 * What the Material You and Material 3 Expressive patches share: the codes their resources wait for, set on the
 * configuration of every activity while the switch is on, and the two switches in the Settings screen.
 */
val themeSwitchesPatch = bytecodePatch {
    dependsOn(settingsRowsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // The codes go on that configuration, where AppCompat keeps them through every night mode and language change.
        val configuration = OverrideConfigurationFingerprint.method
        val returns = configuration.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
        if (returns.isEmpty()) throw PatchException("Goodreads: AppCompat no longer returns the override configuration.")
        returns.reversed().forEach { (index, instruction) ->
            val register = (instruction as OneRegisterInstruction).registerA
            // A branch skipping the locale code lands on the return, so the call replaces the return to run on every path.
            configuration.replaceInstruction(
                index,
                "invoke-static/range { v$register .. v$register }, Lapp/fakh/extension/goodreads/Theme;->override(Landroid/content/res/Configuration;)V",
            )
            configuration.addInstruction(index + 1, "return-object v$register")
        }

        ActivityConfigurationFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, Lapp/fakh/extension/goodreads/Theme;->override(Landroid/content/res/Configuration;)V",
        )

        val view = SettingsViewFingerprint.method
        val instructions = view.implementation!!.instructions
        val last = instructions.last()
        if (last.opcode != Opcode.RETURN_OBJECT) throw PatchException("Goodreads: the Settings screen no longer ends with its view.")
        val register = (last as OneRegisterInstruction).registerA
        view.addInstructions(
            instructions.count() - 1,
            "invoke-static/range { v$register .. v$register }, Lapp/fakh/extension/goodreads/Theme;->rows(Landroid/view/View;)V",
        )
    }
}
