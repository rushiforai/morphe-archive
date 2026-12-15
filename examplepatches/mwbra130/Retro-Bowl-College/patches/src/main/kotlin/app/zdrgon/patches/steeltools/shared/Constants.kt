package app.zdrgon.patches.steeltools.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {

    val COMPATIBILITY_STEEL_TOOLS = Compatibility(
        name = "Steel Tools",
        packageName = "com.fabora.steeltools",
        appIconColor = 0x455A64,
        targets = listOf(AppTarget("1.0.23")),
    )
}
