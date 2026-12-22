package app.template.extension.phaseai.shared;

import android.net.Uri;
import android.os.Bundle;
import java.util.List;

/**
 * Reads MicroG GoogleSignInAccount values and androidx credential-request options
 * regardless of which layout the host app bundles: play-services builds expose
 * getId()/getIdToken()/... getters, while MicroG's own class uses obfuscated fields
 * (a=version, b=id, c=tokenId JWT, d=email, e=displayName, f=photoUri Uri,
 * g=serverAuthCode, h=expirationTime, i=obfuscatedIdentifier, j=scopes, k=givenName,
 * l=familyName). Getters win; obfuscated fields are the fallback.
 */
public final class GoogleAccountBridge {
    public static final String GOOGLEID_PREFIX = "com.google.android.libraries.identity.googleid.";
    public static final String KEY_NONCE = GOOGLEID_PREFIX + "BUNDLE_KEY_NONCE";
    public static final String KEY_SERVER_CLIENT_ID = GOOGLEID_PREFIX + "BUNDLE_KEY_SERVER_CLIENT_ID";
    public static final String KEY_SIWG_NONCE = GOOGLEID_PREFIX + "siwg.BUNDLE_KEY_NONCE";
    public static final String KEY_SIWG_SERVER_CLIENT_ID =
            GOOGLEID_PREFIX + "siwg.BUNDLE_KEY_SERVER_CLIENT_ID";

    private GoogleAccountBridge() {}

