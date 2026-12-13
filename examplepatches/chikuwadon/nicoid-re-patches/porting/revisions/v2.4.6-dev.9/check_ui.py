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

    def smali(owner):
        return (package/(owner+'.smali')).read_text()

    def method(owner, signature):
        return smali(owner).split(signature, 1)[1].split('.end method', 1)[0]

    publish = method('VideoMenu274', '.method static publish(')
    assert publish.index('List;->sort(') < publish.index('->placeAfterDetails(') < publish.index('Menu;->clear(')
    editor = method('MenuEditor120', '.method static order(')
    assert editor.index('->normalize(') < editor.index('->placeInOrder(')
    queue = method('DownloadActions116', '.method private static addQueueAction(')
    assert 'VideoTitleOverrides;->actionLabel(' in queue
    for label in ('Play next', 'Add to queue', r'\u63a5\u8457\u64ad\u653e', r'\u52a0\u5165\u5f85\u64ad\u6e05\u55ae'):
        assert label in edits, label
    assert 'const-string v1, "app_lang"' in method('SettingsCategories241', '.method private static locate(')
    assert '0x3e7' in method('SettingsCategories241', '.method private static locate(')
    assert 'const-string v0, "player_lang"' in method('SettingsCategories241', '.method private static isRedundantSleep(')
    category_apply = method('SettingsCategories241', '.method public static apply(')
    assert '->removePreference(' in category_apply and '->removeEmptyLanguageCategory(' in category_apply
    assert '->movePreference(' in category_apply and 'SharedPreferences$Editor;' not in category_apply
    assert '"nicoid_group_205_3"' in code and 'Change the app' in code
    assert '->setDialogTitle(' in code
    assert r'"\u8a00\u8a9e"' in method('SettingsLabels252', '.method public static refresh(')
    assert 'Activity;->recreate(' in method('SettingsLabels252', '.method static synthetic lambda$1(') or '->recreate(' in smali('SettingsLabels252')
    known = method('SettingsBackup', '.method static known(')
    assert '"app_lang"' in known and '"player_lang"' in known and '"string"' in known
    assert '->snapshot(' in smali('SettingsBackup$Picker') and '->restore(' in smali('SettingsBackup$Picker')
    assert '"Posted"' in smali('UiStrings') and '"Watched"' in smali('UiStrings')
    assert 'UiStrings;->translate(' in method('RowDates194', '.method public static format(')
    title = method('TabRoutes228', '.method static switchPage(')
    assert title.index('UiStrings;->translate(') < title.index('->setTitle(') < title.index('TabChrome228;->bar(')
print('PASS: settings, language persistence and translation wiring, menu order and history labels')
