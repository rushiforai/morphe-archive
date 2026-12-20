package dev.jason.gboardpatches.extension.secondtoolbar;

import android.app.*;
import android.content.Context;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.editingaccesspoints.GboardEditingAccessPointIcons;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarConfig.CatalogEntry;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.symbolfooter.*;
import dev.jason.gboardpatches.extension.toprowswipe.*;

/** Visual editor dialog displaying discovered Gboard Access Points for Second Toolbar Row. */
final class GboardSecondToolbarEditorDialog {
    private static final String GBOARD_PACKAGE = "com.google.android.inputmethod.latin", CUSTOM_TOP_ROW_PANEL_TOKEN = "custom_top_row_panel";
    interface SaveCallback { void onSave(List<String> selectedTokens); }
    private GboardSecondToolbarEditorDialog() {}

    static void show(Activity activity, List<String> initialSelectedTokens, List<CatalogEntry> discoveredCatalog, SaveCallback callback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        EditorController c = new EditorController(activity, initialSelectedTokens, discoveredCatalog);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(GboardSettingsText.get(activity, R.string.gboard_patches_second_toolbar_edit_buttons_title))
                .setView(c.buildRootView())
                .setPositiveButton(GboardSettingsText.get(activity, R.string.gboard_patches_dialog_save),
                        GboardSecondToolbarUiSafety.dialogClick("GboardSecondToolbarEditorDialog setPositiveButton", (d, w) -> { if (callback != null) callback.onSave(c.currentSelectedTokens()); }))
                .setNeutralButton(GboardSettingsText.get(activity, R.string.gboard_patches_second_toolbar_editor_reset), null)
                .setNegativeButton(GboardSettingsText.get(activity, R.string.gboard_patches_dialog_cancel), null).create();
        dialog.setOnShowListener(GboardSecondToolbarUiSafety.show("GboardSecondToolbarEditorDialog setOnShowListener", ignored -> {
            View resetBtn = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (resetBtn != null) resetBtn.setOnClickListener(GboardSecondToolbarUiSafety.click("GboardSecondToolbarEditorDialog setOnClickListener", v -> c.resetToDefault()));
        }));
        dialog.setOnDismissListener(GboardSecondToolbarUiSafety.dismiss("GboardSecondToolbarEditorDialog setOnDismissListener", ignored -> c.release()));
        dialog.show();
    }

    static Drawable resolveIcon(Context c, Resources r, CatalogEntry e, String tok, int tint) { return resolveIcon(c, r, e, tok, tint, null); }

    static Drawable resolveIcon(Context ctx, Resources res, CatalogEntry entry, String token, int tintColor, Map<String, GboardTopRowSwipeSettings.SlotText> customActions) {
        Drawable d = null;
        if (token != null && GboardEditingAccessPointIcons.hasIcon(token)) try { d = loadIcon(ctx, GboardEditingAccessPointIcons.createIcon(ctx, token)); } catch (Throwable ignored) {}
        if (d == null && CUSTOM_TOP_ROW_PANEL_TOKEN.equals(token)) try { d = loadIcon(ctx, GboardTopRowPanelIcon.createIcon(ctx)); } catch (Throwable ignored) {}
        if (d == null && GboardSnippetToolbarIcons.isActionToken(token)) {
            try {
                GboardTopRowSwipeSettings.SlotText a = resolveAction(ctx, GboardSnippetToolbarIcons.actionIdFromToken(token), customActions);
                d = loadIcon(ctx, GboardSnippetToolbarIcons.createIcon(ctx, a != null ? a.toolbarIcon : GboardSnippetToolbarIcons.ICON_AUTO,
                        a != null ? a.toolbarLabel : "", a != null ? a.displayText : (entry != null && entry.label != null ? entry.label : ""), a != null && a.isJavaScript));
            } catch (Throwable ignored) {}
        }
        if (d == null && GboardSecondToolbarConfig.TOOLBAR_TOGGLE_TOKEN.equals(token)) try { d = loadIcon(ctx, GboardSecondToolbarToggleIcon.createIcon(ctx)); } catch (Throwable ignored) {}
        if (d == null && entry != null && res != null) {
            if (!entry.iconResName.isEmpty() && !"0_resource_name_obfuscated".equals(entry.iconResName)) {
                try {
                    int id = res.getIdentifier(entry.iconResName, "drawable", ctx.getPackageName());
                    if (id == 0) id = res.getIdentifier(entry.iconResName, "drawable", GBOARD_PACKAGE);
                    if (id != 0) d = loadDrawable(res, id);
                } catch (Throwable ignored) {}
            }
            if (d == null && entry.iconResId != 0) try { d = loadDrawable(res, entry.iconResId); } catch (Throwable ignored) {}
        }
        return d != null ? d : GboardPatchesIcons.create(fallbackIconIdForToken(token), tintColor, ctx.getResources().getDisplayMetrics().density);
    }

