"""Run current regression contracts on the exact private build; do not rebuild an MPP.

Only publicly redistributable tool inputs may be cached. The MPP, extracted DEX
and disassembly live outside the input cache. Run with the same verified input
cache used by the source-only builder. This is a host test, not device evidence.
"""
import argparse
import current_player_gap_cases as player_gaps
import current_notification_cases as notification
import concurrent.futures
import hashlib
import json
import os
import stat
from pathlib import Path
import re
import subprocess
import sys
import tempfile
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[2]
REVS = ROOT / 'porting/revisions'
ENJARIFY = 'f2db0563aa83885ce6e6acd5b7dc9a8a1a1e1987'
ZIP_SHA = '3d5c4672569a1d8d16b6335a7635bc35b403876590b29f544c3cd1fdb13791ca'
CACHE_MANIFEST = REVS / 'v2.6.3-dev.4/inputs.json'
LOGIN = 'com/sauzask/nicoid/ModernLoginActivity'
BASE = 'e/e/a/'
HELPERS = ['TapRegionSettings141','TapRegionSettings141$Editor','TapRegions141','ThemeChoice$1','ScrollingComments267','NicoliveCommentsView','NicoliveService','NicoliveService$2',
           'CommentRate221','Nicoad190','SettingsBackup','SettingsBackup$Picker','RowDates194','UiStrings','SettingsValueStyle246',
           'SettingsValueStyle246$Row','VideoMenu274','MenuEditor120','ListActions','DownloadActions116',
           'MenuOptions119','VideoTitleOverrides','UploaderMenu277','SettingsCategories241','SettingsLabels252','TabRoutes228']
SDK = ['LandscapeDivider']


def run(*args):
    subprocess.run(list(map(str,args)),check=True)


# Bounded downloads. URLs and SHA-256 values for the compiler, Android host test
# framework and Smali tools live in one established project manifest.
SIZES={
    'deps/api28.jar':120933029, 'deps/ecj.jar':3403576,
    'new/antlr-runtime.jar':173220, 'new/antlr.jar':1185428, 'new/guava.jar':3070217,
    'new/jcommander.jar':93826, 'new/smali-baksmali.jar':132976,
    'new/smali-dexlib2.jar':1200356, 'new/smali-util.jar':33389, 'new/smali.jar':313207,
    'new/stringtemplate.jar':148627,
}
PROJECTOR='test-enjarify-'+ENJARIFY+'.zip'


def check_input(path,expected,size):
    # Validate by file descriptor; never hash/use a link, directory, FIFO, etc.
    flags=os.O_RDONLY | os.O_NOFOLLOW | os.O_NONBLOCK
    with os.fdopen(os.open(path,flags),'rb') as stream:
        info=os.fstat(stream.fileno())
        if not stat.S_ISREG(info.st_mode) or info.st_size!=size:
            raise ValueError(f'not a regular pinned-size input: {path.name}')
        if hashlib.file_digest(stream,'sha256').hexdigest()!=expected:
            raise ValueError(f'input hash mismatch: {path.name}')


def ensure(cache,key,url,digest,size):
    path=cache/key
    if path.resolve()!=path:
        raise ValueError(f'symlinked or non-canonical test input: {key}')
    path.parent.mkdir(parents=True,exist_ok=True)
    try:
        check_input(path,digest,size)
        return
    except FileNotFoundError:
        pass
    # Keep the previous/canonical artifact untouched on a partial download.
    urls=[url]
    maven='https://repo.maven.apache.org/maven2/'
    if url.startswith(maven):
        urls.append('https://maven-central.storage-download.googleapis.com/maven2/'+url[len(maven):])
    with tempfile.TemporaryDirectory(dir=path.parent) as tmp:
        part=Path(tmp)/'download'
        for candidate in urls:
            result=subprocess.run(['curl','--disable','--proto','=https','--proto-redir','=https',
                '--connect-timeout','12','--max-time','180','--retry','1','--max-filesize',str(size),
                '-fsSL',candidate,'-o',str(part)])
            if result.returncode: continue
            try:check_input(part,digest,size)
            except (ValueError,OSError):continue
            if path.resolve()!=path:raise ValueError(f'cache target changed: {key}')
            os.replace(part,path)
            return
    raise ValueError(f'all verified sources failed: {key}')


def test_inputs(cache,manifest):
    urls=[(k,manifest[k]['url'],manifest[k]['sha256'],size) for k,size in SIZES.items()]
    urls.append((PROJECTOR,'https://codeload.github.com/google/enjarify/zip/'+ENJARIFY,ZIP_SHA,376107))
    with concurrent.futures.ThreadPoolExecutor(max_workers=3) as pool:
        list(pool.map(lambda item:ensure(cache,*item),urls))
    return cache/PROJECTOR/('enjarify-'+ENJARIFY)


