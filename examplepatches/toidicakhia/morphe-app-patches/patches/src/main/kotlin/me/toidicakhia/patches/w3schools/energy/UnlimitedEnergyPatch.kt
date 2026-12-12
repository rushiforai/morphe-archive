// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/energy/UnlimitedEnergyPatch.kt
package me.toidicakhia.patches.w3schools.energy

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_LEARNING
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private val GET_ENERGY_REGEX = Regex(
    """(async function $IDENT\(\)\{)(return ($IDENT)\($IDENT\(\(await \(0,$IDENT\.apiRequest\)\($IDENT\(\)\)\)\.userEnergy\)\)\})""",
)

private val CONSUME_ENERGY_REGEX = Regex(
    """(async function $IDENT\(\)\{)(try\{let $IDENT=await \(0,$IDENT\.apiRequest\)\(`\$\{$IDENT\(\)\}/decrement`,\{method:"POST"\}\),$IDENT=($IDENT)\($IDENT\($IDENT\.userEnergy\)\);return\{success:!0,snapshot:$IDENT\}\}catch\($IDENT\)\{[\s\S]*?return\{success:!1,snapshot:null\}\}\})""",
)

private val ENERGY_PAGE_REGEX = Regex(
    """(function $IDENT\(\)\{let\{[^}]*isFreeUser:($IDENT)[^}]*\}=\(0,$IDENT\.useUser\)\(\)[^;]*\{[^}]*energy:$IDENT[^}]*\}=\(0,$IDENT\.useEnergy\)\(\{enabled:)(\2&&!$IDENT)(\}\);return )\2(?=\?\(0,$IDENT\.jsx\)\()""",
)

private val TOPBAR_ENERGY_REGEX = Regex(
    """key:"energy",label:"Energy",href:"/energy",""" +
        """icon:(($IDENT)&&!$IDENT\?\(0,$IDENT\.jsx\)\($IDENT,\{\}\):""" +
        """\2\?\(0,$IDENT\.jsx\)\($IDENT\.EnergyTopBarBatteryIcon,\{chargeCount:$IDENT\.chargeCount\}\):""" +
        """(\(0,$IDENT\.jsx\)\($IDENT\.BatteryIcon,\{\}\))),""" +
        """value:(\2&&!$IDENT\?\(0,$IDENT\.jsx\)\("span",\{className:"[^"]*"\}\):""" +
        """\2\?$IDENT\.currentEnergy:(\(0,$IDENT\.jsx\)\($IDENT\.InfinityIcon,\{\}\)))""",
)

private val CURRICULUM_HEADER_ENERGY_REGEX = Regex(
    """$IDENT\?$IDENT\?\(0,$IDENT\.jsxs\)\($IDENT\.Fragment,""" +
        """\{children:\[\(0,$IDENT\.jsx\)\("div",\{className:"[^"]*",""" +
        """children:\(0,$IDENT\.jsx\)\($IDENT\.EnergyTopBarBatteryIcon,\{chargeCount:$IDENT\.chargeCount(?:,className:"[^"]*")?\}\)\}\),""" +
        """\(0,$IDENT\.jsx\)\("p",\{className:"[^"]*",children:$IDENT\.currentEnergy\}\)\]\}\):""" +
        """\(0,$IDENT\.jsx\)\($IDENT,\{\}\):""" +
        """(\(0,$IDENT\.jsxs\)\($IDENT\.Fragment,\{children:\[\(0,$IDENT\.jsx\)\("div",\{className:"[^"]*",""" +
        """children:\(0,$IDENT\.jsx\)\($IDENT\.BatteryIcon,\{\}\)\}\),""" +
        """\(0,$IDENT\.jsx\)\("p",\{className:"[^"]*",children:\(0,$IDENT\.jsx\)\($IDENT\.InfinityIcon,\{\}\)\}\)\]\}\))""",
)

