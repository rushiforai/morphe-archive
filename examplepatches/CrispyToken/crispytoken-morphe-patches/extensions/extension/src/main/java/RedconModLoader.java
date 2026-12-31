import android.content.Context;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RedconModLoader {
    private static final String TAG = "RedconModLoader";
    private static final byte SCENE_ITEM_VISUAL = 95; // 0x5F in 2.3.2
    private static final int[] DEFAULT_FAMILY_ICONS = {45, 65, 61, 57, 41, 49, 53};

    /**
     * Name of the isolated save file used while the mod loader is active.
     * MUST stay in sync with the const-string values baked into fortModsPatch
     * (RedconPatches.kt) — the reader/writer filename redirects hardcode it.
     */
    public static final String MODDED_SAVE_NAME = "1_modded";

    private static final IdentityHashMap<y8, String> FORT_IDS = new IdentityHashMap<y8, String>();
    private static final HashMap<String, y8> FORTS_BY_ID = new HashMap<String, y8>();
    private static final HashMap<Long, Short> CUSTOM_SPRITE_DEF_CACHE = new HashMap<Long, Short>();

    // Save-fort replay state — captured by the q3/b.O hook (before the fort
    // section is consumed) and consumed once by replaySavedForts() at the end
    // of onGameDataLoaded, when the object table and mod additions are ready.
    // PUBLIC: the smali capture in q3/b writes these from game code — private
    // fields would throw IllegalAccessError at the sput (learned the hard way).
    public static m4 sSavedStream;
    public static int sSavedPos = -1;
    public static be[] sSavedCatalog;

    private static PrintWriter sLogWriter;
    private static boolean sInitialized = false;

    private static final class RoomOverride {
        byte x, y;
        short roomGid, level, flags, extra;
    }

    private static final class TowerOverride {
        short slot, towerGid;
    }

    private static final class TurretMount {
        short x, y;
    }

    private static final class SilhouettePiece {
        short rect = 16;
        short w = 128, h = 128;
        float x = 0f, y = 0f, sx = 1f, sy = 1f, rot = 0f;
        int z = -500;
        int color = 0xFFFFFFFF;
    }

    private static final class FortOverride {
        String modName;
        String targetId;
        boolean newPlayerFort;
        int parentFamily = -1;
        short price = 0;
        boolean hasIcon;
        short iconId = 48;
        String description = "Custom Modded Layout";
        int assignedGid = 0;

        boolean hasCopySceneFrom;
        String copySceneFrom;

        boolean autoSilhouette;
        boolean replaceSilhouette;
        final List<SilhouettePiece> silhouettePieces = new ArrayList<SilhouettePiece>();

        boolean hasName;
        String name;
        boolean hasHp;
        short maxHp;
        boolean hasSoldiers;
        short soldiers;
        boolean hasAmmo;
        short ammo;
        boolean hasPower;
        short power;

        boolean hasGrid;
        int gridW, gridH;
        byte[] gridCells;

        boolean hasOriginX;
        int originX;
        boolean hasOriginY;
        int originY;

        boolean hasTurretMounts;
        final List<TurretMount> turretMounts = new ArrayList<TurretMount>();

        boolean hasRooms;
        final List<RoomOverride> rooms = new ArrayList<RoomOverride>();

        boolean hasTowers;
        final List<TowerOverride> towers = new ArrayList<TowerOverride>();

        boolean hasPerks;
        final short[] perks = new short[4];
    }

    // Hook 1: called from y8.readDatum(Log) right after reading the fort ID string
    public static void onFortId(y8 fort, String id) {
        if (fort != null && id != null && id.length() > 0) {
            FORT_IDS.put(fort, id);
            FORTS_BY_ID.put(id, fort);
        }
    }

    // Hook 2: called from dc.p() right after l6.b = fVarArr;
    public static void onGameDataLoaded() {
        if (sInitialized) return;
        sInitialized = true;
        try {
            runModLoader();
            // Mods are now registered in the catalog + object table — the saved
            // fort section (captured by the q3/b.O hook) can be re-read for real.
            replaySavedForts();
        } catch (Throwable t) {
            log("[ERROR] Unhandled exception in RedconModLoader: " + t);
            Log.e(TAG, "Unhandled exception in RedconModLoader", t);
        } finally {
            if (sLogWriter != null) {
                sLogWriter.flush();
                sLogWriter.close();
                sLogWriter = null;
            }
        }
    }

    /**
     * Replays the campaign's saved-fort section once the global object table
     * and mod additions are ready (called at the end of onGameDataLoaded).
     *
     * The fort-load hook in o4.Z runs BEFORE the object table (l6.b) is
     * stored (smali 2890) and before mods are applied, so its first pass
     * cannot resolve fort objects — it consumes the section via
     * loadSavedForts and discards every entry, while capturing the stream,
     * position, and catalog. This method rewinds the stream to the captured
     * position and re-runs loadSavedForts — now with the table populated and
     * modded forts registered — so saved forts (vanilla AND modded) actually
     * load into memory. One-shot; never throws.
     */
    public static void replaySavedForts() {
        if (sSavedStream == null || sSavedPos < 0) return;
        try {
            sSavedStream.b = sSavedPos; // rewind to the fort-section start
            loadSavedForts(sSavedCatalog, sSavedStream);
        } catch (Throwable t) {
            log("[ERROR] Saved-fort replay failed: " + t);
        } finally {
            sSavedStream = null;
            sSavedPos = -1;
            sSavedCatalog = null;
        }
    }

    private static void log(String msg) {
        Log.i(TAG, msg);
        if (sLogWriter != null) {
            sLogWriter.println("[RedconModLoader] " + msg);
            sLogWriter.flush();
        }
    }

    private static File resolveModsDir() {
        Context ctx = mojo.Platform.K;
        if (ctx == null) ctx = ra.a;
        File base = null;
        if (ctx != null) {
            try {
                File[] mediaDirs = ctx.getExternalMediaDirs();
                if (mediaDirs != null) {
                    for (int i = 0; i < mediaDirs.length; i++) {
                        if (mediaDirs[i] != null) {
                            base = mediaDirs[i];
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {}
            if (base == null) base = ctx.getExternalFilesDir(null);
            if (base == null) base = ctx.getFilesDir();
        }
        if (base == null) {
            // Base-game port: last-resort fallback points at the BASE game's package
            // (upstream REDMOD used net.hexage.redmod here). In practice this branch is
            // unreachable on-device: mojo.Platform.K / ra.a provide the Context and
            // getExternalMediaDirs() resolves /Android/media/<this package>/mods/.
            base = new File("/sdcard/Android/media/net.hexage.redcon");
        }
        File modsDir = new File(base, "mods");
        if (!modsDir.exists()) modsDir.mkdirs();
        return modsDir;
    }

    /**
     * The isolated save file name used by the save-isolation hooks. Single
     * source of truth shared by the loader and the patch-level hooks (every
     * patch in this repo isolates saves via `applySaveIsolation()`).
     */
    public static String moddedSaveName() {
        return MODDED_SAVE_NAME;
    }

    /**
     * One-time vanilla-save migration (save isolation).
     *
     * The vanilla game keeps a single save in internal storage
     * (/data/data/<pkg>/files/1, legacy fallback "0"). A save referencing
     * mod-added forts is unparseable by vanilla — and vanilla's failure mode
     * is destructive: the orphan-fort NPE is swallowed by m3/b.l()'s
     * catch(Exception), the campaign resets, and the periodic autosave then
     * overwrites the original file.
     *
     * To make removing ANY patch always safe, the patch redirects
     * all save reads/writes to a separate file and this routine seeds it with
     * a raw copy of the vanilla save — once, before the first redirected read
     * (called at the very top of m3/b.l()). The on-disk cipher is
     * slot-independent (Platform.Y(bytes, length)), so a raw byte copy is a
     * valid save. Idempotent: no-op once the target exists. Never throws — a
     * migration failure only means the modded session starts fresh; the
     * vanilla save is never touched here.
     */
    public static void migrateSaveIfAbsent() {
        try {
            Context ctx = mojo.Platform.K;
            if (ctx == null) ctx = ra.a;
            if (ctx == null) {
                log("save migration: no context yet; skipping");
                return;
            }
            File dir = ctx.getFilesDir();
            if (dir == null) {
                log("save migration: files dir unavailable; skipping");
                return;
            }
            File marker = new File(dir, ".modded-v2");
            File target = new File(dir, MODDED_SAVE_NAME);
            File src = new File(dir, "1");
            if (!src.exists()) src = new File(dir, "0"); // legacy fallback slot
            if (target.exists()) {
                if (!marker.exists()) {
                    // The modded save predates the fort-load fix (v1.4.0 wrote
                    // husks: fort data was discarded at load and never made it
                    // into the save). Re-seed from the vanilla save when one is
                    // available so builds recover automatically. The marker
                    // (internal storage — not player-writable) keeps this from
                    // re-firing and overwriting legitimate modded progress.
                    if (src.exists()) {
                        copyFile(src, target);
                        log("save migration: pre-fix modded save detected — " +
                            "re-seeded '" + target.getName() + "' from '" + src.getName() + "'");
                    } else {
                        log("save migration: pre-fix modded save kept (no vanilla save to re-seed from)");
                    }
                    marker.createNewFile();
                }
                return;
            }
            if (!src.exists()) {
                log("save migration: no vanilla save found; modded session starts fresh");
                marker.createNewFile();
                return;
            }
            copyFile(src, target);
            log("save migration: copied '" + src.getName() + "' -> '" + target.getName() + "'");
            marker.createNewFile();
        } catch (Throwable t) {
            log("save migration FAILED (vanilla save untouched): " + t);
        }
    }

    private static void copyFile(File src, File dst) throws Exception {
        FileInputStream in = new FileInputStream(src);
        try {
            FileOutputStream out = new FileOutputStream(dst);
            try {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            } finally {
                out.close();
            }
        } finally {
            in.close();
        }
    }

    private static String readTextFile(File f) throws Exception {
        FileInputStream fis = new FileInputStream(f);
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(fis, "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            String s = sb.toString();
            if (s.length() > 0 && s.charAt(0) == '\uFEFF') {
                s = s.substring(1);
            }
            return s;
        } finally {
            fis.close();
        }
    }

    private static int parseGid(Object val) {
        if (val instanceof Number) return ((Number) val).intValue();
        if (val instanceof String) return RedconGids.resolve((String) val);
        return 0;
    }

    private static int parseHexColor(Object val, int fallback) {
        if (val instanceof Number) {
            return 0xFF000000 | (((Number) val).intValue() & 0xFFFFFF);
        }
        if (val instanceof String) {
            String s = ((String) val).trim();
            if (s.startsWith("#")) s = s.substring(1);
            else if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
            if (s.length() == 6) {
                try {
                    return 0xFF000000 | (Integer.parseInt(s, 16) & 0xFFFFFF);
                } catch (Exception ignored) {}
            }
        }
        return fallback;
    }

    private static byte charToCellType(char c) {
        switch (c) {
            case 'U': case 'u': case '1': return 1;
            case 'W': case 'w': case '2': return 2;
            case 'Y': case 'y': case '3': return 3;
            case 'S': case 's': case '4': return 4;
            default: return 0;
        }
    }

    private static short defaultFamilyIcon(int family) {
        if (family >= 0 && family < DEFAULT_FAMILY_ICONS.length) {
            return (short) DEFAULT_FAMILY_ICONS[family];
        }
        return 45;
    }

    private static FortOverride parseFortFile(String modName, File file) {
        try {
            JSONObject root = new JSONObject(readTextFile(file));
            FortOverride ov = new FortOverride();
            ov.modName = modName;
            ov.newPlayerFort = root.optBoolean("new_player_fort", false);
            ov.targetId = root.has("target") ? root.optString("target", "") : root.optString("id", "");
            if (ov.targetId.length() == 0) {
                log("  [ERROR] Missing target/id in " + file.getName());
                return null;
            }
            if (root.has("parent_family")) ov.parentFamily = root.optInt("parent_family", -1);
            if (root.has("price")) ov.price = (short) root.optInt("price", 0);
            if (root.has("icon")) {
                ov.hasIcon = true;
                int rawIcon = root.optInt("icon", 48);
                // Fort emblem IDs (44..71 in v1.3.0 docs/editor) shifted by -3 in v2.2.0 (41..68)
                if (rawIcon >= 44 && rawIcon <= 71) rawIcon -= 3;
                ov.iconId = (short) rawIcon;
            }
            if (root.has("description")) ov.description = root.optString("description", ov.description);
            if (root.has("copy_scene_from")) {
                ov.hasCopySceneFrom = true;
                ov.copySceneFrom = root.optString("copy_scene_from", "");
            } else if (root.has("swap_with")) {
                ov.hasCopySceneFrom = true;
                ov.copySceneFrom = root.optString("swap_with", "");
            }
            ov.autoSilhouette = root.optBoolean("auto_silhouette", false);
            ov.replaceSilhouette = root.optBoolean("replace_silhouette", false);

            JSONArray sil = root.optJSONArray("silhouette");
            if (sil != null) {
                for (int i = 0; i < sil.length(); i++) {
                    JSONObject sp = sil.optJSONObject(i);
                    if (sp == null) continue;
                    SilhouettePiece p = new SilhouettePiece();
                    p.rect = (short) sp.optInt("rect", 16);
                    p.w = (short) sp.optInt("w", 128);
                    p.h = (short) sp.optInt("h", 128);
                    p.x = (float) sp.optDouble("x", 0.0);
                    p.y = (float) sp.optDouble("y", 0.0);
                    p.sx = (float) sp.optDouble("sx", 1.0);
                    p.sy = (float) sp.optDouble("sy", 1.0);
                    p.rot = (float) sp.optDouble("rot", 0.0);
                    p.z = sp.optInt("z", -500);
                    p.color = sp.has("color") ? parseHexColor(sp.opt("color"), 0xFFFFFFFF) : 0xFFFFFFFF;
                    ov.silhouettePieces.add(p);
                }
            }

            if (root.has("name")) { ov.hasName = true; ov.name = root.optString("name", ""); }
            if (root.has("hp")) { ov.hasHp = true; ov.maxHp = (short) root.optInt("hp", 0); }
            if (root.has("soldiers")) { ov.hasSoldiers = true; ov.soldiers = (short) root.optInt("soldiers", 0); }
            if (root.has("ammo")) { ov.hasAmmo = true; ov.ammo = (short) root.optInt("ammo", 0); }
            if (root.has("power")) { ov.hasPower = true; ov.power = (short) root.optInt("power", 0); }
            if (root.has("origin_x")) { ov.hasOriginX = true; ov.originX = root.optInt("origin_x", 0); }
            if (root.has("origin_y")) { ov.hasOriginY = true; ov.originY = root.optInt("origin_y", 0); }

            JSONArray grid = root.optJSONArray("grid");
            if (grid != null && grid.length() > 0) {
                int h = grid.length();
                int w = 0;
                for (int y = 0; y < h; y++) {
                    String row = grid.optString(y, "");
                    if (row.length() > w) w = row.length();
                }
                if (w > 0 && h > 0) {
                    if (w * h > 64) {
                        log("  [ERROR] Grid " + w + "x" + h + " exceeds expanded 64-cell cap in " + file.getName());
                        return null;
                    }
                    ov.hasGrid = true;
                    ov.gridW = w;
                    ov.gridH = h;
                    ov.gridCells = new byte[w * h];
                    for (int y = 0; y < h; y++) {
                        String row = grid.optString(y, "");
                        for (int x = 0; x < row.length(); x++) {
                            ov.gridCells[y * w + x] = charToCellType(row.charAt(x));
                        }
                    }
                }
            }

            JSONArray tms = root.optJSONArray("turret_mounts");
            if (tms != null) {
                ov.hasTurretMounts = true;
                for (int i = 0; i < tms.length() && i < 8; i++) {
                    JSONObject tm = tms.optJSONObject(i);
                    if (tm == null) continue;
                    TurretMount m = new TurretMount();
                    m.x = (short) tm.optInt("x", 0);
                    m.y = (short) tm.optInt("y", 0);
                    ov.turretMounts.add(m);
                }
            }

            JSONArray rms = root.optJSONArray("rooms");
            if (rms != null) {
                ov.hasRooms = true;
                for (int i = 0; i < rms.length(); i++) {
                    JSONObject rm = rms.optJSONObject(i);
                    if (rm == null) continue;
                    int gid = parseGid(rm.opt("room"));
                    if (gid == 0) {
                        log("  [WARN] Unknown room ID \"" + rm.opt("room") + "\" in " + file.getName());
                        continue;
                    }
                    RoomOverride ro = new RoomOverride();
                    ro.x = (byte) rm.optInt("x", 0);
                    ro.y = (byte) rm.optInt("y", 0);
                    ro.roomGid = (short) gid;
                    ro.level = (short) rm.optInt("level", 0);
                    ro.flags = (short) rm.optInt("flags", 0);
                    ro.extra = (short) rm.optInt("extra", 0);
                    ov.rooms.add(ro);
                }
            }

            JSONArray tws = root.optJSONArray("installed_turrets");
            if (tws != null) {
                ov.hasTowers = true;
                for (int i = 0; i < tws.length(); i++) {
                    JSONObject tw = tws.optJSONObject(i);
                    if (tw == null) continue;
                    int gid = parseGid(tw.opt("tower"));
                    if (gid == 0) {
                        log("  [WARN] Unknown tower ID \"" + tw.opt("tower") + "\" in " + file.getName());
                        continue;
                    }
                    TowerOverride to = new TowerOverride();
                    to.slot = (short) tw.optInt("slot", 0);
                    to.towerGid = (short) gid;
                    ov.towers.add(to);
                }
            }

            JSONArray pks = root.optJSONArray("perks");
            if (pks != null) {
                ov.hasPerks = true;
                for (int i = 0; i < pks.length() && i < 4; i++) {
                    ov.perks[i] = (short) parseGid(pks.opt(i));
                }
            }

            return ov;
        } catch (Exception e) {
            log("  [ERROR] Failed to parse " + file.getName() + ": " + e);
            return null;
        }
    }

    // Exact Java port of r8.Q's FortSetup layout compiler
    private static void compileFortLayout(y8 z) {
        if (z == null || z.t > 0 || z.l == null || z.l.t == null) return;
        lm[] items = z.l.t;
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        int turretCount = 0;

        for (int i = 0; i < items.length; i++) {
            lm item = items[i];
            if (item == null || item.e == null) continue;
            nm node = item.e;
            byte b = item.c;
            if (b == 97) {
                if ((node.k & 0xFFFFFF) == 0xFFFFFF) {
                    turretCount++;
                } else {
                    int px = (int) node.i;
                    int py = ((int) node.j) - 48;
                    if (px < minX) minX = px;
                    if (py < minY) minY = py;
                    if (px > maxX) maxX = px;
                    if (py > maxY) maxY = py;
                }
            } else if (b == 98 && node.m == 200) {
                z.w = (short) node.i;
                z.x = (short) node.j;
                z.y = node.e;
            }
        }
        if (minX == Integer.MAX_VALUE) return;

        int ox = minX - 48;
        int oy = minY - 48;
        int gw = ((maxX + 48) - ox) / 96;
        int gh = ((maxY + 48) - oy) / 96;
        if (gw <= 0 || gh <= 0) return;

        byte[] cells = new byte[gw * gh];
        int[] mounts = new int[turretCount];
        int mt = 0;

        for (int i = 0; i < items.length; i++) {
            lm item = items[i];
            if (item == null || item.e == null || item.c != 97) continue;
            nm node = item.e;
            int px = (int) node.i;
            int py = (int) node.j;
            int rgb = node.k & 0xFFFFFF;
            if (rgb == 0xFFFFFF) {
                if (mt < mounts.length) {
                    mounts[mt++] = (px & 0xFFFF) | ((py & 0xFFFF) << 16);
                }
            } else {
                byte cellType = 0;
                if (rgb == 0xFF0000) cellType = 2;
                else if (rgb == 0x00FF00) cellType = 1;
                else if (rgb == 0xFFFF00) cellType = 3;
                else if (rgb == 0x0000FF) cellType = 4;
                int gx = (px - ox) / 96;
                int gy = ((py - 48) - oy) / 96;
                if (gx >= 0 && gx < gw && gy >= 0 && gy < gh) {
                    cells[gy * gw + gx] = cellType;
                }
            }
        }

        z.r = ox;
        z.s = oy;
        z.t = gw;
        z.u = gh;
        z.v = cells;
        z.z = mounts;
    }

    private static void buildCustomSilhouette(y8 setup, FortOverride ov) {
        if (setup == null || setup.l == null || setup.l.t == null) return;
        km donor = setup.l;
        lm[] srcItems = donor.t;

        lm sampleItem = null;
        for (int i = 0; i < srcItems.length; i++) {
            lm it = srcItems[i];
            if (it != null && it.c == SCENE_ITEM_VISUAL && it.e != null && it.d != null) {
                sampleItem = it;
                break;
            }
        }
        if (sampleItem == null) {
            log("  [WARN] silhouette: no visual sprite item found in donor scene.");
            return;
        }

        List<SilhouettePiece> pieces = new ArrayList<SilhouettePiece>();
        if (ov.autoSilhouette && setup.v != null && setup.t > 0 && setup.u > 0) {
            for (int x = 0; x < setup.t; x++) {
                int topY = -1;
                for (int y = 0; y < setup.u; y++) {
                    if (setup.v[y * setup.t + x] != 0) {
                        topY = y;
                        break;
                    }
                }
                if (topY < 0) continue;
                for (int y = topY; y <= setup.u; y++) {
                    SilhouettePiece p = new SilhouettePiece();
                    p.rect = 16;
                    p.w = 128;
                    p.h = 128;
                    p.x = x * 96 + 48;
                    p.y = y * 96 + 48;
                    p.sx = 108f / 128f;
                    p.sy = 108f / 128f;
                    p.z = -1000;
                    pieces.add(p);
                }
            }
        }
        pieces.addAll(ov.silhouettePieces);

        List<lm> kept = new ArrayList<lm>(srcItems.length);
        for (int i = 0; i < srcItems.length; i++) {
            lm it = srcItems[i];
            if (it == null) continue;
            if (ov.replaceSilhouette && it.c == SCENE_ITEM_VISUAL) continue;
            kept.add(it);
        }

        hj donorDef = null;
        if (hj.n != null && sampleItem.e.m >= 0 && sampleItem.e.m < hj.n.length) {
            donorDef = hj.n[sampleItem.e.m];
        }
        if (donorDef == null) {
            log("  [WARN] silhouette: donor SpriteDef not found in hj.n.");
            return;
        }

        km newScene = new km();
        newScene.s = donor.s;
        lm[] newChildren = new lm[kept.size() + pieces.size()];
        for (int i = 0; i < kept.size(); i++) {
            newChildren[i] = kept.get(i);
        }
        for (int i = 0; i < pieces.size(); i++) {
            SilhouettePiece p = pieces.get(i);
            long cacheKey = (((long) (p.rect & 0xFFFF)) << 32)
                          | (((long) (p.w & 0xFFFF)) << 16)
                          | ((long) (p.h & 0xFFFF));
            Short cachedId = CUSTOM_SPRITE_DEF_CACHE.get(cacheKey);
            short defId;
            if (cachedId != null) {
                defId = cachedId.shortValue();
            } else {
                hj def = new hj();
                def.a = new short[] { (short) -(p.w / 2), (short) -(p.h / 2), p.rect, 0, 0, 0 };
                def.b = donorDef.b;
                def.c = donorDef.c;
                def.d = donorDef.d;
                def.e = donorDef.e;
                def.f = donorDef.f;
                def.g = donorDef.g;
                def.h = donorDef.h;
                                int newIdx = hj.n.length;
                hj.n = Arrays.copyOf(hj.n, newIdx + 1);
                hj.n[newIdx] = def;
                defId = (short) newIdx;
                CUSTOM_SPRITE_DEF_CACHE.put(cacheKey, defId);
            }

            pm node = new pm();
            node.c = 0;
            node.d = (short) p.z;
            node.e = p.sx;
            node.f = p.sy;
            node.g = 1.0f;
            node.h = (float) (p.rot * Math.PI / 180.0);
            node.i = setup.r + p.x;
            node.j = setup.s + p.y;
            node.k = p.color;
            node.l = 99;
            node.m = defId;
            node.p = 0;

            lm item = new lm();
            item.c = SCENE_ITEM_VISUAL;
            item.d = sampleItem.d;
            item.e = node;
            newChildren[kept.size() + i] = item;
        }
        newScene.t = newChildren;
        setup.l = newScene;
        log("  Applied custom silhouette (" + pieces.size() + " pieces, replace=" + ov.replaceSilhouette + ")");
    }

    private static void applyFortOverride(y8 setup, FortOverride ov) {
        log("Applying mod \"" + ov.modName + "\" to fort \"" + ov.targetId + "\"");

        if (ov.hasCopySceneFrom && !ov.newPlayerFort) {
            y8 donor = FORTS_BY_ID.get(ov.copySceneFrom);
            if (donor != null && donor.l != null) {
                setup.l = donor.l;
                setup.t = 0;
            } else {
                log("  [WARN] copy_scene_from \"" + ov.copySceneFrom + "\" not found!");
            }
        }

        compileFortLayout(setup);

        if (ov.hasName) setup.c = ov.name;
        if (ov.hasIcon) setup.e = ov.iconId;
        else if (ov.newPlayerFort) setup.e = defaultFamilyIcon(ov.parentFamily);

        if (ov.hasHp) { setup.f = ov.maxHp; setup.j = (short) (setup.j & ~1); }
        if (ov.hasSoldiers) setup.g = ov.soldiers;
        if (ov.hasAmmo) { setup.h = ov.ammo; setup.j = (short) (setup.j & ~2); }
        if (ov.hasPower) { setup.i = ov.power; setup.j = (short) (setup.j & ~4); }

        if (ov.hasGrid) {
            int oldH = setup.u;
            setup.v = Arrays.copyOf(ov.gridCells, ov.gridCells.length);
            setup.t = ov.gridW;
            setup.u = ov.gridH;
            if (!ov.hasOriginY && oldH > 0 && oldH != ov.gridH) {
                setup.s -= (ov.gridH - oldH) * 96;
            }
        }

        if (ov.hasOriginX) setup.r = ov.originX;
        if (ov.hasOriginY) setup.s = ov.originY;

        if (ov.hasTurretMounts) {
            int n = ov.turretMounts.size();
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                TurretMount tm = ov.turretMounts.get(i);
                int sx = setup.r + tm.x;
                int sy = setup.s + tm.y + 96;
                arr[i] = (sx & 0xFFFF) | ((sy & 0xFFFF) << 16);
            }
            setup.z = arr;
        }

        if (ov.hasRooms) {
            int n = ov.rooms.size();
            short[] arr = new short[5 * n];
            for (int i = 0; i < n; i++) {
                RoomOverride r = ov.rooms.get(i);
                int packedXY = (r.x & 0xFF) | ((r.y & 0xFF) << 8);
                arr[5 * i]     = (short) packedXY;
                arr[5 * i + 1] = r.level;
                arr[5 * i + 2] = r.roomGid;
                arr[5 * i + 3] = r.flags;
                arr[5 * i + 4] = r.extra;
            }
            setup.n = arr;
            setup.m = n;
        }

        if (ov.hasTowers) {
            int n = ov.towers.size();
            short[] arr = new short[2 * n];
            for (int i = 0; i < n; i++) {
                TowerOverride t = ov.towers.get(i);
                arr[2 * i]     = t.slot;
                arr[2 * i + 1] = t.towerGid;
            }
            setup.p = arr;
            setup.o = n;
        }

        if (ov.hasPerks && setup.q != null && setup.q.length >= 4) {
            for (int i = 0; i < 4; i++) setup.q[i] = ov.perks[i];
        }

        if (ov.autoSilhouette || ov.replaceSilhouette || !ov.silhouettePieces.isEmpty()) {
            buildCustomSilhouette(setup, ov);
        }
    }

    private static int findFreeShopId(ae catalog, int startFrom) {
        if (catalog == null || catalog.h == null) return -1;
        for (int id = startFrom; id < catalog.h.length; id++) {
            if (catalog.h[id] == null) return id;
        }
        return -1;
    }

    private static void runModLoader() {
        File modsDir = resolveModsDir();
        try {
            sLogWriter = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(new File(modsDir, "modloader.log"), false), "UTF-8"));
        } catch (Exception ignored) {}

        log("REDCON Android ModLoader initialized.");
        log("Mods dir: " + modsDir.getAbsolutePath());
        log("Captured fort IDs: " + FORTS_BY_ID.size() + ", GlobalObjectTable len=" +
            (l6.b != null ? l6.b.length : 0));

        Map<String, FortOverride> overrides = new LinkedHashMap<String, FortOverride>();
        List<FortOverride> newPlayerForts = new ArrayList<FortOverride>();

        File[] folders = modsDir.listFiles();
        if (folders != null) {
            Arrays.sort(folders, new Comparator<File>() {
                public int compare(File a, File b) { return a.getName().compareTo(b.getName()); }
            });
            for (int i = 0; i < folders.length; i++) {
                File folder = folders[i];
                if (!folder.isDirectory()) continue;
                File manifestFile = new File(folder, "mod.json");
                if (!manifestFile.isFile()) continue;
                try {
                    JSONObject manifest = new JSONObject(readTextFile(manifestFile));
                    String modName = manifest.optString("name", folder.getName());
                    String ver = manifest.optString("version", "1.0");
                    if (!manifest.optBoolean("enabled", true)) {
                        log("Skipping disabled mod: " + modName + " (v" + ver + ")");
                        continue;
                    }
                    log("Loading mod: " + modName + " (v" + ver + ")");
                    File fortsDir = new File(folder, "forts");
                    File[] fortFiles = fortsDir.listFiles();
                    if (fortFiles != null) {
                        Arrays.sort(fortFiles, new Comparator<File>() {
                            public int compare(File a, File b) { return a.getName().compareTo(b.getName()); }
                        });
                        for (int j = 0; j < fortFiles.length; j++) {
                            File ff = fortFiles[j];
                            if (!ff.isFile() || !ff.getName().endsWith(".json")) continue;
                            FortOverride ov = parseFortFile(modName, ff);
                            if (ov != null) {
                                overrides.put(ov.targetId, ov);
                                if (ov.newPlayerFort) {
                                    newPlayerForts.add(ov);
                                    log("  Registered NEW player fort \"" + ov.targetId + "\"");
                                } else {
                                    log("  Loaded fort override for \"" + ov.targetId + "\"");
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    log("[ERROR] Failed to read manifest in " + folder.getName() + ": " + e);
                }
            }
        }

        log("Total active fort overrides: " + overrides.size() + " (new player forts: " + newPlayerForts.size() + ")");
        if (overrides.isEmpty() || l6.b == null) return;

        // 1. Materialize new player forts into GlobalObjectTable (l6.b) and ShopCatalog (me.e)
        if (!newPlayerForts.isEmpty()) {
            l6[] oldTbl = l6.b;
            int oldLen = oldTbl.length;
            l6[] newTbl = Arrays.copyOf(oldTbl, oldLen + newPlayerForts.size());
            y8 fallback = FORTS_BY_ID.get("player#raptor_a");

            ae catalog = null;
            if (oldLen > 410 && oldTbl[410] instanceof me) {
                catalog = ((me) oldTbl[410]).e;
            }
            int nextShopSearch = 350;

            for (int i = 0; i < newPlayerForts.size(); i++) {
                FortOverride ov = newPlayerForts.get(i);
                int gid = oldLen + i;
                ov.assignedGid = gid;

                y8 fs = new y8();
                fs.c = ov.hasName ? ov.name : ov.targetId;
                fs.e = 45;
                fs.j = 7;

                y8 donor = ov.hasCopySceneFrom ? FORTS_BY_ID.get(ov.copySceneFrom) : fallback;
                if (donor == null) donor = fallback;
                if (donor != null && donor.l != null) {
                    fs.l = donor.l;
                    fs.f = donor.f;
                    fs.g = donor.g;
                    fs.h = donor.h;
                    fs.i = donor.i;
                    fs.j = donor.j;
                }
                fs.n = new short[0];
                fs.p = new short[0];

                newTbl[gid] = fs;
                FORTS_BY_ID.put(ov.targetId, fs);
                FORT_IDS.put(fs, ov.targetId);
                applyFortOverride(fs, ov);
                log("Materialized new FortSetup \"" + ov.targetId + "\" at GID " + gid);

                if (catalog != null && catalog.e != null && catalog.g != null && catalog.h != null) {
                    int shopId = findFreeShopId(catalog, nextShopSearch);
                    if (shopId < 0) {
                        log("[ERROR] No free shop_id slots for \"" + ov.targetId + "\"");
                        continue;
                    }
                    nextShopSearch = shopId + 1;

                    ce entry = new ce();
                    entry.a = shopId;
                    entry.c = ov.price;
                    entry.f = (short) gid;
                    entry.h = ov.description;

                    int flatIdx = catalog.g.length;
                    entry.e = flatIdx;
                    catalog.g = Arrays.copyOf(catalog.g, flatIdx + 1);
                    catalog.g[flatIdx] = entry;
                    catalog.h[shopId] = entry;

                    int famCnt = catalog.e.length;
                    int targetFam = ov.parentFamily;
                    if (targetFam < 0 || targetFam >= famCnt) targetFam = 0;

                    ce head = catalog.e[targetFam];
                    ce tail = head;
                    short vidx = 1;
                    while (tail.k != null) {
                        tail = tail.k;
                        vidx++;
                    }
                    entry.i = vidx;
                    entry.d = (gid & 0xFFFF) | ((vidx & 0xFFFF) << 16);
                    entry.j = head;
                    tail.k = entry;
                    head.g = (short) (vidx + 1);
                    log("Added new player fort variant \"" + ov.targetId + "\" to family " +
                        targetFam + " (variant=" + vidx + ", gid=" + gid + ", shop_id=" + shopId + ")");
                }
            }
            l6.b = newTbl;
            log("Expanded GlobalObjectTable from " + oldLen + " to " + newTbl.length);
        }

        // 2. Apply overrides to existing vanilla forts
        for (FortOverride ov : overrides.values()) {
            if (ov.newPlayerFort) continue;
            y8 target = FORTS_BY_ID.get(ov.targetId);
            if (target == null) {
                log("[WARN] Target fort \"" + ov.targetId + "\" not found!");
                continue;
            }
            applyFortOverride(target, ov);
        }
    }

    // -----------------------------------------------------------------------
    // Safe Fort Save Loader (replaces the o4.Z fort-save loop)
    // Protects against missing shop_ids, deleted/moved modded variants, and
    // out-of-bounds rooms/turrets after resizing a modded fort!
    // -----------------------------------------------------------------------
    private static Object lookupHashObject(long key) {
        if (key == 0L) return null;
        if (dc.R != null) {
            int idx = dc.R.a(key);
            if (idx >= 0 && dc.R.g != null && idx < dc.R.g.length) {
                return dc.R.g[idx];
            }
        }
        // Some initialization paths can leave dc.R unresolved while l6.b is
        // available. The global table carries the same exact 64-bit stream IDs,
        // so use it as a fallback instead of discarding every saved fort.
        l6[] tbl = l6.b;
        if (tbl != null) {
            for (int i = 0; i < tbl.length; i++) {
                l6 obj = tbl[i];
                if (obj == null) continue;
                if (obj instanceof tg && ((tg) obj).w == key) return obj;
                if (obj instanceof zk && ((zk)obj).w == key) return obj;
                if (obj instanceof ud && ((ud)obj).d == key) return obj;
            }
        }
        return null;
    }

    private static void discardOneSavedFort(m4 stream) {
        int rc = stream.b();
        for (int i = 0; i < rc; i++) {
            stream.e();
            stream.b();
            stream.d();
        }
        int tc = stream.b();
        for (int i = 0; i < tc; i++) {
            stream.b();
            stream.d();
        }
        int pc = stream.b();
        for (int i = 0; i < pc; i++) {
            stream.b();
            stream.d();
        }
    }

    private static void readOneSavedFort(y8 fs, m4 stream) {
        int rc = stream.b();
        fs.m = rc;
        int rlen = rc * 5;
        if (fs.n == null || fs.n.length < rlen) {
            fs.n = new short[rlen];
        }
        for (int i = 0; i < rc; i++) {
            int off = i * 5;
            int xy = stream.e();
            int lvl = stream.b();
            Object obj = lookupHashObject(stream.d());
            fs.n[off]     = (short) xy;
            fs.n[off + 1] = (short) lvl;
            fs.n[off + 2] = (obj instanceof tg) ? ((tg) obj).v : 0;
        }

        int tc = stream.b();
        fs.o = tc;
        int tlen = tc * 2;
        if (fs.p == null || fs.p.length < tlen) {
            fs.p = new short[tlen];
        }
        for (int i = 0; i < tc; i++) {
            int off = i * 2;
            int slot = stream.b();
            Object obj = lookupHashObject(stream.d());
            fs.p[off]     = (short) slot;
            fs.p[off + 1] = (obj instanceof zk) ? ((zk) obj).v : 0;
        }

        int pc = stream.b();
        if (fs.q != null) {
            Arrays.fill(fs.q, (short) 0);
        }
        for (int i = 0; i < pc; i++) {
            int idx = stream.b();
            Object obj = lookupHashObject(stream.d());
            if (fs.q != null && idx >= 0 && idx < fs.q.length && obj instanceof ud) {
                fs.q[idx] = ((ud) obj).c;
            }
        }
    }

    private static void sanitizeLoadedFortSave(y8 fs) {
        if (fs == null) return;
        compileFortLayout(fs);
        if (fs.t <= 0 || fs.u <= 0) return;

        if (fs.n != null && fs.m > 0) {
            l6[] tbl = l6.b;
            int keep = 0;
            int dropped = 0;
            for (int r = 0; r < fs.m; r++) {
                int pxy = fs.n[5 * r] & 0xFFFF;
                int rx = (byte) (pxy & 0xFF);
                int ry = (byte) ((pxy >> 8) & 0xFF);
                int rgid = fs.n[5 * r + 2] & 0xFFFF;
                int rw = 1, rh = 1;
                if (tbl != null && rgid > 0 && rgid < tbl.length && tbl[rgid] instanceof tg) {
                    tg spec = (tg) tbl[rgid];
                    if (spec.B >= 1 && spec.B <= 4) rw = spec.B;
                    if (spec.C >= 1 && spec.C <= 4) rh = spec.C;
                }
                boolean valid = (rx >= 0 && ry >= 0 && rx + rw <= fs.t && ry + rh <= fs.u);
                if (valid && fs.v != null) {
                    for (int dy = 0; dy < rh && valid; dy++) {
                        for (int dx = 0; dx < rw && valid; dx++) {
                            int idx = (ry + dy) * fs.t + (rx + dx);
                            if (idx >= fs.v.length || fs.v[idx] == 0) valid = false;
                        }
                    }
                }
                if (valid) {
                    if (keep != r) {
                        System.arraycopy(fs.n, 5 * r, fs.n, 5 * keep, 5);
                    }
                    keep++;
                } else {
                    dropped++;
                }
            }
            if (dropped > 0) {
                fs.m = keep;
                Log.w(TAG, "Stripped " + dropped + " out-of-bounds saved room(s) from \"" +
                      FORT_IDS.get(fs) + "\" (grid " + fs.t + "x" + fs.u + ")");
            }
        }

        if (fs.p != null && fs.o > 0) {
            int maxSlots = (fs.z != null) ? fs.z.length : 0;
            int keep = 0;
            int dropped = 0;
            for (int t = 0; t < fs.o; t++) {
                int slot = fs.p[2 * t];
                if (slot >= 0 && slot < maxSlots) {
                    if (keep != t) {
                        fs.p[2 * keep]     = fs.p[2 * t];
                        fs.p[2 * keep + 1] = fs.p[2 * t + 1];
                    }
                    keep++;
                } else {
                    dropped++;
                }
            }
            if (dropped > 0) {
                fs.o = keep;
                Log.w(TAG, "Stripped " + dropped + " out-of-bounds saved turret(s) from \"" +
                      FORT_IDS.get(fs) + "\"");
            }
        }
    }

    public static void loadSavedForts(be[] byShopId, m4 stream) {
        if (stream == null) return;
        int fortCount = stream.b();
        l6[] tbl = l6.b;
        for (int i = 0; i < fortCount; i++) {
            int shopId = stream.e();
            int mask = stream.f() & 0xFF;
            int remaining = mask;

            ce entry = (byShopId != null && shopId >= 0 && shopId < byShopId.length && byShopId[shopId] instanceof ce)
                ? (ce) byShopId[shopId] : null;
            ce cur = (entry != null) ? entry.j : null;
            while (cur != null) {
                int vidx = cur.i;
                if (vidx >= 0 && vidx < 8 && (remaining & (1 << vidx)) != 0) {
                    remaining &= ~(1 << vidx);
                    int gid = cur.f & 0xFFFF;
                    y8 fs = (tbl != null && gid < tbl.length && tbl[gid] instanceof y8)
                        ? (y8) tbl[gid] : null;
                    if (fs != null) {
                        readOneSavedFort(fs, stream);
                        sanitizeLoadedFortSave(fs);
                    } else {
                        discardOneSavedFort(stream);
                    }
                }
                cur = cur.k;
            }

            if (remaining != 0) {
                Log.w(TAG, "Save file had orphaned fort variant bitmask 0x" +
                      Integer.toHexString(remaining) + " (shop_id=" + shopId + ") - safely skipping.");
                for (int bit = 0; bit < 8; bit++) {
                    if ((remaining & (1 << bit)) != 0) {
                        discardOneSavedFort(stream);
                    }
                }
            }
        }
    }
}
