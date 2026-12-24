package app.morphe.extension.shared.patches.creations

/** Photos' creation save states, as singleton status objects of its obfuscated status classes. */
internal enum class StatusKind {
    SAVED,
    SAVING,
}

/** What a Made-For-You card shows. UNSAVED has no status, so Photos shows its Save button. */
internal enum class CardState(val status: StatusKind?) {
    SAVING(StatusKind.SAVING),
    SAVED(StatusKind.SAVED),
    UNSAVED(null),
    GONE(null),
}

/**
 * What happens to a Made-For-You card. Each event leads to [target] from every state: a save goes
 * SAVING, then SAVED, then GONE from the carousel once SAVED has been shown, or back to UNSAVED
 * when it fails. A registry reset puts every card back to UNSAVED.
 */
internal enum class CardEvent(val target: CardState) {
    SAVE_REQUESTED(CardState.SAVING),
    SAVE_SUCCEEDED(CardState.SAVED),
    SAVED_SHOWN(CardState.GONE),
    SAVE_FAILED(CardState.UNSAVED),
    REGISTRY_RESET(CardState.UNSAVED),
}

/** The part a set field of the Made-For-You presenter plays. */
internal enum class SetRole {
    PENDING,
    SAVED,
    OTHER,
}

/**
 * How a presenter set is reached: as a java.util.Set, or by reflection for Photos' desugared
 * ConcurrentHashMap.KeySetView, which is left alone unless it is the pending or saved set.
 */
internal enum class SetAccess {
    JAVA_SET,
    REFLECTIVE,
}

internal sealed interface SetEdit {
    data class MarkSaved(val cardId: String) : SetEdit

    data object ClearSaved : SetEdit
}

internal sealed interface SetAction {
    data class Add(val value: String) : SetAction

    data class Remove(val value: String) : SetAction

    data object Clear : SetAction

    data object Keep : SetAction
}

internal object MfyCardRules {
    fun roleOf(fieldName: String, pendingField: String, savedField: String): SetRole =
        when (fieldName) {
            pendingField -> SetRole.PENDING
            savedField -> SetRole.SAVED
            else -> SetRole.OTHER
        }

    fun setAction(role: SetRole, edit: SetEdit, access: SetAccess): SetAction =
        when (edit) {
            is SetEdit.MarkSaved ->
                when (role) {
                    SetRole.PENDING -> SetAction.Remove(edit.cardId)
                    SetRole.SAVED -> SetAction.Add(edit.cardId)
                    SetRole.OTHER -> otherSet(access, SetAction.Add(edit.cardId))
                }
            SetEdit.ClearSaved ->
                when (role) {
                    SetRole.PENDING -> SetAction.Keep
                    SetRole.SAVED -> SetAction.Clear
                    SetRole.OTHER -> otherSet(access, SetAction.Clear)
                }
        }

    private fun otherSet(access: SetAccess, action: SetAction): SetAction =
        when (access) {
            SetAccess.JAVA_SET -> action
            SetAccess.REFLECTIVE -> SetAction.Keep
        }
}
