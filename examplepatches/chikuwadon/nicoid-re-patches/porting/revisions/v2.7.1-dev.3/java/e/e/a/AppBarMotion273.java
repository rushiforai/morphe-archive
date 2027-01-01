package e.e.a;

import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.widget.TextView;
import android.widget.ImageView;

/** The native toolbar's presenters retain ownership of layout, menus, touch,
 * keyboard and accessibility dispatch. Attach motion only to known artwork. */
public final class AppBarMotion273 {
    private AppBarMotion273(){}
    private static final String TOP="com.sauzask.nicoid.NicoidTopActivity";
    private static boolean search(View owner,int itemId){
        if(itemId==0x7f0f0118 || itemId==0x7f0f0119)return true;
        // The top activity uses menu item's literal ID 1 for the global search;
        // unrelated menus also use 1. Do not infer intent from a translated title.
        if(itemId!=1)return false;
        Context context=owner.getContext();
        for(int i=0;i<8 && context!=null;i++){
            if(TOP.equals(context.getClass().getName()))return true;
            if(!(context instanceof ContextWrapper))break;
            Context base=((ContextWrapper)context).getBaseContext();
            if(base==context)break;
            context=base;
        }
        return false;
    }
    // Called before AppCompat's native icon storage + bounds/layout logic.
    public static Drawable searchIcon(View owner,Drawable art,int itemId){
        if(art==null || !search(owner,itemId) || art instanceof Animatable || art instanceof RippleDrawable){
            if(IconMotion265.boundRole(owner)==IconMotion265.SEARCH)IconMotion265.stop(owner);
            return art;
        }
        // MenuItems may be recycled into a new View, or the previous raw art may
        // already be the compound drawable of this View. TextView's native setter
        // clears its departing drawable callback. A separate constant-state copy
        // prevents that cleanup from severing this wrapper's delegate callback.
        Drawable.Callback old=art.getCallback();
        if(old!=null && !(old instanceof IconMotion265 && ((IconMotion265)old).genericBoundTo(owner))){
            Drawable.ConstantState state=art.getConstantState();
            if(state==null)return art; // leave a noncloneable/custom owner alone
            Drawable copy=state.newDrawable(owner.getResources()).mutate();
            copy.setBounds(art.getBounds());copy.setLevel(art.getLevel());copy.setState(art.getState());
            copy.setAlpha(art.getAlpha());copy.setColorFilter(art.getColorFilter());
            copy.setLayoutDirection(art.getLayoutDirection());art=copy;
        }
        IconMotion265 animated=IconMotion265.adopt(owner,art,IconMotion265.SEARCH);
        return animated!=null?animated:art;
    }
    public static void searchClick(TextView owner){
        if(!owner.isEnabled() || IconMotion265.boundRole(owner)!=IconMotion265.SEARCH)return;
        // ActionMenuItemView installs an absolute compound drawable on the left.
        Drawable art=owner.getCompoundDrawables()[0];
        if(art instanceof IconMotion265 && ((IconMotion265)art).genericBoundTo(owner))
            IconMotion265.pulse(owner,IconMotion265.SEARCH,IconMotion265.PRESS);
    }
    public static void overflowBind(ImageView owner){
        // ActionMenuPresenter's actual native overflow is an AppCompatImageView,
        // not an ImageButton. Re-read after any native icon replacement.
        ControlChrome270.bindImage(owner,IconMotion265.OVERFLOW);
    }
    public static void overflowClick(ImageView owner){
        if(!owner.isEnabled())return;
        overflowBind(owner);
        Drawable art=owner.getDrawable();
        if(art instanceof IconMotion265 && ((IconMotion265)art).genericBoundTo(owner) &&
                IconMotion265.boundRole(owner)==IconMotion265.OVERFLOW)
            IconMotion265.pulse(owner,IconMotion265.OVERFLOW,IconMotion265.PRESS);
    }
}
