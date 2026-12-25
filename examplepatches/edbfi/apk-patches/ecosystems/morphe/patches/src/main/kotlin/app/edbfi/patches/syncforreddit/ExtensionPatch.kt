// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit

import app.edbfi.patches.shared.Facade
import app.morphe.patcher.patch.patch

/** The class of this name in `facades/syncforreddit/`. */
internal fun facade(name: String) = Facade("Lapp/edbfi/extension/syncforreddit/$name;")

/** Adds the extension's classes to the app. Patches that call into it depend on this one. */
internal val extensionPatch =
    patch {
        // As named in extensions/syncforreddit/build.gradle.kts.
        extendWith("extensions/edbfi/syncforreddit.mpe")
    }
