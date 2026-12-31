package app.ayufa.extension.twitch;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Default built-in behavior for Twitch live chat:
 * 1. Captures parsed IRC ROOMSTATE events (@r9k=1;slow=...;followers-only=...;subs-only=1;emote-only=1)
 *    so non-blocking room modes like "重複コメント禁止" (Unique Chat) and "スローモード" (Slow Mode)
 *    are always shown right above the chat input when opening a live stream, then after 4 seconds
 *    smoothly fade out while sliding down behind the chat input bar.
 * 2. Also tucks Twitch's own non-blocking native chat restriction strip after 4 seconds.
 * 3. Collapses the empty chat_header_container and pinned_chat_and_highlight_container bands when they have no content.
 */
@SuppressWarnings("unused")
public final class TwitchChatRoomState {
    private static final String OVERLAY_TAG = "ayufa_room_state_strip";
    private static final long SHOW_DURATION_MS = 12000L;
    private static final long AFTER_DETAIL_CLOSE_MS = 4000L;
    private static final long SLIDE_DURATION_MS = 800L;
    private static final long FRESH_ROOMSTATE_WINDOW_MS = 1800L;

    // Chat-like palette for the room-state strip and its detail dialog.
    private static final int STRIP_BG = 0xFF18181B;
    private static final int STRIP_STROKE = 0x26FFFFFF;
    private static final int DIALOG_BG = 0xFF18181B;
    private static final int TEXT_PRIMARY = 0xFFF4F4F5;
    private static final int TEXT_SECONDARY = 0xFFADADB8;
    private static final int ACCENT_PURPLE = 0xFF9146FF;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<View, NativeBannerController> CONTROLLERS = new WeakHashMap<View, NativeBannerController>();
    private static final List<WeakReference<RootWatcher>> ACTIVE_WATCHERS = new ArrayList<WeakReference<RootWatcher>>();
    private static final ThreadLocal<Object> PENDING_RESTRICTION_HOST = new ThreadLocal<Object>();

    // Latest parsed IRC ROOMSTATE tags for the active live channel.
    private static final Object STATE_LOCK = new Object();
    private static String currentRoomId = "";
    private static final Map<String, String> currentTags = new HashMap<String, String>();
    private static String currentSummary = "";
    private static long stateVersion = 0L;
    private static long lastRoomStateElapsedMs = 0L;
    private static WeakReference<Object> lastProcessedComponents = new WeakReference<Object>(null);

    // Cached reflection fields for IrcEventComponents.
    private static volatile Class<?> cachedComponentsClass;
    private static volatile Field cachedTagsField;
    private static volatile Field[] cachedStringFields;

    private TwitchChatRoomState() {
    }

