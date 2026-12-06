package android.view;
public class KeyEvent { public static final int ACTION_DOWN = 0; public static final int ACTION_UP = 1; public static final int KEYCODE_BACK = 4;
  public static final int KEYCODE_DPAD_UP = 19; public static final int KEYCODE_DPAD_DOWN = 20; public static final int KEYCODE_DPAD_LEFT = 21; public static final int KEYCODE_DPAD_RIGHT = 22;
  public static final int KEYCODE_DPAD_CENTER = 23; public static final int KEYCODE_ENTER = 66; public static final int KEYCODE_NUMPAD_ENTER = 160;
  public final int getAction(){throw new RuntimeException();} public final int getKeyCode(){throw new RuntimeException();} public final int getRepeatCount(){throw new RuntimeException();} }
