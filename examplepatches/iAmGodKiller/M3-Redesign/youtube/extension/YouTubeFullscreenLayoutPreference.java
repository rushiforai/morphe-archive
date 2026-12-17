package app.morphe.extension.youtube.patches.fullscreen;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.preference.Preference;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.preference.SettingPreference;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.youtube.patches.fullscreen.YouTubeFullscreenLayoutModel.ElementId;
import app.morphe.extension.youtube.patches.fullscreen.YouTubeFullscreenLayoutModel.Zone;

/**
 * Interactive visual layout preference for "Fullscreen player layout".
 * Displays a live 16:9 miniature preview card directly inside Morphe settings and opens a
 * full-featured 7-zone drag-and-drop designer dialog on tap.
 */
@SuppressWarnings({"unused", "deprecation"})
public class YouTubeFullscreenLayoutPreference extends Preference implements SettingPreference {

    private static final int COLOR_CANVAS_BG = 0xFF13161B;
    private static final int COLOR_CANVAS_BORDER = 0x44FFFFFF;
    private static final int COLOR_ZONE_FILL = 0x1AFFFFFF;
    private static final int COLOR_ZONE_ACTIVE_FILL = 0x383EA6FF;
    private static final int COLOR_ZONE_ACTIVE_STROKE = 0xFF3EA6FF;
    private static final int COLOR_SEEKBAR = 0xFFFF1E38;
    private static final int COLOR_SELECT_STROKE = 0xFFFFFFFF;
    private static final int COLOR_ACCENT = 0xFF3EA6FF;

    private static final int COLOR_CAT_TRANSPORT = 0xFFE53935;
    private static final int COLOR_CAT_HEADING = 0xFF00897B;
    private static final int COLOR_CAT_TOP_RIGHT = 0xFF3949AB;
    private static final int COLOR_CAT_SEEKBAR = 0xFFEF6C00;
    private static final int COLOR_CAT_BOTTOM = 0xFF8E24AA;

    @Nullable
    private MiniLayoutPreviewView miniPreview;
    @Nullable
    private TextView cardTitleView;
    @Nullable
    private TextView cardSummaryView;
    @Nullable
    private LinearLayout cardRoot;

    public YouTubeFullscreenLayoutPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public YouTubeFullscreenLayoutPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public YouTubeFullscreenLayoutPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public YouTubeFullscreenLayoutPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        setPersistent(false);
        setSelectable(true);
    }

    @Override
    protected void onAttachedToHierarchy(PreferenceManager preferenceManager) {
        super.onAttachedToHierarchy(preferenceManager);
        updateFromSetting();
    }

    @SuppressLint("MissingSuperCall")
    @Override
    protected View onCreateView(ViewGroup parent) {
        Context context = getContext();
        int fg = ThemeUtils.getAppForegroundColor();

        cardRoot = new LinearLayout(context);
        cardRoot.setOrientation(LinearLayout.VERTICAL);
        cardRoot.setPadding(dp(context, 16), dp(context, 12), dp(context, 16), dp(context, 14));

        cardTitleView = new TextView(context);
        cardTitleView.setTextColor(fg);
        cardTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        cardTitleView.setTypeface(Typeface.DEFAULT_BOLD);
        cardRoot.addView(cardTitleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        cardSummaryView = new TextView(context);
        cardSummaryView.setTextColor(fg);
        cardSummaryView.setAlpha(0.75f);
        cardSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sumLp.topMargin = dp(context, 3);
        sumLp.bottomMargin = dp(context, 10);
        cardRoot.addView(cardSummaryView, sumLp);

        miniPreview = new MiniLayoutPreviewView(context);
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 146));
        cardRoot.addView(miniPreview, previewLp);

        bindCardViews();
        return cardRoot;
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        bindCardViews();
    }

    @Override
    public void updateFromSetting() {
        try {
            boolean available = YouTubeAddonSettings.FULLSCREEN_LAYOUT_DATA.isAvailable();
            setEnabled(available);
            YouTubeFullscreenLayoutModel model = YouTubeFullscreenLayoutModel.load();
            int customized = model.countCustomizedItems();
            int hiddenCount = model.getHiddenElements().size();

            if (!available) {
                setSummary("Enable 'Fullscreen player layout' above to customize and rearrange fullscreen controls.");
            } else if (customized == 0) {
                setSummary("Tap to open 7-zone designer (Default layout, 16 controls)");
            } else {
                setSummary("Tap to edit layout (" + customized + " customized, " + hiddenCount + " hidden)");
            }
            bindCardViews();
        } catch (Exception ex) {
            Logger.printException(() -> "YouTubeFullscreenLayoutPreference.updateFromSetting failure", ex);
        }
    }

    private void bindCardViews() {
        if (cardTitleView != null) {
            CharSequence t = getTitle();
            cardTitleView.setText(t != null ? t : "Visual fullscreen layout designer");
        }
        if (cardSummaryView != null) {
            CharSequence s = getSummary();
            cardSummaryView.setText(s != null ? s : "");
        }
        if (cardRoot != null) {
            cardRoot.setAlpha(isEnabled() ? 1.0f : 0.45f);
        }
        if (miniPreview != null) {
            miniPreview.setModel(YouTubeFullscreenLayoutModel.load());
        }
    }

    @Override
    protected void onClick() {
        try {
            Context context = getContext();
            if (context == null || !isEnabled()) {
                return;
            }
            showDesignerDialog(context);
        } catch (Exception ex) {
            Logger.printException(() -> "YouTubeFullscreenLayoutPreference.onClick failure", ex);
        }
    }

    // -------------------------------------------------------------------------
    // Interactive 7-Zone Designer Dialog
    // -------------------------------------------------------------------------

    private void showDesignerDialog(Context context) {
        final YouTubeFullscreenLayoutModel working = YouTubeFullscreenLayoutModel.parse(
                YouTubeFullscreenLayoutModel.load().serialize());
        final ElementId[] selected = {ElementId.PLAY_PAUSE};

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, dp(context, 4), 0, dp(context, 4));

        // 1. Instruction & Presets strip
        TextView hint = new TextView(context);
        hint.setText("Drag any button across the 7 zones, or tap an element below to move, reorder, or hide it.");
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        hint.setTextColor(ThemeUtils.getDialogSecondaryTextColor());
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.bottomMargin = dp(context, 8);
        root.addView(hint, hintLp);

        HorizontalScrollView presetScroll = new HorizontalScrollView(context);
        presetScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout presetRow = new LinearLayout(context);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        presetScroll.addView(presetRow);
        LinearLayout.LayoutParams presetLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        presetLp.bottomMargin = dp(context, 8);
        root.addView(presetScroll, presetLp);

        // 2. Interactive Drag-and-Drop 16:9 Canvas
        InteractiveDesignerCanvas canvasView = new InteractiveDesignerCanvas(context, working, selected);
        LinearLayout.LayoutParams canvasLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 256));
        canvasLp.bottomMargin = dp(context, 10);
        root.addView(canvasView, canvasLp);

        // 3. Selected Element Inspector Card
        LinearLayout inspectorCard = new LinearLayout(context);
        inspectorCard.setOrientation(LinearLayout.VERTICAL);
        inspectorCard.setPadding(dp(context, 10), dp(context, 10), dp(context, 10), dp(context, 10));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(dp(context, 12));
        cardBg.setColor(0x16808080);
        cardBg.setStroke(dp(context, 1), 0x33808080);
        inspectorCard.setBackground(cardBg);
        LinearLayout.LayoutParams inspLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inspLp.bottomMargin = dp(context, 10);
        root.addView(inspectorCard, inspLp);

        TextView selectedHeader = new TextView(context);
        selectedHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        selectedHeader.setTypeface(Typeface.DEFAULT_BOLD);
        selectedHeader.setTextColor(ThemeUtils.getDialogTextColor());
        inspectorCard.addView(selectedHeader, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout actionBtnsRow = new LinearLayout(context);
        actionBtnsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actionRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionRowLp.topMargin = dp(context, 8);
        actionRowLp.bottomMargin = dp(context, 8);
        inspectorCard.addView(actionBtnsRow, actionRowLp);

        TextView btnLeft = makeChipButton(context, "<- Left");
        TextView btnRight = makeChipButton(context, "Right ->");
        TextView btnToggleVis = makeChipButton(context, "Hide");
        actionBtnsRow.addView(btnLeft, weightedRowLp(context, 1f, 6));
        actionBtnsRow.addView(btnRight, weightedRowLp(context, 1f, 6));
        actionBtnsRow.addView(btnToggleVis, weightedRowLp(context, 1f, 0));

        TextView moveZoneLabel = new TextView(context);
        moveZoneLabel.setText("Quick move selected to zone:");
        moveZoneLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        moveZoneLabel.setTextColor(ThemeUtils.getDialogSecondaryTextColor());
        inspectorCard.addView(moveZoneLabel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        HorizontalScrollView zoneScroll = new HorizontalScrollView(context);
        zoneScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout zoneRow = new LinearLayout(context);
        zoneRow.setOrientation(LinearLayout.HORIZONTAL);
        zoneScroll.addView(zoneRow);
        LinearLayout.LayoutParams zoneRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        zoneRowLp.topMargin = dp(context, 5);
        inspectorCard.addView(zoneScroll, zoneRowLp);

        Map<Zone, TextView> zoneButtons = new EnumMap<>(Zone.class);

        // 4. Hidden Elements Tray
        TextView hiddenTitle = new TextView(context);
        hiddenTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        hiddenTitle.setTextColor(ThemeUtils.getDialogSecondaryTextColor());
        root.addView(hiddenTitle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        HorizontalScrollView hiddenScroll = new HorizontalScrollView(context);
        hiddenScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout hiddenRow = new LinearLayout(context);
        hiddenRow.setOrientation(LinearLayout.HORIZONTAL);
        hiddenScroll.addView(hiddenRow);
        LinearLayout.LayoutParams hiddenScrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hiddenScrollLp.topMargin = dp(context, 4);
        root.addView(hiddenScroll, hiddenScrollLp);

        Runnable syncUi = new Runnable() {
            @Override
            public void run() {
                ElementId sel = selected[0];
                Zone curZone = working.getZoneOf(sel);
                boolean isHidden = working.isHidden(sel);

                selectedHeader.setText(sel.displayName + "  [" + curZone.label + "]"
                        + (isHidden ? "  (Hidden)" : "  (Visible)"));
                btnToggleVis.setText(isHidden ? "Show" : "Hide");
                styleActionChip(context, btnToggleVis, isHidden ? 0xFF2E7D32 : 0xFFC62828, true);

                List<ElementId> zoneItems = working.getZoneElements(curZone);
                int idx = zoneItems.indexOf(sel);
                boolean canLeft = idx > 0;
                boolean canRight = idx >= 0 && idx < zoneItems.size() - 1;
                btnLeft.setAlpha(canLeft ? 1f : 0.4f);
                btnLeft.setEnabled(canLeft);
                btnRight.setAlpha(canRight ? 1f : 0.4f);
                btnRight.setEnabled(canRight);

                for (Map.Entry<Zone, TextView> entry : zoneButtons.entrySet()) {
                    boolean active = entry.getKey() == curZone;
                    styleActionChip(context, entry.getValue(),
                            active ? COLOR_ACCENT : 0x26808080, active);
                }

                // Rebuild hidden tray
                hiddenRow.removeAllViews();
                List<ElementId> hiddenList = working.getHiddenElements();
                if (hiddenList.isEmpty()) {
                    hiddenTitle.setText("Hidden elements: None");
                    hiddenScroll.setVisibility(View.GONE);
                } else {
                    hiddenTitle.setText("Hidden elements (tap to restore & select):");
                    hiddenScroll.setVisibility(View.VISIBLE);
                    for (int i = 0; i < hiddenList.size(); i++) {
                        ElementId hidId = hiddenList.get(i);
                        TextView hChip = makeChipButton(context, "+ " + hidId.displayName);
                        styleActionChip(context, hChip, getCategoryColor(hidId), true);
                        hChip.setOnClickListener(v -> {
                            working.setHidden(hidId, false);
                            selected[0] = hidId;
                            canvasView.refreshLayout();
                            this.run();
                        });
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        lp.setMarginEnd(dp(context, 6));
                        hiddenRow.addView(hChip, lp);
                    }
                }
                canvasView.invalidate();
            }
        };

        // Wire preset buttons
        addPresetButton(context, presetRow, "Default", () -> {
            copyModelState(YouTubeFullscreenLayoutModel.createDefault(), working);
            canvasView.refreshLayout();
            syncUi.run();
        });
        addPresetButton(context, presetRow, "Play + Title Bottom", () -> {
            copyModelState(YouTubeFullscreenLayoutModel.createPresetPlayTitleBottom(), working);
            selected[0] = ElementId.PLAY_PAUSE;
            canvasView.refreshLayout();
            syncUi.run();
        });
        addPresetButton(context, presetRow, "Cinema Bottom", () -> {
            copyModelState(YouTubeFullscreenLayoutModel.createPresetCinemaBottom(), working);
            selected[0] = ElementId.TITLE;
            canvasView.refreshLayout();
            syncUi.run();
        });

        // Wire inspector buttons
        styleActionChip(context, btnLeft, 0x26808080, false);
        styleActionChip(context, btnRight, 0x26808080, false);
        btnLeft.setOnClickListener(v -> {
            working.shiftWithinZone(selected[0], -1);
            canvasView.refreshLayout();
            syncUi.run();
        });
        btnRight.setOnClickListener(v -> {
            working.shiftWithinZone(selected[0], 1);
            canvasView.refreshLayout();
            syncUi.run();
        });
        btnToggleVis.setOnClickListener(v -> {
            ElementId sel = selected[0];
            working.setHidden(sel, !working.isHidden(sel));
            canvasView.refreshLayout();
            syncUi.run();
        });

        // Wire 7 zone buttons
        for (Zone z : Zone.values()) {
            TextView zBtn = makeChipButton(context, z.label);
            zoneButtons.put(z, zBtn);
            zBtn.setOnClickListener(v -> {
                working.setHidden(selected[0], false);
                working.move(selected[0], z, null);
                canvasView.refreshLayout();
                syncUi.run();
            });
            LinearLayout.LayoutParams zLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            zLp.setMarginEnd(dp(context, 6));
            zoneRow.addView(zBtn, zLp);
        }

        canvasView.setOnChangedListener(syncUi);
        syncUi.run();

        new CustomDialog.Builder(context)
                .setTitle("Fullscreen layout designer")
                .addScrollableContent(root)
                .setOkButton("Apply", () -> {
                    saveModelAndRefresh(working);
                    updateFromSetting();
                })
                .setCancelButton()
                .setNeutralButton("Reset", () -> {
                    copyModelState(YouTubeFullscreenLayoutModel.createDefault(), working);
                    canvasView.refreshLayout();
                    syncUi.run();
                })
                .keepOpenOnNeutralClick()
                .show();
    }

    private static void saveModelAndRefresh(YouTubeFullscreenLayoutModel model) {
        boolean hideChannel = model.isHidden(ElementId.CHANNEL);
        if (YouTubeAddonSettings.FULLSCREEN_LAYOUT_HIDE_CHANNEL.get() != hideChannel) {
            YouTubeAddonSettings.FULLSCREEN_LAYOUT_HIDE_CHANNEL.save(hideChannel);
        }
        YouTubeAddonSettings.FULLSCREEN_LAYOUT_DATA.save(model.serialize());
        YouTubeFullscreenLayoutHelper.refreshFromSettings();
    }

    private static void copyModelState(
            YouTubeFullscreenLayoutModel src,
            YouTubeFullscreenLayoutModel dst
    ) {
        YouTubeFullscreenLayoutModel parsed = YouTubeFullscreenLayoutModel.parse(src.serialize());
        for (ElementId id : ElementId.values()) {
            dst.setHidden(id, parsed.isHidden(id));
        }
        for (Zone z : Zone.values()) {
            List<ElementId> list = parsed.getZoneElements(z);
            for (int i = 0; i < list.size(); i++) {
                dst.move(list.get(i), z, null);
            }
        }
    }

    private void addPresetButton(
            Context context,
            LinearLayout row,
            String label,
            Runnable onClick
    ) {
        TextView btn = makeChipButton(context, label);
        styleActionChip(context, btn, 0x263EA6FF, false);
        btn.setTextColor(COLOR_ACCENT);
        btn.setOnClickListener(v -> onClick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(context, 6));
        row.addView(btn, lp);
    }

    private static TextView makeChipButton(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(dp(context, 10), dp(context, 7), dp(context, 10), dp(context, 7));
        return tv;
    }

    private static void styleActionChip(Context context, TextView tv, int bgColor, boolean brightText) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(context, 8));
        bg.setColor(bgColor);
        tv.setBackground(bg);
        tv.setTextColor(brightText ? Color.WHITE : ThemeUtils.getDialogTextColor());
    }

    private static LinearLayout.LayoutParams weightedRowLp(Context context, float weight, int endMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
        if (endMarginDp > 0) {
            lp.setMarginEnd(dp(context, endMarginDp));
        }
        return lp;
    }

    private static int getCategoryColor(ElementId id) {
        return switch (id) {
            case PLAY_PAUSE, PREV_NEXT -> COLOR_CAT_TRANSPORT;
            case COLLAPSE, TITLE, CHANNEL -> COLOR_CAT_HEADING;
            case MORPHE_TOP, CAST, AUTOPLAY, CAPTIONS, SETTINGS -> COLOR_CAT_TOP_RIGHT;
            case TIMESTAMP, CHAPTER -> COLOR_CAT_SEEKBAR;
            case ACTION_BAR, MORE_VIDEOS, MORPHE_BOTTOM, FULLSCREEN -> COLOR_CAT_BOTTOM;
        };
    }

    // -------------------------------------------------------------------------
    // Shared 7-zone geometry helper & chip hit-box list
    // -------------------------------------------------------------------------

    private static final class ChipBox {
        final ElementId id;
        final Zone zone;
        final RectF rect = new RectF();

        ChipBox(ElementId id, Zone zone, float l, float t, float r, float b) {
            this.id = id;
            this.zone = zone;
            this.rect.set(l, t, r, b);
        }
    }

    private static void computeZoneRects(
            float width,
            float height,
            float padPx,
            Map<Zone, RectF> out
    ) {
        float w = Math.max(1f, width - padPx * 2f);
        float h = Math.max(1f, height - padPx * 2f);
        float x0 = padPx;
        float y0 = padPx;
        float halfGap = padPx * 0.45f;
        float midX = x0 + w / 2f;

        float rowGap = padPx * 0.4f;
        float topH = h * 0.25f;
        float centerH = h * 0.22f;
        float aboveH = h * 0.20f;
        float seekBandH = Math.max(6f, h * 0.045f);
        float bottomY = y0 + topH + rowGap + centerH + rowGap + aboveH + seekBandH;
        float bottomH = Math.max(20f, (y0 + h) - bottomY);

        out.get(Zone.TOP_LEFT).set(x0, y0, midX - halfGap, y0 + topH);
        out.get(Zone.TOP_RIGHT).set(midX + halfGap, y0, x0 + w, y0 + topH);
        out.get(Zone.CENTER).set(x0, y0 + topH + rowGap, x0 + w, y0 + topH + rowGap + centerH);
        float aboveY = y0 + topH + rowGap + centerH + rowGap;
        out.get(Zone.ABOVE_LEFT).set(x0, aboveY, midX - halfGap, aboveY + aboveH);
        out.get(Zone.ABOVE_RIGHT).set(midX + halfGap, aboveY, x0 + w, aboveY + aboveH);
        out.get(Zone.BOTTOM_LEFT).set(x0, bottomY, midX - halfGap, bottomY + bottomH);
        out.get(Zone.BOTTOM_RIGHT).set(midX + halfGap, bottomY, x0 + w, bottomY + bottomH);
    }

    private static void layoutZoneChips(
            YouTubeFullscreenLayoutModel model,
            Map<Zone, RectF> zoneRects,
            Paint chipTextPaint,
            float chipH,
            float chipPadH,
            float chipGap,
            boolean belowLabel,
            List<ChipBox> out
    ) {
        out.clear();
        for (Zone zone : Zone.values()) {
            RectF zr = zoneRects.get(zone);
            if (zr == null) continue;
            List<ElementId> visible = model.getVisibleZoneElements(zone);
            if (visible.isEmpty()) continue;

            float[] widths = new float[visible.size()];
            float totalW = 0f;
            for (int i = 0; i < visible.size(); i++) {
                float tw = chipTextPaint.measureText(visible.get(i).chipLabel);
                widths[i] = tw + chipPadH * 2f;
                totalW += widths[i];
                if (i > 0) totalW += chipGap;
            }

            // Shrink uniformly if zone has many items horizontally so every pill remains tappable.
            float maxZoneW = Math.max(20f, zr.width() - chipGap * 2f);
            float fitScale = totalW > maxZoneW ? (maxZoneW / totalW) : 1.0f;

            float usedTotalW = totalW * fitScale;
            float startX;
            if (zone.isCentered()) {
                startX = zr.centerX() - usedTotalW / 2f;
            } else if (zone.isRightAligned()) {
                startX = zr.right - chipGap - usedTotalW;
            } else {
                startX = zr.left + chipGap;
            }
            float cy = belowLabel ? (zr.top + zr.height() * 0.62f) : zr.centerY();
            float top = cy - chipH / 2f;
            float bottom = cy + chipH / 2f;

            float curX = startX;
            for (int i = 0; i < visible.size(); i++) {
                float cw = widths[i] * fitScale;
                out.add(new ChipBox(visible.get(i), zone, curX, top, curX + cw, bottom));
                curX += cw + chipGap * fitScale;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Embedded Miniature 16:9 Card Preview
    // -------------------------------------------------------------------------

    private static final class MiniLayoutPreviewView extends View {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint zonePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint seekPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chipTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Map<Zone, RectF> zoneRects = new EnumMap<>(Zone.class);
        private final List<ChipBox> chips = new ArrayList<>();
        private final RectF frameRect = new RectF();
        private YouTubeFullscreenLayoutModel model = YouTubeFullscreenLayoutModel.createDefault();

        MiniLayoutPreviewView(Context context) {
            super(context);
            for (Zone z : Zone.values()) {
                zoneRects.put(z, new RectF());
            }
            bgPaint.setColor(COLOR_CANVAS_BG);
            borderPaint.setColor(COLOR_CANVAS_BORDER);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dp(context, 1));

            zonePaint.setColor(0x12FFFFFF);
            seekPaint.setColor(COLOR_SEEKBAR);
            seekPaint.setStrokeWidth(dp(context, 2));

            chipTextPaint.setColor(Color.WHITE);
            chipTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
            chipTextPaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 9f, getResources().getDisplayMetrics()));
            chipTextPaint.setTextAlign(Paint.Align.CENTER);

            badgePaint.setColor(0xCCFFFFFF);
            badgePaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 9f, getResources().getDisplayMetrics()));
        }

        void setModel(YouTubeFullscreenLayoutModel model) {
            this.model = model;
            rebuildLayout();
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            rebuildLayout();
        }

        private void rebuildLayout() {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            Context ctx = getContext();
            computeZoneRects(w, h, dp(ctx, 8), zoneRects);
            layoutZoneChips(model, zoneRects, chipTextPaint,
                    dp(ctx, 18), dp(ctx, 5), dp(ctx, 3), false, chips);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Context ctx = getContext();
            float r = dp(ctx, 10);
            frameRect.set(1f, 1f, getWidth() - 1f, getHeight() - 1f);
            canvas.drawRoundRect(frameRect, r, r, bgPaint);
            canvas.drawRoundRect(frameRect, r, r, borderPaint);

            for (Zone z : Zone.values()) {
                RectF zr = zoneRects.get(z);
                if (zr != null) {
                    canvas.drawRoundRect(zr, dp(ctx, 5), dp(ctx, 5), zonePaint);
                }
            }

            // Seekbar line between ABOVE and BOTTOM rows
            RectF above = zoneRects.get(Zone.ABOVE_LEFT);
            RectF bottom = zoneRects.get(Zone.BOTTOM_LEFT);
            if (above != null && bottom != null) {
                float sy = (above.bottom + bottom.top) / 2f;
                float pad = dp(ctx, 10);
                float end = pad + (getWidth() - pad * 2f) * 0.42f;
                seekPaint.setColor(0x55FFFFFF);
                canvas.drawLine(pad, sy, getWidth() - pad, sy, seekPaint);
                seekPaint.setColor(COLOR_SEEKBAR);
                canvas.drawLine(pad, sy, end, sy, seekPaint);
                canvas.drawCircle(end, sy, dp(ctx, 3), seekPaint);
            }

            float cr = dp(ctx, 5);
            Paint.FontMetrics fm = chipTextPaint.getFontMetrics();
            float textOffset = -(fm.ascent + fm.descent) / 2f;
            for (int i = 0; i < chips.size(); i++) {
                ChipBox box = chips.get(i);
                chipPaint.setColor(getCategoryColor(box.id));
                canvas.drawRoundRect(box.rect, cr, cr, chipPaint);
                canvas.drawText(box.id.chipLabel, box.rect.centerX(), box.rect.centerY() + textOffset, chipTextPaint);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Full Interactive Drag-and-Drop Designer Canvas inside CustomDialog
    // -------------------------------------------------------------------------

    private static final class InteractiveDesignerCanvas extends View {
        private final YouTubeFullscreenLayoutModel model;
        private final ElementId[] selectedRef;
        @Nullable
        private Runnable onChanged;

        private final Map<Zone, RectF> zoneRects = new EnumMap<>(Zone.class);
        private final List<ChipBox> chips = new ArrayList<>();
        private final RectF frameRect = new RectF();
        private final RectF ghostRect = new RectF();

        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint zoneFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint zoneDashPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint zoneLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint seekPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chipFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chipStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chipTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint insertBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final int touchSlop;
        @Nullable
        private ElementId draggingId;
        private boolean isDragging;
        private float downX;
        private float downY;
        private float dragX;
        private float dragY;
        @Nullable
        private Zone hoverZone;
        @Nullable
        private ElementId hoverBefore;

        InteractiveDesignerCanvas(
                Context context,
                YouTubeFullscreenLayoutModel model,
                ElementId[] selectedRef
        ) {
            super(context);
            this.model = model;
            this.selectedRef = selectedRef;
            this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

            for (Zone z : Zone.values()) {
                zoneRects.put(z, new RectF());
            }

            bgPaint.setColor(COLOR_CANVAS_BG);
            zoneDashPaint.setStyle(Paint.Style.STROKE);
            zoneDashPaint.setStrokeWidth(dp(context, 1));
            zoneDashPaint.setPathEffect(new DashPathEffect(new float[]{dp(context, 4), dp(context, 3)}, 0));

            zoneLabelPaint.setColor(0x66FFFFFF);
            zoneLabelPaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 8.5f, getResources().getDisplayMetrics()));

            seekPaint.setStrokeWidth(dpF(context, 2.5f));

            chipStrokePaint.setStyle(Paint.Style.STROKE);
            chipStrokePaint.setStrokeWidth(dp(context, 2));
            chipStrokePaint.setColor(COLOR_SELECT_STROKE);

            chipTextPaint.setColor(Color.WHITE);
            chipTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
            chipTextPaint.setTextSize(TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 10.5f, getResources().getDisplayMetrics()));
            chipTextPaint.setTextAlign(Paint.Align.CENTER);

            insertBarPaint.setColor(COLOR_ACCENT);
            insertBarPaint.setStrokeWidth(dp(context, 3));
        }

        void setOnChangedListener(@Nullable Runnable r) {
            this.onChanged = r;
        }

        void refreshLayout() {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;
            Context ctx = getContext();
            computeZoneRects(w, h, dp(ctx, 10), zoneRects);
            layoutZoneChips(model, zoneRects, chipTextPaint,
                    dp(ctx, 24), dp(ctx, 7), dp(ctx, 4), true, chips);
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            refreshLayout();
        }

        @Override
        @SuppressLint("ClickableViewAccessibility")
        public boolean onTouchEvent(MotionEvent event) {
            float x = event.getX();
            float y = event.getY();
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    ChipBox hit = findChipAt(x, y);
                    if (hit != null) {
                        draggingId = hit.id;
                        selectedRef[0] = hit.id;
                        isDragging = false;
                        downX = x;
                        downY = y;
                        dragX = x;
                        dragY = y;
                        ViewParent p = getParent();
                        if (p != null) {
                            p.requestDisallowInterceptTouchEvent(true);
                        }
                        notifyChanged();
                        invalidate();
                        return true;
                    }
                    return false;
                }
                case MotionEvent.ACTION_MOVE: {
                    if (draggingId == null) return false;
                    dragX = x;
                    dragY = y;
                    if (!isDragging && Math.hypot(x - downX, y - downY) > touchSlop) {
                        isDragging = true;
                        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    }
                    if (isDragging) {
                        Zone nextZone = findClosestZone(x, y);
                        if (nextZone != hoverZone) {
                            hoverZone = nextZone;
                            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        }
                        hoverBefore = findInsertBefore(nextZone, x, draggingId);
                        invalidate();
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    ViewParent p = getParent();
                    if (p != null) {
                        p.requestDisallowInterceptTouchEvent(false);
                    }
                    if (draggingId != null && isDragging && hoverZone != null
                            && event.getActionMasked() == MotionEvent.ACTION_UP) {
                        model.setHidden(draggingId, false);
                        model.move(draggingId, hoverZone, hoverBefore);
                        selectedRef[0] = draggingId;
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        refreshLayout();
                        notifyChanged();
                    }
                    draggingId = null;
                    isDragging = false;
                    hoverZone = null;
                    hoverBefore = null;
                    invalidate();
                    return true;
                }
                default:
                    return super.onTouchEvent(event);
            }
        }

        @Nullable
        private ChipBox findChipAt(float x, float y) {
            float slop = dp(getContext(), 6);
            for (int i = chips.size() - 1; i >= 0; i--) {
                ChipBox b = chips.get(i);
                if (x >= b.rect.left - slop && x <= b.rect.right + slop
                        && y >= b.rect.top - slop && y <= b.rect.bottom + slop) {
                    return b;
                }
            }
            return null;
        }

        @NonNull
        private Zone findClosestZone(float x, float y) {
            Zone best = Zone.CENTER;
            float bestDist = Float.MAX_VALUE;
            for (Zone z : Zone.values()) {
                RectF r = zoneRects.get(z);
                if (r == null) continue;
                if (r.contains(x, y)) {
                    return z;
                }
                float dx = Math.max(0f, Math.max(r.left - x, x - r.right));
                float dy = Math.max(0f, Math.max(r.top - y, y - r.bottom));
                float d = dx * dx + dy * dy;
                if (d < bestDist) {
                    bestDist = d;
                    best = z;
                }
            }
            return best;
        }

        @Nullable
        private ElementId findInsertBefore(Zone zone, float x, ElementId dragged) {
            for (int i = 0; i < chips.size(); i++) {
                ChipBox b = chips.get(i);
                if (b.zone != zone || b.id == dragged) continue;
                if (x < b.rect.centerX()) {
                    return b.id;
                }
            }
            return null;
        }

        private void notifyChanged() {
            if (onChanged != null) {
                onChanged.run();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Context ctx = getContext();
            float outerR = dp(ctx, 12);
            frameRect.set(1f, 1f, getWidth() - 1f, getHeight() - 1f);
            canvas.drawRoundRect(frameRect, outerR, outerR, bgPaint);

            // Zones
            float zrRadius = dp(ctx, 7);
            for (Zone z : Zone.values()) {
                RectF zr = zoneRects.get(z);
                if (zr == null) continue;
                boolean isTarget = isDragging && hoverZone == z;
                zoneFillPaint.setColor(isTarget ? COLOR_ZONE_ACTIVE_FILL : COLOR_ZONE_FILL);
                zoneDashPaint.setColor(isTarget ? COLOR_ZONE_ACTIVE_STROKE : 0x33FFFFFF);
                canvas.drawRoundRect(zr, zrRadius, zrRadius, zoneFillPaint);
                canvas.drawRoundRect(zr, zrRadius, zrRadius, zoneDashPaint);
                canvas.drawText(z.label, zr.left + dp(ctx, 6), zr.top + dp(ctx, 11), zoneLabelPaint);
            }

            // Seekbar preview between Above and Bottom zones
            RectF above = zoneRects.get(Zone.ABOVE_LEFT);
            RectF bottom = zoneRects.get(Zone.BOTTOM_LEFT);
            if (above != null && bottom != null) {
                float sy = (above.bottom + bottom.top) / 2f;
                float pad = dp(ctx, 12);
                float end = pad + (getWidth() - pad * 2f) * 0.45f;
                seekPaint.setColor(0x55FFFFFF);
                canvas.drawLine(pad, sy, getWidth() - pad, sy, seekPaint);
                seekPaint.setColor(COLOR_SEEKBAR);
                canvas.drawLine(pad, sy, end, sy, seekPaint);
                canvas.drawCircle(end, sy, dpF(ctx, 4.5f), seekPaint);
            }

            // Chips
            float cr = dp(ctx, 7);
            Paint.FontMetrics fm = chipTextPaint.getFontMetrics();
            float textOff = -(fm.ascent + fm.descent) / 2f;

            for (int i = 0; i < chips.size(); i++) {
                ChipBox b = chips.get(i);
                boolean isDraggedItem = isDragging && b.id == draggingId;
                chipFillPaint.setColor(getCategoryColor(b.id));
                chipFillPaint.setAlpha(isDraggedItem ? 90 : 255);
                canvas.drawRoundRect(b.rect, cr, cr, chipFillPaint);

                if (b.id == selectedRef[0] && !isDraggedItem) {
                    canvas.drawRoundRect(b.rect, cr, cr, chipStrokePaint);
                }
                chipTextPaint.setAlpha(isDraggedItem ? 110 : 255);
                canvas.drawText(b.id.chipLabel, b.rect.centerX(), b.rect.centerY() + textOff, chipTextPaint);
            }
            chipFillPaint.setAlpha(255);
            chipTextPaint.setAlpha(255);

            // Insertion bar & floating dragged chip
            if (isDragging && draggingId != null && hoverZone != null) {
                RectF zr = zoneRects.get(hoverZone);
                if (zr != null) {
                    float barX = resolveInsertionBarX(hoverZone, zr, hoverBefore, draggingId, ctx);
                    canvas.drawLine(barX, zr.top + dp(ctx, 6), barX, zr.bottom - dp(ctx, 6), insertBarPaint);
                }
                float gw = chipTextPaint.measureText(draggingId.chipLabel) + dp(ctx, 20);
                float gh = dp(ctx, 28);
                ghostRect.set(dragX - gw / 2f, dragY - gh / 2f, dragX + gw / 2f, dragY + gh / 2f);
                chipFillPaint.setColor(getCategoryColor(draggingId));
                canvas.drawRoundRect(ghostRect, cr, cr, chipFillPaint);
                canvas.drawRoundRect(ghostRect, cr, cr, chipStrokePaint);
                canvas.drawText(draggingId.chipLabel, ghostRect.centerX(), ghostRect.centerY() + textOff, chipTextPaint);
            }
        }

        private float resolveInsertionBarX(
                Zone zone,
                RectF zr,
                @Nullable ElementId before,
                ElementId dragged,
                Context ctx
        ) {
            if (before != null) {
                for (int i = 0; i < chips.size(); i++) {
                    ChipBox b = chips.get(i);
                    if (b.id == before && b.zone == zone) {
                        return b.rect.left - dp(ctx, 2);
                    }
                }
            }
            ChipBox lastInZone = null;
            for (int i = 0; i < chips.size(); i++) {
                ChipBox b = chips.get(i);
                if (b.zone == zone && b.id != dragged) {
                    lastInZone = b;
                }
            }
            if (lastInZone != null) {
                return lastInZone.rect.right + dp(ctx, 2);
            }
            if (zone.isCentered()) return zr.centerX();
            return zone.isRightAligned() ? zr.right - dp(ctx, 8) : zr.left + dp(ctx, 8);
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(dpF(context, value));
    }

    private static float dpF(Context context, float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }
}
