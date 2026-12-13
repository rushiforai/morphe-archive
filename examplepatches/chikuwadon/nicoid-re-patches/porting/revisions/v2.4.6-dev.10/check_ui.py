"""Check the cumulative settings/menu UI and the login WebView policy in dev.10."""
from pathlib import Path
from subprocess import run
import re
import runpy
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
bundle, tools = map(Path, sys.argv[1:])
previous = HERE.parent / 'v2.4.6-dev.9/check_ui.py'
run([sys.executable, str(previous), str(bundle), str(tools)], check=True)
classpath = runpy.run_path(str(HERE.parent/'v2.4.6-dev.4/check_ui.py'))['classpath']

with TemporaryDirectory() as tmp, ZipFile(bundle) as mpp:
    work = Path(tmp)
    dex = work/'helpers.dex'
    dex.write_bytes(mpp.read('nicoid/helpers.mpe'))
    source = work/'smali'
    run(['java', '-cp', classpath(tools), 'org.jf.baksmali.Main', 'd', '-a', '28',
         '-j', '3', '-o', str(source), str(dex)], check=True)
    pkg = source/'e/e/a'
    policy = (pkg/'WebViewSecurityPolicy.smali').read_text()
    required = (
        '->setAllowFileAccess(Z)V',
        '->setAllowContentAccess(Z)V',
        '->setAllowFileAccessFromFileURLs(Z)V',
        '->setAllowUniversalAccessFromFileURLs(Z)V',
        '->setMixedContentMode(I)V',
        '->setSafeBrowsingEnabled(Z)V',
    )
    assert all(item in policy for item in required)
    login = (source/'com/sauzask/nicoid/ModernLoginActivity.smali').read_text()
    method = login.split('.method protected onCreate(', 1)[1].split('.end method', 1)[0]
    call = 'WebViewSecurityPolicy;->apply(Landroid/webkit/WebView;)V'
    assert method.count(call) == 1
    assert method.index(call) < method.index('->setJavaScriptEnabled(') < method.index('->loadUrl(')
    assert 'LoginWeb240;->harden(' not in method
    nicoad = (pkg/'Nicoad190.smali').read_text()
    open_method = nicoad.split('.method static open(', 1)[1].split('.end method', 1)[0]
    assert open_method.count(call) == 1
    assert open_method.index(call) < open_method.index('->setJavaScriptEnabled(')
    assert re.search(
        r'sget (?P<api>v\d+), Landroid/os/Build\$VERSION;->SDK_INT:I\s+'
        r'const/16 (?P<level>v\d+), 0x15\s+'
        r'if-lt (?P=api), (?P=level), (?P<target>:[\w]+)\s+'
        r'invoke-virtual \{v\d+, v\d+\}, Landroid/webkit/WebSettings;->setMixedContentMode\(I\)V\s+'
        r'(?P=target)(?=\s)',
        open_method)
print('PASS: both app WebViews use shared policy; API-21 mixed-content call is guarded')
