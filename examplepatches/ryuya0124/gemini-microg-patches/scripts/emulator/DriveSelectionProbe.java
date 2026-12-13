package app.geminipatch.extension;

import android.accounts.Account;
import android.content.Intent;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import org.json.JSONObject;

/** Execute the real factory and metadata reader in the patched APK with synthetic local files. */
public final class DriveSelectionProbe {
    private static final String EXTRA = "com.google.android.apps.docs.";
    private static void expect(boolean value) {
        if (!value) throw new AssertionError("drive contract");
    }

    public static void main(String[] args) throws Exception {
        Account a = new Account("first@example.invalid", "app.revanced");
        Account b = new Account("second@example.invalid", "app.revanced");
        Account[] pair = {a, b};
        expect(DriveSelection.matchAccount(pair, b.name) == b);
        expect(DriveSelection.matchAccount(pair, a.name) == a);
        expect(DriveSelection.matchAccount(pair, null) == null);
        expect(DriveSelection.matchAccount(new Account[]{a}, b.name) == null);
        expect(DriveSelection.matchAccount(new Account[]{a}, "") == a);
        expect(DriveSelection.matchAccount(new Account[0], a.name) == null);
        Class<?> host = Class.forName(args[0]);
        Method create = host.getDeclaredMethod(args[1], String.class, boolean.class, int.class, Set.class, int.class, boolean.class);
        create.setAccessible(true);
        Intent request = (Intent) create.invoke(null, "test@example.invalid", true, 1, Collections.singleton("text/plain"), 1, false);
        expect(request.getComponent().getClassName().equals(DriveSelection.class.getName()));
        expect(request.getComponent().getPackageName().equals("com.google.android.googlequicksearchbox.morphe"));
        expect("test@example.invalid".equals(request.getStringExtra("accountName")));
        request.putExtra(EXTRA + "IsMultiselectEnabled", true);
        request.putExtra(EXTRA + "AllowedMimeTypes", new String[]{"text/*"});
        request.putExtra(EXTRA + "SelectOwnedFilesOnly", true);
        DriveCatalog catalog = new DriveCatalog(request);
        JSONObject file = new JSONObject().put("id", "a").put("name", "Test").put("mimeType", "text/plain");
        expect(!catalog.accepts(new DriveCatalog.Item(file)));
        DriveCatalog.Item one = new DriveCatalog.Item(file.put("ownedByMe", true));
        DriveCatalog.Item two = new DriveCatalog.Item(file.put("id", "b").put("resourceKey", "second"));
        expect(!catalog.accepts(new DriveCatalog.Item(file.put("mimeType", "image/jpeg"))));
        Intent result = catalog.result(Arrays.asList(one, two));
        expect(result.getStringArrayListExtra(EXTRA + "ResourceIdList").equals(Arrays.asList("a", "b")));
        expect(result.getBooleanArrayExtra(EXTRA + "IsOwnedByMeList")[1]);
        expect(result.getStringArrayListExtra(EXTRA + "ResourceKeyList").equals(Arrays.asList("", "second")));
        Method read = host.getDeclaredMethod("a", Intent.class);
        read.setAccessible(true);
        expect(read.invoke(null, result) != null);
        request.putExtra(EXTRA + "SelectMode", "SELECT_FOLDERS");
        DriveCatalog folders = new DriveCatalog(request);
        expect(!folders.accepts(one));
        expect(folders.accepts(new DriveCatalog.Item(file.put("mimeType", DriveCatalog.DIRECTORY))));
        expect(DriveCatalog.query(2, "", "it's").contains("it\\'s"));
        System.out.println("PASS " + args[0] + " Drive request, filtering, metadata and result");
    }
}
