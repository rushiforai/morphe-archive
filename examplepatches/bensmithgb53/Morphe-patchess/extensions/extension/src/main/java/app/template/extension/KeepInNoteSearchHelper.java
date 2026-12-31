package app.template.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.Layout;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Attaches a compact Material 3 SearchBar-styled pill inside the note editor
 * for live in-note search.
 */
public final class KeepInNoteSearchHelper {

    // Verified 5.26.501.02.90 view & theme attribute IDs
    private static final int ID_EDITOR_CONTENT_CONTAINER = 0x7f0a024d;
    private static final int ID_DOCKED_TOOLBAR = 0x7f0a01f8;
    private static final int ID_EDITOR_LIST_VIEW = 0x7f0a0254;
    private static final int ID_FIND_CLOSE_BUTTON = 0x7f0a02a3;
    private static final int ID_FIND_EDIT_TEXT = 0x7f0a02a4;
    private static final int ID_FIND_NEXT_BUTTON = 0x7f0a02a7;
    private static final int ID_FIND_PREV_BUTTON = 0x7f0a02a8;

    private static final String TAG_DOCKED_SEARCH_BTN = "keep_find_in_note_button";
    private static final String TAG_MATCH_COUNT = "keep_find_match_count";
    private static final String TAG_FIND_BOUND = "keep_find_bar_bound";

    private static final int ATTR_COLOR_ON_SURFACE = 0x7f0401c1;
    private static final int ATTR_COLOR_ON_SURFACE_VARIANT = 0x7f0401c5;
    private static final int ATTR_COLOR_SURFACE_CONTAINER_HIGH = 0x7f040201;

    private static final String SEARCH_BAR_TAG = "keep_in_note_search_bar";

    private static final int COLOR_MATCH_INACTIVE = 0x55FBBC04;
    private static final int COLOR_MATCH_ACTIVE = 0xCCFF9800;

    private KeepInNoteSearchHelper() {
    }

