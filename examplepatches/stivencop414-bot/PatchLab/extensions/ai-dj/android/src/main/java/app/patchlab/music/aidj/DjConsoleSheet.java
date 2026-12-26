package app.patchlab.music.aidj;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Redesigned PatchLab AI DJ Panel (Vista 2) matching the user's Slate + Mint HTML prototype:
 * - Light header with 3-bar EQ circle, status chip, and 44dp circular Settings/Close icon buttons
 * - Card 1: "Ambiente del DJ" (2x3 vector-icon mood grid + subtle divider + "Intervenir a medio tema"
 *   real Switch + "Ritmo de intervención" dropdown selector)
 * - Card 2: "Sonando ahora" + speaking banner/quote + progress bar + "A continuación" + "Reproductor ↗"
 * - Left-aligned collapsible accordion: "Volúmenes de la mezcla" (Voice & Music Ducking sliders)
 * - Clean bottom action hierarchy:
 *   Primary Mint: "Hablar ahora" | Secondary Dark Tonal: "Pausar DJ" / "Reanudar DJ" / "Activar DJ"
 *   Discreet destructive text link below: "Desactivar DJ"
 * (Diagnostics moved cleanly to Settings -> Diagnóstico tab.)
 */
public final class DjConsoleSheet {

    private static final int SURFACE_BASE = DjBrandViews.SURFACE_BASE;
    private static final int SURFACE_CARD = DjBrandViews.SURFACE_CARD;
    private static final int SURFACE_CONTROL = DjBrandViews.SURFACE_CONTROL;
    private static final int BORDER_SUBTLE = DjBrandViews.BORDER_SUBTLE;
    private static final int DIVIDER_SUBTLE = DjBrandViews.DIVIDER_SUBTLE;
    private static final int MINT = DjBrandViews.MINT;
    private static final int MINT_SOFT = DjBrandViews.MINT_SOFT;
    private static final int MINT_BORDER = DjBrandViews.MINT_BORDER;
    private static final int DANGER = DjBrandViews.DANGER;
    private static final int TEXT_PRIMARY = DjBrandViews.TEXT_PRIMARY;
    private static final int TEXT_SLATE = DjBrandViews.TEXT_SLATE;

    private static WeakReference<Dialog> activeDialogRef = new WeakReference<>(null);
    private static volatile boolean reopenAfterSettingsLangChange = false;

    static void onUiLanguageChanged(Context ctx) {
        Dialog prev = activeDialogRef.get();
        if (prev != null && prev.isShowing()) {
            prev.dismiss();
            activeDialogRef = new WeakReference<>(null);
            reopenAfterSettingsLangChange = true;
        }
    }

    private DjConsoleSheet() {}