    /**
     * Extracts the server client id and nonce from an androidx GetCredentialRequest.
     * Option field names differ per app build, so any List field (the options) and any
     * Bundle field (requestData/candidateQueryData) along the whole class hierarchy is
     * probed for the googleid keys.
     */
    public static String[] requestClientAndNonce(Object request) {
        String clientId = null;
        String nonce = null;
        try {
            for (java.lang.reflect.Field field : allFields(request.getClass())) {
                if (!List.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object value = field.get(request);
                if (!(value instanceof List)) continue;
                for (Object option : (List<?>) value) {
                    if (option == null) continue;
                    for (java.lang.reflect.Field optionField : allFields(option.getClass())) {
                        if (optionField.getType() != Bundle.class) continue;
                        optionField.setAccessible(true);
                        Bundle bundle = (Bundle) optionField.get(option);
                        if (bundle == null) continue;
                        if (clientId == null) clientId = firstNonEmpty(bundle.getString(KEY_SERVER_CLIENT_ID),
                                bundle.getString(KEY_SIWG_SERVER_CLIENT_ID));
                        if (nonce == null) nonce = firstNonEmpty(bundle.getString(KEY_NONCE),
                                bundle.getString(KEY_SIWG_NONCE));
                        if (clientId != null && nonce != null) {
                            return new String[]{clientId, nonce};
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return new String[]{clientId, nonce};
    }


    private static String firstNonEmpty(String first, String fallback) {
        return first != null && !first.isEmpty() ? first : fallback;
    }

    /**
     * True when the androidx GetCredentialRequest asks for a Google ID token using either
     * the classic GetGoogleIdOption or the Sign in with Google (SIWG) option bundle keys.
     * Non-Google Credential Manager requests (passkeys, restore, clear) return false and
     * must be left to the stock host path.
     */
    public static boolean isGoogleIdTokenRequest(Object request) {
        try {
            if (request == null) return false;
            for (java.lang.reflect.Field field : allFields(request.getClass())) {
                if (!List.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object value = field.get(request);
                if (!(value instanceof List)) continue;
                for (Object option : (List<?>) value) {
                    if (option == null) continue;
                    String optionName = option.getClass().getName();
                    if (optionName.contains("googleid") || optionName.contains(".identity.googleid")) {
                        return true;
                    }
                    for (java.lang.reflect.Field optionField : allFields(option.getClass())) {
                        if (optionField.getType() != Bundle.class) continue;
                        optionField.setAccessible(true);
                        Bundle bundle = (Bundle) optionField.get(option);
                        if (bundle == null) continue;
                        if (bundle.containsKey(KEY_SERVER_CLIENT_ID)
                                || bundle.containsKey(KEY_SIWG_SERVER_CLIENT_ID)
                                || bundle.containsKey(KEY_NONCE)
                                || bundle.containsKey(KEY_SIWG_NONCE)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static java.lang.reflect.Field[] allFields(Class<?> type) {
        java.util.ArrayList<java.lang.reflect.Field> fields = new java.util.ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (java.lang.reflect.Field field : current.getDeclaredFields()) {
                fields.add(field);
            }
        }
        return fields.toArray(new java.lang.reflect.Field[0]);
    }

    public static String id(Object account) throws Exception {
        String value = byGetter(account, "getId");
        if (value == null) value = byField(account, "b");
        return value;
    }

    public static String idToken(Object account) throws Exception {
        String value = byGetter(account, "getIdToken");
        if (value == null) value = byField(account, "c");
        return value;
    }

    public static String displayName(Object account) throws Exception {
        String value = byGetter(account, "getDisplayName");
        if (value == null) value = byField(account, "e");
        return value;
    }

    public static String givenName(Object account) throws Exception {
        String value = byGetter(account, "getGivenName");
        if (value == null) value = byField(account, "k");
        return value;
    }

    public static String familyName(Object account) throws Exception {
        String value = byGetter(account, "getFamilyName");
        if (value == null) value = byField(account, "l");
        return value;
    }

    public static Uri photoUri(Object account) throws Exception {
        Object value = byGetterObject(account, "getPhotoUrl");
        if (value == null) value = byFieldObject(account, "f");
        if (value instanceof Uri) return (Uri) value;
        if (value instanceof String && !((String) value).isEmpty()) {
            return Uri.parse((String) value);
        }
        return null;
    }

    /**
     * Extracts the "nonce" claim of a Google ID token (JWT payload), or null when the
     * token carries none. MicroG caches ID tokens, so a cached token minted before the
     * nonce existed is the common cause of server-side "authorization invalid" errors.
     */
    public static String tokenNonce(String idToken) {
        return tokenClaim(idToken, "nonce");
    }

    /** Extracts a top-level string claim from a Google ID token (JWT payload). */
    public static String tokenClaim(String idToken, String claim) {
        if (idToken == null || claim == null) return null;
        try {
            String[] parts = idToken.split("\\.");
            if (parts.length < 2) return null;
            byte[] payload = android.util.Base64.decode(parts[1],
                    android.util.Base64.URL_SAFE | android.util.Base64.NO_PADDING
                            | android.util.Base64.NO_WRAP);
            String json = new String(payload, java.nio.charset.StandardCharsets.UTF_8);
            String needle = "\"" + claim + "\"";
            int keyAt = json.indexOf(needle);
            if (keyAt < 0) return null;
            int colon = json.indexOf(':', keyAt + needle.length());
            if (colon < 0) return null;
            int open = json.indexOf('"', colon);
            if (open < 0) return null;
            int close = json.indexOf('"', open + 1);
            if (close < 0) return null;
            return json.substring(open + 1, close);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Ordered account fields shared by every GoogleSignInAccount SafeParcelable layout. */
    public static final class AccountData {
        public String id;
        public String idToken;
        public String email;
        public String displayName;
        public String photoUri;
        public String givenName;
        public String familyName;
    }

    /** TEMPORARY DEBUG: hex dump of the account parcel's first 48 ints. Strip before RC. */
    public static String debugParcelDump(Object account) throws Exception {
        java.lang.reflect.Method writeToParcel = null;
        for (Class<?> type = account.getClass(); type != null && writeToParcel == null;
                type = type.getSuperclass()) {
            try {
                writeToParcel = type.getMethod("writeToParcel", android.os.Parcel.class, int.class);
            } catch (NoSuchMethodException ignored) {
            }
        }
        if (writeToParcel == null) return "no writeToParcel";
        android.os.Parcel out = android.os.Parcel.obtain();
        try {
            writeToParcel.invoke(account, out, 0);
            byte[] bytes = out.marshall();
            StringBuilder sb = new StringBuilder("len=" + bytes.length + " [");
            android.os.Parcel in = android.os.Parcel.obtain();
            try {
                in.unmarshall(bytes, 0, bytes.length);
                in.setDataPosition(0);
                for (int i = 0; i < 48 && in.dataPosition() < in.dataSize(); i++) {
                    if (i > 0) sb.append(',');
                    sb.append(Integer.toHexString(in.readInt()));
                }
            } finally {
                in.recycle();
            }
            return sb.append(']').toString();
        } finally {
            out.recycle();
        }
    }

    /**
     * Reads account values by marshalling the SafeParcelable account and parsing its
     * fixed field order (2=id, 3=tokenId, 4=email, 5=displayName, 6=photoUri,
     * 7=serverAuthCode, 8=expiration, 9=obfuscatedIdentifier, 11=givenName,
     * 12=familyName). Every bundled play-services / MicroG variant shares this parcel
     * format even though its field and getter names differ. Header encoding is
     * (size &lt;&lt; 16) | fieldId per the SafeParcelWriter contract.
     */
    public static AccountData parcelAccount(Object account) throws Exception {
        java.lang.reflect.Method writeToParcel = null;
        for (Class<?> type = account.getClass(); type != null && writeToParcel == null;
                type = type.getSuperclass()) {
            try {
                writeToParcel = type.getMethod("writeToParcel", android.os.Parcel.class, int.class);
            } catch (NoSuchMethodException ignored) {
            }
        }
        if (writeToParcel == null) throw new NoSuchMethodException("account has no writeToParcel");
        android.os.Parcel out = android.os.Parcel.obtain();
        android.os.Parcel in = android.os.Parcel.obtain();
        try {
            writeToParcel.invoke(account, out, 0);
            byte[] bytes = out.marshall();
            in.unmarshall(bytes, 0, bytes.length);
            in.setDataPosition(0);

            AccountData data = new AccountData();
            int header = in.readInt();   // root object header (fieldId = validation token)
            int rootFieldId = header & 0xFFFF;
            int rootSize = header >>> 16;
            if (rootSize == 0xFFFF) rootSize = in.readInt();
            if (rootFieldId == 0) {      // 0 marks the generic object header
                // payload follows immediately
            }
            while (in.dataPosition() < in.dataSize()) {
                header = in.readInt();
                int fieldId = header & 0xFFFF;
                int size = header >>> 16;
                if (size == 0xFFFF) size = in.readInt();  // extended header
                int blockEnd = in.dataPosition() + Math.max(size, 0);
                switch (fieldId) {
                    case 2: data.id = in.readString(); break;
                    case 3: data.idToken = in.readString(); break;
                    case 4: data.email = in.readString(); break;
                    case 5: data.displayName = in.readString(); break;
                    case 6: break;  // photoUri block: its parcelable class name is app-specific
                    case 7: in.readString(); break;                 // serverAuthCode
                    case 8: in.readLong(); break;                   // expirationTime
                    case 9: in.readString(); break;                 // obfuscatedIdentifier
                    case 11: data.givenName = in.readString(); break;
                    case 12: data.familyName = in.readString(); break;
                    default: break;                                 // scopes (10) and unknown
                }
                if (in.dataPosition() < blockEnd) {
                    in.setDataPosition(blockEnd);
                }
            }
            return data;
        } finally {
            out.recycle();
            in.recycle();
        }
    }

    private static String byGetter(Object target, String getterName) throws Exception {
        Object value = byGetterObject(target, getterName);
        return value == null ? null : value.toString();
    }

    private static Object byGetterObject(Object target, String getterName) {
        try {
            return target.getClass().getMethod(getterName).invoke(target);
        } catch (Throwable absent) {
            return null;
        }
    }

    private static String byField(Object target, String name) throws Exception {
        Object value = byFieldObject(target, name);
        return value == null ? null : value.toString();
    }

    private static Object byFieldObject(Object target, String name) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (Throwable absent) {
            return null;
        }
    }
}
