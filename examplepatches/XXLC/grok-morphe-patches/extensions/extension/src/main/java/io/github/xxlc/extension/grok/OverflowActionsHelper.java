package io.github.xxlc.extension.grok;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Transfers enabled Heart (Like/Unlike) and Share actions stripped from the primary
 * Imagine post action pill into the 3-dots overflow sheet without retaining post state
 * across calls or reusing stale cached actions.
 */
public final class OverflowActionsHelper {
    private static final ThreadLocal<List<Object>> COLLECTING = new ThreadLocal<>();

    private OverflowActionsHelper() {}

    public static void beginCollect() {
        COLLECTING.set(Collections.emptyList());
    }

    public static void record(Object heartAction, Object shareAction) {
        if (COLLECTING.get() == null) {
            return;
        }
        if (heartAction == null && shareAction == null) {
            COLLECTING.set(Collections.emptyList());
            return;
        }
        List<Object> list = new ArrayList<>(2);
        if (heartAction != null) {
            list.add(heartAction);
        }
        if (shareAction != null) {
            list.add(shareAction);
        }
        COLLECTING.set(list);
    }

    public static List<Object> finishCollect() {
        List<Object> list = COLLECTING.get();
        COLLECTING.remove();
        return (list == null || list.isEmpty()) ? null : list;
    }

    public static List<Object> prependSection(List<Object> sections, Object movedSection) {
        if (movedSection == null) {
            return sections;
        }
        List<Object> out = new ArrayList<>(sections.size() + 1);
        out.add(movedSection);
        out.addAll(sections);
        return out;
    }
}
