package android.content;

public class ClipDescription {
    private final CharSequence label;
    private final String[] mimeTypes;

    public ClipDescription(CharSequence label, String[] mimeTypes) {
        this.label = label;
        this.mimeTypes = mimeTypes != null ? mimeTypes : new String[0];
    }

    public CharSequence getLabel() { return label; }
    public int getMimeTypeCount() { return mimeTypes.length; }
    public String getMimeType(int index) { return mimeTypes[index]; }
}
