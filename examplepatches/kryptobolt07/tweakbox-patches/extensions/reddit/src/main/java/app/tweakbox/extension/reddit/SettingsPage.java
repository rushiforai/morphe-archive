package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.animation.ValueAnimator;
import android.app.Activity;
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

    final Activity activity;
    private final FrameLayout root;
    private final ChatBackGuard back;
    private final String title;
    private final List<Runnable> onFinish = new ArrayList<>();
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
        Context context = activity;
        String title = context.getString(string(context, name));
        String summary = context.getString(string(context, name + "_summary"));
        return SettingsToggle.create(context, c -> SettingsToggle.label(c, title, summary),
                c -> ExtraFeatures.enabled(c, key), (c, value) -> ExtraFeatures.set(c, key, value));
    }

    /** Upper-case section titles, as in Reddit's settings. */
    void section(LinearLayout list, int name) {
        TextView label = text(activity, "Body.Small");
        label.setText(name);
        label.setAllCaps(true);
        label.setTextColor(color(activity, "rdt_ds_color_tone2"));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(label.getTypeface(), Typeface.BOLD);
        label.setPaddingRelative(dp(activity, 16), dp(activity, 20), dp(activity, 16), dp(activity, 8));
        list.addView(label, new LinearLayout.LayoutParams(-1, -2));
    }

    /** Reddit's settings row: an icon, one line and a chevron, opening a page of its own. */
    View navigation(String rowTitle, String icon, Content content) {
        return action(rowTitle, icon, () -> push(rowTitle, content));
    }

    View action(String rowTitle, String icon, Runnable action) {
        View view = RedditCompose.create(activity);
        if (Diagnostics.RECORDING) Diagnostics.delegated(view, "settings.action");
        kotlin.jvm.functions.Function2<Object, Integer, Object> leading = SettingsIcon.of(icon);
        kotlin.jvm.functions.Function0<Object> click = () -> {
            if (Diagnostics.RECORDING) Diagnostics.event("settings row action received");
            action.run();
            return RedditCompose.unit();
        };
        RedditCompose.content(view, (composer, flags) -> {
            RedditCompose.renderEntry(rowTitle, null, leading, click, composer);
            return RedditCompose.unit();
        });
        return view;
    }

    static boolean installed(Context context, String name) {
        return context.getResources().getIdentifier(name, "string", context.getPackageName()) != 0;
    }

    static int string(Context context, String suffix) {
        return ChatSearchUi.resource(context, "string", PREFIX + suffix);
    }
}
