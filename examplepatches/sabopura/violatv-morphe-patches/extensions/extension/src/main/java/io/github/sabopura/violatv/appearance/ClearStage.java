package io.github.sabopura.violatv.appearance;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.text.TextPaint;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.OnWindow;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;
import io.github.sabopura.violatv.playback.Tools;

/**
 * Feature interface.clear_stage, the centre of the Clear Stage layout (decided 2026-11-29): the player tools a viewer
 * reaches for most sit by the chat's message box, where the thumb rests, in the height the box already takes, so the
 * chat keeps its lines. Two pinned tools (Reload and Sleep timer at first) and a More button take the box's right
 * end; More opens the chosen tools and lets the viewer edit pins separately. A choice puts the tools in a row of their
 * own above the box instead. The buttons run the player's own features (see Tools) and show only while a player is on
 * the stream screen, the phone stands upright and the viewer isn't typing; then Twitch's bar is as it was. With the
 * switch off nothing is added, so the bar is Twitch's.
 */
public final class ClearStage {
    private static final int FEATURE = Features.INTERFACE_CLEAR_STAGE;
    static final String BAR = "bar";
    static final String ROW = "row";
    static final String NONE = "none";
    static final int ROW_MAX = 5;
    static final String CONTAINER = "chat_message_input_view_container";
    /**
     * The views of Twitch's bar Clear Stage reads: the box's place in the bar, the box itself, the text in it, and the
     * views that take the box's right end: Send and Cancel while typing, and channel points where Twitch puts them on
     * the right. The chat settings (shown signed out) stay right of the buttons.
     */
    static final String BOX_PLACE = "chat_message_input_container";
    static final String BOX = "input_container";
    static final String TEXT = "message_input";
    /** Twitch's hint in the box ("Send a message"), and the shorter one shown where the narrower box cuts it. */
    static final String HINT = "chat_input_hint";
    static final String[] TYPING = {"chat_message_send", "message_cancel_text", "right_side_community_points_button_container"};
    /** The visible gap between the box and a button, and between buttons (Nocturne: 6). */
    static final int GAP_DP = 6;
    static final int THUMB_DP = 48;
    static final int ROW_DP = 60;
    static final long CHECK_MILLIS = 500;

    private ClearStage() {
    }

