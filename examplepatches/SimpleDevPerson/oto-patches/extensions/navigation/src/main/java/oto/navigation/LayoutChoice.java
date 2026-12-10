package oto.navigation;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

public final class LayoutChoice {
    private static final String TITLE = "Barra di navigazione e player";
    private static final String PREFS = "oto_navigation";
    private static final String KEY = "layout";
    private static final String COVER_GLOW = "cover_glow";
    private static final String FROSTED_NAVIGATION = "frosted_navigation";
    private static final int FLOATING_NAVIGATION = 0;
    private static final int MATERIAL = 1;
    private static final int FLOATING_PLAYER = 2;
    private static final String[] OPTIONS = {"Barra fluttuante", "Material 3 Expressive", "Barra e player fluttuanti"};
    private static final int SETTINGS_HEADING = 0x7f0d00ab;
    private static final int SETTINGS_ACTION = 0x7f0d00b3;
    private static final int SETTINGS_TOGGLE = 0x7f0d00b2;
    private static final int SETTINGS_MARGIN = 0x7f070047;
    private static final int CARD_SURFACE = 0x7f04017a;
    private static final int ROW_TITLE = 0x7f0a03c5;
    private static final int ROW_SUMMARY = 0x7f0a03c2;
    private static final int ROW_VALUE = 0x7f0a03c7;
    private static final int ROW_TOGGLE = 0x7f0a03c3;
    private static final int THEME_DIALOG = 0x7f0d0050;
    private static final int THEME_CARD = 0x7f0d00a7;
    private static final int DIALOG_TITLE = 0x7f0a01ec;
    private static final int DIALOG_DESCRIPTION = 0x7f0a01ea;
    private static final int THEME_LIST = 0x7f0a0393;
    private static final int THEME_FOOTER = 0x7f0a0320;
    private static final int PREVIEW_CARD = 0x7f0a0501;
    private static final int PREVIEW_FRAME = 0x7f0a0502;
    private static final int PREVIEW_IMAGE = 0x7f0a04ae;
    private static final int PREVIEW_LABEL = 0x7f0a06a6;
    private static final int DIALOG_BACKGROUND = 0x7f080200;
    private static final int DIALOG_ELEVATION = 0x7f07060b;
    private static final int COLOR_PRIMARY = 0x7f040167;
    private static final int COLOR_SURFACE = 0x7f040175;
    private static final String THEME_FRAGMENT = "com.piyush.music.fragments.theme.ThemeFragment";
    private static volatile int cachedLayout = -1;
    private static volatile Boolean cachedGlow;
    private static volatile Boolean cachedFrosted;

    private LayoutChoice() {}

    public static boolean useFloatingNavigation(View bar) {
        return layout(bar.getContext()) != MATERIAL;
    }

    static boolean useFloatingPlayer(View view) {
        return layout(view.getContext()) == FLOATING_PLAYER;
    }

    static boolean isNavigationOnly(Context context) {
        return layout(context) == FLOATING_NAVIGATION;
    }

    static boolean useCoverGlow(Context context) {
        Boolean enabled = cachedGlow;
        if (enabled == null) {
            enabled = preferences(context).getBoolean(COVER_GLOW, false);
            cachedGlow = enabled;
        }
        return enabled;
    }

    static boolean useFrostedNavigation(Context context) {
        Boolean enabled = cachedFrosted;
        if (enabled == null) {
            enabled = preferences(context).getBoolean(FROSTED_NAVIGATION, false);
            cachedFrosted = enabled;
        }
        return enabled;
    }

    public static void addThemeSection(LinearLayout page, Object fragment) {
        if (!THEME_FRAGMENT.equals(fragment.getClass().getName())) return;
        Context context = page.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        TextView heading = (TextView) inflater.inflate(SETTINGS_HEADING, page, false);
        heading.setText(TITLE);
        heading.setAccessibilityHeading(true);
        page.addView(heading);

        LinearLayout group = new LinearLayout(context);
        group.setOrientation(LinearLayout.VERTICAL);
        // The reused Oto layouts share switch IDs with the native theme settings.
        group.setSaveFromParentEnabled(false);
        GradientDrawable surface = new GradientDrawable();
        surface.setCornerRadius(24 * context.getResources().getDisplayMetrics().density);
        TypedArray attributes = context.obtainStyledAttributes(new int[]{CARD_SURFACE});
        try {
            surface.setColor(attributes.getColor(0, Color.TRANSPARENT));
        } finally {
            attributes.recycle();
        }
        group.setBackground(surface);
        group.setClipToOutline(true);
        int margin = context.getResources().getDimensionPixelSize(SETTINGS_MARGIN);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMarginStart(margin);
        params.setMarginEnd(margin);
        page.addView(group, params);

        View row = inflater.inflate(SETTINGS_ACTION, group, false);
        ((TextView) row.findViewById(ROW_TITLE)).setText("Layout");
        row.findViewById(ROW_SUMMARY).setVisibility(View.GONE);
        TextView value = row.findViewById(ROW_VALUE);
        value.setText(OPTIONS[layout(context)]);
        row.setOnClickListener(view -> showLayoutDialog(context, value));
        group.addView(row);

        addToggle(inflater, group, "Glow del mini player", "Usa i colori della copertina del brano",
                useCoverGlow(context), (button, checked) -> {
            preferences(context).edit().putBoolean(COVER_GLOW, checked).apply();
            cachedGlow = checked;
            MiniPlayerGlow.preferenceChanged();
        });
        addToggle(inflater, group, "Vetro satinato della barra", "Applica il vetro satinato ai layout con barra fluttuante",
                useFrostedNavigation(context), (button, checked) -> {
            preferences(context).edit().putBoolean(FROSTED_NAVIGATION, checked).apply();
            cachedFrosted = checked;
            Activity activity = activity(context);
            if (activity != null) FloatingNavigation.frostedChanged(activity);
        });
    }

