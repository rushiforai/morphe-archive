package app.morphe.extension.shared.patches.toolkit.similarity

/** Where a similarity scan put an item: its group, and whether it is the group's kept best copy. */
data class Cluster(@JvmField val id: Int, @JvmField val role: Role) {
    enum class Role {
        KEPT,
        DUPLICATE,
    }
}
