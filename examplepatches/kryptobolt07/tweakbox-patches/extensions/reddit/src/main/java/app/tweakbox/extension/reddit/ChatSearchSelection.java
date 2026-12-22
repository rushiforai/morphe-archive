package app.tweakbox.extension.reddit;

import java.util.ArrayList;
import java.util.List;

import app.tweakbox.extension.reddit.ChatSearchMode.Tab;

/** Tab choices and transitions while browsing, typing and applying filters. */
final class ChatSearchSelection {
    final ChatQuery.ScopeKind scopeKind;
    String query = "";
    ChatQuery.FilterSpec filters = ChatQuery.FilterSpec.EMPTY;
    Tab tab;
    private Tab priorBrowseTab;
    boolean explicit;
    boolean pinsSupported;

    ChatSearchSelection(ChatQuery.ScopeKind scopeKind) {
        this.scopeKind = scopeKind;
        tab = defaultBrowseTab();
        priorBrowseTab = tab;
    }

    private boolean isGlobal() {
        return scopeKind == ChatQuery.ScopeKind.GLOBAL;
    }

    private Tab defaultBrowseTab() {
        if (scopeKind == ChatQuery.ScopeKind.GLOBAL) return Tab.ALL;
        if (scopeKind == ChatQuery.ScopeKind.GROUP) return Tab.MEMBERS;
        return Tab.MESSAGES;
    }

    private Tab defaultResultTab() {
        if (scopeKind == ChatQuery.ScopeKind.GLOBAL && filters.inRoomId == null) return Tab.ALL;
        return Tab.MESSAGES;
    }

    boolean searching() {
        return !query.isEmpty() || !filters.isEmpty();
    }

    void filter(ChatQuery.FilterSpec next, boolean messageFilterAdded) {
        boolean wasSearching = searching();
        boolean kindChanged = !filters.kinds.ids().equals(next.kinds.ids());
        filters = next;
        boolean nowSearching = searching();
        if (!wasSearching && nowSearching) {
            priorBrowseTab = tab;
        }
        // A room restriction narrows the current section, including when combined with Has.
        if (!kindChanged && messageFilterAdded && (tab == Tab.MEMBERS || next.hasType != null
                || (next.inRoomId != null && (tab == Tab.ALL || tab == Tab.CHATS)))) {
            tab = Tab.MESSAGES;
            explicit = true;
        }
        if (!nowSearching && !explicit) tab = priorBrowseTab;
        ensureTabCompatible();
    }

    void type(String next) {
        boolean wasSearching = searching();
        query = next;
        boolean nowSearching = searching();

        if (!wasSearching && nowSearching) {
            priorBrowseTab = tab;
            // Respect any tab the user explicitly picked; only auto-switch untouched default browse tabs.
            if (!explicit) {
                tab = defaultResultTab();
            }
        } else if (wasSearching && !nowSearching) {
            if (!explicit) {
                tab = priorBrowseTab;
            }
        }
        ensureTabCompatible();
    }

    List<Tab> visibleTabs() {
        List<Tab> result = new ArrayList<>();
        if (isGlobal() && filters.inRoomId == null) {
            result.add(Tab.ALL);
            result.add(Tab.CHATS);
        } else if (scopeKind == ChatQuery.ScopeKind.GROUP && !filters.hasMessageConstraint()) {
            result.add(Tab.MEMBERS);
        }
        result.add(Tab.MESSAGES);
        ChatSelections types = filters.types;
        if (filters.hasType == null || types.contains("image") || types.contains("gif")
                || types.contains("sticker")) result.add(Tab.MEDIA);
        if (!isGlobal() && pinsSupported) result.add(Tab.PINS);
        if (filters.hasType == null || types.contains("link")) result.add(Tab.LINKS);
        return result;
    }

    void ensureTabCompatible() {
        List<Tab> tabs = visibleTabs();
        if (tabs.isEmpty()) {
            tab = Tab.MESSAGES;
            return;
        }
        if (!tabs.contains(tab)) {
            tab = searching() ? defaultResultTab() : defaultBrowseTab();
            if (!tabs.contains(tab)) tab = tabs.get(0);
        }
    }
}
