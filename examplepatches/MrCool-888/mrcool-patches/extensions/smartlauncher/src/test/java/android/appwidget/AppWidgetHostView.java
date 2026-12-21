package android.appwidget;
import android.view.View;
public class AppWidgetHostView extends View {
    public int id;
    public AppWidgetProviderInfo info;
    public int getAppWidgetId() { return id; }
    public AppWidgetProviderInfo getAppWidgetInfo() { return info; }
}
