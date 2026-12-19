package app.template.extension;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/** Style only named chrome of already shown, previously verified native dialogs. */
final class NativeDialogChrome88 {
    private NativeDialogChrome88(){}
    static void style(Dialog dialog,int ink,int muted,int accent){
        try{
            View decor=dialog.getWindow().getDecorView();
            int titleId=decor.getResources().getIdentifier("alertTitle","id",decor.getContext().getPackageName());
            View title=titleId==0?null:decor.findViewById(titleId);
            if(title instanceof TextView){TextView text=(TextView)title;text.setTextColor(ink);text.setTypeface(text.getTypeface(),Typeface.BOLD);}
            View message=decor.findViewById(android.R.id.message);
            if(message instanceof TextView)((TextView)message).setTextColor(muted);
            for(int id:new int[]{android.R.id.button1,android.R.id.button2,android.R.id.button3}){
                View view=decor.findViewById(id);
                if(view instanceof Button){
                    Button button=(Button)view;button.setAllCaps(false);
                    button.setTextColor(new ColorStateList(new int[][]{{-android.R.attr.state_enabled},{}},new int[]{muted,accent}));
                }
            }
        }catch(Throwable e){CrashLog.note("Stage88 native dialog chrome "+e.getClass().getSimpleName());}
    }
}
