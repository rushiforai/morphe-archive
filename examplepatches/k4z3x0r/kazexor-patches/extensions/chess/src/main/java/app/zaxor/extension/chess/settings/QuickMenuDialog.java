package app.zaxor.extension.chess.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.board.Blindfold;
import app.zaxor.extension.chess.board.Coordinates;
import app.zaxor.extension.chess.board.Speech;
import app.zaxor.extension.chess.misc.KeepScreenOn;
import app.zaxor.extension.chess.x0r.AudioHapticsControl;
import app.zaxor.extension.chess.x0r.BiometricAppLock;
import app.zaxor.extension.chess.x0r.DisplayControls;
import app.zaxor.extension.chess.x0r.NightDimmer;
import app.zaxor.extension.chess.x0r.OpeningExplorer;
import app.zaxor.extension.chess.x0r.PgnExport;
import app.zaxor.extension.chess.x0r.SoundPacks;
import app.zaxor.extension.chess.x0r.ZenMode;

/**
 * Instant top-bar long-press Quick Menu for Chess X0R (Royal Atelier Animated Bottom Sheet).
 */
public final class QuickMenuDialog {
    private static volatile WeakReference<Dialog> activeDialog = new WeakReference<>(null);

    private QuickMenuDialog() {}

    public static void dismissActive() {
        Dialog d = activeDialog.get();
        activeDialog = new WeakReference<>(null);
        if (d != null) {
            try {
                if (d.isShowing()) d.dismiss();
            } catch (Throwable ignored) {}
        }
    }

    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (BiometricAppLock.isLocked()) return;
        StudioThemeEngine.Tokens t = StudioThemeEngine.resolve(activity);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);

        Dialog[] holder = new Dialog[1];

        // Live Quick Toggles Card (2-column compact grid on landscape / wide screens >= 600dp)
        List<ToggleSpec> specs = new ArrayList<>();
        if (Features.zenModePatched()) {
            specs.add(new ToggleSpec(
                ChessI18n.t("Chế độ Thiền (Zen Mode)", "Zen / Focus Mode"),
                StudioIcons.IC_EYE, 0xFF3B82F6, 0xFF06B6D4,
                Features.isRawEnabled(Features.ZEN_MODE), checked -> {
                    Features.setEnabled(Features.ZEN_MODE, checked);
                    ZenMode.applyToActivity(activity);
                }));
        }
        if (Features.blindfoldPatched()) {
            specs.add(new ToggleSpec(
                ChessI18n.t("Cờ mù (Blindfold)", "Blindfold Mode"),
                StudioIcons.IC_BOARD, 0xFF8B5CF6, 0xFF6366F1,
                Features.isRawEnabled(Features.BLINDFOLD), Blindfold::setEnabled));
        }
        if (Features.coordinatesPatched()) {
            specs.add(new ToggleSpec(
                ChessI18n.t("Tọa độ mọi ô (a1–h8)", "All-Square Coordinates"),
                StudioIcons.IC_GRID, 0xFF10B981, 0xFF059669,
                Features.isRawEnabled(Features.COORDINATES), Coordinates::setEnabled));
        }
        if (Features.speakMovesPatched()) {
            specs.add(new ToggleSpec(
                ChessI18n.t("Đọc nước đi (TTS)", "Speak Moves (TTS)"),
                StudioIcons.IC_SOUND, 0xFF06B6D4, 0xFF3B82F6,
                Speech.rawSpeakNotation(), Speech::setSpeakNotation));
        }
        if (Features.nightDimmerPatched()) {
            specs.add(new ToggleSpec(
                ChessI18n.t("Lọc dịu mắt ban đêm", "Night Dimmer"),
                StudioIcons.IC_MOON, 0xFFF59E0B, 0xFFEA580C,
                Features.isRawEnabled(Features.NIGHT_DIMMER), checked -> {
                    Features.setEnabled(Features.NIGHT_DIMMER, checked);
                    NightDimmer.apply(activity);
                }));
        }
        if (Features.keepScreenOnPatched()) {
            specs.add(new ToggleSpec(
                ChessI18n.t("Giữ sáng màn hình", "Keep Screen On"),
                StudioIcons.IC_SUN, 0xFFF59E0B, 0xFFF43F5E,
                Features.isRawEnabled(Features.KEEP_SCREEN_ON), KeepScreenOn::setEnabled));
        }
        if (Features.audioControlPatched()) {
            boolean muted = AudioHapticsControl.audioControlEnabled() && AudioHapticsControl.soundVolumePercent() == 0;
            specs.add(new ToggleSpec(
                ChessI18n.t("Tắt tiếng quân cờ (Yên tĩnh)", "Quiet Study Mute (0%)"),
                StudioIcons.IC_SOUND_OFF, 0xFFEC4899, 0xFFF43F5E,
                muted, checked -> {
                    if (checked) Features.setEnabled(Features.AUDIO_CONTROL, true);
                    AudioHapticsControl.setSoundVolumePercent(checked ? 0 : 100);
                }));
        }
        if (Features.displayControlsPatched()) {
            specs.add(new ToggleSpec(
                ChessI18n.t("Toàn màn hình Immersive", "Immersive Fullscreen"),
                StudioIcons.IC_SLIDERS, 0xFF6366F1, 0xFF8B5CF6,
                DisplayControls.immersiveEnabled(), DisplayControls::setImmersiveEnabled));
        }
        if (!specs.isEmpty()) {
            LinearLayout togglesCard = StudioComponents.card(activity, t);
            boolean wide = activity.getResources().getConfiguration().screenWidthDp >= 600;
            if (wide && specs.size() >= 4) {
                for (int i = 0; i < specs.size(); i += 2) {
                    if (i > 0) togglesCard.addView(StudioComponents.divider(activity, t, 12));
                    LinearLayout pair = new LinearLayout(activity);
                    pair.setOrientation(LinearLayout.HORIZONTAL);
                    pair.setGravity(Gravity.CENTER_VERTICAL);
                    pair.addView(buildToggleCell(activity, t, specs.get(i), true),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    if (i + 1 < specs.size()) {
                        View vDiv = new View(activity);
                        vDiv.setBackgroundColor(t.divider);
                        LinearLayout.LayoutParams vdLp = new LinearLayout.LayoutParams(
                            Math.max(1, StudioComponents.dp(activity, 1) / 2), ViewGroup.LayoutParams.MATCH_PARENT);
                        vdLp.topMargin = StudioComponents.dp(activity, 8);
                        vdLp.bottomMargin = StudioComponents.dp(activity, 8);
                        pair.addView(vDiv, vdLp);
                        pair.addView(buildToggleCell(activity, t, specs.get(i + 1), true),
                            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    } else {
                        pair.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
                    }
                    togglesCard.addView(pair);
                }
            } else {
                for (int i = 0; i < specs.size(); i++) {
                    if (i > 0) togglesCard.addView(StudioComponents.divider(activity, t, 58));
                    togglesCard.addView(buildToggleCell(activity, t, specs.get(i), false));
                }
            }
            body.addView(togglesCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Quick Actions (Sound Pack Cycler + Post-Game Fair-Play Tools)
        LinearLayout actionsCard = StudioComponents.card(activity, t);
        boolean anyAction = false;
        if (Features.soundPacksPatched()) {
            String packLabel = SoundPacks.packLabel(SoundPacks.currentPackId());
            anyAction = addActionRow(activity, t, actionsCard, anyAction,
                ChessI18n.t("Đổi bộ âm thanh: ", "Cycle Sound Pack: ") + packLabel,
                ChessI18n.t("Chạm để chuyển nhanh sang bộ kế tiếp ↻", "Tap to cycle to next sound pack ↻"),
                StudioIcons.IC_SOUND, 0xFF10B981, 0xFF06B6D4, v -> {
                    String next = SoundPacks.nextPackId(SoundPacks.currentPackId());
                    SoundPacks.setPackId(next);
                    Utils.toast(SoundPacks.packLabel(next));
                    if (holder[0] != null) holder[0].dismiss();
                });
        }

        if (PgnExport.isAllowedPostGameScreen(activity.getClass().getName())) {
            if (Features.openingExplorerPatched() && OpeningExplorer.enabled()) {
                anyAction = addActionRow(activity, t, actionsCard, anyAction,
                    ChessI18n.t("Tra cứu Khai cuộc ECO & Đại Kiện Tướng", "ECO Opening & Masters Explorer"),
                    ChessI18n.t("Thống kê Lichess Masters (chỉ sau ván đấu)", "Lichess Masters statistics (post-game only)"),
                    StudioIcons.IC_SEARCH, 0xFF3B82F6, 0xFF8B5CF6, v -> {
                        if (holder[0] != null) holder[0].dismiss();
                        OpeningExplorer.showExplorerDialog(activity, PgnExport.fenFor(activity));
                    });
            }
            if (PgnExport.enabled()) {
                anyAction = addActionRow(activity, t, actionsCard, anyAction,
                    ChessI18n.t("Sao chép FEN & Full PGN ván này", "Copy Full PGN (with ECO)"),
                    null, StudioIcons.IC_BACKUP, 0xFF10B981, 0xFF059669, v -> {
                        PgnExport.copyFullPgn(activity);
                        if (holder[0] != null) holder[0].dismiss();
                    });
                anyAction = addActionRow(activity, t, actionsCard, anyAction,
                    ChessI18n.t("Xuất Thẻ Ảnh Thế Cờ HD (PNG)", "Save HD Board Card (PNG)"),
                    null, StudioIcons.IC_BOARD, 0xFFF59E0B, 0xFFEA580C, v -> {
                        PgnExport.exportBoardCard(activity);
                        if (holder[0] != null) holder[0].dismiss();
                    });
                anyAction = addActionRow(activity, t, actionsCard, anyAction,
                    ChessI18n.t("Mở phân tích trên Lichess ↗", "Open in Lichess Analysis ↗"),
                    null, StudioIcons.IC_GLOBE, 0xFF06B6D4, 0xFF3B82F6, v -> {
                        PgnExport.openInLichess(activity);
                        if (holder[0] != null) holder[0].dismiss();
                    });
            }
        }
        if (anyAction) {
            LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            aLp.topMargin = StudioComponents.dp(activity, 10);
            body.addView(actionsCard, aLp);
        }

        // Sticky Bottom CTA buttons row (Studio + Theme — always visible on every aspect ratio)
        LinearLayout ctaRow = new LinearLayout(activity);
        ctaRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView openStudio = StudioComponents.primaryButton(activity, t,
            ChessI18n.t("Mở toàn bộ Cài đặt Chess X0R", "Open Full Chess X0R Studio"), v -> {
                if (holder[0] != null) holder[0].dismiss();
                activity.startActivity(new Intent(activity, ChessX0RSettingsActivity.class));
            });
        ctaRow.addView(openStudio, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView themeBtn = StudioComponents.secondaryButton(activity, t,
            ChessI18n.t("Giao diện", "Theme"), v -> {
                if (holder[0] != null) holder[0].dismiss();
                activity.startActivity(new Intent(activity, ChessX0RSettingsActivity.class)
                    .putExtra(ChessX0RSettingsActivity.EXTRA_PAGE, Features.PAGE_STUDIO_THEME));
            });
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tbLp.setMarginStart(StudioComponents.dp(activity, 8));
        ctaRow.addView(themeBtn, tbLp);

        holder[0] = StudioComponents.createBottomSheet(
            activity, t,
            "Chess X0R · " + ChessI18n.t("Menu Nhanh", "Quick Menu"),
            ChessI18n.t("Điều khiển tức thì không cần rời màn hình hiện tại", "Instant controls without leaving your current screen"),
            body,
            ctaRow
        );
        if (holder[0] != null) {
            dismissActive();
            activeDialog = new WeakReference<>(holder[0]);
            if (BiometricAppLock.enabled() || BiometricAppLock.recentsShieldEnabled()) {
                BiometricAppLock.secureSensitiveDialog(holder[0]);
            }
            holder[0].show();
        }
    }

    private static final class ToggleSpec {
        final String label;
        final int iconId, c1, c2;
        final boolean initial;
        final StudioComponents.OnToggle onToggle;

        ToggleSpec(String label, int iconId, int c1, int c2, boolean initial, StudioComponents.OnToggle onToggle) {
            this.label = label;
            this.iconId = iconId;
            this.c1 = c1;
            this.c2 = c2;
            this.initial = initial;
            this.onToggle = onToggle;
        }
    }

    private static View buildToggleCell(Activity act, StudioThemeEngine.Tokens t, ToggleSpec spec, boolean compact) {
        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(
            StudioComponents.dp(act, compact ? 10 : 12),
            StudioComponents.dp(act, compact ? 7 : 10),
            StudioComponents.dp(act, compact ? 10 : 12),
            StudioComponents.dp(act, compact ? 7 : 10)
        );
        row.setBackground(StudioComponents.rowRipple(t));

        int badgeDp = compact ? 30 : 34;
        FrameLayout badge = StudioComponents.iconBadge(act, t, StudioIcons.create(spec.iconId, Color.WHITE), spec.c1, spec.c2, badgeDp);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(StudioComponents.dp(act, badgeDp), StudioComponents.dp(act, badgeDp));
        bLp.setMarginEnd(StudioComponents.dp(act, compact ? 9 : 11));
        row.addView(badge, bLp);

        TextView lbl = StudioComponents.text(act, spec.label, compact ? 12.5f : 14f, t.textPrimary, true);
        lbl.setMaxLines(2);
        row.addView(lbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        StudioComponents.StudioSwitch sw = new StudioComponents.StudioSwitch(act, t, spec.initial, spec.onToggle);
        sw.setContentDescription(spec.label);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.setMarginStart(StudioComponents.dp(act, compact ? 6 : 10));
        row.addView(sw, sLp);
        row.setOnClickListener(v -> sw.toggle());
        return row;
    }

    private static boolean addActionRow(
        Activity act, StudioThemeEngine.Tokens t, LinearLayout card, boolean hasPrev,
        String title, String sub, int iconId, int c1, int c2, View.OnClickListener click
    ) {
        if (hasPrev) card.addView(StudioComponents.divider(act, t, 58));
        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(StudioComponents.dp(act, 12), StudioComponents.dp(act, 10),
            StudioComponents.dp(act, 12), StudioComponents.dp(act, 10));
        row.setBackground(StudioComponents.rowRipple(t));

        FrameLayout badge = StudioComponents.iconBadge(act, t, StudioIcons.create(iconId, Color.WHITE), c1, c2, 34);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(StudioComponents.dp(act, 34), StudioComponents.dp(act, 34));
        bLp.setMarginEnd(StudioComponents.dp(act, 11));
        row.addView(badge, bLp);

        LinearLayout texts = new LinearLayout(act);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(StudioComponents.text(act, title, 14f, t.textPrimary, true));
        if (sub != null && !sub.isEmpty()) {
            TextView tvSub = StudioComponents.text(act, sub, 11.5f, t.textSecondary, false);
            tvSub.setPadding(0, StudioComponents.dp(act, 2), 0, 0);
            texts.addView(tvSub);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chev = new ImageView(act);
        chev.setImageDrawable(StudioIcons.create(StudioIcons.IC_CHEVRON_RIGHT, t.textMuted));
        row.addView(chev, new LinearLayout.LayoutParams(StudioComponents.dp(act, 16), StudioComponents.dp(act, 16)));
        row.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            click.onClick(v);
        });
        card.addView(row);
        return true;
    }
}
