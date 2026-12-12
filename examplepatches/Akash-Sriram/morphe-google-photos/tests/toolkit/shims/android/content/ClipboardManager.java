package android.content;

public class ClipboardManager {
    public volatile ClipData primaryClip;

    public void setPrimaryClip(ClipData clip) {
        this.primaryClip = clip;
    }

    public ClipData getPrimaryClip() {
        return primaryClip;
    }
}
