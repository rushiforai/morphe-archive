package app.morphe.extension.youtube.patches;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import android.widget.ImageView;
import android.widget.FrameLayout;
import android.graphics.Matrix;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Utils;

/**
 * V12.7 separate Shorts glass drawing layer. Native click targets and icon/label content are unchanged.
 * No screen capture, video sampling, RenderEffect or animation callback is used here.
 */
public final class LiquidGlassButtons {
    private LiquidGlassButtons() {}

    public static boolean isPatchIncluded() { return false; } // Patched by optional feature.

    private static final boolean TOOLBAR_CIRCLES_DISABLED = true;

    public static void onToolbarButton(String enumName, View parent, ImageView icon) {
        if (!isPatchIncluded() || parent == null || icon == null) return;
        // Exclude avatars, navigation/back arrows, logos and unknown action types.
        if (enumName == null) return;
        String name = enumName.toUpperCase(java.util.Locale.ROOT);
        if (name.contains("SEARCH") || name.contains("NOTIFICATION") || name.contains("BELL")
                || name.equals("TAB_ACTIVITY_CAIRO") || name.equals("TAB_ACTIVITY")
                || name.contains("SETTINGS") || name.contains("CAST") || name.contains("COMPANION")
                || name.contains("CREATION_ENTRY") || name.contains("FAB_CAMERA")
                || name.contains("MESSAGE_BUBBLE") || name.contains("MICROPHONE")
                || name.contains("OVERFLOW") || name.contains("MORE_VERT")) {
            styleToolbar(parent, icon);
        }
    }

    public static void styleToolbar(View view) { styleToolbar(view, view); }

    private static void styleToolbar(View view, View icon) {
        // V12.20: app toolbar circles removed at the user's request (they looked heavy and
        // crowded). Shorts action and Shorts top bar circles are unchanged.
        if (TOOLBAR_CIRCLES_DISABLED) return;
        if (!isPatchIncluded() || view == null) return;
        // The native renderer can finish setting its background after the icon hook.
        // One posted retry, not a frame loop.
        install(view, icon, false);
        view.post(() -> install(view, icon, false));
    }

    public static void styleShorts(View view, View icon) {
        if (!isPatchIncluded() || view == null || !(icon instanceof ImageView)) return;
        install(view, icon, true);
        if (view.getBackground() instanceof ButtonBackground background) {
            background.surface.refreshShortsLayout();
        }
    }


    /**
     * Native Shorts controls sit in a FrameLayout overlay above the video. Draw
     * behind them in that overlay, rather than clipping the lens to the icon cell.
     * The layer is noninteractive and never requests animation frames.
     */
    public static final class ShortsLayer extends View {
        private final float density;
        private final List<Target> targets = new ArrayList<>();
        private final int[] layerLocation = new int[2], location = new int[2];
        private final RectF region = new RectF();
        // V12.14: real video refraction (API 33+). Null on older Android or when switched
        // off in the Liquid Glass settings (V12.14.1): gradient circles.
        private final ShortsVideoGlass videoGlass =
                android.os.Build.VERSION.SDK_INT >= 33 && shortsVideoGlassEnabled() ? new ShortsVideoGlass() : null;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix gradientMatrix = new Matrix();
        private final LinearGradient fillGradient = new LinearGradient(0,0,1,1,
                new int[]{0x66FFFFFF,0x45151515,0x73101010,0x48FFFFFF},
                new float[]{0f,0.30f,0.76f,1f},Shader.TileMode.CLAMP);
        private final LinearGradient rimGradient = new LinearGradient(0,0,1,1,
                new int[]{0xB0FFFFFF,0x48FFFFFF,0x18FFFFFF,0x78FFFFFF},
                new float[]{0f,0.25f,0.70f,1f},Shader.TileMode.CLAMP);

        // Same proportions as the YTXTube reference (ShortsAction): a fixed circle with the
        // icon centered in it, a 3dp gap, then the count/label below the circle.
        private static final float CIRCLE_DIAMETER_DP = 38f;
        private static final float LABEL_GAP_DP = 3f;
        // Upper bound for how far the native label may be moved down to clear the circle.
        private static final float MAX_LABEL_SHIFT_DP = 10f;

        private static final class Target {
            final WeakReference<View> cell;
            WeakReference<View> icon;
            // V12.25.4: where the cell was when the circle was last placed, and since when its icon is missing.
            int cellX, cellY;
            long missingSince;
            // V12.29: where the icon is in its view if the view draws it itself, or null if the view is the icon.
            RectF drawn;
            WeakReference<View> label = new WeakReference<>(null);
            // Label we have translated, and the translationY we applied (0 when untouched).
            WeakReference<View> shifted = new WeakReference<>(null);
            float labelOffset, iconOffset;
            float x, y, radius, opacity;
            final RippleFit ripple = new RippleFit();
            Target(View cell, View icon) {
                this.cell = new WeakReference<>(cell);
                this.icon = new WeakReference<>(icon);
            }
        }

        // V12.29: RenderNext buttons draw icon and label themselves, so there is no icon view to follow and
        // the label cannot be moved. The circles are a little smaller then, all of the column alike, so that
        // they end above the drawn label (measured: label starts 19-20dp below the centre of the icon).
        private static final float DRAWN_CIRCLE_DIAMETER_DP = 34f;
        private boolean drawnIcons;

        /** The place of an icon the view draws itself, or null if it draws none or its place is not known. */
        private RectF drawnIcon(View view) {
            if (view instanceof ImageView) return null;
            RectF b = ShortsActionButtonsPatch.findGlassIconBounds(view);
            float min = 16f*density, max = 36f*density;
            return b.width() >= min && b.width() <= max && b.height() >= min && b.height() <= max
                    && b.left >= 0f && b.top >= 0f && b.right <= view.getWidth() && b.bottom <= view.getHeight() ? b : null;
        }

        /** If the button draws its icon itself. Stays true while an animation takes the place of the icon. */
        boolean drawsIcon(View button) {
            if (drawnIcon(button) != null) return true;
            for (Target t : targets)
                if (t.cell.get() == button && t.icon.get() == button && t.drawn != null) return true;
            return false;
        }

        private static float centerX(Target t, View icon) { return t.drawn != null ? t.drawn.centerX() : icon.getWidth()/2f; }
        private static float centerY(Target t, View icon) { return t.drawn != null ? t.drawn.centerY() : icon.getHeight()/2f; }

        // Undo only our own translation; a label whose translationY was changed by the
        // app in the meantime is left alone.
        private static void releaseLabel(Target t) {
            View v = t.shifted.get();
            if (v != null && t.labelOffset != 0f && v.getTranslationY() == t.labelOffset) v.setTranslationY(0f);
            t.shifted = new WeakReference<>(null);
            t.labelOffset = 0f;
        }

        // Restore only our own icon translation, never a native animation.
        private static void releaseIcon(Target t) {
            View icon=t.icon.get();
            if(icon!=null && t.iconOffset!=0f && icon.getTranslationY()==t.iconOffset)
                icon.setTranslationY(0f);
            t.iconOffset=0f;
        }

        // V12.25.4: the app replaces the icon view of the like button when it is tapped, and the
        // buttons are only scanned every 250ms. The new icon is taken over in the same frame, so
        // the circle, the raised icon and the fitted ripple do not drop out in between.
        private void adoptReplacedIcon(Target t, View cell) {
            View next=ShortsActionButtonsPatch.findGlassIcon(cell);
            if(next==null||next==cell||next==t.icon.get()||next.getWidth()<=0||next.getHeight()<=0) return;
            releaseIcon(t);
            t.icon=new WeakReference<>(next);
            t.drawn=null;
        }

        // The circle stays for a moment if the cell is still in place but has no icon yet.
        private static final long ICON_HOLD_MS = 300L;
        private boolean holdCircle(Target t, View cell, ViewGroup overlay) {
            if(cell==null||t.opacity<=0f||visibleAlpha(cell,overlay)<=0.01f) return false;
            cell.getLocationInWindow(location);
            if(location[0]!=t.cellX||location[1]!=t.cellY) return false;
            long now=android.os.SystemClock.uptimeMillis();
            if(t.missingSince==0L) t.missingSince=now;
            return now-t.missingSince<ICON_HOLD_MS;
        }

        // The Litho icon-only wrappers are unclipped on the measured device.
        // Check the actual ancestry rather than disabling clipping globally.
        private float iconRoomAbove(View icon, View cell, float baseTop) {
            if(icon==cell || icon.isClickable() || icon.isLongClickable()) return 0f;
            View v=icon;
            for(int depth=0;v!=cell && depth<8;depth++) {
                if(!(v.getParent() instanceof ViewGroup parent)) return 0f;
                if(parent!=cell && (parent.getClipChildren() || parent.getClipToPadding())) return 0f;
                v=parent;
            }
            if(v!=cell) return 0f;
            return Math.max(0f,Math.min(7.5f*density,baseTop-cell.getPaddingTop()-density));
        }

        // Spare height the label may move into. If the parent clips children the moved
        // text would be cut off, so only its unused height is allowed there.
        private float shiftRoom(View label) {
            float cap = MAX_LABEL_SHIFT_DP * density;
            if (!(label.getParent() instanceof ViewGroup parent)) return 0f;
            return parent.getClipChildren() ? Math.max(0f, Math.min(cap, parent.getHeight() - label.getBottom())) : cap;
        }

