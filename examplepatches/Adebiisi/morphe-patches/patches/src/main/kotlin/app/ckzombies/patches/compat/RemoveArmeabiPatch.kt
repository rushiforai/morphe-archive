package app.ckzombies.patches.compat

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch

/** Removes the legacy armeabi library, as no supported devices use this ABI anymore. */
internal val removeArmeabiPatch = patch {
    execute {
        deleteResource("lib/armeabi/")
    }
}
