package org.ungoogled.car;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

import org.ungoogled.ui.MediaApps;
import org.ungoogled.ui.Vi;

import java.util.Collections;
import java.util.List;

/** Two independently draggable views in Maps' window. Only the widgets receive touches. */
final class PhoneOverlay extends FrameLayout implements WazeModClient.Listener, View.OnTouchListener {
    private static final String SPEED_X = "phone_speed_x", SPEED_Y = "phone_speed_y";
    private static final String DOCK = "phone_alert_dock", OFFSET = "phone_alert_offset";
    private static final String PORTRAIT = "_p", LANDSCAPE = "_l";
    private static final int LEFT = 0, RIGHT = 1, TOP = 2, BOTTOM = 3;

    private final FrameLayout decor;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private final WazeSpeedometer speedometer;
    private final IntegratedSpeedometer integrated;
    private final WazeAlertRail renderer;
    private final View speedView, alertView;
    private final OverlayPlacement speedPlacement = new OverlayPlacement();
    private final OverlayPlacement alertPlacement = new OverlayPlacement();
    private final Rect viewport = new Rect();
    private final ViewTreeObserver.OnGlobalLayoutListener layoutListener = this::scheduleLayout;
    private final Runnable repositionTask = this::reposition;
    private final int style, position, slop;
    private final float density, diameter, alertScale;
    private final boolean railStyle;

    private WazeData data = WazeData.NONE;
    private List<WazeData.Alert> alerts = Collections.emptyList();
    private List<Rect> cards = Collections.emptyList();
    private WazeAlertRail.Layout alertLayout;
    private float speedScale, alertUnit;
    private boolean closed, scheduled;
    private String sourcePkg;
    private String startupState = "";
    private Button openSource;
    private View dragging;
    private float downX, downY, startX, startY;
    private boolean moved;

