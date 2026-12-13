/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.HIDE_AGENT_SESSION_BUTTON
import app.fakh.patches.shared.register
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

/** Wraps the button over Home in the extension's layout, which can leave it out. */
private val agentSessionButtonViewPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        document("res/layout/fragment_home.xml").use { document ->
            val views = document.getElementsByTagName("androidx.compose.ui.platform.ComposeView")
            val button = (0 until views.length).map { views.item(it) as Element }
                .singleOrNull { it.getAttribute("android:id").endsWith("/compose_copilot_boa") }
                ?: throw PatchException("GitHub: the Create new agent session button not found")
            // The wrapper takes the button's place in its parent, and the button fills it.
            val wrapper = document.createElement("app.fakh.extension.github.AgentSessionButton")
            listOf("android:layout_gravity", "android:layout_width", "android:layout_height").forEach { name ->
                if (button.hasAttribute(name)) wrapper.setAttribute(name, button.getAttribute(name))
            }
            button.removeAttribute("android:layout_gravity")
            button.setAttribute("android:layout_width", "wrap_content")
            button.setAttribute("android:layout_height", "wrap_content")
            button.parentNode.insertBefore(wrapper, button)
            wrapper.appendChild(button)
        }
    }
}

@Suppress("unused")
val hideAgentSessionButtonPatch = patch(
    name = "Hide Copilot button",
    description = "Removes the Create new agent session button floating over Home.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch, agentSessionButtonViewPatch)

    execute {
        register(HIDE_AGENT_SESSION_BUTTON)
    }
}
