package io.github.sabopura.violatv.danmaku

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Plan
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Registry
import org.w3c.dom.Document
import org.w3c.dom.Element

/** The layouts of Twitch's player controls: the stream screen's, and the one the other players use. */
internal val PLAYER_CONTROLS = listOf("res/layout/player_control_overlay_widget.xml", "res/layout/player_control_overlay.xml")

internal const val DANMAKU_BUTTON_VIEW = "io.github.sabopura.violatv.danmaku.DanmakuButton"
internal const val DANMAKU_BUTTON_ID = "violatv_danmaku_button"
private const val GEAR = "settings_button"

private fun Element.elements(): List<Element> {
    val nodes = getElementsByTagName("*")
    return (0 until nodes.length).map { nodes.item(it) as Element }
}

/** The attribute of [element] named [local] in any namespace prefix (`app:` or another), as (qualified name, value). */
private fun attribute(element: Element, local: String): Pair<String, String>? {
    val attributes = element.attributes
    for (i in 0 until attributes.length) {
        val name = attributes.item(i).nodeName
        if (name == local || name.substringAfter(':') == local) return name to attributes.item(i).nodeValue
    }
    return null
}

private fun isId(value: String?, name: String) = value == "@id/$name" || value == "@+id/$name"

/**
 * Puts ViolaTV's danmaku button into a ConstraintLayout of player controls, in the row of buttons just before the
 * settings (gear) button: the button takes the gear's place in the chain (what pointed at the gear points at the
 * button, the button points at the gear), its size and its vertical constraints. False when there is no gear.
 */
internal fun placeDanmakuButton(document: Document): Boolean {
    val root = document.documentElement
    val gear = root.elements().singleOrNull { isId(it.getAttribute("android:id"), GEAR) } ?: return false
    if (root.elements().any { isId(it.getAttribute("android:id"), DANMAKU_BUTTON_ID) }) return true
    val prefix = root.elements().plus(root).firstNotNullOfOrNull { element ->
        attribute(element, "layout_constraintTop_toTopOf")?.first?.substringBefore(':', "")
    }?.takeIf { it.isNotEmpty() } ?: "app"
    val button = document.createElement(DANMAKU_BUTTON_VIEW)
    button.setAttribute("android:id", "@+id/$DANMAKU_BUTTON_ID")
    button.setAttribute("android:layout_width", gear.getAttribute("android:layout_width"))
    button.setAttribute("android:layout_height", gear.getAttribute("android:layout_height"))
    // Hidden until the gear shows; the button then follows it.
    button.setAttribute("android:visibility", "gone")
    for (side in listOf("Top_toTopOf", "Top_toBottomOf", "Bottom_toBottomOf", "Bottom_toTopOf")) {
        attribute(gear, "layout_constraint$side")?.let { (_, value) -> button.setAttribute("$prefix:layout_constraint$side", value) }
    }
    button.setAttribute("$prefix:layout_constraintEnd_toStartOf", "@id/$GEAR")
    attribute(gear, "layout_constraintStart_toEndOf")?.let { (name, value) ->
        button.setAttribute("$prefix:layout_constraintStart_toEndOf", value)
        gear.setAttribute(name, "@id/$DANMAKU_BUTTON_ID")
    }
    for (element in root.elements()) {
        val (name, value) = attribute(element, "layout_constraintEnd_toStartOf") ?: continue
        if (element !== gear && isId(value, GEAR)) element.setAttribute(name, "@id/$DANMAKU_BUTTON_ID")
    }
    gear.parentNode.insertBefore(button, gear)
    return true
}

/**
 * Feature danmaku.button's plan, once danmaku.chat is decided: the button turns danmaku.chat on and off, so it is in only
 * while danmaku.chat is (a health check showed it working where danmaku was left out, Q4-3). [places] are where
 * [danmakuButtonPatch] put it.
 */
internal fun Plan.danmakuButton(places: List<String>) {
    usesSharedHooks(Registry.danmaku.id)
    if (places.isEmpty()) throw PatchException("no player controls with a settings button in ${PLAYER_CONTROLS.joinToString()}")
    places.forEach(::resource)
}

/**
 * The places [danmakuButtonPatch] put the button in this patching run, for feature danmaku.button's entry in the ledger
 * (danmakuPatch, once danmaku.chat is decided). Empty when no player controls have a gear.
 */
internal var danmakuButtonPlaces: List<String> = emptyList()
    private set

/**
 * Feature "Danmaku button in the player": the button goes into Twitch's player controls. Whether the feature counts as
 * in is decided with danmaku.chat, which it needs (danmakuPatch); while it is out the button stays hidden.
 */
internal val danmakuButtonPatch = resourcePatch(description = "Puts ViolaTV's danmaku button beside the player's settings button.") {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    execute {
        danmakuButtonPlaces = PLAYER_CONTROLS.filter { path -> get(path).exists() && document(path).use(::placeDanmakuButton) }
            .map { path -> "${path.removePrefix("res/").removeSuffix(".xml")}: +$DANMAKU_BUTTON_VIEW before @id/$GEAR" }
    }
}
