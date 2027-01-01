package app.voidhack.extension.applemusic.font;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.MaterialYouAccent;
import app.voidhack.extension.applemusic.appearance.SettingsPage;

import java.util.function.IntConsumer;

final class FontUi {
    private FontUi() {}

    static void openSettings(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;

        final Page page = new Page(activity, FontStrings.text(activity, "settings_title"));
        final LinearLayout content = page.createScrollBody();

        page.addFooterButton(FontStrings.text(activity, "apply_restart"), () -> restartApp(activity));

        final Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            content.removeAllViews();

            // 1. Live Preview Card
            LinearLayout previewCard = page.card();
            previewCard.addView(page.text(FontStrings.text(activity, "preview_label"), 12, true, page.accent));

            Typeface uiBold = FontController.resolvePreviewTypeface(activity, 700, false);
            Typeface uiReg = FontController.resolvePreviewTypeface(activity, 400, false);
            Typeface lyricsBold = FontController.resolvePreviewTypeface(activity, 700, true);

            TextView titlePreview = page.text(FontStrings.text(activity, "preview_title"), 19, true, page.primary);
            titlePreview.setTypeface(uiBold);
            titlePreview.setPadding(0, page.dp(8), 0, 0);
            previewCard.addView(titlePreview);

            TextView subPreview = page.text(FontStrings.text(activity, "preview_subtitle"), 13, false, page.secondary);
            subPreview.setTypeface(uiReg);
            subPreview.setPadding(0, page.dp(3), 0, page.dp(10));
            previewCard.addView(subPreview);

            previewCard.addView(page.separator(), new LinearLayout.LayoutParams(-1, 1));

            TextView lyricsPreview = page.text(FontStrings.text(activity, "preview_lyrics"), 20, true, page.primary);
            lyricsPreview.setTypeface(lyricsBold);
            lyricsPreview.setLineSpacing(page.dp(4), 1f);
            lyricsPreview.setPadding(0, page.dp(10), 0, page.dp(2));
            previewCard.addView(lyricsPreview);

            content.addView(previewCard, page.cardParams());

            // 2. Master Toggle
            LinearLayout mainCard = page.card();
            page.addSwitchRow(
                    mainCard,
                    FontStrings.text(activity, "enabled"),
                    FontStrings.text(activity, "enabled_summary"),
                    FontPrefs.isEnabled(activity),
                    checked -> {
                        FontPrefs.setEnabled(activity, checked);
                        FontController.invalidateCache();
                        rebuild[0].run();
                    }
            );
            content.addView(mainCard, page.cardParams());

            // 3. Font Source Selector
            content.addView(page.sectionHeader(FontStrings.text(activity, "section_source")));
            LinearLayout sourceCard = page.card();
            FontPrefs.FontSource source = FontPrefs.getSource(activity);
            addSourceOption(activity, page, sourceCard, FontPrefs.FontSource.CUSTOM_FILE,
                    "source_custom", "source_custom_desc", source, rebuild[0]);
            sourceCard.addView(page.separator(), page.sepParams());
            addSourceOption(activity, page, sourceCard, FontPrefs.FontSource.SYSTEM_SANS,
                    "source_system_sans", "source_system_sans_desc", source, rebuild[0]);
            sourceCard.addView(page.separator(), page.sepParams());
            addSourceOption(activity, page, sourceCard, FontPrefs.FontSource.SYSTEM_SERIF,
                    "source_system_serif", "source_system_serif_desc", source, rebuild[0]);
            sourceCard.addView(page.separator(), page.sepParams());
            addSourceOption(activity, page, sourceCard, FontPrefs.FontSource.SYSTEM_MONOSPACE,
                    "source_system_mono", "source_system_mono_desc", source, rebuild[0]);
            content.addView(sourceCard, page.cardParams());

            // 4. Imported Font Files (when CUSTOM_FILE is active)
            if (source == FontPrefs.FontSource.CUSTOM_FILE) {
                content.addView(page.sectionHeader(FontStrings.text(activity, "section_files")));
                LinearLayout filesCard = page.card();
                addFontSlotRow(activity, page, filesCard, FontPrefs.FontSlot.MAIN_REGULAR,
                        "slot_main_regular", rebuild[0]);
                filesCard.addView(page.separator(), page.sepParams());
                addFontSlotRow(activity, page, filesCard, FontPrefs.FontSlot.MAIN_BOLD,
                        "slot_main_bold", rebuild[0]);
                filesCard.addView(page.separator(), page.sepParams());
                addFontSlotRow(activity, page, filesCard, FontPrefs.FontSlot.LYRICS_REGULAR,
                        "slot_lyrics_regular", rebuild[0]);
                if (FontPrefs.hasSlotFile(activity, FontPrefs.FontSlot.LYRICS_REGULAR)
                        || FontPrefs.hasSlotFile(activity, FontPrefs.FontSlot.LYRICS_BOLD)) {
                    filesCard.addView(page.separator(), page.sepParams());
                    addFontSlotRow(activity, page, filesCard, FontPrefs.FontSlot.LYRICS_BOLD,
                            "slot_lyrics_bold", rebuild[0]);
                }
                content.addView(filesCard, page.cardParams());
            }

            // 5. Scope Selector
            content.addView(page.sectionHeader(FontStrings.text(activity, "section_scope")));
            LinearLayout scopeCard = page.card();
            FontPrefs.FontScope scope = FontPrefs.getScope(activity);
            addScopeOption(activity, page, scopeCard, FontPrefs.FontScope.ALL, "scope_all", scope, rebuild[0]);
            scopeCard.addView(page.separator(), page.sepParams());
            addScopeOption(activity, page, scopeCard, FontPrefs.FontScope.LYRICS_ONLY, "scope_lyrics", scope, rebuild[0]);
            scopeCard.addView(page.separator(), page.sepParams());
            addScopeOption(activity, page, scopeCard, FontPrefs.FontScope.UI_ONLY, "scope_ui", scope, rebuild[0]);
            content.addView(scopeCard, page.cardParams());

            // 6. Typography Options
            content.addView(page.sectionHeader(FontStrings.text(activity, "section_tuning")));
            LinearLayout tuningCard = page.card();
            page.addSwitchRow(
                    tuningCard,
                    FontStrings.text(activity, "keep_sf_latin"),
                    FontStrings.text(activity, "keep_sf_latin_summary"),
                    FontPrefs.isKeepSfProLatin(activity),
                    checked -> {
                        FontPrefs.setKeepSfProLatin(activity, checked);
                        FontController.invalidateCache();
                        rebuild[0].run();
                    }
            );
            tuningCard.addView(page.separator(), page.sepParams());
            page.addSwitchRow(
                    tuningCard,
                    FontStrings.text(activity, "disable_sf_tracking"),
                    FontStrings.text(activity, "disable_sf_tracking_summary"),
                    FontPrefs.isDisableSfTracking(activity),
                    checked -> {
                        FontPrefs.setDisableSfTracking(activity, checked);
                        FontController.invalidateCache();
                    }
            );
            tuningCard.addView(page.separator(), page.sepParams());
            page.addWeightStepper(
                    tuningCard,
                    FontStrings.text(activity, "weight_offset"),
                    FontPrefs.getWeightOffset(activity),
                    newOffset -> {
                        FontPrefs.setWeightOffset(activity, newOffset);
                        FontController.invalidateCache();
                        rebuild[0].run();
                    }
            );
            content.addView(tuningCard, page.cardParams());

            TextView hint = page.text(FontStrings.text(activity, "restart_hint"), 13, false, page.secondary);
            hint.setLineSpacing(page.dp(3), 1f);
            hint.setPadding(page.dp(4), page.dp(12), page.dp(4), page.dp(24));
            content.addView(hint);
        };

