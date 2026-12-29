package com.waze.gw;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

/** A non-interactive marker in the same map-only layer as the speedometer. */
final class DrivePinView extends View {
    private static final String[] CORNERS={"getTopLeft","getTopRight","getBottomRight","getBottomLeft"};
    private final DrivePinMotion motion=new DrivePinMotion();
    private final float[] at=new float[3];
    private final float dp;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Path arrow=new Path();
    private Bitmap bitmap;
    private BitmapShader avatar;
    private Object previous;
    private DrivePinMotion.Camera camera;
    private final Rect drawerBounds=new Rect();
    private final int[] location=new int[2];
    private final android.view.ViewTreeObserver.OnPreDrawListener trackDrawer=this::updateDrawer;
    private View etaBar;
    private int barContentId,drawerTop=Integer.MAX_VALUE;
    private long nextLookup;

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        barContentId=getResources().getIdentifier("main_bar_content_container","id",getContext().getPackageName());
        if (barContentId==0) barContentId=getResources().getIdentifier("main_bar_content_container","id","com.waze");
        if (barContentId!=0) getViewTreeObserver().addOnPreDrawListener(trackDrawer);
    }

    @Override protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(trackDrawer);
        etaBar=null;
        nextLookup=0;
        drawerTop=Integer.MAX_VALUE;
        super.onDetachedFromWindow();
    }

    // The ETA drawer slides inside the map's own layer. It can move while the camera is still.
    private boolean updateDrawer() {
        if (etaBar!=null && !etaBar.isAttachedToWindow()) etaBar=null;
        if (etaBar==null && SystemClock.uptimeMillis()>=nextLookup) {
            View content=getRootView().findViewById(barContentId);
            if (content!=null && content.getParent() instanceof View) etaBar=(View)content.getParent();
            nextLookup=SystemClock.uptimeMillis()+500;
        }
        int top=Integer.MAX_VALUE;
        if (etaBar!=null && etaBar.isShown() && etaBar.getAlpha()>0 &&
                etaBar.getGlobalVisibleRect(drawerBounds) && drawerBounds.width()>=getWidth()*.75f) {
            getLocationInWindow(location);
            top=drawerBounds.top-location[1];
        }
        if (top!=drawerTop) {
            drawerTop=top;
            invalidate();
        }
        return true;
    }

    DrivePinView(Context context,Bitmap pin) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        dp=getResources().getDisplayMetrics().density;
        setPin(pin);
        arrow.moveTo(29*dp,0);
        arrow.lineTo(17*dp,-10*dp);
        arrow.lineTo(17*dp,10*dp);
        arrow.close();
    }

    void setPin(Bitmap pin) {
        if (bitmap==pin) return;
        avatar=null;
        bitmap=pin;
        if (pin!=null && !pin.isRecycled()) {
            avatar=new BitmapShader(pin,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
            // live_drive_participant_pin.xml (5.27): 54 x 58 dp, image padding 12/6/12/21.
            // Sample the image itself, excluding the native pin's border, shadow and tail.
            float sx=pin.getWidth()/54f, sy=pin.getHeight()/58f;
            float side=Math.min(30*sx,31*sy);
            Matrix matrix=new Matrix();
            matrix.setTranslate(-27*sx,-21.5f*sy);
            matrix.postScale(36*dp/side,36*dp/side);
            avatar.setLocalMatrix(matrix);
        }
        invalidate();
    }

    void position(double lat,double lon,long now,double[] ahead) {
        motion.update(lat,lon,now,ahead);
        postInvalidateOnAnimation();
    }

    private static DrivePinMotion.Camera read(Object event) {
        if (event==null) return null;
        try {
            Object area=event.getClass().getMethod("getNewArea").invoke(event);
            Object polygon=area.getClass().getMethod("getViewportCornersPolygon").invoke(area);
            double[] positions=new double[8];
            for (int i=0;i<4;i++) {
                Object point=polygon.getClass().getMethod(CORNERS[i]).invoke(polygon);
                positions[i*2]=((Number)point.getClass().getMethod("getLatitude").invoke(point)).doubleValue()/1e6;
                positions[i*2+1]=((Number)point.getClass().getMethod("getLongitude").invoke(point)).doubleValue()/1e6;
            }
            return DrivePinMotion.Camera.from(positions);
        } catch (ReflectiveOperationException | RuntimeException ignored) { return null; }
    }

    // Slide a pinned marker inward along its bearing when a floating control covers it.
    // A marker inside the map must stay at the actual geographic coordinate.
    private void avoidWidgets(float cx,float cy) {
        if (Float.isNaN(at[2]) || !(getParent() instanceof ViewGroup)) return;
        ViewGroup parent=(ViewGroup)getParent();
        float dx=at[0]-cx, dy=at[1]-cy, pad=32*dp;
        float scale=1;
        for (int i=0;i<parent.getChildCount();i++) {
            View child=parent.getChildAt(i);
            if (child.getVisibility()!=VISIBLE || child.getAlpha()==0 || child.getWidth()==0) continue;
            Object tag=child.getTag();
            if (!"upcoming_alert_rail".equals(tag) && !"float_speedo".equals(tag)
                    && !"google_maps_nav_button".equals(tag)) continue;
            float sx=child.getScaleX(), sy=child.getScaleY();
            float x=child.getX()+child.getPivotX()*(1-sx), y=child.getY()+child.getPivotY()*(1-sy);
            float l=x-pad, t=y-pad, r=x+child.getWidth()*sx+pad, b=y+child.getHeight()*sy+pad;
            if (at[0]<l || at[0]>r || at[1]<t || at[1]>b) continue;
            float tx=dx==0?0:((dx>0?l:r)-cx)/dx;
            float ty=dy==0?0:((dy>0?t:b)-cy)/dy;
            float enter=Math.max(tx,ty);
            if (enter>0) scale=Math.min(scale,enter);
        }
        at[0]=cx+scale*dx;
        at[1]=cy+scale*dy;
    }

    @Override protected void onDraw(Canvas c) {
        Object event=DrivePin.cameraEvent();
        if (event!=previous) {
            previous=event;
            camera=read(event);
        }
        if (camera==null) return;
        long now=SystemClock.elapsedRealtime();
        int w=getWidth(),h=getHeight();
        boolean landscape=w>h;
        WindowInsets insets=getRootWindowInsets();
        float left=32*dp, right=w-32*dp, top=32*dp, bottom=h-32*dp;
        if (insets!=null) {
            left+=insets.getSystemWindowInsetLeft();
            right-=insets.getSystemWindowInsetRight();
            top+=insets.getSystemWindowInsetTop();
            bottom-=insets.getSystemWindowInsetBottom();
        }
        // Leave space for guidance, the ETA drawer and Waze's side controls.
        if (landscape) left+=Math.min(w*.32f,(Gateway.hudNavigating?255:52)*dp);
        else top+=Math.min(h*.23f,(Gateway.hudNavigating?136:65)*dp);
        bottom-=Math.min(h*.21f,(landscape?58:108)*dp);
        bottom=Math.min(bottom,drawerTop-32*dp);
        right-=54*dp;
        if (!landscape) left+=42*dp;
        if (!camera.place(motion.latitude(now),motion.longitude(now),w,h,left,top,right,bottom,at)) return;
        c.save();
        avoidWidgets((left+right)*.5f,(top+bottom)*.5f);
        c.translate(at[0],at[1]);
        paint.setColor(0x36000000);
        c.drawCircle(0,2*dp,22*dp,paint);
        if (!Float.isNaN(at[2])) {
            c.save();
            c.rotate((float)Math.toDegrees(at[2]));
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.FILL_AND_STROKE);
            paint.setStrokeWidth(2.5f*dp);
            paint.setStrokeJoin(Paint.Join.ROUND);
            c.drawPath(arrow,paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xff008c65);
            c.drawPath(arrow,paint);
            c.restore();
        }
        paint.setColor(Color.WHITE);
        c.drawCircle(0,0,21*dp,paint);
        paint.setColor(0xff008c65);
        c.drawCircle(0,0,19*dp,paint);
        if (avatar!=null && !bitmap.isRecycled() &&
                (bitmap.getConfig()!=Bitmap.Config.HARDWARE || c.isHardwareAccelerated())) {
            paint.setShader(avatar);
            c.drawCircle(0,0,18*dp,paint);
            paint.setShader(null);
        } else {
            paint.setColor(Color.WHITE);
            c.drawCircle(0,-5*dp,5*dp,paint);
            c.drawRoundRect(-10*dp,2*dp,10*dp,11*dp,5*dp,5*dp,paint);
        }
        c.restore();
        if (motion.moving(now)) postInvalidateOnAnimation();
    }
}
