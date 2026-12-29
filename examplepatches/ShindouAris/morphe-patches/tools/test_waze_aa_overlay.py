"""Exercise Waze Android Auto overlay registration without an Android device."""
import subprocess
import tempfile
import unittest
from pathlib import Path


class RendererTest(unittest.TestCase):
    def test_auto_overlay_uses_final_map_surface(self):
        # Exercise the real open path, substituting fakes for the Android and EGL calls.
        source = Path(__file__).resolve().parents[1] / "extensions/waze/src/main/java/com/waze/gw/SatelliteMap.java"
        code = source.read_text(encoding="utf-8")
        methods = code[code.index("public static synchronized Surface open("):code.index("public static void attach(")]
        fixture = """
class OverlayTest {
    enum Usage { PrimaryForMobileApp, PrimaryForIncarApp, Other }
    enum Mode { STOCK, SATELLITE, NO_INPUT, ERROR }
    static Mode mode;
    static class Build { static class VERSION { static int SDK_INT=29; } }
    static class Surface {
        boolean valid=true;
        boolean isValid() { return valid; }
    }
    static Surface stock=new Surface(), input=new Surface(), marked;
    static int count;
    static class AaSpeedo {
        static void markSurface(Surface s) { marked=s; count++; }
    }
    static class Log { static void i(String t,String m){} static void w(String t,String m){} }
    static class DrivePin { static void open(Object o){} }
    static class Gateway { static Object ctx(){ return null; } }
    static class SatelliteSource {}
    static SatelliteSource source(Object c,boolean aa) {
        return mode==Mode.STOCK ? null : new SatelliteSource();
    }
    static class SatelliteLayer {
        Object owner;
        SatelliteLayer(Object o,SatelliteSource s,boolean aa){owner=o;}
        Surface connect(Surface s) {
            if (mode==Mode.ERROR) throw new IllegalStateException();
            return mode==Mode.NO_INPUT ? null : input;
        }
        void foreground(boolean value){}
        void close(){}
    }
    static SatelliteLayer phone,car;
    static java.lang.ref.WeakReference<Object> host=new java.lang.ref.WeakReference<>(null);
    static void release(Object o){}
    """ + methods + """
    public static void main(String[] args) {
        for (Usage usage : Usage.values()) for (Mode m : Mode.values()) {
            mode=m;
            marked=null;
            count=0;
            Surface target=open(new Object(),stock,1280,720,usage);
            boolean aa=usage==Usage.PrimaryForIncarApp;
            assert target==(usage!=Usage.Other && m==Mode.SATELLITE ? input : stock);
            assert count==(aa ? 1 : 0) && marked==(aa ? target : null) : usage+" "+m;
        }
        stock.valid=false;
        count=0;
        open(new Object(),stock,1280,720,Usage.PrimaryForIncarApp);
        open(new Object(),null,1280,720,Usage.PrimaryForIncarApp);
        assert count==0;
    }
}
"""
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "OverlayTest.java"
            path.write_text(fixture, encoding="utf-8")
            subprocess.run(["javac", "--release", "17", "-encoding", "UTF-8", str(path)], check=True)
            subprocess.run(["java", "-ea", "-cp", tmp, "OverlayTest"], check=True)


if __name__ == "__main__":
    unittest.main()
