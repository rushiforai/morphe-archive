package app.yydarlinker.aicaptions.overlay;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.icu.text.BreakIterator;
import android.text.Layout;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import app.yydarlinker.aicaptions.CaptionDisplayPage;
import app.yydarlinker.aicaptions.CaptionLinePlan;
import app.yydarlinker.aicaptions.CaptionPresentationBudget;
import app.yydarlinker.aicaptions.CaptionLanguageProfile;
import app.yydarlinker.aicaptions.CaptionRenderSpec;
import app.yydarlinker.aicaptions.appearance.CaptionAppearancePainter;
import app.yydarlinker.aicaptions.settings.CaptionTextResolver;
import app.yydarlinker.aicaptions.appearance.MorpheCaptionStyleMirror;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance;
import app.yydarlinker.aicaptions.appearance.ResolvedCaptionAppearance.Row;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

/** Draws the same Layout verified at page commit, within the overlay's whole-view transition. */
final class CaptionStyledView extends TextView {
    private final CaptionAppearancePainter painter;
    private final GradientDrawable fallback = new GradientDrawable();
    private BilingualStyle bilingualStyle;
    private Layout committedSource, primary, secondary, secondaryTwo, secondaryOne, inkPrimary;
    private String shapedText = "";
    private int gap;
    private float inkLeft, inkRight;
    private boolean bilingualVisible;
    private boolean bilingualPrimaryFits;
    private Row official;
    private CaptionDisplayPage plannedPage;
    private long committedVisit;
    private String committedLanguage, committedId, committedText;

    CaptionDisplayPage heldPage(long visit, String language, String id, String text, long at) {
        return plannedPage != null && committedVisit == visit && language.equals(committedLanguage)
                && id.equals(committedId) && text.equals(committedText) && plannedPage.contains(at)
                ? plannedPage : null;
    }
    private CaptionPresentationBudget secondaryBudget;
    private int plannedWidth, reserve;
    private float stackSpace;

    CaptionStyledView(Context context) {
        super(context);
        float density = getResources().getDisplayMetrics().density;
        painter = new CaptionAppearancePainter(density);
        fallback.setCornerRadius(Math.round(4 * density));
    }

    void appearance(Row style, int fallbackAlpha) {
        official = style;
        fallback.setColor(fallbackAlpha << 24);
        invalidate();
    }

