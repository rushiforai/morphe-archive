package android.animation; public class Animator {
 public interface AnimatorListener{void onAnimationStart(Animator a);void onAnimationEnd(Animator a);void onAnimationCancel(Animator a);void onAnimationRepeat(Animator a);}
 public void cancel(){}
}
