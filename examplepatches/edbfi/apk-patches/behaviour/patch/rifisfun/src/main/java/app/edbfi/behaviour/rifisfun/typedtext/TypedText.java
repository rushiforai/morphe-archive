// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.typedtext;

import app.edbfi.behaviour.xml.nodes.XmlNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Android's ScrollView ignores its own padding when it scrolls the cursor into view: once a reply is taller than the
 * space above the keyboard, the line being typed sits in the ScrollView's bottom padding, which clips it, so it is cut
 * off at the bottom edge of the box. As a margin instead, the space stays the same and the ScrollView's own area ends
 * where the box does, so the cursor's line stays whole.
 */
public final class TypedText {
    private TypedText() {}

    /**
     * The reply box (also used to edit), the new message box and the two modmail boxes, which only exist in res/layout.
     * Each holds its whole form in a ScrollView, padded on all sides and placed in a FrameLayout that draws the box.
     */
    public static final List<String> LAYOUTS = Collections.unmodifiableList(
            Arrays.asList("comment_reply_dialog", "compose_message_dialog", "compose_modmail_dialog", "modmail_reply_dialog"));

    private static final String PADDING = "android:padding";
    private static final String MARGIN = "android:layout_margin";

    /** What follows {@link #MARGIN} in every margin attribute a view's layout params read. */
    private static final List<String> MARGINS = Arrays.asList("", "Top", "Bottom", "Left", "Right", "Start", "End", "Horizontal", "Vertical");

    /** Checks every layout, given by its name and root, and returns the edit that changes them. */
    public static Runnable edit(Map<String, XmlNode> layouts) {
        List<XmlNode> scrollViews = new ArrayList<>();
        for (Map.Entry<String, XmlNode> layout : layouts.entrySet()) scrollViews.add(scrollView(layout.getKey(), layout.getValue()));
        return () -> {
            for (XmlNode scrollView : scrollViews) scrollView.rename(PADDING, MARGIN);
        };
    }

    private static XmlNode scrollView(String layout, XmlNode root) {
        List<XmlNode> found = new ArrayList<>();
        for (XmlNode node : root.all()) {
            if (node.tag().equals("ScrollView")) found.add(node);
        }
        if (found.size() != 1) throw new IllegalStateException("Expected one ScrollView in " + layout + ", found " + found.size());
        XmlNode scrollView = found.get(0);
        check(scrollView.get(PADDING) != null, layout, "has no padding");
        for (String side : MARGINS) check(scrollView.get(MARGIN + side) == null, layout, "already has " + MARGIN + side);
        // The margin keeps the box as it was only if the box is drawn by something else and the ScrollView's parent lays
        // out margins.
        check(scrollView.get("android:background") == null, layout, "has a background of its own");
        XmlNode parent = scrollView.parent();
        String place = parent == null ? "the root" : "in " + parent.tag();
        check(place.equals("in FrameLayout"), layout, "is " + place + ", not in a FrameLayout");
        return scrollView;
    }

    private static void check(boolean expected, String layout, String problem) {
        if (!expected) throw new IllegalStateException("The ScrollView in " + layout + " " + problem);
    }
}
