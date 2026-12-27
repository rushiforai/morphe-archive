package android.widget;
import android.content.Context;import android.view.View;import android.text.TextUtils;
public class TextView extends View{
    public String text;public int color,gravity,maxLines;public float textSize;
    public TextView(Context c){super(c);}
    public void setText(CharSequence s){text=String.valueOf(s);}
    public void setTextColor(int c){color=c;}public void setTextSize(float f){textSize=f;}
    public void setGravity(int x){gravity=x;}public void setMaxLines(int n){maxLines=n;}
    public void setEllipsize(TextUtils.TruncateAt e){}
}
