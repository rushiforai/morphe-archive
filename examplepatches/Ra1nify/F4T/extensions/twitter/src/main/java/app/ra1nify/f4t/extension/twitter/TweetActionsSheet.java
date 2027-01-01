package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/** Bottom-sheet actions for a tweet card. */
final class TweetActionsSheet {

    interface Listener {
        void onReply(TweetModel model);

        void onQuote(TweetModel model);

        default void onDeleted(TweetModel model) {
        }

        default void onEdit(TweetModel model) {
        }

        default void onEditHistory(TweetModel model) {
        }
    }

    private interface RowAction {
        void run();
    }

    private static final String OVERLAY_TAG = "f4t_tweet_actions_sheet";
    private static final int SCRIM_COLOR = 0x99000000;
    // Session-local highlighted tweet ids.
    private static final Set<Long> HIGHLIGHTED_TWEETS =
            Collections.synchronizedSet(new HashSet<Long>());

    private final Activity activity;
    private final HarpyTheme theme;
    private final TweetModel model;
    private final Listener listener;
    private final FrameLayout overlay;
    private final View scrim;
    private final LinearLayout panel;
    private boolean dismissed;

    private TweetActionsSheet(Activity activity, HarpyTheme theme, TweetModel model,
                              Listener listener) {
        this.activity = activity;
        this.theme = theme;
        this.model = model;
        this.listener = listener;

        overlay = new FrameLayout(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, android.view.KeyEvent event) {
                if (keyCode == android.view.KeyEvent.KEYCODE_BACK
                        && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                    dismiss();
                    return true;
                }
                return false;
            }
        });
        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        scrim = new View(activity);
        scrim.setBackgroundColor(SCRIM_COLOR);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, dp(8), 0, resourceDimen("navigation_bar_height") + dp(16));
        panel.setClickable(true);
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(theme.solidCard1);
        float radius = dp(12);
        panelBg.setCornerRadii(new float[]{radius, radius, radius, radius, 0f, 0f, 0f, 0f});
        panel.setBackground(panelBg);

        panel.addView(buildHandle());
        panel.addView(buildHeader());

        panel.addView(buildItem(HarpyIcons.Icon.REPLY,
                HarpyI18n.t("action.reply", "reply"), new RowAction() {
            @Override
            public void run() {
                if (listener != null) {
                    listener.onReply(model);
                }
            }
        }));
        panel.addView(buildItem(HarpyIcons.Icon.FEATHER,
                HarpyI18n.t("action.quote", "quote tweet"), new RowAction() {
            @Override
            public void run() {
                if (listener != null) {
                    listener.onQuote(model);
                }
            }
        }));
        UserModel currentUser = HarpyAccount.getCurrentUser();
        final boolean isOwnTweet = currentUser != null
                && model.authorHandle != null && !model.authorHandle.isEmpty()
                && model.authorHandle.equalsIgnoreCase(currentUser.screenName);
        if (!isOwnTweet && model.tweetId > 0) {
            panel.addView(buildItem(HarpyIcons.Icon.EYE_SLASH,
                    model.downvoted
                            ? HarpyI18n.t("action.undislike", "remove dislike")
                            : HarpyI18n.t("action.dislike", "dislike"),
                    true, new RowAction() {
                        @Override
                        public void run() {
                            toggleDisliked();
                        }
                    }));
        }
        if (isOwnTweet && model.tweetId > 0) {
            panel.addView(buildItem(HarpyIcons.Icon.PIN,
                    model.pinned
                            ? HarpyI18n.t("action.unpin_post", "unpin from profile")
                            : HarpyI18n.t("action.pin_post", "pin to profile"),
                    true, new RowAction() {
                        @Override
                        public void run() {
                            togglePinned();
                        }
                    }));
            final View highlightRow = buildItem(HarpyIcons.Icon.SUN,
                    isHighlightedLocally()
                            ? HarpyI18n.t("action.unhighlight_post", "remove from highlights")
                            : HarpyI18n.t("action.highlight_post", "add to highlights"),
                    true, new RowAction() {
                        @Override
                        public void run() {
                            toggleHighlighted();
                        }
                    });
            panel.addView(highlightRow);
            if (model.tweetId > 0L && HarpyBackend.isReady()
                    && HarpyBackend.get().tweets() != null) {
                HarpyBackend.get().tweets().isHighlighted(model.tweetId,
                        new BackendTypes.Callback<Boolean>() {
                            @Override
                            public void onSuccess(final Boolean serverHighlighted) {
                                if (serverHighlighted == null) return;
                                final boolean val = serverHighlighted.booleanValue();
                                if (val) {
                                    HIGHLIGHTED_TWEETS.add(Long.valueOf(model.tweetId));
                                } else {
                                    HIGHLIGHTED_TWEETS.remove(Long.valueOf(model.tweetId));
                                }
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (activity.isFinishing() || activity.isDestroyed()) return;
                                        if (highlightRow instanceof ViewGroup) {
                                            ViewGroup vg = (ViewGroup) highlightRow;
                                            for (int i = 0; i < vg.getChildCount(); i++) {
                                                View child = vg.getChildAt(i);
                                                if (child instanceof TextView) {
                                                    ((TextView) child).setText(val
                                                            ? HarpyI18n.t("action.unhighlight_post",
                                                                    "remove from highlights")
                                                            : HarpyI18n.t("action.highlight_post",
                                                                    "add to highlights"));
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                });
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                            }
                        });
            }
            panel.addView(buildItem(HarpyIcons.Icon.EDIT,
                    HarpyI18n.t("action.edit_post", "edit post"), true,
                    new RowAction() {
                        @Override
                        public void run() {
                            if (activity instanceof HarpyActivity) {
                                ((HarpyActivity) activity).openEditTweet(model);
                            } else if (listener != null) {
                                listener.onEdit(model);
                            }
                        }
                    }));
            panel.addView(buildItemColored(HarpyIcons.Icon.DELETE,
                    HarpyI18n.t("action.delete", "delete"), theme.error, true,
                    new RowAction() {
                        @Override
                        public void run() {
                            confirmDelete();
                        }
                    }));
        }
        if (model.tweetId > 0) {
            panel.addView(buildItem(HarpyIcons.Icon.HISTORY,
                    HarpyI18n.t("action.edit_history", "view edit history"), true,
                    new RowAction() {
                        @Override
                        public void run() {
                            if (activity instanceof HarpyActivity) {
                                ((HarpyActivity) activity).openEditHistory(model);
                            } else if (listener != null) {
                                listener.onEditHistory(model);
                            }
                        }
                    }));
        }
        panel.addView(buildItem(HarpyIcons.Icon.BOOKMARK,
                model.bookmarked
                        ? HarpyI18n.t("action.remove_bookmark", "remove bookmark")
                        : HarpyI18n.t("action.bookmark", "bookmark"),
                true, new RowAction() {
                    @Override
                    public void run() {
                        boolean nextBookmarked = !model.bookmarked;
                        model.bookmarked = nextBookmarked;
                        boolean dispatched = PostActions.setBookmarked(model, nextBookmarked, null);
                        HarpyToast.show(activity, theme,
                                dispatched
                                        ? (model.bookmarked
                                                ? HarpyI18n.t("action.bookmarked", "bookmarked")
                                                : HarpyI18n.t("action.bookmark_removed", "bookmark removed"))
                                        : HarpyI18n.t("action.bookmark_queued", "bookmark queued locally"),
                                false);
                    }
                }));
        if (model.tweetId > 0L) {
            panel.addView(buildItem(HarpyIcons.Icon.FOLDER,
                    HarpyI18n.t("bookmarks.add_to_folder", "add to folder"),
                    true, new RowAction() {
                        @Override
                        public void run() {
                            showBookmarkFolderPicker();
                        }
                    }));
        }
        final boolean hasText = model.text != null && !model.text.isEmpty();
        panel.addView(buildItem(HarpyIcons.Icon.COPY,
                HarpyI18n.t("action.copy_text", "copy tweet text"),
                hasText, new RowAction() {
            @Override
            public void run() {
                if (!hasText) return;
                try {
                    ClipboardManager clipboard = (ClipboardManager)
                            activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(ClipData.newPlainText("tweet text", model.text));
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("action.copied_text", "copied tweet text"),
                                false);
                    }
                } catch (Throwable ignored) {
                }
            }
        }));
        panel.addView(buildItem(HarpyIcons.Icon.SHARE,
                HarpyI18n.t("action.share", "share..."), true, new RowAction() {
            @Override
            public void run() {
                try {
                    String shareText = model.tweetId > 0
                            ? "https://x.com/"
                            + (model.authorHandle != null && !model.authorHandle.isEmpty()
                            ? model.authorHandle : "i") + "/status/" + model.tweetId
                            : model.text;
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, shareText);
                    Intent chooser = Intent.createChooser(send,
                            HarpyI18n.t("action.share_tweet", "share tweet"));
                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(chooser);
                } catch (Throwable ignored) {
                }
            }
        }));
        panel.addView(buildItem(HarpyIcons.Icon.SEND,
                HarpyI18n.t("action.share_to_dm", "send via DM"), true, new RowAction() {
            @Override
            public void run() {
                showShareToDmDialog();
            }
        }));
        if (!isOwnTweet && model.authorId != null && !model.authorId.isEmpty()) {
            panel.addView(buildItem(HarpyIcons.Icon.LIST_BULLET,
                    HarpyI18n.t("action.add_to_list", "add author to list"), true, new RowAction() {
                @Override
                public void run() {
                    showAddToListDialog();
                }
            }));
            panel.addView(buildItem(HarpyIcons.Icon.EYE_SLASH,
                    HarpyI18n.tf("action.mute_author", "mute @%s",
                            !model.authorHandle.isEmpty() ? model.authorHandle : "user"),
                    true, new RowAction() {
                @Override
                public void run() {
                    muteAuthor();
                }
            }));
        }
        if (model.tweetId > 0) {
            panel.addView(buildItem(HarpyIcons.Icon.INFO,
                    HarpyI18n.t("action.community_note", "write / request community note"),
                    new RowAction() {
                @Override
                public void run() {
                    NavIntents.openLink(activity,
                            "https://x.com/i/birdwatch/t/" + model.tweetId);
                }
            }));
        }
        if (!isOwnTweet && model.tweetId > 0) {
            panel.addView(buildItem(HarpyIcons.Icon.CLOSE,
                    HarpyI18n.t("action.not_interested", "not interested in this post"),
                    true, new RowAction() {
                @Override
                public void run() {
                    hidePostLocally();
                }
            }));
            panel.addView(buildItemColored(HarpyIcons.Icon.SHIELD,
                    HarpyI18n.t("action.report_post", "report post"), theme.error, true,
                    new RowAction() {
                @Override
                public void run() {
                    NavIntents.openLink(activity,
                            "https://x.com/i/safety/report_story?source=post&reported_tweet_id="
                                    + model.tweetId);
                }
            }));
        }
        int panelWidth = HarpyLayout.sheetPanelMaxWidthPx(activity);
        overlay.addView(panel, new FrameLayout.LayoutParams(
                panelWidth > 0 ? panelWidth : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
    }

    static void show(Activity activity, HarpyTheme theme, TweetModel model, Listener listener) {
        if (activity == null || theme == null || model == null) return;
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(OVERLAY_TAG) != null) return;
        TweetActionsSheet sheet = new TweetActionsSheet(activity, theme, model, listener);
        sheet.attach(decor);
    }

    private void attach(ViewGroup decor) {
        decor.addView(overlay);
        overlay.requestFocus();
        int fallbackHeight = activity.getResources().getDisplayMetrics().heightPixels;
        scrim.setAlpha(0f);
        panel.setTranslationY(fallbackHeight);
        panel.post(new Runnable() {
            @Override
            public void run() {
                if (dismissed) return;
                int height = panel.getHeight();
                float start = height > 0 ? height : panel.getTranslationY();
                panel.setTranslationY(start);
                panel.animate().translationY(0f).setDuration(250).start();
                scrim.animate().alpha(1f).setDuration(180).start();
            }
        });
    }

    private View buildHandle() {
        View handle = new View(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.text, 0x33));
        bg.setCornerRadius(dp(2));
        handle.setBackground(bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(50), dp(4));
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dp(4);
        params.bottomMargin = dp(8);
        handle.setLayoutParams(params);
        return handle;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_HORIZONTAL);
        header.setPadding(dp(16), dp(4), dp(16), dp(8));

        String author = !model.authorName.isEmpty() ? model.authorName : model.authorHandle;
        TextView name = new TextView(activity);
        name.setText(author);
        name.setTextSize(16);
        name.setTypeface(Fonts.comfortaaLight(activity));
        name.setTextColor(theme.primary);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(name, new LinearLayout.LayoutParams(-1, -2));

        StringBuilder sub = new StringBuilder();
        if (!model.authorHandle.isEmpty()) sub.append('@').append(model.authorHandle);
        if (model.createdAtMs > 0) {
            if (sub.length() > 0) sub.append(" · ");
            String fmt = theme.use24Hour ? "MMM d, yyyy · HH:mm" : "MMM d, yyyy · h:mm a";
            sub.append(new SimpleDateFormat(fmt, Locale.US)
                    .format(new Date(model.createdAtMs)));
        }
        if (sub.length() > 0) {
            TextView meta = new TextView(activity);
            meta.setText(sub.toString());
            meta.setTextSize(13);
            meta.setTypeface(Fonts.comfortaaLight(activity));
            meta.setTextColor(theme.primary);
            meta.setGravity(Gravity.CENTER);
            meta.setSingleLine(true);
            meta.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            metaParams.topMargin = dp(4);
            header.addView(meta, metaParams);
        }
        return header;
    }

    private View buildItem(HarpyIcons.Icon icon, String label, final RowAction action) {
        return buildItem(icon, label, true, action);
    }

    private View buildItem(HarpyIcons.Icon icon, String label, boolean enabled,
                           final RowAction action) {
        return buildItemColored(icon, label, theme.text, enabled, action);
    }

    private View buildItemColored(HarpyIcons.Icon icon, String label, int labelColor,
                                  boolean enabled, final RowAction action) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(16), 0);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));
        row.setEnabled(enabled);
        row.setAlpha(enabled ? 1f : 0.45f);

        FrameLayout slot = new FrameLayout(activity);
        int size = dp(20);
        ImageView iconView = HarpyIcons.create(activity, icon, size, theme.text);
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(size, size);
        iconParams.gravity = Gravity.CENTER;
        slot.addView(iconView, iconParams);
        row.addView(slot, new LinearLayout.LayoutParams(
                dp(40), LinearLayout.LayoutParams.MATCH_PARENT));

        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(16);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(labelColor);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(text, textParams);

        HarpyA11y.decorative(iconView);
        HarpyA11y.button(row, label);
        row.setOnClickListener(enabled ? new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
                action.run();
            }
        } : null);
        return row;
    }

    private void confirmDelete() {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_delete_tweet_dialog")
                .title(HarpyI18n.t("action.delete_confirm_title", "delete tweet?"))
                .message(HarpyI18n.t("action.delete_confirm_message",
                        "this cannot be undone"))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("action.delete", "delete"),
                        true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                HarpyBackend.get().tweets().deleteTweet(model.tweetId, new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (activity.isFinishing()
                                                                || activity.isDestroyed()) {
                                                            return;
                                                        }
                                                        if (ok != null && ok.booleanValue()) {
                                                            androideToast(HarpyI18n.t(
                                                                    "action.deleted",
                                                                    "tweet deleted"));
                                                            if (listener != null) {
                                                                listener.onDeleted(model);
                                                            }
                                                        } else {
                                                            androideToast(HarpyI18n.t(
                                                                    "action.failed",
                                                                    "action failed"));
                                                        }
                                                    }
                                                });
                                            
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final Boolean ok = Boolean.FALSE;

                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (activity.isFinishing()
                                                                || activity.isDestroyed()) {
                                                            return;
                                                        }
                                                        if (ok != null && ok.booleanValue()) {
                                                            androideToast(HarpyI18n.t(
                                                                    "action.deleted",
                                                                    "tweet deleted"));
                                                            if (listener != null) {
                                                                listener.onDeleted(model);
                                                            }
                                                        } else {
                                                            androideToast(HarpyI18n.t(
                                                                    "action.failed",
                                                                    "action failed"));
                                                        }
                                                    }
                                                });
                                            
                    }
                });
                            }
                        })
                .show();
    }

    private void androideToast(String message) {
        HarpyToast.show(activity, theme, message, false);
    }

    private boolean isHighlightedLocally() {
        return HIGHLIGHTED_TWEETS.contains(Long.valueOf(model.tweetId));
    }

    private void togglePinned() {
        final boolean next = !model.pinned;
        HarpyBackend.get().tweets().setPinned(model.tweetId, next,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                if (Boolean.TRUE.equals(ok)) {
                                    model.pinned = next;
                                    androideToast(HarpyI18n.t(next ? "action.pinned" : "action.unpinned",
                                            next ? "pinned to profile" : "removed from profile"));
                                } else {
                                    androideToast(HarpyI18n.t("action.failed", "action failed"));
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!activity.isFinishing() && !activity.isDestroyed()) {
                                    androideToast(HarpyI18n.t("action.failed", "action failed"));
                                }
                            }
                        });
                    }
                });
    }

    private void toggleDisliked() {
        final boolean next = !model.downvoted;
        HarpyBackend.get().tweets().setDisliked(model.tweetId, next,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                if (Boolean.TRUE.equals(ok)) {
                                    model.downvoted = next;
                                    androideToast(HarpyI18n.t(
                                            next ? "action.disliked" : "action.undisliked",
                                            next ? "disliked" : "dislike removed"));
                                } else {
                                    androideToast(HarpyI18n.t("action.failed", "action failed"));
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!activity.isFinishing() && !activity.isDestroyed()) {
                                    androideToast(HarpyI18n.t("action.failed", "action failed"));
                                }
                            }
                        });
                    }
                });
    }

    private void toggleHighlighted() {
        final boolean next = !isHighlightedLocally();
        HarpyBackend.get().tweets().setHighlighted(model.tweetId, next,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                if (Boolean.TRUE.equals(ok)) {
                                    if (next) {
                                        HIGHLIGHTED_TWEETS.add(Long.valueOf(model.tweetId));
                                    } else {
                                        HIGHLIGHTED_TWEETS.remove(Long.valueOf(model.tweetId));
                                    }
                                    androideToast(HarpyI18n.t(
                                            next ? "action.highlighted" : "action.unhighlighted",
                                            next ? "added to highlights" : "removed from highlights"));
                                } else {
                                    androideToast(HarpyI18n.t("action.failed", "action failed"));
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!activity.isFinishing() && !activity.isDestroyed()) {
                                    androideToast(HarpyI18n.t("action.failed", "action failed"));
                                }
                            }
                        });
                    }
                });
    }

    private void muteAuthor() {
        if (model.authorId == null || model.authorId.isEmpty()) return;
        HarpyBackend.get().users().setMuting(model.authorId, true,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                if (Boolean.TRUE.equals(ok)) {
                                    androideToast(HarpyI18n.tf("action.muted_author",
                                            "muted @%s", model.authorHandle));
                                } else {
                                    androideToast(HarpyI18n.t("action.failed", "action failed"));
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!activity.isFinishing() && !activity.isDestroyed()) {
                                    androideToast(HarpyI18n.t("action.failed", "action failed"));
                                }
                            }
                        });
                    }
                });
    }

    private static boolean hasText(String value) {
        return value != null && !value.isEmpty();
    }

    private void hidePostLocally() {
        FilterState.hideTweet(activity, model.tweetId);
        // Send negative feedback and hide tweet locally.
        if (HarpyBackend.isReady() && HarpyBackend.get().tweets() != null
                && (hasText(model.notInterestedFeedbackEncoded)
                || hasText(model.notInterestedFeedbackUrl)
                || hasText(model.notInterestedFeedbackMetadata))) {
            HarpyBackend.get().tweets().submitNegativeFeedback(
                    model.notInterestedFeedbackEncoded,
                    model.notInterestedFeedbackUrl,
                    model.notInterestedFeedbackMetadata,
                    null);
        }
        androideToast(HarpyI18n.t("action.not_interested_done",
                "we'll show fewer posts like this"));
        if (listener != null) {
            listener.onDeleted(model);
        }
    }

    private void showBookmarkFolderPicker() {
        if (model.tweetId <= 0L || !HarpyBackend.isReady()
                || HarpyBackend.get().tweets() == null) {
            return;
        }
        final LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        final TextView loading = new TextView(activity);
        loading.setText(HarpyI18n.t("common.loading", "loading..."));
        loading.setTextSize(14);
        loading.setTextColor(theme.subtext);
        loading.setPadding(dp(8), dp(12), dp(8), dp(12));
        box.addView(loading);
        final HarpyDialog dialog = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("bookmarks.add_to_folder", "add to folder"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
        HarpyBackend.get().tweets().fetchBookmarkCollections(null, String.valueOf(model.tweetId),
                new BackendTypes.Callback<BackendTypes.PageResult<BackendTypes.BookmarkCollection>>() {
                    @Override
                    public void onSuccess(
                            final BackendTypes.PageResult<BackendTypes.BookmarkCollection> page) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                box.removeAllViews();
                                if (page == null || page.items == null || page.items.isEmpty()) {
                                    TextView empty = new TextView(activity);
                                    empty.setText(HarpyI18n.t("bookmarks.no_folders",
                                            "no bookmark folders"));
                                    empty.setTextColor(theme.subtext);
                                    empty.setPadding(dp(8), dp(12), dp(8), dp(12));
                                    box.addView(empty);
                                    return;
                                }
                                for (int i = 0; i < page.items.size(); i++) {
                                    final BackendTypes.BookmarkCollection col = page.items.get(i);
                                    if (col == null || col.id == null || col.id.isEmpty()) continue;
                                    final boolean inFolder = col.containsTweet;
                                    TextView row = new TextView(activity);
                                    row.setText((inFolder ? "\u2713 " : "") + col.name);
                                    row.setTextSize(15);
                                    row.setTextColor(inFolder ? theme.primary : theme.text);
                                    row.setPadding(dp(8), dp(12), dp(8), dp(12));
                                    row.setBackground(HarpyButtons.transparentRipple(
                                            activity, theme, 8));
                                    row.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            dialog.dismiss();
                                            BackendTypes.Callback<Boolean> cb =
                                                    new BackendTypes.Callback<Boolean>() {
                                                        @Override
                                                        public void onSuccess(Boolean ok) {
                                                            activity.runOnUiThread(new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    if (activity.isFinishing()
                                                                            || activity.isDestroyed()) {
                                                                        return;
                                                                    }
                                                                    androideToast(inFolder
                                                                            ? HarpyI18n.t(
                                                                                    "bookmarks.removed_from_folder",
                                                                                    "removed from folder")
                                                                            : HarpyI18n.t(
                                                                                    "bookmarks.added_to_folder",
                                                                                    "added to folder"));
                                                                }
                                                            });
                                                        }

                                                        @Override
                                                        public void onError(BackendTypes.Error err) {
                                                            activity.runOnUiThread(new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    if (activity.isFinishing()
                                                                            || activity.isDestroyed()) {
                                                                        return;
                                                                    }
                                                                    androideToast(HarpyI18n.t(
                                                                            "action.failed",
                                                                            "action failed"));
                                                                }
                                                            });
                                                        }
                                                    };
                                            if (inFolder) {
                                                HarpyBackend.get().tweets()
                                                        .removeTweetFromBookmarkCollection(
                                                                col.id, model.tweetId, cb);
                                            } else {
                                                HarpyBackend.get().tweets()
                                                        .addTweetToBookmarkCollection(
                                                                col.id, model.tweetId, cb);
                                            }
                                        }
                                    });
                                    box.addView(row);
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                box.removeAllViews();
                                TextView fail = new TextView(activity);
                                fail.setText(HarpyI18n.t("bookmarks.sync_failed",
                                        "failed to sync folder"));
                                fail.setTextColor(theme.subtext);
                                fail.setPadding(dp(8), dp(12), dp(8), dp(12));
                                box.addView(fail);
                            }
                        });
                    }
                });
    }

    private void showAddToListDialog() {
        if (model.authorId == null || model.authorId.isEmpty()) return;
        final LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        final TextView loading = new TextView(activity);
        loading.setText(HarpyI18n.t("common.loading", "loading..."));
        loading.setTextSize(14);
        loading.setTextColor(theme.subtext);
        loading.setPadding(dp(8), dp(12), dp(8), dp(12));
        box.addView(loading);
        final HarpyDialog dialog = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("action.add_to_list", "add author to list"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
        HarpyBackend.get().lists().fetchListManagement(null,
                new BackendTypes.Callback<BackendTypes.PageResult<ListModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<ListModel> page) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                box.removeAllViews();
                                if (page == null || page.items == null || page.items.isEmpty()) {
                                    TextView empty = new TextView(activity);
                                    empty.setText(HarpyI18n.t("lists.empty", "no lists found"));
                                    empty.setTextColor(theme.subtext);
                                    empty.setPadding(dp(8), dp(12), dp(8), dp(12));
                                    box.addView(empty);
                                    return;
                                }
                                int added = 0;
                                for (int i = 0; i < page.items.size() && added < 10; i++) {
                                    final ListModel list = page.items.get(i);
                                    if (list == null || !list.isOwned || list.id.isEmpty()) continue;
                                    TextView row = new TextView(activity);
                                    row.setText(list.name);
                                    row.setTextSize(15);
                                    row.setTextColor(theme.text);
                                    row.setPadding(dp(8), dp(12), dp(8), dp(12));
                                    row.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            dialog.dismiss();
                                            HarpyBackend.get().lists().addListMember(
                                                    list.id, model.authorId,
                                                    new BackendTypes.Callback<Boolean>() {
                                                        @Override
                                                        public void onSuccess(final Boolean ok) {
                                                            activity.runOnUiThread(new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    androideToast(Boolean.TRUE.equals(ok)
                                                                            ? HarpyI18n.tf("action.added_to_list",
                                                                                    "added to %s", list.name)
                                                                            : HarpyI18n.t("action.failed",
                                                                                    "action failed"));
                                                                }
                                                            });
                                                        }

                                                        @Override
                                                        public void onError(BackendTypes.Error err) {
                                                            activity.runOnUiThread(new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    androideToast(HarpyI18n.t("action.failed",
                                                                            "action failed"));
                                                                }
                                                            });
                                                        }
                                                    });
                                        }
                                    });
                                    box.addView(row);
                                    added++;
                                }
                                if (added == 0) {
                                    TextView empty = new TextView(activity);
                                    empty.setText(HarpyI18n.t("lists.empty", "no lists found"));
                                    empty.setTextColor(theme.subtext);
                                    empty.setPadding(dp(8), dp(12), dp(8), dp(12));
                                    box.addView(empty);
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (activity.isFinishing() || activity.isDestroyed()) return;
                                loading.setText(HarpyI18n.t("common.load_failed",
                                        "something went wrong"));
                            }
                        });
                    }
                });
    }

    private void showShareToDmDialog() {
        final String shareUrl = model.tweetId > 0
                ? "https://x.com/"
                        + (model.authorHandle != null && !model.authorHandle.isEmpty()
                        ? model.authorHandle : "i") + "/status/" + model.tweetId
                : (model.text != null ? model.text : "");
        if (shareUrl.isEmpty()) return;
        java.util.List<MessagesModel.Conversation> convs = HarpyBackend.get().dm().getConversations();
        final LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        if (convs == null || convs.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("action.dm_empty", "no recent conversations"));
            empty.setTextSize(14);
            empty.setTextColor(theme.subtext);
            empty.setPadding(dp(8), dp(12), dp(8), dp(12));
            box.addView(empty);
            new HarpyDialog.Builder(activity, theme)
                    .title(HarpyI18n.t("action.share_to_dm", "send via DM"))
                    .view(box)
                    .negativeButton(HarpyI18n.t("common.close", "close"), null)
                    .show();
            return;
        }
        final HarpyDialog[] holder = new HarpyDialog[1];
        int limit = Math.min(8, convs.size());
        for (int i = 0; i < limit; i++) {
            final MessagesModel.Conversation conv = convs.get(i);
            if (conv == null || conv.conversationId == null || conv.conversationId.isEmpty()) continue;
            final String title = conv.title != null && !conv.title.isEmpty()
                    ? conv.title : conv.conversationId;
            TextView row = new TextView(activity);
            row.setText(title);
            row.setTextSize(15);
            row.setTextColor(theme.text);
            row.setPadding(dp(8), dp(12), dp(8), dp(12));
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (holder[0] != null) holder[0].dismiss();
                    HarpyBackend.get().dm().sendText(conv.conversationId, shareUrl,
                            new BackendTypes.Callback<Boolean>() {
                                @Override
                                public void onSuccess(final Boolean ok) {
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            androideToast(Boolean.TRUE.equals(ok)
                                                    ? HarpyI18n.tf("action.sent_to_dm",
                                                            "sent to %s", title)
                                                    : HarpyI18n.t("action.failed",
                                                            "action failed"));
                                        }
                                    });
                                }

                                @Override
                                public void onError(BackendTypes.Error err) {
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            androideToast(HarpyI18n.t("action.failed",
                                                    "action failed"));
                                        }
                                    });
                                }
                            });
                }
            });
            box.addView(row);
        }
        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("action.share_to_dm", "send via DM"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
    }

    private int resourceDimen(String name) {
        int id = activity.getResources().getIdentifier(name, "dimen", "android");
        return id != 0 ? activity.getResources().getDimensionPixelSize(id) : 0;
    }

    private void dismiss() {
        if (dismissed) return;
        dismissed = true;
        scrim.animate().cancel();
        panel.animate().cancel();
        float target = panel.getHeight();
        if (target <= 0f) target = panel.getTranslationY();
        if (target <= 0f) {
            target = activity.getResources().getDisplayMetrics().heightPixels;
        }
        panel.animate().translationY(target).setDuration(150).start();
        scrim.animate().alpha(0f).setDuration(150).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        }).start();
        scrim.setClickable(false);
        panel.setClickable(false);
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
