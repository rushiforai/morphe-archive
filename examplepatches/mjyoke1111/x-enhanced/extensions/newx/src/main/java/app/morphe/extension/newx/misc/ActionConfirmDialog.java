package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.newx.utils.NewXUtils;
import app.morphe.extension.shared.StringRef;

/**
 * Intercepts positive Like, Repost, and Follow dispatches in NewX when the corresponding
 * confirmation toggle is enabled, presenting a lightweight {@link DialogView} before executing the
 * original action.
 */
@SuppressWarnings("unused")
public final class ActionConfirmDialog {
    private static final ThreadLocal<Boolean> BYPASS_LIKE = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> BYPASS_REPOST = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> BYPASS_FOLLOW = new ThreadLocal<>();

    private ActionConfirmDialog() {}

    /** Returns {@code true} only for a positive Like click (never for Unlike/other actions). */
    public static boolean isPositiveLikeAction(@Nullable String actionName) {
        return "Favorite".equals(actionName);
    }

    /** Returns {@code true} only for positive Follow button states (never Unfollow/Unblock). */
    public static boolean isPositiveFollowState(@Nullable String stateName) {
        return "Follow".equals(stateName)
                || "FollowBack".equals(stateName)
                || "FollowAll".equals(stateName);
    }

    /**
     * Intercepts inline action sink dispatches ({@code Function1<InlineActionEvent, Unit>}).
     * Returns {@code true} when a confirmation dialog was shown and the immediate dispatch must be
     * suppressed.
     */
    public static boolean interceptInlineEvent(@Nullable Object sink, @Nullable Object event) {
        if (sink == null || event == null) {
            return false;
        }
        if (Boolean.TRUE.equals(BYPASS_LIKE.get())) {
            return false;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return false;
        }
        if (!SettingsRegistry.getBooleanOrDefault("newx.post_actions_media.confirm_like", false)) {
            return false;
        }
        if (!isPositiveLikeAction(clickedActionTypeNameOf(event))) {
            return false;
        }
        Activity activity = NewXUtils.findUsableActivity(null);
        if (activity == null) {
            return false;
        }
        return confirm(
                activity,
                StringRef.str("piko_newx_confirm_like_dialog_title"),
                StringRef.str("piko_newx_confirm_like_dialog_message"),
                StringRef.str("piko_newx_confirm_like_dialog_action"),
                () -> {
                    BYPASS_LIKE.set(Boolean.TRUE);
                    try {
                        invokeFunction1(sink, event);
                    } finally {
                        BYPASS_LIKE.remove();
                    }
                }
        );
    }

    /**
     * Intercepts positive repost repository dispatches on the main thread.
     * Returns {@code true} when a confirmation dialog was shown and immediate execution must stop.
     */
    public static boolean interceptRepost(
            @Nullable Object repository,
            @Nullable Object post,
            @Nullable Object metadata
    ) {
        if (repository == null || post == null) {
            return false;
        }
        if (Boolean.TRUE.equals(BYPASS_REPOST.get())) {
            return false;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return false;
        }
        if (!SettingsRegistry.getBooleanOrDefault("newx.post_actions_media.confirm_repost", false)) {
            return false;
        }
        Activity activity = NewXUtils.findUsableActivity(null);
        if (activity == null) {
            return false;
        }
        return confirm(
                activity,
                StringRef.str("piko_newx_confirm_repost_dialog_title"),
                StringRef.str("piko_newx_confirm_repost_dialog_message"),
                StringRef.str("piko_newx_confirm_repost_dialog_action"),
                () -> {
                    BYPASS_REPOST.set(Boolean.TRUE);
                    try {
                        performRepost(repository, post, metadata);
                    } finally {
                        BYPASS_REPOST.remove();
                    }
                }
        );
    }

    /**
     * Intercepts Compose FollowButton clicks ({@code Function0<Unit>}) before optimistic UI state
     * changes or network requests occur.
     */
    public static boolean interceptComposeFollow(@Nullable Object clickLambda) {
        if (clickLambda == null) {
            return false;
        }
        if (Boolean.TRUE.equals(BYPASS_FOLLOW.get())) {
            return false;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return false;
        }
        if (!SettingsRegistry.getBooleanOrDefault("newx.post_actions_media.confirm_follow", false)) {
            return false;
        }
        if (!isPositiveFollowState(composeFollowStateNameOf(clickLambda))) {
            return false;
        }
        Activity activity = NewXUtils.findUsableActivity(null);
        if (activity == null) {
            return false;
        }
        return confirm(
                activity,
                StringRef.str("piko_newx_confirm_follow_dialog_title"),
                StringRef.str("piko_newx_confirm_follow_dialog_message"),
                StringRef.str("piko_newx_confirm_follow_dialog_action"),
                () -> {
                    BYPASS_FOLLOW.set(Boolean.TRUE);
                    try {
                        invokeFunction0(clickLambda);
                    } finally {
                        BYPASS_FOLLOW.remove();
                    }
                }
        );
    }

