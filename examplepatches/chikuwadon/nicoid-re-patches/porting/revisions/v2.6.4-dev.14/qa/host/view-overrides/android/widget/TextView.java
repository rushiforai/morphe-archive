package android.widget;
import android.content.Context;import android.view.*;import android.text.TextUtils;
public class TextView extends View{
 public CharSequence text; public int textColor,maxLines,gravity;public float fontSize;
 public TextView(Context c){super(c);}
 public java.util.List<android.text.TextWatcher> watchers=new java.util.ArrayList<>();
 public android.graphics.drawable.Drawable[] compound=new android.graphics.drawable.Drawable[4];
 public void setText(CharSequence s){ CharSequence prev=text;for(var l:java.util.List.copyOf(watchers))l.beforeTextChanged(prev==null?"":prev,0,prev==null?0:prev.length(),s==null?0:s.length());text=s;for(var l:java.util.List.copyOf(watchers))l.onTextChanged(s,0,prev==null?0:prev.length(),s==null?0:s.length());}
 public void addTextChangedListener(android.text.TextWatcher w){watchers.add(w);}public void removeTextChangedListener(android.text.TextWatcher w){watchers.remove(w);}
 public android.graphics.drawable.Drawable[] getCompoundDrawablesRelative(){return getCompoundDrawables();}
 public void setCompoundDrawablesRelative(android.graphics.drawable.Drawable a,android.graphics.drawable.Drawable b,android.graphics.drawable.Drawable c,android.graphics.drawable.Drawable d){setCompoundDrawables(a,b,c,d);}
 public android.graphics.drawable.Drawable[] getCompoundDrawables(){return compound.clone();}
 public void setCompoundDrawables(android.graphics.drawable.Drawable l,android.graphics.drawable.Drawable top,android.graphics.drawable.Drawable r,android.graphics.drawable.Drawable b){for(var d:compound)if(d!=null)d.setCallback(null);compound=new android.graphics.drawable.Drawable[]{l,top,r,b};for(var d:compound)if(d!=null)d.setCallback(this);}
 
 public CharSequence getText(){return text;}
 public void setTextSize(float n){fontSize=n;}
 public void setTextColor(int n){textColor=n;}
 public void setGravity(int n){gravity=n;}
 public void setMaxLines(int n){maxLines=n;}
 public void setEllipsize(TextUtils.TruncateAt t){}
}
