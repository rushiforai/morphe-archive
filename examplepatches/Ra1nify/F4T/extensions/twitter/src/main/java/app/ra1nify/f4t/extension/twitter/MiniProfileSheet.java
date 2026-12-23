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
import android.widget.TextView;

import java.util.Locale;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Lightweight bottom sheet previewing a user profile with quick Follow, Message,
 * and View profile actions. Seeds immediately from caller data (plus cached profile)
 * and refreshes bio, counts, and relationship state asynchronously.
 */
public final class MiniProfileSheet {

    public interface Callbacks {
        void onViewProfile(String handle);

        void onMessage(String userId, String handle, String displayName, String avatarUrl);
    }

    private static final String SHEET_TAG = "f4t_mini_profile";

    private MiniProfileSheet() {
    }

    public static void show(final Activity activity, final HarpyTheme theme,
                            String handle, String displayName, String avatarUrl, String userId,
                            final Callbacks callbacks) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final HarpyTheme t = theme != null ? theme : HarpyTheme.predefined(0);
        final State state = new State();
        state.handle = stripAt(str(handle));
        state.displayName = str(displayName);
        state.avatarUrl = str(avatarUrl);
        state.userId = str(userId);

        UserModel cached = !state.handle.isEmpty()
                ? HarpyAccount.getProfileForHandle(state.handle) : null;
        if (cached != null) {
            state.applyUser(cached);
        }

        UserModel current = HarpyAccount.getCurrentUser();
        state.isSelf = current != null && (
                (!state.handle.isEmpty() && state.handle.equalsIgnoreCase(str(current.screenName)))
                        || (!state.userId.isEmpty() && state.userId.equals(str(current.id))));

        final HarpyBottomSheet sheet = new HarpyBottomSheet(activity, t, SHEET_TAG);
        LinearLayout content = sheet.getContentColumn();
        content.setPadding(dp(activity, 16), dp(activity, 4), dp(activity, 16),
                content.getPaddingBottom() + dp(activity, 4));

