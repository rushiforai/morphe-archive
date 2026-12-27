package android.provider;

import android.net.Uri;

public final class DocumentsContract {
    public static String getTreeDocumentId(Uri treeUri) {
        if (treeUri == null) return "";
        String s = treeUri.toString();
        int idx = s.indexOf("/tree/");
        return idx >= 0 ? s.substring(idx + 6) : s;
    }
}
