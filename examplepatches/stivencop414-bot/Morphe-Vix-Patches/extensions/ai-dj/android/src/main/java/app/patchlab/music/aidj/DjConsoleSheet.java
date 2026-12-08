package app.patchlab.music.aidj;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;

/** Mix selection, live playback controls, and the DJ queue. */
public final class DjConsoleSheet {

    private static final int BG_OBSIDIAN = DjBrandViews.OBSIDIAN_BG;
    private static final int CARD_SURFACE = DjBrandViews.SURFACE_CARD;
    private static final int CARD_ON_AIR = 0xFF0E1D21;
    private static final int CONTROL_SURFACE = DjBrandViews.SURFACE_CONTROL;
    private static final int BORDER_SUBTLE = DjBrandViews.BORDER_DARK;
    private static final int TEXT_PRIMARY = DjBrandViews.TEXT_LIGHT;
    private static final int TEXT_SECONDARY = DjBrandViews.TEXT_SLATE;
    private static final int ACCENT_TURQUOISE = DjBrandViews.TURQUOISE;
    private static final int ACCENT_TURQUOISE_DEEP = DjBrandViews.TURQUOISE_DEEP;
    private static final int TEXT_ON_TURQUOISE = 0xFF041314;
    private static final int ACCENT_PAUSED = DjBrandViews.AMBER_PAUSED;
    private static final int ACCENT_ERROR = 0xFFFF6E6E;

    private static WeakReference<Dialog> activeDialogRef = new WeakReference<>(null);

    private DjConsoleSheet() {}