    @Override
    public void scrollTo(int x, int y) {
        super.scrollTo(0, 0);
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) MorpheCaptionStyleMirror.get(getContext()).refresh();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Layout layout = getLayout();
        if (layout == null || getText().length() == 0) return;
        if (official != null) {
            int save = canvas.save();
            float extra = (getHeight() - getCompoundPaddingTop() - getCompoundPaddingBottom()
                    - layout.getHeight()) / 2f;
            canvas.translate(getCompoundPaddingLeft(), getCompoundPaddingTop() + Math.max(0, (int) extra));
            painter.draw(canvas, layout, official);
            canvas.restoreToCount(save);
            return;
        }
        float content = 0;
        for (int line = 0; line < layout.getLineCount(); line++)
            content = Math.max(content, layout.getLineWidth(line));
        float width = Math.min(getWidth(), content + getPaddingLeft() + getPaddingRight());
        float left = (getWidth() - width) / 2f;
        fallback.setBounds(Math.round(left), 0, Math.round(left + width), getHeight());
        fallback.draw(canvas);
        super.onDraw(canvas);
    }

    boolean prepareBilingual(int maximumWidth, String text, String language,
            CaptionRenderSpec primarySpec, ResolvedCaptionAppearance appearance,
            Typeface primaryFont, Typeface secondaryFont) {
        Layout committed = getLayout();
        if (committed == null || committed.getText().length() == 0 || text.isBlank()) {
            return removeBilingual();
        }
        BilingualStyle next = new BilingualStyle(maximumWidth, language, primarySpec,
                appearance, primaryFont, secondaryFont);
        boolean shapePrimary = committedSource != committed || !Objects.equals(bilingualStyle, next);
        if (shapePrimary) {
            committedSource = committed;
            bilingualStyle = next;
            float size = committed.getPaint().getTextSize() * appearance.bilingual().scale()
                    / appearance.single().scale();
            var spec = primarySpec.withTypeface(primaryFont);
            primary = shapePrimary(committed, maximumWidth, size, spec);
            if (primary == committed) {
                // Keep the accepted page and its timing. Shape its text in the current profile.
                primary = spec.layout(committed.getText().toString(), size, maximumWidth);
            }
            gap = appearance.gapPx(getResources().getDisplayMetrics().density, primary.getPaint().getTextSize());
        }
        if (shapePrimary || !shapedText.equals(text)) {
            shapedText = text;
            String flat = text.replaceAll("[\\s\\p{Z}]+", " ").trim();
            float base = committed.getPaint().getTextSize() / appearance.single().scale();
            int scale = appearance.bilingual().secondaryScale();
            float size = base * (scale < 0 ? appearance.bilingual().scale() : scale);
            var spec = new CaptionRenderSpec(language, CaptionLanguageProfile.fromCode(language),
                    false).withTypeface(secondaryFont);
            secondaryTwo = shapeAuxiliary(flat, spec, size, maximumWidth, 2);
            secondaryOne = secondaryTwo.getLineCount() == 1 ? secondaryTwo
                    : shapeAuxiliary(flat, spec, size, maximumWidth, 1);
            secondary = null;
            return true;
        }
        return false;
    }

    boolean preparePlannedBilingual(long visit, String language, String id, String text,
            CaptionDisplayPage page, CaptionPresentationBudget budget,
            ResolvedCaptionAppearance appearance) {
        Layout committed = getLayout();
        if (committed == null || committed.getText().length() == 0) return removeBilingual();
        committedVisit = visit;
        committedLanguage = language;
        committedId = page == null ? null : id;
        committedText = page == null ? null : text;
        // Keep the measured layout paired with the page while a replacement is being planned.
        if (page != null && page == plannedPage) budget = secondaryBudget;
        boolean changed = primary != committed || !Objects.equals(secondaryBudget, budget);
        primary = committed;
        plannedWidth = budget.width;
        var style = new BilingualStyle(budget.width, budget.renderSpec.targetCode,
                null, appearance, null, null);
        changed |= !style.equals(bilingualStyle);
        bilingualStyle = style;
        gap = appearance.gapPx(getResources().getDisplayMetrics().density, primary.getPaint().getTextSize());
        if (changed || plannedPage != page) {
            if (!Objects.equals(secondaryBudget, budget) || plannedPage != page) {
                secondaryBudget = budget;
                plannedPage = page;
                var spec = budget.renderSpec;
                var metrics = spec.paint(budget.preferredPx).getFontMetricsInt();
                reserve = 2 * (metrics.bottom - metrics.top);
                shapedText = page == null ? "" : page.linePlan.displayText();
                secondaryTwo = page == null ? null : spec.layout(shapedText, budget.preferredPx, budget.width);
                secondaryOne = secondaryTwo;
                if (secondaryTwo != null && secondaryTwo.getLineCount() > 1) {
                    int end = secondaryTwo.getLineVisibleEnd(0);
                    secondaryOne = spec.layout(shapedText.substring(0, end), budget.preferredPx, budget.width);
                }
            }
            return true;
        }
        return false;
    }

    int auxiliaryLines() { return secondary == null ? 0 : secondary.getLineCount(); }

    boolean removeBilingual() {
        boolean changed = bilingualVisible || bilingualPrimaryFits;
        bilingualVisible = false;
        bilingualPrimaryFits = false;
        bilingualStyle = null;
        committedSource = primary = secondary = secondaryTwo = secondaryOne = inkPrimary = null;
        shapedText = "";
        plannedPage = null;
        committedLanguage = committedId = committedText = null;
        secondaryBudget = null;
        plannedWidth = reserve = 0;
        return changed;
    }

    boolean setBilingualSpace(float available, float scale) {
        stackSpace = available / Math.max(.01f, scale);
        Layout chosen = fitAuxiliary(available, scale);
        boolean changed = secondary != chosen || primary != inkPrimary;
        inkPrimary = primary;
        boolean primaryFits = primary != null
                && (primary.getHeight() + getPaddingTop() + getPaddingBottom()) * scale <= available;
        changed |= bilingualPrimaryFits != primaryFits;
        bilingualPrimaryFits = primaryFits;
        secondary = chosen;
        bilingualVisible = chosen != null;
        if (changed && primaryFits) {
            inkLeft = inkRight = 0;
            includeInk(primary);
            if (secondary != null) includeInk(secondary);
        }
        return changed;
    }

    boolean bilingualFitChanged(float available, float scale) {
        return secondary != fitAuxiliary(available, scale);
    }

    private Layout fitAuxiliary(float available, float scale) {
        if (secondaryTwo == null) return null;
        int fixed = primary.getHeight() + gap + getPaddingTop() + getPaddingBottom();
        if (fitsAuxiliary(secondaryTwo, fixed, available, scale)) return secondaryTwo;
        return fitsAuxiliary(secondaryOne, fixed, available, scale) ? secondaryOne : null;
    }

    private static boolean fitsAuxiliary(Layout row, int fixed, float available, float scale) {
        return row.getText().length() != 0 && (fixed + row.getHeight()) * scale <= available;
    }

    boolean bilingualVisible() { return bilingualVisible; }

    boolean hasBilingualPrimary() { return bilingualPrimaryFits; }

    int stackHeight() {
        int auxiliaryHeight = secondary == null ? 0 : gap + secondary.getHeight();
        if (secondaryBudget != null) {
            int free = (int) stackSpace - primary.getHeight() - getPaddingTop() - getPaddingBottom();
            auxiliaryHeight = Math.max(auxiliaryHeight, Math.min(reserve + gap, free));
        }
        return primary.getHeight() + auxiliaryHeight + getPaddingTop() + getPaddingBottom();
    }

    int stackWidth() {
        int width = secondaryBudget != null ? plannedWidth
                : secondary == null ? primary.getWidth() : Math.max(primary.getWidth(), secondary.getWidth());
        return width + getPaddingLeft() + getPaddingRight();
    }

    private void includeInk(Layout row) {
        float center = row.getWidth() / 2f;
        for (int line = 0; line < row.getLineCount(); line++) {
            inkLeft = Math.min(inkLeft, row.getLineLeft(line) - center - getPaddingLeft());
            inkRight = Math.max(inkRight, row.getLineRight(line) - center + getPaddingRight());
        }
    }

    float stackLeft() { return inkLeft * getScaleX(); }

    float stackRight() { return inkRight * getScaleX(); }

    void drawBilingual(Canvas canvas, float centerX, float centerY) {
        int save = canvas.save();
        canvas.translate(centerX, centerY);
        canvas.scale(getScaleX(), getScaleY());
        canvas.translate(-(secondaryBudget != null ? plannedWidth : primary.getWidth()) / 2f,
                -stackHeight() / 2f + getPaddingTop());
        if (secondary == null) painter.draw(canvas, primary, bilingualStyle.appearance.bilingual().primary());
        else painter.drawBilingual(canvas, primary, secondary, bilingualStyle.appearance);
        canvas.restoreToCount(save);
    }

    private record BilingualStyle(int maximumWidth, String language, CaptionRenderSpec primarySpec,
                                  ResolvedCaptionAppearance appearance, Typeface primaryFont,
                                  Typeface secondaryFont) {}

    static Layout shapePrimary(Layout committed, int width, float size, CaptionRenderSpec spec) {
        String text = committed.getText().toString();
        // Shape the committed text at the new style only when its line boundaries still fit.
        // Explicitly carry over the existing wrap when the bilingual box is wider.
        StringBuilder lines = new StringBuilder(text.length() + 1);
        for (int i = 0; i < committed.getLineCount(); i++) {
            int start = committed.getLineStart(i), end = committed.getLineVisibleEnd(i);
            if (i > 0) lines.append('\n');
            lines.append(text, start, end);
        }
        String fixed = lines.toString();
        Layout candidate = spec.layout(fixed, size, width);
        return candidate.getLineCount() == committed.getLineCount()
                && spec.fits(fixed, candidate, width, committed.getLineCount()) ? candidate : committed;
    }

    static String ellipsizeAuxiliary(String text, CaptionRenderSpec spec, float size, int width) {
        return shapeAuxiliary(text, spec, size, width, 1).getText().toString();
    }

    static Layout shapeAuxiliary(String text, CaptionRenderSpec spec, float size, int width, int lines) {
        Layout full = spec.layout(text, size, width);
        if (spec.fits(text, full, width, lines)) return full;
        String ellipsis = "…";
        if (spec.paint(size).measureText(ellipsis) > width) return spec.layout("", size, width);
        BreakIterator clusters = BreakIterator.getCharacterInstance(Locale.forLanguageTag(spec.targetCode));
        clusters.setText(text);
        var boundaries = new ArrayList<Integer>();
        for (int i = clusters.first(); i != BreakIterator.DONE; i = clusters.next()) boundaries.add(i);
        int lo = 0, hi = boundaries.size() - 1;
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            String prefix = text.substring(0, boundaries.get(mid)).trim();
            String candidate = prefix + ellipsis;
            if (spec.fits(candidate, spec.layout(candidate, size, width), width, lines)) lo = mid;
            else hi = mid - 1;
        }
        return spec.layout(text.substring(0, boundaries.get(lo)).trim() + ellipsis, size, width);
    }

    static int applyVisibleText(
            TextView text,
            String shown,
            float size,
            int maximumInnerPx,
            CaptionRenderSpec spec,
            CaptionLinePlan line,
            int fixedWidthPx) {
        boolean same =
                CaptionTextResolver.sameText(text.getText(), shown)
                        && text.getTextSize() == size
                        && text.getPaint().equalsForTextMeasurement(spec.paint(size));
        spec.apply(text);
        if (text.getTextSize() != size) text.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
        if (!CaptionTextResolver.sameText(text.getText(), shown)) text.setText(shown);
        if (text.getMaxLines() != 2) {
            text.setSingleLine(false);
            text.setMaxLines(2);
        }
        if (text.getEllipsize() != null) text.setEllipsize(null);
        if (text.getAutoSizeTextType() != TextView.AUTO_SIZE_TEXT_TYPE_NONE)
            text.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE);
        if (text.getMinEms() != -1) text.setMinEms(-1);
        if (text.getMaxEms() != Integer.MAX_VALUE) text.setMaxEms(Integer.MAX_VALUE);
        if (text.getMinWidth() != 0) text.setMinWidth(0);
        if (text.getMinimumWidth() != 0) text.setMinimumWidth(0);
        if (text.getGravity() != Gravity.CENTER) text.setGravity(Gravity.CENTER);
        int padding = text.getPaddingLeft() + text.getPaddingRight();
        int maximumBox = Math.max(1, maximumInnerPx) + padding;
        int lines = line == null ? 0 : line.line2Px > 0 ? 2 : 1;
        int minHeight =
                lines > 0
                        ? text.getLineHeight() * lines
                                + text.getPaddingTop()
                                + text.getPaddingBottom()
                        : 0;
        boolean heightSame = text.getMinHeight() == minHeight;
        float contentWidthPx =
                line != null
                        ? Math.max(line.line1Px, line.line2Px)
                        : same && text.getLayout() != null && text.getLayout().getLineCount() == 1
                                ? text.getLayout().getLineMax(0)
                                : spec.actualWidth(spec.layout(shown, size, maximumInnerPx));
        int naturalBox =
                Math.min(maximumInnerPx, Math.max(1, (int) Math.ceil(contentWidthPx) + 2))
                        + padding;
        int boxWidthPx =
                fixedWidthPx > 0
                        ? Math.min(maximumBox, Math.max(1, fixedWidthPx))
                        : naturalBox;
        for (int pass = 0; pass < 3; pass++) {
            ViewGroup.LayoutParams params = text.getLayoutParams();
            if (same
                    && heightSame
                    && !text.isLayoutRequested()
                    && params.width == boxWidthPx
                    && params.height == ViewGroup.LayoutParams.WRAP_CONTENT
                    && text.getMeasuredWidth() == boxWidthPx
                    && spec.fits(shown, text.getLayout(), boxWidthPx - padding, 2))
                return boxWidthPx;
            if (text.getMaxWidth() != boxWidthPx) text.setMaxWidth(boxWidthPx);
            if (params.width != boxWidthPx
                    || params.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
                params.width = boxWidthPx;
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                text.setLayoutParams(params);
            }
            if (!heightSame) text.setMinHeight(minHeight);
            text.measure(
                    View.MeasureSpec.makeMeasureSpec(boxWidthPx, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            if (spec.fits(shown, text.getLayout(), boxWidthPx - padding, 2)) return boxWidthPx;
            if (boxWidthPx == maximumBox) break;
            // The stable box unexpectedly does not fit (font fallback or an extreme glyph run).
            // Try the width the text wants before stretching to the whole frame.
            boxWidthPx = naturalBox > boxWidthPx ? naturalBox : maximumBox;
        }
        return -1;
    }

}
