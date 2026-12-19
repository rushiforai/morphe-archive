from pathlib import Path
import re,xml.etree.ElementTree as ET
r=Path(__file__).resolve().parents[1]
s=(r/'patches/src/main/kotlin/widgetify/patches/WidgetifyPatches.kt').read_text()
rows=re.findall(r'val (\w+) = patch\(\s*name = "([^"]+)",\s*description = "[^"]*",\s*default = (true|false)\s*\) \{\s*category\("([^"]+)"\)',s)
expected={'01 General':{'Android 16+ compatibility','Clone package','Modern Android compatibility','Remove ads','Secure WebView'},'02 Appearance':{'Enhanced widget appearance','Modern UI','Start screen cleanup'}}
assert len(rows)==8 and len(re.findall(r'\bpatch\s*\(',s))==8
for cat,names in expected.items(): assert {n for _,n,_,c in rows if c==cat}==names
modules={'scroll-collections','modern-android','secure-webview','modern-ui','widget-appearance','start-screen'}
assert {p.parent.name for p in (r/'extensions').glob('*/build.gradle.kts')}==modules
assert set(re.findall(r'extendWith\("extensions/widgetify-([^"]+)\.mpe"\)',s))==modules
assert not re.search(r'\b(?:RV_TRACE|NATIVE_WIDGET|NATIVE_MODEL|DIAG|SNAPSHOT)\b',s)
for m in modules: assert ET.parse(r/'extensions'/m/'src/main/AndroidManifest.xml').getroot().tag=='manifest'
for p in r.rglob('*'):
 if p.is_file(): assert p.suffix.lower() not in {'.apk','.xapk','.mpp','.key','.jks','.pem','.p12','.keystore'},str(p)
print('PASS: eight public patches, six production modules and manifests, no excluded direct references or APK/key files')
for _,n,d,c in sorted(rows,key=lambda v:(v[3],v[1].lower())): print(c,n,d)
