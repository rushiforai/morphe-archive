package app.ch4s3r.extension.oebb;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

public final class CoachPlanView extends View {
    private static final int OUTLINE_COLOR = 0xFFC4C7C5;
    private static final int BACKGROUND_COLOR = 0xFFF3F5F8;
    private static final int SEAT_COLOR = 0xFFE1E3E1;
    private static final int RESERVED_SEAT_COLOR = 0xFFE2002A;
    private static final int FACILITY_COLOR = SEAT_COLOR;
    private static final float SEATS_SPANNED_BY_FACILITY = 2;
    private static final float FACILITY_GAP_DP = 2;
    private static final float MAX_HEIGHT_DP = 92;
    private static final float MIN_HEIGHT_DP = 60;
    private static final float WALL_THICKNESS_DP = 1.25f;
    private static final float LABEL_SPACE_DP = 16;
    private static final float SEAT_DOT_RADIUS_DP = 4.5f;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final RectF item = new RectF();
    private final float density;
    private CoachPlan plan;
    private boolean highXOnRight;

    public CoachPlanView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeWidth(dp(WALL_THICKNESS_DP));
        outlinePaint.setColor(OUTLINE_COLOR);
        handlePaint.setStyle(Paint.Style.STROKE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        textPaint.setColor(RESERVED_SEAT_COLOR);
    }

    public void setPlan(CoachPlan plan, boolean highXOnRight) {
        this.plan = plan;
        this.highXOnRight = highXOnRight;
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        float height = dp(MIN_HEIGHT_DP);
        if (plan != null && plan.length > 0) {
            height = Math.max(dp(MIN_HEIGHT_DP), Math.min(dp(MAX_HEIGHT_DP), (float) (width * plan.width / plan.length) + 2 * dp(LABEL_SPACE_DP)));
        }
        setMeasuredDimension(width, Math.round(height));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (plan == null || plan.length <= 0 || plan.width <= 0) {
            return;
        }
        float labelSpace = dp(LABEL_SPACE_DP);
        box.set(dp(2), labelSpace, getWidth() - dp(2), getHeight() - labelSpace);
        float scaleX = box.width() / (float) plan.length;
        float scaleY = box.height() / (float) plan.width;

        canvas.drawRoundRect(box, dp(12), dp(12), outlinePaint);
        drawDoorGaps(canvas, scaleX);
        drawTables(canvas, scaleX, scaleY);
        drawSeats(canvas, scaleX, scaleY);
        drawLuggageRacks(canvas, scaleX, scaleY);
    }

    private void drawDoorGaps(Canvas canvas, float scaleX) {
        fillPaint.setColor(BACKGROUND_COLOR);
        float halfWidth = dp(6);
        float stroke = dp(WALL_THICKNESS_DP) + dp(1);
        for (double doorX : plan.doorPositions) {
            float x = screenX(doorX, scaleX);
            canvas.drawRect(x - halfWidth, box.top - stroke, x + halfWidth, box.top + stroke, fillPaint);
            canvas.drawRect(x - halfWidth, box.bottom - stroke, x + halfWidth, box.bottom + stroke, fillPaint);
        }
    }

    private void drawTables(Canvas canvas, float scaleX, float scaleY) {
        float spanHeight = facilityHeight(scaleX, scaleY);
        float halfWidth = spanHeight * 0.2f;
        fillPaint.setColor(FACILITY_COLOR);
        for (SeatMapCoach.Feature feature : plan.features) {
            if (feature.kind == SeatMapCoach.FeatureKind.TABLE) {
                mapRect(feature.x, feature.y, feature.width, feature.height, scaleX, scaleY);
                float centerX = item.centerX();
                float[] rows = seatRowsBeside(feature, scaleY, spanHeight);
                float fittedHalfWidth = Math.min(halfWidth, freeHalfWidth(feature, centerX, scaleX, scaleY));
                item.set(centerX - fittedHalfWidth, rows[0] + dp(1), centerX + fittedHalfWidth, rows[1] - dp(1));
                canvas.drawRoundRect(item, fittedHalfWidth / 2, fittedHalfWidth / 2, fillPaint);
            }
        }
    }