    /**
     * Entry point invoked from {@code Ljln} after {@code docked_toolbar} is bound.
     * Wires the injected circular search button (including when inflated lazily via
     * ViewStub)
     * to open Keep's native Find in note bar.
     */
    public static void bindDockedSearchButton(final Object fragment, final View dockedToolbar) {
        if (fragment == null || dockedToolbar == null) {
            return;
        }
        if (tryBindDockedButton(fragment, dockedToolbar)) {
            return;
        }
        dockedToolbar.post(new Runnable() {
            @Override
            public void run() {
                tryBindDockedButton(fragment, dockedToolbar);
            }
        });
        if (dockedToolbar instanceof ViewGroup) {
            ((ViewGroup) dockedToolbar).setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    tryBindDockedButton(fragment, dockedToolbar);
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {
                }
            });
        }
    }

    private static boolean tryBindDockedButton(final Object fragment, View dockedToolbar) {
        final View searchBtn = dockedToolbar.findViewWithTag(TAG_DOCKED_SEARCH_BTN);
        if (searchBtn == null) {
            return false;
        }
        if (Boolean.TRUE.equals(searchBtn.getTag(ID_DOCKED_TOOLBAR))) {
            return true;
        }
        searchBtn.setTag(ID_DOCKED_TOOLBAR, Boolean.TRUE);
        searchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Method az = fragment.getClass().getDeclaredMethod("az", int.class);
                    az.setAccessible(true);
                    az.invoke(fragment, 2);
                } catch (Throwable ignored) {
                }
            }
        });
        return true;
    }

    /**
     * Entry point invoked from {@code Ljln;->az(I)V} when the native Find in note
     * bar is shown.
     * Hides the close X button and updates the live match counter without closing
     * on IME hide.
     */
    public static void bindFindInNoteBar(final View findInNoteBar) {
        if (findInNoteBar == null || findInNoteBar.getVisibility() != View.VISIBLE) {
            return;
        }
        final EditText editText = findInNoteBar.findViewById(ID_FIND_EDIT_TEXT);
        if (editText != null) {
            editText.post(new Runnable() {
                @Override
                public void run() {
                    editText.requestFocus();
                    InputMethodManager imm = (InputMethodManager) editText.getContext()
                            .getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT);
                    }
                }
            });
        }
        if (Boolean.TRUE.equals(findInNoteBar.getTag())) {
            return;
        }
        findInNoteBar.setTag(Boolean.TRUE);

        View closeBtn = findInNoteBar.findViewById(ID_FIND_CLOSE_BUTTON);
        if (closeBtn != null) {
            closeBtn.setVisibility(View.GONE);
        }

        final TextView counterView = findInNoteBar.findViewWithTag(TAG_MATCH_COUNT);
        final View prevBtn = findInNoteBar.findViewById(ID_FIND_PREV_BUTTON);
        final View nextBtn = findInNoteBar.findViewById(ID_FIND_NEXT_BUTTON);
        if (counterView == null || editText == null) {
            return;
        }

        final List<Match> barMatches = new ArrayList<>();
        final Set<Editable> barHighlighted = new HashSet<>();
        final int[] activeIdx = new int[]{-1};

        final Runnable clearBarHighlights = new Runnable() {
            @Override
            public void run() {
                clearMatchHighlights(barHighlighted);
            }
        };

        final Runnable applyAndRender = new Runnable() {
            @Override
            public void run() {
                if (barMatches.isEmpty()) {
                    activeIdx[0] = -1;
                    clearMatchHighlights(barHighlighted);
                    counterView.setText("0/0");
                } else {
                    if (activeIdx[0] < 0 || activeIdx[0] >= barMatches.size()) {
                        activeIdx[0] = 0;
                    }
                    applyMatchHighlights(barMatches, activeIdx[0], barHighlighted);
                    scrollToMatch(findInNoteBar, barMatches.get(activeIdx[0]));
                    counterView.setText(String.format(Locale.US, "%d/%d", activeIdx[0] + 1, barMatches.size()));
                }
                counterView.setVisibility(View.VISIBLE);
            }
        };

        final Runnable refreshSearch = new Runnable() {
            @Override
            public void run() {
                String query = editText.getText() == null ? "" : editText.getText().toString();
                barMatches.clear();
                clearMatchHighlights(barHighlighted);
                if (query.isEmpty()) {
                    activeIdx[0] = -1;
                    counterView.setVisibility(View.GONE);
                    return;
                }
                collectMatchesInEditor(findInNoteBar, query, barMatches);
                activeIdx[0] = barMatches.isEmpty() ? -1 : 0;
                applyAndRender.run();
            }
        };

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                refreshSearch.run();
            }
        });

        if (prevBtn != null) {
            prevBtn.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_UP && !barMatches.isEmpty()) {
                        int size = barMatches.size();
                        activeIdx[0] = ((activeIdx[0] - 1) % size + size) % size;
                        applyAndRender.run();
                    }
                    return false;
                }
            });
        }
        if (nextBtn != null) {
            nextBtn.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_UP && !barMatches.isEmpty()) {
                        int size = barMatches.size();
                        activeIdx[0] = (activeIdx[0] + 1) % size;
                        applyAndRender.run();
                    }
                    return false;
                }
            });
        }

        findInNoteBar.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (findInNoteBar.getVisibility() != View.VISIBLE) {
                    restoreScrollableBottomPadding(findInNoteBar.getRootView());
                    return;
                }
                if ((top != oldTop || bottom != oldBottom)
                        && !barMatches.isEmpty()
                        && activeIdx[0] >= 0
                        && activeIdx[0] < barMatches.size()) {
                    scrollToMatch(findInNoteBar, barMatches.get(activeIdx[0]));
                }
            }
        });

        findInNoteBar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                clearBarHighlights.run();
                restoreScrollableBottomPadding(findInNoteBar.getRootView());
            }
        });

        findInNoteBar.post(refreshSearch);
    }

    private static void collectMatchesInEditor(View anchor, String query, List<Match> out) {
        View root = anchor.getRootView();
        if (root == null) {
            return;
        }
        View noteContent = root.findViewById(ID_EDITOR_LIST_VIEW);
        if (noteContent == null) {
            return;
        }
        List<TextView> textViews = new ArrayList<>();
        collectTextViews(noteContent, textViews);
        String needle = query.toLowerCase(Locale.ROOT);
        int qLen = needle.length();
        for (int i = 0; i < textViews.size(); i++) {
            TextView tv = textViews.get(i);
            CharSequence cs = tv.getText();
            if (cs == null || cs.length() == 0) {
                continue;
            }
            String hay = cs.toString().toLowerCase(Locale.ROOT);
            int idx = 0;
            while (idx <= hay.length() - qLen) {
                int found = hay.indexOf(needle, idx);
                if (found < 0) {
                    break;
                }
                out.add(new Match(tv, found, found + qLen));
                idx = found + qLen;
            }
        }
    }

    private static void applyMatchHighlights(List<Match> matches, int activeIndex, Set<Editable> highlighted) {
        clearMatchHighlights(highlighted);
        for (int i = 0; i < matches.size(); i++) {
            Match m = matches.get(i);
            CharSequence cs = m.view.getText();
            if (!(cs instanceof Editable)) {
                continue;
            }
            Editable editable = (Editable) cs;
            if (m.end > editable.length()) {
                continue;
            }
            int color = (i == activeIndex) ? COLOR_MATCH_ACTIVE : COLOR_MATCH_INACTIVE;
            editable.setSpan(new SearchHighlightSpan(color), m.start, m.end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            highlighted.add(editable);
        }
    }

    private static void clearMatchHighlights(Set<Editable> highlighted) {
        for (Editable editable : highlighted) {
            SearchHighlightSpan[] spans = editable.getSpans(0, editable.length(), SearchHighlightSpan.class);
            for (SearchHighlightSpan span : spans) {
                editable.removeSpan(span);
            }
        }
        highlighted.clear();
    }


    private static void scrollToMatch(final View findInNoteBar, final Match m) {
        if (findInNoteBar == null || findInNoteBar.getVisibility() != View.VISIBLE || m == null || m.view == null) {
            return;
        }
        final TextView tv = m.view;
        final View rootBoundary = findInNoteBar.getRootView();
        tv.post(new Runnable() {
            @Override
            public void run() {
                Layout layout = tv.getLayout();
                if (layout == null) {
                    return;
                }
                int offset = Math.min(Math.max(0, m.start), tv.length());
                int line = layout.getLineForOffset(offset);
                int lineTop = layout.getLineTop(line) + tv.getTotalPaddingTop();
                int lineBottom = layout.getLineBottom(line) + tv.getTotalPaddingTop();

                final View scrollable = findScrollableTarget(tv, rootBoundary);
                if (scrollable == null) {
                    tv.requestRectangleOnScreen(new Rect(0, lineTop, tv.getWidth(), lineBottom), false);
                    return;
                }

                int[] scLoc = new int[2];
                scrollable.getLocationInWindow(scLoc);
                int visibleTop = scLoc[1] + scrollable.getPaddingTop();
                int visibleBottom = scLoc[1] + scrollable.getHeight();

                if (rootBoundary != null) {
                    Rect visRect = new Rect();
                    rootBoundary.getWindowVisibleDisplayFrame(visRect);
                    if (visRect.bottom > visibleTop) {
                        visibleBottom = Math.min(visibleBottom, visRect.bottom);
                    }
                    if (Build.VERSION.SDK_INT >= 30) {
                        WindowInsets wi = rootBoundary.getRootWindowInsets();
                        if (wi != null) {
                            int imeBottom = wi.getInsets(WindowInsets.Type.ime()).bottom;
                            if (imeBottom > 0) {
                                int[] rootLoc = new int[2];
                                rootBoundary.getLocationInWindow(rootLoc);
                                int imeTop = rootLoc[1] + rootBoundary.getHeight() - imeBottom;
                                if (imeTop > visibleTop) {
                                    visibleBottom = Math.min(visibleBottom, imeTop);
                                }
                            }
                        }
                    }
                }

                if (findInNoteBar.getVisibility() == View.VISIBLE && findInNoteBar.getHeight() > 0) {
                    int[] barLoc = new int[2];
                    findInNoteBar.getLocationInWindow(barLoc);
                    if (barLoc[1] > visibleTop) {
                        visibleBottom = Math.min(visibleBottom, barLoc[1]);
                    }
                }

                int topMargin = dp(tv.getContext(), 16);
                int bottomMargin = dp(tv.getContext(), 24);
                int scBottomInWindow = scLoc[1] + scrollable.getHeight();
                int obscuredBottom = scBottomInWindow - visibleBottom;
                boolean paddingUpdated = false;
                if (obscuredBottom > 0) {
                    int neededPad = obscuredBottom + bottomMargin;
                    if (scrollable.getPaddingBottom() < neededPad) {
                        if (scrollable.getTag(ID_FIND_EDIT_TEXT) == null) {
                            scrollable.setTag(ID_FIND_EDIT_TEXT, scrollable.getPaddingBottom());
                        }
                        if (scrollable instanceof ViewGroup) {
                            ViewGroup vg = (ViewGroup) scrollable;
                            if (vg.getTag(ID_FIND_PREV_BUTTON) == null) {
                                vg.setTag(ID_FIND_PREV_BUTTON, vg.getClipToPadding());
                            }
                            vg.setClipToPadding(false);
                        }
                        scrollable.setPadding(
                                scrollable.getPaddingLeft(),
                                scrollable.getPaddingTop(),
                                scrollable.getPaddingRight(),
                                neededPad);
                        paddingUpdated = true;
                    }
                }

                int[] tvLoc = new int[2];
                tv.getLocationInWindow(tvLoc);
                int matchTopInWindow = tvLoc[1] + lineTop;
                int matchBottomInWindow = tvLoc[1] + lineBottom;

                if (matchTopInWindow >= visibleTop + topMargin && matchBottomInWindow <= visibleBottom - bottomMargin) {
                    return;
                }

                int visibleHeight = Math.max(1, visibleBottom - visibleTop);
                int lineHeight = Math.max(1, lineBottom - lineTop);
                int maxTargetOffset = Math.max(topMargin, visibleHeight - lineHeight - bottomMargin);
                int targetTopInWindow = visibleTop + Math.min(Math.max(topMargin, visibleHeight / 3), maxTargetOffset);
                final int deltaY = matchTopInWindow - targetTopInWindow;
                if (Math.abs(deltaY) <= dp(tv.getContext(), 4)) {
                    return;
                }

                Runnable doScroll = new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Method sm = scrollable.getClass().getMethod("smoothScrollBy", int.class, int.class);
                            sm.invoke(scrollable, 0, deltaY);
                            return;
                        } catch (Throwable ignored) {
                        }
                        scrollable.scrollBy(0, deltaY);
                    }
                };
                if (paddingUpdated) {
                    scrollable.post(doScroll);
                } else {
                    doScroll.run();
                }
            }
        });
    }

    private static View findScrollableTarget(View tv, View rootBoundary) {
        View fallback = null;
        ViewParent p = tv.getParent();
        while (p instanceof View) {
            View v = (View) p;
            if (v.canScrollVertically(1) || v.canScrollVertically(-1)) {
                return v;
            }
            if (fallback == null && isScrollableContainer(v)) {
                fallback = v;
            }
            if (v == rootBoundary) {
                break;
            }
            p = v.getParent();
        }
        return fallback;
    }

    private static boolean isScrollableContainer(View v) {
        if (v.getId() == 0x7f0a0492) {
            return true;
        }
        Class<?> cls = v.getClass();
        while (cls != null && cls != ViewGroup.class && cls != Object.class) {
            String name = cls.getName();
            if (name.contains("RecyclerView") || name.contains("ScrollView") || name.contains("ListView")) {
                return true;
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    private static void restoreScrollableBottomPadding(View rootView) {
        if (rootView == null) {
            return;
        }
        View noteContent = rootView.findViewById(ID_EDITOR_LIST_VIEW);
        if (noteContent == null) {
            return;
        }
        restorePaddingRecursive(noteContent);
    }

    private static void restorePaddingRecursive(View v) {
        Object origPad = v.getTag(ID_FIND_EDIT_TEXT);
        if (origPad instanceof Integer) {
            v.setTag(ID_FIND_EDIT_TEXT, null);
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), (Integer) origPad);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            Object origClip = vg.getTag(ID_FIND_PREV_BUTTON);
            if (origClip instanceof Boolean) {
                vg.setTag(ID_FIND_PREV_BUTTON, null);
                vg.setClipToPadding((Boolean) origClip);
            }
            for (int i = 0; i < vg.getChildCount(); i++) {
                restorePaddingRecursive(vg.getChildAt(i));
            }
        }
    }

    private static void collectTextViews(View v, List<TextView> out) {
        if (v.getVisibility() != View.VISIBLE) {
            return;
        }
        if (v instanceof TextView) {
            out.add((TextView) v);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTextViews(vg.getChildAt(i), out);
            }
        }
    }

    /**
     * Entry point invoked from {@code Ljoc;->d(Ldyc;)V} after the editor toolbar is
     * bound.
     */
    public static void attachToEditor(final View toolbarView, final View appBarView) {
        if (toolbarView == null) {
            return;
        }
        toolbarView.post(new Runnable() {
            @Override
            public void run() {
                attachInternal(toolbarView, appBarView);
            }
        });
    }

    private static void attachInternal(View toolbarView, View appBarView) {
        ViewGroup editorContainer = resolveEditorContainer(toolbarView, appBarView);
        if (editorContainer == null) {
            return;
        }
        if (editorContainer.findViewWithTag(SEARCH_BAR_TAG) != null) {
            return;
        }

        Context context = editorContainer.getContext();
        SearchBarController controller = new SearchBarController(context, editorContainer, appBarView);
        View bar = controller.getRootView();
        if (bar == null) {
            return;
        }

        ViewGroup.MarginLayoutParams lp = createBottomLayoutParams(editorContainer);
        editorContainer.addView(bar, lp);
        controller.bindBottomInsetsAndDockedToolbar(editorContainer, lp);
    }

    private static ViewGroup resolveEditorContainer(View toolbarView, View appBarView) {
        View anchor = appBarView != null ? appBarView : toolbarView;
        ViewParent p = anchor.getParent();
        while (p instanceof View) {
            View v = (View) p;
            if (v.getId() == ID_EDITOR_CONTENT_CONTAINER && v instanceof ViewGroup) {
                return (ViewGroup) v;
            }
            p = v.getParent();
        }
        ViewParent direct = anchor.getParent();
        return direct instanceof ViewGroup ? (ViewGroup) direct : null;
    }

    private static ViewGroup.MarginLayoutParams createBottomLayoutParams(ViewGroup container) {
        try {
            Class<?> lpClass = Class.forName("androidx.coordinatorlayout.widget.CoordinatorLayout$LayoutParams");
            if (container.getClass().getName().contains("CoordinatorLayout")) {
                Object lp = lpClass.getConstructor(int.class, int.class)
                        .newInstance(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpClass.getField("gravity").setInt(lp, Gravity.BOTTOM);
                return (ViewGroup.MarginLayoutParams) lp;
            }
        } catch (Throwable ignored) {
        }
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.BOTTOM;
        return flp;
    }

    private static int dp(Context context, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()));
    }

    private static boolean isDarkTheme(Context context) {
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int resolveThemeColor(Context context, int attrId, int fallback) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attrId, tv, true)) {
            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return tv.data;
            }
            if (tv.resourceId != 0) {
                try {
                    return context.getColor(tv.resourceId);
                } catch (Throwable ignored) {
                }
            }
        }
        return fallback;
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private static final class Match {
        final TextView view;
        final int start;
        final int end;

        Match(TextView view, int start, int end) {
            this.view = view;
            this.start = start;
            this.end = end;
        }
    }

    private static final class SearchHighlightSpan extends BackgroundColorSpan {
        SearchHighlightSpan(int color) {
            super(color);
        }
    }

    private static final class SearchBarController {
        private final Context context;
        private final View rootContainer;
        private final View appBarView;
        private final LinearLayout rowContainer;
        private ViewGroup searchBarView;
        private EditText searchInput;
        private TextView matchCounter;
        private ImageButton prevButton;
        private ImageButton nextButton;
        private ImageButton clearButton;

        private final int iconActiveColor;
        private final int iconMutedColor;

        private final List<Match> matches = new ArrayList<>();
        private final Set<Editable> highlightedEditables = new HashSet<>();
        private int activeIndex = -1;
        private int lastImeBottomInset = 0;

        SearchBarController(Context context, View rootContainer, View appBarView) {
            this.context = context;
            this.rootContainer = rootContainer;
            this.appBarView = appBarView;

            boolean dark = isDarkTheme(context);
            int textColor = resolveThemeColor(context, ATTR_COLOR_ON_SURFACE, dark ? 0xFFE3E3E3 : 0xFF1F1F1F);
            int mutedColor = resolveThemeColor(context, ATTR_COLOR_ON_SURFACE_VARIANT, dark ? 0xFFC4C7C5 : 0xFF444746);
            int pillSurfaceColor = resolveThemeColor(
                    context,
                    ATTR_COLOR_SURFACE_CONTAINER_HIGH,
                    dark ? 0xFF2B2930 : 0xFFECE6F0);

            this.iconActiveColor = textColor;
            this.iconMutedColor = withAlpha(mutedColor, 0x70);

            int pillHeight = dp(context, 42);
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setShape(GradientDrawable.RECTANGLE);
            pillBg.setColor(pillSurfaceColor);
            pillBg.setCornerRadius(pillHeight / 2f);
            pillBg.setStroke(0, Color.TRANSPARENT);

            LinearLayout pillBar = new LinearLayout(context);
            pillBar.setOrientation(LinearLayout.HORIZONTAL);
            pillBar.setGravity(Gravity.CENTER_VERTICAL);
            pillBar.setBackground(pillBg);
            pillBar.setPadding(dp(context, 16), 0, dp(context, 4), 0);
            if (Build.VERSION.SDK_INT >= 21) {
                pillBar.setElevation(dp(context, 3));
                pillBar.setClipToOutline(true);
            }
            if (Build.VERSION.SDK_INT >= 26) {
                pillBar.setFocusedByDefault(false);
                pillBar.setDefaultFocusHighlightEnabled(false);
            }
            searchBarView = pillBar;

            searchInput = new EditText(context);
            searchInput.setBackground(null);
            searchInput.setSingleLine(true);
            searchInput.setIncludeFontPadding(false);
            searchInput.setMinHeight(0);
            searchInput.setMinWidth(0);
            searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            searchInput.setTextColor(textColor);
            searchInput.setHintTextColor(mutedColor);
            searchInput.setHint("Search note");
            searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            searchInput.setPadding(0, 0, dp(context, 6), 0);
            if (Build.VERSION.SDK_INT >= 26) {
                searchInput.setDefaultFocusHighlightEnabled(false);
            }

            matchCounter = new TextView(context);
            matchCounter.setTextColor(mutedColor);
            matchCounter.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            matchCounter.setSingleLine(true);
            matchCounter.setGravity(Gravity.CENTER);
            matchCounter.setPadding(dp(context, 4), 0, dp(context, 4), 0);
            matchCounter.setVisibility(View.GONE);

            prevButton = createIconButton(VectorIconDrawable.ICON_UP, iconMutedColor, "Previous match");
            nextButton = createIconButton(VectorIconDrawable.ICON_DOWN, iconMutedColor, "Next match");
            clearButton = createIconButton(VectorIconDrawable.ICON_CLOSE, textColor, "Clear search");

            pillBar.addView(searchInput, new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f));
            pillBar.addView(matchCounter, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            pillBar.addView(prevButton);
            pillBar.addView(nextButton);
            pillBar.addView(clearButton);

            rowContainer = new LinearLayout(context);
            rowContainer.setTag(SEARCH_BAR_TAG);
            rowContainer.setOrientation(LinearLayout.HORIZONTAL);
            rowContainer.setGravity(Gravity.CENTER_VERTICAL);
            rowContainer.setBackgroundColor(Color.TRANSPARENT);
            rowContainer.setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 6));

            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    pillHeight);
            rowContainer.addView(searchBarView, sbLp);

            wireEvents();
        }

        View getRootView() {
            return rowContainer;
        }

        void bindBottomInsetsAndDockedToolbar(final ViewGroup container, final ViewGroup.MarginLayoutParams lp) {
            final View dockedToolbar = container.findViewById(ID_DOCKED_TOOLBAR);
            if (Build.VERSION.SDK_INT >= 20) {
                rowContainer.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                        lastImeBottomInset = extractBottomInset(insets);
                        updateBottomOffset(lp, dockedToolbar);
                        return insets;
                    }
                });
                rowContainer.requestApplyInsets();
            }
            if (dockedToolbar != null) {
                dockedToolbar.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(
                            View v, int l, int t, int r, int b,
                            int ol, int ot, int or, int ob) {
                        updateBottomOffset(lp, dockedToolbar);
                    }
                });
            }
            updateBottomOffset(lp, dockedToolbar);
        }

    private int extractBottomInset(WindowInsets insets) {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
                android.graphics.Insets nav = insets.getInsets(WindowInsets.Type.navigationBars());
                return Math.max(ime.bottom, nav.bottom);
            }
            return insets.getSystemWindowInsetBottom();
        }

    private void updateBottomOffset(ViewGroup.MarginLayoutParams lp, View dockedToolbar) {
            int dockedOffset = 0;
            if (dockedToolbar != null && dockedToolbar.getVisibility() == View.VISIBLE
                    && dockedToolbar.getHeight() > 0) {
                dockedOffset = dockedToolbar.getHeight();
            }
            int desired = Math.max(lastImeBottomInset, dockedOffset);
            if (lp.bottomMargin != desired) {
                lp.bottomMargin = desired;
                rowContainer.setLayoutParams(lp);
            }
        }

    private ImageButton createIconButton(int iconType, int color, String contentDesc) {
            ImageButton btn = new ImageButton(context);
            TypedValue tv = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, tv, true)
                    && tv.resourceId != 0) {
                btn.setBackgroundResource(tv.resourceId);
            } else {
                btn.setBackground(null);
            }
            btn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            btn.setContentDescription(contentDesc);
            btn.setImageDrawable(new VectorIconDrawable(iconType, color));
            int pad = dp(context, 8);
            btn.setPadding(pad, pad, pad, pad);
            btn.setLayoutParams(new LinearLayout.LayoutParams(dp(context, 36), dp(context, 36)));
            return btn;
        }

    private void updateNavIcons() {
            boolean hasMatches = !matches.isEmpty();
            int navColor = hasMatches ? iconActiveColor : iconMutedColor;
            ((VectorIconDrawable) prevButton.getDrawable()).setColor(navColor);
            ((VectorIconDrawable) nextButton.getDrawable()).setColor(navColor);
            prevButton.invalidate();
            nextButton.invalidate();
        }

    private void wireEvents() {
            searchBarView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    focusSearchInput();
                }
            });

            searchInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override
                public void onFocusChange(View v, boolean hasFocus) {
                    if (hasFocus) {
                        showKeyboard();
                    }
                }
            });

            searchInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    performSearch(s != null ? s.toString() : "");
                }
            });

            searchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                @Override
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                        stepMatch(1);
                        return true;
                    }
                    return false;
                }
            });

            prevButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    stepMatch(-1);
                }
            });

            nextButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    stepMatch(1);
                }
            });

            clearButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    clearAndClose();
                }
            });

            rowContainer.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    clearHighlights();
                }
            });
        }

    private void focusSearchInput() {
            searchInput.requestFocus();
            showKeyboard();
        }

    private void showKeyboard() {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT);
            }
        }

    private void hideKeyboard() {
            InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
            }
        }

    private void clearAndClose() {
            searchInput.setText("");
            clearHighlights();
            matches.clear();
            activeIndex = -1;
            matchCounter.setVisibility(View.GONE);
            searchInput.clearFocus();
            hideKeyboard();
            updateNavIcons();
        }

    private void performSearch(String rawQuery) {
            clearHighlights();
            matches.clear();
            activeIndex = -1;

            if (rawQuery == null || rawQuery.isEmpty()) {
                matchCounter.setVisibility(View.GONE);
                updateNavIcons();
                return;
            }

            String queryLower = rawQuery.toLowerCase(Locale.ROOT);
            List<TextView> targets = collectNoteTextViews();

            for (TextView tv : targets) {
                CharSequence cs = tv.getText();
                if (cs == null || cs.length() == 0) {
                    continue;
                }
                String textLower = cs.toString().toLowerCase(Locale.ROOT);
                int idx = 0;
                int qLen = queryLower.length();
                while (idx <= textLower.length() - qLen) {
                    int found = textLower.indexOf(queryLower, idx);
                    if (found < 0) {
                        break;
                    }
                    matches.add(new Match(tv, found, found + qLen));
                    idx = found + qLen;
                }
            }

            if (!matches.isEmpty()) {
                activeIndex = 0;
                applyHighlights();
                scrollToActiveMatch();
            }
            updateCounterText();
            matchCounter.setVisibility(View.VISIBLE);
            updateNavIcons();
        }

    private void stepMatch(int delta) {
            if (matches.isEmpty()) {
                return;
            }
            int size = matches.size();
            activeIndex = ((activeIndex + delta) % size + size) % size;
            applyHighlights();
            scrollToActiveMatch();
            updateCounterText();
        }

    private void updateCounterText() {
            if (matches.isEmpty()) {
                matchCounter.setText("0");
            } else {
                matchCounter.setText((activeIndex + 1) + "/" + matches.size());
            }
        }

    private void applyHighlights() {
            clearHighlights();
            for (int i = 0; i < matches.size(); i++) {
                Match m = matches.get(i);
                CharSequence cs = m.view.getText();
                if (!(cs instanceof Editable)) {
                    continue;
                }
                Editable editable = (Editable) cs;
                if (m.end > editable.length()) {
                    continue;
                }
                int color = (i == activeIndex) ? COLOR_MATCH_ACTIVE : COLOR_MATCH_INACTIVE;
                editable.setSpan(new SearchHighlightSpan(color), m.start, m.end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                highlightedEditables.add(editable);
            }
        }

    private void clearHighlights() {
            for (Editable editable : highlightedEditables) {
                SearchHighlightSpan[] spans = editable.getSpans(0, editable.length(), SearchHighlightSpan.class);
                for (SearchHighlightSpan span : spans) {
                    editable.removeSpan(span);
                }
            }
            highlightedEditables.clear();
        }

    private void scrollToActiveMatch() {
            if (activeIndex < 0 || activeIndex >= matches.size()) {
                return;
            }
            final Match m = matches.get(activeIndex);
            final TextView tv = m.view;
            tv.post(new Runnable() {
                @Override
                public void run() {
                    Layout layout = tv.getLayout();
                    if (layout == null) {
                        return;
                    }
                    int line = layout.getLineForOffset(Math.min(m.start, tv.length()));
                    int lineTop = layout.getLineTop(line) + tv.getTotalPaddingTop();
                    int lineBottom = layout.getLineBottom(line) + tv.getTotalPaddingTop();

                    View scrollable = findScrollableAncestor(tv);
                    if (scrollable != null) {
                        int[] tvLoc = new int[2];
                        int[] scLoc = new int[2];
                        tv.getLocationInWindow(tvLoc);
                        scrollable.getLocationInWindow(scLoc);
                        int matchYInScrollable = (tvLoc[1] - scLoc[1]) + lineTop;
                        int targetY = Math.max(dp(context, 16), scrollable.getHeight() / 4);
                        int deltaY = matchYInScrollable - targetY;
                        if (Math.abs(deltaY) > dp(context, 8)) {
                            if (!trySmoothScrollBy(scrollable, deltaY)) {
                                tv.requestRectangleOnScreen(new Rect(0, lineTop, tv.getWidth(), lineBottom), false);
                            }
                        }
                    } else {
                        tv.requestRectangleOnScreen(new Rect(0, lineTop, tv.getWidth(), lineBottom), false);
                    }
                }
            });
        }

    private View findScrollableAncestor(View view) {
            ViewParent p = view.getParent();
            while (p instanceof View) {
                View v = (View) p;
                if (v.canScrollVertically(1) || v.canScrollVertically(-1)) {
                    return v;
                }
                if (v == rootContainer) {
                    break;
                }
                p = v.getParent();
            }
            return null;
        }

    private boolean trySmoothScrollBy(View scrollable, int deltaY) {
            try {
                Method m = scrollable.getClass().getMethod("smoothScrollBy", int.class, int.class);
                m.invoke(scrollable, 0, deltaY);
                return true;
            } catch (Throwable ignored) {
                return false;
            }
        }

    private List<TextView> collectNoteTextViews() {
            List<TextView> result = new ArrayList<>();
            View noteContent = rootContainer.findViewById(ID_EDITOR_LIST_VIEW);
            View searchRoot = noteContent != null ? noteContent : rootContainer;
            collectRecursive(searchRoot, result);
            return result;
        }

    private void collectRecursive(View view, List<TextView> out) {
        if (view == null || view == rowContainer || view == appBarView || view.getVisibility() != View.VISIBLE) {
            return;
        }
        if (view instanceof EditText) {
            out.add((TextView) view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectRecursive(group.getChildAt(i), out);
            }
        }
    }
}