        final boolean[] dismissed = new boolean[1];
        content.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                dismissed[0] = true;
            }
        });

        // Header row: circular avatar + display name / verified badge / @handle.
        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        final int avatarSize = dp(activity, 56);
        final ImageView avatarView = new ImageView(activity);
        avatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable avatarPlaceholder = new GradientDrawable();
        avatarPlaceholder.setShape(GradientDrawable.OVAL);
        avatarPlaceholder.setColor(t.alternateCard);
        avatarView.setBackground(avatarPlaceholder);
        avatarView.setClipToOutline(true);
        avatarView.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(avatarSize, avatarSize);
        avatarLp.rightMargin = dp(activity, 12);
        headerRow.addView(avatarView, avatarLp);

        LinearLayout identityCol = new LinearLayout(activity);
        identityCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout nameRow = new LinearLayout(activity);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);

        final TextView nameView = new TextView(activity);
        nameView.setTextSize(17);
        nameView.setTypeface(Fonts.comfortaa(activity, true));
        nameView.setTextColor(t.text);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        nameRow.addView(nameView, new LinearLayout.LayoutParams(-2, -2));

        final ImageView verifiedIcon = HarpyIcons.create(activity, HarpyIcons.Icon.VERIFIED,
                dp(activity, 15), t.accent);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(dp(activity, 15), dp(activity, 15));
        vLp.leftMargin = dp(activity, 4);
        nameRow.addView(verifiedIcon, vLp);

        identityCol.addView(nameRow, new LinearLayout.LayoutParams(-1, -2));

        final TextView handleView = new TextView(activity);
        handleView.setTextSize(14);
        handleView.setTypeface(Fonts.comfortaaLight(activity));
        handleView.setTextColor(t.subtext);
        handleView.setSingleLine(true);
        handleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(-1, -2);
        handleLp.topMargin = dp(activity, 2);
        identityCol.addView(handleView, handleLp);

        headerRow.addView(identityCol, new LinearLayout.LayoutParams(0, -2, 1f));
        content.addView(headerRow, new LinearLayout.LayoutParams(-1, -2));

        // Bio (hidden when empty).
        final TextView bioView = new TextView(activity);
        bioView.setTextSize(14 + t.fontDelta);
        bioView.setTypeface(Fonts.openSans(activity, false));
        bioView.setTextColor(t.text);
        bioView.setLineSpacing(0f, 1.2f);
        bioView.setMaxLines(4);
        bioView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams bioLp = new LinearLayout.LayoutParams(-1, -2);
        bioLp.topMargin = dp(activity, 12);
        content.addView(bioView, bioLp);

        // Followers / Following counts row.
        final LinearLayout countsRow = new LinearLayout(activity);
        countsRow.setOrientation(LinearLayout.HORIZONTAL);
        countsRow.setGravity(Gravity.CENTER_VERTICAL);

        final TextView followingView = new TextView(activity);
        followingView.setTextSize(14);
        followingView.setTypeface(Fonts.comfortaaLight(activity));
        followingView.setTextColor(t.subtext);
        LinearLayout.LayoutParams fgLp = new LinearLayout.LayoutParams(-2, -2);
        fgLp.rightMargin = dp(activity, 16);
        countsRow.addView(followingView, fgLp);

        final TextView followersView = new TextView(activity);
        followersView.setTextSize(14);
        followersView.setTypeface(Fonts.comfortaaLight(activity));
        followersView.setTextColor(t.subtext);
        countsRow.addView(followersView, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout.LayoutParams countsLp = new LinearLayout.LayoutParams(-1, -2);
        countsLp.topMargin = dp(activity, 10);
        content.addView(countsRow, countsLp);

        // Action buttons row: Follow / Following, Message (DM), View profile.
        final LinearLayout actionsRow = new LinearLayout(activity);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(Gravity.CENTER_VERTICAL);

        final TextView followBtn = new TextView(activity);
        followBtn.setTextSize(14);
        followBtn.setTypeface(Fonts.comfortaa(activity, true));
        followBtn.setGravity(Gravity.CENTER);
        followBtn.setSingleLine(true);
        followBtn.setPadding(dp(activity, 14), dp(activity, 9), dp(activity, 14), dp(activity, 9));
        LinearLayout.LayoutParams followLp = new LinearLayout.LayoutParams(0, -2, 1f);
        followLp.rightMargin = dp(activity, 8);
        actionsRow.addView(followBtn, followLp);

        final TextView messageBtn = HarpyButtons.outlined(activity, t,
                HarpyI18n.t("mini_profile.message", "Message"), t.primary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        sheet.dismiss();
                        if (callbacks != null) {
                            callbacks.onMessage(state.userId, state.handle,
                                    state.displayName, state.avatarUrl);
                        }
                    }
                });
        messageBtn.setTextSize(14);
        messageBtn.setSingleLine(true);
        messageBtn.setPadding(dp(activity, 12), dp(activity, 9), dp(activity, 12), dp(activity, 9));
        LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(0, -2, 1f);
        msgLp.rightMargin = dp(activity, 8);
        actionsRow.addView(messageBtn, msgLp);

        final TextView viewProfileBtn = HarpyButtons.elevated(activity, t,
                HarpyI18n.t("mini_profile.view_profile", "View profile"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        sheet.dismiss();
                        if (callbacks != null && !state.handle.isEmpty()) {
                            callbacks.onViewProfile(state.handle);
                        }
                    }
                });
        viewProfileBtn.setTextSize(14);
        viewProfileBtn.setSingleLine(true);
        viewProfileBtn.setPadding(dp(activity, 12), dp(activity, 9), dp(activity, 12), dp(activity, 9));
        actionsRow.addView(viewProfileBtn, new LinearLayout.LayoutParams(0, -2, 1f));

        LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(-1, -2);
        actionsLp.topMargin = dp(activity, 14);
        content.addView(actionsRow, actionsLp);

        final Runnable bindViews = new Runnable() {
            @Override
            public void run() {
                String title = !state.displayName.isEmpty()
                        ? state.displayName
                        : (!state.handle.isEmpty() ? state.handle : "");
                nameView.setText(title);
                verifiedIcon.setVisibility(state.verified ? View.VISIBLE : View.GONE);
                if (!state.handle.isEmpty()) {
                    handleView.setText("@" + state.handle);
                    handleView.setVisibility(View.VISIBLE);
                } else {
                    handleView.setVisibility(View.GONE);
                }
                if (!state.avatarUrl.isEmpty()) {
                    ImageLoader.load(state.avatarUrl, avatarView);
                }
                if (!state.bio.isEmpty()) {
                    bioView.setText(state.bio);
                    bioView.setVisibility(View.VISIBLE);
                } else {
                    bioView.setVisibility(View.GONE);
                }
                boolean hasFollowing = state.followingCount >= 0;
                boolean hasFollowers = state.followersCount >= 0;
                if (hasFollowing) {
                    followingView.setText(compactCount(state.followingCount) + " "
                            + HarpyI18n.t("profile.following", "following"));
                    followingView.setVisibility(View.VISIBLE);
                } else {
                    followingView.setVisibility(View.GONE);
                }
                if (hasFollowers) {
                    followersView.setText(compactCount(state.followersCount) + " "
                            + HarpyI18n.t("profile.followers", "followers"));
                    followersView.setVisibility(View.VISIBLE);
                } else {
                    followersView.setVisibility(View.GONE);
                }
                countsRow.setVisibility((hasFollowing || hasFollowers) ? View.VISIBLE : View.GONE);

                boolean showFollow = !state.isSelf && !state.userId.isEmpty();
                followBtn.setVisibility(showFollow ? View.VISIBLE : View.GONE);
                if (showFollow) {
                    paintFollowButton(activity, t, followBtn, state);
                }
                boolean showMessage = callbacks != null && !state.isSelf;
                messageBtn.setVisibility(showMessage ? View.VISIBLE : View.GONE);
                boolean showViewProfile = callbacks != null && !state.handle.isEmpty();
                viewProfileBtn.setVisibility(showViewProfile ? View.VISIBLE : View.GONE);
                actionsRow.setVisibility((showFollow || showMessage || showViewProfile)
                        ? View.VISIBLE : View.GONE);
            }
        };

        followBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (state.followInFlight || state.isSelf || state.userId.isEmpty()
                        || !HarpyBackend.isReady()) {
                    return;
                }
                final boolean wasFollowing = state.following;
                final boolean wasRequested = state.followingRequested;
                final boolean nextFollow = !(wasFollowing || wasRequested);
                final boolean nextRequested = nextFollow && state.isProtected;
                state.followInFlight = true;
                state.following = nextFollow && !nextRequested;
                state.followingRequested = nextRequested;
                paintFollowButton(activity, t, followBtn, state);
                BackendTypes.Callback<Boolean> followCallback = new BackendTypes.Callback<Boolean>() {
                            @Override
                            public void onSuccess(final Boolean ok) {
                                if (isGone(activity, dismissed)) return;
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        state.followInFlight = false;
                                        if (isGone(activity, dismissed)) return;
                                        if (ok == null || !ok.booleanValue()) {
                                            state.following = wasFollowing;
                                            state.followingRequested = wasRequested;
                                            paintFollowButton(activity, t, followBtn, state);
                                            HarpyToast.show(activity, t,
                                                    HarpyI18n.t("profile.follow_failed",
                                                            "failed to update follow state"),
                                                    false);
                                        }
                                    }
                                });
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                                if (isGone(activity, dismissed)) return;
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        state.followInFlight = false;
                                        if (isGone(activity, dismissed)) return;
                                        state.following = wasFollowing;
                                        state.followingRequested = wasRequested;
                                        paintFollowButton(activity, t, followBtn, state);
                                        HarpyToast.show(activity, t,
                                                HarpyI18n.t("profile.follow_failed",
                                                        "failed to update follow state"),
                                                false);
                                    }
                                });
                            }
                        };
                if (wasRequested) {
                    HarpyBackend.get().users().cancelFollowRequest(
                            state.userId, followCallback);
                } else {
                    HarpyBackend.get().users().setFollowing(
                            state.userId, nextFollow, followCallback);
                }
            }
        });

        bindViews.run();
        sheet.show();

        if (HarpyBackend.isReady()) {
            BackendTypes.Callback<UserModel> profileCallback =
                    new BackendTypes.Callback<UserModel>() {
                        @Override
                        public void onSuccess(final UserModel user) {
                            if (user == null || isGone(activity, dismissed)) return;
                            HarpyAccount.cacheProfile(user);
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (isGone(activity, dismissed)) return;
                                    state.applyUser(user);
                                    bindViews.run();
                                }
                            });
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            // Keep seed/cached profile visible on network error.
                        }
                    };
            if (!state.handle.isEmpty()) {
                HarpyBackend.get().users().fetchByScreenName(state.handle,
                        profileCallback);
            } else if (!state.userId.isEmpty()) {
                HarpyBackend.get().users().fetchByUserId(state.userId,
                        profileCallback);
            }
        }
    }

    private static void paintFollowButton(Activity activity, HarpyTheme theme,
                                          TextView btn, State state) {
        if (state.followingRequested) {
            btn.setText(HarpyI18n.t("profile.requested_btn", "Requested"));
            btn.setTextColor(theme.text);
            btn.setBackground(HarpyButtons.rippleSurface(activity, theme, Color.TRANSPARENT,
                    HarpyTheme.withAlpha(theme.text, 0x80), Math.max(1, dp(activity, 1)), 12,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        } else if (state.following) {
            btn.setText(HarpyI18n.t("profile.following_btn", "Following"));
            btn.setTextColor(theme.text);
            btn.setBackground(HarpyButtons.rippleSurface(activity, theme, Color.TRANSPARENT,
                    HarpyTheme.withAlpha(theme.text, 0x80), Math.max(1, dp(activity, 1)), 12,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        } else {
            btn.setText(HarpyI18n.t("profile.follow_btn", "Follow"));
            btn.setTextColor(theme.onPrimary);
            btn.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.primary,
                    0, 0, 12, HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        }
    }

    private static boolean isGone(Activity activity, boolean[] dismissed) {
        return dismissed[0] || activity == null || activity.isFinishing() || activity.isDestroyed();
    }

    private static String compactCount(long count) {
        if (count < 1000L) return Long.toString(count);
        if (count < 1000000L) {
            if (count < 10000L) {
                return String.format(Locale.US, "%.1fK", count / 1000.0);
            }
            return Math.round(count / 1000.0) + "K";
        }
        if (count < 1000000000L) {
            if (count < 10000000L) {
                return String.format(Locale.US, "%.1fM", count / 1000000.0);
            }
            return Math.round(count / 1000000.0) + "M";
        }
        return String.format(Locale.US, "%.1fB", count / 1000000000.0);
    }

    private static String stripAt(String s) {
        if (s == null) return "";
        String t = s.trim();
        return t.startsWith("@") ? t.substring(1) : t;
    }

    private static String str(String s) {
        return s != null ? s : "";
    }

    private static int dp(Activity activity, float v) {
        return HarpySpacing.dp(activity, v);
    }

    private static final class State {
        String userId = "";
        String handle = "";
        String displayName = "";
        String avatarUrl = "";
        String bio = "";
        long followingCount = -1;
        long followersCount = -1;
        boolean verified;
        boolean isProtected;
        boolean following;
        boolean followingRequested;
        boolean isSelf;
        boolean followInFlight;

        void applyUser(UserModel user) {
            if (user == null) return;
            if (!str(user.id).isEmpty()) userId = user.id;
            if (!str(user.screenName).isEmpty()) handle = stripAt(user.screenName);
            if (!str(user.name).isEmpty()) displayName = user.name;
            if (!str(user.avatarUrl).isEmpty()) avatarUrl = user.avatarUrl;
            if (!str(user.bio).isEmpty()) bio = user.bio;
            if (user.followingCount >= 0) followingCount = user.followingCount;
            if (user.followersCount >= 0) followersCount = user.followersCount;
            verified |= user.verified;
            isProtected |= user.isProtected;
            if (!followInFlight) {
                following = user.following;
                followingRequested = user.followingRequested;
            }
        }
    }
}
