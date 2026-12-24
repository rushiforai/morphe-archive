package app.morphe.extension.shared.patches.creations

import app.morphe.extension.shared.Logger

/**
 * Rewrites one Made-For-You card in the presenter's state flow. Photos' tile (sna) and wrapper
 * (sny) are immutable, so a changed card is rebuilt through their constructors.
 */
internal class MfyTiles(
    private val bindings: CreationBindings,
    private val status: CreationStatus,
    private val flows: StateFlowAccess,
) {
    fun update(presenter: Any, cardId: String, state: CardState) {
        runCatching { rewrite(presenter, cardId, state) }
            .onFailure { Logger.printInfo { "Error in updateMfyCardTileState: $it" } }
    }

    private fun rewrite(presenter: Any, cardId: String, state: CardState) {
        val flow = flows.find(presenter, bindings.presenterStateFlowField) ?: return
        val wrapper = flows.read(flow) ?: return
        val tiles = Reflection.firstListField(wrapper)?.get(wrapper) as? List<*>
        val present = tiles.orEmpty().filterNotNull()
        if (present.none { cardIdOf(it) == cardId }) {
            return
        }
        val statusValue = state.status?.let(status::resolve)
        val newTiles = present.mapNotNull { tile ->
            when {
                cardIdOf(tile) != cardId -> tile
                state == CardState.GONE -> null
                else -> rebuildTile(tile, statusValue) ?: tile
            }
        }
        val newWrapper = rebuildWrapper(wrapper, newTiles)
        if (newWrapper != null && flows.write(flow, newWrapper)) {
            Logger.printInfo { "MFY card $cardId is $state (${newTiles.size} cards left)" }
        }
    }

    // The card id is field "a" in current builds; otherwise the first non-null String field.
    private fun cardIdOf(tile: Any): String? =
        runCatching { Reflection.declaredValue(tile, "a") as? String }
            .getOrElse {
                tile.javaClass.declaredFields
                    .asSequence()
                    .filter { it.type == String::class.java }
                    .firstNotNullOfOrNull { field ->
                        runCatching {
                                field.isAccessible = true
                                field.get(tile) as? String
                            }
                            .getOrNull()
                    }
            }

    private fun rebuildTile(tile: Any, newStatus: Any?): Any? =
        runCatching {
                val args =
                    bindings.tileCtorFields.map { name ->
                        if (name == bindings.tileStatusField) {
                            newStatus
                        } else {
                            Reflection.declaredValue(tile, name)
                        }
                    }
                Reflection.construct(tile.javaClass, args)
            }
            .onFailure { Logger.printInfo { "Failed creating updated sna tile: $it" } }
            .getOrNull()

    private fun rebuildWrapper(wrapper: Any, tiles: List<Any>): Any? =
        runCatching {
                val args =
                    bindings.stateWrapperCtorFields.map { name ->
                        val field = wrapper.javaClass.getDeclaredField(name)
                        field.isAccessible = true
                        if (List::class.java.isAssignableFrom(field.type)) {
                            tiles
                        } else {
                            field.get(wrapper)
                        }
                    }
                Reflection.construct(wrapper.javaClass, args)
            }
            .onFailure { Logger.printInfo { "Failed creating updated sny: $it" } }
            .getOrNull()
}