        public ShortsLayer(ViewGroup overlay) {
            super(overlay.getContext());
            density = getResources().getDisplayMetrics().density;
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            setWillNotDraw(false);
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(Math.max(0.8f,0.85f*density));
            fill.setShader(fillGradient);
            rim.setShader(rimGradient);
            overlay.addView(this, 0, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        public void setTargets(List<View> cells, List<View> icons) {
            try { scanShortsToolbar(this); } catch (RuntimeException ignored) {}
            diagCircles();
            // Preserve the same target objects on ordinary 250ms scans.
            boolean same = cells.size() == targets.size();
            for (int i=0; same && i<cells.size(); i++)
                same = targets.get(i).cell.get()==cells.get(i) && targets.get(i).icon.get()==icons.get(i);
            if (!same) {
                for (Target t:targets) { releaseLabel(t); releaseIcon(t); t.ripple.release(); }
                targets.clear();
                for (int i=0; i<cells.size() && i<8; i++)
                    targets.add(new Target(cells.get(i),icons.get(i)));
                invalidate();
            }
            drawnIcons=false;
            for (Target t:targets) {
                View cell=t.cell.get(), icon=t.icon.get();
                if(cell==null||icon==null) continue;
                // A child view of icon size is the icon, wherever it draws it (V12.9.3 layout).
                if(icon==cell||icon.getHeight()>36f*density) {
                    RectF drawn=drawnIcon(icon);
                    if(drawn!=null) t.drawn=drawn;
                    else if(icon!=cell) t.drawn=null;
                }
                drawnIcons|=t.drawn!=null;
                icon.getLocationInWindow(location);
                int center=location[1]+icon.getHeight()/2;
                labelBudget=48;
                nearestLabel=null;
                nearestTop=Integer.MAX_VALUE;
                findLabel(cell,icon,center);
                if(t.label.get()!=nearestLabel) {
                    releaseLabel(t);
                    t.label=new WeakReference<>(nearestLabel);
                }
                nearestLabel=null;
            }
        }

        // V12.29 TEMPORARY diagnostics: what the last frame drew for each target.
        private void diagCircles() {
            if(diagLines>=DIAG_MAX||diagChecks>=400||targets.isEmpty()||!isShown()) return;
            diagChecks++;
            StringBuilder out=new StringBuilder("circles layer=").append(getWidth()).append('x').append(getHeight())
                    .append(" video=").append(videoGlass!=null);
            for(Target t:targets) out.append(" | r=").append(Math.round(t.radius)).append(" a=").append(Math.round(t.opacity*100f))
                    .append(t.label.get()!=null?" label":"");
            diag(out.toString());
        }

        private int labelBudget, nearestTop;
        private View nearestLabel;
        private void findLabel(View v, View icon, int center) {
            if(labelBudget--<=0||v==icon||v.getVisibility()!=View.VISIBLE) return;
            if(v instanceof ViewGroup group) {
                for(int i=0;i<group.getChildCount()&&labelBudget>0;i++) findLabel(group.getChildAt(i),icon,center);
            } else if(!(v instanceof ImageView)&&v.getWidth()>0&&v.getHeight()>0) {
                v.getLocationInWindow(location);
                if(location[1]>=center&&location[1]<nearestTop) {
                    nearestTop=location[1]; nearestLabel=v;
                }
            }
        }

        private static float visibleAlpha(View v, View ancestor) {
            float a=1f;
            while(v!=ancestor) {
                if(v==null||v.getVisibility()!=View.VISIBLE||!v.isAttachedToWindow()) return 0f;
                a*=v.getAlpha();
                if(!(v.getParent() instanceof View parent)) return 0f;
                v=parent;
            }
            return a;
        }

        public void updateGeometry() {
            if(!(getParent() instanceof ViewGroup overlay)||getWidth()<=0||getHeight()<=0) return;
            getLocationInWindow(layerLocation);
            boolean changed=false;
            for(Target t:targets) {
                View cell=t.cell.get(), icon=t.icon.get();
                float a=cell==null||icon==null?0f:visibleAlpha(icon,overlay);
                if(a<=0.01f && cell!=null && visibleAlpha(cell,overlay)>0.01f) {
                    adoptReplacedIcon(t,cell);
                    icon=t.icon.get();
                    a=icon==null?0f:visibleAlpha(icon,overlay);
                }
                if(a<=0.01f||icon.getWidth()<=0||icon.getHeight()<=0) {
                    if(holdCircle(t,cell,overlay)) continue;
                    releaseIcon(t);
                    t.ripple.release();
                    if(t.opacity!=0f) {t.opacity=0f;changed=true;}
                    continue;
                }
                t.missingSince=0L;
                cell.getLocationInWindow(location);
                t.cellX=location[0]; t.cellY=location[1];
                icon.getLocationInWindow(location);
                float x=location[0]-layerLocation[0]+centerX(t,icon);
                float nativeY=location[1]-layerLocation[1]+centerY(t,icon);
                boolean ownsIcon=icon.getTranslationY()==t.iconOffset;
                if(!ownsIcon) t.iconOffset=0f;
                float baseY=nativeY-t.iconOffset;
                float stroke=rim.getStrokeWidth()/2f;
                float gap=LABEL_GAP_DP*density;
                // Fixed-size circle, always concentric with the native icon (the icon is
                // centered in it, like YTXTube's Box(contentAlignment = Center)).
                float want=(drawnIcons?DRAWN_CIRCLE_DIAMETER_DP:CIRCLE_DIAMETER_DP)*density/2f;
                float y=nativeY;
                float radius=Math.min(want,Math.min(
                        Math.min(x-stroke,getWidth()-x-stroke),
                        Math.min(y-stroke,getHeight()-y-stroke)));
                // Lowest y the rim's outer edge may reach before touching the label.
                // Without a usable label view, keep clear of the icon's lower edge instead
                // (the count may be drawn by Litho and cannot be moved).
                float limit=t.drawn!=null ? baseY+want+stroke : baseY+icon.getHeight()/2f+3.5f*density-gap-stroke;
                View label=t.label.get();
                boolean labelUsable=label!=null&&label.getHeight()>0&&visibleAlpha(label,cell)>0.01f;
                if(labelUsable) {
                    if(t.iconOffset!=0f) {
                        releaseIcon(t);
                        nativeY=baseY;
                        y=baseY;
                    }
                    label.getLocationInWindow(location);
                    float nowTop=location[1]-layerLocation[1];
                    float ty=label.getTranslationY();
                    // We only move a label while its translation is the one we set (or 0).
                    boolean owned=t.labelOffset==0f ? ty==0f : (t.shifted.get()==label && ty==t.labelOffset);
                    float baseTop=owned?nowTop-ty:nowTop;
                    if(baseTop>nativeY) {
                        float shift=0f;
                        if(owned) {
                            // Like YTXTube: circle, 3dp gap, then the label. Move the label down
                            // just enough for the full circle; bounded by the spare room.
                            float need=nativeY+want+stroke+gap-baseTop;
                            float room=shiftRoom(label);
                            shift=Math.max(0f,Math.min(need,room));
                            float applied=Math.abs(shift-ty)>0.5f?shift:ty;
                            if(applied!=ty) label.setTranslationY(applied);
                            t.labelOffset=applied;
                            t.shifted=applied!=0f?new WeakReference<>(label):new WeakReference<>(null);
                            shift=applied;
                        }
                        limit=baseTop+shift-gap-stroke;
                    }
                } else if(t.shifted.get()!=null) {
                    releaseLabel(t);
                }
                // Litho mounts text as drawable content rather than a child View.
                // The real device log shows 8dp above the 24dp icon, 60dp cell pitch,
                // and no label View. Keep that text untouched; lift the icon and circle
                // together using only available space above the icon in its own cell.
                float liftRoom=0f;
                if(!labelUsable && ownsIcon && t.drawn==null && cell.getClass().getName().equals("com.facebook.litho.ComponentHost")
                        && icon.getHeight()>=20f*density && icon.getHeight()<=32f*density
                        && cell.getHeight()>=58f*density) {
                    cell.getLocationInWindow(location);
                    float baseTop=baseY-icon.getHeight()/2f+layerLocation[1]-location[1];
                    liftRoom=iconRoomAbove(icon,cell,baseTop);
                    // Integral pixels avoid oscillation from getLocationInWindow rounding.
                    float need=Math.max(0f,baseY+want-limit);
                    float lift=Math.min((float)Math.ceil(need),(float)Math.floor(liftRoom));
                    float offset=-lift;
                    if(icon.getTranslationY()!=offset) icon.setTranslationY(offset);
                    t.iconOffset=offset;
                    y=baseY+offset;
                } else if(t.iconOffset!=0f) {
                    releaseIcon(t);
                    y=baseY;
                }
                radius=Math.min(want,Math.min(Math.min(x-stroke,getWidth()-x-stroke),
                        Math.min(y-stroke,getHeight()-y-stroke)));
                radius=Math.min(radius,limit-y);
                // Avoid neighbouring action labels/circles if their pitch is unusually small.
                for(Target other:targets) {
                    if(other==t) continue;
                    View otherIcon=other.icon.get();
                    if(otherIcon==null||visibleAlpha(otherIcon,overlay)<=0.01f) continue;
                    otherIcon.getLocationInWindow(location);
                    float otherY=location[1]-layerLocation[1]+centerY(other,otherIcon);
                    float otherBase=otherY-(otherIcon.getTranslationY()==other.iconOffset?other.iconOffset:0f);
                    if(otherBase<baseY && baseY-otherBase<=64f*density) {
                        // For the measured 60dp Litho pitch, the preceding label occupies
                        // the area below its original center, not below the shifted icon.
                        float reserve=other.label.get()==null?32f*density:14f*density;
                        radius=Math.min(radius,Math.max(0f,y-otherBase-reserve));
                    }
                }
                if(radius<10f*density) a=0f;
                t.ripple.fit(cell, x+layerLocation[0], y+layerLocation[1], a>0f?radius:0f);
                if(t.x!=x||t.y!=y||t.radius!=radius||t.opacity!=a) {
                    t.x=x;t.y=y;t.radius=radius;t.opacity=a;changed=true;
                }
            }
            if(changed) invalidate();
            if(videoGlass!=null) videoGlass.update(this,targetsRegion());
        }

        // Union of the visible circles in layer coordinates (empty when none is shown).
        private RectF targetsRegion() {
            region.setEmpty();
            for(Target t:targets) {
                if(t.opacity<=0f||t.radius<=0f) continue;
                region.union(t.x-t.radius,t.y-t.radius,t.x+t.radius,t.y+t.radius);
            }
            if(!region.isEmpty()) region.inset(-4f*density,-4f*density);
            return region;
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            boolean video=videoGlass!=null&&videoGlass.beginDraw(layerLocation);
            for(Target t:targets) {
                if(t.opacity<=0f||t.radius<=0f) continue;
                float diameter=2f*t.radius;
                gradientMatrix.setScale(diameter,diameter);
                gradientMatrix.postTranslate(t.x-t.radius,t.y-t.radius);
                fillGradient.setLocalMatrix(gradientMatrix);
                rimGradient.setLocalMatrix(gradientMatrix);
                int alpha=Math.round(255f*Math.min(1f,t.opacity));
                fill.setAlpha(alpha); rim.setAlpha(alpha);
                if(!video||!videoGlass.drawCircle(canvas,t.x,t.y,t.radius,t.opacity))
                    canvas.drawCircle(t.x,t.y,t.radius,fill);
                canvas.drawCircle(t.x,t.y,t.radius,rim);
            }
        }

        @Override protected void onDetachedFromWindow() {
            for (Target t:targets) { releaseLabel(t); releaseIcon(t); t.ripple.release(); }
            targets.clear();
            if(videoGlass!=null) videoGlass.stop();
            super.onDetachedFromWindow();
        }
    }

    // V12.12: the native press ripple of a Shorts action button is centred on the whole cell
    // (icon and count) and is larger than the glass circle. While a circle is shown, the
    // ripple gets the circle's centre and radius; the automatic radius and the drawable's own
    // bounds are restored when the circle is hidden or released. Values are only set when
    // they change, and the ripple is searched again only when the cell's drawables change.
    static final class RippleFit {
        private WeakReference<RippleDrawable> ripple = new WeakReference<>(null);
        private WeakReference<View> lastCell = new WeakReference<>(null);
        private WeakReference<Drawable> lastBackground = new WeakReference<>(null), lastForeground = new WeakReference<>(null);
        private int misses, left, top, radius = -1;
        private long nextSearch;
        private final int[] ownerLocation = new int[2];
        // V12.12.3: the ripple's own mask (shaped for the whole cell) clipped part of the moved
        // circle. While fitted, the mask layer holds a circle at the glass circle; the original
        // mask drawable is put back on release.
        private final CircleMask circleMask = new CircleMask();
        private Drawable originalMask;
        private boolean maskSwapped;
        // V12.12.4: the real device ripple has no layers (unbounded), so the mask is not what
        // cut it: the circle reaches 6dp above the cell and the parent host clips its children
        // to their bounds. While fitted, containers (up to 6) whose edge cuts the circle stop clipping
        // children; shared hosts are counted and restored when the last fit is released.
        private final ArrayList<WeakReference<ViewGroup>> unclipped = new ArrayList<>();

        void fit(View cell, float centerXInWindow, float centerYInWindow, float circle) {
            if (cell == null || circle <= 0f) { release(); return; }
            Drawable background = cell.getBackground(), foreground = cell.getForeground();
            RippleDrawable d = ripple.get();
            if (cell != lastCell.get() || background != lastBackground.get() || foreground != lastForeground.get()
                    || (d != null && d.getCallback() == null)) {
                // A new or remounted cell: search again.
                release();
                lastCell = new WeakReference<>(cell);
                lastBackground = new WeakReference<>(background);
                lastForeground = new WeakReference<>(foreground);
                misses = 0;
                nextSearch = 0L;
            }
            if (ripple.get() == null) {
                // Litho may mount the drawables after the cell appears: a few spaced retries.
                long now = android.os.SystemClock.uptimeMillis();
                if (misses >= 3 || now < nextSearch) return;
                RippleDrawable found = searchRipple(cell, background, foreground);
                if (found == null) { misses++; nextSearch = now + 1000L; return; }
                ripple = new WeakReference<>(found);
            }
            d = ripple.get();
            if (d == null) return;
            // Drawables are drawn in the coordinates of the View they are mounted in.
            View owner = d.getCallback() instanceof View v ? v : cell;
            owner.getLocationInWindow(ownerLocation);
            int r = Math.round(circle);
            int l = Math.round(centerXInWindow - ownerLocation[0]) - r;
            int t = Math.round(centerYInWindow - ownerLocation[1]) - r;
            if (r == radius && l == left && t == top) return;
            boolean first = radius < 0;
            radius = r; left = l; top = t;
            d.setRadius(r);
            d.setHotspotBounds(l, t, l + 2 * r, t + 2 * r);
            circleMask.set(l, t, r);
            unclipFor(owner, l, t, r);
            if (first) swapMask(d);
            else if (maskSwapped) d.invalidateSelf();
        }

        private void unclipFor(View owner, int l, int t, int r) {
            int left = l, top = t, right = l + 2 * r, bottom = t + 2 * r;
            View child = owner;
            for (int level = 0; level < 6; level++) {
                if (left >= 0 && top >= 0 && right <= child.getWidth() && bottom <= child.getHeight()) return;
                if (!(child.getParent() instanceof ViewGroup parent)) return;
                // V12.12.7: on the device every container around the action buttons (Litho
                // hosts, a FrameLayout and YouTube's own ViewGroup) starts at the like cell's
                // top and clips there. Only containers whose edge cuts the circle are opened;
                // the walk stops at the first one that holds the whole circle.
                if (parent.getClipChildren()) {
                    parent.setClipChildren(false);
                    Integer count = UNCLIPPED.get(parent);
                    UNCLIPPED.put(parent, count == null ? 1 : count + 1);
                    unclipped.add(new WeakReference<>(parent));
                } else {
                    boolean ours = false;
                    for (WeakReference<ViewGroup> ref : unclipped) if (ref.get() == parent) { ours = true; break; }
                    Integer count = UNCLIPPED.get(parent);
                    if (!ours && count != null) {
                        // Another fit unclipped this shared host: hold it too.
                        UNCLIPPED.put(parent, count + 1);
                        unclipped.add(new WeakReference<>(parent));
                    }
                }
                left += child.getLeft(); right += child.getLeft();
                top += child.getTop(); bottom += child.getTop();
                child = parent;
            }
        }

        private void restoreClips() {
            for (WeakReference<ViewGroup> ref : unclipped) {
                ViewGroup parent = ref.get();
                if (parent == null) continue;
                Integer count = UNCLIPPED.get(parent);
                if (count == null) continue;
                if (count > 1) { UNCLIPPED.put(parent, count - 1); continue; }
                UNCLIPPED.remove(parent);
                if (!parent.getClipChildren()) parent.setClipChildren(true);
            }
            unclipped.clear();
        }

        private void swapMask(RippleDrawable d) {
            try {
                if (d.findIndexByLayerId(android.R.id.mask) >= 0) {
                    originalMask = d.findDrawableByLayerId(android.R.id.mask);
                    maskSwapped = d.setDrawableByLayerId(android.R.id.mask, circleMask);
                }
            } catch (RuntimeException e) {
                maskSwapped = false;
            }
        }

        private void restoreMask(RippleDrawable d) {
            if (!maskSwapped) return;
            maskSwapped = false;
            try {
                if (d.findDrawableByLayerId(android.R.id.mask) == circleMask) d.setDrawableByLayerId(android.R.id.mask, originalMask);
            } catch (RuntimeException ignored) {
            }
            originalMask = null;
        }

        void release() {
            RippleDrawable d = ripple.get();
            if (d != null && radius >= 0) {
                restoreMask(d);
                d.setRadius(RippleDrawable.RADIUS_AUTO);
                Rect bounds = d.getBounds();
                d.setHotspotBounds(bounds.left, bounds.top, bounds.right, bounds.bottom);
            }
            restoreClips();
            radius = -1;
            maskSwapped = false;
            originalMask = null;
            ripple = new WeakReference<>(null);
        }
    }

    private static final java.util.WeakHashMap<ViewGroup, Integer> UNCLIPPED = new java.util.WeakHashMap<>();

    // Opaque circle at a fixed place in the ripple's coordinates, used as the ripple mask.
    // Translucent opacity keeps RippleDrawable using it as a mask instead of treating it as
    // a full rectangle.
    private static final class CircleMask extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float cx, cy, r;

        CircleMask() { paint.setColor(0xFFFFFFFF); }

        void set(int left, int top, int radius) { cx = left + radius; cy = top + radius; r = radius; }

        @Override public void draw(Canvas canvas) { if (r > 0f) canvas.drawCircle(cx, cy, r, paint); }
        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter filter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // The cell's own background/foreground, its children's, then drawables Litho mounted in
    // the cell or in its parent host (read once per cell from their fields).
    private static RippleDrawable searchRipple(View cell, Drawable background, Drawable foreground) {
        RippleDrawable found = findRipple(background, 0);
        if (found == null) found = findRipple(foreground, 0);
        if (found == null && cell instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount() && found == null; i++) {
                View child = group.getChildAt(i);
                found = findRipple(child.getBackground(), 0);
                if (found == null) found = findRipple(child.getForeground(), 0);
            }
        }
        List<Drawable> mounted = new ArrayList<>();
        if (found == null) {
            collectDrawables(cell, mounted, 0);
            for (Drawable m : mounted) { found = findRipple(m, 0); if (found != null) break; }
        }
        // Up to three ancestor hosts; a ripple there must cover the cell centre.
        View ancestor = cell;
        int[] cellAt = new int[2], ancestorAt = new int[2];
        cell.getLocationInWindow(cellAt);
        for (int level = 1; found == null && level <= 3 && ancestor.getParent() instanceof View parent; level++) {
            ancestor = parent;
            mounted.clear();
            collectDrawables(parent, mounted, 0);
            parent.getLocationInWindow(ancestorAt);
            int cx = cellAt[0] - ancestorAt[0] + cell.getWidth() / 2, cy = cellAt[1] - ancestorAt[1] + cell.getHeight() / 2;
            for (Drawable m : mounted) {
                RippleDrawable r = findRipple(m, 0);
                if (r != null && r.getBounds().contains(cx, cy)) { found = r; break; }
            }
        }
        return found;
    }

