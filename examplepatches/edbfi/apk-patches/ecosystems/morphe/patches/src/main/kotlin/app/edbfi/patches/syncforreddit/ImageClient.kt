// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.insertOnEveryPath
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.registers
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/**
 * Makes the app's image client fail its developer's image server's links on the phone, as the server refuses them (401)
 * and nothing should send it the links people scroll past. Patches add the parts that answer some of these links with
 * [addToImageClient].
 */
internal val imageClientHookPatch =
    patch {
        dependsOn(extensionPatch)

        execute {
            val method = SyncMembers.IMAGE_CLIENT.mutable()
            val build = method.only("client build", methodCall(smali = "Lokhttp3/OkHttpClient\$Builder;->build()Lokhttp3/OkHttpClient;"))
            method.addPart("ImageServer", build)
        }
    }

/**
 * Adds a part to the app's image client: the static `addTo(OkHttpClient.Builder)` of the extension class [className].
 * It runs after the app's own interceptor and before ImageServer. The order among the parts doesn't matter.
 */
internal fun addToImageClient(className: String) {
    val method = SyncMembers.IMAGE_CLIENT.mutable()
    method.addPart(className, method.only("part ImageServer", methodCall(smali = part("ImageServer"))))
}

/**
 * Adds a part before the call at [index], which is on the client's builder. Both branches of the DNS over HTTPS setting
 * land on `build()`, and then on the first part.
 */
private fun MutableMethod.addPart(
    className: String,
    index: Int,
) {
    val builder = registers(index).first()
    insertOnEveryPath(index, "invoke-static/range { v$builder .. v$builder }, ${part(className)}")
}

private fun part(className: String) = facade(className)["addTo"]