    private void drawLuggageRacks(Canvas canvas, float scaleX, float scaleY) {
        float seatSize = facilityHeight(scaleX, scaleY) / SEATS_SPANNED_BY_FACILITY;
        fillPaint.setColor(FACILITY_COLOR);
        handlePaint.setColor(FACILITY_COLOR);
        for (SeatMapCoach.Feature feature : plan.features) {
            if (feature.kind != SeatMapCoach.FeatureKind.LUGGAGE) {
                continue;
            }
            mapRect(feature.x, feature.y, feature.width, feature.height, scaleX, scaleY);
            float centerX = item.centerX();
            float[] outerSeat = outerSeatBeside(feature, scaleY, seatSize);
            float iconHeight = 2 * Math.max(dp(SEAT_DOT_RADIUS_DP), seatSize / 2 - dp(0.5f));
            float handleThickness = Math.max(dp(1), iconHeight * 0.1f);
            float handleHeight = iconHeight * 0.25f;
            float bodyHalfWidth = iconHeight * 0.4f;
            float handleHalfWidth = bodyHalfWidth * 0.45f;
            float top = (outerSeat[0] + outerSeat[1]) / 2 - iconHeight / 2;
            float bodyTop = top + handleHeight;
            handlePaint.setStrokeWidth(handleThickness);
            item.set(centerX - handleHalfWidth + handleThickness / 2, top + handleThickness / 2,
                    centerX + handleHalfWidth - handleThickness / 2, bodyTop + handleThickness);
            canvas.drawRoundRect(item, handleThickness, handleThickness, handlePaint);
            item.set(centerX - bodyHalfWidth, bodyTop, centerX + bodyHalfWidth, top + iconHeight);
            canvas.drawRoundRect(item, bodyHalfWidth * 0.35f, bodyHalfWidth * 0.35f, fillPaint);
        }
    }

    private float[] outerSeatBeside(SeatMapCoach.Feature feature, float scaleY, float seatSize) {
        boolean upperSide = feature.y + feature.height / 2 < plan.width / 2;
        double outerEdge = upperSide ? Double.MAX_VALUE : -Double.MAX_VALUE;
        for (SeatMapCoach.SeatPlace seat : plan.seats) {
            if ((seat.y + seat.height / 2 < plan.width / 2) == upperSide) {
                outerEdge = upperSide ? Math.min(outerEdge, seat.y + seat.height / 2) : Math.max(outerEdge, seat.y + seat.height / 2);
            }
        }
        float centerY = Math.abs(outerEdge) == Double.MAX_VALUE
                ? box.top + (float) (feature.y + feature.height / 2) * scaleY
                : box.top + (float) outerEdge * scaleY;
        return new float[]{centerY - seatSize / 2, centerY + seatSize / 2};
    }

    private float freeHalfWidth(SeatMapCoach.Feature feature, float centerX, float scaleX, float scaleY) {
        float[] rows = seatRowsBeside(feature, scaleY, facilityHeight(scaleX, scaleY));
        return freeHalfWidth(feature, centerX, scaleX, scaleY, rows[0], rows[1]);
    }

    private float freeHalfWidth(SeatMapCoach.Feature feature, float centerX, float scaleX, float scaleY, float bandTop, float bandBottom) {
        float nearestSeatEdge = Float.MAX_VALUE;
        for (SeatMapCoach.SeatPlace seat : plan.seats) {
            mapRect(seat.x, seat.y, seat.width, seat.height, scaleX, scaleY);
            if (item.centerY() < bandTop || item.centerY() > bandBottom) {
                continue;
            }
            float radius = Math.max(dp(SEAT_DOT_RADIUS_DP), Math.min(item.width(), item.height()) / 2 - dp(0.5f));
            nearestSeatEdge = Math.min(nearestSeatEdge, Math.abs(item.centerX() - centerX) - radius);
        }
        return Math.max(dp(1.5f), nearestSeatEdge - dp(FACILITY_GAP_DP));
    }