    private static final java.util.Map<Class<?>, java.lang.reflect.Field[]> fieldCache = new java.util.HashMap<>();

    // Instance fields declared by app/library classes only (never android.*), cached per class.
    private static java.lang.reflect.Field[] fieldsOf(Class<?> type) {
        java.lang.reflect.Field[] cached = fieldCache.get(type);
        if (cached != null) return cached;
        List<java.lang.reflect.Field> fields = new ArrayList<>();
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            String name = c.getName();
            if (name.startsWith("android.") || name.startsWith("java.") || name.startsWith("kotlin.")) break;
            try {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                    try { f.setAccessible(true); fields.add(f); } catch (RuntimeException ignored) { }
                }
            } catch (RuntimeException | LinkageError ignored) {
            }
        }
        cached = fields.toArray(new java.lang.reflect.Field[0]);
        fieldCache.put(type, cached);
        return cached;
    }

    // Litho/rendercore classes, or obfuscated top-level classes.
    private static boolean lithoLike(Object o) {
        String name = o.getClass().getName();
        return name.startsWith("com.facebook.") || name.indexOf('.') < 0;
    }

    private static final int COLLECT_DEPTH = 4;
    private static int collectBudget;
    private static final java.util.Set<Object> collectSeen =
            java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

    private static void collectDrawables(View host, List<Drawable> out, int depth) {
        collectBudget = 300;
        collectSeen.clear();
        collectFields(host, out, depth);
        collectSeen.clear();
    }

    private static void collectFields(Object o, List<Drawable> out, int depth) {
        if (o == null || depth > COLLECT_DEPTH || out.size() >= 16 || --collectBudget < 0 || !collectSeen.add(o)) return;
        for (java.lang.reflect.Field f : fieldsOf(o.getClass())) {
            Object v;
            try { v = f.get(o); } catch (ReflectiveOperationException | RuntimeException e) { continue; }
            collectValue(v, out, depth);
            if (out.size() >= 16 || collectBudget < 0) return;
        }
    }

    private static void collectValue(Object v, List<Drawable> out, int depth) {
        if (v == null || v instanceof View || out.size() >= 16 || collectBudget < 0) return;
        if (v instanceof Drawable d) { if (!out.contains(d)) out.add(d); return; }
        if (depth >= COLLECT_DEPTH) return;
        int n = 0;
        if (v instanceof Object[] array) {
            for (Object x : array) { if (++n > 32) break; collectValue(x, out, depth + 1); }
        } else if (v instanceof Iterable<?> items) {
            for (Object x : items) { if (++n > 32) break; collectValue(x, out, depth + 1); }
        } else if (v instanceof java.util.Map<?, ?> map) {
            for (Object x : map.values()) { if (++n > 32) break; collectValue(x, out, depth + 1); }
        } else if (v.getClass().getName().endsWith("SparseArrayCompat") || v instanceof android.util.SparseArray<?>) {
            try {
                java.lang.reflect.Method size = v.getClass().getMethod("size");
                java.lang.reflect.Method valueAt = v.getClass().getMethod("valueAt", int.class);
                int count = (Integer) size.invoke(v);
                for (int i = 0; i < count && i < 32; i++) collectValue(valueAt.invoke(v, i), out, depth + 1);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        } else if (lithoLike(v)) {
            collectFields(v, out, depth + 1);
        }
    }

    private static final java.util.Map<Class<?>, java.lang.reflect.Method> wrappedGetters = new java.util.HashMap<>();

    private static RippleDrawable findRipple(Drawable d, int depth) {
        if (d == null || depth > 5) return null;
        if (d instanceof RippleDrawable ripple) return ripple;
        if (d instanceof LayerDrawable layers) {
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                RippleDrawable r = findRipple(layers.getDrawable(i), depth + 1);
                if (r != null) return r;
            }
            return null;
        }
        if (d instanceof android.graphics.drawable.DrawableWrapper wrapper) return findRipple(wrapper.getDrawable(), depth + 1);
        Drawable current = d.getCurrent();
        if (current != d) return findRipple(current, depth + 1);
        Drawable wrapped = unwrap(d);
        return wrapped == null || wrapped == d ? null : findRipple(wrapped, depth + 1);
    }

    // Litho and app drawables may wrap the ripple without extending DrawableWrapper.
    private static Drawable unwrap(Drawable d) {
        Class<?> type = d.getClass();
        java.lang.reflect.Method getter;
        if (wrappedGetters.containsKey(type)) {
            getter = wrappedGetters.get(type);
        } else {
            getter = null;
            for (String name : new String[]{"getWrappedDrawable", "getDrawable"}) {
                try {
                    java.lang.reflect.Method m = type.getMethod(name);
                    if (Drawable.class.isAssignableFrom(m.getReturnType())) { getter = m; break; }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
            wrappedGetters.put(type, getter);
        }
        if (getter == null) return null;
        try {
            return (Drawable) getter.invoke(d);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    // V12.14 (user request, YTXTube-style Shorts buttons): the Shorts video is a SurfaceView
    // (device: 1150x2045 under ReelPlayerView), so its pixels never pass through the View
    // tree. With the user's explicit permission for these buttons only, the small area behind
    // the circles is copied with PixelCopy at 1/4 scale, 10 times a second (V12.14.1), on a
    // background thread (PixelCopy blocks before Android 14), and drawn through a circular
    // lens shader. It stops when the layer is hidden/detached or no circle is shown, pauses in
    // battery saver or severe thermal state and after repeated copy failures (for example a
    // protected video); the gradient circles are drawn then. No View is added and nothing
    // outside the circles' area is copied.
    private static boolean shortsVideoGlassEnabled() {
        try {
            return app.morphe.extension.youtube.settings.Settings.LIQUID_GLASS_SHORTS_VIDEO.get();
        } catch (RuntimeException | LinkageError e) {
            return true;
        }
    }

    static final class ShortsVideoGlass {
        // V12.14.1: 10 copies a second (was 15) to lower the GPU readback cost.
        private static final long INTERVAL_MS = 100L;
        private static final long STILL_MS = 1500L;
        private static final int SCALE = 4;
        private static final String LENS = """
            uniform shader video;
            uniform float4 circle;
            uniform float2 refraction;
            uniform float blurPx;
            half4 main(float2 p) {
                float2 d = p - circle.xy;
                float dist = length(d);
                float sd = dist - circle.z;
                if (sd > 1.0) return half4(0.0);
                float depth = max(0.0, -sd);
                float2 n = d / max(dist, 0.001);
                float2 q = p;
                if (depth < refraction.x) {
                    float x = clamp(1.0 - depth / refraction.x, 0.0, 1.0);
                    q -= n * (1.0 - sqrt(max(0.0, 1.0 - x * x))) * refraction.y;
                }
                half4 c = video.eval(q) * half(0.4)
                        + (video.eval(q + float2(blurPx, 0.0)) + video.eval(q - float2(blurPx, 0.0))
                        + video.eval(q + float2(0.0, blurPx)) + video.eval(q - float2(0.0, blurPx))) * half(0.15);
                c.rgb = mix(c.rgb, half3(0.07), half(0.30));
                c.a = half(1.0);
                float rim = 1.0 - smoothstep(0.0, max(1.0, refraction.x * 0.22), depth);
                float light = max(0.0, dot(n, float2(-0.6, -0.8))) * 0.7
                        + max(0.0, dot(n, float2(0.6, 0.8))) * 0.3;
                c.rgb = mix(c.rgb, half3(1.0), half(0.38 * rim * light));
                return c * half(clamp(0.5 - sd, 0.0, 1.0) * circle.w);
            }
            """;
        private static android.os.HandlerThread copyThread;
        private static android.os.Handler copyHandler;
        private static boolean reportedActive, reportedFailure;

        private final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        private WeakReference<ShortsLayer> layerRef = new WeakReference<>(null);
        private WeakReference<android.view.SurfaceView> videoRef = new WeakReference<>(null);
        private final RectF regionInLayer = new RectF();
        private final Rect src = new Rect(), frame = new Rect();
        private final int[] videoAt = new int[2], layerAt = new int[2];
        private final Matrix matrix = new Matrix(), shaderMatrix = new Matrix();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private android.graphics.RuntimeShader lens;
        private android.graphics.BitmapShader frontShader;
        private android.graphics.Bitmap front, back;
        // Window rectangle of the area the front bitmap holds.
        private final RectF frontWindow = new RectF();
        private boolean running, busy, shaderDirty, powerSave;
        private long nextSearch, pauseUntil, nextPowerCheck;
        private int failures, searchBudget;
        private float density;
        private long videoTime = -1L, videoTimeChanged;

        private final Runnable tick = this::capture;

        void update(ShortsLayer layer, RectF region) {
            layerRef = new WeakReference<>(layer);
            density = layer.getResources().getDisplayMetrics().density;
            regionInLayer.set(region);
            if (!running && !region.isEmpty()) {
                running = true;
                main.postDelayed(tick, 16L);
            }
        }

        void stop() {
            running = false;
            main.removeCallbacks(tick);
            front = null;
            back = null;
            frontShader = null;
        }

        private void capture() {
            ShortsLayer layer = layerRef.get();
            if (!running || layer == null || !layer.isAttachedToWindow() || !layer.isShown() || regionInLayer.isEmpty()) {
                running = false;
                return;
            }
            long now = android.os.SystemClock.uptimeMillis();
            main.postDelayed(tick, INTERVAL_MS);
            final boolean still = videoStill(now);
            if (busy || now < pauseUntil || powerSaving(layer, now)) return;
            android.view.SurfaceView video = videoRef.get();
            if (video == null || !video.isAttachedToWindow() || !video.isShown()) {
                if (now < nextSearch) return;
                nextSearch = now + 1000L;
                video = findVideo(layer);
                videoRef = new WeakReference<>(video);
                if (video == null) return;
            }
            android.view.Surface surface = video.getHolder().getSurface();
            if (surface == null || !surface.isValid() || video.getWidth() <= 0 || video.getHeight() <= 0) return;
            layer.getLocationInWindow(layerAt);
            video.getLocationInWindow(videoAt);
            float left = Math.max(layerAt[0] + regionInLayer.left, videoAt[0]);
            float top = Math.max(layerAt[1] + regionInLayer.top, videoAt[1]);
            float right = Math.min(layerAt[0] + regionInLayer.right, videoAt[0] + video.getWidth());
            float bottom = Math.min(layerAt[1] + regionInLayer.bottom, videoAt[1] + video.getHeight());
            if (right - left < 8f || bottom - top < 8f) return;
            // V12.25.2: a paused Short shows the frame that was copied last, so no copy and no redraw.
            if (still && front != null && frontWindow.left == left && frontWindow.top == top
                    && frontWindow.right == right && frontWindow.bottom == bottom) return;
            // The surface buffer may differ from the View size; it is scaled to the View.
            frame.set(video.getHolder().getSurfaceFrame());
            if (frame.isEmpty()) frame.set(0, 0, video.getWidth(), video.getHeight());
            float sx = frame.width() / (float) video.getWidth(), sy = frame.height() / (float) video.getHeight();
            src.set(Math.round((left - videoAt[0]) * sx), Math.round((top - videoAt[1]) * sy),
                    Math.round((right - videoAt[0]) * sx), Math.round((bottom - videoAt[1]) * sy));
            if (!src.intersect(0, 0, frame.width(), frame.height())) return;
            int bw = Math.max(8, Math.round((right - left) / SCALE)), bh = Math.max(8, Math.round((bottom - top) / SCALE));
            if (back == null || back.getWidth() != bw || back.getHeight() != bh) {
                try {
                    back = android.graphics.Bitmap.createBitmap(bw, bh, android.graphics.Bitmap.Config.ARGB_8888);
                } catch (OutOfMemoryError e) {
                    pauseUntil = now + 5000L;
                    return;
                }
            }
            final android.graphics.Bitmap target = back;
            final RectF window = new RectF(left, top, right, bottom);
            final Rect source = new Rect(src);
            final android.view.SurfaceView from = video;
            busy = true;
            copyHandler().post(() -> {
                try {
                    android.view.PixelCopy.request(from, source, target,
                            result -> main.post(() -> copied(result, target, window)), copyHandler());
                } catch (RuntimeException e) {
                    main.post(() -> copied(android.view.PixelCopy.ERROR_UNKNOWN, target, window));
                }
            });
        }

        /**
         * If the Short has stood at the same time long enough for its last frame to be copied.
         * An unknown time, or a time that may be of another player, counts as playing.
         */
        private boolean videoStill(long now) {
            long time = -1L;
            try {
                if (VideoInformation.isShortsPlayerInFront()) time = VideoInformation.getVideoTime();
            } catch (RuntimeException | LinkageError ignored) {
            }
            if (time <= 0L || time != videoTime) {
                videoTime = time;
                videoTimeChanged = now;
                return false;
            }
            return now - videoTimeChanged >= STILL_MS;
        }

        private void copied(int result, android.graphics.Bitmap bitmap, RectF window) {
            busy = false;
            ShortsLayer layer = layerRef.get();
            if (!running || layer == null) return;
            if (result != android.view.PixelCopy.SUCCESS) {
                if (++failures >= 5) {
                    failures = 0;
                    pauseUntil = android.os.SystemClock.uptimeMillis() + 5000L;
                    front = null;
                    frontShader = null;
                    layer.invalidate();
                    if (!reportedFailure) {
                        reportedFailure = true;
                        android.util.Log.i("LiquidGlassNavigation", "v12.14 Shorts video glass paused; copy result=" + result);
                    }
                }
                return;
            }
            failures = 0;
            back = front;
            front = bitmap;
            frontWindow.set(window);
            if (lens == null) {
                lens = new android.graphics.RuntimeShader(LENS);
                paint.setShader(lens);
                lens.setFloatUniform("refraction", 9f * density, 14f * density);
                lens.setFloatUniform("blurPx", 3f * density);
            }
            frontShader = new android.graphics.BitmapShader(front, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            frontShader.setFilterMode(android.graphics.BitmapShader.FILTER_MODE_LINEAR);
            shaderDirty = true;
            if (!reportedActive) {
                reportedActive = true;
                android.util.Log.i("LiquidGlassNavigation", "v12.14 Shorts video glass active; copy="
                        + source(window) + " bitmap=" + bitmap.getWidth() + "x" + bitmap.getHeight());
            }
            layer.invalidate();
        }

        private static String source(RectF window) {
            return Math.round(window.width()) + "x" + Math.round(window.height());
        }

        /** Prepares the lens for this frame; false when no copied frame is available. */
        boolean beginDraw(int[] layerLocation) {
            if (lens == null || front == null || frontShader == null) return false;
            // Bitmap pixels -> layer coordinates, from where the area was when it was copied.
            matrix.setScale(frontWindow.width() / front.getWidth(), frontWindow.height() / front.getHeight());
            matrix.postTranslate(frontWindow.left - layerLocation[0], frontWindow.top - layerLocation[1]);
            if (shaderDirty || !matrix.equals(shaderMatrix)) {
                shaderMatrix.set(matrix);
                frontShader.setLocalMatrix(shaderMatrix);
                lens.setInputShader("video", frontShader);
                shaderDirty = false;
            }
            return true;
        }

        boolean drawCircle(Canvas canvas, float x, float y, float radius, float opacity) {
            if (lens == null || front == null) return false;
            lens.setFloatUniform("circle", x, y, radius, Math.min(1f, opacity));
            canvas.drawCircle(x, y, radius, paint);
            return true;
        }

        private boolean powerSaving(View view, long now) {
            if (now >= nextPowerCheck) {
                nextPowerCheck = now + 1000L;
                android.os.PowerManager pm = (android.os.PowerManager) view.getContext().getSystemService(android.content.Context.POWER_SERVICE);
                powerSave = pm != null && (pm.isPowerSaveMode()
                        || pm.getCurrentThermalStatus() >= android.os.PowerManager.THERMAL_STATUS_SEVERE);
                if (powerSave && front != null) {
                    front = null;
                    frontShader = null;
                    view.invalidate();
                }
            }
            return powerSave;
        }

        // The shown SurfaceView with a valid surface behind the circles (bounded walk).
        private android.view.SurfaceView findVideo(ShortsLayer layer) {
            layer.getLocationInWindow(layerAt);
            int cx = Math.round(layerAt[0] + regionInLayer.centerX()), cy = Math.round(layerAt[1] + regionInLayer.centerY());
            searchBudget = 800;
            return findVideo(layer.getRootView(), cx, cy, 0);
        }

        private android.view.SurfaceView findVideo(View v, int cx, int cy, int depth) {
            if (searchBudget-- <= 0 || depth > 48 || v.getVisibility() != View.VISIBLE) return null;
            if (v instanceof android.view.SurfaceView sv) {
                if (!sv.getHolder().getSurface().isValid()) return null;
                sv.getLocationInWindow(videoAt);
                return cx >= videoAt[0] && cy >= videoAt[1]
                        && cx < videoAt[0] + sv.getWidth() && cy < videoAt[1] + sv.getHeight() ? sv : null;
            }
            if (v instanceof ViewGroup g) {
                for (int i = 0; i < g.getChildCount(); i++) {
                    android.view.SurfaceView found = findVideo(g.getChildAt(i), cx, cy, depth + 1);
                    if (found != null) return found;
                }
            }
            return null;
        }

        private static synchronized android.os.Handler copyHandler() {
            if (copyHandler == null) {
                copyThread = new android.os.HandlerThread("LiquidShortsCopy");
                copyThread.start();
                copyHandler = new android.os.Handler(copyThread.getLooper());
            }
            return copyHandler;
        }
    }

    // V12.11 Shorts image posts. Their action buttons are under posts_content_root, outside
    // reel_player_overlay_container, so the upstream column never sees them. The circles are
    // drawn in the ViewOverlay of the nearest earlier sibling that covers the buttons (the post
    // image host): above the image, below the native icons. No View is added to Litho hosts,
    // no capture and no extra frames; targets are found on the upstream 250ms scan and the
    // geometry follows the existing Shorts pre-draw.
    private static int postRootId = -1;
    private static final java.util.Map<View, PostGlass> posts = new java.util.WeakHashMap<>();

    /** Called from the upstream overlay search for every ViewGroup it visits. */
    public static void notePostRoot(ViewGroup group) {
        if (postRootId == -1) {
            postRootId = group.getResources().getIdentifier("posts_content_root", "id",
                    group.getContext().getPackageName());
        }
        if (postRootId != 0 && group.getId() == postRootId && !posts.containsKey(group)) {
            posts.put(group, new PostGlass(group));
        }
    }

    // V12.18.3: Shorts top bar. Device diagnostics (V12.18–V12.18.2) showed the Shorts header
    // is Toolbar@toolbar > FrameLayout > FrameLayout > Litho host, with search and "more" as
    // clickable ComponentHost cells (40dp) that each hold one 24dp ImageView. The app toolbar
    // hook never sees them. Style them on the existing Shorts button scan: cached toolbar,
    // a walk of a few toolbar views, no frame requests. Each surface is bound to the cell's
    // content description so a recycled Litho host never keeps a circle for other content.
    private static WeakReference<View> shortsToolbar = new WeakReference<>(null);
    private static int toolbarId = -1;

    static void scanShortsToolbar(View from) {
        if (from == null || !from.isAttachedToWindow()) return;
        View toolbar = shortsToolbar.get();
        if (toolbar == null || !toolbar.isAttachedToWindow()) {
            if (toolbarId == -1)
                toolbarId = from.getResources().getIdentifier("toolbar", "id", from.getContext().getPackageName());
            if (toolbarId == 0) return;
            toolbar = from.getRootView().findViewById(toolbarId);
            shortsToolbar = new WeakReference<>(toolbar);
            if (toolbar == null) return;
        }
        toolbarScanned = android.os.SystemClock.uptimeMillis();
        diagScan = true;
        try {
            if (toolbar.isShown()) visitShortsToolbar(toolbar, 0, from.getResources().getDisplayMetrics().density);
        } finally {
            diagScan = false;
        }
    }

    // V12.29: the header changes its buttons when a Short is paused or resumed. The toolbar found by a
    // recent scan is checked again in the same frame, so a new button is never drawn without its circle.
    private static long toolbarScanned = -10000L;

    private static void refreshShortsToolbar() {
        View toolbar = shortsToolbar.get();
        if (toolbar == null || !toolbar.isAttachedToWindow() || !toolbar.isShown()
                || android.os.SystemClock.uptimeMillis() - toolbarScanned > 600L) return;
        visitShortsToolbar(toolbar, 0, toolbar.getResources().getDisplayMetrics().density);
    }

    private static void visitShortsToolbar(View v, int depth, float density) {
        if (!(v instanceof ViewGroup group) || depth > 6) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE) continue;
            CharSequence desc = child.getContentDescription();
            if (child.isClickable() && lithoLike(child) && child instanceof ViewGroup cell && cell.getChildCount() == 1
                    && cell.getChildAt(0) instanceof ImageView icon && desc != null && desc.length() > 0
                    && icon.getWidth() > 0 && icon.getWidth() <= 32f * density) {
                installBound(cell, icon, desc.toString());
            } else {
                if (diagScan && child.isClickable()) diagSkippedCell(child);
                visitShortsToolbar(child, depth + 1, density);
            }
        }
    }

    // V12.29 TEMPORARY diagnostics: what the Shorts action buttons look like to the circles. Upstream 250ms scan only,
    // changed lines only, at most 40 lines and 400 checks per process. Class names, sizes and states only,
    // never the text of a view. No pixels, no extra frames.
    private static final int DIAG_MAX = 40;
    private static int diagLines, diagChecks, diagTopChecks, diagTopLines;
    private static boolean diagScan;
    private static final java.util.Set<String> diagSeen = new java.util.HashSet<>();

    private static void diag(String line) {
        if (diagLines >= DIAG_MAX || !diagSeen.add(line)) return;
        diagLines++;
        android.util.Log.i("LiquidGlassNavigation", "SHORTS_DIAG " + line);
    }

    private static String diagView(View v) {
        CharSequence desc = v.getContentDescription();
        return v.getClass().getName() + " " + v.getWidth() + "x" + v.getHeight() + "@" + v.getLeft() + "," + v.getTop()
                + (v.isClickable() ? " click" : "") + (desc != null && desc.length() > 0 ? " desc" : "")
                + (v.getVisibility() == View.VISIBLE ? "" : " hidden") + (v.getAlpha() == 1f ? "" : " a=" + v.getAlpha());
    }

    private static void diagTree(View v, int depth, int maxDepth, int[] budget, StringBuilder out) {
        if (budget[0]-- <= 0) return;
        out.append(depth == 0 ? "" : " ").append(depth).append(":[").append(diagView(v)).append(']');
        if (depth < maxDepth && v instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) diagTree(group.getChildAt(i), depth + 1, maxDepth, budget, out);
        }
    }

    private static void diagSkippedCell(View cell) {
        // Has its own small budget, so it cannot use up the one of the action buttons.
        if (diagTopChecks >= 300 || diagTopLines >= 10) return;
        diagTopChecks++;
        StringBuilder out = new StringBuilder("top skipped ");
        diagTree(cell, 0, 2, new int[]{6}, out);
        final int before = diagLines;
        diag(out.toString());
        if (diagLines != before) diagTopLines++;
    }

    /** Called from the upstream button scan with every action button it found (the last one is the sound). */
    static void diagShortsButtons(ViewGroup overlay, List<View> buttons, int targets) {
        if (diagLines >= DIAG_MAX || diagChecks >= 400 || !overlay.isShown()) return;
        diagChecks++;
        try {
            StringBuilder out = new StringBuilder("buttons=").append(buttons.size()).append(" targets=").append(targets)
                    .append(" overlay=").append(overlay.getWidth()).append('x').append(overlay.getHeight());
            for (View button : buttons) {
                View icon = ShortsActionButtonsPatch.findGlassIcon(button);
                out.append(" | ").append(button.getWidth()).append('x').append(button.getHeight()).append(" icon=")
                        .append(icon == button ? "self" : icon.getClass().getSimpleName() + " " + icon.getWidth() + "x" + icon.getHeight())
                        .append(" drawn=").append(ShortsActionButtonsPatch.findGlassIconBounds(icon).toShortString());
            }
            diag(out.toString());
            if (!buttons.isEmpty()) {
                StringBuilder tree = new StringBuilder("first ");
                diagTree(buttons.get(0), 0, 4, new int[]{10}, tree);
                diag(tree.toString());
            } else {
                StringBuilder tree = new StringBuilder("overlay ");
                diagTree(overlay, 0, 8, new int[]{30}, tree);
                diag(tree.toString());
            }
        } catch (RuntimeException ex) {
            diagLines = DIAG_MAX;
        }
    }

    /** Called from the upstream Shorts pre-draw listener. */
    public static void onShortsFrame(boolean scan) {
        try {
            refreshShortsToolbar();
        } catch (RuntimeException ignored) {
        }
        if (posts.isEmpty()) return;
        try {
            for (PostGlass glass : posts.values()) glass.update(scan);
        } catch (RuntimeException ignored) {
        }
    }

    private static final class PostGlass extends Drawable {
        private static final int MAX = 8;
        private final WeakReference<ViewGroup> rootRef;
        private final float density;
        private WeakReference<View> hostRef = new WeakReference<>(null);
        @SuppressWarnings("unchecked")
        private final WeakReference<View>[] cells = new WeakReference[MAX], icons = new WeakReference[MAX];
        private final float[] x = new float[MAX], y = new float[MAX], radius = new float[MAX],
                opacity = new float[MAX], offset = new float[MAX], base = new float[MAX];
        private final RippleFit[] ripples = new RippleFit[MAX];
        private int count;
        private final int[] hostLocation = new int[2], location = new int[2], cellLocation = new int[2];
        private final List<View> found = new ArrayList<>();
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix gradientMatrix = new Matrix();
        private final LinearGradient fillGradient = new LinearGradient(0,0,1,1,
                new int[]{0x66FFFFFF,0x45151515,0x73101010,0x48FFFFFF},
                new float[]{0f,0.30f,0.76f,1f},Shader.TileMode.CLAMP);
        private final LinearGradient rimGradient = new LinearGradient(0,0,1,1,
                new int[]{0xB0FFFFFF,0x48FFFFFF,0x18FFFFFF,0x78FFFFFF},
                new float[]{0f,0.25f,0.70f,1f},Shader.TileMode.CLAMP);

        PostGlass(ViewGroup root) {
            rootRef = new WeakReference<>(root);
            density = root.getResources().getDisplayMetrics().density;
            for (int i = 0; i < MAX; i++) ripples[i] = new RippleFit();
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(Math.max(0.8f, 0.85f * density));
            fill.setShader(fillGradient);
            rim.setShader(rimGradient);
        }

        void update(boolean scan) {
            ViewGroup root = rootRef.get();
            if (root == null || !root.isAttachedToWindow()) {
                release();
                return;
            }
            if (scan) rebuild(root);
            View host = hostRef.get();
            if (host == null || count == 0) return;
            if (getBounds().width() != host.getWidth() || getBounds().height() != host.getHeight()) {
                setBounds(0, 0, host.getWidth(), host.getHeight());
            }
            boolean changed = false;
            boolean shown = root.isShown() && host.isShown();
            host.getLocationInWindow(hostLocation);
            float want = 19f * density, stroke = rim.getStrokeWidth() / 2f, gap = 3f * density;
            for (int i = 0; i < count; i++) {
                View cell = cells[i].get(), icon = icons[i].get();
                float a = !shown || cell == null || icon == null ? 0f : visibleAlpha(icon, root);
                if (a <= 0.01f || icon.getWidth() <= 0 || icon.getHeight() <= 0) {
                    releaseIcon(i);
                    ripples[i].release();
                    if (opacity[i] != 0f) { opacity[i] = 0f; changed = true; }
                    base[i] = Float.NaN;
                    continue;
                }
                // Only an icon translation we set is ours; never fight a native animation.
                boolean owns = icon.getTranslationY() == offset[i];
                if (!owns) offset[i] = 0f;
                icon.getLocationInWindow(location);
                float cx = location[0] - hostLocation[0] + icon.getWidth() / 2f;
                float baseY = location[1] - offset[i] - hostLocation[1] + icon.getHeight() / 2f;
                base[i] = baseY;
                float limit = baseY + icon.getHeight() / 2f + 3.5f * density - gap - stroke;
                // Same Litho lift as the video circles: icon and circle move up together,
                // only within the unclipped room above the icon in its own cell.
                float lift = 0f;
                if (owns && cell.getClass().getName().equals("com.facebook.litho.ComponentHost")
                        && icon.getHeight() >= 20f * density && icon.getHeight() <= 32f * density
                        && cell.getHeight() >= 58f * density) {
                    cell.getLocationInWindow(cellLocation);
                    float baseTop = location[1] - offset[i] - cellLocation[1];
                    float room = iconRoomAbove(icon, cell, baseTop);
                    float need = Math.max(0f, baseY + want - limit);
                    lift = Math.min((float) Math.ceil(need), (float) Math.floor(room));
                }
                float cy = baseY;
                if (owns) {
                    float newOffset = -lift;
                    if (icon.getTranslationY() != newOffset) icon.setTranslationY(newOffset);
                    offset[i] = newOffset;
                    cy = baseY + newOffset;
                } else {
                    cy = location[1] - hostLocation[1] + icon.getHeight() / 2f;
                }
                float r = Math.min(want, limit - cy);
                // Keep clear of the label of the button above.
                for (int j = 0; j < count; j++) {
                    if (j != i && !Float.isNaN(base[j]) && base[j] < baseY && baseY - base[j] <= 64f * density) {
                        r = Math.min(r, Math.max(0f, cy - base[j] - 32f * density));
                    }
                }
                if (r < 10f * density) a = 0f;
                ripples[i].fit(cell, cx + hostLocation[0], cy + hostLocation[1], a > 0f ? r : 0f);
                if (x[i] != cx || y[i] != cy || radius[i] != r || opacity[i] != a) {
                    x[i] = cx; y[i] = cy; radius[i] = r; opacity[i] = a; changed = true;
                }
            }
            if (changed) invalidateSelf();
        }

        private void rebuild(ViewGroup root) {
            found.clear();
            if (root.isShown() && root.getWidth() > 0) {
                root.getLocationInWindow(location);
                findButtons(root, root, location[0], location[1], 0);
            }
            if (found.size() < 3) found.clear();
            View host = found.isEmpty() ? null : findHost(root);
            if (host == null) found.clear();
            boolean same = found.size() == count && host == hostRef.get();
            for (int i = 0; same && i < count; i++) same = cells[i].get() == found.get(i);
            if (same) return;
            release();
            if (host == null) return;
            for (View cell : found) {
                View icon = firstImage(cell, 0);
                cells[count] = new WeakReference<>(cell);
                icons[count] = new WeakReference<>(icon);
                offset[count] = 0f;
                opacity[count] = 0f;
                base[count] = Float.NaN;
                count++;
            }
            hostRef = new WeakReference<>(host);
            setBounds(0, 0, host.getWidth(), host.getHeight());
            host.getOverlay().add(this);
        }

        // The upstream action button rules, relative to the post root.
        private void findButtons(View root, View v, int rootX, int rootY, int depth) {
            if (found.size() >= MAX || depth > 30 || v.getVisibility() != View.VISIBLE) return;
            if (v != root && (v.isClickable() || v.getContentDescription() != null)
                    && v.getWidth() <= 110f * density && v.getHeight() >= 28f * density
                    && v.getHeight() <= 140f * density) {
                v.getLocationInWindow(location);
                if (location[0] - rootX + v.getWidth() >= root.getWidth() - 48f * density
                        && location[1] - rootY >= root.getHeight() / 4) {
                    View icon = firstImage(v, 0);
                    // Action icons are 24dp; skip larger artwork.
                    if (icon != null && icon.getHeight() >= 16f * density && icon.getHeight() <= 26f * density) {
                        found.add(v);
                    }
                    return;
                }
            }
            if (v instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount() && found.size() < MAX; i++) {
                    findButtons(root, group.getChildAt(i), rootX, rootY, depth + 1);
                }
            }
        }

        // Nearest earlier sibling, on the path from the buttons up to the post root, that
        // covers every button: it is drawn below the buttons, so its overlay is too.
        private View findHost(ViewGroup root) {
            int left = Integer.MAX_VALUE, top = Integer.MAX_VALUE, right = Integer.MIN_VALUE, bottom = Integer.MIN_VALUE;
            for (View cell : found) {
                cell.getLocationInWindow(location);
                left = Math.min(left, location[0]);
                top = Math.min(top, location[1]);
                right = Math.max(right, location[0] + cell.getWidth());
                bottom = Math.max(bottom, location[1] + cell.getHeight());
            }
            View child = found.get(0);
            for (int level = 0; level < 12 && child != root && child.getParent() instanceof ViewGroup parent; level++) {
                for (int i = parent.indexOfChild(child) - 1; i >= 0; i--) {
                    View sibling = parent.getChildAt(i);
                    if (sibling.getVisibility() != View.VISIBLE || sibling.getWidth() <= 0 || sibling.getHeight() <= 0) continue;
                    sibling.getLocationInWindow(location);
                    if (location[0] <= left && location[1] <= top
                            && location[0] + sibling.getWidth() >= right && location[1] + sibling.getHeight() >= bottom) {
                        return sibling;
                    }
                }
                child = parent;
            }
            return null;
        }

        private static View firstImage(View v, int depth) {
            if (v instanceof ImageView) return v;
            if (depth < 8 && v instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    View r = firstImage(group.getChildAt(i), depth + 1);
                    if (r != null) return r;
                }
            }
            return null;
        }

        private static float visibleAlpha(View v, View ancestor) {
            float a = 1f;
            while (v != ancestor) {
                if (v == null || v.getVisibility() != View.VISIBLE || !v.isAttachedToWindow()) return 0f;
                a *= v.getAlpha();
                if (!(v.getParent() instanceof View parent)) return 0f;
                v = parent;
            }
            return a;
        }

        private float iconRoomAbove(View icon, View cell, float baseTop) {
            if (icon == cell || icon.isClickable() || icon.isLongClickable()) return 0f;
            View v = icon;
            for (int depth = 0; v != cell && depth < 8; depth++) {
                if (!(v.getParent() instanceof ViewGroup parent)) return 0f;
                if (parent != cell && (parent.getClipChildren() || parent.getClipToPadding())) return 0f;
                v = parent;
            }
            if (v != cell) return 0f;
            return Math.max(0f, Math.min(7.5f * density, baseTop - cell.getPaddingTop() - density));
        }

        private void releaseIcon(int i) {
            View icon = icons[i] == null ? null : icons[i].get();
            if (icon != null && offset[i] != 0f && icon.getTranslationY() == offset[i]) icon.setTranslationY(0f);
            offset[i] = 0f;
        }

        private void release() {
            for (int i = 0; i < count; i++) {
                releaseIcon(i);
                ripples[i].release();
                cells[i] = null;
                icons[i] = null;
            }
            count = 0;
            View host = hostRef.get();
            if (host != null) host.getOverlay().remove(this);
            hostRef = new WeakReference<>(null);
        }

        @Override public void draw(Canvas canvas) {
            // A recycled host must not keep drawing circles of a post that is gone.
            ViewGroup root = rootRef.get();
            View v = hostRef.get();
            if (root == null || v == null || !root.isAttachedToWindow()) return;
            for (int depth = 0; v != root; depth++) {
                if (depth > 24 || !(v.getParent() instanceof View parent)) return;
                v = parent;
            }
            for (int i = 0; i < count; i++) {
                float r = radius[i];
                if (opacity[i] <= 0f || r <= 0f) continue;
                gradientMatrix.setScale(2f * r, 2f * r);
                gradientMatrix.postTranslate(x[i] - r, y[i] - r);
                fillGradient.setLocalMatrix(gradientMatrix);
                rimGradient.setLocalMatrix(gradientMatrix);
                int alpha = Math.round(255f * Math.min(1f, opacity[i]));
                fill.setAlpha(alpha);
                rim.setAlpha(alpha);
                canvas.drawCircle(x[i], y[i], r, fill);
                canvas.drawCircle(x[i], y[i], r, rim);
            }
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static boolean safeBackground(Drawable original) {
        if (original == null) return true;
        if (original instanceof ColorDrawable color) return (color.getColor() >>> 24) == 0;
        if (original instanceof RippleDrawable ripple) {
            // Do not wrap a ripple that also draws a nontransparent native button fill.
            for (int i = 0; i < ripple.getNumberOfLayers(); i++) {
                if (ripple.getId(i) == android.R.id.mask) continue;
                Drawable content = ripple.getDrawable(i);
                if (!(content instanceof ColorDrawable color) || (color.getColor() >>> 24) != 0) return false;
            }
            return true;
        }
        return false;
    }

    private static void install(View view, View icon, boolean shorts) {
        install(view, icon, shorts, shorts || Utils.isDarkModeEnabled(), null);
    }

    /** Shorts top bar cell: dark style over video, bound to its content description. */
    private static void installBound(View view, View icon, String desc) {
        if (view.getBackground() instanceof ButtonBackground current) {
            current.surface.setAnchor(icon);
            current.surface.bind(desc);
            return;
        }
        install(view, icon, false, true, desc);
    }

    private static void install(View view, View icon, boolean shorts, boolean dark, String desc) {
        if (!isPatchIncluded() || view == null) return;
        try {
            Drawable original = view.getBackground();
            if (original instanceof ButtonBackground current) {
                current.surface.setAnchor(icon);
                return;
            }
            if (view.getBackgroundTintList() != null) return;
            boolean safe = safeBackground(original);
            // Recognized toolbar actions may have a native decorative background.
            // Keep it below the circle rather than replacing it. Shorts still
            // use the conservative transparent/ripple background policy.
            if (shorts && !safe) return;
            boolean relative = view.isPaddingRelative();
            int left = relative ? view.getPaddingStart() : view.getPaddingLeft();
            int right = relative ? view.getPaddingEnd() : view.getPaddingRight();
            int top = view.getPaddingTop(), bottom = view.getPaddingBottom();
            GlassSurface glass = new GlassSurface(view.getResources().getDisplayMetrics().density,
                    shorts, dark, view, icon);
            glass.bind(desc);
            ButtonBackground background = new ButtonBackground(glass, original, safe);
            view.setBackground(background);
            // View.setBackground detaches the old callback; it is now the ripple layer's callback.
            if (original != null) original.setCallback(background);
            if (relative) view.setPaddingRelative(left, top, right, bottom);
            else view.setPadding(left, top, right, bottom);
        } catch (RuntimeException ex) {
            android.util.Log.w("LiquidGlassNavigation", "Button surface fallback", ex);
        }
    }

    private static final class ButtonBackground extends LayerDrawable {
        final GlassSurface surface;
        ButtonBackground(GlassSurface surface, Drawable original, boolean safe) {
            super(original == null ? new Drawable[]{surface}
                    : safe ? new Drawable[]{surface, original} : new Drawable[]{original, surface});
            this.surface = surface;
            setPaddingMode(PADDING_MODE_STACK);
        }
    }

    private static final class GlassSurface extends Drawable {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF shape = new RectF();
        private final float density;
        private final boolean shorts, dark;
        private final WeakReference<View> owner;
        private WeakReference<View> anchor;
        private float radius;
        private int alpha = 255;
        private final int[] labelBudget = new int[1];
        private float labelTop = Float.NaN, cachedIconTop = Float.NaN;
        private int cachedHostW = -1, cachedHostH = -1, cachedIconH = -1;
        private float ownedScale = 1f;
        private WeakReference<View> shiftedLabel = new WeakReference<>(null);
        private View measuredLabel;
        private int labelCount;
        private float iconOffset, labelOffset;
        private float labelBottom;
        private String boundDesc;

        // V12.29: a reused cell keeps its icon view, so nothing else redraws the circle for the new content.
        void bind(String desc) {
            if (java.util.Objects.equals(boundDesc, desc)) return;
            boundDesc = desc;
            invalidateSelf();
        }

        GlassSurface(float density, boolean shorts, boolean dark, View owner, View icon) {
            this.density = density;
            this.shorts = shorts;
            this.dark = dark;
            this.owner = new WeakReference<>(owner);
            this.anchor = new WeakReference<>(icon);
            rim.setStyle(Paint.Style.STROKE);
        }

        void setAnchor(View icon) {
            if (anchor.get() == icon) return;
            View old = anchor.get();
            if (old != null && ownedScale != 1f && old.getScaleX() == ownedScale && old.getScaleY() == ownedScale) {
                old.setScaleX(1f);
                old.setScaleY(1f);
            }
            ownedScale = 1f;
            restoreOffset(old,iconOffset);
            restoreOffset(shiftedLabel.get(),labelOffset);
            iconOffset = labelOffset = 0f;
            shiftedLabel.clear();
            anchor = new WeakReference<>(icon);
            cachedHostW = -1;
            invalidateSelf();
        }

        private static float topInHost(View child, View host) {
            float top = 0f;
            View current = child;
            while (current != host && current.getParent() instanceof View parent) {
                top += current.getTop()+current.getTranslationY()-parent.getScrollY();
                current = parent;
            }
            return current == host ? top : Float.NaN;
        }

        // Search only the recognized action cell, not the window or video hierarchy.
        // TextView labels and custom leaf label views below the icon are obstacles.
        private void findLabelTop(View child, View host, View icon, float iconCenter) {
            if (labelBudget[0]-- <= 0 || child == icon || child.getVisibility() != View.VISIBLE) return;
            if (child != host && (child instanceof TextView
                    || (!(child instanceof ViewGroup) && !(child instanceof ImageView)))) {
                float top = topInHost(child, host);
                if (child.getHeight() > 0 && child.getWidth() > 0 && top >= iconCenter) {
                    labelCount++;
                    if (Float.isNaN(labelTop) || top < labelTop) {
                        labelTop = top;
                        labelBottom = top+child.getHeight();
                        measuredLabel = child instanceof TextView ? child : null;
                    }
                }
                return;
            }
            if (child instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount() && labelBudget[0] > 0; i++)
                    findLabelTop(group.getChildAt(i), host, icon, iconCenter);
            }
        }

        private void measureLabels(View host, View icon, float top) {
            cachedHostW = host.getWidth();
            cachedHostH = host.getHeight();
            cachedIconH = icon.getHeight();
            cachedIconTop = top;
            labelTop = Float.NaN;
            measuredLabel = null;
            labelCount = 0;
            labelBudget[0] = 48;
            findLabelTop(host, host, icon, top+icon.getHeight()/2f);
        }

        private float safeBottom(View host, View icon, float top) {
            // If a Litho label is not a separate view, reserve the native icon's
            // lower edge. A circle must never be pushed down into the count.
            return Float.isNaN(labelTop) ? top+icon.getHeight()
                    : Math.min(host.getHeight(), labelTop-3f*density);
        }

        private static void restoreOffset(View v, float offset) {
            if (v != null && offset != 0f && v.getTranslationY() == offset) v.setTranslationY(0f);
        }

        // Only move a native child when we own its translation and its parent has room.
        private static float roomBelow(View v, float owned) {
            if (!(v.getParent() instanceof View parent) || v.getTranslationY() != owned) return 0f;
            return Math.max(0f,parent.getHeight()-v.getBottom());
        }

        void refreshShortsLayout() {
            if (!shorts) return;
            View host = owner.get(), icon = anchor.get();
            if (host == null || icon == null || host == icon || icon.getHeight() <= 0) return;
            float top = topInHost(icon,host);
            if (Float.isNaN(top)) return;
            float oldLabel = labelTop;
            measureLabels(host,icon,top);
            View label = measuredLabel;
            // Never retain a strong reference to a recycled child.
            measuredLabel = null;
            View previousLabel = shiftedLabel.get();
            if (previousLabel != label || labelCount != 1) {
                restoreOffset(previousLabel,labelOffset);
                labelOffset = 0f;
                shiftedLabel.clear();
            }
            if (labelCount == 1 && label != null && icon.getTranslationY() == iconOffset
                    && label.getTranslationY() == labelOffset) {
                // Allocate an icon slot and a label slot from existing vertical slack.
                // Native positions are recovered by removing only our own offsets.
                float baseTop = top-iconOffset;
                float baseCenter = baseTop+icon.getHeight()/2f;
                float baseLabel = labelTop-labelOffset;
                float baseLabelBottom = labelBottom-labelOffset;
                float stroke = Math.max(0.8f,0.85f*density)/2f;
                float desired = Math.min(22f*density,Math.min(host.getWidth()/2f-stroke,
                        (Math.min(icon.getWidth(),icon.getHeight())+16f*density)/2f));
                float labelRoom = Math.min(10f*density,Math.min(roomBelow(label,labelOffset),
                        Math.max(0f,host.getHeight()-baseLabelBottom-2f*density)));
                float iconRoom = Math.min(10f*density,roomBelow(icon,iconOffset));
                float bottomLimit = baseLabel+labelRoom-3f*density-stroke;
                float fit = Math.min(desired,Math.min(bottomLimit/2f-stroke,
                        Math.min(baseCenter+iconRoom-stroke,bottomLimit-baseCenter)));
                if (fit > 0f) {
                    float center = Math.max(baseCenter,fit+stroke);
                    float moveIcon = Math.max(0f,Math.min(iconRoom,center-baseCenter));
                    float moveLabel = Math.max(0f,Math.min(labelRoom,
                            baseCenter+moveIcon+fit+stroke+3f*density-baseLabel));
                    if (Math.abs(moveIcon-iconOffset)>0.01f) icon.setTranslationY(moveIcon);
                    if (Math.abs(moveLabel-labelOffset)>0.01f) label.setTranslationY(moveLabel);
                    iconOffset = moveIcon;
                    labelOffset = moveLabel;
                    shiftedLabel = new WeakReference<>(label);
                    top = baseTop+iconOffset;
                    measureLabels(host,icon,top);
                    measuredLabel = null;
                }
            }
            if (Float.compare(oldLabel,labelTop) != 0) invalidateSelf();
            if (icon.isClickable() || icon.isLongClickable()
                    || icon.getScaleX() != ownedScale || icon.getScaleY() != ownedScale) return;
            float iw = icon.getWidth(), ih = icon.getHeight();
            if (iw < 20f*density || ih < 20f*density || iw > 40f*density || ih > 40f*density) return;
            float cy = top+ih/2f;
            float available = Math.min(cy, safeBottom(host,icon,top)-cy);
            float scale = Math.max(1f,Math.min(1.20f,
                    Math.min(2f*available/ih,host.getWidth()/iw)));
            if (Math.abs(scale-ownedScale) > 0.01f) {
                ownedScale = scale;
                icon.setScaleX(scale);
                icon.setScaleY(scale);
            }
        }

        @Override protected void onBoundsChange(Rect b) {
            super.onBoundsChange(b);
            updateShape(b);
        }

        private void updateShape(Rect b) {
            float w = b.width(), h = b.height();
            View host = owner.get(), icon = anchor.get();
            if (host != null && boundDesc != null && (host.getContentDescription() == null
                    || !boundDesc.contentEquals(host.getContentDescription()))) {
                shape.setEmpty();
                return;
            }
            if (host == null || icon == null || w < 24f*density || h < 24f*density
                    || w > 100f*density || h > 130f*density) {
                shape.setEmpty();
                return;
            }
            float cx = icon.getWidth()/2f, cy = icon.getHeight()/2f;
            View current = icon;
            // Follow the icon rather than the entire label/count cell.
            while (current != host && current.getParent() instanceof View parent) {
                cx += current.getLeft()+current.getTranslationX()-parent.getScrollX();
                cy += current.getTop()+current.getTranslationY()-parent.getScrollY();
                current = parent;
            }
            if (current != host || icon.getWidth() <= 0 || icon.getHeight() <= 0) {
                shape.setEmpty();
                return;
            }
            // V12.19.1: Shorts top bar cells (bound) match the 38dp Shorts action circles.
            float diameter = Math.min(Math.min(w,h)-3f*density,(shorts ? 48f : boundDesc != null ? 38f : 44f)*density);
            if (shorts) diameter = Math.min(diameter,Math.min(icon.getWidth(),icon.getHeight())+16f*density);
            if (diameter <= 0f) { shape.setEmpty(); return; }
            float r = diameter/2f;
            if (shorts) {
                float top = cy-icon.getHeight()/2f;
                if (cachedHostW != host.getWidth() || cachedHostH != host.getHeight()
                        || cachedIconH != icon.getHeight() || cachedIconTop != top) {
                    measureLabels(host,icon,top);
                    measuredLabel = null;
                }
                // Keep the icon center; shrink the rim instead of clamping the
                // center downward. Include half the stroke in the clearance.
                float clearance = Math.max(0.8f,0.85f*density)/2f;
                r = Math.min(r,Math.min(Math.min(cx,w-cx),Math.min(cy,safeBottom(host,icon,top)-cy))-clearance);
                if (r <= 0f) { shape.setEmpty(); return; }
                cx += b.left;
                cy += b.top;
            } else {
                cx = Math.max(b.left+r,Math.min(b.right-r,b.left+cx));
                cy = Math.max(b.top+r,Math.min(b.bottom-r,b.top+cy));
            }
            float left=cx-r, top=cy-r, right=cx+r, bottom=cy+r;
            if (shape.left==left && shape.top==top && shape.right==right && shape.bottom==bottom) return;
            shape.set(left,top,right,bottom);
            radius = r;
            fill.setShader(new LinearGradient(shape.left,shape.top,shape.right,shape.bottom,
                    dark ? (shorts ? new int[]{0x55FFFFFF,0x40151515,0x73101010,0x48FFFFFF}
                                   : new int[]{0x40FFFFFF,0x33151515,0x64101010,0x38FFFFFF})
                         : new int[]{0xBCFFFFFF,0x65FFFFFF,0x30000000,0x90FFFFFF},
                    new float[]{0f,0.30f,0.76f,1f}, Shader.TileMode.CLAMP));
            rim.setStrokeWidth(Math.max(0.8f,0.85f*density));
            rim.setShader(new LinearGradient(shape.left,shape.top,shape.right,shape.bottom,
                    dark ? new int[]{0xB0FFFFFF,0x48FFFFFF,0x18FFFFFF,0x78FFFFFF}
                         : new int[]{0xE8FFFFFF,0x7AFFFFFF,0x36000000,0xA8FFFFFF},
                    new float[]{0f,0.25f,0.70f,1f},Shader.TileMode.CLAMP));
        }

        @Override public void draw(Canvas canvas) {
            updateShape(getBounds());
            if (shape.isEmpty()) return;
            canvas.drawCircle(shape.centerX(),shape.centerY(),radius,fill);
            canvas.drawCircle(shape.centerX(),shape.centerY(),radius,rim);
        }
        @Override public void setAlpha(int value) {
            if (alpha == value) return;
            alpha=value; fill.setAlpha(value); rim.setAlpha(value); invalidateSelf();
        }
        @Override public void setColorFilter(ColorFilter filter) {
            fill.setColorFilter(filter); rim.setColorFilter(filter); invalidateSelf();
        }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
