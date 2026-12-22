package redcon.modloader;

import android.content.Context;
import android.util.Log;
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
import org.json.JSONArray;
import org.json.JSONObject;

public final class RedconModLoader {
    private static final String TAG = "RedconModLoader";
    private static final byte SCENE_ITEM_VISUAL = 94; // 0x5E in v2.2.0
    private static final int[] DEFAULT_FAMILY_ICONS = {45, 65, 61, 57, 41, 49, 53};

    /**
     * Name of the isolated save file used while the mod loader is active.
     * MUST stay in sync with the const-string values baked into fortModsPatch
     * (RedconPatches.kt) — the reader/writer filename redirects hardcode it.
     */
    public static final String MODDED_SAVE_NAME = "1_modded";

    private static final IdentityHashMap<o3.z0, String> FORT_IDS = new IdentityHashMap<o3.z0, String>();
    private static final HashMap<String, o3.z0> FORTS_BY_ID = new HashMap<String, o3.z0>();
    private static final HashMap<Long, Short> CUSTOM_SPRITE_DEF_CACHE = new HashMap<Long, Short>();

    // Save-fort replay state — captured by the q3/b.O hook (before the fort
    // section is consumed) and consumed once by replaySavedForts() at the end
    // of onGameDataLoaded, when the object table and mod additions are ready.
    // PUBLIC: the smali capture in q3/b writes these from game code — private
    // fields would throw IllegalAccessError at the sput (learned the hard way).
    public static j3.b sSavedStream;
    public static int sSavedPos = -1;
    public static o3.j1[] sSavedCatalog;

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

    // Hook 1: called from o3.z0.readDatum(mojo.e0) right after reading the fort ID string
    public static void onFortId(o3.z0 fort, String id) {
        if (fort != null && id != null && id.length() > 0) {
            FORT_IDS.put(fort, id);
            FORTS_BY_ID.put(id, fort);
        }
    }

    // Hook 2: called from m3.b.l() right after mojo.f.c = fVarArr;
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
     * The fort-load hook in q3/b.O runs BEFORE the object table (mojo.f.c) is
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
            sSavedStream.a = sSavedPos; // rewind to the fort-section start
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
        Context ctx = mojo.Platform.C;
        if (ctx == null) ctx = c1.a.a;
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
            // unreachable on-device: mojo.Platform.C / c1.a.a provide the Context and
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
            Context ctx = mojo.Platform.C;
            if (ctx == null) ctx = c1.a.a;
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