    public static void show(final Context ctx) {
        if (ctx == null) return;
        final Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> showOnMain(ctx, main));
    }

    private static String t(String es, String en) {
        return DjI18n.t(es, en);
    }

    private static void showOnMain(final Context ctx, final Handler main) {
        DjI18n.init(ctx);
        Dialog prev = activeDialogRef.get();
        if (prev != null && prev.isShowing()) {
            return;
        }

        final DjCore core = DjCore.get();
        final DjOrchestrator orch = core.getOrchestrator();
        final float dp = ctx.getResources().getDisplayMetrics().density;
        final DisplayMetrics dm = ctx.getResources().getDisplayMetrics();

        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        // Root bottom-sheet container (#0B1116, 26dp top radius)
        final LinearLayout sheet = new LinearLayout(ctx);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(SURFACE_BASE);
        float topRad = 26f * dp;
        sheetBg.setCornerRadii(new float[] { topRad, topRad, topRad, topRad, 0f, 0f, 0f, 0f });
        sheetBg.setStroke((int) Math.max(1f, dp), 0x1AFFFFFF);
        sheet.setBackground(sheetBg);

        // Top drag handle bar
        LinearLayout handleWrap = new LinearLayout(ctx);
        handleWrap.setGravity(Gravity.CENTER);
        handleWrap.setPadding(0, (int) (10 * dp), 0, (int) (4 * dp));
        View handle = new View(ctx);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(0x33FFFFFF);
        handleBg.setCornerRadius(99f * dp);
        handle.setBackground(handleBg);
        handle.setLayoutParams(new LinearLayout.LayoutParams((int) (40 * dp), (int) (4 * dp)));
        handleWrap.addView(handle);
        sheet.addView(handleWrap);

        // ---- 1. LIGHT HEADER WITH 44dp CIRCULAR ICON BUTTONS ----
        LinearLayout headerRow = new LinearLayout(ctx);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding((int) (20 * dp), (int) (8 * dp), (int) (16 * dp), (int) (12 * dp));

        // 40dp Mint circle with 3-bar EQ
        final FrameLayout headerIconCircle = new FrameLayout(ctx);
        int circlePx = (int) (40 * dp);
        LinearLayout.LayoutParams circleLp = new LinearLayout.LayoutParams(circlePx, circlePx);
        circleLp.rightMargin = (int) (12 * dp);
        headerIconCircle.setLayoutParams(circleLp);
        styleCircle(headerIconCircle, MINT_SOFT, 0x4D10D9A0, dp);

        final DjBrandViews.DjEqualizerBarsView headerEq = new DjBrandViews.DjEqualizerBarsView(ctx);
        int eqSize = (int) (16 * dp);
        FrameLayout.LayoutParams eqLp = new FrameLayout.LayoutParams(eqSize, eqSize, Gravity.CENTER);
        headerEq.setLayoutParams(eqLp);
        headerIconCircle.addView(headerEq);
        headerRow.addView(headerIconCircle);

        LinearLayout titleCol = new LinearLayout(ctx);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout titleLine = new LinearLayout(ctx);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);
        titleLine.addView(makeText(ctx, "DJ", 18, Color.WHITE, true));

        final TextView statusChip = makeText(ctx, t("En vivo", "Live"), 11, MINT, true);
        statusChip.setPadding((int) (8 * dp), (int) (2 * dp), (int) (8 * dp), (int) (2 * dp));
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipLp.leftMargin = (int) (8 * dp);
        statusChip.setLayoutParams(chipLp);
        titleLine.addView(statusChip);
        titleCol.addView(titleLine);

        final TextView subTitle = makeText(ctx, buildEngineSubtitle(orch), 11, 0xCC94A3B8, false);
        subTitle.setMaxLines(1);
        subTitle.setEllipsize(TextUtils.TruncateAt.END);
        subTitle.setClickable(true);
        subTitle.setOnClickListener(v -> DjSettingsDialog.showBrainVoice(ctx));
        titleCol.addView(subTitle);
        headerRow.addView(titleCol);

        // Circular 44dp Settings & Close icon buttons
        FrameLayout settingsBtn = makeCircularIconButton(ctx, DjBrandViews.IconType.SETTINGS, 44, dp, t("Ajustes del DJ", "DJ settings"));
        settingsBtn.setOnClickListener(v -> DjSettingsDialog.showBrainVoice(ctx));
        LinearLayout.LayoutParams setLp = (LinearLayout.LayoutParams) settingsBtn.getLayoutParams();
        setLp.rightMargin = (int) (8 * dp);
        headerRow.addView(settingsBtn);

        FrameLayout closeBtn = makeCircularIconButton(ctx, DjBrandViews.IconType.CLOSE, 44, dp, t("Cerrar panel del DJ", "Close DJ panel"));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        headerRow.addView(closeBtn);
        sheet.addView(headerRow);

        sheet.addView(makeDivider(ctx, dp));

        // ---- 2. SCROLLABLE BODY ----
        final ScrollView scroll = new ScrollView(ctx);
        scroll.setFillViewport(true);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        sheet.addView(scroll);

        final LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding((int) (16 * dp), (int) (14 * dp), (int) (16 * dp), (int) (18 * dp));
        scroll.addView(body);

        // Error Banner (hidden unless real error)
        final LinearLayout errorCard = makeCard(ctx, 0xFF241316, DANGER, dp);
        errorCard.setVisibility(View.GONE);
        final TextView errorText = makeText(ctx, "", 12, 0xFFFFCDD2, false);
        errorCard.addView(errorText);
        body.addView(errorCard);

        // ---- CARD 1: AMBIENTE DEL DJ + FRECUENCIA SEPARADA ----
        LinearLayout ambientCard = makeCard(ctx, SURFACE_CARD, BORDER_SUBTLE, dp);
        ambientCard.addView(makeText(ctx, t("Ambiente del DJ", "DJ Vibe"), 16, Color.WHITE, true));
        TextView ambientSub = makeText(ctx, t("Elige el tono y la energía con la que anima tu música.",
                "Pick the tone and energy for hosting your music."), 12, 0xCC94A3B8, false);
        ambientSub.setPadding(0, (int) (2 * dp), 0, (int) (12 * dp));
        ambientCard.addView(ambientSub);

        DjSettings.Mood[] moods = {
                DjSettings.Mood.AUTO, DjSettings.Mood.PARTY, DjSettings.Mood.RELAX, DjSettings.Mood.NIGHT,
                DjSettings.Mood.WORKOUT, DjSettings.Mood.TRAVEL, DjSettings.Mood.FOCUS, DjSettings.Mood.NOSTALGIA
        };
        String[] moodLabels = {
                t("Auto", "Auto"), t("Fiesta", "Party"), t("Chill", "Chill"), t("Noche", "Night"),
                t("Entreno", "Workout"), t("Viaje", "Travel"), t("Enfoque", "Focus"), t("Nostalgia", "Nostalgia")
        };
        DjBrandViews.IconType[] moodIcons = {
                DjBrandViews.IconType.SPARKLES, DjBrandViews.IconType.BOLT, DjBrandViews.IconType.CLOUD, DjBrandViews.IconType.MOON,
                DjBrandViews.IconType.FLAME, DjBrandViews.IconType.MAP, DjBrandViews.IconType.TARGET, DjBrandViews.IconType.CLOCK
        };

        final Map<DjSettings.Mood, LinearLayout> moodChipViews = new EnumMap<>(DjSettings.Mood.class);
        final Map<DjSettings.Mood, DjBrandViews.DjIconView> moodIconViews = new EnumMap<>(DjSettings.Mood.class);
        final Map<DjSettings.Mood, TextView> moodLabelViews = new EnumMap<>(DjSettings.Mood.class);

        for (int r = 0; r < moods.length; r += 4) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) rlp.topMargin = (int) (7 * dp);
            row.setLayoutParams(rlp);

            for (int c = 0; c < 4; c++) {
                int idx = r + c;
                final DjSettings.Mood mood = moods[idx];
                LinearLayout chip = new LinearLayout(ctx);
                chip.setOrientation(LinearLayout.VERTICAL);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding((int) (4 * dp), (int) (9 * dp), (int) (4 * dp), (int) (9 * dp));
                chip.setClickable(true);
                chip.setFocusable(true);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c > 0) clp.leftMargin = (int) (6 * dp);
                chip.setLayoutParams(clp);

                DjBrandViews.DjIconView icon = new DjBrandViews.DjIconView(ctx, moodIcons[idx], TEXT_SLATE);
                int icPx = (int) (17 * dp);
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(icPx, icPx);
                ilp.bottomMargin = (int) (4 * dp);
                icon.setLayoutParams(ilp);
                chip.addView(icon);

                TextView lbl = makeText(ctx, moodLabels[idx], 11, TEXT_SLATE, false);
                lbl.setGravity(Gravity.CENTER);
                lbl.setSingleLine(true);
                lbl.setEllipsize(TextUtils.TruncateAt.END);
                chip.addView(lbl);

                moodChipViews.put(mood, chip);
                moodIconViews.put(mood, icon);
                moodLabelViews.put(mood, lbl);
                row.addView(chip);
            }
            ambientCard.addView(row);
        }

        // Subtle divider separating Ambiente from Frecuencia
        View freqDiv = makeDivider(ctx, dp);
        LinearLayout.LayoutParams fdlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1f, dp));
        fdlp.topMargin = (int) (14 * dp);
        fdlp.bottomMargin = (int) (12 * dp);
        freqDiv.setLayoutParams(fdlp);
        ambientCard.addView(freqDiv);

        // Row 1: Personalidad del DJ (6 host personas, 1-tap horizontal strip)
        TextView personaLbl = makeText(ctx, t("Personalidad del DJ", "Host persona"), 13, TEXT_PRIMARY, true);
        ambientCard.addView(personaLbl);

        android.widget.HorizontalScrollView personaScroll = new android.widget.HorizontalScrollView(ctx);
        personaScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams psLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        psLp.topMargin = (int) (7 * dp);
        psLp.bottomMargin = (int) (12 * dp);
        personaScroll.setLayoutParams(psLp);

        LinearLayout personaRow = new LinearLayout(ctx);
        personaRow.setOrientation(LinearLayout.HORIZONTAL);
        final DjSettings.HostPersona[] personas = DjSettings.HostPersona.values();
        final Map<DjSettings.HostPersona, TextView> personaChipViews = new EnumMap<>(DjSettings.HostPersona.class);
        for (int i = 0; i < personas.length; i++) {
            final DjSettings.HostPersona hp = personas[i];
            TextView pChip = makeText(ctx, hp.shortLabel(), 12, 0xFFCBD5E1, false);
            pChip.setPadding((int) (12 * dp), (int) (7 * dp), (int) (12 * dp), (int) (7 * dp));
            pChip.setSingleLine(true);
            pChip.setClickable(true);
            pChip.setFocusable(true);
            LinearLayout.LayoutParams pclp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) pclp.leftMargin = (int) (6 * dp);
            pChip.setLayoutParams(pclp);
            personaChipViews.put(hp, pChip);
            personaRow.addView(pChip);
        }
        personaScroll.addView(personaRow);
        ambientCard.addView(personaScroll);

        // Row 2: Intervenir a medio tema (real Switch)
        LinearLayout midRow = new LinearLayout(ctx);
        midRow.setOrientation(LinearLayout.HORIZONTAL);
        midRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout midTextCol = new LinearLayout(ctx);
        midTextCol.setOrientation(LinearLayout.VERTICAL);
        midTextCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        midTextCol.addView(makeText(ctx, t("Intervenir a medio tema", "Speak mid-song"), 13, TEXT_PRIMARY, true));
        midTextCol.addView(makeText(ctx, t("Comentarios breves durante la canción", "Brief remarks during the song"), 11, 0xBF94A3B8, false));
        midRow.addView(midTextCol);

        final Switch midSongSwitch = new Switch(ctx);
        midSongSwitch.setChecked(DjSettings.isAllowMidSongInterrupt());
        styleMintSwitch(midSongSwitch);
        midSongSwitch.setContentDescription(t("Intervenir a medio tema", "Speak mid-song"));
        midRow.addView(midSongSwitch);
        ambientCard.addView(midRow);

        // Row 2: Ritmo de intervención (clean dropdown selector)
        LinearLayout rhythmRow = new LinearLayout(ctx);
        rhythmRow.setOrientation(LinearLayout.HORIZONTAL);
        rhythmRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rhLp.topMargin = (int) (12 * dp);
        rhythmRow.setLayoutParams(rhLp);

        TextView rhythmLbl = makeText(ctx, t("Ritmo de intervención", "Speaking cadence"), 13, TEXT_PRIMARY, true);
        rhythmLbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        rhythmRow.addView(rhythmLbl);

        final LinearLayout rhythmSelect = new LinearLayout(ctx);
        rhythmSelect.setOrientation(LinearLayout.HORIZONTAL);
        rhythmSelect.setGravity(Gravity.CENTER_VERTICAL);
        rhythmSelect.setPadding((int) (12 * dp), (int) (8 * dp), (int) (10 * dp), (int) (8 * dp));
        styleRounded(rhythmSelect, SURFACE_CONTROL, 0x16FFFFFF, 12f * dp, dp);
        rhythmSelect.setClickable(true);
        rhythmSelect.setFocusable(true);

        final TextView rhythmValueTv = makeText(ctx, shortFreqLabel(DjSettings.getFrequency()), 12, TEXT_PRIMARY, true);
        rhythmSelect.addView(rhythmValueTv);
        DjBrandViews.DjIconView rhythmChev = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.CHEVRON_DOWN, TEXT_SLATE);
        int chPx = (int) (15 * dp);
        LinearLayout.LayoutParams rcLp = new LinearLayout.LayoutParams(chPx, chPx);
        rcLp.leftMargin = (int) (8 * dp);
        rhythmChev.setLayoutParams(rcLp);
        rhythmSelect.addView(rhythmChev);
        rhythmRow.addView(rhythmSelect);
        ambientCard.addView(rhythmRow);

        // Row 3: Uso de tu nombre (Nunca / Muy raro / Ocasional) — stops repetitive name spam in 1 tap
        LinearLayout nameFreqRow = new LinearLayout(ctx);
        nameFreqRow.setOrientation(LinearLayout.HORIZONTAL);
        nameFreqRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams nfLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nfLp.topMargin = (int) (10 * dp);
        nameFreqRow.setLayoutParams(nfLp);

        TextView nfLbl = makeText(ctx, t("Uso de tu nombre", "Use my name"), 13, TEXT_PRIMARY, true);
        nfLbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        nameFreqRow.addView(nfLbl);

        final LinearLayout nameFreqSelect = new LinearLayout(ctx);
        nameFreqSelect.setOrientation(LinearLayout.HORIZONTAL);
        nameFreqSelect.setGravity(Gravity.CENTER_VERTICAL);
        nameFreqSelect.setPadding((int) (12 * dp), (int) (8 * dp), (int) (10 * dp), (int) (8 * dp));
        styleRounded(nameFreqSelect, SURFACE_CONTROL, 0x16FFFFFF, 12f * dp, dp);
        nameFreqSelect.setClickable(true);
        nameFreqSelect.setFocusable(true);
        final TextView nameFreqValueTv = makeText(ctx, DjSettings.getNameFrequency().shortLabel(), 12, TEXT_PRIMARY, true);
        nameFreqSelect.addView(nameFreqValueTv);
        DjBrandViews.DjIconView nfChev = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.CHEVRON_DOWN, TEXT_SLATE);
        LinearLayout.LayoutParams nfcLp = new LinearLayout.LayoutParams(chPx, chPx);
        nfcLp.leftMargin = (int) (8 * dp);
        nfChev.setLayoutParams(nfcLp);
        nameFreqSelect.addView(nfChev);
        nameFreqRow.addView(nameFreqSelect);
        ambientCard.addView(nameFreqRow);

        // Row 4: Indicación libre al DJ (Custom persona / session prompt)
        LinearLayout promptRow = new LinearLayout(ctx);
        promptRow.setOrientation(LinearLayout.HORIZONTAL);
        promptRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.topMargin = (int) (10 * dp);
        promptRow.setLayoutParams(prLp);

        TextView promptLbl = makeText(ctx, t("Indicación al DJ", "DJ request"), 13, TEXT_PRIMARY, true);
        LinearLayout.LayoutParams plLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plLp.rightMargin = (int) (10 * dp);
        promptLbl.setLayoutParams(plLp);
        promptRow.addView(promptLbl);

        final LinearLayout promptPill = new LinearLayout(ctx);
        promptPill.setOrientation(LinearLayout.HORIZONTAL);
        promptPill.setGravity(Gravity.CENTER_VERTICAL);
        promptPill.setPadding((int) (10 * dp), (int) (7 * dp), (int) (10 * dp), (int) (7 * dp));
        styleRounded(promptPill, SURFACE_CONTROL, 0x16FFFFFF, 12f * dp, dp);
        promptPill.setClickable(true);
        promptPill.setFocusable(true);
        promptPill.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView promptValTv = makeText(ctx, t("Pedir estilo o tema…", "Ask for a vibe or topic…"), 12, TEXT_SLATE, false);
        promptValTv.setSingleLine(true);
        promptValTv.setEllipsize(TextUtils.TruncateAt.END);
        promptValTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        promptPill.addView(promptValTv);

        final TextView clearPromptTv = makeText(ctx, "✕", 11, MINT, true);
        clearPromptTv.setPadding((int) (8 * dp), (int) (2 * dp), (int) (2 * dp), (int) (2 * dp));
        clearPromptTv.setVisibility(View.GONE);
        promptPill.addView(clearPromptTv);
        promptRow.addView(promptPill);
        ambientCard.addView(promptRow);

        body.addView(ambientCard);

        // ---- CARD 2: SONANDO AHORA + A CONTINUACIÓN ----
        final LinearLayout nowCard = makeCard(ctx, SURFACE_CARD, BORDER_SUBTLE, dp);

        LinearLayout nowTop = new LinearLayout(ctx);
        nowTop.setOrientation(LinearLayout.HORIZONTAL);
        nowTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView nowKicker = makeKicker(ctx, t("SONANDO AHORA", "NOW PLAYING"), MINT);
        nowKicker.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        nowTop.addView(nowKicker);

        final TextView speakingBanner = makeText(ctx, t("● Hablando sobre la pista…", "● Speaking over track…"), 11, MINT, true);
        speakingBanner.setVisibility(View.GONE);
        nowTop.addView(speakingBanner);
        nowCard.addView(nowTop);

        LinearLayout nowRow = new LinearLayout(ctx);
        nowRow.setOrientation(LinearLayout.HORIZONTAL);
        nowRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams nrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nrLp.topMargin = (int) (10 * dp);
        nowRow.setLayoutParams(nrLp);

        int artPx = (int) (50 * dp);
        FrameLayout artBox = new FrameLayout(ctx);
        LinearLayout.LayoutParams abLp = new LinearLayout.LayoutParams(artPx, artPx);
        abLp.rightMargin = (int) (12 * dp);
        artBox.setLayoutParams(abLp);

        final DjBrandViews.DjOnAirArtworkView djArtView = new DjBrandViews.DjOnAirArtworkView(ctx);
        djArtView.setLayoutParams(new FrameLayout.LayoutParams(artPx, artPx));
        artBox.addView(djArtView);

        final ImageView artImage = new ImageView(ctx);
        artImage.setLayoutParams(new FrameLayout.LayoutParams(artPx, artPx));
        artImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable artBg = new GradientDrawable();
        artBg.setColor(SURFACE_CONTROL);
        artBg.setCornerRadius(12f * dp);
        artImage.setBackground(artBg);
        artImage.setClipToOutline(true);
        artImage.setVisibility(View.GONE);
        artBox.addView(artImage);
        nowRow.addView(artBox);

        LinearLayout metaCol = new LinearLayout(ctx);
        metaCol.setOrientation(LinearLayout.VERTICAL);
        metaCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView nowTitleTv = makeText(ctx, t("Sin canción en reproducción", "No track playing"), 14, Color.WHITE, true);
        nowTitleTv.setMaxLines(1);
        nowTitleTv.setEllipsize(TextUtils.TruncateAt.END);
        metaCol.addView(nowTitleTv);
        final TextView nowArtistTv = makeText(ctx, t("Reproduce música en YouTube Music", "Play music in YouTube Music"), 12, TEXT_SLATE, false);
        nowArtistTv.setMaxLines(1);
        nowArtistTv.setEllipsize(TextUtils.TruncateAt.END);
        metaCol.addView(nowArtistTv);
        nowRow.addView(metaCol);
        nowCard.addView(nowRow);

        // Live / last DJ spoken quote bubble (persists softly after speaking so user can read & rate it!)
        final LinearLayout quoteBox = new LinearLayout(ctx);
        quoteBox.setOrientation(LinearLayout.VERTICAL);
        quoteBox.setPadding((int) (11 * dp), (int) (8 * dp), (int) (11 * dp), (int) (8 * dp));
        styleRounded(quoteBox, MINT_SOFT, MINT_BORDER, 10f * dp, dp);
        LinearLayout.LayoutParams qLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qLp.topMargin = (int) (10 * dp);
        quoteBox.setLayoutParams(qLp);
        quoteBox.setVisibility(View.GONE);

        final TextView djQuoteTv = makeText(ctx, "", 12, 0xFFD9FFF5, false);
        quoteBox.addView(djQuoteTv);

        LinearLayout quoteActions = new LinearLayout(ctx);
        quoteActions.setOrientation(LinearLayout.HORIZONTAL);
        quoteActions.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams qaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qaLp.topMargin = (int) (6 * dp);
        quoteActions.setLayoutParams(qaLp);

        final TextView likeQuoteBtn = makeText(ctx, t("👍 Buena", "👍 Good"), 11, MINT, true);
        likeQuoteBtn.setPadding((int) (8 * dp), (int) (4 * dp), (int) (8 * dp), (int) (4 * dp));
        styleRounded(likeQuoteBtn, SURFACE_CONTROL, 0x26FFFFFF, 999f * dp, dp);
        likeQuoteBtn.setClickable(true);
        likeQuoteBtn.setFocusable(true);
        quoteActions.addView(likeQuoteBtn);

        final TextView dislikeQuoteBtn = makeText(ctx, t("👎 Evitar", "👎 Avoid"), 11, TEXT_SLATE, true);
        dislikeQuoteBtn.setPadding((int) (8 * dp), (int) (4 * dp), (int) (8 * dp), (int) (4 * dp));
        styleRounded(dislikeQuoteBtn, SURFACE_CONTROL, 0x26FFFFFF, 999f * dp, dp);
        dislikeQuoteBtn.setClickable(true);
        dislikeQuoteBtn.setFocusable(true);
        LinearLayout.LayoutParams dqLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dqLp.leftMargin = (int) (6 * dp);
        dislikeQuoteBtn.setLayoutParams(dqLp);
        quoteActions.addView(dislikeQuoteBtn);

        View qaSpacer = new View(ctx);
        qaSpacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        quoteActions.addView(qaSpacer);

        final TextView freshLineBtn = makeText(ctx, t("↻ Otra frase", "↻ New line"), 11, MINT, true);
        freshLineBtn.setPadding((int) (9 * dp), (int) (4 * dp), (int) (9 * dp), (int) (4 * dp));
        styleRounded(freshLineBtn, 0x1A10D9A0, MINT_BORDER, 999f * dp, dp);
        freshLineBtn.setClickable(true);
        freshLineBtn.setFocusable(true);
        quoteActions.addView(freshLineBtn);

        quoteBox.addView(quoteActions);
        nowCard.addView(quoteBox);

        // Clean Mint Progress Bar
        final ProgressBar progressBar = new ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(1000);
        progressBar.setProgress(0);
        progressBar.getProgressDrawable().setColorFilter(MINT, PorterDuff.Mode.SRC_IN);
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (6 * dp));
        pbLp.topMargin = (int) (12 * dp);
        progressBar.setLayoutParams(pbLp);
        nowCard.addView(progressBar);

        LinearLayout timeRow = new LinearLayout(ctx);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.topMargin = (int) (4 * dp);
        timeRow.setLayoutParams(trLp);
        final TextView posTimeTv = makeText(ctx, "0:00", 11, 0xCC94A3B8, false);
        posTimeTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView durTimeTv = makeText(ctx, "--:--", 11, 0xCC94A3B8, false);
        timeRow.addView(posTimeTv);
        timeRow.addView(durTimeTv);
        nowCard.addView(timeRow);

        // Divider + "A continuación" + "Reproductor ↗"
        final View nextDiv = makeDivider(ctx, dp);
        LinearLayout.LayoutParams ndLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1f, dp));
        ndLp.topMargin = (int) (12 * dp);
        ndLp.bottomMargin = (int) (10 * dp);
        nextDiv.setLayoutParams(ndLp);
        nowCard.addView(nextDiv);

        final LinearLayout nextRow = new LinearLayout(ctx);
        nextRow.setOrientation(LinearLayout.HORIZONTAL);
        nextRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout nextCol = new LinearLayout(ctx);
        nextCol.setOrientation(LinearLayout.VERTICAL);
        nextCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout nextKickerRow = new LinearLayout(ctx);
        nextKickerRow.setOrientation(LinearLayout.HORIZONTAL);
        nextKickerRow.setGravity(Gravity.CENTER_VERTICAL);
        nextKickerRow.addView(makeKicker(ctx, t("A CONTINUACIÓN", "UP NEXT"), 0xCC94A3B8));
        final TextView prefetchBadge = makeText(ctx, t("⚡ Lista", "⚡ Ready"), 10, MINT, true);
        prefetchBadge.setPadding((int) (6 * dp), (int) (1 * dp), (int) (6 * dp), (int) (1 * dp));
        styleRounded(prefetchBadge, MINT_SOFT, MINT_BORDER, 999f * dp, dp);
        LinearLayout.LayoutParams pfLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pfLp.leftMargin = (int) (6 * dp);
        prefetchBadge.setLayoutParams(pfLp);
        prefetchBadge.setVisibility(View.GONE);
        nextKickerRow.addView(prefetchBadge);
        nextCol.addView(nextKickerRow);
        final TextView nextLineTv = makeText(ctx, t("Sin siguiente canción detectada", "No upcoming track detected"), 13, TEXT_PRIMARY, false);
        nextLineTv.setMaxLines(1);
        nextLineTv.setEllipsize(TextUtils.TruncateAt.END);
        nextLineTv.setPadding(0, (int) (2 * dp), (int) (8 * dp), 0);
        nextCol.addView(nextLineTv);
        nextRow.addView(nextCol);

        // "Reproductor / Player ↗" link button
        LinearLayout toPlayerBtn = new LinearLayout(ctx);
        toPlayerBtn.setOrientation(LinearLayout.HORIZONTAL);
        toPlayerBtn.setGravity(Gravity.CENTER_VERTICAL);
        toPlayerBtn.setPadding((int) (10 * dp), (int) (7 * dp), (int) (10 * dp), (int) (7 * dp));
        styleRounded(toPlayerBtn, Color.TRANSPARENT, Color.TRANSPARENT, 8f * dp, dp);
        toPlayerBtn.setClickable(true);
        toPlayerBtn.setFocusable(true);
        toPlayerBtn.addView(makeText(ctx, t("Reproductor", "Player"), 12, 0xFFCBD5E1, true));
        DjBrandViews.DjIconView extIcon = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.EXTERNAL, TEXT_SLATE);
        int exPx = (int) (14 * dp);
        LinearLayout.LayoutParams exLp = new LinearLayout.LayoutParams(exPx, exPx);
        exLp.leftMargin = (int) (4 * dp);
        extIcon.setLayoutParams(exLp);
        toPlayerBtn.addView(extIcon);
        toPlayerBtn.setOnClickListener(v -> dialog.dismiss());
        nextRow.addView(toPlayerBtn);
        nowCard.addView(nextRow);

        // Quick horizontal Mix Steering strip wired directly to FeedbackLearningEngine
        android.widget.HorizontalScrollView steerScroll = new android.widget.HorizontalScrollView(ctx);
        steerScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams ssLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ssLp.topMargin = (int) (10 * dp);
        steerScroll.setLayoutParams(ssLp);

        LinearLayout steerRow = new LinearLayout(ctx);
        steerRow.setOrientation(LinearLayout.HORIZONTAL);
        FeedbackLearningEngine.Action[] steerActions = {
                FeedbackLearningEngine.Action.MORE_LIKE_THIS,
                FeedbackLearningEngine.Action.SOMETHING_DIFFERENT,
                FeedbackLearningEngine.Action.MORE_ENERGY,
                FeedbackLearningEngine.Action.LESS_ENERGY,
                FeedbackLearningEngine.Action.AVOID_ARTIST
        };
        String[] steerLabels = {
                t("Más así", "More like this"),
                t("Cambiar vibra", "Switch vibe"),
                t("+ Energía", "+ Energy"),
                t("- Energía", "- Energy"),
                t("Evitar artista", "Avoid artist")
        };
        for (int i = 0; i < steerActions.length; i++) {
            final FeedbackLearningEngine.Action act = steerActions[i];
            TextView pill = makeText(ctx, steerLabels[i], 11, 0xFFCBD5E1, true);
            pill.setPadding((int) (10 * dp), (int) (6 * dp), (int) (10 * dp), (int) (6 * dp));
            styleRounded(pill, SURFACE_CONTROL, 0x16FFFFFF, 999f * dp, dp);
            pill.setClickable(true);
            pill.setFocusable(true);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) plp.leftMargin = (int) (6 * dp);
            pill.setLayoutParams(plp);
            pill.setOnClickListener(v -> {
                String res = core.applyFeedback(act);
                if (res != null && !res.isEmpty()) {
                    Toast.makeText(ctx, res, Toast.LENGTH_SHORT).show();
                }
            });
            steerRow.addView(pill);
        }
        steerScroll.addView(steerRow);
        nowCard.addView(steerScroll);

        body.addView(nowCard);

        // ---- CARD 3: LEFT-ALIGNED ACCORDION "VOLÚMENES DE LA MEZCLA" ----
        LinearLayout volCard = makeCard(ctx, SURFACE_CARD, BORDER_SUBTLE, dp);
        volCard.setPadding(0, 0, 0, 0);

        LinearLayout volHeader = new LinearLayout(ctx);
        volHeader.setOrientation(LinearLayout.HORIZONTAL);
        volHeader.setGravity(Gravity.CENTER_VERTICAL);
        volHeader.setPadding((int) (16 * dp), (int) (14 * dp), (int) (16 * dp), (int) (14 * dp));
        volHeader.setClickable(true);
        volHeader.setFocusable(true);

        DjBrandViews.DjIconView slidersIc = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.SLIDERS, 0xFFCBD5E1);
        int slPx = (int) (18 * dp);
        LinearLayout.LayoutParams slLp = new LinearLayout.LayoutParams(slPx, slPx);
        slLp.rightMargin = (int) (12 * dp);
        slidersIc.setLayoutParams(slLp);
        volHeader.addView(slidersIc);

        TextView volTitle = makeText(ctx, t("Volúmenes de la mezcla", "Mix volumes"), 14, TEXT_PRIMARY, true);
        volTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        volHeader.addView(volTitle);

        final DjBrandViews.DjIconView volChev = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.CHEVRON_DOWN, TEXT_SLATE);
        volChev.setLayoutParams(new LinearLayout.LayoutParams((int) (16 * dp), (int) (16 * dp)));
        volHeader.addView(volChev);
        volCard.addView(volHeader);

        final LinearLayout volBody = new LinearLayout(ctx);
        volBody.setOrientation(LinearLayout.VERTICAL);
        volBody.setPadding((int) (16 * dp), (int) (4 * dp), (int) (16 * dp), (int) (16 * dp));
        volBody.setVisibility(View.GONE);
        volBody.addView(makeDivider(ctx, dp));

        final boolean[] draggingVoice = { false };
        final boolean[] draggingDuck = { false };

        // Slider 1: Voz del DJ
        LinearLayout vLblRow = new LinearLayout(ctx);
        vLblRow.setOrientation(LinearLayout.HORIZONTAL);
        vLblRow.setPadding(0, (int) (12 * dp), 0, (int) (4 * dp));
        TextView vName = makeText(ctx, t("Voz del DJ", "DJ voice"), 12, 0xFFCBD5E1, false);
        vName.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView vPctTv = makeText(ctx, DjSettings.getDjVoicePercent() + "%", 12, MINT, true);
        vLblRow.addView(vName);
        vLblRow.addView(vPctTv);
        volBody.addView(vLblRow);

        final SeekBar voiceSeek = makeMintSeekBar(ctx, 80, Math.max(0, DjSettings.getDjVoicePercent() - 20));
        voiceSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar s) { draggingVoice[0] = true; }
            @Override public void onStopTrackingTouch(SeekBar s) { draggingVoice[0] = false; }
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int pct = 20 + p;
                vPctTv.setText(pct + "%");
                if (fromUser) DjSettings.setDjVoicePercent(pct);
            }
        });
        volBody.addView(voiceSeek);

        // Slider 2: Música al hablar (Ducking)
        LinearLayout dLblRow = new LinearLayout(ctx);
        dLblRow.setOrientation(LinearLayout.HORIZONTAL);
        dLblRow.setPadding(0, (int) (12 * dp), 0, (int) (4 * dp));
        TextView dName = makeText(ctx, t("Música al hablar (Ducking)", "Music while speaking (Ducking)"), 12, 0xFFCBD5E1, false);
        dName.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView dPctTv = makeText(ctx, DjSettings.getMusicDuckPercent() + "%", 12, MINT, true);
        dLblRow.addView(dName);
        dLblRow.addView(dPctTv);
        volBody.addView(dLblRow);

        final SeekBar duckSeek = makeMintSeekBar(ctx, 60, Math.max(0, DjSettings.getMusicDuckPercent() - 10));
        duckSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar s) { draggingDuck[0] = true; }
            @Override public void onStopTrackingTouch(SeekBar s) { draggingDuck[0] = false; }
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int pct = 10 + p;
                dPctTv.setText(pct + "%");
                if (fromUser) DjSettings.setMusicDuckPercent(pct);
            }
        });
        volBody.addView(duckSeek);

        // Slider 3: Velocidad de locución (0.85x .. 1.30x; 1.00x = natural)
        final boolean[] draggingSpeed = { false };
        LinearLayout sLblRow = new LinearLayout(ctx);
        sLblRow.setOrientation(LinearLayout.HORIZONTAL);
        sLblRow.setPadding(0, (int) (12 * dp), 0, (int) (4 * dp));
        TextView sName = makeText(ctx, t("Velocidad de locución (1.00x natural)", "Speech speed (1.00x natural)"), 12, 0xFFCBD5E1, false);
        sName.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView sValTv = makeText(ctx, String.format(Locale.US, "%.2fx", DjSettings.getVoiceSpeed()), 12, MINT, true);
        sLblRow.addView(sName);
        sLblRow.addView(sValTv);
        volBody.addView(sLblRow);

        final SeekBar speedSeek = makeMintSeekBar(ctx, 45, Math.max(0, Math.min(45, DjSettings.getVoiceSpeedPercent() - 85)));
        speedSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar s) { draggingSpeed[0] = true; }
            @Override public void onStopTrackingTouch(SeekBar s) { draggingSpeed[0] = false; }
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int pct = 85 + p;
                sValTv.setText(String.format(Locale.US, "%.2fx", pct / 100.0f));
                if (fromUser) DjSettings.setVoiceSpeedPercent(pct);
            }
        });
        volBody.addView(speedSeek);

        // Smooth track transition toggle inside Mixer accordion
        LinearLayout fadeRow = new LinearLayout(ctx);
        fadeRow.setOrientation(LinearLayout.HORIZONTAL);
        fadeRow.setGravity(Gravity.CENTER_VERTICAL);
        fadeRow.setPadding(0, (int) (12 * dp), 0, (int) (4 * dp));
        LinearLayout fadeTextCol = new LinearLayout(ctx);
        fadeTextCol.setOrientation(LinearLayout.VERTICAL);
        fadeTextCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        fadeTextCol.addView(makeText(ctx, t("Transición suave entre pistas", "Smooth track transitions"), 12, TEXT_PRIMARY, true));
        fadeTextCol.addView(makeText(ctx, t("Fade-out y fade-in progresivos al cambiar de tema",
                "Gradual fade-out and fade-in when switching tracks"), 11, 0xBF94A3B8, false));
        fadeRow.addView(fadeTextCol);
        final Switch smoothFadeSw = new Switch(ctx);
        smoothFadeSw.setChecked(DjSettings.isSmoothTrackFadesEnabled());
        styleMintSwitch(smoothFadeSw);
        smoothFadeSw.setOnCheckedChangeListener((b, checked) -> DjSettings.setSmoothTrackFadesEnabled(checked));
        fadeRow.addView(smoothFadeSw);
        volBody.addView(fadeRow);

        // Quick selector: Estilo de intervención en cabina
        LinearLayout styleRow = new LinearLayout(ctx);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        styleRow.setGravity(Gravity.CENTER_VERTICAL);
        styleRow.setPadding(0, (int) (12 * dp), 0, 0);
        TextView stLbl = makeText(ctx, t("Estilo en cabina", "Booth style"), 12, 0xFFCBD5E1, false);
        stLbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        styleRow.addView(stLbl);

        final LinearLayout stylePick = new LinearLayout(ctx);
        stylePick.setOrientation(LinearLayout.HORIZONTAL);
        stylePick.setGravity(Gravity.CENTER_VERTICAL);
        stylePick.setPadding((int) (10 * dp), (int) (7 * dp), (int) (8 * dp), (int) (7 * dp));
        styleRounded(stylePick, SURFACE_CONTROL, 0x16FFFFFF, 10f * dp, dp);
        stylePick.setClickable(true);
        stylePick.setFocusable(true);
        final TextView styleValTv = makeText(ctx, shortStyleLabel(DjSettings.getInterventionStyle()), 12, MINT, true);
        stylePick.addView(styleValTv);
        DjBrandViews.DjIconView stChev = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.CHEVRON_DOWN, TEXT_SLATE);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams((int) (14 * dp), (int) (14 * dp));
        scLp.leftMargin = (int) (6 * dp);
        stChev.setLayoutParams(scLp);
        stylePick.addView(stChev);
        stylePick.setOnClickListener(v -> {
            DjSettings.InterventionStyle[] styles = DjSettings.InterventionStyle.values();
            String[] labels = new String[styles.length];
            for (int i = 0; i < styles.length; i++) labels[i] = styles[i].label();
            new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(t("Estilo de intervención en cabina", "Booth intervention style"))
                    .setItems(labels, (d, which) -> {
                        DjSettings.setInterventionStyle(styles[which]);
                        styleValTv.setText(shortStyleLabel(styles[which]));
                        Toast.makeText(ctx, t("Estilo: ", "Style: ") + shortStyleLabel(styles[which]), Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(t("Cancelar", "Cancel"), null)
                    .show();
        });
        styleRow.addView(stylePick);
        volBody.addView(styleRow);

        // Quick live mix preview button right in the Mixer accordion
        TextView testMixBtn = makeText(ctx, t("Probar mezcla en vivo", "Test live mix"), 12, MINT, true);
        testMixBtn.setGravity(Gravity.CENTER);
        testMixBtn.setPadding((int) (12 * dp), (int) (9 * dp), (int) (12 * dp), (int) (9 * dp));
        styleRounded(testMixBtn, MINT_SOFT, MINT_BORDER, 10f * dp, dp);
        testMixBtn.setClickable(true);
        testMixBtn.setFocusable(true);
        LinearLayout.LayoutParams tmLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tmLp.topMargin = (int) (12 * dp);
        testMixBtn.setLayoutParams(tmLp);
        testMixBtn.setOnClickListener(v -> {
            testMixBtn.setEnabled(false);
            testMixBtn.setText(t("Probando mezcla…", "Testing mix…"));
            core.testOfflineDuckingMixAsync((ok, msg) -> main.post(() -> {
                testMixBtn.setEnabled(true);
                testMixBtn.setText(t("Probar mezcla en vivo", "Test live mix"));
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
            }));
        });
        volBody.addView(testMixBtn);
        volCard.addView(volBody);

        volHeader.setOnClickListener(v -> {
            boolean open = volBody.getVisibility() != View.VISIBLE;
            volBody.setVisibility(open ? View.VISIBLE : View.GONE);
            volChev.setRotation(open ? 180f : 0f);
        });
        body.addView(volCard);

        // ---- CARD 4: COLLAPSIBLE "HISTORIAL RECIENTE DEL DJ" ----
        LinearLayout histCard = makeCard(ctx, SURFACE_CARD, BORDER_SUBTLE, dp);
        histCard.setPadding(0, 0, 0, 0);

        LinearLayout histHeader = new LinearLayout(ctx);
        histHeader.setOrientation(LinearLayout.HORIZONTAL);
        histHeader.setGravity(Gravity.CENTER_VERTICAL);
        histHeader.setPadding((int) (16 * dp), (int) (14 * dp), (int) (16 * dp), (int) (14 * dp));
        histHeader.setClickable(true);
        histHeader.setFocusable(true);

        DjBrandViews.DjIconView histIc = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.CLOCK, 0xFFCBD5E1);
        LinearLayout.LayoutParams hiLp = new LinearLayout.LayoutParams(slPx, slPx);
        hiLp.rightMargin = (int) (12 * dp);
        histIc.setLayoutParams(hiLp);
        histHeader.addView(histIc);

        TextView histTitle = makeText(ctx, t("Historial reciente del DJ", "Recent DJ remarks"), 14, TEXT_PRIMARY, true);
        histTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        histHeader.addView(histTitle);

        final DjBrandViews.DjIconView histChev = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.CHEVRON_DOWN, TEXT_SLATE);
        histChev.setLayoutParams(new LinearLayout.LayoutParams((int) (16 * dp), (int) (16 * dp)));
        histHeader.addView(histChev);
        histCard.addView(histHeader);

        final LinearLayout histBody = new LinearLayout(ctx);
        histBody.setOrientation(LinearLayout.VERTICAL);
        histBody.setPadding((int) (16 * dp), (int) (4 * dp), (int) (16 * dp), (int) (14 * dp));
        histBody.setVisibility(View.GONE);
        histCard.addView(histBody);
        final String[] lastRenderedHistSig = { "" };
        final String[] currentQuoteText = { "" };
        body.addView(histCard);

        // ---- 3. FIXED BOTTOM ACTION BAR (EXACT HIERARCHY FROM HTML) ----
        LinearLayout footer = new LinearLayout(ctx);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setBackgroundColor(SURFACE_BASE);
        footer.setPadding((int) (16 * dp), (int) (10 * dp), (int) (16 * dp), (int) (16 * dp));
        sheet.addView(makeDivider(ctx, dp));

        final TextView inlineFeedbackTv = makeText(ctx, "", 12, MINT, false);
        inlineFeedbackTv.setMaxLines(2);
        inlineFeedbackTv.setEllipsize(TextUtils.TruncateAt.END);
        inlineFeedbackTv.setPadding(0, 0, 0, (int) (8 * dp));
        inlineFeedbackTv.setVisibility(View.GONE);
        footer.addView(inlineFeedbackTv);

        LinearLayout actionRow = new LinearLayout(ctx);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);

        // Primary Mint Filled: "Hablar ahora"
        final LinearLayout speakNowBtn = new LinearLayout(ctx);
        speakNowBtn.setOrientation(LinearLayout.HORIZONTAL);
        speakNowBtn.setGravity(Gravity.CENTER);
        speakNowBtn.setMinimumHeight((int) (48 * dp));
        speakNowBtn.setClickable(true);
        speakNowBtn.setFocusable(true);
        styleRounded(speakNowBtn, MINT, Color.TRANSPARENT, 12f * dp, dp);
        LinearLayout.LayoutParams snLp = new LinearLayout.LayoutParams(0, (int) (48 * dp), 1f);
        snLp.rightMargin = (int) (10 * dp);
        speakNowBtn.setLayoutParams(snLp);

        final DjBrandViews.DjIconView micIcon = new DjBrandViews.DjIconView(ctx, DjBrandViews.IconType.MIC, SURFACE_BASE);
        int micPx = (int) (18 * dp);
        LinearLayout.LayoutParams miLp = new LinearLayout.LayoutParams(micPx, micPx);
        miLp.rightMargin = (int) (7 * dp);
        micIcon.setLayoutParams(miLp);
        speakNowBtn.addView(micIcon);

        final TextView speakNowLabel = makeText(ctx, t("Hablar ahora", "Speak now"), 14, SURFACE_BASE, true);
        speakNowBtn.addView(speakNowLabel);
        actionRow.addView(speakNowBtn);

        // Secondary Dark Tonal: "Pause DJ" / "Resume DJ" / "Enable DJ"
        final LinearLayout pauseBtn = new LinearLayout(ctx);
        pauseBtn.setOrientation(LinearLayout.HORIZONTAL);
        pauseBtn.setGravity(Gravity.CENTER);
        pauseBtn.setMinimumHeight((int) (48 * dp));
        pauseBtn.setClickable(true);
        pauseBtn.setFocusable(true);
        styleRounded(pauseBtn, SURFACE_CONTROL, 0x16FFFFFF, 12f * dp, dp);
        pauseBtn.setLayoutParams(new LinearLayout.LayoutParams(0, (int) (48 * dp), 1f));

        final TextView pauseBtnLabel = makeText(ctx, t("Pausar DJ", "Pause DJ"), 14, TEXT_PRIMARY, true);
        pauseBtn.addView(pauseBtnLabel);
        actionRow.addView(pauseBtn);
        footer.addView(actionRow);

        // Discreet destructive text link centered below: "Disable DJ"
        final TextView deactivateBtn = makeText(ctx, t("Desactivar DJ", "Disable DJ"), 12, DANGER, true);
        deactivateBtn.setGravity(Gravity.CENTER);
        deactivateBtn.setPadding((int) (16 * dp), (int) (10 * dp), (int) (16 * dp), (int) (4 * dp));
        deactivateBtn.setClickable(true);
        deactivateBtn.setFocusable(true);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dLp.gravity = Gravity.CENTER_HORIZONTAL;
        dLp.topMargin = (int) (4 * dp);
        deactivateBtn.setLayoutParams(dLp);
        footer.addView(deactivateBtn);
        sheet.addView(footer);

        // ---- LIVE STATE RENDERER ----
        final Bitmap[] lastArtRef = { null };
        final boolean[] syncingSwitch = { false };

        final Runnable applyLiveUi = () -> {
            if (!dialog.isShowing()) return;
            DjOrchestrator.SessionSnapshot snap = orch != null ? orch.getSessionSnapshot() : null;
            DjContextEngine.ContextSnapshot ctxSnap = snap != null ? snap.context : core.getContextEngine().snapshot();
            DjOrchestrator.SessionStatus status = snap != null ? snap.status : DjOrchestrator.SessionStatus.INACTIVE;
            boolean isSpeaking = status == DjOrchestrator.SessionStatus.SPEAKING
                    || core.getStateMachine().isSpeakingOrDucking();
            boolean isPaused = status == DjOrchestrator.SessionStatus.PAUSED;
            boolean isActive = (snap != null && snap.sessionActive) || DjSettings.isEnabled();

            // 1. Header status chip, engine subtitle & equalizer
            subTitle.setText(buildEngineSubtitle(orch));
            if (isSpeaking) {
                headerEq.setBarColor(MINT);
                headerEq.setMode(DjBrandViews.DjEqualizerBarsView.MODE_SPEAKING);
                styleCircle(headerIconCircle, MINT_SOFT, MINT, dp);
                stylePillChip(statusChip, t("Hablando…", "Speaking…"), MINT, Color.TRANSPARENT, SURFACE_BASE, dp);
            } else if (isPaused) {
                headerEq.setBarColor(0xFFCBD5E1);
                headerEq.setMode(DjBrandViews.DjEqualizerBarsView.MODE_PAUSED);
                styleCircle(headerIconCircle, SURFACE_CONTROL, 0x22FFFFFF, dp);
                stylePillChip(statusChip, t("En pausa", "Paused"), SURFACE_CONTROL, 0x1AFFFFFF, 0xFFCBD5E1, dp);
            } else if (isActive) {
                headerEq.setBarColor(MINT);
                headerEq.setMode(DjBrandViews.DjEqualizerBarsView.MODE_LIVE);
                styleCircle(headerIconCircle, MINT_SOFT, 0x4D10D9A0, dp);
                stylePillChip(statusChip, t("En vivo", "Live"), MINT_SOFT, 0x4010D9A0, MINT, dp);
            } else {
                headerEq.setBarColor(TEXT_SLATE);
                headerEq.setMode(DjBrandViews.DjEqualizerBarsView.MODE_PAUSED);
                styleCircle(headerIconCircle, SURFACE_CONTROL, 0x1AFFFFFF, dp);
                stylePillChip(statusChip, t("Inactivo", "Inactive"), SURFACE_CONTROL, 0x1AFFFFFF, TEXT_SLATE, dp);
            }

            // 2. Error banner
            String errMsg = snap != null ? snap.errorMessage : "";
            if (!errMsg.isEmpty()) {
                errorCard.setVisibility(View.VISIBLE);
                errorText.setText(errMsg);
            } else {
                errorCard.setVisibility(View.GONE);
            }

            // 3. Mood chips (2x3)
            DjSettings.Mood curMood = DjSettings.getSessionMood();
            for (DjSettings.Mood m : moods) {
                boolean sel = (m == curMood);
                LinearLayout chip = moodChipViews.get(m);
                DjBrandViews.DjIconView ic = moodIconViews.get(m);
                TextView lbl = moodLabelViews.get(m);
                if (chip != null && ic != null && lbl != null) {
                    styleRounded(chip, sel ? MINT_SOFT : SURFACE_CONTROL,
                            sel ? MINT : Color.TRANSPARENT, 12f * dp, dp);
                    ic.setTintColor(sel ? MINT : 0xFFCBD5E1);
                    lbl.setTextColor(sel ? MINT : 0xFFCBD5E1);
                    lbl.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                }
            }

            // 4. Persona, frequency & name-usage controls
            DjSettings.HostPersona curPersona = DjSettings.getHostPersona();
            for (DjSettings.HostPersona hp : personas) {
                TextView pChip = personaChipViews.get(hp);
                if (pChip != null) {
                    boolean sel = (hp == curPersona);
                    styleRounded(pChip, sel ? MINT_SOFT : SURFACE_CONTROL,
                            sel ? MINT : 0x16FFFFFF, 999f * dp, dp);
                    pChip.setTextColor(sel ? MINT : 0xFFCBD5E1);
                    pChip.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                }
            }
            boolean midOn = DjSettings.isAllowMidSongInterrupt();
            if (midSongSwitch.isChecked() != midOn) {
                syncingSwitch[0] = true;
                midSongSwitch.setChecked(midOn);
                syncingSwitch[0] = false;
            }
            rhythmValueTv.setText(shortFreqLabel(DjSettings.getFrequency()));
            nameFreqValueTv.setText(DjSettings.getNameFrequency().shortLabel());

            String activeCustomPrompt = DjSettings.getCustomSessionPrompt();
            if (!activeCustomPrompt.isEmpty()) {
                promptValTv.setText(activeCustomPrompt);
                promptValTv.setTextColor(MINT);
                promptValTv.setTypeface(Typeface.DEFAULT_BOLD);
                styleRounded(promptPill, MINT_SOFT, MINT_BORDER, 12f * dp, dp);
                clearPromptTv.setVisibility(View.VISIBLE);
            } else {
                promptValTv.setText(t("Pedir estilo o tema…", "Ask for a vibe or topic…"));
                promptValTv.setTextColor(TEXT_SLATE);
                promptValTv.setTypeface(Typeface.DEFAULT);
                styleRounded(promptPill, SURFACE_CONTROL, 0x16FFFFFF, 12f * dp, dp);
                clearPromptTv.setVisibility(View.GONE);
            }

            // 5. Sonando ahora + A continuación
            speakingBanner.setVisibility(isSpeaking ? View.VISIBLE : View.GONE);
            String displayQuote = (snap != null && !snap.activeSpeechScript.isEmpty())
                    ? snap.activeSpeechScript
                    : (snap != null ? snap.lastSpokenScript : "");
            currentQuoteText[0] = displayQuote;
            if (!displayQuote.isEmpty()) {
                djQuoteTv.setText("«" + displayQuote + "»");
                styleRounded(quoteBox, isSpeaking ? MINT_SOFT : SURFACE_CONTROL,
                        isSpeaking ? MINT_BORDER : 0x16FFFFFF, 10f * dp, dp);
                djQuoteTv.setTextColor(isSpeaking ? 0xFFD9FFF5 : 0xFFCBD5E1);
                quoteBox.setVisibility(View.VISIBLE);
            } else {
                quoteBox.setVisibility(View.GONE);
            }
            if (isSpeaking) {
                djArtView.setOnAirMode(true);
                djArtView.setVisibility(View.VISIBLE);
                artImage.setVisibility(View.GONE);
            } else {
                djArtView.setOnAirMode(false);
                Bitmap art = ctxSnap != null ? ctxSnap.artwork : null;
                if (art != lastArtRef[0]) {
                    lastArtRef[0] = art;
                    if (art != null && !art.isRecycled()) artImage.setImageBitmap(art);
                }
                boolean hasArt = art != null && !art.isRecycled();
                artImage.setVisibility(hasArt ? View.VISIBLE : View.GONE);
                djArtView.setVisibility(hasArt ? View.GONE : View.VISIBLE);
            }

            // Refresh recent DJ remarks history when open
            if (histBody.getVisibility() == View.VISIBLE && core.getMemoryEngine() != null) {
                java.util.List<DjMemoryEngine.ScriptHistoryEntry> entries = core.getMemoryEngine().getRecentScriptEntries(5);
                StringBuilder sig = new StringBuilder();
                for (DjMemoryEngine.ScriptHistoryEntry e : entries) {
                    sig.append(e.timestampMs).append(':').append(e.rating).append('|');
                }
                String sigStr = sig.toString();
                if (!sigStr.equals(lastRenderedHistSig[0])) {
                    lastRenderedHistSig[0] = sigStr;
                    populateHistoryRows(ctx, histBody, entries, core, dp);
                }
            }

            DjContextEngine.TrackInfo cur = ctxSnap != null ? ctxSnap.current : null;
            if (cur != null && cur.isValid()) {
                nowTitleTv.setText(cur.title);
                nowArtistTv.setText(!cur.artist.isEmpty() ? cur.artist : "YouTube Music");
                long dur = cur.durationMs;
                long pos = core.getContextEngine().getEstimatedPositionMs();
                posTimeTv.setText(formatTime(pos));
                if (dur > 0L) {
                    durTimeTv.setText(formatTime(dur));
                    progressBar.setProgress((int) Math.max(0L, Math.min(1000L, (pos * 1000L) / dur)));
                } else {
                    durTimeTv.setText("--:--");
                    progressBar.setProgress(0);
                }
            } else {
                nowTitleTv.setText(t("Sin canción en reproducción", "No track playing"));
                nowArtistTv.setText(t("Reproduce música en YouTube Music", "Play music in YouTube Music"));
                posTimeTv.setText("0:00");
                durTimeTv.setText("--:--");
                progressBar.setProgress(0);
            }

            PlaybackQueueController.SessionTrack djNext = (snap != null && DjSettings.isAllowQueueAutomation())
                    ? snap.djNextTrack : null;
            DjContextEngine.TrackInfo nxt = ctxSnap != null ? ctxSnap.next : null;
            if (djNext != null && !djNext.title.isEmpty()) {
                String line = djNext.artist.isEmpty() ? djNext.title : (djNext.title + " · " + djNext.artist);
                nextLineTv.setText(line);
                nextDiv.setVisibility(View.VISIBLE);
                nextRow.setVisibility(View.VISIBLE);
            } else if (nxt != null && nxt.isValid()) {
                String line = nxt.artist.isEmpty() ? nxt.title : (nxt.title + " · " + nxt.artist);
                nextLineTv.setText(line);
                nextDiv.setVisibility(View.VISIBLE);
                nextRow.setVisibility(View.VISIBLE);
            } else {
                nextLineTv.setText(t("Cola de YouTube Music", "YouTube Music queue"));
                nextDiv.setVisibility(View.VISIBLE);
                nextRow.setVisibility(View.VISIBLE);
            }
            boolean hasPrefetch = snap != null && snap.prefetchedNextTitle != null && !snap.prefetchedNextTitle.isEmpty();
            prefetchBadge.setVisibility(hasPrefetch ? View.VISIBLE : View.GONE);

            // 6. Sliders sync when not dragging
            if (!draggingVoice[0]) {
                int vp = DjSettings.getDjVoicePercent();
                vPctTv.setText(vp + "%");
                if (voiceSeek.getProgress() != Math.max(0, vp - 20)) voiceSeek.setProgress(Math.max(0, vp - 20));
            }
            if (!draggingDuck[0]) {
                int dpct = DjSettings.getMusicDuckPercent();
                dPctTv.setText(dpct + "%");
                if (duckSeek.getProgress() != Math.max(0, dpct - 10)) duckSeek.setProgress(Math.max(0, dpct - 10));
            }
            if (!draggingSpeed[0]) {
                int spct = DjSettings.getVoiceSpeedPercent();
                sValTv.setText(String.format(Locale.US, "%.2fx", spct / 100.0f));
                int spProg = Math.max(0, Math.min(45, spct - 85));
                if (speedSeek.getProgress() != spProg) speedSeek.setProgress(spProg);
            }

            // 7. Bottom action hierarchy (primary toggles cleanly into active "Stop voice" while speaking!)
            if (isSpeaking) {
                speakNowLabel.setText(t("Detener voz", "Stop voice"));
                speakNowLabel.setTextColor(DANGER);
                micIcon.setIconType(DjBrandViews.IconType.STOP);
                micIcon.setTintColor(DANGER);
                styleRounded(speakNowBtn, 0x24F87171, DANGER, 12f * dp, dp);
                speakNowBtn.setEnabled(true);
                speakNowBtn.setAlpha(1.0f);
            } else {
                speakNowLabel.setText(t("Hablar ahora", "Speak now"));
                speakNowLabel.setTextColor(SURFACE_BASE);
                micIcon.setIconType(DjBrandViews.IconType.MIC);
                micIcon.setTintColor(SURFACE_BASE);
                styleRounded(speakNowBtn, MINT, Color.TRANSPARENT, 12f * dp, dp);
                speakNowBtn.setEnabled(true);
                speakNowBtn.setAlpha(1.0f);
            }

            if (!isActive) {
                pauseBtnLabel.setText(t("Activar DJ", "Enable DJ"));
            } else if (isPaused) {
                pauseBtnLabel.setText(t("Reanudar DJ", "Resume DJ"));
            } else {
                pauseBtnLabel.setText(t("Pausar DJ", "Pause DJ"));
            }
            deactivateBtn.setVisibility(isActive ? View.VISIBLE : View.GONE);
        };

        // ---- INTERACTION HANDLERS ----
        for (DjSettings.HostPersona hp : personas) {
            TextView pChip = personaChipViews.get(hp);
            if (pChip != null) {
                pChip.setOnClickListener(v -> {
                    DjSettings.setHostPersona(hp);
                    Toast.makeText(ctx, t("Personalidad: ", "Persona: ") + hp.shortLabel(), Toast.LENGTH_SHORT).show();
                    applyLiveUi.run();
                });
            }
        }

        likeQuoteBtn.setOnClickListener(v -> {
            if (!currentQuoteText[0].isEmpty() && core.getMemoryEngine() != null) {
                core.getMemoryEngine().recordScriptFeedback(currentQuoteText[0], true);
                Toast.makeText(ctx, t("Anotado: más estilo así", "Noted: more like this"), Toast.LENGTH_SHORT).show();
                lastRenderedHistSig[0] = "";
                applyLiveUi.run();
            }
        });

        dislikeQuoteBtn.setOnClickListener(v -> {
            if (!currentQuoteText[0].isEmpty() && core.getMemoryEngine() != null) {
                core.getMemoryEngine().recordScriptFeedback(currentQuoteText[0], false);
                Toast.makeText(ctx, t("No volveré a repetir esa frase", "Won't repeat that line again"), Toast.LENGTH_SHORT).show();
                lastRenderedHistSig[0] = "";
                applyLiveUi.run();
            }
        });

        freshLineBtn.setOnClickListener(v -> {
            if (!currentQuoteText[0].isEmpty() && core.getMemoryEngine() != null) {
                core.getMemoryEngine().recordScriptFeedback(currentQuoteText[0], false);
            }
            showInlineStatus(inlineFeedbackTv, t("Buscando otro ángulo…", "Finding a fresh angle…"), false);
            core.regenerateDjLineAsync((ok, msg) -> main.post(() -> {
                showInlineStatus(inlineFeedbackTv, ok ? "" : msg, !ok);
                lastRenderedHistSig[0] = "";
                applyLiveUi.run();
            }));
        });

        histHeader.setOnClickListener(v -> {
            boolean open = histBody.getVisibility() != View.VISIBLE;
            histBody.setVisibility(open ? View.VISIBLE : View.GONE);
            histChev.setRotation(open ? 180f : 0f);
            if (open) {
                lastRenderedHistSig[0] = "";
                applyLiveUi.run();
            }
        });

        nameFreqSelect.setOnClickListener(v -> {
            DjSettings.NameFrequency[] nfs = DjSettings.NameFrequency.values();
            String[] nfLabels = new String[nfs.length];
            for (int i = 0; i < nfs.length; i++) nfLabels[i] = nfs[i].label();
            new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(t("¿Cada cuánto usar tu nombre?", "How often to use your name?"))
                    .setItems(nfLabels, (d, which) -> {
                        DjSettings.setNameFrequency(nfs[which]);
                        Toast.makeText(ctx, t("Nombre: ", "Name usage: ") + nfs[which].shortLabel(), Toast.LENGTH_SHORT).show();
                        applyLiveUi.run();
                    })
                    .setNegativeButton(t("Cancelar", "Cancel"), null)
                    .show();
        });

        for (int i = 0; i < moods.length; i++) {
            final DjSettings.Mood m = moods[i];
            final String lbl = moodLabels[i];
            LinearLayout chip = moodChipViews.get(m);
            if (chip != null) {
                chip.setOnClickListener(v -> {
                    DjSettings.setSessionMood(m);
                    Toast.makeText(ctx, t("Ambiente: ", "Vibe: ") + lbl, Toast.LENGTH_SHORT).show();
                    applyLiveUi.run();
                });
            }
        }

        midSongSwitch.setOnCheckedChangeListener((b, checked) -> {
            if (syncingSwitch[0]) return;
            DjSettings.setAllowMidSongInterrupt(checked);
            Toast.makeText(ctx, checked
                    ? t("Intervenciones a medio tema activadas", "Mid-song remarks enabled")
                    : t("Solo hablará al cambiar de canción", "Will only speak between tracks"),
                    Toast.LENGTH_SHORT).show();
        });

        final DjSettings.Frequency[] freqOpts = {
                DjSettings.Frequency.EVERY_TRACK,
                DjSettings.Frequency.VERY_FREQUENT,
                DjSettings.Frequency.FREQUENT,
                DjSettings.Frequency.MODERATE,
                DjSettings.Frequency.SMART,
                DjSettings.Frequency.OCCASIONAL,
                DjSettings.Frequency.ON_DEMAND
        };
        final String[] freqLabels = {
                t("Cada canción", "Every track"),
                t("Cada 2 canciones", "Every 2 tracks"),
                t("Cada 3 canciones (recomendado)", "Every 3 tracks (recommended)"),
                t("Cada 4 canciones", "Every 4 tracks"),
                t("Inteligente (3–5 canciones)", "Smart (3–5 tracks)"),
                t("Ocasional (~6 canciones)", "Occasional (~6 tracks)"),
                t("Solo cuando toque Hablar", "Only when I tap Speak")
        };
        rhythmSelect.setOnClickListener(v -> new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(t("Ritmo de intervención", "Speaking cadence"))
                .setItems(freqLabels, (d, which) -> {
                    DjSettings.setFrequency(freqOpts[which]);
                    Toast.makeText(ctx, t("Ritmo: ", "Cadence: ") + shortFreqLabel(freqOpts[which]), Toast.LENGTH_SHORT).show();
                    applyLiveUi.run();
                })
                .setNegativeButton(t("Cancelar", "Cancel"), null)
                .show());

        clearPromptTv.setOnClickListener(v -> {
            DjSettings.setCustomSessionPrompt("");
            if (DjSettings.getMusicMode() == DjSettings.MusicMode.CUSTOM_AI_SESSION) {
                DjSettings.setMusicMode(DjSettings.MusicMode.SMART_MIX);
            }
            Toast.makeText(ctx, t("Indicación personalizada limpiada", "Custom request cleared"), Toast.LENGTH_SHORT).show();
            applyLiveUi.run();
        });

        promptPill.setOnClickListener(v -> showCustomPromptDialog(ctx, core, main, dp, applyLiveUi));

        speakNowBtn.setOnClickListener(v -> {
            if (core.getStateMachine().isSpeakingOrDucking() || core.getAudioMixer().isDucking()) {
                if (orch != null) orch.cancelSpeechNow();
                showInlineStatus(inlineFeedbackTv, "", false);
                Toast.makeText(ctx, t("Voz detenida · música al 100%", "Voice stopped · music at 100%"), Toast.LENGTH_SHORT).show();
                applyLiveUi.run();
                return;
            }
            showInlineStatus(inlineFeedbackTv, t("DJ preparando intervención…", "DJ preparing remark…"), false);
            core.triggerDjNowAsync((ok, msg) -> main.post(() -> {
                showInlineStatus(inlineFeedbackTv, ok ? "" : msg, !ok);
                if (!ok && msg != null && !msg.isEmpty()) Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
                applyLiveUi.run();
            }));
        });

        pauseBtn.setOnClickListener(v -> {
            boolean active = (orch != null && orch.isSessionActive()) || DjSettings.isEnabled();
            if (!active) {
                core.startDjSessionAsync((ok, msg) -> main.post(() -> {
                    Toast.makeText(ctx, ok ? t("DJ activado", "DJ enabled") : msg, Toast.LENGTH_SHORT).show();
                    applyLiveUi.run();
                }));
            } else if (orch != null && orch.isSessionPaused()) {
                core.resumeDjSession();
                Toast.makeText(ctx, t("DJ reanudado", "DJ resumed"), Toast.LENGTH_SHORT).show();
                applyLiveUi.run();
            } else {
                core.pauseDjSession();
                Toast.makeText(ctx, t("DJ en pausa · tu música sigue", "DJ paused · your music keeps playing"), Toast.LENGTH_SHORT).show();
                applyLiveUi.run();
            }
        });

        deactivateBtn.setOnClickListener(v -> {
            core.endDjSession();
            Toast.makeText(ctx, t("DJ desactivado", "DJ disabled"), Toast.LENGTH_SHORT).show();
            applyLiveUi.run();
        });

        final DjOrchestrator.SessionListener listener = snapshot -> main.post(applyLiveUi);
        if (orch != null) orch.addSessionListener(listener);

        final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                if (!dialog.isShowing()) return;
                applyLiveUi.run();
                main.postDelayed(this, 1000L);
            }
        };

        dialog.setOnDismissListener(d -> {
            main.removeCallbacks(ticker);
            if (orch != null) orch.removeSessionListener(listener);
            activeDialogRef = new WeakReference<>(null);
            if (reopenAfterSettingsLangChange) {
                reopenAfterSettingsLangChange = false;
                // Keep Console fresh in new language when user returns from Settings
            }
        });

        dialog.setContentView(sheet);
        activeDialogRef = new WeakReference<>(dialog);
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, (int) (dm.heightPixels * 0.90f));
            w.setGravity(Gravity.BOTTOM);
        }

        applyLiveUi.run();
        main.postDelayed(ticker, 1000L);
    }

    // ---- UI HELPERS ----

    private static FrameLayout makeCircularIconButton(
            Context ctx, DjBrandViews.IconType iconType, int sizeDp, float dp, String contentDesc
    ) {
        FrameLayout btn = new FrameLayout(ctx);
        int px = (int) (sizeDp * dp);
        btn.setLayoutParams(new LinearLayout.LayoutParams(px, px));
        styleCircle(btn, SURFACE_CARD, BORDER_SUBTLE, dp);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setContentDescription(contentDesc);

        DjBrandViews.DjIconView ic = new DjBrandViews.DjIconView(ctx, iconType, TEXT_PRIMARY);
        int icPx = (int) (20 * dp);
        ic.setLayoutParams(new FrameLayout.LayoutParams(icPx, icPx, Gravity.CENTER));
        btn.addView(ic);
        return btn;
    }

    private static void styleCircle(View v, int fillColor, int strokeColor, float dp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(fillColor);
        if (strokeColor != Color.TRANSPARENT) bg.setStroke((int) Math.max(1f, dp), strokeColor);
        v.setBackground(bg);
    }

    private static void styleRounded(View v, int fillColor, int strokeColor, float radiusPx, float dp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(radiusPx);
        if (strokeColor != Color.TRANSPARENT) bg.setStroke((int) Math.max(1f, dp), strokeColor);
        v.setBackground(bg);
    }

    private static void stylePillChip(TextView tv, String text, int fillColor, int strokeColor, int textColor, float dp) {
        tv.setText(text);
        tv.setTextColor(textColor);
        styleRounded(tv, fillColor, strokeColor, 999f * dp, dp);
    }

    private static LinearLayout makeCard(Context ctx, int fillColor, int borderColor, float dp) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        styleRounded(card, fillColor, borderColor, 16f * dp, dp);
        int p = (int) (16 * dp);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (12 * dp);
        card.setLayoutParams(lp);
        return card;
    }

    private static View makeDivider(Context ctx, float dp) {
        View d = new View(ctx);
        d.setBackgroundColor(DIVIDER_SUBTLE);
        d.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1f, dp)));
        return d;
    }

    private static SeekBar makeMintSeekBar(Context ctx, int max, int progress) {
        SeekBar sb = new SeekBar(ctx);
        sb.setMax(max);
        sb.setProgress(progress);
        sb.getProgressDrawable().setColorFilter(MINT, PorterDuff.Mode.SRC_IN);
        sb.getThumb().setColorFilter(MINT, PorterDuff.Mode.SRC_IN);
        return sb;
    }

    private static void styleMintSwitch(Switch sw) {
        try {
            int[][] states = new int[][] {
                    new int[] { android.R.attr.state_checked },
                    new int[] {}
            };
            sw.setThumbTintList(new ColorStateList(states, new int[] { Color.WHITE, 0xFFCBD5E1 }));
            sw.setTrackTintList(new ColorStateList(states, new int[] { MINT, SURFACE_CONTROL }));
        } catch (Throwable ignored) {}
    }

    private static TextView makeKicker(Context ctx, String text, int color) {
        TextView tv = makeText(ctx, text, 11, color, true);
        tv.setLetterSpacing(0.08f);
        return tv;
    }

    private static TextView makeText(Context ctx, String text, int sp, int color, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static void showInlineStatus(TextView tv, String msg, boolean isError) {
        if (tv == null) return;
        if (msg == null || msg.trim().isEmpty()) {
            tv.setVisibility(View.GONE);
        } else {
            tv.setTextColor(isError ? DANGER : MINT);
            tv.setText(msg.trim());
            tv.setVisibility(View.VISIBLE);
        }
    }

    private static String shortStyleLabel(DjSettings.InterventionStyle st) {
        if (st == null) return "Radio FM";
        switch (st) {
            case RADIO_FM: return "Radio FM";
            case CLUB_DROP: return "Club / Drop";
            case VINTAGE_RADIO: return t("Vinilo Retro", "Retro Vinyl");
            case CLEAN_DUCK: return t("Cabina limpia", "Clean Booth");
            default: return "Radio FM";
        }
    }

    private static String shortFreqLabel(DjSettings.Frequency f) {
        if (f == null) return t("Cada 3", "Every 3");
        switch (f) {
            case EVERY_TRACK: return t("Cada canción", "Every track");
            case VERY_FREQUENT: return t("Cada 2", "Every 2");
            case FREQUENT: return t("Cada 3", "Every 3");
            case MODERATE: return t("Cada 4", "Every 4");
            case OCCASIONAL: return t("Ocasional", "Occasional");
            case VERY_OCCASIONAL: return t("Muy raro", "Very rare");
            case CUSTOM: return DjSettings.getCustomIntervalMinutes() + " min";
            case ON_DEMAND: return t("Solo manual", "Manual only");
            case SILENT: return t("Silencio", "Silent");
            default: return t("Inteligente", "Smart");
        }
    }

    private static void populateHistoryRows(
            Context ctx, LinearLayout container, java.util.List<DjMemoryEngine.ScriptHistoryEntry> entries,
            DjCore core, float dp
    ) {
        container.removeAllViews();
        container.addView(makeDivider(ctx, dp));
        if (entries == null || entries.isEmpty()) {
            TextView empty = makeText(ctx, t("Aún no hay locuciones en esta sesión.", "No remarks yet in this session."), 12, TEXT_SLATE, false);
            empty.setPadding(0, (int) (10 * dp), 0, (int) (2 * dp));
            container.addView(empty);
            return;
        }
        for (int i = 0; i < entries.size(); i++) {
            final DjMemoryEngine.ScriptHistoryEntry e = entries.get(i);
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, (int) (9 * dp), 0, (int) (9 * dp));

            String segBadge = "";
            if (e.segmentName != null && !e.segmentName.isEmpty()) {
                for (DjScriptBank.Segment s : DjScriptBank.Segment.values()) {
                    if (s.name().equalsIgnoreCase(e.segmentName)) {
                        segBadge = s.label();
                        break;
                    }
                }
            }
            if (!segBadge.isEmpty()) {
                TextView badge = makeText(ctx, segBadge.toUpperCase(Locale.ROOT), 10, MINT, true);
                row.addView(badge);
            }
            TextView scriptTv = makeText(ctx, "«" + e.script + "»", 12, 0xFFE2E8F0, false);
            scriptTv.setPadding(0, (int) (2 * dp), 0, (int) (4 * dp));
            row.addView(scriptTv);

            LinearLayout btns = new LinearLayout(ctx);
            btns.setOrientation(LinearLayout.HORIZONTAL);
            TextView up = makeText(ctx, e.rating > 0 ? t("👍 Guardada", "👍 Liked") : "👍", 11,
                    e.rating > 0 ? MINT : TEXT_SLATE, e.rating > 0);
            up.setPadding((int) (8 * dp), (int) (3 * dp), (int) (8 * dp), (int) (3 * dp));
            styleRounded(up, e.rating > 0 ? MINT_SOFT : SURFACE_CONTROL, e.rating > 0 ? MINT_BORDER : 0x16FFFFFF, 999f * dp, dp);
            up.setClickable(true);
            up.setOnClickListener(v -> {
                if (core.getMemoryEngine() != null) core.getMemoryEngine().recordScriptFeedback(e.script, true);
                populateHistoryRows(ctx, container, core.getMemoryEngine().getRecentScriptEntries(5), core, dp);
            });
            btns.addView(up);

            TextView dn = makeText(ctx, e.rating < 0 ? t("👎 Evitada", "👎 Avoided") : "👎", 11,
                    e.rating < 0 ? DANGER : TEXT_SLATE, e.rating < 0);
            dn.setPadding((int) (8 * dp), (int) (3 * dp), (int) (8 * dp), (int) (3 * dp));
            styleRounded(dn, e.rating < 0 ? 0x24F87171 : SURFACE_CONTROL, e.rating < 0 ? DANGER : 0x16FFFFFF, 999f * dp, dp);
            dn.setClickable(true);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.leftMargin = (int) (6 * dp);
            dn.setLayoutParams(dlp);
            dn.setOnClickListener(v -> {
                if (core.getMemoryEngine() != null) core.getMemoryEngine().recordScriptFeedback(e.script, false);
                populateHistoryRows(ctx, container, core.getMemoryEngine().getRecentScriptEntries(5), core, dp);
            });
            btns.addView(dn);
            row.addView(btns);
            container.addView(row);
            if (i + 1 < entries.size()) container.addView(makeDivider(ctx, dp));
        }
    }

    private static String buildEngineSubtitle(DjOrchestrator orch) {
        String persona = DjSettings.getHostPersona().shortLabel();
        String voice = DjPersonalityEngine.getActiveVoice();
        DjSettings.VoiceProvider vp = DjSettings.getVoiceProvider();
        String voiceShort = (vp == DjSettings.VoiceProvider.ANDROID_LOCAL)
                ? t("Android", "Android")
                : voice;
        if (orch != null && orch.hasConfiguredBrain()) {
            LlmProviderConfig cfg = DjSettings.getBrainPrimaryConfig();
            String model = cfg != null && cfg.modelId != null ? cfg.modelId.trim() : "";
            if (model.length() > 18) model = model.substring(0, 17) + "…";
            return persona + " · " + (!model.isEmpty() ? model : t("IA", "AI")) + " · " + voiceShort;
        }
        return persona + " · " + t("Local", "Local") + " · " + voiceShort;
    }

    private static void showCustomPromptDialog(
            Context ctx, DjCore core, Handler main, float dp, Runnable onUpdated
    ) {
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * dp);
        wrap.setPadding(pad, (int) (12 * dp), pad, (int) (4 * dp));

        final EditText input = new EditText(ctx);
        input.setHint(t("Ej: Radio FM noventera, chill nocturno, datos cortos…",
                "e.g. 90s FM radio, late-night chill, quick artist facts…"));
        input.setText(DjSettings.getCustomSessionPrompt());
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(0xFF94A3B8);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        input.setSingleLine(false);
        input.setMaxLines(3);
        styleRounded(input, SURFACE_CONTROL, BORDER_SUBTLE, 12f * dp, dp);
        input.setPadding((int) (12 * dp), (int) (10 * dp), (int) (12 * dp), (int) (10 * dp));
        wrap.addView(input);

        android.widget.HorizontalScrollView chipsScroll = new android.widget.HorizontalScrollView(ctx);
        chipsScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams csLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        csLp.topMargin = (int) (10 * dp);
        chipsScroll.setLayoutParams(csLp);

        LinearLayout chipsRow = new LinearLayout(ctx);
        chipsRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] suggestions = {
                t("Radio FM noventera", "90s FM radio"),
                t("Vibe nocturno íntimo", "Intimate late-night vibe"),
                t("Energía latina arriba", "High-energy party host"),
                t("Datos breves del artista", "Quick artist trivia")
        };
        for (int i = 0; i < suggestions.length; i++) {
            final String sug = suggestions[i];
            TextView chip = makeText(ctx, sug, 11, MINT, true);
            chip.setPadding((int) (10 * dp), (int) (6 * dp), (int) (10 * dp), (int) (6 * dp));
            styleRounded(chip, MINT_SOFT, MINT_BORDER, 999f * dp, dp);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) clp.leftMargin = (int) (6 * dp);
            chip.setLayoutParams(clp);
            chip.setOnClickListener(v -> {
                input.setText(sug);
                input.setSelection(sug.length());
            });
            chipsRow.addView(chip);
        }
        chipsScroll.addView(chipsRow);
        wrap.addView(chipsScroll);

        new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(t("Indicación para el DJ", "DJ request"))
                .setView(wrap)
                .setPositiveButton(t("Aplicar", "Apply"), (d, w) -> {
                    String text = DjSecurity.sanitizeMetadata(input.getText().toString(), 260);
                    DjSettings.setCustomSessionPrompt(text);
                    if (!text.isEmpty() && DjSettings.isAllowQueueAutomation()) {
                        core.startCustomAiSessionAsync(text, (ok, msg) -> main.post(() -> {
                            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
                            onUpdated.run();
                        }));
                    } else {
                        Toast.makeText(ctx, text.isEmpty()
                                ? t("Indicación limpiada", "Request cleared")
                                : t("Indicación aplicada al DJ", "Request applied to DJ"),
                                Toast.LENGTH_SHORT).show();
                        onUpdated.run();
                    }
                })
                .setNeutralButton(t("Limpiar", "Clear"), (d, w) -> {
                    DjSettings.setCustomSessionPrompt("");
                    if (DjSettings.getMusicMode() == DjSettings.MusicMode.CUSTOM_AI_SESSION) {
                        DjSettings.setMusicMode(DjSettings.MusicMode.SMART_MIX);
                    }
                    Toast.makeText(ctx, t("Indicación limpiada", "Request cleared"), Toast.LENGTH_SHORT).show();
                    onUpdated.run();
                })
                .setNegativeButton(t("Cancelar", "Cancel"), null)
                .show();
    }

    private static String formatTime(long ms) {
        if (ms <= 0L) return "0:00";
        long totalSec = ms / 1000L;
        return String.format(Locale.US, "%d:%02d", totalSec / 60L, totalSec % 60L);
    }
}