    PhoneOverlay(Activity activity, FrameLayout decor) {
        // The window's decor context may not be an Activity. Launch consent in Maps' task.
        super(activity);
        this.decor = decor;
        Context context = getContext();
        prefs = WazeModSource.preferences(context);
        style = PhoneSpeedLimit.style(context);
        position = PhoneSpeedLimit.position(context);
        railStyle = PhoneSpeedLimit.alertRail(context);
        density = getResources().getDisplayMetrics().density;
        diameter = Math.round(54 * density * PhoneSpeedLimit.size(context) / 100f);
        alertScale = density * PhoneSpeedLimit.alertScale(context) / 100f;
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
        WazeOverlayIcons icons = new WazeOverlayIcons(context.getAssets());
        integrated = style == OverlaySettings.STYLE_INTEGRATED
                ? new IntegratedSpeedometer(icons, OverlaySettings.showV3Speed(context, true)) : null;
        speedometer = integrated == null ? new WazeSpeedometer(context.getAssets()) : null;
        renderer = integrated == null ? new WazeAlertRail(icons::alert) : null;
        speedView = new View(context) {
            @Override protected void onDraw(Canvas canvas) {
                int saved = canvas.save();
                canvas.scale(speedScale, speedScale);
                if (integrated == null) {
                    speedometer.draw(canvas, 0, 0, diameter, style, data.limit, data.speed, data.overspeed);
                } else {
                    boolean collapsing = integrated.hasVisibleRows() && data.nearest.isEmpty();
                    if (integrated.draw(canvas, 0, diameter, data, 2)) {
                        postInvalidateOnAnimation();
                    }
                    if (collapsing && !integrated.hasVisibleRows() && openSource != null && !hasData(data)) {
                        scheduleLayout();
                    }
                }
                canvas.restoreToCount(saved);
            }
        };
        alertView = integrated == null ? new View(context) {
            @Override protected void onDraw(Canvas canvas) {
                renderer.draw(canvas, alerts, alertLayout, alertUnit, true, data.jamLevel);
            }
        } : null;
        speedView.setOnTouchListener(this);
        addView(speedView, 0, 0);
        if (alertView != null) {
            alertView.setOnTouchListener(this);
            addView(alertView, 0, 0);
        }
        decor.addView(this, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(layoutListener);
        scheduleLayout();
    }

    static SharedPreferences.Editor resetSpeedPosition(SharedPreferences.Editor editor) {
        return editor.remove(SPEED_X + PORTRAIT).remove(SPEED_Y + PORTRAIT)
                .remove(SPEED_X + LANDSCAPE).remove(SPEED_Y + LANDSCAPE);
    }

    @Override public void onData(WazeData snapshot) {
        main.post(() -> {
            if (closed) return;
            WazeData next = snapshot == null ? WazeData.NONE : snapshot;
            boolean speedChanged = next.limit != data.limit || next.speed != data.speed || next.overspeed != data.overspeed;
            boolean sourceChanged = hasData(data) != hasData(next);
            boolean jamChanged = next.jamLevel != data.jamLevel;
            boolean integratedChanged = integrated != null && !next.nearest.equals(data.nearest);
            data = next;
            if (speedChanged || integratedChanged) speedView.invalidate();
            if (integrated != null) {
                if (sourceChanged) scheduleLayout();
                return;
            }
            List<WazeData.Alert> entries = visibleAlerts();
            if (sourceChanged || entries.size() != alerts.size()) {
                scheduleLayout();
            } else if (jamChanged || !entries.equals(alerts)) {
                alerts = entries;
                alertView.invalidate();
            }
        });
    }

    private boolean hasData(WazeData snapshot) {
        return snapshot.limit >= 10 || !snapshot.upcomingList.isEmpty()
                || (style != OverlaySettings.STYLE_SIGNS && snapshot.speed > 0);
    }

    @Override public void onAccessNeeded(Intent request) {
        if (WazeModSource.isWaze(request.getPackage())) onStartupState("access_required");
    }

    @Override public void onSourceChanged(String pkg) {
        main.post(() -> {
            if (closed) return;
            sourcePkg = pkg;
            removeSourceButton();
            openSource = createSourceButton(pkg);
            if (openSource != null) {
                openSource.setVisibility(GONE);
                updateSourceButtonText();
                addView(openSource);
            }
            scheduleLayout();
        });
    }

    @Override public void onStartupState(String state) {
        String next = state == null ? "" : state;
        main.post(() -> {
            if (closed || next.equals(startupState)) return;
            startupState = next;
            updateSourceButtonText();
            scheduleLayout();
        });
    }

    private void updateSourceButtonText() {
        if (openSource == null || sourcePkg == null) return;
        String label = MediaApps.label(decor.getContext(), sourcePkg);
        String template = "consent_required".equals(startupState) ? "Enable %s in background"
                : "access_required".equals(startupState) ? "Connect %s"
                : "starting".equals(startupState) ? "Starting %s…" : "Open %s";
        openSource.setText(String.format(Vi.t(template), label));
    }

    private Button createSourceButton(String pkg) {
        if (pkg == null) return null;
        Context context = getContext();
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch == null) return null;
        Button button = new Button(context);
        button.setText(String.format(Vi.t("Open %s"), MediaApps.label(context, pkg)));
        button.setAllCaps(false);
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setOnClickListener(v -> {
            try {
                boolean upgrade = "consent_required".equals(startupState);
                if (upgrade || "access_required".equals(startupState)) {
                    Intent request = WazeModAccessActivity.request(context);
                    if (request != null) {
                        context.startActivity(request.putExtra(WazeModAccessActivity.UPGRADE, upgrade));
                        return;
                    }
                }
                context.startActivity(launch);
            } catch (ActivityNotFoundException | SecurityException e) {
                removeSourceButton();
                reposition();
                Toast.makeText(context, Vi.t("Could not open the alert source"), Toast.LENGTH_SHORT).show();
            }
        });
        return button;
    }

    private void removeSourceButton() {
        if (openSource != null) removeView(openSource);
        openSource = null;
    }

    void close() {
        closed = true;
        decor.getViewTreeObserver().removeOnGlobalLayoutListener(layoutListener);
        main.removeCallbacksAndMessages(null);
        decor.removeView(this);
    }

    private void scheduleLayout() {
        if (scheduled || closed) return;
        scheduled = true;
        main.post(repositionTask);
    }

    private void reposition() {
        scheduled = false;
        if (closed || dragging != null || getWidth() == 0 || getHeight() == 0) return;
        viewport.set(0, 0, decor.getWidth(), decor.getHeight());
        WindowInsets insets = decor.getRootWindowInsets();
        if (insets != null) {
            viewport.left += insets.getSystemWindowInsetLeft();
            viewport.top += insets.getSystemWindowInsetTop();
            viewport.right -= insets.getSystemWindowInsetRight();
            viewport.bottom -= insets.getSystemWindowInsetBottom();
        }
        viewport.offset(-getLeft(), -getTop());
        if (!viewport.intersect(0, 0, getWidth(), getHeight())) return;
        String suffix = orientation();
        boolean manual = prefs.contains(SPEED_X + suffix);
        if (!manual || (integrated == null && !data.upcomingList.isEmpty() && !prefs.contains(DOCK + suffix))) {
            List<Rect> visible = MapsViews.cards(decor, this);
            for (Rect card : visible) card.offset(-getLeft(), -getTop());
            if (!cards.equals(visible)) cards = visible;
        }
        Rect speedBounds = layoutSpeedometer(suffix, manual);
        if (integrated == null) layoutAlerts(suffix, speedBounds);
    }

