package app.template.extension.settings;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentActivity;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import app.template.extension.trivia.ImdbTrivia;

/** Temporary controls drawn beside the content of a real film page. */
public final class FilmSectionsEditor {
    private static final String FILM = "https://letterboxd.com/film/the-matrix/";
    private static final String MOVE_UP = "morphe.film.editor.up";
    private static final String MOVE_DOWN = "morphe.film.editor.down";
    private static final String TABS_TAG = "morphe.film.editor.tabs";
    private static Session current;

    private FilmSectionsEditor() {}

    private static final class Session {
        final Set<String> hiddenSections = new HashSet<>();
        final Set<String> hiddenTabs = new HashSet<>();
        final List<String> initialSectionOrder = FilmSections.sectionOrder();
        final List<String> initialTabOrder = FilmSections.tabOrder();
        final List<String> sectionOrder = new ArrayList<>(initialSectionOrder);
        final List<String> tabOrder = new ArrayList<>(initialTabOrder);
        final int accent;
        final Set<String> initialSections;
        final Set<String> initialTabs;
        final Set<View> controls = new HashSet<>();
        final Map<View, Float> originalAlphas = new IdentityHashMap<>();
        final Map<Toolbar, ToolbarState> toolbars = new IdentityHashMap<>();
        View bottomNav;
        int bottomNavVisibility;
        OnBackPressedCallback backCallback;
        View doneButton;
        Session(Context context) {
            accent = 0xFF000000 | AccentPresets.previewColor(context,
                    Prefs.getString(Prefs.KEY_THEME_ACCENT, AccentPresets.defaultAccent(context)),
                    Prefs.getString(Prefs.KEY_THEME_ACCENT_HEX, ""));
            for (String key : FilmSections.SECTION_KEYS)
                if (!FilmSections.sectionShown(key)) hiddenSections.add(key);
            for (String key : FilmSections.TAB_KEYS)
                if (!FilmSections.tabShown(key)) hiddenTabs.add(key);
            initialSections = new HashSet<>(hiddenSections);
            initialTabs = new HashSet<>(hiddenTabs);
        }

        void previewVisibility(View view, boolean hidden) {
            float originalAlpha = originalAlphas.computeIfAbsent(view, View::getAlpha);
            view.setAlpha(hidden ? originalAlpha * 0.35f : originalAlpha);
        }
    }

    private static final class ToolbarState {
        final CharSequence title;
        final CharSequence subtitle;

        ToolbarState(Toolbar toolbar) {
            title = toolbar.getTitle();
            subtitle = toolbar.getSubtitle();
        }
    }

    public static void open(Context context) {
        Prefs.load(context);
        current = new Session(context);
        Intent film = new Intent(Intent.ACTION_VIEW, Uri.parse(FILM));
        film.setClassName(context, "com.letterboxd.letterboxd.MainActivity");
        film.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        try {
            context.startActivity(film);
        } catch (RuntimeException error) {
            current = null;
            Toast.makeText(context, "Could not open the preview film", Toast.LENGTH_SHORT).show();
        }
    }

    public static boolean active() { return current != null; }

    static List<String> draftTabOrder() {
        return current == null ? null : current.tabOrder;
    }

    static String rowTag(String key) {
        return "morphe.film.editor." + key;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static TextView text(Context context, String value, int sp, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(SurfaceColors.primaryText(context));
        if (bold) view.setTypeface(view.getTypeface(), Typeface.BOLD);
        return view;
    }

    private static GradientDrawable panel(Context context, int accent) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(SurfaceColors.filmEditorSurface(context));
        background.setCornerRadius(dp(context, 8));
        background.setStroke(dp(context, 1), SurfaceColors.filmEditorBorder(context));
        return background;
    }

