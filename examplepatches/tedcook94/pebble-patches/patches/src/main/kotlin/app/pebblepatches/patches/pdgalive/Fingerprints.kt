package app.pebblepatches.patches.pdgalive

import app.morphe.patcher.Fingerprint

internal object IsAutoOpenEnabledFingerprint : Fingerprint(
    definingClass = "Lapp/pebblepatches/extension/pdgalive/PdgaBridge;",
    name = "isAutoOpenEnabled",
    returnType = "Z",
    parameters = listOf(),
)
