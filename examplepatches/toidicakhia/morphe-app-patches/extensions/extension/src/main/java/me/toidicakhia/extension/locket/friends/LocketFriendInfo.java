/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.friends;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Captures deserialized Locket User objects (Lyc5) so the Friends list can
 * show the username and UID line and tapping through opens a User Info dialog.
 */
@SuppressWarnings("unused")
public final class LocketFriendInfo {
    private static final String TAG = "LocketFriendInfo";
    private static final int MAX_CACHED_USERS = 1000;

    public static final class UserRecord {
        public final String uid;
        public final String firstName;
        public final String lastName;
        public final String username;
        public final String profilePictureUrl;
        public final String badge;
        public final String celebrity;
        public String originalDisplayName;

        UserRecord(String uid, String firstName, String lastName, String username, String profilePictureUrl,
                String badge, String celebrity) {
            this.uid = uid == null ? "" : uid;
            this.firstName = firstName == null ? "" : firstName;
            this.lastName = lastName == null ? "" : lastName;
            this.username = username == null ? "" : username;
            this.profilePictureUrl = profilePictureUrl == null ? "" : profilePictureUrl;
            this.badge = badge == null ? "" : badge;
            this.celebrity = celebrity == null ? "" : celebrity;
            this.originalDisplayName = displayName();
        }

        public String displayName() {
            String full = (firstName + " " + lastName).trim();
            if (!full.isEmpty()) return full;
            if (!username.isEmpty()) return "@" + username;
            return uid;
        }
    }

