package android.webkit;

public class WebView {
    private final WebSettings settings;
    public WebView() { this(new WebSettings()); }
    public WebView(WebSettings settings) { this.settings = settings; }
    public WebSettings getSettings() { return settings; }
}