def candidate_version(path):
    with ZipFile(path) as archive:
        manifest=archive.read('META-INF/MANIFEST.MF').replace(b'\r\n',b'\n')
    lines=re.findall(rb'(?m)^Version: ([0-9]+\.[0-9]+\.[0-9]+(?:-(?:dev|rc)\.[1-9][0-9]*)?)$',manifest.split(b'\n\n',1)[0])
    if len(lines)!=1:raise ValueError('unexpected candidate version for runtime wiring')
    return lines[0].decode('ascii')


def verify_live_wiring(method,ordered):
    # dev.2 replaces the unconditional redraw request with an owned,
    # at-most-one VSync runnable. Keep the original playing/epoch order
    # and independently check the new visibility and lifetime controls.
    live=method('NicoliveCommentsView','onDraw')
    if '->postInvalidateOnAnimation()' in live:
        raise ValueError('unbounded legacy NicoLive redraw bypass')
    ordered('NicoliveCommentsView','onDraw','->removePendingFrame()','->commentPlaying()',
            '->commentEpoch()','->scheduleComments()')
    ordered('NicoliveCommentsView','onDraw','->refreshSettings()','->commentDrawn()','->scheduleComments()')
    ordered('NicoliveCommentsView','scheduleComments','framePending:Z','if-nez','->commentVisible()','if-eqz',
            'framePending:Z','->postOnAnimation(')
    ordered('NicoliveCommentsView','commentVisible','enabled:Z','->isAttachedToWindow()','->isShown()',
            '->getWindowVisibility()','->commentPlaying()','->isEmpty()')
    ordered('NicoliveCommentsView','run','framePending:Z','->commentVisible()','->refreshSettings()',
            'nextCommentNs:J','->nanoTime()','->scheduleComments()','->invalidate()','->cancelCommentFrame()')
    ordered('NicoliveCommentsView','removePendingFrame','framePending:Z','->removeCallbacks(',
            'framePending:Z')
    ordered('NicoliveCommentsView','cancelCommentFrame','->removePendingFrame()','nextCommentNs:J')
    ordered('NicoliveCommentsView','clear','->cancelCommentFrame()')
    ordered('NicoliveCommentsView','onDetachedFromWindow','->cancelCommentFrame()','->onDetachedFromWindow()')
    ordered('NicoliveCommentsView','onWindowVisibilityChanged','->onWindowVisibilityChanged(',
            '->scheduleComments()','->cancelCommentFrame()')


