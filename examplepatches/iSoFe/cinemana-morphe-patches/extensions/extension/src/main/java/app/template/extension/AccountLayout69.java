package app.template.extension;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;

/** 5.3.3's real account page: native binding, controls, routes and scroll stay intact. */
public final class AccountLayout69 {
    private static final int TAG = 0x7e690001;
    private static final int CARD = 0xff13252f, INK = 0xffeef2f5, MUTED = 0xff9aadb9,
            LINE = 0xff243640, ICON = 0xffc4d2dc, RED = 0xffef737a;
    private static final String[] ROWS = {"profile_notification_item", "profile_subscriptions_item",
        "profile_downloads_item", "profile_favorites_item", "profile_app_settings_item",
        "profile_app_help_item"};
    private AccountLayout69() {}
    private static int dp(View v, float n) {
        return Math.round(n * v.getResources().getDisplayMetrics().density);
    }
    private static View require(View v, String name) {
        int id = v.getResources().getIdentifier(name, "id", v.getContext().getPackageName());
        View found = id == 0 ? null : v.findViewById(id);
        if (found == null) throw new IllegalStateException("missing " + name);
        return found;
    }
    private static View direct(ViewGroup g, String name) {
        View v = require(g, name);
        if (v.getParent() != g) throw new IllegalStateException("parent " + name);
        return v;
    }
    private static ViewGroup.MarginLayoutParams lp(View v) {
        return (ViewGroup.MarginLayoutParams)v.getLayoutParams();
    }
    private static int field(Object p, String name) throws Exception {
        return p.getClass().getField(name).getInt(p);
    }
    private static void field(Object p, String name, int value) throws Exception {
        p.getClass().getField(name).setInt(p,value);
    }
    private static ViewGroup.MarginLayoutParams fresh(View v, int w, int h, String... links) throws Exception {
        Object p = v.getLayoutParams().getClass().getConstructor(int.class,int.class).newInstance(w,h);
        for(int i=0;i<links.length;i+=2) field(p,links[i],Integer.parseInt(links[i+1]));
        return (ViewGroup.MarginLayoutParams)p;
    }
    private static boolean arabic(View v) {
        return "ar".equals(v.getResources().getConfiguration().getLocales().get(0).getLanguage());
    }
    private static GradientDrawable card(View v, int color, int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(v,Appearance85.radius(radius))); return d;
    }
    static Drawable outline(View v,int kind,int color,int size) {
        Symbol d=new Symbol(kind,color,v); int px=dp(v,size); d.setBounds(0,0,px,px); return d;
    }

    public static void install(View root) {
        if (root == null || root.getTag(TAG) != null) return;
        State state = null;
        try {
            state = new State(root);
            state.apply();
            root.setTag(TAG,state);
        } catch(Throwable t) {
            if(state!=null) state.restore();
            CrashLog.note("Account69: " + t.getClass().getSimpleName());
        }
    }

    private static final class State {
        final View root, avatar, qr, edit, login, discover;
        final ViewGroup content, share, discoverContent;
        final TextView name, discoverTitle, discoverSub;
        final View[] discoverLogos = new View[3], nativeRows = new View[6], allRows=new View[6];
        final TextView[] labels=new TextView[6];
        final ImageView[] arrows=new ImageView[6];
        final View logout;
        final ArrayList<Runnable> undo=new ArrayList<>();
        int mask=-1;
        View.OnLayoutChangeListener listener;
        State(View root) throws Exception {
            this.root=root;
            ViewGroup scroll=(ViewGroup)require(root,"profile_scroll_view");
            if(scroll.getChildCount()!=1)throw new IllegalStateException("profile content");
            content=(ViewGroup)scroll.getChildAt(0);
            avatar=direct(content,"simpleDraweeView"); qr=direct(content,"login_qr_button");
            edit=direct(content,"profile_edit_button"); name=(TextView)direct(content,"profile_full_name_txt");
            login=direct(content,"profile_login_linear");
            for(int i=0;i<ROWS.length;i++){
                ViewGroup row=(ViewGroup)direct(content,ROWS[i]); nativeRows[i]=row;
                labels[i]=(TextView)direct(row,"profile_item_title_txt");
                arrows[i]=(ImageView)direct(row,"imageView");
                if(i>0 && field(lp(row),"i")!=nativeRows[i-1].getId())throw new IllegalStateException("profile row chain");
                if(!lp(row).getClass().getName().equals("androidx.constraintlayout.widget.ConstraintLayout$a"))
                    throw new IllegalStateException("profile constraints");
            }
            logout=direct(content,"profile_logout_item");
            share=(ViewGroup)direct(content,"profile_share");
            discover=direct(content,"profile_discover_more");
            if(!(discover instanceof ViewGroup)||((ViewGroup)discover).getChildCount()!=1)throw new IllegalStateException("discover structure");
            discoverContent=(ViewGroup)((ViewGroup)discover).getChildAt(0);
            discoverLogos[0]=direct(discoverContent,"discover_share_logo");
            discoverLogos[1]=direct(discoverContent,"discover_tv_logo");
            discoverLogos[2]=direct(discoverContent,"discover_muzikna_logo");
            discoverSub=(TextView)direct(discoverContent,"more_apps_text");
            TextView candidate=null;
            for(int i=0;i<discoverContent.getChildCount();i++){
                View child=discoverContent.getChildAt(i);
                if(child instanceof TextView && child!=discoverSub){
                    if(candidate!=null)throw new IllegalStateException("discover title");
                    candidate=(TextView)child;
                }
            }
            if(candidate==null)throw new IllegalStateException("discover title missing");
            discoverTitle=candidate;
        }
        void restore(){
            if(listener!=null)content.removeOnLayoutChangeListener(listener);
            for(int i=undo.size()-1;i>=0;i--)try{undo.get(i).run();}catch(Throwable ignored){}
        }
        void background(View v,Drawable d){
            Drawable old=v.getBackground(); int a=v.getPaddingStart(),b=v.getPaddingTop(),c=v.getPaddingEnd(),e=v.getPaddingBottom();
            undo.add(()->{v.setBackground(old);v.setPaddingRelative(a,b,c,e);});
            v.setBackground(d);v.setPaddingRelative(a,b,c,e);
        }
        void padding(View v,int start,int top,int end,int bottom){
            int a=v.getPaddingStart(),b=v.getPaddingTop(),c=v.getPaddingEnd(),d=v.getPaddingBottom();
            undo.add(()->v.setPaddingRelative(a,b,c,d));
            v.setPaddingRelative(dp(v,start),dp(v,top),dp(v,end),dp(v,bottom));
        }
        void geometry(View v,Integer w,Integer h,Integer start,Integer end,Integer top,Integer bottom){
            ViewGroup.MarginLayoutParams p=lp(v);
            int ow=p.width,oh=p.height,os=p.getMarginStart(),oe=p.getMarginEnd(),ot=p.topMargin,ob=p.bottomMargin;
            undo.add(()->{p.width=ow;p.height=oh;p.setMarginStart(os);p.setMarginEnd(oe);p.topMargin=ot;p.bottomMargin=ob;v.setLayoutParams(p);});
            if(w!=null)p.width=w<0?w:dp(v,w);if(h!=null)p.height=h<0?h:dp(v,h);
            if(start!=null)p.setMarginStart(dp(v,start));if(end!=null)p.setMarginEnd(dp(v,end));
            if(top!=null)p.topMargin=dp(v,top);if(bottom!=null)p.bottomMargin=dp(v,bottom);
            v.setLayoutParams(p);
        }
        void link(View v,String key,int id)throws Exception{
            ViewGroup.MarginLayoutParams p=lp(v); int old=field(p,key);
            undo.add(()->{try{field(p,key,old);v.setLayoutParams(p);}catch(Exception ignored){}});
            field(p,key,id);v.setLayoutParams(p);
        }
        void params(View v,ViewGroup.MarginLayoutParams p){
            ViewGroup.LayoutParams old=v.getLayoutParams();undo.add(()->v.setLayoutParams(old));v.setLayoutParams(p);
        }
        void text(TextView v,int sp,int color){
            float size=v.getTextSize();ColorStateList old=v.getTextColors();
            undo.add(()->{v.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);v.setTextColor(old);});
            v.setTextSize(sp);v.setTextColor(color);
        }
        void compounds(TextView v,Drawable start,Drawable end,int gap){
            Drawable[] old=v.getCompoundDrawablesRelative();int pad=v.getCompoundDrawablePadding();
            undo.add(()->{v.setCompoundDrawablesRelative(old[0],old[1],old[2],old[3]);v.setCompoundDrawablePadding(pad);});
            v.setCompoundDrawablesRelative(start,null,end,null);v.setCompoundDrawablePadding(dp(v,gap));
        }
        void tint(View v,int color){
            ColorStateList old=v.getBackgroundTintList();undo.add(()->v.setBackgroundTintList(old));v.setBackgroundTintList(ColorStateList.valueOf(color));
        }
        void visibility(View v,int value){
            int old=v.getVisibility();undo.add(()->v.setVisibility(old));v.setVisibility(value);
        }
        void apply()throws Exception{
            // Full-width content, 16dp side margin. Profile panel draws behind existing
            // Fresco avatar and original controls; its bounds follow native visibility.
            Drawable old=content.getBackground();
            Drawable panel=new ProfilePanel(avatar,content);
            if(Appearance85.identityActive())old=new android.graphics.drawable.ColorDrawable(Appearance85.color(0xff06151e,Appearance85.BG));
            background(content,old==null?panel:new LayerDrawable(new Drawable[]{old,panel}));
            geometry(avatar,82,82,32,null,24,null);
            geometry(qr,44,44,8,28,null,null);
            geometry(name,null,null,14,null,null,null);
            geometry(edit,null,null,14,null,null,null);
            text(name,21,Appearance85.color(INK,Appearance85.INK));text((TextView)edit,14,Appearance85.color(INK,Appearance85.INK));tint(edit,Appearance85.color(LINE,Appearance85.LINE));tint(qr,Appearance85.color(CARD,Appearance85.PANEL));
            geometry(login,null,null,16,16,null,12);background(login,card(login,Appearance85.color(CARD,Appearance85.PANEL),18));

            for(int i=0;i<nativeRows.length;i++){
                View row=nativeRows[i];TextView label=labels[i];ImageView arrow=arrows[i];
                geometry(row,null,null,16,16,i==0?26:1,0);
                padding(row,18,9,18,9);
                geometry(label,0,-2,null,12,null,null);
                link(label,"t",arrow.getId());
                int minHeight=label.getMinHeight();undo.add(()->label.setMinHeight(minHeight));
                label.setMinHeight(dp(label,38));
                text(label,17,Appearance85.color(INK,Appearance85.INK));
                compounds(label,outline(label,i,Appearance85.color(ICON,Appearance85.MUTED),23),null,15);
                Drawable oldArrow=arrow.getDrawable();ColorStateList oldTint=arrow.getImageTintList();
                undo.add(()->{arrow.setImageDrawable(oldArrow);arrow.setImageTintList(oldTint);});
                arrow.setImageTintList(null);arrow.setImageDrawable(outline(arrow,8,Appearance85.color(MUTED,Appearance85.MUTED),20));
                geometry(arrow,20,20,null,null,null,null);
                background(row,card(row,Appearance85.color(CARD,Appearance85.PANEL),0));
            }

            // Stage84: keep the original settings click and native row chain.
            System.arraycopy(nativeRows,0,allRows,0,nativeRows.length);

            geometry(share,null,null,16,16,18,null);background(share,card(share,Appearance85.color(CARD,Appearance85.PANEL),16));
            padding(share,18,16,18,16);
            for(int i=0;i<share.getChildCount();i++){
                View child=share.getChildAt(i);
                if(child instanceof TextView){TextView t=(TextView)child;
                    if(i==0)text(t,17,Appearance85.color(INK,Appearance85.INK));else if(i==1)text(t,13,Appearance85.color(MUTED,Appearance85.MUTED));
                    else {text(t,14,Appearance85.color(INK,Appearance85.INK));tint(t,Appearance85.color(LINE,Appearance85.LINE));}
                }
            }
            geometry(discover,null,null,16,16,14,0);
            geometry(logout,null,null,16,16,14,0);background(logout,card(logout,Appearance85.color(CARD,Appearance85.PANEL),16));
            padding(logout,18,8,18,8);
            TextView logoutLabel=(TextView)require(logout,"profile_item_title_txt");
            text(logoutLabel,17,RED);compounds(logoutLabel,outline(logoutLabel,9,RED,23),null,15);
            // Original discover CardView remains clickable and wired to the original route.
            // The three decorative logos are replaced by a single monochrome grid symbol.
            background(discoverContent,card(discoverContent,Appearance85.color(CARD,Appearance85.PANEL),16));padding(discoverContent,18,14,18,14);
            for(View v:discoverLogos)visibility(v,View.GONE);
            ViewGroup.MarginLayoutParams titleP=fresh(discoverTitle,0,-2,"s","0","u","0","h","0");
            params(discoverTitle,titleP);text(discoverTitle,18,Appearance85.color(INK,Appearance85.INK));
            int grav=discoverTitle.getGravity(), ta=discoverTitle.getTextAlignment(), sa=discoverSub.getTextAlignment();
            undo.add(()->{discoverTitle.setGravity(grav);discoverTitle.setTextAlignment(ta);discoverSub.setTextAlignment(sa);});
            discoverTitle.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            discoverTitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);discoverSub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            compounds(discoverTitle,outline(discoverTitle,7,Appearance85.color(ICON,Appearance85.MUTED),23),outline(discoverTitle,8,Appearance85.color(MUTED,Appearance85.MUTED),20),15);
            ViewGroup.MarginLayoutParams subP=fresh(discoverSub,0,-2,"s","0","u","0","i",String.valueOf(discoverTitle.getId()),"k","0");
            // Native main title has no ID in the XML; give it a generated ID for this link only.
            if(discoverTitle.getId()==View.NO_ID){int original=discoverTitle.getId();undo.add(()->discoverTitle.setId(original));discoverTitle.setId(View.generateViewId());field(subP,"i",discoverTitle.getId());}
            subP.setMarginStart(dp(root,38));subP.topMargin=dp(root,4);
            params(discoverSub,subP);text(discoverSub,13,Appearance85.color(MUTED,Appearance85.MUTED));
            float alpha=discoverSub.getAlpha();undo.add(()->discoverSub.setAlpha(alpha));discoverSub.setAlpha(1f);
            updateGroup();
            listener=(v,l,t,r,b,ol,ot,or,ob)->{updateGroup();content.invalidate();};
            content.addOnLayoutChangeListener(listener);
            CrashLog.note("Account69 installed");
        }
        void updateGroup(){
            int visible=0;for(int i=0;i<allRows.length;i++)if(allRows[i].getVisibility()!=View.GONE)visible|=1<<i;
            if(visible==mask)return;mask=visible;
            int first=Integer.numberOfTrailingZeros(visible),last=31-Integer.numberOfLeadingZeros(visible);
            for(int i=0;i<allRows.length;i++){
                View row=allRows[i];float top=i==first?dp(row,16):0,bot=i==last?dp(row,16):0;
                GradientDrawable d=new GradientDrawable();d.setColor(Appearance85.color(CARD,Appearance85.PANEL));
                d.setCornerRadii(new float[]{top,top,top,top,bot,bot,bot,bot});
                int a=row.getPaddingStart(),b=row.getPaddingTop(),c=row.getPaddingEnd(),e=row.getPaddingBottom();
                row.setBackground(d);
                row.setPaddingRelative(a,b,c,e);
            }
        }
    }

    /** Draws just the profile surface behind the original profile views. */
    private static final class ProfilePanel extends Drawable{
        final View avatar,root;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        ProfilePanel(View avatar,View root){this.avatar=avatar;this.root=root;p.setColor(Appearance85.color(CARD,Appearance85.PANEL));}
        @Override public void draw(Canvas c){
            if(avatar.getVisibility()!=View.VISIBLE||avatar.getHeight()==0)return;
            Rect r=getBounds();float x=dp(root,16),y=dp(root,12);
            c.drawRoundRect(r.left+x,avatar.getTop()-y,r.right-x,avatar.getBottom()+y,dp(root,Appearance85.radius(18)),dp(root,Appearance85.radius(18)),p);
        }
        @Override public void setAlpha(int a){p.setAlpha(a);}
        @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    /** Original, monochrome open-line symbols on a 24-unit canvas (no icon backplates). */
    private static final class Symbol extends Drawable{
        final int kind;final View view;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        Symbol(int kind,int color,View view){this.kind=kind;this.view=view;p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
        void path(Canvas c,float... points){Path a=new Path();a.moveTo(points[0],points[1]);for(int i=2;i<points.length;i+=2)a.lineTo(points[i],points[i+1]);c.drawPath(a,p);}
        void rect(Canvas c,float x,float y,float r,float b,float radius){c.drawRoundRect(x,y,r,b,radius,radius,p);}
        @Override public void draw(Canvas c){
            Rect b=getBounds();int save=c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);
            switch(kind){
                case 0:{Path bell=new Path();bell.moveTo(4,17);bell.cubicTo(7,14,6,13,6,9);bell.cubicTo(6,1,18,1,18,9);bell.cubicTo(18,13,17,14,20,17);bell.close();c.drawPath(bell,p);path(c,10,21,14,21);break;}
                case 1:rect(c,3,4,21,17,2);path(c,9,17,7,21);path(c,15,17,17,21);break;
                case 2:path(c,12,3,12,15);path(c,7,10,12,15,17,10);path(c,4,16,4,21,20,21,20,16);break;
                case 3:rect(c,4,3,20,21,3);path(c,8,8,16,8);path(c,8,12,16,12);path(c,8,16,13,16);break;
                case 4:path(c,4,6,20,6);path(c,4,12,20,12);path(c,4,18,20,18);p.setStyle(Paint.Style.FILL);c.drawCircle(9,6,2.3f,p);c.drawCircle(15,12,2.3f,p);c.drawCircle(9,18,2.3f,p);p.setStyle(Paint.Style.STROKE);break;
                case 5:c.drawCircle(12,12,9,p);c.drawArc(9,6,15,12,180,270,false,p);path(c,12,12,12,15);c.drawPoint(12,18,p);break;
                case 6:path(c,3,18,3,6,12,15,21,6,21,18);break;
                case 7:rect(c,3,3,10,10,2);rect(c,14,3,21,10,2);rect(c,3,14,10,21,2);rect(c,14,14,21,21,2);break;
                case 8:if(view.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL)path(c,15,6,9,12,15,18);else path(c,9,6,15,12,9,18);break;
                case 9:path(c,10,3,4,3,4,21,10,21);path(c,9,12,21,12);path(c,16,7,21,12,16,17);break;
                case 10:c.drawCircle(12,12,4,p);path(c,12,2,12,5);path(c,12,19,12,22);path(c,2,12,5,12);path(c,19,12,22,12);path(c,5,5,7,7);path(c,17,17,19,19);path(c,5,19,7,17);path(c,17,7,19,5);break;
                case 11:rect(c,3,5,21,19,3);path(c,10,9,15,12,10,15,10,9);break;
                case 12:rect(c,3,4,21,20,3);c.drawCircle(8,9,1.5f,p);path(c,4,17,10,12,14,16,17,12,20,15);break;
                case 13:path(c,4,12,20,12);path(c,12,4,12,20);break;
                case 14:path(c,5,12,19,12);break;
                case 15:c.drawCircle(12,12,8,p);path(c,12,7,12,12,16,12);break;
                default:break;
            }
            c.restoreToCount(save);
        }
        @Override public void setAlpha(int a){p.setAlpha(a);}
        @Override public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
