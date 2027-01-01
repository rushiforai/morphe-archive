package app.laftel.extension.clipboard;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.laftel.extension.player.CommentTimestamps;
import app.laftel.extension.player.PlayerOverlay;
import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Chevron;
import app.laftel.extension.shared.FloatingButton;
import app.laftel.extension.shared.RoundIcon;
import app.laftel.extension.shared.Utils;
import app.laftel.extension.shared.WindowTheme;
import app.laftel.extension.text.TextInsert;

/**
 * The floating window with the clipboard's titles and, as far as the app has loaded them, the user's
 * 시청 기록, 보고싶다 and 다 본 작품. It is there while a comment or 신작톡 input has focus. A tap on a title
 * puts it into the input; the bar on top moves the window and its bottom right corner resizes it.
 * Its ✕ closes it for good: a round button stays there instead, which opens it again.
 *
 * <p>On the player page it also holds the tools of the Comment timestamps patch
 * ({@link CommentTimestamps#docked}), so that there is one window for both. It can then be folded down to
 * these tools.
 */
final class ClipboardPanel {

    private static final String PREF_WINDOW = "clipboard.window_";
    private static final String PREF_BUTTON = "clipboard.button_";
    private static final String PREF_CLOSED = "clipboard.closed";
    private static final String PREF_FOLDED = "clipboard.folded";
    private static final String[] ORIENTATIONS = {"port", "side"};
    /** Top left corner as fractions of the layer, size in dp (the height without the time tools). */
    private static final String[] PLACE = {"_x", "_y", "_w", "_h"};

    private static final float DEFAULT_WIDTH = 300;
    private static final float DEFAULT_HEIGHT = 240;
    /** With the time tools on top, so that the whole window stays below a phone's player. */
    private static final float DEFAULT_HEIGHT_WITH_TOOLS = 200;
    private static final float MIN_WIDTH = 180;
    private static final float MIN_HEIGHT = 150;

    private static final long TICK_MS = 300;
    private static final long IDLE_TICK_MS = 1500;
    /** How often to look again for the time tools before the window opens without them. */
    private static final int TOOLS_TRIES = 6;
    private static final long TOOLS_RETRY_MS = 100;

    /** Accessibility labels the app gives the inputs of 신작톡: a post, a comment, a reply. */
    private static final List<String> INPUT_LABELS = Arrays.asList("게시글 본문", "댓글 입력", "답글 입력");
    /** Placeholders of the player page's comment input ("꿀팁! 특정 시점을 태그해보세요.(ex.14:21)"). */
    private static final List<String> INPUT_HINTS = Arrays.asList("댓글을 남겨보세요.", "답글을 남겨보세요.");
    private static final String INPUT_HINT_TIP = "시점을 태그";

    private static final String[] TABS = {null, WatchLists.HISTORY, WatchLists.WISH, WatchLists.FINISHED};
    private static final String[] TAB_NAMES = {"클립보드", "시청 기록", "보고싶다", "다 본 작품"};
    private static final String[] TAB_EMPTY = {
            "추가한 작품이 없습니다.\n작품 상세 화면 오른쪽 위, 공유 버튼 왼쪽의 버튼으로 추가하세요.",
            "아직 불러온 목록이 없습니다.\n보관함에서 시청 기록을 한 번 열면 여기에도 표시됩니다.",
            "아직 불러온 목록이 없습니다.\n보관함에서 보고싶다를 한 번 열면 여기에도 표시됩니다.",
            "아직 불러온 목록이 없습니다.\n보관함의 시청 기록에서 '다 본 작품'을 한 번 누르면 여기에도 표시됩니다.",
    };

    /** The tab chosen last, in any window. */
    private static int tab;

