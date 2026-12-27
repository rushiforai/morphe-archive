"""Replay the existing creator-lane tests from the actual applied APKs (not only enclosed MPP)."""
from pathlib import Path
import sys,tempfile,subprocess
source=Path(sys.argv[5]);args=sys.argv[1:5]
text=source.read_text()
# Final Patcher inserts UiStrings.translate on literal UI strings. Mock that display-only boundary.
text=text.replace("S={","S={\n'e/e/a/UiStrings':'public class UiStrings{static String translate(String s){return s;}}',",1)
a=text.index('def raw(p):');b=text.index('for label, asset',a)
text=text[:a]+'''def raw(p):
 import re
 if not zipfile.is_zipfile(p):return [p.read_bytes()]
 with zipfile.ZipFile(p) as z:
  return [z.read(n) for n in z.namelist() if n=='nicoid/helpers.mpe' or re.fullmatch(r'classes\\d*\\.dex',n)]
'''+text[b:]
text=text.replace('DexFile(raw(asset)).classes','[c for rawdex in raw(asset) for c in DexFile(rawdex).classes]').replace('DexFile(raw(before)).classes','[c for rawdex in raw(before) for c in DexFile(rawdex).classes]')
with tempfile.TemporaryDirectory() as t:
 p=Path(t);(p/'probe.py').write_text(text);(p/'Test.java').write_bytes(source.with_name('Test.java').read_bytes())
 subprocess.run([sys.executable,'-B',str(p/'probe.py'),*args],check=True)
