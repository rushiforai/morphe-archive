package app.tweakbox.extension.reddit;

import android.view.View;
import android.view.ViewGroup;

import java.util.IdentityHashMap;
import java.util.Map;

/** Hides the host screen from accessibility while the search overlay is on top, then restores it. */
final class ChatSearchUnderlying {
    private final ViewGroup content;
    private final Map<View, Integer> hidden = new IdentityHashMap<>();

    ChatSearchUnderlying(ViewGroup content) {
        this.content = content;
    }

    void hide(View overlay) {
        for (int i = 0; i < content.getChildCount(); i++) {
            View sibling = content.getChildAt(i);
            if (sibling == overlay || hidden.containsKey(sibling)) continue;
            hidden.put(sibling, sibling.getImportantForAccessibility());
            sibling.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
    }

    void expose() {
        for (Map.Entry<View, Integer> entry : hidden.entrySet()) {
            entry.getKey().setImportantForAccessibility(entry.getValue());
        }
        hidden.clear();
    }
}
