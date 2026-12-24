// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.ultra.UltraScreens
import app.reseam.patch.Type
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.methods
import app.reseam.patch.points

internal val ultraSettings = methods("Set up the Ultra settings page") {
    strings("ultra_removed", "ultra_translate", "ultra_manage_preference")
    flags(AccessFlags.PRIVATE)
    params()
    returns(Type.Void)
}.single()

/** Takes the cloud backup shortcut's setup out of the Ultra page, whose row is gone. */
internal fun removeCloudBackupShortcut() {
    val start = ultraSettings.points("Find the Ultra cloud backup shortcut key") {
        string(UltraScreens.CLOUD_SHORTCUT)
    }.single().index
    val registration = ultraSettings.points("Register the Ultra cloud backup shortcut") {
        string(UltraScreens.CLOUD_SHORTCUT)
        then {
            invokeVirtual {
                params("java.lang.CharSequence")
                returns(PREFERENCE)
            }
            argument(1) { string(UltraScreens.CLOUD_SHORTCUT) }
        }
        then { opcode(Opcode.MOVE_RESULT_OBJECT) }
        then { opcode(Opcode.NEW_INSTANCE) }
        then {
            invokeDirect {
                name("<init>")
                params(ultraSettings.owner)
                returns(Type.Void)
            }
        }
        then {
            invokeVirtual {
                owner(PREFERENCE)
                params(CLICK_LISTENER)
                returns(Type.Void)
            }
            argument(0) { resultOf(PREFERENCE) }
        }
    }.single()
    val count = registration.index - start + 1
    check(count == 6) { "Unexpected Ultra cloud backup shortcut registration" }
    ultraSettings.method.removeInstructions(start, count)
}
