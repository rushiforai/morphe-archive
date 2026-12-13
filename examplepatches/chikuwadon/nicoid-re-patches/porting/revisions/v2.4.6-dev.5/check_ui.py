"""Verify dev.4 contracts and new rendering routes in the built payload."""
from pathlib import Path
import runpy
from subprocess import run
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

previous = Path(__file__).resolve().parent.parent/'v2.4.6-dev.4'
sys.path.insert(0, str(previous))
audit = runpy.run_path(str(previous/'check_ui.py'))
bundle, tools = map(Path, sys.argv[1:])
audit['verify'](bundle, tools)

with TemporaryDirectory() as tmp, ZipFile(bundle) as mpp:
    work = Path(tmp)
    dex = work/'helpers.dex'
    dex.write_bytes(mpp.read('nicoid/helpers.mpe'))
    package = work/'src/e/e/a'
    run(['java', '-cp', audit['classpath'](tools), 'org.jf.baksmali.Main',
         'd', '-j', '3', '-a', '28', '-o', str(work/'src'), str(dex)], check=True)
    name = 'SettingsValueStyle246'
    code = (package/(name+'.smali')).read_text()
    assert all(marker in code for marker in (
        'CheckBoxPreference;->isChecked()Z', 'NgCommentSettings;->lengthSummary(',
        '"nicoid_exit_mode"', '"nicoid_ambient_settings"', '"custom_palette"',
        '"nicoid_app_tab_layout"', '"player_controls_visibility_mode"'))
    assert '->midpoint(II)I' in (package/(name+'$Row.smali')).read_text()
    assert '->setButtonTintList(' in (package/(name+'$Api28.smali')).read_text()
print('PASS: default-value palette, checkbox state and custom settings routes')
