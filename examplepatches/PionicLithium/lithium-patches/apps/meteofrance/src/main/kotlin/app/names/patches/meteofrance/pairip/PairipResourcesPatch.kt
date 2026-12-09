package app.names.patches.meteofrance.pairip

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.deleteResource

internal val PairipResourcesPatch = patch(
    name = "PairIP Resources",
    description = "Removes the embedded PairIP VM bytecode asset " +
        "(assets/DJLXwDh8CFXk5Mgh).",
    default = false,
) {
    execute {
        deleteResource("assets/DJLXwDh8CFXk5Mgh")
    }
}