/**
 * Lightweight canvas-drawn vector icons so no APK drawable IDs are required.
 */
private static final class VectorIconDrawable extends Drawable {
    static final int ICON_UP = 1;
    static final int ICON_DOWN = 2;
    static final int ICON_CLOSE = 3;

    private final int type;
    private final Paint paint;
    private final Path path = new Path();

    VectorIconDrawable(int type, int color) {
        this.type = type;
        this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.paint.setColor(color);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setStrokeJoin(Paint.Join.ROUND);
    }

    void setColor(int color) {
        paint.setColor(color);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float w = b.width();
        float h = b.height();
        float s = Math.min(w, h);
        if (s <= 0f) {
            return;
        }
        float cx = b.exactCenterX();
        float cy = b.exactCenterY();
        paint.setStrokeWidth(Math.max(2.5f, s * 0.11f));

        if (type == ICON_UP) {
            path.reset();
            path.moveTo(cx - s * 0.28f, cy + s * 0.12f);
            path.lineTo(cx, cy - s * 0.16f);
            path.lineTo(cx + s * 0.28f, cy + s * 0.12f);
            canvas.drawPath(path, paint);
        } else if (type == ICON_DOWN) {
            path.reset();
            path.moveTo(cx - s * 0.28f, cy - s * 0.12f);
            path.lineTo(cx, cy + s * 0.16f);
            path.lineTo(cx + s * 0.28f, cy - s * 0.12f);
            canvas.drawPath(path, paint);
        } else if (type == ICON_CLOSE) {
            float d = s * 0.25f;
            canvas.drawLine(cx - d, cy - d, cx + d, cy + d, paint);
            canvas.drawLine(cx + d, cy - d, cx - d, cy + d, paint);
        }
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}}