    /**
     * Hook (ReplaceResult in the message bar's view, where it takes the bar's background from its layout): lays
     * Clear Stage's buttons by the bar once it is on screen, and hands [background] back as it was.
     */
    public static View inputRow(View background) {
        try {
            if (on() && background != null) background.post(() -> install(background));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return background;
    }

    /**
     * Runs once the bar is laid out, posted outside the hook's catch, so it catches its own. By then the screen may
     * have closed (the background left its window) or the background may have left the bar: neither takes the buttons.
     */
    static void install(View background) {
        try {
            ViewParent bar = background.getParent();
            if (bar instanceof ViewGroup && background.isAttachedToWindow()) install((ViewGroup) bar);
            else Trace.note(FEATURE, "the message bar's background is in no bar on screen");
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static void install(ViewGroup bar) {
        try {
            if (!on()) return;
            ViewParent container = bar.getParent();
            if (!(container instanceof FrameLayout) || ((View) container).getId() != StageColors.id(bar.getContext(), "id", CONTAINER)) {
                Trace.note(FEATURE, "the message bar sits in " + (container == null ? "nothing" : container.getClass().getName()));
                return;
            }
            FrameLayout holder = (FrameLayout) container;
            if (find(holder) != null) return;
            String place = place();
            Stage stage = new Stage(bar.getContext(), holder, bar, place);
            if (ROW.equals(place)) {
                if (!(holder.getParent() instanceof LinearLayout)) {
                    Trace.note(FEATURE, "no row above the message bar: it sits in " + holder.getParent());
                    return;
                }
                LinearLayout column = (LinearLayout) holder.getParent();
                column.addView(stage, column.indexOfChild(holder), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, stage.px(ROW_DP)));
            } else {
                holder.addView(stage, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, stage.px(THUMB_DP), Gravity.TOP | Gravity.START));
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The Stage laid by the bar in [holder] (in it, or just above it in a row), or null. */
    static Stage find(FrameLayout holder) {
        for (int i = 0; i < holder.getChildCount(); i++) {
            if (holder.getChildAt(i) instanceof Stage) return (Stage) holder.getChildAt(i);
        }
        if (holder.getParent() instanceof ViewGroup) {
            ViewGroup column = (ViewGroup) holder.getParent();
            for (int i = 0; i < column.getChildCount(); i++) {
                if (column.getChildAt(i) instanceof Stage) return (Stage) column.getChildAt(i);
            }
        }
        return null;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    static String place() {
        return Settings.choice(Features.CHOICE_INTERFACE_CLEAR_STAGE_PLACE);
    }

    /** The pinned tools (0 to 2, left first, skipping "none" and duplicates). */
    static List<String> pins() {
        List<String> pins = new ArrayList<>();
        String first = Settings.choice(Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN1);
        if (!NONE.equals(first)) pins.add(first);
        String second = Settings.choice(Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN2);
        if (!NONE.equals(second) && !pins.contains(second)) pins.add(second);
        return pins;
    }

    /**
     * Toggles [tool]'s pin in the message bar: tapping a pinned tool unpins it; tapping another adds it up to two,
     * or replaces the older pin once two are set. Saved as the feature's two choices.
     */
    static void pin(Context context, String tool) {
        List<String> pins = pins();
        if (pins.contains(tool)) {
            pins.remove(tool);
            Settings.choose(context, Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN1, pins.isEmpty() ? NONE : pins.get(0));
            Settings.choose(context, Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN2, NONE);
            return;
        }
        if (pins.isEmpty()) {
            Settings.choose(context, Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN1, tool);
            Settings.choose(context, Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN2, NONE);
        } else if (pins.size() == 1) {
            Settings.choose(context, Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN1, pins.get(0));
            Settings.choose(context, Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN2, tool);
        } else {
            Settings.choose(context, Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN1, pins.get(1));
            Settings.choose(context, Features.CHOICE_INTERFACE_CLEAR_STAGE_PIN2, tool);
        }
    }

    /**
     * The tools the bar or the row shows now: in the message bar, the pinned tools that can be used (up to [count]);
     * in a row above it, all available tools when they fit in [count] slots, otherwise [count] - 1 so the tools button
     * takes the last slot (QA 1.1.0, Q21-4).
     */
    static List<String> shown(boolean row, int count) {
        List<String> tools = new ArrayList<>();
        if (row) {
            for (String tool : Tools.ALL) {
                if (MenuVisibility.includes(tool) && Tools.available(tool)) tools.add(tool);
            }
            if (tools.size() > count) return new ArrayList<>(tools.subList(0, count - 1));
            return tools;
        }
        for (String tool : pins()) {
            if (tools.size() < count && Tools.available(tool)) tools.add(tool);
        }
        return tools;
    }

    /** Whether the tools sheet button is needed: always in the message bar or when tools overflow. */
    static boolean needsMore(boolean row, int shownCount) {
        if (!row) return true;
        int total = 0;
        for (String tool : Tools.ALL) {
            if (MenuVisibility.includes(tool) && Tools.available(tool)) total++;
        }
        return total == 0 || total > shownCount;
    }

    /** Whether any tool can be used now, so More has something to open. */
    static boolean anyTool() {
        for (String tool : Tools.ALL) {
            if (Tools.available(tool)) return true;
        }
        return false;
    }

    /**
     * The buttons, in the bar (laid over the message bar's right end, the box made narrower to make room) or in a row
     * above it. Before each frame it reads again whether it belongs on screen, which tools to show and where the box is,
     * and changes the bar only when something differs. The frame is always drawn: a frame not drawn leaves the window a
     * frame behind the video, which draws on by itself, and showed a dark band over the player (Q12-band).
     */
    static final class Stage extends LinearLayout {
        private final FrameLayout holder;
        private final ViewGroup bar;
        private final String place;
        private final StageColors colors;
        private final float density;
        private final StageButton more;
        private final ViewTreeObserver.OnPreDrawListener follow = () -> {
            follow();
            return true;
        };
        /** Reused for the pre-R keyboard visibility check so onPreDraw allocates nothing. */
        private final Rect visible = new Rect();
        /** The box's place's end margin before Clear Stage made room (-1 while it hasn't). */
        private int restMargin = -1;
        /** The box's own background before Clear Stage rounded it, while it is rounded, and the rounded one. */
        private Drawable restFace;
        private GradientDrawable rounded;
        /** Twitch's hint while the shorter one shows in its place (null while Twitch's shows). */
        private CharSequence restHint;
        /** The hint's room and what the box said when the hint was last fitted: it is measured again when either changes. */
        private int fittedRoom = -1;
        private String fittedHint;
        private List<String> drawn = new ArrayList<>();
        /** The tools to show as last read (null: none can be used now), and when they were read. */
        private List<String> tools;
        private long checked = -CHECK_MILLIS;
        /** Whether it has left the bar (it goes from its parent on the next turn of the main thread). */
        private boolean left;

        Stage(Context context, FrameLayout holder, ViewGroup bar, String place) {
            super(context);
            // Taken off the very window it was put on (QA 1.1.0, Q13b).
            OnWindow.preDraw(this, follow, error -> Guard.failed(FEATURE, error));
            this.holder = holder;
            this.bar = bar;
            this.place = place;
            density = context.getResources().getDisplayMetrics().density;
            colors = new StageColors(context);
            setOrientation(HORIZONTAL);
            setVisibility(GONE);
            if (ROW.equals(place)) {
                int side = px(16 - StageButton.INSET_DP), gap = px(GAP_DP - 2 * StageButton.INSET_DP);
                setPadding(side, px(4), side, 0);
                setDividerDrawable(spacer(gap));
                setShowDividers(SHOW_DIVIDER_MIDDLE);
            } else {
                setDividerDrawable(spacer(px(GAP_DP - 2 * StageButton.INSET_DP)));
                setShowDividers(SHOW_DIVIDER_MIDDLE);
            }
            more = new StageButton(context, ROW.equals(place) ? StageButton.TILE : StageButton.THUMB, colors);
            more.show(StageIcon.MORE, colors.text("Tools", "操作"), null, false, null);
            more.setContentDescription(colors.text("More player tools", "ほかのプレイヤーの操作"));
            more.setOnClickListener(this::openSheet);
            addView(more, button());
        }

        /** More opens the chosen tools. Read the buttons again when the sheet closes. */
        void openSheet(View tapped) {
            try {
                StageSheet.open(tapped.getContext(), this::refresh);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        /** A tool's tap: the tool runs, and the buttons show what it changed. */
        void tapTool(View tapped) {
            try {
                Tools.tap(((StageButton) tapped).tool(), tapped);
                refresh();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        int px(float dp) {
            return Math.round(dp * density);
        }

        private static GradientDrawable spacer(int width) {
            GradientDrawable space = new GradientDrawable();
            space.setSize(width, 1);
            space.setColor(0);
            return space;
        }

        private LayoutParams button() {
            return ROW.equals(place) ? new LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1)
                    : new LayoutParams(px(THUMB_DP), px(THUMB_DP));
        }

        /** Reads the buttons again now (after the sheet changed the pins or a tool's state). */
        void refresh() {
            checked = -CHECK_MILLIS;
            follow();
            invalidate();
        }

        /**
         * Before each frame. A change that lays the bar out again (the buttons come or change, the box's end moves) is
         * laid out for the next frame: in this one the buttons stay clear, so they never show over the box's old end,
         * and they show from the next one, in place.
         */
        void follow() {
            try {
                if (!on() || !place.equals(place())) {
                    // Switched off: Twitch's bar as it was. The place changed in the settings: the buttons move there.
                    leave(on());
                    return;
                }
                // Which tools can be used, and what they are set to, is read twice a second (and after a tap); whether
                // the buttons belong on screen and where the box is, before every frame.
                long now = SystemClock.uptimeMillis();
                boolean fresh = now - checked >= CHECK_MILLIS;
                if (fresh) {
                    checked = now;
                    tools = anyTool() ? shown(ROW.equals(place), ROW.equals(place) ? ROW_MAX : 2) : null;
                }
                boolean wanted = tools != null && upright() && !typing() && Tools.playerOnScreen();
                if (wanted) {
                    boolean changed = false;
                    if (fresh || !tools.equals(drawn)) changed = draw(tools);
                    if (getVisibility() != VISIBLE) {
                        setVisibility(VISIBLE);
                        changed = true;
                    }
                    if (BAR.equals(place)) changed |= sit();
                    float alpha = changed ? 0f : 1f;
                    if (getAlpha() != alpha) setAlpha(alpha);
                } else {
                    if (getVisibility() != GONE) setVisibility(GONE);
                    giveBack();
                }
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
                leave(false);
            }
        }

        /** Shows [tools] and, when needed, the tools button; true when the buttons or what they show changed. */
        private boolean draw(List<String> tools) {
            boolean changed = false;
            if (!tools.equals(drawn)) {
                while (getChildCount() > 1) removeViewAt(0);
                for (int i = 0; i < tools.size(); i++) {
                    StageButton button = new StageButton(getContext(), ROW.equals(place) ? StageButton.TILE : StageButton.THUMB, colors);
                    button.setOnClickListener(this::tapTool);
                    addView(button, i, button());
                }
                drawn = new ArrayList<>(tools);
                changed = true;
            }
            int moreVisibility = needsMore(ROW.equals(place), tools.size()) ? VISIBLE : GONE;
            if (more.getVisibility() != moreVisibility) {
                more.setVisibility(moreVisibility);
                changed = true;
            }
            for (int i = 0; i < tools.size(); i++) {
                String tool = tools.get(i);
                ((StageButton) getChildAt(i)).show(tool, Tools.title(tool), Tools.state(tool), Tools.active(tool), null);
            }
            return changed;
        }

        /** Whether the phone stands upright: lying down, the chat beside the video is too narrow for the buttons. */
        private boolean upright() {
            return getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE;
        }

        /**
         * Whether the viewer is typing: the soft keyboard is up, the box holds draft text, or Twitch shows the buttons
         * it shows while typing. Focus alone does not count: Android keeps focus on the box after the keyboard closes,
         * which left Clear Stage's buttons gone until the stream closed (QA 1.1.0, Q19-1).
         */
        private boolean typing() {
            View text = bar.findViewById(StageColors.id(getContext(), "id", TEXT));
            if (text instanceof TextView && ((TextView) text).length() > 0) return true;
            for (String name : TYPING) {
                View shown = bar.findViewById(StageColors.id(getContext(), "id", name));
                if (shown != null && shown.getVisibility() == VISIBLE) return true;
            }
            return imeVisible(bar, Build.VERSION.SDK_INT, visible);
        }

        /** Whether the soft keyboard is shown over [bar]'s window, using the calls Android [sdk] has. */
        static boolean imeVisible(View bar, int sdk, Rect visible) {
            if (sdk >= Build.VERSION_CODES.R) {
                WindowInsets insets = bar.getRootWindowInsets();
                return insets != null && imeShown(insets);
            }
            View root = bar.getRootView();
            if (root == null || root.getHeight() <= 0) return false;
            visible.setEmpty();
            root.getWindowVisibleDisplayFrame(visible);
            return visible.bottom > 0 && root.getHeight() - visible.bottom > root.getHeight() / 6;
        }

        @TargetApi(Build.VERSION_CODES.R)
        private static boolean imeShown(WindowInsets insets) {
            return insets.isVisible(WindowInsets.Type.ime());
        }

        /**
         * Makes room at the box's end for the buttons and lays them there, centred on the box, the last face's edge
         * where the box ended. True when anything moved.
         */
        private boolean sit() {
            View place = bar.findViewById(StageColors.id(getContext(), "id", BOX_PLACE));
            View box = bar.findViewById(StageColors.id(getContext(), "id", BOX));
            if (place == null || box == null || !(place.getLayoutParams() instanceof MarginLayoutParams)) return false;
            boolean changed = false;
            int width = getChildCount() * px(THUMB_DP) + (getChildCount() - 1) * px(GAP_DP - 2 * StageButton.INSET_DP);
            int room = width + px(GAP_DP - StageButton.INSET_DP) - px(StageButton.INSET_DP);
            MarginLayoutParams margins = (MarginLayoutParams) place.getLayoutParams();
            if (restMargin < 0) restMargin = margins.getMarginEnd();
            if (margins.getMarginEnd() != restMargin + room) {
                margins.setMarginEnd(restMargin + room);
                place.setLayoutParams(margins);
                changed = true;
            }
            // A new background needs no new layout, so the frame is drawn with it.
            round(box);
            int[] at = new int[2];
            int[] base = new int[2];
            box.getLocationInWindow(at);
            holder.getLocationInWindow(base);
            float x = at[0] - base[0] + box.getWidth() + px(GAP_DP - StageButton.INSET_DP);
            float y = at[1] - base[1] + (box.getHeight() - getHeight()) / 2f;
            if (getTranslationX() != x || getTranslationY() != y) {
                setTranslationX(x);
                setTranslationY(y);
            }
            // Read once the box has its new width (a frame with a new margin is laid out before it is drawn).
            if (!changed) fitHint(bar.findViewById(StageColors.id(getContext(), "id", TEXT)));
            return changed;
        }

        /**
         * Where the narrower box cuts Twitch's hint ("Send a messag", with no ellipsis: Q3-6), the box says a shorter
         * one (see [shorter]); the hint Twitch sets for a chat mode (emote only, slow) is left as it is. Measured again
         * only when the box's room or its hint changed: a wider box (the phone unfolded) gets Twitch's whole hint back.
         */
        private void fitHint(View found) {
            if (!(found instanceof TextView)) return;
            TextView text = (TextView) found;
            String hint = String.valueOf(text.getHint());
            int room = text.getWidth() - text.getTotalPaddingLeft() - text.getTotalPaddingRight();
            if (room == fittedRoom && hint.equals(fittedHint)) return;
            // The room changed while the shorter hint shows: Twitch's is fitted again from the start. A hint Twitch set
            // meanwhile is its own, and what was put aside is not given back over it.
            if (restHint != null && hint.equals(fittedHint)) text.setHint(restHint);
            CharSequence twitchs = text.getHint();
            hint = String.valueOf(twitchs);
            restHint = null;
            fittedRoom = room;
            fittedHint = hint;
            int id = StageColors.id(getContext(), "string", HINT);
            if (id == 0 || room <= 0 || !hint.equals(getContext().getString(id))) return;
            TextPaint paint = text.getPaint();
            if (paint.measureText(hint) <= room) return;
            restHint = twitchs;
            fittedHint = shorter(hint, paint, room);
            text.setHint(fittedHint);
        }

        /**
         * A hint that fits [room]: "Message" in English and "メッセージ" in Japanese where it fits, else [hint] cut with an
         * ellipsis (in every other language too: the box speaks Twitch's language).
         */
        static String shorter(String hint, TextPaint paint, float room) {
            String language = Locale.getDefault().getLanguage();
            String word = "ja".equals(language) ? "メッセージ" : "en".equals(language) ? "Message" : null;
            if (word != null && paint.measureText(word) <= room) return word;
            for (int end = hint.length() - 1; end > 0; end--) {
                String cut = hint.substring(0, end).trim() + "…";
                if (paint.measureText(cut) <= room) return cut;
            }
            return "…";
        }

        /**
         * Nocturne rounds the box as it rounds the buttons, in the box's own colour; Twitch's look keeps its corners
         * on the box. The box's own background comes back as soon as the buttons go (the viewer typing, too).
         */
        private void round(View box) {
            Drawable now = box.getBackground();
            // Twitch sets the box's background again as its state changes: the latest one is the one to give back.
            if (!Nocturne.on() || now == null || now == rounded) return;
            if (rounded == null) {
                float density = getResources().getDisplayMetrics().density;
                rounded = PlayerStyle.face(colors.face, StageColors.mix(colors.face, colors.text, .16f), 24 * density, density);
            }
            restFace = now;
            box.setBackground(rounded);
        }

        /** Gives the box its room, its corners and Twitch's hint back. */
        private void giveBack() {
            View place = bar.findViewById(StageColors.id(getContext(), "id", BOX_PLACE));
            if (restMargin >= 0 && place != null && place.getLayoutParams() instanceof MarginLayoutParams) {
                MarginLayoutParams margins = (MarginLayoutParams) place.getLayoutParams();
                if (margins.getMarginEnd() != restMargin) {
                    margins.setMarginEnd(restMargin);
                    place.setLayoutParams(margins);
                }
            }
            View box = bar.findViewById(StageColors.id(getContext(), "id", BOX));
            if (restFace != null && box != null && box.getBackground() == rounded) box.setBackground(restFace);
            restFace = null;
            View text = bar.findViewById(StageColors.id(getContext(), "id", TEXT));
            if (restHint != null && text instanceof TextView && String.valueOf(((TextView) text).getHint()).equals(fittedHint)) {
                ((TextView) text).setHint(restHint);
            }
            restHint = null;
            fittedRoom = -1;
            fittedHint = null;
        }

        /**
         * Takes the buttons away and gives Twitch's bar back as it was (switched off, or after a failure), and with
         * [again] lays them anew by the bar (the place changed in the settings).
         */
        private void leave(boolean again) {
            if (left) return;
            left = true;
            try {
                giveBack();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
            setVisibility(GONE);
            if (!(getParent() instanceof ViewGroup)) return;
            post(again ? this::moveFrom : this::goFrom);
        }

        /** Leaves its parent, and Twitch's bar is as it was. */
        void goFrom() {
            try {
                ((ViewGroup) getParent()).removeView(this);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        /** Leaves its parent and is laid anew by the bar, where the settings now place it. */
        void moveFrom() {
            goFrom();
            install(bar);
        }
    }
}
