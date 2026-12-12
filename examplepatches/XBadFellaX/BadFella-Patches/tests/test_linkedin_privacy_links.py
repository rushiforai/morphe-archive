"""Run the production link and tracking helpers with Android/settings boundaries mocked."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'extensions/extension/src/main/java/app/badfella/extension/linkedin'


class LinkedInPrivacyLinksTests(unittest.TestCase):
    def test_independent_link_settings_and_advertising_id(self):
        java_home = Path(os.environ.get('JAVA_HOME') or 'C:/Program Files/Android/Android Studio/jbr')
        suffix = '.exe' if os.name == 'nt' else ''
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            uri = root / 'android/net/Uri.java'
            uri.parent.mkdir(parents=True)
            uri.write_text('''package android.net;
public class Uri {
 private final java.net.URI value;
 private Uri(String text) { value=java.net.URI.create(text); }
 public static Uri parse(String text) { return new Uri(text); }
 public String getHost() { return value.getHost(); }
 public String getPath() { return value.getPath(); }
 public String getScheme() { return value.getScheme(); }
 public String toString() { return value.toString(); }
 public String getQueryParameter(String name) {
  String q=value.getRawQuery(); if(q==null) return null;
  for(String part:q.split("&")) { String[] pair=part.split("=",2);
   if(pair[0].equals(name)) return java.net.URLDecoder.decode(pair.length>1?pair[1]:"",java.nio.charset.StandardCharsets.UTF_8);
  } return null;
 }
}''')
            check = root / 'app/badfella/extension/linkedin/Check.java'
            check.parent.mkdir(parents=True)
            check.write_text('''package app.badfella.extension.linkedin;
import android.net.Uri;
class Settings {
 static boolean direct, resolve, tracking;
 static boolean openLinksDirectly() { return direct; }
 static boolean resolveShortLinks() { return resolve; }
 static boolean blockTracking() { return tracking; }
 static void debugLog(String s) {}
}
class Diagnostics { static void error(String s,Throwable t) { throw new AssertionError(t); } }
class ShortLinkResolver {
 static final String PREFIX="https://lnkd.in/";
 static String target; static int fetches;
 static String cached(String link) { return target; }
 static void prefetch(String link) { fetches++; }
 static void prefetchAll(String text) { fetches++; }
}
public class Check {
 static void expect(boolean ok) { if(!ok) throw new AssertionError(); }
 public static void main(String[] args) {
  Uri shortLink=Uri.parse("https://lnkd.in/example");
  // Existing saved choices: direct links off, short-link expansion on.
  Settings.direct=false; Settings.resolve=true; ShortLinkResolver.target="https://example.org/post";
  expect(OpenLinksDirectlyPatch.unwrap(shortLink).toString().equals(ShortLinkResolver.target));
  Settings.resolve=false; expect(OpenLinksDirectlyPatch.unwrap(shortLink)==shortLink);
  Settings.resolve=true; ShortLinkResolver.target=null;
  expect(OpenLinksDirectlyPatch.unwrap(shortLink)==shortLink); expect(ShortLinkResolver.fetches==1);
  Uri safety=Uri.parse("https://www.linkedin.com/safety/go/?url=https%3A%2F%2Fexample.org%2Fpost");
  expect(OpenLinksDirectlyPatch.unwrap(safety)==safety);
  Settings.direct=true; expect(OpenLinksDirectlyPatch.unwrap(safety).toString().equals("https://example.org/post"));
  Uri profile=Uri.parse("https://www.linkedin.com/in/example");
  expect(OpenLinksDirectlyPatch.unwrap(profile)==profile);
  expect(OpenLinksDirectlyPatch.unwrap(null)==null);
  ShortLinkResolver.target="javascript:alert(1)";
  expect(OpenLinksDirectlyPatch.unwrap(shortLink)==shortLink);
  Settings.tracking=false; expect(TrackingPatch.advertiserId()==null); expect(!TrackingPatch.blockTracking());
  Settings.tracking=true; expect(TrackingPatch.advertiserId().isEmpty()); expect(TrackingPatch.blockTracking());
 }
}''')
            sources = [uri, check, SOURCE / 'OpenLinksDirectlyPatch.java', SOURCE / 'TrackingPatch.java']
            compiled = subprocess.run([str(java_home / f'bin/javac{suffix}'), '-d', str(root), *map(str, sources)],
                                      capture_output=True, text=True, timeout=60)
            self.assertEqual(compiled.returncode, 0, compiled.stdout + compiled.stderr)
            result = subprocess.run([str(java_home / f'bin/java{suffix}'), '-cp', str(root),
                                     'app.badfella.extension.linkedin.Check'], capture_output=True, text=True, timeout=30)
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
