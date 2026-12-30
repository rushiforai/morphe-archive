package app.ch4s3r.extension.oebb;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

public final class FormationView extends View {
    private static final int SECTOR_TEXT_COLOR = 0xFF44474E;
    private static final int DIVIDER_COLOR = 0xFFC4C7C5;
    private static final int ACCENT_COLOR = 0xFFE2002A;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int COACH_COLOR = 0xFFFFFFFF;
    private static final int COACH_OUTLINE_COLOR = 0xFFC4C7C5;
    private static final int COACH_TEXT_COLOR = 0xFF44474E;
    private static final int LOCOMOTIVE_COLOR = 0xFFC4C7C5;
    private static final int CAPTION_COLOR = 0xFF6B7280;

    private static final float SECTOR_HEIGHT_DP = 26;
    private static final float PIN_HEIGHT_DP = 6;
    private static final float COACH_HEIGHT_DP = 28;
    private static final float CAPTION_HEIGHT_DP = 18;
    private static final float CAB_RADIUS_DP = 12;
    private static final float COACH_RADIUS_DP = 6;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final Path path = new Path();
    private final float density;
    private FormationDiagram diagram;
    private String directionCaption = "";

    public FormationView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeWidth(density * 1.25f);
        outlinePaint.setColor(COACH_OUTLINE_COLOR);
        textPaint.setTextAlign(Paint.Align.CENTER);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    public void setDiagram(FormationDiagram diagram, String directionCaption) {
        this.diagram = diagram;
        this.directionCaption = directionCaption;
        requestLayout();
        invalidate();
    }

    private boolean hasSectors() {
        return diagram != null && !diagram.sectors.isEmpty();
    }

    private boolean hasDirection() {
        return diagram != null && diagram.departsTowardsStart != null;
    }

    private float sectorBottom() {
        return hasSectors() ? dp(SECTOR_HEIGHT_DP) : 0;
    }

    private float coachTop() {
        return sectorBottom() + dp(PIN_HEIGHT_DP);
    }

    private float coachBottom() {
        return coachTop() + dp(COACH_HEIGHT_DP);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float height = coachBottom() + (hasDirection() ? dp(CAPTION_HEIGHT_DP) : dp(2));
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), Math.round(height));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (diagram == null || diagram.lastMeter <= diagram.firstMeter) {
            return;
        }
        float metersToPixels = (getWidth() - dp(2)) / (float) (diagram.lastMeter - diagram.firstMeter);
        drawSectors(canvas, metersToPixels);
        drawCoaches(canvas, metersToPixels);
        drawDirection(canvas);
    }

    private void drawSectors(Canvas canvas, float metersToPixels) {
        String targetSector = diagram.reservedCoachSector();
        textPaint.setTextSize(dp(13));
        float textBottom = sectorBottom() - dp(8);
        for (int index = 0; index < diagram.sectors.size(); index++) {
            FormationDiagram.SectorBox sector = diagram.sectors.get(index);
            float left = x(sector.startInMeters, metersToPixels);
            float right = x(sector.startInMeters + sector.lengthInMeters, metersToPixels);
            boolean isTarget = sector.name.equals(targetSector);
            box.set(left, 0, right, textBottom);
            textPaint.setFakeBoldText(isTarget);
            textPaint.setColor(isTarget ? ACCENT_COLOR : SECTOR_TEXT_COLOR);
            drawCenteredText(canvas, sector.name, box);
            if (isTarget) {
                fillPaint.setColor(ACCENT_COLOR);
                float underlineHalf = Math.min(dp(10), (right - left) / 3);
                canvas.drawRoundRect(box.centerX() - underlineHalf, textBottom + dp(1), box.centerX() + underlineHalf,
                        textBottom + dp(3.5f), dp(2), dp(2), fillPaint);
            }
            if (index > 0) {
                fillPaint.setColor(DIVIDER_COLOR);
                canvas.drawRect(left - dp(0.5f), dp(4), left + dp(0.5f), textBottom, fillPaint);
            }
        }
    }

    private void drawCoaches(Canvas canvas, float metersToPixels) {
        textPaint.setTextSize(dp(12));
        int lastIndex = diagram.coaches.size() - 1;
        for (int index = 0; index <= lastIndex; index++) {
            FormationDiagram.CoachBox coach = diagram.coaches.get(index);
            float left = x(coach.startInMeters, metersToPixels) + dp(1.5f);
            float right = Math.max(left + dp(2), x(coach.startInMeters + coach.lengthInMeters, metersToPixels) - dp(1.5f));
            box.set(left, coachTop(), right, coachBottom());
            float leftRadius = index == 0 ? dp(CAB_RADIUS_DP) : dp(COACH_RADIUS_DP);
            float rightRadius = index == lastIndex ? dp(CAB_RADIUS_DP) : dp(COACH_RADIUS_DP);
            path.reset();
            path.addRoundRect(box, new float[]{leftRadius, leftRadius, rightRadius, rightRadius,
                    dp(COACH_RADIUS_DP), dp(COACH_RADIUS_DP), dp(COACH_RADIUS_DP), dp(COACH_RADIUS_DP)}, Path.Direction.CW);
            if (coach.kind == FormationDiagram.CoachKind.COACH) {
                canvas.drawPath(path, outlinePaint);
            } else {
                fillPaint.setColor(colorOf(coach.kind));
                canvas.drawPath(path, fillPaint);
            }
            float labelCenterX = box.centerX();
            if (coach.kind != FormationDiagram.CoachKind.LOCOMOTIVE && coach.number > 0) {
                String label = String.valueOf(coach.number);
                textPaint.setFakeBoldText(coach.kind == FormationDiagram.CoachKind.RESERVED_COACH);
                if (textPaint.measureText(label) < box.width() - dp(2)) {
                    textPaint.setColor(coach.kind == FormationDiagram.CoachKind.RESERVED_COACH ? WHITE : COACH_TEXT_COLOR);
                    RectF labelArea = new RectF(labelCenterX - box.width() / 2, box.top, labelCenterX + box.width() / 2, box.bottom);
                    drawCenteredText(canvas, label, labelArea);
                }
            }
        }
    }

    private void drawDirection(Canvas canvas) {
        if (!hasDirection()) {
            return;
        }
        boolean towardsLeft = diagram.departsTowardsStart;
        String caption = towardsLeft ? "◀  " + directionCaption : directionCaption + "  ▶";
        textPaint.setTextSize(dp(11));
        textPaint.setFakeBoldText(false);
        textPaint.setColor(CAPTION_COLOR);
        textPaint.setTextAlign(towardsLeft ? Paint.Align.LEFT : Paint.Align.RIGHT);
        float baseline = coachBottom() + dp(14);
        canvas.drawText(caption, towardsLeft ? dp(1) : getWidth() - dp(1), baseline, textPaint);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    private void drawCenteredText(Canvas canvas, String text, RectF area) {
        Paint.FontMetrics metrics = textPaint.getFontMetrics();
        float baseline = area.centerY() - (metrics.ascent + metrics.descent) / 2;
        canvas.drawText(text, area.centerX(), baseline, textPaint);
    }

    private int colorOf(FormationDiagram.CoachKind kind) {
        switch (kind) {
            case LOCOMOTIVE:
                return LOCOMOTIVE_COLOR;
            case RESERVED_COACH:
                return ACCENT_COLOR;
            default:
                return COACH_COLOR;
        }
    }

    private float x(double meters, float metersToPixels) {
        return dp(1) + (float) (meters - diagram.firstMeter) * metersToPixels;
    }

    private float dp(float value) {
        return value * density;
    }
}
