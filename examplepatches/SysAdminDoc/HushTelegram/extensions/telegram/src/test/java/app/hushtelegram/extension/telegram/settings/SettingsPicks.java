/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.telegram.misc.CacheLimit;
import app.hushtelegram.extension.telegram.misc.CallVoice;
import app.hushtelegram.extension.telegram.misc.FolderIcons;
import app.hushtelegram.extension.telegram.misc.GalleryFolder;
import app.hushtelegram.extension.telegram.misc.IpFirst;
import app.hushtelegram.extension.telegram.misc.SaveDownloads;
import app.hushtelegram.extension.telegram.misc.StorageFolder;
import app.hushtelegram.extension.telegram.misc.SystemFont;
import app.hushtelegram.extension.telegram.misc.VoiceChanger;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;

/** Saves something other than the default for every choice the settings pages offer in a list. */
final class SettingsPicks {
    private SettingsPicks() {
    }

    /** One pick for each choice Reset to defaults reaches, which the tests hold to that list. */
    static Map<Setting<?>, Runnable> all() {
        Map<Setting<?>, Runnable> picks = new LinkedHashMap<>();
        picks.put(Settings.KEEP_DELETED_DAYS, () -> Settings.KEEP_DELETED_DAYS.save(7));
        picks.put(Settings.KEEP_EDIT_FILES_MB, () -> Settings.KEEP_EDIT_FILES_MB.save(20));
        picks.put(Settings.KEEP_EDIT_KINDS_LEFT_OUT, () -> Settings.KEEP_EDIT_KINDS_LEFT_OUT.save("GROUPS"));
        picks.put(Settings.KEEP_EDIT_HOURS, () -> Settings.KEEP_EDIT_HOURS.save(24));
        picks.put(Settings.STICKER_SIZE, () -> Settings.STICKER_SIZE.save(125));
        picks.put(Settings.STICKER_PANEL_SIZE, () -> Settings.STICKER_PANEL_SIZE.save(96));
        picks.put(Settings.RECENT_STICKERS, () -> Settings.RECENT_STICKERS.save(50));
        picks.put(Settings.CACHE_SIZE_LIMIT, () -> Settings.CACHE_SIZE_LIMIT.save(CacheLimit.CHOICES[1]));
        picks.put(Settings.DOWNLOAD_LIMIT_WIFI, () -> Settings.DOWNLOAD_LIMIT_WIFI.save(2048));
        picks.put(Settings.DOWNLOAD_LIMIT_MOBILE, () -> Settings.DOWNLOAD_LIMIT_MOBILE.save(256));
        picks.put(Settings.STORAGE_KINDS_LEFT_OUT, () -> Settings.STORAGE_KINDS_LEFT_OUT.save(
                StorageFolder.kindsLeftOutValue(EnumSet.of(StorageFolder.Kind.values()[0]))));
        picks.put(Settings.REACTION_CHATS_LEFT_OUT, () -> Settings.REACTION_CHATS_LEFT_OUT.save("PRIVATE"));
        picks.put(Settings.CHAT_LIST_AVATAR_SIZE, () -> Settings.CHAT_LIST_AVATAR_SIZE.save(110));
        picks.put(Settings.SAVE_KINDS_LEFT_OUT, () -> Settings.SAVE_KINDS_LEFT_OUT.save(
                SaveDownloads.leftOutValue(EnumSet.of(SaveDownloads.Kind.values()[0]))));
        picks.put(Settings.GALLERY_FOLDER, () -> Settings.GALLERY_FOLDER.save(GalleryFolder.CHOICES.get(1)));
        picks.put(Settings.FOLDER_ICON_PACK, () -> Settings.FOLDER_ICON_PACK.save(FolderIcons.CHOICES.get(1)));
        picks.put(Settings.CODE_FONT, () -> Settings.CODE_FONT.save(SystemFont.CODE_TELEGRAM));
        picks.put(Settings.IP_FIRST, () -> Settings.IP_FIRST.save(IpFirst.IPV6));
        picks.put(Settings.RECORD_CALLS_WHICH, () -> Settings.RECORD_CALLS_WHICH.save(
                HushTelegramPreferenceFragment.recordScopes().get(1)));
        picks.put(Settings.RECORD_CALLS_KEEP_DAYS, () -> Settings.RECORD_CALLS_KEEP_DAYS.save(30));
        picks.put(Settings.VOICE_CHANGER, () -> Settings.VOICE_CHANGER.save(VoiceChanger.PRESETS.get(1)));
        picks.put(Settings.CALL_VOICE, () -> Settings.CALL_VOICE.save(CallVoice.voices().get(0)));
        picks.put(Settings.CALL_VOICE_PITCH, () -> Settings.CALL_VOICE_PITCH.save(2));
        picks.put(Settings.VIDEO_SEEK_SECONDS, () -> Settings.VIDEO_SEEK_SECONDS.save(30));
        picks.put(Settings.TRANSLATE_TARGET, () -> Settings.TRANSLATE_TARGET.save("de"));
        picks.put(Settings.LIST_BACKGROUND_DIM, () -> Settings.LIST_BACKGROUND_DIM.save(60));
        picks.put(Settings.CHAT_LIST_BANNER, () -> Settings.CHAT_LIST_BANNER.save("ocean"));
        picks.put(Settings.CHAT_LIST_BANNER_OPACITY, () -> Settings.CHAT_LIST_BANNER_OPACITY.save(60));
        picks.put(Settings.CHAT_LIST_BANNER_ZOOM, () -> Settings.CHAT_LIST_BANNER_ZOOM.save(150));
        return picks;
    }
}
