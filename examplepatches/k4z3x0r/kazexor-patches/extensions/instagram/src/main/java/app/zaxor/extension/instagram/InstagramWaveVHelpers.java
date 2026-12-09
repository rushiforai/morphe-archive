package app.zaxor.extension.instagram;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Wave V runtime helpers for the 2 unique Instagram X0R additions on top of Wave T (300 -> 302):
 * <ol>
 *   <li>Hide Followers and Following counts on profiles (reversible visibility + boolean gate)</li>
 *   <li>Hide Reels Follow button (Clips overlay follow-chip boolean gate)</li>
 * </ol>
 *
 * Strictly Android API 26+ clean, zero hardcoded obfuscated class names, zero hardcoded resource hex IDs,
 * and 100% reversible when toggled OFF or when Master Pause is enabled.
 */
public final class InstagramWaveVHelpers {
    private static final int TAG_ORIG_VISIBILITY = 0x5A585634; // "ZXV4"

    private static final Set<String> PROFILE_COUNT_VIEW_NAMES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "profile_header_followers_stacked_familiar",
            "profile_header_following_stacked_familiar",
            "profile_header_familiar_followers_value",
            "profile_header_familiar_following_value",
            "row_profile_header_textview_followers_count",
            "row_profile_header_textview_following_count",
            "row_profile_header_followers_container",
            "row_profile_header_following_container"
    )));

    private InstagramWaveVHelpers() {
    }

    public static boolean shouldHideProfileFollowerCounts() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_PROFILE_FOLLOWER_COUNTS);
    }

    public static boolean shouldHideProfileFollowerCountView(String entryName) {
        return shouldHideProfileFollowerCounts() && isProfileFollowerCountViewName(entryName);
    }

    public static boolean shouldHideReelsFollowButton() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_REELS_FOLLOW_BUTTON);
    }

    public static void applyProfileFollowerCountsVisibility(View root) {
        if (root == null) return;
        boolean hide = shouldHideProfileFollowerCounts();
        Context ctx = root.getContext();
        applyVisibilityRecursively(root, ctx, hide, 0);
    }

    private static void applyVisibilityRecursively(View node, Context ctx, boolean hide, int depth) {
        if (node == null || depth > 14) return;
        String entry = resolveEntryName(ctx, node.getId());
        if (!entry.isEmpty() && PROFILE_COUNT_VIEW_NAMES.contains(entry)) {
            if (hide) {
                if (node.getTag(TAG_ORIG_VISIBILITY) == null) {
                    node.setTag(TAG_ORIG_VISIBILITY, node.getVisibility());
                }
                if (node.getVisibility() != View.GONE) {
                    node.setVisibility(View.GONE);
                }
            } else {
                Object saved = node.getTag(TAG_ORIG_VISIBILITY);
                if (saved instanceof Integer) {
                    node.setVisibility((Integer) saved);
                    node.setTag(TAG_ORIG_VISIBILITY, null);
                }
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyVisibilityRecursively(vg.getChildAt(i), ctx, hide, depth + 1);
            }
        }
    }

    private static String resolveEntryName(Context ctx, int id) {
        if (ctx == null || id == View.NO_ID || id <= 0) return "";
        try {
            String name = ctx.getResources().getResourceEntryName(id);
            return name != null ? name.toLowerCase(Locale.ROOT) : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    static boolean isProfileFollowerCountViewName(String entryName) {
        return entryName != null && PROFILE_COUNT_VIEW_NAMES.contains(entryName.toLowerCase(Locale.ROOT));
    }
}
