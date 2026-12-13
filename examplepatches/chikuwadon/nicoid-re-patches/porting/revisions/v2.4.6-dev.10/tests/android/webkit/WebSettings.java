package android.webkit;

public class WebSettings {
    public static final int MIXED_CONTENT_NEVER_ALLOW = 1;
    public boolean allowFileAccess = true;
    public boolean allowContentAccess = true;
    public boolean allowFileAccessFromFileUrls = true;
    public boolean allowUniversalAccessFromFileUrls = true;
    public int mixedContentMode = -1;
    public boolean safeBrowsingEnabled;
    public int fileAccessFromFileUrlsCalls;
    public int universalAccessFromFileUrlsCalls;
    public int mixedContentModeCalls;
    public int safeBrowsingCalls;

    public void setAllowFileAccess(boolean enabled) { allowFileAccess = enabled; }
    public void setAllowContentAccess(boolean enabled) { allowContentAccess = enabled; }
    public void setAllowFileAccessFromFileURLs(boolean enabled) {
        allowFileAccessFromFileUrls = enabled;
        fileAccessFromFileUrlsCalls++;
    }
    public void setAllowUniversalAccessFromFileURLs(boolean enabled) {
        allowUniversalAccessFromFileUrls = enabled;
        universalAccessFromFileUrlsCalls++;
    }
    public void setMixedContentMode(int mode) {
        mixedContentMode = mode;
        mixedContentModeCalls++;
    }
    public void setSafeBrowsingEnabled(boolean enabled) {
        safeBrowsingEnabled = enabled;
        safeBrowsingCalls++;
    }
}
