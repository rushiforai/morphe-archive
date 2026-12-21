// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("ShareMedia")

package app.bliola.extension.discord.sharing

import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.discord.ApexExperiments
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.rest.GetApexExperimentAssignments
import app.reseam.discord.phoenix.rest.Rest
import org.json.JSONArray

// The murmur3 hash of Apex experiment 2026-06-mobile-media-viewer-share, whose variant 1 shares the file.
private const val MEDIA_VIEWER_SHARE = 3242890171L
private const val SHARES_FILE = 1

// Discord sends an assignment as an array: the experiment's hash, its variant, flags, the rollout's revision,
// and for some the variant its analytics track.
private const val HASH = 0
private const val VARIANT = 1
private const val TRACKED = 4

fun shareMediaAsFile(switch: Switch) = switch.gated {
    Gateway.edit(Ready) { ready -> ready.apexExperiments?.assign(MEDIA_VIEWER_SHARE, SHARES_FILE) }
    Rest.onResponse(GetApexExperimentAssignments) { it.body.assign(MEDIA_VIEWER_SHARE, SHARES_FILE) }
}

/** Gives each unit [variant] of [experiment], also a unit Discord left out of the experiment. */
private fun ApexExperiments.assign(experiment: Long, variant: Int) {
    assignments.values.flatMap { it.values }.forEach { unit ->
        val row = unit.assignments.filterIsInstance<JSONArray>().firstOrNull { it.getLong(HASH) == experiment }
        if (row == null) {
            unit.assignments.add(JSONArray().put(experiment).put(variant).put(0).put(0))
        } else {
            row.put(VARIANT, variant)
            while (row.length() > TRACKED) row.remove(TRACKED)
        }
    }
}