    private String orientation() {
        return getHeight() > getWidth() ? PORTRAIT : LANDSCAPE;
    }

    private Rect layoutSpeedometer(String suffix, boolean manual) {
        int width = (int) Math.ceil(integrated == null ? WazeSpeedometer.width(style, diameter)
                : integrated.width(diameter));
        int height = (int) Math.ceil(integrated == null ? WazeSpeedometer.height(style, diameter)
                : integrated.height(diameter, 2));
        int gap = Math.round(6 * density);
        int footerWidth = 0, footerHeight = 0;
        if (openSource != null && !hasData(data)
                && (integrated == null || !integrated.hasVisibleRows())) {
            openSource.measure(MeasureSpec.makeMeasureSpec(viewport.width(), MeasureSpec.AT_MOST),
                    MeasureSpec.UNSPECIFIED);
            if (openSource.getMeasuredHeight() + gap < viewport.height()) {
                footerWidth = openSource.getMeasuredWidth();
                footerHeight = openSource.getMeasuredHeight() + gap;
            }
        }
        boolean right = position == 1 || position == 3;
        int margin = Math.round(12 * density);
        int groupWidth = Math.max(width, footerWidth);
        int left = right ? viewport.right - margin - groupWidth : viewport.left + margin;
        int extra = integrated == null ? footerHeight : Math.max(0, footerHeight - (height - (int) diameter));
        int top = position >= 2 ? viewport.bottom - margin - height - extra : viewport.top + margin;
        if (manual) {
            left = viewport.left + prefs.getInt(SPEED_X + suffix, 0);
            top = viewport.top + prefs.getInt(SPEED_Y + suffix, 0);
            right = false;
        }
        Rect requested = new Rect(left, top, left + groupWidth, top + height);
        float minimum = Math.min(1, 32 * density / diameter);
        OverlayPlacement.Result result = speedPlacement.fit(viewport, requested, right, minimum, gap,
                manual ? Collections.emptyList() : cards, null, footerWidth, extra);
        if (result == null) {
            // Keep the dial visible even when the map's cards fill the screen.
            float scale = Math.min(minimum, Math.min((float) viewport.width() / width,
                    (float) (viewport.height() - extra) / height));
            int w = Math.max(footerWidth, (int) Math.ceil(width * scale));
            int h = (int) Math.ceil(height * scale) + extra;
            left = clamp(left, viewport.left, viewport.right - w);
            top = clamp(top, viewport.top, viewport.bottom - h);
            result = new OverlayPlacement.Result(new Rect(left, top, left + w, top + h), scale);
        }
        Rect bounds = result.bounds;
        int speedWidth = Math.min(bounds.width(), (int) Math.ceil(width * result.scale));
        if (speedScale != result.scale) speedView.invalidate();
        speedScale = result.scale;
        place(speedView, right ? bounds.right - speedWidth : bounds.left, bounds.top,
                speedWidth, bounds.height() - extra);
        if (footerHeight > 0) {
            int footerTop = integrated == null ? bounds.bottom - footerHeight + gap
                    : Math.min(bounds.top + Math.round(diameter * speedScale) + gap, viewport.bottom - footerHeight + gap);
            place(openSource, right ? bounds.right - footerWidth : bounds.left, footerTop,
                    footerWidth, footerHeight - gap);
        } else if (openSource != null) {
            openSource.setVisibility(GONE);
        }
        return bounds;
    }

    private List<WazeData.Alert> visibleAlerts() {
        if (alertLayout == WazeAlertRail.Layout.RAIL) return data.phoneRail;
        List<WazeData.Alert> entries = data.upcomingList;
        return getHeight() > getWidth() && entries.size() > 2 ? entries.subList(0, 2) : entries;
    }

