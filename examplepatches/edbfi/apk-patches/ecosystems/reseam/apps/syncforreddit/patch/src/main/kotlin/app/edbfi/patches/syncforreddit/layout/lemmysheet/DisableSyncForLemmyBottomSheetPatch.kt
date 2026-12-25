// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.layout.lemmysheet

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.dex.Opcode
import app.reseam.patch.patch
import app.reseam.patch.points
import app.reseam.patch.skipWhen

val disableSyncForLemmyBottomSheet = patch(SyncPatchStrings.lemmysheet) {
    description(SyncPatchStrings.lemmysheetDescription)
    compatibleWith(syncForReddit)

    execute {
        SyncMembers.START.target().points("Show Sync for Lemmy bottom sheet") {
            calls(SyncMembers.SHOW_SHEET.target())
            argument(0) {
                opcode(Opcode.CONST_CLASS)
                type(SyncMembers.LEMMY_SHEET)
            }
        }.single().skipWhen { bool(true) }
    }
}
