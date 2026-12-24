package app.tweakbox.extension.reddit;

/** The inline filter being picked in the search field, and the selections made so far. */
final class ChatSearchDraft {
    /** Null when no filter is being drafted. */
    ChatFilters.DraftFilter filter;
    ChatQuery.FilterSpec selections;
    String savedQuery = "";
    String inputText = "";

    boolean active() {
        return filter != null;
    }

    void start(ChatFilters.DraftFilter draft, ChatQuery.FilterSpec current, String queryToSave) {
        savedQuery = queryToSave;
        selections = current;
        filter = draft;
        inputText = "";
    }

    void end() {
        filter = null;
        inputText = "";
    }

    void toggle(String id, String name) {
        if (filter == null) return;
        switch (filter) {
            case FROM: selections = selections.withFrom(id, name); break;
            case IN_CHAT: selections = selections.withInRoom(id, name); break;
            case HAS: selections = selections.withHas(id); break;
            case KIND: selections = selections.withKind(id); break;
        }
    }

    /** The most recent selection for the drafted filter, or null when none. */
    String lastSelected() {
        return filter == ChatFilters.DraftFilter.FROM ? selections.fromSenderId
                : filter == ChatFilters.DraftFilter.IN_CHAT ? selections.inRoomId
                : filter == ChatFilters.DraftFilter.KIND ? selections.kinds.latest()
                : selections.hasType;
    }

    /** String resource name of the hint for a drafted filter. */
    static String hintKey(ChatFilters.DraftFilter draft) {
        switch (draft) {
            case FROM: return "hint_from";
            case IN_CHAT: return "hint_in";
            case KIND: return "hint_kind";
            case HAS:
            default: return "hint_has";
        }
    }
}
