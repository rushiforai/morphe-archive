package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.view.View;

import java.util.List;
import java.util.Map;

/** Draws the filter pills, the sliders badge and the field hint, and owns the portraits the pills show. */
final class ChatSearchPills {
    /** What a pill tap asks of the controller. */
    interface Host {
        /** The screen is closing or handing over to a chat. */
        boolean busy();

        void toggleDraft(String id);

        void cancelDraft();

        boolean drafting();

        void startDraft(ChatFilters.DraftFilter draft);

        void hideKeyboard();

        void openDatePicker();

        void removeKind(ChatFilterPills.Kind kind);
    }

    /** Everything one redraw reads. */
    static final class State {
        ChatFilters filters;
        ChatQuery.FilterSpec active;
        ChatQuery.FilterSpec draftSelections;
        ChatFilters.DraftFilter draft;
        Map<String, ChatPeople.Member> roomById;
        List<ChatSearchIndex.SenderOption> allSenders;
        boolean restoringHeader;
        String baseHint;
    }

    private final Activity activity;
    private final Object session;
    private final Host host;
    private final ChatPillAvatars roomAvatars = new ChatPillAvatars();
    private final ChatPillAvatars pillAvatars = new ChatPillAvatars();

    ChatSearchPills(Activity activity, Object session, Host host) {
        this.activity = activity;
        this.session = session;
        this.host = host;
    }

    void clear() {
        roomAvatars.clear();
        pillAvatars.clear();
    }

    /** String for the hint of a drafted filter. */
    static String draftHint(Activity activity, ChatFilters.DraftFilter draft) {
        return activity.getString(string(activity, ChatSearchDraft.hintKey(draft)));
    }

    void update(ChatSearchHeader header, ChatSearchField pillScroller, State state) {
        ChatFilters.DraftFilter draftFilter = state.draft;
        header.applySelection.setVisibility(draftFilter != null ? View.VISIBLE : View.GONE);
        header.slidersAnchor.setVisibility(draftFilter != null ? View.GONE : View.VISIBLE);
        int activeCount = state.active.activeCount();
        int brand = accent(activity);
        header.slidersBadge.setVisibility(activeCount > 0 ? View.VISIBLE : View.GONE);
        if (activeCount > 0) header.slidersBadge.setText(String.valueOf(activeCount));
        if (header.slidersIcon != null) {
            header.slidersIcon.setImageTintList(ColorStateList.valueOf(
                    activeCount > 0 ? brand : color(activity, "rdt_body_text_color")));
        }

        String dateLabel = state.filters == null ? null : state.filters.compactDateLabel();
        ChatQuery.FilterSpec displayed = draftFilter == null ? state.active : state.draftSelections;
        final Map<String, ChatPeople.Member> roomById = state.roomById;
        roomAvatars.sync(activity, session, null, roomById, displayed.rooms, draftFilter == ChatFilters.DraftFilter.IN_CHAT);
        pillAvatars.sync(activity, session, state.allSenders, null, displayed.senders, draftFilter == ChatFilters.DraftFilter.FROM);
        int pillCount = ChatFilterPills.render(activity, header.filterChips, displayed, draftFilter, dateLabel,
                new ChatFilterPills.Callback() {
                    @Override public View avatar(ChatFilterPills.Kind kind, String individual) {
                        if (kind == ChatFilterPills.Kind.IN_CHAT) return roomAvatars.take(activity, displayed.rooms, individual);
                        return pillAvatars.take(activity, displayed.senders, individual);
                    }

                    @Override public String name(ChatFilterPills.Kind kind, String id, String saved) {
                        // A name can be recovered after the filter was chosen.
                        ChatPeople.Member room = kind == ChatFilterPills.Kind.IN_CHAT ? roomById.get(id) : null;
                        return room == null ? saved : room.name;
                    }

                    @Override public void onRemoveSelection(String id) {
                        host.toggleDraft(id);
                    }

                    @Override public void onEditPill(ChatFilterPills.Kind kind) {
                        if (host.busy()) return;
                        if (host.drafting()) host.cancelDraft();
                        if (kind == ChatFilterPills.Kind.IN_CHAT) host.startDraft(ChatFilters.DraftFilter.IN_CHAT);
                        else if (kind == ChatFilterPills.Kind.FROM) host.startDraft(ChatFilters.DraftFilter.FROM);
                        else if (kind == ChatFilterPills.Kind.HAS) host.startDraft(ChatFilters.DraftFilter.HAS);
                        else if (kind == ChatFilterPills.Kind.KIND) host.startDraft(ChatFilters.DraftFilter.KIND);
                        else if (kind == ChatFilterPills.Kind.DATE) {
                            host.hideKeyboard();
                            host.openDatePicker();
                        }
                    }

                    @Override public void onRemovePill(ChatFilterPills.Kind kind) {
                        if (host.busy()) return;
                        host.removeKind(kind);
                    }

                    @Override public void onCancelDraft() {
                        host.cancelDraft();
                    }
                });

        header.searchGlass.setVisibility(pillCount > 0 ? View.GONE : View.VISIBLE);
        pillScroller.setHorizontalFadingEdgeEnabled(pillCount > 0);
        if (draftFilter != null) {
            header.input.setHint(draftHint(activity, draftFilter));
        } else if (pillCount > 0) {
            header.input.setHint(string(activity, "hint_more"));
        } else {
            header.input.setHint(state.baseHint);
        }
        if (!state.restoringHeader) pillScroller.revealEditor();
    }
}