    /**
     * Intercepts direct friendship handler follow dispatches (e.g. profile header follow button).
     */
    public static boolean interceptDirectFollow(
            @Nullable Object handler,
            @Nullable Activity activity,
            @Nullable Object userId,
            @Nullable Object followState,
            @Nullable Object friendship
    ) {
        if (handler == null || userId == null || followState == null) {
            return false;
        }
        if (Boolean.TRUE.equals(BYPASS_FOLLOW.get())) {
            return false;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return false;
        }
        if (!SettingsRegistry.getBooleanOrDefault("newx.post_actions_media.confirm_follow", false)) {
            return false;
        }
        String stateName = followState instanceof Enum<?> ? ((Enum<?>) followState).name() : null;
        if (!isPositiveFollowState(stateName)) {
            return false;
        }
        Activity usable = resolveUsableActivity(activity);
        if (usable == null) {
            return false;
        }
        Activity targetActivity = activity != null ? activity : usable;
        return confirm(
                usable,
                StringRef.str("piko_newx_confirm_follow_dialog_title"),
                StringRef.str("piko_newx_confirm_follow_dialog_message"),
                StringRef.str("piko_newx_confirm_follow_dialog_action"),
                () -> {
                    BYPASS_FOLLOW.set(Boolean.TRUE);
                    try {
                        performDirectFollow(handler, targetActivity, userId, followState, friendship);
                    } finally {
                        BYPASS_FOLLOW.remove();
                    }
                }
        );
    }

    /**
     * Displays a lightweight {@link DialogView} asking the user to confirm before running
     * {@code onConfirm}. Returns {@code false} if the dialog could not be presented so callers
     * fail open instead of dropping user input.
     */
    public static boolean confirm(
            @NonNull Activity activity,
            @NonNull CharSequence title,
            @NonNull CharSequence message,
            @NonNull CharSequence confirmLabel,
            @NonNull Runnable onConfirm
    ) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        try {
            DialogView dialog = new DialogView(activity)
                    .setTitle(title)
                    .setSubtitle(message);

            ButtonView cancelButton = SettingsUi.dialogButton(
                    activity,
                    StringRef.str("piko_newx_settings_cancel")
            );
            cancelButton.setOnClickListener(v -> dialog.dismiss());
            dialog.addButton(cancelButton);

            ButtonView confirmButton = SettingsUi.dialogButton(activity, confirmLabel);
            confirmButton.setButtonStyle(ButtonView.ButtonStyle.FILLED);
            confirmButton.setOnClickListener(v -> {
                dialog.dismiss();
                onConfirm.run();
            });
            dialog.addButton(confirmButton);

            dialog.show();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Nullable
    private static Activity resolveUsableActivity(@Nullable Context preferred) {
        if (preferred instanceof Activity) {
            Activity candidate = (Activity) preferred;
            if (!candidate.isFinishing() && !candidate.isDestroyed()) {
                return candidate;
            }
        }
        return NewXUtils.findUsableActivity(preferred);
    }

    /** Patched at build time to extract {@code DidClickInlineActionEntry.inlineActionEntry.actionType.name()}. */
    @Nullable
    public static String clickedActionTypeNameOf(@Nullable Object event) {
        return null;
    }

    /** Patched at build time to call {@code ((Function1) sink).invoke(event)}. */
    public static void invokeFunction1(@Nullable Object sink, @Nullable Object event) {}

    /** Patched at build time to invoke {@code PostActionsRepository.repost(post, metadata)}. */
    public static void performRepost(
            @Nullable Object repository,
            @Nullable Object post,
            @Nullable Object metadata
    ) {}

    /** Patched at build time to read {@code FollowButtonClickLambda.followButtonState.name()}. */
    @Nullable
    public static String composeFollowStateNameOf(@Nullable Object clickLambda) {
        return null;
    }

    /** Patched at build time to call {@code ((Function0) clickLambda).invoke()}. */
    public static void invokeFunction0(@Nullable Object clickLambda) {}

    /** Patched at build time to invoke {@code FriendshipActionHandler.perform(activity, userId, state, friendship)}. */
    public static void performDirectFollow(
            @Nullable Object handler,
            @Nullable Activity activity,
            @Nullable Object userId,
            @Nullable Object followState,
            @Nullable Object friendship
    ) {}
}
