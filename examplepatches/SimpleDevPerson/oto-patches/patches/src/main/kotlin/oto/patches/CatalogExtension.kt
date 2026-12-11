package oto.patches

import app.morphe.patcher.patch.patch

internal val catalogExtension = patch {
    extendWith("extensions/catalog.mpe")
}
