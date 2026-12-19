package app.template.extension.extension;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static app.template.extension.extension.OverlayTheme.closeButton;
import static app.template.extension.extension.OverlayTheme.dp;
import static app.template.extension.extension.OverlayTheme.round;
import static app.template.extension.extension.OverlayTheme.text;
import static app.template.extension.extension.OverlayTheme.toast;

/**
 * Centered Product Tools modal opened when holding the PDP floating button.
 * Provides Price History launch, Save item, Clean link copy, category-relative
 * search rank, and preset ✦ AI Verdict chips (without any settings pill in the card).
 */
final class PdpToolsSheet {

    private PdpToolsSheet() {}

    static void show(final Activity activity, final String url,
                     final Product overrideProduct, final String overrideRankSummary,
                     final String overrideDetails) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final OverlayTheme theme = OverlayTheme.of(activity);
        final Product resolved = SavedStore.resolveForUrl(activity, url);
        final Product product = mergeProduct(overrideProduct, resolved);
        if (product == null) return;
        final String cleanLink = SavedStore.cleanUrl(product.url != null ? product.url : url);
        final String pageDetails = (overrideDetails != null && !overrideDetails.trim().isEmpty())
            ? overrideDetails.trim()
            : extractActivityDetails(activity);

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(dp(activity, 18), theme.surface));
        card.setPadding(dp(activity, 18), dp(activity, 16), dp(activity, 18), dp(activity, 18));

        // Header: title + close
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.TOP);
        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = text(activity, 15, true, theme.onSurface);
        title.setText(product.title);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(title);

        String meta = buildMetaLine(product);
        if (!meta.isEmpty()) {
            TextView metaView = text(activity, 12, false, theme.subtle);
            metaView.setText(meta);
            metaView.setPadding(0, dp(activity, 3), 0, 0);
            titleCol.addView(metaView);
        }

        String rankSummary = overrideRankSummary != null && !overrideRankSummary.isEmpty()
            ? overrideRankSummary
            : Ranker.searchRankSummary(product, RankedStore.snapshot());
        if (rankSummary != null) {
            TextView rankView = text(activity, 11, true, theme.accent);
            rankView.setText(rankSummary);
            rankView.setPadding(0, dp(activity, 4), 0, 0);
            titleCol.addView(rankView);
        }

        header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = closeButton(activity, theme, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        });
        close.setPadding(dp(activity, 10), 0, 0, dp(activity, 8));
        header.addView(close);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = dp(activity, 14);
        card.addView(header, hlp);

        // Primary tile: Open Price History ↗
        LinearLayout histTile = new LinearLayout(activity);
        histTile.setOrientation(LinearLayout.HORIZONTAL);
        histTile.setGravity(Gravity.CENTER_VERTICAL);
        histTile.setBackground(round(dp(activity, 12), theme.accent));
        histTile.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
        TextView histLbl = text(activity, 14, true, theme.onAccent);
        histLbl.setText("Open Price History");
        histTile.addView(histLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView histArrow = text(activity, 14, true, theme.onAccent);
        histArrow.setText("↗");
        histTile.addView(histArrow);
        histTile.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                PriceHistory.open(activity, cleanLink != null ? cleanLink : url);
            }
        });
        LinearLayout.LayoutParams htlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        htlp.bottomMargin = dp(activity, 8);
        card.addView(histTile, htlp);

        // 2-column row: Save item | Clean link
        LinearLayout twoCol = new LinearLayout(activity);
        twoCol.setOrientation(LinearLayout.HORIZONTAL);
        final TextView saveTile = text(activity, 13, true, theme.onSurface);
        saveTile.setGravity(Gravity.CENTER);
        saveTile.setPadding(dp(activity, 10), dp(activity, 11), dp(activity, 10), dp(activity, 11));
        final Runnable paintSave = new Runnable() {
            @Override public void run() {
                boolean saved = SavedStore.contains(activity, product.id);
                saveTile.setText(saved ? "Saved ✓" : "Save item");
                saveTile.setTextColor(saved ? theme.accent : theme.onSurface);
                saveTile.setBackground(round(dp(activity, 12), theme.chip));
            }
        };
        paintSave.run();
        saveTile.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean added = SavedStore.toggle(activity, product);
                paintSave.run();
                toast(activity, added ? "Saved to shortlist ✓" : "Removed from Saved");
            }
        });
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        stLp.rightMargin = dp(activity, 8);
        twoCol.addView(saveTile, stLp);

        TextView copyTile = text(activity, 13, true, theme.onSurface);
        copyTile.setText("Clean link");
        copyTile.setGravity(Gravity.CENTER);
        copyTile.setBackground(round(dp(activity, 12), theme.chip));
        copyTile.setPadding(dp(activity, 10), dp(activity, 11), dp(activity, 10), dp(activity, 11));
        copyTile.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (OverlayTheme.copyToClipboard(activity, "Product link", cleanLink)) {
                    toast(activity, "Clean link copied");
                }
            }
        });
        twoCol.addView(copyTile, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final boolean aiEnabled = AiSettings.isAiEnabled(activity);
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tcLp.bottomMargin = aiEnabled ? dp(activity, 14) : 0;
        card.addView(twoCol, tcLp);

        if (aiEnabled) {
        // Divider + ✦ AI Verdict section (clean, no gear/model pill)
        View div = OverlayTheme.divider(activity, theme);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 1)));
        dlp.bottomMargin = dp(activity, 12);
        card.addView(div, dlp);

        TextView aiHead = text(activity, 12, true, theme.subtle);
        aiHead.setText("✦ AI Verdict");
        LinearLayout.LayoutParams ahlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ahlp.bottomMargin = dp(activity, 8);
        card.addView(aiHead, ahlp);

        LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] prompts = {"Pros & cons", "Vs #1 in search", "Worth the price?"};

        final LinearLayout replyBox = new LinearLayout(activity);
        replyBox.setOrientation(LinearLayout.VERTICAL);
        replyBox.setBackground(round(dp(activity, 10), theme.chip));
        replyBox.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        replyBox.setVisibility(View.GONE);
        ScrollView replyScroll = OverlayTheme.cappedScrollView(activity, 140);
        final TextView replyText = text(activity, 12, false, theme.onSurface);
        replyScroll.addView(replyText);
        replyBox.addView(replyScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        for (int i = 0; i < prompts.length; i++) {
            final String q = prompts[i];
            TextView chip = text(activity, 11, true, theme.onSurface);
            chip.setText(q);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setEllipsize(TextUtils.TruncateAt.END);
            chip.setBackground(round(dp(activity, 14), theme.chip));
            chip.setPadding(dp(activity, 8), dp(activity, 7), dp(activity, 8), dp(activity, 7));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < prompts.length - 1) clp.rightMargin = dp(activity, 6);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    String missing = AiSettings.missingConfigMessage(activity);
                    if (missing != null) {
                        toast(activity, missing);
                        SettingsSheet.show(activity, null);
                        return;
                    }
                    AiSettings.Config cfg = AiSettings.load(activity);
                    List<Product> session = RankedStore.ranked(SortState.Mode.BEST, false);
                    int median = Ranker.medianCount(session);
                    String prompt = AiClient.buildPdpPrompt(product, pageDetails, session, q, cfg.responseMode, median);
                    replyText.setText("Analyzing with " + cfg.activeModel() + "…");
                    replyBox.setVisibility(View.VISIBLE);
                    AiClient.ask(cfg, AiClient.systemPrompt(cfg.responseMode), prompt, new AiClient.Callback() {
                        @Override public void onResult(String textReply, String error) {
                            replyText.setText(error != null ? error : textReply);
                        }
                    });
                }
            });
            chipRow.addView(chip, clp);
        }
        card.addView(chipRow);
        LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rblp.topMargin = dp(activity, 10);
        card.addView(replyBox, rblp);
        }

        dialog.setContentView(card);
        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.CENTER);
            w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setDimAmount(0.50f);
            int width = Math.min(
                dp(activity, 344),
                Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.90f));
            w.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static String extractActivityDetails(Activity activity) {
        try {
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) return "";
            Set<String> lines = new LinkedHashSet<>();
            int[] totalChars = {0};
            collectVisibleText(decor, lines, totalChars);
            StringBuilder sb = new StringBuilder();
            for (String line : lines) {
                if (sb.length() > 0) sb.append(" · ");
                sb.append(line);
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void collectVisibleText(View v, Set<String> out, int[] totalChars) {
        if (v == null || totalChars[0] >= 1500 || v.getVisibility() != View.VISIBLE) return;
        if ("morphe-sort-overlay".equals(v.getTag())) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            addDetailLine(cs, out, totalChars);
        } else {
            CharSequence cd = v.getContentDescription();
            if (cd != null && cd.length() >= 10) addDetailLine(cd, out, totalChars);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (totalChars[0] >= 1500) break;
                collectVisibleText(vg.getChildAt(i), out, totalChars);
            }
        }
    }

    private static void addDetailLine(CharSequence cs, Set<String> out, int[] totalChars) {
        if (cs == null) return;
        String s = cs.toString().replaceAll("\\s+", " ").trim();
        if (s.length() < 4 || s.length() > 240) return;
        if (out.add(s)) totalChars[0] += s.length() + 3;
    }

    private static Product mergeProduct(Product primary, Product fallback) {
        if (primary == null) return fallback;
        if (fallback == null) return primary;
        String title = !"Product".equals(primary.title) ? primary.title : fallback.title;
        double price = primary.price > 0 ? primary.price : fallback.price;
        double rating = primary.hasRating() ? primary.rating : fallback.rating;
        int count = primary.hasCount() ? primary.count : fallback.count;
        String u = primary.url != null ? primary.url : fallback.url;
        String img = primary.imageUrl != null ? primary.imageUrl : fallback.imageUrl;
        return new Product(primary.id, title, price, rating, count, u, img);
    }

    private static String buildMetaLine(Product p) {
        StringBuilder sb = new StringBuilder();
        String price = RankedPanel.priceText(p);
        if (!price.isEmpty()) sb.append(price);
        if (p.hasRating()) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(String.format(Locale.US, "★ %.1f", p.rating));
        }
        String count = RankedPanel.countText(p);
        if (!count.isEmpty()) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(count);
        }
        return sb.toString();
    }
}
