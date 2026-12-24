package fr.josselinonduty.snapchat.ui;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.ModOverlay;

/**
 * Section 2: injects a single native "SnapTweaks" section immediately after the verified account
 * area in Snapchat Settings. The host Settings list is a ValdiScrollView over a virtualized set of
 * Valdi chunks. We shift every chunk after the account chunk down by the section height, extend the
 * Valdi scroll content height, and place our native section in a clipped viewport host layered over
 * the Valdi scroll view, synced to the Valdi scroll offset on every pre-draw pass. This keeps the
 * section visible, scrollable, accessible and touchable without adding duplicate rows or altering
 * any existing Settings row or click target. Drag gestures that begin on one of our rows are
 * forwarded to the real Valdi root so the host list still scrolls.
 */
public final class SettingsSectionInjector {
    private static final String TAG = "chapchap_settings_section";
    private static final String HOST_TAG = "chapchap_settings_host";
    private static final String LOG = "ChapChapSettings";
    private static final String ROOT_CLASS = "com.snap.modules.settings.RootSettingsComponent";
    private static final String SCROLL_CLASS = "com.snap.valdi.views.ValdiScrollView";
    private static final String CONTENT_CLASS = "com.snap.valdi.views.ValdiView";

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Session> SESSIONS = new WeakHashMap<>();

    private static final class Session {
        View root;
        View scroll;
        ViewGroup contentGroup;
        ViewTreeObserver preDrawSource;
        ViewTreeObserver.OnPreDrawListener preDrawListener;
        FrameLayout host;
        LinearLayout section;
        int boundary = -1;
        int baseContentHeight = -1;
        int lastSetHeight = -1;
        int sectionHeight = 0;
        int hostLeft = -1, hostTop = -1, hostWidth = -1, hostHeight = -1;
        boolean attachedOnce;
        boolean searchActive;
        EditText searchEdit;
        LinearLayout searchSection;
        String searchSig = "";
        String searchQuery = "";
        int searchBaseHeight = -1;
        int searchLastSet = -1;
        int searchAppliedH = 0;
        View searchHiddenEmpty;
    }

    private static final class SearchDest {
        final String title;
        final String subtitle;
        final String keywords;
        final String tab;
        SearchDest(String title, String subtitle, String keywords, String tab) {
            this.title = title;
            this.subtitle = subtitle;
            this.keywords = keywords;
            this.tab = tab;
        }
    }

    private SettingsSectionInjector() {}

