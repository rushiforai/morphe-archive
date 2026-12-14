/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5545
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.function.Consumer;

import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.utils.ThemeUtils;

/**
 * Asks how to open a video link of another app, above that app.
 * The video is shown first, as the other app may show only the link.
 * <p>
 * Closing the sheet without a choice, with back, outside of it or by leaving, opens nothing.
 * The activity is not exported and checks its link again, as it is the only extra it reads.
 */
public class GhostLinkActivity extends Activity {

    /**
     * The link that is asked about, as text. No other extra of the intent that opened the link is used.
     */
    private static final String EXTRA_LINK = "morphe_ghost_link";

    private static final int ANIMATION_DURATION_MILLISECONDS = 250;

    @Nullable
    private SheetBottomDialog.SlideDialog dialog;

    static Intent createIntent(Context context, String link) {
        return new Intent(context, GhostLinkActivity.class).putExtra(EXTRA_LINK, link);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            GhostExternalLinks.Link link = GhostExternalLinks.parseLink(getIntent().getStringExtra(EXTRA_LINK));
            if (link == null || !GhostPlayPatch.isEnabled()) {
                finish();
                return;
            }
            GhostExternalLinks.onPromptCreated(this, link.url);
            dialog = showSheet(this, link, opened -> {
                if (!isFinishing()) finish();
            });
        } catch (Exception ex) {
            Logger.printException(() -> "onCreate failure", ex);
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            dialog.setOnDismissListener(null);
            dialog.dismissWithoutAnimation();
            dialog = null;
        }
        GhostExternalLinks.onPromptDestroyed(this);
        super.onDestroy();
    }

    static SheetBottomDialog.SlideDialog showSheet(Activity owner, GhostExternalLinks.Link link,
                                                   Consumer<Boolean> onDismiss) {
        // Use the same sheet theme whether the window is translucent or belongs to the stock launcher.
        Context context = new ContextThemeWrapper(owner, BaseThemeUtils.isDarkModeEnabled()
                ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);
        final int foreground = ThemeUtils.getAppForegroundColor();

        SheetBottomDialog.DraggableLinearLayout root = SheetBottomDialog.createMainLayout(context, null);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Dim.dp16, Dim.dp16, Dim.dp16, Dim.dp16);
        root.addView(content);

        // Video.
        LinearLayout video = new LinearLayout(context);
        video.setOrientation(LinearLayout.HORIZONTAL);
        video.setGravity(Gravity.CENTER_VERTICAL);
        content.addView(video);

        ImageView thumbnail = new ImageView(context);
        thumbnail.setLayoutParams(new LinearLayout.LayoutParams(Dim.dp(112), Dim.dp(63)));
        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.setBackground(GhostTheme.roundedRect(Dim.dp8, GhostTheme.subtleSurface()));
        thumbnail.setClipToOutline(true);
        video.addView(thumbnail);

        FrameLayout details = new FrameLayout(context);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        detailsParams.leftMargin = Dim.dp12;
        details.setLayoutParams(detailsParams);
        video.addView(details);

        LinearLayout placeholder = new LinearLayout(context);
        placeholder.setOrientation(LinearLayout.VERTICAL);
        placeholder.addView(createBar(context, 0.92f, Dim.dp10, 0));
        placeholder.addView(createBar(context, 0.6f, Dim.dp10, Dim.dp6));
        placeholder.addView(createBar(context, 0.38f, Dim.dp8, Dim.dp10));
        details.addView(placeholder);

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setVisibility(View.INVISIBLE);
        details.addView(texts);

        TextView title = new TextView(context);
        title.setTextColor(foreground);
        title.setTextSize(14f);
        title.setTypeface(null, Typeface.BOLD);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(title);

        TextView channel = new TextView(context);
        channel.setTextColor(GhostTheme.mutedText());
        channel.setTextSize(12f);
        channel.setSingleLine(true);
        channel.setEllipsize(TextUtils.TruncateAt.END);
        channel.setPadding(0, Dim.dp2, 0, 0);
        texts.addView(channel);

        // Choices.
        CheckBox remember = new CheckBox(context);
        Choice choice = new Choice(owner, link);
        LinearLayout ghostCard = createChoiceCard(context, true, foreground,
                v -> choice.choose(true, remember.isChecked()));
        ((LinearLayout.LayoutParams) ghostCard.getLayoutParams()).topMargin = Dim.dp16;
        content.addView(ghostCard);
        content.addView(createChoiceCard(context, false, foreground,
                v -> choice.choose(false, remember.isChecked())));

        remember.setText(str("morphe_ghost_play_external_links_remember"));
        remember.setTextColor(foreground);
        remember.setTextSize(13f);
        remember.setButtonTintList(ColorStateList.valueOf(GhostTheme.accent()));
        LinearLayout.LayoutParams rememberParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rememberParams.topMargin = Dim.dp8;
        remember.setLayoutParams(rememberParams);
        content.addView(remember);

        var sheet = SheetBottomDialog.createSlideDialog(context, root, ANIMATION_DURATION_MILLISECONDS);
        choice.sheet = sheet;
        // Closing the sheet without a choice opens nothing.
        sheet.setOnDismissListener(d -> onDismiss.accept(choice.opened));
        sheet.show();

        loadPreview(owner, link, thumbnail, placeholder, texts, title, channel);
        return sheet;
    }

    /**
     * Grey bar in place of a line of text that is loading.
     */
    private static View createBar(Context context, float widthShare, int height, int topMargin) {
        LinearLayout row = new LinearLayout(context);
        row.setWeightSum(1f);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, height);
        rowParams.topMargin = topMargin;
        row.setLayoutParams(rowParams);

        View bar = new View(context);
        bar.setBackground(GhostTheme.roundedRect(Dim.dp4, GhostTheme.subtleSurface()));
        bar.setLayoutParams(new LinearLayout.LayoutParams(0, height, widthShare));
        row.addView(bar);
        return row;
    }

    /**
     * Card of the Ghost mode quick menu.
     */
    private static LinearLayout createChoiceCard(Context context, boolean ghost, int foreground,
                                                 View.OnClickListener onClick) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(Dim.dp12, Dim.dp12, Dim.dp12, Dim.dp12);
        card.setBackground(ghost
                ? GhostTheme.outlinedRect(Dim.dp(14), GhostTheme.accentSoft(), Dim.dp1, GhostTheme.accentBorder())
                : GhostTheme.outlinedRect(Dim.dp(14), GhostTheme.cardSurface(), Dim.dp1, GhostTheme.subtleBorder()));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.topMargin = Dim.dp10;
        card.setLayoutParams(cardParams);
        card.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
            onClick.onClick(v);
        });

        FrameLayout orb = new FrameLayout(context);
        int orbSize = Dim.dp(44);
        orb.setLayoutParams(new LinearLayout.LayoutParams(orbSize, orbSize));
        orb.setBackground(ghost
                ? GhostTheme.morpheGradientCircle(Dim.dp1, GhostTheme.accentBorder())
                : GhostTheme.circle(GhostTheme.subtleSurface(), Dim.dp1, GhostTheme.subtleBorder()));
        ImageView icon = new ImageView(context);
        int iconSize = ghost ? Dim.dp24 : Dim.dp20;
        icon.setLayoutParams(new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER));
        icon.setImageResource(ResourceUtils.getIdentifier(ResourceType.DRAWABLE,
                ghost ? "morphe_ghost_play_flyout" : "morphe_ghost_play_open_normally"));
        icon.setImageTintList(ColorStateList.valueOf(ghost ? GhostTheme.onAccent() : foreground));
        orb.addView(icon);
        card.addView(orb);

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textsParams.leftMargin = Dim.dp12;
        texts.setLayoutParams(textsParams);

        TextView title = new TextView(context);
        title.setText(str(ghost
                ? "morphe_ghost_play_external_links_open_ghost"
                : "morphe_ghost_play_external_links_entry_normal"));
        title.setTextColor(foreground);
        title.setTextSize(15f);
        title.setTypeface(null, Typeface.BOLD);
        texts.addView(title);

        TextView hint = new TextView(context);
        hint.setText(str(ghost
                ? "morphe_ghost_play_external_links_open_ghost_hint"
                : "morphe_ghost_play_external_links_open_normally_hint"));
        hint.setTextColor(GhostTheme.mutedText());
        hint.setTextSize(11.5f);
        texts.addView(hint);

        card.addView(texts);
        return card;
    }

    private static void loadPreview(Activity owner, GhostExternalLinks.Link link, ImageView thumbnail,
                                    View placeholder, View texts, TextView title, TextView channel) {
        Utils.runOnBackgroundThread(() -> {
            Bitmap bitmap = GhostLinkPreview.loadThumbnail(link.videoId);
            if (bitmap != null) {
                Utils.runOnMainThread(() -> {
                    if (!owner.isDestroyed()) thumbnail.setImageBitmap(bitmap);
                });
            }
        });
        Utils.runOnBackgroundThread(() -> {
            GhostLinkPreview.Details details = GhostLinkPreview.loadDetails(link.videoId);
            Utils.runOnMainThread(() -> {
                if (owner.isDestroyed()) return;

                if (details == null || details.title.isEmpty()) {
                    title.setText(link.url);
                    channel.setText(str("morphe_ghost_play_external_links_no_details"));
                } else {
                    title.setText(details.title);
                    channel.setText(details.author);
                }
                placeholder.setVisibility(View.GONE);
                texts.setVisibility(View.VISIBLE);
            });
        });
    }

    private static final class Choice {
        private final Activity owner;
        private final GhostExternalLinks.Link link;
        private SheetBottomDialog.SlideDialog sheet;
        private boolean chosen;
        private boolean opened;

        private Choice(Activity owner, GhostExternalLinks.Link link) {
            this.owner = owner;
            this.link = link;
        }

        private void choose(boolean ghost, boolean remember) {
            if (chosen) return;
            chosen = true;
            try {
                if (!GhostPlayPatch.isEnabled()) return;
                if (remember) {
                    Settings.GHOST_PLAY_EXTERNAL_LINKS.save(ghost
                            ? GhostExternalLinks.Mode.GHOST
                            : GhostExternalLinks.Mode.NORMAL);
                    Utils.showToastLong(str("morphe_ghost_play_external_links_remembered_toast"));
                }
                if (ghost) GhostPlayPatch.prepareExternalGhostLaunch(link.videoId);

                // The app opens the link as one of its own, so it does not ask again.
                opened = GhostExternalLinks.openInApp(owner, link.url);
                if (!opened && ghost) GhostPlayPatch.cancelGhostLaunch(link.videoId);
            } catch (Exception ex) {
                Logger.printException(() -> "choose failure", ex);
            } finally {
                sheet.dismiss();
            }
        }
    }
}
