package e.e.a;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Existing Shorts controls with shared finite icon motion and a two-surface glass layout. */
public final class ShortsChrome274 {
    private static final int SORT_SYMBOL=0x7e027401;
    // Key shared with the FieldRow opt-in draw guard. Other search fields
    // never set this; they retain the original passive search ornament.
    private static final int REAL_SEARCH=0x7e027402;
    private ShortsChrome274(){}
    private static int dp(Context c,int n){return PanelUi.dp(c,n);}
    private static boolean glass(Context c){return UiDialogs.glassPref27(c,"nicoid_glass_main_bars");}

    public static Button button(Context c,String kind){
        Button button=new Button(c);
        ControlChrome270.iconButton(button,kind);
        button.setStateListAnimator(null);
        button.setElevation(0);
        button.setBackgroundTintList(null);
        return button;
    }

    public static ImageButton imageButton(Context c,String kind,String description){
        ImageButton button=new ImageButton(c);
        button.setContentDescription(description);
        image(button,kind);
        ControlChrome270.tooltip(button,description);
        return button;
    }
    /** Replace only the artwork/presentation of the actual native ImageButton. */
    public static void image(ImageButton button,String kind){
        Context c=button.getContext();
        ControlChrome270.Glyph glyph=new ControlChrome270.Glyph(c,kind);
        glyph.p.setColor(PanelUi.ink(c));
        button.setImageDrawable(glyph);
        ControlChrome270.bindImage(button,ControlChrome270.role(kind));
        button.setBackground(ControlChrome270.circle(c));
        button.setForeground(null);
        button.setBackgroundTintList(null);
        button.setStateListAnimator(null);
        button.setElevation(0);
        button.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
        button.setPadding(dp(c,12),dp(c,12),dp(c,12),dp(c,12));
    }

    public static void title(TextView title){
        Context c=title.getContext();
        title.setText(PanelUi.tr(c,"ショート","Shorts","短片"));
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        title.setTextColor(PanelUi.ink(c));
    }

    public static void prepareQuery(EditText query){
        Context c=query.getContext();
        query.setTag("nicoid-managed-input");
        query.setTextColor(PanelUi.ink(c));
        query.setHintTextColor(DialogColors.muted(ThemeChoice.isNight(c)));
        query.setBackgroundTintList(null);
        query.setBackground(null);
    }

