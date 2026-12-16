package androidx.compose.ui.platform;

public final class ComposeView extends android.view.ViewGroup {
    public ComposeView(android.content.Context context, android.util.AttributeSet attributes) { super(context, attributes); }
    public native void setContent(kotlin.jvm.functions.Function2 content);
    protected native void onLayout(boolean changed, int l, int t, int r, int b);
}
