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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    static final String ROW = "hushtumblr_quick_tags", SAVE = "hushtumblr_save_tags";
    static final String ADDED = "tag set added";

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
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.QUICK_TAGS, "tag screen", failure);
        }
    }

    static boolean wanted() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.QUICK_TAG_ROW.installed()) return false;
        HookStatus.invoked(FamilyNames.QUICK_TAGS);
        return Settings.QUICK_TAGS.get();
    }

    private static void fill(HorizontalScrollView row, EditText box, ViewGroup tags) {
        LinearLayout sets = (LinearLayout) row.getChildAt(0);
        sets.removeAllViews();
        for (TagSets.TagSet set : TagSets.all()) {
            Button button = button(box, set.name);
            button.setContentDescription(L10n.f("Add the tags in %1$s", L10n.isolate(set.name)));
            button.setOnClickListener(view -> press(row, () -> add(box, tags, set)));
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

    private static void add(EditText box, ViewGroup tags, TagSets.TagSet set) {
        String draft = box.getText().toString();
        Set<String> there = new HashSet<>();
        for (String tag : onPost(tags, box)) there.add(TagSets.key(tag));
        int added = 0;
        boolean full = false;
        for (String tag : set.tags) {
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