    private static Drawable loadIcon(Context ctx, Icon icon) { Drawable l = icon == null ? null : icon.loadDrawable(ctx); return l != null ? l.mutate() : null; }
    private static Drawable loadDrawable(Resources res, int id) { Drawable l = res.getDrawable(id, null); return l != null ? l.mutate() : null; }

    private static int fallbackIconIdForToken(String token) {
        if (token == null) return GboardPatchesIcons.KEYBOARD_FILLED;
        return switch (token) {
            case CUSTOM_TOP_ROW_PANEL_TOKEN -> GboardPatchesIcons.BOLT;
            case "clipboard" -> GboardPatchesIcons.CLIPBOARD;
            case "translate" -> GboardPatchesIcons.TRANSLATE;
            case "settings" -> GboardPatchesIcons.SETTINGS;
            case "theme_setting" -> GboardPatchesIcons.PALETTE;
            case "web_search" -> GboardPatchesIcons.SEARCH;
            case "manual_incognito" -> GboardPatchesIcons.PERSON;
            default -> GboardPatchesIcons.KEYBOARD_FILLED;
        };
    }

    static String resolveLabel(Context c, Resources r, CatalogEntry e, String tok) { return resolveLabel(c, r, e, tok, null); }

    static String resolveLabel(Context ctx, Resources gboardRes, CatalogEntry entry, String token, Map<String, GboardTopRowSwipeSettings.SlotText> customActions) {
        if (GboardSnippetToolbarIcons.isActionToken(token)) {
            try { GboardTopRowSwipeSettings.SlotText a = resolveAction(ctx, GboardSnippetToolbarIcons.actionIdFromToken(token), customActions); if (a != null && a.displayText != null && !a.displayText.trim().isEmpty()) return a.displayText.trim(); } catch (Throwable ignored) {}
        }
        int patchesId = patchesLabelResIdForToken(token);
        if (patchesId != 0 && ctx != null) try { String l = GboardSettingsText.get(ctx, patchesId); if (l != null && !l.trim().isEmpty()) return l.trim(); } catch (Throwable ignored) {}
        if (entry != null && entry.labelResId != 0 && gboardRes != null) try { String l = gboardRes.getString(entry.labelResId); if (l != null && !l.trim().isEmpty()) return l.trim(); } catch (Throwable ignored) {}
        return (entry != null && !entry.label.isEmpty()) ? entry.label : (token != null ? token : "");
    }

    private static int patchesLabelResIdForToken(String token) {
        if (token == null) return 0;
        return switch (token) {
            case CUSTOM_TOP_ROW_PANEL_TOKEN -> R.string.gboard_patches_top_row_ap_label;
            case GboardSecondToolbarConfig.TOOLBAR_TOGGLE_TOKEN -> R.string.gboard_patches_second_toolbar_title;
            case "web_search" -> R.string.gboard_patches_floating_web_search_ap_label;
            case "manual_incognito" -> R.string.gboard_patches_manual_incognito_ap_label;
            case "text_edit_select_all" -> R.string.gboard_edit_ap_label_select_all;
            case "text_edit_copy" -> R.string.gboard_edit_ap_label_copy;
            case "text_edit_cut" -> R.string.gboard_edit_ap_label_cut;
            case "text_edit_paste" -> R.string.gboard_edit_ap_label_paste;
            case "text_edit_paste_plain_text" -> R.string.gboard_edit_ap_label_paste_plain_text;
            case "text_edit_forward_delete" -> R.string.gboard_edit_ap_label_forward_delete;
            case "text_edit_home" -> R.string.gboard_edit_ap_label_home;
            case "text_edit_end" -> R.string.gboard_edit_ap_label_end;
            case "text_edit_tab" -> R.string.gboard_edit_ap_label_tab;
            case "text_edit_arrow_left" -> R.string.gboard_edit_ap_label_arrow_left;
            case "text_edit_arrow_right" -> R.string.gboard_edit_ap_label_arrow_right;
            case "text_edit_arrow_up" -> R.string.gboard_edit_ap_label_arrow_up;
            case "text_edit_arrow_down" -> R.string.gboard_edit_ap_label_arrow_down;
            default -> 0;
        };
    }

