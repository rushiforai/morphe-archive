package widgetify.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.FrameLayout;
import java.util.WeakHashMap;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Switch;
import java.lang.reflect.Method;

/** Presentation only. Keep the original view IDs, listeners, visibility and all update data. */
public final class ModernUi {
    private static final String TAG = "WidgetifyModernUI";
    private static final int[] ROWS = {0x7f0a0232,0x7f0a0230,0x7f0a0231,0x7f0a022b,0x7f0a022e,0x7f0a022f,0x7f0a022d};
    private static final int[] ICONS = {0x7f0a019d,0x7f0a019a,0x7f0a019c,0x7f0a018e,0x7f0a0195,0x7f0a0196,0x7f0a018f};
    private static final int[] TITLES = {0x7f0a02eb,0x7f0a02e4,0x7f0a02e9,0x7f0a02d1,0x7f0a02dd,0x7f0a02df,0x7f0a02d6};
    private static final int[] GLOBAL_ROWS = {0x7f0a0170,0x7f0a016d,0x7f0a0168,0x7f0a016e,0x7f0a016c,0x7f0a016a,0x7f0a016f,0x7f0a0169,0x7f0a016b};
    private static final int[] GLOBAL_ICONS = {0x7f0a019b,0x7f0a0194,0x7f0a018b,0x7f0a0192,0x7f0a0191,0x7f0a0190,0x7f0a0196,0x7f0a018c,0x7f0a0193};
    private static final int[] GLOBAL_TITLES = {0x7f0a02e5,0x7f0a02dc,0x7f0a02cd,0x7f0a02d9,0x7f0a02d8,0x7f0a02d7,0x7f0a02df,0x7f0a02d0,0x7f0a02da};
    private static final int[] GLOBAL_KINDS = {1,6,7,4,8,9,5,10,11};
    private static final WeakHashMap<View,Integer> originalBannerHeights = new WeakHashMap<>();
    private static final int REASON = 0x7f0a02e8;
    private ModernUi() {}

