package io.github.sabopura.violatv.tools

import app.morphe.patcher.patch.bytecodePatch
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.violaTvPatch

/**
 * Only in the gates' coverage build (gates/coverage.py adds it to that patches file; it never ships):
 * records one applied feature as left out, and a part of one that starts on, so the settings screen's
 * "not available" and "partly working" states run on the device and gate G3 sees every line of them.
 */
@Suppress("unused")
val coverageLeaveOutPatch = bytecodePatch(name = "ViolaTV gates: leave a feature out", default = false) {
    dependsOn(violaTvPatch)

    execute {
        Ledger.skip(Registry.pushNotifications.id, "left out by the gates' coverage run")
        Ledger.skip("${Registry.clientVideoAds.id}.${Registry.clientVideoAds.parts.single().key}", "left out by the gates' coverage run")
    }
}