    /** Called from Hooks.onSettingsViewModelReady before RootSettingsComponent is attached. */
    public static void onSettingsOpened(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        synchronized (SESSIONS) {
            Session existing = SESSIONS.get(activity);
            if (existing != null && existing.attachedOnce) return;
        }
        final Session session = new Session();
        synchronized (SESSIONS) { SESSIONS.put(activity, session); }
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        main.postDelayed(new Runnable() {
            @Override public void run() {
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) {
                    cleanup(a, session);
                    return;
                }
                if (!isCurrent(a, session)) return;
                try {
                    View decor = a.getWindow() == null ? null : a.getWindow().getDecorView();
                    if (decor == null) { main.postDelayed(this, 250L); return; }
                    View root = findRoot(decor);
                    if (root == null) {
                        if (session.attachedOnce) {
                            cleanup(a, session);
                        } else {
                            main.postDelayed(this, 250L);
                        }
                        return;
                    }
                    session.root = root;
                    session.attachedOnce = true;
                    View scroll = findByClass(root, SCROLL_CLASS);
                    if (scroll == null) { main.postDelayed(this, 250L); return; }
                    session.scroll = scroll;
                    View content = getContentView(scroll);
                    if (content == null || !(content instanceof ViewGroup)) {
                        content = findDirectChildByClass(scroll, CONTENT_CLASS);
                    }
                    if (!(content instanceof ViewGroup)) { main.postDelayed(this, 250L); return; }
                    ViewGroup contentGroup = (ViewGroup) content;
                    boolean search = isSearchActive(root);
                    if (search) {
                        session.searchActive = true;
                        session.scroll = scroll;
                        if (session.section != null) session.section.setVisibility(View.GONE);
                        if (session.contentGroup != contentGroup) {
                            detachPreDraw(session);
                            session.contentGroup = contentGroup;
                            attachPreDraw(a, session, contentGroup);
                        }
                        if (ensureHost(a, session)) ensureSearchApplied(a, session);
                        if (a.isFinishing() || a.isDestroyed() || decor.getWindowToken() == null) {
                            cleanup(a, session);
                            return;
                        }
                        main.postDelayed(this, 350L);
                        return;
                    }
                    if (session.searchActive) {
                        session.searchActive = false;
                        clearSearchOverlay(session);
                        session.baseContentHeight = -1;
                        session.lastSetHeight = -1;
                        if (session.section != null) session.section.setVisibility(View.VISIBLE);
                        if (session.host != null) session.host.setVisibility(View.VISIBLE);
                    }
                    if (session.contentGroup != contentGroup) {
                        detachPreDraw(session);
                        session.contentGroup = contentGroup;
                        attachPreDraw(a, session, contentGroup);
                    }
                    ensureHost(a, session);
                    ensureApplied(a, session);
                    if (a.isFinishing() || a.isDestroyed() || decor.getWindowToken() == null) {
                        cleanup(a, session);
                        return;
                    }
                    main.postDelayed(this, 350L);
                } catch (Throwable t) {
                    Log.w(LOG, "injector tick failed: " + t);
                    main.postDelayed(this, 450L);
                }
            }
        }, 120L);
    }

    private static boolean isCurrent(Activity a, Session session) {
        synchronized (SESSIONS) { return SESSIONS.get(a) == session; }
    }

    private static void cleanup(Activity activity, Session session) {
        try {
            detachPreDraw(session);
            if (session.host != null && session.host.getParent() instanceof ViewGroup) {
                try { ((ViewGroup) session.host.getParent()).removeView(session.host); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        if (activity != null) {
            synchronized (SESSIONS) {
                if (SESSIONS.get(activity) == session) SESSIONS.remove(activity);
            }
        }
    }

    private static void attachPreDraw(final Activity activity, final Session session, final ViewGroup contentGroup) {
        final ViewTreeObserver vto = contentGroup.getViewTreeObserver();
        final WeakReference<Activity> activityRef = new WeakReference<>(activity);
        ViewTreeObserver.OnPreDrawListener listener = new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                Activity a = activityRef.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) return true;
                if (session.contentGroup != contentGroup || session.root == null) return true;
                try {
                    if (session.searchActive) {
                        if (ensureHost(a, session)) ensureSearchApplied(a, session);
                    } else if (ensureHost(a, session)) {
                        ensureApplied(a, session);
                    }
                } catch (Throwable ignored) {
                }
                return true;
            }
        };
        session.preDrawSource = vto;
        session.preDrawListener = listener;
        vto.addOnPreDrawListener(listener);
    }

    private static void detachPreDraw(Session session) {
        try {
            if (session.preDrawSource != null && session.preDrawListener != null
                    && session.preDrawSource.isAlive()) {
                session.preDrawSource.removeOnPreDrawListener(session.preDrawListener);
            }
        } catch (Throwable ignored) {}
        session.preDrawSource = null;
        session.preDrawListener = null;
    }

    private static boolean ensureHost(Activity activity, Session session) {
        View root = session.root;
        View scroll = session.scroll;
        if (root == null || scroll == null) return false;
        ViewParent parentP = root.getParent();
        if (!(parentP instanceof ViewGroup)) return false;
        ViewGroup parent = (ViewGroup) parentP;

        int[] sw = new int[2];
        int[] pw = new int[2];
        int[] rw = new int[2];
        scroll.getLocationInWindow(sw);
        parent.getLocationInWindow(pw);
        root.getLocationInWindow(rw);
        int left = sw[0] - pw[0];
        int top = sw[1] - pw[1];
        int width = scroll.getWidth();
        int height = scroll.getHeight();
        if (width <= 0 || height <= 0) return false;

        FrameLayout host = session.host;
        if (host == null) {
            host = new FrameLayout(activity);
            host.setTag(HOST_TAG);
            host.setClipChildren(true);
            host.setClipToPadding(true);
            host.setClickable(false);
            host.setFocusable(false);
            host.setBackgroundColor(0x00000000);
            session.host = host;
        }
        // Remove any stale duplicate hosts left by a previous render pass.
        for (int i = parent.getChildCount() - 1; i >= 0; i--) {
            View c = parent.getChildAt(i);
            if (c != host && c != null && HOST_TAG.equals(c.getTag())
                    && c.getClass() == FrameLayout.class) {
                try { parent.removeViewAt(i); } catch (Throwable ignored) {}
            }
        }
        if (host.getParent() != parent) {
            if (host.getParent() instanceof ViewGroup) {
                try { ((ViewGroup) host.getParent()).removeView(host); } catch (Throwable ignored) {}
            }
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(width, height);
            lp.leftMargin = left;
            lp.topMargin = top;
            parent.addView(host, lp);
            session.hostLeft = left; session.hostTop = top;
            session.hostWidth = width; session.hostHeight = height;
        } else {
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) host.getLayoutParams();
            if (lp.leftMargin != left || lp.topMargin != top
                    || lp.width != width || lp.height != height) {
                lp.leftMargin = left; lp.topMargin = top;
                lp.width = width; lp.height = height;
                host.setLayoutParams(lp);
            }
        }
        if (parent.getChildCount() == 0 || parent.getChildAt(parent.getChildCount() - 1) != host) {
            try { parent.bringChildToFront(host); } catch (Throwable ignored) {}
        }
        return true;
    }

    private static boolean ensureApplied(Activity activity, Session session) {
        View scroll = session.scroll;
        View root = session.root;
        ViewGroup contentGroup = session.contentGroup;
        FrameLayout host = session.host;
        if (scroll == null || root == null || contentGroup == null || host == null) return false;
        if (contentGroup.getWidth() <= 0 || host.getWidth() <= 0) return false;

        if (session.boundary < 0) {
            for (int i = 0; i < contentGroup.getChildCount(); i++) {
                View child = contentGroup.getChildAt(i);
                if (child == null) continue;
                if (containsText(child, "My account") && child.getBottom() > child.getTop() + 500) {
                    session.boundary = child.getBottom();
                    Log.i(LOG, "injector boundary=" + session.boundary + " chunkTop=" + child.getTop()
                            + " chunkBottom=" + child.getBottom());
                    break;
                }
            }
        }
        if (session.boundary <= 5) return false;

        if (session.section == null) {
            LinearLayout section = buildSection(activity, session);
            session.section = section;
            host.addView(section, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            Log.i(LOG, "injector section created in host boundary=" + session.boundary);
        }
        LinearLayout section = session.section;
        int width = host.getWidth();
        if (section.getMeasuredWidth() != width || section.getMeasuredHeight() <= 0) {
            section.measure(
                    View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        }
        int sectionH = Math.max(1, section.getMeasuredHeight());
        session.sectionHeight = sectionH;
        int offset = getContentOffsetY(scroll);
        int localTop = session.boundary - offset;
        int left = 0;
        int right = width;
        int bottom = localTop + sectionH;
        if (section.getLeft() != left || section.getTop() != localTop
                || section.getRight() != right || section.getBottom() != bottom) {
            section.layout(left, localTop, right, bottom);
        }

        // Push every Valdi chunk after the account chunk below the injected section height.
        for (int i = 0; i < contentGroup.getChildCount(); i++) {
            View child = contentGroup.getChildAt(i);
            if (child == null) continue;
            float want = child.getTop() >= session.boundary ? (float) sectionH : 0f;
            if (child.getTranslationY() != want) child.setTranslationY(want);
        }

        // Extend the Valdi scroll range so the injected section and shifted chunks are reachable.
        int current = getContentHeight(scroll);
        if (current > 0) {
            if (session.baseContentHeight < 0
                    || (current != session.lastSetHeight && current != session.baseContentHeight)) {
                session.baseContentHeight = current;
            }
            int target = session.baseContentHeight + sectionH;
            if (current != target) setContentHeight(scroll, target);
            session.lastSetHeight = target;
        }
        return true;
    }

    // ------------------------------------------------------------------ host Settings search indexing

    private static List<SearchDest> searchDestinations() {
        int[] counts = FeatureRegistry.counts();
        String active = Loc.t(counts[0] + " of " + counts[1] + " active");
        List<SearchDest> list = new ArrayList<>();
        list.add(new SearchDest(Loc.t("SnapTweaks Hub"), "SnapTweaks \u00b7 " + Loc.t("Version") + " 3.36.0 \u00b7 " + active,
                "snaptweaks snap tweaks hub home version state pending restart summary", "home"));
        list.add(new SearchDest(Loc.t("Features & Patches"), "SnapTweaks \u00b7 " + active + " \u00b7 " + Loc.t("search, filters, categories"),
                "snaptweaks snap tweaks features patches feature browser search filters categories all on off", "features"));
        list.add(new SearchDest(Loc.t("Extensions & Styling"), "SnapTweaks \u00b7 " + Loc.t("Current theme, icon treatment and interface editor"),
                "snaptweaks snap tweaks extensions styling style theme themes look icon pack preview interface editor json deleted appearance", "style"));
        list.add(new SearchDest(Loc.t("About & Troubleshooting"), "SnapTweaks \u00b7 " + Loc.t("Version, compatibility, redacted diagnostics, recovery and backup"),
                "snaptweaks snap tweaks about troubleshooting version compatibility diagnostics recovery backup support", "about"));
        list.add(new SearchDest(Loc.t("Friend notes"), "SnapTweaks \u00b7 " + Loc.t("Messages") + " \u00b7 " + Loc.t("Local per-friend notes"),
                "friend note notes private per-friend messages profile local note", "friend_notes"));
        list.add(new SearchDest(Loc.t("Deleted Chats & Snaps"), "SnapTweaks \u00b7 " + Loc.t("Messages") + " \u00b7 " + Loc.t("Deleted rows, edit history, highlight style"),
                "deleted chats snaps messages edit history highlight style saved copy dismiss", "deleted_settings"));
        return list;
    }

    private static List<SearchDest> matchSearchDestinations(String query) {
        List<SearchDest> out = new ArrayList<>();
        if (query == null) return out;
        String q = query.trim().toLowerCase(Locale.US);
        if (q.isEmpty()) return out;
        String[] tokens = q.split("[^a-z0-9]+");
        for (SearchDest d : searchDestinations()) {
            String hay = (d.title + " " + d.subtitle + " " + Loc.t(d.title) + " " + Loc.t(d.subtitle) + " " + d.keywords).toLowerCase(Locale.US);
            boolean ok = true;
            boolean any = false;
            for (String t : tokens) {
                if (t.isEmpty()) continue;
                any = true;
                if (t.length() == 1 || !hay.contains(t)) { ok = false; break; }
            }
            if (ok && any) out.add(d);
        }
        return out;
    }

    private static void ensureSearchApplied(Activity activity, Session session) {
        if (!session.searchActive || session.root == null || session.scroll == null || session.contentGroup == null) return;
        FrameLayout host = session.host;
        if (host == null) return;
        if (host.getWidth() <= 0) return;
        EditText edit = session.searchEdit;
        if (edit == null || !edit.isShown()) {
            edit = findEditText(session.root);
            session.searchEdit = edit;
        }
        String query = edit == null || edit.getText() == null ? "" : edit.getText().toString().trim();
        List<SearchDest> matches = matchSearchDestinations(query);
        if (matches.isEmpty()) {
            restoreSearchContent(session);
            removeSearchSection(session);
            host.setVisibility(View.GONE);
            session.searchQuery = query;
            return;
        }
        host.setVisibility(View.VISIBLE);
        StringBuilder sig = new StringBuilder();
        for (SearchDest d : matches) sig.append(d.tab).append('|');
        String sigStr = sig.toString();
        if (session.searchSection == null || !sigStr.equals(session.searchSig) || session.searchSection.getParent() != host) {
            removeSearchSection(session);
            LinearLayout sec = buildSearchSection(activity, session, matches);
            host.addView(sec, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            session.searchSection = sec;
            session.searchSig = sigStr;
        }
        LinearLayout section = session.searchSection;
        int width = host.getWidth();
        if (section.getMeasuredWidth() != width || section.getMeasuredHeight() <= 0) {
            section.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        }
        int sectionH = Math.max(1, section.getMeasuredHeight());
        int offset = getContentOffsetY(session.scroll);
        int localTop = -offset;
        if (section.getLeft() != 0 || section.getTop() != localTop
                || section.getRight() != width || section.getBottom() != localTop + sectionH) {
            section.layout(0, localTop, width, localTop + sectionH);
        }

        View emptyChild = findDirectChildContainingText(session.contentGroup, "No results match your search");
        if (emptyChild != null) {
            // Host search has no results of its own: keep its empty clutter hidden behind our
            // native result rows instead of shifting/expanding the empty list.
            restoreSearchContent(session);
            if (session.searchHiddenEmpty != emptyChild) {
                restoreHiddenEmpty(session);
                session.searchHiddenEmpty = emptyChild;
            }
            try { emptyChild.setVisibility(View.INVISIBLE); } catch (Throwable ignored) {}
        } else {
            restoreHiddenEmpty(session);
            for (int i = 0; i < session.contentGroup.getChildCount(); i++) {
                View child = session.contentGroup.getChildAt(i);
                if (child != null && child.getVisibility() == View.VISIBLE && child.getTranslationY() != (float) sectionH) {
                    child.setTranslationY(sectionH);
                }
            }
            int current = getContentHeight(session.scroll);
            if (current > 0) {
                int base;
                if (session.searchAppliedH > 0 && session.searchLastSet > 0 && current == session.searchLastSet) {
                    base = session.searchBaseHeight;
                } else {
                    base = current;
                }
                int target = base + sectionH;
                if (current != target) setContentHeight(session.scroll, target);
                session.searchBaseHeight = base;
                session.searchLastSet = target;
            }
            session.searchAppliedH = sectionH;
        }
        session.searchQuery = query;
    }

    private static void removeSearchSection(Session session) {
        if (session.searchSection != null) {
            try {
                if (session.searchSection.getParent() instanceof ViewGroup) {
                    ((ViewGroup) session.searchSection.getParent()).removeView(session.searchSection);
                }
            } catch (Throwable ignored) {}
        }
        session.searchSection = null;
        session.searchSig = "";
    }

    private static void restoreHiddenEmpty(Session session) {
        if (session.searchHiddenEmpty != null) {
            try { session.searchHiddenEmpty.setVisibility(View.VISIBLE); } catch (Throwable ignored) {}
            session.searchHiddenEmpty = null;
        }
    }

    private static void restoreSearchContent(Session session) {
        if (session.contentGroup != null) {
            for (int i = 0; i < session.contentGroup.getChildCount(); i++) {
                View child = session.contentGroup.getChildAt(i);
                if (child != null && child.getTranslationY() != 0f) {
                    try { child.setTranslationY(0f); } catch (Throwable ignored) {}
                }
            }
        }
        if (session.scroll != null && session.searchLastSet > 0 && session.searchBaseHeight > 0) {
            int current = getContentHeight(session.scroll);
            if (current == session.searchLastSet) {
                setContentHeight(session.scroll, session.searchBaseHeight);
            }
        }
        session.searchAppliedH = 0;
        session.searchBaseHeight = -1;
        session.searchLastSet = -1;
    }

    private static void clearSearchOverlay(Session session) {
        restoreSearchContent(session);
        restoreHiddenEmpty(session);
        removeSearchSection(session);
        session.searchEdit = null;
        session.searchQuery = "";
    }

    private static EditText findEditText(View v) {
        if (v == null) return null;
        if (v instanceof EditText && v.isShown()) return (EditText) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                EditText e = findEditText(g.getChildAt(i));
                if (e != null) return e;
            }
        }
        return null;
    }

    private static View findDirectChildContainingText(ViewGroup group, String needle) {
        if (group == null) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child != null && containsTextLoose(child, needle)) return child;
        }
        return null;
    }

    private static boolean containsTextLoose(View v, String needle) {
        if (v == null) return false;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && cs.toString().toLowerCase(Locale.US).contains(needle.toLowerCase(Locale.US))) return true;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (containsTextLoose(g.getChildAt(i), needle)) return true;
            }
        }
        return false;
    }

    private static LinearLayout buildSearchSection(final Activity activity, final Session session, List<SearchDest> matches) {
        Context c = activity;
        LinearLayout section = new LinearLayout(c);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setTag("chapchap_settings_search_section");
        section.setBackgroundColor(0x00000000);
        int primary = resolveColor(c, android.R.attr.textColorPrimary, 0xFFEDEDED);
        int secondary = resolveColor(c, android.R.attr.textColorSecondary, 0xFF9A9A9A);
        int padH = dp(c, 16f);
        Drawable ripple = resolveDrawable(c, android.R.attr.selectableItemBackground);
        for (int i = 0; i < matches.size(); i++) {
            SearchDest d = matches.get(i);
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setClickable(true);
            row.setFocusable(true);
            row.setMinimumHeight(dp(c, 64f));
            row.setPadding(padH, dp(c, 12f), padH, dp(c, 12f));
            row.setContentDescription(d.title + Loc.t(", ") + d.subtitle);
            row.setTag("chapchap_search_row");
            if (ripple != null) {
                try {
                    Drawable.ConstantState cs = ripple.getConstantState();
                    row.setBackground(cs != null ? cs.newDrawable() : ripple);
                } catch (Throwable ignored) {}
            }
            final String tab = d.tab;
            row.setOnClickListener(v -> {
                try { ValdiHost.open(activity, tab); } catch (Throwable ignored) {}
            });
            row.setOnTouchListener(new RowTouchBridge(activity, session, row));
            LinearLayout texts = new LinearLayout(c);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView titleView = new TextView(c);
            titleView.setText(Loc.t(d.title));
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
            titleView.setTextColor(primary);
            titleView.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            titleView.setIncludeFontPadding(false);
            titleView.setSingleLine(true);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(titleView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView subView = new TextView(c);
            subView.setText(Loc.t(d.subtitle));
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            subView.setTextColor(secondary);
            subView.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            subView.setIncludeFontPadding(false);
            subView.setSingleLine(true);
            subView.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = dp(c, 3f);
            texts.addView(subView, slp);
            row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView chevron = new TextView(c);
            chevron.setText(Loc.t("\u203A"));
            chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
            chevron.setTextColor(secondary);
            chevron.setGravity(Gravity.CENTER);
            chevron.setIncludeFontPadding(false);
            chevron.setPadding(dp(c, 8f), 0, 0, 0);
            row.addView(chevron, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            section.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            if (i < matches.size() - 1) {
                View divider = new View(c);
                divider.setBackgroundColor(0x1A888888);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.5f)));
                dlp.leftMargin = padH;
                dlp.rightMargin = padH;
                section.addView(divider, dlp);
            }
        }
        return section;
    }

    private static View findRoot(View v) {
        if (v == null) return null;
        if (ROOT_CLASS.equals(v.getClass().getName())) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findRoot(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    private static View findByClass(View v, String className) {
        if (v == null) return null;
        if (className.equals(v.getClass().getName())) return v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = findByClass(g.getChildAt(i), className);
                if (r != null) return r;
            }
        }
        return null;
    }

    private static View findDirectChildByClass(View parent, String className) {
        if (!(parent instanceof ViewGroup)) return null;
        ViewGroup g = (ViewGroup) parent;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (className.equals(c.getClass().getName())) return c;
        }
        return null;
    }

    private static View getContentView(View scroll) {
        try {
            Method m = scroll.getClass().getMethod("getContentView");
            Object o = m.invoke(scroll);
            if (o instanceof View) return (View) o;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int getContentHeight(View scroll) {
        try {
            Method m = scroll.getClass().getMethod("getContentHeight");
            Object o = m.invoke(scroll);
            if (o instanceof Integer) return (Integer) o;
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static int getContentOffsetY(View scroll) {
        try {
            Method m = scroll.getClass().getMethod("getContentOffsetY");
            Object o = m.invoke(scroll);
            if (o instanceof Integer) return (Integer) o;
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static void setContentHeight(View scroll, int value) {
        try {
            Field f = scroll.getClass().getDeclaredField("contentHeight");
            f.setAccessible(true);
            f.setInt(scroll, value);
        } catch (Throwable ignored) {
        }
    }

    private static boolean isSearchActive(View root) {
        if (root == null) return false;
        return hasVisibleText(root, "Cancel", 0);
    }

    private static boolean hasVisibleText(View v, String needle, int depth) {
        if (v == null || depth > 80) return false;
        if (v instanceof TextView && v.isShown()) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && needle.contentEquals(cs.toString().trim())) {
                int[] loc = new int[2];
                v.getLocationOnScreen(loc);
                if (loc[1] >= 0 && loc[1] < 520) return true;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (hasVisibleText(g.getChildAt(i), needle, depth + 1)) return true;
            }
        }
        return false;
    }

    private static boolean containsText(View v, String needle) {
        if (v == null) return false;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && needle.equalsIgnoreCase(cs.toString().trim())) return true;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (containsText(g.getChildAt(i), needle)) return true;
            }
        }
        return false;
    }

    private static LinearLayout buildSection(final Activity activity, final Session session) {
        final Context c = activity;
        LinearLayout section = new LinearLayout(c);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setTag(TAG);
        section.setBackgroundColor(0x00000000);
        section.setClipChildren(false);

        int primary = resolveColor(c, android.R.attr.textColorPrimary, 0xFFEDEDED);
        int secondary = resolveColor(c, android.R.attr.textColorSecondary, 0xFF9A9A9A);
        int accent = BC.accent(c);
        int padH = dp(c, 60f);
        int rowH = dp(c, 62f);
        Drawable ripple = resolveDrawable(c, android.R.attr.selectableItemBackground);

        TextView header = new TextView(c);
        header.setText(Loc.t("SnapTweaks"));
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        header.setTextColor(secondary);
        header.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        header.setAllCaps(true);
        header.setLetterSpacing(0.06f);
        header.setIncludeFontPadding(false);
        header.setPadding(padH, dp(c, 26f), padH, dp(c, 12f));
        header.setBackgroundColor(0x00000000);
        section.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int[] counts = FeatureRegistry.counts();
        String active = Loc.t(counts[0] + " of " + counts[1] + " active");
        addRow(activity, section, session, Loc.t("SnapTweaks Hub"), "SnapTweaks \u00b7 " + Loc.t("Version") + " 3.36.0 \u00b7 " + active,
                primary, secondary, padH, rowH, ripple, "home");
        addRow(activity, section, session, Loc.t("Features & Patches"), active + " \u00b7 " + Loc.t("search, filters, categories"),
                primary, secondary, padH, rowH, ripple, "features");
        addRow(activity, section, session, Loc.t("Extensions & Styling"), "SnapTweaks \u00b7 " + Loc.t("Current theme, icon treatment and interface editor"),
                primary, secondary, padH, rowH, ripple, "style");
        addRow(activity, section, session, Loc.t("About & Troubleshooting"), "SnapTweaks \u00b7 " + Loc.t("Version, compatibility, redacted diagnostics, recovery and backup"),
                primary, secondary, padH, rowH, ripple, "about");
        return section;
    }

    private static void addRow(final Activity activity, LinearLayout parent, final Session session,
                               final String title, String subtitle, int primary, int secondary,
                               int padH, int rowH, Drawable ripple, final String tab) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setMinimumHeight(rowH);
        row.setPadding(padH, 0, padH, 0);
        row.setContentDescription(title + Loc.t(", ") + subtitle);
        if (ripple != null) {
            try {
                Drawable.ConstantState cs = ripple.getConstantState();
                row.setBackground(cs != null ? cs.newDrawable() : ripple);
            } catch (Throwable ignored) {
            }
        }
        row.setOnClickListener(v -> {
            try { ValdiHost.open(activity, tab); } catch (Throwable ignored) {}
        });
        row.setOnTouchListener(new RowTouchBridge(activity, session, row));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(activity);
        titleView.setText(Loc.t(title));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        titleView.setTextColor(primary);
        titleView.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        titleView.setIncludeFontPadding(false);
        titleView.setSingleLine(true);
        texts.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView subView = new TextView(activity);
        subView.setText(Loc.t(subtitle));
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        subView.setTextColor(secondary);
        subView.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        subView.setIncludeFontPadding(false);
        subView.setSingleLine(true);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(activity, 3f);
        texts.addView(subView, slp);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(activity);
        chevron.setText(Loc.t("\u203A"));
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        chevron.setTextColor(secondary);
        chevron.setGravity(Gravity.CENTER);
        chevron.setIncludeFontPadding(false);
        chevron.setPadding(dp(activity, 8f), 0, 0, 0);
        row.addView(chevron, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        parent.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, rowH));

        View divider = new View(activity);
        divider.setBackgroundColor(0x1A888888);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 0.5f)));
        dlp.leftMargin = padH;
        parent.addView(divider, dlp);
    }

    /**
     * Rows live above the Valdi root so ordinary clicks work here. When the gesture becomes a drag,
     * replay the gesture into the real Valdi root so the host Settings list scrolls from our rows too.
     */
    private static final class RowTouchBridge implements View.OnTouchListener {
        private final Activity activity;
        private final Session session;
        private final View row;
        private final int touchSlop;
        private float downRawX, downRawY;
        private long downTime;
        private boolean forwarded;

        RowTouchBridge(Activity activity, Session session, View row) {
            this.activity = activity;
            this.session = session;
            this.row = row;
            this.touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        }

        @Override public boolean onTouch(View v, MotionEvent ev) {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downRawX = ev.getRawX();
                    downRawY = ev.getRawY();
                    downTime = ev.getDownTime();
                    forwarded = false;
                    row.setPressed(true);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!forwarded) {
                        float dx = ev.getRawX() - downRawX;
                        float dy = ev.getRawY() - downRawY;
                        if (dx * dx + dy * dy > (float) touchSlop * touchSlop) {
                            forwarded = true;
                            row.setPressed(false);
                            replayDownAndCurrent(ev);
                        }
                    } else {
                        forward(ev);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    row.setPressed(false);
                    if (forwarded) {
                        forward(ev);
                    } else if (ev.getEventTime() - downTime < 600L) {
                        row.performClick();
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    row.setPressed(false);
                    if (forwarded) forward(ev);
                    return true;
                default:
                    return false;
            }
        }

        private View valdiRoot() {
            View r = session.root;
            if (r == null || r.getParent() == null) return null;
            return r;
        }

        private void replayDownAndCurrent(MotionEvent ev) {
            View root = valdiRoot();
            if (root == null) return;
            int[] loc = new int[2];
            root.getLocationOnScreen(loc);
            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN,
                    downRawX - loc[0], downRawY - loc[1], 0);
            try { root.dispatchTouchEvent(down); } catch (Throwable ignored) {}
            down.recycle();
            MotionEvent move = MotionEvent.obtain(downTime, ev.getEventTime(), MotionEvent.ACTION_MOVE,
                    ev.getRawX() - loc[0], ev.getRawY() - loc[1], 0);
            try { root.dispatchTouchEvent(move); } catch (Throwable ignored) {}
            move.recycle();
        }

        private void forward(MotionEvent ev) {
            View root = valdiRoot();
            if (root == null) return;
            int[] loc = new int[2];
            root.getLocationOnScreen(loc);
            MotionEvent copy = MotionEvent.obtain(ev);
            copy.setLocation(ev.getRawX() - loc[0], ev.getRawY() - loc[1]);
            try { root.dispatchTouchEvent(copy); } catch (Throwable ignored) {}
            copy.recycle();
        }
    }

    private static int resolveColor(Context c, int attr, int fallback) {
        try {
            TypedValue tv = new TypedValue();
            if (c.getTheme().resolveAttribute(attr, tv, true)) {
                if (tv.resourceId != 0) return c.getColor(tv.resourceId);
                if (tv.data != 0) return tv.data;
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static Drawable resolveDrawable(Context c, int attr) {
        try {
            TypedValue tv = new TypedValue();
            if (c.getTheme().resolveAttribute(attr, tv, true) && tv.resourceId != 0) {
                return c.getDrawable(tv.resourceId);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }
}
