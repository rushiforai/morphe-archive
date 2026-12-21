package dev.filmcraft.extension.neofilm;

import android.content.Context;

public class CompatibilityTest {
    public static class Update {
        private final Object info;

        Update(Object info) {
            this.info = info;
        }

        public String getDismissKey() {
            return "53";
        }

        public Object getPlayUpdateInfo() {
            return info;
        }
    }

    static class Play {
        int availability = 2;
        int status;
        Object flexible = new Object();
        boolean started;
    }

    public static void main(String[] args) {
        Context ctx = new Context();
        NeoFilmPrefs.init(ctx);
        NeoFilmPrefs.setExportTemplate(ctx, "{source}_{ts}_{seq}");
        assert ExportFilenameHook.galleryStem("Darkroom", 17).equals("DARKROOM_17_0001");
        assert ExportFilenameHook.rawStem("capture", 18).equals("RAW_18_0002");
        assert ExportFilenameHook.studioStem("frame", 19).equals("EXPORT_19_0003");
        NeoFilmPrefs.setExportTemplate(ctx, "{source}_{ts}_{seq}.jpg");
        assert ExportFilenameHook.galleryStem("Darkroom", 20).equals("DARKROOM_20_0004");
        NeoFilmPrefs.setExportTemplate(ctx, "{source}_{ts}_{seq}.dng");
        assert ExportFilenameHook.rawStem("capture", 21).equals("RAW_21_0005");
        NeoFilmPrefs.setExportTemplate(ctx, "{source}_{ts}_{seq}.JPEG");
        assert ExportFilenameHook.studioStem("frame", 22).equals("EXPORT_22_0006");
        NeoFilmPrefs.setExportTemplate(ctx, "{source}_{ts}_{seq}");
        assert !NeoFilmPrefs.remindOnce();
        Update optional = new Update(null);
        assert !UpdateReminder.skip(optional, "53");
        NeoFilmPrefs.setRemindOnce(ctx, true);
        NeoFilmPrefs.reloadCache(ctx);
        assert UpdateReminder.skip(optional, "53");
        assert !UpdateReminder.skip(optional, null);
        assert !UpdateReminder.skip(optional, "52");
        Play play = new Play();
        Update store = new Update(play);
        assert UpdateReminder.skip(store, "53");
        play.availability = 3;
        assert !UpdateReminder.skip(store, "53");
        play.availability = 2;
        play.status = 11;
        assert !UpdateReminder.skip(store, "53");
        play.status = 0;
        play.started = true;
        assert !UpdateReminder.skip(store, "53");
        play.started = false;
        play.flexible = null;
        assert !UpdateReminder.skip(store, "53");
        assert !UpdateReminder.skip(new Update(new Object()), "53");
        NeoFilmPrefs.resetFilmCraftSettings(ctx);
        assert !NeoFilmPrefs.remindOnce();
        assert FilmCraftConfig.FILMCRAFT_VERSION != null && !FilmCraftConfig.FILMCRAFT_VERSION.isEmpty();
        assert FilmCraftConfig.Target.status("com.zerodev.neofilm", "1.6.5", 52).equals("Supported");
        assert FilmCraftConfig.Target.status("com.zerodev.neofilm", "1.6.6", 53).equals("Supported");
        assert FilmCraftConfig.Target.status("com.zerodev.neofilm", "1.7.1", 55).equals("Supported");
        assert FilmCraftConfig.Target.status("com.zerodev.neofilm", "1.6.6", 52).equals("Unverified");
        assert FilmCraftConfig.Target.status("com.zerodev.neofilm", "1.7.1", 53).equals("Unverified");
        System.out.println("Export, compatibility and reminder fixtures passed.");
    }
}
