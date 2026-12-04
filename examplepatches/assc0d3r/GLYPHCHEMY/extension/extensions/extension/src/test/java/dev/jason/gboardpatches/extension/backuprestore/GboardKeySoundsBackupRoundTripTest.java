package dev.jason.gboardpatches.extension.backuprestore;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.io.File;
import java.nio.file.Files;
import java.util.Set;

import dev.jason.gboardpatches.extension.keyeffects.GboardKeySoundsEngine;

@RunWith(RobolectricTestRunner.class)
public final class GboardKeySoundsBackupRoundTripTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @After
    public void clearSoundFiles() {
        GboardKeySoundsEngine.clearAllImportedPacks(context);
    }

    @Test
    public void customSoundFilesSurviveModuleExportAndRestore() throws Exception {
        File pack = new File(GboardKeySoundsEngine.getSoundsRootDir(context), "Round Trip");
        assertTrue(pack.mkdir());
        byte[] keySound = new byte[] {1, 2, 3, 4};
        byte[] backSound = new byte[] {5, 6, 7};
        Files.write(new File(pack, "key.ogg").toPath(), keySound);
        Files.write(new File(pack, "back.wav").toPath(), backSound);

        String backup = GboardPatchesBackupManager.exportBackup(context);
        JSONObject modules = new JSONObject(backup)
                .getJSONObject("sections")
                .getJSONObject("gboardPatches");
        JSONArray moduleList = modules.getJSONArray("modules");
        boolean foundSoundModule = false;
        for (int index = 0; index < moduleList.length(); index++) {
            JSONObject module = moduleList.getJSONObject(index);
            if ("gboard-patches.custom-key-sounds".equals(
                    module.getString("moduleId"))) {
                foundSoundModule = true;
                assertTrue(module.getJSONObject("entries").has("pack_file:Round Trip/key.ogg"));
                assertTrue(module.getJSONObject("entries").has("pack_file:Round Trip/back.wav"));
            }
        }
        assertTrue(foundSoundModule);

        GboardKeySoundsEngine.clearAllImportedPacks(context);
        GboardPatchesBackupManager.RestoreResult restored =
                GboardPatchesBackupManager.restoreBackup(
                        context, backup, Set.of("gboard-patches.custom-key-sounds"));

        assertTrue(restored.isSuccess());
        File restoredPack = new File(
                GboardKeySoundsEngine.getSoundsRootDir(context), "Round Trip");
        assertArrayEquals(keySound, Files.readAllBytes(new File(restoredPack, "key.ogg").toPath()));
        assertArrayEquals(backSound, Files.readAllBytes(new File(restoredPack, "back.wav").toPath()));
    }
}
