// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.media

import app.edbfi.behaviour.syncforreddit.media.MediaLiteral
import app.reseam.patch.method

internal fun mediaMethods(literals: List<MediaLiteral>) = literals.map { literal ->
    method("Sync ${literal.sourceFile} containing ${literal.value}") {
        strings(literal.value)
        custom { classDef.sourceFile == literal.sourceFile }
    }
}