    /** Called when a player attaches so a freshly opened stream re-displays the room-state strip. */
    public static void onStreamOpened() {
        synchronized (STATE_LOCK) {
            if (SystemClock.elapsedRealtime() - lastRoomStateElapsedMs > FRESH_ROOMSTATE_WINDOW_MS) {
                currentTags.clear();
                currentSummary = "";
            }
            stateVersion++;
        }
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                synchronized (CONTROLLERS) {
                    for (NativeBannerController c : CONTROLLERS.values()) {
                        if (c != null) c.resetForNewStream();
                    }
                }
                notifyWatchers();
            }
        });
    }

    /**
     * Bytecode hook: called at the start of IrcEventComponents.<init>(Map, ...).
     * Initial ROOMSTATE messages on channel join always carry both "r9k" and "slow" tags
     * (which no PRIVMSG/USERNOTICE/CLEARCHAT ever carries in Twitch IRC v3).
     */
    @SuppressWarnings("unchecked")
    public static void onIrcTags(Map<?, ?> rawTags) {
        if (rawTags == null || rawTags.isEmpty()) return;
        try {
            if (rawTags.containsKey("r9k") && rawTags.containsKey("slow")) {
                applyRoomStateTags((Map<String, ?>) rawTags, true);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Bytecode hook: called with a constructed IrcEventComponents instance.
     * Handles both initial ROOMSTATE and partial mid-stream ROOMSTATE updates (where command == "ROOMSTATE").
     */
    @SuppressWarnings("unchecked")
    public static void onIrcComponents(Object components) {
        if (components == null) return;
        try {
            if (lastProcessedComponents.get() == components) return;
            ensureComponentsReflection(components.getClass());
            Field[] strFields = cachedStringFields;
            Field mapField = cachedTagsField;
            if (strFields == null || mapField == null) return;

            boolean isRoomState = false;
            for (int i = 0; i < strFields.length; i++) {
                Object val = strFields[i].get(components);
                if ("ROOMSTATE".equals(val)) {
                    isRoomState = true;
                    break;
                }
            }
            if (!isRoomState) return;

            lastProcessedComponents = new WeakReference<Object>(components);
            Object mapObj = mapField.get(components);
            if (mapObj instanceof Map<?, ?>) {
                Map<String, ?> tags = (Map<String, ?>) mapObj;
                boolean isFull = tags.containsKey("r9k") && tags.containsKey("slow");
                applyRoomStateTags(tags, isFull);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void ensureComponentsReflection(Class<?> cls) {
        if (cachedComponentsClass == cls && cachedTagsField != null && cachedStringFields != null) {
            return;
        }
        Field mapF = null;
        List<Field> strings = new ArrayList<Field>(4);
        for (Field f : cls.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            if (Map.class.isAssignableFrom(f.getType()) && mapF == null) {
                mapF = f;
            } else if (f.getType() == String.class) {
                strings.add(f);
            }
        }
        cachedTagsField = mapF;
        cachedStringFields = strings.toArray(new Field[0]);
        cachedComponentsClass = cls;
    }

    private static void applyRoomStateTags(Map<String, ?> tags, boolean isFullRoomState) {
        if (tags == null || tags.isEmpty()) return;
        Map<String, String> clean = new HashMap<String, String>(tags.size());
        for (Map.Entry<String, ?> e : tags.entrySet()) {
            if (e.getKey() != null && e.getValue() != null) {
                clean.put(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
            }
        }
        if (clean.isEmpty()) return;

        String roomId = clean.get("room-id");
        if (roomId == null) roomId = "";
        if (!roomId.isEmpty()) {
            try {
                SevenTvEmotes.setChannel(roomId);
            } catch (Throwable ignored) {
            }
        }

        synchronized (STATE_LOCK) {
            boolean roomChanged = !roomId.isEmpty() && !roomId.equals(currentRoomId);
            if (roomChanged || isFullRoomState) {
                if (!roomId.isEmpty()) currentRoomId = roomId;
                currentTags.clear();
            }
            currentTags.putAll(clean);
            String newSummary = buildRoomStateSummary(currentTags);
            lastRoomStateElapsedMs = SystemClock.elapsedRealtime();
            if (roomChanged || isFullRoomState || !newSummary.equals(currentSummary)) {
                currentSummary = newSummary;
                stateVersion++;
            }
        }

        MAIN.post(new Runnable() {
            @Override
            public void run() {
                notifyWatchers();
            }
        });
    }

    private static String buildRoomStateSummary(Map<String, String> tags) {
        boolean ja = "ja".equals(TwitchI18n.resolveLanguage());
        List<String> parts = new ArrayList<String>(4);

        if ("1".equals(tags.get("r9k"))) {
            parts.add(ja ? "重複コメント禁止" : "Unique-Chat Mode");
        }
        if ("1".equals(tags.get("emote-only"))) {
            parts.add(ja ? "エモート限定チャット" : "Emote-Only Chat");
        }
        if ("1".equals(tags.get("subs-only"))) {
            parts.add(ja ? "サブスクライバー限定チャット" : "Subscribers-Only Chat");
        }
        String followers = tags.get("followers-only");
        if (followers != null) {
            try {
                int mins = Integer.parseInt(followers);
                if (mins >= 0) {
                    if (mins == 0) {
                        parts.add(ja ? "フォロワー限定チャット" : "Followers-Only Chat");
                    } else {
                        parts.add(ja ? ("フォロワー限定 (" + formatMinutesJa(mins) + ")")
                                : ("Followers-Only (" + mins + "m)"));
                    }
                }
            } catch (NumberFormatException ignored) {
            }
        }
        String slow = tags.get("slow");
        if (slow != null) {
            try {
                int secs = Integer.parseInt(slow);
                if (secs > 0) {
                    parts.add(ja ? ("スローモード (" + secs + "秒)") : ("Slow Mode (" + secs + "s)"));
                }
            } catch (NumberFormatException ignored) {
            }
        }

        if (parts.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) sb.append("  ·  ");
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    private static String formatMinutesJa(int mins) {
        if (mins >= 60 * 24 * 30) return (mins / (60 * 24 * 30)) + "か月";
        if (mins >= 60 * 24) return (mins / (60 * 24)) + "日";
        if (mins >= 60) return (mins / 60) + "時間";
        return mins + "分";
    }

    private static String formatMinutesEn(int mins) {
        if (mins >= 60 * 24 * 30) return (mins / (60 * 24 * 30)) + " months";
        if (mins >= 60 * 24) return (mins / (60 * 24)) + " days";
        if (mins >= 60) return (mins / 60) + " hours";
        return mins + " minutes";
    }

    private static final class RestrictionDetail {
        final String title;
        final String description;

        RestrictionDetail(String title, String description) {
            this.title = title;
            this.description = description;
        }
    }

    private static List<RestrictionDetail> buildRoomStateDetails(Map<String, String> tags) {
        boolean ja = "ja".equals(TwitchI18n.resolveLanguage());
        List<RestrictionDetail> list = new ArrayList<RestrictionDetail>(4);
        if (tags == null || tags.isEmpty()) return list;

        if ("1".equals(tags.get("r9k"))) {
            list.add(new RestrictionDetail(
                    ja ? "重複コメント禁止" : "Unique-Chat Mode",
                    ja ? "同じ内容のコメントを短時間に連続して送信できません。"
                            : "The same message cannot be sent repeatedly in a short period."
            ));
        }
        if ("1".equals(tags.get("emote-only"))) {
            list.add(new RestrictionDetail(
                    ja ? "エモート限定チャット" : "Emote-Only Chat",
                    ja ? "エモートのみ送信できます。テキストは送信できません。"
                            : "Only emotes can be sent; text messages are not allowed."
            ));
        }
        if ("1".equals(tags.get("subs-only"))) {
            list.add(new RestrictionDetail(
                    ja ? "サブスクライバー限定チャット" : "Subscribers-Only Chat",
                    ja ? "このチャンネルのサブスクライバーのみコメントできます。"
                            : "Only subscribers to this channel can chat."
            ));
        }
        String followers = tags.get("followers-only");
        if (followers != null) {
            try {
                int mins = Integer.parseInt(followers);
                if (mins >= 0) {
                    if (mins == 0) {
                        list.add(new RestrictionDetail(
                                ja ? "フォロワー限定チャット" : "Followers-Only Chat",
                                ja ? "このチャンネルをフォローしているユーザーのみコメントできます。"
                                        : "Only users who follow this channel can chat."
                        ));
                    } else {
                        list.add(new RestrictionDetail(
                                ja ? ("フォロワー限定 (" + formatMinutesJa(mins) + ")")
                                        : ("Followers-Only (" + mins + "m)"),
                                ja ? ("このチャンネルをフォローしてから " + formatMinutesJa(mins)
                                        + " 経過したユーザーのみコメントできます。")
                                        : ("Only users who have followed this channel for at least "
                                        + formatMinutesEn(mins) + " can chat.")
                        ));
                    }
                }
            } catch (NumberFormatException ignored) {
            }
        }
        String slow = tags.get("slow");
        if (slow != null) {
            try {
                int secs = Integer.parseInt(slow);
                if (secs > 0) {
                    list.add(new RestrictionDetail(
                            ja ? ("スローモード (" + secs + "秒)") : ("Slow Mode (" + secs + "s)"),
                            ja ? ("連続してコメントするには " + secs + " 秒の間隔が必要です。")
                                    : ("You must wait " + secs + " seconds between messages.")
                    ));
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return list;
    }

    private static Activity findActivity(Context ctx) {
        Context c = ctx;
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            Context next = ((ContextWrapper) c).getBaseContext();
            if (next == null || next == c) break;
            c = next;
        }
        return TwitchSettings.currentActivity();
    }

    private static Dialog showRoomStateDetailsDialog(Context ctx, List<RestrictionDetail> details) {
        final Activity activity = findActivity(ctx);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        boolean ja = "ja".equals(TwitchI18n.resolveLanguage());

        final Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_Dialog_Alert);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(DIALOG_BG);
        cardBg.setCornerRadius(dp(activity, 14));
        cardBg.setStroke(Math.max(1, dp(activity, 1) / 2), STRIP_STROKE);
        card.setBackground(cardBg);
        card.setPadding(dp(activity, 18), dp(activity, 16), dp(activity, 18), dp(activity, 14));

        TextView title = new TextView(activity);
        title.setText(ja ? "チャット設定" : "Chat Settings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setTextColor(TEXT_PRIMARY);
        card.addView(title);

        TextView subtitle = new TextView(activity);
        subtitle.setText(ja ? "このチャンネルで有効な設定" : "Active restrictions in this channel");
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTextColor(TEXT_SECONDARY);
        subtitle.setPadding(0, dp(activity, 2), 0, dp(activity, 8));
        card.addView(subtitle);

        ScrollView scroller = new ScrollView(activity);
        scroller.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < details.size(); i++) {
            RestrictionDetail d = details.get(i);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, dp(activity, 9), 0, dp(activity, 9));

            TextView rowTitle = new TextView(activity);
            rowTitle.setText(d.title);
            rowTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            rowTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            rowTitle.setTextColor(TEXT_PRIMARY);
            row.addView(rowTitle);

            TextView rowDesc = new TextView(activity);
            rowDesc.setText(d.description);
            rowDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            rowDesc.setTextColor(TEXT_SECONDARY);
            rowDesc.setLineSpacing(dp(activity, 3), 1f);
            rowDesc.setPadding(0, dp(activity, 3), 0, 0);
            row.addView(rowDesc);

            list.addView(row);
            if (i < details.size() - 1) {
                View divider = new View(activity);
                divider.setBackgroundColor(0x1FFFFFFF);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1) / 2));
                list.addView(divider, dlp);
            }
        }
        scroller.addView(list);
        card.addView(scroller, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView closeBtn = new TextView(activity);
        closeBtn.setText(ja ? "閉じる" : "Close");
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        closeBtn.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        closeBtn.setTextColor(Color.WHITE);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(ACCENT_PURPLE);
        btnBg.setCornerRadius(dp(activity, 8));
        closeBtn.setBackground(btnBg);
        closeBtn.setPadding(dp(activity, 18), dp(activity, 8), dp(activity, 18), dp(activity, 8));
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = dp(activity, 10);
        btnLp.gravity = Gravity.END;
        card.addView(closeBtn, btnLp);

        dialog.setContentView(card);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        return dialog;
    }

    private static void notifyWatchers() {
        for (int i = ACTIVE_WATCHERS.size() - 1; i >= 0; i--) {
            RootWatcher w = ACTIVE_WATCHERS.get(i).get();
            if (w == null) {
                ACTIVE_WATCHERS.remove(i);
            } else {
                w.applyRoomStateIfNeeded();
            }
        }
    }

    /**
     * Bytecode hook: called at the entry of Twitch's native chat restriction label renderer.
     * The renderer reuses its "this" register, so the host must be captured before that happens.
     */
    public static void beginRestriction(Object host) {
        if (host == null) return;
        try {
            PENDING_RESTRICTION_HOST.set(host);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Bytecode hook: called on every return of Twitch's native chat restriction label renderer.
     */
    public static void endRestriction() {
        try {
            Object host = PENDING_RESTRICTION_HOST.get();
            PENDING_RESTRICTION_HOST.remove();
            if (host != null) {
                onRestrictionRendered(host);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Bytecode hook: called after Twitch's native chat restriction label renderer updated the label.
     */
    public static void onRestrictionRendered(final Object host) {
        if (host == null) return;
        try {
            final View banner = resolveRestrictionView(host);
            if (banner == null) return;
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    handleNativeBanner(banner);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /**
     * Bytecode hook: called in Twitch's native chat view delegate constructor.
     */
    public static void attach(View root) {
        if (root == null) return;
        try {
            synchronized (STATE_LOCK) {
                if (SystemClock.elapsedRealtime() - lastRoomStateElapsedMs > FRESH_ROOMSTATE_WINDOW_MS) {
                    currentTags.clear();
                    currentSummary = "";
                }
            }
            RootWatcher watcher = new RootWatcher(root);
            ACTIVE_WATCHERS.add(new WeakReference<RootWatcher>(watcher));
            root.addOnAttachStateChangeListener(watcher);
            if (root.isAttachedToWindow()) {
                watcher.onViewAttachedToWindow(root);
            }
        } catch (Throwable ignored) {
        }
    }

    private static View resolveRestrictionView(Object host) {
        if (host instanceof View) {
            return pickStripView((View) host);
        }
        List<View> fields = new ArrayList<View>(4);
        View candidate = null;
        Class<?> cls = host.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (View.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(host);
                        if (v instanceof View) {
                            View view = (View) v;
                            if (containsEditText(view)) continue;
                            fields.add(view);
                            if (candidate == null) candidate = view;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        View textView = null;
        for (int i = 0; i < fields.size(); i++) {
            View view = fields.get(i);
            if (!collectText(view).isEmpty()) {
                textView = view;
                break;
            }
        }
        if (textView == null) {
            return candidate != null ? pickStripView(candidate) : null;
        }
        // The renderer exposes both the inner TextView and the label container. Hide the outermost
        // field view that owns the text so the native background/icon strip disappears as well.
        View best = textView;
        for (int i = 0; i < fields.size(); i++) {
            View view = fields.get(i);
            if (view != best && isAncestor(view, best)) {
                best = view;
            }
        }
        return best;
    }

    private static boolean isAncestor(View ancestor, View child) {
        if (ancestor == null || child == null) return false;
        ViewParent p = child.getParent();
        while (p instanceof View) {
            if (p == ancestor) return true;
            p = p.getParent();
        }
        return false;
    }

    private static View pickStripView(View view) {
        if (view == null) return null;
        float density = view.getResources().getDisplayMetrics().density;
        int maxStripHeight = Math.round(72 * density);
        View best = view;
        ViewParent p = view.getParent();
        int depth = 0;
        while (p instanceof ViewGroup && depth < 3) {
            ViewGroup g = (ViewGroup) p;
            if (containsEditText(g) || isScrollableList(g)) break;
            int h = g.getHeight();
            if (h > 0 && h <= maxStripHeight && g.getChildCount() <= 3) {
                best = g;
                p = g.getParent();
                depth++;
            } else {
                break;
            }
        }
        return best;
    }

    private static void handleNativeBanner(View banner) {
        if (banner == null || containsEditText(banner)) return;
        if (OVERLAY_TAG.equals(banner.getTag())) return;
        String text = collectText(banner);

        NativeBannerController controller;
        synchronized (CONTROLLERS) {
            controller = CONTROLLERS.get(banner);
            if (controller == null) {
                controller = new NativeBannerController(banner);
                CONTROLLERS.put(banner, controller);
                banner.addOnAttachStateChangeListener(controller);
            }
        }
        controller.onTextVisible(text);
    }

    private static boolean containsEditText(View v) {
        if (v instanceof EditText) return true;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (containsEditText(g.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static boolean isScrollableList(View v) {
        String cls = v.getClass().getName();
        return cls.contains("RecyclerView") || cls.contains("ListView");
    }

    private static String collectText(View v) {
        if (v instanceof TextView && !(v instanceof EditText)) {
            CharSequence cs = ((TextView) v).getText();
            return cs == null ? "" : cs.toString().trim();
        }
        if (v instanceof ViewGroup) {
            StringBuilder sb = new StringBuilder();
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                String t = collectText(g.getChildAt(i));
                if (!t.isEmpty()) {
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(t);
                }
            }
            return sb.toString();
        }
        return "";
    }

    private static View findByName(View root, String name) {
        try {
            int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
            return id == 0 ? null : root.findViewById(id);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    /** Tucks Twitch's own non-blocking native restriction view after 12s if Twitch renders one. */
    private static final class NativeBannerController implements View.OnAttachStateChangeListener {
        private final View banner;
        private String lastText = "";
        private int originalLayoutHeight = ViewGroup.LayoutParams.WRAP_CONTENT;
        private boolean tucked = false;
        private boolean suppressed = false;
        private boolean animating = false;
        private boolean timerScheduled = false;
        private ValueAnimator currentAnimator;

        private final Runnable tuckRunnable = new Runnable() {
            @Override
            public void run() {
                timerScheduled = false;
                tuck();
            }
        };

        NativeBannerController(View banner) {
            this.banner = banner;
        }

        void onTextVisible(String text) {
            // All native restriction labels are suppressed; the mod's own room-state notice
            // (which includes slow mode and other room restrictions) replaces them.
            lastText = text == null ? "" : text;
            if (!suppressed || banner.getVisibility() != View.GONE) {
                suppress();
            }
        }

        private void suppress() {
            try {
                if (currentAnimator != null) {
                    currentAnimator.cancel();
                    currentAnimator = null;
                }
                animating = false;
                tucked = true;
                suppressed = true;
                MAIN.removeCallbacks(tuckRunnable);
                timerScheduled = false;
                banner.setAlpha(0f);
                ViewGroup.LayoutParams lp = banner.getLayoutParams();
                if (lp != null) {
                    if (lp.height > 0) originalLayoutHeight = lp.height;
                    lp.height = 0;
                    banner.setLayoutParams(lp);
                }
                banner.setVisibility(View.GONE);
            } catch (Throwable ignored) {
            }
        }

        void resetForNewStream() {
            MAIN.removeCallbacks(tuckRunnable);
            timerScheduled = false;
            tucked = false;
            lastText = "";
            // Keep a suppressed (slow-mode) banner hidden until non-slow text arrives; otherwise
            // it would flash briefly when the view is re-attached / a new stream starts.
            restore();
        }

        private void restore() {
            try {
                if (currentAnimator != null) {
                    currentAnimator.cancel();
                    currentAnimator = null;
                }
                animating = false;
                // Animator.cancel() dispatches onAnimationEnd synchronously, which marks the banner tucked.
                tucked = false;
                banner.setTranslationY(0f);
                banner.setAlpha(1f);
                ViewGroup.LayoutParams lp = banner.getLayoutParams();
                if (lp != null && lp.height == 0) {
                    lp.height = originalLayoutHeight > 0 ? originalLayoutHeight : ViewGroup.LayoutParams.WRAP_CONTENT;
                    banner.setLayoutParams(lp);
                }
            } catch (Throwable ignored) {
            }
        }

        private void tuck() {
            if (!banner.isAttachedToWindow() || tucked || animating) return;
            final int startHeight = banner.getHeight();
            if (startHeight <= 0 || !banner.isShown()) return;
            try {
                ViewGroup.LayoutParams existing = banner.getLayoutParams();
                if (existing != null && existing.height != 0) originalLayoutHeight = existing.height;
                animating = true;
                final ViewGroup.LayoutParams lp = banner.getLayoutParams();
                ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
                anim.setDuration(SLIDE_DURATION_MS);
                anim.setInterpolator(new AccelerateDecelerateInterpolator());
                anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        float t = (Float) animation.getAnimatedValue();
                        banner.setTranslationY(startHeight * t);
                        banner.setAlpha(1f - t);
                        if (lp != null) {
                            lp.height = Math.max(0, Math.round(startHeight * (1f - t)));
                            banner.setLayoutParams(lp);
                        }
                    }
                });
                anim.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        animating = false;
                        currentAnimator = null;
                        tucked = true;
                        if (lp != null) {
                            lp.height = 0;
                            banner.setLayoutParams(lp);
                        }
                        banner.setAlpha(0f);
                    }
                });
                currentAnimator = anim;
                anim.start();
            } catch (Throwable ignored) {
                animating = false;
            }
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            resetForNewStream();
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            MAIN.removeCallbacks(tuckRunnable);
            timerScheduled = false;
        }
    }

    /**
     * Watches chat_view_delegate:
     * - Collapses empty chat_header_container band when leaderboards/Bits/Sub buttons are hidden.
     * - Displays the IRC ROOMSTATE summary strip ("重複コメント禁止", "スローモード", etc.) right
     *   above chat_message_input_view_container when opening a live stream, attached to the top of
     *   the input bar with only its top corners rounded; tapping its info icon opens the detailed
     *   chat restrictions dialog. After 12 seconds (or 4 seconds after the dialog closes) it fades
     *   out while sliding down behind the chat input bar.
     */
    private static final class RootWatcher implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener {
        private final View root;
        private ViewTreeObserver observed;
        private int savedHeaderHeight = ViewGroup.LayoutParams.WRAP_CONTENT;
        private boolean headerCollapsed = false;
        private int savedPinnedHeight = ViewGroup.LayoutParams.WRAP_CONTENT;
        private boolean pinnedCollapsed = false;
        private int savedPaidPinnedHeight = ViewGroup.LayoutParams.WRAP_CONTENT;
        private boolean paidPinnedCollapsed = false;

        private LinearLayout stripView;
        private TextView stripText;
        private ViewGroup stripHost;
        private boolean stripInFlow = false;
        private boolean stripBehindInput = false;
        private long shownVersion = -1L;
        private String shownText = "";
        private boolean stripDismissed = false;
        private boolean stripAnimating = false;
        private ValueAnimator stripAnimator;

        private final Runnable hideStripRunnable = new Runnable() {
            @Override
            public void run() {
                animateStripIntoInput();
            }
        };

        RootWatcher(View root) {
            this.root = root;
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            shownVersion = -1L;
            stripDismissed = false;
            ViewTreeObserver vto = root.getViewTreeObserver();
            if (observed != vto) {
                detachObserver();
                observed = vto;
                vto.addOnGlobalLayoutListener(this);
            }
            onGlobalLayout();
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            MAIN.removeCallbacks(hideStripRunnable);
            if (stripAnimator != null) {
                stripAnimator.cancel();
                stripAnimator = null;
            }
            stripAnimating = false;
            detachObserver();
        }

        private void detachObserver() {
            if (observed != null && observed.isAlive()) {
                observed.removeOnGlobalLayoutListener(this);
            }
            observed = null;
        }

        @Override
        public void onGlobalLayout() {
            try {
                View header = findByName(root, "chat_header_container");
                collapseEmptyChatHeader(header);
                collapseEmptyPinnedBand(findByName(root, "pinned_chat_and_highlight_container"));
                collapseEmptyPaidPinnedBand(findByName(root, "paid_pinned_chat_container"));
                applyRoomStateIfNeeded();
                positionStripAboveInput();
            } catch (Throwable ignored) {
            }
        }

        void applyRoomStateIfNeeded() {
            if (!root.isAttachedToWindow()) return;
            String summary;
            long ver;
            synchronized (STATE_LOCK) {
                summary = currentSummary;
                ver = stateVersion;
            }
            if (summary == null || summary.isEmpty()) {
                if (stripView != null && stripView.getVisibility() != View.GONE) {
                    stripView.setVisibility(View.GONE);
                }
                return;
            }

            // Wait until the chat input container is actually laid out and visible.
            View input = findByName(root, "chat_message_input_view_container");
            if (input == null || !input.isShown() || input.getHeight() <= 0 || input.getWidth() <= 0) {
                return;
            }

            if (ver != shownVersion || !summary.equals(shownText)) {
                shownVersion = ver;
                shownText = summary;
                stripDismissed = false;
                showRoomStateStrip(input, summary);
            }
        }

        private void showRoomStateStrip(View input, String text) {
            if (!(root instanceof ViewGroup)) return;
            if (stripView == null) {
                ViewGroup host = null;
                boolean inFlow = false;
                boolean behindInput = false;
                ViewParent inputParent = input.getParent();
                if (inputParent instanceof ViewGroup) {
                    ViewGroup parent = (ViewGroup) inputParent;
                    int inputIndex = parent.indexOfChild(input);
                    View preceding = inputIndex > 0 ? parent.getChildAt(inputIndex - 1) : null;
                    if (preceding instanceof ViewGroup && !(preceding instanceof LinearLayout)
                            && preceding.getVisibility() != View.GONE) {
                        // Overlay the strip inside the chat content frame that is drawn before the input bar,
                        // so the input bar naturally covers the strip while it slides down behind it.
                        host = (ViewGroup) preceding;
                        inFlow = false;
                        behindInput = true;
                    } else if (parent instanceof LinearLayout
                            && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL) {
                        host = parent;
                        inFlow = true;
                        behindInput = true;
                    }
                }
                if (host == null) {
                    if (root instanceof LinearLayout && ((LinearLayout) root).getOrientation() == LinearLayout.VERTICAL) {
                        host = (ViewGroup) root;
                        inFlow = true;
                        behindInput = true;
                    } else if (root instanceof ViewGroup) {
                        host = (ViewGroup) root;
                        inFlow = false;
                        behindInput = false;
                    }
                }
                if (host == null) return;

                View existing = host.findViewWithTag(OVERLAY_TAG);
                if (!(existing instanceof LinearLayout)) {
                    existing = ((ViewGroup) root).findViewWithTag(OVERLAY_TAG);
                }
                if (existing instanceof LinearLayout && ((LinearLayout) existing).getChildCount() >= 2
                        && ((LinearLayout) existing).getChildAt(0) instanceof TextView) {
                    stripView = (LinearLayout) existing;
                    stripText = (TextView) stripView.getChildAt(0);
                    ViewParent existingParent = stripView.getParent();
                    stripHost = existingParent instanceof ViewGroup ? (ViewGroup) existingParent : host;
                    stripInFlow = stripHost instanceof LinearLayout
                            && ((LinearLayout) stripHost).getOrientation() == LinearLayout.VERTICAL;
                    stripBehindInput = stripInFlow || stripHost != root;
                } else {
                    stripView = createStripView(root.getContext());
                    stripText = (TextView) stripView.getChildAt(0);
                    stripHost = host;
                    stripInFlow = inFlow;
                    stripBehindInput = behindInput;
                    if (inFlow) {
                        View directChild = input;
                        while (directChild != null && directChild.getParent() != host) {
                            ViewParent p = directChild.getParent();
                            directChild = (p instanceof View) ? (View) p : null;
                        }
                        int idx = directChild != null ? host.indexOfChild(directChild) : -1;
                        if (idx < 0) idx = host.getChildCount();
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        );
                        host.addView(stripView, idx, lp);
                    } else if (host instanceof FrameLayout) {
                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        );
                        lp.gravity = Gravity.TOP | Gravity.START;
                        host.addView(stripView, lp);
                    } else if (host instanceof RelativeLayout) {
                        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        );
                        host.addView(stripView, lp);
                    } else {
                        ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                        );
                        host.addView(stripView, lp);
                    }
                }
            }

            if (stripAnimator != null) {
                stripAnimator.cancel();
                stripAnimator = null;
            }
            stripAnimating = false;
            // Animator.cancel() dispatches onAnimationEnd synchronously, which sets stripDismissed=true.
            stripDismissed = false;

            stripText.setText(text);
            stripView.setAlpha(1f);
            stripView.setTranslationY(0f);
            stripView.setTranslationZ(4f);
            stripView.setVisibility(View.VISIBLE);

            // Keep chat input elevated above the strip so the strip slides cleanly underneath it.
            if (input.getTranslationZ() < 12f) {
                input.setTranslationZ(12f);
            }

            positionStripAboveInput();
            MAIN.removeCallbacks(hideStripRunnable);
            MAIN.postDelayed(hideStripRunnable, SHOW_DURATION_MS);
        }

        private void positionStripAboveInput() {
            if (stripView == null || stripDismissed || stripAnimating || stripView.getVisibility() != View.VISIBLE) {
                return;
            }
            if (stripInFlow) {
                return;
            }
            View input = findByName(root, "chat_message_input_view_container");
            if (input == null || input.getHeight() <= 0) return;
            ViewGroup host = stripHost;
            if (host == null) {
                ViewParent p = stripView.getParent();
                if (p instanceof ViewGroup) host = (ViewGroup) p;
            }
            if (host == null) return;

            int stripH = stripView.getHeight();
            if (stripH <= 0) {
                int w = input.getWidth() > 0 ? input.getWidth() : host.getWidth();
                if (w > 0) {
                    stripView.measure(
                            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                    );
                    stripH = stripView.getMeasuredHeight();
                }
            }
            if (stripH <= 0) return;

            int[] hostLoc = new int[2];
            int[] inputLoc = new int[2];
            host.getLocationInWindow(hostLoc);
            input.getLocationInWindow(inputLoc);
            int inputTopInHost = inputLoc[1] - hostLoc[1];
            int inputLeftInHost = inputLoc[0] - hostLoc[0];

            ViewGroup.LayoutParams lp = stripView.getLayoutParams();
            if (lp != null && input.getWidth() > 0 && lp.width != input.getWidth()) {
                lp.width = input.getWidth();
                stripView.setLayoutParams(lp);
            }
            stripView.setX(inputLeftInHost);
            // Overlap the input bar by 2dp (the input is drawn above the strip) so no seam shows.
            stripView.setY(Math.max(0, inputTopInHost - stripH + dp(root.getContext(), 2)));
        }

        private void animateStripIntoInput() {
            final LinearLayout strip = stripView;
            if (strip == null || stripDismissed || stripAnimating || strip.getVisibility() != View.VISIBLE) {
                return;
            }
            final int h = strip.getHeight() > 0 ? strip.getHeight() : dp(root.getContext(), 28);
            final float startY = strip.getY();
            final boolean behindInput = stripBehindInput;
            final boolean inFlow = stripInFlow;

            stripAnimating = true;
            ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(SLIDE_DURATION_MS);
            anim.setInterpolator(new AccelerateDecelerateInterpolator());
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    float t = (Float) animation.getAnimatedValue();
                    // Slide straight down so the strip disappears underneath the chat input bar.
                    strip.setY(startY + h * t);
                    if (!behindInput) {
                        strip.setAlpha(1f - t);
                    }
                }
            });
            anim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    stripAnimating = false;
                    stripAnimator = null;
                    stripDismissed = true;
                    strip.setVisibility(View.GONE);
                    strip.setAlpha(0f);
                    strip.setTranslationY(0f);
                    if (inFlow) {
                        ViewGroup.LayoutParams lp = strip.getLayoutParams();
                        if (lp != null) {
                            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                            strip.setLayoutParams(lp);
                        }
                    }
                }
            });
            stripAnimator = anim;
            anim.start();
        }

        private LinearLayout createStripView(Context ctx) {
            LinearLayout row = new LinearLayout(ctx);
            row.setTag(OVERLAY_TAG);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(ctx, 12), dp(ctx, 2), dp(ctx, 2), dp(ctx, 2));
            row.setMinimumHeight(dp(ctx, 40));
            row.setClickable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openDetails();
                }
            });

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(STRIP_BG);
            float topRadius = dp(ctx, 12);
            // Rounded only on the top so the strip visually merges into the chat input bar below.
            bg.setCornerRadii(new float[]{
                    topRadius, topRadius,
                    topRadius, topRadius,
                    0f, 0f,
                    0f, 0f
            });
            row.setBackground(bg);

            TextView tv = new TextView(ctx);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            tv.setTextColor(TEXT_PRIMARY);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            tv.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            ImageView info = new ImageView(ctx);
            boolean ja = "ja".equals(TwitchI18n.resolveLanguage());
            info.setImageDrawable(new InfoIconDrawable(ctx));
            info.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            info.setContentDescription(ja ? "チャット設定の詳細を表示" : "Show chat setting details");
            info.setClickable(true);
            info.setFocusable(true);
            info.setPadding(dp(ctx, 8), dp(ctx, 8), dp(ctx, 8), dp(ctx, 8));
            TypedValue outValue = new TypedValue();
            if (ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true)) {
                info.setBackgroundResource(outValue.resourceId);
            }
            info.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openDetails();
                }
            });
            row.addView(info, new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));
            return row;
        }

        private void openDetails() {
            Map<String, String> tagsCopy;
            synchronized (STATE_LOCK) {
                tagsCopy = new HashMap<String, String>(currentTags);
            }
            List<RestrictionDetail> details = buildRoomStateDetails(tagsCopy);
            if (details.isEmpty()) {
                MAIN.removeCallbacks(hideStripRunnable);
                MAIN.postDelayed(hideStripRunnable, SHOW_DURATION_MS);
                return;
            }
            MAIN.removeCallbacks(hideStripRunnable);
            Context ctx = stripView != null ? stripView.getContext() : root.getContext();
            final Dialog dialog = showRoomStateDetailsDialog(ctx, details);
            if (dialog != null) {
                dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface d) {
                        if (root.isAttachedToWindow() && stripView != null && !stripDismissed) {
                            MAIN.removeCallbacks(hideStripRunnable);
                            MAIN.postDelayed(hideStripRunnable, AFTER_DETAIL_CLOSE_MS);
                        }
                    }
                });
            }
        }

        private static final class InfoIconDrawable extends Drawable {
            private final Paint paint;
            private final float density;

            InfoIconDrawable(Context ctx) {
                density = ctx.getResources().getDisplayMetrics().density;
                paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setColor(0xFFBF94FF);
                paint.setStrokeCap(Paint.Cap.ROUND);
            }

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                float size = Math.min(b.width(), b.height());
                if (size <= 0f) return;
                float cx = b.exactCenterX();
                float cy = b.exactCenterY();
                float r = size * 0.40f;
                float stroke = Math.max(1.5f * density, size * 0.085f);
                paint.setStrokeWidth(stroke);
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawCircle(cx, cy, r, paint);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy - r * 0.42f, stroke * 0.72f, paint);
                paint.setStyle(Paint.Style.STROKE);
                canvas.drawLine(cx, cy - r * 0.08f, cx, cy + r * 0.52f, paint);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy + r * 0.52f, stroke * 0.40f, paint);
            }

            @Override
            public void setAlpha(int alpha) {
                paint.setAlpha(alpha);
                invalidateSelf();
            }

            @Override
            public void setColorFilter(android.graphics.ColorFilter colorFilter) {
                paint.setColorFilter(colorFilter);
                invalidateSelf();
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        }

        private void collapseEmptyChatHeader(View headerContainer) {
            if (!(headerContainer instanceof ViewGroup)) return;
            ViewGroup header = (ViewGroup) headerContainer;
            View row = findByName(header, "header_container");
            ViewGroup checkTarget = (row instanceof ViewGroup) ? (ViewGroup) row : header;

            boolean hasContent = hasVisibleHeaderContent(checkTarget);
            ViewGroup.LayoutParams lp = header.getLayoutParams();
            if (lp == null) return;

            if (!hasContent) {
                if (lp.height != 0) {
                    savedHeaderHeight = lp.height;
                    headerCollapsed = true;
                    lp.height = 0;
                    header.setLayoutParams(lp);
                }
            } else if (headerCollapsed) {
                headerCollapsed = false;
                if (lp.height == 0) {
                    lp.height = savedHeaderHeight;
                    header.setLayoutParams(lp);
                }
            }
        }

        private void collapseEmptyPinnedBand(View pinnedContainer) {
            if (!(pinnedContainer instanceof ViewGroup)) return;
            ViewGroup pinned = (ViewGroup) pinnedContainer;
            boolean hasContent = hasVisiblePinnedContent(pinned);
            ViewGroup.LayoutParams lp = pinned.getLayoutParams();
            if (lp == null) return;

            if (!hasContent) {
                if (lp.height != 0) {
                    savedPinnedHeight = lp.height;
                    pinnedCollapsed = true;
                    lp.height = 0;
                    pinned.setLayoutParams(lp);
                }
            } else if (pinnedCollapsed) {
                pinnedCollapsed = false;
                if (lp.height == 0) {
                    lp.height = savedPinnedHeight;
                    pinned.setLayoutParams(lp);
                }
            }
        }

        private void collapseEmptyPaidPinnedBand(View paidPinnedContainer) {
            if (!(paidPinnedContainer instanceof ViewGroup)) return;
            ViewGroup paidPinned = (ViewGroup) paidPinnedContainer;
            // Ignore the container's own visibility here: this method is what hides it.
            boolean hasContent = hasVisiblePinnedContent(paidPinned, true);
            if (!hasContent) {
                // The paid-pinned container has layout_height=0dp with weight=1, so collapsing its
                // height does nothing. Twitch keeps the inner pinned_cheer carousel visible with an
                // empty RecyclerView (6dp vertical margins + background_base), which draws a 12dp
                // gray band above chat while Drops highlights or pinned cheer state are active.
                // Hide the whole container while it has no real content and restore it when content
                // arrives.
                if (paidPinned.getVisibility() != View.GONE) {
                    paidPinned.setVisibility(View.GONE);
                    paidPinnedCollapsed = true;
                }
            } else if (paidPinnedCollapsed) {
                paidPinnedCollapsed = false;
                if (paidPinned.getVisibility() == View.GONE) {
                    paidPinned.setVisibility(View.VISIBLE);
                }
            }
        }

        private static boolean hasVisiblePinnedContent(View view) {
            return hasVisiblePinnedContent(view, true);
        }

        private static boolean hasVisiblePinnedContent(View view, boolean isRoot) {
            if (view == null) return false;
            // Normally respect every view's own visibility (a hidden subtree never counts as
            // content). The paid-pinned root is the one exception: collapseEmptyPaidPinnedBand
            // hides that container itself, so when checking it we ignore only the root's own
            // visibility and still walk its descendants (Twitch sets visibility on the inner
            // pinned_cheer root, which keeps hiding/showing correctly).
            if (!isRoot && view.getVisibility() != View.VISIBLE) return false;
            if (view instanceof TextView) {
                if (view instanceof EditText) return false;
                CharSequence text = ((TextView) view).getText();
                return text != null && text.toString().trim().length() > 0;
            }
            if (view instanceof ImageView) {
                return ((ImageView) view).getDrawable() != null;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                String cls = view.getClass().getName();
                if (cls.contains("Compose") && view.getWidth() > 0 && view.getHeight() > 0) {
                    return true;
                }
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (hasVisiblePinnedContent(group.getChildAt(i), false)) return true;
                }
                return false;
            }
            CharSequence desc = view.getContentDescription();
            return desc != null && desc.toString().trim().length() > 0;
        }

        private static boolean hasVisibleHeaderContent(ViewGroup group) {
            if (group == null || !group.isShown()) return false;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (!child.isShown()) continue;
                if (child instanceof TextView) {
                    CharSequence t = ((TextView) child).getText();
                    if (t != null && t.toString().trim().length() > 0) return true;
                } else if (child instanceof ImageView) {
                    if (child.isClickable() && ((ImageView) child).getDrawable() != null) return true;
                } else if (child instanceof ViewGroup) {
                    if (hasVisibleHeaderContent((ViewGroup) child)) return true;
                } else if (child.isClickable() && child.getWidth() > 0 && child.getHeight() > 0) {
                    return true;
                }
            }
            return false;
        }
    }
}