def verify_methods(folder):
    # A class may back several flows; read each disassembly once.
    from functools import cache
    @cache
    def source(filename):
        return (folder/(filename+'.smali')).read_text(encoding='utf8')
    def method(class_name, name):
        filename = class_name if '/' in class_name else BASE + class_name
        data = source(filename)
        matches = re.findall(
            r'^\.method (?:[^\n]* )?'+re.escape(name)+r'\([^\n]*\n([\s\S]*?)^\.end method',data,re.M)
        if len(matches)!=1:
            raise ValueError(f'{class_name}.{name}: expected one method; got {len(matches)}')
        return matches[0]
    def ordered(obj, name, *terms):
        body = method(obj,name)
        pos=0
        for term in terms:
            at=body.find(term,pos)
            if at<0:
                raise ValueError(f'{obj}.{name}: missing/out-of-order {term}')
            pos=at+len(term)
        return body
    import current_tap_cases
    current_tap_cases.verify_ui(source,method,ordered)
    notification.verify_notification_wiring(source,method,ordered)
    player_gaps.verify_wiring(folder)
    for owner, entry in ((LOGIN,'onCreate'),('Nicoad190','open')):
        body=ordered(owner,entry,'WebViewSecurityPolicy;->apply(', '->setJavaScriptEnabled(', '->loadUrl(')
        if body.count('WebViewSecurityPolicy;->apply(')!=1: raise ValueError('multiple policy applications: '+owner)
    ad=method('Nicoad190','open')
    if not re.search(
        r'sget (v\d+), Landroid/os/Build\$VERSION;->SDK_INT:I\s+const/16 (v\d+), 0x15\s+'
        r'if-lt \1, \2, (:\w+)\s+invoke-virtual \{[^}]+\}, '
        r'Landroid/webkit/WebSettings;->setMixedContentMode\(I\)V\s+\3(?=\s)',ad):
        raise ValueError('Nicoad mixed-content setter lost SDK guard')
    ordered('ThemeChoice$1','onTrimMemory','0x28','if-lt','->evictAll()','->evictAll()')
    ordered('ThemeChoice$1','onLowMemory','0x50','->onTrimMemory(I)')
    ordered('CommentRate221','viewHint','SDK_INT','0x23','if-lt','if-lez')
    ordered('ScrollingComments267','drawEntry','if-eqz p6','->setTextSize(F)','if-eq','->setColor(I)','->setAlpha(I)','->drawText(')
    verify_live_wiring(method,ordered)
    ordered('NicoliveService','requestCommentWake','if-nez', '->postDelayed(', 'if-nez')
    ordered('NicoliveService$2','run','->commentPlaying()', '->commentEpoch()', '->commentTimestamp(', '->poll()')
    ordered('LandscapeDivider','route','->getDecorView()', 'WeakReference;->get()', '->getRootView()', '->touch(')
    ordered('LandscapeDivider','endDrag','->removeCallbacks(', '->setRatio(', '->applyWidth(')
    ordered('LandscapeDivider','queueResize','->scheduled:Z','->postOnAnimation(', '->postDelayed(')
    ordered('RowDates194','format','UiStrings;->translate(')
    ordered('VideoMenu274','publish','MenuEditor120;->order(', 'List;->sort(', 'Menu;->clear(')
    ordered('MenuEditor120','order','->normalize(', '->placeInOrder(')
    ordered('DownloadActions116','addQueueAction','VideoTitleOverrides;->actionLabel(')
    ordered('SettingsCategories241','locate','"app_lang"')
    ordered('SettingsCategories241','isRedundantSleep','"player_lang"')
    application=method('SettingsCategories241','apply')
    if 'SharedPreferences$Editor;' in application or not all(x in application for x in
        ('->movePreference(', '->removePreference(', '->removeEmptyLanguageCategory(')):
        raise ValueError('settings regrouping must be presentation-only')
    ordered('TabRoutes228','switchPage','UiStrings;->translate(', '->setTitle(', 'TabChrome228;->bar(')
    for owner, terms in {
        'SettingsLabels252':('->recreate(',),
        'SettingsValueStyle246$Row':('0x7f03005e',),
        'MenuOptions119':('0x46e5',),
        'UploaderMenu277':('MenuOptions119;->key(', 'SharedPreferences;->getBoolean(',
            '"videoUserId"', '"channelVideoURL"', '->watchUrl('),
        'ListActions':('DownloadActions116;->complete(',),
        'SettingsValueStyle246':('NgCommentSettings;->lengthSummary(', '"nicoid_filter_list"',
            '"double_tap_seek_seconds"', '"cache_dir"', '"mp4_tree_uri"', '"popup_info_position"', '->storageSummary(', '->setDialogTitle(', 'Change the app', 'Sign-in details saved', 'Save location: '),
        'SettingsBackup$Picker':('BackupExport262;->createBytes(', 'BackupExport262;->picked(', 'PlaylistBackup213;->restore('),
        'VideoTitleOverrides':('UploaderMenu277;->label(', 'Play next', 'Add to queue'),
        'UiStrings':('"Posted"','"Watched"'),
    }.items():
        value=source(BASE+owner)
        missing=[t for t in terms if t not in value]
        if missing: raise ValueError(f'{owner}: missing current contract {missing}')



def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--mpp',type=Path,required=True)
    p.add_argument('--cache',type=Path,required=True)
    args=p.parse_args()
    src=args.mpp.resolve(strict=True);cache=args.cache.absolute()
    if cache.resolve()!=cache or src.is_relative_to(cache):
        raise ValueError('use a non-symlinked public tools cache separate from the candidate MPP')
    cache.mkdir(parents=True,exist_ok=True)
    manifest=json.loads(CACHE_MANIFEST.read_text())
    jars=[k for k in sorted(SIZES) if k.startswith('new/')]
    if set(jars)!={k for k in manifest if k.startswith('new/')}:
        raise ValueError('tool manifest changed; review the expected official artifact sizes')
    projector=test_inputs(cache,manifest)
    framework=cache/'deps/api28.jar'
    with tempfile.TemporaryDirectory() as temp:
        tmp=Path(temp);workspace=tmp/'smali';workspace.mkdir()
        cp=os.pathsep.join(str(cache/k) for k in jars)
        selected=sorted({LOGIN, *(BASE+c for c in (*HELPERS,*SDK,*notification.CONTRACT_OWNERS)), *player_gaps.WIRE})
        run(sys.executable,'-B',REVS/'v2.6.4-dev.6/qa/backup-host/run.py',src,projector,cache/'deps/ecj.jar',
            framework,framework,'current',workspace,cp,','.join(selected))
        candidate_version(src)  # require a valid manifest, not a historical bypass
        verify_methods(workspace)
    if not __debug__: raise RuntimeError('host model assertions must be enabled')
    for model in ('platform246','frames','livedraw','split','live'):
        run(sys.executable,'-B',REVS/'v2.4.6-dev.3'/f'{model}.py')
    print('PASS: current packaged DEX (host business logic, call-site wiring) and independent behavioral models',flush=True)


if __name__=='__main__':
    main()
