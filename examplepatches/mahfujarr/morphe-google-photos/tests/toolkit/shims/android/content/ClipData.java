package android.content;

import android.net.Uri;
import java.util.ArrayList;
import java.util.List;

public class ClipData {
    public static class Item {
        private final CharSequence text;
        private final String htmlText;
        private final Intent intent;
        private final Uri uri;

        public Item(CharSequence text) { this(text, null, null, null); }
        public Item(Uri uri) { this(null, null, null, uri); }
        public Item(CharSequence text, Intent intent, Uri uri) { this(text, null, intent, uri); }
        public Item(CharSequence text, String htmlText, Intent intent, Uri uri) {
            this.text = text;
            this.htmlText = htmlText;
            this.intent = intent;
            this.uri = uri;
        }

        public CharSequence getText() { return text; }
        public String getHtmlText() { return htmlText; }
        public Intent getIntent() { return intent; }
        public Uri getUri() { return uri; }
    }

    private final ClipDescription description;
    private final List<Item> items = new ArrayList<>();

    public ClipData(CharSequence label, String[] mimeTypes, Item item) {
        this.description = new ClipDescription(label, mimeTypes);
        if (item != null) items.add(item);
    }

    public static ClipData newPlainText(CharSequence label, CharSequence text) {
        return new ClipData(label, new String[]{"text/plain"}, new Item(text));
    }

    public ClipDescription getDescription() { return description; }
    public int getItemCount() { return items.size(); }
    public Item getItemAt(int index) { return items.get(index); }
    public void addItem(Item item) { if (item != null) items.add(item); }
}