    // Exact Java port of o3.s0.Q's FortSetup layout compiler
    private static void compileFortLayout(o3.z0 z) {
        if (z == null || z.u > 0 || z.m == null || z.m.u == null) return;
        m3.j[] items = z.m.u;
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        int turretCount = 0;

        for (int i = 0; i < items.length; i++) {
            m3.j item = items[i];
            if (item == null || item.f == null) continue;
            m3.l node = item.f;
            byte b = item.d;
            if (b == 96) {
                if ((node.l & 0xFFFFFF) == 0xFFFFFF) {
                    turretCount++;
                } else {
                    int px = (int) node.j;
                    int py = ((int) node.k) - 48;
                    if (px < minX) minX = px;
                    if (py < minY) minY = py;
                    if (px > maxX) maxX = px;
                    if (py > maxY) maxY = py;
                }
            } else if (b == 97 && node.n == 200) {
                z.x = (short) node.j;
                z.y = (short) node.k;
                z.z = node.f;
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
            m3.j item = items[i];
            if (item == null || item.f == null || item.d != 96) continue;
            m3.l node = item.f;
            int px = (int) node.j;
            int py = (int) node.k;
            int rgb = node.l & 0xFFFFFF;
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

        z.s = ox;
        z.t = oy;
        z.u = gw;
        z.v = gh;
        z.w = cells;
        z.A = mounts;
    }

    private static void buildCustomSilhouette(o3.z0 setup, FortOverride ov) {
        if (setup == null || setup.m == null || setup.m.u == null) return;
        m3.i donor = setup.m;
        m3.j[] srcItems = donor.u;

        m3.j sampleItem = null;
        for (int i = 0; i < srcItems.length; i++) {
            m3.j it = srcItems[i];
            if (it != null && it.d == SCENE_ITEM_VISUAL && it.f != null && it.e != null) {
                sampleItem = it;
                break;
            }
        }
        if (sampleItem == null) {
            log("  [WARN] silhouette: no visual sprite item found in donor scene.");
            return;
        }

        List<SilhouettePiece> pieces = new ArrayList<SilhouettePiece>();
        if (ov.autoSilhouette && setup.w != null && setup.u > 0 && setup.v > 0) {
            for (int x = 0; x < setup.u; x++) {
                int topY = -1;
                for (int y = 0; y < setup.v; y++) {
                    if (setup.w[y * setup.u + x] != 0) {
                        topY = y;
                        break;
                    }
                }
                if (topY < 0) continue;
                for (int y = topY; y <= setup.v; y++) {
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

        List<m3.j> kept = new ArrayList<m3.j>(srcItems.length);
        for (int i = 0; i < srcItems.length; i++) {
            m3.j it = srcItems[i];
            if (it == null) continue;
            if (ov.replaceSilhouette && it.d == SCENE_ITEM_VISUAL) continue;
            kept.add(it);
        }

        g3.k donorDef = null;
        if (g3.k.n != null && sampleItem.f.n >= 0 && sampleItem.f.n < g3.k.n.length) {
            donorDef = g3.k.n[sampleItem.f.n];
        }
        if (donorDef == null) {
            log("  [WARN] silhouette: donor SpriteDef not found in g3.k.n.");
            return;
        }

        m3.i newScene = new m3.i();
        newScene.t = donor.t;
        m3.j[] newChildren = new m3.j[kept.size() + pieces.size()];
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
                g3.k def = new g3.k();
                def.a = new short[] { (short) -(p.w / 2), (short) -(p.h / 2), p.rect, 0, 0, 0 };
                def.b = donorDef.b;
                def.c = donorDef.c;
                def.d = donorDef.d;
                def.e = donorDef.e;
                def.f = donorDef.f;
                def.g = donorDef.g;
                def.h = donorDef.h;
                def.i = donorDef.i;
                int newIdx = g3.k.n.length;
                g3.k.n = Arrays.copyOf(g3.k.n, newIdx + 1);
                g3.k.n[newIdx] = def;
                defId = (short) newIdx;
                CUSTOM_SPRITE_DEF_CACHE.put(cacheKey, defId);
            }

            m3.n node = new m3.n();
            node.d = 0;
            node.e = (short) p.z;
            node.f = p.sx;
            node.g = p.sy;
            node.h = 1.0f;
            node.i = (float) (p.rot * Math.PI / 180.0);
            node.j = setup.s + p.x;
            node.k = setup.t + p.y;
            node.l = p.color;
            node.m = 99;
            node.n = defId;
            node.p = 0;

            m3.j item = new m3.j();
            item.d = SCENE_ITEM_VISUAL;
            item.e = sampleItem.e;
            item.f = node;
            newChildren[kept.size() + i] = item;
        }
        newScene.u = newChildren;
        setup.m = newScene;
        log("  Applied custom silhouette (" + pieces.size() + " pieces, replace=" + ov.replaceSilhouette + ")");
    }

    private static void applyFortOverride(o3.z0 setup, FortOverride ov) {
        log("Applying mod \"" + ov.modName + "\" to fort \"" + ov.targetId + "\"");

        if (ov.hasCopySceneFrom && !ov.newPlayerFort) {
            o3.z0 donor = FORTS_BY_ID.get(ov.copySceneFrom);
            if (donor != null && donor.m != null) {
                setup.m = donor.m;
                setup.u = 0;
            } else {
                log("  [WARN] copy_scene_from \"" + ov.copySceneFrom + "\" not found!");
            }
        }

        compileFortLayout(setup);

        if (ov.hasName) setup.d = ov.name;
        if (ov.hasIcon) setup.f = ov.iconId;
        else if (ov.newPlayerFort) setup.f = defaultFamilyIcon(ov.parentFamily);

        if (ov.hasHp) { setup.g = ov.maxHp; setup.k = (short) (setup.k & ~1); }
        if (ov.hasSoldiers) setup.h = ov.soldiers;
        if (ov.hasAmmo) { setup.i = ov.ammo; setup.k = (short) (setup.k & ~2); }
        if (ov.hasPower) { setup.j = ov.power; setup.k = (short) (setup.k & ~4); }

        if (ov.hasGrid) {
            int oldH = setup.v;
            setup.w = Arrays.copyOf(ov.gridCells, ov.gridCells.length);
            setup.u = ov.gridW;
            setup.v = ov.gridH;
            if (!ov.hasOriginY && oldH > 0 && oldH != ov.gridH) {
                setup.t -= (ov.gridH - oldH) * 96;
            }
        }

        if (ov.hasOriginX) setup.s = ov.originX;
        if (ov.hasOriginY) setup.t = ov.originY;

        if (ov.hasTurretMounts) {
            int n = ov.turretMounts.size();
            int[] arr = new int[n];
            for (int i = 0; i < n; i++) {
                TurretMount tm = ov.turretMounts.get(i);
                int sx = setup.s + tm.x;
                int sy = setup.t + tm.y + 96;
                arr[i] = (sx & 0xFFFF) | ((sy & 0xFFFF) << 16);
            }
            setup.A = arr;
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
            setup.o = arr;
            setup.n = n;
        }

        if (ov.hasTowers) {
            int n = ov.towers.size();
            short[] arr = new short[2 * n];
            for (int i = 0; i < n; i++) {
                TowerOverride t = ov.towers.get(i);
                arr[2 * i]     = t.slot;
                arr[2 * i + 1] = t.towerGid;
            }
            setup.q = arr;
            setup.p = n;
        }

        if (ov.hasPerks && setup.r != null && setup.r.length >= 4) {
            for (int i = 0; i < 4; i++) setup.r[i] = ov.perks[i];
        }

        if (ov.autoSilhouette || ov.replaceSilhouette || !ov.silhouettePieces.isEmpty()) {
            buildCustomSilhouette(setup, ov);
        }
    }

    private static int findFreeShopId(o3.i1 catalog, int startFrom) {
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

        log("REDCON Android ModLoader v2.2.0 initialized.");
        log("Mods dir: " + modsDir.getAbsolutePath());
        log("Captured fort IDs: " + FORTS_BY_ID.size() + ", GlobalObjectTable len=" +
            (mojo.f.c != null ? mojo.f.c.length : 0));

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
        if (overrides.isEmpty() || mojo.f.c == null) return;

        // 1. Materialize new player forts into GlobalObjectTable (mojo.f.c) and ShopCatalog (o3.q1.f)
        if (!newPlayerForts.isEmpty()) {
            mojo.f[] oldTbl = mojo.f.c;
            int oldLen = oldTbl.length;
            mojo.f[] newTbl = Arrays.copyOf(oldTbl, oldLen + newPlayerForts.size());
            o3.z0 fallback = FORTS_BY_ID.get("player#raptor_a");

            o3.i1 catalog = null;
            if (oldLen > 410 && oldTbl[410] instanceof o3.q1) {
                catalog = ((o3.q1) oldTbl[410]).f;
            }
            int nextShopSearch = 350;

            for (int i = 0; i < newPlayerForts.size(); i++) {
                FortOverride ov = newPlayerForts.get(i);
                int gid = oldLen + i;
                ov.assignedGid = gid;

                o3.z0 fs = new o3.z0();
                fs.d = ov.hasName ? ov.name : ov.targetId;
                fs.f = 45;
                fs.k = 7;

                o3.z0 donor = ov.hasCopySceneFrom ? FORTS_BY_ID.get(ov.copySceneFrom) : fallback;
                if (donor == null) donor = fallback;
                if (donor != null && donor.m != null) {
                    fs.m = donor.m;
                    fs.g = donor.g;
                    fs.h = donor.h;
                    fs.i = donor.i;
                    fs.j = donor.j;
                    fs.k = donor.k;
                }
                fs.o = new short[0];
                fs.q = new short[0];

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

                    o3.k1 entry = new o3.k1();
                    entry.b = shopId;
                    entry.d = ov.price;
                    entry.g = (short) gid;
                    entry.i = ov.description;

                    int flatIdx = catalog.g.length;
                    entry.f = flatIdx;
                    catalog.g = Arrays.copyOf(catalog.g, flatIdx + 1);
                    catalog.g[flatIdx] = entry;
                    catalog.h[shopId] = entry;

                    int famCnt = catalog.e.length;
                    int targetFam = ov.parentFamily;
                    if (targetFam < 0 || targetFam >= famCnt) targetFam = 0;

                    o3.k1 head = catalog.e[targetFam];
                    o3.k1 tail = head;
                    short vidx = 1;
                    while (tail.l != null) {
                        tail = tail.l;
                        vidx++;
                    }
                    entry.j = vidx;
                    entry.e = (gid & 0xFFFF) | ((vidx & 0xFFFF) << 16);
                    entry.k = head;
                    tail.l = entry;
                    head.h = (short) (vidx + 1);
                    log("Added new player fort variant \"" + ov.targetId + "\" to family " +
                        targetFam + " (variant=" + vidx + ", gid=" + gid + ", shop_id=" + shopId + ")");
                }
            }
            mojo.f.c = newTbl;
            log("Expanded GlobalObjectTable from " + oldLen + " to " + newTbl.length);
        }

        // 2. Apply overrides to existing vanilla forts
        for (FortOverride ov : overrides.values()) {
            if (ov.newPlayerFort) continue;
            o3.z0 target = FORTS_BY_ID.get(ov.targetId);
            if (target == null) {
                log("[WARN] Target fort \"" + ov.targetId + "\" not found!");
                continue;
            }
            applyFortOverride(target, ov);
        }
    }

    // -----------------------------------------------------------------------
    // Hook 3: Safe Fort Save Loader (replaces q3.b.O fort-save loop)
    // Protects against missing shop_ids, deleted/moved modded variants, and
    // out-of-bounds rooms/turrets after resizing a modded fort!
    // -----------------------------------------------------------------------
    private static Object lookupHashObject(long key) {
        if (key == 0L || m3.b.L == null) return null;
        int idx = m3.b.L.a(key);
        if (idx >= 0 && m3.b.L.g != null && idx < m3.b.L.g.length) {
            return m3.b.L.g[idx];
        }
        return null;
    }

    private static void discardOneSavedFort(j3.b stream) {
        int rc = stream.c();
        for (int i = 0; i < rc; i++) {
            stream.f();
            stream.c();
            stream.e();
        }
        int tc = stream.c();
        for (int i = 0; i < tc; i++) {
            stream.c();
            stream.e();
        }
        int pc = stream.c();
        for (int i = 0; i < pc; i++) {
            stream.c();
            stream.e();
        }
    }

    private static void readOneSavedFort(o3.z0 fs, j3.b stream) {
        int rc = stream.c();
        fs.n = rc;
        int rlen = rc * 5;
        if (fs.o == null || fs.o.length < rlen) {
            fs.o = new short[rlen];
        }
        for (int i = 0; i < rc; i++) {
            int off = i * 5;
            int xy = stream.f();
            int lvl = stream.c();
            Object obj = lookupHashObject(stream.e());
            fs.o[off]     = (short) xy;
            fs.o[off + 1] = (short) lvl;
            fs.o[off + 2] = (obj instanceof o3.v1) ? ((o3.v1) obj).w : 0;
        }

        int tc = stream.c();
        fs.p = tc;
        int tlen = tc * 2;
        if (fs.q == null || fs.q.length < tlen) {
            fs.q = new short[tlen];
        }
        for (int i = 0; i < tc; i++) {
            int off = i * 2;
            int slot = stream.c();
            Object obj = lookupHashObject(stream.e());
            fs.q[off]     = (short) slot;
            fs.q[off + 1] = (obj instanceof o3.d2) ? ((o3.d2) obj).w : 0;
        }

        int pc = stream.c();
        if (fs.r != null) {
            Arrays.fill(fs.r, (short) 0);
        }
        for (int i = 0; i < pc; i++) {
            int idx = stream.c();
            Object obj = lookupHashObject(stream.e());
            if (fs.r != null && idx >= 0 && idx < fs.r.length && obj instanceof o3.g1) {
                fs.r[idx] = ((o3.g1) obj).d;
            }
        }
    }

    private static void sanitizeLoadedFortSave(o3.z0 fs) {
        if (fs == null) return;
        compileFortLayout(fs);
        if (fs.u <= 0 || fs.v <= 0) return;

        if (fs.o != null && fs.n > 0) {
            mojo.f[] tbl = mojo.f.c;
            int keep = 0;
            int dropped = 0;
            for (int r = 0; r < fs.n; r++) {
                int pxy = fs.o[5 * r] & 0xFFFF;
                int rx = (byte) (pxy & 0xFF);
                int ry = (byte) ((pxy >> 8) & 0xFF);
                int rgid = fs.o[5 * r + 2] & 0xFFFF;
                int rw = 1, rh = 1;
                if (tbl != null && rgid > 0 && rgid < tbl.length && tbl[rgid] instanceof o3.v1) {
                    o3.v1 spec = (o3.v1) tbl[rgid];
                    if (spec.B >= 1 && spec.B <= 4) rw = spec.B;
                    if (spec.C >= 1 && spec.C <= 4) rh = spec.C;
                }
                boolean valid = (rx >= 0 && ry >= 0 && rx + rw <= fs.u && ry + rh <= fs.v);
                if (valid && fs.w != null) {
                    for (int dy = 0; dy < rh && valid; dy++) {
                        for (int dx = 0; dx < rw && valid; dx++) {
                            int idx = (ry + dy) * fs.u + (rx + dx);
                            if (idx >= fs.w.length || fs.w[idx] == 0) valid = false;
                        }
                    }
                }
                if (valid) {
                    if (keep != r) {
                        System.arraycopy(fs.o, 5 * r, fs.o, 5 * keep, 5);
                    }
                    keep++;
                } else {
                    dropped++;
                }
            }
            if (dropped > 0) {
                fs.n = keep;
                Log.w(TAG, "Stripped " + dropped + " out-of-bounds saved room(s) from \"" +
                      FORT_IDS.get(fs) + "\" (grid " + fs.u + "x" + fs.v + ")");
            }
        }

        if (fs.q != null && fs.p > 0) {
            int maxSlots = (fs.A != null) ? fs.A.length : 0;
            int keep = 0;
            int dropped = 0;
            for (int t = 0; t < fs.p; t++) {
                int slot = fs.q[2 * t];
                if (slot >= 0 && slot < maxSlots) {
                    if (keep != t) {
                        fs.q[2 * keep]     = fs.q[2 * t];
                        fs.q[2 * keep + 1] = fs.q[2 * t + 1];
                    }
                    keep++;
                } else {
                    dropped++;
                }
            }
            if (dropped > 0) {
                fs.p = keep;
                Log.w(TAG, "Stripped " + dropped + " out-of-bounds saved turret(s) from \"" +
                      FORT_IDS.get(fs) + "\"");
            }
        }
    }

    public static void loadSavedForts(o3.j1[] byShopId, j3.b stream) {
        if (stream == null) return;
        int fortCount = stream.c();
        mojo.f[] tbl = mojo.f.c;
        for (int i = 0; i < fortCount; i++) {
            int shopId = stream.f();
            int mask = stream.g() & 0xFF;
            int remaining = mask;

            o3.k1 entry = (byShopId != null && shopId >= 0 && shopId < byShopId.length && byShopId[shopId] instanceof o3.k1)
                ? (o3.k1) byShopId[shopId] : null;
            o3.k1 cur = (entry != null) ? entry.k : null;
            while (cur != null) {
                int vidx = cur.j;
                if (vidx >= 0 && vidx < 8 && (remaining & (1 << vidx)) != 0) {
                    remaining &= ~(1 << vidx);
                    int gid = cur.g & 0xFFFF;
                    o3.z0 fs = (tbl != null && gid < tbl.length && tbl[gid] instanceof o3.z0)
                        ? (o3.z0) tbl[gid] : null;
                    if (fs != null) {
                        readOneSavedFort(fs, stream);
                        sanitizeLoadedFortSave(fs);
                    } else {
                        discardOneSavedFort(stream);
                    }
                }
                cur = cur.l;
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
