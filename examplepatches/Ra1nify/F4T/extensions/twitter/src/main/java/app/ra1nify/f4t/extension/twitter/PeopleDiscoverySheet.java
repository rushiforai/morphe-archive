package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Suggested users sheet with follow actions. */
public final class PeopleDiscoverySheet {

    public interface Callbacks {
        void onOpenUser(UserModel user);
    }

    private static final String SHEET_TAG = "f4t_people_discovery";

    private PeopleDiscoverySheet() {
    }

    public static void show(final Activity activity, final HarpyTheme theme,
                            List<UserModel> users, final Callbacks callbacks) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final HarpyTheme t = theme != null ? theme : HarpyTheme.predefined(0);
        final List<UserModel> deduped = dedupe(users);
        final UserModel current = HarpyAccount.getCurrentUser();

        final HarpyBottomSheet sheet = new HarpyBottomSheet(activity, t, SHEET_TAG);
        LinearLayout content = sheet.getContentColumn();
        content.setPadding(dp(activity, 16), dp(activity, 4), dp(activity, 16),
                content.getPaddingBottom() + dp(activity, 8));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("people_discovery.title", "Who to follow"));
        title.setTextSize(18 + t.fontDelta);
        title.setTypeface(Fonts.comfortaa(activity, true));
        title.setTextColor(t.text);
        content.addView(title, new LinearLayout.LayoutParams(-1, -2));

        if (deduped.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("people_discovery.empty",
                    "no suggestions right now"));
            empty.setTextSize(14);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(t.subtext);
            empty.setPadding(0, dp(activity, 16), 0, dp(activity, 16));
            content.addView(empty, new LinearLayout.LayoutParams(-1, -2));
            sheet.show();
            return;
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < deduped.size(); i++) {
            final UserModel user = deduped.get(i);
            View row = buildRow(activity, t, sheet, user, current, callbacks);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(activity, 4);
            list.addView(row, lp);
        }
        scroll.addView(list, new ScrollView.LayoutParams(-1, -2));
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(-1, -2);
        scrollLp.topMargin = dp(activity, 8);
        content.addView(scroll, scrollLp);
        sheet.show();
    }

    private static List<UserModel> dedupe(List<UserModel> users) {
        List<UserModel> out = new ArrayList<>();
        if (users == null) return out;
        Set<String> seen = new HashSet<>();
        for (UserModel user : users) {
            if (user == null) continue;
            String key = user.id != null && !user.id.trim().isEmpty()
                    ? "id:" + user.id.trim()
                    : "h:" + (user.screenName != null
                            ? user.screenName.trim().toLowerCase(Locale.US) : "");
            if (key.length() <= 2 || !seen.add(key)) continue;
            out.add(user);
        }
        return out;
    }

    private static View buildRow(final Activity activity, final HarpyTheme theme,
                                 final HarpyBottomSheet sheet, final UserModel user,
                                 UserModel current, final Callbacks callbacks) {
        final String handle = user.screenName != null ? user.screenName.trim() : "";
        final String name = user.name != null && !user.name.trim().isEmpty()
                ? user.name.trim() : handle;

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 4), dp(activity, 8), dp(activity, 4), dp(activity, 8));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sheet.dismiss();
                if (callbacks != null) callbacks.onOpenUser(user);
            }
        });
        HarpyA11y.button(row, name);

        final int avatarSize = dp(activity, 44);
        final ImageView avatarView = new ImageView(activity);
        avatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable placeholder = new GradientDrawable();
        placeholder.setShape(GradientDrawable.OVAL);
        placeholder.setColor(theme.alternateCard);
        avatarView.setBackground(placeholder);
        avatarView.setClipToOutline(true);
        avatarView.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(avatarSize, avatarSize);
        avatarLp.rightMargin = dp(activity, 12);
        row.addView(avatarView, avatarLp);
        ImageLoader.load(user.avatarUrl != null ? user.avatarUrl : "", avatarView);

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);

        LinearLayout nameRow = new LinearLayout(activity);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView nameView = new TextView(activity);
        nameView.setText(name);
        nameView.setTextSize(15);
        nameView.setTypeface(Fonts.comfortaa(activity, true));
        nameView.setTextColor(theme.text);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        nameRow.addView(nameView, new LinearLayout.LayoutParams(-2, -2));
        if (user.verified) {
            ImageView badge = HarpyIcons.create(activity, HarpyIcons.Icon.VERIFIED,
                    dp(activity, 14), theme.accent);
            LinearLayout.LayoutParams badgeLp =
                    new LinearLayout.LayoutParams(dp(activity, 14), dp(activity, 14));
            badgeLp.leftMargin = dp(activity, 4);
            nameRow.addView(badge, badgeLp);
        }
        col.addView(nameRow);

        TextView sub = new TextView(activity);
        StringBuilder subText = new StringBuilder();
        if (!handle.isEmpty()) subText.append("@").append(handle);
        if (user.followingCount >= 0) {
            if (subText.length() > 0) subText.append(" · ");
            subText.append(HarpyI18n.tf("people_discovery.following_count",
                    "%d following", user.followingCount));
        }
        sub.setText(subText.toString());
        sub.setTextSize(13);
        sub.setTypeface(Fonts.openSans(activity, false));
        sub.setTextColor(theme.subtext);
        sub.setSingleLine(true);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(sub);

        if (user.bio != null && !user.bio.trim().isEmpty()) {
            TextView bio = new TextView(activity);
            bio.setText(user.bio.trim());
            bio.setTextSize(13);
            bio.setTypeface(Fonts.openSans(activity, false));
            bio.setTextColor(theme.subtext);
            bio.setMaxLines(2);
            bio.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams bioLp = new LinearLayout.LayoutParams(-1, -2);
            bioLp.topMargin = dp(activity, 2);
            col.addView(bio, bioLp);
        }
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, -2, 1f);
        row.addView(col, colLp);

        final boolean isSelf = current != null && (
                (current.id != null && !current.id.isEmpty()
                        && current.id.equals(user.id))
                || (!handle.isEmpty() && handle.equalsIgnoreCase(
                        current.screenName != null ? current.screenName : "")));
        if (!isSelf && user.id != null && !user.id.trim().isEmpty()
                && HarpyBackend.isReady()) {
            final TextView followBtn = new TextView(activity);
            followBtn.setTextSize(13.5f);
            followBtn.setTypeface(Fonts.comfortaa(activity, true));
            followBtn.setGravity(Gravity.CENTER);
            followBtn.setSingleLine(true);
            followBtn.setPadding(dp(activity, 14), dp(activity, 7),
                    dp(activity, 14), dp(activity, 7));
            paintFollowButton(activity, theme, followBtn, user);
            followBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleFollow(activity, theme, followBtn, user);
                }
            });
            HarpyA11y.button(followBtn, name);
            LinearLayout.LayoutParams followLp = new LinearLayout.LayoutParams(-2, -2);
            followLp.leftMargin = dp(activity, 8);
            row.addView(followBtn, followLp);
        }
        return row;
    }

    private static void toggleFollow(final Activity activity, final HarpyTheme theme,
                                     final TextView btn, final UserModel user) {
        if (Boolean.TRUE.equals(btn.getTag())) return;
        btn.setTag(Boolean.TRUE);
        if (!HarpyBackend.isReady() || user.id == null || user.id.trim().isEmpty()) {
            btn.setTag(null);
            return;
        }
        final boolean wasFollowing = user.following;
        final boolean wasRequested = user.followingRequested;
        final boolean nextFollow = !(wasFollowing || wasRequested);
        user.following = nextFollow && !user.isProtected;
        user.followingRequested = nextFollow && user.isProtected;
        paintFollowButton(activity, theme, btn, user);
        HarpyBackend.get().users().setFollowing(user.id.trim(), nextFollow,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean ok) {
                        btn.setTag(null);
                        if (ok == null || !ok.booleanValue()) {
                            revert(activity, theme, btn, user, wasFollowing, wasRequested);
                        }
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        btn.setTag(null);
                        revert(activity, theme, btn, user, wasFollowing, wasRequested);
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("common.failed", "something went wrong"), true);
                        }
                    }
                });
    }

    private static void revert(Activity activity, HarpyTheme theme, TextView btn,
                               UserModel user, boolean following, boolean requested) {
        user.following = following;
        user.followingRequested = requested;
        paintFollowButton(activity, theme, btn, user);
    }

    private static void paintFollowButton(Activity activity, HarpyTheme theme,
                                          TextView btn, UserModel user) {
        if (user.followingRequested) {
            btn.setText(HarpyI18n.t("profile.requested_btn", "Requested"));
            btn.setTextColor(theme.text);
            btn.setBackground(HarpyButtons.rippleSurface(activity, theme, Color.TRANSPARENT,
                    HarpyTheme.withAlpha(theme.text, 0x80), Math.max(1, dp(activity, 1)), 999,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        } else if (user.following) {
            btn.setText(HarpyI18n.t("profile.following_btn", "Following"));
            btn.setTextColor(theme.text);
            btn.setBackground(HarpyButtons.rippleSurface(activity, theme, Color.TRANSPARENT,
                    HarpyTheme.withAlpha(theme.text, 0x80), Math.max(1, dp(activity, 1)), 999,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        } else {
            btn.setText(HarpyI18n.t("profile.follow_btn", "Follow"));
            btn.setTextColor(theme.onPrimary);
            btn.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.primary,
                    0, 0, 999, HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        }
    }

    private static String str(String value) {
        return value != null ? value : "";
    }

    private static int dp(Activity activity, float value) {
        return HarpySpacing.dp(activity, value);
    }
}
