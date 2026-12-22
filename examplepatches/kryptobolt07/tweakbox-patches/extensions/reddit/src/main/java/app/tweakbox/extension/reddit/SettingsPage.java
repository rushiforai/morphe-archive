package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * A page behind "Extra features" in Reddit's settings, laid out like Reddit's own settings screens: a top bar with
 * Back, upper-case section titles and Reddit's own rows. The first page lists one row per installed feature area
 * ({@link SettingsCategories}); each opens a page of its own on top, and Back returns one page at a time.
 */
final class SettingsPage {
    /** Adds a page's rows. */
    interface Content {
        void fill(SettingsPage page, LinearLayout list);
    }

    private static final int ENTER_MS = 200, EXIT_MS = 150;
    private static final String PREFIX = "tweakbox_reddit_settings_";
    /** Open pages, bottom first. */
    private static final List<WeakReference<SettingsPage>> OPEN = new ArrayList<>();
    /** The words search matches for each row, section title and the page a row opens. Main thread only. */
    private static final java.util.Map<View, String> WORDS = new java.util.WeakHashMap<>();
    private static final java.util.Map<View, Content> PAGES = new java.util.WeakHashMap<>();
    private static final java.util.Set<View> SECTIONS =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    final Activity activity;
    private final FrameLayout root;
    private final ChatBackGuard back;
    private final String title;
    private final List<Runnable> onFinish = new ArrayList<>();
    /** Redraw rows after a switch they may need changed. */
    private final List<Runnable> rows = new ArrayList<>();
    /** Runs when a page above this one closed. */
    private Runnable onReturn;
    private ChoiceSheet picker;
    private AlertDialog dialog;
    private boolean closing;

