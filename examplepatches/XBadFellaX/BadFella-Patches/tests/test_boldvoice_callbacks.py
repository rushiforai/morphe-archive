"""Exercise the restored receiver's update dispatch and malformed-package guards."""
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class BoldVoiceCallbacksTest(unittest.TestCase):
    def test_refresh_only_the_registered_valid_package(self):
        java_home = Path(os.environ.get('JAVA_HOME', 'C:/Program Files/Android/Android Studio/jbr'))
        suffix = '.exe' if os.name == 'nt' else ''
        javac = shutil.which('javac') or str(java_home / 'bin' / ('javac' + suffix))
        java = shutil.which('java') or str(java_home / 'bin' / ('java' + suffix))
        with tempfile.TemporaryDirectory(prefix='boldvoice-callback-') as directory:
            work = Path(directory)
            files = {
                'android/content/Context.java': 'package android.content; public class Context {}',
                'android/content/Intent.java': '''package android.content;
                    public class Intent { public String name; public String getStringExtra(String key) {
                        if (!key.equals("com.google.android.gms.phenotype.PACKAGE_NAME")) throw new AssertionError(key);
                        return name; } }''',
                'android/content/BroadcastReceiver.java': '''package android.content;
                    public abstract class BroadcastReceiver { public abstract void onReceive(Context c, Intent i); }''',
                'android/util/Log.java': '''package android.util;
                    public class Log { public static int w(String tag, String text) { return 0; } }''',
                'CallbackCheck.java': '''import android.content.*; import java.util.concurrent.*;
                    class CallbackCheck {
                        static class Store extends jic { int calls; public void b() { calls++; } }
                        public static void main(String[] args) {
                            var receiver = new mlc(); var intent = new Intent();
                            receiver.onReceive(null, intent);
                            intent.name = "valid.package"; receiver.onReceive(null, intent);
                            var map = new ConcurrentHashMap<String, yfc>();
                            var registry = new c39(); registry.a = map;
                            var callback = new qx9(); callback.a = registry; mlc.a = callback;
                            receiver.onReceive(null, intent);
                            var store = new Store(); var entry = new yfc(); entry.a = store;
                            map.put(intent.name, entry);
                            receiver.onReceive(null, intent); assert store.calls == 1;
                            for (var name : new String[]{"../invalid", "invalid/.."}) {
                                map.put(name, entry); intent.name = name; receiver.onReceive(null, intent);
                            }
                            assert store.calls == 1 : "Invalid package refreshed a store";
                        }
                    }''',
            }
            for name, content in files.items():
                path = work / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(content, encoding='utf-8')
            subprocess.run([javac, '-d', str(work), str(ROOT / 'tools/boldvoice/Callbacks503.java'),
                            *map(str, work.rglob('*.java'))], check=True, capture_output=True)
            subprocess.run([java, '-ea', '-cp', str(work), 'CallbackCheck'], check=True, capture_output=True)
