package widgetify.extension;

import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RemoteViews;

/** Only allowlisted native RemoteViews actions on the verified full widget layouts. */
final class AppearanceRenderer {
    static final int STOCK_SUBTITLE=0x7f0a031f;
    static final int WRAPPER=android.R.id.custom, SUBTITLE=android.R.id.text2, BORDER=android.R.id.empty;
    private AppearanceRenderer(){}
    static int gravity(int alignment){return Gravity.CENTER_VERTICAL|(alignment==AppearanceOptions.LEFT?Gravity.START:alignment==AppearanceOptions.CENTER?Gravity.CENTER_HORIZONTAL:Gravity.END);}
    static void apply(RemoteViews rv,AppearanceOptions o,String nativeText,int borderResource){
        // Explicit reset on every full publication: the launcher may reapply the same layout.
        rv.setViewVisibility(SUBTITLE,View.GONE);rv.setViewVisibility(BORDER,View.GONE);rv.setBoolean(WRAPPER,"setClipToOutline",false);
        if(!o.enabled)return;
        if(o.radius>=0){rv.setViewOutlinePreferredRadius(WRAPPER,o.radius,TypedValue.COMPLEX_UNIT_DIP);rv.setBoolean(WRAPPER,"setClipToOutline",true);}
        if(o.border&&borderResource!=0){rv.setInt(BORDER,"setBackgroundResource",borderResource);rv.setViewVisibility(BORDER,View.VISIBLE);}
        String text=o.subtitle(nativeText);
        if(text!=null){
            rv.setTextViewText(SUBTITLE,text);rv.setTextViewTextSize(SUBTITLE,TypedValue.COMPLEX_UNIT_SP,o.size);
            rv.setViewLayoutWidth(SUBTITLE,o.alignment==AppearanceOptions.RIGHT?ViewGroup.LayoutParams.WRAP_CONTENT:ViewGroup.LayoutParams.MATCH_PARENT,TypedValue.COMPLEX_UNIT_PX);
            rv.setInt(SUBTITLE,"setGravity",gravity(o.alignment));rv.setInt(SUBTITLE,"setBackgroundColor",o.backgroundColor());
            rv.setViewVisibility(SUBTITLE,View.VISIBLE);
        }
        rv.setViewVisibility(STOCK_SUBTITLE,View.GONE);
    }
}
