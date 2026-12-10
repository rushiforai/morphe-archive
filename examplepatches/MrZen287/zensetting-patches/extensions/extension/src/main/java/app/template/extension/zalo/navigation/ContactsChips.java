package app.template.extension.zalo.navigation;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Hides the Contacts tab's flat chip strip (Tất cả / Bạn bè / OA) in Liquid Glass, so the contact list starts
 * directly under the search field. Nothing is moved or restyled: the row is simply collapsed.
 */
public final class ContactsChips {
    private ContactsChips() { }

    private static final String[] CHIP_IDS = {"chip_tab_all", "chip_tab_friend", "chip_tab_oa"};
    private static final WeakHashMap<View, Boolean> DONE = new WeakHashMap<>();

    public static void install(View root) {
        if (root == null) return;
        Context ctx = root.getContext();
        if (!ZenLiquidGlass.isActive(ctx)) return;
        if (DONE.containsKey(root)) return;

        ViewGroup strip = findById(ctx, root, "chip_tabs_container");
        if (strip == null) strip = findById(ctx, root, "chip_tabs_scroll");
        if (strip == null) strip = findChipRow(root);
        if (strip == null) return;
        DONE.put(root, Boolean.TRUE);

        // Collapse the strip itself only: its parent also holds the contact list, so hiding that would blank
        // the whole tab.
        int stripHeight = strip.getHeight();
        ViewGroup.LayoutParams params = strip.getLayoutParams();
        if (params != null) {
            params.height = 0;
            strip.setLayoutParams(params);
        }
        strip.setVisibility(View.GONE);

        // Zalo also reserves the strip's height in small wrapper views on the way up. Collapse only wrappers that
        // are exactly as tall as the strip, so the list container is never touched.
        int limit = ZenLiquidGlass.dp(ctx, 8);
        View child = strip;
        for (int level = 0; level < 3; level++) {
            if (!(child.getParent() instanceof ViewGroup parent)) break;
            if (stripHeight > 0 && parent.getChildCount() <= 2
                    && parent.getHeight() <= stripHeight + limit
                    && parent.getLayoutParams() != null) {
                ViewGroup.LayoutParams parentParams = parent.getLayoutParams();
                parentParams.height = 0;
                parent.setLayoutParams(parentParams);
            }
            child = parent;
        }
    }

    private static ViewGroup findById(Context ctx, View root, String name) {
        int id = ctx.getResources().getIdentifier(name, "id", ctx.getPackageName());
        if (id == 0) return null;
        View found = root.findViewById(id);
        return found instanceof ViewGroup group ? group : null;
    }

    /** Fallback when the ids move: the row that directly holds the three chips. */
    private static ViewGroup findChipRow(View root) {
        List<View> stack = new ArrayList<>();
        stack.add(root);
        while (!stack.isEmpty()) {
            View view = stack.remove(stack.size() - 1);
            if (view instanceof ViewGroup group) {
                int clickable = 0;
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (group.getChildAt(i).isClickable()) clickable++;
                }
                if (group.getChildCount() >= 2 && group.getChildCount() <= 4 && clickable >= 2
                        && isChipStrip(group)) {
                    return group;
                }
                for (int i = 0; i < group.getChildCount(); i++) stack.add(group.getChildAt(i));
            }
        }
        return null;
    }

    private static boolean isChipStrip(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof HorizontalScrollView || child instanceof android.widget.TextView) return true;
        }
        return false;
    }
}