    private final ClipboardHost host;
    private final LinearLayout view;
    private final GradientDrawable background = new GradientDrawable();
    private final LinearLayout bar;
    private final TextView name;
    private final View fold;
    private final Chevron foldIcon;
    private final TextView close;
    /** The time tools, on the player page. */
    private final FrameLayout tools;
    private final HorizontalScrollView tabScroller;
    private final TextView[] chips = new TextView[TABS.length];
    private final ListView list;
    private final TextView empty;
    private final TextView status;
    private final View body;
    private final View bottom;
    private final Grip gripIcon;
    /** Stays when the window was closed. */
    private final FloatingButton button;
    private final ToolsIcon buttonIcon;
    private final Adapter adapter = new Adapter();
    private final Runnable tick = this::update;

    private WeakReference<EditText> input = new WeakReference<>(null);
    /** Looks for the time tools since the input got focus. */
    private int toolsTries;
    /** The colors in use, those of the page with the input. */
    private boolean dark = true;
    /** Whether the window is folded now: only possible with the time tools in it. */
    private boolean folded;
    private List<String> titles = Collections.emptyList();
    /** What the list was built for. */
    private String builtKey;
    private int geometry;
    private boolean dragging;

    ClipboardPanel(ClipboardHost host) {
        this.host = host;
        Context context = host.content.getContext();

        view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        background.setCornerRadius(host.dp(14));
        view.setBackground(background);
        view.setClipToOutline(true);
        // Touches between the rows stay here.
        view.setClickable(true);
        view.setVisibility(View.GONE);

        bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        name = label(context, "", 12);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setPadding(host.dp(14), 0, 0, 0);
        bar.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        foldIcon = new Chevron(context.getResources().getDisplayMetrics().density);
        fold = new View(context);
        fold.setOnClickListener(v -> guard("fold", () -> {
            put(PREF_FOLDED, !folded);
            update();
        }));
        bar.addView(fold, new LinearLayout.LayoutParams(host.dp(40), ViewGroup.LayoutParams.MATCH_PARENT));
        close = label(context, "✕", 14);
        close.setGravity(Gravity.CENTER);
        close.setContentDescription("창 닫기");
        close.setOnClickListener(v -> guard("close", this::close));
        bar.addView(close, new LinearLayout.LayoutParams(host.dp(44), ViewGroup.LayoutParams.MATCH_PARENT));
        bar.setOnTouchListener(new Drag(false));
        view.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, host.dp(36)));

        tools = new FrameLayout(context);
        view.addView(tools, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        list = new ListView(context);
        tabScroller = new HorizontalScrollView(context);
        tabScroller.setHorizontalScrollBarEnabled(false);
        tabScroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout tabs = new LinearLayout(context);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(host.dp(10), 0, host.dp(4), 0);
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            TextView chip = label(context, TAB_NAMES[i], 13);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(host.dp(11), 0, host.dp(11), 0);
            chip.setOnClickListener(v -> guard("tab", () -> {
                tab = index;
                showTitles();
                // After the change: the list would otherwise return to where the other tab was.
                list.setSelection(0);
            }));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, host.dp(32));
            params.rightMargin = host.dp(6);
            tabs.addView(chip, params);
            chips[i] = chip;
        }
        tabScroller.addView(tabs);
        view.addView(tabScroller, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout body = new FrameLayout(context);
        this.body = body;
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        list.setCacheColorHint(Color.TRANSPARENT);
        list.setOverScrollMode(View.OVER_SCROLL_NEVER);
        list.setAdapter(adapter);
        body.addView(list, match());
        empty = label(context, "", 13);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(host.dp(16), host.dp(4), host.dp(16), host.dp(4));
        body.addView(empty, match());
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        bodyParams.topMargin = host.dp(6);
        view.addView(body, bodyParams);

        LinearLayout bottom = new LinearLayout(context);
        this.bottom = bottom;
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        status = label(context, "", 11);
        status.setSingleLine(true);
        status.setEllipsize(TextUtils.TruncateAt.END);
        status.setPadding(host.dp(14), 0, 0, 0);
        bottom.addView(status, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        View grip = new View(context);
        gripIcon = new Grip(host.dp(1));
        grip.setBackground(gripIcon);
        grip.setContentDescription("창 크기 조절");
        grip.setOnTouchListener(new Drag(true));
        bottom.addView(grip, new LinearLayout.LayoutParams(host.dp(48), ViewGroup.LayoutParams.MATCH_PARENT));
        view.addView(bottom, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, host.dp(30)));

        if (Build.VERSION.SDK_INT >= 29) {
            // At the screen's edge, moving, resizing or scrolling the tabs must not be taken as the system's
            // back gesture. Only those parts: the system allows 200dp per edge.
            view.addOnLayoutChangeListener((v, left, top, right, end, oldLeft, oldTop, oldRight, oldEnd) -> {
                int width = right - left;
                int head = tabScroller.getVisibility() == View.VISIBLE ? tabScroller.getBottom()
                        : tools.getVisibility() == View.VISIBLE ? tools.getBottom() : bar.getBottom();
                Rect upper = new Rect(0, 0, width, head);
                v.setSystemGestureExclusionRects(folded ? Collections.singletonList(upper)
                        : Arrays.asList(upper, new Rect(0, bottom.getTop(), width, end - top)));
            });
        }
        host.layer.addView(view, new FrameLayout.LayoutParams(0, 0, Gravity.TOP | Gravity.LEFT));
        buttonIcon = new ToolsIcon(context.getResources().getDisplayMetrics().density);
        button = new FloatingButton(context, buttonIcon, "", "Title clipboard", new ButtonOwner());
        button.addTo(host.layer);
        showTools(null);
        showTheme();
    }

    static boolean resetWindow() {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        SharedPreferences.Editor editor = prefs.edit();
        for (String orientation : ORIENTATIONS) {
            for (String part : PLACE) editor.remove(PREF_WINDOW + orientation + part);
            FloatingButton.resetPlace(editor, PREF_BUTTON + orientation);
        }
        return editor.commit();
    }

    private static boolean is(String key) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs != null && prefs.getBoolean(key, false);
    }

    private static void put(String key, boolean value) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs != null) prefs.edit().putBoolean(key, value).apply();
    }

    /** The window itself instead of the round button, from the next time on. */
    static void reopen() {
        put(PREF_CLOSED, false);
    }

    // ---- state ----

    void schedule(long delay) {
        host.handler.removeCallbacks(tick);
        host.handler.postDelayed(tick, delay);
    }

    /** Shows, refreshes or hides the window. Runs on focus changes and, while an input has focus, on a tick. */
    void update() {
        host.handler.removeCallbacks(tick);
        try {
            View focused = host.root.isAttachedToWindow() ? host.root.findFocus() : null;
            if (!isTarget(focused) || !TitleClipboard.isOn()) {
                hide();
                return;
            }
            boolean windowShown = host.root.getWindowVisibility() == View.VISIBLE;
            schedule(windowShown ? TICK_MS : IDLE_TICK_MS);
            int[] rows = rows();
            int origin = host.origin()[1];
            if (!windowShown || host.isInPictureInPicture()
                    || PlayerOverlay.isCovered(host.root, focused, rows[0] + origin, rows[1] + origin)) {
                hide();
                return;
            }
            input = new WeakReference<>((EditText) focused);
            if (dragging || button.isDragging()) return;
            boolean darkPage = host.isDark((EditText) focused);
            if (darkPage != dark) {
                dark = darkPage;
                showTheme();
            }
            View timeTools = CommentTimestamps.docked(host.root);
            if (timeTools == null) {
                // They may only not have noticed the input yet: a folded window would open unfolded first.
                CommentTimestamps.refresh(host.root);
                timeTools = CommentTimestamps.docked(host.root);
                if (timeTools == null && view.getVisibility() != View.VISIBLE
                        && button.getVisibility() != View.VISIBLE && toolsTries < TOOLS_TRIES
                        && CommentTimestamps.mayDock(host.root, focused)) {
                    toolsTries++;
                    schedule(TOOLS_RETRY_MS);
                    return;
                }
            }
            if (timeTools != tools.getChildAt(0)) showTools(timeTools);
            if (is(PREF_CLOSED)) {
                view.setVisibility(View.GONE);
                button.place();
                host.toTop();
                if (button.getVisibility() != View.VISIBLE) {
                    button.setVisibility(View.VISIBLE);
                    Utils.logDebug("Title clipboard: window closed, button shown");
                }
                return;
            }
            button.setVisibility(View.GONE);
            boolean fold = timeTools != null && is(PREF_FOLDED);
            if (fold != folded) showFolded(fold);
            String key = tab + "#" + TitleClipboard.version() + "#" + WatchLists.version() + "#"
                    + TitleClipboard.isListsOn();
            if (!key.equals(builtKey)) {
                showTitles();
                builtKey = key;
            }
            place();
            host.toTop();
            if (view.getVisibility() != View.VISIBLE) {
                view.setVisibility(View.VISIBLE);
                Utils.logDebug("Title clipboard: window shown");
            }
        } catch (Throwable ex) {
            Utils.logException("Title clipboard: window update failure", ex);
            hide();
        }
    }

    private void hide() {
        dragging = false;
        toolsTries = 0;
        input = new WeakReference<>(null);
        if (view.getVisibility() == View.GONE && button.getVisibility() == View.GONE) return;
        view.setVisibility(View.GONE);
        button.setVisibility(View.GONE);
        Utils.logDebug("Title clipboard: window hidden");
    }

    /** Colors everything for {@link #dark}. */
    private void showTheme() {
        background.setColor(WindowTheme.panel(dark));
        background.setStroke(Math.max(1, host.dp(1)), WindowTheme.border(dark));
        name.setTextColor(WindowTheme.title(dark));
        foldIcon.setColor(WindowTheme.icon(dark));
        fold.setBackground(new RippleDrawable(ColorStateList.valueOf(WindowTheme.ripple(dark)), foldIcon,
                new ColorDrawable(Color.WHITE)));
        close.setTextColor(WindowTheme.icon(dark));
        close.setBackground(ripple(null));
        list.setDivider(new ColorDrawable(WindowTheme.divider(dark)));
        list.setDividerHeight(Math.max(1, host.dp(0.5f)));
        if (Build.VERSION.SDK_INT >= 29) {
            // Its own color follows the device's theme, not Laftel's.
            GradientDrawable thumb = new GradientDrawable();
            thumb.setColor(WindowTheme.faint(dark));
            thumb.setCornerRadius(host.dp(2));
            list.setVerticalScrollbarThumbDrawable(thumb);
        }
        empty.setTextColor(WindowTheme.hint(dark));
        status.setTextColor(WindowTheme.hint(dark));
        gripIcon.setColor(WindowTheme.title(dark));
        buttonIcon.setDark(dark);
        list.setAdapter(adapter); // New rows, in the new colors.
        builtKey = null; // And new tabs.
        Utils.logDebug("Title clipboard: " + (dark ? "dark" : "light") + " window");
    }

    private void close() {
        dragging = false;
        put(PREF_CLOSED, true);
        update();
    }

    /** Folded: only the bar and the time tools. */
    private void showFolded(boolean fold) {
        folded = fold;
        body.setVisibility(fold ? View.GONE : View.VISIBLE);
        bottom.setVisibility(fold ? View.GONE : View.VISIBLE);
        showFoldButton();
        showTitles();
        Utils.logDebug("Title clipboard: window " + (fold ? "folded" : "unfolded"));
    }

    private void showFoldButton() {
        foldIcon.setDown(folded);
        fold.setContentDescription(folded ? "작품명 클립보드 펼치기" : "작품명 클립보드 접기");
    }

    /** Takes the Comment timestamps tools in, or drops them (null). */
    private void showTools(View timeTools) {
        tools.removeAllViews();
        if (timeTools != null) {
            if (timeTools.getParent() instanceof ViewGroup) ((ViewGroup) timeTools.getParent()).removeView(timeTools);
            tools.addView(timeTools);
        }
        tools.setVisibility(timeTools == null ? View.GONE : View.VISIBLE);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) tools.getLayoutParams();
        params.bottomMargin = timeTools == null ? 0 : host.dp(6);
        String title = timeTools == null ? "작품명 클립보드" : "댓글 도구";
        name.setText("• • •   " + title);
        name.setContentDescription(title + " 창. 끌어서 옮기기");
        button.setContentDescription(title + " 열기");
        fold.setVisibility(timeTools == null ? View.GONE : View.VISIBLE);
        showFoldButton();
    }

    /** Height the time tools add to the window. */
    private int toolsHeight() {
        View timeTools = tools.getChildAt(0);
        return timeTools == null ? 0 : timeTools.getLayoutParams().height + host.dp(6);
    }

    /** The player page's comment and reply input, or one of 신작톡's inputs. */
    static boolean isTarget(View view) {
        if (!(view instanceof EditText)) return false;
        CharSequence label = view.getContentDescription();
        if (label != null && INPUT_LABELS.contains(label.toString().trim())) return true;
        CharSequence hint = ((EditText) view).getHint();
        if (hint == null) return false;
        String text = hint.toString().trim();
        return INPUT_HINTS.contains(text) || text.contains(INPUT_HINT_TIP);
    }

    // ---- titles ----

    private void showTitles() {
        boolean lists = TitleClipboard.isListsOn();
        if (!lists) tab = 0;
        tabScroller.setVisibility(lists && !folded ? View.VISIBLE : View.GONE);
        for (int i = 0; i < chips.length; i++) {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(i == tab ? 0xFF816BFF : WindowTheme.chip(dark));
            shape.setCornerRadius(host.dp(16));
            chips[i].setTextColor(i == tab ? Color.WHITE : WindowTheme.text(dark));
            chips[i].setBackground(ripple(shape));
            chips[i].setSelected(i == tab);
        }
        if (tab == 0) {
            titles = TitleClipboard.titles();
            status.setText(titles.isEmpty() ? "" : titles.size() + "개");
        } else {
            WatchLists.Titles loaded = WatchLists.get(TABS[tab]);
            titles = loaded.names;
            boolean more = loaded.hasMore();
            status.setText(titles.isEmpty() ? "" : more
                    ? titles.size() + "/" + loaded.count + "개 · 보관함에서 더 내리면 추가됩니다"
                    : titles.size() + "개");
        }
        empty.setText(titles.isEmpty() ? TAB_EMPTY[tab] : "");
        empty.setVisibility(titles.isEmpty() ? View.VISIBLE : View.GONE);
        list.setVisibility(titles.isEmpty() ? View.GONE : View.VISIBLE);
        adapter.notifyDataSetChanged();
    }

    private void insert(String title) {
        EditText target = input.get();
        if (target == null || !target.isFocused() || !target.isEnabled()) return;
        if (TextInsert.insert(target, title, "글자 수 제한 때문에 작품명을 넣지 못했습니다.")) {
            Utils.logDebug("Title clipboard: title added to the input (" + TAB_NAMES[tab] + ")");
        }
    }

    private void remove(String title) {
        if (!TitleClipboard.remove(title)) {
            Toast.makeText(view.getContext(), "저장하지 못했습니다.", Toast.LENGTH_SHORT).show();
        }
        showTitles();
    }

    /** One row per title; on the clipboard tab with a ✕ that takes it off. */
    private final class Adapter extends BaseAdapter {
        @Override
        public int getCount() {
            return titles.size();
        }

        @Override
        public String getItem(int position) {
            return titles.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View recycled, ViewGroup parent) {
            LinearLayout row = recycled instanceof LinearLayout ? (LinearLayout) recycled : newRow(parent.getContext());
            String title = titles.get(position);
            TextView name = (TextView) row.getChildAt(0);
            name.setText(title);
            name.setContentDescription(title + " 입력란에 넣기");
            name.setOnClickListener(v -> guard("insert", () -> insert(title)));
            View delete = row.getChildAt(1);
            delete.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
            delete.setContentDescription(title + " 클립보드에서 삭제");
            delete.setOnClickListener(v -> guard("remove", () -> remove(title)));
            return row;
        }

        private LinearLayout newRow(Context context) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            TextView name = label(context, "", 14);
            name.setTextColor(WindowTheme.text(dark));
            name.setMaxLines(2);
            name.setEllipsize(TextUtils.TruncateAt.END);
            name.setMinHeight(host.dp(44));
            name.setPadding(host.dp(14), host.dp(6), host.dp(10), host.dp(6));
            name.setBackground(ripple(null));
            row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView delete = label(context, "✕", 13);
            delete.setTextColor(WindowTheme.faint(dark));
            delete.setGravity(Gravity.CENTER);
            delete.setBackground(ripple(null));
            row.addView(delete, new LinearLayout.LayoutParams(host.dp(44), ViewGroup.LayoutParams.MATCH_PARENT));
            return row;
        }
    }

    // ---- views ----

    private static TextView label(Context context, String text, float size) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    private static FrameLayout.LayoutParams match() {
        return new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private RippleDrawable ripple(Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(WindowTheme.ripple(dark)), content,
                content == null ? new ColorDrawable(Color.WHITE) : null);
    }

    private static void guard(String action, Runnable runnable) {
        try {
            runnable.run();
        } catch (Throwable ex) {
            Utils.logException("Title clipboard: " + action + " failure", ex);
        }
    }

    // ---- place and size ----

    /** The keyboard slides and the input grows without a tick: follow them on the frame they are drawn. */
    void onPreDraw() {
        try {
            if (view.getVisibility() == View.VISIBLE) {
                if (!dragging && geometry() != geometry) place();
            } else if (button.getVisibility() == View.VISIBLE && geometry() != geometry) {
                geometry = geometry();
                button.place();
            }
        } catch (Throwable ex) {
            Utils.logException("Title clipboard: window pre-draw failure", ex);
        }
    }

    private int geometry() {
        int[] at = new int[2];
        EditText target = input.get();
        if (target != null && target.isAttachedToWindow()) target.getLocationInWindow(at);
        return Arrays.hashCode(new int[]{at[1], host.content.getWidth(), host.content.getHeight(), imeBottom()});
    }

    private String orientation() {
        return ORIENTATIONS[host.root.getWidth() > host.root.getHeight() ? 1 : 0];
    }

    private String key(int part) {
        return PREF_WINDOW + orientation() + PLACE[part];
    }

    private int foldedHeight() {
        return bar.getLayoutParams().height + toolsHeight();
    }

    /** At the saved place and size, or by default above the input (or the keyboard, below a post's text). */
    private void place() {
        geometry = geometry();
        int width = host.content.getWidth();
        int height = host.content.getHeight();
        if (width == 0 || height == 0) return; // Not laid out yet: the next frame places it.
        SharedPreferences prefs = PatchSettings.prefs();
        float[] saved = new float[PLACE.length];
        for (int i = 0; i < saved.length; i++) saved[i] = prefs == null ? -1f : prefs.getFloat(key(i), -1f);

        int[] rows = rows();
        int extra = toolsHeight();
        int least = host.dp(MIN_HEIGHT) + extra;
        int w = Math.min(width, host.dp(saved[2] > 0 ? saved[2] : DEFAULT_WIDTH));
        float defaultHeight = extra > 0 ? DEFAULT_HEIGHT_WITH_TOOLS : DEFAULT_HEIGHT;
        int h = Math.min(rows[1] - rows[0], host.dp(saved[3] > 0 ? saved[3] : defaultHeight) + extra);
        float x;
        float y;
        if (saved[0] >= 0 && saved[1] >= 0) {
            x = saved[0] * width;
            y = Math.max(rows[0], saved[1] * height);
            // Where the keyboard leaves less room: lower first, and only then further up.
            h = folded ? foldedHeight() : Math.min(h, Math.max(least, Math.round(rows[1] - y)));
        } else {
            int margin = host.dp(8);
            int limit = defaultBottom(rows, rows[0] + least + margin) - margin;
            h = Math.min(h, limit - rows[0]);
            x = width - w - margin;
            y = limit - h;
            // The bar stays where it is, under the finger that folded the window.
            if (folded) h = foldedHeight();
        }
        h = Math.min(h, rows[1] - rows[0]);
        apply(Math.max(0, Math.min(width - w, x)), Math.max(rows[0], Math.min(rows[1] - h, y)), w, h);
    }

    /**
     * Above an input at the bottom, else above the keyboard. With less room than down to {@code least}
     * also above the keyboard, over the input.
     */
    private int defaultBottom(int[] rows, int least) {
        EditText target = input.get();
        if (target == null || !target.isAttachedToWindow()) return rows[1];
        int[] at = new int[2];
        target.getLocationInWindow(at);
        int top = at[1] - host.origin()[1];
        if (top + target.getHeight() / 2 < (rows[0] + rows[1]) / 2) return rows[1];
        int bottom = Math.min(rows[1], top - host.dp(16));
        return bottom >= least ? bottom : rows[1];
    }

    private void apply(float x, float y, int w, int h) {
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
        if (params.width != w || params.height != h) {
            params.width = w;
            params.height = h;
            view.setLayoutParams(params);
        }
        view.setTranslationX(x);
        view.setTranslationY(y);
    }

    /** Layer rows the window may take, {top, bottom}: between the status bar and the keyboard. */
    private int[] rows() {
        int origin = host.origin()[1];
        WindowInsets insets = host.root.getRootWindowInsets();
        int top = Math.max(0, (insets == null ? 0 : insets.getSystemWindowInsetTop()) - origin);
        // Above the keyboard, and inside the layer when the window was resized for it.
        int bottom = Math.min(host.content.getHeight(), host.root.getHeight() - imeBottom() - origin);
        return new int[]{top, Math.max(top, bottom)};
    }

    private int imeBottom() {
        WindowInsets insets = host.root.getRootWindowInsets();
        if (insets == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) {
            return insets.getInsets(WindowInsets.Type.ime() | WindowInsets.Type.navigationBars()).bottom;
        }
        // API 24-29 (3.124.0): the system window inset includes the keyboard.
        return insets.getSystemWindowInsetBottom();
    }

    /** The size only after a resize: a window that is lower now (keyboard) keeps the size it was given. */
    private void save(boolean size) {
        SharedPreferences prefs = PatchSettings.prefs();
        int width = host.content.getWidth();
        int height = host.content.getHeight();
        if (prefs == null || width == 0 || height == 0) return;
        ViewGroup.LayoutParams params = view.getLayoutParams();
        float density = view.getResources().getDisplayMetrics().density;
        SharedPreferences.Editor editor = prefs.edit()
                .putFloat(key(0), view.getTranslationX() / width)
                .putFloat(key(1), view.getTranslationY() / height);
        if (size) editor.putFloat(key(2), params.width / density).putFloat(key(3), (params.height - toolsHeight()) / density);
        editor.apply();
        Utils.logDebug("Title clipboard: window at " + Math.round(view.getTranslationX()) + ","
                + Math.round(view.getTranslationY()) + " " + params.width + "x" + params.height);
    }

    /** Moves the window with its bar or resizes it with its corner; saved when the finger lets go. */
    private final class Drag implements View.OnTouchListener {
        private final boolean resize;
        private final int slop = ViewConfiguration.get(host.content.getContext()).getScaledTouchSlop();
        private int pointerId = -1;
        private float downX;
        private float downY;
        private float startX;
        private float startY;
        private int startWidth;
        private int startHeight;

        Drag(boolean resize) {
            this.resize = resize;
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            try {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        pointerId = event.getPointerId(0);
                        downX = event.getRawX();
                        downY = event.getRawY();
                        startX = view.getTranslationX();
                        startY = view.getTranslationY();
                        startWidth = view.getLayoutParams().width;
                        startHeight = view.getLayoutParams().height;
                        break;
                    case MotionEvent.ACTION_MOVE: {
                        // getRawX() is the first finger's: only while that is the one that started.
                        if (pointerId < 0 || event.getPointerId(0) != pointerId) break;
                        float dx = event.getRawX() - downX;
                        float dy = event.getRawY() - downY;
                        if (!dragging && Math.hypot(dx, dy) <= slop) break;
                        // Hidden meanwhile (the input lost its focus): nothing to drag.
                        if (view.getVisibility() != View.VISIBLE) break;
                        dragging = true;
                        drag(dx, dy);
                        break;
                    }
                    case MotionEvent.ACTION_POINTER_UP:
                        if (event.getPointerId(event.getActionIndex()) == pointerId) finish();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        finish();
                        break;
                    default:
                        break;
                }
            } catch (Throwable ex) {
                dragging = false;
                pointerId = -1;
                Utils.logException("Title clipboard: drag failure", ex);
            }
            return true;
        }

        private void drag(float dx, float dy) {
            int width = host.content.getWidth();
            int[] rows = rows();
            if (resize) {
                float maxWidth = width - startX;
                float maxHeight = rows[1] - startY;
                float w = Math.min(maxWidth, Math.max(host.dp(MIN_WIDTH), startWidth + dx));
                float h = Math.min(maxHeight, Math.max(host.dp(MIN_HEIGHT) + toolsHeight(), startHeight + dy));
                apply(startX, startY, Math.round(w), Math.round(h));
            } else {
                apply(Math.max(0, Math.min(width - startWidth, startX + dx)),
                        Math.max(rows[0], Math.min(rows[1] - startHeight, startY + dy)), startWidth, startHeight);
            }
        }

        private void finish() {
            pointerId = -1;
            if (!dragging) return;
            dragging = false;
            save(resize);
        }
    }

    /** By default where the window has its right edge: just above an input at the bottom, else above the keyboard. */
    private final class ButtonOwner implements FloatingButton.Owner {
        @Override
        public int[] room(int size) {
            int width = host.content.getWidth();
            if (width == 0 || host.content.getHeight() == 0) return null;
            int[] rows = rows();
            return new int[]{0, rows[0], Math.max(0, width - size), Math.max(rows[0], rows[1] - size)};
        }

        @Override
        public float[] defaultPlace(int[] room, int size) {
            int margin = host.dp(8);
            int limit = defaultBottom(rows(), room[1] + size + margin);
            return new float[]{room[2] - margin, limit - margin - size};
        }

        @Override
        public String placeKey() {
            return PREF_BUTTON + orientation();
        }

        @Override
        public void onTap() {
            put(PREF_CLOSED, false);
            update();
        }
    }

    /** A clipboard with lines of text. */
    private static final class ToolsIcon extends RoundIcon {
        private final RectF rect = new RectF();

        ToolsIcon(float density) {
            super(density);
        }

        @Override
        protected void drawGlyph(Canvas canvas, float cx, float cy) {
            float d = density;
            color(glyph());
            rect.set(cx - 8 * d, cy - 8 * d, cx + 8 * d, cy + 11 * d);
            canvas.drawRoundRect(rect, 2.5f * d, 2.5f * d, paint);
            rect.set(cx - 4 * d, cy - 11 * d, cx + 4 * d, cy - 5 * d);
            canvas.drawRoundRect(rect, 2 * d, 2 * d, paint);
            color(cutout());
            rect.set(cx - 3 * d, cy - 9 * d, cx + 3 * d, cy - 6.5f * d);
            canvas.drawRoundRect(rect, d, d, paint);
            for (int i = 0; i < 3; i++) {
                float y = cy + (-2 + 4 * i) * d;
                canvas.drawRect(cx - 5 * d, y, cx + (i == 2 ? 1 : 5) * d, y + 1.5f * d, paint);
            }
        }
    }

    /** Diagonal lines in the bottom right corner. */
    private static final class Grip extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int unit;

        Grip(int unit) {
            this.unit = Math.max(1, unit);
            paint.setStrokeWidth(1.5f * this.unit);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        void setColor(int color) {
            paint.setColor(color);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            float right = getBounds().right - 8 * unit;
            float bottom = getBounds().bottom - 8 * unit;
            for (int size = 4; size <= 12; size += 4) {
                canvas.drawLine(right - size * unit, bottom, right, bottom - size * unit, paint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
