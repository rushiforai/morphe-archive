package org.mozilla.fenix.tabstray.data;

import java.util.List;

/** Stub: an entry of the tab manager, a tab or a tab group. */
public interface TabsTrayItem {
    final class Tab implements TabsTrayItem {
        private Tab() {
        }

        public String getId() {
            throw new UnsupportedOperationException();
        }

        public String getUrl() {
            throw new UnsupportedOperationException();
        }

        public long getLastAccess() {
            throw new UnsupportedOperationException();
        }

        public boolean isMediaActive() {
            throw new UnsupportedOperationException();
        }
    }

    final class TabGroup implements TabsTrayItem {
        private TabGroup() {
        }

        public List<?> getTabs() {
            throw new UnsupportedOperationException();
        }
    }
}