    public static void show(final Context ctx) {
        if (ctx == null) return;
        final Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> showOnMain(ctx, main));
    }

    private static void showOnMain(final Context ctx, final Handler main) {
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

        // Root OLED dark studio sheet container
        final LinearLayout sheet = new LinearLayout(ctx);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] { 0xFF0F141D, BG_OBSIDIAN }
        );
        float topRad = 24f * dp;
        sheetBg.setCornerRadii(new float[] { topRad, topRad, topRad, topRad, 0f, 0f, 0f, 0f });
        sheetBg.setStroke((int) Math.max(1f, dp), 0xFF1F2B3A);
        sheet.setBackground(sheetBg);

        LinearLayout headerRow = new LinearLayout(ctx);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding((int) (16 * dp), (int) (4 * dp), (int) (12 * dp), (int) (12 * dp));

        final DjBrandViews.DjSignatureLogoView headerLogo = new DjBrandViews.DjSignatureLogoView(ctx);
        int hLogoPx = (int) (34 * dp);
        LinearLayout.LayoutParams hLogoLp = new LinearLayout.LayoutParams(hLogoPx, hLogoPx);
        hLogoLp.rightMargin = (int) (11 * dp);
        headerLogo.setLayoutParams(hLogoLp);
        headerLogo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        headerRow.addView(headerLogo);

        LinearLayout titleCol = new LinearLayout(ctx);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleTv = makeText(ctx, "DJ", 22, TEXT_PRIMARY, true);
        titleCol.addView(titleTv);

        final TextView stateBadge = makeText(ctx, "Inactiva", 11, TEXT_SECONDARY, true);
        stateBadge.setPadding((int) (9 * dp), (int) (3 * dp), (int) (9 * dp), (int) (3 * dp));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.topMargin = (int) (4 * dp);
        stateBadge.setLayoutParams(badgeLp);
        titleCol.addView(stateBadge);
        headerRow.addView(titleCol);

        Button settingsBtn = makeCompactHeaderBtn(ctx, "Ajustes", dp);
        settingsBtn.setContentDescription("Configurar el cerebro y la voz del DJ");
        settingsBtn.setOnClickListener(v -> DjSettingsDialog.showBrainVoice(ctx));
        headerRow.addView(settingsBtn);

        Button closeBtn = makeCompactHeaderBtn(ctx, "×", dp);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        closeBtn.setContentDescription("Cerrar el mezclador");
        LinearLayout.LayoutParams closeLp = (LinearLayout.LayoutParams) closeBtn.getLayoutParams();
        closeLp.setMarginStart((int) (6 * dp));
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        headerRow.addView(closeBtn);

        sheet.addView(headerRow);

        // Subtle studio divider
        View divider = new View(ctx);
        divider.setBackgroundColor(0xFF1B2431);
        divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) Math.max(1f, dp)));
        sheet.addView(divider);

        // Main ScrollView holding all console cards (preserves scroll position across live updates!)
        final ScrollView scroll = new ScrollView(ctx);
        scroll.setFillViewport(true);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        sheet.addView(scroll);

        final LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setFocusableInTouchMode(true);
        body.setPadding((int) (14 * dp), (int) (12 * dp), (int) (14 * dp), (int) (22 * dp));
        scroll.addView(body);

        LinearLayout mixCard = makeCard(ctx, CARD_SURFACE, BORDER_SUBTLE, dp);
        mixCard.addView(makeText(ctx, "Tu mezcla", 17, TEXT_PRIMARY, true));
        DjSettings.MusicMode[] quickModes = {
                DjSettings.MusicMode.SMART_MIX, DjSettings.MusicMode.DISCOVERY,
                DjSettings.MusicMode.MY_FAVORITES, DjSettings.MusicMode.MOOD_SESSION,
                DjSettings.MusicMode.CUSTOM_AI_SESSION
        };
        String[] quickLabels = {"Para ti", "Descubrir", "Favoritas", "Por ambiente", "Personalizada"};
        Map<DjSettings.MusicMode, Button> quickButtons = new EnumMap<>(DjSettings.MusicMode.class);
        Button moreModesBtn = makeOutlinedBtn(ctx, "Más modos ▾", BORDER_SUBTLE, TEXT_PRIMARY, dp, 48);
        for (int i = 0; i < quickModes.length; i += 2) {
            LinearLayout row = new LinearLayout(ctx);
            for (int j = i; j < Math.min(i + 2, quickModes.length); j++) {
                Button button = makeSolidBtn(ctx, quickLabels[j], CONTROL_SURFACE, TEXT_PRIMARY, dp, 48);
                quickButtons.put(quickModes[j], button);
                addWeighted(row, button, dp);
            }
            if (i == quickModes.length - 1) addWeighted(row, moreModesBtn, dp);
            mixCard.addView(row);
        }

        Button moodBtn = makeOutlinedBtn(ctx, "", BORDER_SUBTLE, TEXT_PRIMARY, dp, 48);
        mixCard.addView(moodBtn);

        EditText promptInput = makeInput(ctx, "Describe tu mezcla. Ej.: indie suave en español", dp);
        promptInput.setContentDescription("Descripción de la mezcla personalizada");
        promptInput.setText(DjSettings.getCustomSessionPrompt());
        mixCard.addView(promptInput);
        Button updateMixBtn = makeSolidBtn(ctx, "Actualizar mezcla", CONTROL_SURFACE, TEXT_PRIMARY, dp, 48);
        mixCard.addView(updateMixBtn);
        body.addView(mixCard);

        // Playback controls stay visible while browsing the queue or settings.
        LinearLayout transport = new LinearLayout(ctx);
        transport.setOrientation(LinearLayout.VERTICAL);
        transport.setPadding((int) (14 * dp), (int) (6 * dp), (int) (14 * dp), (int) (12 * dp));
        transport.setBackgroundColor(0xFF101720);

        TextView inlineFeedbackTv = makeText(ctx, "", 13, ACCENT_TURQUOISE, false);
        inlineFeedbackTv.setMaxLines(2);
        inlineFeedbackTv.setEllipsize(TextUtils.TruncateAt.END);
        inlineFeedbackTv.setVisibility(View.GONE);
        inlineFeedbackTv.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        transport.addView(inlineFeedbackTv);

        LinearLayout playbackRow = new LinearLayout(ctx);
        Button primaryBtn = makeGradientPrimaryBtn(ctx, "Iniciar mezcla", dp, 48);
        LinearLayout.LayoutParams primaryLp =
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f);
        primaryLp.setMargins((int) (3 * dp), (int) (3 * dp), (int) (3 * dp), (int) (3 * dp));
        playbackRow.addView(primaryBtn, primaryLp);
        Button nextBtn = makeSolidBtn(ctx, "Siguiente", CONTROL_SURFACE, TEXT_PRIMARY, dp, 48);
        addWeighted(playbackRow, nextBtn, dp);
        transport.addView(playbackRow);

        LinearLayout sessionRow = new LinearLayout(ctx);
        Button speakNowBtn = makeOutlinedBtn(ctx, "Hablar ahora", BORDER_SUBTLE, TEXT_PRIMARY, dp, 48);
        Button endSessionBtn = makeOutlinedBtn(ctx, "Terminar mezcla", BORDER_SUBTLE, TEXT_SECONDARY, dp, 48);
        addWeighted(sessionRow, speakNowBtn, dp);
        addWeighted(sessionRow, endSessionBtn, dp);
        transport.addView(sessionRow);
        sheet.addView(transport);

        // Error Banner (hidden unless real error occurred)
        final LinearLayout errorCard = makeCard(ctx, 0xFF241316, ACCENT_ERROR, dp);
        errorCard.setVisibility(View.GONE);
        final TextView errorText = makeText(ctx, "", 13, 0xFFFFCDD2, false);
        errorCard.addView(errorText);
        body.addView(errorCard);

        // 2. "SONANDO AHORA" CARD (transforms into glowing DJ ON-AIR card + DJ artwork while DJ speaks!)
        final LinearLayout nowCard = makeCard(ctx, CARD_SURFACE, BORDER_SUBTLE, dp);

        LinearLayout nowTopRow = new LinearLayout(ctx);
        nowTopRow.setOrientation(LinearLayout.HORIZONTAL);
        nowTopRow.setGravity(Gravity.CENTER_VERTICAL);
        final TextView nowKickerTv = makeKicker(ctx, "SONANDO AHORA", ACCENT_TURQUOISE);
        nowKickerTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        nowTopRow.addView(nowKickerTv);

        nowCard.addView(nowTopRow);

        LinearLayout nowRow = new LinearLayout(ctx);
        nowRow.setOrientation(LinearLayout.HORIZONTAL);
        nowRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams nowRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nowRowLp.topMargin = (int) (10 * dp);
        nowRow.setLayoutParams(nowRowLp);

        int artSize = (int) (64 * dp);
        FrameLayout artBox = new FrameLayout(ctx);
        LinearLayout.LayoutParams artBoxLp = new LinearLayout.LayoutParams(artSize, artSize);
        artBoxLp.rightMargin = (int) (13 * dp);
        artBox.setLayoutParams(artBoxLp);

        // Dynamic DJ On-Air artwork / obsidian vinyl placeholder
        final DjBrandViews.DjOnAirArtworkView djArtView = new DjBrandViews.DjOnAirArtworkView(ctx);
        djArtView.setLayoutParams(new FrameLayout.LayoutParams(artSize, artSize));
        artBox.addView(djArtView);

        final ImageView artImage = new ImageView(ctx);
        artImage.setLayoutParams(new FrameLayout.LayoutParams(artSize, artSize));
        artImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable artClipBg = new GradientDrawable();
        artClipBg.setColor(0xFF161D28);
        artClipBg.setCornerRadius(12f * dp);
        artImage.setBackground(artClipBg);
        artImage.setClipToOutline(true);
        artImage.setVisibility(View.GONE);
        artImage.setContentDescription("Carátula de la canción actual");
        artBox.addView(artImage);
        nowRow.addView(artBox);

        LinearLayout nowMeta = new LinearLayout(ctx);
        nowMeta.setOrientation(LinearLayout.VERTICAL);
        nowMeta.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView nowTitleTv = makeText(ctx, "Sin canción en reproducción", 16, TEXT_PRIMARY, true);
        nowTitleTv.setMaxLines(2);
        nowTitleTv.setEllipsize(TextUtils.TruncateAt.END);
        nowMeta.addView(nowTitleTv);

        final TextView nowArtistTv = makeText(ctx, "Inicia una mezcla o reproduce una canción", 13, TEXT_SECONDARY, false);
        nowArtistTv.setMaxLines(1);
        nowArtistTv.setEllipsize(TextUtils.TruncateAt.END);
        nowMeta.addView(nowArtistTv);
        nowRow.addView(nowMeta);
        nowCard.addView(nowRow);

        // Live DJ Speaking Script Bubble (visible ONLY while DJ is speaking!)
        final TextView djScriptQuoteTv = makeText(ctx, "", 12, 0xFFD9FFF5, false);
        djScriptQuoteTv.setPadding((int) (10 * dp), (int) (8 * dp), (int) (10 * dp), (int) (8 * dp));
        GradientDrawable quoteBg = new GradientDrawable();
        quoteBg.setColor(0x221DE9B6);
        quoteBg.setCornerRadius(10f * dp);
        quoteBg.setStroke((int) Math.max(1f, dp), 0x661DE9B6);
        djScriptQuoteTv.setBackground(quoteBg);
        LinearLayout.LayoutParams qLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qLp.topMargin = (int) (10 * dp);
        djScriptQuoteTv.setLayoutParams(qLp);
        djScriptQuoteTv.setVisibility(View.GONE);
        nowCard.addView(djScriptQuoteTv);

        // Real progress bar + time labels
        final ProgressBar progressBar = new ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(1000);
        progressBar.setProgress(0);
        progressBar.getProgressDrawable().setColorFilter(ACCENT_TURQUOISE, android.graphics.PorterDuff.Mode.SRC_IN);
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (6 * dp));
        pbLp.topMargin = (int) (11 * dp);
        progressBar.setLayoutParams(pbLp);
        nowCard.addView(progressBar);

        LinearLayout timeRow = new LinearLayout(ctx);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams timeRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        timeRowLp.topMargin = (int) (4 * dp);
        timeRow.setLayoutParams(timeRowLp);
        final TextView posTimeTv = makeText(ctx, "0:00", 11, TEXT_SECONDARY, false);
        posTimeTv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView durTimeTv = makeText(ctx, "--:--", 11, TEXT_SECONDARY, false);
        timeRow.addView(posTimeTv);
        timeRow.addView(durTimeTv);
        nowCard.addView(timeRow);
        LinearLayout nextCard = new LinearLayout(ctx);
        nextCard.setOrientation(LinearLayout.VERTICAL);
        nextCard.setPadding(0, (int) (12 * dp), 0, 0);
        nowCard.addView(nextCard);
        body.addView(nowCard);
        LinearLayout nextHeaderRow = new LinearLayout(ctx);
        nextHeaderRow.setOrientation(LinearLayout.HORIZONTAL);
        nextHeaderRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView nextKicker = makeKicker(ctx, "A CONTINUACIÓN", TEXT_SECONDARY);
        nextKicker.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        nextHeaderRow.addView(nextKicker);

        final TextView nextSourceBadge = makeText(ctx, "", 11, ACCENT_TURQUOISE, true);
        nextSourceBadge.setPadding((int) (8 * dp), (int) (3 * dp), (int) (8 * dp), (int) (3 * dp));
        nextSourceBadge.setVisibility(View.GONE);
        nextHeaderRow.addView(nextSourceBadge);
        nextCard.addView(nextHeaderRow);

        final TextView nextTitleTv = makeText(ctx, "Sin siguiente canción todavía", 15, TEXT_PRIMARY, true);
        nextTitleTv.setMaxLines(2);
        nextTitleTv.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams ntLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ntLp.topMargin = (int) (6 * dp);
        nextTitleTv.setLayoutParams(ntLp);
        nextCard.addView(nextTitleTv);

        final TextView nextArtistTv = makeText(ctx, "", 13, TEXT_SECONDARY, false);
        nextArtistTv.setMaxLines(1);
        nextArtistTv.setEllipsize(TextUtils.TruncateAt.END);
        nextCard.addView(nextArtistTv);

        // Pre-transition voice ready chip (shows when DJ intro was prefetched early!)
        final TextView prefetchReadyTv = makeText(ctx, "", 11, ACCENT_TURQUOISE, true);
        prefetchReadyTv.setPadding((int) (8 * dp), (int) (4 * dp), (int) (8 * dp), (int) (4 * dp));
        GradientDrawable pfBg = new GradientDrawable();
        pfBg.setColor(0x1E1DE9B6);
        pfBg.setCornerRadius(8f * dp);
        prefetchReadyTv.setBackground(pfBg);
        LinearLayout.LayoutParams pfLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pfLp.topMargin = (int) (7 * dp);
        prefetchReadyTv.setLayoutParams(pfLp);
        prefetchReadyTv.setVisibility(View.GONE);
        nextCard.addView(prefetchReadyTv);

        // Audio Mixing Sliders Card
        LinearLayout slidersCard = makeCard(ctx, CARD_SURFACE, BORDER_SUBTLE, dp);

        final boolean[] draggingVoice = new boolean[] { false };
        final boolean[] draggingDuck = new boolean[] { false };

        final TextView voiceVolLabel = makeText(ctx,
                "Volumen de la voz · " + DjSettings.getDjVoicePercent() + "%", 13, TEXT_PRIMARY, true);
        slidersCard.addView(voiceVolLabel);

        final SeekBar voiceSeek = new SeekBar(ctx);
        voiceSeek.setMax(80); // 20%..100%
        voiceSeek.setProgress(Math.max(0, DjSettings.getDjVoicePercent() - 20));
        voiceSeek.getProgressDrawable().setColorFilter(ACCENT_TURQUOISE, android.graphics.PorterDuff.Mode.SRC_IN);
        voiceSeek.getThumb().setColorFilter(ACCENT_TURQUOISE, android.graphics.PorterDuff.Mode.SRC_IN);
        voiceSeek.setContentDescription("Volumen de la voz del DJ");
        voiceSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar s) { draggingVoice[0] = true; }
            @Override public void onStopTrackingTouch(SeekBar s) { draggingVoice[0] = false; }
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int pct = 20 + p;
                voiceVolLabel.setText("Volumen de la voz · " + pct + "%");
                if (fromUser) DjSettings.setDjVoicePercent(pct);
            }
        });
        slidersCard.addView(voiceSeek);

        final TextView musicDuckLabel = makeText(ctx,
                "Volumen de la música mientras habla el DJ · " + DjSettings.getMusicDuckPercent() + "%",
                13, TEXT_PRIMARY, true);
        LinearLayout.LayoutParams mdlLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mdlLp.topMargin = (int) (10 * dp);
        musicDuckLabel.setLayoutParams(mdlLp);
        slidersCard.addView(musicDuckLabel);

        final SeekBar duckSeek = new SeekBar(ctx);
        duckSeek.setMax(60); // 10%..70%
        duckSeek.setProgress(Math.max(0, DjSettings.getMusicDuckPercent() - 10));
        duckSeek.getProgressDrawable().setColorFilter(ACCENT_TURQUOISE, android.graphics.PorterDuff.Mode.SRC_IN);
        duckSeek.getThumb().setColorFilter(ACCENT_TURQUOISE, android.graphics.PorterDuff.Mode.SRC_IN);
        duckSeek.setContentDescription("Volumen de la música mientras habla el DJ");
        duckSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar s) { draggingDuck[0] = true; }
            @Override public void onStopTrackingTouch(SeekBar s) { draggingDuck[0] = false; }
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int pct = 10 + p;
                musicDuckLabel.setText("Volumen de la música mientras habla el DJ · " + pct + "%");
                if (fromUser) DjSettings.setMusicDuckPercent(pct);
            }
        });
        slidersCard.addView(duckSeek);

        // 6. "CANCIONES DE LA SESIÓN" SECTION (in-place live list)
        LinearLayout queueCard = makeCard(ctx, CARD_SURFACE, BORDER_SUBTLE, dp);
        LinearLayout qHead = new LinearLayout(ctx);
        qHead.setOrientation(LinearLayout.HORIZONTAL);
        qHead.setGravity(Gravity.CENTER_VERTICAL);
        TextView qTitle = makeText(ctx, "Cola del DJ", 15, TEXT_PRIMARY, true);
        qTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        qHead.addView(qTitle);
        final TextView qCountTv = makeText(ctx, "0 pistas", 12, TEXT_SECONDARY, false);
        qHead.addView(qCountTv);
        queueCard.addView(qHead);

        final LinearLayout trackListContainer = new LinearLayout(ctx);
        trackListContainer.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlcLp.topMargin = (int) (8 * dp);
        trackListContainer.setLayoutParams(tlcLp);
        queueCard.addView(trackListContainer);
        boolean[] showHistory = {false};
        Button historyBtn = makeOutlinedBtn(ctx, "Historial", BORDER_SUBTLE, TEXT_PRIMARY, dp, 48);
        body.addView(queueCard);

        Button soundToggle = makeOutlinedBtn(ctx, "Volúmenes de la mezcla ▾", BORDER_SUBTLE, TEXT_PRIMARY, dp, 48);
        slidersCard.setVisibility(View.GONE);
        soundToggle.setOnClickListener(v -> {
            boolean open = slidersCard.getVisibility() != View.VISIBLE;
            slidersCard.setVisibility(open ? View.VISIBLE : View.GONE);
            soundToggle.setText(open ? "Volúmenes de la mezcla ▴" : "Volúmenes de la mezcla ▾");
        });
        body.addView(soundToggle);
        body.addView(slidersCard);

        // 7. COLLAPSIBLE SECONDARY SECTION (Advanced options, Custom AI Session, 13 feedback controls, Diagnostics)
        final boolean[] advancedOpen = new boolean[] { false };
        final Button advancedToggleBtn = makeOutlinedBtn(
                ctx, "Comentarios y diagnóstico  ▾", BORDER_SUBTLE, TEXT_SECONDARY, dp, 48);
        body.addView(advancedToggleBtn);

        final LinearLayout advancedContainer = makeCard(ctx, CARD_SURFACE, BORDER_SUBTLE, dp);
        advancedContainer.setVisibility(View.GONE);

        TextView fbHeader = makeKicker(ctx, "COMENTARIOS PARA EL DJ", TEXT_SECONDARY);
        fbHeader.setPadding(0, (int) (12 * dp), 0, (int) (6 * dp));
        advancedContainer.addView(fbHeader);

        FeedbackLearningEngine.Action[] actions = FeedbackLearningEngine.Action.values();
        for (int i = 0; i < actions.length; i += 2) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            final FeedbackLearningEngine.Action a1 = actions[i];
            Button b1 = makeSolidBtn(ctx, a1.labelEs, CONTROL_SURFACE, TEXT_PRIMARY, dp, 42);
            b1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            b1.setOnClickListener(v -> handleFeedbackAction(ctx, core, a1, inlineFeedbackTv));
            addWeighted(row, b1, dp);

            if (i + 1 < actions.length) {
                final FeedbackLearningEngine.Action a2 = actions[i + 1];
                Button b2 = makeSolidBtn(ctx, a2.labelEs, CONTROL_SURFACE, TEXT_PRIMARY, dp, 42);
                b2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                b2.setOnClickListener(v -> handleFeedbackAction(ctx, core, a2, inlineFeedbackTv));
                addWeighted(row, b2, dp);
            }
            advancedContainer.addView(row);
        }

        TextView diagHeader = makeKicker(ctx, "DIAGNÓSTICO EN VIVO", TEXT_SECONDARY);
        diagHeader.setPadding(0, (int) (12 * dp), 0, (int) (4 * dp));
        advancedContainer.addView(diagHeader);

        final TextView diagSummaryTv = makeText(ctx, "", 11, TEXT_SECONDARY, false);
        advancedContainer.addView(diagSummaryTv);

        final TextView diagEventsTv = makeText(ctx, "", 11, 0xFF708094, false);
        diagEventsTv.setPadding(0, (int) (6 * dp), 0, 0);
        advancedContainer.addView(diagEventsTv);

        body.addView(advancedContainer);

        advancedToggleBtn.setOnClickListener(v -> {
            advancedOpen[0] = !advancedOpen[0];
            advancedContainer.setVisibility(advancedOpen[0] ? View.VISIBLE : View.GONE);
            advancedToggleBtn.setText(advancedOpen[0]
                    ? "Comentarios y diagnóstico ▴"
                    : "Comentarios y diagnóstico ▾");
            if (advancedOpen[0]) {
                diagSummaryTv.setText(DjDiagnostics.buildSummary(
                        core.getStateMachine(), core.getAudioMixer(), core.getCacheManager(),
                        core.getQueueController(), core.getProfileEngine(), core.getMemoryEngine()));
                diagEventsTv.setText(DjDiagnostics.getRecentEventsText(8));
            }
        });

        // ---- Live State Renderer (in-place, scroll-preserving, drag-safe) ----
        final String[] lastQueueSignature = new String[] { "" };
        final Bitmap[] lastArtworkRef = new Bitmap[] { null };
        final boolean[] lastSpeakingVisual = new boolean[] { false };

        final Runnable applyLiveUi = new Runnable() {
            @Override
            public void run() {
                if (!dialog.isShowing()) return;
                DjOrchestrator.SessionSnapshot snap = orch != null ? orch.getSessionSnapshot() : null;
                DjContextEngine.ContextSnapshot ctxSnap = snap != null ? snap.context : core.getContextEngine().snapshot();
                DjOrchestrator.SessionStatus status = snap != null ? snap.status : DjOrchestrator.SessionStatus.INACTIVE;
                boolean isSpeaking = status == DjOrchestrator.SessionStatus.SPEAKING
                        || core.getStateMachine().isSpeakingOrDucking();
                boolean isTransitioning = snap != null && snap.transitioning;

                // 1. Header logo pulse & real status badge
                headerLogo.setAccentColor(status == DjOrchestrator.SessionStatus.PAUSED
                        ? ACCENT_PAUSED
                        : (status == DjOrchestrator.SessionStatus.ERROR ? ACCENT_ERROR : ACCENT_TURQUOISE));
                headerLogo.setLivePulse(isSpeaking || isTransitioning);

                stateBadge.setText(status.labelEs);
                GradientDrawable badgeBg = new GradientDrawable();
                badgeBg.setCornerRadius(10f * dp);
                if (status == DjOrchestrator.SessionStatus.LIVE
                        || status == DjOrchestrator.SessionStatus.SPEAKING
                        || status == DjOrchestrator.SessionStatus.PREPARING) {
                    badgeBg.setColor(0x241DE9B6);
                    badgeBg.setStroke((int) Math.max(1f, dp), ACCENT_TURQUOISE);
                    stateBadge.setTextColor(ACCENT_TURQUOISE);
                } else if (status == DjOrchestrator.SessionStatus.PAUSED) {
                    badgeBg.setColor(0x24FFB74D);
                    badgeBg.setStroke((int) Math.max(1f, dp), ACCENT_PAUSED);
                    stateBadge.setTextColor(ACCENT_PAUSED);
                } else if (status == DjOrchestrator.SessionStatus.ERROR) {
                    badgeBg.setColor(0x24FF6E6E);
                    badgeBg.setStroke((int) Math.max(1f, dp), ACCENT_ERROR);
                    stateBadge.setTextColor(ACCENT_ERROR);
                } else {
                    badgeBg.setColor(0xFF18202B);
                    badgeBg.setStroke((int) Math.max(1f, dp), BORDER_SUBTLE);
                    stateBadge.setTextColor(TEXT_SECONDARY);
                }
                stateBadge.setBackground(badgeBg);

                // 2. Error banner
                String errMsg = snap != null ? snap.errorMessage : "";
                if (!errMsg.isEmpty()) {
                    errorCard.setVisibility(View.VISIBLE);
                    errorText.setText(errMsg);
                } else {
                    errorCard.setVisibility(View.GONE);
                }

                // 3. "Sonando ahora" + dynamic DJ ON-AIR artwork when DJ speaks!
                if (isSpeaking != lastSpeakingVisual[0]) {
                    lastSpeakingVisual[0] = isSpeaking;
                    styleCardDrawable(nowCard, isSpeaking ? CARD_ON_AIR : CARD_SURFACE,
                            isSpeaking ? ACCENT_TURQUOISE : BORDER_SUBTLE, dp);
                }
                if (isSpeaking) {
                    nowKickerTv.setText("DJ HABLANDO");
                    djArtView.setOnAirMode(true);
                    djArtView.setVisibility(View.VISIBLE);
                    artImage.setVisibility(View.GONE);
                    String scriptLine = snap != null ? snap.activeSpeechScript : "";
                    if (!scriptLine.isEmpty()) {
                        djScriptQuoteTv.setText("«" + scriptLine + "»");
                        djScriptQuoteTv.setVisibility(View.VISIBLE);
                    } else {
                        djScriptQuoteTv.setVisibility(View.GONE);
                    }
                } else {
                    nowKickerTv.setText("SONANDO AHORA");
                    djArtView.setOnAirMode(false);
                    djScriptQuoteTv.setVisibility(View.GONE);
                    Bitmap art = ctxSnap != null ? ctxSnap.artwork : null;
                    if (art != lastArtworkRef[0]) {
                        lastArtworkRef[0] = art;
                        if (art != null && !art.isRecycled()) {
                            artImage.setImageBitmap(art);
                        }
                    }
                    if (art != null && !art.isRecycled()) {
                        artImage.setVisibility(View.VISIBLE);
                        djArtView.setVisibility(View.GONE);
                    } else {
                        artImage.setVisibility(View.GONE);
                        djArtView.setVisibility(View.VISIBLE);
                    }
                }

                DjContextEngine.TrackInfo cur = ctxSnap != null ? ctxSnap.current : null;
                if (cur != null && cur.isValid()) {
                    nowTitleTv.setText(cur.title);
                    nowArtistTv.setText(!cur.artist.isEmpty() ? cur.artist : "Artista desconocido");
                    long dur = cur.durationMs;
                    long pos = core.getContextEngine().getEstimatedPositionMs();
                    posTimeTv.setText(formatTime(pos));
                    if (dur > 0L) {
                        durTimeTv.setText(formatTime(dur));
                        int prog = (int) Math.max(0L, Math.min(1000L, (pos * 1000L) / dur));
                        progressBar.setProgress(prog);
                    } else {
                        durTimeTv.setText("--:--");
                        progressBar.setProgress(0);
                    }
                } else {
                    nowTitleTv.setText("Sin canción en reproducción");
                    nowArtistTv.setText("Inicia una mezcla o reproduce una canción");
                    posTimeTv.setText("0:00");
                    durTimeTv.setText("--:--");
                    progressBar.setProgress(0);
                }

                // 4. "A continuación" + Pre-transition intro readiness badge
                boolean preparing = snap != null && (snap.preparingNextBlock || status == DjOrchestrator.SessionStatus.PREPARING);
                DjContextEngine.TrackInfo playerNext = ctxSnap != null ? ctxSnap.next : null;
                PlaybackQueueController.SessionTrack djNext = snap != null ? snap.djNextTrack : null;

                if (snap != null && snap.nextConfirmedByPlayer && playerNext != null && playerNext.isValid()) {
                    nextTitleTv.setText(playerNext.title);
                    nextArtistTv.setText(!playerNext.artist.isEmpty() ? playerNext.artist : "YouTube Music");
                    stylePillBadge(nextSourceBadge, "En el reproductor", 0x241DE9B6, ACCENT_TURQUOISE, dp);
                } else if (djNext != null && !djNext.title.isEmpty()) {
                    nextTitleTv.setText(djNext.title);
                    nextArtistTv.setText(!djNext.artist.isEmpty() ? djNext.artist : "YouTube Music");
                    stylePillBadge(nextSourceBadge, "Cola del DJ", 0xFF1D2634, ACCENT_TURQUOISE, dp);
                } else if (preparing) {
                    nextTitleTv.setText("Buscando la siguiente canción…");
                    nextArtistTv.setText("Verificando pistas reales para la mezcla");
                    nextSourceBadge.setVisibility(View.GONE);
                } else if (playerNext != null && playerNext.isValid()) {
                    nextTitleTv.setText(playerNext.title);
                    nextArtistTv.setText(!playerNext.artist.isEmpty() ? playerNext.artist : "YouTube Music");
                    stylePillBadge(nextSourceBadge, "En el reproductor", 0x241DE9B6, ACCENT_TURQUOISE, dp);
                }
                boolean hasNext = preparing || djNext != null || (playerNext != null && playerNext.isValid());
                nextCard.setVisibility(hasNext ? View.VISIBLE : View.GONE);

                String pfTitle = snap != null ? snap.prefetchedNextTitle : "";
                if (!pfTitle.isEmpty() && !isSpeaking) {
                    prefetchReadyTv.setText("Locución preparada para esta canción");
                    prefetchReadyTv.setVisibility(View.VISIBLE);
                } else {
                    prefetchReadyTv.setVisibility(View.GONE);
                }

                boolean starting = status == DjOrchestrator.SessionStatus.PREPARING;
                boolean active = snap != null && snap.sessionActive;
                boolean paused = status == DjOrchestrator.SessionStatus.PAUSED;
                if (starting) {
                    styleSolidBtn(primaryBtn, "Preparando…", 0xFF133330, ACCENT_TURQUOISE, dp);
                } else {
                    String label = paused ? "Reanudar" : active ? "Pausar"
                            : status == DjOrchestrator.SessionStatus.ERROR ? "Reintentar" : "Iniciar mezcla";
                    styleGradientPrimaryBtn(primaryBtn, label, dp);
                }
                primaryBtn.setEnabled(!starting);
                endSessionBtn.setVisibility(starting || active ? View.VISIBLE : View.GONE);
                setActionEnabled(nextBtn, !starting && !isTransitioning && (active || (cur != null && cur.isValid())));
                setActionEnabled(speakNowBtn, !starting && !paused && !isSpeaking);

                DjSettings.MusicMode mode = DjSettings.getMusicMode();
                for (Map.Entry<DjSettings.MusicMode, Button> entry : quickButtons.entrySet()) {
                    styleMixChoice(entry.getValue(), mode == entry.getKey(), !starting, dp);
                }
                boolean moreSelected = !quickButtons.containsKey(mode);
                moreModesBtn.setText(moreSelected ? mode.labelEs + " ▾" : "Más modos ▾");
                styleMixChoice(moreModesBtn, moreSelected, !starting, dp);

                boolean custom = mode == DjSettings.MusicMode.CUSTOM_AI_SESSION;
                promptInput.setVisibility(custom ? View.VISIBLE : View.GONE);
                updateMixBtn.setVisibility(active && custom ? View.VISIBLE : View.GONE);
                setActionEnabled(updateMixBtn, !preparing);

                moodBtn.setVisibility(mode == DjSettings.MusicMode.MOOD_SESSION ? View.VISIBLE : View.GONE);
                moodBtn.setText(DjSettings.getSessionMood().labelEs + " ▾");
                setActionEnabled(moodBtn, !starting);

                // 6. Sync sliders ONLY when user is not dragging them
                if (!draggingVoice[0]) {
                    int vp = DjSettings.getDjVoicePercent();
                    voiceVolLabel.setText("Volumen de la voz · " + vp + "%");
                    if (voiceSeek.getProgress() != Math.max(0, vp - 20)) {
                        voiceSeek.setProgress(Math.max(0, vp - 20));
                    }
                }
                if (!draggingDuck[0]) {
                    int dpct = DjSettings.getMusicDuckPercent();
                    musicDuckLabel.setText("Volumen de la música mientras habla el DJ · " + dpct + "%");
                    if (duckSeek.getProgress() != Math.max(0, dpct - 10)) {
                        duckSeek.setProgress(Math.max(0, dpct - 10));
                    }
                }

                // 7. "Canciones de la sesión" in-place update
                List<PlaybackQueueController.SessionTrack> list = snap != null ? snap.sessionTracks : null;
                String sig = buildTrackListSignature(list, preparing, showHistory[0]);
                if (!sig.equals(lastQueueSignature[0])) {
                    lastQueueSignature[0] = sig;
                    renderSessionTrackListInPlace(ctx, trackListContainer, qCountTv, historyBtn,
                            list, preparing, showHistory[0], dp);
                }

                // 8. Refresh Diagnostics if expanded
                if (advancedOpen[0]) {
                    diagSummaryTv.setText(DjDiagnostics.buildSummary(
                            core.getStateMachine(), core.getAudioMixer(), core.getCacheManager(),
                            core.getQueueController(), core.getProfileEngine(), core.getMemoryEngine()));
                    diagEventsTv.setText(DjDiagnostics.getRecentEventsText(8));
                }
            }
        };

        historyBtn.setOnClickListener(v -> {
            showHistory[0] = !showHistory[0];
            applyLiveUi.run();
        });

        java.util.function.Consumer<DjSettings.MusicMode> chooseMix = mode -> {
            if (DjSettings.getMusicMode() == mode) return;
            DjSettings.setMusicMode(mode);
            if (orch != null && mode != DjSettings.MusicMode.CUSTOM_AI_SESSION) {
                orch.requestReplanAsync("mix_mode_changed");
            }
            applyLiveUi.run();
        };
        quickButtons.forEach((mode, button) -> button.setOnClickListener(v -> chooseMix.accept(mode)));

        DjSettings.MusicMode[] moreModes = {
                DjSettings.MusicMode.THROWBACK, DjSettings.MusicMode.SURPRISE_ME, DjSettings.MusicMode.FLOW_MIX
        };
        String[] moreLabels = new String[moreModes.length];
        for (int i = 0; i < moreModes.length; i++) moreLabels[i] = moreModes[i].labelEs;
        moreModesBtn.setOnClickListener(v -> new AlertDialog.Builder(ctx)
                .setTitle("Más mezclas")
                .setItems(moreLabels, (picker, which) -> chooseMix.accept(moreModes[which]))
                .setNegativeButton("Cancelar", null)
                .show());

        DjSettings.Mood[] moods = DjSettings.Mood.values();
        String[] moodLabels = new String[moods.length];
        for (int i = 0; i < moods.length; i++) moodLabels[i] = moods[i].labelEs;
        moodBtn.setOnClickListener(v -> new AlertDialog.Builder(ctx)
                .setTitle("Ambiente de la mezcla")
                .setSingleChoiceItems(moodLabels, DjSettings.getSessionMood().ordinal(), (picker, which) -> {
                    picker.dismiss();
                    if (DjSettings.getSessionMood() == moods[which]) return;
                    DjSettings.setSessionMood(moods[which]);
                    if (orch != null) orch.requestReplanAsync("mood_changed");
                    applyLiveUi.run();
                })
                .setNegativeButton("Cancelar", null)
                .show());

        DjCore.TextCallback mixResult = (ok, msg) -> main.post(() -> {
            showInlineStatus(inlineFeedbackTv, msg);
            applyLiveUi.run();
        });
        Runnable startMix = () -> {
            if (DjSettings.getMusicMode() == DjSettings.MusicMode.CUSTOM_AI_SESSION) {
                core.startCustomAiSessionAsync(promptInput.getText().toString(), mixResult);
            } else {
                core.startDjSessionAsync(mixResult);
            }
        };
        updateMixBtn.setOnClickListener(v -> core.startCustomAiSessionAsync(promptInput.getText().toString(), mixResult));

        // Button Handlers
        primaryBtn.setOnClickListener(v -> {
            if (orch != null && orch.isSessionPaused()) {
                core.resumeDjSession();
            } else if (orch != null && orch.isSessionActive()) {
                core.pauseDjSession();
            } else {
                showInlineStatus(inlineFeedbackTv, "Preparando mezcla…");
                startMix.run();
            }
        });

        endSessionBtn.setOnClickListener(v -> {
            core.endDjSession();
            showInlineStatus(inlineFeedbackTv, "Sesión DJ terminada");
        });

        speakNowBtn.setOnClickListener(v -> {
            showInlineStatus(inlineFeedbackTv, "Solicitando intervención del DJ…");
            core.triggerDjNowAsync((ok, msg) -> main.post(() -> {
                showInlineStatus(inlineFeedbackTv, msg);
                applyLiveUi.run();
            }));
        });

        nextBtn.setOnClickListener(v -> {
            String msg = core.playNextPlannedTrack();
            showInlineStatus(inlineFeedbackTv, msg);
            applyLiveUi.run();
        });

        final DjOrchestrator.SessionListener sessionListener = snapshot -> main.post(applyLiveUi);
        if (orch != null) {
            orch.addSessionListener(sessionListener);
        }

        final Runnable progressTicker = new Runnable() {
            @Override
            public void run() {
                if (!dialog.isShowing()) return;
                applyLiveUi.run();
                main.postDelayed(this, 1000L);
            }
        };

        dialog.setOnDismissListener(d -> {
            main.removeCallbacks(progressTicker);
            if (orch != null) {
                orch.removeSessionListener(sessionListener);
            }
            activeDialogRef = new WeakReference<>(null);
        });

        dialog.setContentView(sheet);
        body.requestFocus();
        activeDialogRef = new WeakReference<>(dialog);
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, (int) (dm.heightPixels * 0.92f));
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
            w.setGravity(Gravity.BOTTOM);
        }

        applyLiveUi.run();
        main.postDelayed(progressTicker, 1000L);
    }

    private static String buildTrackListSignature(
            List<PlaybackQueueController.SessionTrack> list, boolean preparing, boolean showHistory) {
        StringBuilder sb = new StringBuilder();
        sb.append(preparing).append(':').append(showHistory).append(':');
        if (list != null) {
            for (PlaybackQueueController.SessionTrack t : list) {
                sb.append(t.uid).append(':').append(t.status.ordinal()).append(':').append(t.title).append(';');
            }
        }
        return sb.toString();
    }

    private static void renderSessionTrackListInPlace(
            Context ctx,
            LinearLayout container,
            TextView countTv,
            Button historyBtn,
            List<PlaybackQueueController.SessionTrack> tracks,
            boolean preparing,
            boolean showHistory,
            float dp
    ) {
        container.removeAllViews();
        List<PlaybackQueueController.SessionTrack> upcoming = new ArrayList<>();
        List<PlaybackQueueController.SessionTrack> history = new ArrayList<>();
        if (tracks != null) {
            for (PlaybackQueueController.SessionTrack track : tracks) {
                switch (track.status) {
                    case UP_NEXT:
                    case PENDING_CONFIRMATION:
                        upcoming.add(track);
                        break;
                    case PLAYED:
                    case FAILED:
                        history.add(track);
                        break;
                    default:
                        break;
                }
            }
        }
        int count = upcoming.size();
        countTv.setText(count == 1 ? "1 en cola" : count + " en cola");
        historyBtn.setText(showHistory ? "Ocultar historial" : "Historial (" + history.size() + ")");

        if (upcoming.isEmpty()) {
            String message = preparing ? "Buscando canciones para la mezcla…" : "No hay canciones pendientes.";
            container.addView(makeText(ctx, message, 13, TEXT_SECONDARY, false));
        }
        for (int i = 0; i < upcoming.size(); i++) {
            addTrackRow(ctx, container, upcoming.get(i), i + 1, dp);
        }
        if (!history.isEmpty()) container.addView(historyBtn);
        if (showHistory && !history.isEmpty()) {
            TextView heading = makeKicker(ctx, "HISTORIAL DE LA MEZCLA", TEXT_SECONDARY);
            heading.setPadding(0, (int) (12 * dp), 0, (int) (8 * dp));
            container.addView(heading);
            for (PlaybackQueueController.SessionTrack track : history) {
                addTrackRow(ctx, container, track, 0, dp);
            }
        }
    }

    private static void addTrackRow(Context ctx, LinearLayout container,
                                PlaybackQueueController.SessionTrack track, int position, float dp) {
        boolean played = track.status == PlaybackQueueController.TrackStatus.PLAYED;
        boolean pending = track.status == PlaybackQueueController.TrackStatus.PENDING_CONFIRMATION;
        boolean failed = track.status == PlaybackQueueController.TrackStatus.FAILED;

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (10 * dp), (int) (9 * dp), (int) (10 * dp), (int) (9 * dp));

        GradientDrawable rowBg = new GradientDrawable();
        rowBg.setCornerRadius(12f * dp);
        if (failed) {
            rowBg.setColor(0x1DFF6E6E);
            rowBg.setStroke((int) Math.max(1f, dp), 0x66FF6E6E);
        } else {
            rowBg.setColor(0xFF171E29);
        }
        row.setBackground(rowBg);

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = (int) (6 * dp);
        row.setLayoutParams(rlp);

        if (position > 0) {
            TextView index = makeText(ctx, String.valueOf(position), 12, TEXT_SECONDARY, true);
            index.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    (int) (24 * dp), ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMarginEnd((int) (8 * dp));
            row.addView(index, params);
        }

        LinearLayout meta = new LinearLayout(ctx);
        meta.setOrientation(LinearLayout.VERTICAL);
        meta.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tTv = makeText(ctx, track.title, 14, TEXT_PRIMARY, !played);
        tTv.setMaxLines(1);
        tTv.setEllipsize(TextUtils.TruncateAt.END);
        meta.addView(tTv);

        String artistLine = track.artist.isEmpty() ? "YouTube Music" : track.artist;
        TextView aTv = makeText(ctx, artistLine, 12, TEXT_SECONDARY, false);
        aTv.setMaxLines(1);
        aTv.setEllipsize(TextUtils.TruncateAt.END);
        meta.addView(aTv);
        row.addView(meta);

        String chip = pending ? "Cargando…" : failed ? "Error" : played ? "Sonó" : "";
        if (!chip.isEmpty()) {
            int chipColor = failed ? ACCENT_ERROR : pending ? ACCENT_PAUSED : TEXT_SECONDARY;
            TextView chipTv = makeText(ctx, chip, 11, chipColor, true);
            chipTv.setPadding((int) (8 * dp), 0, 0, 0);
            row.addView(chipTv);
        }

        container.addView(row);
    }

    private static void handleFeedbackAction(
            Context ctx,
            DjCore core,
            FeedbackLearningEngine.Action action,
            TextView statusTv
    ) {
        if (action == FeedbackLearningEngine.Action.CHANGE_MOOD) {
            DjSettings.Mood[] moods = DjSettings.Mood.values();
            String[] labels = new String[moods.length];
            for (int i = 0; i < moods.length; i++) labels[i] = moods[i].labelEs;
            new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("Cambiar ambiente / género")
                    .setItems(labels, (d, which) -> {
                        DjSettings.setSessionMood(moods[which]);
                        DjSettings.setMusicMode(DjSettings.MusicMode.MOOD_SESSION);
                        if (core.getOrchestrator() != null) core.getOrchestrator().requestReplanAsync("change_mood");
                        String m = "Ambiente cambiado a: " + moods[which].labelEs;
                        showInlineStatus(statusTv, m);
                        Toast.makeText(ctx, m, Toast.LENGTH_SHORT).show();
                    })
                    .show();
            return;
        }
        String res = core.applyFeedback(action);
        showInlineStatus(statusTv, res);
        Toast.makeText(ctx, res, Toast.LENGTH_SHORT).show();
    }

    private static void showInlineStatus(TextView tv, String msg) {
        if (tv == null) return;
        if (msg == null || msg.trim().isEmpty()) {
            tv.setVisibility(View.GONE);
        } else {
            tv.setText(msg.trim());
            tv.setVisibility(View.VISIBLE);
        }
    }

    private static void stylePillBadge(TextView tv, String text, int bgColor, int textColor, float dp) {
        tv.setText(text);
        tv.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(10f * dp);
        tv.setBackground(bg);
        tv.setVisibility(View.VISIBLE);
    }

    private static LinearLayout makeCard(Context ctx, int fillColor, int borderColor, float dp) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        styleCardDrawable(card, fillColor, borderColor, dp);
        int p = (int) (14 * dp);
        card.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (10 * dp);
        card.setLayoutParams(lp);
        return card;
    }

    private static void styleCardDrawable(View v, int fillColor, int borderColor, float dp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(fillColor);
        bg.setCornerRadius(16f * dp);
        bg.setStroke((int) Math.max(1f, dp), borderColor);
        v.setBackground(bg);
    }

    private static TextView makeKicker(Context ctx, String text, int color) {
        TextView tv = makeText(ctx, text, 11, color, true);
        tv.setLetterSpacing(0.07f);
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

    private static void styleMixChoice(Button button, boolean selected, boolean enabled, float dp) {
        if (button.getTag() == null || button.isSelected() != selected) {
            button.setTag(Boolean.TRUE);
            button.setSelected(selected);
            styleCardDrawable(button, selected ? 0xFF12352F : CONTROL_SURFACE,
                    selected ? ACCENT_TURQUOISE : BORDER_SUBTLE, dp);
            button.setTextColor(selected ? ACCENT_TURQUOISE : TEXT_PRIMARY);
        }
        setActionEnabled(button, enabled);
    }

    private static void setActionEnabled(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.48f);
    }

    private static Button makeCompactHeaderBtn(Context ctx, String label, float dp) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(TEXT_PRIMARY);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        b.setMinimumHeight((int) (48 * dp));
        b.setMinHeight((int) (48 * dp));
        b.setMinWidth((int) (48 * dp));
        b.setPadding((int) (12 * dp), (int) (6 * dp), (int) (12 * dp), (int) (6 * dp));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CONTROL_SURFACE);
        bg.setCornerRadius(12f * dp);
        bg.setStroke((int) Math.max(1f, dp), BORDER_SUBTLE);
        b.setBackground(bg);
        b.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return b;
    }

    private static Button makeGradientPrimaryBtn(Context ctx, String label, float dp, int minHeightDp) {
        Button b = new Button(ctx);
        b.setAllCaps(false);
        b.setSingleLine(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        b.setMinimumHeight((int) (minHeightDp * dp));
        b.setMinHeight((int) (minHeightDp * dp));
        b.setPadding((int) (14 * dp), (int) (11 * dp), (int) (14 * dp), (int) (11 * dp));
        styleGradientPrimaryBtn(b, label, dp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (8 * dp);
        b.setLayoutParams(lp);
        return b;
    }

    private static void styleGradientPrimaryBtn(Button b, String label, float dp) {
        b.setText(label);
        b.setTextColor(TEXT_ON_TURQUOISE);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] { ACCENT_TURQUOISE, ACCENT_TURQUOISE_DEEP }
        );
        bg.setCornerRadius(14f * dp);
        b.setBackground(bg);
    }

    private static Button makeSolidBtn(Context ctx, String label, int bgColor, int textColor, float dp, int minHeightDp) {
        Button b = new Button(ctx);
        b.setAllCaps(false);
        b.setSingleLine(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setMinimumHeight((int) (minHeightDp * dp));
        b.setMinHeight((int) (minHeightDp * dp));
        b.setPadding((int) (12 * dp), (int) (10 * dp), (int) (12 * dp), (int) (10 * dp));
        styleSolidBtn(b, label, bgColor, textColor, dp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (8 * dp);
        b.setLayoutParams(lp);
        return b;
    }

    private static void styleSolidBtn(Button b, String label, int bgColor, int textColor, float dp) {
        b.setText(label);
        b.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(13f * dp);
        bg.setStroke((int) Math.max(1f, dp), BORDER_SUBTLE);
        b.setBackground(bg);
    }

    private static Button makeOutlinedBtn(Context ctx, String label, int strokeColor, int textColor, float dp, int minHeightDp) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setSingleLine(false);
        b.setTextColor(textColor);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        b.setMinimumHeight((int) (minHeightDp * dp));
        b.setMinHeight((int) (minHeightDp * dp));
        b.setPadding((int) (12 * dp), (int) (8 * dp), (int) (12 * dp), (int) (8 * dp));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.TRANSPARENT);
        bg.setCornerRadius(13f * dp);
        bg.setStroke((int) Math.max(1f, dp), strokeColor);
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (8 * dp);
        b.setLayoutParams(lp);
        return b;
    }

    private static EditText makeInput(Context ctx, String hint, float dp) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setHintTextColor(0xFF67768A);
        et.setTextColor(TEXT_PRIMARY);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(BG_OBSIDIAN);
        bg.setCornerRadius(10f * dp);
        bg.setStroke((int) Math.max(1f, dp), BORDER_SUBTLE);
        et.setBackground(bg);
        int p = (int) (10 * dp);
        et.setPadding(p, p, p, p);
        return et;
    }

    private static void addWeighted(LinearLayout row, Button b, float dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        int m = (int) (3 * dp);
        lp.setMargins(m, m, m, m);
        b.setLayoutParams(lp);
        row.addView(b);
    }

    private static String formatTime(long ms) {
        if (ms <= 0L) return "0:00";
        long totalSec = ms / 1000L;
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        return String.format(Locale.US, "%d:%02d", min, sec);
    }
}