    private SettingsPage(Activity activity, String title, Content content) {
        this.title = title;
        this.activity = activity;
        back = new ChatBackGuard(activity, this::close);
        root = new FrameLayout(activity);
        // Reddit's settings use the page background, white or black. Canvas is the grey under feed cards.
        root.setBackgroundColor(color(activity, "rdt_ds_color_rpl_neutral_background"));
        root.setClickable(true);
        root.setTranslationZ(dp(activity, 16));

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(0, SignedOutEntry.statusBarHeight(activity), 0, 0);
        column.addView(topBar(), new LinearLayout.LayoutParams(-1, dp(activity, 56)));

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_MOVE) SoftKeyboard.hide(activity);
            return false;
        });
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, 0, 0, dp(activity, 32));
        content.fill(this, list);
        scroll.addView(list, new FrameLayout.LayoutParams(-1, -2));
        column.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        root.addView(column, new FrameLayout.LayoutParams(-1, -1));
    }

    /** Opens the first page, unless it is already open. */
    static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || top() != null) return;
        open(activity, activity.getString(string(activity, "title")), SettingsCategories::fillMain);
    }

    /** Opens a page on top of this one. */
    void push(String pageTitle, Content content) {
        if (!closing && top() == this) open(activity, pageTitle, content);
    }

    private static void open(Activity activity, String pageTitle, Content content) {
        ViewGroup parent = activity.findViewById(android.R.id.content);
        if (parent == null) return;
        SoftKeyboard.hide(activity);
        SettingsPage page = new SettingsPage(activity, pageTitle, content);
        OPEN.add(new WeakReference<>(page));
        parent.addView(page.root, new FrameLayout.LayoutParams(-1, -1));
        page.back.register(page.root);
        page.enter();
    }

    private static SettingsPage top() {
        for (int i = OPEN.size() - 1; i >= 0; i--) {
            SettingsPage page = OPEN.get(i).get();
            if (page != null && !page.closing && page.root.isAttachedToWindow()) return page;
        }
        return null;
    }

    /** Reddit's settings screen left, for example through the system's own Back on another layer. */
    static void dismiss() {
        for (int i = OPEN.size() - 1; i >= 0; i--) {
            SettingsPage page = OPEN.get(i).get();
            if (page != null) page.finish();
        }
        OPEN.clear();
    }

    /** Runs when the page goes away, to stop work the page started. */
    void onFinish(Runnable action) {
        onFinish.add(action);
    }

    void onReturn(Runnable action) {
        onReturn = action;
    }

    /** How much the page holds at a moment, so rows made after it can be let go together. */
    static final class Mark {
        private int rows, finish;
    }

    Mark mark() {
        Mark mark = new Mark();
        mark.rows = rows.size();
        mark.finish = onFinish.size();
        return mark;
    }

    /** Lets go of everything added between two marks; the later mark then starts where the first did. */
    void release(Mark from, Mark to) {
        List<Runnable> ended = onFinish.subList(from.finish, to.finish);
        for (Runnable action : new ArrayList<>(ended)) action.run();
        ended.clear();
        rows.subList(from.rows, to.rows).clear();
        to.rows = from.rows;
        to.finish = from.finish;
    }

    private void enter() {
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        root.setTranslationX(dp(activity, 48) * (rtl() ? -1 : 1));
        root.setAlpha(0f);
        root.animate().translationX(0f).alpha(1f).setDuration(ENTER_MS)
                .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f)).start();
    }

    private void close() {
        if (closing) return;
        closing = true;
        back.unregister();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            finish();
            return;
        }
        root.animate().translationX(dp(activity, 48) * (rtl() ? -1 : 1)).alpha(0f).setDuration(EXIT_MS)
                .setInterpolator(new PathInterpolator(0.3f, 0f, 0.8f, 0.15f)).withEndAction(this::finish).start();
    }

    private void finish() {
        if (picker != null) picker.dismiss();
        dismissDialog();
        rows.clear();
        closing = true;
        back.unregister();
        root.animate().cancel();
        for (Runnable action : onFinish) action.run();
        onFinish.clear();
        for (int i = OPEN.size() - 1; i >= 0; i--) {
            SettingsPage page = OPEN.get(i).get();
            if (page == null || page == this) OPEN.remove(i);
        }
        ViewGroup parent = (ViewGroup) root.getParent();
        if (parent != null) parent.removeView(root);
        SettingsPage below = top();
        if (below != null && below.onReturn != null) below.onReturn.run();
    }

    private boolean rtl() { return root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL; }

    private View topBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(dp(activity, 4), 0, dp(activity, 16), 0);
        ImageView arrow = new ImageView(activity);
        arrow.setImageResource(icon(activity, "icon_arrow_back_24"));
        arrow.setColorFilter(color(activity, "rdt_ds_color_tone1"));
        arrow.setScaleType(ImageView.ScaleType.CENTER);
        arrow.setBackgroundResource(attribute(activity, android.R.attr.selectableItemBackgroundBorderless));
        arrow.setContentDescription(activity.getString(string(activity, "back")));
        if (Diagnostics.RECORDING) Diagnostics.watch(arrow, "settings.back");
        arrow.setOnClickListener(v -> close());
        bar.addView(arrow, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
        TextView title = text(activity, "Body.H4");
        title.setText(this.title);
        title.setTextColor(color(activity, "rdt_ds_color_tone1"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(title.getTypeface(), Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1f);
        params.setMarginStart(dp(activity, 8));
        bar.addView(title, params);
        return bar;
    }

    View toggle(String name, String key) {
        return toggle(name, key, null);
    }

    /** @param changed runs after the stored value changes, for rows that depend on this switch */
    View toggle(String name, String key, java.util.function.Consumer<Boolean> changed) {
        Context context = activity;
        String title = context.getString(string(context, name));
        return toggle(name, title, key, SettingsNeed.of(context, key), changed);
    }

    /** A switch that shows as off, and asks before it turns on, while something in {@code needs} is off. */
    View toggle(String name, String title, String key, List<SettingsNeed> needs,
                java.util.function.Consumer<Boolean> changed) {
        String summary = activity.getString(string(activity, name + "_summary"));
        java.util.function.Consumer<Boolean> store = value -> {
            ExtraFeatures.set(activity, key, value);
            if (changed != null) changed.accept(ExtraFeatures.enabled(activity, key));
            redraw();
        };
        View view = SettingsToggle.create(activity, c -> SettingsToggle.label(c, title, summary),
                c -> ExtraFeatures.enabled(c, key) && SettingsNeed.met(needs), (c, value) -> {
                    if (value) ask(title, needs, () -> store.accept(true));
                    else store.accept(false);
                });
        rows.add(() -> SettingsToggle.refresh(view));
        return view;
    }

    /** Runs {@code then} at once when nothing is missing. Otherwise asks to turn on what is, and Cancel changes nothing. */
    void ask(String title, List<SettingsNeed> needs, Runnable then) {
        List<SettingsNeed> missing = SettingsNeed.missing(needs);
        if (missing.isEmpty()) {
            then.run();
            return;
        }
        confirm(activity.getString(string(activity, "tabs_enable_title"), title),
                activity.getString(string(activity, "needs_message"), title) + "\n" + SettingsNeed.lines(missing), () -> {
                    SettingsNeed.turnOnAll(missing);
                    then.run();
                    redraw();
                });
    }

    void confirm(String heading, String message, Runnable accept) {
        dismissDialog();
        SoftKeyboard.hide(activity);
        dialog = new AlertDialog.Builder(activity).setTitle(heading).setMessage(message)
                .setNegativeButton(ChatSearchUi.string(activity, "cancel"), null)
                .setPositiveButton(string(activity, "tabs_enable_confirm"), (d, which) -> {
                    if (!closing) accept.run();
                }).show();
        if (Diagnostics.RECORDING) Diagnostics.dialog(dialog);
    }

    private void dismissDialog() {
        if (dialog != null) dialog.dismiss();
        dialog = null;
    }

    private void redraw() {
        for (Runnable row : rows) row.run();
    }

    /** Upper-case section titles, as in Reddit's settings. */
    void section(LinearLayout list, int name) {
        section(list, activity.getString(name));
    }

    void section(LinearLayout list, CharSequence name) {
        TextView label = text(activity, "Body.Small");
        label.setText(name);
        SECTIONS.add(label);
        words(label, name.toString());
        label.setAllCaps(true);
        label.setTextColor(color(activity, "rdt_ds_color_tone2"));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(label.getTypeface(), Typeface.BOLD);
        label.setPaddingRelative(dp(activity, 16), dp(activity, 20), dp(activity, 16), dp(activity, 8));
        list.addView(label, new LinearLayout.LayoutParams(-1, -2));
    }

    /** Reddit's settings row: an icon, one line and a chevron, opening a page of its own. */
    View navigation(String rowTitle, String icon, Content content) {
        View view = action(rowTitle, icon, () -> push(rowTitle, content));
        PAGES.put(view, content);
        return view;
    }

    View action(String rowTitle, String icon, Runnable action) {
        View view = RedditCompose.create(activity);
        bindAction(view, rowTitle, null, icon, action);
        words(view, rowTitle);
        return view;
    }

    View choice(String title, String icon, String[] labels, java.util.function.IntSupplier read,
                java.util.function.IntConsumer write) {
        return choice(title, icon, labels, java.util.Collections.emptyList(), read, write);
    }

    /** A choice that reads Off, and asks before it opens, while something in {@code needs} is off. */
    View choice(String title, String icon, String[] labels, List<SettingsNeed> needs,
                java.util.function.IntSupplier read, java.util.function.IntConsumer write) {
        View view = RedditCompose.create(activity);
        class Choice implements Runnable {
            void bind() {
                bindAction(view, title, SettingsNeed.met(needs) ? labels[read.getAsInt()]
                        : activity.getString(string(activity, "list_mode_off")), icon, this);
            }

            @Override public void run() { ask(title, needs, this::open); }

            private void open() {
                if (picker != null && picker.isOpen()) return;
                picker = ChoiceSheet.show(activity, title, labels, read.getAsInt(), which -> {
                    write.accept(which);
                    bind();
                });
            }
        }
        Choice row = new Choice();
        row.bind();
        if (!needs.isEmpty()) rows.add(row::bind);
        words(view, title + " " + String.join(" ", labels));
        return view;
    }

    private void bindAction(View view, String rowTitle, String subtitle, String icon, Runnable action) {
        if (Diagnostics.RECORDING) Diagnostics.delegated(view, "settings.action");
        kotlin.jvm.functions.Function2<Object, Integer, Object> leading = SettingsIcon.of(icon);
        kotlin.jvm.functions.Function0<Object> click = () -> {
            if (Diagnostics.RECORDING) Diagnostics.event("settings row action received");
            action.run();
            return RedditCompose.unit();
        };
        RedditCompose.content(view, (composer, flags) -> {
            RedditCompose.renderEntry(rowTitle, subtitle, leading, click, composer);
            return RedditCompose.unit();
        });
    }

    /** Records what search matches for a row whose text Reddit's components draw. */
    static void words(View view, String text) {
        if (view != null && text != null) WORDS.put(view, text);
    }

    static boolean isSection(View view) { return SECTIONS.contains(view); }

    /** The page a row opens, so search can look inside it. */
    static Content opens(View view) { return PAGES.get(view); }

    static String title(View view) {
        String words = WORDS.get(view);
        return words == null ? "" : words;
    }

    /** Everything a row says: recorded words and plain text, its children's included. */
    static String searchText(View view) {
        StringBuilder out = new StringBuilder();
        collect(view, out);
        return out.toString();
    }

    private static void collect(View view, StringBuilder out) {
        String words = WORDS.get(view);
        if (words != null) out.append(words).append(' ');
        if (view instanceof TextView) out.append(((TextView) view).getText()).append(' ');
        CharSequence description = view.getContentDescription();
        if (description != null) out.append(description).append(' ');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), out);
        }
    }

    static boolean installed(Context context, String name) {
        return context.getResources().getIdentifier(name, "string", context.getPackageName()) != 0;
    }

    static int string(Context context, String suffix) {
        return ChatSearchUi.resource(context, "string", PREFIX + suffix);
    }
}