    private static final Map<String, UserRecord> BY_UID =
            Collections.synchronizedMap(new LinkedHashMap<String, UserRecord>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, UserRecord> eldest) {
                    return size() > MAX_CACHED_USERS;
                }
            });

    private LocketFriendInfo() {}

    /** Hooked on Lyc5;->c(Lwz3;)Ljava/lang/Object; and Llz3;->D(Ljava/lang/String;)Lmm0;. */
    public static void recordParsedUser(Object parsed) {
        if (parsed == null || LocketSettings.isPaused()) return;
        try {
            if ("km0".equals(parsed.getClass().getName())) {
                recordUser(readObject(parsed, "a"));
            } else {
                recordUser(parsed);
            }
        } catch (Throwable t) {
            LocketLogger.d(TAG, "recordParsedUser skipped: " + t.getMessage());
        }
    }

    public static void recordUser(Object user) {
        if (user == null || LocketSettings.isPaused()) return;
        try {
            String uid = readString(user, "a");
            if (uid == null || uid.isEmpty()) return;
            String first = readString(user, "b");
            String last = readString(user, "c");
            String cls = user.getClass().getName();
            String username;
            String picUrl;
            String badge;
            String celeb;
            if ("g21".equals(cls)) {
                // AuthProfileProjection: a uid, b first, c last, d temp,
                // e deleted, f username, g phone, h profile_picture_url, i birthday.
                username = unwrapFogString(user, "f");
                picUrl = unwrapFogString(user, "h");
                badge = "";
                celeb = "";
            } else {
                // ad5 (FetchedUser): e username, f profile_picture_url, h badge, i celebrity.
                username = unwrapFogString(user, "e");
                picUrl = unwrapFogString(user, "f");
                badge = unwrapFogString(user, "h");
                celeb = unwrapFogString(user, "i");
            }
            UserRecord baseRecord = new UserRecord(uid, first, last, username, picUrl, badge, celeb);
            String originalName = baseRecord.displayName();
            String nickname = LocketFriendExtras.resolveDisplayName(uid, originalName);
            UserRecord record = baseRecord;
            if (nickname != null && !nickname.equals(originalName)) {
                applyDisplayNickname(user, nickname);
                record = new UserRecord(uid, nickname, "", username, picUrl, badge, celeb);
            }
            record.originalDisplayName = originalName;
            BY_UID.put(uid, record);
        } catch (Throwable t) {
            LocketLogger.d(TAG, "recordUser skipped: " + t.getMessage());
        }
    }

    private static void applyDisplayNickname(Object user, String nickname) {
        try {
            Field first = user.getClass().getField("b");
            Field last = user.getClass().getField("c");
            if (first.getType() != String.class || last.getType() != String.class) {
                return;
            }
            first.setAccessible(true);
            last.setAccessible(true);
            first.set(user, nickname);
            last.set(user, "");
        } catch (Throwable ignored) {
        }
    }

    public static java.util.List<UserRecord> exportSnapshot() {
        java.util.List<UserRecord> result = new java.util.ArrayList<>();
        synchronized (BY_UID) {
            for (UserRecord user : BY_UID.values()) {
                UserRecord copy = new UserRecord(user.uid, user.firstName, user.lastName,
                        user.username, user.profilePictureUrl, user.badge, user.celebrity);
                copy.originalDisplayName = user.originalDisplayName;
                result.add(copy);
            }
        }
        return result;
    }

    public static UserRecord findByUid(String uid) {
        return uid == null ? null : BY_UID.get(uid);
    }

    public static UserRecord findByDisplayName(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        String needle = text.trim().toLowerCase(Locale.ROOT);
        synchronized (BY_UID) {
            for (UserRecord u : BY_UID.values()) {
                if (u.displayName().toLowerCase(Locale.ROOT).equals(needle)
                        || (u.originalDisplayName != null
                                && u.originalDisplayName
                                        .toLowerCase(Locale.ROOT)
                                        .equals(needle))
                        || (!u.username.isEmpty()
                                && u.username.toLowerCase(Locale.ROOT).equals(needle))) {
                    return u;
                }
            }
        }
        return null;
    }

    public static void showUserInfoDialog(Activity activity, UserRecord user) {
        if (!LocketUiKit.isActivityAlive(activity) || user == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append(LocketStrings.t("locket.name_s", user.displayName())).append("\n");
        if (user.originalDisplayName != null && !user.originalDisplayName.equals(user.displayName())) {
            sb.append(LocketStrings.t("locket.original_name_s", user.originalDisplayName)).append("\n");
        }
        sb.append(LocketStrings.t("locket.username_s",
                        user.username.isEmpty() ? LocketStrings.t("locket.none") : "@" + user.username))
                .append("\n");
        sb.append(LocketStrings.t("locket.uid_s", user.uid));
        if (!user.badge.isEmpty()) {
            sb.append("\n").append(LocketStrings.t("locket.badge_s", user.badge));
        }
        if (!user.celebrity.isEmpty()) {
            sb.append("\n").append(LocketStrings.t("locket.celebrity_s", user.celebrity));
        }
        if (!user.profilePictureUrl.isEmpty()) {
            sb.append("\n").append(LocketStrings.t("locket.avatar_s", user.profilePictureUrl));
        }
        final String fullInfo = sb.toString();
        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(user.displayName())
                .setMessage(fullInfo)
                .setPositiveButton(LocketStrings.t("locket.copy_uid"),
                        (d, w) -> copy(activity, LocketStrings.t("locket.uid_label"), user.uid))
                .setNeutralButton(LocketStrings.t("locket.copy_at_user"),
                        (d, w) -> copy(activity, LocketStrings.t("locket.username_label"),
                                user.username.isEmpty() ? user.uid : "@" + user.username))
                .setNegativeButton(LocketStrings.t("locket.close"), null);
        LocketUiKit.showIfAlive(activity, builder.create());
    }

    static void copy(Context context, String label, String value) {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, value));
            if (LocketUiKit.shouldShowClipboardToast()) {
                Toast.makeText(context, LocketStrings.t("locket.copied_s", label), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static Object readObject(Object obj, String field) {
        try {
            Field f = obj.getClass().getField(field);
            return f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readString(Object obj, String field) {
        try {
            Field f = obj.getClass().getField(field);
            Object v = f.get(obj);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String unwrapFogString(Object obj, String field) {
        try {
            Field f = obj.getClass().getField(field);
            Object fog = f.get(obj);
            if (fog == null) return "";
            Field val = fog.getClass().getField("a");
            Object inner = val.get(fog);
            return inner == null ? "" : String.valueOf(inner);
        } catch (Throwable ignored) {
            return "";
        }
    }
}
