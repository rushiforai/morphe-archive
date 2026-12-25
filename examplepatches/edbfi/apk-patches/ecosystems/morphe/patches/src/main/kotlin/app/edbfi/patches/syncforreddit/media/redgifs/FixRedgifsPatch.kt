// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media.redgifs

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.only
import app.edbfi.patches.shared.pass
import app.edbfi.patches.shared.registers
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.edbfi.patches.syncforreddit.answerRequests
import app.edbfi.patches.syncforreddit.facade
import app.edbfi.patches.syncforreddit.volleyPatch
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode

private const val FACTORY = "Lcom/google/android/exoplayer2/upstream/DataSource\$Factory;"
private val REDGIFS = facade("Redgifs")

@Suppress("unused")
val fixRedgifsPatch =
    catalogPatch(Catalog.REDGIFS) {
        compatibleWith(SYNC_FOR_REDDIT)
        dependsOn(volleyPatch)

        execute {
            // Enhanced autoplay sends Redgifs videos to its developer's image server. Both of the app's video sources,
            // the cached one and the plain one, get a resolver in front of their network source: the cached one's
            // upstream, as it is set, and the plain one, as it is stored. Each register then holds a DataSource.Factory, no
            // longer the concrete type: the next instruction overwrites it, or returns.
            val method = SyncMembers.VIDEO_SOURCES.mutable()
            val plain = method.only("store of the plain source", fieldAccess(type = FACTORY, opcode = Opcode.IPUT_OBJECT), opcode(Opcode.RETURN_VOID))
            method.pass(plain, "v${method.registers(plain).first()}", REDGIFS.method("autoplay"))
            val upstream = method.only(
                "cached source's upstream",
                methodCall(name = "setUpstreamDataSourceFactory", parameters = listOf(FACTORY)),
                opcode(Opcode.NEW_INSTANCE),
            )
            val factory = method.registers(upstream).last()
            if (method.registers(upstream + 1).first() != factory) throw PatchException("The cached source's upstream is used again after it is set")
            method.pass(upstream, "v$factory", REDGIFS.method("autoplay"))
            answerRequests("Redgifs")
        }
    }