    private static final class Palette {
        final int panel, panelEnd, border, title, secondary, accent, pink, tile, ripple, warning, disabled;
        Palette(Context c) {
            boolean dark = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            panel=dark?0xff201c27:0xfffaf6ff; panelEnd=dark?0xff17131d:0xfff1e9fa;
            border=dark?0xff58386e:0xffd4b7eb; title=dark?0xfff5effb:0xff251831;
            secondary=dark?0xffc5b4d2:0xff695775; accent=dark?0xffd695ff:0xff7430b5;
            pink=dark?0xffff8fd1:0xffa82179; tile=dark?0xff35263f:0xffeadaf7;
            ripple=dark?0x33d695ff:0x247430b5; warning=dark?0xffffb4b5:0xffa22d3e;
            disabled=dark?0xff9586a2:0xff83728e;
        }
    }
    private static int dp(Context c, float n) { return Math.round(n*c.getResources().getDisplayMetrics().density); }
    private static GradientDrawable shape(Context c,int color,float radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(c,radius)); return d;
    }
    private static ColorStateList textColors(int enabled,int disabled) {
        return new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[0]},new int[]{disabled,enabled});
    }
    public static void decorateWindow(Activity a) {
        if(a==null)return;
        try {
            Window w=a.getWindow(); if(w==null)return;
            Palette p=new Palette(a);
            GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{p.panel,p.panelEnd});
            bg.setCornerRadius(dp(a,18)); bg.setStroke(dp(a,1),p.border);
            View decor=w.getDecorView();
            w.setBackgroundDrawable(bg);
            // The old dialog has oversized background insets. Keep a small content inset.
            decor.setPadding(dp(a,8),dp(a,8),dp(a,8),dp(a,8));
        } catch(RuntimeException e) { Log.w(TAG,"Popup window styling skipped: "+e.getClass().getSimpleName()); }
    }
    /** Called after the original banner helper has returned, on the UI thread.
     * Never remove/hide the anchor or alter its constraints. Restore its stock height
     * if a real banner is returned or an existing child is present. */
    public static void fitBanner(Activity a, Object banner) {
        if(a==null)return;
        try {
            View v=a.findViewById(0x7f0a0064);
            if(!(v instanceof FrameLayout) || v.getLayoutParams()==null)return;
            FrameLayout slot=(FrameLayout)v;
            ViewGroup.LayoutParams lp=slot.getLayoutParams();
            Integer original=originalBannerHeights.get(slot);
            if(original==null) {
                original=lp.height;
                if(original<=0)return;
                originalBannerHeights.put(slot,original);
            }
            int desired=(banner==null && slot.getChildCount()==0)?dp(a,1):original;
            if(lp.height!=desired){lp.height=desired;slot.setLayoutParams(lp);}
        } catch(RuntimeException e){Log.w(TAG,"Banner spacing unchanged: "+e.getClass().getSimpleName());}
    }
    public static void decorate(View root) {
        decorateMenu(root,ROWS,ICONS,TITLES,false);
    }
    public static void decorateGlobal(View root) {
        decorateMenu(root,GLOBAL_ROWS,GLOBAL_ICONS,GLOBAL_TITLES,true);
    }
    private static void decorateMenu(View root,int[] rowIds,int[] iconIds,int[] titleIds,boolean global) {
        if(root==null)return;
        try {
            // Preflight all IDs and types before altering anything. Never replace the actual rows or their listeners.
            RelativeLayout[] rows=new RelativeLayout[rowIds.length];
            ImageView[] icons=new ImageView[rowIds.length];
            TextView[] titles=new TextView[rowIds.length];
            for(int i=0;i<rowIds.length;i++) {
                View row=root.findViewById(rowIds[i]); View icon=root.findViewById(iconIds[i]); View title=root.findViewById(titleIds[i]);
                if(!(row instanceof RelativeLayout)||!(icon instanceof ImageView)||!(title instanceof TextView)) {
                    Log.w(TAG,"Popup layout mismatch; stock menu retained"); return;
                }
                rows[i]=(RelativeLayout)row; icons[i]=(ImageView)icon; titles[i]=(TextView)title;
                if(icons[i].getParent()!=rows[i]||titles[i].getParent()!=rows[i])return;
            }
            Context c=root.getContext(); Palette p=new Palette(c);
            root.setPaddingRelative(dp(c,2),dp(c,2),dp(c,2),dp(c,2));
            for(int i=0;i<rows.length;i++) {
                RelativeLayout row=rows[i]; ImageView icon=icons[i]; TextView title=titles[i];
                boolean highlighted=global?i==2:i==6;
                styleMenuRow(row,icon,title,p,highlighted,global?GLOBAL_KINDS[i]:i,!global&&i==6,null);
            }
            // The original action views and listeners are retained.
            cleanLegacyActionLabel(global ? titles[4] : titles[5]);
        } catch(RuntimeException e) { Log.w(TAG,"Popup styling incomplete: "+e.getClass().getSimpleName()); }
    }
    private static void cleanLegacyActionLabel(TextView view) {
        CharSequence original=view.getText();
        if(original==null)return;
        String value=original.toString();
        String cleaned=LegacyActionLabels.clean(value);
        if(!value.equals(cleaned))view.setText(cleaned);
    }
    /** Independent appearance extension supplies a native-layout row and its icon. */
    public static void decorateAppearanceRow(RelativeLayout row,ImageView icon,TextView title){
        if(row==null||icon==null||title==null)return;
        styleMenuRow(row,icon,title,new Palette(row.getContext()),false,0,false,icon.getDrawable());
    }
    private static void styleMenuRow(RelativeLayout row,ImageView icon,TextView title,Palette p,boolean highlighted,int kind,boolean appIcon,Drawable customIcon){
        Context c=row.getContext();
        GradientDrawable fill=shape(c,highlighted?p.tile:0x00000000,12);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(p.ripple),fill,shape(c,0xffffffff,12)));
        row.setPaddingRelative(dp(c,6),dp(c,3),dp(c,6),dp(c,3));
        row.setMinimumHeight(dp(c,48));
        ViewGroup.LayoutParams rowLp=row.getLayoutParams();
        if(rowLp instanceof ViewGroup.MarginLayoutParams){
            ViewGroup.MarginLayoutParams mlp=(ViewGroup.MarginLayoutParams)rowLp;
            mlp.setMargins(dp(c,2),dp(c,1),dp(c,2),dp(c,1));
            mlp.setMarginStart(dp(c,2));mlp.setMarginEnd(dp(c,2));row.setLayoutParams(mlp);
        }
        ViewGroup.LayoutParams lp=icon.getLayoutParams(); lp.width=dp(c,34);lp.height=dp(c,34);
        if(lp instanceof ViewGroup.MarginLayoutParams){
            ViewGroup.MarginLayoutParams mlp=(ViewGroup.MarginLayoutParams)lp;mlp.setMarginEnd(dp(c,8));
        }
        icon.setLayoutParams(lp);
        icon.setScaleX(1f);icon.setScaleY(1f);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setBackground(shape(c,p.tile,11));
        int pad=dp(c,appIcon?3:6);icon.setPadding(pad,pad,pad,pad);
        icon.clearColorFilter();icon.setImageTintList(null);
        if(appIcon) {
            // Use whatever launcher icon is selected, including the original if Change app icon is OFF.
            Drawable launcherIcon=c.getApplicationInfo().loadIcon(c.getPackageManager());
            if(launcherIcon!=null)icon.setImageDrawable(launcherIcon);
        } else if(customIcon!=null){icon.setImageDrawable(customIcon);icon.setColorFilter(p.accent);}
        else icon.setImageDrawable(new OutlineIcon(kind,p.accent));
        styleText(title,highlighted?p.pink:p.title,p.disabled,16,true);
        for(int j=0;j<row.getChildCount();j++) {
            View child=row.getChildAt(j);
            if(child instanceof TextView && child!=title) {
                TextView sub=(TextView)child;
                styleText(sub,(sub.getId()==REASON||sub.getId()==0x7f0a02cf)?p.warning:p.secondary,p.disabled,13,false);
            }
        }
    }
    private static void styleText(TextView v,int color,int disabled,float size,boolean title) {
        if(Build.VERSION.SDK_INT>=26)v.setAutoSizeTextTypeWithDefaults(TextView.AUTO_SIZE_TEXT_TYPE_NONE);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP,size);
        v.setTextColor(textColors(color,disabled));
        v.setTypeface(Typeface.create(title?"sans-serif-medium":"sans-serif",Typeface.NORMAL));
    }
    // SettingsActivity1/2/3 inherit the same base Activity and preference adapter.
    // Do not touch the adapter when it is used by other activities or libraries.
    private static boolean isSettingsContext(Context c) {
        for(int i=0;c!=null && i<16;i++) {
            String name=c.getClass().getName();
            if(name.equals("com.binarysmith.webclipwidget.SettingsActivity") ||
               name.equals("com.binarysmith.webclipwidget.SettingsActivity1") ||
               name.equals("com.binarysmith.webclipwidget.SettingsActivity2") ||
               name.equals("com.binarysmith.webclipwidget.SettingsActivity3"))return true;
            if(!(c instanceof ContextWrapper))return false;
            Context next=((ContextWrapper)c).getBaseContext();
            if(next==c)return false;
            c=next;
        }
        return false;
    }
    private static void invokeTint(View view,String name,Class<?> type,Object value) {
        // The extension intentionally has no compile-time dependency on the APK's AppCompat.
        try { view.getClass().getMethod(name,type).invoke(view,value); }
        catch(ReflectiveOperationException | RuntimeException ignored) { /* native theme remains */ }
    }
    public static void decorateSettings(Activity a) {
        if(a==null || !isSettingsContext(a))return;
        decorateScreenSurface(a);
    }
    public static void decorateMain(Activity a) {
        if(a==null || !a.getClass().getName().equals("com.binarysmith.webclipwidget.MainActivity"))return;
        decorateScreenSurface(a);
    }
    private static void decorateScreenSurface(Activity a) {
        try {
            View toolbar=a.findViewById(0x7f0a02f4);
            View content=a.findViewById(0x7f0a010f);
            if(toolbar==null || content==null || !toolbar.getClass().getName().equals("androidx.appcompat.widget.Toolbar"))return;
            Palette p=new Palette(a);
            GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{p.panel,p.tile});
            toolbar.setBackground(bg);
            invokeTint(toolbar,"setTitleTextColor",int.class,p.title);
            invokeTint(toolbar,"setSubtitleTextColor",int.class,p.secondary);
            try {
                Method getter=toolbar.getClass().getMethod("getNavigationIcon");
                Object icon=getter.invoke(toolbar);
                if(icon instanceof Drawable){
                    Drawable d=((Drawable)icon).mutate();d.setTint(p.accent);
                    invokeTint(toolbar,"setNavigationIcon",Drawable.class,d);
                }
            } catch(ReflectiveOperationException | RuntimeException ignored) { }
            content.setBackgroundColor(p.panelEnd);
            View recycler=a.findViewById(0x7f0a023f);
            if(recycler!=null)recycler.setBackgroundColor(p.panelEnd);
            // No changes to system-bar flags, activity theme, action bar actions or insets.
        } catch(RuntimeException e){Log.w(TAG,"Screen surface styling skipped: "+e.getClass().getSimpleName());}
    }
    private static ColorStateList controlColors(Palette p,boolean track) {
        return new ColorStateList(new int[][]{
            new int[]{-android.R.attr.state_enabled},
            new int[]{android.R.attr.state_checked}, new int[0]},
            new int[]{track?p.border:p.disabled,track?p.accent:p.pink,track?p.tile:p.secondary});
    }
    private static void tintSettingsControls(View view,Palette p) {
        if(view instanceof Switch) {
            Switch s=(Switch)view;s.setThumbTintList(controlColors(p,false));s.setTrackTintList(controlColors(p,true));
        } else if(view.getClass().getName().equals("androidx.appcompat.widget.SwitchCompat")) {
            invokeTint(view,"setThumbTintList",ColorStateList.class,controlColors(p,false));
            invokeTint(view,"setTrackTintList",ColorStateList.class,controlColors(p,true));
        } else if(view instanceof CompoundButton) {
            ((CompoundButton)view).setButtonTintList(controlColors(p,false));
        } else if(view instanceof SeekBar) {
            SeekBar bar=(SeekBar)view;
            bar.setThumbTintList(textColors(p.pink,p.disabled));
            bar.setProgressTintList(textColors(p.accent,p.disabled));
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(p.border));
        }
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++)tintSettingsControls(group.getChildAt(i),p);
        }
    }
    /** Called AFTER the native PreferenceGroupAdapter completes each binding, including recycled rows. */
    public static void decoratePreference(View row,boolean category) {
        if(row==null || !isSettingsContext(row.getContext()))return;
        try {
            View titleView=row.findViewById(android.R.id.title);
            if(!(titleView instanceof TextView))return;
            TextView title=(TextView)titleView;
            View summaryView=row.findViewById(android.R.id.summary);
            Context c=row.getContext();Palette p=new Palette(c);
            if(category){
                // Category headings are intentionally not selectable; keep their accent even when disabled.
                title.setTextColor(p.accent);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP,14);
                title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            }else{
                styleText(title,p.title,p.disabled,16,true);
                // Only patch-added Settings titles carry this literal prefix. Rebind
                // from the native preference title, preserving all other spans.
                CharSequence label=title.getText();
                if(label!=null&&label.toString().startsWith("•\u00a0")){
                    android.text.SpannableString marked=new android.text.SpannableString(label);
                    for(android.text.style.ForegroundColorSpan old:marked.getSpans(0,1,android.text.style.ForegroundColorSpan.class)){
                        if(marked.getSpanStart(old)==0&&marked.getSpanEnd(old)==1)marked.removeSpan(old);
                    }
                    for(android.text.style.RelativeSizeSpan old:marked.getSpans(0,1,android.text.style.RelativeSizeSpan.class)){
                        if(marked.getSpanStart(old)==0&&marked.getSpanEnd(old)==1)marked.removeSpan(old);
                    }
                    marked.setSpan(new android.text.style.ForegroundColorSpan(title.isEnabled()?p.accent:p.disabled),0,1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    marked.setSpan(new android.text.style.RelativeSizeSpan(0.8f),0,1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    title.setText(marked);
                }
                if(row.isClickable() && row.isEnabled()){
                    row.setBackground(new RippleDrawable(ColorStateList.valueOf(p.ripple),shape(c,p.panel,10),shape(c,0xffffffff,10)));
                }
                // Preserve original icon slots, widget controls and horizontal indentation.
                // Only shrink stock text padding on ordinary material preference rows.
                if(title.getParent() instanceof RelativeLayout && ((View)title.getParent()).getParent()==row){
                    View text=(View)title.getParent();
                    text.setPaddingRelative(text.getPaddingStart(),dp(c,8),text.getPaddingEnd(),dp(c,8));
                }
            }
            if(summaryView instanceof TextView)styleText((TextView)summaryView,p.secondary,p.disabled,13,false);
            View value=row.findViewById(0x7f0a0270);
            if(value instanceof TextView)styleText((TextView)value,p.accent,p.disabled,14,true);
            tintSettingsControls(row,p);
            // Never change preference IDs, checked/progress state, enabled/visible state, listeners or persistence.
        }catch(RuntimeException e){Log.w(TAG,"Settings row styling skipped: "+e.getClass().getSimpleName());}
    }
    /** Only the two verified library Activities. No listeners, selection or drag/drop changes. */
    public static void decorateLibrary(Activity a) {
        if(a==null)return;
        String owner=a.getClass().getName();
        boolean manage=owner.equals("com.binarysmith.webclipwidget.ManageActivity");
        if(!manage && !owner.equals("com.binarysmith.webclipwidget.LogActivity"))return;
        decorateScreenSurface(a);
        try {
            Palette p=new Palette(a);
            if(manage){
                View toolbar=a.findViewById(0x7f0a02f4);
                if(toolbar!=null && toolbar.getClass().getName().equals("androidx.appcompat.widget.Toolbar")){
                    try {
                        Object subtitle=toolbar.getClass().getMethod("getSubtitle").invoke(toolbar);
                        if(subtitle instanceof CharSequence && LegacyActionLabels.isExperimentalManagerSubtitle((CharSequence)subtitle))
                            invokeTint(toolbar,"setSubtitle",CharSequence.class,null);
                    } catch(ReflectiveOperationException | RuntimeException ignored) { }
                }
                for(int id:new int[]{0x7f0a02ab,0x7f0a031e}){
                    View header=a.findViewById(id);
                    if(header instanceof android.widget.CheckBox){
                        styleText((TextView)header,p.title,p.disabled,13,true);
                        tintSettingsControls(header,p);
                    }
                }
                View separator=a.findViewById(0x7f0a0178);
                if(separator!=null)separator.setBackgroundColor(p.border);
            }
            // The screen may have multiple nested fragments. Traverse only its content, not the ad slot.
            View content=a.findViewById(0x7f0a010f);
            if(content!=null)decorateRefreshSurfaces(content,p);
        }catch(RuntimeException e){Log.w(TAG,"Library surface styling skipped: "+e.getClass().getSimpleName());}
    }
    private static void decorateRefreshSurfaces(View v,Palette p){
        if(v.getClass().getName().equals("androidx.swiperefreshlayout.widget.SwipeRefreshLayout")){
            invokeTint(v,"setColorSchemeColors",int[].class,new int[]{p.accent,p.pink});
            invokeTint(v,"setProgressBackgroundColorSchemeColor",int.class,p.panel);
        }
        if(v.getClass().getName().equals("androidx.recyclerview.widget.RecyclerView")){
            v.setBackgroundColor(p.panelEnd);
            return; // Existing holders have their own scoped hooks; never traverse/rebind them here.
        }
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++)decorateRefreshSurfaces(g.getChildAt(i),p);
        }
    }
    private static TextView text(View root,int id){
        View v=root.findViewById(id);return v instanceof TextView?(TextView)v:null;
    }
    /** Called once on creation, after the original holder has installed all listeners. */
    public static void decorateSystemSlot(View row){
        if(row==null)return;
        try{
            TextView check=text(row,0x7f0a00fa),size=text(row,0x7f0a02e1);
            View preview=row.findViewById(0x7f0a0199),image=row.findViewById(0x7f0a0198);
            View empty=row.findViewById(0x7f0a018d),add=row.findViewById(0x7f0a02cc);
            if(!(check instanceof android.widget.CheckBox)||size==null||!(preview instanceof android.widget.ScrollView)||
                !(image instanceof ImageView)||!(empty instanceof ImageView)||!(add instanceof android.widget.Button))return;
            Context c=row.getContext();Palette p=new Palette(c);
            styleText(check,p.title,p.disabled,13,true);tintSettingsControls(check,p);
            styleText(size,p.secondary,p.disabled,12,false);
            // Keep original preview dimensions, image scaling, empty icon and native Add action.
            preview.setBackground(shape(c,p.panel,8));
            TextView button=(TextView)add;
            CharSequence label=button.getText();
            // Strip the legacy emoji/plus prefix only; retain the translated label.
            String clean=label.toString().replaceFirst("^[+\\u2795\\uFF0B\\uFE0F\\s]+", "");
            if(!clean.isEmpty() && !clean.contentEquals(label))button.setText(clean);
            OutlineIcon plus=new OutlineIcon(12,p.accent);
            plus.setBounds(0,0,dp(c,19),dp(c,19));
            button.setCompoundDrawablesRelative(plus,null,null,null);
            button.setCompoundDrawablePadding(dp(c,7));
            button.setAllCaps(false);
            styleText(button,p.accent,p.disabled,14,true);
            button.setBackgroundTintList(null);
            GradientDrawable fill=shape(c,p.tile,10);fill.setStroke(dp(c,1),p.border);
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(p.ripple),fill,null));
            button.setPadding(dp(c,12),dp(c,7),dp(c,12),dp(c,7));
            button.setMinHeight(dp(c,40));
        }catch(RuntimeException e){Log.w(TAG,"System slot styling skipped: "+e.getClass().getSimpleName());}
    }
    public static void decorateSourceEntry(View row){
        if(row==null)return;
        try{
            TextView check=text(row,0x7f0a00fc),url=text(row,0x7f0a02ed),drag=text(row,0x7f0a02d4);
            if(!(check instanceof android.widget.CheckBox)||url==null||drag==null)return;
            Palette p=new Palette(row.getContext());
            styleText(check,p.title,p.disabled,14,true);tintSettingsControls(check,p);
            styleText(url,p.secondary,p.disabled,12,false);
            drag.setTextColor(textColors(p.accent,p.disabled));
            // Deliberately preserve the source row background, elevation, drag handle and dimensions:
            // its holder caches a ColorDrawable and restores it after selection/drag operations.
        }catch(RuntimeException e){Log.w(TAG,"Widget source styling skipped: "+e.getClass().getSimpleName());}
    }
    /** Only active source drag highlight. Stock holder still owns selection/elevation/reset. */
    public static void decorateSourceDrag(View row,int originalColor){
        if(row==null)return;
        try {
            Context c=row.getContext();Palette p=new Palette(c);
            GradientDrawable bg=shape(c,p.tile,10);bg.setStroke(dp(c,1),p.accent);
            row.setBackground(bg);
        }catch(RuntimeException e){row.setBackgroundColor(originalColor);Log.w(TAG,"Source drag styling skipped: "+e.getClass().getSimpleName());}
    }
    // Verified stock custom-content layouts. IDs are scoped to their own root;
    // button_save_to_file is also used by Configure and must not be styled globally.
    private static final int[] SHARE_ACTIONS={0x7f0a00e6,0x7f0a00e5,0x7f0a00e4,0x7f0a00de};
    private static final int[] DEV_ACTIONS={0x7f0a00dc,0x7f0a00e4,0x7f0a00e3,0x7f0a00db,0x7f0a00df,0x7f0a00e0,0x7f0a00e1};
    public static void decorateSharePanel(View root){decorateCustomPanel(root,SHARE_ACTIONS,0);}
    public static void decorateDeveloperPanel(View root){decorateCustomPanel(root,DEV_ACTIONS,1);}
    public static void decorateSchedulePanel(View root){
        if(root==null || !(root.findViewById(0x7f0a02ef) instanceof android.widget.TimePicker) ||
                !(root.findViewById(0x7f0a00f4) instanceof android.widget.CheckBox))return;
        decorateCustomPanel(root,new int[0],2);
    }
    public static void decorateWebFormPanel(View root){
        if(root==null || !(root.findViewById(0x7f0a00f4) instanceof android.widget.CheckBox) ||
                !(root.findViewById(0x7f0a0127) instanceof TextView))return;
        decorateCustomPanel(root,new int[0],3);
    }
    private static void decorateCustomPanel(View root,int[] actions,int kind){
        if(!(root instanceof android.widget.ScrollView))return;
        try {
            for(int id:actions)if(!(root.findViewById(id) instanceof android.widget.Button))return;
            Palette p=new Palette(root.getContext());
            for(int id:actions){
                android.widget.Button b=(android.widget.Button)root.findViewById(id);
                boolean primary=kind==0 && id==0x7f0a00e5;
                boolean caution=kind==1 && (id==0x7f0a00dc || id==0x7f0a00db);
                stylePanelAction(b,p,primary?p.pink:caution?p.warning:p.accent);
                if(kind==0 && id==0x7f0a00de)cleanLegacyActionLabel(b);
            }
            tintPanelFields(root,p,kind);
            dialogEvent("custom_panel="+kind+" actions="+actions.length);
        }catch(RuntimeException e){Log.w(TAG,"Custom panel styling skipped: "+e.getClass().getSimpleName());}
    }
    private static void stylePanelAction(android.widget.Button b,Palette p,int color){
        Context c=b.getContext();
        GradientDrawable enabled=shape(c,p.tile,10);enabled.setStroke(dp(c,1),p.border);
        GradientDrawable disabled=shape(c,p.panel,10);disabled.setStroke(dp(c,1),p.border);
        android.graphics.drawable.StateListDrawable states=new android.graphics.drawable.StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled},disabled);states.addState(new int[0],enabled);
        b.setBackgroundTintList(null);
        b.setBackground(new android.graphics.drawable.InsetDrawable(new RippleDrawable(ColorStateList.valueOf(p.ripple),states,shape(c,p.title,10)),0,dp(c,4),0,dp(c,4)));
        b.setAllCaps(false);b.setTextSize(TypedValue.COMPLEX_UNIT_SP,14);
        b.setTextColor(textColors(color,p.disabled));
        // Tint, never replace the original action icons (permission ticks/crosses can change later).
        b.setCompoundDrawableTintList(textColors(color,p.disabled));
        b.setCompoundDrawablePadding(dp(c,8));
        b.setPaddingRelative(dp(c,12),dp(c,10),dp(c,12),dp(c,10));
        b.setMinHeight(dp(c,48));b.setMinimumHeight(dp(c,48));
        ViewGroup.LayoutParams raw=b.getLayoutParams();
        if(raw instanceof ViewGroup.MarginLayoutParams){
            ViewGroup.MarginLayoutParams lp=(ViewGroup.MarginLayoutParams)raw;
            lp.topMargin=Math.max(lp.topMargin,dp(c,4));lp.bottomMargin=Math.max(lp.bottomMargin,dp(c,4));
            b.setLayoutParams(lp);
        }
    }
    private static void tintPanelFields(View v,Palette p,int kind){
        // Do not descend into native clock controls or alter their internal states.
        if(v instanceof android.widget.TimePicker || v instanceof android.widget.NumberPicker)return;
        if(v instanceof Switch || v.getClass().getName().equals("com.google.android.material.switchmaterial.SwitchMaterial")){
            invokeTint(v,"setThumbTintList",ColorStateList.class,controlColors(p,false));
            invokeTint(v,"setTrackTintList",ColorStateList.class,controlColors(p,true));
            ((TextView)v).setTextColor(textColors(p.title,p.disabled));
        }else if(v instanceof SeekBar){
            SeekBar bar=(SeekBar)v;bar.setThumbTintList(textColors(p.pink,p.disabled));
            bar.setProgressTintList(textColors(p.accent,p.disabled));bar.setProgressBackgroundTintList(ColorStateList.valueOf(p.border));
        }else if(v instanceof android.widget.CheckBox){
            android.widget.CheckBox check=(android.widget.CheckBox)v;
            check.setButtonTintList(controlColors(p,false));check.setTextColor(textColors(p.title,p.disabled));
        }else if(v instanceof android.widget.EditText){
            android.widget.EditText edit=(android.widget.EditText)v;
            edit.setTextColor(textColors(p.title,p.disabled));edit.setHintTextColor(textColors(p.secondary,p.disabled));
            edit.setBackgroundTintList(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{android.R.attr.state_focused},new int[0]},new int[]{p.disabled,p.accent,p.border}));
        }else if(v.getClass()==TextView.class || v.getClass().getName().equals("androidx.appcompat.widget.AppCompatTextView")){
            TextView t=(TextView)v;int color=p.secondary;
            if(kind==0){
                // Resource IDs from the original 2810 APK; compare localized label, not English hardcoding.
                if(sameLabel(t,0x7f1302b4))color=p.warning;
                else if(sameLabel(t,0x7f1302b2)||sameLabel(t,0x7f1302b1)||t.getId()==0x7f0a02e0)color=p.title;
            } else if(kind==3 || t.getId()==0x7f0a02db)color=p.title;
            else if(t.getId()==0x7f0a030e)color=p.warning;
            t.setTextColor(textColors(color,p.disabled));
        }else if(kind==1 && v.getClass()==View.class){
            // Three stock separator lines in Developer panel only.
            v.setBackgroundColor(p.border);
        }
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)tintPanelFields(g.getChildAt(i),p,kind);}
    }
    private static boolean sameLabel(TextView t,int res){
        try{return android.text.TextUtils.equals(t.getText(),t.getResources().getText(res));}
        catch(android.content.res.Resources.NotFoundException ignored){return false;}
    }

    // Known custom content under AppCompat's original custom FrameLayout (0x7f0a0115).
    // No broad traversal of arbitrary app/SDK dialog content.
    private static void tintKnownAlertForms(Window w,Palette p){
        View custom=w.findViewById(0x7f0a0115);
        if(!(custom instanceof FrameLayout))return;
        boolean password=custom.findViewById(0x7f0a01a3) instanceof android.widget.EditText && custom.findViewById(0x7f0a01a4) instanceof ViewGroup;
        boolean battery=custom.findViewById(0x7f0a030e) instanceof TextView && custom.findViewById(0x7f0a0307) instanceof ViewGroup;
        boolean range=custom.findViewById(0x7f0a00c6) instanceof android.widget.TimePicker && custom.findViewById(0x7f0a0143) instanceof android.widget.TimePicker;
        boolean span=custom.findViewById(0x7f0a017f) instanceof android.widget.NumberPicker && custom.findViewById(0x7f0a01dd) instanceof android.widget.NumberPicker;
        boolean viewport=custom.findViewById(0x7f0a026f) instanceof SeekBar;
        boolean week=true;
        for(int id:new int[]{0x7f0a02a3,0x7f0a02a4,0x7f0a02a5,0x7f0a02a6,0x7f0a02a7,0x7f0a02a8,0x7f0a02a9}){
            View v=custom.findViewById(id);if(v==null || !v.getClass().getName().equals("com.google.android.material.switchmaterial.SwitchMaterial")){week=false;break;}
        }
        if(password || battery || range || span || viewport || week)tintPanelFields(custom,p,4);
    }
    /** Shared dialog styling. AppCompat hook runs after native onCreate; native
     * confirmations use the same code after show. Never replace content, callbacks,
     * input fields, adapters or dialog lifecycle listeners. */
    public static void decorateConfirmDialog(android.app.AlertDialog dialog){
        decorateDialog(dialog,false);
    }
    public static void decorateAppCompatDialog(android.app.Dialog dialog){
        decorateDialog(dialog,true);
    }
    public static void decorateNativeDialog(android.app.Dialog dialog){
        if(dialog instanceof android.app.AlertDialog)decorateDialog(dialog,false);
    }
    private static void decorateDialog(android.app.Dialog dialog,boolean appCompat){
        if(dialog==null)return;
        try {
            Context c=dialog.getContext();Palette p=new Palette(c);Window w=dialog.getWindow();
            if(w==null)return;
            int parentId=appCompat?0x7f0a0222:c.getResources().getIdentifier("parentPanel","id","android");
            int titleId=appCompat?0x7f0a009a:c.getResources().getIdentifier("alertTitle","id","android");
            View parent=parentId==0?null:w.findViewById(parentId);
            View title=titleId==0?null:w.findViewById(titleId);
            View message=w.findViewById(android.R.id.message);
            // Skip foreign layouts with no recognized alert content. Never repaint an arbitrary Activity/window.
            if(parent==null && title==null && message==null && w.findViewById(android.R.id.button1)==null && w.findViewById(android.R.id.button2)==null && w.findViewById(android.R.id.button3)==null)return;
            GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{p.panel,p.panelEnd});
            bg.setCornerRadius(dp(c,18));bg.setStroke(dp(c,1),p.border);
            // Preserve the normal window sizing; only change its background and insets.
            w.setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(bg,dp(c,8)));
            if(parent!=null)parent.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            if(title instanceof TextView)((TextView)title).setTextColor(p.title);
            if(message instanceof TextView)((TextView)message).setTextColor(p.secondary);
            // The stock alert title's icon is separate from the button compound drawables.
            View icon=w.findViewById(android.R.id.icon);
            if(title!=null && icon instanceof ImageView && icon.getVisibility()==View.VISIBLE && icon.getLayoutParams()!=null && ((ImageView)icon).getDrawable()!=null){
                ViewGroup.LayoutParams lp=icon.getLayoutParams();lp.width=dp(c,24);lp.height=dp(c,24);icon.setLayoutParams(lp);
                ((ImageView)icon).setScaleType(ImageView.ScaleType.FIT_CENTER);
            }
            int count=0;
            if(styleDialogButton(w.findViewById(android.R.id.button1),p,p.pink))count++;
            if(styleDialogButton(w.findViewById(android.R.id.button2),p,p.secondary))count++;
            if(styleDialogButton(w.findViewById(android.R.id.button3),p,p.accent))count++;
            // Retain native checked state, choice mode, adapter, list padding and item handlers.
            View list=w.findViewById(android.R.id.list);
            // AppCompat replaces its scroll area with a native RecycleListView (no ID).
            if(!(list instanceof android.widget.ListView) && appCompat){
                View content=w.findViewById(0x7f0a010c);
                if(content instanceof ViewGroup){ViewGroup group=(ViewGroup)content;
                    for(int i=0;i<group.getChildCount();i++)if(group.getChildAt(i) instanceof android.widget.ListView){list=group.getChildAt(i);break;}
                }
            }
            if(list instanceof android.widget.ListView){
                ((android.widget.ListView)list).setSelector(new RippleDrawable(ColorStateList.valueOf(p.ripple),null,shape(c,p.title,8)));
            }
            if(appCompat)tintKnownAlertForms(w,p);
            dialogEvent((appCompat?"appcompat":"native")+" styled buttons="+count);
        }catch(RuntimeException e){dialogEvent("style_failed="+e.getClass().getSimpleName());}
    }
    /** Optional shared styling for the two in-content selector editor actions. */
    public static void decorateSelectorButton(android.widget.Button button){
        if(button==null)return;
        Context c=button.getContext();Palette p=new Palette(c);
        GradientDrawable bg=shape(c,p.tile,10);bg.setStroke(dp(c,1),p.border);
        button.setBackgroundTintList(null);
        button.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(p.ripple),bg,null));
        button.setAllCaps(false);button.setTextColor(textColors(p.accent,p.disabled));
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP,14);button.setMinHeight(dp(c,48));
    }
    private static boolean styleDialogButton(View view,Palette p,int color){
        if(!(view instanceof android.widget.Button)||view.getVisibility()==View.GONE)return false;
        android.widget.Button button=(android.widget.Button)view;Context c=button.getContext();
        button.setAllCaps(false);button.setTextColor(textColors(color,p.disabled));
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP,14);
        // Do not reduce the native touch target or force a three-button dialog into one row.
        button.setMinHeight(Math.max(button.getMinHeight(),dp(c,48)));
        DialogIcons.restyle(button,textColors(color,p.disabled));
        return true;
    }
    /** Material Snackbar: style only after the existing window-insets handling and child inflation. */
    public static void decorateSnackbar(View root){
        if(root==null)return;
        try{
            TextView message=text(root,0x7f0a0281),action=text(root,0x7f0a0280);
            if(message==null||!(action instanceof android.widget.Button))return;
            Context c=root.getContext();Palette p=new Palette(c);
            GradientDrawable bg=shape(c,p.panel,12);bg.setStroke(dp(c,1),p.border);
            // Material's own background tint would otherwise override the new drawable.
            root.setBackgroundTintList(null);root.setBackground(bg);
            message.setTextColor(p.title);action.setTextColor(textColors(p.pink,p.disabled));
            action.setAllCaps(false);
            dialogEvent("snackbar styled");
        }catch(RuntimeException e){dialogEvent("snackbar_failed="+e.getClass().getSimpleName());}
    }
    private static void dialogEvent(String event){
        Log.d(TAG,"dialog "+event);
        try{Class.forName("widgetify.extension.Diagnostics").getMethod("dialogEvent",String.class).invoke(null,event);}
        catch(Exception | LinkageError ignored){}
    }
    public static void decorateLogEntry(View row){
        if(!(row instanceof FrameLayout))return;
        try{
            TextView date=text(row,0x7f0a02d3),type=text(row,0x7f0a02e3),message=text(row,0x7f0a02cb);
            View snapshot=row.findViewById(0x7f0a0197);
            FrameLayout frame=(FrameLayout)row;
            if(date==null||type==null||message==null||!(snapshot instanceof ImageView)||frame.getChildCount()!=1)return;
            View card=frame.getChildAt(0);
            if(date.getParent()!=card||type.getParent()!=card||message.getParent()!=card||snapshot.getParent()!=card)return;
            Context c=row.getContext();Palette p=new Palette(c);
            GradientDrawable bg=shape(c,p.panel,12);bg.setStroke(dp(c,1),p.border);
            card.setBackground(bg);card.setElevation(0f);
            card.setPadding(dp(c,10),dp(c,8),dp(c,10),dp(c,8));
            styleText(date,p.secondary,p.disabled,12,false);
            // Keep stock severity color. Native binding sets both the status color and message alpha.
            type.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            type.setTextSize(TypedValue.COMPLEX_UNIT_SP,13);
            styleText(message,p.title,p.disabled,16,false);
            snapshot.setBackground(shape(c,p.panelEnd,8));snapshot.setElevation(0f);
            // Do not alter the bitmap, visibility, text selection, copy or log order.
        }catch(RuntimeException e){Log.w(TAG,"Log row styling skipped: "+e.getClass().getSimpleName());}
    }
    /** Called only by the original AppCompat menu adapter, after the stock row binding. */
    public static void decorateOverflowRow(View row) {
        if(row==null)return;
        try {
            TextView title=text(row,0x7f0a02f0);
            TextView shortcut=text(row,0x7f0a0276);
            if(title==null)return;
            Palette p=new Palette(row.getContext());
            styleText(title,row.isEnabled()?p.title:p.disabled,p.disabled,15,true);
            cleanLegacyActionLabel(title);
            if(shortcut!=null)styleText(shortcut,row.isEnabled()?p.secondary:p.disabled,p.disabled,12,false);
            // Use the list selector for pressed/focused states and do not replace listeners.
            row.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        } catch(RuntimeException e){Log.w(TAG,"Overflow row styling skipped: "+e.getClass().getSimpleName());}
    }
    // Dedicated MenuPopupWindow constructor: install before the first show, even with no adapter.
    // No class-name/adapter guesses or hidden APIs. Preserve native positioning and row actions.
    public static void decorateOverflowWindow(android.widget.PopupWindow popup, Context c) {
        if(popup==null || c==null)return;
        try {
            Palette p=new Palette(c);
            Drawable original=popup.getBackground();
            Rect padding=new Rect();if(original!=null)original.getPadding(padding);
            popup.setBackgroundDrawable(new OverflowBackground(c,p,padding));
            overflowEvent("window_background_set night=" + ((c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES));
        } catch(RuntimeException e){overflowEvent("window_failed="+e.getClass().getSimpleName());}
    }
    // Dedicated MenuPopupWindow list factory, before adapter binding/measurement.
    public static void decorateOverflowList(android.widget.ListView list) {
        if(list==null)return;
        try {
            Context c=list.getContext();Palette p=new Palette(c);
            list.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            list.setSelector(new RippleDrawable(ColorStateList.valueOf(p.ripple),null,shape(c,p.title,8)));
            overflowEvent("list_styled");
        } catch(RuntimeException e){overflowEvent("list_failed="+e.getClass().getSimpleName());}
    }
    private static void overflowEvent(String event) {
        Log.d(TAG,"overflow "+event);
        // Diagnostics is an independent patch. No direct reference or mandatory dependency.
        try { Class.forName("widgetify.extension.Diagnostics").getMethod("overflowEvent",String.class).invoke(null,event); }
        catch(Exception | LinkageError ignored) {}
    }
    private static final class OverflowBackground extends GradientDrawable {
        private final Rect padding;
        OverflowBackground(Context c,Palette p,Rect oldPadding) {
            super(Orientation.TL_BR,new int[]{p.panel,p.panelEnd});
            padding=new Rect(oldPadding);
            // Preserve native insets and add a minimal inset to keep rows inside rounded corners.
            int min=dp(c,4);
            padding.set(Math.max(min,padding.left),Math.max(min,padding.top),Math.max(min,padding.right),Math.max(min,padding.bottom));
            setCornerRadius(dp(c,14));setStroke(dp(c,1),p.border);
        }
        @Override public boolean getPadding(Rect out){out.set(padding);return true;}
    }
    /** Original icon artwork drawn in a 24-unit viewbox, no dependency on shared resources. */
    private static final class OutlineIcon extends Drawable {
        final int kind; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        OutlineIcon(int kind,int color) {this.kind=kind;paint.setColor(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(1.75f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);}
        @Override public void draw(Canvas c) {
            Rect b=getBounds(); if(b.isEmpty())return;
            float s=Math.min(b.width(),b.height())/24f;
            int saved=c.save();c.translate(b.exactCenterX()-12*s,b.exactCenterY()-12*s);c.scale(s,s);
            switch(kind) {
                case 0: // browser / globe
                    c.drawCircle(12,12,9,paint);c.drawOval(new RectF(8,3,16,21),paint);line(c,3,12,21,12);break;
                case 1: // refresh
                    c.drawArc(new RectF(4,4,20,20),205,145,false,paint);c.drawArc(new RectF(4,4,20,20),25,145,false,paint);
                    poly(c,20,3,20,10,13,10);poly(c,4,21,4,14,11,14);break;
                case 2: // history
                    c.drawArc(new RectF(4,4,20,20),210,305,false,paint);poly(c,3,5,3,11,9,11);poly(c,12,7,12,12,16,14);break;
                case 3: // crop
                    poly(c,3,9,3,3,9,3);poly(c,15,3,21,3,21,9);poly(c,21,15,21,21,15,21);poly(c,9,21,3,21,3,15);
                    c.drawRoundRect(new RectF(7,7,17,17),1.5f,1.5f,paint);break;
                case 4: // sliders
                    line(c,4,6,9,6);line(c,13,6,20,6);c.drawCircle(11,6,2,paint);
                    line(c,4,12,14,12);line(c,18,12,20,12);c.drawCircle(16,12,2,paint);
                    line(c,4,18,6,18);line(c,10,18,20,18);c.drawCircle(8,18,2,paint);break;
                case 5: // share
                    c.drawCircle(18,5,3,paint);c.drawCircle(6,12,3,paint);c.drawCircle(18,19,3,paint);
                    line(c,8.6f,10.5f,15.4f,6.5f);line(c,8.6f,13.5f,15.4f,17.5f);break;
                case 6: // pause all
                    c.drawRoundRect(new RectF(5,4,10,20),1.5f,1.5f,paint);
                    c.drawRoundRect(new RectF(14,4,19,20),1.5f,1.5f,paint);break;
                case 7: // add widget
                    c.drawRoundRect(new RectF(3,3,21,21),4,4,paint);line(c,12,7,12,17);line(c,7,12,17,12);break;
                case 8: // manage widgets
                    c.drawRoundRect(new RectF(3,3,11,11),2,2,paint);c.drawRoundRect(new RectF(13,3,21,11),2,2,paint);
                    c.drawRoundRect(new RectF(3,13,11,21),2,2,paint);c.drawRoundRect(new RectF(13,13,21,21),2,2,paint);break;
                case 9: // debugging
                    poly(c,8,7,3,12,8,17);poly(c,16,7,21,12,16,17);line(c,14,5,10,19);break;
                case 10: // rate
                    poly(c,12,3,15,9,22,10,17,15,18,22,12,18,6,22,7,15,2,10,9,9,12,3);break;
                case 11: // manual
                    poly(c,12,5,8,3,3,4,3,19,8,18,12,20,16,18,21,19,21,4,16,3,12,5,12,20);break;
                case 12: // plain rounded-stroke add sign
                    line(c,12,5,12,19);line(c,5,12,19,12);break;
                default:break;
            }
            c.restoreToCount(saved);
        }
        private void line(Canvas c,float x,float y,float x2,float y2){c.drawLine(x,y,x2,y2,paint);}
        private void poly(Canvas c,float... points){Path p=new Path();p.moveTo(points[0],points[1]);for(int i=2;i<points.length;i+=2)p.lineTo(points[i],points[i+1]);c.drawPath(p,paint);}
        @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
        @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