private val PROFILE_ENERGY_REGEX = Regex(
    """(children:$IDENT\?)($IDENT\?$IDENT\.currentEnergy:(\(0,$IDENT\.jsx\)\($IDENT\.InfinityIcon,\{\}\)))""",
)

internal val UNLIMITED_ENERGY_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_UNLIMITED_ENERGY,
    title = "Unlimited energy",
    description = "Bypass lesson energy drain and show unlimited infinity icons",
    category = CATEGORY_LEARNING,
    defaultEnabled = true,
    requiresReload = true,
)

internal fun unlimitedEnergyRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        UNLIMITED_ENERGY_TOGGLE.key,
        UNLIMITED_ENERGY_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "UnlimitedEnergy.getEnergy",
            prefilter = { it.contains("/competency-api/user-energy") },
            regex = GET_ENERGY_REGEX,
            transform = { match ->
                val header = match.groupValues[1]
                val originalBody = match.groupValues[2]
                val toSnapshotFn = match.groupValues[3]
                val fullSnapshot =
                    "$toSnapshotFn({totalEnergy:3,currentEnergy:3,nextRechargeAt:null,rechargeIntervalMinutes:480})"
                "${header}if($enabledCheck)return $fullSnapshot;$originalBody"
            },
        ),
        ChunkRule(
            id = "UnlimitedEnergy.consumeEnergy",
            prefilter = { it.contains("/competency-api/user-energy") },
            regex = CONSUME_ENERGY_REGEX,
            transform = { match ->
                val header = match.groupValues[1]
                val originalBody = match.groupValues[2]
                val toSnapshotFn = match.groupValues[3]
                val fullSnapshot =
                    "$toSnapshotFn({totalEnergy:3,currentEnergy:3,nextRechargeAt:null,rechargeIntervalMinutes:480})"
                "${header}if($enabledCheck)return{success:!0,snapshot:$fullSnapshot};$originalBody"
            },
        ),
        ChunkRule(
            id = "UnlimitedEnergy.energyPage",
            prefilter = { it.contains("Get unlimited energy!") },
            regex = ENERGY_PAGE_REGEX,
            transform = { match ->
                "${match.groupValues[1]}(!$enabledCheck&&${match.groupValues[3]})${match.groupValues[4]}(!$enabledCheck&&${match.groupValues[2]})"
            },
        ),
        ChunkRule(
            id = "UnlimitedEnergy.topBarEnergy",
            prefilter = { it.contains("EnergyTopBarBatteryIcon") },
            regex = TOPBAR_ENERGY_REGEX,
            transform = { match ->
                """key:"energy",label:"Energy",href:"/energy",icon:$enabledCheck?${match.groupValues[3]}:(${match.groupValues[1]}),value:$enabledCheck?${match.groupValues[5]}:(${match.groupValues[4]})"""
            },
        ),
        ChunkRule(
            id = "UnlimitedEnergy.curriculumHeaderEnergy",
            prefilter = { it.contains("EnergyTopBarBatteryIcon") },
            regex = CURRICULUM_HEADER_ENERGY_REGEX,
            transform = { match ->
                "($enabledCheck?${match.groupValues[1]}:(${match.value}))"
            },
        ),
        ChunkRule(
            id = "UnlimitedEnergy.profileEnergy",
            prefilter = { it.contains("Energy charges") },
            regex = PROFILE_ENERGY_REGEX,
            transform = { match ->
                "${match.groupValues[1]}($enabledCheck?${match.groupValues[3]}:(${match.groupValues[2]}))"
            },
        ),
    )
}

@Suppress("unused")
val unlimitedEnergyPatch = rawResourcePatch(
    name = "Unlimited energy",
    description = "Bypasses client-side energy consumption, reports full charges, and shows the unlimited energy UI. Can be toggled on/off in Settings -> W3Schools patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_LEARNING)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(UNLIMITED_ENERGY_TOGGLE)
        JsChunkWorkspace.registerRules("Unlimited energy", unlimitedEnergyRules())
    }
}
