/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.settings.TagSets;

/**
 * A row of the person's own tag sets on the screen that tags a post. A tap types the set's tags into
 * Tumblr's box, each with the comma that makes Tumblr take it, so its limits and its suggestions
 * work as if they had been typed.
 */
public final class QuickTags {
    static final String ROW = "hushtumblr_quick_tags", SAVE = "hushtumblr_save_tags", ASKER = "hushtumblr_tag_the_asker";
    static final String ADDED = "tag set added";
    private static final String ASKER_STEP = "asker";
    /** The class Tumblr keeps an ask in while it's answered. Kept by name for its parcel. */
    static final String ASK = "com.tumblr.posts.postform.blocks.AskWrapper";

    /** The asker of the ask each open tag screen's box is tagging, by box. */
    private static final Map<EditText, String> ASKERS = new WeakHashMap<>();
    /** The row and the tags beside each box the row was put on, so a late asker can fill it again. */
    private static final Map<EditText, Bound> ROWS = new WeakHashMap<>();

    private static final class Bound {
        final HorizontalScrollView row;
        final ViewGroup tags;

        Bound(HorizontalScrollView row, ViewGroup tags) {
            this.row = row;
            this.tags = tags;
        }
    }

    private QuickTags() {}

    /**
     * Called when Tumblr gets its tag screen ready: the [box] a tag is typed in, the row of
     * [suggestions] and the view that holds the post's [tags] and the box. The sets go in a row of
     * their own above the suggestions.
     */
    public static void bind(EditText box, View suggestions, ViewGroup tags) {
        try {
            if (!wanted() || !(suggestions.getParent() instanceof LinearLayout)) return;
            LinearLayout screen = (LinearLayout) suggestions.getParent();
            if (screen.getOrientation() != LinearLayout.VERTICAL) return;
            View old = screen.findViewWithTag(ROW);
            if (old != null) screen.removeView(old);

            Context context = box.getContext();
            HorizontalScrollView row = new HorizontalScrollView(context);
            row.setTag(ROW);
            row.setHorizontalScrollBarEnabled(false);
            row.setClipToPadding(false);
            int edge = dp(context, 12);
            row.setPaddingRelative(edge, 0, edge, 0);
            LinearLayout sets = new LinearLayout(context);
            sets.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(sets, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            fill(row, box, tags);
            screen.addView(row, screen.indexOfChild(suggestions), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            ROWS.put(box, new Bound(row, tags));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.QUICK_TAGS, "tag screen", failure);
        }
    }

    /**
     * Called when Tumblr hands its tag [screen] the [post] being tagged, which it does before the
     * screen's views are set up on the full page and after on the sheet. An ask being answered
     * carries its asker, whose blog name is kept for the screen's box, and the row is filled again
     * once the views are there.
     */
    public static void post(Object screen, Object post) {
        try {
            if (!wanted() || !Settings.QUICK_TAGS_ASKER.get()) return;
            String asker = asker(post);
            Utils.runOnMainThread(() -> offer(screen, asker));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.QUICK_TAGS, ASKER_STEP, failure);
        }
    }

