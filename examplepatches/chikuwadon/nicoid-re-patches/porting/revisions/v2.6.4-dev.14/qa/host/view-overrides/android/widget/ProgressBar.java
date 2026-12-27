package android.widget;import android.view.*;import android.content.*;import android.content.res.*;import android.graphics.drawable.*;
public class ProgressBar extends View{
 public ProgressBar(Context c){super(c);}private Drawable indeterminateDrawable;private boolean indeterminate=true;
 public void setIndeterminate(boolean b){indeterminate=b;if(!b&&indeterminateDrawable instanceof Animatable)((Animatable)indeterminateDrawable).stop();}
 public boolean isIndeterminate(){return indeterminate;}
 public Drawable getIndeterminateDrawable(){return indeterminateDrawable;}
 public void setIndeterminateDrawable(Drawable d){if(indeterminateDrawable!=null){if(indeterminateDrawable instanceof Animatable)((Animatable)indeterminateDrawable).stop();indeterminateDrawable.setCallback(null);}indeterminateDrawable=d;if(d!=null)d.setCallback(this);}
 public boolean failTint;public void setIndeterminateTintList(ColorStateList tint){if(failTint)throw new IllegalStateException("fixture tint");}
}
