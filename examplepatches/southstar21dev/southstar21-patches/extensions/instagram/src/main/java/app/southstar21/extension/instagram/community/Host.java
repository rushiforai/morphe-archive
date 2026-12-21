package app.southstar21.extension.instagram.community;

import android.view.View;
import android.widget.LinearLayout;

/** What Community needs from the settings menu it lives in: its pages and their frame. */
public interface Host {
    /** Builds a page; it's built again when you come back to it, so it reads what it shows from memory. */
    interface PageBuilder {
        View build();
    }

    void push(PageBuilder page);

    void back();

    /** Builds the page on top again in place, keeping where it was scrolled. */
    void refresh();

    /** A page as the menu frames them: a back button, a title that shows once scrolled, the content. */
    View frame(String backLabel, String title, LinearLayout content);

    /** An empty page list, padded like the menu's. */
    LinearLayout list();

    /** Opens the menu's Crash logs page. */
    default void crashLogs() {
    }

    /** "None", or how many crashes are kept and when the latest was. */
    default String crashLogsStatus() {
        return null;
    }
}