        rebuild[0].run();
    }

    private static void addSourceOption(
            Activity activity, Page page, LinearLayout parent,
            FontPrefs.FontSource target, String titleKey, String descKey,
            FontPrefs.FontSource current, Runnable rebuild) {
        page.addRadioRow(
                parent,
                FontStrings.text(activity, titleKey),
                FontStrings.text(activity, descKey),
                current == target,
                () -> {
                    FontPrefs.setSource(activity, target);
                    if (target != FontPrefs.FontSource.CUSTOM_FILE && !FontPrefs.isEnabled(activity)) {
                        FontPrefs.setEnabled(activity, true);
                    }
                    FontController.invalidateCache();
                    rebuild.run();
                }
        );
    }

    private static void addScopeOption(
            Activity activity, Page page, LinearLayout parent,
            FontPrefs.FontScope target, String titleKey,
            FontPrefs.FontScope current, Runnable rebuild) {
        page.addRadioRow(
                parent,
                FontStrings.text(activity, titleKey),
                null,
                current == target,
                () -> {
                    FontPrefs.setScope(activity, target);
                    FontController.invalidateCache();
                    rebuild.run();
                }
        );
    }

    private static void addFontSlotRow(
            final Activity activity,
            final Page page,
            LinearLayout parent,
            final FontPrefs.FontSlot slot,
            String labelKey,
            final Runnable rebuild) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);

        TextView title = page.text(FontStrings.text(activity, labelKey), 15, true, page.primary);
        box.addView(title);

        boolean hasFile = FontPrefs.hasSlotFile(activity, slot);
        String detailText;
        if (hasFile) {
            String savedName = FontPrefs.getSlotDisplayName(activity, slot);
            FontInspector.FontInfo info = FontController.getSlotInfo(activity, slot);
            String name = !savedName.isEmpty() ? savedName : info.displayName;
            String sizeStr = FontInspector.formatSize(info.fileSizeBytes);
            String tech;
            if (info.isVariableWeight() && info.primaryFace() != null) {
                tech = FontStrings.text(activity, "info_variable",
                        info.primaryFace().minWeight, info.primaryFace().maxWeight, sizeStr);
            } else if (info.isCollection) {
                tech = FontStrings.text(activity, "info_ttc", info.faces.size(), sizeStr);
            } else if (info.primaryFace() != null) {
                tech = FontStrings.text(activity, "info_static", info.primaryFace().weight, sizeStr);
            } else {
                tech = sizeStr;
            }
            detailText = name + "\n" + tech;
        } else {
            detailText = FontStrings.text(activity, "not_set");
        }

        TextView detail = page.text(detailText, 12, false, hasFile ? page.accent : page.secondary);
        detail.setPadding(0, page.dp(4), 0, page.dp(8));
        detail.setLineSpacing(page.dp(2), 1f);
        box.addView(detail);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView chooseBtn = page.chipButton(FontStrings.text(activity, "choose"), true, () ->
                FontPickerFragment.pick(activity, slot, (pickedSlot, info) -> {
                    if (!FontPrefs.isEnabled(activity)) {
                        FontPrefs.setEnabled(activity, true);
                    }
                    FontController.invalidateCache();
                    rebuild.run();
                })
        );
        actions.addView(chooseBtn, new LinearLayout.LayoutParams(-2, page.dp(34)));

        if (hasFile) {
            TextView clearBtn = page.chipButton(FontStrings.text(activity, "clear"), false, () -> {
                FontPrefs.clearSlot(activity, slot);
                FontController.invalidateCache();
                rebuild.run();
            });
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, page.dp(34));
            cp.setMargins(page.dp(8), 0, 0, 0);
            actions.addView(clearBtn, cp);
        }

        box.addView(actions);
        parent.addView(box);
    }

    private static void restartApp(Activity activity) {
        Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(launch);
        }
        activity.finishAffinity();
        Runtime.getRuntime().exit(0);
    }

    private static final class Page extends SettingsPage {
        Page(Activity activity, String title) {
            super(activity, title, FontStrings.text(activity, "back"));
        }

        void addFooterButton(String label, Runnable onClick) {
            LinearLayout footer = new LinearLayout(activity);
            footer.setOrientation(LinearLayout.VERTICAL);
            footer.addView(separator(), new LinearLayout.LayoutParams(-1, 1));
            TextView btn = text(label, 15, true, MaterialYouAccent.foregroundOnAccent(activity, accent));
            btn.setGravity(Gravity.CENTER);
            btn.setBackground(ripple(round(accent, 10)));
            btn.setClickable(true);
            btn.setFocusable(true);
            btn.setOnClickListener(v -> onClick.run());
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(50));
            p.setMargins(dp(20), dp(12), dp(20), dp(12));
            footer.addView(btn, p);
            root.addView(footer, new LinearLayout.LayoutParams(-1, -2));
        }

        void addWeightStepper(LinearLayout parent, String title, final int current, final IntConsumer onChange) {
            LinearLayout top = new LinearLayout(activity);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(text(title, 15, false, primary), new LinearLayout.LayoutParams(0, -2, 1f));
            String valStr = current > 0 ? ("+" + current) : String.valueOf(current);
            top.addView(text(valStr, 15, true, current == 0 ? secondary : accent));
            parent.addView(top);

            addSegments(parent, new int[]{-200, -100, 0, 100, 200},
                    new String[]{"-200", "-100", "0", "+100", "+200"}, current, onChange);
        }

        TextView chipButton(String label, boolean filled, Runnable onClick) {
            TextView tv = text(label, 13, true, filled ? MaterialYouAccent.foregroundOnAccent(activity, accent) : accent);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(14), 0, dp(14), 0);
            tv.setBackground(ripple(round(filled ? accent : ((primary & 0x00FFFFFF) | 0x1A000000), 8)));
            tv.setClickable(true);
            tv.setFocusable(true);
            tv.setOnClickListener(v -> onClick.run());
            return tv;
        }

    }
}
