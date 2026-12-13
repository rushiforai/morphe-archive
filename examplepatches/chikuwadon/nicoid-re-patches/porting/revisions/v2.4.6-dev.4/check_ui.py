"""Audit the built MPP for settings coverage anchors and the diagnostic change."""
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory
from zipfile import ZipFile
import re
import sys

from build import prior

classpath = prior['build'].__globals__['classpath']
STYLE = 'Le/e/a/SettingsValueStyle246;'
HERE = Path(__file__).resolve().parent


def verify(bundle, tools):
    with ZipFile(bundle) as mpp, TemporaryDirectory() as tmp:
        root = Path(tmp)

        def expand(name):
            path = root/name.rsplit('/', 1)[-1]
            path.write_bytes(mpp.read(name))
            dest = path.with_suffix('.smali-src')
            run(['java','-cp',classpath(tools),'org.jf.baksmali.Main','d','-a','28','-j','3',
                 '-o',str(dest),str(path)],check=True)
            return dest

        patcher = expand('classes.dex')
        relocation = (patcher/'app/nicoid/patches/LegacyGoogleServicesKt.smali').read_text()
        assert '->println(' not in relocation
        assert 'SDK helper post-rewrite count differs:' in relocation
        audit = (patcher/'app/nicoid/patches/LegacyOkHttpPrune262.smali').read_text()
        app = expand('nicoid/helpers.mpe')/'e/e/a'
        helpers = {p.stem for p in app.glob('SettingsValueStyle246*.smali')}
        assert helpers == {p.stem for p in (HERE/'smali/e/e/a').glob('*.smali')}
        assert all(f'"Le/e/a/{name};"' in audit for name in helpers)
        for owner, call in [('SettingsDisplay216','prepare'),('SettingsDisplay216','bind'),
                            ('SettingsDisplay216','hold'),('LiveSettings','choice'),
                            ('CommentOptions','slider')]:
            assert f'{STYLE}->{call}(' in (app/(owner+'.smali')).read_text(), owner
        defaults = re.compile(r'Landroid/preference/\w+;->setDefaultValue\(')
        calls = []
        for path in app.glob('*.smali'):
            code = path.read_text()
            if path.stem == 'SettingsValueStyle246':
                assert code.count('->setDefaultValue(')==1
                assert 'Landroid/content/SharedPreferences$Editor;' not in code
                assert 'Landroid/preference/ListPreference;->findIndexOfValue' in code
                continue
            assert not defaults.search(code), path
            if STYLE+'->setDefault(' in code:
                calls.append(path.stem)
        assert len(calls)>=25
        row = (app/'SettingsValueStyle246$Row.smali').read_text()
        assert r'" \u2502 "' in row
        assert '0x1f4' in row and '0x190' in row
        print(f'PASS: settings UI wiring, {len(calls)} default-defining classes, both weights and relocation check')


if __name__ == '__main__':
    verify(*map(Path, sys.argv[1:]))
