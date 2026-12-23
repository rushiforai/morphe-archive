package app.x70ny0.extension.opto;

import android.content.SharedPreferences;
import com.magycal.ottmodels.account.MGOTTAccount;
import com.magycal.ottmodels.account.MGOTTAccountProfile;
import com.magycal.ottmodels.account.MGOTTAccountProfileAvatar;
import com.magycal.ottmodels.account.MGOTTAccountProfileRestriction;
import com.magycal.ottmodels.core.MGOTTCoreContent;
import com.magycal.ottmodels.core.MGOTTCorePlaylist;
import com.magycal.ottmodels.core.MGOTTCoreUserContent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

/** Local guest state: profiles, resume positions, favorites, watched flags and metadata. */
public final class GuestProgress {
    private static final String KEY_PROGRESS = "guest_progress_v1";
    private static final String KEY_FAVORITES = "guest_favorites_v1";
    private static final String KEY_WATCHED = "guest_watched_v1";
    private static final String KEY_CONTENT = "guest_content_v1";
    private static final String KEY_PROFILES = "guest_profiles_v1";
    private static final String KEY_ACTIVE_PROFILE = "guest_profile_active_v1";
    private static final String KEY_ACCOUNT = "guest_account_v1";
    private static final String DEFAULT_PROFILE_ID = "guest-profile";
    private static final String DEFAULT_PROFILE_NAME = "Guest";

    private static final String[][] AVATARS = new String[][] {
        {"cf1c538b-dae0-4d2c-a197-4a91446aa958", "1", "https://cfvod.kaltura.com/p/4526593/sp/452659300/thumbnail/entry_id/1_hj89q27k/width/0/height/0/quality/85"},
        {"071804e0-ecf7-451c-b30c-eb9e3b16cd2c", "2", "https://cfvod.kaltura.com/p/4526593/sp/452659300/thumbnail/entry_id/1_ncz36t51/width/0/height/0/quality/85"},
        {"db6860fe-15a5-4be3-872b-3a69b0442121", "3", "https://cfvod.kaltura.com/p/4526593/sp/452659300/thumbnail/entry_id/1_mo4sho2d/width/0/height/0/quality/85"},
        {"84358879-36f7-4b2b-8bf0-295e084e985c", "4", "https://cfvod.kaltura.com/p/4526593/sp/452659300/thumbnail/entry_id/1_ocw9ppdi/width/0/height/0/quality/85"},
        {"f9bac463-9969-4ca7-a3ee-cfedae9d6b21", "5", "https://cfvod.kaltura.com/p/4526593/sp/452659300/thumbnail/entry_id/1_07dytxz5/width/0/height/0/quality/85"},
        {"4ae12cf4-8d13-47a2-bf1b-cd264c7391b6", "6", "https://cfvod.kaltura.com/p/4526593/sp/452659300/thumbnail/entry_id/1_4yjke5zv/width/0/height/0/quality/85"}
    };

    private static final String[][] RESTRICTIONS = new String[][] {
        {"e3573679-333f-4713-ae9c-0c69a939bdb7", "T", "Programas destinados a todos os públicos,", "11"},
        {"ad7b6421-53f1-4277-8ffc-088bdf70634a", "12+", "Não pode ver conteúdos para menores de 12 anos.", "12"},
        {"b58caf0c-5d5a-4d01-b86b-be5596b16900", "16+", "Não pode ver conteúdos para menores de 16 anos.", "16"},
        {"3a49e5c4-264b-44b2-aae6-bb420d4c59da", "18+", "Pode ver todos os conteúdos", "18"}
    };

    private static SharedPreferences sPrefs;
    private static JSONObject sProgress;
    private static JSONObject sFavorites;
    private static JSONObject sWatched;
    private static JSONObject sContent;
    private static JSONObject sProfiles;

    private GuestProgress() {}


    public static synchronized void bind(SharedPreferences prefs) {
        if (prefs == null) return;
        if (sPrefs != prefs) {
            sPrefs = prefs;
            resetDataCaches();
            sProfiles = null;
        }
    }

    private static void resetDataCaches() {
        sProgress = null;
        sFavorites = null;
        sWatched = null;
        sContent = null;
    }

