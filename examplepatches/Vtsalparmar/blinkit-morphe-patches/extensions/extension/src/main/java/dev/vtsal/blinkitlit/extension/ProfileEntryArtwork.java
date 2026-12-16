package dev.vtsal.blinkitlit.extension;

import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.view.View;

/** Local profile-entry artwork only; no launcher or remote image changes. */
final class ProfileEntryArtwork {
    private ProfileEntryArtwork(){}
    static int resource(Context context,boolean arrow){
        String name="community_profile_"+(arrow?"chevron":"m_outline")+(SettingsStyle.dark(context)?"_dark":"_light");
        return context.getResources().getIdentifier(name,"drawable",context.getPackageName());
    }
    static void addLegacyIcon(LinearLayout row){
        Context c=row.getContext();int resource=resource(c,false);
        if(resource==0)return;
        ImageView image=new ImageView(c);
        image.setImageResource(resource);image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(SettingsStyle.dp(c,24),SettingsStyle.dp(c,24));
        lp.rightMargin=SettingsStyle.dp(c,12);row.addView(image,0,lp);
    }
}
