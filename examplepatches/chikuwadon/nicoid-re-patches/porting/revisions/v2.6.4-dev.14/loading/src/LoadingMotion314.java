package e.e.a;

import android.animation.ValueAnimator;
import android.content.Context;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.LinearInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;

/** One lightweight loading glyph. State remains owned by each real request/view,
 * never by the animator. Pull gestures use their existing drawable and path. */
public final class LoadingMotion314 extends Drawable implements Animatable,
        ValueAnimator.AnimatorUpdateListener, View.OnAttachStateChangeListener,
        ViewTreeObserver.OnGlobalLayoutListener, TextWatcher, Runnable {
    private final View owner;
    private final int color, size;
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int alpha = 255;
    private float phase;
    private long nextGateCheck;
    private ValueAnimator motion;
    private boolean requested, tried, frozen, textOwned;
    private Drawable[] previous;
    private CharSequence previousDescription, loadingText;
    private ViewTreeObserver observer;

    private LoadingMotion314(View v, int color, int dp) {
        owner = v;
        this.color = color;
        size = Math.max(1, Math.round(v.getResources().getDisplayMetrics().density * dp));
    }

    public static void glyph(Canvas canvas, Paint ink, float cx, float cy, float available, float phase) {
        if (!(available > 0f)) return;
        final float p = Math.max(0f, Math.min(1f, phase));
        float progress = ExpressiveMotion264.fastEffects().getInterpolation(1f - Math.abs(2f*p - 1f));
        float r = available * (.34f - .03f*progress);
        float c = RefreshMotion264.corner(r, progress);
        int saved = canvas.save();
        canvas.rotate(90f*p, cx, cy);
        ink.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(cx-r, cy-r, cx+r, cy+r, c,c,ink);
        canvas.restoreToCount(saved);
    }

    public static ProgressBar create(Context context) {
        return create(context, ThemeChoice.accent(context));
    }
    public static ProgressBar create(Context context, int accent) {
        ProgressBar bar = new ProgressBar(context);
        bar.setIndeterminate(true);
        replace(bar, accent);
        return bar;
    }
    /** Exact, already-proven native loading roles only. Never replace a SeekBar,
     * official Material progress API, horizontal meter, or determinate control. */
    public static void nativeRole(View candidate) {
        if (candidate == null || candidate.getClass() != ProgressBar.class) return;
        final int id = candidate.getId();
        if (id != 0x7f080160 && id != 0x7f080161 && id != 0x7f0800a5
                && id != 0x7f0801d8 && id != 0x7f0800d2 && id != 0x7f080099) return;
        ProgressBar bar = (ProgressBar)candidate;
        if (!bar.isIndeterminate()) return;
        replace(bar, ThemeChoice.accent(bar.getContext()));
    }
    // Only once at the known native layout inflation/return, never per frame.
    public static void nativeTree(View root) {
        if(root==null) return;
        nativeRole(root.findViewById(0x7f080160));
        nativeRole(root.findViewById(0x7f080161));
        nativeRole(root.findViewById(0x7f0800a5));
        nativeRole(root.findViewById(0x7f0801d8));
        nativeRole(root.findViewById(0x7f0800d2));
        nativeRole(root.findViewById(0x7f080099));
    }
    public static void activity(Activity owner){if(owner!=null)nativeTree(owner.findViewById(android.R.id.content));}
    /** Explicit verified indeterminate role supplied by the caller. */
    public static void circular(ProgressBar candidate) {
        if (candidate == null || candidate.getClass() != ProgressBar.class || !candidate.isIndeterminate()) return;
        replace(candidate, ThemeChoice.accent(candidate.getContext()));
    }
    private static void replace(ProgressBar bar, int color) {
        if (bar.getIndeterminateDrawable() instanceof LoadingMotion314) return;
        Drawable original=bar.getIndeterminateDrawable();
        LoadingMotion314 d = null;
        try {
            d = new LoadingMotion314(bar, color, 40);
            bar.setIndeterminateDrawable(d);
            bar.setIndeterminateTintList(ColorStateList.valueOf(color));
            // Android still owns progress/visibility/prepared/seek transitions.
            // Do not force visibility; requested only until a real ProgressBar.stop.
            d.requested = bar.isIndeterminate();
            d.watch();
            d.reconcile();
        } catch (RuntimeException ignored) {
            if(d!=null) { d.stop();d.unwatch(); }
            if(original!=null && bar.getIndeterminateDrawable()!=original) {
                try {bar.setIndeterminateDrawable(original);} catch(RuntimeException alsoIgnored){}
            }
        }
    }

    /** A known loading-only text state. Existing messages stay meaningful for
     * accessibility; code changing the text later removes this decoration.
     * Hidden generic label is reserved for real pending/loading-only bodies. */
    public static void body(TextView text) { attachLabel(text,true); }
    public static void label(TextView text) { attachLabel(text,false); }
    public static void labelWhen(TextView text, boolean loading) { if(loading)label(text); else unlabel(text); }
    public static void unlabel(TextView text) {
        if(text==null) return;
        for(Drawable d:text.getCompoundDrawablesRelative()) {
            if(d instanceof LoadingMotion314) {
                LoadingMotion314 l=(LoadingMotion314)d;
                l.clearLabel();
                text.removeTextChangedListener(l);
            }
        }
    }
    public static void label(TextView text, boolean hide) { attachLabel(text,hide); }
    public static LoadingMotion314 centered(TextView text) { return attachLabel(text,true); }
    private static LoadingMotion314 attachLabel(TextView text, boolean hide) {
        if (text == null) return null;
        Drawable[] old = text.getCompoundDrawablesRelative();
        for (Drawable d:old) {
            if (d instanceof LoadingMotion314) return (LoadingMotion314)d;
        }
        CharSequence message = text.getText();
        if (message == null || message.length()==0) return null;
        LoadingMotion314 d = new LoadingMotion314(text, ThemeChoice.accent(text.getContext()), hide?40:22);
        d.previous=old;
        d.loadingText=message;
        d.previousDescription=text.getContentDescription();
        d.textOwned=true;
        d.requested=true;
        d.setBounds(0,0,d.size,d.size);
        try {
            if (hide) {
                text.setContentDescription(message);
                text.setText("");
                text.setCompoundDrawablesRelative(null,d,null,null);
            } else {
                // Status glyph replaces only the loading-state icon. Do not
                // consume existing right-end command affordances.
                text.setCompoundDrawablesRelative(d,old[1],old[2],old[3]);
            }
            text.addTextChangedListener(d);
            d.watch();
            d.reconcile();
            return d;
        } catch (RuntimeException ignored) {
            d.clearLabel();
            text.removeTextChangedListener(d);
            if (hide) text.setText(message);
            return null;
        }
    }
    public static void freeze(TextView text) {
        if (text==null) return;
        for (Drawable d:text.getCompoundDrawablesRelative()) {
            if (d instanceof LoadingMotion314) {
                LoadingMotion314 l=(LoadingMotion314)d;
                l.frozen=true;l.requested=false;
                l.pause(false);
                l.unwatch();
                text.removeTextChangedListener(l);
                l.textOwned=false;
                l.previous=null;l.previousDescription=null;
            }
        }
    }
    private void watch() {
        owner.addOnAttachStateChangeListener(this);
        if (owner.isAttachedToWindow()) watchLayout();
    }
    private void watchLayout() {
        ViewTreeObserver next=owner.getViewTreeObserver();
        if (observer==next) return;
        unwatchLayout();
        if (next.isAlive()) {
            observer=next;
            next.addOnGlobalLayoutListener(this);
        }
    }
    private void unwatchLayout() {
        if (observer!=null) {
            if(observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
            observer=null;
        }
    }
    private void unwatch() { unwatchLayout();owner.removeOnAttachStateChangeListener(this); }
    private boolean owns() {
        if (getCallback()!=owner) return false;
        if (owner instanceof ProgressBar) {
            ProgressBar bar=(ProgressBar)owner;
            return bar.isIndeterminate() && bar.getIndeterminateDrawable()==this;
        }
        return textOwned;
    }
    private boolean visible() {
        return !frozen && requested && (textOwned || isVisible()) && owns() &&
                owner.isAttachedToWindow() && owner.getWindowVisibility()==View.VISIBLE &&
                owner.isShown();
    }
    private void reconcile() {
        if (!visible()) { pause(true); return; }
        if (tried) return;
        tried=true;
        if (!ExpressiveMotion264.startEnabled(owner)) { phase=0f;invalidateSelf();return; }
        if (motion==null) {
            motion=ValueAnimator.ofFloat(0f,1f);
            motion.setDuration(1400);
            motion.setRepeatCount(ValueAnimator.INFINITE);
            motion.setInterpolator(new LinearInterpolator());
            motion.addUpdateListener(this);
        }
        nextGateCheck=android.os.SystemClock.uptimeMillis()+1000L;
        motion.start();
    }
    private void pause(boolean reset) {
        if (motion!=null && motion.isStarted()) motion.cancel();
        if (reset) { tried=false; phase=0f; }
    }
    @Override public void start() { if(!frozen) { requested=true;reconcile(); } }
    @Override public void stop() { requested=false;pause(true);invalidateSelf(); }
    @Override public boolean isRunning() { return motion!=null && motion.isRunning(); }
    @Override public boolean setVisible(boolean visible, boolean restart) {
        boolean changed=super.setVisible(visible,restart);
        if (visible && !frozen) {
            if (restart) { pause(true); }
            reconcile();
        } else pause(!frozen);
        return changed;
    }
    @Override public void onViewAttachedToWindow(View v) { if(!frozen) {watchLayout();tried=false;reconcile();} }
    @Override public void onViewDetachedFromWindow(View v) { unwatchLayout();pause(true); }
    @Override public void onGlobalLayout() {
        // If a reusable status/view was replaced, release all listeners. On a
        // native bar framework handles start/stop; owner visibility is a guard.
        if (!owns()) {
            pause(true);
            if (getCallback()!=owner) unwatch();
            return;
        }
        reconcile();
    }
    @Override public void onAnimationUpdate(ValueAnimator frame) {
        if (!visible()) {
            pause(true);invalidateSelf();
            return;
        }
        // Update accessibility/power gates at most once a second; system
        // animator scale is in-process and can stop on the current frame.
        long now=android.os.SystemClock.uptimeMillis();
        if (!ExpressiveMotion264.systemEnabled() ||
                now>=nextGateCheck && !ExpressiveMotion264.startEnabled(owner)) {
            pause(false);phase=0f;invalidateSelf();
            return;
        }
        if(now>=nextGateCheck) nextGateCheck=now+1000L;
        phase=frame.getAnimatedFraction();
        invalidateSelf();
    }
    @Override public void draw(Canvas canvas) {
        final Rect b=getBounds();
        ink.setColor(color);
        ink.setAlpha((Color.alpha(color)*alpha+127)/255);
        glyph(canvas,ink,b.exactCenterX(),b.exactCenterY(),Math.min(b.width(),b.height()),phase);
    }
    public void drawCentered(Canvas canvas) {
        ink.setColor(color);
        ink.setAlpha((Color.alpha(color)*alpha+127)/255);
        glyph(canvas,ink,owner.getWidth()*.5f,owner.getHeight()*.5f,Math.min(size,Math.min(owner.getWidth(),owner.getHeight())),phase);
    }
    @Override public void setAlpha(int a) { alpha=a;invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter filter) { ink.setColorFilter(filter);invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    @Override public int getIntrinsicWidth() { return size; }
    @Override public int getIntrinsicHeight() { return size; }
    @Override public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
    @Override public void onTextChanged(CharSequence s,int start,int before,int count) {
        if(!textOwned || loadingText!=null && loadingText.toString().contentEquals(s)) return;
        clearLabel();
        // TextView iterates its watcher list while dispatching. Remove after
        // dispatch rather than invalidating the other watchers' indices.
        owner.post(this);
    }
    @Override public void run(){ ((TextView)owner).removeTextChangedListener(this); }
    @Override public void afterTextChanged(Editable e) {}
    private void clearLabel() {
        if(!textOwned) return;
        textOwned=false;requested=false;pause(true);unwatch();
        TextView t=(TextView)owner;
        // Don't undo another state's new icon or accessibility description.
        Drawable[] now=t.getCompoundDrawablesRelative();
        if(now[0]==this || now[1]==this) {
            if (previous!=null) t.setCompoundDrawablesRelative(previous[0],previous[1],previous[2],previous[3]);
            if (now[1]==this && loadingText != null && loadingText.equals(t.getContentDescription())) t.setContentDescription(previousDescription);
        }
        previous=null;previousDescription=null;loadingText=null;
    }
}
