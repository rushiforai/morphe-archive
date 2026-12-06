package android.view;
public abstract class Window {
  public abstract View getDecorView();
  public final Callback getCallback(){throw new RuntimeException();}
  public void setCallback(Callback c){throw new RuntimeException();}
  public interface Callback { boolean dispatchKeyEvent(KeyEvent event); }
}
