package app.zaxor.extension.chess.x0r;

import android.content.SharedPreferences;

import org.junit.Test;

import java.net.Proxy;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ChessWaveRStudioTest {

    @Test
    public void repertoireNotesAndProxyLanBypassWorkCleanly() throws Exception {
        MemPrefs sp = new MemPrefs();
        assertTrue(ChessWaveRStudio.addRepertoireLine(sp, "b90", "Black", "1.e4 c5 2.Nf3 d6 3.d4 cxd4 4.Nxd4 Nf6 5.Nc3 a6", "Sicilian Najdorf"));
        assertEquals(1, ChessWaveRStudio.listRepertoireLines(sp).size());
        assertEquals("B90", ChessWaveRStudio.listRepertoireLines(sp).get(0).eco);
        assertTrue(ChessWaveRStudio.exportRepertoireText(sp).contains("Sicilian Najdorf"));

        sp.edit().putString(ChessWaveRStudio.KEY_PROXY_TYPE, "socks")
                .putString(ChessWaveRStudio.KEY_PROXY_HOST, "proxy.example.com")
                .putInt(ChessWaveRStudio.KEY_PROXY_PORT, 1080).apply();

        // External chess traffic routes through proxy; LAN sf-bridge & localhost bypass cleanly.
        List<Proxy> ext = ChessWaveRStudio.resolveProxy(new URI("https://api.chess.com/"), sp, true, null);
        assertEquals(Proxy.Type.SOCKS, ext.get(0).type());
        assertTrue(ChessWaveRStudio.isLanOrLocalHost("192.168.1.42"));
        assertTrue(ChessWaveRStudio.isLanOrLocalHost("127.0.0.1"));
        assertFalse(ChessWaveRStudio.isLanOrLocalHost("chess.com"));
        List<Proxy> lan = ChessWaveRStudio.resolveProxy(new URI("http://192.168.1.42:8765/"), sp, true, null);
        assertEquals(Proxy.NO_PROXY, lan.get(0));

        ChessWaveRStudio.setOutdoorBrightnessPct(sp, 140);
        assertEquals(100, ChessWaveRStudio.getOutdoorBrightnessPct(sp));
        ChessWaveRStudio.setOutdoorBrightnessPct(sp, 10);
        assertEquals(50, ChessWaveRStudio.getOutdoorBrightnessPct(sp));
    }

    private static final class MemPrefs implements SharedPreferences {
        private final Map<String, Object> m = new HashMap<>();
        @Override public Map<String, ?> getAll() { return new HashMap<>(m); }
        @Override public String getString(String k, String d) { return m.get(k) instanceof String ? (String) m.get(k) : d; }
        @Override public Set<String> getStringSet(String k, Set<String> d) { return d; }
        @Override public int getInt(String k, int d) { return m.get(k) instanceof Integer ? (Integer) m.get(k) : d; }
        @Override public long getLong(String k, long d) { return m.get(k) instanceof Long ? (Long) m.get(k) : d; }
        @Override public float getFloat(String k, float d) { return m.get(k) instanceof Float ? (Float) m.get(k) : d; }
        @Override public boolean getBoolean(String k, boolean d) { return m.get(k) instanceof Boolean ? (Boolean) m.get(k) : d; }
        @Override public boolean contains(String k) { return m.containsKey(k); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public Editor edit() {
            return new Editor() {
                @Override public Editor putString(String k, String v) { m.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { m.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { m.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { m.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { m.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { m.put(k, v); return this; }
                @Override public Editor remove(String k) { m.remove(k); return this; }
                @Override public Editor clear() { m.clear(); return this; }
                @Override public boolean commit() { return true; }
                @Override public void apply() {}
            };
        }
    }
}