    private void layoutAlerts(String suffix, Rect speedBounds) {
        boolean portrait = PORTRAIT.equals(suffix);
        int dock = prefs.getInt(DOCK + suffix, LEFT);
        boolean row = dock == TOP || dock == BOTTOM;
        alertLayout = row ? WazeAlertRail.Layout.ROW
                : railStyle ? WazeAlertRail.Layout.RAIL : WazeAlertRail.Layout.COLUMN;
        alerts = visibleAlerts();
        if (alerts.isEmpty()) {
            alertView.setVisibility(GONE);
            return;
        }
        float baseWidth = alertLayout.width(alerts.size());
        float baseHeight = alertLayout.height(alerts.size(), true);
        int margin = Math.round(8 * density);
        Rect area = new Rect(viewport);
        if (area.width() > 2 * margin && area.height() > 2 * margin) area.inset(margin, margin);
        float unit = Math.min(alertScale, Math.min(area.width() / baseWidth, area.height() / baseHeight));
        int width = Math.min(area.width(), (int) Math.ceil(baseWidth * unit));
        int height = Math.min(area.height(), (int) Math.ceil(baseHeight * unit));
        int offset = prefs.getInt(OFFSET + suffix, Math.round((portrait ? 220 : 190) * density));
        int left = dock == RIGHT ? area.right - width : area.left;
        int top = dock == BOTTOM ? area.bottom - height : area.top;
        if (row) left = clamp(viewport.left + offset, area.left, area.right - width);
        else top = clamp(viewport.top + offset, area.top, area.bottom - height);
        Rect requested = new Rect(left, top, left + width, top + height);
        boolean pinned = prefs.contains(DOCK + suffix);
        if (pinned) {
            // Slide along the chosen edge when the speedometer would cover a sign.
            if (row) area.set(area.left, top, area.right, top + height);
            else area.set(left, area.top, left + width, area.bottom);
        }
        float minimum = Math.min(1, 0.6f * density / unit);
        OverlayPlacement.Result result = alertPlacement.fit(area, requested, dock == RIGHT, minimum,
                Math.round(6 * density), pinned ? Collections.emptyList() : cards, speedBounds);
        if (result == null) {
            // On a crowded map, keep the alerts reachable even if the selected edge is full.
            result = alertPlacement.fit(viewport, requested, dock == RIGHT, minimum,
                    Math.round(6 * density), Collections.emptyList(), speedBounds);
            if (result == null) {
                alertView.setVisibility(GONE);
                return;
            }
        }
        alertUnit = unit * result.scale;
        Rect bounds = result.bounds;
        place(alertView, bounds.left, bounds.top, bounds.width(), bounds.height());
        alertView.invalidate();
    }

    private static void place(View view, int x, int y, int width, int height) {
        LayoutParams params = (LayoutParams) view.getLayoutParams();
        if (params.width != width || params.height != height) {
            view.setLayoutParams(new LayoutParams(width, height, Gravity.TOP | Gravity.LEFT));
        }
        view.setTranslationX(x);
        view.setTranslationY(y);
        view.setVisibility(VISIBLE);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    @Override public boolean onTouch(View view, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (dragging != null || viewport.isEmpty()) return false;
                // The empty part of V3's expansion area belongs to the map.
                if (integrated != null && !integrated.hit(event.getX(), event.getY(), diameter * speedScale)) return false;
                dragging = view;
                downX = event.getRawX();
                downY = event.getRawY();
                startX = view.getX();
                startY = view.getY();
                moved = false;
                requestDisallowInterceptTouchEvent(true);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (dragging != view) return false;
                float dx = event.getRawX() - downX, dy = event.getRawY() - downY;
                if (!moved && Math.abs(dx) <= slop && Math.abs(dy) <= slop) return true;
                moved = true;
                view.setX(clamp(Math.round(startX + dx), viewport.left, viewport.right - view.getWidth()));
                view.setY(clamp(Math.round(startY + dy), viewport.top, viewport.bottom - view.getHeight()));
                if (view == speedView && openSource != null && openSource.getVisibility() == VISIBLE) {
                    openSource.setX(clamp(Math.round(view.getX()), viewport.left, viewport.right - openSource.getWidth()));
                    float h = integrated == null ? view.getHeight() : diameter * speedScale;
                    openSource.setY(Math.min(view.getY() + h + 6 * density,
                            viewport.bottom - openSource.getHeight()));
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragging != view) return false;
                dragging = null;
                requestDisallowInterceptTouchEvent(false);
                if (moved && event.getActionMasked() == MotionEvent.ACTION_UP) savePosition(view);
                scheduleLayout();
                return true;
            default:
                return true;
        }
    }

    private void savePosition(View view) {
        String suffix = orientation();
        int x = Math.round(view.getX()) - viewport.left;
        int y = Math.round(view.getY()) - viewport.top;
        if (view == speedView) {
            prefs.edit().putInt(SPEED_X + suffix, x).putInt(SPEED_Y + suffix, y).apply();
            return;
        }
        // Use edge gaps so even a tall, scaled rail can reach the top and bottom docks.
        int right = viewport.width() - x - view.getWidth();
        int bottom = viewport.height() - y - view.getHeight();
        boolean row = Math.min(y, bottom) < Math.min(x, right);
        int dock = row ? (y < bottom ? TOP : BOTTOM) : (x < right ? LEFT : RIGHT);
        prefs.edit().putInt(DOCK + suffix, dock).putInt(OFFSET + suffix, row ? x : y).apply();
    }
}
