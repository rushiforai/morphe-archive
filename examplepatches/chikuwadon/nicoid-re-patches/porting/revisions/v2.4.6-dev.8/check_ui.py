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
        'NgCommentSettings;->lengthSummary(', '"nicoid_filter_list"',
        '"double_tap_seek_seconds"', '"cache_dir"', '"mp4_tree_uri"', '"popup_info_position"',
        'Revision196;->infoLeft(', '->storageSummary('))
    row = (package/(name+'$Row.smali')).read_text()
    assert '0x7f03005e' in row
    assert '->midpoint(' not in row
    for path in package.glob(name+'*.smali'):
        assert '->setButtonTintList(' not in path.read_text(), path
    normalize = (package/'DownloadActions116.smali').read_text()
    edits = (package/'VideoTitleOverrides.smali').read_text()
    options = (package/'MenuOptions119.smali').read_text()
    uploader = (package/'UploaderMenu277.smali').read_text()
    assert normalize.index('UploaderMenu277;->add(') < normalize.index('VideoMenu274;->publish(')
    assert 'DownloadActions116;->complete(' in (package/'ListActions.smali').read_text()
    assert '0x46e5' in options and 'UploaderMenu277;->label(' in edits
    assert 'const/4 v0, 0x6\n\n    const/16 v1, 0x46e5' in edits
    assert 'MenuOptions119;->key(' in uploader and 'SharedPreferences;->getBoolean(' in uploader
    assert 'ChannelPage;->launch(' in uploader and 'VideoDetails;->open(' in uploader
    assert 'Review181;->latest(' in uploader and 'DetailData;->matchesWatch(' in uploader
    assert 'VideoDetails;->request(' not in uploader
    assert 'UploaderMenu277;->onDetails(' in (package/'VideoInfoUi.smali').read_text()
    assert '"videoUserId"' in uploader and '"channelVideoURL"' in uploader
    assert '"login"' in code and '"Sign-in details saved"' in code
    assert '"nicoid_app_tab_layout"' in code and 'Save location: ' in code
print('PASS: settings presentation and shared uploader menu wiring')