    private static void showLayoutDialog(Context context, TextView value) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View content = inflater.inflate(THEME_DIALOG, null);
        ((TextView) content.findViewById(DIALOG_TITLE)).setText(TITLE);
        content.findViewById(DIALOG_DESCRIPTION).setVisibility(View.GONE);
        content.findViewById(THEME_FOOTER).setVisibility(View.GONE);

        View originalList = content.findViewById(THEME_LIST);
        ViewGroup parent = (ViewGroup) originalList.getParent();
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setPaddingRelative(originalList.getPaddingStart(), 0, originalList.getPaddingEnd(), 0);
        scroll.setClipToPadding(false);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        ViewGroup.LayoutParams listParams = originalList.getLayoutParams();
        int listIndex = parent.indexOfChild(originalList);
        parent.removeViewAt(listIndex);
        parent.addView(scroll, listIndex, listParams);
        LinearLayout cards = new LinearLayout(context);
        scroll.addView(cards, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        int surface;
        int primary;
        int onSurface;
        TypedArray colors = context.obtainStyledAttributes(new int[]{
                android.R.attr.textColorPrimary, COLOR_PRIMARY, COLOR_SURFACE
        });
        try {
            onSurface = colors.getColor(0, Color.BLACK);
            primary = colors.getColor(1, onSurface);
            surface = colors.getColor(2, Color.BLACK);
        } finally {
            colors.recycle();
        }
        float density = context.getResources().getDisplayMetrics().density;
        float elevation = context.getResources().getDimension(DIALOG_ELEVATION);
        Drawable background = context.getDrawable(DIALOG_BACKGROUND).mutate();
        Dialog dialog = createLayoutDialog(context, content, background, surface, elevation);
        int selected = layout(context);
        View selectedCard = null;
        for (int index = 0; index < OPTIONS.length; index++) {
            int choice = index;
            boolean checked = choice == selected;
            View card = inflater.inflate(THEME_CARD, cards, false);
            TextView label = card.findViewById(PREVIEW_LABEL);
            label.setMaxLines(2);
            label.setText(OPTIONS[choice]);
            View image = card.findViewById(PREVIEW_IMAGE);
            image.setVisibility(View.GONE);
            FrameLayout frame = card.findViewById(PREVIEW_FRAME);
            frame.addView(new LayoutPreview(context, choice != MATERIAL, choice == FLOATING_PLAYER,
                    surface, primary, onSurface), 0, new FrameLayout.LayoutParams(-1, -1));
            if (checked) {
                setPreviewStroke(card.findViewById(PREVIEW_CARD), Math.round(2 * density), primary);
                selectedCard = card;
            }
            card.setFocusable(true);
            card.setContentDescription(OPTIONS[choice]);
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            card.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(RadioButton.class.getName());
                    info.setCheckable(true);
                    info.setChecked(checked);
                }
            });
            card.setOnClickListener(view -> {
                dialog.dismiss();
                if (choice == layout(context)) return;
                preferences(context).edit().putInt(KEY, choice).apply();
                cachedLayout = choice;
                value.setText(OPTIONS[choice]);
                Activity activity = activity(context);
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) activity.recreate();
            });
            if (choice == OPTIONS.length - 1) {
                ((LinearLayout.LayoutParams) card.getLayoutParams()).setMarginEnd(0);
            }
            cards.addView(card);
        }
        if (selectedCard != null && selected != 0) {
            View current = selectedCard;
            scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    view.removeOnLayoutChangeListener(this);
                    Rect bounds = new Rect(0, 0, current.getWidth(), current.getHeight());
                    current.requestRectangleOnScreen(bounds, true);
                }
            });
        }
        dialog.show();
    }

    // FloatingNavigationPatch connects these methods to Oto's dialog builder and MaterialCardView.
    private static Dialog createLayoutDialog(Context context, View content, Drawable background,
                                             int surface, float elevation) {
        throw new AssertionError("Manca il collegamento al popup di Oto");
    }

    private static void setPreviewStroke(View card, int width, int color) {}

    private static void addToggle(LayoutInflater inflater, LinearLayout group, String title, String summary,
                                  boolean enabled, CompoundButton.OnCheckedChangeListener listener) {
        View row = inflater.inflate(SETTINGS_TOGGLE, group, false);
        ((TextView) row.findViewById(ROW_TITLE)).setText(title);
        ((TextView) row.findViewById(ROW_SUMMARY)).setText(summary);
        CompoundButton toggle = row.findViewById(ROW_TOGGLE);
        toggle.setContentDescription(title);
        toggle.setChecked(enabled);
        toggle.setOnCheckedChangeListener(listener);
        row.setOnClickListener(view -> toggle.toggle());
        group.addView(row);
    }

    private static int layout(Context context) {
        if (cachedLayout >= 0) return cachedLayout;
        int selected = preferences(context).getInt(KEY, FLOATING_NAVIGATION);
        cachedLayout = selected >= 0 && selected < OPTIONS.length ? selected : FLOATING_NAVIGATION;
        return cachedLayout;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
