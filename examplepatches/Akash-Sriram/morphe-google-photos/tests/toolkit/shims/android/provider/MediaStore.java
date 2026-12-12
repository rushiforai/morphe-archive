package android.provider;

import android.net.Uri;

public final class MediaStore {
    public interface MediaColumns {
        String DISPLAY_NAME = "_display_name";
        String MIME_TYPE = "mime_type";
        String RELATIVE_PATH = "relative_path";
        String IS_PENDING = "is_pending";
        String DATE_TAKEN = "datetaken";
        String DATE_ADDED = "date_added";
        String DATE_MODIFIED = "date_modified";
    }
    public static final class Images {
        public static final class Media {
            public static final Uri EXTERNAL_CONTENT_URI = Uri.parse("content://media/external/images/media");
        }
    }
    public static final class Files {
        public interface FileColumns {
            int MEDIA_TYPE_IMAGE = 1;
            int MEDIA_TYPE_VIDEO = 3;
        }
    }
    public static final class Video {
        public static final class Media {
            public static final Uri EXTERNAL_CONTENT_URI = Uri.parse("content://media/external/video/media");
        }
    }
}