    static Resources resolveGboardResources(Context ctx) {
        if (ctx == null) return null;
        try {
            String lang = GboardSettingsText.languageTag(ctx);
            if (lang != null && !lang.isEmpty()) {
                Configuration c = new Configuration(ctx.getResources().getConfiguration()); c.setLocale(Locale.forLanguageTag(lang));
                return ctx.createConfigurationContext(c).getResources();
            }
            return ctx.getResources();
        } catch (Throwable ignored) { try { return ctx.getResources(); } catch (Throwable ignored2) { return null; } }
    }

    private static GboardTopRowSwipeSettings.SlotText resolveAction(Context ctx, String actionId, Map<String, GboardTopRowSwipeSettings.SlotText> map) {
        return actionId == null ? null : (map != null ? map : loadCustomActionsById(ctx)).get(actionId);
    }

    private static Map<String, GboardTopRowSwipeSettings.SlotText> loadCustomActionsById(Context ctx) {
        Map<String, GboardTopRowSwipeSettings.SlotText> map = new LinkedHashMap<>();
        if (ctx == null) return map;
        try {
            List<GboardTopRowSwipeSettings.SlotText> actions = GboardTopRowSwipeSettings.readActions(GboardTopRowSwipeSettings.preferences(ctx));
            if (actions != null) for (GboardTopRowSwipeSettings.SlotText a : actions) if (a != null && a.id != null && !a.id.isEmpty()) map.put(a.id, a);
        } catch (Throwable ignored) {}
        return map;
    }

    private static final class EditorController {
        private final Activity activity; private final Resources gboardResources;
        private final Map<String, GboardTopRowSwipeSettings.SlotText> customActionsById;
        private final Map<String, CatalogEntry> catalogByToken = new LinkedHashMap<>();
        private final Map<String, Drawable> iconCache = new LinkedHashMap<>();
        private final List<String> workingTokens = new ArrayList<>();
        private final GboardSymbolFooterOrderReorderAnimator reorderAnimator = new GboardSymbolFooterOrderReorderAnimator();
        private final int[] scratchLocation = new int[2];
        private final int touchSlop, selectedRowBg, availableRowBg, rowStroke, primaryText, secondaryText, disabledText, iconTint, accent, ripple;
        private ScrollView scrollView; private TextView selectedHeaderView, selectedEmptyHintView;
        private LinearLayout selectedListContainer, availableListContainer;
        private GboardSymbolFooterOrderDragOverlay dragOverlay, snappingOverlay;
        private View draggingRow;

        EditorController(Activity act, List<String> initialTokens, List<CatalogEntry> catalog) {
            activity = act; gboardResources = resolveGboardResources(act); customActionsById = loadCustomActionsById(act);
            touchSlop = ViewConfiguration.get(act).getScaledTouchSlop();
            boolean night = (act.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            selectedRowBg = night ? 0xFF253040 : 0xFFEEF4FD; availableRowBg = night ? 0xFF23262B : 0xFFFFFFFF; rowStroke = night ? 0xFF393E46 : 0xFFDADCE0;
            primaryText = night ? 0xFFF5F7FA : 0xFF202124; secondaryText = night ? 0xFFAEB5BF : 0xFF5F6368; disabledText = night ? 0xFF5A616B : 0xFFBDC1C6;
            iconTint = night ? 0xFFE3E3E3 : 0xFF444746; accent = night ? 0xFF8AB4F8 : 0xFF1A73E8; ripple = night ? 0x33FFFFFF : 0x22000000;
            if (catalog != null) for (CatalogEntry e : catalog) if (e != null && !e.token.isEmpty() && !GboardSecondToolbarConfig.TOOLBAR_TOGGLE_TOKEN.equals(e.token)) catalogByToken.put(e.token, e);
            if (initialTokens != null) for (String t : initialTokens) if (t != null && !t.trim().isEmpty() && !workingTokens.contains(t.trim())) workingTokens.add(t.trim());
        }

        View buildRootView() {
            LinearLayout root = new LinearLayout(activity); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(16), dp(8), dp(16), dp(8));
            scrollView = new ScrollView(activity); scrollView.setClipToPadding(false);
            LinearLayout content = new LinearLayout(activity); content.setOrientation(LinearLayout.VERTICAL); content.setClipChildren(false); content.setClipToPadding(false);
            selectedHeaderView = sectionHeader(""); content.addView(selectedHeaderView);
            selectedEmptyHintView = hintText(GboardSettingsText.get(activity, R.string.gboard_patches_second_toolbar_editor_selected_empty));
            content.addView(selectedEmptyHintView);
            selectedListContainer = new LinearLayout(activity); selectedListContainer.setOrientation(LinearLayout.VERTICAL); selectedListContainer.setClipChildren(false); selectedListContainer.setClipToPadding(false);
            content.addView(selectedListContainer, new LinearLayout.LayoutParams(-1, -2));
            content.addView(sectionHeader(GboardSettingsText.get(activity, R.string.gboard_patches_second_toolbar_editor_available_header)));
            availableListContainer = new LinearLayout(activity); availableListContainer.setOrientation(LinearLayout.VERTICAL);
            content.addView(availableListContainer, new LinearLayout.LayoutParams(-1, -2));
            scrollView.addView(content, new ScrollView.LayoutParams(-1, -2));
            root.addView(scrollView, new LinearLayout.LayoutParams(-1, -2));
            renderAll();
            return root;
        }

