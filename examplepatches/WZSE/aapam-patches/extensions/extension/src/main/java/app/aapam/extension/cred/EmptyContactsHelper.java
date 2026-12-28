package app.aapam.extension.cred;

import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.RemoteException;
import android.util.Log;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Intercepts Android ContentResolver / ContentProviderClient queries targeting
 * ContactsContract URIs and returns spoofed contacts configured via patch option
 * (or an empty cursor if no contacts are configured).
 */
public final class EmptyContactsHelper {
    private static final String TAG = "CRED_FAKE_CONTACTS";
    private static final long FIXED_TIMESTAMP = 1700000000000L;

    private static final String[] DEFAULT_PROJECTION = new String[]{
        "_id",
        "contact_id",
        "display_name",
        "has_phone_number",
        "data1",
        "data2",
        "data4",
        "lookup",
        "mimetype",
    };

    private static volatile List<FakeContact> cachedContacts;

    private EmptyContactsHelper() {
    }

    /**
     * Replaced at patch time with a constant newline-delimited "Name:Phone" string
     * from the patch's {@code stringsOption}.
     */
    public static String getConfiguredContacts() {
        return "";
    }

    private static List<FakeContact> getContacts() {
        List<FakeContact> local = cachedContacts;
        if (local != null) {
            return local;
        }
        synchronized (EmptyContactsHelper.class) {
            local = cachedContacts;
            if (local != null) {
                return local;
            }
            String raw = getConfiguredContacts();
            if (raw == null || raw.isEmpty()) {
                local = Collections.emptyList();
            } else {
                List<FakeContact> parsed = new ArrayList<>();
                String[] lines = raw.split("\\r?\\n");
                long nextId = 1L;
                for (String line : lines) {
                    if (line == null) {
                        continue;
                    }
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    int sep = trimmed.lastIndexOf(':');
                    String name;
                    String phone;
                    if (sep > 0 && sep < trimmed.length() - 1) {
                        name = trimmed.substring(0, sep).trim();
                        phone = trimmed.substring(sep + 1).trim();
                    } else {
                        name = trimmed;
                        phone = "";
                    }
                    if (name.isEmpty() && phone.isEmpty()) {
                        continue;
                    }
                    String digits = stripNonDigits(phone);
                    String e164 = digits.length() == 10 ? "+91" + digits : (phone.startsWith("+") ? phone : digits);
                    parsed.add(new FakeContact(nextId, name, phone, digits, e164, "fake-" + nextId));
                    nextId++;
                }
                local = Collections.unmodifiableList(parsed);
            }
            cachedContacts = local;
            return local;
        }
    }

    private static String stripNonDigits(String s) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static boolean isContactsUri(Uri uri) {
        if (uri == null) {
            return false;
        }
        String authority = uri.getAuthority();
        if (authority == null) {
            return false;
        }
        int at = authority.indexOf('@');
        if (at >= 0) {
            authority = authority.substring(at + 1);
        }
        return "com.android.contacts".equals(authority) || "contacts".equals(authority);
    }

    private static Cursor fakeContactsCursor(Uri uri, String[] projection) {
        String[] cols = (projection != null && projection.length > 0) ? projection : DEFAULT_PROJECTION;
        MatrixCursor cursor = new MatrixCursor(cols);

        List<FakeContact> contacts = getContacts();
        if (contacts.isEmpty()) {
            return cursor;
        }

        String path = uri.getPath();
        String lowerPath = path != null ? path.toLowerCase() : "";

        // Handle email-only queries with empty cursor (no fake emails unless needed).
        if (lowerPath.contains("emails")) {
            return cursor;
        }

        // Handle COUNT(*) queries.
        if (cols.length == 1 && ("_count".equalsIgnoreCase(cols[0]) || "count(*)".equalsIgnoreCase(cols[0]))) {
            cursor.addRow(new Object[]{contacts.size()});
            return cursor;
        }

        // For PhoneLookup URIs, only return contacts matching the queried phone digits.
        String filterDigits = null;
        if (lowerPath.contains("phone_lookup")) {
            String last = uri.getLastPathSegment();
            String d = stripNonDigits(last);
            if (!d.isEmpty()) {
                filterDigits = d;
            }
        }

        boolean isPhoneRow = lowerPath.contains("phone") || lowerPath.contains("data");
        String defaultMime = isPhoneRow ? "vnd.android.cursor.item/phone_v2" : "vnd.android.cursor.item/name";

        int added = 0;
        for (FakeContact c : contacts) {
            if (filterDigits != null) {
                boolean match = !c.digits.isEmpty()
                    && (c.digits.endsWith(filterDigits) || filterDigits.endsWith(c.digits));
                if (!match) {
                    continue;
                }
            }
            Object[] row = new Object[cols.length];
            for (int i = 0; i < cols.length; i++) {
                row[i] = columnValue(cols[i], c, defaultMime);
            }
            cursor.addRow(row);
            added++;
        }

        Log.d(TAG, "Returned " + added + " spoofed contact row(s) for URI: " + uri);
        return cursor;
    }

