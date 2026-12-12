/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloRecalledVaultStudio.java
// Java / Android API 26+ / Aurora X0R v5.1 Spatial Glass viewer, search, copy & exporter for recalled Zalo messages

package app.zaxor.extension.zalo.chat;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Full-screen Aurora X0R v5.1 local viewer for incoming recalled messages saved in
 * {@link ZaloRecalledVaultStore}, featuring diacritic-insensitive search, category chips,
 * privacy-tagged clipboard copy ({@code EXTRA_IS_SENSITIVE}), TXT/JSON export, and per-item deletion.
 */
public final class ZaloRecalledVaultStudio {
    private ZaloRecalledVaultStudio() { }

    private static final int PAGE_SIZE = 60;
    private static final long SEARCH_DEBOUNCE_MS = 140L;
    private static final String EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";

    public static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        if (context == null) return;
        String title = vietnamese ? "Kho tin nh\u1eafn \u0111\u00e3 thu h\u1ed3i" : "Recalled Message Vault";
        Dialog page = ZaloUi.page(context, title, darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        AuroraTokens.AuroraPalette aurora = ZaloUi.auroraPalette(context, darkMode);

        // Status banner when the master switch is currently OFF
        if (!ZaloRecalledMessageKeeper.isEnabled(context)) {
            list.addView(ZaloUi.banner(context,
                vietnamese
                    ? "T\u00ednh n\u0103ng L\u01b0u tin nh\u1eafn thu h\u1ed3i \u0111ang T\u1eaeT. B\u1eadt c\u00f4ng t\u1eafc trong C\u00e0i \u0111\u1eb7t \u0111\u1ec3 t\u1ef1 \u0111\u1ed9ng gi\u1eef tin m\u1edbi."
                    : "Keep Recalled Messages is currently OFF. Enable the toggle in Settings to capture new recalls.",
                vietnamese ? "B\u1eadt ngay" : "Enable", darkMode, () -> {
                    app.zaxor.extension.zalo.settings.ZaxorPrefs.of(context).edit()
                        .putBoolean(app.zaxor.extension.zalo.settings.ZaxorPrefs.RECALLED_MESSAGE_VAULT, true)
                        .apply();
                    Toast.makeText(context,
                        vietnamese ? "\u0110\u00e3 b\u1eadt L\u01b0u tin nh\u1eafn thu h\u1ed3i" : "Recalled message keeper enabled",
                        Toast.LENGTH_SHORT).show();
                    if (onChanged != null) onChanged.run();
                    page.dismiss();
                    show(context, darkMode, vietnamese, onChanged);
                }));
        }

        LinearLayout headerWrap = new LinearLayout(context);
        headerWrap.setOrientation(LinearLayout.VERTICAL);
        headerWrap.setBackgroundColor(ZaloUi.surface(context, darkMode));
        headerWrap.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 12),
            ZaloUi.px(context, 16), ZaloUi.px(context, 10));

        EditText search = new EditText(context);
        search.setHint(vietnamese ? "T\u00ecm ng\u01b0\u1eddi g\u1eedi ho\u1eb7c n\u1ed9i dung tin thu h\u1ed3i\u2026"
            : "Search sender or recalled content\u2026");
        search.setHintTextColor(ZaloUi.secondaryText(darkMode));
        search.setTextColor(ZaloUi.primaryText(context, darkMode));
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setSingleLine(true);
        search.setFilters(new InputFilter[] { new InputFilter.LengthFilter(128) });
        search.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 10),
            ZaloUi.px(context, 14), ZaloUi.px(context, 10));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(darkMode ? 0xFF23262C : 0xFFF2F4F7);
        inputBg.setCornerRadius(ZaloUi.px(context, 12));
        search.setBackground(inputBg);
        headerWrap.addView(search, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String[] cats = {
            ZaloRecalledVaultStore.CAT_ALL,
            ZaloRecalledVaultStore.CAT_TEXT,
            ZaloRecalledVaultStore.CAT_PHOTO_VIDEO,
            ZaloRecalledVaultStore.CAT_VOICE,
            ZaloRecalledVaultStore.CAT_STICKER_FILE
        };
        String[] catLabels = vietnamese
            ? new String[] { "T\u1ea5t c\u1ea3", "V\u0103n b\u1ea3n", "\u1ea2nh & Video", "Ghi \u00e2m", "Sticker & T\u1ec7p" }
            : new String[] { "All", "Text", "Photo & Video", "Voice", "Sticker & File" };
        String[] activeCategory = { ZaloRecalledVaultStore.CAT_ALL };
        TextView[] chips = new TextView[cats.length];

        final MediaPlayer[] voicePlayer = { null };
        final String[] playingEntryId = { null };
        page.setOnDismissListener(d -> {
            playingEntryId[0] = null;
            releaseVoicePlayer(voicePlayer);
        });

        HorizontalScrollView chipScroll = new HorizontalScrollView(context);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(context);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setPadding(0, ZaloUi.px(context, 10), 0, ZaloUi.px(context, 2));
        for (int i = 0; i < cats.length; i++) {
            TextView chip = ZaloUi.text(context, catLabels[i], darkMode);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 6),
                ZaloUi.px(context, 14), ZaloUi.px(context, 6));
            chip.setClickable(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.setMarginStart(ZaloUi.px(context, 8));
            chipRow.addView(chip, lp);
            chips[i] = chip;
        }
        chipScroll.addView(chipRow);
        headerWrap.addView(chipScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        list.addView(headerWrap, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout itemsContainer = new LinearLayout(context);
        itemsContainer.setOrientation(LinearLayout.VERTICAL);
        itemsContainer.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 8),
            ZaloUi.px(context, 12), ZaloUi.px(context, 12));
        list.addView(itemsContainer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View exportTxtRow = ZaloUi.row(context,
            vietnamese ? "Xu\u1ea5t kho tin thu h\u1ed3i ra TXT" : "Export recalled vault as TXT",
            ZaloUi.zdsIcon(context, "download", darkMode), true, darkMode, null);
        list.addView(exportTxtRow);

        View exportJsonRow = ZaloUi.row(context,
            vietnamese ? "Xu\u1ea5t kho tin thu h\u1ed3i ra JSON" : "Export recalled vault as JSON",
            ZaloUi.zdsIcon(context, "download", darkMode), true, darkMode, null);
        list.addView(exportJsonRow);

        View clearRow = ZaloUi.row(context,
            vietnamese ? "X\u00f3a to\u00e0n b\u1ed9 kho tin thu h\u1ed3i" : "Clear recalled message vault",
            ZaloUi.zdsIcon(context, "delete", darkMode), false, darkMode, null);
        list.addView(clearRow);

        @SuppressWarnings("unchecked")
        List<ZaloRecalledVaultStore.Entry>[] allEntries = new List[] { ZaloRecalledVaultStore.loadAll(context) };
        int[] visibleLimit = { PAGE_SIZE };
        Handler debounce = new Handler(Looper.getMainLooper());

        Runnable styleChips = () -> {
            int accent = ZaloUi.accentColor(darkMode);
            int onAccent = ZaloUi.onAccentColor(darkMode);
            int inactiveBg = darkMode ? 0xFF23262C : 0xFFF0F2F5;
            int inactiveBorder = darkMode ? 0xFF353A44 : 0xFFE1E5EB;
            int inactiveText = darkMode ? 0xFFD4D8E0 : 0xFF3D4552;
            int radius = ZaloUi.px(context, 16);
            int stroke = Math.max(1, ZaloUi.px(context, 0.75f));
            for (int i = 0; i < cats.length; i++) {
                boolean active = cats[i].equals(activeCategory[0]);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(radius);
                if (active) {
                    bg.setColor(accent);
                    chips[i].setTextColor(onAccent);
                    chips[i].setTypeface(Typeface.DEFAULT_BOLD);
                } else {
                    bg.setColor(inactiveBg);
                    bg.setStroke(stroke, inactiveBorder);
                    chips[i].setTextColor(inactiveText);
                    chips[i].setTypeface(Typeface.DEFAULT);
                }
                chips[i].setBackground(bg);
            }
        };

        Runnable[] renderRef = { null };
        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm \u00b7 dd/MM/yyyy", Locale.getDefault());
        int roseAccent = darkMode ? 0xFFFF6B81 : 0xFFC8102E;

        renderRef[0] = () -> {
            itemsContainer.removeAllViews();
            String q = search.getText() == null ? "" : search.getText().toString();
            List<ZaloRecalledVaultStore.Entry> filtered = ZaloRecalledVaultStore.filterEntries(
                allEntries[0], activeCategory[0], q);
            boolean hasAny = !allEntries[0].isEmpty();
            exportTxtRow.setVisibility(hasAny ? View.VISIBLE : View.GONE);
            exportJsonRow.setVisibility(hasAny ? View.VISIBLE : View.GONE);
            clearRow.setVisibility(hasAny ? View.VISIBLE : View.GONE);

            if (filtered.isEmpty()) {
                TextView empty = ZaloUi.text(context, !hasAny
                    ? (vietnamese
                        ? "Ch\u01b0a c\u00f3 tin nh\u1eafn thu h\u1ed3i n\u00e0o \u0111\u01b0\u1ee3c l\u01b0u.\nKhi ai \u0111\u00f3 thu h\u1ed3i tin nh\u1eafn g\u1eedi \u0111\u1ebfn b\u1ea1n, n\u1ed9i dung s\u1ebd xu\u1ea5t hi\u1ec7n t\u1ea1i \u0111\u00e2y."
                        : "No recalled messages recorded yet.\nWhen someone recalls an incoming message, its snapshot will appear here.")
                    : (vietnamese ? "Kh\u00f4ng t\u00ecm th\u1ea5y k\u1ebft qu\u1ea3 ph\u00f9 h\u1ee3p." : "No matching recalled messages."),
                    darkMode);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 36),
                    ZaloUi.px(context, 16), ZaloUi.px(context, 36));
                itemsContainer.addView(empty);
                return;
            }

            int shown = Math.min(filtered.size(), visibleLimit[0]);
            for (int i = 0; i < shown; i++) {
                ZaloRecalledVaultStore.Entry entry = filtered.get(i);
                LinearLayout card = new LinearLayout(context);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setBackground(AuroraGraphics.makeRoundedSurface(context, aurora, 16f, true, true, roseAccent));
                card.setPadding(ZaloUi.px(context, 14), ZaloUi.px(context, 12),
                    ZaloUi.px(context, 14), ZaloUi.px(context, 12));
                card.setClickable(true);
                AuroraMotion.attachSpringPress(card, aurora);

                LinearLayout topRow = new LinearLayout(context);
                topRow.setOrientation(LinearLayout.HORIZONTAL);
                topRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView titleView = ZaloUi.text(context, entry.displayTitle(vietnamese), darkMode);
                titleView.setTypeface(Typeface.DEFAULT_BOLD);
                titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                topRow.addView(titleView, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                String stamp = entry.timestampMs > 0L ? timeFmt.format(new Date(entry.timestampMs)) : "";
                TextView timeView = ZaloUi.text(context, stamp, darkMode);
                timeView.setTextColor(ZaloUi.secondaryText(darkMode));
                timeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                topRow.addView(timeView);
                card.addView(topRow);

                TextView bodyView = ZaloUi.text(context, entry.displayBody(vietnamese), darkMode);
                bodyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                bodyView.setPadding(0, ZaloUi.px(context, 6), 0, ZaloUi.px(context, 6));
                card.addView(bodyView);

                // Inline Recalled Media Vault preview / audio playback / save actions when local file survived
                File mediaFile = ZaloRecalledVaultStore.resolveLocalMediaFile(context, entry);
                if (mediaFile != null) {
                    boolean imgLike = ZaloRecalledVaultStore.isImageLike(entry);
                    boolean voiceLike = ZaloRecalledVaultStore.isVoiceLike(entry);

                    if (imgLike) {
                        Bitmap thumb = decodeSampledBitmap(mediaFile, 360);
                        if (thumb != null) {
                            ImageView thumbView = new ImageView(context);
                            thumbView.setImageBitmap(thumb);
                            thumbView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            thumbView.setAdjustViewBounds(true);
                            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                                ZaloUi.px(context, 160), ZaloUi.px(context, 120));
                            imgLp.bottomMargin = ZaloUi.px(context, 8);
                            thumbView.setOnClickListener(v -> showImagePreviewDialog(context, mediaFile, darkMode, vietnamese));
                            card.addView(thumbView, imgLp);
                        }
                    }

                    LinearLayout mediaBar = new LinearLayout(context);
                    mediaBar.setOrientation(LinearLayout.HORIZONTAL);
                    mediaBar.setGravity(Gravity.CENTER_VERTICAL);
                    LinearLayout.LayoutParams mbarLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    mbarLp.bottomMargin = ZaloUi.px(context, 8);

                    if (voiceLike) {
                        boolean isVoicePlaying = entry.id.equals(playingEntryId[0]) && voicePlayer[0] != null;
                        TextView playVoiceBtn = makeActionPill(context,
                            isVoicePlaying
                                ? (vietnamese ? "\u23F9 D\u1eebng ghi \u00e2m" : "\u23F9 Stop voice")
                                : (vietnamese ? "\u25B6 Nghe ghi \u00e2m" : "\u25B6 Play voice"),
                            0xFF0068FF, 0xFFFFFFFF);
                        playVoiceBtn.setOnClickListener(v -> toggleVoicePreview(
                            context, entry.id, mediaFile, voicePlayer, playingEntryId, vietnamese, renderRef[0]));
                        mediaBar.addView(playVoiceBtn);
                    } else if (imgLike) {
                        TextView previewBtn = makeActionPill(context,
                            vietnamese ? "Xem \u1ea3nh" : "Preview",
                            darkMode ? 0xFF1F3557 : 0xFFE6F0FF,
                            darkMode ? 0xFF93C5FD : 0xFF0052CC);
                        previewBtn.setOnClickListener(v -> showImagePreviewDialog(context, mediaFile, darkMode, vietnamese));
                        mediaBar.addView(previewBtn);
                    }

                    TextView saveBtn = makeActionPill(context,
                        vietnamese ? "L\u01b0u v\u1ec1 m\u00e1y" : "Save file",
                        darkMode ? 0xFF1B3A2C : 0xFFE6F8EE,
                        darkMode ? 0xFF4ADE80 : 0xFF15803D);
                    saveBtn.setOnClickListener(v -> ZaloRecalledVaultStore.saveMediaToDownloads(
                        context, entry, (savedPath, cnt) -> Toast.makeText(context,
                            savedPath != null
                                ? (vietnamese ? "\u0110\u00e3 l\u01b0u \u2192 " + savedPath : "Saved \u2192 " + savedPath)
                                : (vietnamese ? "Kh\u00f4ng th\u1ec3 l\u01b0u t\u1ec7p" : "Could not save file"),
                            Toast.LENGTH_LONG).show()));
                    mediaBar.addView(saveBtn);

                    card.addView(mediaBar, mbarLp);
                }

                LinearLayout metaRow = new LinearLayout(context);
                metaRow.setOrientation(LinearLayout.HORIZONTAL);
                metaRow.setGravity(Gravity.CENTER_VERTICAL);
                String badgeText = entry.isMedia()
                    ? (ZaloRecalledVaultStore.typeLabel(entry.msgType, vietnamese) != null
                        ? ZaloRecalledVaultStore.typeLabel(entry.msgType, vietnamese) : "Media")
                    : (vietnamese ? "\u0110\u00e3 thu h\u1ed3i" : "Recalled");
                TextView badge = AuroraComponents.makeMicroPill(context, aurora, badgeText, roseAccent, false);
                metaRow.addView(badge);

                metaRow.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1f));

                TextView hint = ZaloUi.text(context,
                    vietnamese ? "Ch\u1ea1m sao ch\u00e9p \u00b7 Gi\u1eef \u0111\u1ec3 x\u00f3a" : "Tap copy \u00b7 Hold delete",
                    darkMode);
                hint.setTextColor(ZaloUi.secondaryText(darkMode));
                hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                metaRow.addView(hint);
                card.addView(metaRow);

                card.setOnClickListener(v -> copySensitive(context, entry.displayBody(vietnamese), vietnamese));
                card.setOnLongClickListener(v -> {
                    ZaloUi.confirm(context, darkMode,
                        vietnamese ? "X\u00f3a m\u1ee5c n\u00e0y?" : "Delete this item?",
                        vietnamese ? "M\u1ee5c tin thu h\u1ed3i n\u00e0y s\u1ebd b\u1ecb x\u00f3a kh\u1ecfi kho c\u1ee5c b\u1ed9."
                            : "This recalled snapshot will be removed from the local vault.",
                        vietnamese ? "H\u1ee7y" : "Cancel",
                        vietnamese ? "X\u00f3a" : "Delete",
                        null,
                        () -> {
                            ZaloRecalledVaultStore.deleteEntry(context, entry.id);
                            allEntries[0] = ZaloRecalledVaultStore.loadAll(context);
                            renderRef[0].run();
                            if (onChanged != null) onChanged.run();
                        });
                    return true;
                });

                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cardLp.bottomMargin = ZaloUi.px(context, 10);
                itemsContainer.addView(card, cardLp);
            }

            if (filtered.size() > shown) {
                TextView more = ZaloUi.text(context,
                    vietnamese
                        ? "Xem th\u00eam (" + (filtered.size() - shown) + " m\u1ee5c c\u00f2n l\u1ea1i)"
                        : "Show more (" + (filtered.size() - shown) + " remaining)",
                    darkMode);
                more.setTextColor(ZaloUi.accentColor(darkMode));
                more.setTypeface(Typeface.DEFAULT_BOLD);
                more.setGravity(Gravity.CENTER);
                more.setPadding(0, ZaloUi.px(context, 12), 0, ZaloUi.px(context, 12));
                more.setClickable(true);
                more.setOnClickListener(v -> {
                    visibleLimit[0] += PAGE_SIZE;
                    renderRef[0].run();
                });
                itemsContainer.addView(more);
            }
        };

        for (int i = 0; i < cats.length; i++) {
            final String cat = cats[i];
            chips[i].setOnClickListener(v -> {
                if (cat.equals(activeCategory[0])) return;
                activeCategory[0] = cat;
                visibleLimit[0] = PAGE_SIZE;
                styleChips.run();
                renderRef[0].run();
            });
        }

        Runnable debouncedRender = () -> {
            visibleLimit[0] = PAGE_SIZE;
            renderRef[0].run();
        };
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                debounce.removeCallbacks(debouncedRender);
                debounce.postDelayed(debouncedRender, SEARCH_DEBOUNCE_MS);
            }
        });

        exportTxtRow.setOnClickListener(v -> ZaloRecalledVaultStore.exportToDownloads(
            context, false, vietnamese, (path, cnt) -> Toast.makeText(context,
                path != null
                    ? (vietnamese ? "\u0110\u00e3 xu\u1ea5t " + cnt + " m\u1ee5c \u2192 " + path : "Exported " + cnt + " items \u2192 " + path)
                    : (vietnamese ? "Xu\u1ea5t TXT th\u1ea5t b\u1ea1i" : "TXT export failed"),
                Toast.LENGTH_LONG).show()));

        exportJsonRow.setOnClickListener(v -> ZaloRecalledVaultStore.exportToDownloads(
            context, true, vietnamese, (path, cnt) -> Toast.makeText(context,
                path != null
                    ? (vietnamese ? "\u0110\u00e3 xu\u1ea5t " + cnt + " m\u1ee5c \u2192 " + path : "Exported " + cnt + " items \u2192 " + path)
                    : (vietnamese ? "Xu\u1ea5t JSON th\u1ea5t b\u1ea1i" : "JSON export failed"),
                Toast.LENGTH_LONG).show()));

        clearRow.setOnClickListener(v -> ZaloUi.confirm(context, darkMode,
            vietnamese ? "X\u00f3a to\u00e0n b\u1ed9 kho tin thu h\u1ed3i?" : "Clear all recalled messages?",
            vietnamese ? "To\u00e0n b\u1ed9 l\u1ecbch s\u1eed tin nh\u1eafn thu h\u1ed3i \u0111\u00e3 l\u01b0u c\u1ee5c b\u1ed9 s\u1ebd b\u1ecb x\u00f3a v\u0129nh vi\u1ec5n."
                : "All locally saved recalled message snapshots will be permanently deleted.",
            vietnamese ? "H\u1ee7y" : "Cancel",
            vietnamese ? "X\u00f3a t\u1ea5t c\u1ea3" : "Clear all",
            null,
            () -> {
                ZaloRecalledVaultStore.clearAll(context);
                allEntries[0] = ZaloRecalledVaultStore.loadAll(context);
                renderRef[0].run();
                if (onChanged != null) onChanged.run();
                Toast.makeText(context,
                    vietnamese ? "\u0110\u00e3 d\u1ecdn s\u1ea1ch kho tin thu h\u1ed3i" : "Recalled vault cleared",
                    Toast.LENGTH_SHORT).show();
            }));

        styleChips.run();
        renderRef[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    private static void copySensitive(Context context, String text, boolean vietnamese) {
        if (text == null || text.isEmpty()) return;
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null) return;
        ClipData clip = ClipData.newPlainText("ZaloX0R-Recalled", text);
        if (Build.VERSION.SDK_INT >= 24) {
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean(EXTRA_IS_SENSITIVE, true);
            clip.getDescription().setExtras(extras);
        }
        cm.setPrimaryClip(clip);
        Toast.makeText(context,
            vietnamese ? "\u0110\u00e3 sao ch\u00e9p n\u1ed9i dung tin thu h\u1ed3i" : "Copied recalled message",
            Toast.LENGTH_SHORT).show();
    }

    private static TextView makeActionPill(Context context, String label, int bgColor, int textColor) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(ZaloUi.px(context, 14));
        bg.setColor(bgColor);
        btn.setBackground(bg);
        btn.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 5),
            ZaloUi.px(context, 12), ZaloUi.px(context, 5));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(ZaloUi.px(context, 8));
        btn.setLayoutParams(lp);
        return btn;
    }

    private static Bitmap decodeSampledBitmap(File file, int maxSidePx) {
        if (file == null || !file.isFile()) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            while (Math.max(bounds.outWidth / sample, bounds.outHeight / sample) > maxSidePx) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            return BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
        } catch (OutOfMemoryError | RuntimeException ignored) {
            return null;
        }
    }

    private static void showImagePreviewDialog(Context context, File file, boolean darkMode, boolean vietnamese) {
        Bitmap bmp = decodeSampledBitmap(file, 1440);
        if (bmp == null) {
            Toast.makeText(context, vietnamese ? "Kh\u00f4ng th\u1ec3 m\u1edf \u1ea3nh" : "Cannot decode image",
                Toast.LENGTH_SHORT).show();
            return;
        }
        int theme = darkMode
            ? android.R.style.Theme_DeviceDefault_Dialog_Alert
            : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        ImageView full = new ImageView(context);
        full.setImageBitmap(bmp);
        full.setAdjustViewBounds(true);
        full.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int pad = ZaloUi.px(context, 12);
        full.setPadding(pad, pad, pad, pad);
        new AlertDialog.Builder(context, theme)
            .setTitle(vietnamese ? "Xem \u1ea3nh \u0111\u00e3 thu h\u1ed3i" : "Recalled image preview")
            .setView(full)
            .setPositiveButton(vietnamese ? "\u0110\u00f3ng" : "Close", null)
            .show();
    }

    private static void toggleVoicePreview(
            Context context,
            String entryId,
            File mediaFile,
            MediaPlayer[] holder,
            String[] playingId,
            boolean vietnamese,
            Runnable refresh
    ) {
        if (entryId.equals(playingId[0]) && holder[0] != null) {
            playingId[0] = null;
            releaseVoicePlayer(holder);
            if (refresh != null) refresh.run();
            return;
        }
        playingId[0] = null;
        releaseVoicePlayer(holder);
        MediaPlayer mp = null;
        try {
            mp = new MediaPlayer();
            mp.setDataSource(mediaFile.getAbsolutePath());
            mp.setOnPreparedListener(p -> {
                try {
                    p.start();
                } catch (RuntimeException ignored) {
                    playingId[0] = null;
                    releaseVoicePlayer(holder);
                    if (refresh != null) refresh.run();
                }
            });
            mp.setOnCompletionListener(p -> {
                playingId[0] = null;
                releaseVoicePlayer(holder);
                if (refresh != null) refresh.run();
            });
            mp.setOnErrorListener((p, w, e) -> {
                playingId[0] = null;
                releaseVoicePlayer(holder);
                if (refresh != null) refresh.run();
                Toast.makeText(context, vietnamese ? "Kh\u00f4ng th\u1ec3 ph\u00e1t ghi \u00e2m" : "Cannot play audio",
                    Toast.LENGTH_SHORT).show();
                return true;
            });
            holder[0] = mp;
            playingId[0] = entryId;
            if (refresh != null) refresh.run();
            mp.prepareAsync();
        } catch (Exception ignored) {
            if (mp != null && holder[0] != mp) {
                try { mp.release(); } catch (RuntimeException ignored2) { }
            }
            playingId[0] = null;
            releaseVoicePlayer(holder);
            if (refresh != null) refresh.run();
            Toast.makeText(context, vietnamese ? "Kh\u00f4ng th\u1ec3 ph\u00e1t ghi \u00e2m" : "Cannot play audio",
                Toast.LENGTH_SHORT).show();
        }
    }

    private static void releaseVoicePlayer(MediaPlayer[] holder) {
        MediaPlayer mp = holder[0];
        holder[0] = null;
        if (mp != null) {
            try { mp.stop(); } catch (RuntimeException ignored) { }
            try { mp.release(); } catch (RuntimeException ignored) { }
        }
    }
}