        List<String> currentSelectedTokens() { return new ArrayList<>(workingTokens); }
        void resetToDefault() { finishDrag(false); reorderAnimator.cancel(selectedListContainer); workingTokens.clear(); workingTokens.addAll(GboardSecondToolbarConfig.defaultTokens()); renderAll(); }
        void release() { cancelSnappingOverlay(); finishDrag(false); reorderAnimator.cancel(selectedListContainer); iconCache.clear(); }

        private Drawable cachedIcon(CatalogEntry entry, String token) {
            Drawable c = iconCache.get(token);
            if (c == null && (c = resolveIcon(activity, gboardResources, entry, token, iconTint, customActionsById)) != null) iconCache.put(token, c);
            if (c == null) return null;
            Drawable.ConstantState st = c.getConstantState();
            return st != null ? st.newDrawable(activity.getResources()).mutate() : c;
        }

        private void cancelSnappingOverlay() { GboardSymbolFooterOrderDragOverlay active = snappingOverlay; snappingOverlay = null; if (active != null) active.remove(); }

        private void renderAll() {
            cancelSnappingOverlay(); finishDrag(false); reorderAnimator.cancel(selectedListContainer);
            selectedHeaderView.setText(GboardSettingsText.get(activity, R.string.gboard_patches_second_toolbar_editor_selected_header) + " (" + workingTokens.size() + ")");
            selectedListContainer.removeAllViews();
            boolean hasSelected = !workingTokens.isEmpty();
            selectedEmptyHintView.setVisibility(hasSelected ? View.GONE : View.VISIBLE);
            selectedListContainer.setVisibility(hasSelected ? View.VISIBLE : View.GONE);
            if (hasSelected) {
                boolean draggable = workingTokens.size() > 1;
                for (String token : workingTokens) {
                    CatalogEntry e = catalogByToken.get(token);
                    selectedListContainer.addView(buildItemRow(cachedIcon(e, token), resolveLabel(activity, gboardResources, e, token, customActionsById),
                            token, true, draggable, true, () -> { if (workingTokens.remove(token)) renderAll(); }));
                }
            }
            availableListContainer.removeAllViews();
            if (catalogByToken.isEmpty()) { availableListContainer.addView(hintText(GboardSettingsText.get(activity, R.string.gboard_patches_second_toolbar_editor_catalog_empty))); return; }
            List<CatalogEntry> available = new ArrayList<>();
            for (CatalogEntry e : catalogByToken.values()) if (!workingTokens.contains(e.token)) available.add(e);
            available.sort(Comparator.comparing(e -> resolveLabel(activity, gboardResources, e, e.token, customActionsById), String.CASE_INSENSITIVE_ORDER));
            boolean canAdd = workingTokens.size() < GboardSecondToolbarConfig.MAX_SELECTED_TOKENS;
            for (CatalogEntry e : available) {
                availableListContainer.addView(buildItemRow(cachedIcon(e, e.token), resolveLabel(activity, gboardResources, e, e.token, customActionsById),
                        e.token, false, false, canAdd, () -> { if (workingTokens.size() < GboardSecondToolbarConfig.MAX_SELECTED_TOKENS && !workingTokens.contains(e.token)) { workingTokens.add(e.token); renderAll(); } }));
            }
            if (available.isEmpty()) availableListContainer.addView(hintText(GboardSettingsText.get(activity, R.string.gboard_patches_second_toolbar_editor_all_added)));
        }

