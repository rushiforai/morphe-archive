package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The long-press menu as a floating card under the message (#176). Messenger puts the emoji row over the message you
 * pressed and drops Reply, Copy and the rest into a bar across the bottom of the screen, which is a reach on a tall
 * phone. With the switch on, those same actions go up as a rounded card right under the message, like an iPhone, and the
 * bar at the bottom goes away. Every row is Messenger's own action: a tap passes the press straight back to the button
 * it came from, so Reply, Edit, Unsend, Forward, Copy and More keep doing exactly what they did, and the emoji row and
 * swipe to reply are left alone. The chat behind blurs through Blur behind menus, which this sits under.
 * Nothing here is certain about Messenger's layout, so anything unexpected leaves the bottom bar as it was.
 */
final class FloatingMenu {
    /** The switch, under Blur behind menus in the settings Look tab. */
    static final String KEY = "floating_menu";

    /** The card: how round, how wide, how tall a row is, and the gap it keeps from the message and the screen edges. */
    static final int CORNER_DP = 16;
    static final int WIDTH_DP = 232;
    static final int ROW_HEIGHT_DP = 50;
    static final int ROW_PADDING_DP = 18;
    static final int CARD_PADDING_DP = 6;
    static final int GAP_DP = 10;
    static final int EDGE_DP = 12;
    static final int ELEVATION_DP = 12;
    static final int ICON_DP = 20;
    static final float LABEL_SP = 16f;

    /** How many views of the menu to look through, and how many of the chat behind it. */
    static final int MENU_SEARCH_LIMIT = 96;
    static final int CHAT_SEARCH_LIMIT = 600;
    /** How far from the emoji row's edge the pressed message's own edge can be, in dp. */
    static final int ANCHOR_DP = 24;
    /** How many emoji rows tall a message has to be for Messenger to lay the row over it instead of above it. */
    static final int TALL_ROWS = 2;
    /** Too few actions and this isn't the menu; too many and Messenger's layout isn't what's expected. */
    static final int MIN_ACTIONS = 2, MAX_ACTIONS = 8;
    /** How much of the chat's width a message can take up. Anything wider is a whole line of the chat. */
    static final float LINE_SHARE = 0.9f;
    /** Maximum width/height in dp of a small side icon (sender avatar or forward button) next to a message bubble. */
    static final int SMALL_ICON_DP = 52;
    /** How many layers up from what took the press the whole message can sit, like the album around one photo. */
    static final int CLIMB_LIMIT = 4;
    /** How far apart two parts of one message can sit in its line, like a reply's quote over its own bubble, in dp. */
    static final int PART_GAP_DP = 8;
    /** The tag Messenger puts on its own emoji row, which it finds the row by too. */
    static final String ROW_TAG = "REACTIONS_BAR_VIEW_TAG";
    /** How wide the emoji row is at least, in dp, unless that's more than half the frame: six faces and the +. */
    static final int ROW_MIN_DP = 200;

    /** How the last pressed message was found, and why the last card wasn't built, for the line in logcat. */
    static String route = "none";
    static String refusal = "none";
    /**
     * Where the press landed when pressed() handed back the message's whole row instead, which is the side of the chat
     * the message is on (#424). Null otherwise.
     */
    static Rect hint;

    /** Menus already carrying a card, so a menu shown again after a trip to the background doesn't get a second. */
    private static final Set<View> dressed = Collections.newSetFromMap(new WeakHashMap<>());

    /** Where a view sits on screen. Tests swap it, since nothing is on a screen in a test. */
    static java.util.function.Function<View, Rect> bounds = FloatingMenu::on;

    private FloatingMenu() {}

    /** Whether the long-press actions move into a card: the switch is on and the blur patch that calls this is in. */
    static boolean wanted() {
        SharedPreferences prefs = Settings.preferences;
        return prefs != null && Settings.running() && prefs.getBoolean(KEY, false)
            && Settings.installed.contains(MenuBlur.KEY);
    }

    /** Moves a long-press menu's bottom bar into a card under the message. Never throws. */
    static void shown(android.app.Dialog dialog) {
        try {
            if (dialog == null || !dialog.isShowing() || !wanted()) return;
            android.view.Window window = dialog.getWindow();
            View overlay = window == null ? null : MenuBlur.messageMenu(window.peekDecorView());
            if (overlay == null || !dressed.add(overlay)) return;
            dress(overlay, host(dialog));
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Couldn't float a long-press menu", error);
        }
    }

    /** The chat the menu opened over, which is where the pressed message still is. Null when there's no telling. */
    static View host(android.app.Dialog dialog) {
        android.app.Activity activity = MenuBlur.activity(dialog.getContext());
        if (activity == null || activity.isFinishing()) return null;
        android.view.Window window = activity.getWindow();
        return window == null ? null : window.peekDecorView();
    }

    /**
     * Builds the card from the menu's own bottom bar and puts it under the pressed message. Leaves the bar alone when
     * the menu isn't laid out the way this expects. The card, or null when there's none.
     */
    static View dress(View overlay, View host) {
        return dress(overlay, host, null, null);
    }

    /**
     * The same, for a menu in the chat (see InChatMenu), which keeps the emoji row wherever this puts it and is told how
     * far up that is through raised. A row lying across a photo or video moves up off it. When the pressed
     * message is drawn again on top of the chat and the card has no room under it, the row moves up with the message
     * first, the way an iPhone lifts the last message in a chat, and lift is told how far so the message is drawn that
     * much higher too. A null lift keeps the message where Messenger put it, and a null raised keeps the row there too.
     */
    static View dress(View overlay, View host, java.util.function.IntConsumer lift, java.util.function.IntConsumer raised) {
        ViewGroup actions = actionBar(overlay);
        if (actions == null) return refuse("no bar of actions");
        FrameLayout frameHolder = frame(overlay);
        if (frameHolder == null || frameHolder.getWidth() <= 0 || frameHolder.getHeight() <= 0) return refuse("no frame");
        Rect frame = bounds.apply(frameHolder);
        View panel = emojiRow(overlay, actions, frame);
        if (panel == null) return refuse("no emoji row");
        List<View> sources = buttons(actions);
        if (sources.size() < MIN_ACTIONS || sources.size() > MAX_ACTIONS) return refuse(sources.size() + " actions");
        List<String> labels = new ArrayList<>();
        for (View source : sources) {
            String label = label(source);
            if (label == null) return refuse("an action with no words");
            labels.add(label);
        }
        refusal = "none";
        Context context = overlay.getContext();
        float density = density(context);
        LinearLayout card = card(context, sources, labels, density);
        int width = (int) (WIDTH_DP * density);
        int height = height(sources.size(), density);
        Rect anchor = resting(panel);
        View message = pressed(host, overlay, anchor, density);
        Rect side = hint;
        Rect bubble = message == null ? null : span(parts(message, host, overlay, density));
        int gap = (int) (GAP_DP * density), edge = (int) (EDGE_DP * density);
        int rise = lift == null || raised == null ? 0 : rise(anchor, bubble, frame, height, gap, edge);
        if (rise > 0) {
            anchor.offset(0, -rise);
            if (bubble != null) bubble.offset(0, -rise);
            lift.accept(rise);
        }
        int clear = raised == null ? 0 : clear(anchor, bubble, frame, height, gap, edge);
        anchor.offset(0, -clear);
        if (rise + clear > 0) {
            // From the row's resting place, so a row still parked for Messenger's slide doesn't keep that offset.
            panel.setTranslationY(-(rise + clear));
            raised.accept(rise + clear);
        }
        Rect placed = place(anchor, bubble, side, frame, width, height, gap, edge);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
        params.gravity = Gravity.TOP | Gravity.START;
        params.leftMargin = placed.left - frame.left;
        params.topMargin = placed.top - frame.top;
        actions.setVisibility(View.GONE);
        // Invisible rather than gone, so nothing else in the menu moves into the room it leaves.
        View strip = strip(overlay, actions, panel, frame);
        if (strip != actions) strip.setVisibility(View.INVISIBLE);
        frameHolder.addView(card, params);
        return card;
    }

    /**
     * What holds the bar of actions and nothing else the menu shows: the bar, or the strip around it when Messenger
     * draws the bar's background there, as 591 does (#424: the strip stayed across the bottom behind the card). Up from
     * the bar while what holds it stays in the bottom third of the frame and doesn't hold the emoji row.
     */
    static View strip(View overlay, View actions, View panel, Rect frame) {
        View strip = actions;
        for (android.view.ViewParent up = actions.getParent(); up instanceof View && up != overlay; up = up.getParent()) {
            View holder = (View) up;
            if (within(panel, holder) || bounds.apply(holder).height() > frame.height() / 3) break;
            strip = holder;
        }
        return strip;
    }

    private static View refuse(String why) {
        refusal = why;
        return null;
    }

    /**
     * Where the card goes, in the coordinates the rects come in. Under the pressed message when the chat behind says
     * where it is, a line under the emoji row when it doesn't, lined up with the side the message is on and always
     * fully on screen. With no room under the message it goes over the emoji row instead, so it never covers the row.
     */
    static Rect place(Rect panel, Rect bubble, Rect frame, int width, int height, int gap, int edge) {
        return place(panel, bubble, null, frame, width, height, gap, edge);
    }

    /**
     * The same, with where the press landed when the message came back as a row as wide as the chat. That says which side
     * the message is on, and the emoji row, which Messenger often puts in the middle, doesn't (#424).
     */
    static Rect place(Rect panel, Rect bubble, Rect side, Rect frame, int width, int height, int gap, int edge) {
        Rect anchor = under(panel, bubble, frame, height, gap, edge);
        int top = anchor.bottom + gap;
        Rect wide = side != null && !side.isEmpty() ? side : panel;
        Rect horizontal = anchor.width() >= frame.width() * LINE_SHARE ? wide : anchor;
        int left = horizontal.centerX() > frame.centerX() ? horizontal.right - width : horizontal.left;
        left = Math.max(frame.left + edge, Math.min(left, frame.right - edge - width));
        int over = Math.min(panel.top, anchor.top) - gap - height;
        if (top + height > frame.bottom - edge && over >= frame.top + edge) top = over;
        top = Math.max(frame.top + edge, Math.min(top, frame.bottom - edge - height));
        return new Rect(left, top, left + width, top + height);
    }

    /**
     * What the card goes under: the pressed message, or just the emoji row when there's no message to go by. Messenger
     * lays the row across the top of a photo or video rather than over it, and that message still gets the card under it
     * as long as the row, the message and the card fit on the screen together (#162: under the row, the card covered the
     * photo). Only a message too tall for that has the card under the row, on the message's side, rather than somewhere
     * off the bottom of the screen.
     */
    private static Rect under(Rect panel, Rect bubble, Rect frame, int height, int gap, int edge) {
        if (bubble == null || bubble.isEmpty()) return panel;
        if (bubble.top >= panel.centerY()) return bubble;
        int stack = bubble.bottom - Math.min(panel.top, bubble.top) + gap + height;
        if (stack <= frame.height() - 2 * edge) return bubble;
        return new Rect(bubble.left, panel.top, bubble.right, panel.bottom);
    }

    /**
     * How far the emoji row and the pressed message have to move up for the card to fit under the message, never so
     * far that the row leaves the top of the screen. 0 when it already fits.
     */
    static int rise(Rect panel, Rect bubble, Rect frame, int height, int gap, int edge) {
        Rect anchor = under(panel, bubble, frame, height, gap, edge);
        int missing = anchor.bottom + gap + height - (frame.bottom - edge);
        if (missing <= 0) return 0;
        int room = Math.min(panel.top, anchor.top) - (frame.top + edge);
        return Math.max(0, Math.min(missing, room));
    }

    /**
     * How far the emoji row moves up to sit over a photo or video Messenger lays it across rather than on it (#162: on
     * the S22 it went 38 px down the photo and hid the top third), never so far that it leaves the top of the screen. A
     * row over a short message moves up too when it reaches more than half a gap into it: its own clear edge may touch
     * the bubble, but near the top of the chat Messenger left it 29 px in and the row covered the bubble's top (#250).
     * 0 when the row already ends over the message, for a message whose top is off the screen, and for one too tall to
     * share the screen with the row and the card, which keeps the row where the press was.
     */
    static int clear(Rect panel, Rect bubble, Rect frame, int height, int gap, int edge) {
        if (bubble == null || bubble.isEmpty() || bubble.top < frame.top + edge) return 0;
        if (panel.height() + bubble.height() + gap + height > frame.height() - 2 * edge) return 0;
        int over = panel.bottom - bubble.top;
        if (bubble.top >= panel.centerY() && over <= gap / 2) return 0;
        int room = panel.top - (frame.top + edge);
        return Math.max(0, Math.min(over, room));
    }

    /** How tall the card is for that many rows, counting the hairlines between them and its own padding. */
    static int height(int rows, float density) {
        int line = Math.max(1, (int) density);
        return rows * (int) (ROW_HEIGHT_DP * density) + (rows - 1) * line + 2 * (int) (CARD_PADDING_DP * density);
    }

    /** The card itself: one row per action, each handing its tap back to Messenger's own button. */
    static LinearLayout card(Context context, List<View> sources, List<String> labels, float density) {
        boolean light = MaterialYouTheme.chatIsLight();
        boolean blurred = ChatDialogs.blur.enabled(context);
        int surface = blurred ? ChatDialogs.glass(ChatDialogs.surface(light)) : ChatDialogs.surface(light);
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(CORNER_DP * density);
        background.setColor(surface);
        card.setBackground(background);
        card.setClipToOutline(true);
        card.setElevation(ELEVATION_DP * density);
        GradientDrawable line = new GradientDrawable();
        line.setColor(ChatDialogs.outline(light));
        line.setSize(0, Math.max(1, (int) density));
        card.setDividerDrawable(line);
        card.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
        int padding = (int) (CARD_PADDING_DP * density);
        card.setPadding(0, padding, 0, padding);
        for (int i = 0; i < sources.size(); i++) card.addView(row(context, sources.get(i), labels.get(i), light, density));
        return card;
    }

    private static TextView row(Context context, View source, String label, boolean light, float density) {
        TextView row = new TextView(context);
        row.setText(label);
        row.setTag(label);
        InvisibleButtons.own(row, label);
        row.setTextSize(LABEL_SP);
        row.setTextColor(onSurface(light));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setSingleLine(true);
        row.setEllipsize(TextUtils.TruncateAt.END);
        int side = (int) (ROW_PADDING_DP * density);
        row.setPadding(side, 0, side, 0);
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(ChatDialogs.outline(light)), null, null));
        row.setOnClickListener(view -> source.performClick());
        Drawable icon = icon(source, (int) (ICON_DP * density));
        if (icon != null) {
            row.setCompoundDrawablesRelative(icon, null, null, null);
            row.setCompoundDrawablePadding(side / 2);
        }
        row.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
            (int) (ROW_HEIGHT_DP * density)));
        return row;
    }

    /**
     * The bar of actions across the bottom of the menu: as wide as the menu, sitting on its bottom edge, and made of
     * buttons that take a tap. The emoji row never matches, since it floats near the message and takes its own taps.
     */
    static ViewGroup actionBar(View overlay) {
        if (!(overlay instanceof ViewGroup)) return null;
        Rect menu = bounds.apply(overlay);
        for (View view : tree(overlay, MENU_SEARCH_LIMIT)) {
            if (!(view instanceof ViewGroup) || view == overlay) continue;
            Rect box = bounds.apply(view);
            if (box.width() < menu.width() * 0.6 || box.height() <= 0) continue;
            if (menu.bottom - box.bottom > box.height()) continue;
            if (buttons((ViewGroup) view).size() >= MIN_ACTIONS) return (ViewGroup) view;
        }
        return null;
    }

    /** The menu's own buttons in a bar: every visible child that takes a tap. */
    static List<View> buttons(ViewGroup bar) {
        List<View> found = new ArrayList<>();
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || child.getWidth() <= 0) continue;
            if (!child.isClickable()) return Collections.emptyList();
            found.add(child);
        }
        return found;
    }

    /**
     * The emoji row Messenger floats over the pressed message, which is how the card knows where that message is: the
     * lowest thing in the menu that is short, visible, no part of the action bar and as wide as an emoji row, or the lowest
     * such thing of any width when nothing is that wide. When Messenger has tagged its row, only the row itself and what
     * holds it or sits in it count, so nothing else lower in the menu is taken for it (#293). Nothing small hanging under
     * the row is either, like what 591 shows on a message that already has a reaction: that moved up for the card while
     * the row stayed under it (#424).
     */
    static View emojiRow(View overlay, ViewGroup actions, Rect frame) {
        View tagged = overlay.findViewWithTag(ROW_TAG);
        if (tagged != null && tagged != overlay) {
            View row = lowestShort(overlay, actions, frame, tagged);
            if (row != null) return row;
        }
        return lowestShort(overlay, actions, frame, null);
    }

    private static View lowestShort(View overlay, ViewGroup actions, Rect frame, View tagged) {
        int rowWidth = Math.min(frame.width() / 2, (int) (ROW_MIN_DP * density(overlay.getContext())));
        View lowest = null, lowestWide = null;
        Rect best = null, bestWide = null;
        for (View view : tree(overlay, MENU_SEARCH_LIMIT)) {
            // Nor what holds the bar, like 591's strip behind it (#424).
            if (view == overlay || view == actions || within(view, actions) || within(actions, view)) continue;
            if (tagged != null && !within(view, tagged) && !within(tagged, view)) continue;
            if (view.getVisibility() != View.VISIBLE) continue;
            Rect box = bounds.apply(view);
            if (box.width() <= 0 || box.height() <= 0 || box.height() > frame.height() / 3) continue;
            if (box.top >= bounds.apply(actions).top) continue;
            if (best == null || box.bottom > best.bottom) {
                lowest = view;
                best = box;
            }
            if (box.width() >= rowWidth && (bestWide == null || box.bottom > bestWide.bottom)) {
                lowestWide = view;
                bestWide = box;
            }
        }
        return lowestWide != null ? lowestWide : lowest;
    }

    /**
     * The pressed message in the chat behind, found by the emoji row Messenger put against its edge: of everything in
     * the chat that takes a press, the one whose top sits closest to that row's bottom. 587's bubbles take their long
     * press through Litho and only say they take a tap, so a tap counts. Null when nothing is close enough, and then the
     * card goes a line under the emoji row instead.
     */
    static Rect bubble(View host, Rect panel, float density) {
        View message = pressed(host, null, panel, density);
        return message == null ? null : span(parts(message, host, null, density));
    }

    /**
     * Everything the pressed message is made of, in the order the chat draws it: the message, and with it whatever else
     * in its line of the chat lines up with it and sits right over or under it (#407). A reply is the quote of the
     * earlier message stacked on the reply's own bubble in a line as wide as the chat, which whole() won't grow into, so
     * the press found only the quote and the reply itself stayed blurred. Empty for no message.
     */
    static List<View> parts(View message, View host, View menu, float density) {
        List<View> parts = new ArrayList<>();
        if (message == null) return parts;
        View line = message.getParent() instanceof ViewGroup ? (View) message.getParent() : null;
        Rect chat = bounds.apply(host);
        Rect lineBox = line == null ? null : bounds.apply(line);
        if (line == null || line == host || line.getVisibility() != View.VISIBLE || (menu != null && within(line, menu))
            || ChatJump.isList(line.getClass()) || lineBox.isEmpty() || lineBox.height() > chat.height() * 3 / 4) {
            parts.add(message);
            return parts;
        }
        List<View> inLine = tree(line, CHAT_SEARCH_LIMIT);
        List<View> chosen = new ArrayList<>();
        chosen.add(message);
        Rect span = bounds.apply(message);
        int gap = (int) (PART_GAP_DP * density);
        for (boolean grew = true; grew; ) {
            grew = false;
            for (View view : inLine) {
                if (view == line || chosen.contains(view) || view.getVisibility() != View.VISIBLE) continue;
                if (overlapsChosen(view, chosen)) continue;
                Rect box = bounds.apply(view);
                if (box.isEmpty() || box.width() >= chat.width() * LINE_SHARE || box.height() > chat.height() * 3 / 4) continue;
                if (!view.isClickable() && !view.isLongClickable() && !looksLikeBubbleContent(view, chat)) continue;
                if (Math.min(box.right, span.right) <= Math.max(box.left, span.left)) continue;
                boolean under = box.top > span.top && box.top <= span.bottom + gap;
                boolean over = box.bottom < span.bottom && box.bottom >= span.top - gap;
                if (!under && !over) continue;
                chosen.add(view);
                span.union(box);
                grew = true;
            }
        }
        for (View view : inLine) {
            if (chosen.contains(view)) parts.add(view);
        }
        if (!parts.contains(message)) parts.add(0, message);
        return parts;
    }

    /** Whether a view is inside one already chosen, or holds one, so drawing both would draw it twice. */
    private static boolean overlapsChosen(View view, List<View> chosen) {
        for (View part : chosen) {
            if (within(view, part) || within(part, view)) return true;
        }
        return false;
    }

    /** Where the parts of a message take up the screen together. */
    static Rect span(List<View> parts) {
        Rect span = new Rect();
        for (View part : parts) span.union(bounds.apply(part));
        return span;
    }

    /**
     * The pressed message's own view, as bubble() finds it, leaving out the menu itself when it sits in the chat, and
     * grown to the whole message it's part of (see whole()). Messenger anchors the emoji row one of two ways, depending on
     * the account: on the message's top edge, or on the finger, which leaves the row's bottom edge partway down the
     * message (#278, #297, #313). Either way the row's bottom edge lies on the pressed message, so the biggest thing
     * there is it. Only with nothing there does it fall back to the one starting closest to the row's bottom edge, or for
     * a message too tall for that, like a video, the biggest one the row is laid across. On Messenger 590, Litho text,
     * link and forwarded bubbles often do not set View clickable/long-clickable flags while the small avatar or forward
     * icon beside them does (#407, #403, #364); when clickable views find nothing or only a small side icon, we also
     * check non-clickable content bubbles inside the chat and, as a last resort, a flattened RecyclerView row.
     */
    static View pressed(View host, View menu, Rect panel, float density) {
        route = "none";
        hint = null;
        if (host == null) return null;
        int reach = (int) (ANCHOR_DP * density);
        Rect chat = bounds.apply(host);
        int line = chat.width();
        int maxNonClickHeight = chat.height() * 3 / 4;
        List<View> views = tree(host, menu, CHAT_SEARCH_LIMIT);

        View underClick = null, acrossClick = null, closestBubbleClick = null, closestIconClick = null;
        Rect closestBubbleClickBox = null, closestIconClickBox = null;
        int underClickArea = 0, acrossClickArea = 0;
        int bestBubbleClickOff = Integer.MAX_VALUE, bestIconClickOff = Integer.MAX_VALUE;

        View underNon = null, acrossNon = null, closestNon = null;
        Rect closestNonBox = null;
        int underNonArea = 0, acrossNonArea = 0, bestNonOff = Integer.MAX_VALUE;

        for (View view : views) {
            if (view == host || view.getVisibility() != View.VISIBLE) continue;
            Rect box = bounds.apply(view);
            if (box.width() <= 0 || box.height() <= 0) continue;
            int area = area(box);
            int off = Math.abs(box.top - panel.bottom);
            boolean clickable = view.isLongClickable() || view.isClickable();
            if (clickable) {
                if (box.top <= panel.bottom && box.bottom > panel.bottom && box.width() < line * LINE_SHARE && area > underClickArea) {
                    underClickArea = area;
                    underClick = view;
                }
                if (off > reach) {
                    if (box.top < panel.bottom && box.bottom > panel.bottom && box.width() < line
                        && box.height() >= panel.height() * TALL_ROWS && area > acrossClickArea) {
                        acrossClickArea = area;
                        acrossClick = view;
                    }
                    continue;
                }
                if (isSmallIcon(box, density)) {
                    if (off < bestIconClickOff || (off == bestIconClickOff && closestIconClickBox != null && box.height() < closestIconClickBox.height())) {
                        bestIconClickOff = off;
                        closestIconClick = view;
                        closestIconClickBox = box;
                    }
                } else if (off < bestBubbleClickOff || (off == bestBubbleClickOff && closestBubbleClickBox != null && box.height() < closestBubbleClickBox.height())) {
                    bestBubbleClickOff = off;
                    closestBubbleClick = view;
                    closestBubbleClickBox = box;
                }
            } else {
                if (box.width() >= line * LINE_SHARE || box.height() > maxNonClickHeight) continue;
                if (!looksLikeBubbleContent(view, chat)) continue;
                if (box.top <= panel.bottom && box.bottom > panel.bottom && area > underNonArea) {
                    underNonArea = area;
                    underNon = view;
                }
                if (off > reach) {
                    if (box.top < panel.bottom && box.bottom > panel.bottom
                        && box.height() >= panel.height() * TALL_ROWS && area > acrossNonArea) {
                        acrossNonArea = area;
                        acrossNon = view;
                    }
                    continue;
                }
                if (off < bestNonOff || (off == bestNonOff && closestNonBox != null && betterClosest(box, closestNonBox, density))) {
                    bestNonOff = off;
                    closestNon = view;
                    closestNonBox = box;
                }
            }
        }

        // Tier 1: views directly under panel.bottom (clickable bubble wins; small clickable icon yields to larger non-clickable bubble).
        View found = null;
        if (underClick != null && (!isSmallIcon(bounds.apply(underClick), density) || underNon == null || underNonArea <= underClickArea)) {
            route = "under the row";
            found = underClick;
        } else if (underNon != null) {
            route = "non-clickable under the row";
            found = underNon;
        } else {
            // Tier 2: tall message spanning across panel.bottom (beats any smaller control inside its height).
            View closestClick = closestBubbleClick != null ? closestBubbleClick : closestIconClick;
            Rect closestClickBox = closestBubbleClick != null ? closestBubbleClickBox : closestIconClickBox;
            if (closestClick != null && acrossClick != null && spans(bounds.apply(acrossClick), closestClickBox)) {
                route = "across the row";
                found = acrossClick;
            } else if (acrossNon != null && (closestClick == null || spans(bounds.apply(acrossNon), closestClickBox))) {
                route = "non-clickable across the row";
                found = acrossNon;
            } else if (closestBubbleClick != null) {
                // Tier 3: closest within reach — real clickable bubble beats any clickable side icon even if icon is slightly closer.
                route = "next to the row";
                found = closestBubbleClick;
            } else if (closestNon != null && (closestIconClick == null || area(closestNonBox) > area(closestIconClickBox))) {
                route = "non-clickable next to the row";
                found = closestNon;
            } else if (closestIconClick != null) {
                route = "next to the row";
                found = closestIconClick;
            } else if (acrossClick != null) {
                route = "across the row";
                found = acrossClick;
            }
        }

        // Last resort: flattened RecyclerView LithoView row when nothing was found or only a non-text side icon (avatar/forward) matched.
        if (found == null || (isSmallIcon(bounds.apply(found), density) && !(found instanceof TextView))) {
            View row = flattenedRow(views, menu, panel, chat, reach);
            if (row != null) {
                route = "flattened row";
                // A message of a few letters is as small as an avatar, and is still the side the message is on (#424).
                hint = found == null ? null : bounds.apply(found);
                return row;
            }
        }
        return found == null ? null : whole(found, host, menu, chat);
    }

    private static int area(Rect box) {
        return Math.max(0, box.width()) * Math.max(0, box.height());
    }

    /** A tiny square control beside a bubble, like a sender avatar or forward icon (#403, #407). */
    static boolean isSmallIcon(Rect box, float density) {
        int cap = Math.round(SMALL_ICON_DP * density);
        return box.width() > 0 && box.height() > 0 && box.width() <= cap && box.height() <= cap;
    }

    /** On equal distance to the emoji row, prefer a real bubble over a small side icon, else the tighter view. */
    private static boolean betterClosest(Rect candidate, Rect current, float density) {
        boolean candidateIcon = isSmallIcon(candidate, density);
        boolean currentIcon = isSmallIcon(current, density);
        if (candidateIcon != currentIcon) return !candidateIcon;
        return candidate.height() < current.height();
    }

    /**
     * Whether a non-clickable view represents a single bubble/card rather than an empty spacer or transparent
     * multi-message layout column (#407).
     */
    private static boolean looksLikeBubbleContent(View view, Rect chat) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.length() > 0) return true;
        }
        if (view instanceof ImageView && ((ImageView) view).getDrawable() != null) return true;
        CharSequence description = view.getContentDescription();
        if (description != null && description.length() > 0) return true;
        if (view.getBackground() != null) return true;
        String name = view.getClass().getName();
        if (name.contains("Litho") || name.contains("ComponentHost")) {
            return !(view instanceof ViewGroup) || ((ViewGroup) view).getChildCount() == 0
                || bounds.apply(view).height() <= chat.height() / 2;
        }
        return false;
    }

    /**
     * Last-resort fallback for a Messenger 590 flattened LithoView row inside the chat's RecyclerView when no sub-line
     * bubble view exists (the text bubble is drawn directly onto the row). Only inspects direct children of the chat's
     * RecyclerView, so plain layout containers in non-list trees are never lifted.
     */
    private static View flattenedRow(List<View> views, View menu, Rect panel, Rect chat, int reach) {
        ViewGroup list = null;
        long bestArea = -1;
        for (View view : views) {
            if (!(view instanceof ViewGroup) || view == menu || view.getVisibility() != View.VISIBLE) continue;
            if (menu != null && within(view, menu)) continue;
            if (!ChatJump.isList(view.getClass())) continue;
            long a = area(bounds.apply(view));
            if (a > bestArea) {
                bestArea = a;
                list = (ViewGroup) view;
            }
        }
        if (list == null) return null;
        View best = null;
        int bestOff = Integer.MAX_VALUE;
        for (int i = 0; i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            if (row == menu || row.getVisibility() != View.VISIBLE || !looksLikeBubbleContent(row, chat)) continue;
            Rect box = bounds.apply(row);
            if (box.isEmpty() || box.height() > chat.height() * 3 / 4) continue;
            if (box.top <= panel.bottom && box.bottom > panel.bottom) return row;
            int off = Math.abs(box.top - panel.bottom);
            if (off <= reach && off < bestOff) {
                bestOff = off;
                best = row;
            }
        }
        return best;
    }

    private static boolean spans(Rect tall, Rect box) {
        return box.top >= tall.top && box.bottom <= tall.bottom;
    }

    /**
     * The whole message a pressed view is part of, like the album around one of its photos (#162): up through what holds
     * it while that's still narrower than a line of the chat and shorter than most of it.
     */
    static View whole(View found, View host, View menu, Rect chat) {
        View message = found;
        for (int depth = 0; depth < CLIMB_LIMIT && message.getParent() instanceof View; depth++) {
            View parent = (View) message.getParent();
            if (parent == host || (menu != null && within(menu, parent))) break;
            if (parent.getVisibility() != View.VISIBLE) break;
            Rect box = bounds.apply(parent);
            if (box.isEmpty() || box.width() >= chat.width() * LINE_SHARE || box.height() > chat.height() * 3 / 4) break;
            message = parent;
        }
        return message;
    }

    /** The words on one of Messenger's buttons, from the button itself or the one piece of text it holds. */
    static String label(View button) {
        CharSequence described = button.getContentDescription();
        if (described != null && described.toString().trim().length() > 0) return described.toString().trim();
        if (button instanceof TextView) {
            CharSequence text = ((TextView) button).getText();
            if (text != null && text.toString().trim().length() > 0) return text.toString().trim();
        }
        for (View view : tree(button, 16)) {
            if (!(view instanceof TextView)) continue;
            CharSequence text = ((TextView) view).getText();
            if (text != null && text.toString().trim().length() > 0) return text.toString().trim();
        }
        return null;
    }

    /** A copy of the button's own icon at the card's size, or null when it hasn't got one to copy. */
    static Drawable icon(View button, int size) {
        for (View view : tree(button, 16)) {
            if (!(view instanceof ImageView)) continue;
            Drawable drawable = ((ImageView) view).getDrawable();
            if (drawable == null || drawable.getConstantState() == null) continue;
            Drawable copy = drawable.getConstantState().newDrawable(button.getResources()).mutate();
            copy.setBounds(0, 0, size, size);
            return copy;
        }
        return null;
    }

    /** The menu's own frame, which is what the card is positioned in. */
    static FrameLayout frame(View overlay) {
        ViewGroup parent = overlay.getParent() instanceof ViewGroup ? (ViewGroup) overlay.getParent() : null;
        for (int depth = 0; parent != null && depth < 8; depth++) {
            if (parent instanceof FrameLayout && parent.getWidth() >= overlay.getWidth()) return (FrameLayout) parent;
            parent = parent.getParent() instanceof ViewGroup ? (ViewGroup) parent.getParent() : null;
        }
        return null;
    }

    /** Everything under a view, nearest first, up to a limit so a deep screen can't hold the press up. */
    private static List<View> tree(View root, int limit) {
        return tree(root, null, limit);
    }

    /** The same, leaving out one view and everything under it. */
    private static List<View> tree(View root, View skip, int limit) {
        List<View> found = new ArrayList<>();
        ArrayDeque<View> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty() && found.size() < limit) {
            View view = queue.poll();
            if (view == skip) continue;
            found.add(view);
            if (!(view instanceof ViewGroup)) continue;
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) queue.add(group.getChildAt(i));
        }
        return found;
    }

    private static boolean within(View view, View parent) {
        for (int depth = 0; view != null && depth < 16; depth++) {
            if (view == parent) return true;
            view = view.getParent() instanceof View ? (View) view.getParent() : null;
        }
        return false;
    }

    /**
     * Where a view sits once Messenger's slide on it is over: its place on screen without its own translation. The emoji
     * row waits under its place, invisible, for a few frames before sliding up, so where it is right now says nothing.
     */
    static Rect resting(View view) {
        Rect box = new Rect(bounds.apply(view));
        box.offset(-Math.round(view.getTranslationX()), -Math.round(view.getTranslationY()));
        return box;
    }

    /** Where a view is on screen. */
    static Rect on(View view) {
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        return new Rect(at[0], at[1], at[0] + view.getWidth(), at[1] + view.getHeight());
    }

    /** What reads on the card: Messenger's own near-black, and its near-white in the dark theme. */
    static int onSurface(boolean light) {
        return light ? 0xFF050505 : 0xFFE4E6EB;
    }

    private static float density(Context context) {
        if (context == null) return 1f;
        float density = context.getResources().getDisplayMetrics().density;
        return density <= 0 ? 1f : density;
    }

    /** Forgets every menu already carrying a card, for tests. */
    static void resetForTests() {
        dressed.clear();
        bounds = FloatingMenu::on;
        route = "none";
        refusal = "none";
        hint = null;
    }
}
