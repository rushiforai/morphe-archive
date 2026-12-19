package app.template.extension;

import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Compact, native notification rows. No new data, listeners for clicks, or list replacement. */
public final class NotificationsLayout {
    private static final int STATE = 0x7e610001;
    private static final int POSTER_WIDTH = 60, POSTER_HEIGHT = 90;
    private NotificationsLayout() {}

    static boolean enabled(int smallest, int orientation) {
        return smallest >= 600 && orientation == Configuration.ORIENTATION_LANDSCAPE;
    }
    private static boolean enabled(View v) {
        Configuration c = v.getResources().getConfiguration();
        return enabled(c.smallestScreenWidthDp, c.orientation);
    }
    private static int dp(View v, int n) {
        return Math.round(n * v.getResources().getDisplayMetrics().density);
    }
    private static View named(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    /** j52 is the dedicated item_notification data binding. Preserve its original root and VideoThumb. */
    public static void install(View root) {
        try {
            if (!(root instanceof ViewGroup) || root.getResources().getConfiguration().smallestScreenWidthDp < 600
                    || root.getTag(STATE) != null) return;
            State s = new State(root);
            root.setTag(STATE, s);
            s.update();
            // Do nothing on normal scrolling/layout. Reapply only when orientation changes.
            root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> s.update());
            root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) { s.update(); }
                @Override public void onViewDetachedFromWindow(View v) {}
            });
        } catch (Throwable e) {
            CrashLog.note("Notifications61: " + e.getClass().getSimpleName());
        }
    }

    private static final class Params {
        final View view;
        final int width, height, left, top, right, bottom, start, end;
        final Field r, s, t; // startToEnd, startToStart, endToStart in pinned 5.3.3 ConstraintLayout$a
        final int nativeR, nativeS, nativeT;
        Params(View view, boolean constraint) throws Exception {
            this.view = view;
            ViewGroup.MarginLayoutParams p = get();
            width = p.width; height = p.height; left = p.leftMargin; top = p.topMargin;
            right = p.rightMargin; bottom = p.bottomMargin;
            start = p.getMarginStart(); end = p.getMarginEnd();
            if (constraint) {
                if (!p.getClass().getName().equals("androidx.constraintlayout.widget.ConstraintLayout$a"))
                    throw new IllegalStateException("notification constraints");
                r = p.getClass().getField("r");
                s = p.getClass().getField("s");
                t = p.getClass().getField("t");
                nativeR = r.getInt(p); nativeS = s.getInt(p); nativeT = t.getInt(p);
            } else {
                r = s = t = null; nativeR = nativeS = nativeT = -1;
            }
        }
        ViewGroup.MarginLayoutParams get() {
            return (ViewGroup.MarginLayoutParams)view.getLayoutParams();
        }
        void restore() throws Exception {
            ViewGroup.MarginLayoutParams p = get();
            p.width = width; p.height = height;
            p.setMargins(left, top, right, bottom);
            p.setMarginStart(start); p.setMarginEnd(end);
            if (r != null) { r.setInt(p,nativeR); s.setInt(p,nativeS); t.setInt(p,nativeT); }
            view.setLayoutParams(p);
        }
        void afterPoster(int posterId, int startMargin, int topMargin, int endMargin) throws Exception {
            ViewGroup.MarginLayoutParams p = get();
            s.setInt(p,-1); r.setInt(p,posterId);
            p.setMarginStart(startMargin); p.setMarginEnd(endMargin); p.topMargin = topMargin;
            view.setLayoutParams(p);
        }
    }

    private static final class Label {
        final TextView view;
        final Params params;
        final float size, alpha;
        final int maxLines;
        final TextUtils.TruncateAt ellipsize;
        Label(View view) throws Exception {
            this.view = (TextView)view;
            params = new Params(view,true);
            size = this.view.getTextSize(); alpha = view.getAlpha();
            maxLines = this.view.getMaxLines(); ellipsize = this.view.getEllipsize();
        }
        void restore() throws Exception {
            params.restore();
            view.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);
            view.setMaxLines(maxLines); view.setEllipsize(ellipsize); view.setAlpha(alpha);
        }
    }

    private static final class State {
        final View root, poster, overlay;
        final Params row, picture;
        final Label title, episode, date;
        final Drawable background;
        final int pl, pt, pr, pb, overlayVisibility;
        final Method setAspect;
        final float aspect;
        boolean active, failed;
        State(View root) throws Exception {
            this.root = root;
            poster = named(root,"simpleDraweeView2");
            overlay = named(root,"imageView4");
            View guideline = named(root,"guideline3");
            View a = named(root,"notification_title"), b = named(root,"notification_episode_number"),
                    c = named(root,"notification_publish_date");
            if (poster == null || overlay == null || guideline == null || !(a instanceof TextView)
                    || !(b instanceof TextView) || !(c instanceof TextView)
                    || !poster.getClass().getName().equals("com.facebook.drawee.view.SimpleDraweeView")
                    || poster.getParent()!=root || overlay.getParent()!=root || guideline.getParent()!=root
                    || a.getParent()!=root || b.getParent()!=root || c.getParent()!=root)
                throw new IllegalStateException("notification layout changed");
            row = new Params(root,false); picture = new Params(poster,true);
            title = new Label(a); episode = new Label(b); date = new Label(c);
            // Verify all four original links before changing them.
            if (picture.nativeS != 0 || picture.nativeT != guideline.getId()
                    || title.params.nativeS != guideline.getId()
                    || episode.params.nativeS != guideline.getId()
                    || date.params.nativeS != guideline.getId())
                throw new IllegalStateException("notification links changed");
            background = root.getBackground();
            pl=root.getPaddingLeft(); pt=root.getPaddingTop(); pr=root.getPaddingRight(); pb=root.getPaddingBottom();
            overlayVisibility=overlay.getVisibility();
            setAspect = poster.getClass().getMethod("setAspectRatio",float.class);
            aspect = ((Number)poster.getClass().getMethod("getAspectRatio").invoke(poster)).floatValue();
        }
        void update() {
            boolean wanted = enabled(root);
            if (failed || wanted == active) return;
            active = wanted;
            try {
                if (wanted) apply(); else restore();
            } catch(Throwable e) {
                failed=true;
                try { restore(); } catch(Throwable ignored) {}
                CrashLog.note("Notifications61: restore after " + e.getClass().getSimpleName());
            }
        }
        void apply() throws Exception {
            ViewGroup.MarginLayoutParams rp = row.get();
            rp.setMarginStart(dp(root,12)); rp.setMarginEnd(dp(root,12));
            rp.bottomMargin=dp(root,8);
            root.setLayoutParams(rp);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Appearance85.color(0xff10212c,Appearance85.PANEL)); bg.setCornerRadius(dp(root,12));
            root.setBackground(new RippleDrawable(ColorStateList.valueOf(0x18ffffff),bg,null));
            int pad=dp(root,10);
            root.setPadding(pad,pad,pad,pad);

            ViewGroup.MarginLayoutParams ip = picture.get();
            ip.width=dp(root,POSTER_WIDTH); ip.height=dp(root,POSTER_HEIGHT);
            picture.t.setInt(ip,-1); // no longer fill half of the row
            ip.setMarginStart(0); ip.setMarginEnd(0);
            poster.setLayoutParams(ip);
            setAspect.invoke(poster,2f/3f);

            // Keep the chain and original binding; anchor text immediately after the poster.
            int gap=dp(root,12), end=dp(root,4);
            title.params.afterPoster(poster.getId(),gap,0,end);
            episode.params.afterPoster(poster.getId(),gap,dp(root,4),end);
            date.params.afterPoster(poster.getId(),gap,dp(root,3),end);
            title.view.setTextSize(TypedValue.COMPLEX_UNIT_SP,18);
            title.view.setMaxLines(2); title.view.setEllipsize(TextUtils.TruncateAt.END);
            episode.view.setTextSize(TypedValue.COMPLEX_UNIT_SP,14);
            date.view.setTextSize(TypedValue.COMPLEX_UNIT_SP,12);
            date.view.setAlpha(date.alpha*0.78f);
            // Native overlay is decorative (clickable=false). Its parent still handles all taps.
            overlay.setVisibility(View.GONE);
        }
        void restore() throws Exception {
            row.restore(); picture.restore();
            title.restore(); episode.restore(); date.restore();
            setAspect.invoke(poster,aspect);
            overlay.setVisibility(overlayVisibility);
            root.setBackground(background);
            root.setPadding(pl,pt,pr,pb);
            active=false;
        }
    }
}
