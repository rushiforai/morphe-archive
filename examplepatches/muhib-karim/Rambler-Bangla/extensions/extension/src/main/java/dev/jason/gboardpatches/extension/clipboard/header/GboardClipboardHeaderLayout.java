package dev.jason.gboardpatches.extension.clipboard.header;

import android.content.res.Resources;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/** Public-API view lookups for the clipboard header; callers supply the reviewed names/types. */
public final class GboardClipboardHeaderLayout {
    private GboardClipboardHeaderLayout() { }

    public static int idByName(View root, String name) {
        int ownId = root.getId();
        if (ownId == View.NO_ID || (ownId >>> 24) == 0) return 0;
        Resources res = root.getResources();
        try { return res.getIdentifier(name, "id", res.getResourcePackageName(ownId)); }
        catch (Resources.NotFoundException ignored) { return 0; }
    }

    public static TextView findTitle(View root, View excluded, Class<?> opaque) {
        if (root == excluded || (opaque != null && opaque.isInstance(root))) return null;
        if (root instanceof TextView text) return text;
        if (!(root instanceof ViewGroup group)) return null;
        for (int i = 0, n = group.getChildCount(); i < n; i++) {
            TextView found = findTitle(group.getChildAt(i), excluded, opaque);
            if (found != null) return found;
        }
        return null;
    }
}