    private static void offer(Object screen, @Nullable String asker) {
        try {
            EditText box = box(screen);
            if (box == null) return;
            if (asker == null) ASKERS.remove(box);
            else ASKERS.put(box, asker);
            Bound bound = ROWS.get(box);
            if (bound != null) press(bound.row, () -> fill(bound.row, box, bound.tags));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.QUICK_TAGS, ASKER_STEP, failure);
        }
    }

    /**
     * The blog name of the ask [post] answers, or null for an anonymous ask or any other post. The
     * post keeps the ask in its one field of {@link #ASK}'s type, whose one public method that answers
     * a String gives the asker's name. R8 renames both, so they're found by their shapes, and the
     * patch checks those shapes.
     */
    @Nullable
    static String asker(@Nullable Object post) throws ReflectiveOperationException {
        if (post == null) return null;
        Object ask = null;
        for (Class<?> type = post.getClass(); type != null && type != Object.class && ask == null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.getType().getName().equals(ASK)) continue;
                field.setAccessible(true);
                ask = field.get(post);
                break;
            }
        }
        if (ask == null) return null;
        Method name = null;
        for (Method method : ask.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(method.getModifiers()) || !Modifier.isPublic(method.getModifiers())
                    || method.getParameterTypes().length != 0 || method.getReturnType() != String.class
                    || method.getName().equals("toString")) continue;
            if (name != null) return null;
            name = method;
        }
        if (name == null) return null;
        Object asker = name.invoke(ask);
        if (!(asker instanceof String)) return null;
        String blog = ((String) asker).trim();
        // Tumblr names every anonymous asker this, in any case.
        return blog.isEmpty() || blog.equalsIgnoreCase("Anonymous") ? null : blog;
    }

    /** The screen's one box, which it keeps as its views are set up. */
    @Nullable
    private static EditText box(Object screen) throws IllegalAccessException {
        for (Class<?> type = screen.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !EditText.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object box = field.get(screen);
                return box instanceof EditText ? (EditText) box : null;
            }
        }
        return null;
    }

    static boolean wanted() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.QUICK_TAG_ROW.installed()) return false;
        HookStatus.invoked(FamilyNames.QUICK_TAGS);
        return Settings.QUICK_TAGS.get();
    }

    private static void fill(HorizontalScrollView row, EditText box, ViewGroup tags) {
        LinearLayout sets = (LinearLayout) row.getChildAt(0);
        sets.removeAllViews();
        String asker = Settings.QUICK_TAGS_ASKER.get() ? ASKERS.get(box) : null;
        if (asker != null) {
            Button button = button(box, asker);
            button.setTag(ASKER);
            button.setContentDescription(L10n.f("Tag the asker, %1$s", L10n.isolate(asker)));
            List<String> one = Collections.singletonList(asker);
            button.setOnClickListener(view -> press(row, () -> add(box, tags, one)));
            sets.addView(button);
        }
        for (TagSets.TagSet set : TagSets.all()) {
            Button button = button(box, set.name);
            button.setContentDescription(L10n.f("Add the tags in %1$s", L10n.isolate(set.name)));
            button.setOnClickListener(view -> press(row, () -> add(box, tags, set.tags)));
            sets.addView(button);
        }
        Button save = button(box, L10n.t("Save these tags"));
        save.setTag(SAVE);
        save.setOnClickListener(view -> press(row, () -> save(row, box, tags)));
        sets.addView(save);
    }

    /** A pause or the switch going off while the screen is open takes the row away at the next tap. */
    private static void press(View row, Runnable action) {
        try {
            if (wanted()) action.run();
            else row.setVisibility(View.GONE);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.QUICK_TAGS, "tag set", failure);
        }
    }

    private static void add(EditText box, ViewGroup tags, List<String> set) {
        String draft = box.getText().toString();
        Set<String> there = new HashSet<>();
        for (String tag : onPost(tags, box)) there.add(TagSets.key(tag));
        int added = 0;
        boolean full = false;
        for (String tag : set) {
            if (there.contains(TagSets.key(tag))) continue;
            // Tumblr takes its box away once a post has all the tags it can have.
            if (box.getVisibility() != View.VISIBLE) {
                full = true;
                break;
            }
            int before = tags.getChildCount();
            box.setText(tag + ",");
            if (tags.getChildCount() > before) added++;
        }
        // Whatever was half typed goes back in the box, and a tag Tumblr refused doesn't stay there.
        if (!draft.contentEquals(box.getText())) box.setText(draft);
        box.setSelection(box.length());
        if (added > 0) HookStatus.counted(FamilyNames.QUICK_TAGS, ADDED);
        if (full) {
            Utils.showToastShort(added > 0 ? L10n.t("The post is full. Not every tag fit.") : L10n.t("The post is full. Take a tag off first."));
        } else if (added == 0) {
            Utils.showToastShort(L10n.t("The post has those tags already."));
        }
    }

    private static void save(HorizontalScrollView row, EditText box, ViewGroup tags) {
        List<String> now = onPost(tags, box);
        if (now.isEmpty()) {
            Utils.showToastShort(L10n.t("Add a tag or two first, then save them as a set."));
            return;
        }
        Utils.runOnBackgroundThread(() -> {
            TagSets.Added kept = TagSets.add(now);
            Utils.runOnMainThread(() -> {
                if (kept.name == null) {
                    Utils.showToastShort(L10n.t("Couldn't save the tags. Your list may be full."));
                    return;
                }
                String name = L10n.isolate(kept.name);
                Utils.showToastShort(kept.already ? L10n.f("You have those tags as %1$s", name)
                        : L10n.f("Saved as %1$s. You can rename it in HushTumblr settings.", name));
                if (!kept.already) press(row, () -> fill(row, box, tags));
            });
        });
    }

    /** The post's tags as Tumblr shows them, one view each beside the [box]. */
    private static List<String> onPost(ViewGroup tags, EditText box) {
        List<String> found = new ArrayList<>();
        for (int i = 0; i < tags.getChildCount(); i++) {
            View child = tags.getChildAt(i);
            String text = child == box ? null : text(child);
            if (text == null) continue;
            // Tumblr puts one # in front of a tag it shows.
            String tag = text.startsWith("#") ? text.substring(1).trim() : text.trim();
            if (!tag.isEmpty()) found.add(tag);
        }
        return found;
    }

    @Nullable
    private static String text(View view) {
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            return TextUtils.isEmpty(text) ? null : text.toString();
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                String text = text(group.getChildAt(i));
                if (text != null) return text;
            }
        }
        return null;
    }

    /** A pill in the box's own text color, faint behind the words, so it reads on any color the screen has. */
    private static Button button(EditText box, String label) {
        Context context = box.getContext();
        int ink = box.getCurrentTextColor() | 0xFF000000;
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(dp(context, 18));
        pill.setColor(ink & 0x00FFFFFF | 0x1F000000);
        int gap = dp(context, 4);
        Button button = new Button(context);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextSize(14);
        button.setTextColor(ink);
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setMaxWidth(dp(context, 220));
        button.setMinWidth(dp(context, 48));
        button.setMinimumWidth(dp(context, 48));
        button.setMinHeight(dp(context, 48));
        button.setMinimumHeight(dp(context, 48));
        button.setStateListAnimator(null);
        button.setBackground(new InsetDrawable(new RippleDrawable(
                ColorStateList.valueOf(ink & 0x00FFFFFF | 0x33000000), pill, pill), gap, gap + dp(context, 2), gap, gap + dp(context, 2)));
        int side = dp(context, 18);
        button.setPadding(side, 0, side, 0);
        return button;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
