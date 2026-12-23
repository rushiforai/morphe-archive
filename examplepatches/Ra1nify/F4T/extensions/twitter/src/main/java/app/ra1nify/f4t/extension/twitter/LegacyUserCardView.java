package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Reusable Harpy LegacyUserCard (vol 17 section 4 / vol 19):
 * 40dp circular avatar, display name, @handle, 1-line bio, and transparent
 * following/followers count row. Intentionally omits verified badge and follow button.
 */
final class LegacyUserCardView extends LinearLayout {

    interface Listener {
        void onUserClick(UserModel user);

        void onFollowingClick(UserModel user);

        void onFollowersClick(UserModel user);
    }

    private HarpyTheme theme;
    private final Listener listener;
    private UserModel user;

    LegacyUserCardView(Context context, HarpyTheme theme, Listener listener) {
        super(context);
        this.theme = theme;
        this.listener = listener;
        setOrientation(VERTICAL);
        setPadding(dp(16), dp(14), dp(16), dp(12));
    }

    void bind(HarpyTheme newTheme, final UserModel model) {
        if (newTheme == null || model == null) return;
        theme = newTheme;
        user = model;
        removeAllViews();

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        setBackground(bg);

        LinearLayout header = new LinearLayout(getContext());
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.TOP);

        ImageView avatar = new ImageView(getContext());
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x33));
        avatar.setBackground(avatarBg);
        if (Build.VERSION.SDK_INT >= 21) {
            avatar.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            avatar.setClipToOutline(true);
        }
        int avatarSize = dp(40);
        header.addView(avatar, new LayoutParams(avatarSize, avatarSize));
        if (model.avatarUrl != null && !model.avatarUrl.isEmpty()) {
            ImageLoader.load(model.avatarUrl, avatar);
        }

        LinearLayout names = new LinearLayout(getContext());
        names.setOrientation(VERTICAL);

        TextView displayName = new TextView(getContext());
        displayName.setText(model.name);
        displayName.setTextSize(16 + theme.fontDelta);
        displayName.setTypeface(Fonts.comfortaaLight(getContext()));
        displayName.setTextColor(theme.text);
        displayName.setSingleLine(true);
        displayName.setEllipsize(TextUtils.TruncateAt.END);
        names.addView(displayName);

        if (model.screenName != null && !model.screenName.isEmpty()) {
            TextView handle = new TextView(getContext());
            handle.setText("@" + model.screenName);
            handle.setTextSize(14 + theme.fontDelta);
            handle.setTypeface(Fonts.comfortaaLight(getContext()));
            handle.setTextColor(theme.subtext);
            handle.setSingleLine(true);
            handle.setEllipsize(TextUtils.TruncateAt.END);
            handle.setTextDirection(View.TEXT_DIRECTION_LTR);
            names.addView(handle);
        }

        if (model.bio != null && !model.bio.isEmpty()) {
            TextView bioView = new TextView(getContext());
            bioView.setText(model.bio);
            bioView.setTextSize(14 + theme.fontDelta);
            bioView.setTypeface(Fonts.comfortaaLight(getContext()));
            bioView.setTextColor(theme.subtext);
            bioView.setSingleLine(true);
            bioView.setEllipsize(TextUtils.TruncateAt.END);
            LayoutParams bioParams = new LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            bioParams.topMargin = dp(8);
            names.addView(bioView, bioParams);
        }

        LayoutParams namesParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        namesParams.leftMargin = dp(16);
        header.addView(names, namesParams);
        addView(header);

        if (model.followingCount >= 0 || model.followersCount >= 0) {
            LinearLayout countsRow = new LinearLayout(getContext());
            countsRow.setOrientation(HORIZONTAL);
            countsRow.setGravity(Gravity.CENTER_VERTICAL);
            if (model.followingCount >= 0) {
                String followingLabel = compact(model.followingCount) + " "
                        + HarpyI18n.t("profile.following", "following");
                TextView following = countChip(followingLabel);
                HarpyA11y.button(following, followingLabel);
                following.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (listener != null && user != null
                                && user.screenName != null && !user.screenName.isEmpty()) {
                            listener.onFollowingClick(user);
                        }
                    }
                });
                countsRow.addView(following);
            }
            if (model.followersCount >= 0) {
                String followersLabel = compact(model.followersCount) + " "
                        + HarpyI18n.t("profile.followers", "followers");
                TextView followers = countChip(followersLabel);
                HarpyA11y.button(followers, followersLabel);
                followers.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (listener != null && user != null
                                && user.screenName != null && !user.screenName.isEmpty()) {
                            listener.onFollowersClick(user);
                        }
                    }
                });
                LayoutParams fp = new LayoutParams(-2, -2);
                fp.leftMargin = dp(12);
                countsRow.addView(followers, fp);
            }
            LayoutParams countsParams = new LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            countsParams.topMargin = dp(8);
            addView(countsRow, countsParams);
        }

        HarpyA11y.button(this, model.name != null && !model.name.isEmpty()
                ? model.name : model.screenName);
        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null && user != null) {
                    listener.onUserClick(user);
                }
            }
        });
    }

    private TextView countChip(String label) {
        TextView view = new TextView(getContext());
        view.setText(label);
        view.setTextSize(16 + theme.fontDelta);
        view.setTypeface(Fonts.comfortaa(getContext(), false));
        view.setTextColor(theme.text);
        view.setPadding(dp(4), dp(6), dp(4), dp(4));
        return view;
    }

    private static String compact(long count) {
        if (count < 1000) return Long.toString(count);
        if (count < 100000) return String.format(Locale.US, "%.1fK", count / 1000.0);
        if (count < 10000000) return (count / 1000) + "K";
        return String.format(Locale.US, "%.1fM", count / 1000000.0);
    }

    private int dp(float value) {
        return HarpySpacing.dp(getContext(), value);
    }
}
