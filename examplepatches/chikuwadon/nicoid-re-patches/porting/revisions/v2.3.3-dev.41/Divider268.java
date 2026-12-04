package e.e.a;
import android.content.Context;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
/** Keep existing divider color, height and traversal, avoid duplicate work. */
public final class Divider268 {
    private Divider268(){}
    public static int color(Context c){return 0;} // retained original
    public static void tree(View v){
        if(v==null||UiTheme191.media(v))return;
        Context c=v.getContext();
        int desired=0; boolean resolved=false;
        if("nicoid-list-divider".equals(v.getTag())){
            desired=color(c);resolved=true;
            Drawable bg=v.getBackground();
            if(!(bg instanceof ColorDrawable)||((ColorDrawable)bg).getColor()!=desired)v.setBackgroundColor(desired);
        }
        if(v instanceof ListView){
            ListView list=(ListView)v;Drawable divider=list.getDivider();
            if(divider!=null){
                if(!resolved)desired=color(c);
                if(!(divider instanceof ColorDrawable)||((ColorDrawable)divider).getColor()!=desired){
                    int height=list.getDividerHeight();
                    list.setDivider(new ColorDrawable(desired));
                    if(list.getDividerHeight()!=height)list.setDividerHeight(height);
                }
            }
        }
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;
            for(int n=0;n<g.getChildCount();n++)tree(g.getChildAt(n));
        }
    }
}