    /** Keep the actual editor and submit button. Existing listeners are registered by bootstrap. */
    public static void search(LinearLayout root,EditText query,Button submit){
        if(!(query.getParent() instanceof LinearLayout)||query.getParent()!=submit.getParent())return;
        LinearLayout row=(LinearLayout)query.getParent();
        if(row.getParent()!=root)return;
        Context c=root.getContext();
        row.removeView(query);
        row.removeView(submit);
        row.setPadding(0,0,0,0);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout field=new LinearLayout(c);
        field.setOrientation(LinearLayout.VERTICAL);
        row.addView(field,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1));
        LinearLayout shared=NgWidgets269.searchField(field,query);
        // Keep the common field's original clear watcher; clearing also
        // runs the existing submit action to restore recommendations.
        if(shared.getChildCount()==2 && shared.getChildAt(0)==query && shared.getChildAt(1) instanceof Button)
            shared.getChildAt(1).setOnClickListener(new Clear(query,submit));
        // Move the actual submit, with its original business listener, to the
        // leading position of the same FieldRow. Opt out of *only* its passive
        // drawn ornament. There is no duplicate visible/accessibility action.
        shared.setTag(REAL_SEARCH,Boolean.TRUE);
        query.setPaddingRelative(dp(c,1),query.getPaddingTop(),dp(c,4),query.getPaddingBottom());
        ControlChrome270.iconButton(submit,"⌕");
        ControlChrome270.Glyph search=new ControlChrome270.Glyph(c,"⌕");
        search.p.setColor(UiDialogs.accent(c));
        Drawable moving=IconMotion265.wrap(submit,search,IconMotion265.SEARCH);
        int icon=dp(c,24);moving.setBounds(0,0,icon,icon);
        submit.setForegroundGravity(Gravity.CENTER);submit.setForeground(moving);
        submit.setStateListAnimator(null);
        submit.setElevation(0);
        submit.setBackgroundTintList(null);
        submit.setCompoundDrawables(null,null,null,null);
        String label=PanelUi.tr(c,"検索","Search","搜尋");
        submit.setContentDescription(label);
        ControlChrome270.tooltip(submit,label);
        shared.addView(submit,0,new LinearLayout.LayoutParams(dp(c,48),dp(c,48)));
    }

    private static GradientDrawable fill(Context c,int color,int radius){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c,radius));
        return d;
    }

    public static void sortStyle(TextView sort){
        Context c=sort.getContext();
        sort.setGravity(Gravity.CENTER);
        sort.setTextSize(12);sort.setIncludeFontPadding(false);
        sort.setTextColor(UiDialogs.accent(c));
        sort.setMinHeight(dp(c,48));
        sort.setCompoundDrawablePadding(dp(c,4));
        int ink=PanelUi.ink(c),surface=UiDialogs.surface(c);
        int tone=glass(c)?(ink&0xffffff)|0x22000000:NgWidgets269.blend(surface,ink,.08f);
        Drawable tint=fill(c,tone,24),mask=fill(c,Color.WHITE,24);
        // 32dp visual Filter Chip inside the original 48dp minimum hit box.
        Drawable ripple=new RippleDrawable(ColorStateList.valueOf(ControlChrome270.neutral(c,0x41)),tint,mask);
        sort.setBackground(new InsetDrawable(ripple,0,dp(c,8),0,dp(c,8)));
        sort.setPaddingRelative(dp(c,9),0,dp(c,9),0);
        sort.setForeground(null);
    }

    /** The current order is supplied by the real owner, never inferred from translated text. */
    public static void sortLabel(TextView sort,CharSequence label,int mode){
        if(!TextUtils.equals(sort.getText(),label))sort.setText(label);
        int key=mode==5?5:0;
        Object old=sort.getTag(SORT_SYMBOL);
        if(old instanceof Integer && ((Integer)old)==key && sort.getCompoundDrawablesRelative()[0] instanceof IconMotion265)return;
        Context c=sort.getContext();
        ControlChrome270.Glyph glyph=new ControlChrome270.Glyph(c,key==5?"random":"sort");
        glyph.p.setColor(UiDialogs.accent(c));
        int extent=dp(c,18);
        glyph.setBounds(0,0,extent,extent);
        sort.setCompoundDrawablesRelative(glyph,null,null,null);
        ControlChrome270.bindStart(sort,IconMotion265.SORT);
        sort.setTag(SORT_SYMBOL,key);
    }

    /** Concise common loading copy; errors/results retain their original content. */
    public static void loading(TextView view,boolean searching){
        Context c=view.getContext();
        view.setText(searching?
                PanelUi.tr(c,"検索中…","Searching…","搜尋中…"):
                PanelUi.tr(c,"読み込み中…","Loading…","正在載入…"));
    }

    /** The existing progress indicator and message share the same actual
     * status row, leaving the sort only the space that its label requires.
     * Keep native loading/empty/error/pagination state changes untouched. */
    public static void status(TextView count,TextView sort,ProgressBar progress){
        Context c=count.getContext();
        count.setPaddingRelative(dp(c,4),0,dp(c,4),0);
        count.setIncludeFontPadding(false);
        count.setTextColor(DialogColors.muted(ThemeChoice.isNight(c)));
        count.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        sortStyle(sort);
        if(sort.getParent() instanceof LinearLayout){
            LinearLayout row=(LinearLayout)sort.getParent();
            row.setGravity(Gravity.CENTER_VERTICAL);
            // Count/message already holds weight=1. The sort is not another
            // equal-weight placeholder: only its real text/glyph occupy space.
            sort.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            if(progress!=null && progress.getParent() instanceof ViewGroup){
                ViewGroup old=(ViewGroup)progress.getParent();
                if(old!=row && old.getChildCount()==1 && old.getParent() instanceof ViewGroup){
                    ViewGroup owner=(ViewGroup)old.getParent();
                    old.removeView(progress);owner.removeView(old);
                    int extent=dp(c,22);
                    LinearLayout.LayoutParams inline=new LinearLayout.LayoutParams(extent,extent);
                    inline.gravity=Gravity.CENTER_VERTICAL;
                    inline.setMarginStart(dp(c,4));
                    row.addView(progress,0,inline);
                }
            }
        }
    }

    /** Existing order dialog uses common builder; do not introduce a second opaque list. */
    public static void orderList(android.widget.ListView rows){
        rows.setBackground(null);
        rows.setCacheColorHint(Color.TRANSPARENT);
        rows.setDivider(null);
    }

    /** One shared header layer and one bottom layer over the same existing GridView.
     * All children, selection, listeners and adapter identity are retained. */
    public static void finish(LinearLayout root,GridView grid){
        int at=root.indexOfChild(grid),n=root.getChildCount();
        if(at<1||at>=n-1)return;
        Context c=root.getContext();
        LinearLayout top=new LinearLayout(c),bottom=new LinearLayout(c);
        top.setOrientation(LinearLayout.VERTICAL);bottom.setOrientation(LinearLayout.VERTICAL);
        top.setClipChildren(false);bottom.setClipChildren(false);
        View[] children=new View[n];
        LinearLayout.LayoutParams[] params=new LinearLayout.LayoutParams[n];
        for(int i=0;i<n;i++){
            children[i]=root.getChildAt(i);
            if(!(children[i].getLayoutParams() instanceof LinearLayout.LayoutParams))return;
            params[i]=new LinearLayout.LayoutParams((LinearLayout.LayoutParams)children[i].getLayoutParams());
        }
        root.removeAllViews();
        for(int i=0;i<n;i++)if(i!=at){
            LinearLayout.LayoutParams p=params[i];p.weight=0;
            (i<at?top:bottom).addView(children[i],p);
        }
        boolean translucency=glass(c);
        int surface=UiDialogs.surface(c);
        root.setPaddingRelative(root.getPaddingStart(),dp(c,4),root.getPaddingEnd(),dp(c,4));
        // The actual bottom actions are 48dp. A small padded capsule gives
        // the three glyphs breathing room without stealing more card area.
        bottom.setPadding(dp(c,4),0,dp(c,4),0);
        // The panel background owns no touch; actual native child controls keep listeners.
        // Only the two stationary bands may sample the GridView, never individual cards.
        if(translucency){
            grid.setClipToPadding(false);
            Overlay overlay=new Overlay(c,grid,top,bottom);
            root.addView(overlay,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f));
            int headerAlpha=ThemeChoice.isNight(c)?0xe4:0xea;
            int footerAlpha=ThemeChoice.isNight(c)?0xcd:0xe0;
            int headerFace=(surface&0xffffff)|(headerAlpha<<24);
            int footerFace=(surface&0xffffff)|(footerAlpha<<24);
            // Existing shared sampler calls PageGlass257.blur only for a separate
            // visible, permitted, overlapping source. Transparent fallback is identical.
            top.setBackground(SelectionSurface263.wrapSource(top,fill(c,headerFace,12),grid));
            bottom.setBackground(SelectionSurface263.wrapSource(bottom,fill(c,footerFace,20),grid));
            top.setClipToOutline(true);bottom.setClipToOutline(true);
            // Blank glass regions must not tap through to scrolled-under videos;
            // accessibility traverses their existing children, not a fake action.
            top.setClickable(true);bottom.setClickable(true);
            top.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            bottom.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }else{
            int plate=NgWidgets269.blend(surface,PanelUi.ink(c),.045f);
            root.addView(top,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(grid,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f));
            LinearLayout.LayoutParams footer=new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            footer.setMargins(dp(c,8),dp(c,4),dp(c,8),dp(c,4));
            root.addView(bottom,footer);
            bottom.setBackground(fill(c,plate,20));
        }
    }

    private static final class Clear implements View.OnClickListener{
        final EditText query;final Button submit;
        Clear(EditText query,Button submit){this.query=query;this.submit=submit;}
        public void onClick(View ignored){
            if(query.length()==0)return;
            query.setText("");
            submit.performClick();
        }
    }
    public static final class Anchor{
        final Object item;final int position,offset;
        Anchor(Object item,int position,int offset){this.item=item;this.position=position;this.offset=offset;}
    }
    public static Anchor capture(GridView grid){
        if(grid==null||grid.getAdapter()==null||grid.getChildCount()==0)return null;
        int p=grid.getFirstVisiblePosition();
        if(p<0||p>=grid.getAdapter().getCount())return null;
        return new Anchor(grid.getAdapter().getItem(p),p,grid.getChildAt(0).getTop()-grid.getPaddingTop());
    }
    public static void restore(GridView grid,Anchor anchor){
        if(grid==null||anchor==null||grid.getAdapter()==null)return;
        int count=grid.getAdapter().getCount();if(count==0)return;
        int p=Math.min(count-1,Math.max(0,anchor.position));
        // Same recommendation objects are retained by the existing cache. Follow
        // identity if the user changed sorting while looking at search results.
        if(grid.getAdapter().getItem(p)!=anchor.item)
            for(int i=0;i<count;i++)if(grid.getAdapter().getItem(i)==anchor.item){p=i;break;}
        grid.setSelectionFromTop(p,anchor.offset);
    }

    private static final class Overlay extends FrameLayout{
        final GridView grid;
        final View top,bottom;
        final int padTop,padBottom,gap,footerInset,footerBottom;
        Overlay(Context c,GridView grid,View top,View bottom){
            super(c);this.grid=grid;this.top=top;this.bottom=bottom;
            padTop=grid.getPaddingTop();padBottom=grid.getPaddingBottom();
            gap=dp(c,3);footerInset=dp(c,8);footerBottom=dp(c,4);
            addView(grid,new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.MATCH_PARENT));
            addView(top,new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.WRAP_CONTENT,Gravity.TOP));
            FrameLayout.LayoutParams footer=new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.WRAP_CONTENT,Gravity.BOTTOM);
            footer.setMargins(footerInset,0,footerInset,footerBottom);
            addView(bottom,footer);
        }
        @Override protected void onMeasure(int w,int h){
            int available=MeasureSpec.getSize(h);
            if(available>0){
                int width=MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(w),MeasureSpec.EXACTLY);
                int limit=MeasureSpec.makeMeasureSpec(available,MeasureSpec.AT_MOST);
                top.measure(width,limit);
                int footerWidth=MeasureSpec.makeMeasureSpec(Math.max(0,MeasureSpec.getSize(w)-2*footerInset),MeasureSpec.EXACTLY);
                bottom.measure(footerWidth,limit);
                // A shrunken IME/multi-window viewport can physically be shorter
                // than both bars combined. Keep the search reachable and do not
                // lay overlapping controls over it. Restore bottom on expansion.
                boolean compact=top.getMeasuredHeight()+bottom.getMeasuredHeight()+gap+footerBottom>available;
                int visibility=compact?View.INVISIBLE:View.VISIBLE;
                if(bottom.getVisibility()!=visibility)bottom.setVisibility(visibility);
                int t=padTop+top.getMeasuredHeight()+gap,b=padBottom+(compact?0:bottom.getMeasuredHeight()+footerBottom+gap);
                if(t!=grid.getPaddingTop()||b!=grid.getPaddingBottom())
                    grid.setPadding(grid.getPaddingLeft(),t,grid.getPaddingRight(),b);
            }
            super.onMeasure(w,h);
        }
    }
}
