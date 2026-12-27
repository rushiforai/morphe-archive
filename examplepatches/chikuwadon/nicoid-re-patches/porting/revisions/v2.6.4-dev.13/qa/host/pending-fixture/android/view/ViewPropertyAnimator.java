package android.view;
import android.animation.*;
public class ViewPropertyAnimator {
 public View target; public long duration;public boolean started,cancelled;public float endAlpha=1;
 public Animator.AnimatorListener listener;public Runnable endAction,startAction; public TimeInterpolator interpolation;public Runnable lastEnd;
 public ViewPropertyAnimator(View t){target=t;}
 public ViewPropertyAnimator alpha(float a){endAlpha=a;return this;}
 public ViewPropertyAnimator setDuration(long ms){duration=ms;return this;}
 public ViewPropertyAnimator setStartDelay(long ms){return this;}
 public ViewPropertyAnimator setInterpolator(TimeInterpolator i){interpolation=i;return this;}
 public ViewPropertyAnimator withEndAction(Runnable r){endAction=r;lastEnd=r;return this;}
 public ViewPropertyAnimator withStartAction(Runnable r){startAction=r;return this;}
 public ViewPropertyAnimator setListener(Animator.AnimatorListener l){listener=l;return this;}
 public void start(){started=true;cancelled=false;if(listener!=null)listener.onAnimationStart(null);if(startAction!=null)startAction.run();}
 public void finish(){if(!started)return;started=false;target.alpha=endAlpha;if(listener!=null)listener.onAnimationEnd(null);Runnable r=endAction;endAction=null;if(r!=null)r.run();}
 public void cancel(){if(!started)return;started=false;cancelled=true;endAction=null;if(listener!=null){listener.onAnimationCancel(null);listener.onAnimationEnd(null);}}
}
