package dev.jason.gboardpatches.extension.backuprestore;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowContentResolver;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;
import org.robolectric.util.ReflectionHelpers;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupArchive;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupGateway;
import dev.jason.gboardpatches.extension.backuprestore.gboarddata.GboardDataBackupResults;
import dev.jason.gboardpatches.extension.packagerename.GboardPackageIdentity;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.settings.GboardSettingsTextFiles;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class GboardMigrationValidationTest {

    @After
    public void tearDown() {
        GboardMigrationCoordinator.setRamblerBridgeForTesting(null);
        GboardMigrationCoordinator.setGatewaySupplierForTesting(null);
        GboardPatchesSettingsActivity.clearPendingSafOperationsForTesting();
        ReflectionHelpers.setStaticField(GboardPackageIdentity.class, "cachedPackage", null);
        ShadowToast.reset();
    }

    @Test
    public void singlePartFromJsonRejectsArbitraryAndMalformedJsonAndAcceptsValidFormats() {
        assertNull(GboardMigrationCoordinator.singlePartFromJson(null));
        assertNull(GboardMigrationCoordinator.singlePartFromJson(new byte[0]));
        assertNull(GboardMigrationCoordinator.singlePartFromJson(utf8("not json")));
        assertNull(GboardMigrationCoordinator.singlePartFromJson(utf8("{broken")));
        assertNull(GboardMigrationCoordinator.singlePartFromJson(utf8("{}")));
        assertNull(GboardMigrationCoordinator.singlePartFromJson(utf8("{\"foo\":\"bar\"}")));
        assertNull(GboardMigrationCoordinator.singlePartFromJson(
                utf8("{\"note\":\"rambler-enhancements\"}")));
        assertNull(GboardMigrationCoordinator.singlePartFromJson(
                utf8("{\"app\":\"rambler-enhancements\",\"schemaVersion\":0}")));
        assertNull(GboardMigrationCoordinator.singlePartFromJson(
                utf8("{\"app\":\"rambler-enhancements\"}")));
        assertNull(GboardMigrationCoordinator.singlePartFromJson(
                utf8("{\"format\":\"unrelated.format\",\"schemaVersion\":2}")));

        String validPatches = "{\"format\":\"" + GboardPatchesBackupManager.FORMAT
                + "\",\"schemaVersion\":2,\"sections\":{}}";
        GboardMigrationBundle.Parts patchesParts =
                GboardMigrationCoordinator.singlePartFromJson(utf8(validPatches));
        assertNotNull(patchesParts);
        assertTrue(patchesParts.hasPatches());
        assertFalse(patchesParts.hasRambler());
        assertFalse(patchesParts.hasGboardData());

        String validRambler = "{\"app\":\"rambler-enhancements\",\"schemaVersion\":1}";
        GboardMigrationBundle.Parts ramblerParts =
                GboardMigrationCoordinator.singlePartFromJson(utf8(validRambler));
        assertNotNull(ramblerParts);
        assertTrue(ramblerParts.hasRambler());
        assertFalse(ramblerParts.hasPatches());
        assertFalse(ramblerParts.hasGboardData());
    }

    @Test
    public void exportRamblerJsonRejectsEmptyBraceAndSurfacesFailureWhenRamblerPresent() {
        Application app = RuntimeEnvironment.getApplication();
        GboardMigrationCoordinator.setGatewaySupplierForTesting(() -> null);

        for (String badRaw : new String[] {null, "", "   ", "{}", "  {} \n"}) {
            final String returned = badRaw;
            GboardMigrationCoordinator.setRamblerBridgeForTesting(
                    new GboardMigrationCoordinator.RamblerBridge() {
                        @Override
                        public boolean isPresent() {
                            return true;
                        }

                        @Override
                        public String exportRawJson(Context context) {
                            return returned;
                        }

                        @Override
                        public boolean importJson(Context context, String json) {
                            return false;
                        }
                    });
            assertNull("Expected null for invalid Rambler export: " + badRaw,
                    GboardMigrationCoordinator.exportRamblerJson(app));

            RecordingHost host = new RecordingHost(app);
            GboardMigrationCoordinator.startExport(host);
            assertNull("Must not launch SAF create when Rambler export failed",
                    host.lastCreatedBinaryData);
            assertEquals(
                    GboardSettingsText.get(app, R.string.gboard_migration_export_rambler_failed),
                    host.lastMessage);
        }

        // When RamblerBackupManager class is absent, export proceeds with Patches only.
        GboardMigrationCoordinator.setRamblerBridgeForTesting(
                new GboardMigrationCoordinator.RamblerBridge() {
                    @Override
                    public boolean isPresent() {
                        return false;
                    }

                    @Override
                    public String exportRawJson(Context context) {
                        return null;
                    }

                    @Override
                    public boolean importJson(Context context, String json) {
                        return false;
                    }
                });
        RecordingHost absentHost = new RecordingHost(app);
        GboardMigrationCoordinator.startExport(absentHost);
        assertNotNull("Export should succeed when Rambler module is absent",
                absentHost.lastCreatedBinaryData);
        assertNotNull(absentHost.lastCreatedCompletionAction);
        absentHost.lastCreatedCompletionAction.run();
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_export_done),
                absentHost.lastMessage);
    }

    @Test
    public void startExportSurfacesGatewayErrorAndPartialWarningsHonestly() {
        Application app = RuntimeEnvironment.getApplication();
        GboardMigrationCoordinator.setRamblerBridgeForTesting(absentRamblerBridge());

        // Case 1: gateway returns error != null -> must fail cleanly, never claim everything exported.
        GboardMigrationCoordinator.setGatewaySupplierForTesting(() -> new StubGateway() {
            @Override
            public void export(Context context, Set<String> selectedIds,
                    Callback<ExportedArchive> callback) {
                callback.onResult(null, "gboard_provider_error");
            }
        });
        RecordingHost failedHost = new RecordingHost(app);
        GboardMigrationCoordinator.startExport(failedHost);
        assertNull("Must not write bundle when gateway export failed",
                failedHost.lastCreatedBinaryData);
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_export_failed),
                failedHost.lastMessage);

        // Case 2: gateway returns non-empty archive with partial failures -> warns partial.
        GboardMigrationCoordinator.setGatewaySupplierForTesting(() -> new StubGateway() {
            @Override
            public void export(Context context, Set<String> selectedIds,
                    Callback<ExportedArchive> callback) {
                callback.onResult(
                        new ExportedArchive(
                                new byte[] {'P', 'K', 3, 4, 1},
                                2,
                                Collections.singletonList("clipboard")),
                        null);
            }
        });
        RecordingHost partialHost = new RecordingHost(app);
        GboardMigrationCoordinator.startExport(partialHost);
        assertNotNull(partialHost.lastCreatedBinaryData);
        assertNotNull(partialHost.lastCreatedCompletionAction);
        partialHost.lastCreatedCompletionAction.run();
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_export_partial),
                partialHost.lastMessage);
    }

    @Test
    public void restoreChecksPatchesRestoreResultWithoutSwallowingFailures() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        String validPatchesJson = GboardPatchesBackupManager.exportBackup(app);
        Context failingPrefsContext = new ContextWrapper(app) {
            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public SharedPreferences getSharedPreferences(String name, int mode) {
                return new FailingCommitPreferences();
            }
        };

        // Case 1: Only Patches present and RestoreResult.isSuccess() is false -> import failed.
        GboardMigrationBundle.Parts patchesOnly = new GboardMigrationBundle.Parts(
                validPatchesJson, null, null, 1L);
        RecordingHost failHost = new RecordingHost(failingPrefsContext);
        GboardMigrationCoordinator.restore(failHost, patchesOnly);
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_import_failed),
                failHost.lastMessage);

        // Case 2: Patches fails (isSuccess() == false) while Rambler succeeds -> partial, not done!
        GboardMigrationCoordinator.setRamblerBridgeForTesting(
                new GboardMigrationCoordinator.RamblerBridge() {
                    @Override
                    public boolean isPresent() {
                        return true;
                    }

                    @Override
                    public String exportRawJson(Context context) {
                        return null;
                    }

                    @Override
                    public boolean importJson(Context context, String json) {
                        return true;
                    }
                });
        GboardMigrationBundle.Parts patchesAndRambler = new GboardMigrationBundle.Parts(
                validPatchesJson,
                "{\"app\":\"rambler-enhancements\",\"schemaVersion\":1}",
                null,
                1L);
        RecordingHost partialHost = new RecordingHost(failingPrefsContext);
        GboardMigrationCoordinator.restore(partialHost, patchesAndRambler);
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_import_partial),
                partialHost.lastMessage);
    }

    @Test
    public void restoreChecksGatewayErrorAndPartialOutcomesHonestly() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        byte[] gboardZip = buildMinimalGboardDataArchive();
        GboardMigrationCoordinator.setRamblerBridgeForTesting(
                new GboardMigrationCoordinator.RamblerBridge() {
                    @Override
                    public boolean isPresent() {
                        return true;
                    }

                    @Override
                    public String exportRawJson(Context context) {
                        return null;
                    }

                    @Override
                    public boolean importJson(Context context, String json) {
                        return true;
                    }
                });
        GboardMigrationBundle.Parts ramblerAndData = new GboardMigrationBundle.Parts(
                null,
                "{\"app\":\"rambler-enhancements\",\"schemaVersion\":1}",
                gboardZip,
                1L);

        // Case 1: gateway.restore returns error != null -> partial (Rambler ok, Gboard data failed)
        GboardMigrationCoordinator.setGatewaySupplierForTesting(() -> new StubGateway() {
            @Override
            public void restore(Context context, byte[] archive, Set<String> selectedIds,
                    Callback<GboardDataBackupResults.Restore> callback) {
                callback.onResult(null, "restore_error");
            }
        });
        RecordingHost errorHost = new RecordingHost(app);
        GboardMigrationCoordinator.restore(errorHost, ramblerAndData);
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_import_partial),
                errorHost.lastMessage);

        // Case 2: gateway.restore returns partial outcomes (isCompleteSuccess() == false) -> partial
        GboardDataBackupResults.Restore partialResult = GboardDataBackupResults.Restore.fromJson(
                "{\"backupVersionName\":\"18.5.4\",\"outcomes\":["
                        + "{\"id\":\"gboard.settings\",\"category\":\"settings\","
                        + "\"status\":\"RESTORED\",\"restored\":[\"k1\"],\"failed\":[],\"error\":null},"
                        + "{\"id\":\"clipboard\",\"category\":\"clipboard\","
                        + "\"status\":\"FAILED\",\"restored\":[],\"failed\":[\"k2\"],\"error\":\"io\"}"
                        + "]}");
        GboardMigrationCoordinator.setGatewaySupplierForTesting(() -> new StubGateway() {
            @Override
            public void restore(Context context, byte[] archive, Set<String> selectedIds,
                    Callback<GboardDataBackupResults.Restore> callback) {
                callback.onResult(partialResult, null);
            }
        });
        RecordingHost partialHost = new RecordingHost(app);
        GboardMigrationCoordinator.restore(partialHost, ramblerAndData);
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_import_partial),
                partialHost.lastMessage);

        // Case 3: Gboard data only, all outcomes FAILED -> import failed
        GboardDataBackupResults.Restore allFailedResult = GboardDataBackupResults.Restore.fromJson(
                "{\"backupVersionName\":\"18.5.4\",\"outcomes\":["
                        + "{\"id\":\"gboard.settings\",\"category\":\"settings\","
                        + "\"status\":\"FAILED\",\"restored\":[],\"failed\":[\"k1\"],\"error\":\"io\"}"
                        + "]}");
        GboardMigrationCoordinator.setGatewaySupplierForTesting(() -> new StubGateway() {
            @Override
            public void restore(Context context, byte[] archive, Set<String> selectedIds,
                    Callback<GboardDataBackupResults.Restore> callback) {
                callback.onResult(allFailedResult, null);
            }
        });
        RecordingHost failedOnlyHost = new RecordingHost(app);
        GboardMigrationCoordinator.restore(
                failedOnlyHost, new GboardMigrationBundle.Parts(null, null, gboardZip, 1L));
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_import_failed),
                failedOnlyHost.lastMessage);

        // Case 4: gateway == null while bundle holds Gboard data -> partial, not everything restored
        GboardMigrationCoordinator.setGatewaySupplierForTesting(() -> null);
        RecordingHost nullGatewayHost = new RecordingHost(app);
        GboardMigrationCoordinator.restore(nullGatewayHost, ramblerAndData);
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_import_partial),
                nullGatewayHost.lastMessage);

        // Case 5: Rambler ok + Gboard data complete success -> everything restored
        GboardDataBackupResults.Restore completeResult = GboardDataBackupResults.Restore.fromJson(
                "{\"backupVersionName\":\"18.5.4\",\"outcomes\":["
                        + "{\"id\":\"gboard.settings\",\"category\":\"settings\","
                        + "\"status\":\"RESTORED\",\"restored\":[\"k1\"],\"failed\":[],\"error\":null}"
                        + "]}");
        GboardMigrationCoordinator.setGatewaySupplierForTesting(() -> new StubGateway() {
            @Override
            public void restore(Context context, byte[] archive, Set<String> selectedIds,
                    Callback<GboardDataBackupResults.Restore> callback) {
                callback.onResult(completeResult, null);
            }
        });
        RecordingHost okHost = new RecordingHost(app);
        GboardMigrationCoordinator.restore(okHost, ramblerAndData);
        assertEquals(
                GboardSettingsText.get(app, R.string.gboard_migration_import_done),
                okHost.lastMessage);
    }

    @Test
    public void settingsActivityPreservesSafBinaryWriteAndNavigationPathAcrossRotation()
            throws Exception {
        File outFile = File.createTempFile("migration-saf-export-", ".zip");
        outFile.deleteOnExit();
        TempFileProvider provider = new TempFileProvider(outFile);
        provider.onCreate();
        ShadowContentResolver.registerProviderInternal("migration-saf-export-test", provider);
        Uri targetUri = Uri.parse("content://migration-saf-export-test/gboard-full-backup.zip");

        byte[] payload = new byte[] {0x50, 0x4B, 0x03, 0x04, 0x2A, 0x7F, 0x11};
        java.io.ByteArrayOutputStream captured = new java.io.ByteArrayOutputStream();
        AtomicBoolean completed = new AtomicBoolean(false);
        ActivityController<GboardPatchesSettingsActivity> firstController =
                Robolectric.buildActivity(GboardPatchesSettingsActivity.class).setup();
        ActivityController<GboardPatchesSettingsActivity> rotatedController = null;
        try {
            GboardPatchesSettingsActivity first = firstController.get();
            first.openFeature(new GboardBackupRestoreSettingsFeature(first));
            first.createBinaryDocument(
                    GboardMigrationBundle.CANONICAL_FILE_NAME,
                    GboardMigrationBundle.MIME_TYPE,
                    payload,
                    () -> completed.set(true));
            assertEquals(1, GboardPatchesSettingsActivity.pendingSafOperationCountForTesting());

            Bundle savedState = new Bundle();
            firstController.saveInstanceState(savedState).pause().stop().destroy();

            ArrayList<String> savedPath = savedState.getStringArrayList(
                    "dev.jason.gboardpatches.extension.state.NAVIGATION_PATH");
            assertNotNull("Navigation path must be persisted in savedInstanceState", savedPath);
            assertTrue(savedPath.contains(GboardBackupRestoreSettingsFeature.class.getName()));
            assertNotNull(
                    "Pending SAF token must be persisted in savedInstanceState",
                    savedState.getString(
                            "dev.jason.gboardpatches.extension.state.PENDING_SAF_TOKEN"));
            assertEquals(
                    "Pending SAF operation must survive non-finishing destroy/rotation",
                    1,
                    GboardPatchesSettingsActivity.pendingSafOperationCountForTesting());

            rotatedController = Robolectric.buildActivity(GboardPatchesSettingsActivity.class)
                    .create(savedState)
                    .start()
                    .resume();
            GboardPatchesSettingsActivity rotated = rotatedController.get();
            Shadows.shadowOf(rotated.getContentResolver()).registerOutputStream(targetUri, captured);

            int reqCreateBinary = ReflectionHelpers.getStaticField(
                    GboardPatchesSettingsActivity.class, "REQUEST_CREATE_BINARY_DOCUMENT");
            Method onActivityResult = GboardPatchesSettingsActivity.class.getDeclaredMethod(
                    "onActivityResult", int.class, int.class, Intent.class);
            onActivityResult.setAccessible(true);
            onActivityResult.invoke(
                    rotated, reqCreateBinary, Activity.RESULT_OK, new Intent().setData(targetUri));

            assertTrue("SAF completion callback must run after rotation", completed.get());
            assertArrayEquals(
                    "Rotated activity must write full payload instead of leaving a 0-byte file",
                    payload,
                    captured.toByteArray());
            assertEquals(
                    "Pending SAF operation must be removed after consumption",
                    0,
                    GboardPatchesSettingsActivity.pendingSafOperationCountForTesting());
        } finally {
            if (rotatedController != null) {
                rotatedController.pause().stop().destroy();
            }
            //noinspection ResultOfMethodCallIgnored
            outFile.delete();
        }
    }

    @Test
    public void settingsActivityOpenTargetSettingsHeaderShowsToastInsteadOfSilentFailure() {
        ActivityController<GboardPatchesSettingsActivity> controller =
                Robolectric.buildActivity(GboardPatchesSettingsActivity.class).setup();
        try {
            GboardPatchesSettingsActivity activity = controller.get();
            ReflectionHelpers.setStaticField(
                    GboardPackageIdentity.class, "cachedPackage", activity.getPackageName());
            ReflectionHelpers.setStaticField(
                    GboardPackageIdentity.class, "cachedSupported", true);

            ShadowToast.reset();
            activity.openTargetSettingsHeader(0x7f140a6d);
            ShadowLooper.idleMainLooper();

            String toast = ShadowToast.getTextOfLatestToast();
            assertNotNull("Failed target settings header launch must surface a toast", toast);
            assertTrue("Unexpected toast text: " + toast,
                    toast.contains("Unable to open Developer options"));
        } finally {
            controller.pause().stop().destroy();
        }
    }

    @Test
    public void englishAdvancedVoiceHeaderSummaryUsesAsciiCommaInsteadOfIdeographicComma()
            throws Exception {
        String englishXml = GboardSettingsTextFiles.english();
        assertTrue(englishXml.contains(
                "name=\"gboard_patches_advanced_voice_header_summary\">"
                        + "Voice typing \u203A Advanced features, Add punctuation</string>"));
        assertFalse(
                "English settings strings must not contain full-width ideographic comma",
                englishXml.contains("\u3001"));
    }

    private static byte[] utf8(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static GboardMigrationCoordinator.RamblerBridge absentRamblerBridge() {
        return new GboardMigrationCoordinator.RamblerBridge() {
            @Override
            public boolean isPresent() {
                return false;
            }

            @Override
            public String exportRawJson(Context context) {
                return null;
            }

            @Override
            public boolean importJson(Context context, String json) {
                return false;
            }
        };
    }

    private static byte[] buildMinimalGboardDataArchive() throws Exception {
        JSONObject manifest = new JSONObject();
        manifest.put("format", GboardDataBackupArchive.FORMAT);
        manifest.put("schema", GboardDataBackupArchive.SCHEMA);
        manifest.put("gboardVersionName", "18.5.4");
        manifest.put("gboardVersionCode", "1");
        manifest.put("createdAtMillis", "1");
        manifest.put("providers", new JSONArray());
        manifest.put("settingsEntries", 1);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            zip.putNextEntry(new ZipEntry(GboardDataBackupArchive.MANIFEST_ENTRY));
            zip.write(manifest.toString().getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        return out.toByteArray();
    }

    private static final class RecordingHost extends GboardPatchesSettingsTestHost {
        String lastMessage;
        byte[] lastCreatedBinaryData;
        Runnable lastCreatedCompletionAction;

        RecordingHost(Context context) {
            super(context);
        }

        @Override
        public void showMessage(String message) {
            lastMessage = message;
        }

        @Override
        public void createBinaryDocument(String fileName, String mimeType, byte[] data,
                Runnable completionAction) {
            lastCreatedBinaryData = data;
            lastCreatedCompletionAction = completionAction;
        }
    }

    private abstract static class StubGateway implements GboardDataBackupGateway {
        @Override
        public void inspect(Context context, Callback<GboardDataBackupResults.Inspection> callback) {
        }

        @Override
        public void export(Context context, Set<String> selectedIds,
                Callback<ExportedArchive> callback) {
        }

        @Override
        public void restore(Context context, byte[] archive, Set<String> selectedIds,
                Callback<GboardDataBackupResults.Restore> callback) {
        }
    }

    private static final class FailingCommitPreferences implements SharedPreferences {
        @Override
        public Map<String, ?> getAll() {
            return Collections.emptyMap();
        }

        @Override
        public String getString(String key, String defValue) {
            return defValue;
        }

        @Override
        public Set<String> getStringSet(String key, Set<String> defValues) {
            return defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            return defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            return defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            return defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            return defValue;
        }

        @Override
        public boolean contains(String key) {
            return false;
        }

        @Override
        public Editor edit() {
            return new Editor() {
                @Override
                public Editor putString(String key, String value) {
                    return this;
                }

                @Override
                public Editor putStringSet(String key, Set<String> values) {
                    return this;
                }

                @Override
                public Editor putInt(String key, int value) {
                    return this;
                }

                @Override
                public Editor putLong(String key, long value) {
                    return this;
                }

                @Override
                public Editor putFloat(String key, float value) {
                    return this;
                }

                @Override
                public Editor putBoolean(String key, boolean value) {
                    return this;
                }

                @Override
                public Editor remove(String key) {
                    return this;
                }

                @Override
                public Editor clear() {
                    return this;
                }

                @Override
                public boolean commit() {
                    return false;
                }

                @Override
                public void apply() {
                }
            };
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(
                OnSharedPreferenceChangeListener listener) {
        }
    }

    private static final class TempFileProvider extends ContentProvider {
        private final File file;

        TempFileProvider(File file) {
            this.file = file;
        }

        @Override
        public boolean onCreate() {
            return true;
        }

        @Override
        public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
            int pfdMode = mode != null && mode.contains("w")
                    ? (ParcelFileDescriptor.MODE_WRITE_ONLY
                            | ParcelFileDescriptor.MODE_CREATE
                            | ParcelFileDescriptor.MODE_TRUNCATE)
                    : ParcelFileDescriptor.MODE_READ_ONLY;
            return ParcelFileDescriptor.open(file, pfdMode);
        }

        @Override
        public Cursor query(Uri uri, String[] projection, String selection,
                String[] selectionArgs, String sortOrder) {
            return null;
        }

        @Override
        public String getType(Uri uri) {
            return "application/zip";
        }

        @Override
        public Uri insert(Uri uri, ContentValues values) {
            return null;
        }

        @Override
        public int delete(Uri uri, String selection, String[] selectionArgs) {
            return 0;
        }

        @Override
        public int update(Uri uri, ContentValues values, String selection,
                String[] selectionArgs) {
            return 0;
        }
    }
}
