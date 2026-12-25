package android.view;
import android.graphics.drawable.Drawable;
public abstract class Window {
    public abstract View getDecorView();
    public abstract void addFlags(int flags);
    public abstract void clearFlags(int flags);
    public abstract void setStatusBarColor(int color);
    public abstract void setNavigationBarColor(int color);
    public abstract void setBackgroundDrawable(Drawable drawable);
    public abstract void setGravity(int gravity);
    public abstract void setLayout(int width, int height);
    public WindowInsetsController getInsetsController() { throw new RuntimeException(); }
}
