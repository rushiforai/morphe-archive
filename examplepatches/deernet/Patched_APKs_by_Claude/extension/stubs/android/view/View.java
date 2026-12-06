package android.view;
public class View {
  public interface OnKeyListener { boolean onKey(View v, int keyCode, KeyEvent event); }
  public void setOnKeyListener(OnKeyListener l){throw new RuntimeException();}
  public boolean performClick(){throw new RuntimeException();}
  public boolean dispatchTouchEvent(MotionEvent e){throw new RuntimeException();}
  public final <T extends View> T findViewById(int id){throw new RuntimeException();}
  public static final int VISIBLE = 0; public static final int NO_ID = -1;
  public int getVisibility(){throw new RuntimeException();} public boolean isFocusable(){throw new RuntimeException();}
  public boolean isEnabled(){throw new RuntimeException();} public boolean isClickable(){throw new RuntimeException();}
  public boolean isLongClickable(){throw new RuntimeException();} public void setFocusable(boolean f){throw new RuntimeException();}
  public final int getWidth(){throw new RuntimeException();} public final int getHeight(){throw new RuntimeException();}
  public int getId(){throw new RuntimeException();} public final ViewParent getParent(){throw new RuntimeException();}
  public View findFocus(){throw new RuntimeException();} public final boolean requestFocus(){throw new RuntimeException();}
  public boolean isAttachedToWindow(){throw new RuntimeException();} public boolean isShown(){throw new RuntimeException();}
  public void getLocationInWindow(int[] o){throw new RuntimeException();} public ViewOverlay getOverlay(){throw new RuntimeException();}
  public float getAlpha(){throw new RuntimeException();} public void clearFocus(){throw new RuntimeException();} public boolean hasFocus(){throw new RuntimeException();}
public ViewTreeObserver getViewTreeObserver(){throw new RuntimeException();} public View getRootView(){throw new RuntimeException();} public final android.content.Context getContext(){throw new RuntimeException();}
  public boolean removeCallbacks(Runnable r){throw new RuntimeException();} public boolean postDelayed(Runnable r,long d){throw new RuntimeException();}
}



