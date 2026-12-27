package android.widget;
import android.content.Context;import android.view.*;import android.text.TextUtils;
public class TextView extends View{
 public CharSequence text; public int textColor,maxLines,gravity;public float fontSize;
 public TextView(Context c){super(c);}
 public void setText(CharSequence s){text=s;}
 public CharSequence getText(){return text;}
 public void setTextSize(float n){fontSize=n;}
 public void setTextColor(int n){textColor=n;}
 public void setGravity(int n){gravity=n;}
 public void setMaxLines(int n){maxLines=n;}
 public void setEllipsize(TextUtils.TruncateAt t){}
}
