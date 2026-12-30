package org.mozilla.fenix.tabstray.redux.state;

import java.util.List;

/** Stub: what the tab manager shows. */
public final class TabsTrayState {
    private TabsTrayState() {
    }

    public Page getSelectedPage() {
        throw new UnsupportedOperationException();
    }

    public String getSelectedTabId() {
        throw new UnsupportedOperationException();
    }

    public NormalTabsState getNormalTabsState() {
        throw new UnsupportedOperationException();
    }

    public InactiveTabsState getInactiveTabs() {
        throw new UnsupportedOperationException();
    }

    public PrivateBrowsingState getPrivateBrowsing() {
        throw new UnsupportedOperationException();
    }

    public TabSearchState getTabSearchState() {
        throw new UnsupportedOperationException();
    }

    public static final class NormalTabsState {
        private NormalTabsState() {
        }

        public List<?> getItems() {
            throw new UnsupportedOperationException();
        }
    }

    public static final class InactiveTabsState {
        private InactiveTabsState() {
        }

        public List<?> getTabs() {
            throw new UnsupportedOperationException();
        }
    }

    public static final class PrivateBrowsingState {
        private PrivateBrowsingState() {
        }

        public List<?> getTabs() {
            throw new UnsupportedOperationException();
        }

        public boolean isLocked() {
            throw new UnsupportedOperationException();
        }
    }
}
