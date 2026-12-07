package android.provider;

import android.net.Uri;

public final class DocumentsContract {
    public static final class Document {
        public static final String COLUMN_DOCUMENT_ID = "document_id";
        public static final String COLUMN_MIME_TYPE = "mime_type";
        public static final String COLUMN_DISPLAY_NAME = "_display_name";
        public static final String COLUMN_LAST_MODIFIED = "last_modified";
        public static final String COLUMN_SIZE = "_size";
        public static final String MIME_TYPE_DIR = "vnd.android.document/directory";
    }

    public static String getTreeDocumentId(Uri documentUri) {
        String path = documentUri.getPath();
        if (path == null) throw new IllegalArgumentException("Invalid tree URI: " + documentUri);
        int idx = path.indexOf("/tree/");
        if (idx < 0) throw new IllegalArgumentException("Not a tree URI: " + documentUri);
        String rem = path.substring(idx + "/tree/".length());
        int docIdx = rem.indexOf("/document/");
        return docIdx >= 0 ? rem.substring(0, docIdx) : rem;
    }

    public static Uri buildChildDocumentsUriUsingTree(Uri treeUri, String parentDocumentId) {
        String treeId = getTreeDocumentId(treeUri);
        return Uri.parse("content://" + treeUri.getAuthority()
                + "/tree/" + Uri.encode(treeId)
                + "/document/" + Uri.encode(parentDocumentId)
                + "/children");
    }

    public static Uri buildDocumentUriUsingTree(Uri treeUri, String documentId) {
        String treeId = getTreeDocumentId(treeUri);
        return Uri.parse("content://" + treeUri.getAuthority()
                + "/tree/" + Uri.encode(treeId)
                + "/document/" + Uri.encode(documentId));
    }
}