    private static Object columnValue(String col, FakeContact c, String defaultMime) {
        if (col == null) {
            return null;
        }
        switch (col) {
            case "_id":
            case "contact_id":
            case "raw_contact_id":
            case "name_raw_contact_id":
                return c.id;
            case "display_name":
            case "display_name_primary":
            case "display_name_alt":
            case "sort_key":
            case "sort_key_alt":
            case "phonebook_label":
            case "phonebook_label_alt":
                return c.name;
            case "display_name_source":
                return 40; // DisplayNameSources.STRUCTURED_NAME
            case "has_phone_number":
                return c.phone.isEmpty() ? 0 : 1;
            case "data1":
            case "number":
                return c.phone;
            case "data2":
            case "type":
                return 2; // CommonDataKinds.Phone.TYPE_MOBILE
            case "data4":
            case "normalized_number":
                return c.e164;
            case "lookup":
                return c.lookup;
            case "mimetype":
                return defaultMime;
            case "account_name":
                return "phone";
            case "account_type":
                return "com.android.localphone";
            case "contact_last_updated_timestamp":
                return FIXED_TIMESTAMP;
            case "starred":
            case "times_contacted":
            case "send_to_voicemail":
            case "is_primary":
            case "is_super_primary":
                return 0;
            case "in_visible_group":
                return 1;
            case "last_time_contacted":
                return 0L;
            case "data3":
            case "label":
            case "photo_uri":
            case "photo_thumb_uri":
            case "custom_ringtone":
            default:
                return null;
        }
    }

    public static Cursor query(
        ContentResolver resolver,
        Uri uri,
        String[] projection,
        String selection,
        String[] selectionArgs,
        String sortOrder
    ) {
        if (isContactsUri(uri)) {
            return fakeContactsCursor(uri, projection);
        }
        return resolver.query(uri, projection, selection, selectionArgs, sortOrder);
    }

    public static Cursor query(
        ContentResolver resolver,
        Uri uri,
        String[] projection,
        String selection,
        String[] selectionArgs,
        String sortOrder,
        CancellationSignal cancellationSignal
    ) {
        if (isContactsUri(uri)) {
            return fakeContactsCursor(uri, projection);
        }
        return resolver.query(uri, projection, selection, selectionArgs, sortOrder, cancellationSignal);
    }

    public static Cursor query(
        ContentResolver resolver,
        Uri uri,
        String[] projection,
        Bundle queryArgs,
        CancellationSignal cancellationSignal
    ) {
        if (isContactsUri(uri)) {
            return fakeContactsCursor(uri, projection);
        }
        return resolver.query(uri, projection, queryArgs, cancellationSignal);
    }

    public static Cursor query(
        ContentProviderClient client,
        Uri uri,
        String[] projection,
        String selection,
        String[] selectionArgs,
        String sortOrder
    ) throws RemoteException {
        if (isContactsUri(uri)) {
            return fakeContactsCursor(uri, projection);
        }
        return client.query(uri, projection, selection, selectionArgs, sortOrder);
    }

    public static Cursor query(
        ContentProviderClient client,
        Uri uri,
        String[] projection,
        String selection,
        String[] selectionArgs,
        String sortOrder,
        CancellationSignal cancellationSignal
    ) throws RemoteException {
        if (isContactsUri(uri)) {
            return fakeContactsCursor(uri, projection);
        }
        return client.query(uri, projection, selection, selectionArgs, sortOrder, cancellationSignal);
    }

    public static Cursor query(
        ContentProviderClient client,
        Uri uri,
        String[] projection,
        Bundle queryArgs,
        CancellationSignal cancellationSignal
    ) throws RemoteException {
        if (isContactsUri(uri)) {
            return fakeContactsCursor(uri, projection);
        }
        return client.query(uri, projection, queryArgs, cancellationSignal);
    }

    private static final class FakeContact {
        final long id;
        final String name;
        final String phone;
        final String digits;
        final String e164;
        final String lookup;

        FakeContact(long id, String name, String phone, String digits, String e164, String lookup) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.digits = digits;
            this.e164 = e164;
            this.lookup = lookup;
        }
    }
}
