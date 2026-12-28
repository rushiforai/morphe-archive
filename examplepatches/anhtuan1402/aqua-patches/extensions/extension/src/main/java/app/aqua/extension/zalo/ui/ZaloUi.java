package app.aqua.extension.zalo.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.aqua.extension.glass.MaterialSwitch;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/** Zalo-styled view builders shared by Aqua inline settings. */
public final class ZaloUi {
    private ZaloUi() { }

    private static final int BLUE = 0xFF0068FF;
    private static final int BLUE_DARK = 0xFF3D8BFF;
    private static final int GROUP_BLUE = 0xFF1255B8;
    private static final int DIVIDER = 0xFFE9EAEC;
    private static final int SECTION = 0xFFF2F3F5;

    private static final int ROW_TITLE_KEY = 0x7E5A5001;
    private static final int ROW_DIVIDER_KEY = 0x7E5A5002;
    private static final int ROW_ANIMATOR_KEY = 0x7E5A5003;
    private static final int ROW_ICON_KEY = 0x7E5A5004;

    private static final Set<Drawable> ZDS_ICONS = Collections.synchronizedSet(
        Collections.newSetFromMap(new WeakHashMap<>()));

    private static final int CHILD_SLIDE_DP = 12;
    private static final long CHILD_ANIMATION_MS = 200;