    private static JSONObject load(String key) {
        if (sPrefs == null) return new JSONObject();
        try {
            return new JSONObject(sPrefs.getString(key, "{}"));
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    private static void write(String key, JSONObject value) {
        if (sPrefs == null || value == null) return;
        try {
            sPrefs.edit().putString(key, value.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    private static String defaultRestrictionId() {
        return RESTRICTIONS[RESTRICTIONS.length - 1][0];
    }

    private static String restrictionField(String id, int index) {
        for (String[] row : RESTRICTIONS) {
            if (row[0].equals(id)) return row[index];
        }
        return "";
    }

    private static MGOTTAccountProfileRestriction buildRestriction(String id) {
        String rid = (id == null || id.length() == 0) ? defaultRestrictionId() : id;
        String profileName = restrictionField(rid, 1);
        String message = restrictionField(rid, 2);
        int value = 18;
        try {
            value = Integer.parseInt(restrictionField(rid, 3));
        } catch (Throwable ignored) {
        }
        if (profileName.length() == 0) {
            rid = defaultRestrictionId();
            profileName = restrictionField(rid, 1);
            message = restrictionField(rid, 2);
            value = 18;
        }
        return new MGOTTAccountProfileRestriction(rid, profileName, message, value, true);
    }

    private static JSONObject newDefaultProfileMeta() {
        try {
            JSONObject meta = new JSONObject();
            meta.put("id", DEFAULT_PROFILE_ID);
            meta.put("name", DEFAULT_PROFILE_NAME);
            meta.put("locale", "pt_PT");
            meta.put("audio", "");
            meta.put("subtitle", "");
            meta.put("avatarId", "");
            meta.put("avatarName", "");
            meta.put("avatarUrl", "");
            meta.put("manager", true);
            meta.put("pin", "");
            meta.put("restrictionId", defaultRestrictionId());
            meta.put("order", 0);
            return meta;
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    private static void ensureProfiles() {
        if (sPrefs == null) return;
        if (sProfiles == null) sProfiles = load(KEY_PROFILES);
        if (sProfiles.length() == 0) {
            sProfiles = new JSONObject();
            JSONObject meta = newDefaultProfileMeta();
            try {
                sProfiles.put(DEFAULT_PROFILE_ID, meta);
            } catch (Throwable ignored) {
            }
            write(KEY_PROFILES, sProfiles);
        }
        try {
            // Ensure one manager exists.
            boolean hasManager = false;
            Iterator<String> keys = sProfiles.keys();
            while (keys.hasNext()) {
                JSONObject meta = sProfiles.optJSONObject(keys.next());
                if (meta != null && meta.optBoolean("manager", false)) {
                    hasManager = true;
                    break;
                }
            }
            if (!hasManager && sProfiles.length() > 0) {
                String first = sProfiles.keys().next();
                JSONObject meta = sProfiles.optJSONObject(first);
                if (meta != null) meta.put("manager", true);
                write(KEY_PROFILES, sProfiles);
            }
            String active = sPrefs.getString(KEY_ACTIVE_PROFILE, "");
            if (active == null || active.length() == 0 || !sProfiles.has(active)) {
                active = DEFAULT_PROFILE_ID;
                if (!sProfiles.has(active)) {
                    Iterator<String> it = sProfiles.keys();
                    while (it.hasNext()) {
                        String candidate = it.next();
                        if (sProfiles.optJSONObject(candidate).optBoolean("manager", false)) {
                            active = candidate;
                            break;
                        }
                    }
                }
                if (!sProfiles.has(active) && sProfiles.length() > 0) active = sProfiles.keys().next();
                sPrefs.edit().putString(KEY_ACTIVE_PROFILE, active).apply();
            }
            // Migrate legacy global data to the original default guest profile once.
            if (sProfiles.has(DEFAULT_PROFILE_ID)) {
                migrateLegacy(KEY_PROGRESS);
                migrateLegacy(KEY_FAVORITES);
                migrateLegacy(KEY_WATCHED);
                migrateLegacy(KEY_CONTENT);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void migrateLegacy(String base) {
        try {
            String target = base + "_" + DEFAULT_PROFILE_ID;
            if (sPrefs.contains(base) && !sPrefs.contains(target)) {
                String value = sPrefs.getString(base, null);
                if (value != null) sPrefs.edit().putString(target, value).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static String activeProfileId() {
        if (sPrefs == null) return DEFAULT_PROFILE_ID;
        ensureProfiles();
        String active = sPrefs.getString(KEY_ACTIVE_PROFILE, DEFAULT_PROFILE_ID);
        if (active == null || active.length() == 0 || (sProfiles != null && !sProfiles.has(active))) {
            active = DEFAULT_PROFILE_ID;
        }
        return active;
    }

    private static String pkey(String base) {
        return base + "_" + activeProfileId();
    }

    private static void ensure() {
        if (sPrefs == null) return;
        ensureProfiles();
        if (sProgress == null) sProgress = load(pkey(KEY_PROGRESS));
        if (sFavorites == null) sFavorites = load(pkey(KEY_FAVORITES));
        if (sWatched == null) sWatched = load(pkey(KEY_WATCHED));
        if (sContent == null) sContent = load(pkey(KEY_CONTENT));
    }

    private static void flagProgressUpdated() {
        if (sPrefs == null) return;
        try {
            sPrefs.edit().putBoolean("progressUpdated", true).apply();
        } catch (Throwable ignored) {
        }
    }

    private static JSONObject profileMeta(String id) {
        ensureProfiles();
        if (sProfiles == null || id == null) return null;
        return sProfiles.optJSONObject(id);
    }

    private static String newProfileId() {
        ensureProfiles();
        int n = 1;
        while (sProfiles != null && sProfiles.has("guest-profile-" + n)) n++;
        return "guest-profile-" + n;
    }

    private static void copyProfileToMeta(JSONObject meta, MGOTTAccountProfile profile) {
        if (meta == null || profile == null) return;
        try {
            if (profile.getName() != null) meta.put("name", profile.getName());
            if (profile.getLocale() != null) meta.put("locale", profile.getLocale());
            if (profile.getAudioLanguage() != null) meta.put("audio", profile.getAudioLanguage());
            if (profile.getSubtitleLanguage() != null) meta.put("subtitle", profile.getSubtitleLanguage());
            meta.put("manager", profile.isManager());
            MGOTTAccountProfileAvatar avatar = profile.getAvatar();
            if (avatar != null) {
                if (avatar.getId() != null) meta.put("avatarId", avatar.getId());
                if (avatar.getName() != null) meta.put("avatarName", avatar.getName());
                if (avatar.getUrl() != null) meta.put("avatarUrl", avatar.getUrl());
            }
            MGOTTAccountProfileRestriction rule = profile.getParentalRule();
            if (rule != null && rule.getId() != null && rule.getId().length() > 0) {
                meta.put("restrictionId", rule.getId());
            }
        } catch (Throwable ignored) {
        }
    }

    private static MGOTTAccountProfile buildProfile(String id, JSONObject meta) {
        MGOTTAccountProfile profile = new MGOTTAccountProfile();
        if (meta == null) return profile;
        try {
            profile.setId(id);
            profile.setName(meta.optString("name", ""));
            profile.setLocale(meta.optString("locale", "pt_PT"));
            profile.setAudioLanguage(meta.optString("audio", ""));
            profile.setSubtitleLanguage(meta.optString("subtitle", ""));
            profile.setManager(meta.optBoolean("manager", false));
            String pin = meta.optString("pin", "");
            profile.setPin(pin.length() > 0);
            String avatarId = meta.optString("avatarId", "");
            String avatarUrl = meta.optString("avatarUrl", "");
            if (avatarId.length() > 0 || avatarUrl.length() > 0) {
                profile.setAvatar(new MGOTTAccountProfileAvatar(avatarId, meta.optString("avatarName", ""), avatarUrl));
            }
            String restrictionId = meta.optString("restrictionId", defaultRestrictionId());
            profile.setParentalRule(buildRestriction(restrictionId));
        } catch (Throwable ignored) {
        }
        return profile;
    }

    private static ArrayList<String> sortedProfileIds() {
        ensureProfiles();
        ArrayList<String> ids = new ArrayList<>();
        if (sProfiles == null) return ids;
        try {
            Iterator<String> keys = sProfiles.keys();
            while (keys.hasNext()) ids.add(keys.next());
            Collections.sort(ids, new Comparator<String>() {
                @Override
                public int compare(String a, String b) {
                    JSONObject ma = profileMeta(a);
                    JSONObject mb = profileMeta(b);
                    int oa = ma == null ? 0 : ma.optInt("order", 0);
                    int ob = mb == null ? 0 : mb.optInt("order", 0);
                    if (oa == ob) return a.compareTo(b);
                    return oa < ob ? -1 : 1;
                }
            });
        } catch (Throwable ignored) {
        }
        return ids;
    }

    public static synchronized MGOTTAccount getAccount(SharedPreferences prefs) {
        bind(prefs);
        return getAccount();
    }

    public static synchronized MGOTTAccount getAccount() {
        ensureProfiles();
        MGOTTAccount account = new MGOTTAccount();
        JSONObject acct = load(KEY_ACCOUNT);
        account.setId("guest");
        String name = acct.optString("name", DEFAULT_PROFILE_NAME);
        if (name.length() == 0) name = DEFAULT_PROFILE_NAME;
        account.setName(name);
        account.setUsername("guest");
        account.setEmail(acct.optString("email", ""));
        account.setPhone(acct.optString("phone", ""));
        account.setCompleted(true);
        account.setPremium(true);
        LinkedList<MGOTTAccountProfile> profiles = new LinkedList<>();
        for (String id : sortedProfileIds()) {
            profiles.add(buildProfile(id, profileMeta(id)));
        }
        account.setProfiles(profiles);
        HashMap<String, Object> extra = new HashMap<>();
        extra.put("userLocation", "PT");
        account.setExtraParameters(extra);
        return account;
    }

    public static synchronized MGOTTAccountProfile getProfile(SharedPreferences prefs) {
        bind(prefs);
        return getProfile();
    }

    public static synchronized MGOTTAccountProfile getProfile() {
        ensureProfiles();
        String id = activeProfileId();
        JSONObject meta = profileMeta(id);
        if (meta == null) {
            meta = newDefaultProfileMeta();
            try {
                meta.put("id", id);
                if (sProfiles != null) sProfiles.put(id, meta);
                write(KEY_PROFILES, sProfiles);
            } catch (Throwable ignored) {
            }
        }
        return buildProfile(id, meta);
    }

    public static synchronized MGOTTAccountProfile getProfileById(SharedPreferences prefs, String id) {
        bind(prefs);
        return getProfileById(id);
    }

    public static synchronized MGOTTAccountProfile getProfileById(String id) {
        ensureProfiles();
        if (id == null || id.length() == 0) id = activeProfileId();
        JSONObject meta = profileMeta(id);
        if (meta == null) return getProfile();
        return buildProfile(id, meta);
    }

    public static synchronized MGOTTAccountProfile getProfileFromMap(HashMap map) {
        String id = null;
        if (map != null) {
            Object idObj = map.get("id");
            if (idObj != null) id = idObj.toString();
        }
        return getProfileById(id);
    }

    public static synchronized void activateProfile(SharedPreferences prefs, MGOTTAccountProfile profile) {
        bind(prefs);
        if (profile == null || profile.getId() == null || profile.getId().length() == 0) return;
        ensureProfiles();
        try {
            String id = profile.getId();
            if (sProfiles != null && sProfiles.has(id)) {
                sPrefs.edit().putString(KEY_ACTIVE_PROFILE, id).apply();
                resetDataCaches();
                ensure();
            }
        } catch (Throwable ignored) {
        }
    }

    public static synchronized HashMap getAvatarsMap() {
        HashMap map = new HashMap();
        ArrayList<MGOTTAccountProfileAvatar> list = new ArrayList<>();
        for (String[] row : AVATARS) {
            list.add(new MGOTTAccountProfileAvatar(row[0], row[1], row[2]));
        }
        map.put("General Avatars", list);
        return map;
    }

    public static synchronized List getRestrictions() {
        ArrayList<MGOTTAccountProfileRestriction> list = new ArrayList<>();
        for (String[] row : RESTRICTIONS) {
            int value = 18;
            try { value = Integer.parseInt(row[3]); } catch (Throwable ignored) {}
            list.add(new MGOTTAccountProfileRestriction(row[0], row[1], row[2], value, false));
        }
        return list;
    }

    public static synchronized boolean switchProfile(HashMap map) {
        if (map == null || sPrefs == null) return false;
        ensureProfiles();
        Object idObj = map.get("id");
        String id = idObj == null ? "" : idObj.toString();
        if (id.length() == 0) return false;
        JSONObject meta = profileMeta(id);
        if (meta == null) return false;
        Object codeObj = map.get("code");
        String code = codeObj == null ? "" : codeObj.toString();
        String pin = meta.optString("pin", "");
        if (pin.length() > 0 && !pin.equals(code)) return false;
        sPrefs.edit().putString(KEY_ACTIVE_PROFILE, id).putBoolean("isUserSelected", true).apply();
        resetDataCaches();
        ensure();
        return true;
    }

    public static synchronized MGOTTAccountProfile createProfile(HashMap map) {
        ensureProfiles();
        if (sPrefs == null) return null;
        MGOTTAccountProfile incoming = map == null ? null : (MGOTTAccountProfile) map.get("profile");
        String id = newProfileId();
        JSONObject meta = new JSONObject();
        try {
            int order = sProfiles == null ? 0 : sProfiles.length();
            meta.put("id", id);
            meta.put("name", incoming != null && incoming.getName() != null ? incoming.getName() : "Profile");
            meta.put("locale", incoming != null && incoming.getLocale() != null && incoming.getLocale().length() > 0 ? incoming.getLocale() : "pt_PT");
            meta.put("audio", incoming != null && incoming.getAudioLanguage() != null ? incoming.getAudioLanguage() : "");
            meta.put("subtitle", incoming != null && incoming.getSubtitleLanguage() != null ? incoming.getSubtitleLanguage() : "");
            meta.put("avatarId", "");
            meta.put("avatarName", "");
            meta.put("avatarUrl", "");
            meta.put("manager", false);
            meta.put("pin", "");
            meta.put("restrictionId", defaultRestrictionId());
            meta.put("order", order);
            if (incoming != null) {
                MGOTTAccountProfileAvatar avatar = incoming.getAvatar();
                if (avatar != null) {
                    if (avatar.getId() != null) meta.put("avatarId", avatar.getId());
                    if (avatar.getName() != null) meta.put("avatarName", avatar.getName());
                    if (avatar.getUrl() != null) meta.put("avatarUrl", avatar.getUrl());
                }
                MGOTTAccountProfileRestriction rule = incoming.getParentalRule();
                if (rule != null && rule.getId() != null && rule.getId().length() > 0) meta.put("restrictionId", rule.getId());
            }
            sProfiles.put(id, meta);
            write(KEY_PROFILES, sProfiles);
            sPrefs.edit().putBoolean("isUserSelected", true).apply();
        } catch (Throwable ignored) {
        }
        return buildProfile(id, meta);
    }

    public static synchronized MGOTTAccountProfile updateProfile(HashMap map) {
        ensureProfiles();
        if (sPrefs == null || map == null) return null;
        MGOTTAccountProfile incoming = (MGOTTAccountProfile) map.get("profile");
        if (incoming == null) return getProfile();
        String id = incoming.getId();
        if (id == null || id.length() == 0) id = activeProfileId();
        JSONObject meta = profileMeta(id);
        if (meta == null) return incoming;
        try {
            copyProfileToMeta(meta, incoming);
            sProfiles.put(id, meta);
            write(KEY_PROFILES, sProfiles);
        } catch (Throwable ignored) {
        }
        return buildProfile(id, meta);
    }

    public static synchronized MGOTTAccountProfile updateAvatar(HashMap map) {
        ensureProfiles();
        if (sPrefs == null || map == null) return null;
        Object idObj = map.get("id");
        String id = idObj == null ? activeProfileId() : idObj.toString();
        JSONObject meta = profileMeta(id);
        if (meta == null) return getProfile();
        Object aidObj = map.get("avatarId");
        String avatarId = aidObj == null ? "" : aidObj.toString();
        try {
            if (avatarId.length() == 0) {
                meta.put("avatarId", "");
                meta.put("avatarName", "");
                meta.put("avatarUrl", "");
            } else {
                for (String[] row : AVATARS) {
                    if (row[0].equals(avatarId)) {
                        meta.put("avatarId", row[0]);
                        meta.put("avatarName", row[1]);
                        meta.put("avatarUrl", row[2]);
                        break;
                    }
                }
            }
            sProfiles.put(id, meta);
            write(KEY_PROFILES, sProfiles);
        } catch (Throwable ignored) {
        }
        return buildProfile(id, meta);
    }

    public static synchronized MGOTTAccountProfile updatePin(HashMap map) {
        ensureProfiles();
        if (sPrefs == null || map == null) return null;
        MGOTTAccountProfile profile = (MGOTTAccountProfile) map.get("profile");
        String id = (profile != null && profile.getId() != null && profile.getId().length() > 0) ? profile.getId() : activeProfileId();
        JSONObject meta = profileMeta(id);
        if (meta == null) return getProfile();
        try {
            Object delObj = map.get("delete");
            boolean delete = delObj != null && Boolean.TRUE.equals(delObj);
            if (delete) {
                meta.put("pin", "");
            } else {
                Object codeObj = map.get("code");
                Object passObj = map.get("password");
                String pin = (codeObj != null) ? codeObj.toString() : "";
                if (pin.length() == 0 && passObj != null) pin = passObj.toString();
                meta.put("pin", pin);
            }
            sProfiles.put(id, meta);
            write(KEY_PROFILES, sProfiles);
        } catch (Throwable ignored) {
        }
        return buildProfile(id, meta);
    }

    public static synchronized boolean validatePin(HashMap map) {
        ensureProfiles();
        if (sPrefs == null) return true;
        MGOTTAccountProfile profile = map == null ? null : (MGOTTAccountProfile) map.get("profile");
        String id = (profile != null && profile.getId() != null && profile.getId().length() > 0) ? profile.getId() : activeProfileId();
        JSONObject meta = profileMeta(id);
        if (meta == null) return true;
        String pin = meta.optString("pin", "");
        if (pin.length() == 0) return true;
        Object codeObj = map == null ? null : map.get("code");
        String code = codeObj == null ? "" : codeObj.toString();
        return pin.equals(code);
    }

    public static synchronized MGOTTAccountProfile enableRestriction(HashMap map) {
        ensureProfiles();
        if (sPrefs == null || map == null) return null;
        MGOTTAccountProfile profile = (MGOTTAccountProfile) map.get("profile");
        String id = (profile != null && profile.getId() != null && profile.getId().length() > 0) ? profile.getId() : activeProfileId();
        JSONObject meta = profileMeta(id);
        if (meta == null) return getProfile();
        try {
            Object ruleObj = map.get("id");
            String ruleId = ruleObj == null ? "" : ruleObj.toString();
            if (ruleId.length() == 0) ruleId = defaultRestrictionId();
            // Validate rule id against known restrictions.
            if (restrictionField(ruleId, 1).length() == 0) ruleId = defaultRestrictionId();
            meta.put("restrictionId", ruleId);
            sProfiles.put(id, meta);
            write(KEY_PROFILES, sProfiles);
        } catch (Throwable ignored) {
        }
        return buildProfile(id, meta);
    }

    public static synchronized void disableRestriction() {
        ensureProfiles();
        if (sPrefs == null) return;
        String id = activeProfileId();
        JSONObject meta = profileMeta(id);
        if (meta == null) return;
        try {
            meta.put("restrictionId", defaultRestrictionId());
            sProfiles.put(id, meta);
            write(KEY_PROFILES, sProfiles);
        } catch (Throwable ignored) {
        }
    }

    public static synchronized boolean deleteProfile(HashMap map) {
        ensureProfiles();
        if (sPrefs == null || map == null) return false;
        MGOTTAccountProfile profile = (MGOTTAccountProfile) map.get("profile");
        String id = (profile != null && profile.getId() != null && profile.getId().length() > 0) ? profile.getId() : "";
        if (id.length() == 0) return false;
        JSONObject meta = profileMeta(id);
        if (meta == null) return false;
        if (meta.optBoolean("manager", false)) return false;
        if (sProfiles.length() <= 1) return false;
        try {
            sProfiles.remove(id);
            SharedPreferences.Editor editor = sPrefs.edit();
            for (String base : new String[] {KEY_PROGRESS, KEY_FAVORITES, KEY_WATCHED, KEY_CONTENT}) {
                editor.remove(base + "_" + id);
            }
            String active = sPrefs.getString(KEY_ACTIVE_PROFILE, "");
            if (id.equals(active)) {
                String next = DEFAULT_PROFILE_ID;
                if (!sProfiles.has(next)) {
                    Iterator<String> it = sProfiles.keys();
                    while (it.hasNext()) {
                        String candidate = it.next();
                        JSONObject candidateMeta = sProfiles.optJSONObject(candidate);
                        if (candidateMeta != null && candidateMeta.optBoolean("manager", false)) {
                            next = candidate;
                            break;
                        }
                    }
                }
                if (!sProfiles.has(next) && sProfiles.length() > 0) next = sProfiles.keys().next();
                editor.putString(KEY_ACTIVE_PROFILE, next);
            }
            editor.apply();
            write(KEY_PROFILES, sProfiles);
            resetDataCaches();
            ensure();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static synchronized MGOTTAccount updateAccountInfo(HashMap map) {
        if (sPrefs == null || map == null) return getAccount();
        MGOTTAccount incoming = (MGOTTAccount) map.get("account");
        if (incoming != null) {
            JSONObject acct = load(KEY_ACCOUNT);
            try {
                if (incoming.getName() != null) acct.put("name", incoming.getName());
                if (incoming.getEmail() != null) acct.put("email", incoming.getEmail());
                if (incoming.getPhone() != null) acct.put("phone", incoming.getPhone());
                write(KEY_ACCOUNT, acct);
            } catch (Throwable ignored) {
            }
        }
        return getAccount();
    }

    public static synchronized void save(SharedPreferences prefs, float seconds, String itemId) {
        bind(prefs);
        if (itemId == null || itemId.length() == 0 || seconds <= 0.0f) return;
        ensure();
        if (sProgress == null) return;
        try {
            long position = (long) Math.floor(seconds);
            boolean finished = false;
            if (sWatched != null) {
                JSONObject meta = sContent == null ? null : sContent.optJSONObject(itemId);
                if (meta != null) {
                    int duration = meta.optInt("duration", 0);
                    if (duration > 0 && position >= Math.max(1, duration - 5)) finished = true;
                }
            }
            if (finished && sWatched != null) {
                sWatched.put(itemId, true);
                sProgress.remove(itemId);
                write(pkey(KEY_WATCHED), sWatched);
            } else {
                if (sWatched != null) sWatched.remove(itemId);
                sProgress.put(itemId, position);
                write(pkey(KEY_WATCHED), sWatched);
            }
            write(pkey(KEY_PROGRESS), sProgress);
            flagProgressUpdated();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void removeProgress(SharedPreferences prefs, String itemId) {
        bind(prefs);
        if (itemId == null || itemId.length() == 0) return;
        ensure();
        try {
            if (sProgress != null) {
                sProgress.remove(itemId);
                write(pkey(KEY_PROGRESS), sProgress);
            }
            flagProgressUpdated();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void removeProgressFromMap(HashMap map) {
        if (map == null) return;
        Object id = map.get("id");
        if (id != null) removeProgress(sPrefs, id.toString());
    }

    public static synchronized long getSeconds(SharedPreferences prefs, String itemId) {
        bind(prefs);
        if (itemId == null || itemId.length() == 0) return 0L;
        ensure();
        try {
            if (sWatched != null && sWatched.optBoolean(itemId, false)) return 0L;
            return Math.max(0L, sProgress.optLong(itemId, 0L));
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static synchronized void addFavorite(SharedPreferences prefs, String itemId) {
        bind(prefs);
        if (itemId == null || itemId.length() == 0) return;
        ensure();
        try {
            sFavorites.put(itemId, true);
            write(pkey(KEY_FAVORITES), sFavorites);
            flagProgressUpdated();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void removeFavorite(SharedPreferences prefs, String itemId) {
        bind(prefs);
        if (itemId == null || itemId.length() == 0) return;
        ensure();
        try {
            sFavorites.remove(itemId);
            write(pkey(KEY_FAVORITES), sFavorites);
            flagProgressUpdated();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized boolean isFavorite(SharedPreferences prefs, String itemId) {
        bind(prefs);
        if (itemId == null || itemId.length() == 0) return false;
        ensure();
        return sFavorites.optBoolean(itemId, false);
    }

    public static synchronized void markWatched(SharedPreferences prefs, String itemId) {
        bind(prefs);
        if (itemId == null || itemId.length() == 0) return;
        ensure();
        try {
            sWatched.put(itemId, true);
            sProgress.remove(itemId);
            write(pkey(KEY_WATCHED), sWatched);
            write(pkey(KEY_PROGRESS), sProgress);
            flagProgressUpdated();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized boolean isWatched(SharedPreferences prefs, String itemId) {
        bind(prefs);
        if (itemId == null || itemId.length() == 0) return false;
        ensure();
        return sWatched.optBoolean(itemId, false);
    }

    public static synchronized void rememberContent(SharedPreferences prefs, MGOTTCoreContent content) {
        bind(prefs);
        if (content == null) return;
        String id = content.getId();
        if (id == null || id.length() == 0) return;
        ensure();
        if (sContent == null) return;
        try {
            JSONObject existing = sContent.optJSONObject(id);
            JSONObject meta = existing == null ? new JSONObject() : existing;
            meta.put("id", id);
            String title = content.getTitle();
            if (title != null) meta.put("title", title);
            int duration = content.getDuration();
            if (duration > 0) meta.put("duration", duration);
            String mediaId = content.getMediaId();
            if (mediaId != null) meta.put("mediaId", mediaId);
            String contentType = content.getContentType() == null ? "episode" : content.getContentType().getValue();
            meta.put("content", contentType);
            meta.put("premium", content.isPremium());
            if (content.getActionType() != null) meta.put("actionType", content.getActionType().getValue());
            if (content.getActionValue() != null) meta.put("actionValue", content.getActionValue());
            JSONObject images = new JSONObject();
            HashMap<MGOTTCoreContent.ImageType, String> map = content.getImages();
            if (map != null) {
                for (HashMap.Entry<MGOTTCoreContent.ImageType, String> e : map.entrySet()) {
                    if (e.getKey() != null && e.getValue() != null) images.put(e.getKey().getValue(), e.getValue());
                }
            }
            meta.put("images", images);
            HashMap<String, Object> extra = content.getExtraParameters();
            if (extra != null && extra.get("reference") != null) meta.put("reference", extra.get("reference").toString());
            sContent.put(id, meta);
            write(pkey(KEY_CONTENT), sContent);
        } catch (Throwable ignored) {
        }
    }

    private static MGOTTCoreContent buildContent(JSONObject meta, String actionOverride) {
        try {
            String id = meta.optString("id", "");
            if (id.length() == 0) return null;
            MGOTTCoreContent c = new MGOTTCoreContent();
            c.setId(id);
            c.setTitle(meta.optString("title", ""));
            c.setShortDescription("");
            int duration = meta.optInt("duration", 0);
            if (duration > 0) c.setDuration(duration);
            String mediaId = meta.optString("mediaId", "");
            if (mediaId.length() > 0) c.setMediaId(mediaId);
            String contentType = meta.optString("content", "episode");
            c.setContent(contentType);
            String action = actionOverride;
            if (action == null || action.length() == 0) {
                action = meta.optString("actionType", "");
                if (action.length() == 0 || "unknown".equalsIgnoreCase(action)) {
                    action = ("series".equalsIgnoreCase(contentType) || "movie".equalsIgnoreCase(contentType)) ? "detail" : "detail";
                }
            }
            c.setAction(action);
            String actionValue = meta.optString("actionValue", "");
            if (actionValue.length() > 0) c.setActionValue(actionValue);
            c.setPremium(meta.optBoolean("premium", false));
            JSONObject images = meta.optJSONObject("images");
            HashMap<MGOTTCoreContent.ImageType, String> map = new HashMap<>();
            if (images != null) {
                Iterator<String> keys = images.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    MGOTTCoreContent.ImageType type = MGOTTCoreContent.ImageType.unknown;
                    for (MGOTTCoreContent.ImageType t : MGOTTCoreContent.ImageType.values()) {
                        if (t.getValue().equalsIgnoreCase(key)) { type = t; break; }
                    }
                    map.put(type, images.optString(key));
                }
            }
            c.setImages(map);
            HashMap<String, Object> extra = new HashMap<>();
            String reference = meta.optString("reference", "");
            if (reference.length() > 0) extra.put("reference", reference);
            c.setExtraParameters(extra);
            c.setUserContent(new MGOTTCoreUserContent());
            return c;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static synchronized void injectHomeRails(SharedPreferences prefs, List rails) {
        bind(prefs);
        if (rails == null) return;
        ensure();
        if (sProgress == null || sFavorites == null || sWatched == null || sContent == null) return;
        try {
            ArrayList<MGOTTCoreContent> favorites = new ArrayList<>();
            ArrayList<MGOTTCoreContent> continueWatching = new ArrayList<>();
            ArrayList<String> continueIds = new ArrayList<>();
            Iterator<String> pkeys = sProgress.keys();
            while (pkeys.hasNext()) {
                String id = pkeys.next();
                if (sProgress.optLong(id, 0L) <= 0L || sWatched.optBoolean(id, false)) continue;
                continueIds.add(id);
            }
            Collections.sort(continueIds, new Comparator<String>() {
                @Override
                public int compare(String a, String b) {
                    long pa = sProgress.optLong(a, 0L);
                    long pb = sProgress.optLong(b, 0L);
                    return pa == pb ? a.compareTo(b) : (pb < pa ? -1 : 1);
                }
            });
            for (String id : continueIds) {
                JSONObject meta = sContent.optJSONObject(id);
                if (meta == null) continue;
                MGOTTCoreContent c = buildContent(meta, "vod");
                if (c != null) continueWatching.add(c);
            }
            Iterator<String> fkeys = sFavorites.keys();
            while (fkeys.hasNext()) {
                String id = fkeys.next();
                if (!sFavorites.optBoolean(id, false)) continue;
                JSONObject meta = sContent.optJSONObject(id);
                if (meta == null) continue;
                MGOTTCoreContent c = buildContent(meta, "detail");
                if (c != null) favorites.add(c);
            }
            for (Iterator it = rails.iterator(); it.hasNext();) {
                Object o = it.next();
                if (!(o instanceof MGOTTCorePlaylist)) continue;
                String rid = ((MGOTTCorePlaylist) o).getId();
                if ("guest_continue_watching".equals(rid) || "guest_favorites".equals(rid)) it.remove();
            }
            int position = rails.size() > 1 ? 1 : rails.size();
            if (!continueWatching.isEmpty()) {
                rails.add(position++, new MGOTTCorePlaylist("guest_continue_watching", "Continuar a ver", true, continueWatching, null, true, "list", "", "poster", true));
            }
            if (!favorites.isEmpty()) {
                rails.add(position, new MGOTTCorePlaylist("guest_favorites", "A Minha Lista", false, favorites, null, true, "list", "", "poster", true));
            }
        } catch (Throwable ignored) {
        }
    }

    public static synchronized MGOTTCoreUserContent applyUserContent(MGOTTCoreUserContent userContent, String itemId) {
        if (sPrefs == null || itemId == null || itemId.length() == 0) return userContent;
        ensure();
        if (sProgress == null || sFavorites == null || sWatched == null) return userContent;
        boolean fav = sFavorites.optBoolean(itemId, false);
        boolean watched = sWatched.optBoolean(itemId, false);
        long progress = sProgress.optLong(itemId, 0L);
        if (!fav && !watched && progress <= 0L) return userContent;
        if (userContent == null) userContent = new MGOTTCoreUserContent();
        if (fav) userContent.setOnWatchlist(true);
        if (watched) {
            userContent.setHasWatched(true);
        } else if (progress > 0L) {
            userContent.setProgress((int) progress);
            userContent.setContinueWatching(true);
        }
        return userContent;
    }

    /**
     * Player hook. Returns the start position to use: the server one when it is set, else the
     * locally saved one. Also records the content metadata for the local home rails.
     */
    public static Long resumePosition(SharedPreferences prefs, MGOTTCoreContent content, Long current) {
        Long result = current;
        try {
            if (content != null && (current == null || current.longValue() <= 0L)) {
                long seconds = getSeconds(prefs, content.getId());
                if (seconds > 0L) result = Long.valueOf(seconds);
            }
        } catch (Throwable ignored) {
        }
        rememberContent(prefs, content);
        return result;
    }
}
