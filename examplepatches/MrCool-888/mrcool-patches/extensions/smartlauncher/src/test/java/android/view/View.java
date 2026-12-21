package android.view;

import android.content.Context;
import android.content.res.Resources;
import java.util.ArrayDeque;

public class View implements ViewParent {
    private final Context context = new Context();
    private final Resources resources = new Resources();
    private final ArrayDeque<Runnable> posted = new ArrayDeque<>();
    public int width, height;
    public boolean attached = true;
    public ViewParent parent;

    public boolean post(Runnable task) { return posted.add(task); }
    public void runPosted() { while (!posted.isEmpty()) posted.remove().run(); }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isAttachedToWindow() { return attached; }
    public Context getContext() { return context; }
    public Resources getResources() { return resources; }
    public ViewParent getParent() { return parent; }
}