        private View buildItemRow(Drawable icon, String label, String token, boolean selected, boolean draggable, boolean enabled, Runnable onAction) {
            LinearLayout row = new LinearLayout(activity); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(selected ? 6 : 10), dp(8), dp(8), dp(8));
            row.setBackground(rippleBox(selected ? selectedRowBg : availableRowBg, rowStroke, dp(1), dp(12), ripple));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2); rp.bottomMargin = dp(6); row.setLayoutParams(rp);
            if (selected) {
                TextView h = makeText("\u2630", 18f, secondaryText, true); h.setGravity(Gravity.CENTER); h.setAlpha(draggable ? 1f : 0.35f); h.setMinWidth(dp(36)); h.setMinHeight(dp(36));
                LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-2, -2); hp.setMarginEnd(dp(4)); row.addView(h, hp);
                if (draggable) h.setOnTouchListener(GboardSecondToolbarUiSafety.touch("GboardSecondToolbarEditorDialog setOnTouchListener", new HandleTouchListener(row)));
            } else {
                row.setClickable(enabled);
                if (enabled) row.setOnClickListener(GboardSecondToolbarUiSafety.click("GboardSecondToolbarEditorDialog setOnClickListener", v -> onAction.run()));
            }
            ImageView iv = new ImageView(activity); iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (icon != null) { Drawable copy = icon.mutate(); copy.setColorFilter(iconTint, PorterDuff.Mode.SRC_IN); iv.setImageDrawable(copy); }
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(22), dp(22)); ip.setMarginEnd(dp(10)); row.addView(iv, ip);
            LinearLayout col = new LinearLayout(activity); col.setOrientation(LinearLayout.VERTICAL);
            TextView title = makeText(label, 14f, primaryText, true); title.setSingleLine(true); title.setEllipsize(TextUtils.TruncateAt.END); col.addView(title);
            if (!label.equals(token)) { TextView sub = makeText(token, 11f, secondaryText, false); sub.setSingleLine(true); sub.setEllipsize(TextUtils.TruncateAt.END); col.addView(sub); }
            row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView btn = makeText(selected ? "✕" : "＋", 13f, enabled ? accent : disabledText, true); btn.setGravity(Gravity.CENTER); btn.setEnabled(enabled); btn.setClickable(enabled);
            btn.setBackground(rippleBox(Color.TRANSPARENT, Color.TRANSPARENT, 0, dp(8), ripple));
            if (enabled) btn.setOnClickListener(GboardSecondToolbarUiSafety.click("GboardSecondToolbarEditorDialog setOnClickListener", v -> onAction.run()));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(32), dp(32)); bp.setMarginStart(dp(2)); row.addView(btn, bp);
            return row;
        }

        private TextView makeText(String txt, float sp, int color, boolean bold) {
            TextView v = new TextView(activity); v.setText(txt); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); v.setTextColor(color);
            if (bold) v.setTypeface(Typeface.DEFAULT_BOLD); return v;
        }

        private TextView sectionHeader(String txt) { TextView v = makeText(txt, 13f, accent, true); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(10); p.bottomMargin = dp(6); v.setLayoutParams(p); return v; }
        private TextView hintText(String txt) { TextView v = makeText(txt, 13f, secondaryText, false); v.setPadding(dp(4), dp(4), dp(4), dp(8)); return v; }

        private void startDrag(View row, float rawY) {
            if (row == null || selectedListContainer == null || row.getParent() != selectedListContainer) return;
            cancelSnappingOverlay();
            GboardSymbolFooterOrderDragOverlay ov = GboardSymbolFooterOrderDragOverlay.attach(selectedListContainer, row, rawY);
            if (ov == null) return;
            draggingRow = row; dragOverlay = ov; row.setAlpha(0f);
            selectedListContainer.requestDisallowInterceptTouchEvent(true);
            if (scrollView != null) scrollView.requestDisallowInterceptTouchEvent(true);
        }

        private void updateDrag(float rawY) {
            if (draggingRow == null || dragOverlay == null) return;
            dragOverlay.updateRawY(rawY);
            int idx = selectedListContainer == null ? -1 : selectedListContainer.indexOfChild(draggingRow);
            if (idx >= 0) {
                View next = idx < selectedListContainer.getChildCount() - 1 ? selectedListContainer.getChildAt(idx + 1) : null;
                View prev = idx > 0 ? selectedListContainer.getChildAt(idx - 1) : null;
                if (next != null && dragOverlay.bottomInHost() > next.getTop() + next.getHeight() * 0.6f) moveRowAcross(idx, idx + 1);
                else if (prev != null && dragOverlay.topInHost() < prev.getTop() + prev.getHeight() * 0.4f) moveRowAcross(idx, idx - 1);
            }
            if (scrollView != null) {
                scrollView.getLocationOnScreen(scratchLocation);
                int top = scratchLocation[1], bottom = top + scrollView.getHeight(), threshold = dp(56), step = dp(16);
                if (rawY < top + threshold) scrollView.smoothScrollBy(0, -step); else if (rawY > bottom - threshold) scrollView.smoothScrollBy(0, step);
            }
        }

        private void finishDrag(boolean animate) {
            if (draggingRow == null) return;
            View finRow = draggingRow; GboardSymbolFooterOrderDragOverlay finOv = dragOverlay;
            draggingRow = null; dragOverlay = null;
            if (selectedListContainer != null) selectedListContainer.requestDisallowInterceptTouchEvent(false);
            if (scrollView != null) scrollView.requestDisallowInterceptTouchEvent(false);
            Runnable end = () -> { if (snappingOverlay == finOv) snappingOverlay = null; if (finRow != draggingRow) finRow.setAlpha(1f); };
            if (!animate || finOv == null) { if (finOv != null) finOv.remove(); end.run(); return; }
            snappingOverlay = finOv; finOv.animateTo(finRow, end);
        }

        private void moveRowAcross(int curIdx, int sibIdx) {
            if (selectedListContainer == null || curIdx < 0 || sibIdx < 0 || curIdx >= selectedListContainer.getChildCount()
                    || sibIdx >= selectedListContainer.getChildCount() || curIdx >= workingTokens.size() || sibIdx >= workingTokens.size()) return;
            View sib = selectedListContainer.getChildAt(sibIdx); if (sib == null) return;
            List<GboardSymbolFooterOrderReorderAnimator.RowPosition> prev = reorderAnimator.capture(selectedListContainer, draggingRow);
            selectedListContainer.removeViewAt(sibIdx); selectedListContainer.addView(sib, curIdx);
            Collections.swap(workingTokens, curIdx, sibIdx);
            reorderAnimator.animateToNewLayout(selectedListContainer, prev, draggingRow);
        }

        private int dp(int v) { return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, activity.getResources().getDisplayMetrics())); }

        private final class HandleTouchListener implements View.OnTouchListener {
            private final View rowView; private float downRawX, downRawY;
            HandleTouchListener(View rowView) { this.rowView = rowView; }
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (v == null || e == null) return false;
                return switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> { downRawX = e.getRawX(); downRawY = e.getRawY(); if (draggingRow != null) yield false; v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); startDrag(rowView, downRawY); yield true; }
                    case MotionEvent.ACTION_MOVE -> { if (draggingRow == rowView) { updateDrag(e.getRawY()); yield true; } yield Math.abs(e.getRawX() - downRawX) <= touchSlop && Math.abs(e.getRawY() - downRawY) <= touchSlop; }
                    case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { if (draggingRow == rowView) { finishDrag(true); yield true; } yield false; }
                    default -> false;
                };
            }
        }
    }

    private static Drawable rippleBox(int fill, int stroke, int strokeW, int rad, int ripple) {
        GradientDrawable c = new GradientDrawable(); c.setShape(GradientDrawable.RECTANGLE); c.setColor(fill); c.setCornerRadius(rad);
        if (strokeW > 0 && stroke != Color.TRANSPARENT) c.setStroke(strokeW, stroke);
        GradientDrawable m = new GradientDrawable(); m.setShape(GradientDrawable.RECTANGLE); m.setColor(Color.WHITE); m.setCornerRadius(rad);
        return new RippleDrawable(ColorStateList.valueOf(ripple), c, m);
    }
}
