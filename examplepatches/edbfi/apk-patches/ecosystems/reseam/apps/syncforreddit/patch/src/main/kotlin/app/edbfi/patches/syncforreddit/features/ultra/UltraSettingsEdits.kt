// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.app.UltraMembers
import app.edbfi.behaviour.syncforreddit.ultra.UltraScreens
import app.edbfi.patches.shared.target
import app.reseam.patch.dex.Opcode
import app.reseam.patch.points

/** Takes the cloud backup shortcut's setup out of the Ultra page, whose row is gone. */
internal fun removeCloudBackupShortcut() {
    val setup = UltraMembers.SET_UP_ULTRA.target()
    val start = setup.points("Find the Ultra cloud backup shortcut key") {
        string(UltraScreens.CLOUD_SHORTCUT)
    }.single().index
    val registration = setup.points("Register the Ultra cloud backup shortcut") {
        string(UltraScreens.CLOUD_SHORTCUT)
        then { calls(UltraMembers.FIND_PREFERENCE.target()) }
        then { opcode(Opcode.MOVE_RESULT_OBJECT) }
        then { opcode(Opcode.NEW_INSTANCE) }
        then { opcode(Opcode.INVOKE_DIRECT) }
        then { calls(UltraMembers.SET_CLICK_LISTENER.target()) }
    }.single()
    setup.method.removeInstructions(start, registration.index - start + 1)
}
