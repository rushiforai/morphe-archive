package e.e.a;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;

/** Only the vertical Shorts arrangement is owned here. Native normal player
 * controls, media surface, seekbar, handlers, glass and social actions stay shared. */
public final class ShortsPlayer276 {
    private static final int KEY=0x7e027601,SOCIAL_ID=0x7e027602;
    private static final int SOCIAL_FACE=0x7e027701,SERIES_DIALOG=0x7e027702;
    private ShortsPlayer276(){}
    static int dp(Context c,int n){return PanelUi.dp(c,n);}
    static View find(Activity a,String id){return Review181.named(a,id);}
    static ImageButton icon(Context c,String symbol,String description){
        ImageButton b=new ImageButton(c);b.setContentDescription(description);
        if("home".equals(symbol)){
            ControlChrome270.Glyph art=new ControlChrome270.Glyph(c,"home");art.p.setColor(Color.WHITE);
            b.setImageDrawable(IconMotion265.wrap(b,art,IconMotion265.INFO));
        }else PlayerIcons.symbolFlat(b,symbol);
        // The shared bar is the only idle surface; every glyph keeps its native motion.
        FlatUi191.playerBackground236(b,ControlChrome270.circle(c));
        int p=dp(c,12);b.setPadding(p,p,p,p);b.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        b.setMinimumWidth(dp(c,48));b.setMinimumHeight(dp(c,48));return b;
    }
    static void install(Activity a,LinearLayout bar){
        View parent=(View)bar.getParent();
        if(!(parent instanceof FrameLayout)||parent.getTag(KEY)!=null)return;
        FrameLayout root=(FrameLayout)parent;
        FrameLayout.LayoutParams old=(FrameLayout.LayoutParams)bar.getLayoutParams();
        int at=root.indexOfChild(bar);
        root.removeView(bar);
        HorizontalScrollView nav=new HorizontalScrollView(a);
        nav.setFillViewport(true);nav.setHorizontalScrollBarEnabled(false);
        nav.setOverScrollMode(View.OVER_SCROLL_NEVER);nav.setClipToPadding(false);
        nav.setFocusable(false);
        // Five actions retain at least 48dp on a narrow split rather than clipping.
        int hit=dp(a,48);
        bar.setPadding(0,0,0,0);bar.setMinimumWidth(hit*5);bar.setGravity(Gravity.CENTER_VERTICAL);
        for(int i=0;i<bar.getChildCount();i++){
            View child=bar.getChildAt(i);
            LinearLayout.LayoutParams cp=(LinearLayout.LayoutParams)child.getLayoutParams();
            cp.width=hit;cp.height=hit;cp.weight=1;
            child.setLayoutParams(cp);
            if(child instanceof ImageButton){
                ImageButton b=(ImageButton)child;
                b.setMinimumWidth(hit);b.setMinimumHeight(hit);
            }else if(child instanceof FrameLayout){
                View v=child.findViewById(android.R.id.text1);
                if(v==null&&((FrameLayout)child).getChildCount()>0)v=((FrameLayout)child).getChildAt(0);
                if(v instanceof TextView){
                    TextView label=(TextView)v;label.setTextColor(Color.WHITE);
                    label.setSingleLine(true);label.setTextSize(13);
                    label.setEllipsize(TextUtils.TruncateAt.END);label.setBackground(ControlChrome270.circle(a));
                }
            }
        }
        bar.setBackground(null);
        nav.addView(bar,new FrameLayout.LayoutParams(-2,-1));
        old.height=hit;old.setMargins(dp(a,8),0,dp(a,8),dp(a,4));
        nav.setVisibility(bar.getVisibility());root.addView(nav,at,old);
        View overlay=root.findViewWithTag("nicoid_short_metadata");
        View info=overlay==null?null:overlay.findViewWithTag("nicoid-media-overlay");
        Layout l=new Layout(a,root,nav,bar,info);
        root.setTag(KEY,l);root.addOnAttachStateChangeListener(l);
        l.update();
    }
    static void layout(Activity a){
        View root=a.findViewById(android.R.id.content);if(root==null)return;
        Object o=root.getTag(KEY);if(o instanceof Layout)((Layout)o).update();
    }
    static void frame(Activity a){
        View root=a.findViewById(android.R.id.content);if(root==null)return;
        Object o=root.getTag(KEY);if(o instanceof Layout)((Layout)o).frame();
    }
    static void exit(Activity a){
        View root=a.findViewById(android.R.id.content);if(root==null)return;
        Object o=root.getTag(KEY);if(o instanceof Layout)((Layout)o).close();
    }
    static void metadata(LinearLayout info,LinearLayout owner,TextView title,TextView input){
        Context c=info.getContext();
        info.setPadding(dp(c,12),dp(c,5),dp(c,12),dp(c,4));
        // Readability gradient only under metadata; never a separate video control skin.
        info.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x22000000,0xaf000000}));
        title.setIncludeFontPadding(false);title.setLineSpacing(0,1);
        if(owner.getChildCount()>0&&owner.getChildAt(0) instanceof TextView){
            TextView name=(TextView)owner.getChildAt(0);name.setIncludeFontPadding(false);
            name.setMaxLines(2);name.setEllipsize(TextUtils.TruncateAt.END);
        }
        input.setTextColor(PanelUi.ink(c));input.setShadowLayer(0,0,0,Color.TRANSPARENT);
        input.setBackground(PlayerPanel310.face(c,PlayerPanel310.surface(c),14,false));
        input.setPadding(dp(c,12),dp(c,6),dp(c,12),dp(c,6));
        input.setMinimumHeight(dp(c,48));input.setGravity(Gravity.CENTER_VERTICAL);
        ViewGroup.LayoutParams lp=input.getLayoutParams();
        if(lp instanceof LinearLayout.LayoutParams){((LinearLayout.LayoutParams)lp).topMargin=dp(c,4);input.setLayoutParams(lp);}
    }
    static void social(LinearLayout owner,JSONObject watch){
        JSONObject video=watch==null?null:watch.optJSONObject("video");
        String id=video==null?"":video.optString("id");
        // The watch alias may be ss... while video.id is the canonical
        // sm/nm/so/numeric ID (DetailData already checked the watch identity).
        if(!id.matches("(?:sm|nm|so|ss)?[0-9]+"))return;
        View prior=owner.findViewWithTag("nicoid_like");
        if(prior!=null&&!id.equals(owner.getTag(SOCIAL_ID))){
            if(prior.getParent()==owner)owner.removeView(prior);prior=null;
        }
        if(prior==null){VideoDetails.addLike(owner,watch,false);
            if(owner.findViewWithTag("nicoid_like")!=null)owner.setTag(SOCIAL_ID,id);
        }
        VideoDetails.bindOwner(owner,watch);
        Context c=owner.getContext();int hit=dp(c,48);
        for(int i=1;i<owner.getChildCount();i++){
            View v=owner.getChildAt(i);
            if(!"nicoid_like".equals(v.getTag())&&!"nicoid_follow".equals(v.getTag()))continue;
            LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)v.getLayoutParams();
            int margin=dp(c,6);
            if(lp.width!=hit||lp.height!=hit||lp.getMarginStart()!=margin||lp.gravity!=Gravity.CENTER_VERTICAL){
                lp.width=hit;lp.height=hit;lp.setMarginStart(margin);lp.gravity=Gravity.CENTER_VERTICAL;v.setLayoutParams(lp);
            }
            if(v.getAlpha()!=1f)v.setAlpha(1f);
            if(v.getMinimumWidth()!=hit)v.setMinimumWidth(hit);
            if(v.getMinimumHeight()!=hit)v.setMinimumHeight(hit);
            if(!(v.getTag(SOCIAL_FACE) instanceof Object[]))
                v.setTag(SOCIAL_FACE,new Object[2]);
            socialBackground(v);
        }
    }
    /** Only opt-in Shorts social views use the normal player's shared floating
     * control face. Keep one mutable face and common oval ripple across result
     * updates; neither glyph nor true social state is modified here. */
    static boolean socialBackground(View v){
        Object tag=v.getTag(SOCIAL_FACE);
        if(!(tag instanceof Object[]))return false;
        Object[] owned=(Object[])tag;
        int color=PlayerPanel310.surface(v.getContext());
        Drawable bg=v.getBackground();
        if(bg==null||bg!=owned[0]||!(owned[1] instanceof GradientDrawable)){
            GradientDrawable face=PanelUi.round(v.getContext(),color,100);
            v.setBackgroundTintList(null);
            FlatUi191.follow234(v,face);
            bg=v.getBackground();
            // Android may clone a drawable while installing it into a ripple.
            // Cache the actual installed content and its owner, not the input.
            if(bg instanceof RippleDrawable&&((RippleDrawable)bg).getNumberOfLayers()>0
                &&((RippleDrawable)bg).getDrawable(0) instanceof GradientDrawable)
                face=(GradientDrawable)((RippleDrawable)bg).getDrawable(0);
            owned[0]=bg;owned[1]=face;
        }
        GradientDrawable face=(GradientDrawable)owned[1];
        if(face.getColor()==null||face.getColor().getDefaultColor()!=color)face.setColor(color);
        return true;
    }
    static void refreshSocial(View info){
        if(info==null)return;
        View like=info.findViewWithTag("nicoid_like"),follow=info.findViewWithTag("nicoid_follow");
        if(like!=null)socialBackground(like);
        if(follow!=null)socialBackground(follow);
    }
    static void markSeries(View box){box.setTag(SERIES_DIALOG,Boolean.TRUE);}
    static void seriesAction(View box,Button b){
        if(!Boolean.TRUE.equals(box.getTag(SERIES_DIALOG)))return;
        Context c=b.getContext();
        b.setForeground(null);b.setStateListAnimator(null);b.setElevation(0);
        FlatUi191.replaceBackground(b,ExpressiveControl264.action(c,
            DialogColors.secondary(UiDialogs.surface(c),ThemeChoice.isNight(c)),24));
        // Dialog Glass is intentionally distinct from the playback controls preference.
        UiDialogs.glassInfoButton35(b,UiDialogs.glassPref27(c,"nicoid_glass_choice_dialogs"));
    }
    /** Click the native comment action whenever it is installed. Its own
     * state, command selection, authentication, posting and IME stay authoritative. */
    static boolean openComment(Activity a){
        View button=find(a,"commentpostbutton");
        return button!=null&&button.isEnabled()&&button.hasOnClickListeners()&&button.performClick();
    }
    static void fallbackInput(EditText input){
        Context c=input.getContext();
        input.setBackground(PlayerPanel310.face(c,PlayerPanel310.surface(c),14,false));
        input.setPadding(dp(c,12),dp(c,8),dp(c,12),dp(c,8));
        input.setMinimumHeight(dp(c,48));input.setTextColor(PanelUi.ink(c));
        input.setHintTextColor(0x99000000|(PanelUi.ink(c)&0x00ffffff));
        CommentInput315.configure(input);
    }
    static final class Layout implements View.OnAttachStateChangeListener{
        final Activity a;final FrameLayout root;final HorizontalScrollView nav;final LinearLayout bar;final View info;
        final int[] contentPos=new int[2],windowPos=new int[2],parentPos=new int[2],controlPos=new int[2];
        View controller,toolbar,normalRoot;Object normalOwner;int toolbarWidth=-1,toolbarCount=-1;boolean glass,glassKnown,fallbackOwned;
        Layout(Activity a,FrameLayout root,HorizontalScrollView nav,LinearLayout bar,View info){
            this.a=a;this.root=root;this.nav=nav;this.bar=bar;this.info=info;
        }
        void frame(){
            if(nav.getParent()!=root||!root.isAttachedToWindow())return;
            if(nav.getVisibility()!=bar.getVisibility())nav.setVisibility(bar.getVisibility());
            View old=controller;
            if(controller==null||!controller.isAttachedToWindow())controller=find(a,"controller");
            if(old!=controller||!glassKnown||(normalRoot!=null&&!normalRoot.isAttachedToWindow()))resolveOwner();
            boolean next=UiDialogs.glassPref27(a,"nicoid_glass_normal_controls")
                &&(Build.VERSION.SDK_INT<26||!a.isInPictureInPictureMode());
            if(old!=controller||!glassKnown||glass!=next){
                glassKnown=true;glass=next;bindGlass();refreshSocial(info);
            }
            if(controller!=null)NormalVideoInsets.syncShortPanel276(bar,controller);
        }
        void resolveOwner(){
            Object owner=PlayerGestures219.owner(a);
            View nativeRoot=NormalVideoInsets.nativeShortRoot276(owner);
            if(nativeRoot!=null&&!nativeRoot.isAttachedToWindow())nativeRoot=null;
            if(nativeRoot!=normalRoot||owner!=normalOwner){
                if(fallbackOwned){NormalVideoInsets.applyShortGlass276(root,false);fallbackOwned=false;}
                normalRoot=nativeRoot;normalOwner=owner;glassKnown=false;toolbar=null;
            }
        }
        void bindGlass(){
            if(normalRoot!=null&&normalOwner!=null){
                // Supported stock player: use its exact owner and prefs (H1), not a
                // second ownership tag on android.R.id.content.
                NormalVideoInsets.bindGlass255(normalRoot,normalOwner);
            }else{
                NormalVideoInsets.applyShortGlass276(root,glass);fallbackOwned=glass;
            }
        }
        void close(){
            root.setTag(KEY,null);root.removeOnAttachStateChangeListener(this);
            if(fallbackOwned)NormalVideoInsets.applyShortGlass276(root,false);NormalVideoInsets.clearShortPanel276(bar);
            nav.setVisibility(View.GONE);if(nav.getParent()==root)root.removeView(nav);
            View overlay=root.findViewWithTag("nicoid_short_metadata");
            if(overlay!=null&&overlay.getParent()==root)root.removeView(overlay);
            controller=null;toolbar=null;normalRoot=null;normalOwner=null;glassKnown=false;fallbackOwned=false;
        }
        public void onViewAttachedToWindow(View v){glassKnown=false;update();}
        public void onViewDetachedFromWindow(View v){
            if(fallbackOwned)NormalVideoInsets.applyShortGlass276(root,false);
            NormalVideoInsets.clearShortPanel276(bar);glassKnown=false;fallbackOwned=false;controller=null;normalRoot=null;normalOwner=null;
        }
        void update(){
            if(nav.getParent()!=root||root.getWidth()<=0||root.getHeight()<=0)return;
            resolveOwner();frame();if(controller==null)return;
            // Standalone a3 never enters the fragment's normal sizing callback.
            // Use that same normal tool row when width or the visible action set changes.
            View top=find(a,"topmenulay");int width=root.getWidth();
            if(top!=null){
                int count=PlayerFrame202.count(top);
                if(top!=toolbar||width!=toolbarWidth||count!=toolbarCount){
                    toolbar=top;toolbarWidth=width;toolbarCount=count;
                    PlayerFrame202.normal(normalRoot==null?root:normalRoot,false);
                }
            }
            // Retain the exact same normal binding after native controller/title rebuilds.
            if(glass)bindGlass();
            NormalVideoInsets.syncShortPanel276(bar,controller);
            root.getLocationInWindow(contentPos);
            View decor=root.getRootView();decor.getLocationInWindow(windowPos);
            WindowInsets wi=root.getRootWindowInsets();
            int left=0,right=0,bottom=0;
            if(wi!=null){
                left=wi.getStableInsetLeft();right=wi.getStableInsetRight();bottom=wi.getStableInsetBottom();
                if(Build.VERSION.SDK_INT>=28&&wi.getDisplayCutout()!=null){
                    DisplayCutout cutout=wi.getDisplayCutout();
                    left=Math.max(left,cutout.getSafeInsetLeft());right=Math.max(right,cutout.getSafeInsetRight());
                    bottom=Math.max(bottom,cutout.getSafeInsetBottom());
                }
            }
            // The content view may already be inset (including adjustResize/IME).
            // Subtract only the unconsumed portion; never stack the system inset twice.
            int bottomGap=Math.max(0,windowPos[1]+decor.getHeight()-(contentPos[1]+root.getHeight()));
            int leftGap=Math.max(0,contentPos[0]-windowPos[0]);
            int rightGap=Math.max(0,windowPos[0]+decor.getWidth()-(contentPos[0]+root.getWidth()));
            int l=dp(a,8)+Math.max(0,left-leftGap),r=dp(a,8)+Math.max(0,right-rightGap);
            int b=dp(a,4)+Math.max(0,bottom-bottomGap),h=dp(a,48);
            FrameLayout.LayoutParams np=(FrameLayout.LayoutParams)nav.getLayoutParams();
            if(np.leftMargin!=l||np.rightMargin!=r||np.bottomMargin!=b||np.height!=h){
                np.setMargins(l,0,r,b);np.height=h;nav.setLayoutParams(np);
            }
            boolean marginChanged=false;
            ViewParent parent=controller.getParent();
            int yNav=contentPos[1]+root.getHeight()-b-h, gap=dp(a,4);
            if(parent instanceof View&&controller.getLayoutParams() instanceof ViewGroup.MarginLayoutParams){
                View p=(View)parent;p.getLocationInWindow(parentPos);
                int need=Math.max(0,parentPos[1]+p.getHeight()-yNav+gap);
                ViewGroup.MarginLayoutParams cp=(ViewGroup.MarginLayoutParams)controller.getLayoutParams();
                if(cp.bottomMargin!=need){cp.bottomMargin=need;controller.setLayoutParams(cp);marginChanged=true;}
            }
            if(info!=null&&info.getLayoutParams() instanceof FrameLayout.LayoutParams){
                int ch=Math.max(controller.getHeight(),controller.getMeasuredHeight());
                if(ch<=0&&controller.getLayoutParams()!=null)ch=Math.max(0,controller.getLayoutParams().height);
                controller.getLocationInWindow(controlPos);
                int estimated=yNav-gap-ch;
                int y=!marginChanged&&ch>0&&controlPos[1]>contentPos[1]&&controlPos[1]<=yNav-gap?controlPos[1]:estimated;
                int margin=Math.max(0,contentPos[1]+root.getHeight()-y+gap);
                FrameLayout.LayoutParams ip=(FrameLayout.LayoutParams)info.getLayoutParams();
                if(ip.bottomMargin!=margin){ip.bottomMargin=margin;info.setLayoutParams(ip);}
                // A physically tiny resized window cannot contain 3 full rows.
                // Keep the native controller/navigation usable and restore metadata
                // (with its data and callbacks) when the available height returns.
                int vis=root.getHeight()-margin>=dp(a,48)?View.VISIBLE:View.INVISIBLE;
                if(info.getVisibility()!=vis)info.setVisibility(vis);
            }
        }
    }
}
