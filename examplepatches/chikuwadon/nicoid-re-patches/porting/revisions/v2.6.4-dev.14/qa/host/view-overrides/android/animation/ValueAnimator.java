package android.animation;import java.util.*;
public class ValueAnimator extends Animator {
 public static final int INFINITE=-1;
 public static int creates,starts,cancels;
 public static List<ValueAnimator> active=new ArrayList<>();
 public interface AnimatorUpdateListener{void onAnimationUpdate(ValueAnimator a);}
 public static ValueAnimator ofFloat(float... v){return new ValueAnimator();}
 private AnimatorUpdateListener listener;private boolean running;private float fraction;public long duration;
 public ValueAnimator(){creates++;}
 public ValueAnimator setDuration(long d){duration=d;return this;}
 public void setRepeatCount(int n){} public void setInterpolator(TimeInterpolator t){}
 public void addUpdateListener(AnimatorUpdateListener l){if(listener!=null)throw new AssertionError("duplicate listener");listener=l;}
 public void removeAllUpdateListeners(){listener=null;}
 public boolean isStarted(){return running;}public boolean isRunning(){return running;}public float getAnimatedFraction(){return fraction;}
 public void start(){if(!running){starts++;running=true;active.add(this);}tick(0);}
 public void cancel(){if(running){running=false;cancels++;active.remove(this);}}
 public void tick(float f){if(running){fraction=f;if(listener!=null)listener.onAnimationUpdate(this);}}
}