    private float[] seatRowsBeside(SeatMapCoach.Feature feature, float scaleY, float fallbackHeight) {
        boolean upperSide = feature.y + feature.height / 2 < plan.width / 2;
        double rowsTop = Double.MAX_VALUE;
        double rowsBottom = -Double.MAX_VALUE;
        for (SeatMapCoach.SeatPlace seat : plan.seats) {
            if ((seat.y + seat.height / 2 < plan.width / 2) == upperSide) {
                rowsTop = Math.min(rowsTop, seat.y);
                rowsBottom = Math.max(rowsBottom, seat.y + seat.height);
            }
        }
        if (rowsTop > rowsBottom) {
            float centerY = box.top + (float) (feature.y + feature.height / 2) * scaleY;
            return new float[]{centerY - fallbackHeight / 2, centerY + fallbackHeight / 2};
        }
        float centerY = box.top + (float) ((rowsTop + rowsBottom) / 2) * scaleY;
        return new float[]{centerY - fallbackHeight / 2, centerY + fallbackHeight / 2};
    }

    private float facilityHeight(float scaleX, float scaleY) {
        java.util.List<Float> seatSizes = new java.util.ArrayList<>();
        for (SeatMapCoach.SeatPlace seat : plan.seats) {
            seatSizes.add((float) Math.min(seat.width * scaleX, seat.height * scaleY));
        }
        if (seatSizes.isEmpty()) {
            return dp(SEATS_SPANNED_BY_FACILITY * 2 * SEAT_DOT_RADIUS_DP);
        }
        java.util.Collections.sort(seatSizes);
        float typicalSeat = Math.max(2 * dp(SEAT_DOT_RADIUS_DP), seatSizes.get(seatSizes.size() / 2));
        return SEATS_SPANNED_BY_FACILITY * typicalSeat;
    }

    private void drawSeats(Canvas canvas, float scaleX, float scaleY) {
        textPaint.setTextSize(dp(11));
        for (SeatMapCoach.SeatPlace seat : plan.seats) {
            boolean reserved = plan.isReserved(seat);
            mapRect(seat.x, seat.y, seat.width, seat.height, scaleX, scaleY);
            float radius = Math.max(dp(SEAT_DOT_RADIUS_DP), Math.min(item.width(), item.height()) / 2 - dp(0.5f));
            fillPaint.setColor(reserved ? RESERVED_SEAT_COLOR : SEAT_COLOR);
            canvas.drawCircle(item.centerX(), item.centerY(), radius, fillPaint);
            if (reserved) {
                boolean topHalf = seat.y + seat.height / 2 < plan.width / 2;
                Paint.FontMetrics metrics = textPaint.getFontMetrics();
                float baseline = topHalf ? box.top - dp(4) - metrics.descent : box.bottom + dp(4) - metrics.ascent;
                canvas.drawText(seat.number, item.centerX(), baseline, textPaint);
            }
        }
    }

    private void mapRect(double x, double y, double width, double height, float scaleX, float scaleY) {
        float left = screenLeft(x, width, scaleX);
        float top = box.top + (float) y * scaleY;
        item.set(left, top, left + (float) width * scaleX, top + (float) height * scaleY);
    }

    private float screenLeft(double x, double width, float scaleX) {
        return highXOnRight ? screenX(x, scaleX) : screenX(x + width, scaleX);
    }

    private float screenX(double layoutX, float scaleX) {
        float fromLeft = (float) (highXOnRight ? layoutX : plan.length - layoutX) * scaleX;
        return box.left + fromLeft;
    }

    private float dp(float value) {
        return value * density;
    }
}