    public static int dp(Context context, int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
            context.getResources().getDisplayMetrics());
    }

    public static boolean isDarkMode(Context context) {
        int attr = context.getResources().getIdentifier("themeId", "attr", context.getPackageName());
        if (attr != 0) {
            TypedValue value = new TypedValue();
            if (context.getTheme().resolveAttribute(attr, value, true)
                && value.type >= TypedValue.TYPE_FIRST_INT
                && value.type <= TypedValue.TYPE_LAST_INT) {
                return value.data == 1;
            }
        }
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
    }

    public static boolean isDarkMode(Context context, View reference) {
        if (isDarkMode(context)) return true;
        TextView nativeLabel = findTextView(reference);
        if (nativeLabel == null) return false;
        int color = nativeLabel.getCurrentTextColor();
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        return (red * 299 + green * 587 + blue * 114) / 1000 > 180;
    }

    private static TextView findTextView(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            TextView text = findTextView(group.getChildAt(index));
            if (text != null) return text;
        }
        return null;
    }

    private static int themeColor(Context context, int attribute, int fallback) {
        TypedValue color = new TypedValue();
        if (!context.getTheme().resolveAttribute(attribute, color, true)) return fallback;
        try {
            return color.resourceId != 0
                ? context.getColorStateList(color.resourceId).getDefaultColor() : color.data;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static int resourceColor(Context context, String name, int fallback) {
        int resourceId = context.getResources().getIdentifier(name, "color", context.getPackageName());
        if (resourceId == 0) return fallback;
        try {
            return context.getColorStateList(resourceId).getDefaultColor();
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    public static int surfaceColor(Context context, boolean darkMode) {
        if (darkMode) return attrColor(context, "layer_background", 0xFF121212);
        return resourceColor(context, "ui_background",
            themeColor(context, android.R.attr.colorBackground, 0xFFFFFFFF));
    }

    public static int sectionColor(Context context, boolean darkMode) {
        return darkMode ? attrColor(context, "surface_background", 0xFF1E1E1E) : SECTION;
    }

    public static int dividerColor(Context context, boolean darkMode) {
        return darkMode ? attrColor(context, "divider_01", 0xFF303030) : DIVIDER;
    }

    public static int textColor(Context context, boolean darkMode) {
        return darkMode ? 0xFFFFFFFF
            : resourceColor(context, "list_item_title",
                themeColor(context, android.R.attr.textColorPrimary, 0xFF222222));
    }

    public static TextView label(Context context, String value, boolean darkMode) {
        TextView text;
        try {
            Constructor<?> constructor = Class.forName("com.zing.zalo.ui.widget.RobotoTextView")
                .getConstructor(Context.class);
            text = (TextView) constructor.newInstance(context);
        } catch (ReflectiveOperationException | ClassCastException | SecurityException ignored) {
            text = new TextView(context);
        }
        text.setText(value);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        text.setTextColor(textColor(context, darkMode));
        text.setGravity(Gravity.CENTER_VERTICAL);
        return text;
    }

    private static View row(Context context, String title, Drawable icon, boolean darkMode, TextView nativeTitle) {
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setBackgroundColor(surfaceColor(context, darkMode));
        LinearLayout content = new LinearLayout(context);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
            content.setBackgroundResource(ripple.resourceId);
        }
        if (icon != null) {
            View leading = new View(context);
            leading.setBackground(icon);
            LinearLayout.LayoutParams leadingParams = new LinearLayout.LayoutParams(dp(context, 24), dp(context, 24));
            leadingParams.rightMargin = dp(context, 18);
            content.addView(leading, leadingParams);
            wrapper.setTag(ROW_ICON_KEY, leading);
        }
        TextView text = nativeTitle == null ? label(context, title, darkMode) : new TextView(context);
        if (nativeTitle != null) {
            text.setText(title);
            text.setTextSize(TypedValue.COMPLEX_UNIT_PX, nativeTitle.getTextSize());
            text.setTypeface(nativeTitle.getTypeface());
            text.setTextColor(nativeTitle.getTextColors());
            text.setGravity(Gravity.CENTER_VERTICAL);
        }
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        content.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        wrapper.setTag(ROW_TITLE_KEY, text);
        wrapper.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 56)));
        View divider = new View(context);
        divider.setBackgroundColor(dividerColor(context, darkMode));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 1));
        dividerParams.leftMargin = dp(context, icon == null ? 16 : 58);
        wrapper.addView(divider, dividerParams);
        wrapper.setTag(ROW_DIVIDER_KEY, divider);
        content.setOnClickListener(view -> wrapper.performClick());
        return wrapper;
    }

    public static void addSectionSpacer(LinearLayout list, Context context, boolean darkMode) {
        View spacer = new View(context);
        spacer.setBackgroundColor(sectionColor(context, darkMode));
        list.addView(spacer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 8)));
    }

    public static void addGroup(LinearLayout list, Context context, String title, boolean darkMode) {
        addGroup(list, context, title, darkMode, true);
    }

    public static void addGroup(LinearLayout list, Context context, String title, boolean darkMode, boolean topSpacer) {
        if (topSpacer) addSectionSpacer(list, context, darkMode);
        TextView heading = label(context, title, darkMode);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        heading.setTextColor(groupColor(darkMode));
        heading.setPadding(dp(context, 16), 0, 0, 0);
        heading.setBackgroundColor(surfaceColor(context, darkMode));
        list.addView(heading, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 48)));
    }

    public static void setRowTitle(View row, String title) {
        Object label = row.getTag(ROW_TITLE_KEY);
        if (label instanceof TextView) ((TextView) label).setText(title);
    }

    public static View navigationRow(LinearLayout list, Context context, String title, String icon,
                                     boolean darkMode, TextView nativeTitle, View.OnClickListener onClick) {
        View wrapper = row(context, title, zdsIcon(context, icon, darkMode), darkMode, nativeTitle);
        LinearLayout content = (LinearLayout) ((ViewGroup) wrapper).getChildAt(0);
        Drawable chevron = zdsIconTinted(context, "chevron_right", secondaryText(darkMode));
        if (chevron != null) {
            View trailing = new View(context);
            trailing.setBackground(chevron);
            LinearLayout.LayoutParams trailingParams = new LinearLayout.LayoutParams(dp(context, 20), dp(context, 20));
            trailingParams.leftMargin = dp(context, 12);
            content.addView(trailing, trailingParams);
        }
        wrapper.setOnClickListener(onClick);
        list.addView(wrapper);
        return wrapper;
    }

    public static View toggleRow(LinearLayout list, Context context, String title, String icon, boolean checked,
                                 boolean darkMode, TextView nativeTitle,
                                 CompoundButton.OnCheckedChangeListener listener) {
        return switchRow(list, context, title, zdsIcon(context, icon, darkMode), checked, darkMode, nativeTitle, listener);
    }

    public static LinearLayout linkedRows(LinearLayout list, Context context, boolean darkMode) {
        LinkedRows group = new LinkedRows(context, accentColor(darkMode), darkMode);
        list.addView(group, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return group;
    }

    private static final class LinkedRows extends LinearLayout {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path bar = new Path();
        private final RectF bounds = new RectF();
        private final boolean darkMode;
        private boolean linked;

        LinkedRows(Context context, int color, boolean darkMode) {
            super(context);
            this.darkMode = darkMode;
            setOrientation(VERTICAL);
            paint.setColor(color);
        }

        @Override
        public void onViewAdded(View child) {
            super.onViewAdded(child);
            if (indexOfChild(child) >= 1) styleChildRow(child, darkMode);
        }

        void setLinked(boolean value) {
            if (linked == value) return;
            linked = value;
            invalidate();
        }

        @Override
        protected void dispatchDraw(Canvas canvas) {
            super.dispatchDraw(canvas);
            int inset = dp(getContext(), 10);
            if (!linked || getHeight() <= inset * 2) return;
            float width = dp(getContext(), 3);
            bounds.set(0, inset, width, getHeight() - inset);
            bar.reset();
            bar.addRoundRect(bounds, new float[]{0, 0, width, width, width, width, 0, 0}, Path.Direction.CW);
            canvas.drawPath(bar, paint);
        }
    }

    private static void styleChildRow(View row, boolean darkMode) {
        Object title = row.getTag(ROW_TITLE_KEY);
        if (!(title instanceof View) || !(((View) title).getParent() instanceof ViewGroup)) return;
        Context context = row.getContext();
        ViewGroup content = (ViewGroup) ((View) title).getParent();
        content.setPadding(dp(context, 58), content.getPaddingTop(), content.getPaddingRight(),
            content.getPaddingBottom());
        Object icon = row.getTag(ROW_ICON_KEY);
        if (!(icon instanceof View)) return;
        View leading = (View) icon;
        ViewGroup.LayoutParams params = leading.getLayoutParams();
        if (params != null) {
            params.width = dp(context, 20);
            params.height = dp(context, 20);
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) params).rightMargin = dp(context, 14);
            }
            leading.setLayoutParams(params);
        }
        Drawable drawable = leading.getBackground();
        if (drawable != null && ZDS_ICONS.contains(drawable)) drawable.setTint(secondaryText(darkMode));
    }

    public static void setChildRowVisible(LinearLayout list, View row, boolean visible, boolean animate) {
        Object running = row.getTag(ROW_ANIMATOR_KEY);
        row.setTag(ROW_ANIMATOR_KEY, null);
        if (running instanceof ValueAnimator) ((ValueAnimator) running).cancel();
        boolean shown = row.getVisibility() == View.VISIBLE;
        ViewGroup host = row.getParent() instanceof ViewGroup ? (ViewGroup) row.getParent() : list;
        int width = host.getWidth() - host.getPaddingLeft() - host.getPaddingRight();
        if (!animate || width <= 0 || !row.isAttachedToWindow() || (running == null && shown == visible)) {
            settleChildRow(list, row, visible);
            return;
        }
        float slide = -dp(row.getContext(), CHILD_SLIDE_DP);
        ViewGroup.LayoutParams params = row.getLayoutParams();
        int startHeight = shown ? (params.height >= 0 ? params.height : row.getHeight()) : 0;
        float startAlpha = shown ? row.getAlpha() : 0f;
        float startShift = shown ? childShift(row) : slide;
        int endHeight = 0;
        if (visible) {
            row.setVisibility(View.VISIBLE);
            trimGroupDividers(list);
            row.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            endHeight = row.getMeasuredHeight();
        }
        float endAlpha = visible ? 1f : 0f;
        float endShift = visible ? 0f : slide;
        params.height = startHeight;
        row.setLayoutParams(params);
        row.setAlpha(startAlpha);
        setChildShift(row, startShift);
        int targetHeight = endHeight;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(CHILD_ANIMATION_MS);
        animator.setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f));
        animator.addUpdateListener(animation -> {
            float fraction = (float) animation.getAnimatedValue();
            ViewGroup.LayoutParams current = row.getLayoutParams();
            current.height = Math.round(startHeight + (targetHeight - startHeight) * fraction);
            row.setLayoutParams(current);
            row.setAlpha(startAlpha + (endAlpha - startAlpha) * fraction);
            setChildShift(row, startShift + (endShift - startShift) * fraction);
        });
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (cancelled) return;
                row.setTag(ROW_ANIMATOR_KEY, null);
                settleChildRow(list, row, visible);
            }
        });
        row.setTag(ROW_ANIMATOR_KEY, animator);
        animator.start();
    }

    private static void settleChildRow(LinearLayout list, View row, boolean visible) {
        ViewGroup.LayoutParams params = row.getLayoutParams();
        if (params != null && params.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            row.setLayoutParams(params);
        }
        row.setAlpha(1f);
        setChildShift(row, 0f);
        row.setVisibility(visible ? View.VISIBLE : View.GONE);
        trimGroupDividers(list);
    }

    private static void setChildShift(View row, float shift) {
        if (!(row instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) row;
        for (int index = 0; index < group.getChildCount(); index++) {
            group.getChildAt(index).setTranslationY(shift);
        }
    }

    private static float childShift(View row) {
        return row instanceof ViewGroup && ((ViewGroup) row).getChildCount() > 0
            ? ((ViewGroup) row).getChildAt(0).getTranslationY() : 0f;
    }

    private static View switchRow(LinearLayout list, Context context, String title, Drawable icon, boolean checked,
                                  boolean darkMode, TextView nativeTitle,
                                  CompoundButton.OnCheckedChangeListener listener) {
        View wrapper = row(context, title, icon, darkMode, nativeTitle);
        LinearLayout content = (LinearLayout) ((ViewGroup) wrapper).getChildAt(0);
        CompoundButton toggle = zaloSwitch(context, darkMode);
        toggle.setContentDescription(title);
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener(listener);
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.leftMargin = dp(context, 12);
        content.addView(toggle, toggleParams);
        wrapper.setOnClickListener(view -> toggle.setChecked(!toggle.isChecked()));
        list.addView(wrapper);
        return wrapper;
    }

    private static CompoundButton zaloSwitch(Context context, boolean darkMode) {
        return new MaterialSwitch(context, darkMode, accentColor(darkMode));
    }

    public interface OnOptionSelectedListener {
        void onSelect(int index);
    }

    public static View optionRow(
        LinearLayout list,
        Context context,
        String title,
        String icon,
        String[] options,
        int initialIndex,
        boolean darkMode,
        TextView nativeTitle,
        OnOptionSelectedListener listener
    ) {
        View wrapper = row(context, title, zdsIcon(context, icon, darkMode), darkMode, nativeTitle);
        LinearLayout content = (LinearLayout) ((ViewGroup) wrapper).getChildAt(0);
        int safeInitial = Math.max(0, Math.min(options.length - 1, initialIndex));
        final int[] current = new int[]{safeInitial};

        TextView valueLabel = new TextView(context);
        valueLabel.setText(options[safeInitial]);
        valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        valueLabel.setTextColor(accentColor(darkMode));
        valueLabel.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(context, 12);
        content.addView(valueLabel, lp);

        wrapper.setOnClickListener(v -> {
            current[0] = (current[0] + 1) % options.length;
            valueLabel.setText(options[current[0]]);
            if (listener != null) listener.onSelect(current[0]);
        });
        list.addView(wrapper);
        return wrapper;
    }

    public static Drawable zdsIcon(Context context, String name, boolean darkMode) {
        return zdsIconTinted(context, name, accentColor(darkMode));
    }

    public static Drawable zdsIconTinted(Context context, String name, int tintColor) {
        int id = context.getResources().getIdentifier("zds_ic_" + name + "_line_24", "drawable",
            context.getPackageName());
        if (id == 0) return null;
        try {
            Drawable icon = context.getDrawable(id);
            if (icon == null) return null;
            icon = icon.mutate();
            icon.setTint(tintColor);
            ZDS_ICONS.add(icon);
            return icon;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    public static void trimGroupDividers(LinearLayout list) {
        List<View> children = new ArrayList<>();
        List<LinkedRows> linkedGroups = new ArrayList<>();
        for (int index = 0; index < list.getChildCount(); index++) {
            View child = list.getChildAt(index);
            if (!(child instanceof LinkedRows)) {
                children.add(child);
                continue;
            }
            LinkedRows group = (LinkedRows) child;
            linkedGroups.add(group);
            if (group.getVisibility() == View.GONE) continue;
            for (int inner = 0; inner < group.getChildCount(); inner++) children.add(group.getChildAt(inner));
        }
        View lastRow = null;
        for (int index = 0; index <= children.size(); index++) {
            View child = index < children.size() ? children.get(index) : null;
            if (child != null && child.getVisibility() == View.GONE) continue;
            Object divider = child == null ? null : child.getTag(ROW_DIVIDER_KEY);
            if (child != null && divider instanceof View) {
                if (lastRow != null) ((View) lastRow.getTag(ROW_DIVIDER_KEY)).setVisibility(View.VISIBLE);
                lastRow = child;
                continue;
            }
            if (lastRow != null) ((View) lastRow.getTag(ROW_DIVIDER_KEY)).setVisibility(View.GONE);
            lastRow = null;
        }
        for (LinkedRows group : linkedGroups) {
            View previous = null;
            int visibleRows = 0;
            for (int index = 0; index < group.getChildCount(); index++) {
                View child = group.getChildAt(index);
                if (child.getVisibility() == View.GONE) continue;
                visibleRows++;
                Object divider = previous == null ? null : previous.getTag(ROW_DIVIDER_KEY);
                if (divider instanceof View) ((View) divider).setVisibility(View.GONE);
                previous = child;
            }
            group.setLinked(group.getVisibility() != View.GONE && visibleRows > 1);
        }
    }

    public static int secondaryText(boolean darkMode) {
        return darkMode ? 0xFFA3A9B1 : 0xFF6B7280;
    }

    public static int accentColor(boolean darkMode) {
        return darkMode ? BLUE_DARK : BLUE;
    }

    public static int groupColor(boolean darkMode) {
        return darkMode ? BLUE_DARK : GROUP_BLUE;
    }

    static int attrColor(Context context, String name, int fallback) {
        int attribute = context.getResources().getIdentifier(name, "attr", context.getPackageName());
        return attribute == 0 ? fallback : themeColor(context, attribute, fallback);
    }
}
