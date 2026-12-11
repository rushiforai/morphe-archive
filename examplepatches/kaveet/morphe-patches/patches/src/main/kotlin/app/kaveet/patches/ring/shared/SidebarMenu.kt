package app.kaveet.patches.ring.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy

private const val HAMBURGER_MENU_ITEM = "Lcom/ringapp/hamburgermenu/item/menu/HamburgerMenuItem;"
private const val HAMBURGER_MENU_TYPE = "Lcom/ringapp/hamburgermenu/item/menu/HamburgerMenuType;"

/**
 * `MenuBuildingStrategy.b(item, resources, flags)` returns the sidebar item to show, or null to drop it.
 * The app picks one of two strategies with a server flag, so both are patched.
 */
private val menuItemParameters = listOf(HAMBURGER_MENU_ITEM, "Landroid/content/res/Resources;", "L")

internal object BeaconMenuItemFingerprint : Fingerprint(
    definingClass = "Lcom/ringapp/hamburgermenu/strategy/BeaconMenuBuildingStrategy;",
    returnType = HAMBURGER_MENU_ITEM,
    parameters = menuItemParameters,
)

internal object LegacyMenuItemFingerprint : Fingerprint(
    definingClass = "Lcom/ringapp/hamburgermenu/strategy/LegacyMenuBuildingStrategy;",
    returnType = HAMBURGER_MENU_ITEM,
    parameters = menuItemParameters,
)

/**
 * Removes sidebar items whose `HamburgerMenuType` is one of [types], such as `NEIGHBORS`.
 * Must be called from a patch's `execute` block.
 *
 * @param labelSuffix Unique per caller, so labels don't clash when several patches hide items.
 */
internal fun hideSidebarItems(types: List<String>, labelSuffix: String) {
    // The type field is found by its type, because its name is obfuscated.
    val typeField = classDefBy(HAMBURGER_MENU_ITEM).instanceFields.single { it.type == HAMBURGER_MENU_TYPE }
    val hide = ":hide_$labelSuffix"
    val show = ":show_$labelSuffix"

    val typeChecks = types.joinToString("\n") { type ->
        """
            sget-object t1, $HAMBURGER_MENU_TYPE->$type:$HAMBURGER_MENU_TYPE
            if-eq t0, t1, $hide
        """
    }

    listOf(BeaconMenuItemFingerprint, LegacyMenuItemFingerprint).forEach { fingerprint ->
        fingerprint.method.addInstructions(
            0,
            """
                iget-object t0, p1, $HAMBURGER_MENU_ITEM->${typeField.name}:$HAMBURGER_MENU_TYPE
                $typeChecks
                goto $show
                $hide
                const/4 t0, 0x0
                return-object t0
                $show
                nop
            """
        )
    }
}
