package e.e.a;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.View;

/** State layers for the new UI: existing day/night pressure tone, not the action accent.
 * The Glass backdrop, icon tint, selected check and primary action color remain independent. */
final class NeutralHighlight265 {
    private NeutralHighlight265(){}
    static int color(Context c,int alpha){return PressFeedback.neutral(c)|(alpha<<24);}
    static int selected(Context c,boolean glass){
        int tone=PressFeedback.neutral(c);
        return glass?UiDialogs.glassTabSelection36(c,tone):PlaylistVisualD2.mix(PlaylistVisualD2.surface(c),tone,12);
    }
    static void secondary(View v){
        Drawable bg=v.getBackground();
        // The common secondary action already owns the rounded 22dp mask and text state list.
        if(bg instanceof RippleDrawable)((RippleDrawable)bg).setColor(ColorStateList.valueOf(color(v.getContext(),0x33)));
    }
    static Drawable action(Context c,int fill,int radius){
        if(Build.VERSION.SDK_INT<21)return new ColorDrawable(fill);
        // Opt in only for the newly created queue rows/handles. All other Morph users keep
        // their original constructor, geometry, focus rules and motion.
        return new MorphCommand264(c,fill,radius,true);
    }
    static void player(View view,int radius){player(view,radius,IconMotion265.boundRole(view));}
    static void player(View view,int radius,int role){
        Context c=view.getContext();
        // The menu's real state owner sets Button.selected for ON toggles. The idle/persistent
        // state layer uses that flag; temporary pressed/focused ripples stay independently masked.
        StateListDrawable faces=new StateListDrawable();
        faces.addState(new int[]{-android.R.attr.state_enabled},PlaylistVisualD2.shape(c,Color.TRANSPARENT,radius));
        if(role!=IconMotion265.AMBIENT&&role!=IconMotion265.COMMENTS&&role!=IconMotion265.LOOP)
            faces.addState(new int[]{android.R.attr.state_selected},PlaylistVisualD2.shape(c,color(c,0x30),radius));
        faces.addState(new int[]{},PlaylistVisualD2.shape(c,Color.TRANSPARENT,radius));
        boolean relative=view.isPaddingRelative();
        int start=relative?view.getPaddingStart():view.getPaddingLeft(),top=view.getPaddingTop();
        int end=relative?view.getPaddingEnd():view.getPaddingRight(),bottom=view.getPaddingBottom();
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(color(c,0x30)),faces,PlaylistVisualD2.shape(c,Color.WHITE,radius)));
        // Some platform/theme drawables replace padding during setBackground. Keep original
        // spacing (including relative RTL insets) even on those platform versions.
        if(relative){
            if(!view.isPaddingRelative()||view.getPaddingStart()!=start||view.getPaddingTop()!=top||view.getPaddingEnd()!=end||view.getPaddingBottom()!=bottom)
                view.setPaddingRelative(start,top,end,bottom);
        }else if(view.isPaddingRelative()||view.getPaddingLeft()!=start||view.getPaddingTop()!=top||view.getPaddingRight()!=end||view.getPaddingBottom()!=bottom){
            view.setPadding(start,top,end,bottom);
        }
        // Persistent state belongs behind the icon/text. Keep exactly one masked state drawable.
        if(Build.VERSION.SDK_INT>=23)view.setForeground(null);
    }
}