    private static ColorStateList checkColors(int accent) {
        return new ColorStateList(new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { accent, 0xFF99AABB });
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            Context next = ((ContextWrapper) context).getBaseContext();
            if (next == context) break;
            context = next;
        }
        return context instanceof Activity ? (Activity) context : null;
    }

    private static void finish(View root, Session session, boolean save) {
        if (current != session) return;
        if (save) FilmSections.save(session.hiddenSections, session.hiddenTabs,
                session.sectionOrder, session.tabOrder);
        current = null;
        for (View control : session.controls) {
            if (control.getParent() instanceof ViewGroup)
                ((ViewGroup) control.getParent()).removeView(control);
        }
        session.originalAlphas.forEach(View::setAlpha);
        if (session.backCallback != null) session.backCallback.remove();
        if (session.bottomNav != null) session.bottomNav.setVisibility(session.bottomNavVisibility);
        Activity owner = activity(root.getContext());
        session.toolbars.forEach((toolbar, state) -> {
            toolbar.setTitle(state.title);
            toolbar.setSubtitle(state.subtitle);
            if (owner instanceof FragmentActivity)
                toolbar.setNavigationOnClickListener(v ->
                        ((FragmentActivity) owner).getOnBackPressedDispatcher().onBackPressed());
        });
        if (owner != null) {
            // Remove the preview from Letterboxd's navigation stack before bringing Mods forward.
            if (owner instanceof FragmentActivity)
                ((FragmentActivity) owner).getOnBackPressedDispatcher().onBackPressed();
            Intent settings = new Intent(owner, ModSettingsActivity.class);
            settings.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            owner.startActivity(settings);
        }
    }

    private static void requestCancel(View root, Session session) {
        if (current != session) return;
        if (session.hiddenSections.equals(session.initialSections)
                && session.hiddenTabs.equals(session.initialTabs)
                && session.sectionOrder.equals(session.initialSectionOrder)
                && session.tabOrder.equals(session.initialTabOrder)) {
            finish(root, session, false);
            return;
        }
        ModDialog.show(root.getContext(), "Discard film page changes?",
                "Your unsaved film page changes will be lost.",
                "Discard", () -> finish(root, session, false),
                "Keep editing", null);
    }

    private static void ensureChrome(View root, LinearLayout page, Session session) {
        Activity owner = activity(root.getContext());
        if (owner == null) return;
        int navId = owner.getResources().getIdentifier("bottom_navigation", "id", owner.getPackageName());
        View nav = navId == 0 ? null : owner.findViewById(navId);
        if (nav != null) {
            if (session.bottomNav == null) {
                session.bottomNav = nav;
                session.bottomNavVisibility = nav.getVisibility();
            }
            if (nav.getVisibility() != View.GONE) nav.setVisibility(View.GONE);
        }
        int toolbarId = root.getResources().getIdentifier("toolbar", "id", root.getContext().getPackageName());
        View host = toolbarId == 0 ? null : root.findViewById(toolbarId);
        if (host instanceof Toolbar) {
            Toolbar toolbar = (Toolbar) host;
            if (!session.toolbars.containsKey(toolbar)) {
                session.toolbars.put(toolbar, new ToolbarState(toolbar));
                toolbar.setNavigationOnClickListener(v -> requestCancel(root, session));
            }
            if (!"Edit film page".equals(String.valueOf(toolbar.getTitle()))) toolbar.setTitle("Edit film page");
            if (!"The Matrix".equals(String.valueOf(toolbar.getSubtitle()))) toolbar.setSubtitle("The Matrix");
        }
        if (session.backCallback == null && owner instanceof FragmentActivity) {
            session.backCallback = new OnBackPressedCallback(true) {
                @Override public void handleOnBackPressed() { requestCancel(root, session); }
            };
            ((FragmentActivity) owner).getOnBackPressedDispatcher().addCallback(session.backCallback);
        }
        ViewGroup decor = owner.findViewById(android.R.id.content);
        if (decor instanceof FrameLayout && session.doneButton == null) {
            FrameLayout button = new FrameLayout(owner);
            button.setContentDescription("Done");
            button.setFocusable(true);
            button.setClickable(true);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(session.accent);
            button.setBackground(circle);
            button.setElevation(dp(owner, 8));
            ImageView check = new ImageView(owner);
            int drawable = owner.getResources().getIdentifier("check", "drawable", owner.getPackageName());
            if (drawable != 0) check.setImageResource(drawable);
            check.setColorFilter(AccentPresets.readableText(0xFFFFFFFF, session.accent));
            check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams icon = new FrameLayout.LayoutParams(dp(owner, 28), dp(owner, 28), Gravity.CENTER);
            button.addView(check, icon);
            button.setOnClickListener(v -> finish(root, session, true));
            FrameLayout.LayoutParams position = new FrameLayout.LayoutParams(dp(owner, 56), dp(owner, 56),
                    Gravity.END | Gravity.BOTTOM);
            position.rightMargin = dp(owner, 20);
            WindowInsets insets = decor.getRootWindowInsets();
            int bottomInset = insets == null ? 0 : insets.getSystemWindowInsetBottom();
            position.bottomMargin = dp(owner, 20) + bottomInset;
            decor.addView(button, position);
            session.doneButton = button;
            session.controls.add(button);
            View spacer = new View(owner);
            page.addView(spacer, new LinearLayout.LayoutParams(-1, dp(owner, 96) + bottomInset));
            session.controls.add(spacer);
        }
    }

    private static LinearLayout control(Context context, Session session, String key, String label,
                                        Set<String> hidden, boolean tab) {
        LinearLayout container = new LinearLayout(context);
        session.controls.add(container);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setTag(rowTag(key));
        container.setBackground(panel(context, session.accent));
        CheckBox choice = new CheckBox(context);
        choice.setText(label);
        int labelStyle = context.getResources().getIdentifier("TextAppearance.Letterboxd.LabelLarge",
                "style", context.getPackageName());
        if (labelStyle != 0) choice.setTextAppearance(labelStyle);
        else choice.setTextSize(14);
        choice.setTextColor(SurfaceColors.primaryText(context));
        choice.setMinHeight(dp(context, 48));
        choice.setPadding(dp(context, 8), 0, dp(context, 8), 0);
        choice.setButtonTintList(checkColors(session.accent));
        choice.setChecked(!hidden.contains(key));
        choice.setOnCheckedChangeListener((button, checked) -> {
            if (tab && !checked && visibleTabs(session) == 1) {
                button.setChecked(true);
                Toast.makeText(context, "Keep at least one detail tab", Toast.LENGTH_SHORT).show();
                return;
            }
            if (checked) hidden.remove(key); else hidden.add(key);
            View page = container.getRootView();
            FilmSections.refreshEditor(page);
        });
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.addView(choice, new LinearLayout.LayoutParams(0, -2, 1f));
        List<String> order = tab ? session.tabOrder : session.sectionOrder;
        actions.addView(moveButton(container, order, key, label, true));
        actions.addView(moveButton(container, order, key, label, false));
        container.addView(actions, new LinearLayout.LayoutParams(-1, -2));
        TextView empty = text(context, "No content for this film", 13, false);
        empty.setTextColor(SurfaceColors.secondaryText(context));
        empty.setPadding(dp(context, 16), 0, dp(context, 16), dp(context, 12));
        empty.setTag("morphe.film.editor.empty");
        empty.setVisibility(View.GONE);
        container.addView(empty);
        return container;
    }

    private static View moveButton(View row, List<String> order, String key, String label, boolean up) {
        Context context = row.getContext();
        ImageView button = new ImageView(context);
        button.setTag(up ? MOVE_UP : MOVE_DOWN);
        button.setContentDescription("Move " + label + (up ? " up" : " down"));
        button.setImageDrawable(Glyphs.chevron(SurfaceColors.primaryText(context),
                context.getResources().getDisplayMetrics().density, up));
        button.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 12));
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));
        button.setFocusable(true);
        android.util.TypedValue ripple = new android.util.TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true))
            button.setBackgroundResource(ripple.resourceId);
        button.setOnClickListener(v -> {
            ViewGroup parent = (ViewGroup) row.getParent();
            if (parent == null) return;
            int neighbor = neighbor(parent, order, key, up ? -1 : 1);
            if (neighbor < 0) return;
            Collections.swap(order, order.indexOf(key), neighbor);
            FilmSections.refreshEditor(row.getRootView());
            row.post(() -> row.requestRectangleOnScreen(new Rect(0, 0, row.getWidth(), row.getHeight()), false));
        });
        return button;
    }

    private static int neighbor(ViewGroup parent, List<String> order, String key, int step) {
        for (int i = order.indexOf(key) + step; i >= 0 && i < order.size(); i += step) {
            View row = parent.findViewWithTag(rowTag(order.get(i)));
            if (row != null && row.getParent() == parent) return i;
        }
        return -1;
    }

    private static void updateArrows(ViewGroup parent, List<String> order) {
        for (String key : order) {
            View row = parent.findViewWithTag(rowTag(key));
            if (row == null || row.getParent() != parent) continue;
            setArrowEnabled(row.findViewWithTag(MOVE_UP), neighbor(parent, order, key, -1) >= 0);
            setArrowEnabled(row.findViewWithTag(MOVE_DOWN), neighbor(parent, order, key, 1) >= 0);
        }
    }

    private static void setArrowEnabled(View button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.35f);
    }

    private static int visibleTabs(Session session) {
        int count = 0;
        for (String key : FilmSections.TAB_KEYS)
            if (ImdbTrivia.tabAvailable(key) && !session.hiddenTabs.contains(key)) count++;
        return count;
    }

    private static LinearLayout.LayoutParams controlParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.leftMargin = dp(context, 16);
        params.rightMargin = dp(context, 16);
        params.bottomMargin = dp(context, 4);
        return params;
    }

    public static void applyPage(View root) {
        Session session = current;
        if (session == null) return;
        int contentId = root.getResources().getIdentifier("film_content", "id", root.getContext().getPackageName());
        View content = contentId == 0 ? null : root.findViewById(contentId);
        if (!(content instanceof LinearLayout) || !content.isShown()) return;
        LinearLayout page = (LinearLayout) content;
        ensureChrome(root, page, session);
        FilmSections.ratingsSlot(page, true);
        for (int i = 0; i < FilmSections.SECTION_KEYS.length; i++) {
            String key = FilmSections.SECTION_KEYS[i];
            View section = FilmSections.sectionView(page, key);
            if (section == null || section.getParent() != page) continue;
            LinearLayout row = (LinearLayout) page.findViewWithTag(rowTag(key));
            if (row == null) {
                row = control(root.getContext(), session, key, FilmSections.SECTION_LABELS[i],
                        session.hiddenSections, false);
                page.addView(row, page.indexOfChild(section), controlParams(root.getContext()));
            }
            boolean present = section.getVisibility() == View.VISIBLE && section instanceof ViewGroup
                    && ((ViewGroup) section).getChildCount() > 0;
            if ("wheretowatch".equals(key)) {
                ViewGroup watchContent = HideSections.watchContent(section);
                if (watchContent != null) {
                    HideSections.refreshWhereToWatch(watchContent);
                    session.previewVisibility(watchContent.getChildAt(0), session.hiddenSections.contains(key));
                    session.previewVisibility(watchContent.getChildAt(1), session.hiddenSections.contains(key));
                    present = watchContent.getVisibility() == View.VISIBLE
                            && watchContent.getChildAt(1).getVisibility() == View.VISIBLE;
                }
            } else {
                session.previewVisibility(section, session.hiddenSections.contains(key));
            }
            View empty = row.findViewWithTag("morphe.film.editor.empty");
            if (empty != null) {
                empty.setVisibility(present ? View.GONE : View.VISIBLE);
                empty.setAlpha(session.hiddenSections.contains(key) ? 0.35f : 1f);
            }
        }
        FilmSections.reorderPage(page, session.sectionOrder, true);
        updateArrows(page, session.sectionOrder);
    }

    public static void applyTabs(View root, TabLayout tabs) {
        Session session = current;
        if (session == null || !(root instanceof LinearLayout) || !root.isShown()) return;
        LinearLayout details = (LinearLayout) root;
        LinearLayout controls = (LinearLayout) details.findViewWithTag(TABS_TAG);
        if (controls == null) {
            controls = new LinearLayout(root.getContext());
            session.controls.add(controls);
            controls.setTag(TABS_TAG);
            controls.setOrientation(LinearLayout.VERTICAL);
            TextView heading = text(root.getContext(), "DETAIL TABS", 13, true);
            heading.setTextColor(SurfaceColors.secondaryText(root.getContext()));
            heading.setPadding(dp(root.getContext(), 16), dp(root.getContext(), 12), 0, dp(root.getContext(), 4));
            controls.addView(heading);
            for (int i = 0; i < FilmSections.TAB_KEYS.length; i++) {
                String key = FilmSections.TAB_KEYS[i];
                if (!ImdbTrivia.tabAvailable(key)) continue;
                controls.addView(control(root.getContext(), session, key, FilmSections.TAB_LABELS[i],
                        session.hiddenTabs, true), controlParams(root.getContext()));
            }
            details.addView(controls, Math.min(1, details.getChildCount()),
                    new LinearLayout.LayoutParams(-1, -2));
        }
        if (!(tabs.getChildAt(0) instanceof ViewGroup)) return;
        ViewGroup strip = (ViewGroup) tabs.getChildAt(0);
        Set<String> present = new HashSet<>();
        for (int i = 0; i < tabs.getTabCount() && i < strip.getChildCount(); i++) {
            TabLayout.Tab tab = tabs.getTabAt(i);
            String key = tab == null ? "" : FilmSections.tabKey(tab);
            present.add(key);
            session.previewVisibility(strip.getChildAt(i), session.hiddenTabs.contains(key));
        }
        List<View> orderedControls = new ArrayList<>();
        orderedControls.add(controls.getChildAt(0)); // Heading
        for (String key : session.tabOrder) {
            View row = controls.findViewWithTag(rowTag(key));
            if (row != null) orderedControls.add(row);
            View empty = row == null ? null : row.findViewWithTag("morphe.film.editor.empty");
            if (empty != null) {
                empty.setVisibility(present.contains(key) ? View.GONE : View.VISIBLE);
                empty.setAlpha(session.hiddenTabs.contains(key) ? 0.35f : 1f);
            }
        }
        FilmSections.orderChildren(controls, orderedControls);
        updateArrows(controls, session.tabOrder);
    }
}
