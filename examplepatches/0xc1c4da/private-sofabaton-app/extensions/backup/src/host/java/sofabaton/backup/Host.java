package sofabaton.backup;

import java.util.ArrayList;
import java.util.List;

/**
 * Compile-only signatures, bound by Bindings.kt. The transport classes live in the
 * unnamed package in build 167, so Java cannot import them from the extension.
 */
public final class Host {
    public static class p90 { public static q90 OooO00o; }
    public static class q90 {
        public o90 OooO00o;
        public ArrayList<byte[]> OooO0O0;
        public int OooO0OO;
        public boolean OooO0Oo;
        public native void OooO0o0(o90 listener);
        public native void OooO0Oo(List<byte[]> frames);
    }
    public static class d5 { public static s10 OooO00o; }
    public static class s10 {
        public Object OooO0OO;
        public native boolean OooOOOO();
    }
    public static class HubBean {
        public String mac;
        public int hardware_version, firmware_version;
    }
    public interface o90 {}
    public static class r90 { public byte[] OooO0O0; }
    public static class d60 implements o90 {
        public native void onAccept();
        public native void onFail(int reason);
        public native void onCreatedFail();
        public native void onServerClosed();
        public native void onReceived(r90 frame);
        public native void onReceive(r90 frame);
    }
    public abstract static class z90 implements o90 {
        public native void onReceive(r90 frame);
        public abstract void onReceives(List<?> frames);
    }
    public interface StateListener {
        void fail();
        void success();
    }
    public static class SocketUtils {
        public static native void snyAll(StateListener listener);
    }
    public static class HexUtils {
        public static native boolean check(byte[] data);
        public static native int bytes2Int(byte[] data, int offset, int size);
    }
    public static class Feature {
        public static Feature SafeMode, IgnoreAutoType, DisableSpecialKeyDetect;
    }
    public static class JSON {
        public static native <T> T parseObject(String json, Class<T> type, Feature... features);
        public static native String toJSONString(Object value);
    }
    public static class PowerStateGets {
        public native List<byte[]> get(Integer id);
        public native Integer parse(r90 frame);
    }
    public interface XGets {
        List<byte[]> get(Object id);
        Object parse(List<?> frames);
    }
    public static class DeviceGets implements XGets {
        public native List<byte[]> get(Object id);
        public native Object parse(List<?> frames);
    }
    public static class ActivityGets implements XGets {
        public native List<byte[]> get(Object id);
        public native Object parse(List<?> frames);
    }
    public static class CodesGets implements XGets {
        public native List<byte[]> get(Object id);
        public native Object parse(List<?> frames);
    }
    public static class MacroGets implements XGets {
        public native List<byte[]> get(Object id);
        public native Object parse(List<?> frames);
    }
    public static class KeyToKeyGets implements XGets {
        public native List<byte[]> get(Object id);
        public native Object parse(List<?> frames);
    }
    public static class KeySortGets implements XGets {
        public native List<byte[]> get(Object id);
        public native Object parse(List<?> frames);
    }
    public static class InputGets implements XGets {
        public native List<byte[]> get(Object id);
        public native Object parse(List<?> frames);
    }
    public static class BackupDevice {}
    public static class BackupKey { public String librarydata; }
    public static class BackupSource { public String key_num; }
    public static class BackupMacro {}
    public static class BackupkeySort {}
    public static class BackupMapping {}
    public static class DeviceSets { public native List<byte[]> parse(BackupDevice bean); }
    public static class ActivitySets { public native List<byte[]> parse(BackupDevice bean); }
    public static class PowerStateSets { public native List<byte[]> parse(BackupDevice bean); }
    public static class CodesSets { public native List<byte[]> parse(List<BackupKey> keys); }
    public static class MacroSets { public native List<byte[]> parse(BackupMacro bean); }
    public static class KeySortSets { public native List<byte[]> parse(BackupkeySort bean); }
    public static class InputSets { public native List<byte[]> parse(BackupSource bean); }
    public static class KeyToKeySets { public native byte[] parse(BackupMapping bean); }
}
